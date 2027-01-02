package com.phiro.sabercraft.gametest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.CameraType;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.lang.SaberLanguage;

/**
 * Plays scripts of the first chapter in the real game, as {@link VoyageGameTest} does with the second
 * ({@code NIGHT_PLAY}: their names in {@code assets/sabercraft-gametest/night}, or paths, split by commas).
 */
public class NightGameTest implements FabricClientGameTest {
	/** What every test run plays. */
	private static final List<String> SHORT = List.of("onward");

	@Override
	public void runTest(ClientGameTestContext context) {
		context.runOnClient(client -> {
			client.options.renderDistance().set(8);
			client.options.setCameraType(CameraType.FIRST_PERSON);
			client.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE;
		});
		List<String[]> scripts = scripts();

		if (scripts.isEmpty()) {
			return;
		}

		int[] window = context.computeOnClient(client -> new int[] {client.getWindow().getWidth(), client.getWindow().getHeight(), client.options.guiScale().get()});
		String language = context.computeOnClient(client -> SaberLanguage.setting());

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(60);
			NightPlay play = new NightPlay(context, world.getServer());
			List<String> failures = new ArrayList<>();

			for (String[] script : scripts) {
				try {
					play.play(script[0], script[1]);
					SaberCraft.LOGGER.info("PLAY {} done", script[0]);
				} catch (AssertionError | RuntimeException error) {
					SaberCraft.LOGGER.error("PLAY {} failed", script[0], error);
					failures.add(String.valueOf(error.getMessage()));
				}
			}

			play.leave();

			if (!failures.isEmpty()) {
				throw new AssertionError(String.join("\n", failures));
			}
		} finally {
			// (Whatever comes next finds the window and the language as they were.)
			context.getInput().resizeWindow(window[0], window[1]);
			context.runOnClient(client -> {
				client.options.guiScale().set(window[2]);
				client.resizeGui();
				SaberLanguage.set(language);
			});
		}
	}

	private static List<String[]> scripts() {
		String wanted = System.getenv().getOrDefault("NIGHT_PLAY", "");
		List<String[]> scripts = new ArrayList<>();
		Path folder = FabricLoader.getInstance().getModContainer("sabercraft-gametest").orElseThrow().findPath("assets/sabercraft-gametest/night").orElse(null);

		try {
			for (String name : wanted.isEmpty() ? SHORT : List.of(wanted.split(","))) {
				Path file = name.contains("/") ? Path.of(name) : folder.resolve(name + ".play");
				scripts.add(new String[] {file.getFileName().toString().replace(".play", ""), Files.readString(file, StandardCharsets.UTF_8)});
			}
		} catch (IOException error) {
			throw new AssertionError("no such play: " + wanted, error);
		}

		return scripts;
	}
}
