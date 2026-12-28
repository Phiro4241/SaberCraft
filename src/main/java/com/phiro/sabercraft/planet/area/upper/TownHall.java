package com.phiro.sabercraft.planet.area.upper;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Door;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Phase 34: the town hall on the north side of the square: an arcade, a tower with the tide clock at its corner. Below
 * the council's room, above it the registry, on top the speaker's room, whose balcony looks over the whole harbour.
 */
final class TownHall {
	private static final int X0 = 214;
	private static final int X1 = 231;
	private static final int Z0 = 207;
	private static final int Z1 = 220;
	/** The feet of its three floors. */
	private static final int A = Town.LOW;
	private static final int B = A + 5;
	private static final int C = B + 4;

	private TownHall() {
	}

	static void build(Canvas c) {
		Canvas.Paint stone = Canvas.worn(81, 0.14F, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE, Blocks.END_STONE);
		Canvas.Paint plaster = Canvas.worn(82, 0.16F, Blocks.END_STONE, OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.MASONRY);
		// (Tiles below, boards on the upper floors, which are the ceilings too.)
		Style s = Style.stone(OsmaraBlocks.ROOF_SEA, 81).wall((x, y, z) -> (y < B ? stone : plaster).at(x, y, z)).wood(OsmaraBlocks.BOATWOOD)
				.floor((x, y, z) -> Canvas.state(y < A ? OsmaraBlocks.TILES_FLOOR : OsmaraBlocks.DRIFTWOOD));
		int top = Building.shell(c, X0, A, Z0, X1, Z1, s, 4, 3, 4);

		// A band of smooth stone at every floor, corners of dressed stone.
		for (int y : new int[] {A + 4, B + 3, C + 4}) {
			c.walls(X0, y, Z0, X1, y, Z1, Blocks.END_STONE);
		}

		for (int x : new int[] {X0, X1}) {
			for (int z : new int[] {Z0, Z1}) {
				for (int y = A; y < top; y += 2) {
					c.set(x, y, z, Blocks.END_STONE);
				}
			}
		}

		Building.hip(c, X0, top, Z0, X1, Z1, s.gable().over(1).holes(0.0));
		Building.dormer(c, 222, top + 1, Z1 - 1, Direction.SOUTH, s);
		Building.dormer(c, 227, top + 1, Z1 - 1, Direction.SOUTH, s);
		Building.chimney(c, 228, top + 1, Z0 + 2, 9, s, 2);
		tower(c, s);
		openings(c, s);
		stairs(c, s);
		BlockState beam = Blocks.STRIPPED_WARPED_STEM.defaultBlockState();
		Building.beams(c, X0 + 1, A + 3, Z0 + 3, X1 - 1, Z1 - 1, Direction.Axis.Z, beam);
		Building.beams(c, X0 + 1, C + 3, Z0 + 1, X1 - 1, Z1 - 1, Direction.Axis.Z, beam);
		council(new At(c, X0 + 1, A, Z0 + 1));
		registry(new At(c, X0 + 1, B, Z0 + 1));
		speaker(new At(c, X0 + 1, C, Z0 + 1));
		c.zone("in.upper.hall", X0, A - 0.5, Z0, X1 + 1, top, Z1 + 1, true);
	}

