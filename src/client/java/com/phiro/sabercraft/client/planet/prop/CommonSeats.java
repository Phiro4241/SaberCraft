package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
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

	/** The quay's bench: cast sides with a scroll, painted slats; 2: one slat gone, another tied on with rope. */
	private static void benchIron(Kit k) {
		int kind = k.kind(3);
		int paint = k.pick(1, Kit.TEAL, 0xFFFFFFFF, Kit.RED, Kit.OCHRE, Kit.NAVY);

		for (int s = -1; s <= 1; s += 2) {
			double x = s * 0.74;
			k.mat(kind == 2 ? CommonTiles.RUST : CommonTiles.IRON);
			// The leg's bow, the seat's rail, the back and its scroll.
			k.tube(0.026, 6, false, x, 0, 0.27, x, 0.1, 0.2, x, 0.26, 0.17, x, 0.4, 0.22, x, 0.42, 0.1, x, 0.4, -0.14, x, 0.5, -0.2, x, 0.72, -0.25, x, 0.92, -0.32, x, 0.96, -0.38, x, 0.92,
					-0.41, x, 0.88, -0.38);
			k.tube(0.026, 6, false, x, 0.41, -0.12, x, 0.26, -0.13, x, 0.1, -0.2, x, 0, -0.28);
			k.tube(0.018, 5, false, x, 0.62, -0.22, x, 0.66, -0.02, x, 0.64, 0.16, x, 0.57, 0.2, x, 0.51, 0.16, x, 0.54, 0.11);
			k.hoop(x, 0.2, 0.0, 0.1, 0.014, 9, 4, 0);
			k.box(x - 0.045, 0, 0.22, x + 0.045, 0.02, 0.32).box(x - 0.045, 0, -0.33, x + 0.045, 0.02, -0.23);
		}

		k.mat(CommonTiles.WOOD_PAINTED, paint);

		for (int i = 0; i < 4; i++) {
			double z = 0.2 - i * 0.105;
			double drop = kind == 2 && i == 1 ? 1 : 0;

			if (drop > 0) {
				continue;
			}

			k.mat(CommonTiles.WOOD_PAINTED, Kit.shade(paint, 0.92 + 0.12 * k.r(20 + i))).box(-0.84, 0.435, z - 0.043, 0.84, 0.462, z + 0.043);
		}

		for (int i = 0; i < 3; i++) {
			double y = 0.56 + i * 0.125;
			double z = -0.185 - i * 0.048;
			k.at(0, y, z, 0, -18, i == 2 && kind == 2 ? 2.2 : 0);
			k.mat(CommonTiles.WOOD_PAINTED, Kit.shade(paint, 0.92 + 0.12 * k.r(30 + i))).box(-0.84, -0.045, -0.013, 0.84, 0.045, 0.013).end();
		}

		if (kind == 2) {
			k.mat(CommonTiles.ROPE).hoop(0.74, 0.83, -0.29, 0.055, 0.012, 7, 4, 1).hoop(0.74, 0.8, -0.28, 0.055, 0.012, 7, 4, 1);
		}

		if (kind == 1) {
			// A small plate for somebody.
			k.mat(CommonTiles.STEEL, 0xFFE8C070).at(0, 0.685, -0.216, 0, -18, 0).box(-0.12, -0.03, -0.004, 0.12, 0.03, 0.004);
			k.mat(CommonTiles.SCRIPT, 0xFF40301C).onSouth(-0.1, -0.022, 0.1, 0.022, 0.0055, 0, 0.5, 0.6, 0.72).end();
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
