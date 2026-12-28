package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: kitchens: stoves, sinks, worktops, pots, dishes and food. The small things stand on tables: place them at the table's height. */
final class HomeKitchen {
	private HomeKitchen() {
	}

	static void init() {
		PropModels.add("stove_iron", Kit.of(k -> stoveIron(k, true)));
		PropModels.add("stove_iron_off", Kit.of(k -> stoveIron(k, false)));
		PropModels.add("stove_small", Kit.of(k -> stoveSmall(k, true)));
		PropModels.add("stove_small_off", Kit.of(k -> stoveSmall(k, false)));
		PropModels.add("stove_tiled", Kit.of(k -> stoveTiled(k, true)));
		PropModels.add("stove_tiled_off", Kit.of(k -> stoveTiled(k, false)));
		PropModels.add("counter_1", Kit.of(k -> counter(k, 1)));
		PropModels.add("counter_2", Kit.of(k -> counter(k, 2)));
		PropModels.add("sink", Kit.of(HomeKitchen::sink));
		PropModels.add("kettle", Kit.of(HomeKitchen::kettles));
		PropModels.add("pots_hung", Kit.of(HomeKitchen::potsHung));
		PropModels.add("cups", Kit.of(HomeKitchen::cups));
		PropModels.add("cup_row", Kit.of(HomeKitchen::cupRow));
		PropModels.add("plates", Kit.of(HomeKitchen::plates));
		PropModels.add("meal", Kit.of(HomeKitchen::meal));
		PropModels.add("bread", Kit.of(HomeKitchen::bread));
		PropModels.add("fish_plate", Kit.of(HomeKitchen::fishPlate));
		PropModels.add("fruit_bowl", Kit.of(HomeKitchen::fruitBowl));
		PropModels.add("soup_pot", Kit.of(HomeKitchen::soupPot));
		PropModels.add("basket", Kit.of(HomeKitchen::basket));
		PropModels.add("wash_tub", Kit.of(HomeKitchen::washTub));
	}

	// --- Small ware ------------------------------------------------------------------------------------------

	static int glaze(int v) {
		return new int[] {0xFFFFFFFF, 0xFFE8C8A8, 0xFFB8D8D0, 0xFFD89880, 0xFFC8D0E8}[Math.floorMod(v, 5)];
	}

	/** A cup 0.085 high, with its handle to a side. */
	static void cup(Kit k, double x, double y, double z, int v, boolean handle) {
		int c = glaze(v);
		k.at(x, y, z, Math.floorMod(v * 57, 120) - 60);

		if (v % 4 == 3) {
			k.mat(HomeTiles.ENAMEL, c).lathe(8, 0.036, 0, 0.042, 0.082, 0.036, 0.08, 0.032, 0.03, 0, 0.03);
		} else {
			k.mat(HomeTiles.CROCKERY, c).scale(0.25).lathe(8, 0.028, 0, 0.042, 0.025, 0.044, 0.085, 0.037, 0.083, 0.034, 0.045, 0, 0.045);
		}

		if (handle) {
			k.hoop(0.052, 0.045, 0, 0.022, 0.007, 6, 3, 2);
		}

		k.end();
	}

	/** A cup with something hot in it. */
	private static void full(Kit k, double x, double y, double z, int v) {
		cup(k, x, y, z, v, true);
		k.mat(CommonTiles.WATER_DARK, v % 2 == 0 ? 0xFFB07848 : 0xFF88A070).disc(x, y + 0.068, z, 0.037, 8, true);
	}

	static void plate(Kit k, double x, double y, double z, double r, int v) {
		k.at(x, y, z, v * 37).mat(HomeTiles.ENAMEL, 0xFFD8D4C8).lathe(12, r * 0.6, 0, r, 0.018).mat(HomeTiles.PLATE, v % 5 == 2 ? 0xFFE8C8B0 : 0xFFFFFFFF).disc(0, 0.018, 0, r, 12, true).end();
	}

	static void plateStack(Kit k, double x, double y, double z, int n) {
		for (int i = 0; i < n; i++) {
			k.mat(HomeTiles.ENAMEL, i % 2 == 0 ? 0xFFF0ECE0 : 0xFFC8D4D8).latheAt(x, y + i * 0.016, z, 10, 0.07, 0, 0.113, 0.006, 0.115, 0.014, 0.1, 0.016);
		}

		plate(k, x, y + n * 0.016, z, 0.115, k.v);
	}

	static void bowl(Kit k, double r, double h, int v) {
		k.mat(HomeTiles.CROCKERY, glaze(v)).scale(0.4).lathe(10, r * 0.4, 0, r * 0.42, h * 0.1, r * 0.85, h * 0.55, r, h, r * 0.92, h, r * 0.7, h * 0.45, 0, h * 0.35);
	}

	static void jug(Kit k, double h, int v) {
		double r = h * 0.32;
		k.mat(HomeTiles.CROCKERY, glaze(v)).scale(0.4).lathe(9, r * 0.7, 0, r, h * 0.3, r * 0.95, h * 0.5, r * 0.5, h * 0.78, r * 0.62, h, r * 0.5, h, r * 0.4, h * 0.8, 0, h * 0.75);
		k.bow(r * 0.85, h * 0.4, 0, r * 0.52, h * 0.92, 0, h * 0.22, h * 0.05, 0, h * 0.035, 5, 4).beam(-r * 0.5, h * 0.9, 0, -r * 0.8, h * 1.0, 0, r * 0.4, h * 0.03);
	}

	/** A pot of copper or enamel, open, with two handles. */
	static void pot(Kit k, double r, double h, int tile, int colour) {
		k.mat(tile, colour).lathe(12, r * 0.88, 0, r * 0.98, h * 0.1, r, h * 0.95, r * 1.05, h, r * 0.95, h, r * 0.92, h * 0.3, 0, h * 0.25);
		k.mat(CommonTiles.IRON);

		for (int s = -1; s <= 1; s += 2) {
			k.bow(s * r, h * 0.8, -r * 0.3, s * r, h * 0.8, r * 0.3, s * r * 0.35, 0, 0, r * 0.05, 4, 4);
		}
	}

	private static void lid(Kit k, double r, double y, int tile, int colour) {
		k.mat(tile, colour).lathe(12, r * 1.04, y, r * 0.7, y + r * 0.16, 0, y + r * 0.24).mat(CommonTiles.BOARD_BROWN).ball(0, y + r * 0.32, 0, r * 0.13, 6, 4);
	}

	private static void pan(Kit k, double r, int tile, int colour) {
		// Lying, its handle to +x.
		k.mat(tile, colour).lathe(12, 0, 0, r * 0.8, 0, r, 0.045, r * 0.94, 0.045, r * 0.76, 0.01, 0, 0.01).mat(CommonTiles.IRON).beam(r * 0.95, 0.035, 0, r * 2.1, 0.06, 0, 0.022, 0.014).hoop(r * 2.2, 0.062, 0, 0.022, 0.007, 6, 3, 1);
	}

