package com.phiro.sabercraft.voyage;

import net.minecraft.nbt.CompoundTag;

/**
 * Phase 34: a part of the second chapter that goes on beside the quests: the residents' day, the
 * traders, what lies about to be found, the vehicles, the fights. Each keeps what it needs of a
 * session in the session itself ({@link VoyageSession#data}).
 */
public interface Feature {
	/** The session begins, or one was put back: everything of its own is set up from the progress. */
	default void begin(VoyageSession session) {
	}

	default void tick(VoyageSession session) {
	}

	/** The player leaves the chapter (or the game). */
	default void end(VoyageSession session) {
	}

	/** Something the client sent ({@code VoyageActionPayload}). Returns whether it was this feature's. */
	default boolean action(VoyageSession session, String action, String text, CompoundTag data) {
		return false;
	}

	/** Using a thing. Returns whether it was this feature's. */
	default boolean use(VoyageSession session, Spot spot) {
		return false;
	}

	/** Speaking to someone, before their own conversation. Returns whether this feature took it. */
	default boolean talk(VoyageSession session, Actor actor) {
		return false;
	}

	/** Whether {@link #talk} would do something for them now: only then the player is told that one can speak to them. */
	default boolean speaks(VoyageSession session, Actor actor) {
		return false;
	}

	/** Whether {@link #use} would take that thing. */
	default boolean uses(VoyageSession session, Spot spot) {
		return false;
	}

	/** What the client is told of it with the state (written into {@code state} under a name of its own). */
	default void state(VoyageSession session, CompoundTag state) {
	}
}
