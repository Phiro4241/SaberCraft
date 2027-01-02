package com.phiro.sabercraft.planet.area.ribs;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/** Phase 34: the hollow under the skull with its glowing pool, and the tunnels from there under the back. */
final class Cave {
	/** Rooms and bends of the way: x, feet, z, half width, height. */
	private static final double[][] THROAT = {{570.5, 44, 609.5, 2.4, 4.0}, {570.0, 42, 614.0, 2.2, 3.8}, {567.5, 39, 619.0, 2.2, 3.8}, {565.0, 36, 623.0, 2.6, 4.2}, {565.5, 34, 628.0, 4.0, 5.4}};
	private static final double[][] EAST = {{570.0, 34, 632.0, 2.4, 4.0}, {578.0, 34, 637.0, 1.9, 3.0}, {587.0, 35, 640.5, 1.8, 2.8}, {596.0, 36, 642.5, 2.6, 3.6}, {604.0, 37, 646.0, 1.8, 2.8},
			{611.0, 38, 651.0, 1.8, 2.8}, {616.0, 40, 656.0, 1.8, 3.0}, {621.0, 42, 660.5, 2.0, 3.4}, {625.0, 44, 664.0, 2.2, 3.6}};
	private static final double[][] NORTH = {{596.0, 36, 642.5, 2.0, 3.0}, {601.0, 37, 635.0, 1.7, 2.8}, {606.0, 39, 629.0, 1.7, 2.8}, {611.0, 41, 624.5, 1.8, 3.0}, {616.0, 43, 620.5, 2.0, 3.4}};
	private static final double POOL_X = 561.5;
	private static final double POOL_Z = 632.0;

	private Cave() {
	}

	static void build(Canvas c) {
		way(c, THROAT, 1);
		room(c, 565.0, 34, 630.0, 9.4, 8.0, 7.4);
		way(c, EAST, 2);
		way(c, NORTH, 3);
		pool(c);
		c.zone("in.skullcave", 554, 30, 612, 577, 42.5, 641, true);
	}

	private static BlockState wall(int x, int y, int z) {
		double n = Plain.at(x, y, z);
		return n > 0.34 && y < 41 ? Noise.hash(x, y, z, 383) < 0.12F ? OsmaraBlocks.KELPSTONE_LIT.state() : OsmaraBlocks.KELPSTONE.state() : n < -0.3 ? OsmaraBlocks.SHELFSTONE_BAND.state() : Noise.hash(x, y, z, 380) < 0.62F ? OsmaraBlocks.SHELFSTONE.state() : OsmaraBlocks.SHELFSTONE_DARK.state();
	}

	private static BlockState floor(int x, int y, int z) {
		return Noise.hash(x, y, z, 381) < 0.3F ? OsmaraBlocks.SHELL_GRIT.state() : OsmaraBlocks.RIPPLE_SAND.state();
	}

	/** A tunnel through nodes. */
	private static void way(Canvas c, double[][] nodes, int seed) {
		for (int i = 0; i + 1 < nodes.length; i++) {
			double[] a = nodes[i];
			double[] b = nodes[i + 1];
			int steps = (int) (Math.hypot(b[0] - a[0], b[2] - a[2]) * 2.5) + 2;

			for (int s = 0; s <= steps; s++) {
				double t = s / (double) steps;
				hollow(c, Noise.lerp(t, a[0], b[0]), Noise.lerp(t, a[1], b[1]), Noise.lerp(t, a[2], b[2]), Noise.lerp(t, a[3], b[3]), Noise.lerp(t, a[3], b[3]), Noise.lerp(t, a[4], b[4]));
			}
		}
	}

	private static void room(Canvas c, double x, double feet, double z, double rx, double rz, double high) {
		hollow(c, x, feet, z, rx, rz, high);
	}

	/** Digs an egg with a flat floor; walls and floor get their own stone. */
	private static void hollow(Canvas c, double cx, double feet, double cz, double rx, double rz, double high) {
		int floor = (int) Math.floor(feet + 0.25);

		for (int x = (int) Math.floor(cx - rx - 2); x <= cx + rx + 2; x++) {
			for (int z = (int) Math.floor(cz - rz - 2); z <= cz + rz + 2; z++) {
				double flat = Math.hypot((x + 0.5 - cx) / rx, (z + 0.5 - cz) / rz) + Plain.at(x, 3, z) * 0.16;

				if (flat > 1.0 + 1.6 / Math.min(rx, rz)) {
					continue;
				}

				double top = high * Math.sqrt(Math.max(0.0, 1.0 - Math.pow(Math.max(0.0, flat), 2.6)));

				for (int y = floor - 1; y <= floor + high + 1; y++) {
					boolean in = flat < 1.0 && y >= floor && y + 0.5 - floor < top;

					if (in) {
						c.air(x, y, z);
					} else if (!c.isAir(x, y, z) && y <= 42) {
						c.set(x, y, z, y == floor - 1 && flat < 1.0 ? floor(x, y, z) : wall(x, y, z));
					}
				}
			}
		}
	}

	private static void pool(Canvas c) {
		for (int x = 553; x <= 570; x++) {
			for (int z = 622; z <= 641; z++) {
				double d = Math.hypot((x + 0.5 - POOL_X) / 4.6, (z + 0.5 - POOL_Z) / 3.6) + Plain.at(x, 8, z) * 0.2;

				if (d < 1.0 && c.isAir(x, 34, z)) {
					int deep = d < 0.55 ? 3 : d < 0.8 ? 2 : 1;

					for (int y = 33; y > 33 - deep; y--) {
						c.set(x, y, z, Blocks.WATER);
					}

					c.set(x, 33 - deep, z, Noise.hash(x, 0, z, 382) < 0.45F ? OsmaraBlocks.KELPSTONE_LIT.state() : OsmaraBlocks.ABYSS_VEIN.state());
				}
			}
		}
	}

	/** Slow noise for shapes and seams. */
	private static final class Plain {
		private static final Noise NOISE = new Noise(4711L);

		static double at(double x, double y, double z) {
			return NOISE.at(x * 0.21, y * 0.27, z * 0.21);
		}
	}
}