	/** Kinds: 0 copper, 1 blue enamel, 2 black iron. */
	static void kettle(Kit k, int kind) {
		int tile = kind == 0 ? HomeTiles.COPPER : kind == 1 ? HomeTiles.ENAMEL : CommonTiles.IRON;
		k.mat(tile, kind == 1 ? 0xFF7C9CB8 : 0xFFFFFFFF).scale(0.5).lathe(12, 0.105, 0, 0.13, 0.03, 0.135, 0.09, 0.1, 0.17, 0.055, 0.195, 0.05, 0.205, 0, 0.22);
		k.bar(0.1, 0.07, 0, 0.21, 0.18, 0, 0.032, 0.016, 6);
		k.mat(CommonTiles.BOARD_BROWN).ball(0, 0.235, 0, 0.02, 6, 4);
		k.mat(CommonTiles.IRON).bow(-0.1, 0.15, 0, 0.1, 0.15, 0, 0, 0.24, 0, 0.011, 6, 4);
	}

	private static void kettles(Kit k) {
		kettle(k, k.kind(3));
	}

	// --- Stoves ------------------------------------------------------------------------------------------------

	private static void fire(Kit k, double x0, double y0, double x1, double y1, double z, boolean lit) {
		if (lit) {
			k.mat(HomeTiles.FIRE_WINDOW).bright().onSouth(x0, y0, x1, y1, z, 0, 0, 1, 1).lit();
		} else {
			k.mat(HomeTiles.FIRE_WINDOW, 0xFF382E2A).onSouth(x0, y0, x1, y1, z, 0, 0, 1, 1);
		}
	}

	/** How high the pipe of a stove goes: into the ceiling over it; where there is none, it ends over one's head. */
	private static double flue(Kit k, double x, double z) {
		double roof = k.reach(x, 2.2, z, 0, 1, 0, 9.0);
		return roof > 0.0 ? 2.2 + roof + 0.1 : 2.95;
	}

	/** The kitchen's iron range, 1.3 x 0.85 x 0.75, with a pipe up its back into the ceiling: pots by the number. */
	private static void stoveIron(Kit k, boolean lit) {
		k.mat(CommonTiles.IRON, 0xFFD8DCDC);

		for (int i = 0; i < 4; i++) {
			k.at(i % 2 == 0 ? -0.55 : 0.55, 0, i < 2 ? -0.28 : 0.28).staves(6, 0.045, 0, 0.03, 0.04, 0.05, 0.14).end();
		}

		k.bev(-0.62, 0.12, -0.36, 0.62, 0.8, 0.34, 0.015, Kit.ALL);
		k.mat(HomeTiles.STOVE_FRONT).onSouth(-0.6, 0.2, -0.02, 0.78, 0.345, 0, 0, 1, 1).onSouth(0.02, 0.2, 0.6, 0.78, 0.345, 0, 0, 1, 1);
		fire(k, -0.44, 0.42, -0.17, 0.62, 0.35, lit);
		k.mat(CommonTiles.IRON).onSouth(0.16, 0.42, 0.46, 0.62, 0.35, 0, 0, 0.6, 0.4);
		// The top with rings, a rail for cloths.
		k.mat(CommonTiles.STEEL, 0xFF8A8E90).bev(-0.67, 0.8, -0.38, 0.67, 0.85, 0.38, 0.012, Kit.ALL);
		k.mat(CommonTiles.IRON).latheAt(-0.32, 0.852, 0.02, 14, 0.17, 0, 0.165, 0.008, 0.05, 0.008, 0.05, 0).latheAt(0.3, 0.852, 0.02, 14, 0.17, 0, 0.165, 0.008, 0.05, 0.008, 0.05, 0);

		if (lit) {
			k.mat(CommonTiles.EMBER).bright().disc(-0.32, 0.856, 0.02, 0.05, 8, true).lit();
		}

		k.mat(CommonTiles.STEEL, 0xFFE8C070).bar(-0.6, 0.72, 0.42, 0.6, 0.72, 0.42, 0.013, 0.013, 5).bar(-0.55, 0.72, 0.34, -0.55, 0.72, 0.42, 0.01, 0.01, 4).bar(0.55, 0.72, 0.34, 0.55, 0.72, 0.42, 0.01, 0.01, 4);
		k.mat(HomeTiles.FABRIC_CHECK, HomeModels.cloth(k, 3)).both(true).surface(2, 4, (a, b) -> Kit.p(0.12 + 0.26 * a, 0.735 - Math.abs(b - 0.3) * 0.62, 0.42 + (b < 0.3 ? -0.02 : 0.018 + 0.01 * Math.sin(a * 8)))).both(false);
		// The splash plate and the pipe.
		k.mat(CommonTiles.IRON).box(-0.62, 0.85, -0.38, 0.62, 1.1, -0.355).bev(-0.55, 1.1, -0.4, 0.55, 1.13, -0.2, 0.008, Kit.ALL);
		k.mat(CommonTiles.PIPE, 0xFF70767A).staves(9, 0.085, 0.85, 0.085, 1.0);
		k.at(0.3, 0, -0.27).staves(9, 0.1, 0.85, 0.1, 0.9, 0.075, 0.92, 0.075, 1.9, 0.09, 1.92, 0.09, 1.98, 0.075, 2.0, 0.075, flue(k, 0.3, -0.27)).end();
		k.mat(CommonTiles.STEEL, 0xFFE8C070).at(0.3, 1.45, -0.27).hoop(0, 0, 0.08, 0.035, 0.008, 6, 3, 2).end();

		switch (k.kind(3)) {
			case 0 -> {
				kettle(k.at(-0.32, 0.862, 0.02, 150), k.kind(2));
				k.end();
				pot(k.at(0.3, 0.862, 0.02, 20), 0.15, 0.2, HomeTiles.ENAMEL, 0xFFC86850);
				k.mat(HomeTiles.SOUP).disc(0, 0.16, 0, 0.142, 12, true).mat(CommonTiles.BOARD_BROWN).bar(-0.02, 0.1, 0, 0.1, 0.36, -0.06, 0.01, 0.013, 5).end();
			}
			case 1 -> {
				pot(k.at(-0.32, 0.862, 0.02, 40), 0.17, 0.24, HomeTiles.COPPER, 0xFFFFFFFF);
				lid(k, 0.17, 0.24, HomeTiles.COPPER, 0xFFF0E0D0);
				k.end();
				pan(k.at(0.28, 0.862, 0.04, 35), 0.13, CommonTiles.IRON, 0xFFFFFFFF);
				HarbourGoods.flatFish(k, k.v, 0, 0.014, 0, 0.2, 30);
				k.end();
			}
			default -> {
				kettle(k.at(0.28, 0.862, 0.0, 200), 2);
				k.end();
			}
		}

		cup(k, -0.45, 1.13, -0.3, k.v, true);
		CommonModels.bottle(k, -0.2, 1.13, -0.31, 0.04, 0.2, 0xFF6A9080);
	}

