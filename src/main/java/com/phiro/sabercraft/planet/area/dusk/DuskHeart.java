package com.phiro.sabercraft.planet.area.dusk;

import static com.phiro.sabercraft.planet.area.dusk.Plans.DECK;
import static com.phiro.sabercraft.planet.area.dusk.Plans.GROUND;
import static com.phiro.sabercraft.planet.area.dusk.Plans.LOW;
import static com.phiro.sabercraft.planet.area.dusk.Plans.TOP;
import static com.phiro.sabercraft.planet.area.dusk.Plans.X;
import static com.phiro.sabercraft.planet.area.dusk.Plans.Z;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Loose;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.fort.Lamps;

/** Phase 34: what stands in the middle and below: the great hall with its rails, the reactor's nodes, the room on top, cells, laundry, pumps and stores. */
public final class DuskHeart {
	/** Where the reactor's five nodes stand (degrees), and how far out. */
	static final double[] NODES = {18.0, 90.0, 162.0, 234.0, 306.0};
	public static final double NODE = 15.7;
	public static final double ROD = 10.9;
	/** What holds the rails in the great hall: four anchors. */
	static final double[] ANCHORS = {45.0, 135.0, 225.0, 315.0};
	static final double ANCHOR = 12.3;
	static final double RAIL = 10.5;
	static final double RAIL_UP = 151.5;

	/** The way from the middle to a node (1 to 5): degrees, 0 is east, 90 south. */
	public static double nodeAngle(int n) {
		return NODES[n - 1];
	}

	private DuskHeart() {
	}

	static void build(Canvas c, Lamps lamps) {
		hall(c, lamps);
		reactor(c, lamps);
		observation(c, lamps);
		below(c, lamps);
		cells(c, lamps);
		laundry(c, lamps);
		pumps(c, lamps);
		service(c, lamps);
		drain(c, lamps);
	}

	private static void at(Canvas c, String id, double angle, double r, double y, double turn, int variant) {
		c.prop(id, Plans.x(angle, r), y, Plans.z(angle, r), Soft.yaw(angle + turn), variant);
	}

	// --- The great hall ------------------------------------------------------------------------------

	/** Where the keeper's cage hangs while nobody is in it. */
	public static final double CAGE_UP = 145.0;

	/** The cage, its foot at that height; 1: without its light. */
	static void cage(Canvas c, double y, int variant) {
		for (int i = 0; i < 8; i++) {
			double angle = i * 45.0;
			c.prop("dusk_cage", Plans.x(angle, 5.0), y, Plans.z(angle, 5.0), Soft.yaw(angle), variant);
		}

		c.prop("dusk_cage_lid", X, y + 6.0, Z, 0.0F, variant);
	}

	/** (In an overlay.) It does not hang under the ceiling any more. */
	static void cageGone(Canvas c) {
		for (int i = 0; i < 8; i++) {
			double angle = i * 45.0;
			Lamps.remove(c, Plans.x(angle, 5.0), CAGE_UP, Plans.z(angle, 5.0), 0);
		}

		Lamps.remove(c, X, CAGE_UP + 6.0, Z, 0);
	}

