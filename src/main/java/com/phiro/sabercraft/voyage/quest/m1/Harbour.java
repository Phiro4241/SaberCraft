package com.phiro.sabercraft.voyage.quest.m1;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the first mission, second part: the harbour in its last light, until the bell. */
public final class Harbour {
	/** The hour the town begins to shut, and how high the fog stands then. */
	static final double DUSK = 19.3;
	static final float LOW = 0.2F;

	private Harbour() {
	}

	/** The ship on its pad, the ramp down. */
	public static void docked(VoyageSession s) {
		Actor ship = s.actor("falcon");

		if (ship == null || !ship.place.equals(Where.PLANET) || ship.pos().distanceTo(Where.of("town.dock.pad").at()) > 0.5) {
			ship = s.cast("falcon", "falcon", Where.of("town.dock.pad"));
		}

		ship.attentive = false;
		ship.state = 1;
		ship.progress = 0.0F;
		s.set("falcon.landed");
	}

	/** Those who came along, round the foot of the ramp. */
	static void landed(VoyageSession s) {
		docked(s);
		s.cast("dax", Where.map(316.8, 80.0, 233.6, 20.0F)).act("hips");
		s.cast("rorrak", Where.map(318.6, 80.0, 235.2, 110.0F)).act("shakehead");
		s.cast("kestrel", Where.map(311.4, 80.0, 226.2, 100.0F)).act("stretch");
		s.cast("mira", Where.map(309.0, 80.0, 227.4, -60.0F)).act("read").hold("datapad");
		s.cast("r2v7", Where.map(314.6, 80.0, 226.0, 60.0F));

		if (s.has("ch1.opt.prisoner")) {
			s.cast("tamsin", Where.map(312.4, 80.0, 233.8, 140.0F)).act("lookout");
		}

		guard(s);
	}

	/** One of the Empire's by the gate: there from the start, so that nobody on a round of their own takes that post first. */
	private static void guard(VoyageSession s) {
		if (s.actor("m1.guard") == null) {
			s.cast("m1.guard", "storm:2", Where.of("town.checkpoint.guard2")).act("ready");
		}
	}

	public static void stages(Quest quest) {
		quest.stage("landed")
				.plain()
				.at("falcon.outside")
				.goal("@sefa")
				.held()
				.hour(DUSK, true)
				.tide(LOW)
				.music("music.voyage_keelhaven")
				.enter(s -> {
					landed(s);
					Actor sefa = s.cast("sefa", Where.map(305.4, 83.0, 228.6, -90.0F)).hold("book");
					s.after(24, () -> s.walk(sefa, Where.map(310.9, 80.0, 230.6, Where.look(new Vec3(310.9, 0.0, 230.6), new Vec3(313.0, 0.0, 229.1))), 1.7, () -> {
						sefa.hold("book").act("write");
						s.set("tmp.sefa");
					}));
				})
				.tick(s -> {
					Actor sefa = s.actor("sefa");

					if (s.has("tmp.sefa") && !s.has("tmp.asked") && sefa != null && sefa.distance(s.pos()) < 5.0) {
						s.set("tmp.asked");
						s.talk("m1.sefa", () -> {
							s.set("met.sefa");
							s.next();
						}, "sefa");
					}
				})
				.talk("sefa", "m1.sefa.wait")
				.talk("dax", "m1.landed.dax")
				.talk("kestrel", "m1.landed.kestrel")
				.talk("mira", "m1.landed.mira")
				.talk("tamsin", "m1.landed.tamsin")
				.talk("rorrak", "m1.landed.rorrak")
				.talk("r2v7", "m1.landed.r2v7");

		quest.stage("town")
				.at("falcon.outside")
				.goal(s -> !s.has("m1.denn") && !s.has("met.pip") ? Where.of("town.dock.gate").at() : !s.has("met.pip") ? Where.of("town.quay.plaza").at() : Where.of("town.quay.lamp").at())
				.held()
				.hour(DUSK, true)
				.tide(LOW)
				.music("music.voyage_keelhaven")
				.enter(Harbour::town)
				.tick(Harbour::walked)
				.talk("dax", "m1.town.dax")
				.talk("kestrel", "m1.town.kestrel")
				.talk("rorrak", "m1.town.rorrak")
				.talk("r2v7", "m1.town.r2v7")
				.talk("tamsin", "m1.town.tamsin")
				.talk("mira", "m1.town.mira")
				.talk("sefa", "m1.town.sefa")
				.talk("denn", "m1.town.denn")
				.talk("nilo", "m1.town.pasks")
				.talk("bexa", "m1.town.pasks")
				.talk("merrit", "m1.town.merrit")
				.talk("juna", "m1.town.juna")
				.talk("pip", "m1.town.pip");

		quest.stage("bell")
				.at("town.quay")
				.silent()
				.held()
				.empty()
				.hour(DUSK, true)
				.tide(LOW)
				.music("none")
				.enter(s -> {
					docked(s);
					s.film("m1.tide", VoyageSession::next);
				});
	}

