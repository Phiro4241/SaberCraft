package com.phiro.sabercraft.planet.area.upper;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Street;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Phase 34: the ground of the upper town and what stands in the open: the square with its well, the stair street with the
 * gatehouse, the high terrace on its arches with the old cistern below, the way to the House of Names, the forecourt, the bridge
 * over the road and the lookout on the hill behind it. Feet: the town 100, the terrace and the forecourt 104, the lookout 108.
 */
final class Town {
	static final int LOW = 100;
	static final int HIGH = 104;
	static final int LOOKOUT = 108;
	static final Paint STONE = Canvas.worn(61, 0.22F, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE, Blocks.END_STONE, OsmaraBlocks.SHELFSTONE_BAND);
	static final Paint PAVING = Building.paving(Street.UPPER, 9);
	private static final BlockState COPING = Blocks.END_STONE.defaultBlockState();
	private static final BlockState LOW_WALL = OsmaraBlocks.MASONRY.wall.defaultBlockState();

	private final Canvas c;

	private Town(Canvas c) {
		this.c = c;
	}

	/** Before the houses. */
	static void ground(Canvas c) {
		Town town = new Town(c);
		town.land();
		town.terrace();
		town.cistern();
		town.streets();
		town.arcade();
	}

	/** After them. */
	static void outside(Canvas c) {
		Town town = new Town(c);
		town.square();
		town.gate();
		town.eastWall();
		town.northArch();
		town.axis();
		town.forecourt();
		town.bridge();
		town.lookout();
		town.garden();
	}

	// --- Ground -------------------------------------------------------------------------------------------

	private void land() {
		Land land = new Land(this.c, 140, 200, 235, 335);
		Paint turf = Canvas.mix(3, OsmaraBlocks.SALT_TURF, OsmaraBlocks.SALT_TURF, OsmaraBlocks.SHELF_MOSS);
		// The town's level, the terrace above it, the mound of the House of Names.
		land.flat(Land.rect(180, 233, 235, 261), LOW, 6, null);
		land.flat(Land.rect(205, 205, 235, 262), LOW, 4, null);
		land.flat(Land.rect(178, 205, 204, 232), HIGH, 9, turf);
		land.flat(Land.rect(205, 206, 235, 236), LOW, 0, null);
		land.flat(Land.rect(178, 233, 235, 240), LOW, 0, null);
		land.flat(Land.rect(180, 262, 207, 318), HIGH, 7, null);
		land.flat(Land.rect(180, 233, 207, 253), LOW, 0, null);
		// The road cut stays, the bank on the other side carries the path up to the lookout.
		land.path(3.0, 3.0, null, new double[] {219, HIGH, 271}, new double[] {223, HIGH, 272}, new double[] {226, 105.5, 279}, new double[] {229, LOOKOUT, 285});
		land.flat(Land.disc(229.0, 289.5, 6.2, 6.2), LOOKOUT, 4, turf);
		land.lay();
	}

	/** The walls that hold the high terrace: on the south side an arcade before the cistern, on the east side stairs up from the square. */
	private void terrace() {
		Land.retain(this.c, 204, 205, 204, 232, HIGH, Direction.EAST, 6, STONE, COPING, LOW_WALL);
		Land.retain(this.c, 178, 232, 204, 232, HIGH, Direction.SOUTH, 6, STONE, COPING, LOW_WALL);
		// The arcade: four arches, a vaulted walk with benches, the door to the water.
		this.c.fill(185, LOW - 1, 227, 202, HIGH - 1, 232, STONE);
		this.c.clear(186, LOW, 228, 201, LOW + 2, 231);
		this.c.fill(185, LOW - 1, 228, 202, LOW - 1, 232, PAVING);

		for (int i = 0; i < 4; i++) {
			Building.arch(this.c, 187 + i * 4, LOW, 232, Direction.SOUTH, 3, 4, 1, OsmaraBlocks.MASONRY);
		}

		// (The arches cut the coping: closed again, with a rail to look over.)
		this.c.fill(185, HIGH - 1, 232, 202, HIGH - 1, 232, COPING);
		this.c.fill(185, HIGH, 232, 202, HIGH, 232, LOW_WALL);

		for (int x = 189; x <= 201; x += 4) {
			this.c.set(x, HIGH, 232, Blocks.END_STONE_BRICKS);
			this.c.set(x, HIGH + 1, 232, OsmaraBlocks.MASONRY.slab());
		}

		for (int i = 0; i < 4; i++) {
			this.c.prop("vines_wall", 188.9 + i * 4 + 0.6 * i % 1, HIGH - 1.4, 233.5, 0, i * 3);
		}

		this.c.prop("vines_wall", 205.5, HIGH - 1.5, 214.5, -90, 4);
		this.c.prop("vines_wall", 205.5, HIGH - 1.5, 222.5, -90, 9);
		this.c.prop("porthole", 180.5, LOW + 1.6, 233.5, 0, 1);

		// Stairs up from the square, two wide lanes round a planted middle.
		for (int i = 0; i < 4; i++) {
			this.c.clear(204 - i, LOW + i + 1, 227, 204 - i, HIGH + 2, 230);

			for (int z = 227; z <= 230; z++) {
				this.c.set(204 - i, LOW + i, z, OsmaraBlocks.MASONRY.stairs(Direction.WEST));

				if (i > 0) {
					this.c.fill(204 - i, LOW - 1, z, 204 - i, LOW + i - 1, z, STONE);
				}
			}

			this.c.set(204 - i, HIGH, 226, i == 0 ? Blocks.END_STONE_BRICKS.defaultBlockState() : LOW_WALL);
			this.c.set(204 - i, HIGH, 231, i == 0 ? Blocks.END_STONE_BRICKS.defaultBlockState() : LOW_WALL);
		}

		this.c.set(204, HIGH + 1, 226, OsmaraBlocks.MASONRY.slab());
		this.c.set(204, HIGH + 1, 231, OsmaraBlocks.MASONRY.slab());
	}

