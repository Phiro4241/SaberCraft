package com.phiro.sabercraft.voyage.quest.m4;

import java.util.List;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the films of the fourth mission. */
public final class Films4 {
	private Films4() {
	}

	public static List<Film> all() {
		return List.of(arrive(), elin(), alarm(), left(), saved(), sleep());
	}

	/** Dusk, the fort from the sea, the wall, and on the wreck above it a man who has been here for hours. */
	private static Film arrive() {
		return Film.of("m4.arrive")
				.stand(s -> Where.map(370.4, 135.0, 82.6, -62.0F))
				.music("none")
				.shot(140, Point.at(352.0, 110.5, 141.0), Point.at(404.0, 120.0, 108.0), Point.at(357.0, 116.0, 136.0), Point.at(404.0, 119.0, 108.0))
				.fadeIn(30)
				.at(6, s -> s.sound("voyage.wind_high"))
				.show(20, s -> s.sound("voyage.bell_low", Where.of("fort.gate").at(), 3.0F, 0.8F))
				.shot(95, Point.at(371.0, 108.0, 114.5), Point.at(380.8, 109.4, 112.8), Point.at(372.2, 107.9, 114.2), Point.at(380.8, 109.4, 112.8))
				.shot(110, Point.by("hale", 1.5, 1.9, -3.2), Point.by("hale", -3.0, -2.2, 8.0), Point.by("hale", 1.1, 1.75, -2.6), Point.by("hale", -3.0, -2.4, 8.0))
				.say(34, "hale", "m4.arrive.1")
				.shot(188, Point.by("hale", -0.9, 1.15, 1.9), Point.near("hale", 0.0, 1.05, 0.0), Point.by("hale", -0.6, 1.1, 1.7), Point.near("hale", 0.0, 1.08, 0.0))
				.fov(0.8)
				.say(20, "hale", "m4.arrive.2")
				.at(92, s -> hale(s).act("think"))
				.say(98, "hale", "m4.arrive.3")
				.shot(192, Point.at(375.6, 136.3, 81.8), Point.between(Point.near("hale", 0.0, 1.1, 0.0), Point.near("", 0.0, 1.3, 0.0), 0.5), Point.at(375.2, 136.3, 82.2),
						Point.between(Point.near("hale", 0.0, 1.1, 0.0), Point.near("", 0.0, 1.3, 0.0), 0.5))
				.say(16, "hale", "m4.arrive.4")
				.at(20, s -> hale(s).act("lookout").hold("binoculars"))
				.fadeOut(10)
				.radio(102, "kestrel", "m4.arrive.5");
	}

	private static Actor hale(VoyageSession s) {
		Actor hale = s.actor("hale");
		return hale != null ? hale : s.cast("hale", "fort.lookout");
	}

	/** The round room: she has had her shoes on for three days. */
	private static Film elin() {
		return Film.of("m4.elin")
				.stand(s -> Where.of("fort.elin.door").plus(-0.6, 0.0, 0.0))
				.end(s -> Where.map(428.2, 99.0, 112.6, -90.0F))
				.music("music.voyage_elin")
				// (On the edge of the bed: a seat lies at the height of the floor.)
				.at(0, s -> s.cast("elin", Where.map(432.25, 98.93, 109.98, 0.0F)).pose(Actor.Pose.SIT).act(""))
				.shot(80, Point.at(434.4, 100.7, 109.5), Point.at(426.0, 100.5, 112.4), Point.at(434.1, 100.6, 109.7), Point.at(426.0, 100.4, 112.4))
				.free()
				.fadeIn(12)
				.at(26, s -> {
					s.show("fort.elin.open", true);
					s.sound("voyage.door_heavy", Where.of("fort.elin.door").at(), 1.2F, 0.8F);
				})
				.shot(84, Point.by("elin", -0.6, 1.0, 1.8), Point.near("elin", 0.0, 0.95, 0.0), Point.by("elin", -0.45, 0.98, 1.6), Point.near("elin", 0.0, 0.97, 0.0))
				.free()
				.fov(0.75)
				.say(18, "elin", "m4.room.1")
				.shot(64, Point.by("elin", 0.95, 0.8, 1.35), Point.by("elin", 0.0, 0.5, 0.4), Point.by("elin", 0.8, 0.78, 1.3), Point.by("elin", 0.0, 0.5, 0.4))
				.free()
				.fov(0.8)
				.say(10, "elin", "m4.room.2")
				.shot(118, Point.at(431.9, 100.4, 114.6), Point.at(430.9, 99.9, 111.4), Point.at(431.3, 100.35, 114.8), Point.at(429.3, 99.95, 112.4))
				.at(6, s -> {
					Actor girl = s.actor("elin");

					if (girl != null) {
						girl.pose = Actor.Pose.STAND;
						s.walk(girl, Where.map(429.3, 99.0, 112.5, 90.0F), 1.3, null);
					}
				})
				.say(30, "elin", "m4.room.3")
				.fadeOut(8);
	}

