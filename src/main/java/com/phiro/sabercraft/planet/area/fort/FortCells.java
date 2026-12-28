package com.phiro.sabercraft.planet.area.fort;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.fort.Works.Face;

/** Phase 34: below the yard: the customs' old vaults, a row of cells the Empire put into them, the round room under the light, drains and ducts. */
final class FortCells {
	static final int Y = 99;
	private static final Paint OLD = Works.old(81, 99);
	private static final Paint FLOOR = Canvas.worn(82, 0.3F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.COBBLES_WET, OsmaraBlocks.TILES_FLOOR);
	/** The cells' first cells (x) and the row (true: north). */
	static final int[] CELL_X = {404, 410, 416};

	private FortCells() {
	}

	static void build(Canvas c) {
		vaults(c);
		block(c);
		round(c);
		question(c);
		ducts(c);
		FortTower.cellStair(c);
	}

	/** A box of old wall round a room. */
	private static void room(Canvas c, int x0, int z0, int x1, int z1, Paint wall) {
		c.fill(x0 - 1, Y - 1, z0 - 1, x1 + 1, Y + 5, z1 + 1, (x, y, z) -> y == Y + 5 && c.get(x, y + 1, z).blocksMotion() && y >= 105 ? null : wall.at(x, y, z));
		Works.hollow(c, x0, Y, z0, x1, Y + 4, z1, FLOOR, null);
	}

	private static void vaults(Canvas c) {
		room(c, 391, 98, 401, 121, OLD);

		// Two rows of pillars, arches from one to the next.
		for (int z = 101; z <= 119; z += 6) {
			for (int x : new int[] {394, 398}) {
				Building.pillar(c, x, Y, z, 5, OsmaraBlocks.MASONRY, false);
				c.set(x, Y, z, OsmaraBlocks.QUAY_BLOCK);
				c.set(x - 1, Y + 4, z, OsmaraBlocks.MASONRY.stairs(Direction.EAST, true));
				c.set(x + 1, Y + 4, z, OsmaraBlocks.MASONRY.stairs(Direction.WEST, true));
				c.set(x, Y + 4, z - 1, OsmaraBlocks.MASONRY.stairs(Direction.SOUTH, true));
				c.set(x, Y + 4, z + 1, OsmaraBlocks.MASONRY.stairs(Direction.NORTH, true));
			}

			for (int x = 391; x <= 401; x++) {
				if (c.isAir(x, Y + 4, z)) {
					c.set(x, Y + 4, z, OsmaraBlocks.MASONRY.topSlab());
				}
			}
		}

		for (int x : new int[] {394, 398}) {
			for (int z = 98; z <= 121; z++) {
				if (c.isAir(x, Y + 4, z)) {
					c.set(x, Y + 4, z, OsmaraBlocks.MASONRY.topSlab());
				}
			}
		}

		// The end of the store's stair.
		c.clear(397, Y, 97, 398, Y + 3, 97);
		c.fill(397, Y - 1, 97, 398, Y - 1, 97, OsmaraBlocks.QUAY_BLOCK);

		// A cage of bars for what was taken from people.
		Works.bars(c, 391, Y, 107, 393, Y + 3, 107);
		Works.bars(c, 394, Y, 102, 394, Y + 3, 106);
		c.clear(394, Y, 104, 394, Y + 1, 104);
		Works.light(c, 392, Y + 3, 104, 12);
		Works.light(c, 396, Y + 3, 110, 11);
		Works.light(c, 396, Y + 3, 119, 9);
		Works.light(c, 397, Y + 3, 99, 10);
	}

