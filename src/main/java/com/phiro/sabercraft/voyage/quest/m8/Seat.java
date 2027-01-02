package com.phiro.sabercraft.voyage.quest.m8;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Kit;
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
	/** The foot of the ramp; from there it goes up into the ship (see {@link #ramp}). */
	static final Vec3 FOOT = new Vec3(315.3, 80.1, 229.1);
	private static final Where BOY = Where.map(313.4, 80.0, 229.3, 100.0F);
	static final Where PLAYER = Where.map(310.4, 80.0, 229.9, -95.0F);
	/** What flies out: its look, how large, where to. */
	private static final Object[][] THINGS = {
			{"prop:crate_metal", 0.8F, 309.9, 225.5}, {"prop:crate_wood", 0.8F, 311.0, 233.6}, {"prop:barrel", 0.8F, 309.8, 232.8}, {"prop:canisters", 0.9F, 311.8, 224.6},
			{"prop:lifebuoy", 1.0F, 307.8, 229.6}, {"prop:machine_block", 0.45F, 313.0, 235.0}, {"prop:hammock", 0.5F, 308.0, 224.4}, {"prop:oq_suitcase", 0.8F, 309.2, 231.6}, {"prop:gears_wall", 0.4F, 313.4, 223.4}};
	/** The machine that made coffee, sometimes: its look, and where it ends. */
	private static final String MACHINE = "prop:machine_tall";
	private static final float SMALL = 0.36F;
	private static final Vec3 END = new Vec3(309.4, 80.0, 228.0);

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
		// (One does not hold out a hand with a blade in it.)
		Kit.hands(s, false);
		stage(s, false);

		if (s.restored()) {
			s.set("tmp.m8.full");
			hand(s);
			return;
		}

		s.put(PLAYER);
		s.after(24, () -> s.talk("m8.seat", () -> {
			s.set("tmp.m8.full");
			hand(s);
		}, "dax", "elin", "m8.boy"));
	}

	private static void hand(VoyageSession s) {
		s.spot("m8.hand", BOY.at().add(0.0, 0.8, 0.0)).text("m8.hand").radius(0.9F).reach(3.0F);
	}

	/** A place on the ramp. */
	private static Where ramp(double x, double z, float yaw) {
		return Where.map(x, FOOT.y + Math.max(0.0, x - FOOT.x) * 0.4233, z, yaw);
	}

	static void stage(VoyageSession s, boolean after) {
		s.cast("dax", ramp(317.0, 228.55, 90.0F)).act(after ? "" : "count").close("falcon");
		s.cast("rorrak", Where.map(313.4, 80.0, 226.7, -20.0F));
		s.cast("merrit", ramp(319.9, 229.55, 90.0F)).hold("lantern").close("falcon");
		s.cast("kestrel", Where.map(309.6, 80.0, 226.4, -80.0F));
		s.cast("elin", after ? Where.map(313.7, 80.0, 230.6, 120.0F) : Where.map(314.4, 80.0, 231.4, -150.0F)).act(after ? "" : "count");
		s.cast("wenna", after ? Where.map(313.2, 80.0, 231.4, 110.0F) : Where.map(312.0, 80.0, 232.6, -120.0F)).act(after ? "handhold" : "listen");
		s.cast("r2v7", Where.map(315.6, 80.0, 233.0, 60.0F));
		s.cast("pip", ramp(318.7, 229.6, 85.0F)).close("falcon");
		Town.thing(s, "m8.full.0", "child:3", ramp(319.2, 228.6, 90.0F)).close("falcon");
		Town.thing(s, "m8.full.1", "child:11", ramp(320.4, 228.58, 90.0F)).close("falcon");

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

		lies(s, 20, MACHINE, SMALL, END.x, END.z).pitch = 80.0F;
	}

	/** Who and what is still to be seen at the ramp when the player leaves it. */
	static String[] left() {
		List<String> left = new ArrayList<>(List.of("m8.full.0", "m8.full.1", "m8.thing.20"));

		for (int i = 0; i < THINGS.length; i++) {
			left.add("m8.thing." + i);
		}

		return left.toArray(new String[0]);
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
		Actor thing = lies(s, number, (String) what[0], (Float) what[1], 317.6, 229.1);
		thing.y = 82.4;
		thing.ride(Track.from(317.6, 82.4, 229.1).to(7, (317.6 + x) / 2.0, 83.4, (229.1 + z) / 2.0).to(8, x, 80.0, z).level(), () -> {
			s.sound(number % 3 == 0 ? "voyage.wood_break" : "voyage.cart", new Vec3(x, 80.4, z), 0.9F, 0.7F + number * 0.05F);
			s.effect("dust", new Vec3(x, 80.2, z), 0.8);
		});
	}

	// --- The film --------------------------------------------------------------------------------------------------------

	private static void with(VoyageSession s, String key, Consumer<Actor> then) {
		Actor actor = s.actor(key);

		if (actor != null) {
			then.accept(actor);
		}
	}

	static Film film() {
		Film film = Film.of("m8.seat").stand(s -> PLAYER).end(s -> PLAYER).music("music.voyage_farewell");
		// A hand, and one that is smaller.
		film.shot(70, Point.at(308.7, 81.7, 231.3), Point.at(313.4, 80.9, 229.4), Point.at(308.9, 81.6, 231.1), Point.at(313.4, 80.9, 229.4)).fov(0.85)
				.at(0, s -> with(s, "m8.boy", boy -> {
					boy.at(Where.map(312.2, 80.0, 229.6, 95.0F));
					boy.act("handhold");
				}));
		film.shot(90, Point.at(312.2, 81.0, 231.0), Point.at(317.0, 81.6, 229.0), Point.at(312.6, 81.1, 230.7), Point.at(317.2, 81.7, 229.0)).fov(0.9).without()
				.at(0, s -> with(s, "m8.boy", boy -> {
					boy.act("");
					boy.at(Where.map(313.6, 80.0, 229.3, -90.0F));
					boy.ride(Town.line(new Vec3(313.6, 80.0, 229.3), new Vec3(315.0, 80.0, 229.3), 40), () -> {
						Where on = ramp(315.9, 229.3, -90.0F);
						boy.ride(Town.line(new Vec3(315.0, 80.0, 229.3), on.at(), 26), null);
					});
				}));
		film.shot(80, Point.at(315.2, 82.1, 229.7), Point.at(317.0, 82.45, 228.6)).fov(0.62).without()
				.at(0, s -> with(s, "dax", dax -> dax.act("")))
				.say(4, "dax", "m8.film.dax1");
		film.shot(84, Point.at(315.4, 82.15, 229.5), Point.at(317.0, 82.5, 228.6), Point.at(315.6, 82.2, 229.4), Point.at(317.0, 82.5, 228.6)).fov(0.56).without()
				.say(18, "dax", "m8.film.dax2");
		film.shot(104, Point.at(309.3, 82.5, 231.6), Point.at(316.0, 81.5, 229.0), Point.at(309.0, 82.3, 231.4), Point.at(316.0, 81.5, 229.0)).without()
				.at(0, s -> {
					s.cast("rorrak", ramp(318.0, 229.7, 90.0F)).act("push");
					with(s, "m8.boy", boy -> {
						boy.endRide();
						boy.at(Where.map(314.4, 80.0, 230.7, -110.0F));
					});
				})
				.say(4, "rorrak", "m8.film.rorrak")
				.show(26, s -> {
					for (int i = 0; i < THINGS.length; i++) {
						int number = i;
						s.after(1 + i * 9, () -> flies(s, number));
					}
				});
		film.shot(60, Point.at(309.2, 80.5, 230.9), Point.at(316.0, 81.8, 229.0), Point.at(309.0, 80.5, 231.0), Point.at(316.0, 81.6, 229.0)).shake(0.08).without();
		// One thing he holds a little longer.
		film.shot(120, Point.at(313.2, 81.5, 228.0), Point.at(315.5, 81.55, 229.1), Point.at(313.4, 81.5, 228.1), Point.at(315.5, 81.55, 229.1)).fov(0.75).without()
				.at(0, s -> s.cast("dax", ramp(315.5, 229.1, 95.0F)).hold("box"))
				.say(20, "dax", "m8.film.dax3")
				.at(100, s -> {
					with(s, "dax", dax -> {
						dax.hold("");
						dax.act("point");
					});
					Actor machine = lies(s, 20, MACHINE, SMALL, 314.8, 229.0);
					machine.y = 81.2;
					machine.ride(Track.from(314.8, 81.2, 229.0).to(9, 312.0, 82.2, 228.4).to(8, END.x, 80.0, END.z).level(), () -> machine.pitch = 80.0F);
				});
		film.shot(50, Point.at(307.6, 80.5, 229.3), Point.at(END.x, 80.35, END.z)).fov(0.75).without()
				.show(3, s -> {
					s.sound("voyage.glass_break", END, 1.2F, 0.9F);
					s.effect("dust", END.add(0.0, 0.2, 0.0), 0.8);
				});
		// Room for one. Room for all of them.
		film.shot(80, Point.at(312.9, 81.35, 230.3), Point.at(317.6, 81.7, 229.3), Point.at(313.4, 81.45, 230.1), Point.at(318.0, 81.9, 229.2)).fov(0.85).without()
				.at(0, s -> {
					s.cast("dax", Where.map(315.2, 80.0, 227.6, 20.0F));
					s.cast("rorrak", Where.map(313.4, 80.0, 226.7, 52.0F));
					with(s, "m8.boy", boy -> {
						Where from = ramp(315.6, 229.2, -90.0F);
						Where to = ramp(319.6, 229.2, -90.0F);
						boy.at(from);
						boy.ride(Town.line(from.at(), to.at(), 78), null);
					});
				});
		film.shot(60, Point.at(315.3, 81.15, 229.8), Point.at(314.4, 81.0, 231.4)).fov(0.7).without()
				.say(8, "elin", "m8.film.elin");
		film.shot(96, Point.at(310.6, 82.0, 228.6), Point.at(313.4, 82.0, 226.7), Point.at(310.8, 82.0, 228.5), Point.at(313.4, 82.1, 226.7)).fov(0.85).without()
				.at(4, s -> with(s, "rorrak", rorrak -> rorrak.act("wave")))
				.say(10, "rorrak", "m8.film.word")
				.fadeOut(14)
				.at(95, s -> s.dismiss("m8.boy"));
		return film;
	}

	static List<Film> films() {
		return List.of(film());
	}
}
