package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.ImperialTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: what stands in the rooms of the customs fort: the soldiers' beds and lockers, their desks and guns, the cells, and what the customs left behind. */
final class FortRooms {
	private static final int DARK = 0xFF3A3E46;
	private static final int GREY = 0xFF9AA0A8;

	private FortRooms() {
	}

	static void init() {
		PropModels.add("fort_bunk", Kit.of(FortRooms::bunk));
		PropModels.add("fort_locker", Kit.of(FortRooms::locker));
		PropModels.add("fort_rack", Kit.of(FortRooms::rack));
		PropModels.add("fort_helmets", Kit.of(FortRooms::helmets));
		PropModels.add("fort_table", Kit.of(FortRooms::table));
		PropModels.add("fort_things", Kit.of(FortRooms::things));
		PropModels.add("fort_papers", Kit.of(FortRooms::papers));
		PropModels.add("fort_roster", Kit.of(FortRooms::roster));
		PropModels.add("fort_desk", Kit.of(FortRooms::desk));
		PropModels.add("fort_chair", Kit.of(FortRooms::chair));
		PropModels.add("fort_screen", Kit.of(FortRooms::screen));
		PropModels.add("fort_console", Kit.of(FortRooms::console));
		PropModels.add("fort_skimmer", Kit.of(FortRooms::skimmer));
		PropModels.add("fort_transformer", Kit.of(FortRooms::transformer));
		PropModels.add("fort_cradle", Kit.of(FortRooms::cradle));
		PropModels.add("fort_duct", Kit.of(FortRooms::duct));
		PropModels.add("fort_tray", Kit.of(FortRooms::tray));
		PropModels.add("fort_cot", Kit.of(FortRooms::cot));
		PropModels.add("fort_tally", Kit.of(FortRooms::tally));
		PropModels.add("fort_scratch", Kit.of(FortRooms::scratch));
		PropModels.add("fort_question", Kit.of(FortRooms::question));
		PropModels.add("fort_evidence", Kit.of(FortRooms::evidence));
		PropModels.add("fort_balance", Kit.of(FortRooms::balance));
		PropModels.add("fort_lens", Kit.of(FortRooms::lens));
		PropModels.add("fort_hammer", Kit.of(FortRooms::hammer));
	}

	// --- Where they sleep and eat --------------------------------------------------------------------

	/** Two beds over each other, the heads at -z; each bed belongs to somebody (six ways). */
	private static void bunk(Kit k) {
		int kind = k.kind(6);
		k.mat(ImperialTiles.ARMOUR, 0xFF7E848C);

		for (int i = 0; i < 4; i++) {
			double x = (i & 1) == 0 ? -0.47 : 0.47;
			double z = i < 2 ? -1.0 : 1.0;
			k.box(x - 0.03, 0, z - 0.03, x + 0.03, 2.0, z + 0.03);
		}

		for (int s = 0; s < 2; s++) {
			double y = s == 0 ? 0.24 : 1.24;
			k.mat(ImperialTiles.ARMOUR, 0xFF7E848C).box(-0.48, y, -1.0, 0.48, y + 0.07, 1.0);
			k.mat(CommonTiles.CANVAS, 0xFFC9CCD0).bev(-0.44, y + 0.07, -0.97, 0.44, y + 0.2, 0.97, 0.04);
			boolean made = kind != 2 || s == 1;
			int cloth = s == 0 ? k.pick(3, 0xFF6E7680, 0xFF7C6E66, 0xFF667068) : 0xFF6E7680;

			if (made) {
				k.mat(ImperialTiles.BLANKET, cloth).bev(-0.465, y + 0.06, -0.45, 0.465, y + 0.235, 0.985, 0.03);
				k.mat(CommonTiles.CANVAS, 0xFFE4E4E0).ball(0, y + 0.24, -0.74, 0.3, 0.08, 0.17, 8, 4, -90, 90);
			} else {
				k.mat(ImperialTiles.BLANKET, cloth).surface(6, 5, (a, b) -> Kit.p(-0.4 + a * 1.05, y + 0.24 + 0.09 * Math.abs(Math.sin(a * 7 + b * 5)) - (a > 0.85 ? (a - 0.85) * 1.6 : 0), 0.05 + b * 0.85), null, 0, 0, 1, 1);
				k.mat(CommonTiles.CANVAS, 0xFFE4E4E0).at(0.1, y + 0.25, -0.7, 30).ball(0, 0, 0, 0.3, 0.09, 0.17, 8, 4, -90, 90).end();
			}
		}

		// The ladder and what is one's own.
		k.mat(CommonTiles.STEEL).bar(0.52, 0.1, 0.45, 0.52, 1.5, 0.45, 0.02, 0.02, 5).bar(0.52, 0.1, 0.75, 0.52, 1.5, 0.75, 0.02, 0.02, 5);

		for (int i = 0; i < 4; i++) {
			k.bar(0.52, 0.3 + i * 0.3, 0.45, 0.52, 0.3 + i * 0.3, 0.75, 0.016, 0.016, 4);
		}

		// Head board with a picture, a lamp for reading.
		k.mat(ImperialTiles.ARMOUR, 0xFF6A7078).box(-0.45, 0.44, -1.02, 0.45, 1.05, -0.99).box(-0.45, 1.44, -1.02, 0.45, 1.98, -0.99);
		k.mat(ImperialTiles.LETTERS).quarter(kind % 4, -0.32, 0.6, 0.0, 0.98, -0.985).quarter((kind + 1) % 4, 0.05, 1.5, 0.33, 1.86, -0.985);

		if (kind == 1) {
			k.mat(CommonTiles.PAINT, 0xFFB05048).box(0.1, 0.475, 0.2, 0.34, 0.53, 0.5).mat(ImperialTiles.CARDS).onTop(-0.35, 0.1, 0.25, 0.7, 0.48, 0, 0, 1, 1);
		} else if (kind == 3) {
			// A pair of boots that shine.
			k.mat(CommonTiles.LEATHER, 0xFF24262A);

			for (int s = 0; s < 2; s++) {
				k.bev(-0.3 + s * 0.2, 0, 0.55, -0.16 + s * 0.2, 0.12, 0.9, 0.03, Kit.ALL).box(-0.29 + s * 0.2, 0.1, 0.55, -0.17 + s * 0.2, 0.36, 0.7);
			}
		} else if (kind == 4) {
			// A stuffed ray somebody sewed.
			k.mat(CommonTiles.BURLAP, 0xFF7FA0A8).at(0.05, 0.52, -0.3, 40).ball(0, 0, 0, 0.18, 0.05, 0.12, 8, 4, -90, 90).ball(-0.18, 0.0, 0.02, 0.1, 0.02, 0.05, 6, 3, -90, 90).ball(0.18, 0.0, 0.02, 0.1, 0.02, 0.05, 6, 3, -90, 90).rope(0, 0, 0.1, 0.02, -0.02, 0.34, 0.01, 0.012).end();
		} else if (kind == 5) {
			k.mat(CommonTiles.CANVAS_WORN, 0xFF80786A).bev(-0.38, 0, 0.3, 0.1, 0.22, 0.95, 0.06, Kit.ALL);
			k.mat(CommonTiles.ROPE).rope(0.48, 1.7, -0.9, 0.48, 1.7, 0.9, 0.18, 0.012).mat(CommonTiles.CANVAS_WORN, 0xFFB8B4AA).both(true).quad(Kit.p(0.49, 1.6, -0.5), Kit.p(0.5, 1.1, -0.48), Kit.p(0.5, 1.1, -0.05), Kit.p(0.49, 1.52, -0.05), 0, 0, 1, 1).both(false);
		}
	}

