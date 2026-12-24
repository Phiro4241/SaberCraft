package com.phiro.sabercraft.voyage;

import net.minecraft.world.phys.Vec3;

/** Phase 34: The hand lamp, the lamps of the coast and what fears them. */
public final class Lamps implements Feature {
	/** Whether a lamp keeps creatures away from that point (the space of the player's place). */
	public static boolean safe(VoyageSession session, Vec3 at) {
		return session.has("tmp.lamp") && session.near(at, 7.0);
	}
}
