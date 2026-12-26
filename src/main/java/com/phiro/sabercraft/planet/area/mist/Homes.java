package com.phiro.sabercraft.planet.area.mist;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Door;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the fishers' houses, no two alike: a boat turned over on four walls, a house with a net loft for a family of six, a house
 * two brothers cut in half with paint, a hall round a boat that will never fit through the door, a barrel full of bottled nights, an
 * empty one.
 */
final class Homes {
	private Homes() {
	}

	/** The old fisherman's, under the turned hull of his first boat. Feet 77. */
	static void bo(Canvas c) {
		int y = 77;
		Style s = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_SEA, 201).wall(MistKit.patched(201, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.HULL_WHITE, 0.10F))
				.floor(MistKit.planks(202, true, 0.25F));
		int top = Building.storey(c, 552, y, 424, 561, 433, s, 3);
		Building.hullRoof(c, 552, top, 424, 561, 433, Direction.Axis.X, 5, 3, Canvas.worn(203, 0.2F, OsmaraBlocks.BOATWOOD.full(), OsmaraBlocks.DRIFTWOOD.full(), OsmaraBlocks.HULL_TEAL),
				OsmaraBlocks.BOATWOOD, MistKit.TAR);
		// The room is open up to the ribs; over the eastern half a loft.
		c.clear(553, top - 1, 425, 556, top - 1, 432);
		c.fill(553, top - 1, 428, 556, top - 1, 428, Building.axis(MistKit.BEAM, Direction.Axis.X));
		c.fill(557, top - 1, 425, 557, top - 1, 432, Building.axis(MistKit.BEAM, Direction.Axis.Z));
		Building.door(c, Door.PLAIN, 552, y, 428, Direction.WEST, s, 1);
		Building.window(c, Window.SHUTTERED, 552, y + 1, 431, Direction.WEST, s, 2);
		Building.window(c, Window.WIDE, 558, y + 1, 433, Direction.SOUTH, s, 3);
		Building.window(c, Window.SHUTTERED, 554, y + 1, 424, Direction.NORTH, s, 4);
		Building.window(c, Window.ROUND, 561, y, 428, Direction.EAST, s, 5);

		MistKit.against(c, "stove_iron", 557, y, 425, Direction.SOUTH, 0);
		c.prop("counter_1", 558.5, y, 425.5, 0, 2);
		c.prop("sink", 559.5, y, 425.5, 0, 0);
		c.prop("shelf_jars", 559.2, y + 1.5, 425.5, 0, 3);
		c.prop("pots_hung", 558.0, y + 1.3, 425.5, 0, 2);
		c.prop("kettle", 556.8, y + 0.87, 425.5, 30, 2);
		c.prop("table_plank", 556.3, y, 428.6, 90, 1);
		MistKit.seat(c, "chair_wood", 556.2, y, 427.2, 0, 2, "bo.table.seat");
		// (Laid for two; the other cup has been empty for a long time.)
		c.prop("chair_wood", 556.3, y, 430.0, 180, 1);
		c.prop("cups", 556.2, y + 0.76, 428.1, 0, 1);
		c.prop("cups", 556.4, y + 0.76, 429.1, 40, 0);
		c.prop("plates", 556.5, y + 0.76, 428.6, 0, 0);
		c.prop("candles", 556.0, y + 0.76, 428.7, 0, 1);
		c.prop("bed_box", 554.7, y, 432.2, 180, 5);
		c.mark("mist.bo.bed", 554.6, y + 0.65, 432.1, 90);
		c.prop("chest", 557.4, y, 432.3, 180, 2);
		c.prop("oars", 560.4, y, 432.5, 180, 1);
		c.prop("accordion", 557.4, y + 0.88, 432.3, 170, 1);
		MistKit.against(c, "chest_drawers", 560, y, 430, Direction.WEST, 2);
		c.prop("ship_model", 560.3, y + 0.97, 430.5, 90, 1);
		c.prop("photos", 560.5, y + 1.7, 426.4, 90, 2);
		MistKit.against(c, "chair_arm", 560, y, 428, Direction.WEST, 1);
		c.mark("mist.bo.chair.seat", 559.9, y, 428.5, 90);
		c.prop("rug_big", 557.5, y, 429.0, 90, 1);
		c.prop("map_wall", 553.5, y + 1.0, 426.6, -90, 1);
		c.prop("coat_rack", 553.5, y, 429.9, -90, 5);
		c.prop("oq_boots", 553.4, y, 430.2, -90, 2);
		c.prop("clock_wall", 559.7, y + 2.0, 432.5, 180, 0);
		c.prop("lifebuoy", 556.4, y + 1.8, 432.5, 180, 1);
		Building.lamp(c, "lamp_oil_hung", 555.5, y + 2.4, 428.5, 0, 1);
		c.prop("basket", 559.6, y, 426.8, 0, 1);

