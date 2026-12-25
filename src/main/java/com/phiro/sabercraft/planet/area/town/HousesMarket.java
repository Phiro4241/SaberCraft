package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.TownKit.G;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Door;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Phase 34: the houses round the market: the net maker's, the two sisters' one house that is two, the empty one, the one with something under its carpet. */
final class HousesMarket {
	private static final Direction N = Direction.NORTH;
	private static final Direction E = Direction.EAST;
	private static final Direction S = Direction.SOUTH;
	private static final Direction W = Direction.WEST;

	private HousesMarket() {
	}

	static void build(Canvas c) {
		netMaker(c);
		sisters(c);
		empty(c);
		smuggler(c);
	}

	/** The net maker: a workshop to the square, a room over it, nets drying on the roof. x 279-289, z 244-251. */
	private static void netMaker(Canvas c) {
		int y = G + 1;
		Style s = Style.plaster(OsmaraBlocks.PLASTER_BLUE, OsmaraBlocks.ROOF_SEA, 231);
		Building.shell(c, 279, y, 244, 289, 251, s, 3);
		int top = Building.storey(c, 279, y + 4, 243, 289, 251, s, 3);
		Building.brackets(c, 279, y + 4, 243, 289, 243, N, s.wood());
		Building.terrace(c, 279, top, 243, 289, 251, Canvas.worn(232, 0.3F, OsmaraBlocks.TILES_FLOOR, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.SHELL_GRIT), OsmaraBlocks.MASONRY, 1);
		Building.door(c, Door.PLAIN, 286, y, 244, N, s, 1);
		Building.window(c, Window.SHOP, 282, y + 1, 244, N, s, 7);
		Building.window(c, Window.WIDE, 282, y + 5, 243, N, s, 2);
		Building.window(c, Window.SHUTTERED, 287, y + 5, 243, N, s, 3);
		Building.window(c, Window.SHUTTERED, 281, y + 5, 251, S, s, 4);
		Building.window(c, Window.BAY_SMALL, 285, y + 5, 251, S, s, 5);
		Building.window(c, Window.SMALL, 287, y + 1, 251, S, s, 6);
		Building.window(c, Window.SHUTTERED, 289, y + 5, 247, E, s, 8);
		Building.window(c, Window.SHUTTERED, 279, y + 5, 247, W, s, 9);
		TownKit.wall(c, "net_hung", 281, y + 0.3, 252, S, 1);
		TownKit.wall(c, "buoys_hung", 289, y + 2, 252, S, 2);
		TownKit.wall(c, "sign_hanging", 288, y + 3.4, 242, N, 3);
		TownKit.wall(c, "oars", 290, y - 1, 246, E, 1);
		TownKit.wall(c, "net_hung", 290, y + 1.4, 249, E, 0);
		Building.run(c, "pipe", 2, S, new int[] {280, y - 1, 252}, new int[] {280, y + 8, 252});

		// The workshop: a machine by the window, nets over everything.
		c.prop("net_table", 282.2, y, 246.0, 180, 0);
		TownKit.seat(c, "stool", 282.2, y, 247.1, 180, 2, "house1.work.seat");
		c.prop("net_heap", 284.6, y, 249.3, 20, 1);
		c.prop("net_heap", 281.0, y, 249.6, 100, 2);
		Building.span(c, "span_nets", 280.6, y + 2.9, 248.4, 284.6, y + 2.9, 247.4, 1);
		TownKit.wall(c, "shelf_tools", 280, y + 1.2, 247, E, 1);
		TownKit.wall(c, "buoys_hung", 280, y + 1.2, 249, E, 0);
		c.prop("rope_coil", 280.6, y, 245.6, 0, 2);
		c.prop("sack_open", 283.9, y, 245.6, 0, 4);
		c.prop("counter_2", 286.6, y, 250.5, 180, 0);
		TownKit.against(c, "stove_small", 288, y, 249, W, 0, 0);
		c.prop("table_round", 287.2, y, 247.4, 0, 2);
		c.prop("cups", 287.3, y + 0.77, 247.3, 0, 2);
		c.prop("fish_plate", 286.9, y + 0.77, 247.7, 40, 0);
		TownKit.seat(c, "chair_wood", 288.1, y, 247.2, 90, 1, "house1.table.seat");
		c.prop("chair_wood", 286.4, y, 248.2, -130, 1);
		TownKit.wall(c, "coat_rack", 288, y, 245, W, 1);
		Building.lamp(c, "lantern_hung", 286.5, y + 2, 247.5, 0, 0);
		Building.lamp(c, "lantern_hung", 281.5, y + 2, 246.5, 0, 1);
		Building.light(c, 283, y + 2, 249, 12);

		// Up: the bed, a wall of shells, a name sewn on everything.
		TownKit.flight(c, OsmaraBlocks.BOATWOOD, 283, y, 250, W, 4, 1);
		c.clear(280, y + 3, 250, 283, y + 3, 250);
		c.fill(280, y + 4, 249, 283, y + 4, 249, OsmaraBlocks.BOATWOOD.fence);
		c.set(279 + 1, y + 3, 250, OsmaraBlocks.BOATWOOD.stairs(W));
		c.air(280, y + 4, 249);
		int b = y + 4;
		c.prop("bed_box", 286.8, b, 244.72, 0, 2);
		TownKit.mark(c, "house1.bed", 287.2, b + 0.65, 244.6, 90);
		TownKit.wall(c, "shelf_shells", 281, b + 1.0, 244, S, 1);
		TownKit.wall(c, "shelf_shells", 284, b + 1.4, 244, S, 4);
		TownKit.against(c, "chest_drawers", 288, b, 248, W, 0, 1);
		TownKit.wall(c, "photos", 288, b + 1.2, 249, W, 5);
		c.prop("chair_arm", 281.4, b, 245.6, -40, 1);
		TownKit.mark(c, "house1.window.seat", 281.4, b, 245.6, -40);
		c.prop("basket", 282.6, b, 245.0, 0, 2);
		c.prop("rug_big", 284.4, b, 246.6, 0, 1);
		c.prop("kelp_pot", 280.5, b, 246.4, 0, 1);
		Building.lamp(c, "lantern_hung", 284.5, b + 2, 246.5, 0, 2);
		Building.light(c, 287, b + 2, 249, 12);
		// A ladder through a hatch to the roof.
		Building.ladder(c, 288, b, 250, N, top - 1);
		c.set(288, top - 1, 250, Canvas.facing(Blocks.LADDER, N));

		// The roof: nets on poles, a chair for the evening, where the way over the market begins.
		c.prop("net_poles", 282.4, top, 248.2, 0, 0);
		c.prop("net_poles", 283.0, top, 245.4, 0, 2);
		c.prop("table_side", 287.6, top, 245.4, 0, 3);
		TownKit.seat(c, "chair_wood", 286.7, top, 245.2, -60, 0, "house1.roof.seat");
		Building.lamp(c, "lantern", 287.6, top + 0.6, 245.4, 0, 1);
		c.prop("crab_pots", 280.8, top, 250.2, 90, 2);
		c.prop("kelp_pot", 288.3, top, 244.4, 0, 2);
		c.air(285, top, 251);
		TownKit.mark(c, "roofs.1", 286.5, top, 249.0, 0);
		// From the alley one gets up as well, over crates and a drainpipe with rungs.
		Building.ladder(c, 290, y + 2, 244, E, top);
		c.air(289, top, 244);
		c.prop("crate_stack", 290.6, y - 1, 244.7, 90, 0);
		TownKit.house(c, 1, 286.5, y, 241.8, 180, 285.4, y, 246.4, 30);
		c.zone("in.house1", 280, y, 244, 289, top - 1, 251, true);
	}