	/** A round stove for small rooms and boats, 0.55 wide, 0.95 high, its pipe to 2.95. */
	private static void stoveSmall(Kit k, boolean lit) {
		int c = k.pick(1, 0xFFFFFFFF, 0xFFB8C8C4, 0xFFD8B0A0);
		k.mat(CommonTiles.IRON, c);

		for (int i = 0; i < 3; i++) {
			double a = Math.toRadians(90 + i * 120);
			k.bar(Math.cos(a) * 0.17, 0.2, Math.sin(a) * 0.17, Math.cos(a) * 0.27, 0, Math.sin(a) * 0.27, 0.035, 0.03, 5);
		}

		k.lathe(12, 0.12, 0.13, 0.22, 0.16, 0.27, 0.24, 0.28, 0.4, 0.25, 0.6, 0.22, 0.75, 0.25, 0.78, 0.26, 0.83, 0.24, 0.85, 0, 0.85);
		k.lathe(12, 0.285, 0.28, 0.295, 0.3, 0.285, 0.32).lathe(12, 0.255, 0.58, 0.265, 0.6, 0.25, 0.62);
		k.mat(CommonTiles.IRON, Kit.shade(c, 0.85)).bev(-0.13, 0.3, 0.2, 0.13, 0.56, 0.29, 0.02);
		fire(k, -0.09, 0.34, 0.09, 0.52, 0.294, lit);
		k.mat(CommonTiles.STEEL, 0xFFE8C070).bar(0.1, 0.43, 0.3, 0.17, 0.43, 0.32, 0.011, 0.014, 5);
		k.mat(CommonTiles.PIPE, 0xFF70767A).at(0, 0, -0.1).staves(8, 0.075, 0.85, 0.065, 0.9, 0.065, 1.7, 0.08, 1.72, 0.08, 1.78, 0.065, 1.8, 0.065, flue(k, 0, -0.1)).end();
		// A tin plate below; wood or dried weed beside it.
		k.mat(CommonTiles.STEEL, 0xFFA09890).box(-0.4, 0, -0.35, 0.4, 0.012, 0.45, Kit.UP | Kit.SIDES);

		if (k.kind(2) == 0) {
			kettle(k.at(0.02, 0.853, 0.08, 40), 1);
			k.end();
		} else {
			pot(k.at(0.0, 0.853, 0.08, 40), 0.11, 0.14, HomeTiles.COPPER, 0xFFFFFFFF);
			k.end();
		}

		for (int i = 0; i < 4; i++) {
			k.mat(CommonTiles.WOOD_GREY).bar(0.5 + (i % 2) * 0.1, 0.05 + (i / 2) * 0.09, -0.2, 0.5 + (i % 2) * 0.1 + k.r(i, -0.04, 0.04), 0.05 + (i / 2) * 0.09, 0.2, 0.05, 0.045, 6);
		}
	}

	/** The great stove of old houses, blue tiles, a warm bench round it; 1.5 x 2.3 x 1.1, pipe to 2.95. */
	private static void stoveTiled(Kit k, boolean lit) {
		int c = k.pick(1, 0xFFFFFFFF, 0xFFE8F0E8, 0xFFFFF0E0);
		// Bench of stone with wood on it.
		k.mat(CommonTiles.ROCK_SALT, 0xFFE8E0D0).box(-0.72, 0, -0.5, 0.72, 0.4, 0.42, Kit.SIDES);
		k.mat(CommonTiles.BOARD_BROWN).bev(-0.77, 0.4, -0.5, -0.5, 0.45, 0.47, 0.01, Kit.ALL).bev(0.5, 0.4, -0.5, 0.77, 0.45, 0.47, 0.01, Kit.ALL).bev(-0.5, 0.4, 0.28, 0.5, 0.45, 0.47, 0.01, Kit.ALL);
		k.mat(HomeTiles.TILES_BLUE, c);
		k.bev(-0.5, 0.4, -0.5, 0.5, 1.4, 0.28, 0.02);
		k.bev(-0.42, 1.48, -0.46, 0.42, 2.12, 0.2, 0.02);
		k.mat(HomeTiles.ENAMEL, 0xFF9CB4C8).bev(-0.55, 1.4, -0.5, 0.55, 1.48, 0.33, 0.025, Kit.ALL).bev(-0.47, 2.12, -0.5, 0.47, 2.2, 0.25, 0.025, Kit.ALL);
		k.latheAt(0, 2.2, -0.12, 8, 0.2, 0, 0.12, 0.05, 0.1, 0.1);
		// The fire door.
		k.mat(CommonTiles.IRON).bev(-0.23, 0.55, 0.27, 0.23, 1.0, 0.315, 0.012);
		k.mat(HomeTiles.STOVE_FRONT).onSouth(-0.21, 0.57, 0.21, 0.98, 0.318, 0, 0, 1, 1);
		fire(k, -0.13, 0.73, 0.08, 0.87, 0.321, lit);
		// The niche where things are kept warm.
		k.mat(CommonTiles.IRON, 0xFF484440).onSouth(-0.24, 1.6, 0.24, 1.95, 0.205, 0, 0, 0.5, 0.4);
		k.mat(HomeTiles.ENAMEL, 0xFF9CB4C8).box(-0.28, 1.57, 0.19, 0.28, 1.6, 0.33).box(-0.28, 1.95, 0.19, 0.28, 1.98, 0.23).box(-0.28, 1.6, 0.19, -0.24, 1.95, 0.225).box(0.24, 1.6, 0.19, 0.28, 1.95, 0.225);
		kettle(k.at(-0.06, 1.6, 0.265, 170).size(0.75), k.kind(3));
		k.end();
		k.mat(CommonTiles.PIPE, 0xFF70767A).at(0, 0, -0.12).staves(9, 0.08, 2.28, 0.08, flue(k, 0, -0.12)).end();
		HomeModels.cushionAt(k, 0.63, 0.5, 0.05, 0, 0, HomeTiles.CUSHION, HomeModels.cloth(k, 5));
		k.mat(HomeTiles.KNIT, HomeModels.cloth(k, 6)).both(true).surface(3, 4, (a, b) -> Kit.p(b < 0.5 ? -0.5 - 0.5 * b : -0.785, b < 0.5 ? 0.46 : 0.46 - (b - 0.5) * 0.6, -0.3 + 0.5 * a + 0.05 * b)).both(false);
	}

	// --- Worktops ------------------------------------------------------------------------------------------------

