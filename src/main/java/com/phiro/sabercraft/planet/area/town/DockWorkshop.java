package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.DockKit.AIR;
import static com.phiro.sabercraft.planet.area.town.DockKit.against;
import static com.phiro.sabercraft.planet.area.town.DockKit.wall;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/**
 * Phase 34: the workshop between dock and quay (x 307..315, z 250..259): below a floor full of other people's broken things and one's own, a gate wide enough for a
 * speeder; above it a loft under the skylights with bed, desk and all the stars, a terrace over the gate.
 */
final class DockWorkshop {
	private static final int Y = 86;
	private static final int UP = 91;

	private DockWorkshop() {
	}

	static void build(Canvas c) {
		Building.Style s = Building.Style.hull(OsmaraBlocks.HULL_TEAL, 81);
		DockKit.level(c, 306, 249, 318, 260, Y - 1, 110, DockKit.PROMENADE, DockKit.STONE);
		Building.shell(c, 307, Y, 250, 315, 259, s, 4);
		int roof = Building.storey(c, 307, UP, 253, 315, 259, s.wall(Canvas.worn(82, 0.1F, OsmaraBlocks.BOATWOOD.full(), OsmaraBlocks.DRIFTWOOD.full())), 3);
		body(c, s, roof);
		ground(c);
		loft(c);
		around(c);
		Building.weather(c, 307, Y, 250, 315, roof, 259, 0.35, 83);
	}