	/** What stands in the arcade; cleared once more, because the lane on the terrace above rests on pillars down to the ground. */
	private void arcade() {
		this.c.clear(186, LOW, 228, 201, LOW + 2, 231);
		this.c.fill(185, LOW - 1, 228, 202, LOW - 1, 231, PAVING);
		this.c.prop("bench_stone", 190.0, LOW, 228.5, 0, 1);
		this.c.prop("bench_stone", 198.6, LOW, 228.5, 0, 2);
		this.c.prop("kelp_pot", 186.5, LOW, 231.4, 0, 1);
		this.c.prop("planter", 201.4, LOW, 230.0, 90, 1);
		this.c.prop("notices", 192.6, LOW + 1.2, 228.5, 0, 3);
		this.c.prop("tide_mark", 199.8, LOW + 1.0, 228.5, 0, 1);
		this.c.prop("barrel_open", 201.3, LOW, 228.7, 0, 0);
		Building.lamp(this.c, "lantern_hung", 189.0, LOW + 2, 230.0, 0, 0);
		Building.lamp(this.c, "lantern_hung", 197.0, LOW + 2, 230.0, 0, 1);
	}

	/** The old cistern under the terrace: pillars in black water, a walk along it, a boat nobody rows. */
	private void cistern() {
		int x0 = 187;
		int x1 = 200;
		int z0 = 211;
		int z1 = 226;
		this.c.fill(x0 - 1, LOW - 6, z0 - 1, x1 + 1, HIGH - 2, z1 + 1, Canvas.worn(65, 0.3F, OsmaraBlocks.QUAY, OsmaraBlocks.BARNACLE_STONE, OsmaraBlocks.QUAY_BLOCK));
		this.c.clear(x0, LOW - 5, z0, x1, HIGH - 3, z1);
		this.c.fill(x0, LOW - 5, z0, x1, LOW - 4, z1, (x, y, z) -> Blocks.WATER.defaultBlockState());
		// The walk along the south and the east side.
		this.c.fill(x0, LOW - 5, z1 - 1, x1, LOW - 3, z1, Canvas.worn(66, 0.3F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.SHELFSTONE_DARK));
		this.c.fill(x1 - 1, LOW - 5, z0, x1, LOW - 3, z1, Canvas.worn(66, 0.3F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.SHELFSTONE_DARK));

		for (int x = x0 + 2; x < x1 - 1; x += 4) {
			for (int z = z0 + 2; z < z1 - 1; z += 4) {
				this.c.fill(x, LOW - 5, z, x, HIGH - 3, z, OsmaraBlocks.QUAY);

				for (Direction d : Direction.Plane.HORIZONTAL) {
					this.c.set(x + d.getStepX(), HIGH - 3, z + d.getStepZ(), OsmaraBlocks.QUAY.stairs(d.getOpposite(), true));
				}
			}
		}

		// Down to it from the arcade.
		this.c.clear(194, LOW, 227, 195, LOW + 1, 227);
		this.c.fill(194, LOW - 1, 227, 195, LOW - 1, 227, OsmaraBlocks.QUAY.stairs(Direction.SOUTH));
		this.c.clear(194, LOW - 1, 226, 195, LOW + 1, 226);
		this.c.fill(194, LOW - 2, 226, 195, LOW - 2, 226, OsmaraBlocks.QUAY.stairs(Direction.SOUTH));
		this.c.set(194, LOW, 227, OsmaraBlocks.BOATWOOD.door(Direction.NORTH, false, true));
		this.c.set(194, LOW + 1, 227, OsmaraBlocks.BOATWOOD.door(Direction.NORTH, true, true));
		this.c.prop("boat_row", 193.0, LOW - 3.15, 218.0, 70, 5);
		this.c.prop("mooring_ring", 191.5, LOW - 2.4, 224.4, 180, 0);
		this.c.prop("bucket", 197.2, LOW - 2, 225.6, 0, 0);
		this.c.prop("rope_coil", 188.0, LOW - 2, 225.6, 0, 1);
		this.c.prop("tide_gauge", 188.6, LOW - 3.9, 214.6, 0, 1);
		this.c.prop("oars", 199.5, LOW - 2, 226.4, 180, 1);
		// At the far end of the walk: a blanket, a candle, a child's drawings.
		this.c.prop("bedroll", 200.2, LOW - 2, 212.6, 0, 1);
		this.c.prop("drawings", 200.5, LOW - 0.8, 214.2, 90, 2);
		this.c.prop("toy_boat", 199.3, LOW - 2, 213.9, 30, 2);
		Building.lamp(this.c, "candles", 199.5, LOW - 2, 211.6, 0, 1);
		Building.lamp(this.c, "lamp_cage", 200.5, LOW - 0.6, 220.5, 90, 1);
		Building.lamp(this.c, "lamp_cage", 190.5, LOW - 0.6, 226.4, 180, 2);
		this.c.mark("find.upper.1", 199.7, LOW - 2, 215.2, 180);
		this.c.zone("in.upper.cistern", x0, LOW - 5, z0, x1 + 1, HIGH - 2, z1 + 1, true);
	}

