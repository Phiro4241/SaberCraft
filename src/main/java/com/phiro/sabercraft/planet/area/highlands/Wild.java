package com.phiro.sabercraft.planet.area.highlands;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Street;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.upper.Bits;
import com.phiro.sabercraft.planet.area.upper.Land;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Phase 34: the hills between the farms and the graves: the nose with its table, a dew pond, an old tower, cairns, a hollow. */
final class Wild {
	private static final Paint OLD = Canvas.worn(401, 0.35F, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE, OsmaraBlocks.SHELFSTONE_BAND, OsmaraBlocks.SHELFSTONE);
	private static final Paint CLIFF = (x, y, z) -> Canvas.state(Math.floorMod(y + (int) Math.floor(1.6 * Math.sin(x * 0.21 + z * 0.13)), 5) == 0 ? OsmaraBlocks.SHELFSTONE_BAND
			: Noise.hash(x, y, z, 402) < 0.16 ? OsmaraBlocks.SHELFSTONE_DARK : OsmaraBlocks.SHELFSTONE);

	private Wild() {
	}

	/** The road between the graves and the farms, before anything stands beside it. */
	static void road(Canvas c) {
		Building.street(c, Street.TRACK, 3, 74, new double[] {170, 107, 140}, new double[] {156, 108, 138.4}, new double[] {146, 108, 139.4}, new double[] {134, 108, 136.4}, new double[] {124, 108, 131});
	}

	static void build(Canvas c) {
		nose(c);
		pond(c);
		ribs(c);
		tower(c);
		west(c);
		hollow(c);
		fold(c);
		roads(c);
		grow(c);
	}

	/** 0 in the rock's middle, 1 at its edge; the edge is frayed. */
	private static double noseAt(double x, double z) {
		double u = (x - 171.0) / (x > 171.0 ? 13.0 : 15.0);
		double v = (z - 112.0) / 9.5;
		return Math.hypot(u, v) + 0.09 * (Noise.hash((int) Math.floor(x / 2), (int) Math.floor(z / 2), 1, 403) - 0.5);
	}

