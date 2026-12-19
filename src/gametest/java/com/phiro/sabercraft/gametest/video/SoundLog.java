package com.phiro.sabercraft.gametest.video;

import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;

import com.phiro.sabercraft.client.sound.SoundVolumes;
import com.phiro.sabercraft.gametest.video.mixin.SoundEngineAccessor;
import com.phiro.sabercraft.gametest.video.mixin.SoundManagerAccessor;

/** The sounds the game plays during a clip, by frame, to rebuild the clip's audio afterwards. */
public final class SoundLog {
	private static final Map<SoundInstance, Integer> IDS = new WeakHashMap<>();
	private static int next;

	private SoundLog() {
	}

	private static int id(SoundInstance instance) {
		return IDS.computeIfAbsent(instance, i -> ++next);
	}

	private static float volume(SoundInstance instance) {
		float volume = instance.getVolume() * SoundVolumes.scale(instance);
		float category = Minecraft.getInstance().options.getFinalSoundSourceVolume(instance.getSource());
		return Math.max(0.0F, Math.min(1.0F, volume)) * (instance.getSource() == SoundSource.MUSIC ? 1.0F : Math.max(0.0F, Math.min(1.0F, category)));
	}

	public static void played(SoundInstance instance, boolean already) {
		if (!Video.recording()) {
			return;
		}

		Sound sound = instance.getSound();

		if (sound == null) {
			return;
		}

		float instanceVolume = instance.getVolume();
		float distance = Math.max(instanceVolume, 1.0F) * sound.getAttenuationDistance();
		Video.writeSound(String.format(Locale.ROOT,
				"{\"f\":%d,\"ev\":\"play\",\"id\":%d,\"sound\":\"%s\",\"event\":\"%s\",\"src\":\"%s\",\"vol\":%.4f,\"pitch\":%.4f,\"att\":\"%s\",\"dist\":%.2f,"
						+ "\"rel\":%b,\"x\":%.3f,\"y\":%.3f,\"z\":%.3f,\"loop\":%b,\"delay\":%d,\"stream\":%b,\"tick\":%b,\"already\":%b}",
				Video.frame(), id(instance), sound.getPath(), instance.getIdentifier(), instance.getSource().getName(), volume(instance),
				Math.max(0.5F, Math.min(2.0F, instance.getPitch())), instance.getAttenuation().name(), distance, instance.isRelative(), instance.getX(),
				instance.getY(), instance.getZ(), instance.isLooping(), instance.getDelay(), sound.shouldStream(), instance instanceof TickableSoundInstance, already));
	}

	public static void stopped(SoundInstance instance) {
		if (!Video.recording() || !IDS.containsKey(instance)) {
			return;
		}

		Video.writeSound(String.format(Locale.ROOT, "{\"f\":%d,\"ev\":\"stop\",\"id\":%d}", Video.frame(), id(instance)));
	}

	public static void ticked(SoundEngine engine) {
		if (!Video.recording()) {
			return;
		}

		SoundEngineAccessor access = (SoundEngineAccessor) engine;

		for (TickableSoundInstance instance : access.sabercraftVideo$tickingSounds()) {
			if (!IDS.containsKey(instance) || instance.isStopped()) {
				continue;
			}

			Video.writeSound(String.format(Locale.ROOT, "{\"f\":%d,\"ev\":\"upd\",\"id\":%d,\"vol\":%.4f,\"pitch\":%.4f,\"x\":%.3f,\"y\":%.3f,\"z\":%.3f}",
					Video.frame(), id(instance), volume(instance), Math.max(0.5F, Math.min(2.0F, instance.getPitch())), instance.getX(), instance.getY(),
					instance.getZ()));
		}
	}

	/** A clip begins: the sounds already playing (a saber's hum) are in it from its first frame. */
	static void clipStarted(Minecraft client) {
		SoundEngine engine = ((SoundManagerAccessor) client.getSoundManager()).sabercraftVideo$soundEngine();

		for (SoundInstance instance : ((SoundEngineAccessor) engine).sabercraftVideo$instanceToChannel().keySet()) {
			played(instance, true);
		}
	}
}
