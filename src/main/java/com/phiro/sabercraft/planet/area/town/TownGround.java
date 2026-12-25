package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.TownKit.G;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Street;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: the ground the old half of the town stands on: levels, terraces, the square, the ways up to the upper town, to the north road and the south gate. */
final class TownGround {
	/** The square before the tower; its floor lies one step over the market. */
	static final int SQUARE = G + 1;
	/** The terrace in the south with the wash house and the hull cabins. */
	static final int SOUTH = G + 2;
	/** The upper town's street. */
	static final int UPPER = G + 14;
	private static final double[] SQUARE_PLAN = {262, 231, 264.5, 228, 278, 227.5, 290, 229, 292, 235, 292, 242, 289.5, 244.5, 278.5, 245, 277.5, 250.2, 266, 250.2, 262, 246, 261, 240};
	private static final double[] SOUTH_PLAN = {255, 276, 272, 276, 272, 282, 281, 282, 281, 300, 277, 303, 268, 305, 258, 301, 253, 294, 252, 284};
	static final Paint WALLS = Canvas.worn(61, 0.3F, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.MASONRY.block, OsmaraBlocks.BARNACLE_STONE);
	static final Paint OLD_WALLS = Canvas.mix(62, OsmaraBlocks.QUAY, OsmaraBlocks.QUAY, OsmaraBlocks.QUAY_BLOCK, Blocks.CRACKED_NETHER_BRICKS, OsmaraBlocks.SHELFSTONE_DARK);
	private static final Noise NOISE = new Noise(8134);

	private TownGround() {
	}

	static void build(Canvas c) {
		levels(c);
		terraces(c);
		square(c);
		south(c);
		upperStairs(c);
		clayLane(c);
		northRoad(c);
		pave(c);
	}

	/** Lays the cobbles in patches: dark and polished where feet go, pale and dry where nobody walks. */
	private static void pave(Canvas c) {
		for (int x = 236; x <= 305; x++) {
			for (int z = 196; z <= 321; z++) {
				int y = c.top(x, z);
				OsmaraBlocks.Cube cube = OsmaraBlocks.cubeOf(c.get(x, y, z));

				if (cube != OsmaraBlocks.COBBLES && cube != OsmaraBlocks.COBBLES_WET && cube != OsmaraBlocks.SHELFSTONE_DARK) {
					continue;
				}

				// Where people walk most: the square, through the market, the lanes.
				MarketWhale.Spot near = MarketWhale.at((x - 270) * 1.15);
				double busy = Math.max(0.0, 1.0 - Math.hypot(x + 0.5 - near.x(), z + 0.5 - near.z()) / 5.5);
				busy = Math.max(busy, z >= 235 && z <= 242 ? 0.8 : 0.0);
				double n = NOISE.fbm(x * 1.1, z * 1.1, 13.0, 2) + (Noise.hash(x, 4, z, 42) - 0.5) * 0.3 + busy * 0.8;
				c.set(x, y, z, n > 0.1 ? OsmaraBlocks.COBBLES_WET : n < -0.42 ? OsmaraBlocks.SHELFSTONE_DARK : OsmaraBlocks.COBBLES);
			}
		}
	}

	/** Beaten ground between the houses: grit, old cobbles, tufts of turf where nobody walks. */
	static BlockState yard(int x, int z) {
		double n = NOISE.fbm(x, z, 9.0, 3) + (Noise.hash(x, 1, z, 40) - 0.5) * 0.25;

		if (n > 0.34) {
			return OsmaraBlocks.SHELL_GRIT.state();
		}

		return OsmaraBlocks.COBBLES.state();
	}

	private static void levels(Canvas c) {
		for (int x = 250; x <= 305; x++) {
			for (int z = 212; z <= 315; z++) {
				if (x >= 292 && z < 250) {
					continue;
				}

				// (The paving frays out towards the hill.)
				if (x < 256 && z > 274 && NOISE.fbm(x * 1.4, z * 1.4, 6.0, 2) * 5.0 + 253.0 > x) {
					continue;
				}

				int feet = c.land(x, z) + 1;

				if (Math.abs(feet - G) <= 2 && (z <= 310 || feet > G - 2) || z > 250 && z < 300 && x > 262 && feet < G + 4) {
					TownKit.ground(c, x, G, z, yard(x, z));
				}
			}
		}
	}

