package com.phiro.sabercraft.planet.area.fort;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.fort.Works.Face;

/** Phase 34: the fort's west front: the curtain wall, the gate with the control room over it, the corner tower; the walls of the service yard. */
final class FortWalls {
	private static final Paint OLD = Works.old(5, 106);
	private static final Paint CONCRETE = Works.concrete(6);
	static final Paint METAL_FLOOR = (x, y, z) -> {
		// Plates in fields, a lighter joint every four cells, some torn up to the grating.
		float r = Noise.hash(x, y, z, 41);
		return (r < 0.05F ? OsmaraBlocks.GRATING : Math.floorMod(x, 4) == 0 || Math.floorMod(z, 4) == 0 ? OsmaraBlocks.DECK_PLATE : OsmaraBlocks.IMP_FLOOR).state();
	};

	private FortWalls() {
	}

	static void build(Canvas c) {
		curtain(c);
		gate(c);
		tower(c);
		serviceWalls(c);
	}

	// --- The curtain wall north of the gate ----------------------------------------------------------

	private static void curtain(Canvas c) {
		Face west = new Face(c, 384, 102, Direction.NORTH, Direction.WEST);
		c.fill(384, 104, 85, 387, 110, 102, OLD);
		c.fill(384, 111, 85, 387, 111, 102, Canvas.worn(9, 0.3F, OsmaraBlocks.TILES_FLOOR, OsmaraBlocks.FORT, OsmaraBlocks.QUAY_BLOCK));

		// Outside: a skin of concrete that has broken away over the old arches (blind ones, bricked up long ago).
		for (int a = 0; a < 3; a++) {
			int i = 3 + a * 6;
			west.fill(i - 1, 105, 0, i + 1, 108, 0, OsmaraBlocks.SHELFSTONE_DARK);
			west.set(i - 1, 109, 0, OsmaraBlocks.QUAY.full());
			west.set(i, 109, 0, Blocks.CHISELED_NETHER_BRICKS);
			west.set(i + 1, 109, 0, OsmaraBlocks.QUAY.full());
		}

		west.casing(0, 105, 17, 111, 21, 0.36);
		west.rib(0, 105, 113, 2, 3);
		west.rib(6, 105, 113, 2, 3);
		west.rib(12, 105, 113, 2, 3);
		west.rib(17, 105, 113, 2, 3);

		// The parapet: old merlons, between them plates of steel.
		for (int i = 0; i <= 17; i++) {
			if (i % 3 == 2) {
				west.set(i, 112, 0, OsmaraBlocks.IMP_PANEL_DARK);
			} else {
				west.set(i, 112, 0, OLD.at(384, 109, 102 - i));
				west.set(i, 113, 0, c.random(i, 1, 1, 6) < 0.2F ? OsmaraBlocks.MASONRY.slab() : OsmaraBlocks.MASONRY.full());
			}

			if (i % 6 != 0 && i != 17 && west.open(i, 111, 2)) {
				west.stair(i, 111, 2, OsmaraBlocks.FORT, true);
			}
		}

		// Stairs from the lane behind it, along the wall: 106 to 112.
		Building.stairs(c, OsmaraBlocks.QUAY, OLD, null, 1, new int[] {388, 106, 99}, new int[] {388, 112, 92});
		c.fill(387, 111, 91, 388, 111, 92, OsmaraBlocks.QUAY.full());

		for (int z = 93; z <= 99; z += 2) {
			c.prop("railing_1", 387.6, 112, z + 0.5, 90, (z & 3) + 8);
		}

		Building.run(c, "cable", 0, Direction.WEST, new int[] {382, 107, 98}, new int[] {382, 107, 92});
		c.prop("junction_box", 382.5, 107, 99.5, 90, 2);
		Building.lamp(c, "lamp_cage", 387.5, 113.3, 102.5, 180, 1);
	}

	// --- The gate block ------------------------------------------------------------------------------

