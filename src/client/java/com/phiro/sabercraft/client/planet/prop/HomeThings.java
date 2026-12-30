package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.TechTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import org.joml.Vector3f;

/** Phase 34: what makes a room somebody's own: rugs, curtains, pictures, clocks, lamps, toys, music, work begun and left lying. */
final class HomeThings {
	private HomeThings() {
	}

	static void init() {
		// On the floor.
		PropModels.add("rug_long", Kit.of(k -> rug(k, HomeTiles.RUG_B, 2.4, 1.1)));
		PropModels.add("rug_big", Kit.of(k -> rug(k, HomeTiles.RUG_A, 2.8, 2.0)));
		PropModels.add("rug_round", Kit.of(HomeThings::rugRound));
		PropModels.add("cushions", Kit.of(HomeThings::cushions));
		PropModels.add("screen", Kit.of(HomeThings::screen));
		PropModels.add("chest", Kit.of(HomeThings::chest));
		PropModels.add("books_stack", Kit.of(HomeThings::booksStack));

		// On walls.
		PropModels.add("curtain", Kit.of(HomeThings::curtain));
		PropModels.add("mirror", Kit.of(HomeThings::mirror));
		PropModels.add("clock_wall", Kit.of(HomeThings::clockWall));
		PropModels.add("clock_stand", Kit.of(HomeThings::clockStand));
		PropModels.add("picture", Kit.of(HomeThings::picture));
		PropModels.add("drawings", Kit.of(HomeThings::drawings));
		PropModels.add("photos", Kit.of(HomeThings::photos));
		PropModels.add("coat_rack", Kit.of(HomeThings::coatRack));
		PropModels.add("map_wall", Kit.of(HomeThings::mapWall));

		// Lamps.
		PropModels.add("lamp_table", Kit.of(k -> lampTable(k, true)));
		PropModels.add("lamp_table_off", Kit.of(k -> lampTable(k, false)));
		PropModels.add("lamp_floor", Kit.of(k -> lampFloor(k, true)));
		PropModels.add("lamp_floor_off", Kit.of(k -> lampFloor(k, false)));
		PropModels.add("lamp_oil_hung", Kit.of(k -> lampOil(k, true)));
		PropModels.add("lamp_oil_hung_off", Kit.of(k -> lampOil(k, false)));
		PropModels.add("candles", Kit.of(k -> candles(k, true)));
		PropModels.add("candles_off", Kit.of(k -> candles(k, false)));
		PropModels.add("altar", Kit.of(HomeThings::altar));

		// Toys, music, work.
		PropModels.add("toy_boat", Kit.of(k -> toyBoat(k, 1.0, k.v)));
		PropModels.add("doll", Kit.of(k -> doll(k, k.v)));
		PropModels.add("toy_blocks", Kit.of(HomeThings::toyBlocks));
		PropModels.add("lute", Kit.of(HomeThings::luteStanding));
		PropModels.add("accordion", Kit.of(HomeThings::accordion));
		PropModels.add("music_drum", Kit.of(k -> drums(k, k.kind(3))));
		PropModels.add("harmonium", Kit.of(HomeThings::harmonium));
		PropModels.add("net_table", Kit.of(HomeThings::netTable));
		PropModels.add("desk_papers", Kit.of(HomeThings::desk));
		PropModels.add("desk_things", Kit.of(HomeThings::onDesk));
		PropModels.add("radio", Kit.of(HomeThings::radio));
		PropModels.add("holo_table", Kit.of(k -> holoTable(k, true)));
		PropModels.add("holo_table_off", Kit.of(k -> holoTable(k, false)));
		PropModels.add("jacket_folded", Kit.of(HomeThings::jacketFolded));
	}

	// --- Floor --------------------------------------------------------------------------------------------------

	/** A woven rug along x with fringes at its ends, a little uneven, one corner turned up now and then. */
	private static void rug(Kit k, int tile, double w, double d) {
		boolean turned = k.kind(3) == 2;
		int c = k.pick(1, 0xFFFFFFFF, 0xFFE8D8C8, 0xFFD8DCE0, 0xFFF0D8B8);
		k.mat(tile, c).both(true);
		int na = 10;
		int nb = 6;
		Kit.Surface at = (a, b) -> {
			double x = (a - 0.5) * w;
			double z = (b - 0.5) * d;
			double y = 0.012 + 0.006 * Math.sin(a * 11 + k.v) * Math.sin(b * 7);
			double corner = turned ? Math.max(0, a + b - 1.72) : 0;
			return Kit.p(x - corner * w * 0.45, y + corner * 0.5 * (1 - corner), z - corner * d * 0.4);
		};

		if (tile == HomeTiles.RUG_B) {
			// The runner's picture twice, side by side.
			k.surface(na / 2, nb, (a, b) -> at.at(a * 0.5F, b), null, 0, 0, 1, 1).surface(na / 2, nb, (a, b) -> at.at(0.5F + a * 0.5F, b), null, 0, 0, 1, 1);
		} else {
			k.surface(na, nb, at, null, 0, 0, 1, 1);
		}

		k.both(false);
		k.mat(CommonTiles.ROPE, 0xFFF0E4C8);

		for (int e = 0; e < 2; e++) {
			for (int i = 0; i < 12; i++) {
				if (turned && e == 1 && i > 7) {
					continue;
				}

				double z = (i + 0.5) / 12 * d - d / 2;
				double x = e == 0 ? -w / 2 : w / 2;
				double o = (e == 0 ? -1 : 1) * k.r(i + e * 20, 0.05, 0.09);
				k.onTop(Math.min(x, x + o), z - 0.02, Math.max(x, x + o), z + 0.02, 0.006, 0, 0.3, 0.3, 0.5);
			}
		}
	}

	private static void rugRound(Kit k) {
		double r = k.kind(2) == 0 ? 0.85 : 1.15;
		k.mat(HomeTiles.RUG_ROUND, k.pick(1, 0xFFFFFFFF, 0xFFE8D0C0, 0xFFC8D8E0)).disc(0, 0.014, 0, r, 20, true);
		k.mat(CommonTiles.CANVAS, 0xFF8AA08C).lathe(20, r, 0, r * 0.985, 0.014);
	}

	/** Big cushions on the floor, 1 in a ring as if people had just sat there, 0 in a pile. */
	private static void cushions(Kit k) {
		int kind = k.kind(3);
		int n = kind == 1 ? 5 : 3;

		for (int i = 0; i < n; i++) {
			double a = i * 6.283 / n + k.r(1) * 3;
			double d = kind == 1 ? 0.66 : 0.3;
			int g = i;
			boolean round = k.r(i + 30) < 0.4;
			k.mat(round ? HomeTiles.CUSHION : HomeModels.print(k, i + 3), HomeModels.cloth(k, i + 10)).scale(0.7).at(Math.cos(a) * d, 0, Math.sin(a) * d, k.r(i + 20, 0, 90), 0, kind == 0 && i == 2 ? 12 : 0);

			if (round) {
				k.lathe(14, 0.22, 0, 0.3, 0.04, 0.31, 0.1, 0.26, 0.17, 0.1, 0.175, 0, 0.15);
			} else {
				k.surface(6, 5, (u, v) -> {
					double px = (u - 0.5) * 0.62;
					double pz = (v - 0.5) * 0.62;
					return Kit.p(px, 0.19 * Math.pow(Math.sin(Math.PI * Math.clamp(u, 0.0, 1.0)) * Math.sin(Math.PI * Math.clamp(v, 0.0, 1.0)), 0.35) * (1 - 0.25 * Math.exp(-(px * px + pz * pz) * 30 - g)), pz);
				});
			}

			k.end();
		}

		if (kind == 0) {
			HomeModels.cushionAt(k, 0.05, 0.26, 0, 25, 6, HomeTiles.CUSHION, HomeModels.cloth(k, 9));
		} else if (kind == 1) {
			k.mat(CommonTiles.WOOD_BROWN).bev(-0.3, 0.1, -0.2, 0.3, 0.13, 0.2, 0.01, Kit.ALL).box(-0.26, 0, -0.16, -0.2, 0.1, 0.16).box(0.2, 0, -0.16, 0.26, 0.1, 0.16);
			HomeKitchen.cup(k, -0.12, 0.13, 0.05, k.v, true);
			HomeKitchen.cup(k, 0.1, 0.13, -0.06, k.v + 1, true);
		}
	}

	/** A folding screen of three frames with cloth, 1.8 wide, 1.75 high. */
	private static void screen(Kit k) {
		int c = HomeModels.wood(k, 1);
		int cloth = HomeModels.cloth(k, 2);
		int tile = HomeModels.print(k, 3);
		double x = -0.85;
		double z = 0.12;

		for (int i = 0; i < 3; i++) {
			double a = (i % 2 == 0 ? 24 : -24) + k.r(i + 5, -4, 4);
			k.at(x, 0, z, a).mat(CommonTiles.BOARD_BROWN, c);
			k.box(0, 0, -0.018, 0.035, 1.72, 0.018, Kit.ALL, 1).box(0.58, 0, -0.018, 0.615, 1.72, 0.018, Kit.ALL, 1).box(0.035, 1.6, -0.014, 0.58, 1.65, 0.014).box(0.035, 0.12, -0.014, 0.58, 0.17, 0.014).box(0.035, 0.55, -0.014, 0.58, 0.59, 0.014);
			k.surface(6, 1, (u, v) -> Kit.p(0.02 + 0.58 * u, v < 0.5 ? 1.72 + 0.09 * Math.sin(Math.PI * u) : 1.64, 0.015)).surface(6, 1, (u, v) -> Kit.p(0.6 - 0.58 * u, v < 0.5 ? 1.72 + 0.09 * Math.sin(Math.PI * u) : 1.64, -0.015));
			k.mat(tile, cloth).box(0.035, 0.59, -0.004, 0.58, 1.6, 0.004, Kit.SOUTH | Kit.NORTH);
			k.mat(HomeTiles.PANEL_WOOD, c).onSouth(0.035, 0.17, 0.58, 0.55, 0.004, 0, 0.1, 1, 0.9).onNorth(0.035, 0.17, 0.58, 0.55, -0.004, 0, 0.1, 1, 0.9).end();
			x += 0.62 * Math.cos(Math.toRadians(a));
			z -= 0.62 * Math.sin(Math.toRadians(a));
		}

		// A dress thrown over it.
		k.mat(HomeTiles.FABRIC_FLOWER, HomeModels.cloth(k, 8)).both(true).at(-0.55, 1.8, 0.0, 22).surface(3, 4, (a, b) -> Kit.p((a - 0.5) * 0.4, -Math.abs(b - 0.35) * 1.05, (b < 0.35 ? -0.035 : 0.035) + 0.015 * Math.sin(a * 10))).end().both(false);
	}