	/** A rock that leans out over the valley; on it a table laid for two. */
	private static void nose(Canvas c) {
		int feet = 115;
		int[][] before = new int[34][40];

		for (int x = 156; x < 190; x++) {
			for (int z = 92; z < 132; z++) {
				before[x - 156][z - 92] = c.land(x, z);
			}
		}

		Land.Shape rock = (x, z) -> noseAt(x, z) - 1.0;
		Paint skin = (x, y, z) -> noseAt(x + 0.5, z + 0.5) > 0.86 && x > 172 ? CLIFF.at(x, y, z) : Turf.MEADOW.at(x, y, z);
		Land land = new Land(c, 146, 92, 190, 132);
		land.slope(rock, (x, z) -> {
			double old = land.at(x, z);
			double r = noseAt(x, z);
			double west = Math.clamp((x - 156.0) / 16.0, 0.0, 1.0);
			west = west * west * (3.0 - 2.0 * west);
			double rim = Math.min(1.0, (1.0 - r) * (x > 171 ? 11.0 : 2.4 + 8.0 * west * west));
			return Math.max(old, old + (feet - old) * west * rim);
		}, 0, skin);
		land.path(2.0, 2, null, new double[] {157, Land.ground(c, 157, 118), 118}, new double[] {162, 109.8, 115.5}, new double[] {168, 113.0, 113}, new double[] {174, feet, 112.4});
		land.lay();

		// The face: layered stone, hollow underneath on the valley's side.
		for (int x = 156; x < 190; x++) {
			for (int z = 92; z < 132; z++) {
				double r = noseAt(x + 0.5, z + 0.5);
				int old = before[x - 156][z - 92];
				int top = c.top(x, z);

				if (r > 1.0 || top <= old + 1) {
					continue;
				}

				boolean bare = c.get(x, top, z).is(Blocks.SNOW);
				int solid = bare ? top - 1 : top;

				for (int y = old; y < solid; y++) {
					c.set(x, y, z, CLIFF.at(x, y, z));
				}

				double under = x > 175 ? (r - 0.6) * 15.0 : 0.0;

				for (int y = old + 1; y < Math.min(solid - 2, old + 1 + (int) under); y++) {
					c.air(x, y, z);
				}
			}
		}

		// Where it is steep no grass holds.
		for (int x = 156; x < 190; x++) {
			for (int z = 92; z < 132; z++) {
				int top = (int) Math.floor(land.at(x, z)) - 1;
				double low = Math.min(Math.min(land.at(x - 1, z), land.at(x + 1, z)), Math.min(land.at(x, z - 1), land.at(x, z + 1))) - 1;

				if (noseAt(x + 0.5, z + 0.5) < 1.05 && top - low > (Noise.hash(x, z, 8, 403) < 0.5 ? 0.6 : 1.2) && OsmaraBlocks.cubeOf(c.get(x, top, z)) != null) {
					c.set(x, top, z, CLIFF.at(x, top, z));

					if (c.get(x, top + 1, z).is(Blocks.SNOW)) {
						c.air(x, top + 1, z);
					}
				}
			}
		}

		Building.street(c, Street.TRACK, 1.4, 71, new double[] {152.6, 109, 121}, new double[] {157, 109, 118}, new double[] {162, 110, 115.5}, new double[] {168, 113, 113}, new double[] {174, feet, 112.4});

		// The table: a cloth, two plates, a jar of flowers, a lamp; two chairs that look at the sea.
		double tx = 180.4;
		double tz = 112.0;
		c.prop("table_round", tx, feet, tz, 0, 1);
		c.prop("chair_wood", tx - 0.35, feet, tz - 1.05, 20, 1);
		c.prop("chair_wood", tx - 0.35, feet, tz + 1.05, 160, 0);
		c.prop("plates", tx - 0.1, feet + 0.77, tz - 0.42, 0, 0);
		c.prop("plates", tx - 0.1, feet + 0.77, tz + 0.42, 180, 0);
		c.prop("cups", tx + 0.36, feet + 0.77, tz + 0.1, 0, 0);
		c.prop("grave_flowers", tx + 0.2, feet + 0.77, tz - 0.1, 0, 0);
		Building.lamp(c, "lantern", tx - 0.42, feet + 0.77, tz + 0.02, 0, 0);
		c.prop("basket", tx - 1.6, feet, tz + 1.9, 30, 0);
		c.prop("cushions", tx - 2.6, feet, tz - 1.6, 0, 2);
		c.prop("tree_wind", 174.4, Land.ground(c, 174.4, 107.0), 107.0, 0, 61);
		Building.lamp(c, "lamp_crook", 176.6, Land.ground(c, 176.6, 116.4), 116.4, 200, 0);
		Building.lights(c, 175.6, Land.ground(c, 174.4, 107.0) + 2.5, 107.0, 176.8, Land.ground(c, 176.6, 116.4) + 2.55, 116.0, 1, 10);
		c.prop("rock_cluster", 179.4, Land.ground(c, 179.4, 107.6), 107.6, 0, 1);
		c.prop("salt_plant", 180.6, Land.ground(c, 180.6, 115.8), 115.8, 0, 4);
		c.mark("farms.table2", tx - 2.0, feet, tz, -75);
		c.mark("farms.table2.a.seat", tx - 0.35, feet, tz - 1.05, 20);
		c.mark("farms.table2.b.seat", tx - 0.35, feet, tz + 1.05, 160);
		c.mark("view.highlands", 181.4, feet, 114.6, -80);

		// Under the overhang somebody has a place too.
		double hx = 183.0;
		double hz = 112.0;
		c.prop("bedroll", hx, c.ground(hx, hz, 104), hz, 90, 2);
		c.prop("campfire_off", hx + 2.0, c.ground(hx + 2.0, hz + 1.0, 104), hz + 1.0, 0, 0);
		c.mark("find.highlands.2", hx + 0.6, c.ground(hx + 0.6, hz + 1.4, 104), hz + 1.4, 90);
	}

