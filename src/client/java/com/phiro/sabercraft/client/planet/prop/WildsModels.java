package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.DeepTiles;
import com.phiro.sabercraft.client.interior.tiles.WildsTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Noise;
import org.joml.Vector3f;

/** Phase 34: the shapes of {@link com.phiro.sabercraft.planet.prop.WildsProps}: what grows, grew once and lies about in the open land. The wind has always come from the west (it blows towards +x). */
final class WildsModels {
	private WildsModels() {
	}

	static void init() {
		PropModels.add("w_meadow", Kit.of(k -> meadow(k, 21, 2.45)));
		PropModels.add("w_tuft", Kit.of(k -> meadow(k, 5, 0.75)));
		PropModels.add("w_violet", Kit.of(WildsModels::violet));
		PropModels.add("w_reeds", Kit.of(WildsModels::reeds));
		PropModels.add("w_thorn", Kit.of(WildsModels::thorn));
		PropModels.add("w_tree_dead", Kit.of(WildsModels::treeDead));
		PropModels.add("w_tree_fallen", Kit.of(WildsModels::treeFallen));
		PropModels.add("w_tree_salt", Kit.of(WildsModels::treeSalt));
		PropModels.add("w_kelp", Kit.of(WildsModels::kelp));
		PropModels.add("w_fan", Kit.of(WildsModels::fan));
		PropModels.add("w_coral", Kit.of(WildsModels::coral));
		PropModels.add("w_coral_big", Kit.of(WildsModels::coralBig));
		PropModels.add("w_lily", Kit.of(WildsModels::lily));
		PropModels.add("w_lying", Kit.of(WildsModels::lying));
		PropModels.add("w_boots", Kit.of(WildsModels::boots));
		PropModels.add("w_drift", Kit.of(WildsModels::drift));
		PropModels.add("w_stones", Kit.of(WildsModels::stones));
		PropModels.add("w_boulder", Kit.of(WildsModels::boulder));
		WildsThings.init();
	}

	// --- Grass and bushes ------------------------------------------------------------------------------

	/** An upright strip of a growth, its foot through x, z along {@code yaw}; leans with the wind. */
	private static void strip(Kit k, double x, double z, double yaw, double w, double h, double lean, boolean flip) {
		if (!k.grounded(x, z)) {
			// (Over an edge nothing grows.)
			return;
		}

		double a = Math.toRadians(yaw);
		double cx = Math.cos(a) * w / 2;
		double cz = Math.sin(a) * w / 2;
		// (Both its ends stand on the ground, and it grows out of it as high everywhere.)
		double mid = k.ground(x, z);
		double y0 = Math.clamp(k.ground(x - cx, z - cz), mid - 0.55, mid + 0.55);
		double y1 = Math.clamp(k.ground(x + cx, z + cz), mid - 0.55, mid + 0.55);
		k.quad(Kit.p(x - cx + lean, y0 + h, z - cz), Kit.p(x - cx, y0 - 0.1, z - cz), Kit.p(x + cx, y1 - 0.1, z + cz), Kit.p(x + cx + lean, y1 + h, z + cz), flip ? 1 : 0, 0, flip ? 0 : 1, 1);
	}

	/** A patch of the shelf's green. v % 4: 0 short grass, 1 long grass laid over by the wind, 2 heath, 3 flowers. */
	private static void meadow(Kit k, int count, double reach) {
		int kind = k.kind(4);
		int tile = new int[] {WildsTiles.MEADOW, WildsTiles.MEADOW_LONG, WildsTiles.HEATHER, WildsTiles.BLOOM}[kind];
		double h = new double[] {0.62, 1.0, 0.72, 0.78}[kind];
		k.both(true);

		for (int i = 0; i < count; i++) {
			double a = i * 2.4 + k.r(1) * 6.28;
			double d = reach * Math.sqrt((i + 0.4) / count);
			k.mat(tile, Kit.shade(0xFFFFFFFF, 0.84 + 0.26 * k.r(i + 10)));
			strip(k, Math.cos(a) * d, Math.sin(a) * d, k.r(i + 30) * 180, 1.0 + 0.45 * k.r(i + 50), h * (0.78 + 0.44 * k.r(i + 70)), 0.1 + (kind == 1 ? 0.35 : 0.12) * k.r(i + 90), k.r(i + 110) < 0.5);
		}

		k.both(false);
	}

	/** The violet flowers that only grow on old bones. */
	private static void violet(Kit k) {
		k.both(true);

		for (int i = 0; i < 9; i++) {
			double a = i * 2.4 + k.r(1) * 6.28;
			double d = 1.25 * Math.sqrt((i + 0.3) / 9);
			k.mat(WildsTiles.VIOLET, Kit.shade(0xFFFFFFFF, 0.86 + 0.24 * k.r(i + 10)));
			strip(k, Math.cos(a) * d, Math.sin(a) * d, k.r(i + 30) * 180, 1.3, 0.62 * (0.75 + 0.5 * k.r(i + 50)), 0.06, k.r(i + 70) < 0.5);
		}

		k.both(false);
	}

