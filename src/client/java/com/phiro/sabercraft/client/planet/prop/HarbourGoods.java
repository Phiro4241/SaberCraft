package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: nets, traps and fish: what is caught, dried, smoked and weighed. Also small goods that lie in other props. */
final class HarbourGoods {
	private HarbourGoods() {
	}

	static void init() {
		PropModels.add("net_hung", Kit.of(HarbourGoods::netHung));
		PropModels.add("net_heap", Kit.of(HarbourGoods::netHeap));
		PropModels.add("net_torn", Kit.of(HarbourGoods::netTorn));
		PropModels.add("net_poles", Kit.of(HarbourGoods::netPoles));
		PropModels.add("fog_net", Kit.of(HarbourGoods::fogNet));
		PropModels.add("crab_pots", Kit.of(HarbourGoods::crabPots));
		PropModels.add("fish_crate", Kit.of(HarbourGoods::fishCrate));
		PropModels.add("fish_table", Kit.of(HarbourGoods::fishTable));
		PropModels.add("fish_rack", Kit.of(HarbourGoods::fishRack));
		PropModels.add("smoke_rack", Kit.of(HarbourGoods::smokeRack));
		PropModels.add("scale_floor", Kit.of(HarbourGoods::scaleFloor));
		PropModels.add("scale_tripod", Kit.of(HarbourGoods::scaleTripod));
	}

