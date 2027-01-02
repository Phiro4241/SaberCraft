package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.TechTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: where people work and trade indoors and under awnings: the medic's things, bars, a stage, the droid bench, market stalls. */
final class HomeTrade {
	private HomeTrade() {
	}

	static void init() {
		PropModels.add("medicine_cabinet", Kit.of(HomeTrade::medicineCabinet));
		PropModels.add("med_bed", Kit.of(HomeTrade::medBed));
		PropModels.add("drip_stand", Kit.of(HomeTrade::dripStand));
		PropModels.add("bar_counter_1", Kit.of(k -> barCounter(k, 1)));
		PropModels.add("bar_counter_2", Kit.of(k -> barCounter(k, 2)));
		PropModels.add("bar_corner", Kit.of(HomeTrade::barCorner));
		PropModels.add("bar_taps", Kit.of(HomeTrade::barTaps));
		PropModels.add("bottle_shelf", Kit.of(HomeTrade::bottleShelf));
		PropModels.add("stage_set", Kit.of(HomeTrade::stageSet));
		PropModels.add("droid_bench", Kit.of(HomeTrade::droidBench));
		PropModels.add("stall_empty", Kit.of(HomeTrade::stallEmpty));
		PropModels.add("stall_fish", Kit.of(HomeTrade::stallFish));
		PropModels.add("stall_spices", Kit.of(HomeTrade::stallSpices));
		PropModels.add("stall_scrap", Kit.of(HomeTrade::stallScrap));
		PropModels.add("stall_cloth", Kit.of(HomeTrade::stallCloth));
		PropModels.add("mirror_tall", Kit.of(HomeTrade::mirrorTall));
		ClothesStands.register();
		PropModels.add("stall_fruit", Kit.of(HomeTrade::stallFruit));
		PropModels.add("stall_curios", Kit.of(HomeTrade::stallCurios));
	}

	// --- The medic -------------------------------------------------------------------------------------------------

