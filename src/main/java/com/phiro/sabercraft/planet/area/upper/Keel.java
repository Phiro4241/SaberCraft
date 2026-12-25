package com.phiro.sabercraft.planet.area.upper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Phase 34: the lines of the great hull that lies upside down over the House of Names (map space). Both sides need
 * them: the area builds its walls after them, the client draws its planks. A point of the skin is told by {@code t} (0: the
 * stern in the north, 1: the stem in the south), {@code a} (0: the gunwale on the ground, 1: the keel on high) and the side
 * (-1: west, 1: east).
 *
 * <p>The hull is {@link #THICK} blocks thick: planks outside and inside, drawn smoothly, between them a shell of blocks that
 * keeps out light and people. Where its planks have parted ({@link #SLOTS}) the day comes in.
 */
public final class Keel {
	/** The middle line, the stern's outer face, the floor. */
	public static final double AXIS = 194.0;
	public static final double STERN = 274.0;
	public static final double FLOOR = 104.0;
	/** Half its width, its height, its length on the ground and along the keel. */
	public static final double HALF = 12.0;
	public static final double HIGH = 19.0;
	public static final double LENGTH = 41.0;
	private static final double KEEL_LENGTH = 29.0;
	private static final double FULL = 0.84;
	/** From the outer planks to the inner ones; the blocks between lie from {@link #CORE} on, one thick. */
	public static final double THICK = 2.42;
	static final double CORE = 0.71;
	/** The ribs stand every so many t. */
	public static final double RIB = 1.0 / 16.0;
	/** Seams that stand open: their {@code a}, and from which rib to which. */
	public static final double[][] SLOTS = {{0.36, 2, 12}, {0.56, 1, 11}, {0.76, 2, 10}};

	private Keel() {
	}

	/** Whether the seam stands open in a bay (between two ribs) on a side. */
	public static boolean open(int slot, int bay, double side) {
		double[] s = SLOTS[slot];
		return bay >= s[1] && bay < s[2] && (bay * 7 + slot * 5 + (side > 0 ? 2 : 0)) % 4 < (slot == 1 ? 2 : 1);
	}

	private static double end(double high) {
		return KEEL_LENGTH + (LENGTH - KEEL_LENGTH) * Math.pow(Math.max(0.0, 1.0 - high * high), 0.7);
	}

	private static double taper(double t) {
		double aft = 0.82 + 0.18 * Math.sin(Math.min(1.0, t / 0.34) * Math.PI / 2.0);
		double fore = t < 0.45 ? 1.0 : Math.pow(Math.max(0.0, 1.0 - Math.pow((t - 0.45) / 0.55, 2.3)), 0.72);
		return aft * fore;
	}

	/** A point of the outer skin: x, y, z. */
	public static double[] at(double t, double a, double side) {
		double angle = Math.clamp(a, 0.0, 1.0) * Math.PI / 2.0;
		double across = Math.pow(Math.max(0.0, Math.cos(angle)), FULL);
		double high = Math.pow(Math.sin(angle), FULL);
		return new double[] {AXIS + side * across * HALF * taper(Math.clamp(t, 0.0, 1.0)), FLOOR + high * HIGH, STERN + t * end(high)};
	}

	/** The way out of the hull at a point, one long. */
	public static double[] out(double t, double a, double side) {
		double e = 0.004;
		double[] t0 = at(Math.max(0.0, t - e), a, side);
		double[] t1 = at(Math.min(1.0, t + e), a, side);
		double[] a0 = at(t, Math.max(0.0, a - e), side);
		double[] a1 = at(t, Math.min(1.0, a + e), side);
		double[] u = {t1[0] - t0[0], t1[1] - t0[1], t1[2] - t0[2]};
		double[] v = {a1[0] - a0[0], a1[1] - a0[1], a1[2] - a0[2]};
		double[] n = {u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]};
		double length = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);

		if (length < 1.0E-9) {
			return new double[] {0.0, 1.0, 0.0};
		}

		// It must look away from the axis (or up).
		double sign = n[0] * side * 2.0 + n[1] < 0.0 ? -1.0 : 1.0;
		return new double[] {n[0] / length * sign, n[1] / length * sign, n[2] / length * sign};
	}

	/** A point {@code in} blocks inside the outer skin (negative: before it). */
	public static double[] at(double t, double a, double side, double in) {
		double[] p = at(t, a, side);

		if (in == 0.0) {
			return p;
		}

		double[] n = out(t, a, side);
		p[0] -= n[0] * in;
		p[1] -= n[1] * in;
		p[2] -= n[2] * in;

		// The two sides never cross the middle.
		if ((p[0] - AXIS) * side < 0.0) {
			p[0] = AXIS;
		}

		return p;
	}

	/** Half the width (outside) at a height over the floor and a z, or 0. */
	public static double half(double y, double z) {
		double high = Math.max(0.0, y - FLOOR) / HIGH;

		if (high >= 1.0) {
			return 0.0;
		}

		double t = (z - STERN) / end(high);

		if (t < 0.0 || t > 1.0) {
			return 0.0;
		}

		double angle = Math.asin(Math.pow(high, 1.0 / FULL));
		return Math.pow(Math.cos(angle), FULL) * HALF * taper(t);
	}

	/** Knows of every cell round the hull how deep inside its skin it lies. */
	static final class Field {
		private record Sample(double x, double y, double z, double t, double a) {
		}

		/** How deep (blocks, negative outside), and the nearest point of the skin. */
		record Near(double depth, double t, double a) {
		}

		private final Map<Long, List<Sample>> buckets = new HashMap<>();

		Field() {
			for (int i = 0; i <= 170; i++) {
				for (int j = 0; j <= 110; j++) {
					for (int side = -1; side <= 1; side += 2) {
						double t = i / 170.0;
						double a = j / 110.0;
						double[] p = Keel.at(t, a, side);
						this.buckets.computeIfAbsent(key((int) Math.floor(p[0] / 2.0), (int) Math.floor(p[1] / 2.0), (int) Math.floor(p[2] / 2.0)), unused -> new ArrayList<>())
								.add(new Sample(p[0], p[1], p[2], t, a));
					}
				}
			}
		}

		private static long key(int x, int y, int z) {
			return (long) x << 40 ^ (long) y << 20 ^ z;
		}

		Near at(int x, int y, int z) {
			double px = x + 0.5;
			double py = y + 0.5;
			double pz = z + 0.5;
			int bx = (int) Math.floor(px / 2.0);
			int by = (int) Math.floor(py / 2.0);
			int bz = (int) Math.floor(pz / 2.0);
			double best = 1.0E9;
			Sample near = null;

			for (int i = -2; i <= 2; i++) {
				for (int j = -2; j <= 2; j++) {
					for (int k = -2; k <= 2; k++) {
						for (Sample s : this.buckets.getOrDefault(key(bx + i, by + j, bz + k), List.of())) {
							double d = (s.x - px) * (s.x - px) + (s.y - py) * (s.y - py) + (s.z - pz) * (s.z - pz);

							if (d < best) {
								best = d;
								near = s;
							}
						}
					}
				}
			}

			boolean inside = Math.abs(px - AXIS) < half(Math.max(py, FLOOR), pz);

			if (near == null) {
				return new Near(inside ? 9.0 : -9.0, 0.5, 0.0);
			}

			return new Near(inside ? Math.sqrt(best) : -Math.sqrt(best), near.t, near.a);
		}
	}
}