	private void streets() {
		// The square, lighter towards its middle, a ring of dark stone round the well.
		for (int x = 205; x <= 227; x++) {
			for (int z = 224; z <= 243; z++) {
				double r = Math.hypot(x + 0.5 - 214.0, z + 0.5 - 234.0);
				boolean in = x <= 222 && z >= 226 && z <= 242 && (x > 206 || z > 226) || z >= 235 && z <= 241;

				if (in) {
					this.c.set(x, LOW - 1, z, Canvas.state(r > 6.0 && r < 7.1 ? OsmaraBlocks.TILES_SEA : r > 2.6 && r < 3.6 ? OsmaraBlocks.QUAY_BLOCK : PAVING.at(x, LOW, z)));
					this.c.air(x, LOW, z);
				}
			}
		}

		// The stair street out to the east; the town's street on to the west, bent like the old shore.
		Building.street(this.c, Street.UPPER, 5, 21, new double[] {222, LOW, 238.5}, new double[] {236, LOW, 238.5});
		Building.street(this.c, Street.UPPER, 4, 22, new double[] {206, LOW, 238.5}, new double[] {194, LOW, 238.0}, new double[] {184, LOW, 235.5}, new double[] {177, 100.5, 236});
		// North to the highlands, south to the Old Quay.
		Building.street(this.c, Street.UPPER, 4, 23, new double[] {208.0, LOW, 227}, new double[] {207.9, LOW, 214}, new double[] {208.4, LOW, 206}, new double[] {207.5, 101, 199});
		Building.street(this.c, Street.UPPER, 4, 24, new double[] {214, LOW, 242}, new double[] {214.5, LOW, 262}, new double[] {214, 99, 268}, new double[] {213.5, 98, 274});
		Building.street(this.c, Street.TRACK, 5, 25, new double[] {213.5, 98, 274}, new double[] {213, 100, 281}, new double[] {212, 101, 290}, new double[] {211, 102, 300}, new double[] {210, 103, 318});
		Building.street(this.c, Street.TRACK, 4, 26, new double[] {210, 103, 320}, new double[] {182, 103, 320}, new double[] {174, 101, 320}, new double[] {168, 100, 320}, new double[] {160, 100, 320}, new double[] {151, 103, 321},
				new double[] {145, 104, 321}, new double[] {138, 105, 322});
		// On the terrace: the lane between garden and houses.
		Building.street(this.c, Street.UPPER, 2.4, 27, new double[] {198.4, HIGH, 228.9}, new double[] {193, HIGH, 228.4}, new double[] {192.5, HIGH, 217.5}, new double[] {190.5, HIGH, 217.2});
	}

	// --- The square ------------------------------------------------------------------------------------------

	private void square() {
		// The well: a round kerb, deep black water, its gear.
		this.c.tube(214.0, LOW, 234.0, 1.0, 2.1, LOW, (x, y, z) -> Blocks.END_STONE_BRICKS.defaultBlockState());
		this.c.fill(213, LOW - 9, 233, 214, LOW, 234, (x, y, z) -> Blocks.AIR.defaultBlockState());
		this.c.fill(213, LOW - 9, 233, 214, LOW - 5, 234, (x, y, z) -> Blocks.WATER.defaultBlockState());
		this.c.solid(new net.minecraft.world.phys.AABB(213, LOW, 233, 215, LOW + 1.4, 235));
		this.c.prop("well_gear", 214.0, LOW + 1, 234.0, 90, 0);
		this.c.prop("bucket", 211.4, LOW, 235.4, 0, 0);
		this.c.prop("sign_scratch", 214.0, LOW + 0.3, 232.5 - 1.0, 0, 2);
		this.c.mark("upper.well", 211.0, LOW, 234.0, -90);
		// (Over its roller the rope comes that is pulled.)
		this.c.mark("rope.upper.gear", 213.9, LOW + 2.28, 234.0, -90);
		this.c.mark("upper.square", 216.5, LOW, 238.5, 110);
		this.c.mark("travel.upper", 218.0, LOW, 238.5, 90);

		// Old trees in stone rings, benches under them.
		for (double[] t : new double[][] {{208.0, 229.0, 3}, {220.0, 228.0, 7}, {207.6, 241.0, 12}}) {
			this.c.tube(t[0], LOW, t[1], 0.8, 1.6, LOW, (x, y, z) -> OsmaraBlocks.MASONRY.slab());
			this.c.set((int) t[0], LOW - 1, (int) t[1], OsmaraBlocks.SALT_TURF);
			this.c.prop("tree_wind", t[0], LOW, t[1], 0, (int) t[2]);
		}

		this.c.prop("bench_wood", 210.4, LOW, 229.4, -70, 0);
		this.c.prop("bench_iron", 219.2, LOW, 230.6, 0, 1);
		this.c.prop("bench_iron", 209.0, LOW, 237.0, -90, 0);
		Building.lamp(this.c, "lamp_double", 205.9, LOW, 235.0, 90, 0);
		Building.lamp(this.c, "lamp_street", 221.6, LOW, 235.0, 0, 2);
		Building.lamp(this.c, "lamp_street", 210.8, LOW, 225.6, 0, 3);
		Building.lamp(this.c, "lamp_street", 217.6, LOW, 242.8, 0, 4);
		Building.lights(this.c, 206.0, LOW + 5.5, 226.0, 216.5, LOW + 6.0, 223.5, 1, 9);
		this.c.prop("handcart", 206.6, LOW, 232.2, 30, 1);
		this.c.prop("planter", 212.6, LOW, 225.4, 0, 1);
		this.c.prop("salt_plant", 220.9, LOW, 226.0, 0, 9);
		this.c.prop("salt_plant", 208.4, LOW + 0.1, 228.2, 0, 13);
		this.c.prop("toy_blocks", 211.8, LOW, 239.6, 20, 0);
		this.c.prop("chalk_ground", 218.6, LOW, 233.6, 15, 0);
		this.c.prop("basket", 216.4, LOW, 235.6, 0, 1);
		this.c.prop("sign_post", 211.4, LOW, 241.6, 30, 0);

		// Idle places: at the well, on the benches, at the wall, before the school ...
		double[][] idle = {{216.2, LOW, 233.0, 60}, {219.2, LOW, 231.4, 0}, {210.4, LOW, 239.8, 200}, {223.0, LOW, 236.0, 130}, {204.0, LOW, 236.6, -100}, {193.0, LOW, 236.0, -20}, {214.0, LOW, 246.5, 0},
				{231.0, LOW, 246.8, -80}};

		for (int i = 0; i < idle.length; i++) {
			this.c.mark("upper.idle." + (i + 1), idle[i][0], idle[i][1], idle[i][2], (float) idle[i][3]);
		}

		this.c.zone("area.uppertown", 176, 90, 202, 236, 130, 262, false);
	}

