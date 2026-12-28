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

/**
 * Phase 34: where the Old Quay worked: the great warehouse, in which everything stands that was not allowed on board; the
 * lamp maker's shop with its roof fallen in; the harbour office.
 */
final class Stores {
	private static final int F = Ground.F;
	private static final Direction N = Direction.NORTH;
	private static final Direction S = Direction.SOUTH;
	private static final Direction E = Direction.EAST;
	private static final Direction W = Direction.WEST;

	private Stores() {
	}

	static void build(Canvas c) {
		warehouse(c);
		lampMaker(c);
		office(c);
	}

	// --- The warehouse ---------------------------------------------------------------------------------

	/** x 316-332, z 328-341: the luggage of a whole quarter; above it a floor of which only the rims are left. */
	private static void warehouse(Canvas c) {
		int x0 = 316;
		int x1 = 332;
		int z0 = 328;
		int z1 = 341;
		int up = F + 5;
		Style s = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_CLAY, 3460);
		c.clear(x0, F, z0, x1, F + 20, z1);
		int top = Building.shell(c, x0, F, z0, x1, z1, s, 4, 4);
		int ridge = Building.gable(c, x0, top, z0, x1, z1, Direction.Axis.X, s.gable().over(1));
		// (Under the roof there is no floor: one looks up to the rafters.)
		c.clear(x0 + 1, top - 1, z0 + 1, x1 - 1, top - 1, z1 - 1);
		BlockState beam = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();

		for (int x = 319; x <= 329; x += 5) {
			c.fill(x, top - 1, z0 + 1, x, top - 1, z1 - 1, Building.axis(beam, Direction.Axis.Z));

			for (int z : new int[] {332, 337}) {
				// (Not in the line of the gate.)
				if (x != 324) {
					c.fill(x, F, z, x, top - 2, z, beam);
					c.set(x, F, z, OsmaraBlocks.QUAY_BLOCK);
				}
			}
		}

		// The floor that is missing: rotted and fallen, two beams still span it, one of them broken.
		Noise rot = new Noise(3461L);

		for (int x = 320; x <= 328; x++) {
			for (int z = z0 + 1; z < z1; z++) {
				double hole = 1.15 - Math.hypot((x - 324.5) / 4.6, (z - 335.0) / 5.6) + rot.at(x * 0.45, z * 0.45) * 0.35;

				if (hole > 0) {
					c.air(x, up - 1, z);
				}
			}
		}

		for (int x = 317; x < x1; x++) {
			if (c.isAir(x, up - 1, 337) || x > 328 || x < 320) {
				c.set(x, up - 1, 337, Building.axis(beam, Direction.Axis.X));
			}

			if (x != 324 && x != 325 && x != 326) {
				c.set(x, up - 1, 332, Building.axis(beam, Direction.Axis.X));
			}
		}

		c.clear(324, up - 1, 337, 325, up - 1, 337);

		// Gates to the street, high enough for a loaded cart; one leaf lies on the ground.
		c.clear(322, F, z1, 326, F + 3, z1);
		c.fill(321, F, z1, 321, F + 4, z1, beam);
		c.fill(327, F, z1, 327, F + 4, z1, beam);
		c.fill(321, F + 4, z1, 327, F + 4, z1, Building.axis(beam, Direction.Axis.X));
		c.set(322, F + 3, z1, OsmaraBlocks.DRIFTWOOD.stairs(W, true));
		c.set(326, F + 3, z1, OsmaraBlocks.DRIFTWOOD.stairs(E, true));

		for (int y = F; y <= F + 2; y++) {
			leaf(c, 321, y, z1 + 1, W);
			leaf(c, 327, y, z1 + 1, E);
			leaf(c, 321, y, z1 + 2, W);

			// (The upper corner of the other leaf is gone.)
			if (y < F + 2) {
				leaf(c, 327, y, z1 + 2, E);
			}
		}