	private static void gate(Canvas c) {
		c.fill(382, 104, 103, 393, 117, 121, CONCRETE);

		// The passage: outside concrete, inside still the old customs' gateway with its arches and its paving.
		c.clear(382, 106, 110, 393, 110, 114);
		c.fill(385, 106, 109, 393, 111, 109, OLD);
		c.fill(385, 106, 115, 393, 111, 115, OLD);
		c.fill(385, 111, 110, 393, 111, 114, Canvas.mix(4, OsmaraBlocks.MASONRY, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE));
		c.fill(382, 105, 109, 393, 105, 115, Canvas.worn(3, 0.4F, OsmaraBlocks.COBBLES, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.COBBLES_WET));
		c.fill(382, 105, 111, 393, 105, 111, OsmaraBlocks.DECK_PLATE);
		c.fill(382, 105, 113, 393, 105, 113, OsmaraBlocks.DECK_PLATE);
		Works.vault(c, 385, 110, 110, 393, 114, Direction.Axis.X, OsmaraBlocks.MASONRY, Canvas.mix(1, OsmaraBlocks.MASONRY), 4);
		Building.arch(c, 384, 106, 112, Direction.WEST, 5, 5, 1, OsmaraBlocks.MASONRY);
		Building.arch(c, 393, 106, 112, Direction.EAST, 5, 5, 1, OsmaraBlocks.MASONRY);

		// Its doors: two leaves of armour, shut.
		c.fill(388, 106, 110, 388, 110, 114, OsmaraBlocks.IMP_PANEL_DARK);
		c.fill(388, 107, 110, 388, 107, 114, OsmaraBlocks.IMP_HAZARD);
		c.fill(388, 109, 111, 388, 109, 113, OsmaraBlocks.IMP_STRIP);
		c.fill(388, 105, 110, 388, 105, 114, OsmaraBlocks.IMP_HAZARD);

		// Two pylons in front, leaning back, with a line of light in each.
		for (int side = 0; side < 2; side++) {
			int z0 = side == 0 ? 104 : 116;
			c.fill(380, 105, z0, 381, 119, z0 + 4, Works.concrete(14 + side));
			c.fill(379, 105, z0, 379, 113, z0 + 4, Works.concrete(15 + side));
			c.fill(378, 105, z0, 378, 107, z0 + 4, Works.concrete(16 + side));
			c.fill(382, 118, z0, 383, 120, z0 + 4, Works.panels(3, true));

			for (int z = z0; z <= z0 + 4; z++) {
				c.set(378, 108, z, OsmaraBlocks.FORT.stairs(Direction.EAST));
				c.set(379, 114, z, OsmaraBlocks.FORT.stairs(Direction.EAST));
				c.set(380, 120, z, OsmaraBlocks.FORT.stairs(Direction.EAST));
				c.set(381, 120, z, OsmaraBlocks.FORT_CONCRETE);
				c.set(381, 121, z, OsmaraBlocks.FORT.stairs(Direction.EAST));
			}

			for (int z = z0; z <= z0 + 4; z += 4) {
				c.fill(379, 109, z, 379, 113, z, OsmaraBlocks.FORT_CONCRETE_STAINED);
			}

			// The light runs up in a groove.
			c.fill(379, 109, z0 + 2, 379, 114, z0 + 2, Blocks.AIR);
			c.fill(380, 109, z0 + 2, 380, 116, z0 + 2, OsmaraBlocks.IMP_LIGHT);
			c.fill(380, 117, z0 + 1, 380, 117, z0 + 3, OsmaraBlocks.IMP_PANEL_DARK);
			Works.light(c, 379, 111, z0 + 2, 12);
			c.fill(379, 108, z0 + 2, 379, 108, z0 + 2, OsmaraBlocks.IMP_PANEL_DARK);
		}

		// The lintel between them, a slit of windows over it.
		c.fill(381, 111, 109, 382, 112, 115, Works.panels(6, true));
		c.fill(381, 111, 110, 381, 111, 114, OsmaraBlocks.IMP_HAZARD);
		c.fill(382, 113, 109, 382, 117, 115, Works.concrete(8));

		// Along the yard: the casing with ribs, the arch of the old gate left free.
		Face east = new Face(c, 393, 121, Direction.NORTH, Direction.EAST);
		east.fill(0, 106, 0, 18, 110, 0, OLD);
		Building.arch(c, 393, 106, 112, Direction.EAST, 5, 5, 1, OsmaraBlocks.MASONRY);
		c.clear(393, 106, 110, 393, 109, 114);

		guardRoom(c);
		armoury(c);
		control(c);
	}

