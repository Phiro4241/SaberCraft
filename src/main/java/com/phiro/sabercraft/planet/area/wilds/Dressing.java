package com.phiro.sabercraft.planet.area.wilds;

import java.util.List;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: what stands along the shelf's roads and the ramps: milestones, dry walls, shrines, two bridges over brooks that carry no water any more, parapets; and the lines of driftwood where the sea once ended. */
final class Dressing {
	private Dressing() {
	}

	/** Two dry brooks from the hills, each under a bridge. */
	static void brooks(Ground g) {
		brook(g, 0, new double[][] {{62, 216}, {78, 219}, {93, 223}, {108, 226}, {122, 234}, {132, 236}});
		brook(g, 1, new double[][] {{307, 112}, {302, 127}, {299, 142}, {300, 158}, {296, 170}, {288, 181}, {281, 191}});
	}

	private static void brook(Ground g, int seed, double[][] points) {
		Track land = Track.over(g, 4, 0.5, points).sunk(2.6);
		// (The coast road runs on a bank where the second one passes under it.)
		Track bed = seed == 1 ? land.level(300.0, 158.0, 97.8, 0.12) : land;
		double[] bridge = points[seed == 1 ? 3 : 2];
		Canvas c = g.c;
		List<double[][]> roads = Routes.roads();
		Track[] over = new Track[roads.size()];

		for (int i = 0; i < over.length; i++) {
			over[i] = Track.over(g, 4, 0.34, roads.get(i));
		}

		bed.each(4.8, (x, z, along, side) -> {
			double d = Math.abs(side) + 0.5 * (g.random(x, z, 1201) - 0.5);

			if (d > 4.6 || !Ground.on(x, z) || Places.inside(x, z)) {
				return;
			}

			double road = 99.0;

			for (Track t : over) {
				double at = t.nearest(x + 0.5, z + 0.5);
				road = Math.min(road, Math.hypot(t.x[(int) at] - x - 0.5, t.z[(int) at] - z - 0.5));
			}

			double low = bed.y[(int) along];

			if (road < 3.5) {
				// Under the bridge.
				int feet = (int) Math.floor(g.feet(x, z) + 1.0E-4);

				if (d < 1.5) {
					for (int y = (int) Math.round(low); y < feet - 1; y++) {
						c.air(x, y, z);
					}

					c.set(x, (int) Math.round(low) - 1, z, OsmaraBlocks.SHELL_GRIT);
				} else if (d < 3.2) {
					for (int y = (int) Math.round(low) - 1; y < feet - 1; y++) {
						c.set(x, y, z, OsmaraBlocks.MASONRY.full());
					}
				}

				if (road > 2.45 && d < 3.6) {
					c.set(x, feet, z, OsmaraBlocks.MASONRY.wall.defaultBlockState());
					g.raise(x, z, feet);
				}

				g.take(x, z, 2);
				return;
			}

			if (g.taken(x + 0.5, z + 0.5) > 1 && road > 4.5) {
				return;
			}

			double t = Math.clamp((d - 1.3) / 3.2, 0.0, 1.0);
			double was = g.feet(x, z);
			double want = Math.min(was, low + (was - low) * t * t);
			float k = g.random(x, z, 1202);
			BlockState top = d < 1.5 ? k < 0.55 ? OsmaraBlocks.SHELL_GRIT.state() : k < 0.8 ? OsmaraBlocks.SHELF_MOSS.state() : OsmaraBlocks.SHELFSTONE_DARK.state() : g.kind(x, z).shelf() ? OsmaraBlocks.SALT_TURF.state() : null;

			if (top != null) {
				g.lay(x, z, want, top, OsmaraBlocks.SHELFSTONE.state());
			}

			g.take(x, z, d < 1.5 ? 1 : 0);
		});

		for (int i = 0; i < bed.length / 7; i++) {
			double[] at = bed.beside(3.0 + i * 7.0, 1.2 * (Noise.hash(i, seed, 1, 1203) - 0.5));

			if (g.taken(at[0], at[1]) < 2 && !Places.near(at[0], at[1], 1.0)) {
				g.put(i % 3 == 0 ? "w_stones" : i % 3 == 1 ? "w_reeds" : "w_violet", at[0], at[1], i * 50, i * 3);
				g.take(at[0], at[1], 1.0, 1);
			}
		}

		Building.join(c, (int) bridge[0] - 9, 80, (int) bridge[1] - 9, (int) bridge[0] + 9, 120, (int) bridge[1] + 9);
	}

