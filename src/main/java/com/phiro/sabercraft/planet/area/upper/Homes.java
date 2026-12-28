package com.phiro.sabercraft.planet.area.upper;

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
 * Phase 34: the four houses of the upper town: 1 the tower of a map maker, 2 a family's house full of children, 3 a small house
 * full of instruments, 4 the shipowner's house, far too big for the one who is left in it.
 */
final class Homes {
	private static final BlockState BEAM = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();

	private Homes() {
	}

	static void build(Canvas c) {
		tower(c);
		family(c);
		musician(c);
		owner(c);
	}

	// --- 1: maps -------------------------------------------------------------------------------------------

	private static void tower(Canvas c) {
		double cx = 185.5;
		double cz = 211.5;
		int y = Town.HIGH;
		Style s = Style.stone(OsmaraBlocks.ROOF_SEA, 101).wall(Canvas.worn(101, 0.24F, OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE)).wood(OsmaraBlocks.BOATWOOD);
		c.disc(cx, y - 1, cz, 5.4, s.foot());
		c.disc(cx, y - 2, cz, 5.4, s.foot());

		for (int h = 0; h <= 11; h++) {
			boolean ceiling = h == 3 || h == 7;
			c.disc(cx, y + h, cz, 5.4, h == 0 || h == 11 ? Town.STONE : ceiling ? Canvas.mix(1, Blocks.END_STONE) : s.wall());
			c.disc(cx, y + h, cz, 4.4, ceiling ? Canvas.mix(1, OsmaraBlocks.DRIFTWOOD) : (a, b, d) -> Blocks.AIR.defaultBlockState());
		}

		c.disc(cx, y - 1, cz, 4.4, Canvas.mix(1, OsmaraBlocks.TILES_FLOOR));
		Building.spiral(c, 187, y, 209, 1, y + 8, OsmaraBlocks.DRIFTWOOD, BEAM);
		Building.cone(c, cx, y + 12, cz, 5.4, 10, s.gable().over(1));
		c.prop("weather_vane", cx, y + 22, cz, 60, 1);
		Building.door(c, Door.ARCH, 190, y, 211, Direction.EAST, s, 1);
		Building.window(c, Window.SHUTTERED, 185, y + 1, 216, Direction.SOUTH, s, 2);
		Building.window(c, Window.SMALL, 180, y + 1, 211, Direction.WEST, s, 3);
		Building.window(c, Window.SHUTTERED, 180, y + 5, 211, Direction.WEST, s, 3);
		Building.window(c, Window.SHUTTERED, 185, y + 5, 216, Direction.SOUTH, s, 3);

		for (int i = -1; i <= 1; i++) {
			Building.window(c, Window.TALL, 185 + i * 2, y + 8, 216, Direction.SOUTH, s, i + 4);
			Building.window(c, Window.TALL, 180, y + 8, 211 + i * 2, Direction.WEST, s, i + 5);
		}

		Building.window(c, Window.TALL, 185, y + 8, 206, Direction.NORTH, s, 6);
		// A narrow gallery outside the top room, towards the harbour.
		c.clear(190, y + 8, 212, 190, y + 9, 212);
		c.set(190, y + 8, 212, OsmaraBlocks.BOATWOOD.door(Direction.WEST, false, true));
		c.set(190, y + 9, 212, OsmaraBlocks.BOATWOOD.door(Direction.WEST, true, true));
		Building.balcony(c, 190, y + 8, 212, Direction.EAST, 3, 2, OsmaraBlocks.DRIFTWOOD);
		c.prop("dish", 191.6, y + 8, 213.2, -60, 2);

		At a = new At(c, cx, y, cz);
		// Ground: he cooks standing, between rolls of maps.
		a.l("stove_small", -2.4, 0, -2.9, 0, 0).p("counter_1", -3.7, 0, -1.0, -90, 1).p("sink", -3.7, 0, 0.1, -90, 0).p("table_round", -0.9, 0, 1.4, 0, 0).p("chair_wood", -1.9, 0, 1.6, -90, 1).p("meal", -1.1, 0.77, 1.4, 90, 0);
		a.p("shelf_jars", -4.4 + 0.5, 1.4, -1.0, -90, 5).p("coat_rack", 3.0, 0, 2.6, 135, 2).p("barrel", 1.4, 0, 3.4, 0, 1).p("books_stack", -0.4, 0.77, 1.1, 30, 1).p("rug_round", -0.8, 0.01, 1.3, 0, 0);
		a.l("lantern_hung", -0.9, 2, 1.4, 0, 2).mark("upper.house1.in", 1.6, 0, 1.0, 90).mark("upper.house1.table.seat", -1.9, 0, 1.6, -90);
		// Middle: a bed under charts.
		At b = a.up(4);
		b.p("bed_wood", -2.6, 0, 1.4, 0, 1).p("table_side", -1.4, 0, 0.6, 0, 1).l("lamp_table", -1.4, 0.62, 0.6, 0, 1).p("wardrobe", 0.4, 0, 3.9, 180, 0).p("map_wall", -3.6, 1.2, -1.4, -90, 2).p("chest", -1.0, 0, -3.2, 0, 1).p("clock_wall", -0.6, 1.4, -3.9, 0, 0);
		b.p("rug_round", -0.6, 0.01, 1.6, 0, 1).p("books_stack", -3.2, 0, -0.4, 60, 2).p("picture", 1.4, 1.2, 3.8, 160, 3).l("lantern_hung", 1.2, 2, 1.4, 0, 0);
		b.mark("upper.house1.bed", -2.6, 0.55, 1.4, 0);
		// Top: the world as it was. Light from all sides.
		At t = a.up(8);
		t.p("table_long", -1.4, 0, 1.2, 90, 2).p("globe_sea", -3.0, 0, -1.6, 0, 0).p("upper_telescope", 0.2, 0, 3.0, 0, 0).p("upper_telescope", -3.2, 0, 2.2, 60, 0).p("desk_papers", -0.6, 0, -2.9, 180, 0).p("stool", -0.6, 0, -1.7, 180, 1);
		t.p("map_wall", 3.1, 1.0, 2.6, 135, 0).p("books_stack", -1.4, 0.77, 0.4, 0, 0).p("shells", -1.3, 0.77, 2.0, 0, 1).p("basket", 2.2, 0, 3.0, 0, 3).l("lantern", -1.4, 0.77, 1.4, 0, 0).l("lamp_oil_hung", 0.0, 4, 0.0, 0, 1);
		t.p("sign_scratch", -3.9, 0.3, 0.0, -90, 1).mark("find.upper.3", -2.6, 0, -0.4, 90).mark("upper.house1.maps", 0.2, 0, 1.4, 90);
		c.mark("upper.house1.door", 192.6, y, 211.5, 90);
		c.zone("in.upper.house1", 181, y - 0.5, 207, 190, y + 13, 216, true);
		Building.street(c, Building.Street.UPPER, 1.6, 31, new double[] {192.4, y, 211.5}, new double[] {192.6, y, 212.5}, new double[] {192.6, y, 217});
		c.prop("planter", 191.6, y, 209.4, 90, 0);
		c.prop("rock_cluster", 181.0, y, 206.0, 0, 3);
		c.prop("salt_plant", 187.6, y, 217.2, 0, 5);
		Building.lamp(c, "lamp_wall", 191.5, y + 1.6, 213.4, -90, 0);
	}

