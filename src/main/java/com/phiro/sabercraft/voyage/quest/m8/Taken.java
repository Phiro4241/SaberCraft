package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Lamps;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: it is quiet. What has teeth sits at the side of the street and waits. Then somebody comes
 * over the fog to the quay, polite, with a limp, and does not leave alone.
 */
final class Taken {
	private static final Where START = Where.map(276.6, 87.0, 244.6, -90.0F);
	private static final Where PLAYER = Where.map(337.4, 86.0, 264.9, -90.0F);
	/** Where he stops: under the lamp. */
	private static final Where STOPS = Where.map(341.4, 86.0, 263.6, 90.0F);
	private static final Where COMES = Where.map(349.0, 86.0, 263.4, 90.0F);
	private static final Where ELIN = Where.map(341.75, 86.5, 266.5, 90.0F);
	/** Where they sit: at both sides of the way to the quay. */
	private static final double[][] ROWS = {
			{283.6, 247.8}, {288.0, 249.6}, {282.4, 257.4}, {289.4, 259.0}, {294.8, 261.8}, {296.8, 268.0}, {304.6, 261.2}, {305.8, 268.4},
			{312.4, 261.8}, {314.2, 268.6}, {320.2, 261.9}, {321.4, 268.2}, {328.4, 262.4}, {328.8, 266.9}, {333.0, 262.3}, {333.4, 267.0}};

	private Taken() {
	}

	/** Whether the child is the one who goes with him (she stayed with the old woman), else the old woman. */
	static boolean child(VoyageSession s) {
		return !s.has("m8.elin.aboard");
	}

	static void stages(Quest quest) {
		Night.at(quest, "silence", 23.8, Night.KNEE + 0.02F)
				.at(s -> START)
				.music("none")
				.goal(s -> Where.of("town.quay.lamp").at().add(0.0, 2.4, 0.0))
				.enter(s -> {
					waits(s);

					if (!s.restored()) {
						s.after(60, () -> s.bark("me", "m8.silence.1"));
					}
				})
				.tick(s -> {
					if (s.near(START.at().add(24.0, 0.0, 18.0), 14.0) && !s.has("tmp.m8.second")) {
						s.set("tmp.m8.second");
						s.bark("me", "m8.silence.2");
					}

					// (None of them gets up. One does not try them.)
					if (s.every("m8.breath", 90)) {
						s.sound("voyage.breath", s.pos().add(2.0, 0.0, 2.0), 0.7F, 0.5F);
					}
				})
				.until(s -> s.near(PLAYER.at(), 6.5));

		Night.at(quest, "comes", 23.9, Night.KNEE + 0.02F)
				.at(s -> PLAYER)
				.silent()
				.music("none")
				.enter(s -> {
					waits(s);
					stands(s);
					s.film("m8.comes", x -> {
						s.unset("tmp.lamp");
						s.talk(child(s) ? "m8.jorin.elin" : "m8.jorin.wenna", () -> s.film(child(s) ? "m8.goes.elin" : "m8.goes.wenna", y -> {
							s.set(child(s) ? "c2.taken.elin" : "c2.taken.wenna");
							s.next();
						}), "jorin", child(s) ? "elin" : "wenna", "hale", "sefa");
					});
				});
	}

	/** Two rows of them, all looking the same way. */
	private static void waits(VoyageSession s) {
		Town.clear(s);
		Night.lamps(s, true);
		Lamps.put(s, Town.lamp(7), true);
		Lamps.put(s, Town.lamp(8), true);

		for (int i = 0; i < ROWS.length; i++) {
			Vec3 at = new Vec3(ROWS[i][0], ROWS[i][1] < 251.0 ? 87.0 : 86.0, ROWS[i][1]);
			Actor jaw = Town.thing(s, "m8.sits." + i, "fogjaw", new Where(Where.PLANET, at, Where.look(at, COMES.at())));
			jaw.pose(Actor.Pose.SIT);
		}

		List<String> looks = List.of("docker:4", "woman:6", "old:7", "fisher:4", "farmer:5", "child:4");
		double[][] doors = {{279.6, 251.8}, {291.0, 256.8}, {300.0, 270.6}, {311.6, 259.2}, {316.8, 270.4}, {324.6, 260.0}};

		for (int i = 0; i < looks.size(); i++) {
			Vec3 at = new Vec3(doors[i][0], i == 0 ? 87.0 : 86.0, doors[i][1]);
			Town.thing(s, "m8.door." + i, looks.get(i), new Where(Where.PLANET, at, Where.look(at, COMES.at()))).act(i % 2 == 0 ? "" : "cower");
		}

		around(s);
	}