	/** Three lockers side by side; one may stand open. */
	private static void locker(Kit k) {
		int kind = k.kind(4);

		for (int i = 0; i < 3; i++) {
			double x = -0.5 + i * 0.5;
			boolean open = kind == 1 && i == 1;
			k.mat(ImperialTiles.ARMOUR, 0xFF7A8088).box(x - 0.25, 0.08, -0.5, x - 0.235, 2.0, -0.04).box(x + 0.235, 0.08, -0.5, x + 0.25, 2.0, -0.04).box(x - 0.25, 1.98, -0.5, x + 0.25, 2.0, -0.04).box(x - 0.25, 0.08, -0.5, x + 0.25, 0.12, -0.04).box(x - 0.235, 0.1, -0.5, x + 0.235, 1.98, -0.48);
			k.at(x - 0.235, 0, -0.045, open ? -105 : 0);
			k.mat(InteriorAtlas.STORY_LOCKER).onSouth(0, 0.12, 0.47, 1.98, 0.02, 0, 0, 1, 1).onNorth(0, 0.12, 0.47, 1.98, 0.0, 0, 0, 1, 1);

			if (kind == 2 && i == 0) {
				k.mat(ImperialTiles.LETTERS).quarter(1, 0.08, 1.2, 0.34, 1.52, 0.025);
			}

			k.end();

			if (open) {
				k.mat(CommonTiles.STEEL).bar(x - 0.24, 1.6, -0.3, x + 0.24, 1.6, -0.3, 0.012, 0.012, 5);
				k.mat(CommonTiles.LEATHER, 0xFF565A62).surface(4, 2, (a, b) -> Kit.p(x - 0.15 + a * 0.3, 1.6 - b * 0.9, -0.3 + 0.04 * Math.sin(a * 9)), null, 0, 0, 1, 1);
				k.mat(ImperialTiles.SHELL, 0xFFF2F2EE).ball(x, 1.82, -0.26, 0.13, 0.14, 0.14, 10, 6, -90, 90);
				k.mat(CommonTiles.PAINT, 0xFF9A7048).box(x - 0.12, 0.12, -0.38, x + 0.1, 0.34, -0.16);
			}
		}

		k.mat(ImperialTiles.ARMOUR_DARK).box(-0.75, 0, -0.48, 0.75, 0.08, -0.08);

		if (kind == 3) {
			k.mat(CommonTiles.CANVAS_WORN, 0xFF80786A).bev(-0.6, 2.0, -0.42, -0.05, 2.24, -0.1, 0.06, Kit.ALL);
		}
	}

	private static void rack(Kit k) {
		boolean empty = k.kind(3) == 2;
		k.mat(ImperialTiles.ARMOUR_DARK).box(-0.85, 0, -0.5, 0.85, 0.16, -0.12).box(-0.85, 0.16, -0.5, 0.85, 1.4, -0.45).box(-0.85, 0.16, -0.45, -0.8, 1.4, -0.2).box(0.8, 0.16, -0.45, 0.85, 1.4, -0.2);
		k.mat(ImperialTiles.RACK).onSouth(-0.8, 0.95, 0.8, 1.25, -0.4, 0, 0, 1, 0.25);
		k.mat(ImperialTiles.RIFLES).both(true).onSouth(-0.76, 0.16, empty ? 0.0 : 0.76, 1.34, -0.31, 0, 0, empty ? 0.5 : 1, 1).onSouth(-0.755, 0.165, empty ? 0.005 : 0.765, 1.345, -0.285, 0, 0, empty ? 0.5 : 1, 1).both(false);
		k.mat(CommonTiles.STEEL).bar(-0.8, 0.9, -0.2, 0.8, 0.9, -0.2, 0.02, 0.02, 5);
		k.mat(HarbourTiles.LENS_LIGHT, 0xFF80E09A).bright().box(0.7, 1.3, -0.2, 0.76, 1.34, -0.18).lit();
	}

	/** A shelf of helmets on a wall. */
	private static void helmets(Kit k) {
		k.mat(ImperialTiles.ARMOUR, 0xFF7A8088).box(-0.8, 0.0, -0.5, 0.8, 0.04, -0.1).box(-0.7, -0.2, -0.5, -0.66, 0.0, -0.2).box(0.66, -0.2, -0.5, 0.7, 0.0, -0.2);

		for (int i = 0; i < 4; i++) {
			double x = -0.57 + i * 0.38;

			if (k.r(i) < 0.18) {
				continue;
			}

			k.at(x, 0.19, -0.29, k.r(i + 5, -14, 14)).mat(ImperialTiles.SHELL, 0xFFF2F2EE).ball(0, 0, 0, 0.14, 0.15, 0.15, 10, 6, -90, 90);
			k.mat(CommonTiles.PAINT, 0xFF17191D).box(-0.1, -0.02, 0.1, 0.1, 0.03, 0.15).box(-0.05, -0.12, 0.09, 0.05, -0.06, 0.145).end();
		}
	}

