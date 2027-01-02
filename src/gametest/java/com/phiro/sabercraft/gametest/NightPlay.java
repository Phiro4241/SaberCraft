package com.phiro.sabercraft.gametest;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;

import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.interior.ArrivalFilm;
import com.phiro.sabercraft.client.lang.SaberLanguage;
import com.phiro.sabercraft.client.story.StoryCinema;
import com.phiro.sabercraft.client.story.StoryClient;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.network.StoryActionPayload;
import com.phiro.sabercraft.story.Figure;
import com.phiro.sabercraft.story.Story;
import com.phiro.sabercraft.story.StorySession;
import com.phiro.sabercraft.story.StoryTesting;

/**
 * A script of the first chapter: one command a line, or several split by semicolons ({@code #}: a remark).
 *
 * <pre>
 * lang de | frame 1440 810 3 | wait 20 | hud on/off | view first/back/front | cmd give ...
 * enter 3 m4.brief [flag,flag]      the story goes on at that step (missions count from 0)
 * flags a,b | unseen | armour | saber | step m4.brief 20 (waits for it) | finish (the step is done) | leave
 * at 36.5 20 -4 180 4               the player there, in the ship of the step; f: before it, aboard the Falcon; d: the destroyer
 * cam 36.5 21 -4 180 4 | cam @hale 0.6 0.1 1.6 | cam off      a camera of its own (to the left of a figure, up, before it)
 * look @hale                        the player looks there
 * shot name | strip name 8 5 | reel name 20     a picture, one every so many ticks, a film from its beginning to its end
 * film 100 (waits for one) | skip | played 200 (waits for its end) | until flag 200
 * talk m1_briefing | converse [n] (answers until nobody speaks) | answer 1 | line 40 (waits until somebody speaks)
 * figures                           tells who is there
 * mouse left 2 | press key.sabercraft.push 2 | fx bolt#ff3020 0.6 3 (an effect so large, so far before the eyes)
 * </pre>
 */
final class NightPlay {
	private final ClientGameTestContext context;
	private final TestServerContext server;
	private final UUID self;
	private int width = 1440;
	private int height = 810;

	NightPlay(ClientGameTestContext context, TestServerContext server) {
		this.context = context;
		this.server = server;
		this.self = context.computeOnClient(client -> client.player.getUUID());

		for (String command : new String[] {"gamerule advance_time false", "gamerule advance_weather false", "gamerule spawn_mobs false", "weather clear", "time set day", "difficulty normal",
				"gamerule send_command_feedback false", "recipe give @a *", "gamemode survival @a"}) {
			server.runCommand(command);
		}
	}

	void play(String name, String text) {
		int number = 0;

		for (String line : text.split("\n")) {
			number++;

			if (line.isBlank() || line.startsWith("#")) {
				continue;
			}

			for (String command : line.split(";")) {
				if (command.isBlank()) {
					continue;
				}

				SaberCraft.LOGGER.info("PLAY {} {}: {}", name, number, command.strip());

				try {
					this.run(command.strip());
				} catch (AssertionError | RuntimeException error) {
					this.shot("failed_" + name + "_" + number);
					throw new AssertionError(name + ", line " + number + " (" + command.strip() + "): " + error, error);
				}
			}
		}
	}