	/** The eastern meadow: ribs of the old seabed break through the turf, between them walls that nobody mends any more. */
	private static void ribs(Canvas c) {
		// Middle x, z, half length, half width, height, turn in degrees.
		double[][] all = {{227.5, 103.5, 8.5, 2.9, 3.6, 24}, {199.0, 90.5, 7.5, 2.6, 3.0, -14}, {229.5, 121.0, 6.5, 2.4, 2.4, 12}, {205.5, 128.0, 5.5, 2.0, 1.9, -20},
				{225.0, 91.0, 3.6, 1.6, 1.5, 30}, {208.0, 88.0, 3.2, 1.5, 1.4, -8}};

		for (double[] rib : all) {
			double cos = Math.cos(Math.toRadians(rib[5]));
			double sin = Math.sin(Math.toRadians(rib[5]));

			for (int x = (int) (rib[0] - rib[2]) - 1; x <= rib[0] + rib[2] + 1; x++) {
				for (int z = (int) (rib[1] - rib[2]) - 1; z <= rib[1] + rib[2] + 1; z++) {
					double dx = x + 0.5 - rib[0];
					double dz = z + 0.5 - rib[1];
					double u = (dx * cos + dz * sin) / rib[2];
					double v = (dz * cos - dx * sin) / rib[3];
					double r = Math.hypot(u, v) + 0.35 * (Noise.hash(x / 2, z, 8, 406) - 0.5);

					if (r >= 1.0) {
						continue;
					}

					// Steep to the north, a long slope to the south: how the layers lie.
					double h = rib[4] * (1.0 - r * r) * (v < 0.0 ? 1.0 : 1.0 - 0.45 * v);
					int top = c.land(x, z);

					for (int y = top - 1; y <= top + (int) Math.round(h); y++) {
						c.set(x, y, z, CLIFF.at(x, y, z));
					}
				}
			}
		}

		Turf.wall(c, 3, new double[] {193.0, 100.0}, new double[] {203.0, 96.4}, new double[] {212.0, 95.0});
		Turf.wall(c, 3, new double[] {219.0, 125.6}, new double[] {226.0, 114.0});
	}

	/** A round pond that drinks the fog; the animals know it. */
	private static void pond(Canvas c) {
		double cx = 209.0;
		double cz = 110.0;
		Land land = new Land(c, 192, 95, 226, 126);
		land.flat(Land.disc(cx, cz, 9.5, 8.0), 100, 5, Turf.MEADOW);
		land.lay();

		for (int x = 198; x <= 220; x++) {
			for (int z = 100; z <= 120; z++) {
				double r = Math.hypot((x + 0.5 - cx) / 7.6, (z + 0.5 - cz) / 6.2) + 0.13 * (Noise.hash(x / 2, z / 2, 5, 405) - 0.5);

				if (r < 1.0) {
					int deep = r < 0.45 ? 3 : r < 0.75 ? 2 : 1;
					c.set(x, 99 - deep, z, OsmaraBlocks.SHELL_GRIT);
					c.fill(x, 100 - deep, z, x, 99, z, Blocks.WATER);
					c.clear(x, 100, z, x, 101, z);
				} else if (r < 1.12) {
					c.set(x, 99, z, Canvas.state(Noise.hash(x, z, 6, 405) < 0.4 ? OsmaraBlocks.SHELFSTONE : OsmaraBlocks.SHELL_GRIT));
				}
			}
		}

		String[] kinds = {"rock_small", "salt_plant", "rock_cluster", "tuft", "salt_plant", "rock_small", "tuft_flower", "salt_plant"};

		for (int i = 0; i < 20; i++) {
			double a = i * 0.93;
			double r = 1.18 + 0.12 * Noise.hash(i, 3, 7, 405);
			double x = cx + Math.cos(a) * 7.6 * r;
			double z = cz + Math.sin(a) * 6.2 * r;
			c.prop(kinds[i % kinds.length], x, Land.ground(c, x, z), z, i * 60, i * 5 + 2);
		}

		c.prop("bench_wood", 199.0, Land.ground(c, 199.0, 113.4), 113.4, -80, 1);
		c.prop("bucket", 201.6, Land.ground(c, 201.6, 103.2), 103.2, 0, 1);
		c.prop("tamarisk", 217.6, Land.ground(c, 217.6, 104.4), 104.4, 0, 2);
		c.prop("tamarisk", 215.4, Land.ground(c, 215.4, 117.4), 117.4, 0, 6);
		c.prop("toy_boat", 204.8, 99.86, 111.0, 60, 2);
		c.mark("highlands.pond", 198.2, Land.ground(c, 198.2, 108.6), 108.6, -80);
		c.mark("highlands.herd.1", 216.4, Land.ground(c, 216.4, 113.0), 113.0, 60);
		c.mark("highlands.herd.2", 205.4, Land.ground(c, 205.4, 118.2), 118.2, 170);
		c.mark("highlands.herd.3", 213.0, Land.ground(c, 213.0, 101.2), 101.2, 20);
	}

