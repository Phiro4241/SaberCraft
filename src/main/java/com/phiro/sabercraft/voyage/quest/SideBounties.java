package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Quest;
import org.jspecify.annotations.Nullable;

/** Phase 34: a side quest: the bounties. */
public final class SideBounties {
	public static final String ID = "s6";

	private SideBounties() {
	}

	public static @Nullable Quest quest() {
		return null;
	}

	public static List<Film> films() {
		return List.of();
	}
}
