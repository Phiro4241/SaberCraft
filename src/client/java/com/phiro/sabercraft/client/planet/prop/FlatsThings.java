package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.OutpostsTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: what people left or work with on the Salt Flats: floats that stand in the air on salt-grown chains, a wind pump, a well, sluices, salt people. */
final class FlatsThings {
	private static final int WHITE = FlatsLand.WHITE;

	private FlatsThings() {
	}

	static void init() {
		PropModels.add("flats_float", Kit.of(FlatsThings::floating));
		PropModels.add("flats_pump", Kit.of(FlatsThings::pump));
		PropModels.add("flats_well", Kit.of(FlatsThings::well));
		PropModels.add("flats_sluice", Kit.of(FlatsThings::sluice));
		PropModels.add("flats_heap", Kit.of(FlatsThings::heap));
		PropModels.add("flats_sledge", Kit.of(FlatsThings::sledge));
		PropModels.add("flats_figure", Kit.of(FlatsThings::figure));
		PropModels.add("flats_crystals", Kit.of(k -> crystals(k, false)));
		PropModels.add("flats_drip", Kit.of(k -> crystals(k, true)));
		PropModels.add("flats_oar", Kit.of(FlatsThings::oar));
	}

	/**
	 * A buoy that stayed up when the water went: salt grew round its chain and made a stalk of it. Variant: height - 2 (0 to 5), + 8 x kind (0 a ball, 1 a can
	 * with a cage, 2 a spindle, 3 three glass floats in a net), + 32 with a lamp that still burns, + 64 x anything.
	 */
	private static void floating(Kit k) {
		double h = 2.0 + (k.v & 7);
		int kind = k.v >> 3 & 3;
		boolean lamp = (k.v & 32) != 0;
		int s = k.v >> 6;
		double turn = k.r(s + 1, 0, Math.PI * 2);
		double lean = k.r(s + 2, 0.05, 0.13) * h;
		double cx = Math.cos(turn);
		double cz = Math.sin(turn);
		k.mat(CommonTiles.GRAIN, WHITE).heap(0, -0.05, 0, 0.75, 0.55, 0.7, k.v, 0.5);
		int n = (int) (h / 0.34);

		for (int i = 0; i < n; i++) {
			double t = (i + 0.5) / n;
			double b = lean * t * t;
			boolean crust = k.r(i + 40) < 0.72 - 0.35 * t;
			k.at(cx * b, 0.2 + t * (h - 0.2), cz * b, i * 90 + k.r(i + 80, -16, 16), k.r(i + 90, -7, 7), k.r(i + 100, -7, 7));
			k.b.scale(0.72F, 1.0F, 1.0F);
			k.mat(crust ? CommonTiles.GRAIN : CommonTiles.RUST, crust ? WHITE : 0xFFFFFFFF).hoop(0, 0, 0, 0.19, crust ? 0.075 : 0.045, 7, 4, 2);
			k.end();

			if (crust && i % 3 == 0) {
				k.mat(CommonTiles.GRAIN, WHITE).ball(cx * b, 0.2 + t * (h - 0.2), cz * b, 0.15, k.r(i + 60, 0.14, 0.26), 0.15, 7, 5, -90, 90);
			}
		}

		k.at(cx * lean, h, cz * lean, k.r(s + 3, 0, 360), k.r(s + 4, -14, 14), k.r(s + 5, -14, 14));
		int paint = k.pick(s + 6, Kit.RED, Kit.OCHRE, Kit.TEAL, Kit.ORANGE);
		k.mat(CommonTiles.IRON).hoop(0, 0.08, 0, 0.1, 0.03, 8, 4, 2);

		switch (kind) {
			case 0 -> {
				k.mat(HarbourTiles.BUOY_PAINT, paint).lathe(14, 0, 0.1, 0.34, 0.18, 0.62, 0.42, 0.74, 0.78, 0.62, 1.16, 0.34, 1.42, 0, 1.5);
				k.mat(HarbourTiles.BUOY_PAINT, 0xFFFFFFFF).lathe(14, 0.735, 0.66, 0.752, 0.78, 0.735, 0.92);
				k.mat(CommonTiles.ROPE).tube(0.03, 4, true, ring(12, 0.7, 0.5)).tube(0.03, 4, true, ring(12, 0.7, 1.06));

				for (int i = 0; i < 6; i++) {
					double a = i * Math.PI / 3;
					k.bar(Math.cos(a) * 0.7, 0.5, Math.sin(a) * 0.7, Math.cos(a) * 0.7, 1.06, Math.sin(a) * 0.7, 0.02, 0.02, 3);
				}

				top(k, lamp, 1.46);
			}
			case 1 -> {
				k.mat(HarbourTiles.HULL_LOW).lathe(12, 0.1, 0.1, 0.5, 0.16, 0.56, 0.24, 0.56, 0.5);
				k.mat(HarbourTiles.BUOY_PAINT, paint).lathe(12, 0.56, 0.5, 0.56, 0.98, 0.42, 1.08, 0, 1.12);

				for (int i = 0; i < 4; i++) {
					double a = Math.PI / 4 + i * Math.PI / 2;
					k.mat(CommonTiles.PAINT, paint).bar(Math.cos(a) * 0.42, 1.04, Math.sin(a) * 0.42, Math.cos(a) * 0.16, 1.86, Math.sin(a) * 0.16, 0.026, 0.024, 4);
				}

				k.hoop(0, 1.45, 0, 0.29, 0.02, 10, 4, 1);
				k.mat(CommonTiles.WOOD_PAINTED, Kit.SALT).board(-0.26, 1.24, 0.25, 0.26, 1.48, 0.28);
				top(k, lamp, 1.86);
			}
			case 2 -> {
				k.mat(HarbourTiles.BUOY_PAINT, paint).lathe(11, 0, 0.1, 0.12, 0.14, 0.44, 0.78, 0.44, 0.94, 0.14, 1.72, 0, 1.76);
				k.mat(HarbourTiles.BUOY_PAINT, 0xFFFFFFFF).lathe(11, 0.443, 0.78, 0.45, 0.86, 0.443, 0.94);
				k.mat(CommonTiles.BOARD_GREY).post(0, 0, 1.7, 2.5, 0.022, 0.016, 5);
				k.mat(CommonTiles.CANVAS_WORN, paint).both(true).surface(5, 2, (a, b) -> Kit.p(0.02 + 0.62 * a, 2.46 - 0.36 * b + 0.04 * Math.sin(a * 6), 0.09 * Math.sin(a * 6 + b))).both(false);
			}
			default -> {
				double[][] at = {{0, 0.5, 0, 0.36}, {0.34, 0.92, 0.12, 0.27}, {-0.26, 0.98, -0.12, 0.3}};

				for (int i = 0; i < 3; i++) {
					k.mat(CommonTiles.PAINT, k.pick(s + 10 + i, 0xFF7FB2A4, 0xFFC9A05A, 0xFFB56A5A, 0xFF8FA9B8)).ball(at[i][0], at[i][1], at[i][2], at[i][3], 12, 8);
					k.mat(CommonTiles.ROPE).hoop(at[i][0], at[i][1], at[i][2], at[i][3] * 1.02, 0.018, 12, 3, 1).hoop(at[i][0], at[i][1], at[i][2], at[i][3] * 1.02, 0.018, 12, 3, 0)
							.hoop(at[i][0], at[i][1], at[i][2], at[i][3] * 1.02, 0.018, 12, 3, 2);
				}
			}
		}

		// Dried weed and beards of salt under it.
		for (int i = 0; i < 4; i++) {
			double a = k.r(s + 20 + i, 0, Math.PI * 2);
			k.mat(CommonTiles.KELP, 0xFFB0A070).both(true).quad(Kit.p(Math.cos(a) * 0.09 - 0.12, 0.15, Math.sin(a) * 0.09), Kit.p(Math.cos(a) * 0.4 - 0.1, -0.55 - 0.2 * i, Math.sin(a) * 0.4),
					Kit.p(Math.cos(a) * 0.4 + 0.12, -0.5 - 0.2 * i, Math.sin(a) * 0.4), Kit.p(Math.cos(a) * 0.09 + 0.12, 0.15, Math.sin(a) * 0.09), 0, 0, 0.6, 1).both(false);
		}

		k.end();
	}

