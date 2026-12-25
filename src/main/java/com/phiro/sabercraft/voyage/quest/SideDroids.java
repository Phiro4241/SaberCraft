package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.quest.s3.DroidFilms;
import com.phiro.sabercraft.voyage.quest.s3.Droids;

/**
 * Phase 34: a side quest: what droids forget. Five cores ({@code got.core.1..5}), and what he was
 * told of the fifth: {@code s3.told}, {@code s3.kept} or {@code s3.lied}.
 */
public final class SideDroids {
	public static final String ID = "s3";

	private SideDroids() {
	}

	public static @Nullable Quest quest() {
		Quest quest = Quest.side(ID).reward(s -> {
			s.give(50);
			s.resonance(2);
		});
		Droids.stages(quest);
		return quest;
	}

	public static List<Film> films() {
		return DroidFilms.all();
	}
}