	private static void guardRoom(Canvas c) {
		Works.hollow(c, 384, 106, 104, 392, 110, 108, METAL_FLOOR, Works.panels(2, true));
		Works.lining(c, 384, 106, 104, 392, 110, 108, Works.panels(1, true), Works.panels(5, false), (x, y, z) -> (z == 103 ? OsmaraBlocks.IMP_STRIP : OsmaraBlocks.IMP_PANEL_DARK).state());
		// The wall to the passage stayed as it was.
		c.fill(385, 106, 109, 392, 110, 109, OLD);
		new Face(c, 390, 109, Direction.WEST, Direction.NORTH).doorway(0, 0, 106, 3, 1);
		new Face(c, 388, 103, Direction.WEST, Direction.NORTH).doorway(0, 0, 106, 3, 1);
		// A window on the gate's passage, one to the road.
		c.fill(386, 107, 109, 388, 108, 109, Blocks.IRON_BARS);
		c.fill(382, 108, 105, 383, 108, 107, Blocks.AIR);
		c.fill(378, 108, 105, 381, 108, 107, Blocks.AIR);
		// The stair up to the control room.
		Building.stairs(c, OsmaraBlocks.STEEL, Works.panels(2, true), null, 1, new int[] {385, 106, 104}, new int[] {392, 112, 104});
		c.clear(389, 111, 104, 391, 111, 104);
		c.set(392, 111, 104, OsmaraBlocks.IMP_FLOOR);
		c.set(384, 111, 105, OsmaraBlocks.IMP_LIGHT);
		c.set(388, 111, 106, OsmaraBlocks.IMP_LIGHT);
		c.set(391, 111, 107, OsmaraBlocks.IMP_LIGHT);
		Works.light(c, 388, 110, 106, 12);
	}

	private static void armoury(Canvas c) {
		Works.hollow(c, 384, 106, 116, 392, 110, 120, METAL_FLOOR, Works.panels(3, true));
		Works.lining(c, 384, 106, 116, 392, 110, 120, Works.panels(1, true), Works.panels(7, false), (x, y, z) -> OsmaraBlocks.IMP_STRIP.state());
		c.fill(385, 106, 115, 392, 110, 115, OLD);
		new Face(c, 390, 115, Direction.EAST, Direction.NORTH).doorway(0, 0, 106, 3, 1);
		new Face(c, 387, 121, Direction.WEST, Direction.SOUTH).doorway(0, 0, 106, 3, 2);

		for (int x = 385; x <= 391; x += 3) {
			c.set(x, 111, 118, OsmaraBlocks.IMP_LIGHT);
		}

		Works.light(c, 388, 110, 118, 12);
	}

