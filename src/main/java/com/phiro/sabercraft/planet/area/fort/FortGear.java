package com.phiro.sabercraft.planet.area.fort;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.fort.Works.Face;

/** Phase 34: the fort's machines: the portal crane that lifts crates over the wall, the service yard's generator house and droid shed, what stands on the roofs. */
final class FortGear {
	/** Where the crane's crate stands: in the loading yard, high over the wall, on the store's floor. */
	static final double[] LIFT_LOW = {376.5, 105, 91.5};
	static final double[] LIFT_IN = {395.0, 106, 91.5};
	private static final Paint YELLOW = (x, y, z) -> (Math.floorMod(x, 6) == 0 ? OsmaraBlocks.IMP_PANEL_DARK : Noise.hash(x, y, z, 202) < 0.13F ? OsmaraBlocks.HULL_RUST : OsmaraBlocks.HULL_YELLOW).state();

	private FortGear() {
	}

	static void build(Canvas c, Lamps l) {
		portal(c);
		service(c, l);
		roofs(c, l);
	}

	// --- The portal crane ----------------------------------------------------------------------------

	private static void portal(Canvas c) {
		// Two pairs of legs in the loading yard, a trestle on the store's lid; the beams reach from one to the other.
		for (int x : new int[] {370, 380}) {
			c.line(x + 0.5, 105.5, 88.5, x + 0.5, 121.5, 89.5, 0.62, YELLOW);
			c.line(x + 0.5, 105.5, 94.5, x + 0.5, 121.5, 93.5, 0.62, YELLOW);
			c.fill(x, 105, 88, x, 105, 88, OsmaraBlocks.IMP_HAZARD);
			c.fill(x, 105, 94, x, 105, 94, OsmaraBlocks.IMP_HAZARD);
			c.fill(x - 1, 105, 88, x + 1, 105, 88, OsmaraBlocks.IMP_HAZARD);
			c.fill(x - 1, 105, 94, x + 1, 105, 94, OsmaraBlocks.IMP_HAZARD);
			c.fill(x, 114, 89, x, 114, 93, OsmaraBlocks.STEEL.full());
			c.fill(x, 121, 89, x, 121, 93, OsmaraBlocks.HULL_YELLOW);
		}

		for (int z : new int[] {88, 94}) {
			c.fill(399, 118, z, 399, 121, z, YELLOW);
			c.set(398, 118, z, OsmaraBlocks.STEEL.stairs(Direction.EAST));
			c.set(400, 118, z, OsmaraBlocks.STEEL.stairs(Direction.WEST));
		}

		c.fill(399, 121, 88, 399, 121, 94, OsmaraBlocks.HULL_YELLOW);

		for (int z : new int[] {89, 93}) {
			c.fill(368, 122, z, 400, 122, z, YELLOW);
			c.fill(368, 123, z, 400, 123, z, OsmaraBlocks.STEEL.slab());

			for (int x = 370; x < 398; x += 4) {
				c.set(x, 121, z, OsmaraBlocks.STEEL.stairs(Direction.WEST, true));
				c.set(x + 3, 121, z, OsmaraBlocks.STEEL.stairs(Direction.EAST, true));
			}
		}

		c.fill(368, 122, 89, 368, 122, 93, OsmaraBlocks.HULL_YELLOW);
		c.fill(400, 122, 89, 400, 122, 93, OsmaraBlocks.HULL_YELLOW);

		// The driver's cabin hangs at the nearer leg; nobody sits in it.
		c.fill(381, 117, 94, 383, 120, 96, OsmaraBlocks.IMP_PANEL_DARK);
		c.clear(382, 118, 95, 382, 119, 95);
		c.fill(381, 118, 95, 381, 119, 95, Blocks.TINTED_GLASS);
		c.fill(382, 118, 96, 382, 119, 96, Blocks.TINTED_GLASS);
		c.fill(382, 118, 94, 382, 119, 94, Blocks.TINTED_GLASS);
		c.fill(381, 121, 94, 381, 122, 94, OsmaraBlocks.IMP_PANEL_DARK);

		trolley(c, 376.5);
		c.prop("fort_lift", LIFT_LOW[0], LIFT_LOW[1], LIFT_LOW[2], 0, 0);
		cables(c, LIFT_LOW);
		c.prop("fort_lever", 378.6, 105, 95.9, 180, 0);
		Building.run(c, "cable", 0, Direction.SOUTH, new int[] {380, 105, 95}, new int[] {380, 113, 95});
	}