	private static void town(VoyageSession s) {
		docked(s);
		// The crew goes its ways.
		Actor dax = s.cast("dax", Where.map(319.7, 80.0, 232.6, -180.0F)).act("repair");
		dax.hold("wrench");
		s.cast("rorrak", Where.map(318.4, 80.0, 231.5, -90.0F)).act("repair");
		s.cast("r2v7", Where.map(314.6, 80.0, 226.0, 60.0F));
		Actor kestrel = s.cast("kestrel", Where.map(311.4, 80.0, 226.2, 100.0F));
		s.after(30, () -> s.walk(kestrel, Where.map(309.9, 80.0, 216.4, 90.0F), 1.9, () -> kestrel.act("lookout")));
		Actor mira = s.cast("mira", s.restored() ? Where.of("town.quay.edge") : Where.map(309.0, 80.0, 227.4, 90.0F));

		if (!s.restored()) {
			s.walk(mira, Where.of("town.quay.edge"), 2.2, null);
		}

		if (s.has("ch1.opt.prisoner")) {
			// (Beside the corner: others stop there on their rounds.)
			s.cast("tamsin", Where.map(303.6, 83.0, 229.7, -90.0F)).act("lookout");
		}

		Actor sefa = s.cast("sefa", Where.map(310.9, 80.0, 230.6, 90.0F)).hold("book");
		s.after(50, () -> s.walk(sefa, Where.of("town.harbour.door").step(0.0, 0.0, 0.8), 1.5, () -> sefa.act("write")));
		// The Empire's desk at the gate.
		s.cast("denn", Where.map(299.6, 86.0, 236.6, -80.0F)).act("read").hold("datapad");
		guard(s);
		// The market packs up.
		// (Side by side, and not a word between them.)
		Where pasks = Where.of("town.market.bexa.front");
		s.cast("nilo", pasks.step(1.25, 0.0, 0.1).facing(pasks.yaw() + 25.0F)).act("carry").hold("crate");
		s.cast("bexa", "town.market.bexa.front").act("count");
		s.cast("merrit", "town.quay.bench.seat").pose(Actor.Pose.SIT).act("smoke");
		s.cast("juna", Where.of("town.workshop.gate").step(0.0, 0.0, 1.0)).act("wipe").hold("rag");

		if (!s.has("met.pip")) {
			s.cast("pip", Where.map(326.0, 86.0, 266.6, 90.0F)).act("whistle");
		}

		for (int i = 0; i < 4; i++) {
			String key = "m1.folk" + i;
			String look = List.of("woman:4", "docker:3", "fisher:6", "child:2").get(i);
			String from = List.of("town.quay.north", "town.quay.lift.top", "town.market.fish.front", "town.idle.18").get(i);
			String home = List.of("town.house5.door", "town.house1.door", "town.house7.door", "town.house1.door").get(i);
			// (One pulls a crate over the stones before he takes it up.)
			Actor one = s.cast(key, look, i == 1 ? Where.map(327.8, 86.0, 288.2, -135.0F) : Where.of(from));
			one.act(List.of("carry", "haul", "carry", "").get(i)).hold(List.of("basket", "crate", "crate", "bucket").get(i));
			double speed = i == 3 ? 4.6 : 2.2;
			s.after(300 + i * 160, () -> {
				one.act(one.act.equals("haul") ? "carry" : one.act);
				s.walk(one, Where.of(home), speed, () -> {
					s.sound("voyage.door_wood", one.pos(), 0.8F, 0.95F);
					s.remove(one);
				});
			});
		}
	}

	private static void walked(VoyageSession s) {
		if (s.talking()) {
			return;
		}

		if (s.age() == 70) {
			s.bark("dax", "m1.town.split.dax");
		} else if (s.age() == 170) {
			s.radio("kestrel", "m1.town.split.kestrel");
		}

		Actor denn = s.actor("denn");

		if (!s.has("m1.denn") && denn != null && denn.distance(s.pos()) < 4.6 && s.pos().y > 84.0) {
			denn.hold("datapad").act("");
			s.talk("m1.denn", () -> {
				s.set("m1.denn");
				s.set("met.denn");
				denn.act("salute");
				s.after(40, () -> denn.act("read"));
			}, "denn");
			return;
		}

		Actor pip = s.actor("pip");

		if (!s.has("met.pip") && pip != null && s.pos().y > 84.0) {
			double far = pip.distance(s.pos());

			if (far < 13.0 && !s.has("tmp.pip")) {
				s.set("tmp.pip");
				s.bark("pip", "m1.pip.hey");
				Vec3 to = pip.pos().add(s.pos().subtract(pip.pos()).normalize().scale(Math.max(0.0, far - 2.2)));
				s.walk(pip, new Where(s.place(), new Vec3(to.x, 86.0, to.z), Where.look(to, s.pos())), 4.4, null);
			} else if (s.has("tmp.pip") && far < 3.6 && !pip.walking()) {
				s.talk("m1.pip.first", () -> {
					s.set("met.pip");
					s.after(10, () -> s.walk(pip, Where.map(309.5, 86.0, 277.5, -90.0F), 4.6, () -> {
						if (!s.at("m1.town")) {
							return;
						}

						s.walk(pip, Where.of("town.slip.middle"), 3.4, () -> s.remove(pip));
					}));
				}, "pip");
			} else if (s.has("tmp.pip") && !pip.walking() && far >= 3.6) {
				s.walk(pip, new Where(s.place(), s.pos(), pip.yaw), 4.4, null);
			}

			return;
		}

		Actor mira = s.actor("mira");

		if (!s.has("m1.mira.call") && mira != null && mira.distance(s.pos()) < 9.0 && s.near("town.quay", 14.0)) {
			s.set("m1.mira.call");
			mira.act("talk");
			s.bark("mira", "m1.mira.call");
			s.after(70, () -> mira.act("lookout"));
		}

		if (s.has("met.pip") && s.near("town.quay.lamp", 4.5) && s.age() > 60) {
			if (!s.has("tmp.lamp.seen")) {
				s.set("tmp.lamp.seen");
				s.timer("tmp.bell", 70);
			}
		}

		// (A moment at the rail, before it begins.)
		if (s.has("tmp.lamp.seen") && !s.timer("tmp.bell")) {
			s.next();
		}
	}

