package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: four strokes, which do not exist. Up into a tower that will not stand much longer, to an
 * old man who needs somebody at the rope: there are still boats out there that find their way by ear.
 * Seven strokes they need. The eighth is another matter.
 */
final class LastBell {
	private static final Vec3 BELL = Where.of("town.tower.bell").at();
	private static final Vec3 ROPE = Where.of("town.tower.rope").at();
	private static final Where TOP = Where.of("town.tower.ladder").plus(0.0, 0.0, 1.0);
	private static final int SWING = 46;
	private static final int WINDOW = 11;

	private LastBell() {
	}

	/** The new rope, and a barricade that kept one of the charges away from the wall: with both of them it holds. */
	static boolean holds(VoyageSession s) {
		return s.has("c2.bell") && s.has("c2.barricades");
	}

	static void stages(Quest quest) {
		Night.at(quest, "four", 23.5, Night.KNEE + 0.01F)
				.at(s -> Where.map(301.6, 86.0, 238.6, 90.0F))
				.music("music.voyage_tide")
				.goal(LastBell::way)
				.enter(s -> {
					Town.clear(s);
					Night.lamps(s, true);
					Night.bell(s, 4);
					oswin(s);
					Fights.pack(s, "m8.last", "fogjaw", Night.many(s, 2), Where.map(276.0, 87.0, 243.0, 0.0F));
				})
				.tick(s -> {
					groans(s, 90);

					if (s.every("m8.four", 260) && s.age() > 100) {
						Night.bell(s, 4);
					}
				})
				.until(s -> s.pos().y > 103.0 && s.near(BELL, 13.0));

		Night.at(quest, "eight", 23.6, Night.KNEE + 0.01F)
				.at(s -> TOP)
				.music("music.voyage_farewell")
				.goal(s -> ROPE.add(0.0, 1.9, 0.0))
				.enter(s -> {
					Town.clear(s);
					oswin(s);
					s.after(s.restored() ? 30 : 10, () -> s.talk(s.restored() ? "m8.top.again" : "m8.top", () -> s.set("tmp.m8.ring"), "oswin"));
				})
				.part("strokes", s -> s.count("tmp.m8.strokes") >= 7)
				.use("m8.pull", LastBell::pull)
				.tick(LastBell::swings)
				.until(s -> false);

		Night.at(quest, "falls", 23.7, Night.KNEE + 0.01F)
				.at(s -> Where.map(276.6, 87.0, 244.6, 60.0F))
				.silent()
				.music("none")
				.enter(s -> {
					Town.clear(s);
					s.film(holds(s) ? "m8.both" : "m8.alone", VoyageSession::next);
				});
	}

	private static void oswin(VoyageSession s) {
		Actor oswin = s.cast("oswin", Where.of("town.tower.rope").plus(1.4, 0.0, -0.6).facing(70.0F));
		oswin.act("haul");
		oswin.hold("");
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		return s.pos().y < 100.0 && s.near(Where.of("town.tower.foot").at(), 7.0) ? Where.of("town.tower.ladder").at().add(0.0, -8.0, 0.0) : s.near(BELL, 40.0) && s.pos().y > 95.0 ? BELL : Where.of("town.tower.foot").at().add(0.0, 2.0, 0.0);
	}

	/** It works in the walls. */
	private static void groans(VoyageSession s, int apart) {
		if (s.every("m8.groan", apart) && s.near(BELL, 32.0)) {
			s.sound("voyage.quake", BELL.add(0.0, -8.0, 0.0), 1.6F, 0.8F + s.random.nextFloat() * 0.3F);
			s.shake(0.3 + s.random.nextFloat() * 0.25, 16);
			s.effect("dust", s.pos().add(s.random.nextDouble() * 4.0 - 2.0, 3.0, s.random.nextDouble() * 4.0 - 2.0), 1.4);
		}
	}