		Building.door(c, Door.PLAIN, x0, F, 331, W, s, 1);
		ajar(c, s);
		Building.window(c, Window.WIDE, 318, up + 1, z1, S, s, 2);
		Building.window(c, Window.WIDE, 329, up + 1, z1, S, s, 3);
		Building.window(c, Window.BARRED, 318, F + 2, z1, S, s, 4);
		Building.window(c, Window.BARRED, 330, F + 2, z1, S, s, 5);
		Building.window(c, Window.SHUTTERED, x1, up + 1, 334, E, s, 6);
		Building.window(c, Window.BARRED, x1, F + 2, 338, E, s, 7);
		Building.window(c, Window.SHUTTERED, x0, up + 1, 336, W, s, 8);
		Building.window(c, Window.BOARDED, 324, up + 1, z0, N, s, 9);
		Building.window(c, Window.ROUND, x1, top + 2, 334, E, s, 10);
		Building.window(c, Window.ROUND, x0, top + 2, 334, W, s, 11);
		// Up along the western wall.
		Houses.climb(c, 317, F, 339, N, 1, 5, OsmaraBlocks.DRIFTWOOD);
		Houses.age(c, x0, F, z0, x1, ridge + 1, z1, top, 0.5, 0.2, 3462);

		// Rails where the floor still ends as it did.
		for (int z = 330; z <= 339; z++) {
			if (c.get(330, up - 1, z).isSolidRender() && Noise.hash(1, 0, z, 3463) < 0.55F && c.isAir(330, up, z) && z != 332 && z != 337) {
				c.set(330, up, z, OsmaraBlocks.BOATWOOD.fence);
			}
		}

		c.fill(318, up, 335, 318, up, 338, OsmaraBlocks.BOATWOOD.fence);
		Changes.drift(c, 324.4, 342.0, 3.4, 2.0, 0.4, F + 2);
		Building.join(c, x0 - 2, F, z0 - 2, x1 + 2, ridge + 2, z1 + 3);

		// The boards of the floor, below.
		c.prop("rubble_big", 325.6, F, 334.6, 20, 1);
		c.set(324, F, 335, OsmaraBlocks.DRIFTWOOD.slab());
		c.set(325, F, 336, OsmaraBlocks.DRIFTWOOD.stairs(E));
		c.set(326, F, 335, OsmaraBlocks.DRIFTWOOD.slab());

		// Number after number, tied up and labelled: the luggage.
		c.prop("oq_board", 320.6, F, 340.4, 180, 1);
		c.prop("table_plank", 320.4, F, 338.4, 180, 0);
		c.prop("desk_papers", 320.2, F + 0.76, 338.4, 180, 1);
		c.prop("stool", 320.3, F, 339.3, 0, 0);
		luggage(c, 317.8, 322.4, 329.6, 330.8);
		luggage(c, 323.4, 327.2, 329.6, 331.9);
		luggage(c, 328.2, 331.4, 329.8, 331.6);
		luggage(c, 330.0, 331.4, 333.4, 339.6);
		luggage(c, 319.0, 320.4, 333.6, 336.4);
		c.prop("harmonium", 322.2, F, 333.4, 200, 1);
		c.prop("lute", 323.2, F, 333.0, 40, 1);
		c.prop("rug_long", 327.2, F, 339.4, 20, 1);
		c.prop("bed_child", 321.6, F, 336.4, 14, 3);
		c.prop("doll", 321.7, F + 0.44, 336.2, 30, 2);
		c.prop("oq_telescope", 327.4, F, 336.4, 140, 0);
		c.prop("handcart", 326.2, F, 338.6, 200, 1);
		c.prop("clock_stand", 327.6, F, 333.6, 120, 1);
		c.prop("crane_hook", 324.5, top - 2, 334.5, 0, 12);
		c.prop("lamp_cage_off", 317.5, F + 2.6, 338.5, -90, 0);
		c.prop("oq_ray", 318.5, up, 340.5, 180, 0);
		c.prop("oq_ray", 329.5, up, 340.5, 180, 0);
		c.prop("vines_hung", 325.5, top + 1, 330.5, 0, 6);
		Houses.pale(c, 9, 324.5, F + 3, 336.5, 319.5, F + 2, 331.5, 329.5, F + 2, 333.5, 324.5, up + 2, 332.5, 318.5, up + 1, 332.5, 330.5, up + 1, 336.5, 324.5, top + 2, 334.5);

