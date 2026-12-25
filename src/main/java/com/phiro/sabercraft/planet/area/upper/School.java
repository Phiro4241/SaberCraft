package com.phiro.sabercraft.planet.area.upper;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Door;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Phase 34: the small school south of the square: one room for all ages, a loft for reading, a yard with swings and a boat that sails nowhere. */
final class School {
	private School() {
	}

	static void build(Canvas c) {
		int x0 = 199;
		int x1 = 210;
		int z0 = 250;
		int z1 = 259;
		int y = Town.LOW;
		Style s = Style.plaster(OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.ROOF_SEA, 91);
		int top = Building.shell(c, x0, y, z0, x1, z1, s, 4);
		// The ceiling is open over the middle: one looks up into the roof.
		c.clear(x0 + 1, top - 1, z0 + 1, x1 - 4, top - 1, z1 - 1);
		Building.gable(c, x0, top, z0, x1, z1, Direction.Axis.X, s.gable().over(1));
		Building.beams(c, x0 + 1, top - 1, z0 + 1, x1 - 4, z1 - 1, Direction.Axis.Z, Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState());

		for (int z = z0 + 1; z < z1; z++) {
			c.set(x1 - 4, top, z, OsmaraBlocks.DRIFTWOOD.fence);
		}

		c.air(x1 - 4, top, z0 + 2);
		Building.ladder(c, x1 - 4, y, z0 + 2, Direction.WEST, top - 1);
		c.set(x1 - 4 + 1, y, z0 + 2, OsmaraBlocks.DRIFTWOOD.full());
		c.fill(x1 - 3, y, z0 + 2, x1 - 3, top - 2, z0 + 2, Blocks.STRIPPED_CRIMSON_STEM);
		// A wall with a door: the cloakroom and the teacher's corner behind it.
		c.fill(x1 - 3, y, z0 + 1, x1 - 3, top - 2, z1 - 1, OsmaraBlocks.PLASTER_BLUE);
		c.clear(x1 - 3, y, z1 - 3, x1 - 3, y + 1, z1 - 3);
		c.fill(x1 - 3, top - 1, z0 + 1, x1 - 3, top - 1, z1 - 1, Building.axis(Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState(), Direction.Axis.Z));

		Building.door(c, Door.PORCH, 203, y, z0, Direction.NORTH, s, 1);
		Building.window(c, Window.WIDE, 200, y + 1, z0, Direction.NORTH, s, 2);
		Building.window(c, Window.BAY, 202, y + 1, z1, Direction.SOUTH, s, 3);
		Building.window(c, Window.SHUTTERED, 206, y + 1, z1, Direction.SOUTH, s, 3);
		Building.window(c, Window.WIDE, x0, y + 1, 253, Direction.WEST, s, 4);
		Building.window(c, Window.WIDE, x0, y + 1, 257, Direction.WEST, s, 4);
		Building.window(c, Window.SHUTTERED, x1, y + 1, 253, Direction.EAST, s, 5);
		Building.window(c, Window.ROUND, x1, top, 254, Direction.EAST, s, 5);
		Building.window(c, Window.ROUND, x0, top, 254, Direction.WEST, s, 5);
		Building.weather(c, x0, y, z0, x1, top + 4, z1, 0.35, 6);

		// A turret with a bell on the ridge.
		int ridge = c.top(203, 254) + 1;
		c.fill(203, ridge - 1, 254, 204, ridge - 1, 255, OsmaraBlocks.DRIFTWOOD);

		for (int x : new int[] {203, 204}) {
			for (int z : new int[] {254, 255}) {
				c.fill(x, ridge, z, x, ridge + 1, z, OsmaraBlocks.DRIFTWOOD.fence);
				c.set(x, ridge + 2, z, OsmaraBlocks.ROOF_SEA.slab());
			}
		}

		c.prop("sign_hanging", 201.0, y + 3, z0 - 0.5, 180, 8);

		At a = new At(c, x0 + 1, y, z0 + 1);
		// Desks in two rows and a half, looking to the board on the west ... and out of the window.
		a.p("slate_board", 0.7, 0, 3.9, -90, 0).p("globe_sea", 0.8, 0, 6.6, 0, 1).p("desk_papers", 1.4, 0, 1.4, -90, 0).p("chair_wood", 0.6, 0, 1.4, -90, 1);
		a.p("school_desk", 3.6, 0, 1.9, 90, 0).p("school_desk", 3.6, 0, 3.9, 90, 1).p("school_desk", 3.6, 0, 5.9, 90, 2);
		a.p("school_desk", 5.4, 0, 3.9, 90, 3).p("school_desk", 5.4, 0, 5.9, 90, 5);
		a.l("stove_small", 5.6, 0, 7.2, 180, 1).p("basket", 4.4, 0, 7.4, 0, 1);
		a.p("shelf_shells", 6.5, 1.3, 3.4, 90, 1).p("drawings", 6.5, 1.2, 4.8, 90, 1).p("map_wall", 0.5, 2.0, 5.6, -90, 1).p("drawings", 5.4, 1.3, 0.5, 0, 6).p("poster", 6.5, 1.0, 1.2, 90, 6);
		a.p("lute", 0.6, 0, 7.5, -30, 0).p("toy_blocks", 2.5, 0, 7.4, 10, 1).p("doll", 3.3, 0, 7.6, 160, 2).p("rug_round", 2.8, 0.01, 7.1, 0, 0);
		a.l("lamp_oil_hung", 2.4, 3, 3.9, 0, 0).l("lamp_oil_hung", 5.4, 3, 4.9, 0, 1);
		// Behind the wall: small coats, small boots, the teacher's bench.
		a.p("coat_rack", 9.5, 0, 1.6, 90, 4).p("coat_rack", 9.5, 0, 3.4, 90, 7).p("shelf_jars", 7.5, 1.2, 1.5, -90, 3).p("sink", 9.5, 0, 7.4, 90, 0).p("workbench", 8.6, 0, 7.4, 180, 2);
		a.l("lantern_hung", 8.4, 3, 4.0, 0, 1).p("crate_open", 8.0, 0, 5.0, 0, 5).p("music_drum", 9.1, 0, 5.2, 0, 1);
		a.mark("upper.school", 1.9, 0, 4.0, -90).mark("upper.school.kid.1", 4.4, 0, 1.9, 90).mark("upper.school.kid.2", 4.4, 0, 3.9, 90).mark("upper.school.kid.3", 6.2, 0, 5.9, 90);
		// The loft: pillows, books, a lamp, and what no grown-up is to find.
		At loft = new At(c, x1 - 3, top, z0 + 1);
		loft.p("cushions", 1.2, 0, 3.2, 0, 0).p("books_stack", 0.6, 0, 4.6, 20, 0).p("shelf_books", 1.2, 0, 7.5, 180, 4).p("toy_boat", 1.6, 0, 5.6, 60, 1).p("chest", 0.7, 0, 1.6, 0, 0).p("sign_scratch", 1.5, 0.7, 6.9 + 0.6, 180, 0);
		loft.l("lantern", 1.7, 0, 4.4, 0, 0);
		loft.mark("find.upper.5", 1.2, 0, 2.6, 0);
		c.zone("in.upper.school", x0, y - 0.5, z0, x1 + 1, top + 5, z1 + 1, true);
		yard(c);
	}