	/** A fish lying along z, its head to +z, l long; the middle at the origin. */
	static Kit fish(Kit k, double l) {
		int c = k.pick(3, 0xFFB8C8D0, 0xFF8FB0B0, 0xFFD8A890, 0xFFC8C0A0);
		k.mat(CommonTiles.PAINT, c);
		double[] w = {0.0, 0.05, 0.075, 0.07, 0.045, 0.012};
		double[] h = {0.0, 0.085, 0.13, 0.12, 0.07, 0.03};
		double[] z = {0.5, 0.42, 0.22, 0.0, -0.2, -0.36};
		k.surface(6, 5, (a, b) -> {
			double lon = Math.PI * 2 * a;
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

	/** A flat picture of a fish of the row lying on something: x, z the middle, l long, turned by yaw. */
	static void flatFish(Kit k, int which, double x, double y, double z, double l, double yaw) {
		int c = Math.floorMod(which, 3);
		k.mat(HarbourTiles.FISH_ROW).at(x, y, z, yaw);
		double h = l / 6;
		// Bulging a little in the middle.
		k.quad(Kit.p(-l / 2, 0, -h), Kit.p(-l / 2, 0.025, 0), Kit.p(l / 2, 0.012, 0), Kit.p(l / 2, 0, -h), 0, c / 3.0, 1, c / 3.0 + 0.166);
		k.quad(Kit.p(-l / 2, 0.025, 0), Kit.p(-l / 2, 0, h), Kit.p(l / 2, 0, h), Kit.p(l / 2, 0.012, 0), 0, c / 3.0 + 0.166, 1, c / 3.0 + 0.333);
		k.end();
	}

	private static int netColour(Kit k, int i) {
		return k.pick(i, 0xFFF0E4C4, 0xFFB8D0C4, 0xFFD8B888, 0xFFA8BCB0);
	}

	private static int floatColour(Kit k, int i) {
		return k.pick(i, Kit.ORANGE, Kit.OCHRE, Kit.RED, Kit.SALT, Kit.TEAL);
	}

	/** Draped over three pegs on a wall, 2.4 wide, with floats and a glass ball. */
	private static void netHung(Kit k) {
		int c = netColour(k, 1);
		double[] px = {-1.1, 0.05 + k.r(2, -0.2, 0.2), 1.1};
		double[] py = {0.95, 1.05, 0.88};
		k.mat(k.kind(2) == 0 ? CommonTiles.NET : CommonTiles.NET_TORN, c).both(true).scale(0.8);

		for (int i = 0; i < 2; i++) {
			int n = i;
			k.surface(4, 4, (a, b) -> {
				double x = px[n] + (px[n + 1] - px[n]) * a;
				double sag = 0.34 * 4 * a * (1 - a);
				double top = py[n] + (py[n + 1] - py[n]) * a - sag;
				double low = -0.55 - 0.25 * Math.sin(x * 2.2 + k.v) + 0.12 * Math.sin(x * 7);
				return Kit.p(x + 0.05 * Math.sin(b * 5 + a * 3), top + (low - top) * b, -0.47 + 0.07 * Math.sin(a * Math.PI * 3 + n) * (0.3 + b) + 0.04 * b);
			});
		}

		k.both(false);

		for (int i = 0; i < 3; i++) {
			k.mat(CommonTiles.IRON).bar(px[i], py[i], -0.5, px[i], py[i] + 0.02, -0.36, 0.022, 0.022, 5);
		}

		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < 2; i++) {
			k.rope(px[i], py[i], -0.42, px[i + 1], py[i + 1], -0.42, 0.34, 0.022, 6);
		}

		for (int i = 0; i < 6; i++) {
			int n = i / 3;
			double a = (i % 3 + 1) / 4.0;
			double x = px[n] + (px[n + 1] - px[n]) * a;
			double y = py[n] + (py[n + 1] - py[n]) * a - 0.34 * 4 * a * (1 - a);
			k.mat(CommonTiles.PAINT, floatColour(k, 10 + i)).ball(x, y - 0.02, -0.4, 0.075, 7, 4);
		}

		k.mat(HarbourTiles.GLASS_PORT, 0xFFB8F0E0).ball(px[1] + 0.3, 0.0, -0.36, 0.13, 9, 6);
		k.mat(CommonTiles.ROPE).hoop(px[1] + 0.3, 0.0, -0.36, 0.132, 0.01, 9, 3, 0).hoop(px[1] + 0.3, 0.0, -0.36, 0.132, 0.01, 9, 3, 2).bar(px[1] + 0.3, 0.12, -0.38, px[1] + 0.2, 0.7, -0.42, 0.01, 0.01, 3);
	}

	/** Nets thrown down: 0 a heap with floats, 1 over a trestle, 2 in a big low basket. */
	private static void netHeap(Kit k) {
		int c = netColour(k, 1);

		switch (k.kind(3)) {
			case 0 -> {
				k.mat(HarbourTiles.NET_HEAP, c).heap(0, 0, 0, 0.75, 0.52, 0.62, k.v, 0.5).heap(0.5, 0, 0.35, 0.4, 0.26, 0.35, k.v + 1, 0.5);
				k.mat(CommonTiles.NET, c).both(true).surface(3, 3, (a, b) -> Kit.p(-1.0 + 1.1 * a, 0.015 + 0.42 * Math.max(0, a - 0.3) * (1 - b), 0.1 + 0.8 * b + 0.06 * Math.sin(a * 6))).both(false);
			}
			case 1 -> {
				k.mat(CommonTiles.BOARD_GREY).bar(-0.95, 0.88, 0, 0.95, 0.9, 0, 0.045, 0.045, 6);

				for (int s = -1; s <= 1; s += 2) {
					k.beam(s * 0.75, 0.9, 0, s * 0.8, 0, -0.32, 0.06, 0.06).beam(s * 0.75, 0.9, 0, s * 0.8, 0, 0.32, 0.06, 0.06);
				}

				k.mat(HarbourTiles.NET_HEAP, c).both(true).surface(6, 6, (a, b) -> {
					double t = b * 2 - 1;
					double y = 0.96 - Math.abs(t) * (0.75 + 0.12 * Math.sin(a * 8));
					return Kit.p(-0.68 + 1.36 * a, y, (Math.abs(t) < 0.1 ? 0 : Math.signum(t) * (0.1 + 0.1 * Math.abs(t) + 0.05 * Math.sin(a * 14))));
				}).both(false);
				k.mat(HarbourTiles.NET_HEAP, c).heap(0.25, 0, 0.3, 0.45, 0.2, 0.32, k.v + 1, 0.5);
			}
			default -> {
				k.mat(CommonTiles.BURLAP, 0xFFC8A878).lathe(12, 0.42, 0, 0.6, 0.38, 0.62, 0.42, 0.57, 0.42, 0.5, 0.26);
				k.mat(CommonTiles.ROPE).hoop(0, 0.42, 0, 0.6, 0.025, 12, 4, 1).bow(0.6, 0.4, -0.12, 0.6, 0.4, 0.12, 0.05, 0.14, 0, 0.02, 4, 4).bow(-0.6, 0.4, -0.12, -0.6, 0.4, 0.12, -0.05, 0.14, 0, 0.02, 4, 4);
				k.mat(HarbourTiles.NET_HEAP, c).heap(0, 0.28, 0, 0.55, 0.36, 0.55, k.v, 0.3);
			}
		}

		for (int i = 0; i < 5; i++) {
			double a = k.r(20 + i, 0, 6.28);
			double r = k.r(30 + i, 0.15, 0.42);
			double h = k.kind(3) == 0 ? 0.52 * (1 - r) + 0.05 : k.kind(3) == 1 ? 0.08 + 0.2 * Math.max(0, 1 - r / 0.4) : 0.6 - r * 0.25;
			k.mat(CommonTiles.PAINT, floatColour(k, 40 + i)).ball(Math.cos(a) * r + (k.kind(3) == 1 ? 0.25 : 0), h, Math.sin(a) * r * 0.8 + (k.kind(3) == 1 ? 0.3 : 0), 0.085, 7, 5);
		}

		k.mat(CommonTiles.ROPE).soft(0.02, 4, 0.5, 0.2, 0.3, 0.75, 0.04, 0.4, 0.9, 0.02, 0.15, 0.75, 0.02, -0.15, 0.95, 0.02, -0.4);
	}

	/**
	 * The old drift net that was wound round a beast's neck for years, where it fell: single ropes
	 * in the colours they had on the beast, in folds, torn open along one side, the thick neck rope
	 * in a slack loop on top, floats and leads at the hem.
	 */
	private static void netTorn(Kit k) {
		int rows = 9;
		int cols = 8;
		double[][][] at = new double[rows][cols][];

		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < cols; c++) {
				double u = r / (rows - 1.0) * 2 - 1;
				double v = c / (cols - 1.0) * 2 - 1;
				double x = u * 0.95 + 0.16 * Math.sin(v * 3.1 + u * 2.0) + k.r(100 + r * 11 + c, -0.05, 0.05);
				double z = v * 0.68 + 0.15 * Math.sin(u * 4.3 + 0.7) + k.r(200 + r * 11 + c, -0.05, 0.05);
				double far = Math.sqrt(x * x / 0.8 + z * z / 0.5);
				double fold = 0.5 + 0.5 * Math.sin(u * 5.2 + v * 3.4);
				at[r][c] = new double[] {x, 0.02 + Math.max(0.0, 1.0 - far) * (0.2 + 0.32 * fold), z};
			}
		}

		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < cols; c++) {
				double[] from = at[r][c];

				for (int way = 0; way < 2; way++) {
					int r1 = way == 0 ? r + 1 : r;
					int c1 = way == 0 ? c : c + 1;

					// (Torn open: the ropes across are missing along one line.)
					if (r1 >= rows || c1 >= cols || way == 1 && c == 5 && r > 2 || k.r(300 + r * 23 + c * 2 + way, 0, 1) < 0.07) {
						continue;
					}

					double[] to = at[r1][c1];
					boolean hem = way == 0 && (c == 0 || c == cols - 1) || way == 1 && r == rows - 1;
					double sag = Math.min(0.0, 0.03 - Math.min(from[1], to[1])) * 0.5;
					k.mat(CommonTiles.ROPE, hem ? 0xFFE2CC98 : k.r(500 + r * 23 + c * 2 + way, 0, 1) < 0.35 ? 0xFFC9A266 : 0xFFE08A3C).soft(hem ? 0.02 : 0.013, 4, from[0], from[1], from[2],
							(from[0] + to[0]) / 2, (from[1] + to[1]) / 2 + sag, (from[2] + to[2]) / 2, to[0], to[1], to[2]);
				}

				k.mat(CommonTiles.ROPE, 0xFFC9A266).ball(from[0], from[1], from[2], 0.025, 5, 3);
			}
		}

		double[] neck = new double[3 * 11];

		for (int i = 0; i <= 10; i++) {
			double a = 0.4 + i * 0.58;
			double wide = 0.34 + 0.05 * Math.sin(a * 2.0);
			neck[i * 3] = 0.12 + Math.cos(a) * wide * 1.25;
			neck[i * 3 + 1] = 0.3 + 0.13 * Math.sin(a * 1.5 + 0.6);
			neck[i * 3 + 2] = -0.02 + Math.sin(a) * wide;
		}

		k.mat(CommonTiles.ROPE, 0xFFE2CC98).soft(0.032, 6, neck);

		for (int r = 1; r < rows; r += 2) {
			double[] a = at[r][0];
			double[] b = at[r][cols - 1];
			k.mat(CommonTiles.PAINT, r % 4 == 1 ? 0xFFD8432E : 0xFFEDE6D2).ball(a[0], a[1] + 0.05, a[2], 0.06, 8, 5);
			k.mat(CommonTiles.PAINT, 0xFF59605F).ball(b[0], b[1] + 0.02, b[2], 0.035, 6, 4);
		}

		// The end that dragged along the ground behind it.
		k.mat(CommonTiles.ROPE, 0xFFE2CC98).soft(0.018, 4, at[rows - 1][1][0], 0.03, at[rows - 1][1][2], 1.25, 0.02, -0.2, 1.4, 0.02, 0.1, 1.72, 0.02, 0.02);
	}

	/** A net hung out to dry between two poles, 4 wide, 2.6 high, along x. */
	private static void netPoles(Kit k) {
		int c = netColour(k, 1);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.BOARD_GREY).beam(s * 1.95, 0, 0, s * 1.9, 2.65, 0, 0.1, 0.1).beam(s * 1.93, 1.4, 0, s * 1.95, 0, 0.7, 0.06, 0.06).beam(s * 1.93, 1.4, 0, s * 1.95, 0, -0.7, 0.06, 0.06);
			k.mat(CommonTiles.ROCK).rock(s * 1.95, 0, 0.1, 0.2, 0.18, 0.18, 4 + s, true);
		}

		k.mat(CommonTiles.ROPE).rope(-1.9, 2.5, 0, 1.9, 2.5, 0, 0.28, 0.022, 8);
		k.mat(k.kind(3) == 1 ? CommonTiles.NET_TORN : CommonTiles.NET, c).scale(0.9).both(true).surface(8, 4, (a, b) -> {
			double top = 2.5 - 0.28 * 4 * a * (1 - a);
			double low = 0.45 + 0.2 * Math.sin(a * 7 + k.v) - 0.25 * Math.sin(a * Math.PI);
			return Kit.p(-1.85 + 3.7 * a, top + (low - top) * b, 0.12 * Math.sin(a * 9 + b * 2) * b);
		}).both(false);

		for (int i = 0; i < 7; i++) {
			double a = (i + 1) / 8.0;
			k.mat(CommonTiles.PAINT, floatColour(k, 10 + i)).ball(-1.9 + 3.8 * a, 2.5 - 0.28 * 4 * a * (1 - a), 0, 0.075, 7, 4);
		}

		if (k.kind(3) == 2) {
			// A corner is being mended: a stool and the needle's cord.
			k.mat(CommonTiles.BOARD_BROWN).box(0.5, 0.36, 0.45, 0.85, 0.41, 0.8).beam(0.56, 0.36, 0.5, 0.52, 0, 0.46, 0.04, 0.04).beam(0.8, 0.36, 0.5, 0.84, 0, 0.46, 0.04, 0.04).beam(0.67, 0.36, 0.74, 0.67, 0, 0.8, 0.04, 0.04);
			k.mat(CommonTiles.ROPE, 0xFFE8D8B0).ball(0.67, 0.47, 0.6, 0.07, 6, 4).rope(0.67, 0.47, 0.6, 0.4, 0.9, 0.06, 0.05, 0.007, 3);
		}
	}

	/** A tall frame whose fine net catches the fog; the gutter below leads into a jar. 5 wide, 4.8 high, along x. */
	private static void fogNet(Kit k) {
		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.BOARD_GREY).staves(6, 0.09, 0, 0.07, 4.8, 0, 4.84).at(0, 0, 0).end();
			k.at(s * 2.45, 0, 0).mat(CommonTiles.BOARD_GREY).staves(7, 0.1, 0, 0.09, 2.4, 0.065, 4.8, 0, 4.84);
			k.mat(CommonTiles.ROPE).rope(0, 4.5, 0, 0, 0.1, 1.5, 0.05, 0.018, 3).rope(0, 4.5, 0, 0, 0.1, -1.5, 0.05, 0.018, 3).hoop(0, 4.5, 0, 0.08, 0.02, 7, 4, 1).hoop(0, 1.05, 0, 0.1, 0.02, 7, 4, 1);
			k.mat(CommonTiles.BOARD_BROWN).bar(0, 0, 1.45, 0, 0.25, 1.52, 0.03, 0.03, 5).bar(0, 0, -1.45, 0, 0.25, -1.52, 0.03, 0.03, 5);
			k.end();
		}

		k.mat(CommonTiles.ROPE).rope(-2.45, 4.5, 0, 2.45, 4.5, 0, 0.2, 0.025, 8).rope(-2.45, 1.05, 0, 2.45, 1.05, 0, 0.06, 0.02, 8);
		int c = k.pick(1, 0xFFBCD8D4, 0xFFE8E4D4, 0xFFA8C4CC);
		k.mat(k.kind(3) == 2 ? CommonTiles.NET_TORN : CommonTiles.NET, c).scale(0.55).both(true).surface(12, 8, (a, b) -> {
			double top = 4.5 - 0.2 * 4 * a * (1 - a);
			double low = 1.05 - 0.06 * 4 * a * (1 - a);
			return Kit.p(-2.4 + 4.8 * a, top + (low - top) * b, 0.28 * Math.sin(Math.PI * a) * Math.sin(Math.PI * b));
		}).both(false);
		// The gutter: half a pipe on hooks, falling to the right; a jar under its end.
		k.mat(CommonTiles.PIPE, Kit.TEAL).both(true).at(0, 0.82, 0.02, 0, 0, -1.6).surface(5, 4, (a, b) -> Kit.p(-2.35 + 4.75 * a, -Math.sin(Math.PI * b) * 0.1, -0.1 + 0.2 * b)).end().both(false);
		k.mat(CommonTiles.IRON);

		for (int i = 0; i < 4; i++) {
			double x = -1.8 + i * 1.2;
			k.bar(x, 1.03, 0, x, 0.76 - x * 0.028, 0, 0.012, 0.012, 4);
		}

		k.at(2.25, 0, 0.12).mat(CommonTiles.PIPE, 0xFFC89870).lathe(10, 0.14, 0, 0.22, 0.16, 0.22, 0.34, 0.13, 0.48, 0.13, 0.54, 0.16, 0.56, 0.12, 0.56, 0.12, 0.48);
		k.mat(CommonTiles.WATER_DARK, 0xFFA8D0D0).disc(0, 0.46, 0, 0.125, 8, true).end();
	}

	/** Traps of withies and net: 0 three stacked, 1 one open with a crab, 2 a high stack with rope and floats. */
	private static void crabPots(Kit k) {
		int kind = k.kind(3);
		int n = kind == 0 ? 3 : kind == 1 ? 2 : 5;
		double[][] at = {{-0.34, 0, 0, 4}, {0.36, 0, 0.03, -6}, {0.02, 0.42, 0, 10}, {0.08, 0.84, 0.02, -8}, {-0.95, 0, 0.1, 20}};

		for (int i = 0; i < n; i++) {
			k.at(at[i][0], at[i][1], at[i][2], at[i][3]);
			pot(k, i);
			k.end();
		}

		if (kind == 1) {
			k.mat(HarbourTiles.CRAB_BACK).at(-0.36, 0.425, 0.02, 30).onTop(-0.17, -0.17, 0.17, 0.17, 0.0, 0, 0, 1, 1).end();
			k.mat(HarbourTiles.CRAB_BACK, 0xFFD8E0C0).at(0.2, 0.02, 0.5, -60).onTop(-0.15, -0.15, 0.15, 0.15, 0.0, 0, 0, 1, 1).end();
		} else {
			k.mat(CommonTiles.PAINT, floatColour(k, 9)).ball(0.62, 0.09, 0.42, 0.09, 7, 5).mat(CommonTiles.PAINT, Kit.SALT).ball(0.42, 0.08, 0.48, 0.08, 7, 5);
			k.mat(CommonTiles.ROPE).tube(0.018, 4, false, 0.6, 0.18, 0.4, 0.5, 0.3, 0.3, 0.36, 0.42, 0.2).mat(CommonTiles.ROPE_COIL).disc(-0.35, kind == 0 ? 0.43 : 0.425, 0.0, 0.19, 8, true);
		}
	}

	private static void pot(Kit k, int i) {
		k.mat(CommonTiles.BOARD_GREY).box(-0.32, 0, -0.22, 0.32, 0.03, 0.22);
		k.mat(CommonTiles.BOARD_BROWN);

		for (int j = -1; j <= 1; j++) {
			k.tube(0.014, 4, false, j * 0.3, 0.02, -0.21, j * 0.3, 0.24, -0.2, j * 0.3, 0.38, -0.1, j * 0.3, 0.41, 0, j * 0.3, 0.38, 0.1, j * 0.3, 0.24, 0.2, j * 0.3, 0.02, 0.21);
		}

		k.box(-0.32, 0.4, -0.015, 0.32, 0.425, 0.015).box(-0.32, 0.23, 0.19, 0.32, 0.255, 0.21).box(-0.32, 0.23, -0.21, 0.32, 0.255, -0.19);
		k.mat(CommonTiles.NET, netColour(k, i + 3)).scale(0.7).both(true).surface(1, 6, (a, b) -> {
			double lon = Math.PI * b;
			return Kit.p(-0.31 + 0.62 * a, 0.02 + 0.385 * Math.pow(Math.sin(lon), 0.6), -Math.cos(lon) * 0.2);
		});
		k.scale(1).onEast(-0.2, 0.03, 0.2, 0.4, 0.305, 0, 0, 0.5, 0.5).onEast(-0.2, 0.03, 0.2, 0.4, -0.305, 0, 0, 0.5, 0.5).both(false);
		k.mat(CommonTiles.BURLAP, 0xFF8A7050).at(0.3, 0.2, 0, 0, 0, 90).lathe(7, 0.1, 0.0, 0.06, 0.14).end();
	}

	/** An open low box: 0 fish on ice, 1 crabs, 2 shells and kelp, 3 empty and wet, one on another. */
	private static void fishCrate(Kit k) {
		int kind = k.kind(4);
		int paint = k.pick(1, 0xFFFFFFFF, Kit.TEAL, Kit.NAVY, Kit.OCHRE);

		if (kind == 3) {
			box(k, paint);
			k.at(0.03, 0.3, -0.02, 5);
			box(k, Kit.pickOf(k, 2));
			k.end();
			return;
		}

		box(k, paint);

		switch (kind) {
			case 0 -> {
				k.mat(HarbourTiles.FISH_HEAP).onTop(-0.4, -0.25, 0.4, 0.25, 0.24, 0, 0, 1, 0.8);
				k.mat(HarbourTiles.ICE).heap(0.1, 0.22, 0.02, 0.24, 0.07, 0.18, 3, 0.5);

				for (int i = 0; i < 4; i++) {
					fish(k.other(k.v * 3 + i).at(-0.26 + i * 0.16, 0.28, k.r(i, -0.05, 0.05), k.r(i + 5, -14, 14) + (i % 2) * 180, 0, 78), 0.44);
					k.end();
				}
			}
			case 1 -> {
				k.mat(CommonTiles.BURLAP, 0xFF6A5A48).box(-0.4, 0.1, -0.25, 0.4, 0.2, 0.25, Kit.UP);

				for (int i = 0; i < 6; i++) {
					k.mat(HarbourTiles.CRAB_BACK, i % 2 == 0 ? 0xFFFFFFFF : 0xFFE8D0B8).at(-0.26 + i % 3 * 0.26, 0.23 + 0.03 * (i % 2), -0.12 + i / 3 * 0.24, k.r(i, 0, 360), k.r(i + 8, -14, 14), k.r(i + 16, -14, 14)).onTop(-0.19, -0.19, 0.19, 0.19, 0, 0, 0, 1, 1);
					k.mat(CommonTiles.PAINT, 0xFFB86848).ball(0, 0, 0.0, 0.085, 0.04, 0.07, 6, 2, 0, 90).end();
				}
			}
			default -> {
				k.mat(CommonTiles.BURLAP, 0xFF55633E).box(-0.4, 0.1, -0.25, 0.4, 0.2, 0.25, Kit.UP);

				for (int i = 0; i < 9; i++) {
					CommonWild.shell(k.other(k.v * 7 + i), k.r(20 + i, -0.3, 0.3), 0.21 + k.r(30 + i, 0, 0.06), k.r(40 + i, -0.16, 0.16), k.r(50 + i, 0.09, 0.14));
				}

				k.cross(CommonTiles.KELP, 0xFFFFFFFF, 0.36, 0.12, -0.05, 0.4, 0.34, 2, 30);
			}
		}
	}

	private static void box(Kit k, int paint) {
		int tile = paint == 0xFFFFFFFF ? CommonTiles.WOOD_GREY : CommonTiles.WOOD_PAINTED;
		k.mat(tile, paint).scale(0.7);
		k.box(-0.44, 0.02, 0.27, 0.44, 0.15, 0.3).box(-0.44, 0.17, 0.27, 0.44, 0.3, 0.3).box(-0.44, 0.02, -0.3, 0.44, 0.15, -0.27).box(-0.44, 0.17, -0.3, 0.44, 0.3, -0.27);

		for (int s = -1; s <= 1; s += 2) {
			k.box(s * 0.43 - 0.015, 0.02, -0.27, s * 0.43 + 0.015, 0.13, 0.27).box(s * 0.43 - 0.015, 0.24, -0.27, s * 0.43 + 0.015, 0.32, 0.27);
			k.box(s * 0.4 - 0.02, 0, -0.27, s * 0.4 + 0.02, 0.3, -0.23).box(s * 0.4 - 0.02, 0, 0.23, s * 0.4 + 0.02, 0.3, 0.27);
		}

		k.mat(tile, Kit.shade(paint, 0.6)).box(-0.42, 0.03, -0.27, 0.42, 0.05, 0.27, Kit.UP);
		k.scale(1);
	}

	/** Where fish is gutted: a wet table with a raised edge, knives, a bucket below, 1.8 long. */
	private static void fishTable(Kit k) {
		k.mat(CommonTiles.WOOD_GREY, 0xFFE0DCD0).box(-0.9, 0.82, -0.38, 0.9, 0.88, 0.38);
		k.mat(CommonTiles.BOARD_GREY).box(-0.92, 0.82, -0.42, 0.92, 0.98, -0.37).box(-0.94, 0.82, -0.42, -0.89, 0.94, 0.38).box(0.89, 0.82, -0.42, 0.94, 0.94, 0.38);

		for (int c = 0; c < 4; c++) {
			double x = c % 2 == 0 ? -0.8 : 0.8;
			double z = c < 2 ? -0.32 : 0.32;
			k.box(x - 0.045, 0, z - 0.045, x + 0.045, 0.82, z + 0.045);
		}

		k.box(-0.8, 0.2, -0.3, 0.8, 0.24, -0.1).box(-0.8, 0.2, -0.06, 0.8, 0.24, 0.14);

		for (int i = 0; i < 5; i++) {
			flatFish(k, i + k.v, -0.62 + i * 0.13, 0.885 + i * 0.004, -0.02 + k.r(i, -0.05, 0.05), 0.46, 90 + k.r(i + 5, -10, 10));
		}

		fish(k.other(k.v + 4).at(0.32, 0.93, 0.03, 80, 0, 82), 0.62);
		k.end();
		// Knife, scales, a cloth, a bucket and a crate below.
		k.mat(CommonTiles.STEEL).at(0.32, 0.888, 0.26, 12).box(-0.02, 0, -0.012, 0.2, 0.006, 0.02).mat(CommonTiles.BOARD_BROWN).box(-0.13, 0, -0.014, -0.02, 0.02, 0.014).end();
		k.mat(CommonTiles.CANVAS_WORN, 0xFFC8A8A0).both(true).surface(2, 3, (a, b) -> Kit.p(0.58 + 0.24 * a, b < 0.5 ? 0.895 : 0.895 - (b - 0.5) * 0.7, 0.2 + Math.min(b, 0.5) * 0.4 + 0.01 * a)).both(false);
		k.mat(CommonTiles.DIRT, 0xFF7A3A34).onTop(-0.7, -0.3, 0.5, 0.36, 0.883, 0, 0, 1, 1);
		k.mat(CommonTiles.STEEL).at(-0.45, 0.24, 0.0).lathe(10, 0.12, 0, 0.17, 0.28, 0.18, 0.28, 0.15, 0.28, 0.13, 0.18, 0, 0.18).end();
		k.mat(HarbourTiles.FISH_HEAP).at(-0.45, 0.43, 0).disc(0, 0, 0, 0.14, 8, true).end();
		k.spot(CommonTiles.SALT_CRUST, 0xFFE8F0F0, 0.4, 0.012, 0.4, 0.8);
	}

	/** Split fish drying on poles outdoors: an A-frame 2.6 long, along x. */
	private static void fishRack(Kit k) {
		k.mat(CommonTiles.BOARD_GREY);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * 1.2, 0, 0.7, s * 1.15, 2.0, -0.05, 0.07, 0.07).beam(s * 1.2, 0, -0.7, s * 1.15, 2.0, 0.05, 0.07, 0.07);
			k.mat(CommonTiles.ROPE).hoop(s * 1.16, 1.9, 0, 0.08, 0.02, 7, 4, 0).mat(CommonTiles.BOARD_GREY);
		}

		k.bar(-1.4, 1.93, 0, 1.4, 1.95, 0, 0.035, 0.035, 6).bar(-1.35, 1.2, 0.33, 1.35, 1.22, 0.33, 0.028, 0.028, 5).bar(-1.35, 1.24, -0.33, 1.35, 1.2, -0.33, 0.028, 0.028, 5);
		int tint = k.kind(2) == 0 ? 0xFFF4E8D8 : 0xFFE8C8A0;

		for (int row = 0; row < 3; row++) {
			double y = row == 0 ? 1.9 : 1.2;
			double z = row == 0 ? 0 : row == 1 ? 0.33 : -0.33;

			for (int i = 0; i < 4; i++) {
				if (k.r(row * 4 + i) < 0.14) {
					continue;
				}

				double x = -0.92 + i * 0.61;

				for (int s = -1; s <= 1; s += 2) {
					double swing = 0.05 + 0.05 * k.r(20 + row * 4 + i);
					k.mat(HarbourTiles.FISH_SMOKED, Kit.shade(tint, 1.15)).both(true);
					k.quad(Kit.p(x - 0.27, y + 0.02, z), Kit.p(x - 0.27, y - 0.56, z + s * (swing + 0.06)), Kit.p(x + 0.27, y - 0.56, z + s * (swing + 0.06)), Kit.p(x + 0.27, y + 0.02, z), 0, 0, 1, 1);
				}
			}
		}

		k.both(false);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 1.2, 0, 0.75, 0.4, 0.32, 2, 10);
	}

	/** From the smokehouse: a sooty frame with rows of golden fish, a pan of embers below. 1.6 wide, 2.1 high. */
	private static void smokeRack(Kit k) {
		k.mat(HarbourTiles.SOOTY);

		for (int c = 0; c < 4; c++) {
			double x = c % 2 == 0 ? -0.78 : 0.78;
			double z = c < 2 ? -0.36 : 0.36;
			k.box(x - 0.04, 0, z - 0.04, x + 0.04, 2.1, z + 0.04, Kit.ALL, 1);
		}

		k.box(-0.82, 2.0, -0.4, 0.82, 2.06, -0.32).box(-0.82, 2.0, 0.32, 0.82, 2.06, 0.4);

		for (int row = 0; row < 2; row++) {
			double y = 1.88 - row * 0.72;

			for (int s = -1; s <= 1; s += 2) {
				k.mat(HarbourTiles.SOOTY).box(s * 0.78 - 0.03, y - 0.05, -0.36, s * 0.78 + 0.03, y - 0.01, 0.36);
			}

			for (int j = 0; j < 3; j++) {
				double z = -0.24 + j * 0.24;
				k.mat(CommonTiles.IRON).bar(-0.8, y, z, 0.8, y, z, 0.014, 0.014, 4);

				for (int i = 0; i < 3; i++) {
					if (k.r(row * 9 + j * 3 + i) < 0.12) {
						continue;
					}

					double x = -0.5 + i * 0.5 + k.r(30 + row * 9 + j * 3 + i, -0.03, 0.03);
					k.mat(HarbourTiles.FISH_SMOKED, Kit.shade(0xFFFFFFFF, k.r(50 + j * 3 + i, 0.78, 1.05))).both(true);
					k.onSouth(x - 0.23, y - 0.55, x + 0.23, y + 0.01, z + 0.02 * k.r(i + j), 0, 0, 1, 1);
				}
			}
		}

		k.both(false).mat(CommonTiles.IRON).box(-0.45, 0.08, -0.25, 0.45, 0.24, 0.25, Kit.SIDES).box(-0.45, 0.09, -0.25, 0.45, 0.1, 0.25, Kit.DOWN);
		k.mat(CommonTiles.EMBER).bright().onTop(-0.44, -0.24, 0.44, 0.24, 0.2, 0, 0, 1, 0.6).lit();
		k.mat(CommonTiles.IRON).box(-0.4, 0, -0.2, -0.34, 0.08, 0.2).box(0.34, 0, -0.2, 0.4, 0.08, 0.2);
	}

	/** A platform scale with a column, its dial and weights beside it. */
	private static void scaleFloor(Kit k) {
		int paint = k.pick(1, Kit.TEAL, Kit.GREY, Kit.RED);
		k.mat(CommonTiles.PAINT, paint).bev(-0.42, 0.03, -0.35, 0.42, 0.16, 0.5, 0.03, Kit.ALL);
		k.mat(HarbourTiles.CHEQUER).onTop(-0.38, -0.25, 0.38, 0.47, 0.163, 0, 0, 1, 1);
		k.mat(CommonTiles.PAINT, paint).bev(-0.11, 0.1, -0.44, 0.11, 1.2, -0.28, 0.025);
		k.at(0, 1.4, -0.34, 0, -8, 0).mat(CommonTiles.IRON).at(0, 0, 0, 0, 90, 0).lathe(14, 0, -0.07, 0.28, -0.07, 0.29, 0.05, 0.26, 0.06).end();
		k.mat(HarbourTiles.DIAL).onSouth(-0.265, -0.265, 0.265, 0.265, 0.055, 0, 0, 1, 1).end();
		k.mat(CommonTiles.IRON);

		for (int i = 0; i < 3; i++) {
			double r = 0.09 - i * 0.02;
			k.at(-0.6 + i * 0.03, 0, 0.1 + i * 0.22).lathe(8, r, 0, r, r * 1.6, r * 0.4, r * 1.8, r * 0.3, r * 2.2, r * 0.5, r * 2.5, 0, r * 2.6).end();
		}

		if (k.kind(2) == 0) {
			k.at(0, 0.165, 0.08, 6);
			k.at(0, 0, 0).size(0.8);
			box(k, 0xFFFFFFFF);
			k.mat(HarbourTiles.FISH_HEAP).onTop(-0.4, -0.25, 0.4, 0.25, 0.25, 0, 0, 1, 0.8);
			k.end().end();
		}
	}

	/** Three poles, a round scale hanging between them, a tray on chains with something in it. */
	private static void scaleTripod(Kit k) {
		k.mat(CommonTiles.BOARD_GREY);

		for (int i = 0; i < 3; i++) {
			double a = i * 2.094 + 0.5;
			k.bar(Math.cos(a) * 0.85, 0, Math.sin(a) * 0.85, -Math.cos(a) * 0.06, 2.35, -Math.sin(a) * 0.06, 0.04, 0.032, 6);
		}

		k.mat(CommonTiles.ROPE).hoop(0, 2.2, 0, 0.07, 0.025, 7, 4, 1).hoop(0, 2.16, 0, 0.075, 0.025, 7, 4, 1);
		k.mat(CommonTiles.IRON).bar(0, 1.95, 0, 0, 2.2, 0, 0.015, 0.015, 4);
		k.at(0, 1.72, 0, 20).at(0, 0, 0, 0, 90, 0).mat(CommonTiles.PAINT, k.pick(1, Kit.RED, Kit.SALT, Kit.TEAL)).lathe(14, 0, -0.06, 0.23, -0.06, 0.24, 0.05, 0.21, 0.06).end();
		k.mat(HarbourTiles.DIAL).onSouth(-0.215, -0.215, 0.215, 0.215, 0.055, 0, 0, 1, 1).end();
		k.mat(CommonTiles.IRON).bar(0, 1.3, 0, 0, 1.5, 0, 0.014, 0.014, 4);

		for (int i = 0; i < 3; i++) {
			double a = i * 2.094;
			k.bar(0, 1.3, 0, Math.cos(a) * 0.3, 0.86, Math.sin(a) * 0.3, 0.009, 0.009, 3);
		}

		k.mat(CommonTiles.STEEL).at(0, 0.78, 0).lathe(12, 0, 0, 0.2, 0.0, 0.32, 0.08, 0.33, 0.09, 0.31, 0.09, 0.2, 0.015, 0, 0.012).end();

		for (int i = 0; i < 3; i++) {
			fish(k.other(k.v + i).at(-0.1 + i * 0.1, 0.84 + 0.01 * i, 0, i * 26 - 20, 0, 80), 0.42);
			k.end();
		}
	}

	/** Used by stalls and tables: a row of pictures of fish on ice, w x d. */
	static void onIce(Kit k, double w, double d, double y) {
		Vector3f o = Kit.p(-w / 2, y, -d / 2);
		k.mat(HarbourTiles.ICE).box(o.x, y - 0.05, o.z, o.x + w, y, o.z + d);
		int n = (int) (w / 0.2);

		for (int i = 0; i < n; i++) {
			flatFish(k, i / 2 + k.v, -w / 2 + (i + 0.5) * w / n, y + 0.004, 0.02 * (i % 2), d * 0.86, 90 + (i * 37 % 9) - 4);
		}
	}
}
