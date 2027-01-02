package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.DeepTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.prop.TrenchProps;

/**
 * Phase 34: things in the Trench that somebody made: the old people's sing-stones, mirrors, bridges of light; the salt
 * miners' lift, the railway's bridge; a diver's gear.
 */
final class TrenchWorks {
	private static final int GOLD = TrenchChoir.GOLD;
	private static final int TEAL = TrenchChoir.TEAL;

	private TrenchWorks() {
	}

	static void init() {
		PropModels.add("sing_stone", Kit.of(k -> stone(k, false)));
		PropModels.add("sing_stone_lit", Kit.of(k -> stone(k, true)));
		PropModels.add("mirror_disc", Kit.of(k -> mirror(k, false)));
		PropModels.add("mirror_disc_lit", Kit.of(k -> mirror(k, true)));
		PropModels.add("light_ray", Kit.of(TrenchWorks::ray));
		PropModels.add("light_bridge", Kit.of(TrenchWorks::bridge));
		PropModels.add("lift_rail", Kit.of(TrenchWorks::liftRail));
		PropModels.add("lift_wheel", Kit.of(TrenchWorks::liftWheel));
		PropModels.add("lift_winch", Kit.of(TrenchWorks::liftWinch));
		PropModels.add("truss_8", Kit.of(TrenchWorks::truss));
		PropModels.add("track_4", Kit.of(TrenchWorks::track));
		PropModels.add("trestle_8", Kit.of(TrenchWorks::trestle));
		PropModels.add("salt_wagon", Kit.of(TrenchWorks::wagon));
		PropModels.add("salt_wagon_hung", Kit.of(TrenchWorks::hung));
		PropModels.add("truss_fallen", Kit.of(TrenchWorks::fallen));
		PropModels.add("dive_bell", Kit.of(TrenchWorks::bell));
		PropModels.add("dive_helmet", Kit.of(TrenchWorks::helmet));
		PropModels.add("dive_suit", Kit.of(TrenchWorks::suit));
		PropModels.add("air_pump", Kit.of(TrenchWorks::pump));
	}

	// --- Stones that sing ------------------------------------------------------------------------------------

