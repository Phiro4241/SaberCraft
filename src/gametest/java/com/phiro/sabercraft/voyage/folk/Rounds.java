package com.phiro.sabercraft.voyage.folk;

import com.phiro.sabercraft.voyage.VoyageSession;

/** Development tool, Phase 34: puts somebody on one of the rounds now, so that a script need not wait for chance to do it. */
public final class Rounds {
	private Rounds() {
	}

	/** False: nobody could come there. Who is on that round already is enough. */
	public static boolean put(VoyageSession s, String id) {
		Loop loop = Loop.of(id);

		if (loop == null) {
			throw new AssertionError("no round " + id);
		}

		Crowd crowd = Life.of(s).crowd;
		return crowd.all().stream().anyMatch(soul -> soul.loop == loop) || crowd.come(s, loop, true) != null;
	}
}
