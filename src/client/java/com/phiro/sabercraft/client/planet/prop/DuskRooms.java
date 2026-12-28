package com.phiro.sabercraft.client.planet.prop;

import static com.phiro.sabercraft.client.planet.prop.StationDuskModels.DARK;
import static com.phiro.sabercraft.client.planet.prop.StationDuskModels.STONE;
import static com.phiro.sabercraft.client.planet.prop.StationDuskModels.TEAL;
import static com.phiro.sabercraft.client.planet.prop.StationDuskModels.WHITE;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.ImperialTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: the furniture of the station on the ridge: everything round, soft and kind, so that nobody asks. */
final class DuskRooms {
	/** Soft dyes: sage, rose, sand, sky. */
	private static final int[] SOFT = {0xFFA8C2AE, 0xFFDDB4AA, 0xFFE4D2AC, 0xFFAFC8D6};
	private static final int WARM = 0xFFFFE9C8;
	private static final int RED = 0xFFFF4632;

	private DuskRooms() {
	}

	static void init() {
		PropModels.add("dusk_bed", Kit.of(DuskRooms::bed));
		PropModels.add("dusk_halo", Kit.of(DuskRooms::halo));
		PropModels.add("dusk_monitor", Kit.of(DuskRooms::monitor));
		PropModels.add("dusk_curtain", Kit.of(DuskRooms::curtain));
		PropModels.add("dusk_sofa", Kit.of(DuskRooms::sofa));
		PropModels.add("dusk_seat", Kit.of(DuskRooms::seat));
		PropModels.add("dusk_pouf", Kit.of(DuskRooms::pouf));
		PropModels.add("dusk_low_table", Kit.of(DuskRooms::lowTable));
		PropModels.add("dusk_reception", Kit.of(DuskRooms::reception));
		PropModels.add("dusk_plant", Kit.of(DuskRooms::plant));
		PropModels.add("dusk_case", Kit.of(DuskRooms::plantCase));
		PropModels.add("dusk_tree", Kit.of(DuskRooms::tree));
		PropModels.add("dusk_bush", Kit.of(DuskRooms::bush));
		PropModels.add("dusk_lamp", Kit.of(DuskRooms::lamp));
		PropModels.add("dusk_ceiling", Kit.of(k -> ceiling(k, true)));
		PropModels.add("dusk_ceiling_red", Kit.of(k -> ceiling(k, true, RED)));
		PropModels.add("dusk_sconce_red", Kit.of(k -> sconce(k, true, RED)));
		PropModels.add("dusk_ceiling_off", Kit.of(k -> ceiling(k, false)));
		PropModels.add("dusk_sconce", Kit.of(k -> sconce(k, true)));
		PropModels.add("dusk_sconce_off", Kit.of(k -> sconce(k, false)));
		PropModels.add("dusk_mural", Kit.of(DuskRooms::mural));
		PropModels.add("dusk_hands", Kit.of(DuskRooms::hands));
		PropModels.add("dusk_chart", Kit.of(DuskRooms::chart));
		PropModels.add("dusk_picto", Kit.of(DuskRooms::picto));
		PropModels.add("dusk_line", Kit.of(DuskRooms::line));
		PropModels.add("dusk_line_arc", Kit.of(DuskRooms::lineArc));
		PropModels.add("dusk_rug", Kit.of(DuskRooms::rug));
		PropModels.add("dusk_slippers", Kit.of(DuskRooms::slippers));
		PropModels.add("dusk_gowns", Kit.of(DuskRooms::gowns));
		PropModels.add("dusk_wheelchair", Kit.of(DuskRooms::wheelchair));
		PropModels.add("dusk_trolley", Kit.of(DuskRooms::trolley));
		PropModels.add("dusk_bench", Kit.of(DuskRooms::bench));
		PropModels.add("dusk_tank", Kit.of(DuskRooms::tank));
		PropModels.add("dusk_treatment", Kit.of(DuskRooms::treatment));
		PropModels.add("dusk_drawers", Kit.of(DuskRooms::drawers));
		PropModels.add("dusk_reading", Kit.of(DuskRooms::reading));
		PropModels.add("dusk_canteen", Kit.of(DuskRooms::canteen));
		PropModels.add("dusk_chair", Kit.of(DuskRooms::chair));
		PropModels.add("dusk_counter", Kit.of(DuskRooms::counter));
		PropModels.add("dusk_pod", Kit.of(DuskRooms::pod));
		PropModels.add("dusk_lockers", Kit.of(DuskRooms::lockers));
		PropModels.add("dusk_washer", Kit.of(DuskRooms::washer));
		PropModels.add("dusk_basket", Kit.of(DuskRooms::basket));
		PropModels.add("dusk_sheets", Kit.of(DuskRooms::sheets));
		PropModels.add("dusk_console", Kit.of(DuskRooms::console));
		PropModels.add("dusk_waves", Kit.of(DuskRooms::waves));
		PropModels.add("dusk_model", Kit.of(DuskRooms::model));
		PropModels.add("dusk_tea_table", Kit.of(DuskRooms::teaTable));
		PropModels.add("dusk_tea_chair", Kit.of(DuskRooms::teaChair));
		PropModels.add("dusk_toys", Kit.of(DuskRooms::toys));
		PropModels.add("dusk_kids_table", Kit.of(DuskRooms::kidsTable));
		PropModels.add("dusk_rocker", Kit.of(DuskRooms::rocker));
		PropModels.add("dusk_cot", Kit.of(DuskRooms::cot));
	}

	private static int soft(Kit k, int i) {
		return k.pick(i, SOFT);
	}

	// --- The ward ------------------------------------------------------------------------------------

	/** A bed, its head at -z: 0 made, 1 slept in, 2 turned back for somebody, 3 made with a toy, 4 with soft straps, 5 stripped. */
	private static void bed(Kit k) {
		int kind = k.kind(6);
		k.mat(ImperialTiles.SHELL, STONE).lathe(12, 0.34, 0, 0.34, 0.05, 0.12, 0.12, 0.12, 0.34);
		k.mat(ImperialTiles.SHELL, WHITE).bev(-0.56, 0.3, -1.1, 0.56, 0.46, 1.1, 0.07, Kit.ALL);
		// The head: a white shell with a light in it; low sides so that nobody falls.
		k.at(0, 0.36, -1.1, 0, -7, 0).bev(-0.62, 0, -0.1, 0.62, 0.95, 0.04, 0.05, Kit.ALL);
		k.mat(ImperialTiles.SOFT_LAMP, WARM).bright().box(-0.44, 0.78, 0.035, 0.44, 0.83, 0.05).lit().end();
		k.mat(ImperialTiles.SHELL, WHITE).bev(-0.6, 0.4, -0.75, -0.54, 0.72, 0.05, 0.03, Kit.ALL).bev(0.54, 0.4, -0.75, 0.6, 0.72, 0.05, 0.03, Kit.ALL);
		k.mat(CommonTiles.CANVAS, 0xFFF0F0EC).bev(-0.5, 0.44, -1.02, 0.5, 0.6, 1.02, 0.06);

		if (kind != 5) {
			k.mat(CommonTiles.CANVAS, 0xFFFCFCF8).ball(0, 0.63, -0.78, 0.36, 0.09, 0.2, 10, 5, -90, 90);
		}

		int cloth = soft(k, 1);

		if (kind == 0 || kind == 3 || kind == 4) {
			k.mat(ImperialTiles.SEAT_CLOTH, cloth).bev(-0.53, 0.42, -0.42, 0.53, 0.64, 1.05, 0.05);
			k.mat(CommonTiles.CANVAS, 0xFFFCFCF8).bev(-0.535, 0.5, -0.52, 0.535, 0.645, -0.3, 0.03);
		} else if (kind == 1) {
			k.mat(ImperialTiles.SEAT_CLOTH, cloth).surface(8, 7, (a, b) -> Kit.p(-0.56 + a * 1.14, 0.63 + 0.09 * Math.abs(Math.sin(a * 8.0 + b * 4.0)) - (a > 0.86 ? (a - 0.86) * 2.2 : 0.0), -0.1 + b * 1.15));
		} else if (kind == 2) {
			k.mat(ImperialTiles.SEAT_CLOTH, cloth).bev(-0.53, 0.42, 0.1, 0.53, 0.64, 1.05, 0.05);
			k.at(0.1, 0.64, 0.12, 0, 0, 0).mat(CommonTiles.CANVAS, 0xFFFCFCF8).bev(-0.6, 0, -0.1, 0.42, 0.06, 0.36, 0.025, Kit.ALL).end();
		}

		if (kind == 3) {
			ray(k, 0.22, 0.7, -0.5, 0.5, 0xFF8FA8B4);
		} else if (kind == 4) {
			k.mat(CommonTiles.CANVAS, 0xFFE8E4D8);

			for (int i = 0; i < 3; i++) {
				k.bev(-0.545, 0.42, -0.2 + i * 0.45, 0.545, 0.655, -0.1 + i * 0.45, 0.03);
			}

			k.mat(CommonTiles.STEEL).box(-0.06, 0.65, -0.2, 0.06, 0.67, -0.1);
		}

		// A name plate at the foot: a picture instead of a name.
		k.mat(ImperialTiles.SHELL, WHITE).bev(-0.56, 0.36, 1.06, 0.56, 0.72, 1.12, 0.03, Kit.ALL);
		k.mat(ImperialTiles.PICTOS, Kit.shade(cloth, 0.6)).quarter(k.kind(24) >> 2 & 3, -0.13, 0.42, 0.13, 0.68, 1.124);
	}

	/** A stuffed ray somebody sewed. */
	private static void ray(Kit k, double x, double y, double z, double size, int colour) {
		k.at(x, y, z, 35).size(size);
		k.mat(CommonTiles.BURLAP, colour).ball(0, 0, 0, 0.36, 0.1, 0.24, 8, 4, -90, 90).ball(-0.36, 0, 0.03, 0.2, 0.04, 0.1, 6, 3, -90, 90).ball(0.36, 0, 0.03, 0.2, 0.04, 0.1, 6, 3, -90, 90);
		k.rope(0, 0, 0.2, 0.04, -0.03, 0.68, 0.02, 0.022).mat(CommonTiles.PAINT, 0xFF202226).ball(-0.1, 0.08, -0.14, 0.03, 5, 3).ball(0.1, 0.08, -0.14, 0.03, 5, 3);
		k.end();
	}

