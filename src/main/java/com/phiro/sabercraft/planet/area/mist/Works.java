package com.phiro.sabercraft.planet.area.mist;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Door;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: where the wharf works: the glass blower's shop, the net loft, the tarred smoke tower, the walks between the great
 * nets that comb the fog, the lift at the landing, the jetty with the boats on their ropes.
 */
final class Works {
	private Works() {
	}

	/** Floats of glass, blown and mended; the shop and the forge under one roof. Feet 76. */
	static void shop(Canvas c) {
		int y = 76;
		Style s = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_SEA, 301).wall(MistKit.patched(301, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.HULL_TEAL, 0.3F))
				.floor(MistKit.planks(302, true, 0.3F));
		int top = Building.storey(c, 511, y, 407, 520, 416, s, 4);
		Building.gable(c, 511, top, 407, 520, 416, Direction.Axis.X, s.gable().over(1).holes(0.04));
		MistKit.motley(c, 509, top, 405, 522, top + 9, 418, OsmaraBlocks.ROOF_SEA, 0.22F, 302, OsmaraBlocks.STEEL, OsmaraBlocks.ROOF_CLAY, OsmaraBlocks.STEEL);
		c.clear(512, top - 1, 408, 519, top - 1, 415);

		for (int x = 514; x <= 518; x += 4) {
			c.fill(x, top - 1, 408, x, top - 1, 415, Building.axis(MistKit.BEAM, Direction.Axis.Z));
		}

		Building.door(c, Door.PLAIN, 513, y, 407, Direction.NORTH, s, 1);
		Building.window(c, Window.SHOP, 517, y + 1, 407, Direction.NORTH, s, 2);
		Building.window(c, Window.ROUND, 520, y + 1, 412, Direction.EAST, s, 3);
		Building.window(c, Window.WIDE, 511, y + 1, 411, Direction.WEST, s, 4);
		Building.window(c, Window.SHUTTERED, 518, y + 1, 416, Direction.SOUTH, s, 5);
		// A light in the roof: glass between the tiles.
		Building.dormer(c, 515, top + 1, 407, Direction.NORTH, s);

