package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.TownKit.G;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Phase 34: what lies under the town: the old cistern with its pillars, the pumps, a store nobody pays duty on, the cantina's cellar, the long way south behind a grate. */
final class TownTunnels {
	private static final Direction N = Direction.NORTH;
	private static final Direction E = Direction.EAST;
	private static final Direction S = Direction.SOUTH;
	private static final Direction W = Direction.WEST;
	/** Feet in the cistern; in the store and the cellar. */
	static final int DEEP = G - 10;
	static final int CELLAR = G - 8;
	/** The grate: two wide (x 264, 265), three high. */
	static final int GRATE = 303;
	private static final Paint BRICK = Canvas.mix(361, OsmaraBlocks.QUAY, OsmaraBlocks.QUAY, Blocks.CRACKED_NETHER_BRICKS, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.SHELFSTONE_DARK);
	private static final Paint FLOOR = Canvas.worn(362, 0.35F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.COBBLES_WET, OsmaraBlocks.ALGAE_CRUST);

	private TownTunnels() {
	}

	static void build(Canvas c) {
		cistern(c);
		way(c);
		pumps(c);
		store(c);
		cellar(c);
		south(c);
		c.zone("quarter.tunnels", 254, DEEP - 4, 274, 300, G - 3.5, 299, true);
		c.zone("quarter.tunnels", 262, DEEP, 298, 291, DEEP + 4, 322, true);
	}

	/** Down from the wash house, twelve steps, two wide, hollow. */
	private static void way(Canvas c) {
		int top = TownGround.SOUTH;

		for (int i = 0; i < 12; i++) {
			int z = 278 + i;
			int y = top - 1 - i;

			for (int x = 254; x <= 257; x++) {
				boolean side = x == 254 || x == 257;

				for (int h = y; h <= Math.min(top - 1, y + 5); h++) {
					if (side) {
						c.set(x, h, z, BRICK.at(x, h, z));
					} else if (h == y) {
						c.set(x, h, z, Noise.hash(x, h, z, 363) < 0.35F ? OsmaraBlocks.QUAY.slab() : OsmaraBlocks.QUAY.stairs(N));
						c.set(x, h - 1, z, OsmaraBlocks.QUAY_BLOCK);
					} else if (h <= y + 3 || i < 4) {
						c.set(x, h, z, TownKit.AIR);
					} else {
						c.set(x, h, z, OsmaraBlocks.QUAY.full());
					}
				}

				if (!side && i < 4) {
					c.clear(x, top, z, x, top + 1, z);
				}
			}
		}

		// Its rim above: a low wall, an arch at its deep end, a lantern.
		c.fill(254, top, 278, 254, top, 282, OsmaraBlocks.QUAY.wall);
		c.fill(257, top, 278, 257, top, 282, OsmaraBlocks.QUAY.wall);
		c.fill(254, top, 282, 257, top, 282, OsmaraBlocks.QUAY.full());
		c.fill(255, top + 1, 282, 256, top + 1, 282, OsmaraBlocks.QUAY.slab());
		TownKit.wall(c, "tide_mark", 256, top, 283, S, 1);
		Building.lamp(c, "lamp_crook", 257.6, top, 277.4, 90, 2);
		TownKit.mark(c, "tunnel.in2", 256.0, top, 276.4, 0);
		TownKit.wall(c, "lamp_cage", 256, DEEP + 6, 285, W, 2);
		// The foot of the stairs, a doorway into the hall.
		TownKit.vault(c, 255, DEEP, 290, 256, DEEP + 2, 292, BRICK, FLOOR, BRICK);
		c.clear(257, DEEP, 290, 257, DEEP + 2, 291);
		c.set(257, DEEP + 2, 290, OsmaraBlocks.QUAY.stairs(N, true));
		c.set(257, DEEP + 2, 291, OsmaraBlocks.QUAY.stairs(S, true));
	}

