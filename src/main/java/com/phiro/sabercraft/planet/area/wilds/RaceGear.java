package com.phiro.sabercraft.planet.area.wilds;

import java.util.ArrayList;
import java.util.List;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: what stands on the three courses: poles in pairs, stakes along the edges, ropes and arrows outside the bends, ramps to jump from, the places where they start. */
final class RaceGear {
	private RaceGear() {
	}

	static void build(Ground g) {
		// (The starts first: they level the ground the first poles and lamps stand on.)
		start(g, 0, Lines.RACE_A, 1);
		start(g, 1, Lines.RACE_B, -1);
		start(g, 2, Lines.RACE_C, 1);
		course(g, 0, Lines.RACE_A);
		course(g, 1, Lines.RACE_B);
		course(g, 2, Lines.RACE_C);
	}

	/** A bend: where it begins and ends, by how many degrees it turns (right is positive). */
	private record Bend(int from, int to, double turn) {
		/** The side one would leave it on. */
		int outside() {
			return this.turn > 0 ? -1 : 1;
		}

		boolean over(double along, double before, double after) {
			return along >= this.from - before && along <= this.to + after;
		}
	}

	private static List<Bend> bends(Track track) {
		List<Bend> all = new ArrayList<>();
		int from = -1;
		int quiet = 0;
		double sign = 0.0;
		double turn = 0.0;

		// (Over the end of the round once more: the last bend may go on behind the start.)
		for (int i = 0; i <= track.length; i++) {
			double bend = track.bend(i);
			boolean on = Math.abs(bend) > Races.BEND && i < track.length;

			if (from >= 0 && (!on && ++quiet > 7 || on && Math.signum(bend) != sign || i == track.length)) {
				all.add(new Bend(from, i - quiet, turn));
				from = -1;
			}

			if (on) {
				if (from < 0) {
					from = i;
					turn = 0.0;
					sign = Math.signum(bend);
				}

				quiet = 0;
				turn += Math.toDegrees(bend);
			}
		}

		return all;
	}

	/** Whether something may stand beside a course: not on a way or another course, not in a named place, about as high as the course is. */
	private static boolean room(Ground g, Track track, double[] at, double along) {
		return !g.lane(at[0], at[1]) && !Places.inside((int) at[0], (int) at[1]) && Math.abs(g.feet(at[0], at[1]) - track.beside(along, 0.0)[2]) < 2.2;
	}

	/** The lowest ground under something that wide: on a step it stands on the lower one, and none of it hangs in the air. */
	private static double low(Ground g, double[] at, double yaw, double half) {
		double a = Math.toRadians(yaw);
		double low = g.feet(at[0], at[1]);

		for (double s = -half; s <= half; s += half / 2.0) {
			low = Math.min(low, g.feet(at[0] + Math.cos(a) * s, at[1] + Math.sin(a) * s));
		}

		return low;
	}

	/** How far from its middle the post of a gate stands (not on a way or another course that runs beside this one); NaN: there is no room for one. */
	private static double post(Ground g, Track track, double along, int side) {
		for (double wide = Races.HALF + 1.2; wide < 10.0; wide += 0.6) {
			if (room(g, track, track.beside(along, side * wide), along)) {
				return wide;
			}
		}

		return Double.NaN;
	}

	/** Whether something of another place stands there, or the edge of a pool. */
	private static boolean gone(double[] at) {
		for (double[] spot : GONE) {
			if (Math.hypot(at[0] - spot[0], at[1] - spot[1]) < 1.0) {
				return true;
			}
		}

		return false;
	}

	private static final double[][] GONE = {{464.4, 541.9}, {608.6, 304.4}, {464.3, 514.1}, {466.9, 563.6}, {468.3, 571.3}};

	private static double towards(double[] from, double[] to) {
		return Math.toDegrees(Math.atan2(-(to[0] - from[0]), to[1] - from[1]));
	}

