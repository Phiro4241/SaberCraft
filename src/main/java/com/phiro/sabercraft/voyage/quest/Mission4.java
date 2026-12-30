package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Help;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Route;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.m4.Cells;
import com.phiro.sabercraft.voyage.quest.m4.Films4;
import com.phiro.sabercraft.voyage.quest.m4.Garrison;
import com.phiro.sabercraft.voyage.quest.m4.Home;
import com.phiro.sabercraft.voyage.quest.m4.Watch;
import com.phiro.sabercraft.voyage.quest.m4.Ways;
import com.phiro.sabercraft.voyage.quest.m4.Yard;

/**
 * Phase 34: the fourth mission. Watch first, then in by one of three ways (stages {@code lift},
 * {@code cliff}, {@code walk}), which meet again below the yard; out by the gate, with or without
 * the one who holds it ({@code left}, {@code saved}).
 */
public final class Mission4 {
	public static final String ID = "m4";
	private static final double DUSK = 18.5;
	private static final double DARK = 20.4;

	/** Out of the stair's door, where the yard begins. */
	private static final Vec3 YARD = new Vec3(418.5, 106.0, 104.0);

	private Mission4() {
	}

	public static Quest quest() {
		Cells.init();
		Yard.init();
		Home.init();
		Hooks.on("m4.bound", s -> Ways.bound(s));
		Hooks.on("m4.guns", Ways::guns);
		Hooks.on("m4.gate.open", s -> {
			Ways.lets(s);
			s.showNow("fort.gate.open", true);
			s.sound("voyage.door_heavy", Where.of("fort.gate").at(), 2.0F, 0.7F);
		});
		Hooks.on("m4.blanket", s -> s.asQuest("m4", () -> {
			Actor kestrel = s.actor("kestrel");

			if (kestrel != null) {
				kestrel.hold("blanket");
				s.walk(kestrel, Where.falcon(7.35, 7.0, 22.75, 90.0F), 1.7, null);
			}
		}));
		Hooks.on("m4.tucks", s -> s.asQuest("m4", () -> s.after(16, () -> {
			Sleepers.cover(s, "elin");
			Actor kestrel = s.actor("kestrel");

			if (kestrel != null) {
				kestrel.hold("");
			}
		})));
		Hooks.on("m4.coffee", s -> s.walk("g.coffee", "fort.vaults", 1.7, () -> s.dismiss("g.coffee")));
		Hooks.on("m4.saber", s -> {
			s.unset("tmp.unarmed");
			s.unset("tmp.bound");
			s.sound("voyage.ui_item");
		});
		Hooks.on("m4.parted", s -> s.walk("hale", "fort.cells.stair", 1.9, () -> s.dismiss("hale")));
		Quest quest = Quest.main(4, ID).tidy().reward(s -> {
			s.give(120);
			s.resonance(3);
		});

		// When one is ready.
		quest.stage("ready")
				.goal("fort.lookout")
				.talk("juna", s -> s.has("m4.tip.juna") ? null : "m4.tip.juna")
				.talk("marl", s -> s.has("m4.tip.marl") ? null : "m4.tip.marl")
				.talk("denn", s -> s.has("m4.tip.denn") ? null : "m4.tip.denn")
				.enter(s -> {
					if (s.every("m4.told", 100000) && !s.has("m4.ready.told")) {
						s.set("m4.ready.told");
						s.after(120, () -> s.radio("kestrel", "m4.ready.1"));
						s.after(250, () -> s.radio("kestrel", "m4.ready.2"));
					}
				})
				.until(s -> s.near("fort.lookout", 30.0) && s.pos().y > 116.0 || s.near("fort.lookout", 9.0));

		quest.stage("arrive")
				.at("fort.lookout")
				.silent().held()
				.hour(DUSK, true).weather(0.2F)
				.enter(s -> {
					Vehicles.off(s);
					Garrison.outside(s);
					hale(s);
					Fights.truce(s, 2000);
					s.film("m4.arrive", VoyageSession::next);
				});

		quest.stage("watch")
				.at(s -> Where.map(369.8, 135.0, 84.0, -50.0F))
				.held()
				.hour(DUSK, true).weather(0.2F)
				.music("music.voyage_fort")
				.goal(s -> Watch.PLACE.at())
				.words(Watch::words)
				.enter(s -> {
					Watch.begin(s);
					hale(s);
				})
				.use("m4.glass", Watch::take)
				.part("ways", Watch::ways)
				.part("weak", Watch::weak)
				.tick(Watch::tick)
				.leave(Watch::over)
				.until(Watch::enough);

		quest.stage("plan")
				.at(s -> Watch.PLACE)
				.held()
				.hour(DUSK, true).weather(0.2F)
				.music("music.voyage_fort")
				.goal("@hale")
				.enter(s -> {
					Garrison.outside(s);
					hale(s);

					if (!s.restored()) {
						s.after(20, () -> s.talk("m4.plan", "hale"));
					}
				})
				.talk("hale", "m4.plan")
				.tick(s -> Fights.truce(s, 60))
				.until("m4.planned");

		quest.stage("out")
				.at(s -> Watch.PLACE)
				.held()
				.hour(19.0, true).weather(0.3F)
				.music("music.voyage_fort")
				.goal(Ways::nearest)
				.words(s -> s.has("m4.crane.ready") ? "crate" : "pick")
				.enter(s -> {
					Garrison.outside(s);
					Ways.droids(s);
					Actor hale = s.cast("hale", "fort.road").act("crossed");
					hale.hold("");

					if (!s.restored()) {
						s.hint("hint.m4.call");
					}
				})
				.talk("m31", s -> s.has("m4.crane.ready") ? null : "m4.crane")
				.talk("r2v7", s -> s.has("m4.crane.ready") ? null : "m4.crane")
				.talk("hale", s -> s.has("m4.bound") ? null : "m4.walk")
				.use("m4.crate", s -> s.go(ID, "lift"))
				.part("crane", s -> s.has("m4.way.crane"), s -> !s.has("m4.crane.ready"))
				.part("cliff", s -> s.has("m4.way.cliff"), s -> !s.has("m4.crane.ready"))
				.part("gate", s -> s.has("m4.way.walk"), s -> !s.has("m4.crane.ready"))
				.tick(s -> {
					if (s.has("m4.crane.ready")) {
						Help.on(s, "crate", 700, "kestrel", "m4.help.crate");
					} else {
						Help.on(s, "out", 900, "kestrel", "m4.help.out.1", "m4.help.out.2");
					}

					if (s.has("m4.crane.ready") && s.spot("m4.crate") == null) {
						s.spot("m4.crate", Where.of("fort.crate").at().add(0.0, 0.9, 0.0)).radius(1.5F);
					}

					if (s.has("m4.bound") && !s.talking()) {
						s.go(ID, "walk");
					} else if (s.near("fort.cliff", 6.0) || s.zone("in.fort.").startsWith("in.fort.drain")) {
						s.go(ID, "cliff");
					} else if (Ways.within(s)) {
						s.set("m4.way.cliff");
						s.go(ID, "inside");
					}
				})
				.until(s -> false);

		quest.stage("lift")
				.at("fort.crate")
				.held()
				.hour(19.2, true).weather(0.3F)
				.music("music.voyage_fort")
				.enter(s -> {
					Garrison.outside(s);
					Ways.droids(s);
					Ways.lift(s);
				})
				.tick(Ways::lifting)
				.until(s -> false);

		quest.stage("cliff")
				.brief("pipe", "climb")
				.at("fort.cliff")
				.held()
				.hour(19.2, true).weather(0.3F)
				.music("music.voyage_fort")
				.goal(Ways::along)
				.words(Ways::words)
				.enter(s -> {
					Garrison.outside(s);
					Ways.path(s);
				})
				.use("m4.grate", Ways::grate)
				.part("grate", s -> false, s -> Ways.words(s).equals("cave"))
				.part("roof", s -> false, s -> Ways.words(s).equals("cave"))
				.tick(Ways::onPath)
				.until(s -> false);

		quest.stage("walk")
				.at("fort.road")
				.held()
				.hour(19.2, true).weather(0.3F)
				.music("music.voyage_fort")
				.goal("@hale")
				.enter(s -> {
					Garrison.outside(s);
					Ways.bound(s);
					Actor hale = s.cast("hale", Where.of("fort.road").step(-1.2, 0.0, 0.8));
					s.after(30, () -> s.walk(hale, Where.map(375.0, 106.0, 113.7, -90.0F), 1.5, () -> s.set("tmp.there")));
					Ways.stops(s);
					s.after(60, () -> s.bark("hale", "m4.side.1"));
					s.after(190, () -> s.bark("hale", "m4.side.2"));
				})
				.tick(s -> {
					Ways.beside(s);

					if (s.has("tmp.there") && !s.has("tmp.asked") && s.near(s.actor("hale").pos(), 5.0)) {
						s.set("tmp.asked");
						s.music("music.voyage_omen");
						Ways.asks(s);
						s.talk("m4.sergeant", () -> s.after(24, () -> s.go(ID, "meet")), "hale", "g.gate.2");
					}
				})
				.until(s -> false);

		quest.stage("meet")
				.at("fort.gate")
				.held()
				.hour(19.3, true).weather(0.3F)
				.music("music.voyage_omen")
				.goal("@hale")
				.enter(s -> {
					s.showNow("fort.gate.open", true);
					Garrison.outside(s);
					Garrison.yard(s);
					Ways.bound(s);
					Actor hale = s.stays("hale", Where.map(380.6, 106.0, 113.4, -90.0F), 9.0);
					Actor stroud = s.cast("stroud", "fort.yard.boss");
					stroud.act("ease");
					s.walk(hale, Where.map(404.2, 106.0, 114.0, -120.0F), 1.6, () -> s.set("tmp.there"));
					s.after(150, () -> s.walk(stroud, Where.map(406.4, 106.0, 112.4, 90.0F), 1.7, () -> s.set("tmp.came")));
				})
				.tick(s -> {
					Ways.beside(s);

					if (s.has("tmp.there") && s.has("tmp.came") && !s.has("tmp.asked") && s.near(s.actor("hale").pos(), 5.0)) {
						s.set("tmp.asked");
						s.talk("m4.meet", () -> s.go(ID, "down"), "stroud", "hale");
					}
				})
				.until(s -> false);

		quest.stage("down")
				.at(s -> Where.map(402.2, 106.0, 112.8, -80.0F))
				.held()
				.hour(19.3, true).weather(0.3F)
				.music("music.voyage_fort")
				.goal("@hale")
				.enter(s -> {
					Garrison.yard(s);
					Ways.bound(s);
					s.cast("g.coffee", "storm:7", Where.of("fort.cells")).act("ready");
					Actor hale = s.stays("hale", Where.map(404.2, 106.0, 114.0, -90.0F), 6.0);
					s.walk(hale, Where.map(420.8, 99.0, 111.6, 90.0F), 1.8, () -> s.set("tmp.there"));
					Actor stroud = s.stays("stroud", Where.map(406.4, 106.0, 112.4, 90.0F), 6.0);
					s.walk("stroud", "fort.patrol.a.1", 1.2, () -> s.walk(stroud, Where.of("fort.patrol.a.2"), 1.2, null));
				})
				.tick(s -> {
					Ways.beside(s);

					if (s.has("tmp.there") && !s.has("tmp.asked") && s.near(s.actor("hale").pos(), 4.5)) {
						s.set("tmp.asked");
						s.set("m4.way.walk");
						s.talk("m4.down", () -> s.go(ID, "cells"), "hale", "g.coffee");
					}
				})
				.until(s -> false);

		// The ways meet again: through the house and the vaults to the cells.
		quest.stage("inside")
				.at(s -> Where.of(s.has("m4.way.crane") ? "fort.crate.in" : s.has("m4.way.roof") ? "fort.roofs.1" : "fort.grate.in"))
				.held()
				.hour(19.5, true).weather(0.3F)
				.music("music.voyage_fort")
				.goal(Ways::toCells)
				.enter(s -> {
					Garrison.yard(s);
					Garrison.under(s, true);
					Garrison.house(s);
					Cells.people(s);
					Cells.elinIn(s);
					Cells.corners(s);
				})
				.use("m4.stew", Cells::stew).use("m4.log", Cells::log).use("m4.lists", Cells::lists).use("m4.lists.burn", Cells::burn)
				.use("m4.pebbles", Cells::pebbles).use("m4.power", Cells::power).use("m4.shed", Cells::shed)
				.use("m4.code", s -> s.talk("m4.code"))
				// (Only what was seen from the wreck: none of it has to be done.)
				.words(s -> List.of("power", "mess", "shed", "captain").stream().anyMatch(id -> Watch.knows(s, id)) ? "more" : "only")
				.part("power", s -> s.has("m4.power"), s -> Watch.knows(s, "power"))
				.part("mess", s -> s.has("m4.stew"), s -> Watch.knows(s, "mess"))
				.part("shed", s -> s.has("m4.shed"), s -> Watch.knows(s, "shed"))
				.part("captain", s -> s.has("m4.log"), s -> Watch.knows(s, "captain"))
				.tick(s -> {
					Garrison.answer(s);
					chatter(s);

					if (s.pos().y > 104.5) {
						Help.on(s, "house", 1500, "kestrel", "m4.help.house.1", "m4.help.house.2");
					} else {
						Help.on(s, "vaults", 1100, "kestrel", "m4.help.vaults");
					}
				})
				.until(s -> s.zone("in.fort.").startsWith("in.fort.cells"));

		quest.stage("cells")
				.at(s -> Where.of(s.has("m4.way.walk") ? "fort.cells" : "fort.cell.1.door"))
				.held()
				.hour(19.6, true).weather(0.3F)
				.music("music.voyage_fort")
				.goal(s -> Route.to(s, Where.of(s.has("m4.code") ? "fort.elin.door" : "fort.switch.cells").at()))
				.enter(s -> {
					Garrison.yard(s);
					Garrison.under(s, !s.has("m4.way.walk"));
					Garrison.house(s);
					Cells.people(s);
					Cells.elinIn(s);
					Cells.corners(s);

					if (!s.has("m4.elin.trust")) {
						s.spot("m4.elin.door", Where.of("fort.elin.door").at().add(0.5, 1.2, 0.0)).radius(0.9F);
					} else {
						s.spot("m4.elin.open", Where.of("fort.elin.door").at().add(0.5, 1.2, 0.0)).radius(0.9F);
					}
				})
				.use("m4.stew", Cells::stew).use("m4.log", Cells::log).use("m4.lists", Cells::lists).use("m4.lists.burn", Cells::burn)
				.use("m4.pebbles", Cells::pebbles).use("m4.power", Cells::power).use("m4.shed", Cells::shed)
				.use("m4.code", s -> s.talk("m4.code"))
				.use("m4.elin.door", s -> {
					if (!s.has("m4.code")) {
						s.hint("hint.m4.locked");
					} else {
						s.music("music.voyage_elin");
						s.talk("m4.door", () -> {
							if (s.has("m4.elin.trust")) {
								s.unspot("m4.elin.door");
								s.spot("m4.elin.open", Where.of("fort.elin.door").at().add(0.5, 1.2, 0.0)).radius(0.9F);
							}
						}, "elin");
					}
				})
				.use("m4.elin.open", s -> {
					s.unspot("m4.elin.open");
					Fights.calmAll(s);
					s.film("m4.elin", after -> after.talk("m4.elin", "elin"));
				})
				.talk("elin", s -> s.has("w.fort.elin.open") && !s.has("m4.elin.goes") ? "m4.elin" : null)
				.part("code", "m4.code")
				.part("elin", "m4.elin.goes")
				.part("others", Cells::empty, s -> s.has("m4.code"))
				.tick(s -> {
					Garrison.answer(s);

					if (!s.has("m4.code")) {
						Help.on(s, "code", 700, "kestrel", "m4.help.code.1", "m4.help.code.2");
					} else if (!s.has("m4.elin.trust")) {
						Help.on(s, "door" + s.count("c2.prisoners"), 900, "kestrel", "m4.help.door");
					} else {
						Help.on(s, "open", 500, "kestrel", "m4.help.open");
					}
				})
				.until("m4.elin.goes");

		quest.stage("up")
				.at("fort.elin.door")
				.held()
				.hour(19.8, true).weather(0.3F)
				.music("music.voyage_fort")
				.goal(s -> Route.to(s, YARD))
				.enter(s -> {
					Garrison.yard(s);
					Garrison.under(s, true);
					Cells.people(s);
					Cells.corners(s);
					s.show("fort.elin.open", true);
					Cells.elinGoes(s);
				})
				.use("m4.stew", Cells::stew).use("m4.log", Cells::log).use("m4.lists", Cells::lists).use("m4.lists.burn", Cells::burn)
				.use("m4.pebbles", Cells::pebbles).use("m4.power", Cells::power).use("m4.shed", Cells::shed)
				.tick(s -> {
					Cells.hears(s);
					Help.on(s, "up", 1100, "kestrel", "m4.help.up");

					if (s.pos().y > 102.5 && s.every("m4.steps", 100000)) {
						s.bark("elin", "m4.up.1");
					} else if (s.pos().y < 100.0 && s.age() > 110 && Garrison.heard(s, 12.0) == null && s.every("m4.still", 100000)) {
						s.bark("elin", "m4.up.2");
					}
				})
				.until(s -> s.pos().y > 105.6 && s.near("fort.cells.stair", 9.0) && s.pos().x < 421.6 || s.pos().y > 105.6 && !s.near("fort.cells.stair", 9.0));

		quest.stage("stroud")
				.at(s -> Yard.STAIR)
				.held().armed()
				.hour(DARK, true).weather(0.3F)
				.music("music.voyage_omen")
				.goal("@stroud")
				.enter(s -> {
					if (s.has("m4.stroud.talked")) {
						Yard.shut(s);
						Garrison.gone(s);
						Yard.alarm(s);
						Yard.behindGlass(s);
						Yard.fight(s, 1);
					} else {
						// (Who stands where in it is seen to behind the black: nobody vanishes before one's eyes.)
						s.film("m4.alarm", after -> {
							Yard.alarm(after);
							after.talk("m4.stroud", () -> Yard.fight(after, 1), "stroud", "elin");
						});
					}
				})
				.tick(Yard::fighting)
				.until(s -> false);

		quest.stage("stroud2")
				.at(s -> Where.map(412.0, 106.0, 111.0, 80.0F))
				.held().armed()
				.hour(DARK, true).weather(0.3F)
				.music("music.voyage_omen")
				.goal("@stroud")
				.enter(s -> {
					Yard.shut(s);
					Yard.alarm(s);
					Yard.behindGlass(s);
					Yard.fight(s, 2);
				})
				.tick(Yard::fighting)
				.until(s -> false);

		quest.stage("after")
				.at(s -> Where.map(405.4, 106.0, 112.4, -90.0F))
				.held()
				.hour(DARK, true).weather(0.3F)
				.music("none")
				.goal("@stroud")
				.enter(s -> {
					Yard.alarm(s);
					Yard.behindGlass(s);
					Yard.retreat(s);
					Yard.kneels(s);
				})
				.talk("stroud", "m4.after")
				.tick(Yard::turns)
				.until("m4.after");

		quest.stage("gate")
				.at(s -> Where.map(399.4, 106.0, 112.4, 90.0F))
				.held().armed()
				.hour(DARK, true).weather(0.3F)
				.music("music.voyage_fight_1")
				.goal(Yard::where)
				.words(s -> !s.has("tmp.up") ? "choose" : s.has("tmp.asked") ? "lever" : "guards")
				.part("go", s -> false, s -> !s.has("tmp.up"))
				.part("hale", s -> false, s -> !s.has("tmp.up"))
				.enter(Yard::gate)
				.use("m4.lever", Yard::lever)
				.tick(Yard::holding)
				.until(s -> false);

		quest.stage("left")
				.at("fort.gate")
				.silent().held()
				.hour(DARK, true).weather(0.3F)
				.enter(s -> {
					// (He is alone up there, the men are to be heard before his door.)
					Garrison.gone(s);
					s.film("m4.left", after -> after.go(ID, "ride"));
				});

		quest.stage("saved")
				.at("fort.gate")
				.silent().held()
				.hour(DARK, true).weather(0.3F)
				.enter(s -> s.film("m4.saved", after -> after.go(ID, "run")));

		quest.stage("run")
				.at(s -> Where.map(378.2, 106.0, 113.0, 60.0F))
				.held().armed()
				.hour(DARK, true).weather(0.3F)
				.music("music.voyage_fight_2")
				.goal(s -> Home.road().at())
				.enter(Home::run)
				.tick(s -> {
					Home.running(s);

					// (He limps: they wait for him.)
					if (s.near(Home.road().at(), 6.0) && !s.has("tmp.asked") && (s.actor("hale").distance(s.pos()) < 6.0 || s.add("tmp.m4.waits", 1) > 200)) {
						s.set("tmp.asked");
						Fights.calmAll(s);
						Fights.truce(s, 2000);
						s.talk("m4.kestrel.takes", () -> s.after(50, () -> {
							s.fade(12, 8, 14, "");
							s.after(13, () -> s.go(ID, "ride"));
						}), "kestrel", "hale", "elin");
					}
				})
				.until(s -> false);

		quest.stage("ride")
				.at(s -> Home.road())
				.held()
				.hour(21.5, true).weather(0.2F)
				.music("music.voyage_elin")
				.goal(Home::next)
				.enter(Home::ride)
				.tick(Home::riding)
				.leave(s -> Vehicles.with(s, null))
				.until(s -> false);

		quest.stage("halt")
				.at(s -> Home.edge())
				.held()
				.hour(22.2, true).weather(0.0F)
				.enter(s -> {
					ruined(s);
					Home.sit(s);
					s.after(60, () -> s.talk("m4.halt", "elin"));
				})
				.talk("elin", "m4.halt")
				.tick(s -> {
					if (s.has("m4.halted") && !s.talking() && !s.has("tmp.home")) {
						// (A moment longer; then somebody carries somebody home.)
						s.set("tmp.home");
						s.after(24, () -> s.fade(26, 34, 26, ""));
						s.after(54, s::next);
					}
				});

		quest.stage("home")
				.at("falcon:hold")
				.held()
				.hour(23.2, true).weather(0.0F)
				.music("music.voyage_elin")
				.goal("@dax")
				.enter(s -> {
					ruined(s);

					if (!s.restored()) {
						s.tp(Where.of("falcon:hold"));
					}

					s.cast("elin", Where.of("falcon:hold").step(-0.8, 0.0, 0.2));
					s.cast("dax", "falcon:hold.table");
					s.after(44, () -> s.talk("m4.dax", () -> s.after(20, () -> s.film("m4.sleep", VoyageSession::next)), "dax", "elin"));
				});

		quest.stage("night")
				.at("falcon:quarters")
				.held()
				.hour(23.4, true).weather(0.0F)
				.music("music.voyage_elin")
				.goal("@kestrel")
				.enter(s -> {
					ruined(s);
					s.cast("elin", "falcon:bunk.north").pose(Actor.Pose.LIE).act("sleep");

					if (s.has("m4.home")) {
						Sleepers.cover(s, "elin");
					}
					s.cast("kestrel", "falcon:quarters.table").act("crossed");
					s.dismiss("dax");
				})
				.talk("kestrel", "m4.home")
				.until("m4.home");

		return quest;
	}

