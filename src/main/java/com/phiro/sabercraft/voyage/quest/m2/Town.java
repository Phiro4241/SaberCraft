package com.phiro.sabercraft.voyage.quest.m2;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.m1.Harbour;

/** Phase 34: the second mission, second part: a question nobody likes, and the tower at noon. */
public final class Town {
	private static final double LATE_MORNING = 10.4;
	private static final double NOON = 12.0;
	/** Whom one may ask; three of the five will do. */
	private static final List<String> ASKED = List.of("m2.ask.sefa", "m2.ask.pasks", "m2.ask.tarn", "m2.ask.ansa", "m2.ask.denn");
	/** (On a low crate.) */
	private static final Where RINGER = Where.map(261.8, 108.92, 252.4, -60.0F);

	private Town() {
	}

	private static int asked(VoyageSession s) {
		return (int) ASKED.stream().filter(s::has).count();
	}

	public static void stages(Quest quest) {
		quest.stage("ask")
				.at("town.quay.plaza")
				.goal(Town::nearest)
				.held()
				.hour(LATE_MORNING, true)
				.tide(0.0F)
				.music("music.voyage_market")
				.enter(Town::people)
				.tick(Town::noon)
				.part("one", s -> asked(s) >= 1)
				.part("two", s -> asked(s) >= 2)
				.part("three", s -> asked(s) >= 3)
				.talk("sefa", "m2.ask.sefa")
				.talk("nilo", "m2.ask.pasks")
				.talk("bexa", "m2.ask.pasks")
				.talk("tarn", "m2.ask.tarn")
				.talk("ansa", "m2.ask.ansa")
				.talk("denn", "m2.ask.denn")
				.talk("caro", "m2.caro")
				.talk("merrit", "m2.merrit")
				.talk("marl", "m2.ask.marl")
				.talk("dax", "m2.ask.dax");

		quest.stage("tower")
				.at("town.tower.foot")
				.goal(s -> s.pos().y > 103.0 ? RINGER.at() : s.pos().y > 90.0 ? Where.of("town.tower.home").at()
						: s.near("town.tower.foot", 2.6) ? Where.of("town.tower.ladder").at().add(0.0, -14.0, 0.0) : Where.of("town.tower.foot").at())
				.held()
				.hour(NOON, true)
				.tide(0.0F)
				.music("music.voyage_quay")
				.enter(s -> {
					Harbour.docked(s);
					s.cast("oswin", RINGER).pose(Actor.Pose.SIT).act("eat");

					if (!s.restored()) {
						bell(s, 3, 50);
					}
				})
				.tick(Town::climbed)
				.talk("oswin", s -> s.has("m2.oswin") && s.has("tmp.asked") ? "m2.oswin.after" : null);
	}

	// --- Asking ----------------------------------------------------------------------------------------------------------

	private static void people(VoyageSession s) {
		Harbour.docked(s);
		s.cast("sefa", "town.harbour.desk").act("write").hold("book");
		s.cast("nilo", "town.market.nilo").act("tinker").hold("tool");
		s.cast("bexa", "town.market.bexa").act("mend").hold("");
		s.cast("ansa", Where.of("town.medic.desk")).act("write").hold("datapad");
		s.cast("denn", "town.checkpoint.guard1").act("guard").hold("rifle");
		s.cast("caro", "town.cantina.stage").pose(Actor.Pose.GROUND).act("mend").hold("lute");
		s.cast("merrit", "town.quay.bench.seat").pose(Actor.Pose.SIT).act("smoke");
		s.cast("marl", "town.cantina.bar").act("polish").hold("mug");
		s.cast("dax", "town.market.fish.front").act("shrug").hold("fish");

		if (!s.has("m2.ask.tarn")) {
			s.cast("tarn", "town.well.seat").pose(Actor.Pose.SIT).act("read").hold("datapad");
		}
	}

	/** Whoever has not been asked yet and is nearest. */
	private static Vec3 nearest(VoyageSession s) {
		Vec3 best = null;

		for (String key : List.of("sefa", "nilo", "tarn", "ansa", "denn")) {
			Actor actor = s.actor(key);
			String flag = "m2.ask." + (key.equals("nilo") ? "pasks" : key);

			if (actor != null && !s.has(flag) && (best == null || actor.distance(s.pos()) < best.distanceTo(s.pos()))) {
				best = actor.pos();
			}
		}

		return best;
	}

