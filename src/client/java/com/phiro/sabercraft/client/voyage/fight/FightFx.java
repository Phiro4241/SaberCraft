package com.phiro.sabercraft.client.voyage.fight;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageEffects;
import com.phiro.sabercraft.client.voyage.VoyageSounds;

/** Phase 34: the moments of a fight as one sees, hears and feels them ({@code Fx.send} on the server). */
final class FightFx {
	/** A flash over the view: its colour, how strong, how old. */
	private static int flash;
	private static float flashMuch;
	private static int flashAge = 100;
	private static int flashLong = 1;
	/** Where the last hurts came from (world), how old, how hard. */
	static final Vec3[] FROM = new Vec3[4];
	static final int[] FROM_AGE = {1000, 1000, 1000, 1000};
	static int hurtAge = 1000;
	static float hurtMuch;
	/** A stroke that counted: the crosshair shows it for a moment. */
	static int hitAge = 1000;
	static boolean hitHeavy;
	static int focusAge = 1000;

	private FightFx() {
	}

	static void init() {
		VoyageClient.on("strike", FightFx::strike);
		VoyageClient.on("focus", tag -> focusAge = 0);
	}

	static void clear() {
		hurtAge = 1000;
		hitAge = 1000;
		flashAge = 100;
		focusAge = 1000;
	}

	static void tick(Minecraft client) {
		flashAge++;
		hurtAge++;
		hitAge++;
		focusAge++;

		for (int i = 0; i < FROM_AGE.length; i++) {
			FROM_AGE[i]++;
		}
	}

	static void flash(int rgb, float much, int ticks) {
		flash = rgb;
		flashMuch = much;
		flashAge = 0;
		flashLong = ticks;
	}

	static int flashNow(float partial) {
		float t = (flashAge + partial) / flashLong;
		int alpha = Math.round(Mth.clamp(1.0F - t, 0.0F, 1.0F) * flashMuch * 255.0F);
		return alpha < 3 ? 0 : alpha << 24 | flash;
	}

	static void sound(String id, float volume, float pitch, @Nullable Vec3 at) {
		RandomSource random = RandomSource.create();
		VoyageSounds.play(id, volume, pitch * (0.96F + random.nextFloat() * 0.08F), at);
	}

	/** The same without a blade in anybody's hand: no light, no sparks, none of the sounds a blade makes. Returns whether that was all. */
	private static boolean fists(ClientLevel level, String what, Vec3 at) {
		switch (what) {
			case "hit" -> {
				sound("voyage.fist_hit", 0.9F, 1.05F, at);
				hit(false);
				VoyageEffects.shake(0.16F, 3);
			}
			case "hit_heavy", "hit_riposte" -> {
				sound("voyage.fist_heavy", 1.0F, what.equals("hit_heavy") ? 1.0F : 0.86F, at);
				VoyageEffects.show("dust", at, 0.35);
				hit(true);
				VoyageEffects.shake(what.equals("hit_heavy") ? 0.4F : 0.6F, 6);
			}
			case "parried", "blocked" -> {
				sound("voyage.fist_block", 0.9F, 1.0F, at);
				VoyageEffects.shake(0.18F, 4);
			}
			case "strained" -> {
				sound("voyage.fist_block", 1.0F, 0.8F, at);
				VoyageEffects.shake(0.4F, 7);
			}
			case "perfect" -> {
				sound("voyage.fist_block", 1.0F, 1.25F, at);
				sound("voyage.fist_swing", 0.7F, 1.2F, at);
				flash(0xE8F0FF, 0.1F, 5);
				VoyageEffects.shake(0.25F, 5);
			}
			case "guard_break", "clash" -> {
				sound("voyage.fist_heavy", 1.1F, 0.8F, at);
				VoyageEffects.shake(0.9F, 10);
			}
			case "shield_break", "armour" -> sound("voyage.fist_heavy", 0.8F, 1.15F, at);
			case "armour_soft" -> {
			}
			case "dodged" -> sound("voyage.fist_swing", 0.8F, 0.9F, at);
			default -> {
				return false;
			}
		}

		return true;
	}