	// --- Films ---------------------------------------------------------------------------------------------------

	/** Somebody goes home and shuts the door behind them. */
	private static void home(VoyageSession s, String key, String look, Where from, Where to, double speed, String held) {
		Actor one = s.cast(key, look, from);
		one.hold(held);
		s.walk(one, to, speed, () -> s.remove(one));
	}

	private static void bell(VoyageSession s, boolean last) {
		s.sound(last ? "voyage.bell_extra" : "voyage.bell", null, last ? 0.75F : 0.9F, 1.0F);
	}

	public static List<Film> films() {
		Film tide = Film.of("m1.tide")
				.stand(s -> Where.of("town.quay").facing(-90.0F))
				.end("town.quay")
				.music("none")
				// The basin fills.
				.shot(130, Point.at(338.5, 90.5, 271.5), Point.at(420.0, 62.0, 246.0), Point.at(340.5, 89.2, 270.0), Point.at(430.0, 66.0, 236.0))
				.fadeIn(12)
				.at(0, s -> {
					s.tideHold(0.98F);
					s.hourTo(20.1, 560);
				})
				.show(16, s -> bell(s, false))
				.show(40, s -> s.sound("voyage.fog_rise", null, 0.9F, 1.0F))
				.show(76, s -> bell(s, false))
				// He who rings.
				.shot(84, Point.at(263.4, 106.9, 249.0), Point.at(260.2, 106.6, 252.0), Point.at(263.0, 106.7, 249.8), Point.at(260.2, 106.4, 252.0))
				.at(0, s -> s.cast("oswin", "town.tower.rope").act("ring").hold(""))
				.show(6, s -> bell(s, false))
				.show(62, s -> bell(s, false))
				// The street empties, the shutters close.
				.shot(110, Point.at(289.4, 87.9, 262.4), Point.at(277.0, 87.2, 259.4), Point.at(291.6, 88.1, 263.0), Point.at(277.0, 87.0, 259.0))
				.at(0, s -> {
					home(s, "m1.home1", "woman:7", Where.map(286.0, 86.0, 262.6, 90.0F), Where.of("town.house1.door"), 3.0, "basket");
					home(s, "m1.home2", "child:5", Where.map(284.4, 86.0, 260.6, 90.0F), Where.of("town.house1.door"), 4.6, "");
					home(s, "m1.home3", "docker:8", Where.map(276.0, 86.0, 263.0, -90.0F), Where.of("town.cantina.door"), 2.4, "");
					s.cast("nilo", Where.of("town.market.nilo.front")).act("open");
					s.cast("bexa", "town.market.bexa.front").act("beckon");
				})
				.show(12, s -> s.sound("voyage.door_wood", null, 0.8F, 1.0F))
				.show(26, s -> bell(s, false))
				.show(40, s -> s.sound("voyage.door_wood", null, 0.6F, 0.85F))
				.show(58, s -> s.sound("voyage.door_heavy", null, 0.4F, 1.1F))
				.show(82, s -> bell(s, false))
				.show(92, s -> s.sound("voyage.door_wood", null, 0.5F, 1.1F))
				// The old slip: it comes up the stones.
				.shot(110, Point.at(316.4, 84.6, 281.8), Point.at(340.0, 71.0, 278.6), Point.at(318.0, 83.8, 281.4), Point.at(340.0, 71.6, 278.6))
				.show(28, s -> bell(s, false))
				// Alone at the rail. One stroke more, after a pause.
				.shot(150, Point.at(331.6, 88.4, 261.4), Point.at(343.6, 88.6, 265.4), Point.at(334.4, 88.0, 262.2), Point.at(344.6, 88.8, 265.6))
				.show(96, s -> bell(s, true))
				.fadeOut(14);
		return List.of(tide);
	}
}