	/** A kitchen worktop at 0.9, n wide along x, 0.6 deep with its back at z = -0.5; what lies on it by the number. */
	private static void counter(Kit k, int n) {
		int c = Kit.pickOf(k, 1) == Kit.NAVY ? Kit.SALT : k.pick(1, Kit.TEAL, Kit.SALT, Kit.SEA, 0xFFD8B898, Kit.OCHRE);
		double w = n / 2.0;
		k.mat(CommonTiles.WOOD_PAINTED, Kit.shade(c, 0.9)).box(-w + 0.01, 0.08, -0.5, w - 0.01, 0.84, 0.05).box(-w + 0.03, 0, -0.45, w - 0.03, 0.08, 0.0, Kit.SIDES);

		for (int i = 0; i < n; i++) {
			double x = -w + i;

			if ((i + k.v) % 3 == 1) {
				for (int j = 0; j < 3; j++) {
					k.mat(HomeTiles.DRAWER, c).onSouth(x + 0.04, 0.11 + j * 0.24, x + 0.96, 0.34 + j * 0.24, 0.054, 0, 0, 1, 0.5);
				}
			} else {
				k.mat(HomeTiles.DRAWER, c).onSouth(x + 0.04, 0.63, x + 0.96, 0.82, 0.054, 0, 0, 1, 0.5);
				k.mat(HomeTiles.PANEL, c).onSouth(x + 0.04, 0.11, x + 0.49, 0.61, 0.054, 0, 0, 1, 1).onSouth(x + 0.51, 0.11, x + 0.96, 0.61, 0.054, 1, 0, 0, 1);
				k.mat(CommonTiles.STEEL, 0xFFE8C070).ball(x + 0.45, 0.4, 0.07, 0.016, 5, 4).ball(x + 0.55, 0.4, 0.07, 0.016, 5, 4);
			}
		}

		k.mat(HomeTiles.TABLE_TOP, HomeModels.wood(k, 2)).box(-w, 0.84, -0.5, w, 0.9, 0.1);
		k.mat(HomeTiles.TILES_BLUE).box(-w, 0.9, -0.5, w, 1.2, -0.485, Kit.SOUTH | Kit.UP);
		double x = n == 1 ? 0 : -0.5;

		switch (k.kind(4)) {
			case 0 -> {
				k.at(x, 0.9, -0.15, 6).mat(CommonTiles.BOARD_BROWN, 0xFFF0D8B0).bev(-0.24, 0, -0.15, 0.24, 0.025, 0.15, 0.008);
				loaf(k, -0.05, 0.025, 0, 10, 0.9);
				k.mat(CommonTiles.STEEL).at(0.17, 0.028, 0.02, 80).box(-0.09, 0, -0.018, 0.1, 0.006, 0.018).mat(CommonTiles.BOARD_BROWN).box(-0.2, 0, -0.014, -0.09, 0.018, 0.014).end().end();
			}
			case 1 -> {
				k.at(x, 0.9, -0.15);
				HomeKitchen.bowl(k, 0.17, 0.12, k.v);
				k.mat(HomeTiles.LINEN, 0xFFF0DCB8).ball(0, 0.07, 0, 0.13, 0.08, 0.13, 9, 4, 0, 90).end();
				k.mat(CommonTiles.BOARD_BROWN, 0xFFF0D8B0).bar(x + 0.2, 0.935, -0.28, x + 0.3, 0.935, 0.0, 0.03, 0.03, 7);
			}
			case 2 -> {
				HarbourGoods.fish(k.at(x, 0.94, -0.15, 80), 0.42);
				k.end();
				k.mat(CommonTiles.BOARD_BROWN).box(x - 0.26, 0.9, -0.28, x + 0.26, 0.92, -0.02);
			}
			default -> {
				plateStack(k, x - 0.1, 0.9, -0.2, 6);
				cup(k, x + 0.15, 0.9, -0.25, k.v, true);
				cup(k, x + 0.25, 0.9, -0.12, k.v + 2, true);
			}
		}

		if (n > 1) {
			HomeModels.jar(k, 0.25, 0.9, -0.38, 0.06, 0.2, k.v);
			HomeModels.jar(k, 0.4, 0.9, -0.38, 0.07, 0.24, k.v + 1);
			HomeModels.jar(k, 0.56, 0.9, -0.38, 0.06, 0.18, k.v + 2);
			jug(k.at(0.8, 0.9, -0.33), 0.27, k.v + 1);
			k.bar(0.02, 0.2, 0, 0.05, 0.38, 0.01, 0.006, 0.009, 4).bar(-0.02, 0.2, 0.01, -0.05, 0.36, 0.02, 0.006, 0.01, 4).end();
		}
	}

	/** 0 a stone basin on brick feet with a hand pump, 1 an enamel basin in a cupboard with taps; 1 wide, back at z = -0.5. */
	private static void sink(Kit k) {
		if (k.kind(2) == 0) {
			k.mat(CommonTiles.ROCK_SALT, 0xFFE0D8C8).box(-0.42, 0, -0.45, -0.24, 0.62, 0.05).box(0.24, 0, -0.45, 0.42, 0.62, 0.05);
			basin(k, 0.5, 0.62, 0.86, -0.5, 0.12, HomeTiles.ENAMEL, 0xFFD8CCB4);
			k.mat(CommonTiles.IRON).at(0.0, 0.86, -0.42).staves(8, 0.06, 0, 0.05, 0.05, 0.045, 0.3, 0.06, 0.32, 0.03, 0.4).bar(0, 0.22, 0.02, 0, 0.2, 0.2, 0.022, 0.02, 6).bar(0, 0.2, 0.2, 0, 0.12, 0.21, 0.02, 0.02, 6);
			k.tube(0.013, 5, false, 0, 0.4, 0, 0.12, 0.5, 0, 0.3, 0.42, 0, 0.36, 0.25, 0).end();
			CommonModels.metalBox(k.at(0, 0, -0.18), 0.4, 0.3, 0.35, Kit.GREY, false);
			k.end();
		} else {
			int c = k.pick(1, Kit.TEAL, Kit.SALT, Kit.SEA);
			k.mat(CommonTiles.WOOD_PAINTED, Kit.shade(c, 0.9)).box(-0.48, 0.06, -0.5, 0.48, 0.62, 0.04);
			k.mat(HomeTiles.CURTAIN, HomeModels.cloth(k, 3)).scale(0).both(true).surface(8, 1, (a, b) -> Kit.p(-0.44 + 0.88 * a, 0.6 - 0.52 * b, 0.05 + 0.018 * Math.sin(a * 40))).both(false);
			basin(k, 0.5, 0.62, 0.86, -0.5, 0.1, HomeTiles.ENAMEL, 0xFFFFFFFF);
			k.mat(HomeTiles.TILES_BLUE).box(-0.5, 0.86, -0.5, 0.5, 1.3, -0.485, Kit.SOUTH | Kit.UP | Kit.EAST | Kit.WEST);
			k.mat(CommonTiles.STEEL, 0xFFF0D090).tube(0.017, 6, false, 0, 1.05, -0.49, 0, 1.05, -0.38, 0, 1.12, -0.32, 0, 1.12, -0.24, 0, 1.05, -0.2, 0, 1.0, -0.2);

			for (int s = -1; s <= 1; s += 2) {
				k.bar(s * 0.12, 1.03, -0.49, s * 0.12, 1.03, -0.43, 0.014, 0.014, 5).bar(s * 0.12 - 0.035, 1.03, -0.425, s * 0.12 + 0.035, 1.03, -0.425, 0.008, 0.008, 4).bar(s * 0.12, 0.995, -0.425, s * 0.12, 1.065, -0.425, 0.008, 0.008, 4);
			}
		}

		// What waits in it, a cloth over the edge.
		k.mat(CommonTiles.WATER_DARK, 0xFFC0D8D0).onTop(-0.42, -0.4, 0.42, 0.02, 0.76, 0, 0, 1, 0.5);
		plate(k.at(0.12, 0.75, -0.2, 0, 0, 24), 0, 0, 0, 0.12, 1);
		k.end();
		cup(k, -0.2, 0.74, -0.16, k.v, true);
		k.mat(HomeTiles.FABRIC_CHECK, HomeModels.cloth(k, 7)).both(true).surface(2, 3, (a, b) -> Kit.p(-0.36 + 0.2 * a, b < 0.34 ? 0.868 : 0.868 - (b - 0.33) * 0.42, b < 0.34 ? 0.06 + 0.2 * b : 0.135 + 0.01 * Math.sin(a * 7))).both(false);
	}