	// --- Gate, walls ---------------------------------------------------------------------------------------

	/** The gatehouse over the stair street: two square towers, an arch, a guard's room, a wooden walk behind the battlements. */
	private void gate() {
		Style s = Style.stone(OsmaraBlocks.ROOF_SEA, 71).wall(STONE);
		int top = LOW + 7;

		for (int z0 : new int[] {232, 241}) {
			this.c.fill(228, LOW - 1, z0, 232, top + 1, z0 + 3, STONE);
			this.c.clear(229, LOW, z0 + 1, 231, LOW + 3, z0 + 2);
			this.c.clear(229, LOW + 5, z0 + 1, 231, top + 1, z0 + 2);
		}

		this.c.fill(228, LOW + 6, 236, 232, top, 240, STONE);
		this.c.clear(228, LOW, 236, 232, LOW + 5, 240);
		Building.arch(this.c, 232, LOW, 238, Direction.EAST, 5, 6, 5, OsmaraBlocks.QUAY);
		Building.arch(this.c, 228, LOW, 238, Direction.WEST, 5, 6, 1, OsmaraBlocks.MASONRY);

		// The street runs on under it.
		for (int x = 228; x <= 232; x++) {
			for (int z = 236; z <= 240; z++) {
				this.c.set(x, LOW - 1, z, PAVING.at(x, LOW, z));
			}
		}

		// Towers: roofs, slits, the room of the watch.
		for (int z0 : new int[] {232, 241}) {
			Building.hip(this.c, 228, top + 2, z0, 232, z0 + 3, s.gable().over(1).pitch(1.0));
			Building.window(this.c, Building.Window.TALL, 232, LOW + 5, z0 + 1, Direction.EAST, s, 1);
			Building.window(this.c, Building.Window.SMALL, 228, LOW + 6, z0 + 2, Direction.WEST, s, 2);
			Building.window(this.c, Building.Window.BARRED, 232, LOW + 1, z0 + 2, Direction.EAST, s, 3);
		}

		Building.door(this.c, Building.Door.PLAIN, 228, LOW, 242, Direction.WEST, s, 3);
		Building.door(this.c, Building.Door.PLAIN, 228, LOW, 234, Direction.WEST, s, 3);
		// The walk over the arch, with battlements on both sides.
		for (int z = 236; z <= 240; z++) {
			for (int x : new int[] {228, 232}) {
				this.c.set(x, top + 1, z, z % 2 == 0 ? Blocks.END_STONE_BRICKS.defaultBlockState() : OsmaraBlocks.MASONRY.slab());
			}
		}

		for (int z : new int[] {235, 241}) {
			this.c.clear(230, top, z, 230, top + 1, z);
			this.c.set(230, top - 1, z, OsmaraBlocks.MASONRY.full());
		}

		Building.ladder(this.c, 229, LOW, 242, Direction.EAST, LOW + 5);
		this.c.clear(229, LOW + 4, 242, 229, LOW + 4, 242);
		Building.ladder(this.c, 229, LOW, 242, Direction.EAST, LOW + 6);
		this.c.fill(229, LOW + 6, 233, 231, LOW + 6, 234, OsmaraBlocks.DRIFTWOOD);
		this.c.fill(230, LOW + 6, 242, 231, LOW + 6, 243, OsmaraBlocks.DRIFTWOOD);
		this.c.set(229, LOW + 6, 243, OsmaraBlocks.DRIFTWOOD.full());
		// Who sits here: two old men and their game.
		this.c.prop("table_round", 230.6, LOW, 234.0, 0, 0);
		this.c.prop("stool", 229.5, LOW, 233.6, -90, 0);
		this.c.prop("cups", 230.6, LOW + 0.77, 234.1, 0, 1);
		this.c.prop("coat_rack", 230.6, LOW, 233.5, 0, 2);
		Building.lamp(this.c, "lantern_hung", 230.0, LOW + 3, 234.0, 0, 0);
		this.c.prop("crate_long", 230.9, LOW, 242.6, 90, 0);
		this.c.prop("oars", 231.0, LOW, 243.4, 180, 0);
		Building.lamp(this.c, "lamp_cage", 230.6, LOW + 2.0, 242.5, 0, 0);
		Building.lamp(this.c, "lantern_hung", 230.5, LOW + 5, 238.5, 0, 2);
		this.c.prop("crest_banner", 233.5, LOW + 4.6, 234.0, -90, 0);
		this.c.prop("crest_banner", 233.5, LOW + 4.6, 243.0, -90, 1);
		Building.lamp(this.c, "lamp_wall", 233.5, LOW + 2.4, 235.4, -90, 0);
		Building.lamp(this.c, "lamp_wall", 227.5, LOW + 2.4, 235.4, 90, 0);
		Building.lamp(this.c, "lamp_wall", 227.5, LOW + 2.4, 241.6, 90, 1);
		this.c.prop("upper_telescope", 230.5, top + 1, 238.0, -90, 0);
		this.c.prop("salt_plant", 227.4, LOW, 243.6, 0, 2);

		// The leaves of the gate: open they stand along the walls.
		BlockState leaf = OsmaraBlocks.BOATWOOD.full();

		for (int x = 229; x <= 230; x++) {
			for (int y = LOW; y <= LOW + 2; y++) {
				this.c.set(x, y, 236, Building.shutter(OsmaraBlocks.BOATWOOD, Direction.SOUTH, true, false));
				this.c.set(x, y, 240, Building.shutter(OsmaraBlocks.BOATWOOD, Direction.NORTH, true, false));
			}
		}

		this.c.overlay("upper.gate.shut", () -> {
			// The leaves have left the walls.
			this.c.clear(229, LOW, 236, 229, LOW + 2, 236);
			this.c.clear(229, LOW, 240, 229, LOW + 2, 240);

			for (int z = 236; z <= 240; z++) {
				for (int y = LOW; y <= LOW + 5; y++) {
					double r = Math.hypot(z - 238.0, Math.max(0, y - LOW - 3));

					if (r < 2.7 && (y <= LOW + 2 || this.c.open(230, y, z))) {
						this.c.set(230, y, z, y == LOW + 1 || y == LOW + 4 ? Building.axis(Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState(), Direction.Axis.Z) : z == 238 ? OsmaraBlocks.DRIFTWOOD.full() : leaf);
					}
				}
			}

			// A barred opening, to see who knocks.
			BlockState bars = Blocks.IRON_BARS.defaultBlockState().setValue(net.minecraft.world.level.block.IronBarsBlock.NORTH, true).setValue(net.minecraft.world.level.block.IronBarsBlock.SOUTH, true);

			for (int z = 238; z <= 239; z++) {
				this.c.set(230, LOW + 1, z, bars);
				this.c.set(230, LOW + 2, z, bars);
			}

			this.c.prop("notices", 231.5, LOW + 1.5, 237.0, -90, 2);
			this.c.prop("crate_wood", 228.4, LOW, 236.6, 10, 1);
		});
		this.c.mark("upper.gate", 227.0, LOW, 238.5, -90);
		this.c.mark("upper.gate.out", 234.6, LOW, 238.5, 90);
		this.c.mark("upper.stairs.top", 235.5, LOW, 238.5, 90);
		this.c.mark("upper.gate.walk", 230.5, top + 1, 239.6, -90);
	}