	/** Those who are by the lamp when he comes. */
	private static void around(VoyageSession s) {
		s.cast("sefa", Where.map(337.6, 86.0, 262.3, -80.0F)).hold("book");

		if (child(s)) {
			s.cast("elin", ELIN).pose(Actor.Pose.SIT).act("count");
			s.cast("pip", Where.map(340.7, 86.0, 267.1, -100.0F)).act("handhold");
			s.cast("wenna", Where.map(343.6, 86.0, 266.4, -110.0F)).act("listen");
		} else {
			s.cast("wenna", Where.map(343.0, 86.0, 265.8, -90.0F)).act("listen");
			s.cast("elin", Where.map(333.2, 86.0, 266.4, -90.0F));
			s.cast("pip", Where.map(332.6, 86.0, 265.5, -90.0F)).act("handhold");
		}

		if (s.has("c2.hale.saved")) {
			s.cast("hale", Where.map(338.8, 86.0, 267.3, -90.0F)).hold("pistol");
		}
	}

	private static void stands(VoyageSession s) {
		Actor jorin = s.cast("jorin", COMES);
		jorin.hold("ringsaber");
		jorin.talks = false;
		jorin.attentive = false;
	}

	// --- The films ---------------------------------------------------------------------------------------------------------

	static Film comes() {
		Film film = Film.of("m8.comes").stand(s -> PLAYER).end(s -> PLAYER).music("none");
		// Out over the edge: nothing. A step, and one that is heavier.
		film.shot(80, Point.at(338.0, 88.2, 266.0), Point.at(356.0, 87.0, 263.6), Point.at(338.6, 88.1, 265.8), Point.at(356.0, 87.0, 263.6)).without().fadeIn(12)
				.at(0, s -> {
					Actor jorin = s.actor("jorin");

					if (jorin != null) {
						jorin.at(Where.map(362.0, 86.0, 263.4, 90.0F));
						jorin.ride(Town.line(new Vec3(362.0, 86.0, 263.4), COMES.at(), 170), null);
					}
				})
				.show(18, s -> steps(s, 6));
		film.shot(64, Point.at(331.0, 86.9, 263.0), Point.at(328.4, 86.7, 266.9), Point.at(331.2, 87.0, 263.2), Point.at(333.4, 86.8, 267.0))
				.show(0, s -> s.sound("voyage.hum_wrong", COMES.at(), 1.6F, 1.0F));
		film.shot(96, Point.at(342.6, 87.0, 265.6), Point.at(352.0, 87.3, 263.4), Point.at(342.4, 87.1, 265.4), Point.at(348.0, 87.4, 263.4)).without().fov(0.8)
				.at(30, s -> {
					Actor jorin = s.actor("jorin");

					if (jorin != null) {
						jorin.endRide();
						jorin.at(COMES);
						s.walk(jorin, STOPS, 1.15, null);
					}
				});
		film.shot(60, Point.at(339.4, 87.6, 264.2), Point.at(337.6, 87.5, 262.3), Point.at(339.2, 87.6, 264.0), Point.at(337.6, 87.5, 262.3)).fov(0.8).without()
				.show(20, s -> {
					Actor sefa = s.actor("sefa");

					if (sefa != null) {
						sefa.act("");
					}
				})
				.say(8, "sefa", "m8.film.sefa");
		// Three breaths under the lamp.
		film.shot(130, Point.at(338.8, 86.8, 265.4), Point.at(341.6, 88.2, 263.6), Point.at(338.9, 86.7, 265.2), Point.at(341.9, 89.6, 263.9)).without()
				.at(0, s -> {
					Actor jorin = s.actor("jorin");

					if (jorin != null) {
						jorin.arriveNow();
						jorin.at(STOPS);
						jorin.headPitch = -34.0F;
					}
				})
				.show(20, s -> s.sound("voyage.breath", STOPS.at(), 1.0F, 0.8F))
				.show(58, s -> s.sound("voyage.breath", STOPS.at(), 1.0F, 0.8F))
				.show(96, s -> s.sound("voyage.breath", STOPS.at(), 1.0F, 0.8F));
		film.shot(50, Point.at(338.9, 87.5, 264.7), Point.at(341.4, 87.6, 263.6)).fov(0.72).without()
				.at(0, s -> {
					Actor jorin = s.actor("jorin");

					if (jorin != null) {
						jorin.headPitch = 0.0F;
					}
				});
		return film;
	}

