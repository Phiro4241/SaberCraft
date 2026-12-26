package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: shapes of the harbour's props: what ships are tied to, bells and buoys, railings and walkways, boards. */
final class HarbourModels {
	private HarbourModels() {
	}

	static void init() {
		PropModels.add("bollard", Kit.of(HarbourModels::bollard));
		PropModels.add("bollard_pair", Kit.of(HarbourModels::bollardPair));
		PropModels.add("mooring_ring", Kit.of(HarbourModels::mooringRing));
		PropModels.add("anchor", Kit.of(k -> anchor(k, false)));
		PropModels.add("anchor_big", Kit.of(k -> anchor(k, true)));
		PropModels.add("chain_big", Kit.of(HarbourModels::chainBig));
		PropModels.add("winch", Kit.of(HarbourModels::winch));
		PropModels.add("capstan", Kit.of(HarbourModels::capstan));
		PropModels.add("fenders", Kit.of(HarbourModels::fenders));
		PropModels.add("lifebuoy", Kit.of(HarbourModels::lifebuoy));
		PropModels.add("buoy_small", Kit.of(HarbourModels::buoySmall));
		PropModels.add("buoy_big", Kit.of(HarbourModels::buoyBig));
		PropModels.add("buoys_hung", Kit.of(HarbourModels::buoysHung));
		PropModels.add("tide_bell_small", Kit.of(HarbourModels::tideBellSmall));
		PropModels.add("tide_bell_large", Kit.of(HarbourModels::tideBellLarge));
		PropModels.add("bell_hung", Kit.of(HarbourModels::bellHung));
		PropModels.add("fog_horn", Kit.of(HarbourModels::fogHorn));
		PropModels.add("tide_gauge", Kit.of(HarbourModels::tideGauge));
		PropModels.add("tide_mark", Kit.of(HarbourModels::tideMark));
		PropModels.add("harbour_board", Kit.of(HarbourModels::harbourBoard));
		PropModels.add("railing_1", Kit.of(k -> railing(k, 1)));
		PropModels.add("railing_2", Kit.of(k -> railing(k, 2)));
		PropModels.add("railing_4", Kit.of(k -> railing(k, 4)));
		PropModels.add("railing_rope_2", Kit.of(k -> railingRope(k, 2)));
		PropModels.add("railing_rope_4", Kit.of(k -> railingRope(k, 4)));
		PropModels.add("catwalk_2", Kit.of(k -> catwalk(k, 2)));
		PropModels.add("catwalk_4", Kit.of(k -> catwalk(k, 4)));
		PropModels.add("catwalk_leg", Kit.of(HarbourModels::catwalkLeg));
		PropModels.add("gangway", Kit.of(HarbourModels::gangway));
		HarbourBoats.init();
		HarbourWorks.init();
		HarbourGoods.init();
	}

	// --- Moorings ----------------------------------------------------------------------------------------

