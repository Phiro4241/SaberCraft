package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.TechTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: furniture: tables, chairs, beds, cupboards and shelves with what people keep in them. */
final class HomeModels {
	private HomeModels() {
	}

	static void init() {
		PropModels.add("table_plank", Kit.of(HomeModels::tablePlank));
		PropModels.add("table_round", Kit.of(HomeModels::tableRound));
		PropModels.add("table_long", Kit.of(HomeModels::tableLong));
		PropModels.add("table_low", Kit.of(HomeModels::tableLow));
		PropModels.add("table_side", Kit.of(HomeModels::tableSide));
		PropModels.add("chair_wood", Kit.of(HomeModels::chairWood));
		// (What two big hands have whittled for somebody very small.)
		PropModels.add("chair_little", Kit.of(k -> {
			k.at(0, 0, 0).size(0.6);
			chairWood(k);
			k.end();
		}));
		PropModels.add("chair_arm", Kit.of(HomeModels::chairArm));
		PropModels.add("stool", Kit.of(HomeModels::stool));
		PropModels.add("stool_bar", Kit.of(HomeModels::stoolBar));
		PropModels.add("settle", Kit.of(HomeModels::settle));
		PropModels.add("bed_wood", Kit.of(HomeModels::bedWood));
		PropModels.add("bed_iron", Kit.of(HomeModels::bedIron));
		PropModels.add("bed_box", Kit.of(HomeModels::bedBox));
		PropModels.add("bed_child", Kit.of(HomeModels::bedChild));
		PropModels.add("bed_bunk", Kit.of(HomeModels::bedBunk));
		PropModels.add("hammock", Kit.of(HomeModels::hammock));
		PropModels.add("cradle", Kit.of(HomeModels::cradle));
		PropModels.add("wardrobe", Kit.of(HomeModels::wardrobe));
		PropModels.add("chest_drawers", Kit.of(HomeModels::chestDrawers));
		PropModels.add("cupboard", Kit.of(HomeModels::cupboard));
		PropModels.add("bookcase", Kit.of(HomeModels::bookcase));
		PropModels.add("shelf_books", Kit.of(k -> shelf(k, 0)));
		PropModels.add("shelf_jars", Kit.of(k -> shelf(k, 1)));
		PropModels.add("shelf_shells", Kit.of(k -> shelf(k, 2)));
		PropModels.add("shelf_tools", Kit.of(k -> shelf(k, 3)));
		PropModels.add("shelf_crockery", Kit.of(k -> shelf(k, 4)));
		HomeKitchen.init();
		HomeThings.init();
		HomeTrade.init();
	}

	/** The wood a piece is made of, by its i-th chance: brown, silver, dark, reddish. */
	static int wood(Kit k, int i) {
		return k.pick(i, 0xFFFFFFFF, 0xFFE8D0B0, 0xFFB89880, 0xFFD8A888);
	}

	static int cloth(Kit k, int i) {
		return k.pick(i, Kit.CLOTHS);
	}

	/** A printed cloth by chance: waves, checks, flowers. */
	static int print(Kit k, int i) {
		return k.pick(i, HomeTiles.FABRIC_WAVE, HomeTiles.FABRIC_CHECK, HomeTiles.FABRIC_FLOWER);
	}

	// --- Tables --------------------------------------------------------------------------------------------

	/** Four turned or square legs under a top w x d, up to y. */
	private static void legs(Kit k, double w, double d, double y, boolean turned) {
		for (int c = 0; c < 4; c++) {
			double x = (c % 2 == 0 ? -1 : 1) * (w / 2 - 0.08);
			double z = (c < 2 ? -1 : 1) * (d / 2 - 0.08);

			if (turned) {
				k.at(x, 0, z).staves(7, 0.03, 0, 0.045, 0.04, 0.03, 0.1, 0.045, y * 0.45, 0.028, y * 0.52, 0.05, y * 0.6, 0.05, y).end();
			} else {
				k.box(x - 0.04, 0, z - 0.04, x + 0.04, y, z + 0.04, Kit.SIDES, 1);
			}
		}
	}

	/** A cloth over a table: hangs down {@code hang} on all sides, in folds. */
	static void tablecloth(Kit k, double w, double d, double y, double hang) {
		k.both(true);
		k.surface(10, 10, (a, b) -> {
			double px = Kit.overEdge(a, 0.2, w, hang);
			double pz = Kit.overEdge(b, 0.2, d, hang);
			double ox = Math.max(0, Math.abs(px) - w / 2);
			double oz = Math.max(0, Math.abs(pz) - d / 2);
			double wave = 0.02 + 0.018 * Math.sin(px * 17) + 0.018 * Math.sin(pz * 19);
			double x = Math.clamp(px, -w / 2 - 0.012 - (ox > 0 ? 0.02 + wave : 0), w / 2 + 0.012 + (ox > 0 ? 0.02 + wave : 0));
			double z = Math.clamp(pz, -d / 2 - 0.012 - (oz > 0 ? 0.02 + wave : 0), d / 2 + 0.012 + (oz > 0 ? 0.02 + wave : 0));
			return Kit.p(x, y + 0.006 - Math.max(ox, oz) + (ox > 0 && oz > 0 ? -0.04 : 0), z);
		});
		k.both(false);
	}

	/** The kitchen table, its top at 0.76: 0 bare, 1 with a runner, 2 with a cloth. */
	private static void tablePlank(Kit k) {
		int c = wood(k, 1);
		k.at(0, 0, 0, 0, 0, k.kind(3) == 0 ? k.r(2, -0.5, 0.5) : 0);
		k.mat(CommonTiles.BOARD_BROWN, Kit.shade(c, 0.9));
		legs(k, 1.55, 0.86, 0.7, k.r(3) < 0.6);
		k.box(-0.66, 0.58, -0.36, 0.66, 0.7, -0.33).box(-0.66, 0.58, 0.33, 0.66, 0.7, 0.36).box(-0.7, 0.58, -0.33, -0.67, 0.7, 0.33).box(0.67, 0.58, -0.33, 0.7, 0.7, 0.33);
		k.mat(HomeTiles.TABLE_TOP, c).bev(-0.8, 0.7, -0.45, 0.8, 0.76, 0.45, 0.012, Kit.ALL);

		if (k.kind(3) == 1) {
			k.mat(print(k, 4), cloth(k, 5)).both(true).surface(3, 6, (a, b) -> {
				double z = (b - 0.5) * 1.36;
				double o = Math.max(0, Math.abs(z) - 0.45);
				return Kit.p(-0.2 + 0.42 * a + (o > 0 ? 0.01 * Math.sin(a * 9) : 0), 0.766 - o, Math.clamp(z, -0.46 - 0.05 * o, 0.46 + 0.05 * o));
			}).both(false);
		} else if (k.kind(3) == 2) {
			k.mat(print(k, 4), cloth(k, 5));
			tablecloth(k, 1.6, 0.9, 0.762, 0.24);
		}

		k.end();
	}

	/** Round on one foot, top at 0.76: 0 bare, 1 with a small lace cloth, 2 a big cloth to the ground. */
	private static void tableRound(Kit k) {
		int c = wood(k, 1);
		k.mat(CommonTiles.BOARD_BROWN, Kit.shade(c, 0.9)).staves(9, 0.07, 0.12, 0.06, 0.25, 0.09, 0.4, 0.05, 0.5, 0.08, 0.6, 0.16, 0.71);

		for (int i = 0; i < 3; i++) {
			k.at(0, 0, 0, i * 120 + 15).beam(0, 0.2, 0.03, 0, 0.03, 0.4, 0.07, 0.07).box(-0.04, 0, 0.36, 0.04, 0.05, 0.46).end();
		}

		k.mat(HomeTiles.TABLE_TOP, c).lathe(16, 0.5, 0.7, 0.56, 0.72, 0.56, 0.75, 0.55, 0.76).disc(0, 0.76, 0, 0.552, 16, true).disc(0, 0.7, 0, 0.5, 16, false);

		if (k.kind(3) == 1) {
			k.mat(HomeTiles.LACE).both(true).at(0, 0.767, 0, 40).surface(6, 6, (a, b) -> {
				double x = (a - 0.5) * 0.92;
				double z = (b - 0.5) * 0.92;
				double o = Math.max(0, Math.hypot(x, z) - 0.55);
				double f = o > 0 ? 0.565 / Math.hypot(x, z) : 1;
				return Kit.p(x * f, -o, z * f);
			}).end().both(false);
		} else if (k.kind(3) == 2) {
			k.mat(print(k, 4), cloth(k, 5)).both(true).disc(0, 0.768, 0, 0.575, 24, true).surface(24, 3, (a, b) -> {
				double t = -Math.PI * 2 * a;
				double r = 0.575 + b * (0.05 + 0.045 * Math.cos(a * 24 * Math.PI));
				return Kit.p(Math.cos(t) * r, 0.768 - 0.6 * b, Math.sin(t) * r);
			}).both(false);
		}
	}