	/** On the wall behind a bed: an arm with a white ring that hangs over the pillow. It helps against dreams. */
	private static void halo(Kit k) {
		boolean on = k.kind(3) != 2;
		k.mat(ImperialTiles.SHELL, STONE).bev(-0.16, -0.2, -0.5, 0.16, 0.2, -0.4, 0.04, Kit.ALL);
		k.mat(CommonTiles.STEEL).tube(0.03, 6, false, 0, 0.05, -0.42, 0, 0.18, -0.2, 0, 0.16, 0.12);
		k.at(0, 0.02, 0.38, 0, 16, 0);
		k.mat(ImperialTiles.SHELL, WHITE).hoop(0, 0, 0, 0.28, 0.055, 18, 7, 1);
		k.mat(ImperialTiles.WAVE_GLOW, on ? 0xFFC8FFF4 : 0xFF5A6468).bright().hoop(0, -0.045, 0, 0.28, 0.022, 18, 4, 1).lit();
		k.mat(CommonTiles.STEEL).beam(0, 0.03, -0.3, 0, 0.1, -0.24, 0.1, 0.05);
		k.end();
	}

	/** Beside a bed: a slim stand with a small screen, waves on it. */
	private static void monitor(Kit k) {
		k.mat(ImperialTiles.SHELL, WHITE).lathe(10, 0.2, 0, 0.2, 0.04, 0.05, 0.08, 0.04, 1.05);
		k.at(0, 1.22, 0, 0, -8, 0).bev(-0.25, -0.18, -0.05, 0.25, 0.18, 0.04, 0.04, Kit.ALL);
		k.mat(ImperialTiles.WAVE_GLOW).bright().onSouth(-0.21, -0.14, 0.21, 0.14, 0.045, 0, 0, 1, 1).lit().end();
		k.mat(ImperialTiles.CHART_CHILD).at(0, 0.72, 0.06, 0, -14, 0).onSouth(-0.13, -0.17, 0.13, 0.17, 0.01, 0, 0, 1, 1).end();
	}

	/** A curtain on a bent rail (its middle over the foot, 2.3 high): 0 drawn, 1 pushed aside. */
	private static void curtain(Kit k) {
		boolean open = k.kind(2) == 1;
		int cloth = soft(k, 2);
		k.mat(CommonTiles.STEEL, 0xFFE4E8EA).tube(0.022, 5, false, -1.3, 2.32, -0.4, -1.2, 2.32, 0.0, -0.9, 2.32, 0.12, 0.9, 2.32, 0.12, 1.2, 2.32, 0.0, 1.3, 2.32, -0.4);

		if (k.reaches(0, 2.9, 0.12, 0, 1, 0, 0.9)) {
			for (int s = -1; s <= 1; s += 2) {
				k.bar(s * 0.9, 2.32, 0.12, s * 0.9, 2.92 + k.reach(s * 0.9, 2.9, 0.12, 0, 1, 0, 0.9), 0.12, 0.015, 0.015, 4);
			}
		} else {
			// (Under a high ceiling the rail stands on two feet of its own.)
			for (int s = -1; s <= 1; s += 2) {
				k.bar(s * 1.3, 0.05, -0.38, s * 1.3, 2.34, -0.38, 0.022, 0.02, 6).bar(s * 0.95, 0.05, 0.12, s * 0.95, 2.32, 0.12, 0.018, 0.016, 6);
				k.box(s * 1.3 - 0.03, 0.0, -0.55, s * 1.3 + 0.03, 0.05, 0.0).beam(s * 1.3, 0.025, -0.02, s * 0.95, 0.025, 0.28, 0.06, 0.05);
			}
		}
		double wide = open ? 0.55 : 2.3;
		double from = open ? 0.65 : -1.15;
		int folds = open ? 7 : 9;
		k.mat(ImperialTiles.SEAT_CLOTH, cloth).scale(1.4).both(true).surface(folds * 4, 3, (a, b) -> {
			double x = from + a * wide;
			double fold = Math.sin(a * folds * Math.PI * 2.0) * (open ? 0.09 : 0.05) * (0.6 + 0.4 * b);
			return Kit.p(x, 2.3 - b * 2.05, 0.12 + fold - (Math.abs(x) > 0.95 ? (Math.abs(x) - 0.95) * 0.6 : 0.0));
		}).both(false);
	}

	private static void slippers(Kit k) {
		boolean small = k.kind(2) == 1;
		double s = small ? 0.7 : 1.0;

		for (int i = 0; i < 5; i++) {
			int colour = small ? soft(k, 5 + i) : 0xFFE8E4DA;

			for (int f = 0; f < 2; f++) {
				k.at(-0.88 + i * 0.44 + f * 0.15 * s + (i == 3 && f == 1 ? 0.04 : 0), 0, i == 3 && f == 1 ? 0.1 : 0, i == 3 && f == 1 ? 24 : 0).size(s);
				k.mat(CommonTiles.BURLAP, Kit.shade(colour, 0.8)).bev(-0.055, 0, -0.14, 0.055, 0.03, 0.14, 0.012);
				k.mat(CommonTiles.BURLAP, colour).ball(0, 0.03, 0.06, 0.058, 0.055, 0.085, 7, 3, 0, 90).end();
			}
		}
	}

	/** Gowns on a rail on the wall, all the same, three sizes. */
	private static void gowns(Kit k) {
		k.mat(CommonTiles.STEEL, 0xFFE4E8EA).bar(-0.95, 1.72, -0.28, 0.95, 1.72, -0.28, 0.02, 0.02, 5).box(-0.9, 1.7, -0.5, -0.87, 1.74, -0.26).box(0.87, 1.7, -0.5, 0.9, 1.74, -0.26);

		for (int i = 0; i < 6; i++) {
			double x = -0.75 + i * 0.3;
			double len = i < 2 ? 0.75 : i < 4 ? 0.98 : 1.2;
			double sway = k.r(i) * 0.05;
			k.mat(ImperialTiles.SEAT_CLOTH, i % 2 == 0 ? 0xFFDCE8E4 : 0xFFE8E6DC).both(true).surface(3, 4, (a, b) -> Kit.p(x + (a - 0.5) * (0.06 + 0.1 * b) + sway * b, 1.68 - b * len, -0.42 + a * 0.32)).both(false);
		}
	}

	private static void wheelchair(Kit k) {
		k.mat(ImperialTiles.SEAT_CLOTH, TEAL).bev(-0.26, 0.46, -0.24, 0.26, 0.56, 0.28, 0.04, Kit.ALL).at(0, 0.54, -0.24, 0, -8, 0).bev(-0.26, 0, -0.05, 0.26, 0.6, 0.05, 0.04, Kit.ALL).end();
		k.mat(CommonTiles.STEEL, 0xFFE4E8EA);

		for (int s = -1; s <= 1; s += 2) {
			k.hoop(s * 0.33, 0.33, -0.1, 0.31, 0.025, 18, 5, 0).hoop(s * 0.3, 0.09, 0.36, 0.08, 0.02, 10, 4, 0);

			for (int i = 0; i < 4; i++) {
				double a = i * Math.PI / 4.0;
				k.bar(s * 0.33, 0.33 - Math.sin(a) * 0.3, -0.1 - Math.cos(a) * 0.3, s * 0.33, 0.33 + Math.sin(a) * 0.3, -0.1 + Math.cos(a) * 0.3, 0.008, 0.008, 3);
			}

			k.tube(0.02, 5, false, s * 0.29, 0.98, -0.42, s * 0.29, 0.96, -0.3, s * 0.29, 0.5, -0.24, s * 0.29, 0.45, 0.3, s * 0.27, 0.14, 0.42);
			k.bar(s * 0.29, 0.72, -0.24, s * 0.29, 0.72, 0.18, 0.02, 0.02, 5);
		}

		k.mat(ImperialTiles.SHELL, STONE).box(-0.24, 0.1, 0.36, 0.24, 0.13, 0.56);
	}

	private static void trolley(Kit k) {
		int kind = k.kind(3);
		k.mat(ImperialTiles.SHELL, WHITE).bev(-0.45, 0.82, -0.28, 0.45, 0.88, 0.28, 0.025, Kit.ALL).bev(-0.45, 0.3, -0.28, 0.45, 0.35, 0.28, 0.02, Kit.ALL);
		k.mat(CommonTiles.STEEL, 0xFFE4E8EA);

		for (int i = 0; i < 4; i++) {
			double x = (i & 1) == 0 ? -0.4 : 0.4;
			double z = i < 2 ? -0.23 : 0.23;
			k.bar(x, 0.08, z, x, 0.84, z, 0.016, 0.016, 5).ball(x, 0.05, z, 0.05, 6, 4);
		}

		k.bow(0.45, 0.86, -0.2, 0.45, 0.86, 0.2, 0.14, 0.05, 0, 0.018, 7, 5);

		if (kind == 0) {
			// Twelve little cups, one emptied.
			for (int i = 0; i < 12; i++) {
				k.mat(CommonTiles.PAINT, i == 7 ? 0xFFF4F4F0 : SOFT[i % 4]).latheAt(-0.32 + i % 4 * 0.2, 0.88, -0.17 + i / 4 * 0.17, 7, 0.032, 0, 0.042, 0.08);
			}
		} else if (kind == 1) {
			k.mat(HomeTiles.PHIALS).both(true).onSouth(-0.36, 0.88, 0.36, 1.12, -0.1, 0, 0, 1, 1).onSouth(-0.36, 0.88, 0.36, 1.1, 0.08, 0, 0, 1, 1).both(false);
			k.mat(ImperialTiles.CHART_CHILD).onTop(-0.2, 0.08, 0.05, 0.27, 0.886, 0, 0, 1, 1);
		} else {
			k.mat(CommonTiles.CANVAS, 0xFFFCFCF8);

			for (int i = 0; i < 4; i++) {
				k.bev(-0.36, 0.88 + i * 0.07, -0.2, 0.0, 0.95 + i * 0.07, 0.2, 0.025, Kit.ALL);
			}

			k.mat(ImperialTiles.SEAT_CLOTH, SOFT[1]).bev(0.06, 0.88, -0.18, 0.36, 1.02, 0.18, 0.04, Kit.ALL);
		}

		k.mat(CommonTiles.CANVAS, 0xFFE8ECE8).bev(-0.38, 0.35, -0.2, 0.3, 0.56, 0.2, 0.05, Kit.ALL);
	}

