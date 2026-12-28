package com.phiro.sabercraft.planet.area.oldquay;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/** Phase 34: what lies between the houses of the Old Quay: streets, the great house's yard and garden, the headland over the pier. */
final class Yard {
	private static final int F = Ground.F;

	private Yard() {
	}

	static void build(Canvas c) {
		front(c);
		garden(c);
		streets(c);
		headland(c);
		marks(c);
	}

	private static void on(Canvas c, String id, double x, double z, double yaw, int variant) {
		c.prop(id, x, floor(c, x, z), z, (float) yaw, variant);
	}

	/** The lowest place to stand at the quay's height (under an awning or a porch, not on it). */
	private static double floor(Canvas c, double x, double z) {
		int px = (int) Math.floor(x);
		int pz = (int) Math.floor(z);

		for (int y = F - 1; y < F + 4; y++) {
			if (c.open(px, y, pz) && c.open(px, y + 1, pz)) {
				return c.ground(x, z, y);
			}
		}

		return c.ground(x, z, F + 2);
	}

	// --- Before the house ------------------------------------------------------------------------------

	private static void front(Canvas c) {
		Canvas.Paint way = Canvas.worn(3501, 0.25F, OsmaraBlocks.COBBLES, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.SHELL_GRIT);
		c.fill(292, F - 1, 345, 295, F - 1, 350, (x, y, z) -> (x == 292 || x == 295) && Noise.hash(x, 0, z, 3502) < 0.5F ? null : way.at(x, y, z));

		// A wall one can sit on, a gate that was painted in seven colours once.
		for (int x = 288; x <= 300; x++) {
			if (x < 292 || x > 295) {
				c.set(x, F, 347, Noise.hash(x, 1, 0, 3503) < 0.85F ? OsmaraBlocks.MASONRY.wall.defaultBlockState() : OsmaraBlocks.MASONRY.slab());
			}
		}

		for (int z = 348; z <= 350; z++) {
			c.set(300, F, z, OsmaraBlocks.MASONRY.wall);
			c.set(288, F, z, OsmaraBlocks.MASONRY.wall);
		}

		for (int x : new int[] {292, 295}) {
			c.fill(x, F, 347, x, F + 2, 347, OsmaraBlocks.QUAY.full());
			c.set(x, F + 3, 347, OsmaraBlocks.QUAY.wall);
		}

		c.set(292, F + 3, 347, OsmaraBlocks.BOATWOOD.full());
		c.set(295, F + 3, 347, OsmaraBlocks.BOATWOOD.full());
		c.fill(293, F + 3, 347, 294, F + 3, 347, OsmaraBlocks.BOATWOOD.full());
		c.fill(292, F + 4, 347, 295, F + 4, 347, OsmaraBlocks.ROOF_CLAY.slab());
		c.prop("sign_board", 294.0, F + 3.2, 346.5, 180, 7);
		c.prop("tide_bell_small", 297.6, F, 349.0, 180, 2);
		c.prop("boat_row_upturned", 290.2, F, 349.0, 80, 2);
		c.prop("planter", 298.2, F, 351.4, 0, 1);
		c.prop("bench_wood", 290.4, F, 351.4, 0, 2);
		c.prop("oq_boots", 291.6, F, 351.4, 0, 4);
		c.prop("toy_boat", 296.4, F, 348.2, 40, 1);
		c.prop("shrub_dry", 299.2, F, 348.4, 0, 1);
		c.prop("shrub_dry", 289.0, F, 348.0, 0, 2);
		c.prop("tuft_flower", 291.4, F, 347.9, 0, 0);
		c.prop("tuft", 296.6, F, 350.8, 0, 1);
		c.prop("pad_number", 294.0, F, 349.6, 180, 3 + (2 << 2));
		c.prop("lantern_off", 291.5, F + 1, 347.5, 0, 0);
	}

	// --- Behind it -------------------------------------------------------------------------------------