	/** Two old sisters, one roof, two of everything, and a hatch in the wall between them for the tea. x 293-303, z 250-256. */
	private static void sisters(Canvas c) {
		int y = G;
		Style blue = Style.plaster(OsmaraBlocks.PLASTER_BLUE, OsmaraBlocks.ROOF_SEA, 241);
		Style rose = Style.plaster(OsmaraBlocks.PLASTER_ROSE, OsmaraBlocks.ROOF_CLAY, 243).post(TownKit.TAR_BEAM).wood(OsmaraBlocks.DRIFTWOOD);
		int top = Building.shell(c, 293, y, 250, 298, 256, blue, 3);
		Building.shell(c, 298, y, 250, 303, 256, rose, 3);
		Building.gable(c, 293, top, 250, 303, 256, Direction.Axis.X, rose.gable().over(1));

		// Half the roof belongs to each.
		for (int x = 292; x <= 298; x++) {
			for (int z = 249; z <= 257; z++) {
				for (int h = top - 1; h <= top + 5; h++) {
					Object was = c.get(x, h, z).getBlock();

					if (was == OsmaraBlocks.ROOF_CLAY.stairs) {
						c.set(x, h, z, OsmaraBlocks.ROOF_SEA.stairs(z < 253 ? S : N));
					} else if (was == OsmaraBlocks.ROOF_CLAY.slab().getBlock()) {
						c.set(x, h, z, OsmaraBlocks.ROOF_SEA.slab());
					} else if (OsmaraBlocks.cubeOf(c.get(x, h, z)) == OsmaraBlocks.PLASTER_ROSE) {
						c.set(x, h, z, OsmaraBlocks.PLASTER_BLUE);
					}
				}
			}
		}

		Building.chimney(c, 297, top + 2, 251, 4, blue, 1);
		Building.door(c, Door.HOOD, 296, y, 256, S, blue, 1);
		Building.door(c, Door.HOOD, 300, y, 256, S, rose, 2);
		Building.window(c, Window.SHUTTERED, 294, y + 1, 256, S, blue, 2);
		Building.window(c, Window.SHUTTERED, 302, y + 1, 256, S, rose, 2);
		Building.window(c, Window.SMALL, 295, y + 1, 250, N, blue, 3);
		Building.window(c, Window.SMALL, 301, y + 1, 250, N, rose, 4);
		Building.window(c, Window.BAY_SMALL, 303, y + 1, 253, E, rose, 5);
		Building.window(c, Window.SHUTTERED, 293, y + 1, 253, W, blue, 6);
		// The hatch.
		c.air(298, y + 1, 253);
		c.set(298, y + 1, 253, OsmaraBlocks.BOATWOOD.slab());
		c.prop("cups", 298.5, y + 1.5, 253.5, 0, 1);
		c.prop("planter", 294.4, y, 257.4, 0, 0);
		c.prop("bench_wood", 298.4, y, 257.5, 0, 2);
		TownKit.mark(c, "house5.bench.seat", 298.4, y, 257.5, 0);

		// She: everything straight, blue, dusted twice a day.
		TownKit.bed(c, "bed_iron", 294, y, 251, N, 1, "house5.bed");
		TownKit.against(c, "chest_drawers", 296, y, 251, S, 0, 0);
		TownKit.wall(c, "picture", 297, y + 1.3, 252, W, 0);
		c.prop("table_round", 296.6, y, 253.6, 0, 1);
		c.prop("candles", 296.7, y + 0.77, 253.5, 0, 1);
		TownKit.seat(c, "chair_wood", 295.6, y, 253.6, -90, 0, "house5.table.seat");
		TownKit.against(c, "stove_small", 297, y, 255, W, -0.4, 1);
		TownKit.against(c, "cupboard", 294, y, 254, E, 0, 0);
		TownKit.wall(c, "clock_wall", 295, y + 1.8, 255, N, 0);
		Building.lamp(c, "lamp_oil_hung", 295.5, y + 2, 253.5, 0, 0);

		// The other: shells, wool, songs, crumbs.
		TownKit.bed(c, "bed_wood", 302, y, 251, N, 2, "house5.bed2");
		c.prop("table_round", 299.8, y, 253.7, 0, 2);
		c.prop("fruit_bowl", 299.9, y + 0.77, 253.6, 0, 1);
		c.prop("accordion", 299.5, y + 0.77, 254.0, 50, 1);
		TownKit.seat(c, "chair_wood", 300.8, y, 253.7, 90, 1, "house5.table.seat2");
		TownKit.wall(c, "shelf_shells", 300, y + 1.2, 251, S, 3);
		TownKit.against(c, "stove_small", 299, y, 255, E, 0.3, 0);
		c.prop("basket", 299.4, y, 251.7, 30, 2);
		c.prop("basket", 300.2, y, 251.6, 0, 3);
		c.prop("cushions", 301.8, y, 254.9, 0, 0);
		TownKit.wall(c, "drawings", 302, y + 1.2, 255, W, 5);
		TownKit.wall(c, "vines_wall", 299, y + 1.8, 252, E, 2);
		c.prop("rug_round", 300.8, y, 253.8, 0, 0);
		Building.lamp(c, "lamp_oil_hung", 300.5, y + 2, 252.5, 0, 1);
		// A bench on the seam of the two roofs belongs to nobody: there the cat sleeps.
		TownKit.house(c, 5, 296.5, y, 257.9, 180, 296.5, y, 254.7, 40);
		TownKit.mark(c, "house5.door2", 300.5, y, 257.7, 180);
		TownKit.mark(c, "house5.in2", 300.6, y, 254.9, 120);
		c.zone("in.house5", 294, y, 251, 303, top + 1, 256, true);
	}