	/** The slopes above the town, held by dry stone walls: gardens three blocks over each other. */
	private static void terraces(Canvas c) {
		int[][] feet = new int[56][120];

		for (int i = 0; i < 56; i++) {
			for (int j = 0; j < 120; j++) {
				feet[i][j] = terrace(c, 236 + i, 200 + j);
			}
		}

		for (int i = 1; i < 55; i++) {
			for (int j = 1; j < 119; j++) {
				int x = 236 + i;
				int z = 200 + j;
				int y = feet[i][j];

				if (y == 0) {
					continue;
				}

				int low = y;

				for (Direction side : Direction.Plane.HORIZONTAL) {
					int other = feet[i + side.getStepX()][j + side.getStepZ()];
					low = Math.min(low, other == 0 ? c.top(x + side.getStepX(), z + side.getStepZ()) + 1 : other);
				}

				double n = NOISE.fbm(x + 90, z, 7.0, 2);
				TownKit.ground(c, x, y, z, n > 0.3 ? OsmaraBlocks.HEATH.state() : n < -0.4 ? OsmaraBlocks.SHELL_GRIT.state() : OsmaraBlocks.SALT_TURF.state());

				if (low < y) {
					for (int h = y - 1; h >= Math.max(low - 1, y - 6); h--) {
						c.set(x, h, z, WALLS.at(x, h, z));
					}

					if (NOISE.at(x * 0.21, z * 0.21) > -0.1) {
						c.set(x, y, z, OsmaraBlocks.MASONRY.slab());
					}
				}
			}
		}
	}

	/** The height of a garden, or 0 where the hill stays as it is. */
	private static int terrace(Canvas c, int x, int z) {
		// (The hill's shape without its little steps, and in fields: walls run straight for a while.)
		boolean west = z >= 252 && z <= 316 && x <= 262 + Math.max(0, (z - 300)) * 1.6;
		boolean north = z >= 206 && z <= 219 && x >= 256 && x <= 290;
		int across = west ? 3 : 7;
		int down = west ? 7 : 3;
		int shift = Math.floorMod(Math.floorDiv(west ? x : z, 3) * 3, 7);
		x = Math.floorDiv(x + (west ? 0 : shift), across) * across + across / 2 - (west ? 0 : shift);
		z = Math.floorDiv(z + (west ? shift : 0), down) * down + down / 2 - (west ? shift : 0);
		double land = 0.0;

		for (int i = -2; i <= 2; i++) {
			for (int j = -2; j <= 2; j++) {
				land += (c.land(x + i * 2, z + j * 2) + 1) / 25.0;
			}
		}

		if (!west && !north || land < G + 2 || land > G + 14) {
			return 0;
		}

		return G + (int) Math.round((land - G) / 4.0) * 4 - 1;
	}

	private static void square(Canvas c) {
		Paint stones = Building.paving(Street.HARBOUR, 5);

		for (int x = 260; x <= 292; x++) {
			for (int z = 226; z <= 251; z++) {
				if (x < 292 && TownKit.in(SQUARE_PLAN, x + 0.5, z + 0.5)) {
					TownKit.ground(c, x, SQUARE, z, stones.at(x, SQUARE - 1, z));
				}
			}
		}

		// The main street comes in from the dock.
		Building.street(c, Street.HARBOUR, 5, 11, new double[] {292, G, 238.5}, new double[] {286.5, SQUARE, 238.5});

		// Two rings of dark stone round the well, worn away on the side where people go to the market.
		for (int x = 266; x <= 288; x++) {
			for (int z = 229; z <= 249; z++) {
				double d = Math.hypot(x + 0.5 - 276.5, z + 0.5 - 235.5);

				if ((Math.abs(d - 5.5) < 0.5 || Math.abs(d - 2.9) < 0.5) && Noise.hash(x, 3, z, 44) < (z > 238 ? 0.55F : 0.9F) && c.isAir(x, SQUARE, z)) {
					c.set(x, SQUARE - 1, z, OsmaraBlocks.QUAY.full());
				}
			}
		}

		// The step down into the market, hollow in the middle.
		for (int x = 266; x <= 278; x++) {
			if (c.open(x, SQUARE - 1, 251) && !c.open(x, SQUARE - 1, 250)) {
				c.set(x, SQUARE - 1, 251, x >= 271 && x <= 273 ? OsmaraBlocks.QUAY.slab() : OsmaraBlocks.QUAY.stairs(Direction.NORTH));
			}
		}
	}