	/** A tall stone like a needle: a flat shaft, over it an eye. The higher the deeper it sounds; as many marks as its number. */
	private static void stone(Kit k, boolean lit) {
		int n = Math.floorMod(k.v, 5);
		double h = TrenchProps.stoneHeight(n);
		double neck = h * 0.46;
		double wide = 0.50 + h * 0.055;
		double deep = wide * 0.56;
		double eye = h - neck;
		int steps = 14;
		double[] ring = new double[steps * 3];

		for (int i = 0; i < steps; i++) {
			double a = Math.PI * 2 * i / steps;
			double pinch = 1 - 0.28 * Math.max(0, -Math.cos(a));
			ring[i * 3] = Math.sin(a) * wide * 0.86 * pinch;
			ring[i * 3 + 1] = neck + eye * 0.5 - 0.06 - Math.cos(a) * eye * 0.43;
			ring[i * 3 + 2] = 0;
		}

		if (lit) {
			k.both(true).holo(DeepTiles.HALO_SPOT, GOLD, 150).onSouth(-wide * 0.95, neck + eye * 0.02, wide * 0.95, h, 0, 0, 0, 1, 1);
			k.holo(DeepTiles.HALO_SPOT, 0xFFFFFFFF, 190).onSouth(-wide * 0.36, neck + eye * 0.24, wide * 0.36, neck + eye * 0.74, 0.01, 0, 0, 1, 1);
			k.holo(DeepTiles.HALO_SPOT, GOLD, 110).onSouth(-1.9, h * 0.3, 1.9, h + 1.2, -0.05, 0, 0, 1, 1).both(false).lit();
		} else {
			k.mat(DeepTiles.CHOIR_WORN).bev(-wide - 0.35, 0, -deep - 0.35, wide + 0.35, 0.28, deep + 0.35, 0.06);
			k.mat(DeepTiles.CHOIR, 0xFFF4F0FF).scale(2);
			k.surface(12, 5, (a, b) -> {
				double t = 1 - b;
				double g = -a * Math.PI * 2;
				double r = 1.0 - 0.26 * t + 0.12 * Math.exp(-t * 9);
				return Kit.p(Math.cos(g) * wide * r, 0.26 + t * (neck - 0.2), Math.sin(g) * deep * r);
			});
			k.surface(12, 1, (a, b) -> {
				double g = -a * Math.PI * 2;
				return Kit.p(Math.cos(g) * wide * 0.74 * b, neck + 0.06, Math.sin(g) * deep * 0.74 * b);
			});
			k.mat(DeepTiles.CHOIR, 0xFFF4F0FF).tube(wide * 0.30, 7, true, ring);
			k.mat(DeepTiles.GOLD, 0xFFE0CC9C).at(0, neck + 0.02, 0, 0, 0, 0).surface(12, 1, (a, b) -> {
				double g = -a * Math.PI * 2;
				return Kit.p(Math.cos(g) * wide * 0.80, 0.10 - b * 0.2, Math.sin(g) * deep * 0.86);
			}).end();
		}

		// Lines on both faces, and its number.
		for (int side = 0; side < 2; side++) {
			k.at(0, 0, 0, side * 180);

			for (int i = -1; i <= 1; i++) {
				double x = i * wide * 0.34;
				double z = deep * (0.93 - Math.abs(i) * 0.09);

				if (lit) {
					k.holo(DeepTiles.HALO_LINE, i == 0 ? GOLD : TEAL, 130);
					k.b.quad(Kit.p(x + 0.13, neck, z * 0.80 + 0.05), Kit.p(x + 0.15, 0.5, z + 0.05), Kit.p(x - 0.15, 0.5, z + 0.05), Kit.p(x - 0.13, neck, z * 0.80 + 0.05), 0, 0, 1, 0, 1, 1, 0, 1);
					k.lit().mat(DeepTiles.GOLD_LIGHT, i == 0 ? 0xFFFFF0CC : 0xFFD8FFF4).bright();
				} else {
					k.mat(DeepTiles.GOLD, 0xFFB8A888);
				}

				k.quad(Kit.p(x - 0.028, neck, z * 0.80 + 0.03), Kit.p(x - 0.03, 0.5, z + 0.03), Kit.p(x + 0.03, 0.5, z + 0.03), Kit.p(x + 0.028, neck, z * 0.80 + 0.03), 0, 0, 0.1, 1).lit();
			}

			for (int i = 0; i <= n; i++) {
				k.mat(lit ? DeepTiles.GOLD_LIGHT : DeepTiles.GOLD, lit ? 0xFFFFF0CC : 0xFFE8D8B0);

				if (lit) {
					k.bright();
				}

				double x = (i - n / 2.0) * 0.17;
				k.at(x, 0.15, deep + 0.35, 0, 90, 0).disc(0, 0.006, 0, 0.055, 6, true).end().lit();
			}

			k.end();
		}
	}

	// --- Light -------------------------------------------------------------------------------------------------

	/** A round of polished black stone in a fork that turns on a foot; it looks to the south. Its middle is 1.75 high. */
	private static void mirror(Kit k, boolean lit) {
		k.mat(DeepTiles.CHOIR_WORN).lathe(8, 0.72, 0, 0.66, 0.2, 0.44, 0.28, 0.40, 0.46, 0.50, 0.56, 0, 0.56);
		k.mat(DeepTiles.GOLD, 0xFFD0BC90).latheAt(0, 0.3, 0, 8, 0.43, 0, 0.45, 0.05, 0.42, 0.1);
		k.mat(DeepTiles.CHOIR, 0xFFF4F0FF);

		for (int side = -1; side <= 1; side += 2) {
			k.tube(0.09, 6, false, 0, 0.5, 0, side * 0.6, 0.66, 0, side * 1.03, 1.15, 0, side * 1.12, 1.75, 0);
			k.ball(side * 1.12, 1.78, 0, 0.13, 7, 4);
		}

		k.at(0, 1.75, 0, 0, 90, 0);
		k.mat(DeepTiles.CHOIR_WORN).lathe(14, 0, -0.10, 0.90, -0.10, 0.97, -0.02, 0.95, 0.07, 0.86, 0.08);
		k.end();
		k.mat(DeepTiles.MIRROR_FACE, 0xFFFFFFFF).at(0, 1.75, 0, 0, 90, 0).disc(0, 0.065, 0, 0.87, 14, true).end();
		k.mat(DeepTiles.GOLD, 0xFFD8C49A);

		for (int i = 0; i < 7; i++) {
			double a = Math.PI * 2 * i / 7;
			k.at(Math.sin(a) * 0.92, 1.75 + Math.cos(a) * 0.92, 0.05).box(-0.04, -0.04, 0, 0.04, 0.04, 0.05).end();
		}

		if (lit) {
			k.mat(DeepTiles.GOLD_LIGHT, 0xFFE8FBFF).bright().at(0, 1.75, 0, 0, 90, 0).disc(0, 0.075, 0, 0.80, 14, true).end().lit();
			k.both(true).holo(DeepTiles.HALO_SPOT, 0xFFCDEFFF, 170).onSouth(-1.9, -0.15, 1.9, 3.65, 0.13, 0, 0, 1, 1).both(false).lit();
		}
	}

