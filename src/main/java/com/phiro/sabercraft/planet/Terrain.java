package com.phiro.sabercraft.planet;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

import static com.phiro.sabercraft.planet.Noise.clamp;
import static com.phiro.sabercraft.planet.Noise.lerp;
import static com.phiro.sabercraft.planet.Noise.smooth;

/**
 * Phase 34: the land of the planet, as a function of the place alone (map space: x east, z south,
 * 0 to {@link Osmara#SIZE}; it goes on beyond the edges for the eye). An old shelf in the west and
 * north, its cliffs once the shore; the dry sea floor in front of it with salt pans, dunes and
 * stacks; the Trench in the east; everything beyond the south and east edges sinks into the deep
 * fog.
 *
 * <p>The land is solid where the distance to the old shoreline (bent by noise in space, by
 * layers of harder and softer rock) says so, so the cliffs have ledges, overhangs and niches
 * instead of steps of a height map.
 */
public final class Terrain {
	/** The old shoreline: the shelf lies inside. */
	static final double[] SHELF = {
			-900, 560, -100, 512, 20, 505, 74, 492, 96, 470, 128, 462, 150, 436, 205, 404, 262, 396, 322, 384, 356, 350, 356, 312, 338, 290,
			326, 262, 326, 232, 340, 204, 352, 170, 372, 146, 408, 142, 446, 128, 452, 104, 420, 86, 398, 70, 404, 36, 440, 0, 470, -70, 480, -900,
			-900, -900};
	/** The ridge of the station in the north east. */
	static final double[] RIDGE = {
			610, -900, 598, -30, 584, 30, 592, 84, 622, 116, 664, 128, 706, 126, 742, 100, 780, 70, 900, 50, 1500, 40, 1500, -900};
	/** The Trench: its middle line (x, z, half width, floor). */
	static final double[] TRENCH = {
			604, 150, 9, 46, 622, 186, 15, 36, 640, 236, 20, 27, 668, 292, 23, 20, 690, 356, 30, 15, 680, 424, 24, 19, 700, 500, 22, 17, 742, 590, 26, 14, 800, 660, 40, 12};
	/** Rock stacks in the basin: x, z, radius at the foot, top. */
	static final double[] STACKS = {
			470, 230, 19, 112, 428, 206, 7, 79, 505, 262, 9, 85, 536, 214, 6, 77, 398, 250, 8, 82, 446, 296, 5, 71, 560, 286, 7, 74, 512, 176, 11, 92,
			476, 150, 7, 86, 548, 128, 10, 97, 386, 300, 6, 73, 410, 330, 9, 77, 366, 408, 8, 76, 300, 430, 6, 70, 226, 446, 7, 74, 180, 480, 9, 78,
			120, 520, 10, 80, 66, 540, 7, 74, 498, 330, 5, 66, 566, 340, 6, 68, 740, 170, 12, 96, 726, 250, 8, 78, 744, 330, 10, 72, 510, 470, 6, 66,
			560, 500, 8, 70, 720, 150, 6, 84, 90, 610, 8, 70, 260, 720, 9, 72, 470, 720, 7, 68};

	private final Noise shape = new Noise(7101);
	private final Noise detail = new Noise(7102);
	private final Noise rock = new Noise(7103);
	private final Noise paint = new Noise(7104);

	/** What is known of a column before asking for its cells. */
	public static final class Column {
		public int x;
		public int z;
		/** Distance to the shoreline (blocks; positive on the shelf) and to the ridge's edge. */
		public double shelf;
		public double ridge;
		/** The height of the shelf's or the ridge's top here, and of the sea floor. */
		public double top;
		public double floor;
		/** How far from the middle of the Trench (in half widths; above 1.6: not in it). */
		public double trench;
		public double trenchBottom;
		/** The nearest stack: how far inside it (blocks, positive inside at the foot), its top. */
		public double stack;
		public double stackTop;
		/** 0..1: how much this is salt pan, bone valley, deep edge, road. */
		public double salt;
		public double bone;
		public double deep;
		public double road;
		/** The surface: the highest solid cell (filled by {@link Terrain#column}). */
		public int surface;
	}

