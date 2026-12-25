package com.phiro.sabercraft.planet.area.fort;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraBlocks.Family;

/**
 * Phase 34: how the Empire builds on Osmara, for its two places (the Customs Fort, Station Dusk): materials, walls seen
 * as a {@link Face}, casings of concrete over old masonry, ceilings with their lamps, curved stairs.
 */
public final class Works {
	private static final Noise NOISE = new Noise(4711);

	private Works() {
	}

	// --- Materials -----------------------------------------------------------------------------------

	/** Poured concrete, stained where water runs. */
	public static Paint concrete(int seed) {
		return (x, y, z) -> {
			double run = NOISE.at(x * 0.7 + seed, y * 0.13, z * 0.7);
			float r = Noise.hash(x, y, z, seed);
			return (run > 0.32 || r < 0.07F ? OsmaraBlocks.FORT_CONCRETE_STAINED : OsmaraBlocks.FORT_CONCRETE).state();
		};
	}

	/** The old customs' masonry: courses of brick, single great stones, patches of smooth ashlar, dark quay stone at its foot. */
	public static Paint old(int seed, int foot) {
		return (x, y, z) -> {
			float r = Noise.hash(x, y, z, seed);
			double patch = NOISE.at(x * 0.17 + seed, y * 0.21, z * 0.17);

			if (y <= foot + (Noise.hash(x, 3, z, seed) < 0.4F ? 1 : 0)) {
				return r < 0.6F ? OsmaraBlocks.QUAY_BLOCK.state() : r < 0.85F ? OsmaraBlocks.QUAY.full() : OsmaraBlocks.BARNACLE_STONE.state();
			}

			if (patch > 0.34) {
				return r < 0.75F ? Blocks.END_STONE.defaultBlockState() : OsmaraBlocks.SHELFSTONE.state();
			}

			return r < 0.09F ? OsmaraBlocks.SHELFSTONE.state() : r < 0.13F ? OsmaraBlocks.SHELFSTONE_DARK.state() : OsmaraBlocks.MASONRY.full();
		};
	}

	/** Steel panels, light or dark. */
	public static Paint panels(int seed, boolean dark) {
		return dark ? Canvas.worn(seed, 0.06F, OsmaraBlocks.IMP_PANEL_DARK, OsmaraBlocks.IMP_PANEL) : Canvas.worn(seed, 0.12F, OsmaraBlocks.IMP_PANEL, OsmaraBlocks.IMP_PANEL_DARK, OsmaraBlocks.FORT_CONCRETE);
	}

	/** The natural rock of the promontory. */
	public static Paint rock(int seed) {
		return (x, y, z) -> {
			double band = NOISE.at(x * 0.03 + 9.0, y * 0.31, z * 0.03 + seed);
			float r = Noise.hash(x, y, z, seed);
			return (band > 0.3 ? OsmaraBlocks.SHELFSTONE_BAND : band < -0.36 || r < 0.05F ? OsmaraBlocks.SHELFSTONE_DARK : OsmaraBlocks.SHELFSTONE).state();
		};
	}

	/** Which way a noise leans at a place, -1..1. */
	public static double noise(double x, double y, double z) {
		return NOISE.at(x, y, z);
	}

	// --- Walls ---------------------------------------------------------------------------------------

	/**
	 * A wall as one looks at it: cells counted along it ({@code i}), up ({@code y}) and out of it ({@code d}: 0 is the wall itself, 1 the
	 * cell before it, -1 behind it). {@code x, z} is the wall's cell at i = 0.
	 */
	public record Face(Canvas c, int x, int z, Direction along, Direction out) {
		public int x(int i, int d) {
			return this.x + this.along.getStepX() * i + this.out.getStepX() * d;
		}

		public int z(int i, int d) {
			return this.z + this.along.getStepZ() * i + this.out.getStepZ() * d;
		}

		public void set(int i, int y, int d, Object material) {
			this.c.set(this.x(i, d), y, this.z(i, d), Canvas.state(material));
		}

		public void air(int i, int y, int d) {
			this.c.air(this.x(i, d), y, this.z(i, d));
		}

		public BlockState get(int i, int y, int d) {
			return this.c.get(this.x(i, d), y, this.z(i, d));
		}

		public boolean open(int i, int y, int d) {
			return this.c.open(this.x(i, d), y, this.z(i, d));
		}

		public void fill(int i0, int y0, int d0, int i1, int y1, int d1, Paint paint) {
			this.c.fill(this.x(i0, d0), y0, this.z(i0, d0), this.x(i1, d1), y1, this.z(i1, d1), paint);
		}

