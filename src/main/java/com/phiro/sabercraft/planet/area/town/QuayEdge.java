package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.DockKit.AIR;
import static com.phiro.sabercraft.planet.area.town.DockKit.COPING;
import static com.phiro.sabercraft.planet.area.town.DockKit.QUAY_WALL;
import static com.phiro.sabercraft.planet.area.town.DockKit.STONE;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/**
 * Phase 34: the quay: the promenade (feet 86), its wall down to the sea floor 20 below, the mole with the great lamp at its end, the lower ledge (feet 80) that
 * runs under the mole, and what was built and hidden along it.
 */
final class QuayEdge {
	/** The great lamp: its foot, its flame. */
	static final double LAMP_X = 344.5;
	static final double LAMP_Z = 264.5;
	static final int LAMP_Y = 88;
	/** Feet on the lower ledge. */
	static final int LOW = 80;

	private QuayEdge() {
	}

	static void build(Canvas c) {
		ground(c);
		ledge(c);
		mole(c);
		lamp(c);
		den(c);
		things(c);
	}

	private static void ground(Canvas c) {
		DockKit.level(c, 306, 260, 326, 274, 85, 112, DockKit.PROMENADE, STONE);
		DockKit.level(c, 316, 249, 326, 260, 85, 112, DockKit.PROMENADE, STONE);
		DockKit.level(c, 306, 284, 331, 298, 85, 126, DockKit.PROMENADE, STONE);

		// The wall under the edge, straight, whatever the cliff did.
		for (int z = 251; z <= 275; z++) {
			for (int x = 323; x <= 326; x++) {
				c.down(x, 84, z, QUAY_WALL);
			}
		}

		for (int z = 283; z <= 298; z++) {
			for (int x = 328; x <= 331; x++) {
				c.down(x, 84, z, QUAY_WALL);
			}
		}

		c.clear(327, 80, 251, 337, 96, 260);
		c.clear(327, 80, 268, 337, 96, 275);
		c.clear(332, 74, 283, 340, 100, 298);
		DockKit.face(c, 323, 58, 251, 327, 84, 275, QUAY_WALL);
		DockKit.face(c, 330, 58, 283, 332, 84, 298, QUAY_WALL);
		c.fill(326, 85, 251, 326, 85, 274, COPING);
		c.fill(331, 85, 284, 331, 85, 298, COPING);
		inlays(c);

		// Where a stone went over the edge.
		c.set(326, 85, 271, OsmaraBlocks.QUAY.slab());
		c.set(326, 85, 272, AIR);
		c.set(326, 84, 272, OsmaraBlocks.QUAY.stairs(Direction.WEST));
		c.set(331, 85, 293, OsmaraBlocks.QUAY.slab());
	}

	/** What the masons laid into the paving: two lines of smooth stones for the carts, a gutter along the edge, a wind rose on the plaza. */
	private static void inlays(Canvas c) {
		for (int z = 249; z <= 298; z++) {
			boolean south = z >= 284;

			if (z > 274 && !south) {
				continue;
			}

			for (int x : new int[] {322, 324}) {
				if (z >= 261 && Noise.hash(x, 0, z, 51) > 0.1F) {
					c.set(x, 85, z, OsmaraBlocks.QUAY_BLOCK);
				}
			}

			if (z % 5 == 1) {
				c.set(south ? 330 : 325, 85, z, OsmaraBlocks.GRATING);
			}
		}

		for (int x = 313; x <= 321; x++) {
			for (int z = 260; z <= 268; z++) {
				int a = Math.abs(x - 317);
				int b = Math.abs(z - 264);
				double r = Math.hypot(a, b);

				if (r > 4.5 || Noise.hash(x, 0, z, 52) < 0.06F) {
					continue;
				}

				boolean point = Math.min(a, b) == 0 || a == 1 && b == 1;
				c.set(x, 85, z, r > 3.6 ? point ? OsmaraBlocks.HULL_RUST.state() : OsmaraBlocks.COBBLES_WET.state() : point ? OsmaraBlocks.MASONRY.full()
						: a == b ? OsmaraBlocks.QUAY.full() : OsmaraBlocks.QUAY_BLOCK.state());
			}
		}

		c.set(317, 85, 264, OsmaraBlocks.GRATING);
	}