	/** Milestones, walls, shrines, lamps on the coast roads. */
	static void roads(Ground g) {
		int n = 0;

		for (double[][] road : Routes.roads()) {
			Track track = Track.over(g, 4, 0.34, road);
			n++;

			for (double along = 14.0; along < track.length - 6; along += 58.0) {
				double side = n % 2 == 0 ? 3.5 : -3.5;
				double[] at = track.beside(along, side);

				if (roadside(g, at, 1)) {
					g.put("w_milestone", at[0], at[1], track.yaw(along) + (side > 0 ? -90 : 90), n + (int) (along / 58.0));
					g.take(at[0], at[1], 1.2, 2);
				}
			}

			// Walls along whole stretches, first the one side, then the other.
			for (double along = 8.0; along < track.length - 8; along += 4.05) {
				int stretch = (int) (along / 30.0);
				float chance = Track.chance(stretch + n * 40, 1211);

				if (chance > 0.55) {
					continue;
				}

				double side = chance < 0.27 ? 4.9 : -4.9;
				double[] at = track.beside(along, side);
				double[] a = track.beside(along - 2, side);
				double[] b = track.beside(along + 2, side);

				if (roadside(g, at, 1) && Math.abs(g.feet(a[0], a[1]) - g.feet(b[0], b[1])) < 1.1 && Math.abs(g.feet(at[0], at[1]) - at[2]) < 1.6) {
					double dx = b[0] - a[0];
					double dz = b[1] - a[1];
					double low = Math.min(g.feet(a[0], a[1]), g.feet(b[0], b[1]));
					g.put(Track.chance((int) along + n * 700, 1212) < 0.2 ? "drystone_fallen" : "drystone_4", at[0], at[1], low - g.feet(at[0], at[1]), Math.toDegrees(Math.atan2(dz, dx)), (int) along);
					g.take(at[0], at[1], 1.5, 2);
				}
			}
		}

		shrine(g, Routes.roads().get(1), 104.0, 0);
		shrine(g, Routes.roads().get(3), 92.0, 1);
		shrine(g, Routes.roads().get(2), 66.0, 2);
		shrine(g, Routes.roads().get(3), 226.0, 3);

		// Lamps where the ways part.
		for (double[] at : new double[][] {{258.4, 176.2, 30}, {205.4, 318.0, -30}, {190.4, 374.4, 200}, {98.6, 283.4, 90}, {314.4, 146.8, 180}}) {
			if (!Places.near(at[0], at[1], 1.0)) {
				double[] beside = g.aside(at[0], at[1]);

				if (beside != null) {
					Make.lamp(g, "lamp_crook", beside[0], beside[1], at[2], 1);
					g.take(beside[0], beside[1], 1.0, 2);
				}
			}
		}
	}

	private static boolean roadside(Ground g, double[] at, int most) {
		return Ground.on((int) at[0], (int) at[1]) && !Places.near(at[0], at[1], 2.0) && g.taken(at[0], at[1]) <= most && g.steep(at[0], at[1]) < 3.0;
	}

	/** A boat set on end with a light in it, for those who did not come back; something to sit on. It stands where the ground beside the road is most level. */
	private static void shrine(Ground g, double[][] road, double along, int variant) {
		Track track = Track.over(g, 4, 0.34, road);
		double best = 99.0;
		double[] at = null;
		double yaw = 0.0;

		for (double off = -24.0; off <= 24.0; off += 4.0) {
			for (double side : new double[] {5.4, -5.4}) {
				double[] p = track.beside(along + off, side);

				if (Places.near(p[0], p[1], 3.0) || !g.free(p[0], p[1], 2.0, 1)) {
					continue;
				}

				double bad = Math.abs(g.feet(p[0], p[1]) - p[2]) + 0.7 * g.steep(p[0], p[1]) + Math.abs(off) * 0.02;

				if (bad < best) {
					best = bad;
					at = p;
					yaw = track.yaw(along + off) + (side > 0 ? -90.0 : 90.0);
				}
			}
		}

		if (at == null || best > 5.0) {
			return;
		}

		double x = at[0];
		double z = at[1];
		double a = Math.toRadians(yaw);
		Make.pad(g, x, z, 1.8, 2.0);
		g.put("w_shrine", x, z, yaw, variant);
		Building.light(g.c, x - Math.sin(a) * 0.8, g.feet(x, z) + 1.2, z + Math.cos(a) * 0.8, 11);
		g.put("bench_stone", x + Math.cos(a) * 2.6, z + Math.sin(a) * 2.6, yaw, variant);

		for (int i = 0; i < 3; i++) {
			double b = a + (i - 1.0) * 0.9 + Math.PI;
			g.put("w_violet", x - Math.sin(b) * 1.6, z + Math.cos(b) * 1.6, i * 70, i);
		}

		g.take(x, z, 3.0, 2);
	}

