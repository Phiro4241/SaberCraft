package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Healing;
import com.phiro.sabercraft.voyage.quest.m5.Cages;
import com.phiro.sabercraft.voyage.quest.m5.Films5;
import com.phiro.sabercraft.voyage.quest.m5.LightHall;
import com.phiro.sabercraft.voyage.quest.m5.Lintel;
import com.phiro.sabercraft.voyage.quest.m5.Mission5Crew;
import com.phiro.sabercraft.voyage.quest.m5.Mother;
import com.phiro.sabercraft.voyage.quest.m5.Piers;
import com.phiro.sabercraft.voyage.quest.m5.Ring;
import com.phiro.sabercraft.voyage.quest.m5.SingStones;

/** Phase 34: the fifth mission: down. */
public final class Mission5 {
	public static final String ID = "m5";

	private Mission5() {
	}

	private static void hooks() {
		Hooks.on("m5.disarm", Ring::struck);
		Hooks.on("m5.again", Ring::again);
		Hooks.on("m5.sit", Ring::sits);
		Hooks.on("m5.play", Mission5::play);
	}

	public static Quest quest() {
		hooks();
		Quest quest = Quest.main(5, ID).reward(s -> {
			s.give(120);
			s.resonance(3);
		});

		// --- The morning, in one's own time -------------------------------------------------------------------------------------

		quest.stage("morning")
				.at("falcon:bunk")
				.goal("@elin")
				.hour(8.0)
				.enter(s -> {
					Mission5Crew.aboard(s);
					morning(s);

					if (!s.has("m5.woke")) {
						s.set("m5.woke");
						s.tp(Where.of("falcon:bunk"));
						s.fade(0, 34, 20, "m5.next");
						s.after(30, () -> s.film("m5.page", null));
					}
				})
				.talk("elin", "m5.elin")
				.talk("dax", "m5.dax")
				.talk("mira", "m5.mira")
				.talk("rorrak", "m5.rorrak")
				.talk("tamsin", "m5.tamsin")
				.until("m5.elin");

		quest.stage("legend")
				.at("falcon:hold")
				.goal("@merrit")
				.enter(s -> {
					Mission5Crew.aboard(s);
					morning(s);
					market(s);
				})
				.talk("elin", "m5.elin")
				.talk("dax", "m5.dax")
				.talk("mira", "m5.mira")
				.talk("rorrak", "m5.rorrak")
				.talk("tamsin", "m5.tamsin")
				.talk("hale", s -> s.has("c2.hale.saved") ? "m5.hale" : null)
				.talk("merrit", "m5.merrit")
				.talk("sefa", s -> s.has("c2.book.signed") ? null : "m5.sefa")
				.part("book", "c2.book.signed")
				.until("m5.merrit");

		quest.stage("road")
				.at("town.market.mid")
				.goal("trench.lift.top")
				.enter(s -> {
					Mission5Crew.rope(s);
					market(s);
					morning(s);
				})
				.talk("merrit", "m5.merrit")
				.talk("sefa", s -> s.has("c2.book.signed") ? null : "m5.sefa")
				.talk("hale", s -> s.has("c2.hale.saved") ? "m5.hale" : null)
				.until(s -> s.near("trench.lift.top", 13.0));

		// --- Down --------------------------------------------------------------------------------------------------------------------

		quest.stage("winch")
				.words(s -> s.has("m5.winch") ? "kick" : null)
				.at(s -> Where.map(646.4, 47.0, 306.6, 125.0F))
				.goal(s -> s.has("m5.winch") ? Where.map(641.5, 48.0, 302.0, 0.0F).at() : null)
				.enter(s -> {
					s.dismiss("merrit");
					s.dismiss("sefa");
					Mission5Crew.rope(s);
					Cages.waits(s);

					if (s.has("m5.winch")) {
						winch(s);
					}
				})
				.talk("tamsin", s -> s.has("m5.winch") ? null : Mission5Crew.won(s) ? "m5.winch.won" : "m5.winch.tamsin")
				.talk("dax", s -> s.has("m5.winch") ? null : "m5.winch.dax")
				.tick(s -> {
					if (s.has("m5.winch") && s.spot("m5.winch") == null && !s.has("tmp.runs")) {
						winch(s);
					}
				})
				.until("tmp.runs");

		quest.stage("lift")
				.plain("")
				.words(s -> s.has("tmp.rides") ? "ride" : null)
				.at(s -> Where.map(648.5, 47.0, 304.6, -90.0F))
				.goal(s -> s.has("tmp.rides") ? null : Where.map(652.0, 47.6, 302.0, 0.0F).at())
				.held()
				.hour(10.0, true)
				.music("music.voyage_trench")
				.enter(s -> {
					Mission5Crew.rope(s);

					if (s.actor("cageA") == null) {
						Cages.waits(s);
					}
				})
				.tick(Mission5::lift)
				.until("tmp.down");

		quest.stage("forest")
				.at(s -> Where.map(657.4, 21.0, 303.0, -100.0F))
				.goal("ruin.gate")
				.held()
				.hour(10.5, true)
				.music("music.voyage_trench")
				.enter(s -> {
					forest(s);

					if (!s.has("m5.forest.seen")) {
						s.set("m5.forest.seen");
						s.film("m5.forest", null);
					}
				})
				.tick(Mission5::woods)
				.part("camp", "m5.camp")
				.until(s -> s.near("ruin.gate.in", 4.0) || s.near("ruin.hall1", 9.0));

		// --- The halls ----------------------------------------------------------------------------------------------------------------

		quest.stage("stones")
				.plain("open")
				.words(SingStones::words)
				.at("ruin.gate.in")
				.goal(SingStones::goal)
				.held()
				.hour(11.0, true)
				.music("music.voyage_ruins")
				.enter(SingStones::enter)
				.tick(SingStones::tick);

		quest.stage("lintel")
				.plain()
				.at("ruin.door1")
				.goal("ruin.lintel")
				.held()
				.hour(12.0, true)
				.music("music.voyage_ruins")
				.enter(s -> {
					Lintel.rusk(s);
					echoes(s);
				})
				.until(s -> s.pos().x > 727.5 && s.pos().z > 250.6 && s.pos().z < 262.0);

		quest.stage("trapped").empty().silent().held().enter(Lintel::rusk).film("m5.trapped");

		quest.stage("hold")
				.words(s -> s.has("m5.rusk.out") ? s.has("tmp.flung") || s.has("w.ruin.lintel.broken") ? "rusk" : "push" : null)
				.at(s -> Where.map(734.4, 24.0, 255.4, 0.0F))
				.goal("ruin.lintel")
				.held()
				.hour(12.0, true)
				.music("music.voyage_omen")
				.enter(Lintel::enter)
				.tick(Lintel::tick);

		quest.stage("piers")
				.plain("")
				.words(Piers::words)
				.at("ruin.lintel.beyond")
				.goal(Piers::goal)
				.held()
				.hour(13.0, true)
				.music("music.voyage_ruins")
				.enter(s -> {
					s.show("ruin.lintel.gone", true);
					s.show("ruin.lintel.broken", true);

					if (s.actor("rusk") != null) {
						s.walk("rusk", "ruin.door1", 1.6, () -> s.dismiss("rusk"));
					}

					note(s, "m5.chalk.4");
					Piers.enter(s);
				})
				.tick(Piers::tick)
				.until(s -> s.pos().z > 300.0 && s.pos().y > 22.0)
				.leave(s -> {
					s.show("ruin.door2.open", true);
					s.sound("voyage.door_stone", Where.of("ruin.door2").at(), 1.2F, 1.0F);
				});

		quest.stage("light")
				.plain("door")
				.words(LightHall::words)
				.at("ruin.hall3")
				.goal(LightHall::goal)
				.held()
				.hour(14.0, true)
				.music("music.voyage_ruins")
				.enter(s -> {
					s.show("ruin.door2.open", true);
					LightHall.enter(s);
					echoes(s);
				})
				.tick(LightHall::tick)
				.leave(LightHall::leave)
				.until(s -> s.pos().z > 349.6 && s.pos().x > 746.0);

		// --- Who lives there --------------------------------------------------------------------------------------------------------

		quest.stage("mother")
				.at(s -> Where.map(752.5, 21.0, 361.6, 0.0F))
				.held()
				.armed()
				.hour(15.0, true)
				.music("none")
				.enter(Mother::enter)
				.tick(Mother::tick);

		quest.stage("mercy")
				.at(s -> Where.map(752.0, 20.0, 378.0, -135.0F))
				.held()
				.armed()
				.hour(15.0, true)
				.music("none")
				.enter(Mother::falls)
				.tick(Mother::mercy);

		quest.stage("climb")
				.plain()
				.at("ruin.arena")
				// (Up through the passage, and at its upper end on to the balcony.)
				.goal(s -> Where.of(s.pos().y > 27.0 ? "choir.balcony" : "ruin.climb").at().add(0.0, 1.4, 0.0))
				.held()
				.hour(15.5, true)
				.music("none")
				.tick(s -> {
					if (s.every("m5.far", 260)) {
						s.sound("voyage.lullaby_hum", Ring.SEAT.at(), 4.0F, 0.72F);
					}
				})
				.until(s -> s.near("choir.balcony", 3.4));

		// --- The ring ---------------------------------------------------------------------------------------------------------------

		quest.stage("ring")
				.at(s -> s.count("m5.ring") > 0 ? Ring.BEFORE : Where.of("choir.balcony"))
				.goal("@jorin")
				.held()
				.hour(16.5, true)
				.music("none")
				.enter(Ring::enter)
				.tick(Ring::tick);

		quest.stage("tremor").empty().silent().held().film("m5.tremor");

		quest.stage("quake")
				.at(s -> Where.map(690.3, 16.0, 366.0, 178.0F))
				.goal(s -> s.pos().z > 322.0 && s.pos().x > 680.0 ? Where.of("choir.gate.in").at() : Where.of("trench.lift.foot").at())
				.held()
				.hour(18.0, true)
				.music("music.voyage_tide")
				.enter(s -> {
					s.cast("rusk", Where.map(657.6, 21.0, 302.4, -60.0F)).act("wave");
					Cages.run(s);
				})
				.tick(Cages::runs)
				.until(s -> s.near("trench.lift.foot", 9.0));

		quest.stage("cages")
				.at("trench.escape.1")
				.goal(s -> s.has("tmp.up") ? s.has("tmp.third") ? Where.map(652.6, 35.5, 311.0, 0.0F).at() : Where.map(652.8, 32.6, 311.0, 0.0F).at() : Where.map(652.0, 21.6, 302.0, 0.0F).at())
				.held()
				.hour(18.2, true)
				.music("music.voyage_tide")
				.enter(Cages::enter)
				.tick(Cages::tick)
				.until(Cages::half);

		quest.stage("rise")
				.at(s -> Where.map(646.5, 35.0, 305.0, -90.0F))
				.goal(s -> s.has("tmp.higher") ? Where.map(652.0, 43.6, 311.0, 0.0F).at() : Where.map(652.0, 39.6, 305.0, 0.0F).at())
				.held()
				.hour(18.5, true)
				.music("music.voyage_tide")
				.enter(Cages::upper)
				.tick(Cages::uppers);

		quest.stage("hand").empty().silent().held().hour(20.0, true).film("m5.hand");

		quest.stage("above")
				.at(s -> Where.map(645.2, 47.0, 310.6, -60.0F))
				.silent()
				.held()
				.hour(20.0, true)
				.music("music.voyage_basin_night")
				.enter(Mission5::above)
				.talk("rusk", s -> s.has("m5.above") ? "m5.above.rusk" : null);

		return quest;
	}

