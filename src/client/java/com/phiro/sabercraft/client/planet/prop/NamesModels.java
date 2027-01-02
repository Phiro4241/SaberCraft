package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.UpperTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.area.upper.HullPieces;
import com.phiro.sabercraft.planet.area.upper.Keel;
import org.joml.Vector3f;

/**
 * Phase 34: the House of Names: the planks and ribs of the great hull (its lines: {@link Keel}), the
 * walls of name boards, the small lamps, the hanging ship, the tide organ, the altar.
 */
final class NamesModels {
	private NamesModels() {
	}

	static void init() {
		PropModels.add("names_hull", Kit.of(NamesModels::hull));
		PropModels.add("names_vault", Kit.of(NamesModels::vault));
		PropModels.add("names_keel", Kit.of(NamesModels::keel));
		PropModels.add("names_rudder", Kit.of(NamesModels::rudder));
		PropModels.add("names_stern", Kit.of(NamesModels::stern));
		PropModels.add("names_beam", Kit.of(NamesModels::beam));
		PropModels.add("names_window", Kit.of(NamesModels::window));
		PropModels.add("names_panel", Kit.of(NamesModels::panel));
		PropModels.add("names_board", Kit.of(NamesModels::board));
		PropModels.add("names_plaque", Kit.of(NamesModels::plaque));
		PropModels.add("names_lamps", Kit.of(NamesModels::lamps));
		PropModels.add("names_float", Kit.of(NamesModels::floatLamp));
		PropModels.add("names_wheel", Kit.of(NamesModels::wheel));
		PropModels.add("names_ship", Kit.of(NamesModels::ship));
		PropModels.add("names_organ", Kit.of(NamesModels::organ));
		PropModels.add("names_altar", Kit.of(NamesModels::altar));
		PropModels.add("names_bench", Kit.of(NamesModels::bench));
		PropModels.add("names_rose", Kit.of(NamesModels::rose));
		PropModels.add("names_carving", Kit.of(NamesModels::carving));
	}

	// --- The hull --------------------------------------------------------------------------------------

	private static Vector3f v(double[] p, double[] foot) {
		return Kit.p(p[0] - foot[0], p[1] - foot[1], p[2] - foot[2]);
	}

	private static void put(Kit k, Vector3f a, Vector3f b, Vector3f c, Vector3f d, double u0, double v0, double u1, double v1, double[] out) {
		k.b.quad(a, b, c, d, (float) u0, (float) v0, (float) u1, (float) v1, new Vector3f((float) out[0], (float) out[1], (float) out[2]));
	}

	/** One piece of the outer skin: strakes laid over each other, painted below, tarred and grown over above. */
	private static void hull(Kit k) {
		HullPieces.Piece piece = HullPieces.of(k.v);
		double[] foot = piece.outerFoot();
		double side = piece.side();
		int n = piece.pieces();
		int strakes = piece.strakes(0.66);

		for (int s = 0; s < strakes; s++) {
			double a0 = piece.a0() + (piece.a1() - piece.a0()) * s / strakes;
			double a1 = piece.a0() + (piece.a1() - piece.a0()) * (s + 1) / strakes;
			double am = (a0 + a1) / 2;
			int row = (int) Math.round(a0 * 400);

			for (int i = 0; i < n; i++) {
				double t0 = piece.t0() + (piece.t1() - piece.t0()) * i / n;
				double t1 = piece.t0() + (piece.t1() - piece.t0()) * (i + 1) / n;
				float r = Noise.hash(row, (int) (t0 * 900), (int) side, 821);
				float strake = Noise.hash(row, 3, (int) side, 822);
				int tile = am < 0.30 ? UpperTiles.HULL_PAINT : UpperTiles.HULL_TAR;
				int colour = am < 0.115 ? 0xFF6FA79C : am < 0.255 ? 0xFFF1EBDC : am < 0.30 ? 0xFFB2604A : 0xFFD8D2C4;

				if (r < 0.035) {
					// Mended with a new plank.
					tile = UpperTiles.HULL_IN;
					colour = 0xFFF2DEBC;
				}

				k.mat(tile, Kit.shade(colour, 0.88 + 0.2 * strake + 0.08 * r));
				double[] out = Keel.out((t0 + t1) / 2, am, side);
				// The lower edge stands out over the strake below it.
				Vector3f lb = v(Keel.at(t0, a0, side, -0.075), foot);
				Vector3f rb = v(Keel.at(t1, a0, side, -0.075), foot);
				Vector3f rt = v(Keel.at(t1, a1, side, 0.0), foot);
				Vector3f lt = v(Keel.at(t0, a1, side, 0.0), foot);
				double v0 = Math.floorMod(row + i, 3) / 3.0;
				put(k, lt, rt, rb, lb, r < 0.5 ? 0 : 1, v0, r < 0.5 ? 1 : 0, v0 + 1 / 3.0, out);
				k.b.colour(Kit.shade(colour, 0.42));
				put(k, lb, rb, v(Keel.at(t1, a0, side, 0.0), foot), v(Keel.at(t0, a0, side, 0.0), foot), 0, 0.9, 1, 0.98, new double[] {out[0] * 0.2, -1, out[2] * 0.2});
			}
		}

		if (piece.a0() == 0.0) {
			// The gunwale: a heavy timber on the stones.
			k.mat(UpperTiles.RIB, 0xFFE8DAC6);

			for (int i = 0; i < n; i++) {
				Vector3f p = v(Keel.at(piece.t0() + (piece.t1() - piece.t0()) * i / n, 0.0, side, -0.05), foot);
				Vector3f q = v(Keel.at(piece.t0() + (piece.t1() - piece.t0()) * (i + 1) / n, 0.0, side, -0.05), foot);
				k.beam(p.x, p.y + 0.18, p.z, q.x, q.y + 0.18, q.z, 0.42, 0.4);
			}
		}
	}