	/** A steel mess table with two benches along x; what lies on it differs. */
	private static void table(Kit k) {
		int kind = k.kind(4);
		k.mat(ImperialTiles.ARMOUR, GREY).bev(-1.3, 0.72, -0.4, 1.3, 0.78, 0.4, 0.02, Kit.ALL);
		k.mat(ImperialTiles.ARMOUR_DARK);

		for (int s = -1; s <= 1; s += 2) {
			k.box(s * 1.0 - 0.04, 0, -0.06, s * 1.0 + 0.04, 0.72, 0.06).box(s * 1.0 - 0.05, 0.0, -0.8, s * 1.0 + 0.05, 0.05, 0.8).box(s - 0.03, 0.05, 0.7, s + 0.03, 0.4, 0.78).box(s - 0.03, 0.05, -0.78, s + 0.03, 0.4, -0.7);
		}

		k.mat(CommonTiles.BOARD_GREY, 0xFFB0A694).board(-1.2, 0.4, -0.9, 1.2, 0.45, -0.6).board(-1.2, 0.4, 0.6, 1.2, 0.45, 0.9);

		if (kind == 0) {
			k.mat(ImperialTiles.CARDS).onTop(-0.6, -0.36, 0.2, 0.36, 0.785, 0, 0, 1, 1);
			cup(k, 0.45, 0.785, 0.2, 0xFF8A4A3A);
			cup(k, -0.8, 0.785, -0.2, 0xFFD8D4C8);
		} else if (kind == 1) {
			for (int i = 0; i < 4; i++) {
				double x = -0.85 + i * 0.56;
				double z = (i & 1) == 0 ? 0.18 : -0.18;
				k.at(x, 0.78, z, k.r(i, -12, 12)).mat(CommonTiles.STEEL).bev(-0.2, 0, -0.13, 0.2, 0.03, 0.13, 0.02, Kit.ALL).mat(CommonTiles.GRAIN, 0xFFB89A60).ball(-0.08, 0.03, 0.02, 0.08, 0.03, 0.07, 7, 3, -90, 90).mat(CommonTiles.PAINT, 0xFF7A8E5A).ball(0.09, 0.03, -0.02, 0.06, 0.025, 0.06, 6, 3, -90, 90).end();
			}
		} else if (kind == 2) {
			// Somebody builds a ship of matchwood.
			k.at(-0.2, 0.86, 0, 25).mat(CommonTiles.WOOD_BROWN).surface(6, 3, (a, b) -> Kit.p((a - 0.5) * 0.5, -0.07 + 0.09 * Math.pow(Math.abs(b - 0.5) * 2, 2), (b - 0.5) * 0.16 * Math.sqrt(Math.max(0, 1 - Math.pow(Math.abs(a - 0.45) * 1.8, 2)))), null, 0, 0, 1, 1).bar(0, -0.05, 0, 0, 0.32, 0, 0.008, 0.006, 4).bar(-0.12, -0.05, 0, -0.12, 0.24, 0, 0.008, 0.006, 4);
			k.mat(CommonTiles.CANVAS, 0xFFE8E2D0).both(true).quad(Kit.p(0.01, 0.3, 0), Kit.p(0.01, 0.06, 0), Kit.p(0.2, 0.05, 0.03), Kit.p(0.2, 0.05, 0.03), 0, 0, 1, 1).both(false).end();
			k.mat(CommonTiles.SCRAP).heap(0.35, 0.78, 0.1, 0.16, 0.04, 0.12, 5, 0.6);
			cup(k, 0.7, 0.785, -0.15, 0xFF5A7A8A);
		} else {
			k.mat(ImperialTiles.LETTERS).at(0.1, 0.786, 0, 12, -90, 0).quarter(0, -0.2, -0.2, 0.15, 0.22, 0).end();
			cup(k, 0.5, 0.785, 0.15, 0xFFD8D4C8);
		}
	}

	private static void cup(Kit k, double x, double y, double z, int colour) {
		k.mat(CommonTiles.PAINT, colour).latheAt(x, y, z, 8, 0.045, 0, 0.05, 0.1, 0.04, 0.1, 0.035, 0.02);
	}