	/** On the wreck above the fort, a field glass at his eyes. */
	private static Actor hale(VoyageSession s) {
		// (A step back from the edge: his front foot is a third of a block before him.)
		Actor hale = s.cast("hale", Where.map(372.3, 135.0, 83.9, -50.0F));
		hale.pose = Actor.Pose.KNEEL;
		hale.act("lookout").hold("binoculars");
		return hale;
	}

	/** Under the yard and in the house: they talk when they think themselves alone. */
	private static void chatter(VoyageSession s) {
		if (s.near("fort.mess", 7.0) && s.every("m4.mess", 100000)) {
			Ways.chat(s, "m4.mess.", new int[] {1, 2, 1}, "f.mess.1", "f.mess.2");
		} else if (s.pos().y > 105.0 && s.near("fort.post.15", 21.0) && !Fights.alarm(s, "yard") && s.every("m4.court", 100000)) {
			Ways.chat(s, "m4.guard.", new int[] {1, 2, 1, 2, 1}, "g.yard.1", "g.yard.2");
		}
	}

	/** What the night leaves behind. */
	private static void ruined(VoyageSession s) {
		s.show("fort.ruined", true);

		for (String gone : List.of("fort.crate.away", "fort.crate.landed")) {
			s.show(gone, false);
		}

		if (s.has("ch1.trust.hale") || s.has("c2.hale.heard") || s.has("c2.hale.saved")) {
			s.set("c2.codes");
		}

		Companions.leave(s, "elin");
	}

	public static List<Film> films() {
		List<Film> films = Films4.all();
		// (Only before the fight in the yard it stays where it is.)
		films.stream().filter(film -> !film.id.equals("m4.alarm")).forEach(Film::sheathed);
		return films;
	}
}
