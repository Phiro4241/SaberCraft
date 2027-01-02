package com.phiro.sabercraft.voyage.quest.m9;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Brain;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Fx;

/**
 * Phase 34: four ways into the station, one for each who may come along: a gate opened while two keep
 * watch, a wall that gives way in time with a roar, a rope between two patrols, and a doorbell.
 */
public final class WaysIn {
	private static final int LOCK = 420;

	private WaysIn() {
	}

	/** The stage of whoever came along. */
	public static String stage(VoyageSession s) {
		return switch (Dusk.mate(s)) {
			case "rorrak" -> "wall";
			case "tamsin" -> "rope";
			case "hale" -> "coat";
			default -> "gate";
		};
	}

	/** Where one stands as it begins. */
	public static Where start(VoyageSession s) {
		return switch (Dusk.mate(s)) {
			case "rorrak" -> Where.map(603.6, 130.0, 50.4, -90.0F);
			case "tamsin" -> Where.map(651.5, 140.63, 108.5, 180.0F);
			case "hale" -> Where.map(738.5, 139.38, 40.5, 90.0F);
			default -> Where.map(686.5, 140.0, 112.5, 100.0F);
		};
	}

	public static void stages(Quest quest) {
		gate(quest);
		wall(quest);
		rope(quest);
		coat(quest);
	}

	/** All four ways end in the same corridor. */
	private static void inside(VoyageSession s, boolean now) {
		if (now) {
			s.go(Dusk.ID, "ward");
		}
	}

	// --- The gate -------------------------------------------------------------------------------------

	/** Behind the corner of the store and in the hangar beside its door: from the gate nobody sees them begin. */
	private static final List<Where> LATE = List.of(Where.map(701.6, 140.0, 101.6, 0.0F), Where.map(703.4, 140.0, 102.2, 0.0F),
			Where.map(706.2, 140.0, 84.6, 0.0F), Where.map(706.0, 140.0, 82.8, 0.0F));

	private static final class Gate {
		boolean works;
		int done;
		boolean second;
		int over = -1;
	}

	private static void gate(Quest quest) {
		quest.stage("gate")
				.at(s -> start(s))
				.goal(s -> s.has("tmp.m9.quiet") ? Where.of("dusk.way.kestrel").at().add(0.0, 1.4, 0.0) : null)
				.held()
				.armed()
				.hour(3.7, true)
				.enter(s -> {
					Companions.stay(s, "kestrel", Where.map(689.7, 140.0, 111.4, 100.0F));
					Fights.group(Fights.patrol(Fights.foe(s, "gate.1", "storm", Where.of("dusk.patrol.a.1")), "dusk.patrol.a.1", "dusk.patrol.a.2"), "yard");
					Fights.group(Fights.patrol(Fights.foe(s, "gate.2", "storm", Where.of("dusk.patrol.a.4")), "dusk.patrol.a.4", "dusk.patrol.a.2"), "yard");

					if (s.has("c2.fleet.station")) {
						// The strike has left holes: one patrol less, smoke over the forecourt.
						s.remove(s.actor("gate.2"));
						Vec3 smoke = Where.of("dusk.patrol.a.3").at();
						s.effect("embers", smoke, 3.0);
					}

					s.after(30, () -> Dusk.say(s, "gate.1"));
				})
				.tick(WaysIn::gateTick)
				.part("quiet", "tmp.m9.quiet")
				.part("lock", "tmp.m9.gate")
				.tick(s -> inside(s, s.has("tmp.m9.in")));
	}

