package com.phiro.sabercraft.planet.area.wilds;

import java.util.ArrayList;
import java.util.List;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Phase 34: a way over the land: a soft line through points, its heights evened out so that wheels and speeders run well on it, and
 * the ground beside it drawn up or down to it. Heights are either the land's own or given.
 */
final class Track {
	/** What lies on it: {@code along} blocks from its beginning, {@code side} blocks from its middle (right is positive). Null: the ground stays as it is. */
	interface Surface {
		BlockState at(int x, int z, double along, double side, Ground.Kind kind);
	}

	/** A point every block. */
	final double[] x;
	final double[] z;
	final double[] y;
	final int length;
	/** Whether it ends where it begins. */
	final boolean round;

	private Track(double[] x, double[] z, double[] y) {
		this.x = x;
		this.z = z;
		this.y = y;
		this.length = x.length - 1;
		this.round = this.length > 8 && x[0] == x[this.length] && z[0] == z[this.length];
	}

	/** Through points {@code {x, z}} on the land as it is, its heights evened over {@code even} blocks to both sides, never steeper than {@code steep}. */
	static Track over(Ground g, int even, double steep, double[]... points) {
		return over(g, even, steep, false, points);
	}

	/** The same as a round that ends where it begins (its last point is its first one again). */
	static Track round(Ground g, int even, double steep, double[]... points) {
		return over(g, even, steep, true, points);
	}

	private static Track over(Ground g, int even, double steep, boolean round, double[][] points) {
		double[][] line = round ? ring(points) : line(points, 2);
		int n = line.length;
		double[] x = new double[n];
		double[] z = new double[n];
		double[] raw = new double[n];

		for (int i = 0; i < n; i++) {
			x[i] = line[i][0];
			z[i] = line[i][1];
			raw[i] = g.feet(x[i], z[i]);
		}

		double[] y = raw.clone();

		for (int pass = 0; pass < 2; pass++) {
			double[] from = y.clone();

			for (int i = 0; i < n; i++) {
				double sum = 0.0;
				double weight = 0.0;

				for (int k = round ? i - even : Math.max(0, i - even); k <= (round ? i + even : Math.min(n - 1, i + even)); k++) {
					double w = 1.0 - Math.abs(k - i) / (even + 1.0);
					sum += from[round ? Math.floorMod(k, n - 1) : k] * w;
					weight += w;
				}

				y[i] = sum / weight;
			}
		}

		limit(y, steep);
		return new Track(x, z, y);
	}

	/** Through points {@code {x, feet, z}}, climbing evenly from one to the next. */
	static Track at(double[]... points) {
		double[][] line = line(points, 3);
		int n = line.length;
		double[] x = new double[n];
		double[] z = new double[n];
		double[] y = new double[n];

		for (int i = 0; i < n; i++) {
			x[i] = line[i][0];
			y[i] = line[i][1];
			z[i] = line[i][2];
		}

		return new Track(x, z, y);
	}

	/** The same way, but it comes to {@code feet} at the point nearest to a place (say, to cross rails there), and rises or falls to that evenly. */
	Track level(double px, double pz, double feet, double steep) {
		int at = (int) this.nearest(px, pz);
		double[] to = this.y.clone();

		for (int i = 0; i < to.length; i++) {
			double free = Math.max(0, Math.abs(i - at) - 4) * steep;
			to[i] = Math.clamp(to[i], feet - free, feet + free);
		}

		return new Track(this.x, this.z, to);
	}

	/** Cuts what is too steep: high places are taken down and low ones filled, both half. */
	private static void limit(double[] y, double steep) {
		double[] low = y.clone();
		double[] high = y.clone();

		for (int i = 1; i < y.length; i++) {
			low[i] = Math.min(low[i], low[i - 1] + steep);
			high[i] = Math.max(high[i], high[i - 1] - steep);
		}

		for (int i = y.length - 2; i >= 0; i--) {
			low[i] = Math.min(low[i], low[i + 1] + steep);
			high[i] = Math.max(high[i], high[i + 1] - steep);
		}

		for (int i = 0; i < y.length; i++) {
			y[i] = (low[i] + high[i]) * 0.5;
		}
	}

	/** A soft line, a point about every block (the same curve speeders are led along). */
	private static double[][] line(double[][] p, int width) {
		List<double[]> out = new ArrayList<>();

		for (int i = 0; i + 1 < p.length; i++) {
			double[] a = p[Math.max(0, i - 1)];
			double[] b = p[i];
			double[] c = p[i + 1];
			double[] d = p[Math.min(p.length - 1, i + 2)];
			int n = Math.max(1, (int) Math.round(Math.hypot(c[0] - b[0], c[width - 1] - b[width - 1])));

			for (int k = 0; k < n; k++) {
				double t = k / (double) n;
				double[] at = new double[width];

				for (int j = 0; j < width; j++) {
					at[j] = width == 3 && j == 1 ? b[j] + (c[j] - b[j]) * t
							: 0.5 * (2.0 * b[j] + (c[j] - a[j]) * t + (2.0 * a[j] - 5.0 * b[j] + 4.0 * c[j] - d[j]) * t * t + (3.0 * b[j] - a[j] - 3.0 * c[j] + d[j]) * t * t * t);
				}

				out.add(at);
			}
		}

		out.add(p[p.length - 1]);
		return out.toArray(new double[0][]);
	}