	private static void hall(Canvas c, Lamps lamps) {
		int y = GROUND;

		for (int i = 0; i < 16; i++) {
			at(c, "dusk_rail", 11.25 + i * 22.5, RAIL, RAIL_UP, 0, 0);
		}

		for (int i = 0; i < 4; i++) {
			for (int k = 0; k < 2; k++) {
				at(c, "dusk_rail", i * 90.0, 4.0 + k * 4.0 + 0.3, RAIL_UP, 90, 1);
			}
		}

		for (double angle : ANCHORS) {
			at(c, "dusk_anchor", angle, ANCHOR, y, 180, 0);
			at(c, "dusk_anchor_rod", angle, ANCHOR, y + 8.0, 0, 0);
		}

		cage(c, CAGE_UP, 1);

		// What it needs: probes in their racks, cables, tanks; behind these one can stand.
		for (double angle : new double[] {22.5, 67.5, 112.5, 157.5, 202.5, 247.5, 292.5, 337.5}) {
			int i = (int) (angle / 45.0);
			at(c, i % 2 == 0 ? "machine_tall" : "machine_block", angle, 13.4, y, 180, i);

			if (i % 2 == 1) {
				at(c, "dusk_crate", angle + 9.0, 13.0, y, 60, i);
			}
		}

		for (int i = 0; i < 8; i++) {
			double angle = i * 45.0;

			if (i % 2 == 0) {
				lamps.hang("fort_spot", 0, Plans.x(angle + 14.0, 14.4), y + 9.2, Plans.z(angle + 14.0, 14.4), Soft.yaw(angle + 194.0), 2.0, 1.0, 14);
			}
		}

		for (double angle : new double[] {30, 120, 210, 300}) {
			lamps.hang("fort_tube", 0, Plans.x(angle, 14.4), y + 3.4, Plans.z(angle, 14.4), Soft.yaw(angle + 180.0), 1.2, 0.0, 12);
			lamps.alarm(Plans.x(angle + 6.0, 14.4), y + 5.6, Plans.z(angle + 6.0, 14.4), Soft.yaw(angle + 186.0));
		}

		for (double angle : new double[] {80, 100, 260, 280}) {
			at(c, "fort_floor_cable", angle, 13.4, y, 100, 0);
		}

		Building.light(c, X, y + 9, Z, 11);

		for (int i = 0; i < 8; i++) {
			lamps.field((int) Plans.x(i * 45.0 + 22.5, 8.0), y + 5, (int) Plans.z(i * 45.0 + 22.5, 8.0), 14);
			lamps.field((int) Plans.x(i * 45.0, 13.4), y + 3, (int) Plans.z(i * 45.0, 13.4), 13);
			lamps.field((int) Plans.x(i * 45.0, 13.0), y + 9, (int) Plans.z(i * 45.0, 13.0), 13);
		}
	}

	// --- The reactor ---------------------------------------------------------------------------------

	private static void reactor(Canvas c, Lamps lamps) {
		int y = LOW;

		for (double angle : NODES) {
			at(c, "dusk_node", angle, NODE, y, 180, 0);
			at(c, "dusk_rod", angle, ROD, y, 0, 0);
			Building.light(c, Plans.x(angle, NODE - 1.4), y + 2.0, Plans.z(angle, NODE - 1.4), 13);
		}

		// Between them something to stand behind, waist high, chest high, high.
		for (int i = 0; i < 5; i++) {
			double angle = NODES[i] + 36.0;
			int kind = i % 3;

			if (Math.abs(angle - 60.0) < 9.0 || Math.abs(angle - 215.0) < 9.0) {
				angle += 14.0;
			}

			for (int k = 0; k < 2; k++) {
				double a = angle + (k == 0 ? -4.6 : 4.6);
				int x = (int) Math.floor(Plans.x(a, 13.2));
				int z = (int) Math.floor(Plans.z(a, 13.2));
				c.fill(x, y, z, x, y + (kind == 0 ? 0 : 1), z, OsmaraBlocks.FORT_CONCRETE);
				c.set(x, y + (kind == 0 ? 1 : 2), z, OsmaraBlocks.FORT.slab());
			}

			at(c, i % 2 == 0 ? "machine_tall" : "machine_block", angle, 16.4, y, 180, i);
		}

		at(c, "dusk_console", 0.0, 16.0, y, 180, 1);
		at(c, "dusk_console", 198.0, 16.0, y, 180, 2);

		c.prop("dusk_core_column", X, 120, Z, 0.0F);
		c.prop("dusk_core_column", X, 128, Z, 24.0F);

		for (int i = 0; i < 10; i++) {
			lamps.field((int) Plans.x(i * 36.0 + 9.0, 13.4), y + 3, (int) Plans.z(i * 36.0 + 9.0, 13.4), 13);
		}

		for (int up : new int[] {120, 124, 132, 134}) {
			c.prop("dusk_core_ring", X, up, Z, up * 9.0F);
		}

		// Light falls out of the pit and out of the core.
		for (int i = 0; i < 8; i++) {
			double angle = i * 45.0;
			Building.light(c, Plans.x(angle, 6.6), y + 1, Plans.z(angle, 6.6), 12);
			Building.light(c, Plans.x(angle, 6.6), 121, Plans.z(angle, 6.6), 13);
			Building.light(c, Plans.x(angle + 22.5, 13.6), y + 5, Plans.z(angle + 22.5, 13.6), 9);
		}

		for (double angle : new double[] {46, 118, 190, 262, 334}) {
			lamps.alarm(Plans.x(angle, 16.8), y + 5.4, Plans.z(angle, 16.8), Soft.yaw(angle + 180.0));
		}

		// A rail at the pit, with gaps where the rods stand; rungs down to a sill nobody sweeps.
		for (int k = 0; k < 72; k++) {
			double angle = k * 5.0;
			boolean near = false;

			for (double node : NODES) {
				near |= Math.abs(Math.floorMod((int) (angle - node) + 180, 360) - 180) < 8;
			}

			int x = (int) Math.floor(Plans.x(angle, 10.1));
			int z = (int) Math.floor(Plans.z(angle, 10.1));

			if (!near && c.isAir(x, y, z) && !c.isAir(x, y - 1, z) && !(angle > 268 && angle < 276)) {
				c.set(x, y, z, net.minecraft.world.level.block.Blocks.IRON_BARS);
			}
		}

		for (int x = 666; x <= 670; x++) {
			c.set(x, 123, 57, OsmaraBlocks.GRATING);
			c.set(x, 123, 58, OsmaraBlocks.GRATING);
		}

		Building.ladder(c, 667, 124, 57, Direction.SOUTH, LOW - 1);
	}

