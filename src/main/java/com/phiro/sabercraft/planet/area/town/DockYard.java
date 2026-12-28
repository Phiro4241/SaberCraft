package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.DockKit.AIR;
import static com.phiro.sabercraft.planet.area.town.DockKit.STONE;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/**
 * Phase 34: what is done in the dock: the painted pad, the dockers' corner on the western ledge (a container with its door open, chairs on its roof), fuel under
 * the southern ledge and the small pad on top of the hill with the way down from it.
 */
final class DockYard {
	/** The middle of the great pad and of the small one. */
	static final double PAD_X = 324.5;
	static final double PAD_Z = 224.5;
	static final double HILL_X = 314.5;
	static final double HILL_Z = 202.0;
	static final int HILL = 104;

	private DockYard() {
	}

	static void build(Canvas c) {
		pad(c);
		corner(c);
		fuel(c);
		hill(c);
		bank(c);
		road(c);
	}

	private static void pad(Canvas c) {
		int y = DockBasin.FLOOR;

		// Plates laid in a ring, a yellow rim driven thin, a grating in the middle that has seen many engines.
		for (int x = 309; x <= 338; x++) {
			for (int z = 210; z <= 238; z++) {
				double d = Math.hypot(x + 0.5 - PAD_X, z + 0.5 - PAD_Z);
				double worn = DockKit.NOISE.fbm(x, z, 5.0, 2);

				if (d < 3.0) {
					c.set(x, y - 1, z, OsmaraBlocks.GRATING);
				} else if (d < 4.1) {
					c.set(x, y - 1, z, worn > 0.3 ? OsmaraBlocks.HULL_GREY : OsmaraBlocks.HULL_YELLOW);
				} else if (d > 11.3 && d < 12.5) {
					c.set(x, y - 1, z, worn > 0.38 ? OsmaraBlocks.DECK_PLATE : worn < -0.45 ? OsmaraBlocks.HULL_RUST : OsmaraBlocks.HULL_YELLOW);
				} else if (d < 11.4 && worn < 0.42) {
					c.set(x, y - 1, z, OsmaraBlocks.DECK_PLATE);
				}
			}
		}

		for (int i = 0; i < 12; i++) {
			double a = Math.toRadians(i * 30 + 15);
			Building.lamp(c, "landing_light", PAD_X + Math.cos(a) * 13.0, y, PAD_Z + Math.sin(a) * 13.0, i * 30.0F, i % 6 == 0 || i % 6 == 5 ? 1 : 0);
		}

		for (int x = 337; x <= 341; x += 4) {
			c.prop("pad_line_4", x + 1.0, y, 215.5, 0.0F, 6);
			c.prop("pad_line_4", x + 1.0, y, 232.5, 0.0F, 6);
		}

		c.prop("pad_arrow", 340.6, y, PAD_Z, 90.0F, 2);
		c.prop("pad_number", 310.4, y, PAD_Z, 90.0F, 2 | 6 << 2);
		c.prop("pad_corner", 309.4, y, 211.4, 0.0F, 2);
		c.prop("pad_corner", 309.4, y, 236.4, -90.0F, 2);

		// Between the ledge and the ship.
		c.prop("cargo_pallet", 307.4, y, 216.8, 6.0F, 0);
		c.prop("cargo_pallet", 308.6, y, 218.6, -14.0F, 3);
		c.prop("cargo_pallet", 307.2, y, 223.3, 90.0F, 1);
		c.prop("handcart", 308.6, y, 221.2, 65.0F, 1);
		c.prop("generator", 307.0, y, 226.0, -90.0F, 1);
		c.prop("cable_4", 306.5, y + 0.1, 228.5, -90.0F, 1);
		c.prop("jack_stand", 311.6, y, 235.4, 30.0F, 1);
		c.prop("jack_stand", 313.2, y, 236.2, -10.0F, 0);
		c.prop("canisters", 310.4, y, 233.8, 100.0F, 2);
		c.prop("broom", 306.5, y, 231.5, -90.0F, 0);
		c.prop("bucket", 306.7, y, 230.6, 0.0F, 0);
		c.prop("tide_mark", 306.5, y + 1.6, 215.5, -90.0F, 1);
		c.prop("tide_mark", 331.5, y + 1.6, 239.5, 180.0F, 0);
		c.prop("mooring_ring", 306.5, y + 1.0, 228.5, -90.0F, 0);
		c.prop("mooring_ring", 334.5, y + 1.0, 239.5, 180.0F, 1);
		c.prop("fenders", 306.5, y + 1.8, 219.5, -90.0F, 1);
		c.prop("fenders", 328.5, y + 1.8, 239.5, 180.0F, 0);
		c.mark("town.dock.pad", PAD_X, y, PAD_Z, -90);
		c.mark("falcon.outside", PAD_X - 11.5, y, PAD_Z + 4.6, 90);
		c.mark("town.dock.cargo", 309.6, y, 219.8, 100);
		c.mark("town.idle.11", 308.8, y, 217.2, 90);
	}

