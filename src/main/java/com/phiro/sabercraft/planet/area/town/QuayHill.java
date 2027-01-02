package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.DockKit.STONE;
import static com.phiro.sabercraft.planet.area.town.DockKit.against;
import static com.phiro.sabercraft.planet.area.town.DockKit.wall;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/**
 * Phase 34: the headland south of the quay (feet 97): steps up in the rock, the deck where one can practise without breaking anything, the old fog signal at the point;
 * and the path at its foot that ends at a shut gate.
 */
final class QuayHill {
	static final int DECK = 97;

	private QuayHill() {
	}

	static void build(Canvas c) {
		rock(c);
		steps(c);
		deck(c);
		signal(c);
		path(c);
	}

	/** The cut behind the southern quay: living rock on a wall of old stone as high as a man could lay it. */
	private static void rock(Canvas c) {
		for (int x = 313; x <= 333; x++) {
			for (int z = 299; z <= 300; z++) {
				for (int y = 80; y <= 100; y++) {
					if (!c.open(x, y, z)) {
						double h = y - 89 - DockKit.NOISE.fbm(x, 2, 6.0, 2) * 3.0;
						c.set(x, y, z, h < 0 ? STONE.at(x, y, z) : DockKit.ROCK.at(x, y, z));
					}
				}
			}
		}

		c.prop("vines_wall", 327.5, 91, 298.5, 180.0F, 1);
		c.prop("vines_wall", 330.5, 90, 298.5, 180.0F, 4);
	}

	private static void steps(Canvas c) {
		// From the quay up to the east along the rock.
		c.clear(314, 86, 299, 324, 105, 301);
		DockKit.flight(c, 314, 86, 300, Direction.EAST, 11, 2, OsmaraBlocks.QUAY, STONE);

		for (int x = 314; x <= 325; x++) {
			int feet = 86 + Math.min(11, x - 313);
			c.down(x, feet - 1, 299, STONE);
			c.set(x, feet, 299, x % 4 == 2 ? OsmaraBlocks.QUAY.full() : OsmaraBlocks.QUAY.slab());
		}

		c.clear(313, 86, 300, 313, 90, 301);
		c.fill(313, 85, 300, 313, 85, 301, OsmaraBlocks.QUAY_BLOCK);
		Building.pole(c, 325.8, 100.2, 300.1);
		c.prop("sign_hanging", 325.8, 99.2, 299.5, 180.0F, 8);
	}

