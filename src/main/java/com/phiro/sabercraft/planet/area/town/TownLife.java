package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.TownKit.G;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;

/** Phase 34: what makes streets of the gaps between the houses: the well, the board, lamps, washing, cables, plants, places to stand about, the quarters' names. */
final class TownLife {
	private static final Direction N = Direction.NORTH;
	private static final Direction E = Direction.EAST;
	private static final Direction S = Direction.SOUTH;
	private static final Direction W = Direction.WEST;
	/** The six lamps the town looks after: x, y, z, yaw of the prop, where one stands to light it (x, z, yaw). */
	static final double[][] LAMPS = {{282.5, G + 1, 233.4, 0, 282.5, 234.8, 180}, {277.6, G + 1, 248.8, 90, 276.2, 248.6, -90}, {293.0, G, 262.6, 0, 293.0, 263.9, 180}, {271.6, G, 268.6, 90, 270.2, 268.6, -90},
			{279.6, G + 2, 296.0, 0, 279.2, 294.6, 0}, {262.4, G + 5, 240.6, 180, 262.2, 239.4, 0}};

	private TownLife() {
	}

	static void build(Canvas c) {
		square(c);
		lamps(c);
		alleys(c);
		bridge(c);
		lines(c);
		green(c);
		idle(c);
		zones(c);
	}

	private static void square(Canvas c) {
		int y = TownGround.SQUARE;

		// The well: a ring of dark stone, a little roof out of a boat's stern. Its rope got longer every year.
		for (int x = 275; x <= 277; x++) {
			for (int z = 234; z <= 236; z++) {
				if (x == 276 && z == 235) {
					c.clear(x, y - 6, z, x, y, z);
				} else {
					c.set(x, y, z, x == 276 || z == 235 ? OsmaraBlocks.QUAY.full() : OsmaraBlocks.QUAY.wall.defaultBlockState());
					c.fill(x, y - 7, z, x, y - 1, z, TownGround.OLD_WALLS);
				}
			}
		}

		c.set(276, y - 7, 235, OsmaraBlocks.SHELFSTONE_DARK);
		c.fill(275, y + 1, 235, 275, y + 2, 235, OsmaraBlocks.DRIFTWOOD.fence);
		c.fill(277, y + 1, 235, 277, y + 2, 235, OsmaraBlocks.DRIFTWOOD.fence);
		c.fill(275, y + 3, 235, 277, y + 3, 235, OsmaraBlocks.ROOF_SEA.full());
		c.fill(274, y + 3, 234, 278, y + 3, 234, OsmaraBlocks.ROOF_SEA.stairs(S));
		c.fill(274, y + 3, 236, 278, y + 3, 236, OsmaraBlocks.ROOF_SEA.stairs(N));
		c.fill(275, y + 4, 235, 277, y + 4, 235, OsmaraBlocks.ROOF_SEA.slab());
		c.prop("chain_hung", 276.5, y + 1, 235.5, 0, 0);
		c.prop("bucket", 278.6, y, 236.4, 0, 0);
		TownKit.mark(c, "well", 276.5, y, 238.0, 180);
		TownKit.seat(c, "bench_stone", 273.4, y, 234.6, 90, 0, "well.seat");
		TownKit.seat(c, "bench_iron", 278.6, y, 231.6, 20, 0, "square.seat");

		// The board with everything that matters, under the wall.
		c.prop("harbour_board", 264.6, y, 232.8, -70, 2);
		TownKit.mark(c, "notice", 266.6, y, 233.4, 110);
		c.prop("anchor_big", 270.4, y, 231.4, 35, 1);
		c.prop("chain_big", 271.8, y, 232.8, 60, 0);
		c.prop("shells", 269.4, y, 232.6, 0, 1);
		c.prop("handcart", 287.4, y, 242.6, 100, 1);
		c.prop("barrel_open", 290.4, y, 230.2, 0, 0);
		c.prop("cargo_pallet", 289.6, y, 231.8, 20, 1);
		c.prop("sign_post", 289.0, y, 241.4, -40, 1);
		TownKit.mark(c, "square", 282.4, y, 239.6, 72);
		c.mark("travel.keelhaven", 284.2, y, 238.6, 75);
	}

