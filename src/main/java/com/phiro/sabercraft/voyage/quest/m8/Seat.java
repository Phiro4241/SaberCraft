package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the ship is full, and one is left standing on the ramp. He takes a step back, because he
 * is big. Once before somebody was; this time there is a hand.
 */
final class Seat {
	/** The foot of the ramp and its head, seen from the dock. */
	static final Vec3 FOOT = new Vec3(313.6, 80.0, 229.1);
	static final Where BOY = Where.map(311.2, 80.0, 230.0, -80.0F);
	static final Where PLAYER = Where.map(307.6, 80.2, 230.4, -90.0F);
	/** What flies out: its look, how large, where to. */
	private static final Object[][] THINGS = {
			{"prop:crate_metal", 0.8F, 309.6, 226.4}, {"prop:crate_wood", 0.8F, 308.2, 232.8}, {"prop:barrel", 0.8F, 310.6, 234.0}, {"prop:canisters", 0.9F, 307.2, 226.8},
			{"prop:lifebuoy", 1.0F, 306.6, 233.6}, {"prop:engine_nacelle", 0.4F, 309.2, 236.0}, {"prop:hammock", 0.5F, 306.0, 228.8}, {"prop:suitcase", 0.8F, 305.4, 231.4}, {"prop:gears_wall", 0.4F, 308.6, 224.6}};

	private Seat() {
	}

	static void stages(Quest quest) {
		Night.at(quest, "seat", 23.3, Night.KNEE)
				.at(s -> PLAYER)
				.music("none")
				.goal(s -> s.has("tmp.m8.full") ? BOY.at().add(0.0, 1.9, 0.0) : null)
				.enter(Seat::full)
				.use("m8.hand", s -> {
					s.unspot("m8.hand");
					s.talk("m8.hand", () -> s.film("m8.seat", VoyageSession::next), "m8.boy", "dax");
				})
				.until(s -> false);

		Night.at(quest, "hands", 23.4, Night.KNEE)
				.at(s -> PLAYER)
				.music("music.voyage_farewell")
				.silent()
				.enter(s -> {
					emptied(s);
					s.after(s.restored() ? 30 : 12, () -> s.talk("m8.hands", () -> {
						s.after(20, () -> s.bark("dax", "m8.seat.light"));
						Night.bell(s, 4);
						s.after(130, () -> s.bark("kestrel", s.has("c2.bell") ? "m8.seat.four" : "m8.seat.fourb"));
						s.after(200, () -> s.set("tmp.m8.off"));
					}, "elin", "wenna", "dax"));
				})
				.until(s -> s.has("tmp.m8.off") && !s.talking());
	}

	/** Everyone who is on it already, and those who help them up. */
	private static void full(VoyageSession s) {
		Town.clear(s);
		Night.lamps(s, true);
		stage(s, false);

		if (s.restored()) {
			s.set("tmp.m8.full");
			hand(s);
			return;
		}

		s.after(24, () -> s.talk("m8.seat", () -> {
			s.set("tmp.m8.full");
			hand(s);
		}, "dax", "elin", "m8.boy"));
	}

	private static void hand(VoyageSession s) {
		s.spot("m8.hand", BOY.at().add(0.0, 0.8, 0.0)).text("m8.hand").radius(0.9F).reach(3.0F);
	}

	static void stage(VoyageSession s, boolean after) {
		s.cast("dax", Where.map(314.2, 80.0, 231.4, 100.0F)).act(after ? "" : "count");
		s.cast("rorrak", Where.map(315.4, 80.0, 226.6, 60.0F)).act("");
		s.cast("merrit", Where.map(311.8, 80.0, 226.4, -50.0F)).hold("lantern");
		s.cast("kestrel", Where.map(306.2, 80.0, 226.2, -70.0F)).act("");
		s.cast("elin", Where.map(311.0, 80.0, 232.4, 170.0F)).act(after ? "" : "count");
		s.cast("wenna", Where.map(309.8, 80.0, 233.2, -110.0F)).act(after ? "handhold" : "listen");
		s.cast("r2v7", Where.map(316.6, 80.0, 233.4, 70.0F));

		if (!after) {
			Actor boy = s.cast("m8.boy", "child:9", BOY).named("who.m8.boy");
			boy.attentive = false;
		}
	}

	private static void emptied(VoyageSession s) {
		Town.clear(s);
		Night.lamps(s, true);
		stage(s, true);

		for (int i = 0; i < THINGS.length; i++) {
			Object[] thing = THINGS[i];
			lies(s, i, (String) thing[0], (Float) thing[1], (Double) thing[2], (Double) thing[3]);
		}

		lies(s, 20, "prop:cove_coffee", 1.0F, 306.8, 230.0);
	}

	private static Actor lies(VoyageSession s, int number, String look, float scale, double x, double z) {
		Actor thing = Town.thing(s, "m8.thing." + number, look, Where.map(x, 80.0, z, number * 47.0F));
		thing.scale = scale;
		return thing;
	}

