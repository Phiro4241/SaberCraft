package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: how the small things look that a story speaks of (see {@code FoundProps}). */
final class FoundThings {
	/** Where the pips of a die are, for one to six (in quarters of its side). */
	private static final int[][][] PIPS = {{}, {{0, 0}}, {{-1, -1}, {1, 1}}, {{-1, -1}, {0, 0}, {1, 1}}, {{-1, -1}, {1, -1}, {-1, 1}, {1, 1}}, {{-1, -1}, {1, -1}, {0, 0}, {-1, 1}, {1, 1}},
			{{-1, -1}, {1, -1}, {-1, 0}, {1, 0}, {-1, 1}, {1, 1}}};

	private FoundThings() {
	}

	static void init() {
		PropModels.add("found_blanket", Kit.of(FoundThings::blanket));
		PropModels.add("found_marks", Kit.of(FoundThings::marks));
		PropModels.add("found_tin", Kit.of(FoundThings::tin));
		PropModels.add("found_die", Kit.of(FoundThings::die));
		PropModels.add("found_gifts", Kit.of(FoundThings::gifts));
		PropModels.add("found_paw", Kit.of(FoundThings::paw));
		PropModels.add("found_stew", Kit.of(FoundThings::stew));
		PropModels.add("found_ledger", Kit.of(FoundThings::ledger));
		PropModels.add("found_lists", Kit.of(FoundThings::lists));
		PropModels.add("found_box", Kit.of(FoundThings::box));
		PropModels.add("found_keypad", Kit.of(FoundThings::keypad));
		PropModels.add("found_slate", Kit.of(FoundThings::slate));
		PropModels.add("found_kettle", Kit.of(FoundThings::kettle));
		PropModels.add("found_chart", Kit.of(FoundThings::chart));
		PropModels.add("found_drawing", Kit.of(FoundThings::drawing));
		PropModels.add("found_strokes", Kit.of(FoundThings::strokes));
		PropModels.add("found_notch", Kit.of(FoundThings::notch));
		PropModels.add("found_words", Kit.of(FoundThings::words));
		PropModels.add("found_shavings", Kit.of(FoundThings::shavings));
		PropModels.add("found_tapes", Kit.of(FoundThings::tapes));
		PropModels.add("found_photo", Kit.of(FoundThings::photo));
		PropModels.add("found_letter", Kit.of(FoundThings::letter));
		PropModels.add("fort_grille", Kit.of(k -> grille(k, 0.24)));
		PropModels.add("fort_grille_shut", Kit.of(k -> grille(k, 1.96)));
	}

	/** A thick woollen blanket, folded four times, its fringe along one side. */
	private static void blanket(Kit k) {
		int wool = 0xFFB85C48;

		for (int i = 0; i < 4; i++) {
			double in = i % 2 * 0.012;
			k.mat(HomeTiles.KNIT, Kit.shade(wool, 0.8 + i * 0.07)).bev(-0.24 + in, i * 0.036, -0.17 + in, 0.24 - in, 0.038 + i * 0.036, 0.17, 0.014);
		}

		k.mat(HomeTiles.KNIT, 0xFFE8D8B0).box(-0.243, 0.004, 0.02, -0.15, 0.1475, 0.06, Kit.ALL, 1).box(0.15, 0.004, 0.02, 0.243, 0.1475, 0.06, Kit.ALL, 1)
				.box(-0.15, 0.144, 0.02, 0.15, 0.1475, 0.06, Kit.ALL, 1);

		for (int i = 0; i < 15; i++) {
			double x = -0.21 + i * 0.03;
			k.bar(x, 0.128, -0.165, x + 0.004 * (i % 3 - 1), 0.085, -0.185, 0.005, 0.003, 4);
		}
	}

	/** Nine lines scratched into the paint, the last one quite fresh: bare metal and a few flakes. */
	private static void marks(Kit k) {
		for (int i = 0; i < 9; i++) {
			boolean fresh = i == 8;
			double x = -0.26 + i * 0.062 + k.r(i, -0.006, 0.006);
			double lean = k.r(i + 20, -0.018, 0.018);
			double top = 0.13 + k.r(i + 40, -0.015, 0.015);
			// (The dark groove, and the bare metal along its edge.)
			k.mat(CommonTiles.PAINT, 0xFF2C2A28).beam(x - lean, -top, 0.002, x + lean, top, 0.002, 0.024, 0.004);
			k.mat(CommonTiles.STEEL, fresh ? 0xFFFFFFFF : 0xFFB0ACA4).beam(x - lean + 0.012, -top, 0.003, x + lean + 0.012, top, 0.003, fresh ? 0.012 : 0.007, 0.005);
		}
	}

	/** A medical case, and behind it, not quite hidden, somebody's coffee tin with words on its label. */
	private static void tin(Kit k) {
		k.mat(CommonTiles.PAINT, 0xFFE8ECE8).bev(-0.24, 0, -0.02, 0.2, 0.24, 0.2, 0.025);
		k.mat(CommonTiles.PAINT, 0xFF3C8C70).box(-0.06, 0.07, 0.2, 0.02, 0.17, 0.204).box(-0.07, 0.1, 0.2, 0.03, 0.14, 0.205);
		k.mat(CommonTiles.STEEL).bar(-0.1, 0.24, 0.09, -0.1, 0.285, 0.09, 0.012, 0.012, 5).bar(0.06, 0.24, 0.09, 0.06, 0.285, 0.09, 0.012, 0.012, 5).bar(-0.1, 0.285, 0.09, 0.06, 0.285, 0.09, 0.014, 0.014, 6);
		k.at(0.13, 0, -0.17, 20);
		k.mat(CommonTiles.PAINT, 0xFF9C4A34).lathe(14, 0.1, 0, 0.1, 0.27);
		k.mat(CommonTiles.STEEL).latheAt(0, 0.27, 0, 14, 0.104, 0, 0.104, 0.03, 0.0, 0.034);
		k.mat(CommonTiles.PAINT, 0xFFF4E8C8).latheAt(0, 0.07, 0, 14, 0.102, 0, 0.102, 0.14);
		k.mat(CommonTiles.SCRIPT, 0xFF30343C).onSouth(-0.06, 0.085, 0.06, 0.195, 0.104, 0, 0, 1, 1).end();
	}