	private void run(String command) {
		String[] words = command.split("\\s+");
		String first = words.length > 1 ? words[1] : "";

		switch (words[0]) {
			case "lang" -> this.context.runOnClient(client -> SaberLanguage.set(first.equals("de") ? SaberLanguage.GERMAN : SaberLanguage.ENGLISH));
			case "frame" -> {
				this.width = Integer.parseInt(first);
				this.height = Integer.parseInt(words[2]);
				this.context.getInput().resizeWindow(this.width, this.height);
				this.context.runOnClient(client -> {
					client.options.guiScale().set((int) number(words, 3, 0));
					client.resizeGui();
				});
				this.context.waitTicks(3);
			}
			case "wait" -> this.context.waitTicks((int) number(words, 1, 20));
			// pace name [ticks]: how long a tick with its picture takes there (run alone, every picture painted)
			case "pace" -> {
				this.context.runOnClient(client -> {
					client.options.framerateLimit().set(260);
					client.options.enableVsync().set(false);
				});
				this.context.waitTicks(25);
				int sum = 0;
				int times = (int) number(words, 2, 4);

				for (int i = 0; i < times; i++) {
					this.context.waitTicks(20);
					sum += this.context.computeOnClient(net.minecraft.client.Minecraft::getFps);
				}

				SaberCraft.LOGGER.info("NIGHT pace {} {} ms ({} quads)", first, String.format(java.util.Locale.ROOT, "%.1f", 1000.0 * times / Math.max(1, sum)),
						this.context.computeOnClient(client -> com.phiro.sabercraft.client.interior.InteriorScene.lastQuads()));
			}
			case "hud" -> this.context.runOnClient(client -> {
				if (client.gui.hud.isHidden() != first.equals("off")) {
					client.gui.hud.toggle();
				}
			});
			case "view" -> this.context.runOnClient(client -> client.options.setCameraType(first.equals("back") ? CameraType.THIRD_PERSON_BACK : first.equals("front") ? CameraType.THIRD_PERSON_FRONT
					: CameraType.FIRST_PERSON));
			case "cmd" -> this.server.runCommand(command.substring(4));
			case "enter" -> {
				this.enter(Integer.parseInt(first), words[2]);

				if (words.length > 3) {
					this.flags(words[3]);
				}
			}
			case "leave" -> this.leave();
			// saves folder: every saved game in there is gone on with as a player would
			case "saves" -> this.saves(Path.of(first));
			case "flags" -> this.flags(first);
			case "unseen" -> this.server.runOnServer(s -> StoryTesting.unseen(this.session(s), 100000));
			case "armour" -> this.server.runOnServer(s -> StoryTesting.putOnArmour(this.session(s)));
			case "saber" -> this.server.runCommand("item replace entity @a weapon.mainhand with minecraft:netherite_sword[minecraft:custom_model_data={strings:[\"sabercraft:skywalker\",\"sabercraft:blue\"]}]");
			case "step" -> this.until(number(words, 2, 20) * 20.0, "step " + first, () -> first.equals(this.on(s -> this.session(s) == null ? "" : StoryTesting.step(this.session(s)))));
			case "until" -> this.until(number(words, 2, 200), first, () -> this.on(s -> this.session(s) != null && this.session(s).has(first)));
			case "finish" -> {
				this.server.runOnServer(s -> StoryTesting.finishStep(this.session(s)));
				this.context.waitTicks(5);
			}
			case "at" -> {
				int from = first.matches("[fd]:.*") || first.equals("f") || first.equals("d") ? 2 : 1;
				Vec3 at = this.place(words, 1);
				this.server.runCommand(String.format(Locale.ROOT, "execute in sabercraft:ship_interiors run tp @a %.3f %.3f %.3f %.1f %.1f", at.x, at.y, at.z, number(words, from + 3, 0), number(words, from + 4, 0)));
				this.context.waitTicks(8);
			}
			case "cam" -> this.camera(words);
			case "look" -> {
				Vec3 at = this.who(first.substring(1)).add(0.0, 1.5, 0.0);
				this.server.runOnServer(s -> this.me(s).lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, at));
				this.context.waitTicks(3);
			}
			case "shot" -> this.shot(first);
			case "strip" -> {
				for (int i = 0; i < (int) number(words, 2, 8); i++) {
					this.shot(first + "_" + (char) ('a' + i / 26) + (char) ('a' + i % 26));
					this.context.waitTicks((int) number(words, 3, 5));
				}
			}
			case "reel" -> this.reel(first, (int) number(words, 2, 20));
			// ui click go.2: the screens both chapters share (see SheetPlay);  music: what is heard;  second flag,flag: the second chapter goes on, and these are known there
			case "ui" -> com.phiro.sabercraft.client.voyage.ui.SheetPlay.menu(this.context, java.util.Arrays.copyOfRange(words, 1, words.length));
			case "music" -> SaberCraft.LOGGER.info("NIGHT music {} {}", first, this.context.computeOnClient(client -> com.phiro.sabercraft.client.music.StoryMusic.levelsForTest()));
			case "second" -> {
				this.until(600, "the second chapter", () -> this.on(s -> com.phiro.sabercraft.voyage.Voyage.session(this.me(s)) != null));
				var flags = this.on(s -> java.util.Set.copyOf(com.phiro.sabercraft.voyage.Voyage.session(this.me(s)).progress().flags));
				SaberCraft.LOGGER.info("NIGHT second {}", flags);

				for (String flag : first.split(",")) {
					if (flag.startsWith("!") ? flags.contains(flag.substring(1)) : !flags.contains(flag)) {
						throw new AssertionError("in the second chapter: " + flag + " does not hold: " + flags);
					}
				}
			}
			case "film" -> this.until(number(words, 1, 200), "a film", () -> this.film() != null);
			case "played" -> this.until(number(words, 1, 1200), "the film's end", () -> this.film() == null);
			case "skip" -> {
				String film = this.film();

				if (film != null) {
					this.context.runOnClient(client -> StoryClient.send(StoryActionPayload.SKIP, film, 0));
					this.context.runOnClient(client -> StoryCinema.skipForTest());
				}

				this.context.waitTicks(5);
			}
			case "talk" -> {
				this.server.runOnServer(s -> this.session(s).talk(first, null));
				this.context.waitTicks(10);
			}
			case "line" -> this.until(number(words, 1, 100), "a line", () -> !this.on(s -> this.session(s) == null ? "" : StoryTesting.line(this.session(s))).isEmpty());
			case "answer" -> {
				this.context.runOnClient(client -> StoryClient.send(StoryActionPayload.ANSWER, "", (int) number(words, 1, -1)));
				this.context.waitTicks(6);
			}
			case "converse" -> this.converse((int) number(words, 1, 0));
			case "close" -> {
				this.context.runOnClient(client -> client.gui.setScreen(null));
				this.context.waitTicks(3);
			}
			case "key" -> this.context.getInput().holdKeyFor(org.lwjgl.glfw.GLFW.GLFW_KEY_A + first.charAt(0) - 'a', (int) number(words, 2, 2));
			case "mouse" -> this.context.getInput().holdMouseFor(first.equals("right") ? 1 : 0, (int) number(words, 2, 2));
			case "press" -> this.context.getInput().holdKeyFor(options -> java.util.Arrays.stream(options.keyMappings).filter(key -> key.getName().endsWith(first)).findFirst().orElseThrow(), (int) number(words, 2, 2));
			case "fx" -> this.context.runOnClient(client -> com.phiro.sabercraft.client.voyage.VoyageEffects.show(first, client.player.getEyePosition().add(client.player.getLookAngle().scale(number(words, 3, 3.0))), number(words, 2, 1.0)));
			// (A stroke takes the last opponent to half of her strength, or to her last quarter.)
			case "half" -> this.server.runOnServer(s -> StoryTesting.halfStrength(this.session(s), this.session(s).figure("shadow"), this.me(s)));
			case "last" -> this.server.runOnServer(s -> StoryTesting.lastStrength(this.session(s), this.session(s).figure("shadow"), this.me(s)));
			case "figures" -> SaberCraft.LOGGER.info("PLAY figures {}", this.<String>on(s -> {
				StringBuilder names = new StringBuilder();

				for (Figure figure : this.session(s).figures) {
					names.append(String.format(Locale.ROOT, " %s(%.1f %.1f %.1f)", figure.key, figure.position().x, figure.position().y, figure.position().z));
				}

				return names.toString();
			}));
			default -> throw new IllegalArgumentException("what is " + words[0]);
		}
	}

	private static double number(String[] words, int index, double other) {
		return index < words.length ? Double.parseDouble(words[index]) : other;
	}

	/** A place as it is written from that word on: {@code 36 20 -4}, {@code f 3 4 5} aboard the Falcon. */
	private Vec3 place(String[] words, int from) {
		boolean falcon = words[from].equals("f");
		int at = words[from].equals("f") || words[from].equals("d") ? from + 1 : from;
		BlockPos origin = this.on(s -> falcon ? this.session(s).falcon : this.session(s).destroyer);
		return new Vec3(number(words, at, 0), number(words, at + 1, 0), number(words, at + 2, 0)).add(Vec3.atLowerCornerOf(origin));
	}

	/** Where somebody of the story stands (world space). */
	private Vec3 who(String key) {
		return this.on(s -> {
			StorySession session = this.session(s);
			Figure figure = session.figure(key);

			if (figure == null) {
				throw new AssertionError("nobody is " + key);
			}

			return figure.position().add(Vec3.atLowerCornerOf(session.origin(figure.ship)));
		});
	}

	private void camera(String[] words) {
		if (words[1].equals("off")) {
			this.context.runOnClient(client -> FilmPlayer.cameraForTest(null));
			return;
		}

		ArrivalFilm.Shot shot;

		if (words[1].startsWith("@")) {
			String key = words[1].substring(1);
			Vec3 feet = this.who(key);
			double yaw = Math.toRadians(this.on(s -> (double) this.session(s).figure(key).yaw));
			Vec3 ahead = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
			Vec3 left = new Vec3(ahead.z, 0.0, -ahead.x);
			Vec3 eye = feet.add(0.0, number(words, 5, 1.45), 0.0);
			Vec3 from = eye.add(left.scale(number(words, 2, 0.6))).add(0.0, number(words, 3, 0.1), 0.0).add(ahead.scale(number(words, 4, 1.6)));
			Vec3 way = eye.subtract(from);
			shot = new ArrivalFilm.Shot(from, (float) Math.toDegrees(Math.atan2(-way.x, way.z)), (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())));
		} else {
			int from = words[1].equals("f") || words[1].equals("d") ? 2 : 1;
			shot = new ArrivalFilm.Shot(this.place(words, 1), (float) number(words, from + 3, 0), (float) number(words, from + 4, 0));
		}

		this.context.runOnClient(client -> FilmPlayer.cameraForTest(shot));
		this.context.waitTicks(3);
	}

	private void reel(String name, int every) {
		int next = 0;

		for (int i = 0; i < 4000 && this.film() != null; i++) {
			int age = this.context.computeOnClient(client -> StoryCinema.ageForTest());

			if (age >= next || age < next - every) {
				next = age - age % every + every;
				this.shot(name + "_" + String.format(Locale.ROOT, "%04d", age));
			}

			this.context.waitTick();
		}
	}

	private @Nullable String film() {
		return this.context.computeOnClient(client -> StoryCinema.filmForTest());
	}

	private void until(double ticks, String what, java.util.function.BooleanSupplier there) {
		for (int i = 0; i < ticks; i++) {
			if (there.getAsBoolean()) {
				return;
			}

			this.context.waitTick();
		}

		throw new AssertionError("not within " + ticks + " ticks: " + what);
	}

	private void shot(String name) {
		if (Sparse.used()) {
			Sparse.full(true);
			this.context.waitTicks(2);
		}

		this.context.runOnClient(client -> {
			client.gui.hud.getChat().clearMessages(false);
			client.gui.toastManager().clear();
		});
		this.context.takeScreenshot(TestScreenshotOptions.of(name).withSize(this.width, this.height));
		Sparse.full(false);
	}

	private void enter(int mission, String step) {
		if (this.on(s -> this.session(s) != null)) {
			this.leave();
		}

		this.server.runOnServer(s -> StoryTesting.fileAt(s, this.self, mission, step));
		this.context.runOnClient(client -> StoryClient.send(StoryActionPayload.CONTINUE, "", 0));
		this.until(200, "the story at " + step, () -> step.equals(this.on(s -> this.session(s) == null ? "" : StoryTesting.step(this.session(s)))));
		this.context.waitTicks(20);
	}

	void leave() {
		this.context.runOnClient(client -> {
			FilmPlayer.cameraForTest(null);
			StoryClient.send(StoryActionPayload.LEAVE, "", 0);
		});
		this.context.waitTicks(40);
	}

	/** Files of earlier versions, put where the player's own is: each goes on at its step, with all that was known. */
	private void saves(Path folder) {
		List<Path> files;

		try (var all = Files.list(folder)) {
			files = all.filter(file -> file.toString().endsWith(".json")).sorted().toList();
		} catch (IOException error) {
			throw new UncheckedIOException(error);
		}

		List<String> wrong = new ArrayList<>();

		for (Path file : files) {
			if (this.on(s -> this.session(s) != null)) {
				this.leave();
			}

			com.google.gson.JsonObject was;

			try {
				was = com.google.gson.JsonParser.parseString(Files.readString(file)).getAsJsonObject();
				Path to = this.on(s -> s.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("sabercraft").resolve("story").resolve(this.self + ".json"));
				Files.createDirectories(to.getParent());
				Files.writeString(to, Files.readString(file));
			} catch (IOException error) {
				throw new UncheckedIOException(error);
			}

			String name = file.getFileName().toString();
			String step = was.get("stepId").getAsString();
			this.context.runOnClient(client -> StoryClient.send(StoryActionPayload.CONTINUE, "", 0));

			for (int i = 0; i < 100 && this.on(s -> this.session(s) == null); i++) {
				this.context.waitTicks(2);
			}

			this.context.waitTicks(30);
			String now = this.on(s -> {
				StorySession session = this.session(s);

				if (session == null) {
					return "not in the story";
				}

				List<String> lost = new ArrayList<>();
				was.getAsJsonArray("flags").forEach(flag -> {
					if (!session.has(flag.getAsString())) {
						lost.add(flag.getAsString());
					}
				});
				boolean stands = this.me(s).isAlive() && this.me(s).level().dimension().identifier().getPath().equals("ship_interiors");
				String at = StoryTesting.step(session);
				return (at.equals(step) ? "" : "at " + at + " ") + (lost.isEmpty() ? "" : "lost " + lost + " ") + (stands ? "" : "not aboard ");
			});
			SaberCraft.LOGGER.info("NIGHT saved {} ({}): {}", name, step, now.isEmpty() ? "goes on" : now);

			if (!now.isEmpty()) {
				wrong.add(name + ": " + now);
			}
		}

		SaberCraft.LOGGER.info("NIGHT saves: {} looked at, {} wrong", files.size(), wrong.size());

		if (!wrong.isEmpty()) {
			throw new AssertionError("saved games that do not go on: " + String.join("; ", wrong));
		}
	}

	private void flags(String flags) {
		this.server.runOnServer(s -> {
			for (String flag : flags.split(",")) {
				this.session(s).set(flag);
			}
		});
	}

	private void converse(int choice) {
		for (int i = 0; i < 120; i++) {
			if (this.on(s -> this.session(s) == null || StoryTesting.line(this.session(s)).isEmpty())) {
				return;
			}

			int answers = this.on(s -> StoryTesting.answers(this.session(s)).size());
			this.context.runOnClient(client -> StoryClient.send(StoryActionPayload.ANSWER, "", answers > 0 ? Math.min(choice, answers - 1) : -1));
			this.context.waitTicks(3);
		}
	}

	private @Nullable StorySession session(MinecraftServer server) {
		ServerPlayer player = this.me(server);
		return player == null ? null : Story.sessionForTest(player).orElse(null);
	}

	private <T> T on(Function<MinecraftServer, T> what) {
		return this.server.computeOnServer(what::apply);
	}

	private @Nullable ServerPlayer me(MinecraftServer server) {
		return server.getPlayerList().getPlayer(this.self);
	}
}