	private static void swings(VoyageSession s) {
		groans(s, 130);

		if (!s.has("tmp.m8.ring") || s.talking() || s.has("tmp.m8.end")) {
			return;
		}

		if (s.spot("m8.pull") == null) {
			s.spot("m8.pull", ROPE.add(0.0, 1.3, 0.0)).text("m8.pull").radius(1.2F).reach(4.2F);
			s.count("tmp.m8.swing", SWING / 2);
			s.hint("hint.m8.pull");
		}

		int swing = s.add("tmp.m8.swing", 1) % SWING;

		if (swing == 0) {
			s.sound("voyage.rope_creak", ROPE.add(0.0, 2.0, 0.0), 1.4F, 1.25F);
		}

		if (swing == SWING - 7 && s.count("tmp.m8.strokes") < 2 && s.count("tmp.m8.swing") > SWING) {
			s.bark("oswin", "m8.pull.now");
		}
	}

	private static void pull(VoyageSession s) {
		int swing = s.count("tmp.m8.swing") % SWING;
		int off = Math.min(swing, SWING - swing);
		Actor oswin = s.actor("oswin");

		if (off > WINDOW + s.count("tmp.m8.missed") * 2) {
			s.add("tmp.m8.missed", 1);
			s.sound("voyage.rope_creak", ROPE, 0.8F, 0.6F);
			return;
		}

		int strokes = s.add("tmp.m8.strokes", 1);
		s.sound("voyage.bell", BELL, 5.0F, 1.0F);
		s.shake(0.25 + strokes * 0.09, 18);
		s.effect("dust", BELL.add(0.0, 1.4, 0.0), 1.0 + strokes * 0.2);

		if (oswin != null) {
			oswin.act(strokes % 2 == 0 ? "haul" : "nod");
		}

		if (strokes == 2 || strokes == 4 || strokes == 6) {
			// Out there one light after the other finds the way.
			s.after(20, () -> s.bark("oswin", "m8.eight." + strokes));
		}

		if (strokes == 5) {
			s.sound("voyage.stone_wrong", BELL.add(0.0, -6.0, 0.0), 2.0F, 0.5F);
			s.shake(0.9, 30);
		}

		if (strokes >= 7) {
			s.set("tmp.m8.end");
			s.unspot("m8.pull");
			s.after(50, () -> s.talk(holds(s) ? "m8.eighth.both" : "m8.eighth.alone", () -> s.go(Afternoon.ID, "falls"), "oswin"));
		}
	}

	// --- The films -------------------------------------------------------------------------------------------------------

	private static final Where OUTSIDE = Where.map(276.6, 87.0, 244.6, 60.0F);

	/** The eighth stroke, together; then the tower goes, and a new rope does not. */
	static Film both() {
		Film film = Film.of("m8.both").stand(s -> OUTSIDE).end(s -> OUTSIDE).music("none").unskippable();
		film.shot(70, Point.at(283.0, 94.0, 256.0), Point.at(263.0, 107.0, 250.0), Point.at(282.0, 93.0, 255.0), Point.at(263.0, 107.4, 250.0)).without()
				.show(24, s -> rings(s, 1.0F));
		film.shot(54, Point.at(286.4, 90.0, 239.0), Point.at(263.0, 104.0, 250.0)).without().shake(0.35)
				.show(0, s -> crumbles(s))
				.show(20, s -> crumbles(s));
		film.shot(40, Point.at(290.0, 97.0, 262.0), Point.at(262.0, 100.0, 250.0)).without().shake(0.7)
				.show(0, s -> crumbles(s))
				.at(12, s -> falls(s))
				.fadeOut(8);
		film.black(56).show(6, s -> s.sound("voyage.rope_creak", null, 1.4F, 0.6F)).show(30, s -> s.sound("voyage.rope_creak", null, 1.2F, 0.7F));
		film.shot(150, Point.at(277.8, 88.0, 242.6), Point.at(275.4, 87.8, 246.0), Point.at(278.2, 88.3, 242.2), Point.at(275.4, 87.9, 246.0)).fadeIn(20)
				.at(0, s -> {
					Actor oswin = s.cast("oswin", Where.map(275.2, 87.0, 246.2, -40.0F));
					oswin.pose(Actor.Pose.GROUND).act("");
					oswin.hold("hawser");
				})
				.say(34, "oswin", "m8.film.oswin1")
				.say(98, "oswin", "m8.film.oswin2");
		film.shot(60, Point.at(280.0, 91.0, 240.0), Point.at(266.0, 90.0, 250.0), Point.at(281.0, 92.0, 239.0), Point.at(266.0, 90.0, 250.0)).fadeOut(16);
		return film;
	}

