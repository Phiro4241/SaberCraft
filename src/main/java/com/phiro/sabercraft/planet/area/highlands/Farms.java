package com.phiro.sabercraft.planet.area.highlands;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Door;
import com.phiro.sabercraft.planet.Building.Street;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.upper.At;
import com.phiro.sabercraft.planet.area.upper.Land;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.AABB;

/**
 * Phase 34: the homesteads in the wind: a long house of stone with a ship's end, an old people's house, a great barn under a
 * hull, three wind mills that lift water, terraces of salt grass and kale, pens, racks full of drying kelp. Feet: the yard 108.
 */
final class Farms {
	static final int YARD = 108;
	private static final Paint STONE = Canvas.worn(201, 0.22F, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE_BAND, OsmaraBlocks.SHELFSTONE, Blocks.END_STONE);
	private static final BlockState BEAM = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();

	private final Canvas c;

	private Farms(Canvas c) {
		this.c = c;
	}

	static void build(Canvas c) {
		Farms farms = new Farms(c);
		farms.land();
		farms.ways();
		farms.longHouse();
		farms.oldHouse();
		farms.barn();
		farms.shed();
		farms.mills();
		farms.yard();
		farms.fields();
		farms.pens();
		farms.kelp();
		farms.nets();
	}

	private void land() {
		Land land = new Land(this.c, 60, 84, 182, 184);
		land.flat(Land.rect(88, 106, 146, 143), YARD, 5, null);
		// Three steps of fields down to the south, held by low walls.
		land.flat(Land.rect(114, 146, 152, 154), YARD, 3, null);
		land.flat(Land.rect(110, 156, 150, 164), YARD - 1, 2, null);
		land.flat(Land.rect(106, 166, 146, 173), YARD - 2, 3, null);
		land.flat(Land.rect(76, 148, 100, 166), YARD - 0.5, 5, null);
		land.lay();
	}

	/** A turned hull's skin: a band of paint along what was its rail, planks above it, patches where somebody mended them. */
	private static Paint strakes(int foot, int band, Object rail, Object skin, Object patch) {
		return (x, y, z) -> Canvas.state(y < foot + band - 1 ? rail : Noise.hash(Math.floorDiv(x, 3), y, Math.floorDiv(z, 3), 287) < 0.07 ? patch : skin);
	}

	/** The yard and the tracks: before anything stands on them. */
	private void ways() {
		Canvas c = this.c;
		int y = YARD;

		Building.street(c, Street.TRACK, 2, 51, new double[] {112.5, 121}, new double[] {113, 126});
		Building.street(c, Street.TRACK, 1.8, 52, new double[] {112, 124}, new double[] {99.5, 112 + 17});
		Building.street(c, Street.TRACK, 1.8, 53, new double[] {130, 107}, new double[] {126, 101}, new double[] {122.5, 97.5});
		Building.street(c, Street.TRACK, 1.8, 54, new double[] {122.5, 97.5}, new double[] {110, 101}, new double[] {98.5, 101});
		Building.street(c, Street.TRACK, 1.8, 55, new double[] {126, 101}, new double[] {140, 106}, new double[] {151, 104});
		Building.street(c, Street.TRACK, 1.4, 56, new double[] {130, 107}, new double[] {131.8, 110}, new double[] {131.6, 117.5}, new double[] {129.5, 120.5}, new double[] {127, 123});
		Building.street(c, Street.TRACK, 2, 59, new double[] {105, 108, 122}, new double[] {98, 108, 119}, new double[] {96.6, 108, 109}, new double[] {98.5, 109, 103}, new double[] {98.5, 109, 100});
		Building.street(c, Street.TRACK, 1.8, 57, new double[] {130, 108, 135}, new double[] {140, 108, 136.6}, new double[] {150, 108, 136}, new double[] {152.4, 109, 129}, new double[] {152.5, 109, 118});
		Building.street(c, Street.TRACK, 1.6, 58, new double[] {98, 129.5}, new double[] {88, 126}, new double[] {86.6, 121}, new double[] {74, 110}, new double[] {73.4, 101});

		for (int x = 100; x <= 129; x++) {
			for (int z = 119; z <= 137; z++) {
				double r = Math.hypot((x + 0.5 - 115.0) / 1.5, z + 0.5 - 127.5) + 1.6 * (Noise.hash(x / 2, z / 2, 1, 85) - 0.5);

				if (r < 9.0) {
					Object of = r < 2.6 ? OsmaraBlocks.SHELFSTONE_BAND : Noise.hash(x, z, 2, 85) < 0.35 ? OsmaraBlocks.SHELL_GRIT : Noise.hash(x, z, 3, 85) < 0.3 ? OsmaraBlocks.SHELFSTONE : OsmaraBlocks.ROAD;
					c.set(x, y - 1, z, Canvas.state(of));
					c.air(x, y, z);
				}
			}
		}
	}

	// --- The long house ------------------------------------------------------------------------------------

