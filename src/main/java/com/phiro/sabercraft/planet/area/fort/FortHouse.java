package com.phiro.sabercraft.planet.area.fort;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.fort.Works.Face;

/**
 * Phase 34: the old customs house on the yard's north side: the store with the crane's hatch in its cut-off western end, the great hall
 * (now the soldiers' mess), under its clay roof the barracks, along the yard an arcade with a gallery over it.
 */
final class FortHouse {
	private static final Paint OLD = Works.old(23, 106);
	private static final BlockState BEAM = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();
	private static final Paint BOARDS = Canvas.worn(24, 0.12F, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD);

	private FortHouse() {
	}

	static void build(Canvas c) {
		body(c);
		arcade(c);
		store(c);
		mess(c);
		barracks(c);
		roof(c);
		north(c);
	}

	private static void body(Canvas c) {
		c.fill(390, 104, 85, 414, 116, 97, OLD);

		// The north side falls away with the cliff: its foundation goes down to the rock, held by buttresses.
		for (int x = 390; x <= 414; x++) {
			for (int z = 85; z <= 97; z++) {
				if (x == 414 || z == 85 || x == 390) {
					c.down(x, 103, z, OLD);
				}
			}
		}

		for (int[] b : new int[][] {{406, 84}, {411, 84}}) {
			for (int k = 0; k < 3; k++) {
				int zz = b[1] - k;
				c.down(b[0], 110 - k * 5, zz, OLD);
				c.set(b[0], 111 - k * 5, zz, OsmaraBlocks.MASONRY.stairs(Direction.SOUTH));
			}
		}

		for (int z : new int[] {88, 94}) {
			for (int k = 0; k < 2; k++) {
				c.down(415 + k, 109 - k * 5, z, Works.concrete(25));
				c.set(415 + k, 110 - k * 5, z, OsmaraBlocks.FORT.stairs(Direction.WEST));
			}
		}

		Works.hollow(c, 391, 106, 86, 399, 116, 96, Canvas.worn(26, 0.2F, OsmaraBlocks.DECK_PLATE, OsmaraBlocks.GRATING, OsmaraBlocks.FORT_CONCRETE_STAINED), null);
		Works.hollow(c, 401, 106, 86, 413, 110, 96, Canvas.worn(27, 0.05F, OsmaraBlocks.TILES_FLOOR, OsmaraBlocks.QUAY_BLOCK), BOARDS);
		Works.hollow(c, 401, 112, 86, 413, 116, 96, BOARDS, null);
	}

	// --- Towards the yard ----------------------------------------------------------------------------

