package com.phiro.sabercraft.voyage.quest.m5;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Lessons;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.force.ForceData;
import com.phiro.sabercraft.voyage.force.Movable;

/**
 * Phase 34: the stone over the doorway. First it is held up (a pull) until whoever lies under it has
 * crept out; then it tips, and has to be got rid of (a push).
 */
public final class Lintel {
	private static final double X = 734.5;
	private static final double Z = 261.0;
	private static final double LOW = 25.25;
	private static final double HIGH = 29.0;
	/** How long the stone must be held up until he is out from under it. */
	private static final int CREEP = 84;
	private static final Vec3 UNDER = new Vec3(733.5, 24.0, 260.4);
	private static final Vec3 OUT = new Vec3(732.4, 24.0, 256.6);
	/** How long it takes to tip over. */
	private static final int TIPS = 170;

	private Lintel() {
	}

	public static Where low() {
		return Where.map(X, LOW, Z, 0.0F);
	}

	public static Where high() {
		return Where.map(X, HIGH, Z, 0.0F);
	}

	/** Under it, before and after it came down. */
	public static Actor rusk(VoyageSession s) {
		Actor rusk = s.cast("rusk", "rusk", Where.map(UNDER.x, UNDER.y, UNDER.z, 170.0F));
		rusk.pose(Actor.Pose.KNEEL).act("kneelhurt");
		rusk.attentive = false;
		return rusk;
	}

	public static void enter(VoyageSession s) {
		s.show("ruin.lintel.gone", true);
		s.set("skill.pull");

		if (s.has("m5.rusk.out")) {
			Actor rusk = s.cast("rusk", "rusk", Where.map(OUT.x, OUT.y, OUT.z, 180.0F));
			rusk.pose(Actor.Pose.KNEEL).act("kneelhurt");

			if (s.has("w.ruin.lintel.broken")) {
				s.after(20, () -> speaks(s));
			} else {
				tips(s, s.count("help.m5.tip") > 0 ? TIPS + 100 : TIPS, 0.0);
			}

			return;
		}

		rusk(s);
		Movable stone = Force.movable(s, "m5.lintel", "stone:lintel", low(), 1.15).size(1.4, 2.0).rail(high().at(), null).again().sinks(s.count("help.m5.lintel") > 1 ? 0.7 : 1.15);
		stone.share(0.3);
		Lessons.known(s, "skill.pull");
		// (The hand is still out from the film, until they hold it themselves.)
		s.count(Force.HAND, 2);
		s.after(10, () -> s.hint("hint.skill.pull"));
	}

	/** Small stones and dust round the great one leave the ground, as long as it is held. */
	static void floats(VoyageSession s) {
		s.effect("lifted", new Vec3(X, 24.05, Z - 1.6), 2.6);
	}

	public static void tick(VoyageSession s) {
		if (s.has("m5.rusk.out")) {
			return;
		}

		Movable stone = Force.movable(s, "m5.lintel");
		Actor rusk = s.actor("rusk");

		if (stone == null || rusk == null || s.failing()) {
			return;
		}

		if (!s.has("tmp.gripped")) {
			// Their hand holds it, but only just.
			stone.share(0.3 + Math.sin(s.time() * 0.9) * 0.012);

			if (s.time() % 14 == 0) {
				floats(s);
			}

			if (s.time() % 9 == 0) {
				s.effect("dust", new Vec3(X - 2.5 + s.random.nextDouble() * 5.0, stone.actor.y, Z - 1.5 + s.random.nextDouble() * 2.5), 0.4);
			}

			if (stone.held()) {
				s.set("tmp.gripped");
				s.count(Force.HAND, 0);
				s.sound("voyage.force_catch", null, 0.8F, 1.15F);
				s.bark("rusk", "m5.hold.1");
			} else if (s.add("tmp.wait", 1) == 240) {
				s.set("tmp.gripped");
				s.count(Force.HAND, 0);
				s.hint("hint.skill.pull");
			}

			return;
		}

		if (s.time() % 26 == 0) {
			s.sound("voyage.heartbeat", null, 0.8F, 1.0F);
		}

		if (stone.held()) {
			// It hangs on the hand: what lies about there rises with it, grit runs off it, and the view trembles.
			if (s.time() % 12 == 0) {
				floats(s);
			}

			if (s.time() % 17 == 0) {
				s.effect("dust", new Vec3(X - 2.4 + s.random.nextDouble() * 4.8, stone.actor.y, Z - 1.5), 0.45);
			}

			if (s.time() % 8 == 0) {
				s.shake(0.10, 10);
			}
		}

		if (stone.held() && stone.share() > 0.42) {
			int crept = s.add("tmp.crept", 1);
			double t = Math.min(1.0, crept / (double) CREEP);
			Vec3 at = UNDER.lerp(OUT, t);
			rusk.x = at.x + Math.sin(crept * 0.5) * 0.03;
			rusk.z = at.z;
			rusk.driven = 0.05F;

			if (crept == 34) {
				s.bark("rusk", "m5.hold.2");
			} else if (crept == CREEP) {
				out(s);
				return;
			}

			s.count("tmp.low", 0);
		} else if (!stone.held() && stone.share() < 0.05) {
			int low = s.add("tmp.low", 1);

			if (low == 4) {
				s.bark("rusk", "m5.hold.5");
				s.shake(0.4, 10);
			} else if (low == 70) {
				s.add("help.m5.lintel", 1);
				s.sound("voyage.door_stone", low().at(), 1.4F, 0.7F);
				s.fail("fail.m5.lintel");
			}
		}
	}