	/** The trolley on the beams, its middle at {@code x}. */
	static void trolley(Canvas c, double x) {
		int x0 = (int) Math.floor(x - 1.5);
		c.fill(x0, 123, 89, x0 + 2, 123, 93, OsmaraBlocks.STEEL.full());
		c.fill(x0, 124, 90, x0 + 1, 124, 92, OsmaraBlocks.HULL_YELLOW);
		c.set(x0 + 2, 124, 91, OsmaraBlocks.STEEL.slab());
	}

	static void cables(Canvas c, double[] foot) {
		for (double y = foot[1] + 4.1; y < 119.0; y += 7.0) {
			c.prop("fort_magnet_cable", foot[0], Math.min(y, 116.0), foot[2], 0, 0);
		}
	}

	// --- The service yard ----------------------------------------------------------------------------

	private static void service(Canvas c, Lamps l) {
		Paint wall = Works.concrete(201);
		Paint rock = Works.rock(3);

		// The generator house: a box of concrete with louvres; it hums, warm air stands over it.
		c.fill(385, 103, 73, 391, 108, 78, wall);
		c.fill(385, 103, 73, 391, 103, 78, OsmaraBlocks.FORT_CONCRETE_STAINED);
		c.clear(386, 104, 74, 390, 107, 77);
		c.clear(388, 104, 78, 389, 106, 78);
		c.fill(387, 104, 78, 387, 107, 78, OsmaraBlocks.IMP_PANEL_DARK);
		c.fill(390, 104, 78, 390, 107, 78, OsmaraBlocks.IMP_PANEL_DARK);
		c.fill(388, 107, 78, 389, 107, 78, OsmaraBlocks.IMP_HAZARD);
		c.fill(391, 105, 75, 391, 106, 76, Blocks.IRON_BARS);
		c.fill(385, 106, 75, 385, 106, 76, Blocks.IRON_BARS);
		c.fill(385, 109, 73, 391, 109, 78, (x, y, z) -> x == 385 || x == 391 || z == 73 || z == 78 ? OsmaraBlocks.FORT.slab() : null);

		for (int x = 385; x <= 391; x++) {
			for (int z = 73; z <= 78; z++) {
				c.down(x, 102, z, x == 391 || z == 73 ? wall : rock);
			}
		}

		c.prop("generator", 387.6, 104, 75.2, 0, 1);
		c.prop("machine_tall", 389.9, 104, 75.0, 90, 1);
		c.prop("gas_bottles", 390.0, 104, 76.9, 90, 0);
		l.alarm(386.0, 106.0, 79.5, 0);
		c.prop("junction_box", 390.5, 104.6, 79.5, 0, 2);
		c.prop("exhaust", 392.5, 106.2, 74.5, -90, 1);
		c.prop("vent_roof", 387.0, 109, 75.5, 0, 0);
		c.prop("vent_roof", 389.4, 109, 75.2, 0, 2);
		c.prop("fort_transformer", 386.2, 104, 80.0, 0, 0);
		Works.light(c, 388, 106, 76, 9);

		// The shed of the watching droids: a roof of corrugated steel on frames, open to the south, straw under it as in a kennel.
		for (int x = 393; x <= 399; x++) {
			for (int z = 76; z <= 80; z++) {
				c.down(x, 102, z, x == 399 || z == 76 ? wall : rock);
				c.set(x, 103, z, OsmaraBlocks.DECK_PLATE);
				c.clear(x, 104, z, x, 108, z);
				c.set(x, z < 78 ? 107 : 108, z, z < 78 ? OsmaraBlocks.STEEL.topSlab() : OsmaraBlocks.STEEL.slab());
			}
		}

		// (Two of its sheets are gone, a tarp was never found: from above one looks in upon the cradles.)
		c.clear(394, 107, 77, 397, 108, 79);
		c.fill(393, 104, 76, 399, 107, 76, Works.panels(203, false));
		c.fill(399, 104, 76, 399, 107, 80, Works.panels(204, false));
		c.fill(399, 105, 78, 399, 106, 79, Blocks.IRON_BARS);
		c.fill(393, 104, 76, 393, 107, 77, Works.panels(204, false));
		c.fill(393, 104, 80, 393, 107, 80, OsmaraBlocks.IMP_PANEL_DARK);
		c.fill(399, 104, 80, 399, 107, 80, OsmaraBlocks.IMP_PANEL_DARK);
		c.fill(396, 104, 80, 396, 107, 80, OsmaraBlocks.IMP_PANEL_DARK);

		for (int i = 0; i < 3; i++) {
			c.prop("fort_cradle", 394.6 + i * 1.7, 104, 77.7, 0, i == 0 ? 1 : 2 * i);
		}

		c.prop("fort_grille", 395.0, 104, 80.7, 0, 0);
		c.prop("fort_grille", 398.0, 104, 80.7, 0, 0);
		Works.light(c, 395, 106, 79, 10);

		c.prop("droid_bench", 401.6, 104, 81.0, -90, 3);
		c.prop("sign_board", 397.9, 106.4, 81.3, 0, 7);

		// What a yard gathers.
		c.prop("crate_stack", 386.9, 104, 83.2, 90, 1);
		c.prop("crate_imperial", 385.6, 104, 84.3, 0, 1);
		c.prop("fuel_tank", 393.0, 104, 83.6, 0, 2);
		c.prop("drum", 402.4, 104, 84.2, 0, 1);
		c.prop("scrap_heap", 400.0, 104, 83.0, 30, 7);
		c.prop("power_pole", 398.6, 104, 82.6, 90, 1);

		// Its edge over the cliff: a kerb with bars.
		for (int x = 392; x <= 404; x++) {
			for (int z = 74; z <= 84; z++) {
				boolean ground = !c.open(x, 103, z) && c.isAir(x, 104, z);

				if (ground && (c.open(x + 1, 103, z) || c.open(x, 103, z - 1)) && c.top(x, z - 1, 120) < 103 + (c.open(x + 1, 103, z) ? 99 : 0)) {
					c.set(x, 104, z, (x + z) % 4 == 0 ? OsmaraBlocks.FORT.wall : Blocks.IRON_BARS);
				}
			}
		}

		Face north = new Face(c, 405, 85, Direction.WEST, Direction.NORTH);
		l.spot(399.5, 108.4, 84.5, 180, 11);
		north.prop("vent_wall", 2, 105.3, 1);
		north.prop("fan_wall", 12, 107.4, 2);
		Building.run(c, "pipe", 2, Direction.NORTH, new int[] {404, 104, 84}, new int[] {404, 110, 84}, new int[] {399, 110, 84});
	}