	private static void arcade(Canvas c) {
		// A gallery on arches, three deep; between the old arches ribs of concrete carry a new kerb.
		c.fill(391, 105, 98, 414, 105, 100, Canvas.worn(28, 0.35F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.COBBLES, OsmaraBlocks.TILES_FLOOR));
		c.fill(391, 111, 98, 414, 111, 100, Canvas.worn(29, 0.2F, OsmaraBlocks.MASONRY, OsmaraBlocks.TILES_FLOOR, OsmaraBlocks.GRATING));

		for (int x = 391; x <= 415; x += 4) {
			c.fill(x, 106, 100, x, 110, 100, x == 403 || x == 415 ? Works.concrete(30) : OLD);
			c.set(x, 106, 100, x == 403 ? OsmaraBlocks.FORT_CONCRETE : OsmaraBlocks.QUAY_BLOCK);
			c.set(x, 110, 99, OsmaraBlocks.MASONRY.stairs(Direction.SOUTH, true));
			c.set(x, 110, 98, OsmaraBlocks.MASONRY.stairs(Direction.NORTH, true));

			if (x < 415) {
				for (int k = 1; k <= 3; k++) {
					c.set(x + k, 110, 100, k == 2 ? OsmaraBlocks.MASONRY.topSlab() : OsmaraBlocks.MASONRY.stairs(k == 1 ? Direction.WEST : Direction.EAST, true));
				}
			}

			// Ribs of the casing: up past the gallery to the eaves.
			if (x == 391 || x == 403 || x == 415) {
				c.fill(x, 106, 101, x, 113, 101, Works.concrete(31));
				c.set(x, 114, 101, OsmaraBlocks.FORT.stairs(Direction.NORTH));
				c.set(x, 112, 100, OsmaraBlocks.FORT_CONCRETE);
				c.set(x, 113, 100, OsmaraBlocks.FORT_CONCRETE);
			}
		}

		// The arcade's eastern end is open to the bastion; one arch was walled up and has a door of bars.
		c.fill(404, 106, 100, 406, 109, 100, (x, y, z) -> Noise.hash(x, y, z, 5) < 0.9F ? OsmaraBlocks.FORT_CONCRETE.state() : null);
		c.fill(405, 107, 100, 405, 108, 100, Blocks.IRON_BARS);

		// The parapet: the old stone balusters where they still stand, else plates.
		for (int x = 391; x <= 414; x++) {
			if (Math.floorMod(x, 4) == 3) {
				continue;
			}

			boolean plate = x > 403 && x < 411;
			c.set(x, 112, 100, plate ? OsmaraBlocks.IMP_PANEL_DARK.state() : OsmaraBlocks.MASONRY.wall.defaultBlockState());

			if (plate && x % 2 == 0) {
				c.set(x, 113, 100, OsmaraBlocks.FORT.slab());
			}
		}

		// The house's front over the gallery: windows, some shuttered with steel.
		Face south = new Face(c, 390, 97, Direction.EAST, Direction.SOUTH);
		Style s = Style.stone(OsmaraBlocks.ROOF_CLAY, 3);
		Building.window(c, Building.Window.SHUTTERED, 404, 113, 97, Direction.SOUTH, s, 2);
		Building.window(c, Building.Window.SHUTTERED, 412, 113, 97, Direction.SOUTH, s, 4);
		c.fill(400, 113, 97, 401, 114, 97, OsmaraBlocks.IMP_PANEL_DARK);
		Building.door(c, Building.Door.PLAIN, 408, 112, 97, Direction.SOUTH, s, 2);
		south.casing(0, 112, 9, 116, 33, 0.3);
		south.fill(0, 116, 1, 9, 116, 1, Works.panels(4, true));

		// Ground floor: the hall's great door in the arcade, two windows, the store's gate.
		Building.door(c, Building.Door.ARCH, 409, 106, 97, Direction.SOUTH, s, 3);
		Building.window(c, Building.Window.TALL, 412, 107, 97, Direction.SOUTH, s, 3);
		Building.window(c, Building.Window.TALL, 404, 107, 97, Direction.SOUTH, s, 5);
		c.clear(394, 106, 97, 396, 109, 97);
		c.fill(393, 106, 97, 393, 110, 97, OsmaraBlocks.IMP_PANEL_DARK);
		c.fill(397, 106, 97, 397, 110, 97, OsmaraBlocks.IMP_PANEL_DARK);
		c.fill(394, 110, 97, 396, 110, 97, OsmaraBlocks.IMP_HAZARD);

		// The gallery's way to the curtain wall in the west, over the lane.
		c.fill(388, 111, 98, 390, 111, 100, OsmaraBlocks.GRATING);
		c.clear(388, 112, 98, 390, 114, 100);
		c.fill(388, 106, 99, 388, 110, 100, Blocks.AIR);
	}

	// --- The store -----------------------------------------------------------------------------------

