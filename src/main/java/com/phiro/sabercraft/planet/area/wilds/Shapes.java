package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: forms of the open land made of blocks: dunes, crags, pools left by the tide, heads of coral, stumps of the stone kelp. */
final class Shapes {
	private static final Noise ROUGH = new Noise(7711);

	private Shapes() {
	}

	/** Drifts of sand all over the sandy ground, their steep sides away from the wind (which comes from the west). */
	static void dunes(Ground g) {
		for (int z = 0; z < 768; z++) {
			for (int x = 0; x < 768; x++) {
				double deep = g.sand(x, z);

				if (deep < 0.15 || Places.near(x, z, 6.0) || !g.easy(x, z) || g.kind(x, z) != Ground.Kind.SAND || g.taken(x, z) > 0) {
					continue;
				}

				double high = Math.min(1.0, (deep - 0.15) * 9.0) * 1.5 * (0.45 + 0.8 * Math.max(0.0, ROUGH.fbm(x, z, 40.0, 2) + 0.4));

				if (high < 0.15) {
					continue;
				}

				// (Runs out towards the ways.)
				for (int r = 2; r <= 6; r += 2) {
					if (g.taken(x + r, z) > 0 || g.taken(x - r, z) > 0 || g.taken(x, z + r) > 0 || g.taken(x, z - r) > 0) {
						high *= (r - 2) / 6.0;
						break;
					}
				}

				double t = (x * 0.93 + z * 0.36) / 12.0 + ROUGH.fbm(x + 300.0, z, 30.0, 2) * 1.6;
				t -= Math.floor(t);
				double form = t < 0.72 ? t / 0.72 : (1.0 - t) / 0.28;
				form = form * form * (3.0 - 2.0 * form);
				double y = g.feet(x, z) + form * high;

				if (form * high > 0.1) {
					g.lay(x, z, y, OsmaraBlocks.RIPPLE_SAND.state(), OsmaraBlocks.RIPPLE_SAND.state());
				}
			}
		}
	}

	/** Bare rock that breaks through the ground: a few tilted blocks of layers, {@code r} wide and {@code h} high. */
	static void crag(Ground g, double x, double z, double r, double h, int seed) {
		boolean shelf = g.kind(x, z).shelf() || g.feet(x, z) > 90.0;
		Canvas.Paint rock = (px, py, pz) -> {
			double band = py + (px * 0.21 + pz * 0.12) + ROUGH.fbm(px, pz, 9.0, 2) * 2.0;
			double b = band * 0.31 - Math.floor(band * 0.31);

			if (!shelf && py < 80) {
				return b < 0.35 ? OsmaraBlocks.BARNACLE_STONE.state() : b < 0.55 ? OsmaraBlocks.SHELFSTONE_BAND.state() : OsmaraBlocks.SHELFSTONE_DARK.state();
			}

			return b < 0.2 ? OsmaraBlocks.SHELFSTONE_BAND.state() : b < 0.3 ? OsmaraBlocks.SHELFSTONE_DARK.state() : OsmaraBlocks.SHELFSTONE.state();
		};
		double lean = 0.35 * (Noise.hash(seed, 1, 1, 712) - 0.5);
		double turn = Noise.hash(seed, 2, 1, 712) * Math.PI;

		for (int xx = (int) Math.floor(x - r - 1); xx <= x + r + 1; xx++) {
			for (int zz = (int) Math.floor(z - r - 1); zz <= z + r + 1; zz++) {
				double dx = xx + 0.5 - x;
				double dz = zz + 0.5 - z;
				double u = (dx * Math.cos(turn) + dz * Math.sin(turn)) / r;
				double w = (-dx * Math.sin(turn) + dz * Math.cos(turn)) / (r * 0.66);
				double d = Math.max(Math.abs(u), Math.abs(w)) * 0.6 + Math.hypot(u, w) * 0.4 + ROUGH.fbm(xx + seed * 31.0, zz, 5.0, 2) * 0.5;

				if (d >= 1.0 || g.taken(xx + 0.5, zz + 0.5) > 1) {
					continue;
				}

				double top = h * Math.min(1.0, (1.0 - d) * 2.2) * (0.75 + 0.5 * Math.max(-0.5, ROUGH.fbm(xx, zz + seed * 17.0, 4.0, 2))) + lean * (u * r);
				int base = g.top(xx, zz);
				int n = (int) Math.round(top);

				for (int i = 1; i <= n; i++) {
					g.c.set(xx, base + i, zz, rock.at(xx, base + i, zz));
				}

				if (n > 0) {
					g.raise(xx, zz, base + n);
					g.take(xx, zz, 2);
				}
			}
		}
	}