	/** Signed distance to a polygon (positive inside). */
	static double polygon(double[] p, double x, double z) {
		double best = Double.MAX_VALUE;
		boolean inside = false;
		int n = p.length / 2;

		for (int i = 0, j = n - 1; i < n; j = i++) {
			double ax = p[i * 2];
			double az = p[i * 2 + 1];
			double bx = p[j * 2];
			double bz = p[j * 2 + 1];
			double ex = bx - ax;
			double ez = bz - az;
			double wx = x - ax;
			double wz = z - az;
			double t = clamp((wx * ex + wz * ez) / (ex * ex + ez * ez), 0.0, 1.0);
			double dx = wx - ex * t;
			double dz = wz - ez * t;
			best = Math.min(best, dx * dx + dz * dz);

			if (az > z != bz > z && x < (bx - ax) * (z - az) / (bz - az) + ax) {
				inside = !inside;
			}
		}

		double d = Math.sqrt(best);
		return inside ? d : -d;
	}

	/** Distance to a line through points ({@code stride} numbers each: x, z, ...), with where it is nearest. */
	static double line(double[] p, int stride, double x, double z, double[] out) {
		double best = Double.MAX_VALUE;

		for (int i = 0; i + stride * 2 <= p.length; i += stride) {
			double ex = p[i + stride] - p[i];
			double ez = p[i + stride + 1] - p[i + 1];
			double wx = x - p[i];
			double wz = z - p[i + 1];
			double t = clamp((wx * ex + wz * ez) / (ex * ex + ez * ez), 0.0, 1.0);
			double dx = wx - ex * t;
			double dz = wz - ez * t;
			double d = dx * dx + dz * dz;

			if (d < best) {
				best = d;

				for (int k = 2; k < stride; k++) {
					out[k - 2] = lerp(t, p[i + k], p[i + stride + k]);
				}
			}
		}

		return Math.sqrt(best);
	}

	/** Ground levelled for places: x, z, radius of the flat part, width of the slope round it, height (0: the sea floor's level is kept). */
	static final double[] LEVELS = {
			// Keelhaven: lower town, upper town, House of Names; the Old Quay.
			282, 262, 46, 14, 85, 214, 232, 34, 16, 99, 196, 292, 20, 14, 104, 306, 348, 30, 12, 83,
			// The Customs Fort on its promontory, the Wind Farms, the ship graveyard.
			410, 112, 32, 10, 106, 118, 128, 44, 30, 108, 206, 158, 24, 18, 103,
			// Station Dusk on the ridge.
			668, 66, 46, 12, 140};
	/** Roads: polylines of x, z, height. */
	static final double[][] ROADS = {
			{214, 232, 99, 208, 200, 101, 206, 158, 103, 170, 140, 106, 118, 128, 108},
			{208, 200, 101, 260, 170, 101, 320, 150, 102, 372, 126, 104, 410, 112, 106},
			{214, 262, 98, 210, 320, 97, 190, 380, 95, 140, 420, 96},
			{118, 128, 108, 90, 200, 110, 100, 280, 106, 160, 320, 100, 210, 320, 97}};