	private static void block(Canvas c) {
		// The corridor: one side cased in steel, the other left as it was.
		room(c, 403, 110, 423, 114, OLD);
		c.fill(403, Y - 1, 110, 423, Y - 1, 114, FortWalls.METAL_FLOOR);
		c.fill(403, Y - 1, 112, 423, Y - 1, 112, OsmaraBlocks.GRATING);
		c.fill(402, Y, 109, 424, Y + 4, 109, Works.panels(83, false));
		c.fill(402, Y, 115, 424, Y + 4, 115, OLD);
		c.fill(402, Y + 4, 109, 424, Y + 4, 109, OsmaraBlocks.IMP_STRIP);
		c.clear(402, Y, 111, 402, Y + 2, 113);
		c.fill(402, Y + 3, 111, 402, Y + 3, 113, OsmaraBlocks.IMP_HAZARD);

		for (int i = 0; i < 3; i++) {
			int x = CELL_X[i];
			cell(c, x, 104, 108, Direction.SOUTH);
			cell(c, x, 116, 120, Direction.NORTH);
		}

		// Lamps in the vault over the corridor, cold, one of them dead.
		for (int x = 405; x <= 421; x += 4) {
			c.fill(x, Y + 4, 110, x, Y + 4, 114, OsmaraBlocks.FORT.topSlab());

			if (x != 413) {
				c.set(x + 2, Y + 5, 112, OsmaraBlocks.IMP_LIGHT);
				Works.light(c, x + 2, Y + 3, 112, 14);
			}
		}

		// Where the yard's stair arrives.
		c.clear(422, Y, 109, 423, Y + 4, 110);
		c.fill(421, Y, 103, 421, Y + 4, 109, OLD);
		c.fill(424, Y, 103, 424, Y + 4, 109, OLD);
		c.fill(421, Y, 109, 421, Y + 4, 109, OsmaraBlocks.IMP_PANEL_DARK);
	}

	private static void cell(Canvas c, int x, int z0, int z1, Direction door) {
		c.fill(x - 1, Y - 1, z0, x + 5, Y + 5, z1, OLD);
		Works.hollow(c, x, Y, z0, x + 4, Y + 3, z1, FLOOR, null);
		Face front = door == Direction.SOUTH ? new Face(c, x, z1 + 1, Direction.EAST, Direction.SOUTH) : new Face(c, x, z0 - 1, Direction.EAST, Direction.NORTH);
		front.fill(0, Y, 0, 0, Y + 3, 0, OsmaraBlocks.IMP_PANEL_DARK);
		front.fill(4, Y, 0, 4, Y + 3, 0, OsmaraBlocks.IMP_PANEL_DARK);
		front.fill(1, Y + 3, 0, 3, Y + 3, 0, OsmaraBlocks.IMP_HAZARD);
		front.fill(1, Y, 0, 3, Y + 2, 0, Blocks.IRON_BARS);
	}

	/** Under the light: a round room of the old keepers, one slit to the sea. The child's. */
	private static void round(Canvas c) {
		for (int y = Y - 1; y <= Y + 5; y++) {
			c.disc(FortTower.CX, y, FortTower.CZ, 6.4, OLD);
		}

		c.disc(FortTower.CX, Y - 1, FortTower.CZ, 4.6, FLOOR);
		c.cylinder(FortTower.CX, Y, FortTower.CZ, 4.6, Y + 3, Canvas.mix(1, Blocks.AIR));
		c.disc(FortTower.CX, Y + 4, FortTower.CZ, 3.4, Canvas.mix(1, Blocks.AIR));
		c.set(432, Y + 5, 112, OsmaraBlocks.QUAY.full());

		// The passage with its door.
		c.fill(424, Y - 1, 111, 428, Y + 3, 113, OLD);
		c.clear(424, Y, 112, 428, Y + 1, 112);
		c.fill(424, Y - 1, 112, 428, Y - 1, 112, FLOOR);
		c.fill(424, Y, 111, 424, Y + 2, 111, OsmaraBlocks.IMP_PANEL_DARK);
		c.fill(424, Y, 113, 424, Y + 2, 113, OsmaraBlocks.IMP_PANEL_DARK);
		c.fill(424, Y + 2, 112, 424, Y + 2, 112, OsmaraBlocks.IMP_HAZARD);
		c.set(426, Y, 112, OsmaraBlocks.IMP_PANEL_DARK);
		c.set(426, Y + 1, 112, Blocks.IRON_BARS);

		// The slit: a long shaft through wall and rock.
		c.clear(436, Y + 2, 112, 447, Y + 2, 112);
		c.set(437, Y + 1, 112, OsmaraBlocks.QUAY.full());
		Works.light(c, 437, Y + 2, 112, 9);
		Works.light(c, 434, Y + 2, 113, 13);
		Works.light(c, 430, Y + 2, 112, 12);
	}

