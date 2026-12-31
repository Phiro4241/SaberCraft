package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Lamps;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: it is quiet. What has teeth sits at the side of the street and waits. Then a boat without a
 * light comes to the quay; whoever stands on it is polite, limps, and does not leave alone.
 */
final class Taken {
	private static final Where START = Where.map(276.6, 87.0, 244.6, -90.0F);
	private static final Where PLAYER = Where.map(334.9, 86.0, 264.9, -90.0F);
	/** Where he stops: under the lamp, on this side of its plinth. */
	private static final Where STOPS = Where.map(339.2, 86.0, 263.3, 90.0F);
	/** Where he sets foot on the quay, between two bollards. */
	private static final Where COMES = Where.map(350.6, 86.0, 262.7, 90.0F);
	/** The boat he comes and goes with, alongside: its deck is as high as the quay, its bow to the north. */
	private static final String BOAT = "m8.skiff";
	private static final Where ALONGSIDE = Where.map(352.75, 85.0, 265.0, 180.0F);
	/** What those on its deck look at. */
	private static final Vec3 LAMP = Where.map(339.0, 87.5, 262.8, 0.0F).at();
	/** The fog lies below the edge then: one sees what they walk on. */
	private static final float LOW = Night.EDGE - 0.035F;
	private static final Where ELIN = Where.map(342.05, 86.0, 266.5, 90.0F);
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
					// (There is nothing left here to draw it for.)
					Kit.hands(s, false);
					waits(s);