	/** For many, 2.6 long along x, top at 0.76: a pressed top in three lengths on two graphite stands. */
	private static void tableLong(Kit k) {
		int c = Tech.ENAMELS[new int[] {0, 5, 1, 3}[k.kind(4)]];
		k.mat(TechTiles.GRAPHITE);

		for (int s = -1; s <= 1; s += 2) {
			double x = s * 0.95;
			k.bev(x - 0.06, 0, -0.38, x + 0.06, 0.06, 0.38, 0.015).box(x - 0.045, 0.06, -0.12, x + 0.045, 0.62, 0.12, Kit.SIDES).bev(x - 0.06, 0.6, -0.42, x + 0.06, 0.69, 0.42, 0.02, Kit.ALL);
		}

		k.mat(CommonTiles.STEEL).box(-0.92, 0.3, -0.03, 0.92, 0.36, 0.03, Kit.ALL & ~(Kit.EAST | Kit.WEST));

		for (int i = 0; i < 3; i++) {
			double x = -1.3 + i * 0.87;
			k.mat(TechTiles.ENAMEL, Kit.shade(c, 0.95 + 0.07 * k.r(i + 5))).bev(x, 0.69, -0.47, x + 0.86, 0.76, 0.47, 0.018, Kit.ALL);
		}

		// Worn where the arms lie; a hatch for cables at one end.
		k.mat(TechTiles.HATCH, c).onTop(1.02, -0.16, 1.24, 0.06, 0.762, 0, 0, 1, 1);
	}

	/** Low, before a settle: 0.42 high; 1: a ship's hatch with an iron ring, 2: a crate's lid on blocks. */
	private static void tableLow(Kit k) {
		int kind = k.kind(3);
		int c = wood(k, 1);

		if (kind == 1) {
			k.mat(CommonTiles.WOOD_GREY, 0xFFF0E4D0).bev(-0.5, 0.34, -0.36, 0.5, 0.42, 0.36, 0.015, Kit.ALL);
			k.mat(CommonTiles.IRON).box(-0.51, 0.35, -0.3, -0.46, 0.425, 0.3).box(0.46, 0.35, -0.3, 0.51, 0.425, 0.3).hoop(0.0, 0.43, 0.1, 0.07, 0.012, 10, 4, 1);
			k.mat(CommonTiles.BOARD_GREY);
			legs(k, 0.94, 0.66, 0.34, false);
		} else {
			k.mat(CommonTiles.BOARD_BROWN, Kit.shade(c, 0.9));
			legs(k, 0.95, 0.6, 0.37, kind == 0);
			k.box(-0.4, 0.12, -0.22, 0.4, 0.15, 0.22);
			k.mat(HomeTiles.TABLE_TOP, c).bev(-0.5, 0.37, -0.33, 0.5, 0.42, 0.33, 0.012, Kit.ALL);
		}
	}

	/** A bedside table with a drawer, top at 0.6. */
	private static void tableSide(Kit k) {
		int c = k.pick(1, 0xFFE8D8C0, Kit.TEAL, Kit.SALT, Kit.OCHRE, Kit.PLUM);
		k.mat(CommonTiles.WOOD_PAINTED, c);
		legs(k, 0.48, 0.42, 0.56, k.r(3) < 0.5);
		k.bev(-0.21, 0.34, -0.18, 0.21, 0.56, 0.18, 0.01, Kit.ALL).box(-0.2, 0.12, -0.17, 0.2, 0.15, 0.17);
		k.mat(HomeTiles.DRAWER, c).onSouth(-0.18, 0.36, 0.18, 0.54, 0.183, 0, 0, 1, 0.5);
		k.mat(CommonTiles.WOOD_PAINTED, Kit.shade(c, 1.05)).bev(-0.26, 0.56, -0.23, 0.26, 0.6, 0.23, 0.01, Kit.ALL);

		if (k.r(5) < 0.6) {
			book(k, 0.0, 0.15, 0.0, 0.2, 0.045, 0.15, 14, cloth(k, 7));
		}
	}

	// --- Seats ------------------------------------------------------------------------------------------------

	/** Kitchen chairs, seat at 0.46: 0 slats, 1 a straw seat and painted, 2 a ship's chair with a round back. */
	private static void chairWood(Kit k) {
		int kind = k.kind(3);
		int c = kind == 1 ? k.pick(1, Kit.TEAL, Kit.OCHRE, Kit.SALT, Kit.RED, Kit.SEA) : wood(k, 1);
		int tile = kind == 1 ? CommonTiles.WOOD_PAINTED : CommonTiles.BOARD_BROWN;
		k.mat(tile, c);

		if (kind == 2) {
			for (int i = 0; i < 4; i++) {
				double a = Math.toRadians(45 + i * 90);
				k.bar(Math.cos(a) * 0.17, 0.43, Math.sin(a) * 0.17, Math.cos(a) * 0.26, 0, Math.sin(a) * 0.26, 0.026, 0.02, 6);
			}

			k.lathe(12, 0.2, 0.42, 0.235, 0.435, 0.235, 0.455, 0.22, 0.465, 0, 0.455);

			// A bent back with rods.
			org.joml.Vector3f[] at = new org.joml.Vector3f[7];

			for (int i = 0; i < 7; i++) {
				double a = Math.toRadians(180 + i * 30);
				at[i] = Kit.p(Math.cos(a) * 0.25, i == 0 || i == 6 ? 0.7 : 0.72, Math.sin(a) * 0.25);
				k.bar(Math.cos(a) * 0.2, 0.45, Math.sin(a) * 0.2, Math.cos(a) * 0.25, 0.7, Math.sin(a) * 0.25, 0.012, 0.012, 4);
			}

			k.tube(0.028, 6, false, at);
			k.bev(-0.13, 0.7, -0.275, 0.13, 0.81, -0.235, 0.012, Kit.ALL);
			return;
		}

		for (int s = -1; s <= 1; s += 2) {
			k.box(s * 0.19 - 0.02, 0, 0.16, s * 0.19 + 0.02, 0.44, 0.2, Kit.SIDES, 1).beam(s * 0.19, 0, -0.2, s * 0.19, 0.46, -0.18, 0.04, 0.04).beam(s * 0.19, 0.44, -0.18, s * 0.185, 0.96, -0.25, 0.04, 0.04);
			k.box(s * 0.19 - 0.012, 0.18, -0.18, s * 0.19 + 0.012, 0.21, 0.17);
		}

		k.box(-0.18, 0.26, 0.165, 0.18, 0.29, 0.19).box(-0.18, 0.14, -0.2, 0.18, 0.17, -0.18);

		if (kind == 0) {
			for (int i = 0; i < 3; i++) {
				double y = 0.6 + i * 0.13;
				k.at(0, y, -0.197 - i * 0.0175, 0, -7, 0).box(-0.18, -0.035, -0.01, 0.18, 0.035, 0.01).end();
			}

			k.mat(HomeTiles.TABLE_TOP, c).bev(-0.225, 0.44, -0.215, 0.225, 0.47, 0.215, 0.012, Kit.ALL);

			if (k.r(5) < 0.45) {
				k.mat(print(k, 6), cloth(k, 7)).bev(-0.19, 0.47, -0.17, 0.19, 0.51, 0.18, 0.018);
			}
		} else {
			for (int i = 0; i < 2; i++) {
				k.at(0, 0.64 + i * 0.24, -0.205 - i * 0.032, 0, -7, 0).box(-0.18, -0.03, -0.012, 0.18, 0.05, 0.012).end();
			}

			for (int i = 0; i < 3; i++) {
				k.bar(-0.09 + i * 0.09, 0.66, -0.208, -0.09 + i * 0.09, 0.86, -0.235, 0.011, 0.011, 4);
			}

			k.box(-0.21, 0.41, -0.2, 0.21, 0.44, 0.2);
			k.mat(HomeTiles.WICKER).bev(-0.2, 0.43, -0.18, 0.2, 0.465, 0.19, 0.015);
		}
	}

	/** An armchair with a worn cover, a blanket or a cushion in it; seat at 0.44. */
	private static void chairArm(Kit k) {
		int c = k.pick(1, 0xFF9C5A48, 0xFF5E8480, 0xFFA88A58, 0xFF6A6C84);
		k.mat(CommonTiles.BOARD_BROWN);

		for (int i = 0; i < 4; i++) {
			double x = i % 2 == 0 ? -0.32 : 0.32;
			double z = i < 2 ? -0.3 : 0.3;
			k.at(x, 0, z).staves(6, 0.02, 0, 0.035, 0.12).end();
		}

		k.mat(HomeTiles.CUSHION, c).scale(0.8);
		k.bev(-0.36, 0.12, -0.36, 0.36, 0.32, 0.34, 0.03, Kit.ALL);

		for (int s = -1; s <= 1; s += 2) {
			k.bev(s * 0.35 - 0.085, 0.2, -0.34, s * 0.35 + 0.085, 0.58, 0.34, 0.04).bar(s * 0.355, 0.58, -0.32, s * 0.355, 0.58, 0.36, 0.095, 0.095, 9);
		}

		k.at(0, 0.25, -0.3, 0, -9, 0).bev(-0.38, 0, -0.1, 0.38, 0.78, 0.08, 0.05).bar(-0.36, 0.78, -0.02, 0.36, 0.78, -0.02, 0.1, 0.1, 9).end();
		k.mat(HomeTiles.CUSHION, Kit.shade(c, 1.12)).bev(-0.265, 0.32, -0.24, 0.265, 0.45, 0.36, 0.045);

		switch (k.kind(3)) {
			case 0 -> k.mat(HomeTiles.QUILT).both(true).scale(0.8).surface(4, 6, (a, b) -> {
				double t = b * 1.3;
				double y = t < 0.3 ? 0.72 + t : t < 0.5 ? 1.12 - 0.02 * Math.sin(a * 9) : 1.12 - (t - 0.5) * 1.1;
				double z = t < 0.3 ? -0.5 : t < 0.5 ? -0.5 + (t - 0.3) * 0.7 : -0.28 + (1.12 - y) * 0.15;
				return Kit.p(-0.3 + 0.5 * a + 0.04 * b, y, z);
			}).both(false);
			case 1 -> cushionAt(k, 0.08, 0.62, -0.175, 8, -72, print(k, 8), cloth(k, 9));
			default -> {
				// Where the cover gave way it was patched.
				k.mat(HomeTiles.FABRIC_CHECK, cloth(k, 9)).onTop(-0.15, 0.05, 0.1, 0.28, 0.4525, 0, 0, 0.7, 0.6);
				book(k, 0.355, 0.67, 0.12, 0.2, 0.03, 0.15, 60, cloth(k, 10));
			}
		}
	}

