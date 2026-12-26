package com.phiro.sabercraft.planet.area.highlands;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Street;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.upper.At;
import com.phiro.sabercraft.planet.area.upper.Bits;
import com.phiro.sabercraft.planet.area.upper.Land;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

/**
 * Phase 34: the ship cemetery: from an old tree on a mound the bows of ships run out in rings, as a fleet that leaves one
 * harbour together; in the west a wall of sea glass that the evening sun shines through. Feet 103, the mound 105.
 */
final class Cemetery {
	private static final int Y = 103;
	/** The tree the rings are drawn around. */
	private static final double TX = 200.5;
	private static final double TZ = 158.5;
	private static final Paint STONE = Canvas.worn(301, 0.2F, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE, Blocks.END_STONE);

	private Cemetery() {
	}

	static void build(Canvas c) {
		land(c);
		paths(c);
		glassWall(c);
		gate(c);
		hut(c);
		graves(c);
		nameless(c);
		tree(c);
		around(c);
		c.zone("area.cemetery", 183, 98, 136, 231, 124, 182, false);
	}

	/** How far outside the enclosure's ring a place lies. */
	private static double outside(double x, double z) {
		return (Math.hypot((x - 206.5) / 21.5, (z - 158.5) / 19.0) - 1.0) * 19.0;
	}

	private static void land(Canvas c) {
		Land land = new Land(c, 172, 126, 238, 192);
		land.slope(Cemetery::outside, (x, z) -> {
			double r = Math.hypot(x - TX, z - TZ);
			// The mound, then a slow fall to the sea's side.
			double mound = 2.2 / (1.0 + Math.pow(r / 5.2, 4));
			return Y + mound - 0.055 * Math.max(0.0, x - 212.0);
		}, 6, Turf.MEADOW);
		// The road goes round it in the west.
		land.path(4, 4, null, new double[] {206.5, 102.2, 186}, new double[] {192, 102.8, 181}, new double[] {183, 103.4, 170}, new double[] {180.5, 103.8, 154}, new double[] {177.5, 104.6, 145});
		land.lay();
	}

	private static void paths(Canvas c) {
		Building.street(c, Street.TRACK, 3, 61, new double[] {208, 101, 200}, new double[] {207, 102, 190}, new double[] {206.5, 102, 186}, new double[] {192, 103, 181}, new double[] {183, 103.5, 170}, new double[] {180.5, 104, 154}, new double[] {177.5, 105, 146},
				new double[] {170, 107, 140});
		Building.street(c, Street.UPPER, 2, 62, new double[] {206.5, 102, 186}, new double[] {206.5, 103, 180}, new double[] {206.5, 103, 175});
		// Trodden grass, not a street: only a few stones.
		double[][][] ways = {{{206.5, 176}, {205.5, 170}, {203.0, 164}, {201.5, 161}}, {{203, 158.5}, {212, 158.5}, {221, 158.5}, {226, 158.5}}, {{198, 157}, {195.5, 151}, {195, 146}}, {{206, 171}, {213, 172}, {218, 168.5}}};

		for (double[][] way : ways) {
			for (int i = 0; i + 1 < way.length; i++) {
				double dx = way[i + 1][0] - way[i][0];
				double dz = way[i + 1][1] - way[i][1];
				int n = (int) Math.ceil(Math.hypot(dx, dz) * 2);

				for (int k = 0; k <= n; k++) {
					int x = (int) Math.floor(way[i][0] + dx * k / n + 0.7 * (Noise.hash(k, i, 1, 303) - 0.5));
					int z = (int) Math.floor(way[i][1] + dz * k / n + 0.7 * (Noise.hash(k, i, 2, 303) - 0.5));
					int y = c.top(x, z);

					while (y > 90 && c.open(x, y, z)) {
						y--;
					}

					float r = Noise.hash(x, z, 3, 303);
					c.set(x, y, z, Canvas.state(r < 0.35 ? OsmaraBlocks.SHELFSTONE_BAND : r < 0.75 ? OsmaraBlocks.SHELL_GRIT : OsmaraBlocks.SHELFSTONE));
				}
			}
		}
	}

