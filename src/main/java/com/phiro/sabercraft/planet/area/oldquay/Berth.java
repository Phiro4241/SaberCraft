package com.phiro.sabercraft.planet.area.oldquay;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the pier from which the last ships left, as they left it: barriers over one another, the steps that lead to no
 * ship, a lamp, a small suitcase. Below it the boats on the dry ground, beside it the crane that fell over the wall.
 */
final class Berth {
	private static final int F = Ground.F;
	/** The place at the edge between lamp and suitcase, where two could stand. */
	static final double EDGE_X = 355.9;
	static final double EDGE_Z = 362.5;

	private Berth() {
	}

	static void build(Canvas c) {
		pier(c);
		crane(c);
		wreck(c);
		basin(c);
		dolphin(c);
		// (Last: it takes away what all of them have laid there.)
		c.overlay("oldquay.then", () -> then(c));
	}

	private static void on(Canvas c, String id, double x, double z, double yaw, int variant) {
		c.prop(id, x, c.ground(x, z, F + 1), z, (float) yaw, variant);
	}

	// --- The pier --------------------------------------------------------------------------------------

	/** Twenty-two years ago: a berth like any other, swept, its lights on, crates along its sides. (The lamp at the edge: {@code oldquay.lamp.lit}.) */
	private static void then(Canvas c) {
		Changes.hide(c, 332, F, 357, 354, F + 3, 368, 0);
		Changes.hide(c, 355, F, 361, 357, F + 3, 368, 0);
		Changes.hide(c, 355, F, 357, 356, F + 1, 357, 0);
		Changes.hide(c, 355, F, 360, 357, F + 1, 360, 0);
		c.prop("pad_ring", 350.5, F, 362.5, 0, 2);
		c.prop("pad_number", 345.0, F, 362.5, -90, 1);

		for (int i = 0; i < 3; i++) {
			Building.lamp(c, "landing_light", 347.5 + i * 3.0, F, 358.6, 0, i % 2);
			Building.lamp(c, "landing_light", 347.5 + i * 3.0, F, 366.4, 0, i % 2);
		}

		Building.lamp(c, "lamp_street", 339.6, F, 357.6, 0, 1);
		Building.lamp(c, "lamp_street", 348.5, F, 367.5, 180, 2);

		for (double x : new double[] {342.0, 346.0, 350.0, 354.0}) {
			c.prop("railing_4", x, F, 357.3, 0, 1);
		}

		for (double x : new double[] {341.0, 346.6, 351.6, 356.6}) {
			c.prop("bollard", x, F, 367.6, 0, (int) x % 3);
		}

		c.prop("bollard_pair", 356.9, F, 365.0, 90, 0);
		c.prop("crate_stack", 343.4, F, 366.9, 12, 1);
		c.prop("crate_long", 340.6, F, 366.9, 4, 2);
		c.prop("barrel", 338.6, F, 366.6, 0, 1);
		c.prop("barrel", 337.8, F, 367.2, 40, 0);
		c.prop("crate_wood", 336.4, F, 357.9, -8, 3);
		c.prop("crate_wood", 334.9, F, 358.1, 14, 1);
		c.prop("rope_coil", 353.6, F, 366.4, 0, 1);
		c.prop("tide_bell_small", 338.0, F, 365.4, -90, 1);
	}

