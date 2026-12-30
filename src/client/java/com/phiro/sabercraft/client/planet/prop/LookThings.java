package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: traces and signs that are told about when one looks closely, so that they are there to be seen (see {@code FoundProps}). */
final class LookThings {
	private static final int DARK = 0xFF20160E;

	private LookThings() {
	}

	static void init() {
		PropModels.add("look_shine", Kit.of(LookThings::shine));
		PropModels.add("look_bird", Kit.of(LookThings::bird));
		PropModels.add("look_sign", Kit.of(LookThings::sign));
		PropModels.add("look_words", Kit.of(LookThings::words));
		PropModels.add("look_chisel", Kit.of(LookThings::chisel));
		PropModels.add("look_cards", Kit.of(LookThings::cards));
		PropModels.add("look_card", Kit.of(k -> card(k, 0.0, 0.0, 0.0, 3)));
		PropModels.add("look_mat", Kit.of(LookThings::mat));
		PropModels.add("look_rota", Kit.of(LookThings::rota));
	}

	/** Where many small hands have held on: the paint of an iron post is gone, the metal shines (faces +z, its plane at the origin). */
	private static void shine(Kit k) {
		k.mat(CommonTiles.STEEL, 0xFFB4B0A4).box(-0.1, -0.15, -0.05, 0.1, 0.15, 0.0).box(-0.14, -0.1, -0.05, 0.14, 0.1, 0.0);
		k.mat(CommonTiles.STEEL, 0xFFFFFCF0).box(-0.07, -0.12, -0.05, 0.07, 0.12, 0.004).box(-0.1, -0.07, -0.05, 0.1, 0.07, 0.004);
	}

	/** A small bird, cut into a post with a knife: its beak shows to the right of whoever looks at it (faces +z). */
	private static void bird(Kit k) {
		k.mat(CommonTiles.PAINT, 0xFFD8BC8C).box(-0.1, -0.085, 0, 0.1, 0.09, 0.003);
		k.mat(CommonTiles.PAINT, DARK);
		// Beak, head, back, tail; belly; the wing; two legs.
		double[][] lines = {{0.088, 0.03, 0.058, 0.044}, {0.058, 0.044, 0.036, 0.056}, {0.036, 0.056, 0.012, 0.036}, {0.012, 0.036, -0.05, 0.012}, {-0.05, 0.012, -0.09, 0.022}, {-0.09, 0.022, -0.056, -0.012},
				{-0.056, -0.012, -0.014, -0.036}, {-0.014, -0.036, 0.03, -0.022}, {0.03, -0.022, 0.05, 0.016}, {0.05, 0.016, 0.088, 0.03}, {0.012, 0.018, -0.03, -0.012}, {-0.03, -0.012, 0.012, -0.012},
				{0.004, -0.032, 0.01, -0.072}, {-0.014, -0.036, -0.012, -0.072}};

		for (double[] l : lines) {
			k.beam(l[0], l[1], 0.004, l[2], l[3], 0.004, 0.008, 0.004);
		}

		k.box(0.034, 0.036, 0.003, 0.042, 0.044, 0.006);
	}

	/** A small board on two cords, painted by hand: some words, and a fish under them that is not to be turned over (faces +z, hangs from the origin). */
	private static void sign(Kit k) {
		k.mat(CommonTiles.ROPE).bar(-0.2, -0.2, 0.0, -0.2, 0.0, 0.0, 0.008, 0.008, 4).bar(0.2, -0.2, 0.0, 0.2, 0.0, 0.0, 0.008, 0.008, 4);
		k.mat(CommonTiles.BOARD_BROWN, 0xFFC8A878).bev(-0.28, -0.52, -0.015, 0.28, -0.19, 0.015, 0.008);
		int paint = 0xFFF4ECD8;
		k.mat(CommonTiles.SCRIPT, paint).onSouth(-0.24, -0.36, 0.24, -0.21, 0.018, 0, 0, 1, 0.4);
		k.mat(CommonTiles.PAINT, paint);
		double[][] fish = {{-0.12, -0.43, -0.04, -0.39}, {-0.04, -0.39, 0.06, -0.42}, {0.06, -0.42, 0.12, -0.385}, {0.12, -0.385, 0.12, -0.475}, {0.12, -0.475, 0.06, -0.44}, {0.06, -0.44, -0.04, -0.47}, {-0.04, -0.47, -0.12, -0.43}};

		for (double[] l : fish) {
			k.beam(l[0], l[1], 0.018, l[2], l[3], 0.018, 0.012, 0.004);
		}
	}

	/** Two short rows cut into a table top, by two different hands (lies flat, read from +z). */
	private static void words(Kit k) {
		k.at(0, 0, 0, 0, -90, 0);
		k.mat(CommonTiles.SCRIPT, DARK).onSouth(-0.2, 0.01, 0.2, 0.1, 0.002, 0, 0, 1, 0.3);
		k.at(0.03, -0.06, 0, 0, 0, -7).mat(CommonTiles.SCRIPT, 0xFF50341C).onSouth(-0.06, -0.03, 0.06, 0.03, 0.002, 0.3, 0.35, 0.6, 0.62).end();
		k.end();
	}