	/** Five windows of sea glass in a low wall; whoever stands at the tree in the evening sees the sun in them. */
	private static void glassWall(Canvas c) {
		int x = 187;

		for (int z = 150; z <= 165; z++) {
			int foot = c.top(x, z);
			boolean pier = Math.floorMod(z - 150, 3) == 0 ;
			c.fill(x, foot - 1, z, x, Y, z, STONE);
			int top = 3 + (int) Math.round(1.6 * Math.sin(Math.PI * (z - 150 + 0.5) / 16.0));

			if (pier) {
				c.fill(x, Y + 1, z, x, Y + top, z, STONE);
				c.set(x, Y + top + 1, z, OsmaraBlocks.MASONRY.slab());
			} else {
				c.clear(x, Y + 1, z, x, Y + top, z);
				c.set(x, Y + 3, z, OsmaraBlocks.MASONRY.full());

				if (top >= 4) {
					c.fill(x, Y + 4, z, x, Y + top, z, STONE);
				}

				c.set(x, Y + top + 1, z, OsmaraBlocks.MASONRY.slab());
			}
		}

		for (int i = 0; i < 5; i++) {
			c.prop("glass_panel", x + 0.5, Y + 1, 152.0 + i * 3.0, 90, i);
			c.solid(new net.minecraft.world.phys.AABB(x + 0.4, Y + 1, 151.0 + i * 3.0, x + 0.6, Y + 3, 153.0 + i * 3.0));
		}

		// At its foot what people lay down who have no grave to go to.
		for (int i = 0; i < 6; i++) {
			double z = 151.0 + i * 3.0 - 0.3;
			c.prop(i % 3 == 1 ? "candles" : i % 3 == 0 ? "grave_flowers" : "candles", x + 1.5, Land.ground(c, x + 1.5, z), z, i * 47, i + 3);
		}
	}

	/** Two old ribs lean to each other over the way in, bells between them. */
	private static void gate(Canvas c) {
		BlockState up = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();
		int z = 177;

		for (int side = -1; side <= 1; side += 2) {
			int[] in = {3, 3, 3, 3, 2, 2, 1};

			for (int h = 0; h < in.length; h++) {
				int x = 206 + side * in[h];
				c.set(x, Y + h, z, up);

				if (h > 0 && in[h] < in[h - 1]) {
					c.set(x + side, Y + h, z, OsmaraBlocks.DRIFTWOOD.stairs(side > 0 ? Direction.WEST : Direction.EAST));
				}
			}

			c.set(206 + side * 2, Y + 3, z, OsmaraBlocks.DRIFTWOOD.stairs(side > 0 ? Direction.EAST : Direction.WEST).setValue(BlockStateProperties.HALF, Half.TOP));
			c.set(206 + side, Y + 5, z, OsmaraBlocks.DRIFTWOOD.stairs(side > 0 ? Direction.EAST : Direction.WEST).setValue(BlockStateProperties.HALF, Half.TOP));

			for (int h = 0; h < 2; h++) {
				c.fill(206 + side * 4, Y - 1, z + h - 1, 206 + side * 4, Y + 1 - h, z + h - 1, STONE);
			}

			c.set(206 + side * 4, Y + 2, z - 1, OsmaraBlocks.MASONRY.slab());
			c.down(206 + side * 3, Y - 1, z, STONE);
			Bits.glow(c, "grave_lamp", 206.5 + side * 4, Y + 1, z + 0.5, 0, side + 1, 12);
		}

		c.set(206, Y + 6, z, Building.axis(up, Direction.Axis.X));
		c.set(206, Y + 7, z, OsmaraBlocks.DRIFTWOOD.slab());
		c.prop("ribbons", 206.5, Y + 6, 177.5, 0, 2);
		c.prop("names_board", 206.5, Y + 5.0, 178.55, 0, 4);
		c.mark("cemetery.gate", 206.5, Land.ground(c, 206.5, 180.0), 180.0, 180);
		c.mark("travel.cemetery", 204.6, Land.ground(c, 204.6, 182.6), 182.6, 180);
	}

	/** The keeper's place by the north wall: stone up to the hip, a boat over it, a stove, a spade, a book of rows. */
	private static void hut(Canvas c) {
		int x0 = 208;
		int x1 = 213;
		int z0 = 141;
		int z1 = 145;
		int y = Y;
		Land land = new Land(c, 202, 136, 219, 151);
		land.flat(Land.rect(x0 - 1, z0 - 1, x1 + 1, z1 + 2), y, 3, null);
		land.lay();
		Style s = Style.stone(OsmaraBlocks.ROOF_SEA, 311).wall(STONE).floor((x, yy, z) -> Canvas.state(OsmaraBlocks.DRIFTWOOD)).wood(OsmaraBlocks.DRIFTWOOD);
		int top = Building.shell(c, x0, y, z0, x1, z1, s, 3);
		c.clear(x0 + 1, top - 1, z0 + 1, x1 - 1, top - 1, z1 - 1);
		Building.hullRoof(c, x0, top, z0, x1, z1, Direction.Axis.X, 2, 3, Canvas.worn(312, 0.15F, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD), OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.DRIFTWOOD.full());
		Building.door(c, Building.Door.PLAIN, 210, y, z1, Direction.SOUTH, s, 0);
		Building.window(c, Building.Window.SMALL, 212, y + 1, z1, Direction.SOUTH, s, 1);
		Building.window(c, Building.Window.SMALL, x0, y + 1, 143, Direction.WEST, s, 1);
		At a = new At(c, x0 + 1, y, z0 + 1);
		a.l("stove_iron", 0.6, 0, 0.6, 0, 0).p("table_side", 3.4, 0, 0.6, 0, 1).l("lamp_table", 3.6, 0.62, 0.5, 0, 1).p("chair_arm", 3.0, 0, 1.6, 200, 1).p("tool_rack", 1.8, 1.0, 0.5, 0, 6).p("ribbons", 2.4, 2, 1.5, 0, 1).p("grave_flowers", 0.6, 0, 2.5, 0, 1).p("books_stack", 3.2, 0.62, 0.7, 20, 2);
		a.mark("cemetery.hut", 1.8, 0, 1.9, 0);
		c.prop("bench_wood", 206.9, Land.ground(c, 206.9, 145.2), 144.6, 90, 0);
		c.prop("barrel_open", 214.8, Land.ground(c, 214.8, 145.6), 145.6, 0, 1);
		c.prop("handcart", 215.4, Land.ground(c, 215.4, 143.4), 143.0, 190, 0);
		c.prop("wash_tub", 208.6, y, 146.8, 0, 3);
		Building.lamp(c, "lamp_wall", 211.6, y + 1.7, 146.5, 0, 2);
		c.zone("in.cemetery.hut", x0, y - 0.5, z0, x1 + 1, y + 4, z1 + 1, true);
	}