	private static void garden(Canvas c) {
		// Four beds with boards round them: what grew there is grey now.
		for (int bed = 0; bed < 4; bed++) {
			int x = 301 + (bed % 2) * 5;
			int z = 371 + (bed / 2) * 3;

			for (int i = 0; i < 4; i++) {
				for (int k = 0; k < 2; k++) {
					int y = c.top(x + i, z + k, F + 3);
					c.set(x + i, y, z + k, OsmaraBlocks.DEEP_SILT);
				}
			}

			on(c, "veg_row", x + 2.0, z + 0.5, 0, 4);
			on(c, "veg_row", x + 2.0, z + 1.5, 0, bed == 2 ? 1 : 4);
		}

		on(c, "oq_swing", 292.0, 373.5, 0, 1);
		on(c, "bench_wood", 296.6, 375.4, 180, 1);
		on(c, "bucket", 300.2, 373.6, 0, 1);
		on(c, "wash_tub", 299.4, 369.6, 0, 0);
		on(c, "light_trough", 309.0, 369.4, 0, 0);
		on(c, "shrub_dry", 286.6, 376.0, 0, 0);
		on(c, "shrub_dry", 311.4, 376.4, 0, 2);
		on(c, "tuft_flower", 294.8, 376.2, 0, 1);
		on(c, "tuft", 290.0, 375.6, 0, 0);
		on(c, "tuft", 298.4, 377.2, 0, 2);
		on(c, "buoy_small", 294.6, 372.0, 0, 1);
		on(c, "boat_row", 314.6, 371.0, 200, 3);
				on(c, "broom", 305.6, 369.0, 180, 0);

		// A box of sand with a harbour in it; squares to hop; a scarecrow in a captain's coat.
		int sand = c.top(288, 372, F + 2);

		for (int x = 287; x <= 290; x++) {
			for (int z = 370; z <= 372; z++) {
				boolean rim = x == 287 || x == 290;
				c.clear(x, sand + 1, z, x, sand + 3, z);
				c.set(x, sand, z, OsmaraBlocks.RIPPLE_SAND);

				if (rim || z == 370) {
					c.set(x, sand + 1, z, OsmaraBlocks.BOATWOOD.slab());
				}
			}
		}

		c.prop("toy_boat", 288.6, sand + 1, 372.2, 30, 2);
		c.prop("toy_boat", 289.4, sand + 1, 371.6, 140, 5);
		c.prop("shells", 289.0, sand + 1, 372.6, 0, 2);
		on(c, "pad_number", 297.0, 373.0, 0, 2 + (5 << 2));
		on(c, "coat_rack", 305.4, 373.0, 20, 1);
		on(c, "weather_vane", 311.4, 372.4, 40, 1);
		on(c, "chair_wood", 295.2, 370.0, 150, 0);
		on(c, "basket", 303.8, 370.0, 20, 1);
		on(c, "barrel_open", 298.4, 368.8, 0, 1);
		on(c, "planter", 303.6, 368.6, 0, 0);
		on(c, "planter", 291.8, 368.6, 0, 2);
		on(c, "oq_boots", 297.4, 368.7, 0, 6);

		// The way from the garden door to the beds.
		for (int z = 369; z <= 377; z++) {
			int x = 297 + (z > 373 ? 1 : 0);
			int y = c.top(x, z, F + 3);

			if (c.get(x, y, z).isSolidRender() && Noise.hash(x, 7, z, 3508) < 0.8F) {
				c.set(x, y, z, OsmaraBlocks.QUAY_BLOCK);
			}
		}

		// The washing of that day.
		int a = c.top(299, 370, F + 2) + 1;
		int b = c.top(311, 370, F + 2) + 1;
		c.fill(299, a, 370, 299, F + 2, 370, OsmaraBlocks.DRIFTWOOD.fence);
		c.fill(311, b, 370, 311, F + 2, 370, OsmaraBlocks.DRIFTWOOD.fence);
		Building.span(c, "span_laundry", 299.5, F + 2.85, 370.5, 311.5, F + 2.85, 370.5, 6);
		Building.fence(c, OsmaraBlocks.DRIFTWOOD, 0.25, F + 3, new int[] {299, 378}, new int[] {311, 378});
		Changes.drift(c, 303.4, 377.0, 3.8, 1.8, 0.7, F + 2);
		Changes.drift(c, 297.0, 371.4, 2.0, 1.4, 0.2, F + 2);
		on(c, "rope_coil", 317.6, 377.0, 0, 0);
		c.prop("boat_row", 321.4, c.ground(321.4, 384.6, F - 3), 384.6, 8, 12);
		c.prop("lantern_off", 317.5, F + 1, 380.5, 0, 0);
		c.mark("house.garden", 297.4, c.ground(297.4, 370.4, F + 2), 370.4, 0);
		c.mark("house.swing", 292.0, c.ground(292.0, 371.4, F + 2), 371.4, 0);
		c.mark("house.jetty", 319.0, F, 385.2, 0);
	}

	// --- Streets ---------------------------------------------------------------------------------------

