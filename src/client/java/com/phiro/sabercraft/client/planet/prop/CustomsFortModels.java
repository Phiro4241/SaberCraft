package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.ImperialTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: the shapes of {@link com.phiro.sabercraft.planet.prop.CustomsFortProps}: the yard's machines, lamps, signs, guns; what stands in the rooms is in {@link FortRooms}. */
final class CustomsFortModels {
	/** The Empire's cold light, its red one, the couplings' charge. */
	static final int COLD = 0xFFDCEBFF;
	static final int RED = 0xFFFF4A38;
	static final int CHARGE = 0xFF86D8FF;
	static final int STEEL = 0xFFB4BAC2;
	static final int YELLOW = 0xFFD9A93E;
	private static final int SOOT = 0xFFFFFFFF;

	private CustomsFortModels() {
	}

	static void init() {
		PropModels.add("fort_magnet", Kit.of(k -> magnet(k, 5.4)));
		PropModels.add("fort_magnet_cable", Kit.of(CustomsFortModels::magnetCable));
		PropModels.add("fort_magnet_fallen", Kit.of(CustomsFortModels::magnetFallen));
		PropModels.add("fort_coupling", Kit.of(k -> coupling(k, true)));
		PropModels.add("fort_coupling_off", Kit.of(k -> coupling(k, false)));
		PropModels.add("fort_coupling_burst", Kit.of(CustomsFortModels::couplingBurst));
		PropModels.add("fort_barricade", Kit.of(CustomsFortModels::barricade));
		PropModels.add("fort_barricade_broken", Kit.of(CustomsFortModels::barricadeBroken));
		PropModels.add("fort_floor_cable", Kit.of(CustomsFortModels::floorCable));
		PropModels.add("fort_lift", Kit.of(CustomsFortModels::lift));
		PropModels.add("fort_lever", Kit.of(CustomsFortModels::lever));
		PropModels.add("fort_banner", Kit.of(CustomsFortModels::banner));
		PropModels.add("fort_wheel", Kit.of(CustomsFortModels::wheel));
		PropModels.add("fort_arms", Kit.of(CustomsFortModels::arms));
		PropModels.add("fort_spot", Kit.of(k -> spot(k, true)));
		PropModels.add("fort_spot_off", Kit.of(k -> spot(k, false)));
		PropModels.add("fort_tube", Kit.of(k -> tube(k, true)));
		PropModels.add("fort_tube_off", Kit.of(k -> tube(k, false)));
		PropModels.add("fort_alarm", Kit.of(k -> alarm(k, true)));
		PropModels.add("fort_alarm_off", Kit.of(k -> alarm(k, false)));
		PropModels.add("fort_searchlight", Kit.of(k -> searchlight(k, true)));
		PropModels.add("fort_searchlight_off", Kit.of(k -> searchlight(k, false)));
		PropModels.add("fort_sentry", Kit.of(CustomsFortModels::sentry));
		PropModels.add("fort_boom", Kit.of(k -> boom(k, false)));
		PropModels.add("fort_boom_up", Kit.of(k -> boom(k, true)));
		PropModels.add("fort_turret", Kit.of(CustomsFortModels::turret));
		PropModels.add("fort_cannon", Kit.of(CustomsFortModels::cannon));
		PropModels.add("fort_net", Kit.of(CustomsFortModels::net));
		PropModels.add("fort_scorch", Kit.of(CustomsFortModels::scorch));
		PropModels.add("fort_soot", Kit.of(CustomsFortModels::soot));
		PropModels.add("fort_beam", Kit.of(CustomsFortModels::beam));
		FortRooms.init();
	}

	// --- The yard ------------------------------------------------------------------------------------

	/** The disc: an iron pot full of windings, chains from three ears to the hook block. */
	private static void disc(Kit k) {
		k.mat(ImperialTiles.ARMOUR_DARK).lathe(20, 1.5, 0, 1.62, 0.06, 1.62, 0.5, 1.5, 0.62, 0.7, 0.8, 0.55, 0.95, 0, 0.95);
		k.mat(CommonTiles.HAZARD).scale(0.6).lathe(20, 1.63, 0.2, 1.63, 0.38);
		k.mat(ImperialTiles.MAGNET_FACE).disc(0, 0.0, 0, 1.5, 20, false);
		k.mat(ImperialTiles.WINDING).lathe(14, 0.62, 0.8, 0.66, 0.84, 0.66, 1.12, 0.6, 1.16, 0, 1.16);

		for (int i = 0; i < 3; i++) {
			double a = Math.PI * 2 * i / 3 + 0.4;
			double x = Math.cos(a);
			double z = Math.sin(a);
			k.mat(ImperialTiles.ARMOUR_DARK).box(x * 1.15 - 0.1, 0.6, z * 1.15 - 0.1, x * 1.15 + 0.1, 0.92, z * 1.15 + 0.1);
			k.mat(CommonTiles.IRON).bar(x * 1.15, 0.85, z * 1.15, x * 0.16, 2.3, z * 0.16, 0.035, 0.035, 5);
		}

		k.mat(CommonTiles.CABLES).soft(0.05, 5, 0.6, 1.0, 0.1, 0.95, 1.3, 0.4, 0.5, 1.9, 0.5, 0.16, 2.4, 0.2);
	}

