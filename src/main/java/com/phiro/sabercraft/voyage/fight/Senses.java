package com.phiro.sabercraft.voyage.fight;

import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;

/** Phase 34: what one of them sees and hears. */
public final class Senses {
	private Senses() {
	}

	/** Whether nothing solid stands between two points (the space of the player's place). */
	public static boolean clear(VoyageSession s, Vec3 from, Vec3 to) {
		return s.level().clip(new ClipContext(s.world(from), s.world(to), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, s.player())).getType() == HitResult.Type.MISS;
	}

	/** Whether the player's head or chest can be seen from there. */
	public static boolean sees(VoyageSession s, Vec3 eye) {
		return clear(s, eye, s.eye()) || clear(s, eye, s.pos().add(0.0, 0.8, 0.0));
	}

	/**
	 * How fast someone notices the player now (a second; 0: they do not see them): by the distance,
	 * where they look, the light, whether the player sneaks. {@code alert}: they look for someone.
	 */
	public static float notice(VoyageSession s, Actor a, double range, boolean alert) {
		if (s.player().isSpectator() || s.has("tmp.unseen")) {
			return 0.0F;
		}

		Vec3 eye = a.eye();
		Vec3 to = s.eye().subtract(eye);
		double distance = to.length();
		boolean sneaking = s.player().isShiftKeyDown() || s.player().getPose() == net.minecraft.world.entity.Pose.SWIMMING;
		double far = range * s.difficulty().sight * (alert ? 1.3 : 1.0) * (sneaking ? 0.55 : s.player().isSprinting() ? 1.15 : 1.0) * light(s);

		if (distance > far) {
			return 0.0F;
		}

		float off = Math.abs(Mth.wrapDegrees(Body.yaw(to.x, to.z) - a.headYaw));
		float cone = alert ? 85.0F : 58.0F;

		// Out of the corner of the eye, close by.
		if (off > cone && (distance > 4.5 || off > 105.0F)) {
			return 0.0F;
		}

		if (!sees(s, eye)) {
			return 0.0F;
		}

		double near = 1.0 - distance / far;
		double rate = (0.25 + 2.2 * Math.pow(near, 1.4)) * (off > cone ? 0.4 : 1.0) * (sneaking ? 0.6 : 1.0) * (alert ? 1.6 : 1.0) * s.difficulty().notice;
		return (float) (distance < 2.6 ? Math.max(rate, 5.0) : rate);
	}

	/** How well one is seen by the light: by night and in the fog badly, unless a lamp (or the blade) shines. */
	static double light(VoyageSession s) {
		Vec3 at = s.pos();
		double light = 1.0;

		if (s.on(com.phiro.sabercraft.voyage.Where.PLANET)) {
			double fog = VoyageSession.tideHeight(s.tide());

			if (at.y < fog - 1.0) {
				light = 0.4;
			} else if (s.night()) {
				net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(s.world(s.eye()));
				int lamp = s.level().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos);
				light = Mth.clamp(0.5 + lamp / 20.0, 0.5, 1.0);
			}
		}

		if (light < 0.8 && (com.phiro.sabercraft.voyage.Kit.drawn(s) || s.has("tmp.lamp"))) {
			light = 0.8;
		}

		return light;
	}

	/** Whether someone hears that. */
	static boolean hears(VoyageSession s, Actor a, FightData.Noise noise) {
		double distance = a.pos().distanceTo(noise.at());

		if (distance > noise.radius()) {
			return false;
		}

		return distance < noise.radius() * 0.5 || clear(s, a.eye(), noise.at().add(0.0, 0.8, 0.0));
	}
}
