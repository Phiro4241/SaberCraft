package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.quest.s1.Catch;
import com.phiro.sabercraft.voyage.quest.s1.CatchFilms;
import com.phiro.sabercraft.voyage.quest.s1.Shore;

/**
 * Phase 34: a side quest: the last catch. What becomes of it is kept in {@code s1.free} or
 * {@code s1.landed} ({@code s1.waited}: by nobody's hand), what else came up in {@code s1.plate}.
 */
public final class SideCatch {
	public static final String ID = "s1";

	private SideCatch() {
	}

	public static @Nullable Quest quest() {
		Hooks.on("s1.help", Shore::help);
		Hooks.on("s1.lamp", Shore::lamp);
		Quest quest = Quest.side(ID).reward(s -> {
			s.give(40);
			s.resonance(s.has("s1.free") ? 2 : 1);
		});
		Catch.stages(quest);
		return quest;
	}

	public static List<Film> films() {
		return CatchFilms.all();
	}
}
