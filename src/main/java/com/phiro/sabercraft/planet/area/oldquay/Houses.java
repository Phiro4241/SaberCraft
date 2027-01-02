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
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraBlocks.Family;

/**
 * Phase 34: the houses along the street of the Old Quay. Each was left in the middle of something: a feast, a packed trunk
 * for two, the night's bread. Doors stand open, nobody has been in since.
 */
final class Houses {
	private static final int F = Ground.F;
	private static final Direction N = Direction.NORTH;
	private static final Direction S = Direction.SOUTH;
	private static final Direction E = Direction.EAST;
	private static final Direction W = Direction.WEST;

	private Houses() {
	}

	static void build(Canvas c) {
		feast(c);
		couple(c);
		ruin(c);
		bakery(c);
	}

	// --- Hands -----------------------------------------------------------------------------------------

	/** Steps of a family inside a house: the first in the cell given, {@code count} high, {@code width} cells to the right hand of {@code up}. */
	static void climb(Canvas c, int x, int y, int z, Direction up, int width, int count, Family family) {
		Direction side = up.getClockWise();

		for (int i = 0; i < count; i++) {
			for (int k = 0; k < width; k++) {
				int px = x + up.getStepX() * i + side.getStepX() * k;
				int pz = z + up.getStepZ() * i + side.getStepZ() * k;
				c.clear(px, y + i + 1, pz, px, y + i + 3, pz);
				c.set(px, y + i, pz, family.stairs(up));

				if (i > 0 && c.open(px, y + i - 1, pz)) {
					c.set(px, y + i - 1, pz, family.stairs(up.getOpposite(), true));
				}
			}
		}
	}

	/** The leaf of a door that stands open (its wall cell, the side one goes in from). */
	static void ajar(Canvas c, int x, int y, int z, Direction out, Family wood) {
		c.set(x, y, z, wood.door(out.getOpposite(), false, true));
		c.set(x, y + 1, z, wood.door(out.getOpposite(), true, true));
	}

	/** Lets 22 winters go over a house: damaged walls, panes, shutters and railings gone, holes where {@code roof} and above are tiles. */
	static void age(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, int roof, double amount, double holes, int seed) {
		Building.weather(c, x0, y0, z0, x1, y1, z1, amount, seed);
		Noise where = new Noise(seed * 31L + 5);

		for (int x = x0 - 2; x <= x1 + 2; x++) {
			for (int z = z0 - 2; z <= z1 + 2; z++) {
				boolean open = where.at(x * 0.27, z * 0.27) > 1.0 - holes * 2.0 || Noise.hash(x, 3, z, seed) < holes * 0.12F;

				for (int y = y0; y <= y1; y++) {
					BlockState s = c.get(x, y, z);
					float r = Noise.hash(x, y, z, seed + 1);

					if (s.is(Blocks.GLASS_PANE) && r < 0.5F || s.is(OsmaraBlocks.BOATWOOD.trapdoor) && r < 0.3F || s.is(OsmaraBlocks.DRIFTWOOD.trapdoor) && r < 0.3F
							|| (s.is(OsmaraBlocks.BOATWOOD.fence) || s.is(OsmaraBlocks.DRIFTWOOD.fence)) && r < 0.1F) {
						c.air(x, y, z);
					} else if (open && y >= roof && tile(s)) {
						c.air(x, y, z);
					}
				}
			}
		}
	}

	private static boolean tile(BlockState s) {
		for (Family f : new Family[] {OsmaraBlocks.ROOF_CLAY, OsmaraBlocks.ROOF_SEA, OsmaraBlocks.DRIFTWOOD}) {
			if (s.is(f.stairs) || s.is(f.block) || s.is(f.slab)) {
				return true;
			}
		}

		return false;
	}

	/** Pale light in a room, enough to find one's way (by day it comes through the holes, at night from the moons). */
	static void pale(Canvas c, int level, double... xyz) {
		for (int i = 0; i < xyz.length; i += 3) {
			Building.light(c, xyz[i], xyz[i + 1], xyz[i + 2], level);
		}
	}