	private static void deck(Canvas c) {
		int y = DECK;
		// Trodden ground round it.
		DockKit.level(c, 325, 300, 341, 316, y - 1, 112, (x, yy, z) -> DockKit.NOISE.fbm(x, z, 5.0, 2) > 0.05 ? OsmaraBlocks.SHELL_GRIT.state() : OsmaraBlocks.SALT_TURF.state(), DockKit.ROCK);
		c.fill(328, y - 1, 304, 339, y - 1, 313, (x, yy, z) -> x == 328 || x == 339 || z == 304 || z == 313 ? Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), z == 304 || z == 313
				? Direction.Axis.X : Direction.Axis.Z) : Noise.hash(x, yy, z, 23) < 0.1F ? OsmaraBlocks.BOATWOOD.full() : OsmaraBlocks.DRIFTWOOD.full());
		c.prop("pad_ring", 334.1, y, 309.0, 0.0F, 6 << 3 | 1);
		c.prop("training_dummy", 329.8, y, 305.8, 30.0F, 0);
		c.prop("training_dummy", 333.0, y, 305.4, 5.0F, 1);
		c.prop("training_dummy", 337.4, y, 306.0, -25.0F, 2);
		c.prop("practice_rack", 328.9, y, 311.6, -90.0F, 0);
		c.prop("bench_wood", 334.6, y, 314.2, 180.0F, 1);
		c.prop("barrel_open", 336.4, y, 314.4, 0.0F, 0);
		c.prop("bucket", 337.3, y, 314.2, 0.0F, 0);
		c.prop("mast_rigging", 338.6, y, 312.6, 90.0F, 2);
		c.prop("flag_pole", 328.6, y, 304.6, 0.0F, 1);
		c.prop("crate_long", 330.4, y, 314.0, 10.0F, 1);
		c.prop("rope_coil", 338.6, y, 305.0, 0.0F, 0);
		Building.lamp(c, "lantern", 334.0, y + 0.45, 314.2, 0.0F, 0);
		DockKit.rail(c, "railing_rope", 340.4, 302, 340.4, 316, y, 0, 121);
		c.prop("shrub_dry", 326.4, y, 306.6, 0.0F, 0);
		c.prop("tuft_flower", 326.8, y, 311.4, 0.0F, 1);
		c.prop("tuft", 341.6, y, 307.4, 0.0F, 2);
		c.prop("rock_cluster", 326.6, y, 314.8, 50.0F, 8);
		c.prop("bench_stone", 341.4, y, 303.0, -90.0F, 1);
		c.prop("rock_big", 336.4, y, 300.9, 20.0F, 2);
		c.prop("rock_cluster", 329.2, y, 300.8, 0.0F, 5);
		c.prop("shrub_dry", 337.6, y, 301.7, 0.0F, 2);
		c.prop("tuft_flower", 333.4, y, 301.4, 0.0F, 0);
		c.prop("tuft", 330.6, y, 302.2, 0.0F, 1);
		c.mark("town.training", 333.5, y, 309.0, 180);
		c.mark("town.training.edge", 338.6, y, 309.0, 90);
		c.mark("town.training.seat", 334.6, y, 314.2, 180);
		c.zone("quarter.training", 325, y - 2, 300, 343, y + 12, 317, false);
	}

	/** A round house with a horn on its roof: it called ships home that could not see the lamp. */
	private static void signal(Canvas c) {
		double cx = 345.5;
		double cz = 311.5;
		int y = DECK;
		DockKit.level(c, 341, 308, 349, 315, y - 1, 112, (x, yy, z) -> OsmaraBlocks.SALT_TURF.state(), DockKit.ROCK);
		c.tube(cx, y, cz, 2.2, 3.5, y + 4, Canvas.worn(141, 0.14F, OsmaraBlocks.MASONRY.full(), OsmaraBlocks.SHELFSTONE, OsmaraBlocks.PLASTER_SAND));
		c.cylinder(cx, y - 1, cz, 2.6, y - 1, (x, yy, z) -> OsmaraBlocks.TILES_FLOOR.state());
		c.cylinder(cx, y, cz, 2.4, y + 4, (x, yy, z) -> DockKit.AIR);
		c.cylinder(cx, y + 5, cz, 3.5, y + 5, (x, yy, z) -> OsmaraBlocks.QUAY_BLOCK.state());
		c.tube(cx, y + 6, cz, 2.7, 3.5, y + 6, (x, yy, z) -> Noise.hash(x, yy, z, 24) < 0.2F ? null : OsmaraBlocks.QUAY.wall.defaultBlockState());
		c.fill(342, y, 311, 342, y + 1, 311, DockKit.AIR);
		c.set(342, y + 2, 311, OsmaraBlocks.MASONRY.full());
		c.fill(348, y + 1, 311, 348, y + 2, 311, Blocks.GLASS_PANE);
		c.fill(345, y + 1, 308, 345, y + 2, 308, Blocks.GLASS_PANE);
		// Up through a hatch.
		c.fill(345, y, 313, 345, y + 5, 313, Canvas.facing(Blocks.LADDER, Direction.NORTH));
		c.prop("fog_horn", 347.0, y + 6, 311.5, -90.0F, 1);
		c.prop("machine_block", 345.6, y + 6, 310.0, 0.0F, 1);
		c.prop("bedroll", 344.6, y, 309.9, 90.0F, 1);
		c.prop("table_side", 346.8, y, 310.2, -45.0F, 2);
		Building.lamp(c, "lantern", 346.8, y + 0.6, 310.2, 0.0F, 1);
		c.prop("books_stack", 347.2, y, 311.6, 10.0F, 0);
		c.prop("chair_wood", 346.4, y, 311.4, -90.0F, 1);
		c.prop("kettle", 343.8, y, 312.8, 0.0F, 2);
		c.prop("dock_telescope", 346.9, y, 312.5, -90.0F, 0);
		DockKit.wall(c, "photos", 347, y + 1.35, 312, Direction.WEST, 5);
		DockKit.wall(c, "clock_wall", 344, y + 1.5, 309, Direction.SOUTH, 2);
		c.mark("town.signal", 345.0, y, 311.4, -90);
		c.mark("town.signal.top", 345.5, y + 6, 311.6, -90);
		c.zone("in.signal", 343, y - 1, 309, 348, y + 5, 314, true);
	}

	/** Along the foot of the hill to the south: the old way to the other harbour, shut for a long time. */
	private static void path(Canvas c) {
		Building.street(c, Building.Street.TRACK, 4, 151, new double[] {309.5, 86, 298}, new double[] {309.5, 86, 306}, new double[] {309.5, 85, 312}, new double[] {309.0, 84, 318});
		Building.crumbs(c, 300, 84, 296, 318, 92, 318, 3);
		c.fill(306, 80, 318, 314, 87, 318, STONE);
		c.fill(306, 88, 318, 314, 88, 318, (x, y, z) -> x % 3 == 0 ? OsmaraBlocks.QUAY.full() : OsmaraBlocks.QUAY.slab());
		c.clear(308, 84, 318, 310, 87, 318);
		c.fill(308, 84, 318, 310, 86, 318, DockKit.BARS);
		c.fill(307, 84, 317, 307, 87, 317, OsmaraBlocks.QUAY);
		c.fill(311, 84, 317, 311, 87, 317, OsmaraBlocks.QUAY);
		c.set(307, 88, 317, OsmaraBlocks.QUAY.slab());
		c.set(311, 88, 317, OsmaraBlocks.QUAY.slab());
		c.set(308, 87, 318, OsmaraBlocks.QUAY.stairs(Direction.WEST, true));
		c.set(310, 87, 318, OsmaraBlocks.QUAY.stairs(Direction.EAST, true));
		c.prop("chain_big", 309.5, 84, 317.2, 0.0F, 1);
		c.prop("sign_board", 309.5, 87.6, 317.5, 180.0F, 14);
		c.prop("rubble_big", 309.5, 84, 320.0, 30.0F, 4);
		c.prop("tuft", 311.8, 84, 316.2, 0.0F, 1);
		c.prop("doll", 308.4, 84, 317.4, 170.0F, 2);
		Building.lamp(c, "candles", 310.3, 84, 317.4, 0.0F, 1);
		c.prop("bench_stone", 312.6, c.ground(312.6, 305.5), 305.5, 90.0F, 2);
		c.prop("bone_rib", 306.8, c.ground(306.8, 303.0), 303.0, -90.0F, 1);
		Building.lamp(c, "cairn_lamp", 306.8, c.ground(306.8, 309.5), 309.5, 0.0F, 2);
		c.mark("town.quay.gate", 309.5, c.ground(309.5, 315.5), 315.5, 0);
	}
}