	// --- On top --------------------------------------------------------------------------------------

	/** The way out to her shuttle: which way it lies from the middle of the room (degrees). */
	static final double DECK_DOOR = 249.0;

	private static void steps(Canvas c, double angle) {
		Soft.way(c, X, Z, angle, 10.6, 12.6, 1.6, DECK + 1, DECK + 1, (px, py, pz) -> OsmaraBlocks.STEEL.full());
		Soft.way(c, X, Z, angle, 11.6, 14.6, 1.6, TOP, TOP + 2, Soft.AIR);
		Soft.way(c, X, Z, angle, 12.6, 13.6, 1.6, DECK + 1, DECK + 1, (px, py, pz) -> OsmaraBlocks.STEEL.slab());
		Soft.way(c, X, Z, angle, 13.6, 14.8, 1.6, DECK, DECK, (px, py, pz) -> OsmaraBlocks.STEEL.full());
		Soft.way(c, X, Z, angle, 13.6, 14.8, 1.6, DECK + 1, DECK + 2, Soft.AIR);
		Soft.way(c, X, Z, angle, 14.8, 16.0, 1.6, DECK, DECK, (px, py, pz) -> OsmaraBlocks.STEEL.slab());
		deckDoor(c, (px, py, pz) -> Blocks.STAINED_GLASS.lightBlue().defaultBlockState());
	}

	/** The leaf of that door ({@code Soft.AIR}: open). */
	static void deckDoor(Canvas c, Paint leaf) {
		Soft.way(c, X, Z, DECK_DOOR, 11.6, 12.6, 1.6, TOP, TOP + 2, leaf);
	}