	/** A wall along the outer side of the ramps, lamps at their turns. */
	static void ramps(Ground g) {
		for (double[][] line : List.of(Routes.FERRY_RAMP, Routes.NORTH_RAMP)) {
			Track track = Track.at(line);
			track.each(4.0, (x, z, along, side) -> {
				double d = Math.abs(side);

				if (d < 3.0 || d > 4.0 || !Ground.on(x, z) || Places.inside(x, z) || along < 17 || along > track.length - 7) {
					return;
				}

				int base = (int) Math.floor(track.y[(int) along] + 1.0E-6);
				double out = g.feet(x + 0.5 + 0.0, z + 0.5);
				boolean drop = false;

				for (int[] o : new int[][] {{2, 0}, {-2, 0}, {0, 2}, {0, -2}}) {
					drop |= g.feet(x + o[0], z + o[1]) < base - 2.5;
				}

				if (drop && out <= base + 0.3 && out > base - 1.5 && g.random(x, z, 1221) > 0.05) {
					boolean post = (int) along % 9 == 0;
					g.c.set(x, base, z, OsmaraBlocks.QUAY.full());
					g.c.set(x, base + 1, z, post ? OsmaraBlocks.QUAY.full() : OsmaraBlocks.QUAY.slab());

					if (post) {
						g.c.set(x, base + 2, z, OsmaraBlocks.QUAY.slab());
					}

					g.raise(x, z, base + 1);
				}
			});

			for (int i = 1; i + 1 < line.length; i++) {
				double along = track.nearest(line[i][0], line[i][2]);

				for (double side : new double[] {2.6, -2.6}) {
					double[] at = track.beside(along, side);
					double[] beyond = track.beside(along, side * 1.9);

					if (Places.inside((int) at[0], (int) at[1]) || g.feet(beyond[0], beyond[1]) > at[2] + 1.0) {
						continue;
					}

					g.again((int) at[0] - 1, (int) at[1] - 1, (int) at[0] + 1, (int) at[1] + 1);
					Make.lamp(g, "lamp_crook", at[0], at[1], track.yaw(along) + (side > 0 ? -90 : 90), i);
					break;
				}
			}
		}
	}

	/** Driftwood in long lines along the slopes where the last tides ended. */
	static int drift(Ground g) {
		int cell = 15;
		int n = 0;

		for (int cz = 1; cz < 768 / cell; cz++) {
			for (int cx = 1; cx < 768 / cell; cx++) {
				int id = cz * 64 + cx;
				double x = (cx + 0.2 + 0.6 * Noise.hash(id, 1, 1, 1231)) * cell;
				double z = (cz + 0.2 + 0.6 * Noise.hash(id, 2, 1, 1231)) * cell;

				if (!Ground.on((int) x, (int) z) || Places.near(x, z, 4.0) || !g.easy((int) x, (int) z) || g.feet(x, z) > 72.0 || Noise.hash(id, 3, 1, 1231) < 0.35) {
					continue;
				}

				double gx = g.feet(x + 5, z) - g.feet(x - 5, z);
				double gz = g.feet(x, z + 5) - g.feet(x, z - 5);
				double slope = Math.sqrt(gx * gx + gz * gz);
				Ground.Kind kind = g.kind(x, z);
				boolean shore = kind == Ground.Kind.SALT_DIRTY || kind == Ground.Kind.SAND || kind == Ground.Kind.SEAFLOOR || kind == Ground.Kind.SHELLS;

				if (!shore || slope < 1.0 || slope > 5.5) {
					continue;
				}

				double ux = -gz / slope;
				double uz = gx / slope;
				double yaw = Math.toDegrees(Math.atan2(uz, ux));

				for (int i = -1; i <= 1; i++) {
					double px = x + ux * i * 3.9 + gx * 0.05 * i * i;
					double pz = z + uz * i * 3.9 + gz * 0.05 * i * i;

					if (g.free(px, pz, 1.4, 0) && g.steep(px, pz) < 1.3) {
						g.put("w_drift", px, pz, yaw + 8.0 * i, id + i);
						g.take(px, pz, 1.4, 1);
						n++;
					}
				}
			}
		}

		return n;
	}

	/** The western end of the sea floor: a wall of dead reef and rock, high enough that nobody asks what is behind it. */
	static void westEdge(Ground g) {
		for (int i = 0; i < 30; i++) {
			double z = 516.0 + i * 8.4 + 3.0 * Noise.hash(i, 1, 1, 1241);
			double x = 3.0 + 4.0 * Noise.hash(i, 2, 1, 1241);
			float what = Noise.hash(i, 3, 1, 1241);

			if (z > 762) {
				break;
			}

			if (what < 0.45) {
				Shapes.crag(g, x, z, 4.0 + 1.6 * what, 6.0 + 8.0 * Noise.hash(i, 4, 1, 1241), 7000 + i);
			} else if (what < 0.8) {
				Shapes.coral(g, x, z, 3.4 + 1.4 * Noise.hash(i, 5, 1, 1241), 5.0 + 5.0 * Noise.hash(i, 4, 1, 1241), 7000 + i);
			} else {
				Shapes.stump(g, x, z, 1.8, 13.0 + 6.0 * Noise.hash(i, 4, 1, 1241), 7000 + i);
				Shapes.stump(g, x + 1.0, z + 4.4, 1.3, 8.0, 7100 + i);
			}
		}
	}
}
