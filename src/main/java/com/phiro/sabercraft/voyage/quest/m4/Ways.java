package com.phiro.sabercraft.voyage.quest.m4;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Help;
import com.phiro.sabercraft.voyage.Route;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the three ways into the fort: in the crane's crate over the wall, along the cliff, on Hale's arm through the gate. */
public final class Ways {
	private static final double X0 = 376.5;
	private static final double Z = 91.5;
	private static final double TOP = 117.45;
	/** Over the wall walk, where it hangs. */
	private static final double WALL = 386.3;
	private static final double X1 = 395.0;
	/** Ticks: off the ground, at the top, over the wall, on again, over the hatch, down. */
	private static final int LIFT = 20;
	private static final int UP = LIFT + 150;
	private static final int OVER = UP + 136;

	/** The top of the ladder at the end of the ledge. */
	private static final Vec3 LADDER = new Vec3(398.5, 102.8, 137.5);
	/** The ladder from the catwalk to the landing pad; the rungs in the rock farther east; the net up to the gallery. */
	private static final Vec3 PAD = new Vec3(432.5, 106.0, 134.5);
	private static final Vec3 CHIMNEY = new Vec3(441.5, 91.0, 118.5);
	private static final Vec3 NET = new Vec3(442.5, 105.0, 110.5);

	private Ways() {
	}

	/** The marker while none is chosen: whichever way begins nearest. */
	public static Vec3 nearest(VoyageSession s) {
		if (s.has("m4.crane.ready")) {
			return Where.of("fort.crate").at().add(0.0, 1.6, 0.0);
		}

		Vec3 best = null;

		for (String way : new String[] {"fort.crane", "fort.cliff", "fort.road"}) {
			Vec3 at = Where.of(way).at().add(0.0, 2.2, 0.0);

			if (best == null || at.distanceTo(s.pos()) < best.distanceTo(s.pos())) {
				best = at;
			}
		}

		return best;
	}

	/** The marker on the path: along under the wall, down the ladder to the cave, to the grating there, through it; or on round the outside and up. */
	public static Vec3 along(VoyageSession s) {
		Vec3 pos = s.pos();

		return switch (words(s)) {
			case "pipe" -> Route.to(s, Where.of("fort.grate.in").at());
			case "path" -> pos.y > 101.5 && pos.x >= 390.0 ? LADDER : over(pos.x < 390.0 ? "fort.cliff.2" : "fort.cliff.3");
			case "climb" -> {
				if (pos.y > 101.5) {
					yield pos.x < 436.0 ? PAD : pos.z > 111.5 ? NET : over("fort.roofs.1");
				}

				yield pos.x < 436.0 && pos.z > 126.5 && pos.y < 92.0 ? over("fort.cliff.5") : pos.x < 436.0 ? PAD : CHIMNEY;
			}
			default -> over(pos.x < 418.0 && pos.z > 126.0 ? "fort.cliff.4" : "fort.grate");
		};
	}

	private static Vec3 over(String mark) {
		return Where.of(mark).at().add(0.0, 1.4, 0.0);
	}

	/** What is to be done on the path just now: along it, in the cave, through the pipe, or up on the outside. */
	public static String words(VoyageSession s) {
		Vec3 pos = s.pos();
		// (Beyond the cave: whoever goes on there wants to get up, also when the grating is open.)
		boolean east = pos.x > 429.0 || pos.x > 420.0 && pos.y > 92.0;
		return east ? "climb" : s.has("w.open.fort.grate") ? "pipe" : pos.y > 91.0 ? "path" : "cave";
	}

	/** The marker in the house: the stair down behind the yard, or the corridor of the cells for whoever is under the ground already. */
	public static Vec3 toCells(VoyageSession s) {
		return Route.to(s, Where.of("fort.cells").at());
	}

	// --- The crane -----------------------------------------------------------------------------------------------

	/** The two at the lever box, the small one on top of the other. */
	public static void droids(VoyageSession s) {
		Where box = Where.of("fort.crane").facing(180.0F);
		// (He keeps his dome still for it, and the small one looks for no ground: see {@code figure/Astromech} and {@code Scribe}.)
		s.cast("r2v7", box).state |= 4;
		s.cast("m31", box.step(0.045, 0.957, 0.075)).close("r2v7").state = 1;
	}