		public void fill(int i0, int y0, int d0, int i1, int y1, int d1, Object material) {
			this.c.fill(this.x(i0, d0), y0, this.z(i0, d0), this.x(i1, d1), y1, this.z(i1, d1), material);
		}

		/** Stairs before the wall whose high side leans on it ({@code down}: hanging, for cornices). */
		public void stair(int i, int y, int d, Family family, boolean down) {
			this.set(i, y, d, family.stairs(this.out.getOpposite(), down));
		}

		/** A prop that hangs on the wall (or stands with its back to it), {@code i} may lie between two cells. */
		public void prop(String id, double i, double y, int variant) {
			this.prop(id, i, y, 1.0, variant);
		}

		public void prop(String id, double i, double y, double d, int variant) {
			this.c.prop(id, this.px(i, d), y, this.pz(i, d), Building.yaw(this.out), variant);
		}

		public void lamp(String id, double i, double y, int variant) {
			Building.lamp(this.c, id, this.px(i, 1.0), y, this.pz(i, 1.0), Building.yaw(this.out), variant);
		}

		public double px(double i, double d) {
			return this.x + 0.5 + this.along.getStepX() * i + this.out.getStepX() * d;
		}

		public double pz(double i, double d) {
			return this.z + 0.5 + this.along.getStepZ() * i + this.out.getStepZ() * d;
		}

		/**
		 * A casing of concrete before the wall (at d = 1), {@code gone} of it broken off again (0..1): there the old wall shows. Broken
		 * edges carry half stones.
		 */
		public void casing(int i0, int y0, int i1, int y1, int seed, double gone) {
			Paint paint = concrete(seed);

			for (int i = i0; i <= i1; i++) {
				for (int y = y0; y <= y1; y++) {
					if (this.cased(i, y, seed, gone)) {
						this.set(i, y, 1, paint.at(this.x(i, 1), y, this.z(i, 1)));
					} else if (y > y0 && this.cased(i, y - 1, seed, gone) && this.c.random(i, y, 5, seed) < 0.6F) {
						this.set(i, y, 1, OsmaraBlocks.FORT.slab());
					}
				}
			}
		}

		public boolean cased(int i, int y, int seed, double gone) {
			return gone <= 0.0 || 0.5 + 0.5 * NOISE.at(this.x(i, 0) * 0.15 + seed * 7.3, y * 0.19, this.z(i, 0) * 0.15) * 1.5 + this.c.random(i, y, 9, seed) * 0.08 > gone;
		}

		/** An upright rib of concrete: {@code deep} cells out of the wall, sloping in at its top, wider at its foot. */
		public void rib(int i, int y0, int y1, int deep, int seed) {
			Paint paint = concrete(seed);

			for (int d = 1; d <= deep; d++) {
				this.fill(i, y0, d, i, y1 - d, d, paint);
				this.stair(i, y1 - d + 1, d, OsmaraBlocks.FORT, false);
			}

			this.stair(i, y0, deep + 1, OsmaraBlocks.FORT, false);
		}

		/** A line of light in a dark band. */
		public void strip(int i0, int i1, int y, int d) {
			this.fill(i0, y, d, i1, y, d, OsmaraBlocks.IMP_STRIP);
		}

		/** A slit to look and shoot through, framed in steel; {@code thick}: how deep the wall is behind it. */
		public void slit(int i0, int i1, int y, int thick) {
			for (int i = i0; i <= i1; i++) {
				for (int d = 0; d > -thick; d--) {
					this.air(i, y, d);
				}

				this.set(i, y - 1, 0, OsmaraBlocks.IMP_PANEL_DARK);
				this.set(i, y + 1, 0, OsmaraBlocks.IMP_PANEL_DARK);
			}
		}

		/** A doorway through a wall: a frame of dark steel with a lamp over it. */
		public void doorway(int i0, int i1, int y, int height, int thick) {
			this.fill(i0 - 1, y, 0, i0 - 1, y + height, 0, OsmaraBlocks.IMP_PANEL_DARK);
			this.fill(i1 + 1, y, 0, i1 + 1, y + height, 0, OsmaraBlocks.IMP_PANEL_DARK);
			this.fill(i0, y + height, 0, i1, y + height, 0, OsmaraBlocks.IMP_STRIP);
			this.fill(i0, y, 0, i1, y + height - 1, -(thick - 1), Blocks.AIR);
		}
	}

	// --- Rooms ---------------------------------------------------------------------------------------

