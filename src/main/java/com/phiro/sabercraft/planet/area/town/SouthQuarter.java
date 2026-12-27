package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.TownKit.G;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Door;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;

/** Phase 34: the southern end of the town: the wash house, a home under a boat, the children's ship, the boat shed, the south gate. */
final class SouthQuarter {
	private static final Direction N = Direction.NORTH;
	private static final Direction E = Direction.EAST;
	private static final Direction S = Direction.SOUTH;
	private static final Direction W = Direction.WEST;
	private static final int Y = TownGround.SOUTH;

	private SouthQuarter() {
	}

	static void build(Canvas c) {
		washHouse(c);
		boatHome(c);
		commons(c);
		boatShed(c);
		gate(c);
	}

	/** Eight pillars, a roof with holes, a long basin that has been dry for years; one still comes to beat carpets and talk. x 259-267, z 277-284. */
	private static void washHouse(Canvas c) {
		for (int x = 259; x <= 267; x += 4) {
			for (int z = 277; z <= 284; z += 7) {
				c.fill(x, Y, z, x, Y + 2, z, OsmaraBlocks.MASONRY.wall);
				c.set(x, Y, z, OsmaraBlocks.QUAY.full());
				c.set(x, Y + 3, z, OsmaraBlocks.MASONRY.full());
			}
		}

		c.fill(259, Y + 3, 280, 259, Y + 3, 281, OsmaraBlocks.MASONRY.full());
		c.walls(259, Y + 3, 277, 267, Y + 3, 284, (x, y, z) -> Building.axis(TownKit.BEAM, z == 277 || z == 284 ? Direction.Axis.X : Direction.Axis.Z));
		Style s = Style.stone(OsmaraBlocks.ROOF_CLAY, 311);
		Building.hip(c, 259, Y + 4, 277, 267, 284, s.gable().over(1).pitch(0.5).holes(0.12));
		// The basin: tiled, a hand deep, two washing stones on its rim.
		c.fill(261, Y - 2, 279, 265, Y - 2, 282, OsmaraBlocks.TILES_SEA);
		c.walls(260, Y - 1, 278, 266, Y - 1, 283, OsmaraBlocks.QUAY_BLOCK);
		c.clear(261, Y - 1, 279, 265, Y - 1, 282);
		c.walls(260, Y, 278, 266, Y, 283, (x, y, z) -> x == 263 || z == 280 && x == 266 ? null : OsmaraBlocks.QUAY.slab());
		c.prop("sink", 263.5, Y - 1, 282.5, 180, 0);
		c.prop("wash_tub", 264.6, Y - 1, 280.0, 30, 0);
		c.prop("basket", 267.4, Y, 280.4, 0, 0);
		c.prop("bench_stone", 263.5, Y, 285.6, 0, 1);
		Building.span(c, "span_laundry", 259.6, Y + 2.9, 277.6, 267.4, Y + 2.9, 283.4, 3);
		Building.lamp(c, "lantern_hung", 263.5, Y + 3, 280.5, 0, 0);
		TownKit.mark(c, "wash", 263.5, Y, 276.2, 0);
	}

	/** A fishing boat upside down on a wall as high as a man: one room, warm, low. x 258-265, z 295-301. */
	private static void boatHome(Canvas c) {
		Style s = Style.stone(OsmaraBlocks.ROOF_SEA, 321).floor(Canvas.mix(322, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD)).wood(OsmaraBlocks.BOATWOOD);
		TownKit.open(c, 257, Y, 294, 266, 302);
		int top = Building.shell(c, 258, Y, 295, 265, 301, s, 3);
overturned(c, top);
		Building.door(c, Door.PLAIN, 263, Y, 295, N, s, 1);
		Building.window(c, Window.SHUTTERED, 260, Y + 1, 295, N, s, 2);
		Building.window(c, Window.SMALL, 265, Y + 1, 298, E, s, 3);
		TownKit.bed(c, "bed_iron", 259, Y, 300, W, 1, "cabin.bed");
		TownKit.against(c, "stove_small", 259, Y, 297, E, 0, 1);
		c.prop("table_round", 262.4, Y, 298.6, 0, 0);
		c.prop("fish_plate", 262.5, Y + 0.77, 298.6, 30, 1);
		TownKit.seat(c, "stool", 263.4, Y, 298.8, 80, 2, "cabin.table.seat");
		TownKit.wall(c, "oars", 264, Y, 300, W, 1);
		c.prop("accordion", 263.9, Y, 296.7, 30, 2);
		c.prop("buoy_small", 264.2, Y, 299.2, 0, 1);
		Building.lamp(c, "lantern_hung", 261.5, Y + 2, 298.5, 0, 0);
		TownKit.mark(c, "cabin.door", 263.5, Y, 293.4, 180);
		TownKit.mark(c, "cabin.in", 262.4, Y, 297.2, 0);
		c.zone("in.town.cabin", 259, Y, 296, 265, top + 2, 301, true);
		c.prop("fish_rack", 260.2, Y, 292.8, 4, 0);
		c.prop("boat_row_broken", 256.4, c.top(256, 293) + 1, 293.4, 15, 1);
	}

