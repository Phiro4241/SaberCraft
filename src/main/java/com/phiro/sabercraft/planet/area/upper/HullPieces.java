package com.phiro.sabercraft.planet.area.upper;

import java.util.ArrayList;
import java.util.List;

/** Phase 34: how the skin of the great hull ({@link Keel}) is cut into props: 8 lengths x 3 heights x 2 sides, the keel in 8, the stern's frame in 8. */
public final class HullPieces {
	public static final int COUNT = 48;
	private static final double[] BANDS = {0.0, 0.30, 0.62, 1.0};
	/** Half the height of an open seam, as a part of the way from the gunwale to the keel. */
	private static final double GAP = 0.0068;

	private HullPieces() {
	}

	/** One piece of the skin. */
	public record Piece(double t0, double t1, double a0, double a1, double side, int length) {
		/** Its foot for the outer planks: in the open before it. */
		public double[] outerFoot() {
			return Keel.at((this.t0 + this.t1) / 2.0, (this.a0 + this.a1) / 2.0, this.side, -1.0);
		}

		/** Its foot for the inner planks: in the room behind it. */
		public double[] innerFoot() {
			return Keel.at(Math.min(0.89, (this.t0 + this.t1) / 2.0), (this.a0 + this.a1) / 2.0, this.side, 3.4);
		}

		/** How many straight pieces it needs along the ship. */
		public int pieces() {
			return this.length < 4 ? 3 : this.length < 6 ? 4 : 5;
		}

		public int strakes(double wide) {
			return (int) Math.round((this.a1 - this.a0) * 25.0 / wide);
		}

		/** The planks' edges inside, with the edges of the open seams among them. */
		public double[] innerEdges(double wide) {
			List<Double> fixed = new ArrayList<>(List.of(this.a0));

			for (double[] slot : Keel.SLOTS) {
				if (slot[0] > this.a0 && slot[0] < this.a1) {
					fixed.add(slot[0] - GAP);
					fixed.add(slot[0] + GAP);
				}
			}

			fixed.add(this.a1);
			List<Double> all = new ArrayList<>(List.of(this.a0));

			for (int i = 0; i + 1 < fixed.size(); i++) {
				double from = fixed.get(i);
				double to = fixed.get(i + 1);
				int n = Math.max(1, (int) Math.round((to - from) * 25.0 / wide));

				for (int j = 1; j <= n; j++) {
					all.add(from + (to - from) * j / n);
				}
			}

			return all.stream().mapToDouble(Double::doubleValue).toArray();
		}

		/** Which open seam lies at that height, or -1. */
		public int slot(double a) {
			for (int i = 0; i < Keel.SLOTS.length; i++) {
				if (Math.abs(Keel.SLOTS[i][0] - a) < GAP * 0.9) {
					return i;
				}
			}

			return -1;
		}
	}

	public static Piece of(int variant) {
		int v = Math.floorMod(variant, COUNT);
		int length = v % 8;
		int band = v / 8 % 3;
		return new Piece(length / 8.0, (length + 1) / 8.0, BANDS[band], BANDS[band + 1], v / 24 == 0 ? -1.0 : 1.0, length);
	}

	/** The line of a piece of the keel: points x, y, z and the way out there. 0 to 3: along the ridge; 4 to 7: the stem, from above to the ground. */
	public static double[][] keelLine(int variant) {
		int v = Math.floorMod(variant, 8);
		int n = v < 3 ? 2 : 5;
		double[][] line = new double[n + 1][];

		for (int i = 0; i <= n; i++) {
			double s = i / (double) n;
			double t = v < 4 ? (v + s) / 4.0 : 1.0;
			double a = v < 4 ? 1.0 : 1.0 - (v - 4 + s) / 4.0;
			double[] p = Keel.at(t, a, 1.0);
			// In the middle plane; the way out from the neighbours on the curve.
			double[] before = v < 4 ? Keel.at(Math.max(0, t - 0.02), 1.0, 1.0) : Keel.at(1.0, Math.min(1.0, a + 0.02), 1.0);
			double[] after = v < 4 ? Keel.at(Math.min(1, t + 0.02), 1.0, 1.0) : Keel.at(1.0, Math.max(0.0, a - 0.02), 1.0);
			double dy = after[1] - before[1];
			double dz = after[2] - before[2];
			double l = Math.max(1.0E-6, Math.hypot(dy, dz));
			double oy = dz / l;
			double oz = -dy / l;
			line[i] = new double[] {Keel.AXIS, p[1] + oy * 0.35, p[2] + oz * 0.35, 0.0, oy, oz};
		}

		return line;
	}

	public static double[] keelFoot(int variant) {
		double[][] line = keelLine(variant);
		double[] m = line[line.length / 2];
		return new double[] {m[0] + 0.5, m[1] + m[4] * 1.6, m[2] + m[5] * 1.6};
	}

	/** The foot of a piece of the stern's frame (0 to 3 west, 4 to 7 east, from the ground up). */
	public static double[] sternFoot(int index) {
		double[] p = Keel.at(0.0, (index % 4 + 0.5) / 4.0, index < 4 ? -1.0 : 1.0);
		return new double[] {p[0], p[1], Keel.STERN - 1.4};
	}
}