	/** The parapet along the edge: benches, a view over the roofs of the harbour. */
	private void eastWall() {
		for (int z = 200; z <= 266; z++) {
			if (z >= 232 && z <= 244 || z > 262) {
				continue;
			}

			int x = 234;
			this.c.down(x, LOW - 1, z, STONE);
			this.c.set(x, LOW, z, STONE.at(x, LOW, z));
			boolean post = z % 6 == 0;
			this.c.set(x, LOW + 1, z, post ? Blocks.END_STONE_BRICKS.defaultBlockState() : Noise.hash(x, z, 4, 73) < 0.08 ? Blocks.AIR.defaultBlockState() : OsmaraBlocks.MASONRY.slab());

			if (post) {
				this.c.set(x, LOW + 2, z, OsmaraBlocks.MASONRY.slab());
			}
		}

		this.c.fill(228, LOW - 1, 262, 234, LOW, 262, STONE);
		this.c.fill(228, LOW + 1, 262, 234, LOW + 1, 262, OsmaraBlocks.MASONRY.slab());
		this.c.prop("bench_stone", 232.7, LOW, 228.5, -90, 3);
		this.c.prop("tree_wind", 230.4, LOW, 226.6, 0, 21);
		this.c.prop("tamarisk", 232.0, LOW, 230.6, 0, 1);
		Building.lamp(this.c, "lamp_crook", 233.1, LOW, 225.0, -90, 1);
	}