	/** The chair in the treatment room: it leans back, a ring waits over the head, somebody has put a cushion there. */
	private static void treatment(Kit k) {
		k.mat(ImperialTiles.SHELL, STONE).lathe(14, 0.6, 0, 0.6, 0.06, 0.22, 0.16, 0.18, 0.42);
		k.mat(ImperialTiles.SHELL, WHITE).at(0, 0.42, 0.05, 0, 0, 0).bev(-0.36, 0, -0.3, 0.36, 0.14, 0.42, 0.06, Kit.ALL);
		k.at(0, 0.08, -0.26, 0, -38, 0).bev(-0.36, 0, -0.08, 0.36, 1.05, 0.06, 0.05, Kit.ALL);
		k.mat(ImperialTiles.SEAT_CLOTH, 0xFFDDB4AA).bev(-0.3, 0.06, 0.04, 0.3, 0.98, 0.12, 0.04, Kit.ALL).mat(CommonTiles.CANVAS, 0xFFFCFCF8).ball(0, 0.86, 0.16, 0.2, 0.12, 0.06, 8, 5, -90, 90).end();
		k.mat(ImperialTiles.SEAT_CLOTH, 0xFFDDB4AA).bev(-0.3, 0.13, -0.22, 0.3, 0.2, 0.4, 0.03);
		k.mat(ImperialTiles.SHELL, WHITE).at(0, 0.06, 0.42, 0, 58, 0).bev(-0.26, -0.05, 0, 0.26, 0.05, 0.6, 0.04, Kit.ALL).end();

		for (int s = -1; s <= 1; s += 2) {
			k.mat(ImperialTiles.SHELL, WHITE).bev(s * 0.42 - 0.07, 0.26, -0.2, s * 0.42 + 0.07, 0.34, 0.4, 0.03, Kit.ALL);
			k.mat(CommonTiles.CANVAS, 0xFFE8E0D0).bev(s * 0.42 - 0.08, 0.25, 0.12, s * 0.42 + 0.08, 0.36, 0.24, 0.02, Kit.ALL);
			k.mat(CommonTiles.STEEL).beam(s * 0.33, 0.06, 0.02, s * 0.42, 0.28, 0.02, 0.05, 0.05).beam(s * 0.33, 0.06, 0.26, s * 0.42, 0.28, 0.26, 0.05, 0.05);
		}

		k.end();
		// The arch behind it with the ring.
		k.mat(ImperialTiles.SHELL, STONE).tube(0.09, 8, false, 0, 0.05, -0.5, 0, 0.1, -0.95, 0, 0.6, -1.2, 0, 1.4, -1.25, 0, 2.1, -1.0, 0, 2.15, -0.55);
		k.at(0, 1.72, -0.62, 0, -30, 0);
		k.mat(ImperialTiles.SHELL, WHITE).hoop(0, 0, 0, 0.4, 0.09, 22, 8, 1);
		k.mat(ImperialTiles.WAVE_GLOW, 0xFFE0FFF8).bright().hoop(0, -0.07, 0, 0.4, 0.035, 22, 4, 1).lit();
		k.mat(CommonTiles.STEEL).beam(0, 0.06, -0.4, 0, 0.42, -0.1, 0.06, 0.06).beam(0, 0.06, 0.4, 0, 0.42, 0.1, 0.06, 0.06).end();
	}

	// --- To sit and to wait --------------------------------------------------------------------------

	/** A bent sofa for three (radius to the front). */
	private static void sofa(Kit k) {
		int cloth = soft(k, 0);

		for (int i = 0; i < 5; i++) {
			double t = Math.toRadians((i - 2) * 13.0);
			double big = 2.6;
			k.at(Math.sin(t) * big, 0, big - Math.cos(t) * big - 0.1, -Math.toDegrees(t));
			k.mat(ImperialTiles.SHELL, WHITE).box(-0.3, 0.05, -0.3, 0.3, 0.26, 0.36);
			k.mat(ImperialTiles.SEAT_CLOTH, cloth).bev(-0.305, 0.24, -0.26, 0.305, 0.46, 0.42, 0.07, Kit.ALL);
			k.at(0, 0.3, -0.3, 0, -10, 0).bev(-0.31, 0, -0.1, 0.31, 0.58, 0.08, 0.06, Kit.ALL).end();
			k.end();
		}

		k.at(0.7, 0.62, 0.0, -25, -20, 0).mat(ImperialTiles.SEAT_CLOTH, SOFT[(k.kind(16) >> 2) % 4]).ball(0, 0, 0, 0.2, 0.2, 0.08, 8, 6, -90, 90).end();
	}

	/** An egg one sits in. */
	private static void seat(Kit k) {
		int cloth = soft(k, 0);
		k.mat(ImperialTiles.SHELL, STONE).lathe(12, 0.32, 0, 0.32, 0.04, 0.07, 0.1, 0.07, 0.26);
		k.at(0, 0.24, 0, 0, -8, 0);
		k.mat(ImperialTiles.SHELL, WHITE).both(true).surface(14, 8, (a, b) -> {
			double t = Math.PI * 0.5 - (a - 0.5) * Math.PI * (1.15 + 0.55 * b);
			double y = 1.12 * (1.0 - b);
			double r = 0.5 * Math.sqrt(Math.max(0.02, 1.0 - Math.pow((y - 0.5) / 0.68, 2.0)));
			double front = Math.abs(a - 0.5) * 2.0;
			return Kit.p(Math.cos(t) * r, y * (1.0 - 0.42 * front * front), -0.02 - Math.sin(-t) * -r * 0.95);
		}).both(false);
		k.mat(ImperialTiles.SEAT_CLOTH, cloth).ball(0, 0.18, 0.05, 0.42, 0.12, 0.4, 12, 5, -90, 90).ball(0, 0.55, -0.32, 0.3, 0.3, 0.1, 8, 6, -90, 90);
		k.end();
	}

	private static void pouf(Kit k) {
		k.mat(ImperialTiles.SEAT_CLOTH, soft(k, 0)).lathe(12, 0.3, 0, 0.38, 0.08, 0.38, 0.3, 0.28, 0.4, 0.0, 0.42);
		k.mat(CommonTiles.PAINT, 0xFFE8E0D0).ball(0, 0.42, 0, 0.03, 5, 3);
	}

	private static void lowTable(Kit k) {
		int kind = k.kind(3);
		k.mat(ImperialTiles.SHELL, WHITE).lathe(16, 0.34, 0, 0.34, 0.04, 0.1, 0.1, 0.1, 0.36, 0.56, 0.4, 0.58, 0.44, 0.56, 0.47, 0, 0.47);

		if (kind == 0) {
			k.mat(ImperialTiles.PICTOS, 0xFF7FA0A0).at(0.1, 0.475, 0.06, 20).box(-0.14, 0, -0.19, 0.14, 0.012, 0.19).end();
			k.mat(CommonTiles.PAINT, 0xFFE4D2AC).at(-0.18, 0.475, -0.1, -14).box(-0.13, 0, -0.18, 0.13, 0.014, 0.18).end();
			k.mat(CommonTiles.PAINT, 0xFFDDB4AA).at(-0.16, 0.49, -0.08, 8).box(-0.13, 0, -0.18, 0.13, 0.014, 0.18).end();
		} else if (kind == 1) {
			k.mat(HomeTiles.CROCKERY, 0xFFF4F0E8).latheAt(0, 0.47, 0, 12, 0.1, 0, 0.22, 0.1, 0.2, 0.1, 0.08, 0.02);

			for (int i = 0; i < 6; i++) {
				k.mat(CommonTiles.PAINT, SOFT[i % 4]).ball(Math.cos(i) * 0.1, 0.53, Math.sin(i * 1.7) * 0.1, 0.04, 6, 4);
			}
		} else {
			k.mat(ImperialTiles.SHELL, WHITE).latheAt(0, 0.47, 0, 10, 0.08, 0, 0.1, 0.1, 0.05, 0.2);
			k.mat(ImperialTiles.LEAVES).both(true).cross(ImperialTiles.LEAVES, 0xFFFFFFFF, 0, 0.6, 0, 0.36, 0.4, 2, 20).both(false);
		}
	}

	/** The desk one comes to first: a bent white front with a line of light, a bell, a visitors' book. */
	private static void reception(Kit k) {
		double big = 3.0;

		for (int i = 0; i < 9; i++) {
			double t = Math.toRadians((i - 4) * 9.4);
			k.at(Math.sin(t) * big, 0, Math.cos(t) * big - big, Math.toDegrees(t));
			k.mat(ImperialTiles.RAIL_SHELL, WHITE).onSouth(-0.26, 0.1, 0.26, 1.02, 0.26, 0.2, 0, 0.7, 1);
			k.mat(ImperialTiles.SHELL, WHITE).box(-0.26, 0.1, -0.3, 0.26, 1.02, 0.255, Kit.NORTH | Kit.EAST | Kit.WEST).bev(-0.28, 1.02, -0.36, 0.28, 1.08, 0.34, 0.02, Kit.ALL);
			k.mat(ImperialTiles.ARMOUR_DARK).box(-0.25, 0, -0.2, 0.25, 0.1, 0.2);
			k.mat(ImperialTiles.SOFT_LAMP, WARM).bright().box(-0.26, 0.1, 0.2, 0.26, 0.13, 0.265).lit();
			k.end();
		}

		k.mat(HarbourTiles.LEDGER).onTop(-0.3, -0.2, 0.3, 0.16, 1.095, 0, 0, 1, 1);
		k.mat(HomeTiles.COPPER).latheAt(0.75, 1.08, -0.05, 10, 0.09, 0, 0.09, 0.02, 0.07, 0.06, 0.02, 0.09, 0, 0.1);
		k.mat(ImperialTiles.SHELL, STONE).at(-1.0, 1.08, -0.35, 160, 0, 0).bev(-0.24, 0.02, -0.04, 0.24, 0.36, 0.0, 0.03, Kit.ALL).mat(ImperialTiles.WAVE_GLOW).bright().onSouth(-0.2, 0.06, 0.2, 0.32, 0.004, 0, 0, 1, 1).lit().end();
		k.mat(ImperialTiles.SHELL, WHITE).latheAt(1.45, 1.06, -0.45, 10, 0.08, 0, 0.1, 0.1, 0.05, 0.2).cross(ImperialTiles.FERN, 0xFFFFFFFF, 1.45, 1.2, -0.45, 0.6, 0.4, 3, 10);
	}

