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

/** Phase 34: the houses north of the square: the medic's white hull, the clock mender's tower of a house, the family's crooked one beside the great stair. */
final class HousesNorth {
	private static final Direction N = Direction.NORTH;
	private static final Direction E = Direction.EAST;
	private static final Direction S = Direction.SOUTH;
	private static final Direction W = Direction.WEST;

	private HousesNorth() {
	}

	static void build(Canvas c) {
		medic(c);
		clockMender(c);
		family(c);
	}

	/** The infirmary: the middle of a white liner that came down in the bay, its corridor lights still on. x 277-290, z 217-228. */
	private static void medic(Canvas c) {
		int y = G + 1;
		Style s = Style.hull(OsmaraBlocks.HULL_WHITE, 201).wall(Canvas.worn(201, 0.13F, OsmaraBlocks.HULL_WHITE, OsmaraBlocks.HULL_WHITE, OsmaraBlocks.HULL_GREY, OsmaraBlocks.HULL_TEAL)).floor(Canvas.worn(202, 0.12F, OsmaraBlocks.TILES_FLOOR, OsmaraBlocks.DECK_PLATE));
		int top = Building.shell(c, 277, y, 217, 290, 228, s, 4);
		// A teal stripe all round, as liners have.
		c.walls(277, y + 3, 217, 290, y + 3, 228, (x, h, z) -> OsmaraBlocks.familyOf(c.get(x, h, z).getBlock()) == null && c.get(x, h, z).getBlock() != TownKit.TAR_BEAM.getBlock() ? OsmaraBlocks.HULL_TEAL.state() : null);
		Building.hullRoof(c, 277, top, 217, 290, 228, Direction.Axis.X, 5, 0, Canvas.worn(203, 0.2F, OsmaraBlocks.HULL_WHITE, OsmaraBlocks.HULL_GREY, OsmaraBlocks.HULL_RUST), OsmaraBlocks.STEEL, TownKit.TAR_BEAM);
		// A dormer of glass over the ward.
		c.fill(281, top + 3, 228, 286, top + 3, 228, OsmaraBlocks.STEEL.slab());

		// The way in: two wide, no door; a canopy with the sign.
		Building.door(c, Door.OPEN, 283, y, 228, S, s, 1);
		Building.door(c, Door.OPEN, 284, y, 228, S, s, 1);
		c.fill(283, y, 228, 284, y + 1, 228, TownKit.AIR);
		c.fill(281, y + 4, 229, 286, y + 4, 230, OsmaraBlocks.STEEL.slab());
		c.set(281, y + 4, 230, OsmaraBlocks.STEEL.stairs(N, true));
		c.set(286, y + 4, 230, OsmaraBlocks.STEEL.stairs(N, true));
		TownKit.wall(c, "sign_board", 283, y + 5, 229, S, 9);
		c.prop("door_cords", 283.5, y, 228.5, 0, 2);
		c.prop("door_cords", 284.5, y, 228.5, 0, 5);
		TownKit.wall(c, "lamp_cage", 282, y + 2, 229, S, 1);
		TownKit.wall(c, "lamp_cage", 285, y + 2, 229, S, 2);
		Building.window(c, Window.WIDE, 280, y + 1, 228, S, s, 1);
		Building.window(c, Window.WIDE, 289, y + 1, 228, S, s, 2);

		for (int x = 279; x <= 288; x += 3) {
			Building.window(c, Window.PORTHOLE, x, y + 2, 217, N, s, x);
		}

		Building.window(c, Window.ROUND, 290, y + 1, 220, E, s, 5);
		Building.window(c, Window.SMALL, 277, y + 1, 225, W, s, 6);
		c.prop("bench_iron", 279.6, y, 229.7, 0, 2);
		TownKit.mark(c, "medic.wait.seat", 279.6, y, 229.8, 0);
		c.prop("planter", 288.4, y, 229.4, 0, 0);
		TownKit.wall(c, "air_unit", 291, y + 2.1, 225, E, 1);
		Building.run(c, "pipe", 5, E, new int[] {291, y, 223}, new int[] {291, y + 4, 223});

		// The room in front: a desk, a bench, a shelf of what there is left.
		c.fill(278, y, 222, 289, y + 3, 222, Canvas.worn(205, 0.1F, OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.HULL_WHITE));
		c.clear(283, y, 222, 284, y + 1, 222);
		c.set(283, y + 2, 222, Building.axis(TownKit.TAR_BEAM, Direction.Axis.X));
		c.set(284, y + 2, 222, Building.axis(TownKit.TAR_BEAM, Direction.Axis.X));
		c.set(280, y + 1, 222, Blocks.GLASS_PANE);
		c.set(281, y + 1, 222, Blocks.GLASS_PANE);
		c.set(287, y + 1, 222, Blocks.GLASS_PANE);
		c.prop("desk_papers", 287.2, y, 225.2, 90, 0);
		TownKit.seat(c, "chair_wood", 288.2, y, 225.2, 90, 2, "medic.desk.seat");
		TownKit.mark(c, "medic.desk", 288.3, y, 224.0, 90);
		TownKit.wall(c, "medicine_cabinet", 289, y + 1.1, 226, W, 0);
		TownKit.wall(c, "shelf_jars", 289, y + 1.1, 224, W, 3);
		TownKit.wall(c, "clock_wall", 285, y + 2.2, 223, S, 1);
		TownKit.wall(c, "notices", 282, y + 0.9, 223, S, 4);
		c.prop("bench_wood", 279.0, y, 225.0, -90, 2);
		TownKit.mark(c, "medic.bench.seat", 279.0, y, 224.8, -90);
		TownKit.wall(c, "drawings", 278, y + 1.2, 226, E, 7);
		c.prop("toy_blocks", 280.2, y, 226.3, 25, 1);
		c.prop("basket", 278.9, y, 227.0, 0, 0);
		Building.lamp(c, "lantern_hung", 283.5, y + 3, 225.5, 0, 1);
		Building.light(c, 287, y + 3, 225, 14);
		Building.light(c, 280, y + 3, 225, 14);
		c.prop("rug_long", 283.9, y, 225.0, 90, 1);

		// The ward: three beds under portholes, screens between, one old machine.
		String[] beds = {"medic.bed1.bed", "medic.bed2.bed", "medic.bed3.bed"};
		int[] at = {279, 283, 287};

		for (int i = 0; i < 3; i++) {
			double px = at[i] + 0.5;
			Building.lamp(c, "med_bed", px, y, 219.05, 0, i);
			TownKit.mark(c, beds[i], px, y + 0.72, 219.05, 0);
			TownKit.mark(c, "medic.bed" + (i + 1), px + 1.3, y, 219.6, 90);

			if (i < 2) {
				c.prop("screen", px + 2.1, y, 219.0, 90, i + 1);
			}
		}

		c.prop("drip_stand", 278.5, y, 218.6, 0, 0);
		c.prop("drip_stand", 286.4, y, 218.5, 0, 1);
		TownKit.against(c, "table_side", 280, y, 218, S, 0.3, 1);
		c.prop("cups", 280.8, y + 0.6, 218.4, 0, 0);
		TownKit.against(c, "machine_tall", 289, y, 219, W, 0, 1);
		TownKit.wall(c, "picture", 285, y + 1.4, 218, S, 6);
		c.prop("stool", 280.9, y, 220.6, 0, 1);
		c.prop("sink", 278.5, y, 221.5, 180, 1);
		c.prop("counter_1", 279.5, y, 221.5, 180, 3);
		c.prop("doll", 288.4, y, 220.8, -140, 2);
		Building.light(c, 279, y + 3, 219, 13);
		Building.light(c, 284, y + 3, 219, 13);
		Building.light(c, 288, y + 3, 219, 13);
		Building.lamp(c, "lantern_hung", 281.5, y + 3, 220.5, 0, 1);
		Building.lamp(c, "lantern_hung", 286.5, y + 3, 220.5, 0, 1);
		TownKit.mark(c, "medic", 283.9, y, 230.5, 180);
		TownKit.mark(c, "medic.in", 283.9, y, 224.4, 180);
		c.zone("in.medic", 278, y, 218, 290, y + 5, 228, true);
		// The way round behind: a water tank, wash on a line.
		c.prop("water_tank", 288.0, c.top(288, 214) + 1, 214.5, 0, 1);
	}