	/** The boat itself, keel up: round flanks of half blocks, the bow out over the fish rack, a yellow line where the water once was. */
	private static void overturned(Canvas c, int top) {
		for (int x = 257; x <= 269; x++) {
			double t = (x + 0.5 - 257.0) / 12.4;
			double wide = 4.6 * Math.pow(Math.max(0.0, 1.0 - Math.pow(Math.max(0.0, t - 0.35) / 0.65, 2.4)), 0.7);
			// (The keel rises towards the bow; lying on its back, it falls.)
			double high = 4.1 - 0.5 * Math.pow(Math.max(0.0, t - 0.5) / 0.5, 2.0) - (x == 257 ? 0.4 : 0.0);

			for (int z = 293; z <= 302; z++) {
				double dz = Math.abs(z + 0.5 - 298.0);

				if (dz > wide) {
					continue;
				}

				double skin = high * Math.pow(1.0 - Math.pow(dz / (wide + 0.35), 2.3), 0.62);
				double inner = Math.abs(dz) + 1.0 > wide || x == 257 || x >= 267 ? -1.0 : high * Math.pow(Math.max(0.0, 1.0 - Math.pow((dz + 1.0) / (wide + 0.35), 2.3)), 0.62) - 0.9;
				int halves = Math.max(1, (int) Math.round(skin * 2.0));

				for (int k = 0; k * 2 < halves; k++) {
					if (k + 1 <= inner) {
						continue;
					}

					boolean half = k * 2 + 1 == halves;
					boolean line = k == 0 && dz > wide - 1.2;
					boolean mended = Noise.hash(x / 2, k, z, 323) < 0.1F;
					OsmaraBlocks.Family wood = mended ? OsmaraBlocks.DRIFTWOOD : OsmaraBlocks.BOATWOOD;
					c.set(x, top + k, z, half ? wood.slab() : line ? OsmaraBlocks.HULL_YELLOW.state() : wood.full());
				}
			}

			// The keel, worn bright.
			int ridge = top + (int) Math.round(high * 2.0) / 2;
			c.set(x, ridge, 297, OsmaraBlocks.DRIFTWOOD.slab());
			c.set(x, ridge, 298, OsmaraBlocks.DRIFTWOOD.slab());
		}
	}

	/** A garden bed: soil from the hill behind a kerb of old stones. */
	private static void bed(Canvas c, int x0, int z0, int x1, int z1) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean rim = x == x0 || x == x1 || z == z0 || z == z1;

				if (!c.open(x, Y, z) || c.open(x, Y - 1, z)) {
					continue;
				}