	private static void steps(VoyageSession s, int count) {
		for (int i = 0; i < count; i++) {
			boolean left = i % 2 == 0;
			s.after(1 + i * 19, () -> s.sound("voyage.steps_crowd", COMES.at(), left ? 0.7F : 0.35F, left ? 0.5F : 0.62F));
		}
	}

	/** Hand in hand, she on the side of the houses. What sat gets up and goes with them. */
	static Film goesChild() {
		Film film = Film.of("m8.goes.elin").stand(s -> PLAYER).end(s -> PLAYER).music("music.voyage_farewell").unskippable();
		film.shot(100, Point.at(339.8, 87.0, 265.8), Point.at(341.6, 87.0, 265.0), Point.at(340.0, 87.0, 265.6), Point.at(341.6, 86.9, 264.6)).fov(0.7).without()
				.at(0, s -> {
					Actor elin = s.actor("elin");
					Actor pip = s.actor("pip");
					Actor jorin = s.actor("jorin");

					if (elin != null && jorin != null) {
						elin.pose(Actor.Pose.STAND).act("");
						elin.at(Where.map(341.0, 86.0, 265.4, 170.0F));
						s.walk(elin, Where.map(341.1, 86.0, 264.35, 170.0F), 0.9, () -> elin.act("handhold"));
						jorin.hold("");
						jorin.act("handhold");
					}

					if (pip != null) {
						pip.act("");
					}
				})
				.say(8, "elin", "m8.film.elin1");
		film.shot(64, Point.at(338.9, 86.9, 266.3), Point.at(340.7, 86.9, 267.1)).fov(0.75).without()
				.at(0, s -> pair(s, "elin", 0.85))
				.show(4, s -> {
					Actor pip = s.actor("pip");

					if (pip != null) {
						pip.act("think");
					}
				});
		film.shot(96, Point.at(342.2, 87.5, 267.4), Point.at(344.6, 87.2, 264.8), Point.at(342.4, 87.5, 267.2), Point.at(345.6, 87.2, 264.4)).fov(0.85).without()
				.say(14, "wenna", "m8.film.name")
				.at(30, s -> slower(s));
		film.shot(130, Point.at(336.4, 88.4, 263.0), Point.at(348.0, 86.8, 264.4), Point.at(336.0, 88.8, 262.6), Point.at(354.0, 86.8, 264.0)).without()
				.at(0, s -> rise(s))
				.show(30, s -> s.sound("voyage.hum_wrong", COMES.at(), 0.8F, 1.0F))
				.say(56, "elin", "m8.film.elin2");
		film.shot(150, Point.at(334.0, 90.4, 268.8), Point.at(346.0, 87.6, 264.0), Point.at(332.0, 92.0, 270.4), Point.at(346.0, 88.6, 264.0)).without()
				.at(0, s -> s.tideHold(1.2F))
				.at(60, s -> gone(s, "elin"))
				.fadeOut(30);
		return film;
	}

