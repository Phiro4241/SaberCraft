package com.phiro.sabercraft.planet.area.cove;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the hollow cliff. A sea cave with its side caves, galleries the water wore, a gorge and a chimney; all of it drawn as
 * distances (negative: inside), carved at once with a shell of cave rock round it. Where the old sea stood the walls are full of
 * barnacles and algae.
 */
final class Cliff {
	private static final Noise A = new Noise(8501);
	private static final Noise B = new Noise(8502);
	/** The feet in the hall, on the dock's floor below it, in the upper galleries. */
	static final int HALL = 77;
	static final int DOCK = 66;
	static final int UPPER = 84;

	/** Where the hole in the roof is. */
	static final double SKY_X = 82.5;
	static final double SKY_Z = 449.5;

	private Cliff() {
	}

	@FunctionalInterface
	interface Shape {
		double at(double x, double y, double z);
	}

	/** A hollow with a level floor (the lowest feet height), or the floor of its form when that is NaN. */
	private record Hollow(Shape shape, double floor) {
	}

	private static double rough(double x, double y, double z) {
		return B.at(x * 0.12, y * 0.15, z * 0.12) * 1.5 + B.at(x * 0.28, y * 0.3, z * 0.28) * 0.7 + A.at(x * 0.02, y * 0.36, z * 0.02) * 0.7;
	}

	/** An egg round a middle. */
	static Shape egg(double cx, double cy, double cz, double rx, double ry, double rz) {
		double least = Math.min(rx, Math.min(ry, rz));
		return (x, y, z) -> (Math.sqrt((x - cx) * (x - cx) / (rx * rx) + (y - cy) * (y - cy) / (ry * ry) + (z - cz) * (z - cz) / (rz * rz)) - 1.0) * least;
	}

	/** A passage through points {x, y, z, radius}, taller than wide by {@code tall}. */
	static Shape way(double tall, double[]... p) {
		return (x, y, z) -> {
			double best = 1.0E9;

			for (int i = 0; i + 1 < p.length; i++) {
				double dx = p[i + 1][0] - p[i][0];
				double dy = p[i + 1][1] - p[i][1];
				double dz = p[i + 1][2] - p[i][2];
				double t = Math.clamp(((x - p[i][0]) * dx + (y - p[i][1]) * dy + (z - p[i][2]) * dz) / Math.max(1.0E-6, dx * dx + dy * dy + dz * dz), 0.0, 1.0);
				double ex = x - p[i][0] - dx * t;
				double ey = (y - p[i][1] - dy * t) / tall;
				double ez = z - p[i][2] - dz * t;
				best = Math.min(best, Math.sqrt(ex * ex + ey * ey + ez * ez) - (p[i][3] + (p[i + 1][3] - p[i][3]) * t));
			}

			return best;
		};
	}

	/** The way out for ships: a tunnel to the south, rounder than a door and wider than it is honest; it winds a little and opens outwards. */
	static Shape mouth(double cx, double cy, double z0, double z1) {
		return (x, y, z) -> {
			double t = Math.clamp((z - z0) / (z1 - z0), 0.0, 1.0);
			double rx = 8.7 + 2.4 * t + (y > cy ? 0.0 : 0.6);
			double ry = 9.6 + 1.5 * t;
			double dx = Math.abs(x - cx - Math.sin(z * 0.19) * 0.9 - (y - cy) * 0.07) / rx;
			double dy = Math.abs(y - cy) / ry;
			double d = (Math.pow(Math.pow(dx, 2.5) + Math.pow(dy, 2.5), 0.4) - 1.0) * rx;
			return Math.max(d, Math.max(z0 - z, z - z1));
		};
	}

	/** A box with round edges. */
	static Shape box(double x0, double y0, double z0, double x1, double y1, double z1, double r) {
		return (x, y, z) -> {
			double dx = Math.max(Math.max(x0 + r - x, x - x1 + r), 0.0);
			double dy = Math.max(Math.max(y0 + r - y, y - y1 + r), 0.0);
			double dz = Math.max(Math.max(z0 + r - z, z - z1 + r), 0.0);
			double in = Math.min(Math.max(Math.max(x0 + r - x, x - x1 + r), Math.max(Math.max(y0 + r - y, y - y1 + r), Math.max(z0 + r - z, z - z1 + r))), 0.0);
			return Math.sqrt(dx * dx + dy * dy + dz * dz) + in - r;
		};
	}