	/** A trough from -w to w, z0 to z1, open above. */
	private static void basin(Kit k, double w, double y0, double y1, double z0, double z1, int tile, int colour) {
		k.mat(tile, colour);
		double t = 0.06;
		k.box(-w, y0, z0, w, y1, z0 + t).box(-w, y0, z1 - t, w, y1, z1).box(-w, y0, z0 + t, -w + t, y1, z1 - t).box(w - t, y0, z0 + t, w, y1, z1 - t).box(-w + t, y0, z0 + t, w - t, y0 + 0.05, z1 - t, Kit.UP | Kit.DOWN);
	}

	/** An iron bar on a wall with pots, pans, a ladle, herbs; 1.5 wide; the bar 0.75 over the origin's height. */
	private static void potsHung(Kit k) {
		k.mat(CommonTiles.IRON).bar(-0.75, 0.75, -0.38, 0.75, 0.75, -0.38, 0.014, 0.014, 5);

		for (int s = -1; s <= 1; s += 2) {
			k.bar(s * 0.66, 0.75, -0.5, s * 0.66, 0.75, -0.38, 0.012, 0.012, 4).ball(s * 0.76, 0.75, -0.38, 0.022, 6, 4);
		}

		double x = -0.62;

		for (int i = 0; i < 6; i++) {
			int what = (i + k.v) % 6;
			k.mat(CommonTiles.IRON).hoop(x, 0.735, -0.38, 0.022, 0.006, 6, 3, 0);

			switch (what) {
				case 0, 3 -> {
					double r = what == 0 ? 0.13 : 0.1;
					// Hanging by its handle, the bottom to the room.
					k.at(x, 0.72, -0.39, 0, 0, k.r(i, -5, 5)).at(0, -r * 2.2, 0, 0, -90, 0).at(0, 0, 0, -90);
					pan(k, r, what == 0 ? HomeTiles.COPPER : CommonTiles.IRON, 0xFFFFFFFF);
					k.end().end().end();
				}
				case 1 -> {
					k.at(x, 0.72, -0.38, 0, 0, k.r(i, -4, 4)).mat(CommonTiles.STEEL).beam(0, 0, 0, 0, -0.32, 0.01, 0.018, 0.008).ball(0, -0.36, 0.02, 0.05, 0.045, 0.05, 8, 3, -90, 10).end();
					x -= 0.05;
				}
				case 2 -> {
					k.at(x, 0.71, -0.38, k.r(i, -20, 20)).at(0, -0.3, 0);
					pot(k, 0.11, 0.16, HomeTiles.COPPER, 0xFFFFE8D8);
					k.mat(CommonTiles.IRON).bow(-0.11, 0.14, 0, 0.11, 0.14, 0, 0, 0.26, 0, 0.007, 6, 3).end().end();
				}
				case 4 -> {
					k.at(x, 0.72, -0.38, 0, 0, 180).cross(CommonTiles.TUFT, 0xFFC8D098, 0, 0, 0, 0.26, 0.36, 3, 20).end();
				}
				default -> {
					k.at(x, 0.72, -0.38, 0, 0, k.r(i, -4, 4)).mat(CommonTiles.STEEL).beam(0, 0, 0, 0, -0.24, 0, 0.016, 0.008).box(-0.045, -0.36, -0.004, 0.045, -0.24, 0.004).end();
					x -= 0.05;
				}
			}

			x += 0.25;
		}
	}

	// --- On tables -----------------------------------------------------------------------------------------------

	/** Two to four cups; a pot of tea or a bottle with them. */
	private static void cups(Kit k) {
		int kind = k.kind(3);

		if (kind == 0) {
			k.at(0, 0, 0, k.r(1, 0, 360));
			teapot(k);
			k.end();
		} else if (kind == 1) {
			CommonModels.bottle(k, 0.02, 0, -0.04, 0.045, 0.28, k.pick(2, 0xFF5C8870, 0xFF8C5A3C, 0xFF587890));
		}

		int n = 2 + (int) (k.r(3) * 3);

		for (int i = 0; i < n; i++) {
			double a = i * 6.283 / n + k.r(4) * 3;

			if (kind == 2 && i == 0) {
				// One has fallen over.
				k.at(0.1, 0.04, 0.05, 40, 0, 90);
				cup(k, 0, 0, 0, k.v, true);
				k.end();
			} else {
				full(k, Math.cos(a) * 0.19, 0, Math.sin(a) * 0.17, k.v + i * 3);
			}
		}
	}

	/** Twenty-nine cups in a row, no two alike, one of them small; a gap a little right of the middle (0.4). */
	private static void cupRow(Kit k) {
		for (int i = 0; i < 29; i++) {
			double x = -2.28 + i * 0.15;
			k.at(x > 0.27 ? x + 0.26 : x, 0, k.r(i, -0.02, 0.02), k.r(i + 40, 0, 360));

			if (i == 9) {
				k.size(0.7);
			}

			full(k, 0, 0, 0, i * 7 + i / 3);
			k.end();
		}
	}

	private static void teapot(Kit k) {
		k.mat(HomeTiles.CROCKERY, glaze(k.v / 2)).scale(0.45).lathe(10, 0.05, 0, 0.09, 0.03, 0.105, 0.08, 0.08, 0.135, 0.04, 0.15, 0.035, 0.165, 0, 0.17).ball(0, 0.18, 0, 0.018, 6, 4);
		k.bar(0.08, 0.07, 0, 0.17, 0.15, 0, 0.022, 0.012, 6).bow(-0.09, 0.05, 0, -0.07, 0.13, 0, -0.08, 0.02, 0, 0.009, 5, 4);
	}

