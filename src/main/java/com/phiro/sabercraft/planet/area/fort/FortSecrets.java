package com.phiro.sabercraft.planet.area.fort;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.fort.Works.Room;

/** Phase 34: places in the fort nobody has on his map: the customs' strongroom, a smuggler's shelf in the cave, the top of the ruined light. */
final class FortSecrets {
	private FortSecrets() {
	}

	static void build(Canvas c) {
		strongroom(c);
		shelf(c);
		crown(c);
	}

	/** Behind the vaults, a sheet of sailcloth hangs before its door. */
	private static void strongroom(Canvas c) {
		c.fill(403, 98, 97, 409, 103, 103, Works.old(301, 99));
		Works.hollow(c, 404, 99, 98, 408, 101, 102, Canvas.worn(302, 0.2F, OsmaraBlocks.TILES_SEA, OsmaraBlocks.TILES_FLOOR), null);
		c.clear(402, 99, 99, 403, 100, 99);
		c.fill(402, 98, 99, 403, 98, 99, OsmaraBlocks.QUAY_BLOCK);
		c.prop("curtain", 401.5, 99.0, 99.5, 90, 2);
		Works.vault(c, 404, 102, 98, 408, 102, Direction.Axis.X, OsmaraBlocks.MASONRY, null, 1);
		Room room = new Room(c, 404, 99, 98, 408, 102);
		room.e("fort_evidence", 101.0, 0, 5).n("chest", 407.6, 0, 1).in("chest", 406.3, 0, 98.7, 12, 2).in("fort_balance", 404.8, 0, 102.1, 30, 0).s("bookcase", 406.6, 0, 2).lamp("candles", 407.4, 0.0, 100.4, 0, 0);
		room.in("rug_round", 405.8, 0, 100.4, 0, 1).in("table_low", 405.7, 0, 100.5, 15, 1).in("books_stack", 405.6, 0.42, 100.5, 30, 2);
	}

	/** In the cave's western wall, too high to climb. */
	private static void shelf(Canvas c) {
		c.fill(410, 90, 124, 415, 94, 129, Works.rock(305));
		c.clear(412, 91, 125, 417, 92, 127);
		c.clear(413, 93, 125, 416, 93, 127);
		c.fill(412, 90, 125, 415, 90, 127, OsmaraBlocks.SHELFSTONE_DARK);
		c.prop("bedroll", 412.7, 91, 126.0, 180, 1);
		c.prop("barrel_open", 412.6, 91, 127.4, 0, 0);
		c.prop("crate_open", 414.0, 91, 125.5, 0, 0);
		Building.lamp(c, "lantern", 413.2, 91, 127.5, 0, 0);
	}

	/** Up a ladder out of the captain's office to its lid; from there only with a leap to the highest stones. */
	private static void crown(Canvas c) {
		c.fill(427, 118, 116, 427, 123, 116, OsmaraBlocks.IMP_PANEL_DARK);
		Building.ladder(c, 428, 118, 116, Direction.EAST, 123);
		FortWalls.hatch(c, 428, 124, 116, Direction.EAST);

		for (int x = 438; x <= 440; x++) {
			for (int z = 114; z <= 116; z++) {
				double r = Math.hypot(x + 0.5 - FortTower.CX, z + 0.5 - FortTower.CZ);

				if (r > 6.2 && r < 8.6) {
					c.fill(x, 124, z, x, 126, z, Works.old(310, 0));
					c.set(x, 127, z, OsmaraBlocks.QUAY_BLOCK);
					c.clear(x, 128, z, x, 131, z);
				}
			}
		}

		c.set(440, 128, 116, Blocks.AIR);
		c.prop("wind_sock", 440.2, 128, 114.6, 0, 1);
		c.prop("antenna", 430.0, 124, 109.0, 0, 1);
		c.prop("dish", 435.2, 124, 108.4, 200, 0);
		c.prop("air_unit", 429.4, 124, 114.0, 60, 2);
	}
}