	/** Seven by seven at the corner of the square; the clock on three sides, a bell on top. */
	private static void tower(Canvas c, Style s) {
		int x0 = 211;
		int z0 = 218;
		int x1 = 217;
		int z1 = 224;
		Style t = s.wall(Town.STONE);
		int top = Building.shell(c, x0, A, z0, x1, z1, t, 4, 3, 4, 7);

		for (int y : new int[] {A + 4, B + 3, C + 4, top - 1}) {
			c.walls(x0, y, z0, x1, y, z1, Blocks.END_STONE);
		}

		// The belfry: four corner posts, arches, a low rail.
		c.fill(x0, top, z0, x1, top, z1, OsmaraBlocks.MASONRY);
		c.walls(x0, top + 1, z0, x1, top + 4, z1, Town.STONE);
		c.clear(x0 + 1, top + 1, z0 + 1, x1 - 1, top + 5, z1 - 1);
		Building.arch(c, 214, top + 1, z1, Direction.SOUTH, 3, 4, 1, OsmaraBlocks.MASONRY);
		Building.arch(c, 214, top + 1, z0, Direction.NORTH, 3, 4, 1, OsmaraBlocks.MASONRY);
		Building.arch(c, x0, top + 1, 221, Direction.WEST, 3, 4, 1, OsmaraBlocks.MASONRY);
		Building.arch(c, x1, top + 1, 221, Direction.EAST, 3, 4, 1, OsmaraBlocks.MASONRY);

		for (int i = 213; i <= 215; i++) {
			c.set(i, top + 1, z1, OsmaraBlocks.MASONRY.wall);
			c.set(i, top + 1, z0, OsmaraBlocks.MASONRY.wall);
			c.set(x0, top + 1, i + 7, OsmaraBlocks.MASONRY.wall);
			c.set(x1, top + 1, i + 7, OsmaraBlocks.MASONRY.wall);
		}

		c.fill(x0, top + 5, z0, x1, top + 5, z1, Blocks.END_STONE);
		Building.hip(c, x0, top + 6, z0, x1, z1, s.gable().over(1).pitch(2.0));
		c.prop("bell_hung", 214.5, top + 4, 221.5, 0, 2);
		Building.lamp(c, "lantern_hung", 212.5, top + 4, 220.4, -90, 0);
		c.prop("weather_vane", 214.5, top + 12.5, 221.5, 20, 0);
		int clock = top - 5;
		c.prop("tide_clock", 214.5, clock, z1 + 1.5, 0, 0);
		c.prop("tide_clock", x0 - 0.5, clock, 221.5, 90, 0);
		c.prop("tide_clock", x1 + 1.5, clock, 221.5, -90, 0);
		Building.light(c, 214.5, clock + 3, z1 + 1.5, 9);
		Building.light(c, x0 - 0.5, clock + 3, 221.5, 9);

		for (int y : new int[] {B, C}) {
			Building.window(c, Window.TALL, 214, y, z1, Direction.SOUTH, t, y);
			Building.window(c, Window.SHUTTERED, x0, y + 1, 221, Direction.WEST, t, y);
		}

		Building.door(c, Door.HOOD, x0, A, 221, Direction.WEST, t, 4);
		Building.window(c, Window.ROUND, 214, A + 1, z1, Direction.SOUTH, t, 2);
		// Ladders from floor to floor, up to the works of the clock and the bell.
		int[] ends = {B, C, C + 5, top + 1};
		int from = A;

		for (int end : ends) {
			Building.ladder(c, 216, from, 223, Direction.WEST, end - 1);
			from = end;
		}

		// Ground: what comes for the hill: letters nobody sent a boy up with.
		At a = new At(c, x0 + 1, A, z0 + 1);
		a.p("bookcase", 2.5, 0, 0.5, 0, 9).p("table_side", 3.9, 0, 0.6, 0, 2).p("books_stack", 3.9, 0.62, 0.6, 0, 1).p("sacks", 1.0, 0, 3.9, 90, 1).p("coat_rack", 1.2, 0, 0.5, 0, 6);
		a.l("lantern_hung", 2.5, 3, 2.5, 0, 0);
		// The clock's works.
		At w = new At(c, x0 + 1, C + 5, z0 + 1);
		w.p("machine_block", 2.4, 0, 2.5, 0, 1).p("workbench", 1.4, 0, 0.6, 0, 1).p("shelf_tools", 3.6, 1.2, 0.5, 0, 2).p("stool", 1.4, 0, 1.7, 180, 0).p("bucket", 4.4, 0, 1.3, 0, 2).p("toy_boat", 3.9, 0, 0.7, 30, 5);
		w.l("lamp_cage", 0.5, 2.0, 2.5, -90, 1).p("chain_hung", 2.5, 6, 3.2, 0, 1).p("chain_hung", 2.5, 4, 3.2, 0, 0);
		w.mark("upper.clock", 2.4, 0, 1.6, 0);
		c.mark("upper.belfry", 213.4, top + 1, 220.4, -45);
		c.mark("find.upper.4", 215.2, C + 5, 220.2, 180);
		c.zone("in.upper.tower", x0, A - 0.5, z0, x1 + 1, top, z1 + 1, true);
	}

