package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Games;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.m6.Children;
import com.phiro.sabercraft.voyage.quest.m6.Films6;
import com.phiro.sabercraft.voyage.quest.m6.House;
import com.phiro.sabercraft.voyage.quest.m6.Lamp;
import com.phiro.sabercraft.voyage.quest.m6.Roofs;
import com.phiro.sabercraft.voyage.quest.m6.Seek;
import com.phiro.sabercraft.voyage.quest.m6.Small;
import com.phiro.sabercraft.voyage.quest.m6.Supper;
import com.phiro.sabercraft.voyage.quest.m6.Truth;

/** Phase 34: the sixth mission: nobody has to be beaten in it. */
public final class Mission6 {
	public static final String ID = "m6";

	private Mission6() {
	}

	private static void hooks() {
		Small.in("m6.seek");
		Hooks.on("m6.pushed", Supper::pushed);
		Hooks.on("m6.stands", Supper::stands);
		Hooks.on("m6.gate", s -> {
			s.show("oldquay.open", true);
			s.sound("voyage.grate", Where.of("oldquay.gate").at(), 0.35F, 1.5F);
		});
		Hooks.on("m6.reach", Truth::reaches);
		Hooks.on("m6.beside", Truth::beside);
		Hooks.on("m6.rises", Truth::rises);
		Hooks.on("m6.whistles", Lamp::whistles);
		Hooks.on("m6.answers", Lamp::whistlesBack);
		Hooks.on("m6.gone", Lamp::gone);
	}