	/** One piece of the inner skin: planks, ribs, a stringer, and the seams the day falls through. */
	private static void vault(Kit k) {
		HullPieces.Piece piece = HullPieces.of(k.v);
		double[] foot = piece.innerFoot();
		double side = piece.side();
		int n = piece.pieces();
		double[] edges = piece.innerEdges(0.52);

		for (int s = 0; s + 1 < edges.length; s++) {
			double a0 = edges[s];
			double a1 = edges[s + 1];
			double am = (a0 + a1) / 2;
			int slot = piece.slot(am);
			int row = (int) Math.round(a0 * 400);

			for (int i = 0; i < n; i++) {
				double t0 = piece.t0() + (piece.t1() - piece.t0()) * i / n;
				double t1 = piece.t0() + (piece.t1() - piece.t0()) * (i + 1) / n;
				int bay = (int) Math.floor((t0 + t1) / 2 / Keel.RIB);
				double[] out = Keel.out((t0 + t1) / 2, am, side);
				double[] in = {-out[0], -out[1], -out[2]};
				float r = Noise.hash(row, (int) (t0 * 900), (int) side, 831);

				if (slot >= 0 && Keel.open(slot, bay, side)) {
					// The gap: its two edges, and at its end the sky.
					k.mat(UpperTiles.HULL_IN, 0xFF9C8468);
					put(k, v(Keel.at(t0, a1, side, Keel.THICK), foot), v(Keel.at(t1, a1, side, Keel.THICK), foot), v(Keel.at(t1, a1, side, 0.5), foot), v(Keel.at(t0, a1, side, 0.5), foot), 0, 0, 1, 0.5,
							new double[] {0, -1, 0});
					put(k, v(Keel.at(t0, a0, side, Keel.THICK), foot), v(Keel.at(t1, a0, side, Keel.THICK), foot), v(Keel.at(t1, a0, side, 0.5), foot), v(Keel.at(t0, a0, side, 0.5), foot), 0, 0, 1, 0.5,
							new double[] {0, 1, 0});
					k.mat(CommonTiles.PAINT, 0xFFFFFBEE);
					put(k, v(Keel.at(t0, a1 + 0.012, side, 0.55), foot), v(Keel.at(t1, a1 + 0.012, side, 0.55), foot), v(Keel.at(t1, a0 - 0.012, side, 0.55), foot), v(Keel.at(t0, a0 - 0.012, side, 0.55), foot), 0.4,
							0.4, 0.45, 0.45, in);
					continue;
				}

				k.mat(UpperTiles.HULL_IN, Kit.shade(0xFFE9D6BC, 0.80 + 0.22 * r + 0.1 * Noise.hash(row, 5, (int) side, 832)));
				double v0 = Math.floorMod(row / 3 + i * 3, 4) / 4.0;
				put(k, v(Keel.at(t0, a1, side, Keel.THICK), foot), v(Keel.at(t1, a1, side, Keel.THICK), foot), v(Keel.at(t1, a0, side, Keel.THICK), foot), v(Keel.at(t0, a0, side, Keel.THICK), foot), 0,
						v0, 1, v0 + 0.25, in);
			}
		}

		// Ribs, two in every piece, and the stringer that ties them.
		k.mat(UpperTiles.RIB);
		int steps = 5;

		for (int i = 0; i < 2; i++) {
			double t = Math.max(0.012, piece.t0() + (piece.t1() - piece.t0()) * i / 2);

			if (t > 0.93) {
				continue;
			}

			for (int j = 0; j < steps; j++) {
				double a0 = piece.a0() + (piece.a1() - piece.a0()) * j / steps;
				double a1 = piece.a0() + (piece.a1() - piece.a0()) * (j + 1) / steps;
				double w = 0.2;
				Vector3f p = v(Keel.at(t, a0, side, Keel.THICK + 0.18), foot);
				Vector3f q = v(Keel.at(t, a1, side, Keel.THICK + 0.18), foot);
				double[] o = Keel.out(t, (a0 + a1) / 2, side);
				double[] in = {-o[0], -o[1], -o[2]};
				Vector3f d = new Vector3f((float) in[0], (float) in[1], (float) in[2]).mul(0.2F);
				Vector3f pw = new Vector3f(p).add(d);
				Vector3f qw = new Vector3f(q).add(d);
				Vector3f pb = new Vector3f(p).sub(d);
				Vector3f qb = new Vector3f(q).sub(d);
				put(k, off(pw, -w), off(qw, -w), off(qw, w), off(pw, w), 0, 0.1, 1, 0.5, in);
				put(k, off(pb, -w), off(qb, -w), off(qw, -w), off(pw, -w), 0, 0.5, 1, 0.9, new double[] {0, 0, -1});
				put(k, off(pb, w), off(qb, w), off(qw, w), off(pw, w), 0, 0.5, 1, 0.9, new double[] {0, 0, 1});
			}
		}

		for (int i = 0; i < n && piece.a1() < 1.0; i++) {
			Vector3f p = v(Keel.at(piece.t0() + (piece.t1() - piece.t0()) * i / n, piece.a1(), side, Keel.THICK + 0.1), foot);
			Vector3f q = v(Keel.at(piece.t0() + (piece.t1() - piece.t0()) * (i + 1) / n, piece.a1(), side, Keel.THICK + 0.1), foot);
			k.beam(p.x, p.y, p.z, q.x, q.y, q.z, 0.24, 0.34);
		}

		if (piece.a1() >= 1.0 && side > 0) {
			// The keelson along the top.
			for (int i = 0; i < n; i++) {
				Vector3f p = v(Keel.at(piece.t0() + (piece.t1() - piece.t0()) * i / n, 1.0, side, Keel.THICK + 0.25), foot);
				Vector3f q = v(Keel.at(piece.t0() + (piece.t1() - piece.t0()) * (i + 1) / n, 1.0, side, Keel.THICK + 0.25), foot);
				k.beam(p.x, p.y, p.z, q.x, q.y, q.z, 0.7, 0.6);
			}
		}
	}

	private static Vector3f off(Vector3f p, double z) {
		return new Vector3f(p.x, p.y, p.z + (float) z);
	}

	/** One piece of the keel: along the ridge, and round the bow down to the ground (the stem). */
	private static void keel(Kit k) {
		double[] foot = HullPieces.keelFoot(k.v);
		double[][] line = HullPieces.keelLine(k.v);

		for (int i = 0; i + 1 < line.length; i++) {
			double[] p = line[i];
			double[] q = line[i + 1];
			k.mat(UpperTiles.RIB, Kit.shade(0xFFC2B49E, 0.9 + 0.2 * Noise.hash(i, k.v, 4, 841)));
			k.beam(p[0] - foot[0], p[1] - foot[1], p[2] - foot[2], q[0] - foot[0], q[1] - foot[1], q[2] - foot[2], 0.72, 1.3);
			// An iron shoe on it.
			k.mat(CommonTiles.RUST, 0xFFD8C4B0);
			double[] o = {(p[3] + q[3]) / 2, (p[4] + q[4]) / 2, (p[5] + q[5]) / 2};
			k.beam(p[0] - foot[0] + o[0] * 0.66, p[1] - foot[1] + o[1] * 0.66, p[2] - foot[2] + o[2] * 0.66, q[0] - foot[0] + o[0] * 0.66, q[1] - foot[1] + o[1] * 0.66,
					q[2] - foot[2] + o[2] * 0.66, 0.4, 0.08);
		}
	}

	/** The rudder, high over the stern: it carries a bell and the vane. The foot stands on the keel. */
	private static void rudder(Kit k) {
		k.mat(UpperTiles.RIB, 0xFFC8BAA4);
		k.box(-0.32, -1.0, -0.4, 0.32, 5.6, 0.3);
		k.mat(UpperTiles.HULL_TAR, 0xFFE0D8C8);
		// The blade: planks side by side, longer below.
		double[] tops = {5.2, 4.9, 4.3, 3.4};
		double[] lows = {0.55, 0.35, 0.2, 0.75};

		for (int i = 0; i < 4; i++) {
			k.b.colour(Kit.shade(0xFFDDD4C4, 0.86 + 0.09 * i));
			k.box(-0.15, lows[i], -1.0 - i * 0.6, 0.15, tops[i], -0.42 - i * 0.6, Kit.ALL, 1);
		}

		k.mat(CommonTiles.RUST);

		for (int i = 0; i < 3; i++) {
			double y = 0.9 + i * 1.5;
			k.box(-0.36, y, -1.6 - 0.5 * (2 - i), 0.36, y + 0.2, 0.34);
		}

		// The bell in a yoke on its north side.
		k.mat(CommonTiles.IRON).beam(0, 5.75, 0.0, 0, 5.75, 1.7, 0.16, 0.2).beam(0, 4.6, 0.3, 0, 5.7, 1.3, 0.1, 0.1);
		k.mat(HarbourTiles.BRONZE).latheAt(0, 4.55, 1.35, 12, 0.5, 0, 0.44, 0.12, 0.36, 0.5, 0.26, 0.86, 0.1, 1.02, 0, 1.04);
		k.mat(HarbourTiles.BRONZE_BAND).latheAt(0, 4.67, 1.35, 12, 0.455, 0, 0.43, 0.2);
		k.mat(CommonTiles.IRON).bar(0, 5.7, 1.35, 0, 5.0, 1.35, 0.025, 0.025, 6).bar(0, 5.0, 1.35, 0.06, 4.4, 1.38, 0.03, 0.07, 6);
		// A lantern for the ships that do not come.
		k.mat(CommonTiles.IRON).box(-0.07, 5.6, -0.12, 0.07, 6.7, 0.02);
		k.at(0, 6.7, -0.05).lathe(6, 0, -0.005, 0.3, 0, 0.32, 0.08, 0.24, 0.1).lathe(6, 0.26, 0.66, 0.36, 0.68, 0.08, 0.98, 0, 1.0);
		k.mat(CommonTiles.LAMP_WARM).bright().lathe(6, 0.22, 0.1, 0.25, 0.66).lit().end();
	}

