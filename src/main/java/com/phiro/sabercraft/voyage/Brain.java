package com.phiro.sabercraft.voyage;

import net.minecraft.world.phys.Vec3;

/** Phase 34: what leads an actor that acts by itself: a fighter, a creature, a companion. */
public interface Brain {
	/** Every tick while the actor is in the player's place and not {@link Actor#down()}. */
	void tick(VoyageSession session, Actor actor);

	/** Whether it is on a ladder just now, hand over hand. */
	default boolean climbing() {
		return false;
	}

	/** What hit it: a stroke of the saber, a bolt sent back, a throw, the Force, a fall, something else. */
	enum Kind {
		SABER, FIST, BOLT, FORCE, THROWN, BLAST, FALL
	}

	/** A hit: its kind, how hard, where it came from, whether it was a full stroke. */
	record Hit(Kind kind, float damage, Vec3 from, boolean heavy) {
	}

	/**
	 * It is hit. Returns the damage it takes (0: parried, shielded, dodged). The session takes it
	 * from the health and calls {@link #fell} when nothing is left.
	 */
	default float struck(VoyageSession session, Actor actor, Hit hit) {
		return hit.damage();
	}

	/** Its health is gone. By default it lies down and goes after a while. */
	default void fell(VoyageSession session, Actor actor, Hit hit) {
		session.fall(actor);
	}

	/** The Force works on it: {@code push} away from the player, else pulled; {@code strength} 0..1. Returns whether it worked. */
	default boolean force(VoyageSession session, Actor actor, boolean push, float strength) {
		return false;
	}
}
