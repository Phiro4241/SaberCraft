package com.phiro.sabercraft.planet.area.highlands;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.upper.Land;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: what the farms are made of: roofs of turf, dry stone walls that follow the ground, water in stone channels. */
final class Turf {
	private static final Noise PATCHES = new Noise(3419);
	/** Grass with moss where the damp stays: in patches, not in dots. */
	static final Paint MEADOW = (x, y, z) -> (PATCHES.fbm(x, z, 9.0, 3) + 0.16 * (Noise.hash(x, z, 4, 419) - 0.5) > 0.2 ? OsmaraBlocks.SHELF_MOSS : OsmaraBlocks.SALT_TURF).state();

	private Turf() {
	}

	/**
	 * A low roof of turf over a box: two smooth slopes, boards under them, the ends closed with the wall's stone, grass hanging over
	 * both eaves. {@code y}: the first free height above the walls. Returns the height of its ridge.
	 */
	static int roof(Canvas c, int x0, int y, int z0, int x1, int z1, Direction.Axis ridge, double pitch, Paint ends, boolean fringe) {
		boolean along = ridge == Direction.Axis.X;
		int a0 = along ? x0 : z0;
		int a1 = along ? x1 : z1;
		int b0 = along ? z0 : x0;
		int b1 = along ? z1 : x1;
		double middle = (b0 + b1 + 1) / 2.0;
		double half = (b1 - b0 + 1) / 2.0 + 1.0;
		int highest = y;

		for (int a = a0 - 1; a <= a1 + 1; a++) {
			for (int b = b0 - 1; b <= b1 + 1; b++) {
				double in = half - Math.abs(b + 0.5 - middle);
				// Rounded at the ridge; it sags a little in its middle.
				double sag = 0.35 * Math.sin(Math.PI * Math.clamp((a - a0) / (double) (a1 - a0), 0.0, 1.0));
				double h = y - 0.25 + in * pitch - 0.6 * Math.pow(in / half, 6) - sag;
				int eighths = (int) Math.round(h * 8.0);
				int base = Math.floorDiv(eighths, 8);
				int rest = Math.floorMod(eighths, 8);
				boolean inside = a >= a0 && a <= a1 && b >= b0 && b <= b1;
				highest = Math.max(highest, base);

				if (inside) {
					for (int yy = y; yy < base; yy++) {
						set(c, along, a, yy, b, a == a0 || a == a1 ? ends.at(along ? a : b, yy, along ? b : a) : Blocks.AIR.defaultBlockState());
					}

					// Boards carry it.
					if (base - 1 > y) {
						set(c, along, a, base - 1, b, OsmaraBlocks.DRIFTWOOD.full());
					}
				}

				BlockState top = MEADOW.at(along ? a : b, base, along ? b : a);
				set(c, along, a, base, b, top);
				set(c, along, a, base + 1, b, rest > 0 ? OsmaraBlocks.layer(rest) : Blocks.AIR.defaultBlockState());
			}
		}

		if (fringe) {
			for (int a = a0; a < a1; a += 2) {
				for (int side = -1; side <= 1; side += 2) {
					double h = y - 0.25 + 0.5 * pitch;
					double b = side < 0 ? b0 - 1.5 : b1 + 2.5;
					float yaw = along ? side < 0 ? 180 : 0 : side < 0 ? 90 : -90;
					c.prop("turf_edge", along ? a + 1 : b, Math.floor(h), along ? b : a + 1, yaw, a * 3 + side);
				}
			}
		}

		return highest;
	}

	private static void set(Canvas c, boolean along, int a, int y, int b, BlockState state) {
		c.set(along ? a : b, y, along ? b : a, state);
	}

	/** A dry stone wall along points {x, z}, on the ground as it is; every {@code gap}-th piece has fallen (0: none). */
	static void wall(Canvas c, int gap, double[]... line) {
		int n = 0;

		for (int i = 0; i + 1 < line.length; i++) {
			double dx = line[i + 1][0] - line[i][0];
			double dz = line[i + 1][1] - line[i][1];
			double length = Math.hypot(dx, dz);
			double yaw = Math.toDegrees(Math.atan2(dz, dx));
			double at = 0.0;

			while (at < length - 0.6) {
				double left = length - at;
				double x4 = line[i][0] + dx * (at + 2.0) / length;
				double z4 = line[i][1] + dz * (at + 2.0) / length;
				double g0 = Land.ground(c, line[i][0] + dx * (at + 0.4) / length, line[i][1] + dz * (at + 0.4) / length);
				double g1 = left > 4.0 ? Land.ground(c, line[i][0] + dx * (at + 3.6) / length, line[i][1] + dz * (at + 3.6) / length) : 99999;
				n++;

				if (left >= 3.5 && Math.abs(g0 - g1) < 0.4 && (gap == 0 || n % gap != 0)) {
					c.prop("drystone_4", x4, Math.min(g0, g1), z4, (float) yaw, n * 3 + (int) line[0][0]);
					at += 4.0;
				} else {
					double x2 = line[i][0] + dx * (at + 1.0) / length;
					double z2 = line[i][1] + dz * (at + 1.0) / length;
					c.prop(gap > 0 && n % gap == 0 ? "drystone_fallen" : "drystone_2", x2, Land.ground(c, x2, z2), z2, (float) yaw, n * 3 + (int) line[0][0]);
					at += 2.0;
				}
			}
		}
	}

	/** A pole with an arm, ribbons tied to it that show the wind. */
	static void pole(Canvas c, int x, int z, int variant) {
		int y = (int) Math.ceil(Land.ground(c, x + 0.5, z + 0.5) - 0.2);
		c.down(x, y - 1, z, (a, b, e) -> OsmaraBlocks.SHELFSTONE.state());
		c.fill(x, y, z, x, y + 3, z, OsmaraBlocks.DRIFTWOOD.fence);
		c.set(x + 1, y + 3, z, OsmaraBlocks.DRIFTWOOD.fence);
		c.prop("ribbons", x + 1.5, y + 2.36, z + 0.5, 0, variant);
	}

	/** Water in a channel of stone along points {x, z} at a level; {@code y} the cell of the water. */
	static void channel(Canvas c, int y, double[]... line) {
		for (int i = 0; i + 1 < line.length; i++) {
			double dx = line[i + 1][0] - line[i][0];
			double dz = line[i + 1][1] - line[i][1];
			int n = (int) Math.ceil(Math.hypot(dx, dz) * 2.0);

			for (int pass = 0; pass < 2; pass++) {
				for (int k = 0; k <= n; k++) {
					int x = (int) Math.floor(line[i][0] + dx * k / n);
					int z = (int) Math.floor(line[i][1] + dz * k / n);

					if (pass == 1) {
						c.set(x, y, z, Blocks.WATER);
						c.set(x, y - 1, z, OsmaraBlocks.SHELFSTONE_DARK);
						c.clear(x, y + 1, z, x, y + 5, z);
						continue;
					}

					for (Direction d : Direction.Plane.HORIZONTAL) {
						int px = x + d.getStepX();
						int pz = z + d.getStepZ();

						if (!c.get(px, y, pz).is(Blocks.WATER)) {
							c.set(px, y, pz, OsmaraBlocks.QUAY_BLOCK);
							c.down(px, y - 1, pz, (a, b, e) -> OsmaraBlocks.SHELFSTONE.state());
							c.clear(px, y + 1, pz, px, y + 5, pz);
						}
					}
				}
			}
		}
	}
}
