package com.phiro.sabercraft.planet.area.upper;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Phase 34: gives a piece of land new heights before anything is built on it: level places, slopes that run out into the
 * hills around, banks for paths. Heights are the feet's (a block's top; eighths become thin layers). First name what shall be
 * where, then {@link #lay} everything at once.
 */
public final class Land {
	/** Which cells belong to a shape: how far outside of it a point lies (0 or less: in it). */
	public interface Shape {
		double outside(double x, double z);
	}

	private final Canvas c;
	private final int x0;
	private final int z0;
	private final int w;
	private final int d;
	private final double[] feet;
	private final Paint[] top;
	private final boolean[] changed;

	public Land(Canvas c, int x0, int z0, int x1, int z1) {
		this.c = c;
		this.x0 = x0;
		this.z0 = z0;
		this.w = x1 - x0 + 1;
		this.d = z1 - z0 + 1;
		this.feet = new double[this.w * this.d];
		this.top = new Paint[this.w * this.d];
		this.changed = new boolean[this.w * this.d];

		for (int x = 0; x < this.w; x++) {
			for (int z = 0; z < this.d; z++) {
				this.feet[z * this.w + x] = natural(c, x0 + x, z0 + z);
			}
		}
	}

	/** The height of the ground, not of what a prop closes with barriers. */
	private static double natural(Canvas c, int x, int z) {
		int y = c.top(x, z);

		while (y > 1 && (c.get(x, y, z).is(Blocks.BARRIER) || c.open(x, y, z))) {
			y--;
		}

		return Math.max(y, c.ground(x + 0.5, z + 0.5, y + 1));
	}

	/** The feet's height at a place, whatever stands there already (walls and props close cells with barriers). */
	public static double ground(Canvas c, double x, double z) {
		return natural(c, (int) Math.floor(x), (int) Math.floor(z));
	}

	public static Shape rect(double x0, double z0, double x1, double z1) {
		return (x, z) -> Math.hypot(Math.max(0.0, Math.max(x0 - x, x - x1 - 1.0)), Math.max(0.0, Math.max(z0 - z, z - z1 - 1.0)));
	}

	public static Shape disc(double cx, double cz, double rx, double rz) {
		return (x, z) -> (Math.hypot((x - cx) / rx, (z - cz) / rz) - 1.0) * Math.min(rx, rz);
	}

	/** Lays a shape at a height; over {@code blend} blocks round it the land runs into what was there. {@code paint} null: its own ground stays. */
	public Land flat(Shape shape, double height, double blend, Paint paint) {
		return this.slope(shape, (x, z) -> height, blend, paint);
	}

	/** Heights that differ from place to place. */
	public interface Heights {
		double at(double x, double z);
	}

	public Land slope(Shape shape, Heights heights, double blend, Paint paint) {
		for (int i = 0; i < this.feet.length; i++) {
			double x = this.x0 + i % this.w + 0.5;
			double z = this.z0 + i / this.w + 0.5;
			double out = shape.outside(x, z);

			if (out > blend || out > 0.0 && blend <= 0.0) {
				continue;
			}

			double t = out <= 0.0 ? 1.0 : 1.0 - out / blend;
			t = t * t * (3.0 - 2.0 * t);
			this.feet[i] += (heights.at(x, z) - this.feet[i]) * t;
			this.changed[i] = true;

			if (paint != null && out <= 0.0) {
				this.top[i] = paint;
			}
		}

		return this;
	}

	/** A bank or cut along points {x, feet, z}, {@code width} wide. */
	public Land path(double width, double blend, Paint paint, double[]... line) {
		double[] height = {0.0};
		Shape shape = (x, z) -> {
			double best = Double.MAX_VALUE;

			for (int i = 0; i + 1 < line.length; i++) {
				double dx = line[i + 1][0] - line[i][0];
				double dz = line[i + 1][2] - line[i][2];
				double t = Math.clamp(((x - line[i][0]) * dx + (z - line[i][2]) * dz) / Math.max(1.0E-6, dx * dx + dz * dz), 0.0, 1.0);
				double r = Math.hypot(x - line[i][0] - dx * t, z - line[i][2] - dz * t);

				if (r < best) {
					best = r;
					height[0] = line[i][1] + (line[i + 1][1] - line[i][1]) * t;
				}
			}

			return best - width / 2.0;
		};
		return this.slope(shape, (x, z) -> height[0], blend, paint);
	}

	/** The height planned for a place. */
	public double at(double x, double z) {
		int i = Math.clamp((int) Math.floor(x) - this.x0, 0, this.w - 1);
		int j = Math.clamp((int) Math.floor(z) - this.z0, 0, this.d - 1);
		return this.feet[j * this.w + i];
	}

	public void lay() {
		for (int i = 0; i < this.feet.length; i++) {
			if (!this.changed[i]) {
				continue;
			}

			int x = this.x0 + i % this.w;
			int z = this.z0 + i / this.w;
			int old = (int) Math.floor(natural(this.c, x, z) + 0.001) - 1;
			BlockState own = this.c.get(x, old, z);
			int eighths = (int) Math.round(this.feet[i] * 8.0);
			int base = Math.floorDiv(eighths, 8);
			int rest = Math.floorMod(eighths, 8);
			boolean cube = OsmaraBlocks.cubeOf(own) != null;
			BlockState over = this.top[i] != null ? this.top[i].at(x, base - 1, z) : cube ? own : OsmaraBlocks.SALT_TURF.state();

			if (OsmaraBlocks.cubeOf(over) == null) {
				base = Math.floorDiv(eighths + 3, 8);
				rest = 0;
			}

			this.c.clear(x, base, z, x, Math.max(old + 2, base + 1), z);

			for (int y = Math.max(old - 1, base - 6); y < base - 1 || y <= Math.min(old, base - 2); y++) {
				if (y < base - 1 && (y >= old || this.c.open(x, y, z))) {
					this.c.set(x, y, z, OsmaraBlocks.SHELFSTONE);
				}
			}

			this.c.down(x, base - 2, z, (a, b, e) -> OsmaraBlocks.SHELFSTONE.state());
			this.c.set(x, base - 1, z, over);

			if (rest > 0) {
				this.c.set(x, base, z, rest == 7 ? OsmaraBlocks.layer(7) : OsmaraBlocks.layer(rest + 1));
			}
		}
	}

	// --- Walls that hold it --------------------------------------------------------------------------------

	/**
	 * A wall that holds a terrace: from (xa, za) to (xb, zb) along an axis, from the ground up to the terrace's level {@code feet},
	 * looking to {@code out}; a buttress every {@code every} cells (0: none), a parapet on it ({@code parapet} a wall or null).
	 */
	public static void retain(Canvas c, int xa, int za, int xb, int zb, int feet, Direction out, int every, Paint stone, BlockState coping, BlockState parapet) {
		int n = Math.max(Math.abs(xb - xa), Math.abs(zb - za));

		for (int i = 0; i <= n; i++) {
			int x = xa + Integer.signum(xb - xa) * i;
			int z = za + Integer.signum(zb - za) * i;
			int low = Math.min(feet - 1, c.top(x + out.getStepX(), z + out.getStepZ(), feet - 1));

			for (int y = low - 1; y < feet - 1; y++) {
				c.set(x, y, z, stone.at(x, y, z));
			}

			c.set(x, feet - 1, z, coping);

			if (parapet != null) {
				c.set(x, feet, z, parapet);
			}

			if (every > 0 && i % every == every / 2 && feet - low > 2) {
				int bx = x + out.getStepX();
				int bz = z + out.getStepZ();

				for (int y = low; y < feet - 2; y++) {
					if (c.open(bx, y, bz)) {
						c.set(bx, y, bz, stone.at(bx, y, bz));
					}
				}

				c.set(bx, feet - 2, bz, OsmaraBlocks.MASONRY.stairs(out.getOpposite()));

				if (parapet != null) {
					c.set(x, feet, z, Blocks.END_STONE_BRICKS);
					c.set(x, feet + 1, z, OsmaraBlocks.MASONRY.slab());
				}
			}
		}
	}
}