	private void longHouse() {
		Canvas c = this.c;
		int x0 = 100;
		int x1 = 120;
		int z0 = 110;
		int z1 = 117;
		int y = YARD;
		Style s = Style.stone(OsmaraBlocks.ROOF_SEA, 211).wall(STONE).floor((x, yy, z) -> Canvas.state(yy < y ? OsmaraBlocks.SHELFSTONE_BAND : OsmaraBlocks.DRIFTWOOD)).wood(OsmaraBlocks.BOATWOOD);
		int top = Building.shell(c, x0, y, z0, x1, z1, s, 3);
		// No ceiling over the big room: one sees the beams and the boards under the turf.
		c.clear(108, top - 1, z0 + 1, x1 - 1, top - 1, z1 - 1);

		for (int x = 109; x < x1; x += 3) {
			c.fill(x, top - 1, z0 + 1, x, top - 1, z1 - 1, Building.axis(BEAM, Direction.Axis.Z));
		}

		// The end towards the harbour is the stern half of a ship.
		Style h = Style.hull(OsmaraBlocks.HULL_TEAL, 212).floor((x, yy, z) -> Canvas.state(OsmaraBlocks.DRIFTWOOD));
		int hx0 = 121;
		int hx1 = 128;
		int hz0 = 108;
		int hz1 = 119;
		int htop = Building.shell(c, hx0, y, hz0, hx1, hz1, h, 3);
		Building.hullRoof(c, hx0, htop, hz0, hx1, hz1, Direction.Axis.Z, 5, 3, strakes(htop, 3, OsmaraBlocks.HULL_TEAL, OsmaraBlocks.HULL_WHITE, OsmaraBlocks.HULL_RUST), OsmaraBlocks.STEEL, BEAM);
		c.clear(120, y, 113, 121, y + 1, 113);
		c.set(120, y + 2, 113, Building.axis(BEAM, Direction.Axis.Z));
		c.set(120, y, 113, OsmaraBlocks.DRIFTWOOD.door(Direction.EAST, false, true));
		c.set(120, y + 1, 113, OsmaraBlocks.DRIFTWOOD.door(Direction.EAST, true, true));

		Building.door(c, Door.PORCH, 112, y, z1, Direction.SOUTH, s, 1);
		Building.window(c, Window.WIDE, 116, y + 1, z1, Direction.SOUTH, s, 2);
		Building.window(c, Window.SHUTTERED, 109, y + 1, z1, Direction.SOUTH, s, 3);
		Building.window(c, Window.SHUTTERED, 104, y + 1, z1, Direction.SOUTH, s, 4);
		Building.window(c, Window.SMALL, 102, y + 1, z1, Direction.SOUTH, s, 4);
		Building.window(c, Window.SMALL, 111, y + 1, z0, Direction.NORTH, s, 5);
		Building.window(c, Window.SMALL, 117, y + 1, z0, Direction.NORTH, s, 5);
		Building.window(c, Window.SMALL, x0, y + 1, 113, Direction.WEST, s, 5);
		Building.window(c, Window.BAY, hx1, y + 1, 113, Direction.EAST, h, 6);
		Building.window(c, Window.PORTHOLE, 124, y + 1, hz1, Direction.SOUTH, h, 1);
		Building.window(c, Window.PORTHOLE, 126, y + 1, hz1, Direction.SOUTH, h, 2);
		Building.window(c, Window.ROUND, 124, y + 1, hz0, Direction.NORTH, h, 3);
		Turf.roof(c, x0, top, z0, x1, z1, Direction.Axis.X, 0.62, STONE, true);
		Building.chimney(c, 114, top + 1, z0 + 1, 5, s, 1);
		Building.weather(c, hx0, y, hz0, hx1, htop, hz1, 0.5, 14);
		Building.skirt(c, x0, y, z0, hx1, z1, 5, 15);
		c.prop("planter", 116.6, y, z1 + 1.7, 0, 0);
		c.prop("bench_wood", 108.6, y, z1 + 1.8, 0, 1);
		c.prop("tool_rack", 105.9, y + 1.3, z1 + 1.5, 0, 5);
		Building.lamp(c, "lamp_wall", 114.3, y + 1.7, z1 + 1.5, 0, 0);
		Building.lamp(c, "lamp_cage", 122.5, y + 1.8, hz1 + 1.5, 0, 2);

		// Inside. West: the store and a warm corner for lambs of whatever they keep here.
		c.fill(107, y, z0 + 1, 107, y + 2, z1 - 1, STONE);
		c.clear(107, y, 115, 107, y + 1, 115);
		At w = new At(c, x0 + 1, y, z0 + 1);
		w.p("shelf_jars", 1.4, 1.2, 0.5, 0, 1).p("shelf_jars", 3.0, 1.2, 0.5, 0, 7).p("barrel_open", 0.7, 0, 0.8, 0, 1).p("barrel", 1.8, 0, 0.8, 0, 0).p("sack_open", 2.9, 0, 0.8, 0, 0).p("sacks", 4.6, 0, 0.8, 0, 2).p("vines_hung", 1.6, 2, 2.6, 0, 9)
				.p("vines_hung", 3.4, 2, 2.4, 0, 14).p("hay_bale", 0.9, 0, 5.0, 90, 3).p("crate_open", 4.8, 0, 5.4, 180, 3).p("feed_rack", 2.6, 0, 5.2, 0, 1).p("broom", 5.5, 0, 0.9, 0, 0).p("cushions", 1.6, 0, 3.6, 0, 1);
		w.l("lantern_hung", 3.0, 2, 3.4, 0, 0);
		// The big room: a hearth, a table for all hands, boots in a row, a loom of nets.
		At r = new At(c, 108, y, z0 + 1);
		r.l("stove_tiled", 6.5, 0, 0.55, 0, 2).p("counter_2", 3.4, 0, 0.5, 0, 1).p("sink", 1.9, 0, 0.5, 0, 0).p("pots_hung", 3.6, 1.6, 0.5, 0, 2).p("cupboard", 0.6, 0, 1.6, -90, 0).p("settle", 9.0, 0, 0.7, 0, 0);
		r.p("table_long", 4.6, 0, 3.4, 0, 1).p("table_long", 7.2, 0, 3.4, 0, 1).p("bench_wood", 4.6, 0, 4.5, 180, 0).p("bench_wood", 7.0, 0, 4.5, 180, 0).p("chair_wood", 4.2, 0, 2.4, 0, 1).p("chair_wood", 7.4, 0, 2.4, 0, 0).p("chair_arm", 9.2, 0, 3.4, 90, 2);
		r.p("soup_pot", 5.8, 0.77, 3.4, 0, 2).p("bread", 4.4, 0.77, 3.3, 30, 1).p("plates", 7.4, 0.77, 3.5, 0, 0).p("cups", 6.8, 0.77, 3.3, 0, 0).p("plates", 4.9, 0.77, 3.7, 0, 2);
		r.p("coat_rack", 2.4, 0, 5.5, 180, 4).p("net_table", 10.4, 0, 5.0, 90, 2).p("photos", 9.6, 1.3, 0.5, 0, 3).p("clock_wall", 11.5, 1.5, 4.0, 90, 1).p("rug_big", 5.9, 0.01, 3.6, 0, 1).p("music_drum", 0.7, 0, 4.9, 0, 2).p("drawings", 0.5, 1.2, 3.4, -90, 7);
		r.p("basket", 10.6, 0, 2.6, 0, 2).p("kettle", 6.4, 0.9, 0.8, 0, 1);
		r.l("lamp_oil_hung", 4.6, 3, 3.4, 0, 0).l("lamp_oil_hung", 7.9, 3, 3.4, 0, 1);
		// In the ship: the family sleeps where a captain did.
		At b = new At(c, hx0 + 1, y, hz0 + 1);
		b.p("bed_box", 4.9, 0, 1.0, 0, 3).p("bed_wood", 1.0, 0, 8.6, 180, 1).p("bed_child", 3.0, 0, 9.0, 180, 1).p("chest", 0.8, 0, 6.2, -90, 2).p("wardrobe", 1.0, 0, 0.6, 0, 1).p("table_side", 2.1, 0, 9.4, 0, 1).l("lamp_table", 2.1, 0.62, 9.4, 0, 0);
		b.p("rug_round", 3.4, 0.01, 5.0, 0, 0).p("mirror", 5.5, 1.0, 7.6, 90, 0).p("chest_drawers", 5.5, 0, 7.6, 90, 1).p("doll", 3.0, 0.5, 9.5, 180, 4).p("toy_boat", 4.4, 0, 7.2, 40, 8).p("cradle", 1.2, 0, 2.6, -60, 0).p("figurehead", 0.5, 1.2, 1.6, -90, 0);
		b.l("lantern_hung", 3.4, 2, 6.4, 0, 0).l("lantern_hung", 2.6, 2, 2.4, 0, 3).p("rug_long", 1.8, 0.01, 7.0, 0, 1);
		c.mark("farms.house.door", 112.5, y, z1 + 3.4, 180);
		r.mark("farms.house.in", 4.5, 0, 5.4, 180).mark("farms.house.table.seat", 9.2, 0, 3.4, 90).mark("farms.house.stove", 6.4, 0, 2.0, 180);
		b.mark("farms.house.bed", 1.0, 0.55, 8.6, 180);
		c.zone("in.farms.house", x0, y - 0.5, z0, x1 + 1, top + 4, z1 + 1, true);
		c.zone("in.farms.house.ship", hx0, y - 0.5, hz0, hx1 + 1, htop + 5, hz1 + 1, true);
	}