	private static void magnet(Kit k, double up) {
		disc(k);
		k.mat(ImperialTiles.ARMOUR, YELLOW).bev(-0.3, 2.2, -0.24, 0.3, 2.85, 0.24, 0.06, Kit.ALL);
		k.mat(CommonTiles.HAZARD).onSouth(-0.24, 2.36, 0.24, 2.6, 0.245, 0, 0, 1, 0.5).onNorth(-0.24, 2.36, 0.24, 2.6, -0.245, 0, 0, 1, 0.5);
		k.mat(CommonTiles.STEEL);

		for (int i = 0; i < 4; i++) {
			double x = (i & 1) == 0 ? -0.16 : 0.16;
			double z = i < 2 ? -0.12 : 0.12;
			k.bar(x, 2.8, z, x, 2.8 + up - 2.3, z, 0.022, 0.022, 4);
		}
	}

	private static void magnetCable(Kit k) {
		k.mat(CommonTiles.STEEL);

		for (int i = 0; i < 4; i++) {
			double x = (i & 1) == 0 ? -0.16 : 0.16;
			double z = i < 2 ? -0.12 : 0.12;
			k.bar(x, 0, z, x, 7.0, z, 0.022, 0.022, 4);
		}
	}

	private static void magnetFallen(Kit k) {
		k.at(0, 0.18, 0, 20, 11, 6).mat(ImperialTiles.ARMOUR_DARK);
		disc(k);
		k.end();
		k.mat(CommonTiles.STEEL).soft(0.025, 4, 0.3, 2.2, 0.5, 0.9, 1.2, 1.2, 1.9, 0.04, 1.3, 2.6, 0.03, 0.3, 1.9, 0.05, -0.9);
		k.soft(0.025, 4, 0.2, 2.2, 0.4, -0.5, 1.4, 1.3, -1.6, 0.04, 1.8, -2.2, 0.03, 0.8);
		k.mat(ImperialTiles.SCORCH, SOOT).onTop(-2.6, -2.4, 2.6, 2.6, 0.012, 0, 0, 1, 1);
	}

	/** A column of windings round a glass core that glows with what is in it. */
	private static void coupling(Kit k, boolean on) {
		k.mat(ImperialTiles.ARMOUR_DARK).lathe(12, 0.78, 0, 0.78, 0.14, 0.62, 0.24, 0.62, 0.36, 0.44, 0.42);
		k.mat(CommonTiles.HAZARD).scale(0.5).lathe(12, 0.785, 0.02, 0.785, 0.13);
		k.mat(ImperialTiles.WINDING).lathe(12, 0.44, 0.42, 0.5, 0.46, 0.5, 0.96, 0.44, 1.0, 0.32, 1.0);
		k.lathe(12, 0.32, 1.5, 0.44, 1.5, 0.5, 1.54, 0.5, 1.9, 0.44, 1.94);

		if (on) {
			k.mat(ImperialTiles.CHARGE_GLOW, 0xFF3C8CC8).bright().lathe(10, 0.34, 0.98, 0.34, 1.52).lit();
			k.holo(ImperialTiles.CHARGE_GLOW, CHARGE, 255).lathe(10, 0.36, 0.98, 0.36, 1.52).lit();
			k.holo(CommonTiles.GLOW_SPOT, CHARGE, 120).both(true);
			k.onSouth(-0.9, 0.35, 0.9, 2.15, 0, 0, 0, 1, 1).onEast(-0.9, 0.35, 0.9, 2.15, 0, 0, 0, 1, 1).both(false).lit();
		} else {
			k.mat(CommonTiles.LAMP_DEAD, 0xFF6E7C84).lathe(10, 0.34, 0.98, 0.34, 1.52);
		}

		// Its cage and its horns.
		k.mat(ImperialTiles.ARMOUR, STEEL);

		for (int i = 0; i < 4; i++) {
			double a = Math.PI / 2 * i + Math.PI / 4;
			double x = Math.cos(a) * 0.58;
			double z = Math.sin(a) * 0.58;
			k.box(x - 0.05, 0.3, z - 0.05, x + 0.05, 2.1, z + 0.05);
		}

		k.mat(ImperialTiles.ARMOUR_DARK).lathe(12, 0.44, 1.94, 0.68, 2.0, 0.68, 2.14, 0.4, 2.26, 0.12, 2.3);
		k.mat(CommonTiles.PAINT, 0xFFB08040).lathe(8, 0.1, 2.28, 0.1, 2.46, 0.2, 2.5, 0.2, 2.56, 0.1, 2.62, 0, 2.64);
		k.mat(CommonTiles.PAINT, on ? RED : 0xFF5A2A26);

		if (on) {
			k.bright();
		}

		k.box(-0.05, 0.27, 0.6, 0.05, 0.33, 0.66).lit();
		k.mat(CommonTiles.CABLES).soft(0.08, 6, 0.5, 0.2, -0.3, 0.95, 0.09, -0.5, 1.5, 0.07, -0.55);
	}