	private static void gateTick(VoyageSession s) {
		Gate gate = s.data(Gate.class, Gate::new);
		Where lock = Where.of("dusk.way.kestrel");

		if (!gate.works) {
			if (s.age() > 20 && Fights.cleared(s, "yard")) {
				gate.works = true;
				s.set("tmp.m9.quiet");
				Dusk.say(s, "gate.2");
				Companions.task(s, "kestrel", lock, "type", -1, null);
			}

			return;
		}

		Actor kestrel = s.actor("kestrel");

		if (gate.over >= 0) {
			if (++gate.over == 34) {
				Dusk.open(s, 1);
				Dusk.say(s, "gate.6");
				s.set("tmp.m9.gate");
				Companions.follow(s, "kestrel");
			} else if (gate.over == 90) {
				s.set("tmp.m9.in");
			}

			return;
		}

		if (kestrel != null && kestrel.distance(lock.at()) < 1.6 && !kestrel.down()) {
			gate.done++;

			if (gate.done % 34 == 8) {
				s.sound("story.console", kestrel.eye(), 0.5F, 0.9F + 0.1F * s.random.nextInt(4));
			}
		}

		if (gate.done == 70) {
			Dusk.say(s, "gate.3");
		} else if (gate.done == 150 && !gate.second) {
			gate.second = true;
			Fights.wave(s, "late", "storm", 3, LATE);
			Dusk.say(s, "gate.4");
		} else if (gate.done >= LOCK || gate.second && gate.done > 260 && Fights.cleared(s, "late")) {
			gate.over = 0;
			Dusk.say(s, "gate.5");
			turn(s);
		}
	}

	/** The lamps over the gate are guns; now they look the other way. */
	private static void turn(VoyageSession s) {
		Vec3 lamp = Where.of("dusk.turret.1").at().add(0.0, 1.0, 17.0);
		int wait = 6;

		for (Actor foe : List.copyOf(s.actors())) {
			if (foe.side == Actor.Side.ENEMY && !foe.down()) {
				s.after(wait, () -> {
					Vec3 at = foe.eye();
					Fx.draw(s, "bolt", lamp, at, 0.12, 5, 0xFF5040);
					s.sound("ship.falcon.laser", lamp, 1.0F, 1.2F);
					s.effect("sparks", at, 1.0);
					Fights.hit(s, foe, new Brain.Hit(Brain.Kind.BOLT, 60.0F, lamp, true));
				});
				wait += 7;
			}
		}
	}

	// --- The wall ------------------------------------------------------------------------------------

	private static final class Wall {
		int beat;
		int good;
		int roared = -1000;
		boolean broken;
	}

	private static final int BEAT = 120;

	private static void wall(Quest quest) {
		quest.stage("wall")
				.at(s -> start(s))
				.goal(s -> s.has("tmp.m9.wall") ? Where.of("dusk.laundry").at().add(0.0, 1.4, 0.0) : null)
				.held()
				.armed()
				.hour(3.7, true)
				.enter(s -> {
					Actor rorrak = s.cast("rorrak", Where.map(608.25, 130.0, 51.7, -90.0F));
					rorrak.act("push");
					rorrak.attentive = false;
					s.after(20, () -> s.bark("rorrak", "m9.rorrak.wall.1"));
					s.after(64, () -> s.radio("m31", "m9.rorrak.wall.2"));
					s.after(100, () -> s.hint("hint.m9.push"));
					Force.lever(s, "m9.wall", Where.map(609.4, 131.3, 50.2, -90.0F), WaysIn::pushed).push().again().range(7.0);
				})
				.tick(WaysIn::wallTick)
				.part("room", s -> s.has("tmp.m9.wall") && Fights.cleared(s, "laundry"))
				.tick(s -> inside(s, s.has("tmp.m9.wall") && s.has("tmp.m9.wall.fought") && Fights.cleared(s, "laundry") && !s.threatened()));
	}

	private static void wallTick(VoyageSession s) {
		Wall wall = s.data(Wall.class, Wall::new);
		Actor rorrak = s.actor("rorrak");

		if (wall.broken || rorrak == null || s.age() < 110) {
			return;
		}

		int beat = ++wall.beat % BEAT;

		if (beat == 1) {
			rorrak.act("pull");
			s.bark("rorrak", "m9.rorrak.wall.1");
		} else if (beat == 40) {
			rorrak.act("push");
			wall.roared = s.age();
			s.set("tmp.m9.roar");
			s.bark("rorrak", "m9.rorrak.wall.roar");
			s.sound("voyage.voice_low_1", rorrak.eye(), 1.4F, 0.8F);
			s.sound("voyage.stone_wrong", rorrak.eye(), 0.6F, 0.7F);
			s.effect("dust", new Vec3(609.0, 131.6, 50.3), 0.8);
			s.shake(0.4, 8);
		} else if (beat == 48) {
			s.unset("tmp.m9.roar");
		}
	}