	private static void pier(Canvas c) {
		// The lamp at the edge. Nobody has lit it since.
		c.prop("oq_lamp_off", 356.5, F, 359.5, -90, 0);
		c.overlay("oldquay.lamp.lit", () -> {
			Changes.hide(c, 355, F, 358, 357, F + 2, 360, 12);
			c.prop("oq_lamp", 356.5, F, 359.5, -90, 0);
			Building.light(c, 355.5, F + 2, 360.5, 15);
			Building.light(c, 356.5, F + 3, 359.5, 14);
		});
		c.prop("oq_suitcase", 356.5, F, 360.9, -70, 0);
		c.prop("doll", 345.6, F, 365.9, 200, 1);

		// Where the ship stood; its lights; the steps.
		c.prop("pad_ring", 350.5, F, 362.5, 0, 2 + 4 + (5 << 3));
		c.prop("pad_number", 345.0, F, 362.5, -90, 1 + (3 << 2));

		for (int i = 0; i < 6; i++) {
			c.prop("landing_light_off", 347.5 + (i % 3) * 3.0, F, i < 3 ? 358.6 : 366.4, i * 60, i % 2);
		}

		c.prop("gangway", 350.4, F, 363.4, 154, 0);
		c.prop("rope_coil", 353.6, F, 366.4, 0, 1);

		// The barriers: two lines to keep a queue in, and what the queue made of them.
		double[][] barriers = {{340.6, 359.7, 4, 0}, {342.9, 359.9, -8, 1}, {345.0, 360.5, 40, 2}, {347.0, 360.0, 100, 1}, {340.4, 365.0, 0, 0}, {342.6, 365.3, 12, 3}, {344.4, 364.4, 64, 2}, {346.8, 365.0, 150, 6}, {343.8, 361.8, 74, 5},
				{339.6, 362.4, 86, 4}, {348.6, 366.6, 20, 9}, {353.0, 359.2, -30, 10}};

		for (double[] b : barriers) {
			c.prop("oq_barrier", b[0], F, b[1], (float) b[2], (int) b[3]);
		}

		c.prop("oq_board", 341.4, F, 357.7, 0, 0);
		c.prop("table_plank", 343.6, F, 358.1, 0, 0);
		c.prop("desk_papers", 343.4, F + 0.76, 358.1, 0, 2);
		c.prop("oq_papers", 344.6, F, 359.2, 60, 2);
		c.prop("oq_papers", 350.8, F, 360.4, 10, 6);
		c.prop("oq_papers", 354.2, F, 364.6, 0, 1);
		c.prop("oq_papers", 341.8, F, 363.4, 200, 4);
		c.prop("chest", 340.6, F, 367.0, 200, 1);
		c.prop("basket", 342.2, F, 366.8, 0, 3);
		c.prop("sacks", 339.8, F, 366.0, 120, 0);
		c.prop("oq_boots", 346.6, F, 362.9, 40, 3);
		c.prop("oq_boots", 349.0, F, 359.7, 130, 1);
		c.prop("crate_small", 344.9, F, 366.9, 30, 1);
		c.prop("lamp_street_off", 339.6, F, 357.6, 0, 1);
		c.prop("lamp_street_off", 348.5, F, 367.5, 180, 2);
		c.prop("tide_bell_small", 338.0, F, 366.0, -90, 1);

		// Rails, some gone; the middle of the east side was always open.
		c.prop("railing_4", 348.0, F, 357.3, 0, 8);
		c.prop("railing_4", 352.0, F, 357.3, 0, 9);
		c.prop("railing_2", 355.6, F, 357.3, 0, 10);
		c.prop("railing_2", 357.7, F, 358.6, 90, 8);
		c.prop("railing_2", 357.7, F, 366.8, 90, 9);
		c.prop("railing_4", 342.0, F, 368.7, 0, 10);
		c.prop("railing_4", 355.0, F, 368.7, 0, 11);

		for (double x : new double[] {341.0, 346.6, 351.6, 356.6}) {
			c.prop("bollard", x, F, 367.6, 0, (int) x % 3);
		}

		c.prop("bollard_pair", 356.9, F, 365.0, 90, 0);
		// Grass and salt have found the joints.
		Changes.drift(c, 340.8, 358.4, 2.2, 1.6, 0.35, F);
		Changes.drift(c, 353.6, 357.6, 3.6, 1.6, 0.4, F);
		Changes.drift(c, 347.6, 367.4, 3.0, 1.4, 0.3, F);

		for (int i = 0; i < 9; i++) {
			c.prop(i % 3 == 0 ? "tuft_flower" : "tuft", 340.5 + i * 2.0, F, i % 2 == 0 ? 357.6 + i % 3 * 0.3 : 368.2 - i % 3 * 0.3, i * 70, i);
		}

		c.overlay("oldquay.mist", () -> {
			// The night's fog climbs the wall and lies down on the stones.
			double[][] banks = {{356.6, 361.9, -90, 1}, {356.4, 366.0, -90, 3}, {341.6, 367.2, 0, 1}, {348.8, 367.2, 0, 3}, {354.4, 367.2, 0, 5}, {318.4, 376.8, 0, 1}, {325.8, 376.8, 0, 3}, {337.4, 365.6, 40, 1},
					{345.0, 362.0, 20, 0}, {351.0, 361.0, 100, 2}, {333.4, 359.6, 30, 4}, {326.4, 354.6, 120, 6}, {318.6, 351.4, 0, 0}, {309.6, 348.0, 60, 2}, {300.0, 344.4, 30, 4}, {293.4, 347.8, 0, 6}, {313.4, 361.0, 90, 0}, {319.4, 368.4, 0, 2},
					{298.0, 372.4, 0, 4}, {306.0, 374.6, 40, 6}, {289.4, 334.4, 60, 8}};

			for (double[] b : banks) {
				c.prop("oq_mist", b[0], b[1] > 369 && b[0] < 312 ? F + 0.6 : F, b[1], (float) b[2], (int) b[3]);
			}
		});
	}