		c.prop("counter_2", 516.0, y, 410.4, 0, 1);
		c.prop("counter_1", 517.5, y, 410.4, 0, 3);
		c.prop("stool_bar", 516.6, y, 411.4, 180, 0);
		c.prop("kiln", 513.4, y, 414.4, 180, 0);
		Building.light(c, 513.5, y + 1, 412.6, 12);
		MistKit.against(c, "mist_float_bench", 517, y, 415, Direction.NORTH, 0);
		c.prop("stool", 517.0, y, 414.2, 180, 0);
		c.prop("shelf_tools", 519.0, y + 1.6, 415.5, 180, 1);
		c.prop("mist_floats", 519.4, y + 2.8, 409.4, 0, 0);
		c.prop("mist_floats", 517.4, y + 2.8, 408.6, 0, 1);
		c.prop("mist_floats", 512.7, y + 2.9, 410.6, 0, 2);
		c.prop("mist_floats", 515.4, y + 2.9, 412.6, 0, 3);
		c.prop("crate_open", 519.2, y, 409.0, 20, 0);
		c.prop("crate_open", 519.2, y, 410.4, -10, 1);
		c.prop("barrel_open", 512.5, y, 412.6, 0, 4);
		c.prop("hammock", 517.6, y + 0.4, 412.7, 0, 1);
		c.prop("pot_shelf", 519.5, y + 1.4, 413.9, 90, 1);
		c.prop("shelf_jars", 512.5, y + 1.6, 409.0, -90, 2);
		c.prop("notices", 514.9, y + 1.4, 408.5, 0, 1);
		c.prop("sack_open", 512.7, y, 409.0, 0, 2);
		c.prop("bucket", 514.9, y, 415.2, 0, 1);
		c.prop("tool_rack", 515.4, y + 1.5, 415.5, 180, 2);
		c.prop("rug_long", 514.6, y, 410.4, 0, 1);
		Building.lamp(c, "lantern_hung", 516.5, y + 2.6, 411.6, 0, 2);
		MistKit.lamp(c, "wall", 511.9, y + 1.7, 406.5, 180, MistKit.TEAL);
		c.prop("sign_hanging", 515.0, y + 2.6, 406.5, 180, 11);
		c.mark("mist.shop", 515.9, y, 411.6, 180);
		c.mark("mist.shop.door", 513.5, y, 405.6, 180);
		c.mark("mist.shop.in", 514.6, y, 409.2, -40);
		c.mark("mist.shop.work", 517.0, y, 413.6, 0);
		c.zone("in.mist.shop", 511, y - 1, 407, 521, top + 5, 417, true);
	}

	/** Steep and high like a church: the great nets hang here to dry and to be mended. Feet 77. */
	static void loft(Canvas c) {
		int y = 77;
		Style s = Style.boards(OsmaraBlocks.BOATWOOD, OsmaraBlocks.ROOF_SEA, 311).wall(MistKit.patched(311, OsmaraBlocks.BOATWOOD, OsmaraBlocks.HULL_GREY, 0.1F))
				.floor(MistKit.planks(312, false, 0.1F));
		int top = Building.storey(c, 558, y, 403, 567, 412, s, 4);
		Building.gable(c, 558, top, 403, 567, 412, Direction.Axis.Z, s.gable().over(1).pitch(2).tiles(OsmaraBlocks.DRIFTWOOD).holes(0.05));
		MistKit.motley(c, 556, top + 1, 401, 569, top + 14, 414, OsmaraBlocks.DRIFTWOOD, 0.26F, 312, OsmaraBlocks.ROOF_SEA, OsmaraBlocks.BOATWOOD);
		c.clear(559, top - 1, 404, 566, top - 1, 411);

		for (int z = 405; z <= 411; z += 3) {
			c.fill(559, top - 1, z, 566, top - 1, z, Building.axis(MistKit.TAR, Direction.Axis.X));
		}

		Building.door(c, Door.DOUBLE, 560, y, 403, Direction.NORTH, s, 1);
		Building.door(c, Door.OPEN, 567, y, 409, Direction.EAST, s, 2);
		Building.window(c, Window.SHUTTERED, 565, y + 1, 403, Direction.NORTH, s, 3);
		Building.window(c, Window.WIDE, 558, y + 1, 407, Direction.WEST, s, 4);
		Building.window(c, Window.TALL, 562, y + 1, 412, Direction.SOUTH, s, 5);
		Building.window(c, Window.ROUND, 562, top + 2, 403, Direction.NORTH, s, 6);
		Building.window(c, Window.ROUND, 562, top + 2, 412, Direction.SOUTH, s, 7);
		// The hoist's beam looks out of the gable.
		c.fill(562, top + 6, 400, 562, top + 6, 402, Building.axis(MistKit.TAR, Direction.Axis.Z));
		c.prop("mist_pulley", 562.5, top + 5, 400.5, 0, 0);

		c.prop("mist_net_dry", 562.5, y + 3.9, 405.5, 0, 0);
		c.prop("mist_net_dry", 562.5, y + 3.9, 408.5, 0, 1);
		c.prop("net_table", 564.6, y, 410.9, 180, 1);
		MistKit.seat(c, "stool", 564.6, y, 410.1, 0, 0, "nets.seat");
		c.prop("net_heap", 559.9, y, 410.6, 30, 0);
		c.prop("net_heap", 559.8, y, 408.0, 90, 2);
		c.prop("boat_on_ropes", 562.5, y + 6.2, 407.5, 0, 1);
		c.prop("cat_corner", 559.8, y, 411.4, 0, 1);
		c.prop("basket", 563.4, y, 411.3, 0, 1);
		c.prop("ladder_leaning", 565.7, y, 411.2, 180, 1);
		c.prop("oars", 558.9 + 0.6, y, 404.4, -90, 0);
		c.prop("rope_coil", 566.2, y, 405.0, 0, 2);
		c.prop("rope_coil", 565.6, y, 404.4, 60, 1);
		c.prop("buoys_hung", 566.5, y + 1.6, 406.4, 90, 0);
		c.prop("shelf_tools", 566.5, y + 1.5, 411.2, 90, 3);
		c.prop("workbench", 566.4, y, 406.6, 90, 2);
		c.prop("poster", 559.5, y + 1.2, 405.4, -90, 5);
		Building.lamp(c, "lantern_hung", 562.5, y + 3.0, 407.0, 0, 0);
		Building.lamp(c, "lantern_hung", 564.5, y + 3.0, 410.5, 0, 1);
		MistKit.lamp(c, "wall", 559.5, y + 1.7, 402.5, 180, MistKit.WHITE);
		c.mark("mist.nets.door", 561.0, y, 401.6, 180);
		c.mark("mist.nets", 562.4, y, 406.9, 180);
		c.zone("in.mist.nets", 558, y - 1, 403, 568, top + 10, 413, true);
	}

	/** Tarred black, narrow above, always warm. Feet 77. */
	static void smoke(Canvas c) {
		int y = 77;
		Style s = Style.boards(OsmaraBlocks.BOATWOOD, OsmaraBlocks.ROOF_CLAY, 321).wall(Canvas.worn(321, 0.12F, OsmaraBlocks.BOATWOOD.full(), OsmaraBlocks.HULL_RUST, MistKit.TAR)).post(MistKit.TAR)
				.floor(Canvas.worn(322, 0.2F, OsmaraBlocks.QUAY.full(), OsmaraBlocks.COBBLES));
		int first = Building.storey(c, 566, y, 376, 573, 383, s, 4);
		c.clear(567, first - 1, 377, 572, first - 1, 382);
		Building.pent(c, 566, first, 376, 573, 376, Direction.SOUTH, s.gable().over(1));
		Building.pent(c, 566, first, 383, 573, 383, Direction.NORTH, s.gable().over(1));
		Building.pent(c, 566, first, 377, 566, 382, Direction.EAST, s.gable().over(1));
		Building.pent(c, 573, first, 377, 573, 382, Direction.WEST, s.gable().over(1));
		int top = Building.storey(c, 567, first, 377, 572, 382, s, 5);
		c.clear(568, first - 1, 378, 571, top, 381);
		c.walls(567, first - 1, 377, 572, first - 1, 382, MistKit.TAR);
		Building.hip(c, 567, top, 377, 572, 382, s.gable().over(1).pitch(2));

		// Smoke finds its way out through slits under the eaves.
		for (int i = 0; i < 2; i++) {
			c.set(569 + i, top - 2, 377, OsmaraBlocks.BOATWOOD.stairs(Direction.NORTH, true));
			c.set(569 + i, top - 2, 382, OsmaraBlocks.BOATWOOD.stairs(Direction.SOUTH, true));
			c.set(567, top - 2, 379 + i, OsmaraBlocks.BOATWOOD.stairs(Direction.WEST, true));
			c.set(572, top - 2, 379 + i, OsmaraBlocks.BOATWOOD.stairs(Direction.EAST, true));
		}

		for (int h = first; h < top - 1; h += 2) {
			c.fill(568, h, 378, 571, h, 378, Building.axis(MistKit.BEAM, Direction.Axis.X));
			c.fill(568, h, 381, 571, h, 381, Building.axis(MistKit.BEAM, Direction.Axis.X));
			c.prop("mist_fish_row", 569.99, h - 0.02, 379.0, 0, h);
			c.prop("mist_fish_row", 569.99, h - 0.02, 380.9, 0, h + 5);
		}

		Building.door(c, Door.PLAIN, 566, y, 380, Direction.WEST, s, 1);
		Building.window(c, Window.SMALL, 566, y + 1, 377, Direction.WEST, s, 2);
		Building.window(c, Window.SHUTTERED, 570, y + 1, 383, Direction.SOUTH, s, 3);
		Building.lamp(c, "campfire", 569.9, y, 379.5, 0, 1);
		c.prop("smoke_rack", 571.7, y, 377.6, -30, 2);
		c.prop("smoke_rack", 572.3, y, 381.0, 90, 5);
		c.prop("look_sign", 571.95, y + 2.0, 381.0, 90, 0);
		c.prop("fish_table", 568.4, y, 382.2, 180, 1);
		c.prop("fish_crate", 567.6, y, 377.6, 30, 0);
		c.prop("fish_crate", 568.6, y, 377.5, 0, 2);
		c.prop("barrel_open", 572.4, y, 379.0, 0, 1);
		c.prop("driftwood", 567.5, y, 381.9, 60, 1);
		MistKit.lamp(c, "wall", 565.5, y + 1.7, 378.6, 90, MistKit.AMBER);
		c.prop("fish_rack", 564.2, y, 377.6, 0, 1);
		c.prop("sign_hanging", 565.5, y + 2.6, 381.9, 90, 0);
		c.mark("mist.smoke.door", 564.6, y, 380.5, 90);
		c.mark("mist.smoke", 569.3, y, 380.9, -90);
		c.zone("in.mist.smoke", 566, y - 1, 376, 574, top + 6, 384, true);
	}

	/** The great nets between the finger walks: they reach from high above the boards down into the fog. */
	static void nets(Canvas c) {
		int[][] rows = {{388, 0}, {396, 0}, {408, 1}, {411, 0}};

		for (int[] row : rows) {
			int z = row[0];
			int from = z > 400 ? 574 : 566;

			for (int x = from; x <= 582; x += 8) {
				mast(c, x, z);

				if (x + 8 <= 583) {
					c.prop("mist_net_tall", x + 4.5, 76, z + 0.5, row[1] == 1 ? 180 : 0, x / 8 + z);
					c.prop("mist_net_deep", x + 4.5, 75, z + 0.5, row[1] == 1 ? 180 : 0, x / 8 + z);
				}
			}

			mast(c, z > 400 ? 582 : 582, z);
		}

		for (int z = 390; z <= 398; z += 8) {
			mast(c, 589, z);
			c.prop("mist_net_tall", 589.5, 76, z + 4.5, -90, z);
			c.prop("mist_net_deep", 589.5, 75, z + 4.5, -90, z);
		}

		mast(c, 589, 406);
	}

	/** A net's mast: from the ground to high over the boards. */
	private static void mast(Canvas c, int x, int z) {
		if (!c.open(x, 80, z)) {
			return;
		}

		for (int y = 84; y >= 70; y--) {
			if (c.open(x, y, z)) {
				c.set(x, y, z, Decks.timber(x, y, z, 91));
			}
		}

		Decks.pole(c, x, 69, z, 7);
	}

	/** The landing: a lift in a frame of poles, a ladder for whoever does not trust it. Deck 76. */
	static void landing(Canvas c) {
		int y = 76;

		for (int[] p : new int[][] {{495, 401}, {495, 406}, {500, 401}, {500, 406}}) {
			for (int h = y + 7; h >= y - 1; h--) {
				c.set(p[0], h, p[1], Decks.timber(p[0], h, p[1], 92));
			}

			c.down(p[0], y - 2, p[1], (a, b, d) -> Decks.timber(a, b, d, 92));
		}

		c.fill(496, y + 7, 401, 499, y + 7, 401, Building.axis(MistKit.BEAM, Direction.Axis.X));
		c.fill(496, y + 7, 406, 499, y + 7, 406, Building.axis(MistKit.BEAM, Direction.Axis.X));
		c.fill(497, y + 7, 402, 497, y + 7, 405, Building.axis(MistKit.TAR, Direction.Axis.Z));
		Building.hip(c, 495, y + 8, 401, 500, 406, new Building.Roof(OsmaraBlocks.DRIFTWOOD, (a, b, d) -> null, OsmaraBlocks.BOATWOOD, 1, 1, 0.08, 331));

		// Cross ties down the frame.
		for (int h = y - 7; h > c.land(497, 403) + 3; h -= 6) {
			c.fill(496, h, 401, 499, h, 401, Building.axis(MistKit.WET, Direction.Axis.X));
			c.fill(496, h, 406, 499, h, 406, Building.axis(MistKit.WET, Direction.Axis.X));
			c.fill(495, h, 402, 495, h, 405, Building.axis(MistKit.WET, Direction.Axis.Z));
		}

		// The platform stands at the top; it is part of the landing until a story sends it down.
		c.prop("mist_lift", 498.0, y, 404.0, 0, 0);
		c.prop("mist_lift_ropes", 498.0, y, 404.0, 0, 0);
		c.prop("dock_wheel", 501.4, y, 407.6, 90, 1);
		MistKit.lamp(c, "hung", 498.0, y + 5.6, 401.6, 0, MistKit.AMBER);

		// The ladder through the hatch.
		int ground = c.top(505, 401, y - 2);
		c.down(505, y - 1, 400, (a, b, d) -> Decks.timber(a, b, d, 93));
		MistKit.climb(c, "ladder_wood_2", 505, ground, 401, Direction.SOUTH, y - 1);
		c.mark("mist.landing", 506.6, c.ground(506.6, 402.4, y - 3), 402.4, 150);
		c.mark("mist.landing.top", 503.4, y, 402.6, -90);
		c.mark("mist.lift.top", 497.4, y, 403.4, -90);
		c.mark("mist.lift.foot", 498.0, c.ground(498.0, 404.0, y - 4), 404.0, -90);
	}

	/** The jetty with its davits; the head with the watcher's hut, the horn and the bell. Feet 76. */
	static void jetty(Canvas c) {
		int y = 76;
		// The old man's boat to the east, the others' to the west and round the head.
		boat(c, 541.3, 434.0, 0, 539, 0, "bo");
		boat(c, 531.6, 434.8, 180, 533, 1, null);
		boat(c, 547.6, 444.2, 0, 545, 2, null);
		boat(c, 526.4, 443.8, 180, 528, 3, null);

		Style s = Style.boards(OsmaraBlocks.BOATWOOD, OsmaraBlocks.ROOF_CLAY, 341);
		c.fill(530, y, 442, 530, y + 2, 442, MistKit.BEAM);
		c.fill(530, y, 446, 530, y + 2, 446, MistKit.BEAM);
		c.fill(533, y, 446, 533, y + 2, 446, MistKit.BEAM);
		c.fill(530, y, 443, 530, y + 2, 445, s.wall());
		c.set(530, y + 1, 444, Blocks.GLASS_PANE);
		c.fill(531, y, 446, 532, y + 2, 446, s.wall());
		Building.pent(c, 530, y + 3, 442, 533, 446, Direction.WEST, s.gable().over(1).pitch(0.5));
		c.prop("settle", 531.5, y, 444.2, -90, 2);
		c.mark("mist.jetty.seat", 531.64, y, 444.2, -90);
		c.prop("lifebuoy", 531.5, y + 1.5, 445.5, 180, 0);
		c.prop("oars", 533.0, y, 447.4, 0, 0);
		c.prop("tide_bell_small", 541.6, y, 446.4, 0, 1);
		c.prop("fog_horn", 536.5, y, 446.6, 0, 1);
		c.prop("harbour_board", 534.6, y, 426.4, -90, 2);
		c.prop("crab_pots", 543.6, y, 446.4, 30, 2);
		c.prop("fish_crate", 539.8, y, 446.6, 10, 0);
		c.prop("fish_crate", 540.6, y, 446.7, 0, 3);
		c.prop("barrel", 534.6, y, 440.4, 0, 1);
		c.prop("rope_coil", 538.4, y, 437.6, 0, 2);
		c.prop("rope_coil", 534.6, y, 431.2, 0, 0);
		c.prop("bollard", 538.4, y, 430.4, 90, 0);
		c.prop("net_heap", 543.0, y, 442.4, 60, 0);
		MistKit.lamp(c, "pole", 534.4, y, 428.6, -90, MistKit.AMBER);
		MistKit.lamp(c, "pole", 538.6, y, 439.6, 90, MistKit.WHITE);
		MistKit.lamp(c, "pole", 530.6, y, 441.4, 0, MistKit.RED);
		MistKit.lamp(c, "pole", 544.4, y, 446.6, 180, MistKit.GREEN);
		c.mark("mist.jetty", 537.4, y, 434.0, -90);
		c.mark("mist.boat", 541.3, 74, 434.0, 0);
		c.mark("mist.jetty.end", 536.5, y, 444.4, 0);
		// The blocks of the two davits of the old man's boat, where ropes are hauled.
		c.mark("rope.mist.davit.1", 539.4, y + 2.95, 431.82, -90);
		c.mark("rope.mist.davit.2", 539.4, y + 2.95, 436.42, -90);
		c.mark("mist.boats.1", 531.6, 74, 434.8, 180);
		c.mark("mist.boats.2", 547.6, 74, 444.2, 0);
		c.mark("mist.boats.3", 526.4, 74, 443.8, 180);
	}

	/** How high a hung boat's keel lies over the ground by day, and afloat. */
	static final double HUNG = 75.2;
	static final double AFLOAT = 74.4;

	/** A fog boat in its davits at a jetty's edge ({@code edge}: the x of the cell the davits stand in). */
	private static void boat(Canvas c, double x, double z, float yaw, int edge, int look, String name) {
		boolean east = x > edge;
		c.prop("mist_boat", x, HUNG, z, yaw, look);

		for (int s = -1; s <= 1; s += 2) {
			// (The deck reaches as far as they stand.)
			int far = (int) Math.floor(x + (east ? -2.3 : 2.3));

			for (int i = 0; i < 4 && c.open(far + (east ? -i : i), 75, (int) Math.floor(z + s * 2.3)); i++) {
				c.set(far + (east ? -i : i), 75, (int) Math.floor(z + s * 2.3), OsmaraBlocks.BOATWOOD.topSlab());
			}

			c.prop("mist_davit", x + (east ? -2.3 : 2.3), 76, z + s * 2.3, east ? -90 : 90, s < 0 ? 0 : 1);
		}
	}

	/** Overlay: the boats lie on the fog. */
	static void afloat(Canvas c) {
		take(c, 541.3, 434.0);
		take(c, 531.6, 434.8);
		take(c, 547.6, 444.2);
		take(c, 526.4, 443.8);
		c.prop("mist_boat", 541.3, AFLOAT, 434.0, 2, 8);
		c.prop("mist_boat", 531.6, AFLOAT, 434.8, 178, 9);
		c.prop("mist_boat", 547.6, AFLOAT, 444.2, -3, 10);
		c.prop("mist_boat", 526.4, AFLOAT, 443.8, 183, 11);
	}

	/** Overlay: takes a hung boat away. */
	static void take(Canvas c, double x, double z) {
		int px = (int) Math.floor(x);
		int pz = (int) Math.floor(z);
		MistKit.gone(c, px - 1, 75, pz - 3, px + 1, 77, pz + 3);
	}

	/** The smallest school there is: a boat with benches, hung between poles, so that it rocks. */
	static void school(Canvas c) {
		for (int z : new int[] {367, 375}) {
			for (int x : new int[] {527, 532}) {
				for (int h = 84; h >= 77; h--) {
					if (c.open(x, h, z)) {
						c.set(x, h, z, Decks.timber(x, h, z, 94));
					}
				}

				Decks.pole(c, x, 76, z, 95);
			}

			c.fill(527, 85, z, 532, 85, z, Building.axis(MistKit.BEAM, Direction.Axis.X));
		}

		c.fill(529, 85, 368, 529, 85, 374, Building.axis(MistKit.BEAM, Direction.Axis.Z));
		c.prop("mist_school", 529.6, 77.6, 371.4, 0, 0);
		c.prop("slate_board", 529.6, 78.0, 368.9, 0, 1);
		MistKit.lamp(c, "hung", 529.5, 84.0, 371.4, 0, MistKit.ROSE);
		c.mark("mist.school", 529.6, 78.0, 369.6, 0);
		c.mark("mist.school.1.seat", 529.1, 78.0, 372.0, 180);
		c.mark("mist.school.2.seat", 530.1, 77.93, 372.0, 180);
		c.mark("mist.school.3.seat", 529.1, 78.0, 373.2, 180);
		c.zone("quarter.mist.school", 528, 77, 367, 532, 84, 376, false);
	}

	/** A roof on four posts over a bell and seven lamps, far out where it is quiet. Feet 79. */
	static void shrine(Canvas c) {
		int y = 79;

		for (int[] p : new int[][] {{534, 354}, {538, 354}, {534, 358}, {538, 358}}) {
			c.fill(p[0], y, p[1], p[0], y + 3, p[1], MistKit.TAR);
		}

		Building.hip(c, 534, y + 4, 354, 538, 358, new Building.Roof(OsmaraBlocks.ROOF_SEA, (a, b, d) -> null, OsmaraBlocks.BOATWOOD, 1, 2, 0.03, 351));
		c.prop("mist_shrine", 536.5, y, 355.6, 0, 0);
		Building.light(c, 536.5, y + 1.6, 356.9, 13);
		c.prop("cushions", 536.5, y, 357.6, 0, 1);
		c.mark("mist.shrine", 536.5, y, 358.4, 180);
		c.prop("shell_chime", 534.5, y + 1.0, 359.4, 0, 1);
		c.prop("shell_chime", 538.5, y + 1.0, 359.4, 0, 4);
		c.prop("mist_float_candles", 533.4, y, 356.4, 0, 0);
		c.prop("mist_float_candles", 539.4, y, 355.4, 60, 1);
		Building.light(c, 533.5, y + 1, 356.4, 10);
		Building.light(c, 539.5, y + 1, 355.4, 10);
		c.zone("quarter.mist.shrine", 531, y - 1, 351, 542, y + 8, 362, false);
	}
}