	/** A ray along the south from its foot, as long as its variant says (1 to 8). */
	private static void ray(Kit k) {
		double l = Math.clamp(k.v & 15, 1, 8);
		int colour = k.v >= 16 ? GOLD : 0xFFC8ECF8;
		k.both(true).holo(DeepTiles.HALO_LINE, colour, 135);

		for (int i = 0; i < 3; i++) {
			k.at(0, 0, 0, 0, 0, i * 60);
			k.b.quad(Kit.p(0, 0.42, 0), Kit.p(0, 0.42, l), Kit.p(0, -0.42, l), Kit.p(0, -0.42, 0), 0, 0, 1, 0, 1, 1, 0, 1);
			k.end();
		}

		k.holo(DeepTiles.GOLD_LIGHT, 0xFFF4FFFF, 225);

		for (int i = 0; i < 2; i++) {
			k.at(0, 0, 0, 0, 0, 30 + i * 90);
			k.b.quad(Kit.p(0, 0.07, 0), Kit.p(0, 0.07, l), Kit.p(0, -0.07, l), Kit.p(0, -0.07, 0), 0, 0, 1, 0, 1, 1, 0, 1);
			k.end();
		}

		k.both(false).lit();
	}

	/** A piece of a way made of light, 3 wide and 4 long (north to south), its top at the foot of the prop. */
	private static void bridge(Kit k) {
		k.holo(DeepTiles.LIGHT_FLOOR, 0xFFBFEAF4, 175).both(true);

		for (int i = 0; i < 2; i++) {
			for (int j = 0; j < 2; j++) {
				k.onTop(-1.5 + i * 1.5, -2 + j * 2, i * 1.5, j * 2, -0.02, i, j, 1 - i, 1 - j);
			}
		}

		for (int side = -1; side <= 1; side += 2) {
			k.holo(DeepTiles.HALO_LINE, GOLD, 170);
			k.b.quad(Kit.p(side * 1.5, 0.22, -2), Kit.p(side * 1.5, 0.22, 2), Kit.p(side * 1.5, -0.34, 2), Kit.p(side * 1.5, -0.34, -2), 0, 0, 1, 0, 1, 1, 0, 1);
			k.holo(DeepTiles.GOLD_LIGHT, 0xFFFFF6DC, 235).box(side * 1.5 - 0.035, -0.05, -2, side * 1.5 + 0.035, 0.02, 2);
		}

		k.both(false).lit();
	}

	// --- The lift ------------------------------------------------------------------------------------------------

	/** Eight blocks of the rails a lift runs on, on a wall (back at z = -0.5). */
	private static void liftRail(Kit k) {
		for (int i = 0; i < 4; i++) {
			k.mat(CommonTiles.WOOD_TAR, Kit.shade(0xFFF0E8E0, k.r(i, 0.8, 1.05))).box(-1.75 + k.r(i + 9, -0.1, 0.1), i * 2 + 0.85, -0.5, 1.75, i * 2 + 1.12, -0.30);
		}

		for (int side = -1; side <= 1; side += 2) {
			k.mat(DeepTiles.RAIL).box(side * 1.2 - 0.09, 0, -0.30, side * 1.2 + 0.09, 8, -0.24).box(side * 1.2 - 0.03, 0, -0.24, side * 1.2 + 0.03, 8, -0.12).box(side * 1.2 - 0.07, 0, -0.12, side * 1.2 + 0.07, 8, -0.05);

			for (int i = 0; i < 4; i++) {
				k.mat(DeepTiles.TRUSS).box(side * 1.2 - 0.2, i * 2 + 0.88, -0.31, side * 1.2 + 0.2, i * 2 + 1.08, -0.25);
			}
		}

		// The rack a tooth wheel climbs on.
		k.mat(DeepTiles.TRUSS, 0xFFB0A8A0).box(-0.12, 0, -0.30, 0.12, 8, -0.22);

		for (int i = 0; i < 20; i++) {
			k.box(-0.09, i * 0.4 + 0.06, -0.22, 0.09, i * 0.4 + 0.24, -0.13, Kit.ALL & ~Kit.NORTH);
		}
	}

