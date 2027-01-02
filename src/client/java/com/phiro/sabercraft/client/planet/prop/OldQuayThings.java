package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.OldquayTiles;

/**
 * Phase 34: one or two small things that tell whose bed this was, 29 kinds; the origin is the bed's foot (the bed is
 * 0.76 x 1.5, its pillow at -z, one lies at 0.44), the floor on both sides is free from 0.4 on.
 */
final class OldQuayThings {
	private static final int BRASS = 0xFFD8B070;
	/** The blanket's height. */
	private static final double BED = 0.445;

	private OldQuayThings() {
	}

	static void thing(Kit k) {
		switch (k.kind(29)) {
			case 0 -> {
				// Stars on threads over the pillow, and a ship among them.
				star(k, -0.2, 1.42, -0.62, 0.05);
				star(k, 0.18, 1.3, -0.58, 0.04);
				star(k, 0.02, 1.55, -0.66, 0.035);
				k.mat(CommonTiles.ROPE).box(-0.202, 1.45, -0.621, -0.199, 2.4, -0.618).box(0.179, 1.32, -0.581, 0.182, 2.4, -0.578).box(0.019, 1.57, -0.661, 0.022, 2.4, -0.658);
				// (Tied to a stick that is stuck to the headboard.)
				k.mat(CommonTiles.BOARD_GREY).bar(-0.24, 2.39, -0.61, 0.24, 2.39, -0.62, 0.012, 0.012, 5).bar(-0.24, 0.6, -0.72, -0.24, 2.4, -0.61, 0.014, 0.01, 5);
				k.at(0.05, BED, 0.15, 30, -14, 0).mat(CommonTiles.BOARD_BROWN).ball(0, 0.06, 0, 0.045, 0.04, 0.16, 8, 5, -90, 90).box(-0.17, 0.05, -0.08, 0.17, 0.065, 0.03).mat(CommonTiles.PAINT, Kit.RED).box(-0.19, 0.02, -0.09, -0.16, 0.1, 0.06).box(0.16, 0.02, -0.09, 0.19, 0.1, 0.06).end();
			}
			case 1 -> {
				// A whistle on a string round the bedpost, a pocket knife and shavings on the blanket.
				k.mat(CommonTiles.ROPE, 0xFFC84838).hoop(0.355, 0.7, -0.72, 0.045, 0.007, 8, 4, 1).bar(0.39, 0.7, -0.7, 0.4, 0.53, -0.68, 0.005, 0.005, 4);
				k.at(0.4, 0.5, -0.68, 20, 0, 84).mat(CommonTiles.BONE).lathe(8, 0.012, -0.05, 0.017, -0.04, 0.017, 0.045, 0.01, 0.05).mat(CommonTiles.PAINT, 0xFF3A2C20).box(-0.006, 0.012, 0.0155, 0.006, 0.026, 0.018).end();
				knife(k.at(0.12, BED + 0.012, 0.18, 65));
				k.end();

				for (int i = 0; i < 7; i++) {
					k.mat(CommonTiles.WOOD_END, 0xFFF0DCB4).at(0.02 + k.r(i, -0.13, 0.13), BED + 0.01, 0.22 + k.r(i + 20, -0.12, 0.12), k.r(i + 40, 0, 360)).hoop(0, 0.012, 0, 0.012, 0.004, 5, 3, 2).end();
				}
			}
			case 2 -> {
				// Shells laid by size along the footboard's side.
				for (int i = 0; i < 6; i++) {
					CommonWild.shell(k.other(k.v * 7 + i), -0.24 + i * 0.095, BED + 0.005, 0.3 + 0.02 * (i % 2), 0.035 + i * 0.008);
				}

				CommonWild.snail(k.at(0.52, 0.09, -0.4, 40), 0.24, 0xFFE8C0A0);
				k.end();
			}
			case 3 -> {
				// A doll put to bed against the pillow, a handkerchief as her blanket.
				HomeThings.doll(k.at(0, BED + 0.02, -0.46, 0, -14, 0), 6);
				k.end();
				k.mat(HomeTiles.FABRIC_FLOWER, 0xFFE8D0C8).both(true).surface(5, 4, (a, b) -> Kit.p(-0.17 + 0.34 * a, BED + 0.015 + (0.13 - 0.07 * b) * Math.pow(Math.sin(Math.PI * a), 0.6), -0.4 + 0.34 * b)).both(false);
			}
			case 4 -> {
				// Books in a pile beside the bed, one open on the blanket.
				HomeModels.book(k, 0.56, 0, -0.35, 0.2, 0.045, 0.27, 8, 0xFF4C6076);
				HomeModels.book(k, 0.56, 0.045, -0.35, 0.19, 0.035, 0.25, -12, 0xFFB25440);
				HomeModels.book(k, 0.57, 0.08, -0.34, 0.17, 0.05, 0.22, 20, 0xFF7C8C5C);
				HomeModels.book(k, 0.55, 0.13, -0.35, 0.15, 0.03, 0.2, -4, 0xFFD0A458);
				openBook(k.at(0.05, BED + 0.01, 0.08, 14));
				k.end();
			}
			case 5 -> {
				// Three jars with sand of three colours, a small shovel.
				for (int i = 0; i < 3; i++) {
					double x = 0.5 + 0.02 * i;
					double z = -0.5 + i * 0.17;
					k.mat(CommonTiles.DIRT, new int[] {0xFFF0E0C0, 0xFFE09870, 0xFF9CA8B0}[i]).latheAt(x, 0.005, z, 8, 0.053, 0, 0.053, 0.07 + i * 0.02, 0, 0.075 + i * 0.02);
					k.glass(HarbourTiles.GLASS_PORT, 0xD8ECE4, 110).latheAt(x, 0, z, 8, 0.06, 0, 0.062, 0.14, 0.045, 0.165).lit().mat(CommonTiles.BOARD_BROWN).latheAt(x, 0.16, z, 7, 0.043, 0, 0.043, 0.03, 0, 0.03);
				}

				k.at(0.08, BED + 0.02, 0.2, 60).mat(CommonTiles.BOARD_BROWN).bar(0, 0, -0.16, 0, 0.01, 0.05, 0.012, 0.012, 6).mat(CommonTiles.PAINT, Kit.RED).box(-0.05, 0, 0.05, 0.05, 0.012, 0.17).end();
			}
			case 6 -> {
				// A drum with one stick.
				HomeThings.drum(k.at(0.05, BED, 0.25), 0.13, 0.17);
				k.end();
				k.mat(CommonTiles.BOARD_BROWN).bar(-0.1, BED + 0.185, 0.2, 0.17, BED + 0.185, 0.3, 0.008, 0.008, 5).ball(0.18, BED + 0.188, 0.303, 0.017, 6, 4);
			}
			case 7 -> {
				// A family of painted stones, from the great to the small.
				for (int i = 0; i < 5; i++) {
					double s = 0.055 - i * 0.008;
					double x = -0.2 + i * 0.1;
					double y = BED + s * 0.75;
					k.mat(CommonTiles.ROCK, k.pick(i, 0xFFE0E0D8, 0xFFB8C0C4, 0xFFD8C4B0)).ball(x, y, 0.28, s, s * 0.85, s * 0.8, 8, 5, -90, 90);
					k.mat(CommonTiles.PAINT, 0xFF2A2420).box(x - s * 0.4, y + s * 0.2, 0.28 + s * 0.68, x - s * 0.18, y + s * 0.42, 0.28 + s * 0.78).box(x + s * 0.18, y + s * 0.2, 0.28 + s * 0.68, x + s * 0.4, y + s * 0.42, 0.28 + s * 0.78);
					k.mat(CommonTiles.PAINT, 0xFFB04838).box(x - s * 0.3, y - s * 0.28, 0.28 + s * 0.66, x + s * 0.3, y - s * 0.16, 0.28 + s * 0.78);
				}
			}
			case 8 -> {
				// A knitted whale, much loved.
				k.at(0.08, BED + 0.09, -0.1, 50);
				k.mat(HomeTiles.KNIT, 0xFF7090A8).scale(0.3).ball(0, 0, 0, 0.1, 0.09, 0.17, 10, 6, -90, 90).bar(0, 0.02, -0.14, 0, 0.09, -0.24, 0.05, 0.022, 7);

				for (int s = -1; s <= 1; s += 2) {
					k.at(0, 0.09, -0.24, s * 38, 14, 0).ball(0, 0, -0.05, 0.03, 0.012, 0.065, 6, 4, -90, 90).end();
					k.mat(CommonTiles.PAINT, 0xFF201A18).ball(s * 0.082, 0.02, 0.09, 0.012, 5, 4).mat(HomeTiles.KNIT, 0xFF7090A8);
				}

				k.mat(HomeTiles.QUILT, 0xFFE0C8A0).box(-0.03, 0.075, 0.0, 0.04, 0.094, 0.07).end();
			}
			case 9 -> {
				// A fleet of paper boats sailing over the blanket.
				for (int i = 0; i < 6; i++) {
					paperBoat(k.at(-0.2 + (i % 3) * 0.2 + k.r(i, -0.03, 0.03), BED, -0.02 + (i / 3) * 0.24 + k.r(i + 9, -0.05, 0.05), k.r(i + 20, 10, 60)), k.r(i + 30, 0.7, 1.2));
					k.end();
				}
			}
			case 10 -> {
				// Round spectacles on a thick book.
				HomeModels.book(k, 0.05, BED, 0.12, 0.22, 0.06, 0.29, -16, 0xFF5C4634);
				k.at(0.05, BED + 0.066, 0.12, -10).mat(CommonTiles.STEEL, BRASS).hoop(-0.045, 0, 0, 0.033, 0.004, 10, 3, 1).hoop(0.045, 0, 0, 0.033, 0.004, 10, 3, 1).box(-0.013, -0.003, -0.003, 0.013, 0.003, 0.003).box(-0.08, -0.002, -0.1, -0.075, 0.003, 0).box(0.075, -0.002, -0.1, 0.08, 0.003, 0).end();
			}
			case 11 -> {
				// A kite with a long tail against the headboard.
				k.at(0.5, 0.36, -0.5, -28, -14, 38).mat(HomeTiles.FABRIC_WAVE, 0xFFE8A070).both(true).quad(Kit.p(0, 0.34, 0), Kit.p(-0.21, 0.08, 0), Kit.p(0, -0.3, 0), Kit.p(0.21, 0.08, 0), 0, 0, 1, 1).both(false).mat(CommonTiles.BOARD_BROWN).bar(0, 0.34, 0.006, 0, -0.3, 0.006, 0.006, 0.006, 4).bar(-0.21, 0.08, 0.008, 0.21, 0.08, 0.008, 0.006, 0.006, 4).end();
				k.mat(CommonTiles.ROPE).soft(0.006, 3, 0.62, 0.1, -0.45, 0.6, 0.012, -0.2, 0.45, 0.012, 0.0, 0.62, 0.012, 0.2, 0.5, 0.012, 0.4);

				for (int i = 0; i < 4; i++) {
					k.mat(HomeTiles.LINEN, k.pick(i, Kit.PAINTS)).at(0.54 + 0.05 * (i % 2), 0.02, -0.12 + i * 0.15, i * 40).box(-0.045, 0, -0.012, 0.045, 0.014, 0.012).end();
				}
			}
			case 12 -> {
				// Marbles in a bowl and all over; a sling.
				HomeKitchen.bowl(k.at(0.5, 0, -0.4), 0.09, 0.07, 3);
				k.end();

				for (int i = 0; i < 9; i++) {
					boolean in = i < 4;
					k.mat(HarbourTiles.GLASS_PORT, k.pick(i, 0xFFA8E0D0, 0xFFF0B080, 0xFFB0C0F0, 0xFFF0E090)).ball(in ? 0.5 + k.r(i, -0.04, 0.04) : 0.5 + k.r(i, -0.05, 0.18), in ? 0.06 : 0.016, in ? -0.4 + k.r(i + 20, -0.04, 0.04) : k.r(i + 20, -0.2, 0.5), 0.016, 6, 4);
				}

				k.at(0.1, BED + 0.012, 0.2, 40).mat(CommonTiles.WOOD_BROWN).bar(0, 0, 0.14, 0, 0, 0.02, 0.013, 0.013, 6).bar(0, 0, 0.02, -0.06, 0, -0.07, 0.011, 0.009, 6).bar(0, 0, 0.02, 0.06, 0, -0.07, 0.011, 0.009, 6).mat(CommonTiles.LEATHER).rope(-0.06, 0, -0.065, 0.06, 0, -0.065, -0.01, 0.005, 4).end();
			}
			case 13 -> {
				// A wreath of beach flowers on the bedpost, dry now.
				k.at(0, 0.74, -0.685, 0, 8, 0).mat(CommonTiles.VINE, 0xFFB8A888).hoop(0, 0, 0, 0.13, 0.016, 14, 5, 2);

				for (int i = 0; i < 9; i++) {
					double a = Math.PI * 2 * i / 9;
					k.mat(CommonTiles.PAINT, k.pick(i, 0xFFC88890, 0xFFD8B870, 0xFFA8A0C0, 0xFFE0D8C0)).ball(Math.cos(a) * 0.13, Math.sin(a) * 0.13, 0.018, 0.026, 0.026, 0.015, 6, 4, -90, 90);
				}

				k.end();
			}
			case 14 -> {
				// A plush seal, patched, one eye a button.
				k.at(0.02, BED + 0.07, -0.2, 200).mat(HomeTiles.KNIT, 0xFFC8C0B0).scale(0.25).ball(0, 0, 0, 0.09, 0.075, 0.18, 10, 6, -90, 90).ball(0, 0.06, 0.16, 0.07, 0.065, 0.075, 9, 6, -90, 90);
				k.mat(CommonTiles.PAINT, 0xFF1E1A18).ball(-0.035, 0.08, 0.225, 0.011, 5, 4).ball(0, 0.055, 0.235, 0.014, 5, 4).mat(CommonTiles.PAINT, Kit.RED).at(0.037, 0.08, 0.223, 0, 90, 0).disc(0, 0, 0, 0.016, 8, true).end();
				k.mat(HomeTiles.FABRIC_CHECK, 0xFFB07060).box(-0.05, 0.067, -0.05, 0.03, 0.08, 0.05);

				for (int s = -1; s <= 1; s += 2) {
					k.mat(HomeTiles.KNIT, 0xFFB8B0A0).at(s * 0.09, -0.04, 0.04, s * 60).ball(0, 0, 0.05, 0.03, 0.012, 0.06, 6, 4, -90, 90).end().at(s * 0.03, -0.03, -0.19, s * 24).ball(0, 0, -0.04, 0.026, 0.012, 0.05, 6, 4, -90, 90).end();
				}

				k.end();
			}
			case 15 -> {
				// A small crutch, its grip wound with a red scarf.
				k.at(0.5, 0, -0.42, 0, -9, 12).mat(CommonTiles.BOARD_BROWN).bar(0, 0, 0, 0, 0.45, 0, 0.016, 0.018, 6).bar(0, 0.45, 0, -0.05, 0.88, 0, 0.013, 0.013, 6).bar(0, 0.45, 0, 0.05, 0.88, 0, 0.013, 0.013, 6).bar(-0.03, 0.66, 0, 0.03, 0.66, 0, 0.014, 0.014, 6).mat(HomeTiles.KNIT, 0xFFB84838).bar(-0.09, 0.9, 0, 0.09, 0.9, 0, 0.034, 0.034, 8).mat(CommonTiles.RUST).bar(0, 0, 0, 0, 0.03, 0, 0.02, 0.02, 6).end();
			}
			case 16 -> {
				// A captain's hat, far too large.
				k.at(0.36, 0.86, -0.72, 0, 10, -18).mat(HomeTiles.LINEN, 0xFFF0ECE0).lathe(14, 0.13, 0, 0.16, 0.07, 0.15, 0.1, 0, 0.11).mat(HomeTiles.LINEN, Kit.NAVY).lathe(14, 0.135, -0.03, 0.137, 0.01).mat(CommonTiles.LEATHER, 0xFF282428).surface(6, 1, (a, b) -> Kit.p(Math.sin((a - 0.5) * 2.2) * (0.135 + 0.08 * b), -0.03 - 0.025 * b, Math.cos((a - 0.5) * 2.2) * (0.135 + 0.08 * b))).mat(CommonTiles.STEEL, BRASS).ball(0, 0.03, 0.15, 0.022, 6, 4).end();
			}
			case 17 -> {
				// A reed flute and a sheet of notes.
				k.at(0.02, BED + 0.006, 0.1, 12).mat(OldquayTiles.PAPER_BOAT).onTop(-0.11, -0.15, 0.11, 0.15, 0.002, 0, 0, 1, 1).end();
				k.at(0.12, BED + 0.02, 0.12, 0, 0, 0).mat(CommonTiles.WOOD_END, 0xFFE8C890).bar(-0.06, 0, -0.18, 0.05, 0, 0.18, 0.014, 0.013, 8).mat(CommonTiles.PAINT, 0xFF30241C);

				for (int i = 0; i < 5; i++) {
					k.box(-0.021 + i * 0.013, 0.0125, -0.058 + i * 0.042, -0.013 + i * 0.013, 0.0155, -0.049 + i * 0.042);
				}

				k.end();
			}
			case 18 -> {
				// A jar with glow beetles, long gone; holes in its lid.
				k.glass(HarbourTiles.GLASS_PORT, 0xD8ECD8, 120).latheAt(0.52, 0, -0.45, 10, 0.075, 0, 0.078, 0.16, 0.06, 0.19).lit().mat(CommonTiles.STEEL).latheAt(0.52, 0.185, -0.45, 10, 0.064, 0, 0.064, 0.025, 0, 0.027);
				k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.52, 0.005, -0.45, 0.1, 0.14, 2, 0);
				k.mat(CommonTiles.PAINT, 0xFF8AD8A0).ball(0.5, 0.02, -0.43, 0.011, 5, 4).ball(0.545, 0.016, -0.46, 0.011, 5, 4).ball(0.52, 0.09, -0.42, 0.01, 5, 4);
				k.at(0.05, BED + 0.02, 0.25, 70).mat(CommonTiles.BOARD_BROWN).bar(0, 0, -0.3, 0, 0, 0.05, 0.009, 0.009, 5).hoop(0, 0, 0.13, 0.08, 0.006, 10, 3, 1).mat(CommonTiles.NET).both(true).onTop(-0.07, 0.06, 0.07, 0.2, -0.006, 0, 0, 0.6, 0.6).both(false).end();
			}
			case 19 -> {
				// A wooden sword and a pot as a helmet.
				k.at(0.1, BED + 0.02, 0.02, -8).mat(CommonTiles.BOARD_BROWN).beam(0, 0, 0.32, 0, 0, -0.16, 0.05, 0.016).box(-0.09, -0.01, 0.32, 0.09, 0.02, 0.35).bar(0, 0.004, 0.35, 0, 0.004, 0.47, 0.014, 0.014, 6).end();
				k.at(0.36, 0.82, -0.72, 0, 0, 14).at(0, 0.12, 0, 0, 180, 0);
				HomeKitchen.pot(k, 0.11, 0.13, HomeTiles.ENAMEL, 0xFF8FB0A8);
				k.end().end();
			}
			case 20 -> {
				// A fishing rod against the wall, a cork, a tin of hooks.
				k.mat(CommonTiles.WOOD_BROWN).bar(0.5, 0, -0.45, 0.42, 1.75, -0.7, 0.014, 0.006, 6);
				k.mat(CommonTiles.ROPE).box(0.418, 0.7, -0.7, 0.421, 1.74, -0.697).mat(CommonTiles.PAINT, Kit.RED).ball(0.42, 0.68, -0.698, 0.024, 0.032, 0.024, 7, 5, -90, 90);
				k.mat(CommonTiles.STEEL, 0xFF90A098).latheAt(0.55, 0, -0.2, 10, 0.055, 0, 0.055, 0.035, 0, 0.036);
			}
			case 21 -> {
				// A telescope rolled from paper, a map of stars pinned to the headboard.
				k.at(0.04, BED + 0.035, 0.16, 58).mat(HarbourTiles.CHART).bar(0, 0, -0.16, 0, 0, 0.03, 0.03, 0.03, 9).bar(0, 0, 0.0, 0, 0, 0.17, 0.023, 0.023, 9).mat(CommonTiles.ROPE, 0xFFC84838).hoop(0, 0, -0.06, 0.032, 0.005, 9, 3, 2).end();
				k.mat(CommonTiles.PAINT, 0xFF2C3C58).onSouth(-0.18, 0.55, 0.18, 0.79, -0.7, 0, 0, 0.6, 0.6);

				for (int i = 0; i < 12; i++) {
					double x = k.r(i, -0.15, 0.15);
					double y = k.r(i + 20, 0.58, 0.76);
					double s = k.r(i + 40, 0.004, 0.009);
					k.mat(CommonTiles.PAINT, 0xFFF4ECC8).onSouth(x - s, y - s, x + s, y + s, -0.698, 0, 0, 0.1, 0.1);
				}
			}
			case 22 -> {
				// Dancing shoes hung by their ribbons.
				for (int s = -1; s <= 1; s += 2) {
					k.mat(HomeTiles.LINEN, 0xFFE0A8A8).at(s * 0.045, 0.62 - 0.03 * s, 0.77, 0, 80, 0).ball(0, 0, 0, 0.032, 0.026, 0.085, 8, 4, -90, 60).end();
					int g = s;
					k.both(true).surface(1, 4, (a, b) -> Kit.p(g * (0.02 + 0.03 * b) + 0.012 * a, 0.86 - 0.18 * b, 0.755 + 0.01 * Math.sin(b * 6))).both(false);
				}
			}
			case 23 -> {
				// A box of buttons, sorted by colours, a needle with thread.
				k.at(0.03, BED, 0.2, 10).mat(CommonTiles.BOARD_BROWN).box(-0.15, 0, -0.1, 0.15, 0.05, 0.1, Kit.SIDES).box(-0.15, 0, -0.1, 0.15, 0.012, 0.1, Kit.UP).box(-0.052, 0.012, -0.1, -0.046, 0.045, 0.1).box(0.046, 0.012, -0.1, 0.052, 0.045, 0.1);

				for (int i = 0; i < 18; i++) {
					int g = i % 3;
					k.mat(CommonTiles.PAINT, new int[] {0xFFD06048, 0xFF6090A0, 0xFFE8D8B0}[g]).at(-0.1 + g * 0.1 + k.r(i, -0.03, 0.03), 0.02 + k.r(i + 20, 0, 0.012), k.r(i + 40, -0.08, 0.08), 0, k.r(i + 60, -20, 20), 0).disc(0, 0, 0, 0.013, 7, true).end();
				}

				k.end();
			}
			case 24 -> {
				// A ball of wool, needles, a scarf two arms long that no one finished.
				k.mat(HomeTiles.YARN, 0xFFC87850).ball(0.52, 0.075, -0.1, 0.075, 9, 6);
				k.mat(HomeTiles.KNIT, 0xFFC87850).both(true).surface(2, 9, (a, b) -> {
					double z = 0.0 + 0.09 * (a - 0.5) * 2;
					return b < 0.45 ? Kit.p(-0.1 + 0.98 * b, BED + 0.018 + 0.006 * Math.sin(b * 30), z + 0.1) : Kit.p(0.36 + 0.06 * Math.min(1, (b - 0.45) * 6), BED + 0.01 - (b - 0.45) * 0.75, z + 0.1 + 0.08 * (b - 0.45));
				}).both(false);
				k.mat(CommonTiles.BONE).bar(-0.12, BED + 0.03, 0.0, -0.09, BED + 0.03, 0.32, 0.006, 0.004, 5).bar(-0.17, BED + 0.035, 0.24, -0.02, BED + 0.028, -0.03, 0.006, 0.004, 5);
			}
			case 25 -> {
				// Two hand puppets on the bedposts: a gull and a crab.
				k.at(-0.355, 0.8, -0.72).mat(HomeTiles.LINEN, 0xFFF0ECE0).lathe(8, 0.06, -0.12, 0.045, 0, 0.055, 0.06, 0, 0.11).mat(CommonTiles.PAINT, Kit.OCHRE).bar(0, 0.05, 0.045, 0, 0.035, 0.13, 0.016, 0.003, 5).mat(CommonTiles.PAINT, 0xFF201A18).ball(-0.025, 0.07, 0.045, 0.008, 5, 4).ball(0.025, 0.07, 0.045, 0.008, 5, 4).end();
				k.at(0.355, 0.8, -0.72).mat(HomeTiles.KNIT, 0xFFD06840).lathe(8, 0.06, -0.12, 0.05, 0.0, 0.075, 0.05, 0, 0.09).bar(-0.05, 0.03, 0.02, -0.12, 0.1, 0.03, 0.018, 0.024, 6).bar(0.05, 0.03, 0.02, 0.12, 0.1, 0.03, 0.018, 0.024, 6).mat(CommonTiles.PAINT, 0xFF201A18).ball(-0.022, 0.1, 0.03, 0.01, 5, 4).ball(0.022, 0.1, 0.03, 0.01, 5, 4).end();
			}
			case 26 -> {
				// A wooden fish on wheels, a string to pull it.
				k.at(0.54, 0.05, 0.1, 12).mat(CommonTiles.PAINT, 0xFF5C98A0).ball(0, 0.07, 0, 0.035, 0.07, 0.14, 8, 5, -90, 90).box(-0.008, 0.02, -0.21, 0.008, 0.13, -0.12).mat(CommonTiles.PAINT, 0xFFF0E8D0).ball(-0.03, 0.09, 0.08, 0.014, 5, 4).ball(0.03, 0.09, 0.08, 0.014, 5, 4);

				for (int i = 0; i < 4; i++) {
					k.mat(CommonTiles.PAINT, Kit.RED).at((i % 2 * 2 - 1) * 0.05, -0.012, (i / 2 * 2 - 1) * 0.075, 0, 0, 90).both(true).disc(0, 0, 0, 0.037, 9, true).both(false).end();
				}

				k.mat(CommonTiles.ROPE).soft(0.005, 3, 0, 0.05, 0.13, 0.06, -0.03, 0.25, -0.05, -0.04, 0.4, 0.04, -0.04, 0.55).end();
			}
			case 27 -> {
				// A photograph of two grown people, a burnt candle before it.
				k.at(0.5, 0, -0.52);
				CommonModels.crate(k, 0.34, 0.3, 0.28, CommonTiles.BOARD_GREY, 0xFFFFFFFF, true);
				k.at(-0.03, 0.31, -0.04, -12);
				HomeModels.frameStand(k, 1);
				k.end();
				HomeThings.candle(k, 0.1, 0.31, 0.06, 0.02, 0.05, false);
				k.cross(OldquayTiles.FLOWERS_OLD, 0xFFFFFFFF, 0.09, 0.31, -0.07, 0.12, 0.14, 2, 20);
				k.end();
			}
			default -> {
				// A hand bell and a list of rules: somebody was the eldest.
				k.at(0.12, BED + 0.05, 0.16, 40, 74, 0).at(0, 0.04, 0);
				HarbourModels.bell(k, 0.055, false);
				k.mat(CommonTiles.BOARD_BROWN).bar(0, 0, 0, 0, 0.12, 0, 0.013, 0.018, 7).end().end();
				k.at(-0.1, BED + 0.008, 0.05, -10).mat(OldquayTiles.BOARDING_LIST).onTop(-0.12, -0.16, 0.12, 0.16, 0.002, 0, 0, 1, 0.8).end();
				k.mat(HomeTiles.KNIT, 0xFF4C6076).ball(0.5, 0.04, -0.4, 0.09, 0.05, 0.12, 8, 4, 0, 90).ball(0.6, 0.04, -0.25, 0.08, 0.05, 0.11, 8, 4, 0, 90);
			}
		}
	}

	private static void star(Kit k, double x, double y, double z, double s) {
		k.at(x, y, z, 20, 0, 9).mat(CommonTiles.PAINT, 0xFFE8D088);

		for (int i = 0; i < 5; i++) {
			double a = Math.PI * 2 * i / 5 + Math.PI / 2;
			k.bar(0, 0, 0, Math.cos(a) * s, Math.sin(a) * s, 0, s * 0.3, 0.002, 4);
		}

		k.end();
	}

	private static void knife(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN, 0xFFB87850).bev(-0.013, -0.008, -0.09, 0.013, 0.01, 0.01, 0.004, Kit.ALL).mat(CommonTiles.STEEL).quad(Kit.p(-0.01, 0.004, 0.01), Kit.p(0.01, 0.004, 0.01), Kit.p(0.004, 0.004, 0.1), Kit.p(-0.008, 0.004, 0.08), 0, 0, 0.3, 0.6).quad(Kit.p(-0.008, 0.004, 0.08), Kit.p(0.004, 0.004, 0.1), Kit.p(0.01, 0.004, 0.01), Kit.p(-0.01, 0.004, 0.01), 0, 0, 0.3, 0.6);
	}

	private static void openBook(Kit k) {
		k.mat(HomeTiles.BOOK_COVER, 0xFF6A4C70).box(-0.16, 0, -0.12, 0.16, 0.006, 0.12);

		for (int s = -1; s <= 1; s += 2) {
			int g = s;
			k.mat(OldquayTiles.PAPER_BOAT).surface(4, 1, (a, b) -> {
				double t = g < 0 ? 1 - a : a;
				return Kit.p(g * 0.15 * t, 0.008 + 0.028 * Math.sin(Math.PI * Math.sqrt(t)), -0.11 + 0.22 * b);
			});
		}
	}

	/** A folded boat, 0.16 long at size 1, its bows to +x. */
	static void paperBoat(Kit k, double s) {
		k.at(0, 0, 0).size(s).mat(OldquayTiles.PAPER_BOAT).both(true);

		for (int g = -1; g <= 1; g += 2) {
			k.quad(Kit.p(-0.095, 0.07, 0), Kit.p(-0.045, 0, 0), Kit.p(0, 0.0, g * 0.02), Kit.p(0, 0.045, g * 0.038), 0, 0, 0.5, 0.5).quad(Kit.p(0, 0.045, g * 0.038), Kit.p(0, 0, g * 0.02), Kit.p(0.045, 0, 0), Kit.p(0.095, 0.07, 0), 0.5, 0, 1, 0.5);
			k.quad(Kit.p(0, 0.1, 0), Kit.p(-0.05, 0.03, 0), Kit.p(0, 0.03, g * 0.02), Kit.p(0.05, 0.03, 0), 0, 0.5, 0.6, 1);
		}

		k.both(false).end();
	}
}