	private static void course(Ground g, int n, double[][] gates) {
		Track track = Races.track(g, gates);
		List<Bend> bends = bends(track);
		double[] at;

		for (int i = 0; i < gates.length; i++) {
			double along = track.nearest(gates[i][0], gates[i][1]);

			for (int side = -1; side <= 1; side += 2) {
				double wide = post(g, track, along, side);

				if (Double.isNaN(wide)) {
					continue;
				}

				at = track.beside(along, side * wide);

				if (n == 2 && (side > 0) == (i % 2 == 0)) {
					// The night course has a lamp at every gate.
					double[] lamp = track.beside(along + 1.4, side * (wide + 0.4));

					if (room(g, track, lamp, along)) {
						Routes.lampPole(g, lamp[0], lamp[1], track.yaw(along) + (side > 0 ? -90 : 90) + 180.0, 2 + 4 * i);
					}
				}


				if (!gone(at)) {
					g.put("w_race_pole", at[0], at[1], track.yaw(along) + (side > 0 ? 0 : 180), n + 3 * i);
					g.take(at[0], at[1], 1.0, 2);
				}
			}
		}

		for (Bend bend : bends) {
			if (Math.abs(bend.turn) < 26.0) {
				continue;
			}

			// Arrows on its outside, turned to whoever comes: the first one is seen before the bend begins.
			int side = bend.outside();

			for (double along = bend.from + 5.0; along < bend.to + 3.0; along += 8.5) {
				for (double wide = Races.HALF + 3.4; wide < 11.0; wide += 0.7) {
					at = track.beside(along, side * wide);

					if (room(g, track, at, along) && g.taken(at[0], at[1]) < 2) {
						double yaw = towards(at, track.beside(along - 20.0, 0.0));
						g.c.prop("w_race_chevron", at[0], low(g, at, yaw, 0.7), at[1], (float) yaw, (bend.turn > 0 ? 0 : 1) + 2 * n);
						g.take(at[0], at[1], 1.2, 2);
						break;
					}
				}
			}

			// A rope along it.
			for (double along = bend.from - 6.0; along < bend.to + 4.0; along += 3.0) {
				at = track.beside(along + 1.5, side * (Races.HALF + 2.0));

				if (room(g, track, at, along) && room(g, track, track.beside(along, side * (Races.HALF + 2.0)), along) && room(g, track, track.beside(along + 3.0, side * (Races.HALF + 2.0)), along)) {
					double yaw = track.yaw(along + 1.5) + 90.0;
					g.c.prop("w_race_rope", at[0], low(g, at, yaw, 1.5), at[1], (float) yaw, (int) along / 3 * 3 + n);
				}
			}
		}

		// Low stakes along both edges, red on the left and green on the right as at sea.
		for (double along = 6.0; along < track.length - 4; along += 8.0) {
			for (int side = -1; side <= 1; side += 2) {
				double here = along;
				int out = side;
				boolean roped = bends.stream().anyMatch(b -> Math.abs(b.turn) >= 26.0 && b.outside() == out && b.over(here, 5.0, 3.0));
				at = track.beside(along, side * (Races.HALF + 1.1));

				double yaw = track.yaw(along) + 180.0;
				double low = low(g, at, yaw, 0.15);

				// (Not in the small pool of the flats that reaches up to the edge of the third course.)
				if (!roped && !gone(at) && room(g, track, at, along) && Math.hypot(at[0] - 463.0, at[1] - 556.0) > 4.2) {
					g.c.prop("w_race_stake", at[0], low, at[1], (float) yaw, side < 0 ? 0 : 1);
				}
			}
		}

		// Ramps: where it goes straight on for long enough before and behind them, on the right side only, so that nobody has to.
		// (Whoever flies cannot steer; and at night nobody would see them in time.)
		if (n == 1) {
			for (int i : new int[] {13, 31}) {
				double a = track.nearest(gates[i][0], gates[i][1]);
				double b = track.nearest(gates[i + 1][0], gates[i + 1][1]);
				jump(g, track, (a + b) * 0.5, n, i);
			}
		}
	}

	/** Boards that rise over six blocks to two and a half, on trestles; poles with rags beside the edge. */
	private static void jump(Ground g, Track track, double along, int n, int seed) {
		int at = (int) along;
		double foot = track.y[at - 5];

		for (int i = -6; i < 14; i++) {
			if (Math.abs(track.y[Math.min(track.length, at + i)] - foot) > 2.0) {
				return;
			}
		}

		double a = Math.toRadians(track.yaw(along));
		double ux = -Math.sin(a);
		double uz = Math.cos(a);
		double cx = track.x[at];
		double cz = track.z[at];
		BlockState board = OsmaraBlocks.DRIFTWOOD.full();
		int whole = (int) Math.floor(foot + 0.3);

		for (int x = (int) cx - 9; x <= cx + 9; x++) {
			for (int z = (int) cz - 9; z <= cz + 9; z++) {
				double f = (x + 0.5 - cx) * ux + (z + 0.5 - cz) * uz;
				double s = -(x + 0.5 - cx) * uz + (z + 0.5 - cz) * ux;

				if (f < -5.0 || f > 1.6 || s < 2.9 || s > 5.6) {
					continue;
				}

				double high = Math.min(2.5, Math.floor((f + 5.0) * 0.5 / 0.5) * 0.5 + 0.5);
				double top = whole + high;
				int full = (int) Math.floor(top + 0.01);
				int ground = g.top(x, z);

				if (top - full > 0.3) {
					g.c.set(x, full, z, OsmaraBlocks.DRIFTWOOD.slab());

					if (full - 1 > ground) {
						g.c.set(x, full - 1, z, board);
					}
				} else if (full - 1 > ground) {
					g.c.set(x, full - 1, z, board);
				}

				g.raise(x, z, full - 1);
				g.take(x, z, 2);
			}
		}

		// (Its poles stand on the outer side only: who does not want to jump passes in the middle.)
		for (double f : new double[] {-5.2, 1.4}) {
			double px = cx + ux * f - uz * 5.8;
			double pz = cz + uz * f + ux * 5.8;
			g.put("w_race_pole", px, pz, track.yaw(along), n + 3 * seed);
		}
	}