	// --- The roofs -----------------------------------------------------------------------------------

	private static void roofs(Canvas c, Lamps l) {
		gateRoof(c, l);
		southRoof(c);
		cornerRoof(c, l);

		// The store's lid.
		c.prop("vent_roof", 391.0, 118, 96.6, 0, 1);
		c.prop("air_unit", 398.0, 118, 96.6, 90, 2);
		c.prop("crate_metal", 391.0, 118, 91.0, 80, 1);
		c.prop("antenna", 391.0, 118, 85.6, 0, 1);

		// The bay of the control room lights the gate's arch.
		for (int z : new int[] {107, 112, 117}) {
			l.spot(396.5, 111.2, z + 0.5, -90, 11);
		}

		// A banner on both sides of the arch, one on the tower's foot.
		c.prop("fort_banner", 394.5, 110.3, 107.9, -90, 1);
		c.prop("fort_banner", 394.5, 110.3, 117.2, -90, 2);
	}

	private static void gateRoof(Canvas c, Lamps l) {
		c.prop("fort_turret", 389.0, 118, 107.5, 90, 1);
		c.prop("dish", 387.2, 118, 119.6, 200, 0);
		c.prop("antenna", 384.8, 118, 119.6, 0, 0);
		c.prop("air_unit", 386.0, 118, 111.4, 90, 4);
		c.prop("air_unit", 386.0, 118, 116.2, 90, 1);
		c.prop("vent_roof", 391.4, 118, 104.8, 0, 2);
		c.prop("vent_roof", 384.9, 118, 104.8, 0, 1);

		for (int z : new int[] {106, 118}) {
			l.search(382.6, 121, z + 0.5, 90, 12);
		}

		// The Empire's sign between the pylons, a lamp under it, old arms on the masonry beside it.
		c.prop("fort_wheel", 380.5, 113.1, 112.5, 90, 0);
		Works.light(c, 380, 111, 112, 13);
		Building.span(c, "span_cable", 385.0, 124.5, 119.6, 392.0, 123.6, 90.0, 3);
	}