	/** A leather cup laid on its side, and the die that rolled out of it. */
	private static void die(Kit k) {
		k.at(-0.13, 0.052, 0.03, 35, 0, 90);
		k.mat(CommonTiles.LEATHER, 0xFF8C5C3C).lathe(12, 0.0, 0, 0.044, 0, 0.052, 0.12, 0.046, 0.12, 0.038, 0.012, 0, 0.012);
		k.end();
		double r = 0.034;
		k.at(0.07, r, 0, 24);
		k.mat(CommonTiles.PAINT, 0xFFF6F0E0).bev(-r, -r, -r, r, r, r, 0.006);
		k.mat(CommonTiles.PAINT, 0xFF20242C);
		int top = Math.clamp(k.v, 1, 6);
		// (Two sides together make seven, as on every die.)
		int front = top == 1 || top == 6 ? 2 : top == 2 || top == 5 ? 3 : 1;
		int side = front == 2 ? 3 : front == 3 ? 1 : 2;

		for (int[] p : PIPS[top]) {
			k.box(p[0] * 0.016 - 0.005, r, p[1] * 0.016 - 0.005, p[0] * 0.016 + 0.005, r + 0.0015, p[1] * 0.016 + 0.005);
		}

		for (int[] p : PIPS[front]) {
			k.box(p[0] * 0.016 - 0.005, p[1] * 0.016 - 0.005, r, p[0] * 0.016 + 0.005, p[1] * 0.016 + 0.005, r + 0.0015);
		}

		for (int[] p : PIPS[7 - front]) {
			k.box(p[0] * 0.016 - 0.005, p[1] * 0.016 - 0.005, -r - 0.0015, p[0] * 0.016 + 0.005, p[1] * 0.016 + 0.005, -r);
		}

		for (int[] p : PIPS[side]) {
			k.box(r, p[0] * 0.016 - 0.005, p[1] * 0.016 - 0.005, r + 0.0015, p[0] * 0.016 + 0.005, p[1] * 0.016 + 0.005);
		}

		for (int[] p : PIPS[7 - side]) {
			k.box(-r - 0.0015, p[0] * 0.016 - 0.005, p[1] * 0.016 - 0.005, -r, p[0] * 0.016 + 0.005, p[1] * 0.016 + 0.005);
		}

		k.end();
	}

	/** A shallow basket with six apples, a can of lamp oil beside it, a pair of knitted gloves over the rim. */
	private static void gifts(Kit k) {
		HomeKitchen.basketBody(k, 0.26, 0.2, 0.17);

		for (int i = 0; i < 6; i++) {
			double a = i * Math.PI * 2 / 5;
			double d = i == 5 ? 0 : 0.115;
			k.mat(HomeTiles.FRUIT, i % 3 == 1 ? 0xFFE0A048 : 0xFFD84838).ball(Math.cos(a) * d, i == 5 ? 0.2 : 0.15, Math.sin(a) * d * 0.8, 0.055, 0.05, 0.055, 8, 5, -90, 90);
			k.mat(CommonTiles.WOOD_BROWN).bar(Math.cos(a) * d, i == 5 ? 0.245 : 0.195, Math.sin(a) * d * 0.8, Math.cos(a) * d + 0.008, i == 5 ? 0.275 : 0.225, Math.sin(a) * d * 0.8, 0.005, 0.004, 4);
		}

		// The can, with its spout and handle.
		k.at(0.4, 0, 0.02, -25);
		k.mat(CommonTiles.PAINT, 0xFFD8A038).lathe(12, 0.095, 0, 0.095, 0.2, 0.03, 0.27, 0.03, 0.3, 0, 0.3);
		k.mat(CommonTiles.STEEL).bar(0.06, 0.2, 0, 0.17, 0.33, 0, 0.018, 0.01, 6).hoop(-0.105, 0.13, 0, 0.06, 0.01, 10, 4, 2);
		k.mat(CommonTiles.PAINT, 0xFFF4E8C8).latheAt(0, 0.05, 0, 12, 0.097, 0, 0.097, 0.09).end();

		// The gloves, one over the other.
		for (int g = 0; g < 2; g++) {
			k.at(-0.33 - g * 0.03, 0.012 + g * 0.024, 0.16 - g * 0.05, 30 + g * 24);
			k.mat(HomeTiles.KNIT, 0xFF4C8890).bev(-0.05, 0, -0.06, 0.05, 0.024, 0.05, 0.01);
			k.mat(HomeTiles.KNIT, 0xFFE8D8B0).bev(-0.043, -0.001, 0.05, 0.043, 0.026, 0.1, 0.008);
			k.mat(HomeTiles.KNIT, 0xFF4C8890);

			for (int f = 0; f < 4; f++) {
				k.bar(-0.037 + f * 0.025, 0.012, -0.05, -0.04 + f * 0.027, 0.012, f == 0 || f == 3 ? -0.105 : -0.125, 0.012, 0.011, 6);
			}

			k.bar(0.045, 0.012, 0.0, 0.085, 0.012, -0.04, 0.012, 0.011, 6).end();
		}
	}