	private static void ledge(Canvas c) {
		// A step half way down the wall: boats of the poor lay here.
		for (int z = 251; z <= 274; z++) {
			for (int x = 327; x <= 330; x++) {
				c.down(x, LOW - 1, z, QUAY_WALL);
				c.set(x, LOW - 1, z, x == 330 ? COPING.at(x, LOW - 1, z) : DockKit.floor(x, z));
				c.clear(x, LOW, z, x, 84, z);
			}
		}

		DockKit.face(c, 327, 58, 251, 331, LOW - 2, 274, QUAY_WALL);
		// Down from the quay.
		c.fill(327, LOW - 1, 259, 328, 84, 260, STONE);
		c.fill(327, 85, 259, 328, 85, 260, COPING);
		DockKit.flight(c, 328, LOW, 253, Direction.SOUTH, 6, 2, OsmaraBlocks.QUAY, STONE);
		DockKit.rail(c, "railing", 328.9, 259, 328.9, 261, 86, 0, 91);
		DockKit.rail(c, "railing", 326.9, 258, 326.9, 259, 86, 0, 92);
		// The stone is wet for ever here.
		c.set(329, LOW - 1, 256, OsmaraBlocks.QUAY.slab());
		c.prop("boat_row_upturned", 329.4, LOW, 271.6, 8.0F, 1);
		c.prop("oars", 327.5, LOW, 269.5, -90.0F, 1);
		c.prop("mooring_ring", 327.5, LOW + 1.4, 270.8, -90.0F, 0);
		c.prop("mooring_ring", 327.5, LOW + 1.4, 251.6, -90.0F, 1);
		c.prop("fenders", 327.5, LOW + 2.6, 273.5, -90.0F, 0);
		c.prop("tide_mark", 327.5, LOW + 2.4, 268.8, -90.0F, 0);
		c.prop("tide_gauge", 330.2, LOW, 260.4, -90.0F, 0);
		c.prop("crab_pots", 329.8, LOW - 0.44, 257.4, 90.0F, 2);
		c.prop("bollard", 330.2, LOW, 254.5, 0.0F, 1);
		c.prop("bollard", 330.2, LOW, 269.4, 0.0F, 2);
		c.prop("bench_stone", 329.8, LOW, 252.0, -90.0F, 0);
		c.prop("rope_coil", 328.0, LOW, 251.7, 0.0F, 1);
		c.mark("town.quay.ledge", 329.5, LOW, 254.6, -90);
		c.mark("town.quay.ledge.seat", 329.8, LOW, 252.0, -90);
	}

