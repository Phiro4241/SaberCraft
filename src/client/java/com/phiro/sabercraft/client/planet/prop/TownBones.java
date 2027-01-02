package com.phiro.sabercraft.client.planet.prop;

import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.area.town.MarketWhale;

/**
 * Phase 34: the whale over the market: ribs, back, skull and jaws, and the sails between them. Ribs and sails are drawn where {@link MarketWhale} says, so they are placed
 * unturned at the points it gives.
 */
final class TownBones {
	private static final int BONE = 0xFFF2E8D6;
	private static final int OLD_BONE = 0xFFDCCFB8;
	/**
	 * The sails, one line for each bay, first the side towards the square, then the other: from and to (0 the ground, 1 the back), two colours, what is wrong with it
	 * (0 whole, 1 patched, 2 a tear, 3 a corner hangs loose); from 9: none there.
	 */
	private static final double[][] SAILS = {
			{0.62, 0.97, 0xFFE8DCC0, 0xFFE8DCC0, 1}, {0.45, 0.93, 0xFFD98A4A, 0xFFEADFC8, 0},
			{0.5, 0.9, 0xFFEFE4CC, 0xFFD9B878, 2}, {0.36, 0.95, 0xFFE9DDC4, 0xFFE9DDC4, 1},
			{0.42, 0.96, 0xFFC96B4A, 0xFFEADFC8, 0}, {0.5, 0.88, 0xFF7FA39B, 0xFFE4DAC2, 3},
			{0.55, 0.92, 0xFFEDE2CA, 0xFFEDE2CA, 1}, {0.4, 0.96, 0xFFDDA45A, 0xFFEFE6D2, 0},
			{0.4, 0.97, 0xFFE2D2B0, 0xFF8FA8A0, 1}, {0.52, 0.9, 0xFFEBE0C8, 0xFFEBE0C8, 2},
			{0.5, 0.94, 0xFFB9654A, 0xFFE8DCC4, 1}, {0.45, 0.96, 0xFFEADEC6, 0xFFD9B878, 0},
			{9, 9, 0, 0, 0}, {0.42, 0.95, 0xFF8FA06C, 0xFFE6DCC4, 1},
			{0.52, 0.95, 0xFFEDE2CC, 0xFFCB7A48, 2}, {9, 9, 0, 0, 0}};

	private TownBones() {
	}

	static void init() {
		PropModels.add("whale_rib", Kit.of(TownBones::rib));
		PropModels.add("whale_sail", Kit.of(TownBones::sail));
		PropModels.add("whale_vertebra", Kit.of(TownBones::vertebra));
		PropModels.add("whale_jaw", Kit.of(TownBones::jaw));
		PropModels.add("whale_skull", Kit.of(TownBones::skull));
	}

	private static Vector3f local(Vec3 at, Vec3 foot) {
		return Kit.p(at.x - foot.x, at.y - foot.y, at.z - foot.z);
	}