	private static void couplingBurst(Kit k) {
		k.mat(ImperialTiles.ARMOUR_DARK).lathe(12, 0.78, 0, 0.78, 0.14, 0.62, 0.24, 0.62, 0.36, 0.44, 0.42, 0.2, 0.36);
		k.mat(ImperialTiles.WINDING, 0xFF8A7464).lathe(12, 0.44, 0.42, 0.54, 0.46, 0.5, 0.74, 0.3, 0.7, 0.08, 0.72);
		k.mat(ImperialTiles.ARMOUR, 0xFF70747A);
		k.beam(0.41, 0.3, 0.41, 0.85, 1.15, 0.7, 0.1, 0.1).beam(-0.41, 0.3, 0.41, -0.5, 1.5, 0.75, 0.1, 0.1).beam(-0.41, 0.3, -0.41, -0.95, 0.9, -0.6, 0.1, 0.1).beam(0.41, 0.3, -0.41, 0.38, 0.8, -0.44, 0.1, 0.1);
		k.at(1.15, 0.3, 0.65, 30, 80, 20).mat(ImperialTiles.ARMOUR_DARK).lathe(12, 0.44, 0, 0.68, 0.06, 0.68, 0.2, 0.4, 0.32, 0.12, 0.36).end();
		k.mat(CommonTiles.LAMP_DEAD, 0xFF9CB4BC);

		for (int i = 0; i < 7; i++) {
			double x = k.r(i, -1.3, 1.3);
			double z = k.r(i + 10, -1.2, 1.2);
			k.at(x, 0.02, z, k.r(i + 20) * 360, k.r(i + 30, -20, 20), 0).box(-0.08, 0, -0.05, 0.08, 0.02, 0.05).end();
		}

		k.mat(ImperialTiles.SCORCH, SOOT).onTop(-1.7, -1.7, 1.7, 1.7, 0.01, 0, 0, 1, 1);
		k.mat(CommonTiles.EMBER).bright().box(-0.12, 0.72, -0.1, 0.1, 0.76, 0.12).lit();
	}

	/** Armour plates on feet, the upper edge bent back, a slit to look through. */
	private static void barricade(Kit k) {
		int kind = k.kind(3);

		for (int i = -1; i <= 1; i++) {
			double x = i * 0.73;
			k.at(x, 0.08, 0.03 * (i & 1), 0, -6, 0);
			k.mat(ImperialTiles.ARMOUR, Kit.shade(STEEL, 0.92 + 0.06 * i)).bev(-0.355, 0, -0.05, 0.355, 0.98, 0.05, 0.025, Kit.ALL);
			k.at(0, 0.98, 0, 0, -28, 0).bev(-0.355, -0.03, -0.05, 0.355, 0.26, 0.05, 0.025, Kit.ALL).end();
			k.mat(CommonTiles.HAZARD).scale(0.8).onSouth(-0.33, 0.04, 0.33, 0.2, 0.052, 0, 0, 1, 0.25).onNorth(-0.33, 0.04, 0.33, 0.2, -0.052, 0, 0, 1, 0.25);

			if (kind == 2 && i == 0) {
				k.mat(ImperialTiles.WHEEL, 0xFF3E434C).onSouth(-0.26, 0.28, 0.26, 0.8, 0.053, 0, 0, 1, 1);
			} else if (i == 1) {
				k.mat(ImperialTiles.SCORCH, SOOT).onSouth(-0.32, 0.25, 0.3, 0.87, 0.054, 0, 0, 1, 1);
			}

			k.end();
		}

		k.mat(ImperialTiles.ARMOUR_DARK);

		for (int s = -1; s <= 1; s += 2) {
			k.box(s * 0.75 - 0.06, 0, -0.42, s * 0.75 + 0.06, 0.09, 0.42);
			k.beam(s * 0.75, 0.08, -0.4, s * 0.75, 0.62, -0.1, 0.07, 0.07);
		}

		if (kind == 1) {
			k.mat(CommonTiles.BURLAP, 0xFFB8AE94);
			k.at(-0.42, 0, 0.42, 4).bev(-0.34, 0, -0.2, 0.34, 0.21, 0.2, 0.08, Kit.ALL).end();
			k.at(0.32, 0, 0.44, -6).bev(-0.34, 0, -0.2, 0.34, 0.2, 0.2, 0.08, Kit.ALL).end();
			k.at(-0.06, 0.18, 0.41, 9, 3, 0).bev(-0.34, 0, -0.19, 0.34, 0.2, 0.19, 0.08, Kit.ALL).end();
		}
	}

	private static void barricadeBroken(Kit k) {
		k.mat(ImperialTiles.ARMOUR, 0xFF888D94).at(-0.5, 0.05, 0.1, 18, -78, 4).bev(-0.355, 0, -0.05, 0.355, 0.98, 0.05, 0.025, Kit.ALL).end();
		k.at(0.45, 0.12, -0.35, -30, 70, 10).bev(-0.355, 0, -0.05, 0.355, 0.8, 0.05, 0.025, Kit.ALL).end();
		k.at(0.2, 0.0, 0.5, 60, -84, 0).bev(-0.3, 0, -0.05, 0.3, 0.6, 0.05, 0.025, Kit.ALL).end();
		k.mat(ImperialTiles.ARMOUR_DARK).box(0.69, 0, -0.42, 0.81, 0.09, 0.42).beam(-0.75, 0.05, -0.4, -0.4, 0.35, -0.5, 0.07, 0.07);
		k.mat(ImperialTiles.SCORCH, SOOT).onTop(-1.4, -1.2, 1.4, 1.2, 0.01, 0, 0, 1, 1);
	}