	/** The player is in the crate: off it goes. */
	public static void lift(VoyageSession s) {
		s.show("fort.crate.away", true);
		s.tp(Where.map(X0, 105.17, Z, -90.0F));
		// (Whoever has just climbed in has not been seen doing it: in there nobody could get away.)
		Fights.calmAll(s);
		int hangs = s.has("m4.tip.juna") ? 60 : 130;
		Actor tray = s.cast("m4.tray", "lift:1", Where.map(X0, 105.0, Z, 0.0F));
		// (Its cable ends at the crane's arm.)
		tray.state = com.phiro.sabercraft.voyage.vehicle.Craft.wheel(122.0);
		s.after(26, () -> {
			s.sound("voyage.crane_loop", tray.pos().add(0.0, 4.0, 0.0), 1.0F, 1.0F);
			// (It rests at each corner: else the curve would swing over it.)
			tray.ride(Track.from(X0, 105.0, Z).rest(LIFT).to(UP - LIFT, X0, TOP, Z).rest(6).to(OVER - UP - 6, WALL, TOP, Z).rest(hangs).to(120, X1, TOP, Z).rest(8).to(150, X1, 106.02, Z).level(),
					() -> landed(s));
		});
		s.after(26 + 60, () -> s.radio("m31", "m4.lift.1"));
		s.after(26 + OVER, () -> {
			s.sound("voyage.lift_stop", tray.pos().add(0.0, 4.0, 0.0), 1.0F, 0.8F);
			s.shake(0.5, 10);
			s.set("tmp.hangs");
			s.radio("m31", s.has("m4.tip.juna") ? "m4.lift.2.juna" : "m4.lift.2");
		});

		if (hangs > 100) {
			s.after(26 + OVER + 34, () -> s.bark("g.wall.1", "m4.lift.3"));
			s.after(26 + OVER + 74, () -> s.bark("g.wall.2", "m4.lift.4"));
			s.after(26 + OVER + 100, () -> s.bark("g.wall.1", "m4.lift.5"));
			s.after(26 + OVER + hangs, () -> s.bark("g.wall.2", "m4.lift.6"));
		} else {
			s.after(26 + OVER + 20, () -> s.bark("g.wall.1", "m4.lift.3"));
		}

		s.after(26 + OVER + hangs + 30, () -> s.unset("tmp.hangs"));
	}

	/** Two below look up while it hangs: whoever stands sticks out over its sides. */
	public static void lifting(VoyageSession s) {
		Actor tray = s.actor("m4.tray");

		if (tray == null) {
			return;
		}

		Vec3 pos = s.pos();

		// (While it moves, only those two find anybody in it, and only whoever stands up while it hangs.)
		if (!s.has("tmp.spotted")) {
			Fights.wonder(s);
		}

		// Out of it after all: over the wall one is where one is.
		if (s.age() > 40 && (Math.abs(pos.x - tray.x) > 2.4 || Math.abs(pos.z - tray.z) > 2.4)) {
			if (pos.x > 388.0 || pos.x > 384.0 && pos.y > 110.5 && s.player().onGround()) {
				landed(s);
			} else if (pos.y < tray.y - 3.0) {
				s.fail("fail.fall");
			}

			return;
		}

		if (s.has("tmp.hangs") && !s.player().isShiftKeyDown() && !s.has("tmp.spotted")) {
			int seen = s.add("tmp.stood", 1);

			if (seen == 14) {
				s.bark("g.wall.1", "m4.lift.7");
				s.hint("hint.m4.sneak");
			} else if (seen > 52) {
				s.set("tmp.spotted");
				s.set("m4.loud");
				s.bark("g.wall.1", "m4.lift.8");
				Fights.raise(s, "wall");
			}
		}
	}

	private static void landed(VoyageSession s) {
		s.set("m4.way.crane");
		s.show("fort.crate.landed", true);
		s.dismiss("m4.tray");
		s.sound("voyage.lift_stop", s.pos(), 1.0F, 1.0F);
		s.radio("m31", "m4.lift.9");
		s.go("m4", "inside");
	}

