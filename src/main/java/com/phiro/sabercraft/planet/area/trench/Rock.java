package com.phiro.sabercraft.planet.area.trench;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the rock of the Trench: what it is made of at a place, caves cut into it, masses put
 * into the open, and the lips that lean over the canyon from both rims so that only a crack of
 * light is left. Everything is described by how far a point lies inside or outside (blocks).
 */
final class Rock {
	private static final Noise A = new Noise(8101);
	private static final Noise B = new Noise(8102);

	private static final BlockState STONE = OsmaraBlocks.ABYSS_STONE.state();
	private static final BlockState VEIN = OsmaraBlocks.ABYSS_VEIN.state();
	private static final BlockState BAND = OsmaraBlocks.ABYSS_BAND.state();
	private static final BlockState SILT = OsmaraBlocks.DEEP_SILT.state();
	private static final BlockState SHELLS = OsmaraBlocks.SHELL_GRIT.state();
	private static final BlockState SHELF = OsmaraBlocks.SHELFSTONE.state();
	private static final BlockState SHELF_BAND = OsmaraBlocks.SHELFSTONE_BAND.state();
	private static final BlockState SHELF_DARK = OsmaraBlocks.SHELFSTONE_DARK.state();
	private static final BlockState BARNACLES = OsmaraBlocks.BARNACLE_STONE.state();
	private static final BlockState SEAFLOOR = OsmaraBlocks.SEAFLOOR.state();
	private static final BlockState SAND = OsmaraBlocks.RIPPLE_SAND.state();

	private Rock() {
	}

	/** How far a point lies outside a shape (negative: inside), about in blocks. */
	@FunctionalInterface
	interface Shape {
		double at(double x, double y, double z);
	}

	/** Some of the cells. */
	interface Cells {
		boolean is(int x, int y, int z);
	}

	/** Clouds in the plane, about -1..1; {@code size}: of the largest forms. */
	static double cloud(double x, double z, double size) {
		return A.fbm(x, z, size, 3);
	}

	/** Lumps in space and layers of harder and softer rock, about -1..1: makes caves and cliffs rough. */
	static double rough(double x, double y, double z) {
		return B.at(x * 0.11, y * 0.13, z * 0.11) * 0.75 + B.at(x * 0.25, y * 0.27, z * 0.25) * 0.35 + A.at(x * 0.015, y * 0.33, z * 0.015) * 0.45;
	}

	/** The rock of the deep at a cell; high up it is the pale stone of the sea floor. */
	static BlockState stone(int x, int y, int z) {
		double h = y + A.fbm(x, z, 90.0, 2) * 5.0;

		if (h > 46.0) {
			int band = Math.floorMod((int) Math.floor(h), 9);
			return band == 3 ? SHELF_BAND : band >= 7 ? SHELF_DARK : A.at(x * 0.13, y * 0.17, z * 0.13) > 0.28 ? BARNACLES : SHELF;
		}

		double v = A.at(x * 0.10, y * 0.12, z * 0.10);
		// (Veins run through the rock like roots: where two slow waves are both near nought.)
		double run = Math.abs(B.at(x * 0.052, y * 0.060, z * 0.052)) + Math.max(0.0, 0.5 - Math.abs(A.at(x * 0.021 + 9.0, y * 0.021, z * 0.021)) * 2.0) * 0.07;
		int band = Math.floorMod((int) Math.floor(h + A.at(x * 0.05, y * 0.06, z * 0.05) * 3.0), 13);
		return v > 0.56 || run < 0.034 ? VEIN : band == 2 || band == 3 || band == 8 ? BAND : STONE;
	}

	/** What lies on level ground down there. */
	static BlockState ground(int x, int z) {
		double p = A.fbm(x + 400.0, z, 18.0, 2);
		return p > 0.34 ? SHELLS : SILT;
	}

	/** What lies on level ground on the rim. */
	private static BlockState rim(int x, int z) {
		double p = A.fbm(x, z + 400.0, 22.0, 2);
		return p > 0.3 ? SHELLS : p < -0.12 ? SAND : SEAFLOOR;
	}