	private static void corner(Canvas c) {
		int y = DockBasin.LEDGE;
		// The container: a bunk at the back, a table, a radio, pictures from home.
		c.prop("container_open", 303.4, y, 226.5, 0.0F, 6);
		c.prop("table_side", 304.2, y + 0.1, 226.0, 90.0F, 2);
		c.prop("radio", 304.2, y + 0.7, 226.0, 100.0F, 0);
		c.prop("stool", 303.3, y + 0.1, 226.5, 0.0F, 1);
		c.prop("photos", 303.9, y + 1.2, 227.6, 90.0F, 8);
		c.prop("poster", 302.9, y + 1.0, 225.6, -90.0F, 3);
		c.prop("shelf_jars", 302.9, y + 1.0, 227.0, -90.0F, 5);
		c.prop("bedroll", 303.4, y + 0.9, 224.2, 90.0F, 1);
		Building.lamp(c, "lantern_hung", 303.4, y + 1, 226.8, 0.0F, 2);
		// Before it: a table under a sail, a fire in a drum, somebody's washing.
		c.prop("table_round", 303.5, y, 231.5, 20.0F, 0);
		c.prop("cups", 303.5, y + 0.76, 231.3, 60.0F, 1);
		c.prop("plates", 303.9, y + 0.76, 231.6, 0.0F, 1);
		c.prop("stool", 304.4, y, 231.7, 0.0F, 2);
		c.prop("stool", 303.2, y, 232.4, 0.0F, 0);
		c.prop("crate_small", 302.6, y, 233.5, 12.0F, 1);
		c.prop("barrel_open", 302.4, y, 230.6, 0.0F, 0);
		c.prop("kelp_pot", 302.5, y, 231.55, 0.0F, 2);
		Building.span(c, "span_laundry", 305.9, 88.4, 220.8, 300.55, 88.3, 232.9, 5);
		// Its roof is level with the street: two chairs, the best seats when a ship comes in.
		c.prop("chair_arm", 303.1, y + 2.5, 225.0, -75.0F, 2);
		c.prop("chair_wood", 303.2, y + 2.5, 226.6, -100.0F, 1);
		c.prop("crate_small", 303.9, y + 2.5, 225.8, 30.0F, 0);
		c.prop("cups", 303.9, y + 2.95, 225.8, 0.0F, 0);
		c.prop("dock_telescope", 304.1, y + 2.5, 227.8, -80.0F, 1);
		// Boards from the street over the gap.
		c.fill(301, 85, 225, 301, 85, 227, OsmaraBlocks.QUAY_BLOCK);

		// A shrine for those who did not come back up.
		c.prop("altar", 302.5, y, 213.6, -90.0F, 3);
		Building.light(c, 303, y + 1, 213, 9);
		Building.lamp(c, "candles", 302.7, y, 212.5, 20.0F, 1);
		c.prop("toy_boat", 302.6, y, 214.7, 60.0F, 3);
		c.prop("kelp_pot", 303.0, y, 215.4, 0.0F, 0);
		c.prop("drawings", 302.5, y + 1.6, 213.5, -90.0F, 7);
		c.prop("bench_wood", 304.7, y, 214.0, 90.0F, 1);
		c.prop("crate_metal", 302.7, y, 217.4, -90.0F, 0);
		c.prop("crate_metal", 302.7, y + 0.76, 217.5, -82.0F, 3);
		c.prop("drum", 302.6, y, 218.7, 0.0F, 2);
		c.prop("tool_rack", 302.5, y + 1.3, 219.9, -90.0F, 12);
		c.mark("town.dock.shrine", 303.7, y, 213.6, 90);
		c.mark("town.dock.corner", 305.0, y, 230.4, -90);
		c.mark("town.dock.corner.seat", 303.2, y, 232.4, 200);
		c.mark("town.dock.roof.seat", 303.1, y + 2.5, 225.0, -75);
		c.mark("town.idle.12", 303.9, y, 233.6, 160);
	}