	/** She goes ahead of him by half a step, because she knows the way. */
	static Film goesWoman() {
		Film film = Film.of("m8.goes.wenna").stand(s -> PLAYER).end(s -> PLAYER).music("music.voyage_farewell").unskippable();
		film.shot(100, Point.at(339.6, 87.5, 265.6), Point.at(342.0, 87.5, 264.4), Point.at(339.8, 87.5, 265.4), Point.at(342.0, 87.5, 264.2)).fov(0.72).without()
				.at(0, s -> {
					Actor wenna = s.actor("wenna");
					Actor jorin = s.actor("jorin");

					if (wenna != null && jorin != null) {
						wenna.act("");
						s.walk(wenna, Where.map(342.0, 86.0, 264.35, 150.0F), 0.8, () -> wenna.act("handhold"));
						jorin.hold("");
						jorin.act("handhold");
					}
				})
				.say(20, "wenna", "m8.film.wenna1");
		film.shot(76, Point.at(335.6, 87.1, 265.0), Point.at(333.0, 87.0, 265.9), Point.at(335.4, 87.1, 265.0), Point.at(333.0, 87.0, 265.9)).fov(0.78).without()
				.at(0, s -> pair(s, "wenna", 0.9))
				.say(10, "elin", "m8.film.elin3");
		film.shot(110, Point.at(345.4, 87.6, 266.8), Point.at(345.0, 87.4, 264.2), Point.at(346.6, 87.6, 266.8), Point.at(347.2, 87.4, 264.0)).fov(0.85).without()
				.say(24, "wenna", "m8.film.wenna2");
		film.shot(130, Point.at(336.4, 88.4, 263.0), Point.at(348.0, 86.8, 264.4), Point.at(336.0, 88.8, 262.6), Point.at(354.0, 86.8, 264.0)).without()
				.at(0, s -> rise(s))
				.say(40, "wenna", "m8.film.wenna3");
		film.shot(150, Point.at(334.0, 90.4, 268.8), Point.at(346.0, 87.6, 264.0), Point.at(332.0, 92.0, 270.4), Point.at(346.0, 88.6, 264.0)).without()
				.at(0, s -> s.tideHold(1.2F))
				.at(60, s -> gone(s, "wenna"))
				.fadeOut(30);
		return film;
	}

	/** The two of them out along the mole and off its end, where the fog carries him. */
	private static void pair(VoyageSession s, String who, double speed) {
		Actor one = s.actor(who);
		Actor jorin = s.actor("jorin");

		if (one == null || jorin == null) {
			return;
		}

		jorin.at(Where.map(341.8, 86.0, 263.7, -90.0F));
		one.at(Where.map(341.9, 86.0, 264.5, -90.0F));
		int ticks = (int) (14.0 / speed * 20.0);
		jorin.act("handhold");
		one.act("handhold");
		jorin.ride(Town.line(jorin.pos(), new Vec3(355.8, 85.9, 263.4), ticks), null);
		one.ride(Town.line(one.pos(), new Vec3(355.9, 85.9, 264.2), ticks), null);
	}

	private static void slower(VoyageSession s) {
		s.sound("voyage.breath", s.actor("jorin") == null ? null : s.actor("jorin").pos(), 1.0F, 0.7F);
	}

	/** Row by row they get up and go after him, past everybody. */
	private static void rise(VoyageSession s) {
		for (int i = 0; i < ROWS.length; i++) {
			Actor jaw = s.actor("m8.sits." + i);

			if (jaw != null) {
				s.after(4 + (ROWS.length - i) * 5, () -> {
					jaw.pose(Actor.Pose.STAND);
					s.walk(jaw, Where.map(348.6, 86.0, 262.0 + jaw.id % 5, -90.0F), 3.4, () -> s.dismiss(jaw.key));
				});
			}
		}
	}

	private static void gone(VoyageSession s, String who) {
		s.dismiss("jorin");
		s.dismiss(who);

		for (int i = 0; i < ROWS.length; i++) {
			s.dismiss("m8.sits." + i);
		}
	}
}
