package com.phiro.sabercraft.client.voyage.craft;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.voyage.vehicle.Craft;

/**
 * Development tool, Phase 34: walks, jumps and drops everywhere a player can get to at a ship that stands about
 * (round it, under it, on its ramp, on top of it) and tells where the player's body or eyes would then be inside
 * what is drawn. {@link Hulls#check} compares volumes; this one finds the small gap one slips through.
 */
final class HullWalk {
	/** The size of the cells one moves by. */
	private static final double CELL = 0.1;
	private static final double WIDE = 0.3;
	private static final double TALL = 1.8;
	/** As deep as this something may reach into the body's sides before it counts. */
	private static final double SOFT = 0.13;
	/** How high one jumps, in cells of air left at the top. */
	private static final int JUMP = 13;
	/** The jump gets lower by one cell for so many cells to the side. */
	private static final int FLAT = 3;
	private static final int HIGH = 95;

	private final int reach;
	private final int side;
	/** Where a body can be (its feet in the middle of the cell's floor). */
	private final BitSet blocked = new BitSet();
	private final BitSet inside = new BitSet();
	private byte[] seen;

	private HullWalk(double size) {
		this.reach = (int) Math.ceil(size / CELL);
		this.side = 2 * this.reach;
	}

	private int at(int x, int y, int z) {
		return ((x + this.reach) * this.side + z + this.reach) * HIGH + y;
	}

	private boolean within(int x, int z) {
		return x > -this.reach && x < this.reach - 1 && z > -this.reach && z < this.reach - 1;
	}

	/** The cells whose middle lies within. */
	private void mark(BitSet to, double x0, double y0, double z0, double x1, double y1, double z1) {
		int j0 = Math.max(0, (int) Math.ceil(y0 / CELL));
		int j1 = Math.min(HIGH - 1, (int) Math.ceil(y1 / CELL) - 1);

		if (j1 < j0) {
			return;
		}

		for (int i = Math.max(-this.reach, (int) Math.ceil(x0 / CELL - 0.5)); i < this.reach && (i + 0.5) * CELL < x1; i++) {
			for (int k = Math.max(-this.reach, (int) Math.ceil(z0 / CELL - 0.5)); k < this.reach && (k + 0.5) * CELL < z1; k++) {
				to.set(this.at(i, j0, k), this.at(i, j1, k) + 1);
			}
		}
	}

	/** Looks at one ship, turned by some degrees; what is wrong, one line per place. */
	static List<String> check(String name, String kind, int number, int state, Consumer<MeshBuilder> draw, float yaw, double least) {
		HullWalk walk = new HullWalk(20.0);
		double e = 1.0E-6;

		for (double[] b : Craft.placed(kind, number, state, yaw)) {
			walk.mark(walk.blocked, b[0] - WIDE + e, b[1] - TALL + e, b[2] - WIDE + e, b[3] + WIDE - e, b[4] - e, b[5] + WIDE - e);
		}

		double sin = Math.sin(Math.toRadians(yaw));
		double cos = Math.cos(Math.toRadians(yaw));
		draw.accept(new MeshBuilder((layer, p, nx, ny, nz, colours, light, fixed, anim, samples) -> {
			// (Halos are light, not things.)
			if (layer == Layer.SOLID || layer == Layer.GLASS || layer == Layer.GLOW) {
				walk.surface(p, sin, cos);
			}
		}));
		walk.flood();
		return walk.report(name + (yaw == 0.0F ? "" : " turned " + (int) yaw), sin, cos, least);
	}

	private void surface(float[] p, double sin, double cos) {
		for (int t = 0; t < 2; t++) {
			int b = (t + 1) * 5;
			int c = (t + 2) * 5;
			double ux = p[b] - p[0];
			double uy = p[b + 1] - p[1];
			double uz = p[b + 2] - p[2];
			double vx = p[c] - p[0];
			double vy = p[c + 1] - p[1];
			double vz = p[c + 2] - p[2];
			int n = Math.max(1, (int) Math.ceil(Math.max(Math.sqrt(ux * ux + uy * uy + uz * uz), Math.sqrt(vx * vx + vy * vy + vz * vz)) / CELL));

			for (int i = 0; i <= n; i++) {
				for (int k = 0; k <= n - i; k++) {
					double x = p[0] + ux * i / n + vx * k / n;
					double y = p[1] + uy * i / n + vy * k / n;
					double z = p[2] + uz * i / n + vz * k / n;
					double wx = x * cos - z * sin;
					double wz = x * sin + z * cos;
					double r = WIDE - SOFT;
					this.mark(this.inside, wx - r, y - TALL + SOFT, wz - r, wx + r, y - 0.2, wz + r);
				}
			}
		}
	}