				if (!rim) {
					c.set(x, Y - 1, z, Noise.hash(x, 6, z, 351) < 0.5F ? OsmaraBlocks.HEATH.state() : OsmaraBlocks.SALT_TURF.state());
				} else if (Noise.hash(x, 7, z, 352) < 0.85F) {
					c.set(x, Y, z, (Noise.hash(x, 8, z, 353) < 0.3F ? OsmaraBlocks.QUAY : OsmaraBlocks.MASONRY).slab());
				}
			}
		}
	}

	/** The common ground between the houses: a bow stuck in the stones that sails every afternoon, washing, a pole with too many cables. */
	private static void commons(Canvas c) {
		bed(c, 275, 292, 278, 295);
		bed(c, 266, 296, 269, 299);
		c.prop("tuft_flower", 276.4, Y, 293.6, 0, 1);
		c.prop("tuft", 277.6, Y, 294.4, 0, 2);
		c.prop("kelp_pot", 267.4, Y, 297.4, 0, 1);
		c.prop("tuft_flower", 268.6, Y, 298.3, 0, 2);
		c.prop("hull_bow", 273.4, Y, 291.8, -120, 0);
		c.prop("crate_wood", 271.6, Y, 291.4, 20, 1);
		c.prop("toy_boat", 271.6, Y + 0.9, 291.4, 60, 2);
		c.prop("flag_pole", 274.6, Y, 293.6, 0, 1);
		TownKit.mark(c, "commons.play", 269.4, Y, 291.6, -90);
		c.prop("power_pole", 278.5, Y, 284.8, 0, 2);
		Building.span(c, "span_cable", 277.7, Y + 5.5, 284.8, 271.6, G + 10.4, 281.2, 3);
		Building.span(c, "span_cable", 279.3, Y + 5.5, 284.8, 286.4, G + 9.2, 288.4, 5);
		Building.span(c, "span_cable", 278.5, Y + 5.6, 284.85, 265.6, Y + 5.2, 297.8, 7);
		Building.span(c, "span_laundry", 271.98, Y + 4.4, 281.4, 266.6, Y + 3.6, 288.8, 6);
		c.fill(266, Y, 289, 266, Y + 3, 289, OsmaraBlocks.DRIFTWOOD.fence);
		Building.span(c, "span_laundry", 266.6, Y + 3.4, 289.4, 264.4, Y + 3.2, 294.6, 9);
		c.prop("container", 276.6, Y, 299.6, 64, 2);
		c.prop("planter", 273.0, Y, 298.6, -20, 0);
		c.prop("barrel_open", 270.6, Y, 300.6, 0, 0);
		c.prop("bench_wood", 269.6, Y, 285.4, 90, 1);
		c.prop("air_unit", 273.4, Y, 282.6, 0, 1);
		c.prop("table_round", 278.6, Y, 289.6, 0, 0);
		c.prop("chair_wood", 277.7, Y, 289.9, -100, 1);
		TownKit.seat(c, "chair_wood", 279.5, Y, 289.4, 85, 0, "commons.table.seat");
		c.prop("cups", 278.6, Y + 0.77, 289.6, 0, 0);
	}

	/** Posts, a big roof, a boat that will be ready next year; it has been next year for a long time. x 289-303, z 302-312. */
	private static void boatShed(Canvas c) {
		for (int x = 289; x <= 303; x++) {
			for (int z = 302; z <= 312; z++) {
				TownKit.ground(c, x, G, z, Noise.hash(x, 9, z, 331) < 0.3F ? OsmaraBlocks.DRIED_MUD.state() : OsmaraBlocks.SHELL_GRIT.state());

				if (x == 289 || x == 303 || z == 312) {
					c.down(x, G - 2, z, TownGround.OLD_WALLS);
				}
			}
		}

		int top = G + 6;

		for (int x = 289; x <= 303; x += 7) {
			for (int z = 302; z <= 312; z += 5) {
				if (x == 296 && z == 307) {
					continue;
				}

				c.fill(x, G, z, x, top - 1, z, TownKit.BEAM);
				c.set(x, G, z, OsmaraBlocks.QUAY.full());
			}
		}

		c.walls(289, top - 1, 302, 303, top - 1, 312, (x, y, z) -> Building.axis(TownKit.BEAM, z == 302 || z == 312 ? Direction.Axis.X : Direction.Axis.Z));
		Style s = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_SEA, 332);
		TownKit.gable(c, 289, top, 302, 303, 312, Direction.Axis.X, s.gable().over(1).pitch(0.5).holes(0.1));
		// Boards on two sides, half of them still there.
		c.fill(290, G, 312, 302, G + 3, 312, (x, y, z) -> x % 7 == 2 ? null : Noise.hash(x, y / 2, z, 333) < 0.75F ? OsmaraBlocks.DRIFTWOOD.full() : y < G + 2 ? OsmaraBlocks.BOATWOOD.full() : null);
		c.fill(303, G, 303, 303, G + 2, 311, (x, y, z) -> z == 307 ? null : Noise.hash(x, y, z, 334) < 0.8F ? OsmaraBlocks.BOATWOOD.full() : null);
		c.prop("boat_fishing", 296.6, G, 307.0, 90, 1);
		c.prop("shore_prop", 294.4, G, 309.4, 180, 0);
		c.prop("shore_prop", 298.6, G, 309.4, 180, 1);
		c.prop("ladder_leaning", 298.0, G, 304.0, 180, 0);
		c.prop("workbench", 291.6, G, 311.1, 180, 1);
		TownKit.mark(c, "shed.bench", 291.6, G, 309.9, 0);
		c.prop("tool_rack", 293.6, G + 1.4, 311.5, 180, 3);
		c.prop("drum", 302.0, G, 304.6, 0, 1);
		c.prop("canisters", 301.6, G, 310.6, 30, 0);
		c.prop("driftwood_big", 291.6, G, 304.4, 70, 0);
		Building.lamp(c, "lantern_hung", 292.5, top - 2, 306.5, 0, 0);
		Building.lamp(c, "lantern_hung", 299.5, top - 2, 306.5, 0, 0);
		Building.run(c, "cable", 0, N, new int[] {290, top - 1, 301}, new int[] {302, top - 1, 301});
		TownKit.wall(c, "sign_board", 296, top - 1, 301, N, 7);
		TownKit.mark(c, "shed", 291.4, G, 300.6, -20);
		c.zone("in.town.shed", 290, G, 303, 303, top, 312, true);
	}

	/** Two old piers, a ship's yard across them, walls that run out on both sides until they give up. */
	private static void gate(Canvas c) {
		for (int x = 268; x <= 305; x++) {
			if (x >= 283 && x <= 290) {
				continue;
			}

			int y = c.top(x, 316);

			if (c.get(x, y, 316).equals(OsmaraBlocks.MASONRY.slab())) {
				// (A half step of the terrace: what stands on it needs a whole one.)
				c.set(x, y, 316, OsmaraBlocks.MASONRY.full());
			}

			double far = Math.max(x < 283 ? 283 - x : x - 290, 0) / 15.0;
			int high = 4 - (int) Math.round(far * 3 + (Noise.hash(x / 2, 1, 7, 341) - 0.3) * 2.0);

			for (int h = 1; h <= high; h++) {
				c.set(x, y + h, 316, h == high && Noise.hash(x, h, 8, 342) < 0.5F ? OsmaraBlocks.MASONRY.slab() : TownGround.WALLS.at(x, y + h, 316));
			}

			if (high <= 0 && Noise.hash(x, 2, 9, 343) < 0.3F) {
				c.set(x, y + 1, 316, OsmaraBlocks.MASONRY.slab());
			}
		}

		for (int x : new int[] {283, 289}) {
			int y = Math.min(c.top(x, 315), c.top(x + 1, 317));
			c.fill(x, y - 1, 315, x + 1, G + 4, 317, TownGround.OLD_WALLS);
			c.fill(x, G + 5, 315, x + 1, G + 5, 317, OsmaraBlocks.QUAY.full());
			c.set(x, G + 6, 316, OsmaraBlocks.QUAY.wall);
			c.set(x + 1, G + 6, 316, OsmaraBlocks.QUAY.wall);
		}

		c.fill(282, G + 3, 316, 291, G + 3, 316, Building.axis(TownKit.TAR_BEAM, Direction.Axis.X));
		c.fill(285, G + 4, 316, 288, G + 4, 316, OsmaraBlocks.BOATWOOD.slab());
		c.prop("bell_hung", 286.9, G + 2, 316.5, 0, 0);
		TownKit.wall(c, "lamp_cage", 284, G + 1.6, 314, N, 0);
		TownKit.wall(c, "lamp_cage", 289, G + 1.6, 318, S, 1);
		TownKit.wall(c, "banner", 283, G + 3, 318, S, 2);
		TownKit.wall(c, "banner", 290, G + 3, 318, S, 2);
		c.prop("sign_post", 289.6, c.top(289, 312) + 1, 312.6, 200, 0);
		TownKit.mark(c, "gate.south", 286.4, c.ground(286.4, 313.5), 313.5, 180);
	}
}
