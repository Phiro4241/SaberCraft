package com.phiro.sabercraft.planet.area.upper;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: small things the upper town and the highlands both use. */
public final class Bits {
	private Bits() {
	}

	/** One of our own shining props (they are not in {@link Building#lamp}'s list) with a light over its foot. */
	public static void glow(Canvas c, String id, double x, double y, double z, float yaw, int variant, int level) {
		c.prop(id, x, y, z, yaw, variant);
		Building.light(c, x, y, z, level);
		Building.light(c, x, y + 1, z, level);
	}
}