	private static double[] ring(int n, double r, double y) {
		double[] p = new double[n * 3];

		for (int i = 0; i < n; i++) {
			p[i * 3] = Math.cos(Math.PI * 2 * i / n) * r;
			p[i * 3 + 1] = y;
			p[i * 3 + 2] = Math.sin(Math.PI * 2 * i / n) * r;
		}

		return p;
	}

	private static void top(Kit k, boolean lamp, double y) {
		k.mat(CommonTiles.IRON).lathe(8, 0, y, 0.18, y, 0.18, y + 0.05, 0, y + 0.05);

		if (lamp) {
			k.at(0, y + 0.05, 0);
			CommonLamps.lantern(k, 6, 0.12, 0.3, true, 0xFFFFFFFF);
			k.end();
		} else {
			k.mat(CommonTiles.IRON).hoop(0, y + 0.18, 0, 0.12, 0.026, 8, 4, 2);
		}
	}

	/** The tower of a wind pump; its wheel is an actor at {@code spin.wind.N}, 8.2 up and 0.75 to +z. */
	private static void pump(Kit k) {
		double low = 1.25;
		double high = 0.34;
		double h = 7.4;

		for (int i = 0; i < 4; i++) {
			double sx = i == 0 || i == 3 ? 1 : -1;
			double sz = i < 2 ? 1 : -1;
			double tx = i == 0 || i == 2 ? -sx : sx;
			double tz = i == 0 || i == 2 ? sz : -sz;
			k.mat(CommonTiles.WOOD_GREY).beam(sx * low, -0.3, sz * low, sx * high, h, sz * high, 0.17, 0.17);
			k.mat(CommonTiles.GRAIN, WHITE).heap(sx * low, -0.05, sz * low, 0.42, 0.4, 0.42, i + 3, 0.5);

			for (int j = 0; j < 5; j++) {
				double t0 = 0.05 + j * 0.185;
				double t1 = t0 + 0.185;
				double r0 = low + (high - low) * t0;
				double r1 = low + (high - low) * t1;
				k.mat(CommonTiles.BOARD_GREY).beam(sx * r0, h * t0, sz * r0, tx * r0, h * t0, tz * r0, 0.09, 0.05);
				k.mat(CommonTiles.IRON).bar(sx * r0, h * t0, sz * r0, tx * r1, h * t1, tz * r1, 0.014, 0.014, 3).bar(tx * r0, h * t0, tz * r0, sx * r1, h * t1, sz * r1, 0.014, 0.014, 3);
			}
		}

		// The head, the rod, the pump.
		k.mat(CommonTiles.WOOD_GREY).box(-0.55, h - 0.02, -0.55, 0.55, h + 0.1, 0.55);
		k.mat(CommonTiles.IRON).lathe(10, 0.22, h + 0.1, 0.2, h + 0.55, 0.1, h + 0.62);
		k.mat(CommonTiles.IRON).post(0, 0, 1.3, h, 0.03, 0.03, 5);
		k.mat(HarbourTiles.BRONZE).lathe(12, 0.3, 0, 0.3, 0.12, 0.2, 0.18, 0.2, 1.1, 0.26, 1.14, 0.26, 1.26, 0.06, 1.34);
		k.mat(CommonTiles.PIPE).tube(0.07, 7, false, 0.15, 0.85, 0, 0.6, 0.85, 0, 0.72, 0.78, 0, 0.75, 0.5, 0);
		// Rungs up one side.
		for (int i = 0; i < 15; i++) {
			double t = 0.04 + i * 0.062;
			double r = low + (high - low) * t;
			k.mat(CommonTiles.IRON).bar(-0.2, h * t, -r - 0.05, 0.2, h * t, -r - 0.05, 0.018, 0.018, 4);
		}

		k.mat(CommonTiles.WOOD_GREY).beam(-0.22, 0, -low - 0.05, -0.22, h * 0.94, -high - 0.1, 0.05, 0.05).beam(0.22, 0, -low - 0.05, 0.22, h * 0.94, -high - 0.1, 0.05, 0.05);
	}