	private static void openings(Canvas c, Style s) {
		// The front: an arcade to walk under, over it a terrace of the registry.
		for (int x = 218; x <= 230; x++) {
			for (int z = 221; z <= 223; z++) {
				c.set(x, A - 1, z, Town.PAVING.at(x, A, z));
				c.set(x, A + 4, z, Canvas.state(z == 223 ? Blocks.END_STONE : OsmaraBlocks.MASONRY));
			}
		}

		Building.arcade(c, 218, A, 223, Direction.EAST, 3, 3, 4, OsmaraBlocks.MASONRY, Town.STONE, 0);
		c.fill(218, A + 4, 223, 230, A + 4, 223, Blocks.END_STONE);
		c.fill(230, A, 221, 230, A + 3, 223, Town.STONE);
		c.clear(230, A, 221, 230, A + 2, 222);
		c.fill(218, B, 223, 230, B, 223, OsmaraBlocks.MASONRY.wall);
		c.fill(230, B, 221, 230, B, 223, OsmaraBlocks.MASONRY.wall);
		Building.door(c, Door.DOUBLE, 224, A, Z1, Direction.SOUTH, s, 1);
		Building.window(c, Window.WIDE, 220, A + 1, Z1, Direction.SOUTH, s, 2);
		Building.window(c, Window.WIDE, 228, A + 1, Z1, Direction.SOUTH, s, 3);
		Building.door(c, Door.PLAIN, 222, B, Z1, Direction.SOUTH, s, 4);
		Building.window(c, Window.WIDE, 226, B + 1, Z1, Direction.SOUTH, s, 5);
		Building.window(c, Window.SHUTTERED, 229, B + 1, Z1, Direction.SOUTH, s, 5);
		c.prop("planter", 220.2, B, 222.2, 0, 1);
		c.prop("bench_wood", 226.5, B, 221.6, 0, 1);
		c.prop("flag_pole", 229.2, B, 222.4, 0, 1);

		for (int x : new int[] {220, 224, 228}) {
			Building.window(c, Window.TALL, x, C, Z1, Direction.SOUTH, s, x);
		}

		for (int z : new int[] {211, 216}) {
			Building.window(c, Window.TALL, X1, A, z, Direction.EAST, s, z);
			Building.window(c, Window.SHUTTERED, X1, B + 1, z, Direction.EAST, s, z);
		}

		// Up there: the balcony with its double door and two tall windows.
		Building.door(c, Door.DOUBLE, X1, C, 213, Direction.EAST, s, 7);
		Building.window(c, Window.TALL, X1, C, 210, Direction.EAST, s, 1);
		Building.window(c, Window.TALL, X1, C, 217, Direction.EAST, s, 1);
		Building.balcony(c, X1, C, 213, Direction.EAST, 9, 3, OsmaraBlocks.DRIFTWOOD);
		c.prop("upper_telescope", 233.4, C, 215.6, -90, 0);
		c.prop("planter", 232.7, C, 209.7, -90, 2);
		c.prop("chair_wood", 232.8, C, 216.4, -100, 2);
		Building.lamp(c, "lamp_wall", 232.5, C + 2.2, 211.5, -90, 0);
		c.mark("upper.balcony", 233.6, C, 213.6, -90);

		for (int x : new int[] {217, 222, 228}) {
			Building.window(c, Window.SHUTTERED, x, A + 1, Z0, Direction.NORTH, s, x);
			Building.window(c, Window.SMALL, x, C + 2, Z0, Direction.NORTH, s, x);
		}

		Building.window(c, Window.TALL, X0, A + 1, 212, Direction.WEST, s, 3);
		Building.window(c, Window.SHUTTERED, X0, B + 1, 212, Direction.WEST, s, 3);
		Building.window(c, Window.TALL, X0, C, 212, Direction.WEST, s, 3);
		c.prop("sign_board", 224.9, A + 3.2, 221.5, 0, 5);
		Building.lamp(c, "lantern_hung", 222.0, A + 3, 222.5, 0, 0);
		Building.lamp(c, "lantern_hung", 227.0, A + 3, 222.5, 0, 0);
		c.prop("bench_stone", 220.5, A, 221.6, 0, 1);
		c.prop("notices", 219.0, A + 1.4, 221.5, 0, 6);
		c.prop("crest_banner", 224.5, C + 1.6, 221.5, 0, 0);
		c.prop("bench_wood", 228.6, A, 221.6, 0, 0);
		c.mark("upper.hall.door", 224.0, A, 225.0, 180);
	}

