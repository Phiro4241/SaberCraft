package com.phiro.sabercraft.planet.area.fort;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.fort.Works.Face;

/** Phase 34: the courtyard (x 395..420, z 101..122) with its magnet crane and couplings, and the hall of concrete on its south side. */
final class FortYard {
	/** The three couplings, the six things that break. */
	static final double[][] COUPLINGS = {{399.5, 106.5}, {417.5, 108.5}, {406.5, 119.5}};
	static final double[][] COVER = {{402.5, 115.5, 20}, {413.5, 104.5, -15}, {397.8, 112.2, 90}, {414.5, 117.0, 35}, {408.6, 103.6, 0}, {418.6, 114.0, 80}};

	private FortYard() {
	}

	static void build(Canvas c) {
		floor(c);
		porch(c);
		south(c);
		crane(c);
	}

	private static void floor(Canvas c) {
		// The Empire's slabs over the customs' cobbles; where wheels and boots broke them the old yard shows, and the ring of the old tide clock in its middle.
		c.fill(394, 105, 101, 420, 105, 124, (x, y, z) -> {
			double r = Math.hypot(x + 0.5 - 408.0, z + 0.5 - 112.0);
			double gone = Works.noise(x * 0.13 + 7.0, 1.0, z * 0.13) + (r < 7.0 ? 0.12 : 0.0);
			float h = Noise.hash(x, y, z, 91);

			if (r < 5.6 && gone > 0.02) {
				// The dial: a pale ring with twelve dark hours.
				if (r > 4.4) {
					double hour = Math.toDegrees(Math.atan2(z + 0.5 - 112.0, x + 0.5 - 408.0)) / 30.0;
					return Math.abs(hour - Math.rint(hour)) < 0.2 ? OsmaraBlocks.QUAY.full() : OsmaraBlocks.MASONRY.full();
				}

				return r < 1.2 ? Blocks.CHISELED_NETHER_BRICKS.defaultBlockState() : h < 0.8F ? OsmaraBlocks.COBBLES.state() : OsmaraBlocks.COBBLES_WET.state();
			}

			if (gone > 0.3) {
				return h < 0.5F ? OsmaraBlocks.COBBLES.state() : h < 0.8F ? OsmaraBlocks.COBBLES_WET.state() : OsmaraBlocks.SHELL_GRIT.state();
			}

			if (x == 394 || x == 420 || z == 101 || z == 122) {
				return OsmaraBlocks.GRATING.state();
			}

			boolean joint = Math.floorMod(x - 395, 6) == 5 || Math.floorMod(z - 102, 5) == 4;
			return joint ? h < 0.3F ? OsmaraBlocks.COBBLES.state() : OsmaraBlocks.FORT_CONCRETE_STAINED.state() : h < 0.08F ? OsmaraBlocks.FORT_CONCRETE_STAINED.state() : OsmaraBlocks.FORT.full();
		});
		c.fill(421, 105, 119, 421, 105, 122, OsmaraBlocks.IMP_HAZARD);
	}

	// --- The south side ------------------------------------------------------------------------------

	private static void porch(Canvas c) {
		// A porch of concrete frames before the hall: deep shadow, cover, cables under its ceiling.
		c.fill(394, 105, 123, 420, 105, 124, Canvas.worn(92, 0.25F, OsmaraBlocks.DECK_PLATE, OsmaraBlocks.GRATING, OsmaraBlocks.FORT_CONCRETE_STAINED));
		c.fill(394, 111, 123, 420, 111, 124, Works.concrete(93));

		for (int x = 395; x <= 420; x += 5) {
			c.fill(x, 106, 123, x, 110, 123, Works.concrete(94));
			c.set(x, 110, 124, OsmaraBlocks.FORT.topSlab());
			c.set(x - 1, 110, 123, OsmaraBlocks.FORT.stairs(Direction.EAST, true));

			if (x < 420) {
				c.set(x + 1, 110, 123, OsmaraBlocks.FORT.stairs(Direction.WEST, true));
			}

			c.set(x, 107, 123, OsmaraBlocks.IMP_HAZARD);
		}

		for (int x : new int[] {398, 408, 413}) {
			c.set(x, 111, 124, OsmaraBlocks.IMP_LIGHT);
			Works.light(c, x, 109, 124, 10);
		}
	}