	private static void control(Canvas c) {
		Works.hollow(c, 384, 112, 104, 392, 116, 120, METAL_FLOOR, Works.panels(4, false));
		c.clear(389, 111, 104, 391, 111, 104);
		Works.lining(c, 384, 112, 104, 392, 116, 120, Works.panels(1, true), Works.panels(8, false), (x, y, z) -> (x == 383 ? OsmaraBlocks.IMP_STRIP : OsmaraBlocks.IMP_PANEL_DARK).state());

		// A bay of glass over the yard, standing out one cell.
		c.fill(394, 111, 106, 395, 111, 118, Works.panels(9, true));
		c.fill(394, 117, 106, 395, 117, 118, Works.panels(9, true));
		c.fill(394, 112, 106, 395, 116, 118, Works.panels(9, true));
		c.clear(393, 112, 107, 394, 116, 117);
		c.fill(395, 113, 107, 395, 115, 117, Blocks.TINTED_GLASS);

		for (int z = 109; z <= 115; z += 3) {
			c.fill(395, 112, z, 395, 116, z, OsmaraBlocks.IMP_PANEL_DARK);
		}

		c.fill(395, 116, 107, 395, 116, 117, OsmaraBlocks.IMP_STRIP);
		c.fill(393, 111, 107, 394, 111, 117, METAL_FLOOR);

		for (int z = 106; z <= 118; z += 2) {
			c.set(394, 110, z, OsmaraBlocks.FORT.stairs(Direction.WEST, true));
		}

		// Slits to the road, deep in the wall.
		for (int z = 110; z <= 114; z += 2) {
			c.fill(382, 114, z, 383, 114, z, Blocks.AIR);
			c.fill(382, 113, z, 382, 113, z, OsmaraBlocks.IMP_PANEL_DARK);
		}

		// Doors to the wall walks, a way down from the roof.
		new Face(c, 386, 103, Direction.WEST, Direction.NORTH).doorway(0, 0, 112, 3, 1);
		new Face(c, 386, 121, Direction.WEST, Direction.SOUTH).doorway(0, 0, 112, 3, 1);
		Works.coffers(c, 385, 117, 105, 391, 119, 4, OsmaraBlocks.IMP_LIGHT, OsmaraBlocks.FORT, 11);

		// The roof: a kerb, a hatch over the back of the room.
		c.fill(382, 117, 103, 393, 117, 121, Canvas.worn(5, 0.2F, OsmaraBlocks.FORT_CONCRETE, OsmaraBlocks.FORT_CONCRETE_STAINED, OsmaraBlocks.GRATING));

		for (int k = 0; k < 4; k++) {
			c.set(388, 117, 106 + k * 4, OsmaraBlocks.IMP_LIGHT);
		}

		c.walls(382, 118, 103, 393, 118, 121, (x, y, z) -> OsmaraBlocks.FORT.slab());
		c.fill(382, 118, 104, 383, 120, 108, Works.panels(3, true));
		c.fill(382, 118, 116, 383, 120, 120, Works.panels(3, true));
		Building.ladder(c, 392, 112, 119, Direction.WEST, 117);
		hatch(c, 392, 118, 119, Direction.WEST);
		c.set(388, 117, 114, Blocks.GLASS);
		c.set(387, 117, 114, Blocks.GLASS);
		c.set(388, 117, 113, Blocks.GLASS);
		c.set(387, 117, 113, Blocks.GLASS);
		// Up from the wall walk.
		Building.ladder(c, 385, 112, 102, Direction.NORTH, 117);
		c.air(385, 118, 103);
	}

	// --- The corner tower ----------------------------------------------------------------------------

