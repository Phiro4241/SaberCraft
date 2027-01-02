package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.tiles.OutpostsTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.area.ribs.Leviathan;

/** Phase 34: the bones of the great skeleton, drawn where {@link Leviathan} says (placed unturned). */
final class BoneModels {
	static final int PALE = 0xFFF6EEDC;
	static final int OLD = 0xFFD9CBAE;
	static final int DEEP = 0xFFA89678;

	private BoneModels() {
	}

	static void init() {
		PropModels.add("ribs_rib", Kit.of(BoneModels::rib));
		PropModels.add("ribs_vertebra", Kit.of(BoneModels::vertebra));
	}

	/** Where a cell's prop stands: the middle of the cell the builder chose. */
	static Vector3f local(Vec3 at, Vec3 foot) {
		return Kit.p(at.x - foot.x, at.y - foot.y, at.z - foot.z);
	}

	/** A ring round a point: {@code w} and {@code n} span it. */
	private static Vec3[] ring(Vec3 at, Vec3 w, Vec3 n, double rw, double rn, int count, double rough, int seed) {
		Vec3[] out = new Vec3[count];

		for (int i = 0; i < count; i++) {
			double a = Math.PI * 2 * i / count;
			// Blunt edges, a shallow groove along the flat side.
			double c = Math.cos(a);
			double s = Math.sin(a);
			double k = 1.0 + (Noise.hash(i, seed, 1, 371) - 0.5) * rough - 0.10 * s * s;
			out[i] = at.add(w.scale(c * rw * k)).add(n.scale(s * rn * k));
		}

		return out;
	}

	private static void hull(Kit k, Vec3[][] rings, Vec3 foot, int[] colours, double scale) {
		int count = rings[0].length;
		double run = 0.0;

		for (int j = 0; j + 1 < rings.length; j++) {
			double length = rings[j][0].distanceTo(rings[j + 1][0]) / scale;
			double u0 = run - Math.floor(run);

			if (u0 + length > 1.0) {
				u0 = Math.max(0.0, 1.0 - length);
			}

			run = u0 + length;
			k.mat(OutpostsTiles.BONE_OLD, colours[Math.min(j, colours.length - 1)]);

			for (int i = 0; i < count; i++) {
				int t = (i + 1) % count;
				double v0 = i / (double) count;
				k.quad(local(rings[j + 1][i], foot), local(rings[j][i], foot), local(rings[j][t], foot), local(rings[j + 1][t], foot), Math.min(1, u0 + length), v0, u0, v0 + 1.0 / count);
			}
		}
	}

	private static void rib(Kit k) {
		int piece = k.v % Leviathan.RIB_PIECES;
		int id = k.v / Leviathan.RIB_PIECES;
		int rib = id / 2;
		int side = id % 2 == 0 ? -1 : 1;
		Vec3 foot = Leviathan.ribFoot(rib, side, piece);
		double whole = Leviathan.whole(rib, side);
		double from = piece / (double) Leviathan.RIB_PIECES;
		double to = Math.min(whole, (piece + 1.0) / Leviathan.RIB_PIECES);
		int steps = 7;
		int count = 10;
		Vec3[][] rings = new Vec3[steps + 1][];
		int[] colours = new int[steps];

		for (int j = 0; j <= steps; j++) {
			double t = Noise.lerp(j / (double) steps, from, to);
			rings[j] = ribRing(rib, side, t, whole, count);

			if (j < steps) {
				float chance = Noise.hash(rib, piece * steps + j, side, 372);
				double low = Noise.smooth(0.72, 1.0, t);
				colours[j] = Kit.shade(Kit.mix(Kit.mix(PALE, OLD, chance * 0.8), DEEP, low * 0.55), 0.95 + chance * 0.06);
			}
		}

		hull(k, rings, foot, colours, 1.6);

		if (whole < 1.0 && to >= whole) {
			// The broken end: rough, spongy.
			Vec3 mid = Leviathan.rib(rib, side, whole - 0.004);
			Vec3[] last = rings[steps];
			k.mat(OutpostsTiles.BONE_BREAK, 0xFFE0D0B4);
			k.b.twoSided(true);

			for (int i = 0; i < count; i++) {
				k.quad(local(mid, foot), local(last[i], foot), local(last[(i + 1) % count], foot), local(mid, foot), 0, 0, 1, 1);
			}

			k.b.twoSided(false);
		}
	}

	private static Vec3[] ribRing(int rib, int side, double t, double whole, int count) {
		Vec3 at = Leviathan.rib(rib, side, t);
		Vec3 along = Leviathan.rib(rib, side, t + 0.01).subtract(Leviathan.rib(rib, side, t - 0.01)).normalize();
		Vec3 way = Leviathan.way(Leviathan.ribAt(rib));
		Vec3 w = way.subtract(along.scale(way.dot(along))).normalize();
		Vec3 n = along.cross(w).scale(side);
		double thick = Leviathan.ribThick(rib, t);
		boolean torn = whole < 1.0 && t > whole - 0.02;
		// The same ring number on both sides of a joint: same bumps.
		return ring(at, w, n, thick * 1.28, thick * 0.80, count, torn ? 0.9 : 0.14, rib * 100 + (int) Math.round(t * 56) + side * 7);
	}