	// --- Bits of it -----------------------------------------------------------------------------------------------------------------

	private static void morning(VoyageSession s) {
		if (s.has("c2.hale.saved")) {
			Mission5Crew.hale(s);
		}
	}

	private static void market(VoyageSession s) {
		Where mid = Where.of("town.market.mid");
		s.cast("merrit", mid.step(1.4, 0.0, 2.2).facing(mid.yaw() + 160.0F)).act("talk").hold("cane");

		if (!s.has("m5.merrit")) {
			s.cast("m5.child.1", "child:3", mid.step(0.3, 0.0, 1.0).facing(mid.yaw() - 20.0F)).act("sit_floor");
			s.cast("m5.child.2", "child:6", mid.step(1.5, 0.0, 0.6).facing(mid.yaw())).act("laugh");
			s.cast("m5.cat", "cat", mid.step(2.6, 0.0, 1.2).facing(mid.yaw() + 60.0F));
		}

		s.cast("sefa", "town.harbour.desk").act("write");
	}

	/** The children are sent off to play; the cat takes its time. */
	private static void play(VoyageSession s) {
		off(s, "m5.child.2", 0, 3.4);
		off(s, "m5.child.1", 14, 3.6);
		off(s, "m5.cat", 50, 1.3);
	}

	private static void off(VoyageSession s, String key, int wait, double speed) {
		s.after(wait, () -> s.walk(key, "town.gate.west", speed, () -> s.dismiss(key)));
	}