	private static void floorCable(Kit k) {
		k.mat(ImperialTiles.ARMOUR_DARK);
		k.quad(Kit.p(-2, 0.07, -0.1), Kit.p(-2, 0.07, 0.1), Kit.p(2, 0.07, 0.1), Kit.p(2, 0.07, -0.1), 0, 0, 1, 0.1);
		k.mat(CommonTiles.HAZARD).scale(1);

		for (int i = 0; i < 4; i++) {
			double x = -2 + i;
			k.quad(Kit.p(x, 0.07, 0.1), Kit.p(x, 0.005, 0.24), Kit.p(x + 1, 0.005, 0.24), Kit.p(x + 1, 0.07, 0.1), 0, 0, 1, 0.25);
			k.quad(Kit.p(x + 1, 0.07, -0.1), Kit.p(x + 1, 0.005, -0.24), Kit.p(x, 0.005, -0.24), Kit.p(x, 0.07, -0.1), 0, 0, 1, 0.25);
		}
	}

	/** The crane's cargo crate: a steel tray with three high sides, one steps in from +z; four slings to a hook 4 up. */
	private static void lift(Kit k) {
		k.mat(ImperialTiles.ARMOUR_DARK).box(-1.2, 0, -1.2, 1.2, 0.16, 1.2);
		k.mat(CommonTiles.HAZARD).scale(0.8).box(-1.21, 0.02, -1.21, 1.21, 0.15, 1.21, Kit.SIDES);
		k.mat(ImperialTiles.ARMOUR, 0xFF9AA0A8).bev(-1.2, 0.16, -1.2, 1.2, 1.3, -1.1, 0.03, Kit.ALL).bev(-1.2, 0.16, -1.1, -1.1, 1.3, 1.2, 0.03, Kit.ALL).bev(1.1, 0.16, -1.1, 1.2, 1.3, 1.2, 0.03, Kit.ALL);
		k.mat(ImperialTiles.ARMOUR_DARK);

		for (int i = 0; i < 4; i++) {
			double x = (i & 1) == 0 ? -1.15 : 1.15;
			double z = i < 2 ? -1.15 : 1.15;
			k.box(x - 0.07, 0.16, z - 0.07, x + 0.07, 1.42, z + 0.07);
		}

		for (int i = 0; i < 3; i++) {
			double x = -0.6 + i * 0.6;
			k.box(x - 0.03, 0.2, -1.24, x + 0.03, 1.28, -1.2).box(-1.24, 0.2, x - 0.03, -1.2, 1.28, x + 0.03).box(1.2, 0.2, x - 0.03, 1.24, 1.28, x + 0.03);
		}

		k.mat(ImperialTiles.WHEEL, 0xFF343A44).onNorth(-0.4, 0.3, 0.4, 1.1, -1.206, 0, 0, 1, 1);
		k.mat(CommonTiles.STEEL);

		for (int i = 0; i < 4; i++) {
			double x = (i & 1) == 0 ? -1.15 : 1.15;
			double z = i < 2 ? -1.15 : 1.15;
			k.bar(x, 1.4, z, x * 0.05, 3.7, z * 0.05, 0.02, 0.02, 4);
		}

		k.mat(CommonTiles.PAINT, YELLOW).bev(-0.2, 3.7, -0.16, 0.2, 4.2, 0.16, 0.05, Kit.ALL);
		k.mat(CommonTiles.TUFT, 0xFFD8C890).heap(-0.5, 0.16, -0.6, 0.6, 0.12, 0.4, 2, 0.7);
		k.mat(CommonTiles.CANVAS_WORN, 0xFF7A8070).bev(0.3, 0.16, -1.05, 1.05, 0.62, -0.45, 0.08, Kit.ALL);
	}

	/** A box on a post with three levers and a red knob. */
	private static void lever(Kit k) {
		k.mat(ImperialTiles.ARMOUR_DARK).box(-0.1, 0, -0.1, 0.1, 0.7, 0.1).box(-0.25, 0, -0.22, 0.25, 0.05, 0.22);
		k.mat(ImperialTiles.ARMOUR, YELLOW).at(0, 0.7, 0, 0, -24, 0).bev(-0.36, 0, -0.2, 0.36, 0.2, 0.22, 0.04, Kit.ALL);
		k.mat(CommonTiles.SWITCHES).onTop(-0.3, -0.16, 0.02, 0.18, 0.204, 0, 0, 1, 1);
		k.mat(CommonTiles.STEEL);

		for (int i = 0; i < 3; i++) {
			double lean = i == 1 ? -0.1 : 0.08;
			k.mat(CommonTiles.STEEL).bar(0.08 + i * 0.1, 0.2, 0, 0.08 + i * 0.1, 0.42, lean, 0.014, 0.014, 5);
			k.mat(CommonTiles.PAINT, i == 1 ? 0xFFC23A2E : 0xFF2C2E32).ball(0.08 + i * 0.1, 0.44, lean, 0.035, 6, 4);
		}

		k.end();
		k.mat(CommonTiles.CABLES).soft(0.04, 5, 0.0, 0.5, -0.1, 0.05, 0.2, -0.3, 0.1, 0.03, -0.6);
	}