	/** A sea chest with iron bands, 1.0 x 0.6 x 0.55: 0 shut, 1 open with what a sailor keeps, 2 carved and painted. */
	private static void chest(Kit k) {
		int kind = k.kind(3);
		int c = HomeModels.wood(k, 1);
		int tile = kind == 2 ? CommonTiles.WOOD_PAINTED : CommonTiles.WOOD_BROWN;
		int tone = kind == 2 ? k.pick(2, Kit.TEAL, Kit.RED, Kit.SEA) : c;
		k.mat(tile, tone);
		k.box(-0.48, 0.04, -0.27, 0.48, 0.4, -0.23).box(-0.48, 0.04, 0.23, 0.48, 0.4, 0.27).box(-0.48, 0.04, -0.23, -0.44, 0.4, 0.23).box(0.44, 0.04, -0.23, 0.48, 0.4, 0.23).box(-0.44, 0.04, -0.23, 0.44, 0.07, 0.23, Kit.UP | Kit.DOWN);
		k.mat(CommonTiles.BOARD_BROWN, Kit.shade(c, 0.8)).bev(-0.5, 0, -0.29, 0.5, 0.06, 0.29, 0.012);
		k.mat(CommonTiles.IRON);

		for (int s = -1; s <= 1; s += 2) {
			k.box(s * 0.32 - 0.025, 0.05, 0.27, s * 0.32 + 0.025, 0.4, 0.28).box(s * 0.32 - 0.025, 0.05, -0.28, s * 0.32 + 0.025, 0.4, -0.27);
			k.at(s * 0.485, 0.27, 0).bow(0, 0, -0.08, 0, 0, 0.08, s * 0.02, -0.08, 0, 0.012, 5, 4).end();
		}

		if (kind == 2) {
			k.mat(HomeTiles.INLAY).onSouth(-0.18, 0.09, 0.18, 0.38, 0.272, 0, 0, 1, 1);
		} else {
			k.mat(CommonTiles.STEEL, 0xFFE8C070).box(-0.05, 0.27, 0.27, 0.05, 0.38, 0.285).mat(CommonTiles.PAINT, 0xFF181818).box(-0.01, 0.3, 0.285, 0.01, 0.34, 0.286);
		}

		k.at(0, 0.4, -0.25, 0, kind == 1 ? -102 : 0, 0);
		// A round lid: staves over it, two ends.
		k.mat(tile, tone).both(true).surface(3, 6, (a, b) -> Kit.p(-0.48 + 0.96 * a, 0.01 + Math.sin(Math.PI * b) * 0.155, 0.25 - Math.cos(Math.PI * b) * 0.262));

		for (int s = -1; s <= 1; s += 2) {
			int g = s;
			k.surface(6, 1, (a, b) -> Kit.p(g * 0.478, 0.01 + (b < 0.5 ? Math.sin(Math.PI * a) * 0.155 : 0), 0.25 - Math.cos(Math.PI * a) * 0.262));
		}

		k.both(false);
		k.mat(CommonTiles.IRON);

		for (int s = -1; s <= 1; s += 2) {
			int g = s;
			k.surface(1, 6, (a, b) -> Kit.p(g * 0.32 - 0.025 + 0.05 * a, 0.012 + Math.sin(Math.PI * b) * 0.163, 0.25 - Math.cos(Math.PI * b) * 0.268));
		}

		k.end();

		if (kind == 1) {
			k.mat(HomeTiles.FABRIC_CHECK, HomeModels.cloth(k, 5)).surface(5, 4, (a, b) -> Kit.p(-0.44 + 0.88 * a, 0.3 + 0.03 * Math.sin(a * 9) * Math.sin(b * 6), -0.23 + 0.46 * b));
			HomeModels.book(k, -0.25, 0.32, 0.02, 0.22, 0.05, 0.17, 20, HomeModels.cloth(k, 6));
			HomeThings.toyBoat(k.at(0.2, 0.33, 0.02, 30), 0.7, k.v);
			k.end();
			k.mat(HomeTiles.PHOTOS).at(-0.02, 0.335, 0.1, -20).onTop(-0.07, -0.09, 0.07, 0.09, 0, 0.5, 0, 1, 0.5).end();
			CommonModels.bottle(k.at(0.05, 0.35, -0.15, 0, 0, 90), 0, 0, 0, 0.045, 0.25, 0xFF6A9080);
			k.end();
			k.mat(HomeTiles.DRAWINGS).at(0, 0.4, -0.25, 0, -12, 0).quarter(k.kind(4), -0.1, 0.16, 0.1, 0.36, -0.142).end();
		}
	}

	private static void booksStack(Kit k) {
		double y = 0;

		for (int i = 0; i < 5 + k.kind(3); i++) {
			double h = k.r(i, 0.035, 0.065);
			HomeModels.book(k, k.r(i + 10, -0.03, 0.03), y, k.r(i + 20, -0.03, 0.03), k.r(i + 30, 0.24, 0.32), h, k.r(i + 40, 0.18, 0.23), k.r(i + 50, -25, 25), HomeModels.cloth(k, i + 60));
			y += h;
		}

		if (k.r(70) < 0.5) {
			HomeKitchen.cup(k, 0, y, 0, k.v, true);
		}

		HomeModels.book(k, 0.33, 0, 0.1, 0.27, 0.05, 0.2, 60, HomeModels.cloth(k, 71));
	}

	// --- Walls ---------------------------------------------------------------------------------------------------

	/** Two curtains and a rod, 1.7 wide, 1.9 long, for a window behind them: the origin at the curtains' lower edge. 0 open, 1 half, 2 drawn. */
	private static void curtain(Kit k) {
		int kind = k.kind(3);
		int c = HomeModels.cloth(k, 1);
		k.mat(CommonTiles.BOARD_BROWN).bar(-0.92, 1.9, -0.4, 0.92, 1.9, -0.4, 0.022, 0.022, 6);

		for (int s = -1; s <= 1; s += 2) {
			k.ball(s * 0.94, 1.9, -0.4, 0.04, 7, 5).box(s * 0.84 - 0.015, 1.87, -0.5, s * 0.84 + 0.015, 1.9, -0.4);
		}

		double wide = kind == 0 ? 0.3 : kind == 1 ? 0.52 : 0.84;

		for (int s = -1; s <= 1; s += 2) {
			int g = s;
			double w = kind == 1 && s > 0 ? 0.3 : wide;
			boolean tied = kind != 2;
			int waves = w < 0.4 ? 5 : 8;
			k.mat(HomeTiles.CURTAIN, c).scale(0).both(true).surface(waves * 2, tied ? 5 : 2, (a, b) -> {
				double t = tied ? 1 - 0.45 * Math.exp(-Math.pow((b - 0.6) * 5, 2)) : 1;
				double from = g < 0 ? -0.86 : 0.86 - w;
				double x = g < 0 ? from + w * a * t : 0.86 - w * (1 - a) * t;
				return Kit.p(x, 1.88 - 1.86 * b, -0.4 + 0.035 * Math.cos(a * Math.PI * waves) * (0.6 + 0.4 * b));
			}).both(false);

			if (tied) {
				double x = s < 0 ? -0.86 + w * 0.28 : 0.86 - w * 0.28;
				k.mat(CommonTiles.ROPE, 0xFFF0D090).hoop(x, 0.77, -0.4, w * 0.3 + 0.01, 0.012, 8, 4, 1).bar(x, 0.76, -0.35, x + 0.01, 0.6, -0.34, 0.008, 0.02, 4);
			}

			k.mat(CommonTiles.IRON);

			for (int i = 0; i < 5; i++) {
				k.hoop((s < 0 ? -0.84 : 0.84 - w + 0.02) + i * (w - 0.04) / 4, 1.89, -0.4, 0.032, 0.006, 5, 3, 0);
			}
		}
	}

	/** 0 round with a rope, 1 upright in a carved frame, 2 a cracked one from a cabin; 0.6 to 1 high over the origin. */
	private static void mirror(Kit k) {
		int kind = k.kind(3);

		if (kind == 0) {
			k.mat(CommonTiles.ROPE).hoop(0, 0.4, -0.47, 0.32, 0.03, 18, 5, 2).tube(0.012, 4, false, -0.2, 0.66, -0.47, 0, 0.92, -0.48, 0.2, 0.66, -0.47);
			k.mat(HomeTiles.MIRROR).at(0, 0.4, -0.475, 0, 90, 0).disc(0, 0, 0, 0.31, 18, true).end();
			k.mat(CommonTiles.IRON).bar(0, 0.92, -0.5, 0, 0.92, -0.45, 0.012, 0.012, 5);
			return;
		}

		double w = kind == 1 ? 0.33 : 0.26;
		double h = kind == 1 ? 1.2 : 0.62;
		int tile = kind == 1 ? CommonTiles.BOARD_BROWN : CommonTiles.STEEL;
		k.mat(HomeTiles.MIRROR).onSouth(-w, 0.05, w, h - 0.05, -0.475, 0, 0, 1, 1);
		k.mat(tile).bev(-w - 0.05, 0, -0.5, w + 0.05, 0.06, -0.445, 0.012, Kit.ALL).bev(-w - 0.05, h - 0.06, -0.5, w + 0.05, h, -0.445, 0.012, Kit.ALL).bev(-w - 0.05, 0.06, -0.5, -w + 0.01, h - 0.06, -0.445, 0.012).bev(w - 0.01, 0.06, -0.5, w + 0.05, h - 0.06, -0.445, 0.012);

		if (kind == 1) {
			k.surface(8, 1, (a, b) -> Kit.p(-w - 0.03 + (w * 2 + 0.06) * a, b < 0.5 ? h + 0.13 * Math.sin(Math.PI * a) : h - 0.01, -0.46));
			k.mat(HomeTiles.INLAY).onSouth(-0.1, h - 0.03, 0.1, h + 0.1, -0.455, 0.2, 0.1, 0.8, 0.5);
		} else {
			k.mat(CommonTiles.PAINT, 0xFF39484E).both(true);
			k.quad(Kit.p(-0.1, 0.55, -0.473), Kit.p(-0.02, 0.33, -0.473), Kit.p(-0.012, 0.33, -0.473), Kit.p(-0.095, 0.55, -0.473), 0, 0, 0.1, 0.1).quad(Kit.p(-0.02, 0.335, -0.473), Kit.p(0.2, 0.2, -0.473), Kit.p(0.2, 0.193, -0.473), Kit.p(-0.02, 0.325, -0.473), 0, 0, 0.1, 0.1)
					.quad(Kit.p(-0.02, 0.33, -0.473), Kit.p(-0.12, 0.1, -0.473), Kit.p(-0.112, 0.1, -0.473), Kit.p(-0.012, 0.33, -0.473), 0, 0, 0.1, 0.1).both(false);
		}
	}