	private static void chair(Kit k) {
		k.mat(CommonTiles.STEEL, 0xFFE4E8EA);

		for (int i = 0; i < 4; i++) {
			double x = (i & 1) == 0 ? -1 : 1;
			double z = i < 2 ? -1 : 1;
			k.bar(x * 0.22, 0, z * 0.22, x * 0.14, 0.42, z * 0.14, 0.014, 0.018, 5);
		}

		k.mat(ImperialTiles.SHELL, k.pick(0, 0xFFF3F3EE, 0xFFBCD0C2, 0xFFE4D2AC)).both(true).surface(6, 8, (a, b) -> {
			double s = (a - 0.5) * 2.0;
			double t = b;
			double z = t < 0.45 ? -0.26 + 0.05 * Math.cos(t * 7) : -0.24 + (t - 0.45) / 0.55 * 0.48;
			double y = t < 0.45 ? 0.86 - t / 0.45 * 0.42 : 0.44 - 0.03 * Math.sin((t - 0.45) / 0.55 * Math.PI);
			return Kit.p(s * (0.24 - 0.03 * (1 - t)), y + 0.05 * s * s, z + 0.05 * s * s * (t < 0.5 ? 1 : 0));
		}).both(false);
	}

	/** Two of them and a small table: the best place in the house. */
	private static void teaChair(Kit k) {
		k.mat(ImperialTiles.SHELL, STONE).lathe(14, 0.4, 0, 0.4, 0.05, 0.12, 0.1, 0.1, 0.3);
		k.mat(ImperialTiles.SHELL, WHITE).bev(-0.42, 0.28, -0.4, 0.42, 0.4, 0.42, 0.06, Kit.ALL).at(0, 0.34, -0.36, 0, -13, 0).bev(-0.42, 0, -0.08, 0.42, 1.0, 0.06, 0.06, Kit.ALL).end();
		k.mat(ImperialTiles.SEAT_CLOTH, 0xFF8E9FA8).bev(-0.36, 0.38, -0.32, 0.36, 0.52, 0.4, 0.06).at(0, 0.44, -0.31, 0, -13, 0).bev(-0.36, 0, 0, 0.36, 0.86, 0.13, 0.05, Kit.ALL).end();

		for (int s = -1; s <= 1; s += 2) {
			k.mat(ImperialTiles.SHELL, WHITE).bev(s * 0.44 - 0.06, 0.34, -0.36, s * 0.44 + 0.06, 0.66, 0.36, 0.05, Kit.ALL);
		}
	}

	private static void teaTable(Kit k) {
		k.mat(ImperialTiles.SHELL, WHITE).lathe(18, 0.36, 0, 0.36, 0.05, 0.1, 0.12, 0.09, 0.62, 0.62, 0.67, 0.64, 0.7, 0.62, 0.73, 0, 0.73);
		// Tea for two; one cup is full.
		k.mat(HomeTiles.CROCKERY, 0xFFF4F4F0).latheAt(0, 0.73, -0.16, 12, 0.08, 0, 0.13, 0.07, 0.12, 0.15, 0.06, 0.2, 0.0, 0.21).bow(-0.12, 0.8, -0.16, -0.1, 0.9, -0.16, -0.08, 0, 0, 0.012, 6, 4).tube(0.018, 5, false, 0.11, 0.8, -0.16, 0.18, 0.84, -0.16, 0.21, 0.91, -0.16);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(HomeTiles.CROCKERY, 0xFFF4F4F0).latheAt(s * 0.34, 0.73, 0.1, 12, 0.03, 0, 0.1, 0.015).latheAt(s * 0.34, 0.742, 0.1, 10, 0.03, 0, 0.05, 0.03, 0.055, 0.07, 0.048, 0.07, 0.03, 0.02);
			k.mat(CommonTiles.PAINT, s < 0 ? 0xFF8A5A30 : 0xFFE0DCD0).disc(s * 0.34, s < 0 ? 0.8 : 0.765, 0.1, 0.046, 10, true);
		}