	/** Whether one has got in by a way of one's own (over the wall, through the yard): that counts as well. */
	public static boolean within(VoyageSession s) {
		String zone = s.zone("in.fort.");
		Vec3 pos = s.pos();
		boolean inside = !zone.isEmpty() && !zone.equals("in.fort.drain") && !zone.equals("in.fort.wreck") && !zone.equals("in.fort.gate");
		return inside || pos.x > 394.5 && pos.x < 421.5 && pos.z > 98.0 && pos.z < 125.0 && pos.y > 105.0 && pos.y < 112.5 && s.player().onGround();
	}

	// --- The path ------------------------------------------------------------------------------------------------

	/** The narrow place where the gulls sit. */
	private static boolean gulls(Vec3 at) {
		return at.x > 381.0 && at.x < 396.0 && at.z > 135.0 && at.y > 98.0 && at.y < 108.0;
	}

	public static void path(VoyageSession s) {
		s.cast("m4.gulls", "gulls:7", Where.map(389.0, 101.0, 140.5, 0.0F)).hidden = true;
		// Two on the catwalk under the landing pad; they look at the sea and talk.
		Fights.guard(Garrison.man(s, "g.pad.1", "storm", "pad", "fort.catwalk"));
		s.actor("g.pad.1").yaw = 180.0F;
		Fights.guard(Garrison.man(s, "g.pad.2", "storm", "pad", "fort.post.11"));
		s.spot("m4.grate", "fort.grate").hold(34).radius(1.0F);
	}

	public static void onPath(VoyageSession s) {
		Vec3 pos = s.pos();

		if (gulls(pos) && !s.has("m4.tip.marl") && !s.player().isShiftKeyDown() && s.player().getDeltaMovement().horizontalDistanceSqr() + s.player().getKnownMovement().horizontalDistanceSqr() > 0.004) {
			int steps = s.add("tmp.steps", 1);

			if (steps == 8) {
				s.hint("hint.m4.sneak");
				s.sound("voyage.gull", pos.add(3.0, 1.0, 0.0), 0.8F, 1.1F);
				s.after(26, () -> s.bark("g.wall.1", "m4.cliff.1"));
			} else if (steps == 40) {
				startle(s, pos);
				s.after(24, () -> s.bark("g.wall.1", "m4.cliff.2"));
			} else if (steps == 80) {
				startle(s, pos);
				s.set("m4.loud");
				s.bark("g.wall.1", "m4.cliff.3");
				Fights.noise(s, pos, 40.0);
			}
		} else if (gulls(pos) && s.has("m4.tip.marl") && s.every("m4.fish", 100000)) {
			startle(s, pos.add(0.0, -6.0, 14.0));
			com.phiro.sabercraft.voyage.Finds.say(s, "m4.cliff.fish");
		}

		// Under the catwalk: what the two above say.
		if (pos.y < 96.0 && pos.x > 404.0 && !s.has("m4.heard.pad") && !Fights.alarm(s, "pad")) {
			s.set("m4.heard.pad");
			chat(s, "m4.cliff.talk.", new int[] {1, 2, 1, 2, 1, 2, 1, 1}, "g.pad.1", "g.pad.2");
		}

		if (words(s).equals("climb")) {
			Help.on(s, "climb", 900, "kestrel", "m4.help.climb");
		} else if (s.has("w.open.fort.grate")) {
			Help.on(s, "pipe", 700, "kestrel", "m4.help.pipe");
		} else if (pos.y > 101.5) {
			Help.on(s, "ledge", 900, "kestrel", "m4.help.ledge");
		} else {
			Help.on(s, "cave", 900, "kestrel", "m4.help.cave.1", "m4.help.cave.2");
		}

		String zone = s.zone("in.fort.");

		if (zone.startsWith("in.fort.drain") && pos.x < 409.5 || within(s) || s.near("fort.roofs.1", 3.5) || pos.y > 109.0 && pos.x > 422.0) {
			s.set("m4.way.cliff");
			s.set("m4.way.roof", pos.y > 105.0);
			s.go("m4", "inside");
		}
	}

	private static void startle(VoyageSession s, Vec3 at) {
		Actor gulls = s.actor("m4.gulls");

		if (gulls != null) {
			gulls.hidden = false;
		}

		for (int i = 0; i < 3; i++) {
			int n = i;
			s.after(1 + i * 7, () -> s.sound("voyage.gull", at.add(n * 2.0 - 2.0, 2.0, 2.0), 1.4F, 0.9F + n * 0.12F));
		}

		s.effect("dust", at.add(0.0, 0.2, 1.2), 0.8);
	}