	// --- Signs and lamps -----------------------------------------------------------------------------

	/** Hangs 4.4 down from its origin. */
	private static void banner(Kit k) {
		k.mat(CommonTiles.IRON).bar(-0.75, 0.0, -0.36, 0.75, 0.0, -0.36, 0.035, 0.035, 6).box(-0.6, -0.04, -0.5, -0.54, 0.04, -0.34).box(0.54, -0.04, -0.5, 0.6, 0.04, -0.34);
		k.mat(ImperialTiles.BANNER_CLOTH).both(true);

		for (int i = 0; i < 3; i++) {
			int row = i;
			k.surface(4, 4, (a, b) -> {
				double t = (row + b) / 3.0;
				return Kit.p(-0.62 + 1.24 * a, -t * 4.2 - (row == 2 && b > 0.99 ? (Math.abs(a - 0.5) < 0.2 ? 0.25 : 0.0) : 0.0), -0.37 + Math.sin(a * 7 + t * 5 + k.v) * 0.035 * t + 0.05 * t);
			}, null, 0, 0, 1, 1);
		}

		k.mat(ImperialTiles.WHEEL, 0xFFD8D6CE);
		k.surface(3, 3, (a, b) -> Kit.p(-0.5 + 1.0 * a, -0.85 - b * 1.0, -0.315 + 0.02 * b), null, 0, 0, 1, 1).both(false);
	}

	private static void wheel(Kit k) {
		k.at(0, 0, -0.5).size(1.65).at(0, 0, 0.5);
		k.mat(ImperialTiles.ARMOUR_DARK).at(0, 0, -0.5, 0, 90, 0).lathe(20, 1.12, 0, 1.12, 0.06, 1.04, 0.1, 0, 0.1).end();
		k.mat(ImperialTiles.WHEEL, 0xFFC9CED6).onSouth(-0.92, -0.92, 0.92, 0.92, -0.395, 0, 0, 1, 1);
		k.mat(CommonTiles.RUST).bolts(-0.95, 0.4, -0.4, -0.95, -0.4, -0.4, 2, 0.07).bolts(0.95, 0.4, -0.4, 0.95, -0.4, -0.4, 2, 0.07);
		k.end().end();
	}

	/** The old customs' stone; on half of them the Empire screwed a plate over it. */
	private static void arms(Kit k) {
		k.mat(CommonTiles.ROCK, 0xFFE0D2B4).at(0, 0, -0.5, 0, 90, 0).lathe(16, 1.3, 0, 1.3, 0.16, 1.16, 0.24, 1.02, 0.18, 0, 0.18).end();
		k.at(0, 0, -0.315, 0, 90, 0).mat(ImperialTiles.ARMS).disc(0, 0, 0, 1.05, 20, true).end();

		if (k.kind(2) == 0) {
			k.at(0.35, -0.05, -0.27, 0, 0, -9).mat(ImperialTiles.ARMOUR, 0xFF9DA3AC).bev(-0.95, -0.55, -0.03, 0.95, 0.5, 0.03, 0.02, Kit.ALL);
			k.mat(ImperialTiles.WHEEL, 0xFF3A3F48).onSouth(-0.4, -0.42, 0.4, 0.38, 0.034, 0, 0, 1, 1);
			k.mat(CommonTiles.RUST).bolts(-0.85, 0.4, 0.04, 0.85, 0.4, 0.04, 4, 0.06).bolts(-0.85, -0.45, 0.04, 0.85, -0.45, 0.04, 4, 0.06).end();
		}
	}

	/** A floodlight on a wall arm, looking down. */
	private static void spot(Kit k, boolean on) {
		k.mat(ImperialTiles.ARMOUR_DARK).box(-0.12, 0.2, -0.5, 0.12, 0.5, -0.44).beam(0, 0.4, -0.46, 0, 0.55, 0.02, 0.07, 0.07);
		k.at(0, 0.46, 0.1, 0, 38, 0);
		k.mat(ImperialTiles.ARMOUR, 0xFF8A9098).bev(-0.3, -0.18, -0.16, 0.3, 0.18, 0.1, 0.05, Kit.ALL);
		k.mat(CommonTiles.LOUVRE, 0xFF5C6066).onNorth(-0.24, -0.13, 0.24, 0.13, -0.165, 0, 0, 1, 1);
		k.mat(on ? HarbourTiles.LENS_LIGHT : CommonTiles.LAMP_DEAD, on ? COLD : 0xFF8C98A2);

		if (on) {
			k.bright();
		}

		k.onSouth(-0.25, -0.13, 0.25, 0.13, 0.105, 0, 0, 1, 1).lit();

		if (on) {
			k.holo(CommonTiles.GLOW_SPOT, COLD, 110).onSouth(-0.6, -0.5, 0.6, 0.5, 0.13, 0, 0, 1, 1).lit();
		}

		k.end();
	}