	/** The player leans into it: with the roar it gives, else it does not. */
	private static void pushed(VoyageSession s) {
		Wall wall = s.data(Wall.class, Wall::new);
		int late = s.age() - wall.roared;

		if (wall.broken) {
			return;
		}

		if (late < -4 || late > 26) {
			s.bark("rorrak", "m9.rorrak.wall.miss");
			s.sound("voyage.stone_wrong", new Vec3(609.0, 131.0, 50.3), 0.7F, 1.1F);
			return;
		}

		wall.roared = -1000;
		wall.good++;
		s.shake(0.5 + 0.35 * wall.good, 14);
		s.sound("voyage.quake", new Vec3(609.0, 131.0, 50.3), 0.6F, 1.0F + 0.12F * wall.good);
		s.effect("dust", new Vec3(608.4, 131.4, 50.3), 1.0 + 0.5 * wall.good);

		if (wall.good < 3) {
			s.bark("rorrak", "m9.rorrak.wall.half");
			return;
		}

		wall.broken = true;
		Force.unlever(s, "m9.wall");
		s.show("dusk.wall.broken", true);
		s.set("tmp.m9.wall");
		s.sound("ship.crash", new Vec3(610.0, 131.0, 50.3), 1.3F, 0.8F);
		s.effect("blast", new Vec3(611.0, 131.4, 50.3), 1.6);
		s.effect("dust", new Vec3(612.0, 131.0, 50.3), 3.0);
		s.shake(1.4, 24);
		Actor launderer = Dusk.staff(s, "launderer", "scientist:7", "dusk.hide.1", "cower");
		launderer.attentive = false;
		s.after(26, () -> {
			if (s.actor("rorrak") != null) {
				s.actor("rorrak").attentive = true;
			}

			Companions.follow(s, "rorrak");
			s.bark("rorrak", "m9.rorrak.wall.done");
		});
		s.after(60, () -> s.radio("m31", "m9.rorrak.wall.m31"));
		s.after(46, () -> {
			Fights.wave(s, "laundry", "storm", 3, List.of(Where.map(630.0, 130.0, 53.5, 90.0F), Where.map(633.0, 130.0, 54.0, 90.0F), Where.map(636.0, 130.0, 53.4, 90.0F)));
			s.set("tmp.m9.wall.fought");
		});
		s.after(150, () -> s.bark("launderer", "m9.launderer.1"));
	}

	// --- The rope ------------------------------------------------------------------------------------

	private static final class Rope {
		int shot = -1;
		boolean up;
		boolean fell;
		boolean together;
		int talks;
		int won = -1;
	}

	private static void rope(Quest quest) {
		quest.stage("rope")
				.at(s -> start(s))
				.goal(s -> !s.has("tmp.m9.rope") ? null : s.pos().y > 147.0 ? null : hall(s) ? new Vec3(677.5, 149.4, 90.6) : new Vec3(653.0, 143.0, 97.5))
				.held()
				.armed()
				.hour(3.7, true)
				.enter(s -> {
					Companions.stay(s, "tamsin", Where.map(654.65, 140.0, 106.5, 180.0F));
					Fights.group(Fights.patrol(Fights.foe(s, "rope.1", "storm", Where.of("dusk.patrol.a.2")), "dusk.patrol.a.2", "dusk.patrol.a.1"), "below");
					// Two who look out of the window, their backs to the ladder.
					Fights.group(Fights.guard(Fights.foe(s, "rope.2", "storm", Where.map(664.5, 148.0, 91.4, -10.0F))), "gallery");
					Fights.group(Fights.guard(Fights.foe(s, "rope.3", "storm", Where.map(671.5, 148.0, 91.4, 10.0F))), "gallery");
					s.after(24, () -> Dusk.say(s, "rope.1"));
				})
				.tick(WaysIn::ropeTick)
				.part("two", s -> s.has("tmp.m9.rope") && Fights.cleared(s, "gallery"))
				.tick(WaysIn::ropeWon);
	}

	/** In the entrance hall, under the gallery. */
	private static boolean hall(VoyageSession s) {
		Vec3 at = s.pos();
		return at.x > 660.0 && at.x < 681.0 && at.z > 84.0 && at.z < 106.0 && at.y < 146.0;
	}

