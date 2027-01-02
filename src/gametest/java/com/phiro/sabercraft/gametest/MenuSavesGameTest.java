package com.phiro.sabercraft.gametest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.storage.LevelResource;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.ImmersionConfig;
import com.phiro.sabercraft.client.SaberCraftClient;
import com.phiro.sabercraft.client.character.CharacterConfig;
import com.phiro.sabercraft.client.lang.SaberLanguage;
import com.phiro.sabercraft.client.menu.MenuPages;
import com.phiro.sabercraft.client.menu.SaberMenuScreen;
import com.phiro.sabercraft.client.music.SaberMusic;
import com.phiro.sabercraft.client.music.StarWarsMusic;
import com.phiro.sabercraft.client.story.StoryClient;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.ui.SheetPlay;
import com.phiro.sabercraft.client.voyage.ui.Ink;
import com.phiro.sabercraft.client.voyage.ui.SheetScreen;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.story.Story;
import com.phiro.sabercraft.voyage.Voyage;

/**
 * Phase 34: the menu in the game with every kind of saved game: each chapter not begun, half way and over, in several sizes of the
 * window. Everything that only shows something is pressed, in every order that leads to a new page: no file may be different
 * afterwards. Beginning anew asks first, and then touches the chapter it is about alone. And whoever shuts the menu is back in the game.
 */
public class MenuSavesGameTest implements FabricClientGameTest {
	/** What really does something (the other things only show). */
	private static final String DOES = "go\\..*|play|ask\\.yes|level\\..*|leave|again|own|tongue\\..*|area\\..*|page\\..*|veil";
	private static final int[][] WINDOWS = {{1280, 720, 2}, {1920, 1080, 4}, {854, 480, 2}, {1280, 720, 3}};
	private ClientGameTestContext context;
	private final Set<String> ids = new TreeSet<>();
	/** Words that ended with dots on the pages of the chapters. */
	private final Set<String> cut = new TreeSet<>();

	private static String first(boolean over) {
		return "{\"format\": 1, \"chapter\": \"nightshade\", \"active\": false, \"mission\": " + (over ? 5 : 2) + ", \"step\": 0, \"completed\": " + (over ? "[0, 1, 2, 3, 4, 5]" : "[0, 1]")
				+ ", \"flags\": [\"trust.hale\"], \"journal\": [], \"finished\": " + over + ", \"captures\": 1}\n";
	}

	private static String second(boolean over) {
		StringBuilder quests = new StringBuilder();

		for (int i = 1; i <= 10; i++) {
			if (over || i < 3) {
				quests.append(i > 1 ? ", " : "").append("\"m").append(i).append("\": \"").append(over || i < 2 ? "done" : "town").append('"');
			}
		}

		return "{\"format\": 1, \"active\": false, \"started\": true, \"finished\": " + over + ", \"difficulty\": \"normal\", \"flags\": [\"falcon.landed\"], \"quests\": {" + quests + "}}\n";
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		int[] window = context.computeOnClient(client -> new int[] {client.getWindow().getWidth(), client.getWindow().getHeight()});
		String language = context.computeOnClient(client -> SaberLanguage.setting());
		context.runOnClient(client -> {
			client.options.renderDistance().set(4);
			client.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE;
			SaberLanguage.set(SaberLanguage.GERMAN);
		});
		// (What the classes before this one had on the screen is no part of it. Only a button with half its words is a fault wherever that was.)
		context.computeOnClient(client -> Ink.cutForTest()).stream().filter(words -> words.startsWith(Ink.BUTTON)).forEach(words -> this.cut.add("before: " + words));
		OsmaraMap.get().buildAll();

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			TestServerContext server = world.getServer();

			// (MENU_SAVES=room: only that part.)
			if ("room".equals(System.getenv("MENU_SAVES"))) {
				this.room(server);
				return;
			}

			UUID me = context.computeOnClient(client -> client.player.getUUID());
			Path folder = server.computeOnServer(s -> s.getWorldPath(LevelResource.ROOT).resolve("sabercraft").resolve("story"));
			Path one = folder.resolve(me + ".json");
			Path two = folder.resolve(me + ".ch2.json");
			int n = 0;

			for (int first = 0; first < 3; first++) {
				for (int second = 0; second < 3; second++) {
					// (The build server sees both new, both running, both finished; by hand all nine are looked at.)
					if (first != second && "true".equals(System.getenv("CI"))) {
						continue;
					}

					this.size(WINDOWS[n++ % WINDOWS.length]);
					this.put(one, first == 0 ? null : first(first == 2));
					this.put(two, second == 0 ? null : second(second == 2));
					this.looks(folder, first, second);
				}
			}

			SaberCraft.LOGGER.info("MENUSAVES all that was there: {}; too little room for {}", this.ids, this.cut);
			this.check(this.cut.isEmpty(), "words without room: " + String.join("; ", this.cut));
			this.size(WINDOWS[0]);
			this.put(one, first(false));
			this.put(two, second(false));
			this.anew(server, folder, one, two);
			this.room(server);
		}

