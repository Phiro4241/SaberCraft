package com.phiro.sabercraft.planet.area.town;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Phase 34: the ship in the hall: 25 long, bows to the sea, half of it cut up already. Its north side still has its plates, towards the pad
 * one looks through the frames into cabins somebody has moved into. {@code town.dock.weld.1..4}: where the torches are at work.
 */
final class DockShip {
	private static final double MIDDLE = 201.5;
	private static final int BOTTOM = 81;

	private DockShip() {
	}

	/** Half the ship's width at a height over its keel, and how much of it is left towards the bows. */
	private static double half(int x, int y) {
		double[] table = {1.4, 2.7, 3.3, 3.6, 3.7, 3.75, 3.8};
		double w = table[Math.clamp(y - BOTTOM, 0, 6)];

		if (x > 325) {
			double t = (x - 325) / (8.6 + (y - BOTTOM) * 0.28);
			w *= Math.max(0.0, 1.0 - t * t);
		} else if (x < 309) {
			w *= 0.86;
		}

		return w;
	}

	static void build(Canvas c) {
		plates(c);

		for (int x = 309; x <= 325; x += 2) {
			int kind = x < 315 ? 0 : x == 317 || x == 321 ? 2 : x == 323 ? 3 : x == 319 ? 1 : 0;
			c.prop("ship_frame", x + 0.5, BOTTOM, MIDDLE, -90.0F, kind | (x % 4 == 1 ? 4 : 0));
		}

		for (int x = 309; x <= 331; x += 4) {
			c.prop("keel_block", x + 0.5, 80, MIDDLE, 90.0F, x);
		}

		for (int x = 311; x <= 327; x += 8) {
			c.prop("shore_prop", x + 0.5, 80, 205.9, 0.0F, x);
		}

		cabins(c);
		around(c);
	}

	private static void plates(Canvas c) {
		for (int x = 308; x <= 334; x++) {
			for (int y = BOTTOM; y <= BOTTOM + 6; y++) {
				double w = half(x, y);

				if (w < 0.6 && x < 330) {
					continue;
				}

				float r = Noise.hash(x, y, 201, 17);
				BlockState plate = y <= BOTTOM + 1 ? (r < 0.3F ? OsmaraBlocks.BARNACLE_STONE : OsmaraBlocks.HULL_RED).state()
						: y == BOTTOM + 2 ? (r < 0.25F ? OsmaraBlocks.HULL_RUST : OsmaraBlocks.HULL_RED).state()
								: (r < 0.14F ? OsmaraBlocks.HULL_RUST : r < 0.22F ? OsmaraBlocks.HULL_GREY : OsmaraBlocks.HULL_WHITE).state();
				int north = (int) Math.floor(MIDDLE - w - 0.25);
				int south = (int) Math.floor(MIDDLE + w + 0.25);
				// Torn along a rising line: most is gone in the middle.
				double gone = DockKit.NOISE.fbm(x * 1.3, y * 1.6, 5.0, 2) * 2.0;
				boolean northStays = y <= BOTTOM + 5 + gone || x > 328 || x < 312;
				double edge = x < 313 ? 6 - (x - 308) * 0.9 : x > 326 ? (x - 325) * 1.5 : 0.4;
				boolean southStays = y - BOTTOM <= edge + gone;

				if (northStays) {
					c.set(x, y, north, plate);
				}

				if (southStays) {
					c.set(x, y, south, plate);
				}

				if (y == BOTTOM) {
					for (int z = north + 1; z < south; z++) {
						if (Noise.hash(x, y, z, 18) < 0.9F) {
							c.set(x, y, z, OsmaraBlocks.HULL_RED);
						}
					}
				}

				// The stern is closed, with two holes where the engines were.
				if (x == 308) {
					for (int z = north + 1; z < south; z++) {
						boolean hole = (z == 199 || z == 200 || z == 203 || z == 204) && (y == BOTTOM + 3 || y == BOTTOM + 4);
						c.set(x, y, z, hole ? DockKit.AIR : plate);
					}
				}
			}
		}

		// The stem.
		for (int y = BOTTOM; y <= BOTTOM + 7; y++) {
			int x = 332 + (y - BOTTOM) / 3;
			c.set(x, y, 201, OsmaraBlocks.HULL_RUST);
			c.set(x, y, 202, y > BOTTOM + 3 ? OsmaraBlocks.HULL_RUST.state() : OsmaraBlocks.HULL_RED.state());
		}

		// A strip of the teal line she had, along what is left.
		for (int x = 309; x <= 333; x++) {
			for (int z = 197; z <= 206; z++) {
				if (OsmaraBlocks.cubeOf(c.get(x, BOTTOM + 4, z)) == OsmaraBlocks.HULL_WHITE) {
					c.set(x, BOTTOM + 4, z, OsmaraBlocks.HULL_TEAL);
				}
			}
		}
	}