	private static void south(Canvas c) {
		Paint stones = Building.paving(Street.HARBOUR, 9);

		for (int x = 250; x <= 282; x++) {
			for (int z = 274; z <= 306; z++) {
				if (TownKit.in(SOUTH_PLAN, x + 0.5, z + 0.5) && c.land(x, z) + 1 < G + 5) {
					boolean edge = !TownKit.in(SOUTH_PLAN, x + 1.5, z + 0.5) || !TownKit.in(SOUTH_PLAN, x + 0.5, z + 1.5) || !TownKit.in(SOUTH_PLAN, x + 0.5, z - 0.5);
					BlockState top = NOISE.fbm(x, z + 40, 8.0, 2) > 0.1 ? yard(x, z) : stones.at(x, SOUTH - 1, z);
					TownKit.ground(c, x, SOUTH, z, top);

					if (edge) {
						c.fill(x, G - 1, z, x, SOUTH - 1, z, OLD_WALLS);
					}
				}
			}
		}

		// Steps from the market lane, from the narrow lane and out of the cats' yard.
		steps(c, 268, G, 274, 272, Direction.SOUTH);
		steps(c, 282, G, 296, 299, Direction.WEST);
		steps(c, 282, G, 285, 287, Direction.WEST);
		// Out to the south gate, down the hill.
		TownKit.open(c, 283, G + 1, 304, 288, 321);
		Building.street(c, Street.HARBOUR, 4, 21, new double[] {279.5, SOUTH, 297.5}, new double[] {281.5, SOUTH - 0.5, 303}, new double[] {285, G - 0.5, 311}, new double[] {286.5, G - 2, 317.5}, new double[] {287, G - 2.5, 322});
		// The narrow lane to the quay.
		Building.street(c, Street.HARBOUR, 3, 23, new double[] {306, G, 298}, new double[] {295, G, 298.4}, new double[] {284, G, 298});
	}

	/** Two steps up in a passage: from {@code a} to {@code b} across, the first at x, z. */
	private static void steps(Canvas c, int x, int feet, int z, int b, Direction up) {
		boolean alongX = up.getAxis() == Direction.Axis.Z;

		for (int i = 0; i <= (alongX ? b - x : b - z); i++) {
			int px = alongX ? x + i : x;
			int pz = alongX ? z : z + i;

			for (int k = 0; k < 2; k++) {
				int sx = px + up.getStepX() * k;
				int sz = pz + up.getStepZ() * k;
				TownKit.ground(c, sx, feet + k, sz, OsmaraBlocks.QUAY.full());
				boolean hollow = i > 0 && i < (alongX ? b - x : b - z) && Noise.hash(sx, k, sz, 46) < 0.6F;
				c.set(sx, feet + k, sz, hollow ? OsmaraBlocks.QUAY.slab() : OsmaraBlocks.QUAY.stairs(up));
			}
		}
	}

