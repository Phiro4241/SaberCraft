package com.phiro.sabercraft.test.preview;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Door;
import com.phiro.sabercraft.planet.Building.Street;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/**
 * Phase 34: three houses made with {@link Building}, as an example and a test: a fisher's house of plaster, a house under an upturned hull, a
 * smithy of ship plates on stilts at a slope. They are in no area; look at them with
 * {@code PlanetPreview --sample town com.phiro.sabercraft.test.preview.SampleHouses#build --cam ...}.
 */
public final class SampleHouses {
	private SampleHouses() {
	}

	/** On the plain round (282, 262) at 86. */
	public static void build(Canvas c) {
		int y = 86;
		c.fill(256, y - 1, 244, 312, y - 1, 284, OsmaraBlocks.SHELL_GRIT);
		c.clear(256, y, 244, 312, y + 30, 284);
		Building.street(c, Street.HARBOUR, 4, 3, new double[] {256, 266}, new double[] {284, 264}, new double[] {312, 267});
		fisher(c, 262, y, 250);
		hull(c, 279, y, 249);
		smithy(c, 298, y + 2, 250);
		Building.lights(c, 271, y + 7.2, 261.5, 279, y + 5.5, 262, 1, 10);
		Building.span(c, "span_laundry", 271.2, y + 6.5, 252, 278.5, y + 6.2, 253, 2);
		Building.lamp(c, "lamp_street", 275.5, y, 261.3, 0);
		Building.lamp(c, "lamp_double", 294.5, y, 262, 0);
		Building.stall(c, "stall_fish", 268.5, y, 271.5, 180, 2);
		Building.stall(c, "stall_spices", 274.5, y, 271.5, 180, 1);
		Building.fence(c, OsmaraBlocks.DRIFTWOOD, 0.1, y + 8, new int[] {259, 247}, new int[] {259, 262}, new int[] {262, 262});
		Building.join(c, 254, y - 6, 242, 314, y + 30, 286);
	}

	/** Two storeys, blue plaster, an orange roof with a dormer, a balcony. */
	private static void fisher(Canvas c, int x, int y, int z) {
		Style s = Style.plaster(OsmaraBlocks.PLASTER_BLUE, OsmaraBlocks.ROOF_CLAY, 7);
		int x1 = x + 9;
		int z1 = z + 8;
		int top = Building.shell(c, x, y, z, x1, z1, s, 3, 3);
		Building.gable(c, x, top, z, x1, z1, Direction.Axis.X, s.gable().over(1).holes(0.05));
		Building.dormer(c, x + 3, top + 1, z1 - 1, Direction.SOUTH, s);
		Building.chimney(c, x + 7, top + 1, z + 2, 6, s, 3);
		Building.door(c, Door.PORCH, x + 6, y, z1, Direction.SOUTH, s, 1);
		Building.window(c, Window.WIDE, x + 2, y + 1, z1, Direction.SOUTH, s, 2);
		Building.window(c, Window.SHUTTERED, x + 2, y + 5, z1, Direction.SOUTH, s, 3);
		Building.door(c, Door.PLAIN, x1, y + 4, z + 4, Direction.EAST, s, 4);
		Building.balcony(c, x1, y + 4, z + 4, Direction.EAST, 5, 2, s.wood());
		Building.window(c, Window.BAY_SMALL, x1, y + 1, z + 3, Direction.EAST, s, 5);
		Building.window(c, Window.SHUTTERED, x, y + 1, z + 4, Direction.WEST, s, 6);
		Building.window(c, Window.ROUND, x, top - 3, z + 4, Direction.WEST, s, 6);
		Building.window(c, Window.SMALL, x + 4, y + 1, z, Direction.NORTH, s, 7);
		Building.window(c, Window.SHUTTERED, x + 2, y + 5, z, Direction.NORTH, s, 8);
		Building.weather(c, x, y, z, x1, top + 4, z1, 0.45, 7);
		// Inside: a stair along the back wall, a kitchen, a room to sleep in.
		Building.stairs(c, s.wood(), null, null, 1, new int[] {x + 8, y, z + 1}, new int[] {x + 3, y + 4, z + 1});
		Building.railing(c, s.wood().fence.defaultBlockState(), 0, new int[] {x + 4, y + 4, z + 2}, new int[] {x + 8, y + 4, z + 2});
		Building.lamp(c, "stove_iron", x + 1.8, y, z + 1.6, 0, 0);
		c.prop("counter_1", x + 2.99, y, z + 1.5, 0, 1);
		c.prop("table_plank", x + 3.5, y, z + 5.0, 0, 2);
		c.prop("chair_wood", x + 3.0, y, z + 6.1, 180, 1);
		c.prop("chair_wood", x + 4.1, y, z + 3.9, 0, 0);
		c.prop("meal", x + 3.1, y + 0.77, z + 5.2, 180, 3);
		Building.lamp(c, "lamp_oil_hung", x + 3.5, y + 2, z + 5.0, 0);
		c.prop("shelf_crockery", x + 1.5, y + 1, z + 4.0, -90);
		c.prop("coat_rack", x + 8.4, y, z + 7.4, 180);
		c.prop("rug_big", x + 4.5, y + 4, z + 5.0, 0, 0);
		c.prop("bed_wood", x + 1.8, y + 4, z + 6.9, 180, 2);
		c.prop("wardrobe", x + 1.4, y + 4, z + 3.0, -90, 2);
		c.prop("chest", x + 6.2, y + 4, z + 7.5, 180, 1);
		Building.lamp(c, "lamp_table", x + 3.0, y + 4, z + 7.5, 0);
		c.prop("picture", x + 3.4, y + 5.2, z1 - 0.5, 180, 4);
		// Outside.
		Building.skirt(c, x, y, z, x1, z1, 5, 3);
		Building.lamp(c, "lamp_wall", x + 4.5, y + 1.4, z1 + 1.5, 0);
		c.prop("sign_hanging", x + 0.5, y + 3, z1 + 1.5, 0, 0);
		Building.run(c, "pipe", 2, Direction.NORTH, new int[] {x + 7, y, z - 1}, new int[] {x + 7, y + 4, z - 1}, new int[] {x + 1, y + 4, z - 1}, new int[] {x + 1, top - 1, z - 1});
	}