	// --- The old people's house -------------------------------------------------------------------------------

	private void oldHouse() {
		Canvas c = this.c;
		int x0 = 90;
		int x1 = 97;
		int z0 = 123;
		int z1 = 134;
		int y = YARD;
		Style s = Style.stone(OsmaraBlocks.ROOF_SEA, 221).wall(Canvas.worn(221, 0.2F, OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.SHELFSTONE, OsmaraBlocks.MASONRY)).foot(STONE)
				.floor((x, yy, z) -> Canvas.state(yy < y ? OsmaraBlocks.DRIFTWOOD : OsmaraBlocks.DRIFTWOOD)).wood(OsmaraBlocks.DRIFTWOOD);
		int top = Building.shell(c, x0, y, z0, x1, z1, s, 3);
		c.clear(x0 + 1, top - 1, z0 + 1, x1 - 1, top - 1, z1 - 5);
		Building.door(c, Door.HOOD, x1, y, 129, Direction.EAST, s, 1);
		Building.window(c, Window.WIDE, x1, y + 1, 125, Direction.EAST, s, 2);
		Building.window(c, Window.SHUTTERED, x1, y + 1, 132, Direction.EAST, s, 3);
		Building.window(c, Window.SHUTTERED, 93, y + 1, z1, Direction.SOUTH, s, 4);
		Building.window(c, Window.BAY_SMALL, 93, y + 1, z0, Direction.NORTH, s, 4);
		Building.window(c, Window.SMALL, x0, y + 1, 126, Direction.WEST, s, 4);
		Building.window(c, Window.SMALL, x0, y + 1, 131, Direction.WEST, s, 4);
		Turf.roof(c, x0, top, z0, x1, z1, Direction.Axis.Z, 0.62, STONE, true);
		Building.chimney(c, 91, top + 1, 128, 5, s, 3);
		Building.skirt(c, x0, y, z0, x1, z1, 5, 16);
		c.fill(x0 + 1, y, 130, x1 - 1, y + 2, 130, OsmaraBlocks.DRIFTWOOD);
		c.clear(95, y, 130, 95, y + 1, 130);

		At a = new At(c, x0 + 1, y, z0 + 1);
		a.l("stove_iron", 0.6, 0, 4.4, -90, 1).p("counter_1", 0.5, 0, 2.7, -90, 0).p("sink", 0.5, 0, 1.7, -90, 1).p("cupboard", 1.4, 0, 0.5, 0, 2).p("table_round", 3.4, 0, 3.0, 0, 1).p("chair_wood", 4.4, 0, 3.0, 90, 1).p("chair_wood", 2.4, 0, 3.2, -90, 0);
		a.p("cups", 3.4, 0.77, 3.0, 0, 0).p("chair_arm", 4.6, 0, 1.0, 40, 0).p("basket", 5.4, 0, 1.8, 0, 2).p("photos", 5.5, 1.3, 4.4, 90, 0).p("shelf_shells", 0.5, 1.6, 0.9 + 0.2, -90, 0).p("clock_stand", 1.2, 0, 5.5, 180, 0).p("rug_round", 3.4, 0.01, 3.0, 0, 1);
		a.p("coat_rack", 3.0, 0, 5.5, 180, 0).p("accordion", 4.7, 0.46, 0.9, 40, 1).p("grave_flowers", 3.7, 0.77, 2.8, 0, 0);
		a.l("lantern_hung", 3.4, 3, 3.0, 0, 2);
		a.p("bed_wood", 1.0, 0, 9.0, 180, 1).p("bed_wood", 2.3, 0, 9.0, 180, 2).p("wardrobe", 5.5, 0, 9.0, 90, 0).p("picture", 1.6, 1.2, 9.5, 180, 1).p("chest", 0.8, 0, 7.5, -90, 1).p("table_side", 3.35, 0, 9.65, 0, 0).l("lamp_table", 3.35, 0.62, 9.65, 0, 2);
		c.mark("farms.house2.door", 99.6, y, 129.5, 90);
		a.mark("farms.house2.in", 4.6, 0, 4.8, 90).mark("farms.house2.table.seat", 4.4, 0, 3.0, 90).mark("farms.house2.bed", 2.3, 0.55, 9.0, 180);
		c.zone("in.farms.house2", x0, y - 0.5, z0, x1 + 1, top + 4, z1 + 1, true);
		c.prop("bench_wood", 98.8, y, 126.6, -90, 2);
		c.prop("planter", 98.7, y, 132.6, -90, 1);
		Building.lamp(c, "lamp_wall", 98.5, y + 1.6, 128.0, -90, 1);
	}