	/** Small things for a board or a table (eight ways): cups, a radio, cards, a plant in a helmet, a model ship, a mouth organ. */
	private static void things(Kit k) {
		switch (k.kind(8)) {
			case 0 -> {
				// A salt lily that grows in a helmet.
				k.at(0, 0.13, 0, 0, 180, 0).mat(ImperialTiles.SHELL, 0xFFE6E6E0).ball(0, 0, 0, 0.15, 0.15, 0.16, 10, 5, -20, 90).end();
				k.mat(CommonTiles.DIRT).disc(0, 0.16, 0, 0.13, 8, true).cross(CommonTiles.TUFT_GREEN, 0xFFFFFFFF, 0, 0.14, 0, 0.36, 0.4, 3, 20);
			}
			case 1 -> {
				k.mat(CommonTiles.PAINT, 0xFF6A7A6C).bev(-0.2, 0, -0.08, 0.2, 0.26, 0.08, 0.03, Kit.ALL).mat(CommonTiles.LOUVRE, 0xFF4C4E50).onSouth(-0.17, 0.05, 0.03, 0.22, 0.082, 0, 0, 1, 1).mat(CommonTiles.GAUGES).onSouth(0.05, 0.08, 0.17, 0.2, 0.082, 0, 0, 0.5, 0.5);
				k.mat(CommonTiles.STEEL).bar(0.16, 0.26, -0.04, 0.24, 0.62, -0.06, 0.006, 0.004, 4);
			}
			case 2 -> {
				k.mat(ImperialTiles.CARDS).onTop(-0.35, -0.3, 0.35, 0.3, 0.004, 0, 0, 1, 1);
				cup(k, 0.3, 0, -0.2, 0xFFD8D4C8);
			}
			case 3 -> {
				for (int i = 0; i < 4; i++) {
					cup(k, -0.24 + i * 0.16 + k.r(i, -0.03, 0.03), 0, k.r(i + 4, -0.12, 0.12), k.pick(i, 0xFFD8D4C8, 0xFF8A4A3A, 0xFF5A7A8A));
				}

				k.mat(CommonTiles.STEEL).latheAt(0.05, 0, -0.22, 10, 0.1, 0, 0.11, 0.16, 0.05, 0.22, 0.02, 0.24, 0, 0.25);
			}
			case 4 -> {
				k.mat(CommonTiles.LEATHER, 0xFF6A4034).box(-0.18, 0, -0.12, 0.1, 0.05, 0.1).at(-0.03, 0.05, 0, 18).mat(CommonTiles.PAINT, 0xFF3E566A).box(-0.14, 0, -0.1, 0.12, 0.04, 0.1).end();
				k.mat(CommonTiles.STEEL).at(0.24, 0.0, 0.05, 40).bev(-0.12, 0, -0.03, 0.12, 0.04, 0.03, 0.01, Kit.ALL).end();
			}
			case 5 -> {
				k.mat(CommonTiles.IRON).lathe(8, 0.09, 0, 0.09, 0.02, 0.02, 0.03, 0.02, 0.26).mat(CommonTiles.PAINT, 0xFF46564C).at(0, 0.28, 0.06, 0, 30, 0).lathe(8, 0.13, 0, 0.1, 0.08, 0.04, 0.12, 0, 0.12).end();
				k.mat(HarbourTiles.LENS_LIGHT, 0xFFFFE2B0).bright().ball(0, 0.25, 0.08, 0.05, 6, 3).lit();
				k.holo(CommonTiles.GLOW_SPOT, 0xFFD890, 110).onTop(-0.45, -0.35, 0.45, 0.55, 0.01, 0, 0, 1, 1).lit();
			}
			case 6 -> {
				// Dumb-bells.
				for (int i = 0; i < 2; i++) {
					double z = -0.15 + i * 0.3;
					k.mat(CommonTiles.IRON).bar(-0.18, 0.09, z, 0.18, 0.09, z, 0.018, 0.018, 5).at(-0.14, 0.09, z, 0, 0, 90).lathe(8, 0, 0, 0.09, 0, 0.09, 0.08, 0, 0.08).end().at(0.22, 0.09, z, 0, 0, 90).lathe(8, 0, 0, 0.09, 0, 0.09, 0.08, 0, 0.08).end();
				}
			}
			default -> {
				k.mat(CommonTiles.PAINT, 0xFFB09A50).lathe(8, 0.07, 0, 0.07, 0.2, 0.03, 0.24, 0.03, 0.3, 0, 0.3).latheAt(0.2, 0, 0.08, 8, 0.06, 0, 0.06, 0.16, 0.025, 0.2, 0.025, 0.25, 0, 0.25);
				cup(k, -0.16, 0, 0.1, 0xFFD8D4C8);
			}
		}
	}

	/** Letters and pictures pinned to a wall. */
	private static void papers(Kit k) {
		k.mat(ImperialTiles.LETTERS);
		int n = 2 + k.kind(3);

		for (int i = 0; i < n; i++) {
			k.at(-0.42 + i * 0.3 + k.r(i, -0.04, 0.04), k.r(i + 5, -0.16, 0.16), -0.49 + i * 0.002, 0, 0, k.r(i + 9, -9, 9)).quarter((i + k.v) % 4, -0.14, -0.18, 0.14, 0.18, 0).end();
		}
	}

	private static void roster(Kit k) {
		k.mat(ImperialTiles.ARMOUR_DARK).box(-0.85, -0.55, -0.5, 0.85, 0.6, -0.46);
		k.mat(ImperialTiles.ROSTER).onSouth(-0.78, -0.48, 0.78, 0.53, -0.455, 0, 0, 1, 1);
		k.mat(HarbourTiles.LENS_LIGHT, 0xFFDCEBFF).bright().box(-0.7, 0.6, -0.48, 0.7, 0.64, -0.36).lit();
	}

	// --- Where they work -----------------------------------------------------------------------------

	private static void desk(Kit k) {
		k.mat(ImperialTiles.ARMOUR, 0xFF6E747C).bev(-0.95, 0.7, -0.45, 0.95, 0.78, 0.35, 0.025, Kit.ALL);
		k.mat(ImperialTiles.ARMOUR_DARK).box(-0.92, 0, -0.42, -0.55, 0.7, 0.3).box(0.55, 0, -0.42, 0.92, 0.7, 0.3).box(-0.55, 0.2, -0.42, 0.55, 0.7, -0.38);
		k.mat(ImperialTiles.WHEEL, 0xFF8C929A).onNorth(-0.28, 0.3, 0.28, 0.66, -0.425, 0, 0.18, 1, 0.82);
		k.mat(InteriorAtlas.IMP_CONSOLE_TOP).onTop(-0.88, -0.4, -0.2, 0.28, 0.784, 0, 0, 1, 1);
		k.mat(CommonTiles.PAINT, 0xFFE4E2DA).at(0.3, 0.784, 0.02, 12).box(-0.12, 0, -0.17, 0.12, 0.012, 0.17).at(0.06, 0.012, 0.03, 20).box(-0.12, 0, -0.17, 0.12, 0.01, 0.17).end().end();
		k.at(-0.55, 0.78, -0.28, 0, -14, 0).mat(ImperialTiles.ARMOUR_DARK).box(-0.3, 0, -0.03, 0.3, 0.4, 0.0).mat(InteriorAtlas.IMP_SCREEN_TEXT_GLOW).bright().onSouth(-0.27, 0.03, 0.27, 0.37, 0.004, 0, 0, 1, 1).lit().end();
		cup(k, 0.75, 0.784, -0.2, 0xFFD8D4C8);
	}

