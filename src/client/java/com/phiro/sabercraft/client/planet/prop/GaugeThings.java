package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.OutpostsTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: the things of the tide gauge station: its mast, its instruments, its computer, what one man did with a great many evenings. */
final class GaugeThings {
	private static final int CREAM = 0xFFE9E0C8;
	private static final int GREEN = 0xFF56786A;
	private static final int TEAL = 0xFF7FE6D2;
	private static final int AMBER = 0xFFFFC46A;

	private GaugeThings() {
	}

	static void init() {
		PropModels.add("gauge_mast", Kit.of(GaugeThings::mast));
		PropModels.add("gauge_boat", Kit.of(GaugeThings::boat));
		PropModels.add("gauge_window", Kit.of(GaugeThings::window));
		PropModels.add("gauge_chess", Kit.of(GaugeThings::chess));
		PropModels.add("gauge_recorder", Kit.of(GaugeThings::recorder));
		PropModels.add("gauge_strokes", Kit.of(GaugeThings::strokes));
		PropModels.add("gauge_cards", Kit.of(GaugeThings::cards));
		PropModels.add("gauge_cup", Kit.of(GaugeThings::cup));
		PropModels.add("gauge_board", Kit.of(GaugeThings::board));
		PropModels.add("gauge_engine", Kit.of(GaugeThings::engine));
		PropModels.add("gauge_core", Kit.of(k -> core(k, false)));
		PropModels.add("gauge_core_on", Kit.of(k -> core(k, true)));
		PropModels.add("gauge_tape", Kit.of(k -> tape(k, false)));
		PropModels.add("gauge_tape_on", Kit.of(k -> tape(k, true)));
		PropModels.add("gauge_tube", Kit.of(GaugeThings::tube));
		PropModels.add("gauge_glass", Kit.of(GaugeThings::glass));
		PropModels.add("gauge_kelp", Kit.of(GaugeThings::kelp));
		PropModels.add("gauge_coral", Kit.of(GaugeThings::coral));
		PropModels.add("gauge_life", Kit.of(GaugeThings::life));
		PropModels.add("gauge_paper", Kit.of(GaugeThings::paper));
		PropModels.add("gauge_lamp", Kit.of(k -> lamp(k, true)));
		PropModels.add("gauge_lamp_off", Kit.of(k -> lamp(k, false)));
		PropModels.add("gauge_voice", Kit.of(GaugeThings::voice));
		PropModels.add("gauge_spark", Kit.of(GaugeThings::spark));
		PropModels.add("gauge_sign", Kit.of(GaugeThings::sign));
		PropModels.add("gauge_hatch", Kit.of(GaugeThings::hatch));
		PropModels.add("gauge_bulkhead", Kit.of(GaugeThings::bulkhead));
		PropModels.add("gauge_horn", Kit.of(GaugeThings::horn));
		PropModels.add("gauge_lamp_top", Kit.of(GaugeThings::top));
		PropModels.add("gauge_turret", Kit.of(GaugeThings::turret));
		PropModels.add("gauge_roof", Kit.of(GaugeThings::roof));
		PropModels.add("gauge_stake", Kit.of(GaugeThings::stake));
		PropModels.add("gauge_shelter", Kit.of(GaugeThings::shelter));
		PropModels.add("gauge_blanket", Kit.of(GaugeThings::blanket));
	}

	// --- Outside -----------------------------------------------------------------------------------------------

	/** Six blocks of the mast (0 the lowest to 4): a painted pipe between two rails with rungs; up to the old water line barnacles and weed. */
	private static void mast(Kit k) {
		int n = k.v % 5;
		k.mat(OutpostsTiles.MAST_BANDS).scale(3.0).lathe(14, 0.34, 0, 0.34, 6.0);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.STEEL, 0xFFB8B4A8).beam(s * 0.62, 0, 0, s * 0.62, 6.0, 0, 0.09, 0.09);

