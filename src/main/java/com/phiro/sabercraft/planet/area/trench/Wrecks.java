package com.phiro.sabercraft.planet.area.trench;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: what fell into the southern Trench: a freighter that got stuck between the walls, torn in the middle, with an
 * engine room at its far end; the bow of a big trawler that stands in the silt; boats on ledges. And the gorge in the north,
 * where the ground sinks slowly into the dark: the only way down without a stair.
 */
final class Wrecks {
	/** The freighter's axis: bow in the western wall, engines in the east. */
	private static final double AX = 681.0;
	private static final double AY = 33.4;
	private static final double AZ = 502.5;
	private static final double BX = 722.0;
	private static final double BY = 28.4;
	private static final double BZ = 511.5;
	private static final double L = Math.hypot(BX - AX, BZ - AZ);
	private static final double R = 4.9;

	private Wrecks() {
	}

	static void build(Canvas c) {
		freighter(c);
		rooms(c);
		trawler(c);
		boats(c);
		gorge(c);
		south(c);
	}

	/** The feet inside the freighter at a way along it. */
	private static double deck(double t) {
		return Math.round((AY + (BY - AY) * t - 2.4) * 2.0) / 2.0;
	}

	static double x(double t, double side) {
		return AX + (BX - AX) * t + (BZ - AZ) / L * -side;
	}

	static double z(double t, double side) {
		return AZ + (BZ - AZ) * t + (BX - AX) / L * side;
	}

	private static BlockState skin(int x, int y, int z, double t, double v) {
		if (t > 0.86 && t < 0.89 || t > 0.17 && t < 0.20) {
			return OsmaraBlocks.HULL_YELLOW.state();
		}

		double old = Rock.cloud(x + y * 0.9, z * 1.4 - y * 1.6, 11.0) + Noise.hash(x, y, z, 880) * 0.10;

		if (old > 0.20) {
			return OsmaraBlocks.HULL_RUST.state();
		}

		if (old < -0.42) {
			return OsmaraBlocks.BARNACLE_STONE.state();
		}

		return v > 0.4 && v < 1.6 ? OsmaraBlocks.HULL_RED.state() : OsmaraBlocks.HULL_GREY.state();
	}