	private static void streets(Canvas c) {
		// Lamps that nobody lights.
		double[][] lamps = {{284.6, 327.9, -90}, {289.9, 339.4, -40}, {301.7, 341.7, 150}, {313.6, 346.4, 180}, {330.6, 353.2, 150}, {312.2, 355.6, -90}, {321.6, 370.4, 180}, {314.6, 334.2, 90}};

		for (int i = 0; i < lamps.length; i++) {
			on(c, "lamp_street_off", lamps[i][0], lamps[i][1], lamps[i][2], i);
		}

		// Washing over the street; flags of that spring, faded.
		Building.span(c, "span_laundry", 285.2, F + 6.4, 330.8, 292.8, F + 5.4, 331.6, 4);
		Building.span(c, "span_flags", 301.6, F + 5.6, 334.6, 302.6, F + 5.2, 334.8, 2);
		Building.pole(c, 310.6, F + 4.2, 345.0);
		Building.span(c, "span_flags", 310.6, F + 4.2, 345.0, 315.8, F + 5.4, 341.2, 5);
		Building.span(c, "span_cable", 301.7, F + 3.8, 341.7, 313.6, F + 3.6, 346.4, 1);

		// What fell from carts and hands on the way to the ships.
		Object[][] things = {
				{"handcart", 291.6, 341.6, 118, 1}, {"chest", 288.4, 330.4, 40, 1}, {"basket", 290.6, 334.6, 10, 3}, {"sacks", 293.9, 337.4, 210, 1}, {"oq_boots", 297.8, 343.6, 60, 2}, {"crate_small", 304.4, 344.6, 20, 0},
				{"oq_barrier", 318.0, 349.4, 70, 0}, {"oq_barrier", 319.4, 352.4, 80, 2}, {"doll", 322.9, 353.4, 140, 6}, {"chair_wood", 308.0, 349.2, 30, 0}, {"clock_stand", 311.0, 343.4, 200, 0}, {"handcart", 333.0, 357.0, -70, 2},
				{"chest", 334.6, 361.2, 100, 0}, {"rug_long", 315.0, 351.0, 12, 2}, {"crate_wood", 316.4, 344.6, 14, 1}, {"barrel", 315.2, 340.2, 0, 1}, {"barrel_lying", 314.9, 338.8, 70, 0}, {"net_heap", 334.6, 346.4, 0, 1}, {"crate_stack", 335.6, 343.4, 90, 0},
				{"boat_row_upturned", 334.8, 350.4, 10, 1}, {"fish_rack", 336.0, 339.6, 90, 0}, {"oq_board", 308.6, 351.4, 30, 1}, {"bench_iron", 311.4, 353.0, -90, 2}, {"sign_post", 312.4, 347.9, 0, 1}, {"oq_papers", 300.4, 345.4, 50, 2},
				{"planter", 285.4, 336.4, 90, 1}, {"planter", 300.6, 336.6, 0, 2}, {"bench_wood", 295.0, 336.8, 180, 0}, {"crab_pots", 314.8, 361.0, 90, 0}, {"light_trough", 284.6, 339.4, 0, 1}, {"wash_tub", 286.2, 349.6, 0, 0}, {"rubble", 312.6, 335.6, 0, 1},
				{"rubble", 278.6, 339.4, 0, 2}, {"salt_heap", 280.4, 354.4, 40, 0}, {"scrap_heap", 278.0, 362.4, 0, 1}, {"cairn", 282.0, 364.6, 0, 0}, {"crate_open", 299.6, 338.6, 160, 4}, {"feathers", 306.6, 346.2, 0, 1}, {"oq_barrier", 288.6, 328.8, 14, 3},
				{"stool", 286.6, 334.8, 0, 1}, {"basket", 325.0, 356.4, 0, 2}, {"anchor", 333.6, 364.0, -30, 0}, {"capstan", 335.8, 365.0, 0, 1}, {"crate_metal", 337.0, 354.6, 80, 2}, {"tarp_heap", 313.4, 329.0, 0, 0}, {"barrel_open", 304.0, 327.4, 0, 0}, {"ladder_leaning", 284.9, 353.4, 90, 0}, {"barrel", 284.8, 356.6, 0, 1}, {"crate_stack", 285.3, 360.6, 90, 2}, {"net_poles", 279.6, 358.6, 80, 1}, {"boat_row_broken", 281.6, 350.8, 30, 1}, {"crab_pots", 284.4, 365.4, 0, 0}};

		for (Object[] t : things) {
			on(c, (String) t[0], ((Number) t[1]).doubleValue(), ((Number) t[2]).doubleValue(), ((Number) t[3]).doubleValue(), (int) t[4]);
		}

		// Grass in the joints, bushes at the walls.
		for (int i = 0; i < 46; i++) {
			double x = 274.5 + Noise.hash(i, 5, 0, 3505) * 63.0;
			double z = 328.0 + Noise.hash(i, 6, 0, 3505) * 48.0;
			int px = (int) x;
			int pz = (int) z;
			int top = c.top(px, pz, F + 1);

			if (top >= F - 1 && top <= F && c.isAir(px, F + 1, pz) && c.isAir(px, F + 4, pz) && !c.isAir(px, top, pz)) {
				on(c, i % 9 == 0 ? "shrub_dry" : i % 4 == 0 ? "tuft_flower" : "tuft", x, z, i * 37, i);
			}
		}

		// Salt in every corner the wind has.
		double[][] drifts = {{282.0, 339.6, 4.0, 1.8, 0.8}, {291.4, 329.4, 1.6, 2.4, 0.5}, {302.2, 330.6, 1.0, 3.6, 0.9}, {313.0, 328.6, 2.4, 2.0, 1.0}, {335.4, 336.4, 2.6, 4.4, 1.3}, {334.8, 353.0, 3.6, 2.8, 0.7}, {313.6, 343.4, 2.4, 1.8, 0.4},
				{283.2, 354.6, 2.0, 4.0, 0.8}, {312.4, 372.4, 2.6, 3.2, 0.9}, {322.0, 354.6, 2.6, 1.4, 0.4}, {299.0, 341.6, 2.6, 1.4, 0.3}, {276.4, 355.0, 3.0, 5.0, 1.2}, {329.0, 368.6, 2.6, 1.6, 0.6}, {288.0, 336.6, 1.8, 1.8, 0.3}};

		for (double[] d : drifts) {
			Changes.drift(c, d[0], d[1], d[2], d[3], d[4], F + 2);
		}
	}