	/** Fills in what is known of a column. */
	public void column(int x, int z, Column c) {
		c.x = x;
		c.z = z;
		double wx = x + this.shape.fbm(x, z, 46.0, 3) * 9.0;
		double wz = z + this.shape.fbm(x + 311.0, z - 97.0, 46.0, 3) * 9.0;
		c.shelf = polygon(SHELF, wx, wz);
		c.ridge = polygon(RIDGE, wx, wz);
		boolean onRidge = c.ridge > c.shelf;

		// --- The tops ---
		double hills = this.shape.fbm(x, z, 150.0, 4);
		double top = 97.0 + hills * 13.0 + this.shape.ridge(x, z, 120.0, 4) * 9.0;
		double west = smooth(90.0, -40.0, x + this.shape.fbm(x, z, 60.0, 2) * 18.0);
		double north = smooth(70.0, -50.0, z + this.shape.fbm(x + 50.0, z, 60.0, 2) * 16.0);
		double mountain = Math.max(west, north);
		top += mountain * (34.0 + this.shape.ridge(x, z, 80.0, 5) * 62.0);

		if (onRidge) {
			top = 128.0 + hills * 9.0 + this.shape.ridge(x, z, 70.0, 4) * 14.0 + smooth(50.0, -80.0, z) * 44.0;
		}

		// A gentle slope down towards the edge of the cliffs (rain wore them round).
		double edge = Math.max(c.shelf, c.ridge);
		top -= smooth(16.0, 0.0, edge) * 4.0;

		for (int i = 0; i < LEVELS.length; i += 5) {
			double d = Math.hypot(x - LEVELS[i], z - LEVELS[i + 1]);
			double t = smooth(LEVELS[i + 2] + LEVELS[i + 3], LEVELS[i + 2], d + this.detail.fbm(x, z, 20.0, 2) * 4.0);

			if (t > 0.0) {
				top = lerp(t, top, LEVELS[i + 4]);
			}
		}

		c.road = 0.0;

		if (edge > -4.0) {
			this.roads(x, z, c, top);
			top = c.top;
		}

		c.top = top + this.detail.fbm(x, z, 11.0, 2) * (1.0 - c.road) * 0.7;

		// --- The sea floor ---
		double off = Math.max(-c.shelf, 0.0);
		double off2 = Math.max(-c.ridge, 0.0);
		double shore = Math.min(off, off2);
		double floor = 60.0 - smooth(0.0, 130.0, shore) * 9.0;
		c.salt = smooth(140.0, 96.0, Math.hypot((x - 366.0) / 1.15, z - 566.0) + this.shape.fbm(x, z, 50.0, 3) * 26.0);
		c.salt = Math.max(c.salt, smooth(84.0, 50.0, Math.hypot(x - 170.0, z - 636.0) + this.shape.fbm(x, z, 40.0, 3) * 18.0));
		double dunes = this.shape.ridge(x * 0.7 + z * 0.35, z * 0.9 - x * 0.2, 44.0, 3);
		double lumps = this.shape.fbm(x, z, 90.0, 3) * 6.0 + dunes * 5.0 - 2.5;
		// Weathered reefs: low broken banks of stone.
		double reef = smooth(0.62, 0.80, this.shape.ridge(x + 500.0, z, 95.0, 3)) * (4.0 + this.detail.fbm(x, z, 14.0, 3) * 7.0);
		floor += (lumps + Math.max(0.0, reef)) * (1.0 - c.salt * 0.96);
		floor = lerp(c.salt, floor, 51.0 + this.detail.fbm(x, z, 30.0, 2) * 0.5);

		// Rib Valley: a bowl with a rim of hills.
		double bowl = Math.hypot(x - 604.0, (z - 648.0) * 1.15) + this.shape.fbm(x, z, 40.0, 3) * 12.0;
		c.bone = smooth(104.0, 84.0, bowl);
		floor += smooth(70.0, 96.0, bowl) * smooth(128.0, 100.0, bowl) * 13.0;
		floor = lerp(smooth(84.0, 60.0, bowl), floor, 43.0 + this.detail.fbm(x, z, 24.0, 3) * 1.6);

		// Screes at the foot of the cliffs.
		floor += smooth(15.0, 0.0, shore) * (6.0 + this.detail.fbm(x, z, 12.0, 3) * 5.0);

		// The Trench.
		double[] at = new double[2];
		double tx = x + this.shape.fbm(x, z + 700.0, 30.0, 3) * 9.0;
		double tz = z + this.shape.fbm(x + 700.0, z, 30.0, 3) * 9.0;
		double d = line(TRENCH, 4, tx, tz, at);
		c.trench = d / at[0];

		if (c.trench < 2.4) {
			// (The walls themselves are cut in space, see solid(); this is the bottom.)
			floor -= smooth(2.4, 1.3, c.trench) * 5.0;
			c.trenchBottom = at[1] + this.detail.fbm(x, z, 16.0, 3) * 3.0 + smooth(0.45, 1.0, c.trench) * 6.0;
		}

		c.deep = Math.max(smooth(730.0, 812.0, x + this.shape.fbm(x, z, 60.0, 2) * 14.0), smooth(728.0, 806.0, z + this.shape.fbm(x, z, 60.0, 2) * 14.0));
		floor -= c.deep * 34.0;
		c.floor = floor;
		// --- Stacks ---
		c.stack = -100.0;
		c.stackTop = 0.0;

		for (int i = 0; i < STACKS.length; i += 4) {
			double r = STACKS[i + 2];
			double dx = x - STACKS[i];
			double dz = z - STACKS[i + 1];

			if (Math.abs(dx) > r + 12.0 || Math.abs(dz) > r + 12.0) {
				continue;
			}

			double in = r - Math.hypot(dx, dz) + this.detail.fbm(x, z, 9.0, 2) * 3.0;

			if (in > c.stack) {
				c.stack = in;
				c.stackTop = STACKS[i + 3] + this.detail.fbm(x, z, 8.0, 2) * 2.5 - smooth(4.0, 0.0, in) * 3.0;
			}
		}

	}