	/** Where the road of the highlands comes in: a plain arch, two jaws of a great fish as its posts. */
	private void northArch() {
		this.c.fill(203, LOW - 2, 204, 206, LOW + 6, 205, STONE);
		this.c.fill(211, LOW - 2, 204, 214, LOW + 6, 205, STONE);
		this.c.fill(207, LOW + 5, 204, 210, LOW + 7, 205, STONE);

		for (int x : new int[] {207, 210}) {
			this.c.set(x, LOW + 4, 204, OsmaraBlocks.MASONRY.stairs(x == 207 ? Direction.WEST : Direction.EAST, true));
			this.c.set(x, LOW + 4, 205, OsmaraBlocks.MASONRY.stairs(x == 207 ? Direction.WEST : Direction.EAST, true));
		}

		this.c.fill(203, LOW + 7, 204, 206, LOW + 7, 205, OsmaraBlocks.MASONRY.slab());
		this.c.fill(211, LOW + 7, 204, 214, LOW + 7, 205, OsmaraBlocks.MASONRY.slab());
		this.c.fill(206, LOW + 8, 204, 211, LOW + 8, 205, OsmaraBlocks.ROOF_SEA.slab());
		this.c.fill(215, LOW, 205, 233, LOW, 205, STONE);
		this.c.fill(215, LOW + 1, 205, 233, LOW + 1, 205, OsmaraBlocks.MASONRY.slab());

		this.c.prop("bone_rib", 206.4, LOW, 202.8, 180, 0);
		this.c.prop("bone_rib", 211.2, LOW, 202.8, 180, 2);
		Building.lamp(this.c, "lamp_wall", 206.0, LOW + 2.6, 206.5, 0, 0);
		Building.lamp(this.c, "lamp_wall", 212.0, LOW + 2.6, 203.5, 180, 1);
		this.c.prop("crest_banner", 209.0, LOW + 6.4, 206.5, 0, 0);
		this.c.prop("ribbons", 208.0, LOW + 4.0, 203.6, 0, 3);
		this.c.mark("upper.north", 209.0, LOW, 207.6, 180);
		this.c.prop("tamarisk", 214.0, LOW, 207.0, 0, 4);
		this.c.prop("rock_cluster", 201.8, HIGH - 3, 203.0, 0, 5);
	}

	// --- To the House of Names -------------------------------------------------------------------------------

	/** The way south to the House: between low walls with small lamps, then broad steps. */
	private void axis() {
		for (int z = 240; z <= 261; z++) {
			for (int x = 190; x <= 197; x++) {
				double across = Math.abs(x + 0.5 - 194.0);
				int feet = z < 254 ? LOW : Math.min(HIGH, LOW + (z - 254) / 2 + ((z - 254) % 2 == 1 ? 1 : 0));

				if (across > 3.0) {
					continue;
				}

				this.c.set(x, LOW - 1, z, Canvas.state(across < 1.0 ? Blocks.END_STONE : across > 2.0 ? OsmaraBlocks.QUAY_BLOCK : PAVING.at(x, LOW, z)));
				this.c.clear(x, LOW, z, x, LOW + 6, z);
			}
		}

		// Eight half steps, each two deep, the full width of the forecourt's gate.
		for (int i = 0; i < 8; i++) {
			int z = 254 + i;
			double feet = LOW + (i + 1) * 0.5;
			// (Beside the school they leave its wall alone.)
			int east = z <= 259 ? 197 : 199;

			for (int x = 188; x <= east; x++) {
				this.c.clear(x, LOW, z, x, HIGH + 4, z);
				int full = (int) Math.floor(feet);
				this.c.fill(x, LOW - 1, z, x, full - 1, z, STONE);

				if (feet > full) {
					this.c.set(x, full, z, OsmaraBlocks.MASONRY.slab());
				}
			}

			for (int x : new int[] {187, east + 1}) {
				this.c.fill(x, LOW - 1, z, x, HIGH - (i < 3 ? 2 : i < 6 ? 1 : 0), z, STONE);
				this.c.set(x, HIGH - (i < 3 ? 1 : i < 6 ? 0 : -1), z, OsmaraBlocks.MASONRY.slab());
			}
		}

		for (int side = -1; side <= 1; side += 2) {
			for (int i = 0; i < 3; i++) {
				double x = 194 + side * 3.6;
				double z = 243.0 + i * 4.2;

				if (side > 0 || i != 1) {
					this.c.fill((int) Math.floor(x), LOW, (int) z, (int) Math.floor(x), LOW, (int) z, OsmaraBlocks.MASONRY.wall);
					Bits.glow(this.c, "grave_lamp", Math.floor(x) + 0.5, LOW + 1, Math.floor(z) + 0.5, 0, i, 11);
				}

				this.c.prop("salt_plant", x + side * 1.1, LOW, z + 2.0, 0, 3 + i * 5 + (side > 0 ? 1 : 0));
			}
		}

		this.c.prop("wind_bells", 194.0, LOW, 252.4, 0, 0);
	}

