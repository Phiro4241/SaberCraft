package com.phiro.sabercraft.voyage.quest.m5;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Help;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.force.Movable;

/**
 * Phase 34: the chasm. Three grooves in the floor, three piers too low to stand on; a block pushed
 * along its groove onto its pier brings that up. The first block stands ready, the second beside its
 * groove, and what stands on the third is not a block.
 */
public final class Piers {
	private static final double FLOOR = 24.0;
	private static final double DEEP = 21.0;
	/** Where the grooves end. */
	private static final double EDGE = 283.2;
	private static final Where SECOND = Where.map(729.2, FLOOR, 267.0, 14.0F);
	private static final Where THIRD = Where.map(740.4, 28.0, 279.6, 30.0F);

	private Piers() {
	}

	private static boolean up(VoyageSession s, int lane) {
		return s.has("m5.pier." + lane);
	}

	private static Where ring(int lane) {
		return Where.of("ruin.push." + lane);
	}

	/** What there is to do next, whichever of the three it is. */
	public static String words(VoyageSession s) {
		return !up(s, 1) ? "goal.m5.piers.1" : !up(s, 2) ? "goal.m5.piers.2" : !up(s, 3) ? s.has("m5.crab.gone") ? "goal.m5.piers.4" : "goal.m5.piers.3" : "goal.m5.piers";
	}

	/** The block that is next, and once all three are up, the door beyond. */
	public static Vec3 goal(VoyageSession s) {
		if (up(s, 1) && up(s, 2) && up(s, 3)) {
			return Where.of("ruin.door2").at();
		}

		int lane = !up(s, 1) ? 1 : !up(s, 2) ? 2 : 3;
		Movable block = Force.movable(s, "m5.block." + lane);
		return block != null && !block.placed() && (lane == 2 || s.has("m5.crab.gone")) ? block.actor.pos().add(0.0, 1.0, 0.0) : ring(lane).at();
	}

	public static void enter(VoyageSession s) {
		s.set("skill.pull");
		s.set("skill.push");

		if (!up(s, 1)) {
			s.cast("m5.block.1", "stone:block", ring(1)).attentive = false;
			ready(s, 1);
		}

		if (!up(s, 2)) {
			Force.movable(s, "m5.block.2", "stone:block", SECOND, 1.3).size(0.8, 1.7).to(ring(2), x -> ready(x, 2));
		}

		if (!up(s, 3)) {
			Movable third = Force.movable(s, "m5.block.3", "stone:block", THIRD, 1.3).size(0.8, 1.7);

			if (s.has("m5.crab.gone")) {
				third.to(ring(3), x -> ready(x, 3));
			} else {
				Actor crab = Fights.foe(s, "m5.crab", "limecrab", ring(3).facing(200.0F));
				Fights.then(crab, x -> {
					x.set("m5.crab.gone");
					third.to(ring(3), y -> ready(y, 3));
					x.after(30, () -> x.bark("me", "m5.piers.3"));
					x.after(110, () -> x.bark("me", "m5.piers.2"));
				});
			}
		}
	}

	/** A block stands at the head of its groove: from behind, a push sends it off. */
	private static void ready(VoyageSession s, int lane) {
		Where from = ring(lane);
		Force.lever(s, "m5.lane." + lane, from.plus(0.0, 0.95, 0.0), x -> {
			if (x.pos().z > from.at().z + 0.9) {
				// From the wrong side it only knocks against its ring.
				x.sound("voyage.door_stone", from.at(), 0.7F, 1.3F);
				x.effect("dust", from.at(), 0.5);
				x.hint("m5.piers.side");
				return;
			}

			Force.unlever(x, "m5.lane." + lane);
			slide(x, lane);
		}).push().again().range(12.0);
	}

	private static void slide(VoyageSession s, int lane) {
		Actor block = s.actor("m5.block." + lane);
		Where from = ring(lane);
		Where to = Where.of("ruin.push." + lane + ".to");

		if (block == null) {
			return;
		}

		int along = (int) Math.round((EDGE - from.at().z) * 3.2);
		int over = 10 + lane * 3;
		double high = FLOOR + 0.2;
		s.sound("voyage.grate", from.at(), 1.2F, 0.7F);
		s.shake(0.3, along);

		for (int t = 4; t < along; t += 6) {
			s.after(t, () -> s.effect("dust", block.pos(), 0.6));
		}

		block.ride(Track.from(from.at().x, FLOOR, from.at().z).to(along, to.at().x, FLOOR, EDGE).to(over / 2, to.at().x, high, (EDGE + to.at().z) * 0.5).to(over / 2 + 2, to.at().x, DEEP, to.at().z), () -> {
			s.shake(0.8, 14);
			s.sound("voyage.crab_slam", to.at(), 1.2F, 0.6F);
			s.effect("dust", to.at(), 1.8);
			s.after(16, () -> rises(s, lane, block, to.at()));
		});
	}

	/** Its weight does it: the pier comes up while the block sinks into it. */
	private static void rises(VoyageSession s, int lane, Actor block, Vec3 to) {
		int ticks = 46;
		s.sound("voyage.pillar_rise", to, 1.4F, 1.0F);
		Actor head = s.cast("m5.head." + lane, "stone:pier", Where.map(to.x, DEEP, to.z, 0.0F));
		head.attentive = false;
		head.ride(Track.from(to.x, DEEP, to.z).to(ticks, to.x, FLOOR, to.z), () -> {
			s.set("m5.pier." + lane);
			s.show("ruin.push." + lane + ".set", true);
			s.sound("voyage.lift_stop", to, 1.0F, 0.8F);
			s.shake(0.3, 8);
			s.dismiss("m5.block." + lane);
			// (The blocks need a moment to be seen.)
			s.after(6, () -> s.dismiss("m5.head." + lane));

			if (lane == 1) {
				s.bark("me", "m5.piers.1");
			}
		});
		block.ride(Track.from(to.x, DEEP, to.z).to(ticks, to.x, FLOOR - 1.72, to.z), null);
	}

	public static void tick(VoyageSession s) {
		if (!s.every("m5.piers", 10)) {
			return;
		}

		for (int lane = 2; lane <= 3; lane++) {
			Movable block = Force.movable(s, "m5.block." + lane);

			// Down in the water it is of no use to anyone.
			if (block != null && !up(s, lane) && block.actor.y < 18.0 && !block.placed()) {
				s.effect("splash", block.actor.pos(), 1.4);
				block.reset();
				s.effect("dust", block.actor.pos(), 1.2);
				s.hint("m5.piers.lost");
			}
		}

		Help.think(s, words(s), 90, up(s, 1) ? up(s, 2) ? "m5.think.piers.3" : "m5.think.piers.2" : "m5.think.piers.1");

		// Whoever stands before it for long is told what they could see.
		if (!up(s, 1) && s.age() == 900 || up(s, 1) && !up(s, 2) && s.add("tmp.slow", 1) == 120) {
			s.hint(up(s, 1) ? "m5.piers.pull" : "hint.skill.push");
		}
	}
}
