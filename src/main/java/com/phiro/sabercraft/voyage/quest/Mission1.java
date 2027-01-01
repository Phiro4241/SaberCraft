package com.phiro.sabercraft.voyage.quest;

import java.util.ArrayList;
import java.util.List;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Where;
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

	/** The edge of one's own bunk. */
	private static final Where EDGE = new Where(Where.FALCON, new net.minecraft.world.phys.Vec3(6.72, 7.62, 25.5), -90.0F);

	private static Film dream() {
		return Film.of("m1.dream")
				.stand("falcon:bunk")
				.music("none")
				.black(344)
				.show(10, s -> s.sound("voyage.dream_fog"))
				.show(20, s -> s.sound("voyage.lullaby_hum"))
				.say(50, "voice", "m1.dream.1")
				.say(120, "me", "m1.dream.2")
				.say(178, "voice", "m1.dream.3")
				.say(238, "voice", "m1.dream.4")
				.say(296, "voice", "m1.dream.5")
				// Awake: what one sees from the pillow, the bunk above, then past its posts the room and the door.
				.shot(92, Point.at(4.75, 7.98, 25.5), Point.at(5.9, 8.72, 25.42), Point.at(5.25, 8.16, 25.5), Point.at(9.4, 8.34, 25.1))
				.ease(Film.Ease.SMOOTH).fadeIn(34).free().without()
				.at(0, s -> Sit.down(s, EDGE))
				// On the edge of the bunk, and up.
				.shot(144, Point.at(9.35, 8.72, 23.25), Point.at(6.6, 8.3, 25.5), Point.at(9.05, 8.68, 23.5), Point.at(6.9, 8.4, 25.45))
				.ease(Film.Ease.SMOOTH).free()
				.radio(14, "kestrel", "m1.wake.1")
				.show(66, s -> s.sound("voyage.chair_scrape", null, 0.35F, 0.7F))
				.at(72, s -> Sit.up(s, Where.of("falcon:bunk")))
				.fadeOut(8);
	}
}