	private static void mole(Canvas c) {
		// Straight out, 7 wide, its flanks a little thicker below; a round head 13 across.
		for (int x = 327; x <= 351; x++) {
			for (int z = 256; z <= 273; z++) {
				double head = Math.hypot(x + 0.5 - LAMP_X, z + 0.5 - LAMP_Z);
				boolean top = z >= 261 && z <= 267 && x <= 344 || head <= 6.4;
				boolean foot = z >= 260 && z <= 268 && x > 330 && x <= 344 || head <= 7.2;

				if (foot) {
					c.down(x, 71, z, QUAY_WALL);

					if (!top && c.isAir(x, 72, z)) {
						c.set(x, 72, z, OsmaraBlocks.QUAY.slab());
					}
				}

				if (top) {
					c.down(x, 84, z, QUAY_WALL);
					boolean edge = x <= 340 ? z == 261 || z == 267 : head > 5.4;
					c.set(x, 85, z, edge && x > 326 ? COPING.at(x, 85, z) : Math.abs(z - 264) <= 1 && x < 340 ? OsmaraBlocks.COBBLES_WET.state() : DockKit.PROMENADE.at(x, 85, z));
					c.clear(x, 86, z, x, 112, z);
				}
			}
		}

		DockKit.face(c, 327, 58, 260, 351, 84, 268, QUAY_WALL);
		DockKit.face(c, 337, 58, 257, 351, 84, 272, QUAY_WALL);
		// The tide staff on its head: one block red, one white, a long mark every five. Nobody has read it for years.
		for (int y = 62; y <= 84; y++) {
			int half = y % 5 == 0 ? 1 : 0;

			for (int z = 264 - half; z <= 264 + half; z++) {
				int x = 353;

				while (x > 345 && c.open(x, y, z)) {
					x--;
				}

				if (Noise.hash(x, y, z, 53) > 0.08F) {
					c.set(x, y, z, half == 1 || y % 2 == 0 ? OsmaraBlocks.HULL_WHITE : OsmaraBlocks.HULL_RED);
				}
			}
		}

		// The ledge goes through under its root, a boat's cellar beside it.
		c.clear(327, LOW, 261, 330, LOW + 3, 267);
		c.fill(327, LOW - 1, 261, 330, LOW - 1, 267, (x, y, z) -> DockKit.floor(x, z + 3));

		for (int z : new int[] {261, 267}) {
			c.set(327, LOW + 3, z, OsmaraBlocks.QUAY.stairs(Direction.WEST, true));
			c.set(330, LOW + 3, z, OsmaraBlocks.QUAY.stairs(Direction.EAST, true));
		}

		c.clear(331, LOW, 263, 331, LOW + 2, 265);
		c.set(331, LOW + 2, 263, OsmaraBlocks.QUAY.stairs(Direction.NORTH, true));
		c.set(331, LOW + 2, 265, OsmaraBlocks.QUAY.stairs(Direction.SOUTH, true));

		// An arch right through it: one sees the bay on the other side, small.
		for (int z = 256; z <= 273; z++) {
			c.clear(334, 66, z, 337, 71, z);
			c.clear(333, 66, z, 338, 69, z);
			c.set(333, 70, z, c.isAir(332, 70, z) ? AIR : OsmaraBlocks.QUAY.stairs(Direction.WEST, true));
			c.set(338, 70, z, c.isAir(339, 70, z) ? AIR : OsmaraBlocks.QUAY.stairs(Direction.EAST, true));
		}

		// Rings, fenders, ropes that lead down; a rail with a hole in it.
		DockKit.rail(c, "railing_rope", 331, 261.15, 338, 261.15, 86, 0, 93);
		DockKit.rail(c, "railing_rope", 329, 267.85, 333, 267.85, 86, 0, 94);

		for (int x = 334; x <= 342; x += 4) {
			c.prop("bollard", x + 0.5, 86, x % 8 == 6 ? 267.3 : 261.7, 0.0F, x / 4);
		}

		for (int i = 0; i < 5; i++) {
			double a = Math.toRadians(-70 + i * 35);
			c.prop("bollard", LAMP_X + Math.cos(a) * 5.7, 86, LAMP_Z + Math.sin(a) * 5.7, i * 40.0F, i);
		}

		c.prop("mooring_ring", 336.5, 82.6, 268.5, 0.0F, 0);
		c.prop("mooring_ring", 339.5, 82.6, 260.5, 180.0F, 1);
		c.prop("fenders", 332.5, 83.0, 268.5, 0.0F, 1);
		c.prop("fenders", 335.5, 83.0, 260.5, 180.0F, 0);
		c.prop("tide_mark", 341.5, 81.0, 271.5, 0.0F, 1);
	}