	private static void observation(Canvas c, Lamps lamps) {
		int y = TOP;

		for (int i = 0; i < 6; i++) {
			double angle = 30.0 + i * 60.0;
			lamps.hang("dusk_ceiling", i % 2, Plans.x(angle, 6.6), y + 5.3, Plans.z(angle, 6.6), 0, 0, 1.0, i % 2 == 0 ? 11 : 10);
		}

		// Two chairs and a table before the great window to the south; tea is ready.
		c.prop("rug_round", X, y, Z + 6.6, 0.0F, 2);
		c.prop("dusk_tea_table", X, y, Z + 6.8, 0.0F);
		c.prop("dusk_tea_chair", X - 1.9, y, Z + 6.9, -80.0F);
		c.prop("dusk_tea_chair", X + 1.9, y, Z + 6.9, 80.0F);
		// Opposite, in the north, what it is all for.
		c.prop("dusk_core", X, y, Z - 7.4, 0.0F);
		DuskShaft.build(c);
		Building.light(c, X, y + 1, Z - 6.0, 10);
		at(c, "dusk_console", 238.0, 8.6, y, 180, 0);
		at(c, "dusk_console", 302.0, 8.6, y, 180, 2);
		at(c, "dusk_model", 195.0, 8.8, y, 0, 0);
		at(c, "dusk_case", 158.0, 9.6, y, 0, 0);
		at(c, "dusk_case", 22.0, 9.6, y, 0, 1);
		at(c, "dusk_plant", 140.0, 10.6, y, 0, 3);
		at(c, "dusk_plant", 56.0, 10.6, y, 0, 0);
		at(c, "dusk_plant", 216.0, 10.6, y, 0, 1);
		at(c, "dusk_sofa", 345.0, 10.0, y, 180, 3);
		at(c, "dusk_low_table", 345.0, 8.2, y, 0, 1);
		at(c, "dusk_lamp", 116.0, 9.8, y, 0, 0);
		Building.light(c, Plans.x(116.0, 9.8), y + 2, Plans.z(116.0, 9.8), 11);
		// A small frame on the floor by the window, turned to the wall.
		c.prop("found_photo", X - 4.8, y, Z + 10.8, 8.0F, 1);
		c.overlay("dusk.photo.turned", () -> {
			Loose.take(c, "found_photo", X - 4.8, y, Z + 10.8);
			c.prop("found_photo", X - 4.8, y, Z + 10.8, 184.0F, 1);
		});
		c.prop("dusk_waves", X + 5.8, y + 0.9, Z - 9.4, -30.0F);
		// In the north-west a door of glass, shut, with steps to where her shuttle stands.
		steps(c, DECK_DOOR);
		// Steps from the deck to the door.
		Soft.way(c, X, Z, 47.6, 10.6, 12.6, 1.6, DECK + 1, DECK + 1, (px, py, pz) -> OsmaraBlocks.STEEL.full());
		Soft.way(c, X, Z, 47.6, 11.0, 14.6, 1.6, TOP, TOP + 2, Soft.AIR);
		Soft.way(c, X, Z, 47.6, 12.6, 13.6, 1.6, DECK + 1, DECK + 1, (px, py, pz) -> OsmaraBlocks.STEEL.slab());
		Soft.way(c, X, Z, 47.6, 13.6, 14.8, 1.6, DECK, DECK, (px, py, pz) -> OsmaraBlocks.STEEL.full());
		Soft.way(c, X, Z, 47.6, 13.6, 14.8, 1.6, DECK + 1, DECK + 2, Soft.AIR);
		Soft.way(c, X, Z, 47.6, 14.8, 16.0, 1.6, DECK, DECK, (px, py, pz) -> OsmaraBlocks.STEEL.slab());

		for (double angle : new double[] {38.0, 57.0, 130.0, 230.0, 320.0}) {
			DuskGear.lamp(c, Plans.x(angle, 18.2), Plans.z(angle, 18.2), DECK);
		}
	}

	// --- Below ---------------------------------------------------------------------------------------

	private static void below(Canvas c, Lamps lamps) {
		int y = LOW;

		for (int i = 0; i < 9; i++) {
			double angle = 50.0 + i * 21.5;
			lamps.hang("dusk_ceiling", 2, Plans.x(angle, 22.6), y + 3.5, Plans.z(angle, 22.6), 0, 0, 1.0, i % 3 == 1 ? 9 : 12);
		}

		at(c, "dusk_crate", 76.0, 23.6, y, 90, 1);
		at(c, "dusk_crate", 80.0, 23.6, y, 80, 2);
		at(c, "dusk_trolley", 112.0, 23.5, y, 90, 2);
		at(c, "dusk_basket", 196.0, 23.6, y, 0, 0);
		at(c, "dusk_wheelchair", 170.0, 21.8, y, 90, 0);
		at(c, "machine_block", 152.0, 23.7, y, 180, 1);
	}

