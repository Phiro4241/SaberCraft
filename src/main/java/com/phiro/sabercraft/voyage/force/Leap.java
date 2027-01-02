package com.phiro.sabercraft.voyage.force;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Phase 34: the leap over the tide: how fast one leaves the ground for it (the server and the client count alike). */
public final class Leap {
	/** Upwards for about four blocks, forwards for about eight. */
	private static final double UP = 0.86;
	private static final double AHEAD = 0.62;

	private Leap() {
	}

	/** The speed of a leap from there, looking that way; {@code ledge}: a marked ledge to land on, or null. */
	public static Vec3 speed(Vec3 from, Vec3 look, @Nullable Vec3 ledge, boolean further) {
		Vec3 flat = new Vec3(look.x, 0.0, look.z);
		flat = flat.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, 0.0) : flat.normalize();
		double more = further ? 1.16 : 1.0;

		if (ledge != null) {
			Vec3 to = ledge.subtract(from);
			double rise = Math.max(0.0, to.y) + 1.1;
			// As high as it needs to be (gravity .08, drag .98: about v * v / .152 blocks).
			double up = Math.min(1.12, Math.sqrt(rise * 0.166) + 0.06);
			double time = up / 0.08 * 1.05 + Math.sqrt(2.0 * 1.1 / 0.08) * 0.8;
			double far = Math.hypot(to.x, to.z);
			double speed = Math.min(1.1, far / Math.max(6.0, (1.0 - Math.pow(0.91, time)) / 0.09));
			return new Vec3(to.x / Math.max(0.1, far) * speed, up, to.z / Math.max(0.1, far) * speed);
		}

		// Looking up: higher and less far.
		double steep = Math.max(0.0, Math.min(1.0, look.y * 1.4));
		double up = (UP * (0.72 + 0.28 * steep)) * more;
		double ahead = AHEAD * (1.35 - steep) * more;
		return new Vec3(flat.x * ahead, up, flat.z * ahead);
	}
}
