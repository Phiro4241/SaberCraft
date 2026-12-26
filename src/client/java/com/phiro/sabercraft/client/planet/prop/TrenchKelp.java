package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.DeepTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/**
 * Phase 34: what grew in the deep: the fronds, branches and crowns of the kelp that turned to stone (the light is still in
 * them), polyps, crystals, stalactites; and what the great crabs leave: shells, eggs.
 */
final class TrenchKelp {
	private static final int SHINE = 0xFFB8FFEC;
	/** Greens, blues and a tired gold: no two plants are the same. */
	private static final int[] LEAVES = {0xFFD8F0E4, 0xFFB4DCE4, 0xFFC4E8C4, 0xFFE8E4BC, 0xFFA8CCDC};
	private static final int[] CUPS = {0xFFFFFFFF, 0xFFFFD890, 0xFFFFB0C0, 0xFFD0F0FF};

	private TrenchKelp() {
	}

	static void init() {
		PropModels.add("kelp_frond", Kit.of(TrenchKelp::frond));
		PropModels.add("kelp_hang", Kit.of(TrenchKelp::hang));
		PropModels.add("kelp_branch", Kit.of(TrenchKelp::branch));
		PropModels.add("kelp_crown", Kit.of(TrenchKelp::crown));
		PropModels.add("polyps", Kit.of(k -> polyps(k, false)));
		PropModels.add("polyps_wall", Kit.of(k -> polyps(k, true)));
		PropModels.add("crystal", Kit.of(k -> crystal(k, 1.0)));
		PropModels.add("crystal_big", Kit.of(k -> crystal(k, 2.4)));
		PropModels.add("stalactite", Kit.of(k -> stalactite(k, true)));
		PropModels.add("stalagmite", Kit.of(k -> stalactite(k, false)));
		PropModels.add("crab_moult", Kit.of(TrenchKelp::moult));
		PropModels.add("eggs", Kit.of(TrenchKelp::eggs));
	}

	// --- Kelp ----------------------------------------------------------------------------------------------

	/** A line in space by its way from 0 to 1. */
	@FunctionalInterface
	private interface Line {
		Vector3f at(double t);
	}

	/** One leaf along a line, w wide to each side at its widest; {@code flat}: which way it is broad. */
	private static void blade(Kit k, Line line, Vector3f flat, double w, int steps, int colour, int shine) {
		k.both(true).mat(DeepTiles.KELP_BLADE, colour).scale(0);
		k.surface(1, steps, (a, b) -> side(line, flat, w, a, b, 0));
		k.b.twoSided(false);

		if (shine > 0) {
			for (int s = -1; s <= 1; s += 2) {
				int sign = s;
				k.holo(DeepTiles.KELP_SHINE, SHINE, shine).scale(0);
				k.surface(1, steps, (a, b) -> side(line, flat, w, sign > 0 ? a : 1 - a, b, sign * 0.012));
			}
		}

		k.both(false).lit();
	}

	private static Vector3f side(Line line, Vector3f flat, double w, float a, float b, double off) {
		Vector3f p = line.at(b);
		Vector3f q = line.at(Math.min(1.0, b + 0.02));
		Vector3f o = line.at(Math.max(0.0, b - 0.02));
		Vector3f dir = new Vector3f(q).sub(o).normalize();
		Vector3f n = new Vector3f(flat).cross(dir).normalize();
		double c = (a - 0.5) * 2 * w;
		// (A leaf is folded a little along its midrib.)
		double fold = Math.abs(a - 0.5) < 0.1 ? 0 : -0.16 * w;
		return new Vector3f(p).add(new Vector3f(flat).mul((float) c)).add(new Vector3f(n).mul((float) (off + fold)));
	}

