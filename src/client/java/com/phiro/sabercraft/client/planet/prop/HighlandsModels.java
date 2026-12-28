package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.UpperTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Noise;
import org.joml.Vector3f;

/** Phase 34: the shapes of {@link com.phiro.sabercraft.planet.prop.HighlandsProps}: the ship cemetery, wind-bent trees, the farms. */
final class HighlandsModels {
	private HighlandsModels() {
	}

	static void init() {
		PropModels.add("grave_bow", Kit.of(HighlandsModels::graveBow));
		PropModels.add("grave_flowers", Kit.of(HighlandsModels::graveFlowers));
		PropModels.add("grave_lamp", Kit.of(HighlandsModels::graveLamp));
		PropModels.add("grave_mound", Kit.of(HighlandsModels::graveMound));
		PropModels.add("tree_old", Kit.of(HighlandsModels::treeOld));
		PropModels.add("tree_wind", Kit.of(HighlandsModels::treeWind));
		PropModels.add("crop", Kit.of(HighlandsModels::crop));
		PropModels.add("crop_kale", Kit.of(HighlandsModels::cropKale));
		PropModels.add("sheaf", Kit.of(HighlandsModels::sheaf));
		PropModels.add("hay_stack", Kit.of(HighlandsModels::hayStack));
		PropModels.add("hay_bale", Kit.of(HighlandsModels::hayBale));
		PropModels.add("kelp_rack", Kit.of(HighlandsModels::kelpRack));
		PropModels.add("kelp_line", Kit.of(HighlandsModels::kelpLine));
		PropModels.add("drystone_2", Kit.of(k -> drystone(k, 2, false)));
		PropModels.add("drystone_4", Kit.of(k -> drystone(k, 4, false)));
		PropModels.add("drystone_fallen", Kit.of(k -> drystone(k, 2, true)));
		PropModels.add("stile", Kit.of(HighlandsModels::stile));
		PropModels.add("trough", Kit.of(HighlandsModels::trough));
		PropModels.add("feed_rack", Kit.of(HighlandsModels::feedRack));
		PropModels.add("scarecrow", Kit.of(HighlandsModels::scarecrow));
		PropModels.add("mill_mast", Kit.of(HighlandsModels::millMast));
		PropModels.add("cart_hay", Kit.of(HighlandsModels::cartHay));
		PropModels.add("plough", Kit.of(HighlandsModels::plough));
		PropModels.add("turf_edge", Kit.of(HighlandsModels::turfEdge));
		PropModels.add("star_stone", Kit.of(HighlandsModels::starStone));
		PropModels.add("dew_basin", Kit.of(HighlandsModels::dewBasin));
		PropModels.add("gate_field", Kit.of(HighlandsModels::gateField));
	}

	// --- The cemetery -----------------------------------------------------------------------------------

	/** The fore part of a boat: skin from {@code cut} on to the stem, its gunwale, its keel. */
	private static void fore(Kit k, HarbourBoats.Lines l, double cut, int low, int lowColour, int high, int highColour, HarbourBoats.BoatHole gone) {
		HarbourBoats.BoatHole hole = (t, s, side) -> t < cut || gone != null && gone.at(t, s, side);
		k.mat(low, lowColour);
		HarbourBoats.skin(k, l, 0, 0.55, 12, 3, 0, false, hole);
		k.mat(high, highColour);
		HarbourBoats.skin(k, l, 0.55, 1, 12, 2, 0, false, hole);
		k.mat(HarbourTiles.HULL_INSIDE, 0xFFD8CCBC);
		HarbourBoats.skin(k, l, 0, 1, 12, 3, 0.04, true, hole);
	}

	private static void stem(Kit k, HarbourBoats.Lines l, double cut, double size, double up) {
		Vector3f before = null;

		for (int i = 0; i <= 5; i++) {
			double t = cut + (1 - cut) * i / 5.0;
			Vector3f p = Kit.p(0, l.keel(t) - size * 0.3, l.at(t, 0, 1, 0).z);

			if (before != null) {
				k.beam(before.x, before.y, before.z, p.x, p.y, p.z, size, size);
			}

			before = p;
		}

		Vector3f top = l.at(1, 1, 1, 0);
		k.beam(0, before.y, before.z, 0, top.y + up, top.z + size * 0.2 + up * 0.12, size, size);
	}

	private static void rail(Kit k, HarbourBoats.Lines l, double cut, double size) {
		HarbourBoats.gunwale(k, l, size, size * 0.8, (t, s, side) -> t < cut);
	}

	/** The name on both sides of a bow. */
	private static void name(Kit k, HarbourBoats.Lines l, int which, int colour, double t0, double t1, double s0, double s1) {
		k.mat(UpperTiles.BOW_NAMES, colour);
		double u = (which & 1) * 0.5;
		double w = (which >> 1 & 1) * 0.5;

		for (int side = -1; side <= 1; side += 2) {
			int g = side;
			k.surface(3, 2, (a, c) -> l.at(g > 0 ? t1 + (t0 - t1) * a : t0 + (t1 - t0) * a, s1 + (s0 - s1) * c, g, -0.022), null, u, w, u + 0.5, w + 0.5);
		}
	}