	private static void chair(Kit k) {
		k.mat(CommonTiles.IRON).lathe(10, 0.24, 0, 0.22, 0.04, 0.04, 0.08, 0.04, 0.38);
		k.mat(InteriorAtlas.IMP_CHAIR).bev(-0.25, 0.38, -0.25, 0.25, 0.47, 0.25, 0.04, Kit.ALL).at(0, 0.47, -0.22, 0, -9, 0).bev(-0.23, 0.06, -0.05, 0.23, 0.72, 0.03, 0.04, Kit.ALL).end();
		k.mat(CommonTiles.IRON).bar(0, 0.42, -0.2, 0, 0.6, -0.26, 0.025, 0.025, 5);
	}

	/** A wall screen 1.8 x 1.1 (four pictures). */
	private static void screen(Kit k) {
		int tile = k.pick(2, InteriorAtlas.IMP_SCREEN_TACTICAL_GLOW, InteriorAtlas.IMP_SCREEN_RADAR_GLOW, InteriorAtlas.IMP_SCREEN_TEXT_GLOW);
		k.mat(ImperialTiles.ARMOUR_DARK).bev(-0.95, -0.6, -0.5, 0.95, 0.6, -0.42, 0.03, Kit.SIDES | Kit.UP | Kit.DOWN);
		k.mat(CommonTiles.PAINT, 0xFF0A0E14).onSouth(-0.88, -0.53, 0.88, 0.53, -0.415, 0, 0, 1, 1);
		k.mat(tile).bright().onSouth(-0.86, -0.51, 0.86, 0.51, -0.41, 0, 0, 1, 1).lit();
		k.mat(CommonTiles.CABLES).soft(0.03, 5, 0.6, -0.6, -0.46, 0.62, -0.9, -0.46, 0.5, -1.3, -0.46);
	}

	/** A desk of switches 2 wide, its back to -z, screens leaning. */
	private static void console(Kit k) {
		k.mat(InteriorAtlas.IMP_CONSOLE).box(-1.0, 0, -0.5, 1.0, 0.75, 0.05);
		k.mat(ImperialTiles.ARMOUR_DARK).box(-1.02, 0.0, -0.5, -0.96, 0.95, 0.25).box(0.96, 0.0, -0.5, 1.02, 0.95, 0.25);
		k.mat(InteriorAtlas.IMP_CONSOLE_TOP).quad(Kit.p(-0.96, 0.95, -0.2), Kit.p(-0.96, 0.75, 0.25), Kit.p(0.96, 0.75, 0.25), Kit.p(0.96, 0.95, -0.2), 0, 0, 1, 1);
		k.mat(InteriorAtlas.IMP_CONSOLE_GLOW).bright().quad(Kit.p(-0.96, 0.956, -0.2), Kit.p(-0.96, 0.756, 0.253), Kit.p(0.96, 0.756, 0.253), Kit.p(0.96, 0.956, -0.2), 0, 0, 1, 1).lit();
		k.mat(ImperialTiles.ARMOUR_DARK).box(-1.0, 0.75, -0.5, 1.0, 1.55, -0.38).box(-0.96, 0.7, 0.2, 0.96, 0.76, 0.25);

		for (int i = 0; i < 2; i++) {
			int tile = k.pick(i, InteriorAtlas.IMP_SCREEN_RADAR_GLOW, InteriorAtlas.IMP_SCREEN_TEXT_GLOW, InteriorAtlas.IMP_SCREEN_TACTICAL_GLOW);
			k.mat(CommonTiles.PAINT, 0xFF0A0E14).onSouth(-0.92 + i * 0.94, 1.0, -0.04 + i * 0.94, 1.5, -0.375, 0, 0, 1, 1);
			k.mat(tile).bright().onSouth(-0.9 + i * 0.94, 1.02, -0.06 + i * 0.94, 1.48, -0.37, 0, 0, 1, 1).lit();
		}
	}