	private static void lamps(Canvas c) {
		String[] kinds = {"lamp_double", "lamp_street", "lamp_street", "lamp_crook", "lamp_double", "lamp_crook"};

		for (int i = 0; i < LAMPS.length; i++) {
			double[] l = LAMPS[i];
			Building.lamp(c, kinds[i], l[0], l[1], l[2], (float) l[3], i + 2);
			TownKit.mark(c, "lamp." + (i + 1), l[4], l[1], l[5], (float) l[6]);
		}

		// The rest: every one mended by somebody else.
		Building.lamp(c, "lamp_street", 267.6, G + 1, 243.4, 0, 3);
		Building.lamp(c, "lamp_crook", 291.4, G, 248.6, 90, 5);
		Building.lamp(c, "lamp_crook", 263.4, G + 1, 257.4, 0, 1);
		Building.lamp(c, "lamp_crook", 284.6, G, 283.4, 90, 6);
		Building.lamp(c, "lamp_street", 305.3, G, 272.8, 0, 7);
		Building.lamp(c, "lamp_crook", 304.4, G, 300.4, 180, 8);
		Building.lamp(c, "lamp_crook", 283.6, c.top(283, 307) + 1, 307.4, -90, 2);
		Building.lamp(c, "lamp_crook", 259.6, G + 9, 231.4, 90, 4);
		Building.lamp(c, "lamp_crook", 246.2, G + 14, 235.4, -90, 9);
		Building.lamp(c, "lamp_crook", 272.6, c.top(272, 217) + 1, 217.6, -90, 3);
		Building.lamp(c, "lamp_crook", 263.5, c.top(263, 207) + 1, 207.5, -45, 6);
		Building.lamp(c, "lamp_crook", 246.5, c.top(246, 257) + 1, 257.4, 0, 7);
		TownKit.wall(c, "lamp_wall", 271, G + 2.4, 273, W, 0);
		TownKit.wall(c, "lamp_wall", 281, G + 2.4, 278, E, 1);
		TownKit.wall(c, "lamp_cage", 285, G + 2.6, 276, W, 1);
		TownKit.wall(c, "lamp_wall", 294, G + 2.2, 292, S, 0);
		TownKit.wall(c, "lamp_wall", 268, G + 2.4, 262, E, 0);
	}

	/** Lane by lane: something to look at every few steps. */
	private static void alleys(Canvas c) {
		// Between the net maker and the sisters: an arch of masonry with a cat on it.
		c.fill(290, G + 4, 250, 292, G + 4, 250, OsmaraBlocks.MASONRY.full());
		c.set(290, G + 3, 250, OsmaraBlocks.MASONRY.stairs(W, true));
		c.set(292, G + 3, 250, OsmaraBlocks.MASONRY.stairs(E, true));
		c.fill(290, G + 5, 250, 292, G + 5, 250, OsmaraBlocks.MASONRY.slab());
		c.prop("cat_corner", 292.4, G, 246.6, 90, 1);
		c.prop("vines_hung", 291.5, G + 3, 250.5, 0, 2);
		TownKit.wall(c, "poster", 290, G + 1.2, 247, E, 1);
		// Along the smuggler's wall down to the wash house.
		c.prop("barrel", 271.4, G, 271.4, 0, 0);
		c.prop("drum", 271.3, G, 272.6, 0, 2);
		TownKit.wall(c, "poster", 271, G + 1.2, 276 - 1, W, 3);
		c.prop("kelp_pot", 268.4, G, 271.6, 0, 1);
		c.prop("broom", 268.5, G, 266.6, -90, 1);
		TownKit.wall(c, "vent_wall", 271, G + 3.4, 278, W, 0);
		c.prop("crate_stack", 262.8, G, 273.6, 10, 2);
		c.prop("tarp_heap", 265.4, G, 273.2, 0, 0);
		c.prop("fish_rack", 264.6, G, 260.6, 4, 1);
		// Between the smuggler and the cantina: pipes, a leaking tap, somebody's bench.
		TownKit.wall(c, "pipe_valve", 285, G + 1.0, 283, W, 2);
		c.prop("barrel_open", 284.4, G, 281.8, 0, 0);
		c.prop("gas_bottles", 285.4, G, 278.6, 90, 1);
		c.prop("sacks", 285.2, G, 290.6, 90, 1);
		c.prop("crate_open", 285.3, G, 292.6, 80, 0);
		TownKit.seat(c, "bench_wood", 281.6, G, 275.4, -90, 1, "alley.seat");
		TownKit.wall(c, "poster", 281, G + 1.3, 277, E, 5);
		// Behind the cantina.
		c.prop("crate_wood", 288.6, G, 292.6, 10, 1);
		c.prop("crate_wood", 289.6, G, 292.7, -5, 3);
		c.prop("barrel", 291.0, G, 292.5, 0, 2);
		c.prop("fish_crate", 288.6, G + 0.9, 292.6, 20, 3);
		c.prop("cat_corner", 297.6, G, 292.6, 0, 2);
		c.prop("airer", 301.4, G, 294.0, 10, 7);
		c.prop("net_heap", 303.4, G, 293.0, 60, 0);
		// The lane to the quay, along the sheds.
		c.prop("anchor", 289.4, G, 295.4, 160, 1);
		c.prop("oars", 295.5, G, 292.5, 0, 0);
		c.prop("boat_row_upturned", 293.6, G, 295.2, 85, 1);
		c.prop("lifebuoy", 303.5, G + 1.2, 301.5, 180, 1);
		// The clay lane: pots that lost an ear mark its steps.
		c.prop("pots", 258.4, c.top(258, 258) + 1, 258.4, 10, 4);
		c.prop("kelp_pot", 249.4, c.top(249, 258) + 1, 258.4, 0, 2);
		c.prop("planter", 243.4, c.top(243, 258) + 1, 257.6, 40, 1);
		// The foot of the great stair, the landings.
		c.prop("kelp_pot", 262.6, G + 1, 236.4, 0, 0);
		c.prop("sacks", 259.6, G + 9, 228.0, 10, 2);
		c.prop("basket", 257.0, G + 9, 227.6, 0, 1);
		TownKit.seat(c, "bench_wood", 248.6, G + 14, 240.3, 180, 0, "gate.west.seat");
		c.prop("crate_small", 246.6, G + 13, 227.6, 20, 0);
		c.prop("flag_pole", 238.5, G + 14, 235.0, 0, 0);
	}