	private static void out(VoyageSession s) {
		s.set("m5.rusk.out");
		s.count(Force.HAND, 0);
		s.bark("rusk", "m5.hold.3");
		s.after(16, () -> {
			ForceData.of(s).movables.remove("m5.lintel");
			ForceData.of(s).held = null;
			Actor held = s.actor("m5.lintel");
			double off = held == null ? 0.0 : held.y - HIGH;
			s.dismiss("m5.lintel");
			tips(s, TIPS, off);
		});
	}

	/** It has lost its hold: it leans, and leans further, towards those who stand before it. */
	private static void tips(VoyageSession s, int ticks, double off) {
		s.set("skill.push");
		Actor slab = s.cast("m5.slab", "stone:lintel", high());
		slab.attentive = false;
		// (It was held a little lower or higher than it leans from: it gets there by and by.)
		slab.y += off;
		s.sound("voyage.door_stone", high().at(), 1.3F, 0.8F);
		s.bark("rusk", "m5.hold.4");
		Lessons.known(s, "skill.push");
		s.after(12, () -> s.hint("hint.skill.push"));

		for (int i = 0; i <= ticks; i++) {
			int now = i;
			s.after(i, () -> {
				if (!s.has("tmp.flung")) {
					double t = now / (double) ticks;
					slab.pitch = (float) (-34.0 * t * t);
					slab.y = HIGH - 1.1 * t * t + off * Math.max(0.0, 1.0 - now / 14.0);
					slab.z = Z - 1.3 * t;

					if (now % 12 == 0) {
						s.effect("dust", slab.pos().add(s.random.nextDouble() * 5.0 - 2.5, 0.0, -1.6), 0.5);
					}

					if (now % 30 == 8) {
						s.sound("voyage.grate", slab.pos(), 0.9F, 0.6F);
						s.shake(0.2 + 0.4 * t, 12);
					}
				}
			});
		}

		Force.lever(s, "m5.tip", Where.map(X, 28.6, 259.6, 0.0F), x -> fling(x, slab)).push().range(16.0);
		s.after(ticks + 1, () -> {
			if (!s.has("tmp.flung")) {
				Force.unlever(s, "m5.tip");
				slab.ride(Track.from(slab.x, slab.y, slab.z).to(9, X, 24.2, 257.6), null);
				s.add("help.m5.tip", 1);
				s.after(8, () -> {
					s.shake(1.0, 16);
					s.sound("voyage.crab_slam", slab.pos(), 1.6F, 0.5F);
				});
				s.fail("fail.m5.lintel");
			}
		});
	}

	private static void fling(VoyageSession s, Actor slab) {
		s.set("tmp.flung");
		s.shake(0.9, 14);
		s.sound("voyage.force_push", null, 1.4F, 0.8F);
		slab.ride(Track.from(slab.x, slab.y, slab.z).to(7, X, 28.4, 264.0).to(8, X, 25.0, 270.0), () -> {
			s.shake(1.3, 26);
			s.sound("voyage.quake", slab.pos(), 1.2F, 1.2F);
			s.sound("voyage.crab_slam", slab.pos(), 1.6F, 0.6F);

			for (int i = 0; i < 6; i++) {
				s.effect("dust", slab.pos().add(s.random.nextDouble() * 7.0 - 3.5, 0.4, s.random.nextDouble() * 4.0 - 4.0), 2.4);
			}

			s.effect("debris", slab.pos(), 2.0);
			s.dismiss("m5.slab");
			s.show("ruin.lintel.broken", true);
			s.after(64, () -> speaks(s));
		});
	}

	/** It is quiet again. He gets up. */
	private static void speaks(VoyageSession s) {
		Actor rusk = s.actor("rusk");

		if (rusk != null) {
			rusk.pose(Actor.Pose.STAND).act("");
			rusk.attentive = true;
			s.walk(rusk, Where.map(733.0, 24.0, 256.0, 200.0F), 0.8, null);
		}

		s.after(30, () -> {
			if (s.pos().distanceTo(OUT) > 9.0 && s.pos().z > 258.0) {
				s.bark("rusk", "m5.trap.6");
			}

			s.talk("m5.rusk", () -> {
				s.set("m5.rusk");
				s.next("m5", "hold");
			}, "rusk");
		});
	}
}