	/** Nobody has lived here since that night. Boards before door and windows; somebody has been in through the roof. x 261-267, z 262-270. */
	private static void empty(Canvas c) {
		int y = G;
		Style s = Style.plaster(OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.ROOF_SEA, 251).wall(Canvas.worn(251, 0.34F, OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.MASONRY, OsmaraBlocks.MASONRY, Blocks.END_STONE)).post(Blocks.CRIMSON_STEM.defaultBlockState());
		int top = Building.shell(c, 261, y, 262, 267, 270, s, 3, 3);
		Building.gable(c, 261, top, 262, 267, 270, Direction.Axis.Z, s.gable().over(1).holes(0.16));
		// The door is a real one, but three planks and a chest hold it.
		Building.door(c, Door.PLAIN, 267, y, 265, E, s, 1);
		c.set(268, y, 265, Building.shutter(OsmaraBlocks.DRIFTWOOD, E, true, false));
		c.set(268, y + 1, 265, Building.shutter(OsmaraBlocks.BOATWOOD, E, true, true));
		c.prop("chain_hung", 268.7, y, 265.5, -90, 2);
		Building.window(c, Window.BOARDED, 267, y + 1, 268, E, s, 2);
		Building.window(c, Window.BOARDED, 267, y + 5, 266, E, s, 3);
		Building.window(c, Window.BOARDED, 264, y + 1, 262, N, s, 4);
		Building.window(c, Window.BOARDED, 264, y + 5, 262, N, s, 5);
		Building.window(c, Window.BOARDED, 261, y + 5, 266, W, s, 6);
		// The attic's hatch, open to the roofs of the neighbours.
		c.clear(264, top, 270, 264, top + 1, 270);
		c.set(264, top - 1, 271, OsmaraBlocks.DRIFTWOOD.topSlab());
		c.set(265, top - 1, 271, OsmaraBlocks.DRIFTWOOD.topSlab());
		c.set(265, top, 271, Building.shutter(OsmaraBlocks.DRIFTWOOD, S, true, false));
		TownKit.wall(c, "vines_wall", 268, y + 3.5, 267, E, 6);
		TownKit.wall(c, "poster", 268, y + 1.1, 266, E, 6);
		c.prop("tuft", 268.4, y, 269.4, 0, 0);
		c.prop("tuft", 268.5, y, 262.8, 0, 2);

		// Inside: the table is still laid.
		c.prop("table_plank", 264.0, y, 265.4, 90, 1);
		c.prop("plates", 264.2, y + 0.77, 264.8, 0, 1);
		c.prop("plates", 263.7, y + 0.77, 266.0, 70, 1);
		c.prop("cups", 264.0, y + 0.77, 265.4, 0, 0);
		TownKit.seat(c, "chair_wood", 262.9, y, 265.2, -90, 0, "house6.table.seat");
		c.prop("chair_wood", 265.4, y, 266.4, 140, 0);
		TownKit.against(c, "stove_iron_off", 262, y, 268, E, 0, 0);
		c.prop("counter_2", 262.5, y, 266.4 + 3.1, -90, 1);
		TownKit.wall(c, "clock_wall", 262, y + 1.8, 264, E, 1);
		c.prop("tarp_heap", 265.6, y, 263.9, 10, 0);
		c.prop("chest", 266.3, y, 265.5, 90, 2);
		c.prop("rubble", 265.6, y, 268.7, 40, 2);
		TownKit.wall(c, "picture", 264, y + 1.3, 269, N, 5);
		Building.light(c, 264, y + 2, 266, 6);
		// Steps with one missing.
		TownKit.flight(c, OsmaraBlocks.DRIFTWOOD, 262, y, 269, E, 4, 1);
		c.clear(262, y + 3, 269, 265, y + 3, 269);
		c.set(264, y + 2, 269, TownKit.AIR);
		int b = y + 4;
		c.fill(262, b, 268, 265, b, 268, OsmaraBlocks.DRIFTWOOD.fence);
		c.set(264, b, 268, TownKit.AIR);
		c.set(265, b, 268, TownKit.AIR);
		TownKit.bed(c, "bed_wood", 262, b, 263, N, 0, "house6.bed");
		TownKit.bed(c, "bed_child", 266, b, 263, N, 4, null);
		c.prop("doll", 266.4, b + 0.45, 263.6, 20, 1);
		TownKit.wall(c, "drawings", 266, b + 1.0, 264, W, 3);
		TownKit.against(c, "wardrobe", 262, b, 265, E, 0, 2);
		c.prop("tarp_heap", 264.4, b, 266.6, 80, 1);
		Building.light(c, 264, b + 2, 265, 6);
		// The attic: a bedroll, a candle burnt last week, a list of names.
		Building.ladder(c, 266, b, 267, W, top - 1);
		c.set(266, top - 1, 267, Canvas.facing(Blocks.LADDER, W));
		c.prop("bedroll", 262.9, top, 265.0, 180, 0);
		c.prop("candles", 263.9, top, 264.4, 0, 1);
		Building.light(c, 264, top + 1, 265, 8);
		c.prop("poster", 264.5, top + 0.6, 263.5, 0, 5);
		c.prop("crate_small", 265.2, top, 264.0, 30, 1);
		TownKit.mark(c, "roofs.6", 264.4, top, 268.6, 0);
		TownKit.mark(c, "house6.attic", 263.9, top, 266.4, 180);
		c.mark("find.town.4", 262.7, top, 263.8, 200);
		TownKit.house(c, 6, 269.4, y, 265.5, 90, 264.6, y, 267.6, 160);
		c.zone("in.house6", 262, y, 263, 267, top + 3, 270, true);
	}