			for (int i = 0; i < 3; i++) {
				k.mat(CommonTiles.IRON).bar(s * 0.3, 1.0 + i * 2.0, 0, s * 0.62, 1.0 + i * 2.0, 0, 0.03, 0.03, 5);
			}
		}

		for (int i = 0; i < 15; i++) {
			if (n * 15 + i == 23 || n * 15 + i == 38) {
				continue;
			}

			k.mat(CommonTiles.RUST).bar(-0.62, 0.2 + i * 0.4, 0.38, 0.62, 0.2 + i * 0.4, 0.38, 0.022, 0.022, 4);
		}

		k.mat(CommonTiles.STEEL, 0xFFB8B4A8).beam(-0.62, 0, 0.38, -0.62, 6, 0.38, 0.06, 0.06).beam(0.62, 0, 0.38, 0.62, 6, 0.38, 0.06, 0.06);
		// Flanges.
		k.mat(CommonTiles.RUST).lathe(14, 0.34, 0, 0.46, 0.02, 0.46, 0.12, 0.34, 0.14);

		// What grew on it: the older and deeper the thicker.
		for (int i = 0; i < (n < 4 ? 16 - n * 2 : 5); i++) {
			double a = k.r(i, 0, Math.PI * 2);
			double y = k.r(i + 30, 0.2, n == 4 ? 2.6 : 5.8);
			double r = k.r(i + 60, 0.08, 0.22 - n * 0.02);
			k.mat(HarbourTiles.BARNACLES, k.pick(i + 90, 0xFFFFFFFF, 0xFFE8D8C8, 0xFFD8E0D0)).ball(Math.cos(a) * 0.34, y, Math.sin(a) * 0.34, r, r * 1.5, r, 7, 4, -90, 90);
		}

		for (int i = 0; i < (n < 4 ? 7 : 3); i++) {
			double a = k.r(i + 200, 0, Math.PI * 2);
			double y = k.r(i + 230, 1.2, n == 4 ? 2.6 : 5.6);
			double l = k.r(i + 260, 0.7, 1.6);
			double cx = Math.cos(a) * 0.36;
			double cz = Math.sin(a) * 0.36;
			k.mat(CommonTiles.KELP, 0xFFB8A878).both(true).surface(1, 4, (s, t) -> Kit.p(cx * (1 + 0.25 * t) - Math.sin(a) * (s - 0.5) * 0.4, y - l * t, cz * (1 + 0.25 * t) + Math.cos(a) * (s - 0.5) * 0.4)).both(false);
		}

		if (n == 4) {
			// The old line of the sea, a ring of white salt.
			k.mat(CommonTiles.GRAIN).lathe(14, 0.345, 2.86, 0.39, 2.96, 0.345, 3.1);
			k.at(0, 3.6, 0.42).mat(OutpostsTiles.NINE_DOTS).box(-0.45, 0, 0, 0.45, 0.9, 0.03).end();
		} else if (n == 0) {
			k.mat(CommonTiles.GRAIN, FlatsLand.WHITE).heap(0, -0.1, 0, 1.5, 0.8, 1.4, 4, 0.5);
		}
	}

	/** The mast's head: a platform with a rail, a dead beacon; the vane turns on the post beside it (an actor at spin.wind.9). */
	private static void top(Kit k) {
		k.mat(CommonTiles.GRATE).both(true).disc(0, 0.05, 0, 1.25, 12, true).both(false);
		k.mat(CommonTiles.IRON).lathe(12, 1.2, 0, 1.28, 0.02, 1.28, 0.1, 1.2, 0.12).hoop(0, 0.6, 0, 1.24, 0.025, 14, 4, 1).hoop(0, 1.05, 0, 1.24, 0.03, 14, 4, 1);

		for (int i = 0; i < 8; i++) {
			double a = i * Math.PI / 4;
			k.bar(Math.cos(a) * 1.24, 0.05, Math.sin(a) * 1.24, Math.cos(a) * 1.24, 1.05, Math.sin(a) * 1.24, 0.022, 0.022, 4).bar(Math.cos(a) * 0.3, -0.9, Math.sin(a) * 0.3, Math.cos(a) * 1.1, 0.02, Math.sin(a) * 1.1, 0.03, 0.03, 4);
		}

		k.mat(CommonTiles.PAINT, Kit.RED).lathe(12, 0.3, 0.06, 0.3, 0.5, 0.22, 0.56);
		k.mat(HarbourTiles.LENS_LIGHT, 0xFF8FA8A0).lathe(12, 0.2, 0.56, 0.24, 0.8, 0.2, 1.04).mat(CommonTiles.PAINT, Kit.RED).lathe(12, 0.18, 1.03, 0.3, 1.04, 0.26, 1.16, 0.06, 1.3, 0, 1.3);
		// The post that carries the vane.
		k.mat(CommonTiles.STEEL).beam(-0.7, 0, 0, -0.7, 2.6, 0, 0.12, 0.12).bar(-0.7, 2.6, 0, -0.7, 2.75, 0.4, 0.05, 0.05, 6);
	}

	/** A rowing boat that hangs by its painter against the mast: the sea let it down gently, then not at all. Its foot: 4 under the ring. */
	private static void boat(Kit k) {
		k.mat(CommonTiles.ROPE).soft(0.024, 5, 0, 4.0, -0.3, 0.05, 3.6, 0.0, 0.0, 3.15, 0.32);
		k.at(0, 1.35, 0.55, 8, -82, 0);
		PropModels.of("boat_row").draw(k.b, 3);
		k.end();
		k.mat(CommonTiles.KELP, 0xFFB8A878).both(true).quad(Kit.p(-0.3, 0.1, 0.3), Kit.p(-0.35, -0.9, 0.42), Kit.p(0.1, -0.8, 0.42), Kit.p(0.12, 0.1, 0.3), 0, 0, 0.7, 1).both(false);
	}

	/** The round house over the hatch: its foot is its roof (y 0; the ground at -4); the door at the front (+z), 1 wide, 2 high. */
	private static void turret(Kit k) {
		double r = 2.98;
		double gap = 10.4;
		// Plates: beside the door all the way round, above the door the rest.
		k.mat(CommonTiles.PAINT_PANEL, 0xFFE4DAC4).scale(1.5);
		k.latheArc(30, 90 + gap, 450 - gap, r + 0.04, -4.3, r, -2.0, r, -0.9);
		k.latheArc(2, 90 - gap, 90 + gap, r, -2.0, r, -0.9);
		k.mat(CommonTiles.PAINT, Kit.RED).scale(1.5).lathe(32, r + 0.01, -0.95, r + 0.01, -0.35);
		k.mat(CommonTiles.PAINT_PANEL, 0xFFD0C6B0).scale(1.5).lathe(32, r, -0.36, r, 0.1, 2.86, 0.34, 2.2, 0.68, 1.25, 0.86, 0, 0.9);
		k.mat(CommonTiles.RUST, 0xFFD0B8A8);
		k.lathe(32, r, -0.98, r + 0.09, -0.96, r + 0.09, -0.88, r, -0.86).lathe(32, r, 0.02, r + 0.09, 0.04, r + 0.09, 0.12, r, 0.14);

		for (int i = 0; i < 12; i++) {
			double a = Math.toRadians(90 + 15 + i * 30);
			k.beam(Math.cos(a) * (r + 0.02), -4.2, Math.sin(a) * (r + 0.02), Math.cos(a) * (r + 0.02), -0.95, Math.sin(a) * (r + 0.02), 0.12, 0.10);
		}

		// The door's frame.
		k.mat(CommonTiles.IRON).box(-0.62, -4.0, 2.45, -0.5, -1.94, 3.12).box(0.5, -4.0, 2.45, 0.62, -1.94, 3.12).box(-0.62, -2.0, 2.45, 0.62, -1.88, 3.12).box(-0.62, -4.05, 2.45, 0.62, -3.97, 3.2);
		k.mat(OutpostsTiles.NINE_DOTS).at(0, -1.76, 3.02).box(-0.36, 0, 0, 0.36, 0.72, 0.05).end();
		// Two port holes, dark; a lamp over the door, dead.
		for (int s = -1; s <= 1; s += 2) {
			k.at(0, 0, 0, s * 58).at(0, -2.3, r - 0.04, 0, 90, 0).mat(HarbourTiles.BRONZE).lathe(16, 0.24, 0, 0.36, 0.02, 0.36, 0.1, 0.24, 0.12).mat(CommonTiles.LAMP_DEAD).disc(0, 0.05, 0, 0.25, 16, true).end().end();
		}

		// On top: a periscope that nobody turns, a pipe with a hat, a rail.
		k.mat(HarbourTiles.BRONZE).latheAt(0.5, 0.8, -0.3, 12, 0.22, 0, 0.22, 0.16, 0.13, 0.2, 0.13, 1.5, 0.17, 1.52, 0.17, 1.9, 0, 1.95).box(0.38, 2.4, -0.25, 0.62, 2.64, 0.02).mat(CommonTiles.LAMP_DEAD).box(0.42, 2.44, 0.0, 0.58, 2.6, 0.03);
		k.mat(CommonTiles.STEEL).latheAt(-0.9, 0.7, 0.4, 10, 0.12, 0, 0.12, 0.7, 0.26, 0.72, 0.05, 0.95, 0, 0.95);
		k.mat(CommonTiles.IRON).both(false);

		for (int i = 0; i < 7; i++) {
			double a = Math.toRadians(150 + i * 40);
			k.bar(Math.cos(a) * 2.55, 0.45, Math.sin(a) * 2.55, Math.cos(a) * 2.6, 1.25, Math.sin(a) * 2.6, 0.03, 0.03, 5);
		}

		for (int i = 0; i < 12; i++) {
			double a = Math.toRadians(150 + i * 20);
			double b = Math.toRadians(170 + i * 20);
			k.bar(Math.cos(a) * 2.6, 1.25, Math.sin(a) * 2.6, Math.cos(b) * 2.6, 1.25, Math.sin(b) * 2.6, 0.03, 0.03, 5);
		}

		// Rungs up its side.
		for (int i = 0; i < 9; i++) {
			k.at(0, 0, 0, 128).bow(-0.2, -3.7 + i * 0.45, r, 0.2, -3.7 + i * 0.45, r, 0, 0, 0.16, 0.02, 4, 4).end();
		}

		// Salt that the wind left at its back.
		for (int i = 0; i < 6; i++) {
			double a = Math.toRadians(195 + i * 28);
			k.mat(CommonTiles.GRAIN, FlatsLand.WHITE).heap(Math.cos(a) * 2.9, -4.25, Math.sin(a) * 2.9, k.r(i, 1.0, 1.7), k.r(i + 9, 0.7, 1.7), k.r(i + 19, 0.9, 1.5), 5, 0.4);
		}
	}

	/** The station's roof, all that looks out of the salt: a barrel of plates 9 long (x) and 7 wide, a skylight, a ventilator pipe, a broken edge. */
	private static void roof(Kit k) {
		double half = 3.5;
		k.mat(CommonTiles.PAINT_PANEL, 0xFFD8CDB8).scale(1.6).both(true);
		k.surface(6, 12, (a, b) -> {
			double t = Math.PI * (0.02 + 0.96 * b);
			return Kit.p(-4.5 + 9 * a, 1.95 * Math.sin(t) - 0.25, -half * Math.cos(t));
		}, (i, j) -> i == 5 && j > 8 || i == 2 && (j == 4 || j == 5) || i == 3 && (j == 4 || j == 5));

		for (int i = 0; i <= 6; i++) {
			double x = -4.5 + i * 1.5;
			double[] p = new double[13 * 3];

			for (int j = 0; j <= 12; j++) {
				double t = Math.PI * (0.02 + 0.96 * j / 12.0);
				p[j * 3] = x;
				p[j * 3 + 1] = 2.0 * Math.sin(t) - 0.25;
				p[j * 3 + 2] = -(half + 0.05) * Math.cos(t);
			}

			k.mat(CommonTiles.RUST, 0xFFC8B8A8).tube(0.07, 5, false, p);
		}

		// The ends, sunk in.
		for (int s = -1; s <= 1; s += 2) {
			double x = s * 4.46;
			k.mat(CommonTiles.PAINT_PANEL, 0xFFB8AC98).surface(8, 1, (a, b) -> Kit.p(x, b * (1.95 * Math.sin(Math.PI * a) - 0.25) - 0.6 * (1 - b), -half * Math.cos(Math.PI * a)));
		}

		k.both(false);
		// The skylight over the office: frame, two panes, one of them salted shut.
		k.mat(CommonTiles.IRON).bev(-1.6, 1.5, -1.05, 1.6, 1.86, -0.92, 0.02).bev(-1.6, 1.5, 0.92, 1.6, 1.86, 1.05, 0.02).bev(-1.6, 1.5, -1.05, -1.47, 1.86, 1.05, 0.02).bev(1.47, 1.5, -1.05, 1.6, 1.86, 1.05, 0.02).box(-0.05, 1.6, -1, 0.05, 1.84, 1);
		k.mat(CommonTiles.LAMP_DEAD).box(-1.47, 1.7, -0.95, -0.05, 1.74, 0.95).mat(OutpostsTiles.SALT_WINDOW).box(0.05, 1.7, -0.95, 1.47, 1.74, 0.95);
		// Salt that blew against it.
		k.mat(CommonTiles.GRAIN, FlatsLand.WHITE).heap(-3.4, -0.2, -2.4, 2.4, 1.3, 1.7, 5, 0.35).heap(0.6, -0.2, 3.1, 2.8, 0.8, 1.2, 5, 0.35).heap(4.2, -0.2, 1.8, 1.4, 1.0, 2.0, 5, 0.35);
	}

	/** One of the stakes he set, one for every year the sea was farther out: a scale, a ring of paint, a rag; v % 9: which. */
	private static void stake(Kit k) {
		double h = 2.4 - 0.12 * (k.v % 9);
		double lean = k.r(1, -7, 7);
		k.at(0, 0, 0, k.r(2, 0, 40), lean, k.r(3, -5, 5));
		k.mat(CommonTiles.BOARD_GREY).beam(0, -0.4, 0, 0, h, 0, 0.12, 0.12);
		k.mat(HarbourTiles.GAUGE_SCALE).onSouth(-0.055, 0.2, 0.055, h - 0.2, 0.064, 0, 0, 0.5, 1);
		k.mat(CommonTiles.PAINT, k.v % 2 == 0 ? Kit.RED : Kit.OCHRE).box(-0.07, h - 0.34, -0.07, 0.07, h - 0.2, 0.07);
		k.mat(CommonTiles.IRON).hoop(0, h + 0.08, 0, 0.09, 0.015, 9, 4, 2);

		for (int i = 0; i <= k.v % 9; i++) {
			k.mat(CommonTiles.WOOD_BROWN, 0xFF6A4A38).box(-0.066, 0.5 + i * 0.09, 0.05, 0.02, 0.52 + i * 0.09, 0.068);
		}

		k.mat(CommonTiles.CANVAS, k.pick(5, Kit.RED, Kit.TEAL, 0xFFE8E0D0)).both(true).surface(5, 1, (a, b) -> Kit.p(0.06 + a * 0.75, h - 0.42 - 0.12 * a - b * (0.24 - 0.14 * a), 0.10 * Math.sin(a * 6))).both(false);
		k.end();
		k.mat(CommonTiles.GRAIN, FlatsLand.WHITE).heap(0, -0.05, 0, 0.45, 0.22, 0.4, 4, 0.5);
	}

	/** The white louvred box with the instruments, on four legs, 1.9 high; its door (front) hangs open. */
	private static void shelter(Kit k) {
		k.mat(CommonTiles.PAINT, 0xFFF4F0E6);

		for (int i = 0; i < 4; i++) {
			k.beam(i % 2 == 0 ? -0.5 : 0.5, -0.2, i < 2 ? -0.38 : 0.38, i % 2 == 0 ? -0.4 : 0.4, 1.05, i < 2 ? -0.3 : 0.3, 0.07, 0.07);
		}

		k.mat(CommonTiles.LOUVRE, 0xFFFFFFFF).box(-0.45, 1.05, -0.35, -0.41, 1.75, 0.35).box(0.41, 1.05, -0.35, 0.45, 1.75, 0.35).box(-0.45, 1.05, -0.35, 0.45, 1.75, -0.31);
		k.mat(CommonTiles.PAINT, 0xFFF4F0E6).box(-0.45, 1.02, -0.35, 0.45, 1.07, 0.35).at(0, 1.78, 0, 0, 7, 0).bev(-0.56, 0, -0.46, 0.56, 0.06, 0.48, 0.02).end();
		k.at(0.45, 1.05, 0.35, -112).mat(CommonTiles.LOUVRE, 0xFFFFFFFF).box(-0.88, 0, 0, 0, 0.68, 0.04).end();
		k.mat(HarbourTiles.BRONZE).at(-0.18, 1.44, -0.32, 0, 90, 0).lathe(12, 0.15, 0, 0.15, 0.075, 0, 0.075).end();
		k.mat(HarbourTiles.DIAL).onSouth(-0.32, 1.3, -0.04, 1.58, -0.24, 0, 0, 1, 1).mat(HarbourTiles.BRONZE).post(0.12, -0.2, 1.1, 1.6, 0.018, 0.018, 6).post(0.24, -0.2, 1.1, 1.56, 0.018, 0.018, 6);
		k.mat(CommonTiles.PAINT, Kit.RED).post(0.12, -0.178, 1.14, 1.32, 0.006, 0.006, 4).mat(OutpostsTiles.TIDE_PAPER).at(-0.05, 1.085, 0.1, 20).box(-0.14, 0, -0.1, 0.14, 0.01, 0.1).end();
	}

	/** A folded blanket with a paper on top of it, tied with string. */
	private static void blanket(Kit k) {
		k.mat(CommonTiles.CANVAS, 0xFF7A98A0).bev(-0.3, 0, -0.22, 0.3, 0.07, 0.22, 0.025).mat(CommonTiles.CANVAS, 0xFF6E8C94).bev(-0.29, 0.07, -0.21, 0.29, 0.13, 0.21, 0.025);
		k.mat(OutpostsTiles.TIDE_PAPER).at(0.02, 0.135, 0.02, 12).box(-0.14, 0, -0.1, 0.14, 0.006, 0.1).end();
	}

	/** The station's sign: nine dots, three by three, on enamel; 1 wide. */
	private static void sign(Kit k) {
		k.mat(CommonTiles.IRON).box(-0.52, -0.02, -0.5, 0.52, 1.02, -0.46);
		k.mat(OutpostsTiles.NINE_DOTS).box(-0.48, 0.02, -0.46, 0.48, 0.98, -0.43, Kit.SOUTH);
		k.mat(CommonTiles.RUST);

		for (int i = 0; i < 4; i++) {
			k.ball(i % 2 == 0 ? -0.44 : 0.44, i < 2 ? 0.06 : 0.94, -0.43, 0.025, 5, 3);
		}
	}

	/** The hatch over the shaft, thrown open against the wall: a round lid with a wheel (back at z -0.5). */
	private static void hatch(Kit k) {
		k.at(0, 0.95, -0.42, 0, 82, 0);
		k.mat(CommonTiles.STEEL, 0xFFC8B8A0).lathe(18, 0, 0, 0.78, 0, 0.84, 0.05, 0.84, 0.14, 0.7, 0.2, 0, 0.22);
		k.mat(CommonTiles.IRON).hoop(0, 0.36, 0, 0.34, 0.03, 14, 5, 1).post(0, 0, 0.18, 0.4, 0.05, 0.05, 6);

		for (int i = 0; i < 4; i++) {
			double a = i * Math.PI / 2 + 0.4;
			k.bar(0, 0.36, 0, Math.cos(a) * 0.34, 0.36, Math.sin(a) * 0.34, 0.022, 0.022, 4);
		}

		k.end();
		k.mat(CommonTiles.IRON).box(-0.2, 0.02, -0.48, 0.2, 0.16, -0.3);
	}

	// --- The office --------------------------------------------------------------------------------------------

	/** A window two wide with salt grown against it from outside, a little daylight in it (its back at z -0.5, y: its sill). */
	private static void window(Kit k) {
		k.mat(OutpostsTiles.SALT_WINDOW, 0xFFC8D8D4).bright();
		k.quad(Kit.p(-0.95, 1.35, -0.49), Kit.p(-0.95, 0, -0.49), Kit.p(0, 0, -0.49), Kit.p(0, 1.35, -0.49), 0, 0, 0.5, 1).quad(Kit.p(0, 1.35, -0.49), Kit.p(0, 0, -0.49), Kit.p(0.95, 0, -0.49), Kit.p(0.95, 1.35, -0.49), 0.5,
				0, 1, 1);
		k.lit().mat(CommonTiles.PAINT, GREEN);
		k.bev(-1.05, -0.1, -0.5, 1.05, 0.02, -0.34, 0.02).bev(-1.05, 1.33, -0.5, 1.05, 1.45, -0.38, 0.02).bev(-1.05, 0, -0.5, -0.93, 1.35, -0.38, 0.02).bev(0.93, 0, -0.5, 1.05, 1.35, -0.38, 0.02).box(-0.03, 0, -0.5, 0.03, 1.35, -0.42)
				.box(-0.95, 0.66, -0.5, 0.95, 0.7, -0.43);
		// On the sill: shells in order of size, a dead fly's worth of dust.
		for (int i = 0; i < 6; i++) {
			k.mat(CommonTiles.SHELL, k.pick(i, 0xFFF0C8B0, 0xFFE8E0D0, 0xFFB8D0C8)).ball(-0.7 + i * 0.2, 0.05, -0.40, 0.03 + i * 0.006, 0.03 + i * 0.005, 0.03, 7, 4, -90, 90);
		}

		k.holo(CommonTiles.GLOW_SPOT, 0xBFE8E0, 34).quad(Kit.p(-1.3, 1.8, -0.3), Kit.p(-1.3, -0.5, -0.3), Kit.p(1.3, -0.5, -0.3), Kit.p(1.3, 1.8, -0.3), 0, 0, 1, 1).lit();
	}

	/** A small table, a board, a game: opposite the chair a jointed arm grows out of the wall and thinks (player at -z ... the table's back at z +0.5). */
	private static void chess(Kit k) {
		k.mat(HomeTiles.TABLE_TOP).bev(-0.62, 0.70, -0.42, 0.62, 0.76, 0.46, 0.015);
		k.mat(CommonTiles.WOOD_BROWN);

		for (int i = 0; i < 4; i++) {
			k.beam(i % 2 == 0 ? -0.54 : 0.54, 0, i < 2 ? -0.34 : 0.38, i % 2 == 0 ? -0.54 : 0.54, 0.7, i < 2 ? -0.34 : 0.38, 0.06, 0.06);
		}

		k.mat(OutpostsTiles.CHESS).box(-0.3, 0.76, -0.3, 0.3, 0.785, 0.3);
		// Shells and nuts for pieces: the game is nearly over. Light ones: the man's; dark: the machine's.
		int[][] pieces = {{6, 0, 2, 0}, {5, 1, 0, 0}, {7, 1, 0, 0}, {3, 3, 0, 0}, {2, 2, 1, 0}, {4, 7, 2, 1}, {3, 5, 0, 1}, {5, 6, 0, 1}, {6, 4, 1, 1}, {1, 6, 1, 1}, {0, 5, 0, 1}};

		for (int[] p : pieces) {
			double x = -0.2625 + p[0] * 0.075;
			double z = -0.2625 + p[1] * 0.075;
			double h = p[2] == 2 ? 0.13 : p[2] == 1 ? 0.1 : 0.065;
			k.mat(p[3] == 0 ? CommonTiles.SHELL : HarbourTiles.BRONZE, p[3] == 0 ? 0xFFF8ECDC : 0xFF9A7A50).latheAt(x, 0.785, z, 7, 0.026, 0, 0.026, 0.012, 0.013, h * 0.4, 0.02, h * 0.75, 0.012, h, 0, h);
		}

		// Taken ones beside the board, in two rows.
		for (int i = 0; i < 9; i++) {
			boolean light = i < 5;
			k.mat(light ? CommonTiles.SHELL : HarbourTiles.BRONZE, light ? 0xFFF8ECDC : 0xFF9A7A50).latheAt(light ? 0.42 : -0.42, 0.76, -0.2 + (i % 5) * 0.09, 7, 0.026, 0, 0.026, 0.012, 0.013, 0.03, 0.02, 0.05, 0, 0.065);
		}

		// The arm, a piece in its fingers, held over the board.
		k.mat(CommonTiles.PAINT, CREAM).bev(-0.16, 1.0, 0.36, 0.16, 1.3, 0.5, 0.03);
		k.mat(HarbourTiles.BRONZE).ball(0, 1.15, 0.34, 0.07, 8, 5).bar(0, 1.15, 0.34, -0.2, 1.36, 0.18, 0.028, 0.024, 6).ball(-0.2, 1.36, 0.18, 0.04, 7, 4).bar(-0.2, 1.36, 0.18, -0.11, 1.02, 0.02, 0.022, 0.018, 6);
		k.mat(CommonTiles.IRON).bar(-0.11, 1.02, 0.02, -0.13, 0.93, 0.02, 0.008, 0.008, 4).bar(-0.11, 1.02, 0.02, -0.09, 0.93, 0.02, 0.008, 0.008, 4);
		k.mat(HarbourTiles.BRONZE, 0xFF9A7A50).latheAt(-0.11, 0.86, 0.02, 7, 0.022, 0, 0.013, 0.03, 0.02, 0.07, 0, 0.09);
		k.mat(CommonTiles.PAINT, TEAL).bright().ball(0.09, 1.22, 0.355, 0.022, 7, 4).lit();
	}

	/** Two cups: 0 an old brown one with a dry ring in it, 1 white and clean, on a folded cloth, its spoon laid straight. */
	private static void cup(Kit k) {
		boolean clean = k.kind(2) == 1;

		if (clean) {
			k.mat(HomeTiles.LINEN).box(-0.12, 0, -0.1, 0.12, 0.012, 0.1);
			k.mat(HomeTiles.COPPER, 0xFFE0E0E0).box(0.075, 0.012, -0.07, 0.085, 0.018, 0.06);
		}

		k.mat(HomeTiles.CROCKERY, clean ? 0xFFFFFFFF : 0xFFA88A68).lathe(12, 0, 0.012, 0.035, 0.012, 0.05, 0.04, 0.052, 0.1, 0.046, 0.1, 0.043, 0.04, 0, 0.025);
		k.mat(HomeTiles.CROCKERY, clean ? 0xFFF4F4F0 : 0xFFA88A68).bow(0, 0.085, -0.05, 0, 0.035, -0.047, 0, 0, -0.035, 0.007, 6, 4);
	}

	/** The tide's own writing desk: a drum that turns, a pen on a wire, metres of paper that run over its edge to the floor (2 wide, operator at +z). */
	private static void recorder(Kit k) {
		k.mat(CommonTiles.PAINT_PANEL, GREEN).bev(-0.95, 0, -0.45, 0.95, 0.82, 0.25, 0.03);
		k.mat(HomeTiles.TABLE_TOP).bev(-1.0, 0.82, -0.48, 1.0, 0.88, 0.34, 0.015);
		// Drum and rollers under a glass hood.
		k.mat(HarbourTiles.BRONZE).at(0, 1.14, -0.16).b.rotateZ(90.0F);
		k.mat(OutpostsTiles.TIDE_PAPER).scale(1.25).lathe(16, 0.2, -0.62, 0.2, 0.62);
		k.mat(HarbourTiles.BRONZE).lathe(16, 0, 0.62, 0.24, 0.62, 0.24, 0.67, 0, 0.67).lathe(16, 0, -0.67, 0.24, -0.67, 0.24, -0.62, 0, -0.62);
		k.end();
		k.mat(CommonTiles.IRON).box(-0.76, 0.88, -0.24, -0.68, 1.18, -0.08).box(0.68, 0.88, -0.24, 0.76, 1.18, -0.08);
		// The pen on its carriage.
		k.mat(CommonTiles.IRON).bar(-0.74, 1.42, -0.02, 0.74, 1.42, -0.02, 0.014, 0.014, 5);
		k.mat(HarbourTiles.BRONZE).box(0.18, 1.36, -0.07, 0.28, 1.46, 0.03).bar(0.23, 1.38, -0.02, 0.23, 1.27, -0.05, 0.012, 0.004, 4);
		// The paper: over the edge, down, over the floor; for years a flat line.
		k.mat(OutpostsTiles.TIDE_PAPER).both(true).surface(2, 12, (a, b) -> {
			double t = b * 2.9;
			double y = t < 0.35 ? 1.02 - t * 0.35 : t < 1.25 ? 0.90 - (t - 0.35) * 0.95 : 0.03 + 0.05 * Math.sin((t - 1.25) * 5.0) * (1 - (t - 1.25) / 1.65);
			double z = t < 0.35 ? 0.04 + t * 0.95 : t < 1.25 ? 0.375 + 0.02 * Math.sin(t * 7) : 0.38 + (t - 1.25);
			return Kit.p(-0.55 + 1.1 * a, y, z);
		}, null, 0, 0, 1, 1).both(false);
		// Dials.
		for (int i = 0; i < 3; i++) {
			k.mat(HarbourTiles.DIAL).onSouth(-0.8 + i * 0.32, 0.46, -0.54 + i * 0.32, 0.72, 0.255, 0, 0, 1, 1);
		}

		k.mat(CommonTiles.BOARD_BROWN).onSouth(0.36, 0.12, 0.84, 0.42, 0.255, 0, 0, 1, 1);
		k.mat(HomeTiles.BOOKS).box(0.72, 0.88, 0.02, 0.92, 0.92, 0.28).mat(CommonTiles.PAINT, Kit.OCHRE).bar(0.6, 0.90, 0.08, 0.66, 0.9, 0.24, 0.008, 0.008, 5);
	}

	/** Days counted on a wall, 2 x 2, in fives, four rows deep (back at z -0.5). */
	private static void strokes(Kit k) {
		int turn = k.kind(4);
		k.glass(OutpostsTiles.STROKES, k.pick(3, 0xFFFFFF, 0xF0E8D8, 0xE8F0EC), 190);
		double u0 = (turn & 1) * 0.0;
		k.quad(Kit.p(-1.0, 2.0, -0.485), Kit.p(-1.0, 0, -0.485), Kit.p(1.0, 0, -0.485), Kit.p(1.0, 2.0, -0.485), u0, 0, 1, 1).lit();
	}

	/** A wall of small drawers, each a year of tides (2 wide, 2.4 high, back at z -0.5); one stands open. */
	private static void cards(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN).bev(-1.0, 0, -0.5, 1.0, 2.4, -0.1, 0.02);

		for (int i = 0; i < 2; i++) {
			for (int j = 0; j < 2; j++) {
				k.mat(OutpostsTiles.CARD_SLOTS).onSouth(-0.96 + i * 0.96, 0.12 + j * 1.1, i * 0.96, 1.2 + j * 1.1, -0.095, 0, 0, 1, 1);
			}
		}

		k.mat(CommonTiles.WOOD_BROWN).box(0.26, 1.22, -0.1, 0.46, 1.36, 0.2).mat(HomeTiles.LINEN).box(0.28, 1.3, -0.08, 0.44, 1.39, 0.17);
		k.mat(CommonTiles.PAINT, CREAM).at(-0.4, 2.41, -0.3, 14).box(-0.3, 0, -0.16, 0.3, 0.26, 0.16).end();
	}

	// --- Machines ----------------------------------------------------------------------------------------------

	/** The switchboard: marble, knife switches, dials, one great lever (2 wide, 2.1 high, back at z -0.5). */
	private static void board(Kit k) {
		k.mat(CommonTiles.STEEL, 0xFF9AA8A0).bev(-1.0, 0, -0.5, 1.0, 2.1, -0.34, 0.02);
		k.mat(CommonTiles.PAINT, 0xFFDCD8CC).box(-0.9, 0.5, -0.34, 0.9, 2.0, -0.30);

		for (int i = 0; i < 4; i++) {
			k.mat(HarbourTiles.DIAL).onSouth(-0.82 + i * 0.42, 1.54, -0.46 + i * 0.42, 1.9, -0.295, 0, 0, 1, 1);
		}

		for (int i = 0; i < 5; i++) {
			double x = -0.72 + i * 0.25;
			boolean open = i != 2;
			k.mat(HomeTiles.COPPER).box(x - 0.03, 0.8, -0.30, x + 0.03, 0.86, -0.24).box(x - 0.03, 1.16, -0.30, x + 0.03, 1.22, -0.24);
			k.mat(HomeTiles.COPPER).beam(x, 0.83, -0.26, x, open ? 1.06 : 1.19, open ? 0.02 : -0.26, 0.035, 0.012);
			k.mat(CommonTiles.PAINT, 0xFF2A2422).bar(x, open ? 1.06 : 1.19, open ? 0.02 : -0.24, x, open ? 1.14 : 1.27, open ? 0.12 : -0.14, 0.022, 0.026, 6);
		}

		// The great lever, down.
		k.mat(CommonTiles.IRON).bev(0.56, 0.72, -0.30, 0.84, 1.3, -0.22, 0.02).bar(0.7, 1.0, -0.2, 0.7, 0.66, 0.12, 0.03, 0.026, 6);
		k.mat(CommonTiles.PAINT, Kit.RED).bar(0.58, 0.64, 0.13, 0.82, 0.64, 0.13, 0.04, 0.04, 7);
		k.mat(CommonTiles.PAINT, 0xFFFFB050).bright().ball(0.7, 1.42, -0.28, 0.035, 7, 4).lit();
		k.mat(CommonTiles.HAZARD).onSouth(-0.95, 0.3, 0.95, 0.44, -0.33, 0, 0, 1, 0.25);
	}

	/** The engine: one upright cylinder, a flywheel as high as a man, a dynamo; oil cans, a rag (3.6 long along x, 2 deep; the flywheel at -x). */
	private static void engine(Kit k) {
		k.mat(CommonTiles.STEEL, 0xFF8A938C).bev(-1.7, 0, -0.7, 1.8, 0.3, 0.7, 0.04);
		// Crankcase, cylinder, head, valves.
		k.mat(CommonTiles.PAINT, GREEN).bev(-0.45, 0.3, -0.42, 0.6, 0.95, 0.42, 0.06);
		k.mat(CommonTiles.PAINT, GREEN).latheAt(0.08, 0.95, 0, 14, 0.36, 0, 0.36, 0.08, 0.3, 0.12, 0.3, 0.72, 0.38, 0.76, 0.38, 0.88, 0.2, 0.96, 0, 0.98);

		for (int i = 0; i < 5; i++) {
			k.mat(CommonTiles.IRON).latheAt(0.08, 1.12 + i * 0.11, 0, 14, 0.3, 0, 0.37, 0.01, 0.37, 0.04, 0.3, 0.05);
		}

		k.mat(HarbourTiles.BRONZE).post(-0.1, 0.18, 1.85, 2.12, 0.03, 0.03, 6).post(0.24, 0.18, 1.85, 2.08, 0.03, 0.03, 6).bar(-0.16, 2.12, 0.18, 0.3, 2.08, 0.18, 0.03, 0.03, 6);
		k.mat(CommonTiles.PIPE).tube(0.08, 8, false, 0.36, 1.75, 0, 0.75, 1.85, 0, 0.86, 2.3, 0, 0.86, 4.9, 0);
		k.mat(CommonTiles.RUST).latheAt(0.86, 2.7, 0, 10, 0.08, 0, 0.18, 0.05, 0.18, 0.85, 0.08, 0.9);
		// The flywheel, its belt to the dynamo.
		k.at(-1.0, 1.02, 0).b.rotateZ(90.0F);
		k.mat(CommonTiles.PAINT, Kit.RED).lathe(22, 0.82, -0.12, 0.94, -0.12, 0.94, 0.12, 0.82, 0.12, 0.82, -0.12);
		k.mat(CommonTiles.PAINT, Kit.RED);

		for (int i = 0; i < 6; i++) {
			double a = i * Math.PI / 3 + 0.3;
			k.beam(0, 0, 0, Math.cos(a) * 0.86, 0, Math.sin(a) * 0.86, 0.09, 0.07);
		}

		k.mat(CommonTiles.IRON).lathe(12, 0, -0.2, 0.14, -0.2, 0.14, 0.2, 0, 0.2).end();
		k.mat(CommonTiles.STEEL).bar(-1.3, 1.02, 0, -0.4, 1.02, 0, 0.06, 0.06, 8);
		k.mat(CommonTiles.PAINT, 0xFF50606A).at(1.25, 0.72, 0).b.rotateX(90.0F);
		k.mat(CommonTiles.PAINT, 0xFF50606A).lathe(16, 0, -0.52, 0.3, -0.52, 0.42, -0.42, 0.42, 0.42, 0.3, 0.52, 0, 0.52).end();
		k.mat(HomeTiles.COPPER).at(1.25, 0.72, 0.53).b.rotateX(90.0F);
		k.lathe(12, 0, 0, 0.16, 0, 0.16, 0.12, 0, 0.12).end();
		k.mat(CommonTiles.IRON).box(0.95, 0.3, -0.36, 1.55, 0.42, 0.36);
		// Gauges on a stalk; a can, a rag.
		k.mat(HarbourTiles.BRONZE).post(0.45, 0.62, 0.3, 1.35, 0.03, 0.03, 6).mat(HarbourTiles.DIAL).onSouth(0.3, 1.24, 0.6, 1.54, 0.68, 0, 0, 1, 1).mat(HarbourTiles.BRONZE).box(0.29, 1.23, 0.58, 0.61, 1.55, 0.675);
		k.mat(HomeTiles.COPPER).latheAt(-0.3, 0.3, 0.6, 9, 0.09, 0, 0.09, 0.14, 0.02, 0.24, 0.01, 0.34);
		k.mat(CommonTiles.CANVAS_WORN, Kit.RED).heap(1.6, 0.3, 0.52, 0.17, 0.07, 0.14, 4, 0.8);
		k.mat(CommonTiles.CABLES).tube(0.04, 5, false, 1.6, 0.6, 0.2, 1.95, 0.4, 0.3, 2.1, 0.05, 0.2, 2.4, 0.03, 0.2);
	}

	/**
	 * The computer that measures the sea: a console under a round window in which a tide line breathes, rows of lamps, a horn to speak through, a microphone bent
	 * towards whoever sits there; asleep only the window and a few lamps are lit (3 wide, 3.4 high, operator at +z).
	 */
	private static void core(Kit k, boolean on) {
		k.mat(CommonTiles.PAINT_PANEL, CREAM).bev(-1.5, 0, -0.5, 1.5, 2.5, 0.0, 0.05);
		k.mat(CommonTiles.PAINT, GREEN).bev(-0.95, 2.5, -0.5, 0.95, 3.3, -0.06, 0.12);
		// The desk.
		k.mat(CommonTiles.PAINT_PANEL, GREEN).bev(-1.4, 0, 0.0, 1.4, 0.72, 0.42, 0.04);
		k.mat(CommonTiles.STEEL, 0xFFC8C4B4).at(0, 0.72, 0.0, 0, 14, 0).bev(-1.45, 0, 0.0, 1.45, 0.07, 0.62, 0.02);
		k.mat(CommonTiles.SWITCHES).both(false).quad(Kit.p(-1.3, 0.075, 0.08), Kit.p(-1.3, 0.075, 0.54), Kit.p(-0.45, 0.075, 0.54), Kit.p(-0.45, 0.075, 0.08), 0, 0, 1, 0.5);
		k.quad(Kit.p(0.45, 0.075, 0.08), Kit.p(0.45, 0.075, 0.54), Kit.p(1.3, 0.075, 0.54), Kit.p(1.3, 0.075, 0.08), 0, 0.5, 1, 1);

		for (int row = 0; row < 3; row++) {
			for (int i = 0; i < 9; i++) {
				k.mat(CommonTiles.PAINT, (row + i) % 5 == 0 ? Kit.OCHRE : CREAM).bev(-0.38 + i * 0.085, 0.07, 0.14 + row * 0.12, -0.31 + i * 0.085, 0.105, 0.22 + row * 0.12, 0.01);
			}
		}

		k.end();
		// The window.
		k.mat(HarbourTiles.BRONZE).at(0, 1.72, 0.0, 0, 90, 0).lathe(24, 0.56, 0.0, 0.66, 0.02, 0.66, 0.1, 0.56, 0.12, 0.53, 0.06).end();
		k.mat(CommonTiles.PAINT, 0xFF14302E).at(0, 1.72, 0.015, 0, 90, 0).disc(0, 0, 0, 0.55, 24, true).end();
		k.holo(OutpostsTiles.CORE_WAVE, on ? 0x9AF4E0 : 0x64BEB0, on ? 255 : 170).quad(Kit.p(-0.52, 2.24, 0.03), Kit.p(-0.52, 1.2, 0.03), Kit.p(0.52, 1.2, 0.03), Kit.p(0.52, 2.24, 0.03), 0, 0, 1, 1).lit();

		// Lamps.
		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.PAINT, 0xFF2C3430).box(s * 1.08 - 0.34, 1.12, -0.02, s * 1.08 + 0.34, 2.3, 0.02);
			k.holo(OutpostsTiles.CORE_LAMPS, on ? 0xFFD48A : 0xC08A50, on ? 255 : 90);
			k.quad(Kit.p(s * 1.08 - 0.32, 2.28, 0.03), Kit.p(s * 1.08 - 0.32, 1.14, 0.03), Kit.p(s * 1.08 + 0.32, 1.14, 0.03), Kit.p(s * 1.08 + 0.32, 2.28, 0.03), 0, s > 0 ? 0 : 0, 1, 1).lit();
		}

		k.mat(OutpostsTiles.NINE_DOTS).onSouth(-0.24, 2.72, 0.24, 3.2, -0.055, 0, 0, 1, 1);

		for (int s = -1; s <= 1; s += 2) {
			for (int i = 0; i < 3; i++) {
				boolean lit = on || i == 1 && s > 0;
				k.mat(CommonTiles.PAINT, lit ? s > 0 ? TEAL : AMBER : 0xFF5A5048);

				if (lit) {
					k.bright();
				}

				k.ball(s * (0.42 + i * 0.17), 2.95, -0.05, 0.05, 8, 5).lit();
			}
		}

		// The horn, the microphone.
		k.at(1.16, 2.5, -0.2, -14, -8, 0).mat(HarbourTiles.BRONZE).both(true).b.rotateX(90.0F);
		k.lathe(14, 0.05, -0.2, 0.06, 0.1, 0.13, 0.36, 0.32, 0.56, 0.35, 0.57).both(false).end();
		k.mat(CommonTiles.IRON).tube(0.016, 5, false, -0.7, 0.68, 0.3, -0.72, 1.05, 0.34, -0.55, 1.2, 0.5, -0.4, 1.16, 0.6).mat(HarbourTiles.BRONZE).ball(-0.37, 1.15, 0.62, 0.05, 8, 5);
		// Cables up into the ceiling.
		for (int i = 0; i < 5; i++) {
			double x = -0.7 + i * 0.35;
			k.mat(CommonTiles.PAINT, k.pick(i + 20, 0xFF3E4A48, 0xFF7A4A38, 0xFF55585A)).tube(0.05, 6, false, x, 3.25, -0.3, x * 1.1, 3.9, -0.32, x * 1.4, 4.5, -0.2, x * 1.7, 5.0, -0.1);
		}

		// Somebody knitted it a scarf.
		k.mat(CommonTiles.CANVAS, Kit.RED).both(true);
		k.surface(8, 1, (a, b) -> Kit.p(-1.02 + 2.04 * a, 2.52 + 0.05 * Math.cos(a * 25) + (b - 0.5) * 0.22 - 0.10 * Math.sin(a * Math.PI), 0.02 + 0.05 * Math.sin(a * Math.PI) + 0.02 * b));
		k.surface(1, 4, (a, b) -> Kit.p(-1.12 + 0.24 * a + 0.05 * Math.sin(b * 5), 2.56 - 0.95 * b, 0.05 + 0.02 * Math.sin(b * 8)));
		k.mat(CommonTiles.CANVAS, Kit.OCHRE).surface(1, 1, (a, b) -> Kit.p(-1.10 + 0.24 * a, 1.82 - 0.09 * b, 0.075)).surface(1, 1, (a, b) -> Kit.p(-1.09 + 0.24 * a, 2.02 - 0.09 * b, 0.075)).both(false);
		// The paper it writes: a short strip hangs out.
		k.mat(OutpostsTiles.TIDE_PAPER).both(true).surface(1, 4, (a, b) -> Kit.p(0.62 + 0.2 * a, 1.06 - 0.34 * b, 0.03 + 0.16 * Math.sin(b * 1.8)), null, 0, 0, 0.4, 0.3).both(false);

		if (on) {
			k.holo(CommonTiles.GLOW_SPOT, 0x9AF4E0, 40).quad(Kit.p(-1.3, 3.0, 0.1), Kit.p(-1.3, 0.45, 0.1), Kit.p(1.3, 0.45, 0.1), Kit.p(1.3, 3.0, 0.1), 0, 0, 1, 1).lit();
		}
	}

	/** What shows on the machine while it speaks, four moments of it: the light in its window beats, and rings come out of the horn. */
	private static void voice(Kit k) {
		int n = k.kind(4);
		int[] glow = {120, 200, 150, 235};
		k.holo(CommonTiles.GLOW_SPOT, 0x9AF4E0, glow[n]).quad(Kit.p(-1.0, 2.72, 0.12), Kit.p(-1.0, 0.72, 0.12), Kit.p(1.0, 0.72, 0.12), Kit.p(1.0, 2.72, 0.12), 0, 0, 1, 1).lit();
		k.at(1.16, 2.5, -0.2, -14, -8, 0).b.rotateX(90.0F);
		k.holo(CommonTiles.GLOW_SPOT, 0xFFE2A0, glow[(n + 1) % 4]).disc(0, 0.5, 0, 0.33, 14, true).lit();

		for (int i = 0; i < 3; i++) {
			double far = (i + n / 4.0) / 3.0;
			k.holo(CommonTiles.PAINT, 0xFFE2A0, (int) (190 * (1.0 - far))).both(true).hoop(0, 0.6 + far * 0.62, 0, 0.3 + far * 0.3, 0.012, 20, 4, 1).both(false).lit();
		}

		k.end();
	}

	/** A cabinet with two reels of tape (1.1 wide, 2.4 high, back at z -0.5). */
	private static void tape(Kit k, boolean on) {
		k.mat(CommonTiles.PAINT_PANEL, k.kind(3) == 1 ? 0xFFB8C8BC : CREAM).bev(-0.55, 0, -0.5, 0.55, 2.4, 0.18, 0.03);
		k.mat(OutpostsTiles.TAPE_DECK).onSouth(-0.48, 0.5, 0.48, 1.46, 0.185, 0, 0, 1, 1);
		k.mat(CommonTiles.PAINT, 0xFF2C3430).onSouth(-0.48, 1.5, 0.48, 2.2, 0.185, 0, 0, 1, 1);

		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 0.24, 1.86, 0.2, 0, 0, k.r(s + 4, 0, 120));
			k.glass(OutpostsTiles.REEL, 0xFFFFFF, 255).quad(Kit.p(-0.23, 0.23, 0), Kit.p(-0.23, -0.23, 0), Kit.p(0.23, -0.23, 0), Kit.p(0.23, 0.23, 0), 0, 0, 1, 1).lit().end();
		}

		k.mat(HarbourTiles.BRONZE).box(-0.5, 2.24, 0.16, 0.5, 2.28, 0.2);
		k.mat(CommonTiles.LOUVRE).onSouth(-0.44, 0.08, 0.44, 0.42, 0.185, 0, 0, 1, 0.5);

		for (int i = 0; i < 4; i++) {
			boolean lit = on && k.r(i + 9) < 0.75;
			k.mat(CommonTiles.PAINT, lit ? i % 2 == 0 ? TEAL : AMBER : 0xFF5A5048);

			if (lit) {
				k.bright();
			}

			k.box(-0.36 + i * 0.2, 2.31, 0.15, -0.28 + i * 0.2, 2.35, 0.2).lit();
		}
	}

	/** The stilling tube: glass, four high; 0 the lowest with the last water and the float in it, 1 dry with its chain, 2 its top with the wheel (back at z -0.5). */
	private static void tube(Kit k) {
		int part = k.kind(3);
		k.mat(CommonTiles.BOARD_GREY).box(-0.26, 0, -0.5, 0.26, 4, -0.44);
		k.mat(HarbourTiles.GAUGE_SCALE).onSouth(-0.25, 0, -0.13, 4, -0.435, 0, 0, 1, 1);

		for (int i = 0; i < 3; i++) {
			k.mat(HarbourTiles.BRONZE).latheAt(0.05, 0.3 + i * 1.7, -0.28, 12, 0.15, 0, 0.17, 0.02, 0.17, 0.08, 0.15, 0.1).box(-0.02, 0.32 + i * 1.7, -0.46, 0.12, 0.4 + i * 1.7, -0.4);
		}

		if (part == 0) {
			k.glass(CommonTiles.WATER_DARK, 0x5FA8A0, 190).latheAt(0.05, 0.05, -0.28, 12, 0.13, 0, 0.13, 1.3, 0, 1.3).lit();
			k.mat(CommonTiles.PAINT, Kit.RED).ball(0.05, 1.38, -0.28, 0.1, 9, 6).mat(CommonTiles.PAINT, 0xFFFFFFFF).latheAt(0.05, 1.36, -0.28, 9, 0.098, 0, 0.103, 0.03, 0.098, 0.05);
			k.mat(CommonTiles.IRON).bar(0.05, 1.48, -0.28, 0.05, 4, -0.28, 0.006, 0.006, 3);
		} else {
			k.mat(CommonTiles.IRON).bar(0.05, 0, -0.28, 0.05, part == 2 ? 3.6 : 4, -0.28, 0.006, 0.006, 3);
		}

		k.glass(OutpostsTiles.TANK_GLASS, 0xD8F0EA, 90).scale(1.4).latheAt(0.05, 0, -0.28, 12, 0.145, 0, 0.145, part == 2 ? 3.4 : 4).lit();

		if (part == 2) {
			k.mat(HarbourTiles.BRONZE).hoop(0.05, 3.62, -0.24, 0.17, 0.03, 14, 5, 2).ball(0.05, 3.62, -0.24, 0.04, 7, 4);
		}
	}

	/** An enamel lamp from the ceiling (the origin: the cell under it). */
	private static void lamp(Kit k, boolean on) {
		k.mat(CommonTiles.IRON).bar(0, 0.62, 0, 0, 1.0, 0, 0.02, 0.02, 5);
		k.mat(HomeTiles.ENAMEL, GREEN).both(true).lathe(14, 0.34, 0.38, 0.3, 0.44, 0.12, 0.54, 0.06, 0.66, 0, 0.66).both(false);
		k.mat(HarbourTiles.BRONZE).bar(0, 0.66, 0, 0, 0.45, 0, 0.035, 0.035, 6);

		if (on) {
			k.mat(CommonTiles.LAMP_WARM).bright().ball(0, 0.40, 0, 0.09, 9, 6).lit();
			k.holo(CommonTiles.GLOW_SPOT, 0xFFD9A0, 70).both(true).quad(Kit.p(-0.6, 0.36, -0.6), Kit.p(-0.6, 0.36, 0.6), Kit.p(0.6, 0.36, 0.6), Kit.p(0.6, 0.36, -0.6), 0, 0, 1, 1).both(false).lit();
		} else {
			k.mat(CommonTiles.LAMP_DEAD).ball(0, 0.40, 0, 0.09, 9, 6);
		}
	}

	/** A small lamp that never went out: 0 sea green, 1 amber (wall; back at z -0.5). */
	private static void spark(Kit k) {
		int tone = k.kind(2) == 0 ? TEAL : AMBER;
		k.mat(CommonTiles.IRON).bev(-0.09, 0, -0.5, 0.09, 0.24, -0.42, 0.02).hoop(0, 0.12, -0.36, 0.075, 0.01, 8, 3, 2);
		k.mat(CommonTiles.PAINT, tone).bright().ball(0, 0.12, -0.41, 0.055, 0.075, 0.055, 8, 5, -90, 90).lit();
		k.holo(CommonTiles.GLOW_SPOT, tone & 0xFFFFFF, 110).quad(Kit.p(-0.42, 0.54, -0.39), Kit.p(-0.42, -0.3, -0.39), Kit.p(0.42, -0.3, -0.39), Kit.p(0.42, 0.54, -0.39), 0, 0, 1, 1).lit();
	}

	/** Paper that fell: 0 a loop of tide paper, 1 sheets, 2 a basket of rolls. */
	private static void paper(Kit k) {
		switch (k.kind(3)) {
			case 0 -> k.mat(OutpostsTiles.TIDE_PAPER).both(true).surface(12, 1, (a, b) -> {
				double t = a * 7.5;
				return Kit.p(Math.cos(t) * (0.3 + 0.05 * t) + 0.05 * t, 0.03 + 0.30 * b * (0.7 + 0.3 * Math.sin(t * 2)), Math.sin(t) * (0.26 + 0.03 * t));
			}, null, 0, 0, 1, 1).both(false);
			case 1 -> {
				for (int i = 0; i < 7; i++) {
					k.mat(i % 2 == 0 ? OutpostsTiles.TIDE_PAPER : HarbourTiles.LEDGER).at(k.r(i, -0.6, 0.6), 0.012 + i * 0.003, k.r(i + 10, -0.5, 0.5), k.r(i + 20, 0, 360)).box(-0.14, 0, -0.1, 0.14, 0.003, 0.1).end();
				}
			}
			default -> {
				k.mat(HomeTiles.WICKER).both(true).lathe(12, 0.2, 0, 0.26, 0.42).both(false).disc(0, 0.02, 0, 0.2, 12, true);

				for (int i = 0; i < 8; i++) {
					double a = i * 2.4;
					k.mat(OutpostsTiles.TIDE_PAPER).bar(Math.cos(a) * 0.08, 0.05, Math.sin(a) * 0.08, Math.cos(a) * 0.2, k.r(i, 0.6, 0.85), Math.sin(a) * 0.2, 0.04, 0.04, 8);
				}
			}
		}
	}

	// --- The cellar --------------------------------------------------------------------------------------------

	/** The old sea's window: 6 wide, 3 high, iron ribs and thick glass (its back at z -0.5: the water). */
	private static void glass(Kit k) {
		k.mat(CommonTiles.RUST, 0xFFB8B0A0).bev(-3.1, -0.02, -0.5, 3.1, 0.16, -0.28, 0.03).bev(-3.1, 2.84, -0.5, 3.1, 3.02, -0.28, 0.03);

		for (int i = 0; i <= 3; i++) {
			double x = -3.0 + i * 2.0;
			k.bev(x - 0.09, 0.1, -0.5, x + 0.09, 2.9, -0.28, 0.03);

			for (int j = 0; j < 8; j++) {
				k.mat(CommonTiles.IRON).ball(x, 0.25 + j * 0.36, -0.28, 0.035, 5, 3).mat(CommonTiles.RUST, 0xFFB8B0A0);
			}
		}

		for (int i = 0; i < 3; i++) {
			double x = -2.91 + i * 2.0;
			k.glass(OutpostsTiles.TANK_GLASS, 0xDCF4EE, 120).quad(Kit.p(x, 2.86, -0.42), Kit.p(x, 0.14, -0.42), Kit.p(x + 1.82, 0.14, -0.42), Kit.p(x + 1.82, 2.86, -0.42), 0, 0, 1, 1).lit();
		}

		k.holo(CommonTiles.GLOW_SPOT, 0x6FE0D0, 26).quad(Kit.p(-3.4, 3.6, -0.2), Kit.p(-3.4, -0.6, -0.2), Kit.p(3.4, -0.6, -0.2), Kit.p(3.4, 3.6, -0.2), 0, 0, 1, 1).lit();
	}

	/** Living kelp, 3 to 6 high: the last of its forest; some of its floats shine. */
	private static void kelp(Kit k) {
		int stems = 2 + k.kind(3);

		for (int i = 0; i < stems; i++) {
			double h = k.r(i, 3.2, 6.4);
			double x = k.r(i + 10, -0.5, 0.5);
			double z = k.r(i + 20, -0.5, 0.5);
			double sway = k.r(i + 30, 0.2, 0.5);
			double turn = k.r(i + 40, 0, 6.28);
			int n = 9;
			double[] p = new double[(n + 1) * 3];

			for (int j = 0; j <= n; j++) {
				double t = j / (double) n;
				p[j * 3] = x + Math.cos(turn) * sway * Math.sin(t * 3.4);
				p[j * 3 + 1] = h * t;
				p[j * 3 + 2] = z + Math.sin(turn) * sway * Math.sin(t * 3.4);
			}

			k.mat(CommonTiles.CANVAS, 0xFF44562A).bright().tube(0.035, 5, false, p).lit();

			for (int j = 1; j <= n; j++) {
				double a = j * 2.4 + i;
				double bx = p[j * 3];
				double by = p[j * 3 + 1];
				double bz = p[j * 3 + 2];
				double l = 1.05 - 0.05 * j;
				k.mat(CommonTiles.CANVAS, Kit.shade(k.r(j + i * 9 + 60) < 0.35 ? 0xFFB8A848 : k.r(j + i * 9 + 90) < 0.5 ? 0xFF7FA058 : 0xFF4E9070, 0.45 + 0.35 * j / n)).bright().both(true);
				k.surface(4, 1, (s, t) -> {
					double w = (0.10 + 0.05 * Math.sin(s * 9)) * Math.sin(Math.PI * (0.12 + 0.88 * s));
					return Kit.p(bx + Math.cos(a) * s * l - Math.sin(a) * (t - 0.5) * 2 * w, by + 0.34 * Math.sin(s * 2.6) - 0.2 * s, bz + Math.sin(a) * s * l + Math.cos(a) * (t - 0.5) * 2 * w);
				}).both(false).lit();

				if (j % 3 == 1) {
					k.mat(CommonTiles.PAINT, 0xFFB8F0C0).bright().ball(bx + Math.cos(a) * 0.1, by, bz + Math.sin(a) * 0.1, 0.06, 7, 4).lit();
				}
			}
		}
	}

	/** Corals on a stone: rose, ochre, sea green. */
	private static void coral(Kit k) {
		k.mat(CommonTiles.ROCK).rock(0, 0, 0, 0.8, 0.4, 0.7, k.v, true);
		int[] tones = {0xFFE88A90, 0xFFE8B060, 0xFF70C8B8, 0xFFC890D8};

		for (int i = 0; i < 6; i++) {
			double a = i * 1.1;
			double x = Math.cos(a) * 0.45;
			double z = Math.sin(a) * 0.4;
			int c = tones[(i + k.kind(4)) % 4];
			k.mat(CommonTiles.SHELL, Kit.shade(c, 0.85)).bright();

			if (i % 3 == 0) {
				k.ball(x, 0.35, z, 0.24, 0.2, 0.24, 9, 5, -30, 90);
			} else if (i % 3 == 1) {
				for (int j = 0; j < 5; j++) {
					double b = j * 1.26;
					k.bar(x, 0.2, z, x + Math.cos(b) * 0.22, 0.65 + 0.1 * (j % 3), z + Math.sin(b) * 0.22, 0.05, 0.025, 5);
				}
			} else {
				k.both(true).surface(5, 4, (s, t) -> Kit.p(x + (s - 0.5) * 0.8 * (1.2 - t), 0.95 - 0.8 * t, z + 0.06 * Math.sin(s * 9)));
				k.both(false);
			}

			k.lit();
		}
	}

	/** What lives in the old water: v % 4: 0 three jellies, 1 a shoal of small fish, 2 light on the far wall (10 x 6, faces +z), 3 one old big fish. */
	private static void life(Kit k) {
		if (k.v == 40) {
			// The youngest of them, smaller than a thumb; it moves about by itself.
			k.mat(CommonTiles.PAINT, 0xFFD8FFF4).bright().both(true).latheAt(0, 0, 0, 10, 0.045, 0, 0.042, 0.02, 0.026, 0.036, 0, 0.044).both(false).lit();

			for (int j = 0; j < 5; j++) {
				double a = j * Math.PI * 0.4;
				k.mat(CommonTiles.PAINT, 0xFFA8E8DC).bright().tube(0.004, 3, false, Math.cos(a) * 0.03, 0, Math.sin(a) * 0.03, Math.cos(a) * 0.024, -0.06, Math.sin(a) * 0.024, Math.cos(a) * 0.034, -0.12, Math.sin(a) * 0.03).lit();
			}

			k.holo(CommonTiles.GLOW_SPOT, 0xA8FFF0, 150).both(true).quad(Kit.p(-0.3, 0.3, 0), Kit.p(-0.3, -0.3, 0), Kit.p(0.3, -0.3, 0), Kit.p(0.3, 0.3, 0), 0, 0, 1, 1)
					.quad(Kit.p(0, 0.3, -0.3), Kit.p(0, -0.3, -0.3), Kit.p(0, -0.3, 0.3), Kit.p(0, 0.3, 0.3), 0, 0, 1, 1).both(false).lit();
			return;
		}

		switch (k.kind(4)) {
			case 0 -> {
				for (int i = 0; i < 3; i++) {
					double x = (i - 1) * 1.3 + k.r(i, -0.3, 0.3);
					double y = k.r(i + 5, 0.6, 2.2);
					double z = k.r(i + 9, -0.7, 0.7);
					double r = k.r(i + 13, 0.16, 0.3);
					int c = i == 1 ? 0xFFC8D8 : 0xA8F4E8;
					k.mat(CommonTiles.PAINT, Kit.shade(0xFF000000 | c, 0.8)).bright().both(true).latheAt(x, y, z, 12, r, 0, r * 0.95, r * 0.35, r * 0.6, r * 0.75, 0, r * 0.9).both(false).lit();

					for (int j = 0; j < 6; j++) {
						double a = j * Math.PI / 3;
						k.mat(CommonTiles.PAINT, Kit.shade(0xFF000000 | c, 0.6)).bright().tube(0.012, 3, false, x + Math.cos(a) * r * 0.7, y, z + Math.sin(a) * r * 0.7, x + Math.cos(a) * r * 0.5 + 0.05, y - r * 1.6, z + Math.sin(a) * r * 0.5, x + Math.cos(a) * r * 0.7 - 0.04,
								y - r * 3.2, z + Math.sin(a) * r * 0.6).lit();
					}

					k.holo(CommonTiles.GLOW_SPOT, c, 60).both(true).quad(Kit.p(x - r * 3, y + r * 3, z), Kit.p(x - r * 3, y - r * 3, z), Kit.p(x + r * 3, y - r * 3, z), Kit.p(x + r * 3, y + r * 3, z), 0, 0, 1, 1).both(false).lit();
				}
			}
			case 1 -> {
				for (int i = 0; i < 13; i++) {
					double x = k.r(i, -1.5, 1.5);
					double y = 1.2 + k.r(i + 20, -0.6, 0.6);
					double z = k.r(i + 40, -0.6, 0.6);
					k.at(x, y, z, k.r(i + 60, -14, 14), k.r(i + 80, -8, 8), 0);
					fish(k, 0.13 + 0.05 * k.r(i + 90), i % 4 == 0 ? 0xFFF0B060 : 0xFFB8D8E0);
					k.end();
				}
			}
			case 2 -> {
				k.holo(OutpostsTiles.CAUSTIC, 0x7FE8DC, 80);

				for (int i = 0; i < 5; i++) {
					for (int j = 0; j < 3; j++) {
						double x = -5 + i * 2;
						double y = j * 2;
						int f = (i + j) & 1;
						k.quad(Kit.p(x, y + 2, 0), Kit.p(x, y, 0), Kit.p(x + 2, y, 0), Kit.p(x + 2, y + 2, 0), f, j & 1, 1 - f, 1 - (j & 1));
					}
				}

				k.lit();
				k.holo(CommonTiles.GLOW_SPOT, 0x58D8D0, 110).quad(Kit.p(-6, 7.5, 0.05), Kit.p(-6, -1, 0.05), Kit.p(6, -1, 0.05), Kit.p(6, 7.5, 0.05), 0, 0, 1, 1).lit();
			}
			default -> {
				k.at(0, 1.4, 0, 6, -4, 0);
				fish(k, 0.75, 0xFFC8B8A0);
				k.end();
			}
		}
	}

	/** A fish as long as {@code l}, its head to +x, seen against the light. */
	private static void fish(Kit k, double l, int tone) {
		k.mat(CommonTiles.LEATHER, Kit.shade(tone, 0.75)).bright().ball(0, 0, 0, l * 0.5, l * 0.2, l * 0.11, 10, 6, -90, 90);
		k.mat(CommonTiles.LEATHER, Kit.shade(tone, 0.6)).both(true);
		k.quad(Kit.p(-l * 0.72, l * 0.2, 0), Kit.p(-l * 0.66, -l * 0.18, 0), Kit.p(-l * 0.42, -l * 0.03, 0), Kit.p(-l * 0.42, l * 0.03, 0), 0, 0, 1, 1);
		k.quad(Kit.p(-l * 0.16, l * 0.3, 0), Kit.p(-l * 0.2, l * 0.16, 0), Kit.p(l * 0.16, l * 0.17, 0), Kit.p(l * 0.04, l * 0.24, 0), 0, 0, 1, 1).both(false);
		k.mat(CommonTiles.PAINT, 0xFFF8F0D0).ball(l * 0.33, l * 0.05, 0, l * 0.035, l * 0.035, l * 0.115, 6, 4, -90, 90).mat(CommonTiles.PAINT, 0xFF101418).ball(l * 0.335, l * 0.05, 0, l * 0.02, l * 0.02, l * 0.12, 6, 4, -90, 90).lit();
	}

	/** The door to the cellar: rusted shut round its wheel; faces +z, 1 wide, 2 high (back at z -0.5). */
	private static void bulkhead(Kit k) {
		k.mat(CommonTiles.RUST, 0xFFC89080).bev(-0.5, 0, -0.5, 0.5, 2.0, -0.40, 0.03);
		k.mat(CommonTiles.PAINT, 0xFF8E3A30).bev(-0.4, 0.1, -0.42, 0.4, 1.9, -0.34, 0.05);
		k.mat(CommonTiles.IRON).hoop(0, 1.05, -0.2, 0.26, 0.032, 14, 5, 2).bar(0, 1.05, -0.36, 0, 1.05, -0.18, 0.05, 0.05, 7);

		for (int i = 0; i < 4; i++) {
			double a = i * Math.PI / 2 + 0.3;
			k.bar(0, 1.05, -0.2, Math.cos(a) * 0.26, 1.05 + Math.sin(a) * 0.26, -0.2, 0.018, 0.018, 4).box(i % 2 == 0 ? -0.48 : 0.34, 0.2 + i / 2 * 1.4, -0.38, i % 2 == 0 ? -0.34 : 0.48, 0.32 + i / 2 * 1.4, -0.28);
		}

		// A wet line under it, salt that came through.
		k.mat(CommonTiles.GRAIN).heap(-0.2, 0, -0.3, 0.3, 0.12, 0.16, 3, 0.6);
		k.mat(OutpostsTiles.NINE_DOTS).onSouth(-0.12, 1.46, 0.12, 1.7, -0.335, 0, 0, 1, 1);
	}

	/** A bronze horn on a wall: through it the machine speaks in every room. */
	private static void horn(Kit k) {
		k.mat(CommonTiles.IRON).bev(-0.1, -0.1, -0.5, 0.1, 0.1, -0.44, 0.02);
		k.at(0, 0, -0.46, 0, 8, 0).mat(HarbourTiles.BRONZE).both(true).b.rotateX(90.0F);
		k.lathe(14, 0.03, 0, 0.05, 0.12, 0.11, 0.26, 0.24, 0.36, 0.26, 0.37).both(false).end();
		k.mat(CommonTiles.PAINT, 0xFF3E4A48).tube(0.012, 4, false, 0, 0.1, -0.48, 0.02, 0.5, -0.49, 0, 1.0, -0.49);
	}
}