	/** 0 a stack of clean plates, 1 used plates with forks, 2 bowls in each other. */
	private static void plates(Kit k) {
		switch (k.kind(3)) {
			case 0 -> plateStack(k, 0, 0, 0, 7);
			case 1 -> {
				plate(k, -0.03, 0, 0, 0.13, k.v);
				plate(k.at(0.0, 0.022, 0.01, 0, 2, 3), 0, 0, 0, 0.12, k.v + 1);
				k.end();
				k.mat(CommonTiles.STEEL).at(0.02, 0.05, 0.0, 30).box(-0.1, 0, -0.008, 0.07, 0.006, 0.008).box(0.07, 0, -0.016, 0.12, 0.006, 0.016).end();
				cup(k, 0.19, 0, -0.06, k.v, true);
			}
			default -> {
				for (int i = 0; i < 3; i++) {
					bowl(k.at(0, i * 0.035, 0), 0.11 - i * 0.004, 0.075, k.v + i);
					k.end();
				}
			}
		}
	}

	/** A plate with food and what one eats with; the kind of food is the number (fish, bread and cheese, sea fruit, stew). */
	static void serving(Kit k, int which) {
		plate(k, 0, 0, 0, 0.14, 0);
		int q = Math.floorMod(which, 4);
		double u = (q & 1) * 0.5;
		double v = (q >> 1) * 0.5;
		k.mat(HomeTiles.MEALS);
		k.onTop(-0.135, -0.135, 0.135, 0.135, 0.021, u, v, u + 0.5, v + 0.5);

		switch (q) {
			case 0 -> HarbourGoods.fish(k.other(k.v + 3).at(0, 0.035, 0, 75), 0.2);
			case 1 -> {
				k.at(0, 0, 0).mat(HomeTiles.CRUMB).box(-0.08, 0.02, -0.03, 0.02, 0.05, 0.05).mat(CommonTiles.PAINT, 0xFFE8C060).at(0.05, 0.02, 0.02, 20).box(-0.03, 0, -0.05, 0.03, 0.04, 0.04).end();
			}
			case 2 -> k.at(0, 0, 0).mat(HomeTiles.FRUIT, 0xFFD87858).ball(-0.04, 0.05, 0, 0.035, 7, 5).mat(HomeTiles.FRUIT, 0xFF9C70A0).ball(0.035, 0.05, 0.03, 0.035, 7, 5).mat(HomeTiles.FRUIT, 0xFFE8C058).ball(0.01, 0.05, -0.045, 0.035, 7, 5);
			default -> {
				k.at(0, 0, 0);
				bowl(k, 0.1, 0.07, k.v);
				k.mat(HomeTiles.SOUP).disc(0, 0.055, 0, 0.088, 10, true);
			}
		}

		k.end();
		k.mat(CommonTiles.STEEL).box(0.175, 0, -0.09, 0.187, 0.006, 0.05).box(0.166, 0, 0.05, 0.196, 0.006, 0.1);
	}

	/** Dinner for one: plate, spoon, cup, a piece of bread; the number is the dish (4). */
	private static void meal(Kit k) {
		serving(k, k.kind(4));
		full(k, -0.18, 0, -0.14, k.v);
		k.mat(HomeTiles.CRUMB).at(0.13, 0, -0.17, 30).box(-0.05, 0, -0.035, 0.05, 0.025, 0.035).mat(HomeTiles.BREAD).box(-0.054, 0, -0.039, 0.054, 0.02, 0.039, Kit.SIDES).end();
	}

	static void loaf(Kit k, double x, double y, double z, double yaw, double s) {
		k.at(x, y, z, yaw).size(s).mat(HomeTiles.BREAD).scale(0.4);
		k.surface(8, 4, (a, b) -> {
			double t = Math.pow(Math.sin(Math.PI * Math.clamp(a, 0.0, 1.0)), 0.45);
			double lat = Math.PI * b;
			return Kit.p((a - 0.5) * 0.34, 0.12 * t * Math.sin(lat) * (1 + 0.05 * Math.sin(a * 24)), -Math.cos(lat) * 0.085 * t);
		}).end();
	}

	/** 0 a loaf on a board, cut, 1 a basket of small loaves, 2 flat breads in a pile. */
	private static void bread(Kit k) {
		switch (k.kind(3)) {
			case 0 -> {
				k.mat(CommonTiles.BOARD_BROWN, 0xFFF0D8B0).bev(-0.24, 0, -0.14, 0.24, 0.024, 0.14, 0.008).bar(0.22, 0.012, 0, 0.32, 0.012, 0, 0.018, 0.016, 5);
				k.mat(HomeTiles.BREAD).scale(0.4).at(-0.07, 0.024, 0).surface(5, 4, (a, b) -> {
					double t = Math.pow(Math.sin(Math.PI * Math.min(0.5, a * 0.62)), 0.45);
					return Kit.p((a - 0.5) * 0.26, 0.13 * t * Math.sin(Math.PI * b), -Math.cos(Math.PI * b) * 0.09 * t);
				});
				k.mat(HomeTiles.CRUMB).scale(0);
				slice(k, 0.13);
				k.end();

				for (int i = 0; i < 2; i++) {
					k.at(0.13 + i * 0.035, 0.03 + i * 0.012, 0.01 * i, 0, 0, -78).mat(HomeTiles.CRUMB).scale(0);
					slice(k, 0.011);
					k.at(0, 0, 0, 180);
					slice(k, 0.011);
					k.end().end();
				}

				k.mat(CommonTiles.STEEL).at(0.02, 0.028, 0.12, 6).box(-0.08, 0, -0.012, 0.12, 0.006, 0.014).mat(CommonTiles.BOARD_BROWN).box(-0.18, 0, -0.012, -0.08, 0.018, 0.012).end();
			}
			case 1 -> {
				basketBody(k, 0.24, 0.16, 0.13);

				for (int i = 0; i < 7; i++) {
					double a = i * 1.05;
					loaf(k, i == 6 ? 0 : Math.cos(a) * 0.13, i == 6 ? 0.14 : 0.08, i == 6 ? 0 : Math.sin(a) * 0.08, k.r(i, 0, 180), 0.45);
				}
			}
			default -> {
				for (int i = 0; i < 6; i++) {
					double x = k.r(i, -0.02, 0.02);
					double z = k.r(i + 6, -0.02, 0.02);
					k.mat(HomeTiles.BREAD).latheAt(x, i * 0.022, z, 10, 0.13, 0, 0.145, 0.01, 0.13, 0.021, 0, 0.024);
				}
			}
		}
	}

	/** The cut end of a loaf looking to +x, x its place. */
	private static void slice(Kit k, double x) {
		org.joml.Vector3f c = Kit.p(x, 0.05, 0);

		for (int i = 0; i < 6; i++) {
			double a = Math.PI * i / 6;
			double b = Math.PI * (i + 1) / 6;
			org.joml.Vector3f p = Kit.p(x, 0.13 * Math.sin(a), -Math.cos(a) * 0.09);
			org.joml.Vector3f q = Kit.p(x, 0.13 * Math.sin(b), -Math.cos(b) * 0.09);
			k.quad(q, c, c, p, 0.2, 0.1, 0.8, 0.9);
		}

		k.quad(Kit.p(x, 0.05, 0), Kit.p(x, 0, 0.09), Kit.p(x, 0, -0.09), Kit.p(x, 0.05, 0), 0.1, 0.1, 0.9, 0.9);
	}

