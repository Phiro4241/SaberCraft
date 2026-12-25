package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.TownKit.G;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Door;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;

/** Phase 34: the houses on the slope in the west: the retired captain's, which is still a ship, and the potter's, dug into the clay. */
final class HousesWest {
	private static final Direction N = Direction.NORTH;
	private static final Direction E = Direction.EAST;
	private static final Direction S = Direction.SOUTH;
	private static final Direction W = Direction.WEST;

	private HousesWest() {
	}

	static void build(Canvas c) {
		captain(c);
		potter(c);
	}

	/** His last ship, keel up, on a stone foot; the wheelhouse on top looks over the roofs to where the sea was. x 243-252, z 244-253. */
	private static void captain(Canvas c) {
		int y = TownGround.UPPER;
		Style s = Style.boards(OsmaraBlocks.BOATWOOD, OsmaraBlocks.ROOF_SEA, 271).foot(TownGround.OLD_WALLS);
		TownKit.open(c, 243, y, 244, 252, 253);
		int top = Building.shell(c, 243, y, 244, 252, 253, s, 3);
		Building.hullRoof(c, 243, top, 244, 252, 253, Direction.Axis.X, 6, 3, Canvas.worn(272, 0.16F, OsmaraBlocks.HULL_TEAL, OsmaraBlocks.HULL_RUST, OsmaraBlocks.HULL_WHITE), OsmaraBlocks.STEEL, TownKit.TAR_BEAM);
		Building.door(c, Door.HOOD, 245, y, 244, N, s, 1);
		Building.window(c, Window.SHUTTERED, 248, y + 1, 244, N, s, 2);
		Building.window(c, Window.PORTHOLE, 251, y + 1, 244, N, s, 3);
		Building.window(c, Window.BAY, 252, y + 1, 249, E, s, 4);
		Building.window(c, Window.PORTHOLE, 246, y + 1, 253, S, s, 5);
		Building.window(c, Window.PORTHOLE, 250, y + 1, 253, S, s, 6);
		// The wheelhouse on the keel.
		int w = top + 6;
		Style bridge = Style.hull(OsmaraBlocks.HULL_WHITE, 273).floor(Canvas.mix(274, OsmaraBlocks.DRIFTWOOD));
		int t = Building.storey(c, 244, w, 246, 248, 251, bridge, 3);
		c.fill(248, w + 1, 247, 248, w + 1, 250, net.minecraft.world.level.block.Blocks.GLASS_PANE);
		c.fill(245, w + 1, 246, 247, w + 1, 246, net.minecraft.world.level.block.Blocks.GLASS_PANE);
		c.fill(245, w + 1, 251, 247, w + 1, 251, net.minecraft.world.level.block.Blocks.GLASS_PANE);
		c.fill(243, t, 245, 249, t, 252, OsmaraBlocks.STEEL.slab());
		c.prop("antenna", 245.5, t + 0.5, 248.5, 0, 1);
		c.prop("weather_vane", 247.5, t + 0.5, 250.5, 0, 0);
		c.prop("flag_pole", 252.5, y + 5, 254.4 - 0.9, 0, 1);

		// One room, everything in its place as aboard.
		c.prop("bed_box", 249.8, y, 252.28, 180, 0);
		TownKit.mark(c, "house2.bed", 249.6, y + 0.65, 252.4, -90);
		c.prop("ship_wheel", 251.1, y, 249.5, -90, 0);
		c.prop("telescope", 251.4, y, 247.8, -70, 0);
		TownKit.mark(c, "house2.wheel", 249.9, y, 249.5, -90);
		TownKit.against(c, "stove_iron", 244, y, 250, E, 0, 0);
		c.prop("counter_1", 244.5, y, 251.8, -90, 0);
		TownKit.against(c, "desk_papers", 249, y, 245, S, 0.2, 1);
		TownKit.wall(c, "map_wall", 249, y + 1.2, 245, S, 2);
		c.prop("table_plank", 247.4, y, 249.0, 90, 1);
		c.prop("ship_model", 247.4, y + 0.77, 249.3, 90, 0);
		c.prop("cups", 247.3, y + 0.77, 248.3, 0, 2);
		TownKit.seat(c, "chair_wood", 246.3, y, 248.8, -90, 2, "house2.table.seat");
		c.prop("chair_wood", 248.5, y, 248.9, 90, 2);
		c.prop("chair_arm", 245.4, y, 246.8, -60, 0);
		TownKit.mark(c, "house2.chair.seat", 245.4, y, 246.8, -60);
		TownKit.wall(c, "lifebuoy", 244, y + 1.4, 247, E, 0);
		TownKit.wall(c, "clock_wall", 244, y + 1.8, 248, E, 1);
		TownKit.wall(c, "photos", 247, y + 1.2, 245, S, 2);
		c.prop("rug_big", 248.0, y, 248.8, 90, 0);
		TownKit.wall(c, "coat_rack", 244, y, 245, E, 6);
		TownKit.against(c, "chest", 246, y, 252, N, 0, 2);
		Building.lamp(c, "lamp_oil_hung", 247.5, y + 2, 249.5, 0, 1);
		Building.lamp(c, "lantern_hung", 250.5, y + 2, 246.5, 0, 0);
		Building.light(c, 245, y + 2, 251, 12);

		// Between the hull's ribs above: hammocks for a crew that does not come.
		Building.ladder(c, 244, y, 252, E, top - 1);
		c.set(244, top - 1, 252, Canvas.facing(net.minecraft.world.level.block.Blocks.LADDER, E));
		c.prop("bedroll", 246.5, top, 251.6, 90, 1);
		TownKit.mark(c, "house2.hammock.bed", 246.8, top + 0.75, 247.6, -90);
		c.prop("hammock", 246.8, top, 247.6, 0, 1);
		c.set(245, top, 247, OsmaraBlocks.DRIFTWOOD.fence);
		c.set(245, top + 1, 247, OsmaraBlocks.DRIFTWOOD.fence);
		c.set(248, top, 247, OsmaraBlocks.DRIFTWOOD.fence);
		c.set(248, top + 1, 247, OsmaraBlocks.DRIFTWOOD.fence);
		c.prop("chest", 250.4, top, 248.8, 90, 1);
		c.prop("figurehead", 251.4, top + 0.6, 249.6, 90, 0);
		c.prop("oars", 249.4, top, 250.8, 180, 0);
		Building.lamp(c, "lantern", 250.4, top, 250.4, 0, 0);
		Building.light(c, 249, top + 2, 248, 13);
		Building.light(c, 245, top + 2, 250, 12);
		Building.ladder(c, 246, top, 248 + 1, W, w - 1);
		c.fill(247, top, 249, 247, w - 1, 249, TownKit.BEAM);
		c.set(246, w - 1, 249, Canvas.facing(net.minecraft.world.level.block.Blocks.LADDER, W));
		c.prop("console", 247.3, w, 248.6, -90, 2);
		TownKit.seat(c, "chair_wood", 246.2, w, 247.6, -90, 2, "house2.bridge.seat");
		Building.lamp(c, "lantern_hung", 245.5, w + 2, 247.5, 0, 0);
		TownKit.mark(c, "house2.bridge", 246.0, w, 250.4, -90);
		TownKit.house(c, 2, 245.5, y, 242.6, 180, 246.4, y, 246.0, -40);
		c.zone("in.house2", 244, y, 245, 252, w + 3, 253, true);
		// Before the bay: a strip of garden on the wall.
		c.prop("anchor", 244.0, y, 243.5, 180, 0);
		c.prop("planter", 248.0, y, 243.4, 180, 2);
	}