	/** A room over the lane to the north road: the clock mender and the medic share it, and neither knows who has the key. x 273-276, z 220-225. */
	private static void bridge(Canvas c) {
		Style s = Style.boards(OsmaraBlocks.BOATWOOD, OsmaraBlocks.ROOF_CLAY, 401);
		int y = G + 6;
		int top = Building.storey(c, 273, y, 220, 276, 225, s, 2);
		c.fill(273, y - 1, 220, 276, y - 1, 225, OsmaraBlocks.BOATWOOD.full());
		Building.brackets(c, 273, y, 225, 276, 225, S, OsmaraBlocks.DRIFTWOOD);
		TownKit.gable(c, 273, top, 220, 276, 225, Direction.Axis.X, s.gable().over(0).pitch(0.5));
		Building.window(c, Window.WIDE, 275, y, 225, S, s, 1);
		Building.window(c, Window.SMALL, 274, y, 220, N, s, 2);
		c.set(273, y - 2, 225, OsmaraBlocks.DRIFTWOOD.stairs(W, true));
		c.set(276, y - 2, 225, OsmaraBlocks.DRIFTWOOD.stairs(E, true));
		Building.lamp(c, "lantern_hung", 275.0, y - 2, 222.5, 0, 0);
		Building.light(c, 274, y + 1, 222, 10);
		TownKit.wall(c, "vines_wall", 274, y + 0.2, 226, S, 3);
	}

	/** Strings of light, washing, cables: from house to house, over the heads. */
	private static void lines(Canvas c) {
		int q = G + 1;
		// Over the square.
		Building.lights(c, 272.6, q + 7.2, 228.6, 281.5, q + 4.8, 232.6, 0, 11);
		Building.lights(c, 281.5, q + 4.8, 232.6, 284.6, q + 6.8, 242.6, 1, 11);
		Building.lights(c, 266.2, q + 7.6, 249.0, 272.6, q + 7.4, 229.0, 0, 10);
		Building.span(c, "span_flags", 266.0, q + 9.4, 247.0, 281.0, q + 7.6, 242.6, 2);
		// Over the lanes.
		Building.lights(c, 268.6, G + 5.4, 267.0, 272.0, G + 5.0, 273.6, 0, 10);
		Building.lights(c, 281.2, G + 5.6, 274.0, 285.8, G + 5.8, 282.0, 0, 10);
		Building.span(c, "span_laundry", 281.2, G + 6.8, 279.2, 285.8, G + 6.4, 278.2, 1);
		Building.span(c, "span_laundry", 281.6, G + 9.4, 273.2, 285.8, G + 8.8, 275.6, 12);
		Building.span(c, "span_laundry", 268.0, G + 6.4, 268.6, 271.8, G + 6.8, 273.0, 7);
		Building.span(c, "span_laundry", 290.2, G + 7.6, 248.4, 292.8, G + 4.6, 252.4, 10);
		Building.span(c, "span_laundry", 256.0, G + 4.8, 264.4, 260.8, G + 5.4, 266.0, 14);
		Building.span(c, "span_cable", 272.8, G + 9.4, 226.4, 276.8, G + 5.4, 227.4, 2);
		Building.span(c, "span_cable", 264.0, G + 11.0, 227.0, 258.2, G + 15.0, 220.4, 6);
		Building.span(c, "span_cable", 289.4, G + 8.4, 250.6, 293.0, G + 5.2, 251.4, 1);
		Building.span(c, "span_cable", 281.4, G + 11.2, 280.6, 286.0, G + 9.4, 284.6, 8);
		Building.span(c, "span_cable", 267.6, G + 7.0, 262.6, 272.0, G + 10.2, 274.4, 4);
		Building.span(c, "span_cable", 303.6, G + 9.2, 288.6, 303.0, G + 6.4, 302.0, 3);
		Building.span(c, "span_flags", 247.0, G + 17.6, 226.4, 252.0, G + 17.6, 232.0, 7);
		Building.span(c, "span_laundry", 256.6, G + 16.4, 226.4, 259.4, G + 12.4, 231.8, 2);
		c.prop("power_pole", 266.6, c.top(266, 212) + 1, 211.4, 20, 1);
	}