	/** Every bow another ship. They look away from the tree. */
	private static void graves(Canvas c) {
		int n = 0;

		for (int ring = 0; ring < 5; ring++) {
			double r = 7.6 + ring * 3.7;
			double step = 2.75 / r;
			int many = (int) Math.floor(Math.toRadians(ring < 2 ? 118 : 128) / step / 2);

			for (int i = -many; i <= many; i++) {
				double a = i * step + (ring % 2 == 0 ? 0.0 : step / 2) + 0.05 * (Noise.hash(ring, i, 1, 304) - 0.5);
				double rr = r + 0.5 * (Noise.hash(ring, i, 2, 304) - 0.5);
				double x = TX + Math.cos(a) * rr * 1.04;
				double z = TZ + Math.sin(a) * rr * 0.94;

				// Room for the ways, the hut, the wall; and here and there a place that is still free.
				if (outside(x, z) > -1.6 || Math.abs(z - 158.5) < 1.7 || x > 204.0 && x < 217 && z < 149 || Math.abs(x - 206.0) < 2.2 && z > 165 || Noise.hash(ring, i, 3, 304) < 0.07) {
					continue;
				}

				float yaw = (float) (Math.toDegrees(a) - 90.0 + 9.0 * (Noise.hash(ring, i, 4, 304) - 0.5));
				double y = Land.ground(c, x, z);
				int kind = new int[] {0, 1, 3, 0, 6, 2, 0, 4, 1, 3, 7, 0, 6, 1}[n % 14];
				c.prop("grave_bow", x, y, z, yaw, kind + 8 * (n * 5 % 23));
				float what = Noise.hash(ring, i, 5, 304);
				double fx = x + Math.cos(a + 0.5) * 0.95;
				double fz = z + Math.sin(a + 0.5) * 0.95;

				if (what < 0.26) {
					Bits.glow(c, "grave_lamp", fx, Land.ground(c, fx, fz), fz, yaw, n, 10);
				} else if (what < 0.38) {
					c.prop("grave_flowers", fx, Land.ground(c, fx, fz), fz, yaw + 40, 2 + 3 * (n % 4));
				} else if (what < 0.44) {
					c.prop("grave_flowers", fx, Land.ground(c, fx, fz), fz, yaw - 60, 1 + 3 * (n % 4));
				} else if (what < 0.56) {
					c.prop("tuft_flower", fx, Land.ground(c, fx, fz), fz, 0, n);
				} else if (what < 0.62) {
					c.prop("shells", fx, Land.ground(c, fx, fz), fz, 0, n);
				}

				n++;
			}
		}
	}

	/** Away from the others, where the wall of glass ends: a small one without a name. The flowers are of today. */
	private static void nameless(Canvas c) {
		double x = 193.6;
		double z = 146.6;
		double y = Land.ground(c, x, z);
		c.prop("grave_bow", x, y, z, -58, 5 + 8 * 3);
		c.prop("grave_flowers", x + 0.95, Land.ground(c, x + 0.95, z + 0.8), z + 0.8, 20, 0);
		c.prop("grave_mound", x + 1.12, Land.ground(c, x + 1.12, z + 0.7), z + 0.7, -58, 0);
		// (Full, and never lit; until somebody does.)
		c.prop("grave_lamp", x + 0.1, Land.ground(c, x + 0.1, z + 1.2), z + 1.2, -40, 99);
		c.overlay("grave.lamp", () -> Bits.glow(c, "grave_lamp", x + 0.1, Land.ground(c, x + 0.1, z + 1.2), z + 1.2, -40, 1, 11));
		c.prop("tree_wind", x - 2.2, Land.ground(c, x - 2.2, z - 1.2), z - 1.2, 0, 40);
		c.prop("tuft_flower", x - 0.8, Land.ground(c, x - 0.8, z + 0.9), z + 0.9, 0, 3);
		c.prop("tuft_flower", x + 0.2, Land.ground(c, x + 0.2, z - 1.0), z - 1.0, 0, 9);
		c.prop("stool", x + 1.9, Land.ground(c, x + 1.9, z + 1.7), z + 1.7, 0, 1);
		c.mark("cemetery.grave", x + 1.7, Land.ground(c, x + 1.7, z + 0.9), z + 0.9, 118);
	}