	private static void cells(Canvas c, Lamps lamps) {
		int y = LOW;
		lamps.hang("dusk_ceiling", 0, 639.6, y + 4.4, 67.0, 0, 0, 1.0, 12);
		lamps.hang("dusk_ceiling", 2, 639.6, y + 4.5, 61.6, 0, 0, 1.0, 11);
		lamps.hang("dusk_ceiling", 2, 639.6, y + 4.5, 72.4, 0, 0, 1.0, 11);

		for (double z : new double[] {61.8, 67.0, 72.4}) {
			// (The one in the middle hangs on no switch: it goes on when all the others are dead.)
			(z == 67.0 ? new Lamps(c) : lamps).hang("dusk_ceiling", 2, 632.4, y + 4.5, z, 0, 0, 1.0, z == 67.0 ? 13 : 12);
		}

		// Three white rooms with a wall of glass: a bed, a lamp that never goes out, a leaf on the wall.
		c.prop("dusk_cot", 630.6, y, 61.4, 0.0F, 0);
		c.prop("dusk_cot", 630.6, y, 66.6, 0.0F, 1);
		c.prop("dusk_cot", 630.6, y, 72.6, 180.0F, 0);
		c.prop("dusk_seat", 634.2, y, 60.4, 30.0F, 1);
		c.prop("dusk_pouf", 634.0, y, 65.8, 0.0F, 0);
		c.prop("dusk_plant", 634.6, y, 73.8, 0.0F, 2);
		c.prop("fort_tray", 633.0, y, 68.0, 20.0F, 0);
		DuskFit.wall(c, "fort_scratch", 632.0, y + 0.8, 67.4, Direction.WEST, 6);
		DuskFit.wall(c, "fort_tally", 632.4, y + 0.9, 67.0, Direction.NORTH, 1);
		DuskFit.wall(c, "drawings", 633.4, y + 1.0, 67.0, Direction.SOUTH, 2);
		DuskFit.wall(c, "dusk_picto", 632.4, y + 2.0, 72.0, Direction.SOUTH, 1);
		DuskFit.wall(c, "dusk_picto", 632.4, y + 2.0, 61.6, Direction.NORTH, 2);
		DuskFit.wall(c, "dusk_speaker", 633.0, y + 3.2, 61.6, Direction.WEST, 0);
		// The guard's corner.
		c.prop("dusk_reading", 641.6, y, 61.4, 90.0F);
		c.prop("found_ledger", 641.46, y + 0.797, 61.3, 94.0F, 0);
		c.prop("bench_note", 641.44, y + 0.792, 62.12, 84.0F, 0);
		c.prop("dusk_chair", 640.2, y, 61.6, -90.0F, 0);
		c.prop("fort_rack", 639.6, y, 73.8, 180.0F, 0);
		c.prop("dusk_plant", 638.0, y, 59.8, 0.0F, 0);
		DuskFit.wall(c, "dusk_camera", 640.0, y + 3.8, 64.0, Direction.NORTH, 0);
		DuskFit.wall(c, "fort_roster", 640.0, y + 1.2, 70.4, Direction.EAST, 0);
		lamps.alarm(642.5, y + 3.4, 70.0, 90);
	}

	private static void laundry(Canvas c, Lamps lamps) {
		int y = LOW;

		for (double[] spot : new double[][] {{615.0, 48.0}, {622.0, 48.0}, {618.6, 53.6}}) {
			lamps.hang("dusk_ceiling", 2, spot[0], y + 4.5, spot[1], 0, 0, 1.0, 13);
		}

		lamps.hang("dusk_ceiling", 2, 632.0, y + 2.5, 54.0, 0, 0, 0.6, 9);
		lamps.hang("dusk_ceiling", 2, 641.0, y + 2.5, 54.0, 0, 0, 0.6, 12);

		for (int i = 0; i < 5; i++) {
			c.prop("dusk_washer", 614.6 + i * 1.8, y, 45.6, 0.0F, i);
		}

		// Sheets on their lines, row behind row.
		c.prop("dusk_sheets", 618.0, y, 48.6, 0.0F, 0);
		c.prop("dusk_sheets", 622.4, y, 49.6, 8.0F, 5);
		c.prop("dusk_sheets", 617.4, y, 51.2, -4.0F, 3);
		c.prop("dusk_sheets", 621.8, y, 52.4, 0.0F, 9);
		c.prop("dusk_basket", 615.2, y, 47.6, 0.0F, 1);
		c.prop("dusk_basket", 624.6, y, 47.4, 0.0F, 2);
		c.prop("dusk_basket", 613.4, y, 54.6, 0.0F, 3);
		DuskFit.wall(c, "dusk_gowns", 616.4, y, 54.4, Direction.SOUTH, 0);
		DuskFit.wall(c, "dusk_gowns", 620.4, y, 54.4, Direction.SOUTH, 0);
		c.prop("dusk_slippers", 616.4, y, 55.4, 180.0F, 1);
		c.prop("dusk_slippers", 618.6, y, 55.4, 180.0F, 3);
		c.prop("dusk_slippers", 620.8, y, 55.4, 180.0F, 5);
		c.prop("dusk_slippers", 623.0, y, 55.4, 180.0F, 0);
		DuskFit.wall(c, "dusk_speaker", 614.0, y + 3.6, 49.4, Direction.WEST, 0);
		c.prop("dusk_trolley", 625.2, y, 51.6, 90.0F, 2);
	}

