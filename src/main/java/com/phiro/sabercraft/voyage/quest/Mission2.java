package com.phiro.sabercraft.voyage.quest;

import java.util.ArrayList;
import java.util.List;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.quest.m2.Climb;
import com.phiro.sabercraft.voyage.quest.m2.Lantern;
import com.phiro.sabercraft.voyage.quest.m2.Morning;
import com.phiro.sabercraft.voyage.quest.m2.Town;
import org.jspecify.annotations.Nullable;

/** Phase 34: the second mission. */
public final class Mission2 {
	public static final String ID = "m2";

	private Mission2() {
	}

	public static @Nullable Quest quest() {
		Quest quest = Quest.main(2, ID).tidy().reward(s -> {
			s.give(120);
			s.resonance(3);
		});
		Morning.stages(quest);
		Town.stages(quest);
		Climb.stages(quest);
		Lantern.stages(quest);
		return quest;
	}

	public static List<Film> films() {
		List<Film> films = new ArrayList<>();
		films.addAll(Morning.films());
		films.addAll(Town.films());
		films.addAll(Climb.films());
		films.addAll(Lantern.films());
		// (In the one with the light the blade may well be what gives it.)
		films.stream().filter(film -> !film.id.equals("m2.light")).forEach(Film::sheathed);
		return films;
	}
}
