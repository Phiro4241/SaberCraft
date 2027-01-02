package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.TechTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: benches for streets, quays and yards. One sits at 0.46. */
final class CommonSeats {
	private CommonSeats() {
	}

	static void init() {
		PropModels.add("bench_wood", Kit.of(CommonSeats::benchWood));
		PropModels.add("bench_iron", Kit.of(CommonSeats::benchIron));
		PropModels.add("bench_stone", Kit.of(CommonSeats::benchStone));
	}

	/** 0: two thick boards on trestles, 1: half a tree trunk on its feet, 2: an old boat's thwart, painted, on two crates. */
	private static void benchWood(Kit k) {
		switch (k.kind(3)) {
			case 0 -> {
				k.mat(CommonTiles.BOARD_GREY, k.pick(1, 0xFFFFFFFF, 0xFFE8D8C0));
				k.at(0, 0, 0, 0, 0, k.r(2, -1.2, 1.2));
				k.board(-0.9, 0.4, -0.2, 0.88, 0.46, 0.0).board(-0.86, 0.4, 0.015, 0.92, 0.455, 0.21);
				k.end();

				for (int s = -1; s <= 1; s += 2) {
					k.beam(s * 0.62, 0.4, -0.02, s * 0.7, 0, -0.2, 0.07, 0.07).beam(s * 0.62, 0.4, 0.02, s * 0.7, 0, 0.2, 0.07, 0.07);
					k.board(s * 0.66 - 0.04, 0.16, -0.15, s * 0.66 + 0.04, 0.21, 0.15);
				}

				k.beam(-0.66, 0.19, 0, 0.66, 0.2, 0, 0.05, 0.05);

				if (k.r(5) < 0.4) {
					// Somebody left a folded cloth.
					k.mat(CommonTiles.CANVAS, k.pick(6, Kit.CLOTHS)).bev(0.3, 0.46, -0.13, 0.68, 0.52, 0.15, 0.02);
				}
			}
			case 1 -> {
				// The bark below, the sawn face above.
				k.at(0, 0.42, 0, 0, 0, 90).mat(CommonTiles.WOOD_TAR, 0xFFD8C8B4);
				k.at(0, -0.95, 0).latheArc(6, 90, 270, 0.0, 0.0, 0.2, 0.0, 0.21, 0.6, 0.22, 1.4, 0.2, 1.9, 0, 1.9).end().end();
				k.mat(CommonTiles.BOARD_BROWN, 0xFFF0E0CC).surface(6, 2, (a, b) -> Kit.p(-0.95 + 1.9 * a, 0.425 + (b == 0.5F ? 0.012 : 0) - 0.01 * Math.sin(a * 7), -0.205 + 0.41 * b));

				for (int s = -1; s <= 1; s += 2) {
					k.mat(CommonTiles.BOARD_GREY).bar(s * 0.6, 0.3, -0.08, s * 0.68, 0, -0.17, 0.045, 0.035, 6).bar(s * 0.6, 0.3, 0.08, s * 0.68, 0, 0.17, 0.045, 0.035, 6);
				}
			}
			default -> {
				k.mat(CommonTiles.WOOD_PAINTED, Kit.pickOf(k, 1)).bev(-0.92, 0.4, -0.18, 0.92, 0.46, 0.18, 0.012, Kit.ALL);
				k.mat(CommonTiles.IRON).box(-0.8, 0.455, -0.182, -0.76, 0.464, 0.182).box(0.76, 0.455, -0.182, 0.8, 0.464, 0.182);

				for (int s = -1; s <= 1; s += 2) {
					k.at(s * 0.58, 0, k.r(4 + s, -0.02, 0.02), k.r(7 + s, -7, 7));
					CommonModels.crate(k, 0.36, 0.4, 0.34, s < 0 ? CommonTiles.WOOD_GREY : CommonTiles.WOOD_BROWN, 0xFFFFFFFF, true);
					k.end();
				}
			}
		}
	}