	/** Four rooms on top of each other, each full of time: shop, kitchen, bed, clockwork. x 265-272, z 219-227. */
	private static void clockMender(Canvas c) {
		int y = G + 1;
		Style s = Style.plaster(OsmaraBlocks.PLASTER_ROSE, OsmaraBlocks.ROOF_SEA, 211);
		Building.shell(c, 265, y, 219, 272, 227, s, 3);
		int top = Building.storey(c, 265, y + 4, 219, 272, 228, s, 3);
		Building.brackets(c, 265, y + 4, 228, 272, 228, S, s.wood());
		top = Building.storey(c, 264, top, 219, 272, 228, s.wall(Canvas.worn(212, 0.05F, OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.MASONRY)), 3);
		Building.brackets(c, 264, y + 8, 219, 264, 228, W, s.wood());
		TownKit.steep(c, OsmaraBlocks.ROOF_SEA, 264, top, 218, 272, 229, Building.gable(c, 264, top, 219, 272, 228, Direction.Axis.Z, s.gable().over(1).pitch(2).holes(0.03)));
		// (Up in the loft: a floor stays, the works of the great clock behind its face.)
		int loft = top;

		Building.door(c, Door.HOOD, 270, y, 227, S, s, 1);
		Building.window(c, Window.SHOP, 267, y + 1, 227, S, s, 3);
		Building.window(c, Window.WIDE, 271, y + 5, 228, S, s, 4);
		Building.window(c, Window.SHUTTERED, 267, y + 5, 228, S, s, 5);
		Building.window(c, Window.SHUTTERED, 265, y + 5, 224, W, s, 6);
		Building.window(c, Window.SHUTTERED, 264, y + 9, 225, W, s, 7);
		Building.window(c, Window.WIDE, 272, y + 9, 225, E, s, 8);
		Building.window(c, Window.SHUTTERED, 272, y + 5, 225, E, s, 9);
		Building.window(c, Window.SMALL, 268, y + 5, 219, N, s, 10);
		// The great clock: its hands stopped at the same hour as every clock in town did once. Only this one was never set right.
		Building.lamp(c, "lamp_cage", 268.5, y + 11.6, 229.5, 0, 3);
		c.prop("clock_great", 268.5, y + 9.2, 229.5, 0, 9 * 60 + 47);
		TownKit.wall(c, "sign_hanging", 272, y + 3.6, 229, S, 12);
		Building.chimney(c, 266, loft + 5, 221, 6, s, 1);

		// The stair winds through all of it.
		Building.spiral(c, 270, y, 221, 1, loft, OsmaraBlocks.BOATWOOD, TownKit.BEAM);

		// The shop.
		TownKit.against(c, "clock_stand", 266, y, 226, E, 0, 1);
		TownKit.against(c, "clock_stand", 266, y, 221, E, 0, 6);
		TownKit.against(c, "clock_stand", 266, y, 220, E, 0.1, 3);
		TownKit.wall(c, "gears_wall", 266, y + 1.2, 224, E, 0);
		TownKit.wall(c, "clock_wall", 268, y + 1.7, 220, S, 0);
		TownKit.wall(c, "clock_wall", 267, y + 1.4, 220, S, 1);
		TownKit.wall(c, "clock_wall", 271, y + 1.8, 224, W, 1);
		TownKit.wall(c, "clock_wall", 271, y + 1.1, 225, W, 0);
		TownKit.against(c, "workbench", 267, y, 225, N, 0, 2);
		c.prop("counter_2", 269.0, y, 223.6, 180, 1);
		TownKit.mark(c, "house4.shop", 268.4, y, 222.4, 0);
		TownKit.mark(c, "house4.guest", 270.4, y, 225.4, 145);
		Building.lamp(c, "lantern_hung", 268.5, y + 2, 224.5, 0, 0);

		// The kitchen over it: laid for one, a second chair with books on it.
		int k = y + 4;
		TownKit.against(c, "stove_iron", 266, k, 221, E, 0, 1);
		c.prop("counter_1", 266.5, k, 222.7, -90, 2);
		c.prop("sink", 266.5, k, 223.7, -90, 0);
		c.prop("table_round", 268.9, k, 226.1, 0, 1);
		c.prop("meal", 268.6, k + 0.77, 226.2, 90, 1);
		c.prop("clock_wall", 269.2, k + 0.95, 225.9, 0, 0);
		TownKit.seat(c, "chair_wood", 267.8, k, 226.2, -90, 0, "house4.table.seat");
		c.prop("chair_wood", 270.0, k, 226.4, 80, 0);
		c.prop("books_stack", 270.0, k + 0.46, 226.4, 40, 0);
		TownKit.against(c, "cupboard", 271, k, 223, W, 0.6, 2);
		TownKit.wall(c, "photos", 269, k + 1.2, 227, N, 3);
		c.prop("rug_round", 268.8, k, 224.0, 0, 0);
		Building.lamp(c, "lamp_oil_hung", 268.5, k + 2, 225.5, 0, 0);

		// The bedroom: a bed by the window over the square.
		int b = y + 8;
		TownKit.bed(c, "bed_iron", 265, b, 226, N, 2, null);
		TownKit.mark(c, "house4.bed", 265.5, b + 0.55, 226.0 - 0.0, 0);
		TownKit.against(c, "wardrobe", 265, b, 221, E, 0, 1);
		TownKit.against(c, "chest_drawers", 268, b, 220, S, 0, 4);
		TownKit.against(c, "desk_papers", 270, b, 227, N, 0, 1);
		TownKit.seat(c, "chair_wood", 270.4, b, 226.1, 0, 1, "house4.desk.seat");
		TownKit.wall(c, "mirror", 266, b + 1.1, 220, S, 1);
		TownKit.wall(c, "shelf_books", 271, b + 1.2, 224, W, 2);
		c.prop("rug_long", 267.7, b, 224.4, 90, 2);
		Building.lamp(c, "lantern_hung", 268.5, b + 2, 224.5, 0, 2);

		// Under the roof: the great clock's works, and drawings of a tower that was never built.
		TownKit.wall(c, "gears_wall", 268, loft + 0.9, 227, N, 2);
		TownKit.wall(c, "gears_wall", 267, loft + 2.2, 227, N, 1);
		c.prop("chest", 266.4, loft, 224.4, -90, 0);
		c.prop("ladder_leaning", 268.5, loft, 226.6, 180, 1);
		c.prop("crate_open", 270.4, loft, 226.4, 200, 5);
		c.prop("table_low", 267.6, loft, 221.6, 0, 1);
		c.prop("music_drum", 268.8, loft, 222.0, 0, 2);
		Building.lamp(c, "lantern", 267.6, loft + 0.42, 221.6, 0, 0);
		Building.light(c, 268, loft + 2, 224, 9);
		TownKit.mark(c, "house4.loft", 268.4, loft, 224.4, 0);
		TownKit.house(c, 4, 270.5, y, 229.4, 180, 269.4, y, 225.6, 60);
		c.zone("in.house4", 265, y, 220, 272, loft + 7, 228, true);
	}