	/** One half of a rib: variant = rib x 4, + 2 for the side away from the square, + 1 for the upper half. */
	private static void rib(Kit k) {
		int rib = k.v >> 2;
		int side = (k.v & 2) != 0 ? 1 : -1;
		boolean upper = (k.v & 1) != 0;
		double along = MarketWhale.along(rib);
		Vec3 foot = MarketWhale.ribFoot(rib, side, upper);
		boolean mended = rib == MarketWhale.MENDED && side == 1;
		double t0 = upper ? 0.5 : -0.02;
		double t1 = upper ? 1.0 : 0.5;

		if (mended) {
			t1 = upper ? 1.0 : 0.44;
		}

		int seed = rib * 7 + side;
		Vector3f before = null;

		if (!mended || !upper) {
			boneAlong(k, along, side, t0, t1, foot, seed, upper ? 7 : 8);
		}

		if (mended) {
			// It broke in some storm; a girder from a ship's deck carries on, bolted through the stump.
			k.mat(CommonTiles.RUST);

			for (int i = 0; i <= 5; i++) {
				double t = upper ? 0.5 + 0.5 * i / 5.0 : 0.34 + 0.16 * i / 5.0;
				Vector3f p = local(MarketWhale.arch(along, side, t, 0.02), foot);

				if (before != null) {
					k.beam(before.x, before.y, before.z, p.x, p.y, p.z, 0.34, 0.1);
					k.beam(before.x, before.y - 0.14, before.z, p.x, p.y - 0.14, p.z, 0.08, 0.3);
				}

				before = p;
			}

			if (!upper) {
				Vector3f p = local(MarketWhale.arch(along, side, 0.38, 0), foot);
				k.mat(CommonTiles.STEEL).ball(p.x, p.y, p.z, 0.42, 0.2, 0.42, 9, 4, -60, 60);
				p = local(MarketWhale.arch(along, side, 0.43, 0), foot);
				k.ball(p.x, p.y, p.z, 0.4, 0.18, 0.4, 9, 4, -60, 60);
			}
		}

		if (!upper) {
			// Set in stones long ago; tar and rope against the salt.
			k.mat(CommonTiles.ROCK);

			for (int i = 0; i < 6; i++) {
				double a = Math.PI * 2 * i / 6 + Noise.hash(i, rib, side, 5);
				k.rock(Math.cos(a) * 0.55, 0, Math.sin(a) * 0.55, 0.26, 0.2 + 0.18 * Noise.hash(i, rib, side, 6), 0.24, i + seed * 9, true);
			}

			Vector3f p = local(MarketWhale.arch(along, side, 0.16, 0), foot);
			k.mat(CommonTiles.ROPE);

			for (int i = 0; i < 4; i++) {
				k.hoop(p.x, p.y + i * 0.07, p.z, 0.36, 0.045, 9, 4, 1);
			}

			if (rib % 3 == 1) {
				// Somebody counts something here: notches, and a painted ring.
				p = local(MarketWhale.arch(along, side, 0.24, 0), foot);
				k.mat(CommonTiles.PAINT, rib == 1 ? Kit.RED : Kit.TEAL).ball(p.x, p.y, p.z, 0.36, 0.12, 0.36, 9, 3, -50, 50);
			}
		}
	}

	/** Bone round a piece of an arch. */
	private static void boneAlong(Kit k, double along, int side, double t0, double t1, Vec3 foot, int seed, int pieces) {
		MarketWhale.Spot spot = MarketWhale.at(along);
		Vector3f b0 = Kit.p(spot.tx(), 0, spot.tz());
		k.mat(CommonTiles.BONE, k.r(1) < 0.4 ? OLD_BONE : BONE).scale(1.6).surface(8, pieces, (a, b) -> {
			double t = t1 + (t0 - t1) * b;
			Vector3f p = local(MarketWhale.arch(along, side, t, 0), foot);
			Vector3f q = local(MarketWhale.arch(along, side, t + 0.01, 0), foot);
			Vector3f tangent = new Vector3f(q).sub(p).normalize();
			Vector3f across = new Vector3f(b0);
			Vector3f normal = new Vector3f(tangent).cross(across);
			// The across direction so that the skin looks outwards.
			double wide = 0.36 - 0.1 * t + 0.03 * Math.sin(t * 17 + seed) + (t < 0.03 ? 0.08 : 0);
			double thick = 0.24 - 0.05 * t + 0.02 * Math.sin(t * 11 + seed * 2);
			double lon = Math.PI * 2 * a;
			double wear = 1 + 0.12 * (Noise.hash(Math.round(a * 8) % 8, (int) (t * 40), seed, 9) - 0.5);
			return p.add(across.mul((float) (Math.cos(lon) * wide * wear))).add(normal.mul((float) (-Math.sin(lon) * thick * wear)));
		});
	}

