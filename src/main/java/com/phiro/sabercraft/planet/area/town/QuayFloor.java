package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.DockKit.AIR;
import static com.phiro.sabercraft.planet.area.town.DockKit.STONE;
import static com.phiro.sabercraft.planet.area.town.DockKit.WALL;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Phase 34: what lies below the quay: boats that sank down with the water 20 blocks to dry ground, still tied to their bollards; a camp of people who live from
 * scrap; and in the walls what nobody was to see: a room behind the dock's ledge with a shaft to the sea floor, a cabin hung under the southern quay.
 */
final class QuayFloor {
	private QuayFloor() {
	}

	static void build(Canvas c) {
		coaster(c);
		boats(c);
		camp(c);
		hatch(c);
		cabin(c);
	}

	/** Half the coaster's width at a level (0 keel .. 4 rail), {@code t} 0 at the stern to 1 at the stem. */
	private static double half(int level, double t) {
		double w = new double[] {1.2, 2.2, 2.7, 2.9, 2.9}[level];
		return t > 0.62 ? w * Math.sqrt(Math.max(0.0, 1.0 - Math.pow((t - 0.62) / (0.36 + level * 0.012), 2))) : t < 0.1 ? w * 0.82 : w;
	}

	/** A small freighter in the bay north of the mole, bows to the sea, leaning on the wall; one can climb over its side where the plates are gone. */
	private static void coaster(Canvas c) {
		int x0 = 331;
		int x1 = 345;
		double cz = 255.0;
		int y0 = 64;

		for (int x = x0; x <= x1; x++) {
			double t = (x - x0) / (double) (x1 - x0);

			for (int level = 0; level <= 4; level++) {
				double w = half(level, t);

				if (w < 0.4) {
					continue;
				}

				int a = (int) Math.floor(cz - w);
				int b = (int) Math.floor(cz + w - 0.01);

				for (int z = a; z <= b; z++) {
					boolean skin = z == a || z == b || level == 0 || x == x0 || half(level, t + 1.0 / (x1 - x0)) < Math.abs(z + 0.5 - cz) - 0.3;
					float r = Noise.hash(x, level, z, 31);
					int y = y0 + level;

					if (!skin) {
						c.set(x, y, z, level == 3 && !(x >= 338 && x <= 339 && z >= 254 && z <= 255) ? (r < 0.12F ? OsmaraBlocks.GRATING.state() : OsmaraBlocks.DECK_PLATE.state()) : AIR);
						continue;
					}

					// The hole where the sea floor's stones went through.
					if (z == b && x >= 336 && x <= 338 && level >= 1 && level <= 2) {
						c.set(x, y, z, AIR);
						continue;
					}

					BlockState plate = level <= 1 ? (r < 0.3F ? OsmaraBlocks.BARNACLE_STONE : r < 0.5F ? OsmaraBlocks.HULL_RUST : OsmaraBlocks.HULL_RED).state()
							: level == 2 ? (r < 0.4F ? OsmaraBlocks.HULL_RUST : OsmaraBlocks.HULL_TEAL).state() : (r < 0.3F ? OsmaraBlocks.HULL_RUST : OsmaraBlocks.HULL_WHITE).state();

					if (level == 4) {
						if (r > 0.12F) {
							c.set(x, y, z, OsmaraBlocks.STEEL.slab());
						}
					} else {
						c.set(x, y, z, plate);
					}
				}

				if (level == 0) {
					for (int z = a; z <= b; z++) {
						c.down(x, y0 - 1, z, (px, py, pz) -> OsmaraBlocks.SEAFLOOR.state());
					}
				}
			}
		}

		// The wheelhouse aft, the hatch, a mast that broke.
		int y = y0 + 4;
		c.fill(332, y, 253, 335, y + 2, 256, (x, yy, z) -> x > 332 && x < 335 && z > 253 && z < 256 ? AIR : yy == y + 1 && (x + z) % 2 == 0 ? Blocks.GLASS_PANE.defaultBlockState() : Noise.hash(x, yy, z, 32) < 0.2F
				? OsmaraBlocks.HULL_RUST.state() : OsmaraBlocks.HULL_WHITE.state());
		c.fill(332, y + 3, 253, 336, y + 3, 256, OsmaraBlocks.STEEL.slab());
		c.clear(335, y, 254, 335, y + 1, 254);
		c.prop("dock_wheel", 333.6, y, 255.0, -90.0F, 1);
		c.prop("mast", 341.0, y, 255.0, 90.0F, 2);
		c.prop("anchor", 343.4, y, 254.6, -90.0F, 0);
		c.prop("winch", 342.2, y, 255.8, 90.0F, 0);
		c.prop("rope_coil", 336.4, y, 256.6, 0.0F, 2);
		c.prop("crate_open", 336.4, 65, 254.2, 40.0F, 1);
		c.prop("bones", 339.6, 65, 255.6, 10.0F, 1);
		c.prop("boat_row_upturned", 338.4, y, 256.7, 90.0F, 0);
		DockKit.line(c, "span_hawser", 331.8, y + 0.4, 252.6, 330.2, 80.5, 254.5);
		DockKit.line(c, "span_hawser", 342.6, y + 0.4, 256.9, 342.4, 86.5, 261.7);
		// Whoever takes from it what is still of use has laid boards up the bank behind it, and taken away the rail where they step aboard.
		for (int i = 0; i < 5; i++) {
			c.clear(337 - i, y0 - 1 + i, 251, 337 - i, y + 3, 251);
			c.down(337 - i, y0 - 2 + i, 251, (px, py, pz) -> OsmaraBlocks.SEAFLOOR.state());
			c.set(337 - i, y0 - 1 + i, 251, OsmaraBlocks.DRIFTWOOD.stairs(Direction.WEST, false));
		}

		c.clear(333, y, 252, 338, y + 1, 252);
		Building.lamp(c, "lantern", 339.6, c.ground(339.6, 252.4, y0), 252.4, 20.0F, 2);
		Building.light(c, 339, y0, 252, 9);
		c.mark("town.basin.ship", 336.5, y, 255.2, -90);
		c.mark("town.basin.hold", 338.2, 65, 254.6, 90);
	}

