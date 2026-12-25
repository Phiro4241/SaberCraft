package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;

/** Phase 34: old stone steps cut into the ridge's western face; at the ledge half way up they stop. */
final class SkyStair {
	/** The feet's height on the ledge where they end. */
	static final int LEDGE = 112;

	private static final Canvas.Paint WALL = Make.patchy(951, 5.0, 0.3, OsmaraBlocks.MASONRY.full(), OsmaraBlocks.SHELFSTONE);

	private SkyStair() {
	}

	static void build(Ground g) {
		// Three flights along the face, cut into it: x moves in with the height.
		flight(g, 588, 66, 62, 588, 86, 40);
		flight(g, 590, 86, 38, 591, 100, 54);
		flight(g, 593, 100, 56, 593, LEDGE, 43);
		Canvas c = g.c;

		// The ledge itself; over it the first steps of a flight that is gone.
		for (int x = 591; x <= 595; x++) {
			for (int z = 37; z <= 44; z++) {
				c.clear(x, LEDGE, z, x, LEDGE + 4, z);
				c.down(x, LEDGE - 2, z, WALL);
				c.set(x, LEDGE - 1, z, (x + z) % 5 == 0 ? OsmaraBlocks.SHELFSTONE_BAND.state() : OsmaraBlocks.MASONRY.full());
			}
		}

		for (int i = 0; i < 4; i++) {
			c.set(593, LEDGE + i, 36 - i, OsmaraBlocks.MASONRY.stairs(Direction.NORTH));
			c.set(594, LEDGE + i, 36 - i, OsmaraBlocks.MASONRY.stairs(Direction.NORTH));
			c.down(593, LEDGE + i - 1, 36 - i, WALL);
			c.down(594, LEDGE + i - 1, 36 - i, WALL);
			c.clear(593, LEDGE + i + 1, 36 - i, 594, LEDGE + i + 4, 36 - i);
		}

		Building.railing(c, OsmaraBlocks.MASONRY.wall.defaultBlockState(), 0.2, new int[] {591, LEDGE, 37}, new int[] {591, LEDGE, 44});
		Building.join(c, 586, 64, 28, 596, LEDGE + 6, 64);
		g.again(585, 28, 596, 66);
		g.takeBox(584, 28, 596, 66, 2);
	}

	/** Steps two wide from one height to the other along z, a landing where there is length left. */
	private static void flight(Ground g, int xa, int ya, int za, int xb, int yb, int zb) {
		Canvas c = g.c;
		int n = Math.abs(zb - za);
		int dir = zb > za ? 1 : -1;
		int y = ya;

		for (int i = 0; i <= n; i++) {
			int z = za + dir * i;
			int x = xa + Math.round((xb - xa) * i / (float) n);
			int low = y;
			int next = ya + Math.round((yb - ya) * (float) i / n);
			boolean step = next > y;
			c.clear(x - 1, y, z, x + 2, y + 4, z);

			for (int xx = x - 1; xx <= x + 1; xx++) {
				if (step) {
					c.set(xx, y, z, g.random(xx, z + y, 951) < 0.12 ? OsmaraBlocks.MASONRY.slab() : OsmaraBlocks.MASONRY.stairs(dir > 0 ? Direction.SOUTH : Direction.NORTH));
				}

				c.down(xx, y - 1, z, (px, py, pz) -> py > low - 3 - (px + pz) % 3 ? WALL.at(px, py, pz) : Make.SHELF.at(px, py, pz));
			}

			if (!step && i % 6 == 0) {
				c.set(x - 1, y, z, OsmaraBlocks.MASONRY.wall.defaultBlockState());
			}

			y = next;
		}
	}
}