	private static void noon(VoyageSession s) {
		// He gets up and goes, and does not look round.
		Actor tarn = s.actor("tarn");

		if (s.has("m2.ask.tarn") && tarn != null && !s.has("tmp.tarn.left") && !s.talking()) {
			s.set("tmp.tarn.left");
			tarn.pose(Actor.Pose.STAND).act("").hold("datapad");
			s.sound("voyage.ui_coin", tarn.pos(), 0.7F, 0.8F);
			s.walk(tarn, Where.of("town.gate.west"), 1.7, () -> s.dismiss("tarn"));
		}

		int asked = asked(s);

		if (asked >= 2 && !s.has("m2.halfway") && !s.talking()) {
			s.set("m2.halfway");
			s.after(50, () -> s.radio("kestrel", "m2.ask.kestrel1"));
		}

		if (asked >= 3 && !s.talking() && !s.has("tmp.noon")) {
			// (Time enough to ask the others too; then it strikes twelve.)
			s.set("tmp.noon");
			s.timer("tmp.noon", asked >= 5 ? 90 : 500);
			s.hourTo(NOON, 480);
		}

		if (s.has("tmp.noon") && !s.timer("tmp.noon") && !s.talking() && !s.has("tmp.struck")) {
			s.set("tmp.struck");
			bell(s, 2, 1);
			s.after(70, () -> s.radio("kestrel", "m2.ask.kestrel2"));
			s.after(150, s::next);
		}
	}

	private static void bell(VoyageSession s, int strokes, int first) {
		for (int i = 0; i < strokes; i++) {
			s.after(first + i * 46, () -> s.sound("voyage.bell", Where.of("town.tower.bell").at().add(0.0, 2.0, 0.0), 6.0F, 1.0F));
		}
	}

	// --- Up in the tower --------------------------------------------------------------------------------------------------

	private static void climbed(VoyageSession s) {
		if (s.pos().y > 90.5 && !s.has("tmp.up")) {
			s.set("tmp.up");
			s.bark("oswin", "m2.oswin.up");
			s.after(80, () -> s.bark("oswin", "m2.oswin.up2"));
		}

		if (!s.has("tmp.asked") && s.near(RINGER.at(), 3.6) && s.pos().y > 107.5 && !s.talking()) {
			s.set("tmp.asked");

			// (Whoever left after his first words goes on from there.)
			if (s.has("m2.oswin")) {
				shown(s);
			} else {
				s.talk("m2.oswin", () -> shown(s), "oswin");
			}
		}
	}

	/** What he points at, and what he says about it. */
	private static void shown(VoyageSession s) {
		s.film("m2.tower", x -> x.talk("m2.oswin2", x::next, "oswin"));
	}

	public static List<Film> films() {
		Film tower = Film.of("m2.tower")
				.stand(s -> Where.map(263.6, 109.0, 252.6, -120.0F))
				.end(s -> Where.map(263.6, 109.0, 252.6, -120.0F))
				.music("music.voyage_oldquay")
				// Over his shoulder: the other half of the harbour.
				.shot(130, Point.at(262.6, 111.0, 253.2), Point.at(296.0, 92.0, 352.0), Point.at(263.2, 111.0, 254.2), Point.at(296.0, 91.0, 352.0))
				.fadeIn(6)
				.at(0, s -> s.cast("oswin", RINGER.step(0.0, 0.08, -0.62).facing(-30.0F)).pose(Actor.Pose.STAND).act("point"))
				.say(18, "oswin", "m2.tower.1")
				// Boats on dry ground, a house with too many windows.
				.shot(150, Point.at(316.0, 104.0, 322.0), Point.at(297.0, 90.0, 352.0), Point.at(300.0, 94.0, 334.0), Point.at(297.0, 90.0, 352.0))
				.free().without().grey(0.35)
				.show(2, s -> s.sound("voyage.children_far", new Vec3(300.0, 90.0, 356.0), 1.6F, 0.95F))
				.say(16, "oswin", "m2.tower.2")
				.shot(130, Point.at(296.0, 88.0, 341.0), Point.at(293.8, 87.4, 351.0), Point.at(296.0, 87.2, 344.0), Point.at(293.8, 87.4, 351.0))
				.without().grey(0.7)
				.show(0, s -> s.sound("voyage.wind_plain", null, 0.6F, 0.9F))
				.say(14, "oswin", "m2.tower.3")
				.fadeOut(10);
		return List.of(tower);
	}
}
