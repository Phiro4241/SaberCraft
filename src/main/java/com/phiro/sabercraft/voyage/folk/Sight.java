package com.phiro.sabercraft.voyage.folk;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.VoyageSession;

/** Phase 34: whether the player could see someone at a place: nobody comes or goes before their eyes. */
public final class Sight {
	private Sight() {
	}

	/** Whether someone standing there (in the player's place) would be seen, or found by turning round quickly. */
	public static boolean seen(VoyageSession s, Vec3 at) {
		return seen(s, at, ClipContext.Block.COLLIDER);
	}

	/** The same through whatever one can see through as well: a net, a railing, what stands there open. */
	public static boolean glimpsed(VoyageSession s, Vec3 at) {
		return seen(s, at, ClipContext.Block.VISUAL);
	}

	private static boolean seen(VoyageSession s, Vec3 at, ClipContext.Block what) {
		Vec3 eye = s.eye();
		double far = eye.distanceTo(at);

		if (far > 100.0) {
			return false;
		}

		if (s.filming()) {
			return true;
		}

		if (far < 5.0) {
			return true;
		}

		Vec3 look = s.player().getLookAngle();
		Vec3 to = at.add(0.0, 1.0, 0.0).subtract(eye);
		double ahead = (look.x * to.x + look.y * to.y + look.z * to.z) / Math.max(1.0E-3, to.length());

		if (ahead < -0.1 && far > 14.0) {
			return false;
		}

		return clear(s, eye, at.add(0.0, 1.65, 0.0), what) || clear(s, eye, at.add(0.0, 0.7, 0.0), what);
	}

	/** Whether nothing stands between two points. */
	public static boolean clear(VoyageSession s, Vec3 from, Vec3 to) {
		return clear(s, from, to, ClipContext.Block.COLLIDER);
	}

	private static boolean clear(VoyageSession s, Vec3 from, Vec3 to, ClipContext.Block what) {
		HitResult hit = s.level().clip(new ClipContext(s.world(from), s.world(to), what, ClipContext.Fluid.NONE, s.player()));
		return hit.getType() == HitResult.Type.MISS;
	}
}