	/** The player is down; he is not. Everybody in the town counts along. */
	static Film alone() {
		Film film = Film.of("m8.alone").stand(s -> OUTSIDE).end(s -> OUTSIDE).music("none").unskippable();
		film.shot(90, Point.at(278.4, 88.3, 243.4), Point.at(264.0, 106.0, 250.0), Point.at(278.0, 88.4, 243.7), Point.at(264.0, 107.0, 250.0))
				.at(0, s -> people(s));
		film.shot(96, Point.at(270.2, 109.4, 256.2), Point.at(263.4, 109.0, 250.4), Point.at(269.2, 109.4, 255.2), Point.at(263.0, 109.2, 250.4)).without().free()
				.at(0, s -> {
					Actor oswin = s.cast("oswin", Where.map(261.6, 105.0, 251.0, -100.0F));
					oswin.hold("hammer");
					oswin.act("");
				})
				.say(14, "oswin", "m8.film.tam")
				.at(76, s -> {
					Actor oswin = s.actor("oswin");

					if (oswin != null) {
						oswin.act("hammer");
					}
				});
		film.shot(80, Point.at(283.0, 88.6, 238.0), Point.at(272.0, 90.0, 246.0), Point.at(283.6, 88.8, 237.4), Point.at(272.0, 90.4, 246.0))
				.show(4, s -> rings(s, 0.96F));
		film.shot(56, Point.at(290.0, 97.0, 262.0), Point.at(262.0, 103.0, 250.0)).without().shake(0.6)
				.at(0, s -> s.dismiss("oswin"))
				.show(0, s -> crumbles(s))
				.at(26, s -> falls(s))
				.fadeOut(10);
		film.black(50);
		film.shot(130, Point.at(281.4, 88.2, 240.6), Point.at(277.6, 88.0, 239.6), Point.at(281.8, 88.3, 240.8), Point.at(277.6, 88.1, 239.6)).fadeIn(24).without()
				.say(40, "sefa", "m8.film.eight");
		film.shot(70, Point.at(284.0, 91.0, 233.0), Point.at(266.0, 88.0, 250.0), Point.at(285.0, 92.0, 232.0), Point.at(266.0, 88.0, 250.0)).fadeOut(18).without();
		return film;
	}

	private static void people(VoyageSession s) {
		s.cast("sefa", Where.map(277.4, 87.0, 239.4, 50.0F)).hold("book");
		List<String> looks = List.of("docker:4", "old:9", "woman:6", "child:4", "farmer:5");

		for (int i = 0; i < looks.size(); i++) {
			Town.thing(s, "m8.stand." + i, looks.get(i), Where.map(273.4 + i * 1.7, 87.0, 241.6 - i % 2 * 1.4, 60.0F - i * 8.0F));
		}
	}

	private static void rings(VoyageSession s, float pitch) {
		s.sound("voyage.bell_extra", BELL, 8.0F, pitch);
	}

	private static void crumbles(VoyageSession s) {
		for (int i = 0; i < 6; i++) {
			s.effect("dust", new Vec3(256.0 + s.random.nextDouble() * 12.0, 90.0 + s.random.nextDouble() * 16.0, 244.0 + s.random.nextDouble() * 12.0), 2.6);
		}

		s.sound("voyage.quake", BELL.add(0.0, -10.0, 0.0), 3.0F, 0.7F);
	}

	private static void falls(VoyageSession s) {
		s.show("town.tower.fallen", true);
		s.sound("voyage.pillar_sink", BELL.add(0.0, -10.0, 0.0), 4.0F, 0.6F);
		s.sound("voyage.wood_break", BELL.add(0.0, -10.0, 0.0), 4.0F, 0.5F);

		if (!holds(s)) {
			s.set("c2.oswin.dead");
		}

		for (int i = 0; i < 9; i++) {
			s.effect("dust", new Vec3(254.0 + i * 2.6, 89.0 + i % 3 * 3.0, 244.0 + i * 5 % 13), 4.0);
		}
	}
}
