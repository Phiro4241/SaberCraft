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

import com.phiro.sabercraft.SaberCraft;

/** Phase 34: looks into the sound engine: what plays now, what begins; so that a sound nobody ends is found. */
final class SoundWatch {
	private static boolean logs;
	private static final SoundEventListener EAR = (sound, set, range) -> {
		if (logs) {
			SaberCraft.LOGGER.info("SOUND {}{}", tell(sound), Minecraft.getInstance().isPaused() ? " WHILE PAUSED" : "");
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

	static List<String> now(Minecraft client) {
		return playing(client).stream().map(SoundWatch::tell).sorted().toList();
	}
}