	/** One long flight along the north wall, with a landing at the registry. */
	private static void stairs(Canvas c, Style s) {
		Building.stairs(c, OsmaraBlocks.DRIFTWOOD, null, null, 2, new int[] {X0 + 2, A, Z0 + 1}, new int[] {X0 + 8, B, Z0 + 1});
		Building.stairs(c, OsmaraBlocks.DRIFTWOOD, null, null, 2, new int[] {X0 + 10, B, Z0 + 1}, new int[] {X0 + 15, C, Z0 + 1});
		BlockState rail = OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState();
		Building.railing(c, rail, 0, new int[] {X0 + 1, B, Z0 + 3}, new int[] {X0 + 6, B, Z0 + 3});
		Building.railing(c, rail, 0, new int[] {X0 + 9, C, Z0 + 3}, new int[] {X0 + 13, C, Z0 + 3});
	}

	/** Below: where the town talks. A long table, benches on three sides, the old banner. */
	private static void council(At a) {
		a.p("table_long", 8.6, 0, 6.4, 0, 1).p("table_long", 11.2, 0, 6.4, 0, 2).p("chair_arm", 13.4, 0, 6.4, 90, 0);

		for (int i = 0; i < 4; i++) {
			a.p("chair_wood", 7.9 + i * 1.35, 0, 5.4, 0, i).p("chair_wood", 8.1 + i * 1.3, 0, 7.5, 180, i + 2);
		}

		a.p("desk_papers", 14.8, 0, 2.6, 90, 1).p("chair_wood", 13.8, 0, 2.6, -90, 2);
		a.p("cups", 9.0, 0.77, 6.5, 0, 0).p("books_stack", 10.8, 0.77, 6.3, 20, 0).p("plates", 11.8, 0.77, 6.5, 0, 1);
		a.p("bench_wood", 5.0, 0, 11.4, 180, 0).p("bench_wood", 12.8, 0, 11.4, 180, 0);
		a.l("stove_tiled", 0.6, 0, 8.4, -90, 1).p("settle", 3.2, 0, 7.0, 90, 2).p("rug_big", 9.9, 0.01, 6.4, 0, 0);
		a.p("map_wall", 15.5, 1.2, 5.9, 90, 1).p("clock_stand", 15.5, 0, 11.3, 90, 0).p("globe_sea", 14.9, 0, 9.8, 0, 0);
		a.p("chest", 1.0, 0, 4.4, -90, 2).p("poster", 0.5, 1.4, 6.0, -90, 5).p("coat_rack", 7.4, 0, 11.5, 180, 1);
		a.p("crest_banner", 9.4, 2.4, 2.7, 0, 0);
		a.l("lamp_oil_hung", 8.6, 3, 6.4, 0, 0).l("lamp_oil_hung", 12.0, 3, 6.4, 0, 1).l("lantern_hung", 3.0, 3, 5.0, 0, 0);
		a.p("mirror", 10.9, 0.6, 11.5, 180, 1);
		a.mark("upper.hall.mirror", 10.9, 0, 10.35, 0).mark("upper.hall.in", 9.6, 0, 9.4, 180).mark("upper.hall.seat", 13.4, 0, 6.4, 90);
	}