	private static void fuel(Canvas c) {
		int y = DockBasin.FLOOR;
		c.prop("fuel_tank", 326.4, DockBasin.LEDGE, 241.8, 0.0F, 0);
		c.prop("fuel_tank", 333.6, DockBasin.LEDGE, 241.7, 3.0F, 2);
		c.prop("fuel_pump", 325.4, y, 238.9, 180.0F, 0);
		c.prop("fuel_pump", 327.4, y, 238.9, 180.0F, 1);
		c.prop("fuel_hose", 326.4, y, 238.6, 0.0F, 0);
		c.prop("fuel_hose", 328.4, y, 236.8, 150.0F, 2);
		Building.run(c, "pipe", 6, Direction.NORTH, new int[] {324, 82, 239}, new int[] {330, 82, 239}, new int[] {330, 80, 239});
		c.prop("pipe_valve", 326.5, 81.4, 239.5, 180.0F, 6);
		c.prop("junction_box", 323.5, 81.2, 239.5, 180.0F, 2);
		c.prop("sign_board", 326.5, 84.6, 242.5, 180.0F, 13);
		c.prop("container", 337.4, y, 237.9, 90.0F, 3);
		c.prop("crate_metal", 333.4, y, 238.9, 170.0F, 2);
		c.prop("crate_stack", 341.4, y, 238.4, 175.0F, 2);
		c.prop("canisters", 324.0, y, 238.7, 200.0F, 0);
		c.prop("drum", 332.4, DockBasin.LEDGE, 241.4, 0.0F, 1);
		c.prop("ladder_leaning", 340.2, DockBasin.LEDGE, 242.3, 180.0F, 0);
		c.mark("town.dock.fuel", 326.4, y, 237.6, 0);
		c.mark("town.idle.13", 332.4, y, 237.2, 150);
	}

	// --- The small pad ---------------------------------------------------------------------------------

	private static void hill(Canvas c) {
		int y = HILL;
		DockKit.level(c, 305, 196, 325, 208, y - 1, 126, (x, yy, z) -> x == 305 || x == 325 || z == 196 || z == 208 ? (Noise.hash(x, yy, z, 4) < 0.25F ? OsmaraBlocks.HULL_RUST : OsmaraBlocks.HULL_YELLOW)
				.state() : Noise.hash(x, yy, z, 5) < 0.1F ? OsmaraBlocks.GRATING.state() : OsmaraBlocks.DECK_PLATE.state(), STONE);
		c.prop("pad_ring", HILL_X - 0.6, y, HILL_Z, 0.0F, 7 << 3 | 4 | 1);
		c.prop("pad_number", HILL_X - 1.6, y, HILL_Z, -90.0F, 9 << 2 | 1);
		c.prop("pad_arrow", HILL_X + 8.5, y, HILL_Z, 90.0F, 1);

		for (int i = 0; i < 6; i++) {
			Building.lamp(c, "landing_light", 306.5 + i * 3.6, y, i % 2 == 0 ? 207.4 : 197.0, 0.0F, i == 5 ? 2 : 0);
		}

		DockKit.rail(c, "railing", 305, 208.9, 326, 208.9, y, 5, 81);
		DockKit.rail(c, "railing", 325.9, 205, 325.9, 208.9, y, 5, 82);
		DockKit.rail(c, "railing", 325.9, 196, 325.9, 200, y, 5, 83);
		c.prop("wind_sock", 306.4, y, 208.0, 0.0F, 2);
		c.prop("fuel_tank", 308.4, y, 196.9, 0.0F, 3);
		c.prop("fuel_pump", 311.2, y, 196.8, 0.0F, 2);
		c.prop("fuel_hose", 312.4, y, 197.0, 40.0F, 1);
		c.prop("container", 320.9, y, 197.0, 90.0F, 2);
		c.prop("crate_stack", 316.6, y, 196.8, 4.0F, 0);
		c.prop("cargo_pallet", 324.4, y, 207.0, 12.0F, 2);
		c.prop("bench_wood", 319.0, y, 208.2, 0.0F, 2);
		c.prop("dish", 322.6, y, 208.0, 20.0F, 1);
		c.mark("town.dock.pad2", HILL_X, y, HILL_Z, -90);
		c.mark("town.dock.pad2.edge", 319.0, y, 207.2, 0);
		c.mark("town.dock.pad2.side", 316.5, y, 206.4, 180);

		// Steps along the cut down to the wing of the control tower.
		c.clear(326, y, 200, 337, y + 6, 204);
		DockKit.flight(c, 334, 95, 203, Direction.WEST, 9, 3, OsmaraBlocks.STEEL, STONE);
		c.clear(334, 96, 201, 337, 101, 205);

		for (int x = 326; x <= 334; x += 2) {
			c.prop("railing_1", x + 0.5, 95 + (334 - x) + 0.5, 204.1, 0.0F, x / 2 % 4 | 5 << 2);
		}

	}