	private static void south(Canvas c) {
		Paint wall = Works.concrete(95);
		c.fill(394, 104, 125, 419, 111, 134, wall);

		// Over the cliff: a sloping foot, buttresses down to the rock.
		for (int x = 394; x <= 419; x++) {
			c.down(x, 103, 134, Works.concrete(96));

			if (x % 5 == 0) {
				for (int k = 0; k < 4; k++) {
					c.down(x, 109 - k * 4, 135 + k, Works.concrete(97));
					c.set(x, 110 - k * 4, 135 + k, OsmaraBlocks.FORT.stairs(Direction.NORTH));
				}
			}
		}

		for (int z = 126; z <= 134; z++) {
			c.down(419, 103, z, Works.concrete(96));
		}

		// The garage in the west, the power room in the east.
		Works.hollow(c, 395, 106, 126, 407, 110, 133, Canvas.worn(98, 0.15F, OsmaraBlocks.DECK_PLATE, OsmaraBlocks.FORT_CONCRETE_STAINED), Works.concrete(99));
		Works.hollow(c, 409, 106, 126, 418, 110, 133, FortWalls.METAL_FLOOR, Works.panels(100, true));
		Works.lining(c, 409, 106, 126, 418, 110, 133, Works.panels(101, true), Works.panels(102, false), Works.panels(103, true));
		Face north = new Face(c, 419, 125, Direction.WEST, Direction.NORTH);

		// Two wide doors, their shutters rolled up (one hangs half down).
		for (int x : new int[] {397, 402}) {
			c.clear(x, 106, 125, x + 3, 109, 125);
			c.fill(x, 110, 125, x + 3, 110, 125, OsmaraBlocks.HULL_YELLOW);
			c.fill(x - 1, 106, 125, x - 1, 110, 125, OsmaraBlocks.IMP_PANEL_DARK);
			c.fill(x + 4, 106, 125, x + 4, 110, 125, OsmaraBlocks.IMP_PANEL_DARK);
		}

		c.fill(402, 108, 125, 405, 109, 125, OsmaraBlocks.HULL_YELLOW);
		c.fill(402, 108, 125, 405, 108, 125, OsmaraBlocks.IMP_HAZARD);
		north.doorway(6, 7, 106, 3, 1);
		c.clear(408, 106, 131, 408, 108, 131);
		c.set(408, 109, 131, OsmaraBlocks.IMP_STRIP);
		c.fill(409, 107, 125, 410, 108, 125, Blocks.IRON_BARS);

		// Beams and lamps.
		for (int x = 397; x <= 407; x += 3) {
			c.fill(x, 110, 126, x, 110, 133, OsmaraBlocks.STEEL.topSlab());
		}

		for (int x : new int[] {398, 404}) {
			c.set(x + 1, 111, 129, OsmaraBlocks.IMP_LIGHT);
			c.set(x + 1, 111, 130, OsmaraBlocks.IMP_LIGHT);
			Works.light(c, x + 1, 109, 130, 11);
		}

		Works.light(c, 413, 109, 130, 9);
		c.set(413, 111, 130, OsmaraBlocks.IMP_LIGHT);

		// Slits over the cliff.
		for (int x : new int[] {397, 402, 406, 411, 416}) {
			c.fill(x, 109, 134, x + 1, 109, 134, Blocks.IRON_BARS);
		}

		// The roof is a deck of its own: kerb, vents, a skylight over each room.
		c.fill(394, 111, 125, 419, 111, 134, Canvas.worn(104, 0.16F, OsmaraBlocks.FORT_CONCRETE, OsmaraBlocks.FORT_CONCRETE_STAINED, OsmaraBlocks.GRATING));
		c.set(399, 111, 129, OsmaraBlocks.IMP_LIGHT);
		c.set(405, 111, 129, OsmaraBlocks.IMP_LIGHT);
		c.set(413, 111, 130, OsmaraBlocks.IMP_LIGHT);
		c.fill(395, 112, 123, 420, 112, 123, (x, y, z) -> x % 5 == 0 ? OsmaraBlocks.FORT_CONCRETE.state() : x % 5 == 3 ? null : OsmaraBlocks.FORT.slab());
		c.fill(394, 112, 134, 419, 112, 134, (x, y, z) -> x % 5 == 0 ? OsmaraBlocks.FORT_CONCRETE.state() : OsmaraBlocks.FORT.slab());
		c.fill(419, 112, 126, 419, 112, 133, OsmaraBlocks.FORT.slab());
		c.fill(400, 111, 131, 402, 111, 132, Blocks.TINTED_GLASS);
		c.walls(399, 112, 130, 403, 112, 133, OsmaraBlocks.FORT.slab());

		// The shaft of the cable duct, in the power room's corner.
		c.clear(412, 104, 126, 412, 105, 126);
		c.set(412, 105, 126, Blocks.AIR.defaultBlockState());
		Building.ladder(c, 412, 99, 125, Direction.NORTH, 105);
		c.clear(412, 106, 126, 412, 107, 126);
	}

	// --- The crane -----------------------------------------------------------------------------------

	/** Two rails high over the yard's long sides, between them the bridge with the magnet. */
	private static void crane(Canvas c) {
		for (int x : new int[] {391, 403, 415}) {
			c.fill(x, 114, 101, x, 118, 101, Works.concrete(105));
			c.set(x, 118, 100, OsmaraBlocks.FORT.stairs(Direction.SOUTH, true));
		}

		for (int x : new int[] {395, 405, 420}) {
			c.fill(x, 112, 123, x, 118, 123, Works.concrete(106));
			c.set(x, 118, 124, OsmaraBlocks.FORT.stairs(Direction.NORTH, true));
		}

		for (int x = 390; x <= 421; x++) {
			boolean joint = x % 6 == 0;
			c.set(x, 119, 101, joint ? OsmaraBlocks.HULL_YELLOW : OsmaraBlocks.IMP_PANEL_DARK);
			c.set(x, 119, 123, joint ? OsmaraBlocks.HULL_YELLOW : OsmaraBlocks.IMP_PANEL_DARK);
			c.set(x, 120, 101, OsmaraBlocks.STEEL.slab());
			c.set(x, 120, 123, OsmaraBlocks.STEEL.slab());
		}

		for (int z = 104; z <= 120; z += 4) {
			c.prop("gantry_beam_4", 406.7, 120.4, z, 90, 0);
			c.prop("gantry_beam_4", 409.3, 120.4, z, 90, 0);
		}

		for (int z : new int[] {101, 123}) {
			c.fill(406, 121, z, 409, 121, z, OsmaraBlocks.HULL_YELLOW);
			c.set(405, 121, z, OsmaraBlocks.IMP_HAZARD);
			c.set(410, 121, z, OsmaraBlocks.IMP_HAZARD);
		}

		// The trolley.
		c.fill(406, 122, 110, 409, 122, 113, OsmaraBlocks.STEEL.slab());
		c.fill(407, 122, 111, 408, 122, 112, OsmaraBlocks.HULL_YELLOW);
	}
}