	/** From the ground all round, and from above onto everything (there are roofs and walls next to most ships). */
	private void flood() {
		this.seen = new byte[this.side * this.side * HIGH];
		ArrayDeque<Integer> open = new ArrayDeque<>();

		for (int i = 1 - this.reach; i < this.reach - 1; i++) {
			for (int k = 1 - this.reach; k < this.reach - 1; k++) {
				this.go(open, i, HIGH - 1, k, 0);
			}
		}

		while (!open.isEmpty()) {
			int at = open.poll();
			int y = at % HIGH;
			int flat = at / HIGH;
			int z = flat % this.side - this.reach;
			int x = flat / this.side - this.reach;
			int left = this.seen[at] - 1;
			boolean stands = y == 0 || this.blocked.get(at - 1);

			if (stands) {
				left = JUMP * FLAT;
			}

			if (left >= FLAT && y + 1 < HIGH) {
				this.go(open, x, y + 1, z, left - FLAT);
			}

			if (y > 0) {
				this.go(open, x, y - 1, z, 0);
			}

			for (int d = 0; d < 4; d++) {
				int nx = x + (d == 0 ? 1 : d == 1 ? -1 : 0);
				int nz = z + (d == 2 ? 1 : d == 3 ? -1 : 0);

				if (stands || left > 0) {
					this.go(open, nx, y, nz, Math.max(0, left - 1));
				}

				if (y > 0) {
					this.go(open, nx, y - 1, nz, 0);
				}
			}
		}
	}

	private void go(ArrayDeque<Integer> open, int x, int y, int z, int left) {
		if (!this.within(x, z)) {
			return;
		}

		int at = this.at(x, y, z);

		if (!this.blocked.get(at) && this.seen[at] < left + 1) {
			this.seen[at] = (byte) (left + 1);
			open.add(at);
		}
	}

	private List<String> report(String name, double sin, double cos, double least) {
		record Spot(int count, String told) {
		}

		List<Spot> spots = new ArrayList<>();
		BitSet bad = new BitSet();
		int all = 0;

		for (int at = this.inside.nextSetBit(0); at >= 0; at = this.inside.nextSetBit(at + 1)) {
			if (this.seen[at] > 0) {
				bad.set(at);
				all++;
			}
		}

		for (int first = bad.nextSetBit(0); first >= 0; first = bad.nextSetBit(first + 1)) {
			ArrayDeque<Integer> open = new ArrayDeque<>(List.of(first));
			bad.clear(first);
			int count = 0;
			double[] box = {99, 99, 99, -99, -99, -99};
			double mx = 0.0;
			double my = 0.0;
			double mz = 0.0;

			while (!open.isEmpty()) {
				int at = open.poll();
				int y = at % HIGH;
				int z = at / HIGH % this.side - this.reach;
				int x = at / HIGH / this.side - this.reach;
				count++;
				// (Told in the ship's own space.)
				double wx = (x + 0.5) * CELL;
				double wz = (z + 0.5) * CELL;
				double[] own = {wx * cos + wz * sin, y * CELL, -wx * sin + wz * cos};
				mx += own[0];
				my += own[1];
				mz += own[2];

				for (int i = 0; i < 3; i++) {
					box[i] = Math.min(box[i], own[i]);
					box[i + 3] = Math.max(box[i + 3], own[i]);
				}

				for (int i = -1; i <= 1; i++) {
					for (int j = -1; j <= 1; j++) {
						for (int k = -1; k <= 1; k++) {
							if (y + j >= 0 && y + j < HIGH && this.within(x + i, z + k)) {
								int next = this.at(x + i, y + j, z + k);

								if (bad.get(next)) {
									bad.clear(next);
									open.add(next);
								}
							}
						}
					}
				}
			}

			spots.add(new Spot(count, String.format(Locale.ROOT, "%s: %d cells about %.1f %.1f %.1f (%.1f..%.1f, %.1f..%.1f, %.1f..%.1f)", name, count, mx / count, my / count, mz / count, box[0], box[3], box[1], box[4], box[2], box[5])));
		}

		spots.sort((a, b) -> b.count - a.count);
		System.out.println(name + ": " + all + " cells inside what is seen, in " + spots.size() + " places");
		return spots.stream().filter(s -> s.count >= least).map(Spot::told).toList();
	}
}