	private static void tree(Canvas c) {
		double y = Land.ground(c, TX - 0.5, TZ);
		c.prop("tree_old", TX - 0.5, y, TZ, 0, 0);
		Building.light(c, 203.5, y + 3, 158.5, 11);
		Building.light(c, 201.5, y + 3, 159.5, 9);
		double by = Land.ground(c, 202.6, 160.6);
		c.prop("bench_wood", 202.6, by, 160.6, -90, 3);
		c.mark("cemetery.bench.seat", 202.6, by, 160.6, -90);
		c.mark("cemetery.tree", 203.6, Land.ground(c, 203.6, 157.4), 157.4, 70);
		c.mark("cemetery.oda", 204.2, Land.ground(c, 204.2, 160.4), 160.4, -90);
		c.prop("candles", 201.2, Land.ground(c, 201.2, 157.0), 157.0, 0, 2);
		c.prop("tuft_flower", 199.0, Land.ground(c, 199.0, 160.0), 160.0, 0, 5);
		c.prop("tuft", 198.6, Land.ground(c, 198.6, 157.2), 157.2, 0, 6);
	}

	/** The wall round it, the place at its seaward end, grass that nobody mows. */
	private static void around(Canvas c) {
		int n = 40;
		double[] last = null;

		for (int i = 0; i <= n; i++) {
			double a = Math.PI * 2 * i / n;
			double[] p = {206.5 + Math.cos(a) * 21.0, 158.5 + Math.sin(a) * 18.5};

			if (last != null) {
				double mx = (p[0] + last[0]) / 2;
				double mz = (p[1] + last[1]) / 2;
				boolean open = mz > 174 && Math.abs(mx - 206.5) < 5.4 || mx < 190.5 && mz > 149 && mz < 166 || mx > 224 && Math.abs(mz - 158.5) < 2.4;

				if (!open) {
					Turf.wall(c, i % 9 == 0 ? 1 : 0, last, p);
				}
			}

			last = p;
		}

		// The end of the middle way: a seat over the bay, an anchor.
		double y = Land.ground(c, 229.5, 158.5);
		c.prop("bench_stone", 226.4, Land.ground(c, 226.4, 161.8), 161.8, -90, 0);
		c.mark("cemetery.sea.seat", 226.4, Land.ground(c, 226.4, 161.8), 161.8, -90);
		c.prop("anchor_great", 229.6, y, 158.5, 90, 1);
		c.mark("view.cemetery", 225.6, Land.ground(c, 225.6, 157.6), 157.6, -90);

		for (int x = 186; x <= 227; x++) {
			for (int z = 140; z <= 177; z++) {
				float r = Noise.hash(x, z, 1, 305);

				if (outside(x + 0.5, z + 0.5) > -1.0 || r > 0.085 || Math.abs(z - 158) < 2 && x > 200 || x >= 206 && x <= 217 && z < 149) {
					continue;
				}

				c.prop(r < 0.03 ? "tuft_flower" : r < 0.07 ? "tuft" : "salt_plant", x + 0.5, Land.ground(c, x + 0.5, z + 0.5), z + 0.5, 360 * r * 11, x * 7 + z);
			}
		}

		c.prop("tree_wind", 219.6, Land.ground(c, 219.6, 146.6), 146.6, 0, 51);
		c.prop("tree_wind", 215.4, Land.ground(c, 215.4, 173.0), 173.0, 0, 57);
		c.prop("tamarisk", 196.4, Land.ground(c, 196.4, 172.6), 172.6, 0, 3);
		c.prop("bench_wood", 218.6, Land.ground(c, 218.6, 169.8), 169.8, 160, 2);
		c.mark("cemetery.idle.1", 212.4, Land.ground(c, 212.4, 165.6), 165.6, -30);
		c.mark("cemetery.idle.2", 217.0, Land.ground(c, 217.0, 152.0), 152.0, 220);
		c.mark("cemetery.wall", 189.6, Land.ground(c, 189.6, 158.5), 158.5, 90);
	}
}