	private static void boats(Canvas c) {
		// South of the mole and under the lift.
		boat(c, "boat_launch", 333.6, 272.6, -75, 1, 326.6, 86.4, 268.5);
		boat(c, "boat_row", 339.4, 273.0, -120, 4, 338.5, 86.5, 267.3);
		boat(c, "boat_row_broken", 341.0, 295.6, 30, 0, 330.4, 86.4, 295.4);
		// Under the sill of the gate, in the shade of the tower.
		boat(c, "boat_fishing_broken", 351.0 - 1.6, 227.5, 20, 2, 0, 0, 0);
		c.prop("buoy_big", 350.2, c.ground(350.2, 220.5), 220.5, 60.0F, 0);
		c.prop("chain_big", 350.6, c.ground(350.6, 222.4), 222.4, 90.0F, 0);
		c.prop("rubble_big", 350.4, c.ground(350.4, 241.0), 241.0, 40.0F, 3);
		c.prop("anchor_big", 350.4, c.ground(350.4, 246.4), 246.4, -20.0F, 1);
		c.prop("buoy_big", 350.4, c.ground(350.4, 275.4), 275.4, 200.0F, 2);
		c.prop("crab_pots", 332.4, c.ground(332.4, 251.5), 251.5, 0.0F, 2);
		c.prop("bones", 336.4, c.ground(336.4, 266.6, 72), 266.6, 60.0F, 0);
		c.prop("shells", 334.0, c.ground(334.0, 261.4, 72), 261.4, 0.0F, 3);
		c.prop("buoy_small", 350.6, c.ground(350.6, 257.6), 257.6, 0.0F, 1);

		// Tide pools that stayed: under the arch it never dries.
		for (int x = 333; x <= 338; x++) {
			for (int z = 261; z <= 267; z++) {
				int y = c.top(x, z, 72);

				if (Math.hypot(x - 335.6, (z - 264.4) * 0.8) < 2.1 + Noise.hash(x, 1, z, 33) * 0.7 && !c.open(x - 1, y, z) && !c.open(x + 1, y, z) && !c.open(x, y, z - 1) && !c.open(x, y, z + 1)
						&& c.isAir(x, y + 1, z)) {
					c.set(x, y - 1, z, OsmaraBlocks.ALGAE_CRUST);
					c.water(x, y, z);
				}
			}
		}

		c.mark("town.basin.arch", 335.5, c.ground(335.5, 259.6), 259.6, 0);
	}