	private static void freighter(Canvas c) {
		for (int x = (int) AX - 6; x <= BX + 9; x++) {
			for (int z = (int) AZ - 9; z <= BZ + 9; z++) {
				double ex = (BX - AX) / L;
				double ez = (BZ - AZ) / L;
				double along = (x + 0.5 - AX) * ex + (z + 0.5 - AZ) * ez;
				double side = -(x + 0.5 - AX) * ez + (z + 0.5 - AZ) * ex;
				double t = along / L;

				if (t < -0.08 || t > 1.02) {
					continue;
				}

				double r = R * (t < 0.14 ? Math.sqrt(Math.max(0.05, (t + 0.10) / 0.24)) : t > 0.94 ? 0.86 : 1.0);
				double feet = deck(Noise.clamp(t, 0, 1));
				int f = (int) Math.floor(feet);

				for (int y = 20; y <= 42; y++) {
					double v = y + 0.5 - (AY + (BY - AY) * t);
					double n = Math.hypot(side / r, v / (r * 0.92));

					if (n >= 1.0) {
						continue;
					}

					double torn = Noise.hash(x, y, z, 881) * 0.05 + Rock.rough(x, y, z) * 0.03;
					boolean gap = t > 0.50 + torn && t < 0.615 - torn && v > -3.6 + torn * 20;
					boolean shell = n > 1.0 - 1.12 / r;
					boolean bulk = t > 0.625 && t < 0.655 || t > 0.215 && t < 0.24 || t > 0.985;
					// Where it was torn open: a side in front, the roof over the hold.
					boolean hole = side < -2.4 && t > 0.055 && t < 0.165 && v > -2.8 && v < 1.2 || side > 1.0 && t > 0.33 && t < 0.42 + torn && v > 1.4 || side < 0 && t > 0.80 && t < 0.84 && v > 3;

					if (gap || hole && shell) {
						c.air(x, y, z);
					} else if (shell) {
						c.set(x, y, z, skin(x, y, z, t, v));
					} else if (y < f) {
						c.set(x, y, z, y == f - 1 ? (Math.abs(side) < 1.0 ? OsmaraBlocks.GRATING.state() : OsmaraBlocks.DECK_PLATE.state()) : OsmaraBlocks.HULL_RUST.state());
					} else if (bulk) {
						boolean door = Math.abs(side) < 1.1 && y < f + 3 && t < 0.9;
						c.set(x, y, z, door ? Blocks.AIR.defaultBlockState() : OsmaraBlocks.HULL_GREY.state());
					} else if (y == f && feet - f > 0.25) {
						c.set(x, y, z, OsmaraBlocks.STEEL.slab());
					} else if (!c.isAir(x, y, z)) {
						c.air(x, y, z);
					}
				}
			}
		}

		// Ribs in the gap, two of them; the keel still holds the halves together.
		for (double t : new double[] {0.535, 0.58}) {
			for (int i = 0; i <= 60; i++) {
				double a = Math.toRadians(-130 + i * 260.0 / 60);

				if (t > 0.55 && a > 1.1 || t < 0.55 && a < -1.6) {
					continue;
				}

				double side = Math.sin(a) * (R - 0.6);
				double up = Math.cos(a) * (R - 0.6) * 0.92;
				c.set((int) Math.floor(x(t, side)), (int) Math.floor(AY + (BY - AY) * t + up), (int) Math.floor(z(t, side)), OsmaraBlocks.HULL_RUST.state());
			}
		}

		for (double t = 0.48; t < 0.64; t += 0.01) {
			c.set((int) Math.floor(x(t, 0)), (int) Math.floor(deck(t)) - 2, (int) Math.floor(z(t, 0)), OsmaraBlocks.HULL_RUST.state());
		}

		// The engines, a fin.
		for (int side = -1; side <= 1; side += 2) {
			for (int x = (int) BX - 4; x <= BX + 6; x++) {
				for (int z = (int) BZ - 8; z <= BZ + 8; z++) {
					double along = ((x + 0.5 - AX) * (BX - AX) + (z + 0.5 - AZ) * (BZ - AZ)) / L - L;
					double off = -(x + 0.5 - AX) * (BZ - AZ) / L + (z + 0.5 - AZ) * (BX - AX) / L - side * 2.3;

					for (int y = 22; y <= 34; y++) {
						double d = Math.hypot(off, y + 0.5 - BY + 0.4);

						if (along > 0.4 && along < 4.4 && d < 2.35) {
							c.set(x, y, z, d > 1.35 ? along > 3.2 ? OsmaraBlocks.HULL_RUST.state() : OsmaraBlocks.STEEL.full() : along < 1.8 ? OsmaraBlocks.MACHINE.state() : Blocks.AIR.defaultBlockState());
						}
					}
				}
			}
		}

		for (int i = 0; i < 9; i++) {
			double t = 0.78 + i * 0.02;
			int high = 1 + i * 5 / 8;

			for (int y = 0; y < high; y++) {
				c.set((int) Math.floor(x(t, 0)), (int) Math.floor(AY + (BY - AY) * t + R * 0.92) + y, (int) Math.floor(z(t, 0)), y == high - 1 ? OsmaraBlocks.HULL_YELLOW.state() : OsmaraBlocks.HULL_GREY.state());
			}
		}
	}

