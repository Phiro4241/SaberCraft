package com.phiro.sabercraft.gametest;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageHud;
import com.phiro.sabercraft.planet.Osmara;

/**
 * Looks at the light of every picture as it is painted: one that is suddenly much darker than those before it is told in the log
 * ({@code DARK ...}) with what was going on, and kept as a picture. Films, screens and a fade the story asked for with words in it
 * (a defeat, a journey) are dark on purpose and do not count.
 */
public final class BlackWatch {
	private static final int LATELY = 24;
	private static boolean on;
	private static int frames;
	private static final Deque<Float> LIGHT = new ArrayDeque<>();
	private static final List<String> FOUND = new ArrayList<>();
	private static boolean dark;
	private static float faint = 1.0F;

	private BlackWatch() {
	}

	/** From now on every picture (or none). */
	static void watch(boolean watches) {
		on = watches;
		LIGHT.clear();
		FOUND.clear();
		frames = 0;
		dark = false;
		faint = 1.0F;
	}

	static List<String> found() {
		return List.copyOf(FOUND);
	}

	static String told() {
		return String.format(Locale.ROOT, "%d pictures looked at, %d times dark, the darkest at %.0f %% of the light before", frames, FOUND.size(), faint * 100.0F);
	}

	/** A picture is finished (everything on it: the world, the hand, what lies over it). */
	public static void painted(Minecraft client) {
		if (!on || client.level == null || client.player == null || client.gameRenderer.mainRenderTarget().getColorTexture() == null) {
			return;
		}

		if (FilmPlayer.running() || client.gui.screen() != null || client.isPaused()) {
			LIGHT.clear();
			dark = false;
			return;
		}

		Vec3 eye = client.gameRenderer.mainCamera().position();
		BlockPos in = BlockPos.containing(eye);
		Vec3 at = Osmara.is(client.level) ? Osmara.toMap(eye) : eye;
		String where = String.format(Locale.ROOT, "camera %.2f %.2f %.2f in %s, player %.2f up, speed %.2f, fade %.2f", at.x, at.y, at.z, client.level.getBlockState(in).getBlock().getDescriptionId(), client.player.getY(),
				client.player.getDeltaMovement().y, VoyageHud.blackForTest());
		int number = frames++;
		Screenshot.takeScreenshot(client.gameRenderer.mainRenderTarget(), image -> {
			try (image) {
				look(client, image, number, where);
			}
		});
	}

	private static void look(Minecraft client, NativeImage image, int number, String where) {
		double sum = 0.0;
		int count = 0;

		for (int y = 2; y < image.getHeight(); y += 5) {
			for (int x = 2; x < image.getWidth(); x += 5) {
				int pixel = image.getPixel(x, y);
				sum += ((pixel >> 16 & 255) * 0.3 + (pixel >> 8 & 255) * 0.59 + (pixel & 255) * 0.11) / 255.0;
				count++;
			}
		}

		float light = (float) (sum / Math.max(1, count));
		List<Float> before = new ArrayList<>(LIGHT);
		before.sort(null);
		float usual = before.isEmpty() ? light : before.get(before.size() / 2);

		if (before.size() > 6 && usual > 0.02F) {
			faint = Math.min(faint, light / usual);

			if (light < usual * 0.35F) {
				if (!dark) {
					dark = true;
					String told = String.format(Locale.ROOT, "picture %d: light %.3f of %.3f, %s, %s", number, light, usual, where, com.phiro.sabercraft.voyage.RoomLog.last());
					FOUND.add(told);
					SaberCraft.LOGGER.info("DARK {}", told);

					try {
						java.nio.file.Path to = client.gameDirectory.toPath().resolve("screenshots").resolve(String.format(Locale.ROOT, "dark_%05d.png", number));
						java.nio.file.Files.createDirectories(to.getParent());
						image.writeToFile(to);
					} catch (java.io.IOException error) {
						SaberCraft.LOGGER.warn("The dark picture could not be kept", error);
					}
				}

				return;
			}
		}

		dark = false;
		LIGHT.addLast(light);

		if (LIGHT.size() > LATELY) {
			LIGHT.removeFirst();
		}
	}
}
