package com.phiro.sabercraft.voyage.quest.m1;

import java.util.List;
import java.util.Map;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the first mission, last part: the evening in the cantina, until it goes quiet. */
public final class Evening {
	private static final double LATE = 21.0;
	/** Those one may sit down with; three of them make an evening. */
	private static final List<String> TABLE = List.of("m1.eve.bar", "m1.eve.mira", "m1.eve.kestrel", "m1.eve.bo", "m1.eve.pip", "m1.eve.hesk", "m1.eve.tamsin", "m1.eve.rorrak");
	/** The guests without a name: where they sit, what they look like, what they do, what they hold. */
	private static final Map<String, String[]> GUESTS = Map.of(
			"town.cantina.table1.seat", new String[] {"docker:5", "drink", "mug"},
			"town.cantina.booth.seat", new String[] {"woman:3", "talk", "mug"},
			"town.cantina.booth1b.seat", new String[] {"old:2", "laugh", ""},
			"town.cantina.booth3b.seat", new String[] {"fisher:4", "eat", ""},
			"town.cantina.stool1.seat", new String[] {"fisher:9", "drink", "mug"});

	static {
		Hooks.on("m1.dice.begin", s -> {
			int first = 2 + s.random.nextInt(4);
			s.count("tmp.die", first);
			s.count("tmp.die.run", 0);
			show(s, first);
		});
		Hooks.on("m1.dice.high", s -> roll(s, true));
		Hooks.on("m1.dice.low", s -> roll(s, false));
	}

	private Evening() {
	}

	private static int talked(VoyageSession s) {
		return (int) TABLE.stream().filter(s::has).count();
	}

	/** The room as it is that evening. */
	private static void guests(VoyageSession s) {
		Harbour.docked(s);
		s.cast("marl", "town.cantina.marl").act("serve").hold("mug");
		s.cast("dax", "town.cantina.stool3.seat").pose(Actor.Pose.SIT).act("drink").hold("mug");
		s.cast("caro", "town.cantina.stage").act("play").hold("lute");
		s.cast("mira", "town.cantina.table2.seat").pose(Actor.Pose.SIT).act("think");
		s.cast("kestrel", "town.cantina.gallery.seat").pose(Actor.Pose.SIT).act("tinker").hold("tool");
		s.cast("bo", "town.cantina.table3.seat").pose(Actor.Pose.SIT).act("mend").hold("net");
		s.cast("hesk", "town.cantina.booth2.seat").pose(Actor.Pose.SIT).act("read").hold("datapad");
		s.cast("oswin", "town.cantina.table4.seat").pose(Actor.Pose.SIT).act("drink").hold("mug");
		s.cast("rorrak", "town.cantina.booth3.seat").pose(Actor.Pose.SIT).act("eat");
		s.cast("pip", Where.of("town.cantina.stage").step(1.6, -0.3, 2.4)).act("talk").hold("shell");
		s.cast("r2v7", Where.of("town.cantina.in").step(-1.2, 0.0, 0.8));

		if (s.has("ch1.opt.prisoner")) {
			s.cast("tamsin", "town.cantina.stool4.seat").pose(Actor.Pose.SIT).act("drink").hold("mug");
		}

		for (Map.Entry<String, String[]> guest : GUESTS.entrySet()) {
			String[] is = guest.getValue();
			s.cast("m1.guest." + guest.getKey(), is[0], Where.of(guest.getKey())).pose(Actor.Pose.SIT).act(is[1]).hold(is[2]);
		}
	}