	/** The carved frame that follows the outline of the stern: eight pieces, and the bands and the name across it. */
	private static void stern(Kit k) {
		int index = k.v & 15;

		if (index < 8) {
			double side = index < 4 ? -1 : 1;
			int part = index % 4;
			double[] foot = HullPieces.sternFoot(index);
			int n = 4;

			for (int i = 0; i < n; i++) {
				double a0 = (part + i / (double) n) / 4.0;
				double a1 = (part + (i + 1) / (double) n) / 4.0;
				double[] p0 = rim(a0, side, -0.22);
				double[] p1 = rim(a1, side, -0.22);
				double[] q0 = rim(a0, side, 1.05);
				double[] q1 = rim(a1, side, 1.05);
				double z = Keel.STERN - 0.42;
				k.mat(UpperTiles.GILT, Kit.shade(0xFFEFE6D6, 0.92 + 0.1 * (i & 1)));
				put(k, at(p0, z, foot), at(p1, z, foot), at(q1, z, foot), at(q0, z, foot), 0, 0, 1, 1, new double[] {0, 0, -1});
				k.mat(UpperTiles.RIB);
				put(k, at(p0, z, foot), at(p1, z, foot), at(p1, Keel.STERN + 0.5, foot), at(p0, Keel.STERN + 0.5, foot), 0, 0, 1, 0.6, new double[] {side, 0.6, 0});
				put(k, at(q0, z, foot), at(q1, z, foot), at(q1, Keel.STERN + 0.3, foot), at(q0, Keel.STERN + 0.3, foot), 0, 0, 1, 0.5, new double[] {-side, -0.6, 0});
			}

			return;
		}

		// Across: 8 the lower band, 9 the upper one, 10 the ship's name, upside down.
		if (index == 10) {
			k.mat(UpperTiles.RIB, 0xFFD8CCB8).box(-3.1, 0, -0.16, 3.1, 0.95, 0.2);
			k.mat(CommonTiles.PAINT, 0xFF39504E).box(-2.95, 0.1, -0.2, 2.95, 0.85, -0.1);
			k.mat(CommonTiles.SCRIPT, 0xFFE6C67E);
			// The first row of the script twice, turned on its head.
			k.quad(Kit.p(0.05, 0.18, -0.21), Kit.p(0.05, 0.78, -0.21), Kit.p(-2.75, 0.78, -0.21), Kit.p(-2.75, 0.18, -0.21), 0, 0, 0.98, 0.27);
			k.quad(Kit.p(2.75, 0.2, -0.21), Kit.p(2.75, 0.78, -0.21), Kit.p(0.25, 0.78, -0.21), Kit.p(0.25, 0.2, -0.21), 0, 0.31, 0.98, 0.5);
			return;
		}

		double half = index == 8 ? 7.0 : 5.6;

		for (int i = 0; i < 7; i++) {
			double x0 = -half + half * 2 * i / 7;
			double x1 = -half + half * 2 * (i + 1) / 7;
			k.mat(UpperTiles.GILT, 0xFFEADFCC);
			k.quad(Kit.p(x1, 0.8, -0.3), Kit.p(x1, 0, -0.3), Kit.p(x0, 0, -0.3), Kit.p(x0, 0.8, -0.3), 0, 0, 1, 1);
		}

		k.mat(UpperTiles.RIB).box(-half, 0.8, -0.42, half, 0.98, 0.2).box(-half, -0.14, -0.4, half, 0.0, 0.2);

		// Carved heads that carry it.
		for (int i = 0; i <= 7; i++) {
			double x = -half + 0.2 + (half * 2 - 0.4) * i / 7;
			k.mat(UpperTiles.RIB, 0xFFE4D6C0).beam(x, -0.75, 0.0, x, -0.12, -0.24, 0.24, 0.22);
			k.mat(CommonTiles.PAINT, 0xFFC9A458).ball(x, -0.2, -0.36, 0.1, 6, 4);
		}
	}

	private static double[] rim(double a, double side, double in) {
		double[] p = Keel.at(0.0, a, side);
		double e = 0.01;
		double[] q0 = Keel.at(0.0, Math.max(0, a - e), side);
		double[] q1 = Keel.at(0.0, Math.min(1, a + e), side);
		double dx = q1[0] - q0[0];
		double dy = q1[1] - q0[1];
		double l = Math.max(1.0E-6, Math.hypot(dx, dy));
		// Outwards, in the plane of the stern.
		double ox = side * Math.abs(dy) / l;
		double oy = Math.abs(dx) / l;
		double x = p[0] - ox * in;
		return new double[] {(x - Keel.AXIS) * side < 0 ? Keel.AXIS : x, p[1] - oy * in};
	}

	private static Vector3f at(double[] xy, double z, double[] foot) {
		return Kit.p(xy[0] - foot[0], xy[1] - foot[1], z - foot[2]);
	}

	/** Light that falls in through an open seam: the foot is the seam's middle, it falls towards +z and down; by day it is bright, by night it is not there. */
	private static void beam(Kit k) {
		double length = 9.0;
		double wide = 1.7 + 0.5 * k.r(1);
		double lean = k.r(2, 1.3, 2.4);
		int alpha = 52 + (int) (30 * k.r(3));

		for (int i = 0; i < 2; i++) {
			double o = i * 0.35 - 0.17;
			Vector3f a = Kit.p(-wide / 2 + o * 0.4, 0.25 - o, 0);
			Vector3f b = Kit.p(-wide / 2 * 1.25 + o * 0.4, -length, lean + o);
			Vector3f c = Kit.p(wide / 2 * 1.25 + o * 0.4, -length, lean + o);
			Vector3f d = Kit.p(wide / 2 + o * 0.4, 0.25 - o, 0);
			shaft(k, a, b, c, d, alpha);
			shaft(k, d, c, b, a, alpha);
		}
	}

	private static void shaft(Kit k, Vector3f a, Vector3f b, Vector3f c, Vector3f d, int alpha) {
		int steps = 4;

		for (int s = 0; s < steps; s++) {
			float y0 = s / (float) steps;
			float y1 = (s + 1) / (float) steps;
			Vector3f[] p = {lerp(a, b, y0), lerp(a, b, y1), lerp(d, c, y1), lerp(d, c, y0)};
			float[] corners = new float[20];
			float[] us = {0.02F, 0.02F, 0.98F, 0.98F};
			float[] vs = {y0, y1, y1, y0};

			for (int i = 0; i < 4; i++) {
				corners[i * 5] = p[i].x;
				corners[i * 5 + 1] = p[i].y;
				corners[i * 5 + 2] = p[i].z;
				corners[i * 5 + 3] = MeshBuilder.atlasU(UpperTiles.BEAM, us[i]);
				corners[i * 5 + 4] = MeshBuilder.atlasV(UpperTiles.BEAM, vs[i]);
			}

			int c0 = (int) (alpha * (1 - y0) * (0.6 + 0.4 * (1 - y0))) << 24 | 0xFFF3D8;
			int c1 = (int) (alpha * (1 - y1) * (0.6 + 0.4 * (1 - y1))) << 24 | 0xFFF3D8;
			k.b.raw(Layer.GLASS, corners, 0, 1, 0, new int[] {c0, c1, c1, c0}, -2, 0);
		}
	}

	private static Vector3f lerp(Vector3f a, Vector3f b, float t) {
		return new Vector3f(a).lerp(b, t);
	}

	/** The round window in the stern, 4.4 across: foot: its middle, both faces. */
	private static void window(Kit k) {
		double r = 2.15;
		k.mat(UpperTiles.WINDOW_LAMP);

		k.both(true);

		for (int i = 0; i < 8; i++) {
			Vector3f[] p = new Vector3f[3];
			float[] uv = new float[8];
			uv[0] = uv[1] = 0.5F;

			for (int j = 0; j < 3; j++) {
				double a = Math.PI * 2 * (i * 2 + j) / 16;
				p[j] = Kit.p(Math.cos(a) * r, Math.sin(a) * r, 0);
				uv[2 + j * 2] = (float) (0.5 + 0.5 * Math.cos(a));
				uv[3 + j * 2] = (float) (0.5 - 0.5 * Math.sin(a));
			}

			k.b.quad(Kit.p(0, 0, 0), p[0], p[1], p[2], uv);
		}

		k.both(false);
		// The corners of the hole in the wall.
		k.mat(UpperTiles.RIB, 0xFFB8AA94).both(true);

		for (int i = 0; i < 4; i++) {
			double sx = i % 2 == 0 ? 1 : -1;
			double sy = i < 2 ? 1 : -1;
			k.quad(Kit.p(sx * 1.15, sy * 2.06, 0.02), Kit.p(sx * 2.06, sy * 2.06, 0.02), Kit.p(sx * 2.06, sy * 1.15, 0.02), Kit.p(sx * 1.6, sy * 1.6, 0.02), 0, 0, 0.5, 0.5);
		}

		k.both(false);
		k.mat(UpperTiles.RIB, 0xFFD6C6AE).hoop(0, 0, 0, r + 0.16, 0.22, 20, 5, 2);
		k.mat(CommonTiles.PAINT, 0xFFC9A458).hoop(0, 0, -0.2, r + 0.05, 0.05, 20, 4, 2).hoop(0, 0, 0.2, r + 0.05, 0.05, 20, 4, 2);
	}