	/** The great stair to the upper town: up beside the wall over the square, round the view terrace, through the west gate. */
	private static void upperStairs(Canvas c) {
		int[][] way = {{265, SQUARE, 238}, {258, G + 5, 238}, {258, G + 9, 229}, {247, G + 13, 229}, {247, UPPER, 238}, {236, UPPER, 238}};

		for (int i = 0; i + 1 < way.length; i++) {
			int low = Math.min(way[i][1], way[i + 1][1]);
			TownKit.open(c, Math.min(way[i][0], way[i + 1][0]) - 2, Math.max(low + 3, low), Math.min(way[i][2], way[i + 1][2]) - 2, Math.max(way[i][0], way[i + 1][0]) + 2, Math.max(way[i][2], way[i + 1][2]) + 2);
		}

		Building.stairs(c, OsmaraBlocks.MASONRY, WALLS, null, 5, way);
		// Trodden hollow in the middle.
		hollow(c, 256, 87, 229, 265, 96, 238, OsmaraBlocks.MASONRY.stairs, 238, true);
		hollow(c, 257, 91, 229, 259, 96, 237, OsmaraBlocks.MASONRY.stairs, 258, false);
		hollow(c, 249, 95, 229, 257, 100, 229, OsmaraBlocks.MASONRY.stairs, 229, true);

		// Landings paved with something from a ship's floor.
		for (int x = 256; x <= 260; x++) {
			for (int z = 227; z <= 240; z++) {
				if (c.isAir(x, G + 5, z) && z >= 238 || z <= 230 && c.isAir(x, G + 9, z)) {
					c.set(x, (z >= 238 ? G + 5 : G + 9) - 1, z, x > 256 && x < 260 && Noise.hash(x, 4, z, 47) < 0.85F ? OsmaraBlocks.TILES_FLOOR : OsmaraBlocks.QUAY_BLOCK);
				}
			}
		}

		for (int x = 236; x <= 249; x++) {
			for (int z = 227; z <= 240; z++) {
				if ((x >= 245 || z >= 236) && !c.open(x, UPPER - 1, z) || x >= 245 && z <= 229) {
					int y = z <= 229 ? UPPER - 2 : UPPER - 1;

					if (OsmaraBlocks.familyOf(c.get(x, y, z).getBlock()) == OsmaraBlocks.MASONRY && !(c.get(x, y, z).getBlock() instanceof net.minecraft.world.level.block.StairBlock)) {
						c.set(x, y, z, Building.paving(Street.UPPER, 7).at(x, y, z));
					}
				}
			}
		}

		// The wall over the square: a parapet, two vaults below it.
		c.fill(261, G, 227, 261, G + 8, 235, WALLS);
		c.fill(261, G + 9, 227, 261, G + 9, 233, OsmaraBlocks.MASONRY.wall);
		c.fill(261, G + 5, 233, 261, G + 8, 235, TownKit.AIR);
		c.fill(261, G + 6, 233, 261, G + 7, 233, WALLS);
		c.set(261, G + 8, 233, OsmaraBlocks.MASONRY.wall);
		c.set(261, G + 7, 234, OsmaraBlocks.MASONRY.wall);
		c.set(261, G + 6, 234, WALLS.at(261, G + 6, 234));
		c.set(261, G + 5, 234, WALLS.at(261, G + 5, 234));
		c.set(261, G + 5, 235, WALLS.at(261, G + 5, 235));
		c.set(261, G + 6, 235, OsmaraBlocks.MASONRY.wall);
		c.fill(255, G + 9, 226, 261, G + 9, 226, OsmaraBlocks.MASONRY.wall);
		c.fill(255, G, 226, 261, G + 8, 226, WALLS);
		viewTerrace(c);
		catStairs(c);
		westGate(c);
	}

	/** Slabs instead of stairs along the middle line, here and there. */
	private static void hollow(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, net.minecraft.world.level.block.Block stair, int line, boolean alongX) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				if (Math.abs((alongX ? z : x) - line) > 1) {
					continue;
				}