	/** Both are down: in. (The one who walks outside may shoot at the glass as long as he likes.) */
	private static void ropeWon(VoyageSession s) {
		Rope rope = s.data(Rope.class, Rope::new);

		if (rope.won < 0 && s.has("tmp.m9.up") && Fights.cleared(s, "gallery")) {
			rope.won = s.age();
		}

		inside(s, rope.won >= 0 && (!s.threatened() || s.age() - rope.won > 120));
	}

	private static void ropeTick(VoyageSession s) {
		Rope rope = s.data(Rope.class, Rope::new);
		Actor below = s.actor("rope.1");

		if (rope.shot < 0) {
			boolean away = below == null || below.down() || below.x > 666.0 && Math.abs(net.minecraft.util.Mth.wrapDegrees(below.yaw + 90.0F)) < 60.0F;

			if (s.age() > 90 && (away || s.age() > 500)) {
				rope.shot = s.age();
				Vec3 top = new Vec3(653.4, 149.0, 97.5);
				Actor tamsin = s.actor("tamsin");
				s.sound("blaster.a280", tamsin == null ? top : tamsin.eye(), 0.35F, 1.6F);

				if (tamsin != null) {
					Fx.draw(s, "bolt", tamsin.eye(), top, 0.05, 6, 0xD8D0B8);
				}

				s.after(8, () -> {
					s.sound("story.latch", top, 0.8F, 1.2F);
					s.show("dusk.rope", true);
				});
				s.set("tmp.m9.rope");
				s.after(20, () -> Dusk.say(s, "rope.2"));
			}

			return;
		}

		if (!rope.up && s.pos().y > 147.4) {
			rope.up = true;
			Actor tamsin = s.actor("tamsin");

			if (tamsin != null) {
				tamsin.at(Where.map(657.5, 148.0, 99.5, 180.0F));
				Companions.stay(s, "tamsin", Where.map(657.5, 148.0, 98.2, -150.0F));
			}

			s.after(10, () -> Dusk.say(s, "rope.3"));
			s.after(40, () -> s.hint("hint.m9.together"));
		}

		if (!rope.up) {
			return;
		}

		s.set("tmp.m9.up");
		Actor left = s.actor("rope.2");
		Actor right = s.actor("rope.3");

		if (left == null || right == null) {
			return;
		}

		if (!Fights.alarm(s, "gallery") && !left.down() && !right.down() && s.near(right.pos(), 14.0) && s.every("m9.guards", 90) && rope.talks < 3) {
			rope.talks++;
			s.bark(rope.talks % 2 == 1 ? "rope.2" : "rope.3", "m9.guard." + rope.talks);
		}

		// Over the rail and down into the hall: then they come down the stairs.
		if (!rope.fell && hall(s)) {
			rope.fell = true;

			for (Actor one : new Actor[] {left, right}) {
				if (!one.down()) {
					Fights.attack(Fights.patrol(one, List.of(Where.map(668.0, 140.0, 98.0, 0.0F))));
				}
			}

			Fights.raise(s, "gallery");
			Companions.follow(s, "tamsin");
		}

		if (rope.fell && hall(s) && s.every("m9.hall", 60)) {
			// (They hear where one is: nobody waits upstairs for somebody who is downstairs.)
			Fights.raise(s, "gallery");
		}

		// The moment one of them falls, she sees to the other.
		if (!rope.together && left.down() != right.down()) {
			rope.together = true;
			Actor other = left.down() ? right : left;
			Actor tamsin = s.actor("tamsin");
			boolean quiet = !Fights.alarm(s, "gallery");

			if (tamsin != null && quiet) {
				Vec3 at = other.eye();
				Fx.draw(s, "bolt", tamsin.eye(), at, 0.05, 6, 0x9FD8FF);
				s.sound("blaster.a280", tamsin.eye(), 0.6F, 1.3F);
				Fights.hit(s, other, new Brain.Hit(Brain.Kind.BOLT, 90.0F, tamsin.eye(), true));
			}

			s.after(24, () -> Dusk.say(s, quiet ? "rope.4" : "rope.5"));
			Companions.follow(s, "tamsin");
		}
	}

