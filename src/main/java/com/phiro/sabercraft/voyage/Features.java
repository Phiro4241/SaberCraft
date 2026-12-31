package com.phiro.sabercraft.voyage;

import java.util.List;

/** Phase 34: everything that goes on beside the quests, in the order it is asked. */
public final class Features {
	private static final List<Feature> ALL = List.of(
			new Lessons(),
			new Pathfinder(),
			new Residents(),
			new SmallEvents(),
			new Wildlife(),
			new Skies(),
			new Finds(),
			new Secrets(),
			new Fights(),
			new Force(),
			new Companions(),
			new Vehicles(),
			new Flight(),
			new Shops(),
			new Games(),
			new Travel(),
			new Gangway(),
			new Lamps(),
			new Devices(),
			new Call(),
			new Wardrobe(),
			new com.phiro.sabercraft.voyage.quest.s4.Rerun(),
			new com.phiro.sabercraft.voyage.quest.s5.Signal(),
			new com.phiro.sabercraft.voyage.quest.s6.After(),
			new com.phiro.sabercraft.voyage.quest.FreePlay());

	private Features() {
	}

	public static List<Feature> all() {
		return ALL;
	}
}
