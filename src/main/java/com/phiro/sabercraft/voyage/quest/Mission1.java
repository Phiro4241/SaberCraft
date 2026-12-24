package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;

/** Phase 34: the first mission. */
public final class Mission1 {
	public static final String ID = "m1";

	private Mission1() {
	}

	public static Quest quest() {
		Quest quest = Quest.main(1, ID);

		quest.stage("wake")
				.at("falcon:bunk")
				.silent()
				.held()
				.hour(19.0, true)
				.enter(s -> {
					crew(s);
					s.film("m1.dream", after -> after.next());
				});

		quest.stage("crew")
				.at("falcon:bunk")
				.held()
				.hour(19.0, true)
				.music("music.voyage_aboard")
				.enter(Mission1::crew)
				.talk("kestrel", "m1.kestrel")
				.talk("mira", "m1.mira")
				.talk("dax", "m1.dax")
				.talk("tamsin", "m1.tamsin")
				.talk("rorrak", "m1.rorrak")
				.talk("r2v7", "m1.r2v7")
				.part("kestrel", "m1.kestrel")
				.part("mira", "m1.mira")
				.part("dax", "m1.dax")
				.until(s -> s.has("m1.kestrel") && s.has("m1.mira") && s.has("m1.dax"));

		return quest;
	}

	/** Everyone aboard, where they are while the ship flies. */
	static void crew(VoyageSession s) {
		s.cast("kestrel", "falcon:station.seat").pose(Actor.Pose.SIT).act("tinker");
		s.cast("mira", "falcon:hold.table").act("read");
		s.cast("dax", "falcon:pilot").pose(Actor.Pose.SIT).act("steer");
		s.cast("rorrak", "falcon:engine.drive").act("repair");
		s.cast("r2v7", "falcon:hold.east");

		if (s.has("ch1.opt.prisoner")) {
			s.cast("tamsin", "falcon:couch.1").pose(Actor.Pose.SIT).act("drink").hold("mug");
		}
	}

	public static List<Film> films() {
		return List.of(Film.of("m1.dream")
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
				.fadeOut(8));
	}
}