	private static void cabins(Canvas c) {
		int y = 85;
		// The lower deck, as far as it still lies.
		c.fill(309, y - 1, 198, 318, y - 1, 204, (x, yy, z) -> x > 315 && Noise.hash(x, yy, z, 21) < 0.4F ? null
				: Noise.hash(x, yy, z, 22) < 0.12F ? OsmaraBlocks.GRATING.state() : OsmaraBlocks.DRIFTWOOD.full());
		// Bulkheads.
		c.fill(309, y, 198, 309, y + 2, 204, (x, yy, z) -> z == 201 && yy < y + 2 ? null : OsmaraBlocks.HULL_WHITE.state());
		c.fill(314, y, 198, 314, y + 2, 204, (x, yy, z) -> z == 203 && yy < y + 2 || yy == y + 2 && z > 202 ? null : OsmaraBlocks.HULL_WHITE.state());
		// Someone lives here till she is gone.
		c.prop("bed_bunk", 310.6, y, 199.4, 0.0F, 3);
		c.prop("photos", 313.5, y + 1.0, 200.5, 90.0F, 5);
		c.prop("chest", 313.2, y, 198.7, 0.0F, 1);
		c.prop("table_low", 311.8, y, 202.4, 0.0F, 2);
		c.prop("cups", 311.7, y + 0.42, 202.4, 30.0F, 0);
		c.prop("cushions", 312.9, y, 203.5, 0.0F, 2);
		c.prop("shelf_books", 310.5, y + 1.3, 203.0, -90.0F, 4);
		c.prop("curtain", 312.0, y + 0.2, 198.5, 0.0F, 4);
		Building.lamp(c, "lantern", 312.1, y + 0.42, 202.6, 0.0F, 1);
		c.prop("stove_small_off", 316.4, y, 198.8, 0.0F, 0);
		c.prop("crate_open", 317.4, y, 199.2, 14.0F, 2);
		c.prop("sacks", 315.7, y, 201.2, 80.0F, 1);
		c.mark("town.dock.ship", 312.5, y, 201.2, -20);
		c.mark("town.dock.weld.2", 315.5, y, 203.5, 0);
	}

	private static void around(Canvas c) {
		// Steps to the cabins.
		DockKit.flight(c, 320, 80, 206, Direction.WEST, 5, 1, OsmaraBlocks.DRIFTWOOD, null);
		c.fill(314, 84, 205, 315, 84, 206, OsmaraBlocks.DRIFTWOOD.full());
		c.clear(314, 85, 204, 315, 87, 206);
		c.prop("catwalk_leg", 314.6, 80.2, 206.6, 0.0F, 2);
		// A scaffold at the bows.
		c.prop("catwalk_4", 326.0, 83.8, 206.0, 0.0F, 1);
		c.prop("catwalk_leg", 324.2, 80, 206.0, 0.0F, 0);
		c.prop("catwalk_leg", 327.8, 80, 206.0, 0.0F, 1);
		c.prop("ladder_leaning", 329.0, 80, 206.4, 90.0F, 1);
		// The crane under the ceiling on its two rails, a plate in its hook.
		c.fill(306, 90, 198, 333, 90, 198, (x, yy, z) -> c.isAir(x, yy, z) ? OsmaraBlocks.HULL_YELLOW.state() : null);
		c.fill(306, 90, 206, 333, 90, 206, (x, yy, z) -> c.isAir(x, yy, z) ? OsmaraBlocks.HULL_YELLOW.state() : null);
		DockKit.girder(c, 322.5, 90.4, 198.4, 322.5, 90.4, 206.2, 1, 0, false, false);
		c.prop("crane_hook", 322.5, 89.0, 204.2, 0.0F, 1);
		c.prop("hull_segment", 322.5, 83.2, 204.2, 12.0F, 0);
		DockKit.line(c, "span_wire", 322.5, 87.7, 204.2, 321.2, 86.3, 204.5);
		DockKit.line(c, "span_wire", 322.5, 87.7, 204.2, 323.7, 86.3, 203.9);
		// What came out of her.
		c.prop("engine_nacelle", 306.6, 80, 200.0, 200.0F, 1);
		c.prop("engine_nacelle", 307.2, 80, 204.4, 165.0F, 0);
		c.prop("propeller", 330.4, 80, 207.4, 30.0F, 2);
		c.prop("scrap_big", 320.2, 80, 199.2, 40.0F, 5);
		c.prop("hull_segment", 333.0, 80, 199.3, 70.0F, 1);
		c.prop("gas_bottles", 324.6, 80, 208.6, 180.0F, 0);
		c.prop("canisters", 317.6, 80, 207.6, 20.0F, 1);
		c.prop("anchor_big", 332.6, 80, 206.2, 150.0F, 1);
		c.prop("chain_big", 330.6, 80, 204.6, 60.0F, 0);
		c.prop("workbench", 323.0, 80, 197.5, 0.0F, 1);
		c.prop("tool_rack", 325.4, 81.4, 197.5, 0.0F, 7);
		c.prop("crate_stack", 328.0, 80, 197.7, 0.0F, 1);
		c.prop("drum", 318.6, 80, 197.6, 0.0F, 1);
		c.prop("hull_segment", 312.2, 80, 197.6, 0.0F, 1);
		Building.lamp(c, "floodlight", 305.6, 80, 198.0, -55.0F, 0);
		Building.lamp(c, "lamp_cage", 320.5, 84.0, 197.5, 0.0F, 0);
		Building.lamp(c, "lamp_cage", 329.5, 84.0, 197.5, 0.0F, 1);
		Building.lamp(c, "lamp_cage", 310.5, 88.0, 198.5, 0.0F, 2);
		Building.lamp(c, "lantern_hung", 327.5, 89.0, 204.0, 0.0F, 0);
		Building.run(c, "pipe", 4, Direction.SOUTH, new int[] {305, 87, 197}, new int[] {334, 87, 197});
		// What light falls in from the bays.
		for (int x = 307; x <= 333; x += 5) {
			Building.light(c, x, 86, 207, 11);
			Building.light(c, x, 82, 199, 9);
			Building.light(c, x, 89, 200, 9);
		}

		c.mark("town.dock.weld.1", 321.5, 80, 206.5, 200);
		c.mark("town.dock.weld.3", 326.5, 84, 206.0, 180);
		c.mark("town.dock.weld.4", 330.5, 80, 203.8, 100);
		c.mark("town.dock.hall", 318.5, 80, 208.5, 180);
		c.zone("in.dock.hall", 304, 79, 196, 336, 93, 208, false);
	}
}