	/** A patrol skimmer: a saddle on two lifting vanes. */
	private static void skimmer(Kit k) {
		boolean open = k.kind(2) == 1;
		k.mat(ImperialTiles.ARMOUR, 0xFFA2A8B0).at(0, 0.55, 0, 0, 90, 0).lathe(10, 0, -1.0, 0.18, -0.9, 0.26, -0.4, 0.24, 0.3, 0.14, 0.9, 0.05, 1.05, 0, 1.05).end();
		k.mat(CommonTiles.LEATHER, 0xFF2E3036).bev(-0.17, 0.72, -0.65, 0.17, 0.86, 0.1, 0.05, Kit.ALL);
		k.mat(ImperialTiles.ARMOUR_DARK);

		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 0.42, 0.34, 0.1, 0, 0, s * 18).bev(-0.05, -0.12, -0.9, 0.05, 0.12, 0.95, 0.03, Kit.ALL).end().beam(s * 0.2, 0.5, -0.3, s * 0.4, 0.38, -0.3, 0.08, 0.08).beam(s * 0.2, 0.5, 0.4, s * 0.4, 0.38, 0.4, 0.08, 0.08);
			k.bar(0, 0.85, 0.42, s * 0.36, 0.98, 0.32, 0.02, 0.02, 5);
		}

		k.bar(0, 0.68, 0.36, 0, 0.87, 0.42, 0.035, 0.028, 6);
		k.box(-0.32, 0, -0.75, 0.32, 0.06, -0.65).box(-0.32, 0, 0.65, 0.32, 0.06, 0.75).box(-0.04, 0.06, -0.73, 0.04, 0.4, -0.67).box(-0.04, 0.06, 0.67, 0.04, 0.42, 0.73);

		if (open) {
			k.mat(CommonTiles.MACHINE).box(-0.16, 0.62, 0.15, 0.16, 0.8, 0.55);
			k.mat(CommonTiles.SCRAP).heap(0.65, 0, 0.3, 0.25, 0.1, 0.2, 4, 0.7).mat(CommonTiles.CABLES).soft(0.02, 4, 0.1, 0.75, 0.4, 0.3, 0.5, 0.5, 0.5, 0.05, 0.4, 0.7, 0.04, 0.2);
		} else {
			k.mat(HarbourTiles.LENS_LIGHT, 0xFFDCEBFF).bright().onSouth(-0.08, 0.48, 0.08, 0.62, 1.055, 0, 0, 1, 1).lit();
		}
	}

	/** The box that hums: ribs, three porcelain horns with copper between them. */
	private static void transformer(Kit k) {
		k.mat(ImperialTiles.ARMOUR, 0xFF7A8078).bev(-0.8, 0.12, -0.55, 0.8, 1.5, 0.55, 0.04, Kit.ALL);
		k.mat(ImperialTiles.ARMOUR_DARK).box(-1.0, 0, -0.7, 1.0, 0.12, 0.7);

		for (int i = 0; i < 7; i++) {
			double x = -0.66 + i * 0.22;
			k.box(x - 0.03, 0.22, 0.55, x + 0.03, 1.4, 0.76).box(x - 0.03, 0.22, -0.76, x + 0.03, 1.4, -0.55);
		}

		for (int i = 0; i < 3; i++) {
			double x = -0.5 + i * 0.5;
			k.mat(ImperialTiles.CERAMIC).latheAt(x, 1.5, 0, 10, 0.12, 0, 0.14, 0.06, 0.09, 0.1, 0.13, 0.16, 0.08, 0.2, 0.12, 0.26, 0.07, 0.32, 0.1, 0.38, 0.05, 0.44);
			k.mat(CommonTiles.PAINT, 0xFFB08040).ball(x, 1.98, 0, 0.06, 6, 4);
		}

		k.bar(-0.5, 1.98, 0, 0.5, 1.98, 0, 0.018, 0.018, 5);
		k.mat(CommonTiles.HAZARD).onSouth(-0.8, 1.42, 0.8, 1.5, 0.553, 0, 0, 1, 0.1);
		k.mat(CommonTiles.CABLES).soft(0.07, 6, 0.8, 0.5, 0, 1.05, 0.4, 0, 1.2, 0.07, 0.1, 1.5, 0.06, 0.1);
		k.mat(HarbourTiles.LENS_LIGHT, 0xFFFFB050).bright().box(0.6, 1.25, 0.76, 0.68, 1.31, 0.78).lit();
	}

	/** Where a watching droid sleeps: a round bed in a steel frame, arms that hold it; every other one is empty. */
	private static void cradle(Kit k) {
		boolean full = k.kind(2) == 0;
		k.mat(ImperialTiles.ARMOUR_DARK).lathe(12, 0.62, 0, 0.62, 0.1, 0.4, 0.2, 0.34, 0.5, 0.46, 0.58, 0.42, 0.6, 0.2, 0.52, 0, 0.52);
		k.box(-0.5, 0, -0.65, 0.5, 2.0, -0.55);
		k.mat(ImperialTiles.ARMOUR, 0xFF8A9098).beam(-0.4, 1.5, -0.55, -0.42, 1.1, 0.05, 0.07, 0.07).beam(0.4, 1.5, -0.55, 0.42, 1.1, 0.05, 0.07, 0.07);
		k.mat(CommonTiles.CABLES).soft(0.03, 5, 0.15, 1.85, -0.54, 0.2, 1.6, -0.3, 0.1, 1.3, -0.1);
		k.mat(HarbourTiles.LENS_LIGHT, full ? 0xFFFF5A40 : 0xFF6AD08A).bright().box(-0.4, 1.8, -0.55, -0.32, 1.88, -0.53).lit();
		k.mat(CommonTiles.SWITCHES).onSouth(-0.2, 1.65, 0.05, 1.9, -0.545, 0, 0, 1, 1);

		if (full) {
			k.mat(CommonTiles.PAINT, 0xFF24262C).ball(0, 0.95, 0, 0.36, 0.34, 0.36, 12, 6, -90, 90);
			k.mat(CommonTiles.STEEL).hoop(0, 0.95, 0, 0.37, 0.03, 12, 4, 1);
			k.mat(CommonTiles.LAMP_DEAD, 0xFF5A2020).ball(0.08, 1.02, 0.32, 0.08, 8, 4).ball(-0.12, 0.98, 0.33, 0.045, 6, 3);
			k.mat(CommonTiles.IRON).bar(0.1, 1.25, 0, 0.12, 1.55, -0.02, 0.008, 0.006, 4).bar(-0.16, 0.65, 0.1, -0.2, 0.5, 0.2, 0.015, 0.01, 4);
		}
	}

	/** An air duct under a ceiling, 2 long along x, its hangers 0.4 up. */
	private static void duct(Kit k) {
		k.mat(CommonTiles.CORRUGATED, 0xFFAAB0B6).bev(-1, -0.3, -0.32, 1, 0.24, 0.32, 0.05, Kit.ALL);
		k.mat(ImperialTiles.ARMOUR_DARK).box(-1, -0.33, -0.35, -0.93, 0.27, 0.35).box(-0.03, -0.32, -0.34, 0.03, 0.26, 0.34);
		k.mat(CommonTiles.STEEL).bar(-0.5, 0.24, 0, -0.5, 0.62, 0, 0.012, 0.012, 4).bar(0.5, 0.24, 0, 0.5, 0.62, 0, 0.012, 0.012, 4);

		if (k.kind(2) == 0) {
			k.mat(CommonTiles.LOUVRE, 0xFF70757C).onSouth(0.2, -0.2, 0.8, 0.14, 0.325, 0, 0, 1, 1);
		}
	}

	/** A tray of cables under a ceiling, 2 long along x. */
	private static void tray(Kit k) {
		k.mat(CommonTiles.GRATE).both(true).onTop(-1, -0.25, 1, 0.25, 0, 0, 0, 1, 0.25).both(false);
		k.mat(CommonTiles.STEEL).box(-1, 0, -0.27, 1, 0.08, -0.25).box(-1, 0, 0.25, 1, 0.08, 0.27);

		for (int s = -1; s <= 1; s += 2) {
			// (The rods go up to the ceiling.)
			k.bar(0, 0, s * 0.26, 0, 0.6 + k.reach(0, 0.59, s * 0.26, 0, 1, 0, 6), s * 0.26, 0.01, 0.01, 4);
		}

		k.mat(CommonTiles.CABLES);

		for (int i = 0; i < 4; i++) {
			double z = -0.17 + i * 0.11;
			k.soft(0.035, 5, -1, 0.05, z, -0.3, 0.06 + 0.03 * k.r(i), z + 0.03, 0.4, 0.05, z - 0.02, 1, 0.05, z);
		}
	}

	// --- The cells and what the customs left -----------------------------------------------------------

	/** A plank bed on two chains, its long side at the wall. */
	private static void cot(Kit k) {
		int kind = k.kind(3);
		k.mat(CommonTiles.BOARD_GREY, 0xFFA09684).board(-1.0, 0.36, -0.5, 1.0, 0.42, -0.08).board(-1.0, 0.36, -0.07, 1.0, 0.42, 0.33);
		k.mat(CommonTiles.IRON).bar(-0.9, 0.4, 0.3, -0.9, 1.1, -0.48, 0.015, 0.015, 4).bar(0.9, 0.4, 0.3, 0.9, 1.1, -0.48, 0.015, 0.015, 4).box(-0.95, 1.05, -0.5, -0.85, 1.15, -0.46).box(0.85, 1.05, -0.5, 0.95, 1.15, -0.46);

		if (kind == 0) {
			k.mat(ImperialTiles.BLANKET, 0xFF7A7468).bev(-0.95, 0.42, -0.46, 0.4, 0.47, 0.3, 0.02).surface(5, 2, (a, b) -> Kit.p(-0.95 + a * 1.3, 0.47 - b * 0.34, 0.3 + 0.03 * Math.sin(a * 9) + 0.02 * b), null, 0, 0, 1, 0.4);
			k.mat(CommonTiles.BURLAP).ball(0.68, 0.47, -0.08, 0.2, 0.07, 0.26, 8, 4, -90, 90);
		} else if (kind == 1) {
			k.mat(ImperialTiles.BLANKET, 0xFF6C7078).at(0.6, 0.42, -0.1, 6).bev(-0.25, 0, -0.3, 0.25, 0.14, 0.3, 0.04, Kit.ALL).end();
		} else {
			k.mat(CommonTiles.TUFT, 0xFFD8C890).heap(-0.2, 0.42, -0.1, 0.7, 0.08, 0.3, 2, 0.6);
		}
	}

	private static void tally(Kit k) {
		double s = 0.7 + 0.12 * k.kind(4);
		k.mat(ImperialTiles.TALLY, k.v >= 4 ? 0xFF2E2A26 : 0xFFF0EADC).onSouth(-s, -s * 0.7, s, s * 0.7, -0.492, 0, 0, 1, 0.7);
	}

	/** One of eight things scratched into a wall (variant 0..7). */
	private static void scratch(Kit k) {
		int i = k.kind(8);
		k.mat(i < 4 ? ImperialTiles.SCRATCH_A : ImperialTiles.SCRATCH_B, 0xFFF0EADC).quarter(i % 4, -0.55, -0.5, 0.55, 0.6, -0.492);
	}

	/** A steel chair with straps under a ring of lamps; the needles were left on a tray. */
	private static void question(Kit k) {
		k.mat(ImperialTiles.ARMOUR_DARK).lathe(12, 0.5, 0, 0.5, 0.08, 0.14, 0.14, 0.12, 0.42);
		k.mat(ImperialTiles.ARMOUR, 0xFF8A9098).bev(-0.32, 0.42, -0.32, 0.32, 0.52, 0.4, 0.04, Kit.ALL).at(0, 0.5, -0.32, 0, -16, 0).bev(-0.3, 0, -0.06, 0.3, 1.1, 0.04, 0.04, Kit.ALL).end();
		k.at(0, 0.44, 0.4, 0, 50, 0).bev(-0.28, -0.05, 0, 0.28, 0.02, 0.55, 0.03, Kit.ALL).end();

		for (int s = -1; s <= 1; s += 2) {
			k.mat(ImperialTiles.ARMOUR_DARK).box(s * 0.36 - 0.05, 0.7, -0.35, s * 0.36 + 0.05, 0.76, 0.3).box(s * 0.36 - 0.03, 0.5, 0.0, s * 0.36 + 0.03, 0.7, 0.08);
			k.mat(CommonTiles.LEATHER, 0xFF4A3028).box(s * 0.36 - 0.07, 0.74, 0.08, s * 0.36 + 0.07, 0.8, 0.16);
		}

		k.mat(ImperialTiles.ARMOUR_DARK).beam(0.5, 0, -0.6, 0.5, 2.3, -0.6, 0.08, 0.08).beam(0.5, 2.3, -0.6, 0, 2.35, 0.05, 0.07, 0.07).hoop(0, 2.25, 0.1, 0.34, 0.04, 14, 5, 1);
		k.mat(HarbourTiles.LENS_LIGHT, 0xFFDCEBFF).bright();

		for (int i = 0; i < 6; i++) {
			double a = Math.PI / 3 * i;
			k.box(Math.cos(a) * 0.34 - 0.05, 2.19, 0.1 + Math.sin(a) * 0.34 - 0.05, Math.cos(a) * 0.34 + 0.05, 2.215, 0.1 + Math.sin(a) * 0.34 + 0.05, Kit.DOWN | Kit.SIDES);
		}

		k.lit().holo(CommonTiles.GLOW_SPOT, 0xDCEBFF, 90).onTop(-1.3, -1.2, 1.3, 1.4, 0.02, 0, 0, 1, 1).lit();
		k.mat(CommonTiles.STEEL).at(0.95, 0, 0.1, 15).lathe(8, 0.2, 0, 0.18, 0.03, 0.03, 0.05, 0.03, 0.85).box(-0.26, 0.85, -0.17, 0.26, 0.88, 0.17).bar(-0.15, 0.89, -0.05, 0.1, 0.89, 0.06, 0.012, 0.004, 4).bar(-0.1, 0.89, 0.08, 0.14, 0.89, -0.02, 0.012, 0.004, 4).end();
	}

	/** Shelves of tagged boxes: what was taken off people. */
	private static void evidence(Kit k) {
		k.mat(CommonTiles.IRON);

		for (int s = -1; s <= 1; s += 2) {
			k.box(s * 0.93 - 0.02, 0, -0.5, s * 0.93 + 0.02, 2.0, -0.46).box(s * 0.93 - 0.02, 0, -0.08, s * 0.93 + 0.02, 2.0, -0.04);
		}

		for (int row = 0; row < 4; row++) {
			double y = 0.12 + row * 0.5;
			k.mat(ImperialTiles.ARMOUR, 0xFF7A8088).box(-0.95, y, -0.5, 0.95, y + 0.03, -0.04);
			double x = -0.88;
			int i = row * 7;

			while (x < 0.6) {
				double w = k.r(i, 0.2, 0.42);
				double h = k.r(i + 40, 0.14, 0.38);
				int what = (int) (k.r(i + 80) * 6);

				if (what == 0) {
					k.mat(CommonTiles.BURLAP, 0xFFA89878).ball(x + w / 2, y + 0.03, -0.27, w / 2, h * 0.8, 0.16, 8, 4, 0, 90);
				} else if (what == 1) {
					k.mat(CommonTiles.WOOD_BROWN).box(x, y + 0.03, -0.44, x + w, y + 0.03 + h, -0.12).mat(HarbourTiles.BRONZE).box(x + w / 2 - 0.03, y + 0.02 + h * 0.5, -0.12, x + w / 2 + 0.03, y + 0.1 + h * 0.5, -0.11);
				} else if (what != 2) {
					k.mat(CommonTiles.PAINT_PANEL, k.pick(i + 3, 0xFF6C7278, 0xFF7C6E5C, 0xFF5C6E6A)).box(x, y + 0.03, -0.45, x + w, y + 0.03 + h, -0.1);
				}

				if (what != 2) {
					k.mat(CommonTiles.PAINT, 0xFFE8E2C8).onSouth(x + w * 0.3, y + 0.08, x + w * 0.7, y + 0.16, -0.095, 0, 0, 1, 1);
				}

				x += w + 0.05;
				i++;
			}
		}
	}

	/** The customs' great scales: bronze pans on chains, one lower than the other. */
	private static void balance(Kit k) {
		k.mat(CommonTiles.ROCK, 0xFFD8CCB2).bev(-0.42, 0, -0.42, 0.42, 0.24, 0.42, 0.05);
		k.mat(HarbourTiles.BRONZE).lathe(12, 0.2, 0.24, 0.16, 0.34, 0.07, 0.42, 0.06, 1.9, 0.12, 1.98, 0.05, 2.06, 0.06, 2.2, 0, 2.28);
		k.at(0, 2.0, 0, 0, 0, 8).bar(-1.05, 0, 0, 1.05, 0, 0, 0.035, 0.035, 6).ball(-1.05, 0, 0, 0.06, 6, 4).ball(1.05, 0, 0, 0.06, 6, 4).end();

		for (int s = -1; s <= 1; s += 2) {
			double x = s * 1.04;
			double y = 2.0 + s * 0.146;
			k.mat(HarbourTiles.BRONZE).latheAt(x, y - 1.2, 0, 12, 0, 0, 0.2, 0.02, 0.34, 0.1, 0.36, 0.14, 0.32, 0.11, 0.18, 0.05, 0, 0.04);
			k.mat(CommonTiles.IRON);

			for (int i = 0; i < 3; i++) {
				double a = Math.PI * 2 / 3 * i;
				k.bar(x, y, 0, x + Math.cos(a) * 0.33, y - 1.08, Math.sin(a) * 0.33, 0.01, 0.01, 4);
			}
		}

		k.mat(CommonTiles.SALT_CRUST).heap(-1.04, 0.72, 0, 0.2, 0.12, 0.2, 3, 0.4);
	}

	/** A third of the old light's lens in its bronze frame. */
	private static void lens(Kit k) {
		k.mat(HarbourTiles.BRONZE).lathe(16, 0.8, 0, 0.8, 0.12, 0.7, 0.2, 0.55, 0.22, 0, 0.22);

		for (int i = 0; i <= 3; i++) {
			double a = Math.toRadians(-160 + i * 50);
			double x = Math.cos(a) * 0.68;
			double z = Math.sin(a) * 0.68;
			k.bar(x, 0.2, z, x * 1.02, 1.0, z * 1.02, 0.03, 0.03, 5).bar(x * 1.02, 1.0, z * 1.02, x * 0.8, 1.85, z * 0.8, 0.03, 0.03, 5);
		}

		k.glass(ImperialTiles.FRESNEL, 0xD8FFF0, 200).both(true);
		k.latheArc(9, -160, -10, 0.6, 0.24, 0.68, 0.6, 0.7, 1.0, 0.67, 1.4, 0.54, 1.8).both(false).lit();
		k.mat(CommonTiles.LAMP_DEAD).latheAt(0, 0.2, 0, 8, 0.12, 0, 0.1, 0.4, 0.14, 0.5, 0.14, 0.85, 0.05, 0.95, 0, 0.95);
	}

	/** A rest for a hammer as heavy as a man: the hammer is out, its shape is worn into the felt; a spare head stands beside it. */
	private static void hammer(Kit k) {
		k.mat(ImperialTiles.ARMOUR_DARK).box(-0.8, 0, -0.5, 0.8, 0.12, -0.05).box(-0.8, 0.12, -0.5, 0.8, 1.7, -0.42);
		k.mat(CommonTiles.PAINT, 0xFF5A2428).box(-0.7, 0.2, -0.42, 0.7, 1.6, -0.4);
		k.mat(CommonTiles.PAINT, 0xFF3A1418).box(-0.36, 1.1, -0.4, 0.36, 1.45, -0.395).box(-0.05, 0.3, -0.4, 0.05, 1.1, -0.395);
		k.mat(HarbourTiles.BRONZE).box(-0.15, 0.95, -0.4, -0.09, 1.02, -0.2).box(0.09, 0.95, -0.4, 0.15, 1.02, -0.2);
		k.mat(ImperialTiles.ARMOUR, 0xFF9AA0A8).at(0.45, 0.12, -0.22, 12).bev(-0.3, 0, -0.17, 0.3, 0.32, 0.17, 0.05, Kit.ALL).mat(ImperialTiles.WINDING).box(-0.12, -0.005, -0.18, 0.12, 0.33, 0.18).end();
		k.mat(HarbourTiles.LENS_LIGHT, 0xFFDCEBFF).bright().box(-0.6, 1.64, -0.42, 0.6, 1.68, -0.34).lit();
	}
}