	/** A hollow that kept some of the last tide: water, a rim of weed and salt. Only on level ground. */
	static boolean pool(Ground g, double x, double z, double rx, double rz, int seed) {
		double low = Double.MAX_VALUE;
		double high = -Double.MAX_VALUE;

		for (int xx = (int) (x - rx - 1); xx <= x + rx + 1; xx++) {
			for (int zz = (int) (z - rz - 1); zz <= z + rz + 1; zz++) {
				double dx = (xx + 0.5 - x) / rx;
				double dz = (zz + 0.5 - z) / rz;

				if (dx * dx + dz * dz < 1.4) {
					low = Math.min(low, g.feet(xx, zz));
					high = Math.max(high, g.feet(xx, zz));

					if (g.taken(xx + 0.5, zz + 0.5) > 0) {
						return false;
					}
				}
			}
		}

		if (high - low > 2.2) {
			return false;
		}

		int level = (int) Math.floor(low + 0.3) - 1;

		for (int xx = (int) (x - rx - 3); xx <= x + rx + 3; xx++) {
			for (int zz = (int) (z - rz - 3); zz <= z + rz + 3; zz++) {
				double dx = (xx + 0.5 - x) / rx;
				double dz = (zz + 0.5 - z) / rz;
				double d = Math.sqrt(dx * dx + dz * dz) + ROUGH.fbm(xx + seed * 13.0, zz, 4.0, 2) * 0.35;

				if (d < 1.0) {
					int deep = d < 0.55 ? 2 : 1;

					for (int y = g.top(xx, zz) + 1; y > level; y--) {
						g.c.air(xx, y, zz);
					}

					for (int i = 0; i < deep; i++) {
						g.c.water(xx, level - i, zz);
					}

					float r = g.random(xx, zz, 713);
					g.c.set(xx, level - deep, zz, r < 0.4 ? OsmaraBlocks.ALGAE_CRUST : r < 0.7 ? OsmaraBlocks.SHELL_GRIT : r < 0.8 ? OsmaraBlocks.CORAL_TEAL : OsmaraBlocks.BARNACLE_STONE);
					g.raise(xx, zz, level - deep);
					g.take(xx, zz, 2);
				} else if (d < 1.55) {
					double t = (d - 1.0) / 0.55;
					double was = g.feet(xx, zz);
					double y = level + 1.0 + (was - level - 1.0) * t * t;
					BlockState top = d < 1.22 ? OsmaraBlocks.ALGAE_CRUST.state() : g.random(xx, zz, 714) < 0.4 ? OsmaraBlocks.SALT_DIRTY.state() : OsmaraBlocks.SHELL_GRIT.state();
					g.lay(xx, zz, Math.max(level + 1.0, y), top, OsmaraBlocks.BARNACLE_STONE.state());
					g.take(xx, zz, 1);
				}
			}
		}

		return true;
	}

	/** A dead head of coral: a dome with ledges, hollow places and arms, {@code r} wide. */
	static void coral(Ground g, double x, double z, double r, double h, int seed) {
		OsmaraBlocks.Cube[] of = {OsmaraBlocks.CORAL_ROSE, OsmaraBlocks.CORAL_OCHRE, OsmaraBlocks.CORAL_TEAL};
		OsmaraBlocks.Cube main = of[Math.floorMod(seed, 3)];
		OsmaraBlocks.Cube other = of[Math.floorMod(seed / 3 + 1, 3)];
		int base = g.top((int) Math.floor(x), (int) Math.floor(z));

		for (int xx = (int) Math.floor(x - r - 2); xx <= x + r + 2; xx++) {
			for (int zz = (int) Math.floor(z - r - 2); zz <= z + r + 2; zz++) {
				double d = Math.hypot(xx + 0.5 - x, zz + 0.5 - z) / r;

				if (d > 1.4 || g.taken(xx + 0.5, zz + 0.5) > 1) {
					continue;
				}

				int from = g.top(xx, zz) + 1;
				int last = from - 1;

				for (int y = from; y <= base + h + 1; y++) {
					double t = (y - base) / h;
					// Wider over its waist, like a mushroom rock; grooves run round it.
					double wide = t < 0.35 ? 0.72 + 0.2 * t : t < 0.8 ? 1.0 : 1.0 - (t - 0.8) * 2.6;
					wide += 0.09 * Math.sin(y * 2.1) + ROUGH.fbm(xx * 1.0 + seed * 7.0, y * 3.0 + zz, 4.0, 2) * 0.42;

					if (d < wide) {
						double patch = ROUGH.fbm(xx + y * 0.7, zz + seed, 6.0, 2);
						g.c.set(xx, y, zz, patch > 0.22 ? other : patch < -0.32 ? OsmaraBlocks.BARNACLE_STONE : main);
						last = y;
					}
				}

				if (last >= from) {
					g.raise(xx, zz, last);
					g.take(xx, zz, 2);
				}
			}
		}
	}

	/** Trunks of the old kelp wood, broken off, as thick as a tree: {@code h} high, leaning with the current. */
	static void stump(Ground g, double x, double z, double r, double h, int seed) {
		int base = g.top((int) Math.floor(x), (int) Math.floor(z));

		for (int y = -1; y <= h; y++) {
			double t = y / h;
			double cx = x + 0.32 * h * t * t;
			double cz = z + 0.1 * h * t * (Noise.hash(seed, 3, 1, 715) - 0.5);
			double rr = r * (y < 1 ? 1.5 : y < 2 ? 1.2 : 1.0 - 0.3 * t);

			for (int xx = (int) Math.floor(cx - rr); xx <= cx + rr; xx++) {
				for (int zz = (int) Math.floor(cz - rr); zz <= cz + rr; zz++) {
					double d = Math.hypot(xx + 0.5 - cx, zz + 0.5 - cz);

					if (d < rr && (y < h - 1.5 || Noise.hash(xx, zz, seed, 716) < 0.6)) {
						g.c.set(xx, base + 1 + y, zz, y == 2 && Noise.hash(xx, zz, seed, 717) < 0.12 ? OsmaraBlocks.KELPSTONE_LIT : OsmaraBlocks.KELPSTONE);

						if (y < 3) {
							g.take(xx, zz, 2);
						}
					}
				}
			}
		}

		// (Its torn edge: no splinter without the trunk.)
		int far = (int) (0.32 * h + r) + 1;
		Building.crumbs(g.c, (int) x - 3, base + (int) h - 2, (int) z - far, (int) x + far, base + (int) h + 2, (int) z + far, 4);
	}
}