	/** A family of five in what was a ferry's crew quarters: the table is too small, the kitchen always warm, the children live in the cellar with the view. */
	private static void family(Canvas c) {
		int y = G + 13;
		Style s = Style.plaster(OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.ROOF_CLAY, 221);
		Style low = Style.stone(OsmaraBlocks.ROOF_CLAY, 222).floor(Canvas.mix(223, OsmaraBlocks.DRIFTWOOD));
		// The lower storey stands before the slope.
		TownKit.open(c, 249, y - 4, 216, 257, 226);
		Building.shell(c, 249, y - 4, 216, 257, 226, low, 3);
		int top = Building.shell(c, 246, y, 216, 257, 226, s, 3);
		// The kitchen's end juts out to the east on brackets.
		Building.brackets(c, 258, y, 217, 258, 224, E, s.wood());
		Building.gable(c, 246, top, 216, 257, 226, Direction.Axis.X, s.gable().over(1).holes(0.05));
		Building.dormer(c, 250, top + 1, 225, S, s);
		Building.chimney(c, 255, top + 2, 218, 5, s, 1);
		Building.door(c, Door.HOOD, 248, y, 226, S, s, 1);
		Building.window(c, Window.WIDE, 252, y + 1, 226, S, s, 2);
		Building.window(c, Window.SMALL, 255, y + 1, 226, S, s, 3);
		Building.window(c, Window.BAY_SMALL, 257, y + 1, 220, E, s, 4);
		Building.window(c, Window.SHUTTERED, 257, y + 1, 224, E, s, 5);
		Building.window(c, Window.SHUTTERED, 246, y + 1, 221, W, s, 6);
		Building.window(c, Window.SHUTTERED, 251, y + 1, 216, N, s, 7);
		// The children's balcony.
		Building.balcony(c, 257, y - 4, 221, E, 5, 2, OsmaraBlocks.BOATWOOD);
		Building.door(c, Door.PLAIN, 257, y - 4, 221, E, low, 2);
		Building.window(c, Window.PORTHOLE, 257, y - 3, 218, E, low, 3);
		Building.window(c, Window.PORTHOLE, 257, y - 3, 224, E, low, 4);

		// Kitchen and table for five.
		TownKit.against(c, "stove_tiled", 255, y, 217, S, 0.4, 1);
		c.prop("counter_2", 253.0, y, 217.5, 0, 1);
		c.prop("sink", 251.5, y, 217.5, 0, 0);
		TownKit.wall(c, "shelf_crockery", 253, y + 1.2, 217, S, 4);
		TownKit.wall(c, "pots_hung", 251, y + 1.3, 217, S, 2);
		c.prop("table_plank", 253.9, y, 221.6, 0, 2);
		c.prop("meal", 253.4, y + 0.77, 221.9, 0, 3);
		c.prop("meal", 254.4, y + 0.77, 221.3, 180, 2);
		c.prop("soup_pot", 253.9, y + 0.77, 221.6, 30, 1);
		TownKit.seat(c, "bench_wood", 253.9, y, 222.75, 180, 0, "house3.table.seat");
		TownKit.seat(c, "chair_wood", 253.5, y, 220.5, 0, 1, "house3.table.seat2");
		TownKit.seat(c, "chair_wood", 252.4, y, 221.6, -90, 1, "house3.table.seat3");
		c.prop("stool", 254.6, y, 220.4, 0, 1);
		c.prop("basket", 256.3, y, 223.4, 0, 0);
		c.prop("toy_boat", 251.6, y, 223.0, 60, 1);
		c.prop("toy_blocks", 250.5, y, 222.0, 10, 0);
		TownKit.wall(c, "drawings", 254, y + 1.0, 225, N, 2);
		TownKit.wall(c, "coat_rack", 250, y, 225, N, 5);
		c.prop("wash_tub", 249.6, y, 218.4, 0, 0);
		Building.span(c, "span_laundry", 248.8, y + 2.7, 219.2, 248.8, y + 2.7, 223.6, 4);
		Building.lamp(c, "lamp_oil_hung", 253.9, y + 2, 221.6, 0, 1);
		Building.lamp(c, "lantern_hung", 249.5, y + 2, 224.5, 0, 0);

		// The parents' corner behind a screen, a cradle for the next one.
		TownKit.bed(c, "bed_wood", 247, y, 219, W, 1, "house3.bed");
		c.prop("screen", 248.4, y, 221.0, 0, 4);
		TownKit.against(c, "chest_drawers", 247, y, 217, E, 0, 2);
		c.prop("cradle", 247.8, y, 222.6, 80, 1);
		TownKit.wall(c, "picture", 247, y + 1.3, 223, E, 2);

		// Down to the children.
		TownKit.flight(c, OsmaraBlocks.DRIFTWOOD, 251, y - 4, 225, E, 4, 1);
		c.clear(251, y - 1, 225, 254, y - 1, 225);
		c.fill(251, y, 224, 254, y, 224, OsmaraBlocks.DRIFTWOOD.fence);
		c.set(255, y - 1, 225, OsmaraBlocks.DRIFTWOOD.full());
		TownKit.bed(c, "bed_child", 250, y - 4, 217, N, 0, "house3.bed2");
		TownKit.bed(c, "bed_child", 252, y - 4, 217, N, 1, "house3.bed3");
		TownKit.bed(c, "bed_bunk", 255, y - 4, 217, N, 2, "house3.bed4");
		c.prop("table_low", 253.6, y - 4, 221.4, 10, 2);
		c.prop("cushions", 253.4, y - 4, 222.9, 0, 1);
		c.prop("doll", 253.4, y - 3.58, 221.4, -30, 0);
		c.prop("ship_model", 255.9, y - 4, 224.6, 160, 1);
		TownKit.wall(c, "drawings", 250, y - 2.9, 221, E, 1);
		TownKit.wall(c, "drawings", 250, y - 2.9, 223, E, 4);
		TownKit.wall(c, "map_wall", 256, y - 2.8, 224, W, 1);
		c.prop("shells", 251.6, y - 4, 220.2, 0, 1);
		c.prop("rug_round", 253.4, y - 4, 221.6, 0, 1);
		Building.lamp(c, "lantern_hung", 253.5, y - 2, 221.5, 0, 2);
		Building.light(c, 251, y - 2, 219, 12);
		Building.light(c, 255, y - 2, 219, 12);
		Building.light(c, 255, y + 2, 219, 12);
		TownKit.mark(c, "house3.kids", 252.4, y - 4, 222.4, -60);
		c.mark("find.town.3", 251.0, y - 4, 224.2, 0);
		TownKit.house(c, 3, 248.5, y, 228.2, 180, 249.8, y, 223.6, -110);
		c.zone("in.house3", 247, y - 4, 217, 257, y + 5, 226, true);
		// Under the balcony hangs what the children lost.
		c.prop("planter", 259.2, y - 4, 219.8, -90, 0);
	}
}