	/** The old customs' corner tower, south of the gate: three floors of masonry, a lid of concrete on it, held by iron bands. */
	private static void tower(Canvas c) {
		c.fill(384, 104, 122, 393, 117, 134, OLD);
		Face west = new Face(c, 384, 134, Direction.NORTH, Direction.WEST);
		Face south = new Face(c, 384, 134, Direction.EAST, Direction.SOUTH);
		c.down(393, 103, 134, OLD);

		// Its corners are broken so that it looks round.
		for (int y = 104; y <= 117; y++) {
			c.air(384, y, 134);
			c.set(384, y, 133, OLD.at(384, y, 133));
			c.set(385, y, 134, OLD.at(385, y, 134));
		}

		west.casing(1, 105, 12, 110, 77, 0.55);
		south.casing(1, 105, 9, 111, 78, 0.5);
		c.air(383, 105, 133);
		west.rib(12, 105, 118, 1, 4);
		west.rib(5, 105, 114, 1, 4);
		south.rib(8, 104, 114, 1, 4);

		for (int band : new int[] {111, 116}) {
			west.fill(1, band, 1, 12, band, 1, Works.panels(12, true));
			south.fill(1, band, 1, 9, band, 1, Works.panels(12, true));
			c.set(383, band, 134, OsmaraBlocks.IMP_PANEL_DARK);
			c.set(384, band, 134, OsmaraBlocks.IMP_PANEL_DARK);
		}

		// Inside: washrooms below, the watch above, a stair between.
		Works.hollow(c, 385, 106, 123, 392, 110, 133, Canvas.worn(6, 0.08F, OsmaraBlocks.TILES_SEA, OsmaraBlocks.TILES_FLOOR), Works.concrete(9));
		c.fill(384, 106, 122, 392, 106, 122, OLD);
		new Face(c, 387, 122, Direction.WEST, Direction.SOUTH).doorway(0, 0, 106, 3, 1);
		Works.hollow(c, 385, 112, 122, 392, 116, 133, Canvas.worn(7, 0.12F, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.DECK_PLATE), Works.concrete(10));
		c.fill(386, 112, 121, 386, 114, 121, Blocks.AIR);
		Building.stairs(c, OsmaraBlocks.QUAY, OLD, null, 1, new int[] {392, 106, 126}, new int[] {392, 112, 133});
		c.clear(392, 111, 127, 392, 111, 132);
		c.fill(392, 111, 133, 392, 111, 133, OsmaraBlocks.DRIFTWOOD);
		// A door to the yard's porch, one to the roof of the south range.
		c.clear(393, 106, 124, 393, 108, 124);
		c.set(393, 109, 124, OsmaraBlocks.MASONRY.full());
		c.clear(393, 112, 125, 393, 114, 126);
		c.set(393, 115, 125, OsmaraBlocks.MASONRY.stairs(Direction.NORTH, true));
		c.set(393, 115, 126, OsmaraBlocks.MASONRY.stairs(Direction.SOUTH, true));

		// Windows: old arched ones, narrowed by steel plates.
		for (int z : new int[] {125, 130}) {
			c.fill(383, 113, z, 384, 114, z, Blocks.AIR);
			c.set(384, 113, z, Blocks.IRON_BARS);
			c.set(384, 114, z, Blocks.IRON_BARS);
			c.set(384, 115, z, Blocks.CHISELED_NETHER_BRICKS);
			c.fill(383, 108, z, 384, 108, z, Blocks.AIR);
			c.set(384, 108, z, Blocks.IRON_BARS);
		}

		for (int x : new int[] {387, 390}) {
			c.fill(x, 113, 134, x, 114, 134, Blocks.IRON_BARS);
			c.set(x, 115, 134, Blocks.CHISELED_NETHER_BRICKS);
			c.air(x, 113, 135);
			c.air(x, 114, 135);
		}

		// The lid with the searchlight.
		c.fill(383, 117, 122, 394, 117, 135, Works.concrete(11));
		c.fill(382, 118, 122, 382, 118, 135, Blocks.AIR);
		c.walls(383, 118, 122, 394, 118, 135, (x, y, z) -> Math.floorMod(x + z, 4) == 0 ? OsmaraBlocks.FORT_CONCRETE.state() : OsmaraBlocks.FORT.slab());

		for (int x = 383; x <= 394; x += 2) {
			c.set(x, 116, 136, OsmaraBlocks.FORT.stairs(Direction.NORTH, true));
		}

		Building.ladder(c, 385, 112, 124, Direction.EAST, 117);
		hatch(c, 385, 118, 124, Direction.EAST);
	}

	/** The lid of a hatch, standing open over a ladder's end. */
	static void hatch(Canvas c, int x, int y, int z, Direction side) {
		c.set(x, y, z, OsmaraBlocks.BOATWOOD.trapdoor.defaultBlockState().setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, true)
				.setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, side));
	}

	// --- The service yard's walls --------------------------------------------------------------------

	private static void serviceWalls(Canvas c) {
		// Ready-made parts of concrete on posts, some with the old customs' wall between.
		for (int z = 72; z <= 84; z++) {
			wallPart(c, 384, z, Math.floorMod(z, 4) == 0, z > 75 && z < 80);
		}

		for (int x = 385; x <= 389; x++) {
			wallPart(c, x, 72, x % 4 == 0, false);
		}

		// A hole at its foot, behind a heap of crates: fog ate the concrete there.
		c.clear(384, 104, 82, 384, 105, 82);
		c.set(384, 106, 82, OsmaraBlocks.FORT.topSlab());
		c.fill(384, 104, 82, 384, 105, 82, Blocks.IRON_BARS);
	}

	private static void wallPart(Canvas c, int x, int z, boolean post, boolean old) {
		c.down(x, 103, z, Works.rock(3));

		if (old) {
			c.fill(x, 104, z, x, 106 + (z == 78 ? 1 : 0), z, OLD);
			c.set(x, 107 + (z == 78 ? 1 : 0), z, OsmaraBlocks.MASONRY.slab());
			return;
		}

		c.fill(x, 104, z, x, 107, z, post ? CONCRETE : Works.concrete(33));
		c.set(x, 108, z, post ? OsmaraBlocks.FORT.wall : Blocks.IRON_BARS);
		c.set(x, 109, z, post ? OsmaraBlocks.FORT.slab() : Blocks.AIR.defaultBlockState());
	}
}
