package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: the wooden stairs down the bird cliff: flights that turn before the rock, on posts, a railing on the outside. */
final class BirdStairs {
	static final int TOP = 125;
	private static final int NORTH = 22;
	private static final int SOUTH = 35;

	private BirdStairs() {
	}

	static void build(Ground g) {
		Canvas c = g.c;
		BlockState post = Blocks.CRIMSON_STEM.defaultBlockState();
		BlockState rail = OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState();
		int x = 401;
		int y = TOP;
		// From the shelf's edge a short bridge.
		int from = 394;

		while (from < 400 && g.feet(from + 1, NORTH) > TOP - 1.5) {
			from++;
		}

		c.clear(from - 1, TOP, NORTH - 1, x + 1, TOP + 3, NORTH + 1);
		c.fill(from - 1, TOP - 1, NORTH - 1, x + 1, TOP - 1, NORTH, OsmaraBlocks.DRIFTWOOD.full());
		Building.railing(c, rail, 0.0, new int[] {from, TOP, NORTH - 2}, new int[] {x + 2, TOP, NORTH - 2});
		c.fill(from, TOP - 1, NORTH - 2, x + 2, TOP - 1, NORTH - 2, OsmaraBlocks.DRIFTWOOD.full());
		int leg = 0;

		while (true) {
			boolean south = leg % 2 == 0;
			int ground = Math.min(g.top(x, south ? SOUTH : NORTH), g.top(x + 1, south ? SOUTH : NORTH)) + 1;
			int steps = Math.min(SOUTH - NORTH - 3, y - Math.max(ground, 67));

			for (int i = 0; i <= SOUTH - NORTH; i++) {
				int z = south ? NORTH + i : SOUTH - i;
				int step = Math.clamp(i - 1, 0, steps);
				int feet = y - step;
				boolean stair = i >= 2 && i - 1 <= steps;

				for (int xx = x; xx <= x + 1; xx++) {
					// (Also of the rail of the flight above, for whoever comes up under it: the whole of it.)
					c.clear(xx, feet, z, xx, !stair ? feet + 2 : c.isAir(xx, feet + 3, z) ? feet + 3 : feet + 4, z);

					if (stair) {
						c.set(xx, feet, z, OsmaraBlocks.DRIFTWOOD.stairs(south ? Direction.NORTH : Direction.SOUTH));
						c.set(xx, feet - 1, z, OsmaraBlocks.DRIFTWOOD.stairs(south ? Direction.SOUTH : Direction.NORTH, true));
					} else {
						c.set(xx, feet - 1, z, OsmaraBlocks.DRIFTWOOD.full());
					}
				}

				// The rail on the outside, one cell further out; none where the next flight goes on.
				boolean turn = i > SOUTH - NORTH - 2;

				if (!turn && g.random(x, z + feet, 941) > 0.04) {
					c.set(x + 2, feet, z, rail);
					c.set(x + 2, feet - 1, z, OsmaraBlocks.DRIFTWOOD.topSlab());
				}
			}

			y -= steps;
			int end = south ? SOUTH : NORTH;

			// The landing reaches over to the next flight.
			if (y <= 67 || leg > 7) {
				break;
			}

			for (int k = 0; k < 2; k++) {
				int z = south ? end - k : end + k;
				c.clear(x, y, z, x + 3, y + 2, z);
				c.fill(x, y - 1, z, x + 3, y - 1, z, OsmaraBlocks.DRIFTWOOD.full());
			}

			c.fill(x, y, south ? end + 1 : end - 1, x + 3, y, south ? end + 1 : end - 1, rail);
			c.fill(x, y - 1, south ? end + 1 : end - 1, x + 3, y - 1, south ? end + 1 : end - 1, OsmaraBlocks.DRIFTWOOD.full());

			// Posts under the landing, down to the rock.
			for (int px : new int[] {x, x + 3}) {
				int pz = south ? end + 1 : end - 1;

				for (int yy = y - 2; yy > 50 && c.open(px, yy, pz); yy--) {
					c.set(px, yy, pz, post);
				}
			}

			if (leg % 2 == 0) {
				c.prop("w_birdhouse", x + 3.5, y, south ? end + 0.6 : end + 0.4, 180, leg + 3);
			}

			x += 2;
			leg++;
		}

		// (Bits of the rails whose board the next flight took away.)
		Building.crumbs(c, 392, 60, NORTH - 3, x + 4, TOP + 2, SOUTH + 2, 3);
		Building.join(c, 392, 60, NORTH - 3, x + 4, TOP + 2, SOUTH + 2);
		g.again(392, NORTH - 3, x + 4, SOUTH + 2);
		g.takeBox(392, NORTH - 3, x + 4, SOUTH + 2, 2);
	}
}