	/** A room to furnish: its cells x0..x1, z0..z1, the feet's height {@code y}. {@code n, s, w, e} put a prop with its back to that wall, {@code up} over the floor. */
	public record Room(Canvas c, int x0, int y, int z0, int x1, int z1) {
		public Room n(String id, double x, double up, int variant) {
			return this.in(id, x, up, this.z0 + 0.5, 0, variant);
		}

		public Room s(String id, double x, double up, int variant) {
			return this.in(id, x, up, this.z1 + 0.5, 180, variant);
		}

		public Room w(String id, double z, double up, int variant) {
			return this.in(id, this.x0 + 0.5, up, z, -90, variant);
		}

		public Room e(String id, double z, double up, int variant) {
			return this.in(id, this.x1 + 0.5, up, z, 90, variant);
		}

		public Room in(String id, double x, double up, double z, double yaw, int variant) {
			this.c.prop(id, x, this.y + up, z, (float) yaw, variant);
			return this;
		}

		/** A lamp (a prop that {@link Building#lamp} knows). */
		public Room lamp(String id, double x, double up, double z, double yaw, int variant) {
			Building.lamp(this.c, id, x, this.y + up, z, (float) yaw, variant);
			return this;
		}

		public Room light(int x, int up, int z, int level) {
			Works.light(this.c, x, this.y + up, z, level);
			return this;
		}

		/** Light tubes on the walls, and what they shine. */
		public Room tubeN(double x, int up, int level) {
			return this.n("fort_tube", x, up, 0).light((int) x, up, this.z0, level);
		}

		public Room tubeS(double x, int up, int level) {
			return this.s("fort_tube", x, up, 0).light((int) x, up, this.z1, level);
		}

		public Room tubeW(double z, int up, int level) {
			return this.w("fort_tube", z, up, 0).light(this.x0, up, (int) z, level);
		}

		public Room tubeE(double z, int up, int level) {
			return this.e("fort_tube", z, up, 0).light(this.x1, up, (int) z, level);
		}
	}

	/** An empty room: floor under {@code y}, its cells free up to {@code top}, a ceiling over it. The walls stay as they are. */
	public static void hollow(Canvas c, int x0, int y, int z0, int x1, int top, int z1, Paint floor, Paint ceiling) {
		c.fill(x0, y - 1, z0, x1, y - 1, z1, floor);
		c.clear(x0, y, z0, x1, top, z1);

		if (ceiling != null) {
			c.fill(x0, top + 1, z0, x1, top + 1, z1, ceiling);
		}
	}

	/** A lining on the inside of a room's walls (the cells x0..x1, z0..z1 are the room): a foot, a field, a band at the top. Openings stay open. */
	public static void lining(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, Paint foot, Paint field, Paint band) {
		c.walls(x0 - 1, y0, z0 - 1, x1 + 1, y1, z1 + 1, (x, y, z) -> c.open(x, y, z) ? null : y == y0 ? foot.at(x, y, z) : y == y1 ? band.at(x, y, z) : field.at(x, y, z));
	}

	/**
	 * Beams of concrete under a ceiling and lamps in the coffers between them: {@code y} is the ceiling's height, the beams hang half a cell
	 * under it, every {@code every} cells along the room's long side. {@code lamp}: what shines there (or null).
	 */
	public static void coffers(Canvas c, int x0, int y, int z0, int x1, int z1, int every, Object lamp, Family beam, int level) {
		boolean x = x1 - x0 >= z1 - z0;
		int a0 = x ? x0 : z0;
		int a1 = x ? x1 : z1;
		int b0 = x ? z0 : x0;
		int b1 = x ? z1 : x1;
		int middle = (b0 + b1) / 2;

		for (int a = a0; a <= a1; a++) {
			int k = Math.floorMod(a - a0, every);

			for (int b = b0; b <= b1; b++) {
				int px = x ? a : b;
				int pz = x ? b : a;

				if (k == every - 1 && a < a1) {
					if (c.isAir(px, y - 1, pz)) {
						c.set(px, y - 1, pz, beam.topSlab());
					}
				} else if (lamp != null && Math.abs(b - middle) <= (b1 - b0) / 6 && k == (every - 1) / 2) {
					c.set(px, y, pz, Canvas.state(lamp));

					if (b == middle) {
						light(c, px, y - 1, pz, level);
					}
				}
			}
		}
	}

	/** Lights a room evenly: an invisible light every {@code step} cells at a height, where the cells are empty. */
	public static void glow(Canvas c, int x0, int y, int z0, int x1, int z1, int step, int level) {
		int nx = Math.max(1, Math.round((x1 - x0 + 1) / (float) step));
		int nz = Math.max(1, Math.round((z1 - z0 + 1) / (float) step));

		for (int i = 0; i < nx; i++) {
			for (int k = 0; k < nz; k++) {
				light(c, (int) Math.floor(x0 + (i + 0.5) * (x1 - x0 + 1) / nx), y, (int) Math.floor(z0 + (k + 0.5) * (z1 - z0 + 1) / nz), level);
			}
		}
	}

