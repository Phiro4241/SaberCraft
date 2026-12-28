package com.phiro.sabercraft.planet.area.trench;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the salt railway's bridge over the southern Trench: a cut through the rim, forty blocks of deck on pillars, then a
 * broken end with a wagon hanging over it; its fallen half on the ground, its stump on the other side. Beside it a stair in the
 * rock that leads down to the canyon (past the freighter, see {@link Wrecks}), and the old salt mine that leads from the lift's
 * foot to the southern canyon, round the Choir.
 */
final class Bridge {
	/** The feet on the deck; its middle line; its first and last cell in the west, its first in the east. */
	static final int DECK = 51;
	static final double Z = 475.5;
	private static final int WEST = 649;
	private static final int END = 691;
	private static final int EAST = 716;

	private static final Canvas.Paint PLANKS = Canvas.mix(63, OsmaraBlocks.DRIFTWOOD);
	private static final BlockState IRON = OsmaraBlocks.HULL_RUST.state();
	private static final BlockState LOG = Blocks.WARPED_STEM.defaultBlockState();

	private Bridge() {
	}

	static void build(Canvas c) {
		cut(c);
		deck(c);
		pillars(c);
		below(c);
		far(c);
		stair(c);
		mine(c);
	}

	private static void rails(Canvas c, double x, double y, int variant) {
		c.prop("track_4", x, y, Z, 0, variant);
	}

	/** The line comes out of the west, through a cut in the last rise. */
	private static void cut(Canvas c) {
		Rock.carve(c, 624, DECK, 464, WEST + 6, 62, 487, (x, y, z) -> Math.abs(z - Z) - 4.8 - (y - DECK) * 0.45 - Rock.rough(x, y, z) * 0.9);

		for (int x = 612; x <= WEST; x++) {
			for (int z = 472; z <= 478; z++) {
				int top = c.top(x, z, 60);

				if (x >= 629 || top < DECK - 1) {
					int feet = x >= 624 ? DECK : top + 1;
					c.down(x, feet - 1, z, (px, py, pz) -> OsmaraBlocks.SEAFLOOR.state());
					c.set(x, feet - 1, z, Noise.hash(x, 1, z, 861) < 0.6F ? OsmaraBlocks.COBBLES.state() : OsmaraBlocks.RIPPLE_SAND.state());

					if (c.get(x, feet, z).is(Blocks.SNOW)) {
						c.air(x, feet, z);
					}
				}
			}
		}

		for (int x = 606; x <= 646; x += 4) {
			rails(c, x, c.ground(x, Z, 60) - (x < 624 ? 0.12 : 0.04), x == 618 || x == 610 ? 2 + x % 5 * 4 : 0);
		}

		// Two gate posts where the deck begins, a chain between them that nobody hangs up any more; a lamp still burns.
		for (int side = -1; side <= 1; side += 2) {
			int z = side < 0 ? 469 : 481;
			c.down(WEST, DECK + 3, z, (x, y, zz) -> OsmaraBlocks.MASONRY.full());
			c.down(WEST + 1, DECK + 3, z, (x, y, zz) -> OsmaraBlocks.MASONRY.full());
			c.set(WEST, DECK + 4, z, OsmaraBlocks.MASONRY.slab());
			c.set(WEST + 1, DECK + 4, z, OsmaraBlocks.MASONRY.slab());
		}

		Building.lamp(c, "lamp_crook", WEST - 1.5, c.ground(WEST - 1.5, 470.2, 60), 470.2, 0);
		c.prop("chain_pile", WEST + 0.5, DECK, 471.6, 0);
		c.prop("sign_post", WEST - 3.0, c.ground(WEST - 3.0, 481.0, 60), 481.0, 90, 2);
		c.prop("tarp_heap", 640.0, c.ground(640.0, 479.4, 60), 479.4, 20);
		c.prop("crate_stack", 637.6, c.ground(637.6, 479.6, 60), 479.6, 170);
		c.prop("handcart", 634.4, c.ground(634.4, 471.6, 60), 471.6, 40);
	}