	/** Two who talk over the player's head: one line after the other, each as long as it takes to read. */
	public static void chat(VoyageSession s, String key, int[] who, String one, String two) {
		int at = 10;

		for (int i = 0; i < who.length; i++) {
			String line = key + (i + 1);
			String speaker = who[i] == 1 ? one : two;
			s.after(at, () -> {
				Actor actor = s.actor(speaker);

				if (actor != null && !actor.down() && Fights.seen(s) < 0.99F) {
					actor.act("talk");
					s.overhear(speaker, line);
				}
			});
			at += com.phiro.sabercraft.voyage.Film.reading(line) + 12;
		}
	}

	public static void grate(VoyageSession s) {
		s.show("open.fort.grate", true);
		s.unspot("m4.grate");
		s.sound("voyage.grate", Where.of("fort.grate").at(), 0.9F, 1.0F);
		Fights.noise(s, s.pos(), 5.0);
	}

	// --- The gate ------------------------------------------------------------------------------------------------

	/** Bound, without a blade, beside him; nobody thinks anything of it. */
	/** The sergeant steps into the gateway before anybody is through it, and the one from the road takes his place beside it. */
	public static void stops(VoyageSession s) {
		Actor sergeant = s.actor("g.gate.2");
		Actor man = s.actor("g.court");

		if (sergeant != null) {
			Fights.post(sergeant, Where.map(377.9, 106.0, 113.1, 90.0F));
		}

		if (man != null) {
			Fights.guard(Fights.patrol(man, List.of(Where.map(376.4, 106.0, 116.9, 120.0F))));
		}
	}

	/** Rifles at whoever comes with him, until the sergeant has made up his mind. */
	public static void guns(VoyageSession s) {
		for (String key : List.of("g.gate.1", "g.court")) {
			Actor man = s.actor(key);

			if (man != null) {
				man.brain = null;
				man.stop();
				man.lookAt(s.eye(), 360.0F, true);
				man.act("aim");
				s.sound("voyage.rifle_ready", man.eye(), 1.0F, 1.0F);
			}
		}
	}

	/** He speaks to them himself: no guard any more for as long as it takes, but somebody who looks at them. */
	public static void asks(VoyageSession s) {
		Actor sergeant = s.actor("g.gate.2");

		if (sergeant != null) {
			sergeant.brain = null;
			sergeant.stop();
			sergeant.act("");
		}
	}

	/** They may pass: the rifles go down, he steps out of the way. */
	public static void lets(VoyageSession s) {
		for (String key : List.of("g.gate.1", "g.court")) {
			Actor man = s.actor(key);

			if (man != null && man.act.equals("aim")) {
				man.act("ready");
			}
		}

		Actor sergeant = s.actor("g.gate.2");

		if (sergeant != null) {
			sergeant.brain = null;
			s.walk(sergeant, Where.map(377.2, 106.0, 110.9, 60.0F), 1.5, null);
		}
	}

	public static void bound(VoyageSession s) {
		s.set("tmp.unarmed");
		s.set("tmp.bound");
		Fights.truce(s, 100);
	}

	/** Whoever is led away walks beside the one who leads. */
	public static void beside(VoyageSession s) {
		Fights.truce(s, 60);
		Actor hale = s.actor("hale");

		if (hale == null || s.talking() || s.filming()) {
			return;
		}

		double far = hale.distance(s.pos());
		Vec3 goal = hale.goal();

		// He does not leave a prisoner behind: he stands and waits for whoever looks round.
		if (far < 3.6 || goal == null || goal.distanceTo(s.pos()) < goal.distanceTo(hale.pos())) {
			hale.waits = false;
		} else if (far > 5.5) {
			hale.waits = true;
		}

		if (hale.waits) {
			hale.lookAt(s.eye(), 8.0F, true);
		}

		if (far > 7.0 && s.every("m4.near", 120)) {
			s.bark("hale", "m4.side.near");
		}

		if (far > 16.0) {
			if (s.add("tmp.strayed", 1) > 160) {
				s.fail("fail.m4.stray");
			}
		} else {
			s.count("tmp.strayed", 0);
		}
	}
}