	private static void vertebra(Kit k) {
		double a = k.v * Leviathan.STEP + 1.5;
		Vec3 mid = Leviathan.spine(a);
		Vec3 foot = Leviathan.vertebraFoot(k.v);
		Vec3 way = Leviathan.way(a);
		Vec3 right = Leviathan.right(a);
		Vec3 up = right.cross(way).normalize();
		double r = Leviathan.body(a);
		double half = 1.28;
		int count = 10;
		double[][] form = {{-half, 0.72}, {-half + 0.12, 1.0}, {-half * 0.45, 0.84}, {half * 0.45, 0.84}, {half - 0.12, 1.0}, {half, 0.72}};
		Vec3[][] rings = new Vec3[form.length][];
		int[] colours = new int[form.length - 1];

		for (int j = 0; j < form.length; j++) {
			rings[j] = ring(mid.add(way.scale(form[j][0])), right, up, r * form[j][1], r * form[j][1] * 0.94, count, 0.12, k.v * 10 + j);

			if (j < colours.length) {
				colours[j] = Kit.mix(PALE, OLD, Noise.hash(k.v, j, 3, 373) * 0.8);
			}
		}

		hull(k, rings, foot, colours, 1.8);

		for (int end = 0; end < 2; end++) {
			Vec3[] ring = rings[end == 0 ? 0 : form.length - 1];
			Vec3 cup = mid.add(way.scale((end == 0 ? -1 : 1) * (half - 0.22)));
			k.mat(OutpostsTiles.BONE_BREAK, 0xFFE2DCD2);

			for (int i = 0; i < count; i++) {
				Vec3 p = ring[i];
				Vec3 q = ring[(i + 1) % count];
				k.quad(local(cup, foot), local(end == 0 ? p : q, foot), local(end == 0 ? q : p, foot), local(cup, foot), 0, 0, 0.5, 0.5);
			}
		}

		// The blade on top, leaning back, notched; two short wings.
		double high = Leviathan.blade(k.v);

		if (high > 0.3) {
			Vec3 lean = up.add(way.scale(0.42)).normalize();
			blade(k, foot, mid.add(up.scale(r * 0.8)), lean, way, right, high, r * 0.62, r * 0.42, 0.30, k.v);
		}

		for (int side = -1; side <= 1; side += 2) {
			if (r < 0.6 || Noise.hash(k.v, side, 4, 374) < 0.12) {
				continue;
			}

			Vec3 out = right.scale(side).add(up.scale(0.12)).add(way.scale(0.35)).normalize();
			blade(k, foot, mid.add(right.scale(side * r * 0.8)), out, way, up, r * 0.95, r * 0.46, r * 0.26, 0.24, k.v + 50 * side);
		}
	}

	/** A flat bone that grows out of another: from its root {@code long1} far, tapering. */
	private static void blade(Kit k, Vec3 foot, Vec3 root, Vec3 out, Vec3 way, Vec3 side, double long1, double wide0, double wide1, double thick, int seed) {
		Vec3 w = way.subtract(out.scale(way.dot(out))).normalize();
		Vec3 n = side.subtract(out.scale(side.dot(out))).normalize();
		Vec3[][] rings = new Vec3[4][];
		double[] at = {-0.15, 0.4, 0.92, 1.0};
		double[] wide = {wide0, Noise.lerp(0.5, wide0, wide1), wide1 * 1.15, wide1 * 0.7};
		double[] fat = {thick * 1.5, thick * 0.9, thick * 1.1, thick * 0.5};

		for (int j = 0; j < 4; j++) {
			rings[j] = ring(root.add(out.scale(long1 * at[j])), w, n, wide[j], fat[j], 8, 0.16, seed * 7 + j);
		}

		// Seen from outside whichever way it grows.
		boolean turned = w.cross(n).dot(out) < 0.0;

		if (turned) {
			for (Vec3[] ring : rings) {
				for (int i = 1; i <= 3; i++) {
					Vec3 keep = ring[i];
					ring[i] = ring[8 - i];
					ring[8 - i] = keep;
				}
			}
		}

		int[] colours = {OLD, Kit.mix(PALE, OLD, 0.4), PALE};
		hull(k, rings, foot, colours, 1.6);
		Vec3 tip = root.add(out.scale(long1 * 1.03));
		k.mat(OutpostsTiles.BONE_OLD, PALE);

		for (int i = 0; i < 8; i++) {
			k.quad(local(tip, foot), local(rings[3][i], foot), local(rings[3][(i + 1) % 8], foot), local(tip, foot), 0, 0, 0.4, 0.4);
		}
	}
}