		// The loft: what a life leaves over.
		MistKit.climb(c, "ladder_wood_2", 557, y, 432, Direction.NORTH, top - 1);
		c.prop("net_heap", 559.4, top, 426.9, 20, 0);
		c.prop("buoys_hung", 560.5, top + 0.8, 429.5, 90, 1);
		c.prop("books_stack", 560.1, top, 430.4, 40, 2);
		c.prop("toy_boat", 558.4, top, 430.8, 70, 3);
		c.prop("crab_pots", 559.7, top, 431.2, 180, 0);
		c.prop("lantern_off", 558.0, top, 427.9, 0, 1);

		// The veranda: his bench, his pipe, the big one's hook.
		c.prop("settle", 551.4, y, 430.6, 90, 3);
		c.mark("mist.bo.seat", 551.3, y, 430.6, 90);
		c.prop("table_side", 551.4, y, 432.1, 90, 2);
		c.prop("cups", 551.4, y + 0.6, 432.1, 20, 2);
		c.prop("barrel_open", 551.4, y, 425.6, 0, 0);
		c.prop("crab_pots", 548.6, y, 432.4, 0, 2);
		c.prop("rope_coil", 549.8, y, 425.0, 0, 2);
		c.prop("net_hung", 551.5, y + 1.6, 426.2, 90, 1);
		c.prop("shell_chime", 551.4, y + 3.2, 428.6, 90, 2);
		MistKit.lamp(c, "wall", 551.5, y + 1.6, 427.5, 90, MistKit.AMBER);
		c.mark("mist.bo.door", 551.0, y, 428.5, 90);
		c.mark("mist.bo.in", 554.0, y, 427.6, -60);
		c.zone("in.mist.bo", 552, y - 1, 424, 562, top + 5, 434, true);
	}

	/** The net makers', six people under one roof; the upper storey juts out over the fog. Feet 76. */
	static void nettie(Canvas c) {
		int y = 76;
		Style s = Style.boards(OsmaraBlocks.BOATWOOD, OsmaraBlocks.ROOF_CLAY, 211).wall(MistKit.patched(211, OsmaraBlocks.BOATWOOD, OsmaraBlocks.HULL_RED, 0.14F))
				.floor(MistKit.planks(212, false, 0.1F));
		Style up = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_CLAY, 213).wall(MistKit.patched(213, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.HULL_WHITE, 0.12F))
				.floor(MistKit.planks(214, true, 0.1F));
		int first = Building.storey(c, 505, y, 380, 514, 389, s, 3);
		int top = Building.storey(c, 503, first, 379, 513, 387, up, 3);
		Building.brackets(c, 504, first - 1, 380, 504, 386, Direction.WEST, OsmaraBlocks.DRIFTWOOD);
		Building.gable(c, 503, top, 379, 513, 387, Direction.Axis.X, up.gable().over(1).holes(0.05));
		MistKit.motley(c, 501, top, 377, 515, top + 8, 389, OsmaraBlocks.ROOF_CLAY, 0.16F, 215, OsmaraBlocks.BOATWOOD, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.STEEL);
		Building.pent(c, 505, first, 388, 514, 390, Direction.NORTH, s.gable().over(1).pitch(0.5));
		Building.door(c, Door.PLAIN, 509, y, 389, Direction.SOUTH, s, 1);
		Building.window(c, Window.WIDE, 512, y + 1, 389, Direction.SOUTH, s, 2);
		Building.window(c, Window.SHUTTERED, 506, y + 1, 389, Direction.SOUTH, s, 3);
		Building.window(c, Window.SHUTTERED, 514, y + 1, 384, Direction.EAST, s, 4);
		Building.window(c, Window.SMALL, 505, y + 1, 383, Direction.WEST, s, 5);
		Building.window(c, Window.WIDE, 503, first + 1, 383, Direction.WEST, up, 6);
		Building.window(c, Window.SHUTTERED, 507, first + 1, 379, Direction.NORTH, up, 7);
		Building.window(c, Window.SHUTTERED, 511, first + 1, 387, Direction.SOUTH, up, 8);
		Building.window(c, Window.SHUTTERED, 513, first + 1, 383, Direction.EAST, up, 9);
		Building.chimney(c, 512, top, 381, 4, s, 3);

		// Stairs along the north wall.
		MistKit.flight(c, OsmaraBlocks.DRIFTWOOD, 510, y, 381, Direction.WEST, 4, 1);
		c.clear(506, first - 1, 381, 509, first - 1, 381);
		c.set(506, first - 1, 381, OsmaraBlocks.DRIFTWOOD.full());

		MistKit.against(c, "stove_tiled", 512, y, 381, Direction.SOUTH, 1);
		c.prop("counter_2", 513.5, y, 383.0, 90, 1);
		c.prop("table_long", 509.0, y, 385.6, 0, 3);
		MistKit.seat(c, "bench_wood", 508.8, y, 384.7, 0, 0, "house1.table.seat");
		c.prop("bench_wood", 509.2, y, 386.6, 180, 1);
		c.prop("soup_pot", 509.0, y + 0.76, 385.6, 0, 1);

		for (int i = 0; i < 3; i++) {
			c.prop("meal", 508.2 + i * 0.8, y + 0.76, 385.9, 180, i);
		}

		c.prop("bread", 509.9, y + 0.76, 385.4, 20, 1);
		MistKit.against(c, "net_table", 506, y, 385, Direction.EAST, 0);
		c.prop("stool", 507.3, y, 385.4, 90, 2);
		c.prop("net_heap", 506.6, y, 387.6, 60, 2);
		c.prop("coat_rack", 510.8, y, 388.5, 180, 9);
		c.prop("oq_boots", 511.2, y, 388.4, 180, 5);
		c.prop("drawings", 513.5, y + 1.3, 386.6, 90, 4);
		Building.lamp(c, "lamp_oil_hung", 509.0, y + 2.0, 385.5, 0, 0);
		c.prop("shelf_jars", 513.5, y + 1.5, 383.0, 90, 5);
		c.prop("pots_hung", 511.6, y + 2.0, 381.5, 0, 4);
		c.prop("basket", 513.0, y, 385.0, 0, 3);
		c.prop("rug_long", 508.2, y, 383.4, 90, 2);
		c.prop("net_hung", 506.5, y + 1.7, 383.4, -90, 2);
		c.prop("wash_tub", 506.8, y, 382.6, 0, 1);
		c.prop("clock_wall", 508.6, y + 2.1, 388.5, 180, 2);
		c.prop("mist_floats", 511.5, y + 2.0, 387.2, 0, 4);
		c.prop("shelf_books", 506.5, y + 1.5, 386.6, -90, 3);
		c.prop("toy_boat", 507.6, y, 384.2, 60, 1);

		MistKit.bed(c, "bed_wood", 504, first, 385, Direction.WEST, 11, "house1.bed");
		c.prop("bed_bunk", 511.6, first, 381.1, 0, 3);
		c.prop("bed_child", 508.9, first, 386.2, 90, 4);
		c.prop("cradle", 505.0, first, 383.4, 30, 2);
		MistKit.against(c, "wardrobe", 506, first, 386, Direction.NORTH, 2);
		c.prop("rug_round", 508.4, first, 383.8, 0, 1);
		c.prop("toy_blocks", 508.0, first, 383.4, 10, 1);
		c.prop("doll", 509.2, first, 384.3, 200, 6);
		c.prop("hammock", 509.6, first, 385.4, 0, 2);
		c.prop("curtain", 504.5, first + 1.0, 383.0, -90, 3);
		c.prop("kite", 510.6, first + 1.7, 386.5, 180, 1);
		c.prop("drawings", 504.5, first + 1.1, 381.4, -90, 6);
		c.prop("photos", 505.0, first + 1.5, 380.5, 0, 3);
		c.prop("chest", 512.0, first, 384.0, 90, 0);
		c.prop("basket", 512.2, first, 385.8, 0, 2);
		c.prop("shelf_books", 512.5, first + 1.5, 381.9, 90, 4);
		c.prop("oq_boots", 507.4, first, 386.3, 180, 3);
		Building.lamp(c, "lantern_hung", 508.5, first + 2.0, 382.5, 0, 2);
		MistKit.lamp(c, "wall", 508.0, y + 1.6, 390.5, 0, MistKit.RED);
		c.mark("mist.house1.door", 509.5, y, 391.0, 0);
		c.mark("mist.house1.in", 509.5, y, 387.7, 180);
		c.zone("in.mist.house1", 505, y - 1, 380, 515, first, 390, true);
		c.zone("in.mist.house1", 503, first - 1, 379, 515, top + 4, 390, true);
	}

	/** Two brothers, two doors, two stoves, one line of paint down the middle. Feet 78. */
	static void brothers(Canvas c) {
		int y = 78;
		Style red = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_CLAY, 221).wall(MistKit.patched(221, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.HULL_RED, 0.42F));
		Style blue = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_SEA, 222).wall(MistKit.patched(222, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.HULL_TEAL, 0.42F));
		Style s = red.wall((x, yy, z) -> (x < 547 ? red : blue).wall().at(x, yy, z)).floor((x, yy, z) -> x == 546 ? OsmaraBlocks.HULL_WHITE.state()
				: MistKit.planks(x < 547 ? 223 : 224, false, x < 547 ? 0.05F : 0.6F).at(x, yy, z));
		int top = Building.storey(c, 541, y, 369, 552, 379, s, 3);
		Building.gable(c, 541, top, 369, 546, 379, Direction.Axis.Z, red.gable().over(1).holes(0.05));
		Building.gable(c, 547, top, 369, 552, 379, Direction.Axis.Z, blue.gable().over(1).holes(0.03));
		Building.door(c, Door.PLAIN, 543, y, 379, Direction.SOUTH, red, 1);
		Building.door(c, Door.PLAIN, 550, y, 379, Direction.SOUTH, blue, 2);
		Building.window(c, Window.SMALL, 545, y + 1, 379, Direction.SOUTH, red, 3);
		Building.window(c, Window.SMALL, 548, y + 1, 379, Direction.SOUTH, blue, 3);
		Building.window(c, Window.WIDE, 541, y + 1, 373, Direction.WEST, red, 4);
		Building.window(c, Window.WIDE, 552, y + 1, 375, Direction.EAST, blue, 5);
		Building.window(c, Window.SHUTTERED, 543, y + 1, 369, Direction.NORTH, red, 6);
		Building.window(c, Window.SHUTTERED, 550, y + 1, 369, Direction.NORTH, blue, 7);

		// Everything twice; the line goes under the table too.
		MistKit.against(c, "stove_iron", 545, y, 370, Direction.SOUTH, 1);
		MistKit.against(c, "stove_iron", 548, y, 370, Direction.SOUTH, 2);
		c.prop("counter_1", 544.5, y, 370.5, 0, 0);
		c.prop("counter_1", 549.5, y, 370.5, 0, 1);
		c.prop("table_long", 546.5, y, 374.6, 0, 2);
		MistKit.seat(c, "chair_wood", 544.7, y, 374.6, -90, 1, "house2.table.seat");
		MistKit.seat(c, "chair_wood", 548.3, y, 374.6, 90, 2, "house2.table.seat.2");
		c.prop("meal", 545.7, y + 0.76, 374.6, -90, 0);
		c.prop("meal", 547.3, y + 0.76, 374.6, 90, 3);
		c.prop("lamp_table", 546.5, y + 0.76, 374.4, 0, 1);
		Building.light(c, 546.5, y + 1.3, 374.6, 11);
		MistKit.bed(c, "bed_iron", 542, y, 371, Direction.NORTH, 3, "house2.bed");
		MistKit.bed(c, "bed_iron", 551, y, 371, Direction.NORTH, 8, "house2.bed.2");
		MistKit.against(c, "wardrobe", 542, y, 376, Direction.EAST, 0);
		MistKit.against(c, "wardrobe", 551, y, 375, Direction.WEST, 1);
		// One heaps, one sorts.
		c.prop("net_heap", 543.0, y, 374.4, 20, 1);
		c.prop("sacks", 544.6, y, 377.9, 180, 2);
		c.prop("crab_pots", 545.4, y, 378.0, 170, 1);
		c.prop("oq_boots", 543.4, y, 372.4, 60, 2);
		c.prop("shelf_jars", 542.5, y + 1.6, 375.0, -90, 1);
		c.prop("buoys_hung", 542.5, y + 1.6, 372.2, -90, 2);
		c.prop("bookcase", 548.6, y, 378.3, 180, 2);
		c.prop("oq_boots", 550.0, y, 372.6, 0, 0);
		c.prop("planter", 551.4, y, 373.2, 90, 1);
		c.prop("shelf_books", 551.5, y + 1.6, 374.0, 90, 2);
		c.prop("mirror", 549.0, y + 1.3, 370.5, 0, 0);
		c.prop("mist_floats", 546.5, y + 2.0, 371.6, 0, 6);
		c.prop("picture", 542.5, y + 1.3, 378.0, -90, 2);
		c.prop("picture", 551.5, y + 1.3, 377.8, 90, 2);
		c.prop("lute", 542.4, y, 377.6, -60, 0);
		c.prop("music_drum", 551.3, y, 378.2, 100, 0);
		c.prop("sign_scratch", 546.5, y + 1.3, 378.5, 180, 1);
		c.prop("rug_round", 544.0, y, 372.8, 0, 0);
		c.prop("rug_round", 549.4, y, 376.4, 0, 1);
		c.prop("lantern_hung", 544.5, y + 2.0, 376.5, 0, 0);
		c.prop("lantern_hung", 549.0, y + 2.0, 372.5, 0, 1);
		Building.light(c, 544.5, y + 1.6, 377.5, 12);
		Building.light(c, 549.0, y + 1.6, 373.5, 12);
		MistKit.lamp(c, "wall", 542.0, y + 1.6, 380.5, 0, MistKit.RED);
		MistKit.lamp(c, "wall", 551.9, y + 1.6, 380.5, 0, MistKit.BLUE);
		c.mark("mist.house2.door", 543.5, y, 381.0, 0);
		c.mark("mist.house2.door.2", 550.5, y, 381.0, 0);
		c.mark("mist.house2.in", 543.7, y, 377.5, 180);
		c.zone("in.mist.house2", 541, y - 1, 369, 553, top + 3, 380, true);
	}

	/** The hall round a boat: he builds the largest one the wharf ever had, inside. Feet 78. */
	static void hall(Canvas c) {
		int y = 78;
		Style s = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_SEA, 231).wall(MistKit.patched(231, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.HULL_YELLOW, 0.08F))
				.floor(MistKit.planks(232, false, 0.15F));
		int top = Building.storey(c, 553, y, 358, 564, 370, s, 5);
		Building.gable(c, 553, top, 358, 564, 370, Direction.Axis.Z, s.gable().over(1).tiles(OsmaraBlocks.DRIFTWOOD).holes(0.10));
		MistKit.motley(c, 551, top + 1, 356, 566, top + 10, 372, OsmaraBlocks.DRIFTWOOD, 0.34F, 232, OsmaraBlocks.BOATWOOD, OsmaraBlocks.STEEL, OsmaraBlocks.ROOF_SEA);
		// Open under the roof, beams across.
		c.clear(554, top - 1, 359, 563, top - 1, 369);

		for (int z = 361; z <= 369; z += 4) {
			c.fill(554, top - 1, z, 563, top - 1, z, Building.axis(MistKit.BEAM, Direction.Axis.X));
		}

		Building.door(c, Door.PLAIN, 556, y, 370, Direction.SOUTH, s, 1);
		Building.window(c, Window.TALL, 561, y + 1, 370, Direction.SOUTH, s, 2);
		Building.window(c, Window.WIDE, 564, y + 2, 362, Direction.EAST, s, 3);
		Building.window(c, Window.WIDE, 564, y + 2, 367, Direction.EAST, s, 4);
		Building.window(c, Window.SHUTTERED, 553, y + 1, 366, Direction.WEST, s, 5);
		Building.window(c, Window.ROUND, 559, y + 3, 358, Direction.NORTH, s, 6);

		c.prop("hull_ribs", 560.3, y, 364.0, 0, 0);
		c.prop("ladder_leaning", 562.9, y, 366.4, 90, 1);
		c.prop("shore_prop", 562.6, y, 362.0, 90, 0);
		c.prop("shore_prop", 562.6, y, 364.6, 90, 1);
		c.prop("workbench", 554.6, y, 362.5, -90, 1);
		c.prop("tool_rack", 554.5, y + 1.3, 362.5, -90, 4);
		c.prop("driftwood_big", 556.5, y, 359.8, 10, 1);
		c.prop("broom", 554.5, y, 364.6, -90, 0);
		c.prop("bucket", 557.0, y, 365.4, 0, 2);
		c.prop("figurehead", 554.5, y + 1.0, 360.4, -90, 0);
		c.prop("oq_papers", 555.0, y + 0.92, 363.0, -80, 1);
		c.prop("chalk_ground", 557.3, y, 362.6, 90, 2);
		c.prop("map_wall", 554.5, y + 1.3, 365.0, -90, 3);
		c.prop("crate_stack", 562.8, y, 360.2, -90, 2);
		c.prop("rope_coil", 556.0, y, 361.4, 0, 0);
		c.prop("rope_coil", 561.9, y, 367.6, 0, 1);
		c.prop("oars", 563.4, y, 364.4, 90, 2);
		c.prop("banner", 554.5, y + 4.6, 367.6, -90, 3);
		c.prop("chain_hung", 558.5, top - 2, 361.5, 0, 0);
		c.prop("mist_pulley", 560.5, top - 2, 365.5, 90, 1);
		c.prop("tarp_heap", 559.2, y, 368.6, 30, 1);
		// He sleeps beside it.
		MistKit.bed(c, "bed_wood", 554, y, 368, Direction.WEST, 5, "house3.bed");
		c.prop("table_round", 557.6, y, 368.6, 0, 0);
		MistKit.seat(c, "stool", 557.6, y, 367.6, 0, 2, "house3.table.seat");
		c.prop("cups", 557.5, y + 0.76, 368.5, 0, 0);
		c.prop("meal", 557.8, y + 0.76, 368.8, 180, 1);
		MistKit.against(c, "stove_small", 562, y, 369, Direction.NORTH, 0);
		Building.lamp(c, "lantern_hung", 556.5, top - 2, 365.5, 0, 0);
		Building.lamp(c, "lantern_hung", 559.5, top - 2, 361.5, 0, 1);
		MistKit.lamp(c, "wall", 558.0, y + 1.6, 371.5, 0, MistKit.GREEN);
		c.mark("mist.house3.door", 556.5, y, 372.0, 0);
		c.mark("mist.house3.in", 556.5, y, 367.4, 180);
		c.zone("in.mist.house3", 553, y - 1, 358, 565, top + 6, 371, true);
	}

	/** The taster's barrel: he keeps a bottle of every night. Round, middle 577.5/427.5. Feet 76. */
	static void taster(Canvas c) {
		int y = 76;
		double cx = 577.5;
		double cz = 427.5;
		Style s = Style.boards(OsmaraBlocks.BOATWOOD, OsmaraBlocks.ROOF_SEA, 241);

		for (int x = 572; x <= 583; x++) {
			for (int z = 422; z <= 433; z++) {
				double d = Math.hypot(x + 0.5 - cx, z + 0.5 - cz);

				if (d > 4.6) {
					continue;
				}

				boolean wall = d > 3.6;

				for (int h = y - 1; h <= y + 7; h++) {
					boolean hoop = h == y || h == y + 3 || h == y + 7;

					if (h == y - 1 || h == y + 3 && !wall) {
						c.set(x, h, z, MistKit.planks(242, true, 0.3F).at(x, h, z));
					} else if (wall) {
						c.set(x, h, z, hoop ? OsmaraBlocks.HULL_RUST.state() : c.random(x, 0, z, 243) < 0.3F ? MistKit.WET : MistKit.TAR);
					} else {
						c.air(x, h, z);
					}
				}
			}
		}

		Building.cone(c, cx, y + 8, cz, 5.4, 6, s.gable().tiles(OsmaraBlocks.STEEL).holes(0.04));
		MistKit.motley(c, 570, y + 8, 420, 585, y + 15, 435, OsmaraBlocks.STEEL, 0.3F, 242, OsmaraBlocks.BOATWOOD, OsmaraBlocks.ROOF_CLAY);
		Building.door(c, Door.PLAIN, 573, y, 427, Direction.WEST, s, 1);
		Building.window(c, Window.SMALL, 577, y + 1, 431, Direction.SOUTH, s, 2);
		Building.window(c, Window.SMALL, 577, y + 1, 423, Direction.NORTH, s, 3);
		Building.window(c, Window.SMALL, 581, y + 5, 427, Direction.EAST, s, 4);
		Building.window(c, Window.SMALL, 577, y + 5, 431, Direction.SOUTH, s, 5);
		Building.window(c, Window.SMALL, 577, y + 5, 423, Direction.NORTH, s, 6);
		Building.window(c, Window.SMALL, 573, y + 5, 427, Direction.WEST, s, 7);

		// The bottles, floor to ceiling.
		c.prop("mist_nights", 580.5, y, 427.5, 90, 1);
		c.prop("mist_nights", 579.6, y, 429.6, 135, 2);
		c.prop("mist_nights", 579.6, y, 425.4, 45, 3);
		c.prop("table_round", 577.6, y, 427.6, 0, 1);
		MistKit.seat(c, "chair_arm", 577.5, y, 426.0, 0, 2, "house4.table.seat");
		c.prop("cups", 577.4, y + 0.76, 427.5, 0, 2);
		c.prop("lamp_table", 577.9, y + 0.76, 427.8, 0, 0);
		Building.light(c, 577.5, y + 1.4, 427.5, 12);
		c.prop("books_stack", 575.6, y, 425.4, 0, 1);
		c.prop("shelf_books", 575.4, y + 1.4, 429.5, -135, 2);
		c.prop("rug_round", 577.5, y, 427.5, 0, 0);
		c.prop("mist_nights", 576.3, y, 424.3, -25, 4);
		c.prop("cupboard", 576.4, y, 430.6, 205, 1);
		c.prop("clock_wall", 575.4, y + 1.9, 425.5, 0, 2);

		MistKit.climb(c, "ladder_wood_2", 575, y, 429, Direction.EAST, y + 4);
		c.clear(575, y + 3, 429, 575, y + 3, 429);
		c.set(575, y + 3, 429, OsmaraBlocks.CLIMB.full());
		MistKit.bed(c, "bed_wood", 578, y + 4, 425, Direction.NORTH, 2, "house4.bed");
		c.prop("mist_nights", 580.5, y + 4, 427.5, 90, 5);
		c.prop("telescope", 575.6, y + 4, 426.4, 60, 0);
		c.prop("chest", 579.4, y + 4, 429.5, 150, 1);
		c.prop("rug_round", 577.4, y + 4, 428.2, 0, 1);
		Building.lamp(c, "lantern_hung", 577.5, y + 6.2, 427.5, 0, 1);
		MistKit.lamp(c, "wall", 572.5, y + 1.6, 428.6, 90, MistKit.VIOLET);
		c.mark("mist.house4.door", 571.6, y, 427.5, 90);
		c.mark("mist.house4.in", 575.4, y, 427.5, -90);
		c.zone("in.mist.house4", 573.2, y - 1, 423.2, 581.8, y + 12, 431.8, true);
	}

	/** The one nobody lives in any more: sheets over the furniture, boards before the windows. Feet 76. */
	static void empty(Canvas c) {
		int y = 76;
		Style s = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_SEA, 251).wall(Canvas.worn(251, 0.2F, OsmaraBlocks.DRIFTWOOD.full(), OsmaraBlocks.BOATWOOD.full(), OsmaraBlocks.HULL_GREY));
		int top = Building.storey(c, 514, y, 424, 521, 431, s, 3);

		// A low attic: one row of boards, then the roof.
		for (int x = 514; x <= 521; x++) {
			for (int z = 424; z <= 431; z++) {
				if (x == 514 || x == 521 || z == 424 || z == 431) {
					c.set(x, top, z, (x + z) % 5 == 0 ? OsmaraBlocks.BOATWOOD.full() : OsmaraBlocks.DRIFTWOOD.full());
				}
			}
		}

		Building.hip(c, 514, top + 1, 424, 521, 431, s.gable().over(1).holes(0.16));
		MistKit.motley(c, 512, top + 1, 422, 523, top + 8, 433, OsmaraBlocks.ROOF_SEA, 0.24F, 252, OsmaraBlocks.BOATWOOD, OsmaraBlocks.DRIFTWOOD);
		c.clear(515, top - 1, 425, 516, top - 1, 425);
		Building.door(c, Door.PLAIN, 514, y, 427, Direction.WEST, s, 1);
		Building.window(c, Window.BOARDED, 517, y + 1, 431, Direction.SOUTH, s, 2);
		Building.window(c, Window.BOARDED, 521, y + 1, 427, Direction.EAST, s, 3);
		Building.window(c, Window.BOARDED, 518, y + 1, 424, Direction.NORTH, s, 4);
		c.prop("covered_big", 518.6, y, 429.4, 0, 1);
		c.prop("covered_chair", 516.2, y, 429.6, 150, 0);
		c.prop("stove_small_off", 520.0, y, 425.4, 0, 0);
		c.prop("cradle", 519.6, y, 427.2, 20, 1);
		c.prop("tide_mark", 520.5, y + 0.4, 429.4, 90, 1);
		c.prop("oq_boots", 515.4, y, 425.6, -90, 1);
		c.prop("photos", 515.5, y + 1.2, 430.4, -90, 6);
		MistKit.climb(c, "ladder_wood_2", 515, y, 425, Direction.SOUTH, top - 1);
		c.prop("crate_small", 519.4, top, 427.4, 10, 1);
		c.prop("nest", 518.6, top, 429.5, 0, 1);
		c.prop("lantern_hung_off", 512.6, y + 2.2, 427.4, 0, 0);
		// Outside things rot where they were put down; but somebody still brings a light to the door.
		Building.window(c, Window.BOARDED, 514, y + 1, 429, Direction.WEST, s, 5);
		c.prop("boat_row_broken", 511.4, y, 422.4, 78, 1);
		c.prop("kelp_pot", 513.4, y, 425.4, 0, 3);
		c.prop("bench_wood", 513.3, y, 429.6, 90, 3);
		c.prop("net_heap", 509.6, y, 430.4, 40, 2);
		c.prop("crab_pots", 512.6, y, 431.2, 200, 1);
		c.prop("vines_wall", 519.6, y + 1, 432.5, 0, 2);
		Building.lamp(c, "candles", 513.6, y, 426.4, 0, 1);
		c.prop("shells", 513.2, y, 426.0, 60, 2);
		c.mark("mist.house5.door", 512.6, y, 427.5, 90);
		c.mark("mist.house5.in", 516.6, y, 427.5, -90);
		c.zone("in.mist.house5", 514, y - 1, 424, 522, top + 4, 432, true);
	}
}
