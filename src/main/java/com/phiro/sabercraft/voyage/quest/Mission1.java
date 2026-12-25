package com.phiro.sabercraft.voyage.quest;

import java.util.ArrayList;
import java.util.List;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.quest.m1.Arrival;
import com.phiro.sabercraft.voyage.quest.m1.Evening;
import com.phiro.sabercraft.voyage.quest.m1.FogWalk;
import com.phiro.sabercraft.voyage.quest.m1.Harbour;

/** Phase 34: the first mission. */
public final class Mission1 {
	public static final String ID = "m1";

	private Mission1() {
	}

	public static Quest quest() {
		Quest quest = Quest.main(1, ID).tidy().reward(s -> {
			s.give(120);
			s.resonance(3);
		});
		Arrival.stages(quest);
		Harbour.stages(quest);
		FogWalk.stages(quest);
		Evening.stages(quest);
		return quest;
	}

	public static List<Film> films() {
		List<Film> films = new ArrayList<>();
		films.add(dream());
		films.addAll(Arrival.films());
		films.addAll(Harbour.films());
		films.addAll(FogWalk.films());
		films.addAll(Evening.films());
		films.forEach(Film::sheathed);
		return films;
	}

	private static Film dream() {
		return Film.of("m1.dream")
				.stand("falcon:bunk")
				.music("none")
				.black(330)
				.show(10, s -> s.sound("voyage.dream_fog"))
				.show(20, s -> s.sound("voyage.lullaby_hum"))
				.say(50, "voice", "m1.dream.1")
				.say(105, "me", "m1.dream.2")
				.say(160, "voice", "m1.dream.3")
				.say(220, "voice", "m1.dream.4")
				.say(280, "voice", "m1.dream.5")
				.shot(90, Point.at(5.6, 7.75, 25.6), Point.at(7.0, 9.4, 25.2), Point.at(5.6, 7.9, 25.6), Point.at(9.0, 8.8, 25.0))
				.fadeIn(34).without()
				.shot(120, Point.at(8.3, 8.9, 22.9), Point.near("", 0, 1.3, 0), Point.at(7.6, 8.8, 22.6), Point.near("", 0, 1.35, 0))
				.radio(14, "kestrel", "m1.wake.1")
				.fadeOut(8);
	}
}