	/** A boat on the sea floor and its rope up to what it was tied to. */
	private static void boat(Canvas c, String id, double x, double z, float yaw, int variant, double tx, double ty, double tz) {
		double y = c.ground(x, z);
		c.prop(id, x, y - 0.1, z, yaw, variant);

		if (ty > 0) {
			double a = Math.toRadians(yaw);
			DockKit.line(c, "span_hawser", x - Math.sin(a) * 1.6, y + 1.1, z + Math.cos(a) * 1.6, tx, ty, tz);
		}
	}

	private static void camp(Canvas c) {
		// In the lee of the bastion, where the wall keeps the day's warmth.
		c.prop("tent", 349.2, c.ground(349.2, 252.8), 252.8, 55.0F, 1);
		c.prop("campfire_off", 347.0, c.ground(347.0, 254.8), 254.8, 0.0F, 0);
		c.prop("bench_wood", 348.4, c.ground(348.4, 255.8), 255.8, 160.0F, 1);
		c.prop("scrap_heap", 346.8, c.ground(346.8, 251.8), 251.8, 0.0F, 6);
		c.prop("scale_tripod", 350.6, c.ground(350.6, 255.4), 255.4, 0.0F, 1);
		c.prop("handcart", 350.4, c.ground(350.4, 249.6), 249.6, -20.0F, 1);
		c.mark("town.basin.camp", 346.0, c.ground(346.0, 253.6), 253.6, -60);
	}

	/**
	 * Behind a net on the dock's southern ledge (x 336): a crawl, a room under the bastion with a slit to the bay, a shaft with a ladder down to the sea floor. Goods
	 * went through here that no book knows.
	 */
	private static void hatch(Canvas c) {
		int y = DockBasin.FLOOR;
		c.fill(332, y - 1, 244, 339, 84, 250, (x, yy, z) -> c.open(x, yy, z) ? WALL.at(x, yy, z) : null);
		c.clear(333, y, 245, 338, y + 3, 249);
		c.fill(333, y - 1, 245, 338, y - 1, 249, STONE);
		c.clear(336, 83, 243, 336, 84, 244);
		c.clear(336, y, 245, 336, 84, 245);
		c.fill(336, y, 245, 336, 82, 245, Canvas.facing(Blocks.LADDER, Direction.SOUTH));
		c.fill(334, y + 2, 250, 335, y + 2, 250, DockKit.BARS);
		c.prop("net_hung", 336.5, 83.0, 242.5, 180.0F, 1);
		// The shaft.
		int foot = c.top(338, 251, 79) + 1;
		c.clear(338, foot, 248, 338, y, 248);
		c.fill(338, foot + 1, 248, 338, y - 1, 248, Canvas.facing(Blocks.LADDER, Direction.WEST));
		c.fill(338, foot - 1, 248, 338, foot - 1, 251, OsmaraBlocks.QUAY_BLOCK);
		c.clear(338, foot, 249, 338, foot + 1, 251);
		c.set(338, foot + 2, 250, OsmaraBlocks.QUAY.stairs(Direction.NORTH, true));
		c.prop("vines_wall", 338.5, foot + 1.6, 251.5, 0.0F, 2);
		DockKit.rail(c, "railing", 337.1, 247, 337.1, 249, y, 4, 131);

		// What lies here, and a cot for whoever had to wait for the night.
		c.prop("crate_long", 333.7, y, 246.2, 90.0F, 1);
		c.prop("crate_metal", 333.7, y, 248.2, 80.0F, 2);
		c.prop("crate_stack", 334.4, y, 249.2, 180.0F, 2);
		c.prop("bedroll", 334.6, y, 245.7, 90.0F, 0);
		c.prop("lifebuoy", 333.5, y + 1.3, 247.5, -90.0F, 1);
		c.prop("table_side", 337.6, y, 245.6, 0.0F, 1);
		Building.lamp(c, "lantern", 337.6, y + 0.6, 245.6, 0.0F, 2);
		Building.light(c, 335, y + 2, 247, 10);
		c.prop("map_wall", 337.5, y + 1.2, 245.5, 0.0F, 0);
		c.prop("barrel", 336.5, y, 249.3, 0.0F, 0);
		c.prop("books_stack", 333.6, y + 0.72, 248.2, 0.0F, 2);
		c.mark("town.dock.hatch", 336.5, 83, 241.2, 0);
		c.mark("town.dock.hatch.room", 335.6, y, 247.2, 0);
		c.mark("find.town.6", 334.35, y, 247.3, 90);
		c.mark("town.basin.hatch", 338.5, foot, 252.5, 180);
		c.zone("in.dock.hatch", 333, y - 1, 244, 339, y + 4, 250, true);
	}