	/** The yard is empty. Then it is not. */
	private static Film alarm() {
		return Film.of("m4.alarm")
				.stand(s -> Yard.STAIR)
				.music("music.voyage_omen")
				.at(0, s -> {
					Yard.empty(s);
					s.showNow("fort.alarm", false);
					s.showNow("fort.gate.half", false);
					s.showNow("fort.gate.open", true);
				})
				.shot(64, Point.at(410.4, 107.7, 105.4), Point.at(415.4, 107.0, 108.0), Point.at(411.0, 107.5, 105.7), Point.at(415.4, 107.1, 108.0))
				.fadeIn(10)
				.at(30, s -> s.actor("elin").act("point"))
				.shot(84, Point.at(414.2, 107.6, 106.6), Point.at(396.0, 111.5, 112.2), Point.at(413.6, 107.8, 106.8), Point.at(393.0, 113.4, 112.8))
				.fov(0.9, 0.62)
				.say(8, "elin", "m4.alarm.1")
				.shot(86, Point.at(394.7, 113.7, 111.2), Point.near("hale", 0.0, 1.5, 0.0), Point.at(394.4, 113.7, 111.6), Point.near("hale", 0.0, 1.55, 0.0))
				.fov(0.9)
				.radio(14, "storm", "m4.alarm.2")
				.at(40, s -> {
					s.showNow("fort.alarm", true);
					s.sound("voyage.alarm_loop", Where.of("fort.yard.middle").at().add(0.0, 8.0, 0.0), 2.4F, 1.0F);
				})
				.shot(70, Point.at(396.6, 107.0, 113.8), Point.at(386.0, 108.4, 112.2), Point.at(395.6, 107.1, 113.6), Point.at(386.0, 108.0, 112.2))
				.shake(0.4)
				// (It comes down, and stops half way.)
				.at(8, s -> {
					s.showNow("fort.gate.half", true);
					s.showNow("fort.gate.open", false);
				})
				.show(20, s -> s.sound("voyage.door_heavy", Where.of("fort.gate").at(), 2.0F, 0.6F))
				.shot(126, Point.at(411.6, 106.5, 107.0), Point.near("stroud", 0.0, 1.5, 0.0), Point.at(411.0, 106.6, 107.8), Point.near("stroud", 0.0, 1.7, 0.0))
				.at(0, s -> {
					Actor captain = s.cast("stroud", Where.map(393.6, 106.0, 112.5, -90.0F));
					s.walk(captain, Yard.CAPTAIN, 2.5, null);
				})
				.say(34, "stroud", "m4.alarm.3")
				.radio(74, "hale", "m4.alarm.4")
				.shot(76, Point.by("stroud", -0.8, 1.95, 2.4), Point.near("stroud", 0.0, 1.85, 0.0), Point.by("stroud", -0.6, 1.95, 2.0), Point.near("stroud", 0.0, 1.88, 0.0))
				.fov(0.75)
				.say(16, "stroud", "m4.alarm.5")
				.fadeOut(8);
	}