	// --- The barn ----------------------------------------------------------------------------------------------

	/** Stone below, over it the greatest hull of the hills; a loft, stalls, and under the hay a door in the floor. */
	private void barn() {
		Canvas c = this.c;
		int x0 = 130;
		int x1 = 143;
		int z0 = 121;
		int z1 = 132;
		int y = YARD;
		Style s = Style.stone(OsmaraBlocks.ROOF_SEA, 231).wall(STONE).floor(Canvas.mix(3, OsmaraBlocks.SHELFSTONE_BAND, OsmaraBlocks.SHELL_GRIT, OsmaraBlocks.SHELFSTONE)).wood(OsmaraBlocks.BOATWOOD);
		int top = Building.shell(c, x0, y, z0, x1, z1, s, 5);
		c.clear(x0 + 1, top - 1, z0 + 1, x1 - 1, top - 1, z1 - 1);
		Building.hullRoof(c, x0, top, z0, x1, z1, Direction.Axis.X, 7, 4, strakes(top, 2, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD, OsmaraBlocks.DRIFTWOOD), OsmaraBlocks.BOATWOOD, BEAM);
		// Two leaves of a gate, wide open to the yard.
		c.clear(x0, y, 125, x0, y + 3, 128);
		c.fill(x0, y + 4, 124, x0, y + 4, 129, Building.axis(BEAM, Direction.Axis.Z));
		c.fill(x0, y, 124, x0, y + 3, 124, BEAM);
		c.fill(x0, y, 129, x0, y + 3, 129, BEAM);

		for (int h = 0; h < 4; h++) {
			c.set(x0 - 1, y + h, 123, OsmaraBlocks.DRIFTWOOD.full());
			c.set(x0 - 1, y + h, 122, OsmaraBlocks.DRIFTWOOD.full());
			c.set(x0 - 1, y + h, 130, OsmaraBlocks.DRIFTWOOD.full());
			c.set(x0 - 1, y + h, 131, OsmaraBlocks.DRIFTWOOD.full());
		}

		// Over the gate the hatch of the loft and its beam.
		c.clear(x0 - 1, top + 1, 126, x0, top + 2, 127);
		c.set(x0 - 1, top + 1, 125, OsmaraBlocks.BOATWOOD.full());
		c.set(x0 - 1, top + 2, 125, OsmaraBlocks.BOATWOOD.full());
		c.set(x0 - 1, top + 1, 128, OsmaraBlocks.BOATWOOD.full());
		c.set(x0 - 1, top + 2, 128, OsmaraBlocks.BOATWOOD.full());
		c.fill(x0 - 1, top, 125, x0 - 1, top, 128, OsmaraBlocks.BOATWOOD);
		c.fill(x0 - 4, top + 3, 126, x0 + 1, top + 3, 126, Building.axis(BEAM, Direction.Axis.X));
		c.prop("chain_hung", x0 - 2.5, top + 2, 126.5, 0, 0);
		c.prop("figurehead", x0 - 1.5, top + 4.4, 127.0, 90, 2);
		Building.window(c, Window.BARRED, 134, y + 2, z1, Direction.SOUTH, s, 1);
		Building.window(c, Window.BARRED, 139, y + 2, z1, Direction.SOUTH, s, 1);
		Building.window(c, Window.BARRED, 134, y + 2, z0, Direction.NORTH, s, 1);
		Building.window(c, Window.ROUND, x1, y + 2, 126, Direction.EAST, s, 2);

		// A loft along the back, posts, a ladder.
		for (int x = 138; x <= x1 - 1; x++) {
			for (int z = z0 + 1; z < z1; z++) {
				c.set(x, y + 4, z, OsmaraBlocks.DRIFTWOOD.full());
			}
		}

		for (int z : new int[] {124, 129}) {
			c.fill(137, y, z, 137, top + 1, z, BEAM);
			c.fill(134, y, z, 134, top + 1, z, BEAM);
			c.fill(131, top + 2, z, x1 - 1, top + 2, z, Building.axis(BEAM, Direction.Axis.X));
		}

		Building.railing(c, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 0.1, new int[] {138, y + 5, z0 + 1}, new int[] {138, y + 5, 127});
		Building.ladder(c, 137, y, 130, Direction.WEST, y + 4);
		c.set(138, y + 1, 130, OsmaraBlocks.DRIFTWOOD.full());
		c.fill(138, y, 130, 138, y + 3, 130, BEAM);

		At a = new At(c, x0 + 1, y, z0 + 1);
		// Stalls along the north wall, hay, a cart, tools, a rope over the beam.
		for (int i = 0; i < 2; i++) {
			c.fill(134 + i * 3 - 3, y, z0 + 1, 134 + i * 3 - 3, y + 1, z0 + 3, OsmaraBlocks.DRIFTWOOD);
			a.p("feed_rack", 2.4 + i * 3.0 - 0.9, 0, 0.7, 0, i).p("gate_field", 1.5 + i * 3.0, 0, 3.2, 0, i);
		}

		a.p("cart_hay", 3.6, 0, 8.4, 100, 0).p("hay_bale", 6.4, 0, 9.4, 0, 1).p("hay_bale", 5.2, 0, 9.3, 8, 2).p("hay_bale", 5.8, 0.84, 9.4, -6, 3).p("workbench", 1.1, 0, 6.2 + 3.2, -90, 1).p("tool_rack", 0.5, 1.4, 1.8, -90, 4).p("plough", 8.4, 0, 3.6, 30, 0);
		a.p("ladder_leaning", 8.6, 0, 0.6, 0, 1).p("barrel_open", 11.3, 0, 0.8, 0, 3).p("chain_hung", 5.0, 6, 5.4, 0, 1).p("sheaf", 10.0, 0, 1.4, 0, 0).p("sheaf", 11.2, 0, 2.4, 0, 1).p("trough", 4.0, 0, 1.7, 90, 0);
		a.l("lantern_hung", 6.5, 6, 5.4, 0, 0).l("lantern_hung", 9.5, 3, 2.4, 0, 1).l("lantern", 1.0, 0.92, 9.2, 0, 1).l("lamp_cage", 2.0, 2.2, 9.5, 180, 1);
		At l = a.up(5);
		l.p("hay_bale", 9.4, 0, 1.0, 0, 5).p("hay_bale", 10.7, 0, 1.0, 5, 6).p("hay_bale", 10.0, 0.84, 1.1, 0, 7).p("hay_stack", 10.2, 0, 7.6, 0, 1).p("hammock", 9.8, 0.4, 4.6, 90, 1).p("sack_open", 11.4, 0, 3.0, 0, 0).l("lantern", 11.2, 0, 4.4, 0, 0);
		// Below the bales in the corner.
		cellar(c, 139, 142, 122, 128, y);
		a.p("hay_bale", 11.3, 0, 7.8, 90, 9).p("hay_bale", 9.6, 0, 9.3, 0, 8);
		c.mark("farms.barn", 131.6, y, 126.9, -90);
		c.mark("farms.barn.loft", 139.6, y + 5, 124.0, 45);
		c.zone("in.farms.barn", x0, y - 0.5, z0, x1 + 1, top + 7, z1 + 1, true);
		Building.skirt(c, x0, y, z0, x1, z1, 5, 18);
	}