	// --- The doorbell --------------------------------------------------------------------------------

	private static void coat(Quest quest) {
		quest.stage("coat")
				.at(s -> start(s))
				.goal("@hale")
				.held()
				.hour(3.7, true)
				.enter(s -> {
					s.set("tmp.unarmed");
					Kit.fit(s);
					Actor hale = s.cast("hale", Where.map(735.6, 138.0, 41.6, 90.0F));
					hale.attentive = false;
					Actor officer = s.cast("deskofficer", "officer:3", Where.map(706.4, 140.0, 39.6, -90.0F));
					officer.name = "who.deskofficer";
					officer.hold("mug");

					for (int i = 0; i < 2; i++) {
						Actor guard = s.cast("coat." + i, "storm:" + (4 + i), Where.map(712.8, 140.0, i == 0 ? 35.4 : 42.8, -90.0F));
						guard.hold("rifle");
					}

					s.after(30, () -> s.bark("hale", "m9.hale.coat.1"));
					s.after(50, () -> s.walk(hale, Where.map(722.5, 135.0, 40.5, 90.0F), 1.7, () -> walkOn(s)));
				})
				.tick(WaysIn::coatTick)
				.tick(s -> inside(s, s.has("tmp.m9.in") || s.has("m9.coat.fight") && s.has("tmp.m9.fought") && Fights.cleared(s, "door")));
	}

	private static void walkOn(VoyageSession s) {
		s.bark("hale", "m9.hale.coat.2");
		s.after(20, () -> s.walk(s.actor("hale"), Where.map(712.6, 140.0, 38.2, 90.0F), 1.7, () -> {
			s.bark("hale", "m9.hale.coat.3");
			s.after(26, () -> s.sound("voyage.comm_in", new Vec3(709.4, 141.6, 38.0), 1.0F, 1.3F));
			s.after(64, () -> {
				Dusk.open(s, 2);

				if (s.actor("hale") != null) {
					s.actor("hale").attentive = true;
				}

				s.set("tmp.m9.rung");
				s.timer("m9.open", 66);
			});
			s.after(80, () -> s.walk("deskofficer", "dusk.way.hale", 1.3));
		}));
	}

	private static void coatTick(VoyageSession s) {
		if (!s.has("tmp.m9.rung") || s.has("tmp.m9.asked") || s.timer("m9.open") || s.talking() || !s.near("dusk.way.hale", 6.5)) {
			return;
		}

		s.set("tmp.m9.asked");
		s.unset("m9.coat.in");
		s.unset("m9.coat.fight");
		s.talk("m9.coat", () -> {
			if (s.has("m9.coat.fight")) {
				trouble(s);
			} else {
				let(s);
			}
		}, "hale", "deskofficer");
	}

	/** They let them in; behind the first corner the blade changes hands again. */
	private static void let(VoyageSession s) {
		s.walk(s.actor("deskofficer"), Where.map(712.0, 140.0, 36.4, -60.0F), 1.2, null);
		s.walk(s.actor("hale"), Where.map(702.6, 140.0, 37.6, -60.0F), 1.5, () -> s.after(10, () -> {
			s.unset("tmp.unarmed");
			Kit.fit(s);
			s.bark("hale", "m9.hale.coat.4");
			s.after(70, () -> s.set("tmp.m9.in"));
		}));
	}

	private static void trouble(VoyageSession s) {
		s.unset("tmp.unarmed");
		Kit.fit(s);
		Kit.hands(s, true);
		s.bark("hale", "m9.hale.coat.5");

		for (int i = 0; i < 2; i++) {
			Actor guard = s.actor("coat." + i);
			Where at = guard.where();
			s.remove(guard);
			Fights.attack(Fights.group(Fights.foe(s, "coat.foe." + i, "storm", at), "door"));
		}

		Actor officer = s.actor("deskofficer");
		Where at = officer.where();
		s.remove(officer);
		Fights.attack(Fights.group(Fights.foe(s, "coat.foe.2", "officer", at), "door"));
		s.set("tmp.m9.fought");
		Companions.follow(s, "hale");
	}

	public static void hooks() {
		Hooks.on("m9.sit", Tea::sit);
	}
}