	/** Thrown out of the hatch in a high curve. */
	private static void flies(VoyageSession s, int number) {
		Object[] what = THINGS[number];
		double x = (Double) what[2];
		double z = (Double) what[3];
		Actor thing = lies(s, number, (String) what[0], (Float) what[1], FOOT.x + 2.6, FOOT.z);
		thing.y = 82.4;
		thing.ride(Track.from(FOOT.x + 2.6, 82.4, FOOT.z).to(7, (FOOT.x + 2.6 + x) / 2.0, 83.6, (FOOT.z + z) / 2.0).to(8, x, 80.0, z).level(), () -> {
			s.sound(number % 3 == 0 ? "voyage.wood_break" : "voyage.cart", new Vec3(x, 80.4, z), 0.9F, 0.7F + number * 0.05F);
			s.effect("dust", new Vec3(x, 80.2, z), 0.8);
		});
	}

	// --- The film --------------------------------------------------------------------------------------------------------

	static Film film() {
		Film film = Film.of("m8.seat").stand(s -> PLAYER).end(s -> PLAYER).music("music.voyage_farewell");
		// Up the ramp, hand in hand; he only comes up to the player's belt.
		film.shot(96, Point.at(307.4, 81.0, 225.6), Point.at(312.0, 81.0, 230.0), Point.at(308.6, 80.9, 226.4), Point.at(314.0, 81.6, 229.4)).without()
				.at(0, s -> {
					Actor boy = s.actor("m8.boy");

					if (boy != null) {
						boy.act("handhold");
						s.walk(boy, new Where(Where.PLANET, FOOT.add(1.2, 0.4, 0.0), -90.0F), 1.1, null);
					}
				});
		film.shot(70, Point.at(311.6, 81.5, 230.8), Point.at(314.2, 81.6, 231.4)).fov(0.8)
				.say(6, "dax", "m8.film.dax1");
		film.shot(84, Point.at(312.6, 81.4, 229.8), Point.at(314.2, 81.75, 231.4), Point.at(313.0, 81.5, 230.2), Point.at(314.2, 81.75, 231.4)).fov(0.62)
				.say(20, "dax", "m8.film.dax2");
		film.shot(100, Point.at(303.6, 82.6, 234.8), Point.at(313.4, 81.2, 229.4), Point.at(304.6, 81.8, 233.4), Point.at(313.4, 81.4, 229.4))
				.say(4, "rorrak", "m8.film.rorrak")
				.show(26, s -> {
					for (int i = 0; i < THINGS.length; i++) {
						int number = i;
						s.after(1 + i * 9, () -> flies(s, number));
					}
				});
		film.shot(64, Point.at(305.4, 80.6, 228.2), Point.at(311.6, 81.8, 229.6), Point.at(305.2, 80.5, 228.8), Point.at(311.0, 81.4, 229.8)).shake(0.08);
		// One thing he holds a little longer.
		film.shot(120, Point.at(311.4, 81.6, 227.4), Point.at(313.6, 81.4, 229.8), Point.at(311.8, 81.6, 227.8), Point.at(313.6, 81.4, 229.8)).fov(0.8)
				.at(0, s -> {
					Actor dax = s.cast("dax", Where.map(313.6, 80.2, 229.9, 100.0F));
					dax.hold("box");
				})
				.say(26, "dax", "m8.film.dax3")
				.at(96, s -> {
					Actor dax = s.actor("dax");

					if (dax != null) {
						dax.hold("");
						dax.act("point");
					}

					Actor machine = lies(s, 20, "prop:cove_coffee", 1.0F, 312.8, 229.9);
					machine.y = 81.2;
					machine.ride(Track.from(312.8, 81.2, 229.9).to(8, 309.6, 82.0, 230.0).to(8, 306.8, 80.0, 230.0).level(), null);
				});
		film.shot(50, Point.at(305.6, 80.35, 231.2), Point.at(307.0, 80.5, 230.0)).fov(0.75)
				.show(2, s -> s.sound("voyage.glass_break", new Vec3(306.8, 80.4, 230.0), 1.2F, 0.9F));
		// Room for one. Room for all of them.
		film.shot(110, Point.at(310.4, 81.3, 228.2), Point.at(314.8, 81.4, 229.2), Point.at(311.2, 81.4, 228.6), Point.at(315.2, 81.6, 229.2))
				.at(0, s -> {
					Actor boy = s.actor("m8.boy");

					if (boy != null) {
						boy.arriveNow();
						boy.act("");
						s.walk(boy, new Where(Where.PLANET, FOOT.add(4.4, 1.4, -0.1), -90.0F), 1.3, () -> s.dismiss("m8.boy"));
					}

					s.cast("dax", Where.map(314.0, 80.2, 230.9, 60.0F));
				})
				.say(20, "elin", "m8.film.elin");
		film.shot(90, Point.at(311.8, 81.9, 225.2), Point.at(315.4, 81.9, 226.8), Point.at(312.0, 81.9, 225.4), Point.at(315.4, 82.0, 226.8)).fov(0.85)
				.at(4, s -> {
					Actor rorrak = s.actor("rorrak");

					if (rorrak != null) {
						rorrak.act("wave");
					}
				})
				.say(10, "rorrak", "m8.film.word")
				.fadeOut(14)
				.at(89, s -> s.dismiss("m8.boy"));
		return film;
	}

	static List<Film> films() {
		return List.of(film());
	}
}