	/** A cellar nobody speaks of: bunks for more people than live here, marks on the wall for days. */
	private static void cellar(Canvas c, int x0, int x1, int z0, int z1, int yard) {
		int y = yard - 6;
		c.fill(x0 - 4, y - 1, z0 - 1, x1 + 1, yard - 2, z1 + 1, STONE);
		c.clear(x0 - 3, y, z0, x1, y + 2, z1);
		c.fill(x0 - 3, y - 1, z0, x1, y - 1, z1, OsmaraBlocks.SHELL_GRIT);

		for (int z = z0 + 1; z < z1; z += 3) {
			c.fill(x0 - 3, y + 2, z, x1, y + 2, z, Building.axis(BEAM, Direction.Axis.X));
		}

		// The way down: a trapdoor in the corner behind the ladder, rungs.
		int tx = x1;
		int tz = z1;
		c.clear(tx, y, tz, tx, yard - 1, tz);
		Building.ladder(c, tx, y, tz, Direction.WEST, yard - 2);
		c.hatch(tx, yard - 1, tz, OsmaraBlocks.DRIFTWOOD.trapdoor.defaultBlockState().setValue(BlockStateProperties.HALF,
				Half.TOP));
		At a = new At(c, x0 - 3, y, z0);
		a.p("bed_bunk", 0.6, 0, 1.2, 0, 1).p("bed_bunk", 1.9, 0, 1.2, 0, 4).p("bed_bunk", 3.2, 0, 1.2, 0, 6).p("table_low", 4.2, 0, 4.2, 0, 2).p("doll", 4.0, 0.43, 4.1, 30, 1).p("toy_blocks", 2.8, 0, 4.4, 0, 1).p("crate_small", 5.6, 0, 0.7, 0, 0);
		a.p("shelf_jars", 0.5, 1.2, 4.2, -90, 3).p("drawings", 0.5, 1.0, 5.8, -90, 5).p("sign_scratch", 3.2, 0.9, 6.5, 180, 0).p("radio", 5.6, 0.52, 0.7, 0, 1).p("bucket", 0.6, 0, 6.4, 0, 0).p("cushions", 1.4, 0, 5.6, 0, 1).p("poster", 5.4, 0.9, 6.5, 180, 5);
		a.l("lantern", 4.5, 0.43, 4.3, 0, 1).l("candles", 5.4, 0, 2.2, 0, 1).l("lantern_hung", 2.4, 2, 3.4, 0, 2);
		c.mark("find.highlands.1", x0 + 0.6, y, z0 + 5.4, 160);
		c.zone("in.farms.cellar", x0 - 3, y - 0.5, z0, x1 + 1, y + 3, z1 + 1, true);
	}