	/** An old watch tower, broken by the wind on its north side. High up a floor that no stair reaches any more. */
	private static void tower(Canvas c) {
		double cx = 160.5;
		double cz = 78.5;
		int y = (int) Math.round(Land.ground(c, cx, cz)) + 1;
		Land land = new Land(c, 146, 66, 175, 93);
		land.flat(Land.disc(cx, cz, 6.4, 6.4), y, 6, null);
		land.lay();

		for (int h = -2; h <= 15; h++) {
			for (int x = 154; x <= 166; x++) {
				for (int z = 72; z <= 84; z++) {
					double dx = x + 0.5 - cx;
					double dz = z + 0.5 - cz;
					double r = Math.hypot(dx, dz);
					double wall = 4.9 - h * 0.05;

					if (r > wall) {
						continue;
					}

					double a = Math.atan2(dz, dx);
					// The break runs down towards the north-east.
					double broken = 15.5 - 9.5 * Math.pow(Math.max(0.0, Math.cos(a + 1.0)), 1.6) + 1.6 * Noise.hash(x, z, 1, 406);

					if (r > wall - 1.35) {
						if (h < broken) {
							c.set(x, y + h, z, OLD.at(x, y + h, z));
						}
					} else if (h < 0) {
						c.set(x, y + h, z, OsmaraBlocks.SHELFSTONE_BAND);
					} else {
						boolean floor = h == 5 && Math.cos(a - 2.4) > -0.25 || h == 9 && Math.cos(a - 2.6) > 0.35;
						c.set(x, y + h, z, floor ? OsmaraBlocks.DRIFTWOOD.full() : Blocks.AIR.defaultBlockState());
					}
				}
			}
		}

		// The way in from the south, an arch; slits; the ladder ends at the first floor.
		c.clear(160, y, 82, 160, y + 2, 84);
		c.clear(161, y, 82, 161, y + 1, 84);
		c.clear(156, y + 7, 78, 155, y + 8, 78);
		c.clear(160, y + 7, 82, 160, y + 8, 83);
		c.clear(156, y + 12, 78, 155, y + 13, 78);
		c.fill(157, y, 80, 157, y + 5, 80, Blocks.AIR);
		Building.ladder(c, 157, y, 80, Direction.EAST, y + 5);
		// (Room to step off it.)
		c.clear(157, y + 6, 80, 157, y + 7, 80);
		c.prop("rubble_big", 166.4, Land.ground(c, 166.4, 74.0), 74.0, 40, 1);
		c.prop("rubble", 164.6, Land.ground(c, 164.6, 70.6), 70.6, 0, 3);
		c.prop("rubble", 169.4, Land.ground(c, 169.4, 77.0), 77.0, 80, 4);
		c.prop("campfire_off", 161.8, y, 79.4, 0, 2);
		c.prop("crate_open", 162.4, y, 77.0, 30, 1);
		c.prop("vines_hung", 159.6, y + 4, 76.8, 0, 11);
		c.prop("sign_scratch", 158.0, y + 6.2, 76.6, 45, 1);
		c.prop("bedroll", 159.4, y + 6, 80.6, 20, 1);
		Building.lamp(c, "lantern", 158.4, y + 6, 79.0, 0, 2);
		c.prop("star_stone", 158.2, y + 10, 79.4, -90, 0);
		c.prop("chest", 158.8, y + 10, 80.8, -140, 3);
		c.prop("upper_telescope", 158.9, y + 10, 77.4, 100, 0);
		c.mark("highlands.tower", 160.9, y, 86.0, 180);
		c.mark("highlands.leap1", 159.6, y + 10, 79.4, 90);
		c.mark("find.highlands.3", 159.8, y + 10, 80.2, 60);
		c.mark("find.highlands.4", 159.6, y + 6, 79.6, 90);
		c.prop("tree_wind", 152.6, Land.ground(c, 152.6, 82.0), 82.0, 0, 71);
		Turf.wall(c, 2, new double[] {150, 87}, new double[] {171, 88});
	}