	/** Fresh salt left on the ground by the fog, the print of a great paw pressed into it. */
	private static void paw(Kit k) {
		k.mat(CommonTiles.SALT_CRUST, 0xFFFFFFFF).both(true);

		for (int i = 0; i < 2; i++) {
			int ring = i;
			k.surface(18, 1, (a, b) -> {
				double t = -Math.PI * 2 * a;
				double r = (ring == 0 ? 0.62 : 0.5) * (1 + 0.09 * Math.sin(t * 3 + 1) + 0.06 * Math.sin(t * 7));
				return ring == 0 ? Kit.p(Math.cos(t) * r * (1 - 0.18 * b), 0.004 + 0.014 * b, Math.sin(t) * r * (1 - 0.18 * b))
						: Kit.p(Math.cos(t) * r * (1 - b), 0.018, Math.sin(t) * r * (1 - b));
			});
		}

		k.mat(CommonTiles.SALT_CRUST, 0xFF8C9094);
		k.at(0, 0.0195, 0.09).surface(12, 1, (a, b) -> Kit.p(Math.cos(-Math.PI * 2 * a) * 0.13 * b, 0, Math.sin(-Math.PI * 2 * a) * (Math.sin(-Math.PI * 2 * a) > 0 ? 0.09 : 0.12) * b)).end();

		for (int i = 0; i < 4; i++) {
			double x = (i - 1.5) * 0.1;
			double z = -0.1 - (i == 1 || i == 2 ? 0.06 : 0);
			k.at(x, 0.0195, z).surface(10, 1, (a, b) -> Kit.p(Math.cos(-Math.PI * 2 * a) * 0.04 * b, 0, Math.sin(-Math.PI * 2 * a) * 0.058 * b)).end();
			k.at(x * 1.12, 0.0195, z - 0.095).surface(6, 1, (a, b) -> Kit.p(Math.cos(-Math.PI * 2 * a) * 0.011 * b, 0, Math.sin(-Math.PI * 2 * a) * 0.028 * b)).end();
		}

		k.both(false);
	}

	/** A great pot on a chain between three iron bars, soup in it, a ladle, a jar of salt on a box beside it. (The fire is another prop.) */
	private static void stew(Kit k) {
		k.mat(CommonTiles.IRON, 0xFF8C8480);

		for (int i = 0; i < 3; i++) {
			double a = Math.toRadians(90 + i * 120);
			k.bar(Math.cos(a) * 0.62, 0, Math.sin(a) * 0.62, 0, 1.45, 0, 0.022, 0.018, 6);
		}

		k.bar(0, 0.98, 0, 0, 1.45, 0, 0.012, 0.012, 5).hoop(0, 0.98, 0, 0.05, 0.01, 8, 4, 2);
		k.mat(CommonTiles.IRON, 0xFF4C4844).latheAt(0, 0.46, 0, 14, 0.0, 0, 0.17, 0.02, 0.25, 0.12, 0.27, 0.24, 0.24, 0.34, 0.265, 0.36, 0.265, 0.385, 0.235, 0.385, 0.225, 0.3, 0.0, 0.3);
		k.bow(-0.255, 0.83, 0, 0.255, 0.83, 0, 0, 0.17, 0, 0.012, 9, 5);
		k.mat(HomeTiles.SOUP).disc(0, 0.795, 0, 0.225, 14, true);
		k.mat(CommonTiles.WOOD_BROWN).bar(0.08, 0.76, 0.05, 0.3, 1.08, 0.2, 0.016, 0.013, 6);
		// The salt: an open jar, white to the brim, on an upturned box within reach.
		k.at(-0.82, 0, 0.42, 25);
		k.mat(CommonTiles.WOOD_BROWN).bev(-0.17, 0, -0.17, 0.17, 0.42, 0.17, 0.012);
		k.mat(HomeTiles.CROCKERY, 0xFFE8E0D0).latheAt(0, 0.42, 0, 12, 0.07, 0, 0.1, 0.05, 0.1, 0.17, 0.08, 0.2, 0.07, 0.2, 0.07, 0.17);
		k.mat(CommonTiles.SALT_CRUST, 0xFFFFFFFF).ball(0, 0.585, 0, 0.072, 0.045, 0.072, 10, 4, 0, 90).end();
	}

	/** A thick book lying open, written on both sides, a pen across it. */
	private static void ledger(Kit k) {
		k.mat(CommonTiles.LEATHER, 0xFF4C3428).box(-0.23, 0, -0.155, 0.23, 0.012, 0.155);
		k.mat(CommonTiles.CANVAS, 0xFFF4EAD0).bev(-0.215, 0.012, -0.145, -0.006, 0.04, 0.145, 0.008).bev(0.006, 0.012, -0.145, 0.215, 0.048, 0.145, 0.008);
		k.mat(CommonTiles.SCRIPT, 0xFF2C3038).onTop(-0.2, -0.13, -0.02, 0.13, 0.0415, 0, 0, 1, 1).onTop(0.02, -0.13, 0.2, 0.05, 0.0495, 0, 0, 1, 0.7);
		k.mat(CommonTiles.PAINT, 0xFFA83830).box(-0.012, 0.03, -0.15, 0.004, 0.0505, 0.2);
		k.mat(CommonTiles.STEEL).bar(0.05, 0.056, 0.1, 0.19, 0.056, 0.03, 0.006, 0.004, 5);
	}