	private static void clockWall(Kit k) {
		k.at(0, 0.3, 0);

		if (k.kind(2) == 0) {
			k.mat(CommonTiles.STEEL, 0xFFE8C070).at(0, 0, -0.5, 0, 90, 0).lathe(16, 0.24, 0, 0.26, 0.03, 0.24, 0.06, 0.21, 0.05).mat(TechTiles.DIAL).disc(0, 0.048, 0, 0.225, 16, true).end();
		} else {
			int c = Tech.ENAMELS[new int[] {1, 5, 3}[(int) (k.r(6) * 2.99)]];
			k.mat(TechTiles.ENAMEL, c).bev(-0.2, -0.22, -0.5, 0.2, 0.22, -0.37, 0.025, Kit.ALL).mat(TechTiles.GRAPHITE).box(-0.18, 0.22, -0.48, 0.18, 0.26, -0.39).box(-0.185, -0.185, -0.37, 0.185, 0.185, -0.357);
			k.mat(TechTiles.DIAL).at(0, 0, -0.355, 0, 90, 0).disc(0, 0, 0, 0.17, 14, true).end();
			// Weights and pendulum.
			k.mat(CommonTiles.STEEL, 0xFFE8C070).bar(0, -0.22, -0.42, 0.05, -0.62, -0.42, 0.006, 0.006, 4).at(0.055, -0.66, -0.42, 0, 90, 0).lathe(10, 0.055, -0.008, 0.055, 0.008, 0, 0.012).end();
			k.chain(-0.1, -0.22, -0.42, 0.5, 0.025).mat(CommonTiles.IRON).at(-0.1, -0.88, -0.42).staves(7, 0, 0, 0.03, 0.01, 0.03, 0.15, 0, 0.17).end();
		}

		k.end();
	}

	/** A tall clock on the floor, 0.55 wide, 2.05 high: a case of enamelled sheet, the tide on a small screen below. */
	private static void clockStand(Kit k) {
		int c = Tech.ENAMELS[new int[] {4, 1, 5}[k.kind(3)]];
		k.mat(TechTiles.GRAPHITE);
		k.bev(-0.28, 0, -0.2, 0.28, 0.12, 0.2, 0.02).mat(TechTiles.ENAMEL, c).bev(-0.25, 0.12, -0.18, 0.25, 0.5, 0.17, 0.012, Kit.ALL).box(-0.19, 0.5, -0.15, -0.15, 1.42, 0.13, Kit.ALL, 1).box(0.15, 0.5, -0.15, 0.19, 1.42, 0.13, Kit.ALL, 1).box(-0.15, 0.5, -0.15, 0.15, 1.42, -0.12,
				Kit.ALL, 1);
		k.bev(-0.27, 1.42, -0.19, 0.27, 1.92, 0.17, 0.015, Kit.ALL).bev(-0.3, 1.9, -0.21, 0.3, 1.95, 0.2, 0.01, Kit.ALL);
		k.mat(TechTiles.GRAPHITE).bev(-0.12, 1.95, -0.1, 0.12, 2.01, 0.1, 0.01, Kit.ALL);
		k.mat(TechTiles.GRAPHITE).box(-0.18, 0.2, 0.165, 0.18, 0.44, 0.176).mat(TechTiles.TIDE).bright().onSouth(-0.16, 0.22, 0.16, 0.42, 0.178, 0, 0, 1, 0.62).lit();
		k.mat(TechTiles.DIAL).at(0, 1.67, 0.174, 0, 90, 0).disc(0, 0, 0, 0.215, 16, true).end();
		k.mat(CommonTiles.STEEL, 0xFFE8C070).at(0, 1.42, 0, 0, 0, k.r(4, -7, 7)).bar(0, 0, 0, 0, -0.62, 0, 0.007, 0.007, 4).at(0, -0.66, 0, 0, 90, 0).lathe(12, 0.085, -0.012, 0.085, 0.012, 0, 0.018).end().end();
		k.mat(CommonTiles.IRON).at(-0.09, 0.8, -0.04).staves(7, 0, 0, 0.03, 0.01, 0.03, 0.2, 0, 0.22).end().at(0.09, 0.95, -0.04).staves(7, 0, 0, 0.03, 0.01, 0.03, 0.2, 0, 0.22).end();
		k.mat(CommonTiles.ROPE).bar(-0.09, 1.02, -0.04, -0.09, 1.42, -0.04, 0.004, 0.004, 3).bar(0.09, 1.17, -0.04, 0.09, 1.42, -0.04, 0.004, 0.004, 3);
	}

	/** One painting in a frame, 0.8 x 0.8 with its lower edge at the origin: 0-7 the picture; frame and tilt by chance. */
	private static void picture(Kit k) {
		int kind = k.kind(8);
		double s = 0.34;
		k.at(0, 0.8, -0.47, 0, 0, k.r(1) < 0.25 ? k.r(2, -4, 4) : 0).at(0, -0.4, 0);
		k.mat(kind < 4 ? HomeTiles.PICTURES_A : HomeTiles.PICTURES_B).quarter(kind & 3, -s, -s, s, s, 0);
		int c = k.pick(3, 0xFFFFFFFF, 0xFFE8D0A0, 0xFFB89880);
		boolean gold = k.r(4) < 0.3;
		k.mat(gold ? CommonTiles.STEEL : CommonTiles.BOARD_BROWN, gold ? 0xFFE8C070 : c);
		double o = s + 0.05;
		k.bev(-o, -o, -0.03, o, -s, 0.025, 0.012, Kit.ALL).bev(-o, s, -0.03, o, o, 0.025, 0.012, Kit.ALL).bev(-o, -s, -0.03, -s, s, 0.025, 0.012).bev(s, -s, -0.03, o, s, 0.025, 0.012);
		k.mat(CommonTiles.ROPE).bar(-0.2, o, -0.01, 0, o + 0.13, -0.02, 0.006, 0.006, 3).bar(0.2, o, -0.01, 0, o + 0.13, -0.02, 0.006, 0.006, 3).mat(CommonTiles.IRON).bar(0, o + 0.13, -0.03, 0, o + 0.13, 0.01, 0.01, 0.01, 5);
		k.end().end();
	}

	/** Children's drawings pinned to a wall, over each other. */
	private static void drawings(Kit k) {
		int n = 4;

		for (int i = 0; i < n; i++) {
			double s = k.r(i + 9, 0.15, 0.2);
			k.at(-0.42 + (i % 2) * 0.42 + (i / 2) * 0.22 + k.r(i, -0.05, 0.05), 0.24 + (i / 2) * 0.4 + k.r(i + 4, -0.04, 0.04), -0.494 + i * 0.002, 0, 0, k.r(i + 14, -9, 9));
			k.mat(HomeTiles.DRAWINGS, k.pick(i + 30, 0xFFFFFFFF, 0xFFF8F0D8, 0xFFE8F0F0)).both(true).surface(2, 2, (a, b) -> Kit.p((a - 0.5) * 2 * s, (0.5 - b) * 2 * s, 0.03 * Math.max(0, a + b - 1.4)), null, ((i + k.v) & 1) * 0.5, ((i + k.v) >> 1 & 1) * 0.5, ((i + k.v) & 1) * 0.5 + 0.5,
					((i + k.v) >> 1 & 1) * 0.5 + 0.5).both(false);
			k.mat(CommonTiles.PAINT, k.pick(i + 20, Kit.RED, Kit.OCHRE, Kit.TEAL)).at(0, s - 0.02, 0.003, 0, 90, 0).lathe(6, 0.016, 0, 0.012, 0.012, 0, 0.014).end();
			k.end();
		}
	}

	/** Five small photographs in frames of all kinds, about 1.1 wide. */
	/** Photos in frames on a wall; from variant 16 on a single one that stands on the floor and leans back. */
	private static void photos(Kit k) {
		if (k.v >= 4096) {
			k.at(0, 0.17, 0.06, 0, -12, 0).mat(HomeTiles.PHOTOS).quarter(k.v & 3, -0.12, -0.138, 0.12, 0.138, 0.008);
			k.mat(CommonTiles.BOARD_BROWN, HomeModels.wood(k, 20)).bev(-0.145, -0.163, -0.02, 0.145, 0.163, 0.007, 0.007, Kit.ALL).end();
			return;
		}

		double[] x = {-0.42, -0.1, 0.24, 0.46, -0.3};
		double[] y = {0.55, 0.62, 0.5, 0.82, 0.2};

		for (int i = 0; i < 5; i++) {
			double s = k.r(i + 5, 0.095, 0.13);
			k.at(x[i], y[i], -0.48, 0, 0, k.r(i, -3, 3)).mat(HomeTiles.PHOTOS).quarter((i + k.v) & 3, -s, -s * 1.15, s, s * 1.15, 0.008);
			k.mat(k.r(i + 10) < 0.4 ? CommonTiles.IRON : CommonTiles.BOARD_BROWN, HomeModels.wood(k, i + 20)).bev(-s - 0.025, -s * 1.15 - 0.025, -0.02, s + 0.025, s * 1.15 + 0.025, 0.007, 0.007);
			k.end();
		}

		// A dried flower stuck behind one.
		k.mat(CommonTiles.TUFT).at(-0.02, 0.72, -0.46, 0, 0, -25).onSouth(-0.08, 0, 0.08, 0.2, 0, 0, 0, 1, 1).end();
	}

	/** Pegs with coats, a hat, a bag; the pegs 1.65 over the origin (the floor); 1.2 wide. */
	private static void coatRack(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN, HomeModels.wood(k, 1)).bev(-0.6, 1.58, -0.5, 0.6, 1.72, -0.465, 0.01, Kit.ALL).box(-0.62, 1.82, -0.5, 0.62, 1.85, -0.26);

