package com.phiro.sabercraft.planet.area.trench;

import net.minecraft.world.level.block.Blocks;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the cave of the great crab: round, 28 wide, a dome with a hole to the sky, six pillars of rock that break, a corner
 * with eggs; in from the halls in the north, out in the west (a passage that climbs to the Choir's balcony) and in the south
 * (the crab's own tunnel to the southern canyon).
 */
final class Arena {
	static final double X = 752.5;
	static final double Z = 378.5;
	static final int Y = 20;
	private static final double R = 14.0;
	private static final double RING = 8.8;

	private Arena() {
	}

	static double pillarX(int i) {
		return X + Math.sin(Math.toRadians(i * 60 + 30)) * RING;
	}

	static double pillarZ(int i) {
		return Z + Math.cos(Math.toRadians(i * 60 + 30)) * RING;
	}

	static void build(Canvas c) {
		Rock.cave(c, 732, Y - 3, 358, 772, 44, 398, 3.5, (x, y, z) -> {
			double r = Math.hypot(x - X, z - Z);
			double up = Math.max(0.0, y - Y - 3) / 13.5;
			return Math.max((Math.pow(Math.pow(r / (R + 1.2), 2.6) + Math.pow(up, 2.4), 0.4) - 1.0) * 13.0 + Rock.rough(x, y, z) * (y < Y + 1 ? 0.5 : 1.3), Y - y);
		});

		// The floor: level, silt over rock, a worn ring where she goes round.
		for (int x = 734; x <= 771; x++) {
			for (int z = 360; z <= 397; z++) {
				double r = Math.hypot(x + 0.5 - X, z + 0.5 - Z);

				if (c.isAir(x, Y, z) && r < 18) {
					c.set(x, Y - 1, z, r > 9.8 && r < 12.4 ? OsmaraBlocks.SHELL_GRIT.state() : Rock.cloud(x * 1.5, z * 1.5, 9.0) > 0.12 ? OsmaraBlocks.DEEP_SILT.state() : Rock.stone(x, Y - 1, z));

					if (r > 12.8 && Rock.cloud(x * 2.0 + 60, z * 2.0, 7.0) > 0.05) {
						c.set(x, Y, z, OsmaraBlocks.layer(1 + (int) (Noise.hash(x, 1, z, 851) * 3)));
					}
				}
			}
		}

		// The hole in the dome.
		Rock.carve(c, 744, Y + 13, 368, 762, 72, 390, (x, y, z) -> Math.hypot((x - 754.0) / 1.25, z - 377.0) - 2.5 - Math.max(0.0, y - 46.0) * 0.12 - Rock.rough(x, y, z) * 0.7);

		for (int k = 0; k < 3; k++) {
			c.prop("light_shaft", 753.2, Y + k * 7, 377.0, 40, k + 24);
			c.prop("light_shaft", 755.4, Y + k * 7, 377.8, 100, k);
		}

		for (int i = 0; i < 6; i++) {
			pillar(c, i);
		}

		things(c);
		ways(c);
		c.zone("in.ruin", 730, 14, 366, 770, 46, 398, true);
	}

	/** How thick a pillar is at a height over the floor: like two drops of stone that met. */
	private static double thick(double up) {
		return 1.15 + 0.9 * Math.exp(-up / 1.4) + 0.05 * Math.pow(Math.max(0.0, up - 6.0), 1.6);
	}

	private static void pillar(Canvas c, int i) {
		double px = pillarX(i);
		double pz = pillarZ(i);

		for (int y = Y - 1; y < Y + 22; y++) {
			for (int x = (int) px - 6; x <= px + 6; x++) {
				for (int z = (int) pz - 6; z <= pz + 6; z++) {
					double d = Math.hypot(x + 0.5 - px, z + 0.5 - pz) + Rock.rough(x, y, z) * 0.35;

					if (d < thick(y - Y) && c.open(x, y, z)) {
						c.set(x, y, z, Rock.stone(x, y, z));
					}
				}
			}
		}

		c.overlay("ruin.pillar." + (i + 1) + ".broken", () -> {
			for (int x = (int) px - 4; x <= px + 4; x++) {
				for (int z = (int) pz - 4; z <= pz + 4; z++) {
					double d = Math.hypot(x + 0.5 - px, z + 0.5 - pz);

					if (d > 3.6) {
						continue;
					}

					double stump = Y + 1.2 + Noise.hash(x, 3, z, 852) * 1.4 - d * 0.4;
					double hang = Y + 8.0 + Noise.hash(x, 4, z, 852) * 2.0 + Math.max(0.0, 1.5 - d) * -1.2;

					for (int y = Y; y < Y + 12; y++) {
						if (y > stump && y < hang && Rock.solid(c, x, y, z)) {
							c.air(x, y, z);
						}
					}
				}
			}

			// (Rubble that one can step over; nothing that catches a foot.)
			double a = Math.toRadians(i * 60 + 30 + 40);
			c.prop("rubble_big", px + Math.sin(a) * 2.4, Y, pz + Math.cos(a) * 2.4, i * 70);
			c.prop("rubble", px - Math.sin(a) * 2.0, Y, pz - Math.cos(a) * 2.2, i * 50);
		});
		double a = Math.toRadians(i * 60 + 30);
		c.mark("ruin.pillar." + (i + 1), X + Math.sin(a) * (RING - 3.2), Y, Z + Math.cos(a) * (RING - 3.2), (float) -(i * 60 + 30));
	}

	private static void things(Canvas c) {
		// Her eggs, in a niche in the north east.
		Rock.carve(c, 758, Y - 1, 362, 772, Y + 7, 374, (x, y, z) -> Math.max(Math.hypot(Math.hypot(x - 764.0, z - 368.0), (y - Y) * 1.2) - 4.4 + Rock.rough(x, y, z) * 0.6, Y - y));

		for (int x = 759; x <= 769; x++) {
			for (int z = 363; z <= 373; z++) {
				if (c.isAir(x, Y, z) && !c.isAir(x, Y - 1, z) && Math.hypot(x - 764.0, z - 368.0) < 4.6) {
					c.set(x, Y - 1, z, OsmaraBlocks.SHELL_GRIT);
				}
			}
		}

		c.prop("eggs", 764.6, Y, 367.4, 0, 3);
		c.prop("eggs", 762.4, Y, 365.8, 100, 1);
		c.prop("eggs", 766.2, Y, 369.6, 200, 2);
		c.prop("polyps", 766.8, Y, 366.4, 0, 6);
		Rock.glow(c, 764, Y + 2, 368, 12);
		c.mark("ruin.eggs", 761.0, Y, 370.6, -140);
		// Bones, shells; nothing in the middle.
		c.prop("crab_moult", 741.6, Y, 370.6, 30, 0);
		c.prop("crab_moult", 763.6, Y, 387.6, 140, 1);
		c.prop("bones", 742.4, Y, 386.4, 60);
		c.prop("bone_rib", 745.0, Y, 389.6, 20);
		c.prop("shells", 759.8, Y, 390.4, 0);
		c.prop("crystal", 739.9, Y, 379.9, 0, 1);
		c.prop("polyps_wall", 752.0, Y + 6, 393.4, 180, 1);

		for (int i = 0; i < 8; i++) {
			double a = Math.toRadians(i * 45);
			Rock.glow(c, X + Math.sin(a) * 11.5, Y + 3 + i % 2 * 3, Z + Math.cos(a) * 11.5, 13);
		}

		for (int i = 0; i < 4; i++) {
			double a = Math.toRadians(i * 90 + 20);
			Rock.glow(c, X + Math.sin(a) * 5, Y + 11, Z + Math.cos(a) * 5, 12);
			Rock.glow(c, X + Math.sin(a) * 4, Y + 3, Z + Math.cos(a) * 4, 13);
			Rock.glow(c, X + Math.sin(a) * 9.5, Y + 6, Z + Math.cos(a) * 9.5, 13);
		}

		for (int i = 0; i < 10; i++) {
			double a = i * 0.63 + 0.3;
			double r = 6 + i % 4 * 2;
			double px = X + Math.sin(a) * r;
			double pz = Z + Math.cos(a) * r;
			int y = Y + 5;

			while (y < 44 && c.isAir((int) px, y, (int) pz)) {
				y++;
			}

			if (y < 43 && y > Y + 8) {
				c.prop(i % 4 == 0 ? "kelp_hang" : "stalactite", px, y - 0.03, pz, i * 77, i);
			}
		}

		c.prop("motes", 754, Y + 4, 377, 0, 2);
		c.mark("ruin.arena", X, Y, Z, 0);
		c.mark("ruin.arena.in", 752.5, Y, 367.0, 0);
		c.mark("ruin.arena.out", 740.5, Y, 376.5, 90);
	}

	private static void ways(Canvas c) {
		// West and up to the balcony.
		Rock.passage(c, 2.1, 4.6, 0.5, 743.0, Y, 377.0, 740.6, Y, 374.5, 741.6, 25, 363.0, 741.4, 29, 353.6, 737.0, 29, 352.4, 730.0, 29, 352.4);
		Rock.glow(c, 741, 27, 363, 10);
		Rock.glow(c, 741, 31, 354, 10);
		c.prop("polyps_wall", 743.4, 30.0, 358.6, 90, 3);
		c.prop("polyps", 739.8, Y, 372.6, 0, 9);
		c.mark("ruin.climb", 741.4, 29, 354.6, 90);
		// South: the crab's tunnel, seven wide, to the open canyon.
		Rock.passage(c, 3.3, 5.4, 0.9, 752.0, Y, 390.0, 749.0, Y, 401.0, 738.0, Y, 415.0, 724.0, 19.5, 429.0, 712.0, 19, 437.0, 702.0, 19, 441.0, 694.0, 20, 442.0);

		for (double[] g : new double[][] {{750, 400}, {743, 409}, {733, 420}, {722, 430}, {711, 438}}) {
			Rock.glow(c, g[0], Y + 2, g[1], 8);
		}

		c.prop("polyps", 751.6, Y, 399.6, 0, 3);
		c.prop("polyps_wall", 735.0, Y + 1.6, 414.4, -45, 5);
		c.prop("crab_moult", 737.4, Y, 418.4, 20, 2);
		c.prop("bones", 727.6, Y, 427.6, 20);
		c.mark("ruin.tunnel", 749.6, Y, 399.0, 0);
		c.mark("ruin.tunnel.out", 692.5, c.ground(692.5, 442.5, 28), 442.5, 90);
		// Its end lies under fallen rock until something opens it from within.
		boulders(c, 703, 707, 434, 446, 18, 8);
		c.overlay("ruin.tunnel.open", () -> c.fill(700, 19, 432, 710, 26, 448, (x, y, z) -> {
			double t = Math.clamp((x + 0.5 - 712.0) / -10.0, 0.0, 1.0);
			double off = Math.abs(z + 0.5 - (437.0 + 4.0 * t));
			return off < 3.0 - Math.max(0, y - 21) * 0.5 && Rock.solid(c, x, y, z) ? Blocks.AIR.defaultBlockState() : null;
		}));
		// While they fight nobody leaves: rocks before every way.
		c.overlay("ruin.arena.shut", () -> {
			heap(c, 750, 754, 362, 364, Y, 6);
			heap(c, 739, 742, 370, 373, Y, 6);
			heap(c, 747, 756, 395, 398, Y, 7);
		});
	}

	/** The way from the crab's cave to the Choir's balcony ends in a doorway in its wall (after the Choir is built). */
	static void door(Canvas c) {
		for (int x = 728; x <= 741; x++) {
			for (int z = 349; z <= 356; z++) {
				int m = Math.abs(z * 2 - 705) / 2;

				for (int y = 27; y <= 34; y++) {
					if (m <= 1 && y >= 29 && y < 33 - m / 2 || m == 1 && y == 29) {
						if (!c.isAir(x, y, z)) {
							c.air(x, y, z);
						}
					} else if (y == 28 && m <= 1) {
						c.set(x, y, z, OsmaraBlocks.CHOIR_FLOOR);
					} else if (x >= 731 && x <= 734 && m == 2 && y >= 29 && y < 33) {
						c.set(x, y, z, OsmaraBlocks.CHOIR_PILLAR);
					}
				}
			}
		}

		Rock.glow(c, 736, 31, 352, 11);
	}

	/** Fallen rock that closes a way. */
	private static void boulders(Canvas c, int x0, int x1, int z0, int z1, int y, int high) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int yy = y; yy < y + high; yy++) {
					if (c.open(x, yy, z)) {
						c.set(x, yy, z, Rock.stone(x, yy, z));
					}
				}
			}
		}
	}

	private static void heap(Canvas c, int x0, int x1, int z0, int z1, int y, int high) {
		for (int x = x0 - 2; x <= x1 + 2; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int yy = y; yy < y + high; yy++) {
					if (c.isAir(x, yy, z) && Noise.hash(x, yy, z, 853) > (yy - y) * 0.05F) {
						c.set(x, yy, z, Rock.stone(x, yy, z));
					}
				}
			}
		}

	}
}
