package com.phiro.sabercraft.gametest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.function.Predicate;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.level.storage.LevelResource;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.lang.SaberLanguage;
import com.phiro.sabercraft.client.menu.SaberMenuScreen;
import com.phiro.sabercraft.client.menu.StoryMenuScreen;
import com.phiro.sabercraft.client.story.StoryClient;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.ui.SheetPlay;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.story.Story;
import com.phiro.sabercraft.voyage.Voyage;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: the choice of the chapter in the real game: its button on the title screen, a file of
 * the first chapter from long ago (what was decided there counts in the second, the file itself
 * stays as it was), the first chapter from the same screen, and the way from the title screen
 * straight back into the second one.
 */
public class ChapterMenuGameTest implements FabricClientGameTest {
	private static final String ENTRY = "sabercraft.v.chap.entry";
	/** As the first version wrote it: no step's name, no place, no difficulty. */
	private static final String OLD = """
			{
			  "format": 1,
			  "chapter": "nightshade",
			  "active": false,
			  "mission": 5,
			  "step": 2,
			  "completed": [0, 1, 2, 3, 4, 5],
			  "flags": ["trust.hale", "opt.eavesdrop", "tmp.alarm", "know.lab"],
			  "journal": [],
			  "finished": true,
			  "captures": 1
			}
			""";
	private ClientGameTestContext context;

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		context.waitForScreen(TitleScreen.class);
		context.runOnClient(client -> {
			client.options.renderDistance().set(8);
			client.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE;
			SaberLanguage.set(SaberLanguage.GERMAN);
		});
		context.waitTicks(40);
		context.takeScreenshot("chapters_title");
		context.clickScreenButton(ENTRY);
		this.ui("is", "chapters");
		context.waitTicks(20);
		context.takeScreenshot("chapters_title_none");
		context.getInput().pressKey(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE);
		context.waitTicks(5);
		context.waitForScreen(TitleScreen.class);
		// The buttons that were there before still lead where they did.
		context.clickScreenButton("menu.singleplayer");
		context.waitTicks(10);
		this.check(!context.<Boolean, RuntimeException>computeOnClient(client -> client.gui.screen() == null || client.gui.screen() instanceof TitleScreen), "the title screen's first button leads nowhere");
		context.setScreen(TitleScreen::new);
		context.waitTicks(5);
		OsmaraMap.get().buildAll();

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			this.inWorld(world.getServer());
		}

		context.waitForScreen(TitleScreen.class);
		context.waitTicks(20);
		context.clickScreenButton(ENTRY);
		context.waitTicks(40);
		context.takeScreenshot("chapters_title_go");
		this.ui("press", "go.2");
		this.until("the world is not entered from the title screen", client -> client.player != null, 1200);
		this.until("the second chapter does not go on from the title screen", client -> VoyageClient.active(), 400);
		context.waitTicks(60);
		context.takeScreenshot("chapters_from_title");

		if (!this.inside()) {
			throw new AssertionError("the server does not know that the chapter goes on");
		}

		context.runOnClient(client -> client.disconnectFromWorld(net.minecraft.client.multiplayer.ClientLevel.DEFAULT_QUIT_MESSAGE));
		context.waitTicks(40);
		context.runOnClient(client -> client.gui.setScreen(new TitleScreen()));
		context.waitTicks(10);
	}

	/** What the server says about the chapter of the one who plays. */
	private boolean inside() {
		return this.context.computeOnClient(client -> {
			var server = client.getSingleplayerServer();
			return server != null && client.player != null && server.getPlayerList().getPlayer(client.player.getUUID()) instanceof net.minecraft.server.level.ServerPlayer player && Voyage.session(player) != null;
		});
	}

	private void inWorld(TestServerContext server) {
		UUID me = this.context.computeOnClient(client -> client.player.getUUID());
		Path file = server.computeOnServer(s -> s.getWorldPath(LevelResource.ROOT).resolve("sabercraft").resolve("story").resolve(me + ".json"));

		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, OLD, StandardCharsets.UTF_8);
		} catch (IOException error) {
			throw new AssertionError(error);
		}

		for (SaberMenuScreen.Tab tab : SaberMenuScreen.Tab.values()) {
			this.check(this.context.computeOnClient(client -> tab == SaberMenuScreen.Tab.STORY || SaberMenuScreen.create(client, tab) instanceof SaberMenuScreen), "the menu's page " + tab + " is gone");
		}

		this.ui("chapters");
		this.context.waitTicks(20);
		this.ui("is", "chapters");
		this.context.takeScreenshot("chapters_old_file");
		this.ui("press", "go.2");
		this.context.waitTicks(5);
		this.context.takeScreenshot("chapters_level");
		this.ui("press", "level.easy");
		this.until("the second chapter does not begin", client -> VoyageClient.active(), 200);
		String flags = server.computeOnServer(s -> {
			VoyageSession session = Voyage.session(s.getPlayerList().getPlayers().getFirst());
			return session.progress().flags + " " + session.progress().difficulty;
		});
		SaberCraft.LOGGER.info("CHAPTERS taken over: {}", flags);

		for (String flag : new String[] {"ch1.finished", "ch1.trust.hale", "ch1.opt.eavesdrop", "easy"}) {
			if (!flags.contains(flag)) {
				throw new AssertionError("not taken over from the first chapter: " + flag + " in " + flags);
			}
		}

		if (flags.contains("ch1.tmp.")) {
			throw new AssertionError("what was only for the moment was taken over: " + flags);
		}

		this.context.waitTicks(20);
		this.skip();
		server.runOnServer(s -> Voyage.leave(s.getPlayerList().getPlayers().getFirst()));
		this.until("the second chapter is not left", client -> !VoyageClient.active(), 200);

		try {
			if (!Files.readString(file, StandardCharsets.UTF_8).equals(OLD)) {
				throw new AssertionError("the second chapter wrote into the first one's file");
			}
		} catch (IOException error) {
			throw new AssertionError(error);
		}

		// The first chapter from the same screen, a mission of it once more.
		this.context.waitTicks(20);
		this.ui("chapters");
		this.context.waitTicks(10);
		this.ui("press", "missions.1");
		this.context.waitTicks(5);
		this.context.takeScreenshot("chapters_missions_1");
		this.ui("press", "mission.1");
		this.context.waitTicks(3);
		this.ui("press", "play");
		this.until("the first chapter does not begin from the choice of the chapter", client -> StoryClient.active(), 400);
		this.context.waitTicks(40);
		this.check(this.context.computeOnClient(client -> SaberMenuScreen.create(client, SaberMenuScreen.Tab.SABER) instanceof StoryMenuScreen), "the menu in the first chapter is not its own any more");
		this.context.setScreen(StoryMenuScreen::new);
		this.context.waitTicks(5);
		this.context.takeScreenshot("chapters_first_menu");
		this.context.setScreen(() -> null);
		this.context.waitTicks(5);
		int mission = server.computeOnServer(s -> Story.session(me).progress.mission);

		if (mission != 1) {
			throw new AssertionError("another mission of the first chapter: " + mission);
		}

		server.runOnServer(s -> Story.leave(s.getPlayerList().getPlayers().getFirst()));
		this.until("the first chapter is not left", client -> !StoryClient.active(), 200);
		this.context.waitTicks(20);

		// Into the second once more, so that there is something to come back to from the title screen.
		this.ui("chapters");
		this.context.waitTicks(10);
		this.ui("press", "go.2");
		this.until("the second chapter does not go on", client -> VoyageClient.active(), 200);
		this.context.waitTicks(30);
		this.skip();
	}

	private void skip() {
		for (int i = 0; i < 400 && this.context.computeOnClient(client -> FilmPlayer.running()); i++) {
			if (this.context.computeOnClient(client -> FilmPlayer.ageForTest()) > 22) {
				this.context.getInput().pressKey(org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE);
			}

			this.context.waitTick();
		}
	}

	private void check(boolean is, String problem) {
		if (!is) {
			throw new AssertionError(problem);
		}
	}

	private void ui(String... words) {
		String[] all = new String[words.length + 1];
		all[0] = "ui";
		System.arraycopy(words, 0, all, 1, words.length);
		SheetPlay.run(this.context, act -> {
			throw new AssertionError("not needed here");
		}, all);
	}

	private void until(String problem, Predicate<Minecraft> is, int ticks) {
		for (int i = 0; i < ticks; i++) {
			if (this.context.computeOnClient(client -> is.test(client))) {
				return;
			}

			this.context.waitTick();
		}

		this.context.takeScreenshot("chapters_failed");
		throw new AssertionError(problem);
	}
}
