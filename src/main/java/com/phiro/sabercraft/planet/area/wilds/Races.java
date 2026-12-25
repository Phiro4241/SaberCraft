package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: the race courses: ground a speeder runs well on, gates, flags, lamps for the night, ramps to jump from. */
final class Races {
	private Races() {
	}

	static void build(Ground g) {
		course(g, "a", Lines.RACE_A);
		course(g, "b", Lines.RACE_B);
		course(g, "c", Lines.RACE_C);
	}

	/** A course's line; the second one crosses the old salt track by the lifts at its own height. */
	static Track track(Ground g, double[][] gates) {
		Track track = Track.over(g, 5, 0.34, gates);
		return gates == Lines.RACE_B ? track.level(606.4, 304.5, 57.0, 0.3) : track;
	}

	private static void course(Ground g, String name, double[][] gates) {
		Track track = track(g, gates);
		track.lay(g, 4.0, 4.0, 0.9, (x, z, along, side, kind) -> worn(g, x, z, side, kind));

		for (int i = 0; i < gates.length; i++) {
			double along = track.nearest(gates[i][0], gates[i][1]);
			Spots.mark(g, "race." + name + "." + i, gates[i][0], gates[i][1], track.yaw(along));
		}
	}

	/** Where many went at speed the crust is gone. */
	private static BlockState worn(Ground g, int x, int z, double side, Ground.Kind kind) {
		if (Math.abs(side) > 1.6 || g.random(x, z, 611) < 0.35) {
			return null;
		}

		return switch (kind) {
			case SALT, SALT_DIRTY -> OsmaraBlocks.SALT_DIRTY.state();
			case REEF, ROCK, SHELLS -> OsmaraBlocks.SHELL_GRIT.state();
			default -> null;
		};
	}
}