	// --- A feast ---------------------------------------------------------------------------------------

	/** x 277-284, z 329-337: garlands under the ceiling, a cake with seven candles, seven plates. */
	private static void feast(Canvas c) {
		int x0 = 277;
		int x1 = 284;
		int z0 = 329;
		int z1 = 337;
		int up = F + 4;
		Style s = Style.plaster(OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.ROOF_SEA, 3420);
		c.clear(x0, F, z0, x1 + 1, F + 14, z1 + 1);
		int top = Building.shell(c, x0, F, z0, x1, z1, s, 3, 3);
		int ridge = Building.gable(c, x0, top, z0, x1, z1, Direction.Axis.Z, s.gable());
		climb(c, 282, F, 330, W, 1, 4, OsmaraBlocks.BOATWOOD);
		c.fill(280, up, 331, 282, up, 331, OsmaraBlocks.BOATWOOD.fence);
		c.fill(278, F + 3, 330, 278, F + 3, 330, OsmaraBlocks.BOATWOOD.full());
		Building.door(c, Door.HOOD, x1, F, 333, E, s, 1);
		ajar(c, x1, F, 333, E, s.wood());
		Building.window(c, Window.SHUTTERED, x1, F + 1, 336, E, s, 2);
		Building.window(c, Window.SHUTTERED, 280, F + 1, z1, S, s, 3);
		Building.window(c, Window.BAY, x1, up + 1, 333, E, s, 4);
		Building.window(c, Window.SHUTTERED, 279, up + 1, z1, S, s, 5);
		Building.window(c, Window.SMALL, 282, up + 1, z1, S, s, 6);
		Building.window(c, Window.SMALL, 281, up + 1, z0, N, s, 7);
		Building.chimney(c, 278, top + 1, 335, ridge - top + 1, s, 9);
		age(c, x0, F, z0, x1, ridge + 1, z1, top, 0.4, 0.2, 3421);
		// (What is left of the gable, whole again round its window.)
		c.fill(279, top, z1, 282, top + 2, z1, (x, y, z) -> c.open(x, y, z) ? OsmaraBlocks.DRIFTWOOD.full() : null);
		Building.window(c, Window.ROUND, 280, top + 1, z1, S, s, 8);
		Changes.drift(c, 283.8, 333.5, 1.6, 1.2, 0.13, F + 1);
		Changes.drift(c, 283.2, 334.0, 1.8, 1.4, 0.13, up + 1);
		Building.join(c, x0 - 2, F, z0 - 2, x1 + 3, ridge + 2, z1 + 2);

		double t = F + 0.76;
		c.prop("table_long", 280.6, F, 334.2, 0, 2);
		c.prop("bread", 280.7, t, 334.2, 30, 2);
		c.prop("candles_off", 281.35, t, 334.15, 0, 0);
		c.prop("meal", 279.8, t, 333.95, 180, 1);
		c.prop("meal", 280.4, t, 334.5, 0, 2);
		c.prop("cups", 281.6, t, 334.4, 10, 1);
		c.prop("toy_boat", 279.75, t, 334.45, 200, 3);
		c.prop("fruit_bowl", 280.1, t, 334.25, 0, 1);

		for (int i = 0; i < 3; i++) {
			c.prop("chair_wood", 279.7 + i * 0.95, F, 333.2 - (i == 1 ? 0.2 : 0), i == 1 ? 24 : 0, 1);
			c.prop("chair_wood", 279.7 + i * 0.95, F, 335.2 + (i == 2 ? 0.25 : 0), i == 2 ? 150 : 180, i == 0 ? 2 : 1);
		}

		c.prop("doll", 279.7, F + 0.46, 333.2, 0, 4);
		c.prop("oq_boots", 283.0, F, 336.4, 160, 2);
		Building.span(c, "span_flags", 278.1, F + 2.85, 331.2, 283.9, F + 2.85, 336.8, 3);
		Building.span(c, "span_flags", 283.9, F + 2.85, 331.2, 278.1, F + 2.85, 336.8, 8);
		c.prop("lamp_oil_hung_off", 280.5, F + 2, 333.5, 0, 0);
		c.prop("stove_iron_off", 278.5, F, 335.4, -90, 1);
		c.prop("sink", 278.5, F, 332.6, -90, 1);
		c.prop("cupboard", 282.4, F, 336.66, 180, 1);
		c.prop("accordion", 283.3, F + 0.44, 335.4, 60, 0);
		c.prop("stool", 283.3, F, 335.4, 0, 0);
		c.prop("coat_rack", 283.5, F, 332.2, 90, 1);
		c.prop("drawings", 278.5, F + 1.3, 334.0, -90, 5);
		// Presents under the stairs.
		c.prop("crate_small", 279.9, F, 331.4, 12, 1);
		c.prop("crate_small", 279.5, F + 0.5, 331.5, 40, 2);
		c.prop("oq_thing", 280.9, F - 0.42, 331.5, 0, 5);
		c.prop("oq_ray", 280.5, F, 336.5, 180, 0);
		pale(c, 8, 281.5, F + 2, 335.5, 282.5, F + 1, 332.5, 279.5, F + 2, 332.5);

		c.prop("bed_wood", 278.7, up, 332.6, -90, 2);
		c.prop("bed_child", 278.4, up, 336.0, -90, 6);
		c.prop("bed_child", 280.6, up, 336.4, -90, 11);
		c.prop("wardrobe", 278.28, up, 334.4, -90, 2);
		c.prop("chest", 282.6, up, 335.4, 100, 1);
		c.prop("rug_round", 281.4, up, 333.4, 0, 2);
		c.prop("toy_blocks", 281.9, up, 334.4, 20, 2);
		c.prop("cushions", 284.4, up, 333.5, 90, 1);
		c.prop("mirror", 278.5, up + 1.0, 331.0, -90, 0);
		c.prop("curtain", 279.5, up + 0.7, 336.5, 180, 3);
		c.prop("feathers", 281.0, up, 332.2, 0, 0);
		c.prop("lamp_wall_off", 283.5, up + 1.3, 335.6, 90, 1);
		pale(c, 8, 281.5, up + 1, 333.5, 279.5, up + 1, 335.0);
		c.mark("oldquay.house1.door", 285.6, F, 333.5, 90);
		c.mark("oldquay.house1.in", 282.6, F, 334.0, 90);
		c.mark("oldquay.house1.up", 280.5, up, 334.5, -90);
		c.zone("in.oldquay.house1", x0, F - 1, z0, x1 + 1, top + 5, z1 + 1, true);
	}