	private static void deck(Canvas c) {
		for (int x = WEST; x <= END + 1; x++) {
			for (int z = 471; z <= 479; z++) {
				int m = Math.abs(z - 475);
				// (On the south side the planks break off in one line: room for two to sit there.)
				double end = z == 477 || z == 478 ? END - 3 : END - Noise.hash(1, 7, z, 862) * 3.5 - (m >= 3 ? 1.2 : 0);

				if (x > end) {
					continue;
				}

				// (Holes only beside the rails.)
				if (x > 660 && m == 3 && Noise.hash(x / 2, 2, z, 863) < 0.10F) {
					continue;
				}

				int sag = x > END - 2 ? 1 : 0;
				boolean half = x == END - 2;

				for (int y = DECK; y < DECK + 5; y++) {
					if (!c.isAir(x, y, z)) {
						c.air(x, y, z);
					}
				}

				c.set(x, DECK - 1 - sag, z, half ? OsmaraBlocks.DRIFTWOOD.slab() : m == 4 ? IRON : PLANKS.at(x, 50, z));

				if (m == 2 || x % 4 == 0 && m < 4) {
					c.set(x, DECK - 2 - sag, z, IRON);
				}
			}
		}

		for (int x = WEST + 2; x <= END - 4; x += 4) {
			rails(c, x, DECK, x > END - 8 ? 1 : x % 12 == 0 ? 2 : 0);
		}

		for (int i = 0; i < 5; i++) {
			double x = WEST + 5.5 + i * 8;
			boolean torn = i == 4;
			c.prop("truss_8", torn ? x - 1 : x, DECK - 0.4, 471.4, 0, torn ? 1 : 0);

			if (i != 2) {
				c.prop("truss_8", torn ? x - 2 : x, DECK - 0.4, 479.6, 0, torn ? 1 : 0);
			} else {
				Building.railing(c, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 0.3, new int[] {(int) x - 4, DECK, 479}, new int[] {(int) x + 3, DECK, 479});
			}
		}

		c.prop("salt_wagon", 664.5, DECK + 0.05, Z, 0, 0);
		c.prop("salt_wagon_hung", END - 0.8, DECK - 0.6, Z + 0.2, 0, 1);
		c.prop("crate_wood", 660.4, DECK, 478.0, 20);
		c.prop("sacks", 667.4, DECK, 473.0, 80);
		c.mark("trench.bridge.west", WEST + 3.5, DECK, Z - 1.9, -90);
		c.mark("trench.bridge.mid", 672.5, DECK, Z - 1.9, -90);
		c.mark("trench.bridge.east", END - 5.0, DECK, Z - 1.9, -90);
	}

	/** A pillar of masonry, wider towards its foot. */
	private static void pillar(Canvas c, double x, double half, int foot, int top, double broken) {
		for (int px = (int) x - 6; px <= x + 6; px++) {
			for (int pz = 466; pz <= 484; pz++) {
				double dx = Math.abs(px + 0.5 - x);
				double dz = Math.abs(pz + 0.5 - Z);

				for (int y = foot; y < top; y++) {
					double grow = (top - y) * 0.055;
					double cut = broken <= 0 ? 99 : broken + Noise.hash(px, 3, pz, 864) * 2.0 + (pz + 0.5 - Z) * 0.5;

					if (dx < half + grow && dz < half + 2.2 + grow && y < cut && c.open(px, y, pz)) {
						boolean band = (top - y) % 7 == 0;
						c.set(px, y, pz, band ? OsmaraBlocks.QUAY_BLOCK.state() : Noise.hash(px, y, pz, 865) < 0.08F ? OsmaraBlocks.BARNACLE_STONE.state() : OsmaraBlocks.MASONRY.full());
					}
				}
			}
		}
	}

	private static void pillars(Canvas c) {
		pillar(c, 656.0, 0.9, 38, DECK - 2, 0);
		pillar(c, 667.5, 1.2, 28, DECK - 2, 0);
		// The great one in the canyon: masonry, on it an iron tower.
		pillar(c, 683.5, 2.0, 14, 37, 0);

		for (int side = -1; side <= 1; side += 2) {
			c.prop("trestle_8", 683.5, 37, Z + side * 1.9, 0, 0);
			c.prop("trestle_8", 683.5, 41, Z + side * 1.9, 0, side < 0 ? 1 : 0);
		}

		// The other one broke.
		pillar(c, 704.5, 2.0, 14, 37, 31);
		c.prop("trestle_8", 704.0, 28.0, Z - 2.2, 25, 1);
	}

	/** What fell. */
	private static void below(Canvas c) {
		double[][] parts = {{697.0, 471.0, 12, 0}, {695.5, 479.0, -20, 1}, {700.5, 482.0, 60, 0}, {691.0, 467.5, 100, 1}};

		for (double[] p : parts) {
			c.prop("truss_fallen", p[0], c.ground(p[0], p[1], 30), p[1], (float) p[2], (int) p[3]);
		}

		c.prop("salt_wagon", 698.5, c.ground(698.5, 476.0, 28) - 0.35, 476.0, 70, 2);
		c.prop("salt_heap", 699.6, c.ground(699.6, 479.7, 28), 479.7, 0);
		c.prop("track_4", 694.0, c.ground(694.0, 474.5, 28) - 0.05, 474.5, 40, 1);
		c.prop("rubble_big", 706.8, c.ground(706.8, 470.6, 28), 470.6, 0);
		c.prop("rubble_big", 702.0, c.ground(702.0, 470.0, 28), 470.0, 80);

		for (int i = 0; i < 46; i++) {
			int x = 690 + (int) (Noise.hash(i, 1, 0, 866) * 20);
			int z = 463 + (int) (Noise.hash(i, 2, 0, 866) * 25);
			int y = c.top(x, z, 28) + 1;
			float kind = Noise.hash(i, 3, 0, 866);

			if (c.get(x, y - 1, z).is(Blocks.BARRIER) || !c.get(x, y - 1, z).isFaceSturdy(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO, net.minecraft.core.Direction.UP)) {
				// (Nothing lies on half a block or on the wagon.)
				continue;
			}

			c.set(x, y, z, kind < 0.35F ? IRON : kind < 0.7F ? OsmaraBlocks.MASONRY.full() : kind < 0.85F ? OsmaraBlocks.MASONRY.slab() : OsmaraBlocks.DRIFTWOOD.slab());
		}

		Rock.glow(c, 690, 24, 474, 7);
		Rock.glow(c, 700, 24, 469, 7);
	}