	/** A letter on heavy paper, folded twice, with a dark seal; beside it the draft of the answer, one line of it crossed out in red. */
	private static void letter(Kit k) {
		k.at(-0.075, 0.0055, 0, 6).mat(CommonTiles.CANVAS, 0xFFF8F2E0).box(-0.11, 0, -0.16, 0.11, 0.004, 0.16);
		k.mat(CommonTiles.CANVAS, 0xFFDCD2B8).box(-0.11, 0.004, -0.055, 0.11, 0.0055, -0.052).box(-0.11, 0.004, 0.052, 0.11, 0.0055, 0.055);
		k.mat(CommonTiles.PAINT, 0xFF20242C).disc(0, 0.006, -0.125, 0.022, 12, true);
		k.mat(CommonTiles.SCRIPT, 0xFF20242C).onTop(-0.09, -0.09, 0.09, 0.08, 0.0058, 0, 0, 1, 0.8);
		k.mat(CommonTiles.PAINT, 0xFF8C1F1C).latheAt(0.05, 0.004, 0.12, 12, 0.03, 0, 0.032, 0.006, 0.02, 0.009, 0.0, 0.008).end();
		k.at(0.09, 0, 0.02, -9).mat(CommonTiles.CANVAS, 0xFFFFFFFF).box(-0.105, 0, -0.15, 0.105, 0.003, 0.15);
		k.mat(CommonTiles.SCRIPT, 0xFF2A4468).onTop(-0.09, -0.13, 0.09, 0.11, 0.0036, 0, 0, 1, 1);
		k.mat(CommonTiles.PAINT, 0xFFC02820).box(-0.045, 0.0036, 0.028, 0.09, 0.0046, 0.034).box(-0.045, 0.0036, 0.044, 0.07, 0.0046, 0.05);
		k.mat(CommonTiles.STEEL).bar(0.02, 0.009, 0.135, 0.14, 0.009, 0.05, 0.005, 0.004, 5).end();
	}

	/** Three bundles of lists, tied up, the uppermost with a stamp on it. */
	private static void lists(Kit k) {
		double y = 0;

		for (int i = 0; i < 3; i++) {
			double high = 0.05 + i % 2 * 0.02;
			k.at(k.r(i, -0.015, 0.015), y, k.r(i + 5, -0.01, 0.01), (i - 1) * 9);
			k.mat(CommonTiles.CANVAS, i == 1 ? 0xFFE4D4AC : 0xFFF4E8CC).box(-0.115, 0, -0.16, 0.115, high, 0.16);
			k.mat(CommonTiles.ROPE, 0xFFC89858).box(-0.118, -0.001, -0.008, 0.118, high + 0.003, 0.008).box(-0.008, -0.001, -0.163, 0.008, high + 0.003, 0.163);

			if (i == 2) {
				k.mat(CommonTiles.SCRIPT, 0xFF30343C).onTop(-0.1, -0.145, 0.1, -0.015, high + 0.001, 0, 0, 1, 0.6);
				k.mat(CommonTiles.PAINT, 0xFFB03028).disc(0.055, high + 0.002, 0.08, 0.034, 10, true);
			}

			k.end();
			y += high;
		}
	}

	/** A flat box of grey board with a name on a white label, its lid not quite shut, pebbles showing under it. */
	private static void box(Kit k) {
		k.mat(CommonTiles.CANVAS, 0xFFA89C88).box(-0.16, 0, -0.11, 0.16, 0.11, 0.11);
		k.mat(CommonTiles.ROCK_SALT, 0xFFB8B4AC);

		for (int i = 0; i < 7; i++) {
			k.ball(-0.12 + i * 0.038, 0.115, 0.075 + k.r(i, -0.012, 0.012), 0.022, 0.016, 0.02, 7, 4, -90, 90);
		}

		k.at(0, 0.115, -0.03, 6, 0, 0).mat(CommonTiles.CANVAS, 0xFF9C907C).box(-0.168, 0, -0.112, 0.168, 0.035, 0.085).end();
		k.mat(CommonTiles.CANVAS, 0xFFFFFFFF).onSouth(-0.09, 0.03, 0.09, 0.09, 0.1115, 0, 0, 1, 1);
		k.mat(CommonTiles.SCRIPT, 0xFF20242C).onSouth(-0.08, 0.035, 0.08, 0.085, 0.1125, 0, 0, 1, 0.25);
	}

	/** Twelve keys in a steel frame on a wall, a strip of light over them. */
	private static void keypad(Kit k) {
		k.mat(CommonTiles.PAINT, 0xFF3C4248).bev(-0.17, -0.27, 0, 0.17, 0.27, 0.05, 0.015);
		k.mat(CommonTiles.PAINT, 0xFF16191C).box(-0.14, 0.13, 0.05, 0.14, 0.235, 0.054);
		k.mat(CommonTiles.PAINT, 0xFFFF5038).bright().box(-0.12, 0.17, 0.054, 0.12, 0.195, 0.057).lit();

		for (int row = 0; row < 4; row++) {
			for (int column = 0; column < 3; column++) {
				double x = (column - 1) * 0.09;
				double y = 0.07 - row * 0.085;
				boolean last = row == 3 && column != 1;
				k.mat(CommonTiles.PAINT, last ? column == 0 ? 0xFFB84038 : 0xFF48A860 : 0xFFD8DCD8).bev(x - 0.034, y - 0.032, 0.05, x + 0.034, y + 0.032, 0.068, 0.006);
			}
		}
	}

