package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: what all the small places of the open land need: level ground, things in rings and rows, names for spots, rock and caves. */
final class Make {
	private static final Noise ROUGH = new Noise(7741);
	static final Canvas.Paint AIR = (x, y, z) -> net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
	/** Rock of the shelf, and rock from under the old waterline. */
	static final Canvas.Paint SHELF = rock(true);
	static final Canvas.Paint LOW = rock(false);

	private Make() {
	}

	private static Canvas.Paint rock(boolean shelf) {
		return (x, y, z) -> {
			double band = y + (x * 0.21 + z * 0.12) + ROUGH.fbm(x, z, 9.0, 2) * 2.0;
			double b = band * 0.31 - Math.floor(band * 0.31);

			if (!shelf && y < 80) {
				return b < 0.35 ? OsmaraBlocks.BARNACLE_STONE.state() : b < 0.55 ? OsmaraBlocks.SHELFSTONE_BAND.state() : OsmaraBlocks.SHELFSTONE_DARK.state();
			}

			return b < 0.2 ? OsmaraBlocks.SHELFSTONE_BAND.state() : b < 0.3 ? OsmaraBlocks.SHELFSTONE_DARK.state() : OsmaraBlocks.SHELFSTONE.state();
		};
	}

	/** A material with another in patches, not block by block: {@code share} of the whole, patches about {@code size} blocks wide. */
	static Canvas.Paint patchy(int seed, double size, double share, Object main, Object other) {
		BlockState a = Canvas.state(main);
		BlockState b = Canvas.state(other);
		double limit = 0.62 - share * 1.25;
		return (x, y, z) -> ROUGH.fbm(x + y * 0.7 + seed * 13.0, z + y * 0.9, size, 2) + 0.16 * (Noise.hash(x, y, z, seed) - 0.5) > limit ? b : a;
	}

	/** Levels a round place to whole blocks, running out over {@code blend}; returns the feet's height there. */
	static int pad(Ground g, double x, double z, double r, double blend) {
		return pad(g, x, z, r, blend, (int) Math.round(g.feet(x, z)));
	}

	static int pad(Ground g, double x, double z, double r, double blend, int y) {
		for (int xx = (int) Math.floor(x - r - blend); xx <= x + r + blend; xx++) {
			for (int zz = (int) Math.floor(z - r - blend); zz <= z + r + blend; zz++) {
				double d = Math.hypot(xx + 0.5 - x, zz + 0.5 - z) + ROUGH.fbm(xx, zz, 6.0, 2) * 1.2;

				if (d > r + blend || Places.inside(xx, zz)) {
					continue;
				}

				double t = Math.clamp((d - r) / blend, 0.0, 1.0);
				t = t * t * (3.0 - 2.0 * t);
				double was = g.feet(xx, zz);

				if (Math.abs(was - y) < 0.05) {
					continue;
				}

				Ground.Kind kind = g.kind(xx, zz);
				g.lay(xx, zz, y + (was - y) * t, Ground.cube(kind).state(), (kind.shelf() ? SHELF : LOW).at(xx, y - 1, zz));
			}
		}

		return y;
	}

	/** Lays another ground over a round place, thinning out to its rim. */
	static void cover(Ground g, double x, double z, double r, BlockState top, int salt) {
		for (int xx = (int) Math.floor(x - r); xx <= x + r; xx++) {
			for (int zz = (int) Math.floor(z - r); zz <= z + r; zz++) {
				double d = Math.hypot(xx + 0.5 - x, zz + 0.5 - z) / r;

				if (d < 1.0 && g.random(xx, zz, salt) > (d - 0.55) * 2.2 && !Places.inside(xx, zz)) {
					g.cover(xx, zz, top);
				}
			}
		}
	}

	/** A spot one can look at more closely (its text is in {@code voyage/wilds.txt}). */
	static void look(Ground g, String name, double x, double z, double yaw) {
		Spots.mark(g, "wilds." + name, x, z, yaw);
	}

	static void lookAt(Ground g, String name, double x, double y, double z, double yaw) {
		g.c.mark("wilds." + name, x, y, z, (float) Math.IEEEremainder(yaw, 360.0));
	}

	static void find(Ground g, int n, double x, double z, double yaw) {
		Spots.mark(g, "find.w" + n, x, z, yaw);
	}

	static void findAt(Ground g, int n, double x, double y, double z, double yaw) {
		g.c.mark("find.w" + n, x, y, z, (float) Math.IEEEremainder(yaw, 360.0));
	}