	/** The line of a round: like {@link #line}, without a kink where it closes. */
	private static double[][] ring(double[][] p) {
		int n = p.length;
		double[][] more = new double[n + 3][];

		for (int i = 0; i < more.length; i++) {
			more[i] = p[Math.floorMod(i - 1, n)];
		}

		double[][] all = line(more, 2);
		int from = 0;
		int to = all.length - 1;

		// (One point more at each end only bends it; it is cut off again.)
		while (all[from][0] != p[0][0] || all[from][1] != p[0][1]) {
			from++;
		}

		while (all[to][0] != p[0][0] || all[to][1] != p[0][1]) {
			to--;
		}

		return java.util.Arrays.copyOfRange(all, from, to + 1);
	}

	/** How it bends there: one over the radius in blocks, right is positive (a round goes on over its end). */
	double bend(double along) {
		int w = 6;
		int i = (int) along;
		int a = this.index(i - w);
		int b = this.index(i);
		int c = this.index(i + w);
		double abx = this.x[b] - this.x[a];
		double abz = this.z[b] - this.z[a];
		double bcx = this.x[c] - this.x[b];
		double bcz = this.z[c] - this.z[b];
		double area = abx * bcz - abz * bcx;
		double sides = Math.hypot(abx, abz) * Math.hypot(bcx, bcz) * Math.hypot(this.x[c] - this.x[a], this.z[c] - this.z[a]);
		return sides < 1.0E-6 ? 0.0 : 2.0 * area / sides;
	}

	double yaw(double along) {
		int a = this.index((int) along - 1);
		int c = this.index((int) along + 1);

		if (!this.round) {
			a = Math.clamp((int) along, 1, this.length - 1) - 1;
			c = a + 2;
		}

		return Math.toDegrees(Math.atan2(-(this.x[c] - this.x[a]), this.z[c] - this.z[a]));
	}

	/** The point so far along: a round goes on over its end, others stop there. */
	private int index(int along) {
		return this.round ? Math.floorMod(along, this.length) : Math.clamp(along, 0, this.length);
	}

	/** A point beside it: {@code side} blocks to the right of whoever goes along it. */
	double[] beside(double along, double side) {
		int i = this.index((int) Math.floor(along));
		double a = Math.toRadians(this.yaw(Math.floor(along)));
		return new double[] {this.x[i] - Math.cos(a) * side, this.z[i] - Math.sin(a) * side, this.y[i]};
	}

	/** The nearest point of it to a place: how far along. */
	double nearest(double px, double pz) {
		double best = Double.MAX_VALUE;
		int at = 0;

		for (int i = 0; i <= this.length; i++) {
			double d = (this.x[i] - px) * (this.x[i] - px) + (this.z[i] - pz) * (this.z[i] - pz);

			if (d < best) {
				best = d;
				at = i;
			}
		}

		return at;
	}

	/** Calls for every cell within {@code reach} of it, once, with how far along and beside it lies. */
	private void cells(double reach, Cell cell) {
		int r = (int) Math.ceil(reach);
		java.util.HashMap<Long, double[]> all = new java.util.HashMap<>();

		for (int i = 0; i <= this.length; i++) {
			int cx = (int) Math.floor(this.x[i]);
			int cz = (int) Math.floor(this.z[i]);

			for (int xx = cx - r; xx <= cx + r; xx++) {
				for (int zz = cz - r; zz <= cz + r; zz++) {
					double dx = xx + 0.5 - this.x[i];
					double dz = zz + 0.5 - this.z[i];
					double d = Math.sqrt(dx * dx + dz * dz);

					if (d > reach) {
						continue;
					}

					long key = (long) xx << 32 | zz & 0xFFFFFFFFL;
					double[] was = all.get(key);

					if (was == null || d < was[0]) {
						int a = Math.max(0, i - 1);
						int b = Math.min(this.length, i + 1);
						double side = dx * (this.z[a] - this.z[b]) + dz * (this.x[b] - this.x[a]);

						if (was == null) {
							was = new double[4];
							was[3] = all.size();
							all.put(key, was);
						}

						was[0] = d;
						was[1] = i;
						was[2] = side >= 0.0 ? d : -d;
					}
				}
			}
		}

		List<java.util.Map.Entry<Long, double[]>> order = new ArrayList<>(all.entrySet());
		order.sort(java.util.Comparator.comparingDouble(e -> e.getValue()[3]));

		for (java.util.Map.Entry<Long, double[]> e : order) {
			cell.at((int) (e.getKey() >> 32), (int) (long) e.getKey(), e.getValue()[1], e.getValue()[2]);
		}
	}