	// --- The headland ----------------------------------------------------------------------------------

	/** Up the rock over the pier: from here they waved, and from here one sees all of it. */
	private static void headland(Canvas c) {
		Building.stairs(c, OsmaraBlocks.MASONRY, Ground.OLD_WALL, null, 2, new int[] {338, F, 350}, new int[] {338, 92, 340}, new int[] {338, 92, 338}, new int[] {345, 99, 338});

		// A level place at the rim with a wall to lean on.
		for (int x = 343; x <= 349; x++) {
			for (int z = 336; z <= 346; z++) {
				if (Math.hypot((x - 346.0) / 3.6, (z - 341.0) / 5.6) < 1.0) {
					c.clear(x, 99, z, x, 104, z);
					c.set(x, 98, z, Noise.hash(x, 0, z, 3506) < 0.5F ? OsmaraBlocks.SALT_TURF : OsmaraBlocks.SHELL_GRIT);
				}
			}
		}

		for (int z = 339; z <= 345; z++) {
			c.set(350, 99, z, Noise.hash(1, 0, z, 3507) < 0.75F ? OsmaraBlocks.MASONRY.wall.defaultBlockState() : OsmaraBlocks.MASONRY.slab());
			c.down(350, 98, z, Ground.OLD_WALL);
		}

		c.prop("mast", 345.5, 99, 336.6, 30, 0);
		c.prop("bench_stone", 347.0, 99, 341.6, -90, 0);
		c.prop("cairn", 348.4, 99, 345.0, 0, 1);
		c.prop("fog_horn", 347.6, 99, 336.9, -60, 0);
		c.prop("tuft_flower", 345.0, 99, 343.6, 0, 1);
		c.prop("shells", 348.2, 99, 343.6, 0, 1);
		c.prop("lantern_off", 347.4, 99, 343.0, 0, 1);
		c.mark("oldquay.view", 349.2, 99, 341.4, -120);
		c.mark("find.oldquay.7", 347.2, 99, 344.6, 0);
	}

	private static void marks(Canvas c) {
		c.mark("travel.oldquay", 287.2, c.ground(287.2, 322.8, F + 1), 322.8, 0);
		c.mark("oldquay.gate", 287.4, F, 328.4, 0);
		c.mark("oldquay.gate.out", 286.2, c.ground(286.2, 324.2, F + 1), 324.2, 0);
		c.mark("oldquay.street", 298.2, F, 343.4, -60);
		c.mark("oldquay.square", 313.4, F, 349.4, -70);
		c.mark("oldquay.edge", Berth.EDGE_X, F, Berth.EDGE_Z, -90);
		c.mark("oldquay.lamp", 355.2, F, 359.8, -100);
		c.mark("oldquay.berth", 349.0, F, 361.0, -80);
		c.mark("oldquay.berth.in", 337.4, F, 361.4, -90);
		c.mark("oldquay.steps", 332.0, F, 369.0, 0);
		c.mark("oldquay.tunnel", 289.0, 76, 325.0, 0);
		c.mark("find.oldquay.6", 291.0, 76, 334.6, -90);
		c.zone("area.oldquay", 268, 55, 326, 372, 112, 408, false);
		c.zone("in.oldquay.tunnel", 287, 75, 322, 293, 80, 351, true);
	}
}