	/** The cave's rock at a height: barnacles and algae where the sea stood, bands above. */
	static BlockState stone(int x, int y, int z) {
		double h = y + A.fbm(x, z, 40.0, 2) * 3.0;
		float g = Noise.hash(x, y, z, 8503);
		double p = A.at(x * 0.15, y * 0.2, z * 0.15);

		// The mark the old sea left: beds of barnacles, closed low down, in patches up to where the spray came.
		double beds = B.at(x * 0.13, y * 0.17, z * 0.13) + (g - 0.5) * 0.22 + (74.5 - h) * 0.085;

		if (h < 76.0 && p + (g - 0.5) * 0.12 > 0.27) {
			return OsmaraBlocks.ALGAE_CRUST.state();
		}

		if (beds > 0.0) {
			return OsmaraBlocks.BARNACLE_STONE.state();
		}

		int band = Math.floorMod((int) Math.floor(h), 8);
		return band == 5 ? OsmaraBlocks.SHELFSTONE_BAND.state() : p > 0.12 || band >= 6 ? OsmaraBlocks.SHELFSTONE_DARK.state() : OsmaraBlocks.SHELFSTONE.state();
	}

	/** What lies on the cave's floors. */
	static BlockState floor(int x, int y, int z) {
		double p = A.fbm(x + 300.0, z, 11.0, 2);
		float g = Noise.hash(x, y, z, 8504);

		if (y < 74) {
			return p > 0.2 ? OsmaraBlocks.SHELL_GRIT.state() : p < -0.25 ? OsmaraBlocks.ALGAE_CRUST.state() : OsmaraBlocks.RIPPLE_SAND.state();
		}

		// Wet hollows with round stones, darker stone round them.
		double wet = B.at(x * 0.17, 3.0, z * 0.17) + (g - 0.5) * 0.1;
		return p > 0.28 ? OsmaraBlocks.SHELL_GRIT.state() : wet > 0.42 ? OsmaraBlocks.COBBLES_WET.state() : wet > 0.27 ? OsmaraBlocks.SHELFSTONE_DARK.state() : OsmaraBlocks.SHELFSTONE.state();
	}

	/** Everything that is hollow. */
	private static List<Hollow> hollows() {
		List<Hollow> list = new ArrayList<>();
		// The hall, its three side caves, the high mouth to the south.
		list.add(new Hollow(egg(87, 81, 455, 20.5, 13.5, 15.5), HALL));
		list.add(new Hollow(egg(76, 78.5, 440.5, 9.5, 5.6, 6.5), HALL));
		list.add(new Hollow(egg(99.5, 78.5, 442.5, 8.5, 5.8, 6.5), HALL));
		list.add(new Hollow(egg(66.5, 78.5, 454.0, 7.5, 5.4, 6.5), HALL));
		list.add(new Hollow(mouth(86.8, 81.6, 460, 500), 60));
		// A hole in the roof, straight up: daylight falls on whoever stands on the deck.
		list.add(new Hollow(way(1.0, new double[] {SKY_X, 92, SKY_Z, 2.7}, new double[] {SKY_X, 126, SKY_Z, 2.2}), Double.NaN));
		// The old dock below.
		list.add(new Hollow(box(74.0, 60, 447.0, 99.0, 82, 469.0, 2.5), DOCK));
		// The gorge that winds in from the basin, open to the sky.
		list.add(new Hollow(way(2.4, new double[] {113, 66.5, 484, 2.6}, new double[] {111.5, 67, 475, 2.2}, new double[] {106.5, 67, 468, 1.8}, new double[] {107, 67, 462, 1.8}, new double[] {102, 67, 458, 1.9}, new double[] {97, 67, 460, 2.2}), DOCK));
		list.add(new Hollow(way(9.0, new double[] {113, 76, 486, 1.6}, new double[] {111.5, 76, 475, 1.2}, new double[] {106.5, 78, 468, 0.9}, new double[] {107, 77, 463.5, 0.6}), Double.NaN));
		// The upper galleries: from the chimney round to a window in the cliff, to a balcony over the hall; the stores.
		list.add(new Hollow(way(1.5, new double[] {64, 85.6, 438, 1.7}, new double[] {59, 85.6, 448, 1.5}, new double[] {60.5, 85.6, 459, 1.8}, new double[] {67.5, 85.6, 466, 1.7}, new double[] {70.0, 85.8, 486, 2.2}), UPPER));
		list.add(new Hollow(way(1.5, new double[] {60.5, 85.6, 459, 1.6}, new double[] {73, 85.8, 457.5, 1.9}), UPPER));
		list.add(new Hollow(egg(109, 85.5, 450, 7.5, 5.0, 6.5), UPPER));
		list.add(new Hollow(way(1.4, new double[] {102, 86, 453, 2.4}, new double[] {108, 86, 451, 2.4}), UPPER));
		// The chimney and the ways to it.
		list.add(new Hollow(way(1.0, new double[] {64, 78, 438, 2.9}, new double[] {64.5, 92, 437.5, 2.7}, new double[] {63.5, 104, 438.5, 3.0}, new double[] {63.5, 118, 438.5, 3.6}), HALL));
		list.add(new Hollow(way(1.5, new double[] {68, 78.4, 442, 1.9}, new double[] {64, 78.4, 438, 1.9}), HALL));
		// The rooms behind the wall; the crawl that leads to them from above.
		list.add(new Hollow(egg(87.5, 80.0, 429.5, 9.5, 4.8, 5.2), HALL));
		list.add(new Hollow(way(1.5, new double[] {88.5, 78.4, 441, 1.7}, new double[] {88.5, 78.4, 432, 1.7}), HALL));
		list.add(new Hollow(way(1.0, new double[] {66, 85.0, 436, 1.3}, new double[] {71, 84.8, 431.5, 1.2}, new double[] {76, 84.2, 432.5, 1.2}, new double[] {81.5, 83.0, 430.5, 1.5}), Double.NaN));
		return list;
	}

