package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Kit;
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
	private static final Where TOP = Where.map(259.3, 105.0, 249.5, -53.0F);
	private static final int SWING = Bellrope.SWING;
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
					// (What was thrown out lies there, and the last two of the children stand in the hatch while one runs off.)
					Town.clear(s, Seat.left());
					Night.lamps(s, true);
					Night.bell(s, 4);
					oswin(s);
					Kit.hands(s, true);
					Night.vial(s, 3, 50);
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
		Actor oswin = s.cast("oswin", Bellrope.OSWIN);
		oswin.act("ring");
		oswin.hold("");
		oswin.talks = false;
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
			s.count("tmp.m8.turn", 0);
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
		int hit = Bellrope.pulled(s, WINDOW + s.count("tmp.m8.missed") * 2);
		Actor oswin = s.actor("oswin");

		if (hit <= 0) {
			s.add("tmp.m8.missed", hit < 0 ? 1 : 0);
			return;
		}

		int strokes = s.add("tmp.m8.strokes", 1);
		s.sound("voyage.bell", BELL, 5.0F, 1.0F);
		s.shake(0.25 + strokes * 0.09, 18);
		s.effect("dust", BELL.add(0.0, 1.4, 0.0), 1.0 + strokes * 0.2);

		if (oswin != null) {
			oswin.act(strokes % 2 == 0 ? "ring" : "nod");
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
		Film film = Film.of("m8.both").stand(s -> OUTSIDE).end(s -> OUTSIDE).music("none").great();
		film.shot(76, Point.at(272.0, 114.0, 272.0), Point.at(263.0, 109.6, 250.0), Point.at(271.2, 113.4, 269.4), Point.at(263.0, 110.2, 250.0)).fov(0.8).without()
				.at(0, s -> s.cast("oswin", Bellrope.OSWIN).act("ring"))
				.show(26, s -> rings(s, 1.0F));
		film.shot(54, Point.at(254.2, 110.8, 255.2), Point.at(262.6, 112.0, 250.5), Point.at(254.6, 110.9, 254.8), Point.at(262.6, 112.1, 250.5)).fov(0.7).without().shake(0.35)
				.show(0, s -> crumbles(s))
				.show(20, s -> crumbles(s));
		film.shot(46, Point.at(292.0, 112.0, 252.0), Point.at(262.5, 103.0, 250.0), Point.at(292.4, 112.0, 252.0), Point.at(262.5, 98.0, 250.0)).fov(0.8).without().shake(0.7)
				.at(0, s -> s.cast("oswin", Bellrope.OSWIN).hidden = true)
				.show(0, s -> crumbles(s))
				.at(14, s -> falls(s))
				.fadeOut(8);
		film.black(56).show(6, s -> s.sound("voyage.rope_creak", null, 1.4F, 0.6F)).show(30, s -> s.sound("voyage.rope_creak", null, 1.2F, 0.7F));
		film.shot(150, Point.at(277.0, 87.7, 244.4), Point.at(275.3, 87.6, 246.1), Point.at(277.3, 87.9, 244.0), Point.at(275.3, 87.65, 246.1)).fov(0.7).fadeIn(20).without()
				.at(0, s -> {
					Actor oswin = s.cast("oswin", Where.map(275.2, 87.0, 246.2, -135.0F));
					oswin.pose(Actor.Pose.GROUND).act("");
					oswin.hold("hawser");
				})
				.say(34, "oswin", "m8.film.oswin1")
				.say(98, "oswin", "m8.film.oswin2");
		// And there it lies, with a crack in it.
		film.shot(96, Point.at(281.3, 87.85, 232.8), Point.at(279.8, 88.2, 238.6), Point.at(280.7, 87.9, 233.2), Point.at(279.9, 88.25, 238.6)).fov(0.7).fadeOut(18).without();
		return film;
	}

	/** The player is down; he is not. Everybody in the town counts along. */
	static Film alone() {
		Film film = Film.of("m8.alone").stand(s -> OUTSIDE).end(s -> OUTSIDE).music("none").great();
		film.shot(90, Point.at(278.2, 88.1, 237.6), Point.at(265.5, 99.0, 247.5), Point.at(277.8, 88.1, 237.9), Point.at(265.5, 101.0, 247.5)).fov(0.9).without()
				.at(0, s -> people(s));
		film.shot(96, Point.at(260.2, 107.0, 247.0), Point.at(261.4, 106.7, 251.4), Point.at(260.35, 106.95, 247.4), Point.at(261.3, 106.7, 251.4)).fov(0.8).without()
				.at(0, s -> {
					Actor oswin = s.cast("oswin", Bellrope.OSWIN.facing(172.0F));
					oswin.hold("");
					oswin.act("");
				})
				.say(14, "oswin", "m8.film.tam")
				.at(66, s -> {
					Actor oswin = s.actor("oswin");

					if (oswin != null) {
						oswin.yaw = Bellrope.OSWIN.yaw();
						oswin.headYaw = Bellrope.OSWIN.yaw();
						oswin.act("ring");
					}
				});
		// Down there they all look up, and she counts.
		film.shot(84, Point.at(268.4, 88.3, 243.0), Point.at(273.2, 88.2, 240.0), Point.at(269.4, 88.4, 242.8), Point.at(273.5, 88.35, 239.7)).fov(0.7).without()
				.show(10, s -> rings(s, 0.96F));
		film.shot(60, Point.at(292.0, 112.0, 252.0), Point.at(262.5, 103.0, 250.0), Point.at(292.4, 112.0, 252.0), Point.at(262.5, 97.0, 250.0)).fov(0.8).without().shake(0.6)
				.at(0, s -> s.cast("oswin", Bellrope.OSWIN).hidden = true)
				.show(0, s -> crumbles(s))
				.at(26, s -> falls(s))
				.fadeOut(10);
		film.black(50);
		// It lies on the square, and she lays her hand on it.
		film.shot(100, Point.at(282.6, 87.9, 234.6), Point.at(279.4, 88.3, 238.4), Point.at(282.4, 87.95, 234.8), Point.at(279.3, 88.3, 238.4)).fov(0.75).fadeIn(24).without()
				.at(0, LastBell::mourn);
		film.shot(110, Point.at(277.2, 88.4, 235.6), Point.at(279.4, 88.2, 238.0), Point.at(277.3, 88.45, 236.0), Point.at(279.1, 88.35, 238.3)).fov(0.7).without()
				.say(26, "sefa", "m8.film.eight");
		film.shot(80, Point.at(285.2, 90.4, 241.4), Point.at(279.0, 87.8, 238.2), Point.at(286.0, 91.6, 242.4), Point.at(279.0, 88.0, 238.2)).fov(0.8).fadeOut(24).without();
		return film;
	}

	private record Stands(String look, double x, double z, float yaw) {
	}

	private static final List<Stands> BELOW = List.of(new Stands("docker:4", 270.4, 240.8, 50.0F), new Stands("old:9", 272.2, 241.4, 60.0F), new Stands("woman:6", 275.2, 241.0, 65.0F),
			new Stands("child:4", 271.6, 239.4, 55.0F), new Stands("farmer:5", 276.6, 239.2, 70.0F));

	private static void people(VoyageSession s) {
		s.cast("sefa", Where.map(273.6, 87.0, 239.6, 62.0F)).hold("book");
		s.cast("mira", Where.map(274.6, 87.0, 238.2, 60.0F));

		for (int i = 0; i < BELOW.size(); i++) {
			Stands one = BELOW.get(i);
			Actor actor = Town.thing(s, "m8.stand." + i, one.look, Where.map(one.x, 87.0, one.z, one.yaw));
			actor.headPitch = -34.0F;
		}
	}

	/** Around what came down. */
	private static void mourn(VoyageSession s) {
		double[][] at = {{274.4, 240.8, -120.0}, {273.6, 242.0, -125.0}, {275.6, 242.4, -130.0}, {275.8, 240.0, -115.0}, {272.8, 239.6, -110.0}};

		for (int i = 0; i < at.length; i++) {
			Town.thing(s, "m8.stand." + i, BELOW.get(i).look, Where.map(at[i][0], 87.0, at[i][1], (float) at[i][2]));
		}

		s.cast("mira", Where.map(276.2, 87.0, 238.6, -105.0F));
		Actor sefa = s.cast("sefa", Where.map(277.2, 87.0, 239.6, -125.0F));
		sefa.hold("");
		s.walk(sefa, Where.map(278.7, 87.0, 238.6, -125.0F), 0.9, () -> sefa.act("touch"));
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