	/** One storey of old stone, over it the hull of a boat, bows to the south. */
	private static void hull(Canvas c, int x, int y, int z) {
		Style s = Style.stone(OsmaraBlocks.ROOF_SEA, 21);
		int x1 = x + 8;
		int z1 = z + 9;
		int top = Building.shell(c, x, y, z, x1, z1, s, 3);
		// The hull is the loft: open the ceiling in the middle.
		c.clear(x + 1, top - 1, z + 1, x1 - 1, top - 1, z1 - 4);
		Building.hullRoof(c, x, top, z, x1, z1, Direction.Axis.Z, 6, 4, Canvas.worn(5, 0.12F, OsmaraBlocks.BOATWOOD, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.HULL_RUST), OsmaraBlocks.BOATWOOD,
				Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState());
		Building.door(c, Door.ARCH, x + 4, y, z1, Direction.SOUTH, s, 1);
		Building.window(c, Window.TALL, x + 1, y, z1, Direction.SOUTH, s, 2);
		Building.window(c, Window.PORTHOLE, x + 7, y + 1, z1, Direction.SOUTH, s, 3);
		Building.window(c, Window.BAY, x1, y + 1, z + 4, Direction.EAST, s, 4);
		Building.window(c, Window.SHUTTERED, x, y + 1, z + 5, Direction.WEST, s, 5);
		Building.window(c, Window.BARRED, x + 4, y + 1, z, Direction.NORTH, s, 6);
		Building.beams(c, x + 1, top - 1, z + 1, x1 - 1, z1 - 4, Direction.Axis.X, Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState());
		Building.ladder(c, x + 7, y, z1 - 4, Direction.NORTH, top - 1);
		Building.lamp(c, "stove_tiled", x + 4.5, y, z + 1.55, 0, 0);
		c.prop("settle", x + 1.45, y, z + 4.5, -90, 1);
		c.prop("table_round", x + 3.5, y, z + 4.8, 0, 1);
		c.prop("cups", x + 3.4, y + 0.77, z + 4.8, 0, 0);
		c.prop("bookcase", x + 7.6, y, z + 2.0, 90);
		c.prop("hammock", x + 4.5, top, z1 - 1.6, 0);
		Building.lamp(c, "lantern_hung", x + 4.5, top + 3, z + 5.5, 0);
		Building.skirt(c, x, y, z, x1, z1, 6, 9);
		Building.lamp(c, "lamp_cage", x + 2.5, y + 2, z1 + 1.5, 0);
	}