	// --- Names -------------------------------------------------------------------------------------------

	private static final int[] NAMES = {UpperTiles.NAMES_A, UpperTiles.NAMES_A, UpperTiles.NAMES_B, UpperTiles.NAMES_B, UpperTiles.NAMES_C};

	/** One board on the wall: x0..x1, y0..y1, its back at z = -0.5. */
	private static void tablet(Kit k, int seed, double x0, double y0, double x1, double y1, double thick) {
		int tile = NAMES[(int) (Noise.hash(seed, k.v, 1, 851) * NAMES.length)];
		int quarter = (int) (Noise.hash(seed, k.v, 2, 851) * 4);
		double z = -0.5 + thick;
		k.mat(tile, Kit.shade(0xFFFFFFFF, 0.78 + 0.26 * Noise.hash(seed, k.v, 3, 851)));
		k.quarter(quarter, x0, y0, x1, y1, z);
		k.mat(CommonTiles.WOOD_GREY, 0xFFC8B8A0);
		k.box(x0, y0, -0.5, x1, y1, z, Kit.UP | Kit.DOWN | Kit.EAST | Kit.WEST);
	}

	/** A piece of the great wall, 2 wide and 3.6 high: boards of all sizes side by side, some with a lamp, a ribbon, a shell. */
	private static void panel(Kit k) {
		double y = 0.12;
		int seed = 1;

		while (y < 3.35) {
			float r = Noise.hash(seed, k.v, 7, 861);
			double h = Math.min(3.62 - y, 0.42 + 0.3 * r);

			if (Noise.hash(seed, k.v, 8, 861) < 0.17) {
				// A long old board with many names.
				int row = (int) (Noise.hash(seed, k.v, 9, 861) * 4);
				h = 0.36;
				double z = -0.5 + 0.06;
				k.mat(UpperTiles.NAMES_LONG);
				k.quad(Kit.p(-0.96, y + h, z), Kit.p(-0.96, y, z), Kit.p(0.0, y, z), Kit.p(0.0, y + h, z), 0, row / 4.0, 1, (row + 1) / 4.0);
				row = (row + 2) % 4;
				k.quad(Kit.p(0.0, y + h, z), Kit.p(0.0, y, z), Kit.p(0.96, y, z), Kit.p(0.96, y + h, z), 0, row / 4.0, 1, (row + 1) / 4.0);
				k.box(-0.96, y, -0.5, 0.96, y + h, z, Kit.UP | Kit.DOWN | Kit.EAST | Kit.WEST);
			} else {
				double x = -0.98;
				int column = 0;

				while (x < 0.86) {
					float w = Noise.hash(seed * 9 + column, k.v, 10, 861);
					double x1 = Math.min(0.98, x + 0.4 + 0.34 * w);

					if (0.98 - x1 < 0.3) {
						x1 = 0.98;
					}

					if (Noise.hash(seed * 9 + column, k.v, 11, 861) > 0.05) {
						double thick = 0.05 + 0.05 * Noise.hash(seed * 9 + column, k.v, 12, 861);
						double drop = 0.03 * Noise.hash(seed * 9 + column, k.v, 13, 861);
						tablet(k, seed * 9 + column, x + 0.012, y + 0.012 + drop, x1 - 0.012, y + h - 0.012, thick);
						extra(k, seed * 9 + column, (x + x1) / 2, y, y + h, -0.5 + thick);
					}

					x = x1;
					column++;
				}
			}

			y += h;
			seed++;
		}
	}

	/** What somebody left at a board. */
	private static void extra(Kit k, int seed, double x, double y0, double y1, double z) {
		float r = Noise.hash(seed, k.v, 20, 871);

		if (r < 0.10) {
			k.mat(UpperTiles.RIBBON, Kit.CLOTHS[(int) (Noise.hash(seed, k.v, 21, 871) * Kit.CLOTHS.length)]).both(true);
			int column = (int) (Noise.hash(seed, k.v, 22, 871) * 4);
			k.quad(Kit.p(x - 0.05, y1 - 0.02, z + 0.012), Kit.p(x - 0.07, y0 - 0.16, z + 0.06), Kit.p(x + 0.05, y0 - 0.16, z + 0.05), Kit.p(x + 0.05, y1 - 0.02, z + 0.012), column * 0.25 + 0.03, 0,
					column * 0.25 + 0.2, 1).both(false);
		} else if (r < 0.16) {
			k.mat(CommonTiles.SHELL).ball(x + 0.1, y0 + 0.05, z + 0.03, 0.055, 0.045, 0.03, 6, 3, -90, 90);
		} else if (r < 0.24) {
			// A small lamp on a nail board.
			k.mat(CommonTiles.WOOD_BROWN).box(x - 0.08, y0 - 0.02, z, x + 0.08, y0, z + 0.14);
			small(k, x, y0, z + 0.07, seed);
		} else if (r < 0.28) {
			k.mat(UpperTiles.FLOWERS).both(true).quad(Kit.p(x - 0.13, y1 + 0.02, z + 0.04), Kit.p(x - 0.13, y1 - 0.3, z + 0.02), Kit.p(x + 0.13, y1 - 0.3, z + 0.02), Kit.p(x + 0.13, y1 + 0.02, z + 0.04), 0, 0, 1, 1)
					.both(false);
		}
	}

	/** A lamp as big as a hand: a glass with a flame. */
	private static void small(Kit k, double x, double y, double z, int seed) {
		float r = Noise.hash(seed, k.v, 30, 881);
		double h = 0.085 + 0.05 * r;
		double w = 0.034 + 0.014 * Noise.hash(seed, k.v, 31, 881);
		int glass = switch ((int) (Noise.hash(seed, k.v, 32, 881) * 6)) {
			case 0 -> 0xFFFFC890;
			case 1 -> 0xFFFFE2B0;
			case 2 -> 0xFFF8B878;
			case 3 -> 0xFFE8E0B0;
			default -> 0xFFFFD8A0;
		};
		k.mat(CommonTiles.LAMP_WARM, glass).bright();
		k.box(x - w, y + 0.012, z - w, x + w, y + h, z + w, Kit.SIDES | Kit.UP);
		k.b.colour(0xFFFFF6DC);
		k.box(x - 0.01, y + h, z - 0.01, x + 0.01, y + h + 0.045, z + 0.01, Kit.SIDES);
		k.lit().mat(CommonTiles.IRON).box(x - w - 0.008, y, z - w - 0.008, x + w + 0.008, y + 0.014, z + w + 0.008, Kit.STAND);
	}

	/** One board alone, about 0.8 x 0.8, to be hung anywhere. */
	private static void board(Kit k) {
		double w = 0.36 + 0.1 * k.r(1);
		double h = 0.55 + 0.3 * k.r(2);
		tablet(k, 1, -w, 0, w, h, 0.07);
		extra(k, 2, 0.05, 0, h, -0.43);
	}