	private void roads(int x, int z, Column c, double top) {
		double best = 7.0;
		double height = top;
		double wx = x + this.detail.fbm(x, z, 24.0, 2) * 4.0;
		double wz = z + this.detail.fbm(x + 90.0, z, 24.0, 2) * 4.0;

		for (double[] road : ROADS) {
			for (int i = 0; i + 5 < road.length; i += 3) {
				double ex = road[i + 3] - road[i];
				double ez = road[i + 4] - road[i + 1];
				double t = clamp(((wx - road[i]) * ex + (wz - road[i + 1]) * ez) / (ex * ex + ez * ez), 0.0, 1.0);
				double d = Math.hypot(wx - road[i] - ex * t, wz - road[i + 1] - ez * t);

				if (d < best) {
					best = d;
					height = lerp(t, road[i + 2], road[i + 5]);
				}
			}
		}

		double t = smooth(7.0, 2.4, best);
		c.top = lerp(t, top, height);
		c.road = smooth(2.6, 1.6, best);
	}

	/** Fills the blocks of a column from {@code y0} on (null: air) and finds its surface. */
	public void cells(Column c, BlockState[] out) {
		int x = c.x;
		int z = c.z;
		double trenchBottom = c.trenchBottom;
		int max = out.length;
		int highest = 0;
		boolean nearCliff = Math.abs(c.shelf) < 26.0 || Math.abs(c.ridge) < 26.0;
		boolean nearTrench = c.trench < 2.4;
		boolean nearStack = c.stack > -9.0;
		double limit = Math.max(c.floor, Math.max(c.shelf > -14.0 || c.ridge > -14.0 ? c.top : 0.0, nearStack ? c.stackTop : 0.0)) + 3.0;

		for (int y = 0; y < max; y++) {
			if (y > limit) {
				out[y] = null;
				continue;
			}

			boolean solid = y <= c.floor;
			double n = 0.0;

			if (nearCliff || nearTrench || nearStack) {
				// Layers: some stand out, some are worn back; and lumps in space.
				double layer = this.rock.at(x * 0.006 + 9.0, y * 0.23, z * 0.006) * 2.4 + this.rock.at(x * 0.012, y * 0.09 + 40.0, z * 0.012) * 2.6;
				n = layer + this.rock.at(x * 0.085, y * 0.11, z * 0.085) * 4.2 + this.rock.at(x * 0.21, y * 0.24, z * 0.21) * 1.3;
			}

			if (!solid && y <= c.top) {
				double lean = (y - 58.0) * 0.20;
				solid = c.shelf + n > lean || c.ridge + n > (y - 58.0) * 0.17;
			}

			if (!solid && nearStack && y <= c.stackTop) {
				solid = c.stack + n * 0.7 > (y - 56.0) * 0.055 && y > c.floor;
			}

			if (solid && nearTrench && y > trenchBottom) {
				// The Trench's walls: three terraces.
				double up = (y - trenchBottom) / Math.max(1.0, 56.0 - trenchBottom);
				double step = Math.floor(up * 3.2) / 3.2;
				double width = 0.86 + step * 0.52 + up * 0.18;
				solid = c.trench + n * 0.045 > width;
			}

			if (solid) {
				highest = y;
				out[y] = Blocks.STONE.defaultBlockState();
			} else {
				out[y] = null;
			}
		}

		c.surface = highest;
		this.dress(c, out, max, trenchBottom);
	}

	// --- What it is made of ------------------------------------------------------------------------

	private static final BlockState STONE = OsmaraBlocks.SHELFSTONE.state();
	private static final BlockState BAND = OsmaraBlocks.SHELFSTONE_BAND.state();
	private static final BlockState DARK = OsmaraBlocks.SHELFSTONE_DARK.state();
	private static final BlockState SALT = OsmaraBlocks.SALT.state();
	private static final BlockState SALT_CRACKED = OsmaraBlocks.SALT_CRACKED.state();
	private static final BlockState SALT_DIRTY = OsmaraBlocks.SALT_DIRTY.state();
	private static final BlockState SEAFLOOR = OsmaraBlocks.SEAFLOOR.state();
	private static final BlockState SHELLS = OsmaraBlocks.SHELL_GRIT.state();
	private static final BlockState BARNACLES = OsmaraBlocks.BARNACLE_STONE.state();
	private static final BlockState ABYSS = OsmaraBlocks.ABYSS_STONE.state();
	private static final BlockState ABYSS_VEIN = OsmaraBlocks.ABYSS_VEIN.state();
	private static final BlockState TURF = OsmaraBlocks.SALT_TURF.state();
	private static final BlockState EARTH = Blocks.PACKED_MUD.defaultBlockState();
	private static final BlockState ROAD = OsmaraBlocks.ROAD.state();
	private static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState();
	private static final BlockState CORE = Blocks.TUFF.defaultBlockState();

