package com.phiro.sabercraft.planet.area.oldquay;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Door;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the great house at the Old Quay, x 286-309, z 352-367: cellar, three floors, attic. First it is built whole;
 * then the years go over it ({@link #age}); the overlay {@code house.night22} takes the years away again. What stands in
 * the rooms: {@link HouseRooms}.
 */
public final class QuayHouse {
	/** Floors (the feet's height). */
	public static final int GROUND = 85;
	public static final int FIRST = 90;
	public static final int SECOND = 94;
	public static final int ATTIC = 98;
	public static final int CELLAR = 80;
	/** The door frame: the cell before the doorway's wall, and the way its front looks. */
	public static final double FRAME_X = 297.5;
	public static final double FRAME_Z = 357.5;
	public static final float FRAME_YAW = 90F;
	static final int X0 = 286;
	static final int X1 = 309;
	static final int Z0 = 352;
	static final int Z1 = 367;
	private static final Direction N = Direction.NORTH;
	private static final Direction S = Direction.SOUTH;
	private static final Direction E = Direction.EAST;
	private static final Direction W = Direction.WEST;
	static final Style STYLE = Style.plaster(OsmaraBlocks.PLASTER_BLUE, OsmaraBlocks.ROOF_CLAY, 3410).wood(OsmaraBlocks.BOATWOOD);
	private static final Paint INNER = Canvas.worn(3411, 0.05F, OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.PLASTER_ROSE);
	private static final Paint BRICK = Canvas.worn(3412, 0.3F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.BARNACLE_STONE, OsmaraBlocks.QUAY);
	private static final int BX0 = X0 - 2;
	private static final int BY0 = CELLAR - 4;
	private static final int BZ0 = Z0 - 5;
	private static final int BX1 = X1 + 3;
	private static final int BY1 = ATTIC + 12;
	private static final int BZ1 = Z1 + 3;

	private QuayHouse() {
	}

	static void build(Canvas c) {
		tunnel(c);
		cellar(c);
		body(c);
		rooms(c);
		stairs(c);
		openings(c);
		roof(c);
		Building.join(c, BX0, BY0, BZ0, BX1, BY1, BZ1);
		BlockState[] whole = copy(c);
		age(c);
		Building.join(c, BX0, BY0, BZ0, BX1, BY1, BZ1);
		HouseRooms base = new HouseRooms(c, false);
		base.furnish();
		HouseRooms.marks(c);
		c.overlay("house.lit", base::lit);
		c.overlay("house.candle", base::candle);
		c.overlay("house.night22", () -> {
			restore(c, whole);
			new HouseRooms(c, true).furnish();
		});
	}

	// --- Body ------------------------------------------------------------------------------------------

	private static void body(Canvas c) {
		c.clear(X0 - 1, GROUND - 1, Z0 - 1, X1 + 1, GROUND + 4, Z1 + 1);
		Building.shell(c, X0, GROUND, Z0, X1, Z1, STYLE, 4, 3, 3);
		// Stone and tiles where there is water and fire.
		c.fill(X0 + 1, GROUND - 1, Z0 + 1, 297, GROUND - 1, Z1 - 1, (x, y, z) -> Noise.hash(x, y, z, 611) < 0.6F ? OsmaraBlocks.TILES_FLOOR.state() : OsmaraBlocks.MASONRY.full());
		c.fill(299, GROUND - 1, 360, X1 - 1, GROUND - 1, Z1 - 1, OsmaraBlocks.TILES_FLOOR);
		c.fill(X0 + 1, FIRST - 1, 363, 297, FIRST - 1, Z1 - 1, OsmaraBlocks.TILES_SEA);

		// The timbers of the long front, so that it is not one flat sheet; a belt between the floors.
		for (int x : new int[] {292, 298, 304}) {
			c.fill(x, GROUND + 1, Z0, x, ATTIC - 1, Z0, STYLE.post());
			c.fill(x, GROUND + 1, Z1, x, ATTIC - 1, Z1, STYLE.post());
		}

		c.fill(X0, GROUND + 1, 359, X0, ATTIC - 1, 359, STYLE.post());
	}

	private static void wall(Canvas c, int x0, int y, int z0, int x1, int z1, int high) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int h = 0; h < high; h++) {
					c.set(x, y + h, z, h == 0 ? OsmaraBlocks.BOATWOOD.full() : INNER.at(x, y + h, z));
				}
			}
		}
	}

	private static void hole(Canvas c, int x, int y, int z, int high) {
		c.clear(x, y, z, x, y + high - 1, z);
	}

	/** The walls between the rooms. */
	private static void rooms(Canvas c) {
		// Ground floor: the hall with the way through to the garden; dining room, kitchen; the pantry.
		wall(c, 298, GROUND, Z0 + 1, 298, Z1 - 1, 4);
		hole(c, 298, GROUND, 356, 2);
		hole(c, 298, GROUND, 362, 2);
		wall(c, 299, GROUND, 359, X1 - 1, 359, 4);
		hole(c, 303, GROUND, 359, 3);
		hole(c, 304, GROUND, 359, 3);
		c.fill(302, GROUND, 359, 302, GROUND + 3, 359, STYLE.post());
		c.fill(305, GROUND, 359, 305, GROUND + 3, 359, STYLE.post());
		wall(c, X0 + 1, GROUND, 362, 292, 362, 4);
		wall(c, 292, GROUND, 362, 292, Z1 - 1, 4);
		hole(c, 290, GROUND, 362, 2);
		// First floor: the landing, the washroom, the dormitory.
		wall(c, 298, FIRST, Z0 + 1, 298, Z1 - 1, 3);
		hole(c, 298, FIRST, 357, 2);
		wall(c, X0 + 1, FIRST, 362, 297, 362, 3);
		hole(c, 294, FIRST, 362, 2);
		// Second floor: the study, the schoolroom, her room.
		wall(c, 298, SECOND, Z0 + 1, 298, Z1 - 1, 3);
		hole(c, 298, SECOND, 356, 2);
		hole(c, 298, SECOND, 363, 2);
		wall(c, 299, SECOND, 360, X1 - 1, 360, 3);
		wall(c, X0 + 1, SECOND, 361, 297, 361, 3);
		hole(c, 291, SECOND, 361, 2);
		// Beams under the ceilings one looks up to.
		BlockState beam = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();

		for (int x = 301; x <= 307; x += 3) {
			for (int z = Z0 + 1; z < Z1; z++) {
				if (z != 359 && c.isAir(x, GROUND + 3, z)) {
					c.set(x, GROUND + 3, z, Building.axis(beam, Direction.Axis.Z));
				}
			}
		}
	}

	/** A flight two wide along z; its first step lies in the cell {@code z}, the feet before it at {@code y}. */
	static void flight(Canvas c, int x0, int x1, int z, int dz, int y, int count) {
		Direction high = dz > 0 ? S : N;

		for (int i = 0; i < count; i++) {
			for (int x = x0; x <= x1; x++) {
				int pz = z + dz * i;
				c.clear(x, y + i + 1, pz, x, y + i + 3, pz);
				c.set(x, y + i, pz, OsmaraBlocks.BOATWOOD.stairs(high));

				if (i > 0 && c.open(x, y + i - 1, pz)) {
					c.set(x, y + i - 1, pz, OsmaraBlocks.BOATWOOD.stairs(high.getOpposite(), true));
				}
			}
		}
	}

	private static void stairs(Canvas c) {
		BlockState rail = OsmaraBlocks.BOATWOOD.fence.defaultBlockState();
		flight(c, 287, 288, 360, -1, GROUND, 5);
		flight(c, 287, 288, 360, -1, FIRST, 4);
		c.fill(289, FIRST, 356, 289, FIRST, 360, rail);
		c.fill(289, SECOND, 357, 289, SECOND, 360, rail);
		c.fill(287, SECOND, 360, 288, SECOND, 360, rail);
		// Rails along the free side of the flights.
		for (int i = 0; i < 4; i++) {
			c.set(289, GROUND + i + 1, 360 - i, i == 0 ? Blocks.AIR.defaultBlockState() : rail);
		}

		c.set(289, GROUND, 360, STYLE.post());
		c.set(289, GROUND + 1, 360, OsmaraBlocks.BOATWOOD.slab());

		for (int i = 1; i < 4; i++) {
			c.fill(289, GROUND, 360 - i, 289, GROUND + i, 360 - i, i == 3 ? rail : OsmaraBlocks.BOATWOOD.full());
		}

		// To the attic: narrow, in the middle of the upper corridor.
		flight(c, 293, 294, 355, 1, SECOND, 4);
		c.fill(292, ATTIC, 355, 292, ATTIC, 358, rail);
		c.fill(295, ATTIC, 355, 295, ATTIC, 358, rail);
		c.fill(293, ATTIC, 354, 294, ATTIC, 354, rail);
		// Down to the cellar, beside the way to the garden.
		for (int i = 0; i < 5; i++) {
			int z = 365 - i;
			int y = GROUND - 1 - i;

			for (int x = 293; x <= 294; x++) {
				c.clear(x, y + 1, z, x, y + 3, z);
				c.set(x, y, z, OsmaraBlocks.QUAY.stairs(S));
				c.down(x, y - 1, z, BRICK);
			}
		}

		c.fill(295, GROUND, 362, 295, GROUND, 365, rail);
		c.fill(293, GROUND, 361, 295, GROUND, 361, rail);
	}

	private static void openings(Canvas c) {
		Building.door(c, Door.DOUBLE, 293, GROUND, Z0, N, STYLE, 1);
		c.set(294, GROUND, Z0, OsmaraBlocks.BOATWOOD.door(S, false, true));
		c.set(294, GROUND + 1, Z0, OsmaraBlocks.BOATWOOD.door(S, true, true));
		// A canopy on brackets, as wide as three children with their arms stretched out.
		for (int x = 291; x <= 296; x++) {
			c.set(x, GROUND + 3, Z0 - 1, OsmaraBlocks.ROOF_CLAY.stairs(S));
			c.set(x, GROUND + 2, Z0 - 2, x == 291 || x == 296 ? OsmaraBlocks.ROOF_CLAY.topSlab() : OsmaraBlocks.ROOF_CLAY.topSlab());
		}

		c.set(291, GROUND + 2, Z0 - 1, OsmaraBlocks.BOATWOOD.stairs(S, true));
		c.set(296, GROUND + 2, Z0 - 1, OsmaraBlocks.BOATWOOD.stairs(S, true));
		Building.door(c, Door.HOOD, 296, GROUND, Z1, S, STYLE, 2);
		// Windows, each floor its own.
		Building.window(c, Window.SHUTTERED, 288, GROUND + 1, Z0, N, STYLE, 1);
		Building.window(c, Window.WIDE, 301, GROUND + 1, Z0, N, STYLE, 2);
		Building.window(c, Window.SHUTTERED, 306, GROUND + 1, Z0, N, STYLE, 3);
		Building.window(c, Window.SHUTTERED, 289, FIRST + 1, Z0, N, STYLE, 4);
		Building.window(c, Window.SHUTTERED, 301, FIRST + 1, Z0, N, STYLE, 6);
		Building.window(c, Window.SHUTTERED, 306, FIRST + 1, Z0, N, STYLE, 7);
		Building.window(c, Window.SMALL, 289, SECOND + 1, Z0, N, STYLE, 8);
		Building.window(c, Window.SMALL, 295, SECOND + 1, Z0, N, STYLE, 9);
		Building.window(c, Window.SHUTTERED, 301, SECOND + 1, Z0, N, STYLE, 10);
		Building.window(c, Window.SHUTTERED, 306, SECOND + 1, Z0, N, STYLE, 11);
		Building.window(c, Window.WIDE, 303, GROUND + 1, Z1, S, STYLE, 12);
		Building.window(c, Window.SMALL, 289, GROUND + 2, Z1, S, STYLE, 13);
		Building.window(c, Window.SMALL, 289, FIRST + 2, Z1, S, STYLE, 14);
		Building.window(c, Window.SMALL, 294, FIRST + 2, Z1, S, STYLE, 15);
		Building.window(c, Window.WIDE, 303, FIRST + 1, Z1, S, STYLE, 16);
		Building.window(c, Window.SHUTTERED, 290, SECOND + 1, Z1, S, STYLE, 17);
		Building.window(c, Window.SHUTTERED, 295, SECOND + 1, Z1, S, STYLE, 18);
		Building.window(c, Window.SHUTTERED, 302, SECOND + 1, Z1, S, STYLE, 19);
		Building.window(c, Window.SHUTTERED, 306, SECOND + 1, Z1, S, STYLE, 20);
		Building.window(c, Window.SHUTTERED, X1, GROUND + 1, 355, E, STYLE, 21);
		Building.window(c, Window.SHUTTERED, X1, FIRST + 1, 355, E, STYLE, 22);
		// The dormitory's bay looks to the sea and to the berth.
		Building.window(c, Window.BAY, X1, FIRST + 1, 360, E, STYLE, 23);
		Building.window(c, Window.SHUTTERED, X1, SECOND + 1, 356, E, STYLE, 24);
		Building.window(c, Window.SHUTTERED, X1, SECOND + 1, 363, E, STYLE, 25);
		Building.window(c, Window.TALL, X0, FIRST, 357, W, STYLE, 26);
		Building.window(c, Window.SHUTTERED, X0, FIRST + 1, 364, W, STYLE, 27);
		Building.window(c, Window.SHUTTERED, X0, SECOND + 1, 364, W, STYLE, 28);
		Building.window(c, Window.SMALL, X0, GROUND + 2, 364, W, STYLE, 29);
	}

	private static void roof(Canvas c) {
		Building.gable(c, X0, ATTIC, Z0, X1, Z1, Direction.Axis.X, STYLE.gable().over(1));
		Building.window(c, Window.ROUND, X1, ATTIC + 2, 359, E, STYLE, 31);
		Building.window(c, Window.ROUND, X0, ATTIC + 2, 360, W, STYLE, 32);
		Building.dormer(c, 291, ATTIC, Z0, N, STYLE);
		// (Its eave ends where the attic begins: it would hang over the head of the stair.)
		c.clear(293, ATTIC + 1, 355, 293, ATTIC + 1, 358);
		Building.dormer(c, 303, ATTIC, Z0, N, STYLE);
		Building.dormer(c, 300, ATTIC, Z1, S, STYLE);
		// The kitchen's chimney goes up outside the gable.
		int foot = c.top(X1 + 1, 364, GROUND) + 1;
		Paint brick = Canvas.worn(3413, 0.25F, OsmaraBlocks.MASONRY, OsmaraBlocks.QUAY, Blocks.END_STONE);
		c.fill(X1 + 1, foot, 363, X1 + 1, GROUND + 5, 365, brick);
		c.fill(X1 + 1, GROUND + 6, 364, X1 + 1, ATTIC + 8, 364, brick);
		c.set(X1 + 1, GROUND + 6, 363, OsmaraBlocks.MASONRY.stairs(S));
		c.set(X1 + 1, GROUND + 6, 365, OsmaraBlocks.MASONRY.stairs(N));
		c.set(X1 + 1, ATTIC + 9, 364, OsmaraBlocks.MASONRY.wall);
		c.set(X1 + 1, ATTIC + 10, 364, OsmaraBlocks.MASONRY.slab());
		Building.chimney(c, 297, ATTIC + 6, 356, 5, STYLE, 3);
	}

	// --- Below -----------------------------------------------------------------------------------------

	private static void vault(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1) {
		c.fill(x0 - 1, y0 - 1, z0, x1 + 1, y1 + 1, z1, (x, y, z) -> BRICK.at(x, y, z));
		c.clear(x0, y0, z0, x1, y1, z1);
	}

	/** The old drain from the town: where it ends there is a cellar full of children's paper boats. */
	private static void tunnel(Canvas c) {
		int y = 76;
		vault(c, 288, y, 322, 289, y + 2, 346);
		c.clear(288, y, 322, 289, y + 2, 322);

		for (int i = 0; i < 4; i++) {
			int z = 347 + i;
			vault(c, 288, y + i + 1, z, 289, y + i + 3, z);
			c.fill(288, y + i, z, 289, y + i, z, OsmaraBlocks.QUAY.stairs(S));
			c.fill(287, y - 1, z, 290, y + i - 1, z, BRICK);
		}

		vault(c, 288, CELLAR, 351, 289, CELLAR + 2, 351);

		// Rounded shoulders; a side niche with a bench.
		for (int z = 323; z <= 343; z++) {
			if (Noise.hash(1, y, z, 612) < 0.9F) {
				c.set(288, y + 2, z, OsmaraBlocks.QUAY.stairs(W, true));
				c.set(289, y + 2, z, OsmaraBlocks.QUAY.stairs(E, true));
			}
		}

		vault(c, 290, y, 333, 292, y + 2, 336);
		c.clear(289, y, 333, 290, y + 1, 336);
		c.prop("bench_wood", 292.3, y, 334.9, 90, 0);
		c.prop("doll", 292.2, y + 0.45, 334.4, 80, 9);
		c.prop("lantern_off", 291.6, y, 333.6, 20, 1);
		c.prop("oq_boots", 291.4, y, 336.4, 180, 5);
		c.prop("drawings", 292.5, y + 1.0, 335.6, 90, 3);
		c.prop("toy_boat", 288.7, y, 329.4, 100, 2);
		c.prop("rope_coil", 289.6, y, 341.2, 0, 0);
		c.prop("vines_hung", 289.0, y + 1, 338.6, 0, 2);
		c.prop("tide_mark", 289.5, y + 1.2, 326.4, 90, 1);
		Building.light(c, 288.5, y + 1, 330.5, 7);
		Building.light(c, 291.5, y + 1, 335.5, 8);
		Building.light(c, 289.5, y + 1, 343.5, 7);
	}

	private static void cellar(Canvas c) {
		c.fill(X0, CELLAR - 4, Z0, X1, GROUND - 2, Z1, BRICK);
		c.clear(X0 + 1, CELLAR, Z0 + 1, X1 - 1, GROUND - 2, Z1 - 1);
		c.clear(288, CELLAR, Z0, 289, CELLAR + 2, Z0);

		// The water: it came through the floor and stayed. Only the way along the wall is still dry.
		for (int x = X0 + 1; x < X1; x++) {
			for (int z = Z0 + 1; z < Z1; z++) {
				boolean dry = x <= 290 && z <= 361 || z >= 359 && z <= 361 && x <= 295 || z >= 361 && x <= 295 && x >= 292;
				boolean post = (x == 298 || x == 304) && (z == 357 || z == 362);

				if (post) {
					c.fill(x, CELLAR - 3, z, x, GROUND - 2, z, OsmaraBlocks.QUAY_BLOCK);
				} else if (!dry) {
					int floor = CELLAR - 2 - (x > 296 && Noise.hash(x / 2, 0, z / 2, 613) < 0.8F ? 1 : 0);

					for (int y = floor; y < CELLAR; y++) {
						c.water(x, y, z);
					}
				}
			}
		}

		// Boards on barrels lead on to the shelves.
		for (int x = 296; x <= 306; x++) {
			if (Noise.hash(x, 1, 3, 614) < 0.8F) {
				c.set(x, CELLAR - 1, 360, OsmaraBlocks.DRIFTWOOD.topSlab().setValue(BlockStateProperties.WATERLOGGED, true));
			}
		}

		for (int x = X0 + 4; x < X1; x += 5) {
			for (int z = Z0 + 1; z < Z1; z++) {
				if (c.isAir(x, GROUND - 2, z)) {
					c.set(x, GROUND - 2, z, Building.axis(Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState(), Direction.Axis.Z));
				}
			}
		}
	}

	// --- Years -----------------------------------------------------------------------------------------

	/** Everything twenty-two winters did to the house. */
	private static void age(Canvas c) {
		Building.weather(c, X0, GROUND, Z0, X1, ATTIC + 7, Z1, 0.42, 3414);

		for (int x = X0 - 1; x <= X1 + 1; x++) {
			for (int z = Z0 - 1; z <= Z1 + 1; z++) {
				for (int y = GROUND; y <= ATTIC + 11; y++) {
					BlockState s = c.get(x, y, z);
					float r = Noise.hash(x, y, z, 615);

					if (s.is(Blocks.GLASS_PANE) && r < 0.4F) {
						// (Not where the children looked out: that pane held.)
						if (x < X1 || y != FIRST + 1) {
							c.air(x, y, z);
						}
					} else if ((s.is(OsmaraBlocks.ROOF_CLAY.stairs) || s.is(OsmaraBlocks.ROOF_CLAY.block)) && y >= ATTIC && hole(x, z)) {
						c.air(x, y, z);
					} else if (s.is(OsmaraBlocks.BOATWOOD.trapdoor) && r < 0.3F) {
						c.air(x, y, z);
					} else if (s.is(OsmaraBlocks.BOATWOOD.fence) && r < 0.12F) {
						c.air(x, y, z);
					}
				}
			}
		}

		// Boards missing in the attic's floor and in the upper corridor; damp stone in the wash place.
		c.clear(290, ATTIC - 1, 363, 291, ATTIC - 1, 364);
		c.set(292, ATTIC - 1, 364, OsmaraBlocks.DRIFTWOOD.topSlab());
		// Salt blew in: through the door, the broken panes, the hole in the roof.
		Changes.drift(c, 293.5, 353.4, 3.3, 2.9, 0.18, GROUND + 2);
		Changes.drift(c, 288.0, 354.0, 1.8, 2.0, 0.18, GROUND + 2);
		Changes.drift(c, 301.5, 353.2, 2.9, 2.0, 0.17, GROUND + 1);
		Changes.drift(c, 296.5, 366.6, 2.0, 1.8, 0.15, GROUND + 1);
		Changes.drift(c, 303.0, 366.4, 2.9, 1.8, 0.15, GROUND + 1);
		Changes.drift(c, 289.0, 353.0, 2.2, 2.0, 0.15, FIRST + 2);
		Changes.drift(c, 301.5, 353.4, 2.2, 1.8, 0.15, FIRST + 1);
		Changes.drift(c, 289.5, 365.6, 2.9, 2.2, 0.18, FIRST + 1);
		Changes.drift(c, 301.4, 353.6, 2.4, 2.2, 0.18, SECOND + 1);
		Changes.drift(c, 290.4, 364.4, 2.9, 2.4, 0.21, SECOND + 2);
		Changes.drift(c, 291.0, 363.4, 4.4, 2.9, 0.42, ATTIC + 2);
		Changes.drift(c, 306.6, 359.6, 2.9, 2.4, 0.21, ATTIC + 2);
	}

	/** Where the storm took the tiles. */
	private static boolean hole(int x, int z) {
		return Math.hypot((x - 291.0) / 3.4, (z - 364.0) / 2.2) < 0.8 + 0.4 * Noise.hash(x, 0, z, 616) || Noise.hash(x, 1, z, 617) < 0.03F;
	}

	private static BlockState[] copy(Canvas c) {
		BlockState[] all = new BlockState[(BX1 - BX0 + 1) * (BY1 - BY0 + 1) * (BZ1 - BZ0 + 1)];
		int i = 0;

		for (int x = BX0; x <= BX1; x++) {
			for (int y = BY0; y <= BY1; y++) {
				for (int z = BZ0; z <= BZ1; z++) {
					all[i++] = c.get(x, y, z);
				}
			}
		}

		return all;
	}

	/** Walls that nobody has let go yet. */
	private static BlockState mended(BlockState s) {
		return s == OsmaraBlocks.PLASTER_SAND.state() || s == OsmaraBlocks.PLASTER_ROSE.state() ? OsmaraBlocks.PLASTER_SAND_WHOLE.state()
				: s == OsmaraBlocks.PLASTER_BLUE.state() ? OsmaraBlocks.PLASTER_BLUE_WHOLE.state() : s;
	}

	/** Inside an overlay: the house as it was before the years, empty; the light of many lamps in it. */
	private static void restore(Canvas c, BlockState[] whole) {
		int i = 0;

		for (int x = BX0; x <= BX1; x++) {
			for (int y = BY0; y <= BY1; y++) {
				for (int z = BZ0; z <= BZ1; z++) {
					BlockState was = mended(whole[i++]);
					BlockState now = c.get(x, y, z);

					if (now == was) {
						continue;
					}

					boolean inside = x > X0 && x < X1 && z > Z0 && z < Z1 && y >= GROUND;

					if (OsmaraBlocks.anchor(now) || now.is(Blocks.LIGHT)) {
						c.set(x, y, z, was.isAir() ? Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, inside ? y >= ATTIC ? 6 : 9 : 0) : was);
					} else {
						// (A layer of salt on which something of the base hangs must not come back as air: nothing may hang there.)
						c.set(x, y, z, now.is(Blocks.SNOW) && was.isAir() ? Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, inside ? 8 : 0) : was);
					}
				}
			}
		}
	}
}
