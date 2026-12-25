package com.phiro.sabercraft.client.planet.prop;

import java.util.function.BiFunction;
import java.util.function.IntBinaryOperator;

import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.tiles.OutpostsTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.area.ribs.Skull;

/** Phase 34: the great skull ({@link Skull} says where; placed unturned). */
final class SkullModels {
	private SkullModels() {
	}

	static void init() {
		PropModels.add("ribs_skull", Kit.of(SkullModels::skull));
		PropModels.add("ribs_jaw", Kit.of(SkullModels::jaw));
	}

	/** A net of points: a runs to the right, b down as seen from its front; four pieces to a tile of two blocks. */
	private static void sheet(Kit k, int na, int nb, BiFunction<Double, Double, Vector3f> f, IntBinaryOperator colour) {
		Vector3f[][] at = new Vector3f[na + 1][nb + 1];

		for (int i = 0; i <= na; i++) {
			for (int j = 0; j <= nb; j++) {
				at[i][j] = f.apply(i / (double) na, j / (double) nb);
			}
		}

		for (int i = 0; i < na; i++) {
			for (int j = 0; j < nb; j++) {
				k.mat(OutpostsTiles.BONE_OLD, colour.applyAsInt(i, j));
				k.quad(at[i][j], at[i][j + 1], at[i + 1][j + 1], at[i + 1][j], i % 4 / 4.0, j % 4 / 4.0, i % 4 / 4.0 + 0.25, j % 4 / 4.0 + 0.25);
			}
		}
	}

	private static void skull(Kit k) {
		int piece = k.v % 16;
		Vec3 foot = Skull.foot(piece);

		if (piece == 15) {
			crest(k, foot);
		} else if (piece >= 12) {
			roof(k, piece - 12, foot);
		} else {
			face(k, piece % 3, piece / 3 % 2 == 0 ? -1 : 1, piece >= 6, foot);
		}
	}

	private static void face(Kit k, int third, int side, boolean upper, Vec3 foot) {
		double t0 = Skull.CUTS[third];
		double t1 = Skull.CUTS[third + 1];
		double q0 = upper ? Skull.SEAM : 0.0;
		double q1 = upper ? 1.0 : Skull.SEAM;
		int na = 17;
		int nb = upper ? 13 : 12;
		sheet(k, na, nb, (a, b) -> {
			double t = Noise.lerp(side > 0 ? a : 1.0 - a, t0, t1);
			double[] o = Skull.outer(t, Noise.lerp(b, q1, q0));
			return BoneModels.local(Skull.at(t, o[0] * side, o[1]), foot);
		}, (i, j) -> {
			double a = (i + 0.5) / na;
			double t = Noise.lerp(side > 0 ? a : 1.0 - a, t0, t1);
			double q = Noise.lerp((j + 0.5) / nb, q1, q0);
			double deep = Noise.clamp(Skull.hollow(t, q) / 1.6, 0.0, 1.0);
			double stain = Noise.clamp(0.5 - Skull.outer(t, q)[1] / 5.0, 0.0, 0.5) + 0.35 * Noise.hash(i / 2, j / 2, third + side * 7, 341);
			return Kit.shade(Kit.mix(Kit.mix(BoneModels.PALE, BoneModels.OLD, stain), 0xFF3A2C22, deep * 0.86), 0.96 + 0.05 * Noise.hash(i, j, third, 342));
		});

		if (third == 0) {
			// The back of the head.
			Vector3f mid = BoneModels.local(Skull.at(-0.25, 0.0, 5.0), foot);

			for (int j = 0; j < nb; j++) {
				double[] p = Skull.outer(0.0, Noise.lerp(j / (double) nb, q0, q1));
				double[] q = Skull.outer(0.0, Noise.lerp((j + 1.0) / nb, q0, q1));
				Vector3f pp = BoneModels.local(Skull.at(0.0, p[0] * side, p[1]), foot);
				Vector3f qq = BoneModels.local(Skull.at(0.0, q[0] * side, q[1]), foot);
				k.mat(OutpostsTiles.BONE_OLD, BoneModels.DEEP);
				k.quad(mid, side > 0 ? qq : pp, side > 0 ? pp : qq, mid, 0, 0, 0.5, 0.5);
			}
		} else if (third == 2) {
			// The tip.
			double t = Skull.LENGTH;
			Vector3f mid = BoneModels.local(Skull.at(t + 0.35, 0.0, 5.7), foot);

			for (int j = 0; j < nb; j++) {
				double[] p = Skull.outer(t, Noise.lerp(j / (double) nb, q0, q1));
				double[] q = Skull.outer(t, Noise.lerp((j + 1.0) / nb, q0, q1));
				Vector3f pp = BoneModels.local(Skull.at(t, p[0] * side, p[1]), foot);
				Vector3f qq = BoneModels.local(Skull.at(t, q[0] * side, q[1]), foot);
				k.mat(OutpostsTiles.BONE_OLD, BoneModels.OLD);
				k.quad(mid, side > 0 ? pp : qq, side > 0 ? qq : pp, mid, 0, 0, 0.5, 0.5);
			}
		}

		if (!upper) {
			for (int i = 0; i < Skull.TEETH.length; i++) {
				double[] d = Skull.TEETH[i];

				if (d[0] > 0.5 && d[1] >= t0 && d[1] < t1 && !(i == 5 && side > 0)) {
					double[] o = Skull.outer(d[1], 0.03);
					tooth(k, foot, d, side, (o[0] - 0.42) * side, o[1] + 0.35, -1.0, i);
				}
			}
		}
	}