	/** On a wall, 0.9 x 0.9 with its lower edge at the origin, one door open. */
	private static void medicineCabinet(Kit k) {
		k.mat(HomeTiles.ENAMEL, 0xFFF0F4F0).box(-0.42, 0, -0.5, 0.42, 0.85, -0.485).box(-0.42, 0, -0.485, -0.4, 0.85, -0.26).box(0.4, 0, -0.485, 0.42, 0.85, -0.26).bev(-0.45, 0.85, -0.5, 0.45, 0.89, -0.23, 0.01, Kit.ALL).box(-0.42, 0, -0.485, 0.42, 0.02, -0.26);
		// Phials behind, a few real ones in front.
		k.mat(HomeTiles.PHIALS).onSouth(-0.4, 0.44, 0.4, 0.84, -0.44, 0, 0, 1, 0.5).onSouth(-0.4, 0.03, 0.4, 0.43, -0.44, 0, 0.5, 1, 1);
		k.mat(CommonTiles.STEEL).box(-0.4, 0.425, -0.485, 0.4, 0.44, -0.28);

		for (int i = 0; i < 5; i++) {
			double x = -0.32 + i * 0.15;
			double y = i % 2 == 0 ? 0.44 : 0.02;
			int c = k.pick(i + 3, 0xFF7CB0A8, 0xFFD88850, 0xFFE8E4D0, 0xFF6C88B8);

			if (k.r(i) < 0.7) {
				k.mat(InteriorAtlas.IMP_METAL_LIGHT, c).latheAt(x, y, -0.34, 8, 0.03, 0, 0.032, 0.1, 0.014, 0.13, 0.014, 0.15, 0, 0.15).mat(CommonTiles.CANVAS, 0xFFF4ECDC).latheAt(x, y, -0.34, 8, 0.0328, 0.03, 0.0328, 0.08);
			} else {
				k.mat(HomeTiles.LINEN).at(x, y + 0.04, -0.34, 0, 90, 0).lathe(8, 0, -0.04, 0.04, -0.04, 0.04, 0.04, 0, 0.04).end();
			}
		}

		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 0.42, 0, -0.26, s < 0 ? -128 + k.r(9, -10, 10) : k.kind(2) == 0 ? 0 : 100);
			double x0 = s < 0 ? 0 : -0.42;
			k.mat(HomeTiles.ENAMEL, 0xFFF0F4F0).box(x0, 0.0, 0.0, x0 + 0.42, 0.85, 0.02);
			k.mat(HomeTiles.MEDIC).onSouth(x0 + 0.02, 0.2, x0 + 0.4, 0.66, 0.0215, 0, 0, 1, 1).mat(CommonTiles.STEEL).ball(s < 0 ? 0.38 : -0.38, 0.42, 0.035, 0.014, 5, 4).end();
		}

		k.mat(HomeTiles.LINEN).box(-0.35, 0.89, -0.45, -0.1, 0.97, -0.3).box(-0.33, 0.97, -0.44, -0.12, 1.03, -0.31);
	}

	/** A bed for the sick on wheels, 0.9 x 2.1, lying height 0.72, its head raised, a small screen on an arm. Head at -z. */
	private static void medBed(Kit k) {
		boolean used = k.kind(2) == 1;
		k.mat(CommonTiles.STEEL, 0xFFE0E8E8);

		for (int i = 0; i < 4; i++) {
			double x = i % 2 == 0 ? -0.36 : 0.36;
			double z = i < 2 ? -0.75 : 0.8;
			k.bar(x, 0.1, z, x, 0.5, z, 0.022, 0.022, 6).at(x, 0.06, z, 0, 0, 90).mat(CommonTiles.IRON).lathe(9, 0, -0.02, 0.055, -0.02, 0.055, 0.02, 0, 0.02).end().mat(CommonTiles.STEEL, 0xFFE0E8E8);
		}

		k.bar(-0.36, 0.25, -0.75, -0.36, 0.25, 0.8, 0.015, 0.015, 5).bar(0.36, 0.25, -0.75, 0.36, 0.25, 0.8, 0.015, 0.015, 5);
		k.mat(HomeTiles.ENAMEL, 0xFFE8F0EE).bev(-0.43, 0.48, -0.98, 0.43, 0.56, 1.02, 0.015, Kit.ALL);
		k.mat(HomeTiles.MEDIC).onSouth(-0.3, 0.52, 0.3, 0.95, 1.055, 0, 0, 1, 0.9).mat(HomeTiles.ENAMEL, 0xFFE8F0EE).bev(-0.42, 0.5, 1.0, 0.42, 1.0, 1.05, 0.012, Kit.ALL).box(-0.42, 0.5, -1.02, 0.42, 1.12, -0.98);
		// Mattress: flat, then the raised head.
		k.mat(HomeTiles.CUSHION, 0xFF8CC0BC).bev(-0.4, 0.56, -0.3, 0.4, 0.68, 0.99, 0.025, Kit.ALL);
		k.at(0, 0.56, -0.3, 0, 7, 0).bev(-0.4, 0, -0.68, 0.4, 0.12, 0.02, 0.025, Kit.ALL);
		k.mat(HomeTiles.LINEN).at(0, 0.12, -0.42).surface(6, 4, (a, b) -> Kit.p((a - 0.5) * 0.56, 0.1 * Math.pow(Math.sin(Math.PI * a), 0.4) * Math.pow(Math.sin(Math.PI * b), 0.45) - (used ? 0.05 * Math.exp(-Math.pow((a - 0.5) * 4, 2)) * Math.sin(Math.PI * b) : 0), (b - 0.5) * 0.34)).end().end();
		k.mat(HomeTiles.LINEN, 0xFFE8F4F4).both(true).surface(8, 6, (a, b) -> {
			double px = (a - 0.5) * 1.14;
			double o = Math.max(0, Math.abs(px) - 0.4);
			double z = used ? 0.15 + 0.85 * b + (a - 0.5) * 0.4 * (1 - b) : 1.0 - 0.95 * (1 - b);
			return Kit.p(Math.clamp(px, -0.42, 0.42), 0.7 - o + (used ? 0.05 * Math.sin(a * 7 + b * 4) * (1 - b) : 0.008 * Math.sin(a * 9)), z);
		}).both(false);
		// The screen on its arm; a chart at the foot.
		k.mat(CommonTiles.STEEL, 0xFFE0E8E8).bar(0.45, 0.5, -0.8, 0.45, 1.35, -0.8, 0.018, 0.016, 6).bar(0.45, 1.33, -0.8, 0.4, 1.42, -0.55, 0.014, 0.014, 5);
		k.at(0.4, 1.4, -0.5, -40, -10, 0).mat(HomeTiles.ENAMEL, 0xFFE8F0EE).bev(-0.17, -0.02, -0.05, 0.17, 0.23, 0.0, 0.012, Kit.ALL).mat(HomeTiles.VITALS).bright().onSouth(-0.15, 0.0, 0.15, 0.21, 0.002, 0, 0, 1, 1).lit().end();
		k.mat(CommonTiles.CABLES).soft(0.012, 4, 0.4, 1.36, -0.53, 0.42, 1.0, -0.4, 0.36, 0.74, -0.2);
		k.at(-0.1, 0.62, 1.065, 0, -6, 4).mat(CommonTiles.BOARD_BROWN).box(-0.1, 0, 0, 0.1, 0.27, 0.01).mat(HomeTiles.LINEN).onSouth(-0.085, 0.015, 0.085, 0.24, 0.012, 0, 0, 1, 1).mat(CommonTiles.SCRIPT, 0xFF30343C).onSouth(-0.07, 0.03, 0.07, 0.21, 0.013, 0, 0, 1, 1).end();
	}

	/** On wheels, 1.85 high, two bags, a tube hanging. */
	private static void dripStand(Kit k) {
		k.mat(CommonTiles.STEEL, 0xFFE0E8E8);

		for (int i = 0; i < 5; i++) {
			double a = Math.toRadians(i * 72 + 18);
			k.beam(0, 0.1, 0, Math.cos(a) * 0.26, 0.055, Math.sin(a) * 0.26, 0.035, 0.022).ball(Math.cos(a) * 0.26, 0.03, Math.sin(a) * 0.26, 0.03, 6, 4);
		}

		k.bar(0, 0.08, 0, 0, 1.0, 0, 0.018, 0.018, 6).bar(0, 1.0, 0, 0, 1.8, 0, 0.011, 0.011, 6).lathe(7, 0.026, 0.98, 0.026, 1.03);

		for (int s = -1; s <= 1; s += 2) {
			k.soft(0.007, 4, 0, 1.78, 0, s * 0.1, 1.84, 0, s * 0.17, 1.8, 0, s * 0.19, 1.84, 0);
			int c = s < 0 ? 0xC8E8E0 : k.kind(2) == 0 ? 0xD84838 : 0xE8C868;
			k.at(s * 0.17, 1.78, 0, s * 12);
			k.mat(HomeTiles.ENAMEL, 0xFFE8F0F0).box(-0.05, -0.02, -0.006, 0.05, 0.0, 0.006);
			k.glass(CommonTiles.PAINT, c, s < 0 ? 120 : 210).bev(-0.065, -0.27, -0.02, 0.065, -0.02, 0.02, 0.012);
			k.mat(CommonTiles.CANVAS, 0xFFF8F4E8).onSouth(-0.04, -0.17, 0.04, -0.07, 0.0215, 0, 0, 0.2, 0.2).mat(CommonTiles.SCRIPT, 0xFF38343C).onSouth(-0.035, -0.16, 0.035, -0.08, 0.0225, 0, 0, 0.5, 0.5).end();
		}

		k.mat(CommonTiles.CANVAS, 0xFFE0ECEC).soft(0.006, 4, -0.17, 1.51, 0, -0.16, 1.2, 0.05, -0.05, 0.85, 0.12, 0.1, 0.75, 0.14, 0.05, 1.05, 0.06, 0.02, 1.15, 0.02);
		k.mat(HomeTiles.ENAMEL, 0xFFE8F0EE).bev(-0.07, 1.1, 0.0, 0.07, 1.26, 0.07, 0.01, Kit.ALL).mat(CommonTiles.GAUGES).onSouth(-0.05, 1.13, 0.05, 1.23, 0.0715, 0, 0, 0.5, 0.5);
	}

	// --- Bars ------------------------------------------------------------------------------------------------------------

	private static int barColour(Kit k) {
		return new int[] {0xFFFFFFFF, 0xFFE0B898, 0xFFB8A898}[(k.v >> 2) % 3];
	}

	/** A bar's counter, n wide along x, top at 1.08, 0.7 deep, guests at +z; the number: 0-3 what stands on it, times 4 its wood (3). Joins others of the same wood. */
	private static void barCounter(Kit k, int n) {
		int c = barColour(k);
		double w = n / 2.0;
		k.mat(CommonTiles.WOOD_BROWN, Kit.shade(c, 0.8)).box(-w, 0, -0.28, w, 1.0, 0.24);

		for (int i = 0; i < n * 2; i++) {
			k.mat(HomeTiles.PANEL_WOOD, c).onSouth(-w + 0.03 + i * 0.5, 0.2, -w + 0.47 + i * 0.5, 0.92, 0.245, 0, 0, 1, 1);
			k.mat(CommonTiles.BOARD_BROWN, c).bev(-w - 0.03 + i * 0.5, 0.12, 0.24, -w + 0.03 + i * 0.5, 1.0, 0.275, 0.01);
		}

		k.mat(CommonTiles.BOARD_BROWN, Kit.shade(c, 0.9)).box(-w, 0, 0.24, w, 0.14, 0.27).box(-w, 0.94, 0.24, w, 1.02, 0.29);
		k.mat(HomeTiles.TABLE_TOP, c).box(-w, 1.02, -0.32, w, 1.08, 0.38);
		// The foot rail.
		k.mat(CommonTiles.STEEL, 0xFFE8C070).bar(-w, 0.2, 0.42, w, 0.2, 0.42, 0.02, 0.02, 6);

		for (int i = 0; i < n; i++) {
			k.bar(-w + 0.5 + i, 0.2, 0.42, -w + 0.5 + i, 0.14, 0.27, 0.014, 0.014, 5);
		}

		switch (k.kind(4)) {
			case 0 -> {
				tankard(k, -0.2 * n, 1.08, 0.15, true);
				tankard(k, -0.2 * n + 0.18, 1.08, 0.02, false);
				k.mat(HomeTiles.FABRIC_CHECK, HomeModels.cloth(k, 3)).both(true).surface(3, 4, (a, b) -> Kit.p(0.2 * n + 0.22 * a, b < 0.7 ? 1.088 + 0.012 * Math.sin(a * 9 + b * 6) : 1.08 - (b - 0.7) * 0.5, Math.min(0.39, 0.1 + 0.4 * b))).both(false);
			}
			case 1 -> {
				CommonModels.bottle(k, 0.1 * n, 1.08, 0.0, 0.045, 0.28, k.pick(2, 0xFF5C8870, 0xFF8C5A3C, 0xFF587890));
				glassOf(k, 0.1 * n - 0.15, 1.08, 0.1, 0xE0A040);
				glassOf(k, 0.1 * n + 0.12, 1.08, 0.18, 0xE0A040);
				HomeKitchen.bowl(k.at(-0.2 * n, 1.08, 0.12), 0.08, 0.05, k.v);
				k.mat(HomeTiles.PRESERVES).disc(0, 0.043, 0, 0.07, 8, true).end();
			}
			case 2 -> {
				for (int i = 0; i < 6; i++) {
					glassOf(k, 0.12 * n + (i % 3) * 0.09, 1.08, -0.2 + (i / 3) * 0.09, 0);
				}
			}
			default -> {
			}
		}
	}

	/** The end of a bar: a round corner post under the top's half circle, 1 x 0.7; it closes a counter at its +x end. */
	private static void barCorner(Kit k) {
		int c = barColour(k);
		k.mat(CommonTiles.WOOD_BROWN, Kit.shade(c, 0.8)).box(-0.5, 0, -0.28, -0.1, 1.0, 0.24);
		k.at(-0.1, 0, -0.02).latheArc(9, -90, 90, 0.26, 0, 0.26, 1.0).mat(CommonTiles.BOARD_BROWN, Kit.shade(c, 0.9)).latheArc(9, -90, 90, 0.29, 0, 0.29, 0.14, 0.26, 0.15).latheArc(9, -90, 90, 0.27, 0.93, 0.31, 0.95, 0.31, 1.02).end();
		k.mat(HomeTiles.PANEL_WOOD, c).onSouth(-0.47, 0.2, -0.12, 0.92, 0.245, 0, 0, 1, 1);
		k.mat(CommonTiles.BOARD_BROWN, Kit.shade(c, 0.9)).box(-0.5, 0, 0.24, -0.1, 0.14, 0.27).box(-0.5, 0.94, 0.24, -0.1, 1.02, 0.29);
		// The top: a straight piece and a half circle.
		k.mat(HomeTiles.TABLE_TOP, c).box(-0.5, 1.02, -0.32, -0.02, 1.08, 0.38, Kit.ALL & ~Kit.EAST).at(-0.02, 0, 0.03).latheArc(9, -90, 90, 0, 1.02, 0.35, 1.02, 0.35, 1.08, 0, 1.08).end();
		org.joml.Vector3f[] rail = new org.joml.Vector3f[9];
		rail[0] = Kit.p(-0.5, 0.2, 0.42);

		for (int i = 0; i < 7; i++) {
			double a = Math.toRadians(i * 15);
			rail[i + 1] = Kit.p(-0.1 + Math.sin(a) * 0.44, 0.2, -0.02 + Math.cos(a) * 0.44);
		}

		rail[8] = Kit.p(0.34, 0.2, -0.28);
		k.mat(CommonTiles.STEEL, 0xFFE8C070).tube(0.02, 6, false, rail);

		// A big jar and a small bell.
		HomeModels.jar(k, -0.05, 1.08, -0.05, 0.1, 0.3, k.v);
		k.mat(CommonTiles.STEEL, 0xFFE8C070).latheAt(0.16, 1.08, 0.14, 10, 0.05, 0, 0.055, 0.01, 0.045, 0.035, 0, 0.05).latheAt(0.16, 1.13, 0.14, 6, 0.008, 0, 0.01, 0.012, 0, 0.02);
	}

	/** A tankard; foam when full. */
	private static void tankard(Kit k, double x, double y, double z, boolean foam) {
		k.at(x, y, z, k.r((int) (x * 50) + 100, 0, 360)).mat(CommonTiles.STAVES, 0xFFE8C8A0).lathe(8, 0.05, 0, 0.045, 0.13, 0.038, 0.13, 0.036, 0.03, 0, 0.03).mat(CommonTiles.IRON).lathe(8, 0.052, 0.02, 0.051, 0.035).lathe(8, 0.048, 0.1, 0.047, 0.115);
		k.mat(CommonTiles.BOARD_BROWN).bow(0.048, 0.03, 0, 0.046, 0.11, 0, 0.05, 0, 0, 0.01, 4, 4);

		if (foam) {
			k.mat(HomeTiles.LINEN).ball(0, 0.128, 0, 0.044, 0.025, 0.044, 8, 2, 0, 90).ball(0.03, 0.125, 0.025, 0.02, 0.018, 0.02, 6, 3, -90, 90);
		}

		k.end();
	}

	/** A small glass; empty when the colour is 0. */
	private static void glassOf(Kit k, double x, double y, double z, int rgb) {
		k.at(x, y, z);

		if (rgb != 0) {
			k.mat(CommonTiles.PAINT, 0xFF000000 | rgb).lathe(7, 0.024, 0.006, 0.028, 0.055, 0, 0.055);
		}

		k.glass(CommonTiles.PAINT, 0xD8F0F0, 90).both(true).lathe(7, 0.028, 0, 0.033, 0.09).both(false).end();
	}

	/** Three brass taps on a counter: place it at the counter's height (1.08), guests at +z. */
	private static void barTaps(Kit k) {
		k.mat(CommonTiles.STEEL, 0xFFE8C070).lathe(10, 0.07, 0, 0.075, 0.015, 0.04, 0.03, 0.035, 0.25);
		k.at(0, 0.29, 0, 0, 0, 90).lathe(12, 0, -0.31, 0.05, -0.3, 0.055, -0.27, 0.05, -0.24, 0.05, 0.24, 0.055, 0.27, 0.05, 0.3, 0, 0.31).end();

		for (int i = 0; i < 3; i++) {
			double x = -0.2 + i * 0.2;
			k.mat(CommonTiles.STEEL, 0xFFE8C070).bar(x, 0.29, -0.04, x, 0.28, -0.13, 0.017, 0.015, 6).bar(x, 0.29, -0.12, x, 0.2, -0.13, 0.014, 0.012, 6);
			k.mat(CommonTiles.PAINT, k.pick(i + 2, Kit.RED, Kit.TEAL, Kit.OCHRE, Kit.SALT)).at(x, 0.33, -0.02, 0, i == k.kind(3) ? -28 : -4, 0).staves(7, 0.012, 0, 0.014, 0.05, 0.026, 0.15, 0.02, 0.19, 0, 0.2).end();
			k.sign(new int[] {2, 0, 8, 10, 11}[(i + k.v) % 5], 0xFF3A2C24, x, 0.29, 0.053, 0.075);
		}

		k.mat(CommonTiles.STEEL).bev(-0.28, 0, -0.24, 0.28, 0.02, -0.06, 0.006, Kit.ALL).mat(CommonTiles.GRATE).onTop(-0.26, -0.23, 0.26, -0.07, 0.022, 0, 0, 1, 0.4);

		if (k.r(9) < 0.6) {
			tankard(k, 0.0, 0.022, -0.15, false);
		}
	}

	/** What stands behind a bar, against a wall: 2 wide, 2.1 high, cupboard below, bottles in three rows before a mirror. Back at z = -0.5. */
	private static void bottleShelf(Kit k) {
		int c = barColour(k);
		k.mat(CommonTiles.WOOD_BROWN, Kit.shade(c, 0.85)).box(-1.0, 0, -0.5, 1.0, 0.84, -0.12);

		for (int i = 0; i < 4; i++) {
			k.mat(HomeTiles.PANEL_WOOD, c).onSouth(-0.97 + i * 0.49, 0.1, -0.52 + i * 0.5, 0.8, -0.117, 0, 0, 1, 1);
		}

		k.mat(HomeTiles.TABLE_TOP, c).bev(-1.03, 0.84, -0.5, 1.03, 0.89, -0.07, 0.01, Kit.ALL);
		k.mat(CommonTiles.BOARD_BROWN, c).box(-1.0, 0.89, -0.5, -0.94, 2.0, -0.28, Kit.ALL, 1).box(0.94, 0.89, -0.5, 1.0, 2.0, -0.28, Kit.ALL, 1).bev(-1.05, 2.0, -0.5, 1.05, 2.08, -0.23, 0.015, Kit.ALL);
		k.mat(HomeTiles.MIRROR, 0xFFD8D0C0).onSouth(-0.94, 0.89, 0, 2.0, -0.485, 0, 0, 1, 1).onSouth(0, 0.89, 0.94, 2.0, -0.485, 1, 0, 0, 1);
		k.mat(HomeTiles.INLAY).onSouth(-0.3, 1.9, 0.3, 2.0, -0.27, 0, 0.7, 1, 0.95);

		for (int row = 0; row < 3; row++) {
			double y = 0.89 + row * 0.38;

			if (row > 0) {
				k.mat(CommonTiles.BOARD_BROWN, c).box(-0.94, y - 0.03, -0.485, 0.94, y, -0.29);
			}

			int n = 9;

			for (int i = 0; i < n; i++) {
				int q = row * 20 + i;

				if (k.r(q) < 0.1) {
					continue;
				}

				double x = -0.83 + i * 1.66 / (n - 1);
				int colour = k.pick(q + 60, 0xFF5C8870, 0xFF8C5A3C, 0xFF587890, 0xFFB04838, 0xFFE0C070, 0xFFD8E0D8, 0xFF704868);

				if (k.r(q + 120) < 0.12) {
					HomeModels.jar(k, x, y, -0.38, 0.06, 0.2, q);
				} else {
					flask(k, x, y, -0.38, k.r(q + 180, 0.036, 0.055), k.r(q + 240, 0.21, 0.31), colour, (int) (k.r(q + 300) * 3));
				}
			}
		}

		// Glasses hang from the top board; a cloth, two cups on the cupboard.
		tankard(k, -0.75, 0.89, -0.2, false);
		tankard(k, -0.58, 0.89, -0.22, false);
	}

	/** Bottles of three forms with few faces. */
	private static void flask(Kit k, double x, double y, double z, double r, double h, int colour, int form) {
		k.mat(InteriorAtlas.IMP_METAL_LIGHT, colour).at(x, y, z);

		switch (form) {
			case 0 -> k.lathe(6, r, 0, r, h * 0.6, r * 0.35, h * 0.75, r * 0.35, h, 0, h);
			case 1 -> k.lathe(6, r * 0.7, 0, r * 1.15, h * 0.2, r * 1.0, h * 0.4, r * 0.3, h * 0.6, r * 0.3, h * 0.92, 0, h * 0.92);
			default -> k.box(-r * 0.85, 0, -r * 0.6, r * 0.85, h * 0.62, r * 0.6).lathe(6, r * 0.4, h * 0.62, r * 0.35, h * 0.85, 0, h * 0.85);
		}

		if (form != 1) {
			k.mat(HomeTiles.LABELS).quarter(form + (colour >> 8 & 1), -r * 0.75, h * 0.14, r * 0.75, h * 0.5, form == 0 ? r * 1.01 : r * 0.62);
		}

		k.end();
	}

	/** A low stage, 3.2 x 2 x 0.28, with a drum, a lute in its stand, a stool with an accordion, a speaking horn, lamps along the edge. Front +z. */
	private static void stageSet(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN, 0xFFE0C8A8);

		for (int i = 0; i < 5; i++) {
			k.mat(CommonTiles.WOOD_BROWN, Kit.shade(0xFFFFFFFF, 0.9 + 0.12 * k.r(i))).box(-1.6, 0.22, -1.0 + i * 0.4, 1.6, 0.28, -0.605 + i * 0.4);
		}

		k.mat(CommonTiles.WOOD_PAINTED, k.pick(1, Kit.RED, Kit.TEAL, Kit.PLUM)).box(-1.57, 0, -0.97, 1.57, 0.22, 0.97, Kit.SIDES);
		k.at(-0.95, 0.28, -0.35, 14);
		HomeThings.drums(k, 0);
		k.end().at(-0.45, 0.28, -0.55);
		HomeThings.drums(k, 1);
		k.end().at(0.95, 0.28, -0.4, -16);
		k.at(0, 0.13, 0.05, 0, -14, 0);
		HomeThings.lute(k, k.v);
		k.end().mat(CommonTiles.BOARD_BROWN);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * 0.15, 0, 0.18, s * 0.05, 0.6, -0.14, 0.025, 0.02);
		}

		k.beam(0, 0, -0.32, 0, 0.6, -0.14, 0.025, 0.02).box(-0.14, 0.1, 0.08, 0.14, 0.125, 0.11).end();
		// A stool with an accordion (beside the rug: whoever sings stands or sits there), the singer's horn on a stand.
		k.at(1.18, 0.28, 0.32, -25).mat(HomeTiles.TABLE_TOP).lathe(10, 0.18, 0.41, 0.2, 0.42, 0.2, 0.46).disc(0, 0.46, 0, 0.2, 10, true).mat(CommonTiles.BOARD_BROWN);

		for (int i = 0; i < 3; i++) {
			double a = Math.toRadians(30 + i * 120);
			k.bar(Math.cos(a) * 0.12, 0.42, Math.sin(a) * 0.12, Math.cos(a) * 0.2, 0, Math.sin(a) * 0.2, 0.026, 0.02, 5);
		}

		k.at(0, 0.46, 0, 20);
		HomeThings.accordion(k);
		k.end().end();
		k.mat(CommonTiles.IRON).at(-0.25, 0.28, 0.6).lathe(9, 0.16, 0, 0.15, 0.025, 0.02, 0.05).bar(0, 0.04, 0, 0, 1.35, 0, 0.013, 0.012, 5).mat(CommonTiles.STEEL, 0xFFE8C070).at(0, 1.42, -0.02, 0, 80, 0).both(true).lathe(9, 0.02, -0.2, 0.035, -0.06, 0.09, 0.05, 0.13, 0.08).both(false).end().end();
		// Little lamps along the edge.
		for (int i = 0; i < 5; i++) {
			double x = -1.3 + i * 0.65;
			k.mat(CommonTiles.STEEL, 0xFFD8B070).at(x, 0.28, 0.9).both(true).latheArc(6, 20, 160, 0.09, 0, 0.08, 0.13).both(false).end();
			k.mat(CommonTiles.LAMP_WARM, 0xFFFFE8B0).bright().ball(x, 0.32, 0.88, 0.032, 6, 4).lit();
		}

		k.mat(HomeTiles.RUG_ROUND).disc(0.1, 0.284, 0.25, 0.7, 16, true);
	}

	// --- The droid bench ----------------------------------------------------------------------------------------------------

	/** A bench 2 wide (top 0.9) where a droid is being mended: head, arm, chest plate, tools, a lamp on a joint, parts below. */
	private static void droidBench(Kit k) {
		k.mat(CommonTiles.IRON);

		for (int i = 0; i < 4; i++) {
			double x = i % 2 == 0 ? -0.92 : 0.92;
			double z = i < 2 ? -0.38 : 0.2;
			k.box(x - 0.035, 0, z - 0.035, x + 0.035, 0.84, z + 0.035, Kit.SIDES, 1);
		}

		k.mat(CommonTiles.GRATE).box(-0.9, 0.2, -0.4, 0.9, 0.23, 0.22);
		k.mat(CommonTiles.STEEL, 0xFFB8BCC0).bev(-1.0, 0.84, -0.45, 1.0, 0.9, 0.27, 0.012, Kit.ALL);
		k.mat(CommonTiles.PAINT_PANEL, 0xFF6A7478).box(-1.0, 0.9, -0.45, 1.0, 1.5, -0.42);
		int paint = k.pick(1, 0xFFE8E4D8, 0xFFD89858, 0xFF90B0B8, 0xFFB8C090);
		// The chest, open, wires out of it.
		k.at(-0.35, 0.9, -0.08, 12).mat(HomeTiles.DROID, paint).scale(0).bev(-0.2, 0, -0.15, 0.2, 0.32, 0.15, 0.03, Kit.ALL);
		k.mat(CommonTiles.PAINT, 0xFF20242A).onTop(-0.13, -0.09, 0.13, 0.09, 0.322, 0, 0, 0.5, 0.4).mat(CommonTiles.SWITCHES).onTop(-0.09, -0.06, 0.09, 0.06, 0.324, 0, 0, 0.5, 0.5);
		int[] wires = {Kit.RED, Kit.OCHRE, Kit.TEAL, 0xFF303438};

		for (int i = 0; i < 4; i++) {
			k.mat(CommonTiles.PAINT, wires[i]).soft(0.007, 4, -0.08 + i * 0.05, 0.31, 0, -0.1 + i * 0.08, 0.42 + 0.03 * i, 0.06, -0.02 + i * 0.09, 0.3, 0.17, 0.05 + i * 0.08, 0.02, 0.2 + 0.02 * i);
		}

		k.end();
		// The head on a ring, one eye dark.
		k.at(0.12, 0.9, -0.05, -14).mat(CommonTiles.IRON).lathe(9, 0.09, 0, 0.08, 0.05).mat(HomeTiles.DROID, paint).scale(0.4).lathe(12, 0.09, 0.05, 0.14, 0.08, 0.15, 0.2, 0.12, 0.29, 0.06, 0.33, 0, 0.335);
		k.mat(CommonTiles.PAINT, 0xFF282C30).surface(5, 1, (a, b) -> Kit.p(Math.sin((a - 0.5) * 1.7) * 0.155, 0.24 - 0.07 * b, Math.cos((a - 0.5) * 1.7) * 0.155));

		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 0.055, 0.205, 0.145, s * 20, 90, 0).mat(CommonTiles.STEEL).lathe(8, 0.032, 0, 0.032, 0.022, 0.024, 0.024);
			k.mat(CommonTiles.LAMP_WARM, s < 0 ? 0xFFFFD080 : 0xFF403830);

			if (s < 0) {
				k.bright();
			}

			k.disc(0, 0.02, 0, 0.025, 8, true).lit().end();
		}

		k.mat(CommonTiles.STEEL).bar(0.08, 0.3, 0, 0.12, 0.46, -0.03, 0.006, 0.004, 4).ball(0.12, 0.46, -0.03, 0.012, 5, 4).end();
		// An arm in pieces.
		k.at(0.55, 0.95, 0.02, 24).mat(HomeTiles.DROID, paint).scale(0.4).bar(-0.25, 0, 0, 0.02, 0, 0, 0.05, 0.045, 8).mat(CommonTiles.STEEL).ball(0.05, 0, 0, 0.045, 7, 5).bar(0.06, 0, 0, 0.27, 0.01, 0.06, 0.025, 0.025, 6);

		for (int i = 0; i < 3; i++) {
			k.bar(0.27, 0.01, 0.04 + i * 0.02, 0.35, 0.0, 0.03 + i * 0.035, 0.01, 0.007, 4);
		}

		k.end();
		CommonModels.gear(k.at(0.75, 0.915, 0.15), 0.07, 0.025, CommonTiles.IRON);
		k.end();
		CommonModels.gear(k.at(0.82, 0.93, 0.05, 20, 14, 0), 0.05, 0.02, CommonTiles.STEEL);
		k.end();
		CommonModels.pliers(k.at(-0.78, 0.915, 0.05, 30, 90, 0), 0.24);
		k.end();
		CommonModels.wrench(k.at(-0.66, 0.912, 0.16, -50, 90, 0), 0.28);
		k.end();
		// On the back wall: plans, tools; a jointed lamp.
		k.mat(CommonTiles.SCREEN).onSouth(0.35, 1.0, 0.85, 1.4, -0.417, 0, 0, 1, 1);
		k.at(-0.55, 1.42, -0.41, 0, 0, 180);
		CommonModels.hammer(k, 0.34);
		k.end().at(-0.75, 1.42, -0.41, 0, 0, 176);
		CommonModels.wrench(k, 0.3);
		k.end().at(-0.32, 1.42, -0.41, 0, 0, 182);
		CommonModels.pliers(k, 0.26);
		k.end();
		k.mat(HomeTiles.LINEN, 0xFFB8D0E8).at(-0.02, 1.22, -0.415, 0, 0, 3).onSouth(-0.15, -0.17, 0.15, 0.17, 0, 0, 0, 1, 1).mat(CommonTiles.SCRIPT, 0xFF305078).onSouth(-0.13, -0.15, 0.13, 0.15, 0.002, 0, 0, 1, 1).end();
		k.mat(CommonTiles.PAINT, Kit.OCHRE).latheAt(0.93, 0.9, -0.3, 9, 0.07, 0, 0.06, 0.03, 0, 0.03).bar(0.93, 0.92, -0.3, 0.8, 1.35, -0.33, 0.012, 0.012, 5).bar(0.8, 1.35, -0.33, 0.45, 1.52, -0.15, 0.012, 0.012, 5).at(0.42, 1.5, -0.13, 30, 24, 0).both(true).lathe(9, 0.1, -0.1, 0.045, 0.0, 0.03, 0.04, 0, 0.04).both(false);
		k.mat(CommonTiles.LAMP_WARM).bright().ball(0, -0.05, 0, 0.04, 7, 4).lit().end();
		// Below: a leg, a box of parts, a coil.
		CommonModels.crate(k.at(-0.5, 0.23, -0.1, 4), 0.6, 0.26, 0.42, CommonTiles.WOOD_GREY, 0xFFFFFFFF, false);
		k.mat(CommonTiles.SCRAP).heap(0, 0.16, 0, 0.26, 0.16, 0.17, k.v, 0.7).end();
		k.mat(HomeTiles.DROID, paint).scale(0.4).at(0.35, 0.3, -0.05, 10).bar(-0.28, 0, 0, 0.1, 0, 0, 0.065, 0.05, 8).mat(CommonTiles.STEEL).ball(0.13, 0, 0, 0.055, 7, 5).bar(0.15, 0, 0, 0.42, 0, 0, 0.03, 0.03, 6).bev(0.4, -0.07, -0.06, 0.46, 0.12, 0.08, 0.012).end();
	}

	// --- Market stalls -------------------------------------------------------------------------------------------------------

	/** Four posts of enamelled sheet on graphite feet, w wide and d deep; h0 the height behind, h1 in front; what the goods are lit with, and its box. */
	private static void posts(Kit k, double w, double d, double h0, double h1, int enamel) {
		for (int i = 0; i < 4; i++) {
			double x = (i % 2 == 0 ? -1 : 1) * w / 2;
			double z = (i < 2 ? -1 : 1) * d / 2;
			double h = i < 2 ? h0 : h1;
			k.mat(TechTiles.ENAMEL, enamel).box(x - 0.035, 0.1, z - 0.035, x + 0.035, h, z + 0.035, Kit.SIDES | Kit.UP, 1);
			k.mat(TechTiles.GRAPHITE).box(x - 0.06, 0, z - 0.06, x + 0.06, 0.1, z + 0.06, Kit.ALL & ~Kit.DOWN).box(x - 0.045, h * 0.55, z - 0.045, x + 0.045, h * 0.55 + 0.05, z + 0.045);
		}

		k.mat(CommonTiles.STEEL);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * w / 2, h0 - 0.05, -d / 2, s * w / 2, h1 - 0.05, d / 2, 0.05, 0.05);
		}

		k.box(-w / 2, h0 - 0.08, -d / 2 - 0.025, w / 2, h0 - 0.02, -d / 2 + 0.025).box(-w / 2, h1 - 0.08, d / 2 - 0.025, w / 2, h1 - 0.02, d / 2 + 0.025);
		stallLight(k, w * 0.32, h1 - 0.08, d / 2 - 0.05);
		stallBox(k, -w / 2 + 0.035, -d / 2 + 0.035, h0);
	}

	/** A tube of light under a stall's front bar, 2 half long, y: where it hangs. */
	private static void stallLight(Kit k, double half, double y, double z) {
		k.mat(TechTiles.GRAPHITE).box(-half - 0.05, y - 0.035, z - 0.035, half + 0.05, y, z + 0.035);
		k.mat(CommonTiles.LAMP_WARM, 0xFFFFF0D0).bright().box(-half, y - 0.05, z - 0.02, half, y - 0.035, z + 0.02, Kit.ALL & ~Kit.UP).lit();
	}

	/** The power box on a stall's rear left post (its inner corner at x, z), with a lamp and a cable from the top down to the ground. */
	private static void stallBox(Kit k, double x, double z, double h) {
		k.mat(TechTiles.CASING, 0xFFE8E0D0).box(x, 1.2, z - 0.07, x + 0.14, 1.45, z + 0.05);
		Tech.dot(k, Tech.TEAL, Tech.BURNS, x + 0.1, 1.39, z + 0.052, 0.014);
		k.mat(TechTiles.BREAKERS).onSouth(x + 0.015, 1.22, x + 0.125, 1.35, z + 0.052, 0, 0, 1, 1);
		k.mat(CommonTiles.CABLES).tube(0.014, 4, false, x + 0.05, h - 0.08, z, x + 0.05, 1.45, z).tube(0.014, 4, false, x + 0.05, 1.2, z, x + 0.03, 0.5, z, x + 0.04, 0.02, z + 0.03);
	}

	/** A sloping tarpaulin over them: one colour with a light band across its middle, sagging, a straight hem on a bar in front. */
	private static void canopy(Kit k, double w, double d, double h0, double h1, int one, int two) {
		int n = 8;
		double over = 0.18;
		double x0 = -w / 2 - over;
		double wide = w + over * 2;
		double z = d / 2 + over * 1.6;
		double edge = h1 + 0.05 + (h1 - h0) * over * 1.6 / d;
		k.both(true);

		for (int i = 0; i < n; i++) {
			int g = i;
			k.mat(CommonTiles.CANVAS, band(i, n, one, two));
			k.surface(2, 5, (a, b) -> {
				double t = (g + a) / n;
				double at = -d / 2 - over + (d + over * 2.6) * b;
				double q = Math.clamp((at + d / 2) / d, 0.0, 1.0);
				double y = h0 + 0.05 + (h1 - h0) * (at + d / 2) / d - 0.08 * Math.sin(Math.PI * q) * (0.6 + 0.4 * Math.sin(Math.PI * t));
				return Kit.p(x0 + wide * t, y, at);
			});
			k.surface(1, 1, (a, b) -> Kit.p(x0 + wide * (g + a) / n, edge - 0.17 * b, z + 0.02 * b));
		}

		k.both(false);
		k.mat(CommonTiles.STEEL).bar(x0, edge - 0.17, z + 0.02, x0 + wide, edge - 0.17, z + 0.02, 0.012, 0.012, 4);
	}

	/** The colour of the i-th of n lengths of a tarpaulin: its own, light in one broad band. */
	private static int band(int i, int n, int light, int own) {
		return i >= n / 4 && i < n / 2 ? light : i == n / 2 + 1 ? Kit.shade(own, 0.88) : own;
	}

	/** The counter of a stall: a top of pressed sheet on two graphite stands, cloth in front down to the ground. */
	private static void counter(Kit k, double w, double z0, double z1, double h, int cloth) {
		k.mat(TechTiles.ENAMEL, Tech.SAND).bev(-w / 2, h - 0.05, z0, w / 2, h, z1, 0.012, Kit.ALL);
		k.mat(TechTiles.GRAPHITE);

		for (int s = -1; s <= 1; s += 2) {
			double x = s * (w / 2 - 0.2);
			k.box(x - 0.035, 0.05, (z0 + z1) / 2 - 0.05, x + 0.035, h - 0.05, (z0 + z1) / 2 + 0.05, Kit.SIDES).box(x - 0.05, 0, z0 + 0.04, x + 0.05, 0.05, z1 - 0.04).box(x - 0.045, h - 0.09, z0 + 0.05, x + 0.045, h - 0.05, z1 - 0.05);
		}

		k.box(-w / 2 + 0.2, 0.3, (z0 + z1) / 2 - 0.02, w / 2 - 0.2, 0.36, (z0 + z1) / 2 + 0.02);

		if (cloth != 0) {
			k.mat(CommonTiles.CANVAS_WORN, cloth).both(true).surface(12, 3, (a, b) -> Kit.p((a - 0.5) * (w + 0.02), h + 0.004 - (h - 0.06) * b, z1 + 0.012 + 0.03 * Math.sin(a * 37) * b)).both(false);
		}
	}

	private static int[] stripes(Kit k) {
		int[][] of = {{0xFFE8DCC4, 0xFFC06848}, {0xFFE8DCC4, 0xFF5C9088}, {0xFFE8D8B0, 0xFFC89848}, {0xFFE4E0D4, 0xFF587898}, {0xFFD8D0B8, 0xFF7C8C58}};
		return of[(int) (k.r(60) * of.length) % of.length];
	}

	/** A small display that stands among the goods: what it is, and what it costs in running light. */
	private static void price(Kit k, double x, double y, double z, int sign) {
		k.at(x, y, z, k.r((int) (x * 40) + 200, -14, 14), -12, 0).mat(TechTiles.GRAPHITE).bev(-0.095, 0, -0.02, 0.095, 0.15, 0.006, 0.01, Kit.ALL).sign(sign, 0xFFF0ECD8, -0.045, 0.085, 0.0075, 0.075);
		k.mat(TechTiles.TICKER).bright().onSouth(-0.002, 0.035, 0.085, 0.125, 0.0075, 0.0, 0, 0.5, 0.75).lit().end();
	}

	/** Frame, roof and bare table: closed for the day, or for goods of one's own (table 0.9 high). */
	private static void stallEmpty(Kit k) {
		int[] c = stripes(k);
		posts(k, 2.4, 1.3, 2.45, 2.15, Tech.SAND);
		canopy(k, 2.4, 1.3, 2.45, 2.15, c[0], c[1]);
		counter(k, 2.3, -0.05, 0.6, 0.9, 0);
		CommonModels.crate(k.at(-0.6, 0, 0.2, 8), 0.6, 0.4, 0.42, CommonTiles.WOOD_GREY, 0xFFFFFFFF, true);
		k.end();
		k.mat(CommonTiles.CANVAS_WORN, 0xFFD8D0B8);
		CommonModels.sack(k, 0.5, 0, 0.2, 20, 0, 0xFFE0D0B0, k.v);
	}

	private static void stallFish(Kit k) {
		int[] c = {0xFFE4E0D4, k.pick(1, 0xFF5C9088, 0xFF587898)};
		posts(k, 2.4, 1.4, 2.5, 2.2, Tech.ENAMELS[1]);
		canopy(k, 2.4, 1.4, 2.5, 2.2, c[0], c[1]);
		// A sloping trough of zinc full of ice.
		k.mat(TechTiles.RIBBED, c[1]).box(-1.15, 0.08, -0.1, 1.15, 0.62, 0.62).mat(TechTiles.GRAPHITE).box(-1.12, 0, -0.07, 1.12, 0.08, 0.59, Kit.SIDES).mat(TechTiles.PLATE_DARK).box(-0.3, 0.1, 0.62, 0.3, 0.54, 0.628, Kit.SIDES | Kit.UP);
		k.sign(0, 0xFFF0ECD8, 0, 0.32, 0.63, 0.4);
		k.at(0, 0.78, 0.28, 0, 14, 0).mat(CommonTiles.STEEL).box(-1.18, -0.14, -0.44, 1.18, 0.04, -0.41).box(-1.18, -0.14, 0.41, 1.18, 0.04, 0.44).box(-1.18, -0.14, -0.41, -1.15, 0.04, 0.41).box(1.15, -0.14, -0.41, 1.18, 0.04, 0.41);
		HarbourGoods.onIce(k.at(-0.6, 0.015, 0), 1.08, 0.8, 0.0);
		k.end();
		k.mat(HarbourTiles.ICE).box(-0.05, -0.04, -0.41, 1.15, 0.015, 0.41);
		// Heaped bigger fish, crabs, shells.
		for (int i = 0; i < 4; i++) {
			HarbourGoods.fish(k.other(k.v + i).at(0.14 + i * 0.13, 0.06, -0.12, 8 + k.r(i, -8, 8), -4, 90), 0.52);
			k.end();
		}

		for (int i = 0; i < 6; i++) {
			CommonWild.shell(k.other(k.v * 3 + i), 0.72 + (i % 3) * 0.14, 0.03, -0.25 + (i / 3) * 0.15, 0.09);
		}

		for (int i = 0; i < 3; i++) {
			k.at(0.76 + (i % 2) * 0.2, 0.025, 0.12 + i * 0.09, i * 50).mat(HarbourTiles.CRAB_BACK).ball(0, 0.02, 0, 0.075, 0.04, 0.06, 8, 3, 0, 90).mat(CommonTiles.PAINT, 0xFFC86848);

			for (int s = -1; s <= 1; s += 2) {
				k.bar(s * 0.06, 0.02, 0.03, s * 0.12, 0.015, 0.08, 0.012, 0.018, 4).bar(s * 0.07, 0.02, 0, s * 0.14, 0.0, 0.0, 0.007, 0.004, 3).bar(s * 0.06, 0.02, -0.03, s * 0.12, 0.0, -0.07, 0.007, 0.004, 3);
			}

			k.end();
		}

		k.end();
		price(k, -0.85, 0.9, -0.05, 0);
		price(k, 0.35, 0.9, -0.05, 11);
		// Fish hanging from the front bar, a scale, a bucket.
		for (int i = 0; i < 6; i++) {
			double x = -1.0 + i * 0.4;

			if (i == 3) {
				continue;
			}

			k.mat(CommonTiles.ROPE).bar(x, 2.12, 0.68, x, 1.94, 0.68, 0.005, 0.005, 3);
			HarbourGoods.fish(k.other(k.v + i * 5).at(x, 1.78, 0.68, k.r(i + 30, -30, 30), 90, 0).at(0, 0, 0, 0, 0, 90), k.r(i + 40, 0.28, 0.4));
			k.end().end();
		}

		k.mat(CommonTiles.IRON).bar(0.2, 2.12, 0.68, 0.2, 1.9, 0.68, 0.008, 0.008, 4).mat(CommonTiles.STEEL, 0xFFE8C070).at(0.2, 1.82, 0.68, 0, 90, 0).lathe(12, 0, -0.03, 0.09, -0.03, 0.09, 0.02, 0.08, 0.025).mat(HarbourTiles.DIAL).disc(0, 0.021, 0, 0.082, 12, true).end();
		k.mat(CommonTiles.IRON).bar(0.2, 1.73, 0.68, 0.2, 1.68, 0.68, 0.006, 0.006, 4);

		for (int i = 0; i < 3; i++) {
			double a = i * 2.094;
			k.bar(0.2, 1.68, 0.68, 0.2 + Math.cos(a) * 0.13, 1.5, 0.68 + Math.sin(a) * 0.13, 0.003, 0.003, 3);
		}

		k.mat(CommonTiles.STEEL).both(true).latheAt(0.2, 1.5, 0.68, 12, 0.03, -0.05, 0.1, -0.03, 0.14, 0).both(false);
		CommonModels.barrelBody(k.at(-0.9, 0, -0.4), 0.22, 0.5, 0xFFFFFFFF, true);
		k.mat(HarbourTiles.ICE).disc(0, 0.44, 0, 0.2, 10, true).end();
	}

	/** A cone of powder in an open sack or bowl. */
	private static void powder(Kit k, double x, double y, double z, double r, int colour, boolean sack) {
		k.at(x, y, z);

		if (sack) {
			k.mat(CommonTiles.BURLAP, 0xFFE8D8B8).lathe(9, r * 0.8, 0, r * 1.05, r * 0.4, r, r * 0.9, r * 1.12, r * 1.0, r * 1.05, r * 1.14, r * 0.92, r * 1.05);
			k.mat(CommonTiles.RUBBLE, colour).scale(0.5).lathe(9, r * 0.97, r * 1.0, r * 0.5, r * 1.35, 0, r * 1.6);
		} else {
			HomeKitchen.bowl(k, r, r * 0.6, (int) (x * 10 + 50));
			k.mat(CommonTiles.RUBBLE, colour).scale(0.5).lathe(9, r * 0.9, r * 0.55, r * 0.45, r * 0.95, 0, r * 1.2);
		}

		// A scoop in some.
		if (colour % 3 == 0) {
			k.mat(CommonTiles.BOARD_BROWN).bar(0, r * 1.25, 0, r * 0.7, r * 1.9, r * 0.3, 0.012, 0.014, 4);
		}

		k.end();
	}

	private static final int[] SPICES = {0xFFE89830, 0xFFC84828, 0xFFE8D040, 0xFF8CA048, 0xFF9C5038, 0xFFF0E8E0, 0xFF604838, 0xFFD87088, 0xFF5898A0, 0xFFB8783C};

	/** Spices, tea and salts: a tent with a point, steps with bowls and sacks, bundles of herbs. */
	private static void stallSpices(Kit k) {
		int[] c = {0xFFE8C880, k.pick(1, 0xFFB85840, 0xFF9C5878, 0xFFC88838)};

		for (int i = 0; i < 4; i++) {
			double x = i % 2 == 0 ? -1.15 : 1.15;
			double z = i < 2 ? -0.65 : 0.65;
			k.mat(TechTiles.ENAMEL, Tech.ENAMELS[3]).bar(x, 0.05, z, x, 2.05, z, 0.035, 0.03, 7).mat(TechTiles.GRAPHITE).latheAt(x, 0, z, 8, 0.08, 0, 0.07, 0.05, 0.045, 0.09).latheAt(x, 2.05, z, 7, 0.045, 0, 0.045, 0.05, 0, 0.07);
		}

		stallBox(k, -1.13, -0.63, 2.02);

		// The roof: four sails to a point.
		int n = 16;
		k.both(true);

		for (int i = 0; i < n; i++) {
			int g = i;
			k.mat(CommonTiles.CANVAS, i % 4 == 1 ? c[0] : c[1]).surface(1, 5, (a, b) -> {
				double t = (g + a) / n * 4;
				int side = (int) Math.min(3, Math.floor(t));
				double f = t - side;
				double[] cx = {-1.25, 1.25, 1.25, -1.25, -1.25};
				double[] cz = {0.75, 0.75, -0.75, -0.75, 0.75};
				double x = cx[side] + (cx[side + 1] - cx[side]) * f;
				double z = cz[side] + (cz[side + 1] - cz[side]) * f;

				if (b > 0.85) {
					// The hanging edge.
					return Kit.p(x * 1.01, 1.82 + 0.03 * Math.sin(f * 25), z * 1.01);
				}

				double q = b / 0.8;
				return Kit.p(x * q, 2.95 - 0.92 * Math.pow(q, 0.62) - 0.05 * Math.sin(Math.PI * f) * q, z * q);
			});
		}

		k.both(false);
		k.mat(CommonTiles.STEEL, 0xFFE8C070).latheAt(0, 2.93, 0, 7, 0.05, 0, 0.02, 0.05, 0.045, 0.1, 0, 0.18);
		// Steps with bowls.
		k.mat(TechTiles.RIBBED, Kit.shade(c[1], 0.95)).box(-1.05, 0, -0.15, 1.05, 0.7, 0.15).box(-1.05, 0, 0.15, 1.05, 0.42, 0.45);
		k.mat(TechTiles.ENAMEL, Tech.SAND).bev(-1.08, 0.7, -0.17, 1.08, 0.74, 0.17, 0.01, Kit.ALL).bev(-1.08, 0.42, 0.13, 1.08, 0.46, 0.48, 0.01, Kit.ALL);
		k.mat(HomeTiles.INLAY).onSouth(-0.5, 0.04, 0, 0.4, 0.452, 0, 0, 1, 1).onSouth(0, 0.04, 0.5, 0.4, 0.452, 0, 0, 1, 1);

		for (int i = 0; i < 7; i++) {
			powder(k, -0.9 + i * 0.3, 0.74, 0.0, 0.115, SPICES[(i * 3 + k.v) % 10], false);
			powder(k, -0.9 + i * 0.3, 0.46, 0.31, 0.12, SPICES[(i * 3 + k.v + 5) % 10], false);
		}

		powder(k, -0.85, 0, 0.75, 0.2, SPICES[k.v % 10], true);
		powder(k, -0.4, 0, 0.72, 0.18, SPICES[(k.v + 4) % 10], true);
		powder(k, 0.88, 0, 0.74, 0.21, SPICES[(k.v + 7) % 10], true);
		// Bundles and strings of dried things under the edge, a balance on the top step.
		for (int i = 0; i < 7; i++) {
			double x = -0.95 + i * 0.32;

			if (i % 3 == 2) {
				k.mat(CommonTiles.ROPE).bar(x, 2.06, 0.65, x + 0.01, 1.57, 0.62, 0.004, 0.004, 3);

				for (int j = 0; j < 5; j++) {
					k.mat(HomeTiles.FRUIT, j % 2 == 0 ? 0xFFC04830 : 0xFFD87838).ball(x + (j % 2) * 0.02, 1.88 - j * 0.075, 0.62, 0.035, 0.045, 0.035, 6, 4, -90, 90);
				}
			} else {
				k.at(x, 1.98, 0.62, 0, 0, 180).cross(i % 2 == 0 ? CommonTiles.TUFT : CommonTiles.TUFT_GREEN, k.pick(i, 0xFFE8D8A8, 0xFFC8D0A0, 0xFFD8B0C0), 0, 0, 0, 0.22, 0.38, 3, i * 25).end();
			}
		}

		k.mat(CommonTiles.STEEL, 0xFFE8C070).at(0.9, 0.74, -0.08, 20).lathe(8, 0.06, 0, 0.05, 0.02, 0.012, 0.03, 0.01, 0.34).bar(-0.17, 0.33, 0, 0.17, 0.3, 0, 0.007, 0.007, 4);

		for (int s = -1; s <= 1; s += 2) {
			k.latheAt(s * 0.17, 0.12 - s * 0.015, 0, 9, 0.02, 0, 0.065, 0.02).bar(s * 0.17, 0.32 - s * 0.015, 0, s * 0.17 - 0.06, 0.14 - s * 0.015, 0, 0.002, 0.002, 3).bar(s * 0.17, 0.32 - s * 0.015, 0, s * 0.17 + 0.06, 0.14 - s * 0.015, 0, 0.002, 0.002, 3);
		}

		k.end();
	}

	/** Scrap and spare parts: an iron frame, a roof of rusty sheets, a table of finds, tyres, a sign of a cog. */
	private static void stallScrap(Kit k) {
		posts(k, 2.4, 1.3, 2.4, 2.25, 0xFFB8B4AC);

		for (int i = 0; i < 4; i++) {
			k.at(-1.0 + i * 0.67, 2.335 + (i % 2) * 0.025, 0.05, k.r(i, -3, 3), 6.5, 0).mat(CommonTiles.CORRUGATED, k.pick(i + 5, 0xFFFFFFFF, 0xFFC8A088, 0xFF98B0A8, 0xFFE0C0A0)).box(-0.38, -0.01, -0.85, 0.38, 0.012, 0.85).end();
		}

		k.mat(CommonTiles.PAINT_PANEL, k.pick(1, 0xFF7C9490, 0xFFB07850)).box(-1.12, 0.05, 0.55, 1.12, 0.85, 0.58);
		k.mat(TechTiles.GRAPHITE).box(-1.18, 0.85, -0.2, 1.18, 0.9, 0.62).box(-1.1, 0, -0.16, -1.02, 0.85, -0.08, Kit.SIDES).box(1.02, 0, -0.16, 1.1, 0.85, -0.08, Kit.SIDES);
		k.at(0, 0.45, 0.6, 0, 90, 0);
		CommonModels.gear(k, 0.22, 0.03, CommonTiles.RUST);
		k.end();
		// On the table.
		k.mat(CommonTiles.SCRAP).heap(-0.75, 0.9, 0.15, 0.36, 0.26, 0.3, k.v, 0.9);
		CommonModels.gear(k.at(-0.2, 0.93, 0.35, 20), 0.14, 0.04, CommonTiles.IRON);
		k.end();
		CommonModels.gear(k.at(-0.17, 0.97, 0.3, 50, 8, 0), 0.09, 0.04, CommonTiles.STEEL);
		k.end();
		k.mat(HomeTiles.DROID, k.pick(3, 0xFFE8E4D8, 0xFFD89858, 0xFF90B0B8)).scale(0.4).at(0.18, 0.9, 0.1, 20).lathe(12, 0.09, 0, 0.14, 0.03, 0.15, 0.15, 0.12, 0.24, 0.06, 0.28, 0, 0.285).mat(CommonTiles.PAINT, 0xFF282C30).onSouth(-0.08, 0.12, 0.08, 0.18, 0.151, 0, 0, 0.4, 0.2).mat(CommonTiles.LAMP_DEAD).at(-0.04, 0.15, 0.152, 0, 90, 0)
				.disc(0, 0, 0, 0.026, 8, true).end().at(0.04, 0.15, 0.152, 0, 90, 0).disc(0, 0, 0, 0.026, 8, true).end().end();
		k.mat(CommonTiles.CABLES).hoop(0.55, 0.95, 0.2, 0.15, 0.045, 12, 5, 1).hoop(0.56, 1.02, 0.2, 0.13, 0.04, 12, 5, 1);
		k.mat(CommonTiles.PAINT, Kit.RED).at(0.95, 0.9, 0.2, -12).bev(-0.13, 0, -0.18, 0.13, 0.22, 0.18, 0.015, Kit.ALL).mat(CommonTiles.GAUGES).onSouth(-0.11, 0.02, 0.11, 0.2, 0.182, 0, 0, 1, 1).mat(CommonTiles.STEEL).bow(-0.08, 0.22, 0, 0.08, 0.22, 0, 0, 0.08, 0, 0.012, 5, 4).end();
		CommonModels.wrench(k.at(0.2, 0.915, 0.48, 80, 90, 0), 0.34);
		k.end();
		CommonModels.pliers(k.at(0.55, 0.915, 0.5, -70, 90, 0), 0.26);
		k.end();
		price(k, -0.42, 0.9, 0.5, 3);
		price(k, 0.8, 0.9, 0.5, 3);
		// Hanging: a wheel, pipes, a lamp's shell, chains.
		k.mat(CommonTiles.IRON).bar(-0.8, 2.17, 0.6, -0.8, 2.0, 0.6, 0.006, 0.006, 3).hoop(-0.8, 1.78, 0.6, 0.2, 0.025, 14, 5, 2).bar(-1.0, 1.78, 0.6, -0.6, 1.78, 0.6, 0.012, 0.012, 4).bar(-0.8, 1.58, 0.6, -0.8, 1.98, 0.6, 0.012, 0.012, 4);
		k.chain(-0.3, 2.17, 0.6, 0.55, 0.05).chain(0.75, 2.17, 0.6, 0.4, 0.05);
		k.at(0.2, 1.65, 0.6);
		CommonLamps.lantern(k, 6, 0.09, 0.25, false, 0xFFC89878);
		k.end().mat(CommonTiles.ROPE).bar(0.2, 2.17, 0.6, 0.2, 1.98, 0.6, 0.006, 0.006, 3);
		k.mat(CommonTiles.PIPE, 0xFFB87850).at(0.75, 1.75, 0.6, 20).soft(0.03, 6, -0.12, -0.14, 0, -0.12, 0.02, 0, 0, 0.08, 0, 0.13, 0.02, 0, 0.13, -0.2, 0).end();
		// Beside and behind: old wheels, sheets.
		k.at(1.3, 0.3, 0.35, 90, -14, 0).mat(TechTiles.GRAPHITE).hoop(0, 0, 0, 0.26, 0.04, 14, 5, 2).mat(CommonTiles.STEEL).hoop(0, 0, 0, 0.1, 0.03, 10, 4, 2);

		for (int i = 0; i < 9; i++) {
			double a = Math.toRadians(i * 40);
			k.quad(Kit.p(Math.cos(a) * 0.1, Math.sin(a) * 0.1, -0.02), Kit.p(Math.cos(a) * 0.24, Math.sin(a) * 0.24, -0.02), Kit.p(Math.cos(a + 0.5) * 0.24, Math.sin(a + 0.5) * 0.24, 0.03), Kit.p(Math.cos(a + 0.5) * 0.1, Math.sin(a + 0.5) * 0.1, 0.03), 0, 0, 0.3, 0.3);
		}

		k.end();
		k.mat(CommonTiles.RUST).at(-0.7, 0, -0.5, 6, -10, 0).box(-0.4, 0, -0.012, 0.4, 1.1, 0.012).end();
		k.mat(CommonTiles.PAINT_PANEL, 0xFF8CA8A0).at(0.1, 0, -0.52, -4, -12, 3).box(-0.35, 0, -0.012, 0.35, 0.95, 0.012).end();
		CommonModels.barrelBody(k.at(0.85, 0, -0.35), 0.21, 0.6, 0xFFB8B0A8, true);
		k.mat(CommonTiles.PIPE, 0xFF90A0A0).bar(-0.05, 0.1, 0.03, -0.12, 1.1, 0.06, 0.025, 0.025, 6).bar(0.06, 0.1, 0, 0.12, 1.2, -0.05, 0.02, 0.02, 6).mat(CommonTiles.RUST).bar(0.02, 0.1, -0.05, 0.04, 0.95, -0.12, 0.03, 0.03, 6).end();
	}

	/**
	 * Bexa's clothes: whoever passes sees at once what is sold here. Two figures wear it between the posts, more stand beside the stall (props of their own), a tall
	 * mirror to look at oneself, the sign of a tunic over the awning; on the short counter folded things, a few bolts of cloth and the glasses for the lamp.
	 */
	private static void stallCloth(Kit k) {
		int[] c = {0xFFE8DCC4, 0xFF9C6078};
		posts(k, 3.0, 1.3, 2.45, 2.3, Tech.ENAMELS[4]);
		canopy(k, 3.0, 1.3, 2.45, 2.3, c[0], c[1]);
		stallLight(k, 1.45, 2.16, 0.62);
		counter(k, 1.0, 0.0, 0.62, 0.85, Kit.shade(c[1], 1.1));

		// On the counter: two bolts, a pile of folded shirts, two glasses for the lamp.
		for (int i = 0; i < 2; i++) {
			double x = -0.37 + i * 0.17;
			k.mat(HomeModels.print(k, i), HomeModels.cloth(k, i + 5)).scale(0.5).bar(x, 0.93, 0.05, x + 0.02, 0.93, 0.56, 0.075, 0.075, 9).mat(CommonTiles.BOARD_BROWN).bar(x, 0.93, 0.02, x + 0.02, 0.93, 0.59, 0.02, 0.02, 5);
		}

		for (int i = 0; i < 4; i++) {
			k.mat(HomeTiles.KNIT, new int[] {0xFFB8935A, 0xFF4E8C84, 0xFF35496A, 0xFF5E3E8C}[i]).scale(0.4).at(0.06, 0.86 + i * 0.05, 0.3, k.r(i, -6, 6)).bev(-0.13, 0, -0.16, 0.13, 0.048, 0.16, 0.014, Kit.ALL).end();
		}

		for (int i = 0; i < 2; i++) {
			k.at(0.34, 0.86, 0.16 + i * 0.3).mat(CommonTiles.STEEL).lathe(12, 0.085, 0, 0.09, 0.02, 0.085, 0.035);
			k.mat(CommonTiles.LAMP_WARM, i == 0 ? 0xFFFFE0A0 : 0xFF9FE0D8).bright().lathe(12, 0.08, 0.035, 0.088, 0.1, 0.05, 0.17, 0, 0.19).lit().end();
		}

		price(k, -0.28, 0.85, 0.56, 3);
		price(k, 0.33, 0.85, 0.58, 3);
		// What she wears behind her: plain lengths, so that the figures stand out before them.
		k.mat(CommonTiles.BOARD_BROWN).bar(-1.45, 2.1, -0.45, 1.45, 2.1, -0.45, 0.02, 0.02, 5);

		for (int s = -1; s <= 1; s += 2) {
			for (int i = 0; i < 2; i++) {
				double x = s * (1.0 + i * 0.3) - 0.17;
				k.mat(CommonTiles.CANVAS, i == 0 ? 0xFFE6D8BE : 0xFFC9B9A0).both(true).surface(5, 4, (a, b) -> Kit.p(x + 0.34 * a, 2.12 - 1.75 * b, -0.42 + 0.025 * Math.sin(a * 15 + b * 2))).both(false);
			}
		}

		// The figures between the posts.
		ClothesStands.figure(k.at(-0.98, 0, 0.16, 8), "twilight", 0.94F);
		k.end();
		ClothesStands.figure(k.at(0.98, 0, 0.16, -8), "sentinel", 0.94F);
		k.end();

		// The sign over the awning: a tunic on a dark board, lit from above.
		k.mat(CommonTiles.STEEL).beam(-0.4, 2.3, 0.72, -0.4, 2.6, 0.72, 0.04, 0.03).beam(0.4, 2.3, 0.72, 0.4, 2.6, 0.72, 0.04, 0.03);
		k.at(0, 2.5, 0.74, 0, -6, 0).mat(CommonTiles.BOARD_BROWN).bev(-0.56, 0, -0.03, 0.56, 0.74, 0.03, 0.02, Kit.ALL).mat(CommonTiles.PAINT, 0xFF1E3038).box(-0.51, 0.05, 0.03, 0.51, 0.69, 0.04);
		int cloth = 0xFFE2B25A;
		int dark = 0xFF9C6078;
		k.mat(HomeTiles.LINEN, cloth).box(-0.16, 0.12, 0.04, 0.16, 0.6, 0.075).box(-0.2, 0.12, 0.04, 0.2, 0.26, 0.07);
		k.at(-0.13, 0.6, 0, 0, 0, 34).box(-0.3, -0.14, 0.04, 0.02, 0.0, 0.07).mat(HomeTiles.LINEN, dark).box(-0.3, -0.14, 0.07, -0.25, 0.0, 0.078).end();
		k.mat(HomeTiles.LINEN, cloth).at(0.13, 0.6, 0, 0, 0, -34).box(-0.02, -0.14, 0.04, 0.3, 0.0, 0.07).mat(HomeTiles.LINEN, dark).box(0.25, -0.14, 0.07, 0.3, 0.0, 0.078).end();
		k.mat(HomeTiles.LINEN, dark).box(-0.17, 0.3, 0.075, 0.17, 0.35, 0.083).mat(CommonTiles.PAINT, 0xFF1E3038).box(-0.05, 0.53, 0.075, 0.05, 0.605, 0.08);
		k.mat(CommonTiles.STEEL).tube(0.012, 5, false, -0.3, 0.72, 0.0, -0.3, 0.84, 0.1, -0.3, 0.82, 0.16).tube(0.012, 5, false, 0.3, 0.72, 0.0, 0.3, 0.84, 0.1, 0.3, 0.82, 0.16);
		k.mat(CommonTiles.LAMP_WARM, 0xFFFFF0D0).bright().box(-0.34, 0.79, 0.14, -0.26, 0.81, 0.19).box(0.26, 0.79, 0.14, 0.34, 0.81, 0.19).lit().end();
	}

	/** A tall mirror on two feet, leaning back a little, to see oneself from head to toe. */
	private static void mirrorTall(Kit k) {
		k.at(0, 0, 0, 0, -7, 0).mat(CommonTiles.BOARD_BROWN).bev(-0.42, 0.06, -0.03, -0.34, 1.95, 0.03, 0.012, Kit.ALL).bev(0.34, 0.06, -0.03, 0.42, 1.95, 0.03, 0.012, Kit.ALL).bev(-0.42, 1.88, -0.03, 0.42, 1.98, 0.03, 0.012, Kit.ALL)
				.bev(-0.42, 0.08, -0.03, 0.42, 0.18, 0.03, 0.012, Kit.ALL).box(-0.35, 0.15, -0.025, 0.35, 1.9, -0.01);
		k.mat(HomeTiles.MIRROR).onSouth(-0.34, 0.18, 0.34, 1.03, 0.0, 0, 0, 1, 1).onSouth(-0.34, 1.03, 0.34, 1.88, 0.0, 0, 0, 1, 1).end();
		k.mat(CommonTiles.BOARD_BROWN).bev(-0.44, 0, -0.3, -0.34, 0.07, 0.24, 0.012, Kit.ALL).bev(0.34, 0, -0.3, 0.44, 0.07, 0.24, 0.012, Kit.ALL).beam(-0.39, 0.05, -0.27, -0.39, 1.1, -0.13, 0.05, 0.05).beam(0.39, 0.05, -0.27, 0.39, 1.1, -0.13, 0.05, 0.05);
	}

	/** Sea fruit, roots and kelp in sloping crates, a gabled awning, garlands. */
	private static void stallFruit(Kit k) {
		int[] c = {0xFFE8E0C0, k.pick(1, 0xFF7C9858, 0xFFC87840)};

		for (int i = 0; i < 4; i++) {
			double x = i % 2 == 0 ? -1.2 : 1.2;
			double z = i < 2 ? -0.65 : 0.65;
			k.mat(TechTiles.ENAMEL, Tech.ENAMELS[5]).box(x - 0.035, 0.1, z - 0.035, x + 0.035, 2.1, z + 0.035, Kit.SIDES | Kit.UP, 1).mat(TechTiles.GRAPHITE).box(x - 0.06, 0, z - 0.06, x + 0.06, 0.1, z + 0.06, Kit.ALL & ~Kit.DOWN);
		}

		stallLight(k, 0.8, 2.04, 0.58);
		stallBox(k, -1.165, -0.615, 2.08);
		k.mat(CommonTiles.STEEL).box(-1.35, 2.62, -0.03, 1.35, 2.68, 0.03);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.STEEL).box(-1.25, 2.04, s * 0.65 - 0.025, 1.25, 2.1, s * 0.65 + 0.025).beam(s * 1.2, 2.07, -0.65, s * 1.2, 2.65, 0, 0.05, 0.04).beam(s * 1.2, 2.07, 0.65, s * 1.2, 2.65, 0, 0.05, 0.04);
			int g = s;
			int n = 8;
			k.both(true);

			for (int i = 0; i < n; i++) {
				int q = i;
				k.mat(CommonTiles.CANVAS, band(i, n, c[0], c[1])).surface(2, 4, (a, b) -> {
					double x = -1.36 + 2.72 * (q + a) / n;

					if (b > 0.9) {
						return Kit.p(x, 1.93 - 0.06 * Math.sin(Math.PI * a), g * 0.87);
					}

					double t = b / 0.75;
					return Kit.p(x, 2.7 - 0.62 * t - 0.05 * Math.sin(Math.PI * t), g * 0.85 * t);
				});
			}

			k.both(false);
		}

		// Two rows of sloping crates.
		k.mat(TechTiles.RIBBED, 0xFFD8D4C8).box(-1.1, 0, -0.15, 1.1, 0.7, 0.25).box(-1.1, 0, 0.25, 1.1, 0.36, 0.7);

		for (int i = 0; i < 8; i++) {
			double x = -0.8 + (i % 4) * 0.535;
			double y = i < 4 ? 0.7 : 0.36;
			double z = i < 4 ? 0.06 : 0.5;
			k.at(x, y, z, 0, 16, 0).mat(TechTiles.ENAMEL, Tech.ENAMELS[(i * 2 + k.v) % 3 == 0 ? 1 : (i + k.v) % 3 == 1 ? 3 : 5]).box(-0.25, 0, -0.2, 0.25, 0.13, -0.18).box(-0.25, 0, 0.18, 0.25, 0.11, 0.2).box(-0.25, 0, -0.18, -0.235, 0.12, 0.18).box(0.235, 0, -0.18, 0.25, 0.12, 0.18);
			int kind = (i + k.v) % 8;

			if (kind == 3) {
				k.mat(CommonTiles.RUBBLE, 0xFF70805C).box(-0.235, 0, -0.18, 0.235, 0.05, 0.18, Kit.UP);
				k.cross(CommonTiles.KELP, 0xFFFFFFFF, -0.1, 0.03, 0, 0.35, 0.3, 3, 10).cross(CommonTiles.KELP, 0xFFE8F0C0, 0.11, 0.03, 0.02, 0.35, 0.28, 3, 50);
			} else if (kind == 6) {
				for (int j = 0; j < 7; j++) {
					k.mat(HomeTiles.FRUIT, 0xFFE8B870).bar(-0.2 + j * 0.065, 0.08 + (j % 2) * 0.03, 0.14, -0.2 + j * 0.065, 0.1, -0.12, 0.034, 0.012, 6);
				}

				k.cross(CommonTiles.TUFT_GREEN, 0xFFFFFFFF, 0, 0.06, -0.14, 0.45, 0.16, 2, 0);
			} else {
				k.mat(HomeTiles.FRUIT, 0xFF806850).box(-0.235, 0, -0.18, 0.235, 0.05, 0.18, Kit.UP);

				for (int j = 0; j < 12; j++) {
					HomeKitchen.fruitOnly(k, -0.17 + (j % 4) * 0.115 + (j / 4 % 2) * 0.02, 0.085 + 0.02 * k.r(i * 13 + j), -0.115 + (j / 4) * 0.115, 0.058, kind);
				}
			}

			k.end();
		}

		price(k, -0.53, 0.76, 0.255, 4);
		price(k, 0.54, 0.76, 0.255, 4);

		// Garlands, baskets, melons on the floor.
		for (int i = 0; i < 5; i++) {
			double x = -0.95 + i * 0.47;
			k.mat(CommonTiles.ROPE).bar(x, 2.05, 0.62, x, 1.55, 0.62, 0.005, 0.005, 3);

			for (int j = 0; j < 5; j++) {
				k.mat(HomeTiles.FRUIT, i % 2 == 0 ? (j % 2 == 0 ? 0xFFE8D8A8 : 0xFFF0ECD8) : 0xFFC05038).ball(x + (j % 2 == 0 ? -0.03 : 0.03), 1.9 - j * 0.08, 0.62, 0.042, 5, 3);
			}
		}

		for (int i = 0; i < 4; i++) {
			k.mat(HomeTiles.FRUIT, k.pick(i + 9, 0xFF6C9058, 0xFFD8A048, 0xFF88A878)).at(-1.35 + (i % 2) * 0.05, 0.14 + (i == 3 ? 0.2 : 0), 0.1 + i * 0.26 - (i == 3 ? 0.55 : 0), i * 50).ball(0, 0, 0, 0.15, 0.14, 0.15, 9, 6, -90, 90).end();
		}
	}

	/** Curios on a cart with a big umbrella: shells, a skull, lamps, a doll, a lute, books, masks. */
	private static void stallCurios(Kit k) {
		int[] c = stripes(k);
		int wood = HomeModels.wood(k, 2);
		// The cart.
		k.mat(TechTiles.ENAMEL, k.pick(1, Tech.ENAMELS)).box(-0.95, 0.5, -0.4, 0.95, 0.85, 0.4);
		k.mat(CommonTiles.BOARD_BROWN, wood).box(-1.02, 0.85, -0.47, 1.02, 0.9, 0.5);
		k.mat(TechTiles.GRAPHITE).bev(-1.0, 0.4, -0.42, 1.0, 0.5, 0.42, 0.03, Kit.ALL);
		k.mat(CommonTiles.STEEL).beam(0.95, 0.56, -0.33, 1.55, 0.72, -0.33, 0.04, 0.04).beam(0.95, 0.56, 0.33, 1.55, 0.72, 0.33, 0.04, 0.04).bar(1.52, 0.715, -0.36, 1.52, 0.715, 0.36, 0.022, 0.022, 6);

		// It floats when it is pushed; here it stands on four legs that fold out between the two lifters under it.
		for (int i = 0; i < 4; i++) {
			double x = i % 2 == 0 ? -0.86 : 0.86;
			double z = i < 2 ? -0.32 : 0.32;
			k.mat(CommonTiles.STEEL).box(x - 0.03, 0.04, z - 0.03, x + 0.03, 0.42, z + 0.03, Kit.SIDES).mat(TechTiles.GRAPHITE).box(x - 0.07, 0, z - 0.07, x + 0.07, 0.04, z + 0.07);
		}

		for (int s = -1; s <= 1; s += 2) {
			k.mat(TechTiles.CASING, 0xFFD8D4C8).latheAt(s * 0.42, 0.18, 0, 12, 0, 0.02, 0.2, 0.02, 0.27, 0.07, 0.27, 0.16, 0.2, 0.22, 0.12, 0.23);
			k.mat(TechTiles.GRAPHITE).latheAt(s * 0.42, 0.17, 0, 12, 0.13, 0.035, 0.13, 0.0, 0.19, 0.0, 0.19, 0.035);
		}

		k.mat(TechTiles.KEYS).onSouth(0.62, 0.56, 0.86, 0.8, 0.402, 0.05, 0.06, 0.95, 0.94);
		Tech.dot(k, Tech.AMBER, Tech.SLOW, 0.52, 0.76, 0.402, 0.018);
		Tech.write(k, "CURIOS", Tech.CHALK, -0.64, 0.59, 0.402, 0.13);

		// Steps behind with things.
		k.mat(CommonTiles.BOARD_BROWN, wood).box(-0.95, 0.9, -0.45, 0.95, 1.12, -0.18).box(-0.9, 1.12, -0.45, 0.9, 1.34, -0.33);
		k.at(-0.72, 1.12, -0.25, 20);
		CommonLamps.lantern(k, 5, 0.07, 0.2, true, 0xFFE8C890);
		k.end().at(0.75, 1.12, -0.25);
		CommonLamps.lantern(k, 5, 0.06, 0.17, false, 0xFFFFFFFF);
		k.end();
		HomeThings.doll(k.at(-0.35, 1.12, -0.27, 10), k.v);
		k.end();
		HomeThings.toyBoat(k.at(0.1, 1.12, -0.25, 15), 0.8, k.v);
		k.end();
		HomeModels.book(k, 0.48, 1.12, -0.25, 0.22, 0.05, 0.16, 12, HomeModels.cloth(k, 5));
		HomeModels.book(k, 0.48, 1.17, -0.25, 0.2, 0.04, 0.15, -10, HomeModels.cloth(k, 6));
		CommonWild.snail(k.at(0.48, 1.27, -0.25, 40), 0.2, 0xFFF4E0C8);
		k.end();
		// On the front.
		CommonWild.shell(k.other(k.v), -0.8, 0.905, 0.05, 0.15);
		CommonWild.shell(k.other(k.v + 1), -0.62, 0.905, 0.25, 0.13);
		CommonWild.shell(k.other(k.v + 2), -0.85, 0.905, 0.33, 0.12);
		CommonWild.smallSkull(k.at(-0.32, 0.9, 0.12, 15), 0.62);
		k.end();
		k.mat(CommonTiles.STEEL, 0xFFE8C070).at(0.05, 0.9, 0.15, -15, 0, 0).hoop(0, 0.13, 0, 0.1, 0.008, 10, 3, 2).hoop(0, 0.13, 0, 0.09, 0.007, 10, 3, 1).lathe(9, 0.06, 0, 0.05, 0.015, 0.01, 0.025, 0.01, 0.04).mat(CommonTiles.PAINT, 0xFF68A8A0).ball(0, 0.13, 0, 0.055, 9, 6).end();
		k.mat(CommonTiles.WOOD_BROWN).at(0.38, 0.9, 0.18, 10).box(-0.16, 0, -0.12, 0.16, 0.05, 0.12).mat(CommonTiles.CANVAS, Kit.PLUM).onTop(-0.15, -0.11, 0.15, 0.11, 0.0515, 0, 0, 0.4, 0.3);

		for (int i = 0; i < 6; i++) {
			k.mat(CommonTiles.STEEL, i % 2 == 0 ? 0xFFF0D080 : 0xFFE0E8F0).hoop(-0.1 + (i % 3) * 0.1, 0.06, -0.05 + (i / 3) * 0.1, 0.025, 0.007, 6, 3, 1);
		}

		k.end();
		HomeModels.jar(k, 0.7, 0.9, 0.1, 0.07, 0.2, 3);
		HomeModels.jar(k, 0.86, 0.9, 0.25, 0.06, 0.17, k.v);
		price(k, 0.62, 0.9, 0.38, 6);
		price(k, -0.45, 0.9, 0.42, 11);
		// The lute, masks and a mirror hang from the umbrella's ribs and pole.
		k.mat(CommonTiles.BOARD_BROWN, wood).bar(0, 0.9, -0.42, 0, 2.55, -0.42, 0.03, 0.025, 7);
		int n = 10;
		k.both(true);

		for (int i = 0; i < n; i++) {
			int g = i;
			k.mat(CommonTiles.CANVAS, i % 5 == 0 ? c[0] : c[1]).surface(2, 4, (a, b) -> {
				double t = -Math.PI * 2 * (g + a) / n;
				double r = 1.42 * Math.min(1, b / 0.75) * (1 - 0.035 * Math.sin(Math.PI * a));
				double y = b > 0.9 ? 1.98 - 0.07 * Math.sin(Math.PI * a) : 2.62 - 0.46 * Math.pow(b / 0.75, 1.6);
				return Kit.p(Math.cos(t) * r, y, -0.15 + Math.sin(t) * r * 0.78);
			});
		}

		k.both(false).mat(CommonTiles.STEEL, 0xFFE8C070).ball(0, 2.66, -0.15, 0.04, 7, 5).mat(CommonTiles.BOARD_BROWN, wood).bar(0, 2.5, -0.42, 0, 2.62, -0.15, 0.025, 0.02, 6);

		for (int i = 0; i < 5; i++) {
			double a = Math.toRadians(18 + i * 36);
			double x = Math.cos(a) * 1.2;
			double z = -0.15 + Math.sin(a) * 0.93;
			k.mat(CommonTiles.ROPE).bar(x, 2.26, z, x, 1.9, z, 0.004, 0.004, 3);

			switch ((i + k.v) % 5) {
				case 0 -> {
					k.mat(CommonTiles.ROPE).bar(x, 1.95, z, x, 1.66, z, 0.004, 0.004, 3).mat(CommonTiles.SHELL, 0xFFF0E0D0);

					for (int j = 0; j < 4; j++) {
						k.ball(x, 1.93 - j * 0.09, z, 0.03, 0.025, 0.03, 6, 4, -90, 90);
					}
				}
				case 1 -> k.mat(CommonTiles.STEEL, 0xFFE8C070).both(true).latheAt(x, 1.82, z, 9, 0.085, 0, 0.07, 0.03, 0.055, 0.1, 0, 0.14).both(false).ball(x, 1.81, z, 0.02, 5, 4).bar(x, 1.95, z, x, 1.81, z, 0.005, 0.005, 3);
				case 2 -> k.at(x, 1.97, z, 0, 0, 180).cross(CommonTiles.TUFT, 0xFFF0E8D8, 0, 0, 0, 0.16, 0.3, 2, 30).end();
				case 3 -> k.glass(CommonTiles.PAINT, 0x88D8C8, 150).ball(x, 1.86, z, 0.09, 9, 6).mat(CommonTiles.ROPE).hoop(x, 1.86, z, 0.092, 0.006, 9, 3, 0).hoop(x, 1.86, z, 0.092, 0.006, 9, 3, 2);
				default -> {
					// A carved mask.
					k.at(x, 1.82, z, 90 - Math.toDegrees(a)).mat(CommonTiles.WOOD_PAINTED, Kit.OCHRE).both(true).surface(6, 5, (u, v) -> Kit.p((u - 0.5) * 0.24 * Math.sin(Math.PI * (0.15 + 0.7 * v)), 0.13 - 0.28 * v, 0.06 * Math.sin(Math.PI * u))).both(false).mat(CommonTiles.PAINT, 0xFF202024).onSouth(-0.065, 0.01,
							-0.02, 0.04, 0.062, 0, 0, 0.1, 0.1).onSouth(0.02, 0.01, 0.065, 0.04, 0.062, 0, 0, 0.1, 0.1).mat(CommonTiles.PAINT, Kit.RED).onSouth(-0.03, -0.075, 0.03, -0.05, 0.065, 0, 0, 0.1, 0.1).end();
				}
			}
		}

		k.at(0.95, 0.05, 0.62, -12, -16, 0);
		HomeThings.lute(k, k.v + 1);
		k.end();
		k.mat(HomeTiles.RUG_A).both(true).surface(3, 4, (a, b) -> Kit.p(-0.35 + 0.55 * a, b < 0.25 ? 0.906 : 0.906 - (b - 0.25) * 0.55, b < 0.25 ? 0.42 + 0.35 * b : 0.512 + 0.01 * Math.sin(a * 9)), null, 0, 0, 1, 1).both(false);
	}
}