	/** The stump on the other side, and the end of the line. */
	private static void far(Canvas c) {
		for (int x = EAST; x <= 734; x++) {
			for (int z = 471; z <= 479; z++) {
				int m = Math.abs(z - 475);

				if (x < EAST + Noise.hash(3, 7, z, 867) * 4.0 || x > 727 && !c.open(x, DECK - 1, z)) {
					continue;
				}

				c.set(x, DECK - 1, z, m == 4 ? IRON : PLANKS.at(x, 50, z));

				if (m == 2 || x % 4 == 0 && m < 4) {
					c.set(x, DECK - 2, z, IRON);
				}
			}
		}

		pillar(c, 722.5, 1.2, 34, DECK - 2, 0);
		pillar(c, 730.5, 0.9, 40, DECK - 2, 0);

		for (int x = 722; x <= 746; x += 4) {
			rails(c, x, x < 734 ? DECK : c.ground(x, Z, 60) - 0.06, x == 742 ? 2 : 0);
		}

		c.prop("truss_8", 726.0, DECK - 0.4, 471.4, 0, 0);
		c.prop("truss_8", 729.0, DECK - 0.4, 479.6, 180, 1);
		c.prop("salt_wagon", 740.5, c.ground(740.5, Z, 60), Z, 0, 2);
		c.prop("cairn", 743.4, c.ground(743.4, 470.4, 60), 470.4, 0);
		c.prop("bench_wood", 735.4, c.ground(735.4, 480.4, 60), 480.4, 100);
		c.mark("trench.bridge.far", 732.5, c.ground(732.5, Z - 1.9, 60), Z - 1.9, 90);
	}

	/** Down in the rock beside the bridge: from the rim to a window over the canyon, then along the wall to the ground. */
	private static void stair(Canvas c) {
		double top = 47;
		Rock.passage(c, 1.6, 3.2, 0.35, 657.0, top, 485.5, 661.0, 39.5, 500.0, 667.5, 35.5, 507.0, 675.5, 33, 500.5, 682.0, 33, 495.5);
		Rock.carve(c, 652, 46, 480, 661, 54, 490, (x, y, z) -> Math.max(Math.hypot((x - 656.5) * 0.9, z - 484.5) - 3.0 - (y - 47) * 0.4, 47 - y));
		Canvas.Paint on = (x, y, z) -> Noise.hash(x, y, z, 868) < 0.3F ? OsmaraBlocks.QUAY_BLOCK.state() : null;
		Rock.ledge(c, 1.7, 4, 4.0, on, OsmaraBlocks.QUAY.slab(), 681.0, 33, 496.5, 680.0, 27, 484.5, 680.6, 21, 471.5);

		// Pit props in the rock, a hand rope outside.
		double[][] frames = {{658.6, 44, 491.5, 0}, {662.6, 38, 502.0, 45}, {671.0, 34, 504.4, 45}};

		for (double[] f : frames) {
			frame(c, f[0], (int) f[1], f[2]);
		}

		Building.lamp(c, "lantern_hung", 660.4, 42.4, 497.6, 0);
		Building.lamp(c, "lantern_hung", 669.6, 37.6, 505.4, 0);
		Building.span(c, "span_rope", 682.3, 34.0, 493.5, 681.6, 28.4, 484.5, 1);
		Building.span(c, "span_rope", 681.6, 28.4, 484.5, 682.4, 22.6, 473.5, 1);
		c.mark("trench.bridge.stair", 657.0, c.ground(657.0, 484.5, 52), 484.5, 0);
		c.mark("trench.bridge.foot", 683.5, c.ground(683.5, 469.5, 28), 469.5, -90);
	}