	/** The rock of a place: bands that rise and fall gently, darker towards the depth. */
	private BlockState rock(int x, int y, int z) {
		double h = y + this.paint.fbm(x, z, 90.0, 2) * 7.0 + this.paint.at(x * 0.07, z * 0.07) * 1.2;

		if (h < 47.0) {
			double v = this.paint.at(x * 0.09, y * 0.12, z * 0.09);
			return v > 0.44 ? ABYSS_VEIN : ABYSS;
		}

		int band = Math.floorMod((int) Math.floor(h), 23);

		if (band == 3 || band == 4 || band == 15) {
			return BAND;
		}

		if (band == 9 || band >= 18 && band <= 20) {
			return DARK;
		}

		// Up to the old waterline the rock is grown over with barnacles.
		if (h < 80.0 && this.paint.at(x * 0.13, y * 0.17, z * 0.13) > 0.30) {
			return BARNACLES;
		}

		return STONE;
	}

	private void dress(Column c, BlockState[] out, int max, double trenchBottom) {
		int x = c.x;
		int z = c.z;
		int depth = 0;
		double patch = this.paint.fbm(x, z, 26.0, 3);
		boolean buried = Math.abs(c.shelf) > 24.0 && Math.abs(c.ridge) > 24.0 && c.trench > 2.6 && c.stack < -9.0;

		for (int y = max - 1; y >= 0; y--) {
			if (out[y] == null) {
				depth = 0;
				continue;
			}

			depth++;

			// Deep inside nobody ever sees it.
			if (y < 4 || depth > 9 && buried) {
				out[y] = CORE;
				continue;
			}

			boolean land = y > c.floor + 0.5 || c.shelf > 2.0 || c.ridge > 2.0;
			boolean open = depth <= 3;

			if (land && y > 74) {
				// The shelf: turf over earth, bare rock where it is steep (a ledge) or worn.
				boolean ledge = y < c.top - 3.5;

				if (c.road > 0.5 && depth == 1 && !ledge) {
					out[y] = patch > 0.25 ? GRAVEL : ROAD;
				} else if (open && !ledge && patch > -0.42) {
					out[y] = depth == 1 ? patch > 0.40 ? EARTH : TURF : EARTH;
				} else if (depth == 1 && ledge && patch > 0.12) {
					out[y] = TURF;
				} else {
					out[y] = this.rock(x, y, z);
				}

				continue;
			}

			if (c.trench < 1.7 && y < 46) {
				double v = this.paint.at(x * 0.11, y * 0.11, z * 0.11);
				out[y] = depth == 1 && y < trenchBottom + 2.5 && v > -0.1 ? SEAFLOOR : v > 0.46 ? ABYSS_VEIN : ABYSS;
				continue;
			}

			if (land || c.stack > 0.0 && y > c.floor) {
				out[y] = depth == 1 && patch > 0.3 && y < 72 ? SHELLS : this.rock(x, y, z);
				continue;
			}

			// The sea floor.
			if (depth > 4) {
				out[y] = this.rock(x, y, z);
			} else if (c.salt > 0.55) {
				out[y] = depth > 1 ? SALT_DIRTY : polygonEdge(x, z) < 0.7 ? SALT_CRACKED : SALT;
			} else if (c.bone > 0.5) {
				out[y] = patch > 0.22 ? SHELLS : patch < -0.34 ? SALT_DIRTY : SEAFLOOR;
			} else if (c.salt > 0.1 || patch > 0.34) {
				out[y] = this.paint.at(x * 0.2, z * 0.2) > 0.1 ? SALT : SALT_DIRTY;
			} else {
				out[y] = patch < -0.30 ? SHELLS : SEAFLOOR;
			}
		}

		// The ridges of the salt's great cracked tiles.
		int s = c.surface;

		if (c.salt > 0.62 && s + 1 < max && s <= c.floor + 1.0) {
			double e = polygonEdge(x, z);

			if (e < 0.75) {
				out[s + 1] = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, e < 0.38 ? 2 : 1);
			}
		}
	}

	/** How far (blocks) from the nearest edge of the salt's tiles (cells about 9 blocks wide). */
	static double polygonEdge(int x, int z) {
		double s = 9.0;
		int cx = (int) Math.floor(x / s);
		int cz = (int) Math.floor(z / s);
		double first = 1.0E9;
		double second = 1.0E9;

		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				double px = (cx + i + 0.15 + 0.7 * Noise.hash(cx + i, 0, cz + j, 71)) * s;
				double pz = (cz + j + 0.15 + 0.7 * Noise.hash(cx + i, 0, cz + j, 72)) * s;
				double d = Math.hypot(x + 0.5 - px, z + 0.5 - pz);

				if (d < first) {
					second = first;
					first = d;
				} else if (d < second) {
					second = d;
				}
			}
		}

		return (second - first) * 0.5;
	}
}