	/** A bow as a gravestone, each another ship; it looks to +z. Kinds v % 8; everything else by chance. */
	private static void graveBow(Kit k) {
		int kind = k.kind(8);
		int paint = k.pick(1, Kit.TEAL, Kit.RED, Kit.SALT, Kit.OCHRE, Kit.NAVY, Kit.SEA, Kit.PLUM);
		paint = Kit.mix(paint, 0xFFC8C0B0, 0.12 + 0.3 * k.r(2));
		int ink = paint == Kit.SALT ? Kit.NAVY : 0xFFF2EAD8;
		double grow = 0.9 + 0.25 * k.r(3);
		double roll = k.r(4, -5, 5);

		switch (kind) {
			case 0 -> {
				// Rising out of the ground as out of a wave.
				HarbourBoats.Lines l = new HarbourBoats.Lines(3.2, 1.15, 0.62, 0.8, 0.3);
				k.at(0, -0.12, -0.75, k.r(5, -6, 6), -34 - 10 * k.r(6), roll).size(grow);
				fore(k, l, 0.44, HarbourTiles.CLINKER_TAR, 0xFFFFFFFF, HarbourTiles.CLINKER, paint, null);
				k.mat(CommonTiles.WOOD_PAINTED, ink);
				rail(k, l, 0.44, 0.07);
				k.mat(CommonTiles.BOARD_GREY);
				stem(k, l, 0.44, 0.08, 0.16);
				name(k, l, k.v >> 3, ink, 0.6, 0.86, 0.6, 0.98);
				k.end();
			}
			case 1 -> {
				// A boat set upright: a small shrine with a shelf.
				HarbourBoats.Lines l = new HarbourBoats.Lines(3.6, 1.1, 0.6, 0.8, 0.12);
				k.at(0, -0.05, -0.18, 180, -86, 0).size(grow);
				fore(k, l, 0.48, HarbourTiles.CLINKER_TAR, 0xFFFFFFFF, HarbourTiles.CLINKER, paint, null);
				k.mat(CommonTiles.WOOD_PAINTED, ink);
				rail(k, l, 0.48, 0.08);
				k.mat(CommonTiles.BOARD_GREY);
				stem(k, l, 0.48, 0.07, 0.1);
				k.end();
				k.mat(CommonTiles.BOARD_GREY).box(-0.42 * grow, 0.62, -0.36, 0.42 * grow, 0.67, 0.02).box(-0.46 * grow, 0.14, -0.4, 0.46 * grow, 0.2, 0.06);
				k.mat(CommonTiles.WOOD_GREY).box(-0.26, 0.66, -0.46, 0.26, 1.23, -0.405);
				k.mat(UpperTiles.NAMES_A).quarter(k.v >> 3 & 3, -0.24, 0.72, 0.24, 1.2, -0.4);
				k.mat(CommonTiles.SHELL).ball(0.26, 0.72, -0.12, 0.055, 6, 4);
			}
			case 2 -> {
				// The steel bow of a tug.
				HarbourBoats.Lines l = new HarbourBoats.Lines(2.9, 1.25, 0.95, 0.8, 0.32);
				k.at(0, -0.1, -0.72, 0, -6 - 8 * k.r(6), roll * 0.5).size(grow);
				fore(k, l, 0.46, HarbourTiles.HULL_LOW, 0xFFFFFFFF, HarbourTiles.HULL_PLATE, paint, null);
				k.mat(CommonTiles.RUST);
				rail(k, l, 0.46, 0.07);
				stem(k, l, 0.46, 0.06, 0.05);
				name(k, l, k.v >> 3, ink, 0.58, 0.88, 0.62, 0.98);
				Vector3f p = l.at(0.8, 0.5, 1, -0.02);
				k.mat(CommonTiles.IRON).ball(p.x, p.y + 0.1, p.z, 0.06, 6, 4).ball(-p.x, p.y + 0.1, p.z, 0.06, 6, 4);
				k.end();
			}
			case 3 -> {
				// Level, half sunk, with a high stem.
				HarbourBoats.Lines l = new HarbourBoats.Lines(3.0, 1.1, 0.72, 0.8, 0.42);
				k.at(0, -0.16, -0.7, k.r(5, -4, 4), -5, roll).size(grow);
				fore(k, l, 0.44, HarbourTiles.CLINKER_TAR, 0xFFFFFFFF, HarbourTiles.CLINKER, paint, null);
				k.mat(CommonTiles.BOARD_GREY);
				rail(k, l, 0.44, 0.07);
				stem(k, l, 0.44, 0.1, 0.62);
				Vector3f top = l.at(1, 1, 1, 0);
				k.mat(UpperTiles.GILT).box(-0.09, top.y + 0.3, top.z - 0.02, 0.09, top.y + 0.62, top.z + 0.16);
				name(k, l, k.v >> 3, ink, 0.58, 0.86, 0.6, 0.98);
				k.end();
			}
			case 4 -> {
				// No bow was found: a mast, a wheel, a board.
				k.mat(CommonTiles.WOOD_GREY).at(0, 0, -0.3, 0, 0, roll).bar(0, 0, 0, 0, 2.1, 0, 0.11, 0.085, 8).beam(-0.55, 1.62, 0, 0.55, 1.7, 0, 0.09, 0.09);
				k.mat(UpperTiles.NAMES_LONG).onSouth(-0.5, 1.02, 0.5, 1.28, 0.13, 0, 0.25 * (k.v >> 3 & 3), 1, 0.25 * (k.v >> 3 & 3) + 0.25);
				k.mat(CommonTiles.WOOD_GREY).box(-0.52, 1.0, 0.08, 0.52, 1.3, 0.125);
				k.mat(CommonTiles.ROPE).hoop(0, 1.42, 0, 0.14, 0.03, 8, 4, 1).end();
				k.at(0.1, 0.42, 0.12, 0, -14, 0);
				k.mat(CommonTiles.WOOD_BROWN).hoop(0, 0, 0, 0.36, 0.04, 14, 5, 2);

				for (int i = 0; i < 4; i++) {
					double a = Math.PI * i / 4;
					k.bar(-Math.cos(a) * 0.5, -Math.sin(a) * 0.5, 0, Math.cos(a) * 0.5, Math.sin(a) * 0.5, 0, 0.022, 0.022, 4);
				}

				k.end();
			}
			case 5 -> {
				// A child's: a stone, on it a boat to play with.
				k.mat(CommonTiles.ROCK_SALT).bev(-0.42, 0, -0.32, 0.42, 0.34, 0.32, 0.05).bev(-0.34, 0.34, -0.25, 0.34, 0.42, 0.25, 0.03);
				HarbourBoats.Lines l = new HarbourBoats.Lines(3.0, 1.15, 0.6, 0.6, 0.35);
				k.at(0, 0.44, 0, 90 + k.r(5, -14, 14), 0, 0).size(0.34);
				k.mat(HarbourTiles.CLINKER, paint);
				HarbourBoats.skin(k, l, 0, 1, 10, 3, 0, false, null);
				k.mat(HarbourTiles.HULL_INSIDE);
				HarbourBoats.skin(k, l, 0, 1, 10, 3, 0.05, true, null);
				k.mat(CommonTiles.WOOD_BROWN);
				HarbourBoats.gunwale(k, l, 0.09, 0.08, null);
				k.bar(0, 0.1, 0.3, 0, 2.1, 0.25, 0.05, 0.03, 5);
				k.mat(CommonTiles.CANVAS, 0xFFF0E4CC).both(true);
				k.b.quad(Kit.p(0, 2.0, 0.22), Kit.p(0, 0.7, 0.22), Kit.p(0.12, 0.7, -0.85), Kit.p(0.05, 1.2, -0.5), 0, 0, 0, 1, 1, 1, 0.6F, 0.5F);
				k.both(false).end();
				k.mat(UpperTiles.BOW_NAMES, 0xFF4A403A).quarter(k.v >> 3 & 3, -0.26, 0.02, 0.26, 0.33, 0.325);
			}
			case 6 -> {
				// An old people's prow, curled like a wave.
				k.mat(UpperTiles.RIB, 0xFFD8CCB8);
				Vector3f before = null;

				for (int i = 0; i <= 14; i++) {
					double t = i / 14.0;
					double a = t < 0.55 ? 0 : (t - 0.55) / 0.45;
					double x = 0;
					double y = t < 0.55 ? 1.75 * t / 0.55 : 1.75 + 0.3 * Math.sin(a * 5.2) * (1 - a * 0.55);
					double z = t < 0.55 ? -0.4 + 0.7 * Math.pow(t / 0.55, 1.8) : 0.3 - 0.34 + 0.34 * Math.cos(a * 5.2) * (1 - a * 0.55);
					Vector3f p = Kit.p(x, y * grow, z);

					if (before != null) {
						double w = 0.2 - 0.09 * t;
						k.beam(before.x, before.y, before.z, p.x, p.y, p.z, w, w * 1.25);
					}

					before = p;
				}

				for (int side = -1; side <= 1; side += 2) {
					for (int i = 0; i < 4; i++) {
						k.mat(HarbourTiles.CLINKER, Kit.shade(paint, 0.85 + 0.1 * i));
						double y = 0.05 + i * 0.24;
						double z = -0.35 + 0.17 * i * 0.6;
						k.beam(0, y + 0.1, z, side * (0.4 + 0.05 * i), y + 0.05, z - 0.72, 0.035, 0.25);
					}
				}

				k.mat(UpperTiles.BOW_NAMES, ink).both(true);
				k.quad(Kit.p(0.16, 0.86, -0.42), Kit.p(0.14, 0.5, -0.46), Kit.p(0.42, 0.5, -0.95), Kit.p(0.44, 0.86, -0.92), 0.02, 0, 0.5, 0.5).both(false);
			}
			default -> {
				// What the sea left: the stem, ribs, a few planks.
				HarbourBoats.Lines l = new HarbourBoats.Lines(3.2, 1.2, 0.85, 0.8, 0.4);
				int seed = k.v;
				k.at(0, -0.14, -0.75, 0, -12, roll).size(grow);
				k.mat(HarbourTiles.CLINKER, Kit.mix(paint, 0xFFB8B0A0, 0.4)).both(true);
				HarbourBoats.skin(k, l, 0, 1, 12, 5, 0, false, (t, s, side) -> t < 0.46 || Noise.hash((int) (t * 6), (int) (s * 5), side * 3 + seed, 917) < 0.45);
				k.both(false).mat(CommonTiles.BOARD_GREY);
				HarbourBoats.ribs(k, l, 0.5, 0.86, 4, 0.055, 0.95);
				stem(k, l, 0.44, 0.1, 0.3);
				k.end();
				k.mat(UpperTiles.NAMES_A).at(0.3, 0, 0.45, -14, -18, 0).quarter(k.v >> 3 & 3, -0.22, 0, 0.22, 0.42, 0.03).mat(CommonTiles.WOOD_GREY).box(-0.22, 0, 0, 0.22, 0.42, 0.028).end();
			}
		}

		// Stones, grass and what people bring.
		k.mat(CommonTiles.ROCK, 0xFFF4ECE0);

		for (int i = 0; i < 6; i++) {
			double a = i * 1.05 + k.r(20);
			k.rock(Math.cos(a) * 0.58, 0, -0.25 + Math.sin(a) * 0.55, 0.15 + 0.08 * k.r(21 + i), 0.12 + 0.1 * k.r(31 + i), 0.14, i + k.v % 7, true);
		}

		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.55, 0, -0.55, 0.45, 0.4, 2, 30).cross(k.r(41) < 0.4 ? UpperTiles.LAVENDER : CommonTiles.TUFT, 0xFFF4ECD8, -0.5, 0, 0.3, 0.4, 0.36, 2, 80);