	/** A tooth: bent back a little, brown at its root. */
	private static void tooth(Kit k, Vec3 foot, double[] d, int side, double s, double v, double dir, int seed) {
		int n = 7;
		int steps = 4;
		double l = d[2];
		Vec3[][] rings = new Vec3[steps + 1][n];

		for (int j = 0; j <= steps; j++) {
			double u = j / (double) steps;
			double r = l * 0.19 * (1.0 - u * u * 0.96) + 0.02;
			double back = -l * 0.34 * u * u;
			double out = l * d[3] * (u - 0.8 * u * u) * side;

			for (int i = 0; i < n; i++) {
				double a = Math.PI * 2 * i / n;
				rings[j][i] = Skull.at(d[1] + back + Math.cos(a) * r * 1.15, s + out + Math.sin(a) * r, v + dir * (l + 0.35) * u);
			}
		}

		for (int j = 0; j < steps; j++) {
			for (int i = 0; i < n; i++) {
				int m = (i + 1) % n;
				k.mat(OutpostsTiles.TOOTH, Kit.shade(0xFFFFFFFF, 0.93 + 0.07 * Noise.hash(seed, side, 5, 343)));
				Vector3f a = BoneModels.local(rings[j + 1][i], foot);
				Vector3f b = BoneModels.local(rings[j][i], foot);
				Vector3f c = BoneModels.local(rings[j][m], foot);
				Vector3f e = BoneModels.local(rings[j + 1][m], foot);
				double u0 = i / (double) n;
				double v0 = 1.0 - (j + 1.0) / steps;

				if (dir < 0.0) {
					k.quad(a, b, c, e, u0, v0, u0 + 1.0 / n, v0 + 1.0 / steps);
				} else {
					k.quad(e, c, b, a, u0, v0, u0 + 1.0 / n, v0 + 1.0 / steps);
				}
			}
		}
	}

	private static void roof(Kit k, int third, Vec3 foot) {
		double t0 = third == 0 ? 0.6 : Skull.CUTS[third];
		double t1 = Skull.CUTS[third + 1];
		int na = 14;
		int nb = 17;
		sheet(k, na, nb, (a, b) -> {
			double t = Noise.lerp(b, t0, t1);
			double w = Skull.half(t) * 0.845;
			double s = (a * 2.0 - 1.0) * w;
			// Folds across, a seam along the middle.
			double v = Skull.roof(t, s) + 0.10 * Math.sin(t * 5.2) * (1.0 - Math.abs(a * 2.0 - 1.0)) - 0.16 * Math.exp(-s * s * 5.0);
			return BoneModels.local(Skull.at(t, s, v), foot);
		}, (i, j) -> Kit.shade(Kit.mix(BoneModels.OLD, BoneModels.DEEP, 0.25 + 0.4 * Noise.hash(i / 2, j / 2, third, 344) + 0.35 * Noise.clamp(1.0 - j / 8.0 - third, 0.0, 1.0)), 0.95));
	}