	public static void stages(Quest quest) {
		quest.stage("cantina")
				.at("town.cantina.in")
				.goal(s -> talked(s) >= 3 ? Where.of("town.cantina.stage").at() : null)
				.held()
				.hour(LATE, true)
				.tide(1.0F)
				.music("music.voyage_cantina")
				.enter(s -> {
					guests(s);

					if (!s.restored()) {
						s.tp(Where.of("town.cantina.in"));
						s.fade(1, 10, 24, "");
					}

					if (!s.has("tmp.dice")) {
						s.spot("m1.dice", Where.of("town.cantina.booth3b.seat").at().add(-0.8, 1.0, 0.0)).text("m1.dice").radius(0.8F).hold(8).then(x -> x.talk("m1.dice"));
					}
				})
				.tick(s -> {
					if (s.age() == 50 && !s.talking()) {
						s.bark("pip", "m1.eve.pip.tells");
					}

					if (talked(s) >= 3 && !s.has("tmp.song") && !s.talking() && s.every("tmp.caro", 60)) {
						s.set("tmp.song");
						s.bark("caro", "m1.eve.caro.calls");
					}
				})
				.part("table1", s -> talked(s) >= 1)
				.part("table2", s -> talked(s) >= 2)
				.part("table3", s -> talked(s) >= 3)
				.talk("marl", "m1.eve.bar")
				.talk("dax", "m1.eve.bar")
				.talk("mira", "m1.eve.mira")
				.talk("kestrel", "m1.eve.kestrel")
				.talk("bo", "m1.eve.bo")
				.talk("pip", "m1.eve.pip")
				.talk("hesk", "m1.eve.hesk")
				.talk("tamsin", "m1.eve.tamsin")
				.talk("rorrak", "m1.eve.rorrak")
				.talk("oswin", "m1.eve.oswin")
				.talk("r2v7", "m1.eve.r2v7")
				.talk("caro", s -> talked(s) >= 3 ? "m1.eve.song" : "m1.eve.caro")
				.until("m1.song");

		quest.stage("tone")
				.at("town.cantina.in")
				.silent()
				.held()
				.hour(LATE, true)
				.tide(1.0F)
				.music("none")
				.enter(s -> {
					guests(s);
					s.film("m1.tone", VoyageSession::next);
				});

		quest.stage("after")
				.at("town.cantina.in")
				.goal(s -> s.has("m1.key") ? Where.of("town.cantina.room").at() : Where.of("town.cantina.marl").at())
				.held()
				.hour(22.0, true)
				.tide(1.0F)
				.music("none")
				.enter(Evening::emptied)
				.talk("marl", "m1.after.marl")
				.talk("dax", "m1.after.dax")
				.talk("kestrel", "m1.after.kestrel")
				.talk("mira", "m1.after.mira")
				.talk("caro", "m1.after.caro")
				.talk("tamsin", "m1.after.tamsin")
				.part("key", "m1.key")
				.until(s -> s.has("m1.key") && s.near("town.cantina.room", 4.6) && s.pos().y > 89.0);

		quest.stage("room")
				.at("town.cantina.room")
				.goal("town.cantina.room.bed")
				.held()
				.hour(23.0, true)
				.tide(1.0F)
				.music("none")
				.enter(Evening::room);
	}

	private static void emptied(VoyageSession s) {
		Harbour.docked(s);
		s.cast("marl", "town.cantina.bar").act("scrub").hold("mug");
		s.cast("dax", "town.cantina.stool3.seat").pose(Actor.Pose.SIT).act("think");
		s.cast("caro", "town.cantina.stage").pose(Actor.Pose.GROUND).act("mend").hold("lute");
		s.cast("mira", Where.of("town.cantina.table2.seat")).pose(Actor.Pose.SIT).act("write").hold("datapad");
		s.cast("kestrel", Where.of("town.cantina.in").step(1.5, 0.0, 1.0)).act("type").hold("datapad");
		s.cast("r2v7", Where.of("town.cantina.in").step(-1.2, 0.0, 0.8));

		if (s.has("ch1.opt.prisoner")) {
			s.cast("tamsin", "town.cantina.stool4.seat").pose(Actor.Pose.SIT).act("crossed");
		}

		for (String key : List.of("rorrak", "bo", "hesk", "pip", "oswin")) {
			s.dismiss(key);
		}

		GUESTS.keySet().forEach(key -> s.dismiss("m1.guest." + key));
	}

