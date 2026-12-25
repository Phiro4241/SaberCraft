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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Phase 34: the cantina, the heart of the town: a sunken hall two storeys high with a gallery round it, the bar in a boat, a stage, booths, the kitchen, a room for
 * those who do not want to be seen, rooms to let; a red hull for a roof. x 286-304, z 274-291.
 */
final class CantinaHouse {
	private static final Direction N = Direction.NORTH;
	private static final Direction E = Direction.EAST;
	private static final Direction S = Direction.SOUTH;
	private static final Direction W = Direction.WEST;
	/** Feet in the hall, two steps under the street; on the gallery. */
	static final int HALL = G - 2;
	static final int GALLERY = HALL + 6;
	/** The middle of the bar's boat; its bow looks to the door. */
	static final double BAR_X = 297.2;
	static final double BAR_Z = 280.9;

	private CantinaHouse() {
	}

	static void build(Canvas c) {
		Style s = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_CLAY, 301).post(TownKit.TAR_BEAM).foot(TownGround.OLD_WALLS).floor(Canvas.worn(302, 0.12F, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD));
		int top = Building.shell(c, 286, HALL, 274, 304, 291, s, 5, 4);
		// The cellar walls up to the street, and stone round the lower windows.
		c.walls(286, HALL, 274, 304, G, 291, TownGround.OLD_WALLS);
		c.fill(287, HALL - 1, 275, 303, HALL - 1, 290, Canvas.worn(303, 0.3F, OsmaraBlocks.TILES_FLOOR, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.SHELFSTONE_DARK));
		Building.hullRoof(c, 286, top, 274, 304, 291, Direction.Axis.X, 7, 1, (x, y, z) -> {
			float r = Noise.hash(x / 3, y, z / 2, 304);
			return (y - top == 3 ? r < 0.8F ? OsmaraBlocks.HULL_WHITE : OsmaraBlocks.HULL_GREY : r < 0.16F ? OsmaraBlocks.HULL_RUST : r < 0.2F ? OsmaraBlocks.HULL_GREY : OsmaraBlocks.HULL_RED).state();
		}, OsmaraBlocks.STEEL, TownKit.TAR_BEAM);
		openings(c, s);
		hall(c, s);
		stage(c);
		booths(c);
		behind(c, s);
		upstairs(c, s);
		front(c, top);
		c.zone("in.cantina", 287, HALL, 275, 304, top - 1, 291, true);
		c.zone("in.cantina.back", 287, HALL, 287, 295, HALL + 4, 291, true);
	}

	private static void openings(Canvas c, Style s) {
		Building.window(c, Window.ROUND, 291, GALLERY, 274, N, s, 1);
		Building.window(c, Window.WIDE, 299, GALLERY + 1, 274, N, s, 2);
		Building.window(c, Window.WIDE, 297, G + 1, 274, N, s, 12);
		Building.window(c, Window.SHUTTERED, 288, GALLERY + 1, 274, N, s, 3);
		Building.window(c, Window.SMALL, 287, G + 1, 274, N, s, 4);
		Building.window(c, Window.SHUTTERED, 286, G + 1, 277, W, s, 5);
		Building.window(c, Window.SHUTTERED, 286, GALLERY + 1, 277, W, s, 6);
		Building.window(c, Window.WIDE, 286, GALLERY + 1, 282, W, s, 7);
		Building.window(c, Window.SHUTTERED, 286, GALLERY + 1, 288, W, s, 8);
		Building.window(c, Window.SMALL, 286, G + 1, 289, W, s, 9);
		Building.window(c, Window.WIDE, 304, G + 1, 280, E, s, 10);
		Building.window(c, Window.WIDE, 304, GALLERY + 1, 279, E, s, 11);
		Building.window(c, Window.SHUTTERED, 304, GALLERY + 1, 288, E, s, 13);
		Building.window(c, Window.SMALL, 304, G + 1, 288, E, s, 14);
		Building.window(c, Window.SHUTTERED, 289, GALLERY + 1, 291, S, s, 15);
		Building.window(c, Window.BAY_SMALL, 295, GALLERY + 1, 291, S, s, 16);
		Building.window(c, Window.SHUTTERED, 301, GALLERY + 1, 291, S, s, 17);
		Building.window(c, Window.SMALL, 299, G + 1, 291, S, s, 18);
	}

	private static void hall(Canvas c, Style s) {
		BlockState post = TownKit.BEAM;
		// The middle is open up to the beams; a gallery runs round three sides.
		c.clear(290, GALLERY - 1, 275, 300, GALLERY - 1, 282);
		int[][] posts = {{289, 279}, {289, 283}, {293, 283}, {297, 283}, {301, 283}, {301, 279}};

		for (int[] p : posts) {
			c.fill(p[0], HALL, p[1], p[0], GALLERY + 3, p[1], post);
			c.set(p[0], HALL, p[1], OsmaraBlocks.QUAY.full());

			for (Direction d : Direction.Plane.HORIZONTAL) {
				if (c.isAir(p[0] + d.getStepX(), GALLERY - 2, p[1] + d.getStepZ())) {
					c.set(p[0] + d.getStepX(), GALLERY - 2, p[1] + d.getStepZ(), OsmaraBlocks.BOATWOOD.stairs(d.getOpposite(), true));
				}
			}
		}

		c.fill(289, GALLERY - 1, 275, 289, GALLERY - 1, 283, Building.axis(post, Direction.Axis.Z));
		c.fill(301, GALLERY - 1, 277, 301, GALLERY - 1, 283, Building.axis(post, Direction.Axis.Z));
		c.fill(289, GALLERY - 1, 283, 301, GALLERY - 1, 283, Building.axis(post, Direction.Axis.X));

		for (int x = 290; x <= 300; x++) {
			c.set(x, GALLERY, 283, c.open(x, GALLERY, 283) ? OsmaraBlocks.BOATWOOD.fence.defaultBlockState() : c.get(x, GALLERY, 283));
		}

		for (int z = 275; z <= 282; z++) {
			c.set(289, GALLERY, z, c.open(289, GALLERY, z) ? OsmaraBlocks.BOATWOOD.fence.defaultBlockState() : c.get(289, GALLERY, z));

			if (z >= 277) {
				c.set(301, GALLERY, z, c.open(301, GALLERY, z) ? OsmaraBlocks.BOATWOOD.fence.defaultBlockState() : c.get(301, GALLERY, z));
			}
		}

		Building.beams(c, 287, GALLERY + 3, 275, 303, 285, Direction.Axis.Z, post);

		// The way in: a landing over the room, two broad steps down.
		c.fill(289, HALL, 275, 293, G - 1, 277, (x, y, z) -> y == G - 1 ? OsmaraBlocks.QUAY_BLOCK.state() : OsmaraBlocks.QUAY.full());
		c.clear(290, G, 274, 292, G + 2, 274);
		c.set(290, G + 2, 274, OsmaraBlocks.QUAY.stairs(W, true));
		c.set(292, G + 2, 274, OsmaraBlocks.QUAY.stairs(E, true));
		c.fill(289, G, 274, 289, G + 2, 274, post);
		c.fill(293, G, 274, 293, G + 2, 274, post);
		c.fill(289, G + 3, 274, 293, G + 3, 274, Building.axis(post, Direction.Axis.X));
		c.fill(289, G - 1, 274, 293, G - 1, 274, OsmaraBlocks.QUAY.full());

		for (int x = 290; x <= 292; x++) {
			c.set(x, G - 1, 278, x == 291 ? OsmaraBlocks.QUAY.slab() : OsmaraBlocks.QUAY.stairs(N));
			c.set(x, G - 2, 278, OsmaraBlocks.QUAY.full());
			c.set(x, G - 2, 279, OsmaraBlocks.QUAY.stairs(N));
		}

		c.set(293, G, 277, OsmaraBlocks.BOATWOOD.fence);
		c.set(293, G, 276, OsmaraBlocks.BOATWOOD.fence);
		c.set(293, G, 275, OsmaraBlocks.BOATWOOD.fence);
		c.set(289, G, 277, OsmaraBlocks.BOATWOOD.fence);
		c.set(289, G, 276, OsmaraBlocks.BOATWOOD.fence);
		c.prop("door_cords", 290.5, G, 274.5, 0, 0);
		c.prop("door_cords", 292.5, G, 274.5, 0, 3);
		c.prop("rug_long", 291.5, G, 276.4, 90, 0);
		TownKit.wall(c, "coat_rack", 289, G, 275, S, 7);
		TownKit.mark(c, "cantina.door", 291.5, G, 272.5, 180);
		TownKit.mark(c, "cantina.in", 291.5, G, 276.4, 0);

		// The stair to the gallery along the front wall, barrels under it.
		TownKit.flight(c, OsmaraBlocks.BOATWOOD, 296, HALL, 275, E, 6, 2);
		c.fill(302, GALLERY - 1, 275, 303, GALLERY - 1, 276, OsmaraBlocks.BOATWOOD.full());
		Building.railing(c, OsmaraBlocks.BOATWOOD.fence.defaultBlockState(), 0.0, new int[] {298, HALL + 3, 277}, new int[] {300, HALL + 5, 277});
		c.fill(301, HALL, 277, 301, HALL + 4, 277, post);
		c.prop("barrel_lying", 302.6, HALL, 275.7, 90, 0);
		c.prop("barrel_lying", 302.6, HALL, 276.8, 90, 1);
		c.prop("barrel", 300.7, HALL, 275.6, 0, 2);
		c.prop("crate_open", 300.4, HALL, 276.7, 0, 0);

		// The boat.
		c.prop("boat_bar", BAR_X, HALL, BAR_Z, 90, 0);
		Building.light(c, BAR_X + 1.5, HALL + 2, BAR_Z, 13);
		Building.light(c, BAR_X - 2, HALL + 2, BAR_Z, 12);
		TownKit.mark(c, "cantina.marl", BAR_X + 1.6, HALL, BAR_Z, 130);
		TownKit.mark(c, "cantina.bar", 296.4, HALL, 278.3, 0);
		double[][] stools = {{294.6, 278.75, 0}, {297.6, 278.55, 0}, {299.2, 278.7, 0}, {293.0, 280.9, -90}, {295.6, 283.0, 180}, {299.0, 283.05, 180}};

		for (int i = 0; i < stools.length; i++) {
			c.prop("stool_bar", stools[i][0], HALL, stools[i][1], (float) stools[i][2], i);
			TownKit.mark(c, "cantina.stool" + (i + 1) + ".seat", stools[i][0], HALL + 0.32, stools[i][1], (float) stools[i][2]);
		}

		// Two wheels with lamps over it all, lanterns from post to post.
		c.prop("wheel_chandelier", 293.8, GALLERY + 2, 278.8, 10, 0);
		c.prop("wheel_chandelier", 298.4, GALLERY + 2, 279.4, 35, 0);
		Building.light(c, 293.8, GALLERY, 278.8, 14);
		Building.light(c, 298.4, GALLERY, 279.4, 14);
		Building.lights(c, 289.9, GALLERY - 0.4, 279.5, 293.5, GALLERY - 0.5, 282.8, 1, 9);
		Building.lights(c, 293.5, GALLERY - 0.5, 282.8, 300.9, GALLERY - 0.4, 279.5, 1, 9);
		Building.span(c, "span_nets", 293.8, GALLERY + 3.6, 275.6, 300.4, GALLERY + 3.4, 281.6, 2);
		TownKit.wall(c, "figurehead", 289, HALL + 2, 284, S, 1);

		// Tables in the corners.
		c.prop("table_round", 288.1, HALL, 276.3, 0, 1);
		c.prop("cups", 288.2, HALL + 0.77, 276.2, 0, 1);
		TownKit.seat(c, "chair_wood", 288.1, HALL, 277.35, 180, 2, "cantina.table1.seat");
		TownKit.against(c, "stove_small", 287, HALL, 275, S, 0, 1);
		Building.lamp(c, "lamp_oil_hung", 287.9, GALLERY - 2, 276.6, 0, 0);
		c.prop("table_round", 294.9, HALL, 276.2, 0, 0);
		c.prop("meal", 294.7, HALL + 0.77, 276.4, 20, 0);
		c.prop("candles", 295.1, HALL + 0.77, 275.9, 20, 1);
		TownKit.seat(c, "chair_wood", 294.4, HALL, 277.15, 200, 1, "cantina.table2.seat");
		c.prop("table_plank", 302.9, HALL, 279.6, 90, 0);
		c.prop("cups", 302.8, HALL + 0.77, 279.2, 0, 2);
		c.prop("plates", 303.0, HALL + 0.77, 280.0, 0, 1);
		TownKit.seat(c, "chair_wood", 302.8, HALL, 278.2, 0, 2, "cantina.table3.seat");
		c.prop("chair_wood", 302.9, HALL, 281.0, 175, 2);
		Building.lamp(c, "lamp_oil_hung", 302.7, GALLERY - 2, 279.6, 0, 1);
		TownKit.wall(c, "photos", 303, HALL + 1.3, 278, W, 6);
		TownKit.wall(c, "lifebuoy", 303, HALL + 1.7, 283, W, 1);
		TownKit.wall(c, "oars", 303, HALL, 284, W, 0);
		c.prop("table_round", 291.2, HALL, 281.9, 0, 0);
		c.prop("cups", 291.2, HALL + 0.77, 281.9, 0, 0);
		TownKit.seat(c, "stool", 292.0, HALL, 282.6, 135, 0, "cantina.table4.seat");
		c.prop("stool", 290.9, HALL, 280.9, 10, 1);
	}

	/** Three planks, a carpet, a stove-pipe for a lamp: everybody who came through played here once. */
	private static void stage(Canvas c) {
		Building.lamp(c, "stage_set", 288.0, HALL, 281.6, -90, 1);
		TownKit.mark(c, "cantina.stage", 288.0, HALL + 0.28, 281.4, -90);
		c.prop("lute", 287.6, HALL + 0.28, 282.5, -60, 0);
		c.prop("music_drum", 287.7, HALL + 0.28, 280.5, -90, 1);
		c.prop("stool", 288.5, HALL + 0.28, 282.2, -70, 0);
		TownKit.wall(c, "banner", 287, HALL + 3.0, 282, E, 5);
		TownKit.wall(c, "photos", 287, HALL + 1.6, 281, E, 1);
		Building.light(c, 289.9, HALL + 3, 281.5, 12);
	}

	/** Booths along the back wall, each with its own past: a captain's, a pair's, the one that stays free. */
	private static void booths(Canvas c) {
		for (int i = 0; i < 3; i++) {
			double x = 292.0 + i * 3.6;
			c.prop("settle", x - 1.25, HALL, 285.05, -90, 3 + i * 4);
			c.prop("settle", x + 1.25, HALL, 285.05, 90, 5 + i * 4);
			c.prop("table_plank", x, HALL, 285.1, 90, i);
			c.prop("booth_back", x - 1.4, HALL, 285.05, -90, i);
			c.prop("booth_back", x + 1.4, HALL, 285.05, 90, i + 1);
			Building.lamp(c, "lantern_hung", x, GALLERY - 2, 285.0, 0, i);
			String name = i == 0 ? "cantina.booth" : "cantina.booth" + (i + 1);
			TownKit.mark(c, name + ".seat", x - 1.2, HALL, 285.1, -90);
			TownKit.mark(c, name + ".seat2", x + 1.2, HALL, 285.1, 90);
		}

		TownKit.wall(c, "picture", 291, HALL + 1.6, 285, N, 0);
		TownKit.wall(c, "photos", 295, HALL + 1.6, 285, N, 9);
		TownKit.wall(c, "tide_mark", 299, HALL + 1.8, 285, N, 1);
		c.prop("candles", 292.0, HALL + 0.77, 285.3, 0, 1);
		c.prop("meal", 295.3, HALL + 0.77, 284.9, -90, 2);
		c.prop("cups", 295.8, HALL + 0.77, 285.3, 40, 1);
		c.prop("ship_model", 299.2, HALL + 0.77, 285.4, 90, 1);
	}

	/** Kitchen and back room. */
	private static void behind(Canvas c, Style s) {
		c.fill(287, HALL, 286, 303, HALL + 4, 286, (x, y, z) -> x % 4 == 0 ? TownKit.BEAM : y == HALL ? OsmaraBlocks.BOATWOOD.full() : Noise.hash(x, y, z, 305) < 0.08F ? OsmaraBlocks.MASONRY.full() : OsmaraBlocks.PLASTER_SAND.state());
		c.fill(295, HALL, 287, 295, HALL + 4, 290, OsmaraBlocks.MASONRY);
		c.clear(288, HALL, 286, 288, HALL + 1, 286);
		c.clear(302, HALL, 286, 302, HALL + 1, 286);
		c.prop("door_cords", 288.5, HALL, 286.5, 0, 4);
		c.prop("door_cords", 302.5, HALL, 286.5, 0, 6);
		// A hatch for the plates.
		c.clear(300, HALL + 1, 286, 300, HALL + 1, 286);
		c.set(300, HALL + 1, 286, OsmaraBlocks.DRIFTWOOD.slab());

		// The kitchen: soup since the morning, fish since yesterday.
		TownKit.against(c, "stove_iron", 297, HALL, 287, S, 0, 1);
		Building.run(c, "pipe", 2, S, new int[] {298, HALL + 3, 287}, new int[] {298, HALL + 4, 287});
		c.prop("counter_2", 298.0, HALL, 290.5, 180, 1);
		c.prop("counter_2", 300.0, HALL, 290.5, 180, 3);
		c.prop("sink", 301.5, HALL, 290.5, 180, 0);
		c.prop("counter_1", 299.5, HALL, 287.5, 0, 2);
		TownKit.wall(c, "pots_hung", 299, HALL + 1.6, 290, N, 1);
		TownKit.wall(c, "shelf_jars", 301, HALL + 1.5, 290, N, 5);
		TownKit.wall(c, "shelf_crockery", 296, HALL + 1.3, 289, E, 2);
		TownKit.against(c, "smoke_rack", 303, HALL, 289, W, 0, 1);
		c.prop("sacks", 303.2, HALL, 287.4, 90, 2);
		c.prop("barrel_open", 296.6, HALL, 290.3, 0, 2);
		c.prop("soup_pot", 299.4, HALL + 0.9, 290.4, 20, 2);
		c.prop("fish_crate", 300.8, HALL + 0.9, 290.4, 0, 0);
		Building.lamp(c, "lantern_hung", 300.5, HALL + 4, 288.8, 0, 0);
		TownKit.mark(c, "cantina.kitchen", 299.0, HALL, 289.0, 180);

		// The back room: one table, no window one can look into; a ladder nobody mentions.
		c.prop("table_round", 291.0, HALL, 288.9, 0, 0);
		c.prop("cups", 291.1, HALL + 0.77, 288.8, 0, 2);
		c.prop("candles", 290.7, HALL + 0.77, 289.1, 0, 0);
		TownKit.seat(c, "chair_wood", 292.1, HALL, 288.9, 90, 2, "cantina.back.seat");
		TownKit.seat(c, "chair_wood", 289.9, HALL, 288.7, -90, 2, "cantina.back.seat2");
		c.prop("stool", 291.1, HALL, 287.8, 0, 2);
		TownKit.wall(c, "map_wall", 294, HALL + 1.2, 289, W, 0);
		c.prop("crate_stack", 293.7, HALL, 290.2, 0, 2);
		c.prop("barrel", 294.3, HALL, 287.6, 0, 0);
		TownKit.wall(c, "poster", 293, HALL + 1.2, 287, S, 0);
		c.prop("chest", 290.6, HALL, 290.4, 170, 0);
		Building.lamp(c, "lamp_oil_hung", 291.0, HALL + 4, 288.9, 0, 0);
		TownKit.mark(c, "cantina.back", 289.3, HALL, 287.6, -60);
	}

	private static void upstairs(Canvas c, Style s) {
		int y = GALLERY;
		c.fill(287, y, 286, 303, y + 3, 286, (x, h, z) -> x % 4 == 0 ? TownKit.BEAM : OsmaraBlocks.PLASTER_ROSE.state());
		c.fill(292, y, 287, 292, y + 3, 290, OsmaraBlocks.PLASTER_ROSE);
		c.fill(298, y, 287, 298, y + 3, 290, OsmaraBlocks.PLASTER_BLUE);
		// The gallery: a sofa over the stage, a table for two at the round window.
		c.prop("settle", 287.4, y, 281.0, -90, 8);
		TownKit.mark(c, "cantina.gallery.seat", 287.5, y, 281.0, -90);
		c.prop("table_low", 288.4, y, 281.0, 90, 0);
		c.prop("table_round", 287.9, y, 276.5, 0, 1);
		TownKit.seat(c, "chair_wood", 287.9, y, 277.6, 180, 0, "cantina.gallery.seat2");
		c.prop("fruit_bowl", 287.9, y + 0.77, 276.5, 0, 2);
		TownKit.wall(c, "photos", 287, y + 1.4, 279, E, 4);
		TownKit.wall(c, "lamp_cage", 294, y + 1.6, 285, N, 0);
		TownKit.wall(c, "lamp_cage", 288, y + 1.6, 285, N, 1);
		c.prop("rug_long", 294.0, y, 284.6, 0, 2);
		TownKit.wall(c, "mirror", 302, y + 1.0, 285, N, 0);
		c.prop("kelp_pot", 303.4, y, 285.3, 0, 0);
		c.prop("harmonium", 303.1, y, 282.6, 90, 0);
		TownKit.mark(c, "cantina.gallery", 295.4, y, 284.5, 180);
		Building.light(c, 302, y + 2, 278, 11);

		// The keeper's own room.
		Building.door(c, Door.PLAIN, 290, y, 286, N, s, 1);
		TownKit.bed(c, "bed_wood", 287, y, 290, W, 1, "cantina.marl.bed");
		TownKit.against(c, "wardrobe", 291, y, 288, W, 0, 2);
		TownKit.wall(c, "photos", 288, y + 1.3, 287, S, 0);
		c.prop("ship_wheel", 288.0, y, 287.8, 180, 1);
		c.prop("chair_arm", 290.7, y, 290.2, 150, 2);
		Building.lamp(c, "lantern_hung", 289.5, y + 3, 288.5, 0, 1);

		// The room to let: a bed under a bay window, names scratched in the sill.
		Building.door(c, Door.PLAIN, 295, y, 286, N, s, 2);
		TownKit.bed(c, "bed_iron", 293, y, 289, N, 0, null);
		c.prop("table_side", 293.4, y, 287.6, 0, 1);
		c.prop("table_low", 295.5, y, 289.8, 0, 0);
		TownKit.seat(c, "chair_arm", 296.9, y, 289.4, 75, 1, "cantina.room.seat");
		TownKit.against(c, "chest_drawers", 297, y, 288, W, -0.3, 2);
		TownKit.wall(c, "mirror", 294, y + 1.1, 287, S, 2);
		c.prop("wash_tub", 294.2, y, 287.4 + 0.2, 0, 0);
		c.prop("rug_round", 295.3, y, 288.6, 0, 1);
		TownKit.wall(c, "picture", 293, y + 1.4, 290, N, 3);
		Building.lamp(c, "lamp_oil_hung", 295.0, y + 3, 288.5, 0, 0);
		TownKit.mark(c, "cantina.room.bed", 293.5, y + 0.55, 290.0 - 0.02, 0);
		TownKit.mark(c, "cantina.room", 295.6, y, 288.0, 20);
		TownKit.mark(c, "cantina.room.door", 295.5, y, 284.6, 0);

		// The office: books that do not add up.
		c.clear(300, y, 286, 300, y + 1, 286);
		c.prop("door_cords", 300.5, y, 286.5, 0, 1);
		TownKit.against(c, "desk_papers", 301, y, 290, N, 0, 1);
		TownKit.seat(c, "chair_wood", 301.4, y, 289.2, 0, 1, "cantina.office.seat");
		TownKit.wall(c, "shelf_books", 299, y + 1.1, 289, E, 1);
		TownKit.against(c, "bookcase", 303, y, 288, W, 0, 5);
		c.prop("chest", 299.6, y, 290.3, 180, 2);
		TownKit.wall(c, "notices", 299, y + 1.0, 287, E, 2);
		c.prop("rug_big", 301.0, y, 288.6, 0, 1);
		Building.lamp(c, "lantern_hung", 301.5, y + 3, 288.5, 0, 0);
		TownKit.mark(c, "cantina.office", 300.6, y, 288.0, -20);
	}

	/** Its face to the market: the blue anchor of light, the painted board, barrels to stand at. */
	private static void front(Canvas c, int top) {
		c.prop("holo_anchor", 294.5, G + 6.0, 273.5, 180, 0);
		Building.light(c, 294.5, G + 6, 272.5, 11);
		TownKit.wall(c, "sign_board", 291, G + 3.4, 273, N, 1);
		TownKit.wall(c, "lamp_wall", 293, G + 1.9, 273, N, 0);
		TownKit.wall(c, "lamp_wall", 289, G + 1.9, 273, N, 1);
		c.prop("barrel", 294.6, G, 273.4, 0, 0);
		c.prop("barrel", 295.5, G, 273.3, 40, 2);
		c.prop("cups", 294.6, G + 1.0, 273.4, 0, 1);
		c.prop("bench_wood", 298.4, G, 273.4, 180, 2);
		TownKit.mark(c, "cantina.outside.seat", 298.4, G, 273.4, 180);
		c.prop("planter", 287.4, G, 273.4, 180, 1);
		TownKit.wall(c, "awning_3", 298, G + 3.4, 273, N, 4);
		TownKit.wall(c, "fan_wall", 285, G + 4, 280, W, 0);
		Building.run(c, "pipe", 1, W, new int[] {285, G + 1, 285}, new int[] {285, top - 1, 285});
		Building.run(c, "cable", 1, N, new int[] {296, G + 4, 273}, new int[] {303, G + 4, 273}, new int[] {303, top - 1, 273});
		Building.chimney(c, 298, top + 5, 287, 5, Style.stone(OsmaraBlocks.ROOF_CLAY, 306), 1);
		c.prop("vent_roof", 302.5, top + 6, 282.5, 0, 0);
		c.set(294, G + 4, 273, TownKit.AIR);
	}
}