	private static void reeds(Kit k) {
		for (int i = 0; i < 3; i++) {
			double a = i * 2.1 + k.r(1) * 6;
			k.cross(WildsTiles.REEDS, Kit.shade(0xFFFFFFFF, 0.84 + 0.24 * k.r(i + 5)), Math.cos(a) * 0.55, k.low(Math.cos(a) * 0.55, Math.sin(a) * 0.55, 0.4) - 0.1, Math.sin(a) * 0.55, 1.3, 1.5 + 0.7 * k.r(i + 9), 2, k.r(i + 13) * 180);
		}
	}

	private static void thorn(Kit k) {
		double s = 0.9 + 0.5 * k.r(1);
		k.cross(WildsTiles.THORN, Kit.shade(0xFFFFFFFF, 0.86 + 0.2 * k.r(2)), 0, -0.08, 0, 1.7 * s, 1.15 * s, 3, k.r(3) * 180);
		k.cross(WildsTiles.THORN, Kit.shade(0xFFFFFFFF, 0.8), 0.5 * s, k.low(0.5 * s, 0.35 - 0.7 * k.r(4), 0.4) - 0.08, 0.35 - 0.7 * k.r(4), 1.1 * s, 0.75 * s, 2, k.r(5) * 180);
	}

	// --- Trees ----------------------------------------------------------------------------------------------

	/** A branch or stem through points x, y, z, r: one skin over all its bends, the grain along it, open at both ends. */
	private static void limb(Kit k, int segments, double... p) {
		int n = p.length / 4 - 1;
		Vector3f whole = Kit.p(p[n * 4] - p[0], p[n * 4 + 1] - p[1], p[n * 4 + 2] - p[2]).normalize();
		Vector3f side = Math.abs(whole.y) > 0.75 ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
		Vector3f[][] ring = new Vector3f[n + 1][segments + 1];

		for (int i = 0; i <= n; i++) {
			int lo = Math.max(0, i - 1);
			int hi = Math.min(n, i + 1);
			Vector3f way = Kit.p(p[hi * 4] - p[lo * 4], p[hi * 4 + 1] - p[lo * 4 + 1], p[hi * 4 + 2] - p[lo * 4 + 2]).normalize();
			Vector3f u = new Vector3f(way).cross(side).normalize();
			Vector3f w = new Vector3f(u).cross(way);

			for (int j = 0; j <= segments; j++) {
				double turn = Math.PI * 2 * (j % segments) / segments;
				float c = (float) (Math.cos(turn) * p[i * 4 + 3]);
				float d = (float) (Math.sin(turn) * p[i * 4 + 3]);
				ring[i][j] = Kit.p(p[i * 4], p[i * 4 + 1], p[i * 4 + 2]).add(u.x * c + w.x * d, u.y * c + w.y * d, u.z * c + w.z * d);
			}
		}

		for (int i = 0; i < n; i++) {
			float l = Math.min(1.0F, ring[i][0].distance(ring[i + 1][0]));
			float from = (i * 0.37F + 0.2F * (k.v & 3)) % 1.0F * (1.0F - l);
			float wide = (float) Math.min(1.0, Math.PI * 2 * p[i * 4 + 3]);

			for (int j = 0; j < segments; j++) {
				float v0 = wide * j / segments;
				float v1 = wide * (j + 1) / segments;
				k.b.quad(ring[i + 1][j + 1], ring[i][j + 1], ring[i][j], ring[i + 1][j], from + l, v1, from, v1, from, v0, from + l, v0);
			}
		}
	}

	/** A branch through three bends that gives way to the wind, and its twigs. */
	private static void branch(Kit k, int depth, double x, double y, double z, double yaw, double rise, double length, double r, int salt, double wind) {
		int steps = depth == 0 ? 4 : depth == 1 ? 3 : 2;
		double[] at = {x, y, z};
		double[] line = new double[(steps + 1) * 4];
		System.arraycopy(new double[] {x, y, z, r}, 0, line, 0, 4);
		double way = Math.toRadians(yaw);

		for (int i = 0; i < steps; i++) {
			double t = (i + 1.0) / steps;
			double out = Math.cos(rise) * length / steps;
			double up = Math.sin(rise) * length / steps;
			double nx = at[0] + Math.cos(way) * out + wind * t * length / steps + (chance(k, salt, i) - 0.5) * 0.22 * length / steps;
			double ny = at[1] + up * (1.0 - 0.28 * wind * t);
			double nz = at[2] + Math.sin(way) * out + (chance(k, salt, i + 9) - 0.5) * 0.34 * length / steps;
			double r1 = r * (1.0 - (depth == 2 ? 0.95 : 0.78) * (i + 1) / steps);
			System.arraycopy(new double[] {nx, ny, nz, r1}, 0, line, (i + 1) * 4, 4);

			if (depth < 2 && (depth > 0 || i >= 1)) {
				int twigs = depth == 0 ? 2 : 1;

				for (int j = 0; j < twigs; j++) {
					double turn = yaw + (j == 0 ? 1 : -1) * (depth == 0 ? 85 : 45) * (0.6 + 0.8 * chance(k, salt, i * 3 + j + 20)) * (i % 2 == 0 ? 1 : -1);
					branch(k, depth + 1, nx, ny, nz, depth == 0 ? chance(k, salt, i * 5 + j + 40) * 360 : turn, 0.25 + 0.55 * chance(k, salt, i * 3 + j + 30), length * (depth == 0 ? 0.42 : 0.5) * (0.7 + 0.5 * chance(k, salt, i + j + 60)),
							r1 * 0.72, salt * 7 + i * 3 + j + 1, wind * 1.25);
				}
			}

			at[0] = nx;
			at[1] = ny;
			at[2] = nz;
		}

		limb(k, depth == 0 ? 7 : depth == 1 ? 5 : 3, line);
	}