	/** A folding grille of steel before a doorway 2 wide, from its left post to the right: pushed together or drawn across and bolted. */
	private static void grille(Kit k, double wide) {
		boolean shut = wide > 1.0;
		int bars = 9;
		double x0 = -0.98;
		double high = 3.1;
		k.mat(CommonTiles.STEEL, 0xFF9CA0A4);
		// The rails it runs in, above and in the ground.
		k.box(-1.0, high, -0.05, 1.0, high + 0.08, 0.05).box(-1.0, 0, -0.03, 1.0, 0.02, 0.03);

		for (int i = 0; i < bars; i++) {
			double x = x0 + wide * i / (bars - 1);
			k.mat(CommonTiles.STEEL, i % 2 == 0 ? 0xFFB4B8BC : 0xFF8C9094).box(x - 0.012, 0.03, -0.018, x + 0.012, high, 0.018);
		}

		if (shut) {
			double step = wide / (bars - 1);

			for (int i = 0; i + 1 < bars; i++) {
				for (int row = 0; row < 6; row++) {
					double y = 0.1 + row * 0.5;
					boolean up = (i + row) % 2 == 0;
					k.mat(CommonTiles.STEEL, 0xFF84888C).bar(x0 + i * step, up ? y : y + 0.46, 0.022, x0 + (i + 1) * step, up ? y + 0.46 : y, 0.022, 0.01, 0.01, 4);
				}
			}

			// The bolt, across the last bar into the post.
			k.mat(CommonTiles.PAINT, Kit.RED).box(0.72, 1.12, 0.03, 1.0, 1.2, 0.09).box(0.76, 1.06, 0.05, 0.82, 1.12, 0.11);
		} else {
			k.mat(CommonTiles.PAINT, Kit.RED).box(x0 + wide, 1.12, -0.04, x0 + wide + 0.05, 1.32, 0.09);
		}
	}

	/** A flat stone set up on its edge, a heavier one behind it. In chalk: two lines of words, and under them 1 a crab, 2 an arrow to the right, 3 a flight of steps, 4 three blocks before three piers. */
	private static void slate(Kit k) {
		k.mat(CommonTiles.ROCK, 0xFF8C8C94).rock(0.04, 0, -0.17, 0.2, 0.24, 0.12, 3, true);
		k.at(0, 0, 0, 0, -13, 0);
		k.mat(CommonTiles.ROCK, 0xFF5C6470).bev(-0.29, -0.03, -0.06, 0.29, 0.68, 0.0, 0.02, Kit.ALL).box(-0.24, 0.66, -0.055, 0.1, 0.73, -0.008);
		int chalk = 0xFFF8F8F0;
		k.mat(CommonTiles.SCRIPT, chalk).onSouth(-0.25, 0.42, 0.25, 0.65, 0.003, 0, 0, 1, 1);
		k.mat(CommonTiles.PAINT, chalk);

		switch (k.v) {
			case 1 -> {
				for (int i = 0; i < 10; i++) {
					double a = i * Math.PI / 5;
					double b = a + Math.PI / 5;
					line(k, Math.cos(a) * 0.1, 0.23 + Math.sin(a) * 0.065, Math.cos(b) * 0.1, 0.23 + Math.sin(b) * 0.065);
				}

				for (int side = -1; side <= 1; side += 2) {
					for (int i = 0; i < 3; i++) {
						double y = 0.2 - i * 0.012;
						line(k, side * (0.095 - i * 0.02), y, side * (0.15 - i * 0.02), y + 0.02);
						line(k, side * (0.15 - i * 0.02), y + 0.02, side * (0.17 - i * 0.03), y - 0.08);
					}

					line(k, side * 0.08, 0.275, side * 0.15, 0.33);
					line(k, side * 0.15, 0.33, side * 0.12, 0.38);
					line(k, side * 0.15, 0.33, side * 0.185, 0.375);
					line(k, side * 0.03, 0.29, side * 0.035, 0.32);
				}
			}
			case 2 -> {
				line(k, -0.2, 0.2, 0.19, 0.21);
				line(k, 0.2, 0.21, 0.09, 0.31);
				line(k, 0.2, 0.21, 0.1, 0.1);
			}
			case 3 -> {
				for (int i = 0; i < 3; i++) {
					line(k, -0.2 + i * 0.13, 0.1 + i * 0.09, -0.07 + i * 0.13, 0.1 + i * 0.09);
					line(k, -0.07 + i * 0.13, 0.1 + i * 0.09, -0.07 + i * 0.13, 0.19 + i * 0.09);
				}
			}
			default -> {
				for (int i = 0; i < 3; i++) {
					double x = -0.17 + i * 0.17;
					line(k, x - 0.05, 0.3, x + 0.05, 0.3);
					line(k, x - 0.05, 0.39, x + 0.05, 0.39);
					line(k, x - 0.05, 0.3, x - 0.05, 0.39);
					line(k, x + 0.05, 0.3, x + 0.05, 0.39);
					line(k, x, 0.28, x, 0.19);
					line(k, x, 0.19, x - 0.022, 0.215);
					line(k, x, 0.19, x + 0.022, 0.215);
					line(k, x - 0.045, 0.16, x + 0.045, 0.16);
					line(k, x - 0.03, 0.16, x - 0.03, 0.05);
					line(k, x + 0.03, 0.16, x + 0.03, 0.05);
				}
			}
		}

		k.end();
	}

	/** A stroke of chalk on the slate. */
	private static void line(Kit k, double x0, double y0, double x1, double y1) {
		k.beam(x0, y0, 0.003, x1, y1, 0.003, 0.011, 0.004);
	}