	// --- 2: children ---------------------------------------------------------------------------------------

	private static void family(Canvas c) {
		int x0 = 195;
		int x1 = 202;
		int z0 = 211;
		int z1 = 224;
		int y = Town.HIGH;
		Style s = Style.plaster(OsmaraBlocks.PLASTER_ROSE, OsmaraBlocks.ROOF_SEA, 111);
		int top = Building.shell(c, x0, y, z0, x1, z1, s, 3, 3);
		Building.gable(c, x0, top, z0, x1, z1, Direction.Axis.Z, s.gable().over(1).holes(0.02));
		Building.dormer(c, x1 - 1, top + 1, 215, Direction.EAST, s);
		Building.dormer(c, x1 - 1, top + 1, 221, Direction.EAST, s);
		Building.chimney(c, 198, top + 1, 212, 6, s, 1);
		Building.door(c, Door.PORCH, x0, y, 219, Direction.WEST, s, 1);
		Building.window(c, Window.WIDE, x0, y + 1, 215, Direction.WEST, s, 2);
		Building.window(c, Window.SHUTTERED, x0, y + 5, 214, Direction.WEST, s, 3);
		Building.window(c, Window.SHUTTERED, x0, y + 5, 221, Direction.WEST, s, 4);
		Building.window(c, Window.BAY, x1, y + 1, 220, Direction.EAST, s, 5);
		Building.window(c, Window.SHUTTERED, x1, y + 1, 214, Direction.EAST, s, 6);
		Building.window(c, Window.WIDE, x1, y + 5, 217, Direction.EAST, s, 7);
		Building.window(c, Window.SHUTTERED, 198, y + 1, z1, Direction.SOUTH, s, 8);
		Building.window(c, Window.WIDE, 198, y + 5, z1, Direction.SOUTH, s, 9);
		Building.window(c, Window.ROUND, 198, top + 1, z1, Direction.SOUTH, s, 1);
		Building.window(c, Window.SMALL, 197, y + 1, z0, Direction.NORTH, s, 9);
		Building.weather(c, x0, y, z0, x1, top + 5, z1, 0.4, 3);
		Building.skirt(c, x0, y, z0, x1, z1, 6, 5);
		Building.stairs(c, OsmaraBlocks.DRIFTWOOD, null, null, 1, new int[] {201, y, 218}, new int[] {201, y + 4, 213});
		Building.railing(c, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 0, new int[] {200, y + 4, 214}, new int[] {200, y + 4, 218}, new int[] {201, y + 4, 218});

		At a = new At(c, x0 + 1, y, z0 + 1);
		// The kitchen: everything hangs, stands, boils at once.
		a.l("stove_iron", 2.4, 0, 0.55, 0, 2).p("counter_2", 0.99, 0, 0.5, 0, 2).p("sink", 4.0, 0, 0.5, 0, 1).p("pots_hung", 0.9, 1.4, 0.5, 0, 1).p("shelf_jars", 4.2, 1.5, 0.5, 0, 2).p("cupboard", 0.5, 0, 6.0, -90, 1);
		a.p("table_long", 2.3, 0, 5.0, 90, 1).p("chair_wood", 1.4, 0, 4.4, -90, 0).p("chair_wood", 1.4, 0, 5.6, -90, 1).p("bench_wood", 3.3, 0, 5.0, 90, 0).p("stool", 2.3, 0, 6.9, 180, 1);
		a.p("soup_pot", 2.3, 0.77, 4.5, 0, 0).p("plates", 2.2, 0.77, 5.4, 0, 2).p("bread", 2.4, 0.77, 5.9, 40, 0).p("vines_hung", 5.2, 2, 1.2, 0, 3).p("basket", 5.4, 0, 1.6, 0, 1).p("sack_open", 0.6, 0, 2.2, 0, 4);
		a.p("settle", 1.6, 0, 11.4, 180, 1).p("rug_big", 2.8, 0.01, 9.6, 0, 1).p("toy_blocks", 3.4, 0, 9.4, 20, 0).p("doll", 1.2, 0.47, 11.3, 170, 0).p("coat_rack", 0.5, 0, 9.6, -90, 6).p("cradle", 4.8, 0, 11.0, 140, 1).p("wash_tub", 5.2, 0, 3.2, 90, 1);
		a.p("toy_boat", 2.4, 0, 10.0, 70, 6).p("drawings", 0.5, 1.0, 4.9, -90, 3).p("photos", 5.0, 1.2, 11.5, 180, 1);
		a.l("lamp_oil_hung", 2.3, 2, 5.0, 0, 0).l("lantern_hung", 2.8, 2, 10.0, 0, 2);
		a.mark("upper.house2.in", 2.6, 0, 8.4, 0).mark("upper.house2.table.seat", 2.3, 0, 6.9, 180).mark("upper.house2.stove", 2.4, 0, 1.8, 180);
		// Above: two bunks and a small bed by the south window, the parents over the kitchen.
		At b = a.up(4);
		b.p("bed_bunk", 0.6, 0, 9.9, 180, 2).p("bed_child", 2.6, 0, 10.7, 180, 3).p("bed_bunk", 5.4, 0, 9.9, 180, 5).p("rug_round", 3.0, 0.01, 8.4, 0, 1).p("toy_blocks", 3.6, 0, 8.2, 0, 1).p("doll", 2.6, 0.5, 11.2, 180, 5).p("chest", 1.0, 0, 7.6, -90, 0);
		b.p("drawings", 5.5, 1.2, 7.9, 90, 8).p("shelf_shells", 0.5, 1.2, 7.8, -90, 3).p("toy_boat", 4.2, 0, 9.2, 0, 7).p("poster", 2.0, 1.2, 11.5, 180, 6);
		b.p("screen", 1.0, 0, 5.4, 0, 1).p("bed_wood", 1.4, 0, 1.9, 0, 0).p("wardrobe", 3.6, 0, 0.5, 0, 2).p("chest_drawers", 0.5, 0, 4.2, -90, 2).p("mirror", 0.5, 1.1, 4.2, -90, 1).p("airer", 3.0, 0, 4.2, 30, 2);
		b.l("lamp_table", 0.5, 0.96, 4.4, 0, 0).l("lantern_hung", 3.0, 2, 9.0, 0, 1);
		b.mark("upper.house2.bed", 1.4, 0.55, 1.9, 0).mark("upper.house2.kids", 3.0, 0, 7.4, 0);
		c.mark("upper.house2.door", 193.2, y, 219.5, 90);
		c.zone("in.upper.house2", x0, y - 0.5, z0, x1 + 1, top + 5, z1 + 1, true);
		// Behind the house the washing, a hutch, herbs in boxes.
		Building.span(c, "span_laundry", 194.4, y + 3.4, 212.0, 191.4, y + 3.2, 206.6, 4);
		c.fill(191, y, 206, 191, y + 3, 206, OsmaraBlocks.DRIFTWOOD.fence);
		c.prop("planter", 196.6, y, 225.6, 0, 0);
		c.prop("planter", 199.4, y, 225.6, 0, 2);
		c.prop("wash_tub", 196.4, y, 209.6, 20, 0);
		c.prop("toy_boat", 194.2, y, 216.4, 0, 9);
		c.prop("tree_wind", 199.0, y, 207.6, 0, 14);
		c.prop("bench_wood", 200.4, y, 209.8, 180, 2);
		Building.lamp(c, "lamp_street", 194.3, y, 226.6, 0, 6);
	}