	private static void store(Canvas c) {
		// Steel frames carry the new lid; the walls keep the old arches of a vault that was torn out.
		for (int z : new int[] {86, 90, 94}) {
			c.fill(391, 106, z, 391, 116, z, Works.panels(5, true));
			c.fill(399, 106, z, 399, 116, z, Works.panels(5, true));
			c.fill(392, 116, z, 398, 116, z, OsmaraBlocks.STEEL.topSlab());
			c.set(392, 115, z, OsmaraBlocks.STEEL.stairs(Direction.WEST, true));
			c.set(398, 115, z, OsmaraBlocks.STEEL.stairs(Direction.EAST, true));
		}

		c.fill(390, 109, 86, 390, 109, 96, Canvas.worn(3, 0.5F, OsmaraBlocks.QUAY, OsmaraBlocks.QUAY_BLOCK));
		c.fill(400, 109, 86, 400, 109, 96, Canvas.worn(4, 0.5F, OsmaraBlocks.QUAY, OsmaraBlocks.QUAY_BLOCK));

		// The lid, with the hatch the crane lets its crates down through.
		c.fill(389, 117, 84, 400, 117, 98, Works.concrete(34));
		c.clear(393, 117, 89, 396, 117, 93);
		c.fill(392, 117, 88, 397, 117, 88, OsmaraBlocks.IMP_HAZARD);
		c.fill(392, 117, 94, 397, 117, 94, OsmaraBlocks.IMP_HAZARD);
		c.fill(392, 117, 89, 392, 117, 93, OsmaraBlocks.IMP_HAZARD);
		c.fill(397, 117, 89, 397, 117, 93, OsmaraBlocks.IMP_HAZARD);
		c.walls(389, 118, 84, 400, 118, 98, (x, y, z) -> x == 400 ? null : OsmaraBlocks.FORT.slab());

		// Where the crate lands.
		c.fill(393, 105, 89, 396, 105, 93, OsmaraBlocks.DECK_PLATE);
		c.set(392, 105, 88, OsmaraBlocks.IMP_HAZARD);
		c.set(397, 105, 88, OsmaraBlocks.IMP_HAZARD);
		c.set(392, 105, 94, OsmaraBlocks.IMP_HAZARD);

		// A loft of grating along the north wall, a ladder up to it and on to the lid.
		c.fill(392, 111, 86, 398, 111, 87, OsmaraBlocks.GRATING);
		c.fill(391, 111, 87, 391, 111, 89, OsmaraBlocks.GRATING);
		Building.ladder(c, 398, 106, 88, Direction.WEST, 111);
		c.set(399, 111, 88, OsmaraBlocks.IMP_PANEL_DARK);
		c.fill(399, 106, 88, 399, 111, 88, Works.panels(5, true));
		c.air(398, 111, 88);
		c.set(398, 111, 88, Canvas.facing(Blocks.LADDER, Direction.WEST));
		Building.ladder(c, 392, 112, 86, Direction.SOUTH, 117);
		FortWalls.hatch(c, 392, 118, 86, Direction.SOUTH);

		for (int x = 393; x <= 397; x += 4) {
			c.prop("railing_4", x + 1.0, 112, 87.95, 0, 4);
		}

		// Down to the vaults: a wide old stair at the back of the store.
		for (int k = 0; k <= 7; k++) {
			int z = 90 + k;
			int feet = 106 - k;

			for (int x = 397; x <= 398; x++) {
				c.clear(x, feet, z, x, 105, z);
				c.set(x, feet - 1, z, k == 0 ? OsmaraBlocks.QUAY.full() : OsmaraBlocks.QUAY.stairs(Direction.NORTH));

				if (k == 0) {
					c.set(x, 105, z, OsmaraBlocks.QUAY.full());
				}
			}

			c.fill(396, feet - 1, z, 396, 104, z, OLD);
			c.fill(399, feet - 1, z, 399, 104, z, OLD);
		}

		// Doors: to the lane in the west, the service yard in the north, a hatch to the mess.
		c.clear(390, 106, 95, 390, 108, 95);
		c.set(390, 109, 95, OsmaraBlocks.QUAY.full());
		c.clear(400, 106, 88, 400, 108, 88);
		c.set(400, 109, 88, Blocks.CHISELED_NETHER_BRICKS);
		Works.light(c, 394, 112, 91, 12);
		Works.light(c, 398, 108, 95, 8);
	}

	// --- The great hall ------------------------------------------------------------------------------

	private static void mess(Canvas c) {
		// Beams on corbels, a gallery of old pillars, the fireplace in the east wall.
		for (int x = 403; x <= 412; x += 3) {
			for (int z = 86; z <= 96; z++) {
				if (c.isAir(x, 110, z)) {
					c.set(x, 110, z, Building.axis(BEAM, Direction.Axis.Z));
				}
			}

			c.set(x, 109, 86, OsmaraBlocks.MASONRY.stairs(Direction.NORTH, true));
			c.set(x, 109, 96, OsmaraBlocks.MASONRY.stairs(Direction.SOUTH, true));
		}

		c.fill(414, 106, 89, 414, 108, 92, OsmaraBlocks.QUAY.full());
		c.fill(414, 106, 90, 414, 107, 91, Blocks.AIR);
		c.fill(415, 104, 89, 415, 110, 92, OLD);
		c.fill(415, 106, 90, 415, 107, 91, Blocks.AIR);
		c.fill(416, 104, 90, 416, 119, 91, OLD);
		c.set(414, 108, 90, Blocks.CHISELED_NETHER_BRICKS);
		c.set(414, 108, 91, Blocks.CHISELED_NETHER_BRICKS);
		c.set(413, 109, 90, OsmaraBlocks.MASONRY.topSlab());
		c.set(413, 109, 91, OsmaraBlocks.MASONRY.topSlab());
		c.set(413, 109, 89, OsmaraBlocks.MASONRY.stairs(Direction.EAST, true));
		c.set(413, 109, 92, OsmaraBlocks.MASONRY.stairs(Direction.EAST, true));

		// Wainscot of old panels; the lower half of the north wall was cased.
		for (int x = 401; x <= 413; x++) {
			c.set(x, 106, 85, x > 407 ? OsmaraBlocks.BOATWOOD.full() : OsmaraBlocks.IMP_PANEL_DARK.state());
		}

		// Tall windows to the north, over the cliff.
		for (int x : new int[] {406, 411}) {
			Building.window(c, Building.Window.TALL, x, 107, 85, Direction.NORTH, Style.stone(OsmaraBlocks.ROOF_CLAY, 3), x);
		}

		// The stair up to the barracks, in the corner by the store.
		Building.stairs(c, OsmaraBlocks.DRIFTWOOD, BOARDS, null, 1, new int[] {401, 106, 90}, new int[] {401, 112, 96});
		c.clear(401, 111, 91, 401, 111, 95);
		c.fill(401, 111, 96, 401, 111, 96, OsmaraBlocks.DRIFTWOOD);

		for (int z = 91; z <= 95; z++) {
			c.set(402, 112, z, OsmaraBlocks.DRIFTWOOD.fence);
		}

		c.set(402, 112, 90, OsmaraBlocks.DRIFTWOOD.fence);
		c.set(401, 112, 90, OsmaraBlocks.DRIFTWOOD.fence);
	}