	/** A light tube in a steel tray, 1.6 wide. */
	private static void tube(Kit k, boolean on) {
		k.mat(ImperialTiles.ARMOUR_DARK).box(-0.8, 0.34, -0.5, 0.8, 0.52, -0.42).box(-0.8, 0.34, -0.42, -0.74, 0.52, -0.34).box(0.74, 0.34, -0.42, 0.8, 0.52, -0.34);
		k.mat(on ? HarbourTiles.LENS_LIGHT : CommonTiles.LAMP_DEAD, on ? COLD : 0xFF8C98A2);

		if (on) {
			k.bright();
		}

		k.bar(-0.74, 0.43, -0.37, 0.74, 0.43, -0.37, 0.045, 0.045, 6).lit();

		if (on) {
			k.holo(CommonTiles.GLOW_SPOT, COLD, 90).onSouth(-1.1, 0.1, 1.1, 0.76, -0.31, 0, 0, 1, 1).lit();
		}
	}

	private static void alarm(Kit k, boolean on) {
		if (!k.reaches(0, 0.3, -0.45, 0, 0, -1, 0.2) && k.reaches(0, 0.3, 0, 0, 1, 0, 2.0)) {
			// (Away from the walls it hangs from the ceiling, its back up.)
			k.at(0, 0.3 + k.reach(0, 0.3, 0, 0, 1, 0, 2.0) - 0.5, -0.3, 0, 90, 0);
			alarmBox(k, on);
			k.end();
		} else {
			alarmBox(k, on);
		}
	}

	private static void alarmBox(Kit k, boolean on) {
		k.mat(ImperialTiles.ARMOUR_DARK).box(-0.2, 0.05, -0.5, 0.2, 0.55, -0.4, Kit.ALL);
		k.at(0, 0.3, -0.4, 0, 90, 0).mat(on ? HarbourTiles.LENS_LIGHT : CommonTiles.LAMP_DEAD, on ? RED : 0xFF7A3A36);

		if (on) {
			k.bright();
		}

		k.lathe(8, 0.15, 0, 0.15, 0.12, 0.08, 0.22, 0, 0.23).lit().end();
		k.mat(CommonTiles.IRON).hoop(0, 0.3, -0.24, 0.19, 0.018, 8, 4, 2).box(-0.02, 0.1, -0.4, 0.02, 0.5, -0.16, Kit.SOUTH);

		if (on) {
			k.holo(CommonTiles.GLOW_SPOT, RED, 170).onSouth(-0.8, -0.5, 0.8, 1.1, -0.1, 0, 0, 1, 1).lit();
		}
	}

	private static void searchlight(Kit k, boolean on) {
		k.mat(ImperialTiles.ARMOUR_DARK).lathe(10, 0.45, 0, 0.45, 0.12, 0.2, 0.22, 0.16, 0.8, 0.26, 0.86, 0, 0.86);
		k.mat(ImperialTiles.ARMOUR, 0xFF8A9098).box(-0.62, 0.86, -0.1, 0.62, 0.96, 0.1).box(-0.62, 0.86, -0.1, -0.54, 1.5, 0.1).box(0.54, 0.86, -0.1, 0.62, 1.5, 0.1);
		k.at(0, 1.42, 0, 0, 14, 0);
		k.at(0, 0, 0, 0, 90, 0).mat(ImperialTiles.ARMOUR, 0xFF767C86).lathe(14, 0, -0.42, 0.3, -0.4, 0.5, -0.2, 0.52, 0.36, 0.46, 0.36, 0.44, 0.24).end();
		k.mat(on ? HarbourTiles.LENS_LIGHT : CommonTiles.LAMP_DEAD, on ? 0xFFFFFFFF : 0xFF8C98A2);
		k.at(0, 0, 0.26, 0, 90, 0);

		if (on) {
			k.bright();
		}

		k.disc(0, 0, 0, 0.45, 14, true).lit().end();

		if (on) {
			// The beam: three thin fans that fade out.
			k.holo(InteriorAtlas.STORY_BEAM, COLD, 60).both(true);

			for (int i = 0; i < 3; i++) {
				double a = Math.PI * i / 3;
				double x = Math.cos(a);
				double y = Math.sin(a);
				k.quad(Kit.p(-x * 0.42, -y * 0.42, 0.3), Kit.p(-x * 1.25, -y * 1.25, 7.0), Kit.p(x * 1.25, y * 1.25, 7.0), Kit.p(x * 0.42, y * 0.42, 0.3), 0, 0, 1, 1);
			}

			k.both(false).lit();
		}

		k.end();
	}

	// --- The gate and the walls ----------------------------------------------------------------------

