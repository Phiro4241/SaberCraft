package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Phase 34: the race courses: a band of rolled ground wide enough for three, the same from the first gate to the last, so that one sees from the saddle where it goes
 * on; darker where everybody drives, a line along its edges, painted stones there in the bends.
 */
final class Races {
	/** Half as wide as the band is. */
	static final double HALF = 5.4;
	/** One over the radius from which on a bend counts as one. */
	static final double BEND = 1.0 / 46.0;

	private Races() {
	}

	static void build(Ground g) {
		course(g, "a", Lines.RACE_A);
		course(g, "b", Lines.RACE_B);
		course(g, "c", Lines.RACE_C);
	}

	/** A course's line; the second one crosses the old salt track by the lifts at its own height. */
	static Track track(Ground g, double[][] gates) {
		Track track = Track.round(g, 16, 0.24, gates);
		return gates == Lines.RACE_B ? track.level(602.0, 304.5, 57.0, 0.2) : track;
	}

	private static void course(Ground g, String name, double[][] gates) {
		Track track = track(g, gates);
		boolean night = gates == Lines.RACE_C;
		track.lay(g, HALF, 6.0, 0.8, (x, z, along, side, kind) -> rolled(g, track, x, z, along, side, night));

		for (int i = 0; i < gates.length; i++) {
			double along = track.nearest(gates[i][0], gates[i][1]);
			Spots.mark(g, "race." + name + "." + i, gates[i][0], gates[i][1], track.yaw(along));
		}
	}

	/** Pale rolled salt over the dark ground of the harbour and the reefs; dark grit over the white of the salt pans. */
	private static BlockState rolled(Ground g, Track track, int x, int z, double along, double side, boolean night) {
		double off = Math.abs(side);
		float chance = g.random(x, z, 611);

		if (off > HALF) {
			// (The edge frays out.)
			return chance < 0.45 ? (night ? OsmaraBlocks.SHELL_GRIT : OsmaraBlocks.SALT_DIRTY).state() : null;
		}

		if (off > HALF - 1.15) {
			if (Math.abs(track.bend(along)) > BEND) {
				return Math.floorMod((int) along, 6) < 3 ? OsmaraBlocks.HULL_RED.state() : OsmaraBlocks.HULL_WHITE.state();
			}

			return (night ? OsmaraBlocks.HULL_WHITE : OsmaraBlocks.ROAD).state();
		}

		// Where everybody drives: on the inside of the bends, in two streaks where it goes straight on.
		double line = Math.clamp(track.bend(along) * 70.0, -2.2, 2.2);
		double worn = Math.abs(Math.abs(side - line) - 0.9);
		boolean streak = worn < 0.62 && chance < 0.9;

		if (night) {
			return (streak ? OsmaraBlocks.ROAD : OsmaraBlocks.SHELL_GRIT).state();
		}

		return streak ? OsmaraBlocks.SHELL_GRIT.state() : chance > 0.985 ? OsmaraBlocks.SALT_CRACKED.state() : OsmaraBlocks.SALT_DIRTY.state();
	}
}