	/** Twenty-two steps. She looks back; he does not come. */
	private static Film left() {
		return Film.of("m4.left")
				.stand(s -> Where.map(377.6, 106.0, 111.2, 78.0F))
				.music("none")
				.at(0, s -> {
					s.showNow("fort.gate.half", true);
					s.showNow("fort.alarm", true);
					s.cast("elin", Where.map(386.4, 106.0, 112.6, 90.0F));
					s.cast("hale", "fort.control.desk").act("steer");
				})
				.shot(96, Point.at(369.6, 107.4, 112.0), Point.at(386.0, 107.8, 112.4), Point.at(371.4, 107.2, 112.0), Point.at(382.0, 107.2, 112.4))
				.fadeIn(8)
				.at(4, s -> s.walk("elin", "fort.gate", 2.6, null))
				.say(52, "elin", "m4.left.1")
				.shot(120, Point.by("elin", 0.75, 0.55, 1.5), Point.near("elin", 0.0, 0.95, 0.0), Point.by("elin", 0.65, 0.5, 1.35), Point.near("elin", 0.0, 0.98, 0.0))
				.at(0, s -> {
					Actor girl = s.cast("elin", Where.map(379.0, 106.0, 112.9, -92.0F));
					girl.headPitch = -34.0F;
				})
				.fov(0.8)
				.radio(16, "hale", "m4.left.2")
				.say(66, "elin", "m4.left.3")
				.shot(130, Point.at(389.8, 113.9, 116.4), Point.near("hale", 0.4, 1.2, -0.4), Point.at(390.2, 113.8, 115.9), Point.near("hale", 0.2, 1.4, -0.2))
				.fov(0.9)
				.show(0, s -> s.sound("voyage.hammer", Where.of("fort.control").at(), 1.4F, 0.6F))
				.show(46, s -> s.sound("voyage.hammer", Where.of("fort.control").at(), 1.6F, 0.6F))
				.say(16, "hale", "m4.left.4")
				.radio(62, "elin", "m4.left.5")
				.show(92, s -> s.sound("voyage.hammer", Where.of("fort.control").at(), 2.0F, 0.55F))
				.shot(100, Point.by("hale", -0.5, 1.62, 1.35), Point.near("hale", 0.0, 1.62, 0.0), Point.by("hale", -0.4, 1.62, 1.15), Point.near("hale", 0.0, 1.64, 0.0))
				.fov(0.7)
				.say(24, "hale", "m4.left.6")
				.show(78, s -> s.sound("voyage.door_heavy", Where.of("fort.control").at(), 2.0F, 1.0F))
				.shot(130, Point.at(372.6, 107.2, 109.4), Point.at(382.0, 108.6, 112.6), Point.at(371.4, 107.4, 109.2), Point.at(382.0, 109.6, 112.6))
				.at(10, s -> s.showNow("fort.gate.half", false))
				.show(22, s -> {
					s.sound("voyage.door_heavy", Where.of("fort.gate").at(), 2.6F, 0.5F);
					s.effect("dust", Where.of("fort.gate").at().add(4.0, 0.3, 0.0), 2.4);
					s.shake(0.8, 12);
				})
				.shot(110, Point.by("elin", 0.55, 0.95, 1.5), Point.near("elin", 0.0, 0.98, 0.0), Point.by("elin", 0.5, 0.98, 1.4), Point.near("elin", 0.0, 1.0, 0.0))
				.fov(0.75)
				.say(34, "elin", "m4.left.7")
				.fadeOut(16);
	}