	/** The guard's hut: open to +z, a heater, a stool, a calendar. */
	private static void sentry(Kit k) {
		k.mat(ImperialTiles.ARMOUR, 0xFFA8AEB6).box(-0.75, 0, -0.75, 0.75, 2.5, -0.67).box(-0.75, 0, -0.67, -0.67, 1.1, 0.7).box(0.67, 0, -0.67, 0.75, 1.1, 0.7);
		k.box(-0.75, 1.1, -0.67, -0.67, 2.5, -0.5).box(0.67, 1.1, -0.67, 0.75, 2.5, -0.5).box(-0.75, 1.1, 0.52, -0.67, 2.5, 0.7).box(0.67, 1.1, 0.52, 0.75, 2.5, 0.7).box(-0.75, 2.0, -0.5, -0.67, 2.5, 0.52).box(0.67, 2.0, -0.5, 0.75, 2.5, 0.52);
		k.mat(CommonTiles.HAZARD).box(-0.76, 0.3, -0.76, 0.76, 0.5, 0.705, Kit.EAST | Kit.WEST | Kit.NORTH);
		k.mat(ImperialTiles.ARMOUR_DARK).bev(-0.95, 2.5, -0.95, 0.95, 2.66, 0.95, 0.05, Kit.ALL).box(-0.67, 0.0, -0.67, 0.67, 0.05, 0.7);
		k.glass(InteriorAtlas.IMP_GLASS, 0xB8C8D0, 90).box(-0.72, 1.1, -0.5, -0.7, 2.0, 0.52, Kit.EAST | Kit.WEST).box(0.7, 1.1, -0.5, 0.72, 2.0, 0.52, Kit.EAST | Kit.WEST).lit();
		k.mat(CommonTiles.STEEL).box(-0.6, 0.95, -0.66, 0.6, 1.0, -0.36);
		k.mat(CommonTiles.PAINT, 0xFF8A4A3A).latheAt(0.32, 1.0, -0.5, 8, 0.05, 0, 0.055, 0.1, 0.045, 0.1, 0.04, 0.02);
		k.mat(ImperialTiles.LETTERS).quarter(3, -0.45, 1.35, -0.1, 1.8, -0.665).quarter(1, 0.12, 1.5, 0.42, 1.8, -0.665);
		k.mat(CommonTiles.IRON).at(0.38, 0.05, -0.36, 0).lathe(8, 0.2, 0, 0.2, 0.4, 0.14, 0.44, 0, 0.44).end();
		k.mat(CommonTiles.EMBER).bright().onSouth(0.28, 0.2, 0.48, 0.36, -0.155, 0, 0, 1, 1).lit();
		k.mat(HarbourTiles.LENS_LIGHT, COLD).bright().box(-0.35, 2.44, -0.2, 0.35, 2.48, 0.2, Kit.DOWN | Kit.SIDES).lit();
	}

	private static void boom(Kit k, boolean up) {
		k.mat(ImperialTiles.ARMOUR_DARK).bev(-0.24, 0, -0.24, 0.24, 1.0, 0.24, 0.04).mat(CommonTiles.HAZARD).box(-0.245, 0.2, -0.245, 0.245, 0.42, 0.245, Kit.SIDES);
		k.at(0, 1.0, 0, 0, 0, up ? 76 : 0);
		k.mat(CommonTiles.HAZARD);

		for (int i = 0; i < 5; i++) {
			k.box(0.1 + i * 0.9, -0.05, -0.05, 1.0 + i * 0.9, 0.09, 0.05);
		}

		k.mat(ImperialTiles.ARMOUR_DARK).box(-0.6, -0.12, -0.12, -0.15, 0.16, 0.12);
		k.mat(CommonTiles.PAINT, RED).bright().box(4.55, -0.04, -0.06, 4.62, 0.08, 0.06).lit();
		k.end();
	}