	private static void pumps(Canvas c, Lamps lamps) {
		int y = LOW;
		lamps.hang("dusk_ceiling", 0, 647.0, y + 6.4, 88.0, 0, 0, 2.0, 12);
		Building.light(c, 646, y + 2, 97, 7);
		Building.light(c, 646, GROUND + 3, 99, 8);
		c.prop("machine_tall", 642.6, y, 86.0, -90.0F, 0);
		c.prop("machine_tall", 642.4, y, 89.4, -90.0F, 1);
		c.prop("machine_block", 650.6, y, 90.4, 90.0F, 2);
		c.prop("fuel_tank", 647.6, y, 84.6, 0.0F, 0);
		c.prop("canisters", 651.2, y, 87.6, 0.0F, 1);
		DuskFit.wall(c, "pipe_valve", 645.0, y + 1.2, 86.0, Direction.NORTH, 1);
		DuskFit.wall(c, "fan_wall", 648.0, y + 3.2, 90.0, Direction.SOUTH, 0);
		DuskFit.wall(c, "junction_box", 646.0, y + 2.0, 88.0, Direction.WEST, 0);
		// The head outside, one side of it torn open.
		c.prop("dusk_slats", 646.0, GROUND + 1, 103.6, 0.0F, 1);
	}

	private static void service(Canvas c, Lamps lamps) {
		int y = LOW;

		for (double x : new double[] {703.0, 710.0}) {
			lamps.tube(x, y + 3.6, 88.5, 0, 12);
			lamps.tube(x, y + 3.6, 99.5, 180, 12);
		}

		lamps.tube(697.4, y + 2.4, 90.5, 0, 9);
		c.prop("fort_transformer", 703.6, y, 97.8, 180.0F);
		c.prop("generator", 706.0, y, 98.4, 180.0F, 0);
		c.prop("workbench", 709.0, y, 88.9, 0.0F, 0);
		DuskFit.wall(c, "tool_rack", 709.0, y + 1.0, 91.0, Direction.NORTH, 1);
		c.prop("dusk_crate", 712.0, y, 91.0, 30.0F, 1);
		c.prop("dusk_crate", 710.0, y, 97.8, 10.0F, 0);
		c.prop("dusk_wheelchair", 708.6, y, 97.4, 160.0F);
		c.prop("container", 703.0, y, 93.6, 0.0F, 0);
		c.prop("fuel_tank", 711.4, y, 98.4, 90.0F, 1);
		c.prop("fort_papers", 711.2, y + 1.5, 88.5, 0.0F, 0);
	}

	private static void drain(Canvas c, Lamps lamps) {
		int y = LOW;
		lamps.tube(666.5, y + 2.0, 96.0, -90, 8);
		lamps.tube(669.5, y + 2.0, 107.0, 90, 7);
		Building.run(c, "pipe", 7, Direction.WEST, new int[] {669, y + 2, 92}, new int[] {669, y + 2, 111});
		Building.run(c, "cable", 0, Direction.EAST, new int[] {666, y + 2, 99}, new int[] {666, y + 2, 110});
		c.prop("rubble", 667.0, y, 110.4, 0.0F, 0);
		c.prop("fort_soot", 668.4, y + 1.0, 111.4, 180.0F, 0);
	}
}