	/** A big baked fish on a dish with herbs. */
	private static void fishPlate(Kit k) {
		k.mat(HomeTiles.CROCKERY, glaze(k.v)).scale(0.5).at(0, 0, 0).surface(16, 2, (a, b) -> {
			double t = -Math.PI * 2 * a;
			double r = 0.6 + 0.4 * b;
			return Kit.p(Math.cos(t) * 0.28 * r, 0.01 + 0.035 * b * b, Math.sin(t) * 0.17 * r);
		}).end();
		k.both(true).mat(HomeTiles.ENAMEL, 0xFFE8E4D8).at(0, 0.012, 0).surface(16, 1, (a, b) -> Kit.p(Math.cos(Math.PI * 2 * a) * 0.17 * (1 - b), 0, Math.sin(Math.PI * 2 * a) * 0.1 * (1 - b))).end().both(false);
		k.cross(CommonTiles.TUFT_GREEN, 0xFFFFFFFF, -0.08, 0.01, 0.07, 0.14, 0.07, 2, 20).cross(CommonTiles.TUFT_GREEN, 0xFFFFFFFF, 0.1, 0.01, -0.06, 0.14, 0.07, 2, 60);

		for (int i = 0; i < 1 + k.kind(2); i++) {
			HarbourGoods.fish(k.other(i * 7 + k.v).at(0, 0.055, -0.05 + i * 0.09, 84 + i * 6, 0, 0), 0.44 - i * 0.08);
			k.end();
		}

		k.mat(HomeTiles.FRUIT, 0xFFF0D860);

		for (int i = 0; i < 4; i++) {
			k.latheAt(-0.16 + i * 0.1, 0.025, 0.1 - (i % 2) * 0.01, 7, 0.028, 0, 0.028, 0.01, 0, 0.012);
		}
	}

	/** A bowl of sea fruit; one has rolled out. */
	private static void fruitBowl(Kit k) {
		bowl(k, 0.19, 0.12, k.v);

		for (int i = 0; i < 9; i++) {
			double a = i * 1.05;
			double d = i < 6 ? 0.1 : i < 8 ? 0.045 : 0.27;
			double y = i < 6 ? 0.12 : i < 8 ? 0.17 : 0.04;
			fruit(k, Math.cos(a + (i > 5 ? 2 : 0)) * d, y, Math.sin(a + (i > 5 ? 2 : 0)) * d, 0.045, k.v + i);
		}
	}

	/** Sea fruit of five kinds by number, with a little stalk. */
	static void fruit(Kit k, double x, double y, double z, double r, int v) {
		int q = Math.floorMod(v, 5);
		int c = new int[] {0xFFE07850, 0xFFE8C058, 0xFFA878A8, 0xFFA0B868, 0xFFD8506C}[q];
		k.at(x, y, z, v * 71 % 360, v * 37 % 40 - 20, 0).mat(HomeTiles.FRUIT, c).ball(0, 0, 0, r, r * (q == 2 ? 1.25 : 0.92), r, 8, 5, -90, 90);
		k.mat(CommonTiles.TUFT_GREEN).both(true).onSouth(-r * 0.6, r * 0.8, r * 0.6, r * 1.6, 0, 0.2, 0.3, 0.8, 1).both(false).end();
	}

	/** The same without its stalk, with few faces: for crates full of it. */
	static void fruitOnly(Kit k, double x, double y, double z, double r, int v) {
		int q = Math.floorMod(v, 5);
		k.mat(HomeTiles.FRUIT, new int[] {0xFFE07850, 0xFFE8C058, 0xFFA878A8, 0xFFA0B868, 0xFFD8506C}[q]).ball(x, y, z, r, r * 0.92, r, 6, 2, -5, 90);
	}

	/** The pot in the middle of the table, soup in it, a ladle, bowls. */
	private static void soupPot(Kit k) {
		int kind = k.kind(3);

		// (From 30 on: nothing in it; from 33 on it stands on its head as well.)
		if (k.v >= 33) {
			k.at(0, 0.2, 0, 0, 180, 0);
		}

		pot(k, 0.18, 0.2, kind == 1 ? HomeTiles.ENAMEL : kind == 0 ? HomeTiles.COPPER : CommonTiles.IRON, kind == 1 ? 0xFF7C9CB8 : 0xFFFFFFFF);

		if (k.v >= 33) {
			k.mat(kind == 1 ? HomeTiles.ENAMEL : kind == 0 ? HomeTiles.COPPER : CommonTiles.IRON, kind == 1 ? 0xFF6C8AA4 : 0xFFE0E0E0).disc(0, 0.0, 0, 0.16, 12, false).end();
		}

		if (k.v >= 30) {
			return;
		}

		k.mat(HomeTiles.SOUP).disc(0, 0.165, 0, 0.17, 12, true);
		k.mat(CommonTiles.STEEL).bar(0.05, 0.12, 0.03, 0.2, 0.33, 0.09, 0.008, 0.01, 4).hoop(0.215, 0.34, 0.096, 0.016, 0.006, 6, 3, 2);
		k.mat(CommonTiles.BOARD_BROWN).lathe(12, 0.22, -0.001, 0.22, 0.012, 0, 0.012);

		for (int i = 0; i < 2; i++) {
			bowl(k.at(i == 0 ? -0.3 : 0.32, 0, i == 0 ? 0.08 : -0.06), 0.09, 0.065, k.v + i);
			k.mat(HomeTiles.SOUP).disc(0, 0.045, 0, 0.077, 10, true).end();
		}
	}

	static void basketBody(Kit k, double w, double d, double h) {
		k.mat(HomeTiles.WICKER).scale(0.4).both(true).surface(14, 2, (a, b) -> {
			double t = -Math.PI * 2 * a;
			double r = 1.0 - 0.2 * b;
			return Kit.p(Math.cos(t) * w * r, h * (1 - b), Math.sin(t) * d * r);
		}).both(false);
		k.at(0, 0.02, 0).surface(14, 1, (a, b) -> Kit.p(Math.cos(-Math.PI * 2 * a) * w * 0.82 * b, 0, Math.sin(-Math.PI * 2 * a) * d * 0.82 * b)).end();
		org.joml.Vector3f[] ring = new org.joml.Vector3f[14];

		for (int i = 0; i < 14; i++) {
			ring[i] = Kit.p(Math.cos(Math.PI * 2 * i / 14) * w, h, Math.sin(Math.PI * 2 * i / 14) * d);
		}

		k.mat(CommonTiles.ROPE, 0xFFE8C890).tube(Math.min(0.02, h * 0.08), 5, true, ring);
	}

