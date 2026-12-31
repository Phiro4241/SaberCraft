package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.ImperialTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: the shapes of {@link com.phiro.sabercraft.planet.prop.StationDuskProps}: the crown of antennas and the machines (the rooms' furniture: {@link DuskRooms}). */
final class StationDuskModels {
	static final int WHITE = 0xFFF3F3EE;
	static final int STONE = 0xFFC9CDD0;
	static final int DARK = 0xFF3C414A;
	static final int TEAL = 0xFF6FB0AA;
	private static final int GLOW = 0xFFBFF3EC;
	/** The crown's needles lean out by this (degrees), one piece is this long. */
	private static final double LEAN = 11.0;
	private static final double PIECE = 8.6;

	private StationDuskModels() {
	}

	static void init() {
		PropModels.add("dusk_needle", Kit.of(StationDuskModels::needle));
		PropModels.add("dusk_ring", Kit.of(StationDuskModels::ring));
		PropModels.add("dusk_cabin", Kit.of(StationDuskModels::cabin));
		PropModels.add("dusk_pulley", Kit.of(StationDuskModels::pulley));
		PropModels.add("dusk_rope_ladder", Kit.of(StationDuskModels::ropeLadder));
		PropModels.add("dusk_node", Kit.of(k -> node(k, true)));
		PropModels.add("dusk_node_off", Kit.of(k -> node(k, false)));
		PropModels.add("dusk_rod", Kit.of(StationDuskModels::rod));
		PropModels.add("dusk_core_ring", Kit.of(StationDuskModels::coreRing));
		PropModels.add("dusk_core_column", Kit.of(StationDuskModels::coreColumn));
		PropModels.add("dusk_tarp", Kit.of(StationDuskModels::tarp));
		PropModels.add("dusk_rail", Kit.of(StationDuskModels::rail));
		PropModels.add("dusk_rail_cut", Kit.of(StationDuskModels::railCut));
		PropModels.add("dusk_anchor", Kit.of(StationDuskModels::anchor));
		PropModels.add("dusk_anchor_rod", Kit.of(StationDuskModels::anchorRod));
		PropModels.add("dusk_anchor_cut", Kit.of(StationDuskModels::anchorCut));
		PropModels.add("dusk_cage", Kit.of(StationDuskModels::cage));
		PropModels.add("dusk_cage_lid", Kit.of(StationDuskModels::cageLid));
		PropModels.add("dusk_terminal", Kit.of(StationDuskModels::terminal));
		PropModels.add("dusk_camera", Kit.of(StationDuskModels::camera));
		PropModels.add("dusk_speaker", Kit.of(StationDuskModels::speaker));
		PropModels.add("dusk_crate", Kit.of(StationDuskModels::crate));
		PropModels.add("dusk_core", Kit.of(StationDuskModels::core));
		PropModels.add("dusk_shutter", Kit.of(StationDuskModels::shutter));
		PropModels.add("dusk_slats", Kit.of(StationDuskModels::slats));
		PropModels.add("dusk_buttress", Kit.of(StationDuskModels::buttress));
		DuskRooms.init();
	}

	// --- The crown -----------------------------------------------------------------------------------

	private static double thick(double t) {
		return 0.09 + 0.95 * Math.pow(1.0 - Math.min(t, 1.0), 0.85);
	}

	/** One of six pieces of a needle that leans out (+z), 0 the lowest: white shells over a dark stem, ever thinner. */
	private static void needle(Kit k) {
		int kind = k.kind(6);
		double half = PIECE / 2.0;
		double r0 = thick(kind / 6.0);
		double r1 = thick((kind + 1) / 6.0);
		k.at(0, 0, 0, 0, LEAN, 0);
		int n = kind < 3 ? 12 : 8;

		// The shell, open in a narrow slit where the light runs.
		k.mat(ImperialTiles.SHELL, WHITE).scale(2).lathe(n, r0 * 1.04, -half, r0 * 1.04, -half + 0.5, r1, half - 0.35, r1 * 0.8, half - 0.12);
		k.mat(ImperialTiles.ARMOUR_DARK).lathe(n, r1 * 0.76, half - 0.14, r1 * 0.76, half + 0.04).lathe(n, r0 * 1.02, -half - 0.02, r0 * 1.16, -half + 0.06, r0 * 1.16, -half + 0.34, r0 * 1.04, -half + 0.42);
		k.mat(HarbourTiles.LENS_LIGHT, GLOW).bright();

		for (int s = -1; s <= 1; s += 2) {
			double z0 = s * r0 * 1.035;
			double z1 = s * r1 * 1.01;
			k.beam(0, -half + 0.7, z0, 0, half - 0.6, z1, 0.09, 0.05);
		}

		k.lit();

		if (kind == 0) {
			// The foot: a shoe that grips the drum's edge, four fins.
			k.mat(ImperialTiles.ARMOUR_DARK).lathe(12, 0.5, -half - 1.2, 1.45, -half - 0.9, 1.6, -half + 0.2, 1.2, -half + 0.9);

			for (int i = 0; i < 4; i++) {
				k.at(0, 0, 0, 45 + i * 90);
				k.mat(ImperialTiles.SHELL, STONE).quad(Kit.p(0.06, half * 0.5, 0.75), Kit.p(0.06, -half + 0.2, 0.9), Kit.p(0.06, -half + 0.1, 2.2), Kit.p(0.06, -half + 1.4, 2.1), 0, 0, 1, 1);
				k.quad(Kit.p(-0.06, half * 0.5, 0.75), Kit.p(-0.06, -half + 1.4, 2.1), Kit.p(-0.06, -half + 0.1, 2.2), Kit.p(-0.06, -half + 0.2, 0.9), 0, 0, 1, 1);
				k.mat(ImperialTiles.ARMOUR_DARK).beam(0, half * 0.5, 0.75, 0, -half + 1.4, 2.12, 0.14, 0.08).beam(0, -half + 1.4, 2.12, 0, -half + 0.1, 2.22, 0.14, 0.08);
				k.end();
			}
		}

		if (kind == 1 || kind == 2) {
			k.mat(CommonTiles.CABLES).tube(0.05, 5, false, r0 * 0.8, -half, -r0 * 0.75, r1 * 0.8, half, -r1 * 0.75).tube(0.04, 5, false, r0 * 0.6, -half, -r0 * 0.95, r1 * 0.6, half, -r1 * 0.95);
			// Rungs on the inner side.
			k.mat(CommonTiles.STEEL);

			for (int i = 0; i < 12; i++) {
				double t = (i + 0.5) / 12.0;
				double z = -(r0 + (r1 - r0) * t) - 0.12;
				double y = -half + t * PIECE;
				k.bar(-0.22, y, z, 0.22, y, z, 0.025, 0.025, 4).bar(-0.2, y, z, -0.16, y, z + 0.2, 0.02, 0.02, 4).bar(0.2, y, z, 0.16, y, z + 0.2, 0.02, 0.02, 4);
			}
		}

		if (kind >= 3) {
			// Cross bars like a fish's bones, shorter towards the tip.
			k.mat(CommonTiles.STEEL, 0xFFDDE2E6);

			for (int i = 0; i < 5; i++) {
				double y = -half + 0.9 + i * 1.6;
				double wide = 1.55 - (kind - 3) * 0.4 - i * 0.07;
				k.bar(-wide, y, 0, wide, y, 0, 0.03, 0.03, 5);
				k.ball(-wide, y, 0, 0.06, 5, 4).ball(wide, y, 0, 0.06, 5, 4);
			}
		}

		if (kind == 5) {
			k.mat(CommonTiles.STEEL).bar(0, half, 0, 0, half + 1.6, 0, 0.05, 0.015, 5);
			k.mat(HarbourTiles.LENS_LIGHT, 0xFFFF6A4A).bright().ball(0, half + 0.12, 0, 0.2, 8, 6).lit();
		}

		k.end();
	}

	/** A piece (15 degrees) of the rings that the needles carry; +z points outward. 0 the great ring, 1 the thin one above, 2 the dark coil below. */
	private static void ring(Kit k) {
		int kind = k.kind(3);
		double big = kind == 0 ? 28.2 : kind == 1 ? 31.6 : 25.0;
		double rod = kind == 0 ? 0.62 : kind == 1 ? 0.17 : 0.5;
		double half = Math.toRadians(7.5);
		int around = kind == 1 ? 6 : 12;
		k.mat(kind == 2 ? ImperialTiles.WINDING : ImperialTiles.SHELL, kind == 2 ? 0xFFB0A8A0 : WHITE).scale(1.5);
		k.surface(6, around, (a, b) -> {
			double t = (a - 0.5) * 2.0 * half;
			double u = b * Math.PI * 2.0;
			double r = big + Math.sin(u) * rod;
			return Kit.p(Math.sin(t) * r, Math.cos(u) * rod, Math.cos(t) * r - big);
		});

		if (kind == 0) {
			// Light on its inner side, a clamp in the middle, a rib every few steps.
			k.mat(HarbourTiles.LENS_LIGHT, GLOW).bright().surface(6, 1, (a, b) -> {
				double t = (a - 0.5) * 2.0 * half;
				double r = big - rod - 0.012;
				return Kit.p(Math.sin(-t) * r, 0.1 - b * 0.2, Math.cos(-t) * r - big);
			}).lit();
			k.mat(ImperialTiles.ARMOUR_DARK);

			for (int i = -1; i <= 1; i++) {
				double t = i * half * 0.72;
				k.at(Math.sin(t) * big, 0, Math.cos(t) * big - big, Math.toDegrees(t));
				k.at(0, 0, 0, 0, 0, 90).lathe(12, rod + 0.02, -0.12, rod + 0.09, -0.1, rod + 0.09, 0.1, rod + 0.02, 0.12).end();
				k.end();
			}
		}
	}

	/** Struts that hold the great ring to a needle, a box of coils between them; stands on the deck's edge. */
	private static void buttress(Kit k) {
		k.mat(ImperialTiles.SHELL, STONE).bev(-1.1, 0, -1.2, 1.1, 0.9, 1.2, 0.2);
		k.mat(ImperialTiles.WINDING).lathe(12, 0.85, 0.9, 0.85, 1.5);
		k.mat(ImperialTiles.ARMOUR_DARK).lathe(12, 0.8, 1.5, 1.0, 1.5, 1.0, 1.62, 0.0, 1.62);
		k.mat(HarbourTiles.LENS_LIGHT, GLOW).bright().box(-0.7, 0.4, 1.2, 0.7, 0.48, 1.215).lit();
	}

	// --- The rope way --------------------------------------------------------------------------------

	/** The cabin under its rope: round-cornered, white, windows all round; its door (front) stands open. */
	private static void cabin(Kit k) {
		k.mat(ImperialTiles.SHELL, WHITE);
		k.bev(-1.1, 0.1, -1.5, 1.1, 0.95, 1.5, 0.18, Kit.ALL);
		k.mat(ImperialTiles.ARMOUR_DARK).box(-1.02, 0.95, -1.42, 1.02, 0.97, 1.42, Kit.UP).box(-0.8, 0, -1.2, 0.8, 0.12, 1.2);

		for (int i = 0; i < 4; i++) {
			double x = (i & 1) == 0 ? -1.03 : 1.03;
			double z = i < 2 ? -1.43 : 1.43;
			k.mat(ImperialTiles.SHELL, STONE).box(x - 0.07, 0.9, z - 0.07, x + 0.07, 2.96, z + 0.07);
		}

		k.mat(ImperialTiles.SHELL, WHITE).bev(-1.15, 2.94, -1.55, 1.15, 3.24, 1.55, 0.14, Kit.ALL);
		k.mat(ImperialTiles.SEAT_CLOTH, TEAL).bev(-0.9, 0.97, -1.36, 0.9, 1.35, -0.9, 0.08, Kit.STAND).bev(-0.9, 1.35, -1.38, 0.9, 1.85, -1.24, 0.05, Kit.ALL);
		k.glass(ImperialTiles.SHELL, 0xCFE6E6, 60).both(true).onSouth(-0.98, 0.97, 0.98, 2.94, -1.43, 0, 0, 1, 1).onEast(-1.38, 0.97, 1.38, 2.94, 1.03, 0, 0, 1, 1).onEast(-1.38, 0.97, 1.38, 2.94, -1.03, 0, 0, 1, 1).both(false).lit();
		k.mat(ImperialTiles.PICTOS, DARK).quarter(1, -0.3, 0.3, 0.3, 0.82, 1.512);
		// The arm, the wheels on the rope.
		k.mat(ImperialTiles.ARMOUR_DARK).beam(0, 3.2, 0, 0.7, 3.8, 0, 0.18, 0.18).beam(0.7, 3.8, 0, 0.1, 4.5, 0, 0.18, 0.18).box(-0.1, 4.45, -0.7, 0.14, 4.6, 0.7);
		k.mat(CommonTiles.STEEL);

		for (int s = -1; s <= 1; s += 2) {
			k.at(0, 4.72, s * 0.5, 0, 0, 90).lathe(10, 0.0, -0.08, 0.2, -0.08, 0.16, 0, 0.2, 0.08, 0.0, 0.08).end();
		}

		k.mat(HarbourTiles.LENS_LIGHT, 0xFFFFE8C0).bright().box(-0.35, 2.92, -0.35, 0.35, 2.94, 0.35).lit();
	}

	/** The wheel that turns the rope, in its frame. The rope leaves it at 4.5 to the front. */
	private static void pulley(Kit k) {
		k.mat(ImperialTiles.ARMOUR_DARK);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * 0.55, 0, -1.5, s * 0.42, 4.0, 0, 0.24, 0.24).beam(s * 0.55, 0, 1.5, s * 0.42, 4.0, 0, 0.24, 0.24).beam(s * 0.5, 1.6, -0.95, s * 0.5, 1.6, 0.95, 0.16, 0.16);
		}

		k.at(0, 3.6, 0, 0, 0, 90);
		k.mat(ImperialTiles.WHEEL, 0xFF80868E).disc(0, -0.09, 0, 0.92, 16, false).disc(0, 0.09, 0, 0.92, 16, true);
		k.mat(CommonTiles.STEEL).lathe(18, 0.86, -0.13, 1.02, -0.13, 0.92, 0.0, 1.02, 0.13, 0.86, 0.13).lathe(8, 0.14, -0.6, 0.14, 0.6);
		k.end();
		k.mat(ImperialTiles.SHELL, WHITE).bev(-0.9, 0, -0.5, -0.5, 1.4, 0.5, 0.1);
		k.mat(CommonTiles.PAINT, 0xFFD2A552).box(-0.3, 0, -0.62, 0.3, 0.5, 0.62);
	}

	/** Four blocks of rope ladder down a wall behind it (-z), hooks on top. */
	private static void ropeLadder(Kit k) {
		k.mat(CommonTiles.ROPE, 0xFFE0D2B0);

		for (int s = -1; s <= 1; s += 2) {
			k.soft(0.03, 5, s * 0.27, 0.05, -0.33, s * 0.29, 1.4, -0.35, s * 0.26, 2.8, -0.33, s * 0.27, 4.0, -0.36);
		}

		k.mat(CommonTiles.BOARD_BROWN);

		for (int i = 0; i < 9; i++) {
			k.beam(-0.33, 0.35 + i * 0.44, -0.33 + 0.02 * k.r(i), 0.33, 0.35 + i * 0.44 + 0.03 * k.r(i + 20), -0.33, 0.07, 0.05);
		}

		k.mat(CommonTiles.STEEL).bow(-0.27, 3.95, -0.36, -0.27, 3.95, -0.7, 0, 0.3, 0, 0.03, 6, 5).bow(0.27, 3.95, -0.36, 0.27, 3.95, -0.7, 0, 0.3, 0, 0.03, 6, 5);
	}

	// --- The reactor ---------------------------------------------------------------------------------

	/** A post of coils that holds a ball of light between its arms. */
	private static void node(Kit k, boolean on) {
		k.mat(ImperialTiles.ARMOUR_DARK).lathe(8, 0.72, 0, 0.72, 0.2, 0.52, 0.34, 0.44, 0.34);
		k.mat(ImperialTiles.WINDING).lathe(12, 0.42, 0.34, 0.46, 0.4, 0.46, 1.15, 0.42, 1.2);
		k.mat(ImperialTiles.SHELL, WHITE).lathe(12, 0.4, 1.19, 0.5, 1.2, 0.56, 1.26, 0.5, 1.4, 0.2, 1.46);

		for (int i = 0; i < 3; i++) {
			k.at(0, 0, 0, i * 120);
			k.mat(ImperialTiles.ARMOUR_DARK).beam(0, 1.3, 0.44, 0, 1.9, 0.62, 0.12, 0.1).beam(0, 1.9, 0.62, 0, 2.5, 0.4, 0.12, 0.1);
			k.mat(HomeTiles.COPPER).beam(0, 2.5, 0.42, 0, 2.62, 0.24, 0.08, 0.08).bar(0, 1.92, 0.6, 0, on ? 1.98 : 1.74, on ? 0.3 : 0.24, 0.03, 0.02, 5);
			k.end();
		}

		if (on) {
			k.mat(ImperialTiles.CHARGE_GLOW, 0xFF9FE8FF).bright().ball(0, 1.98, 0, 0.32, 10, 8);
			k.holo(ImperialTiles.NODE_GLOW, 0x9FE8FF, 90).both(true).onSouth(-0.85, 1.15, 0.85, 2.85, 0, 0, 0, 1, 1).onEast(-0.85, 1.15, 0.85, 2.85, 0, 0, 0, 1, 1).both(false);
			k.lit();
		} else {
			k.mat(ImperialTiles.ARMOUR, 0xFF6A7078).ball(0, 1.72, 0, 0.26, 8, 6);
		}

		k.mat(HarbourTiles.LENS_LIGHT, on ? 0xFF9FE8FF : 0xFF7A3A30).bright().box(-0.1, 0.12, 0.7, 0.1, 0.17, 0.725).lit();
		k.mat(CommonTiles.CABLES).soft(0.06, 5, 0, 0.08, -0.6, 0.1, 0.05, -1.1, -0.05, 0.05, -1.6);
	}

	/** Where the arc jumps to: a rod with rings at the pit's edge. */
	private static void rod(Kit k) {
		k.mat(ImperialTiles.ARMOUR_DARK).lathe(8, 0.34, 0, 0.34, 0.24, 0.14, 0.34);
		k.mat(ImperialTiles.CERAMIC, 0xFFE8E2D6).lathe(10, 0.12, 0.3, 0.24, 0.42, 0.12, 0.54, 0.24, 0.66, 0.12, 0.78, 0.24, 0.9, 0.12, 1.02, 0.22, 1.14, 0.1, 1.26);
		k.mat(HomeTiles.COPPER).lathe(8, 0.09, 1.2, 0.05, 1.27, 0.05, 1.8).ball(0, 1.92, 0, 0.17, 8, 6);
	}

	/** The column of light in its frame: 0 it burns, 1 only the frame (something else burns in it), 2 dead. */
	private static void coreColumn(Kit k) {
		int kind = k.kind(3);
		int[] colours = {0xFFE9FDFF, 0xFF8FE4F2, 0xFF5CC4DC, 0xFFB6F2FA, 0xFF3FA6C6, 0xFF7BDCEC};

		if (kind == 0) {
			k.bright();
		}

		k.both(true);

		// Twelve ribbons of light, wound round each other.
		for (int i = 0; i < (kind == 1 ? 0 : 12); i++) {
			double a0 = i * Math.PI / 6.0;
			double wide = Math.PI / 6.0 * (i % 3 == 0 ? 0.62 : 1.04);
			k.mat(ImperialTiles.SOFT_LAMP, kind == 2 ? 0xFF2C3438 : colours[i % 6]);
			k.surface(2, 18, (a, b) -> {
				double t = a0 + a * wide + b * 1.9 + 0.12 * Math.sin(b * 9.0 + a0);
				double r = 1.02 + 0.2 * Math.sin(b * Math.PI * 2.0 + a0 * 2.0);
				return Kit.p(Math.cos(t) * r, b * 7.0, Math.sin(t) * r);
			});
		}

		if (kind != 1) {
			k.mat(ImperialTiles.SOFT_LAMP, kind == 2 ? 0xFF3A4246 : 0xFFF4FFFF).lathe(10, 0.72, 0, 0.72, 7);
		}

		k.both(false).lit();
		k.glass(ImperialTiles.SHELL, 0xBFEFF6, 44).lathe(20, 1.86, 0, 1.86, 7).lit();
		k.mat(ImperialTiles.ARMOUR_DARK);

		// Its frame: six thin uprights, hoops.
		for (int i = 0; i < 6; i++) {
			k.at(0, 0, 0, i * 60).box(-0.08, 0, 1.84, 0.08, 7, 2.02).end();
		}

		k.mat(ImperialTiles.SHELL, WHITE);

		for (double y : new double[] {0.0, 2.3, 4.6, 6.8}) {
			k.lathe(20, 1.82, y, 2.1, y, 2.1, y + 0.2, 1.82, y + 0.2);
		}
	}

	/** Something with short wings under a grey cloth, tied down; it has not flown for years. */
	private static void tarp(Kit k) {
		int nx = 22;
		int nz = 30;
		k.mat(ImperialTiles.SEAT_CLOTH, k.kind(2) == 0 ? 0xFF9BA7A9 : 0xFFA59A86).both(true);
		k.surface(nx, nz, (a, b) -> {
			double x = (a - 0.5) * 2.0;
			double z = (b - 0.5) * 2.0;
			double body = Math.exp(-x * x * 9.0) * (1.75 - 0.5 * Math.max(0, z) - 0.35 * Math.max(0, -z - 0.3));
			double wing = 0.95 * Math.exp(-Math.pow((z + 0.25) / 0.34, 4.0)) * (1.0 - 0.18 * x * x);
			double fin = 0.75 * Math.exp(-Math.pow((z + 0.78) / 0.16, 2.0)) * Math.exp(-x * x * 26.0);
			double edge = Math.max(Math.abs(x), Math.abs(z));
			double fall = Math.min(1.0, (1.0 - edge) / 0.14);
			double fold = 0.05 * Math.sin(x * 21.0 + z * 6.0) * Math.sin(z * 17.0 - x * 4.0) + 0.035 * k.r((int) (a * nx) * 31 + (int) (b * nz));
			double y = Math.max(0.42, Math.max(body, wing) + fin) * Math.sqrt(Math.max(0.0, fall)) + fold;
			double spread = 1.0 + 0.03 * Math.sin((x + z) * 12.0) * (1.0 - fall);
			return Kit.p(x * 2.5 * spread, Math.max(0.02, y), z * 3.4 * spread);
		});
		k.both(false).mat(CommonTiles.ROPE, 0xFFD8CDB4);

		for (int i = 0; i < 3; i++) {
			double z = -2.2 + i * 1.9;
			double top = i == 0 ? 1.0 : 1.62;
			k.soft(0.035, 5, -2.75, 0.02, z, -1.4, i == 1 ? 1.12 : 0.92, z, 0, top + 0.28, z, 1.4, i == 1 ? 1.12 : 0.92, z, 2.75, 0.02, z);
		}

		k.mat(ImperialTiles.ARMOUR_DARK).box(-2.9, 0, -2.35, -2.6, 0.14, -2.05).box(2.6, 0, -2.35, 2.9, 0.14, -2.05).box(-2.9, 0, 1.45, -2.6, 0.14, 1.75).box(2.6, 0, 1.45, 2.9, 0.14, 1.75);
	}

	private static void coreRing(Kit k) {
		double r = 3.5;
		k.mat(ImperialTiles.WINDING, 0xFFC8B8A8);
		k.surface(28, 8, (a, b) -> {
			double t = a * Math.PI * 2.0;
			double u = b * Math.PI * 2.0;
			double rr = r + Math.sin(u) * 0.34;
			return Kit.p(-Math.sin(t) * rr, Math.cos(u) * 0.34, Math.cos(t) * rr);
		});
		k.mat(ImperialTiles.ARMOUR_DARK);

		for (int i = 0; i < 8; i++) {
			k.at(0, 0, 0, 22.5 + i * 45).box(-0.24, -0.46, 3.05, 0.24, 0.46, 3.95).beam(0, 0, 1.95, 0, 0, 3.1, 0.18, 0.18).end();
		}

		k.mat(HarbourTiles.LENS_LIGHT, 0xFF9FE8FF).bright();

		for (int i = 0; i < 8; i++) {
			k.at(0, 0, 0, i * 45).box(-0.3, -0.05, 3.84, 0.3, 0.05, 3.86).end();
		}

		k.lit();
	}

	// --- The great hall ------------------------------------------------------------------------------

	/** The rail under the ceiling: 0 a bend of 22.5 degrees (radius 10.5, +z outward), 1 a straight piece, 4 along x. It hangs from the ceiling, 2.5 above. */
	private static void rail(Kit k) {
		int kind = k.kind(2);
		double big = 10.5;
		double half = Math.toRadians(11.25);

		for (int part = 0; part < 3; part++) {
			double w = part == 1 ? 0.08 : 0.3;
			double y0 = part == 0 ? 0.0 : part == 1 ? 0.12 : 0.5;
			double y1 = part == 0 ? 0.12 : part == 1 ? 0.5 : 0.62;
			k.mat(part == 1 ? ImperialTiles.RACK : ImperialTiles.ARMOUR_DARK);

			if (kind == 1) {
				k.box(-2, y0, -w, 2, y1, w);
				continue;
			}

			for (int i = 0; i < 5; i++) {
				double t = (i - 2) / 5.0 * 2.0 * half;
				double len = big * Math.tan(half / 5.0) + 0.03;
				k.at(Math.sin(t) * big, 0, Math.cos(t) * big - big, Math.toDegrees(t)).box(-len, y0, -w, len, y1, w).end();
			}
		}

		k.mat(ImperialTiles.ARMOUR_DARK);

		for (int s = -1; s <= 1; s += 2) {
			double t = s * half * 0.5;
			double x = kind == 1 ? s * 1.2 : Math.sin(t) * big;
			double z = kind == 1 ? 0 : Math.cos(t) * big - big;
			k.box(x - 0.12, 0.6, z - 0.12, x + 0.12, 2.6, z + 0.12).box(x - 0.22, 2.38, z - 0.22, x + 0.22, 2.52, z + 0.22);
		}

		k.mat(HomeTiles.COPPER);

		if (kind == 1) {
			k.box(-2, -0.05, -0.05, 2, 0.0, 0.05);
		}
	}

	/** The same after it has been cut: one half hangs down. */
	private static void railCut(Kit k) {
		k.at(-0.3, 0.3, 0, 0, 0, -52);
		k.mat(ImperialTiles.ARMOUR_DARK).box(-0.2, 0.2, -0.3, 2.4, 0.32, 0.3).box(-0.2, -0.3, -0.3, 2.4, -0.18, 0.3);
		k.mat(ImperialTiles.RACK).box(-0.2, -0.18, -0.08, 2.4, 0.2, 0.08);
		k.end();
		k.mat(ImperialTiles.ARMOUR_DARK).box(-0.42, 0.4, -0.12, -0.18, 2.6, 0.12);
		k.mat(CommonTiles.CABLES).soft(0.04, 5, -0.2, 1.4, 0.1, 0.1, 0.4, 0.3, -0.1, -0.8, 0.2, 0.2, -1.7, 0.35);
	}

	/** One of the four that hold the rails: a shoe bolted to the floor, a clamp, the rod that goes up. */
	private static void anchor(Kit k) {
		k.mat(ImperialTiles.ARMOUR_DARK).bev(-0.9, 0, -0.9, 0.9, 0.35, 0.9, 0.12);
		k.mat(ImperialTiles.SHELL, STONE).bev(-0.62, 0.35, -0.62, 0.62, 1.3, 0.62, 0.16);
		k.mat(CommonTiles.PAINT, 0xFFD2A552).box(-0.64, 0.6, -0.64, 0.64, 0.8, 0.64);
		k.mat(CommonTiles.STEEL).bolts(-0.75, 0.38, 0.75, 0.75, 0.38, 0.75, 4, 0.07).lathe(10, 0.34, 1.3, 0.34, 1.5, 0.2, 1.6, 0.14, 1.6, 0.14, 8.0);
		k.mat(ImperialTiles.CHARGE_GLOW, 0xFFFFB070).bright().lathe(10, 0.24, 1.9, 0.24, 2.7).lit();
		k.mat(ImperialTiles.ARMOUR_DARK).lathe(10, 0.3, 1.75, 0.3, 1.9, 0.15, 1.9).lathe(10, 0.15, 2.7, 0.3, 2.7, 0.3, 2.85, 0.15, 2.9);
		k.mat(HarbourTiles.LENS_LIGHT, 0xFFFFA050).bright().box(-0.16, 1.02, 0.62, 0.16, 1.12, 0.635).lit();
	}

	/** Its upper half: from 0 to 4, and the arm to the rail (which lies inward, -z). */
	private static void anchorRod(Kit k) {
		k.mat(CommonTiles.STEEL).lathe(10, 0.14, 0, 0.14, 4.4);
		k.mat(ImperialTiles.ARMOUR_DARK).lathe(10, 0.15, 3.2, 0.3, 3.3, 0.3, 3.9, 0.15, 4.0).beam(0, 3.6, 0, 0, 3.6, -2.3, 0.28, 0.34).beam(0, 2.4, 0, 0, 3.5, -1.3, 0.14, 0.14);
	}

	private static void anchorCut(Kit k) {
		k.mat(ImperialTiles.ARMOUR_DARK).bev(-0.9, 0, -0.9, 0.9, 0.35, 0.9, 0.12);
		k.mat(ImperialTiles.SHELL, 0xFF9A9EA2).at(0, 0.35, 0, 12, 7, 0).bev(-0.62, 0, -0.62, 0.62, 0.9, 0.62, 0.16).end();
		k.mat(CommonTiles.STEEL).bar(0.05, 1.2, 0.1, 0.35, 1.9, 0.3, 0.14, 0.1, 8).bar(1.1, 0.12, 0.9, 1.5, 0.12, -1.6, 0.14, 0.14, 8);
		k.mat(ImperialTiles.SCORCH).onTop(-1.7, -1.7, 1.7, 1.7, 0.02, 0, 0, 1, 1);
	}

	/** An eighth of the cage (radius 5, +z outward), 6 high: a rail below, a rail above, bars of light (1: dark, as it hangs under the ceiling). */
	private static void cage(Kit k) {
		double big = 5.0;
		double half = Math.toRadians(22.5);

		for (int i = 0; i < 4; i++) {
			double t = (i - 1.5) / 4.0 * 2.0 * half;
			double len = big * Math.tan(half / 4.0) + 0.03;
			k.at(Math.sin(t) * big, 0, Math.cos(t) * big - big, Math.toDegrees(t));
			k.mat(ImperialTiles.ARMOUR_DARK).box(-len, 0, -0.22, len, 0.3, 0.22).box(-len, 5.7, -0.22, len, 6.0, 0.22).box(-0.08, 0.3, -0.08, 0.08, 5.7, 0.08);

			if (k.v == 1) {
				k.mat(CommonTiles.STEEL).box(-len * 0.55, 0.3, -0.03, -len * 0.55 + 0.06, 5.7, 0.03).box(len * 0.55 - 0.06, 0.3, -0.03, len * 0.55, 5.7, 0.03);
			} else {
				k.holo(ImperialTiles.CAGE_GLOW, 0xA0E8F0, 130).both(true).onSouth(-len, 0.3, len, 5.7, 0, 0, 0, 1, 1).both(false).lit();
			}

			k.end();
		}
	}

	/** Its lid: a ring with eight spokes that waits under the ceiling. */
	private static void cageLid(Kit k) {
		k.mat(ImperialTiles.ARMOUR_DARK);

		for (int i = 0; i < 16; i++) {
			k.at(0, 0, 0, i * 22.5).box(-1.02, 0, 4.78, 1.02, 0.34, 5.22).end();
		}

		for (int i = 0; i < 8; i++) {
			k.at(0, 0, 0, i * 45);
			k.mat(ImperialTiles.ARMOUR_DARK).beam(0, 0.2, 4.8, 0, 0.7, 1.4, 0.2, 0.2);
			k.mat(CommonTiles.CHAIN).bar(0, 0.3, 4.2, 0, 2.4, 3.6, 0.04, 0.04, 5);
			k.end();
		}

		k.mat(ImperialTiles.SHELL, STONE).lathe(12, 0.9, 0.5, 1.5, 0.6, 1.5, 0.95, 0.9, 1.1);

		if (k.v != 1) {
			k.mat(ImperialTiles.CAGE_GLOW, 0xFFA0E8F0).bright().lathe(12, 0.0, 0.48, 0.9, 0.5).lit();
		}
	}

	// --- What watches and talks ----------------------------------------------------------------------

	/** The door's own: a slender post, a tilted screen, a plate for a hand. */
	private static void terminal(Kit k) {
		k.mat(ImperialTiles.SHELL, WHITE).lathe(10, 0.3, 0, 0.3, 0.06, 0.13, 0.14, 0.11, 0.95);
		k.at(0, 1.08, 0.02, 0, 32, 0);
		k.bev(-0.34, -0.06, -0.24, 0.34, 0.06, 0.24, 0.05, Kit.ALL);
		k.mat(ImperialTiles.WAVE_GLOW).bright().onTop(-0.28, -0.19, 0.04, 0.19, 0.065, 0, 0, 1, 1);
		k.mat(HarbourTiles.LENS_LIGHT, 0xFF8FE0C8).box(0.08, 0.06, -0.17, 0.3, 0.072, 0.17).lit();
		k.mat(ImperialTiles.PICTOS, DARK).onTop(0.09, -0.12, 0.29, 0.12, 0.078, 0.5, 0.5, 1, 1);
		k.end();
	}

	/** A round friendly eye on an arm. */
	private static void camera(Kit k) {
		k.mat(ImperialTiles.SHELL, STONE).at(0, 0.06, -0.5, 0, 90, 0).lathe(10, 0.16, 0, 0.14, 0.05, 0.05, 0.07, 0.05, 0.3).end();
		k.mat(ImperialTiles.SHELL, WHITE).ball(0, 0, -0.08, 0.22, 12, 8);
		k.at(0, -0.03, -0.08, 0, 104, 0);
		k.mat(ImperialTiles.ARMOUR_DARK).lathe(12, 0.15, 0.16, 0.13, 0.215, 0.08, 0.22);
		k.mat(HarbourTiles.LENS_LIGHT, 0xFF8FE0D8).bright().lathe(10, 0.085, 0.205, 0.05, 0.235, 0, 0.24).lit();
		k.end();
	}

	/** The voice in every room: a white shell on the wall, holes in rings. */
	private static void speaker(Kit k) {
		k.at(0, 0, -0.5, 0, 90, 0);
		k.mat(ImperialTiles.SHELL, WHITE).lathe(16, 0.34, 0, 0.34, 0.06, 0.26, 0.12, 0.24, 0.1);
		k.mat(ImperialTiles.CARPET, 0xFF8A9094).disc(0, 0.1, 0, 0.25, 16, true);
		k.mat(HarbourTiles.LENS_LIGHT, 0xFFFFD8A0).bright().ball(0, 0.1, 0, 0.03, 5, 3).lit();
		k.end();
	}

	/** White boxes with round edges: 0 one, 1 two over each other, 2 a long one, 3 open with foam and nothing in it. */
	private static void crate(Kit k) {
		int kind = k.kind(4);
		double w = kind == 2 ? 0.95 : 0.6;
		int stripe = k.pick(2, 0xFF6FB0AA, 0xFFD0A860, 0xFFC08A84);

		for (int i = 0; i < (kind == 1 ? 2 : 1); i++) {
			k.at(i * 0.08, i * 0.82, 0, i * 9);
			k.mat(ImperialTiles.SHELL, WHITE).bev(-w, 0.04, -0.5, w, 0.78, 0.5, 0.1, kind == 3 ? Kit.ALL & ~Kit.UP : Kit.ALL);
			k.mat(CommonTiles.PAINT, stripe).onSouth(-w + 0.1, 0.5, w - 0.1, 0.58, 0.503, 0, 0, 1, 0.2).onNorth(-w + 0.1, 0.5, w - 0.1, 0.58, -0.503, 0, 0, 1, 0.2);
			k.mat(ImperialTiles.ARMOUR_DARK).box(-w - 0.02, 0.36, -0.16, -w + 0.02, 0.46, 0.16).box(w - 0.02, 0.36, -0.16, w + 0.02, 0.46, 0.16).box(-w + 0.06, 0, -0.42, w - 0.06, 0.06, 0.42);
			k.mat(ImperialTiles.PICTOS, 0xFF5A6066).quarter((k.kind(16) >> 2) % 4, -0.17, 0.14, 0.17, 0.46, 0.504);

			if (kind == 3) {
				k.mat(CommonTiles.BURLAP, 0xFF8A9094).box(-w + 0.08, 0.5, -0.42, w - 0.08, 0.52, 0.42, Kit.UP);
				k.mat(ImperialTiles.SHELL, STONE).at(-0.1, 0.04, 0.86, 0, -72, 0).bev(-w, -0.04, 0, w, 0.04, 0.95, 0.03, Kit.ALL).end();
			}

			k.end();
		}
	}

	/** What everything here is for: a small light under a glass bell, on a stand with a handle. */
	private static void core(Kit k) {
		k.mat(ImperialTiles.SHELL, WHITE).lathe(16, 0.42, 0, 0.42, 0.08, 0.2, 0.2, 0.16, 0.74, 0.34, 0.86, 0.34, 0.94, 0.0, 0.94);
		k.mat(HomeTiles.COPPER).lathe(12, 0.16, 0.94, 0.2, 1.0, 0.1, 1.05, 0.03, 1.13);
		k.mat(ImperialTiles.CHARGE_GLOW, 0xFFE8FFFA).bright().ball(0, 1.25, 0, 0.13, 10, 8);
		k.holo(ImperialTiles.NODE_GLOW, 0xC0FFF4, 110).both(true).onSouth(-0.4, 0.85, 0.4, 1.65, 0, 0, 0, 1, 1).onEast(-0.4, 0.85, 0.4, 1.65, 0, 0, 0, 1, 1).both(false).lit();

		for (int i = 0; i < 3; i++) {
			k.at(0, 0, 0, 60 + i * 120).mat(HomeTiles.COPPER).bow(0, 0.98, 0.18, 0, 1.55, 0.02, 0, 0, 0.16, 0.014, 7, 4).end();
		}

		k.glass(ImperialTiles.SHELL, 0xDDF4F0, 46).lathe(16, 0.3, 0.94, 0.3, 1.4, 0.22, 1.6, 0, 1.68).lit();
		k.mat(CommonTiles.STEEL).bow(-0.3, 1.0, 0, 0.3, 1.0, 0, 0, 0.92, 0, 0.022, 12, 5);
	}

	/** A shutter of slats before a door 4 wide and 4 high (it hangs at the foot's height). */
	private static void shutter(Kit k) {
		for (int i = 0; i < 10; i++) {
			k.mat(ImperialTiles.SHELL, i % 3 == 2 ? 0xFFD8DAD8 : WHITE).at(0, i * 0.4, 0, 0, 14, 0).box(-2, 0, -0.05, 2, 0.41, 0.05).end();
		}

		k.mat(CommonTiles.PAINT, 0xFFC0564A).box(-1.9, 1.62, 0.12, 1.9, 1.72, 0.14);
		k.mat(ImperialTiles.ARMOUR_DARK).box(-2, 0, -0.1, 2, 0.12, 0.14);
	}

	/** Slats before an air hole 2 wide and 2 high: 0 whole, 1 one torn out and bent. */
	private static void slats(Kit k) {
		boolean torn = k.kind(2) == 1;
		k.mat(ImperialTiles.ARMOUR_DARK).box(-1, 0, -0.5, -0.92, 2, -0.38).box(0.92, 0, -0.5, 1, 2, -0.38).box(-1, 1.92, -0.5, 1, 2, -0.38).box(-1, 0, -0.5, 1, 0.08, -0.38);
		k.mat(ImperialTiles.SHELL, STONE);

		for (int i = 0; i < 7; i++) {
			if (torn && i < 6) {
				continue;
			}

			k.at(0, 0.2 + i * 0.26, -0.44, 0, 38, 0).box(-0.92, -0.02, -0.12, 0.92, 0.02, 0.12).end();
		}

		if (torn) {
			for (int i = 0; i < 4; i++) {
				k.at(-0.4 + i * 0.35, 0.03 + i * 0.02, 0.3 + 0.25 * k.r(i), 20 + i * 31, 0, 2 + i).box(-0.92, -0.02, -0.12, 0.92, 0.02, 0.12).end();
			}
		}
	}
}
