package com.phiro.sabercraft.planet.area.flats;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: what salt does by itself: mirror pools with coloured rims, terraces round hot vents, ridges where the crust was pushed up, domed tiles, hills, an
 * arch. The plain itself lies at {@link #TOP} (its highest cells); feet at {@link Wreck#GROUND}.
 */
final class Plain {
	static final int TOP = 51;
	private static final Noise A = new Noise(8201);
	private static final Noise B = new Noise(8202);
	static final BlockState SALT = OsmaraBlocks.SALT.state();
	static final BlockState CRACKED = OsmaraBlocks.SALT_CRACKED.state();
	static final BlockState DIRTY = OsmaraBlocks.SALT_DIRTY.state();
	static final BlockState ROSE = OsmaraBlocks.SALT_ROSE.state();
	static final BlockState OCHRE = OsmaraBlocks.SALT_OCHRE.state();
	static final BlockState GREEN = OsmaraBlocks.SALT_GREEN.state();
	static final BlockState CRYSTAL = OsmaraBlocks.SALT_CRYSTAL.state();
	static final BlockState WATER = Blocks.WATER.defaultBlockState();
	private static final BlockState AIR = Blocks.AIR.defaultBlockState();

	private Plain() {
	}

	/** Soft clouds in the plane, about -1..1. */
	static double cloud(double x, double z, double size) {
		return A.fbm(x, z, size, 3);
	}

	static double rough(double x, double y, double z) {
		return B.at(x * 0.12, y * 0.14, z * 0.12) * 0.8 + B.at(x * 0.27, y * 0.3, z * 0.27) * 0.4;
	}

	/** Whether this is bare plain nobody built on yet. */
	static boolean bare(Canvas c, int x, int z) {
		BlockState s = c.get(x, TOP, z);
		return (s == SALT || s == CRACKED || s == DIRTY) && c.open(x, TOP + 1, z);
	}

	private static void top(Canvas c, int x, int z, BlockState cube, int eighths) {
		c.set(x, TOP, z, cube);
		c.set(x, TOP + 1, z, eighths > 0 ? OsmaraBlocks.layer(eighths) : AIR);
	}

	/**
	 * A pool that mirrors the sky: {@code rx, rz} its half axes, turned by {@code turn} degrees. {@code kind}: 0 white with a thin rose rim, 1 rose, 2 ochre,
	 * 3 green in the middle and ochre round it. {@code deep}: cells of water in the middle.
	 */
	static void pool(Canvas c, double cx, double cz, double rx, double rz, double turn, int kind, int deep, int seed) {
		double cos = Math.cos(Math.toRadians(turn));
		double sin = Math.sin(Math.toRadians(turn));
		int r = (int) Math.ceil(Math.max(rx, rz) * 1.6) + 2;

		for (int x = (int) cx - r; x <= cx + r; x++) {
			for (int z = (int) cz - r; z <= cz + r; z++) {
				double dx = x + 0.5 - cx;
				double dz = z + 0.5 - cz;
				double a = dx * cos + dz * sin;
				double b = dz * cos - dx * sin;
				double least = Math.min(rx, rz);
				double n = Math.hypot(a / rx, b / rz) + A.fbm(x + seed * 31.0, z - seed * 17.0, 9.0, 2) * Math.min(0.26, 1.3 / least);
				// (Blocks beyond the shore.)
				double out = (n - 1.0) * least;

				if (out > 3.6 || !bare(c, x, z)) {
					continue;
				}

				float chance = Noise.hash(x, seed, z, 351);

				if (out < 0.0) {
					int d = deep > 1 && out < -2.6 - chance ? deep : 1;
					BlockState bed = kind == 3 ? out < -2.5 ? GREEN : OCHRE : kind == 2 ? out < -3.0 ? SALT : OCHRE : kind == 1 ? out < -3.0 ? SALT : ROSE : out < -1.0 ? SALT : ROSE;

					for (int k = 0; k < d; k++) {
						c.set(x, TOP - k, z, WATER);
					}

					c.set(x, TOP - d, z, chance < 0.10F && d == 1 ? CRYSTAL : bed);
					c.set(x, TOP + 1, z, AIR);

					// At night the brine glows a little.
					if (out < -1.2 && Math.floorMod(x + seed, 5) == 0 && Math.floorMod(z, 5) == 0) {
						Building.light(c, x + 0.5, TOP + 1, z + 0.5, kind == 0 ? 5 : 7);
					}
				} else if (out < 0.95) {
					top(c, x, z, kind == 0 ? chance < 0.35F ? ROSE : SALT : kind == 1 ? ROSE : OCHRE, kind == 0 ? 1 + (int) (chance * 2) : 2 + (int) (chance * 3));
				} else if (out < 1.9 + chance * 0.8) {
					top(c, x, z, kind == 0 ? chance < 0.2F ? ROSE : SALT : kind == 1 ? chance < 0.55F ? ROSE : SALT : chance < 0.6F ? ROSE : OCHRE, 1 + (int) (chance * 1.6));
				} else if (chance < 0.5F) {
					top(c, x, z, chance < 0.12F && kind > 0 ? ROSE : SALT, chance < 0.3F ? 1 : 0);
				}
			}
		}
	}

	/**
	 * A mound of terraces round a hot vent: every step holds a shallow basin behind its rim. {@code high}: how many steps; the vent is a hole in the middle
	 * ({@link #TOP} + high is its rim). Returns the feet on the rim.
	 */
	static int terraces(Canvas c, double cx, double cz, double radius, int high, int kind, int seed) {
		int r = (int) Math.ceil(radius) + 3;
		int w = r * 2 + 1;
		int[] level = new int[w * w];
		int x0 = (int) Math.floor(cx) - r;
		int z0 = (int) Math.floor(cz) - r;

		for (int i = 0; i < w; i++) {
			for (int j = 0; j < w; j++) {
				double x = x0 + i + 0.5 - cx;
				double z = z0 + j + 0.5 - cz;
				double n = Math.hypot(x, z) / radius + A.fbm(x + seed * 41.0, z, 7.0, 2) * 0.28;
				level[i + j * w] = n >= 1.0 ? 0 : (int) Math.ceil(Math.pow(1.0 - n, 0.85) * (high + 0.4));
			}
		}

		for (int i = 1; i < w - 1; i++) {
			for (int j = 1; j < w - 1; j++) {
				int x = x0 + i;
				int z = z0 + j;
				int l = level[i + j * w];

				if (l == 0) {
					if (bare(c, x, z)) {
						boolean near = false;

						for (int k = 0; k < 9; k++) {
							near |= level[i - 1 + k % 3 + (j - 1 + k / 3) * w] > 0;
						}

						float chance = Noise.hash(x, seed, z, 352);

						if (near || chance < 0.25F && Math.hypot(x + 0.5 - cx, z + 0.5 - cz) < radius + 2.0) {
							top(c, x, z, chance < 0.5F ? ROSE : SALT, near ? 2 + (int) (chance * 3) : 1);
						}
					}

					continue;
				}

				if (!bare(c, x, z)) {
					continue;
				}

				boolean rim = false;

				for (int k = 0; k < 9; k++) {
					rim |= level[i - 1 + k % 3 + (j - 1 + k / 3) * w] < l;
				}

				float chance = Noise.hash(x, seed, z, 353);
				BlockState crust = kind == 0 ? chance < 0.3F ? ROSE : SALT : kind == 1 ? chance < 0.6F ? ROSE : OCHRE : chance < 0.75F ? OCHRE : GREEN;
				double away = Math.hypot(x + 0.5 - cx, z + 0.5 - cz);

				for (int y = TOP; y < TOP + l; y++) {
					c.set(x, y, z, y == TOP + l - 1 ? kind == 2 ? GREEN : kind == 1 ? OCHRE : SALT : crust);
				}

				if (away < 1.0) {
					// The vent.
					for (int y = TOP + l; y > TOP - 4; y--) {
						c.set(x, y, z, y > TOP - 1 + l / 2 ? AIR : WATER);
					}
				} else if (rim || away < 2.0) {
					c.set(x, TOP + l, z, away < 2.0 ? OCHRE : crust);
					c.set(x, TOP + l + 1, z, away < 2.0 ? OsmaraBlocks.layer(2 + (int) (chance * 4)) : chance < 0.4F ? OsmaraBlocks.layer(1 + (int) (chance * 4)) : AIR);
				} else {
					c.set(x, TOP + l, z, WATER);
					c.set(x, TOP + l + 1, z, AIR);
				}
			}
		}

		return TOP + high + 2;
	}

	/** Where the crust was pushed up: along corners {@code x, z, ...} a low wall of broken slabs, with gaps. */
	static void ridge(Canvas c, double high, int seed, double... p) {
		double run = 0.0;

		for (int i = 0; i + 3 < p.length; i += 2) {
			double ex = p[i + 2] - p[i];
			double ez = p[i + 3] - p[i + 1];
			double l = Math.hypot(ex, ez);
			float yaw = (float) Math.toDegrees(Math.atan2(ez, ex));

			for (double t = 0; t < l; t += 0.5) {
				double at = run + t;
				double lift = high * (0.55 + 0.6 * A.at(at * 0.09, seed * 3.7)) + 0.3 * A.at(at * 0.4, seed);
				double wide = 0.6 + lift * 0.42;
				double side = A.at(at * 0.06, seed * 7.1 + 40.0) * 2.4;
				double x = p[i] + ex * t / l - ez / l * side;
				double z = p[i + 1] + ez * t / l + ex / l * side;

				if (lift < 0.3) {
					continue;
				}

				for (int xx = (int) Math.floor(x - wide); xx <= x + wide; xx++) {
					for (int zz = (int) Math.floor(z - wide); zz <= z + wide; zz++) {
						double d = Math.hypot(xx + 0.5 - x, zz + 0.5 - z) / wide;

						if (d > 1.0 || c.get(xx, TOP, zz) == WATER) {
							continue;
						}

						double h = lift * (1.0 - d * d * 0.7) * (0.7 + 0.5 * Noise.hash(xx, seed, zz, 354));

						for (int y = TOP + 1; y <= TOP + Math.floor(h); y++) {
							if (c.open(xx, y, zz)) {
								c.set(xx, y, zz, Noise.hash(xx, y, zz, 355) < 0.3F ? SALT : CRACKED);
							}
						}

						int e = (int) ((h - Math.floor(h)) * 8);
						int y = TOP + 1 + (int) Math.floor(h);

						if (e > 0 && c.open(xx, y, zz) && !c.open(xx, y - 1, zz)) {
							c.set(xx, y, zz, OsmaraBlocks.layer(e));
						}
					}
				}

				if ((int) (at * 2) % 5 == 0 && lift > high * 0.4) {
					c.prop("flats_slabs", x, c.ground(x, z, TOP + 8) - 0.35, z, yaw + (Noise.hash((int) at, seed, 1, 356) - 0.5F) * 50.0F, (int) (at * 7) + seed * 100);
				}
			}

			run += l;
		}
	}

	/** Domed tiles: the seams stand up like the edges of leaves, tinted. */
	static void tiles(Canvas c, double cx, double cz, double radius, int kind) {
		for (int x = (int) (cx - radius); x <= cx + radius; x++) {
			for (int z = (int) (cz - radius); z <= cz + radius; z++) {
				double d = Math.hypot(x + 0.5 - cx, z + 0.5 - cz) / radius + A.fbm(x, z, 16.0, 2) * 0.35;

				if (d > 1.0 || !bare(c, x, z)) {
					continue;
				}

				double e = edge(x, z);

				if (e < 1.1) {
					float chance = Noise.hash(x, 3, z, 357);
					int up = (int) Math.round((1.1 - e) * 6.0 * (1.0 - d * 0.6));
					top(c, x, z, chance < 0.6F ? kind == 0 ? ROSE : OCHRE : SALT, Math.clamp(up, 1, 6));
				}
			}
		}
	}

	/** How far (blocks) from the nearest seam of the small tiles (about 6 blocks wide). */
	private static double edge(int x, int z) {
		double s = 6.0;
		int cx = (int) Math.floor(x / s);
		int cz = (int) Math.floor(z / s);
		double first = 1.0E9;
		double second = 1.0E9;

		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				double px = (cx + i + 0.15 + 0.7 * Noise.hash(cx + i, 0, cz + j, 358)) * s;
				double pz = (cz + j + 0.15 + 0.7 * Noise.hash(cx + i, 0, cz + j, 359)) * s;
				double d = Math.hypot(x + 0.5 - px, z + 0.5 - pz);

				if (d < first) {
					second = first;
					first = d;
				} else if (d < second) {
					second = d;
				}
			}
		}

		return (second - first) * 0.5;
	}

	/** How far a point lies outside a shape (negative: inside), about in blocks. */
	@FunctionalInterface
	interface Shape {
		double at(double x, double y, double z);
	}

	/** Puts salt-crusted stone wherever a shape is; level tops get salt in eighths. */
	static void mass(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, Canvas.Paint paint, Shape in) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				double below = 0.0;

				for (int y = y1; y >= y0; y--) {
					double d = in.at(x + 0.5, y + 0.5, z + 0.5);

					if (d < 0.0 && c.open(x, y, z)) {
						c.set(x, y, z, paint.at(x, y, z));

						if (c.isAir(x, y + 1, z) && d > -1.0) {
							// (The surface lies a part of a cell higher.)
							int e = (int) Math.round(Noise.clamp(-d, 0.0, 0.8) * 7.0);

							if (e > 0 && below > 0.0) {
								c.set(x, y + 1, z, OsmaraBlocks.layer(e));
							}
						}
					}

					below = d;
				}
			}
		}
	}

	/** Rock of an old reef under a crust of salt: bare where it is steep. */
	static BlockState reef(int x, int y, int z) {
		double n = rough(x, y, z);
		return n > 0.15 ? SALT : n > -0.05 ? DIRTY : n > -0.25 ? OsmaraBlocks.BARNACLE_STONE.state() : OsmaraBlocks.SHELFSTONE_DARK.state();
	}

	static BlockState crystal(int x, int y, int z) {
		float h = Noise.hash(x, y, z, 360);
		return h < 0.42F ? CRYSTAL : h < 0.8F ? SALT : CRACKED;
	}
}