	/** Over it: births, boats, rations: shelves to the ceiling, two desks, one kept tidy. */
	private static void registry(At a) {
		for (int i = 0; i < 4; i++) {
			a.p("bookcase", 5.4, 0, 4.2 + i * 1.3, -90, i + 3).p("bookcase", 5.9, 0, 4.2 + i * 1.3, 90, i + 13);
		}

		a.p("bookcase", 0.5, 0, 6.0, -90, 21).p("bookcase", 0.5, 0, 7.3, -90, 22).p("shelf_books", 2.2, 1.2, 9.5, 180, 8).p("crate_open", 3.2, 0, 8.8, 180, 3).p("ladder_leaning", 1.2, 0, 9.6, 180, 1);
		a.p("desk_papers", 10.0, 0, 7.6, 90, 0).p("chair_wood", 8.9, 0, 7.6, -90, 2).p("desk_papers", 13.0, 0, 7.6, -90, 1).p("chair_wood", 14.2, 0, 7.6, 90, 1);
		a.p("cupboard", 15.5, 0, 9.9, 90, 4).p("photos", 15.5, 1.3, 5.6, 90, 2).p("kelp_pot", 15.2, 0, 11.4, 0, 0).p("map_wall", 8.2, 1.0, 0.5, 0, 2).p("notices", 9.0, 1.2, 11.5, 180, 9);
		a.p("basket", 9.8, 0, 9.4, 0, 3).p("books_stack", 7.3, 0, 5.0, 40, 1).p("books_stack", 7.2, 0, 8.4, 10, 2).p("radio", 13.1, 0.79, 7.1, -90, 0);
		a.l("lamp_oil_hung", 11.5, 2, 7.4, 0, 0).l("lantern_hung", 3.2, 2, 5.4, 0, 1).l("lamp_table", 9.9, 0.79, 8.2, 0, 0);
		a.mark("upper.registry", 11.5, 0, 9.6, 180);
	}

	/** On top: the speaker's room. He works, eats and sleeps here; everything looks to the window. */
	private static void speaker(At a) {
		a.p("rug_big", 11.8, 0.01, 6.0, 0, 1).p("rug_long", 2.6, 0.01, 7.6, 0, 2).p("rug_round", 7.6, 0.01, 6.4, 0, 0);
		a.p("desk_papers", 12.6, 0, 6.2, 90, 1).p("chair_arm", 11.3, 0, 6.2, -90, 1).p("books_stack", 12.7, 0.79, 5.6, 80, 0).l("lamp_table", 12.8, 0.79, 6.8, 0, 1);
		a.p("chair_wood", 14.2, 0, 7.6, 70, 2).p("chair_wood", 14.2, 0, 4.2, 110, 2);
		// Along the west wall his sofa with a blanket, never made up; a chest half packed for years.
		a.p("settle", 0.6, 0, 8.3, -90, 4).p("chest", 0.8, 0, 10.0, -90, 1).p("coat_rack", 0.5, 0, 3.4, -90, 3).p("table_low", 1.9, 0, 8.3, 90, 0).p("meal", 1.9, 0.43, 8.0, 90, 2).p("cups", 1.9, 0.43, 8.6, 0, 2);
		a.l("stove_iron", 8.2, 0, 10.9, 180, 1);
		a.p("map_wall", 4.2, 1.0, 0.5, 0, 0).p("bookcase", 5.8, 0, 0.5, 0, 31).p("shelf_shells", 7.2, 1.2, 0.5, 0, 2).p("clock_wall", 8.4, 1.8, 0.5, 0, 1);
		a.p("globe_sea", 8.6, 0, 4.4, 0, 0).p("photos", 15.5, 1.4, 8.4, 90, 5).p("drawings", 15.5, 1.3, 10.3, 90, 4).p("holo_table_off", 4.4, 0, 6.4, 0, 1);
		a.p("medicine_cabinet", 4.6, 1.3, 11.5, 180, 1).p("toy_boat", 14.9, 0, 11.2, 40, 0).p("cupboard", 10.6, 0, 11.4, 180, 2).p("crest_banner", 6.6, 3.4, 9.5 + 0.0, 180, 1);
		a.p("crate_small", 13.4, 0, 11.0, 0, 1).p("books_stack", 13.4, 0.55, 11.0, 0, 2).p("kelp_pot", 15.1, 0, 0.9, 0, 1);
		a.l("lamp_oil_hung", 12.4, 3, 6.0, 0, 0).l("lantern_hung", 3.4, 3, 6.6, 0, 0).l("lantern_hung", 7.4, 3, 7.4, 0, 1).l("lamp_floor", 1.0, 0, 6.4, -90, 2);
		a.mark("upper.tarn.desk", 11.3, 0, 7.3, -90).mark("upper.tarn.desk.seat", 11.39, 0, 6.2, -90).mark("upper.tarn.guest", 14.2, 0, 7.6, 70).mark("upper.tarn.in", 8.8, 0, 7.6, -90).mark("upper.tarn.sofa.seat", 0.8, 0, 8.3, -90);
	}
}