	/** The forecourt: the great anchor, more bells, the wall over the road, the row of small stones. */
	private void forecourt() {
		for (int x = 182; x <= 207; x++) {
			for (int z = 262; z <= 273; z++) {
				double across = Math.abs(x + 0.5 - 194.0);
				double r = Math.hypot(across, z + 0.5 - 267.5);

				if (across < 11.5 || z > 264) {
					Object of = across < 1.2 || r > 4.0 && r < 5.0 ? OsmaraBlocks.QUAY_BLOCK : r > 7.5 && Noise.hash(x, z, 5, 75) < 0.3 ? OsmaraBlocks.SHELL_GRIT : PAVING.at(x, HIGH, z);
					this.c.set(x, HIGH - 1, z, Canvas.state(of));
					this.c.air(x, HIGH, z);
				}
			}
		}

		Land.retain(this.c, 207, 260, 207, 300, HIGH, Direction.EAST, 7, STONE, COPING, LOW_WALL);
		Land.retain(this.c, 201, 261, 207, 261, HIGH, Direction.NORTH, 5, STONE, COPING, LOW_WALL);
		Land.retain(this.c, 180, 261, 186, 261, HIGH, Direction.NORTH, 5, STONE, COPING, LOW_WALL);
		this.c.prop("anchor_great", 187.2, HIGH, 267.4, -12, 0);
		this.c.prop("wind_bells", 200.6, HIGH, 265.4, 0, 1);
		this.c.prop("wind_bells", 203.4, HIGH, 268.0, -60, 2);
		this.c.prop("bench_stone", 201.6, HIGH, 271.6, 180, 0);
		this.c.prop("tree_wind", 183.6, HIGH, 270.8, 0, 5);
		this.c.prop("tamarisk", 205.0, HIGH, 263.4, 0, 2);
		this.c.prop("salt_plant", 184.8, HIGH, 264.0, 0, 8);
		this.c.prop("salt_plant", 183.4, HIGH, 266.0, 0, 10);
		this.c.prop("salt_plant", 189.8, HIGH, 272.6, 0, 3);
		this.c.prop("salt_plant", 199.0, HIGH, 272.4, 0, 14);
		Building.lamp(this.c, "lamp_crook", 190.4, HIGH, 263.0, 0, 1);
		Building.lamp(this.c, "lamp_crook", 197.6, HIGH, 263.0, 0, 2);

		// A row of small stones: ships, not people.
		for (int i = 0; i < 5; i++) {
			this.c.prop("grave_bow", 181.4, HIGH, 276.5 + i * 4.6, 90 + 8 * (i % 3 - 1), new int[] {4, 11, 2, 6, 15}[i] + 16 * i);

			if (i % 2 == 0) {
				Bits.glow(this.c, "grave_lamp", 180.6, HIGH, 278.6 + i * 4.6, 0, i, 9);
			}
		}

		this.c.mark("names.forecourt", 194.0, HIGH, 266.0, 0);
	}

	/** A stone arch over the road, from the forecourt to the hill. */
	private void bridge() {
		for (int x = 207; x <= 219; x++) {
			for (int z = 269; z <= 272; z++) {
				boolean edge = z == 269 || z == 272;
				double u = (x + 0.5 - 213.5) / 6.0;
				int under = HIGH - 2 - (int) Math.round(4.6 * (1.0 - Math.sqrt(Math.max(0.0, 1.0 - u * u))));
				this.c.fill(x, Math.min(HIGH - 1, under), z, x, HIGH - 1, z, edge ? STONE : (a, b, e) -> b == HIGH - 1 ? PAVING.at(a, b, e) : STONE.at(a, b, e));
				this.c.clear(x, HIGH, z, x, HIGH + 2, z);

				if (edge) {
					this.c.set(x, HIGH, z, x % 6 == 3 ? Blocks.END_STONE_BRICKS.defaultBlockState() : LOW_WALL);

					if (x % 6 == 3) {
						this.c.set(x, HIGH + 1, z, OsmaraBlocks.MASONRY.slab());
					}
				}
			}
		}

		this.c.clear(207, HIGH, 270, 207, HIGH + 2, 271);
		Building.street(this.c, Street.UPPER, 2, 31, new double[] {219, HIGH, 271}, new double[] {223, HIGH, 272}, new double[] {226, 105.5, 279}, new double[] {228.5, LOOKOUT, 285});
		Building.lamp(this.c, "lamp_crook", 220.4, HIGH, 268.8, 0, 3);
		this.c.prop("tamarisk", 222.4, 104, 268.4, 0, 6);
	}

	/** The lookout: a round of low walls on the hill, a telescope, a signal mast; below it a niche somebody keeps. */
	private void lookout() {
		double cx = 229.0;
		double cz = 289.5;
		this.c.disc(cx, LOOKOUT - 1, cz, 6.0, PAVING);
		this.c.disc(cx, LOOKOUT - 1, cz, 2.0, Canvas.mix(4, OsmaraBlocks.QUAY_BLOCK));
		this.c.tube(cx, LOOKOUT - 1, cz, 5.0, 6.1, LOOKOUT, (x, y, z) -> z < 285 && x < 231 && x > 226 ? (y < LOOKOUT ? PAVING.at(x, y, z) : Blocks.AIR.defaultBlockState()) : STONE.at(x, y, z));

		for (int x = 222; x <= 235; x++) {
			for (int z = 283; z <= 296; z++) {
				if (this.c.open(x, LOOKOUT + 1, z) && this.c.get(x, LOOKOUT, z).is(Blocks.END_STONE_BRICKS)) {
					this.c.set(x, LOOKOUT + 1, z, OsmaraBlocks.MASONRY.slab());
				}
			}

			for (int z = 283; z <= 296; z++) {
				double r = Math.hypot(x + 0.5 - cx, z + 0.5 - cz);

				if (r > 4.8 && r < 6.2) {
					this.c.down(x, LOOKOUT - 2, z, STONE);
				}
			}
		}

		// A way out to the south, to the track over the hill.
		this.c.clear(226, LOOKOUT, 293, 227, LOOKOUT + 2, 296);
		this.c.fill(226, LOOKOUT - 1, 293, 227, LOOKOUT - 1, 296, PAVING);
		this.c.prop("upper_telescope", 232.0, LOOKOUT, 288.6, -90, 0);
		this.c.prop("mast_rigging", 225.8, LOOKOUT, 292.4, 40, 1);
		this.c.prop("bench_wood", 229.6, LOOKOUT, 293.0, 180, 1);
		this.c.prop("table_low", 228.4, LOOKOUT, 291.6, 10, 1);
		this.c.prop("cups", 228.4, LOOKOUT + 0.43, 291.6, 0, 1);
		this.c.prop("wind_sock", 233.0, LOOKOUT, 292.2, 0, 1);
		this.c.prop("crate_long", 225.6, LOOKOUT, 288.4, 80, 1);
		this.c.prop("tide_bell_small", 226.0, LOOKOUT, 286.4, -60, 0);
		Building.lamp(this.c, "cairn_lamp", 231.6, LOOKOUT, 285.6, 0, 1);
		Building.span(this.c, "span_flags", 225.8, LOOKOUT + 6.4, 292.4, 233.0, LOOKOUT + 3.0, 292.2, 3);
		this.c.mark("upper.lookout", 231.0, LOOKOUT, 288.6, -90);
		this.c.mark("upper.lookout.seat", 229.6, LOOKOUT, 293.0, 180);
		this.c.mark("view.upper", 230.5, LOOKOUT, 290.6, -110);
		this.c.zone("in.upper.lookout", 223, LOOKOUT - 1, 283, 235, LOOKOUT + 6, 296, false);
	}

