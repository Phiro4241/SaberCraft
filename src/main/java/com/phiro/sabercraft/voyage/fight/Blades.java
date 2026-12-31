package com.phiro.sabercraft.voyage.fight;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: what the blades of a film do together. Two of them are held against each other at one
 * point ({@link #meet}): the client turns the player's blade in the hand, and that of whoever acts
 * {@code lock}, so that both go through that very point, wherever the two stand and however large
 * they are; sound, sparks and light come from there the moment they touch. Or they go out in the
 * hands that hold them ({@link #die}), and come back ({@link #wake}).
 */
public final class Blades {
	/** Whether two blades are held against each other, and where (blocks of the world, in hundredths). Told to the client. */
	public static final String LOCK = "tmp.lock";
	/** Whether the blades go out (or are out). Told to the client. */
	public static final String DEAD = "tmp.blades.dead";
	/** So many ticks from the word to the touch: the client closes the blades in that time. */
	public static final int CLOSE = 6;
	/** So many ticks they flicker before nothing is left of them. */
	public static final int DIES = 26;

	private Blades() {
	}

	/** They meet there ({@link #CLOSE} ticks from now), or go on being held against each other, but there now. */
	public static void meet(VoyageSession s, Vec3 at) {
		Vec3 world = s.world(at);
		s.count(LOCK + ".x", (int) Math.round(world.x * 100.0));
		s.count(LOCK + ".y", (int) Math.round(world.y * 100.0));
		s.count(LOCK + ".z", (int) Math.round(world.z * 100.0));
		s.count(LOCK, 1);
	}

	/** They let go of each other. */
	public static void part(VoyageSession s) {
		s.count(LOCK, 0);
	}

	/** They flicker, and go out. */
	public static void die(VoyageSession s) {
		s.count(DEAD, 1);
	}

	/** They may burn again. */
	public static void wake(VoyageSession s) {
		s.count(DEAD, 0);
	}
}