	static void cushionAt(Kit k, double x, double y, double z, double yaw, double pitch, int tile, int colour) {
		k.mat(tile, colour).scale(0.5).at(x, y, z, yaw, pitch, 0);

		for (int s = -1; s <= 1; s += 2) {
			int g = s;
			k.surface(4, 4, (a, b) -> {
				double px = (a - 0.5) * 0.44 * (1 - 0.08 * Math.sin(Math.PI * b));
				double pz = (b - 0.5) * 0.44 * (1 - 0.08 * Math.sin(Math.PI * a));
				double h = 0.085 * Math.pow(Math.sin(Math.PI * a) * Math.sin(Math.PI * b), 0.55);
				return Kit.p(g * px, g * h, pz);
			});
		}

		k.end();
	}

	/** 0 three legs, 1 with a round cushion, 2 a keg with a board; 0.46 high. */
	private static void stool(Kit k) {
		int c = wood(k, 1);

		if (k.kind(3) == 2) {
			k.at(0, 0, 0).size(1);
			CommonModels.barrelBody(k, 0.17, 0.42, 0xFFE8D0B0, false);
			k.end();
			k.mat(HomeTiles.TABLE_TOP, c).lathe(12, 0.19, 0.42, 0.2, 0.43, 0.2, 0.46).disc(0, 0.46, 0, 0.2, 12, true);
			return;
		}

		k.mat(CommonTiles.BOARD_BROWN, Kit.shade(c, 0.88));

		for (int i = 0; i < 3; i++) {
			double a = Math.toRadians(30 + i * 120);
			k.bar(Math.cos(a) * 0.12, 0.42, Math.sin(a) * 0.12, Math.cos(a) * 0.21, 0, Math.sin(a) * 0.21, 0.028, 0.02, 6);
			double b = Math.toRadians(150 + i * 120);
			k.bar(Math.cos(a) * 0.175, 0.16, Math.sin(a) * 0.175, Math.cos(b) * 0.175, 0.16, Math.sin(b) * 0.175, 0.012, 0.012, 4);
		}

		k.mat(HomeTiles.TABLE_TOP, c).lathe(12, 0.17, 0.41, 0.2, 0.42, 0.2, 0.45, 0.19, 0.46).disc(0, 0.46, 0, 0.19, 12, true);

		if (k.kind(3) == 1) {
			k.mat(HomeTiles.CUSHION, cloth(k, 3)).lathe(12, 0.17, 0.455, 0.205, 0.48, 0.18, 0.515, 0.08, 0.525, 0, 0.515);
		}
	}

	/** For a bar, seat at 0.78: 0 wood, 1 iron with leather. */
	private static void stoolBar(Kit k) {
		if (k.kind(2) == 0) {
			int c = wood(k, 1);
			k.mat(CommonTiles.BOARD_BROWN, Kit.shade(c, 0.88));

			for (int i = 0; i < 4; i++) {
				double a = Math.toRadians(45 + i * 90);
				double b = a + Math.PI / 2;
				k.bar(Math.cos(a) * 0.13, 0.74, Math.sin(a) * 0.13, Math.cos(a) * 0.25, 0, Math.sin(a) * 0.25, 0.026, 0.022, 6);
				k.bar(Math.cos(a) * 0.205, 0.28, Math.sin(a) * 0.205, Math.cos(b) * 0.205, 0.28, Math.sin(b) * 0.205, 0.014, 0.014, 4);
			}

			k.mat(HomeTiles.TABLE_TOP, c).lathe(12, 0.16, 0.73, 0.19, 0.74, 0.19, 0.77, 0.18, 0.78).disc(0, 0.78, 0, 0.18, 12, true);
		} else {
			k.mat(CommonTiles.IRON).lathe(12, 0.22, 0, 0.21, 0.03, 0.05, 0.06, 0.032, 0.1, 0.032, 0.7, 0.14, 0.73).hoop(0, 0.26, 0, 0.17, 0.014, 12, 4, 1).bar(-0.17, 0.26, 0, 0.17, 0.26, 0, 0.01, 0.01, 4);
			k.mat(HomeTiles.CUSHION, k.pick(2, 0xFF9C4A3C, 0xFF4E6E70, 0xFF6A4A36)).lathe(14, 0.17, 0.72, 0.2, 0.74, 0.2, 0.78, 0.12, 0.81, 0, 0.8);
		}
	}

	/** A bench with a high back and cushions, 1.8 long; for niches and booths; seat at 0.46. */
	private static void settle(Kit k) {
		int c = wood(k, 1);
		int paint = k.pick(2, 0xFFFFFFFF, Kit.TEAL, Kit.SEA, Kit.RED);
		int tile = paint == 0xFFFFFFFF ? CommonTiles.BOARD_BROWN : CommonTiles.WOOD_PAINTED;
		int tone = paint == 0xFFFFFFFF ? c : paint;
		k.mat(tile, tone);

		for (int s = -1; s <= 1; s += 2) {
			double x = s * 0.88;
			k.box(x - 0.025, 0, -0.32, x + 0.025, 0.42, 0.26, Kit.ALL, 1).box(x - 0.025, 0.42, -0.32, x + 0.025, 1.22, -0.16, Kit.ALL, 1);
			k.box(x - 0.025, 0.42, -0.16, x + 0.025, 0.7, 0.1, Kit.ALL, 1).bev(x - 0.04, 0.7, -0.2, x + 0.04, 0.75, 0.22, 0.012, Kit.ALL);
		}

		k.box(-0.86, 0.4, -0.3, 0.86, 0.44, 0.24).box(-0.86, 0.06, 0.2, 0.86, 0.4, 0.23, Kit.SOUTH | Kit.NORTH);
		k.box(-0.9, 1.2, -0.33, 0.9, 1.26, -0.2);

		for (int i = 0; i < 3; i++) {
			k.mat(paint == 0xFFFFFFFF ? HomeTiles.PANEL_WOOD : HomeTiles.PANEL, tone).onSouth(-0.855 + i * 0.57, 0.6, -0.285 + i * 0.57, 1.2, -0.26, 0, 0, 1, 1);
		}

		k.mat(tile, Kit.shade(tone, 0.9)).box(-0.86, 0.44, -0.3, 0.86, 1.2, -0.262, Kit.NORTH | Kit.SOUTH);
		int seat = cloth(k, 5);
		k.mat(HomeTiles.CUSHION, seat);

		for (int i = 0; i < 3; i++) {
			k.mat(HomeTiles.CUSHION, Kit.shade(seat, 0.94 + 0.08 * k.r(i + 6))).bev(-0.85 + i * 0.57, 0.44, -0.24, -0.29 + i * 0.57, 0.51, 0.24, 0.025);
		}

		cushionAt(k, -0.6, 0.72, -0.16, 10, -72, print(k, 9), cloth(k, 10));

		if (k.r(11) < 0.6) {
			cushionAt(k, 0.55, 0.7, -0.15, -14, -68, print(k, 12), cloth(k, 13));
		}
	}

	// --- Beds --------------------------------------------------------------------------------------------------

	/**
	 * Mattress, pillow and cover on a frame: w wide, from z0 (head) to z1 (foot), the mattress's top at y.
	 *
	 * @param made 0 to 1: how tidily: at 0 the cover is thrown back
	 */
	static void bedding(Kit k, double w, double z0, double z1, double y, int cover, int colour, double made) {
		double x = w / 2;
		k.mat(HomeTiles.TICKING).bev(-x + 0.02, y - 0.17, z0, x - 0.02, y, z1, 0.03, Kit.ALL);
		k.mat(HomeTiles.LINEN).box(-x + 0.03, y - 0.04, z0 + 0.03, x - 0.03, y + 0.008, z1 - 0.03, Kit.UP | Kit.SIDES);
		// The pillow, pressed in the middle.
		double pw = Math.min(0.62, w - 0.2);
		k.mat(HomeTiles.LINEN, k.r(90) < 0.4 ? 0xFFE8D8C0 : 0xFFFFFFFF).at(k.r(91, -0.05, 0.05), y, z0 + 0.24, k.r(92, -8, 8)).surface(6, 4, (a, b) -> {
			double h = 0.13 * Math.pow(Math.sin(Math.PI * a), 0.4) * Math.pow(Math.sin(Math.PI * b), 0.45);
			double dent = 0.05 * Math.exp(-Math.pow((a - 0.5) * 4, 2)) * Math.sin(Math.PI * b);
			return Kit.p((a - 0.5) * pw, h - dent, (b - 0.5) * 0.36);
		}).end();
		// The cover over the sides and the foot.
		double from = z0 + (made > 0.5 ? 0.52 : 0.85);
		double drop = 0.2;
		k.mat(cover, colour).both(true).surface(8, 7, (a, b) -> {
			double px = Kit.overEdge(a, 0.125, w, drop);
			double ox = Math.max(0, Math.abs(px) - x);
			double z = from + (z1 + 0.03 - from) * b;
			double fold = 0.034 + 0.02 * Math.sin(b * 11 + a * 5 + k.v) + 0.014 * Math.sin(a * 17);
			double lift = made > 0.5 ? 0 : 0.07 * Math.exp(-Math.pow(b * 5 - 0.4, 2)) + 0.05 * Math.sin(a * 6 + b * 4) * (1 - b);
			double diag = made > 0.5 ? 0 : (a - 0.5) * 0.4 * (1 - b);
			return Kit.p(Math.clamp(px, -x - 0.015 - ox * 0.08, x + 0.015 + ox * 0.08), y + 0.035 + (ox > 0 ? -ox : fold + lift), z + diag);
		}).both(false);

		if (made > 0.5) {
			// The sheet turned over the cover's edge.
			k.mat(HomeTiles.LINEN).both(true).surface(8, 1, (a, b) -> {
				double px = Kit.overEdge(a, 0.125, w, drop * 0.7);
				double ox = Math.max(0, Math.abs(px) - x);
				return Kit.p(Math.clamp(px, -x - 0.024, x + 0.024), y + (ox > 0 ? 0.06 : 0.108) - ox, from - 0.04 + 0.16 * b);
			}).both(false);
		}
	}