	/** The free place: a frame of dark wood, in it the board: 0 empty, 1 a lamp and a name, 2 a bell and a name, 3 a lamp alone, 4 one stroke. */
	private static void plaque(Kit k) {
		int kind = k.kind(5);
		double w = 0.47;
		double h = 0.94;

		if (kind == 1 || kind == 2 || kind == 4) {
			carved(k, kind, w, h);
			return;
		}

		k.mat(UpperTiles.PLAQUES).quarter(kind, -w, 0.06, w, h + 0.06, -0.392);

		if (kind == 0) {
			// (Before the boards of its neighbours, which reach into the frame.)
			k.mat(CommonTiles.WOOD_BROWN).box(-w, 0.06, -0.48, w, h + 0.06, -0.393, Kit.SIDES | Kit.UP);
			k.mat(UpperTiles.RIB);
			k.box(-w - 0.08, 0, -0.5, w + 0.08, 0.07, -0.38).box(-w - 0.08, h + 0.05, -0.5, w + 0.08, h + 0.13, -0.38);
			k.box(-w - 0.08, 0.05, -0.5, -w + 0.01, h + 0.07, -0.39).box(w - 0.01, 0.05, -0.5, w + 0.08, h + 0.07, -0.39);
			k.mat(CommonTiles.WOOD_BROWN).box(-0.4, -0.05, -0.5, 0.4, 0.0, -0.28);
		} else {
			k.mat(CommonTiles.WOOD_BROWN).box(-w, 0.06, -0.48, w, h + 0.06, -0.5 + 0.084, Kit.SIDES | Kit.UP);
			small(k, -0.24, 0.0, -0.35, 5);
			k.mat(UpperTiles.FLOWERS).both(true).quad(Kit.p(0.02, 0.34, -0.33), Kit.p(0.02, 0.0, -0.35), Kit.p(0.36, 0.0, -0.33), Kit.p(0.36, 0.34, -0.31), 0, 0, 1, 1).both(false);
		}
	}

	/** A board that has got its name; somebody has put a lamp and a few flowers under it. */
	private static void carved(Kit k, int kind, double w, double h) {
		double z = -0.415;
		k.mat(UpperTiles.PLAQUES).quarter(0, -w, 0.06, w, h + 0.06, z);
		k.mat(CommonTiles.WOOD_BROWN).box(-w, 0.06, -0.48, w, h + 0.06, z - 0.001, Kit.SIDES | Kit.UP);
		CarvedNames.draw(k.b, kind == 1 ? "jorin" : "tam", kind == 4 ? 1 : 99, 1.0, z);
		k.mat(com.phiro.sabercraft.client.interior.InteriorAtlas.WHITE, 0xFFDDB264);

		if (kind == 1) {
			// A lamp.
			k.box(-0.05, 0.71, z, 0.05, 0.87, z + 0.004).mat(com.phiro.sabercraft.client.interior.InteriorAtlas.WHITE, 0xFF4A2E1E).box(-0.075, 0.87, z, 0.075, 0.885, z + 0.006).box(-0.075, 0.695, z, 0.075, 0.71, z + 0.006).box(-0.012, 0.885, z, 0.012, 0.915, z + 0.006);
		} else if (kind == 2) {
			// A bell.
			k.quad(Kit.p(-0.05, 0.87, z + 0.004), Kit.p(-0.085, 0.72, z + 0.004), Kit.p(0.085, 0.72, z + 0.004), Kit.p(0.05, 0.87, z + 0.004), 0, 0, 1, 1).box(-0.014, 0.685, z, 0.014, 0.71, z + 0.005);
			k.mat(com.phiro.sabercraft.client.interior.InteriorAtlas.WHITE, 0xFF4A2E1E).box(-0.1, 0.705, z, 0.1, 0.72, z + 0.006).box(-0.012, 0.87, z, 0.012, 0.9, z + 0.006);
		}

		small(k, -0.24, 0.0, -0.35, 5);
		k.mat(UpperTiles.FLOWERS).both(true).quad(Kit.p(0.02, 0.34, -0.33), Kit.p(0.02, 0.0, -0.35), Kit.p(0.36, 0.0, -0.33), Kit.p(0.36, 0.34, -0.31), 0, 0, 1, 1).both(false);
	}

	// --- Light ------------------------------------------------------------------------------------------

	/** A shelf of small lamps, 2 wide: two or three steps of them (variant: how many of the places are taken). */
	private static void lamps(Kit k) {
		int rows = 2 + k.kind(2);

		for (int row = 0; row < rows; row++) {
			double y = 0.1 + row * 0.24;
			double z = -0.36 + (rows - 1 - row) * 0.13;
			k.mat(CommonTiles.WOOD_BROWN).board(-0.97, y - 0.035, -0.5, 0.97, y, z + 0.08);

			for (int i = 0; i < 9; i++) {
				if (Noise.hash(i, row, k.v, 891) < 0.86) {
					small(k, -0.86 + i * 0.215 + 0.05 * (Noise.hash(i, row, k.v, 892) - 0.5), y, z + 0.03 * (Noise.hash(i, row, k.v, 893) - 0.5), row * 20 + i);
				}
			}
		}

		// Wax and soot of many years.
		k.mat(HomeTiles.WAX).box(-0.7, 0.02, -0.29, -0.52, 0.064, -0.24).box(0.3, 0.0, -0.29, 0.42, 0.064, -0.24);
		k.mat(CommonTiles.WOOD_BROWN).box(-0.8, -0.16, -0.5, -0.72, 0.07, -0.42).box(0.72, -0.16, -0.5, 0.8, 0.07, -0.42);
	}

	/** Glass floats with a flame in them, hung on long cords: the foot is the cell under the ceiling, variant v & 15: the cord's length (0.5 to 8 blocks). */
	private static void floatLamp(Kit k) {
		double length = 0.5 + (k.v & 15) * 0.5;
		double y = 1 - length;
		int seed = k.v >> 4;
		double s = 0.13 + 0.05 * Noise.hash(seed, 3, 1, 895);
		k.mat(CommonTiles.ROPE).bar(0, y + s * 1.6, 0, 0, 1.05 + k.over(0, 0), 0, 0.011, 0.011, 3);
		k.mat(UpperTiles.FLOAT_LAMP, seed % 5 == 0 ? 0xFFD8F0D8 : seed % 3 == 0 ? 0xFFFFE0C0 : 0xFFFFFFFF).bright().ball(0, y, 0, s, 8, 5);
		k.lit().mat(CommonTiles.IRON).latheAt(0, y + s * 0.86, 0, 6, 0.06, 0, 0.05, 0.08, 0, 0.1);
		k.holo(CommonTiles.GLOW_SPOT, 0xFFC070, 46);
		k.both(true);
		double g = s * 3.1;
		k.quad(Kit.p(-g, y + g, 0), Kit.p(-g, y - g, 0), Kit.p(g, y - g, 0), Kit.p(g, y + g, 0), 0, 0, 1, 1).quad(Kit.p(0, y + g, -g), Kit.p(0, y - g, -g), Kit.p(0, y - g, g), Kit.p(0, y + g, g), 0, 0, 1, 1);
		k.both(false).lit();
	}

	/** A ship's wheel as a chandelier: twelve lamps on its rim; the foot is the cell under the ceiling, the chain 2.5 long. */
	private static void wheel(Kit k) {
		double y = -1.6;
		double r = 1.25;
		k.mat(CommonTiles.WOOD_BROWN).hoop(0, y, 0, r, 0.085, 20, 5, 1).hoop(0, y, 0, 0.42, 0.07, 10, 5, 1);
		k.mat(HarbourTiles.BRONZE).hoop(0, y + 0.09, 0, r, 0.02, 20, 3, 1).ball(0, y, 0, 0.17, 8, 5);

		for (int i = 0; i < 8; i++) {
			double a = Math.PI * i / 4;
			k.mat(CommonTiles.WOOD_BROWN).bar(Math.cos(a) * 0.12, y, Math.sin(a) * 0.12, Math.cos(a) * (r + 0.36), y, Math.sin(a) * (r + 0.36), 0.045, 0.035, 5);
		}

		for (int i = 0; i < 4; i++) {
			double a = Math.PI * (i + 0.5) / 2;
			k.mat(CommonTiles.ROPE).bar(Math.cos(a) * r, y, Math.sin(a) * r, 0, 0.35, 0, 0.018, 0.018, 4);
		}

		k.chain(0, 1.05, 0, 0.8, 0.1);

		for (int i = 0; i < 12; i++) {
			double a = Math.PI * (i + 0.5) / 6;
			small(k, Math.cos(a) * r, y + 0.09, Math.sin(a) * r, i);
		}

		k.holo(CommonTiles.GLOW_SPOT, 0xFFC070, 40).both(true);
		k.onTop(-2, -2, 2, 2, y + 0.12, 0, 0, 1, 1).both(false).lit();
	}