	/** Rock put before the cliff: the brow over the mouth, the shoulders beside it, the gorge's outer wall. */
	private static List<Shape> masses() {
		return List.of(egg(86, 98, 471, 21, 9.5, 11), egg(70, 82, 476, 10, 24, 12), egg(103, 84, 470, 9, 24, 13), egg(117, 72, 473, 6.5, 16, 12), egg(96, 68, 480, 7, 9, 7),
				egg(80, 66, 474, 16, 6.2, 7));
	}

	/** Rock that stays whatever is hollowed round it: between the western cave and the rooms behind the wall. */
	private static final Shape KEPT = egg(79.5, 79.5, 433.8, 5.0, 8.0, 1.9);

	static void build(Canvas c) {
		List<Hollow> hollows = hollows();
		List<Shape> masses = masses();

		for (int x = 52; x <= 126; x++) {
			for (int z = 421; z <= 496; z++) {
				for (int y = 58; y <= 118; y++) {
					double r = rough(x, y, z);
					double hole = 1.0E9;
					double floor = Double.NaN;

					for (Hollow h : hollows) {
						double d = h.shape.at(x + 0.5, y + 0.5, z + 0.5);

						if (d < hole) {
							hole = d;
						}

						if (d + r * 0.9 < 0.0) {
							// The deepest floor of all hollows it lies in.
							floor = Double.isNaN(floor) ? h.floor : Double.isNaN(h.floor) ? floor : Math.min(floor, h.floor);
						}
					}

					double wall = hole + r * 0.9;
					boolean open = wall < 0.0 && !(y < floor) && KEPT.at(x + 0.5, y + 0.5, z + 0.5) > 0.0;
					boolean solid = !c.open(x, y, z);

					if (open) {
						if (solid) {
							c.air(x, y, z);
						}

						continue;
					}

					if (!solid) {
						double m = 1.0E9;

						for (Shape s : masses) {
							m = Math.min(m, s.at(x + 0.5, y + 0.5, z + 0.5));
						}

						if (m + r * 1.6 < 0.0) {
							c.set(x, y, z, stone(x, y, z));
						} else if (wall < 0.0) {
							c.set(x, y, z, stone(x, y, z));
						}
					} else if (wall < 3.5) {
						c.set(x, y, z, stone(x, y, z));
					}
				}
			}
		}

		floors(c);
	}

	/** Sand, shells and worn stone on what is level; heaps of single stones are taken away. */
	private static void floors(Canvas c) {
		for (int x = 53; x <= 125; x++) {
			for (int z = 422; z <= 495; z++) {
				for (int y = 60; y <= 100; y++) {
					if (c.open(x, y, z) && c.open(x, y + 1, z) && !c.open(x, y - 1, z)) {
						int open = 0;

						for (int[] s : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
							open += c.open(x + s[0], y - 1, z + s[1]) ? 1 : 0;
						}

						BlockState below = c.get(x, y - 1, z);

						// (Under a roof, or on the gorge's own stone.)
						boolean own = y <= 72 && x > 95 && (below == OsmaraBlocks.BARNACLE_STONE.state() || below == OsmaraBlocks.ALGAE_CRUST.state() || below == OsmaraBlocks.SHELFSTONE_DARK.state());

						if (open <= 1 && !below.is(Blocks.SNOW) && (own || c.land(x, z) > y + 2)) {
							c.set(x, y - 1, z, floor(x, y - 1, z));
						}
					}
				}
			}
		}
	}
}