	/** Up the western mountain: cairns, a seat, the oldest stone. */
	private static void west(Canvas c) {
		double[][] cairns = {{70.4, 134.6}, {63.6, 131.0}, {60.4, 124.4}, {57.0, 118.6}};

		for (int i = 0; i < cairns.length; i++) {
			c.prop("cairn", cairns[i][0], Land.ground(c, cairns[i][0], cairns[i][1]), cairns[i][1], i * 80, i);
		}

		double x = 57.5;
		double z = 112.5;
		int y = (int) Math.round(Land.ground(c, x, z));
		Land land = new Land(c, 50, 104, 66, 122);
		land.flat(Land.disc(x, z, 4.6, 4.6), y, 3, null);
		land.path(1.8, 2, null, new double[] {61, Land.ground(c, 61, 125), 125}, new double[] {58.6, (Land.ground(c, 61, 125) + y) / 2, 119}, new double[] {58, y, 114});
		land.lay();
		c.prop("star_stone", x - 1.6, Land.ground(c, x - 1.6, z), z, -90, 2);
		c.prop("bench_stone", x + 1.0, Land.ground(c, x + 1.0, z - 2.4), z - 2.4, -90, 1);
		Turf.pole(c, 58, 115, 4);
		c.prop("dew_basin", x + 2.0, Land.ground(c, x + 2.0, z + 1.4), z + 1.4, 0, 1);
		Bits.glow(c, "grave_lamp", x - 1.0, Land.ground(c, x - 1.0, z + 1.0), z + 1.0, 0, 2, 12);
		c.mark("highlands.stone", x + 0.6, Land.ground(c, x + 0.6, z), z, 90);
		c.mark("view.farms", x + 2.8, Land.ground(c, x + 2.8, z - 1.0), z - 1.0, -90);
		c.mark("find.highlands.5", x - 2.8, Land.ground(c, x - 2.8, z - 1.2), z - 1.2, 0);
	}

	/** Where something great lay down long ago; the wind has made a whistle of it. */
	private static void hollow(Canvas c) {
		double cx = 81.0;
		double cz = 187.0;

		for (int i = 0; i < 7; i++) {
			double x = cx - 7.0 + i * 2.2;
			double wide = 2.5 - 0.09 * (i - 3) * (i - 3);

			for (int side = -1; side <= 1; side += 2) {
				if (i == 5 && side > 0) {
					c.prop("bones", x + 0.4, Land.ground(c, x + 0.4, cz + 2.8), cz + 2.8, 30, 3);
				} else {
					double z = cz - side * wide;
					c.prop("bone_rib", x, Land.ground(c, x, z), z, side > 0 ? 0 : 180, i * 3 + side);
				}
			}
		}

		c.prop("skull", cx + 9.6, Land.ground(c, cx + 9.6, cz + 0.4), cz + 0.4, -75, 0);
		Turf.pole(c, 87, 189, 3);
		c.prop("shells", 77.4, Land.ground(c, 77.4, 187.6), 187.6, 0, 2);
		c.prop("campfire_off", 80.4, Land.ground(c, 80.4, 187.2), 187.2, 0, 1);
		c.prop("cushions", 78.6, Land.ground(c, 78.6, 186.4), 186.4, 0, 3);
		c.prop("star_stone", 72.0, Land.ground(c, 72.0, 187.0), 187.0, -90, 4);
		c.mark("find.highlands.7", 74.45, Land.ground(c, 74.45, 187.45), 187.45, 90);
		c.mark("highlands.hollow", 88.4, Land.ground(c, 88.4, 183.0), 183.0, 50);
		Building.street(c, Street.TRACK, 1.6, 73, new double[] {94, 178}, new double[] {90, 180}, new double[] {88, 183.6});
	}