	// --- 3: music ------------------------------------------------------------------------------------------

	private static void musician(Canvas c) {
		int x0 = 179;
		int x1 = 188;
		int z0 = 241;
		int z1 = 249;
		int y = Town.LOW;
		Style s = Style.plaster(OsmaraBlocks.PLASTER_BLUE, OsmaraBlocks.ROOF_SEA, 121).wood(OsmaraBlocks.DRIFTWOOD).post(Blocks.STRIPPED_WARPED_STEM.defaultBlockState());
		int top = Building.shell(c, x0, y, z0, x1, z1, s, 3);
		// One room up to the rafters, a sleeping loft over its west end.
		c.clear(x0 + 4, top - 1, z0 + 1, x1 - 1, top - 1, z1 - 1);
		Building.gable(c, x0, top, z0, x1, z1, Direction.Axis.X, s.gable().over(1));

		for (int z = z0 + 1; z < z1; z++) {
			c.set(x0 + 4, top - 1, z, Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), Direction.Axis.Z));

			if (z != z1 - 1) {
				c.set(x0 + 4, top, z, OsmaraBlocks.DRIFTWOOD.fence);
			}
		}

		Building.ladder(c, x0 + 5, y, z1 - 1, Direction.NORTH, top - 1);
		Building.door(c, Door.HOOD, x1, y, 244, Direction.EAST, s, 1);
		Building.window(c, Window.BAY, 184, y + 1, z0, Direction.NORTH, s, 1);
		Building.window(c, Window.SHUTTERED, x1, y + 1, 247, Direction.EAST, s, 2);
		Building.window(c, Window.WIDE, 185, y + 1, z1, Direction.SOUTH, s, 3);
		Building.window(c, Window.ROUND, x0, top, 245, Direction.WEST, s, 4);
		Building.window(c, Window.SMALL, x0, y + 1, 246, Direction.WEST, s, 4);
		Building.window(c, Window.ROUND, x1, top, 245, Direction.EAST, s, 4);
		Building.chimney(c, 181, top + 1, z0 + 1, 6, s, 4);
		Building.weather(c, x0, y, z0, x1, top + 4, z1, 0.5, 9);
		Building.skirt(c, x0, y, z0, x1, z1, 6, 2);

		At a = new At(c, x0 + 1, y, z0 + 1);
		a.p("harmonium", 7.5, 0, 6.0, 90, 0).p("stool", 6.5, 0, 6.0, -90, 1).p("music_drum", 6.6, 0, 6.8 - 0.1, 0, 0).p("lute", 4.4, 0, 0.7, 10, 0).p("lute", 5.4, 1.2, 6.5, 180, 1).p("accordion", 4.8, 0.44, 3.6, 60, 1);
		a.p("chair_arm", 5.0, 0, 2.6, -40, 1).p("table_low", 4.8, 0, 3.6, 20, 0).p("rug_big", 5.4, 0.01, 3.8, 0, 2).p("shelf_books", 7.5, 1.2, 0.7 + 0.2, 90, 6).p("picture", 7.5, 1.2, 4.4, 90, 2).p("photos", 3.0, 1.2, 6.5, 180, 4);
		a.l("stove_tiled", 1.5, 0, 0.6, 0, 0).p("counter_1", 0.5, 0, 2.5, -90, 3).p("sink", 0.5, 0, 3.5, -90, 0).p("cupboard", 0.5, 0, 5.8, -90, 3).p("table_side", 2.4, 0, 3.2, 0, 3).p("chair_wood", 2.4, 0, 4.1, 180, 2).p("meal", 2.4, 0.62, 3.3, 0, 3);
		a.p("music_drum", 6.9, 0, 0.8, 0, 2).p("music_drum", 0.8, 0, 7.0, 0, 1).p("books_stack", 7.3, 0, 2.6, 0, 2);
		a.l("lamp_floor", 4.0, 0, 5.4, 0, 1).l("lantern_hung", 2.0, 2, 3.6, 0, 0);
		a.mark("upper.house3.in", 4.6, 0, 5.0, 180).mark("upper.house3.table.seat", 2.4, 0, 4.1, 180).mark("upper.house3.harmonium.seat", 6.5, 0, 6.0, -90).mark("upper.house3.chair.seat", 5.06, 0, 2.67, -40);
		At b = new At(c, x0 + 1, top, z0 + 1);
		b.p("bed_wood", 1.4, 0, 2.2, 0, 2).p("chest", 2.4, 0, 4.6, 90, 1).p("books_stack", 0.6, 0, 4.2, 0, 1).l("lantern", 0.6, 0, 3.6, 0, 2).p("rug_long", 1.5, 0.01, 4.8, 90, 2);
		b.mark("upper.house3.bed", 1.4, 0.55, 2.2, 0);
		c.mark("upper.house3.door", 190.4, y, 244.5, 90);
		c.zone("in.upper.house3", x0, y - 0.5, z0, x1 + 1, top + 5, z1 + 1, true);
		// Outside a chair by the door, bells he tunes, a bed of samphire.
		c.prop("chair_wood", 189.6, y, 246.6, -80, 1);
		c.prop("buoys_hung", 189.5, y + 1.4, 243.0, -90, 1);
		c.prop("salt_plant", 189.6, y, 242.2, 0, 2);
		c.prop("salt_plant", 182.0, y, 250.6, 0, 7);
		c.prop("barrel_open", 189.6, y, 248.6, 0, 0);
		c.prop("tamarisk", 177.0, y, 244.0, 0, 7);
		c.prop("tide_bell_small", 183.6, y, 253.2, 0, 1);
		c.prop("crate_open", 185.4, y, 252.6, 20, 2);
	}

	// --- 4: the owner ----------------------------------------------------------------------------------------

	private static void owner(Canvas c) {
		int x0 = 219;
		int x1 = 232;
		int z0 = 247;
		int z1 = 259;
		int y = Town.LOW;
		Style s = Style.stone(OsmaraBlocks.ROOF_SEA, 131).floor(Canvas.mix(2, OsmaraBlocks.BOATWOOD));
		Style up = Style.plaster(OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.ROOF_SEA, 132);
		int first = Building.shell(c, x0, y, z0, x1, z1, s, 4);
		int top = Building.storey(c, x0, first, z0, x1, z1, up, 4);
		// His last ship is the roof, its bow over the edge of the hill.
		Building.hullRoof(c, x0, top, z0, x1, z1, Direction.Axis.X, 7, 3, (px, py, pz) -> {
			// Her old colours: a teal band along the rail, white above; some plates were changed, whole plates.
			float r = Noise.hash(Math.floorDiv(px, 3), py, pz, 288);
			return Canvas.state(py < top + 1 ? OsmaraBlocks.HULL_TEAL : r < 0.09 ? OsmaraBlocks.HULL_GREY : r < 0.12 ? OsmaraBlocks.HULL_RUST : OsmaraBlocks.HULL_WHITE);
		}, OsmaraBlocks.STEEL, BEAM);
		Building.chimney(c, 221, top, z0 + 2, 9, s, 1);
		// The front looks to the lane in the west: steps, two pillars, a great door.
		Building.door(c, Door.DOUBLE, x0, y, 253, Direction.WEST, s, 1);
		Building.pillar(c, x0 - 2, y, 250, 4, OsmaraBlocks.MASONRY, false);
		Building.pillar(c, x0 - 2, y, 255, 4, OsmaraBlocks.MASONRY, false);
		c.fill(x0 - 2, y + 4, 249, x0 - 1, y + 4, 256, Blocks.END_STONE);
		c.fill(x0 - 2, y + 5, 249, x0 - 2, y + 5, 256, OsmaraBlocks.MASONRY.wall);
		c.set(x0 - 1, y + 5, 249, OsmaraBlocks.MASONRY.wall);
		c.set(x0 - 1, y + 5, 256, OsmaraBlocks.MASONRY.wall);
		c.fill(x0 - 3, y - 1, 249, x0 - 1, y - 1, 256, Town.PAVING);
		Building.door(c, Door.PLAIN, x0, first, 253, Direction.WEST, up, 2);

		for (int z : new int[] {249, 257}) {
			Building.window(c, Window.TALL, x0, y, z, Direction.WEST, s, z);
			Building.window(c, Window.SHUTTERED, x0, first + 1, z, Direction.WEST, up, z);
		}

		for (int x : new int[] {222, 225, 229}) {
			Building.window(c, x == 225 ? Window.BOARDED : Window.TALL, x, y + (x == 225 ? 1 : 0), z1, Direction.SOUTH, s, x);
			Building.window(c, Window.SHUTTERED, x, first + 1, z1, Direction.SOUTH, up, x);
			Building.window(c, x == 229 ? Window.BOARDED : Window.SHUTTERED, x, first + 1, z0, Direction.NORTH, up, x);
		}

		Building.window(c, Window.BAY, x1, y + 1, 253, Direction.EAST, s, 4);
		Building.window(c, Window.ROUND, x1, first + 1, 253, Direction.EAST, up, 4);
		Building.window(c, Window.SHUTTERED, x1, first + 1, 249, Direction.EAST, up, 5);
		Building.window(c, Window.SHUTTERED, x1, first + 1, 257, Direction.EAST, up, 5);
		Building.window(c, Window.BARRED, 222, y + 1, z0, Direction.NORTH, s, 5);
		Building.weather(c, x0, y, z0, x1, top, z1, 0.55, 12);
		Building.skirt(c, x0, y, z0, x1, z1, 6, 8);

		// Below: a hall with the stair, the dining room to the sea, a kitchen he hardly uses.
		c.fill(224, y, z0 + 1, 224, y + 3, z1 - 1, s.wall());
		c.fill(x0 + 1, y, 250, 223, y + 3, 250, s.wall());
		Building.arch(c, 224, y, 254, Direction.EAST, 3, 3, 1, OsmaraBlocks.MASONRY);
		c.clear(222, y, 250, 222, y + 1, 250);
		Building.stairs(c, OsmaraBlocks.DRIFTWOOD, null, null, 1, new int[] {220, y, 252}, new int[] {220, y + 5, 258});
		Building.railing(c, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 0, new int[] {221, first, 252}, new int[] {221, first, 257});

		At k = new At(c, x0 + 1, y, z0 + 1);
		k.l("stove_iron", 1.8, 0, 0.55, 0, 0).p("counter_1", 3.4, 0, 0.5, 0, 0).p("cupboard", 0.5, 0, 1.2, -90, 0).p("soup_pot", 3.4, 0.92, 0.5, 0, 1);
		k.p("coat_rack", 3.5, 0, 7.6, 90, 0).p("clock_stand", 3.5, 0, 3.6, 90, 1).p("chest", 3.4, 0, 9.4, 90, 2).p("rug_long", 1.8, 0.01, 6.6, 0, 0).p("picture", 3.5, 1.4, 9.4, 90, 5);
		k.l("lantern_hung", 2.4, 3, 6.4, 0, 0);
		// The table for twelve, laid for one.
		At d = new At(c, 225, y, z0 + 1);

		for (int i = 0; i < 3; i++) {
			d.p("table_long", 3.4, 0, 2.6 + i * 2.6, 90, 3);
		}

		for (int i = 0; i < 5; i++) {
			d.p("chair_wood", 2.4, 0, 1.9 + i * 1.6, -90, 2);

			if (i != 1) {
				d.p("chair_wood", 4.4, 0, 1.9 + i * 1.6, 90, 2);
			}
		}

		d.p("chair_arm", 3.4, 0, 9.8, 180, 1).p("meal", 3.4, 0.77, 8.6, 0, 1).p("cups", 3.8, 0.77, 8.4, 0, 2).l("candles", 3.4, 0.77, 7.4, 0, 1).p("fruit_bowl", 3.4, 0.77, 4.4, 0, 0).p("photos", 2.0, 1.4, 0.5, 0, 6);
		d.p("covered_chair", 0.9, 0, 9.9, -140, 1).p("covered_big", 1.6, 0, 0.7, 0, 1).p("covered_big", 5.6, 0, 10.2, 180, 0).p("crest_banner", 5.0, 2.2, 0.5, 0, 0).p("figurehead", 0.5, 1.4, 4.2, -90, 2).p("rug_big", 3.4, 0.005, 4.6, 90, 0);
		d.l("lamp_oil_hung", 3.4, 3, 5.4, 0, 1);
		d.mark("upper.house4.table.seat", 3.4, 0, 9.71, 180).mark("upper.house4.in", 1.4, 0, 7.6, -90);
		c.mark("upper.house4.hall", 222.4, y, 254.0, 90);
		// Above: one half lived in, one half under sheets.
		c.fill(226, first, z0 + 1, 226, first + 3, z1 - 1, up.wall());
		c.clear(226, first, 253, 226, first + 1, 253);
		At u = new At(c, x0 + 1, first, z0 + 1);
		u.p("covered_big", 1.4, 0, 0.7, 0, 3).p("covered_chair", 4.6, 0, 1.0, 20, 2).p("covered_chair", 5.4, 0, 2.2, 80, 3).p("cradle", 3.2, 0, 1.0, 0, 2).p("chest", 5.2, 0, 8.9, 90, 0).p("covered_big", 4.0, 0, 10.4, 180, 4).p("crate_stack", 2.6, 0, 3.0, 0, 0).p("mirror", 5.5, 1.0, 8.4, 90, 0);
		u.l("lantern_hung", 3.6, 3, 5.6, 0, 1);
		At v = new At(c, 227, first, z0 + 1);
		v.p("bed_wood", 1.4, 0, 1.4, 0, 1).p("wardrobe", 3.4, 0, 0.5, 0, 1).p("desk_papers", 4.0, 0, 8.2, -90, 1).p("chair_arm", 2.8, 0, 8.2, -90, 2).p("bookcase", 0.5, 0, 7.6, -90, 12).p("bookcase", 0.5, 0, 8.9, -90, 13).p("map_wall", 1.6, 1.0, 10.5, 180, 0);
		v.p("table_side", 2.4, 0, 0.7, 0, 0).l("lamp_table", 2.4, 0.62, 0.7, 0, 2).p("names_ship", 2.6, 1.2, 5.4, 90, 0).p("rug_big", 2.6, 0.01, 5.6, 0, 1).p("upper_telescope", 4.2, 0, 5.4, -90, 0).p("photos", 0.5, 1.3, 2.4, -90, 8).p("shelf_shells", 3.4, 1.3, 10.5, 180, 4);
		v.l("lamp_floor", 0.9, 0, 6.2, -90, 0);
		v.mark("upper.house4.bed", 1.4, 0.55, 1.4, 0).mark("upper.house4.study", 2.8, 0, 7.2, -90);
		// The ladder to the hold of the hull: his cargo, his last flag.
		Building.ladder(c, 225, first, 258, Direction.WEST, top - 1);
		At h = new At(c, x0 + 1, top, z0 + 1);
		h.p("crate_stack", 8.0, 0, 3.0, 20, 1).p("rope_coil", 6.0, 0, 7.6, 0, 1).p("tarp_heap", 10.0, 0, 5.4, 90, 1).p("figurehead", 11.4, 0.4, 5.5, 90, 1).p("chest", 9.6, 0, 8.4, 160, 2).p("hammock", 5.4, 0.6, 4.4, 0, 0);
		h.l("lantern", 8.6, 0, 6.2, 0, 1).mark("find.upper.6", 8.8, 0, 7.0, -90).mark("upper.house4.hold", 6.6, 0, 5.6, -90);
		c.mark("upper.house4.door", 215.8, y, 253.0, -90);
		c.zone("in.upper.house4", x0, y - 0.5, z0, x1 + 1, top + 7, z1 + 1, true);
		c.prop("salt_plant", 217.6, y, 248.6, 0, 0);
		c.prop("salt_plant", 217.6, y, 257.6, 0, 5);
		c.prop("salt_plant", 218.4, y, 258.4, 0, 11);
		c.prop("anchor_big", 226.4, y, 245.4, 60, 0);
		Building.lamp(c, "lamp_wall", 218.5, y + 2.0, 251.6, 90, 0);
		Building.lamp(c, "lamp_wall", 218.5, y + 2.0, 256.4, 90, 1);
	}
}
