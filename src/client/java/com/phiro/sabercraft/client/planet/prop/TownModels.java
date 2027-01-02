package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.TechTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.prop.TownProps;

/** Phase 34: the shapes of {@link TownProps} (the bones and sails are in {@link TownBones}). */
final class TownModels {
	private static final int BRICK = 0xFFC58A68;
	private static final int[] GLAZES = {0xFF6E9A8E, 0xFFC9794E, 0xFFE4D8BE, 0xFF5E7E9A, 0xFFB8A05A, 0xFF9A5E4A};

	private TownModels() {
	}

	static void init() {
		PropModels.add("boat_bar", Kit.of(TownModels::boatBar));
		PropModels.add("ship_plate", Kit.of(TownModels::shipPlate));
		PropModels.add("cold_tea", Kit.of(TownModels::coldTea));
		PropModels.add("two_glasses", Kit.of(TownModels::twoGlasses));
		PropModels.add("spy_receiver", Kit.of(TownModels::receiver));
		PropModels.add("holo_anchor", Kit.of(TownModels::holoAnchor));
		PropModels.add("bell_great", Kit.of(TownModels::bellGreat));
		PropModels.add("well_pulley", Kit.of(TownModels::wellPulley));
		PropModels.add("bell_great_fallen", Kit.of(TownModels::bellFallen));
		PropModels.add("clock_great", Kit.of(TownModels::clockGreat));
		PropModels.add("gears_wall", Kit.of(TownModels::gearsWall));
		PropModels.add("kiln", Kit.of(TownModels::kiln));
		PropModels.add("potter_wheel", Kit.of(TownModels::potterWheel));
		PropModels.add("pots", Kit.of(TownModels::pots));
		PropModels.add("pot_shelf", Kit.of(TownModels::potShelf));
		PropModels.add("telescope", Kit.of(TownModels::telescope));
		PropModels.add("ship_wheel", Kit.of(TownModels::shipWheel));
		PropModels.add("ship_model", Kit.of(TownModels::shipModel));
		PropModels.add("wheel_chandelier", Kit.of(TownModels::chandelier));
		PropModels.add("door_cords", Kit.of(TownModels::doorCords));
		PropModels.add("nest_boxes", Kit.of(TownModels::nestBoxes));
		PropModels.add("barricade", Kit.of(TownModels::barricade));
		PropModels.add("stall_burnt", Kit.of(TownModels::stallBurnt));
		PropModels.add("cat_corner", Kit.of(TownModels::catCorner));
		PropModels.add("booth_back", Kit.of(TownModels::boothBack));
	}

	// --- The cantina ---------------------------------------------------------------------------------

	private static double barRail(double t) {
		double f = Math.max(0.0, (t - 0.8) / 0.2);
		return 1.0 + 0.85 * f * f;
	}

	/** The bar's hull: t from the stern to the stem, s from the keel to the gunwale. */
	private static Vector3f hull(double t, double s, int side, double in) {
		double a = s * Math.PI / 2;
		double w = Math.max(0.0, TownProps.barHalf(t) - in);
		double keel = 0.02 + in + (t > 0.72 ? 0.5 * Math.pow((t - 0.72) / 0.28, 2) : 0.0);
		double r = barRail(t);
		double x = w * Math.pow(Math.sin(a), 0.6) * (0.9 + 0.1 * s);
		double y = keel + (r - keel) * (1 - Math.pow(Math.cos(a), 0.85));
		double z = (t - 0.5) * TownProps.BAR_LONG + (s - 1) * 0.75 * Math.pow(Math.max(0.0, (t - 0.6) / 0.4), 2);
		return Kit.p(side * x, y, z - (t > 0.92 ? in : 0));
	}