	/** Calls for every cell within {@code reach} of it, once. */
	void each(double reach, Cell cell) {
		this.cells(reach, cell);
	}

	/** The same line, lower by so much. */
	Track sunk(double by) {
		double[] low = this.y.clone();

		for (int i = 0; i < low.length; i++) {
			low[i] -= by;
		}

		return new Track(this.x, this.z, low);
	}

	interface Cell {
		void at(int x, int z, double along, double side);
	}

	/**
	 * Draws the land to it and lays its surface: {@code half} blocks to each side at its own height, over {@code blend} more running out into the land
	 * (never steeper than {@code bank} up or down per block, so deep cuts get wide sides). Keeps the place free of what grows.
	 */
	void lay(Ground g, double half, double blend, double bank, Surface surface) {
		this.cells(half + blend, (x, z, along, side) -> {
			if (!Ground.on(x, z) || Places.inside(x, z)) {
				return;
			}

			int i = (int) along;
			double d = Math.abs(side);

			// (Its banks leave the ramps as they are.)
			if (d > half && g.firm(x, z)) {
				return;
			}

			double old = g.feet(x, z);
			double want;

			if (d <= half) {
				want = this.y[i];
			} else {
				double t = (d - half) / blend;
				t = t * t * (3.0 - 2.0 * t);
				double off = (d - half) * bank;
				want = Math.clamp(this.y[i] + (old - this.y[i]) * t, this.y[i] - off, this.y[i] + off);

				// (Where the land is much higher or lower it is left: a wall or a drop.)
				if (Math.abs(old - want) > 3.0 && t > 0.4) {
					return;
				}
			}

			Ground.Kind kind = g.kind(x, z);
			BlockState top = d <= half + 0.9 ? surface.at(x, z, along, side, kind) : null;

			if (Math.abs(want - old) > 0.06) {
				BlockState own = kind == Ground.Kind.ROCK || kind == Ground.Kind.REEF || kind == Ground.Kind.EARTH ? g.c.get(x, g.top(x, z), z) : Ground.cube(kind).state();
				g.lay(x, z, want, top != null ? top : own, kind.shelf() ? OsmaraBlocks.SHELFSTONE.state() : OsmaraBlocks.SHELFSTONE_DARK.state());
			} else if (top != null) {
				g.lay(x, z, old, top, OsmaraBlocks.SHELFSTONE.state());
			}

			g.take(x, z, d <= half + 1.2 ? 2 : 1);

			// (Of a race course the whole band: nothing stands in the way there.)
			if (d < (half > 4.5 ? half + 0.3 : half * 0.4 + 1.5)) {
				g.setLane(x, z);
			}
		});
	}

	/**
	 * A road cut into a cliff or carried along it: at its own height everywhere; above it the rock is cut away, below it a wall goes down to the ground. {@code
	 * wall}: what the wall and the sides of the cut are made of.
	 */
	void cut(Ground g, double half, Canvas.Paint wall, Surface surface) {
		this.cells(half + 1.0, (x, z, along, side) -> {
			if (!Ground.on(x, z) || Places.inside(x, z)) {
				return;
			}

			int i = (int) along;
			double d = Math.abs(side);
			int top = g.c.top(x, z);
			boolean rim = d > half;
			g.setFirm(x, z);
			int base = (int) Math.floor(this.y[i] + 1.0E-6);

			if (rim) {
				// The outer wall and its low parapet; nothing where the rock stands higher.
				if (top < base - 1) {
					g.c.set(x, base - 1, z, wall.at(x, base - 1, z));
					g.c.down(x, base - 2, z, wall);
					g.again(x, z, x, z);
				}

				g.take(x, z, 2);
				return;
			}

			BlockState on = surface.at(x, z, along, side, g.kind(x, z));

			for (int y = Math.max(top + 2, base); y >= base; y--) {
				g.c.air(x, y, z);
			}

			boolean cube = OsmaraBlocks.cubeOf(on) != null;
			int eighths = cube ? (int) Math.round((this.y[i] - base) * 8.0) : 0;
			g.c.set(x, base - 1, z, on);

			if (eighths > 0) {
				g.c.set(x, base, z, OsmaraBlocks.layer(Math.min(7, eighths)));
			}

			g.c.set(x, base - 2, z, wall.at(x, base - 2, z));
			g.c.down(x, base - 3, z, wall);
			g.again(x, z, x, z);
			g.take(x, z, 2);
		});
	}

	/** A number 0..1 for a piece of the way. */
	static float chance(int i, int salt) {
		return Noise.hash(i, 5, 9, salt);
	}
}