		context.getInput().resizeWindow(window[0], window[1]);
		context.runOnClient(client -> {
			SaberLanguage.set(language);
			client.options.guiScale().set(0);
			client.resizeGui();
		});
	}

	/** All pages that only show something, by every way there. */
	private void looks(Path folder, int first, int second) {
		String state = "first " + first + ", second " + second;
		Map<String, String> before = this.files(folder);
		List<String> start = this.open(List.of());
		SaberCraft.LOGGER.info("MENUSAVES {}: {}", state, start);
		this.context.takeScreenshot("menusaves_" + first + second);
		this.check(start.contains("go.1") && start.contains("go.2"), state + ": a chapter cannot be begun or gone on with: " + start);
		this.check(start.contains("anew.1") == first > 0, state + ": beginning the first one anew: " + start);
		this.check(start.contains("anew.2") == second > 0, state + ": beginning the second one anew: " + start);

		Deque<List<String>> ways = new ArrayDeque<>();
		Set<String> seen = new HashSet<>();
		ways.add(List.of());
		int pages = 0;

		while (!ways.isEmpty() && pages < 60) {
			List<String> way = ways.poll();
			List<String> there = this.open(way);

			if (!seen.add(String.join(" ", new TreeSet<>(there)))) {
				continue;
			}

			pages++;
			this.ids.addAll(there);

			for (String language : List.of(SaberLanguage.ENGLISH, SaberLanguage.GERMAN)) {
				this.context.computeOnClient(client -> Ink.cutForTest()).forEach(words -> this.cut.add(state + ", " + way + ": " + words));
				this.context.runOnClient(client -> SaberLanguage.set(language));
				this.context.waitTicks(2);
			}


			if (!way.isEmpty() && way.getLast().startsWith("anew.")) {
				this.check(there.contains("ask.yes"), state + ": " + way + " does not ask first: " + there);
			}

			// (All missions of a chapter show the same page: the first and the last one of them.)
			List<String> missions = there.stream().filter(id -> id.startsWith("mission.")).toList();

			for (String id : way.size() > 2 ? List.<String>of() : there) {
				if (!id.matches(DOES) && (!missions.contains(id) || id.equals(missions.getFirst()) || id.equals(missions.getLast()))) {
					List<String> on = new ArrayList<>(way);
					on.add(id);
					ways.add(on);
				}
			}
		}

		this.check(!this.context.computeOnClient(client -> StoryClient.active() || VoyageClient.active()), state + ": looking has begun a chapter");
		this.check(before.equals(this.files(folder)), state + ": looking has changed a saved game");
		SaberCraft.LOGGER.info("MENUSAVES {}: {} pages looked at, no file touched", state, pages);

		// The same with the key and the mouse, and back into the game.
		this.shut();
		this.context.getInput().pressKey(options -> SaberCraftClient.CUSTOMIZE_KEY);
		this.context.waitTicks(12);
		this.check(this.context.computeOnClient(client -> SheetScreen.shown() != null), state + ": the key does not open the menu");

		if (second > 0) {
			this.ui("click", "missions.2");
		}

		for (int i = 0; i < 6 && this.context.computeOnClient(client -> client.gui.screen() != null); i++) {
			this.context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
			this.context.waitTicks(8);
		}

		this.check(this.context.computeOnClient(client -> client.gui.screen() == null && client.mouseHandler.isMouseGrabbed() && !client.gui.hud.isHidden()), state + ": not back in the game");
		double[] from = this.context.computeOnClient(client -> new double[] {client.player.getX(), client.player.getZ()});
		this.context.getInput().holdKeyFor(options -> options.keyUp, 8);
		double gone = this.context.computeOnClient(client -> Math.hypot(client.player.getX() - from[0], client.player.getZ() - from[1]));
		this.check(gone > 0.3, state + ": one cannot walk after the menu (" + gone + ")");
		this.check(before.equals(this.files(folder)), state + ": opening and shutting the menu has changed a saved game");
	}

	/** Beginning anew, with a yes: only that chapter begins. */
	private void anew(TestServerContext server, Path folder, Path one, Path two) {
		String second = this.read(two);
		this.open(List.of());
		this.ui("click", "anew.1");
		this.ui("click", "ask.yes");
		this.context.waitTicks(4);
		this.ui("click", "level.normal");
		this.until("the first chapter does not begin anew", client -> StoryClient.active(), 400);
		this.context.waitTicks(30);
		int mission = server.computeOnServer(s -> Story.session(s.getPlayerList().getPlayers().getFirst().getUUID()).progress.mission);
		this.check(mission == 0, "anew begins with mission " + mission);
		this.check(second.equals(this.read(two)), "beginning the first chapter anew has changed the second one's file");
		server.runOnServer(s -> Story.leave(s.getPlayerList().getPlayers().getFirst()));
		this.until("the first chapter is not left", client -> !StoryClient.active(), 200);
		this.context.waitTicks(20);
		String first = this.read(one);
		this.open(List.of());
		this.ui("click", "anew.2");
		this.ui("click", "ask.yes");
		this.context.waitTicks(4);
		SaberCraft.LOGGER.info("MENUSAVES second one anew: {}", this.shown());

		// (The first one is not over: what happened in it is asked.)
		for (int i = 0; i < 12 && !this.shown().contains("level.normal"); i++) {
			List<String> there = this.shown();
			this.ui("click", there.contains("ask.yes") ? "ask.yes" : i % 2 == 1 && there.contains("say.on") ? "say.on" : there.stream().filter(id -> id.startsWith("say.") && !id.equals("say.on")).findFirst().orElse("say.on"));
			this.context.waitTicks(3);
		}

		this.ui("click", "level.normal");
		this.until("the second chapter does not begin anew", client -> VoyageClient.active(), 600);
		this.context.waitTicks(20);
		String stands = server.computeOnServer(s -> String.valueOf(Voyage.session(s.getPlayerList().getPlayers().getFirst()).progress().quests));
		this.check(!stands.contains("m2"), "anew begins with " + stands);
		this.check(first.equals(this.read(one)), "beginning the second chapter anew has changed the first one's file");
		server.runOnServer(s -> Voyage.leave(s.getPlayerList().getPlayers().getFirst()));
		this.until("the second chapter is not left", client -> !VoyageClient.active(), 200);
	}

	/** Whatever one looks at in the areas of the menu: its words have room, in both languages and in every window. */
	private void room(TestServerContext server) {
		server.runCommand("item replace entity @a weapon.mainhand with minecraft:netherite_sword[minecraft:custom_model_data={strings:[\"sabercraft:skywalker\",\"sabercraft:blue\"]}]");
		this.context.waitTicks(5);
		String outfit = this.context.computeOnClient(client -> CharacterConfig.get().outfit);
		Set<String> cut = new TreeSet<>();
		int looked = 0;
		Ink.cutForTest();

		for (int[] window : WINDOWS) {
			// (The page of the window before is still open. While the window changes its size that page may be drawn
			// once as it was laid out before; what counts is how it stands there afterwards.)
			this.size(window);
			List<String> between = this.context.computeOnClient(client -> Ink.cutForTest());
			this.context.waitTicks(3);
			String after = "the open page in the new window " + window[0] + "x" + window[1] + "@" + window[2] + ": ";
			boolean small = window[0] == 854;
			List<String> stays = this.context.computeOnClient(client -> Ink.cutForTest());
			stays.stream().filter(words -> !(small && words.matches("(?s).* \\(\\d+ x \\d+\\)"))).forEach(words -> cut.add(after + words));
			SaberCraft.LOGGER.info("MENUSAVES {} while it changed {}, afterwards {}", after, between, stays);

			for (String language : List.of(SaberLanguage.GERMAN, SaberLanguage.ENGLISH)) {
				// (The build server: each window in one of the two.)
				if ("true".equals(System.getenv("CI")) && language.equals(SaberLanguage.GERMAN) == (window[2] == 2)) {
					continue;
				}

				this.context.runOnClient(client -> SaberLanguage.set(language));

				// (Two pages stand differently with another setting: the music with files of one's own, and what is shown
				// while the ships' rooms are drawn plainly.)
				List<SaberMenuScreen.Tab> pages = new ArrayList<>(List.of(SaberMenuScreen.Tab.values()));
				pages.add(SaberMenuScreen.Tab.MUSIC);
				pages.add(SaberMenuScreen.Tab.DISPLAY);

				for (int page = 0; page < pages.size(); page++) {
					SaberMenuScreen.Tab tab = pages.get(page);
					boolean other = page >= SaberMenuScreen.Tab.values().length;
					this.context.runOnClient(client -> {
						ImmersionConfig.get().musicMode = other ? ImmersionConfig.MODE_STARWARS : ImmersionConfig.MODE_SABERCRAFT;
						ImmersionConfig.get().shipInteriorDetail = !other;
						SaberMenuScreen.open(client, tab);
					});
					this.context.waitTicks(2);

					for (int i = 0; ; i++) {
						int number = i;

						if (!this.context.computeOnClient(client -> client.gui.screen() instanceof SaberMenuScreen menu && menu.chooseForTest(number))) {
							break;
						}

						this.context.waitTicks(1);
						looked++;
					}

					// (Every setting with each of its values beside its name, not only with the one that is set.)
					for (int i = 0; ; i++) {
						int number = i;

						if (!this.context.computeOnClient(client -> client.gui.screen() instanceof SaberMenuScreen menu && menu.showForTest(number))) {
							break;
						}

						this.context.waitTicks(1);
						looked++;
					}

					String where = language + " " + window[0] + "x" + window[1] + "@" + window[2] + " " + tab.id() + (other ? " (other)" : "") + ": ";
					// (In the smallest window descriptions may end with dots: under the mouse they are there as a whole.)
					boolean least = window[0] == 854;
					this.context.computeOnClient(client -> Ink.cutForTest()).stream().filter(words -> !(least && words.matches("(?s).* \\(\\d+ x \\d+\\)")))
							.forEach(words -> cut.add(where + words));

					if (System.getenv("MENU_SAVES_LOOK") != null) {
						this.context.takeScreenshot("room-" + tab.id() + (other ? "-other" : "") + "-" + window[0] + "-" + window[2] + "-" + language.substring(0, 2));
					}
				}
			}
		}

		this.context.runOnClient(client -> {
			CharacterConfig.get().outfit = outfit;
			ImmersionConfig.get().musicMode = ImmersionConfig.MODE_SABERCRAFT;
			ImmersionConfig.get().shipInteriorDetail = true;
		});
		this.shut();
		SaberCraft.LOGGER.info("MENUSAVES room: {} things looked at, too little room for {}", looked, cut);
		// (And everything that is called something has a name: what no language knows would stand there as nothing.)
		List<String> nameless = new ArrayList<>(SaberLanguage.askedInVainForTest());

		for (String language : List.of(SaberLanguage.GERMAN, SaberLanguage.ENGLISH)) {
			Stream.concat(Stream.of(SaberMusic.Mood.values()).map(mood -> "mood." + mood.folder()), Stream.of(StarWarsMusic.Situation.values()).map(each -> "situation." + each.folder()))
					.map(each -> "sabercraft.music." + each).filter(key -> !SaberLanguage.hasForTest(language, key)).forEach(nameless::add);
		}

		this.check(nameless.isEmpty(), "no text for " + nameless);
		this.check(cut.isEmpty(), "words without room: " + String.join("; ", cut));
	}

	/** The menu opened at the story, and these things pressed one after the other: what is there then. */
	private List<String> open(List<String> way) {
		this.shut();
		this.context.runOnClient(client -> MenuPages.open("story"));
		this.context.waitTicks(way.isEmpty() ? 14 : 4);

		for (String id : way) {
			this.ui("press", id);
		}

		return this.shown();
	}

	private List<String> shown() {
		return this.context.computeOnClient(client -> SheetScreen.shown() == null ? List.of() : List.copyOf(SheetScreen.shown().boxesForTest()));
	}

	private void shut() {
		this.context.runOnClient(client -> client.gui.setScreen(null));
		this.context.waitTicks(2);
	}

	private void size(int[] window) {
		this.context.getInput().resizeWindow(window[0], window[1]);
		this.context.runOnClient(client -> {
			client.options.guiScale().set(window[2]);
			client.resizeGui();
		});
		this.context.waitTicks(5);
	}

	private void put(Path file, String text) {
		try {
			Files.createDirectories(file.getParent());

			if (text == null) {
				Files.deleteIfExists(file);
			} else {
				Files.writeString(file, text, StandardCharsets.UTF_8);
			}
		} catch (IOException error) {
			throw new AssertionError(error);
		}
	}

	private String read(Path file) {
		try {
			return Files.readString(file, StandardCharsets.UTF_8);
		} catch (IOException error) {
			throw new AssertionError(error);
		}
	}

	private Map<String, String> files(Path folder) {
		Map<String, String> all = new TreeMap<>();

		try (var list = Files.list(folder)) {
			list.filter(Files::isRegularFile).forEach(file -> all.put(file.getFileName().toString(), this.read(file)));
		} catch (IOException error) {
			throw new AssertionError(error);
		}

		return all;
	}

	private void ui(String... words) {
		SheetPlay.menu(this.context, words);
	}

	private void check(boolean is, String problem) {
		if (!is) {
			throw new AssertionError(problem);
		}
	}

	private void until(String problem, Predicate<Minecraft> is, int ticks) {
		for (int i = 0; i < ticks; i++) {
			if (this.context.computeOnClient(client -> is.test(client))) {
				return;
			}

			this.context.waitTick();
		}

		throw new AssertionError(problem);
	}
}
