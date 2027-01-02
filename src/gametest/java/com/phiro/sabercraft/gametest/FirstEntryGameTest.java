package com.phiro.sabercraft.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.lwjgl.glfw.GLFW;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.lang.SaberLanguage;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.ui.SheetPlay;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Voyage;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: the very first way into the second chapter, by somebody who never played the first one:
 * nothing of the planet is computed yet. Neither the server nor the picture may stand still for it.
 */
public class FirstEntryGameTest implements FabricClientGameTest {
	/** The longest a tick of the server may take while one goes in (milliseconds; a slow machine in a test has it hard enough). */
	private static final long MOST = 1500L;
	private static volatile long began;
	private static final List<String> SLOW = java.util.Collections.synchronizedList(new ArrayList<>());
	private static volatile long worst;

	@Override
	public void runTest(ClientGameTestContext context) {
		context.runOnClient(client -> {
			client.options.renderDistance().set(10);
			client.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE;
			SaberLanguage.set(SaberLanguage.GERMAN);
		});
		long[] from = {0L};
		ServerTickEvents.START_SERVER_TICK.register(server -> from[0] = System.nanoTime());
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			long took = (System.nanoTime() - from[0]) / 1_000_000L;

			if (began > 0L && took > 100L) {
				SLOW.add(took + " ms at " + (System.currentTimeMillis() - began) + " ms");
				worst = Math.max(worst, took);
			}
		});

		Thread watch = watch(from);

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			SheetPlay.Server none = act -> { };
			SheetPlay.run(context, none, new String[] {"ui", "chapters"});
			context.waitTicks(20);
			context.takeScreenshot("first_choice");
			SheetPlay.run(context, none, new String[] {"ui", "press", "go.2"});
			// (The first chapter is not over in a new world: asked whether one goes all the same.)
			context.waitTicks(10);
			context.takeScreenshot("first_early");
			SheetPlay.run(context, none, new String[] {"ui", "press", "ask.yes"});

			for (int i = 1; i <= 3; i++) {
				context.waitTicks(10);
				context.takeScreenshot("first_question" + i);
				SheetPlay.run(context, none, new String[] {"ui", "press", "say.a"});
			}

			// (The third one may have several answers: on, when all of them are given.)
			context.waitTicks(2);
			SheetPlay.run(context, none, new String[] {"ui", "press", "say.on"});
			context.waitTicks(10);
			context.takeScreenshot("first_level");
			SaberCraft.LOGGER.info("FIRST the planet is there before one goes in: {}", OsmaraMap.get().ready());
			began = System.currentTimeMillis();
			long last = began;
			boolean there = false;
			SheetPlay.run(context, none, new String[] {"ui", "press", "level.normal"});

			for (int i = 0; i < 700; i++) {
				context.waitTick();
				long now = System.currentTimeMillis();

				if (now - last > 400L) {
					SaberCraft.LOGGER.info("FIRST the client stood still for {} ms at {} ms", now - last, now - began);
				}

				last = now;

				if (!there && context.computeOnClient(client -> VoyageClient.active())) {
					there = true;
					SaberCraft.LOGGER.info("FIRST in the chapter after {} ms", now - began);
				}

				if (i == 2 || i == 12 || i == 30 || i == 60 || i == 120 || i == 200 || i == 330 || i == 380 || i == 430) {
					String name = String.format(Locale.ROOT, "first_%03d", i);
					context.takeScreenshot(name);
					last = System.currentTimeMillis();
				}

				if (i == 440) {
					// The card of the mission stays until one has read it and goes on.
					context.getInput().pressKey(GLFW.GLFW_KEY_SPACE);
					last = System.currentTimeMillis();
				}

				if (i > 480 && !context.computeOnClient(client -> FilmPlayer.running())) {
					break;
				}
			}

			context.takeScreenshot("first_after");

			for (int i = 0; i < 2400 && !OsmaraMap.get().ready(); i++) {
				context.waitTick();
			}

			SaberCraft.LOGGER.info("FIRST the planet is there: {} after {} ms", OsmaraMap.get().ready(), System.currentTimeMillis() - began);
			SaberCraft.LOGGER.info("FIRST slow ticks of the server: {}", SLOW);
			watch.interrupt();
			WHERE.entrySet().stream().sorted(java.util.Map.Entry.<String, Integer>comparingByValue().reversed()).limit(12)
					.forEach(entry -> SaberCraft.LOGGER.info("FIRST in the slow ticks: {} x {}", entry.getValue(), entry.getKey()));
			String stage = world.getServer().computeOnServer(server -> {
				VoyageSession session = Voyage.session(server.getPlayerList().getPlayers().getFirst());
				return session == null ? "none" : session.progress().quests + " " + session.progress().flags;
			});
			SaberCraft.LOGGER.info("FIRST {}", stage);

			if (!stage.contains("m1=")) {
				throw new AssertionError("the second chapter did not begin: " + stage);
			}

			if (worst > MOST) {
				throw new AssertionError("the server stood still for " + worst + " ms while one went in: " + SLOW);
			}

			world.getServer().runOnServer(server -> Voyage.leave(server.getPlayerList().getPlayers().getFirst()));
			context.waitTicks(20);
		}
	}

	/** Where the server is in the ticks that take long (looked at every few milliseconds): the mod's own places, from the outermost in. */
	private static final java.util.Map<String, Integer> WHERE = new java.util.concurrent.ConcurrentHashMap<>();

	private static Thread watch(long[] from) {
		Thread thread = new Thread(() -> {
			while (!Thread.currentThread().isInterrupted()) {
				try {
					Thread.sleep(8L);
				} catch (InterruptedException e) {
					return;
				}

				if (began == 0L || System.nanoTime() - from[0] < 100_000_000L) {
					continue;
				}

				for (Thread other : Thread.getAllStackTraces().keySet()) {
					if (other.getName().equals("Server thread")) {
						StackTraceElement[] stack = other.getStackTrace();
						StringBuilder line = new StringBuilder(stack.length == 0 ? "-" : stack[0].getClassName().replaceAll(".*\\.", "") + "." + stack[0].getMethodName() + " <");

						for (int i = 0, n = 0; i < stack.length && n < 5; i++) {
							if (stack[i].getClassName().startsWith("com.phiro") && !stack[i].getClassName().contains("gametest")) {
								line.append(' ').append(stack[i].getClassName().replaceAll(".*\\.", "")).append('.').append(stack[i].getMethodName()).append(':').append(stack[i].getLineNumber());
								n++;
							}
						}

						WHERE.merge(line.toString(), 1, Integer::sum);
					}
				}
			}
		}, "first entry watch");
		thread.setDaemon(true);
		thread.start();
		return thread;
	}
}