	/** The post beside the start that the flags hang on: the one of the first gate, or one of their own where that one found no room. */
	private static double[] flagged(Ground g, Track track, int n, int side) {
		double wide = post(g, track, 0.0, side);

		if (!Double.isNaN(wide)) {
			return track.beside(0.0, side * wide);
		}

		double[] at = track.beside(0.0, side * (Races.HALF + 1.2));
		g.put("w_race_pole", at[0], at[1], track.yaw(0.0) + (side > 0 ? 0 : 180), n);
		return at;
	}

	/** Where a course starts: flags over it, a box with the times, benches, a barrel or two. */
	private static void start(Ground g, int n, double[][] gates, int side) {
		Track track = Races.track(g, gates);
		double[] a = flagged(g, track, n, 1);
		double[] b = flagged(g, track, n, -1);

		// A line of dark and pale squares across it, two rows.
		for (int x = (int) gates[0][0] - 8; x <= gates[0][0] + 8; x++) {
			for (int z = (int) gates[0][1] - 8; z <= gates[0][1] + 8; z++) {
				double along = track.nearest(x + 0.5, z + 0.5);
				double[] on = track.beside(along, 0.0);

				if ((along <= 1.0 || along >= track.length) && Math.hypot(x + 0.5 - on[0], z + 0.5 - on[1]) < Races.HALF) {
					g.cover(x, z, ((x + z & 1) == 0 ? OsmaraBlocks.HULL_WHITE : OsmaraBlocks.DEEP_SILT).state());
				}
			}
		}

		Building.span(g.c, "span_flags", a[0], g.feet(a[0], a[1]) + 3.4, a[1], b[0], g.feet(b[0], b[1]) + 3.4, b[1], n + 1);
		String[] things = {"harbour_board", "bench_wood", "bench_wood", "barrel", "crate_stack", "flag_pole"};
		double[][] where = {{3, 8.4}, {6, 9.4}, {9, 9.4}, {12, 9.0}, {13.6, 9.8}, {0.5, 9.4}};

		// (On level ground: where the shore goes up in steps a low board or a bench would be half in the next one. The board last, it is read.)
		for (int i = things.length - 1; i >= 0; i--) {
			double[] at = track.beside(where[i][0], side * (i == 0 ? 7.9 : where[i][1]));

			if (!Places.inside((int) at[0], (int) at[1]) && g.taken(at[0], at[1]) < 2) {
				// (Cut into the slope, not piled up before it: as high as the ground is towards the track.)
				double[] fore = track.beside(where[i][0], side * (where[i][1] - 2.2));
				Make.pad(g, at[0], at[1], i == 0 ? 1.9 : i < 3 ? 1.4 : 0.9, 1.0, (int) Math.floor(Math.min(g.feet(at[0], at[1]), g.feet(fore[0], fore[1])) + 0.6));
			}
		}

		for (int i = 0; i < things.length; i++) {
			double[] at = track.beside(where[i][0], side * where[i][1]);

			if (!Places.inside((int) at[0], (int) at[1]) && g.taken(at[0], at[1]) < 2) {
				g.put(things[i], at[0], at[1], track.yaw(where[i][0]) - side * 90.0, i == 0 ? n : i + n * 3);
				g.take(at[0], at[1], 1.2, 2);
			}
		}

		double[] board = track.beside(where[0][0], side * where[0][1]);
		double along = where[0][0];
		double aside = 7.4;

		if (Places.inside((int) board[0], (int) board[1])) {
			// (Where a named place begins right behind the edge of the road there is room for the board only, a few steps before the line.)
			along = track.length - 4.0;
			aside = 5.6;
			board = track.beside(along, side * 6.5);
			g.put(things[0], board[0], board[1], track.yaw(along) - side * 90.0, n);
		}

		double[] at = track.beside(along, side * aside);
		Make.look(g, "race." + "abc".charAt(n), at[0], at[1], track.yaw(along) + side * 90.0);
	}
}