	/** A big basket on the floor, 0.7 wide: 0 washing, 1 sea fruit, 2 wool and needles, 3 empty with a handle. */
	private static void basket(Kit k) {
		int kind = k.kind(4);
		basketBody(k, 0.34, 0.27, 0.34);

		switch (kind) {
			case 0 -> {
				for (int i = 0; i < 4; i++) {
					int g = i;
					k.mat(i % 2 == 0 ? HomeTiles.LINEN : HomeModels.print(k, i), HomeModels.cloth(k, i + 5)).both(true).at((i % 2 - 0.5) * 0.24, 0.3, (i / 2 - 0.5) * 0.2, k.r(i, 0, 90)).surface(5, 5, (a, b) -> Kit.p((a - 0.5) * 0.34,
							0.12 * Math.sin(Math.PI * a) * Math.sin(Math.PI * b) + 0.025 * Math.sin(a * 13 + g) + 0.02 * Math.sin(b * 15), (b - 0.5) * 0.3)).end().both(false);
				}

				// A sleeve over the edge.
				k.mat(HomeTiles.LINEN).both(true).surface(2, 3, (a, b) -> Kit.p(0.05 + 0.13 * a, b < 0.4 ? 0.37 : 0.37 - (b - 0.35) * 0.35, 0.2 + 0.11 * Math.min(1, b * 2.2))).both(false);
			}
			case 1 -> {
				for (int i = 0; i < 16; i++) {
					double a = i * 2.4;
					double d = 0.062 * Math.sqrt(i);
					
					if (i % 4 == 0) {
						fruit(k, Math.cos(a) * d, 0.36 - d * 0.25, Math.sin(a) * d * 0.8, 0.065, k.v + i / 5);
					} else {
						fruitOnly(k, Math.cos(a) * d, 0.36 - d * 0.25, Math.sin(a) * d * 0.8, 0.065, k.v + i / 5);
					}
				}
			}
			case 2 -> {
				for (int i = 0; i < 6; i++) {
					double a = i * 1.26;
					k.mat(HomeTiles.YARN, HomeModels.cloth(k, i)).scale(0.3).ball(i == 5 ? 0 : Math.cos(a) * 0.18, i == 5 ? 0.4 : 0.3, i == 5 ? 0 : Math.sin(a) * 0.14, 0.095, 8, 6);
				}

				k.mat(CommonTiles.STEEL).bar(-0.02, 0.34, 0, 0.2, 0.62, 0.05, 0.006, 0.006, 4).bar(0.04, 0.34, 0.03, -0.12, 0.62, 0.08, 0.006, 0.006, 4);
				k.mat(HomeTiles.KNIT, HomeModels.cloth(k, 5)).both(true).surface(2, 4, (a, b) -> Kit.p(-0.12 + 0.2 * a, b < 0.4 ? 0.43 - b * 0.1 : 0.39 - (b - 0.4) * 0.5, 0.05 + 0.25 * Math.min(1, b * 2.4))).both(false);
			}
			default -> k.mat(CommonTiles.ROPE, 0xFFE8C890).bow(-0.33, 0.33, 0, 0.33, 0.33, 0, 0, 0.42, 0, 0.018, 8, 5);
		}
	}

	/** A tin tub on the floor with a washboard, 1.3 long; water and suds in it (1: the bath, with a stool and a towel). */
	private static void washTub(Kit k) {
		boolean bath = k.kind(2) == 1;
		double w = bath ? 0.72 : 0.5;
		double d = bath ? 0.42 : 0.4;
		double h = bath ? 0.5 : 0.34;
		int tile = bath ? HomeTiles.COPPER : CommonTiles.STEEL;
		k.mat(tile).both(true).surface(16, 2, (a, b) -> {
			double t = -Math.PI * 2 * a;
			double r = 1.0 - 0.16 * b;
			double up = bath ? 0.12 * Math.pow(Math.max(0, -Math.cos(t)), 3) * (1 - b) : 0;
			return Kit.p(Math.cos(t) * w * r, h * (1 - b) + up, Math.sin(t) * d * r);
		}).both(false);
		org.joml.Vector3f[] ring = new org.joml.Vector3f[16];

		for (int i = 0; i < 16; i++) {
			double t = Math.PI * 2 * i / 16;
			ring[i] = Kit.p(Math.cos(t) * w, h + (bath ? 0.12 * Math.pow(Math.max(0, -Math.cos(t)), 3) : 0), Math.sin(t) * d);
		}

		k.tube(0.018, 5, true, ring);
		k.mat(CommonTiles.WATER_DARK, 0xFFD0E8E8).at(0, h * 0.72, 0).surface(16, 1, (a, b) -> Kit.p(Math.cos(-Math.PI * 2 * a) * w * 0.94 * b, 0, Math.sin(-Math.PI * 2 * a) * d * 0.94 * b)).end();
		k.mat(HomeTiles.LINEN);

		for (int i = 0; i < 12; i++) {
			double a = i * 2.4;
			double r = 0.085 * Math.sqrt(i + 1);
			k.ball(Math.cos(a) * r * w * 1.7 - 0.05, h * 0.715, Math.sin(a) * r * d * 1.7, k.r(i, 0.07, 0.12), k.r(i + 9, 0.02, 0.055), k.r(i + 18, 0.06, 0.1), 7, 2, 0, 90);
		}

		if (bath) {
			k.mat(HomeTiles.LINEN, HomeModels.cloth(k, 5)).both(true).surface(3, 4, (a, b) -> Kit.p(0.1 + 0.3 * a, b < 0.5 ? h + 0.02 - (0.5 - b) * 0.5 : h + 0.02 - (b - 0.5) * 0.6, b < 0.5 ? d * 0.86 : d * 1.0 + 0.02)).both(false);
			CommonModels.bottle(k, -0.95, 0, 0.1, 0.05, 0.22, 0xFF88B0A0);
		} else {
			k.at(0.1, 0.12, -0.12, 180, 18, 0).mat(CommonTiles.BOARD_BROWN).box(-0.17, 0, -0.012, -0.14, 0.62, 0.012, Kit.ALL, 1).box(0.14, 0, -0.012, 0.17, 0.62, 0.012, Kit.ALL, 1).box(-0.14, 0.5, -0.01, 0.14, 0.6, 0.01);
			k.mat(CommonTiles.CORRUGATED).at(0, 0.25, 0, 0, 0, 90).box(-0.22, -0.14, -0.006, 0.25, 0.14, 0.006).end().end();
			k.mat(HomeTiles.FABRIC_WAVE, HomeModels.cloth(k, 5)).both(true).surface(3, 4, (a, b) -> Kit.p(-0.3 + 0.25 * a, b < 0.4 ? h + 0.03 - 0.1 * (0.4 - b) : h + 0.02 - (b - 0.4) * 0.45, d * 0.8 + (b < 0.4 ? b * 0.3 : 0.1 + 0.01 * Math.sin(a * 9)))).both(false);
		}
	}
}
