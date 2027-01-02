package com.phiro.sabercraft.client.voyage;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.planet.Puffs;

/** Phase 34: what is seen for a moment in the second chapter (dust, sparks, blasts...) and the shaking of the picture. */
public final class VoyageEffects {
	/** Shows an effect at a place in the world. */
	@FunctionalInterface
	public interface Effect {
		void show(ClientLevel level, Vec3 at, double size);
	}

	private static final Map<String, Effect> ALL = new HashMap<>();
	/** The colour of what is shown now, where its name brings one ("bolt#ff3020"). */
	public static int colour = 0xFFFFFF;
	private static float strength;
	private static int left;
	private static int length;
	private static int age;

	private VoyageEffects() {
	}

	public static void add(String name, Effect effect) {
		ALL.put(name, effect);
	}

	static void init() {
		VoyageClient.on("effect", tag -> {
			Puffs.carry(tag.getDoubleOr("vx", 0.0), tag.getDoubleOr("vy", 0.0), tag.getDoubleOr("vz", 0.0));
			show(tag.getStringOr("name", ""), VoyageClient.at(tag), tag.getDoubleOr("size", 1.0));
			Puffs.carry(0.0, 0.0, 0.0);
		});
		VoyageClient.on("shake", tag -> shake((float) tag.getDoubleOr("strength", 0.5), tag.getIntOr("ticks", 10)));
	}

	static void clear() {
		left = 0;
	}

	public static void show(String name, Vec3 at, double size) {
		ClientLevel level = Minecraft.getInstance().level;
		int mark = name.indexOf('#');

		if (mark > 0) {
			colour = Integer.parseInt(name.substring(mark + 1), 16);
			name = name.substring(0, mark);
		}

		Effect effect = ALL.get(name);

		if (effect == null) {
			SaberCraft.LOGGER.warn("Voyage: no effect {}", name);
		} else if (level != null && at != null) {
			effect.show(level, at, size);
		}
	}

	public static void shake(float much, int ticks) {
		if (left <= 0 || much >= strength * left / Math.max(1, length)) {
			strength = much;
			left = ticks;
			length = ticks;
		}
	}

	static void tick(Minecraft client) {
		age++;

		if (left > 0) {
			left--;
		}
	}

	/** How far the view is thrown about now (yaw, pitch, roll in degrees). */
	public static float[] shaking(float partial) {
		if (left <= 0 || FilmPlayer.running() && strength <= 0.0F) {
			return new float[] {0.0F, 0.0F, 0.0F};
		}

		float t = age + partial;
		float much = strength * Math.max(0.0F, left - partial) / Math.max(1, length)
				* Minecraft.getInstance().options.screenEffectScale().get().floatValue();
		return new float[] {(float) Math.sin(t * 2.3) * 1.1F * much, (float) Math.sin(t * 3.1 + 1.0) * 0.9F * much, (float) Math.sin(t * 2.7 + 2.0) * 0.8F * much};
	}
}