		// Above, on the other side of the gap, somebody has slept here since: long ago, for one winter.
		c.prop("hammock", 330.8, up, 330.6, 90, 1);
		c.prop("crate_wood", 331.3, up, 332.8, 0, 2);
		c.prop("lantern_off", 331.3, up + 0.86, 332.8, 0, 1);
		c.prop("books_stack", 330.6, up, 333.6, 10, 0);
		c.prop("oq_blanket", 331.4, up, 339.0, 90, 1);
		c.prop("campfire_off", 330.6, up, 338.6, 0, 0);
		c.prop("kettle", 331.2, up, 338.0, 0, 0);
		c.prop("drawings", 331.5, up + 1.1, 336.6, 90, 3);
		c.prop("nest_big", 318.0, up, 330.0, 0, 0);
		c.prop("barrel", 317.6, up, 332.0, 0, 1);
		c.prop("net_heap", 318.4, up, 339.4, 0, 2);
		c.mark("oldquay.warehouse", 324.4, F, 343.6, 180);
		c.mark("oldquay.warehouse.in", 324.4, F, 339.6, 180);
		c.mark("oldquay.warehouse.up", 318.6, up, 333.6, -90);
		c.mark("oldquay.warehouse.nest", 331.4, up, 335.4, 160);
		c.mark("find.oldquay.3", 331.2, up, 334.2, 90);
		c.zone("in.oldquay.warehouse", x0, F - 1, z0, x1 + 1, ridge + 1, z1 + 1, true);
	}

	/** A piece of a gate that stands open, as a thin panel on the side away from {@code facing}. */
	private static void leaf(Canvas c, int x, int y, int z, Direction facing) {
		c.set(x, y, z, OsmaraBlocks.BOATWOOD.trapdoor.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing).setValue(BlockStateProperties.OPEN, true));
	}

	/** What people had packed: rows of it, some on top of others, each with a number nobody called. */
	private static void luggage(Canvas c, double x0, double x1, double z0, double z1) {
		String[] low = {"chest", "crate_wood", "chest", "basket", "crate_open", "sacks", "chest", "crate_long", "cradle", "chair_arm", "crate_metal", "chest", "barrel", "wash_tub", "kelp_pot"};
		String[] high = {"crate_small", "sacks", "basket", "crate_small", "lantern_off", "books_stack", "doll", "accordion", "crate_small"};

		for (double x = x0; x <= x1 + 0.01; x += 1.24) {
			for (double z = z0; z <= z1 + 0.01; z += 1.16) {
				int i = (int) (x * 7);
				int k = (int) (z * 7);
				float r = Noise.hash(i, 0, k, 3465);
				String id = low[(int) (r * low.length)];
				double yaw = (Noise.hash(i, 1, k, 3465) - 0.5) * 36 + (Noise.hash(i, 2, k, 3465) < 0.5F ? 0 : 90);
				double px = x + (Noise.hash(i, 3, k, 3465) - 0.5) * 0.2;

				if (Noise.hash(i, 4, k, 3465) < 0.07F) {
					continue;
				}

				c.prop(id, px, F, z, (float) yaw, i + k);
				double top = id.equals("chest") || id.equals("crate_wood") ? 0.88 : id.equals("crate_metal") ? 0.7 : id.equals("crate_long") ? 0.5 : 0.0;

				if (top > 0 && Noise.hash(i, 5, k, 3465) < 0.6F) {
					c.prop(high[(int) (Noise.hash(i, 6, k, 3465) * high.length)], px, F + top, z, (float) yaw + 20, i);
				}
			}
		}
	}

	private static void ajar(Canvas c, Style s) {
		Houses.ajar(c, 316, F, 331, W, s.wood());
	}

	// --- The lamp maker --------------------------------------------------------------------------------

	/** x 316-324, z 356-364: lamps in rows under what is left of the roof; the bench, on it the last one. */
	private static void lampMaker(Canvas c) {
		int x0 = 316;
		int x1 = 324;
		int z0 = 357;
		int z1 = 364;
		Style s = Style.boards(OsmaraBlocks.BOATWOOD, OsmaraBlocks.ROOF_SEA, 3470);
		c.clear(x0, F, z0, x1, F + 12, z1);
		int top = Building.shell(c, x0, F, z0, x1, z1, s, 4);
		c.clear(x0 + 1, top - 1, z0 + 1, x1 - 1, top - 1, z1 - 1);
		int ridge = Building.gable(c, x0, top, z0, x1, z1, Direction.Axis.X, s.gable());
		Building.door(c, Door.PLAIN, 322, F, z0, N, s, 1);
		Houses.ajar(c, 322, F, z0, N, s.wood());
		Building.window(c, Window.SHOP, 319, F + 1, z0, N, s, 2);
		Building.window(c, Window.WIDE, 320, F + 1, z1, S, s, 3);
		Building.window(c, Window.SHUTTERED, x0, F + 1, 361, W, s, 4);
		BlockState beam = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();

		for (int x = 318; x <= 322; x += 2) {
			c.fill(x, top - 1, z0 + 1, x, top - 1, z1 - 1, Building.axis(beam, Direction.Axis.Z));
		}

		Houses.age(c, x0, F, z0, x1, ridge + 1, z1, top, 0.45, 0.1, 3471);

		// The south-east corner of the roof lies in the room.
		for (int x = 319; x <= x1 + 1; x++) {
			for (int z = 360; z <= z1 + 1; z++) {
				if (x + z - 681 + Noise.hash(x, 0, z, 3472) * 2.4 > 0) {
					c.clear(x, top - (z == z1 && x > 321 || x == x1 && z > 361 ? 1 : 0), z, x, ridge + 2, z);
				}
			}
		}

		c.set(322, F, 362, OsmaraBlocks.ROOF_SEA.stairs(S));
		c.set(323, F, 362, OsmaraBlocks.ROOF_SEA.slab());
		c.set(323, F, 363, OsmaraBlocks.ROOF_SEA.full());
		c.set(323, F + 1, 363, OsmaraBlocks.ROOF_SEA.slab());
		c.set(322, F, 363, OsmaraBlocks.ROOF_SEA.stairs(W));
		Changes.drift(c, 322.4, 362.0, 2.6, 1.8, 0.16, F + 1);
		Building.join(c, x0 - 1, F, z0 - 2, x1 + 1, ridge + 2, z1 + 1);

		for (int i = 0; i < 9; i++) {
			double x = 318.5 + (i / 3) * 2;
			double z = 359.4 + (i % 3) * 1.7;

			if (x + z < 683.0) {
				c.prop("lantern_hung_off", x, top - 2, z, i * 47, i);
			}
		}

		c.prop("workbench", 318.0, F, 361.4, -90, 1);
		c.prop("lantern_off", 317.9, F + 0.9, 360.8, 30, 2);
		c.prop("stool", 319.0, F, 361.3, 0, 0);
		c.prop("shelf_tools", 317.5, F + 1.7, 361.5, -90, 2);
		c.prop("bottle_shelf", 317.5, F + 1.4, 359.0, -90, 0);
		c.prop("counter_2", 319.4, F, 358.8, 0, 3);
		c.prop("lantern_off", 318.9, F + 0.9, 358.8, 0, 0);
		c.prop("lantern_off", 319.7, F + 0.9, 358.7, 60, 1);
		c.prop("lamp_street_off", 320.6, F, 363.3, 0, 0);

		// On the wall and on the floor, wherever one still fitted: finished ones, waiting to be fetched.
		for (int i = 0; i < 5; i++) {
			c.prop("lantern_off", 317.6 + (i % 2) * 0.5, F, 359.6 + i * 0.45, i * 50, i);
			c.prop("lamp_wall_off", 317.8 + i * 1.3, F + 2.2 - (i % 2) * 0.7, 363.5, 180, i);
		}

		c.prop("lantern_hung_off", 317.6, F + 3, 358.6, 0, 1);
		c.prop("lantern_hung_off", 319.4, F + 3, 358.6, 40, 2);
		c.prop("lamp_cage_off", 323.5, F + 2.2, 358.5, 90, 0);
		c.prop("crate_open", 317.7, F, 363.3, 180, 5);
		c.prop("notices", 323.5, F + 1.3, 359.4, 90, 2);
		c.prop("sign_hanging", 317.6, F + 3, 355.6, 180, 3);
		Houses.pale(c, 8, 320.5, F + 2, 360.5);
		c.mark("oldquay.lampmaker", 322.5, F, 355.2, 0);
		c.mark("oldquay.lampmaker.in", 320.6, F, 360.6, 90);
		c.zone("in.oldquay.lampmaker", x0, F - 1, z0, x1 + 1, ridge + 1, z1 + 1, true);
	}

	// --- The office ------------------------------------------------------------------------------------

	/** x 326-330, z 361-366: a box of ship's plates with a look-out on top; lists of names in all three carbon copies. */
	private static void office(Canvas c) {
		int x0 = 325;
		int x1 = 330;
		int z0 = 361;
		int z1 = 366;
		Style s = Style.hull(OsmaraBlocks.HULL_YELLOW, 3480);
		c.clear(x0, F, z0, x1, F + 9, z1);
		int top = Building.shell(c, x0, F, z0, x1, z1, s, 3);
		Building.terrace(c, x0, top, z0, x1, z1, Canvas.worn(3481, 0.2F, OsmaraBlocks.DECK_PLATE, OsmaraBlocks.GRATING), OsmaraBlocks.STEEL, 0);
		Building.railing(c, Blocks.IRON_BARS.defaultBlockState(), 0.25, new int[] {x0, top, z0}, new int[] {x1, top, z0}, new int[] {x1, top, z1}, new int[] {x0, top, z1}, new int[] {x0, top, z0});
		Building.door(c, Door.PLAIN, 327, F, z0, N, s, 1);
		Houses.ajar(c, 327, F, z0, N, s.wood());
		Building.window(c, Window.WIDE, x1, F + 1, 363, E, s, 2);
		Building.window(c, Window.PORTHOLE, x0, F + 1, 363, W, s, 3);
		Building.window(c, Window.SHUTTERED, 328, F + 1, z1, S, s, 4);
		c.air(326, top, z1);
		Building.ladder(c, 326, F, z1 + 1, S, top - 1);
		Building.weather(c, x0, F, z0, x1, top, z1, 0.6, 3482);
		Building.join(c, x0 - 1, F, z0 - 2, x1 + 1, top + 2, z1 + 1);
		c.prop("table_plank", 328.9, F, 363.6, 90, 0);
		c.prop("desk_papers", 328.9, F + 0.76, 363.3, 90, 0);
		c.prop("radio", 328.95, F + 0.76, 364.2, 90, 1);
		c.prop("chair_wood", 327.9, F, 363.6, -80, 2);
		c.prop("oq_papers", 328.4, F, 364.8, 30, 4);
		c.prop("oq_papers", 327.0, F, 363.0, 110, 1);
		c.prop("map_wall", 326.8, F + 0.9, 365.5, 180, 1);
		c.prop("cupboard", 326.34, F, 364.3, -90, 3);
		c.prop("clock_wall", 329.4, F + 1.6, 362.5, 0, 0);
		c.prop("lamp_oil_hung_off", 327.5, F + 2, 363.5, 0, 1);
		c.prop("fog_horn", 329.4, top, 365.4, -60, 0);
		c.prop("flag_pole", 326.0, top, 362.0, 0, 1);
		c.prop("harbour_board", 325.9, F, 359.7, 180, 1);
		Houses.pale(c, 8, 327.5, F + 1, 363.5);
		c.mark("oldquay.office", 327.5, F, 359.6, 0);
		c.mark("oldquay.office.in", 327.4, F, 362.8, -30);
		c.mark("oldquay.office.roof", 328.2, top, 363.4, -80);
		c.zone("in.oldquay.office", x0, F - 1, z0, x1 + 1, top, z1 + 1, true);
	}
}