	/** A wheel in two bearings on a beam, the rope over it; it stands across (axle along x). */
	private static void liftWheel(Kit k) {
		k.mat(DeepTiles.TRUSS);

		for (int side = -1; side <= 1; side += 2) {
			k.beam(side * 0.42, 0, -0.9, side * 0.42, 1.55, 0, 0.14, 0.2).beam(side * 0.42, 0, 0.9, side * 0.42, 1.55, 0, 0.14, 0.2);
			k.box(side * 0.42 - 0.12, 1.4, -0.2, side * 0.42 + 0.12, 1.75, 0.2);
		}

		k.mat(CommonTiles.RUST, 0xFFC0B0A4).at(-0.56, 1.6, 0, 0, 0, -90).lathe(8, 0.1, 0, 0.1, 1.12, 0, 1.12).end();
		int n = 18;

		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2 * i / n;
			double b = Math.PI * 2 * (i + 1) / n;
			k.mat(DeepTiles.TRUSS, 0xFFD8C8BC);

			for (int side = -1; side <= 1; side += 2) {
				k.both(true).quad(Kit.p(side * 0.15, 1.6 + Math.cos(a) * 1.5, Math.sin(a) * 1.5), Kit.p(side * 0.05, 1.6 + Math.cos(a) * 1.3, Math.sin(a) * 1.3), Kit.p(side * 0.05, 1.6 + Math.cos(b) * 1.3, Math.sin(b) * 1.3),
						Kit.p(side * 0.15, 1.6 + Math.cos(b) * 1.5, Math.sin(b) * 1.5), 0, 0, 0.5, 0.3);
			}

			k.quad(Kit.p(-0.05, 1.6 + Math.cos(a) * 1.3, Math.sin(a) * 1.3), Kit.p(0.05, 1.6 + Math.cos(a) * 1.3, Math.sin(a) * 1.3), Kit.p(0.05, 1.6 + Math.cos(b) * 1.3, Math.sin(b) * 1.3),
					Kit.p(-0.05, 1.6 + Math.cos(b) * 1.3, Math.sin(b) * 1.3), 0, 0, 0.5, 0.1).both(false);
		}

		for (int i = 0; i < 6; i++) {
			double a = Math.PI * i / 6;
			k.mat(DeepTiles.TRUSS).beam(0, 1.6 + Math.cos(a) * 1.32, Math.sin(a) * 1.32, 0, 1.6 - Math.cos(a) * 1.32, -Math.sin(a) * 1.32, 0.07, 0.07);
		}