	private static void green(Canvas c) {
		double[][] at = {{262.6, 252.8}, {262.5, 243.6}, {276.8, 252.8}, {256.4, 274.4}, {283.4, 270.9}, {288.0, 252.6}, {304.4, 291.8}, {282.4, 300.6}, {278.8, 303.4}, {264.4, 227.4}, {291.2, 229.4}, {271.6, 262.6}, {286.4, 301.6}};

		for (int i = 0; i < at.length; i++) {
			int y = c.top((int) at[i][0], (int) at[i][1]) + 1;
			c.prop(i % 4 == 3 ? "tuft_flower" : i % 4 == 1 ? "shrub_dry" : "tuft", at[i][0], y, at[i][1], i * 50, i);
		}

		// Gardens on the terraces: kelp in rows, a scarecrow in a pilot's coat, a hut for tools.
		int[][] beds = {{249, 281}, {250, 287}, {248, 293}, {251, 304}, {262, 309}, {269, 309}, {262, 216}, {280, 212}, {286, 213}};

		for (int i = 0; i < beds.length; i++) {
			int y = c.top(beds[i][0], beds[i][1]) + 1;
			c.prop(i % 3 == 2 ? "kelp_pot" : "planter", beds[i][0] + 0.5, y, beds[i][1] + 0.5, i % 2 * 90, i);
			int k = c.top(beds[i][0] + 2, beds[i][1] + 1) + 1;
			c.prop(i % 2 == 0 ? "tuft_flower" : "shrub_dry", beds[i][0] + 2.5, k, beds[i][1] + 1.5, i * 70, i);
		}

		c.prop("water_tank", 250.5, c.top(250, 299) + 1, 299.5, 0, 0);
		c.prop("net_poles", 260.5, c.top(260, 306) + 1, 306.5, 30, 1);
		c.prop("shell_big", 283.5, c.top(283, 209) + 1, 209.5, 120, 0);
		c.prop("dish", 290.5, c.top(290, 211) + 1, 211.5, 200, 2);
	}

	private static void idle(Canvas c) {
		int q = TownGround.SQUARE;
		// (idle.4 stands before the tower.)
		TownKit.mark(c, "idle.1", 274.4, q, 236.8, -80);
		TownKit.mark(c, "idle.2", 268.4, q, 234.4, 95);
		TownKit.mark(c, "idle.3", 285.2, q, 232.2, 150);
		TownKit.mark(c, "idle.5", 279.6, G, 258.6, -110);
		TownKit.mark(c, "idle.6", 282.6, G, 264.4, 60);
		TownKit.mark(c, "idle.7", 296.2, G, 266.6, 0);
		TownKit.mark(c, "idle.8", 269.4, G, 264.8, -30);
		TownKit.mark(c, "idle.9", 282.8, G, 279.6, 100);
		TownKit.mark(c, "idle.10", 270.2, TownGround.SOUTH, 288.2, -140);
		TownKit.mark(c, "idle.11", 258.4, G + 5, 239.4, -90);
		TownKit.mark(c, "idle.12", 293.6, G, 297.6, 30);
		// Where one can hold a street: the people of the town stand on this side of it.
		TownKit.mark(c, "barricade.1", 286.2, q, 238.5, -90);
		TownKit.mark(c, "barricade.2", 299.6, G, 264.4, -90);
	}

	private static void zones(Canvas c) {
		c.zone("area.keelhaven", 236, 50, 196, 352, 150, 322, false);
		c.zone("quarter.houses", 236, G - 1, 210, 292, G + 40, 250, false);
		c.zone("quarter.houses", 236, G - 1, 250, 266, G + 40, 306, false);
		c.zone("quarter.houses", 266, G - 1, 274, 306, G + 30, 316, false);
	}
}