	private static void body(Canvas c, Building.Style s, int roof) {
		// The gate: five wide, its door rolled up under the ceiling.
		c.clear(309, Y, 250, 313, Y + 2, 250);
		c.fill(309, Y + 3, 250, 313, Y + 3, 250, OsmaraBlocks.HULL_YELLOW);
		c.fill(308, Y, 250, 308, Y + 3, 250, OsmaraBlocks.HULL_RUST);
		c.fill(314, Y, 250, 314, Y + 3, 250, OsmaraBlocks.HULL_RUST);
		c.fill(309, Y - 1, 250, 313, Y - 1, 250, OsmaraBlocks.IMP_HAZARD);
		Building.door(c, Building.Door.PLAIN, 315, Y, 256, Direction.EAST, s, 1);
		Building.window(c, Building.Window.WIDE, 315, Y + 1, 252, Direction.EAST, s, 2);
		Building.window(c, Building.Window.SMALL, 307, Y + 2, 252, Direction.WEST, s, 3);
		Building.window(c, Building.Window.SMALL, 312, Y + 2, 259, Direction.SOUTH, s, 4);
		// Above: a door to the terrace, windows to the sea, the quay and the town.
		c.fill(307, UP - 1, 250, 315, UP - 1, 252, DockKit.DECK);
		c.clear(307, UP, 250, 315, UP + 6, 252);
		Building.door(c, Building.Door.PLAIN, 313, UP, 253, Direction.NORTH, s, 5);
		Building.window(c, Building.Window.WIDE, 310, UP + 1, 253, Direction.NORTH, s, 6);
		Building.window(c, Building.Window.SHUTTERED, 315, UP + 1, 256, Direction.EAST, s, 7);
		Building.window(c, Building.Window.WIDE, 312, UP + 1, 259, Direction.SOUTH, s, 8);
		Building.window(c, Building.Window.SMALL, 307, UP + 1, 256, Direction.WEST, s, 9);
		// One slope, rising to the south, glass in it; patched with whatever plates there were.
		Building.pent(c, 307, roof, 253, 315, 259, Direction.SOUTH, s.gable().tiles(OsmaraBlocks.ROOF_SEA).pitch(0.5).over(1).holes(0.0));

		for (int x = 309; x <= 312; x++) {
			for (int z = 255; z <= 257; z++) {
				for (int y = roof; y <= roof + 5; y++) {
					if (!c.isAir(x, y, z)) {
						c.set(x, y, z, Blocks.GLASS);
					}
				}

				c.set(x, roof - 1, z, AIR);
			}
		}

		c.fill(307, UP, 250, 307, UP, 252, OsmaraBlocks.HULL_TEAL);
		DockKit.rail(c, "railing", 308, 250.1, 316, 250.1, UP, 3, 85);
		DockKit.rail(c, "railing", 315.9, 250, 315.9, 253, UP, 3, 86);
		// The hoist over the gate.
		c.fill(311, UP + 3, 250, 311, UP + 3, 252, Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), Direction.Axis.Z));
		c.set(311, UP + 3, 249, Blocks.STRIPPED_WARPED_STEM.defaultBlockState());
		c.set(311, UP + 2, 252, OsmaraBlocks.STEEL.stairs(Direction.SOUTH, true));
		c.prop("chain_hung", 311.5, UP + 2, 249.5, 90.0F, 5);
	}

	private static void ground(Canvas c) {
		// Up to the loft along the south wall.
		DockKit.flight(c, 313, Y, 258, Direction.WEST, 5, 1, OsmaraBlocks.STEEL, null);
		c.clear(309, UP - 1, 258, 312, UP - 1, 258);
		// The bench in the west: the heart of it all.
		against(c, "workbench", 308, Y, 255, Direction.EAST, 0.4, 0);
		wall(c, "tool_rack", 308, Y + 1.4, 254, Direction.EAST, 3);
		wall(c, "shelf_tools", 308, Y + 1.5, 256, Direction.EAST, 2);
		wall(c, "drawings", 308, Y + 2.4, 254, Direction.EAST, 9);
		Building.lamp(c, "lamp_cage", 308.5, Y + 2.5, 255.5, -90.0F, 1);
		c.prop("stool", 309.8, Y, 255.9, 0.0F, 2);
		c.prop("kettle", 308.5, Y + 0.92, 256.2, 60.0F, 0);
		c.prop("cups", 308.4, Y + 0.92, 254.2, 0.0F, 1);
		against(c, "droid_bench", 308, Y, 252, Direction.EAST, 0.4, 4);
		Building.light(c, 309, Y + 1, 252, 9);
		c.prop("droid_husk", 308.9, Y, 251.0 + 0.4, -40.0F, 1);
		// Everything that waits to be mended.
		against(c, "machine_tall", 314, Y, 251, Direction.WEST, 0.0, 1);
		c.prop("jack_stand", 312.9, Y, 252.2, 80.0F, 1);
		c.prop("droid_parts", 314.4, Y, 254.6, 90.0F, 2);
		c.prop("engine_nacelle", 312.2, Y, 257.2, 90.0F, 1);
		c.prop("scrap_heap", 309.2, Y, 257.6, 30.0F, 7);
		c.prop("crate_open", 310.6, Y, 257.4, 10.0F, 5);
		c.prop("canisters", 314.4, Y, 253.4, 85.0F, 1);
		c.prop("gas_bottles", 310.4, Y, 251.3 + 0.3, 0.0F, 1);
		c.prop("propeller", 314.3, Y, 257.6, -100.0F, 2);
		c.prop("oars", 314.5, Y, 252.5, 90.0F, 0);
		c.prop("poster", 314.5, Y + 1.3, 254.3, 90.0F, 6);
		c.prop("chain_hung", 311.5, Y + 3, 255.0, 0.0F, 7);
		Building.lamp(c, "lantern_hung", 310.5, Y + 3, 253.5, 0.0F, 1);
		Building.lamp(c, "lamp_oil_hung", 313.5, Y + 3, 256.5, 0.0F, 0);
		c.mark("town.workshop", 311.6, Y, 255.4, 180);
		c.mark("town.workshop.bench", 309.9, Y, 254.8, 90);
		c.mark("town.workshop.speeder", 311.5, Y, 252.6, 180);
		c.mark("town.workshop.door", 317.0, Y, 256.5, 90);
		c.mark("town.workshop.gate", 311.5, Y, 248.6, 0);
		c.zone("in.workshop", 308, Y - 1, 251, 315, UP + 6, 259, true);
	}

	private static void loft(Canvas c) {
		int y = UP;
		// The bed under the eastern window, the whole wall by it full of things from the sky.
		c.prop("bed_wood", 314.3, y, 255.2, 0.0F, 1);
		c.mark("town.workshop.bed", 314.3, y, 255.2, 0);
		wall(c, "poster", 314, y + 1.3, 254, Direction.SOUTH, 1);
		wall(c, "poster", 312, y + 1.2, 254, Direction.SOUTH, 7);
		c.prop("toy_boat", 314.6, y + 2.5, 257.0, 40.0F, 1);
		c.prop("kite", 313.5, y + 2.0, 257.6, 150.0F, 2);
		against(c, "desk_papers", 311, y, 254, Direction.SOUTH, 0.0, 1);
		c.prop("chair_wood", 310.9, y, 255.5, 180.0F, 1);
		Building.lamp(c, "lamp_table", 310.9, y + 0.78, 254.4, 0.0F, 1);
		c.prop("radio", 311.8, y + 0.78, 254.3, 10.0F, 1);
		against(c, "bookcase", 308, y, 254, Direction.EAST, 0.0, 6);
		wall(c, "map_wall", 308, y + 1.0, 257, Direction.EAST, 2);
		wall(c, "photos", 309, y + 1.6, 254, Direction.SOUTH, 4);
		against(c, "chest_drawers", 314, y, 258, Direction.WEST, 0.0, 8);
		c.prop("cushions", 309.1, y, 256.6, 0.0F, 1);
		c.prop("rug_round", 311.4, y + 0.01, 256.2, 0.0F, 1);
		c.prop("books_stack", 313.4, y, 254.5, 30.0F, 2);
		c.prop("basket", 312.9, y, 257.4, 0.0F, 0);
		c.prop("kelp_pot", 308.5, y, 255.5, 0.0F, 1);
		Building.railing(c, OsmaraBlocks.BOATWOOD.fence.defaultBlockState(), 0.0, new int[] {309, y, 257}, new int[] {312, y, 257});
		Building.lamp(c, "lantern_hung", 312.5, y + 3, 256.5, 0.0F, 2);
		c.mark("town.workshop.loft", 310.4, y, 256.4, 180);
		// The terrace: a deck chair, a glass, washing, a grave of a droid turned into a flower pot.
		c.prop("chair_arm", 309.2, y, 251.4, 160.0F, 2);
		c.prop("telescope", 310.2, y, 251.0, -130.0F, 1);
		c.prop("planter", 314.2, y, 250.6, 180.0F, 1);
		c.prop("kelp_pot", 315.2, y, 252.2, 0.0F, 0);
		c.prop("airer", 312.4, y, 251.3, 20.0F, 6);
		c.mark("town.workshop.terrace", 313.4, y, 251.6, 180);
		Building.light(c, 313, y + 2, 252, 6);
	}

	private static void around(Canvas c) {
		c.prop("sign_board", 311.5, Y + 4.1, 249.5, 180.0F, 7);
		c.prop("scrap_heap", 306.6, Y, 249.0, 10.0F, 3);
		c.prop("drum", 314.6, Y, 249.3, 0.0F, 0);
		c.prop("barrel_open", 315.5, Y, 249.2, 0.0F, 0);
		c.prop("ladder_leaning", 316.5, Y, 253.6, -90.0F, 1);
		c.prop("engine_nacelle", 317.0, Y, 251.4, 4.0F, 0);
		c.prop("crate_open", 316.6, Y, 258.6, 100.0F, 2);
		c.prop("sign_hanging", 316.5, Y + 3.2, 258.5, -90.0F, 7 | 2 << 4);
		c.prop("awning_3", 311.5, Y + 3.0, 260.5, 0.0F, 4);
		c.prop("bench_wood", 311.4, Y, 260.6, 0.0F, 1);
		c.prop("planter", 313.6, Y, 260.4, 0.0F, 0);
		c.prop("pipe_up_4", 306.5, Y, 256.5, 90.0F, 4);
		c.prop("air_unit", 306.4, Y, 254.0, 90.0F, 1);
		c.prop("antenna", 314.0, 97, 258.5, 0.0F, 0);
		c.prop("dish", 308.4, 97, 257.4, -40.0F, 2);
		c.mark("town.idle.15", 317.4, Y, 248.0, 100);
	}
}
