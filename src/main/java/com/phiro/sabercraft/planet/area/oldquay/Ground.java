package com.phiro.sabercraft.planet.area.oldquay;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Street;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the ground of the Old Quay: the terrace on which it stands, its walls down to the dry basin, the streets,
 * the gate, the pier the ships left from, the water stairs; and the salt that has come over all of it since.
 */
final class Ground {
	/** Where the feet are on the quay. */
	static final int F = 84;
	private static final Noise SOIL = new Noise(3401L);
	static final Paint WALL = (x, y, z) -> {
		float r = Noise.hash(x, y, z, 601);
		return y < 79 - (int) (SOIL.at(x * 0.2, z * 0.2) * 3) ? r < 0.7F ? OsmaraBlocks.BARNACLE_STONE.state() : OsmaraBlocks.QUAY_BLOCK.state()
				: r < 0.62F ? OsmaraBlocks.QUAY_BLOCK.state() : r < 0.86F ? OsmaraBlocks.QUAY.full() : r < 0.95F ? Blocks.CRACKED_NETHER_BRICKS.defaultBlockState() : OsmaraBlocks.SHELFSTONE_DARK.state();
	};
	static final Paint OLD_WALL = Canvas.worn(3402, 0.28F, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE, Blocks.END_STONE, OsmaraBlocks.BARNACLE_STONE);

	private Ground() {
	}

	/** The quay's plan: its edges towards the basin. */
	static boolean quay(int x, int z) {
		return z >= 322 && (z <= 366 && x <= 338 || z <= 378 && x <= 330) && x >= 274;
	}

	static boolean pier(int x, int z) {
		return x >= 339 && x <= 357 && z >= 357 && z <= 368;
	}

	static void build(Canvas c) {
		terrace(c);
		pier(c);
		streets(c);
		waterStairs(c);
		jetty(c);
		gate(c);
	}

	private static void terrace(Canvas c) {
		for (int x = 272; x <= 338; x++) {
			for (int z = 322; z <= 378; z++) {
				int land = c.land(x, z);
				boolean edge = !quay(x + 1, z) && !pier(x + 1, z) || !quay(x, z + 1);

				if (!quay(x, z) || land > 87 || z < 326 && land > 85 || z > 370 && land > 85 && x < 300) {
					continue;
				}

				if (z < 325 && Math.abs(x - 287) < 4) {
					continue;
				}

				// (Where the land rises beyond, a hem of one or two blocks stays.)
				int feet = land >= 86 && z > 330 ? F + 1 : F;

				for (int y = feet; y <= Math.max(land + 2, feet + 3); y++) {
					c.air(x, y, z);
				}

				c.set(x, feet - 1, z, soil(x, z));

				for (int y = feet - 2; y > 1 && (c.open(x, y, z) || y > feet - 4); y--) {
					c.set(x, y, z, land < 80 || edge ? WALL.at(x, y, z) : OsmaraBlocks.SHELFSTONE.state());
				}

				if (edge && land < 200 && (x >= 312 || z < 370)) {
					boolean drop = c.land(x + 1, z) < 81 && !quay(x + 1, z) || c.land(x, z + 1) < 81 && !quay(x, z + 1);

					if (drop) {
						c.set(x, F - 1, z, OsmaraBlocks.QUAY.full());

						for (int y = F - 2; y > 55; y--) {
							boolean open = !quay(x + 1, z) && c.open(x + 1, y, z) || !quay(x, z + 1) && c.open(x, y, z + 1);

							if (open) {
								c.set(x, y, z, WALL.at(x, y, z));
							}
						}
					}
				}
			}
		}
	}

	/** Large patches that run into each other, only here and there a stray stone. */
	private static BlockState soil(int x, int z) {
		double n = SOIL.fbm(x, z, 13.0, 3) + (Noise.hash(x, 5, z, 602) - 0.5) * 0.12;
		float r = Noise.hash(x, 7, z, 602);
		return n > 0.3 ? r < 0.85F ? OsmaraBlocks.SALT_DIRTY.state() : OsmaraBlocks.SALT_CRACKED.state()
				: n > 0.02 ? r < 0.93F ? OsmaraBlocks.SHELL_GRIT.state() : OsmaraBlocks.COBBLES.state()
				: n > -0.24 ? r < 0.95F ? OsmaraBlocks.SALT_TURF.state() : OsmaraBlocks.SHELL_GRIT.state() : OsmaraBlocks.HEATH.state();
	}

	/** The berth: a broad pier on arches, ships came down on it. */
	private static void pier(Canvas c) {
		Paint deck = Canvas.worn(3403, 0.25F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.DECK_PLATE, OsmaraBlocks.COBBLES, OsmaraBlocks.QUAY);

		for (int x = 339; x <= 357; x++) {
			for (int z = 357; z <= 368; z++) {
				boolean rim = x == 357 || z == 357 || z == 368;
				c.clear(x, F, z, x, F + 9, z);
				c.set(x, F - 1, z, rim ? OsmaraBlocks.QUAY.full() : deck.at(x, F - 1, z));
				c.set(x, F - 2, z, WALL.at(x, F - 2, z));

				// Four pillars in two rows, arches between.
				double px = Math.min(Math.abs(x - 342), Math.min(Math.abs(x - 349), Math.abs(x - 356)));
				double pz = Math.min(Math.abs(z - 359), Math.abs(z - 366));

				if (px <= 1 && pz <= 1) {
					c.down(x, F - 3, z, WALL);
				} else if (px <= 2 && pz <= 1 || pz <= 2 && px <= 1) {
					c.set(x, F - 3, z, WALL.at(x, F - 3, z));
				}
			}
		}

		// The rock north of it was cut away.
		for (int x = 336; x <= 357; x++) {
			for (int z = 354; z <= 356; z++) {
				int top = c.top(x, z, 110);

				if (top >= F && z == 356 && x >= 339) {
					c.fill(x, F, z, x, Math.min(top, F + 4), z, (a, y, b) -> Noise.hash(a, y, b, 603) < 0.5F ? OLD_WALL.at(a, y, b) : null);
				}
			}
		}
	}