					if (!s.restored()) {
						s.after(60, () -> s.bark("me", "m8.silence.1"));
					}
				})
				.tick(s -> {
					if (s.near(START.at().add(24.0, 0.0, 18.0), 14.0) && !s.has("tmp.m8.second")) {
						s.set("tmp.m8.second");
						s.bark("me", "m8.silence.2");
						// (The fog goes back over the edge: one sees them sit there.)
						s.tideHold(LOW);
					}

					// (None of them gets up. One does not try them.)
					if (s.every("m8.breath", 90)) {
						s.sound("voyage.breath", s.pos().add(2.0, 0.0, 2.0), 0.7F, 0.5F);
					}
				})
				.until(s -> s.near(PLAYER.at(), 6.5));

		Night.at(quest, "comes", 23.9, LOW)
				.at(s -> PLAYER)
				.silent()
				.music("none")
				.enter(s -> {
					// (There is nothing left here to draw it for.)
					Kit.hands(s, false);
					s.tideNow();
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
		double[][] doors = {{280.5, 250.4}, {291.4, 256.8}, {300.0, 270.6}, {312.8, 260.7}, {316.8, 270.4}, {325.7, 259.4}};

		for (int i = 0; i < looks.size(); i++) {
			Vec3 at = new Vec3(doors[i][0], i == 0 ? 87.0 : 86.0, doors[i][1]);
			Town.thing(s, "m8.door." + i, looks.get(i), new Where(Where.PLANET, at, Where.look(at, COMES.at()))).act(i % 2 == 0 ? "" : "cower");
		}

		around(s);
	}

	/** Those who are by the lamp when he comes. */
	private static void around(VoyageSession s) {
		s.cast("sefa", Where.map(335.8, 86.0, 262.0, -75.0F)).hold("book");

		if (child(s)) {
			s.cast("elin", ELIN).pose(Actor.Pose.SIT).act("count");
			s.cast("pip", Where.map(339.3, 86.0, 267.5, -120.0F)).act("handhold");
			s.cast("wenna", Where.map(343.4, 86.0, 259.3, 20.0F)).act("listen");
		} else {
			s.cast("wenna", Where.map(338.0, 86.0, 266.2, -100.0F)).act("listen");
			s.cast("elin", Where.map(332.9, 86.0, 266.5, -90.0F)).act("handhold");
			s.cast("pip", Where.map(332.6, 86.0, 265.7, -90.0F)).act("handhold");
		}

		if (s.has("c2.hale.saved")) {
			s.cast("hale", Where.map(336.6, 86.0, 267.4, -75.0F)).hold("pistol");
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
		// Out there: nothing. Then a boat without a light, and somebody who stands at its bow.
		film.shot(190, Point.at(346.4, 88.7, 257.2), Point.at(364.0, 86.6, 269.6), Point.at(346.9, 88.5, 257.6), Point.at(354.4, 86.8, 265.0)).fov(0.86).without().fadeIn(12)
				.at(0, s -> {
					Actor boat = boat(s);
					Track in = Track.flight(398.0, 85.0, 268.0).to(62, 378.0, 85.0, 271.4).to(68, 362.4, 85.0, 272.4).to(86, 352.75, 85.0, 265.0).stops().arrives(180.0).bank(0.0);
					boat.ride(in, null);
					with(s, "jorin", jorin -> jorin.ride(Track.aboard(in, 0.0, 1.0, 2.6, LAMP), null));
				})
				.show(24, s -> s.sound("voyage.hum_wrong", ALONGSIDE.at().add(12.0, 0.0, 4.0), 1.2F, 0.8F));
		// They all turn their heads.
		film.shot(70, Point.at(330.4, 86.9, 264.9), Point.at(333.0, 86.6, 262.3), Point.at(330.6, 87.0, 265.0), Point.at(333.0, 86.6, 262.3)).fov(0.8).without()
				.show(0, s -> s.sound("voyage.hum_wrong", COMES.at(), 1.6F, 1.0F));
		// A step, and one that is heavier.
		film.shot(78, Point.at(345.0, 87.7, 260.3), Point.at(351.2, 87.1, 262.6), Point.at(344.8, 87.7, 260.4), Point.at(349.4, 87.2, 261.9)).without().fov(0.8)
				.at(0, s -> {
					boat(s);
					with(s, "jorin", jorin -> {
						jorin.endRide();
						jorin.at(Where.map(352.75, 86.0, 262.4, 90.0F));
						jorin.ride(Track.from(352.75, 86.0, 262.4).rest(6).to(22, COMES.at().x, 86.0, COMES.at().z).to(50, 347.2, 86.0, 261.1).to(84, 341.0, 86.0, 261.0)
								.to(38, STOPS.at().x, 86.0, STOPS.at().z).walks(), null);
					});
				})
				.show(18, s -> steps(s, 9));
		film.shot(66, Point.at(340.4, 87.0, 260.3), Point.at(348.0, 87.4, 261.5), Point.at(340.2, 87.1, 260.4), Point.at(345.0, 87.4, 261.1)).without().fov(0.8);
		film.shot(70, Point.at(337.6, 87.6, 263.6), Point.at(335.8, 87.5, 262.0), Point.at(337.5, 87.6, 263.5), Point.at(335.8, 87.5, 262.0)).fov(0.72).without()
				.at(0, s -> with(s, "sefa", sefa -> sefa.act("")))
				.say(16, "sefa", "m8.film.sefa");
		// Three breaths under the lamp.
		film.shot(130, Point.at(336.9, 86.7, 265.6), Point.at(339.6, 88.5, 263.0), Point.at(337.0, 86.7, 265.5), Point.at(339.7, 89.0, 262.9)).without()
				.at(0, s -> with(s, "jorin", jorin -> {
					jorin.endRide();
					jorin.at(STOPS);
					jorin.headPitch = -34.0F;
				}))
				.show(20, s -> s.sound("voyage.breath", STOPS.at(), 1.0F, 0.8F))
				.show(58, s -> s.sound("voyage.breath", STOPS.at(), 1.0F, 0.8F))
				.show(96, s -> s.sound("voyage.breath", STOPS.at(), 1.0F, 0.8F));
		film.shot(56, Point.at(336.8, 87.5, 264.3), Point.at(339.2, 87.6, 263.3)).fov(0.72).without()
				.at(0, s -> with(s, "jorin", jorin -> jorin.headPitch = 0.0F));
		return film;
	}

	private static void with(VoyageSession s, String key, Consumer<Actor> then) {
		Actor actor = s.actor(key);

		if (actor != null) {
			then.accept(actor);
		}
	}

	/** One foot is set down as if it did not belong to him. */
	private static void steps(VoyageSession s, int count) {
		for (int i = 0; i < count; i++) {
			boolean left = i % 2 == 0;
			s.after(1 + i * 19, () -> s.sound("voyage.steps_crowd", s.actor("jorin") == null ? COMES.at() : s.actor("jorin").pos(), left ? 0.7F : 0.35F, left ? 0.5F : 0.62F));
		}
	}

	/** Hand in hand, she on the side of the houses. What sat gets up and goes with them. */
	static Film goesChild() {
		Film film = Film.of("m8.goes.elin").stand(s -> PLAYER).end(s -> PLAYER).music("music.voyage_farewell").great();
		film.shot(104, Point.at(336.9, 87.0, 264.2), Point.at(339.3, 87.0, 263.8), Point.at(337.1, 87.0, 264.1), Point.at(339.3, 87.0, 263.8)).fov(0.7).without()
				.at(0, s -> {
					with(s, "elin", elin -> {
						elin.pose(Actor.Pose.STAND).act("");
						elin.at(Where.map(339.7, 86.0, 266.2, 170.0F));
						s.walk(elin, Where.map(339.3, 86.0, 264.2, 170.0F), 1.1, () -> elin.act("handhold"));
					});
					with(s, "jorin", jorin -> {
						jorin.at(STOPS.facing(20.0F));
						jorin.hold("");
						jorin.act("handhold").close("elin", "wenna");
					});
					with(s, "pip", pip -> pip.act(""));
				})
				.say(44, "elin", "m8.film.elin1");
		film.shot(64, Point.at(337.6, 87.0, 266.8), Point.at(339.3, 86.95, 267.5)).fov(0.72).without()
				.at(0, s -> {
					pair(s, "elin");
					with(s, "pip", pip -> {
						pip.yaw = 60.0F;
						pip.headYaw = 60.0F;
					});
				})
				.show(14, s -> with(s, "pip", pip -> pip.headPitch = 24.0F));
		film.shot(96, Point.at(346.4, 87.2, 261.3), Point.at(343.0, 87.1, 260.9), Point.at(349.2, 87.25, 261.6), Point.at(345.6, 87.1, 260.95)).fov(0.85).without()
				.say(30, "wenna", "m8.film.name")
				.at(56, s -> s.sound("voyage.breath", new Vec3(343.6, 87.4, 260.6), 1.0F, 0.7F));
		film.shot(130, Point.at(341.6, 88.2, 261.9), Point.at(348.4, 86.9, 261.4), Point.at(344.0, 88.5, 261.6), Point.at(352.2, 86.8, 262.6)).fov(0.9).without()
				.at(90, Taken::rise)
				.show(20, s -> s.sound("voyage.hum_wrong", COMES.at(), 0.8F, 1.0F))
				.say(48, "elin", "m8.film.elin2")
				.show(98, s -> s.sound("voyage.lullaby_hum", COMES.at(), 0.7F, 0.85F));
		leaves(film, "elin");
		return film;
	}

	/** She goes beside him, because she knows the way. */
	static Film goesWoman() {
		Film film = Film.of("m8.goes.wenna").stand(s -> PLAYER).end(s -> PLAYER).music("music.voyage_farewell").great();
		film.shot(110, Point.at(336.9, 87.5, 264.2), Point.at(339.3, 87.5, 263.8), Point.at(337.1, 87.5, 264.1), Point.at(339.3, 87.5, 263.8)).fov(0.76).without()
				.at(0, s -> {
					with(s, "wenna", wenna -> {
						wenna.act("");
						wenna.at(Where.map(338.9, 86.0, 265.4, 170.0F));
						s.walk(wenna, Where.map(339.3, 86.0, 264.25, 170.0F), 0.8, () -> wenna.act("handhold"));
					});
					with(s, "jorin", jorin -> {
						jorin.at(STOPS.facing(20.0F));
						jorin.hold("");
						jorin.act("handhold").close("elin", "wenna");
					});
				})
				.say(42, "wenna", "m8.film.wenna1");
		film.shot(76, Point.at(335.6, 87.0, 265.9), Point.at(332.9, 86.95, 266.1), Point.at(335.4, 87.0, 265.9), Point.at(332.9, 86.95, 266.1)).fov(0.74).without()
				.at(0, s -> pair(s, "wenna"))
				.say(10, "elin", "m8.film.elin3");
		film.shot(90, Point.at(346.9, 87.5, 261.3), Point.at(343.4, 87.4, 260.95), Point.at(349.4, 87.5, 261.6), Point.at(346.0, 87.4, 261.0)).fov(0.85).without()
				.say(14, "wenna", "m8.film.wenna2");
		film.shot(124, Point.at(341.6, 88.2, 261.9), Point.at(348.4, 86.9, 261.4), Point.at(344.0, 88.5, 261.6), Point.at(352.2, 86.8, 262.6)).fov(0.9).without()
				.at(84, Taken::rise)
				.say(34, "wenna", "m8.film.wenna3");
		leaves(film, "wenna");
		return film;
	}

	/** From high up: a boat with two on it, smaller and smaller; what is left on the quay leaps down after it. In the end the fog goes, too. */
	private static void leaves(Film film, String who) {
		film.shot(196, Point.at(340.0, 90.6, 256.6), Point.at(352.4, 86.8, 262.4), Point.at(338.6, 92.6, 255.8), Point.at(364.0, 86.6, 251.6)).without()
				.at(0, s -> {
					Actor boat = boat(s);
					Track out = Track.flight(352.75, 85.0, 265.0).to(52, 353.2, 85.0, 260.0).to(50, 357.5, 85.0, 252.6).to(50, 369.0, 84.9, 247.6).to(60, 388.0, 84.6, 245.6).to(80, 424.0, 84.0, 244.0)
							.starts().heading(180.0, Double.NaN).bank(0.0);
					boat.ride(out, null);
					with(s, "jorin", jorin -> {
						jorin.endRide();
						jorin.act("");
						jorin.ride(Track.aboard(out, 0.0, 1.0, 2.9, LAMP), null);
					});
					with(s, who, one -> {
						one.endRide();
						one.act("");
						one.ride(Track.aboard(out, 0.0, 1.0, 2.05, LAMP), null);
					});
				})
				.at(130, s -> s.tideHold(1.1F))
				.at(176, s -> gone(s, who))
				.fadeOut(24);
	}

	/** The boat, alongside. */
	private static Actor boat(VoyageSession s) {
		Actor boat = Town.thing(s, BOAT, "skiff:3", ALONGSIDE);
		boat.endRide();
		boat.at(ALONGSIDE);
		// (Without its lamp.)
		boat.state = 1;
		boat.radius = 0.0F;
		return boat;
	}

	/** The two of them round the plinth, between two bollards and on to the deck; he on the outer side. */
	private static void pair(VoyageSession s, String who) {
		boat(s);
		with(s, "jorin", jorin -> {
			jorin.at(STOPS.facing(180.0F));
			jorin.act("handhold").close(who);
			jorin.ride(Track.from(339.3, 86.0, 262.6).to(50, 340.6, 86.0, 260.6).to(140, 347.4, 86.0, 260.6).to(50, 350.3, 86.0, 262.15).to(40, 352.75, 86.0, 262.1).walks(), null);
		});
		with(s, who, one -> {
			one.at(Where.map(339.6, 86.0, 263.6, 180.0F));
			one.act("handhold");
			one.ride(Track.from(339.8, 86.0, 263.2).to(50, 340.4, 86.0, 261.4).to(140, 347.0, 86.0, 261.4).to(50, 350.2, 86.0, 263.0).to(40, 352.75, 86.0, 262.95).walks(), null);
		});
	}

	/** Row by row they get up and go after him, past everybody, and over the edge. */
	private static void rise(VoyageSession s) {
		for (int i = 0; i < ROWS.length; i++) {
			int number = i;
			with(s, "m8.sits." + i, jaw -> s.after(4 + (ROWS.length - number) * 6, () -> {
				jaw.pose(Actor.Pose.STAND);
				double z = 261.8 + number % 4 * 0.7;
				s.walk(jaw, Where.map(350.2, 86.0, z, -90.0F), 3.4, () -> jaw.ride(Track.from(jaw.x, jaw.y, jaw.z).to(5, jaw.x + 1.2, 86.8, jaw.z).to(5, jaw.x + 2.5, 86.3, jaw.z).to(9, jaw.x + 4.2, 82.6, jaw.z),
						() -> s.gone(jaw.key)));
			}));
		}
	}

	private static void gone(VoyageSession s, String who) {
		s.dismiss("jorin");
		s.dismiss(who);
		s.dismiss(BOAT);
		// (Whoever lives here is still there then, until it is told that she went.)
		with(s, who, one -> one.hidden = true);

		for (int i = 0; i < ROWS.length; i++) {
			s.dismiss("m8.sits." + i);
		}
	}
}