	/**
	 * The bank between the hall's arches and the small pad: a gallery runs over the arches, as deep as a ship's nose needs that turns over the
	 * pad (17.5 round {@link #PAD_X}, {@link #PAD_Z}); the rest hangs over it on corbels. Watchmen live there.
	 */
	private static void bank(Canvas c) {
		int y = 94;
		c.clear(304, y, 206, 335, y + 2, 209);
		c.fill(304, y - 1, 206, 335, y - 1, 207, (x, yy, z) -> DockKit.floor(x, z));
		c.fill(304, y - 1, 208, 335, y - 1, 208, (x, yy, z) -> x < 314 || x > 333 || c.open(x, yy, z + 1) ? OsmaraBlocks.QUAY.full() : x % 2 == 0 ? OsmaraBlocks.HULL_YELLOW.state() : OsmaraBlocks.QUAY.full());
		// Their huts' fronts, out of whatever ships left behind.
		c.fill(304, y, 205, 335, y + 2, 205, (x, yy, z) -> {
			int hut = (x - 304) / 5;
			float r = Noise.hash(x, yy, z, 54);

			if (Math.floorMod(x - 304, 5) == 0) {
				return OsmaraBlocks.QUAY.full();
			}

			return switch (hut % 3) {
				case 0 -> r < 0.2F ? OsmaraBlocks.HULL_RUST.state() : OsmaraBlocks.HULL_TEAL.state();
				case 1 -> r < 0.15F ? OsmaraBlocks.QUAY_BLOCK.state() : OsmaraBlocks.PLASTER_SAND.state();
				default -> OsmaraBlocks.DRIFTWOOD.full();
			};
		});

		// What hangs over it.
		for (int x = 303; x <= 335; x++) {
			if (c.open(x, y + 3, 206)) {
				continue;
			}

			boolean rib = Math.floorMod(x - 305, 5) == 0;
			c.clear(x, y + 3, 207, x, y + 3, 209);
			c.fill(x, y + 3, 206, x, y + 3, rib ? 207 : 206, OsmaraBlocks.QUAY);
			corbel(c, x, y + 3, rib ? 208 : 207);

			if (!c.open(x, y + 5, 207)) {
				c.fill(x, y + 4, 207, x, y + 4, rib ? 208 : 207, OsmaraBlocks.QUAY);
				corbel(c, x, y + 4, rib ? 209 : 208);
			}

			if (rib && !c.open(x, y + 5, 208)) {
				c.set(x, y + 5, 209, OsmaraBlocks.QUAY.stairs(Direction.NORTH));
			}
		}

		DockKit.face(c, 303, y + 5, 208, 327, y + 8, 208, (x, yy, z) -> !c.open(x, yy, z + 1) ? null : yy == y + 5 ? DockKit.COPING.at(x, yy, z) : DockKit.ROCK.at(x, yy, z));

		for (int x : new int[] {306, 312, 322, 327}) {
			DockKit.wall(c, "porthole_lit", x, y + 1.1, 206, Direction.SOUTH, x);
		}

		// A rail, but none where the noses swing.
		DockKit.rail(c, "railing", 304, 208.9, 313, 208.9, y, 5, 85);
		c.prop("chair_wood", 308.4, y, 206.6, 20.0F, 3);
		c.prop("barrel", 309.4, y, 206.5, 0.0F, 3);
		c.prop("cups", 309.4, y + 0.92, 206.5, 0.0F, 1);
		c.prop("planter", 307.0, y, 208.4, 0.0F, 3);
		c.prop("kelp_pot", 311.5, y, 208.4, 0.0F, 1);
		c.prop("bench_wood", 318.0, y, 206.4, 0.0F, 1);
		c.prop("oars", 324.5, y, 206.5, 0.0F, 0);
		c.prop("shrub_dry", 334.4, y, 208.5, 0.0F, 2);
		c.prop("vent_roof", 330.4, y, 206.4, 0.0F, 1);
		Building.span(c, "span_laundry", 314.6, y + 2.7, 206.9, 321.4, y + 2.7, 206.9, 2);
		c.mark("town.dock.gallery", 310.6, y, 207.5, 0);
		DockKit.put(c, "dock_letters", 318.0, 100.4, 209.5, 0.0F, 1);
		DockKit.wall(c, "vines_wall", 308, 100.0, 209, Direction.SOUTH, 2);
		DockKit.wall(c, "vines_wall", 313, 100.0, 209, Direction.SOUTH, 4);
		DockKit.wall(c, "vines_wall", 323, 100.0, 209, Direction.SOUTH, 1);
		// The dock's southern wall, under the street.
		DockKit.wall(c, "vines_wall", 309, 85.0, 239, Direction.NORTH, 5);
		DockKit.wall(c, "vines_wall", 314, 84.2, 239, Direction.NORTH, 0);
		DockKit.wall(c, "tide_mark", 311, 82.4, 239, Direction.NORTH, 1);
		DockKit.wall(c, "mooring_ring", 313, 81.6, 239, Direction.NORTH, 0);
		DockKit.wall(c, "poster", 308, 81.0, 239, Direction.NORTH, 4);
	}