	private static int coverTile(Kit k, int i) {
		return k.pick(i, HomeTiles.QUILT, HomeTiles.KNIT, HomeTiles.FABRIC_WAVE, HomeTiles.FABRIC_CHECK, HomeTiles.QUILT);
	}

	/** An adult's bed of wood, 1.05 x 2.1, its head at -z; lying height 0.55. The number: 0-2 frames, by chance tidy or not. */
	private static void bedWood(Kit k) {
		int kind = k.kind(3);
		int c = wood(k, 1);
		int paint = k.pick(2, Kit.TEAL, Kit.SALT, Kit.OCHRE);
		int tile = kind == 1 ? CommonTiles.WOOD_PAINTED : CommonTiles.BOARD_BROWN;
		int tone = kind == 1 ? paint : c;
		k.mat(tile, tone);
		k.box(-0.52, 0.22, -0.95, -0.47, 0.42, 1.0).box(0.47, 0.22, -0.95, 0.52, 0.42, 1.0);

		for (int e = -1; e <= 1; e += 2) {
			double z = e * 1.0;
			double h = e < 0 ? 1.05 : 0.7;

			for (int s = -1; s <= 1; s += 2) {
				if (kind == 2) {
					// Posts from a ship's rail.
					k.at(s * 0.5, 0, z).staves(7, 0.04, 0, 0.045, 0.3, 0.06, 0.4, 0.035, 0.48, 0.045, h - 0.05, 0.065, h + 0.02, 0.03, h + 0.09, 0, h + 0.1).end();
				} else {
					k.box(s * 0.5 - 0.035, 0, z - 0.035, s * 0.5 + 0.035, h, z + 0.035, Kit.ALL, 1);
				}
			}

			if (kind == 1) {
				k.mat(HomeTiles.PANEL, tone).box(-0.47, 0.3, z - 0.02, 0.47, h - 0.03, z + 0.02, Kit.SOUTH | Kit.NORTH);
				k.mat(tile, tone).bev(-0.55, h - 0.03, z - 0.04, 0.55, h + 0.03, z + 0.04, 0.015, Kit.ALL);
			} else if (kind == 0) {
				k.box(-0.47, h - 0.2, z - 0.02, 0.47, h - 0.06, z + 0.02).box(-0.47, 0.3, z - 0.02, 0.47, 0.48, z + 0.02).box(-0.47, h - 0.4, z - 0.015, 0.47, h - 0.28, z + 0.015);
			} else {
				k.box(-0.47, 0.28, z - 0.02, 0.47, 0.44, z + 0.02).bar(-0.47, h - 0.1, z, 0.47, h - 0.1, z, 0.028, 0.028, 6);

				for (int i = 0; i < 5; i++) {
					k.bar(-0.32 + i * 0.16, 0.44, z, -0.32 + i * 0.16, h - 0.1, z, 0.018, 0.018, 5);
				}
			}
		}

		bedding(k, 0.94, -0.95, 0.96, 0.5, coverTile(k, 5), k.pick(6, 0xFFFFFFFF, 0xFFE0C8A8, 0xFFA8C0BC, 0xFFD89078), k.r(7));
		slippers(k, 0.7, 0.3);
	}

	private static void slippers(Kit k, double x, double z) {
		if (k.r(95) > 0.55) {
			return;
		}

		int c = cloth(k, 96);

		for (int s = 0; s < 2; s++) {
			k.at(x + s * 0.13, 0, z + 0.05 * s, -80 + s * 14).mat(CommonTiles.LEATHER, c).bev(-0.045, 0, -0.13, 0.045, 0.02, 0.13, 0.008).bev(-0.045, 0.02, 0.0, 0.045, 0.065, 0.13, 0.02).end();
		}
	}

	/** Iron bars painted once, a thin mattress; for dormitories and guests. 0.95 x 2.05. */
	private static void bedIron(Kit k) {
		int c = k.pick(1, 0xFF6A6E70, Kit.SALT, 0xFF7A9A98);
		k.mat(CommonTiles.PIPE, c);

		for (int e = -1; e <= 1; e += 2) {
			double z = e * 0.98;
			double h = e < 0 ? 1.0 : 0.72;
			k.tube(0.024, 6, false, -0.45, 0, z, -0.45, h - 0.12, z, -0.4, h - 0.03, z, -0.28, h, z, 0.28, h, z, 0.4, h - 0.03, z, 0.45, h - 0.12, z, 0.45, 0, z);
			k.bar(-0.45, 0.4, z, 0.45, 0.4, z, 0.018, 0.018, 5);

			for (int i = 0; i < 5; i++) {
				k.bar(-0.3 + i * 0.15, 0.4, z, -0.3 + i * 0.15, h - 0.01, z, 0.011, 0.011, 4);
			}

			if (e < 0) {
				k.mat(CommonTiles.STEEL, 0xFFE8C070).ball(-0.4, h, z, 0.035, 6, 4).ball(0.4, h, z, 0.035, 6, 4).mat(CommonTiles.PIPE, c);
			}
		}

		k.box(-0.47, 0.3, -0.97, -0.44, 0.36, 0.97).box(0.44, 0.3, -0.97, 0.47, 0.36, 0.97);
		bedding(k, 0.86, -0.94, 0.94, 0.48, k.pick(5, HomeTiles.KNIT, HomeTiles.FABRIC_CHECK, HomeTiles.LINEN), cloth(k, 6), k.r(7));
	}

	/** A bed in a cupboard with curtains and drawers below: 2.15 x 1.3, 2.2 high, its open side to +z, the head at +x. */
	private static void bedBox(Kit k) {
		int paint = k.pick(1, Kit.TEAL, Kit.SEA, Kit.RED, 0xFFD8C8A8);
		int c = Kit.shade(paint, 0.95);
		k.at(0, 0, 0, -90);
		k.mat(CommonTiles.WOOD_PAINTED, c);
		k.box(-0.66, 0, -1.08, -0.62, 2.2, 1.08, Kit.ALL, 1).box(-0.62, 0, -1.08, 0.62, 2.2, -1.03, Kit.ALL, 1).box(-0.62, 0, 1.03, 0.62, 2.2, 1.08, Kit.ALL, 1);
		k.bev(-0.7, 2.16, -1.13, 0.72, 2.24, 1.13, 0.02, Kit.ALL);
		// The open side: posts, a low board with a drawer, an arch of carved wood above.
		k.box(0.6, 0.0, -1.05, 0.66, 0.5, 1.05).box(0.6, 0.5, -1.05, 0.66, 2.16, -0.9, Kit.ALL, 1).box(0.6, 0.5, 0.9, 0.66, 2.16, 1.05, Kit.ALL, 1);
		k.mat(HomeTiles.DRAWER, paint).onEast(-0.85, 0.08, -0.02, 0.42, 0.664, 0, 0, 1, 0.5).onEast(0.02, 0.08, 0.85, 0.42, 0.664, 0, 0, 1, 0.5);
		k.mat(CommonTiles.WOOD_PAINTED, c).both(true).surface(8, 1, (a, b) -> Kit.p(0.65, 2.16 - b * (0.12 + 0.24 * Math.pow(Math.abs(a - 0.5) * 2, 2.5)), 0.9 - 1.8 * a)).both(false);
		bedding(k, 1.2, -1.0, 1.0, 0.62, coverTile(k, 5), k.pick(6, 0xFFFFFFFF, 0xFFE0C8A8, 0xFFA8C0BC), k.r(7));
		// Curtains drawn to both sides, a shelf inside with a book and a dead lamp.
		int cloth = cloth(k, 8);
		k.mat(CommonTiles.IRON).bar(0.6, 1.98, -0.92, 0.6, 1.98, 0.92, 0.014, 0.014, 5);

		for (int s = -1; s <= 1; s += 2) {
			int g = s;
			k.mat(HomeTiles.CURTAIN, cloth).scale(0).both(true).surface(6, 3, (a, b) -> Kit.p(0.57 + 0.035 * Math.cos(a * Math.PI * 6), 1.98 - 1.42 * b, g * (0.9 - (0.34 - 0.1 * Math.sin(b * Math.PI)) * a))).both(false);
		}

		k.mat(CommonTiles.BOARD_BROWN).box(-0.62, 1.35, -0.95, -0.44, 1.38, -0.1);
		book(k, -0.53, 1.38, -0.4, 0.16, 0.04, 0.12, 5, cloth(k, 12));
		book(k, -0.53, 1.42, -0.4, 0.15, 0.03, 0.11, 20, cloth(k, 13));
		k.at(-0.53, 1.38, -0.75);
		CommonLamps.lantern(k, 6, 0.05, 0.13, false, 0xFFFFFFFF);
		k.end();
		k.mat(HomeTiles.PHOTOS).at(-0.615, 1.7, 0.1, 90).quarter(k.kind(4), -0.1, -0.12, 0.1, 0.12, 0).end();
		k.end();
	}