	private static void room(VoyageSession s) {
		Harbour.docked(s);
		s.spot("m1.window", Where.of("town.cantina.room").at().add(0.6, 1.3, 2.6)).text("m1.window").hold(10).then(x -> {
			x.unspot("m1.window");
			x.set("m1.window");
			Finds.say(x, "m1.thought.window");
		});
		s.spot("m1.pillow", Where.of("town.cantina.room.bed").at().add(0.3, 0.7, 0.9)).text("m1.pillow").hold(10).then(x -> {
			x.unspot("m1.pillow");
			x.set("m1.shell.lent");
			x.sound("voyage.lullaby_hum");
			Finds.say(x, "m1.thought.pillow");
		});
		s.spot("m1.bed", Where.of("town.cantina.room.bed").at().add(0.0, 0.7, -0.6)).text("m1.bed").radius(1.0F).hold(24).then(x -> {
			x.unspot("m1.bed");
			x.film("m1.red", VoyageSession::next);
		});
	}

	// --- The game of dice at the corner table ------------------------------------------------------------------------------

	/** Ebb or flood: whether the next die is higher or lower. The script asks, this rolls. */
	private static void roll(VoyageSession s, boolean higher) {
		int now = Math.max(1, s.count("tmp.die"));
		int next = 1 + s.random.nextInt(6);

		while (next == now) {
			next = 1 + s.random.nextInt(6);
		}

		s.count("tmp.die", next);
		show(s, next);
		s.set("tmp.die.won", next > now == higher);
		s.sound("voyage.ui_tick");

		if (next > now == higher) {
			s.add("tmp.die.run", 1);
		}
	}

	private static void show(VoyageSession s, int die) {
		for (int i = 1; i <= 6; i++) {
			s.set("tmp.die." + i, i == die);
		}
	}

	// --- Films ---------------------------------------------------------------------------------------------------