	/** Where they ask questions: under the gate. */
	private static void question(Canvas c) {
		room(c, 384, 109, 389, 115, OLD);
		Works.lining(c, 384, Y, 109, 389, Y + 4, 115, Works.panels(84, true), Works.panels(85, true), Works.panels(84, true));
		c.fill(384, Y - 1, 109, 389, Y - 1, 115, FortWalls.METAL_FLOOR);
		c.clear(390, Y, 112, 390, Y + 2, 112);
		c.fill(390, Y + 3, 111, 390, Y + 3, 113, OsmaraBlocks.IMP_STRIP);
		c.fill(390, Y + 1, 114, 390, Y + 2, 114, Blocks.TINTED_GLASS);
		c.set(386, Y + 5, 112, OsmaraBlocks.IMP_LIGHT);
		c.set(387, Y + 5, 112, OsmaraBlocks.IMP_LIGHT);
		Works.light(c, 386, Y + 3, 112, 12);
	}

	private static void ducts(Canvas c) {
		// A cable duct behind the southern cells, from the power room's shaft to the vaults; grilles look into each cell.
		c.fill(402, Y - 1, 121, 412, Y + 2, 123, OLD);
		c.fill(403, Y - 1, 122, 410, Y - 1, 122, OsmaraBlocks.GRATING);
		c.clear(402, Y, 122, 411, Y + 1, 122);
		c.clear(402, Y, 121, 402, Y + 1, 121);
		c.set(402, Y - 1, 121, OsmaraBlocks.GRATING);
		c.set(402, Y - 1, 122, OsmaraBlocks.GRATING);

		for (int x : new int[] {406, 409}) {
			c.set(x, Y + 1, 121, Blocks.IRON_BARS);
		}

		c.fill(409, Y - 1, 123, 411, 104, 129, OLD);
		c.clear(410, Y, 122, 410, Y + 1, 128);
		c.fill(410, Y - 1, 122, 410, Y - 1, 128, OsmaraBlocks.GRATING);
		c.fill(411, Y, 122, 411, Y + 1, 122, OLD);
		c.clear(410, Y, 128, 410, 105, 128);
		Building.ladder(c, 410, Y, 128, Direction.NORTH, 105);
		FortWalls.hatch(c, 410, 106, 128, Direction.NORTH);
		Works.light(c, 407, Y + 1, 122, 5);
		Works.light(c, 410, Y + 1, 126, 5);

		// The old drain: a shaft in the vaults' corner, a low tunnel under everything to the cave in the cliff.
		c.fill(391, 86, 120, 393, Y - 2, 124, OLD);
		c.fill(391, 86, 122, 416, 90, 124, OLD);
		c.fill(392, 87, 121, 416, 87, 123, OsmaraBlocks.COBBLES_WET);
		c.clear(392, 88, 121, 392, 89, 123);
		c.clear(392, 88, 123, 416, 89, 123);
		// (On the far wall: from the tunnel one walks right up to it.)
		Building.ladder(c, 392, 88, 121, Direction.SOUTH, Y - 1);
		FortWalls.hatch(c, 392, Y, 121, Direction.NORTH);
		c.fill(410, 88, 123, 410, 89, 123, Blocks.IRON_BARS);
		Works.light(c, 400, 89, 123, 3);
		// (Behind the bars: one sees that there are some.)
		Works.light(c, 407, 89, 123, 13);
		// (And at the other end, where it goes up, somebody has left a light.)
		Building.lamp(c, "lantern", 393.6, 88, 123.75, 0, 1);
	}
}