	// --- The crane -------------------------------------------------------------------------------------

	private static void crane(Canvas c) {
		c.prop("crane_base", 326.5, F, 373.5, 0, 0);
		c.prop("crane_tower_4", 326.5, F + 1.5, 373.5, 0, 0);
		// The rest lies where the storm threw it: over the edge, down the wall, onto somebody's boat.
		c.prop("oq_boom_4", 324.0, F, 374.6, 78, 0);
		double z = 377.6;
		double y = F + 0.1;

		for (int i = 0; i < 7; i++) {
			c.prop("oq_boom_4", 323.4 - i * 0.12, y - 1.53, z + 1.29, 92 - i, 4 + (i == 2 || i == 5 ? 1 : 0));
			y -= 3.0;
			z += 2.52;
		}

		on(c, "boat_fishing_broken", 321.6, 397.0, 60, 1);
		on(c, "scrap_heap", 325.0, 395.4, 0, 3);
		on(c, "chain_pile", 324.4, 393.2, 40, 1);
		c.prop("chain_pile", 327.8, F, 376.2, 0, 0);
		c.prop("scrap_heap", 322.0, F, 372.0, 0, 5);
		c.prop("cargo_pallet", 328.6, F, 370.2, 20, 0);
		c.prop("cargo_pallet", 319.6, F, 374.8, -14, 1);
		c.prop("barrel_lying", 317.6, F, 376.4, 60, 0);
		c.prop("winch", 329.2, F, 376.6, 180, 0);
		c.prop("bollard", 316.6, F, 377.4, 0, 1);
		c.prop("bollard", 329.4, F, 372.6, 90, 2);
		c.prop("oq_barrier", 325.6, F, 369.6, 8, 0);
		c.prop("oq_barrier", 323.2, F, 369.4, 160, 2);
		c.prop("nest", 326.5, F + 5.5, 373.5, 0, 2);
		Building.railing(c, Blocks.IRON_BARS.defaultBlockState(), 0.35, new int[] {312, F, 378}, new int[] {317, F, 378});
		c.mark("oldquay.crane", 324.6, F, 370.8, 0);
	}

	// --- The wreck -------------------------------------------------------------------------------------

	private static final int WX = 346;
	private static final double WZ0 = 375.0;
	private static final double WZ1 = 396.0;
	private static final int KEEL = 60;
	private static final int DECK = KEEL + 5;

	/** How far the hull reaches from its middle at a height and a place along it (0 where there is none). */
	private static double beam(double y, double z) {
		double t = (z + 0.5 - (WZ0 + WZ1) / 2.0) / ((WZ1 - WZ0) / 2.0);

		if (Math.abs(t) > 1.0) {
			return 0.0;
		}

		double plan = t > 0 ? Math.sqrt(1.0 - Math.pow(t, 2.4)) : 1.0 - 0.3 * t * t;
		return 4.2 * plan * (0.42 + 0.58 * Math.sqrt(Math.clamp((y - KEEL + 0.6) / 6.0, 0.0, 1.0)));
	}