	private static double chance(Kit k, int salt, int i) {
		return Noise.hash(k.v, salt, i, 733);
	}

	/** A tree that died standing in the wind. v % 3: 0 tall, 1 broad, 2 a stump with one arm. */
	private static void treeDead(Kit k) {
		int kind = k.kind(3);
		k.mat(WildsTiles.BLEACHED, Kit.shade(0xFFFFFFFF, 0.86 + 0.16 * k.r(1)));

		if (kind == 2) {
			k.bar(0, -0.2, 0, 0.12, 1.3, 0.05, 0.3, 0.24, 7);
			k.bar(0.12, 1.3, 0.05, 0.4, 1.75, 0.1, 0.24, 0.05, 6);
			branch(k, 1, 0.05, 0.9, 0, k.r(2) * 360, 0.6, 1.9, 0.12, 5, 0.7);
		} else {
			double h = kind == 0 ? 3.9 + 1.2 * k.r(3) : 2.7 + 0.6 * k.r(3);
			branch(k, 0, 0, -0.2, 0, 0, 1.25 + 0.2 * k.r(4), h, 0.27 + 0.05 * k.r(5), 3, kind == 0 ? 0.42 : 0.75);
		}

		roots(k, 5, 0.75, 0.13);
	}

	private static void roots(Kit k, int count, double reach, double r) {
		for (int i = 0; i < count; i++) {
			double a = i * 6.28 / count + k.r(60 + i);
			double d = reach * (0.7 + 0.6 * k.r(70 + i));
			k.bar(Math.cos(a) * 0.1, 0.22, Math.sin(a) * 0.1, Math.cos(a) * d, -0.08, Math.sin(a) * d, r, r * 0.35, 4);
		}
	}

	/** One the wind laid down, its roots in the air. */
	private static void treeFallen(Kit k) {
		k.mat(WildsTiles.BLEACHED, Kit.shade(0xFFFFFFFF, 0.8 + 0.16 * k.r(1)));
		k.bar(-1.6, 0.32, 0, 0.6, 0.3, 0.1, 0.34, 0.25, 7);
		k.bar(0.6, 0.3, 0.1, 2.3, 0.42, -0.15, 0.25, 0.09, 6);
		branch(k, 1, 0.5, 0.35, 0, 60, 0.7, 1.7, 0.12, 6, 0.4);
		branch(k, 1, 1.2, 0.35, 0, -70, 0.4, 1.5, 0.1, 8, 0.4);

		for (int i = 0; i < 9; i++) {
			double a = i * 0.7 + k.r(5);
			double d = 0.7 + 0.5 * k.r(i + 20);
			k.bar(-1.5, 0.35, 0, -1.75 - 0.4 * k.r(i + 40), Math.max(-0.05, 0.4 + Math.sin(a) * d), Math.cos(a) * d, 0.13, 0.03, 4);
		}
	}

