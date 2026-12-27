package com.phiro.sabercraft.planet.area.ribs;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Cast;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/** Phase 34: the great skull in cells: solid where the client draws bone ({@link Skull}), dark inside, the ground before and under it. */
final class Head {
	private Head() {
	}

	static void build(Canvas c) {
		bank(c);
		bone(c);
		pieces(c);
		inside(c);
	}

	/** Sand drifted up behind the head and closes it there. */
	private static void bank(Canvas c) {
		for (int x = 561; x <= 583; x++) {
			for (int z = 612; z <= 627; z++) {
				for (int y = 47; y >= 44; y--) {
					double[] p = Skull.local(x + 0.5, y + 0.5, z + 0.5);
					double d = Math.hypot((x + 0.5 - 572.0) / 8.5, (z + 0.5 - 619.6) / 5.6);
					double h = 3.6 * (1.0 - d * d) + 0.5 * NOISE.at(x * 0.3, z * 0.3);

					if (p[0] < 1.6 && y + 0.5 - 44 < h && c.isAir(x, y, z)) {
						c.set(x, y, z, sand(x, z));
					}
				}
			}
		}
	}

	private static void bone(Canvas c) {
		Cast bone = new Cast();

		for (int x = 560; x <= 582; x++) {
			for (int z = 590; z <= 620; z++) {
				for (int y = 44; y <= 57; y++) {
					if (!c.isAir(x, y, z) && c.get(x, y, z) != Blocks.BARRIER.defaultBlockState()) {
						continue;
					}

					double[] p = Skull.local(x + 0.5, y + 0.5, z + 0.5);
					double in = Skull.inside(p[0], p[1], p[2]);

					// Whole cubes only well under the smooth bone: they keep the light out of the mouth.
					if (in > 1.15) {
						c.set(x, y, z, OsmaraBlocks.BONE);
					} else if (in > -0.95) {
						bone.fill(x, y, z, x + 0.99, y + 0.99, z + 0.99, (px, py, pz) -> {
							double[] q = Skull.local(px, py, pz);
							return Skull.inside(q[0], q[1], q[2]) > -0.05;
						});
					}
				}
			}
		}

		for (int side = -1; side <= 1; side += 2) {
			for (double t = 5.8; t < 25.8; t += 0.3) {
				double[] j = Skull.jaw(t);
				double[] h = Skull.jawThick(t);

				for (double v = Math.max(0.3, j[1] - h[0]); v < j[1] + h[0]; v += 0.3) {
					bone.ball(Skull.at(t, j[0] * side, v), h[1] * 0.9);
				}
			}

			for (int i = 0; i < Skull.TEETH.length; i++) {
				double[] d = Skull.TEETH[i];
				boolean up = d[0] > 0.5;

				// (Two are missing, the small ones are no hindrance.)
				if (d[2] < 1.4 || i == 5 && side > 0 || i == 12 && side < 0) {
					continue;
				}

				double[] o = Skull.outer(d[1], 0.03);
				double[] j = Skull.jaw(d[1]);
				double root = up ? o[1] + 0.35 : j[1] + Skull.jawThick(d[1])[0] - 0.3;
				double l = d[2];

				for (double u = 0.0; u < 0.85; u += 0.1) {
					double out = up ? o[0] - 0.42 : j[0] - 0.05;
					Vec3 at = Skull.at(d[1] - l * 0.34 * u * u, (out + l * d[3] * (u - 0.8 * u * u)) * side, root + (up ? -1 : 1) * (l + 0.35) * u);
					bone.ball(at, Math.max(0.2, l * 0.19 * (1.0 - u * u)));
				}
			}
		}

		for (int i = 0; i < 6; i++) {
			for (double u = 0.0; u < 0.8; u += 0.05) {
				bone.ball(Skull.crest(i, u), 0.3);
			}
		}

		bone.into(c);
	}