	/** Two rows of slanting roof lights over the hall in the south, tanks and vents between them. */
	private static void southRoof(Canvas c) {
		c.fill(399, 112, 130, 403, 112, 133, Blocks.AIR);
		c.fill(400, 111, 131, 402, 111, 132, OsmaraBlocks.FORT_CONCRETE);

		for (int row = 0; row < 2; row++) {
			int z = 126 + row * 4;

			for (int x = 396; x <= 405; x++) {
				boolean end = x == 396 || x == 405;
				boolean post = (x - 396) % 3 == 0;
				c.set(x, 112, z, post ? OsmaraBlocks.IMP_PANEL_DARK.state() : Blocks.TINTED_GLASS.defaultBlockState());
				c.set(x, 113, z, OsmaraBlocks.STEEL.slab());
				c.set(x, 112, z + 1, OsmaraBlocks.FORT_CONCRETE);
				c.set(x, 113, z + 1, OsmaraBlocks.STEEL.stairs(Direction.NORTH));
				c.set(x, 112, z + 2, end ? OsmaraBlocks.FORT.stairs(Direction.NORTH) : OsmaraBlocks.STEEL.stairs(Direction.NORTH));
			}

			Works.light(c, 400, 112, z - 1, 9);
		}

		c.prop("water_tank", 417.0, 112, 131.8, 0, 1);
		c.prop("air_unit", 410.6, 112, 132.4, 0, 3);
		c.prop("air_unit", 412.6, 112, 132.4, 0, 3);
		c.prop("vent_roof", 408.4, 112, 126.8, 0, 0);
		c.prop("vent_roof", 414.6, 112, 129.0, 0, 2);
		c.prop("crate_stack", 416.6, 112, 126.6, 90, 2);
	}

	/** The corner tower: half of its old clay roof still stands behind the watch's platform of steel. */
	private static void cornerRoof(Canvas c, Lamps l) {
		c.fill(383, 118, 128, 394, 118, 135, Blocks.AIR);
		Building.Roof clay = new Building.Roof(OsmaraBlocks.ROOF_CLAY, Works.old(210, 0), OsmaraBlocks.DRIFTWOOD, 1, 1.0, 0.1, 83);
		Building.roof(c, 383, 128, 394, 136, (x, z) -> Math.min(Math.min(x - 382, 395 - x), Math.min(137 - z, 6)), 117, clay);

		for (int x = 384; x <= 393; x++) {
			int high = Math.min(Math.min(x - 382, 395 - x), 6);

			for (int y = 118; y < 117 + high; y++) {
				c.set(x, y, 128, (y + x) % 5 == 0 ? OsmaraBlocks.IMP_PANEL.state() : Works.panels(211, true).at(x, y, 128));
			}
		}

		l.search(384.8, 118, 126.4, 60, 11);
		c.prop("dish", 391.6, 118, 124.4, 90, 2);
		c.prop("crate_small", 389.4, 118, 126.8, 10, 1);
		c.prop("fort_things", 389.4, 118.5, 126.8, 10, 3);
	}
}