	/** An orchard's tree, grown over with salt. */
	private static void treeSalt(Kit k) {
		k.mat(WildsTiles.SALTED);
		double lean = 0.12 * (k.r(1) - 0.3);
		k.bar(0, -0.15, 0, lean, 1.0, 0, 0.19, 0.14, 7);
		int n = 4 + (int) (k.r(2) * 2);
		double tipsX = 0;

		for (int i = 0; i < n; i++) {
			double a = i * 6.28 / n + k.r(3) * 2;
			double out = 0.75 + 0.35 * k.r(i + 10);
			double x1 = lean + Math.cos(a) * out;
			double z1 = Math.sin(a) * out;
			double y1 = 1.6 + 0.45 * k.r(i + 20);
			k.mat(WildsTiles.SALTED).bar(lean, 0.95, 0, x1, y1, z1, 0.1, 0.06, 5);

			for (int j = 0; j < 3; j++) {
				double b = a + (j - 1) * 0.9 + 0.4 * (k.r(i * 3 + j + 30) - 0.5);
				double l = 0.7 + 0.4 * k.r(i * 3 + j + 50);
				double x2 = x1 + Math.cos(b) * l * 0.8;
				double z2 = z1 + Math.sin(b) * l * 0.8;
				double y2 = y1 + l * (0.55 - 0.35 * Math.abs(j - 1));
				k.mat(WildsTiles.SALTED).bar(x1, y1, z1, x2, y2, z2, 0.05, 0.02, 3);
				// Salt hangs from it like blossom.
				k.cross(WildsTiles.ROSETTE, Kit.shade(0xFFFFFFFF, 0.95), (x1 + x2) / 2, (y1 + y2) / 2 - 0.42, (z1 + z2) / 2, 0.85, 0.75, 1, Math.toDegrees(b) + 25 * j);
				tipsX += x2;
			}
		}

		k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, tipsX * 0.01, 0.02, 0, 2.2);
	}

	// --- What the sea left standing ----------------------------------------------------------------------------

	/** A stem of kelp turned to stone while the tide still pulled at it: all of them lean the same way. v % 3: 0 high, 1 half as high, 2 broken off. */
	private static void kelp(Kit k) {
		int kind = k.kind(3);
		double h = kind == 0 ? 6.4 + 1.2 * k.r(1) : kind == 1 ? 3.8 + 1.0 * k.r(1) : 1.5 + 0.8 * k.r(1);
		int n = kind == 0 ? 9 : kind == 1 ? 6 : 3;
		double bend = kind == 2 ? 0.3 : 0.26;
		double[] px = new double[n + 1];
		double[] py = new double[n + 1];
		double[] pz = new double[n + 1];
		double[] stem = new double[(n + 1) * 4];
		int tint = Kit.mix(0xFFFFFFFF, 0xFF9FB8A4, k.r(2) * 0.8);
		k.mat(DeepTiles.KELP_BARK, tint);

		for (int i = 0; i <= n; i++) {
			double t = i / (double) n;
			px[i] = bend * h * t * t + 0.12 * Math.sin(i * 2.1 + k.r(3) * 6);
			py[i] = -0.15 + h * t * (1.0 - 0.1 * t);
			pz[i] = 0.16 * Math.sin(i * 1.7 + k.r(4) * 6);

			System.arraycopy(new double[] {px[i], py[i], pz[i], 0.17 * (1.05 - 0.75 * i / n)}, 0, stem, i * 4, 4);
		}

		limb(k, 6, stem);
		k.rock(0, -0.1, 0, 0.5, 0.34, 0.45, k.v & 63, true);

		for (int i = 1; i <= n; i++) {
			for (int j = 0; j < 2; j++) {
				if (k.r(i * 2 + j + 20) < 0.18) {
					continue;
				}

				double side = (j == 0 ? 1 : -1) * (0.3 + 0.6 * k.r(i * 2 + j + 40));
				double l = (kind == 0 ? 1.9 : 1.4) * (0.7 + 0.5 * k.r(i * 2 + j + 60));
				leaf(k, px[i], py[i], pz[i], 1.0, 0.25 - 0.6 * k.r(i + j * 9 + 80), side, l, 0.42, tint);
			}
		}

		if (kind == 2) {
			leaf(k, 0.2, 0.16, 0.16, 0.9, 0.12, 0.5, 1.3, 0.4, tint);
		}
	}

	/** A stiff leaf from a point into a direction, bending down at its end. */
	private static void leaf(Kit k, double x, double y, double z, double dx, double dy, double dz, double l, double w, int tint) {
		double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
		double ux = dx / d;
		double uy = dy / d;
		double uz = dz / d;
		double sx = -uz;
		double sz = ux;
		k.mat(DeepTiles.KELP_BLADE, tint).both(true);
		Vector3f[] a = new Vector3f[4];
		Vector3f[] b = new Vector3f[4];

		for (int i = 0; i < 4; i++) {
			double t = i / 3.0;
			double drop = 0.32 * l * t * t;
			a[i] = Kit.p(x + ux * l * t - sx * w / 2, y + uy * l * t - drop + 0.1 * Math.sin(t * 5), z + uz * l * t - sz * w / 2);
			b[i] = Kit.p(x + ux * l * t + sx * w / 2, y + uy * l * t - drop - 0.06 * Math.sin(t * 5), z + uz * l * t + sz * w / 2);
		}

		for (int i = 0; i < 3; i++) {
			k.quad(a[i], a[i + 1], b[i + 1], b[i], 0, i / 3.0, 1, (i + 1) / 3.0);
		}

		k.both(false);
	}

	/** The colours that are left in the dead reefs: rose, ochre, dusk violet, bone, faded teal. */
	private static final int[] CORAL = {0xFFD9948C, 0xFFDDB070, 0xFFB08AAE, 0xFFE8DFCC, 0xFF8FB4A8, 0xFFC97C5E};

	/** Sea fans, one behind the other, broadside to the old current. */
	private static void fan(Kit k) {
		int n = 1 + (int) (k.r(1) * 2.6);

		for (int i = 0; i < n; i++) {
			double s = (1.5 + 1.3 * k.r(i + 5)) * (i == 0 ? 1.15 : 0.75);
			double x = (i - (n - 1) / 2.0) * 0.55;
			double z = (k.r(i + 9) - 0.5) * 1.2;
			double bow = 0.16 * s;

			if (n > 1 && !k.grounded(x, z)) {
				continue;
			}

			int c = Kit.shade(CORAL[Math.floorMod(k.v / 3 + i / 2, 5)], 0.92 + 0.14 * k.r(i + 13));
			// (Its stalk, which is behind the middle of the bow, stands on that spot.)
			k.at(x, k.low(x, z, 0.2) - 0.06, z, 90 + 30 * (k.r(i + 17) - 0.5)).at(0, 0, -bow * 1.2).mat(WildsTiles.FAN, c).both(true).scale(0);
			k.surface(4, 1, (a, b) -> Kit.p((a - 0.5) * s, s * 0.98 * (1 - b), bow * Math.sin(a * Math.PI) * (b < 0.5 ? 0.5 : 1.2)));
			k.both(false).mat(WildsTiles.KNOBS, Kit.shade(c, 0.85)).scale(0.4).bar(0, -0.1, bow * 1.2, 0, 0.2 * s, bow * 1.15, 0.05 * s, 0.015, 4);
			k.end().end();
		}
	}

	/** One of the smaller corals. v % 5: 0 brain, 1 staghorn, 2 plates, 3 chimneys, 4 a bit of each. */
	private static void coral(Kit k) {
		int kind = k.kind(5);
		int c = CORAL[Math.floorMod(k.v / 5, CORAL.length)];
		int d = CORAL[Math.floorMod(k.v / 5 + 2, CORAL.length)];

		switch (kind) {
			case 0 -> {
				brain(k, 0, 0, 0.75 + 0.3 * k.r(1), c, 1);
				brain(k, 0.95, 0.4 - 0.9 * k.r(2), 0.42, d, 2);
			}
			case 1 -> stag(k, 0, 0, 1.5 + 0.5 * k.r(1), c, 9, 1);
			case 2 -> plates(k, 0, 0, 1.0, c, 3);
			case 3 -> {
				chimneys(k, 0, 0, 1.0, c, 5);
			}
			default -> {
				brain(k, -0.5, 0.2, 0.45, c, 3);
				stag(k, 0.6, -0.3, 0.95, d, 6, 4);
				chimneys(k, 0.2, 0.8, 0.55, Kit.shade(d, 0.9), 3);
			}
		}
	}

	private static void brain(Kit k, double x, double z, double r, int c, int seed) {
		if (!k.grounded(x, z)) {
			return;
		}

		k.mat(WildsTiles.MAZE, c).scale(0.9);
		k.ball(x, r * 0.28 + k.low(x, z, r * 0.7), z, r, r * 0.82, r * 0.94, r > 1.4 ? 14 : 9, r > 1.4 ? 6 : 4, -28, 90);
		k.scale(1);
	}

	private static void stag(Kit k, double x, double z, double h, int c, int arms, int salt) {
		if (!k.grounded(x, z)) {
			return;
		}

		k.at(0, k.low(x, z, 0.12), 0);

		for (int i = 0; i < arms; i++) {
			double a = i * 2.4 + chance(k, salt, 1) * 6;
			double out = h * (0.25 + 0.4 * chance(k, salt, i + 10));
			double up = h * (0.55 + 0.45 * chance(k, salt, i + 30));
			double mx = x + Math.cos(a) * out * 0.75;
			double mz = z + Math.sin(a) * out * 0.75;
			k.mat(WildsTiles.KNOBS, Kit.shade(c, 0.82 + 0.2 * chance(k, salt, i + 50))).scale(0.5);
			k.bar(x + Math.cos(a) * 0.08, -0.08, z + Math.sin(a) * 0.08, mx, up * 0.5, mz, 0.09, 0.07, 5);
			k.bar(mx, up * 0.5, mz, x + Math.cos(a) * out, up, z + Math.sin(a) * out, 0.07, 0.03, 5);
			k.bar(mx, up * 0.5, mz, mx + Math.cos(a + 1.3) * out * 0.5, up * 0.86, mz + Math.sin(a + 1.3) * out * 0.5, 0.055, 0.02, 4);
		}

		k.scale(1).end();
	}

	/** Round plates over each other on a foot. */
	private static void plates(Kit k, double x, double z, double s, int c, int n) {
		k.mat(WildsTiles.PORES, Kit.shade(c, 0.72)).post(x, z, -0.1, 0.4 * s * n, 0.2 * s, 0.13 * s, 6);

		for (int i = 0; i < n; i++) {
			double r = s * (1.0 - 0.2 * i) * (0.85 + 0.3 * k.r(i + 71));
			double y = s * (0.42 + 0.4 * i);
			double a = i * 2.2 + k.r(75) * 6;
			k.mat(WildsTiles.PORES, Kit.shade(c, 0.88 + 0.08 * i));
			k.at(x + Math.cos(a) * 0.42 * s, y, z + Math.sin(a) * 0.42 * s, 0, 9 * Math.sin(a), -9 * Math.cos(a));
			k.lathe(10, 0.12 * s, -0.16 * s, r * 0.8, -0.03 * s, r, 0.05 * s, r * 0.94, 0.08 * s, 0.0, 0.03 * s).end();
		}
	}

	/** Open chimneys: sponges that stood in the current. */
	private static void chimneys(Kit k, double x, double z, double s, int c, int n) {
		for (int i = 0; i < n; i++) {
			double a = i * 2.4 + k.r(81) * 6;
			double d = i == 0 ? 0 : s * (0.36 + 0.16 * k.r(i + 82));
			double h = s * (0.6 + 1.0 * k.r(i + 87)) * (i == 0 ? 1.3 : 1);
			double r = s * (0.17 + 0.08 * k.r(i + 92));

			if (!k.grounded(x + Math.cos(a) * d, z + Math.sin(a) * d)) {
				continue;
			}

			k.mat(WildsTiles.PORES, Kit.shade(c, 0.84 + 0.22 * k.r(i + 97)));
			k.latheAt(x + Math.cos(a) * d, k.low(x + Math.cos(a) * d, z + Math.sin(a) * d, r * 0.7) - 0.08, z + Math.sin(a) * d, 8, r * 0.7, 0, r * 0.9, h * 0.5, r * 1.18, h, r * 0.82, h * 1.02, r * 0.6, h * 0.7, 0, h * 0.68);
		}
	}

	/** Corals as big as a house's door. v % 3: 0 a table, 1 a brain, 2 a thicket. */
	private static void coralBig(Kit k) {
		int kind = k.kind(3);
		int c = CORAL[Math.floorMod(k.v / 3, CORAL.length)];
		int d = CORAL[Math.floorMod(k.v / 3 + 1, CORAL.length)];

		if (kind == 0) {
			k.mat(WildsTiles.PORES, Kit.shade(c, 0.7)).staves(8, 0.75, -0.2, 0.42, 0.7, 0.4, 1.3, 1.1, 1.95);
			k.mat(WildsTiles.PORES, c).at(0.2, 2.0, 0, 0, 4, 5);
			k.lathe(14, 0.5, -0.24, 2.1, -0.06, 2.45, 0.05, 2.35, 0.17, 1.2, 0.1, 0, 0.06).end();
			k.mat(WildsTiles.PORES, Kit.shade(c, 0.92)).at(-0.9, 1.25, 1.0, 0, -4, 3);
			k.lathe(11, 0.1, -0.3, 0.95, -0.05, 1.2, 0.04, 1.12, 0.12, 0, 0.04).end();
			stagAt(k, 0.6, 2.05, -0.4, 0.8, d, 6);
			brain(k, 1.5, 1.5, 0.5, d, 4);
			chimneys(k, -1.7, -1.2, 0.8, Kit.shade(d, 0.9), 4);
		} else if (kind == 1) {
			brain(k, 0, 0, 1.75, c, 5);
			brain(k, 1.7, 1.0, 0.8, Kit.shade(c, 0.9), 6);
			brain(k, -1.4, 1.5, 0.55, d, 7);
			stag(k, -1.6, -1.1, 1.3, d, 7, 11);
		} else {
			stag(k, 0, 0, 2.9, c, 13, 12);
			stag(k, 1.4, 0.8, 1.8, Kit.shade(c, 0.88), 8, 13);
			stag(k, -1.3, 0.7, 1.6, Kit.mix(c, d, 0.5), 8, 14);
			brain(k, 0.4, 1.7, 0.5, d, 8);
		}
	}

	private static void stagAt(Kit k, double x, double y, double z, double h, int c, int arms) {
		k.at(x, y - k.low(0, 0, 0.12), z);
		stag(k, 0, 0, h, c, arms, 15);
		k.end();
	}

	/** Sea lilies: a stem of discs, a cup, arms like feathers, half closed as they died. */
	private static void lily(Kit k) {
		int n = 2 + (int) (k.r(1) * 3);

		for (int i = 0; i < n; i++) {
			double a = i * 2.4 + k.r(2) * 6;
			double x = Math.cos(a) * 0.5 * (i > 0 ? 1 : 0);
			double z = Math.sin(a) * 0.5 * (i > 0 ? 1 : 0);
			double h = 1.1 + 1.0 * k.r(i + 3);
			int c = Kit.mix(0xFFFFFFFF, CORAL[Math.floorMod(k.v + i, 5)], 0.55);
			double tx = x + 0.3 * h * 0.6;
			k.at(0, k.ground(x, z), 0).mat(WildsTiles.KNOBS, c).scale(0.3).bar(x, -0.1, z, x + 0.05 * h, h * 0.55, z, 0.055, 0.045, 5);
			k.bar(x + 0.05 * h, h * 0.55, z, tx, h, z, 0.045, 0.06, 5).scale(1);
			k.mat(WildsTiles.LILY, c).both(true);

			for (int j = 0; j < 7; j++) {
				double b = j * 6.283 / 7 + i;
				double r = 0.26 + 0.12 * k.r(i * 7 + j + 20);
				double w = 0.19;
				double l = 0.75;
				double cx = Math.cos(b);
				double cz = Math.sin(b);
				k.quad(Kit.p(tx + cx * r - cz * w, h + l, z + cz * r + cx * w), Kit.p(tx + cx * 0.05 - cz * w, h, z + cz * 0.05 + cx * w), Kit.p(tx + cx * 0.05 + cz * w, h, z + cz * 0.05 - cx * w),
						Kit.p(tx + cx * r + cz * w, h + l, z + cz * r - cx * w), 0, 0, 1, 1);
			}

			k.both(false).end();
		}
	}

	// --- Lying about ------------------------------------------------------------------------------------------------

	/** Flat on level ground. v % 8: 0 shells and a sea star, 1 stones, 2 a dried jellyfish, 3 salt roses, 4 tracks, 5 corals on the rock, 6 salt, 7 glass from melted sand. */
	private static void lying(Kit k) {
		int kind = k.kind(8);
		int tile = new int[] {WildsTiles.SHELLS_LYING, WildsTiles.PEBBLES, WildsTiles.JELLY, WildsTiles.ROSETTE, WildsTiles.PRINTS, WildsTiles.CRUST, CommonTiles.SALT_CRUST, WildsTiles.GLASSY}[kind];
		double s = new double[] {1.5, 1.9, 1.1, 1.7, 1.8, 1.9, 2.4, 2.2}[kind] * (0.85 + 0.35 * k.r(1));
		k.at(0, 0, 0, 90 * (int) (k.r(2) * 4) + 20 * (k.r(3) - 0.5)).spot(tile, kind == 1 ? 0xFFA79C8A : 0xFFFFFFFF, 0, 0.022, 0, s).end();

		if (kind == 0) {
			k.mat(CommonTiles.SHELL, k.pick(4, 0xFFF0E0CC, 0xFFE6B8A4, 0xFFD8CCB0)).ball(0.5 - k.r(5), 0.03, 0.5 - k.r(6), 0.13, 0.08, 0.11, 7, 3, 0, 90);
		} else if (kind == 1) {
			k.mat(CommonTiles.ROCK).rock(0.4, 0, 0.2 - 0.5 * k.r(5), 0.2, 0.14, 0.17, k.v & 31, true);
		} else if (kind == 5) {
			brain(k, 0.3, -0.2, 0.17, CORAL[Math.floorMod(k.v / 8, 5)], 1);
		}
	}

	/** Two prints of boots, one step long, walking along z. v % 2: 0 a pair, 1 two left ones. */
	private static void boots(Kit k) {
		for (int foot = 0; foot < 2; foot++) {
			double side = foot == 0 ? 1 : -1;
			double shape = k.kind(2) == 1 ? 1 : side;
			k.at(0.15 * side, 0.02, -0.36 * side, 5 * side + 5 * (k.r(foot) - 0.5));
			k.mat(CommonTiles.PAINT, 0xFF45362C);
			sole(k, shape, 0.0, new double[][] {{-0.055, -0.03}, {0.055, -0.03}, {0.085, 0.07}, {0.08, 0.17}, {0.03, 0.24}, {-0.035, 0.225}, {-0.07, 0.14}, {-0.068, 0.05}});
			sole(k, shape, 0.0, new double[][] {{-0.055, -0.19}, {0.055, -0.19}, {0.062, -0.07}, {-0.06, -0.07}, {-0.062, -0.14}});
			k.mat(CommonTiles.PAINT, 0xFF6E5A4A);

			for (int bar = 0; bar < 3; bar++) {
				double z = 0.03 + bar * 0.065;
				sole(k, shape, 0.003, new double[][] {{-0.045, z}, {0.055, z}, {0.055, z + 0.02}, {-0.045, z + 0.02}});
			}

			k.end();
		}
	}

	private static void sole(Kit k, double side, double y, double[][] line) {
		java.util.List<Vector3f> points = new java.util.ArrayList<>();

		for (double[] p : line) {
			points.add(Kit.p(p[0] * side * 1.25, y, p[1] * 1.25));
		}

		k.poly(points, new Vector3f(0.0F, 1.0F, 0.0F));
	}

	/** The line of the last high water, four blocks of it, along x. */
	private static void drift(Kit k) {
		k.mat(WildsTiles.DRIFT).both(false);

		for (int i = 0; i < 2; i++) {
			double x = -2 + i * 2;
			double z = 0.3 * (k.r(i + 1) - 0.5);
			double y = 0.02 + 0.006 * i;
			boolean flip = k.r(i + 3) < 0.5;
			k.quad(Kit.p(x, y, z - 0.85), Kit.p(x, y, z + 0.85), Kit.p(x + 2.1, y, z + 0.85), Kit.p(x + 2.1, y, z - 0.85), flip ? 1 : 0, 0, flip ? 0 : 1, 1);
		}

		k.mat(WildsTiles.BLEACHED);

		for (int i = 0; i < 5; i++) {
			double x = -1.8 + 3.6 * k.r(i + 10);
			double z = 0.7 * (k.r(i + 20) - 0.5);
			double a = 0.7 * (k.r(i + 30) - 0.5);
			double l = 0.35 + 0.6 * k.r(i + 40);
			double r = 0.035 + 0.06 * k.r(i + 50);
			k.bar(x - Math.cos(a) * l, r * 0.8, z - Math.sin(a) * l, x + Math.cos(a) * l, r * 0.8 + 0.12 * k.r(i + 60), z + Math.sin(a) * l, r, r * 0.6, 5);
		}

		if (k.r(5) < 0.5) {
			// A net's float.
			k.mat(CommonTiles.PAINT, k.pick(6, Kit.TEAL, Kit.RED, Kit.OCHRE)).ball(1.4 * (k.r(7) - 0.5), 0.12, 0.3, 0.14, 7, 5);
		}
	}

	/** A cluster of stones. v % 3: 0 of the shelf, 1 from under the old waterline, 2 of the deep. */
	private static void stones(Kit k) {
		int kind = k.kind(3);
		int tile = new int[] {CommonTiles.ROCK, CommonTiles.ROCK_SALT, DeepTiles.DEEP_ROCK}[kind];
		int n = 3 + (int) (k.r(1) * 3);

		for (int i = 0; i < n; i++) {
			double a = i * 2.4 + k.r(2) * 6;
			double d = i == 0 ? 0 : 0.7 + 0.5 * k.r(i + 3);
			double r = i == 0 ? 0.55 + 0.35 * k.r(4) : 0.2 + 0.28 * k.r(i + 9);

			if (!k.grounded(Math.cos(a) * d, Math.sin(a) * d)) {
				continue;
			}

			k.mat(tile, Kit.shade(kind == 2 ? 0xFFB4B6BC : 0xFFFFFFFF, 0.86 + 0.2 * k.r(i + 15))).at(0, k.low(Math.cos(a) * d, Math.sin(a) * d, r * 0.8), 0);
			crag(k, Math.cos(a) * d, Math.sin(a) * d, r * 1.05, 0.1 + r * (0.85 + 0.6 * k.r(i + 21)), r * (0.8 + 0.4 * k.r(i + 27)), 10 + i);
			k.end();
		}

		if (kind == 0 && k.r(33) < 0.6) {
			k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.6, k.low(0.6, 0.45, 0.3) - 0.05, 0.45, 0.8, 0.65, 2, 40);
		} else if (kind == 1 && k.r(33) < 0.5) {
			brain(k, 0.55, 0.5, 0.2, CORAL[k.v & 3], 2);
		}
	}

	/** A block as high as a man. The same three rocks. */
	private static void boulder(Kit k) {
		int kind = k.kind(3);
		int tile = new int[] {CommonTiles.ROCK, CommonTiles.ROCK_SALT, DeepTiles.DEEP_ROCK}[kind];
		int c = kind == 2 ? 0xFFB4B6BC : 0xFFFFFFFF;
		k.mat(tile, Kit.shade(c, 0.9 + 0.14 * k.r(1)));
		crag(k, 0, 0, 1.35, 1.55 + 0.6 * k.r(2), 1.15, 1);
		k.mat(tile, Kit.shade(c, 0.86));
		crag(k, 1.35, 0.7, 0.7, 0.75, 0.6, 2);
		k.mat(tile, c);
		crag(k, -1.25, 0.8, 0.45, 0.42, 0.5, 3);
	}

	/** A broken block: flat faces, a top of its own, wider below. */
	private static void crag(Kit k, double x, double z, double rx, double h, double rz, int salt) {
		double[] high = {1.0, 0.86, 0.42, 0.0};
		double[] wide = {0.52, 0.8, 1.0, 1.04};
		int n = 8;
		double tilt = 0.24 * (chance(k, salt, 1) - 0.5);
		double turn = chance(k, salt, 2) * 6.28;
		k.surface(n, 3, (a, b) -> cragAt(k, x, z, rx, h, rz, salt, n, tilt, turn, high, wide, Math.round(a * n) % n, Math.round(b * 3)));
		Vector3f mid = Kit.p(x, h * 1.02 - 0.1, z);

		for (int i = 0; i < n; i += 2) {
			k.quad(mid, cragAt(k, x, z, rx, h, rz, salt, n, tilt, turn, high, wide, i, 0), cragAt(k, x, z, rx, h, rz, salt, n, tilt, turn, high, wide, (i + 1) % n, 0),
					cragAt(k, x, z, rx, h, rz, salt, n, tilt, turn, high, wide, (i + 2) % n, 0), 0.1, 0.1, 0.7, 0.7);
		}
	}

	private static Vector3f cragAt(Kit k, double x, double z, double rx, double h, double rz, int salt, int n, double tilt, double turn, double[] high, double[] wide, int i, int j) {
		double lon = turn - Math.PI * 2 * (i + 0.5 * chance(k, salt, i + 5)) / n;
		double out = wide[j] * (0.8 + 0.3 * chance(k, salt, i + 20) + 0.1 * (chance(k, salt, i * 4 + j + 40) - 0.5));
		double cx = Math.cos(lon) * out;
		double cz = Math.sin(lon) * out;
		return Kit.p(x + cx * rx, h * high[j] * (1.0 + (j < 2 ? tilt * cx + 0.1 * (chance(k, salt, i + 60) - 0.5) : 0.0)) - 0.12, z + cz * rz);
	}
}