	/** A cutter 21 long, upright in the mud: one goes in through the hole in her side. */
	private static void wreck(Canvas c) {
		Noise wear = new Noise(3490L);
		BlockState rib = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();

		for (int z = (int) WZ0 - 1; z <= WZ1; z++) {
			for (int x = WX - 6; x <= WX + 6; x++) {
				for (int y = KEEL - 1; y <= DECK + 1; y++) {
					double off = Math.abs(x + 0.5 - (WX + 0.5));
					double b = beam(y, z);

					if (off > b) {
						continue;
					}

					boolean skin = off > b - 1.05 || off > beam(y, z - 1) || off > beam(y, z + 1) || y == KEEL - 1;
					float r = Noise.hash(x, y, z, 3491);

					if (skin) {
						// Gunwale, a belt of white, teal, and red below the waterline.
						double rust = wear.fbm(x + y * 0.7, z, 5.0, 2) + (r - 0.5) * 0.3;
						BlockState plate = rust > 0.24 ? OsmaraBlocks.HULL_RUST.state() : y >= DECK + 1 ? OsmaraBlocks.HULL_WHITE.state() : y > KEEL + 2 ? OsmaraBlocks.HULL_TEAL.state() : OsmaraBlocks.HULL_RED.state();
						c.set(x, y, z, plate);
					} else if (y == DECK - 1) {
						c.set(x, y, z, r < 0.86F ? OsmaraBlocks.DRIFTWOOD.full() : Blocks.AIR.defaultBlockState());
					} else {
						c.air(x, y, z);
					}
				}

				for (int y = DECK + 2; y <= DECK + 8; y++) {
					if (Math.abs(x - WX) < 6 && c.land(x, z) < DECK) {
						c.air(x, y, z);
					}
				}
			}

			// Ribs and a keelson inside.
			if (z % 3 == 0) {
				for (int side = -1; side <= 1; side += 2) {
					for (int y = KEEL; y < DECK - 1; y++) {
						int x = WX + side * ((int) Math.ceil(beam(y, z) - 1.05) - 1);

						if (Math.abs(x - WX) > 1 && c.isAir(x, y, z) && !c.open(x + side, y, z)) {
							c.set(x, y, z, OsmaraBlocks.DRIFTWOOD.fence);
						}
					}
				}
			}
		}

		// The hole: where the wall of the quay is, plates off, ribs bare.
		for (int z = 382; z <= 387; z++) {
			for (int y = KEEL; y <= KEEL + 3; y++) {
				double e = Math.hypot((z - 384.5) / 2.9, (y - KEEL - 1.0) / 2.5);

				if (e < 1.0) {
					for (int x = WX - 6; x < WX - 1; x++) {
						if (c.get(x, y, z).isSolidRender()) {
							c.set(x, y, z, (z == 383 || z == 386) && y > KEEL + 1 ? Blocks.IRON_BARS.defaultBlockState() : Blocks.AIR.defaultBlockState());
						}
					}
				}
			}

			for (int x = WX - 7; x < WX - 1; x++) {
				int top = c.top(x, z, KEEL + 1);

				if (top < KEEL - 1) {
					c.set(x, KEEL - 1, z, OsmaraBlocks.SALT_DIRTY);
					c.down(x, KEEL - 2, z, (a, b, d) -> OsmaraBlocks.SEAFLOOR.state());
				}
			}
		}

		// The wheelhouse astern.
		c.walls(WX - 2, DECK, 377, WX + 2, DECK + 2, 381, Canvas.worn(3492, 0.25F, OsmaraBlocks.HULL_WHITE, OsmaraBlocks.HULL_RUST));
		c.clear(WX - 1, DECK, 378, WX + 1, DECK + 2, 380);
		c.fill(WX - 2, DECK + 3, 377, WX + 2, DECK + 3, 381, OsmaraBlocks.STEEL.slab());
		c.fill(WX - 1, DECK - 1, 378, WX + 1, DECK - 1, 380, OsmaraBlocks.DRIFTWOOD.full());
		c.clear(WX + 1, DECK, 381, WX + 1, DECK + 1, 381);
		c.set(WX - 1, DECK + 1, 381, Blocks.GLASS_PANE);
		c.clear(WX, DECK + 1, 381, WX, DECK + 1, 381);
		c.set(WX - 2, DECK + 1, 379, Blocks.GLASS_PANE);
		c.clear(WX + 2, DECK + 1, 379, WX + 2, DECK + 1, 379);
		// Down into the hold, up from it.
		c.clear(WX, DECK - 1, 389, WX + 1, DECK - 1, 390);
		Building.ladder(c, WX + 1, KEEL, 390, Direction.NORTH, DECK - 1);
		c.fill(WX + 1, KEEL, 391, WX + 1, DECK - 2, 391, OsmaraBlocks.DRIFTWOOD.full());
		Building.join(c, WX - 6, KEEL - 1, 374, WX + 6, DECK + 4, 397);
		int hold = KEEL;
		c.prop("mast_rigging", WX + 0.5, DECK, 385.5, 90, 1);
		c.prop("hammock", WX + 0.5, hold, 379.5, 0, 0);
		c.prop("fish_crate", WX - 0.6, hold, 388.4, 0, 3);
		c.prop("fish_crate", WX + 1.6, hold, 387.6, 40, 3);
		c.prop("barrel", WX + 2.0, hold, 383.4, 0, 0);
		c.prop("net_heap", WX + 0.2, hold, 382.0, 0, 0);
		c.prop("chest", WX + 0.6, hold, 377.4, 0, 2);
		c.prop("lantern_off", WX + 1.4, hold, 378.2, 0, 1);
		c.prop("bones", WX - 0.4, hold, 392.2, 60, 1);
		c.prop("oq_thing", WX + 1.6, hold - 0.42, 380.8, 90, 15);
		c.prop("capstan", WX + 0.5, DECK, 392.6, 0, 0);
		c.prop("crab_pots", WX - 1.8, DECK, 383.6, 0, 1);
		c.prop("stool", WX + 0.5, DECK, 379.6, 0, 1);
		c.prop("map_wall", WX + 0.5, DECK + 0.6, 378.5, 0, 0);
		c.prop("shelf_tools", WX - 0.5, DECK + 1.0, 380.5, 180, 0);
		c.prop("lifebuoy", WX + 0.5, DECK + 1.2, 382.5, 0, 0);
		Houses.pale(c, 8, WX, hold + 2, 384.5, WX, hold + 2, 379.5, WX, hold + 2, 391.5, WX + 0.5, DECK + 1, 379.5);
		c.mark("oldquay.boat1", 339.6, c.ground(339.6, 384.6, 72), 384.6, -90);
		c.mark("oldquay.boat1.in", WX + 0.5, hold, 385.5, 180);
		c.mark("oldquay.boat1.deck", WX - 0.6, DECK, 387.4, 180);
		c.mark("find.oldquay.4", WX - 0.3, hold, 377.8, 180);
		c.zone("in.oldquay.boat1", WX - 3, KEEL - 1, 376, WX + 4, DECK - 0.2, 394, true);
	}