		if (k.r(42) < 0.5) {
			double x = kind == 4 ? 0.4 : 0;
			double y = kind == 1 || kind == 6 ? 1.45 : kind == 4 ? 1.66 : kind == 5 ? 0.9 : 1.08;
			double z = kind == 1 ? 0.0 : kind == 4 ? -0.3 : 0.42;
			// A ring of cord, tied to what stands there.
			k.mat(CommonTiles.ROPE).hoop(x, y, z, 0.06, 0.012, 8, 3, 1).bar(x, y, z - 0.05, x, y - 0.02, z - 0.55, 0.012, 0.012, 3);
			UpperTownModels.ribbons(k, x, y, z, 3, 0.06);
		}

		if (k.r(43) < 0.35) {
			k.mat(CommonTiles.SHELL).ball(-0.32, 0.03 + k.ground(-0.32, 0.55), 0.55, 0.08, 0.05, 0.06, 6, 4, -90, 90).ball(-0.18, 0.03 + k.ground(-0.18, 0.62), 0.62, 0.05, 0.04, 0.05, 6, 4, -90, 90);
		}
	}

	/** Fresh flowers in a jar of glass (v % 3: 0 a jar, 1 lying in paper, 2 dried ones in a tin). */
	private static void graveFlowers(Kit k) {
		int kind = k.kind(3);

		if (kind == 1) {
			k.at(0, 0.06, 0, 20, 78, 0);
			k.mat(UpperTiles.FLOWERS).both(true).onSouth(-0.2, -0.05, 0.2, 0.42, 0.02, 0, 0, 1, 1).onSouth(-0.17, -0.02, 0.17, 0.4, 0.06, 1, 0, 0, 1);
			k.mat(HomeTiles.LINEN).surface(3, 1, (a, b) -> Kit.p(-0.1 + 0.2 * a, 0.2 - 0.26 * b, 0.07 * Math.sin(Math.PI * a))).both(false).end();
			return;
		}

		if (kind == 0) {
			k.glass(UpperTiles.GLASS_GREEN, 0xFFFFFFFF, 170).lathe(8, 0.07, 0, 0.08, 0.02, 0.08, 0.16, 0.06, 0.19, 0.065, 0.21).lit();
		} else {
			k.mat(CommonTiles.RUST).lathe(8, 0.075, 0, 0.075, 0.18);
		}

		k.cross(UpperTiles.FLOWERS, kind == 0 ? 0xFFFFFFFF : 0xFFC8AC80, 0, 0.05, 0, 0.42, 0.46, 3, 15);
	}

	/** A low mound, nearly two long (z), a row of stones laid round it with care and a second one without. */
	private static void graveMound(Kit k) {
		k.mat(CommonTiles.DIRT, 0xFFB8AE98).heap(0, -0.05, 0, 0.42, 0.24, 1.0, 5, 0.12);
		k.cross(CommonTiles.TUFT, 0xFFB6B88A, 0.1, 0.1, -0.5, 0.3, 0.26, 2, 20).cross(CommonTiles.TUFT, 0xFFA8AE84, -0.12, 0.12, 0.35, 0.34, 0.22, 2, 70);

		for (int row = 0; row < 2; row++) {
			int n = row == 0 ? 20 : 15;

			for (int i = 0; i < n; i++) {
				double turn = Math.PI * 2 * i / n;
				double off = row == 0 ? 0.0 : k.r(i + 40, -0.09, 0.09);
				double size = row == 0 ? 0.075 : k.r(i + 70, 0.06, 0.12);
				k.mat(CommonTiles.ROCK_SALT, row == 0 ? 0xFFE8E2D4 : 0xFFAFA79A);
				k.rock(Math.cos(turn) * (0.47 + row * 0.17 + off), -0.03, Math.sin(turn) * (1.04 + row * 0.16 + off), size * 1.2, size, size * 1.1, i + row * 31, false);
			}
		}
	}

	/** A small lamp on a stone, burning (variant 99: full, and dark). */
	private static void graveLamp(Kit k) {
		if (k.v == 99) {
			k.mat(CommonTiles.ROCK_SALT).bev(-0.15, 0, -0.15, 0.15, 0.1, 0.15, 0.03);
			k.mat(CommonTiles.IRON).box(-0.09, 0.1, -0.09, 0.09, 0.125, 0.09).box(-0.1, 0.36, -0.1, 0.1, 0.38, 0.1).at(0, 0.38, 0).lathe(4, 0.1, 0, 0.02, 0.08, 0, 0.08).end().bow(-0.06, 0.42, 0, 0.06, 0.42, 0, 0, 0.1, 0, 0.008, 5, 3);
			k.mat(CommonTiles.LAMP_DEAD, 0xFFE4ECE4).box(-0.074, 0.125, -0.074, 0.074, 0.36, 0.074, Kit.SIDES);
			return;
		}

		k.mat(CommonTiles.ROCK_SALT).bev(-0.15, 0, -0.15, 0.15, 0.1, 0.15, 0.03);
		k.mat(CommonTiles.IRON).box(-0.09, 0.1, -0.09, 0.09, 0.125, 0.09).box(-0.1, 0.36, -0.1, 0.1, 0.38, 0.1).at(0, 0.38, 0).lathe(4, 0.1, 0, 0.02, 0.08, 0, 0.08).end().bow(-0.06, 0.42, 0, 0.06, 0.42, 0, 0, 0.1, 0, 0.008, 5, 3);
		k.mat(CommonTiles.LAMP_WARM, k.pick(1, 0xFFFFE0B0, 0xFFFFC890, 0xFFFFF0D0)).bright().box(-0.075, 0.125, -0.075, 0.075, 0.36, 0.075, Kit.SIDES).lit();
		k.holo(CommonTiles.GLOW_SPOT, 0xFFC070, 60).both(true).onSouth(-0.55, -0.3, 0.55, 0.8, 0, 0, 0, 1, 1).onEast(-0.55, -0.3, 0.55, 0.8, 0, 0, 0, 1, 1).both(false).lit();
	}

	// --- Trees ------------------------------------------------------------------------------------------

	/** A limb through points (x, y, z, radius each). */
	private static void limb(Kit k, int segments, double... p) {
		for (int i = 0; i + 7 < p.length; i += 4) {
			k.bar(p[i], p[i + 1], p[i + 2], p[i + 4], p[i + 5], p[i + 6], p[i + 3], p[i + 7], segments);
			k.ball(p[i + 4], p[i + 5], p[i + 6], p[i + 7] * 1.02, segments, 3);
		}
	}

	/** A cloud of leaves, flat, drawn out by the wind towards +x. */
	private static void cloud(Kit k, double x, double y, double z, double size, int seed) {
		k.mat(UpperTiles.LEAVES, Kit.shade(0xFFFFFFFF, 0.78 + 0.34 * Noise.hash(seed, k.v, 1, 921))).both(true);
		double w = size;
		double tilt = 0.12 * size;
		k.quad(Kit.p(x - w * 0.8, y + tilt * 0.3, z - w * 0.7), Kit.p(x - w * 0.8, y, z + w * 0.7), Kit.p(x + w, y + tilt, z + w * 0.7), Kit.p(x + w, y + tilt * 1.4, z - w * 0.7), 0, 0, 1, 1);
		k.quad(Kit.p(x - w * 0.6, y + size * 0.3, z - w * 0.45), Kit.p(x - w * 0.6, y + size * 0.26, z + w * 0.5), Kit.p(x + w * 0.8, y + size * 0.36, z + w * 0.5), Kit.p(x + w * 0.8, y + size * 0.4, z - w * 0.45), 1, 1, 0,
				0);

		for (int i = 0; i < 3; i++) {
			double a = (i - 1) * 0.9 + Noise.hash(seed, i, 3, 922) * 0.5;
			double c = Math.cos(a) * w * 0.95;
			double s = Math.sin(a) * w * 0.8;
			double h = size * 0.36;
			k.quad(Kit.p(x - c * 0.8, y + h + 0.1, z - s), Kit.p(x - c * 0.8, y - h * 0.55, z - s), Kit.p(x + c, y - h * 0.4 + tilt, z + s), Kit.p(x + c, y + h + tilt, z + s), 0, 0.05, 1, 0.95);
		}

		k.both(false);
	}

	/** The old tree of the cemetery, 6.5 high, leaning far to +x over the bench, hung with ribbons, floats and small lamps. */
	private static void treeOld(Kit k) {
		k.mat(UpperTiles.BARK).scale(1.2);
		limb(k, 9, 0, 0, 0, 0.62, 0.15, 0.8, 0.05, 0.5, 0.55, 1.8, -0.08, 0.42, 1.25, 2.9, 0.05, 0.36, 2.1, 3.8, 0.2, 0.29, 3.3, 4.6, 0.1, 0.2, 4.6, 5.1, -0.2, 0.12, 5.9, 5.3, -0.1, 0.05);
		limb(k, 7, 1.0, 2.5, 0, 0.26, 1.5, 3.4, -0.9, 0.19, 2.4, 4.3, -1.7, 0.13, 3.9, 4.9, -2.2, 0.06);
		limb(k, 7, 1.7, 3.4, 0.15, 0.24, 2.4, 4.1, 1.2, 0.17, 3.6, 4.7, 2.0, 0.1, 5.0, 5.0, 2.3, 0.05);
		limb(k, 6, 0.4, 1.6, 0, 0.22, 0.3, 2.9, 0.6, 0.16, 1.0, 4.2, 0.9, 0.11, 2.2, 5.3, 0.8, 0.05);
		limb(k, 6, 2.1, 3.8, 0.2, 0.17, 2.7, 4.9, 0.0, 0.11, 3.9, 5.8, -0.3, 0.05);
		limb(k, 5, 0.35, 1.9, -0.1, 0.13, -0.5, 2.7, -0.4, 0.08, -0.8, 3.1, -0.3, 0.03);

		// Roots.
		for (int i = 0; i < 6; i++) {
			double a = i * 1.05 + 0.4;
			limb(k, 5, Math.cos(a) * 0.3, 0.25, Math.sin(a) * 0.3, 0.2, Math.cos(a) * 0.9, 0.08, Math.sin(a) * 0.9, 0.11, Math.cos(a + 0.2) * 1.5, -0.05, Math.sin(a + 0.2) * 1.5, 0.04);
		}

		double[][] clouds = {{4.6, 5.3, -0.2, 1.7}, {5.9, 5.4, 0.1, 1.3}, {3.3, 5.0, 0.3, 1.5}, {3.8, 5.1, -2.2, 1.5}, {2.5, 4.6, -1.7, 1.2}, {5.0, 5.2, 2.2, 1.5}, {3.6, 4.9, 2.0, 1.3}, {2.3, 5.5, 0.8, 1.5}, {1.2, 4.5, 0.9, 1.0},
				{3.9, 6.1, -0.3, 1.6}, {5.1, 5.9, 0.9, 1.3}, {-0.7, 3.2, -0.3, 0.6}};

		for (int i = 0; i < clouds.length; i++) {
			cloud(k, clouds[i][0], clouds[i][1], clouds[i][2], clouds[i][3], i);
		}

		// What hangs in it.
		double[][] hang = {{3.4, 4.5, 0.1}, {2.4, 4.0, 1.3}, {4.4, 4.9, -0.2}, {1.6, 3.4, -0.9}, {4.2, 4.8, 2.1}, {3.3, 4.6, -2.0}, {2.9, 4.2, 1.5}, {5.2, 5.1, -0.1}};

		for (int i = 0; i < hang.length; i++) {
			double x = hang[i][0];
			double y = hang[i][1];
			double z = hang[i][2];

			if (i % 2 == 0) {
				UpperTownModels.ribbons(k, x, y, z, 4, 0.08);
			}

			double l = 0.6 + 0.9 * k.r(60 + i);
			k.mat(CommonTiles.ROPE).bar(x + 0.2, y - l, z, x + 0.2, y, z, 0.009, 0.009, 3).bar(x + 0.2, y, z, x - 0.04, y + 0.04, z, 0.009, 0.009, 3);

			if (i % 3 == 0) {
				k.mat(UpperTiles.FLOAT_LAMP).bright().ball(x + 0.2, y - l - 0.1, z, 0.12, 8, 5).lit();
				k.holo(CommonTiles.GLOW_SPOT, 0xFFC070, 50).both(true).onSouth(x - 0.3, y - l - 0.6, x + 0.7, y - l + 0.4, z, 0, 0, 1, 1).both(false).lit();
			} else {
				k.glass(UpperTiles.GLASS_GREEN, k.pick(70 + i, 0xFFB8E8D8, 0xFFE8C090, 0xFFA8C8E8), 205).ball(x + 0.2, y - l - 0.1, z, 0.11, 8, 5).lit();
			}
		}
	}

	/** Smaller ones, 2.4 to 4 high: every number another; they lean to +x. */
	private static void treeWind(Kit k) {
		double h = 2.3 + 1.6 * k.r(1);
		double lean = 0.7 + 0.9 * k.r(2);
		double z1 = k.r(3, -0.3, 0.3);
		k.mat(UpperTiles.BARK);
		limb(k, 7, 0, 0, 0, 0.2, lean * 0.15, h * 0.35, z1 * 0.6, 0.15, lean * 0.6, h * 0.7, z1, 0.1, lean * 1.5, h * 0.95, z1 * 0.4, 0.04);
		limb(k, 5, lean * 0.2, h * 0.42, z1 * 0.6, 0.1, lean * 0.7, h * 0.7, z1 - 0.7, 0.06, lean * 1.4, h * 0.86, z1 - 1.0, 0.03);
		limb(k, 5, lean * 0.4, h * 0.55, z1 * 0.8, 0.09, lean * 0.8, h * 0.82, z1 + 0.6, 0.05, lean * 1.7, h * 0.9, z1 + 0.9, 0.02);
		double s = 0.75 + 0.35 * k.r(4);
		cloud(k, lean * 1.5, h * 0.98, z1 * 0.4, 1.15 * s, 1);
		cloud(k, lean * 1.35, h * 0.9, z1 - 0.95, 0.95 * s, 2);
		cloud(k, lean * 1.65, h * 0.92, z1 + 0.85, 1.0 * s, 3);
		cloud(k, lean * 0.95, h * 1.02, z1, 0.95 * s, 4);

		if (k.r(5) < 0.5) {
			cloud(k, lean * 2.1, h * 1.08, z1 * 0.2, 0.85 * s, 5);
		}

		for (int i = 0; i < 3; i++) {
			double a = i * 2.1 + k.r(6) * 3;
			k.mat(UpperTiles.BARK).bar(Math.cos(a) * 0.08, 0.12, Math.sin(a) * 0.08, Math.cos(a) * 0.5, -0.04, Math.sin(a) * 0.5, 0.09, 0.03, 5);
		}
	}

	// --- Fields -----------------------------------------------------------------------------------------

	/** Four rows of a field, 2 x 2 blocks, the rows along x. v % 4: 0 ripe grass, 1 young grass, 2 stubble, 3 sea lavender. */
	private static void crop(Kit k) {
		int kind = k.kind(4);
		int tile = new int[] {UpperTiles.GRASS_GOLD, UpperTiles.GRASS_NEW, UpperTiles.STUBBLE, UpperTiles.LAVENDER}[kind];
		double h = new double[] {0.95, 0.7, 0.75, 0.8}[kind];
		k.both(true);

		for (int row = 0; row < 4; row++) {
			double z = -0.75 + row * 0.5;

			for (int i = 0; i < 2; i++) {
				double x0 = -1 + i;
				double hh = h * (0.86 + 0.26 * k.r(row * 2 + i));
				double lean = 0.1 + 0.12 * k.r(20 + row * 2 + i);
				double bend = 0.16 * (k.r(40 + row * 2 + i) - 0.5);
				k.mat(tile, Kit.shade(0xFFFFFFFF, 0.84 + 0.24 * k.r(30 + row * 2 + i)));
				boolean flip = k.r(50 + row * 2 + i) < 0.5;
				k.quad(Kit.p(x0 + lean, hh, z - 0.06 + bend), Kit.p(x0, -0.05, z), Kit.p(x0 + 1, -0.05, z + bend), Kit.p(x0 + 1 + lean, hh, z + 0.06), flip ? 1 : 0, 0, flip ? 0 : 1, 1);
			}
		}

		// Across, so that it is not empty when one looks along the rows.
		if (kind != 2) {
			for (int i = 0; i < 3; i++) {
				double x = -0.7 + i * 0.68;
				k.mat(tile, Kit.shade(0xFFFFFFFF, 0.8 + 0.2 * k.r(60 + i)));
				k.quad(Kit.p(x + 0.14, h * 0.92, -1), Kit.p(x, -0.05, -1), Kit.p(x + 0.05, -0.05, 0), Kit.p(x + 0.18, h * 0.92, 0), 0, 0, 1, 1);
				k.quad(Kit.p(x + 0.2, h * 0.9, 0), Kit.p(x + 0.05, -0.05, 0), Kit.p(x, -0.05, 1), Kit.p(x + 0.12, h * 0.9, 1), 0, 0, 1, 1);
			}
		}

		k.both(false);
	}

	/** Two rows of sea kale, 2 x 2 blocks. */
	private static void cropKale(Kit k) {
		for (int j = 0; j < 6; j++) {
			double x = -0.68 + (j % 3) * 0.68 + 0.1 * (k.r(j) - 0.5);
			double z = j < 3 ? -0.5 : 0.5;

			if (k.r(10 + j) < 0.1) {
				continue;
			}

			k.both(true);
			double size = 0.24 + 0.14 * k.r(20 + j);

			for (int i = 0; i < 7; i++) {
				double a = i * 2.4 + j;
				double q = i < 5 ? 1 : 0.6;
				k.mat(UpperTiles.KALE, Kit.shade(j % 4 == 1 ? 0xFFD8C8DC : 0xFFE0EED8, 0.78 + 0.05 * i));
				double c = Math.cos(a);
				double s = Math.sin(a);
				double w = size * 0.48;
				k.quad(Kit.p(x + c * size * q - s * w, size * (i < 5 ? 0.55 : 1.0), z + s * size * q + c * w), Kit.p(x - s * w * 0.6, 0.0, z + c * w * 0.6), Kit.p(x + s * w * 0.6, 0.0, z - c * w * 0.6),
						Kit.p(x + c * size * q + s * w, size * (i < 5 ? 0.55 : 1.0), z + s * size * q - c * w), 0, 0, 1, 1);
			}

			k.both(false);
		}
	}

	/** Sheaves set up against each other to dry. */
	private static void sheaf(Kit k) {
		for (int i = 0; i < 4; i++) {
			double a = i * Math.PI / 2 + k.r(1);
			double c = Math.cos(a);
			double s = Math.sin(a);
			k.at(c * 0.24, 0, s * 0.24, 0, s * -14, c * 14);
			k.mat(UpperTiles.STRAW, Kit.shade(0xFFFFFFFF, 0.88 + 0.2 * k.r(4 + i))).staves(7, 0.19, 0, 0.12, 0.5, 0.18, 0.8);
			k.mat(CommonTiles.ROPE).hoop(0, 0.5, 0, 0.125, 0.018, 7, 3, 1);
			k.cross(UpperTiles.GRASS_GOLD, 0xFFFFFFFF, 0, 0.66, 0, 0.62, 0.5, 2, 45 * i);
			k.end();
		}
	}

	/** A round stack of hay under a cap of sailcloth, 2.6 high, a ladder at it. */
	private static void hayStack(Kit k) {
		k.mat(UpperTiles.STRAW).lathe(12, 1.12, 0, 1.3, 0.5, 1.34, 1.1, 1.16, 1.7, 0.7, 2.3, 0.18, 2.66, 0.05, 2.7);
		k.mat(CommonTiles.CANVAS_WORN, k.pick(1, 0xFFB8C0A8, 0xFFD8C8A8, 0xFF9AAEA8)).lathe(10, 1.0, 1.98, 0.78, 2.28, 0.26, 2.68, 0, 2.76);
		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < 4; i++) {
			double a = i * Math.PI / 2 + 0.4;
			k.bar(0, 2.76, 0, Math.cos(a) * 1.36, 1.3, Math.sin(a) * 1.36, 0.015, 0.015, 3).mat(CommonTiles.ROCK).rock(Math.cos(a) * 1.4, 1.02, Math.sin(a) * 1.4, 0.13, 0.13, 0.12, i, false).mat(CommonTiles.ROPE);
		}

		k.mat(CommonTiles.WOOD_GREY).post(0, 0, 2.6, 3.2, 0.04, 0.03, 5);
		k.cross(UpperTiles.STUBBLE, 0xFFFFFFFF, 1.2, 0, 0.6, 1.1, 0.8, 2, 20).cross(UpperTiles.STUBBLE, 0xFFFFFFFF, -1.1, 0, -0.7, 1.1, 0.8, 2, 70);
	}

	private static void hayBale(Kit k) {
		k.at(0, 0, 0, k.r(1, -5, 5));
		k.mat(UpperTiles.STRAW, Kit.shade(0xFFFFFFFF, 0.88 + 0.2 * k.r(2))).bev(-0.55, 0, -0.42, 0.55, 0.82, 0.42, 0.06);
		k.mat(CommonTiles.ROPE).box(-0.27, -0.005, -0.435, -0.23, 0.835, 0.435).box(0.23, -0.005, -0.435, 0.27, 0.835, 0.435);
		k.end();
	}

	/** Kelp straps over a bar: {@code n} tiles from x0 to x1. */
	private static void straps(Kit k, double x0, double x1, double y, double z, double length, int seed) {
		int n = Math.max(1, (int) Math.round((x1 - x0) / 0.8));
		k.both(true);

		for (int i = 0; i < n; i++) {
			double a = x0 + (x1 - x0) * i / n;
			double b = x0 + (x1 - x0) * (i + 1) / n;
			float r = Noise.hash(seed, i, k.v, 931);

			if (r < 0.1) {
				continue;
			}

			double l = length * (0.75 + 0.35 * Noise.hash(seed, i, k.v, 932));
			double out = 0.08 + 0.1 * Noise.hash(seed, i, k.v, 933);
			k.mat(UpperTiles.KELP_DRY, Kit.shade(r < 0.4 ? 0xFFF0DCB8 : r < 0.7 ? 0xFFD8E0C0 : 0xFFFFFFFF, 0.85 + 0.25 * r));
			boolean flip = r > 0.5;

			for (int s = -1; s <= 1; s += 2) {
				k.quad(Kit.p(a, y, z), Kit.p(a, y - l, z + s * out), Kit.p(b, y - l * 0.95, z + s * out * 0.7), Kit.p(b, y, z), flip ? 1 : 0, 0, flip ? 0 : 1, 1);
			}
		}

		k.both(false);
	}

	/** A drying rack for kelp, 4.4 wide, 3 high. */
	private static void kelpRack(Kit k) {
		k.mat(CommonTiles.WOOD_GREY);

		for (int s = -1; s <= 1; s += 2) {
			k.bar(s * 2.0, 0, 0, s * 2.02, 3.0, 0, 0.09, 0.07, 6).beam(s * 2.0, 1.3, 0, s * 2.0, 0, 0.7, 0.07, 0.07).beam(s * 2.0, 1.3, 0, s * 2.0, 0, -0.7, 0.07, 0.07);
			k.beam(s * 2.0, 2.55, -0.42, s * 2.0, 2.55, 0.42, 0.08, 0.08);
		}

		for (int i = -1; i <= 1; i++) {
			double y = i == 0 ? 2.9 : 2.62;
			k.mat(CommonTiles.WOOD_GREY).bar(-2.3, y, i * 0.36, 2.3, y - 0.03, i * 0.36, 0.045, 0.04, 6);
			straps(k, -1.9, 1.9, y + 0.05, i * 0.36, i == 0 ? 1.7 : 1.9, i + 3);
		}

		k.mat(CommonTiles.ROPE).bar(-2.02, 2.95, 0, -2.75, 0, 0, 0.014, 0.014, 3).bar(2.02, 2.95, 0, 2.75, 0, 0, 0.014, 0.014, 3);
	}

	/** Kelp on a line under a ceiling or an eave, 2 wide (foot: the cell under it). */
	private static void kelpLine(Kit k) {
		k.mat(CommonTiles.WOOD_GREY).bar(-1.0, 0.9, 0, 1.0, 0.9, 0, 0.035, 0.035, 5);
		straps(k, -0.95, 0.95, 0.93, 0, 1.35, 5);
	}

	/** A dry stone wall along x, 1 high, 0.6 thick, with stones on edge along its top. */
	private static void drystone(Kit k, int length, boolean fallen) {
		double half = length / 2.0;
		// How far the uppermost course is still there.
		double kept = -half;

		for (int course = 0; course < 4; course++) {
			double y0 = course * 0.205 - 0.03;
			double h = 0.215;
			double thick = 0.31 - course * 0.022;
			double x = -half - 0.02;
			int i = 0;

			while (x < half - 0.02) {
				float r = Noise.hash(course * 31 + i, k.v, 1, 941);
				double w = 0.28 + 0.36 * r;
				double x1 = Math.min(half + 0.02, x + w);

				if (half - x1 < 0.16) {
					x1 = half + 0.02;
				}

				boolean gone = fallen && (x + x1) / 2 > 0.15 - course * 0.32 && (x + x1) / 2 < 0.98 - 0.02 * course;

				if (!gone) {
					kept = course == 3 ? x1 : kept;
					// (The lowest ones reach down to the ground, where it falls away.)
					double foot = course > 0 ? 0.0 : Math.max(-0.6, Math.min(0.0, Math.min(k.ground(x + 0.02, 0), k.ground(x1 - 0.02, 0))));
					double in = 0.045 * Noise.hash(course * 31 + i, k.v, 2, 941);
					k.mat(i % 3 == 0 ? CommonTiles.ROCK_SALT : CommonTiles.ROCK, Kit.shade(0xFFFFF6EA, 0.76 + 0.34 * Noise.hash(course * 31 + i, k.v, 3, 941)));
					k.box(x + 0.008, y0 + foot, -thick + in, x1 - 0.008, y0 + h - 0.012 * r, thick - in * 0.8, Kit.ALL & ~Kit.DOWN);
				}

				x = x1;
				i++;
			}
		}

		double x = -half;
		int i = 0;

		while (x < half - 0.05) {
			float r = Noise.hash(i, k.v, 4, 941);
			double w = 0.13 + 0.1 * r;

			if (x + w / 2 < kept) {
				k.mat(CommonTiles.ROCK, Kit.shade(0xFFF4EADC, 0.8 + 0.34 * Noise.hash(i, k.v, 5, 941)));
				k.at(x + w / 2, 0.78, 0, 0, 0, 16 * (r - 0.3)).box(-w / 2 + 0.01, 0, -0.2 - 0.05 * r, w / 2 - 0.01, 0.19 + 0.08 * r, 0.21, Kit.STAND).end();
			}

			x += w;
			i++;
		}

		if (fallen) {
			for (int j = 0; j < 9; j++) {
				k.mat(CommonTiles.ROCK, Kit.shade(0xFFFFF6EA, 0.8 + 0.3 * k.r(80 + j))).rock(k.r(60 + j, 0.0, 1.0), k.low(k.r(60 + j, 0.0, 1.0), k.r(70 + j, -0.1, 0.95), 0.12), k.r(70 + j, -0.1, 0.95), 0.16 + 0.08 * k.r(j), 0.14, 0.15, j, true);
			}
		}

		if (k.r(90) < 0.5 && !fallen) {
			k.spot(CommonTiles.LICHEN, 0xFFFFFFFF, k.r(91, -half + 0.4, half - 0.4), 0.84, 0, 0.5);
		}

		double left = k.r(92, -half + 0.3, half - 0.3);
		double right = k.r(93, -half + 0.3, half - 0.3);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, left, k.low(left, 0.36, 0.2), 0.36, 0.5, 0.4, 2, 10).cross(CommonTiles.TUFT, 0xFFF0E8D0, right, k.low(right, -0.36, 0.2), -0.36, 0.45, 0.36, 2, 60);
	}

	/** Steps over a wall that runs along x: two boards on each side, a post to hold on to. */
	private static void stile(Kit k) {
		k.mat(CommonTiles.BOARD_GREY);

		for (int s = -1; s <= 1; s += 2) {
			k.board(-0.5, 0.29, s * 0.78 - 0.15, 0.5, 0.35, s * 0.78 + 0.15).board(-0.5, 0.64, s * 0.46 - 0.15, 0.5, 0.7, s * 0.46 + 0.15);
			double foot = Math.min(0, Math.max(-0.6, k.low(0, s * 0.78, 0.4)));
			k.mat(CommonTiles.WOOD_GREY).box(-0.38, foot, s * 0.78 - 0.08, -0.26, 0.29, s * 0.78 + 0.08).box(0.26, foot, s * 0.78 - 0.08, 0.38, 0.29, s * 0.78 + 0.08).box(-0.38, 0, s * 0.46 - 0.08, -0.26, 0.64, s * 0.46 + 0.08)
					.box(0.26, 0, s * 0.46 - 0.08, 0.38, 0.64, s * 0.46 + 0.08);
			k.mat(CommonTiles.BOARD_GREY);
		}

		k.board(-0.5, 0.94, -0.28, 0.5, 1.0, 0.28);
		k.mat(CommonTiles.WOOD_GREY).bar(0.56, 0, 0.35, 0.56, 1.9, 0.33, 0.06, 0.045, 6);
		k.mat(CommonTiles.ROCK);

		for (int i = 0; i < 6; i++) {
			k.b.colour(Kit.shade(0xFFFFF0E0, 0.8 + 0.3 * k.r(i)));
			k.box(-0.5 + (i % 3) * 0.33, (i / 3) * 0.46, -0.2, -0.19 + (i % 3) * 0.33, 0.45 + (i / 3) * 0.46, 0.2, Kit.SIDES);
		}

		UpperTownModels.ribbons(k, 0.56, 1.8, 0.33, 2, 0.04);
	}

	// --- The yard --------------------------------------------------------------------------------------

	private static void trough(Kit k) {
		k.mat(HarbourTiles.CLINKER_TAR).box(-0.95, 0.12, -0.35, 0.95, 0.55, -0.28).box(-0.95, 0.12, 0.28, 0.95, 0.55, 0.35).box(-0.95, 0.12, -0.28, -0.88, 0.55, 0.28).box(0.88, 0.12, -0.28, 0.95, 0.55, 0.28).box(-0.9, 0.12, -0.3, 0.9,
				0.18, 0.3);
		k.mat(CommonTiles.WATER_DARK).box(-0.88, 0.2, -0.28, 0.88, 0.44, 0.28, Kit.UP);
		k.mat(CommonTiles.WOOD_GREY).box(-0.72, 0, -0.4, -0.58, 0.12, 0.4).box(0.58, 0, -0.4, 0.72, 0.12, 0.4);
		k.mat(CommonTiles.IRON).box(-0.62, 0.1, -0.365, -0.56, 0.56, 0.365).box(0.56, 0.1, -0.365, 0.62, 0.56, 0.365);
		k.spot(CommonTiles.DIRT, 0xFFB8A890, 0.4, 0.012, 0.55, 1.1);
	}

	private static void feedRack(Kit k) {
		k.mat(CommonTiles.WOOD_GREY);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * 0.92, 0, -0.32, s * 0.92, 1.2, 0.2, 0.08, 0.08).beam(s * 0.92, 0, 0.32, s * 0.92, 1.2, -0.2, 0.08, 0.08);
			k.beam(-1.0, 1.18, s * 0.34, 1.0, 1.18, s * 0.34, 0.07, 0.07);

			for (int i = 0; i < 7; i++) {
				k.bar(-0.8 + i * 0.267, 0.5, 0, -0.8 + i * 0.267, 1.16, s * 0.33, 0.018, 0.018, 4);
			}
		}

		k.beam(-0.95, 0.48, 0, 0.95, 0.48, 0, 0.08, 0.08);
		k.mat(UpperTiles.STRAW).at(0, 0.62, 0).heap(0, 0, 0, 0.8, 0.66, 0.26, 4, 0.5).end();
		k.cross(UpperTiles.GRASS_GOLD, 0xFFFFFFFF, 0.3, 0.8, 0, 0.9, 0.6, 2, 20).cross(UpperTiles.GRASS_GOLD, 0xFFF0E0C0, -0.4, 0.78, 0, 0.8, 0.56, 2, 70);
	}

	/** A field guard: an old diver's suit on a cross, a helmet for a head. */
	private static void scarecrow(Kit k) {
		k.mat(CommonTiles.WOOD_GREY).at(0, 0, 0, 0, 0, k.r(1, -5, 5)).bar(0, 0, 0, 0, 1.7, 0, 0.05, 0.045, 6).beam(-0.85, 1.38, 0, 0.85, 1.42, 0, 0.06, 0.06);
		k.mat(CommonTiles.CANVAS_WORN, 0xFFC8A878).lathe(9, 0.3, 0.62, 0.26, 0.9, 0.29, 1.25, 0.24, 1.46, 0.1, 1.54);
		k.bar(-0.24, 1.4, 0, -0.78, 1.4, 0, 0.1, 0.08, 7).bar(0.24, 1.42, 0, 0.78, 1.42, 0, 0.1, 0.08, 7);
		k.b.colour(0xFFA88C68);
		k.surface(9, 1, (a, b) -> Kit.p(Math.cos(-a * Math.PI * 2) * (0.29 + 0.06 * b), 0.66 - 0.4 * b * (Math.round(a * 9) % 2 == 0 ? 1 : 0.7), Math.sin(-a * Math.PI * 2) * (0.29 + 0.06 * b)));
		k.mat(CommonTiles.LEATHER).box(-0.31, 0.98, -0.3, 0.31, 1.05, 0.3, Kit.SIDES);
		k.mat(HarbourTiles.BRONZE).latheAt(0, 1.5, 0, 10, 0.2, 0, 0.24, 0.04, 0.2, 0.08).ball(0, 1.76, 0, 0.23, 10, 6).hoop(0, 1.76, 0.2, 0.11, 0.025, 10, 4, 2);
		k.mat(CommonTiles.PAINT, 0xFF1E2A2C).at(0, 1.76, 0.222, 0, 90, 0).disc(0, 0, 0, 0.105, 8, true).end();
		k.mat(CommonTiles.ROPE).bar(-0.7, 1.36, 0, -0.7, 0.96, 0.02, 0.008, 0.008, 3).bar(0.68, 1.38, 0, 0.68, 1.02, 0.02, 0.008, 0.008, 3);
		k.mat(CommonTiles.SHELL).ball(-0.7, 0.9, 0.02, 0.07, 6, 4).ball(0.68, 0.96, 0.02, 0.08, 6, 4);
		UpperTownModels.ribbons(k, 0.8, 1.36, 0, 2, 0.05);
		k.end();
	}

	/** The upper part of a wind mill: four legs that meet, ties, a ladder, a head plate; 5 high. The wheel's hub: 0.75 before it, 5.75 up. */
	private static void millMast(Kit k) {
		k.mat(CommonTiles.WOOD_TAR, 0xFFF0E4D0);
		double[][] c = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};

		for (double[] q : c) {
			k.beam(q[0] * 0.36, 0, q[1] * 0.36, q[0] * 0.11, 4.95, q[1] * 0.11, 0.12, 0.12);
		}

		for (int i = 0; i < 5; i++) {
			double y0 = 0.15 + i * 0.95;
			double y1 = y0 + 0.95;
			double r0 = 0.36 - 0.05 * y0;
			double r1 = 0.36 - 0.05 * y1;

			for (int s = 0; s < 4; s++) {
				double[] a = c[s];
				double[] b = c[(s + 1) % 4];
				boolean up = (i + s) % 2 == 0;
				k.beam(a[0] * (up ? r0 : r1), up ? y0 : y1, a[1] * (up ? r0 : r1), b[0] * (up ? r1 : r0), up ? y1 : y0, b[1] * (up ? r1 : r0), 0.05, 0.05);
				k.beam(a[0] * r1, y1, a[1] * r1, b[0] * r1, y1, b[1] * r1, 0.06, 0.06);
			}
		}

		k.mat(CommonTiles.IRON).lathe(10, 0.24, 4.92, 0.24, 5.02, 0.13, 5.03, 0.13, 5.12);
		k.mat(CommonTiles.RUST).bar(0, 0, 0, 0, 5, 0, 0.035, 0.035, 5).box(-0.44, 0, -0.44, 0.44, 0.1, 0.44);
		k.mat(CommonTiles.WOOD_GREY).beam(-0.12, 0, -0.52, -0.12, 4.7, -0.2, 0.05, 0.05).beam(0.12, 0, -0.52, 0.12, 4.7, -0.2, 0.05, 0.05);

		for (int i = 0; i < 13; i++) {
			double y = 0.3 + i * 0.34;
			double z = -0.52 + 0.068 * y;
			k.box(-0.13, y, z - 0.02, 0.13, y + 0.035, z + 0.02);
		}
	}

	/** A cart with a load of hay, its shafts on the ground (to +z). */
	private static void cartHay(Kit k) {
		k.mat(CommonTiles.WOOD_GREY).board(-0.75, 0.62, -1.15, 0.75, 0.7, 1.05).beam(-0.62, 0.62, 0.9, -0.5, 0.05, 2.6, 0.08, 0.08).beam(0.62, 0.62, 0.9, 0.5, 0.05, 2.6, 0.08, 0.08);
		k.mat(CommonTiles.WOOD_PAINTED, k.pick(1, Kit.TEAL, Kit.RED, Kit.OCHRE)).box(-0.8, 0.7, -1.15, -0.74, 1.0, 1.05).box(0.74, 0.7, -1.15, 0.8, 1.0, 1.05).box(-0.75, 0.7, -1.18, 0.75, 1.0, -1.12);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.WOOD_BROWN).hoop(s * 0.92, 0.56, -0.1, 0.52, 0.05, 14, 5, 0);

			for (int i = 0; i < 4; i++) {
				double a = Math.PI * i / 4;
				k.bar(s * 0.92, 0.56 - Math.sin(a) * 0.5, -0.1 - Math.cos(a) * 0.5, s * 0.92, 0.56 + Math.sin(a) * 0.5, -0.1 + Math.cos(a) * 0.5, 0.025, 0.025, 4);
			}

			k.mat(CommonTiles.IRON).bar(s * 0.8, 0.56, -0.1, s * 1.02, 0.56, -0.1, 0.08, 0.06, 7);
		}

		k.mat(UpperTiles.STRAW).at(0, 0.72, -0.05).heap(0, 0, 0, 0.98, 1.15, 1.25, 7, 0.4).end();
		k.cross(UpperTiles.GRASS_GOLD, 0xFFFFFFFF, 0.2, 1.55, -0.2, 1.1, 0.5, 2, 20).cross(UpperTiles.GRASS_GOLD, 0xFFF0E0C0, -0.4, 1.3, 0.5, 1.0, 0.5, 2, 70);
		k.mat(CommonTiles.WOOD_GREY).bar(0.5, 1.2, 0.3, 1.1, 2.2, 0.5, 0.022, 0.022, 5);
		k.mat(CommonTiles.ROPE).tube(0.018, 4, false, -0.8, 0.95, 0.3, -0.7, 1.5, 0.3, 0, 1.92, 0.25, 0.7, 1.5, 0.3, 0.8, 0.95, 0.3);
	}

	/** A plough made of an anchor. */
	private static void plough(Kit k) {
		k.mat(CommonTiles.WOOD_GREY).beam(0, 0.5, -0.5, 0, 0.42, 1.3, 0.1, 0.1).bar(-0.05, 0.45, -0.4, -0.32, 1.0, -1.1, 0.035, 0.03, 5).bar(0.05, 0.45, -0.4, 0.32, 1.0, -1.1, 0.035, 0.03, 5).bar(-0.3, 0.92, -1.02, 0.3, 0.92, -1.02, 0.025,
				0.025, 5);
		k.mat(CommonTiles.RUST).beam(0, 0.5, -0.1, 0, 0.0, 0.25, 0.09, 0.12).beam(0, 0.06, 0.2, -0.3, 0.16, -0.25, 0.3, 0.05).beam(0, 0.06, 0.2, 0.3, 0.16, -0.25, 0.3, 0.05);
		k.mat(CommonTiles.WOOD_BROWN).hoop(0, 0.22, 1.1, 0.22, 0.03, 10, 4, 0);
		k.mat(CommonTiles.DIRT).heap(0, 0, 0.25, 0.4, 0.1, 0.4, 3, 0.4);
	}

	/** Grass hanging over the edge of a turf roof, 2 wide: the foot is the cell before the edge. */
	private static void turfEdge(Kit k) {
		k.both(true);

		for (int i = 0; i < 2; i++) {
			double x = -1 + i;
			double l = 0.62 + 0.3 * k.r(i);
			boolean flip = k.r(5 + i) < 0.5;
			k.mat(UpperTiles.TURF_FRINGE, Kit.shade(0xFFFFFFFF, 0.88 + 0.2 * k.r(3 + i)));
			k.quad(Kit.p(x, 1.04, -0.5), Kit.p(x, 1.04 - l, -0.4), Kit.p(x + 1, 1.04 - l, -0.42), Kit.p(x + 1, 1.04, -0.5), flip ? 1 : 0, 0, flip ? 0 : 1, 1);
		}

		k.both(false);

		if (k.r(9) < 0.35) {
			k.cross(k.r(10) < 0.5 ? UpperTiles.LAVENDER : CommonTiles.TUFT, 0xFFFFFFFF, k.r(11, -0.7, 0.7), 1.0, -0.75, 0.5, 0.42, 2, 30);
		}
	}

	// --- Old stones -------------------------------------------------------------------------------------

	/** A standing stone, 1.9 high, with the ring of seven cut into its front (v % 2: 1 without). */
	private static void starStone(Kit k) {
		int seed = k.v;
		k.at(0, 0, 0, 0, 0, k.r(1, -5, 5));
		k.mat(CommonTiles.ROCK);
		int n = 10;
		k.surface(n, 5, (a, b) -> {
			int i = Math.round(a * n) % n;
			int j = Math.round(b * 5);
			double lon = -Math.PI * 2 * i / n;
			double y = 1.95 * (1 - b);
			double r = (j == 0 ? 0.25 : 1.0 - 0.18 * (1 - b)) * (0.94 + 0.12 * Noise.hash(i, 3, seed, 951));
			return Kit.p(Math.cos(lon) * 0.56 * r, y + (j == 0 ? -0.05 : 0), Math.sin(lon) * 0.24 * r);
		});

		if (k.kind(2) == 0) {
			k.mat(UpperTiles.STAR_SEVEN).onSouth(-0.38, 0.75, 0.38, 1.55, 0.243, 0, 0, 1, 1);
		}

		k.end();
		k.spot(CommonTiles.LICHEN, 0xFFFFFFFF, 0.3, 0.012, 0.5, 0.9);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.6, 0, 0.2, 0.5, 0.45, 2, 10).cross(CommonTiles.TUFT, 0xFFF0E8D0, -0.55, 0, -0.15, 0.5, 0.4, 2, 50);
	}

	/** A basin of stones that catches the dew, water in it. */
	private static void dewBasin(Kit k) {
		k.mat(CommonTiles.ROCK_SALT).lathe(12, 0.72, 0, 0.8, 0.1, 0.78, 0.62, 0.72, 0.7, 0.6, 0.66, 0.56, 0.4);
		k.mat(CommonTiles.WATER_DARK).disc(0, 0.56, 0, 0.62, 12, true);
		k.mat(CommonTiles.LICHEN).both(true).onSouth(-0.4, 0.1, 0.2, 0.6, 0.8, 0, 0, 1, 1).both(false);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.8, 0, 0.3, 0.5, 0.42, 2, 10);
	}

	/** A field gate of driftwood, 2 wide, shut. */
	private static void gateField(Kit k) {
		k.mat(CommonTiles.WOOD_GREY).box(-1.0, 0.05, -0.05, -0.9, 1.1, 0.05).box(0.9, 0.05, -0.05, 1.0, 1.1, 0.05);

		for (int i = 0; i < 4; i++) {
			k.board(-0.95, 0.18 + i * 0.24, 0.0, 0.95, 0.27 + i * 0.24, 0.04);
		}

		k.beam(-0.92, 0.12, 0.06, 0.92, 1.05, 0.06, 0.04, 0.09);
		k.mat(CommonTiles.IRON).box(0.82, 0.62, -0.08, 1.04, 0.67, 0.09);
	}
}