		k.mat(ImperialTiles.LETTERS).at(0.1, 0.734, 0.3, -12).onTop(-0.1, -0.12, 0.1, 0.12, 0, 0.5, 0.0, 1.0, 0.5).end();
	}

	// --- Green, behind glass and not -----------------------------------------------------------------

	/** In a white pot: 0 fern, 1 broad leaves, 2 a low bowl of moss, 3 a tall one. */
	private static void plant(Kit k) {
		int kind = k.kind(4);
		double h = kind == 2 ? 0.2 : 0.42;
		double r = kind == 2 ? 0.34 : 0.24;
		k.mat(ImperialTiles.SHELL, WHITE).lathe(12, r * 0.7, 0, r, h, r * 0.86, h, r * 0.8, h - 0.05);
		k.mat(CommonTiles.DIRT).disc(0, h - 0.05, 0, r * 0.82, 10, true);

		if (kind == 0) {
			k.cross(ImperialTiles.FERN, 0xFFFFFFFF, 0, h - 0.06, 0, 1.25, 0.95, 4, k.r(1) * 90);
		} else if (kind == 1) {
			k.cross(ImperialTiles.LEAVES, 0xFFFFFFFF, 0, h - 0.06, 0, 0.9, 1.0, 3, k.r(1) * 90);
		} else if (kind == 2) {
			k.mat(CommonTiles.TUFT_GREEN);

			for (int i = 0; i < 3; i++) {
				k.cross(CommonTiles.TUFT_GREEN, 0xFFFFFFFF, 0.14 * Math.cos(i * 2.1), h - 0.05, 0.14 * Math.sin(i * 2.1), 0.3, 0.24, 2, i * 40);
			}
		} else {
			k.mat(CommonTiles.WOOD_BROWN).bar(0, h - 0.06, 0, 0.05, 1.3, 0.03, 0.035, 0.02, 5);
			k.cross(ImperialTiles.LEAVES, 0xFFFFFFFF, 0.05, 1.0, 0.03, 0.95, 0.95, 3, 15).cross(ImperialTiles.FERN, 0xFFE8FFE8, 0.05, 1.35, 0.03, 0.9, 0.7, 3, 50);
		}
	}

	/** A plant in a pillar of glass, light from above: nobody may touch it. */
	private static void plantCase(Kit k) {
		int kind = k.kind(3);
		k.mat(ImperialTiles.SHELL, WHITE).lathe(16, 0.62, 0, 0.62, 0.4, 0.54, 0.5, 0, 0.5).lathe(16, 0.0, 2.6, 0.54, 2.6, 0.62, 2.7, 0.62, 3.0);
		k.mat(CommonTiles.DIRT).disc(0, 0.51, 0, 0.5, 14, true);
		k.mat(ImperialTiles.SOFT_LAMP, WARM).bright().disc(0, 2.59, 0, 0.42, 14, false).lit();

		if (kind == 0) {
			k.cross(ImperialTiles.FERN, 0xFFFFFFFF, 0, 0.5, 0, 1.0, 1.1, 4, 10).cross(ImperialTiles.FERN, 0xFFD8F0D0, 0, 0.9, 0, 0.7, 0.8, 3, 50);
		} else if (kind == 1) {
			k.mat(CommonTiles.WOOD_BROWN).bar(0, 0.5, 0, 0.06, 1.5, 0, 0.05, 0.03, 6);
			k.cross(ImperialTiles.LEAVES, 0xFFFFFFFF, 0.04, 1.2, 0, 0.9, 1.0, 4, 25);
		} else {
			// A stalk of the old kelp, alive, the only one.
			k.cross(CommonTiles.KELP, 0xFFFFFFFF, 0, 0.5, 0, 0.7, 1.9, 3, 0);
		}

		k.glass(ImperialTiles.SHELL, 0xDDF0EC, 38).lathe(16, 0.55, 0.5, 0.55, 2.6).lit();
	}

	/** A small tree in the garden behind the ward. */
	private static void tree(Kit k) {
		double h = 2.3 + k.r(1) * 0.7;
		double lean = k.r(2, -0.4, 0.4);
		k.mat(CommonTiles.WOOD_BROWN).tube(0.09, 7, false, 0, -0.1, 0, lean * 0.4, h * 0.45, 0.1, lean, h, 0).tube(0.045, 5, false, lean * 0.4, h * 0.45, 0.1, lean * 0.4 + 0.5, h * 0.8, 0.3).tube(0.045, 5, false, lean * 0.6, h * 0.6, 0.06, lean * 0.6 - 0.5, h * 0.95, -0.25);
		k.cross(ImperialTiles.LEAVES, 0xFFFFFFFF, lean, h - 0.6, 0, 1.9, 1.7, 4, k.r(3) * 90).cross(ImperialTiles.LEAVES, 0xFFE4F4D8, lean * 0.4 + 0.5, h * 0.8 - 0.4, 0.3, 1.2, 1.1, 3, k.r(4) * 90).cross(ImperialTiles.LEAVES, 0xFFF0FFE8, lean * 0.6 - 0.5, h * 0.95 - 0.5, -0.25, 1.2, 1.1, 3, k.r(5) * 90);
	}

	private static void bush(Kit k) {
		int kind = k.kind(3);

		for (int i = 0; i < 3; i++) {
			k.cross(kind == 1 ? ImperialTiles.LEAVES : ImperialTiles.FERN, i == 1 ? 0xFFE0F4D8 : 0xFFFFFFFF, k.r(i, -0.3, 0.3), -0.03, k.r(i + 5, -0.3, 0.3), 1.0 + k.r(i + 9) * 0.4, 0.7 + k.r(i + 12) * 0.5, 3, k.r(i + 15) * 90);
		}
	}

	// --- Light ---------------------------------------------------------------------------------------

	private static void lamp(Kit k) {
		k.mat(ImperialTiles.SHELL, WHITE).lathe(12, 0.24, 0, 0.24, 0.04, 0.04, 0.08, 0.03, 1.4);
		k.mat(ImperialTiles.SOFT_LAMP, WARM).bright().ball(0, 1.6, 0, 0.27, 14, 10).lit();
	}

	/** A soft ring on the ceiling (it hangs at the foot's height, up to 0.5 above): 0 small, 1 great, 2 a plain round lamp. */
	private static void ceiling(Kit k, boolean on) {
		ceiling(k, on, WARM);
	}

	private static void ceiling(Kit k, boolean on, int glow) {
		int kind = k.kind(3);
		double r = kind == 0 ? 0.75 : 1.5;
		int light = on ? glow : 0xFF8A8C8C;

		if (kind == 2) {
			k.mat(ImperialTiles.SHELL, WHITE).lathe(16, 0.46, 0.34, 0.5, 0.42, 0.5, 0.5);
			k.mat(ImperialTiles.SOFT_LAMP, light);

			if (on) {
				k.bright();
			}

			k.ball(0, 0.36, 0, 0.45, 0.14, 0.45, 14, 4, -90, 0).lit();
			return;
		}

		int seg = kind == 0 ? 20 : 30;
		k.mat(ImperialTiles.SHELL, WHITE).lathe(seg, r - 0.27, 0.1, r - 0.24, 0.24, r + 0.24, 0.24, r + 0.27, 0.1);
		k.mat(ImperialTiles.SOFT_LAMP, light);

		if (on) {
			k.bright();
		}

		k.lathe(seg, r + 0.26, 0.1, r + 0.1, 0.02, r - 0.1, 0.02, r - 0.26, 0.1).lit();
		k.mat(CommonTiles.STEEL, 0xFFE4E8EA);

		for (int i = 0; i < 3; i++) {
			double a = i * Math.PI * 2.0 / 3.0;
			// (As long as the ceiling is high.)
			double top = 0.52 + k.reach(Math.cos(a) * r, 0.5, Math.sin(a) * r, 0, 1, 0, 12);
			k.bar(Math.cos(a) * r, 0.2, Math.sin(a) * r, Math.cos(a) * r, top, Math.sin(a) * r, 0.012, 0.012, 4);

			if (top > 0.7) {
				k.latheAt(Math.cos(a) * r, top - 0.06, Math.sin(a) * r, 8, 0.02, 0, 0.06, 0.02, 0.06, 0.05);
			}
		}
	}

	private static void sconce(Kit k, boolean on) {
		sconce(k, on, WARM);
	}

	private static void sconce(Kit k, boolean on, int glow) {
		k.mat(ImperialTiles.SHELL, WHITE).at(0, 0, -0.5, 0, 90, 0).lathe(14, 0.2, 0, 0.2, 0.05, 0.12, 0.08).end();
		k.mat(ImperialTiles.SOFT_LAMP, on ? glow : 0xFF8A8C8C);

		if (on) {
			k.bright();
		}

		k.ball(0, 0, -0.33, 0.17, 0.17, 0.12, 12, 8, -90, 90).lit();
	}

	// --- On the walls and the floor ------------------------------------------------------------------

	/** Painted for children: 0 the sea, 1 a ring of stones, 2 a house at night, 3 the great beasts. 3 wide, 2.6 high. */
	private static void mural(Kit k) {
		int kind = k.kind(4);
		int tile = kind == 0 ? ImperialTiles.MURAL_SEA : kind == 1 ? ImperialTiles.MURAL_RING : kind == 2 ? ImperialTiles.MURAL_HOUSE : ImperialTiles.MURAL_BEASTS;
		k.mat(ImperialTiles.SHELL, WHITE).bev(-1.56, -0.06, -0.5, 1.56, 2.66, -0.45, 0.04, Kit.ALL);
		k.mat(tile).onSouth(-1.5, 0, 1.5, 2.6, -0.445, 0, 0, 1, 1);
	}

	private static void hands(Kit k) {
		k.mat(ImperialTiles.HANDS).onSouth(-0.8, 0, 0.8, 1.6, -0.485, 0, 0, 1, 1);
	}

	/** A sheet of small faces, one for each day, in a white frame. */
	private static void chart(Kit k) {
		k.mat(ImperialTiles.SHELL, WHITE).bev(-0.42, -0.04, -0.5, 0.42, 0.86, -0.46, 0.03, Kit.ALL).mat(ImperialTiles.CHART_CHILD).onSouth(-0.38, 0, 0.38, 0.82, -0.455, 0, 0, 1, 1);
	}

	/** A round sign: 0 an ear, 1 a bed, 2 a leaf, 3 a hand. */
	private static void picto(Kit k) {
		int kind = k.kind(4);
		k.at(0, 0, -0.5, 0, 90, 0).mat(CommonTiles.PAINT, new int[] {0xFF7FA8B8, 0xFF6FB0AA, 0xFF8FB088, 0xFFD0988C}[kind]).lathe(20, 0.42, 0, 0.42, 0.04, 0.4, 0.05, 0, 0.05).end();
		k.mat(ImperialTiles.PICTOS, WHITE).quarter(kind, -0.27, -0.27, 0.27, 0.27, -0.44);
	}

	/** A thick round carpet, rings woven in: 2.3 to its edge. */
	private static void rug(Kit k) {
		int cloth = soft(k, 0);
		k.mat(ImperialTiles.CARPET, cloth).lathe(26, 2.32, 0, 2.3, 0.035, 2.2, 0.045);

		for (int i = 0; i < 26; i++) {
			double t0 = i * Math.PI * 2.0 / 26.0;
			double t1 = (i + 1) * Math.PI * 2.0 / 26.0;

			for (int ring = 0; ring < 2; ring++) {
				double r0 = ring * 1.1;
				double r1 = r0 + 1.1;
				k.mat(ImperialTiles.CARPET, ring == 0 ? Kit.shade(cloth, 1.06) : cloth).quad(Kit.p(Math.cos(t0) * r0, 0.045, Math.sin(t0) * r0), Kit.p(Math.cos(t1) * r0, 0.045, Math.sin(t1) * r0),
						Kit.p(Math.cos(t1) * r1, 0.045, Math.sin(t1) * r1), Kit.p(Math.cos(t0) * r1, 0.045, Math.sin(t0) * r1), 0.5 * ring, 0.45, 0.5 * ring + 0.5, 0.55);
			}
		}
	}

	private static int way(Kit k) {
		return new int[] {0xFF6FB0AA, 0xFFE0BE6A, 0xFFD0988C, 0xFF8AA4C0}[k.kind(4)];
	}

	/** A line on the floor that leads somewhere, 4 long (along x): teal, yellow, rose, blue. */
	private static void line(Kit k) {
		k.mat(CommonTiles.PAINT, way(k)).onTop(-2.0, -0.07, 2.0, 0.07, 0.008, 0, 0, 1, 0.05);
	}

	/** The same round a bend: 15 degrees of a circle of radius 19, +z outward. */
	private static void lineArc(Kit k) {
		double half = Math.toRadians(7.5);
		k.mat(CommonTiles.PAINT, way(k)).surface(6, 1, (a, b) -> {
			double t = (a - 0.5) * 2.0 * half;
			double r = 19.0 - 0.07 + b * 0.14 + (k.kind(4) - 1.5) * 0.3;
			return Kit.p(Math.sin(t) * r, 0.008, Math.cos(t) * r - 19.0);
		});
	}

	// --- Laboratory, archive, control ----------------------------------------------------------------

	/** A bench along a wall or alone, 3 long: 0 microscope, 1 glass, 2 samples of stone and shell, 3 papers and a cold cup. */
	private static void bench(Kit k) {
		int kind = k.kind(4);
		k.mat(ImperialTiles.SHELL, WHITE).bev(-1.5, 0.86, -0.42, 1.5, 0.94, 0.42, 0.03, Kit.ALL).bev(-1.42, 0.1, -0.36, -0.6, 0.86, 0.3, 0.04, Kit.SIDES).bev(0.6, 0.1, -0.36, 1.42, 0.86, 0.3, 0.04, Kit.SIDES);
		k.mat(ImperialTiles.ARMOUR_DARK).box(-1.38, 0, -0.32, -0.64, 0.1, 0.24).box(0.64, 0, -0.32, 1.38, 0.1, 0.24);
		k.mat(CommonTiles.PAINT, 0xFF9AA0A4);

		for (int i = 0; i < 3; i++) {
			k.box(-1.32, 0.2 + i * 0.22, 0.3, -0.7, 0.21 + i * 0.22, 0.31).box(0.7, 0.2 + i * 0.22, 0.3, 1.32, 0.21 + i * 0.22, 0.31);
		}

		if (kind == 0) {
			k.mat(ImperialTiles.SHELL, STONE).bev(-0.95, 0.94, -0.16, -0.65, 0.98, 0.2, 0.015).beam(-0.8, 0.98, -0.1, -0.8, 1.32, -0.06, 0.09, 0.07).at(-0.8, 1.34, 0.02, 0, 28, 0).lathe(8, 0.045, -0.24, 0.045, 0.12, 0.06, 0.14, 0.06, 0.2).end();
			k.mat(HarbourTiles.LENS_LIGHT, 0xFFD8FFF4).bright().latheAt(-0.8, 0.98, 0.07, 8, 0.05, 0, 0.05, 0.012, 0, 0.012).lit();
			k.mat(CommonTiles.SHELL).at(0.1, 0.98, 0, 30).ball(0, 0, 0, 0.12, 0.05, 0.1, 8, 4, 0, 90).end();
			k.mat(ImperialTiles.LETTERS).onTop(0.4, -0.2, 0.75, 0.25, 0.945, 0, 0, 0.5, 0.5);
		} else if (kind == 1) {
			k.mat(HomeTiles.PHIALS).both(true).onSouth(-1.2, 0.94, -0.3, 1.24, -0.1, 0, 0, 1, 1).both(false);

			for (int i = 0; i < 3; i++) {
				k.glass(ImperialTiles.SHELL, SOFT[i] & 0xFFFFFF, 120).latheAt(0.1 + i * 0.36, 0.94, 0.02 - 0.1 * (i % 2), 10, 0.13, 0, 0.14, 0.04, 0.05, 0.2, 0.04, 0.32, 0.055, 0.34).lit();
			}
		} else if (kind == 2) {
			for (int i = 0; i < 5; i++) {
				double x = -1.1 + i * 0.5;
				k.mat(ImperialTiles.SHELL, STONE).box(x - 0.19, 0.94, -0.18, x + 0.19, 0.97, 0.2);

				if (i == 1 || i == 4) {
					k.mat(CommonTiles.SHELL).ball(x, 0.99, 0, 0.11, 0.07, 0.09, 8, 4, 0, 90);
				} else {
					k.mat(i == 2 ? CommonTiles.BONE : CommonTiles.ROCK, i == 0 ? 0xFF8098A0 : 0xFFFFFFFF).rock(x, 0.97, 0, 0.12, 0.13, 0.1, i * 7 + 3, true);
				}
			}

			k.mat(ImperialTiles.SHELL, STONE).at(1.32, 0, -0.2, -20).box(-0.14, 1.0, -0.03, 0.14, 1.24, -0.004).box(-0.02, 0.94, -0.03, 0.02, 1.0, -0.006).box(-0.1, 0.94, -0.07, 0.1, 0.955, 0.05).end();
			k.mat(ImperialTiles.WAVE_GLOW).bright().at(1.32, 1.12, -0.2, -20).onSouth(-0.12, -0.1, 0.12, 0.1, 0, 0, 0, 1, 1).lit().end();
		} else {
			for (int i = 0; i < 4; i++) {
				k.mat(ImperialTiles.LETTERS).at(-0.9 + i * 0.42, 0.944 + i * 0.002, 0.04 * i - 0.06, k.r(i) * 60 - 30).onTop(-0.15, -0.2, 0.15, 0.2, 0, i % 2 * 0.5, 0.5, i % 2 * 0.5 + 0.5, 1).end();
			}

			k.mat(HomeTiles.CROCKERY, 0xFFF4F4F0).latheAt(0.95, 0.94, 0.08, 10, 0.05, 0, 0.06, 0.12, 0.05, 0.12).mat(CommonTiles.PAINT, 0xFF4A3424).disc(0.95, 1.03, 0.08, 0.052, 10, true);
		}
	}

	/** A pillar of water: 0 kelp grows in it, 1 a great shell that hums, 2 nothing but bubbles, 3 dry and cracked. */
	private static void tank(Kit k) {
		int kind = k.kind(4);
		k.mat(ImperialTiles.SHELL, WHITE).lathe(16, 0.78, 0, 0.78, 0.36, 0.68, 0.48, 0, 0.48).lathe(16, 0, 2.7, 0.68, 2.7, 0.78, 2.82, 0.78, 3.1, 0.3, 3.3);
		k.mat(ImperialTiles.WAVE_GLOW).bright().latheArc(4, 65, 115, 0.785, 0.1, 0.785, 0.3).lit();
		k.mat(CommonTiles.CABLES).tube(0.06, 6, false, 0.3, 3.2, -0.2, 0.34, 3.7, -0.3, 0.3, 4.2, -0.34).tube(0.05, 6, false, -0.25, 3.2, -0.25, -0.3, 3.7, -0.3, -0.24, 4.2, -0.34);

		if (kind == 0) {
			k.bright().cross(CommonTiles.KELP, 0xFFC8FFE8, 0, 0.5, 0, 0.9, 2.1, 3, 12).lit();
		} else if (kind == 1) {
			k.mat(CommonTiles.SHELL, 0xFFFFE8E0).at(0, 1.4, 0, 20, 24, 0).ball(0, 0, 0, 0.34, 0.24, 0.42, 12, 7, -90, 90).ball(0.12, 0.12, 0.3, 0.2, 0.16, 0.2, 9, 5, -90, 90).end();
			k.mat(CommonTiles.STEEL).bar(0, 0.48, 0, 0, 1.2, 0, 0.02, 0.02, 5);
		} else if (kind == 3) {
			k.mat(CommonTiles.RUBBLE).heap(0, 0.48, 0, 0.5, 0.18, 0.5, 5, 0.6);
		}

		if (kind != 3) {
			k.holo(ImperialTiles.SHELL, 0x7FD8D8, 70).lathe(16, 0.62, 0.48, 0.62, 2.7);
			k.holo(ImperialTiles.SHELL, 0xE0FFFF, 150);

			for (int i = 0; i < 9; i++) {
				k.ball(k.r(i, -0.4, 0.4), 0.6 + k.r(i + 10) * 2.0, k.r(i + 20, -0.4, 0.4), 0.02 + k.r(i + 30) * 0.03, 5, 4);
			}

			k.lit();
		}

		k.glass(ImperialTiles.SHELL, 0xE0F4F4, 40).lathe(16, 0.69, 0.48, 0.69, 2.7).lit();
	}

	/** A wall of small drawers, 2 wide and 2.6 high; in kind 1 some stand open, in 2 a little light burns at one. */
	private static void drawers(Kit k) {
		int kind = k.kind(3);
		k.mat(ImperialTiles.SHELL, STONE).box(-1.0, 0, -0.5, 1.0, 2.6, -0.02);
		k.mat(ImperialTiles.ARMOUR_DARK).box(-1.0, 0, -0.02, 1.0, 0.1, 0.0);
		k.mat(ImperialTiles.DRAWERS).onSouth(-1.0, 0.1, 0.0, 1.35, -0.01, 0, 0, 1, 1).onSouth(0.0, 0.1, 1.0, 1.35, -0.01, 0, 0, 1, 1).onSouth(-1.0, 1.35, 0.0, 2.6, -0.01, 0, 0, 1, 1).onSouth(0.0, 1.35, 1.0, 2.6, -0.01, 0, 0, 1, 1);

		if (kind == 1) {
			for (int i = 0; i < 3; i++) {
				double x = -0.9 + (int) (k.r(i) * 9) * 0.2;
				double y = 0.72 + (int) (k.r(i + 4) * 6) * 0.156;
				double out = 0.16 + k.r(i + 8) * 0.2;
				k.mat(ImperialTiles.SHELL, STONE).box(x - 0.09, y, -0.02, x + 0.09, y + 0.13, out, Kit.ALL & ~Kit.UP).box(x - 0.08, y + 0.08, 0, x + 0.08, y + 0.09, out - 0.01, Kit.UP);
				k.mat(ImperialTiles.LETTERS).onSouth(x - 0.06, y + 0.09, x + 0.06, y + 0.2, out - 0.08, 0, 0, 0.5, 0.5);
			}
		} else if (kind == 2) {
			k.mat(HarbourTiles.LENS_LIGHT, 0xFFFFD8A0).bright().box(0.28, 1.5, -0.01, 0.32, 1.54, 0.012).lit();
		}
	}

	/** A desk to read at, a lamp bent over it, one drawer brought here and not put back. */
	private static void reading(Kit k) {
		k.mat(ImperialTiles.SHELL, WHITE).bev(-0.95, 0.72, -0.45, 0.95, 0.79, 0.45, 0.03, Kit.ALL).box(-0.86, 0, -0.36, -0.8, 0.73, 0.36).box(0.8, 0, -0.36, 0.86, 0.73, 0.36);
		k.mat(CommonTiles.STEEL, 0xFFE4E8EA).tube(0.018, 5, false, -0.7, 0.79, -0.3, -0.68, 1.25, -0.32, -0.4, 1.36, -0.12);
		k.mat(ImperialTiles.SHELL, WHITE).latheAt(-0.36, 1.28, -0.09, 10, 0.15, 0, 0.05, 0.12).mat(ImperialTiles.SOFT_LAMP, WARM).bright().disc(-0.36, 1.285, -0.09, 0.13, 10, false).lit();
		k.mat(ImperialTiles.SHELL, STONE).at(0.45, 0.79, -0.05, 12).box(-0.1, 0, -0.22, 0.1, 0.14, 0.22, Kit.ALL & ~Kit.UP).mat(ImperialTiles.LETTERS).box(-0.08, 0.02, -0.2, 0.08, 0.11, 0.12).end();
		k.mat(ImperialTiles.LETTERS).at(-0.25, 0.795, 0.12, 8).onTop(-0.15, -0.2, 0.15, 0.2, 0, 0, 0.5, 0.5, 1).end().at(0.08, 0.796, 0.16, -14).onTop(-0.15, -0.2, 0.15, 0.2, 0, 0.5, 0, 1, 0.5).end();
	}

	/** A bent desk of controls, 3 wide: waves, keys, a cup's ring. */
	private static void console(Kit k) {
		int kind = k.kind(3);

		for (int i = 0; i < 5; i++) {
			double t = Math.toRadians((i - 2) * 14.0);
			double big = 2.4;
			k.at(Math.sin(t) * big, 0, big - Math.cos(t) * big, -Math.toDegrees(t));
			k.mat(ImperialTiles.SHELL, WHITE).box(-0.3, 0.06, -0.4, 0.3, 0.72, 0.1).at(0, 0.72, 0.1, 0, 14, 0).bev(-0.3, 0, -0.5, 0.3, 0.06, 0.24, 0.02, Kit.ALL);
			k.mat(i % 2 == 0 ? CommonTiles.SWITCHES : CommonTiles.GAUGES).onTop(-0.26, -0.18, 0.26, 0.18, 0.062, 0, 0, 1, 0.6).end();
			k.mat(ImperialTiles.SHELL, STONE).at(0, 0.84, -0.4, 0, -14, 0).bev(-0.29, 0, -0.06, 0.29, 0.5, 0.0, 0.03, Kit.ALL);
			k.mat((i + kind) % 3 == 1 ? CommonTiles.SCREEN : ImperialTiles.WAVE_GLOW, (i + kind) % 5 == 3 ? 0xFFFFD0A0 : 0xFFFFFFFF).bright().onSouth(-0.25, 0.05, 0.25, 0.45, 0.004, 0, 0, 1, 1).lit().end();
			k.end();
		}
	}

	/** A whole wall of waves, 4 wide and 2.2 high: what the antennas hear. */
	private static void waves(Kit k) {
		k.mat(ImperialTiles.SHELL, STONE).bev(-2.05, -0.05, -0.5, 2.05, 2.25, -0.42, 0.04, Kit.ALL);
		k.mat(ImperialTiles.WAVE_GLOW).bright();

		for (int i = 0; i < 4; i++) {
			k.onSouth(-2.0 + i, 1.1, -1.0 + i, 2.2, -0.415, 0, 0, 1, 1).onSouth(-2.0 + i, 0, -1.0 + i, 1.1, -0.415, i % 2 == 0 ? 1 : 0, 0, i % 2 == 0 ? 0 : 1, 1);
		}

		k.lit();
	}

	/** The station and its crown, small, on a table; twenty-seven pins stand round it. */
	private static void model(Kit k) {
		k.mat(ImperialTiles.SHELL, WHITE).lathe(20, 0.5, 0, 0.5, 0.05, 0.16, 0.16, 0.16, 0.7, 0.9, 0.78, 0.92, 0.84, 0, 0.84);
		k.mat(CommonTiles.ROCK).heap(0, 0.84, 0, 0.62, 0.16, 0.62, 9, 0.5);
		k.mat(ImperialTiles.SHELL, WHITE).latheAt(0, 0.96, 0, 14, 0.2, 0, 0.2, 0.12, 0.1, 0.14, 0.1, 0.2, 0.06, 0.24, 0, 0.25);
		k.mat(HomeTiles.COPPER).hoop(0, 1.32, 0, 0.24, 0.012, 20, 5, 1);

		for (int i = 0; i < 12; i++) {
			double a = i * Math.PI / 6.0;
			k.bar(Math.cos(a) * 0.17, 1.04, Math.sin(a) * 0.17, Math.cos(a) * 0.3, 1.58, Math.sin(a) * 0.3, 0.01, 0.004, 4);
		}

		for (int i = 0; i < 27; i++) {
			double a = i * 0.2327;
			k.mat(CommonTiles.PAINT, i < 25 ? 0xFF7FB8B0 : i == 25 ? 0xFFE8D070 : 0xFFF4F4F0).bar(Math.cos(a) * 0.78, 0.84, Math.sin(a) * 0.78, Math.cos(a) * 0.78, 0.96, Math.sin(a) * 0.78, 0.008, 0.008, 4).ball(Math.cos(a) * 0.78, 0.97, Math.sin(a) * 0.78, 0.022, 5, 4);
		}
	}

	// --- The staff -----------------------------------------------------------------------------------

	private static void canteen(Kit k) {
		int kind = k.kind(3);
		k.mat(ImperialTiles.SHELL, WHITE).bev(-1.4, 0.7, -0.48, 1.4, 0.77, 0.48, 0.03, Kit.ALL).latheAt(-0.9, 0, 0, 10, 0.3, 0, 0.3, 0.04, 0.07, 0.1, 0.07, 0.7).latheAt(0.9, 0, 0, 10, 0.3, 0, 0.3, 0.04, 0.07, 0.1, 0.07, 0.7);

		for (int i = 0; i < 4; i++) {
			if (kind == 2 && i == 1) {
				continue;
			}

			double x = i < 2 ? -0.7 : 0.7;
			double z = (i & 1) == 0 ? -0.24 : 0.24;
			k.at(x + k.r(i, -0.08, 0.08), 0.77, z, k.r(i + 4, -14, 14));
			k.mat(ImperialTiles.SHELL, 0xFFC8D4D0).bev(-0.24, 0, -0.17, 0.24, 0.025, 0.17, 0.01);
			k.mat(HomeTiles.MEALS).onTop(-0.13, -0.13, 0.13, 0.13, 0.03, i % 2 * 0.5, i / 2 * 0.5, i % 2 * 0.5 + 0.5, i / 2 * 0.5 + 0.5);
			k.mat(HomeTiles.CROCKERY, 0xFFF4F4F0).latheAt(0.19, 0.025, -0.1, 8, 0.035, 0, 0.04, 0.09, 0.032, 0.09).end();
		}

		if (kind == 1) {
			k.mat(ImperialTiles.CARDS).onTop(-0.3, -0.25, 0.25, 0.3, 0.775, 0, 0, 1, 1);
		}

		k.cross(ImperialTiles.FERN, 0xFFFFFFFF, 0, 0.86, 0, 0.4, 0.3, 3, 0).mat(ImperialTiles.SHELL, WHITE).latheAt(0, 0.77, 0, 8, 0.05, 0, 0.07, 0.1);
	}

	/** A kitchen counter, 3 long, a hob, a sink, cupboards over it. */
	private static void counter(Kit k) {
		k.mat(ImperialTiles.SHELL, WHITE).box(-1.5, 0.08, -0.5, 1.5, 0.88, 0.1).bev(-1.52, 0.88, -0.5, 1.52, 0.94, 0.14, 0.02, Kit.ALL).box(-1.5, 1.6, -0.5, 1.5, 2.3, -0.14, Kit.ALL).box(-1.5, 0.94, -0.5, 1.5, 1.6, -0.485);
		k.mat(CommonTiles.PAINT, 0xFF9AA0A4);

		for (int i = 0; i < 4; i++) {
			k.box(-1.12 + i * 0.75, 0.78, 0.1, -0.88 + i * 0.75, 0.8, 0.12).box(-1.12 + i * 0.75, 1.68, -0.14, -0.88 + i * 0.75, 1.7, -0.12);
			k.box(-1.505 + i * 0.75, 0.1, 0.1, -1.495 + i * 0.75, 0.86, 0.104).box(-1.505 + i * 0.75, 1.6, -0.14, -1.495 + i * 0.75, 2.3, -0.136);
		}

		k.mat(CommonTiles.STEEL).box(-1.2, 0.94, -0.36, -0.5, 0.95, 0.02).tube(0.02, 5, false, -0.85, 0.94, -0.42, -0.85, 1.2, -0.42, -0.85, 1.22, -0.2);
		k.mat(ImperialTiles.ARMOUR_DARK).latheAt(0.5, 0.94, -0.18, 12, 0.17, 0, 0.17, 0.015, 0, 0.015).latheAt(0.95, 0.94, -0.18, 12, 0.14, 0, 0.14, 0.015, 0, 0.015);
		k.mat(HomeTiles.ENAMEL, 0xFFD0988C).latheAt(0.5, 0.955, -0.18, 12, 0.14, 0, 0.16, 0.16, 0.14, 0.17, 0, 0.2).bow(0.34, 1.05, -0.18, 0.66, 1.05, -0.18, 0, 0.2, 0, 0.014, 8, 4);
		k.mat(HomeTiles.CROCKERY, 0xFFF4F4F0);

		for (int i = 0; i < 4; i++) {
			k.latheAt(-0.2 + i * 0.13, 0.94, -0.34 + (i % 2) * 0.08, 8, 0.045, 0, 0.05, 0.1, 0.04, 0.1);
		}

		k.mat(ImperialTiles.SOFT_LAMP, WARM).bright().box(-1.3, 1.585, -0.3, 1.3, 1.6, -0.24).lit();
	}

	/** Two beds in one white shell in the wall: the staff sleeps like letters in a rack. */
	private static void pod(Kit k) {
		int kind = k.kind(4);
		k.mat(ImperialTiles.SHELL, WHITE).box(-1.15, 0, -0.5, -1.02, 2.4, 0.5).box(1.02, 0, -0.5, 1.15, 2.4, 0.5).box(-1.15, 2.28, -0.5, 1.15, 2.4, 0.5).box(-1.02, 0, -0.5, 1.02, 2.3, -0.44).box(-1.02, 0, -0.5, 1.02, 0.3, 0.46).box(-1.02, 1.12, -0.5, 1.02, 1.3, 0.46);

		for (int s = 0; s < 2; s++) {
			double y = 0.3 + s;
			int cloth = SOFT[(kind + s * 2) % 4];
			k.mat(CommonTiles.CANVAS, 0xFFF0F0EC).bev(-0.98, y, -0.42, 0.98, y + 0.12, 0.4, 0.04).mat(CommonTiles.CANVAS, 0xFFFCFCF8).ball(-0.72, y + 0.14, 0, 0.2, 0.08, 0.28, 8, 4, -90, 90);
			k.mat(ImperialTiles.SEAT_CLOTH, cloth).bev(-0.4, y + 0.02, -0.43, 1.0, y + 0.17, 0.43, 0.04);
			k.mat(ImperialTiles.SOFT_LAMP, WARM).bright().box(-0.9, y + 0.72, -0.435, -0.5, y + 0.76, -0.41).lit();
			k.mat(ImperialTiles.LETTERS).quarter((kind + s) % 4, -0.3 + s * 0.3, y + 0.34, 0.05 + s * 0.3, y + 0.7, -0.43);
		}

		if (kind == 1) {
			k.mat(ImperialTiles.SEAT_CLOTH, SOFT[3]).both(true).surface(16, 2, (a, b) -> Kit.p(-0.98 + a * 1.9, 2.26 - b * 0.92, 0.44 + Math.sin(a * 44) * 0.03)).both(false);
		} else if (kind == 2) {
			ray(k, 0.6, 0.55, 0, 0.45, 0xFFB08A7A);
		} else if (kind == 3) {
			k.mat(CommonTiles.PAINT, 0xFF8AA4C0).box(0.4, 0.475, -0.1, 0.66, 0.51, 0.1).mat(CommonTiles.LEATHER, 0xFFE8E4DA).bev(-0.6, 0, 0.55, -0.48, 0.1, 0.8, 0.02).bev(-0.42, 0, 0.58, -0.3, 0.1, 0.83, 0.02);
		}

		k.mat(CommonTiles.STEEL, 0xFFE4E8EA).bar(0.86, 0.3, 0.52, 0.86, 1.6, 0.52, 0.02, 0.02, 5).bar(0.6, 0.3, 0.52, 0.6, 1.6, 0.52, 0.02, 0.02, 5).bar(0.6, 0.6, 0.52, 0.86, 0.6, 0.52, 0.016, 0.016, 4).bar(0.6, 0.95, 0.52, 0.86, 0.95, 0.52, 0.016, 0.016, 4);
	}

	private static void lockers(Kit k) {
		int kind = k.kind(3);

		for (int i = 0; i < 4; i++) {
			double x = -0.75 + i * 0.5;
			boolean open = kind == 1 && i == 2;
			k.mat(ImperialTiles.SHELL, WHITE).box(x - 0.25, 0.06, -0.5, x + 0.25, 2.1, -0.06, open ? Kit.ALL & ~Kit.SOUTH : Kit.ALL);
			k.at(x - 0.24, 0, -0.05, open ? -110 : 0).mat(ImperialTiles.SHELL, WHITE).bev(0.01, 0.1, 0, 0.47, 2.06, 0.04, 0.015, Kit.ALL);
			k.mat(CommonTiles.PAINT, SOFT[(i + kind) % 4]).box(0.06, 1.72, 0.04, 0.42, 1.8, 0.045).mat(CommonTiles.STEEL).box(0.38, 1.0, 0.04, 0.42, 1.18, 0.06).end();

			if (open) {
				k.mat(CommonTiles.STEEL).bar(x - 0.25, 1.75, -0.28, x + 0.25, 1.75, -0.28, 0.012, 0.012, 5);
				k.mat(ImperialTiles.SEAT_CLOTH, 0xFFF4F4F0).both(true).surface(5, 3, (a, b) -> Kit.p(x - 0.17 + a * 0.34, 1.75 - b * 1.1, -0.3 + 0.04 * Math.sin(a * 11))).both(false);
				k.mat(ImperialTiles.LETTERS).quarter(3, x - 0.12, 1.8, x + 0.1, 2.02, -0.49);
			}
		}

		k.mat(ImperialTiles.ARMOUR_DARK).box(-0.98, 0, -0.46, 0.98, 0.06, -0.12);
	}

	// --- The laundry ---------------------------------------------------------------------------------

	private static void washer(Kit k) {
		boolean on = k.kind(3) != 1;
		k.mat(ImperialTiles.SHELL, WHITE).bev(-0.7, 0.06, -0.5, 0.7, 1.7, 0.4, 0.08, Kit.ALL);
		k.mat(ImperialTiles.ARMOUR_DARK).box(-0.62, 0, -0.42, 0.62, 0.08, 0.32);
		k.at(0, 0.82, 0.4, 0, 90, 0).mat(CommonTiles.STEEL).lathe(20, 0.5, 0, 0.5, 0.07, 0.4, 0.09, 0.38, 0.02);
		k.mat(CommonTiles.CANVAS, on ? 0xFFDCE8E8 : 0xFF383C42).disc(0, 0.01, 0, 0.4, 16, true).end();

		if (on) {
			k.mat(ImperialTiles.SEAT_CLOTH, soft(k, 2)).heap(0.05, 0.5, 0.36, 0.3, 0.3, 0.08, 4, 0.8);
		}

		k.glass(ImperialTiles.SHELL, 0xBFE4E8, 70).onSouth(-0.38, 0.44, 0.38, 1.2, 0.47, 0, 0, 1, 1).lit();
		k.mat(CommonTiles.SWITCHES).onSouth(-0.6, 1.42, 0.1, 1.6, 0.405, 0, 0, 1, 0.3).mat(HarbourTiles.LENS_LIGHT, on ? 0xFF8FE0C8 : 0xFFE0A070).bright().box(0.4, 1.48, 0.4, 0.5, 1.54, 0.42).lit();
	}

	private static void basket(Kit k) {
		k.mat(ImperialTiles.SHELL, WHITE).lathe(14, 0.4, 0.12, 0.46, 0.2, 0.52, 0.8, 0.48, 0.8, 0.42, 0.3).mat(ImperialTiles.ARMOUR_DARK).ball(-0.3, 0.06, -0.2, 0.06, 6, 4).ball(0.3, 0.06, -0.2, 0.06, 6, 4).ball(0, 0.06, 0.34, 0.06, 6, 4);
		k.mat(ImperialTiles.SEAT_CLOTH, soft(k, 0)).heap(0.05, 0.6, 0, 0.42, 0.36, 0.42, 6 + k.kind(5), 0.9);
		k.mat(CommonTiles.CANVAS, 0xFFFCFCF8).surface(5, 5, (a, b) -> Kit.p(-0.5 + a * 0.5, 0.86 + 0.1 * Math.sin(a * 5 + b * 3) - b * b * 0.6, 0.1 + b * 0.46));
	}

	/** White sheets on a line, 4 wide: one can hide behind them. */
	private static void sheets(Kit k) {
		k.mat(CommonTiles.ROPE, 0xFFF0ECE0).rope(-2.1, 2.3, 0, 2.1, 2.3, 0, 0.12, 0.014, 8);
		k.mat(CommonTiles.STEEL, 0xFFE4E8EA);

		for (int s = -1; s <= 1; s += 2) {
			// (Between two stands on the floor.)
			k.bar(s * 2.1, 0.03, 0, s * 2.1, 2.36, 0, 0.022, 0.018, 6).box(s * 2.1 - 0.03, 0, -0.32, s * 2.1 + 0.03, 0.05, 0.32);
		}
		int n = 2 + k.kind(2);

		for (int i = 0; i < n; i++) {
			double w = 3.9 / n;
			double x0 = -1.95 + i * w;
			double len = 1.75 + k.r(i) * 0.25;
			double phase = k.r(i + 4) * 6;
			k.mat(ImperialTiles.SEAT_CLOTH, i == 1 ? SOFT[k.kind(4)] : 0xFFFAFAF6).scale(1.6).both(true).surface(10, 5, (a, b) -> Kit.p(x0 + 0.05 + a * (w - 0.12), 2.24 - 0.06 * Math.sin((x0 + a * w + 2) * 0.78) - b * len, Math.sin(a * 7 + phase) * 0.07 * (0.3 + b))).both(false);
		}
	}

	// --- For the small ones --------------------------------------------------------------------------

	/** Toys, set in a row by size. Nobody has played with them for some time. */
	private static void toys(Kit k) {
		k.mat(ImperialTiles.SHELL, WHITE).bev(-1.0, 0.0, -0.45, 1.0, 0.42, -0.05, 0.04);

		for (int i = 0; i < 6; i++) {
			double s = 0.2 - i * 0.022;
			double x = -0.8 + i * 0.3;

			if (i == 1) {
				ray(k, x, 0.5, -0.25, 0.55, 0xFF8FA8B4);
			} else if (i == 3) {
				k.mat(CommonTiles.PAINT, 0xFFB25440).at(x, 0.42, -0.25, 90).bev(-0.13, 0.02, -0.06, 0.13, 0.1, 0.06, 0.03).mat(CommonTiles.CANVAS, 0xFFF4F0E4).both(true).quad(Kit.p(-0.02, 0.36, 0), Kit.p(-0.02, 0.12, 0), Kit.p(0.14, 0.12, 0), Kit.p(0.0, 0.36, 0), 0, 0, 1, 1).both(false).end();
			} else {
				k.mat(HomeTiles.BLOCKS).box(x - s / 2, 0.42, -0.25 - s / 2, x + s / 2, 0.42 + s, -0.25 + s / 2);
			}
		}
	}

	/** A low table with four stools and a drawing nobody finished. */
	private static void kidsTable(Kit k) {
		k.mat(ImperialTiles.SHELL, WHITE).lathe(18, 0.3, 0, 0.3, 0.03, 0.09, 0.08, 0.09, 0.4, 0.72, 0.43, 0.74, 0.46, 0.72, 0.49, 0, 0.49);

		for (int i = 0; i < 4; i++) {
			double a = i * Math.PI / 2.0 + 0.5;
			double r = i == 2 ? 1.12 : 0.92;
			k.mat(ImperialTiles.SEAT_CLOTH, SOFT[i]).latheAt(Math.cos(a) * r, 0, Math.sin(a) * r, 10, 0.17, 0, 0.2, 0.05, 0.2, 0.24, 0.14, 0.29, 0, 0.3);
		}

		k.mat(HomeTiles.DRAWINGS).at(0.1, 0.495, 0.1, 25).onTop(-0.24, -0.24, 0.24, 0.24, 0, 0, 0, 0.5, 0.5).end().at(-0.32, 0.496, -0.2, -40).onTop(-0.2, -0.2, 0.2, 0.2, 0, 0.5, 0, 1, 0.5).end();

		for (int i = 0; i < 5; i++) {
			double a = i * 1.3;
			k.mat(CommonTiles.PAINT, Kit.CLOTHS[(i * 3 + 1) % 8]).bar(0.35 + Math.cos(a) * 0.1, 0.505, -0.2 + Math.sin(a) * 0.12, 0.45 + Math.cos(a) * 0.12, 0.505, -0.12 + Math.sin(a) * 0.1, 0.012, 0.012, 4);
		}
	}

	/** A strider to rock on. */
	private static void rocker(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN, 0xFFE0C8A0);

		for (int s = -1; s <= 1; s += 2) {
			k.tube(0.035, 5, false, s * 0.2, 0.16, -0.6, s * 0.2, 0.05, -0.3, s * 0.2, 0.03, 0, s * 0.2, 0.05, 0.3, s * 0.2, 0.18, 0.62);
			k.bar(s * 0.2, 0.05, -0.28, s * 0.11, 0.5, -0.2, 0.03, 0.035, 5).bar(s * 0.2, 0.05, 0.28, s * 0.11, 0.5, 0.2, 0.03, 0.035, 5);
		}

		k.mat(CommonTiles.PAINT, 0xFFCE9A6A).ball(0, 0.58, 0, 0.17, 0.16, 0.36, 10, 6, -90, 90).tube(0.06, 7, false, 0, 0.64, 0.28, 0, 0.95, 0.42, 0, 1.12, 0.44).ball(0, 1.16, 0.52, 0.08, 0.08, 0.15, 8, 5, -90, 90);
		k.mat(CommonTiles.PAINT, 0xFF202226).ball(-0.07, 1.2, 0.54, 0.02, 5, 3).ball(0.07, 1.2, 0.54, 0.02, 5, 3);
		k.mat(CommonTiles.STEEL).bar(-0.18, 0.95, 0.4, 0.18, 0.95, 0.4, 0.016, 0.016, 5);
		k.mat(ImperialTiles.SEAT_CLOTH, SOFT[3]).bev(-0.17, 0.7, -0.2, 0.17, 0.76, 0.14, 0.03);
	}

	/** The bed in a cell: soft, white, bolted down. */
	private static void cot(Kit k) {
		boolean used = k.kind(2) == 1;
		k.mat(ImperialTiles.SHELL, WHITE).bev(-0.5, 0, -1.0, 0.5, 0.34, 1.0, 0.08);
		k.mat(ImperialTiles.FELT).bev(-0.45, 0.33, -0.95, 0.45, 0.46, 0.95, 0.05).mat(CommonTiles.CANVAS, 0xFFFCFCF8).ball(0, 0.48, -0.7, 0.3, 0.08, 0.17, 8, 4, -90, 90);

		if (used) {
			k.mat(ImperialTiles.BLANKET, 0xFFC8CCD0).surface(7, 6, (a, b) -> Kit.p(-0.48 + a * 1.1, 0.5 + 0.08 * Math.abs(Math.sin(a * 6 + b * 5)) - (a > 0.84 ? (a - 0.84) * 2.4 : 0), 0.0 + b * 0.9));
		} else {
			k.mat(ImperialTiles.BLANKET, 0xFFC8CCD0).bev(-0.46, 0.32, 0.4, 0.46, 0.56, 0.9, 0.05);
		}
	}
}