	/** A fold for the animals on the south slope, round, of loose stone; and in the north a boat where no water ever was. */
	private static void fold(Canvas c) {
		double cx = 141.0;
		double cz = 188.0;
		double[] last = null;

		for (int i = 0; i <= 14; i++) {
			double a = Math.PI * 2 * i / 14 + 0.4;
			double[] p = {cx + Math.cos(a) * 6.4, cz + Math.sin(a) * 5.6};

			if (last != null && i != 11) {
				Turf.wall(c, 0, last, p);
			}

			last = p;
		}

		c.prop("feed_rack", cx - 1.6, Land.ground(c, cx - 1.6, cz + 1.4), cz + 1.4, 20, 1);
		c.prop("trough", cx + 2.2, Land.ground(c, cx + 2.2, cz - 1.0), cz - 1.0, 80, 1);
		c.prop("hay_bale", cx - 3.4, Land.ground(c, cx - 3.4, cz - 1.2), cz - 1.2, 30, 4);
		c.prop("tree_wind", cx - 8.0, Land.ground(c, cx - 8.0, cz - 2.0), cz - 2.0, 0, 88);
		c.prop("wind_bells", cx + 9.0, Land.ground(c, cx + 9.0, cz - 3.0), cz - 3.0, 60, 2);
		c.mark("highlands.herd.4", cx, Land.ground(c, cx, cz), cz, 60);
		c.mark("highlands.herd.5", cx + 2.4, Land.ground(c, cx + 2.4, cz + 2.4), cz + 2.4, -120);
		c.mark("highlands.fold", cx + 7.6, Land.ground(c, cx + 7.6, cz - 6.6), cz - 6.6, 40);

		double bx = 222.0;
		double bz = 84.0;
		c.prop("boat_fishing_broken", bx, Land.ground(c, bx, bz), bz, 118, 3);
		c.prop("driftwood_big", bx - 5.6, Land.ground(c, bx - 5.6, bz + 2.4), bz + 2.4, 40, 1);
		c.prop("tamarisk", bx + 3.8, Land.ground(c, bx + 3.8, bz + 3.6), bz + 3.6, 0, 4);
		c.prop("campfire_off", bx - 2.6, Land.ground(c, bx - 2.6, bz + 4.4), bz + 4.4, 0, 3);
		c.prop("sign_scratch", bx - 1.2, Land.ground(c, bx - 1.2, bz + 5.2) + 0.1, bz + 5.2, 0, 0);
		c.prop("shells", bx - 4.0, Land.ground(c, bx - 4.0, bz - 1.6), bz - 1.6, 0, 5);
		c.mark("find.highlands.8", bx - 3.8, Land.ground(c, bx - 3.8, bz + 3.0), bz + 3.0, -140);
	}