	// --- Two old people --------------------------------------------------------------------------------

	/** x 293-301, z 328-335, under a ship's hull: two chairs at the stove, one trunk half packed. */
	private static void couple(Canvas c) {
		int x0 = 293;
		int x1 = 301;
		int z0 = 328;
		int z1 = 335;
		int up = F + 4;
		Style s = Style.hull(OsmaraBlocks.HULL_WHITE, 3430);
		c.clear(x0, F, z0, x1 + 1, F + 12, z1 + 1);
		int top = Building.shell(c, x0, F, z0, x1, z1, s, 3);
		int ridge = Building.hullRoof(c, x0, top, z0, x1, z1, Direction.Axis.X, 5, 2, Canvas.worn(3431, 0.2F, OsmaraBlocks.HULL_TEAL, OsmaraBlocks.HULL_RUST), OsmaraBlocks.ROOF_SEA, Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState());
		Building.door(c, Door.PORCH, 297, F, z1, S, s, 1);
		ajar(c, 297, F, z1, S, s.wood());
		Building.window(c, Window.SHUTTERED, 299, F + 1, z1, S, s, 2);
		Building.window(c, Window.SHUTTERED, 294, F + 1, z1, S, s, 3);
		Building.window(c, Window.SHOP, x0, F + 1, 332, W, s, 4);
		Building.window(c, Window.SMALL, x1, F + 1, 331, E, s, 5);
		c.clear(300, F + 3, 329, 300, F + 3, 329);
		Building.ladder(c, 300, F, 329, S, up);
		age(c, x0, F, z0, x1 + 2, ridge + 2, z1, top + 1, 0.45, 0.0, 3432);
		// Three plates of the hull have let go.
		c.clear(296, top + 2, 333, 298, top + 5, 334);
		Changes.drift(c, 297.4, 334.6, 1.8, 1.4, 0.14, F + 1);
		Building.join(c, x0 - 2, F, z0 - 2, x1 + 4, ridge + 2, z1 + 3);

		c.prop("stove_tiled_off", 296.5, F, 329.5, 0, 1);
		c.prop("chair_arm", 295.0, F, 330.4, -40, 0);
		c.prop("chair_arm", 298.1, F, 330.4, 40, 2);
		c.prop("table_side", 299.0, F, 329.4, 0, 0);
		c.prop("cups", 299.0, F + 0.6, 329.4, 0, 0);
		c.prop("books_stack", 294.3, F, 329.6, 0, 1);
		c.prop("rug_round", 296.5, F, 331.2, 0, 0);
		c.prop("table_round", 294.9, F, 333.0, 0, 1);
		c.prop("chair_wood", 294.1, F, 333.0, -90, 0);
		c.prop("chair_wood", 295.8, F, 333.2, 70, 0);
		c.prop("meal", 294.7, F + 0.76, 333.1, 90, 1);
		c.prop("meal", 295.15, F + 0.76, 332.9, -90, 1);
		c.prop("lantern_off", 294.9, F + 0.76, 332.65, 0, 0);
		c.prop("clock_stand", 300.5, F, 333.0, 90, 0);
		// What two people wanted to take along; and what they took back out again.
		c.prop("chest", 298.6, F, 333.3, 160, 1);
		c.prop("oq_papers", 298.4, F, 332.4, 0, 2);
		c.prop("sacks", 299.8, F, 334.3, 200, 0);
		c.prop("photos", 295.4, F + 1.3, 334.5, 180, 3);
		c.prop("shelf_shells", 294.0, F + 1.4, 329.5, 0, 1);
		c.prop("coat_rack", 299.4, F, 334.5, 180, 2);
		c.prop("lamp_oil_hung_off", 296.5, F + 2, 332.5, 0, 1);
		c.prop("vines_hung", 298.5, F + 2, 333.5, 0, 3);
		c.prop("oq_ray", 299.5, F, 334.5, 180, 0);
		pale(c, 8, 296.5, F + 2, 331.5, 299.5, F + 1, 332.0, 294.5, F + 1, 331.0);

		c.prop("bed_wood", 295.2, up, 331.0, -90, 0);
		c.prop("table_low", 295.0, up, 332.4, 0, 1);
		c.prop("radio", 295.0, up + 0.42, 332.4, 0, 1);
		c.prop("chest", 298.6, up, 330.2, 0, 2);
		c.prop("net_heap", 298.6, up, 333.0, 0, 0);
		c.prop("nest", 300.0, up, 333.2, 0, 0);
		pale(c, 8, 297.5, up + 1, 331.5);
		c.mark("oldquay.house2.door", 297.5, F, 337.4, 180);
		c.mark("oldquay.house2.in", 296.7, F, 332.6, 180);
		c.mark("oldquay.house2.loft", 297.4, up, 331.4, 90);
		c.zone("in.oldquay.house2", x0, F - 1, z0, x1 + 1, top + 5, z1 + 1, true);
	}