	public static List<Film> films() {
		Film tone = Film.of("m1.tone")
				.stand(s -> Where.of("town.cantina.stage").step(-0.4, -0.3, 2.6).facing(90.0F))
				.end("town.cantina.in")
				.music("none")
				// Five notes, quietly.
				.shot(120, Point.from("town.cantina.stage", -1.9, 1.5, 4.4), Point.from("town.cantina.stage", 0.0, 1.35, 0.6), Point.from("town.cantina.stage", -1.4, 1.45, 3.9), Point.from("town.cantina.stage", 0.0, 1.35, 0.4))
				.fadeIn(6)
				.at(0, s -> {
					guests(s);
					s.actor("caro").act("listen");

					if (!s.has("m1.hummed")) {
						s.cast("r2v7", Where.of("town.cantina.stage").step(1.4, -0.3, 2.6).facing(90.0F));
					}
				})
				.show(16, s -> s.sound(s.has("m1.hummed") ? "voyage.lullaby_hum" : "voyage.tone_near", null, 1.0F, 1.0F))
				.at(74, s -> s.actor("caro").act("play"))
				.show(78, s -> s.sound("voyage.musicbox", null, 0.8F, 0.9F))
				// One after another they stop.
				.shot(60, Point.at(298.3, 85.7, 283.0), Point.mark("town.cantina.marl", 0.0, 1.45, 0.0), Point.at(298.4, 85.7, 282.8), Point.mark("town.cantina.marl", 0.0, 1.45, 0.0))
				.fov(0.85)
				.at(14, s -> s.actor("marl").act(""))
				.shot(56, Point.at(302.1, 85.3, 279.4), Point.mark("town.cantina.table3.seat", 0.0, 1.0, 0.0), Point.at(302.2, 85.3, 279.3), Point.mark("town.cantina.table3.seat", 0.0, 1.0, 0.0))
				.fov(0.85)
				.at(10, s -> s.actor("bo").act("").hold(""))
				// The string.
				.shot(70, Point.from("town.cantina.stage", 1.0, 1.35, 1.9), Point.from("town.cantina.stage", 0.0, 1.1, 0.0), Point.from("town.cantina.stage", 0.8, 1.3, 1.7), Point.from("town.cantina.stage", 0.0, 1.1, 0.0))
				.fov(0.8)
				.show(24, s -> s.sound("voyage.string_snap", null, 1.0F, 1.0F))
				.at(24, s -> s.actor("caro").act("cower"))
				// Nobody speaks. A chair.
				.shot(110, Point.at(299.6, 88.6, 282.6), Point.at(292.4, 85.0, 280.4), Point.at(298.6, 88.0, 282.8), Point.at(292.2, 85.0, 281.6))
				.at(0, s -> {
					for (Actor actor : List.copyOf(s.actors())) {
						if (actor.quest.equals("m1") && actor.place.equals(Where.PLANET) && actor.distance(Where.of("town.cantina.bar").at()) < 16.0 && !actor.key.equals("caro")) {
							actor.act("");
						}
					}
				})
				.show(50, s -> s.sound("voyage.chair_scrape", null, 0.9F, 1.0F))
				.at(54, s -> s.actor("oswin").pose(Actor.Pose.STAND).hold(""))
				.shot(150, Point.from("town.cantina.table4.seat", 0.6, 1.75, 2.3), Point.from("town.cantina.table4.seat", 0.0, 1.55, 0.0), Point.from("town.cantina.table4.seat", 0.4, 1.7, 2.0), Point.from("town.cantina.table4.seat", 0.0, 1.55, 0.0))
				.fov(0.85)
				.at(0, s -> s.cast("oswin", Where.of("town.cantina.table4.seat").step(0.0, 0.0, 0.0).facing(45.0F)))
				.say(40, "oswin", "m1.tone.1")
				// He goes. The door.
				.shot(130, Point.at(295.6, 85.9, 281.6), Point.at(292.2, 86.6, 274.4), Point.at(295.0, 86.0, 280.8), Point.at(292.2, 86.8, 274.0))
				.at(0, s -> {
					Actor oswin = s.cast("oswin", Where.map(292.9, 84.0, 279.6, 180.0F));
					s.walk(oswin, Where.of("town.cantina.door"), 1.5, () -> s.dismiss("oswin"));
				})
				.show(104, s -> s.sound("voyage.door_wood", null, 0.9F, 0.8F))
				.fadeOut(14);

		Film red = Film.of("m1.red")
				.stand(s -> Where.of("town.cantina.room.bed"))
				.end("town.cantina.room")
				.music("none")
				// Asleep.
				.shot(120, Point.at(296.6, 92.6, 287.4), Point.at(293.6, 91.1, 290.0), Point.at(296.0, 92.2, 287.8), Point.at(293.6, 91.1, 290.0))
				.fadeIn(16).without()
				.at(0, s -> {
					s.tideHold(1.0F);
					s.hour(1.0);
				})
				.show(20, s -> s.sound("voyage.breath", null, 0.6F, 1.0F))
				// The fog under the stars, the town behind it dark.
				.shot(150, Point.at(352.0, 92.0, 268.0), Point.at(440.0, 78.0, 214.0), Point.at(386.0, 84.0, 246.0), Point.at(440.0, 79.0, 212.0))
				.free().without()
				.show(4, s -> s.sound("voyage.singer_deep", null, 0.6F, 1.0F))
				.at(0, s -> {
					Actor one = s.cast("jorin", Where.map(438.6, 78.0, 210.2, 100.0F));
					one.hold("ringstaff");
				})
				// Somebody stands out there.
				.shot(130, Point.at(446.6, 80.4, 213.0), Point.at(438.6, 79.4, 210.2), Point.at(444.8, 79.9, 212.4), Point.at(438.6, 79.5, 210.2))
				.without()
				.show(20, s -> s.sound("voyage.hum_wrong", null, 0.8F, 1.0F))
				.shot(120, Point.at(434.2, 79.5, 213.4), Point.at(438.6, 79.3, 210.2), Point.at(434.8, 79.6, 213.2), Point.at(438.6, 79.3, 210.2))
				.without()
				.at(34, s -> s.actor("jorin").hold("ringsaber").act("ready"))
				.show(34, s -> s.sound("saber.ignite", null, 0.9F, 0.75F))
				.at(92, s -> s.actor("jorin").hold("ringstaff").act(""))
				.show(92, s -> s.sound("saber.retract", null, 0.9F, 0.75F))
				.shot(90, Point.at(352.0, 90.0, 262.0), Point.at(438.6, 79.0, 210.2))
				.free().without()
				.at(0, s -> s.dismiss("jorin"))
				.fadeOut(40);
		return List.of(tone, red);
	}
}