	/** The cistern: a hall on nine pillars; a hand of water is left in it, and a boat that was once needed down here. x 258-271, z 286-297. */
	private static void cistern(Canvas c) {
		int y = DEEP;
		TownKit.vault(c, 258, y, 286, 271, y + 5, 297, BRICK, FLOOR, BRICK);
		TownKit.vault(c, 260, y - 3, 288, 269, y - 1, 295, Canvas.mix(364, OsmaraBlocks.TILES_SEA, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.TILES_SEA), Canvas.mix(365, OsmaraBlocks.TILES_SEA, OsmaraBlocks.ALGAE_CRUST), BRICK);

		for (int x = 260; x <= 269; x++) {
			for (int z = 288; z <= 295; z++) {
				c.air(x, y - 1, z);

				if (x < 268 || z > 290) {
					c.water(x, y - 3, z);
				}
			}
		}

		// Steps into it.
		for (int i = 0; i < 3; i++) {
			c.fill(269 - i, y - 3, 288, 269 - i, y - 1 - i, 289, OsmaraBlocks.QUAY.full());
			c.set(269 - i, y - 1 - i, 288, OsmaraBlocks.QUAY.stairs(E));
			c.set(269 - i, y - 1 - i, 289, OsmaraBlocks.QUAY.stairs(E));
		}

		// Pillars and the arches between them.
		int[] px = {261, 265, 269};
		int[] pz = {287, 291, 296};

		for (int x : px) {
			for (int z : pz) {
				c.fill(x, y - 3, z, x, y + 5, z, (a, b, d) -> b == y ? OsmaraBlocks.QUAY.full() : b > y + 3 ? OsmaraBlocks.QUAY_BLOCK.state() : OsmaraBlocks.MASONRY.full());

				for (Direction side : Direction.Plane.HORIZONTAL) {
					int ax = x + side.getStepX();
					int az = z + side.getStepZ();

					if (c.isAir(ax, y + 5, az)) {
						c.set(ax, y + 5, az, OsmaraBlocks.QUAY.full());
					}

					if (c.isAir(ax, y + 4, az)) {
						c.set(ax, y + 4, az, OsmaraBlocks.QUAY.stairs(side.getOpposite(), true));
					}
				}
			}

			c.fill(x, y + 5, 286, x, y + 5, 297, OsmaraBlocks.QUAY.full());
		}

		// Planks from pillar to pillar over the water.
		for (int x = 260; x <= 269; x++) {
			for (int z = 292; z <= 293; z++) {
				if (Noise.hash(x, 3, z, 366) < 0.88F && c.isAir(x, y - 1, z)) {
					c.set(x, y - 1, z, (Noise.hash(x, 4, z, 367) < 0.3F ? OsmaraBlocks.BOATWOOD : OsmaraBlocks.DRIFTWOOD).topSlab());
				}
			}
		}

		c.prop("boat_row", 262.8, y - 2.1, 290.0, 70, 5);
		c.prop("tide_gauge", 268.6, y - 3, 295.4, 0, 0);
		TownKit.wall(c, "tide_mark", 264, y + 2.2, 286, S, 0);
		TownKit.wall(c, "tide_mark", 267, y + 3.1, 286, S, 1);
		TownKit.wall(c, "vines_wall", 271, y + 3, 295, W, 1);
		TownKit.wall(c, "drawings", 258, y + 0.9, 295, E, 6);
		TownKit.wall(c, "lamp_cage", 258, y + 2, 288, E, 1);
		TownKit.wall(c, "lamp_cage", 271, y + 2, 288, W, 0);
		TownKit.wall(c, "lamp_cage", 262, y + 2, 297, N, 2);
		Building.lamp(c, "lantern", 270.6, y, 296.6, 0, 1);
		c.prop("bench_wood", 270.4, y, 293.0, 90, 0);
		c.prop("crate_small", 270.7, y, 294.6, 20, 1);
		c.prop("bucket", 258.6, y, 293.4, 0, 0);
		c.prop("bones", 266.5, y - 2.2, 294.2, 40, 1);
		Building.light(c, 263, y + 3, 294, 12);
		Building.light(c, 267, y + 3, 289, 12);
		Building.run(c, "pipe", 4, N, new int[] {259, y + 4, 297}, new int[] {270, y + 4, 297});
		TownKit.mark(c, "tunnel.hall", 259.0, y, 290.9, -90);
	}