	// --- The broken house ------------------------------------------------------------------------------

	/** x 303-310, z 328-340: the sea side fell down; what is left stands open like a doll's house. */
	private static void ruin(Canvas c) {
		int x0 = 303;
		int x1 = 310;
		int z0 = 328;
		int z1 = 340;
		int up = F + 4;
		Style s = Style.stone(OsmaraBlocks.ROOF_CLAY, 3440);
		c.clear(x0, F, z0, x1, F + 14, z1);
		int top = Building.shell(c, x0, F, z0, x1, z1, s, 3, 3);
		int ridge = Building.gable(c, x0, top, z0, x1, z1, Direction.Axis.Z, s.gable());
		Building.window(c, Window.SHUTTERED, x0, F + 1, 331, W, s, 1);
		Building.window(c, Window.WIDE, x0, up + 1, 331, W, s, 2);
		Building.window(c, Window.SHUTTERED, x1, F + 1, 331, E, s, 3);
		Building.window(c, Window.SHUTTERED, 306, up + 1, z0, N, s, 4);
		Building.window(c, Window.SHUTTERED, x0, F + 1, 337, W, s, 5);
		Building.door(c, Door.PLAIN, x1, F, 337, E, s, 6);
		ajar(c, x1, F, 337, E, s.wood());
		Building.chimney(c, 304, top + 1, 329, ridge - top + 1, s, 7);
		age(c, x0, F, z0, x1, ridge + 1, z1, top, 0.5, 0.18, 3441);
		Noise edge = new Noise(3442L);

		for (int x = x0 - 2; x <= x1 + 2; x++) {
			for (int z = 330; z <= z1 + 2; z++) {
				double ragged = edge.at(x * 0.5, z * 0.5) * 1.6;
				boolean wall = x == x0 || x == x1 || z == z1;

				for (int y = F; y <= ridge + 2; y++) {
					double line = y >= top ? 331.4 : y >= up ? 333.2 : y == up - 1 ? 333.9 : wall ? 334.5 + Math.max(0, F + 3 - y) * 2.4 : 300;

					if (z > line + ragged && !(y == F && wall) || y >= F + 2 && z > 333 || !wall && y < up - 1 && z > 333 && y > F && c.get(x, y, z).isSolidRender()) {
						c.air(x, y, z);
					}
				}
			}
		}

		// What came down: a slope of stones, beams and tiles inside, and some of it out on the street.
		for (int x = x0 + 1; x < x1; x++) {
			for (int z = 334; z <= z1 - 1; z++) {
				double h = 1.5 - Math.hypot((x - 305.0) / 3.2, (z - 337.4) / 3.0) * 1.3 + edge.at(x * 0.7, z * 0.7) * 0.8;
				float r = Noise.hash(x, 0, z, 3443);

				if (h > 1.0) {
					c.set(x, F, z, r < 0.5F ? OsmaraBlocks.MASONRY.full() : OsmaraBlocks.SHELFSTONE.state());
				}

				if (h > 0.5) {
					c.set(x, h > 1.0 ? F + 1 : F, z, r < 0.6F ? OsmaraBlocks.MASONRY.slab() : r < 0.8F ? OsmaraBlocks.ROOF_CLAY.slab() : OsmaraBlocks.MASONRY.stairs(r < 0.9F ? E : S));
				}
			}
		}


		for (int z = 336; z <= 338; z++) {
			c.set(304, F + 1, z, Building.axis(Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState(), Direction.Axis.Z));
		}
		Building.join(c, x0 - 2, F, z0 - 2, x1 + 3, ridge + 2, z1 + 2);
		Changes.drift(c, 308.4, 338.4, 2.2, 2.0, 0.6, F + 2);
		c.prop("rubble_big", 304.8, F + 1, 338.8, 30, 0);
		c.prop("rubble", 308.2, F, 335.2, 0, 2);
		c.prop("rubble", 311.8, F, 334.2, 70, 4);

		// Below, in the dry corner: a kitchen in the middle of a morning.
		c.prop("table_plank", 306.4, F, 331.6, 0, 1);
		c.prop("chair_wood", 306.0, F, 330.8, 0, 1);
		c.prop("chair_wood", 307.0, F, 332.5, 170, 1);
		c.prop("meal", 306.0, F + 0.76, 331.4, 180, 2);
		c.prop("cups", 306.9, F + 0.76, 331.7, 0, 2);
		c.prop("stove_small_off", 304.6, F, 329.5, 0, 0);
		c.prop("pots_hung", 306.4, F + 1.7, 329.5, 0, 1);
		c.prop("cupboard", 308.6, F, 329.34, 0, 5);
		c.prop("wash_tub", 309.3, F, 332.4, 0, 2);
		pale(c, 7, 306.5, F + 1, 330.5, 307.5, F + 1, 333.0);

		// Above, and nobody could get there any more: a bed, a bath, a wall with a paper of small ships.
		c.prop("bed_iron", 304.8, up, 331.0, -90, 3);
		c.prop("wash_tub", 308.9, up, 331.4, 0, 1);
		c.prop("wardrobe", 309.72, up, 329.8, 90, 2);
		c.prop("mirror", 307.6, up + 1.0, 329.5, 0, 0);
		c.prop("rug_long", 307.0, up, 331.6, 90, 0);
		c.prop("chair_wood", 306.8, up, 329.7, 10, 1);
		c.prop("picture", 308.8, up + 1.2, 329.5, 0, 5);
		c.prop("curtain", 306.5, up + 0.7, 329.5, 0, 2);
		pale(c, 8, 307.5, up + 1, 330.5);
		c.mark("find.oldquay.1", 305.7, up, 330.0, 0);
		c.mark("leap.oldquay.leap1", 306.9, up, 331.8, 180);
		c.mark("oldquay.house3", 312.4, F, 337.5, 90);
		c.zone("in.oldquay.house3", x0, F - 1, z0, x1 + 1, top + 4, 334, true);
	}