	/** Leaves standing in a bunch; variants from knee-high to four blocks. */
	private static void frond(Kit k) {
		int n = 4 + k.v % 3;
		double high = 1.2 + (k.v % 5) * 0.72;
		k.mat(DeepTiles.KELP_BARK).rock(0, 0, 0, 0.34, 0.24, 0.30, k.v, true);

		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2 * i / n + k.r(i, -0.4, 0.4);
			double h = high * k.r(i + 10, 0.55, 1.05);
			double out = h * k.r(i + 20, 0.16, 0.42);
			double curl = k.r(i + 30, 0.2, 0.9);
			double cx = Math.cos(a);
			double cz = Math.sin(a);
			blade(k, t -> Kit.p(cx * (0.1 + out * t * t + 0.10 * Math.sin(t * 6 + curl * 5) * t), h * (t - 0.30 * curl * t * t * t), cz * (0.1 + out * t * t)), Kit.p(-cz, 0, cx),
					0.20 + 0.07 * h * k.r(i + 40, 0.7, 1.2), 5, k.pick(i + 50, LEAVES), 150);
		}
	}

	/** Strands that hang from a roof or a branch; the foot of the prop is where they are fixed. Up to seven long. */
	private static void hang(Kit k) {
		int n = 3 + k.v % 3;
		double high = 2.6 + (k.v % 5) * 1.05;

		for (int i = 0; i < n; i++) {
			double x = k.r(i, -0.7, 0.7);
			double z = k.r(i + 10, -0.7, 0.7);
			double h = high * k.r(i + 20, 0.5, 1.0);
			double turn = k.r(i + 30, 0, Math.PI);
			double wave = k.r(i + 40, 0.05, 0.22);
			blade(k, t -> Kit.p(x + Math.cos(turn) * wave * Math.sin(t * 7 + turn), -h * t + 0.05, z + Math.sin(turn) * wave * Math.sin(t * 7 + turn)), Kit.p(-Math.sin(turn), 0, Math.cos(turn)),
					k.r(i + 50, 0.16, 0.34), 7, k.pick(i + 60, LEAVES), 160);
			// They all grow from one place.
			k.mat(DeepTiles.KELP_BARK).bar(0, 0.06, 0, x, 0.03, z, 0.05, 0.03, 5);
		}
	}

	/** A branch out of a trunk towards the south, rising, with leaves along it; three lengths. */
	private static void branch(Kit k) {
		double l = 2.6 + (k.v % 4) * 1.1;
		double up = l * k.r(1, 0.25, 0.7);
		double bend = k.r(2, -0.9, 0.9);
		Line line = t -> Kit.p(bend * Math.sin(t * Math.PI * 0.8), up * t * t + 0.12 * Math.sin(t * 9), l * t - 0.4);
		k.mat(DeepTiles.KELP_BARK).scale(1);
		int n = 5;

		for (int i = 0; i < n; i++) {
			Vector3f a = line.at(i / (double) n);
			Vector3f b = line.at((i + 1) / (double) n);
			double r = 0.34 * (1 - 0.72 * i / n);
			k.bar(a.x, a.y, a.z, b.x, b.y, b.z, r, 0.34 * (1 - 0.72 * (i + 1) / n), 7);
		}

		// A swelling (it once held the plant up in the water), with light in it.
		Vector3f knot = line.at(0.58);
		k.mat(DeepTiles.KELP_BARK, 0xFFE8FFF0).ball(knot.x, knot.y - 0.05, knot.z, 0.34, 0.30, 0.42, 8, 5, -90, 90);
		k.holo(DeepTiles.HALO_SPOT, 0xFF78E8D0, 120).both(true).at(knot.x, knot.y, knot.z, 45).onSouth(-0.9, -0.9, 0.9, 0.9, 0, 0, 0, 1, 1).onEast(-0.9, -0.9, 0.9, 0.9, 0, 0, 0, 1, 1).end().both(false).lit();

		for (int i = 0; i < 6; i++) {
			Vector3f at = line.at(0.30 + i * 0.14);
			double way = (i % 2 == 0 ? 1 : -1) * k.r(i + 10, 0.5, 1.1);
			double h = k.r(i + 20, 1.3, 2.8);
			double drop = k.r(i + 30, 0.6, 1.0);
			blade(k, t -> Kit.p(at.x + way * h * 0.55 * Math.sin(t * 1.6), at.y + h * (0.32 * Math.sin(t * Math.PI * 0.62) - drop * t * t), at.z + h * 0.35 * t), Kit.p(-0.30 * Math.signum(way), 0, 0.95), k.r(i + 40, 0.34, 0.58),
					6, k.pick(i + 50, LEAVES), 165);
		}
	}

	/** The top of a great plant: many leaves that rise a little and then hang down round the stem, as when the water left. */
	private static void crown(Kit k) {
		int n = 11 + k.v % 4;
		k.mat(DeepTiles.KELP_BARK).lathe(9, 0.95, -0.4, 0.85, 0.2, 1.02, 0.6, 0.7, 1.05, 0.25, 1.3, 0, 1.32);

		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2 * i / n + k.r(i, -0.4, 0.4);
			double l = k.r(i + 10, 1.5, 3.9);
			double high = k.r(i + 20, 0.5, 2.0);
			double drop = k.r(i + 30, 3.2, 7.6);
			double sway = k.r(i + 60, -0.5, 0.5);
			double cx = Math.cos(a);
			double cz = Math.sin(a);
			blade(k, t -> {
				double out = 0.35 + l * Math.pow(Math.sin(Math.min(1.0, t * 1.5) * Math.PI / 2), 0.8) + 0.22 * Math.sin(t * 8 + sway * 6) * t;
				double y = 0.6 + high * Math.sin(Math.min(1.0, t * 2.6) * Math.PI * 0.72) - drop * Math.pow(Math.max(0.0, t - 0.16) / 0.84, 1.25);
				return Kit.p(cx * out - cz * sway * t, y, cz * out + cx * sway * t);
			}, Kit.p(-cz, 0, cx), k.r(i + 40, 0.32, 0.56), 9, k.pick(i + 50, LEAVES), 165);
		}

		k.holo(DeepTiles.HALO_SPOT, 0xFF78E8D0, 110).both(true).onTop(-2.4, -2.4, 2.4, 2.4, 1.2, 0, 0, 1, 1).both(false).lit();
	}

	// --- Small life, stones ----------------------------------------------------------------------------------

	private static void polyps(Kit k, boolean wall) {
		if (wall) {
			// (Its back on z = -0.5, as all that hangs on walls.)
			k.at(0, 0.5, -0.5, 0, 90, 0);
		}

		int colour = k.pick(1, CUPS);
		int n = 8 + k.v % 5;

		if (wall) {
			// The crust they grow from.
			k.mat(DeepTiles.KELP_BARK, Kit.mix(0xFFC8C0B8, colour, 0.25)).heap(0, -0.02, 0, 0.66, 0.08, 0.66, k.v, 0.5);
		}

		for (int i = 0; i < n; i++) {
			double a = k.r(i, 0, Math.PI * 2);
			double r = Math.sqrt(k.r(i + 20, 0, 1)) * 0.62;
			double s = k.r(i + 40, 0.07, 0.17) * (1.25 - r);
			double h = s * k.r(i + 60, 1.2, 3.0);
			double x = Math.cos(a) * r;
			double z = Math.sin(a) * r;
			double y = wall ? 0.0 : k.low(x, z, s * 0.6);

			if (!wall && !k.grounded(x, z)) {
				continue;
			}

			k.mat(DeepTiles.KELP_BARK, Kit.mix(0xFFFFFFFF, colour, 0.5)).latheAt(x, y - 0.01, z, 6, s * 0.8, 0, s * 0.6, h * 0.5, s, h * 0.86, s * 0.86, h);
			k.mat(DeepTiles.GOLD_LIGHT, Kit.mix(colour == 0xFFFFFFFF ? 0xFF7CF4DC : colour, 0xFFFFFFFF, 0.25)).bright().disc(x, y + h - 0.004, z, s * 0.84, 6, true).lit();
		}

		k.holo(DeepTiles.HALO_SPOT, colour == 0xFFFFFFFF ? 0xFF58D8C4 : colour, 130).onTop(-1.3, -1.3, 1.3, 1.3, 0.04, 0, 0, 1, 1);
		k.lit();

		if (wall) {
			k.end();
		}
	}

	/** Six-sided crystals in a bunch. */
	private static void crystal(Kit k, double size) {
		int n = 5 + k.v % 3;
		int tint = k.v % 4 == 3 ? 0xFFE8CCE8 : 0xFFA8E8E4;

		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2 * i / n + k.r(i, -0.4, 0.4);
			double h = size * (i == 0 ? 1.0 : k.r(i + 10, 0.4, 0.8));
			double r = h * 0.13;
			double lean = i == 0 ? k.r(3, 0, 8) : k.r(i + 20, 12, 38);
			double o = i == 0 ? 0 : size * 0.14;
			k.at(Math.cos(a) * o, -0.06, Math.sin(a) * o, 90 - Math.toDegrees(a), lean, 0);
			k.mat(DeepTiles.CRYSTAL, tint).lathe(6, r * 0.8, 0, r, h * 0.3, r * 0.94, h * 0.78, 0.01, h);
			k.holo(DeepTiles.HALO_LINE, 0xFFBFFFF4, 105).both(true).quad(Kit.p(-r * 0.7, h * 0.86, r * 1.02), Kit.p(-r * 0.7, 0.05, r * 1.02), Kit.p(r * 0.2, 0.05, r * 1.02), Kit.p(r * 0.2, h * 0.86, r * 1.02), 0, 0, 1, 1)
					.both(false).lit();
			k.end();
		}

		k.mat(DeepTiles.DEEP_ROCK).rock(0, 0, 0, size * 0.34, size * 0.14, size * 0.30, k.v, true);
		k.holo(DeepTiles.HALO_SPOT, 0xFF6CD8D0, 110).onTop(-size * 1.1, -size * 1.1, size * 1.1, size * 1.1, 0.05, 0, 0, 1, 1).lit();
	}

	/** Stone that drips from a roof (its foot is where it hangs), or stands up from the ground. */
	private static void stalactite(Kit k, boolean down) {
		int n = 2 + k.v % 3;
		double s = down ? -1 : 1;

		for (int i = 0; i < n; i++) {
			double h = (1.0 + (k.v % 5) * 0.85) * (i == 0 ? 1.0 : k.r(i, 0.3, 0.65));
			double r = 0.16 + h * 0.13;
			double x = i == 0 ? 0 : k.r(i + 10, -0.8, 0.8);
			double z = i == 0 ? 0 : k.r(i + 20, -0.8, 0.8);
			k.mat(DeepTiles.DEEP_ROCK, 0xFFE4EAF4);
			double[] rh = {r * 1.35, -0.25, r * 0.92, h * 0.10, r * 0.70, h * 0.32, r * 0.52, h * 0.40, r * 0.40, h * 0.68, r * 0.22, h * 0.78, 0.015, h};

			if (down) {
				double[] turned = new double[rh.length];

				for (int j = 0; j < rh.length; j += 2) {
					turned[j] = rh[rh.length - 2 - j];
					turned[j + 1] = -rh[rh.length - 1 - j];
				}

				rh = turned;
			}

			k.latheAt(x, 0, z, 7, rh);

			if (i == 0 && k.v % 2 == 0) {
				k.holo(DeepTiles.HALO_SPOT, 0xFF7CE8E0, 130).both(true).at(x, s * h, z, 45).onSouth(-0.28, -0.28, 0.28, 0.28, 0, 0, 0, 1, 1).onEast(-0.28, -0.28, 0.28, 0.28, 0, 0, 0, 1, 1).end().both(false).lit();
			}
		}
	}

	// --- Crabs -------------------------------------------------------------------------------------------------

	/** The empty shell of a great crab, cast off, legs beside it. */
	private static void moult(Kit k) {
		boolean over = k.v % 2 == 1;
		k.at(0, over ? 0.95 : 0.15, 0, 0, over ? 158 : 8, 6);
		k.mat(DeepTiles.CRAB_SHELL).both(true).surface(12, 5, (a, b) -> {
			double lon = -a * Math.PI * 2;
			double lat = Math.PI / 2 * (1 - b);
			double knob = 1 + 0.07 * Math.sin(lon * 5) * Math.sin(lat * 6);
			return Kit.p(Math.cos(lon) * Math.cos(lat) * 1.35 * knob, Math.sin(lat) * 1.05 * knob, Math.sin(lon) * Math.cos(lat) * 1.08 * knob);
		}, (i, j) -> j == 4 && (i * 7 + k.v) % 5 == 0).both(false);
		k.end();

		for (int i = 0; i < 4; i++) {
			double a = Math.toRadians(40 + i * 80 + k.r(i, -20, 20));
			double x = Math.cos(a) * 1.7;
			double z = Math.sin(a) * 1.5;
			k.at(x, 0.12 + k.low(x, z, 0.4), z, k.r(i + 5, 0, 360)).mat(DeepTiles.CRAB_SHELL, 0xFFE0DCC8);
			k.bar(-0.6, 0, 0, 0.1, 0.14, 0.1, 0.15, 0.11, 6).bar(0.1, 0.14, 0.1, 0.8, -0.06, -0.05, 0.12, 0.02, 6).end();
		}
	}

	/** Eggs in a hollow of silt and shells; something in them shines and waits. */
	private static void eggs(Kit k) {
		int n = 5 + k.v % 4;
		k.mat(CommonTiles.RUBBLE, 0xFF9CA4AC).heap(0, 0, 0, 1.25, 0.22, 1.15, k.v, 0.5);

		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2 * i / (n - 1) + k.r(i, -0.2, 0.2);
			double r = i == 0 ? 0 : k.r(i + 10, 0.5, 0.8);
			double s = k.r(i + 20, 0.24, 0.36);
			k.at(Math.cos(a) * r, 0.14 + s * 0.8, Math.sin(a) * r, k.r(i + 30, 0, 360), k.r(i + 40, -22, 22), k.r(i + 50, -22, 22));
			k.mat(DeepTiles.EGG, Kit.shade(0xFFFFF4E0, k.r(i + 60, 0.85, 1.05))).ball(0, 0, 0, s, s * 1.3, s, 9, 6, -90, 90);
			k.holo(DeepTiles.HALO_SPOT, 0xFFFFC070, 115).both(true).onSouth(-s * 1.7, -s * 1.9, s * 1.7, s * 1.9, 0, 0, 0, 1, 1).onEast(-s * 1.7, -s * 1.9, s * 1.7, s * 1.9, 0, 0, 0, 1, 1).both(false).lit();
			k.end();
		}
	}
}