	/** The pump room: three stand still, the fourth has been running for somebody for years. x 274-283, z 287-294. */
	private static void pumps(Canvas c) {
		int y = DEEP;
		TownKit.vault(c, 274, y, 287, 283, y + 4, 294, Canvas.worn(371, 0.25F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.HULL_RUST, OsmaraBlocks.QUAY), Canvas.worn(372, 0.3F, OsmaraBlocks.DECK_PLATE, OsmaraBlocks.GRATING), BRICK);
		c.clear(272, y, 292, 273, y + 2, 293);
		c.fill(272, y - 1, 292, 273, y - 1, 293, OsmaraBlocks.QUAY_BLOCK);
		TownKit.against(c, "machine_tall", 275, y, 287, S, 0, 0);
		TownKit.against(c, "machine_tall", 278, y, 287, S, 0, 1);
		TownKit.against(c, "machine_tall", 281, y, 287, S, 0, 2);
		c.prop("generator", 281.4, y, 293.2, 180, 1);
		c.prop("machine_block", 276.5, y, 293.6, 180, 0);
		c.prop("machine_block", 277.5, y, 293.6, 180, 1);
		c.prop("console", 279.0, y, 290.4, 180, 1);
		TownKit.wall(c, "pipe_valve", 276, y + 2, 287, S, 3);
		TownKit.wall(c, "pipe_valve", 279, y + 2.4, 287, S, 9);
		Building.run(c, "pipe", 1, S, new int[] {274, y + 3, 287}, new int[] {283, y + 3, 287});
		Building.run(c, "pipe", 6, N, new int[] {274, y + 3, 294}, new int[] {280, y + 3, 294}, new int[] {280, y + 1, 294});
		TownKit.wall(c, "fan_wall", 283, y + 2.4, 291, W, 1);
		TownKit.wall(c, "shelf_tools", 274, y + 1.2, 290, E, 2);
		c.prop("gas_bottles", 274.5, y, 288.6, -90, 0);
		c.prop("canisters", 283.4, y, 292.0, 0, 2);
		c.prop("rubble", 274.9, y, 291.0, 0, 3);
		TownKit.wall(c, "lamp_cage", 280, y + 2.6, 287, S, 2);
		Building.lamp(c, "lantern_hung", 278.5, y + 4, 291.5, 0, 0);
		Building.light(c, 282, y + 2, 292, 12);
		Building.light(c, 276, y + 2, 290, 12);
		TownKit.mark(c, "tunnel.pumps", 279.0, y, 291.6, 180);
	}

	/** Under the smuggler's shop: crates that have never seen the harbour master. x 273-279, z 274-281. */
	private static void store(Canvas c) {
		int y = CELLAR;
		TownKit.vault(c, 273, y, 274, 279, y + 3, 281, Canvas.mix(381, OsmaraBlocks.SHELFSTONE, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE), Canvas.mix(382, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.SHELL_GRIT), Canvas.mix(383, OsmaraBlocks.DRIFTWOOD));
		// The rungs from the hatch.
		c.fill(275, y, 279, 275, G - 2, 279, TownKit.BEAM);
		c.set(275, G - 1, 279, OsmaraBlocks.DRIFTWOOD.full());
		Building.ladder(c, 275, y, 278, N, G - 1);

		for (int[] p : new int[][] {{273, 274}, {279, 274}, {273, 281}, {279, 281}}) {
			c.fill(p[0], y, p[1], p[0], y + 3, p[1], TownKit.BEAM);
		}

		c.prop("crate_stack", 277.0, y, 274.7, 0, 1);
		c.prop("crate_metal", 278.9, y, 275.8, 85, 2);
		c.prop("crate_metal", 278.8, y, 277.0, 95, 0);
		c.prop("crate_long", 274.0, y, 275.6, 80, 0);
		c.prop("crate_long", 274.1, y + 0.5, 275.7, 95, 1);
		c.prop("crate_open", 278.7, y, 280.0, 60, 2);
		c.prop("canisters", 275.0, y, 274.6, 10, 0);
		c.prop("table_plank", 276.9, y, 278.2, 90, 0);
		c.prop("radio", 276.8, y + 0.77, 277.7, 70, 1);
		c.prop("books_stack", 277.0, y + 0.77, 278.7, 0, 2);
		c.prop("stool", 277.9, y, 278.4, 80, 0);
		TownKit.wall(c, "map_wall", 279, y + 1.2, 279, W, 1);
		c.prop("bedroll", 273.9, y, 277.4, 180, 0);
		Building.lamp(c, "lantern_hung", 277.5, y + 3, 277.5, 0, 0);
		TownKit.mark(c, "tunnel.cache", 276.4, y, 276.2, 160);
		// Two steps down to the pumps.
		TownKit.vault(c, 276, DEEP, 282, 277, DEEP + 4, 286, BRICK, FLOOR, BRICK);
		c.clear(276, y, 281, 277, y + 2, 282);
		c.clear(276, DEEP, 286, 277, DEEP + 2, 287);

		for (int x = 276; x <= 277; x++) {
			c.set(x, y - 1, 282, OsmaraBlocks.QUAY.stairs(N));
			c.set(x, y - 2, 282, OsmaraBlocks.QUAY.full());
			c.set(x, y - 2, 283, OsmaraBlocks.QUAY.stairs(N));
			c.set(x, DEEP + 3, 286, OsmaraBlocks.QUAY.full());
			c.set(x, DEEP + 4, 286, OsmaraBlocks.QUAY.full());
		}
	}

