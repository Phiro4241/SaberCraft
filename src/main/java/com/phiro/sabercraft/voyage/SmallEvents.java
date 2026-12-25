package com.phiro.sabercraft.voyage;

import com.phiro.sabercraft.voyage.folk.Happenings;

/**
 * Phase 34: small things that happen in the streets now and then (a barrow breaks down, a lamp goes
 * out, somebody sings), some minutes apart and never while a quest holds the player. Which there
 * are and how they go stands in {@code voyage.folk} ({@link Happenings}), what is said in
 * {@code voyage/res_events.txt}. How one went is kept: {@code ev.<name>.good}, {@code ev.<name>.left}.
 */
public final class SmallEvents implements Feature {
	@Override
	public void tick(VoyageSession s) {
		Happenings.of(s).tick(s);
	}

	/** One of them at once, if there is room for it (for tests and quests). */
	public static boolean start(VoyageSession s, String name) {
		return Happenings.of(s).start(s, name);
	}

	/** Which one goes on and how far it is (for tests). */
	public static String tell(VoyageSession s) {
		return Happenings.of(s).tell();
	}
}