	/** Three come under the gate, and one of them is late. */
	private static Film saved() {
		return Film.of("m4.saved")
				.stand(s -> Where.map(377.2, 106.0, 114.6, -70.0F))
				.music("none")
				.at(0, s -> {
					s.showNow("fort.gate.half", true);
					s.showNow("fort.alarm", true);
					s.cast("elin", Where.map(378.4, 106.0, 111.4, -90.0F));
					s.cast("hale", Where.map(392.4, 106.0, 112.7, 90.0F));
				})
				.shot(100, Point.at(372.6, 106.9, 114.8), Point.at(386.0, 107.4, 112.4), Point.at(373.4, 106.9, 114.4), Point.at(383.0, 107.2, 112.4))
				.fadeIn(8)
				.at(6, s -> s.walk("hale", "fort.gate", 3.4, null))
				.say(20, "elin", "m4.saved.1")
				.show(58, s -> {
					Actor hale = s.actor("hale");

					if (hale != null) {
						s.sound("voyage.shield_hit", hale.pos(), 1.0F, 1.3F);
						s.effect("sparks", hale.pos().add(0.0, 1.1, 0.0), 0.9);
						hale.react(3, 90.0F, s.time());
					}
				})
				.shot(64, Point.at(373.0, 107.6, 110.2), Point.at(383.0, 108.4, 112.6), Point.at(372.6, 107.7, 110.0), Point.at(383.0, 108.4, 112.6))
				.at(6, s -> s.showNow("fort.gate.half", false))
				.show(18, s -> {
					s.sound("voyage.door_heavy", Where.of("fort.gate").at(), 2.6F, 0.5F);
					s.effect("dust", Where.of("fort.gate").at().add(4.0, 0.3, 0.0), 2.4);
					s.shake(1.0, 14);
				})
				.shot(120, Point.at(377.0, 107.3, 109.6), Point.at(379.4, 107.0, 112.6), Point.at(376.8, 107.2, 110.0), Point.at(379.6, 107.0, 112.7))
				.at(0, s -> {
					s.cast("hale", Where.map(380.4, 106.0, 113.4, 140.0F)).pose(Actor.Pose.KNEEL).act("kneelhurt");
					s.cast("elin", Where.map(379.2, 106.0, 112.0, -42.0F));
				})
				.say(36, "elin", "m4.saved.2")
				.say(82, "hale", "m4.saved.3")
				.shot(100, Point.by("hale", 0.55, 1.15, 1.5), Point.near("hale", 0.0, 1.15, 0.0), Point.by("hale", 0.45, 1.15, 1.35), Point.near("hale", 0.0, 1.15, 0.0))
				.fov(0.75)
				.say(14, "elin", "m4.saved.4")
				.say(56, "hale", "m4.saved.5")
				.shot(150, Point.by("elin", -0.6, 1.05, 1.45), Point.near("elin", 0.0, 1.0, 0.0), Point.by("elin", -1.5, 1.35, 1.6), Point.between(Point.near("elin", 0.0, 1.0, 0.0), Point.near("hale", 0.0, 1.0, 0.0), 0.5))
				.fov(0.75)
				.music("music.voyage_elin")
				// (Whoever plays looks out to the road afterwards, not back into the fort.)
				.at(0, s -> s.stand(Where.map(377.2, 106.0, 114.6, 58.0F)))
				.say(16, "elin", "m4.saved.6")
				.say(78, "hale", "m4.saved.7")
				.at(104, s -> {
					Actor girl = s.actor("elin");

					if (girl != null) {
						girl.act("hug");
						girl.at(Where.map(379.9, 106.0, 112.8, -40.0F));
					}

					hale(s).act("hug");
				})
				.fadeOut(10);
	}

	/** Aboard, in the middle of the night. */
	private static Film sleep() {
		return Film.of("m4.sleep")
				.stand("falcon:quarters")
				.music("music.voyage_elin")
				.at(0, s -> {
					s.cast("elin", "falcon:bunk.north").pose(Actor.Pose.LIE).act("sleep");
					s.cast("kestrel", "falcon:quarters.table").act("crossed");
				})
				.shot(130, Point.at(7.6, 8.75, 23.8), Point.near("elin", -0.3, 0.25, 0.0), Point.at(7.15, 8.6, 23.6), Point.near("elin", -0.3, 0.25, 0.0))
				.without()
				.fadeIn(26)
				.shot(130, Point.near("kestrel", 1.4, 1.5, 1.2), Point.near("kestrel", 0.0, 1.5, 0.0), Point.near("kestrel", 1.2, 1.5, 1.05), Point.near("kestrel", 0.0, 1.5, 0.0))
				.fov(0.8)
				.say(20, "kestrel", "m4.sleep.1")
				.say(84, "me", "m4.sleep.2")
				.fadeOut(10);
	}
}