	/** A sail between two ribs, tied at its corners: variant = bay x 2, + 1 for the side away from the square. */
	private static void sail(Kit k) {
		double[] s = SAILS[Math.clamp(k.v, 0, SAILS.length - 1)];

		if (s[0] > 1) {
			return;
		}

		int bay = k.v >> 1;
		int side = (k.v & 1) != 0 ? 1 : -1;
		double from = MarketWhale.along(bay) + 0.25;
		double wide = MarketWhale.every() - 0.5;
		Vec3 foot = MarketWhale.sailFoot(bay, side);
		int kind = (int) s[4];
		int strips = 4;
		double sag = 0.55 + 0.25 * k.r(1);
		k.both(true);

		for (int i = 0; i < strips; i++) {
			int g = i;
			int colour = i % 2 == 0 ? (int) (long) s[2] : (int) (long) s[3];
			k.mat(CommonTiles.CANVAS, colour).scale(1.3);
			k.surface(2, 7, (a, b) -> cloth(s, from, wide, side, foot, (g + a) / strips, b * 0.9, sag, kind), kind == 2 && i == 2 ? (x, y) -> x == 1 && (y == 3 || y == 4) || y == 6 && x == 0 : null);
			// The hem has frayed.
			k.mat(CommonTiles.CANVAS_WORN, colour).surface(1, 1, (a, b) -> cloth(s, from, wide, side, foot, (g + a) / strips, 0.9 + b * 0.1, sag, kind), null, 0, 0.35, 1, 1);
		}

		if (kind == 1) {
			k.mat(CommonTiles.BURLAP, 0xFFD8BE94).surface(2, 2, (a, b) -> {
				Vector3f p = cloth(s, from, wide, side, foot, 0.42 + 0.24 * a, 0.4 + 0.2 * b, sag, kind);
				return p.add(0, 0.025F, 0);
			});
			k.surface(2, 2, (a, b) -> cloth(s, from, wide, side, foot, 0.42 + 0.24 * a, 0.4 + 0.2 * b, sag, kind).add(0, -0.025F, 0));
		}

		k.both(false);
		// Its lashings.
		k.mat(CommonTiles.ROPE);

		for (int c = 0; c < 6; c++) {
			double a = c < 3 ? 0 : 1;
			double b = c % 3 / 2.0;

			if (kind == 3 && c == 5) {
				// This one tore out: the corner hangs, a rope's end swings.
				Vector3f p = cloth(s, from, wide, side, foot, 1, 1, sag, kind);
				k.soft(0.02, 4, p.x, p.y, p.z, p.x + 0.05, p.y - 0.5, p.z, p.x, p.y - 1.1, p.z + 0.05);
				continue;
			}

			Vector3f p = cloth(s, from, wide, side, foot, a, b, sag, kind);
			double t = s[1] + (s[0] - s[1]) * b;
			Vector3f q = local(MarketWhale.arch(from + (a == 0 ? -0.25 : wide + 0.25), side, t, 0.1), foot);
			k.rope(p.x, p.y, p.z, q.x, q.y, q.z, 0.02, 0.022, 2).hoop(q.x, q.y, q.z, 0.3, 0.03, 7, 4, 1);
		}
	}

	private static Vector3f cloth(double[] s, double from, double wide, int side, Vec3 foot, double a, double b, double sag, int kind) {
		// Its edges are drawn in between the lashings.
		double pull = 0.1 * Math.sin(Math.PI * a);
		double t = s[1] - pull * 0.35 + (s[0] + pull * 0.6 - (s[1] - pull * 0.35)) * b;
		double in = sag * Math.sin(Math.PI * a) * (0.35 + 0.65 * Math.sin(Math.PI * Math.min(1, 0.1 + b)));
		double e = 0.12 * Math.sin(Math.PI * b) * (0.5 - a) * 2;
		Vec3 p = MarketWhale.arch(from + (a + e * 0.5) * wide, side, t, 0.28 - in);

		if (kind == 3) {
			double loose = Math.max(0, a + b - 1.25) / 0.75;
			p = p.add(0, -2.2 * loose * loose, 0);
		}

		return local(p, foot);
	}