	private static void strike(CompoundTag tag) {
		ClientLevel level = Minecraft.getInstance().level;
		Vec3 at = VoyageClient.at(tag);

		if (level == null || at == null) {
			return;
		}

		int value = tag.getIntOr("value", 0);

		if (FightClient.fists() && fists(level, tag.getStringOr("what", ""), at)) {
			return;
		}

		switch (tag.getStringOr("what", "")) {
			case "hit" -> {
				sound("saber.hit", 0.8F, 1.1F, at);
				sparks(level, at, 5, 0.16, 0xBFFFC0);
				hit(false);
				VoyageEffects.shake(0.12F, 3);
			}
			case "hit_heavy" -> {
				sound("saber.hit", 1.1F, 0.86F, at);
				sparks(level, at, 11, 0.26, 0xBFFFC0);
				hit(true);
				VoyageEffects.shake(0.3F, 5);
			}
			case "hit_riposte" -> {
				sound("saber.finisher", 0.8F, 1.3F, at);
				sparks(level, at, 20, 0.34, 0xE8FFE0);
				hit(true);
				flash(0xCFFFD0, 0.14F, 5);
				VoyageEffects.shake(0.5F, 7);
			}
			case "parried" -> {
				sound("saber.parry", 0.9F, 0.95F, at);
				sparks(level, at, 9, 0.24, 0xFFF0C8);
				VoyageEffects.shake(0.2F, 4);
			}
			case "blocked_bolt" -> {
				sound("saber.parry", 0.7F, 1.1F, at);
				sparks(level, at, 6, 0.2, 0xFFF0C8);
			}
			case "clash" -> {
				sound("story.clash_big", 1.0F, 1.0F, at);
				sparks(level, at, 26, 0.38, 0xFFFFE0);
				flash(0xFFFFF0, 0.28F, 6);
				VoyageEffects.shake(0.8F, 9);
			}
			case "blocked" -> {
				sound("saber.clash", 0.9F, 1.0F, at);
				sparks(level, at, 9, 0.24, 0xFFF0C8);
				VoyageEffects.shake(0.3F, 5);
			}
			case "strained" -> {
				sound("saber.clash", 1.0F, 0.78F, at);
				sparks(level, at, 14, 0.28, 0xFFC890);
				VoyageEffects.shake(0.55F, 8);
			}
			case "perfect" -> {
				sound("saber.parry", 1.1F, 1.3F, at);
				sound("saber.clash", 0.7F, 1.3F, at);
				sparks(level, at, 18, 0.32, 0xF0FFE0);
				flash(0xE8FFF0, 0.16F, 5);
				VoyageEffects.shake(0.35F, 5);
			}
			case "guard_break" -> {
				sound("story.clash_big", 1.0F, 0.7F, at);
				sparks(level, at, 22, 0.36, 0xFF9060);
				flash(0xFF6030, 0.2F, 8);
				VoyageEffects.shake(1.1F, 12);
			}
			case "dodged" -> sound("saber.swing", 0.7F, 0.7F, at);
			case "hurt" -> {
				hurt(at, value / 10.0F);
			}
			case "bolt_hit" -> {
				sound("story.armour_hit", 0.8F, 1.1F, at);
				hit(false);
			}
			case "armour" -> {
				sound("story.armour_hit", 1.0F, 0.8F, at);
				sparks(level, at, 7, 0.2, 0xFFE0A0);
			}
			case "armour_soft" -> sound("story.body_fall", 0.6F, 1.4F, at);
			case "shield" -> {
				sound("voyage.shield_hit", 1.0F, 1.0F, at);
				sparks(level, at, 8, 0.2, 0x9CD0FF);
			}
			case "shield_break" -> {
				sound("story.field_off", 1.0F, 1.2F, at);
				sparks(level, at, 24, 0.34, 0x9CD0FF);
				VoyageEffects.shake(0.4F, 6);
			}
			case "overheat" -> {
				sound("blaster.overheat", 1.2F, 0.9F, at);
				sparks(level, at, 18, 0.3, 0xFFB060);
				dust(level, at, 8, 0.4);
			}
			case "wall" -> {
				sound("story.body_fall", 1.0F, 0.8F, at);
				dust(level, at.subtract(0.0, 1.0, 0.0), 10, 0.5);
			}
			case "shine" -> {
				flash(0xFFF6DC, 0.3F, 9);
				ForceScene.shone();
			}
			case "takedown" -> {
				sound("force.grip", 0.6F, 1.2F, at);
				VoyageEffects.shake(0.2F, 5);
			}
			default -> {
			}
		}
	}

	private static void hit(boolean heavy) {
		hitAge = 0;
		hitHeavy = heavy;
	}

	private static void hurt(Vec3 from, float much) {
		hurtAge = 0;
		hurtMuch = much;
		int oldest = 0;

		for (int i = 1; i < FROM.length; i++) {
			if (FROM_AGE[i] > FROM_AGE[oldest]) {
				oldest = i;
			}
		}

		FROM[oldest] = from;
		FROM_AGE[oldest] = 0;
		VoyageEffects.shake(Math.min(1.2F, 0.25F + much * 0.13F), 8);
	}

	static void sparks(ClientLevel level, Vec3 at, int count, double speed, int rgb) {
		RandomSource random = level.getRandom();

		for (int i = 0; i < count; i++) {
			double vx = random.nextGaussian() * speed;
			double vy = Math.abs(random.nextGaussian()) * speed * 0.8;
			double vz = random.nextGaussian() * speed;
			level.addParticle(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, vx * 3.0, vy * 3.0, vz * 3.0);

			if (i % 3 == 0) {
				level.addParticle(new DustParticleOptions(rgb, 0.7F), at.x + vx * 0.3, at.y + vy * 0.3, at.z + vz * 0.3, 0.0, 0.0, 0.0);
			}
		}
	}

	static void dust(ClientLevel level, Vec3 at, int count, double wide) {
		RandomSource random = level.getRandom();

		for (int i = 0; i < count; i++) {
			double a = random.nextDouble() * Math.PI * 2.0;
			double r = random.nextDouble() * wide;
			level.addParticle(new DustParticleOptions(0xC8BCA4, 1.3F), at.x + Math.cos(a) * r, at.y + 0.1 + random.nextDouble() * 0.3, at.z + Math.sin(a) * r, 0.0, 0.03, 0.0);

			if (i % 3 == 0) {
				level.addParticle(ParticleTypes.POOF, at.x + Math.cos(a) * r, at.y + 0.1, at.z + Math.sin(a) * r, Math.cos(a) * 0.05, 0.02, Math.sin(a) * 0.05);
			}
		}
	}
}