	/** Where sweet water lies under the salt: a round wall, a bucket on a roller, half an old buoy for a roof. */
	private static void well(Kit k) {
		k.mat(CommonTiles.GRAIN, 0xFFE9DDCB).scale(1.2).lathe(14, 1.02, -0.3, 1.0, 0.1, 0.94, 0.62, 0.98, 0.7, 0.92, 0.8, 0.7, 0.8, 0.66, 0.7, 0.68, -0.6);
		k.mat(CommonTiles.WATER_DARK).disc(0, 0.32, 0, 0.68, 14, true);

		for (int i = 0; i < 14; i++) {
			double a = i * Math.PI * 2 / 14;
			k.mat(CommonTiles.ROCK, Kit.shade(0xFFD8C8B4, k.r(i, 0.8, 1.05))).at(Math.cos(a) * 0.98, k.r(i + 20, 0.05, 0.5), Math.sin(a) * 0.98, 90 - (float) Math.toDegrees(a)).bev(-0.17, -0.11, -0.03, 0.17, 0.11, 0.07, 0.03).end();
		}

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.WOOD_GREY).beam(s * 0.95, 0.4, 0, s * 0.95, 2.3, 0, 0.13, 0.13);
			k.beam(s * 0.95, 1.75, 0, s * 0.62, 2.25, 0, 0.07, 0.07);
		}

		k.mat(CommonTiles.WOOD_GREY).beam(-1.05, 2.3, 0, 1.05, 2.3, 0, 0.13, 0.12);
		k.mat(CommonTiles.WOOD_BROWN).bar(-0.9, 1.38, 0, 0.9, 1.38, 0, 0.09, 0.09, 8);
		k.mat(CommonTiles.ROPE_COIL).bar(-0.25, 1.38, 0, 0.25, 1.38, 0, 0.125, 0.125, 9);
		k.mat(CommonTiles.IRON).tube(0.022, 5, false, 0.95, 1.38, 0, 1.16, 1.38, 0, 1.16, 1.12, 0.12, 1.34, 1.12, 0.12);
		k.mat(CommonTiles.ROPE).bar(0.02, 1.36, 0.12, 0.02, 0.95, 0.12, 0.014, 0.014, 4);
		// The bucket.
		k.at(0.02, 0.62, 0.12, 20).mat(CommonTiles.STAVES).lathe(10, 0, 0, 0.13, 0, 0.17, 0.27, 0.15, 0.27, 0.13, 0.2, 0, 0.2).mat(CommonTiles.IRON).lathe(10, 0.168, 0.17, 0.176, 0.19, 0.172, 0.21)
				.bow(-0.16, 0.26, 0, 0.16, 0.26, 0, 0, 0.13, 0, 0.012, 6, 3).end();
		// The roof: a buoy cut in half.
		k.at(0, 2.32, 0).mat(HarbourTiles.BUOY_PAINT, Kit.OCHRE).both(true).lathe(14, 1.12, 0, 1.02, 0.34, 0.72, 0.62, 0.3, 0.8, 0.1, 0.84).both(false);
		k.mat(CommonTiles.IRON).lathe(14, 1.12, -0.03, 1.15, 0, 1.12, 0.04).hoop(0, 0.96, 0, 0.12, 0.03, 8, 4, 2).end();
		k.mat(CommonTiles.GRAIN, WHITE).heap(-0.7, 0, 0.9, 0.5, 0.22, 0.4, 2, 0.6).heap(0.9, 0, -0.7, 0.4, 0.2, 0.5, 5, 0.6);
	}

	/** A small gate between two pans (along x): 0 shut, 1 drawn up, 2 without its board. */
	private static void sluice(Kit k) {
		int kind = k.kind(3);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.WOOD_GREY).beam(s * 0.56, -0.4, 0, s * 0.56, 1.25 + k.r(s + 3, 0, 0.12), 0, 0.12, 0.14);
			k.mat(CommonTiles.GRAIN, WHITE).ball(s * 0.56, 0.08, 0, 0.16, 0.2, 0.16, 7, 4, -90, 90);
		}

		k.mat(CommonTiles.WOOD_GREY).beam(-0.68, 1.1, 0, 0.68, 1.1, 0, 0.1, 0.12);

		if (kind < 2) {
			double y = kind == 0 ? -0.3 : 0.3;
			k.mat(CommonTiles.BOARD_BROWN).box(-0.5, y, -0.03, 0.5, y + 0.34, 0.03).box(-0.5, y + 0.35, -0.03, 0.5, y + 0.66, 0.03);
			k.mat(CommonTiles.IRON).post(0, 0, y + 0.5, y + 1.42, 0.02, 0.02, 5).bar(-0.2, y + 1.42, 0, 0.2, y + 1.42, 0, 0.026, 0.026, 6);
		} else {
			k.mat(CommonTiles.BOARD_BROWN).at(0.8, 0.02, 0.3, 30).box(-0.5, 0, -0.17, 0.5, 0.05, 0.17).end();
		}
	}

	/** Salt raked together to dry: 0 to 2 white, 3 rose, 4 with a mat over it, 5 half shovelled. */
	private static void heap(Kit k) {
		int kind = k.kind(6);
		double r = k.r(1, 0.62, 0.86);
		double h = r * k.r(2, 0.95, 1.2);
		int tone = kind == 3 ? 0xFFF0CFC8 : WHITE;
		k.mat(CommonTiles.GRAIN, tone).lathe(12, r * 1.25, -0.3, r * 1.18, 0.02, r * 0.86, h * 0.22, r * 0.45, h * 0.62, r * 0.16, h * 0.93, 0, h);

		if (kind == 4) {
			k.mat(CommonTiles.BURLAP).latheArc(9, 20, 290, r * 0.8, h * 0.31, r * 0.48, h * 0.66, r * 0.19, h * 0.96, 0, h * 1.05);
			k.mat(CommonTiles.ROCK).rock(r * 0.75, 0.2, 0.2, 0.12, 0.09, 0.1, 3, false);
		} else if (kind == 5) {
			k.mat(CommonTiles.WOOD_BROWN).bar(0.1, h * 0.7, 0.12, 0.62, h + 0.75, 0.62, 0.022, 0.022, 5);
			k.mat(CommonTiles.GRAIN, tone).heap(r * 1.1, 0, r * 0.6, 0.3, 0.2, 0.34, 3, 0.6);
		}
	}

	/** A sledge for salt, a strap to pull it: 0 with sacks, 1 heaped, 2 empty. */
	private static void sledge(Kit k) {
		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.WOOD_GREY).beam(s * 0.42, 0.07, -1.0, s * 0.42, 0.07, 0.85, 0.07, 0.12).beam(s * 0.42, 0.07, 0.83, s * 0.42, 0.42, 1.22, 0.07, 0.1);
			k.mat(CommonTiles.WOOD_GREY).beam(s * 0.42, 0.1, -0.7, s * 0.42, 0.32, -0.7, 0.06, 0.06).beam(s * 0.42, 0.1, 0.6, s * 0.42, 0.32, 0.6, 0.06, 0.06);
		}

		for (int i = 0; i < 7; i++) {
			k.mat(i % 3 == 1 ? CommonTiles.BOARD_BROWN : CommonTiles.BOARD_GREY).at(0, 0.32, -0.88 + i * 0.27, k.r(i, -2, 2)).box(-0.55, 0, -0.11, 0.55, 0.045, 0.11).end();
		}

		k.mat(CommonTiles.WOOD_GREY).bar(-0.5, 0.42, 1.2, 0.5, 0.42, 1.2, 0.035, 0.035, 6);
		k.mat(CommonTiles.ROPE).soft(0.018, 4, -0.36, 0.42, 1.22, -0.3, 0.1, 1.6, 0.0, 0.03, 2.1, 0.4, 0.03, 1.8, 0.36, 0.42, 1.22);

		if (k.kind(3) == 0) {
			for (int i = 0; i < 5; i++) {
				k.at((i % 2 - 0.5) * 0.5, 0.37 + (i > 3 ? 0.27 : 0), -0.62 + (i / 2) * 0.55 - (i > 3 ? 0.6 : 0), k.r(i, -14, 14)).mat(CommonTiles.BURLAP, Kit.shade(0xFFEFE2C8, k.r(i + 9, 0.85, 1))).ball(0, 0.14, 0, 0.27, 0.15, 0.32, 9, 6, -90, 90).end();
			}
		} else if (k.kind(3) == 1) {
			k.mat(CommonTiles.GRAIN, WHITE).heap(0, 0.35, -0.1, 0.6, 0.55, 0.85, 4, 0.3);
		}
	}

	/**
	 * A figure the farmers heap up from wet salt, the way others build one of snow; it looks out to where the sea was. 0 with a hat of a float, 1 a bucket, 2 a
	 * scarf and an oar, 3 a small one holding up a lamp, 4 without a head any more, 5 a small one.
	 */
	private static void figure(Kit k) {
		int kind = k.kind(6);
		double s = kind == 3 || kind == 5 ? 0.62 : k.r(1, 0.94, 1.08);
		k.at(0, 0, 0, 0, k.r(2, -3, 3), k.r(3, -4, 4)).size(s);
		k.mat(CommonTiles.GRAIN, WHITE).scale(1.3);
		int n = 12;
		k.surface(n, 9, (a, b) -> {
			double an = -a * Math.PI * 2;
			double y = b * 1.62;
			double[] rs = {0.52, 0.47, 0.43, 0.40, 0.36, 0.34, 0.36, 0.37, 0.24, 0.13};
			double r = rs[(int) Math.round(b * 9)] * (1.0 + 0.14 * Math.sin(an * 3 + y * 3 + k.v) + 0.08 * Math.sin(an * 5 - y * 7));
			return Kit.p(Math.cos(an) * r, y - 0.05, Math.sin(an) * r * 0.8);
		});
		boolean head = kind != 4;

		if (head) {
			k.mat(CommonTiles.GRAIN, WHITE).ball(0.01, 1.78, 0.02, 0.21, 0.25, 0.21, 10, 7, -90, 90);
			// Eyes: two shells; a mouth nobody carved.
			k.mat(CommonTiles.SHELL, 0xFF55483F).ball(-0.075, 1.82, 0.205, 0.032, 0.03, 0.02, 6, 4, -90, 90).ball(0.085, 1.815, 0.205, 0.03, 0.032, 0.02, 6, 4, -90, 90);
			k.mat(CommonTiles.SHELL, 0xFFD8B8A0).bar(0.0, 1.75, 0.2, 0.0, 1.74, 0.245, 0.03, 0.018, 5);
		} else {
			k.mat(CommonTiles.GRAIN, WHITE).ball(0.55, 0.12, 0.5, 0.21, 0.2, 0.22, 9, 6, -90, 90);
		}

		// Arms.
		for (int side = -1; side <= 1; side += 2) {
			boolean up = kind == 3 && side > 0;
			k.mat(CommonTiles.GRAIN, WHITE).bar(side * 0.28, 1.36, 0, side * 0.44, up ? 1.72 : 0.98, 0.16, 0.115, 0.09, 7).bar(side * 0.44, up ? 1.72 : 0.98, 0.16, side * (up ? 0.4 : 0.3), up ? 2.1 : 0.74, 0.34, 0.09, 0.07, 7);
		}

		switch (kind) {
			case 0 -> k.at(0, 1.89, 0, 0, -8, 6).mat(HarbourTiles.BUOY_PAINT, Kit.RED).both(true).lathe(11, 0.34, -0.06, 0.22, 0.02, 0.19, 0.1, 0.08, 0.155, 0, 0.16).both(false).end();
			case 1 -> k.at(0, 1.94, 0, 0, 6, -9).mat(CommonTiles.RUST).lathe(10, 0.21, -0.02, 0.17, 0.28, 0, 0.28).mat(CommonTiles.IRON).bow(-0.2, 0, 0, 0.2, 0, 0, 0, -0.1, 0.26, 0.012, 6, 3).end();
			case 2 -> {
				k.mat(HomeTiles.KNIT, 0xFFC2553F).lathe(10, 0.24, 1.5, 0.27, 1.56, 0.22, 1.64);
				k.both(true).surface(2, 4, (a, b) -> Kit.p(0.1 + 0.16 * a, 1.56 - 0.62 * b, 0.27 + 0.1 * Math.sin(b * 3))).both(false);
				k.mat(CommonTiles.WOOD_GREY).bar(0.36, -0.05, 0.4, 0.36, 2.2, 0.3, 0.028, 0.026, 6).at(0.36, 2.2, 0.3).box(-0.09, 0, -0.016, 0.09, 0.62, 0.016).end();
			}
			case 3 -> {
				k.at(0.4, 2.12, 0.34);
				CommonLamps.lantern(k, 6, 0.11, 0.28, true, 0xFFFFFFFF);
				k.end();
			}
			case 5 -> k.mat(HomeTiles.KNIT, 0xFF4F8A86).lathe(10, 0.24, 1.5, 0.27, 1.56, 0.22, 1.64);
			default -> {
			}
		}

		k.end();
		k.mat(CommonTiles.GRAIN, WHITE).heap(0, -0.05, 0, 0.85 * s, 0.2, 0.75 * s, k.v, 0.6);
	}

	/** Halite: six-sided crystals in a bunch; hanging ones start at the top of their cell. Kinds: 0 white, 1 rose, 2 sea green, 3 mixed; size by v >> 2 & 3, + 1024: they glow. */
	private static void crystals(Kit k, boolean hung) {
		int kind = k.v & 3;
		double size = 0.6 + (k.v >> 2 & 3) * 0.45;
		int n = 6 + (int) (k.r(1) * 4);
		int[] tones = {0xFFFFFAF2, 0xFFFFD2C8, 0xFFDCF2EA};

		if (hung) {
			k.at(0, 1.0, 0, 0, 180, 0);
		} else {
			k.mat(CommonTiles.GRAIN, WHITE).heap(0, -0.05, 0, 0.7 * size, 0.24 * size, 0.7 * size, k.v, 0.5);
		}

		for (int i = 0; i < n; i++) {
			double a = i * 2.4 + k.r(i + 3, -0.4, 0.4);
			double out = i == 0 ? 0 : k.r(i + 10, 0.12, 0.42) * size;
			double h = (i == 0 ? 1.25 : k.r(i + 20, 0.4, 0.95)) * size * (hung ? 1.1 : 1.0);
			double r = (i == 0 ? 0.16 : k.r(i + 30, 0.06, 0.12)) * size;
			int tone = tones[kind == 3 ? (int) (k.r(i + 40) * 3) : kind];
			k.at(Math.cos(a) * out, -0.1, Math.sin(a) * out, 0, Math.sin(a) * (hung ? 4 : 24) * out / size * 2, -Math.cos(a) * (hung ? 4 : 24) * out / size * 2);
			k.mat(CommonTiles.GRAIN, Kit.shade(tone, k.r(i + 50, 0.9, 1.0))).scale(3.0);

			if ((k.v & 1024) != 0) {
				// Light caught in them, down in the dark.
				k.mat(CommonTiles.GRAIN, Kit.shade(tone, k.r(i + 50, 0.42, 0.72))).scale(3.0).bright();
			}

			if (hung) {
				k.lathe(6, r * 1.25, 0, r, h * 0.3, r * 0.5, h * 0.75, 0, h);
			} else {
				k.staves(6, r * 0.9, 0, r, h * 0.78, 0, h);
			}

			k.lit();

			k.end();
		}

		if (hung) {
			k.end();
		}
	}

	/** An oar stuck upright in the salt with something tied to it: 0 a strip of cloth, 1 shells on a cord, 2 the station's nine dots. */
	private static void oar(Kit k) {
		k.at(0, 0, 0, 0, k.r(1, -6, 6), k.r(2, -7, 7));
		k.mat(CommonTiles.WOOD_GREY).post(0, 0, -0.2, 1.9, 0.035, 0.03, 6);
		k.mat(CommonTiles.WOOD_PAINTED, k.pick(3, Kit.TEAL, Kit.RED, Kit.OCHRE)).at(0, 1.85, 0).box(-0.1, 0, -0.018, 0.1, 0.62, 0.018).end();

		switch (k.kind(3)) {
			case 0 -> k.mat(CommonTiles.CANVAS_WORN, k.pick(4, Kit.RED, Kit.OCHRE, Kit.TEAL)).both(true).surface(5, 2, (a, b) -> Kit.p(0.03 + 0.8 * a, 1.72 - 0.22 * b - 0.18 * a * a, 0.1 * Math.sin(a * 7))).both(false);
			case 1 -> {
				k.mat(CommonTiles.ROPE).bar(0.03, 1.7, 0.03, 0.06, 0.95, 0.06, 0.008, 0.008, 3);

				for (int i = 0; i < 5; i++) {
					k.mat(CommonTiles.SHELL, k.pick(10 + i, 0xFFF0C8B0, 0xFFE8E0D0, 0xFFB8D0C8)).ball(0.04 + 0.004 * i, 1.6 - i * 0.14, 0.05, 0.055, 0.05, 0.03, 7, 4, -90, 90);
				}
			}
			default -> k.mat(OutpostsTiles.NINE_DOTS).box(-0.24, 1.2, 0.03, 0.24, 1.68, 0.05);
		}

		k.end();
		k.mat(CommonTiles.GRAIN, WHITE).heap(0, -0.05, 0, 0.32, 0.2, 0.3, k.v, 0.5);
	}
}