	private void shed() {
		Canvas c = this.c;
		int y = YARD;
		Style s = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_SEA, 241);
		int top = Building.shell(c, 119, y, 138, 126, 143, s, 3);
		c.clear(119, y, 138, 126, y + 4, 143);
		top = Building.storey(c, 119, y, 138, 126, 143, s, 3);
		Building.gable(c, 119, top, 138, 126, 143, Direction.Axis.X, s.gable().pitch(1.0));
		Building.door(c, Door.DOUBLE, 122, y, 138, Direction.NORTH, s, 1);
		Building.window(c, Window.WIDE, 119, y + 1, 141, Direction.WEST, s, 1);
		Building.window(c, Window.SHUTTERED, 126, y + 1, 140, Direction.EAST, s, 2);
		At a = new At(c, 120, y, 139);
		a.p("workbench", 1.6, 0, 3.4, 180, 0).p("tool_rack", 1.4, 1.4, 3.5, 180, 3).p("shelf_tools", 3.4, 1.3, 3.5, 180, 1).p("machine_block", 5.2, 0, 3.2, 180, 2).p("crate_open", 5.3, 0, 0.8, 0, 2).p("propeller", 3.6, 0, 3.0, 180, 0).p("bucket", 0.6, 0, 0.8, 0, 2)
				.p("stool", 1.6, 0, 2.2, 0, 0).l("lantern_hung", 2.6, 2, 1.8, 0, 0);
		a.mark("farms.shed", 2.6, 0, 1.6, 0);
		c.zone("in.farms.shed", 119, y - 0.5, 138, 127, y + 3.5, 144, true);
		c.prop("crate_stack", 118.0, y, 140.4, 90, 1);
		c.prop("oars", 121.0, y, 137.5, 180, 0);
	}

	// --- Mills -------------------------------------------------------------------------------------------------

	/** Three towers of stone with a lattice on top; the wheels themselves are actors at spin.wind.N. */
	private void mills() {
		this.mill(1, 98, 95, 7, 42, OsmaraBlocks.PLASTER_SAND);
		this.mill(2, 122, 91, 9, 55, OsmaraBlocks.MASONRY);
		this.mill(3, 151, 98, 7, 48, OsmaraBlocks.PLASTER_ROSE);
		// The one in the middle lifts the water: a tank on legs, a pipe to the yard's trough.
		Canvas c = this.c;
		c.prop("water_tank", 127.4, Land.ground(c, 127.4, 93.4), 93.4, 0, 1);
		c.prop("water_tank", 127.6, Land.ground(c, 127.6, 96.0), 96.0, 90, 0);
		Building.span(c, "span_pipe", 127.4, Land.ground(c, 127.4, 96.0) + 1.2, 97.2, 129.6, YARD + 1.0, 107.4, 2);
	}

	private void mill(int n, int x, int z, int high, double yaw, Object plaster) {
		Canvas c = this.c;
		double cx = x + 0.5;
		double cz = z + 0.5;
		int y = (int) Math.round(Land.ground(c, cx, cz));
		Land land = new Land(c, x - 9, z - 9, x + 9, z + 9);
		land.flat(Land.disc(cx, cz, 4.4, 4.4), y, 3, null);
		land.lay();
		Paint wall = plaster == OsmaraBlocks.MASONRY ? STONE : Canvas.worn(250 + n, 0.12F, plaster, OsmaraBlocks.MASONRY);
		Paint foot = Canvas.worn(255, 0.3F, OsmaraBlocks.SHELFSTONE, OsmaraBlocks.SHELFSTONE_BAND);

		for (int h = -2; h <= high; h++) {
			double r = h < 1 ? 3.9 : 3.35;
			c.disc(cx, y + h, cz, r, h < 1 ? foot : h == high - 1 ? STONE : wall);

			if (h >= 0 && h < high) {
				c.disc(cx, y + h, cz, 2.4, h == 3 ? Canvas.mix(1, OsmaraBlocks.DRIFTWOOD) : (a, b, d) -> Blocks.AIR.defaultBlockState());
			}
		}

		c.disc(cx, y - 1, cz, 2.6, Canvas.mix(1, OsmaraBlocks.SHELFSTONE_BAND));
		c.disc(cx, y + high, cz, 3.2, Canvas.mix(2, OsmaraBlocks.DRIFTWOOD));

		for (int i = 0; i < 24; i++) {
			double a = Math.PI * 2 * i / 24;
			int px = (int) Math.floor(cx + Math.cos(a) * 3.0);
			int pz = (int) Math.floor(cz + Math.sin(a) * 3.0);
			c.set(px, y + high, pz, OsmaraBlocks.DRIFTWOOD.full());
			c.set(px, y + high + 1, pz, OsmaraBlocks.DRIFTWOOD.fence);
		}

		c.clear(x - 2, y + high + 1, z - 2, x + 2, y + high + 1, z + 2);
		Style s = Style.stone(OsmaraBlocks.ROOF_SEA, 260 + n).wood(OsmaraBlocks.BOATWOOD);
		c.fill(x, y, z + 2, x, y + 1, z + 3, Blocks.AIR);
		Building.door(c, Door.ARCH, x, y, z + 3, Direction.SOUTH, s, n);
		Building.window(c, Window.SMALL, x - 2, y + 4, z, Direction.WEST, s, n);
		Building.window(c, Window.SMALL, x + 2, y + 4, z, Direction.EAST, s, n);
		Building.ladder(c, x, y, z - 2, Direction.SOUTH, y + high);
		c.set(x, y + high, z - 1, OsmaraBlocks.DRIFTWOOD.full());

		At a = new At(c, cx, y, cz);
		a.p("machine_block", 1.5, 0, 0.6, 90, n).p("barrel_open", -1.6, 0, 0.8, 0, 0).p("sacks", -1.3, 0, -0.6, 90, n).l("lantern_hung", -0.7, 2, 0.6, 0, n);
		At u = a.up(4);

		if (n == 2) {
			u.p("bedroll", -0.9, 0, 0.6, 0, 1).p("books_stack", 1.1, 0, 0.9, 0, 0).p("sign_scratch", 0.6, 0.9, 1.4, 180, 0).l("candles", 1.0, 0, -0.4, 0, 1).mark("find.highlands.6", 0.4, 0, 0.6, 0);
		} else {
			u.p("crate_open", 0.9, 0, 0.8, 0, n).p("rope_coil", -0.9, 0, 0.6, 0, n);
		}

		// The lattice; its wheel looks into the wind that comes from the west.
		double top = y + high + 1;
		c.prop("mill_mast", cx, top, cz, (float) yaw, n);
		double a0 = Math.toRadians(yaw);
		double hx = cx - Math.sin(a0) * 0.75;
		double hz = cz + Math.cos(a0) * 0.75;
		// The bearing under the hub, solid.
		c.solid(new AABB(hx - 0.15, top + 4.8, hz - 0.15, hx + 0.15, top + 5.1, hz + 0.15));
		c.mark("spin.wind." + n, hx, top + 5.75, hz, (float) yaw);
		c.mark("farms.mill" + n, cx, Land.ground(c, cx, cz + 5.4), cz + 5.4, 180);
		c.zone("in.farms.mill" + n, cx - 2.6, y - 0.5, cz - 2.6, cx + 2.6, y + high, cz + 2.6, true);
		c.prop("sacks", cx + 2.8, Land.ground(c, cx + 2.8, cz + 4.6), cz + 4.6, 20, n);
		c.prop("tuft", cx - 3.8, Land.ground(c, cx - 3.8, cz + 2.6), cz + 2.6, 0, n);
		Building.lamp(c, "lamp_wall", cx + 1.5, y + 1.8, cz + 4.0, 0, n);
	}

	// --- Yard, fields ------------------------------------------------------------------------------------------

	private void yard() {
		Canvas c = this.c;
		int y = YARD;

		// In the middle the trough, an old tree beside it, lamps.
		c.prop("trough", 115.4, y, 127.0, 20, 0);
		c.prop("trough", 113.2, y, 128.2, 20, 1);
		c.prop("tree_wind", 109.4, y, 130.6, 0, 19);
		c.prop("bench_wood", 110.4, y, 132.2, 180, 0);
		Building.lamp(c, "lamp_crook", 118.6, y, 122.4, 0, 1);
		Building.lamp(c, "lamp_street", 104.6, y, 133.6, 0, 5);
		Building.lamp(c, "lamp_crook", 128.4, y, 134.6, 90, 2);
		Building.lights(c, 114.5, y + 3.3, 119.6, 111.2, y + 2.9, 130.3, 2, 12);
		Building.lights(c, 111.4, y + 2.9, 130.5, 129.4, y + 4.3, 124.4, 2, 12);
		c.prop("handcart", 121.4, y, 131.6, 60, 1);
		c.prop("cart_hay", 104.0, y, 122.8, -60, 2);
		c.prop("hay_stack", 101.6, y, 139.6, 0, 0);
		c.prop("hay_stack", 105.4, y, 141.0, 0, 3);
		c.prop("sheaf", 107.4, y, 138.4, 0, 2);
		c.prop("wash_tub", 107.0, y, 120.6, 0, 0);
		c.prop("barrel_open", 118.8, y, 119.0, 0, 0);
		c.prop("toy_boat", 114.2, y, 125.8, 0, 3);
		c.prop("wind_sock", 129.4, y, 139.2, 0, 0);
		c.prop("weather_vane", 110.5, YARD + 6.3, 114.0, 0, 2);
		c.prop("sign_post", 121.6, y, 127.4, -40, 0);
		c.fill(101, y, 121, 101, y + 2, 121, OsmaraBlocks.DRIFTWOOD.fence);
		c.fill(108, y, 121, 108, y + 2, 121, OsmaraBlocks.DRIFTWOOD.fence);
		Building.span(c, "span_laundry", 101.5, y + 2.7, 121.5, 108.5, y + 2.7, 121.5, 7);
		c.mark("farms.yard", 118.0, y, 128.0, 180);
		c.mark("travel.farms", 121.0, y, 129.4, 120);
		c.mark("farms.trough", 114.4, y, 129.6, 180);
		double[][] idle = {{111.0, 124.6, 0}, {105.6, 127.4, -60}, {124.0, 133.4, 130}, {127.0, 125.6, 90}, {120.0, 146.0 - 1.0, 0}, {104.0, 131.8, 200}};

		for (int i = 0; i < idle.length; i++) {
			c.mark("farms.idle." + (i + 1), idle[i][0], Land.ground(c, idle[i][0], idle[i][1]), idle[i][1], (float) idle[i][2]);
		}

		c.zone("area.farms", 66, 96, 84, 186, 134, 180, false);
	}

	/** Terraces: ripe grass, young grass, kale, sea lavender, stubble with sheaves; water between them. */
	private void fields() {
		Canvas c = this.c;
		this.plot(116, 147, 132, 153, YARD, 0);
		this.plot(136, 147, 150, 153, YARD, 1);
		this.plot(112, 157, 128, 163, YARD - 1, 4);
		this.plot(132, 157, 148, 163, YARD - 1, 0);
		this.plot(108, 167, 122, 171, YARD - 2, 3);
		this.plot(126, 167, 144, 171, YARD - 2, 2);
		// The walls that hold the terraces, with stiles.
		Turf.wall(c, 0, new double[] {114, 144.6}, new double[] {126, 144.6});
		Turf.wall(c, 9, new double[] {130, 144.6}, new double[] {153, 144.6}, new double[] {153, 156});
		Turf.wall(c, 0, new double[] {112, 155.4}, new double[] {128, 155.4});
		Turf.wall(c, 7, new double[] {131, 155.4}, new double[] {151, 155.4});
		Turf.wall(c, 6, new double[] {108, 165.4}, new double[] {146, 165.4});
		c.prop("stile", 129.4, YARD - 1, 155.6, 0, 0);
		c.prop("scarecrow", 124.2, YARD, 150.6, 200, 0);
		c.prop("scarecrow", 141.0, YARD - 1, 160.6, 150, 3);
		c.prop("plough", 132.1, YARD, 149.4, 0, 1);
		c.prop("basket", 129.8, YARD - 1, 160.4, 0, 1);
		c.prop("handcart", 130.2, YARD - 1, 162.6, 170, 2);
		c.prop("bench_wood", 115.0, YARD - 2, 174.4, 0, 1);
		c.prop("tree_wind", 149.6, YARD - 1, 166.6, 0, 23);
		c.prop("tree_wind", 104.6, YARD - 2, 171.0, 0, 27);
		// Water: from the yard's cistern down between the plots.
		Turf.channel(c, YARD - 1, new double[] {134.5, 145.5}, new double[] {134.5, 154.5});
		Turf.channel(c, YARD - 2, new double[] {130.5, 157.5}, new double[] {130.5, 159.0});
		c.mark("farms.fields", 129.6, YARD, 146.6, 0);
		c.mark("farms.fields.work", 122.0, YARD, 151.8, 90);
	}

	/** kind 0 ripe, 1 young, 2 stubble with sheaves, 3 lavender, 4 kale. */
	private void plot(int x0, int z0, int x1, int z1, int y, int kind) {
		this.c.fill(x0, y - 1, z0, x1, y - 1, z1, Canvas.mix(kind + 270, OsmaraBlocks.HEATH, OsmaraBlocks.HEATH, OsmaraBlocks.DRIED_MUD));

		for (int x = x0 + 1; x < x1 + 1; x += 2) {
			for (int z = z0 + 1; z < z1 + 1; z += 2) {
				float r = Noise.hash(x, z, 1, 86);

				if (r < 0.05) {
					continue;
				}

				int v = (int) (Noise.hash(x, z, 2, 86) * 60);

				if (kind == 2 && r > 0.88) {
					this.c.prop("sheaf", x, y, z, 360 * r, v);
				} else if (kind == 4) {
					this.c.prop("crop_kale", x, y, z, 0, v);
				} else {
					this.c.prop("crop", x, y, z, 0, v * 4 + kind);
				}
			}
		}
	}

	/** Pens in the west: walls, a gate, racks, a shelter. */
	private void pens() {
		Canvas c = this.c;
		Turf.wall(c, 8, new double[] {70, 146.5}, new double[] {101, 146.5});
		Turf.wall(c, 6, new double[] {70, 146.5}, new double[] {70, 167.5}, new double[] {88, 167.5});
		Turf.wall(c, 0, new double[] {86.5, 147}, new double[] {86.5, 156});
		Turf.wall(c, 7, new double[] {101.5, 146.5}, new double[] {98.6, 158});
		c.prop("gate_field", 86.5, Land.ground(c, 86.5, 158.0), 158.0, 90, 0);
		c.prop("feed_rack", 78.6, Land.ground(c, 78.6, 152.0), 152.0, 10, 0);
		c.prop("feed_rack", 92.4, Land.ground(c, 92.4, 151.0), 151.0, -10, 1);
		c.prop("trough", 82.0, Land.ground(c, 82.0, 158.6), 158.6, 90, 2);
		c.prop("trough", 95.6, Land.ground(c, 95.6, 149.4), 149.4, 0, 3);
		c.prop("stile", 78.0, Land.ground(c, 78.0, 145.4), 146.5, 0, 1);
		// The shelter: three walls under turf.
		int y = (int) Math.floor(Land.ground(c, 75.5, 162.5));
		c.fill(72, y - 1, 160, 78, y - 1, 165, OsmaraBlocks.SHELL_GRIT);
		c.clear(72, y, 160, 78, y + 4, 165);
		c.walls(72, y, 160, 78, y + 2, 165, STONE);
		c.clear(78, y, 161, 78, y + 2, 164);
		c.fill(72, y + 3, 160, 78, y + 3, 165, OsmaraBlocks.DRIFTWOOD);
		Turf.roof(c, 72, y + 4, 160, 78, 165, Direction.Axis.X, 0.4, STONE, false);
		c.prop("hay_bale", 73.6, y, 162.0, 0, 2);
		c.prop("hay_bale", 73.6, y, 163.4, 5, 3);
		Building.lamp(c, "lantern_hung", 76.0, y + 2, 162.5, 0, 0);

		double[][] at = {{80.0, 154.6, 30}, {75.0, 151.6, -60}, {83.6, 163.0, 120}, {90.6, 153.8, 0}, {96.0, 153.0, 200}, {93.4, 160.4, 80}};

		for (int i = 0; i < at.length; i++) {
			c.mark("farms.pen." + (i + 1), at[i][0], Land.ground(c, at[i][0], at[i][1]), at[i][1], (float) at[i][2]);
		}
	}

	/** Racks east of the barn, where the wind comes round: kelp in rows, a smoke of salt. */
	private void kelp() {
		Canvas c = this.c;

		for (int i = 0; i < 8; i++) {
			double x = 149.5 + i % 2 * 6.0;
			double z = 119.0 + i / 2 * 5.6 + i % 2 * 1.4;
			c.prop("kelp_rack", x, Land.ground(c, x, z), z, 8 * (i % 3 - 1), i);
		}

		for (int i = 0; i < 3; i++) {
			c.prop("kelp_line", 133.0 + i * 3.4, YARD + 3, 133.6, 0, i);
		}

		c.prop("basket", 152.4, Land.ground(c, 152.4, 123.0), 123.0, 0, 1);
		c.prop("crate_open", 155.0, Land.ground(c, 155.0, 131.8), 131.8, 30, 3);
		c.prop("handcart", 144.6, Land.ground(c, 144.6, 133.6), 133.6, -30, 2);
		c.prop("barrel_open", 146.4, Land.ground(c, 146.4, 130.4), 130.4, 0, 3);
		c.prop("sacks", 146.6, Land.ground(c, 146.6, 122.0), 122.0, 80, 1);
		Building.lamp(c, "lamp_crook", 154.2, Land.ground(c, 154.2, 123.2), 123.2, 90, 4);
		c.mark("farms.racks", 152.5, Land.ground(c, 152.5, 129.0), 129.0, -60);
	}

	/** Fog nets on the ridge in the west; what they catch runs in a stone channel to a basin by the pens. */
	private void nets() {
		Canvas c = this.c;
		double[][] at = {{67.5, 98.0, 78}, {66.5, 104.4, 84}, {66.0, 111.0, 90}, {66.4, 117.6, 95}, {67.6, 124.0, 100}};

		for (int i = 0; i < at.length; i++) {
			c.prop("fog_net", at[i][0], Land.ground(c, at[i][0], at[i][1]), at[i][1], (float) at[i][2], i);
		}

		Turf.channel(c, 107, new double[] {71.5, 98.5}, new double[] {71.5, 122.5}, new double[] {78.5, 122.5});
		// The basin.
		c.fill(78, 105, 118, 85, 108, 126, STONE);
		c.clear(78, 109, 118, 85, 113, 126);
		c.clear(79, 108, 119, 84, 108, 125);
		c.fill(79, 106, 119, 84, 107, 125, (x, y, z) -> Blocks.WATER.defaultBlockState());
		c.fill(78, 108, 122, 78, 108, 122, Blocks.AIR);
		c.prop("bucket", 86.6, Land.ground(c, 86.6, 121.0), 121.0, 0, 0);
		c.prop("bench_stone", 86.8, Land.ground(c, 86.8, 124.0), 124.0, -90, 1);
		c.prop("tamarisk", 77.0, Land.ground(c, 77.0, 126.6), 126.6, 0, 3);
		c.mark("farms.basin", 86.8, Land.ground(c, 86.8, 122.4), 122.4, 90);
		c.prop("cairn", 74.6, Land.ground(c, 74.6, 96.4), 96.4, 0, 3);
	}
}
