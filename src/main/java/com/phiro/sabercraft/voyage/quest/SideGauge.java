package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Quest;
import org.jspecify.annotations.Nullable;

/** Phase 34: a side quest: the signal. */
public final class SideGauge {
	public static final String ID = "s5";

	private SideGauge() {
	}

	public static @Nullable Quest quest() {
		return null;
	}

	public static List<Film> films() {
		return List.of();
	}
}