	private static void rooms(Canvas c) {
		// In front, where one climbs in: a cockpit that nobody left in time.
		c.prop("console", x(0.19, 2.2), deck(0.19), z(0.19, 2.2), 180 - 12);
		c.prop("stool", x(0.16, 0.8), deck(0.16), z(0.16, 0.8), 60);
		// The hold.
		c.prop("crate_long", x(0.29, 2.6), deck(0.29), z(0.29, 2.6), 10);
		c.prop("crate_stack", x(0.44, -2.7), deck(0.44), z(0.44, -2.7), -20);
		c.prop("barrel_lying", x(0.38, 1.6), deck(0.38), z(0.38, 1.6), 50);
		c.prop("net_heap", x(0.34, -2.2), deck(0.34), z(0.34, -2.2), 0);
		c.prop("kelp_frond", x(0.40, 2.8), deck(0.40), z(0.40, 2.8), 0, 5);
		c.prop("polyps", x(0.27, -2.9), deck(0.27), z(0.27, -2.9), 0, 7);
		c.prop("chain_hung", x(0.47, 0.6), AY - 5 * 0.47 + 3.2, z(0.47, 0.6), 0);
		// Behind the gap, the engine room.
		double t = 0.83;
		int f = (int) Math.floor(deck(t));

		for (int x = (int) x(0.70, 0) - 1; x <= x(0.96, 0) + 1; x++) {
			for (int z = 500; z <= 518; z++) {
				double along = ((x + 0.5 - AX) * (BX - AX) + (z + 0.5 - AZ) * (BZ - AZ)) / (L * L);
				double side = -(x + 0.5 - AX) * (BZ - AZ) / L + (z + 0.5 - AZ) * (BX - AX) / L;

				if (along < 0.76 || along > 0.95 || Math.abs(side) > 1.3) {
					continue;
				}

				for (int y = f - 1; y <= f + 2; y++) {
					if (c.isAir(x, y, z) || y == f - 1) {
						boolean heart = Math.abs(side) > 0.5 && y == f + 1 && along > 0.80 && along < 0.90;
						c.set(x, y, z, heart ? OsmaraBlocks.MACHINE_LIT.state() : along > 0.79 && along < 0.81 || y == f + 2 ? OsmaraBlocks.HULL_GREY.state() : OsmaraBlocks.MACHINE.state());
					}
				}
			}
		}

		c.prop("console", x(0.69, -2.9), deck(0.69), z(0.69, -2.9), 0);
		c.prop("bedroll", x(0.70, 2.8), deck(0.70), z(0.70, 2.8), -80);
		c.prop("crate_small", x(0.74, 3.2), deck(0.74), z(0.74, 3.2), 15);
		Building.lamp(c, "lantern", x(0.74, 3.2), deck(0.74) + 0.62, z(0.74, 3.2), 0);
		c.prop("junction_box", x(0.665, -2.2), deck(0.66) + 1.4, z(0.665, -2.2), -102);
		Rock.glow(c, x(0.86, -2.6), deck(0.86) + 2, z(0.86, -2.6), 8);
		Rock.glow(c, x(0.30, 0), deck(0.30) + 2, z(0.30, 0), 7);
		Rock.glow(c, x(0.12, 0), deck(0.12) + 2, z(0.12, 0), 6);
		c.mark("trench.wreck", x(0.40, -0.6), deck(0.40), z(0.40, -0.6), -102);
		c.mark("trench.wreck.engine", x(0.78, -2.7), deck(0.78), z(0.78, -2.7), -102);
		c.mark("leap.trench.5", x(0.44, 0), deck(0.44), z(0.44, 0), -102);
		c.mark("leap.trench.6", x(0.642, 0), deck(0.642), z(0.642, 0), 78);

		// From the window of the stair to the hole in its side.
		Canvas.Paint on = (x, y, z) -> Noise.hash(x, y, z, 882) < 0.3F ? OsmaraBlocks.HULL_RUST.state() : null;
		Rock.ledge(c, 1.5, 4, 3.0, on, OsmaraBlocks.QUAY.slab(), 682.0, 33, 495.5, 685.6, deck(0.11), 498.6, 686.4, deck(0.11), 500.4);
		// A torn wing on the ground, and what slid out.
		for (int i = 0; i < 9; i++) {
			for (int j = 0; j < 6 - i / 2; j++) {
				int x = 697 + i;
				int z = 515 + j;
				int y = c.top(x, z, 24) + 1 + (i > 5 ? 0 : 0);
				c.set(x, y, z, j == 0 ? OsmaraBlocks.HULL_YELLOW.state() : skin(x, y, z, 0.5, i % 3));
			}
		}

		c.prop("scrap_big", 706.0, c.ground(706.0, 509.0, 22), 509.0, 30);
		c.prop("scrap_heap", 700.5, c.ground(700.5, 505.0, 22), 505.0, 100);
		c.prop("rubble", 709.0, c.ground(709.0, 513.0, 22), 513.0, 0);
	}