	/** 0: three bars leaning together over a fire, a hook on a chain. 1: the kettle as it hangs from that hook. 2: the kettle on the ground beside. */
	private static void kettle(Kit k) {
		if (k.v == 0) {
			tripod(k);
			return;
		}

		if (k.v == 1) {
			k.at(0, 0.62, 0, 25);
		} else {
			k.at(0.92, 0, 0.5, 40);
		}

		int iron = 0xFF4C545C;
		k.mat(CommonTiles.PAINT, iron).lathe(14, 0.1, 0, 0.15, 0.03, 0.165, 0.09, 0.15, 0.15, 0.09, 0.195, 0.05, 0.2, 0.05, 0.215, 0, 0.22);
		k.mat(CommonTiles.PAINT, Kit.SALT).ball(0, 0.232, 0, 0.018, 0.018, 0.018, 7, 4, -90, 90);
		// The spout, and the handle over it.
		k.mat(CommonTiles.PAINT, iron).bar(0.13, 0.08, 0, 0.24, 0.19, 0, 0.034, 0.018, 7);
		k.mat(CommonTiles.IRON);

		for (int i = 0; i < 6; i++) {
			double a = Math.PI * i / 6;
			double b = Math.PI * (i + 1) / 6;
			k.bar(Math.cos(a) * 0.135, 0.17 + Math.sin(a) * 0.17, 0, Math.cos(b) * 0.135, 0.17 + Math.sin(b) * 0.17, 0, 0.008, 0.008, 5);
		}

		k.end();
	}

	private static void tripod(Kit k) {
		k.mat(CommonTiles.BOARD_GREY);

		for (int i = 0; i < 3; i++) {
			double a = i * 2.094 + 0.5;
			k.bar(Math.cos(a) * 0.72, 0, Math.sin(a) * 0.72, -Math.cos(a) * 0.06, 1.42, -Math.sin(a) * 0.06, 0.026, 0.02, 5);
		}

		k.mat(CommonTiles.IRON).bar(0, 1.3, 0, 0, 0.98, 0, 0.007, 0.007, 4).bar(0, 0.98, 0, 0.03, 0.95, 0, 0.007, 0.007, 4);
	}

	/** A sick person's card in a metal clip, hung over the foot of a bed (its hook at the top, its face to +z). */
	private static void chart(Kit k) {
		k.mat(CommonTiles.STEEL).bar(0, 0.0, -0.03, 0, 0.02, 0.012, 0.012, 0.012, 5);
		k.at(0, 0, 0.012, 0, -4, 0);
		k.mat(CommonTiles.PAINT, 0xFF7C949C).bev(-0.12, -0.34, 0, 0.12, 0.0, 0.012, 0.006, Kit.ALL);
		k.mat(CommonTiles.PAINT, 0xFFFCFAF0).box(-0.1, -0.32, 0.012, 0.1, -0.03, 0.016);
		k.mat(CommonTiles.SCRIPT, 0xFF30343C).onSouth(-0.085, -0.3, 0.085, -0.06, 0.018, 0, 0, 1, 1);
		k.mat(CommonTiles.STEEL).box(-0.05, -0.03, 0.01, 0.05, 0.005, 0.026).end();
	}

	/** What a child has drawn, held by two pins: a house, a tower, four people in a row; the fourth holds something long and red. */
	private static void drawing(Kit k) {
		k.at(0, 0, 0, 0, 0, -4);
		k.mat(CommonTiles.CANVAS, 0xFFFCF6E4).box(-0.21, -0.15, 0, 0.21, 0.15, 0.004);
		k.mat(CommonTiles.PAINT, Kit.RED).box(-0.19, 0.125, 0.004, -0.175, 0.14, 0.012).box(0.175, 0.125, 0.004, 0.19, 0.14, 0.012);
		int blue = 0xFF3C6CA8;
		int brown = 0xFF8C5430;
		// The ground, the house with its roof and door, the tower with its light.
		pen(k, 0xFF5C9C58, -0.19, -0.1, 0.19, -0.095);
		pen(k, brown, -0.18, -0.1, -0.18, 0.0);
		pen(k, brown, -0.18, 0.0, -0.08, 0.0);
		pen(k, brown, -0.08, 0.0, -0.08, -0.1);
		pen(k, Kit.RED, -0.195, 0.0, -0.13, 0.055);
		pen(k, Kit.RED, -0.13, 0.055, -0.065, 0.0);
		pen(k, blue, -0.14, -0.1, -0.14, -0.05);
		pen(k, blue, -0.14, -0.05, -0.115, -0.05);
		pen(k, blue, -0.115, -0.05, -0.115, -0.1);
		pen(k, 0xFF585C64, -0.04, -0.1, -0.03, 0.08);
		pen(k, 0xFF585C64, 0.0, -0.1, -0.01, 0.08);
		k.mat(CommonTiles.PAINT, 0xFFF4C040).box(-0.036, 0.08, 0.005, -0.004, 0.105, 0.007);
		// The four: two big ones, a small one, and the one with the red light.
		int[] coat = {0xFF3C8C70, blue, 0xFFD88C38, 0xFF282830};
		double[] high = {0.12, 0.11, 0.075, 0.13};

		for (int i = 0; i < 4; i++) {
			double x = 0.03 + i * 0.042;
			double y = -0.098;
			double h = high[i];
			pen(k, coat[i], x, y + h * 0.35, x, y + h * 0.75);
			pen(k, coat[i], x, y + h * 0.35, x - 0.009, y);
			pen(k, coat[i], x, y + h * 0.35, x + 0.009, y);
			pen(k, coat[i], x - 0.015, y + h * 0.55, x + 0.015, y + h * 0.6);
			k.mat(CommonTiles.PAINT, 0xFFE8B890).box(x - 0.009, y + h * 0.75, 0.005, x + 0.009, y + h * 0.75 + 0.02, 0.007);
		}

		pen(k, 0xFFFF2820, 0.171, -0.025, 0.186, 0.06);
		k.end();
	}