	public static Quest quest() {
		hooks();
		Quest quest = Quest.main(6, ID).reward(s -> {
			s.give(120);
			s.resonance(3);
		});

		// --- Aboard ------------------------------------------------------------------------------------------------------------------

		quest.stage("supper")
				.at("falcon:bunk")
				.goal("falcon:couch.1")
				.hour(20.6)
				.enter(s -> {
					Supper.table(s);
					Supper.people(s);
					s.spot("m6.sit", Supper.seat().plus(0.0, 0.3, 0.0)).text("m6.sit").radius(0.9F).then(Mission6::eats);

					if (!s.has("m6.began")) {
						s.set("m6.began");
						s.tp(Where.of("falcon:bunk"));
						s.fade(0, 40, 24, "m6.next");
					}
				})
				.talk("rorrak", "m6.rorrak")
				.talk("dax", "m6.dax")
				.talk("mira", "m6.mira")
				.talk("kestrel", "m6.kestrel")
				.talk("tamsin", "m6.tamsin")
				.until("m6.ate");

		quest.stage("air")
				.at(s -> Supper.up())
				.goal("oldquay.gate.out")
				.hour(21.2)
				.tide(0.7F)
				.enter(s -> {
					Supper.table(s);
					Supper.after(s);
					Actor sefa = s.cast("sefa", Where.of("oldquay.gate.out").plus(1.5, 0.0, 1.6).facing(172.0F));
					sefa.act("light").hold("lantern");
				})
				.leave(Sit::up)
				.tick(Mission6::droid)
				.talk("dax", "m6.after.dax")
				.talk("elin", "m6.after.elin")
				.talk("mira", "m6.after.mira")
				.talk("kestrel", "m6.after.kestrel")
				.talk("sefa", "m6.sefa")
				.until("m6.sefa");

		// --- Over there --------------------------------------------------------------------------------------------------------------

		quest.stage("quay")
				.at("oldquay.gate.out")
				.goal(s -> Where.of(s.near("house.door", 2.5) ? "house.hall" : "house.door").at().add(0.0, 1.2, 0.0))
				.hour(21.5)
				.tide(0.7F)
				.music("music.voyage_oldquay")
				.enter(s -> {
					House.now(s);
					s.show("oldquay.mist", true);
					House.streets(s);
					sefa(s);
				})
				.tick(Mission6::droid)
				.talk("sefa", "m6.sefa.wait")
				.part("corners", s -> s.count("m6.looks") >= 3)
				.until(s -> s.in("in.house.hall"));

		quest.stage("house")
				.at("house.hall")
				.words(s -> Integer.toString(Math.min(3, s.count("m6.things"))))
				.goal(House::next)
				.held()
				.hour(21.7, true)
				.tide(0.7F)
				.music("music.voyage_house")
				.enter(s -> {
					House.now(s);
					House.things(s);
					waits(s);

					if (!s.has("m6.house.seen")) {
						s.set("m6.house.seen");
						s.title("place.m6.house", "place.m6.house.under");
					}
				})
				.tick(House::tick)
				.until(House::enough);

		quest.stage("box")
				.at("house.landing")
				.goal("house.musicbox")
				.held()
				.hour(21.8, true)
				.tide(0.7F)
				.music("none")
				.enter(s -> {
					House.now(s);
					House.things(s);
					waits(s);
					box(s);
				})
				.tick(s -> {
					House.tick(s);

					if (!s.has("tmp.plays") && s.age() > 90 && s.every("m6.stuck", 170)) {
						s.sound("voyage.musicbox_stuck", MUSICBOX.at(), 1.6F, 1.0F);
					}
				});

		// --- What it wakes ------------------------------------------------------------------------------------------------------------

		quest.stage("seek")
				.at(s -> Where.map(292.9, 85.0, 359.9, 160.0F))
				.held()
				.hour(16.2, true)
				.music("music.voyage_house")
				.enter(Seek::enter)
				.tick(Seek::tick)
				.leave(Seek::leave);

		quest.stage("night").empty().silent().held().hour(20.4, true).film("m6.night");

		quest.stage("frame")
				.at("house.hall")
				.goal("house.frame")
				.held()
				.hour(22.0, true)
				.tide(0.7F)
				.music("none")
				.enter(s -> {
					s.set(Children.SEEN);
					House.now(s);
					House.things(s);
					waits(s);
				})
				.tick(House::tick)
				.until(s -> s.near("house.frame", 2.6));

		quest.stage("names").empty().silent().held().hour(22.0, true).film("m6.frame");

		// --- The stairs -----------------------------------------------------------------------------------------------------------------

		quest.stage("stairs")
				.at(s -> s.count("m6.truth.at") > 0 ? Truth.BEFORE : Where.map(295.7, 90.0, 358.1, -100.0F))
				.goal("@wenna")
				.held()
				.hour(22.2, true)
				.tide(0.7F)
				.music("none")
				.enter(s -> {
					House.now(s);
					waits(s);
					Truth.enter(s);
				})
				.tick(Truth::tick);

		quest.stage("leap")
				.words(s -> s.pos().y > 97.5 ? "jump" : null)
				.at(s -> Where.map(293.6, 94.0, 354.4, 0.0F))
				.goal(s -> s.pos().y > 97.5 ? Roofs.top().at() : Where.of("house.attic").at())
				.held()
				.hour(22.6, true)
				.tide(0.7F)
				.music("music.voyage_oldquay")
				.enter(s -> {
					House.now(s);
					waits(s);
					Roofs.attic(s);
				})
				.tick(Roofs::learns);

		quest.stage("roofs")
				.words(s -> s.has("tmp.walks") ? "walk" : null)
				.at(s -> Roofs.top())
				.goal(s -> Roofs.next(s))
				.held()
				.hour(22.8, true)
				.tide(0.7F)
				.music("music.voyage_oldquay")
				.enter(s -> {
					House.now(s);
					waits(s);
					Roofs.enter(s);
				})
				.tick(Roofs::tick)
				.until(Roofs::over);

		// --- The lamp -----------------------------------------------------------------------------------------------------------------

		quest.stage("lamp")
				.words(s -> s.has("m6.flask") ? "choose" : null)
				.at("oldquay.berth")
				.goal(s -> s.has("m6.flask") ? null : s.actor("wenna") == null ? null : s.actor("wenna").pos())
				.held()
				.hour(23.2, true)
				.tide(0.85F)
				.music("none")
				.enter(s -> {
					House.now(s);
					Lamp.enter(s);
				})
				.talk("wenna", s -> s.has("m6.flask") ? null : "m6.lamp")
				.tick(s -> {
					if (s.has("m6.flask") && !s.has("tmp.offers") && !s.talking()) {
						s.set("tmp.offers");
						Lamp.offers(s);
					}
				});

		quest.stage("home")
				.at("oldquay.berth")
				.goal("falcon:bunk")
				.hour(23.5)
				.tide(0.85F)
				.music("music.voyage_lullaby")
				.enter(Mission6::home)
				.talk("wenna", "m6.wenna.late")
				.talk("sefa", s -> s.has("m6.line") ? "m6.sefa.wait" : "m6.sefa.late")
				.talk("dax", "m6.late.dax")
				.part("line", "m6.line");

		return quest;
	}

	// --- Bits of it -----------------------------------------------------------------------------------------------------------------

	private static final Where MUSICBOX = Where.map(309.2, 91.3, 360.6, 90.0F);