	/** From the slip a broken place in its southern wall leads on a ledge a foot wide, past the lift, to a wheelhouse somebody hung under the quay. */
	private static void cabin(Canvas c) {
		int y = 78;
		c.clear(332, y, 283, 332, y + 1, 283);
		c.set(332, y + 2, 283, AIR);
		c.set(332, y - 1, 282, OsmaraBlocks.QUAY.full());
		c.set(332, y - 2, 282, OsmaraBlocks.QUAY.full());
		c.set(333, y - 2, 282, OsmaraBlocks.QUAY.full());
		c.set(331, y - 2, 282, OsmaraBlocks.QUAY.stairs(Direction.EAST));

		for (int z = 284; z <= 297; z++) {
			c.clear(332, y, z, 332, y + 3, z);
			c.set(332, y - 1, z, Noise.hash(332, y, z, 34) < 0.2F ? OsmaraBlocks.QUAY.slab() : OsmaraBlocks.QUAY.full());

			if (z % 3 == 0) {
				c.set(332, y - 2, z, OsmaraBlocks.QUAY.stairs(Direction.WEST, true));
			}
		}

		// The wheelhouse on two beams.
		c.fill(332, y - 1, 292, 336, y - 1, 296, OsmaraBlocks.DRIFTWOOD.full());
		c.fill(332, y - 2, 292, 336, y - 2, 292, Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), Direction.Axis.X));
		c.fill(332, y - 2, 296, 336, y - 2, 296, Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), Direction.Axis.X));
		c.fill(333, y, 292, 336, y + 2, 296, (x, yy, z) -> x > 333 && x < 336 && z > 292 && z < 296 ? AIR : yy == y + 1 && (x == 336 && z != 292 && z != 296 || z == 292 && x == 334) ? Blocks.GLASS_PANE
				.defaultBlockState() : Noise.hash(x, yy, z, 35) < 0.16F ? OsmaraBlocks.BOATWOOD.full() : OsmaraBlocks.DRIFTWOOD.full());
		c.fill(332, y + 3, 291, 337, y + 3, 297, (x, yy, z) -> c.open(x, yy, z) ? OsmaraBlocks.BOATWOOD.slab() : null);
		c.clear(333, y, 294, 333, y + 1, 294);
		c.prop("hammock", 334.9, y, 295.4, 90.0F, 4);
		c.prop("table_side", 335.5, y, 293.5, 0.0F, 4);
		Building.lamp(c, "lantern", 335.5, y + 0.6, 293.5, 0.0F, 0);
		c.prop("shelf_books", 334.5, y + 1.0, 293.5, 0.0F, 3);
		c.prop("photos", 334.5, y + 1.0, 295.5, 180.0F, 17);
		c.prop("dock_wheel", 335.4, y, 294.6, -90.0F, 2);
		c.prop("kettle", 334.4, y, 293.6, 0.0F, 1);
		DockKit.line(c, "span_wire", 336.4, y + 3.4, 292.4, 331.9, 85.4, 292.4);
		DockKit.line(c, "span_wire", 336.4, y + 3.4, 296.4, 331.9, 85.4, 296.4);
		c.mark("town.quay.cabin", 334.5, y, 294.5, -90);
		c.mark("find.town.5", 334.6, y, 294.9, 0);
		c.zone("in.quay.cabin", 333, y - 1, 292, 337, y + 3, 297, true);
	}
}