		// (Away from the walls it stands on two posts.)
		boolean wall = k.reaches(0, 1.65, -0.45, 0, 0, -1, 0.3);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * 0.5, 1.72, -0.48, s * 0.5, 1.82, -0.32, 0.02, 0.02);

			if (!wall) {
				k.beam(s * 0.56, -0.02, -0.48, s * 0.56, 1.84, -0.48, 0.05, 0.05).beam(s * 0.56, 0.03, -0.74, s * 0.56, 0.03, -0.2, 0.05, 0.05);
			}
		}

		for (int i = 0; i < 4; i++) {
			double x = -0.45 + i * 0.3;
			k.mat(CommonTiles.IRON).bar(x, 1.64, -0.47, x, 1.66, -0.37, 0.012, 0.014, 5);
			int what = (i + k.v) % 4;

			switch (what) {
				case 0, 2 -> {
					int c = what == 0 ? k.pick(i + 4, 0xFFE8B840, 0xFF7C9088, 0xFF9C6850) : HomeModels.cloth(k, i + 5);
					double l = what == 0 ? 1.05 : 0.8;
					// A coat: narrow at the peg, sleeves hanging.
					k.mat(what == 0 ? CommonTiles.CANVAS : HomeTiles.KNIT, c).both(true).surface(6, 5, (a, b) -> {
						double w = 0.05 + 0.2 * Math.pow(b, 0.45);
						return Kit.p(x + (a - 0.5) * 2 * w, 1.66 - l * b, -0.36 + 0.05 * Math.sin(a * Math.PI) - (Math.abs(a - 0.5) > 0.4 ? 0.09 : 0) + 0.018 * Math.sin(a * 16));
					}).both(false);
					k.mat(what == 0 ? CommonTiles.CANVAS : HomeTiles.KNIT, Kit.shade(c, 0.86));

					for (int s = -1; s <= 1; s += 2) {
						k.bar(x + s * 0.12, 1.5, -0.37, x + s * 0.2, 0.98, -0.33, 0.05, 0.045, 6);
					}
				}
				case 1 -> {
					k.mat(CommonTiles.LEATHER, 0xFFB08858).bev(x - 0.13, 1.02, -0.48, x + 0.13, 1.28, -0.36, 0.025).box(x - 0.13, 1.16, -0.36, x + 0.13, 1.29, -0.35);
					k.both(true).surface(1, 5, (a, b) -> Kit.p(x + (b - 0.5) * 0.2, 1.28 + 0.38 * Math.sin(Math.PI * b), -0.4 + 0.03 * a)).both(false);
				}
				default -> {
					k.mat(HomeTiles.FABRIC_CHECK, HomeModels.cloth(k, i + 8)).both(true).surface(2, 6, (a, b) -> Kit.p(x - 0.05 + 0.1 * a + 0.03 * Math.sin(b * 7), 1.67 - (b < 0.35 ? (0.35 - b) * 1.4 : (b - 0.35) * 1.3), (b < 0.35 ? -0.42 : -0.36) + 0.01 * a)).both(false);
				}
			}
		}

		// On the board: a hat, a box.
		k.mat(CommonTiles.LEATHER, k.pick(20, 0xFF8A6A48, 0xFF50686C)).latheAt(-0.3, 1.85, -0.37, 12, 0.17, 0, 0.17, 0.012, 0.095, 0.02, 0.085, 0.12, 0.05, 0.13, 0, 0.115);
		k.mat(HomeTiles.WICKER).bev(0.1, 1.85, -0.48, 0.45, 2.02, -0.27, 0.02);
	}

	/** A wool jacket folded for somebody else, collar up, 0.46 wide on a table: one sleeve across it, a row of buttons, the lowest sewn on with another thread. */
	private static void jacketFolded(Kit k) {
		int wool = 0xFF4C6A70;
		k.mat(HomeTiles.KNIT, wool);

		for (int i = 0; i < 3; i++) {
			double in = i * 0.008;
			k.mat(HomeTiles.KNIT, Kit.shade(wool, 0.82 + i * 0.09)).bev(-0.23 + in, i * 0.034, -0.17 + in, 0.23 - in * 1.6, 0.036 + i * 0.034, 0.17 - in * 0.6, 0.012);
		}

		// The lining where the collar is open, the collar round it.
		k.mat(HomeTiles.LINEN, 0xFFD8C8A8).bev(-0.07, 0.1, -0.165, 0.07, 0.112, -0.05, 0.004);
		k.mat(HomeTiles.KNIT, Kit.shade(wool, 0.74));

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * 0.085, 0.118, -0.165, s * 0.012, 0.114, -0.03, 0.05, 0.022);
		}

		k.beam(-0.095, 0.124, -0.16, 0.095, 0.124, -0.16, 0.035, 0.03);
		k.mat(HomeTiles.KNIT, Kit.shade(wool, 0.92)).bar(-0.2, 0.118, 0.13, 0.13, 0.12, 0.07, 0.03, 0.026, 8);
		k.mat(HomeTiles.KNIT, Kit.shade(wool, 0.68)).bar(0.125, 0.12, 0.071, 0.165, 0.12, 0.064, 0.03, 0.03, 8);

		for (int i = 0; i < 4; i++) {
			double z = -0.02 + i * 0.03;
			k.mat(CommonTiles.PAINT, i == 3 ? 0xFFFFF0C0 : 0xFFC8B080).latheAt(0.012, 0.104, z, 8, 0.0095, 0, 0.0095, 0.005, 0.0, 0.007);
		}

		k.mat(CommonTiles.PAINT, Kit.RED).box(0.006, 0.1105, 0.068, 0.018, 0.1125, 0.072);
	}

	/** The basin on a wall, 1.6 x 1.6 with its lower edge at the origin, courses in thread, notes round it. */
	private static void mapWall(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN, HomeModels.wood(k, 1));
		k.bar(-0.86, 1.62, -0.47, 0.86, 1.62, -0.47, 0.025, 0.025, 6).bar(-0.86, 0.0, -0.46, 0.86, 0.0, -0.46, 0.025, 0.025, 6);
		k.mat(HomeTiles.MAP_BIG).surface(6, 6, (a, b) -> Kit.p((a - 0.5) * 1.6, 1.62 - 1.62 * b, -0.485 + 0.025 * Math.sin(Math.PI * b) * Math.sin(a * 5 + k.v)), null, 0, 0, 1, 1);
		double[][] pins = {{-0.55, 1.2}, {-0.1, 0.95}, {0.35, 1.25}, {0.5, 0.5}, {-0.3, 0.4}};
		int n = 3 + k.kind(3);

		for (int i = 0; i < Math.min(n, pins.length); i++) {
			k.mat(CommonTiles.PAINT, i == 0 ? Kit.OCHRE : Kit.RED).ball(pins[i][0], pins[i][1], -0.435, 0.02, 6, 4);

			if (i > 0) {
				k.mat(CommonTiles.PAINT, Kit.RED).bar(pins[i - 1][0], pins[i - 1][1], -0.44, pins[i][0], pins[i][1], -0.44, 0.005, 0.005, 3);
			}
		}

		k.mat(CommonTiles.CANVAS, 0xFFF0E4C0).at(0.62, 0.95, -0.458, 0, 0, -6).onSouth(-0.12, -0.14, 0.12, 0.14, 0, 0, 0, 0.3, 0.3).mat(CommonTiles.SCRIPT, 0xFF4A4440).onSouth(-0.1, -0.12, 0.1, 0.12, 0.002, 0, 0.3, 0.8, 1).end();
		k.mat(CommonTiles.CANVAS, 0xFFE8F0E0).at(-0.6, 0.62, -0.458, 0, 0, 5).onSouth(-0.1, -0.1, 0.1, 0.1, 0, 0, 0, 0.3, 0.3).mat(CommonTiles.SCRIPT, 0xFF8C3A30).onSouth(-0.08, -0.08, 0.08, 0.08, 0.002, 0.2, 0, 0.9, 0.7).end();
	}

	// --- Lamps ---------------------------------------------------------------------------------------------------

	/** An oil lamp or one with a shade, 0.35 to 0.5 high, for tables. */
	private static void lampTable(Kit k, boolean lit) {
		if (k.kind(3) == 0) {
			k.mat(CommonTiles.STEEL, 0xFFE8C070).lathe(10, 0.085, 0, 0.09, 0.015, 0.04, 0.04, 0.035, 0.07, 0.085, 0.1, 0.09, 0.14, 0.045, 0.18, 0.05, 0.2, 0.05, 0.22).hoop(0.11, 0.13, 0, 0.03, 0.007, 7, 3, 2);
			glow(k, 0.26, 0.022, lit);
			k.glass(CommonTiles.PAINT, lit ? 0xFFE8B0 : 0xC8D8D8, lit ? 90 : 70).lathe(10, 0.045, 0.22, 0.062, 0.29, 0.05, 0.36, 0.034, 0.42, 0.034, 0.47);
		} else {
			boolean cloth = k.kind(3) == 1;
			k.mat(HomeTiles.CROCKERY, HomeKitchen.glaze(k.v)).scale(0.5).lathe(10, 0.07, 0, 0.075, 0.015, 0.06, 0.03, 0.095, 0.1, 0.085, 0.16, 0.03, 0.21, 0.025, 0.24);
			int c = HomeModels.cloth(k, 4);
			k.mat(CommonTiles.STEEL, 0xFFE8C070).bar(0, 0.22, 0, 0, 0.42, 0, 0.006, 0.006, 4);
			shade(k, 0.24, 0.43, 0.16, 0.1, cloth ? HomeTiles.FABRIC_WAVE : CommonTiles.CANVAS, c, lit);
			glow(k, 0.29, 0.028, lit);
		}
	}

	/** A flame or a small bulb at a height. */
	private static void glow(Kit k, double y, double r, boolean lit) {
		if (lit) {
			k.mat(CommonTiles.LAMP_WARM, 0xFFFFE8B0).bright().ball(0, y, 0, r, r * 1.5, r, 6, 4, -90, 90).lit();
		}
	}

	/** A lampshade of cloth between two heights, shining through when lit. */
	private static void shade(Kit k, double y0, double y1, double r0, double r1, int tile, int colour, boolean lit) {
		k.mat(tile, lit ? Kit.mix(colour, 0xFFFFE0A0, 0.55) : colour).both(true).scale(0.5);

		if (lit) {
			k.bright();
		}

		k.lathe(12, r0, y0, r1, y1).lit().both(false);
		k.mat(CommonTiles.ROPE, 0xFFF0D090).hoop(0, y0, 0, r0, 0.006, 12, 3, 1).hoop(0, y1, 0, r1, 0.006, 12, 3, 1);
		k.mat(CommonTiles.IRON).bar(-r1, y1 - 0.01, 0, r1, y1 - 0.01, 0, 0.004, 0.004, 3).bar(0, y1 - 0.01, -r1, 0, y1 - 0.01, r1, 0.004, 0.004, 3);
	}

	/** On the floor, 1.7 high: 0 a shade on a turned post, 1 an iron crook with a hanging lantern, 2 three arms. */
	private static void lampFloor(Kit k, boolean lit) {
		int kind = k.kind(3);

		if (kind == 0) {
			k.mat(CommonTiles.BOARD_BROWN, HomeModels.wood(k, 1)).lathe(12, 0.2, 0, 0.21, 0.03, 0.1, 0.06, 0.05, 0.1).staves(8, 0.05, 0.1, 0.03, 0.2, 0.024, 0.7, 0.045, 0.75, 0.024, 0.8, 0.022, 1.35);
			shade(k, 1.28, 1.6, 0.29, 0.16, HomeTiles.FABRIC_FLOWER, HomeModels.cloth(k, 2), lit);
			k.mat(CommonTiles.IRON).bar(0, 1.34, 0, 0, 1.6, 0, 0.012, 0.012, 5).bar(0, 1.4, 0, 0.1, 1.38, 0.05, 0.006, 0.006, 4);
			glow(k, 1.44, 0.04, lit);
			k.mat(CommonTiles.ROPE, 0xFFF0D090).bar(0.1, 1.38, 0.05, 0.1, 1.12, 0.05, 0.004, 0.004, 3).ball(0.1, 1.11, 0.05, 0.014, 5, 4);
		} else if (kind == 1) {
			k.mat(CommonTiles.IRON);

			for (int i = 0; i < 3; i++) {
				k.at(0, 0, 0, i * 120 + 30).bow(0.03, 0.12, 0, 0.24, 0.0, 0, 0.02, 0.1, 0, 0.014, 5, 4).end();
			}

			k.staves(7, 0.022, 0.05, 0.018, 1.55).soft(0.016, 5, 0, 1.55, 0, 0.03, 1.72, 0, 0.16, 1.77, 0, 0.27, 1.68, 0, 0.27, 1.58, 0);
			k.at(0.27, 1.2, 0);
			CommonLamps.lantern(k, 6, 0.09, 0.24, lit, 0xFFFFFFFF);
			k.end();
			k.mat(CommonTiles.IRON).hoop(0.27, 1.55, 0, 0.026, 0.006, 6, 3, 2);
		} else {
			k.mat(CommonTiles.STEEL, 0xFFD8B070).lathe(10, 0.18, 0, 0.19, 0.03, 0.06, 0.06, 0.03, 0.12).staves(8, 0.022, 0.12, 0.018, 1.2, 0.04, 1.24, 0.018, 1.28, 0.016, 1.45, 0, 1.48);

			for (int i = 0; i < 3; i++) {
				k.at(0, 0, 0, i * 120 + 10).mat(CommonTiles.STEEL, 0xFFD8B070).soft(0.012, 4, 0, 1.24, 0, 0.12, 1.2, 0, 0.22, 1.28, 0, 0.23, 1.38, 0).latheAt(0.23, 1.38, 0, 8, 0.02, 0, 0.055, 0.02, 0.055, 0.03, 0, 0.03);
				candle(k, 0.23, 1.41, 0, 0.022, 0.1 + 0.04 * i, lit);
				k.end();
			}
		}
	}

	/** A brass ship's lamp on three chains from the ceiling: the origin's block is the one under the ceiling; its light 0.05 over the origin. */
	private static void lampOil(Kit k, boolean lit) {
		double up = k.over(0, 0);

		if (up == 0.0) {
			k.mat(CommonTiles.IRON).lathe(8, 0, 0.94, 0.02, 0.94, 0.07, 0.97, 0.06, 1.0);
		} else {
			// (On a chain from a high ceiling.)
			k.mat(CommonTiles.IRON).lathe(8, 0, 0.94 + up, 0.02, 0.94 + up, 0.07, 0.97 + up, 0.06, 1.0 + up).chain(0, 0.97 + up, 0, up + 0.05, 0.045);
		}

		for (int i = 0; i < 3; i++) {
			double a = Math.toRadians(i * 120 + 90);
			k.mat(CommonTiles.STEEL, 0xFFD8B070).bar(0, 0.95, 0, Math.cos(a) * 0.17, 0.32, Math.sin(a) * 0.17, 0.007, 0.007, 4);
		}

		k.hoop(0, 0.3, 0, 0.175, 0.012, 12, 4, 1);

		// Three arms from the ring down to the bowl.
		for (int i = 0; i < 3; i++) {
			double a = Math.toRadians(i * 120 + 90);
			k.bar(Math.cos(a) * 0.17, 0.3, Math.sin(a) * 0.17, Math.cos(a) * 0.105, -0.06, Math.sin(a) * 0.105, 0.007, 0.007, 4);
		}

		k.mat(CommonTiles.STEEL, 0xFFE8C070).lathe(12, 0, -0.17, 0.05, -0.16, 0.1, -0.1, 0.11, -0.04, 0.05, 0.0, 0.05, 0.03);
		// Shade above and glass.
		k.mat(k.kind(2) == 0 ? HomeTiles.ENAMEL : HomeTiles.COPPER, k.kind(2) == 0 ? k.pick(1, 0xFF7CA090, 0xFFF0ECE0, 0xFFB85848) : 0xFFFFFFFF).both(true).lathe(14, 0.25, 0.17, 0.19, 0.27, 0.06, 0.36, 0.05, 0.4).both(false);
		glow(k, 0.07, 0.025, lit);
		k.glass(CommonTiles.PAINT, lit ? 0xFFE8B0 : 0xC8D8D8, lit ? 100 : 70).lathe(10, 0.05, 0.03, 0.07, 0.09, 0.055, 0.17, 0.038, 0.24, 0.038, 0.3);

		if (lit) {
			k.mat(CommonTiles.LAMP_WARM, 0xFFFFD890).bright().at(0, 0.172, 0, 0, 180, 0).lathe(14, 0.1, -0.03, 0.235, 0.0).end().lit();
		}
	}

	/** One candle standing on y, h high, with wax run down. */
	static void candle(Kit k, double x, double y, double z, double r, double h, boolean lit) {
		k.at(x, y, z).mat(HomeTiles.WAX, k.pick((int) (h * 100), 0xFFFFFFFF, 0xFFF0D8B0, 0xFFE8C0A0)).scale(0.3).staves(6, r * 1.5, 0, r * 1.05, 0.012, r, h * 0.92, r * 0.85, h, 0, h * 0.97);
		k.mat(CommonTiles.PAINT, 0xFF282420).bar(0, h * 0.95, 0, 0.002, h + 0.018, 0, 0.003, 0.003, 3);

		if (lit) {
			k.mat(CommonTiles.LAMP_WARM, 0xFFFFE8B0).bright().at(0.002, h + 0.032, 0).lathe(5, 0, -0.018, 0.0105, -0.002, 0.007, 0.012, 0, 0.034).end().lit();
		}

		k.end();
	}

	/** 0 seven on a slab, 1 three in a dish, 2 stuck on a ship's timber and shells. */
	private static void candles(Kit k, boolean lit) {
		int kind = k.kind(3);

		if (kind == 0) {
			k.mat(HomeTiles.ENAMEL, 0xFFB8B0A4).bev(-0.26, 0, -0.17, 0.26, 0.04, 0.17, 0.012);
			k.spot(HomeTiles.WAX, 0xFFFFFFFF, 0, 0.0415, 0, 0.3);

			for (int i = 0; i < 7; i++) {
				candle(k, -0.18 + (i % 4) * 0.12 + (i / 4) * 0.05, 0.04, -0.07 + (i / 4) * 0.13 + k.r(i, -0.02, 0.02), k.r(i + 10, 0.02, 0.034), k.r(i + 20, 0.06, 0.24), lit || i == 9);
			}
		} else if (kind == 1) {
			k.mat(CommonTiles.STEEL, 0xFFD8B070).lathe(12, 0.09, 0, 0.13, 0.02, 0.12, 0.022, 0, 0.012);
			candle(k, -0.04, 0.015, 0.02, 0.026, 0.17, lit);
			candle(k, 0.045, 0.015, 0.03, 0.024, 0.1, lit);
			candle(k, 0.01, 0.015, -0.045, 0.026, 0.13, lit);
		} else {
			k.mat(CommonTiles.WOOD_GREY).at(0, 0, 0, 8).bev(-0.36, 0, -0.07, 0.36, 0.1, 0.07, 0.02);

			for (int i = 0; i < 5; i++) {
				candle(k, -0.28 + i * 0.14, 0.1, k.r(i, -0.025, 0.025), k.r(i + 10, 0.02, 0.028), k.r(i + 20, 0.05, 0.19), lit);
			}

			k.end();
			CommonWild.shell(k.other(k.v), -0.2, 0.01, 0.14, 0.1);
			CommonWild.shell(k.other(k.v + 1), 0.12, 0.01, 0.15, 0.08);
		}
	}

	/** A small altar at home: a step of inlaid wood, a little dead lamp in a niche, candles, shells, a name strip. 1.0 x 1.35 x 0.5. */
	private static void altar(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN, 0xFFB89880).bev(-0.5, 0, -0.45, 0.5, 0.08, 0.25, 0.015, Kit.ALL).box(-0.45, 0.08, -0.43, 0.45, 0.62, 0.15).bev(-0.5, 0.62, -0.46, 0.5, 0.68, 0.2, 0.015, Kit.ALL);
		k.mat(HomeTiles.INLAY).onSouth(-0.43, 0.1, 0.0, 0.6, 0.153, 0, 0, 1, 1).onSouth(0.0, 0.1, 0.43, 0.6, 0.153, 1, 0, 0, 1);
		// The niche: back, sides, an arch.
		k.mat(CommonTiles.BOARD_BROWN, 0xFFB89880).box(-0.32, 0.68, -0.45, -0.26, 1.15, -0.18, Kit.ALL, 1).box(0.26, 0.68, -0.45, 0.32, 1.15, -0.18, Kit.ALL, 1);
		k.mat(HomeTiles.CURTAIN, Kit.NAVY).onSouth(-0.27, 0.68, 0.27, 1.3, -0.43, 0, 0, 1, 1);
		k.mat(CommonTiles.BOARD_BROWN, 0xFFB89880).both(true).surface(10, 1, (a, b) -> Kit.p(-Math.cos(Math.PI * a) * 0.32, 1.13 + Math.sin(Math.PI * a) * 0.24, b < 0.5 ? -0.45 : -0.16)).surface(10, 1, (a, b) -> Kit.p(-Math.cos(Math.PI * a) * (0.25 + 0.08 * (1 - b)),
				1.12 + Math.sin(Math.PI * a) * (0.18 + 0.07 * (1 - b)), -0.165)).both(false);
		k.at(0, 0.68, -0.3);
		CommonLamps.lantern(k, 6, 0.1, 0.28, false, 0xFFE8C890);
		k.end();
		k.mat(HomeTiles.LACE).both(true).surface(1, 3, (a, b) -> Kit.p(-0.36 + 0.72 * a, b > 0.7 ? 0.54 : 0.686, Math.min(0.205, -0.15 + 0.52 * b))).both(false);
		candle(k, -0.4, 0.68, -0.05, 0.026, 0.2, true);
		candle(k, 0.4, 0.68, -0.05, 0.026, 0.14, true);
		candle(k, -0.33, 0.68, 0.08, 0.022, 0.08, true);
		HomeKitchen.bowl(k.at(0.18, 0.688, 0.05), 0.08, 0.05, k.v);
		k.mat(CommonTiles.ROCK_SALT).disc(0, 0.04, 0, 0.07, 9, true).end();
		CommonWild.shell(k.other(k.v), -0.12, 0.69, 0.08, 0.08);
		// Strips of cloth with names tied to the arch.
		for (int i = 0; i < 4; i++) {
			double a = Math.PI * (0.2 + 0.2 * i);
			double x = -Math.cos(a) * 0.33;
			double y = 1.12 + Math.sin(a) * 0.25;
			k.mat(CommonTiles.CANVAS, HomeModels.cloth(k, i + 5)).both(true).quad(Kit.p(x - 0.018, y, -0.15), Kit.p(x - 0.02, y - 0.24, -0.13), Kit.p(x + 0.02, y - 0.22, -0.13), Kit.p(x + 0.018, y, -0.15), 0, 0, 0.1, 0.6).both(false);
		}
	}

	// --- Toys ------------------------------------------------------------------------------------------------------

	/** A carved boat with a sail, 0.45 long at size 1, its bows to +x; colours by the number. */
	static void toyBoat(Kit k, double s, int v) {
		Kit o = k.other(v);
		int c = o.pick(3, Kit.RED, Kit.TEAL, Kit.OCHRE, Kit.SEA);
		k.at(0, 0, 0).size(s);
		k.mat(CommonTiles.PAINT, c).both(true);

		for (int side = -1; side <= 1; side += 2) {
			int g = side;
			k.surface(5, 2, (a, b) -> {
				double x = -0.2 + 0.44 * a;
				double w = 0.075 * Math.pow(Math.max(0, 1 - Math.pow(a, 2.4)), 0.8);
				return Kit.p(x, 0.1 + 0.03 * a * a - 0.1 * b, g * w * (1 - 0.65 * b * b));
			});
		}

		k.quad(Kit.p(-0.2, 0.1, -0.075), Kit.p(-0.2, 0, -0.026), Kit.p(-0.2, 0, 0.026), Kit.p(-0.2, 0.1, 0.075), 0, 0, 0.3, 0.3).both(false);
		k.mat(CommonTiles.BOARD_BROWN, 0xFFF0D8B0).surface(5, 1, (a, b) -> {
			double w = 0.07 * Math.pow(Math.max(0, 1 - Math.pow(a, 2.4)), 0.8);
			return Kit.p(-0.2 + 0.42 * a, 0.085 + 0.02 * a * a, (b * 2 - 1) * w);
		});
		k.bar(0.02, 0.09, 0, 0.02, 0.42, 0, 0.008, 0.006, 5).bar(0.02, 0.15, 0, -0.2, 0.15, 0.03, 0.005, 0.005, 4).box(-0.15, 0.085, -0.035, -0.07, 0.13, 0.035);
		k.mat(CommonTiles.CANVAS, o.pick(5, 0xFFF4ECDC, 0xFFE8C8A0, 0xFFB8D0D0)).both(true).quad(Kit.p(0.015, 0.4, 0), Kit.p(-0.19, 0.16, 0.03), Kit.p(0.015, 0.16, 0), Kit.p(0.015, 0.4, 0), 0, 0, 0.5, 0.5).quad(Kit.p(0.025, 0.38, 0), Kit.p(0.03, 0.14, 0), Kit.p(0.21, 0.13, 0), Kit.p(0.025, 0.38, 0), 0, 0, 0.5, 0.5)
				.both(false);
		k.sign(12, 0xFFB85040, -0.045, 0.23, 0.012, 0.09).end();
	}

	/** A rag doll sitting, 0.4 high; dress and hair by the number. */
	static void doll(Kit k, int v) {
		Kit o = k.other(v);
		int dress = o.pick(4, Kit.CLOTHS);
		int hair = o.pick(5, 0xFFB05838, 0xFF503828, 0xFFE8C060, 0xFF506878);
		int skin = o.pick(6, 0xFFFFFFFF, 0xFFD8B090, 0xFFB08868);
		k.mat(o.r(7) < 0.5 ? HomeTiles.FABRIC_FLOWER : HomeTiles.FABRIC_CHECK, dress).scale(0.3).lathe(9, 0.115, 0, 0.12, 0.03, 0.07, 0.13, 0.045, 0.19, 0, 0.2);
		k.mat(HomeTiles.LINEN, Kit.shade(skin, 0.95));

		for (int s = -1; s <= 1; s += 2) {
			k.bar(s * 0.045, 0.03, 0.06, s * 0.07, 0.03, 0.22, 0.026, 0.022, 6).bar(s * 0.045, 0.17, 0, s * 0.13, 0.07, 0.05, 0.02, 0.018, 6);
		}

		k.mat(CommonTiles.LEATHER, 0xFF8A4A38);

		for (int s = -1; s <= 1; s += 2) {
			k.ball(s * 0.072, 0.04, 0.23, 0.024, 0.034, 0.026, 6, 4, -90, 90);
		}

		k.at(0, 0.27, 0, o.r(8, -15, 15), 4, o.r(9, -14, 14));
		k.mat(HomeTiles.LINEN, skin).ball(0, 0, 0, 0.085, 0.09, 0.08, 9, 6, -90, 90);
		k.mat(HomeTiles.DOLL_FACE, skin).surface(4, 4, (a, b) -> {
			double lon = (a - 0.5) * 2.3;
			double lat = (0.5 - b) * 2.0;
			return Kit.p(Math.sin(lon) * Math.cos(lat) * 0.088, Math.sin(lat) * 0.093, Math.cos(lon) * Math.cos(lat) * 0.084);
		}, null, 0.06, 0.06, 0.94, 0.94);
		k.mat(HomeTiles.YARN, hair).scale(0.2).ball(0, 0.012, -0.016, 0.097, 0.1, 0.088, 9, 4, 12, 90);

		for (int s = -1; s <= 1; s += 2) {
			k.bar(s * 0.09, 0.02, -0.02, s * 0.115, -0.13, 0.01, 0.024, 0.016, 5);
			k.mat(CommonTiles.PAINT, dress).ball(s * 0.11, -0.1, 0.01, 0.022, 5, 4).mat(HomeTiles.YARN, hair);
		}

		k.end();
	}

	/** Blocks with pictures: a tower half fallen, a ball, a pull-along fish. */
	private static void toyBlocks(Kit k) {
		double[][] at = {{-0.1, 0, 0}, {0.03, 0, 0.02}, {-0.03, 0.12, 0.01}, {-0.04, 0.24, 0.0}, {0.2, 0, 0.15}, {-0.28, 0, 0.18}, {0.12, 0, -0.17}};

		for (int i = 0; i < at.length; i++) {
			if (i == 3 && k.kind(2) == 0) {
				continue;
			}

			k.at(at[i][0], at[i][1], at[i][2], k.r(i, -35, 35));
			int c = k.pick(i + 10, 0xFFFFFFFF, 0xFFF0E0D0, 0xFFE0E8E8);

			for (int f = 0; f < 4; f++) {
				k.at(0, 0, 0, f * 90).mat(HomeTiles.BLOCKS, c).quarter((f + i) & 3, -0.06, 0, 0.06, 0.12, 0.06).end();
			}

			double u = (i & 1) * 0.5;
			double v = (i >> 1 & 1) * 0.5;
			k.mat(HomeTiles.BLOCKS, c).onTop(-0.06, -0.06, 0.06, 0.06, 0.12, u, v, u + 0.5, v + 0.5).end();
		}

		k.mat(CommonTiles.PAINT, k.pick(30, Kit.RED, Kit.TEAL)).ball(-0.12, 0.075, 0.3, 0.075, 10, 6).mat(CommonTiles.PAINT, Kit.SALT).latheAt(-0.12, 0.075, 0.3, 10, 0.0762, -0.012, 0.0762, 0.012);
		// The fish on wheels with its cord.
		k.at(0.32, 0.08, -0.05, 200);
		HarbourGoods.fish(k.other(k.v + 1), 0.24);
		k.mat(CommonTiles.BOARD_BROWN);

		for (int w = 0; w < 4; w++) {
			k.at((w % 2 == 0 ? -1 : 1) * 0.045, -0.05, (w < 2 ? -1 : 1) * 0.05, 0, 0, 90).lathe(8, 0, -0.008, 0.03, -0.008, 0.03, 0.008, 0, 0.008).end();
		}

		k.box(-0.035, -0.05, -0.08, 0.035, -0.04, 0.08).mat(CommonTiles.ROPE).soft(0.004, 3, 0, -0.045, 0.08, 0.02, -0.075, 0.18, -0.05, -0.077, 0.26, 0.0, -0.077, 0.34).end();
	}

	// --- Music ------------------------------------------------------------------------------------------------------

	/** A lute lying along y: its foot at the origin, the neck up, the front to +z; 0.95 long. */
	static void lute(Kit k, int v) {
		Kit o = k.other(v);
		int c = o.pick(2, 0xFFFFFFFF, 0xFFE8C8A0, 0xFFD8A888);
		// A shell behind, the flat front.
		Kit.Surface front = (a, b) -> {
			double t = Math.PI * 2 * a;
			double y = 0.2 - Math.cos(t) * 0.2 * b;
			double w = 0.155 * Math.pow(Math.abs(Math.sin(t)), 0.85) * (1 - 0.28 * (y / 0.4));
			return Kit.p(Math.signum(Math.sin(t)) * w * b, y, 0);
		};
		k.mat(HomeTiles.LUTE_FACE, c);
		int n = 16;

		for (int i = 0; i < n; i++) {
			Vector3f p = front.at(i / (float) n, 1);
			Vector3f q = front.at((i + 1) / (float) n, 1);
			Vector3f m = Kit.p(0, 0.2, 0);
			// The picture lies on it as it is: u across, v from the neck down.
			k.b.quad(Kit.p(p.x, p.y, 0), Kit.p(q.x, q.y, 0), m, m, u(p), w(p), u(q), w(q), 0.5F, 0.5F, 0.5F, 0.5F);
		}

		k.mat(CommonTiles.BOARD_BROWN, Kit.shade(c, 0.8)).both(true).surface(16, 3, (a, b) -> {
			Vector3f p = front.at(a, (float) Math.cos(b * Math.PI / 2));
			return Kit.p(p.x, p.y, -0.13 * Math.sin(b * Math.PI / 2) * (1 - 0.25 * (p.y / 0.4)));
		}).both(false);
		k.mat(CommonTiles.BOARD_BROWN, Kit.shade(c, 0.6)).box(-0.022, 0.36, -0.02, 0.022, 0.74, 0.008, Kit.ALL, 1);
		k.at(0, 0.74, 0, 0, -50, 0).box(-0.03, 0, -0.02, 0.03, 0.17, 0.006, Kit.ALL, 1);

		for (int i = 0; i < 3; i++) {
			k.bar(-0.055, 0.04 + i * 0.045, -0.008, 0.055, 0.04 + i * 0.045, -0.008, 0.007, 0.007, 4);
		}

		k.end();
		k.mat(CommonTiles.STEEL, 0xFFF0E8D8);

		for (int i = 0; i < 4; i++) {
			k.bar(-0.0105 + i * 0.007, 0.33, 0.012, -0.009 + i * 0.006, 0.74, 0.012, 0.0014, 0.0014, 3);
		}
	}

	private static float u(Vector3f p) {
		return Math.clamp(0.5F + p.x / 0.34F, 0.02F, 0.98F);
	}

	private static float w(Vector3f p) {
		return Math.clamp(1.0F - p.y / 0.4F, 0.02F, 0.98F);
	}

	/** A lute leaning in its stand (0), a round one of a gourd (1). */
	private static void luteStanding(Kit k) {
		k.at(0, 0.13, 0.05, 0, -14, k.r(1, -3, 3));

		if (k.kind(2) == 0) {
			lute(k, k.v);
		} else {
			k.mat(CommonTiles.LEATHER, 0xFFD89850).at(0, 0.19, 0, 0, 90, 0).lathe(14, 0, -0.14, 0.12, -0.11, 0.185, -0.03, 0.18, 0.0).mat(HomeTiles.DRUM_SKIN).disc(0, 0.002, 0, 0.18, 14, true).end();
			k.mat(CommonTiles.BOARD_BROWN, 0xFFA07858).box(-0.018, 0.34, -0.02, 0.018, 0.95, 0.01, Kit.ALL, 1).box(-0.03, 0.93, -0.025, 0.03, 1.02, 0.012).box(-0.04, 0.12, 0.0, 0.04, 0.135, 0.02);
			k.bar(-0.07, 0.96, 0, 0.07, 0.96, 0, 0.007, 0.007, 4).bar(-0.07, 0.99, 0, 0.07, 0.99, 0, 0.007, 0.007, 4).mat(CommonTiles.STEEL, 0xFFF0E8D8);

			for (int i = 0; i < 3; i++) {
				k.bar(-0.01 + i * 0.01, 0.125, 0.022, -0.008 + i * 0.008, 0.95, 0.014, 0.0014, 0.0014, 3);
			}
		}

		k.end();
		// The stand.
		k.mat(CommonTiles.BOARD_BROWN);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * 0.15, 0, 0.18, s * 0.05, 0.6, -0.14, 0.025, 0.02).beam(s * 0.09, 0.12, 0.06, s * 0.1, 0.14, 0.17, 0.025, 0.02).bar(s * 0.1, 0.13, 0.17, s * 0.1, 0.19, 0.18, 0.012, 0.01, 5);
		}

		k.beam(0, 0, -0.32, 0, 0.6, -0.14, 0.025, 0.02).box(-0.14, 0.1, 0.08, 0.14, 0.125, 0.11).box(-0.08, 0.52, -0.12, 0.08, 0.55, -0.1);
	}

	/** Half open, on its side; for tables, benches and stages: 0.42 long. */
	static void accordion(Kit k) {
		int c = k.pick(1, 0xFFFFFFFF, 0xFFD0E0E8, 0xFFE8E0A0);
		k.at(0, 0, 0, 0, 0, 0);

		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 0.16, 0, 0, 0, 0, s * -7).mat(CommonTiles.PAINT, s < 0 ? Kit.RED : Kit.NAVY).bev(-0.05, 0, -0.1, 0.05, 0.32, 0.1, 0.012, Kit.ALL);
			k.mat(CommonTiles.STEEL, 0xFFE8C070).box(-0.052, 0.02, 0.1, 0.052, 0.05, 0.104).box(-0.052, 0.27, 0.1, 0.052, 0.3, 0.104).end();
		}

		k.mat(HomeTiles.BELLOWS, c).surface(14, 1, (a, b) -> Kit.p(-0.12 + 0.24 * a, 0.3 - 0.28 * b - 0.02 * Math.sin(Math.PI * a), 0.085 + 0.012 * ((Math.round(a * 14) & 1) * 2 - 1)));
		k.surface(14, 1, (a, b) -> Kit.p(-0.12 + 0.24 * a, 0.3 - 0.02 * Math.sin(Math.PI * a) + 0.008 * (Math.round(a * 14) & 1), -0.085 + 0.17 * b));
		k.surface(14, 1, (a, b) -> Kit.p(0.12 - 0.24 * a, 0.3 - 0.28 * b, -0.085 - 0.012 * ((Math.round(a * 14) & 1) * 2 - 1)));
		// Keys on the right side, a strap.
		k.mat(HomeTiles.KEYS).at(0.215, 0.16, 0, 90, 0, 90).onSouth(-0.13, -0.05, 0.13, 0.05, 0.0, 0, 0, 1, 1).end();
		k.mat(CommonTiles.LEATHER).both(true).surface(6, 1, (a, b) -> Kit.p(0.12 + 0.02 * b, 0.32 + 0.1 * Math.sin(Math.PI * a), -0.09 + 0.18 * a)).both(false);
		k.end();
	}

	/** 0 a big standing drum, 1 two small ones, 2 a flat frame drum leaning. */
	static void drums(Kit k, int kind) {
		if (kind == 0) {
			drum(k, 0.27, 0.62);
			k.mat(CommonTiles.BOARD_BROWN).bar(-0.12, 0.635, 0.05, 0.2, 0.64, 0.0, 0.01, 0.01, 5).ball(-0.13, 0.64, 0.052, 0.03, 6, 4);
		} else if (kind == 1) {
			drum(k.at(-0.17, 0, 0), 0.17, 0.42);
			k.end();
			drum(k.at(0.19, 0, 0.03), 0.14, 0.34);
			k.end();
		} else {
			k.at(0, 0.0, 0.08, 0, -16, 0).at(0, 0.27, 0, 0, 90, 0).mat(CommonTiles.BOARD_BROWN).lathe(16, 0.24, -0.05, 0.27, -0.05, 0.27, 0.05, 0.255, 0.052).mat(HomeTiles.DRUM_SKIN).disc(0, 0.05, 0, 0.262, 16, true).end().end();
			k.mat(CommonTiles.BOARD_BROWN).beam(-0.03, 0, -0.16, -0.03, 0.35, -0.04, 0.02, 0.02).bar(0.25, 0.012, 0.2, 0.5, 0.012, 0.12, 0.009, 0.009, 5);
		}
	}

	static void drum(Kit k, double r, double h) {
		int c = k.pick((int) (h * 10), Kit.RED, Kit.TEAL, Kit.OCHRE, 0xFFD8B898);
		k.mat(CommonTiles.STAVES, Kit.mix(c, 0xFFFFFFFF, 0.25)).staves(14, r * 0.78, 0, r * 0.8, h * 0.1, r * 1.04, h * 0.62, r, h * 0.97);
		k.mat(HomeTiles.DRUM_SKIN).disc(0, h, 0, r * 1.02, 14, true);
		k.mat(CommonTiles.LEATHER, 0xFFE8D0A8).lathe(14, r * 1.05, h * 0.88, r * 1.03, h);
		k.mat(CommonTiles.ROPE).hoop(0, h * 0.87, 0, r * 1.05, 0.012, 14, 4, 1).hoop(0, h * 0.25, 0, r * 0.9, 0.012, 14, 4, 1);

		for (int i = 0; i < 14; i++) {
			double a = Math.PI * 2 * i / 14;
			double b = Math.PI * 2 * (i + (i % 2 == 0 ? 0.5 : -0.5)) / 14;
			k.bar(Math.cos(a) * r * 1.06, h * 0.87, Math.sin(a) * r * 1.06, Math.cos(b) * r * 0.91, h * 0.25, Math.sin(b) * r * 0.91, 0.005, 0.005, 3);
		}
	}

	/** An upright instrument with keys and pipes, 1.2 x 1.3 x 0.6, for halls and bars; the player at +z. */
	private static void harmonium(Kit k) {
		int c = HomeModels.wood(k, 1);
		k.mat(CommonTiles.BOARD_BROWN, c).bev(-0.6, 0, -0.3, 0.6, 0.62, 0.1, 0.012, Kit.ALL).box(-0.6, 0, 0.1, -0.54, 0.72, 0.34, Kit.ALL, 1).box(0.54, 0, 0.1, 0.6, 0.72, 0.34, Kit.ALL, 1).box(-0.54, 0.58, 0.1, 0.54, 0.64, 0.34).box(-0.6, 0.62, -0.3, 0.6, 1.0, 0.02);
		k.bev(-0.64, 1.0, -0.32, 0.64, 1.05, 0.05, 0.012, Kit.ALL);
		k.mat(HomeTiles.KEYS).onTop(-0.54, 0.12, 0.0, 0.33, 0.645, 0, 0, 1, 1).onTop(0.0, 0.12, 0.54, 0.33, 0.645, 0, 0, 1, 1);
		k.mat(HomeTiles.INLAY).onSouth(-0.5, 0.67, -0.1, 0.97, 0.0215, 0, 0, 1, 1).onSouth(0.1, 0.67, 0.5, 0.97, 0.0215, 0, 0, 1, 1);
		k.mat(HomeTiles.LINEN, 0xFFF0E8D0).at(0, 0.72, 0.05, 0, -14, 0).onSouth(-0.12, 0, 0.12, 0.26, 0, 0, 0, 1, 1).mat(CommonTiles.SCRIPT, 0xFF38343C).onSouth(-0.1, 0.03, 0.1, 0.24, 0.002, 0, 0, 1, 1).end();
		// Pipes like a row of masts.
		for (int i = 0; i < 9; i++) {
			double h = 0.35 + 0.22 * Math.sin(Math.PI * (i + 0.5) / 9);
			k.mat(CommonTiles.STEEL, i % 2 == 0 ? 0xFFE8C880 : 0xFFD8D8D0).latheAt(-0.48 + i * 0.12, 1.05, -0.17, 8, 0.02, 0, 0.042, 0.06, 0.042, h, 0.034, h);
			k.mat(CommonTiles.PAINT, 0xFF201C1C).box(-0.48 + i * 0.12 - 0.018, 1.13, -0.13, -0.48 + i * 0.12 + 0.018, 1.15, -0.127);
		}

		k.mat(CommonTiles.BOARD_BROWN, Kit.shade(c, 0.8));

		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 0.14, 0.05, 0.12, 0, 18, 0).box(-0.09, 0, 0, 0.09, 0.02, 0.24).end();
		}

		candle(k, 0.52, 1.05, -0.02, 0.02, 0.1, k.kind(2) == 0);
		HomeKitchen.cup(k, -0.55, 1.05, -0.04, k.v, true);
	}

	// --- Work ----------------------------------------------------------------------------------------------------------

	/** Where nets and sails are mended: a table 1.5 long (top 0.76) with a sewing machine, cloth, spools, a net half done. */
	private static void netTable(Kit k) {
		int c = HomeModels.wood(k, 1);
		k.mat(CommonTiles.IRON);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * 0.6, 0.02, -0.25, s * 0.6, 0.7, 0.05, 0.03, 0.03).beam(s * 0.6, 0.02, 0.25, s * 0.6, 0.7, -0.05, 0.03, 0.03).beam(s * 0.6, 0.02, -0.28, s * 0.6, 0.02, 0.28, 0.03, 0.04);
		}

		k.bar(-0.6, 0.35, 0, 0.6, 0.35, 0, 0.012, 0.012, 5).box(-0.2, 0.1, -0.12, 0.2, 0.12, 0.14).box(-0.62, 0.085, -0.23, -0.58, 0.105, 0.23).box(0.58, 0.085, -0.23, 0.62, 0.105, 0.23).bar(-0.61, 0.1, 0, 0.61, 0.1, 0, 0.01, 0.01, 5).hoop(0.38, 0.4, -0.05, 0.2, 0.012, 14, 4, 2);
		k.mat(HomeTiles.TABLE_TOP, c).bev(-0.75, 0.7, -0.35, 0.75, 0.76, 0.35, 0.012, Kit.ALL);
		// The machine.
		k.at(0.2, 0.76, -0.05, 180).mat(CommonTiles.PAINT, 0xFF2C3034).bev(-0.22, 0, -0.09, 0.22, 0.03, 0.09, 0.008).bev(0.1, 0.03, -0.05, 0.19, 0.27, 0.05, 0.02).bev(-0.19, 0.2, -0.04, 0.19, 0.29, 0.04, 0.02, Kit.ALL).box(-0.17, 0.09, -0.025, -0.11, 0.2, 0.025);
		k.mat(CommonTiles.STEEL).bar(-0.14, 0.03, 0, -0.14, 0.1, 0, 0.005, 0.005, 4).at(0.21, 0.24, 0, 0, 0, 90).lathe(12, 0.03, -0.02, 0.075, -0.018, 0.075, 0.0, 0.03, 0.002, 0, 0.0).end();
		k.mat(CommonTiles.PAINT, 0xFFE8C070).box(-0.12, 0.235, 0.0405, 0.05, 0.255, 0.042).mat(HomeTiles.YARN, Kit.RED).scale(0.2).latheAt(0.02, 0.29, 0, 7, 0.02, 0, 0.022, 0.05, 0, 0.052).end();
		k.mat(HomeModels.print(k, 5), HomeModels.cloth(k, 6)).both(true).surface(5, 6, (a, b) -> {
			double z = -0.2 + 0.78 * b;
			double fall = Math.max(0, z - 0.34);
			return Kit.p(0.13 + 0.42 * (a - 0.2), 0.795 - fall * 1.4 + 0.012 * Math.sin(a * 9 + b * 8), Math.min(z, 0.36 + 0.03 * Math.sin(a * 11)));
		}).both(false);
		// The net over the other end, a needle, spools.
		k.mat(CommonTiles.NET, 0xFFE8DCC0).scale(0.6).both(true).surface(5, 7, (a, b) -> {
			double x = -0.25 - 0.62 * b;
			double fall = Math.max(0, -x - 0.74);
			return Kit.p(Math.max(x, -0.77), 0.775 + 0.03 * Math.sin(a * 8) * Math.sin(b * 7) - fall * 4.4, -0.28 + 0.56 * a);
		}).both(false);
		k.mat(CommonTiles.BOARD_BROWN, 0xFFF0D8B0).at(-0.32, 0.8, 0.22, 20).box(-0.1, 0, -0.012, 0.1, 0.008, 0.012).end();

		for (int i = 0; i < 4; i++) {
			k.mat(HomeTiles.YARN, HomeModels.cloth(k, i + 9)).scale(0.2).latheAt(-0.12 + i * 0.08, 0.76, -0.27 + 0.02 * (i % 2), 8, 0.02, 0, 0.034, 0.012, 0.034, 0.07, 0.02, 0.08, 0, 0.08);
		}
	}

	/** A writing desk with drawers, letters, ink, a lamp (dead: put lamp_table beside when it is to shine); 1.4 x 0.78 (top) x 0.7; one sits at +z. */
	private static void desk(Kit k) {
		int c = HomeModels.wood(k, 1);
		k.mat(CommonTiles.BOARD_BROWN, Kit.shade(c, 0.92)).bev(-0.66, 0.04, -0.31, -0.26, 0.72, 0.28, 0.01, Kit.ALL).box(0.6, 0, -0.31, 0.66, 0.72, 0.28, Kit.ALL, 1).box(-0.26, 0.3, -0.31, 0.6, 0.72, -0.28);

		for (int i = 0; i < 3; i++) {
			k.mat(HomeTiles.DRAWER, 0xFFC89060).onSouth(-0.64, 0.08 + i * 0.21, -0.28, 0.28 + i * 0.21, 0.284, 0, 0, 1, 0.5);
		}

		k.mat(HomeTiles.TABLE_TOP, c).bev(-0.7, 0.72, -0.35, 0.7, 0.78, 0.33, 0.012, Kit.ALL);
		papers(k);
	}

	/** The same without the desk under it: what lies upon a table somebody writes at. */
	private static void onDesk(Kit k) {
		k.at(0, -0.78, 0);
		papers(k);
		k.end();
	}

	private static void papers(Kit k) {
		int c = HomeModels.wood(k, 1);
		k.mat(CommonTiles.LEATHER, 0xFF5C7C70).onTop(-0.38, -0.12, 0.3, 0.3, 0.783, 0, 0, 0.9, 0.7);

		for (int i = 0; i < 6; i++) {
			k.at(k.r(i, -0.35, 0.4), 0.785 + i * 0.002, k.r(i + 6, -0.1, 0.18), k.r(i + 12, -40, 40)).mat(CommonTiles.CANVAS, k.pick(i + 18, 0xFFF4ECD8, 0xFFECE4C8, 0xFFE4E8E0)).onTop(-0.08, -0.11, 0.08, 0.11, 0, 0, 0, 0.3, 0.3);
			k.mat(CommonTiles.SCRIPT, 0xFF3C3840).onTop(-0.065, -0.09, 0.065, 0.09, 0.001, 0, 0, 1, 1).end();
		}

		HomeModels.book(k, -0.55, 0.78, -0.1, 0.24, 0.05, 0.18, 8, HomeModels.cloth(k, 25));
		HomeModels.book(k, -0.54, 0.83, -0.1, 0.2, 0.035, 0.16, -14, HomeModels.cloth(k, 26));

		if (k.kind(2) == 0) {
			// Open book on the leather.
			k.at(0.0, 0.795, 0.08, 4).mat(HomeTiles.LINEN, 0xFFF4ECD0).both(true).surface(6, 1, (a, b) -> Kit.p((a - 0.5) * 0.4, 0.03 * Math.pow(Math.abs(Math.sin(Math.PI * 2 * a)), 0.6), (b - 0.5) * 0.26)).both(false);

			for (int s = -1; s <= 1; s += 2) {
				k.mat(CommonTiles.SCRIPT, 0xFF38343C).onTop(s * 0.1 - 0.07, -0.1, s * 0.1 + 0.07, 0.1, 0.033, 0, 0, 1, 1);
			}

			k.end();
		} else {
			k.at(0.1, 0.8, 0.02, 30).mat(HomeTiles.LINEN, 0xFFE8D8B0).bar(-0.2, 0.02, 0, 0.2, 0.02, 0, 0.024, 0.024, 8).mat(CommonTiles.PAINT, Kit.RED).hoop(0, 0.02, 0, 0.026, 0.005, 8, 3, 0).end();
		}

		// Ink and a feather, a frame with a picture, sorted letters.
		k.mat(CommonTiles.PAINT, 0xFF26303C).latheAt(0.42, 0.78, -0.12, 8, 0.035, 0, 0.038, 0.04, 0.018, 0.05, 0.02, 0.06, 0, 0.055);
		k.mat(CommonTiles.CANVAS, 0xFFF0F0F0).both(true).quad(Kit.p(0.5, 1.08, -0.16), Kit.p(0.42, 0.82, -0.12), Kit.p(0.425, 0.82, -0.12), Kit.p(0.55, 1.05, -0.16), 0, 0, 0.1, 0.4).both(false);
		HomeModels.frameStand(k.at(0.56, 0.78, -0.24, -18), k.kind(4));
		k.end();
		k.mat(CommonTiles.BOARD_BROWN, c).box(-0.2, 0.78, -0.34, 0.28, 1.02, -0.32).box(-0.2, 0.78, -0.32, -0.18, 1.02, -0.18).box(0.26, 0.78, -0.32, 0.28, 1.02, -0.18).box(-0.18, 0.89, -0.32, 0.26, 0.905, -0.18).box(0.03, 0.78, -0.32, 0.05, 1.02, -0.18);

		for (int i = 0; i < 7; i++) {
			double x = i < 4 ? -0.16 + i * 0.045 : 0.08 + (i - 4) * 0.05;
			k.mat(CommonTiles.CANVAS, k.pick(i + 40, 0xFFF4ECD8, 0xFFE8D8B8, 0xFFD8E0E0)).at(x, 0.905, -0.2, 0, 0, k.r(i + 45, -8, 8)).box(0, 0, -0.1, 0.008, 0.11, 0.03).end();
		}
	}

	/** The harbour radio of every kitchen: a hand-soldered case, dials, a line of light that runs, a whip. */
	private static void radio(Kit k) {
		int c = k.kind(2) == 0 ? 0xFFD8A878 : 0xFF9CBCB0;
		k.mat(TechTiles.ENAMEL, c).bev(-0.23, 0.02, -0.11, 0.23, 0.31, 0.1, 0.03, Kit.ALL);
		k.mat(TechTiles.GRAPHITE).box(-0.19, 0, -0.08, -0.13, 0.03, 0.07, Kit.SIDES).box(0.13, 0, -0.08, 0.19, 0.03, 0.07, Kit.SIDES);
		k.mat(TechTiles.GRILLE, Kit.shade(c, 0.9)).onSouth(-0.2, 0.05, -0.02, 0.23, 0.1025, 0, 0, 1, 1);
		k.mat(TechTiles.TICKER).bright().onSouth(-0.2, 0.245, 0.2, 0.285, 0.1025, 0, 0.25, 1, 0.5).lit();
		k.mat(TechTiles.KEYS).onSouth(0.0, 0.05, 0.1, 0.15, 0.1025, 0, 0, 0.75, 0.7);
		Tech.dot(k, Tech.AMBER, Tech.FLICKERS, 0.05, 0.2, 0.103, 0.014);
		k.mat(TechTiles.GRAPHITE);

		for (int i = 0; i < 2; i++) {
			k.at(0.155, 0.18 - i * 0.085, 0.1, 0, 90, 0).lathe(8, 0.032, 0, 0.03, 0.025, 0, 0.027).end();
		}

		k.mat(CommonTiles.STEEL).bar(-0.18, 0.3, -0.07, -0.34, 0.74, -0.09, 0.006, 0.003, 4).ball(-0.342, 0.745, -0.09, 0.009, 5, 3).mat(TechTiles.GRAPHITE).bow(-0.14, 0.31, 0, 0.14, 0.31, 0, 0, 0.07, 0, 0.012, 5, 4);

		if (k.r(4) < 0.5) {
			// A strip of cloth holds it together.
			k.mat(HomeTiles.FABRIC_CHECK, Kit.RED).box(-0.235, 0.12, -0.115, 0.235, 0.135, 0.106, Kit.SIDES);
		}
	}

	/** A small projector table, 0.9 across, top at 0.82; the picture over it reaches to 1.5. */
	private static void holoTable(Kit k, boolean lit) {
		k.mat(CommonTiles.PAINT_PANEL, k.pick(1, 0xFF7A8488, Kit.TEAL, 0xFF9C8C78)).lathe(8, 0.34, 0, 0.36, 0.06, 0.2, 0.14, 0.16, 0.5, 0.3, 0.68);
		k.mat(CommonTiles.STEEL).lathe(16, 0.3, 0.68, 0.45, 0.72, 0.46, 0.8, 0.44, 0.82).mat(HomeTiles.HOLO_TOP, lit ? 0xFFFFFFFF : 0xFF788488).disc(0, 0.82, 0, 0.441, 16, true);
		k.mat(CommonTiles.CABLES).soft(0.02, 5, 0.1, 0.3, -0.15, 0.25, 0.1, -0.3, 0.2, 0.02, -0.5, 0.4, 0.02, -0.62);
		k.mat(CommonTiles.SWITCHES).at(0, 0.6, 0.27, 0, -22, 0).onSouth(-0.11, -0.05, 0.11, 0.06, 0.02, 0, 0, 1, 0.5).end();

		if (lit) {
			k.holo(HomeTiles.HOLO_MAP, 0xFFFFFF, 230).both(true).disc(0, 0.95, 0, 0.4, 16, true);
			k.holo(HomeTiles.HOLO_MAP, 0xA0E8FF, 120).disc(0, 1.0, 0, 0.36, 16, true);
			// A globe of courses over it.
			k.holo(HomeTiles.HOLO_MAP, 0x80E0F0, 150).scale(0.6).ball(0, 1.27, 0, 0.19, 10, 6);
			k.both(false).holo(CommonTiles.PAINT, 0x60D0E8, 26).lathe(12, 0.06, 0.83, 0.4, 0.95);
		}
	}
}
