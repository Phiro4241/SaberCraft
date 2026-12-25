package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.DockKit.against;
import static com.phiro.sabercraft.planet.area.town.DockKit.wall;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Phase 34: the houses on the quay: the harbour master's at the very edge (x 320..326, z 250..257), the fishing club's hut, the yard where droids come to be mended or forgotten. */
final class QuayHouse {
	private static final int Y = 86;

	private QuayHouse() {
	}

	static void build(Canvas c) {
		master(c);
		hut(c);
		droids(c);
	}

	private static void master(Canvas c) {
		Building.Style s = Building.Style.plaster(OsmaraBlocks.PLASTER_BLUE, OsmaraBlocks.ROOF_CLAY, 111);
		DockKit.level(c, 319, 249, 326, 258, Y - 1, 112, DockKit.PROMENADE, DockKit.QUAY_WALL);
		Building.shell(c, 320, Y, 250, 326, 257, s, 3);
		// The storey above is wider: it looks out over the edge.
		int roof = Building.storey(c, 320, Y + 4, 250, 327, 258, s, 3);
		Building.brackets(c, 327, Y + 4, 250, 327, 257, Direction.EAST, OsmaraBlocks.DRIFTWOOD);
		Building.brackets(c, 320, Y + 4, 258, 326, 258, Direction.SOUTH, OsmaraBlocks.DRIFTWOOD);
		Building.hip(c, 320, roof, 250, 327, 258, s.gable().over(1).pitch(1.0));
		Building.door(c, Building.Door.HOOD, 322, Y, 257, Direction.SOUTH, s, 1);
		Building.window(c, Building.Window.WIDE, 324, Y + 1, 257, Direction.SOUTH, s, 2);
		Building.window(c, Building.Window.WIDE, 326, Y + 1, 254, Direction.EAST, s, 3);
		Building.window(c, Building.Window.SHUTTERED, 326, Y + 1, 251, Direction.EAST, s, 4);
		Building.window(c, Building.Window.SHUTTERED, 320, Y + 1, 253, Direction.WEST, s, 5);
		Building.window(c, Building.Window.SMALL, 323, Y + 2, 250, Direction.NORTH, s, 6);
		int up = Y + 4;
		Building.window(c, Building.Window.BAY_SMALL, 327, up + 1, 254, Direction.EAST, s, 7);
		Building.window(c, Building.Window.SHUTTERED, 322, up + 1, 258, Direction.SOUTH, s, 8);
		Building.window(c, Building.Window.SHUTTERED, 325, up + 1, 258, Direction.SOUTH, s, 9);
		Building.window(c, Building.Window.SHUTTERED, 320, up + 1, 254, Direction.WEST, s, 10);
		Building.window(c, Building.Window.WIDE, 323, up + 1, 250, Direction.NORTH, s, 11);
		Building.chimney(c, 321, roof, 251, 6, s, 1);

		// The office: the book, the slate, pigeonholes nobody writes to any more.
		c.prop("harbour_book", 324.4, Y, 254.2, 180.0F, 0);
		c.prop("rug_long", 323.0, Y + 0.01, 254.6, 0.0F, 2);
		against(c, "desk_papers", 325, Y, 252, Direction.WEST, 0.3, 0);
		c.prop("chair_arm", 324.2, Y, 252.2, -90.0F, 0);
		wall(c, "map_wall", 324, Y + 1.0, 251, Direction.SOUTH, 1);
		wall(c, "shelf_books", 322, Y + 1.3, 251, Direction.SOUTH, 9);
		against(c, "chest_drawers", 322, Y, 251, Direction.SOUTH, 0.0, 3);
		against(c, "clock_stand", 325, Y, 256, Direction.WEST, 0.1, 2);
		wall(c, "tide_mark", 321, Y + 1.4, 252, Direction.EAST, 1);
		against(c, "bench_wood", 321, Y, 255, Direction.EAST, 0.0, 2);
		wall(c, "notices", 321, Y + 1.3, 254 + 1, Direction.EAST, 14);
		wall(c, "coat_rack", 324, Y, 256, Direction.NORTH, 2);
		c.prop("radio", 325.6, Y + 0.78, 251.7, 80.0F, 0);
		c.prop("cups", 325.4, Y + 0.78, 253.0, 0.0F, 0);
		c.prop("lifebuoy", 320.5 + 1.0, Y + 1.9, 253.5, -90.0F, 0);
		Building.lamp(c, "lamp_oil_hung", 323.5, Y + 2, 254.0, 0.0F, 1);
		Building.lamp(c, "stove_small", 321.5, Y, 251.4 + 0.2, -45.0F, 1);
		// Up to the rooms: a ship's stair behind the stove.
		c.fill(321, Y, 256, 321, up - 1, 256, Canvas.facing(Blocks.LADDER, Direction.EAST));
		c.mark("town.harbour.desk", 324.4, Y, 253.2, 0);
		c.mark("town.harbour.desk.seat", 324.2, Y, 252.2, -90);
		c.mark("town.harbour.guest", 323.6, Y, 255.6, 200);
		c.mark("town.harbour.door", 322.5, Y, 259.4, 180);
		c.zone("in.harbour", 321, Y - 1, 251, 327, up + 4, 258, true);

		// Above: laid for two, one cup never used.
		c.prop("bed_wood", 321.8, up, 252.4, 0.0F, 2);
		c.mark("town.harbour.bed", 321.8, up, 252.4, 0);
		against(c, "wardrobe", 323, up, 251, Direction.SOUTH, 0.2, 1);
		c.prop("table_round", 325.6, up, 254.8, 0.0F, 1);
		c.prop("cups", 325.6, up + 0.76, 254.8, 90.0F, 1);
		c.prop("chair_wood", 325.6, up, 255.8, 180.0F, 2);
		c.prop("chair_wood", 325.6, up, 253.8, 0.0F, 2);
		c.mark("town.harbour.table.seat", 325.6, up, 255.8, 180);
		against(c, "bookcase", 326, up, 256, Direction.WEST, 0.4, 7);
		against(c, "sink", 325, up, 251, Direction.SOUTH, 0.0, 1);
		wall(c, "photos", 321, up + 1.4, 254 - 1, Direction.EAST, 12);
		wall(c, "picture", 324, up + 1.2, 257, Direction.NORTH, 5);
		c.prop("telescope", 326.5, up, 252.4, -80.0F, 0);
		c.prop("toy_boat", 326.4, up + 0.9, 253.6, 20.0F, 2);
		c.prop("rug_big", 323.8, up + 0.01, 254.8, 90.0F, 1);
		Building.lamp(c, "lamp_floor", 322.4, up, 257.2, 0.0F, 1);
		c.mark("town.harbour.room", 324.0, up, 256.0, -90);

		// Outside.
		c.prop("harbour_board", 319.2, Y, 259.2, 20.0F, 0);
		c.prop("sign_board", 324.5, Y + 3.3 - 0.9, 258.5, 0.0F, 1);
		c.prop("bench_iron", 325.3, Y, 258.7, 0.0F, 1);
		c.prop("planter", 319.4, Y, 254.6, 90.0F, 0);
		c.prop("tide_bell_small", 319.4, Y, 257.3, 0.0F, 2);
		c.mark("town.harbour.board", 319.6, Y, 261.0, 180);
		c.mark("town.idle.19", 325.6, Y, 260.2, -90);
	}

