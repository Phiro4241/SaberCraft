package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: what stands on the three courses: poles in pairs, arrows at sharp bends, ramps to jump from, the places where they start. */
final class RaceGear {
	private RaceGear() {
	}

	static void build(Ground g) {
		course(g, 0, Lines.RACE_A);
		course(g, 1, Lines.RACE_B);
		course(g, 2, Lines.RACE_C);
		start(g, 0, Lines.RACE_A, 1);
		start(g, 1, Lines.RACE_B, -1);
		start(g, 2, Lines.RACE_C, 1);
	}

	private static void course(Ground g, int n, double[][] gates) {
		Track track = Races.track(g, gates);

		for (int i = 0; i < gates.length; i++) {
			double along = track.nearest(gates[i][0], gates[i][1]);

			for (int side = -1; side <= 1; side += 2) {
				double wide = 5.2;

				// (Not on a way or another course that runs beside this one.)
				while (wide < 9.0 && g.lane(track.beside(along, side * wide)[0], track.beside(along, side * wide)[1])) {
					wide += 0.6;
				}

				double[] at = track.beside(along, side * wide);

				if (wide >= 9.0 || Places.inside((int) at[0], (int) at[1])) {
					continue;
				}

				double yaw = track.yaw(along) + (side > 0 ? 0 : 180);

				if (n == 2 && (side > 0) == (i % 2 == 0)) {
					// The night course has a lamp at every gate.
					Routes.lampPole(g, at[0], at[1], track.yaw(along) + (side > 0 ? -90 : 90), 2 + 4 * i);
				}

				double[] pole = n == 2 && (side > 0) == (i % 2 == 0) ? track.beside(along + 1.4, side * (wide + 0.2)) : at;

				if (g.lane(pole[0], pole[1])) {
					pole = track.beside(along - 1.4, side * (wide + 0.2));
				}

				g.put("w_race_pole", pole[0], pole[1], yaw, n + 3 * i);
				g.take(pole[0], pole[1], 1.0, 2);
			}

			// Arrows on the outside of a bend, a little before it is too late.
			double in = track.yaw(Math.max(1, along - 12));
			double out = track.yaw(Math.min(track.length - 1, along + 12));
			double bend = Math.IEEEremainder(out - in, 360.0);

			if (Math.abs(bend) > 42.0 && i > 0 && i < gates.length - 1) {
				double outside = bend > 0 ? -7.6 : 7.6;

				for (int k = 0; k < 2; k++) {
					double[] at = track.beside(along + 2 + k * 5, outside);

					if (g.taken(at[0], at[1]) < 2 && !g.lane(at[0], at[1]) && !Places.inside((int) at[0], (int) at[1]) && Math.abs(g.feet(at[0], at[1]) - at[2]) < 3.0) {
						g.put("w_race_turn", at[0], at[1], in + 180.0 + bend * 0.3, bend > 0 ? 0 : 1);
						g.take(at[0], at[1], 1.4, 2);
					}
				}
			}
		}

		// Ramps: on straight pieces, on one half of the course only, so that nobody has to.
		int jumps = 0;

		for (int i = 1; i + 1 < gates.length && jumps < 4; i++) {
			double a = track.nearest(gates[i][0], gates[i][1]);
			double b = track.nearest(gates[i + 1][0], gates[i + 1][1]);
			double middle = (a + b) * 0.5;
			double turn = Math.abs(Math.IEEEremainder(track.yaw(middle + 9) - track.yaw(middle - 9), 360.0));

			if (b - a < 24.0 || turn > 12.0 || i % 5 != (n + 2) % 5 && jumps > 0) {
				continue;
			}

			double[] ramp = track.beside(middle, 3.5);

			if (!g.lane(ramp[0], ramp[1]) && jump(g, track, middle, n, i)) {
				jumps++;
			}
		}
	}

	/** Boards that rise over six blocks to two and a half, on trestles; poles with rags beside the edge. */
	private static boolean jump(Ground g, Track track, double along, int n, int seed) {
		int at = (int) along;
		double foot = track.y[at - 5];

		for (int i = -6; i < 14; i++) {
			if (Math.abs(track.y[Math.min(track.length, at + i)] - foot) > 2.0) {
				return false;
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

				if (f < -5.0 || f > 1.6 || s < 1.8 || s > 5.2) {
					continue;
				}

				double high = Math.min(2.5, Math.floor((f + 5.0) * 0.5 / 0.5) * 0.5 + 0.5);
				double top = whole + high;
				int full = (int) Math.floor(top + 0.01);
				int ground = g.top(x, z);

				if (top - full > 0.3) {
					g.c.set(x, full, z, OsmaraBlocks.DRIFTWOOD.slab());

					if (full - 1 > ground && f < -0.4) {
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

		return true;
	}

	/** Where a course starts: flags over it, a box with the times, benches, a barrel or two. */
	private static void start(Ground g, int n, double[][] gates, int side) {
		Track track = Races.track(g, gates);
		double[] a = track.beside(0, 5.2);
		double[] b = track.beside(0, -5.2);
		Building.span(g.c, "span_flags", a[0], g.feet(a[0], a[1]) + 3.4, a[1], b[0], g.feet(b[0], b[1]) + 3.4, b[1], n + 1);
		String[] things = {"sign_board", "bench_wood", "bench_wood", "barrel", "crate_stack", "flag_pole"};
		double[][] where = {{3, 7.4}, {6, 8.2}, {9, 8.2}, {12, 7.8}, {13.6, 8.6}, {0.5, 8.4}};

		// (On level ground: where the shore goes up in steps a low board or a bench would be half in the next one. The board last, it is read.)
		for (int i = things.length - 1; i >= 0; i--) {
			double[] at = track.beside(where[i][0], side * (i == 0 ? 6.9 : where[i][1]));

			if (!Places.inside((int) at[0], (int) at[1]) && g.taken(at[0], at[1]) < 2) {
				// (Cut into the slope, not piled up before it: as high as the ground is towards the track.)
				double[] fore = track.beside(where[i][0], side * (where[i][1] - 2.2));
				Make.pad(g, at[0], at[1], i == 0 ? 1.9 : i < 3 ? 1.4 : 0.9, 1.0, (int) Math.floor(Math.min(g.feet(at[0], at[1]), g.feet(fore[0], fore[1])) + 0.6));
			}
		}

		for (int i = 0; i < things.length; i++) {
			double[] at = track.beside(where[i][0], side * where[i][1]);

			if (!Places.inside((int) at[0], (int) at[1]) && g.taken(at[0], at[1]) < 2) {
				g.put(things[i], at[0], at[1], track.yaw(where[i][0]) - side * 90.0, i + n * 3 + (i == 0 ? 7 : 0));
				g.take(at[0], at[1], 1.2, 2);
			}
		}

		double[] at = track.beside(3.0, side * 6.4);
		Make.look(g, "race." + "abc".charAt(n), at[0], at[1], track.yaw(3.0) + side * 90.0);
	}
}
