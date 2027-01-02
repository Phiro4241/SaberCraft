package com.phiro.sabercraft.client.story;

import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.render.ShaderCompat;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.planet.Puffs;
import com.phiro.sabercraft.client.interior.MeshPainter;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageEffects;
import com.phiro.sabercraft.planet.Osmara;

/**
 * Phase 34: the second chapter's sparks, smoke and blasts aboard the ships of the first one and in every other world (the
 * server names them, see {@code Effects}): they live and are drawn here where the second chapter does not do it.
 */
public final class StoryEffects {
	private StoryEffects() {
	}

	static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.level != null && !client.isPaused() && !Osmara.is(client.level) && Puffs.any()) {
				Puffs.tick(client);
			}
		});
		LevelRenderEvents.COLLECT_SUBMITS.register(StoryEffects::submit);
		VoyageEffects.add("clash", StoryEffects::clash);
		VoyageEffects.add("push", StoryEffects::push);
		VoyageEffects.add("bolt", StoryEffects::bolt);
		VoyageEffects.add("muzzle", StoryEffects::muzzle);
		VoyageEffects.add("beam", StoryEffects::beam);
		VoyageEffects.add("warn", (level, at, size) -> Puffs.add(at, EffectsTiles.DOT).light().flat().size(size * 0.9, size).life(4).colour(0xFF3A1E).alpha(0.9));
	}

	private static double spread(RandomSource random) {
		return random.nextDouble() * 2.0 - 1.0;
	}

	/** Halfway from a colour to white: what is hottest. */
	private static int hot(int rgb) {
		return (rgb >> 16 & 255) + 255 >> 1 << 16 | (rgb >> 8 & 255) + 255 >> 1 << 8 | (rgb & 255) + 255 >> 1;
	}

	/** A bolt strikes: a flash in its colour, drops of light that spray off, a wisp of smoke. */
	private static void bolt(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		int rgb = VoyageEffects.colour;
		Puffs.add(at, EffectsTiles.DOT).light().size(size * 1.5, size * 0.5).life(5).colour(rgb).alpha(0.9);
		Puffs.add(at, EffectsTiles.FLARE).light().size(size * 0.35, size * 0.9).life(4).colour(hot(rgb)).turn(random.nextInt(360), 6.0);
		streaks(level, at, Vec3.ZERO, rgb, hot(rgb), Puffs.count(7.0 * Math.sqrt(size) + 2.0), 0.16 * Math.sqrt(size), 0.012 + 0.006 * size);

		for (int i = Puffs.count(1.0 + size); i > 0; i--) {
			int grey = 0x50 + random.nextInt(0x28);
			Puffs.add(at, i % 2 == 0 ? EffectsTiles.PUFF_A : EffectsTiles.PUFF_C).speed(spread(random) * 0.01, 0.012 + random.nextDouble() * 0.012, spread(random) * 0.01).drag(0.97).size(size * 0.16, size * (0.45 + 0.25 * random.nextDouble()))
					.life(18 + random.nextInt(14)).in(2).turn(random.nextInt(360), spread(random) * 1.5).colour(grey << 16 | grey << 8 | grey).lit(level, 0.3F).alpha(0.34);
		}
	}

	/** A barrel fires: a short flash in the bolt's colour. */
	private static void muzzle(ClientLevel level, Vec3 at, double size) {
		int rgb = VoyageEffects.colour;
		Puffs.add(at, EffectsTiles.DOT).light().size(size * 0.9, size * 0.3).life(3).colour(rgb).alpha(0.8);
		Puffs.add(at, EffectsTiles.FLARE).light().size(size * 0.5, size * 0.2).life(2).colour(hot(rgb)).turn(level.getRandom().nextInt(360), 0.0);
	}

	/** The tractor beam takes somebody along: rings of light that climb. */
	private static void beam(ClientLevel level, Vec3 at, double size) {
		int rgb = VoyageEffects.colour;

		for (int i = 0; i < 3; i++) {
			Puffs.add(at.add(0.0, i * 0.7, 0.0), EffectsTiles.RING).light().flat().speed(0.0, 0.05, 0.0).drag(1.0).size(size * 0.9, size * 0.6).life(16).in(4).colour(rgb).alpha(0.5);
		}

		for (int i = Puffs.count(4); i > 0; i--) {
			RandomSource random = level.getRandom();
			Puffs.add(at.add(spread(random) * 0.6, random.nextDouble() * 1.6, spread(random) * 0.6), EffectsTiles.DOT).light().speed(0.0, 0.06, 0.0).drag(1.0).size(0.05, 0.02).life(18).in(3).colour(hot(rgb)).alpha(0.8);
		}
	}

	/** Drops of light that fly off and fall, {@code way}: where to above all (zero: on all sides). */
	public static void streaks(ClientLevel level, Vec3 at, Vec3 way, int rgb, int bright, int count, double speed, double thick) {
		RandomSource random = level.getRandom();

		for (int i = 0; i < count; i++) {
			Vec3 to = way.add(random.nextGaussian() * 0.55, random.nextGaussian() * 0.55 + 0.15, random.nextGaussian() * 0.55);
			to = to.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 1.0, 0.0) : to.normalize();
			Puffs.add(at, EffectsTiles.STREAK).light().speed(to.scale(speed * (0.5 + random.nextDouble()))).gravity(0.012).drag(0.9).size(thick, thick * 0.4).stretch(1.6).life(6 + random.nextInt(9)).colour(i % 3 == 0 ? bright : rgb).bounce();
		}
	}

	/** Air that the Force drives before it: pale wisps that run off and a bent ring, {@code way}: where to. */
	public static void gust(ClientLevel level, Vec3 at, Vec3 way, int count) {
		RandomSource random = level.getRandom();

		for (int i = 0; i < count; i++) {
			Vec3 to = way.add(spread(random) * 0.4, spread(random) * 0.25, spread(random) * 0.4).normalize();
			Puffs.add(at.add(to.scale(0.4)), i % 2 == 0 ? EffectsTiles.PUFF_A : EffectsTiles.PUFF_B).speed(to.scale(0.35 + 0.3 * random.nextDouble())).drag(0.88).size(0.12, 0.6 + 0.3 * random.nextDouble()).life(10 + random.nextInt(8)).in(2)
					.turn(random.nextInt(360), spread(random) * 3.0).colour(0xC8D4E4).lit(level, 0.35F).alpha(0.24);
		}

		for (int i = 0; i < 2; i++) {
			Puffs.add(at.add(way.scale(0.5 + i * 0.8)), EffectsTiles.RING).light().speed(way.scale(0.4)).drag(0.9).size(0.2 + i * 0.1, 1.3 + i * 0.5).life(8 + i * 2).colour(0xA8C4E0).alpha(0.3 - i * 0.08);
		}
	}

	/** Dust pressed out to the sides along the ground. */
	public static void dust(ClientLevel level, Vec3 at, int count, double speed, double size) {
		RandomSource random = level.getRandom();

		for (int i = 0; i < count; i++) {
			double a = (i + random.nextDouble() * 0.6) * Math.PI * 2.0 / count;
			Puffs.add(at.add(Math.cos(a) * 0.3, 0.06, Math.sin(a) * 0.3), i % 2 == 0 ? EffectsTiles.PUFF_A : EffectsTiles.PUFF_C).speed(Math.cos(a) * speed, 0.012, Math.sin(a) * speed).drag(0.88).size(size * 0.3, size * (0.8 + 0.4 * random.nextDouble()))
					.life(16 + random.nextInt(10)).in(2).turn(random.nextInt(360), spread(random) * 2.0).colour(0xA8A096).lit(level, 0.25F).alpha(0.36);
		}
	}

	/** A point of pale light that hangs about something the Force holds. */
	public static void mote(Vec3 at, Vec3 speed, double size, int rgb) {
		Puffs.add(at, EffectsTiles.DOT).light().speed(speed).drag(0.95).size(size, size * 0.3).life(12).in(2).colour(rgb).alpha(0.7);
	}

	/** A wisp of smoke that rises from something hot. */
	public static void wisp(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		Puffs.add(at, EffectsTiles.PUFF_B).speed(spread(random) * 0.005, 0.02 + random.nextDouble() * 0.012, spread(random) * 0.005).drag(0.98).size(size * 0.3, size).life(20 + random.nextInt(12)).in(3).turn(random.nextInt(360), spread(random) * 1.6)
				.colour(0xB4B4B8).lit(level, 0.3F).alpha(0.3);
	}

	/** Two blades hard on each other: a white point of light with rays, for a moment. */
	private static void clash(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		Puffs.add(at, EffectsTiles.DOT).light().size(size * 1.5, size * 0.7).life(7).colour(0xFFE4C4).alpha(0.85);
		Puffs.add(at, EffectsTiles.FLARE).light().size(size * 0.5, size * 1.3).life(6).colour(0xFFF6E8).turn(random.nextInt(360), 4.0);
		Puffs.add(at, EffectsTiles.RING).light().size(size * 0.2, size * 1.5).life(7).colour(0xFFDCC0).alpha(0.22);
	}

	/** The Force throws somebody back: the air bends in a ring that runs away. */
	private static void push(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();

		for (int i = 0; i < 3; i++) {
			Puffs.add(at, EffectsTiles.RING).light().size(size * (0.25 + i * 0.1), size * (2.2 + i * 0.5)).life(8 + i * 3).colour(0xA8C4E0).alpha(0.34 - i * 0.08);
		}

		for (int i = Puffs.count(8); i > 0; i--) {
			double a = random.nextDouble() * Math.PI * 2.0;
			Puffs.add(at.add(0.0, -0.8, 0.0), i % 2 == 0 ? EffectsTiles.PUFF_A : EffectsTiles.PUFF_B).speed(Math.cos(a) * 0.12, 0.015, Math.sin(a) * 0.12).drag(0.9).size(size * 0.15, size * 0.55).life(16 + random.nextInt(10))
					.in(2).turn(random.nextInt(360), 1.5).colour(0x9098A4).lit(level, 0.3F).alpha(0.28);
		}
	}

	private static void submit(LevelRenderContext context) {
		Minecraft client = Minecraft.getInstance();
		ClientLevel level = client.level;

		// (Where the second chapter runs its own scene draws them.)
		if (level == null || !Puffs.any() || VoyageClient.active() || ShaderCompat.renderingShadowPass()) {
			return;
		}

		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		Vec3 camera = context.levelState().cameraRenderState.pos;
		// (The pen's zero lies at the height 0 of the world.)
		BlockPos corner = BlockPos.containing(camera.x, 0.0, camera.z);
		Vec3 at = Vec3.atLowerCornerOf(corner);
		MeshPainter painter = new MeshPainter();
		MeshBuilder b = painter.pen();
		b.layer(MeshBuilder.Layer.SOLID).worldLight().white().anim(0).twoSided(false).noLight();
		Puffs.draw(b, partial, camera.subtract(at), context.levelState().cameraRenderState.cullFrustum);

		if (painter.isEmpty()) {
			return;
		}

		PoseStack pose = context.poseStack();
		pose.pushPose();
		pose.translate(at.x - camera.x, at.y - camera.y, at.z - camera.z);
		painter.light(level, corner, 0);
		painter.submit(context.submitNodeCollector(), pose, (level.getGameTime() % 72000L + partial) / 20.0F, false);
		pose.popPose();
	}
}