	/** The road between the graves and the farms, a sign at the fork, a shrine, walls on its windward side. */
	private static void roads(Canvas c) {
		c.prop("sign_post", 208.9, Land.ground(c, 208.9, 187.6), 187.6, 30, 1);
		c.prop("sign_post", 172.6, Land.ground(c, 172.6, 143.0), 143.0, -50, 2);
		c.prop("sign_post", 98.8, Land.ground(c, 98.8, 174.6), 174.6, 90, 3);
		Turf.wall(c, 5, new double[] {181, 142}, new double[] {171, 137}, new double[] {159, 135.4});
		Turf.wall(c, 4, new double[] {95.4, 176}, new double[] {89.6, 188}, new double[] {85.4, 198});

		// A shrine for those who go by: a boat's bow set upright, a lamp that is fed by whoever passes.
		double x = 161.0;
		double z = 142.6;
		c.prop("grave_bow", x, Land.ground(c, x, z), z, 180, 1 + 8 * 9);
		Bits.glow(c, "grave_lamp", x - 0.9, Land.ground(c, x - 0.9, z - 0.4), z - 0.4, 180, 0, 12);
		c.prop("candles", x + 0.8, Land.ground(c, x + 0.8, z - 0.5), z - 0.5, 0, 0);
		c.prop("bench_stone", x - 2.8, Land.ground(c, x - 2.8, z), z, 180, 0);
		Turf.pole(c, 163, 143, 6);
		c.mark("highlands.shrine", x, Land.ground(c, x, z - 1.8), z - 1.8, 0);
		// A milk stand at the farms' end of the road, a cart that waits for somebody.
		c.prop("crate_stack", 157.0, Land.ground(c, 157.0, 141.6) - 0.125, 141.6, 0, 2);
		c.prop("sheaf", 155.2, Land.ground(c, 155.2, 141.4), 141.4, 0, 1);

		// Lamps where the road is near a drop.
		double[][] lamps = {{186.4, 172.6}, {178.4, 151.6}, {166.0, 141.6}, {101.4, 160.6}, {94.4, 182.0}, {209.6, 182.4}};

		for (int i = 0; i < lamps.length; i++) {
			Building.lamp(c, i % 2 == 0 ? "lamp_crook" : "lamp_street", lamps[i][0], Land.ground(c, lamps[i][0], lamps[i][1]), lamps[i][1], i * 70, i);
		}
	}

	/** What grows here: less on the ridges, more in the lee; groups, not a carpet. */
	private static void grow(Canvas c) {
		String[] kinds = {"tuft", "tuft", "tuft_flower", "salt_plant", "shrub_dry", "rock_small", "lichen", "tuft", "rock_cluster"};

		for (int gx = 54; gx < 236; gx += 4) {
			for (int gz = 70; gz < 198; gz += 4) {
				double x = gx + 4 * Noise.hash(gx, gz, 1, 407);
				double z = gz + 4 * Noise.hash(gx, gz, 2, 407);
				double thick = Noise.hash(gx / 12, gz / 12, 3, 407);

				if (Noise.hash(gx, gz, 4, 407) > 0.08 + 0.36 * thick || Math.hypot((x - 206.5) / 23, (z - 158.5) / 21) < 1 || x > 88 && x < 156 && z > 104 && z < 176 || x > 70 && x < 102 && z > 146 && z < 168) {
					continue;
				}

				int bx = (int) Math.floor(x);
				int bz = (int) Math.floor(z);
				int top = c.top(bx, bz);
				Object under = OsmaraBlocks.cubeOf(c.get(bx, top, bz));

				if (under != OsmaraBlocks.SALT_TURF && under != OsmaraBlocks.SHELF_MOSS && under != OsmaraBlocks.HEATH) {
					continue;
				}

				c.prop(kinds[(int) (Noise.hash(gx, gz, 5, 407) * kinds.length)], x, Land.ground(c, x, z), z, 360 * Noise.hash(gx, gz, 6, 407), gx + gz * 3);
			}
		}

		double[][] trees = {{106.4, 103.6}, {113.0, 102.0}, {92.0, 109.0}, {139.0, 113.4}, {146.0, 110.6}, {84.6, 138.4}, {161.0, 154.0}, {168.6, 160.4}, {190.4, 120.6}, {225.0, 128.6}, {128.0, 76.0}, {104.0, 80.6}, {186.0, 92.0}, {226.6, 96.4}, {174.0, 172.6},
				{152.0, 180.6}, {120.6, 184.4}};

		for (double[] t : trees) {
			c.prop("tree_wind", t[0], Land.ground(c, t[0], t[1]), t[1], 0, (int) (t[0] * 3 + t[1]));
		}
	}
}
