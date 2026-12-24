package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;

/** Phase 34: what is caught, sold and eaten: small goods that lie in other props. */
final class HarbourGoods {
	private HarbourGoods() {
	}

	/** A fish lying along z, its head to +z, l long; the middle at the origin. */
	static Kit fish(Kit k, double l) {
		int c = k.pick(3, 0xFFB8C8D0, 0xFF8FB0B0, 0xFFD8A890, 0xFFC8C0A0);
		k.mat(CommonTiles.PAINT, c);
		double[] w = {0.0, 0.05, 0.075, 0.07, 0.045, 0.012};
		double[] h = {0.0, 0.085, 0.13, 0.12, 0.07, 0.03};
		double[] z = {0.5, 0.42, 0.22, 0.0, -0.2, -0.36};
		k.surface(6, 5, (a, b) -> {
			double lon = -Math.PI * 2 * a;
			int j = Math.round(b * 5);
			return Kit.p(Math.cos(lon) * w[j] * l, Math.sin(lon) * h[j] * l, z[j] * l);
		});
		k.mat(CommonTiles.PAINT, Kit.shade(c, 0.7)).both(true);
		k.quad(Kit.p(0, 0.0, -0.34 * l), Kit.p(0, -0.14 * l, -0.52 * l), Kit.p(0, 0.0, -0.45 * l), Kit.p(0, 0.15 * l, -0.52 * l), 0, 0, 0.3, 0.3);
		k.quad(Kit.p(0, 0.12 * l, 0.12 * l), Kit.p(0, 0.2 * l, -0.02 * l), Kit.p(0, 0.09 * l, -0.12 * l), Kit.p(0, 0.09 * l, -0.12 * l), 0, 0, 0.3, 0.3).both(false);
		k.mat(CommonTiles.PAINT, 0xFF202024);

		for (int s = -1; s <= 1; s += 2) {
			k.box(s * 0.045 * l - 0.006 * l, 0.02 * l, 0.34 * l, s * 0.045 * l + 0.012 * s * l, 0.05 * l, 0.37 * l);
		}

		return k;
	}
}
