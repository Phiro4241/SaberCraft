package com.phiro.sabercraft.voyage.quest;

import com.phiro.sabercraft.voyage.VoyageSession;

/** Phase 34: what every side quest asks before it takes the player along. */
public final class Side {
	private Side() {
	}

	/**
	 * Whether a side quest may have the player, the clock and the people now: nothing else holds them
	 * (the stage it asks from must not hold them itself). If not, a thought says so.
	 */
	public static boolean free(VoyageSession s) {
		boolean free = quiet(s);

		if (!free && !s.filming() && !s.talking() && !s.failing()) {
			s.bark("me", "side.busy");
		}

		return free;
	}

	/** The same without a word. */
	public static boolean quiet(VoyageSession s) {
		return s.travelRefused() == null && s.life() && !s.still();
	}
}