	// --- The bakery ------------------------------------------------------------------------------------

	/** x 275-283, z 341-349: the oven, the dough's trough, the shelves full; the ladder to the apprentice's bed. */
	private static void bakery(Canvas c) {
		int x0 = 275;
		int x1 = 283;
		int z0 = 341;
		int z1 = 349;
		int up = F + 5;
		Style s = Style.stone(OsmaraBlocks.ROOF_CLAY, 3450).wood(OsmaraBlocks.BOATWOOD);
		c.clear(x0, F, z0, x1 + 1, F + 14, z1);
		int top = Building.shell(c, x0, F, z0, x1, z1, s, 4);
		int ridge = Building.gable(c, x0, top, z0, x1, z1, Direction.Axis.X, s.gable());
		Building.door(c, Door.ARCH, x1, F, 343, E, s, 1);
		ajar(c, x1, F, 343, E, s.wood());
		Building.window(c, Window.SHOP, x1, F + 1, 346, E, s, 2);
		Building.window(c, Window.SMALL, 279, F + 2, z1, S, s, 3);
		Building.window(c, Window.ROUND, x1, top + 1, 345, E, s, 4);

		// The oven: a hill of stones with a mouth, its chimney through the roof.
		c.fill(276, F, 343, 278, F + 2, 347, Canvas.worn(3451, 0.3F, OsmaraBlocks.MASONRY, OsmaraBlocks.QUAY, Blocks.END_STONE));
		c.clear(277, F + 1, 344, 278, F + 1, 346);
		c.set(278, F + 1, 344, OsmaraBlocks.QUAY.stairs(N, true));
		c.set(278, F + 1, 346, OsmaraBlocks.QUAY.stairs(S, true));
		c.set(278, F + 2, 345, OsmaraBlocks.QUAY.slab());
		c.set(278, F + 2, 344, OsmaraBlocks.MASONRY.slab());
		c.set(278, F + 2, 346, OsmaraBlocks.MASONRY.slab());
		c.set(278, F + 2, 343, OsmaraBlocks.MASONRY.stairs(W));
		c.set(278, F + 2, 347, OsmaraBlocks.MASONRY.stairs(W));
		c.fill(276, F + 3, 345, 276, F + 3, 345, OsmaraBlocks.MASONRY.full());
		Building.chimney(c, 276, top, 345, ridge - top + 2, s, 5);
		// (Up a post, not up the wall: there the roof is too low to get off it.)
		c.fill(280, F, 348, 280, F + 3, 348, OsmaraBlocks.BOATWOOD.full());
		Building.ladder(c, 280, F, 347, N, F + 4);
		age(c, x0, F, z0, x1, ridge + 1, z1, top, 0.4, 0.14, 3452);
		Changes.drift(c, 282.8, 343.4, 1.4, 1.4, 0.13, F + 1);
		Building.join(c, x0 - 1, F, z0 - 1, x1 + 3, ridge + 2, z1 + 1);

		c.prop("campfire_off", 277.5, F + 1, 345.5, 0, 0);
		c.prop("counter_2", 281.4, F, 345.0, -90, 0);
		c.prop("counter_2", 281.4, F, 347.0, -90, 1);
		c.prop("bread", 281.4, F + 0.9, 344.5, 0, 0);
		c.prop("bread", 281.35, F + 0.9, 345.2, 40, 1);
		c.prop("bread", 281.45, F + 0.9, 345.8, 100, 2);
		c.prop("basket", 281.4, F + 0.9, 346.5, 0, 1);
		c.prop("scale_tripod", 281.4, F, 342.9, 0, 0);
		c.prop("table_plank", 279.6, F, 342.6, 0, 0);
		c.prop("soup_pot", 279.2, F + 0.76, 342.5, 0, 0);
		c.prop("bread", 280.0, F + 0.76, 342.6, 0, 0);
		c.prop("sack_open", 277.6, F, 342.6, 0, 0);
		c.prop("sacks", 276.6, F, 342.4, 0, 1);
		c.prop("shelf_crockery", 279.6, F + 1.5, 342.5, 0, 2);
		c.prop("shelf_jars", 277.4, F + 1.5, 342.5, 0, 0);
		c.prop("tool_rack", 278.6, F + 1.0, 348.5, 180, 1);
		c.prop("barrel", 276.6, F, 348.3, 0, 1);
		c.prop("broom", 280.2, F, 348.6, 180, 0);
		c.prop("lamp_oil_hung_off", 280.5, F + 3, 345.5, 0, 0);
		c.prop("sign_hanging", 284.5, F + 3, 344.6, -90, 6);
		c.prop("oq_ray", 282.4, F, 346.5, 90, 0);
		pale(c, 8, 280.5, F + 2, 344.5, 279.5, F + 2, 347.5, 282.3, F + 2, 345.5);

		c.prop("bed_box", 277.6, up, 342.7, 0, 5);
		c.prop("sacks", 278.8, up, 347.9, 180, 2);
		c.prop("sacks", 280.1, up, 343.0, 0, 0);
		c.prop("lute", 279.4, up, 342.6, 0, 0);
		c.prop("rug_round", 279.0, up, 345.2, 0, 1);
		c.prop("table_low", 281.0, up, 345.4, 90, 0);
		c.prop("candles_off", 281.0, up + 0.42, 345.2, 0, 1);
		pale(c, 8, 280.5, up + 1, 345.5);
		c.mark("oldquay.bakery", 285.4, F, 343.5, 90);
		c.mark("oldquay.bakery.in", 280.2, F, 344.6, 90);
		c.mark("find.oldquay.2", 278.4, up, 346.2, -90);
		c.zone("in.oldquay.bakery", x0, F - 1, z0, x1 + 1, ridge + 1, z1 + 1, true);
	}
}
