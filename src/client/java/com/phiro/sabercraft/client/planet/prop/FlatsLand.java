package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: what salt grows by itself on the flats. */
final class FlatsLand {
	static final int WHITE = 0xFFF7F4EC;

	private FlatsLand() {
	}

	static void init() {
		PropModels.add("flats_slabs", Kit.of(FlatsLand::slabs));
	}

	/** Broken plates of crust, pushed up against each other (along x). */
	private static void slabs(Kit k) {
		int n = 3 + k.kind(2);

		for (int i = 0; i < n; i++) {
			double x = -1.2 + 2.4 * i / (n - 1) + k.r(i, -0.2, 0.2);
			double lean = (i % 2 == 0 ? 1 : -1) * k.r(i + 10, 38, 72);
			double w = k.r(i + 20, 0.6, 1.1);
			double h = k.r(i + 30, 0.9, 1.9);
			double t = k.r(i + 40, 0.12, 0.22);
			double z = k.r(i + 50, -0.25, 0.25);
			k.at(x, 0.1 + k.low(x, z, 0.3), z, k.r(i + 60, -35, 35), lean, k.r(i + 70, -14, 14));
			k.mat(CommonTiles.GRAIN, Kit.shade(WHITE, 0.92 + 0.08 * k.r(i + 80)));
			double c = k.r(i + 90, 0.15, 0.4);
			// A plate with a corner broken off.
			k.box(-w / 2, -0.4, -t / 2, w / 2, h - c, t / 2, Kit.ALL);
			k.box(-w / 2 + (i % 2 == 0 ? c : 0), h - c, -t / 2, w / 2 - (i % 2 == 0 ? 0 : c), h, t / 2, Kit.ALL & ~Kit.DOWN);
			k.end();
		}
	}
}
