package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Lamps;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the lamps. Oil from the one, wicks from the other, who do not speak to each other; then
 * six lamps, of which one stands in the wind (one has to stand before it) and one is guarded.
 */
final class Lamplighter {
	private static final String ID = "lamps";
	private static final Where NILO = Where.map(274.5, 86.0, 259.5, -60.0F);
	/** Where the wind comes from at the lamp in the lane, and for how long one stands in it. */
	private static final Vec3 WIND = new Vec3(0.86, 0.0, 0.5).normalize();
	private static final int STANDS = 70;
	/** Who is by a lamp: number, look, where, what they do. */
	private record By(int lamp, String look, Where at, String act) {
	}

	private static final List<By> PEOPLE = List.of(
			new By(3, "child:4", Where.map(294.6, 86.0, 265.2, 130.0F), "point"),
			new By(4, "old:5", Where.map(271.7, 86.0, 267.4, 60.0F), "crossed"),
			new By(1, "docker:7", Where.map(284.0, 87.0, 236.4, 130.0F), "carry"),
			new By(2, "woman:9", Where.map(277.8, 87.0, 249.8, 120.0F), "think"),
			new By(5, "old:2", Where.map(281.6, 88.0, 296.6, 130.0F), "crossed"));

	private Lamplighter() {
	}

	static void stages(Quest quest) {
		Afternoon.at(quest, ID, Afternoon.task(ID))
				.goal(Lamplighter::way)
				.enter(Lamplighter::begin)
				.talk("nilo", s -> s.has("m8.l.wicks") ? "m8.lamps.nilo.again" : "m8.lamps.nilo")
				.talk("bexa", s -> s.has("m8.l.oil") ? "m8.lamps.bexa.again" : s.has("m8.l.wicks") ? "m8.lamps.back" : "m8.lamps.wait")
				.talk("m8.guard", "m8.lamps.guard")
				.part("wicks", "m8.l.wicks")
				.part("oil", "m8.l.oil")
				.part("lamps", s -> lit(s) == Town.LAMPS, s -> s.has("m8.l.oil"))
				.tick(Lamplighter::tick);
	}

	private static void begin(VoyageSession s) {
		s.cast("nilo", NILO).act("count");
		s.cast("bexa", Afternoon.task(ID).at()).hold("bucket");

		if (s.has("m8.l.oil")) {
			set(s);
		} else {
			// (Nothing to light them with yet.)
			Lamps.clear(s, "town.lamp.");
		}
	}

	/** They can be lit now. */
	private static void set(VoyageSession s) {
		for (int i = 1; i <= Town.LAMPS; i++) {
			if (i < Town.LAMPS || s.has("m8.l.round")) {
				Lamps.put(s, Town.lamp(i), s.has("m8.lamp." + i));
			}
		}

		for (By by : PEOPLE) {
			Actor who = Town.thing(s, "m8.by." + by.lamp, by.look, by.at);
			who.attentive = true;
			who.act(by.act);
		}

		if (!s.has("m8.l.round")) {
			s.cast("m8.guard", "storm", Where.map(260.55, 91.0, 240.6, -60.0F)).named("who.m8.guard").hold("rifle");
		}
	}

	private static int lit(VoyageSession s) {
		int lit = 0;

		for (int i = 1; i <= Town.LAMPS; i++) {
			lit += s.has("m8.lamp." + i) ? 1 : 0;
		}

		return lit;
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		if (!s.has("m8.l.wicks")) {
			return NILO.at().add(0.0, 2.3, 0.0);
		} else if (!s.has("m8.l.oil")) {
			return Afternoon.task(ID).at().at().add(0.0, 2.3, 0.0);
		}

		Vec3 best = null;

		for (int i = 1; i <= Town.LAMPS; i++) {
			Vec3 at = Where.of(Town.lamp(i)).at().add(0.0, 2.6, 0.0);

			if (!s.has("m8.lamp." + i) && (best == null || s.pos().distanceToSqr(at) < s.pos().distanceToSqr(best))) {
				best = at;
			}
		}

		return best;
	}

	private static void tick(VoyageSession s) {
		if (s.has("m8.l.oil") && !s.has("tmp.m8.set") && !s.talking()) {
			s.set("tmp.m8.set");

			if (s.actor("m8.by.1") == null) {
				set(s);
				s.sound("voyage.ui_item");
				s.hint("hint.m8.lamps");
			}
		}

		if (s.has("m8.l.round") && !s.has("tmp.m8.round") && !s.talking()) {
			s.set("tmp.m8.round");

			if (s.actor("m8.guard") != null) {
				s.walk("m8.guard", "upper.gate.out", 1.5, () -> s.dismiss("m8.guard"));
			}

			Lamps.put(s, Town.lamp(6), s.has("m8.lamp.6"));
		}

		if (!s.has("m8.l.oil")) {
			return;
		}

		for (int i = 1; i <= Town.LAMPS; i++) {
			if (!s.has("m8.lamp." + i) && Lamps.lit(s, Town.lamp(i))) {
				if (i == 5) {
					wind(s);
				} else {
					burns(s, i);
				}
			}
		}

		if (lit(s) == Town.LAMPS && !s.has("tmp.m8.end")) {
			s.set("tmp.m8.end");
			s.sound("voyage.crowd_cheer", null, 0.5F, 1.1F);
			s.after(70, () -> Afternoon.done(s, ID));
		}
	}

	/** In the lane the wind comes round the corner: the flame lives only while somebody stands before it. */
	private static void wind(VoyageSession s) {
		Vec3 lamp = Where.of(Town.lamp(5)).at();
		Vec3 off = s.pos().subtract(lamp);
		double flat = Math.hypot(off.x, off.z);
		boolean before = flat < 2.6 && (off.x * WIND.x + off.z * WIND.z) / Math.max(0.1, flat) > 0.35;

		if (s.every("tmp.m8.gust", 9)) {
			s.effect("mist", lamp.add(WIND.scale(2.6)).add(0.0, 1.3, 0.0), 0.5);
		}

		if (!s.has("tmp.m8.gusts")) {
			s.set("tmp.m8.gusts");
			s.count("tmp.m8.stood", 0);
			s.sound("voyage.wind_high", lamp, 1.2F, 1.2F);

			if (!before) {
				s.bark("m8.by.5", "m8.wind.1");
			}
		}

		int stood = s.add("tmp.m8.stood", 1);

		if (!before && stood > 26) {
			s.unset("tmp.m8.gusts");
			Lamps.out(s, Town.lamp(5));
			s.sound("voyage.lamp_out", lamp, 1.0F, 1.0F);
			s.bark("m8.by.5", s.add("tmp.m8.blown", 1) % 2 == 1 ? "m8.wind.1" : "m8.wind.2");
		} else if (stood == 34) {
			s.bark("m8.by.5", "m8.wind.3");
		} else if (stood >= STANDS) {
			burns(s, 5);
		}
	}

	private static void burns(VoyageSession s, int lamp) {
		s.set("m8.lamp." + lamp);

		if (lamp == 6) {
			s.bark("me", "m8.lamp.6");
			return;
		}

		Actor by = s.actor("m8.by." + lamp);

		if (by != null) {
			by.act(lamp == 3 ? "wave" : "nod");
			s.after(14, () -> s.bark(by.key, "m8.lamp." + lamp));
		}
	}
}