				for (int y = y0; y <= y1; y++) {
					if (c.get(x, y, z).is(stair) && Noise.hash(x, y, z, 48) < ((alongX ? z : x) == line ? 0.85F : 0.3F)) {
						c.set(x, y, z, OsmaraBlocks.MASONRY.slab());
					}
				}
			}
		}
	}

	/** A small place to look over the harbour, on vaults over the first landing. */
	private static void viewTerrace(Canvas c) {
		c.fill(250, G + 4, 231, 255, UPPER - 1, 240, WALLS);
		TownKit.open(c, 250, UPPER, 231, 255, 240);

		for (int x = 250; x <= 255; x++) {
			for (int z = 231; z <= 240; z++) {
				boolean rim = x >= 254 || x == 250 || z == 231 || z == 240;
				c.set(x, UPPER - 1, z, rim || Noise.hash(x, 5, z, 49) < 0.15F ? OsmaraBlocks.QUAY_BLOCK : OsmaraBlocks.TILES_FLOOR);
			}
		}

		// It juts out over the landing on brackets.
		c.fill(256, UPPER - 1, 233, 256, UPPER - 1, 239, OsmaraBlocks.QUAY.full());

		for (int z = 233; z <= 239; z += 2) {
			c.set(256, UPPER - 2, z, OsmaraBlocks.QUAY.stairs(Direction.WEST, true));
		}

		Building.railing(c, OsmaraBlocks.QUAY.wall.defaultBlockState(), 0.0, new int[] {255, UPPER, 231}, new int[] {255, UPPER, 232}, new int[] {256, UPPER, 233}, new int[] {256, UPPER, 239}, new int[] {255, UPPER, 240}, new int[] {250, UPPER, 240});
		c.fill(250, UPPER, 231, 254, UPPER, 231, OsmaraBlocks.QUAY.wall);
		// A vault with a bench at the landing, and a blind one higher up.
		Building.arch(c, 255, G + 5, 237, Direction.EAST, 3, 3, 2, OsmaraBlocks.QUAY);
		c.fill(253, G + 4, 235, 255, G + 4, 239, OsmaraBlocks.QUAY_BLOCK);
		c.fill(254, G + 5, 236, 254, G + 7, 238, TownKit.AIR);
		c.prop("bench_stone", 254.3, G + 5, 237.5, -90, 2);
		TownKit.wall(c, "lamp_wall", 256, G + 7.6, 234, Direction.EAST, 1);
		TownKit.wall(c, "figurehead", 256, G + 9.2, 237, Direction.EAST, 1);
		TownKit.wall(c, "vines_wall", 256, G + 10, 239, Direction.EAST, 4);
		TownKit.wall(c, "vines_wall", 256, G + 9, 233, Direction.EAST, 7);
		Building.lamp(c, "lamp_double", 251.5, UPPER, 232.6, 0, 3);
		TownKit.seat(c, "bench_iron", 253.6, UPPER, 235.2, -90, 1, "terrace.seat");
		TownKit.seat(c, "bench_iron", 253.6, UPPER, 238.0, -90, 2, null);
		c.prop("telescope", 255.2, UPPER, 236.6, -100, 0);
		c.prop("planter", 251.0, UPPER, 239.4, 180, 1);
		c.prop("kelp_pot", 254.4, UPPER, 232.6, 0, 1);
		TownKit.mark(c, "terrace", 252.4, UPPER, 236.6, -95);
	}

	/** The short way for cats and children: steep, two wide, between the terrace and the captain's garden wall. */
	private static void catStairs(Canvas c) {
		TownKit.open(c, 247, G + 8, 241, 256, 242);
		Building.stairs(c, OsmaraBlocks.QUAY, OLD_WALLS, null, 2, new int[] {256, G + 5, 242}, new int[] {247, UPPER, 242});
		hollow(c, 247, G + 5, 241, 256, UPPER, 242, OsmaraBlocks.QUAY.stairs, 300, true);
		c.fill(256, G + 1, 243, 261, G + 4, 243, OLD_WALLS);
		c.fill(249, G + 5, 243, 256, G + 7, 243, OLD_WALLS);
		c.set(257, G + 5, 243, OsmaraBlocks.QUAY.wall);

		for (int x = 256; x <= 261; x++) {
			for (int z = 241; z <= 242; z++) {
				TownKit.ground(c, x, G + 5, z, OsmaraBlocks.QUAY_BLOCK.state());
			}

			c.set(x, G + 5, 243, OsmaraBlocks.QUAY.wall);
			c.fill(x, G + 1, 243, x, G + 4, 243, OLD_WALLS);
		}

		c.fill(261, G + 1, 241, 261, G + 4, 243, OLD_WALLS);
		c.fill(261, G + 5, 241, 261, G + 5, 243, OsmaraBlocks.QUAY.wall);
	}

	/** The gate to the upper town: two old towers' feet and a room over the way. */
	private static void westGate(Canvas c) {
		c.fill(240, UPPER - 4, 233, 242, UPPER + 7, 235, WALLS);
		c.fill(240, UPPER - 4, 241, 242, UPPER + 7, 243, WALLS);
		c.fill(240, UPPER, 236, 242, UPPER + 7, 240, WALLS);
		Building.arch(c, 242, UPPER, 238, Direction.EAST, 5, 5, 3, OsmaraBlocks.QUAY);
		Building.arch(c, 240, UPPER, 238, Direction.WEST, 5, 5, 1, OsmaraBlocks.QUAY);
		// The room over it, with a small roof of a boat's planks.
		Building.Style s = Building.Style.boards(OsmaraBlocks.BOATWOOD, OsmaraBlocks.ROOF_CLAY, 14);
		int top = Building.storey(c, 239, UPPER + 8, 234, 243, 242, s, 3);
		Building.brackets(c, 243, UPPER + 8, 234, 243, 242, Direction.EAST, s.wood());
		Building.brackets(c, 239, UPPER + 8, 234, 239, 242, Direction.WEST, s.wood());
		Building.gable(c, 239, top, 234, 243, 242, Direction.Axis.Z, s.gable().over(1).holes(0.06));
		Building.window(c, Building.Window.WIDE, 243, UPPER + 9, 237, Direction.EAST, s, 1);
		Building.window(c, Building.Window.SHUTTERED, 239, UPPER + 9, 238, Direction.WEST, s, 2);
		c.prop("weather_vane", 241.5, top + 3.4, 236.5, 20, 1);
		TownKit.wall(c, "tide_mark", 243, UPPER + 5.4, 234, Direction.EAST, 0);
		Building.lamp(c, "lantern_hung", 241.5, UPPER + 4, 238.5, 0, 0);
		TownKit.wall(c, "lamp_cage", 243, UPPER + 3, 235, Direction.EAST, 2);
		TownKit.wall(c, "lamp_cage", 243, UPPER + 3, 241, Direction.EAST, 3);
		TownKit.wall(c, "banner", 243, UPPER + 6.6, 238, Direction.EAST, 1);
		c.zone("in.town.westgate", 240, UPPER, 236, 243, UPPER + 5, 241, false);
		TownKit.mark(c, "gate.west", 244.5, UPPER, 238.5, -90);
	}

	/** The potter's lane: from the market's west end up behind the captain's house to the upper street. */
	private static void clayLane(Canvas c) {
		double[][] way = {{268, G, 259}, {259, G + 1, 260}, {252, G + 3.5, 260}, {245, G + 8.5, 259.5}, {240.5, G + 12, 255}, {240, UPPER, 248}, {240.5, UPPER, 243}};

		for (int i = 0; i + 1 < way.length; i++) {
			TownKit.open(c, (int) Math.min(way[i][0], way[i + 1][0]) - 1, (int) Math.ceil(Math.max(way[i][1], way[i + 1][1])) + 2, (int) Math.min(way[i][2], way[i + 1][2]) - 1, (int) Math.max(way[i][0], way[i + 1][0]) + 1,
					(int) Math.max(way[i][2], way[i + 1][2]) + 1);
		}

		Building.street(c, Street.HARBOUR, 3, 25, way);
		// A second passage through the foot of the gate's tower.
		c.fill(240, UPPER, 241, 241, UPPER + 2, 243, TownKit.AIR);
		c.fill(240, UPPER + 3, 241, 241, UPPER + 3, 243, OsmaraBlocks.QUAY.full());
	}

	/** The way to the north road, in two bends up the slope behind the medic's house. */
	private static void northRoad(Canvas c) {
		double[][] way = {{274.5, SQUARE, 228}, {274.5, SQUARE + 0.5, 219}, {273.5, G + 3, 215.5}, {264, G + 8, 213}, {262.5, G + 9, 210}, {266, G + 11, 206.5}, {275, G + 14, 204}, {279.5, G + 15, 200}, {280, G + 15, 195}};

		for (int i = 1; i + 1 < way.length; i++) {
			TownKit.open(c, (int) Math.min(way[i][0], way[i + 1][0]) - 2, (int) Math.ceil(Math.max(way[i][1], way[i + 1][1])) + 1, (int) Math.min(way[i][2], way[i + 1][2]) - 2, (int) Math.max(way[i][0], way[i + 1][0]) + 2,
					(int) Math.max(way[i][2], way[i + 1][2]) + 1);
		}

		Building.street(c, Street.HARBOUR, 3, 27, way);
		// The gate: a rib and a mast that lean together, a bell between them.
		c.prop("bone_rib", 277.2, G + 15, 200.6, -90, 4);
		c.prop("bone_rib", 283.0, G + 15, 200.4, 90, 1);
		Building.span(c, "span_flags", 277.4, G + 18.6, 200.6, 282.8, G + 18.4, 200.4, 3);
		Building.lamp(c, "lamp_crook", 277.4, G + 15, 202.6, -60, 5);
		c.prop("sign_post", 282.8, G + 15, 202.8, 200, 1);
		TownKit.mark(c, "gate.north", 280, G + 15, 202, 0);
	}
}