	/** Barrels, bottles, a cot for guests who cannot find the stairs. x 287-298, z 279-290. */
	private static void cellar(Canvas c) {
		int y = CELLAR;
		TownKit.vault(c, 287, y, 279, 298, y + 3, 290, BRICK, FLOOR, Canvas.mix(391, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.QUAY_BLOCK));

		for (int[] p : new int[][] {{290, 283}, {295, 283}, {290, 287}, {295, 287}}) {
			c.fill(p[0], y, p[1], p[0], y + 3, p[1], OsmaraBlocks.QUAY_BLOCK);
			c.set(p[0] + 1, y + 3, p[1], OsmaraBlocks.QUAY.stairs(W, true));
			c.set(p[0] - 1, y + 3, p[1], OsmaraBlocks.QUAY.stairs(E, true));
		}

		c.set(288, G - 3, 290, TownKit.AIR);
		Building.ladder(c, 288, y, 290, N, G - 3);
		c.fill(288, y, 291, 288, G - 3, 291, OsmaraBlocks.QUAY_BLOCK);
		c.prop("bottle_shelf", 293.0, y, 279.5, 0, 1);
		c.prop("bottle_shelf", 296.0, y, 279.5, 0, 3);

		for (int i = 0; i < 4; i++) {
			c.prop("barrel_lying", 298.2, y, 281.6 + i * 1.4, 90, i);
		}

		c.prop("crate_stack", 292.0, y, 290.1, 180, 0);
		c.prop("barrel", 294.0, y, 289.9, 0, 0);
		c.prop("barrel", 295.1, y, 290.2, 0, 1);
		c.prop("sacks", 288.0, y, 280.0, 90, 0);
		c.prop("salt_heap", 288.6, y, 282.6, 90, 1);
		c.prop("bedroll", 297.0, y, 289.0, 10, 1);
		TownKit.wall(c, "notices", 287, y + 1.2, 286, E, 8);
		Building.lamp(c, "lantern_hung", 292.5, y + 3, 285.5, 0, 0);
		Building.lamp(c, "lantern", 293.8, y + 1.0, 289.9, 0, 0);
		Building.lamp(c, "lantern_hung", 289.5, y + 3, 281.5, 0, 1);
		Building.lamp(c, "lantern_hung", 296.5, y + 3, 285.5, 0, 0);
		TownKit.mark(c, "cantina.cellar", 292.6, y, 284.6, 0);
		// To the pumps, two steps down.
		TownKit.vault(c, 284, DEEP, 288, 286, CELLAR + 2, 289, BRICK, FLOOR, BRICK);
		c.clear(284, DEEP, 288, 284, DEEP + 2, 289);
		c.clear(286, y, 288, 287, y + 2, 289);

		for (int z = 288; z <= 289; z++) {
			c.set(285, DEEP, z, OsmaraBlocks.QUAY.stairs(E));
			c.set(286, DEEP, z, OsmaraBlocks.QUAY.full());
			c.set(286, DEEP + 1, z, OsmaraBlocks.QUAY.stairs(E));
			c.set(287, DEEP + 1, z, FLOOR.at(287, DEEP + 1, z));
			c.clear(284, DEEP, z, 284, DEEP + 2, z);
		}
	}