	/** Two posts and a beam, across a passage. */
	private static void frame(Canvas c, double x, int feet, double z) {
		int ix = (int) x;
		int iz = (int) z;

		for (int side = -1; side <= 1; side += 2) {
			for (int y = feet - 1; y < feet + 3; y++) {
				if (c.isAir(ix + side * 2, y, iz)) {
					c.set(ix + side * 2, y, iz, LOG);
				}
			}
		}

		for (int dx = -2; dx <= 2; dx++) {
			if (c.isAir(ix + dx, feet + 3, iz)) {
				c.set(ix + dx, feet + 3, iz, OsmaraBlocks.DRIFTWOOD.topSlab());
			}
		}
	}

	// --- The mine ------------------------------------------------------------------------------------------------

	private static final double MX = 629.5;
	private static final double MZ = 360.5;

	private static void mine(Canvas c) {
		int y = Descent.FOOT;
		Rock.passage(c, 1.8, 3.4, 0.35, 648.0, y, 314.5, 642.0, y, 317.0, 634.0, y, 326.0, 630.0, y, 342.0, 629.5, y, 356.0);
		Rock.passage(c, 1.8, 3.4, 0.35, 629.5, y, 365.0, 631.0, y, 384.0, 638.0, 20, 404.0, 650.0, 20, 420.0, 663.5, 20, 430.5);

		// The hall of salt.
		for (int x = 614; x <= 645; x++) {
			for (int z = 345; z <= 376; z++) {
				for (int py = y - 3; py <= y + 13; py++) {
					double d = Math.hypot(Math.hypot((x + 0.5 - MX) / 1.0, (z + 0.5 - MZ) / 1.15), (py - y) * 1.05) - 8.6 + Rock.rough(x, py, z) * 0.9;

					if (d < 0 && py >= y) {
						if (!c.isAir(x, py, z)) {
							c.air(x, py, z);
						}
					} else if (d < 2.2 && !c.open(x, py, z)) {
						float r = Noise.hash(x, py, z, 871);
						c.set(x, py, z, r < 0.22F ? OsmaraBlocks.SALT_CRACKED : r < 0.36F ? OsmaraBlocks.SALT_DIRTY : OsmaraBlocks.SALT);
					}
				}
			}
		}

		// Two pillars the miners left; benches cut into the salt.
		for (double[] p : new double[][] {{625.5, 357.0}, {633.0, 364.5}}) {
			for (int py = y; py < y + 10; py++) {
				double r = 1.0 + Math.pow(Math.abs(py - y - 3.5) / 3.5, 2.0) * 0.5;
				int level = py;
				c.disc(p[0], py, p[1], r, (px, yy, pz) -> c.isAir(px, level, pz) ? OsmaraBlocks.SALT.state() : null);
			}
		}

		for (int z : new int[] {322, 334, 372, 392}) {
			double x = z == 322 ? 638 : z == 334 ? 632.4 : z == 372 ? 630.2 : 633.6;
			frame(c, x, y, z);
		}

		for (double z = 367; z <= 379; z += 4) {
			c.prop("track_4", 630.0 + (z - 367) * 0.07, y, z, 86, z > 374 ? 2 : 0);
		}

		c.prop("salt_wagon", 629.8, y + 0.02, 369.0, 86, 0);
		c.prop("track_4", 632.2, y, 330.4, 70, 1);
		c.prop("salt_heap", 624.4, y, 363.0, 0);
		c.prop("salt_heap", 634.6, y, 356.6, 60);
		c.prop("sacks", 635.0, y, 360.8, -90);
		c.prop("tool_rack", 622.8, y, 359.6, -90);
		c.prop("workbench", 627.0, y, 353.8, 0);
		c.prop("stool", 627.6, y, 355.2, 30);
		c.prop("crystal", 622.6, y, 366.0, 0, 2);
		c.prop("crystal_big", 635.8, y, 366.8, 120, 3);
		Building.lamp(c, "lantern_hung", 631.0, y + 4.4, 358.0, 0);
		Building.lamp(c, "lantern", 626.4, y + 1.0, 353.7, 0);
		Rock.glow(c, 627, y + 6, 361, 8);
		Building.lamp(c, "lantern_hung", 636.6, y + 2.6, 322.8, 0);
		Building.lamp(c, "lantern_hung", 634.4, y + 2.6, 394.4, 0);
		Rock.glow(c, 630, y + 2, 346, 6);
		Rock.glow(c, 645, 22, 413, 6);
		Rock.glow(c, 656, 22, 425, 7);
		c.prop("polyps", 641.6, 20, 408.4, 0, 3);
		c.prop("polyps_wall", 657.0, 21.4, 424.0, 0, 2);
		c.mark("trench.mine", 629.5, y, 352.5, 0);
		c.mark("trench.mine.south", 661.5, c.ground(661.5, 429.0, 24), 429.0, -60);
		c.zone("in.mine", 616, y - 2, 316, 646, y + 11, 424, true);
	}
}