	private static void lamp(Canvas c) {
		int x = 344;
		int z = 264;
		// Two steps round its foot, hollowed by those who sat there.
		c.fill(x - 2, 86, z - 2, x + 2, 86, z + 2, (a, y, b) -> {
			int dx = a - x;
			int dz = b - z;

			if (Math.abs(dx) < 2 && Math.abs(dz) < 2) {
				return Blocks.CHISELED_NETHER_BRICKS.defaultBlockState();
			}

			if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
				return OsmaraBlocks.QUAY.slab();
			}

			return OsmaraBlocks.QUAY.stairs(dx == -2 ? Direction.EAST : dx == 2 ? Direction.WEST : dz == -2 ? Direction.SOUTH : Direction.NORTH);
		});
		c.fill(x - 1, 87, z - 1, x + 1, 87, z + 1, (a, y, b) -> a == x && b == z ? OsmaraBlocks.QUAY_BLOCK.state() : a != x && b != z ? OsmaraBlocks.QUAY.slab()
				: OsmaraBlocks.QUAY.stairs(a < x ? Direction.EAST : a > x ? Direction.WEST : b < z ? Direction.SOUTH : Direction.NORTH));
		c.prop("quay_lamp_post", LAMP_X, LAMP_Y, LAMP_Z, -90.0F, 0);
		c.prop("quay_lamp_head", LAMP_X, LAMP_Y + 7.3, LAMP_Z, -90.0F, 0);
		c.prop("look_shine", LAMP_X - 0.432, LAMP_Y + 0.9, LAMP_Z + 0.179, 67.5F, 0);
		// What people have put there.
		Building.lamp(c, "lantern", 342.7, 86.5, 265.4, 30.0F, 0);
		Building.lamp(c, "candles", 342.6, 86.5, 263.3, 70.0F, 1);
		c.prop("toy_boat", 342.4, 86.5, 264.1, 120.0F, 1);
		c.prop("toy_boat", 343.6, 87.0, 266.5, 10.0F, 4);
		c.prop("shells", 341.6, 86, 265.8, 0.0F, 2);
		c.prop("candles_off", 345.4, 87.0, 266.15, 0.0F, 0);
		c.prop("kelp_pot", 341.7, 86, 262.7, 0.0F, 2);
		c.prop("doll", 345.6, 87.0, 262.5, 170.0F, 3);
		c.prop("lifebuoy", 344.5, 88.2, 265.3, 0.0F, 0);
		c.prop("bench_iron", 340.9, 86, 268.2, -62.0F, 0);
		c.prop("bench_iron", 346.2, 86, 259.7, -165.0F, 2);
		c.mark("town.quay", 341.0, 86, 264.5, -90);
		c.mark("town.quay.lamp", 341.6, 86, 264.9, -90);
		c.mark("town.quay.edge", 349.3, 86, 264.5, -90);
		c.mark("town.quay.bench.seat", 341.02, 86, 268.26, -62);
		c.mark("town.quay.bench2.seat", 346.22, 86, 259.62, -165);
	}

	/** Under the market's end, behind the ledge: a cellar for boats that has become somebody's kingdom. */
	private static void den(Canvas c) {
		c.fill(320, LOW - 1, 261, 326, LOW + 3, 267, STONE);
		c.clear(321, LOW, 262, 325, LOW + 2, 266);
		c.fill(321, LOW - 1, 262, 325, LOW - 1, 266, OsmaraBlocks.QUAY_BLOCK);
		c.clear(326, LOW, 264, 326, LOW + 1, 264);
		c.set(326, LOW + 2, 264, OsmaraBlocks.QUAY.stairs(Direction.WEST, true));
		c.prop("curtain", 325.5, LOW, 264.5, 90.0F, 5);
		c.prop("boat_row", 322.6, LOW, 263.0, 90.0F, 3);
		c.prop("cushions", 322.4, LOW + 0.4, 263.0, 0.0F, 1);
		c.prop("table_low", 323.4, LOW, 265.2, 5.0F, 1);
		Building.lamp(c, "candles", 323.4, LOW + 0.42, 265.2, 0.0F, 2);
		c.prop("toy_blocks", 324.6, LOW, 265.6, 20.0F, 0);
		c.prop("doll", 322.2, LOW, 265.9, 140.0F, 1);
		Building.lamp(c, "lantern_hung", 322.3, LOW + 2.0, 265.3, 30.0F, 1);
		Building.light(c, 322, LOW + 2, 263, 12);
		DockKit.wall(c, "drawings", 321, LOW + 1.0, 264, Direction.EAST, 2);
		DockKit.wall(c, "drawings", 323, LOW + 1.1, 266, Direction.NORTH, 13);
		DockKit.wall(c, "shelf_shells", 324, LOW + 1.2, 262, Direction.SOUTH, 3);
		c.prop("chest", 321.6, LOW, 265.8, 135.0F, 1);
		c.prop("crab_pots", 325.2, LOW, 262.6, 0.0F, 1);
		c.prop("figurehead", 321.5, LOW + 1.0, 262.5, -45.0F, 1);
		c.mark("town.quay.den", 324.2, LOW, 264.4, 90);
		c.mark("find.town.8", 322.6, LOW, 264.5, -45);
		c.zone("in.quay.den", 320, LOW - 1, 261, 327, LOW + 3, 268, true);
	}

	private static void things(Canvas c) {
		int y = 86;

		for (int z : new int[] {252, 268, 274}) {
			c.prop("bollard", 325.4, y, z + 0.5, z * 30.0F, z);
		}

		c.prop("capstan", 323.6, y, 270.4, 0.0F, 1);
		c.prop("bench_iron", 323.4, y, 273.0, -90.0F, 1);
		c.prop("bench_wood", 324.6, y, 262.4, -90.0F, 2);
		c.prop("tide_bell_small", 325.2, y, 267.6, 90.0F, 1);
		c.prop("anchor_big", 319.6, y, 272.6, 60.0F, 0);
		c.prop("net_poles", 316.8, y, 270.9, 90.0F, 1);
		c.prop("fish_table", 315.0, y, 268.8, 100.0F, 1);
		c.prop("buoy_big", 310.2, y, 261.8, 20.0F, 1);
		c.prop("crab_pots", 324.8, y, 271.3, 90.0F, 1);
		c.prop("planter", 317.0, y, 260.6, 0.0F, 1);
		c.prop("cargo_pallet", 318.4, y, 274.0, 5.0F, 1);
		c.prop("boat_row", 321.4, y, 268.4, 200.0F, 6);
		c.prop("holo_billboard", 307.4, y, 267.4, -120.0F, 0);

		// The southern quay: racks, a small crane, cargo for the lift.
		c.prop("crane_quay", 329.6, y, 292.6, -90.0F, 1);
		c.prop("bollard_pair", 330.5, y, 285.6, 90.0F, 0);
		c.prop("bollard", 330.4, y, 295.4, 0.0F, 1);
		c.prop("bench_iron", 329.2, y, 296.9, -90.0F, 2);
		c.prop("fish_rack", 322.4, y, 293.4, 0.0F, 0);
		c.prop("fish_rack", 322.8, y, 295.4, 4.0F, 1);
		c.prop("smoke_rack", 319.6, y, 294.6, -90.0F, 1);
		c.prop("cargo_pallet", 325.2, y, 290.6, -20.0F, 2);
		c.prop("container", 323.4, y, 287.0, 84.0F, 4);
		c.prop("crate_stack", 326.4, y, 294.4, 80.0F, 1);
		c.prop("net_heap", 325.6, y, 296.8, 30.0F, 0);
		c.prop("barrel", 320.2, y, 297.2, 0.0F, 2);
		c.prop("barrel_open", 321.2, y, 297.4, 0.0F, 2);
		c.prop("anchor", 318.4, y, 290.2, 40.0F, 1);
		c.prop("boat_row_broken", 316.4, y, 297.0, 80.0F, 0);
		c.prop("sign_post", 312.6, y, 297.6, 20.0F, 0);
		Building.pole(c, 318.4, 89.8, 291.6);
		Building.span(c, "span_nets", 318.4, 89.8, 291.6, 325.8, 90.0, 298.2, 1);

		// Boats' ropes lead over the edge, every one still tied (the boats: QuayFloor).
		c.mark("town.quay.north", 324.4, y, 264.9, -90);
		c.mark("town.quay.south", 329.8, y, 290.2, -90);
		c.mark("town.quay.plaza", 318.5, y, 264.5, -90);
		c.mark("town.idle.16", 323.4, y, 271.7, -80);
		c.mark("town.idle.17", 328.8, y, 294.4, -100);
		c.mark("town.idle.18", 315.2, y, 270.2, 170);
	}
}