	/** They still meet: rods over the edge, a list of who caught what, the biggest fish on the wall. */
	private static void hut(Canvas c) {
		Building.Style s = Building.Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD, 121);
		Building.shell(c, 308, Y, 268, 312, 272, s, 3);
		Building.pent(c, 308, Y + 4, 268, 312, 272, Direction.WEST, s.gable().pitch(0.5).over(1).holes(0.06));
		Building.door(c, Building.Door.PLAIN, 312, Y, 270, Direction.EAST, s, 1);
		Building.window(c, Building.Window.SMALL, 312, Y + 1, 272 - 4 + 1, Direction.EAST, s, 2);
		Building.window(c, Building.Window.SHUTTERED, 310, Y + 1, 268, Direction.NORTH, s, 3);
		c.prop("table_plank", 309.7, Y, 270.5, 90.0F, 0);
		c.prop("cups", 309.7, Y + 0.76, 270.8, 0.0F, 1);
		c.prop("fish_plate", 309.7, Y + 0.76, 270.1, 90.0F, 1);
		c.prop("stool", 310.8, Y, 270.9, 0.0F, 2);
		c.prop("settle", 309.6, Y, 271.6, 180.0F, 1);
		wall(c, "oars", 311, Y, 271, Direction.NORTH, 0);
		wall(c, "photos", 309, Y + 1.5, 269, Direction.EAST, 21);
		wall(c, "notices", 309, Y + 1.4, 271, Direction.EAST, 5);
		wall(c, "shelf_crockery", 309, Y + 1.3, 269, Direction.SOUTH, 2);
		Building.lamp(c, "lantern_hung", 310.5, Y + 2, 270.5, 0.0F, 0);
		c.mark("town.quay.club", 311.2, Y, 269.6, 100);
		c.zone("in.quay.club", 309, Y - 1, 269, 312, Y + 4, 272, true);
		// Before it.
		c.prop("sign_board", 313.5, Y + 2.5, 270.5, -90.0F, 0);
		c.prop("bench_wood", 313.7, Y, 268.8, -90.0F, 1);
		c.prop("barrel_open", 313.6, Y, 272.4, 0.0F, 4);
		c.prop("crab_pots", 310.4, Y, 267.4, 180.0F, 0);
		c.prop("buoys_hung", 308.7, Y + 1.6, 267.5, 180.0F, 1);
		c.prop("broom", 313.5, Y, 271.6, -90.0F, 1);
		c.prop("weather_vane", 308.5, Y + 6.5, 270.5, 0.0F, 1);
		// Three stools at the edge, rods over nothing.
		c.prop("stool", 325.6, Y, 270.6 - 0.4, 0.0F, 0);
		c.prop("bucket", 325.3, Y, 269.5 + 0.1, 0.0F, 0);
	}

	private static void droids(Canvas c) {
		// A yard behind boards: open to the quay.
		Building.fence(c, OsmaraBlocks.DRIFTWOOD, 0.08, 90, new int[] {307, 297}, new int[] {307, 286}, new int[] {317, 286});
		c.fill(308, Y - 1, 287, 316, Y - 1, 296, (x, y, z) -> DockKit.NOISE.fbm(x, z, 5.0, 2) > 0.1 ? OsmaraBlocks.DECK_PLATE.state() : OsmaraBlocks.SHELL_GRIT.state());
		// A lean-to of plates with a bench under it.
		Building.Style s = Building.Style.hull(OsmaraBlocks.HULL_RED, 131);
		c.fill(308, Y, 288, 308, Y + 3, 294, s.wall());
		c.fill(308, Y, 288, 311, Y + 3, 288, s.wall());
		c.fill(308, Y, 294, 311, Y + 3, 294, s.wall());
		Building.pent(c, 308, Y + 4, 288, 312, 294, Direction.WEST, s.gable().tiles(OsmaraBlocks.STEEL).pitch(0.5).over(0).holes(0.1));
		c.fill(312, Y, 288, 312, Y + 3, 288, Blocks.STRIPPED_WARPED_STEM);
		c.fill(312, Y, 294, 312, Y + 3, 294, Blocks.STRIPPED_WARPED_STEM);
		against(c, "droid_bench", 309, Y, 291, Direction.EAST, 0.0, 7);
		against(c, "machine_tall", 309, Y, 289, Direction.EAST, 0.0, 0);
		wall(c, "shelf_tools", 309, Y + 1.5, 293, Direction.EAST, 6);
		c.prop("droid_husk", 310.0, Y, 293.2, 200.0F, 0);
		c.prop("droid_husk", 311.2, Y, 293.4, 170.0F, 2);
		c.prop("droid_parts", 310.6, Y, 289.6, 20.0F, 0);
		Building.lamp(c, "lantern_hung", 310.5, Y + 3, 291.5, 0.0F, 1);
		c.prop("scrap_big", 314.4, Y, 288.8, 30.0F, 9);
		c.prop("scrap_heap", 315.2, Y, 294.8, 0.0F, 11);
		c.prop("droid_husk", 313.6, Y, 290.8, -60.0F, 1);
		c.prop("droid_parts", 313.0, Y, 295.4, -100.0F, 1);
		c.prop("generator", 309.6, Y, 295.8, 180.0F, 3);
		c.prop("sign_hanging", 312.5, Y + 3.0, 295.5, 0.0F, 3 | 3 << 4);
		c.prop("drum", 316.2, Y, 292.8, 0.0F, 1);
		// A row of small caps on a rail: those that were switched off for good.
		c.prop("kelp_pot", 312.8, Y, 287.4, 0.0F, 1);
		c.mark("town.droidyard", 312.6, Y, 292.4, -90);
		c.mark("town.droidyard.bench", 310.2, Y, 291.4, 90);
		c.mark("town.idle.20", 316.4, Y, 290.8, 100);
		c.zone("in.droidyard", 308, Y - 1, 288, 312, Y + 4, 295, true);
	}
}