	/** Gulls live here: a mark in the air over it. */
	static void gulls(Ground g, int n, double x, double y, double z) {
		g.c.mark("gulls." + n, x, y, z, 0.0F);
	}

	/** A burning lamp or fire on the ground, with its light. */
	static void lamp(Ground g, String id, double x, double z, double yaw, int variant) {
		double y = g.feet(x, z);
		double[] at = Building.shine(id);
		double a = Math.toRadians(yaw);
		g.put(id, x, z, yaw, variant);
		Building.light(g.c, x - Math.sin(a) * at[1], y + at[0], z + Math.cos(a) * at[1], (int) at[2]);
	}

	/** The degrees one looks from one point to another. */
	static double yaw(double x, double z, double tx, double tz) {
		return Math.toDegrees(Math.atan2(-(tx - x), tz - z));
	}

	/** Hollows out a round space with a rough skin; what is left of the floor below {@code floor} stays. */
	static void hollow(Ground g, double x, double floor, double z, double rx, double ry, double rz, int seed) {
		for (int xx = (int) Math.floor(x - rx); xx <= x + rx; xx++) {
			for (int zz = (int) Math.floor(z - rz); zz <= z + rz; zz++) {
				for (int y = (int) floor; y <= floor + ry; y++) {
					double dx = (xx + 0.5 - x) / rx;
					double dy = (y - floor) / ry;
					double dz = (zz + 0.5 - z) / rz;

					if (dx * dx + dy * dy + dz * dz + ROUGH.fbm(xx + seed * 31.0 + y * 0.6, zz + y * 0.8, 5.0, 2) * 0.55 < 0.92) {
						g.c.air(xx, y, zz);
					}
				}
			}
		}
	}

	/** A passage through rock from one point to another, {@code r} to each side and a man and a half high. */
	static void passage(Ground g, double ax, double ay, double az, double bx, double by, double bz, double r, double high) {
		int n = (int) Math.ceil(Math.hypot(bx - ax, bz - az) + Math.abs(by - ay));

		for (int i = 0; i <= n; i++) {
			double t = i / (double) n;
			double x = ax + (bx - ax) * t;
			double y = ay + (by - ay) * t;
			double z = az + (bz - az) * t;

			for (int xx = (int) Math.floor(x - r); xx <= x + r; xx++) {
				for (int zz = (int) Math.floor(z - r); zz <= z + r; zz++) {
					double d = Math.hypot(xx + 0.5 - x, zz + 0.5 - z) / r;

					if (d < 1.0) {
						for (int yy = (int) Math.round(y); yy < y + high * Math.sqrt(1.0 - d * d * 0.8); yy++) {
							g.c.air(xx, yy, zz);
						}
					}
				}
			}
		}
	}

	/** Rock along points {@code {x, y, z, radius}}: arches, columns, noses. */
	static void ridge(Ground g, Canvas.Paint rock, double[]... p) {
		for (int i = 0; i + 1 < p.length; i++) {
			double[] a = p[i];
			double[] b = p[i + 1];
			int n = (int) Math.ceil(Math.sqrt((b[0] - a[0]) * (b[0] - a[0]) + (b[1] - a[1]) * (b[1] - a[1]) + (b[2] - a[2]) * (b[2] - a[2])));

			for (int k = 0; k <= n; k++) {
				double t = k / (double) n;
				double x = a[0] + (b[0] - a[0]) * t;
				double y = a[1] + (b[1] - a[1]) * t;
				double z = a[2] + (b[2] - a[2]) * t;
				double r = (a[3] + (b[3] - a[3]) * t) * (1.0 + 0.4 * ROUGH.fbm(x + y, z - y, 4.0, 2));
				g.c.ball(x, y, z, r, rock);
			}
		}
	}

	/** Things in a ring that look to its middle. */
	static void ring(Ground g, String id, double x, double z, double r, int n, double from, int... leave) {
		for (int i = 0; i < n; i++) {
			boolean out = false;

			for (int l : leave) {
				out |= l == i;
			}

			if (!out) {
				double a = Math.toRadians(from + 360.0 * i / n);
				double px = x - Math.sin(a) * r;
				double pz = z + Math.cos(a) * r;
				g.put(id, px, pz, Math.toDegrees(a) + 180.0, i);
				g.take(px, pz, 1.0, 2);
			}
		}
	}

	/** Lets nothing grow within a round place. */
	static void keep(Ground g, double x, double z, double r) {
		g.take(x, z, r, 2);
		g.take(x, z, r + 2.0, 1);
	}
}