	// --- The ship, the organ, the altar -----------------------------------------------------------------

	/** A three-masted ship, 4.6 long, hung from the vault on four cords: the foot is under its keel; the cords go up 6.5. */
	private static void ship(Kit k) {
		HarbourBoats.Lines hull = new HarbourBoats.Lines(3.9, 1.06, 0.92, 0.72, 0.34);
		k.mat(UpperTiles.HULL_TAR, 0xFFE8D8C0);
		HarbourBoats.skin(k, hull, 0, 0.55, 12, 4, 0, false, null);
		k.mat(UpperTiles.HULL_PAINT, 0xFFF2ECDC);
		HarbourBoats.skin(k, hull, 0.55, 0.78, 12, 2, 0, false, null);
		k.mat(UpperTiles.GILT);
		HarbourBoats.skin(k, hull, 0.78, 0.88, 12, 1, -0.01, false, null);
		k.mat(UpperTiles.HULL_PAINT, 0xFF5F8E86);
		HarbourBoats.skin(k, hull, 0.88, 1, 12, 1, 0, false, null);
		k.mat(HarbourTiles.HULL_INSIDE);
		HarbourBoats.skin(k, hull, 0.86, 1, 12, 1, 0.02, true, null);
		k.mat(UpperTiles.RIB, 0xFFE0D0B8);
		HarbourBoats.gunwale(k, hull, 0.05, 0.045, null);
		HarbourBoats.keel(k, hull, 0.07);
		// The deck.
		k.mat(HarbourTiles.DECK);
		k.surface(1, 10, (a, b) -> {
			Vector3f p = hull.at(1 - b * 0.99, 0.86, 1, 0.01);
			return Kit.p(p.x * (2 * a - 1), p.y, p.z);
		});
		// The stern board with its small windows, the lantern over it.
		k.mat(UpperTiles.GILT);
		k.surface(2, 4, (a, b) -> {
			Vector3f p = hull.at(0, 1 - b * 0.86, 1, 0);
			return Kit.p(p.x * (1 - 2 * a), p.y, p.z);
		});
		Vector3f s = hull.at(0, 0.78, 1, 0);
		k.mat(CommonTiles.LAMP_WARM).bright();

		for (int i = -1; i <= 1; i++) {
			k.box(i * 0.2 - 0.06, s.y - 0.06, s.z - 0.02, i * 0.2 + 0.06, s.y + 0.08, s.z + 0.02, Kit.NORTH);
		}

		k.box(-0.05, s.y + 0.36, s.z - 0.12, 0.05, s.y + 0.5, s.z - 0.02).lit();
		k.mat(UpperTiles.RIB).box(-0.34, s.y + 0.2, s.z, 0.34, s.y + 0.26, s.z + 0.5).box(-0.02, s.y + 0.2, s.z - 0.1, 0.02, s.y + 0.36, s.z);
		// Deck houses, hatch, boats.
		k.mat(CommonTiles.WOOD_BROWN).bev(-0.18, 0.84, -0.95, 0.18, 1.06, -0.55, 0.02).bev(-0.14, 0.74, 0.35, 0.14, 0.96, 0.6, 0.02).bev(-0.12, 0.76, -0.25, 0.12, 0.92, 0.05, 0.02);
		double[] mz = {1.1, 0.12, -0.85};
		double[] mh = {3.1, 3.5, 2.6};

		for (int m = 0; m < 3; m++) {
			double z = mz[m];
			double top = 0.8 + mh[m];
			k.mat(CommonTiles.WOOD_BROWN, 0xFFFFE8C8).bar(0, 0.7, z, 0, top, z - 0.06, 0.04, 0.014, 6);

			for (int y = 0; y < 3; y++) {
				double yy = 1.35 + y * mh[m] * 0.27;
				double w = (0.78 - y * 0.17) * (m == 1 ? 1.1 : m == 0 ? 1.0 : 0.82);
				k.mat(CommonTiles.WOOD_BROWN).bar(-w, yy + mh[m] * 0.24, z + 0.05, w, yy + mh[m] * 0.24, z + 0.05, 0.016, 0.016, 4);
				double low = w * 1.08;
				double h = mh[m] * 0.235;
				k.mat(CommonTiles.CANVAS, 0xFFF6EEDC).both(true);
				k.surface(4, 3, (a, b) -> Kit.p((2 * a - 1) * (w + (low - w) * b), yy + h - h * b, z + 0.06 + 0.17 * Math.sin(Math.PI * Math.min(1, b * 0.9 + 0.08)) * (1 - 0.4 * Math.pow(2 * a - 1, 2))));
				k.both(false);
			}

			// Shrouds.
			k.mat(CommonTiles.ROPE, 0xFFC0B090);

			for (int side = -1; side <= 1; side += 2) {
				Vector3f p = hull.at(0.5 + z / 3.9, 1, side, 0);
				k.bar(p.x, p.y, z - 0.18, 0, top - 0.5, z - 0.05, 0.007, 0.005, 3).bar(p.x, p.y, z - 0.02, 0, top - 0.5, z - 0.05, 0.007, 0.005, 3);
			}

			k.mat(UpperTiles.RIBBON, m == 1 ? 0xFFB9553E : 0xFF7FA39B).both(true);
			k.quad(Kit.p(0, top + 0.02, z - 0.08), Kit.p(0, top - 0.1, z - 0.08), Kit.p(0.05, top - 0.12, z - 0.62), Kit.p(0.05, top - 0.03, z - 0.62), 0.03, 0, 0.2, 1).both(false);
		}

		// Bowsprit, stays, jibs.
		Vector3f bow = hull.at(1, 1, 1, 0);
		k.mat(CommonTiles.WOOD_BROWN).bar(0, bow.y - 0.05, bow.z - 0.3, 0, bow.y + 0.42, bow.z + 0.85, 0.03, 0.014, 5);
		k.mat(CommonTiles.ROPE).bar(0, bow.y + 0.42, bow.z + 0.85, 0, 3.7, 1.06, 0.006, 0.006, 3).bar(0, 4.0, 0.08, 0, 2.6, 1.06, 0.006, 0.006, 3).bar(0, 3.2, -0.9, 0, 2.2, 0.1, 0.006, 0.006, 3);
		k.mat(CommonTiles.CANVAS, 0xFFF0E6D0).both(true);
		// (Its fore edge runs along the stay from the bowsprit to the mast.)
		double sy = bow.y + 0.42;
		double sz = bow.z + 0.85;
		k.b.quad(Kit.p(0, sy + 0.9 * (3.7 - sy), sz + 0.9 * (1.06 - sz)), Kit.p(0.12, 1.5, 1.4), Kit.p(0, sy + 0.12 * (3.7 - sy), sz + 0.12 * (1.06 - sz)), Kit.p(0, sy + 0.5 * (3.7 - sy), sz + 0.5 * (1.06 - sz)), 0, 0, 0, 1, 1, 1, 0.6F, 0.4F);
		k.both(false);
		k.mat(HarbourTiles.BRONZE).ball(0, bow.y - 0.02, bow.z + 0.06, 0.07, 0.13, 0.07, 6, 4, -90, 90);
		// The cords.
		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < 4; i++) {
			double x = (i & 1) == 0 ? -0.42 : 0.42;
			double z = i < 2 ? 1.25 : -1.45;
			double up = k.reach(x * 0.3, 4.6, z * 0.55, 0, 1, 0, 8.0);
			k.bar(x, 1.0, z, x * 0.3, up > 0.0 ? 4.6 + up : 7.0, z * 0.55, 0.012, 0.012, 3);
		}
	}

	/**
	 * The tide organ: pipes of bronze, driftwood and long shells in two wings round a window, bellows of sailcloth, keys. 7.4 wide, 5.4 high in
	 * the wings, the middle left open above 1.6. The player sits before it at +z and looks at it.
	 */
	private static void organ(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN).bev(-3.7, 0, -0.5, 3.7, 0.7, 0.25, 0.04);
		k.mat(UpperTiles.GILT).box(-3.7, 0.7, -0.45, 3.7, 0.92, 0.2, Kit.SOUTH | Kit.UP);
		k.mat(UpperTiles.RIB).box(-3.76, 0.92, -0.5, 3.76, 1.0, 0.3);

		for (int side = -1; side <= 1; side += 2) {
			for (int i = 0; i < 8; i++) {
				double x = side * (3.48 - i * 0.27);
				double t = i / 7.0;
				double h = 4.4 - 2.6 * t + 0.5 * Math.sin(t * Math.PI * 1.4);
				double r = 0.125 - 0.045 * t;
				double z = -0.12 + 0.07 * Math.cos(t * 6);
				k.mat(i % 3 == 1 ? UpperTiles.BARK : HarbourTiles.BRONZE, i % 3 == 1 ? 0xFFE8DCC4 : Kit.shade(0xFFFFF0D8, 0.9 + 0.2 * k.r(i + 40)));
				k.latheAt(x, 1.0, z, 9, r * 0.4, 0, r, 0.4, r, h, r * 1.16, h + 0.03, r * 0.8, h + 0.03, r * 0.7, h - 0.2);
				// The mouth.
				k.mat(CommonTiles.PAINT, 0xFF2A2420).box(x - r * 0.5, 1.52, z + r * 0.86, x + r * 0.5, 1.62, z + r * 1.02, Kit.SOUTH);
			}

			// A row of thin ones behind, a carved frame before them.
			for (int i = 0; i < 6; i++) {
				double x = side * (3.36 - i * 0.29);
				k.mat(HarbourTiles.BRONZE, 0xFFD8C8A8).post(x, -0.36, 1.0, 4.9 - 0.42 * i, 0.06, 0.06, 6);
			}

			k.mat(UpperTiles.RIB).beam(side * 3.72, 1.0, -0.1, side * 3.72, 5.3, -0.1, 0.2, 0.5).beam(side * 3.72, 5.25, -0.1, side * 1.4, 3.1, -0.1, 0.2, 0.5);
			k.mat(UpperTiles.GILT).beam(side * 3.72, 5.42, 0.0, side * 1.4, 3.27, 0.0, 0.36, 0.12);
			// Great shells as horns at its ends.
			k.mat(CommonTiles.SHELL).at(side * 3.2, 0.52, 0.24, side * 30, 60, 0).lathe(9, 0.05, -0.06, 0.05, 0, 0.08, 0.2, 0.2, 0.5, 0.36, 0.72, 0.4, 0.78, 0.33, 0.76, 0.12, 0.4).end();
		}

		// The desk: keys in two rows, stops, a book of tides, a lamp.
		k.mat(CommonTiles.WOOD_BROWN).bev(-1.05, 0.7, 0.2, 1.05, 0.95, 0.75, 0.03).box(-1.05, 0.95, 0.15, 1.05, 1.5, 0.3);
		k.mat(HomeTiles.KEYS).onTop(-0.85, 0.42, 0.0, 0.72, 0.956, 0, 0, 1, 1).onTop(0.0, 0.42, 0.85, 0.72, 0.956, 0, 0, 1, 1);
		k.mat(HomeTiles.KEYS).at(0, 1.08, 0.3, 0, 30, 0).onTop(-0.7, 0, 0.0, 0.2, 0, 0, 0, 1, 1).onTop(0.0, 0, 0.7, 0.2, 0, 0, 0, 1, 1).end();

		for (int i = 0; i < 6; i++) {
			double x = (i < 3 ? -0.95 : 0.71) + (i % 3) * 0.12;
			k.mat(CommonTiles.SHELL).ball(x, 1.3, 0.34, 0.035, 5, 3);
		}

		k.mat(HarbourTiles.LEDGER).quad(Kit.p(-0.3, 1.86, 0.2), Kit.p(-0.3, 1.5, 0.3), Kit.p(0.3, 1.5, 0.3), Kit.p(0.3, 1.86, 0.2), 0, 0, 1, 1);
		small(k, -0.6, 1.5, 0.22, 3);
		small(k, 0.62, 1.5, 0.22, 4);

		// The bellows, trodden from the side: a wave wheel of a mill drives them on windy days.
		for (int side = -1; side <= 1; side += 2) {
			k.mat(HomeTiles.BELLOWS).box(side * 1.95 - 0.5, 0.1, 0.25, side * 1.95 + 0.5, 0.62, 0.62);
			k.mat(CommonTiles.WOOD_BROWN).box(side * 1.95 - 0.56, 0.62, 0.22, side * 1.95 + 0.56, 0.7, 0.68).box(side * 1.95 - 0.56, 0.02, 0.22, side * 1.95 + 0.56, 0.1, 0.68);
		}
	}

	/** The altar: a stone with the sea's own marks, on it a bowl of salt, a book, candles; behind it a woman of bronze-green wood lifts THE lamp of the house, 4 high. */
	private static void altar(Kit k) {
		k.mat(CommonTiles.ROCK_SALT).bev(-1.3, 0, -0.1, 1.3, 0.14, 0.95, 0.03).bev(-0.95, 0.14, 0.0, 0.95, 0.9, 0.7, 0.05);
		k.mat(CommonTiles.ROCK_SALT, 0xFFF6EEDC).bev(-1.2, 0.9, -0.1, 1.2, 1.06, 0.82, 0.04);
		k.mat(HomeTiles.LACE).both(true).quad(Kit.p(-0.5, 1.07, 0.83), Kit.p(-0.5, 0.7, 0.85), Kit.p(0.5, 0.7, 0.85), Kit.p(0.5, 1.07, 0.83), 0, 0, 1, 1).onTop(-0.5, -0.05, 0.5, 0.83, 1.066, 0, 0, 1, 1).both(false);
		k.mat(HarbourTiles.BRONZE).latheAt(0, 1.06, 0.38, 12, 0.1, 0, 0.14, 0.03, 0.34, 0.16, 0.36, 0.2, 0.3, 0.17);
		k.mat(CommonTiles.SALT_CRUST).at(0, 1.21, 0.38).lathe(12, 0.3, 0, 0.1, 0.05, 0, 0.06).end();
		k.mat(HarbourTiles.LEDGER).onTop(-0.98, 0.18, -0.5, 0.56, 1.1, 0, 0, 1, 1);
		k.mat(CommonTiles.LEATHER).box(-1.0, 1.06, 0.16, -0.48, 1.095, 0.58);

		for (int i = 0; i < 7; i++) {
			small(k, 0.55 + 0.17 * (i % 4), 1.06, 0.2 + 0.24 * (i / 4) + 0.03 * k.r(i), 50 + i);
		}

		// The figure: robe, breast, head, hair, the raised arms.
		k.at(0, 0, -0.55);
		k.mat(UpperTiles.HULL_PAINT, 0xFF6F9A8C).staves(12, 0.62, 0, 0.56, 0.4, 0.44, 1.3, 0.34, 1.9, 0.3, 2.1);
		k.mat(UpperTiles.HULL_PAINT, 0xFFE2D8C2).staves(10, 0.3, 2.1, 0.34, 2.35, 0.36, 2.55, 0.26, 2.74, 0.1, 2.82, 0.09, 2.92);
		k.mat(UpperTiles.HULL_PAINT, 0xFFF0E0C8).ball(0, 3.1, 0.02, 0.17, 0.215, 0.19, 9, 6, -90, 90);
		k.mat(UpperTiles.HULL_PAINT, 0xFF8A5C3C).ball(0, 3.16, -0.06, 0.205, 0.215, 0.18, 9, 5, -20, 90);
		k.beam(0, 3.0, -0.2, 0, 2.1, -0.4, 0.3, 0.14);
		k.mat(CommonTiles.PAINT, 0xFF4A3A30).box(-0.085, 3.1, 0.196, -0.035, 3.12, 0.214).box(0.035, 3.1, 0.196, 0.085, 3.12, 0.214).box(-0.035, 3.0, 0.2, 0.035, 3.012, 0.216);
		k.mat(UpperTiles.HULL_PAINT, 0xFFE2D8C2);

		for (int s = -1; s <= 1; s += 2) {
			k.bar(s * 0.32, 2.58, 0, s * 0.52, 2.98, 0.22, 0.11, 0.08, 6).bar(s * 0.52, 2.98, 0.22, s * 0.16, 3.62, 0.3, 0.08, 0.055, 6);
		}

		k.mat(UpperTiles.GILT).latheAt(0, 1.86, 0, 12, 0.36, 0, 0.35, 0.16);
		// The lamp.
		k.mat(HarbourTiles.BRONZE).at(0, 3.62, 0.3).lathe(8, 0.2, 0, 0.3, 0.05, 0.3, 0.12, 0.24, 0.14).lathe(8, 0.25, 0.72, 0.34, 0.74, 0.3, 0.8, 0.1, 1.05, 0.04, 1.06, 0.04, 1.16, 0, 1.17);

		for (int i = 0; i < 4; i++) {
			double a = Math.PI * (i + 0.5) / 2;
			k.post(Math.cos(a) * 0.25, Math.sin(a) * 0.25, 0.12, 0.74, 0.018, 0.018, 4);
		}

		k.mat(CommonTiles.LAMP_WARM, 0xFFFFF0D0).bright().lathe(8, 0.2, 0.14, 0.22, 0.72).lit();
		k.holo(CommonTiles.GLOW_SPOT, 0xFFC878, 80).both(true);
		k.onSouth(-1.5, -1.05, 1.5, 1.95, 0.05, 0, 0, 1, 1).both(false).lit();
		k.end();

		for (int i = 0; i < 9; i++) {
			// Rays of driftwood behind it.
			double a = Math.PI * (i / 8.0);
			double r1 = 1.5 + 0.35 * (i % 2);
			k.mat(CommonTiles.WOOD_GREY, i % 2 == 0 ? 0xFFFFE8C0 : 0xFFE0D8C8);
			k.beam(Math.cos(a) * 0.55, 4.05 + Math.sin(a) * 0.55, -0.15, Math.cos(a) * r1, 4.05 + Math.sin(a) * r1, -0.25, 0.05, 0.13);
		}

		// The half hoop that holds them, on two poles in the figure's back.
		for (int i = 0; i < 8; i++) {
			double a = Math.PI * i / 8.0;
			double b = Math.PI * (i + 1) / 8.0;
			k.beam(Math.cos(a) * 0.62, 4.05 + Math.sin(a) * 0.62, -0.2, Math.cos(b) * 0.62, 4.05 + Math.sin(b) * 0.62, -0.2, 0.06, 0.07);
		}

		k.beam(-0.62, 4.08, -0.2, -0.16, 2.2, -0.26, 0.06, 0.07).beam(0.62, 4.08, -0.2, 0.16, 2.2, -0.26, 0.06, 0.07);

		k.end();
	}

	/** A bench of ship's timber for four, 2.8 wide, its ends cut like waves; one sits looking to +z. */
	private static void bench(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN, Kit.shade(0xFFFFFFFF, 0.86 + 0.2 * k.r(1)));
		k.board(-1.36, 0.41, -0.2, 1.36, 0.46, 0.02).board(-1.36, 0.41, 0.03, 1.36, 0.46, 0.25).board(-1.36, 0.62, -0.3, 1.36, 0.8, -0.25).board(-1.36, 0.84, -0.33, 1.36, 1.0, -0.28);
		k.mat(UpperTiles.RIB);

		for (int s = -1; s <= 1; s += 2) {
			double x = s * 1.38;
			k.box(x - 0.04, 0, -0.32, x + 0.04, 0.66, 0.28).box(x - 0.04, 0.66, -0.36, x + 0.04, 1.06, -0.18);
			k.mat(UpperTiles.GILT).bar(x - 0.05, 0.72, 0.16, x + 0.05, 0.72, 0.16, 0.13, 0.13, 8);
			k.mat(UpperTiles.RIB);
		}

		k.box(-0.04, 0, -0.26, 0.04, 0.41, 0.2);

		if (k.r(2) < 0.5) {
			k.mat(HomeTiles.CUSHION, k.pick(3, Kit.CLOTHS)).bev(-1.0 + k.r(4), 0.46, -0.18, -0.6 + k.r(4), 0.52, 0.2, 0.02);
		}

		if (k.r(5) < 0.45) {
			k.mat(HomeTiles.BOOK_COVER, k.pick(6, 0xFF7FA39B, 0xFFB9654A, 0xFF6F8296)).box(0.4 + 0.4 * k.r(7), 0.46, -0.06, 0.56 + 0.4 * k.r(7), 0.5, 0.16);
		}

		if (k.r(8) < 0.2) {
			small(k, 1.1, 0.46, 0.1, 9);
		}
	}

	/** The tide rose, 6 x 6, inlaid in the floor (foot: its middle). */
	private static void rose(Kit k) {
		k.mat(UpperTiles.ROSE_QUARTER);
		double y = 0.012;
		double r = 3.0;

		for (int q = 0; q < 4; q++) {
			k.at(0, 0, 0, q * 90).onTop(-r, -r, 0, 0, y, 0, 0, 1, 1).end();
		}
	}

	/** Oda's place: a slanting bench with a half finished board, chisels, shavings. The carver stands at +z. */
	private static void carving(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN).board(-0.95, 0.82, -0.38, 0.95, 0.9, 0.36);

		for (int i = 0; i < 4; i++) {
			double x = (i & 1) == 0 ? -0.86 : 0.86;
			double z = i < 2 ? -0.3 : 0.28;
			k.box(x - 0.05, 0, z - 0.05, x + 0.05, 0.82, z + 0.05);
		}

		k.box(-0.86, 0.22, -0.05, 0.86, 0.28, 0.03).box(-0.9, 0.22, -0.3, -0.82, 0.28, 0.28).box(0.82, 0.22, -0.3, 0.9, 0.28, 0.28);
		k.at(0.1, 0.92, 0.0, 0, 24, 0);
		k.mat(UpperTiles.PLAQUES).b.quad(Kit.p(-0.3, 0.05, -0.3), Kit.p(-0.3, 0.05, 0.3), Kit.p(0.3, 0.05, 0.3), Kit.p(0.3, 0.05, -0.3), 0, 0, 0, 0.5F, 0.5F, 0.5F, 0.5F, 0);
		k.mat(CommonTiles.WOOD_GREY).box(-0.3, 0, -0.3, 0.3, 0.05, 0.3, Kit.SIDES).end();
		k.mat(CommonTiles.WOOD_GREY).box(-0.2, 0.9, -0.3, 0.4, 0.94, -0.2);

		for (int i = 0; i < 5; i++) {
			double z = -0.24 + i * 0.1;
			k.mat(CommonTiles.WOOD_BROWN, 0xFFFFD8A0).bar(-0.86, 0.92, z, -0.68, 0.92, z + 0.02, 0.018, 0.016, 5);
			k.mat(CommonTiles.STEEL).beam(-0.68, 0.915, z + 0.02, -0.5, 0.91, z + 0.03, 0.022, 0.008);
		}

		k.mat(CommonTiles.WOOD_BROWN).bar(0.62, 0.95, 0.1, 0.8, 0.95, 0.2, 0.055, 0.055, 7).bar(0.55, 0.95, 0.22, 0.7, 0.95, 0.15, 0.016, 0.016, 5);
		k.mat(CommonTiles.WOOD_GREY, 0xFFFFE8C0);

		for (int i = 0; i < 14; i++) {
			double x = k.r(60 + i, -0.8, 0.9);
			double z = k.r(80 + i, 0.05, 0.75);
			k.at(x, 0.02, z, 360 * k.r(100 + i)).box(-0.05, 0, -0.012, 0.05, 0.02, 0.012, Kit.STAND).end();
		}

		k.mat(CommonTiles.WOOD_BROWN).box(-0.7, 0.28, -0.2, -0.1, 0.33, 0.2);
		k.mat(UpperTiles.NAMES_C).box(0.0, 0.29, -0.2, 0.42, 0.34, 0.2).box(0.05, 0.34, -0.18, 0.46, 0.39, 0.22);
		small(k, 0.82, 0.9, -0.28, 7);
	}
}