	/** A child's bed, 0.75 x 1.5, painted, with a toy. */
	private static void bedChild(Kit k) {
		int paint = k.pick(1, Kit.TEAL, Kit.OCHRE, Kit.SALT, Kit.RED, Kit.SEA);
		k.mat(CommonTiles.WOOD_PAINTED, paint);

		for (int e = -1; e <= 1; e += 2) {
			double z = e * 0.72;
			double h = e < 0 ? 0.78 : 0.55;
			k.box(-0.38, 0, z - 0.025, -0.33, h, z + 0.025, Kit.ALL, 1).box(0.33, 0, z - 0.025, 0.38, h, z + 0.025, Kit.ALL, 1);
			// A board with a rounded upper edge and a sign cut into it.
			int g = e;
			k.surface(6, 1, (a, b) -> Kit.p(-0.34 + 0.68 * a, b < 0.5 ? h - 0.05 + 0.12 * Math.sin(Math.PI * a) : 0.2, 0.012 + z));
			k.surface(6, 1, (a, b) -> Kit.p(0.34 - 0.68 * a, b < 0.5 ? h - 0.05 + 0.12 * Math.sin(Math.PI * a) : 0.2, -0.012 + z));
			k.surface(6, 1, (a, b) -> Kit.p(-0.34 + 0.68 * a, h - 0.05 + 0.12 * Math.sin(Math.PI * a), -0.012 + 0.024 * b + z));

			if (e > 0) {
				k.mat(HomeTiles.BLOCKS).quarter(k.kind(4), -0.09, 0.3, 0.09, 0.48, z + 0.016).mat(CommonTiles.WOOD_PAINTED, paint);
			}
		}

		k.box(-0.37, 0.18, -0.7, -0.33, 0.34, 0.7).box(0.33, 0.18, -0.7, 0.37, 0.34, 0.7);
		bedding(k, 0.66, -0.69, 0.69, 0.4, k.pick(5, HomeTiles.QUILT, HomeTiles.FABRIC_FLOWER, HomeTiles.KNIT, HomeTiles.QUILT), k.pick(6, 0xFFFFFFFF, 0xFFE0C8A8, 0xFFA8C8C0), k.r(7));

		switch (k.kind(5)) {
			case 0 -> HomeThings.doll(k.at(0.15, 0.44, -0.28, 30, -60, 0), k.v);
			case 1 -> HomeThings.toyBoat(k.at(-0.12, 0.45, 0.2, 40), 0.7, k.v);
			case 2 -> CommonWild.shell(k.at(0.2, 0.44, 0.1), 0, 0, 0, 0.1);
			case 3 -> {
				k.at(0.1, 0.44, 0.1, 20).mat(HomeTiles.DRAWINGS).quarter(k.kind(4), 0, 0, 0, 0, 0).onTop(-0.12, -0.12, 0.12, 0.12, 0.02, 0, 0, 0.5, 0.5);
			}
			default -> k.at(0, 0, 0);
		}

		k.end();
	}

	/** Two beds over each other, 0.95 x 2.05 x 1.9, with a ladder at +z's end; lying heights 0.42 and 1.4. */
	private static void bedBunk(Kit k) {
		int c = wood(k, 1);
		k.mat(CommonTiles.BOARD_BROWN, c);

		for (int i = 0; i < 4; i++) {
			double x = i % 2 == 0 ? -0.46 : 0.46;
			double z = i < 2 ? -1.0 : 1.0;
			k.box(x - 0.035, 0, z - 0.035, x + 0.035, 1.9, z + 0.035, Kit.ALL, 1);
		}

		for (int level = 0; level < 2; level++) {
			double y = 0.18 + level * 0.98;
			k.box(-0.485, y, -0.98, -0.44, y + 0.16, 0.98).box(0.44, y, -0.98, 0.485, y + 0.16, 0.98).box(-0.44, y, -1.02, 0.44, y + 0.16, -0.98).box(-0.44, y, 0.98, 0.44, y + 0.16, 1.02).box(-0.44, y, -0.98, 0.44, y + 0.02, 0.98, Kit.DOWN);
			Kit o = k.other(k.v + level * 31);
			bedding(o, 0.84, -0.94, 0.94, y + 0.26, coverTile(o, 5), k.pick(6 + level, 0xFFFFFFFF, 0xFFE0C8A8, 0xFFA8C0BC, 0xFFC8A0A0), o.r(7));
			k.mat(CommonTiles.BOARD_BROWN, c);
		}

		k.box(-0.44, 1.72, -1.02, 0.44, 1.82, -0.98).box(0.44, 1.6, -0.98, 0.475, 1.68, 0.2);

		for (int i = 0; i < 4; i++) {
			k.bar(0.12, 0.4 + i * 0.32, 1.045, 0.44, 0.4 + i * 0.32, 1.045, 0.018, 0.018, 5);
		}

		k.box(0.1, 0.1, 1.02, 0.14, 1.75, 1.06, Kit.ALL, 1);
		// What the two have pinned up and put below.
		k.mat(HomeTiles.DRAWINGS).at(-0.2, 1.06, -0.974, 0, 0, 4).quarter(k.kind(4), -0.13, -0.13, 0.13, 0.13, 0).end();
		k.mat(CommonTiles.WOOD_GREY).at(0.1, 0, 0.5, 5);
		CommonModels.crate(k, 0.6, 0.17, 0.4, CommonTiles.WOOD_GREY, 0xFFFFFFFF, true);
		k.end();
		k.mat(CommonTiles.CANVAS, cloth(k, 12)).at(-0.49, 1.2, 0.6, -90).both(true).surface(2, 2, (a, b) -> Kit.p(-0.14 + 0.3 * a, 0.12 - 0.42 * b, 0.02 + 0.02 * a * b)).both(false).end();
	}

	/** Slung along x between two hooks 2.9 apart at 1.5; lying height 0.75. */
	private static void hammock(Kit k) {
		int c = cloth(k, 1);
		k.mat(k.r(2) < 0.6 ? CommonTiles.CANVAS : HomeTiles.FABRIC_WAVE, c).both(true).surface(8, 4, (a, b) -> {
			double x = -1.0 + 2.0 * a;
			double t = Math.sin(Math.PI * a);
			double w = 0.1 + 0.36 * Math.pow(t, 0.6);
			double q = (b - 0.5) * 2;
			return Kit.p(x, 1.05 - 0.36 * t + q * q * (0.24 * t), q * w);
		}).both(false);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.ROPE);

			for (int i = -2; i <= 2; i++) {
				k.bar(s * 1.0, 1.05, i * 0.045, s * 1.25, 1.32, 0, 0.008, 0.008, 3);
			}

			// Its rope goes to the wall there; where there is none, to a post of its own.
			boolean wall = k.reaches(s * 1.3, 1.5, 0, s, 0, 0, 1.8);
			double end = 1.3 + (wall ? k.reach(s * 1.3, 1.5, 0, s, 0, 0, 1.8) : 0.2);
			k.rope(s * 1.25, 1.32, 0, s * (end - 0.03), 1.5, 0, 0.01, 0.018, 2).hoop(s * 1.25, 1.33, 0, 0.03, 0.012, 6, 4, 0);
			k.mat(CommonTiles.IRON).bar(s * (end - 0.08), 1.52, 0, s * end, 1.52, 0, 0.025, 0.025, 5);