	/** One of the back's bones, along z, its middle at the origin. */
	private static void vertebra(Kit k) {
		double s = 0.92 + 0.2 * k.r(1);
		int c = k.r(2) < 0.4 ? OLD_BONE : BONE;
		k.size(s).mat(CommonTiles.BONE, c).scale(1.2);
		// The body, thicker at its ends.
		k.at(0, 0, 0, 0, 90, 0).lathe(9, 0.02, -0.92, 0.5, -0.92, 0.56, -0.8, 0.42, -0.45, 0.38, 0, 0.42, 0.45, 0.56, 0.8, 0.5, 0.92, 0.02, 0.92).end();
		k.mat(CommonTiles.BONE, Kit.shade(c, 0.93)).scale(1.0);

		for (int e = -1; e <= 1; e += 2) {
			// The wings to its sides, bent down a little.
			k.beam(e * 0.3, 0.1, 0, e * 1.0, 0.16, -0.12, 0.62, 0.2);
			k.beam(e * 0.95, 0.16, -0.12, e * 1.5, 0.02, -0.3, 0.42, 0.14);
		}

		// The spike on top, worn down where the planks lie.
		k.beam(0, 0.3, 0.05, 0, 0.72, -0.15, 0.16, 0.55);

		if (k.r(3) < 0.35) {
			k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.5, 0.2, 0.2, 0.4, 0.3, 2, 20);
		}
	}

	/** One of the two jaws that make the gate: hung at the middle of its height, the ground 4.4 below. Variant 0: to the right as seen from the square (-x), 1: the other. */
	private static void jaw(Kit k) {
		int e = (k.v & 1) == 0 ? -1 : 1;
		// (Points for the side of +x, relative to the gate's middle, 4.5 over the ground.)
		double[][] line = {{3.6, 5.4, 2.6}, {4.1, 4.2, 1.5}, {4.5, 2.4, 0.4}, {4.7, 0.2, -0.5}, {4.7, -2.0, -0.9}, {4.55, -3.6, -0.9}, {4.5, -4.7, -0.8}};
		k.mat(CommonTiles.BONE, BONE).scale(1.8).surface(9, 12, (a, b) -> {
			double u = b * (line.length - 1);
			int i = Math.min((int) u, line.length - 2);
			double f = u - i;
			double[] p = line[i];
			double[] q = line[i + 1];
			double g = f * f * (3 - 2 * f) * 0.5 + f * 0.5;
			double x = p[0] + (q[0] - p[0]) * g;
			double y = p[1] + (q[1] - p[1]) * f;
			double z = p[2] + (q[2] - p[2]) * g;
			double r = (0.52 - 0.2 * b) * (b < 0.04 ? 0.7 : 1) + 0.03 * Math.sin(b * 23);
			double lon = Math.PI * 2 * a;
			return Kit.p(e * (x - 4.4) + Math.cos(lon) * r * 0.75, y + Math.sin(lon) * r * 0.5 * (1 - b), z - Math.sin(lon) * r * 1.15);
		});
		// Blunt teeth along the inner edge.
		k.mat(CommonTiles.BONE, 0xFFFFF6E4);

		for (int i = 0; i < 7; i++) {
			double y = 3.4 - i * 0.85;
			double z = i < 2 ? 0.9 - i * 0.55 : -0.25 - 0.12 * i;
			double x = e * (4.35 + 0.16 * Math.min(i, 3) - 4.4) - e * 0.12;
			k.bar(x, y, z, x - e * 0.38, y - 0.05, z, 0.13, 0.05, 6);
		}

		k.mat(CommonTiles.IRON).ball(e * 0.12, -2.6, -0.92, 0.48, 0.14, 0.56, 10, 3, -50, 50).ball(e * 0.12, -4.1, -0.85, 0.46, 0.12, 0.54, 10, 3, -50, 50);
		k.mat(CommonTiles.ROCK);

		for (int i = 0; i < 6; i++) {
			double a = Math.PI * 2 * i / 6;
			k.rock(e * 0.1 + Math.cos(a) * 0.6, -4.5, -0.82 + Math.sin(a) * 0.68, 0.3, 0.26, 0.28, i * 3 + e, true);
		}

		// What people tie to a gate for luck.
		k.mat(CommonTiles.ROPE).rope(e * 0.1, -0.6, -0.95, e * 0.1 - e * 0.5, -1.0, -0.9, 0.05, 0.018, 3);
		CommonWild.shell(k, e * 0.1 - e * 0.5, -1.06, -0.9, 0.16);

		for (int i = 0; i < 4; i++) {
			int g = i;
			k.mat(CommonTiles.ROPE).bar(e * (0.2 - 0.06 * g), -1.7 - 0.12 * g, -0.75 - 0.12 * g, e * (-0.24 - 0.06 * g) - 0.1 * e, -1.7 - 0.12 * g, -0.75 - 0.12 * g, 0.012, 0.012, 3);
			k.mat(CommonTiles.CANVAS, Kit.CLOTHS[(i * 3 + (e > 0 ? 1 : 0)) % Kit.CLOTHS.length]).both(true).surface(1, 3, (a, b) -> Kit.p(e * (0.12 - 0.06 * g) - e * 0.36 - a * 0.1 * e,
					-1.7 - 0.12 * g - b * (0.4 + 0.1 * g), -0.75 - 0.12 * g + 0.05 * Math.sin(b * 5 + g))).both(false);
		}
	}

	private static final double[] SKULL_Z = {-3.9, -3.2, -2.0, -0.6, 0.6, 1.7, 2.9, 4.1, 5.2, 6.1, 6.7};
	private static final double[] SKULL_W = {2.5, 3.1, 3.45, 3.5, 3.3, 2.75, 2.1, 1.6, 1.25, 0.85, 0.25};
	private static final double[] SKULL_TOP = {3.6, 4.2, 4.65, 4.6, 4.1, 3.3, 2.65, 2.15, 1.7, 1.25, 0.8};
	private static final double[] SKULL_LOW = {0.35, 0.1, 0.0, 0.0, 0.0, 0.05, 0.15, 0.25, 0.35, 0.45, 0.55};

	private static double lerp(double[] of, double u) {
		int i = Math.min((int) u, of.length - 2);
		return of[i] + (of[i + 1] - of[i]) * (u - i);
	}

	/** A point of the skull: a from its left lower edge (0, +x) over the top to the other (1), b from the back (0) to the snout (1). */
	private static Vector3f skullAt(double a, double b, double in) {
		double u = b * (SKULL_Z.length - 1);
		double w = lerp(SKULL_W, u) - in;
		double top = lerp(SKULL_TOP, u) - in;
		double low = lerp(SKULL_LOW, u);
		double f = Math.PI * a;
		double c = Math.cos(f);
		// A ridge along the top, a brow over the eyes.
		double ridge = 0.16 * Math.exp(-Math.pow((a - 0.5) * 9, 2)) * (b < 0.85 ? 1 : 0);
		double brow = 0.22 * Math.exp(-Math.pow((b - 0.44) * 11, 2)) * Math.exp(-Math.pow((Math.abs(a - 0.5) - 0.27) * 9, 2));
		double x = Math.signum(c) * Math.pow(Math.abs(c), 0.72) * (w + brow);
		double y = low + (top - low) * Math.pow(Math.sin(f), 0.62) + ridge + brow * 0.6;
		return Kit.p(x, y, lerp(SKULL_Z, u));
	}

	/** The holes of the eyes, and a crack behind one of them. */
	private static boolean eye(int i, int j, int na, int nb) {
		double a = (i + 0.5) / na;
		double b = (j + 0.5) / nb;
		double d = Math.hypot((Math.abs(a - 0.5) - 0.32) * 9.5, (b - 0.36) * 12.0);
		return d < 0.95 || a < 0.3 && a > 0.2 && b < 0.18 && b > 0.12;
	}

	/** The skull over the gate: ten long, its snout to +z; hollow behind the eyes. */
	private static void skull(Kit k) {
		int na = 18;
		int nb = 20;
		k.mat(CommonTiles.BONE, BONE).scale(2.0);
		k.surface(na, nb, (a, b) -> skullAt(a, b, 0), (i, j) -> eye(i, j, na, nb));
		k.mat(CommonTiles.BONE, 0xFFB8A88E).scale(2.0);
		k.surface(na, nb, (a, b) -> skullAt(1 - a, b, 0.16), (i, j) -> eye(na - 1 - i, j, na, nb));
		// The palate, seen from below, and the edge at the back.
		k.mat(CommonTiles.BONE, 0xFFD2C4AA).scale(2.0);
		k.surface(4, 16, (a, b) -> {
			Vector3f p = skullAt(0, b, 0);
			return Kit.p(p.x * (2 * a - 1), p.y - 0.18 * Math.sin(Math.PI * a) + 0.08 * Math.sin(b * 40), p.z);
		});
		k.mat(CommonTiles.BONE, OLD_BONE);

		for (int i = 0; i < 14; i++) {
			Vector3f p = skullAt(i / 14.0, 0, 0.08);
			Vector3f q = skullAt((i + 1) / 14.0, 0, 0.08);
			k.beam(p.x, p.y, p.z, q.x, q.y, q.z, 0.2, 0.2);
		}

		// Rims round the eyes; teeth under the snout; two holes to breathe.
		for (int e = -1; e <= 1; e += 2) {
			int n = 12;

			for (int i = 0; i < n; i++) {
				double f = Math.PI * 2 * i / n;
				double g = Math.PI * 2 * (i + 1) / n;
				Vector3f p = skullAt(0.5 + e * (0.32 + Math.cos(f) * 0.11), 0.36 + Math.sin(f) * 0.087, -0.04);
				Vector3f q = skullAt(0.5 + e * (0.32 + Math.cos(g) * 0.11), 0.36 + Math.sin(g) * 0.087, -0.04);
				k.beam(p.x, p.y, p.z, q.x, q.y, q.z, 0.26, 0.26);
			}

			k.mat(CommonTiles.BONE, 0xFFFFF4E0);

			for (int i = 0; i < 9; i++) {
				Vector3f p = skullAt(e > 0 ? 0 : 1, 0.55 + i * 0.045, 0.12);
				k.bar(p.x, p.y + 0.05, p.z, p.x * 0.98, p.y - 0.42 + 0.02 * i, p.z + 0.05, 0.13, 0.04, 6);
			}

			k.mat(CommonTiles.PAINT, 0xFF2A2420).at(e * 0.32, 2.52, 3.35, e * 20, 24, 0).ball(0, 0, 0, 0.16, 0.05, 0.36, 8, 3, 0, 90).end();
			k.mat(CommonTiles.BONE, OLD_BONE);
		}

		// Ropes hold it to its place; grass grows where birds sat.
		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < 2; i++) {
			double b = 0.05 + 0.63 * i;
			double[] at = new double[13 * 3];

			for (int j = 0; j <= 12; j++) {
				Vector3f p = skullAt(j / 12.0, b, -0.05);
				at[j * 3] = p.x;
				at[j * 3 + 1] = p.y;
				at[j * 3 + 2] = p.z;
			}

			k.tube(0.05, 4, false, at);
		}

		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.6, 4.55, -1.6, 0.8, 0.5, 3, 20).cross(CommonTiles.TUFT, 0xFFF0E8D0, -1.0, 4.4, 0.0, 0.6, 0.4, 2, 50).cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.2, 3.1, 2.1, 0.5, 0.3, 2, 70);
		k.spot(CommonTiles.LICHEN, 0xFFFFFFFF, -0.4, 4.86, -1.4, 1.4);
	}
}