	/** Ropes and lamp oil downstairs, all in good order; upstairs more beds than people; and under the carpet a way down. x 272-280, z 272-281. */
	private static void smuggler(Canvas c) {
		int y = G;
		Style s = Style.boards(OsmaraBlocks.BOATWOOD, OsmaraBlocks.ROOF_SEA, 261);
		Style up = Style.hull(OsmaraBlocks.HULL_RED, 262).floor(Canvas.mix(263, OsmaraBlocks.DRIFTWOOD));
		Building.shell(c, 272, y, 272, 280, 281, s.foot(Canvas.mix(264, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.QUAY)), 3, 3);
		int top = Building.storey(c, 272, y + 8, 271, 281, 281, up, 3);
		Building.brackets(c, 272, y + 8, 271, 281, 271, N, OsmaraBlocks.STEEL);
		Building.terrace(c, 272, top, 271, 281, 281, Canvas.worn(265, 0.25F, OsmaraBlocks.DECK_PLATE, OsmaraBlocks.GRATING, OsmaraBlocks.HULL_RUST), OsmaraBlocks.QUAY, 0);
		Building.door(c, Door.PLAIN, 274, y, 272, N, s, 1);
		Building.window(c, Window.SHOP, 277, y + 1, 272, N, s, 2);
		Building.window(c, Window.WIDE, 278, y + 5, 272, N, s, 3);
		Building.window(c, Window.SHUTTERED, 274, y + 5, 272, N, s, 4);
		Building.window(c, Window.PORTHOLE, 274, y + 9, 271, N, up, 5);
		Building.window(c, Window.PORTHOLE, 278, y + 9, 271, N, up, 6);
		Building.window(c, Window.SHUTTERED, 280, y + 5, 276, E, s, 7);
		Building.window(c, Window.SHUTTERED, 272, y + 5, 275, W, s, 8);
		Building.window(c, Window.SMALL, 280, y + 1, 278, E, s, 9);
		Building.window(c, Window.ROUND, 276, y + 5, 281, S, s, 10);
		TownKit.wall(c, "sign_hanging", 273, y + 3.2, 271, N, 6);
		TownKit.wall(c, "exhaust", 282, y + 9, 279, E, 1);
		Building.run(c, "cable", 1, W, new int[] {271, y + 1, 279}, new int[] {271, y + 10, 279});
		TownKit.wall(c, "ladder_leaning", 281, y, 274, E, 2);

		// The shop.
		c.prop("counter_2", 277.6, y, 274.9, 180, 2);
		TownKit.mark(c, "house7.shop", 277.6, y, 276.0, 180);
		TownKit.wall(c, "shelf_jars", 279, y + 1.1, 274, W, 1);
		TownKit.wall(c, "shelf_tools", 279, y + 1.1, 276, W, 4);
		c.prop("rope_coil", 273.7, y, 274.6, 0, 1);
		c.prop("rope_coil", 273.6, y, 275.7, 60, 2);
		TownKit.wall(c, "map_wall", 273, y + 0.9, 277, E, 0);
		c.prop("barrel", 279.4, y, 277.6, 0, 1);
		Building.lamp(c, "lantern_hung", 275.5, y + 2, 274.5, 0, 1);

		// The hatch: the carpet turned back, a chest moved aside. Rungs down.
		c.fill(275, y - 1, 278, 275, y - 1, 278, TownKit.AIR);
		c.set(275, y - 1, 278, Canvas.facing(Blocks.LADDER, N));
		c.set(275, y, 279, Building.shutter(OsmaraBlocks.DRIFTWOOD, N, true, false));
		c.prop("rug_big", 276.6, y, 276.9, 90, 2);
		c.prop("chest", 273.9, y, 279.4, -50, 0);
		TownKit.mark(c, "tunnel.in1", 275.5, y, 276.8, 0);
		// The stair to the rooms.
		TownKit.flight(c, OsmaraBlocks.DRIFTWOOD, 279, y, 280, W, 4, 1);
		c.clear(276, y + 3, 280, 279, y + 3, 280);
		c.fill(276, y + 4, 279, 279, y + 4, 279, OsmaraBlocks.DRIFTWOOD.fence);
		c.air(276, y + 4, 279);

		int k = y + 4;
		TownKit.against(c, "stove_iron", 279, k, 274, W, 0, 2);
		c.prop("table_long", 276.4, k, 275.6, 0, 1);
		c.prop("bread", 276.0, k + 0.77, 275.6, 20, 0);
		c.prop("cups", 277.0, k + 0.77, 275.7, 70, 2);
		c.prop("lantern_off", 275.5, k + 0.77, 275.5, 20, 0);
		TownKit.seat(c, "bench_wood", 276.4, k, 276.7, 180, 1, "house7.table.seat");
		TownKit.seat(c, "chair_wood", 276.4, k, 274.6, 0, 2, "house7.table.seat2");
		TownKit.against(c, "cupboard", 273, k, 274, E, 0, 3);
		c.prop("crate_stack", 273.9, k, 278.6, 90, 1);
		c.prop("harmonium", 273.4, k, 276.4, -90, 1);
		Building.lamp(c, "lamp_oil_hung", 276.5, k + 2, 275.5, 0, 0);
		Building.light(c, 278, k + 2, 278, 11);

		// Bunks for guests without names.
		int b = y + 8;
		Building.ladder(c, 273, k, 280, N, b - 1);
		c.set(273, b - 1, 280, Canvas.facing(Blocks.LADDER, N));
		TownKit.bed(c, "bed_bunk", 280, b, 272, N, 0, "house7.bed2");
		TownKit.bed(c, "bed_bunk", 278, b, 272, N, 1, "house7.bed3");
		TownKit.bed(c, "bed_wood", 273, b, 272, N, 1, "house7.bed");
		c.prop("screen", 275.9, b, 273.4, 90, 2);
		TownKit.against(c, "desk_papers", 280, b, 277, W, 0, 0);
		TownKit.wall(c, "map_wall", 280, b + 1.1, 279, W, 2);
		c.prop("radio", 279.9, b + 0.8, 276.7, 90, 0);
		TownKit.seat(c, "stool", 279.0, b, 277.0, -90, 0, "house7.radio.seat");
		c.prop("crate_long", 277.0, b, 279.9, 0, 1);
		c.prop("bedroll", 274.0, b, 277.6, 90, 2);
		TownKit.wall(c, "coat_rack", 273, b, 276, E, 3);
		Building.lamp(c, "lantern_hung", 277.5, b + 2, 275.5, 0, 0);
		Building.light(c, 275, b + 2, 279, 10);
		// Out to the roof.
		Building.ladder(c, 280, b, 280, N, top - 1);
		c.set(280, top - 1, 280, Canvas.facing(Blocks.LADDER, N));
		TownKit.house(c, 7, 274.5, y, 270.4, 180, 274.8, y, 274.4, 0);
		c.zone("in.house7", 273, y, 272, 281, top - 1, 281, true);
	}
}