	/** A line of a coloured pencil on the drawing. */
	private static void pen(Kit k, int colour, double x0, double y0, double x1, double y1) {
		k.mat(CommonTiles.PAINT, colour).beam(x0, y0, 0.0045, x1, y1, 0.0045, 0.007, 0.002);
	}

	/** Strokes of dark blue chalk on a pale wall, drawn by hand, as many as the variant says (faces +z). */
	private static void strokes(Kit k) {
		k.mat(CommonTiles.PAINT, 0xFF2C4A78);

		for (int i = 0; i < Math.clamp(k.v, 1, 9); i++) {
			double x = i * 0.1 + k.r(i, -0.01, 0.01);
			double lean = k.r(i + 9, -0.014, 0.014);
			double long_ = 0.12 + k.r(i + 4, -0.012, 0.012);
			k.beam(x - lean, -long_, 0.004, x + lean, long_, 0.004, 0.026, 0.006);
		}
	}

	/** How tall somebody was: a notch cut into the wood, a line on either side of it, and two rows carved below (faces +z). */
	private static void notch(Kit k) {
		k.mat(CommonTiles.PAINT, 0xFFD8BC8C).box(-0.15, -0.012, 0, 0.15, 0.012, 0.003);
		k.mat(CommonTiles.PAINT, 0xFF20160E).box(-0.17, -0.005, 0, 0.13, 0.005, 0.005).beam(0.05, 0.028, 0.004, 0.13, 0, 0.004, 0.012, 0.004);
		k.mat(CommonTiles.SCRIPT, 0xFF20160E).onSouth(-0.15, -0.16, 0.15, -0.03, 0.004, 0, 0, 1, 0.55);
	}

	/** Three planks on two posts against a wall, 2 wide: big painted letters, and under them tallies, five by five (faces +z). */
	private static void words(Kit k) {
		k.mat(CommonTiles.BOARD_GREY);

		for (int s = -1; s <= 1; s += 2) {
			k.box(s * 0.82 - 0.04, 0, -0.06, s * 0.82 + 0.04, 2.12, -0.01);
		}

		for (int i = 0; i < 3; i++) {
			k.mat(CommonTiles.BOARD_BROWN, Kit.shade(0xFF8C7458, 0.86 + i * 0.09)).box(-1.0 + k.r(i, 0.0, 0.03), 0.88 + i * 0.4, -0.01, 1.0 - k.r(i + 5, 0.0, 0.03), 1.27 + i * 0.4, 0.02);
		}

		k.at(0, 1.0, 0.02);
		int paint = 0xFFE8E0C8;
		k.mat(CommonTiles.SCRIPT, paint).onSouth(-0.95, 0.42, 0.95, 1.0, 0.004, 0, 0, 1, 0.4);
		k.mat(CommonTiles.PAINT, paint);

		// (Fives, one after the other: more than one can count at a glance.)
		for (int row = 0; row < 3; row++) {
			for (int five = 0; five < 11; five++) {
				double x = -0.93 + five * 0.17 + k.r(row * 11 + five, -0.006, 0.006);
				double y = 0.26 - row * 0.13;

				for (int i = 0; i < 4; i++) {
					k.beam(x + i * 0.027, y - 0.045, 0.004, x + i * 0.027 + 0.004, y + 0.045, 0.004, 0.009, 0.003);
				}

				k.beam(x - 0.014, y - 0.03, 0.006, x + 0.1, y + 0.03, 0.006, 0.009, 0.003);
			}
		}

		k.end();
	}

	/** Curls of bright metal, as a file leaves them. */
	private static void shavings(Kit k) {
		k.mat(CommonTiles.STEEL, 0xFFF0F4F8);

		for (int i = 0; i < 14; i++) {
			double a = i * 2.4;
			double d = 0.03 + 0.14 * k.r(i);
			double x = Math.cos(a) * d;
			double z = Math.sin(a) * d * 0.7;
			k.bar(x, 0.006, z, x + k.r(i + 20, -0.025, 0.025), 0.006 + k.r(i + 40, 0.0, 0.016), z + k.r(i + 60, -0.025, 0.025), 0.004, 0.003, 4);
		}
	}

	/** A low cart of recorded tapes, reel on reel; one lies apart on its lid and has no number. */
	private static void tapes(Kit k) {
		k.mat(CommonTiles.PAINT, 0xFFDCE2E0).bev(-0.45, 0.12, -0.26, 0.45, 0.17, 0.26, 0.015, Kit.ALL).bev(-0.45, 0.62, -0.26, 0.45, 0.67, 0.26, 0.015, Kit.ALL);

		for (int i = 0; i < 4; i++) {
			double x = (i & 1) == 0 ? -0.4 : 0.4;
			double z = i < 2 ? -0.21 : 0.21;
			k.mat(CommonTiles.STEEL).bar(x, 0.1, z, x, 0.66, z, 0.014, 0.014, 6).mat(CommonTiles.IRON).ball(x, 0.05, z, 0.045, 0.05, 0.045, 8, 5, -90, 90);
		}

		// On the shelf: reels standing side by side, each with its number.
		for (int i = 0; i < 17; i++) {
			double x = -0.36 + i * 0.045;
			k.mat(CommonTiles.PAINT, i % 5 == 2 ? 0xFFA8B0B4 : 0xFFE4DECC).bev(x - 0.018, 0.172, -0.14, x + 0.018, 0.46, 0.17, 0.006, Kit.ALL);
			k.mat(CommonTiles.PAINT, 0xFF30343C).box(x - 0.01, 0.34, 0.17, x + 0.01, 0.4, 0.172);
		}

		// On top: a player with its two reels, and the last one.
		k.mat(CommonTiles.PAINT, 0xFF5C6870).bev(-0.4, 0.67, -0.2, 0.08, 0.8, 0.16, 0.02, Kit.ALL);
		k.mat(CommonTiles.SWITCHES).onSouth(-0.36, 0.69, 0.04, 0.78, 0.162, 0, 0, 1, 0.3);
		reel(k, -0.28, 0.8, -0.03);
		reel(k, -0.04, 0.8, -0.03);
		reel(k, 0.27, 0.67, 0.04);
	}