	/** Rusty plates on stilts, a flat roof with a tank and a lean-to, stairs up to it. */
	private static void smithy(Canvas c, int x, int y, int z) {
		Style s = Style.hull(OsmaraBlocks.HULL_TEAL, 33);
		int x1 = x + 8;
		int z1 = z + 7;
		int top = Building.shell(c, x, y, z, x1, z1, s, 4);
		c.clear(x, y - 2, z, x1, y - 2, z1);
		Building.stilts(c, x, y - 2, z, x1, z1, 4, OsmaraBlocks.BOATWOOD, Blocks.STRIPPED_WARPED_STEM.defaultBlockState());
		Building.terrace(c, x, top, z, x1, z1, Canvas.worn(3, 0.2F, OsmaraBlocks.DECK_PLATE, OsmaraBlocks.GRATING), OsmaraBlocks.QUAY, 0);
		// A room on the roof with a sloping lid.
		Style up = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_SEA, 8);
		int hut = Building.storey(c, x, top, z, x + 4, z + 4, up, 3);
		Building.pent(c, x, hut, z, x + 4, z + 4, Direction.NORTH, up.gable().pitch(0.5));
		Building.door(c, Door.PLAIN, x + 4, top, z + 2, Direction.EAST, up, 1);
		Building.window(c, Window.SHUTTERED, x + 2, top + 1, z + 4, Direction.SOUTH, up, 2);
		Building.window(c, Window.ROUND, x, top, z + 2, Direction.WEST, up, 3);
		c.prop("water_tank", x + 7, top, z + 1.8, 0, 1);
		c.prop("dish", x + 7.2, top, z + 6.2, 200);
		Building.door(c, Door.DOUBLE, x + 5, y, z1, Direction.SOUTH, s, 1);
		Building.window(c, Window.SHOP, x + 2, y + 1, z1, Direction.SOUTH, s, 2);
		Building.window(c, Window.PORTHOLE, x1, y + 1, z + 2, Direction.EAST, s, 1);
		Building.window(c, Window.PORTHOLE, x1, y + 1, z + 5, Direction.EAST, s, 2);
		Building.weather(c, x, y, z, x1, top, z1, 0.5, 5);
		Building.stairs(c, OsmaraBlocks.STEEL, null, null, 2, new int[] {x - 2, y - 2, z + 9}, new int[] {x - 2, top, z - 2}, new int[] {x + 1, top, z - 2});
		Building.lamp(c, "droid_bench", x + 2.6, y, z + 1.5, 0, 0);
		c.prop("workbench", x + 7.4, y, z + 3.5, 90, 0);
		c.prop("machine_tall", x + 6.5, y, z + 1.5, 0, 1);
		Building.lamp(c, "lantern_hung", x + 4.5, y + 3, z + 4.5, 0);
		Building.run(c, "cable", 0, Direction.EAST, new int[] {x1 + 1, y + 3, z + 1}, new int[] {x1 + 1, y + 3, z + 6}, new int[] {x1 + 1, y - 1, z + 6});
		Building.lamp(c, "lamp_wall", x + 4.5, y + 2, z1 + 1.5, 0);
	}

	/** The other helpers, one beside the other: a tower, a corner house, windows, arches, a stair street. */
	public static void parts(Canvas c) {
		int y = 86;
		c.fill(256, y - 1, 244, 312, y - 1, 290, OsmaraBlocks.SHELL_GRIT);
		c.clear(256, y, 244, 312, y + 30, 290);
		Style s = Style.plaster(OsmaraBlocks.PLASTER_ROSE, OsmaraBlocks.ROOF_SEA, 3);
		// A corner house: an L of two wings, the upper storey jutting out, hipped roof over both.
		int up = Building.shell(c, 260, y, 250, 267, 263, s, 3);
		Building.shell(c, 260, y, 250, 275, 257, s, 3);
		c.clear(261, y, 251, 266, y + 2, 262);
		c.clear(261, y, 251, 274, y + 2, 256);
		Building.storey(c, 260, up, 250, 268, 264, s, 3);
		int top = Building.storey(c, 260, up, 250, 276, 258, s, 3);
		c.clear(261, up, 251, 267, up + 2, 263);
		c.clear(261, up, 251, 275, up + 2, 257);
		Building.brackets(c, 260, up, 263, 267, 263, Direction.SOUTH, s.wood());
		Building.brackets(c, 267, up, 257, 267, 263, Direction.EAST, s.wood());
		Building.brackets(c, 268, up, 257, 275, 257, Direction.SOUTH, s.wood());
		Building.hip(c, 260, top, 250, 276, 264, (x, z) -> x <= 268 || z <= 258, s.gable().over(1).holes(0.08));
		Building.chimney(c, 272, top, 254, 6, s, 1);
		Building.door(c, Door.PLAIN, 271, y, 257, Direction.SOUTH, s, 1);
		Building.door(c, Door.HOOD, 275, y, 254, Direction.EAST, s, 1);
		Building.window(c, Window.SHOP, 264, y + 1, 263, Direction.SOUTH, s, 1);
		Building.window(c, Window.WIDE, 264, up + 1, 264, Direction.SOUTH, s, 2);
		Building.window(c, Window.BAY, 273, up + 1, 258, Direction.SOUTH, s, 3);
		Building.window(c, Window.SMALL, 268, up + 1, 261, Direction.EAST, s, 4);
		Building.window(c, Window.BOARDED, 267, y + 1, 260, Direction.EAST, s, 5);
		Building.weather(c, 260, y, 250, 276, top - 1, 264, 0.6, 2);
		// A round tower with a spiral stair and a pointed roof.
		Style t = Style.stone(OsmaraBlocks.ROOF_CLAY, 5);
		c.disc(286.5, y - 1, 254.5, 4.4, t.foot());

		for (int h = 0; h <= 13; h++) {
			c.disc(286.5, y + h, 254.5, 4.4, t.wall());
			c.disc(286.5, y + h, 254.5, 3.4, h == 8 ? t.floor() : (a, b, d) -> Blocks.AIR.defaultBlockState());
		}

		Building.spiral(c, 286, y, 254, 2, y + 9, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.DRIFTWOOD.full());
		Building.cone(c, 286.5, y + 14, 254.5, 4.4, 9, t.gable().over(1));
		Building.door(c, Door.ARCH, 286, y, 258, Direction.SOUTH, t, 1);
		Building.window(c, Window.TALL, 286, y + 9, 258, Direction.SOUTH, t, 1);
		Building.lamp(c, "lamp_floor", 288.6, y, 256.4, 0);
		Building.lamp(c, "lantern_hung", 287.6, y + 13, 255.6, 0);
		// An arcade with a terrace over it, a pillared gate.
		Building.arcade(c, 294, y, 256, Direction.EAST, 4, 3, 4, OsmaraBlocks.MASONRY, Canvas.worn(4, 0.2F, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE), 0);
		Building.terrace(c, 294, y + 5, 250, 310, 256, Canvas.worn(3, 0.2F, OsmaraBlocks.QUAY, OsmaraBlocks.SHELFSTONE), OsmaraBlocks.MASONRY, 0);
		c.fill(294, y, 249, 310, y + 4, 249, OsmaraBlocks.MASONRY);
		Building.stairs(c, OsmaraBlocks.MASONRY, Canvas.worn(4, 0.2F, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE), OsmaraBlocks.MASONRY.wall.defaultBlockState(), 2, new int[] {291, y, 262}, new int[] {291, y + 5, 254}, new int[] {294, y + 5, 254});
		c.fill(258, y, 272, 270, y + 7, 273, Canvas.worn(9, 0.3F, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE));
		Building.arch(c, 264, y, 273, Direction.SOUTH, 5, 6, 2, OsmaraBlocks.QUAY);
		Building.pillar(c, 258, y, 276, 6, OsmaraBlocks.QUAY, true);
		Building.pillar(c, 270, y, 276, 5, OsmaraBlocks.MASONRY, false);
		// Every window in one wall.
		c.fill(256, y, 280, 311, y + 6, 280, s.wall());

		for (int i = 0; i < Window.values().length; i++) {
			Building.window(c, Window.values()[i], 258 + i * 5, y + 2, 280, Direction.SOUTH, i % 2 == 0 ? s : t, i);
		}

		// A road up a step, a platform on braces.
		Building.street(c, Street.UPPER, 3, 5, new double[] {258, y, 288}, new double[] {275, y, 288}, new double[] {292, y + 4, 288}, new double[] {310, y + 4, 286});
		// A platform on braces and one on stilts before a wall, with rails and a ladder.
		c.fill(300, y, 262, 312, y + 7, 264, OsmaraBlocks.SHELFSTONE);
		c.fill(302, y + 5, 265, 310, y + 5, 267, OsmaraBlocks.DRIFTWOOD.full());

		for (int x = 302; x <= 310; x += 4) {
			Building.brace(c, x, y + 5, 264, Direction.SOUTH, 3, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.DRIFTWOOD.full());
		}

		Building.railing(c, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 0.1, new int[] {302, y + 6, 265}, new int[] {302, y + 6, 267}, new int[] {308, y + 6, 267});
		Building.ladder(c, 311, y, 265, Direction.SOUTH, y + 5);
		Building.fence(c, OsmaraBlocks.DRIFTWOOD, 0.15, y + 6, new int[] {293, 262}, new int[] {293, 272}, new int[] {303, 276});
		Building.join(c, 254, y - 6, 242, 314, y + 30, 292);
	}
}