	/** The potter: half of the house is hill. In the yard the kiln, before it what did not break. x 246-255, z 262-271; yard x 256-260. */
	private static void potter(Canvas c) {
		int y = G + 3;
		Style s = Style.plaster(OsmaraBlocks.PLASTER_ROSE, OsmaraBlocks.ROOF_CLAY, 281).wall(Canvas.worn(281, 0.08F, OsmaraBlocks.PLASTER_ROSE, OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.MASONRY)).floor(Canvas.mix(282, OsmaraBlocks.TILES_FLOOR));
		TownKit.open(c, 246, y, 262, 260, 272);
		int top = Building.shell(c, 246, y, 262, 255, 271, s, 3);
		// Half a second storey: a room under a pent roof, the other half a terrace with pots drying.
		Building.terrace(c, 246, top, 262, 255, 271, Canvas.worn(283, 0.3F, OsmaraBlocks.TILES_FLOOR, OsmaraBlocks.QUAY_BLOCK), OsmaraBlocks.MASONRY, 1);
		int upper = Building.storey(c, 246, top, 266, 252, 271, s.floor(Canvas.mix(284, OsmaraBlocks.DRIFTWOOD)), 3);
		Building.pent(c, 246, upper, 266, 252, 271, W, s.gable().over(1).pitch(0.5));
		Building.door(c, Door.ARCH, 254, y, 262, N, s, 1);
		Building.window(c, Window.BAY_SMALL, 250, y + 1, 262, N, s, 2);
		Building.window(c, Window.SHUTTERED, 255, y + 1, 265, E, s, 3);
		Building.door(c, Door.PLAIN, 255, y, 269, E, s, 4);
		Building.window(c, Window.SHUTTERED, 252, top + 1, 268, E, s, 5);
		Building.door(c, Door.PLAIN, 249, top, 266, N, s, 6);
		Building.window(c, Window.SMALL, 249, top + 1, 271, S, s, 7);
		Building.window(c, Window.SMALL, 251, y + 1, 271, S, s, 8);

		// The workshop and what is sold.
		TownKit.wall(c, "pot_shelf", 254, y + 0.6, 266, W, 0);
		TownKit.wall(c, "pot_shelf", 247, y + 0.6, 264, E, 1);
		TownKit.wall(c, "pot_shelf", 247, y + 1.9, 264, E, 2);
		c.prop("potter_wheel", 250.6, y, 264.4, 20, 0);
		TownKit.seat(c, "stool", 250.6, y, 265.5, 180, 0, "house8.wheel.seat");
		c.prop("bucket", 251.8, y, 264.8, 0, 0);
		c.prop("sacks", 248.0, y, 266.6, 80, 1);
		c.prop("pots", 252.6, y, 263.6, 10, 2);
		c.prop("table_plank", 250.0, y, 268.9, 0, 0);
		c.prop("meal", 249.6, y + 0.77, 269.2, 0, 1);
		c.prop("cups", 250.4, y + 0.77, 268.8, 0, 0);
		TownKit.seat(c, "bench_wood", 250.0, y, 270.1, 180, 1, "house8.table.seat");
		TownKit.against(c, "stove_tiled", 247, y, 269, E, 0, 0);
		c.prop("counter_1", 253.5, y, 270.5, 180, 1);
		TownKit.wall(c, "shelf_crockery", 252, y + 1.2, 270, N, 1);
		c.prop("rug_round", 252.4, y, 267.4, 0, 1);
		Building.lamp(c, "lantern_hung", 251.5, y + 2, 265.5, 0, 1);
		Building.lamp(c, "lamp_oil_hung", 250.5, y + 2, 268.5, 0, 1);
		// Up a ladder: bed, clay figures of everybody who ever bought a cup.
		Building.ladder(c, 247, y, 270, N, top - 1);
		c.set(247, top - 1, 270, Canvas.facing(net.minecraft.world.level.block.Blocks.LADDER, N));
		TownKit.bed(c, "bed_wood", 251, top, 270, E, 0, "house8.bed");
		TownKit.wall(c, "pot_shelf", 248, top + 0.7, 267 + 0, S, 3);
		TownKit.against(c, "chest_drawers", 247, top, 268, E, 0, 3);
		TownKit.wall(c, "mirror", 250, top + 1.1, 270, N, 0);
		c.prop("rug_long", 249.6, top, 268.6, 0, 0);
		c.prop("lute", 250.6, top, 267.5, 20, 0);
		Building.lamp(c, "lantern_hung", 249.5, top + 2, 268.5, 0, 2);
		// The terrace: rows of pots in the wind.
		c.prop("pots", 253.4, top, 264.4, 30, 0);
		c.prop("pots", 254.2, top, 267.4, 90, 4);
		c.prop("pots", 247.6, top, 263.8, 0, 3);
		c.prop("airer", 251.6, top, 264.4, 20, 5);
		TownKit.mark(c, "house8.terrace", 250.2, top, 264.6, -120);

		// The yard with the kiln, a step lower.
		int q = y - 1;

		for (int x = 256; x <= 260; x++) {
			for (int z = 262; z <= 272; z++) {
				TownKit.ground(c, x, q, z, (x + z) % 3 == 0 ? OsmaraBlocks.DRIED_MUD.state() : OsmaraBlocks.SHELL_GRIT.state());
			}
		}

		c.fill(256, q, 272, 260, q, 272, OsmaraBlocks.MASONRY.wall);
		c.fill(258, q, 262, 260, q, 262, OsmaraBlocks.MASONRY.wall);
		c.set(256, q, 269, OsmaraBlocks.MASONRY.stairs(W));
		c.prop("kiln", 258.6, q, 268.6, 90, 0);
		Building.light(c, 256.8, q + 1, 268.6, 11);
		// A canopy of planks for the wood.
		for (int z = 264; z <= 266; z++) {
			c.fill(258, q + 2, z, 260, q + 2, z, z == 265 ? OsmaraBlocks.DRIFTWOOD.topSlab() : OsmaraBlocks.BOATWOOD.topSlab());
		}

		c.fill(258, q, 264, 258, q + 1, 264, OsmaraBlocks.DRIFTWOOD.fence);
		c.fill(258, q, 266, 258, q + 1, 266, OsmaraBlocks.DRIFTWOOD.fence);
		c.prop("driftwood", 259.6, q, 265.4, 0, 1);
		c.prop("crate_open", 257.0, q, 271.2, 10, 3);
		c.prop("pots", 257.2, q, 263.6, -20, 1);
		c.prop("pots", 260.1, q, 271.2, 90, 2);
		c.prop("barrel_open", 256.6, q, 265.4, 0, 0);
		TownKit.mark(c, "house8.kiln", 256.9, q, 267.4, -40);
		TownKit.house(c, 8, 254.5, y, 260.5, 180, 253.0, y, 265.0, 90);
		c.zone("in.house8", 247, y, 263, 255, top - 1, 271, true);
		c.zone("in.house8", 247, top, 267, 252, upper, 271, true);
	}
}
