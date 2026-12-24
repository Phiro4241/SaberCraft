package com.phiro.sabercraft.voyage;

import java.util.List;

/** Phase 34: everything that goes on beside the quests, in the order it is asked. */
public final class Features {
	private static final List<Feature> ALL = List.of(
			new Pathfinder());

	private Features() {
	}

	public static List<Feature> all() {
		return ALL;
	}
}