			if (!wall) {
				double foot = 1.4 - k.reach(s * 1.55, 1.4, 0, 0, -1, 0, 3.0);
				foot = foot > 1.39 ? 0.0 : foot;
				k.mat(CommonTiles.WOOD_GREY).bar(s * 1.55, foot - 0.04, 0, s * 1.55, 1.66, 0, 0.055, 0.045, 6);
				k.bar(s * 1.55, foot + 0.02, -0.34, s * 1.55, foot + 0.5, 0, 0.03, 0.03, 5).bar(s * 1.55, foot + 0.02, 0.34, s * 1.55, foot + 0.5, 0, 0.03, 0.03, 5);
				k.bar(s * 1.55, foot + 0.03, -0.38, s * 1.55, foot + 0.03, 0.38, 0.035, 0.035, 5);
			}
		}

		k.mat(HomeTiles.KNIT, cloth(k, 4)).both(true).surface(4, 4, (a, b) -> {
			double x = -0.15 + 0.7 * a;
			double t = Math.sin(Math.PI * (x + 1) / 2);
			double q = (b - 0.5) * 2.5;
			double e = Math.max(0, Math.abs(q) - 1);
			return Kit.p(x + 0.05 * b, 1.08 - 0.36 * t + Math.min(1, q * q) * 0.24 * t - e * 0.6, q * (0.1 + 0.36 * t) * (e > 0 ? 0.9 : 0.97));
		}).both(false);
		cushionAt(k, -0.62, 0.92, 0, 90, 24, print(k, 7), cloth(k, 8));
	}

	/** For the smallest: a rocking cradle like a boat, 0.8 long along z. */
	private static void cradle(Kit k) {
		int paint = k.pick(1, Kit.SALT, Kit.TEAL, 0xFFE8C898, Kit.OCHRE);
		k.at(0, 0, 0, 0, 0, k.r(2, -4, 4));
		k.mat(CommonTiles.BOARD_BROWN);

		for (int s = -1; s <= 1; s += 2) {
			double z = s * 0.28;
			k.tube(0.022, 5, false, -0.32, 0.08, z, -0.18, 0.025, z, 0, 0.012, z, 0.18, 0.025, z, 0.32, 0.08, z).bar(-0.15, 0.03, z, -0.17, 0.22, z, 0.018, 0.018, 5).bar(0.15, 0.03, z, 0.17, 0.22, z, 0.018, 0.018, 5);
		}

		k.mat(CommonTiles.WOOD_PAINTED, paint).both(true);

		for (int s = -1; s <= 1; s += 2) {
			int g = s;
			k.surface(6, 3, (a, b) -> {
				double z = -0.42 + 0.84 * a;
				double w = 0.27 * Math.pow(Math.max(0, 1 - Math.pow(Math.max(0, (z - 0.05) / 0.4), 2.2)), 0.7);
				double h = 1 - b;
				return Kit.p(g * w * (0.55 + 0.45 * Math.sqrt(h)), 0.2 + h * (0.28 + 0.1 * Math.abs(z)), z);
			});
		}

		k.surface(3, 2, (a, b) -> Kit.p((a - 0.5) * 0.54 * (0.6 + 0.4 * Math.sqrt(1 - b)), 0.2 + (1 - b) * (0.32 + 0.16 * Math.sin(Math.PI * a)), -0.42)).both(false);
		k.mat(CommonTiles.WOOD_PAINTED, paint).both(true).surface(5, 1, (a, b) -> {
			double z = -0.42 + 0.84 * a;
			double w = 0.155 * Math.pow(Math.max(0, 1 - Math.pow(Math.max(0, (z - 0.05) / 0.4), 2.2)), 0.7);
			return Kit.p((b - 0.5) * 2 * w, 0.2, z);
		}).both(false);
		k.mat(HomeTiles.LINEN).box(-0.2, 0.26, -0.4, 0.2, 0.32, 0.2, Kit.UP);
		k.mat(HomeTiles.QUILT).scale(0.5).surface(4, 4, (a, b) -> Kit.p((a - 0.5) * 0.46 * (1 - 0.5 * b * b), 0.36 + 0.07 * Math.sin(Math.PI * a) + 0.01 * Math.sin(b * 9), -0.16 + 0.48 * b));
		k.mat(HomeTiles.LINEN).ball(0, 0.35, -0.28, 0.15, 0.05, 0.09, 8, 4, -90, 90);
		// A little fish on a bent rod over it.
		k.mat(CommonTiles.BOARD_BROWN).tube(0.01, 4, false, 0, 0.5, -0.42, 0, 0.85, -0.42, 0, 0.92, -0.3, 0, 0.9, -0.15);
		k.mat(CommonTiles.ROPE).bar(0, 0.9, -0.15, 0, 0.72, -0.15, 0.004, 0.004, 3);
		HarbourGoods.fish(k.other(k.v + 2).at(0, 0.68, -0.15, 30), 0.14);
		k.end().end();
	}

	// --- Cupboards ------------------------------------------------------------------------------------------------

	/** Two doors, a drawer below, 1.15 x 2.1 x 0.55: 0 plain painted, 1 carved, 2 one door open, clothes in it. */
	private static void wardrobe(Kit k) {
		int kind = k.kind(3);
		boolean carved = kind == 1;
		int c = carved ? wood(k, 1) : k.pick(1, Kit.TEAL, Kit.SALT, Kit.SEA, Kit.OCHRE, 0xFFD8B898);
		int tile = carved ? CommonTiles.BOARD_BROWN : CommonTiles.WOOD_PAINTED;
		int door = carved ? HomeTiles.PANEL_WOOD : HomeTiles.PANEL;
		k.mat(tile, Kit.shade(c, 0.92));
		k.box(-0.55, 0.08, -0.27, -0.51, 2.0, 0.22, Kit.ALL, 1).box(0.51, 0.08, -0.27, 0.55, 2.0, 0.22, Kit.ALL, 1).box(-0.55, 0.08, -0.28, 0.55, 2.0, -0.25, Kit.ALL, 1);
		k.bev(-0.6, 2.0, -0.28, 0.6, 2.1, 0.28, 0.03, Kit.ALL).box(-0.51, 0.1, -0.25, 0.51, 0.42, 0.21).box(-0.51, 0.42, -0.25, 0.51, 0.45, 0.22);

		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 0.48, 0, 0).staves(6, 0.03, 0, 0.05, 0.1).end().at(s * 0.48, 0, 0.18).staves(6, 0.03, 0, 0.05, 0.1).end();
		}

		k.mat(HomeTiles.DRAWER, c).onSouth(-0.5, 0.13, 0.5, 0.4, 0.214, 0, 0, 1, 0.5);

		for (int s = -1; s <= 1; s += 2) {
			boolean open = kind == 2 && s > 0;
			k.at(s * 0.5, 0, 0.225, open ? -105 : 0);
			double x0 = s < 0 ? 0.0 : -0.495;
			k.mat(tile, c).box(x0, 0.46, -0.012, x0 + 0.495, 1.98, 0.018);

			for (int i = 0; i < 2; i++) {
				double y0 = i == 0 ? 0.5 : 1.12;
				double y1 = i == 0 ? 1.08 : 1.95;
				k.mat(door, c).onSouth(x0 + 0.03, y0, x0 + 0.465, y1, 0.0205, 0, 0, 1, 1).onNorth(x0 + 0.03, y0, x0 + 0.465, y1, -0.0145, 0, 0, 1, 1);
			}

			k.mat(CommonTiles.STEEL, 0xFFE8C070).ball(s < 0 ? 0.45 : -0.45, 1.05, 0.045, 0.022, 6, 4);
			k.end();
		}

		if (kind == 2) {
			k.mat(CommonTiles.IRON).bar(-0.5, 1.85, 0, 0.5, 1.85, 0, 0.012, 0.012, 4);

			for (int i = 0; i < 4; i++) {
				double x = 0.08 + i * 0.11;
				k.at(x, 1.875, 0, 80 + k.r(i, -14, 14)).mat(HomeTiles.FABRIC_WAVE, cloth(k, 20 + i)).both(true).surface(3, 3, (a, b) -> Kit.p((a - 0.5) * (0.24 + 0.14 * b), -0.04 - 0.8 * b * (0.8 + 0.2 * Math.sin(a * 9)) - 0.05 * Math.abs(a - 0.5), 0.02 * Math.sin(a * 12))).both(false).end();
			}

			k.mat(CommonTiles.LEATHER, 0xFF6A4A38).bev(0.05, 0.45, -0.1, 0.17, 0.62, 0.15, 0.03).bev(0.21, 0.45, -0.12, 0.33, 0.6, 0.13, 0.03);
		}

		if (k.r(9) < 0.6) {
			k.mat(CommonTiles.LEATHER, 0xFF9A7450).at(-0.15, 2.1, -0.03, 6).bev(-0.28, 0, -0.17, 0.28, 0.2, 0.17, 0.03).mat(CommonTiles.STEEL).box(-0.17, 0.08, 0.17, -0.12, 0.14, 0.185).box(0.12, 0.08, 0.17, 0.17, 0.14, 0.185).end();
		}
	}

	/** A chest of drawers, 1.0 x 0.95 x 0.5; things on it. */
	private static void chestDrawers(Kit k) {
		int c = k.pick(1, 0xFFE0C4A0, Kit.TEAL, Kit.SALT, Kit.RED, Kit.NAVY);
		k.mat(CommonTiles.WOOD_PAINTED, Kit.shade(c, 0.9)).bev(-0.48, 0.1, -0.22, 0.48, 0.9, 0.22, 0.015, Kit.ALL);

		for (int i = 0; i < 4; i++) {
			k.at(i % 2 == 0 ? -0.42 : 0.42, 0, i < 2 ? -0.17 : 0.17).staves(6, 0.025, 0, 0.045, 0.11).end();
		}

		for (int i = 0; i < 3; i++) {
			double out = k.r(5) < 0.4 && i == 1 ? 0.12 : 0;
			double y = 0.13 + i * 0.255;

			if (out > 0) {
				k.mat(CommonTiles.WOOD_PAINTED, c).box(-0.44, y, 0.2, 0.44, y + 0.235, 0.224 + out);
				k.mat(HomeTiles.FABRIC_CHECK, cloth(k, 6)).box(-0.4, y + 0.1, 0.22, 0.4, y + 0.243, 0.2 + out, Kit.UP);
			}

			if (i < 2) {
				k.mat(HomeTiles.DRAWER, c).onSouth(-0.44, y, 0.44, y + 0.235, 0.226 + out, 0, 0, 1, 0.5);
			} else {
				k.mat(HomeTiles.DRAWER, c).onSouth(-0.44, y, 0.44, y + 0.235, 0.226, 0, 0.5, 1, 1);
			}
		}

		k.mat(HomeTiles.TABLE_TOP, wood(k, 3)).bev(-0.52, 0.9, -0.25, 0.52, 0.95, 0.26, 0.012, Kit.ALL);
		k.mat(HomeTiles.LACE).both(true).surface(1, 3, (a, b) -> Kit.p(-0.3 + 0.6 * a, b > 0.9 ? 0.82 : 0.955, Math.min(0.265, -0.2 + 0.6 * b))).both(false);

		if (k.r(7) < 0.7) {
			frameStand(k.at(-0.22, 0.955, 0.0, 12), k.kind(4));
			k.end();
		}

		CommonWild.shell(k.other(k.v + 2), 0.2, 0.96, 0.05, 0.1);
		k.at(0.38, 0.955, -0.06).mat(HomeTiles.CROCKERY).lathe(9, 0.045, 0, 0.075, 0.08, 0.035, 0.17, 0.05, 0.22).end();
		k.cross(CommonTiles.TUFT_GREEN, 0xFFFFFFFF, 0.38, 1.13, -0.06, 0.26, 0.26, 2, 10);
	}

	/** A small photograph in a stand, 0.2 high. */
	static void frameStand(Kit k, int picture) {
		k.at(0, 0, 0, 0, -12, 0).mat(CommonTiles.BOARD_BROWN).box(-0.09, 0, -0.012, 0.09, 0.22, 0.008);
		k.mat(HomeTiles.PHOTOS).quarter(picture, -0.08, 0.01, 0.08, 0.21, 0.01).end();
		k.mat(CommonTiles.BOARD_BROWN).beam(0, 0.14, -0.04, 0, 0, -0.1, 0.02, 0.01);
	}

	/** The crockery cupboard: doors below, open shelves with plates and cups above; 1.3 x 2.05 x 0.5. */
	private static void cupboard(Kit k) {
		int c = k.pick(1, Kit.TEAL, Kit.SALT, Kit.SEA, 0xFFD8B898, Kit.RED);
		k.mat(CommonTiles.WOOD_PAINTED, Kit.shade(c, 0.92)).bev(-0.62, 0.06, -0.24, 0.62, 0.84, 0.22, 0.012, Kit.ALL).box(-0.58, 0, -0.2, 0.58, 0.06, 0.18, Kit.SIDES);

		for (int i = 0; i < 2; i++) {
			k.mat(HomeTiles.PANEL, c).onSouth(-0.58 + i * 0.6, 0.1, -0.02 + i * 0.6, 0.6, 0.224, i, 0, 1 - i, 1);
			k.mat(HomeTiles.DRAWER, c).onSouth(-0.58 + i * 0.6, 0.63, -0.02 + i * 0.6, 0.82, 0.224, 0, 0, 1, 0.5);
			k.mat(CommonTiles.STEEL, 0xFFE8C070).ball(i == 0 ? -0.07 : 0.07, 0.38, 0.24, 0.02, 5, 4);
		}

		k.mat(HomeTiles.TABLE_TOP).bev(-0.66, 0.84, -0.26, 0.66, 0.9, 0.26, 0.012, Kit.ALL);
		k.mat(CommonTiles.WOOD_PAINTED, Kit.shade(c, 0.92));
		k.box(-0.62, 0.9, -0.25, -0.58, 1.98, 0.02, Kit.ALL, 1).box(0.58, 0.9, -0.25, 0.62, 1.98, 0.02, Kit.ALL, 1).bev(-0.66, 1.98, -0.26, 0.66, 2.05, 0.06, 0.015, Kit.ALL);
		k.mat(CommonTiles.WOOD_PAINTED, Kit.shade(c, 0.7)).box(-0.58, 0.9, -0.25, 0.58, 1.98, -0.23, Kit.SOUTH);

		for (int i = 0; i < 2; i++) {
			double y = 1.26 + i * 0.38;
			k.mat(CommonTiles.BOARD_BROWN).box(-0.58, y - 0.03, -0.23, 0.58, y, 0.0);

			for (int j = 0; j < 4; j++) {
				double x = -0.43 + j * 0.285;

				if (k.r(10 + i * 4 + j) < 0.12) {
					continue;
				}

				if (i == 0) {
					// Plates standing against the back.
					k.at(x, y + 0.125, -0.17, 0, -14, 0).mat(HomeTiles.PLATE).at(0, 0, 0, 0, 90, 0).disc(0, 0, 0, 0.125, 12, true).end().end();
				} else {
					HomeKitchen.cup(k, x - 0.04, y, -0.1, k.v + j, true);
					HomeKitchen.cup(k, x + 0.08, y, -0.14, k.v + j + 5, true);
				}
			}
		}

		// On the top: a jug, bread bin, a bowl; cups on hooks.
		HomeKitchen.jug(k.at(-0.42, 0.9, -0.05), 0.26, k.v);
		k.end();
		k.mat(HomeTiles.ENAMEL, 0xFFE8E4D8).at(0.12, 0.9, -0.04).bev(-0.2, 0, -0.13, 0.2, 0.2, 0.13, 0.03).mat(CommonTiles.SCRIPT, 0xFF3A5070).onSouth(-0.14, 0.05, 0.14, 0.15, 0.133, 0, 0, 0.6, 0.24).end();
		HomeKitchen.bowl(k.at(0.46, 0.9, -0.02), 0.1, 0.08, k.v + 3);
		k.end();
	}

	/** Books, boxes, a model or a shell between them; 1.1 x 2.05 x 0.34. */
	private static void bookcase(Kit k) {
		int c = wood(k, 1);
		k.mat(CommonTiles.BOARD_BROWN, c).box(-0.55, 0, -0.17, -0.51, 2.0, 0.15, Kit.ALL, 1).box(0.51, 0, -0.17, 0.55, 2.0, 0.15, Kit.ALL, 1).bev(-0.58, 2.0, -0.18, 0.58, 2.06, 0.18, 0.012, Kit.ALL);
		k.mat(CommonTiles.WOOD_BROWN, Kit.shade(c, 0.6)).box(-0.51, 0, -0.17, 0.51, 2.0, -0.15, Kit.SOUTH | Kit.NORTH);

		for (int i = 0; i < 5; i++) {
			double y = 0.08 + i * 0.385;
			k.mat(CommonTiles.BOARD_BROWN, c).box(-0.51, y - 0.03, -0.15, 0.51, y, 0.14);
			row(k, -0.5, 0.5, y, -0.14, 0.12, 0.3, i);
		}

		k.mat(CommonTiles.BOARD_BROWN, c).box(-0.51, 0, 0.1, 0.51, 0.05, 0.13);
		CommonWild.shell(k.other(k.v + 3), -0.3, 2.07, 0, 0.13);
		book(k, 0.2, 2.06, 0, 0.24, 0.05, 0.18, 8, cloth(k, 30));
		book(k, 0.21, 2.11, 0.01, 0.22, 0.04, 0.16, -12, cloth(k, 31));
	}

	/** Books standing in a row from x0 to x1 on y, with a gap where something else stands or a book leans. */
	private static void row(Kit k, double x0, double x1, double y, double z0, double z1, double high, int seed) {
		double x = x0;
		int i = seed * 17;
		double gap = x0 + (x1 - x0) * k.r(i + 1, 0.25, 0.7);
		boolean gone = false;

		while (x < x1 - 0.03) {
			if (!gone && x > gap) {
				gone = true;

				switch ((int) (k.r(i + 2) * 4)) {
					case 0 -> CommonWild.shell(k.other(k.v + seed), x + 0.1, y, 0, 0.09);
					case 1 -> jar(k, x + 0.09, y, 0, 0.065, 0.17, k.v + seed);
					case 2 -> {
						book(k, x + 0.11, y, -0.01, 0.2, 0.045, 0.2, 90, cloth(k, i + 5));
						book(k, x + 0.11, y + 0.045, -0.01, 0.18, 0.035, 0.18, 84, cloth(k, i + 6));
					}
					default -> {
						k.mat(HomeTiles.BOOK_COVER, cloth(k, i + 7)).at(x + 0.02, y, 0, 0, 0, -24).box(0, 0, z0, 0.04, high * 0.8, z1 - 0.02, Kit.ALL, 1).end();
					}
				}

				x += 0.22;
				continue;
			}

			double w = k.r(i++, 0.09, 0.2);
			w = Math.min(w, x1 - x);
			double h = high * k.r(i++, 0.82, 1.0);
			double deep = k.r(i++, 0.0, 0.05);
			// A group of backs from the picture, two rows to choose from.
			double u = k.r(i++) * 0.6;
			double v = k.r(i++) < 0.5 ? 0.02 : 0.52;
			k.mat(HomeTiles.BOOKS).onSouth(x, y, x + w, y + h, z1 - deep, u, v + 0.08, u + w * 2.0, v + 0.42);
			k.mat(HomeTiles.BOOK_COVER, cloth(k, i++)).box(x, y, z0, x + w, y + h, z1 - deep - 0.001, Kit.EAST | Kit.WEST, 1).mat(HomeTiles.LINEN, 0xFFE8D8B0).box(x, y, z0, x + w, y + h, z1 - deep - 0.004, Kit.UP);
			x += w + 0.004;
		}
	}

	/** A book lying flat, its middle at x, z, on y. */
	static void book(Kit k, double x, double y, double z, double w, double h, double d, double yaw, int colour) {
		k.at(x, y, z, yaw);
		k.mat(HomeTiles.LINEN, 0xFFE8D8B0).box(-w / 2 + 0.01, 0.005, -d / 2 + 0.008, w / 2 - 0.008, h - 0.005, d / 2 - 0.008, Kit.SIDES);
		k.mat(HomeTiles.BOOK_COVER, colour).scale(0).onTop(-w / 2, -d / 2, w / 2, d / 2, h, 1, 0, 0, 1);
		k.scale(1).box(-w / 2, 0, -d / 2, w / 2, 0.006, d / 2).box(-w / 2, h - 0.006, -d / 2, w / 2, h - 0.001, d / 2, Kit.SIDES).box(-w / 2, 0.006, -d / 2, -w / 2 + 0.008, h - 0.005, d / 2, Kit.WEST);
		k.end();
	}

	/** A jar with something preserved in it, tied with cloth. */
	static void jar(Kit k, double x, double y, double z, double r, double h, int which) {
		int q = Math.floorMod(which, 4);
		k.at(x, y, z);
		// The contents show through the glass: a quarter of the picture round it.
		k.mat(HomeTiles.PRESERVES);

		for (int i = 0; i < 7; i++) {
			double a = Math.PI * 2 * i / 7;
			double b = Math.PI * 2 * (i + 1) / 7;
			double u = (q & 1) * 0.5 + 0.02 + 0.46 * (i % 4) / 4;
			double v = (q >> 1) * 0.5;
			k.quad(Kit.p(Math.cos(b) * r, h * 0.78, Math.sin(b) * r), Kit.p(Math.cos(b) * r, 0, Math.sin(b) * r), Kit.p(Math.cos(a) * r, 0, Math.sin(a) * r), Kit.p(Math.cos(a) * r, h * 0.78, Math.sin(a) * r), u, v + 0.02,
					u + 0.115, v + 0.46);
		}

		k.mat(HomeTiles.ENAMEL, 0xFFB8D0C8).lathe(7, r, h * 0.78, r * 0.8, h * 0.88);
		k.mat(HomeTiles.FABRIC_CHECK, CLOTH_LIDS[Math.floorMod(which, 4)]).scale(0.3).lathe(7, r * 1.02, h * 0.82, r * 0.88, h * 0.9, r * 0.85, h, 0, h * 1.02);

		if (which % 3 != 0) {
			k.mat(HomeTiles.LABELS).at(0, 0, 0, Math.floorMod(which * 13, 40) - 20).quarter(which & 3, -r * 0.62, h * 0.12, r * 0.62, h * 0.66, r * 1.02).end();
		}

		k.end();
	}

	private static final int[] CLOTH_LIDS = {0xFFD87860, 0xFF88A8B0, 0xFFE0C070, 0xFFE8E0D0};

	/** Two boards on brackets on a wall, 1.2 wide, at 0.3 and 0.75 over the origin's height: books, jars, shells, tools or crockery. */
	private static void shelf(Kit k, int what) {
		int c = wood(k, 1);

		for (int level = 0; level < 2; level++) {
			double y = 0.25 + level * 0.48;
			k.mat(what == 3 ? CommonTiles.BOARD_GREY : CommonTiles.BOARD_BROWN, c).at(0, y, 0, 0, 0, k.r(level + 2, -0.8, 0.8)).box(-0.6, -0.035, -0.5, 0.6, 0, -0.24).end();
			k.mat(CommonTiles.IRON);

			for (int s = -1; s <= 1; s += 2) {
				k.box(s * 0.45 - 0.012, y - 0.2, -0.5, s * 0.45 + 0.012, level == 0 ? y + 0.29 : y - 0.035, -0.485).beam(s * 0.45, y - 0.18, -0.49, s * 0.45, y - 0.045, -0.28, 0.018, 0.018);
			}

			int i = 10 + level * 20;

			switch (what) {
				case 0 -> {
					k.at(0, 0, -0.37);
					row(k, -0.57, level == 0 ? 0.57 : 0.3, y, -0.12, 0.09, 0.27, level + 1);
					k.end();

					if (level == 1) {
						frameStand(k.at(0.45, y, -0.36, -10), k.kind(4));
						k.end();
					}
				}
				case 1 -> {
					for (int j = 0; j < 6; j++) {
						if (k.r(i + j) > 0.12) {
							double r = k.r(i + 6 + j, 0.062, 0.085);
							jar(k, -0.48 + j * 0.19 + k.r(i + 12 + j, -0.01, 0.01), y, -0.37 + k.r(i + j + 15, -0.03, 0.03), r, k.r(i + j + 17, 0.18, 0.28), k.v * 5 + j + level * 3);
						}
					}
				}
				case 2 -> {
					for (int j = 0; j < 5; j++) {
						Kit o = k.other(k.v * 11 + j + level * 9);
						double x = -0.47 + j * 0.235;

						if (level == 0 && j == 2) {
							CommonWild.snail(o.at(x, y + 0.02, -0.37, k.r(i + j, -40, 40)), 0.2, cloth(k, i + j));
							k.end();
						} else if (k.r(i + j + 5) < 0.25) {
							k.mat(HomeTiles.CROCKERY).at(x, y, -0.37).lathe(8, 0.04, 0, 0.07, 0.07, 0.035, 0.14, 0.045, 0.17, 0, 0.16).end();
						} else {
							CommonWild.shell(o, x, y + 0.005, -0.37, k.r(i + j, 0.1, 0.16));
						}
					}

					if (level == 1) {
						k.mat(CommonTiles.BONE).at(0.1, y + 0.03, -0.3, 80).size(0.5);
						CommonWild.bone(k, 0.5, 0.05);
						k.end();
					}
				}
				case 3 -> {
					if (level == 0) {
						CommonModels.metalBox(k.at(-0.3, y, -0.36, 4), 0.42, 0.2, 0.2, Kit.pickOf(k, 4), true);
						k.end();
						k.mat(CommonTiles.STEEL).at(0.1, y, -0.37).lathe(8, 0.055, 0, 0.06, 0.12, 0.05, 0.12, 0.045, 0.03, 0, 0.03).end();
						CommonModels.wrench(k.at(0.1, y + 0.08, -0.37, 20, -12, 4), 0.26);
						k.end();
						k.mat(CommonTiles.BOARD_BROWN).bar(0.12, y + 0.04, -0.36, 0.17, y + 0.26, -0.34, 0.012, 0.016, 5).bar(0.08, y + 0.04, -0.38, 0.06, y + 0.24, -0.42, 0.01, 0.014, 5);
						CommonModels.gear(k.at(0.4, y + 0.015, -0.37, 0, -90, 0), 0.1, 0.03, CommonTiles.IRON);
						k.end();
						CommonModels.gear(k.at(0.42, y + 0.045, -0.36, 0, -90, 0), 0.06, 0.03, CommonTiles.STEEL);
						k.end();
					} else {
						for (int j = 0; j < 4; j++) {
							k.mat(CommonTiles.PAINT, k.pick(i + j, Kit.PAINTS)).at(-0.48 + j * 0.16, y, -0.37).lathe(8, 0.06, 0, 0.06, 0.14, 0.063, 0.145, 0.05, 0.15, 0, 0.145).end();
						}

						k.mat(CommonTiles.CABLES).at(0.3, y + 0.05, -0.38).hoop(0, 0, 0, 0.11, 0.035, 10, 5, 1).hoop(0.01, 0.05, 0, 0.09, 0.03, 10, 5, 1).end();
					}

					// Things on nails below.
					if (level == 0) {
						k.mat(CommonTiles.BOARD_GREY, c).box(-0.46, y - 0.11, -0.5, 0.46, y - 0.05, -0.48);
						CommonModels.pliers(k.at(0.15, y - 0.3, -0.47), 0.24);
						k.end();
						CommonModels.hammer(k.at(-0.12, y - 0.4, -0.46, 0, 0, 8), 0.32);
						k.end();
					}
				}
				default -> {
					for (int j = 0; j < 4; j++) {
						double x = -0.44 + j * 0.29;

						if (level == 1) {
							k.at(x, y + 0.13, -0.44, 0, -14, 0).mat(HomeTiles.PLATE, k.r(i + j) < 0.3 ? 0xFFE8D0B8 : 0xFFFFFFFF).at(0, 0, 0, 0, 90, 0).disc(0, 0, 0, 0.13, 12, true).end().end();
						} else if (j == 1) {
							HomeKitchen.jug(k.at(x, y, -0.37), 0.24, k.v);
							k.end();
						} else if (j == 3) {
							HomeKitchen.plateStack(k, x, y, -0.37, 5);
						} else {
							HomeKitchen.cup(k, x - 0.06, y, -0.38, k.v + j, true);
							HomeKitchen.cup(k, x + 0.07, y, -0.34, k.v + j + 3, true);
						}
					}

					if (level == 0) {
						for (int j = 0; j < 4; j++) {
							HomeKitchen.cup(k.at(-0.4 + j * 0.25, y - 0.1, -0.36, 90, 0, 0).at(0, 0, 0, 0, 100, 0), 0, 0, 0, k.v + j * 3, true);
							k.end().end();
						}
					}
				}
			}
		}
	}
}
