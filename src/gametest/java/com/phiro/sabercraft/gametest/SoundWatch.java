package com.phiro.sabercraft.gametest;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundSource;

import com.phiro.sabercraft.SaberCraft;

/** Phase 34: looks into the sound engine: what plays now, what begins; so that a sound nobody ends is found. */
final class SoundWatch {
	private static boolean logs;
	/** What has begun while the game stood still (but for the menu's own clicks and music). */
	private static final List<String> PAUSED = new ArrayList<>();
	private static final SoundEventListener EAR = (sound, set, range) -> {
		if (logs) {
			boolean paused = Minecraft.getInstance().isPaused();
			SaberCraft.LOGGER.info("SOUND {}{}", tell(sound), paused ? " WHILE PAUSED" : "");

			if (paused && sound.getSource() != SoundSource.UI && sound.getSource() != SoundSource.MUSIC) {
				PAUSED.add(tell(sound));
			}
		}
	};

	private SoundWatch() {
	}

	static void log(Minecraft client, boolean on) {
		if (on && !logs) {
			client.getSoundManager().addListener(EAR);
		} else if (!on && logs) {
			client.getSoundManager().removeListener(EAR);
		}

		logs = on;
	}

	private static String tell(SoundInstance sound) {
		return String.format(Locale.ROOT, "%s %s %.2f%s%s", sound.getIdentifier().getPath(), sound.getSource().getName(), sound.getVolume(), sound.isLooping() ? " loop" : "", sound.isRelative() ? " here" : "");
	}

	/** All that have a channel. */
	static List<SoundInstance> playing(Minecraft client) {
		try {
			Field engine = SoundManager.class.getDeclaredField("soundEngine");
			engine.setAccessible(true);
			Field channels = SoundEngine.class.getDeclaredField("instanceToChannel");
			channels.setAccessible(true);
			return new ArrayList<>(((Map<SoundInstance, ?>) channels.get(engine.get(client.getSoundManager()))).keySet());
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}

	/** (What the server said just before the game stood still still comes in: that is not meant.) */
	static void anew() {
		PAUSED.clear();
	}

	/** What is wrong with what is heard now: something that began in the pause, a loop or a voice there twice. */
	static List<String> wrong(Minecraft client) {
		List<String> wrong = new ArrayList<>(PAUSED.stream().map(sound -> "began in the pause: " + sound).toList());
		PAUSED.clear();
		List<SoundInstance> all = playing(client);

		for (int i = 0; i < all.size(); i++) {
			for (int j = i + 1; j < all.size(); j++) {
				SoundInstance a = all.get(i);
				SoundInstance b = all.get(j);
				boolean voices = a.getSource() == SoundSource.VOICE && b.getSource() == SoundSource.VOICE;

				// (Two lamps may hum the same, and a wind may lie under itself at another speed; what has no place, or the same one, and the same speed is one sound twice.)
				boolean twice = a.getIdentifier().equals(b.getIdentifier()) && a.isLooping() && b.isLooping() && Math.abs(a.getPitch() - b.getPitch()) < 0.02F && a.getVolume() > 0.01F && b.getVolume() > 0.01F
						&& (a.isRelative() && b.isRelative() || Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY()) + Math.abs(a.getZ() - b.getZ()) < 0.5);

				if (voices || twice) {
					wrong.add("twice: " + tell(a) + " and " + tell(b));
				}
			}
		}

		return wrong;
	}

	static List<String> now(Minecraft client) {
		return playing(client).stream().map(SoundWatch::tell).sorted().toList();
	}
}
