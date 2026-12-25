package com.phiro.sabercraft.voyage.quest.s2;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Side;

/** Phase 34: the last pictures of the nameless grave: a bell from the town, seven strokes and one. */
public final class GraveFilms {
	private GraveFilms() {
	}

	public static List<Film> all() {
		return List.of(last(), light(false), light(true));
	}

	private static Where by(VoyageSession s, double x, double z, Vec3 to) {
		Where where = Side.ground(s, x, 103.6, z, 0.0F);
		return where.facing(Where.look(where.at(), to));
	}

	private static void rings(VoyageSession s, boolean last) {
		s.sound(last ? "voyage.bell_extra" : "voyage.bell", Grave.BELL, last ? 1.8F : 1.4F, 0.92F);
	}

	/** Two on a bench, or whoever it is; and then the slope. */
	private static Film last() {
		Film film = Film.of("s2.last").stand(s -> Carving.BEFORE).end(s -> Where.map(199.4, 104.0, 298.0, -60.0F)).music("none")
				.shot(150, Point.at(194.4, 105.9, 288.3), Point.at(200.2, 105.0, 299.0), Point.at(194.9, 105.7, 289.3), Point.at(200.6, 105.1, 299.6)).fov(0.92).without()
				.at(0, s -> {
					Evening.people(s);
					String end = Evening.end(s);

					for (String key : List.of("oswin", "bo", "wenna", "jorin")) {
						Actor actor = s.actor(key);

						if (actor != null) {
							actor.act("");
							actor.hold("");
						}
					}

					if (end.equals("tam")) {
						s.actor("oswin").at(Where.map(197.1, 104.0, 292.75, 0.0F)).pose(Actor.Pose.SIT).act("");
						s.actor("bo").at(Where.map(198.3, 104.0, 292.75, 0.0F)).pose(Actor.Pose.SIT).act("cower");
						s.actor("bo").act("think");
					} else if (end.equals("tam.late")) {
						s.actor("bo").at(Where.map(197.1, 104.0, 292.75, 0.0F)).pose(Actor.Pose.SIT).act("think");
					} else if (end.equals("jorin.wenna")) {
						s.actor("wenna").at(Where.map(197.1, 104.0, 292.75, 0.0F)).pose(Actor.Pose.SIT).act("");
						s.actor("bo").at(Where.map(198.4, 104.0, 292.75, 0.0F)).pose(Actor.Pose.SIT).act("");
					}
				})
				.show(10, s -> s.sound("voyage.house_creak", new Vec3(196.0, 108.0, 292.0), 0.7F, 0.8F))
				.shot(300, Point.at(190.9, 105.7, 145.0), Point.at(196.0, 104.0, 148.4), Point.at(190.6, 106.4, 144.5), Point.at(198.0, 105.4, 150.0)).fov(0.95).without()
				.at(0, s -> {
					s.music("music.voyage_farewell");
					String end = Evening.end(s);

					// (Nine flowers, whoever is there.)
					if (end.equals("jorin.wenna")) {
						s.actor("wenna").at(by(s, 195.6, 148.9, Grave.STONE)).pose(Actor.Pose.STAND).act("talk");
						s.actor("bo").at(by(s, 196.6, 147.0, Grave.STONE)).pose(Actor.Pose.STAND).act("");
					} else if (s.actor("bo") != null) {
						s.actor("bo").at(by(s, 195.4, 148.7, Grave.STONE)).pose(Actor.Pose.KNEEL).act("pray");
					}

					s.dismiss("oswin");
				});

		for (int i = 0; i < 7; i++) {
			film.show(20 + i * 26, s -> rings(s, false));
		}

		return film.show(230, s -> rings(s, true)).fadeOut(30);
	}

	/** Somebody has made some light. (Alone: she who used to fill it is not there.) */
	private static Film light(boolean alone) {
		Film film = Film.of(alone ? "s2.light.alone" : "s2.light").stand(s -> Side.ground(s, 197.0, 103.6, 149.0, 125.0F)).music("music.voyage_farewell")
				.shot(150, Point.at(196.6, 104.5, 150.2), Point.at(193.9, 104.4, 147.4), Point.at(196.9, 104.7, 149.6), Point.at(194.0, 104.6, 147.2)).fov(0.86)
				.at(0, s -> {
					Evening.people(s);
					Actor other = s.actor("wenna") != null ? s.actor("wenna") : s.actor("oda");
					other.act("listen");
					s.actor("bo").act("");
				});

		if (!alone) {
			film.say(40, "wenna", "s2.none.1");
		}

		film.shot(420, Point.at(190.9, 105.7, 145.0), Point.at(196.0, 104.2, 148.6), Point.at(189.9, 107.2, 143.4), Point.at(199.0, 105.4, 151.0)).fov(0.95);

		for (int i = 0; i < 7; i++) {
			film.show(6 + i * 24, s -> rings(s, false));
		}

		return film.show(180, s -> rings(s, true))
				.say(214, "bo", "s2.none.2")
				.say(270, alone ? "oda" : "wenna", "s2.none.3")
				.say(340, "bo", "s2.none.4").fadeOut(30);
	}
}
