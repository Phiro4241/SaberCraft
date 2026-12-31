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
					s.show(TowerFall.CRACKED, true);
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
					s.show(TowerFall.CRACKED, true);
					oswin(s);
					s.after(s.restored() ? 30 : 10, () -> s.talk(s.restored() ? "m8.top.again" : "m8.top", () -> s.set("tmp.m8.ring"), "oswin"));
				})
				.part("strokes", s -> s.count("tmp.m8.strokes") >= 7)
				.use("m8.pull", LastBell::pull)
				.tick(LastBell::swings)
				.until(s -> false);

		Night.at(quest, "falls", 23.7, Night.KNEE + 0.01F)
				.at(s -> OUTSIDE)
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

	private static final Where OUTSIDE = Where.map(276.6, 87.0, 245.6, 60.0F);
	/** Against the south side of a piece of its wall that has come to lie on the square. */
	private static final Where SITS = Where.map(275.5, 87.0, 244.42, 0.0F);

	/** The eighth stroke, together; then the tower goes, and a new rope does not. */
	static Film both() {
		Film film = Film.of("m8.both").stand(s -> OUTSIDE).end(s -> OUTSIDE).music("none").great();
		film.shot(76, Point.at(272.0, 114.0, 272.0), Point.at(263.0, 109.6, 250.0), Point.at(271.2, 113.4, 269.4), Point.at(263.0, 110.2, 250.0)).fov(0.8).without()
				.at(0, s -> s.cast("oswin", Bellrope.OSWIN).act("ring"))
				.show(26, s -> rings(s, 1.0F));
		film.shot(44, Point.at(254.2, 110.8, 255.2), Point.at(262.6, 112.0, 250.5), Point.at(254.6, 110.9, 254.8), Point.at(262.6, 112.1, 250.5)).fov(0.7).without().shake(0.35)
				.show(0, s -> crumbles(s));
		comesDown(film);
		film.black(56).show(6, s -> s.sound("voyage.rope_creak", null, 1.4F, 0.6F)).show(30, s -> s.sound("voyage.rope_creak", null, 1.2F, 0.7F));
		// He sits where it has thrown him, the back against what a moment ago was its wall, the new rope still in his hands.
		film.shot(84, Point.at(274.0, 87.7, 247.3), Point.at(275.7, 87.62, 244.3), Point.at(274.2, 87.7, 247.0), Point.at(275.7, 87.66, 244.3)).fov(0.7).fadeIn(20).without()
				.at(0, s -> {
					Actor oswin = s.cast("oswin", SITS);
					oswin.pose(Actor.Pose.GROUND).act("spent");
					oswin.hold("hawser");
					oswin.headPitch = 16.0F;
				})
				.say(30, "oswin", "m8.film.oswin1");
		// Then he looks up to where it was.
		film.shot(96, Point.at(278.2, 87.6, 244.7), Point.at(264.0, 94.6, 247.4), Point.at(278.0, 87.6, 244.8), Point.at(264.0, 95.8, 247.4)).fov(1.05).without()
				.at(0, s -> {
					Actor oswin = s.actor("oswin");

					if (oswin != null) {
						oswin.headYaw = 62.0F;
						oswin.headPitch = -14.0F;
					}
				})
				.say(34, "oswin", "m8.film.oswin2");
		// And there it lies, with a crack in it.
		film.shot(96, Point.at(281.3, 87.85, 232.8), Point.at(279.8, 88.2, 238.6), Point.at(280.7, 87.9, 233.2), Point.at(279.9, 88.25, 238.6)).fov(0.7).fadeOut(18).without();
		return film;
	}

	/** The player is down; he is not. Everybody in the town counts along. */
	static Film alone() {
		Film film = Film.of("m8.alone").stand(s -> OUTSIDE).end(s -> OUTSIDE).music("none").great();
		film.shot(90, Point.at(290.6, 88.3, 236.4), Point.at(265.5, 98.0, 247.5), Point.at(290.0, 88.3, 236.7), Point.at(265.5, 100.0, 247.5)).fov(0.9).without()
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
		film.shot(84, Point.at(281.6, 88.3, 242.8), Point.at(286.4, 88.2, 240.2), Point.at(282.4, 88.4, 242.6), Point.at(286.7, 88.35, 239.9)).fov(0.7).without()
				.show(10, s -> rings(s, 0.96F));
		comesDown(film);
		film.black(50);
		// It lies on the square, and she lays her hand on it.
		film.shot(100, Point.at(281.8, 88.7, 242.8), Point.at(279.4, 88.1, 238.2), Point.at(281.4, 88.6, 242.0), Point.at(279.3, 88.1, 238.2)).fov(0.8).fadeIn(24).without()
				.at(0, LastBell::mourn);
		film.shot(110, Point.at(277.2, 88.4, 235.6), Point.at(279.4, 88.2, 238.0), Point.at(277.3, 88.45, 236.0), Point.at(279.1, 88.35, 238.3)).fov(0.7).without()
				.say(26, "sefa", "m8.film.eight");
		film.shot(80, Point.at(285.2, 90.4, 241.4), Point.at(279.0, 87.8, 238.2), Point.at(286.0, 91.6, 242.4), Point.at(279.0, 88.0, 238.2)).fov(0.8).fadeOut(24).without();
		return film;
	}

	private record Stands(String look, double x, double z, float yaw) {
	}

	/** On the square, well away from where it will come down. */
	private static final List<Stands> BELOW = List.of(new Stands("docker:4", 284.2, 240.9, 60.0F), new Stands("old:9", 285.8, 241.9, 66.0F), new Stands("woman:6", 288.4, 241.2, 68.0F),
			new Stands("child:4", 285.2, 239.6, 64.0F), new Stands("farmer:5", 289.6, 239.4, 70.0F));

	private static void people(VoyageSession s) {
		s.cast("sefa", Where.map(286.8, 87.0, 240.0, 66.0F)).hold("book");
		s.cast("mira", Where.map(287.6, 87.0, 238.4, 64.0F));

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

	/**
	 * How it goes, as one sees it: at its back, where the charge has torn the wall open, stones break out one after the other; from
	 * over the roofs, its head settles in jolts, leans towards the landing, slowly and then faster, and breaks up on its way down.
	 * What lies there afterwards takes the place of the pieces in the thick of the dust.
	 */
	private static void comesDown(Film film) {
		film.shot(50, Point.at(247.6, 95.4, 264.4), Point.at(257.0, 94.4, 254.0), Point.at(247.9, 95.6, 264.0), Point.at(257.2, 95.2, 254.0)).fov(0.72).without()
				.at(0, s -> {
					s.cast("oswin", Bellrope.OSWIN).hidden = true;
					s.show(TowerFall.CRACKED, true);
				})
				.show(4, s -> breaksOut(s, 0.7))
				.show(18, s -> breaksOut(s, 1.0))
				.show(31, s -> breaksOut(s, 1.5));
		// From the street, as the people see it: it settles, and begins to lean.
		film.shot(TowerFall.CUT, Point.at(282.0, 88.4, 233.2), Point.at(261.0, 106.0, 249.4), Point.at(281.7, 88.35, 233.45), Point.at(261.0, 107.0, 248.8)).fov(1.12, 1.04).without()
				.show(0, s -> {
					s.showNow(TowerFall.BREAKS, true);
					Actor tower = Town.thing(s, "m8.towerfall", TowerFall.LOOK, Where.map(TowerFall.X, TowerFall.Y, TowerFall.Z, 0.0F));
					tower.radius = 0.0F;
					tower.progress = 0.0F;
				});

		for (int i = 1; i < TowerFall.CUT; i++) {
			int t = i;
			film.show(t, s -> falls(s, t));
		}

		// From over the roofs: it goes, all of it.
		film.shot(TowerFall.TICKS - TowerFall.CUT + 44, Point.at(284.0, 98.0, 231.5), Point.at(261.4, 101.6, 247.6), Point.at(285.4, 98.6, 230.6), Point.at(264.6, 94.4, 243.6)).fov(1.06, 0.98).without().fadeOut(14);

		for (int i = TowerFall.CUT; i <= TowerFall.TICKS; i++) {
			int t = i;
			film.show(t - TowerFall.CUT, s -> falls(s, t));
		}

		film.at(TowerFall.LIES - TowerFall.CUT, LastBell::lies);
		film.at(TowerFall.LIES - TowerFall.CUT + 9, s -> s.dismiss("m8.towerfall"));
	}

	/** Stones break out of the hole at its back. */
	private static void breaksOut(VoyageSession s, double size) {
		s.sound("voyage.wall_crack", HOLE, 3.0F, 1.1F - (float) size * 0.2F);
		s.effect("debris", HOLE.add(-0.6, 0.6, 0.6), 1.2 + size);
		s.effect("debris", HOLE.add(0.4, -0.8, 1.0), 0.8 + size);
		s.effect("dust", HOLE.add(-0.8, 0.0, 0.8), 1.2 + size);
		s.shake(0.12 + size * 0.1, 9);
	}

	private static final Vec3 HOLE = new Vec3(256.6, 93.4, 254.4);

	/** One tick of it: the pieces are where {@link TowerFall} has them; here is what they do to the air, the ground and the ears. */
	private static void falls(VoyageSession s, int t) {
		Actor tower = s.actor("m8.towerfall");

		if (tower != null) {
			tower.progress = (float) t / TowerFall.TICKS;
		}

		Vec3 edge = new Vec3(TowerFall.X, 99.0, TowerFall.Z);

		if (t == 6 || t == 21 || t == 34) {
			// Its head drops by a hand's breadth, and again, and again.
			float hard = t == 6 ? 0.5F : t == 21 ? 0.8F : 1.0F;
			s.sound("voyage.wall_crack", edge, 5.0F, 0.95F - hard * 0.2F);
			s.shake(0.12 + 0.12 * hard, 8);

			for (int i = 0; i < 6; i++) {
				double a = i * Math.PI / 3.0 + t;
				Vec3 at = edge.add(Math.cos(a) * 5.4, s.random.nextDouble() * 2.0 - 1.0, Math.sin(a) * 5.4);
				s.effect("dust", at, 1.0 + hard);

				if (i % 2 == 0) {
					s.effect("debris", at, 0.8 + hard);
				}
			}
		}

		if (t == TowerFall.LEANS - 14) {
			s.sound("voyage.tower_groan", edge.add(0.0, 6.0, 0.0), 6.0F, 1.0F);
		}

		if (t == TowerFall.LEANS + 30) {
			s.sound("voyage.wood_break", edge.add(0.0, 8.0, 0.0), 5.0F, 0.6F);
			s.sound("voyage.wall_crack", edge, 5.0F, 0.7F);
		}

		for (int i = 0; i < TowerFall.COUNT; i++) {
			boolean bell = i == TowerFall.BELL;

			if (TowerFall.goes(i) == t) {
				org.joml.Vector3f from = TowerFall.place(i, t, new org.joml.Matrix4f()).transformPosition(TowerFall.middle(i));
				Vec3 at = new Vec3(from.x, from.y, from.z);

				if (bell) {
					// Torn off its beam it sounds once more, by itself.
					s.sound("voyage.bell_extra", at, 6.0F, 1.12F);
				} else if (i % 3 == 0) {
					s.sound(i % 2 == 0 ? "voyage.rubble_fall" : "voyage.wood_break", at, 4.0F, 0.75F + s.random.nextFloat() * 0.25F);
				}

				s.effect("dust", at, 2.2);
				s.effect("debris", at, 1.6);
			}

			if (TowerFall.lands(i) == t && i != TowerFall.POINT) {
				org.joml.Vector3f to = TowerFall.strikes(i);
				Vec3 at = new Vec3(to.x, to.y - 0.6, to.z);
				s.effect(bell || i % 2 == 0 ? "dust" : "rubble", at, bell ? 2.0 : 3.0);
				s.effect("debris", at.add(0.0, 0.4, 0.0), 1.8);

				if (bell) {
					s.sound("voyage.bell_fallen", at, 6.0F, 1.0F);
					s.effect("sparks", at, 1.4);
					s.shake(0.3, 8);
				} else if (i % 4 == 1) {
					s.sound("voyage.rubble_fall", at, 4.0F, 0.8F + s.random.nextFloat() * 0.3F);
				}
			}
		}

		if (t == TowerFall.STRIKES) {
			Vec3 at = new Vec3(261.0, 88.0, 239.0);
			s.sound("voyage.tower_crash", at, 9.0F, 1.0F);
			s.shake(0.95, 20);
			// The air it pushes out from under it, along the ground, and the lamps that go with it.
			s.effect("shockwave", at.add(1.0, 0.2, 1.0), 3.2);

			for (int i = 0; i < 9; i++) {
				s.effect(i % 3 == 0 ? "dust" : "rubble", new Vec3(256.4 + i * 1.5, 88.0 + i % 3 * 2.4, 246.6 - i * 5 % 14), 5.2);
				s.effect("debris", new Vec3(257.0 + i * 1.3, 89.0 + i % 2 * 2.0, 246.0 - i * 4 % 13), 2.6);
			}

			s.effect("sparks", new Vec3(260.6, 97.0, 246.0), 2.0);
		}

		if (t == TowerFall.STRIKES + 6 || t == TowerFall.STRIKES + 14) {
			for (int i = 0; i < 6; i++) {
				s.effect(i % 2 == 0 ? "rubble" : "dust", new Vec3(255.0 + i * 3.4, 88.0 + i % 2 * 2.0, 235.0 + i * 5 % 12), 5.0);
			}
		}
	}

	/** From here on it lies there, whether anybody has seen it come down or not. */
	private static void lies(VoyageSession s) {
		s.show(TowerFall.CRACKED, true);
		s.show(TowerFall.FALLEN, true);
		s.showNow(TowerFall.BREAKS, false);

		if (!holds(s)) {
			s.set("c2.oswin.dead");
		}
	}
}