	/** The name plate of a ship that is gone: riveted sheet on two hooks, a strip of cloth tape right over the name, so that only the edges of the letters look out. */
	private static void shipPlate(Kit k) {
		k.mat(CommonTiles.STEEL, 0xFFC8B088).bev(-0.49, 0, 0.012, 0.49, 0.3, 0.04, 0.012);
		k.mat(CommonTiles.PAINT, 0xFF8C3E30).box(-0.45, 0.04, 0.04, 0.45, 0.26, 0.046, Kit.SOUTH);

		for (int i = 0; i < 4; i++) {
			double x = i % 2 == 0 ? -0.478 : 0.46;
			double y = i < 2 ? 0.014 : 0.268;
			k.mat(CommonTiles.STEEL, 0xFFF0E0B8).box(x, y, 0.04, x + 0.018, y + 0.018, 0.05);
		}

		// The letters: what is left of them above and below the tape.
		for (int i = 0; i < 12; i++) {
			double x = -0.41 + i * 0.07;
			k.mat(CommonTiles.PAINT, 0xFFF0E0B8).box(x, 0.06, 0.046, x + 0.026 + 0.026 * k.r(i), 0.24, 0.05, Kit.SOUTH);
		}

		k.at(0, 0.15, 0.052, 0, 0, 1.6).mat(CommonTiles.CANVAS, 0xFFB8B0A0).box(-0.45, -0.056, 0, 0.42, 0.052, 0.006).end();
		k.at(0.08, 0.142, 0.058, 0, 0, -2.4).mat(CommonTiles.CANVAS, 0xFFC8C0AC).box(-0.28, -0.046, 0, 0.38, 0.05, 0.005).end();

		// The hooks it hangs from.
		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.STEEL, 0xFF6C6458).bar(s * 0.36, 0.29, 0.026, s * 0.36, 0.39, 0.0, 0.009, 0.009, 4);
		}
	}

	/** A full glass and beside it an empty one, turned upside down. */
	private static void twoGlasses(Kit k) {
		k.mat(CommonTiles.STEEL, 0xFFC4D8DC).latheAt(-0.075, 0, 0.0, 10, 0.03, 0, 0.034, 0.004, 0.041, 0.115, 0.037, 0.115);
		k.mat(CommonTiles.WATER_DARK, 0xFFE0A048).disc(-0.075, 0.1, 0.0, 0.037, 10, true);
		k.mat(CommonTiles.STEEL, 0xFFC4D8DC).latheAt(0.075, 0, 0.02, 10, 0.041, 0, 0.034, 0.111, 0.03, 0.115, 0, 0.115);
	}

	/** A small receiver somebody built herself, and at the edge of the table a bird, scratched into the wood a moment ago: the shavings still lie there. */
	private static void receiver(Kit k) {
		k.mat(CommonTiles.PAINT, 0xFF4A5250).bev(-0.09, 0, -0.055, 0.09, 0.05, 0.055, 0.008);
		k.mat(CommonTiles.STEEL, 0xFFB8BCB8).box(-0.07, 0.05, -0.035, 0.0, 0.056, 0.035).latheAt(0.05, 0.05, 0.02, 8, 0.016, 0, 0.016, 0.014, 0, 0.014);
		k.mat(CommonTiles.STEEL, 0xFFD8D8D0).bar(0.075, 0.05, -0.04, 0.12, 0.27, -0.07, 0.004, 0.003, 4);
		k.mat(CommonTiles.PAINT, 0xFFFFB040).box(0.03, 0.05, -0.02, 0.042, 0.06, -0.008);

		// The bird: two strokes for the wings, one for the body; pale, fresh wood.
		k.at(0.0, 0.003, 0.2).mat(CommonTiles.PAINT, 0xFFF0D8A8);
		k.bar(-0.055, 0, -0.02, -0.02, 0, -0.035, 0.0035, 0.0035, 3).bar(-0.02, 0, -0.035, 0.0, 0, 0.0, 0.0035, 0.0035, 3);
		k.bar(0.055, 0, -0.02, 0.02, 0, -0.035, 0.0035, 0.0035, 3).bar(0.02, 0, -0.035, 0.0, 0, 0.0, 0.0035, 0.0035, 3).bar(0.0, 0, 0.0, 0.0, 0, 0.03, 0.0035, 0.0035, 3);

		for (int i = 0; i < 7; i++) {
			k.at(k.r(i, -0.09, 0.09), 0.002, k.r(i + 9, -0.05, 0.05), k.r(i + 20, 0, 360)).box(-0.012, 0, -0.003, 0.012, 0.004, 0.003).end();
		}

		k.end();
	}

	/** Three mugs of tea that went cold half full, on a desk. */
	private static void coldTea(Kit k) {
		double[][] at = {{-0.13, 0.05}, {0.02, -0.08}, {0.15, 0.06}};

		for (int i = 0; i < at.length; i++) {
			HomeKitchen.cup(k, at[i][0], 0, at[i][1], 1 + i * 2, true);
			k.mat(CommonTiles.WATER_DARK, 0xFFA07040).disc(at[i][0], 0.05, at[i][1], 0.034, 8, true);
		}
	}

	/** A fishing boat that carries a bar round its gunwale; whoever pours stands in it and gets in over the stern. Its mast holds the bottles. */
	private static void boatBar(Kit k) {
		int paint = Kit.TEAL;

		for (int side = -1; side <= 1; side += 2) {
			int g = side;
			boolean flip = side > 0;
			k.mat(HarbourTiles.CLINKER_TAR).surface(16, 4, (a, b) -> hull(flip ? 1 - a : a, 0.62 - 0.62 * b, g, 0));
			k.mat(HarbourTiles.CLINKER, paint).surface(16, 3, (a, b) -> hull(flip ? 1 - a : a, 1 - 0.38 * b, g, 0));
			k.mat(CommonTiles.WOOD_PAINTED, Kit.OCHRE).surface(16, 1, (a, b) -> {
				Vector3f p = hull(flip ? 1 - a : a, 1 - 0.09 * b, g, -0.025);
				return p.add(0, 0.01F, 0);
			});
			k.mat(HarbourTiles.HULL_INSIDE, 0xFFE8DCC8).surface(14, 3, (a, b) -> hull(flip ? a : 1 - a, 1 - b, g, 0.06));
			// The worktop: thick boards that follow the line.
			double end = TownProps.BAR_END;
			int n = 12;

			for (int i = 0; i < n; i++) {
				int at = i;
				double t0 = 0.0 + end * at / n;
				double t1 = 0.0 + end * (at + 1) / n;
				double o0 = TownProps.barHalf(t0) + 0.1;
				double o1 = TownProps.barHalf(t1) + 0.1;
				double z0 = (t0 - 0.5) * TownProps.BAR_LONG;
				double z1 = (t1 - 0.5) * TownProps.BAR_LONG;
				double w = 0.56;
				k.mat(HomeTiles.TABLE_TOP, Kit.shade(0xFFD8A878, 0.92 + 0.14 * k.r(at + side * 20 + 40)));
				Vector3f a = Kit.p(g * o0, 1.08, z0);
				Vector3f b = Kit.p(g * o1, 1.08, z1);
				Vector3f c = Kit.p(g * (o1 - w), 1.08, z1);
				Vector3f d = Kit.p(g * (o0 - w), 1.08, z0);

				if (g > 0) {
					k.quad(b, a, d, c, 0, 0, 0.62, 0.7).quad(Kit.p(o0, 1.08, z0), Kit.p(o0, 1.0, z0), Kit.p(o0, 1.0, z0), Kit.p(o0, 1.08, z0), 0, 0, 1, 0.1);
				} else {
					k.quad(a, b, c, d, 0, 0, 0.62, 0.7);
				}

				// Edges and underside.
				edge(k, a, b, g);
				edge(k, d, c, -g);
				Vector3f down = Kit.p(0, -0.07, 0);
				Vector3f a2 = new Vector3f(a).add(down);
				Vector3f b2 = new Vector3f(b).add(down);
				Vector3f c2 = new Vector3f(c).add(down);
				Vector3f d2 = new Vector3f(d).add(down);

				if (g > 0) {
					k.quad(a2, b2, c2, d2, 0, 0, 0.62, 0.5);
				} else {
					k.quad(b2, a2, d2, c2, 0, 0, 0.62, 0.5);
				}

				if (i % 2 == 0) {
					// The rail for the feet, on brackets.
					k.mat(CommonTiles.STEEL, 0xFFE8C070);
					k.bar(g * (o0 + 0.02), 0.2, z0, g * (o1 + 0.02), 0.2, z1, 0.022, 0.022, 5);
					k.bar(g * (o0 + 0.02), 0.2, z0, g * 0.96, 0.12, z0, 0.016, 0.016, 4);
				} else {
					k.mat(CommonTiles.STEEL, 0xFFE8C070).bar(g * (o0 + 0.02), 0.2, z0, g * (o1 + 0.02), 0.2, z1, 0.022, 0.022, 5);
				}
			}

			// The bow's rail over the worktop's end.
			k.mat(CommonTiles.WOOD_PAINTED, Kit.OCHRE);

			for (int i = 0; i < 5; i++) {
				Vector3f p = hull(0.82 + 0.18 * i / 5, 1, g, 0);
				Vector3f q = hull(0.82 + 0.18 * (i + 1) / 5, 1, g, 0);
				k.beam(p.x, p.y + 0.02, p.z, q.x, q.y + 0.02, q.z, 0.11, 0.09);
			}

			// The eye every boat has here.
			k.mat(HarbourTiles.BOW_MARKS, 0xFFFFFFFF).surface(4, 2, (a, b) -> hull(g > 0 ? 0.94 - 0.13 * a : 0.81 + 0.13 * a, 0.97 - 0.3 * b, g, -0.03), null, g > 0 ? 0 : 0.5, 0, g > 0 ? 0.5 : 0, 0.5);
		}

		// The stern: half a board on each side of the way in.
		for (int e = -1; e <= 1; e += 2) {
			double w = TownProps.barHalf(0);
			k.mat(HarbourTiles.CLINKER, paint).box(Math.min(e * 0.52, e * (w - 0.02)), 0.3, -4.24, Math.max(e * 0.52, e * (w - 0.02)), 1.0, -4.18);
			k.mat(CommonTiles.BOARD_GREY).bev(e * 0.56 - 0.06, 0.0, -4.28, e * 0.56 + 0.06, 1.35, -4.14, 0.02).post(e * 0.56, -4.21, 1.35, 1.5, 0.07, 0.03, 8);
					}

		// Boards to stand on, the stem with a carved head.
		k.mat(CommonTiles.BOARD_GREY);

		for (int i = 0; i < 5; i++) {
			k.board(-0.98 + i * 0.4, 0.1, -4.1, -0.6 + i * 0.4, 0.14, 2.2);
		}

		k.mat(CommonTiles.WOOD_TAR).beam(0, 0.4, 3.3, 0, 1.4, 4.12, 0.14, 0.2).beam(0, 1.4, 4.12, 0, 2.25, 4.3, 0.13, 0.18);
		k.mat(HarbourTiles.CARVED, 0xFFE8C890).ball(0, 2.36, 4.28, 0.17, 8, 5).beam(0, 2.36, 4.35, 0, 2.2, 4.72, 0.09, 0.07);
		k.mat(CommonTiles.LAMP_WARM).bright().ball(0, 1.95, 4.52, 0.09, 6, 4).lit();
		k.mat(CommonTiles.IRON).hoop(0, 1.95, 4.52, 0.1, 0.012, 8, 4, 1).bar(0, 2.05, 4.52, 0, 2.24, 4.5, 0.01, 0.01, 4);

		// The mast: two round shelves of bottles, a yard with mugs, shrouds.
		k.mat(CommonTiles.BOARD_GREY, 0xFFE8D8C0).post(0, 0.6, 0.1, 5.4, 0.13, 0.09, 9);

		for (int s = 0; s < 3; s++) {
			double y = 1.55 + s * 0.52;
			double r = 0.62 - s * 0.12;
			k.mat(HomeTiles.TABLE_TOP, 0xFFB88858).latheAt(0, y, 0.6, 14, 0.1, 0, r, 0, r, 0.04, 0.1, 0.04);
			k.mat(CommonTiles.STEEL, 0xFFE8C070).hoop(0, y + 0.13, 0.6, r - 0.01, 0.01, 14, 4, 1);
			int n = 11 - s * 2;

			for (int i = 0; i < n; i++) {
				double a = Math.PI * 2 * i / n + s;
				int c = new int[] {0xFF5C8870, 0xFF8C5A3C, 0xFF587890, 0xFFB08838, 0xFF9A4A44, 0xFF7A8A4C}[(int) (k.r(i * 3 + s * 31) * 6)];
				CommonModels.bottle(k, Math.cos(a) * (r - 0.12), y + 0.04, 0.6 + Math.sin(a) * (r - 0.12), 0.045 + 0.02 * k.r(i + s * 17), 0.26 + 0.1 * k.r(i + s * 13), c);
			}
		}

		k.mat(CommonTiles.WOOD_TAR).beam(-1.5, 3.3, 0.6, 1.5, 3.36, 0.6, 0.1, 0.1);

		for (int i = 0; i < 8; i++) {
			double x = -1.36 + i * 0.36 + (i > 3 ? 0.2 : 0);
			k.mat(CommonTiles.IRON).bar(x, 3.3, 0.6, x, 3.09, 0.6, 0.007, 0.007, 4).bow(x - 0.03, 3.07, 0.6, x + 0.03, 3.07, 0.6, 0, 0.05, 0, 0.006, 5, 3);
			k.at(x, 2.985, 0.6, 30 * i, 0, 12);
			HomeKitchen.cup(k, 0, 0, 0, i + 2, true);
			k.end();
		}

		k.mat(CommonTiles.ROPE);

		for (int e = -1; e <= 1; e += 2) {
			k.rope(0, 5.2, 0.6, e * 1.5, 3.34, 0.6, 0, 0.018, 2);
			k.rope(0, 5.2, 0.6, 0, 2.2, 4.25, 0.08, 0.022, 5);
		}

		// Between them little flags from every port somebody here has seen.
		for (int i = 1; i < 9; i++) {
			double t = i / 9.0;
			double y = 5.2 - 3.0 * t - 0.32 * t * (1 - t);
			double z = 0.6 + 3.65 * t;
			k.mat(CommonTiles.CANVAS, Kit.CLOTHS[i % 8]).both(true).quad(Kit.p(0, y, z - 0.14), Kit.p(0.02, y - 0.3, z), Kit.p(0.02, y - 0.3, z), Kit.p(0, y - 0.1, z + 0.14), 0, 0, 0.5, 0.5).both(false);
		}

		// What stands on it this evening.
		k.mat(HomeTiles.COPPER).latheAt(-1.45, 1.08, -2.6, 8, 0.05, 0, 0.06, 0.12, 0.05, 0.13).mat(HomeTiles.LINEN).box(1.3, 1.08, -1.0, 1.62, 1.1, -0.7);
		CommonModels.bottle(k, 1.52, 1.08, 0.3, 0.05, 0.3, 0xFF5C8870);
		CommonModels.bottle(k, -1.52, 1.08, -0.4, 0.045, 0.27, 0xFF8C5A3C);

		for (int i = 0; i < 7; i++) {
			double z = -3.2 + i * 0.85;
			int e = i % 2 == 0 ? 1 : -1;
			k.at(e * (TownProps.barHalf((z / TownProps.BAR_LONG) + 0.5) - 0.12), 1.08, z);
			HomeKitchen.cup(k, 0, 0, 0, i * 5, true);
			k.end();
		}

		k.at(-1.45, 1.08, 1.4);
		HomeKitchen.bowl(k, 0.13, 0.08, 3);
		k.mat(HomeTiles.PRESERVES).disc(0, 0.07, 0, 0.11, 8, true).end();
	}

	private static void edge(Kit k, Vector3f a, Vector3f b, int g) {
		Vector3f a2 = new Vector3f(a).add(0, -0.07F, 0);
		Vector3f b2 = new Vector3f(b).add(0, -0.07F, 0);

		if (g > 0) {
			k.quad(b, b2, a2, a, 0, 0.8, 0.7, 0.88);
		} else {
			k.quad(a, a2, b2, b, 0, 0.8, 0.7, 0.88);
		}
	}

	/** The cantina's sign: an anchor of light on an iron arm, a wave under it; flickers by being half dead. Wall: the back at z -0.5; 2.6 high. */
	private static void holoAnchor(Kit k) {
		int warm = 0xFFFFB45A;
		int sea = 0xFF6FE8D8;
		k.mat(CommonTiles.IRON).box(-0.1, 1.2, -0.5, 0.1, 2.9, -0.46).beam(0, 2.7, -0.48, 0, 2.7, 1.0, 0.07, 0.09).beam(0, 1.5, -0.47, 0, 2.62, 0.5, 0.05, 0.05);
		k.chain(0, 2.66, 0.05, 0.2, 0.05).chain(0, 2.66, 0.85, 0.2, 0.05);
		k.mat(CommonTiles.WOOD_TAR).bev(-0.04, 0.1, -0.35, 0.04, 2.45, 1.25, 0.02);
		k.mat(CommonTiles.PAINT, Kit.NAVY).box(-0.045, 0.16, -0.29, 0.045, 2.39, 1.19, Kit.EAST | Kit.WEST);

		for (int s = -1; s <= 1; s += 2) {
			double x = s * 0.09;
			double z = 0.45;
			k.mat(CommonTiles.PAINT, warm).bright();
			k.tube(0.032, 5, false, x, 0.62, z, x, 1.86, z).hoop(x, 1.98, z, 0.12, 0.03, 10, 5, 0);
			k.tube(0.03, 5, false, x, 1.62, z - 0.3, x, 1.62, z + 0.3);
			k.tube(0.032, 5, false, x, 1.05, z - 0.52, x, 0.82, z - 0.42, x, 0.66, z - 0.22, x, 0.6, z, x, 0.66, z + 0.22, x, 0.82, z + 0.42, x, 1.05, z + 0.52);
			k.tube(0.026, 5, false, x, 0.92, z - 0.6, x, 1.07, z - 0.52, x, 0.98, z - 0.38).tube(0.026, 5, false, x, 0.92, z + 0.6, x, 1.07, z + 0.52, x, 0.98, z + 0.38);
			k.mat(CommonTiles.PAINT, sea);
			double[] wave = new double[13 * 3];

			for (int i = 0; i <= 12; i++) {
				wave[i * 3] = x;
				wave[i * 3 + 1] = 0.36 + 0.055 * Math.sin(i * Math.PI / 2);
				wave[i * 3 + 2] = z - 0.62 + i * 1.24 / 12;
			}

			k.tube(0.026, 5, false, wave);
			k.lit().holo(CommonTiles.GLOW_SPOT, 0xFFB45A, 120);

			if (s > 0) {
				k.onEast(z - 1.0, 0.0, z + 1.0, 2.5, x + 0.03, 0, 0, 1, 1);
			} else {
				k.onWest(z - 1.0, 0.0, z + 1.0, 2.5, x - 0.03, 0, 0, 1, 1);
			}

			k.lit();
		}
	}

	/** Over the market: a ring of graphite with tubes of light in it, hung from its hub by six wires, floats and shells on a line under it. */
	private static void ringLight(Kit k) {
		double r = 1.25;
		double y = -1.7;
		k.chain(0, 1.0, 0, 0.9 - y - 0.6, 0.07);
		k.mat(TechTiles.CASING, 0xFFE0D8C8).latheAt(0, y + 0.55, 0, 10, 0, 0, 0.16, 0.02, 0.2, 0.08, 0.2, 0.2, 0.1, 0.28, 0, 0.28);
		k.mat(TechTiles.GRAPHITE).hoop(0, y + 0.05, 0, r, 0.05, 24, 4, 1).hoop(0, y - 0.05, 0, r, 0.05, 24, 4, 1);

		for (int i = 0; i < 6; i++) {
			double a = Math.PI / 3 * i;
			double c = Math.cos(a);
			double s = Math.sin(a);
			k.mat(CommonTiles.STEEL).bar(c * 0.17, y + 0.62, s * 0.17, c * r, y + 0.08, s * r, 0.01, 0.01, 4);
			k.at(c * r, y, s * r, 90 - Math.toDegrees(a)).mat(TechTiles.CASING, 0xFFE0D8C8).box(-0.08, -0.13, -0.08, 0.08, 0.13, 0.08);
			Tech.dot(k, i == 4 ? Tech.AMBER : Tech.TEAL, i == 4 ? Tech.SLOW : Tech.BURNS, 0, 0.06, 0.082, 0.016);
			k.end();
			// The tubes between the clamps; one is dead.
			boolean dead = i == 4;
			k.mat(dead ? CommonTiles.LAMP_DEAD : CommonTiles.LAMP_WARM, dead ? 0xFFFFFFFF : 0xFFFFEFD0);

			if (!dead) {
				k.bright();
			}

			Vector3f[] tube = new Vector3f[4];

			for (int j = 0; j < 4; j++) {
				double b = a + Math.toRadians(5 + j * 50.0 / 3);
				tube[j] = Kit.p(Math.cos(b) * (r - 0.01), y - 0.13, Math.sin(b) * (r - 0.01));
			}

			k.tube(0.04, 6, false, tube).lit();
			k.mat(CommonTiles.ROPE).rope(c * r, y - 0.13, s * r, Math.cos(a + Math.PI / 3) * r, y - 0.13, Math.sin(a + Math.PI / 3) * r, 0.24, 0.012, 5);
			double m = a + Math.PI / 6;
			k.mat(CommonTiles.SHELL).ball(Math.cos(m) * r * 0.87, y - 0.42, Math.sin(m) * r * 0.87, 0.05, 6, 4);
		}
	}

	/** A ship's wheel under the ceiling with lanterns at its spokes; variant 1: {@link #ringLight}. The chain goes up to y + 1. */
	private static void chandelier(Kit k) {
		if (k.kind(2) == 1) {
			ringLight(k);
			return;
		}

		double r = 0.95;
		double y = -0.55;
		k.chain(0, 1.0, 0, 0.9 - y, 0.07);
		k.mat(CommonTiles.IRON);

		for (int i = 0; i < 4; i++) {
			double a = Math.PI / 4 + Math.PI / 2 * i;
			k.bar(0, y + 0.75, 0, Math.cos(a) * r * 0.9, y + 0.04, Math.sin(a) * r * 0.9, 0.012, 0.012, 4);
		}

		k.mat(CommonTiles.BOARD_BROWN).hoop(0, y, 0, r * 0.9, 0.065, 18, 6, 1).latheAt(0, y - 0.09, 0, 10, 0.02, 0, 0.17, 0, 0.17, 0.18, 0.02, 0.18);
		k.mat(CommonTiles.STEEL, 0xFFE8C070).hoop(0, y + 0.066, 0, r * 0.9, 0.018, 18, 4, 1);

		for (int i = 0; i < 8; i++) {
			double a = Math.PI * 2 * i / 8;
			double c = Math.cos(a);
			double s = Math.sin(a);
			k.mat(CommonTiles.BOARD_BROWN).bar(c * 0.15, y, s * 0.15, c * r * 1.12, y, s * r * 1.12, 0.035, 0.028, 6).bar(c * r * 1.1, y, s * r * 1.1, c * r * 1.25, y, s * r * 1.25, 0.03, 0.045, 6);

			if (i % 2 == 0) {
				boolean dead = i == 6;
				k.at(c * r * 0.9, y - 0.5, s * r * 0.9, i * 37);
				k.mat(CommonTiles.IRON).bar(0, 0.34, 0, 0, 0.46, 0, 0.01, 0.01, 4).latheAt(0, 0.27, 0, 6, 0.1, 0, 0.02, 0.08).latheAt(0, 0, 0, 6, 0.02, 0, 0.09, 0.0, 0.09, 0.03, 0.05, 0.03);

				if (dead) {
					k.mat(CommonTiles.LAMP_DEAD).latheAt(0, 0.03, 0, 6, 0.075, 0, 0.08, 0.24);
				} else {
					k.mat(CommonTiles.LAMP_WARM).bright().latheAt(0, 0.03, 0, 6, 0.075, 0, 0.08, 0.24).lit();
				}

				k.end();
			} else {
				k.mat(HomeTiles.WAX).post(c * r * 0.9, s * r * 0.9, y + 0.05, y + 0.18, 0.03, 0.028, 6);
				k.mat(CommonTiles.FLAME).bright().ball(c * r * 0.9, y + 0.23, s * r * 0.9, 0.022, 0.05, 0.022, 5, 3, -90, 90).lit();
			}
		}
	}

	/** Cords with shells and glass in a doorway one wide and two high. */
	private static void doorCords(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).box(-0.5, 1.94, -0.05, 0.5, 2.0, 0.05);

		for (int i = 0; i < 11; i++) {
			double x = -0.44 + i * 0.088;
			double l = 1.5 + 0.35 * k.r(i);
			double sway = 0.04 * (k.r(i + 20) - 0.5);
			k.mat(CommonTiles.ROPE, 0xFFE0D0B0).rope(x, 1.95, 0, x + sway, 1.95 - l, sway * 2, 0.0, 0.008, 2);

			for (int j = 1; j < 6; j++) {
				double y = 1.95 - l * (j - 0.5 * k.r(i * 7 + j)) / 5.6;
				int c = k.pick(i * 11 + j, 0xFFF0E8D8, 0xFF7FA39B, 0xFFCE7A42, 0xFFD8B061, 0xFFB9A0A8);
				k.mat(CommonTiles.SHELL, c).ball(x + sway * (1.95 - y) / l, y, sway * 2 * (1.95 - y) / l, 0.026, 0.032, 0.018, 5, 3, -90, 90);
			}
		}
	}

	/** The high back of a booth: old deck boards with a porthole and names cut into them; stands at the back of its cell. */
	private static void boothBack(Kit k) {
		int c = k.pick(1, 0xFFB07850, 0xFF9C6A48, 0xFFBE8A60);

		for (int i = 0; i < 7; i++) {
			double x = -0.95 + i * 0.2714;
			k.mat(CommonTiles.WOOD_BROWN, Kit.shade(c, 0.88 + 0.2 * k.r(i))).box(x + 0.004, 0, -0.5, x + 0.267, 1.42 + 0.05 * Math.sin(i * 0.52), -0.43, Kit.ALL, 1);
		}

		k.mat(CommonTiles.BOARD_BROWN, Kit.shade(c, 0.8)).bev(-1.0, 1.42, -0.53, 1.0, 1.52, -0.38, 0.02).bev(-1.0, 0, -0.53, -0.9, 1.46, -0.36, 0.02).bev(0.9, 0, -0.53, 1.0, 1.46, -0.36, 0.02);
		k.mat(CommonTiles.SCRIPT, 0xFF4A2E1E).onSouth(-0.75, 0.95, 0.05, 1.25, -0.425, 0, 0, 1, 0.5).onSouth(0.2, 0.72, 0.7, 0.92, -0.425, 0, 0.5, 0.7, 0.8);

		if (k.kind(2) == 0) {
			k.at(0.45, 1.12, -0.425);
			HarbourBoats.portRing(k, 0.17, 0xFF7FA0A0, false);
			k.end();
		}
	}

	// --- The bell ------------------------------------------------------------------------------------

	/** The town's bell with its yoke and wheel; hangs from y + 3, the mouth at y + 0.6; its rope goes down through the floor. */
	private static void bellGreat(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).bev(-1.75, 2.72, -0.2, 1.75, 3.05, 0.2, 0.04).bev(-0.7, 2.42, -0.17, 0.7, 2.74, 0.17, 0.05, Kit.ALL);
		k.mat(CommonTiles.IRON);

		for (int i = -1; i <= 1; i += 2) {
			k.box(i * 0.42 - 0.05, 2.3, -0.21, i * 0.42 + 0.05, 3.08, 0.21).box(i * 1.5 - 0.08, 2.66, -0.23, i * 1.5 + 0.08, 3.1, 0.23);
		}

		k.at(0, 2.44, 0);
		HarbourModels.bell(k, 1.14, true);
		k.end();
		// The wheel at its side and the rope over it.
		k.mat(CommonTiles.BOARD_BROWN).hoop(1.42, 2.7, 0, 0.95, 0.05, 20, 5, 0);

		for (int i = 0; i < 6; i++) {
			double a = Math.PI * 2 * i / 6;
			k.beam(1.42, 2.7, 0, 1.42, 2.7 + Math.sin(a) * 0.95, Math.cos(a) * 0.95, 0.05, 0.07);
		}

		// It runs aslant to the hole in the floor, through a ring, and hangs down in the room below, right before whoever rings.
		k.mat(CommonTiles.ROPE).rope(1.42, 2.7, 0.99, 0.13, -3.2, 1.17, 0, 0.026, 4).rope(0.13, -3.2, 1.17, 0.13, -6.45, 1.17, 0, 0.026, 4).ball(0.13, -6.45, 1.17, 0.07, 6, 4);
		k.mat(CommonTiles.IRON).hoop(0.13, -3.26, 1.17, 0.09, 0.022, 10, 5, 1).bar(0.13, -3.27, 1.26, 0.13, -3.27, 1.5, 0.022, 0.022, 5);
		k.mat(CommonTiles.CANVAS, Kit.RED).post(0.13, 1.17, -6.15, -5.35, 0.045, 0.045, 7);
	}

	/** The wheel of a well, hung under a beam (the origin), with the rope that goes down into the water; what is pulled up at it is drawn with who pulls. */
	private static void wellPulley(Kit k) {
		k.mat(CommonTiles.IRON).bar(0, 0.05, 0, 0, -0.14, 0, 0.025, 0.025, 6).box(-0.075, -0.4, -0.03, -0.055, -0.12, 0.03).box(0.055, -0.4, -0.03, 0.075, -0.12, 0.03).box(-0.075, -0.14, -0.03, 0.075, -0.115, 0.03);
		k.bar(-0.09, -0.34, 0, 0.09, -0.34, 0, 0.018, 0.018, 6);
		k.mat(CommonTiles.WOOD_BROWN).hoop(0, -0.34, 0, 0.14, 0.03, 16, 6, 0).bar(0, -0.47, 0, 0, -0.21, 0, 0.02, 0.02, 5).bar(0, -0.34, -0.13, 0, -0.34, 0.13, 0.02, 0.02, 5);
		k.mat(CommonTiles.ROPE).rope(0, -0.34, -0.17, 0, -4.4, -0.17, 0, 0.022, 4).hoop(0, -0.34, 0, 0.165, 0.016, 16, 4, 0);
	}

	/** The same bell on its side in what is left of its yoke, a crack up its flank. */
	private static void bellFallen(Kit k) {
		k.at(0.25, 0.5, -0.75, 20, -109, 0);
		HarbourModels.bell(k, 1.14, true);
		k.mat(CommonTiles.PAINT, 0xFF1E1A16);
		double[] crack = {0.2, -1.8, 0.12, -1.5, 0.25, -1.25, 0.08, -0.95, 0.18, -0.7};

		for (int i = 0; i + 3 < crack.length; i += 2) {
			double ra = 1.16 + (crack[i + 1] + 1.8) * -0.22;
			double rb = 1.16 + (crack[i + 3] + 1.8) * -0.22;
			k.beam(Math.sin(crack[i]) * ra, crack[i + 1], Math.cos(crack[i]) * ra, Math.sin(crack[i + 2]) * rb, crack[i + 3], Math.cos(crack[i + 2]) * rb, 0.035, 0.02);
		}

		k.end();
		k.mat(CommonTiles.BOARD_GREY).beam(-1.6, 0.16, -0.9, 0.5, 0.42, -1.5, 0.36, 0.3).beam(1.0, 0.1, -1.2, 1.9, 0.9, -0.4, 0.2, 0.2);
		k.mat(CommonTiles.RUBBLE, 0xFFE8E0D0).heap(0.2, 0, 0, 1.6, 0.35, 1.4, 5, 0.6);
		k.mat(CommonTiles.ROPE).soft(0.026, 4, 0.8, 0.4, -0.8, 1.3, 0.1, 0.1, 0.9, 0.05, 0.9, 1.6, 0.05, 1.3, 1.2, 0.05, 1.8);
	}

	// --- Clocks --------------------------------------------------------------------------------------

	/** A clock for a whole house: 2.6 across, its glass lit from behind, a band for the fog's tide; wall, middle at y + 0.5. The hands stand by the variant (minutes). */
	private static void clockGreat(Kit k) {
		k.at(0, 0.5, -0.5);
		k.mat(TechTiles.GRAPHITE).at(0, 0, 0, 0, 90, 0).lathe(20, 0, 0.0, 1.3, 0.0, 1.3, 0.06, 1.22, 0.12, 0, 0.12).end();
		k.mat(TechTiles.DIAL).scale(0).bright().at(0, 0, 0.125, 0, 90, 0).disc(0, 0, 0, 1.2, 24, true).end().lit();

		// A ring of sheet in four pieces, its bolts; lamps for the four watches of the day.
		for (int i = 0; i < 4; i++) {
			k.at(0, 0, 0, 0, 90, 0).mat(TechTiles.ENAMEL, 0xFFC9C2AE).latheArc(6, i * 90 + 4, i * 90 + 86, 1.18, 0.12, 1.2, 0.2, 1.34, 0.2, 1.36, 0.02).end();
			double a = Math.toRadians(i * 90);
			Tech.dot(k, i == k.v % 720 / 180 ? Tech.TEAL : Tech.AMBER, Tech.BURNS, Math.sin(a) * 1.27, Math.cos(a) * 1.27, 0.2, 0.05);
		}

		double minutes = k.v % 720;
		double hour = Math.toRadians(90 - minutes * 0.5);
		double minute = Math.toRadians(90 - minutes % 60 * 6);
		k.mat(CommonTiles.PAINT, 0xFFF0C070).bright().beam(-Math.cos(hour) * 0.15, -Math.sin(hour) * 0.15, 0.15, Math.cos(hour) * 0.55, Math.sin(hour) * 0.55, 0.15, 0.02, 0.09);
		k.mat(CommonTiles.PAINT, 0xFFA8E4DC).bright().beam(-Math.cos(minute) * 0.2, -Math.sin(minute) * 0.2, 0.18, Math.cos(minute) * 0.92, Math.sin(minute) * 0.92, 0.18, 0.02, 0.05).lit();
		k.mat(TechTiles.GRAPHITE).at(0, 0, 0.12, 0, 90, 0).lathe(10, 0.11, 0, 0.11, 0.1, 0, 0.11).end();
		k.end();
	}

	/** Wheels of a clock on a wall, 2 wide and 1.9 high. */
	private static void gearsWall(Kit k) {
		double[][] at = {{-0.45, 0.75, 0.55, 0}, {0.42, 1.12, 0.38, 1}, {0.52, 0.4, 0.3, 2}, {-0.55, 1.62, 0.26, 1}, {0.0, 1.55, 0.2, 2}};

		for (int i = 0; i < at.length; i++) {
			double[] g = at[i];
			k.mat(CommonTiles.IRON).at(g[0], g[1], -0.5, 0, 90, 0).lathe(6, 0.05, 0, 0.05, 0.2, 0, 0.21).lathe(8, g[2] * 0.36, 0.02, g[2] * 0.36, 0.15, 0.04, 0.16).end();
			k.at(g[0], g[1], -0.42 + 0.04 * (i % 2), 0, 90, 11 * i);
			CommonModels.gear(k, g[2], 0.06, g[3] == 1 ? CommonTiles.RUST : g[3] == 2 ? CommonTiles.STEEL : HarbourTiles.BRONZE);
			k.end();
		}

		k.mat(CommonTiles.STEEL).rope(0.52, 0.1, -0.35, 0.52, -0.7, -0.35, 0, 0.01, 2).mat(HarbourTiles.BRONZE).latheAt(0.52, -1.05, -0.35, 8, 0, 0, 0.07, 0.02, 0.07, 0.33, 0, 0.35);
	}

	// --- The potter ----------------------------------------------------------------------------------

	/** A round kiln of bricks, its mouth to +z, fire in it; a pipe to 3.4. */
	private static void kiln(Kit k) {
		k.mat(CommonTiles.LEATHER, BRICK).scale(0.9).latheArc(16, 112, 428, 1.22, 0, 1.25, 0.5, 1.2, 1.0, 1.0, 1.45, 0.66, 1.78, 0.3, 1.92, 0.0, 1.95);
		// Round the mouth.
		k.mat(CommonTiles.LEATHER, Kit.shade(BRICK, 0.85)).box(-0.62, 0, 0.6, -0.36, 0.95, 1.22).box(0.36, 0, 0.6, 0.62, 0.95, 1.22).box(-0.62, 0.9, 0.6, 0.62, 1.22, 1.16);
		k.mat(HarbourTiles.SOOTY).box(-0.36, 0.0, 0.55, 0.36, 0.9, 0.6, Kit.SOUTH).box(-0.36, 0, 0.6, 0.36, 0.05, 1.15, Kit.UP);
		k.mat(CommonTiles.EMBER).bright().heap(0, 0.05, 0.82, 0.3, 0.16, 0.24, 3, 0.6).lit();
		k.mat(CommonTiles.FLAME).bright().cross(CommonTiles.FLAME, 0xFFFFFFFF, 0, 0.12, 0.8, 0.5, 0.55, 2, 15).lit();
		k.mat(CommonTiles.IRON).box(0.4, 0.05, 1.24, 1.0, 0.92, 1.28).bolts(0.45, 0.15, 1.29, 0.45, 0.8, 1.29, 3, 0.05);
		k.mat(CommonTiles.PIPE, Kit.GREY).post(-0.2, -0.5, 1.6, 3.3, 0.15, 0.14, 8).latheAt(-0.2, 3.36, -0.5, 8, 0.24, 0, 0.02, 0.18);

		// Its hat on three irons.
		for (int i = 0; i < 3; i++) {
			double a = i * 2.1;
			k.bar(-0.2 + Math.cos(a) * 0.14, 3.22, -0.5 + Math.sin(a) * 0.14, -0.2 + Math.cos(a) * 0.17, 3.42, -0.5 + Math.sin(a) * 0.17, 0.014, 0.014, 4);
		}

		k.mat(HarbourTiles.SOOTY, 0xFFC0B0A0).onSouth(-0.4, 1.2, 0.4, 1.6, 1.01, 0, 0, 1, 1);
		// Wood for the night, bricks left over.
		k.mat(CommonTiles.WOOD_GREY);

		for (int i = 0; i < 6; i++) {
			k.bar(-1.5 + (i % 3) * 0.15, 0.08 + (i / 3) * 0.14, -0.4, -1.5 + (i % 3) * 0.15, 0.08 + (i / 3) * 0.14, 0.4, 0.07, 0.07, 6);
		}
	}

	private static void vessel(Kit k, double x, double y, double z, int shape, double s, int colour) {
		k.mat(HomeTiles.CROCKERY, colour);

		switch (Math.floorMod(shape, 5)) {
			case 0 -> k.latheAt(x, y, z, 10, 0.08 * s, 0, 0.17 * s, 0.14 * s, 0.18 * s, 0.26 * s, 0.09 * s, 0.4 * s, 0.07 * s, 0.46 * s, 0.1 * s, 0.5 * s, 0.05 * s, 0.48 * s);
			case 1 -> k.latheAt(x, y, z, 10, 0.07 * s, 0, 0.1 * s, 0.03 * s, 0.17 * s, 0.13 * s, 0.18 * s, 0.17 * s, 0.15 * s, 0.13 * s, 0.03 * s, 0.05 * s);
			case 2 -> k.latheAt(x, y, z, 10, 0.1 * s, 0, 0.13 * s, 0.1 * s, 0.13 * s, 0.32 * s, 0.1 * s, 0.38 * s, 0.13 * s, 0.42 * s, 0.09 * s, 0.4 * s);
			case 3 -> k.latheAt(x, y, z, 10, 0.05 * s, 0, 0.12 * s, 0.2 * s, 0.2 * s, 0.48 * s, 0.17 * s, 0.66 * s, 0.07 * s, 0.76 * s, 0.09 * s, 0.86 * s, 0.05 * s, 0.85 * s);
			default -> k.latheAt(x, y, z, 10, 0.1 * s, 0, 0.14 * s, 0.06 * s, 0.12 * s, 0.2 * s, 0.14 * s, 0.24 * s, 0.1 * s, 0.22 * s);
		}
	}

	/** Pots on the ground: a row of jars, bowls, two tall ones, broken ones, raw ones on a board. */
	private static void pots(Kit k) {
		int kind = k.kind(5);

		if (kind == 4) {
			k.mat(CommonTiles.BOARD_GREY).box(-0.75, 0.42, -0.2, 0.75, 0.47, 0.2);
			k.mat(CommonTiles.LEATHER, BRICK).box(-0.65, 0, -0.15, -0.4, 0.42, 0.15).box(0.4, 0, -0.15, 0.65, 0.42, 0.15);

			for (int i = 0; i < 5; i++) {
				vessel(k, -0.6 + i * 0.3, 0.47, 0.03 * (i % 2), i + k.v, 0.75, 0xFFC8B098);
			}

			return;
		}

		int n = kind == 2 ? 2 : 4;

		for (int i = 0; i < n; i++) {
			double x = -0.55 + i * (kind == 2 ? 0.75 : 0.36) + 0.05 * k.r(i);
			double z = 0.16 * (k.r(i + 9) - 0.5) + (i % 2 == 0 ? 0.08 : -0.12);

			if (kind == 3 && i % 2 == 1) {
				k.at(x, 0.12, z, k.r(i) * 360, 80, 0);
				vessel(k, 0, -0.2, 0, i, 1.1, GLAZES[(int) (k.r(i + 3) * 6)]);
				k.end();
			} else {
				vessel(k, x, 0, z, kind == 2 ? 3 : (int) (k.r(i + 5) * 5), kind == 2 ? 1.25 : 1.0 + 0.4 * k.r(i + 7), GLAZES[(int) (k.r(i + 3) * 6)]);
			}
		}

		if (kind == 3) {
			k.mat(CommonTiles.RUBBLE, 0xFFD89A78).heap(0.3, 0, 0.1, 0.5, 0.1, 0.3, 4, 0.8);
		}
	}

	/** Two boards of pots on a wall, 1.7 wide. */
	private static void potShelf(Kit k) {
		for (int s = 0; s < 2; s++) {
			double y = 0.1 + s * 0.55;
			k.mat(CommonTiles.BOARD_GREY).box(-0.85, y, -0.5, 0.85, y + 0.05, -0.18);
			k.mat(CommonTiles.IRON).beam(-0.6, y - 0.2, -0.49, -0.6, y, -0.22, 0.03, 0.03).beam(0.6, y - 0.2, -0.49, 0.6, y, -0.22, 0.03, 0.03);

			for (int i = 0; i < 6; i++) {
				if (k.r(i + s * 10) < 0.85) {
					vessel(k, -0.7 + i * 0.28, y + 0.05, -0.34, (int) (k.r(i + s * 7 + 30) * 5) % 3 + (i % 2) * 2, 0.62 + 0.15 * k.r(i + 50), GLAZES[(int) (k.r(i + s * 5 + 60) * 6)]);
				}
			}
		}
	}

	private static void potterWheel(Kit k) {
		k.mat(CommonTiles.BOARD_GREY);

		for (int i = 0; i < 4; i++) {
			double a = Math.PI / 4 + i * Math.PI / 2;
			k.beam(Math.cos(a) * 0.55, 0, Math.sin(a) * 0.55, Math.cos(a) * 0.42, 0.7, Math.sin(a) * 0.42, 0.08, 0.08);
		}

		k.box(-0.42, 0.62, -0.42, 0.42, 0.68, -0.3).box(-0.42, 0.62, 0.3, 0.42, 0.68, 0.42).box(-0.42, 0.62, -0.3, -0.3, 0.68, 0.3).box(0.3, 0.62, -0.3, 0.42, 0.68, 0.3);
		k.mat(CommonTiles.ROCK).latheAt(0, 0.12, 0, 14, 0, 0, 0.44, 0, 0.44, 0.1, 0, 0.1);
		k.mat(CommonTiles.IRON).post(0, 0, 0.2, 0.74, 0.035, 0.035, 6);
		k.mat(CommonTiles.WOOD_BROWN).latheAt(0, 0.74, 0, 14, 0, 0, 0.25, 0, 0.25, 0.04, 0, 0.04);
		k.mat(HomeTiles.CROCKERY, 0xFFC8A890).latheAt(0, 0.78, 0, 12, 0.1, 0, 0.16, 0.08, 0.17, 0.18, 0.12, 0.3, 0.14, 0.34, 0.1, 0.32, 0.03, 0.06);
		k.at(0.36, 0.68, 0.0);
		HomeKitchen.bowl(k, 0.1, 0.07, 1);
		k.end();
		k.mat(CommonTiles.DIRT, 0xFFC8A890).onTop(-0.9, -0.9, 0.9, 0.9, 0.006, 0, 0, 1, 1);
	}

	// --- The captain ---------------------------------------------------------------------------------

	/** A brass telescope on three legs, looking to +z and up a little. */
	private static void telescope(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN);

		for (int i = 0; i < 3; i++) {
			double a = Math.PI / 2 + Math.PI * 2 * i / 3;
			k.beam(0, 1.18, 0, Math.cos(a) * 0.42, 0, Math.sin(a) * 0.42, 0.045, 0.05);
		}

		k.mat(HarbourTiles.BRONZE).latheAt(0, 1.12, 0, 8, 0.06, 0, 0.07, 0.1, 0.03, 0.14);
		k.at(0, 1.33, 0, 0, 78, 0);
		k.mat(HarbourTiles.BRONZE).lathe(10, 0.035, -0.62, 0.05, -0.6, 0.05, -0.2, 0.06, -0.18, 0.06, 0.25, 0.075, 0.27, 0.08, 0.68, 0.09, 0.7, 0.09, 0.78, 0.06, 0.76);
		k.mat(CommonTiles.LEATHER).lathe(10, 0.055, -0.16, 0.064, -0.15, 0.064, 0.2, 0.055, 0.21);
		k.mat(HarbourTiles.GLASS_PORT).at(0, 0.76, 0).disc(0, 0, 0, 0.075, 10, true).end().end();
	}

	private static void shipWheel(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN).bev(-0.13, 0, -0.16, 0.13, 0.95, 0.1, 0.03).bev(-0.26, 0, -0.26, 0.26, 0.08, 0.22, 0.02);
		k.at(0, 0.95, 0.2);
		k.mat(CommonTiles.WOOD_BROWN).hoop(0, 0, 0, 0.42, 0.035, 16, 6, 2);
		k.mat(HarbourTiles.BRONZE).hoop(0, 0, 0.03, 0.42, 0.014, 16, 4, 2).at(0, 0, -0.06, 0, 90, 0).lathe(8, 0.08, 0, 0.09, 0.1, 0, 0.13).end();
		k.mat(CommonTiles.WOOD_BROWN);

		for (int i = 0; i < 8; i++) {
			double a = Math.PI * 2 * i / 8 + 0.2;
			k.bar(0, 0, 0, Math.cos(a) * 0.44, Math.sin(a) * 0.44, 0, 0.022, 0.018, 5).bar(Math.cos(a) * 0.44, Math.sin(a) * 0.44, 0, Math.cos(a) * 0.6, Math.sin(a) * 0.6, 0, 0.016, 0.026, 6);
		}

		k.end();
	}

	/** A model of a ship on a stand, 0.9 long, bow to +x. */
	private static void shipModel(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN).box(-0.3, 0, -0.1, 0.3, 0.03, 0.1).box(-0.2, 0.03, -0.015, -0.17, 0.12, 0.015).box(0.17, 0.03, -0.015, 0.2, 0.12, 0.015);
		int c = k.pick(1, Kit.RED, Kit.NAVY, Kit.TEAL);

		for (int s = -1; s <= 1; s += 2) {
			int g = s;
			k.mat(CommonTiles.WOOD_PAINTED, c).surface(8, 3, (a, b) -> {
				double t = g > 0 ? a : 1 - a;
				double x = -0.42 + 0.84 * t;
				double w = 0.1 * Math.pow(Math.max(0, 1 - Math.pow(Math.max(0, t - 0.45) / 0.55, 2.2)), 0.8) * (0.75 + 0.25 * Math.min(1, t * 4));
				double y = 0.11 + (1 - b) * (0.12 + 0.05 * Math.pow(2 * t - 0.9, 2));
				return Kit.p(x, y, g * w * Math.pow(1 - b * 0.96, 0.5));
			});
		}

		k.mat(HarbourTiles.DECK).surface(8, 1, (a, b) -> {
			double w = 0.095 * Math.pow(Math.max(0, 1 - Math.pow(Math.max(0, a - 0.45) / 0.55, 2.2)), 0.8);
			return Kit.p(-0.42 + 0.84 * a, 0.225 + 0.04 * Math.pow(2 * a - 0.9, 2), -w + 2 * w * b);
		});
		k.mat(CommonTiles.WOOD_BROWN);

		for (int m = 0; m < 3; m++) {
			double x = -0.26 + m * 0.24;
			double h = m == 1 ? 0.85 : 0.7;
			k.mat(CommonTiles.WOOD_BROWN).bar(x, 0.2, 0, x, h, 0, 0.01, 0.006, 5).bar(x, h - 0.14, -0.13, x, h - 0.14, 0.13, 0.006, 0.006, 4).bar(x, 0.38, -0.16, x, 0.38, 0.16, 0.006, 0.006, 4);
			k.mat(CommonTiles.CANVAS, 0xFFF0E6D0).both(true).surface(3, 3, (a, b) -> Kit.p(x + 0.07 * Math.sin(Math.PI * b), h - 0.14 - b * (h - 0.54), (a - 0.5) * (0.24 + 0.07 * b))).both(false);
		}

		k.mat(CommonTiles.ROPE, 0xFF807060).rope(0.55, 0.32, 0, 0.22, 0.68, 0, 0, 0.004, 1).rope(-0.42, 0.26, 0, -0.26, 0.68, 0, 0, 0.004, 1).mat(CommonTiles.WOOD_BROWN).bar(0.38, 0.26, 0, 0.56, 0.33, 0, 0.008, 0.005, 4);
	}

	// --- Birds, cats, trouble ------------------------------------------------------------------------

	/** Six boxes for gulls on a wall, 1.8 wide and 1.5 high, straw hanging out. */
	private static void nestBoxes(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).box(-0.9, 0, -0.5, 0.9, 0.05, -0.06).box(-0.9, 0.7, -0.5, 0.9, 0.75, -0.06).box(-0.95, 1.4, -0.5, 0.95, 1.46, -0.0).box(-0.9, 0, -0.5, 0.9, 1.4, -0.47);

		for (int i = 0; i <= 3; i++) {
			k.box(-0.9 + i * 0.585, 0, -0.5, -0.855 + i * 0.585, 1.4, -0.08);
		}

		for (int i = 0; i < 6; i++) {
			double x = -0.6 + (i % 3) * 0.585;
			double y = 0.05 + (i / 3) * 0.7;

			if (k.r(i) < 0.85) {
				k.mat(CommonTiles.GRAIN, 0xFFE0C890).heap(x, y, -0.26, 0.26, 0.1, 0.2, i + k.v, 0.8);

				if (k.r(i + 9) < 0.5) {
					k.mat(CommonTiles.SHELL, 0xFFDDE8E0).ball(x - 0.05, y + 0.12, -0.26, 0.05, 0.065, 0.05, 7, 4, -90, 90).ball(x + 0.06, y + 0.11, -0.22, 0.05, 0.06, 0.05, 7, 4, -90, 90);
				}
			}

			k.mat(CommonTiles.SALT_CRUST, 0xFFF4F4EC).onSouth(x - 0.2, y - 0.3, x + 0.2, y, -0.05, 0, 0, 1, 1);
		}
	}

	/** Four blocks of what was at hand: crossed beams, a door, a table on its side, sacks, wire. */
	private static void barricade(Kit k) {
		k.mat(CommonTiles.WOOD_TAR);

		for (int i = 0; i < 4; i++) {
			double x = -1.6 + i * 1.05;
			k.beam(x - 0.5, 0, 0.35, x + 0.45, 1.6 + 0.2 * k.r(i), -0.3, 0.16, 0.16).beam(x + 0.5, 0, 0.3, x - 0.4, 1.5 + 0.2 * k.r(i + 5), -0.25, 0.15, 0.15);
		}

		k.mat(CommonTiles.BOARD_GREY).beam(-2.1, 0.75, 0.05, 2.1, 0.85, 0.05, 0.12, 0.2).beam(-1.9, 1.25, -0.12, 1.7, 1.12, -0.1, 0.1, 0.18);
		k.mat(CommonTiles.WOOD_PAINTED, k.pick(1, Kit.TEAL, Kit.RED, Kit.OCHRE)).at(-0.9, 0.05, -0.32, 6, -10, 7).box(-0.5, 0, -0.04, 0.5, 1.5, 0.04).end();
		k.mat(HomeTiles.TABLE_TOP).at(0.85, 0.05, 0.42, -8, 14, -4).box(-0.7, 0, -0.03, 0.7, 0.9, 0.03).end();

		for (int i = 0; i < 5; i++) {
			CommonModels.sack(k, -1.7 + i * 0.85, k.low(-1.7 + i * 0.85, -0.5, 0.25), -0.55 + 0.2 * k.r(i + 11), 90 * (i % 2) + 20 * k.r(i), 0, 0xFFCBB48A, i);
		}

		k.mat(HarbourTiles.HOSE).soft(0.03, 4, -2.0, 1.3, -0.1, -1.2, 1.0, 0.3, -0.4, 1.4, 0.1, 0.4, 0.95, 0.35, 1.3, 1.45, 0.0, 2.0, 1.0, 0.2);
	}

	/** What a fire left of a stall. */
	private static void stallBurnt(Kit k) {
		int soot = 0xFF6A5C52;
		k.mat(HarbourTiles.SOOTY, soot);

		for (int i = 0; i < 4; i++) {
			double x = i % 2 == 0 ? -1.2 : 1.2;
			double z = i < 2 ? -0.6 : 0.6;
			double h = 0.8 + 1.3 * k.r(i);
			k.beam(x, 0, z, x + 0.12 * (k.r(i + 4) - 0.5), h, z, 0.1, 0.1);
		}

		k.box(-1.25, 0.55, -0.35, 0.3, 0.7, 0.4).beam(0.2, 0.6, 0.1, 1.2, 0.05, 0.2, 0.7, 0.08).beam(-1.0, 1.4, -0.6, 1.0, 0.1, 0.4, 0.09, 0.09);
		k.mat(CommonTiles.CANVAS_WORN, 0xFF6E5A4C).both(true).surface(3, 3, (a, b) -> Kit.p(-1.2 + a * 1.4, 1.25 - 0.75 * b - 0.3 * a, -0.6 + b * 1.1 + 0.1 * Math.sin(a * 9)), (i, j) -> (i + j + k.v) % 4 == 0).both(false);
		k.mat(CommonTiles.RUBBLE, 0xFF4A423C).heap(0.1, 0, 0.1, 1.3, 0.3, 0.8, k.v, 0.7);
		k.mat(CommonTiles.EMBER).bright().ball(0.3, 0.24, 0.2, 0.12, 0.05, 0.1, 6, 3, 0, 90).ball(-0.5, 0.2, 0.35, 0.09, 0.04, 0.08, 6, 3, 0, 90).ball(-0.1, 0.19, -0.25, 0.1, 0.05, 0.07, 6, 3, 0, 90).lit();
	}

	/** Where a cat lives: a crate on its side with a cushion, a bowl, a fish's bones, a ball of yarn. */
	private static void catCorner(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).box(-0.45, 0, -0.42, 0.25, 0.04, 0.1).box(-0.45, 0.46, -0.42, 0.25, 0.5, 0.1).box(-0.45, 0.04, -0.42, -0.41, 0.46, 0.1).box(0.21, 0.04, -0.42, 0.25, 0.46, 0.1).box(-0.41, 0.04, -0.42, 0.21, 0.46, -0.38);
		HomeModels.cushionAt(k, -0.1, 0.08, -0.14, 0, 0, HomeTiles.FABRIC_CHECK, HomeModels.cloth(k, 1));
		k.at(0.45, 0, 0.18);
		HomeKitchen.bowl(k, 0.1, 0.06, k.v);
		k.mat(CommonTiles.WATER_DARK).disc(0, 0.045, 0, 0.08, 8, true).end();
		k.mat(CommonTiles.BONE).beam(-0.25, 0.015, 0.36, 0.05, 0.015, 0.42, 0.015, 0.015);

		for (int i = 0; i < 4; i++) {
			k.beam(-0.2 + i * 0.06, 0.015, 0.33 + i * 0.012, -0.2 + i * 0.06, 0.015, 0.42 + i * 0.012, 0.01, 0.01);
		}

		k.mat(HomeTiles.YARN, k.pick(2, Kit.RED, Kit.TEAL, Kit.OCHRE)).ball(0.35, 0.07, -0.2, 0.07, 7, 5).soft(0.008, 4, 0.35, 0.02, -0.15, 0.5, 0.01, 0.0, 0.3, 0.01, 0.1, 0.15, 0.01, 0.25);
		k.mat(CommonTiles.PAINT, 0xFF4A3A30).onSouth(-0.38, 0.51, 0.18, 0.62, 0.05, 0, 0, 0.5, 0.2);
	}
}