	/** A gun with two barrels against what comes from the sky. */
	private static void turret(Kit k) {
		k.mat(ImperialTiles.ARMOUR_DARK).lathe(16, 1.05, 0, 1.05, 0.2, 0.8, 0.34, 0.62, 0.5, 0.62, 0.7, 0, 0.7);
		k.at(0, 0.7, 0, k.r(1, -30, 30));
		k.mat(ImperialTiles.ARMOUR, 0xFF9AA0A8).bev(-0.8, 0, -0.7, -0.45, 1.15, 0.45, 0.08, Kit.ALL).bev(0.45, 0, -0.7, 0.8, 1.15, 0.45, 0.08, Kit.ALL).bev(-0.45, 0, -0.6, 0.45, 0.5, 0.3, 0.05, Kit.ALL);
		k.mat(CommonTiles.LEATHER, 0xFF3C3E44).bev(-0.26, 0.5, -0.3, 0.26, 0.6, 0.15, 0.03, Kit.ALL).at(0, 0.58, -0.32, 0, -12, 0).bev(-0.24, 0, -0.05, 0.24, 0.55, 0.05, 0.03, Kit.ALL).end();
		k.at(0, 0.85, 0.1, 0, -24, 0);

		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 0.62, 0, 0, 0, 90, 0).mat(ImperialTiles.ARMOUR_DARK).lathe(10, 0.2, -0.5, 0.2, 0.6, 0.12, 0.7, 0.09, 0.8, 0.08, 2.2, 0.13, 2.25, 0.13, 2.45, 0.06, 2.45).end();
			k.mat(ImperialTiles.WINDING).at(s * 0.62, 0, 0, 0, 90, 0).lathe(10, 0.09, 0.85, 0.14, 0.87, 0.14, 1.18, 0.09, 1.2).end();
		}

		k.mat(CommonTiles.IRON).bar(-0.62, 0, 0, 0.62, 0, 0, 0.07, 0.07, 6);
		// The sight, in a frame on two arms.
		k.bar(-0.21, 0, 0, -0.21, 0.29, 0.51, 0.018, 0.018, 4).bar(0.21, 0, 0, 0.21, 0.29, 0.51, 0.018, 0.018, 4).bar(-0.21, 0.15, 0.51, -0.21, 0.43, 0.51, 0.012, 0.012, 4).bar(0.21, 0.15, 0.51, 0.21, 0.43, 0.51, 0.012, 0.012, 4).bar(-0.21, 0.15, 0.51, 0.21, 0.15, 0.51,
				0.012, 0.012, 4);
		k.glass(InteriorAtlas.IMP_GLASS, 0x9CD0C4, 120).box(-0.2, 0.16, 0.5, 0.2, 0.42, 0.52).lit();
		k.end().end();
	}

	/** The customs' saluting gun, bronze on a ship's carriage; somebody grows salt herbs in its mouth. */
	private static void cannon(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN, 0xFFB08A6A).box(-0.42, 0.22, -0.8, -0.24, 0.62, 0.55).box(0.24, 0.22, -0.8, 0.42, 0.62, 0.55).box(-0.24, 0.26, -0.7, 0.24, 0.38, -0.5).box(-0.24, 0.26, 0.25, 0.24, 0.38, 0.45);

		for (int i = 0; i < 4; i++) {
			k.at(i % 2 == 0 ? -0.5 : 0.42, 0.19, i < 2 ? -0.6 : 0.36, 0, 0, -90).mat(CommonTiles.WOOD_END).lathe(10, 0.19, 0, 0.19, 0.1, 0, 0.1).end();
		}

		k.at(0, 0.74, -0.1, 0, 84, 0).mat(HarbourTiles.BRONZE).lathe(12, 0, -1.12, 0.09, -1.08, 0.06, -0.98, 0.26, -0.9, 0.27, -0.3, 0.23, -0.26, 0.21, 0.5, 0.17, 0.55, 0.16, 1.1, 0.23, 1.18, 0.22, 1.28, 0.12, 1.28, 0.1, 1.0).end();
		k.mat(CommonTiles.TUFT_GREEN).cross(CommonTiles.TUFT_GREEN, 0xFFFFFFFF, 0, 0.78, 1.14, 0.34, 0.3, 2, 30);
		k.mat(CommonTiles.IRON).bar(-0.45, 0.72, -0.12, 0.45, 0.72, -0.12, 0.06, 0.06, 6);
	}

	/** A cargo net down a wall, 2 wide, 4 high, from its foot up. */
	private static void net(Kit k) {
		k.mat(HarbourTiles.NET_ROPE).both(true);

		for (int i = 0; i < 8; i++) {
			int col = i % 2;
			int row = i / 2;
			k.surface(2, 2, (a, b) -> {
				double x = col - 1 + a;
				double y = row + b;
				return Kit.p(x + 0.05 * Math.sin(y * 5 + x * 3), 4 - y, -0.36 + 0.08 * Math.sin((x + 1) * 3 + y * 3.4 + k.v));
			}, null, 0, 0, 1, 1);
		}

		k.both(false);
		k.mat(CommonTiles.ROPE).bar(-1.05, 4.0, -0.4, 1.05, 4.0, -0.4, 0.04, 0.04, 5).rope(-1, 4, -0.36, -1.05, 0, -0.36, 0, 0.03).rope(1, 4, -0.36, 1.02, 0, -0.36, 0, 0.03);
	}

	// --- After the fight -----------------------------------------------------------------------------

	private static void scorch(Kit k) {
		double s = 1.2 + k.r(1);
		k.at(0, 0, 0, k.r(2) * 360).mat(ImperialTiles.SCORCH).onTop(-s, -s, s, s, 0.012 + 0.006 * k.r(3), 0, 0, 1, 1).end();
	}

	private static void soot(Kit k) {
		double s = 0.8 + k.r(1) * 0.9;
		k.mat(ImperialTiles.SCORCH, SOOT).onSouth(-s, -s, s, s * 1.5, -0.488 + 0.006 * k.r(3), 0, 0, 1, 1);
	}

	/** A steel beam torn out of a roof. */
	private static void beam(Kit k) {
		k.at(0, 0.22, 0, 0, 0, 3);
		k.mat(ImperialTiles.ARMOUR_DARK).box(-2.4, 0.16, -0.2, 2.3, 0.22, 0.2).box(-2.3, -0.2, -0.2, 2.4, -0.14, 0.2).box(-2.35, -0.14, -0.03, 2.35, 0.16, 0.03);
		k.mat(CommonTiles.CABLES).soft(0.03, 4, 2.3, 0, 0, 2.7, -0.05, 0.3, 2.9, -0.2, 0.7).end();
		k.mat(CommonTiles.RUBBLE).heap(-0.9, 0, 0.3, 0.8, 0.25, 0.5, 3, 0.8);
	}
}