	private static void barracks(Canvas c) {
		// Open up into the roof: tie beams over the beds.
		for (int x = 404; x <= 412; x += 4) {
			c.fill(x, 117, 86, x, 117, 96, Building.axis(BEAM, Direction.Axis.Z));
		}

		for (int x : new int[] {403, 408, 412}) {
			Building.window(c, Building.Window.SHUTTERED, x, 113, 85, Direction.NORTH, Style.stone(OsmaraBlocks.ROOF_CLAY, 3), x + 1);
		}

		Building.window(c, Building.Window.ROUND, 414, 113, 93, Direction.EAST, Style.stone(OsmaraBlocks.ROOF_CLAY, 3), 2);
	}

	// --- The roof ------------------------------------------------------------------------------------

	private static void roof(Canvas c) {
		Building.Roof clay = new Building.Roof(OsmaraBlocks.ROOF_CLAY, OLD, OsmaraBlocks.DRIFTWOOD, 1, 1.0, 0.06, 77);

		// A hipped roof whose western end was sawn off; there a wall of steel closes it.
		for (int x = 401; x <= 414; x++) {
			for (int z = 86; z <= 96; z++) {
				if (x < 414) {
					int inner = Math.min(Math.min(z - 85, 97 - z), 414 - x);
					c.clear(x, 117, z, x, 116 + Math.max(0, inner - 1), z);
				}
			}
		}

		Building.roof(c, 401, 84, 415, 98, (x, z) -> Math.min(415 - x, Math.min(z - 84, 98 - z)) + 1, 117, clay);

		for (int z = 85; z <= 97; z++) {
			int high = Math.min(z - 84, 98 - z);

			for (int y = 117; y < 117 + high; y++) {
				c.set(401, y, z, (y & 3) == 2 ? OsmaraBlocks.IMP_PANEL.state() : Works.panels(35, true).at(401, y, z));
			}
		}

		// A dormer over the yard, from which one steps out on the tiles.
		Building.dormer(c, 408, 118, 96, Direction.SOUTH, Style.stone(OsmaraBlocks.ROOF_CLAY, 4));
		// The chimney of the hall.
		c.fill(416, 117, 90, 416, 123, 91, OLD);
		c.set(416, 124, 90, OsmaraBlocks.QUAY.wall);
		c.set(416, 124, 91, OsmaraBlocks.QUAY.wall);
		c.set(416, 125, 90, OsmaraBlocks.QUAY.slab());
		c.set(416, 125, 91, OsmaraBlocks.QUAY.slab());
	}

	// --- Behind the house ----------------------------------------------------------------------------

	private static void north(Canvas c) {
		// The store's back door with its steps, two lower.
		c.clear(396, 106, 85, 397, 108, 85);
		c.fill(395, 106, 85, 395, 109, 85, OsmaraBlocks.IMP_PANEL_DARK);
		c.fill(398, 106, 85, 398, 109, 85, OsmaraBlocks.IMP_PANEL_DARK);
		c.fill(396, 109, 85, 397, 109, 85, OsmaraBlocks.IMP_STRIP);
		Building.steps(c, 396, 106, 84, Direction.NORTH, 2, OsmaraBlocks.QUAY, OLD);
		// The wall's stairs come down into the lane: a passage to the service yard at its northern end.
		c.fill(388, 105, 85, 389, 105, 97, OsmaraBlocks.COBBLES);
		c.clear(388, 106, 85, 389, 110, 88);
		Building.steps(c, 389, 106, 84, Direction.NORTH, 1, OsmaraBlocks.QUAY, OLD);
		Building.steps(c, 388, 106, 84, Direction.NORTH, 1, OsmaraBlocks.QUAY, OLD);
	}
}
