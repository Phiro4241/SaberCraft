package com.phiro.sabercraft.voyage.quest.m1;

import java.util.List;
import java.util.Map;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Show;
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

	/** The droid stands beside the stage: from there he sees everything, and nobody has to go round him who wants to the door. */
	private static final Where DROID = Where.map(290.3, 84.0, 283.5, 70.0F);
	/** In front of the stage, when it is he who knows the tune. */
	private static final Where TUNE = Where.map(289.95, 84.0, 282.3, 90.0F);
	/** Where the die lies on the corner table. */
	private static final Where DIE = Where.map(298.5, 84.77, 285.42, -60.0F);
	/** Who goes when it has gone quiet, one after another. */
	private static final List<String> LEAVE = List.of("m1.guest.town.cantina.booth.seat", "bo", "m1.guest.town.cantina.booth1b.seat", "pip", "hesk", "m1.guest.town.cantina.stool1.seat", "rorrak",
			"m1.guest.town.cantina.booth3b.seat", "m1.guest.town.cantina.table1.seat");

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
		s.cast("m1.plates", "prop:plates:0", Where.map(298.02, 84.77, 285.08, 0.0F));
		s.cast("m1.meal", "prop:meal:0", Where.map(297.92, 84.77, 285.38, -90.0F));
		s.cast("m1.glasses", "prop:two_glasses", Where.map(303.1, 84.77, 283.3, 0.0F));
		s.cast("m1.receiver", "prop:spy_receiver", Where.map(288.33, 90.42, 281.25, 90.0F));
		s.cast("m1.supper", "prop:meal:0", Where.map(288.38, 90.42, 280.8, 90.0F));
		s.cast("pip", Where.map(290.25, 84.0, 280.3, -60.0F)).act("talk").hold("shell");
		s.cast("r2v7", DROID);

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
				.empty()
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
						s.cast("m1.die", "prop:found_die:" + Math.max(1, s.count("tmp.die")), DIE);
						s.spot("m1.dice", DIE.at().add(0.0, 0.1, 0.0)).text("m1.dice").radius(0.7F).hold(8).then(x -> x.talk("m1.dice"));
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
				.empty()
				.hour(LATE, true)
				.tide(1.0F)
				.music("none")
				.enter(s -> {
					guests(s);
					s.film("m1.tone", VoyageSession::next);
				});

		quest.stage("after")
				.at("town.cantina.in")
				.goal(s -> s.has("m1.key") ? Where.of("town.cantina.room").at() : s.actor("marl") == null ? Where.of("town.cantina.marl").at() : s.actor("marl").pos())
				.held()
				.empty()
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
				.empty()
				.hour(23.0, true)
				.tide(1.0F)
				.music("none")
				.enter(Evening::room);
	}

	private static void emptied(VoyageSession s) {
		Harbour.docked(s);
		// (At the old man's table.)
		s.cast("marl", Where.map(291.2, 84.0, 282.85, 180.0F)).act("wipe").hold("rag");
		s.cast("dax", "town.cantina.stool3.seat").pose(Actor.Pose.SIT).act("think");
		s.cast("caro", "town.cantina.stage").pose(Actor.Pose.GROUND).act("mend").hold("lute");
		s.cast("mira", Where.of("town.cantina.table2.seat")).pose(Actor.Pose.SIT).act("write").hold("datapad");
		// (At the bar beside him. By the anchor she stood right at the foot of the stair everybody has to go up.)
		s.cast("kestrel", "town.cantina.stool2.seat").pose(Actor.Pose.SIT).act("type").hold("datapad");
		s.cast("r2v7", DROID);
		s.cast("m1.plates", "prop:plates:0", Where.map(298.02, 84.77, 285.08, 0.0F));
		s.dismiss("m1.meal");
		s.dismiss("m1.receiver");
		s.dismiss("m1.supper");

		if (s.has("ch1.opt.prisoner")) {
			s.cast("tamsin", "town.cantina.stool4.seat").pose(Actor.Pose.SIT).act("crossed");
		}

		s.dismiss("oswin");

		// The others go, one after another, as people do who do not want to be the first. (Who comes back later finds them gone.)
		for (int i = 0; i < LEAVE.size(); i++) {
			String key = LEAVE.get(i);
			Actor actor = s.actor(key);

			if (actor == null) {
				continue;
			}

			if (s.restored()) {
				s.dismiss(key);
				continue;
			}

			actor.act("").hold("");
			s.after(20 + i * 42 + s.random.nextInt(14), () -> leaves(s, key));
		}
	}

	/** Gets up and goes: out of the door, or up to bed. */
	private static void leaves(VoyageSession s, String key) {
		Actor actor = s.actor(key);

		if (actor == null || !actor.quest.equals("m1") || !s.at("m1.after")) {
			return;
		}

		if (key.equals("pip")) {
			s.dismiss(key);
			return;
		}

		s.sound("voyage.chair_scrape", actor.pos(), 0.5F, 0.9F + s.random.nextFloat() * 0.25F);
		// (Out of the door and on, to one side or the other.)
		int i = LEAVE.indexOf(key);
		Where on = i % 2 == 0 ? Where.map(307.5 - i * 0.3, 86.0, 270.8 + i % 3 * 0.5, -90.0F) : Where.map(283.2 + i * 0.3, 86.0, 270.6 + i % 3 * 0.5, 90.0F);
		s.walk(actor, on, 1.15 + s.random.nextFloat() * 0.35, () -> s.dismiss(key));
	}

	private static void room(VoyageSession s) {
		Harbour.docked(s);
		LEAVE.forEach(s::dismiss);
		s.spot("m1.window", Where.map(295.5, 91.9, 290.7, 0.0F).at()).text("m1.window").hold(10).then(x -> {
			x.unspot("m1.window");
			x.set("m1.window");
			Finds.say(x, "m1.thought.window");
		});
		s.spot("m1.pillow", Where.of("town.cantina.room.bed").at().add(0.0, 0.35, -0.75)).text("m1.pillow").hold(10).then(x -> {
			x.unspot("m1.pillow");
			x.set("m1.shell.lent");
			x.sound("voyage.lullaby_hum");
			Finds.say(x, "m1.thought.pillow");
		});
		s.spot("m1.bed", Where.of("town.cantina.room.bed").at().add(0.0, 0.3, 0.5)).text("m1.bed").radius(0.9F).hold(24).then(x -> {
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
		s.cast("m1.die", "prop:found_die:" + die, DIE);

		for (int i = 1; i <= 6; i++) {
			s.set("tmp.die." + i, i == die);
		}
	}

	// --- Films ---------------------------------------------------------------------------------------------------

	public static List<Film> films() {
		Film tone = Film.of("m1.tone")
				.stand(s -> Where.map(289.7, 84.0, 281.3, 70.0F))
				.end(s -> Where.map(289.7, 84.0, 281.3, -75.0F))
				.music("none")
				// Five notes, quietly.
				.shot(120, Point.at(293.4, 86.3, 279.2), Point.at(288.2, 85.4, 281.5), Point.at(292.7, 86.0, 279.9), Point.at(288.1, 85.5, 281.4))
				.fadeIn(6)
				.at(0, s -> {
					guests(s);
					s.actor("caro").act("listen");

					if (!s.has("m1.hummed")) {
						s.cast("r2v7", TUNE);
					}
				})
				.show(16, s -> s.sound(s.has("m1.hummed") ? "voyage.lullaby_hum" : "voyage.tone_near", null, 1.0F, 1.0F))
				.at(74, s -> s.actor("caro").act("play"))
				.show(78, s -> s.sound("voyage.musicbox", null, 0.8F, 0.9F))
				// One after another they stop.
				.shot(60, Point.at(296.6, 85.7, 279.7), Point.at(298.7, 85.5, 280.9), Point.at(296.75, 85.7, 279.8), Point.at(298.7, 85.5, 280.9))
				.fov(0.85)
				.at(14, s -> s.actor("marl").act(""))
				.shot(56, Point.at(302.1, 85.3, 279.4), Point.mark("town.cantina.table3.seat", 0.0, 1.0, 0.0), Point.at(302.2, 85.3, 279.3), Point.mark("town.cantina.table3.seat", 0.0, 1.0, 0.0))
				.fov(0.85)
				.at(10, s -> s.actor("bo").act("").hold(""))
				// The string.
				.shot(70, Point.from("town.cantina.stage", 1.0, 1.35, 1.9), Point.from("town.cantina.stage", 0.0, 1.1, 0.0), Point.from("town.cantina.stage", 0.8, 1.3, 1.7), Point.from("town.cantina.stage", 0.0, 1.1, 0.0))
				.fov(0.8).without()
				.show(24, s -> s.sound("voyage.string_snap", null, 1.0F, 1.0F))
				.at(24, s -> s.actor("caro").act(Show.MARK + "stringsnap"))
				// Nobody speaks. A chair.
				.shot(110, Point.at(299.4, 88.9, 279.0), Point.at(291.6, 84.6, 282.0), Point.at(298.8, 88.5, 279.3), Point.at(291.8, 84.7, 282.0))
				.at(0, s -> {
					for (Actor actor : List.copyOf(s.actors())) {
						if (actor.quest.equals("m1") && actor.place.equals(Where.PLANET) && actor.distance(Where.of("town.cantina.bar").at()) < 16.0 && !actor.key.equals("caro")) {
							actor.act("");
						}
					}
				})
				.show(50, s -> s.sound("voyage.chair_scrape", null, 0.9F, 1.0F))
				.at(54, s -> s.actor("oswin").pose(Actor.Pose.STAND).hold(""))
				.shot(150, Point.at(290.4, 85.6, 281.2), Point.at(292.0, 85.6, 282.6), Point.at(290.55, 85.6, 281.35), Point.at(292.0, 85.6, 282.6))
				.fov(0.85).without()
				// (Up from his stool, which stands behind him.)
				.at(0, s -> s.cast("oswin", Where.of("town.cantina.table4.seat").step(0.0, 0.0, 0.5).facing(118.0F)))
				.say(40, "oswin", "m1.tone.1")
				// He goes. The door.
				.shot(130, Point.at(290.3, 87.6, 275.6), Point.at(292.4, 86.3, 278.8), Point.at(290.2, 87.6, 275.3), Point.at(292.3, 86.4, 278.4))
				.at(0, s -> {
					Actor oswin = s.cast("oswin", Where.map(293.0, 84.0, 281.7, 180.0F));
					s.walk(oswin, Where.of("town.cantina.door"), 1.5, () -> s.dismiss("oswin"));
				})
				.show(104, s -> s.sound("voyage.door_wood", null, 0.9F, 0.8F))
				.fadeOut(14);

		Film red = Film.of("m1.red")
				.stand(s -> Where.of("town.cantina.room.bed"))
				.end("town.cantina.room")
				.music("none")
				// The window, as one sees it before falling asleep.
				.shot(120, Point.at(296.0, 91.7, 288.0), Point.at(295.5, 91.75, 292.0), Point.at(295.5, 91.8, 290.7), Point.at(295.5, 91.8, 292.5))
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