	private static void winch(VoyageSession s) {
		s.spot("m5.winch", Where.map(641.9, 48.0, 302.2, 0.0F).at()).text("m5.winch").radius(1.0F).reach(3.4F).then(x -> {
			x.unspot("m5.winch");
			x.sound("voyage.wood_break", null, 0.9F, 0.6F);
			x.shake(0.4, 6);
			x.after(14, () -> {
				x.sound("voyage.winch", Where.map(641.5, 48.0, 302.0, 0.0F).at(), 1.2F, 0.8F);
				x.effect("steam", Where.map(641.5, 48.2, 302.0, 0.0F).at(), 0.8);
				x.set("tmp.runs");
			});
		});
	}

	/** The ride: a voice that gets fainter, a jolt half way, and what comes into sight. */
	private static void lift(VoyageSession s) {
		Actor cage = s.actor("cageA");

		if (cage == null) {
			return;
		}

		boolean aboard = Math.abs(s.pos().x - cage.x) < 1.8 && Math.abs(s.pos().z - cage.z) < 1.8 && Math.abs(s.pos().y - cage.y) < 1.5;

		if (!s.has("tmp.rides")) {
			if (aboard) {
				boolean tamsin = Mission5Crew.tamsin(s);
				String who = tamsin ? "tamsin" : "dax";
				String line = tamsin ? "m5.lift.t" : "m5.lift.";
				s.set("tmp.rides");
				Cages.down(s);
				s.after(20, () -> s.sound("voyage.winch", null, 1.0F, 0.9F));

				for (int t = 50; t < 560; t += 80) {
					s.after(t, () -> s.sound("voyage.lift_loop", null, 0.8F, 0.9F));
				}

				s.after(66, () -> s.radio(who, line + "1"));
				s.after(260, () -> {
					s.sound("voyage.lift_stop", null, 1.3F, 0.7F);
					s.shake(0.9, 14);
					s.effect("dust", cage.pos().add(0.0, 3.0, 0.0), 1.0);
				});
				s.after(280, () -> s.radio(who, line + "2"));
				s.after(324, () -> {
					s.sound("voyage.rope_creak", null, 1.2F, 0.7F);
					s.shake(0.6, 10);
				});
				s.after(420, () -> s.sound("voyage.ray_song", cage.pos().add(20.0, 4.0, -10.0), 2.0F, 0.9F));
				s.after(440, () -> s.radio(who, line + "3"));
			}

			return;
		}

		// (Nobody falls down the shaft here, whatever the line or the machine does.)
		if (!aboard && s.pos().y < cage.y - 0.8 && Math.abs(s.pos().x - cage.x) < 5.0 && Math.abs(s.pos().z - cage.z) < 5.0) {
			s.tp(Where.map(cage.x, cage.y + 0.1, cage.z, s.player().getYRot()));
			return;
		}

		// (Whoever got off half way is fetched.)
		if (!aboard && s.pos().y > cage.y + 3.0 && s.add("tmp.off", 1) > 60) {
			s.count("tmp.off", 0);
			s.tp(Where.map(cage.x, cage.y + 0.1, cage.z, -90.0F));
		}
	}