	/** A moulded shell with holes in rows on two feet of sheet; on some one of the seats is cracked and mended. */
	private static void benchIron(Kit k) {
		int kind = k.kind(3);
		int paint = k.pick(1, 0xFF8FB8AE, Tech.SAND, 0xFFC88064, 0xFFDCBC78, 0xFF8898A8);

		for (int s = -1; s <= 1; s += 2) {
			double x = s * 0.56;
			k.mat(TechTiles.GRAPHITE).box(x - 0.09, 0, -0.26, x + 0.09, 0.04, 0.26, Kit.STAND);
			k.beam(x, 0.03, 0.12, x, 0.4, 0.0, 0.1, 0.07).beam(x, 0.03, -0.2, x, 0.4, -0.06, 0.1, 0.05);
			k.beam(x, 0.36, -0.14, x, 0.88, -0.31, 0.07, 0.035);
		}

		k.box(-0.8, 0.385, -0.16, 0.8, 0.42, 0.16);

		// Three shells: seat, bend and back of each in one.
		for (int i = 0; i < 3; i++) {
			double x0 = -0.84 + i * 0.565;
			double x1 = x0 + 0.55;
			double[][] line = {{0.4, 0.27}, {0.455, 0.23}, {0.46, 0.02}, {0.45, -0.12}, {0.52, -0.2}, {0.92, -0.33}, {0.95, -0.37}};
			k.mat(TechTiles.WEAVE, Kit.shade(paint, 0.94 + 0.08 * k.r(20 + i)));

			for (int j = 0; j + 1 < line.length; j++) {
				double[] a = line[j];
				double[] b = line[j + 1];
				double t = 0.022;
				k.face(Kit.p(x0, b[0], b[1]), Kit.p(x1 - x0, 0, 0), Kit.p(0, a[0] - b[0], a[1] - b[1]), false);
				k.face(Kit.p(x1, b[0] - (j < 4 ? t : 0), b[1] - (j < 4 ? 0 : t)), Kit.p(x0 - x1, 0, 0), Kit.p(0, a[0] - b[0] - (j == 4 ? t : 0), a[1] - b[1] + (j == 4 ? t : 0)), false);
			}

			// Its rim, so that the shell has an edge.
			k.mat(TechTiles.GRAPHITE);

			for (double x : new double[] {x0, x1}) {
				k.beam(x, 0.449, 0.23, x, 0.452, 0.0, 0.02, 0.026).beam(x, 0.445, -0.13, x, 0.515, -0.205, 0.02, 0.026).beam(x, 0.52, -0.209, x, 0.925, -0.34, 0.02, 0.026).beam(x, 0.452, 0.0, x, 0.443, -0.13, 0.02, 0.026);
			}
		}

		if (kind == 2) {
			k.mat(TechTiles.PATCH).at(0.0, 0.7, -0.262, 0, -18, 6).onSouth(-0.13, -0.12, 0.13, 0.12, 0.012, 0, 0, 1, 0.8).end();
		}
	}

	/** A worn slab on two old quay stones. */
	private static void benchStone(Kit k) {
		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 0.52, 0, 0, k.r(1 + s, -5, 5)).mat(CommonTiles.ROCK, 0xFFE8E0D4).bev(-0.17, 0, -0.17, 0.17, 0.33, 0.17, 0.03).end();
		}

		k.at(0, 0, 0, 0, 0, k.r(5, -0.8, 0.8));
		k.mat(CommonTiles.ROCK, 0xFFFFF6E8).bev(-0.8, 0.33, -0.21, 0.8, 0.45, 0.21, 0.035, Kit.ALL);
		k.end();
		k.spot(CommonTiles.LICHEN, 0xFFFFFFFF, k.r(6, -0.5, 0.5), 0.462, 0.02, 0.36);
		k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, k.r(7, -0.5, 0.5), 0.464, 0.0, 0.4);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, k.r(8, -0.6, 0.6), 0, -0.2, 0.35, 0.28, 2, 20);
	}
}