	private static void crest(Kit k, Vec3 foot) {
		for (int i = 0; i < 6; i++) {
			int n = 7;
			int steps = 8;
			Vec3[][] rings = new Vec3[steps + 1][];

			for (int j = 0; j <= steps; j++) {
				double u = j / (double) steps;
				double broken = i == 4 ? 0.62 : 1.0;
				Vec3 at = Skull.crest(i, u * broken);
				Vec3 way = Skull.crest(i, u * broken + 0.02).subtract(Skull.crest(i, u * broken - 0.02)).normalize();
				Vec3 side = Skull.at(0, 1, 0).subtract(Skull.at(0, 0, 0));
				Vec3 back = side.cross(way).normalize();
				double r = 0.30 * (1.0 - 0.78 * u) + 0.03;
				rings[j] = new Vec3[n];

				for (int m = 0; m < n; m++) {
					double a = Math.PI * 2 * m / n;
					rings[j][m] = at.add(side.scale(Math.cos(a) * r * 0.62)).add(back.scale(Math.sin(a) * r * 1.4));
				}
			}

			for (int j = 0; j < steps; j++) {
				for (int m = 0; m < n; m++) {
					int o = (m + 1) % n;
					k.mat(OutpostsTiles.BONE_OLD, Kit.mix(BoneModels.PALE, BoneModels.OLD, Noise.hash(i, j, 1, 345) * 0.7));
					k.b.twoSided(true);
					k.quad(BoneModels.local(rings[j + 1][m], foot), BoneModels.local(rings[j][m], foot), BoneModels.local(rings[j][o], foot), BoneModels.local(rings[j + 1][o], foot), j % 4 / 4.0, m / 8.0,
							j % 4 / 4.0 + 0.25, m / 8.0 + 0.125);
					k.b.twoSided(false);
				}
			}
		}
	}

	private static void jaw(Kit k) {
		int piece = k.v & 3;
		int side = piece < 2 ? -1 : 1;
		boolean front = piece % 2 == 1;
		double t0 = front ? 15.6 : 5.6;
		double t1 = front ? 25.8 : 15.6;
		Vec3 foot = Skull.jawFoot(piece);
		int n = 10;
		sheet(k, 20, n, (a, b) -> {
			double t = Noise.lerp(side > 0 ? a : 1.0 - a, t0, t1);
			double[] c = Skull.jaw(t);
			double[] h = Skull.jawThick(t);
			double end = Math.min(1.0, Math.sqrt(Math.max(0.0, Math.min(t - 5.55, 25.85 - t) / 0.7)));
			double an = (0.25 - b) * Math.PI * 2.0;
			double lump = 1.0 + 0.05 * Math.sin(t * 2.7 + an * 2.0);
			return BoneModels.local(Skull.at(t, (c[0] + Math.cos(an) * h[1] * end * lump) * side, c[1] + Math.sin(an) * h[0] * end * lump + (Math.sin(an) > 0 ? 0.0 : 0.0)), foot);
		}, (i, j) -> Kit.mix(BoneModels.PALE, BoneModels.OLD, 0.15 + 0.6 * Noise.hash(i / 2, j / 2, piece, 346)));

		for (int i = 0; i < Skull.TEETH.length; i++) {
			double[] d = Skull.TEETH[i];

			if (d[0] < 0.5 && d[1] >= t0 && d[1] < t1 && !(i == 12 && side < 0)) {
				double[] c = Skull.jaw(d[1]);
				tooth(k, foot, d, side, (c[0] - 0.05) * side, c[1] + Skull.jawThick(d[1])[0] - 0.3, 1.0, i);
			}
		}
	}
}