	private static void forest(VoyageSession s) {
		note(s, "m5.chalk.1");
		note(s, "m5.chalk.2");
		note(s, "m5.chalk.3");
		Fights.foe(s, "m5.shell.1", "limecrab", Where.of("trench.crabs"));
		Fights.foe(s, "m5.shell.2", "limecrab", Where.of("trench.crabs").plus(4.4, 0.0, -5.0));
		Where fire = Where.of("trench.rusk.fire");
		s.spot("m5.note", Where.of("trench.rusk.note").at()).text("m5.note").radius(0.6F).then(x -> {
			x.bark("rusk", "m5.camp.note");
			x.set("m5.camp");
		});


		kettle(s);

		if (!s.has("c2.kettle")) {
			s.spot("m5.kettle", Where.of("trench.rusk.kettle").at().add(0.0, 0.74, 0.0)).text("m5.kettle").radius(0.8F).then(x -> {
				x.unspot("m5.kettle");
				x.set("c2.kettle");
				kettle(x);
				x.sound("voyage.steam", fire.at(), 0.6F, 1.2F);
				x.bark("me", "m5.camp.kettle");
			});
		}

		Healing.place(s, "m5.bacta.camp", Where.of("trench.rusk.talk"));
	}

	private static void woods(VoyageSession s) {
		if (s.every("m5.kelp", 240)) {
			s.sound("voyage.kelp_hum", s.pos().add(s.random.nextDouble() * 20.0 - 10.0, 4.0, s.random.nextDouble() * 20.0 - 10.0), 1.0F, 0.9F + s.random.nextFloat() * 0.2F);
		}
	}

	/** The kettle on its hook over the diver's fire, or on the ground beside it once somebody has taken it off. */
	private static void kettle(VoyageSession s) {
		s.dismiss("m5.pot");
		s.cast("m5.pot", s.has("c2.kettle") ? "prop:found_kettle:2" : "prop:found_kettle:1", Where.of("trench.rusk.kettle"));
	}