	// --- On the dry ground -----------------------------------------------------------------------------

	private static void basin(Canvas c) {
		on(c, "boat_fishing", 336.5, 378.4, 14, 2);
		on(c, "boat_launch_broken", 356.4, 376.4, -40, 1);
		on(c, "boat_row_broken", 339.0, 371.6, 70, 0);
		on(c, "boat_row_upturned", 351.8, 371.4, 100, 1);
		on(c, "boat_row", 347.4, 370.4, 50, 6);
		on(c, "boat_row", 361.0, 369.4, 15, 9);
		on(c, "boat_row_broken", 336.8, 391.2, 160, 1);
		on(c, "hull_ribs", 356.4, 388.0, 24, 0);
		on(c, "anchor_big", 340.4, 391.4, 30, 0);
		on(c, "chain_big", 342.0, 388.8, 70, 1);
		on(c, "buoy_big", 352.0, 397.6, 0, 1);
		on(c, "buoy_big", 366.0, 374.0, 0, 2);
		on(c, "bone_rib", 362.8, 382.0, 30, 0);
		on(c, "bones", 340.6, 376.0, 20, 2);
		on(c, "shell_big", 353.4, 383.0, 200, 1);
		on(c, "crab_pots", 334.8, 383.6, 0, 0);
		on(c, "net_heap", 338.6, 382.0, 40, 0);
		on(c, "driftwood_big", 350.6, 392.6, 140, 0);
		on(c, "rock_cluster", 359.4, 393.4, 0, 3);
		on(c, "tide_gauge", 334.6, 372.4, 0, 0);
		on(c, "cairn", 330.6, 396.4, 0, 1);
		on(c, "crate_wood", 334.2, 387.4, 20, 2);
		on(c, "anchor", 353.4, 377.4, 100, 1);
		on(c, "scrap_heap", 349.0, 366.0, 0, 2);
		on(c, "barrel_lying", 345.4, 364.2, 40, 1);
		on(c, "nest_big", 351.6, 361.8, 0, 1);

		for (int i = 0; i < 16; i++) {
			double x = 334.5 + Noise.hash(i, 1, 0, 3495) * 30.0;
			double z = 370.5 + Noise.hash(i, 2, 0, 3495) * 28.0;

			if (Math.abs(x - WX) > 6.5 || z > 398) {
				on(c, i % 4 == 0 ? "shells" : i % 4 == 1 ? "driftwood" : i % 4 == 2 ? "rock_small" : "tuft", x, z, i * 50, i);
			}
		}

		// They are still made fast; the ropes are only much too short for so little water.
		rope(c, 341.0, 367.9, 338.4, 372.0);
		rope(c, 346.6, 367.9, 347.0, 372.4);
		rope(c, 351.62, 367.8, 355.9, 375.9);
		c.prop("mooring_ring", 343.5, 71, 369.5, 0, 0);
		c.prop("mooring_ring", 341.5, 70, 368.5, 0, 1);
		c.mark("oldquay.boat2", 336.9, c.ground(336.9, 383.4, 72), 383.4, 170);
		c.mark("oldquay.boat3", 353.0, c.ground(353.0, 379.0, 72), 379.0, -130);
		c.mark("oldquay.basin", 334.5, c.ground(334.5, 394.4, 72), 394.4, -140);
	}