		k.mat(CommonTiles.RUST, 0xFF8C8884).tube(0.035, 5, false, 0, -0.4, 1.42, 0, 1.6, 1.42, 0, 2.6, 1.0, 0, 3.02, 0, 0, 2.6, -1.0, 0, 1.6, -1.42, 0, 0.2, -1.8);
	}

	/** The winch of a lift: a drum with rope, a great tooth wheel, a brake lever, on a frame 3 wide. */
	private static void liftWinch(Kit k) {
		k.mat(DeepTiles.TRUSS).beam(-1.45, 0.12, -0.8, 1.45, 0.12, -0.8, 0.24, 0.24).beam(-1.45, 0.12, 0.8, 1.45, 0.12, 0.8, 0.24, 0.24);

		for (int side = -1; side <= 1; side += 2) {
			k.beam(side * 1.2, 0.2, -0.8, side * 1.2, 1.15, 0, 0.18, 0.2).beam(side * 1.2, 0.2, 0.8, side * 1.2, 1.15, 0, 0.18, 0.2).box(side * 1.2 - 0.15, 0.95, -0.22, side * 1.2 + 0.15, 1.35, 0.22);
		}

		k.mat(CommonTiles.RUST, 0xFFA8A29C).at(-1.0, 1.15, 0, 0, 0, -90);
		k.lathe(14, 0, 0, 0.78, 0, 0.78, 0.08, 0.5, 0.09).end();
		k.mat(CommonTiles.ROPE, 0xFFB0A088).at(-0.92, 1.15, 0, 0, 0, -90).lathe(14, 0.5, 0, 0.56, 0.1, 0.52, 0.2, 0.57, 0.3, 0.53, 0.4, 0.58, 0.5, 0.52, 0.6, 0.57, 0.7, 0.53, 0.8, 0.57, 0.9, 0.52, 1.0, 0.56, 1.1, 0.5, 1.2).end();
		k.mat(DeepTiles.TRUSS, 0xFFE0C8B8).at(0.36, 1.15, 0, 0, 0, -90).lathe(18, 0.5, -0.02, 0.92, 0, 0.92, 0.14, 0, 0.15).end();

		for (int i = 0; i < 18; i++) {
			double a = Math.PI * 2 * i / 18;
			k.at(0.43, 1.15, 0, 0, i * 20.0, 0).box(-0.07, 0.90, -0.07, 0.07, 1.02, 0.07).end();
		}

		k.mat(CommonTiles.RUST, 0xFF9C8878).at(-1.5, 1.15, 0, 0, 0, -90).lathe(8, 0, 0, 0.09, 0, 0.09, 3.0, 0, 3.0).end();
		k.mat(CommonTiles.WOOD_BROWN, 0xFFF0E4D8).bar(0.95, 0.2, 1.0, 0.95, 1.9, 1.35, 0.05, 0.045, 6).mat(CommonTiles.RUST, Kit.RED).ball(0.95, 1.93, 1.36, 0.09, 6, 4);
	}

	// --- The railway's bridge ----------------------------------------------------------------------------------------

	/** A side of a bridge, eight long (along x) and three high; variant 1: torn off towards the east. */
	private static void truss(Kit k) {
		boolean torn = k.v % 4 == 1;
		double end = torn ? 1.6 : 4;
		k.mat(DeepTiles.TRUSS);
		k.beam(-4, 0.15, 0, torn ? 2.6 : 4, 0.15, 0, 0.3, 0.3).beam(-4, 2.85, 0, end, 2.85, 0, 0.3, 0.26);

		for (int i = 0; i < (torn ? 3 : 4); i++) {
			double x = -4 + i * 2;
			k.beam(x, 0.2, 0, x, 2.8, 0, 0.2, 0.16);
			k.beam(x, 0.25, 0.07, x + 2, 2.75, 0.07, 0.12, 0.08);

			if (!torn || i < 2) {
				k.beam(x, 2.75, -0.07, x + 2, 0.25, -0.07, 0.12, 0.08);
			}

			k.box(x - 0.28, 0, -0.17, x + 0.28, 0.5, -0.15).box(x - 0.28, 0, 0.15, x + 0.28, 0.5, 0.17).box(x - 0.28, 2.5, -0.15, x + 0.28, 3, -0.13).box(x - 0.28, 2.5, 0.13, x + 0.28, 3, 0.15);
		}

		if (torn) {
			// What is left bends down.
			k.beam(1.6, 2.85, 0, 2.7, 2.35, 0.2, 0.28, 0.2).beam(2.7, 2.35, 0.2, 3.2, 1.5, 0.5, 0.24, 0.16);
			k.beam(2.6, 0.15, 0, 3.7, -0.25, -0.1, 0.28, 0.26).beam(3.7, -0.25, -0.1, 4.3, -1.1, -0.3, 0.24, 0.2);
			k.beam(2, 0.2, 0, 2.2, 1.9, -0.3, 0.16, 0.12);
		}
	}

	/** Four blocks of track (along x) on its sleepers; variant 1: its east end torn and bent; 2: sleepers missing. */
	private static void track(Kit k) {
		boolean torn = k.v % 4 == 1;

		for (int i = 0; i < 5; i++) {
			if (k.v % 4 == 2 && i == k.v / 4 % 5 || torn && i == 4) {
				continue;
			}

			double x = -1.6 + i * 0.8;
			k.mat(CommonTiles.WOOD_TAR, Kit.shade(0xFFF0E8E0, k.r(i, 0.8, 1.05))).at(x, torn && i == 3 ? -0.05 : 0, 0, k.r(i + 5, -4, 4), 0, 0).box(-0.14, 0, -1.25, 0.14, 0.12, 1.25).end();
		}

		for (int side = -1; side <= 1; side += 2) {
			double z = side * 0.8;

			if (torn) {
				k.mat(DeepTiles.RAIL).beam(-2, 0.18, z, 0.8, 0.18, z, 0.12, 0.13).beam(0.8, 0.18, z, 2.0, side > 0 ? 0.0 : 0.4, z + 0.1, 0.12, 0.13).beam(2.0, side > 0 ? 0.0 : 0.4, z + 0.1, 3.0, side > 0 ? -0.6 : 0.9, z + 0.35, 0.12, 0.13);
			} else {
				k.mat(DeepTiles.RAIL).box(-2, 0.12, z - 0.09, 2, 0.15, z + 0.09).box(-2, 0.15, z - 0.03, 2, 0.21, z + 0.03).box(-2, 0.21, z - 0.055, 2, 0.26, z + 0.055);
			}
		}
	}

	/** Eight blocks of a tower that carries the bridge, 3.2 square. */
	private static void trestle(Kit k) {
		k.mat(DeepTiles.TRUSS);

		for (int i = 0; i < 4; i++) {
			double x = i == 0 || i == 3 ? -1.5 : 1.5;
			double z = i < 2 ? -1.5 : 1.5;
			double xx = i == 0 || i == 1 ? i == 0 ? 1.5 : 1.5 : i == 2 ? -1.5 : -1.5;
			double zz = i == 0 ? -1.5 : i == 1 ? 1.5 : i == 2 ? 1.5 : -1.5;
			k.beam(x, 0, z, x, 8, z, 0.26, 0.26);

			for (int j = 0; j < 2; j++) {
				k.beam(x, j * 4 + 0.2, z, xx, j * 4 + 0.2, zz, 0.16, 0.18);

				if (k.v % 3 != 1 || i != 2) {
					k.beam(x, j * 4 + 0.3, z, xx, j * 4 + 4.1, zz, 0.10, 0.08);
				}

				k.beam(xx, j * 4 + 0.3, zz, x, j * 4 + 4.1, z, 0.10, 0.08);
			}
		}
	}

	/** A side of the bridge that lies below: 0 leans with its western end up, 1 flat on the ground. */
	private static void fallen(Kit k) {
		if (k.v % 2 == 0) {
			k.at(0, 2.4, 0, 0, 8, -34);
		} else {
			k.at(0, 0.3, -1.4, 0, 84, 3);
		}

		truss(k);
		k.end();
	}

	/** A wagon half over an edge (that lies in the west), its eastern end down, held by a chain. */
	private static void hung(Kit k) {
		k.at(0.5, -0.5, 0, 0, 0, -38);
		wagon(k);
		k.end();
		k.mat(CommonTiles.RUST, 0xFFB0A8A0);

		for (int i = 0; i < 12; i++) {
			double t = i / 12.0;
			double u = (i + 1) / 12.0;
			k.beam(-3.6 + t * 2.4, 0.16 + t * t * 1.3, 0.2, -3.6 + u * 2.4, 0.16 + u * u * 1.3, 0.2, i % 2 == 0 ? 0.07 : 0.035, i % 2 == 0 ? 0.035 : 0.07);
		}
	}

	/** A wagon for salt (along x); variant 1: empty, 2: without a wheel, crooked. */
	private static void wagon(Kit k) {
		boolean crooked = k.v % 3 == 2;
		k.at(0, crooked ? -0.05 : 0, 0, 0, 0, crooked ? 5 : 0);

		for (int i = 0; i < 4; i++) {
			if (crooked && i == 3) {
				continue;
			}

			double x = i < 2 ? -1.05 : 1.05;
			double z = i % 2 == 0 ? -0.8 : 0.8;
			k.mat(DeepTiles.RAIL, 0xFFB0A8A0).at(x, 0.36, z - 0.06, 0, 90, 0).lathe(12, 0, -0.02, 0.36, 0, 0.36, 0.09, 0.30, 0.10, 0.1, 0.12, 0, 0.12).end();
		}

		// Two axles in their bearings.
		for (int s = -1; s <= 1; s += 2) {
			k.mat(DeepTiles.RAIL, 0xFF9A928C).bar(s * 1.05, 0.36, -0.86, s * 1.05, 0.36, 0.86, 0.06, 0.06, 7);
			k.mat(DeepTiles.TRUSS).box(s * 1.05 - 0.1, 0.28, -0.62, s * 1.05 + 0.1, 0.62, -0.48).box(s * 1.05 - 0.1, 0.28, 0.48, s * 1.05 + 0.1, 0.62, 0.62);
		}

		k.mat(DeepTiles.TRUSS).beam(-1.7, 0.62, -0.55, 1.7, 0.62, -0.55, 0.18, 0.2).beam(-1.7, 0.62, 0.55, 1.7, 0.62, 0.55, 0.18, 0.2);
		k.mat(CommonTiles.RUST, Kit.pickOf(k, 1));
		double b = 0.75;
		double t = 2.05;
		Vector3f[] low = {Kit.p(-1.3, b, -0.7), Kit.p(1.3, b, -0.7), Kit.p(1.3, b, 0.7), Kit.p(-1.3, b, 0.7)};
		Vector3f[] top = {Kit.p(-1.85, t, -1.1), Kit.p(1.85, t, -1.1), Kit.p(1.85, t, 1.1), Kit.p(-1.85, t, 1.1)};
		k.both(true);

		for (int i = 0; i < 4; i++) {
			int j = (i + 1) % 4;
			k.quad(top[j], low[j], low[i], top[i], 0, 0, 1, 1);
		}

		k.quad(low[0], low[3], low[2], low[1], 0, 0, 1, 1).both(false);
		k.mat(DeepTiles.TRUSS).beam(-1.9, t, -1.12, 1.9, t, -1.12, 0.1, 0.12).beam(-1.9, t, 1.12, 1.9, t, 1.12, 0.1, 0.12).beam(-1.87, t, -1.1, -1.87, t, 1.1, 0.1, 0.12).beam(1.87, t, -1.1, 1.87, t, 1.1, 0.1, 0.12);

		if (k.v % 3 != 1) {
			k.mat(DeepTiles.CRYSTAL, 0xFFF4F0E8).heap(0, 1.7, 0, 1.75, 0.8, 1.02, k.v, 0.12);
		}

		k.end();
	}

	// --- The diver ---------------------------------------------------------------------------------------------------

	/** A diving bell on four feet, room for one; warm light behind its windows. */
	private static void bell(Kit k) {
		k.mat(DeepTiles.BRASS).scale(1.5).lathe(16, 1.02, 0.5, 1.22, 0.42, 1.26, 0.5, 1.24, 0.62, 1.16, 0.7, 1.13, 1.7, 1.08, 2.1, 0.90, 2.5, 0.55, 2.78, 0.2, 2.88, 0, 2.9);
		k.both(true).mat(CommonTiles.RUST, 0xFF6C6458).lathe(12, 1.0, 0.5, 1.05, 1.7, 0.8, 2.4, 0, 2.6).both(false);
		k.mat(CommonTiles.RUST, 0xFF9C9084).hoop(0, 3.05, 0, 0.2, 0.05, 12, 6, 2);
		k.mat(DeepTiles.BRASS, 0xFFD8C8A8).lathe(16, 1.17, 1.18, 1.21, 1.22, 1.21, 1.30, 1.16, 1.34);

		for (int i = 0; i < 4; i++) {
			double a = i * 90.0 + 45;
			k.at(0, 0, 0, a);
			k.mat(DeepTiles.TRUSS).beam(0, 0.7, 1.12, 0, 0, 1.42, 0.12, 0.12).box(-0.14, 0, 1.28, 0.14, 0.06, 1.56);
			k.end();
			k.at(0, 1.72, 0, i * 90.0, 0, 0);
			k.at(0, 0, 1.06, 0, 90, 0).mat(DeepTiles.BRASS, 0xFFF0E0B8).lathe(12, 0.33, 0, 0.34, 0.12, 0.27, 0.15, 0.24, 0.1).end();
			k.mat(DeepTiles.GOLD_LIGHT, 0xFFFFD890).bright().at(0, 0, 1.06, 0, 90, 0).disc(0, 0.09, 0, 0.25, 12, true).end().lit();
			k.holo(DeepTiles.HALO_SPOT, 0xFFFFC46A, 115).both(true).onSouth(-0.75, -0.75, 0.75, 0.75, 1.26, 0, 0, 1, 1).both(false).lit();
			k.end();
		}
	}

	/** A diver's helmet; it lies on whatever is there. */
	private static void helmet(Kit k) {
		k.mat(DeepTiles.BRASS).lathe(12, 0.34, 0, 0.36, 0.05, 0.26, 0.12, 0.22, 0.17, 0.27, 0.3, 0.26, 0.45, 0.17, 0.57, 0, 0.61);

		for (int i = -1; i <= 1; i++) {
			k.at(0, 0.36, 0, i * 82.0).at(0, 0, 0.22, 0, 90, 0).mat(DeepTiles.BRASS, 0xFFE8D8B0).lathe(9, 0.12, 0, 0.125, 0.07, 0.09, 0.08).mat(CommonTiles.RUST, 0xFF20303A).disc(0, 0.05, 0, 0.1, 9, true).end().end();
		}

		k.mat(CommonTiles.RUST, 0xFF605850).tube(0.03, 5, false, 0.1, 0.55, -0.18, 0.16, 0.5, -0.34, 0.2, 0.2, -0.44, 0.24, 0.03, -0.5);
	}

	/** A diver's suit hung up to dry, its weights and boots under it. */
	private static void suit(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN, 0xFFF0E4D8).bar(-0.75, 0, 0, -0.7, 2.1, 0, 0.05, 0.045, 6).bar(0.75, 0, 0, 0.7, 2.1, 0, 0.05, 0.045, 6).bar(-0.85, 2.02, 0, 0.85, 2.02, 0, 0.04, 0.04, 6);
		k.mat(CommonTiles.CANVAS, 0xFFD8A468);
		k.surface(8, 6, (a, b) -> {
			double g = -a * Math.PI * 2;
			double w = b < 0.15 ? 0.2 + b * 1.0 : 0.33 - 0.05 * Math.sin(b * 8);
			return Kit.p(Math.cos(g) * w, 1.95 - b * 1.0, Math.sin(g) * w * 0.55);
		});

		for (int side = -1; side <= 1; side += 2) {
			k.bar(side * 0.3, 1.78, 0, side * 0.52, 1.15, 0.08, 0.12, 0.09, 7).bar(side * 0.15, 1.0, 0, side * 0.2, 0.42, 0.03, 0.15, 0.11, 7);
			k.mat(DeepTiles.BRASS, 0xFFB8A888).at(side * 0.22, 0, 0.25, side * 12).bev(-0.11, 0, -0.16, 0.11, 0.2, 0.18, 0.04).end().mat(CommonTiles.CANVAS, 0xFFD8A468);
		}

		k.mat(DeepTiles.BRASS).lathe(10, 0.24, 1.88, 0.27, 1.92, 0.24, 1.99);
	}

	/** An air pump for divers: two great wheels, a cylinder, a hose that goes off. */
	private static void pump(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN, 0xFFF0E4D8).bev(-0.55, 0, -0.35, 0.55, 0.7, 0.35, 0.03);
		k.mat(DeepTiles.BRASS).box(-0.57, 0.16, -0.37, 0.57, 0.22, 0.37).box(-0.57, 0.52, -0.37, 0.57, 0.58, 0.37);
		k.mat(DeepTiles.BRASS, 0xFFE8D8B0).latheAt(-0.22, 0.7, 0, 9, 0.12, 0, 0.12, 0.34, 0.08, 0.38, 0, 0.38).latheAt(0.22, 0.7, 0, 9, 0.12, 0, 0.12, 0.34, 0.08, 0.38, 0, 0.38);
		k.mat(CommonTiles.RUST, 0xFFA89C90).at(-0.75, 1.15, 0, 0, 0, -90).lathe(7, 0, 0, 0.035, 0, 0.035, 1.5, 0, 1.5).end();

		for (int side = -1; side <= 1; side += 2) {
			k.mat(DeepTiles.TRUSS, 0xFFD0B0A0).hoop(side * 0.66, 1.15, 0, 0.55, 0.04, 16, 5, 0);

			for (int i = 0; i < 3; i++) {
				double a = Math.PI * i / 3;
				k.beam(side * 0.66, 1.15 + Math.cos(a) * 0.54, Math.sin(a) * 0.54, side * 0.66, 1.15 - Math.cos(a) * 0.54, -Math.sin(a) * 0.54, 0.04, 0.04);
			}

			k.mat(CommonTiles.WOOD_BROWN, 0xFFF0E4D8).bar(side * 0.66, 1.5, 0.38, side * 0.94, 1.5, 0.38, 0.035, 0.035, 6);
		}

		k.mat(CommonTiles.RUST, 0xFF54504C).soft(0.045, 6, 0.3, 0.35, 0.36, 0.5, 0.06, 0.8, 0.1, 0.05, 1.2, 0.7, 0.05, 1.5, 1.3, 0.05, 1.2);
	}
}