	/** The long way south. Behind the grate nobody has been for a very long time, and everything lies as it was dropped. */
	private static void south(Canvas c) {
		int y = DEEP;
		TownKit.vault(c, 264, y, 298, 265, y + 2, 309, BRICK, FLOOR, BRICK);
		TownKit.vault(c, 264, y, 308, 289, y + 2, 309, BRICK, FLOOR, BRICK);
		TownKit.vault(c, 288, y, 308, 289, y + 2, 321, BRICK, FLOOR, BRICK);
		c.clear(264, y, 297, 265, y + 2, 298);
		// Rounded shoulders.
		for (int z = 298; z <= 307; z++) {
			shoulders(c, 264, z, 265, z, W, E);
		}

		for (int x = 266; x <= 287; x++) {
			shoulders(c, x, 308, x, 309, N, S);
		}

		for (int z = 310; z <= 321; z++) {
			shoulders(c, 288, z, 289, z, W, E);
		}

		// The grate, thick bars in a stone frame.
		c.fill(264, y, GRATE, 265, y + 2, GRATE, Blocks.IRON_BARS);
		c.fill(263, y, GRATE, 263, y + 2, GRATE, OsmaraBlocks.QUAY_BLOCK);
		c.fill(266, y, GRATE, 266, y + 2, GRATE, OsmaraBlocks.QUAY_BLOCK);
		TownKit.wall(c, "lamp_cage", 265, y + 1.4, 300, W, 0);
		TownKit.mark(c, "tunnel.grate", 265.0, y, 301.2, 0);
		// A room to the side: benches along the wall, a stove long cold, small coats on the hooks.
		TownKit.vault(c, 272, y, 310, 279, y + 2, 315, BRICK, FLOOR, BRICK);
		c.clear(275, y, 310, 276, y + 1, 310);
		c.prop("bench_wood", 273.6, y, 314.6, 180, 0);
		c.prop("bench_wood", 277.6, y, 314.6, 180, 1);
		TownKit.wall(c, "coat_rack", 279, y, 312, W, 4);
		TownKit.wall(c, "drawings", 275, y + 1.0, 315, N, 0);
		TownKit.against(c, "stove_iron_off", 272, y, 312, E, 0, 1);
		c.prop("doll", 274.0, y + 0.45, 314.6, 170, 3);
		c.prop("basket", 278.6, y, 313.4, 0, 3);
		c.prop("lantern_off", 276.2, y, 313.2, 0, 0);
		Building.light(c, 276, y + 1, 312, 9);
		c.mark("find.town.5", 273.4, y, 311.4, -30);
		TownKit.wall(c, "tide_mark", 282, y + 1.2, 308, S, 1);
		c.prop("toy_boat", 285.4, y, 308.6, 40, 0);
		Building.light(c, 270, y + 1, 309, 8);
		Building.light(c, 283, y + 1, 309, 8);
		Building.light(c, 289, y + 1, 316, 9);
		c.prop("rubble", 288.5, y, 313.5, 0, 1);
		TownKit.mark(c, "tunnel.out", 289.0, y, 320.4, 0);
		c.overlay("open.town.grate", () -> {
			// It hangs in its frame, lifted: the lowest bars at the height of a head.
			c.clear(264, y, GRATE, 265, y + 1, GRATE);
		});
	}

	private static void shoulders(Canvas c, int xa, int za, int xb, int zb, Direction a, Direction b) {
		if (c.isAir(xa, DEEP + 2, za) && !c.open(xa + a.getStepX(), DEEP + 2, za + a.getStepZ())) {
			c.set(xa, DEEP + 2, za, OsmaraBlocks.QUAY.stairs(a, true));
		}

		if (c.isAir(xb, DEEP + 2, zb) && !c.open(xb + b.getStepX(), DEEP + 2, zb + b.getStepZ())) {
			c.set(xb, DEEP + 2, zb, OsmaraBlocks.QUAY.stairs(b, true));
		}
	}
}