	/** A few words the diver chalked onto a flat stone and set up by the way (the mark has the name of the text). */
	private static void note(VoyageSession s, String key) {
		s.spot(key, Where.of("trench" + key.substring(2)).at().add(0.0, 0.42, 0.0)).text("m5.note").radius(0.6F).reach(3.4F).then(x -> x.bark("me", key));
	}

	/** Two more memories, for those who stop at them. */
	private static void echoes(VoyageSession s) {
		Where bend = Where.of("ruin.echo.2");
		Force.echo(s, "m5.house", bend, e -> {
			e.figure("boy", "child:2", bend.plus(-0.4, 0.0, -1.6).facing(0.0F));
			// (She rides on his back: his hands hold her legs, and she goes where he goes, not over the floor.)
			Vec3 up = bend.plus(-0.4, 0.42, -1.84).at();
			Vec3 way = new Vec3(0.7, 0.0, 5.0);
			e.figure("small", "child:9", bend.plus(-0.4, 0.42, -1.84).facing(0.0F));
			e.pose(0, "small", Actor.Pose.SIT);
			e.act(0, "boy", "hips");
			e.say(10, "boy", "m5.echo2.1");
			e.at(1, x -> {
				if (x.actor("echo.m5.house.small") instanceof Actor small) {
					small.scale = 0.72F;
				}
			});
			e.at(16, x -> {
				int ticks = (int) (way.length() / 0.7 * 20.0);

				for (String who : List.of("boy", "small")) {
					if (x.actor("echo.m5.house." + who) instanceof Actor one) {
						if (who.equals("boy")) {
							one.walk(List.of(one.pos(), one.pos().add(way)), 0.7F, 0.0F, null);
						} else {
							one.ride(Track.from(up.x, up.y, up.z).to(ticks, up.x + way.x, up.y, up.z + way.z).level(), null);
						}
					}
				}
			});
			e.say(58, "small", "m5.echo2.2");
			e.say(104, "boy", "m5.echo2.3");
			e.say(168, "small", "m5.echo2.4");
			e.say(214, "boy", "m5.echo2.5");
			e.lasts(270).gives(1);
		});
		Where water = Where.of("ruin.echo.3");
		Force.echo(s, "m5.back", water, e -> {
			e.figure("ilyra", "ilyra", water.plus(0.4, 0.0, 0.4).facing(90.0F));
			e.figure("boy", "child:2", water.plus(-1.2, 0.0, 0.5).facing(-90.0F));
			e.pose(0, "ilyra", Actor.Pose.KNEEL);
			e.say(14, "boy", "m5.echo3.1");
			e.say(66, "ilyra", "m5.echo3.2").act(66, "ilyra", "laugh");
			e.say(122, "boy", "m5.echo3.3").act(110, "ilyra", "");
			e.say(160, "ilyra", "m5.echo3.4");
			e.say(200, "boy", "m5.echo3.5").act(200, "boy", "count");
			e.act(262, "ilyra", "hug");
			e.say(266, "ilyra", "m5.echo3.6");
			e.lasts(400).gives(1);
		});
	}

	/** Up again. Somebody sits beside one and gets their breath back. */
	private static void above(VoyageSession s) {
		s.set("skill.pull");
		s.set("skill.push");
		Cages.clear(s);
		Cages.calm(s);
		Mission5Crew.after(s);

		// (Who comes back once all has been said stands: nobody would help them up.)
		if (s.has("m5.above")) {
			ends(s);
			return;
		}

		Sit.down(s, Where.map(645.2, 47.0, 310.4, -150.0F));

		s.after(34, () -> {
			String who = Mission5Crew.tamsin(s) ? "tamsin" : "dax";
			s.talk("m5.above." + who, () -> {
				s.set("m5.above");
				Sit.up(s);
				ends(s);
			}, who, "rorrak");
		});
	}

	/** What still comes over the comlink, now that it works again. */
	private static void ends(VoyageSession s) {
		int at = 90;
		s.after(at, () -> s.radio("elin", "m5.end.1"));

		if (s.has("got.m5.glove")) {
			s.after(at + 80, () -> s.radio("elin", "m5.end.2"));
			boolean back = s.has("c2.glove.back");
			s.after(at + 130, () -> s.radio("me", back ? "m5.end.3" : "m5.end.5"));
			s.after(at + 180, () -> s.radio("elin", back ? "m5.end.4" : "m5.end.6"));
			at += 230;
		} else {
			at += 80;
		}

		if (s.has("c2.book.signed")) {
			s.after(at, () -> s.radio("sefa", "m5.end.7"));
			at += 130;
		}

		s.after(at, () -> s.next("m5", "above"));
	}

	public static List<Film> films() {
		return Films5.all();
	}
}