	/** The bow of a trawler, driven into the silt, its stem up. */
	private static void trawler(Canvas c) {
		double ax = 733.5;
		double ay = 10.0;
		double az = 590.5;
		double bx = 727.5;
		double by = 31.0;
		double bz = 577.5;
		double l = Math.sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay) + (bz - az) * (bz - az));
		double dx = (bx - ax) / l;
		double dy = (by - ay) / l;
		double dz = (bz - az) / l;
		// Sideways: level; the third: what was up on board.
		double h = Math.hypot(dx, dz);
		double sx = -dz / h;
		double sz = dx / h;
		double ux = dy * sz;
		double uy = dz * sx - dx * sz;
		double uz = -dy * sx;

		if (uy < 0) {
			ux = -ux;
			uy = -uy;
			uz = -uz;
		}

		for (int x = 716; x <= 746; x++) {
			for (int z = 566; z <= 602; z++) {
				for (int y = 11; y <= 36; y++) {
					double px = x + 0.5 - ax;
					double py = y + 0.5 - ay;
					double pz = z + 0.5 - az;
					double t = (px * dx + py * dy + pz * dz) / l;
					double s = Math.abs(px * sx + pz * sz);
					double u = px * ux + py * uy + pz * uz;

					if (t < 0.0 || t > 1.0 || u > 3.2) {
						continue;
					}

					// Narrow at the stem and at the keel.
					double wide = 5.0 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow(t, 2.6))) * Math.sqrt(Noise.clamp((u + 4.6 + (1 - t)) / 5.0, 0.0, 1.0));

					if (s > wide || Rock.solid(c, x, y, z)) {
						continue;
					}

					boolean shell = s > wide - 1.1 || u < -3.4;
					boolean deck = u > 1.6 && u < 2.7;
					boolean hole = Rock.cloud(y * 3.0 + s, z * 3.0 + x, 9.0) > 0.42;

					if (shell && !hole) {
						c.set(x, y, z, u > 1.8 ? OsmaraBlocks.HULL_WHITE.state() : (int) Math.floor(t * 24) % 8 == 5 ? OsmaraBlocks.HULL_RUST.state() : Rock.cloud(x + y * 0.8, z - y * 1.3, 9.0) + Noise.hash(x, y, z, 883) * 0.12 > 0.22 ? OsmaraBlocks.HULL_RUST.state() : OsmaraBlocks.HULL_TEAL.state());
					} else if (deck && Noise.hash(x, y, z, 884) < 0.85F && s < wide - 0.6) {
						c.set(x, y, z, OsmaraBlocks.DRIFTWOOD.full());
					}
				}
			}
		}

		c.prop("anchor_big", 722.6, c.ground(722.6, 586.5, 24), 586.5, 30);
		c.prop("chain_big", 725.0, c.ground(725.0, 588.0, 24), 588.0, 60);
		c.prop("mast_rigging", 741.0, c.ground(741.0, 583.0, 24) - 1.0, 583.0, 70);
		c.prop("net_heap", 737.0, c.ground(737.0, 594.6, 24), 594.6, 10);
	}

	/** A prop on whatever is under a spot, looking down from a height. */
	private static void on(Canvas c, String id, double x, double z, int from, double sink, float yaw, int variant) {
		double y = c.ground(x, z, from);

		if (y > 10) {
			c.prop(id, x, y - sink, z, yaw, variant);
		}
	}

	private static void boats(Canvas c) {
		// Ledges for them: shelves of rock on the walls.
		Canvas.Paint none = (x, y, z) -> null;
		Rock.ledge(c, 2.6, 5, 4.0, none, OsmaraBlocks.QUAY.slab(), 716.0, 31, 455.0, 717.0, 31, 462.0);
		Rock.ledge(c, 2.4, 5, 4.0, none, OsmaraBlocks.QUAY.slab(), 725.0, 28, 520.0, 729.0, 28, 526.0);
		on(c, "boat_fishing_broken", 715.6, 458.4, 36, 0.1, 15, 1);
		on(c, "boat_launch_broken", 727.2, 523.4, 33, 0.1, -35, 2);
		on(c, "hull_ribs", 700.0, 452.0, 26, 0.5, 20, 0);
		on(c, "hull_bow", 712.5, 536.0, 24, 0.7, 150, 0);
		on(c, "boat_row_broken", 689.0, 455.0, 24, 0.15, 60, 1);
		c.prop("kelp_hang", 715.8, 30.0, 459.0, 0, 4);
	}

	/** The gorge in the north: bones, old stones by the way, the first cold lights. */
	private static void gorge(Canvas c) {
		// Two stones like posts under the bridge of rock: someone marked the way down, very long ago.
		for (double[] p : new double[][] {{629.5, 215.5, 8, 36}, {637.5, 217.5, 6, 36}, {611.5, 177.5, 6, 50}, {641.5, 229.5, 7, 36}}) {
			int foot = c.top((int) p[0], (int) p[1], (int) p[3]) + 1;

			for (int y = foot - 1; y < foot + p[2]; y++) {
				int up = y - foot;
				c.fill((int) p[0], y, (int) p[1], (int) p[0] + 1, y, (int) p[1] + 1, up == p[2] - 1 ? OsmaraBlocks.CHOIR_RELIEF.state() : up == p[2] - 3 ? OsmaraBlocks.CHOIR_INLAY.state() : OsmaraBlocks.CHOIR_PILLAR.state());
			}
		}

		on(c, "statue_fallen", 634.0, 212.4, 36, 0.15, 30, 2);
		on(c, "bone_rib", 619.0, 190.0, 39, 0.2, 20, 0);
		on(c, "bone_rib", 621.6, 192.6, 39, 0.3, 26, 1);
		on(c, "bone_rib", 624.4, 195.0, 39, 0.2, 30, 2);
		on(c, "skull", 628.0, 198.4, 39, 0.1, 40, 0);
		on(c, "cairn", 607.4, 158.6, 50, 0, 0, 0);
		on(c, "cairn", 617.0, 183.0, 50, 0, 60, 1);
		on(c, "sign_post", 604.6, 153.0, 55, 0, 150, 1);
		on(c, "polyps", 630.4, 216.6, 40, 0, 0, 1);
		on(c, "polyps", 641.0, 221.0, 40, 0, 30, 4);
		on(c, "polyps", 634.6, 201.0, 40, 0, 60, 6);
		on(c, "kelp_frond", 636.0, 218.6, 40, 0, 0, 2);
		on(c, "kelp_frond", 628.4, 222.0, 40, 0, 70, 5);
		on(c, "crystal", 625.6, 203.6, 40, 0, 0, 4);
		on(c, "crab_moult", 638.6, 214.6, 40, 0, 100, 1);
		on(c, "driftwood_big", 610.0, 168.0, 50, 0, 60, 0);
		on(c, "rock_cluster", 621.0, 178.0, 45, 0.1, 0, 1);

		for (double[] g : new double[][] {{631, 203, 3}, {638, 212, 3}, {630, 221, 3}, {620, 193, 3}, {642, 227, 3}}) {
			int y = c.top((int) g[0], (int) g[1], 37);
			Rock.glow(c, g[0], y + g[2], g[1], 7);
		}

		c.mark("trench.gorge", 608.5, c.ground(608.5, 162.5, 50), 162.5, -25);
		c.mark("trench.gorge.arch", 631.5, c.ground(631.5, 212.0, 42), 212.0, 160);
	}

	/** The southern floor: pools, a few lights, moults. */
	private static void south(Canvas c) {
		Kelp.pool(c, 702.0, 527.0, 5.5);
		Kelp.pool(c, 742.0, 566.0, 6.5);
		Kelp.pool(c, 683.0, 446.0, 4.5);
		on(c, "polyps", 695.0, 524.0, 24, 0, 0, 2);
		on(c, "polyps", 709.0, 531.0, 24, 0, 50, 5);
		on(c, "polyps", 734.0, 566.0, 24, 0, 90, 3);
		on(c, "polyps", 688.6, 443.0, 26, 0, 20, 8);
		on(c, "kelp_frond", 690.0, 490.0, 24, 0, 20, 3);
		on(c, "kelp_frond", 712.6, 498.0, 24, 0, 40, 6);
		on(c, "kelp_frond", 749.0, 571.0, 22, 0, 0, 9);
		on(c, "crab_moult", 717.0, 545.0, 24, 0, 20, 0);
		on(c, "crab_moult", 699.0, 496.0, 24, 0, 120, 2);
		on(c, "bones", 745.0, 557.0, 24, 0, 10, 0);
		on(c, "shells", 721.0, 553.0, 24, 0, 0, 0);
		on(c, "rock_cluster", 752.0, 588.0, 24, 0.1, 0, 2);
		on(c, "rock_cluster", 694.0, 513.0, 24, 0.1, 60, 0);
		on(c, "crystal", 727.0, 548.0, 24, 0, 0, 1);

		for (double[] g : new double[][] {{695, 523, 3}, {710, 530, 3}, {686, 446, 3}, {720, 545, 4}, {735, 565, 3}, {700, 497, 3}, {744, 560, 3}, {722, 515, 4}, {726, 530, 4}, {704, 540, 4}, {698, 530, 4}, {714, 470, 5}, {680, 460, 5}, {690, 512, 4}, {712, 505, 4}}) {
			int y = c.top((int) g[0], (int) g[1], 26);
			Rock.glow(c, g[0], y + g[2], g[1], 7);
		}

		// The bridge of rock over the southern canyon: from here one sees the railway, the freighter and the crack.
		c.mark("trench.view", 713.5, c.ground(713.5, 540.5, 60), 540.5, 165);
		c.mark("trench.south", 760.5, c.ground(760.5, 612.5, 40), 612.5, 45);
		c.mark("rays.t1", 663.5, c.ground(663.5, 306.5, 30), 306.5, 0);
		c.mark("rays.t2", 692.5, c.ground(692.5, 462.5, 30), 462.5, 0);
		c.mark("rays.t3", 611.5, c.ground(611.5, 166.5, 50), 166.5, 0);
		c.mark("rays.t4", 738.5, c.ground(738.5, 574.5, 30), 574.5, 0);
	}
}