	/** Turns of a rope round a post, and its end lying on the ground. */
	static void turns(Kit k, double r, double y, int count, double rod) {
		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < count; i++) {
			k.hoop(0, y + i * rod * 1.9, 0, r + rod * 0.8, rod, 10, 5, 1);
		}
	}

	private static void bollardPost(Kit k, double r, double h, int kind, int paint) {
		if (kind == 0) {
			k.mat(CommonTiles.IRON, 0xFFE8E0D8).lathe(12, r * 1.75, 0, r * 1.75, 0.05, r * 1.15, 0.1, r * 0.92, h * 0.4, r * 0.95, h * 0.72, r * 1.4, h * 0.86, r * 1.4, h * 0.95, r * 0.9, h, 0, h * 1.02);
			k.mat(CommonTiles.PAINT, paint).lathe(12, r * 0.945, h * 0.42, r * 0.965, h * 0.6);
		} else if (kind == 1) {
			// An old gun's barrel set into the quay, muzzle up.
			k.mat(CommonTiles.RUST).lathe(12, r * 1.3, 0, r * 1.25, h * 0.2, r * 1.32, h * 0.22, r * 1.3, h * 0.28, r * 1.05, h * 0.32, r * 0.95, h * 0.88, r * 1.15, h * 0.92, r * 1.12, h, r * 0.55, h, r * 0.5, h * 0.9, 0, h * 0.9);
		} else {
			// A timber with an iron cap.
			k.mat(CommonTiles.WOOD_TAR, 0xFFF4E4D0).staves(9, r * 1.15, 0, r * 1.1, h * 0.86);
			k.mat(CommonTiles.RUST).lathe(9, r * 1.2, h * 0.8, r * 1.2, h * 0.96, r * 0.8, h, 0, h).lathe(9, r * 1.18, 0.02, r * 1.18, 0.09);
		}
	}

	private static void bollard(Kit k) {
		int kind = k.kind(3);
		k.at(0, 0, 0, 0, k.r(2, -3, 3), k.r(3, -3, 3));
		bollardPost(k, 0.17, 0.62, kind, k.pick(1, Kit.OCHRE, Kit.SALT, Kit.RED));

		if (k.r(4) < 0.7) {
			turns(k, kind == 0 ? 0.165 : 0.19, 0.26, 3, 0.03);
			k.soft(0.03, 5, 0.18, 0.3, 0.08, 0.3, 0.12, 0.2, 0.36, 0.03, 0.4, 0.2, 0.03, 0.56, -0.02, 0.03, 0.5, -0.12, 0.03, 0.62);
		}

		k.end();
		k.spot(CommonTiles.RUST, 0xFFC8B8A8, 0, 0.004, 0, 0.0).spot(CommonTiles.DIRT, 0xFF8A5A3A, 0.05, 0.012, 0.02, 0.9);
	}

	private static void bollardPair(Kit k) {
		int paint = k.pick(1, Kit.OCHRE, Kit.SALT, Kit.RED);
		k.mat(CommonTiles.IRON).bev(-0.62, 0, -0.24, 0.62, 0.07, 0.24, 0.02).bolts(-0.54, 0.08, 0.17, 0.54, 0.08, 0.17, 4, 0.05).bolts(-0.54, 0.08, -0.17, 0.54, 0.08, -0.17, 4, 0.05);

		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 0.34, 0.04, 0);
			bollardPost(k, 0.13, 0.55, 0, paint);
			k.end();
		}

		// A rope in eights round both.
		if (k.kind(2) == 0) {
			k.mat(CommonTiles.ROPE);

			for (int i = 0; i < 2; i++) {
				double y = 0.26 + i * 0.075;
				k.tube(0.028, 5, true, -0.5, y, 0, -0.38, y, 0.15, 0, y + 0.02, 0, 0.38, y, -0.15, 0.5, y, 0, 0.38, y, 0.15, 0, y + 0.05, 0, -0.38, y, -0.15);
			}

			k.soft(0.028, 5, 0.4, 0.3, 0.15, 0.5, 0.12, 0.3, 0.42, 0.03, 0.5, 0.2, 0.03, 0.6);
		}
	}

	private static void mooringRing(Kit k) {
		k.at(0, 0.5, -0.5).mat(CommonTiles.RUST).bev(-0.13, -0.13, 0, 0.13, 0.13, 0.03, 0.012, Kit.ALL & ~Kit.NORTH);
		k.bow(0, -0.05, 0.03, 0, 0.05, 0.03, 0, 0, 0.08, 0.025, 4, 5);
		k.mat(CommonTiles.IRON).at(0, -0.17, 0.1, 0, 8, 0).hoop(0, 0, 0, 0.17, 0.026, 12, 6, 2).end();
		k.mat(CommonTiles.RUST);

		if (k.kind(2) == 1) {
			k.mat(CommonTiles.ROPE).soft(0.026, 5, 0.0, -0.3, 0.14, 0.03, -0.38, 0.12, 0.0, -0.6, 0.08, 0.02, -1.0, 0.07, 0.0, -1.35, 0.08);
			k.hoop(0, -0.35, 0.11, 0.035, 0.024, 6, 4, 1);
		}

		k.end();
		k.mat(CommonTiles.DIRT, 0xFF9A5A34).onSouth(-0.22, -0.35, 0.22, 0.42, -0.492, 0, 0, 1, 1);
	}

	/** An anchor: leaning back against something, or the big one lying on the quay with its chain. */
	private static void anchor(Kit k, boolean big) {
		double s = big ? 1.0 : 0.62;

		if (big) {
			k.at(0, 0.16, -1.1, 0, 83, 0);
		} else {
			k.at(0, 0.03, 0.12, 0, -13, k.r(1, -5, 5));
		}

		k.size(s).mat(k.kind(2) == 0 ? CommonTiles.RUST : CommonTiles.IRON);
		k.beam(0, 0.12, 0, 0, 2.05, 0, 0.13, 0.13);
		// The arms, bent up, with their flukes.
		k.tube(0.085, 6, false, -0.82, 0.62, 0, -0.68, 0.34, 0, -0.42, 0.13, 0, 0, 0.05, 0, 0.42, 0.13, 0, 0.68, 0.34, 0, 0.82, 0.62, 0);

		for (int e = -1; e <= 1; e += 2) {
			double x = e;
			k.surface(2, 2, (a, b) -> Kit.p(x * (0.9 - 0.34 * b), 0.78 - 0.44 * b + 0.05 * b, 0.0 + (a - 0.5) * 0.44 * b + 0.0).add((float) (x * (a == 0.5F ? 0.04 : 0)), a == 0.5F ? 0.04F : 0, 0));
			k.surface(2, 2, (a, b) -> Kit.p(x * (0.9 - 0.34 * b), 0.78 - 0.44 * b + 0.05 * b, -(a - 0.5) * 0.44 * b));
		}

		k.hoop(0, 2.14, 0, 0.15, 0.035, 10, 5, 0);
		// The stock: wood with iron bands, across the arms.
		k.mat(CommonTiles.WOOD_BROWN).beam(0, 1.78, -0.02, 0, 1.78, 0.78, 0.15, 0.15).beam(0, 1.78, 0.02, 0, 1.78, -0.78, 0.15, 0.15);
		k.mat(CommonTiles.IRON).box(-0.085, 1.695, 0.4, 0.085, 1.865, 0.46).box(-0.085, 1.695, -0.46, 0.085, 1.865, -0.4);
		k.end();

		if (big) {
			k.mat(HarbourTiles.BARNACLES).onTop(-0.35, -0.2, 0.35, 0.5, 0.262, 0, 0, 1, 1);
			k.mat(CommonTiles.RUST).hoop(0.02, 0.29, 1.12, 0.1, 0.032, 9, 5, 0).hoop(0.03, 0.14, 1.16, 0.08, 0.03, 9, 5, 2);
			links(k, 0.05, 0.0, 1.2, 1.5, 0.09, 1.5, -0.3, 7);
		} else if (k.r(3) < 0.6) {
			k.mat(CommonTiles.ROPE).soft(0.022, 4, 0.02, 1.28, -0.12, 0.1, 1.0, -0.05, 0.05, 0.5, 0.06, 0.12, 0.03, 0.3, 0.35, 0.02, 0.4, 0.3, 0.02, 0.6);
		}
	}

	/** Links of a heavy chain lying on the ground from one point to another with a bend. */
	static void links(Kit k, double ax, double y, double az, double bx, double r, double bz, double bend, int count) {
		k.mat(CommonTiles.RUST);

		for (int i = 0; i < count; i++) {
			double t = (i + 0.5) / count;
			double x = ax + (bx - ax) * t + bend * Math.sin(Math.PI * t) * 0.5;
			double z = az + (bz - az) * t;
			double dx = bx - ax + bend * Math.cos(Math.PI * t) * Math.PI * 0.5;
			double dz = bz - az;
			double yaw = Math.toDegrees(Math.atan2(dx, dz));
			k.at(x, i % 2 == 0 ? r * 0.35 : r * 0.9, z, yaw);
			double w = r * 0.85;
			double l = r * 1.55;

			if (i % 2 == 0) {
				k.tube(r * 0.32, 5, true, -w, 0, l * 0.5, 0, 0, l, w, 0, l * 0.5, w, 0, -l * 0.5, 0, 0, -l, -w, 0, -l * 0.5);
			} else {
				k.tube(r * 0.32, 5, true, 0, -w * 0.8, l * 0.5, 0, 0, l, 0, w * 0.8, l * 0.5, 0, w * 0.8, -l * 0.5, 0, 0, -l, 0, -w * 0.8, -l * 0.5);
			}

			k.end();
		}
	}

	private static void chainBig(Kit k) {
		if (k.kind(2) == 0) {
			links(k, -1.4, 0, -0.35, 1.25, 0.12, 0.3, 0.2, 9);
			links(k, 1.2, 0.02, 0.45, -0.9, 0.12, 0.75, -0.3, 7);
		} else {
			links(k, -1.4, 0, 0.0, 1.4, 0.12, 0.0, 0.0, 10);
		}

		k.spot(CommonTiles.DIRT, 0xFF9A5A34, 0.1, 0.012, 0, 1.6);
	}

	/** 0 and 1: a hand winch with its crank, 2: one with a motor. */
	private static void winch(Kit k) {
		int kind = k.kind(3);
		int paint = k.pick(1, Kit.TEAL, Kit.RED, Kit.GREY, Kit.OCHRE);
		k.mat(CommonTiles.IRON).bev(-0.62, 0, -0.38, 0.62, 0.07, 0.38, 0.02);

		for (int s = -1; s <= 1; s += 2) {
			// The cheeks: a trapeze of plate.
			double x = s * 0.42;
			k.mat(CommonTiles.PAINT, paint);
			k.quad(Kit.p(x + 0.025, 0.75, 0.12), Kit.p(x + 0.025, 0.07, 0.34), Kit.p(x + 0.025, 0.07, -0.34), Kit.p(x + 0.025, 0.75, -0.12), 0, 0, 0.7, 0.7);
			k.quad(Kit.p(x - 0.025, 0.75, -0.12), Kit.p(x - 0.025, 0.07, -0.34), Kit.p(x - 0.025, 0.07, 0.34), Kit.p(x - 0.025, 0.75, 0.12), 0, 0, 0.7, 0.7);
			k.beam(x, 0.07, 0.34, x, 0.75, 0.12, 0.05, 0.03).beam(x, 0.07, -0.34, x, 0.75, -0.12, 0.05, 0.03).box(x - 0.03, 0.73, -0.13, x + 0.03, 0.77, 0.13);
			k.mat(CommonTiles.IRON).at(x, 0.48, 0, 90);
			k.at(0, 0, 0, 0, 90, 0).lathe(8, 0.1, -0.05, 0.1, 0.05, 0, 0.05).end().end();
		}

		k.mat(HarbourTiles.WIRE_DRUM).at(0, 0.48, 0, 0, 0, 90).lathe(12, 0.2, -0.36, 0.2, 0.36).end();
		k.mat(CommonTiles.PAINT, paint).at(0, 0.48, 0, 0, 0, 90).lathe(12, 0.2, -0.39, 0.29, -0.39, 0.29, -0.36, 0.2, -0.36).lathe(12, 0.2, 0.36, 0.29, 0.36, 0.29, 0.39, 0.2, 0.39).end();
		k.mat(HarbourTiles.WIRE_DRUM).soft(0.02, 5, 0.1, 0.3, 0.12, 0.12, 0.2, 0.35, 0.16, 0.05, 0.6, 0.18, 0.02, 0.95);
		CommonModels.gear(k.at(0.51, 0.48, 0, 90), 0.26, 0.05, CommonTiles.IRON);
		k.end();
		CommonModels.gear(k.at(0.51, 0.62, 0.27, 90, 0, 14), 0.1, 0.05, CommonTiles.STEEL);
		k.end();

		if (kind < 2) {
			k.mat(CommonTiles.STEEL).bar(0.45, 0.62, 0.27, 0.72, 0.62, 0.27, 0.022, 0.022, 5).beam(0.7, 0.62, 0.27, 0.7, 0.95, 0.4, 0.03, 0.05);
			k.mat(CommonTiles.BOARD_BROWN).bar(0.72, 0.95, 0.4, 0.92, 0.95, 0.4, 0.028, 0.03, 6);
		} else {
			k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.8)).at(0.85, 0.3, 0.27, 0, 0, 90).lathe(9, 0, -0.26, 0.16, -0.26, 0.17, -0.2, 0.17, 0.2, 0.14, 0.24, 0, 0.24).end();
			k.mat(CommonTiles.IRON).box(0.66, 0, 0.12, 1.06, 0.14, 0.42).box(0.6, 0.28, 0.2, 0.64, 0.68, 0.34);
			k.mat(CommonTiles.CABLES).soft(0.025, 5, 1.08, 0.3, 0.27, 1.2, 0.25, 0.3, 1.24, 0.05, 0.36, 1.1, 0.025, 0.6);
		}

		k.mat(CommonTiles.DIRT).onTop(-0.4, -0.3, 0.4, 0.34, 0.074, 0, 0, 1, 1);
	}

	/** An upright drum with bars to walk round. */
	private static void capstan(Kit k) {
		k.mat(CommonTiles.IRON).lathe(12, 0.62, 0, 0.6, 0.06, 0.45, 0.1);
		k.mat(CommonTiles.WOOD_BROWN).staves(12, 0.42, 0.08, 0.28, 0.3, 0.25, 0.55, 0.33, 0.78);
		k.mat(CommonTiles.IRON).lathe(12, 0.36, 0.76, 0.42, 0.8, 0.42, 1.0, 0.36, 1.04, 0, 1.06).lathe(12, 0.44, 0.06, 0.43, 0.14);

		for (int i = 0; i < 6; i++) {
			double a = i * Math.PI / 3;
			k.mat(CommonTiles.DIRT, 0xFF101010).box(Math.cos(a) * 0.42 - 0.04, 0.86, Math.sin(a) * 0.42 - 0.04, Math.cos(a) * 0.42 + 0.04, 0.94, Math.sin(a) * 0.42 + 0.04);
		}

		int bars = k.kind(3) == 0 ? 3 : k.kind(3) == 1 ? 2 : 1;

		for (int i = 0; i < bars; i++) {
			double a = Math.toRadians(20 + i * 120);
			k.mat(CommonTiles.BOARD_GREY).bar(Math.cos(a) * 0.4, 0.9, Math.sin(a) * 0.4, Math.cos(a) * 1.45, 0.92, Math.sin(a) * 1.45, 0.045, 0.032, 6);
		}

		turns(k, 0.27, 0.34, 4, 0.03);
		k.soft(0.03, 5, 0.27, 0.4, -0.1, 0.5, 0.25, -0.5, 0.7, 0.05, -0.8, 0.8, 0.03, -1.0);
		k.spot(CommonTiles.DIRT, 0xFFFFFFFF, 0, 0.012, 0, 1.9);
	}

	/** Old tyres and rope fenders on a quay's wall; they hang down from the origin's height plus one. */
	private static void fenders(Kit k) {
		if (k.kind(2) == 0) {
			k.mat(HarbourTiles.HOSE).at(0, 0.45, -0.38, 0, 0, k.r(1, 0, 90)).hoop(0, 0, 0, 0.28, 0.11, 12, 6, 2).end();
			k.mat(CommonTiles.CHAIN);
			k.chain(0, 1.3, -0.46, 0.75, 0.09);
		} else {
			for (int s = -1; s <= 1; s++) {
				double y = 0.25 + 0.12 * k.r(s + 3);
				k.mat(CommonTiles.ROPE, 0xFFB8A890).at(s * 0.3, y, -0.36).lathe(8, 0, -0.36, 0.09, -0.32, 0.12, -0.2, 0.125, 0.2, 0.09, 0.32, 0.03, 0.38);
				k.mat(CommonTiles.ROPE).bar(0, 0.36, 0, 0, 0.95 - y + 0.2, -0.1, 0.018, 0.018, 4).end();
			}

			k.mat(CommonTiles.RUST).bar(-0.45, 1.15, -0.46, 0.45, 1.15, -0.46, 0.022, 0.022, 5);
		}

		k.mat(CommonTiles.DIRT, 0xFF5A5248).onSouth(-0.4, -0.3, 0.4, 0.7, -0.492, 0, 0, 1, 1);
	}

	/** A life ring on its board, with a line. */
	private static void lifebuoy(Kit k) {
		k.at(0, 0.5, -0.5).mat(CommonTiles.WOOD_PAINTED, k.pick(1, Kit.SALT, Kit.TEAL)).bev(-0.42, -0.46, 0, 0.42, 0.46, 0.04, 0.015, Kit.ALL & ~Kit.NORTH);
		k.at(0, 0.02, 0.13, 0, 0, k.r(2, -20, 20));
		HarbourBoats.lifeRing(k, 0.29);
		k.end();
		k.mat(CommonTiles.IRON).bar(0, 0.33, 0.03, 0, 0.35, 0.2, 0.018, 0.018, 5);
		k.mat(CommonTiles.SCRIPT, 0xFF7A3428).onSouth(-0.26, -0.45, 0.26, -0.34, 0.043, 0, 0.0, 0.7, 0.24);

		if (k.kind(2) == 1) {
			k.mat(CommonTiles.ROPE).both(true).at(0.18, -0.3, 0.17, 0, 90, 0).mat(CommonTiles.ROPE_COIL).disc(0, 0, 0, 0.2, 8, true).end().both(false);
		}

		k.end();
	}

	// --- Buoys and bells ------------------------------------------------------------------------------------

	/** Lies on its side: 0 a ball, 1 a spindle with a stick and a flag, 2 a barrel buoy standing. */
	private static void buoySmall(Kit k) {
		int paint = k.pick(1, Kit.RED, Kit.OCHRE, Kit.ORANGE, Kit.TEAL);

		switch (k.kind(3)) {
			case 0 -> {
				k.at(0, 0.27, 0, k.r(2, 0, 360), 62, 0).mat(HarbourTiles.BUOY_PAINT, paint);
				k.lathe(10, 0, -0.29, 0.13, -0.26, 0.23, -0.15, 0.28, 0, 0.23, 0.15, 0.13, 0.26, 0, 0.29);
				k.mat(HarbourTiles.BUOY_PAINT, 0xFFFFFFFF).lathe(10, 0.262, -0.08, 0.283, 0, 0.262, 0.08);
				k.mat(CommonTiles.IRON).post(0, 0, 0.26, 0.34, 0.03, 0.03, 5).hoop(0, 0.4, 0, 0.06, 0.016, 7, 4, 2).end();
				k.mat(CommonTiles.ROPE).soft(0.02, 4, 0.3, 0.05, 0.3, 0.45, 0.02, 0.4, 0.5, 0.02, 0.15, 0.35, 0.02, 0.0, 0.42, 0.02, -0.25);
			}
			case 1 -> {
				k.at(0, 0.17, 0, k.r(2, 0, 360), 86, 0).mat(HarbourTiles.BUOY_PAINT, paint);
				k.lathe(9, 0, -0.5, 0.05, -0.46, 0.17, -0.12, 0.17, 0.12, 0.05, 0.42, 0, 0.44);
				k.mat(HarbourTiles.BUOY_PAINT, 0xFFFFFFFF).lathe(9, 0.174, -0.1, 0.174, 0.1);
				k.mat(CommonTiles.BOARD_GREY).post(0, 0, 0.42, 1.35, 0.018, 0.014, 5).post(0, 0, -0.9, -0.48, 0.02, 0.02, 5);
				k.mat(CommonTiles.CANVAS_WORN, paint).both(true).surface(2, 2, (a, b) -> Kit.p(0.02 + 0.3 * a, 1.32 - 0.26 * b, 0.06 * Math.sin(a * 5))).both(false).end();
			}
			default -> {
				k.at(0, 0, 0, k.r(2, 0, 360), 0, k.r(3, -5, 5)).mat(HarbourTiles.BUOY_PAINT, paint);
				k.lathe(11, 0.3, 0, 0.32, 0.05, 0.32, 0.62, 0.27, 0.7, 0.1, 0.76, 0, 0.78);
				k.mat(CommonTiles.IRON).lathe(11, 0.335, 0.28, 0.335, 0.34).post(0, 0, 0.74, 0.8, 0.05, 0.05, 6).hoop(0, 0.88, 0, 0.08, 0.02, 8, 4, 2);
				k.mat(HarbourTiles.BARNACLES).onSouth(-0.24, 0.0, 0.24, 0.3, 0.325, 0, 0.2, 1, 0.8).end();
			}
		}
	}

	/** A sea mark as tall as two people, on its side or standing: float, cage, a lamp or a bell, signs. */
	private static void buoyBig(Kit k) {
		int kind = k.kind(3);
		int paint = k.pick(1, Kit.RED, Kit.TEAL, Kit.OCHRE);

		if (kind == 2) {
			// Lying: it turned over when the water went.
			k.at(0, 0.86, -0.6, 0, 74, 0);
		} else {
			k.at(0, 0, 0, 0, k.r(3, 2, 7), k.r(4, -7, 7));
		}

		k.mat(HarbourTiles.HULL_LOW).lathe(14, 0, 0, 0.3, 0, 0.82, 0.1, 0.92, 0.3, 0.94, 0.55);
		k.mat(HarbourTiles.BUOY_PAINT, paint).lathe(14, 0.94, 0.55, 0.9, 0.9, 0.72, 1.02, 0.3, 1.08, 0, 1.09);
		k.mat(CommonTiles.IRON).lathe(14, 0.955, 0.52, 0.965, 0.55, 0.955, 0.58);

		// The cage of four legs with rungs.
		for (int i = 0; i < 4; i++) {
			double a = Math.PI / 4 + i * Math.PI / 2;
			double b = a + Math.PI / 2;
			k.mat(CommonTiles.PAINT, paint).bar(Math.cos(a) * 0.62, 1.0, Math.sin(a) * 0.62, Math.cos(a) * 0.24, 2.5, Math.sin(a) * 0.24, 0.035, 0.03, 5);

			for (int j = 0; j < 3; j++) {
				double r = 0.52 - j * 0.105;
				double y = 1.4 + j * 0.42;
				k.bar(Math.cos(a) * r, y, Math.sin(a) * r, Math.cos(b) * r, y, Math.sin(b) * r, 0.02, 0.02, 4);
			}

			if (i % 2 == 0) {
				k.mat(CommonTiles.WOOD_PAINTED, Kit.SALT).beam(Math.cos(a) * 0.44, 1.75, Math.sin(a) * 0.44, Math.cos(b) * 0.44, 1.75, Math.sin(b) * 0.44, 0.02, 0.3);
			}
		}

		k.mat(CommonTiles.IRON).lathe(10, 0, 2.46, 0.3, 2.46, 0.3, 2.52, 0, 2.52);

		if (kind == 0) {
			k.at(0, 2.52, 0);
			CommonLamps.lantern(k, 6, 0.13, 0.32, false, 0xFFFFFFFF);
			k.end();
		} else {
			k.at(0, 2.42, 0);
			bell(k, 0.22, false);
			k.end();
			k.mat(CommonTiles.PAINT, paint).at(0, 2.52, 0).lathe(8, 0.05, 0, 0.05, 0.2, 0.2, 0.2, 0, 0.55).end();
		}

		k.mat(HarbourTiles.BARNACLES).onSouth(-0.4, 0.02, 0.4, 0.56, 0.96, 0, 0, 1, 1).end();

		if (kind == 2) {
			k.mat(CommonTiles.ROCK_SALT, 0xFFF4ECE0).heap(-0.6, 0, 0.0, 0.7, 0.35, 1.0, 6, 0.5).heap(0.7, 0, 0.1, 0.6, 0.28, 0.8, 8, 0.5);
		} else {
			k.mat(CommonTiles.ROCK_SALT, 0xFFF4ECE0).heap(0, 0, 0, 1.35, 0.26, 1.3, 6, 0.5);
			links(k, 0.8, 0, 0.6, 1.9, 0.1, 1.3, 0.3, 5);
		}
	}

	/** A bunch of floats on a wall. */
	private static void buoysHung(Kit k) {
		k.mat(CommonTiles.IRON).bar(0, 0.92, -0.5, 0, 0.94, -0.36, 0.02, 0.02, 5);
		int n = 5 + k.kind(3);

		for (int i = 0; i < n; i++) {
			double x = (i - (n - 1) / 2.0) * 0.1 + k.r(i, -0.03, 0.03);
			double y = 0.55 - 0.3 * k.r(i + 10) - Math.abs(x) * 0.1;
			double z = -0.36 + (i % 2) * 0.1;
			double r = k.r(i + 20, 0.075, 0.12);
			int c = k.pick(i + 30, Kit.ORANGE, Kit.RED, Kit.SALT, Kit.OCHRE, Kit.TEAL, Kit.SALT);
			k.mat(CommonTiles.ROPE).bar(0, 0.92, -0.38, x, y + r, z, 0.01, 0.01, 3);

			if (i % 3 == 2) {
				k.mat(HarbourTiles.BUOY_PAINT, c).at(x, y - 0.12, z).lathe(7, 0, -0.16, 0.05, -0.14, 0.08, 0, 0.05, 0.22, 0, 0.24).mat(CommonTiles.PAINT, 0xFFFFFFFF).lathe(7, 0.077, -0.03, 0.083, 0, 0.077, 0.05).end();
			} else {
				k.mat(CommonTiles.PAINT, c).ball(x, y, z, r, 8, 5);
			}
		}

		k.mat(CommonTiles.NET, 0xFFE8E0C8).both(true).surface(2, 2, (a, b) -> Kit.p((a - 0.5) * (0.2 + 0.5 * b), 0.9 - 0.75 * b, -0.46 + 0.05 * a)).both(false);
	}

	/** A bell hanging from the origin (its crown), r at its mouth; about 1.6 r high. */
	static void bell(Kit k, double r, boolean band) {
		k.mat(HarbourTiles.BRONZE).lathe(14, r * 0.92, -1.62 * r, r, -1.6 * r, r * 0.98, -1.5 * r, r * 0.8, -1.2 * r);
		k.mat(band ? HarbourTiles.BRONZE_BAND : HarbourTiles.BRONZE).lathe(14, r * 0.8, -1.2 * r, r * 0.67, -0.7 * r);
		k.mat(HarbourTiles.BRONZE).lathe(14, r * 0.67, -0.7 * r, r * 0.62, -0.4 * r, r * 0.52, -0.22 * r, r * 0.2, -0.12 * r, 0, -0.1 * r);
		// The inside and the clapper.
		k.mat(HarbourTiles.BRONZE, 0xFF6A5C48).lathe(14, r * 0.3, -0.3 * r, r * 0.6, -0.7 * r, r * 0.74, -1.2 * r, r * 0.92, -1.62 * r);
		k.mat(CommonTiles.IRON).bar(0, -0.12 * r, 0, r * 0.12, -1.6 * r, 0, r * 0.06, r * 0.06, 5).ball(r * 0.13, -1.62 * r, 0, r * 0.15, 6, 4);
		k.bow(-r * 0.2, -0.12 * r, 0, r * 0.2, -0.12 * r, 0, 0, r * 0.26, 0, r * 0.07, 5, 5);
	}

	/** On a post with a little roof, rung by a rope. */
	private static void tideBellSmall(Kit k) {
		int roof = k.pick(1, Kit.TEAL, Kit.ORANGE, Kit.SEA);
		k.mat(CommonTiles.BOARD_GREY).box(-0.08, 0, -0.08, 0.08, 2.6, 0.08, Kit.ALL, 1).beam(0, 2.2, 0, 0, 2.2, 0.62, 0.1, 0.12).beam(0, 1.72, 0.04, 0, 2.16, 0.42, 0.07, 0.07);
		k.mat(CommonTiles.ROCK).bev(-0.24, 0, -0.24, 0.24, 0.2, 0.24, 0.04);
		k.at(0, 2.12, 0.42);
		bell(k, 0.2, true);
		k.mat(CommonTiles.ROPE).rope(0.03, -0.36, 0, 0.0, -1.05, -0.05, 0, 0.014, 3).hoop(0, -1.08, -0.05, 0.05, 0.016, 6, 4, 0).end();
		// The roof: two slopes of shingle boards.
		k.mat(CommonTiles.WOOD_PAINTED, roof);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * 0.02, 2.62, 0.24, s * 0.36, 2.38, 0.24, 0.98, 0.035);
		}

		k.mat(CommonTiles.BOARD_GREY).box(-0.04, 2.6, -0.28, 0.04, 2.66, 0.76);
		k.mat(CommonTiles.WOOD_SIGN, Kit.SALT).box(-0.17, 1.2, 0.08, 0.17, 1.46, 0.105);
		k.mat(HarbourTiles.BOW_MARKS, 0xFF4A6070).onSouth(-0.12, 1.22, 0.12, 1.44, 0.108, 0.5, 0, 1, 0.5);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.25, 0, 0.2, 0.4, 0.3, 2, 10);
	}

	/** The big one: an A-frame of ship's timbers, the bell a metre wide, the wheel that swings it, ropes, offerings at its foot. */
	private static void tideBellLarge(Kit k) {
		k.mat(CommonTiles.WOOD_TAR, 0xFFF4E8DC);

		for (int s = -1; s <= 1; s += 2) {
			double x = s * 1.05;
			k.beam(x, 0, 0.95, x, 3.15, 0.08, 0.2, 0.2).beam(x, 0, -0.95, x, 3.15, -0.08, 0.2, 0.2).beam(x, 1.0, 0.72, x, 1.0, -0.72, 0.14, 0.16);
			k.beam(x, 2.35, 0, s * 0.5, 3.0, 0, 0.12, 0.12);
			k.mat(CommonTiles.IRON).box(x - 0.13, 2.85, -0.24, x + 0.13, 2.93, 0.24).box(x - 0.12, 0, 0.8, x + 0.12, 0.12, 1.08).box(x - 0.12, 0, -1.08, x + 0.12, 0.12, -0.8).mat(CommonTiles.WOOD_TAR, 0xFFF4E8DC);
		}

		k.beam(-1.35, 3.12, 0, 1.35, 3.12, 0, 0.26, 0.26);
		k.mat(CommonTiles.IRON).box(-0.3, 2.97, -0.15, -0.2, 3.27, 0.15).box(0.2, 2.97, -0.15, 0.3, 3.27, 0.15);
		k.at(0, 2.86, 0);
		bell(k, 0.56, true);
		k.end();
		// The wheel beside it with its rope.
		k.at(0.76, 3.0, 0);
		CommonModels.wheel(k, 0.5);
		k.end();
		k.mat(CommonTiles.ROPE).rope(0.76, 3.0, 0.5, 0.86, 0.9, 0.62, 0, 0.018, 4).hoop(0.86, 0.82, 0.62, 0.07, 0.02, 7, 4, 0);
		// A roof of an old boat's planks on two of the timbers.
		k.mat(CommonTiles.WOOD_PAINTED, k.pick(1, Kit.TEAL, Kit.SEA, Kit.ORANGE));

		for (int s = -1; s <= 1; s += 2) {
			k.beam(0, 3.72, s * 0.03, 0, 3.32, s * 0.72, 2.9, 0.05);
		}

		k.mat(CommonTiles.WOOD_TAR, 0xFFF4E8DC).box(-1.12, 3.2, -0.07, -0.98, 3.72, 0.07).box(0.98, 3.2, -0.07, 1.12, 3.72, 0.07);
		k.mat(CommonTiles.BOARD_GREY).box(-1.5, 3.7, -0.06, 1.5, 3.78, 0.06);
		// Stone under it; shells, a cup and a dead light somebody put there.
		k.mat(CommonTiles.ROCK).bev(-0.55, 0, -0.4, 0.55, 0.16, 0.4, 0.04);
		CommonWild.shell(k.other(k.v + 3), -0.3, 0.17, 0.2, 0.13);
		CommonWild.shell(k.other(k.v + 5), 0.1, 0.17, 0.26, 0.1);
		k.mat(CommonTiles.PAINT, Kit.NAVY).at(0.32, 0.16, 0.12).lathe(7, 0.04, 0, 0.055, 0.1, 0.045, 0.1, 0.035, 0.02, 0, 0.02).end();
		k.mat(CommonTiles.CANVAS, 0xFFF4E8C8).at(-0.05, 0.16, 0.12).lathe(6, 0.035, 0, 0.032, 0.13, 0, 0.13).end();
		k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, 0.2, 0.012, 0.5, 1.4);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 1.2, 0, 0.7, 0.5, 0.4, 2, 10).cross(CommonTiles.TUFT, 0xFFF0E8D0, -1.2, 0, -0.8, 0.5, 0.42, 2, 50);
	}

	/** A bell alone, for a tower's beam or a ceiling: its crown at the origin's height plus one. */
	private static void bellHung(Kit k) {
		double r = k.kind(3) == 0 ? 0.62 : k.kind(3) == 1 ? 0.4 : 0.18;
		k.mat(CommonTiles.IRON).box(-r * 0.4, 0.94, -0.06, r * 0.4, 1.0, 0.06).post(0, 0, 1.0 - r * 0.3, 1.0, r * 0.07, r * 0.07, 6);
		k.at(0, 1.0 - r * 0.32, 0);
		bell(k, r, true);
		k.mat(CommonTiles.ROPE).rope(r * 0.13, -1.75 * r, 0, r * 0.2, -1.75 * r - 0.9, 0, 0, 0.016, 3).end();
	}

	/** A horn that calls in the fog: a wide funnel on an iron stand with an air bottle. */
	private static void fogHorn(Kit k) {
		int paint = k.pick(1, Kit.RED, Kit.TEAL, Kit.SALT);
		k.mat(CommonTiles.IRON).lathe(10, 0.36, 0, 0.36, 0.05, 0.12, 0.09, 0.08, 0.2, 0.07, 1.15, 0.12, 1.2, 0.12, 1.28, 0, 1.28);
		k.at(0, 1.42, -0.2, 0, 86, 0).mat(CommonTiles.PAINT, paint).lathe(12, 0, -0.3, 0.12, -0.28, 0.13, -0.05, 0.08, 0.05, 0.09, 0.4, 0.16, 0.75, 0.34, 1.02, 0.44, 1.08, 0.45, 1.12);
		k.mat(HarbourTiles.TAR).lathe(12, 0.44, 1.1, 0.33, 1.02, 0.14, 0.74, 0, 0.6);
		k.mat(HarbourTiles.BRONZE).lathe(12, 0.445, 1.06, 0.47, 1.1, 0.445, 1.14, 0.42, 1.08);
		k.end();
		k.mat(CommonTiles.PIPE, Kit.GREY).at(-0.38, 0, -0.1).lathe(9, 0.14, 0, 0.15, 0.06, 0.15, 0.72, 0.09, 0.84, 0.04, 0.86, 0.04, 0.94, 0, 0.94).end();
		k.mat(HarbourTiles.HOSE).soft(0.022, 5, -0.38, 0.92, -0.1, -0.36, 1.1, -0.15, -0.2, 1.25, -0.35, -0.02, 1.38, -0.46);
		k.mat(CommonTiles.STEEL).bar(0.1, 1.2, -0.1, 0.26, 1.05, 0.0, 0.014, 0.014, 5).mat(CommonTiles.PAINT, Kit.RED).ball(0.27, 1.04, 0, 0.04, 6, 4);
	}

	/** A post with the tide's scale, four blocks high; lowest part stained. */
	private static void tideGauge(Kit k) {
		k.mat(CommonTiles.WOOD_TAR, 0xFFF0E4D8).box(-0.12, 0, -0.14, 0.12, 4.2, 0.06, Kit.ALL, 1);
		k.mat(CommonTiles.WOOD_PAINTED, Kit.SALT).box(-0.19, 0.3, 0.05, 0.19, 4.05, 0.085);

		for (int i = 0; i < 4; i++) {
			k.mat(HarbourTiles.GAUGE_SCALE, i == 0 ? 0xFFC8D0B8 : 0xFFFFFFFF).onSouth(-0.17, 0.32 + i * 0.93, 0.17, 0.32 + (i + 1) * 0.93, 0.088, 0, i == 3 ? 0 : 0.25, 1, 1);
		}

		k.mat(CommonTiles.RUST).box(-0.21, 0.9, -0.16, 0.21, 0.96, 0.095).box(-0.21, 3.2, -0.16, 0.21, 3.26, 0.095);
		k.mat(HarbourTiles.BRONZE).lathe(4, 0.18, 4.2, 0.02, 4.42, 0, 4.42);
		// A hand that slides on a wire: where the last tide stood.
		double y = k.r(1, 2.0, 3.6);
		k.mat(CommonTiles.PAINT, Kit.RED).quad(Kit.p(0.36, y + 0.09, 0.1), Kit.p(0.1, y, 0.1), Kit.p(0.36, y - 0.09, 0.1), Kit.p(0.36, y, 0.1), 0, 0, 0.3, 0.3);
		k.mat(CommonTiles.IRON).bar(0.3, 0.4, 0.09, 0.3, 4.0, 0.09, 0.008, 0.008, 3).box(0.18, 3.97, 0.05, 0.32, 4.0, 0.1).box(0.18, 0.4, 0.05, 0.32, 0.43, 0.1);
		k.mat(HarbourTiles.BARNACLES).onSouth(-0.2, 0, 0.2, 0.6, 0.092, 0, 0, 1, 1).onEast(-0.16, 0, 0.08, 0.5, 0.125, 0, 0, 0.6, 1);
		k.mat(CommonTiles.ROCK).bev(-0.3, 0, -0.3, 0.3, 0.16, 0.24, 0.04);
	}

	/** Marks on a wall: how high the fog stood in which year; a line of paint, plates. */
	private static void tideMark(Kit k) {
		k.at(0, 0, -0.5);

		if (k.kind(2) == 0) {
			for (int i = 0; i < 3; i++) {
				double y = 0.18 + i * 0.3 + k.r(i, -0.05, 0.05);
				double x = k.r(i + 5, -0.12, 0.12);
				k.at(x, y, 0, 0, 0, k.r(i + 10, -3, 3)).mat(i == 1 ? HarbourTiles.BRONZE : CommonTiles.STEEL, i == 1 ? 0xFFFFFFFF : 0xFFD8D0C0).bev(-0.24, -0.06, 0, 0.24, 0.06, 0.02, 0.008, Kit.ALL & ~Kit.NORTH);
				k.mat(CommonTiles.SCRIPT, 0xFF2C2824).onSouth(-0.2, -0.045, 0.2, 0.045, 0.022, 0, 0.26 * i, 0.55, 0.26 * i + 0.22);
				k.mat(CommonTiles.PAINT, Kit.RED).box(-0.42, -0.075, 0, 0.42, -0.06, 0.006).end();
			}
		} else {
			k.mat(HarbourTiles.PAD_LINE, k.pick(1, 0xFFB04838, 0xFF4C7A80, 0xFFE8E0CC)).onSouth(-0.5, 0.36, 0.5, 0.62, 0.01, 0, 0.06, 1, 0.44);
			k.mat(CommonTiles.SCRIPT, 0xFF3A342E).onSouth(-0.4, 0.66, 0.3, 0.84, 0.01, 0, 0.0, 0.7, 0.24);
			k.mat(HarbourTiles.BOW_MARKS, 0xFF3A342E).onSouth(0.3, 0.62, 0.5, 0.82, 0.01, 0.5, 0, 1, 0.5);
		}

		k.end();
	}

	/** The harbour's notice board: a roofed frame of 2.4 with the tide table, arrivals, lost things, a lamp hook. */
	private static void harbourBoard(Kit k) {
		int paint = k.pick(1, Kit.TEAL, Kit.NAVY, Kit.RED);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.BOARD_GREY).box(s * 1.25 - 0.07, 0, -0.07, s * 1.25 + 0.07, 2.45, 0.07, Kit.ALL, 1).beam(s * 1.25, 0, -0.55, s * 1.25, 1.1, -0.05, 0.08, 0.08);
		}

		k.mat(CommonTiles.WOOD_BROWN).box(-1.18, 0.85, -0.03, 1.18, 2.2, 0.02);
		k.mat(CommonTiles.WOOD_PAINTED, paint).box(-1.2, 2.18, -0.05, 1.2, 2.27, 0.06).box(-1.2, 0.78, -0.05, 1.2, 0.87, 0.06);
		// The roof.
		k.mat(CommonTiles.WOOD_PAINTED, Kit.shade(paint, 0.85));

		for (int s = -1; s <= 1; s += 2) {
			k.beam(0, 2.78, s * 0.02, 0, 2.5, s * 0.42, 2.9, 0.04);
		}

		k.mat(CommonTiles.BOARD_GREY).box(-1.47, 2.76, -0.05, 1.47, 2.83, 0.05).beam(-1.25, 2.4, 0, -1.25, 2.74, 0, 0.06, 0.06).beam(1.25, 2.4, 0, 1.25, 2.74, 0, 0.06, 0.06);
		// Head: the harbour's picture and its script.
		k.mat(CommonTiles.WOOD_SIGN, Kit.SALT).box(-0.7, 2.2, 0.04, 0.7, 2.47, 0.075);
		k.mat(CommonTiles.SCRIPT, 0xFF3C4A54).onSouth(-0.42, 2.24, 0.62, 2.43, 0.078, 0, 0, 1, 0.24);
		k.sign(1, 0xFF3C4A54, -0.56, 2.335, 0.078, 0.22);
		// Tide table, chart, slates of arrivals, and papers.
		k.mat(HarbourTiles.LEDGER).at(-0.86, 1.62, 0.028, 0, 0, 1.5).onSouth(-0.24, -0.42, 0.24, 0.42, 0, 0.52, 0, 1, 1).end();
		k.mat(HarbourTiles.CHART).at(-0.28, 1.72, 0.03, 0, 0, -2).onSouth(-0.28, -0.3, 0.28, 0.3, 0, 0, 0, 1, 1).end();

		for (int i = 0; i < 4; i++) {
			k.mat(CommonTiles.PAINT, 0xFF3A4042).box(0.14, 1.88 - i * 0.17, 0.02, 0.78, 2.02 - i * 0.17, 0.04);
			k.mat(CommonTiles.SCRIPT, 0xFFE4E0D0).onSouth(0.17, 1.9 - i * 0.17, 0.75, 2.0 - i * 0.17, 0.042, 0, 0.26 * (i % 3), 0.9, 0.26 * (i % 3) + 0.22);
		}

		k.at(0.32, 1.12, 0.0);
		CommonLamps.papers(k, 1.5, 0.42, 7, 0.026);
		k.end();
		k.mat(CommonTiles.IRON).bow(0.98, 1.95, 0.03, 0.98, 1.8, 0.03, 0, 0, 0.1, 0.012, 4, 4);
		k.mat(CommonTiles.ROPE).rope(0.98, 1.83, 0.1, 0.95, 1.45, 0.06, 0, 0.012, 3);
		k.mat(CommonTiles.STEEL, 0xFFE8C070).box(0.92, 1.33, 0.04, 0.98, 1.45, 0.06);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 1.3, 0, 0.14, 0.45, 0.36, 2, 10).cross(CommonTiles.TUFT, 0xFFF0E8D0, -1.2, 0, -0.1, 0.4, 0.3, 2, 50);
	}

	// --- Railings and walkways ------------------------------------------------------------------------------

	/** Of rusty pipe, along x. The number: bits 0-1 how it is (0 whole, 1 bent, 2 a rail missing, 3 mended with rope), then its paint. */
	private static void railing(Kit k, int length) {
		int how = k.v & 3;
		int paint = new int[] {0xFFFFFFFF, Kit.TEAL, Kit.OCHRE, Kit.RED, Kit.SALT, Kit.GREY}[Math.floorMod(k.v >> 2, 6)];
		int tile = paint == 0xFFFFFFFF ? CommonTiles.RUST : CommonTiles.PIPE;
		double x = length / 2.0;
		int posts = length == 1 ? 1 : length;
		k.mat(tile, paint);

		for (int i = 0; i <= posts; i++) {
			double px = -x + 0.03 + (length - 0.06) * i / posts;
			double lean = how == 1 && i == posts / 2 && posts > 1 ? 0.16 : 0;
			k.bar(px, 0, 0, px, 1.0, lean, 0.03, 0.03, 6);
			k.mat(CommonTiles.IRON).box(px - 0.06, 0, -0.06, px + 0.06, 0.02, 0.06).mat(tile, paint);
		}

		for (int j = 0; j < 3; j++) {
			double y = 1.0 - j * 0.34;

			for (int i = 0; i < posts; i++) {
				double x0 = -x + (double) length * i / posts;
				double x1 = -x + (double) length * (i + 1) / posts;
				double z0 = how == 1 && i == posts / 2 && posts > 1 ? 0.16 * y : 0;
				double z1 = how == 1 && i + 1 == posts / 2 && posts > 1 ? 0.16 * y : 0;

				if (how == 2 && j == 1 && i == posts - 1) {
					// One end came off and hangs.
					k.bar(x0, y, 0, x1 - 0.1, 0.1, 0.06, 0.02, 0.02, 5);
				} else if (how == 3 && j == 0 && i == 0) {
					k.mat(CommonTiles.ROPE).rope(x0, y, 0, x1, y, 0, 0.06, 0.02, 4).rope(x0, y - 0.04, 0, x1, y - 0.04, 0, 0.1, 0.02, 4).mat(tile, paint);
				} else {
					k.bar(x0, y, z0, x1, y, z1, j == 0 ? 0.032 : 0.02, j == 0 ? 0.032 : 0.02, j == 0 ? 6 : 5);
				}
			}
		}

		if (k.r(6) < 0.3 && length > 1) {
			// Something forgotten on it: a cloth or a coil.
			if (k.r(7) < 0.5) {
				k.mat(CommonTiles.ROPE_COIL).both(true).at(k.r(8, -x + 0.4, x - 0.4), 0.8, 0.05, 0, 86, 0).disc(0, 0, 0, 0.2, 8, true).end().both(false);
			} else {
				double cx = k.r(8, -x + 0.4, x - 0.4);
				k.mat(CommonTiles.CANVAS_WORN, k.pick(9, Kit.CLOTHS)).both(true).surface(2, 3, (a, b) -> Kit.p(cx - 0.2 + 0.4 * a, 1.04 - Math.abs(b - 0.33) * 0.8, b < 0.33 ? -0.045 : 0.045 + 0.02 * a)).both(false);
			}
		}
	}

	/** Posts of driftwood with two ropes, along x. */
	private static void railingRope(Kit k, int length) {
		double x = length / 2.0;
		int n = length / 2;

		for (int i = 0; i <= n; i++) {
			double px = -x + 0.05 + (length - 0.1) * i / n;
			k.at(px, 0, 0, k.r(i, 0, 90), k.r(i + 5, -3, 3), k.r(i + 9, -3, 3));
			k.mat(CommonTiles.BOARD_GREY).staves(6, 0.065, 0, 0.06, 0.6, 0.05, 1.06, 0, 1.09).mat(CommonTiles.ROPE).hoop(0, 0.92, 0, 0.068, 0.018, 7, 4, 1).hoop(0, 0.95, 0, 0.068, 0.018, 7, 4, 1).hoop(0, 0.5, 0, 0.072, 0.018, 7, 4, 1);
			k.end();
		}

		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < n; i++) {
			double x0 = -x + 0.05 + (length - 0.1) * i / n;
			double x1 = -x + 0.05 + (length - 0.1) * (i + 1) / n;
			k.rope(x0, 0.93, 0, x1, 0.93, 0, k.r(i + 20, 0.08, 0.2), 0.022, 5).rope(x0, 0.5, 0, x1, 0.5, 0, k.r(i + 30, 0.06, 0.14), 0.018, 5);
		}
	}

	/** A walkway of steel, along x, 1.4 wide; its floor at y = 0. Number & 3: 0 rails on both sides, 1 only in front, 2 only behind, 3 none; + 4: a plate gone. */
	private static void catwalk(Kit k, int length) {
		double x = length / 2.0;
		int rails = k.v & 3;
		boolean hole = (k.v & 4) != 0;
		k.mat(CommonTiles.RUST).box(-x, -0.17, 0.62, x, 0.01, 0.7).box(-x, -0.17, -0.7, x, 0.01, -0.62);

		for (int i = 0; i <= length; i++) {
			double px = -x + 0.04 + (length - 0.08) * i / length;
			k.box(px - 0.03, -0.13, -0.62, px + 0.03, -0.04, 0.62, Kit.EAST | Kit.WEST | Kit.DOWN);
		}

		k.mat(HarbourTiles.CHEQUER).both(true);

		for (int i = 0; i < length; i++) {
			if (hole && i == length / 2) {
				k.at(-x + i + 0.2, -0.2, 0, 0, 0, -50).onTop(-0.1, -0.6, 0.85, 0.6, 0, 0, 0, 1, 1).end();
				continue;
			}

			k.mat(i % 3 == 1 ? CommonTiles.GRATE : HarbourTiles.CHEQUER).onTop(-x + i + 0.01, -0.62, -x + i + 0.99, 0.62, -0.005 + 0.004 * (i % 2), 0, 0, 1, 1);
		}

		k.both(false);
		Kit r = k.other(k.v >> 3 << 2 | (hole ? 2 : 0));

		if (rails == 0 || rails == 1) {
			k.at(0, 0, 0.66);
			railing(r, length);
			k.end();
		}

		if (rails == 0 || rails == 2) {
			k.at(0, 0, -0.66);
			railing(r, length);
			k.end();
		}
	}

	/** Two posts with a cross that carry a walkway above; the head at 3.8, 1.4 wide. */
	private static void catwalkLeg(Kit k) {
		k.mat(CommonTiles.RUST);

		for (int s = -1; s <= 1; s += 2) {
			k.box(-0.06, 0, s * 0.62 - 0.06, 0.06, 3.8, s * 0.62 + 0.06, Kit.ALL, 1).box(-0.16, 0, s * 0.62 - 0.16, 0.16, 0.05, s * 0.62 + 0.16);
			k.beam(0, 0.3, s * 0.6, 0, 1.9, -s * 0.6, 0.05, 0.07).beam(0, 2.0, s * 0.6, 0, 3.6, -s * 0.6, 0.05, 0.07);
		}

		k.box(-0.07, 3.7, -0.72, 0.07, 3.82, 0.72).box(-0.05, 1.9, -0.62, 0.05, 2.0, 0.62);
	}

	/** Boards with treads leading up from +z to a deck 1.5 higher at -z, 4.4 long, a rope to hold. */
	private static void gangway(Kit k) {
		k.mat(CommonTiles.WOOD_GREY);
		double y1 = 1.5;
		double z0 = 2.2;
		double z1 = -2.2;

		for (int i = -1; i <= 1; i++) {
			k.beam(i * 0.29, 0.03, z0, i * 0.29, y1 - 0.03, z1, 0.275, 0.05);
		}

		for (int i = 0; i < 11; i++) {
			double t = (i + 0.6) / 11.5;
			k.mat(CommonTiles.BOARD_BROWN).at(0, 0.03 + (y1 - 0.06) * t + 0.035, z0 + (z1 - z0) * t, 0, 18.8, 0).box(-0.4, -0.012, -0.025, 0.4, 0.025, 0.025).end();
		}

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.BOARD_GREY).beam(s * 0.46, 0.05, z0, s * 0.46, y1, z1, 0.06, 0.14);

			for (int i = 0; i < 3; i++) {
				double t = 0.04 + i * 0.46;
				double y = 0.05 + (y1 - 0.05) * t;
				double z = z0 + (z1 - z0) * t;
				k.mat(CommonTiles.IRON).post(s * 0.49, z, y, y + 0.95, 0.02, 0.02, 5).ball(s * 0.49, y + 0.97, z, 0.035, 5, 4);

				if (i > 0) {
					double q = 0.04 + (i - 1) * 0.46;
					k.mat(CommonTiles.ROPE).rope(s * 0.49, 0.05 + (y1 - 0.05) * q + 0.92, z0 + (z1 - z0) * q, s * 0.49, y + 0.92, z, 0.12, 0.018, 5);
				}
			}
		}

		k.mat(CommonTiles.IRON).box(-0.5, y1 - 0.05, z1 - 0.12, 0.5, y1 + 0.01, z1 + 0.06);
		k.mat(CommonTiles.RUST).bar(-0.5, 0.06, z0 - 0.02, 0.5, 0.06, z0 - 0.02, 0.06, 0.06, 7);
	}
}