	private static void streets(Canvas c) {
		Building.street(c, Street.HARBOUR, 4.4, 41, new double[] {287, 83.5, 322}, new double[] {287, F, 327}, new double[] {289.5, F, 334}, new double[] {296, F, 342}, new double[] {305, F, 347},
				new double[] {320, F, 351}, new double[] {338, F, 361});
		Building.street(c, Street.HARBOUR, 2.6, 42, new double[] {290, F, 336}, new double[] {287.5, F, 343}, new double[] {284, F, 351}, new double[] {281.5, F, 362});
		Building.street(c, Street.HARBOUR, 2.6, 43, new double[] {311, F, 350}, new double[] {313.5, F, 358}, new double[] {313, F, 366}, new double[] {323, F, 368}, new double[] {323, F, 377});
		Building.street(c, Street.HARBOUR, 2.2, 44, new double[] {311, F, 346}, new double[] {313, F, 340}, new double[] {312.5, F, 330});
	}

	/** Steps along the wall down to where the water was; salt has climbed half of them. */
	private static void waterStairs(Canvas c) {
		int foot = c.top(331, 392, 80) + 1;
		Building.stairs(c, OsmaraBlocks.QUAY, WALL, null, 2, new int[] {332, F, 370}, new int[] {332, F - 9, 380}, new int[] {332, F - 9, 382}, new int[] {332, Math.max(foot, F - 20), 393});
		c.fill(331, F - 1, 369, 333, F - 1, 371, OsmaraBlocks.QUAY.full());

		for (int x = 331; x <= 333; x++) {
			for (int z = 369; z <= 371; z++) {
				c.down(x, F - 2, z, WALL);
			}
		}

		c.clear(331, F, 368, 333, F + 3, 371);
	}

	/** A small jetty behind the garden, from which nothing but fog is to be seen now. */
	private static void jetty(Canvas c) {
		for (int z = 379; z <= 388; z++) {
			for (int x = 318; x <= 319; x++) {
				if (Noise.hash(x, 6, z, 604) < 0.1F && z > 381) {
					continue;
				}

				c.set(x, F - 1, z, OsmaraBlocks.DRIFTWOOD.topSlab());
			}

			if (z % 4 == 0) {
				for (int x : new int[] {317, 320}) {
					c.set(x, F, z, Blocks.CRIMSON_STEM);
					c.set(x, F - 1, z, Blocks.CRIMSON_STEM);
					c.down(x, F - 2, z, (a, y, b) -> Blocks.CRIMSON_STEM.defaultBlockState());
				}

				c.fill(318, F - 2, z, 319, F - 2, z, Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
			}
		}
	}

	/** Two piers, a wall that nobody mends, and between them the gate the town keeps shut. */
	private static void gate(Canvas c) {
		for (int x = 272; x <= 336; x++) {
			if (x >= 284 && x <= 289) {
				continue;
			}

			int top = c.top(x, 326, 120);

			if (top > F + 5) {
				continue;
			}

			int high = 4 - (int) (Noise.hash(x / 3, 1, 9, 605) * 1.6F);

			for (int y = top + 1; y < Math.max(top + 3, F + high); y++) {
				c.set(x, y, 326, OLD_WALL.at(x, y, 326));
			}

			if (Noise.hash(x, 2, 9, 606) < 0.5F) {
				c.set(x, Math.max(top + 3, F + high), 326, OsmaraBlocks.MASONRY.slab());
			}
		}

		for (int x : new int[] {282, 290}) {
			c.fill(x, F - 2, 325, x + 1, F + 4, 327, OLD_WALL);
			c.fill(x, F + 5, 325, x + 1, F + 5, 327, OsmaraBlocks.QUAY.full());
			c.set(x, F + 6, 326, OsmaraBlocks.QUAY.wall);
			c.set(x + 1, F + 6, 326, OsmaraBlocks.QUAY.wall);
		}

		c.fill(284, F, 325, 289, F + 4, 327, Blocks.AIR);
		c.fill(284, F - 1, 326, 289, F - 1, 326, OsmaraBlocks.QUAY.full());
		// (The leaves are five wide; a post on each side takes up the rest.)
		c.fill(284, F, 326, 284, F + 3, 326, OsmaraBlocks.QUAY.wall);
		c.prop("oq_gate", 287.5, F, 326.5, 180, 0);
		c.prop("oq_gate_gifts", 287.4, F, 325.2, 180, 0);
		c.overlay("oldquay.open", () -> {
			Changes.hide(c, 284, F, 326, 290, F + 3, 326, 0);
			c.prop("oq_gate_open", 287.5, F, 326.5, 180, 0);
		});
	}
}