	// --- The walled garden --------------------------------------------------------------------------------------

	private void garden() {
		int x0 = 179;
		int x1 = 190;
		int z0 = 218;
		int z1 = 231;

		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean edge = x == x0 || x == x1 || z == z0;

				if (edge) {
					this.c.down(x, HIGH - 1, z, STONE);
					this.c.fill(x, HIGH, z, x, HIGH + 1, z, STONE);
					this.c.set(x, HIGH + 2, z, (x + z) % 5 == 0 ? Blocks.END_STONE_BRICKS.defaultBlockState() : OsmaraBlocks.MASONRY.slab());
				} else {
					boolean path = z == 224 || z == 225 || x == 184 || x == 185;
					this.c.set(x, HIGH - 1, z, path ? OsmaraBlocks.SHELL_GRIT : z < 224 ? OsmaraBlocks.HEATH : OsmaraBlocks.SALT_TURF);
					this.c.air(x, HIGH, z);
				}
			}
		}

		// The gate to the lane, an arch grown over.
		this.c.clear(x1, HIGH, 224, x1, HIGH + 2, 225);
		this.c.set(x1, HIGH + 2, 224, OsmaraBlocks.MASONRY.stairs(Direction.NORTH, true));
		this.c.set(x1, HIGH + 2, 225, OsmaraBlocks.MASONRY.stairs(Direction.SOUTH, true));
		this.c.fill(x1, HIGH + 3, 223, x1, HIGH + 3, 226, OsmaraBlocks.MASONRY.slab());
		this.c.prop("vines_wall", 191.5, HIGH + 1.8, 223.4, -90, 2);

		// Beds edged with stone, high and low plants, no two beds alike.
		int[][] beds = {{180, 219, 183, 223, 0}, {186, 219, 189, 223, 3}, {180, 226, 183, 230, 1}, {186, 226, 189, 230, 2}};

		for (int[] b : beds) {
			for (int x = b[0]; x <= b[2]; x++) {
				for (int z = b[1]; z <= b[3]; z++) {
					if (Noise.hash(x, z, 6, 79) > 0.62) {
						continue;
					}

					double px = x + 0.5 + 0.3 * (Noise.hash(x, z, 7, 79) - 0.5);
					double pz = z + 0.5 + 0.3 * (Noise.hash(x, z, 8, 79) - 0.5);
					int kind = Noise.hash(x, z, 9, 79) < 0.7 ? b[4] : 4;
					this.c.prop("salt_plant", px, HIGH, pz, 360 * Noise.hash(x, z, 3, 79), kind + 5 * (int) (40 * Noise.hash(x, z, 4, 79)));
				}
			}
		}

		// In the middle a basin, over the path a pergola of old oars.
		this.c.prop("dew_basin", 185.0, HIGH, 225.0, 0, 0);

		for (int x = 186; x <= 189; x += 3) {
			for (int z : new int[] {223, 226}) {
				this.c.fill(x, HIGH, z, x, HIGH + 2, z, OsmaraBlocks.DRIFTWOOD.fence);
			}

			this.c.fill(x, HIGH + 3, 222, x, HIGH + 3, 227, Building.axis(Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState(), Direction.Axis.Z));
		}

		this.c.fill(186, HIGH + 4, 224, 189, HIGH + 4, 224, OsmaraBlocks.DRIFTWOOD.slab());
		this.c.fill(186, HIGH + 4, 226, 189, HIGH + 4, 226, OsmaraBlocks.DRIFTWOOD.slab());

		for (int i = 0; i < 4; i++) {
			this.c.prop("vines_hung", 186.5 + i, HIGH + 2, 223.6 + 2.6 * Noise.hash(i, 1, 1, 80), 90 * i, i * 5 + 1);
		}

		this.c.prop("tree_wind", 181.6, HIGH, 228.0, 0, 9);
		this.c.prop("tamarisk", 181.0, HIGH, 220.6, 0, 3);
		this.c.prop("bench_wood", 183.6, HIGH, 226.4, 0, 2);
		this.c.prop("bucket", 186.6, HIGH, 225.6, 0, 0);
		this.c.prop("broom", 189.5, HIGH, 219.5, 0, 2);
		this.c.prop("basket", 184.4, HIGH, 222.4, 30, 1);
		Building.lamp(this.c, "lantern", 183.0, HIGH, 224.2, 0, 1);
		Building.lamp(this.c, "lantern_hung", 187.5, HIGH + 2, 225.0, 0, 1);
		this.c.mark("upper.garden", 185.5, HIGH, 227.4, 180);
		this.c.mark("upper.garden.seat", 183.6, HIGH, 226.4, 0);
	}
}