	private static void yard(Canvas c) {
		int y = Town.LOW;

		for (int x = 199; x <= 210; x++) {
			for (int z = 243; z <= 249; z++) {
				boolean edge = z == 243 || x == 210 && z < 249 || x == 199;
				c.set(x, y - 1, z, edge ? OsmaraBlocks.SHELFSTONE : (x + z) % 7 == 0 ? OsmaraBlocks.SHELF_MOSS : OsmaraBlocks.SHELL_GRIT);
				c.clear(x, y, z, x, y + 3, z);

				if (edge) {
					c.set(x, y, z, Blocks.END_STONE_BRICKS);
					c.set(x, y + 1, z, (x + z) % 4 == 0 ? Blocks.END_STONE_BRICKS.defaultBlockState() : OsmaraBlocks.MASONRY.slab());
				}
			}
		}

		c.clear(204, y, 243, 205, y + 1, 243);
		c.set(204, y, 243, OsmaraBlocks.BOATWOOD.gate.defaultBlockState());
		c.set(205, y, 243, OsmaraBlocks.BOATWOOD.gate.defaultBlockState());
		c.prop("swing", 201.7, y, 245.6, 0, 0);
		c.prop("boat_row_upturned", 208.4, y, 247.0, 20, 1);
		c.prop("chalk_ground", 205.4, y, 246.0, 10, 1);
		c.prop("chalk_ground", 206.4, y, 244.6, 80, 2);
		c.prop("bench_wood", 200.6, y, 248.6, 180, 1);
		c.prop("toy_boat", 204.0, y, 248.2, 0, 4);
		c.prop("tamarisk", 209.0, y, 244.4, 0, 8);
		c.prop("bucket", 206.6, y, 248.8, 0, 3);
		c.prop("planter", 206.9, y, 249.0, 0, 0);
		Building.span(c, "span_flags", 200.0, y + 4.0, 249.6, 210.0, y + 3.2, 243.5, 5);
		c.mark("upper.school.yard", 204.8, y, 245.8, 180);
		c.mark("upper.school.swing.seat", 201.2, y, 245.7, 0);
	}
}
