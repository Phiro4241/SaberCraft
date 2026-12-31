package com.phiro.sabercraft.gametest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: plays the scripts under {@code assets/sabercraft-gametest/play} (see {@link VoyagePlay}).
 * Together they play all of chapter 2 in every way it can go, which takes hours, so without being
 * asked it plays a short choice of them, {@link #SHORT}. {@code VOYAGE_PLAY} plays others instead:
 * {@code all}, names of them, a file, or the commands themselves.
 */
public class VoyageGameTest implements FabricClientGameTest {
	/** The menu's chapters, a mission from its first to its last stage with its boss, a side quest's end, the ways of the town, how a film is skipped, and what is checked without playing. */
	private static final List<String> SHORT = List.of("u_chapters", "m3b", "u_replay", "u_skip", "c_rules", "checks");

	@Override
	public void runTest(ClientGameTestContext context) {
		int distance = Integer.parseInt(System.getenv().getOrDefault("PLANET_DISTANCE", "10"));
		context.runOnClient(client -> {
			client.options.renderDistance().set(distance);
			client.options.setCameraType(CameraType.FIRST_PERSON);
			client.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE;
		});
		OsmaraMap.get().buildAll();
		FilmWatch.init();
		VoyageAudit.init();
		com.phiro.sabercraft.voyage.RoomLog.init();
		VoyageJumps.init();

		// (Reckoned without the world: whoever loses the way in the sortie finds back.)
		List<String> astray = new ArrayList<>();

		String only = System.getenv().getOrDefault("VOYAGE_PLAY", "");

		if ((only.isEmpty() || only.contains("r_stray")) && com.phiro.sabercraft.client.voyage.flight.StrayCheck.all(astray::add) > 0) {
			throw new AssertionError(String.join("\n", astray.stream().filter(line -> line.startsWith("FAULT")).toList()));
		}

		// (Every recorded line has its words, its file and its time.)
		List<String> spoken = new ArrayList<>();

		if ((only.isEmpty() || only.contains("r_voices")) && com.phiro.sabercraft.voyage.force.VoiceCheck.all(spoken::add) > 0) {
			throw new AssertionError(String.join("\n", spoken));
		}

		// (The large ones glide, whatever the frame rate.)
		List<String> clock = new ArrayList<>();

		if ((only.isEmpty() || only.contains("r_rise")) && com.phiro.sabercraft.client.voyage.ClockCheck.all(clock::add) > 0) {
			throw new AssertionError(String.join("\n", clock));
		}

		// (And nobody flies through a hull, or through the walls of the wreck.)
		List<String> lanes = new java.util.ArrayList<>();

		if ((only.isEmpty() || only.contains("r_stray")) && com.phiro.sabercraft.client.voyage.flight.LaneCheck.all(lanes::add) > 0) {
			throw new AssertionError(String.join("\n", lanes));
		}

		// (And one hits what flies across in front of one.)
		if ((only.isEmpty() || only.contains("r_stray")) && com.phiro.sabercraft.client.voyage.flight.AimCheck.all(lanes::add) > 0) {
			throw new AssertionError(String.join("\n", lanes.stream().filter(line -> line.startsWith("FAULT")).toList()));
		}

		// (And nothing stands in a passage.)
		if ((only.isEmpty() || only.contains("checks")) && com.phiro.sabercraft.voyage.PastCheck.all(lanes::add) > 0) {
			throw new AssertionError(String.join("\n", lanes));
		}

		// (VOYAGE_LAND: an ordinary overworld instead of the flat one of tests, to compare with.)
		TestSingleplayerContext[] world = {context.worldBuilder().setUseConsistentSettings(System.getenv("VOYAGE_LAND") == null).create()};

		try {
			context.waitTicks(20);
			VoyagePlay play = new VoyagePlay(context, world[0].getServer(), () -> {
				TestWorldSave save = world[0].getWorldSave();
				world[0].close();
				context.waitTicks(10);
				world[0] = save.open();
				return world[0].getServer();
			});
			List<String> failures = new ArrayList<>();

			for (String[] script : scripts()) {
				try {
					play.play(script[0], script[1]);
					SaberCraft.LOGGER.info("PLAY {} done", script[0]);
				} catch (AssertionError error) {
					SaberCraft.LOGGER.error("PLAY {} failed", script[0], error);
					failures.add(error.getMessage());
				}
			}

			world[0].getServer().runOnServer(server -> com.phiro.sabercraft.voyage.Voyage.leave(server.getPlayerList().getPlayers().getFirst()));
			context.waitTicks(20);

			if (!failures.isEmpty()) {
				throw new AssertionError(String.join("\n", failures));
			}
		} finally {
			world[0].close();
		}
	}

	private static List<String[]> scripts() {
		String wanted = System.getenv().getOrDefault("VOYAGE_PLAY", "");
		List<String[]> scripts = new ArrayList<>();
		Path folder = FabricLoader.getInstance().getModContainer("sabercraft-gametest").orElseThrow().findPath("assets/sabercraft-gametest/play").orElse(null);

		try {
			if (wanted.equals("all")) {
				try (Stream<Path> files = Files.list(folder)) {
					for (Path file : files.filter(f -> !f.getFileName().toString().startsWith("net")).sorted().toList()) {
						scripts.add(new String[] {file.getFileName().toString().replace(".play", ""), Files.readString(file, StandardCharsets.UTF_8)});
					}
				}
			} else if (wanted.contains(" ") || wanted.contains("\n")) {
				scripts.add(new String[] {"inline", wanted});
			} else {
				for (String name : wanted.isEmpty() ? SHORT : List.of(wanted.split(","))) {
					Path file = name.contains("/") ? Path.of(name) : folder.resolve(name + ".play");
					scripts.add(new String[] {file.getFileName().toString().replace(".play", ""), Files.readString(file, StandardCharsets.UTF_8)});
				}
			}
		} catch (IOException error) {
			throw new AssertionError("no such play: " + wanted, error);
		}

		return scripts;
	}
}