	private static void put(Canvas c, String id, Vec3 foot, int piece) {
		int x = (int) Math.floor(foot.x);
		int y = (int) Math.floor(foot.y);
		int z = (int) Math.floor(foot.z);

		if (!c.open(x, y, z)) {
			c.set(x, y, z, Blocks.BARRIER);
		}

		c.prop(id, foot.x, foot.y, foot.z, 0, piece);
	}

	private static void pieces(Canvas c) {
		for (int i = 0; i < 16; i++) {
			put(c, "ribs_skull", Skull.foot(i), i);
		}

		for (int i = 0; i < 4; i++) {
			put(c, "ribs_jaw", Skull.jawFoot(i), i);
		}
	}

	/** The mouth: sand, a few things the hunters left for whoever goes down. */
	private static void inside(Canvas c) {
		Vec3 a = Skull.at(11.6, 3.4, 0.0);
		Vec3 b = Skull.at(11.0, -3.6, 0.0);
		Building.lamp(c, "candles", a.x, c.ground(a.x, a.z, 46), a.z, 20, 0);
		c.prop("bones", b.x, c.ground(b.x, b.z, 46), b.z, 50, 1);
		Vec3 d = Skull.at(16.4, 2.7, 0.0);
		c.prop("ribs_bone", d.x, c.ground(d.x, d.z, 46), d.z, 35, 3 + 256);
		Vec3 e = Skull.at(19.0, -2.4, 0.0);
		c.prop("shells", e.x, c.ground(e.x, e.z, 46), e.z, 0, 2);
	}

	/** Levels the ground before and under the skull and lets it run out into the slope; also paints over the black rock of the deep where it shows. */
	static void ground(Canvas c) {
		Noise noise = new Noise(5521L);

		for (int x = 540; x <= 602; x++) {
			for (int z = 566; z <= 626; z++) {
				double d = Math.max(0.0, Math.hypot((x + 0.5 - 571.0) / 11.0, (z + 0.5 - 599.0) / 19.0) - 1.0) * 13.0;

				if (d > 22.0) {
					continue;
				}

				int top = c.top(x, z);
				int most = (int) Math.floor(43.0 + d * 0.8 + Math.max(0.0, d - 6.0) * 0.9 + noise.at(x * 0.1, z * 0.1) * Math.min(1.5, d * 0.5));

				if (top > most) {
					c.clear(x, most + 1, z, x, top + 6, z);
					c.set(x, most, z, sand(x, z));
				} else if (top < 43 && d < 0.01) {
					c.fill(x, top + 1, z, x, 43, z, OsmaraBlocks.RIPPLE_SAND);
				} else if (d < 0.01) {
					c.clear(x, 44, z, x, 46, z);
				}
			}
		}

		// The hollows of the valley: the deep's black stone goes under silt and grit.
		for (int x = 520; x <= 690; x++) {
			for (int z = 566; z <= 730; z++) {
				int top = c.top(x, z);

				for (int y = top; y > top - 5 && y > 30; y--) {
					var s = c.get(x, y, z);

					if (s == OsmaraBlocks.ABYSS_STONE.state() || s == OsmaraBlocks.ABYSS_VEIN.state() || s == OsmaraBlocks.ABYSS_BAND.state()) {
						c.set(x, y, z, y == top ? sand(x, z) : Noise.hash(x, y, z, 387) < 0.5F ? OsmaraBlocks.SHELFSTONE_DARK.state() : OsmaraBlocks.SHELFSTONE.state());
					}
				}
			}
		}
	}

	private static net.minecraft.world.level.block.state.BlockState sand(int x, int z) {
		double n = NOISE.fbm(x, z, 13.0, 3);
		return n > 0.25 ? OsmaraBlocks.SEAFLOOR.state() : n < -0.3 ? OsmaraBlocks.SHELL_GRIT.state() : OsmaraBlocks.RIPPLE_SAND.state();
	}

	private static final Noise NOISE = new Noise(5522L);
}