	/** A chisel and a mallet as they were laid down, chips of stone round them. */
	private static void chisel(Kit k) {
		k.mat(CommonTiles.STEEL).bar(-0.02, 0.03, -0.2, 0.05, 0.03, 0.12, 0.022, 0.022, 6).box(0.02, 0.02, 0.11, 0.09, 0.04, 0.17);
		k.mat(CommonTiles.WOOD_BROWN).bar(0.28, 0.06, -0.22, 0.2, 0.05, 0.16, 0.02, 0.022, 6);
		k.at(0.28, 0.075, -0.22, 12, 0, 0).mat(CommonTiles.WOOD_GREY).bev(-0.14, -0.07, -0.08, 0.14, 0.07, 0.08, 0.02, Kit.ALL).end();
		k.mat(CommonTiles.ROCK, 0xFFF0E8CC);

		for (int i = 0; i < 9; i++) {
			double x = k.r(i, -0.45, 0.45);
			double z = k.r(i + 20, -0.4, 0.35);
			double r = k.r(i + 40, 0.02, 0.05);
			k.box(x - r, 0, z - r * 0.8, x + r, r * 0.9, z + r * 0.8);
		}
	}

	/** Seven columns of cards laid out on a table, and the pile that is left (lies flat, read from +z). */
	private static void cards(Kit k) {
		for (int row = 0; row < 7; row++) {
			for (int i = 0; i <= row; i++) {
				card(k, -0.36 + row * 0.12, -0.12 + i * 0.045, 0.001 + i * 0.002, i == row ? 1 + row % 3 : 0);
			}
		}

		for (int i = 0; i < 4; i++) {
			card(k, 0.3 + i * 0.004, -0.27, 0.001 + i * 0.004, 0);
		}

		card(k, -0.36, -0.27, 0.001, 2);
	}

	/** One of them: its back (0), or one of three pictures. */
	private static void card(Kit k, double x, double z, double y, int face) {
		k.mat(CommonTiles.PAINT, face == 0 ? 0xFF3C6CA8 : 0xFFFCF6E4).box(x - 0.045, y, z - 0.065, x + 0.045, y + 0.003, z + 0.065);

		if (face == 0) {
			k.mat(CommonTiles.PAINT, 0xFFE8E0C8).box(x - 0.03, y + 0.003, z - 0.05, x + 0.03, y + 0.004, z + 0.05);
		} else {
			k.mat(CommonTiles.PAINT, face == 1 ? 0xFFB83830 : face == 2 ? 0xFF282830 : 0xFFD8A030).box(x - 0.014, y + 0.003, z - 0.022, x + 0.014, y + 0.004, z + 0.022).box(x - 0.036, y + 0.003, z - 0.055, x - 0.022, y + 0.004, z - 0.036)
					.box(x + 0.022, y + 0.003, z + 0.036, x + 0.036, y + 0.004, z + 0.055);
		}
	}

	/** A doormat of rope with three words on it (read from +z). */
	private static void mat(Kit k) {
		k.mat(CommonTiles.ROPE, 0xFFC8A878).bev(-0.48, 0, -0.28, 0.48, 0.03, 0.28, 0.01);
		k.at(0, 0.031, 0, 0, -90, 0).mat(CommonTiles.SCRIPT, DARK).onSouth(-0.38, -0.09, 0.38, 0.11, 0.002, 0, 0, 1, 0.3).end();
	}

	/** A sheet on a wall, three columns ruled on it, the same short name in every field (faces +z). */
	private static void rota(Kit k) {
		k.mat(CommonTiles.PAINT, 0xFFF4EEDC).box(-0.3, -0.22, 0, 0.3, 0.22, 0.004);
		k.mat(CommonTiles.PAINT, 0xFF6A6458);

		for (int i = 1; i < 3; i++) {
			k.box(-0.303 + i * 0.2, -0.2, 0.004, -0.297 + i * 0.2, 0.2, 0.006);
		}

		for (int row = 0; row < 6; row++) {
			k.mat(CommonTiles.PAINT, 0xFF6A6458).box(-0.28, 0.137 - row * 0.066, 0.004, 0.28, 0.14 - row * 0.066, 0.006);

			for (int i = 0; i < 3; i++) {
				k.mat(CommonTiles.SCRIPT, row == 0 ? Kit.RED : DARK).onSouth(-0.28 + i * 0.2, 0.146 - row * 0.066, -0.14 + i * 0.2, 0.19 - row * 0.066, 0.007, 0, 0, 0.3, 0.12);
			}
		}

		k.mat(CommonTiles.PAINT, Kit.RED).box(-0.01, 0.19, 0.004, 0.01, 0.21, 0.02);
	}
}