	/** An invisible light, only in empty cells. */
	public static void light(Canvas c, int x, int y, int z, int level) {
		Building.light(c, x + 0.5, y, z + 0.5, level);
	}

	/** A vault over a passage that runs along an axis: the ceiling at {@code top} in the middle, lower at its sides. */
	public static void vault(Canvas c, int x0, int y, int z0, int x1, int z1, Direction.Axis along, Family stone, Paint rib, int every) {
		boolean x = along == Direction.Axis.X;
		int b0 = x ? z0 : x0;
		int b1 = x ? z1 : x1;

		for (int a = x ? x0 : z0; a <= (x ? x1 : z1); a++) {
			for (int k = 0; k < 2; k++) {
				Direction to0 = x ? Direction.NORTH : Direction.WEST;
				BlockState low = k == 0 ? stone.stairs(to0, true) : stone.topSlab();
				BlockState high = k == 0 ? stone.stairs(to0.getOpposite(), true) : stone.topSlab();
				int xa = x ? a : b0 + k;
				int za = x ? b0 + k : a;
				int xb = x ? a : b1 - k;
				int zb = x ? b1 - k : a;

				if (b1 - b0 < 3 && k == 1) {
					continue;
				}

				if (c.isAir(xa, y, za)) {
					c.set(xa, y, za, low);
				}

				if (c.isAir(xb, y, zb)) {
					c.set(xb, y, zb, high);
				}
			}

			if (rib != null && Math.floorMod(a, every) == 0) {
				for (int b = b0; b <= b1; b++) {
					int px = x ? a : b;
					int pz = x ? b : a;

					if (c.isAir(px, y, pz)) {
						c.set(px, y, pz, stone.topSlab());
					}
				}
			}
		}
	}

	/**
	 * A stair that winds up along the wall of a round room, half a block per cell: from the feet's height {@code y0} to {@code y1}, starting at the angle
	 * {@code from} (degrees, 0 east, 90 south) and running {@code turn} degrees (negative: the other way). It lies between the radii {@code inner} and
	 * {@code outer}; what is over it is opened.
	 */
	public static void curved(Canvas c, double cx, double cz, double inner, double outer, int y0, int y1, double from, double turn, Family family, BlockState under) {
		int steps = (y1 - y0) * 2;

		for (int x = (int) Math.floor(cx - outer); x <= Math.ceil(cx + outer); x++) {
			for (int z = (int) Math.floor(cz - outer); z <= Math.ceil(cz + outer); z++) {
				double dx = x + 0.5 - cx;
				double dz = z + 0.5 - cz;
				double r = Math.hypot(dx, dz);

				if (r <= inner || r > outer) {
					continue;
				}

				double angle = Math.toDegrees(Math.atan2(dz, dx)) - from;
				double t = turn > 0 ? Math.floorMod((int) Math.round(angle * 16.0), 5760) / 16.0 / turn : Math.floorMod((int) Math.round(-angle * 16.0), 5760) / 16.0 / -turn;

				if (t < 0.0 || t >= 1.0) {
					continue;
				}

				int half = Math.min(steps, (int) Math.floor(t * steps) + 1);
				int y = y0 + (half - 1) / 2;
				c.clear(x, y, z, x, y + 3, z);
				c.set(x, y, z, half % 2 == 1 ? family.slab() : family.full());

				if (y > y0 && under != null) {
					c.set(x, y - 1, z, under);
				}
			}
		}
	}

	/** Bars that close an opening (their neighbours are joined at the end by {@link Building#join}). */
	public static void bars(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1) {
		c.fill(x0, y0, z0, x1, y1, z1, Blocks.IRON_BARS);
	}

	/** What lies about after a while: little props on the floor of a box where there is room, one in {@code every} cells. */
	public static void litter(Canvas c, int x0, int y, int z0, int x1, int z1, int every, int seed, String... ids) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				if (c.random(x, y, z, seed) * every < 1.0F && c.isAir(x, y, z) && !c.open(x, y - 1, z)) {
					String id = ids[(int) (c.random(x, y, z, seed + 1) * ids.length)];
					c.prop(id, x + 0.3 + c.random(x, y, z, seed + 2) * 0.4, y, z + 0.3 + c.random(x, y, z, seed + 3) * 0.4, c.random(x, y, z, seed + 4) * 360.0F);
				}
			}
		}
	}
}