	/** Puts rock wherever a shape is and nothing stands yet. */
	static void mass(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, Shape in) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int y = y0; y <= y1; y++) {
					if (c.open(x, y, z) && in.at(x + 0.5, y + 0.5, z + 0.5) < 0.0) {
						c.set(x, y, z, stone(x, y, z));
					}
				}
			}
		}
	}

	/** Hollows a shape out; the walls that come to light are rock of the deep. */
	static void carve(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, Shape in) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int y = y0; y <= y1; y++) {
					double d = in.at(x + 0.5, y + 0.5, z + 0.5);

					if (d < 0.0) {
						if (!c.isAir(x, y, z)) {
							c.air(x, y, z);
						}
					} else if (d < 2.2 && !c.open(x, y, z)) {
						c.set(x, y, z, stone(x, y, z));
					}
				}
			}
		}
	}

	/** Rock that has just broken still glows: {@code share} of the open faces in a box becomes veins. */
	static void glows(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, float share) {
		c.fill(x0, y0, z0, x1, y1, z1, (x, y, z) -> {
			BlockState s = c.get(x, y, z);
			return (s == STONE || s == BAND) && Noise.hash(x, y, z, 77) < share
					&& (c.isAir(x - 1, y, z) || c.isAir(x + 1, y, z) || c.isAir(x, y + 1, z) || c.isAir(x, y, z - 1) || c.isAir(x, y, z + 1)) ? VEIN : null;
		});
	}

	/** A hollow that is closed on all sides whatever was there: a shell of rock, {@code thick} blocks, round it. */
	static void cave(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, double thick, Shape in) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int y = y0; y <= y1; y++) {
					double d = in.at(x + 0.5, y + 0.5, z + 0.5);

					if (d < 0.0) {
						if (!c.isAir(x, y, z)) {
							c.air(x, y, z);
						}
					} else if (d < thick) {
						c.set(x, y, z, stone(x, y, z));
					}
				}
			}
		}
	}

	/** Lets silt and shells lie on the level rock of a box ({@code share} of it), in drifts that rise in eighths. */
	static void silt(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, double share, int seed) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				double p = A.fbm(x + seed * 37.0, z - seed * 19.0, 9.0, 2) * 0.5 + 0.5;

				for (int y = y1; y >= y0; y--) {
					if (c.isAir(x, y, z) || !c.isAir(x, y + 1, z)) {
						continue;
					}

					BlockState s = c.get(x, y, z);

					if (s != STONE && s != BAND && s != VEIN && s != SILT && s != SHELLS || p > share) {
						continue;
					}

					c.set(x, y, z, ground(x, z));
					int up = (int) Math.round((share - p) * 9.0);

					if (up > 0) {
						c.set(x, y + 1, z, OsmaraBlocks.layer(Math.min(up, 5)));
					}
				}
			}
		}
	}

	/** Distance from a point to a line in space. */
	static double line(double x, double y, double z, double ax, double ay, double az, double bx, double by, double bz) {
		double ex = bx - ax;
		double ey = by - ay;
		double ez = bz - az;
		double t = Noise.clamp(((x - ax) * ex + (y - ay) * ey + (z - az) * ez) / (ex * ex + ey * ey + ez * ez), 0.0, 1.0);
		double dx = x - ax - ex * t;
		double dy = y - ay - ey * t;
		double dz = z - az - ez * t;
		return Math.sqrt(dx * dx + dy * dy + dz * dz);
	}

	/**
	 * A passage with a level floor along points (x, feet, z, ...), {@code half} wide to each side and {@code high} in the middle, rough
	 * walls, a round top; the floor climbs evenly between the points (half steps are laid where it climbs).
	 */
	static void passage(Canvas c, double half, double high, double wild, double... p) {
		passage(c, (x, y, z) -> true, half, high, wild, p);
	}

	/** {@link #passage}, cut only where {@code may} says so: what stands before the rock stays as it is. */
	static void passage(Canvas c, Cells may, double half, double high, double wild, double... p) {
		for (int i = 0; i + 5 < p.length; i += 3) {
			double ax = p[i];
			double ay = p[i + 1];
			double az = p[i + 2];
			double bx = p[i + 3];
			double by = p[i + 4];
			double bz = p[i + 5];
			double ex = bx - ax;
			double ez = bz - az;
			double ll = ex * ex + ez * ez;
			int r = (int) Math.ceil(half + 4.0);
			int x0 = (int) Math.floor(Math.min(ax, bx)) - r;
			int x1 = (int) Math.ceil(Math.max(ax, bx)) + r;
			int z0 = (int) Math.floor(Math.min(az, bz)) - r;
			int z1 = (int) Math.ceil(Math.max(az, bz)) + r;
			int y0 = (int) Math.floor(Math.min(ay, by)) - 3;
			int y1 = (int) Math.ceil(Math.max(ay, by) + high) + 4;

			for (int x = x0; x <= x1; x++) {
				for (int z = z0; z <= z1; z++) {
					double t = Noise.clamp(((x + 0.5 - ax) * ex + (z + 0.5 - az) * ez) / ll, 0.0, 1.0);
					double d = Math.hypot(x + 0.5 - ax - ex * t, z + 0.5 - az - ez * t);

					if (d > half + 4.0) {
						continue;
					}

					double floor = ay + (by - ay) * t;
					int feet = (int) Math.floor(floor + 0.25);

					for (int y = y0; y <= y1; y++) {
						if (!may.is(x, y, z)) {
							continue;
						}

						double up = (y + 0.5 - floor) / high;
						double n = rough(x, y, z) * wild;
						double wide = half * Math.sqrt(Math.max(0.0, 1.0 - Math.max(0.0, up) * Math.max(0.0, up) * 0.9)) + n;

						if (y >= feet && up < 1.0 + n * 0.12 && d < wide) {
							if (!c.isAir(x, y, z)) {
								c.air(x, y, z);
							}
						} else if (d < wide + 2.0 && up < 1.0 + 2.5 / high && y >= feet - 2 && !c.open(x, y, z)) {
							c.set(x, y, z, stone(x, y, z));
						} else if (y == feet - 1 && d < wide && c.open(x, y, z)) {
							c.set(x, y, z, stone(x, y, z));
						}
					}

					if (d < half + 0.3) {
						double part = floor + 0.25 - feet;

						if (part >= 0.5 && Math.abs(by - ay) > 0.4 && c.isAir(x, feet, z) && !c.isAir(x, feet - 1, z)) {
							c.set(x, feet, z, OsmaraBlocks.QUAY.slab());
						}
					}
				}
			}
		}
	}

	/**
	 * A way along points (x, feet, z, ...) on the open side of a cliff or through the air: {@code half} wide to each side, laid in half steps,
	 * free {@code high} above; where nothing carries it a rough bracket of rock hangs under it ({@code under} deep).
	 */
	static void ledge(Canvas c, double half, int high, double under, Canvas.Paint top, BlockState slab, double... p) {
		for (int i = 0; i + 5 < p.length; i += 3) {
			double ax = p[i];
			double ay = p[i + 1];
			double az = p[i + 2];
			double ex = p[i + 3] - ax;
			double ey = p[i + 4] - ay;
			double ez = p[i + 5] - az;
			double ll = Math.max(1.0E-6, ex * ex + ez * ez);
			int r = (int) Math.ceil(half + 2.0);

			for (int x = (int) Math.floor(Math.min(ax, ax + ex)) - r; x <= Math.max(ax, ax + ex) + r; x++) {
				for (int z = (int) Math.floor(Math.min(az, az + ez)) - r; z <= Math.max(az, az + ez) + r; z++) {
					double t = Noise.clamp(((x + 0.5 - ax) * ex + (z + 0.5 - az) * ez) / ll, 0.0, 1.0);
					double d = Math.hypot(x + 0.5 - ax - ex * t, z + 0.5 - az - ez * t) - B.at(x * 0.3, z * 0.3) * 0.6;

					if (d > half) {
						continue;
					}

					double floor = Math.round((ay + ey * t) * 2.0) / 2.0;
					int feet = (int) Math.floor(floor);
					boolean step = floor - feet > 0.25;

					for (int y = feet; y < feet + high; y++) {
						if (!c.isAir(x, y, z)) {
							c.air(x, y, z);
						}
					}

					BlockState on = top.at(x, feet - 1, z);
					c.set(x, feet - 1, z, on != null ? on : stone(x, feet - 1, z));

					if (step) {
						c.set(x, feet, z, slab);
					}

					double deep = under * (1.0 - Math.pow(d / half, 2.0) * 0.7) + rough(x, feet, z);

					for (int y = feet - 2; y > feet - 1 - deep && c.open(x, y, z); y--) {
						c.set(x, y, z, stone(x, y, z));
					}
				}
			}
		}
	}

	// --- The canyon's lips -----------------------------------------------------------------------------

	/** The canyon from above: how far each open column is from the rim, how high the rim is there and on which side. */
	static final class Canyon {
		static final int X0 = 580;
		static final int Z0 = 136;
		static final int W = 220;
		static final int D = 504;
		final float[] away = new float[W * D];
		final int[] near = new int[W * D];
		private final int[] land = new int[W * D];

		Canyon(Canvas c) {
			for (int x = 0; x < W; x++) {
				for (int z = 0; z < D; z++) {
					int i = x + z * W;
					this.land[i] = c.land(x + X0, z + Z0);
					// (The deep edge of the map in the east is low land, not canyon.)
					boolean open = this.land[i] < 41 && Math.abs(x + X0 - middle(z + Z0)) < 44.0;
					this.away[i] = open ? 1.0E6F : 0.0F;
					this.near[i] = i;
				}
			}

			for (int pass = 0; pass < 2; pass++) {
				for (int k = 0; k < W * D; k++) {
					int i = pass == 0 ? k : W * D - 1 - k;
					int x = i % W;
					int z = i / W;
					int s = pass == 0 ? -1 : 1;
					this.take(i, x + s, z);
					this.take(i, x, z + s);
					this.take(i, x + s, z + s);
					this.take(i, x - s, z + s);
				}
			}
		}

		private void take(int i, int x, int z) {
			if (x < 0 || z < 0 || x >= W || z >= D || this.away[i] == 0.0F) {
				return;
			}

			int n = this.near[x + z * W];

			if (this.away[x + z * W] < 1.0E6F) {
				float d = (float) Math.hypot(i % W - n % W, i / W - n / W);

				if (d < this.away[i]) {
					this.away[i] = d;
					this.near[i] = n;
				}
			}
		}

		/** The canyon's middle line. */
		static double middle(double z) {
			double[] p = {604, 150, 622, 186, 640, 236, 668, 292, 690, 356, 680, 424, 700, 500, 742, 590, 800, 660};

			for (int i = 0; i + 3 < p.length; i += 2) {
				if (z < p[i + 3] || i + 5 > p.length) {
					return Noise.lerp(Noise.clamp((z - p[i + 1]) / (p[i + 3] - p[i + 1]), -1.0, 1.0), p[i], p[i + 2]);
				}
			}

			return 800.0;
		}

		double away(int x, int z) {
			return x < X0 || z < Z0 || x >= X0 + W || z >= Z0 + D ? 0.0 : this.away[x - X0 + (z - Z0) * W];
		}

		int rim(int x, int z) {
			return this.land[this.near[x - X0 + (z - Z0) * W]];
		}

		/** Whether the nearest rim is the western one. */
		boolean west(int x, int z) {
			return this.near[x - X0 + (z - Z0) * W] % W < x - X0;
		}
	}

	/** How far a lip reaches out from the rim at a place. */
	@FunctionalInterface
	interface Reach {
		double at(int x, int z, boolean west);
	}

	/** Lets the rims lean over the canyon. */
	static void lips(Canvas c, Canyon canyon, int z0, int z1, Reach reach) {
		for (int z = z0; z <= z1; z++) {
			for (int x = Canyon.X0; x < Canyon.X0 + Canyon.W; x++) {
				double d = canyon.away(x, z);

				if (d <= 0.0 || d > 60.0) {
					continue;
				}

				double l = reach.at(x, z, canyon.west(x, z)) + A.fbm(x, z, 13.0, 2) * 3.4;

				if (d >= l) {
					continue;
				}

				double in = 1.0 - d / l;
				double top = Math.min(canyon.rim(x, z), 50) + 0.5 - Math.max(0.0, 1.0 - in * 3.0) * 1.5 + A.fbm(x + 90.0, z, 16.0, 2) * 2.0;
				double thick = 2.5 + Math.pow(in, 1.5) * 15.0;
				int high = (int) Math.floor(top);

				for (int y = high; y > high - thick - 6 && y > 20; y--) {
					if (c.open(x, y, z) && top - y < thick + rough(x, y, z) * 3.0) {
						c.set(x, y, z, y == high ? rim(x, z) : y == high - 1 ? SEAFLOOR : stone(x, y, z));
					}
				}

				if (c.isAir(x, high + 1, z) && !c.isAir(x, high, z)) {
					int up = (int) Math.round((top - high) * 8.0);

					if (up > 0) {
						c.set(x, high + 1, z, OsmaraBlocks.layer(Math.min(up, 7)));
					}
				}
			}
		}
	}

	/** An invisible light. Teal and other cold shines stay at 8 or below: the fog takes brighter ones for warm lamps. */
	static void glow(Canvas c, double x, double y, double z, int level) {
		com.phiro.sabercraft.planet.Building.light(c, x, y, z, level);
	}

	/** Whether a cell can hold something that hangs from or stands on it. */
	static boolean solid(Canvas c, int x, int y, int z) {
		return !c.open(x, y, z) && !c.get(x, y, z).is(Blocks.BARRIER);
	}
}