	private static void corbel(Canvas c, int x, int y, int z) {
		c.set(x, y, z, OsmaraBlocks.QUAY.stairs(Direction.NORTH, true));
	}

	/** From the small pad westwards, then down along the back of the gate's wall to the street. */
	private static void road(Canvas c) {
		int y = HILL;
		DockKit.level(c, 293, 201, 304, 206, y - 1, 126, (x, yy, z) -> z == 206 ? DockKit.COPING.at(x, yy, z) : Noise.hash(x, yy, z, 6) < 0.3F ? OsmaraBlocks.SHELL_GRIT.state() : OsmaraBlocks.ROAD
				.state(), STONE);
		c.clear(292, y, 200, 304, y + 6, 200);
		// 18 steps in one line, a cheek of stone on either side.
		c.clear(292, 86, 204, 297, 126, 224);

		for (int k = 0; k < 18; k++) {
			int z = 221 - k;

			for (int x : new int[] {293, 297}) {
				c.down(x, 86 + k, z, STONE);
				c.set(x, 86 + k + 1, z, OsmaraBlocks.QUAY.stairs(Direction.NORTH));
			}

			if (z % 6 == 3) {
				// Buttresses towards the town.
				c.down(292, 84 + k, z, STONE);
				c.set(292, 85 + k, z, OsmaraBlocks.QUAY.stairs(Direction.EAST));
			}
		}

		DockKit.flight(c, 294, 86, 221, Direction.NORTH, 18, 3, OsmaraBlocks.QUAY, STONE);
		c.fill(293, 86, 222, 293, 87, 222, OsmaraBlocks.QUAY);
		c.set(293, 88, 222, Blocks.CHISELED_NETHER_BRICKS);
		c.fill(297, 86, 222, 297, 87, 222, OsmaraBlocks.QUAY);
		c.set(297, 88, 222, Blocks.CHISELED_NETHER_BRICKS);
		// Half way: a niche somebody keeps candles in.
		c.set(293, 97, 211, AIR);
		c.prop("sign_post", 293.1, y, 202.3, 0.0F, 0);
		c.prop("rock_cluster", 299.0, y, 200.4, 20.0F, 3);
		c.prop("shrub_dry", 296.5, y, 201.0, 0.0F, 1);
		DockKit.rail(c, "railing_rope", 298, 206.8, 304, 206.8, y, 0, 84);
		c.mark("town.dock.road", 294.5, y, 203.0, 0);
	}
}