	/** One sits down between two people who are not talking to each other. */
	private static void eats(VoyageSession s) {
		s.unspot("m6.sit");
		Kit.hands(s, false);
		Sit.down(s, Supper.seat());
		s.sound("voyage.cloth_flap", null, 0.4F, 1.2F);
		s.after(16, () -> s.talk("m6.supper", () -> {
			// (Everybody gets up, clears the table and stands about: a moment of black is as long as that takes.)
			s.fade(10, 14, 18, "");
			s.after(12, () -> {
				s.set("m6.ate");
				Sit.up(s, Supper.up());
			});
		}, "dax", "mira", "kestrel", "rorrak", "elin", "tamsin"));
	}

	/** Somebody comes along who has nothing to say. */
	private static void droid(VoyageSession s) {
		if (!s.on(Where.PLANET) || s.filming()) {
			return;
		}

		if (Companions.mate(s, "m31") == null) {
			Companions.follow(s, "m31");
			Companions.fights(s, "m31", false);

			if (!s.has("m6.m31")) {
				s.set("m6.m31");
				s.after(50, () -> s.bark("m31", "m6.m31.1"));
				s.after(700, () -> says(s, "m6.m31.2"));
			}
		}

		if (s.pos().z > 340.0 && s.pos().x > 280.0 && !s.has("m6.m31.3")) {
			says(s, "m6.m31.3");
		}

		if (s.near("house.door", 6.0)) {
			waits(s);
			says(s, "m6.m31.4");
		}
	}

	/** Once, and only if he stands near enough to be heard. */
	private static void says(VoyageSession s, String key) {
		Actor droid = s.actor("m31");

		if (!s.has(key) && droid != null && s.on(droid.place) && s.pos().distanceTo(droid.pos()) < 14.0 && !s.talking()) {
			s.set(key);
			s.bark("m31", key);
		}
	}

	/** He waits outside, beside the door. */
	private static void waits(VoyageSession s) {
		Where beside = Where.of("house.door").plus(2.2, 0.0, -1.6);
		Companions.stay(s, "m31", Where.map(beside.at().x, 84.0, beside.at().z, 160.0F));
		Companions.fights(s, "m31", false);
	}

	private static void sefa(VoyageSession s) {
		s.cast("sefa", Where.of("oldquay.gate").plus(1.9, 0.0, -1.2).facing(150.0F)).act("").hold("book");
	}

	/** The wheels lie in the drawer; whoever puts them back hears it to the end. */
	private static void box(VoyageSession s) {
		if (!s.has("m6.box.looked")) {
			s.spot("m6.box", MUSICBOX.at()).text("m6.box").radius(0.8F).reach(3.2F).then(x -> {
				x.set("m6.box.looked");
				x.unspot("m6.box");
				x.sound("voyage.cloth_flap", MUSICBOX.at(), 0.4F, 1.7F);
				x.bark("me", "m6.box.look");
				x.after(12, () -> box(x));
			});
			return;
		}

		s.spot("m6.box", MUSICBOX.at()).text("m6.wheels").radius(0.8F).reach(3.2F).then(x -> {
			Games.open(x, "gears", "m6.box", 2, y -> {
				y.set("tmp.plays");
				y.unspot("m6.box");
				y.after(20, () -> y.sound("voyage.musicbox", MUSICBOX.at(), 1.6F, 1.0F));
				y.after(60, () -> y.bark("me", "m6.box.done"));
				y.after(210, () -> y.next("m6", "box"));
			});
		});
	}

	/** Late. Everybody is still up, and nobody would say why. */
	private static void home(VoyageSession s) {
		House.now(s);
		Lamp.late(s);
		// (On the bank, her feet on the street.)
		s.cast("sefa", Where.map(290.15, 83.87, 322.5, 100.0F)).pose(Actor.Pose.SIT).act("").hold("book");
		Actor box = s.cast("m6.box", "prop:crate_small:1", Where.map(314.6, 80.0, 229.0, 70.0F));
		box.attentive = false;
		box.talks = false;
		s.cast("dax", Where.map(314.6, 79.96, 229.0, 70.0F)).pose(Actor.Pose.SIT).act("tinker");
		Sleepers.sleeps(s, "elin", "falcon:bunk.north");
		Supper.late(s);
		s.spot("m6.plate", Supper.seat().plus(0.0, 0.5, -1.2)).text("m6.look").radius(0.7F).then(x -> {
			x.unspot("m6.plate");
			x.bark("me", "m6.late.plate");
		});
		s.spot("m6.bed", Where.of("falcon:bunk").plus(-1.6, 0.9, 0.0)).text("m6.bed").radius(1.0F).hold(10).then(x -> {
			x.unspot("m6.bed");
			// (Black until the card of the next morning is there.)
			x.fade(24, 90, 10, "");
			x.after(40, () -> x.next("m6", "home"));
		});
	}

	public static List<Film> films() {
		return Films6.all();
	}
}