	/** A reel lying flat: its brown tape between two pale rims, three holes round the middle. */
	private static void reel(Kit k, double x, double y, double z) {
		k.mat(CommonTiles.PAINT, 0xFFECE8DC).latheAt(x, y, z, 16, 0.105, 0, 0.105, 0.006, 0.0, 0.006);
		k.mat(CommonTiles.PAINT, 0xFF50342C).latheAt(x, y + 0.006, z, 16, 0.092, 0, 0.092, 0.014, 0.0, 0.014);
		k.mat(CommonTiles.PAINT, 0xFFECE8DC).latheAt(x, y + 0.02, z, 12, 0.045, 0, 0.045, 0.008, 0.0, 0.008);
	}

	/** A photograph in a wooden frame, leaning back on its foot: 0 a small child and her father, both black with oil, before a boat; 1 a girl on a swing, a woman behind her. */
	private static void photo(Kit k) {
		boolean swing = (k.v & 1) == 1;
		k.mat(CommonTiles.BOARD_BROWN, 0xFF9C6C44).at(0, 0.0, -0.07, 0, 22, 0).box(-0.025, 0.0, -0.006, 0.025, 0.2, 0.004).end();
		k.at(0, 0.0, 0.03, 0, -12, 0);
		k.mat(CommonTiles.BOARD_BROWN, 0xFFA8784C).box(-0.16, 0, -0.012, 0.16, 0.26, 0.0).box(-0.16, 0, 0, 0.16, 0.022, 0.012).box(-0.16, 0.238, 0, 0.16, 0.26, 0.012).box(-0.16, 0.022, 0, -0.138, 0.238, 0.012)
				.box(0.138, 0.022, 0, 0.16, 0.238, 0.012);
		// (Faded colours: sky, ground.)
		flat(k, 0xFFC8D8D0, -0.138, 0.09, 0.138, 0.238, 1);
		flat(k, swing ? 0xFFA0B07C : 0xFFB8A888, -0.138, 0.022, 0.138, 0.09, 1);

		if (swing) {
			flat(k, 0xFF7C5C40, -0.1, 0.05, -0.09, 0.225, 2);
			flat(k, 0xFF7C5C40, 0.09, 0.05, 0.1, 0.225, 2);
			flat(k, 0xFF7C5C40, -0.105, 0.22, 0.105, 0.23, 2);
			// The woman, both hands before her; the girl, legs in the air.
			person(k, -0.045, 0.045, 0.145, 0xFFE8E8E4, 0xFF6C4C34, 0xFFE8C8A8, 3);
			flat(k, 0xFFE8D8B8, -0.004, 0.11, 0.0, 0.225, 4);
			flat(k, 0xFFE8D8B8, 0.044, 0.11, 0.048, 0.225, 4);
			flat(k, 0xFF7C5C40, -0.01, 0.105, 0.054, 0.111, 4);
			flat(k, 0xFFE89868, 0.008, 0.111, 0.036, 0.148, 5);
			flat(k, 0xFFE8C8A8, 0.012, 0.148, 0.034, 0.17, 5);
			flat(k, 0xFFB87848, 0.01, 0.164, 0.036, 0.176, 6);
			flat(k, 0xFFE8C8A8, 0.034, 0.1, 0.075, 0.109, 5);
		} else {
			flat(k, 0xFF5C8C94, -0.13, 0.08, 0.06, 0.13, 2);
			flat(k, 0xFFE0D4B8, -0.09, 0.13, -0.03, 0.16, 2);
			person(k, 0.03, 0.035, 0.165, 0xFF4C5C70, 0xFF3C2C24, 0xFFC09070, 3);
			person(k, -0.035, 0.035, 0.09, 0xFFD88C38, 0xFF4C3424, 0xFFC89C7C, 3);
			// The oil.
			flat(k, 0xFF241C1C, 0.022, 0.172, 0.034, 0.18, 7);
			flat(k, 0xFF241C1C, 0.026, 0.11, 0.046, 0.125, 7);
			flat(k, 0xFF241C1C, -0.04, 0.103, -0.03, 0.109, 7);
			flat(k, 0xFF241C1C, -0.044, 0.068, -0.03, 0.08, 7);
		}

		k.end();
	}

	/** Somebody on a photograph: coat, face, hair. */
	private static void person(Kit k, double x, double y, double high, int coat, int hair, int skin, int layer) {
		double w = 0.012 + high * 0.09;
		flat(k, Kit.shade(coat, 0.6), x - w * 0.8, y, x + w * 0.8, y + high * 0.4, layer);
		flat(k, coat, x - w, y + high * 0.34, x + w, y + high * 0.76, layer + 1);
		flat(k, skin, x - w * 0.6, y + high * 0.76, x + w * 0.6, y + high, layer + 1);
		flat(k, hair, x - w * 0.68, y + high * 0.93, x + w * 0.68, y + high * 1.04, layer + 2);
	}

	/** A patch of colour on a photograph, one above the other by layers. */
	private static void flat(Kit k, int colour, double x0, double y0, double x1, double y1, int layer) {
		k.mat(CommonTiles.PAINT, colour).box(x0, y0, 0.0, x1, y1, 0.0006 * layer);
	}
}