	private static void rope(Canvas c, double ax, double az, double bx, double bz) {
		double top = F + 0.3;
		double low = c.ground(bx, bz, F - 6) + 0.9;
		Building.span(c, "span_rope", ax, top, az, bx, low, bz, 0);
	}

	// --- Out in the fog --------------------------------------------------------------------------------

	/** Four piles in the mud with a little deck on them, ships once turned round it. Too far for a jump, for now. */
	private static void dolphin(Canvas c) {
		for (int x = 364; x <= 365; x++) {
			for (int z = 362; z <= 363; z++) {
				c.down(x, F - 2, z, (a, y, b) -> y < 68 ? Blocks.CRIMSON_STEM.defaultBlockState() : Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState());
			}
		}

		c.fill(363, F - 1, 361, 366, F - 1, 364, (x, y, z) -> (x == 363 || x == 366) && (z == 361 || z == 364) ? null : OsmaraBlocks.DRIFTWOOD.topSlab());

		for (int y = 68; y < F - 1; y++) {
			c.set(363, y, 362, Canvas.facing(Blocks.LADDER, Direction.WEST));
		}

		c.set(363, F - 1, 362, Canvas.facing(Blocks.LADDER, Direction.WEST));
		c.prop("bollard", 365.4, F, 363.4, 0, 0);
		c.prop("cairn_lamp_off", 365.4, F, 361.9, 0, 0);
		c.prop("nest", 364.4, F, 363.8, 0, 1);
		c.prop("buoys_hung", 366.5, F - 3, 362.5, -90, 1);
		c.mark("find.oldquay.5", 364.5, F, 362.6, 90);
		c.mark("leap.oldquay.leap2", 364.3, F, 362.9, -90);
	}
}
