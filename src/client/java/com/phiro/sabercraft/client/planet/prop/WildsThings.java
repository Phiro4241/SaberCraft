package com.phiro.sabercraft.client.planet.prop;

import java.util.ArrayList;
import java.util.List;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.DeepTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.ImperialTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.interior.tiles.UpperTiles;
import com.phiro.sabercraft.client.interior.tiles.WildsTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import org.joml.Vector3f;

/** Phase 34: the shapes of {@link com.phiro.sabercraft.planet.prop.WildsProps}: what people put up along the ways of the open land, lost there or left behind. */
final class WildsThings {
	private WildsThings() {
	}

	static void init() {
		PropModels.add("w_pole", Kit.of(k -> pole(k, false)));
		PropModels.add("w_pole_lamp", Kit.of(k -> pole(k, true)));
		PropModels.add("w_post", Kit.of(WildsThings::post));
		PropModels.add("w_sign", Kit.of(WildsThings::sign));
		PropModels.add("w_milestone", Kit.of(WildsThings::milestone));
		PropModels.add("w_shrine", Kit.of(WildsThings::shrine));
		PropModels.add("w_boat_up", Kit.of(WildsThings::boatUp));
		PropModels.add("w_race_pole", Kit.of(WildsThings::racePole));
		PropModels.add("w_race_turn", Kit.of(WildsThings::raceTurn));
		PropModels.add("w_race_chevron", Kit.of(WildsThings::raceChevron));
		PropModels.add("w_race_rope", Kit.of(WildsThings::raceRope));
		PropModels.add("w_race_stake", Kit.of(WildsThings::raceStake));
		PropModels.add("w_warning", Kit.of(WildsThings::warning));
		PropModels.add("w_timetable", Kit.of(WildsThings::timetable));
		PropModels.add("w_tie_ball", Kit.of(WildsThings::tieBall));
		PropModels.add("w_tie_wing", Kit.of(WildsThings::tieWing));
		PropModels.add("w_pod", Kit.of(WildsThings::pod));
		PropModels.add("w_coldbox", Kit.of(WildsThings::coldbox));
		PropModels.add("w_organ", Kit.of(WildsThings::organ));
		PropModels.add("w_seven", Kit.of(WildsThings::seven));
		PropModels.add("w_hours", Kit.of(WildsThings::hours));
		PropModels.add("w_rope_swing", Kit.of(WildsThings::ropeSwing));
		PropModels.add("w_birdhouse", Kit.of(WildsThings::birdhouse));
		PropModels.add("w_sledge", Kit.of(WildsThings::sledge));
		PropModels.add("w_glass", Kit.of(WildsThings::glass));
		PropModels.add("w_saltfall", Kit.of(WildsThings::saltfall));
		PropModels.add("w_tiny", Kit.of(WildsThings::tiny));
		PropModels.add("w_link", Kit.of(WildsThings::link));
		PropModels.add("w_tripod", Kit.of(WildsThings::tripod));
		PropModels.add("w_barrier", Kit.of(WildsThings::barrier));
		PropModels.add("w_kite", Kit.of(WildsThings::kite));
		PropModels.add("w_jars", Kit.of(WildsThings::jars));
		PropModels.add("w_buoy", Kit.of(WildsThings::buoy));
		PropModels.add("w_target", Kit.of(k -> k.mat(WildsTiles.DISH).onSouth(-1.4, -1.4, 1.4, 1.4, 0.03, 0, 0, 1, 1)));
	}

	// --- By the way -------------------------------------------------------------------------------------

	/** A strip of cloth in the wind, from a point towards +x. */
	private static void rag(Kit k, double x, double y, double z, double l, double w, int c, int i) {
		double u = 0.02 + 0.25 * (i & 3);
		double sway = (k.r(i + 90) - 0.5) * 0.5;
		k.mat(UpperTiles.RIBBON, c).both(true);
		k.surface(1, 4, (a, b) -> Kit.p(x + l * b * 0.93, y - 0.3 * l * b * b + (0.5 - a) * w + 0.05 * Math.sin(b * 9 + i), z + sway * l * b + 0.07 * Math.sin(b * 7 + i * 2)), null, u, 0, u + 0.2, 1);
		k.both(false);
	}

	/** Poles that mark the ways of the basin: crooked driftwood, rags that show the wind. v: the first colour; with a lamp on a crook. */
	private static void pole(Kit k, boolean lamp) {
		double h = lamp ? 3.5 : 3.1 + 1.0 * k.r(1);
		double bx = 0.18 * (k.r(2) - 0.5);
		double bz = 0.18 * (k.r(3) - 0.5);
		k.mat(WildsTiles.BLEACHED, 0xFFE8DCC8);
		k.bar(0, -0.25, 0, bx, h * 0.55, bz, 0.12, 0.1, 6);
		k.bar(bx, h * 0.55, bz, bx * 0.2, h, bz * 0.4, 0.1, 0.06, 6);
		k.mat(CommonTiles.ROCK).rock(0.2, -0.06, 0.12, 0.32, 0.28, 0.28, k.v & 63, true).rock(-0.22, -0.06, 0.08, 0.28, 0.24, 0.3, (k.v + 5) & 63, true).rock(0.02, -0.06, -0.25, 0.28, 0.22, 0.26, (k.v + 9) & 63, true);
		int[] cloth = {0xFFB4503E, 0xFF4F8F88, 0xFFD9A94E, 0xFFE4DCC8};

		for (int i = 0; i < 3; i++) {
			rag(k, bx * 0.4, h - 0.14 - i * 0.24, bz * 0.5, 1.0 + 0.6 * k.r(i + 5), 0.27, cloth[Math.floorMod(k.v + (i == 1 ? 1 : 0), 4)], i);
		}

		k.mat(CommonTiles.ROPE).latheAt(bx * 0.4, h - 0.75, bz * 0.5, 6, 0.1, 0, 0.115, 0.08, 0.1, 0.6, 0.08, 0.66);

		if (lamp) {
			k.mat(CommonTiles.IRON).bow(bx * 0.3, h - 0.35, bz * 0.4, 0, h - 0.22, 0.55, 0, 0.34, 0.1, 0.022, 6, 4);
			lantern(k, 0, h - 0.62, 0.55);
		} else if (k.r(8) < 0.5) {
			k.mat(CommonTiles.SHELL, 0xFFEBD8C4).both(true).at(bx * 0.2, h - 0.03, bz * 0.4, 90).onSouth(-0.15, 0, 0.15, 0.28, 0, 0, 0, 1, 1).end().both(false);
		}
	}

	/** A small lantern hanging by its ring; its middle at y + 0.18. */
	private static void lantern(Kit k, double x, double y, double z) {
		k.mat(CommonTiles.IRON).latheAt(x, y, z, 6, 0.1, 0, 0.1, 0.04, 0.0, 0.04);
		k.latheAt(x, y + 0.3, z, 6, 0.13, 0, 0.05, 0.08, 0.02, 0.1);
		k.hoop(x, y + 0.42, z, 0.035, 0.01, 6, 3, 2);

		for (int i = 0; i < 4; i++) {
			double a = Math.PI / 4 + i * Math.PI / 2;
			k.box(x + Math.cos(a) * 0.1 - 0.01, y + 0.03, z + Math.sin(a) * 0.1 - 0.01, x + Math.cos(a) * 0.1 + 0.01, y + 0.31, z + Math.sin(a) * 0.1 + 0.01, Kit.SIDES);
		}

		k.mat(CommonTiles.LAMP_WARM).scale(0.3).bright().latheAt(x, y + 0.05, z, 6, 0.06, 0, 0.08, 0.08, 0.075, 0.18, 0.03, 0.24).lit();
		k.holo(CommonTiles.GLOW_SPOT, 0xFFD890, 70);
		k.at(x, y + 0.17, z).quad(Kit.p(-0.45, 0.45, 0), Kit.p(-0.45, -0.45, 0), Kit.p(0.45, -0.45, 0), Kit.p(0.45, 0.45, 0), 0, 0, 1, 1);
		k.quad(Kit.p(0, 0.45, 0.45), Kit.p(0, -0.45, 0.45), Kit.p(0, -0.45, -0.45), Kit.p(0, 0.45, -0.45), 0, 0, 1, 1).end().lit();
	}

	/** The post of a way sign, stones round its foot. */
	private static void post(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).box(-0.08, -0.2, -0.08, 0.08, 3.0, 0.08, Kit.STAND);
		k.mat(CommonTiles.IRON).lathe(4, 0.14, 3.0, 0.13, 3.05, 0, 3.16);

		for (int i = 0; i < 6; i++) {
			double a = i * 1.05 + k.r(1);
			double r = 0.17 + 0.12 * k.r(i + 2);
			k.mat(CommonTiles.ROCK).rock(Math.cos(a) * 0.3, -0.05, Math.sin(a) * 0.3, r, r * 0.9, r, (k.v + i) & 63, true);
		}

		rag(k, 0.08, 2.9, 0.0, 0.7, 0.16, 0xFFB4503E, 1);
	}

	/** The colours of the places on the signs: lighthouse, town, wharf, salt, valley, lift, gauge, jetty. */
	private static final int[] PLACES = {Kit.OCHRE, Kit.TEAL, Kit.RED, 0xFFE9E3D6, 0xFFC9BCA2, Kit.NAVY, Kit.SEA, Kit.PLUM};

	/** One arm of a way sign, pointing to the front. v % 8: which place. */
	private static void sign(Kit k) {
		int place = k.kind(8);
		int c = PLACES[place];
		double z0 = -0.12;
		double z1 = 1.0;
		k.at(0, 0, 0, 0, 0, 2.5 * (k.r(1) - 0.5)).mat(CommonTiles.WOOD_SIGN, c);
		k.box(0.085, 0, z0, 0.125, 0.36, z1);
		// The tip.
		k.quad(Kit.p(0.125, 0.36, z1), Kit.p(0.125, 0, z1), Kit.p(0.125, 0.18, z1 + 0.22), Kit.p(0.125, 0.18, z1 + 0.22), 0, 0, 0.3, 0.4);
		k.quad(Kit.p(0.085, 0.18, z1 + 0.22), Kit.p(0.085, 0.18, z1 + 0.22), Kit.p(0.085, 0, z1), Kit.p(0.085, 0.36, z1), 0, 0, 0.3, 0.4);
		k.quad(Kit.p(0.085, 0.36, z1), Kit.p(0.125, 0.36, z1), Kit.p(0.125, 0.18, z1 + 0.22), Kit.p(0.085, 0.18, z1 + 0.22), 0, 0, 0.1, 0.4);
		boolean pale = place == 3 || place == 4;
		int ink = pale ? 0xFF4A4038 : 0xFFFFFFFF;
		double u = (place & 1) * 0.5;
		double v = (place >> 1 & 1) * 0.5;
		k.mat(place < 4 ? WildsTiles.WAYS_A : WildsTiles.WAYS_B, ink);
		k.onEast(0.66, 0.02, 0.98, 0.34, 0.129, u, v, u + 0.5, v + 0.5).onWest(0.66, 0.02, 0.98, 0.34, 0.081, u, v, u + 0.5, v + 0.5);
		double row = 0.25 * (place & 3);
		k.mat(CommonTiles.SCRIPT, ink).onEast(-0.06, 0.1, 0.62, 0.27, 0.129, 0, row, 0.9, row + 0.22).onWest(-0.06, 0.1, 0.62, 0.27, 0.081, 0, row, 0.9, row + 0.22);
		k.end();
	}

	/** v % 4: how many strokes. */
	private static void milestone(Kit k) {
		int n = k.kind(4);
		double u = (n & 1) * 0.5;
		double v = (n >> 1 & 1) * 0.5;
		k.at(0, -0.1, 0, 0, 3 * (k.r(1) - 0.5), 7 * (k.r(2) - 0.5));
		k.mat(CommonTiles.ROCK).surface(1, 5, (a, b) -> Kit.p(-0.27, 0.95 - Math.max(0, 0.18 - b) - b * 0.77, 0.13 - a * 0.26));
		double[][] rim = {{-0.29, 0}, {-0.29, 0.72}, {-0.2, 0.9}, {0, 0.97}, {0.2, 0.9}, {0.29, 0.72}, {0.29, 0}};

		for (int i = 0; i + 1 < rim.length; i++) {
			k.quad(Kit.p(rim[i][0], rim[i][1], -0.13), Kit.p(rim[i][0], rim[i][1], 0.13), Kit.p(rim[i + 1][0], rim[i + 1][1], 0.13), Kit.p(rim[i + 1][0], rim[i + 1][1], -0.13), 0, 0, 0.5, 0.3);
		}

		for (int side = 0; side < 2; side++) {
			double s = side == 0 ? 1 : -1;
			k.mat(side == 0 ? WildsTiles.MILESTONE : CommonTiles.ROCK);

			for (int i = 0; i < 3; i++) {
				double[] a = rim[i];
				double[] b = rim[i + 1];
				double[] c = rim[5 - i];
				double[] d = rim[6 - i];
				Vector3f[] p = {at(b, s), at(a, s), at(d, s), at(c, s)};
				double x0 = Math.min(a[0], b[0]);

				if (side == 0) {
					face(k, p[0], p[1], p[2], p[3], u, v);
				} else {
					face(k, p[3], p[2], p[1], p[0], u, v);
				}
			}
		}

		k.end();
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.3, -0.05, 0.12, 0.6, 0.45, 2, k.r(3) * 90);
	}

	private static Vector3f at(double[] p, double side) {
		return Kit.p(p[0], p[1], 0.13 * side);
	}

	/** A piece of a milestone's face with the part of the picture that belongs there. */
	private static void face(Kit k, Vector3f a, Vector3f b, Vector3f c, Vector3f d, double u, double v) {
		k.b.quad(a, b, c, d, tx(a.x, u), ty(a.y, v), tx(b.x, u), ty(b.y, v), tx(c.x, u), ty(c.y, v), tx(d.x, u), ty(d.y, v));
	}

	private static float tx(double x, double u) {
		return (float) (u + (x + 0.29) / 0.58 * 0.5);
	}

	private static float ty(double y, double v) {
		return (float) (v + (0.97 - y) / 0.97 * 0.5);
	}

	/** The fore half of a boat standing on its cut end, open to the front: h high, w to each side, d deep. */
	private static void upright(Kit k, double h, double w, double d, int c, int seats) {
		for (int side = -1; side <= 1; side += 2) {
			double s = side;

			for (int skin = 0; skin < 2; skin++) {
				boolean outer = skin == 0;
				boolean turn = s > 0 != outer;
				double in = outer ? 1.0 : 0.94;
				Kit.Surface f = (a, b) -> {
					// a: from the gunwale round to the keel; b: from the bow (top) down.
					double t = turn ? 1 - a : a;
					double wide = w * in * Math.pow(Math.sin(Math.min(1.0, 0.12 + b * 1.0) * Math.PI / 2), 0.75);
					double lat = t * Math.PI / 2;
					return Kit.p(s * wide * Math.cos(lat), h * (1 - b) - (outer ? 0 : 0.05 * h * (1 - b)), -d * in * Math.sin(lat) * (0.35 + 0.65 * Math.sqrt(b)));
				};

				if (outer) {
					k.mat(HarbourTiles.CLINKER, c).surface(4, 6, f);
				} else {
					k.mat(HarbourTiles.HULL_INSIDE, 0xFFC8B8A4).surface(4, 6, f);
				}
			}

			// The gunwale.
			double[] line = new double[7 * 3];

			for (int i = 0; i < 7; i++) {
				double b = i / 6.0;
				line[i * 3] = s * w * 0.98 * Math.pow(Math.sin(Math.min(1.0, 0.12 + b) * Math.PI / 2), 0.75);
				line[i * 3 + 1] = h * (1 - b);
				line[i * 3 + 2] = 0;
			}

			k.mat(CommonTiles.BOARD_GREY).tube(0.03 + 0.012 * w, 4, false, line);
		}

		// Keel and stem.
		k.mat(CommonTiles.BOARD_BROWN).bar(0, 0, -d * 1.02, 0, h * 0.55, -d * 0.86, 0.05, 0.05, 4).bar(0, h * 0.55, -d * 0.86, 0, h * 1.02, -d * 0.2, 0.05, 0.04, 4).bar(0, h * 1.02, -d * 0.22, 0, h * 1.05, 0.03, 0.045, 0.045, 4);

		for (int i = 0; i < seats; i++) {
			double y = h * (0.12 + 0.3 * i);
			double ww = w * 0.9;
			k.mat(CommonTiles.WOOD_GREY).box(-ww, y, -d * 0.62, ww, y + 0.05, -0.02);
		}
	}

	/** A bow no longer than a child, set up as a shelter for a lamp and small gifts. v: its paint. */
	private static void shrine(Kit k) {
		int c = k.pick(1, Kit.TEAL, Kit.RED, Kit.OCHRE, Kit.NAVY, Kit.SEA);
		k.mat(CommonTiles.ROCK);

		for (int i = 0; i < 7; i++) {
			double a = i * 0.9 + k.r(2);
			k.rock(Math.cos(a) * 0.5, -0.1, Math.sin(a) * 0.4 - 0.1, 0.3, 0.34 + 0.1 * k.r(i + 3), 0.28, (k.v + i) & 63, true);
		}

		k.at(0, 0.22, 0, 0, 0, 3 * (k.r(4) - 0.5));
		upright(k, 1.75, 0.46, 0.5, c, 0);
		k.mat(CommonTiles.BOARD_GREY).box(-0.42, 0.34, -0.36, 0.42, 0.38, 0.06);
		k.mat(CommonTiles.IRON).bar(0, 1.56, -0.1, 0, 1.3, -0.1, 0.01, 0.01, 3);
		lantern(k, 0, 0.88, -0.1);
		k.mat(CommonTiles.SHELL, 0xFFE8C8B4).ball(-0.25, 0.4, -0.05, 0.08, 0.06, 0.07, 6, 3, 0, 90).ball(0.27, 0.4, -0.12, 0.06, 0.05, 0.06, 6, 3, 0, 90);
		k.cross(UpperTiles.FLOWERS, 0xFFFFFFFF, 0.17, 0.38, -0.1, 0.24, 0.28, 2, 20);
		k.mat(HomeTiles.WAX, 0xFFF0E4C8).post(-0.12, -0.02, 0.38, 0.47, 0.025, 0.02, 5);
		k.end();
		rag(k, 0.05, 1.95, 0.02, 0.6, 0.14, 0xFFE4DCC8, 1);
		rag(k, 0.05, 1.86, 0.02, 0.5, 0.14, 0xFF4F8F88, 2);
	}

	/** A whole boat set on its stern as one sets a stone, its hollow to the front. v: its paint and name; v % 3 == 1: a seat in it. */
	private static void boatUp(Kit k) {
		int c = k.pick(1, Kit.TEAL, Kit.RED, Kit.OCHRE, Kit.NAVY, Kit.SEA, Kit.SALT, Kit.PLUM);
		double h = 3.9 + 0.8 * k.r(2);
		k.at(0, -0.15, 0, 0, 2.5 * (k.r(3) - 0.4), 5 * (k.r(4) - 0.5));
		upright(k, h, 0.95, 0.95, c, 0);

		if (k.kind(3) == 1) {
			k.mat(CommonTiles.WOOD_GREY).box(-0.85, 0.6, -0.72, 0.85, 0.66, -0.02);
			k.mat(CommonTiles.BOARD_GREY).box(-0.8, 0, -0.5, -0.7, 0.6, -0.1).box(0.7, 0, -0.5, 0.8, 0.6, -0.1);
		} else {
			k.mat(CommonTiles.WOOD_GREY).box(-0.86, 1.25, -0.6, 0.86, 1.3, -0.12);
			k.mat(CommonTiles.SHELL, 0xFFEBD8C4).ball(0.3, 1.3, -0.3, 0.1, 0.08, 0.1, 6, 3, 0, 90);
			k.mat(HomeTiles.WAX, 0xFFF0E4C8).post(-0.3, -0.3, 1.3, 1.46, 0.035, 0.03, 5).post(-0.18, -0.36, 1.3, 1.4, 0.03, 0.025, 5);
		}

		k.mat(UpperTiles.BOW_NAMES, 0xFFF0E8D4).both(true);
		double u = 0.5 * (k.v & 1);
		double v = 0.5 * (k.v >> 1 & 1);
		k.onSouth(-0.5, 2.05, 0.5, 2.85, -0.42, u, v, u + 0.5, v + 0.5).both(false);
		k.end();

		for (int i = 0; i < 7; i++) {
			double a = i * 0.9 + k.r(5);
			double r = 0.26 + 0.16 * k.r(i + 10);
			k.mat(CommonTiles.ROCK_SALT).rock(Math.cos(a) * 0.95, -0.1, Math.sin(a) * 0.8 - 0.35, r, r * 0.8, r, (k.v + i * 3) & 63, true);
		}
	}

	// --- The races ------------------------------------------------------------------------------------------

	/** Banded poles beside the gates. v % 3: which course (a wave, a bone, a moon with a lamp). */
	private static void racePole(Kit k) {
		int course = k.kind(3);
		int c = new int[] {0xFF3E688A, 0xFFA44234, 0xFF3A3C4C}[course];
		double h = 3.4;

		for (int i = 0; i < 5; i++) {
			k.mat(CommonTiles.PAINT, i % 2 == 0 ? c : 0xFFE8DFCC).post(0, 0, -0.1 + i * 0.7, 0.6 + i * 0.7, 0.07, 0.07, 6);
		}

		k.mat(CommonTiles.PAINT, 0xFFDE803E).ball(0, h + 0.05, 0, 0.12, 7, 5);
		double u = 0.5 * (course & 1);
		double v = 0.5 * (course >> 1);
		k.mat(WildsTiles.RACE_FLAGS).both(true);
		k.surface(5, 2, (a, b) -> Kit.p(0.05 + a * 1.25, h - 0.1 - b * 0.85 - 0.16 * a * a, 0.13 * Math.sin(a * 6 + k.v) * a), null, u, v, u + 0.5, v + 0.5);
		k.both(false);

		for (int i = 0; i < 3; i++) {
			double a = i * 2.1;
			k.mat(CommonTiles.ROCK_SALT).rock(Math.cos(a) * 0.2, -0.08, Math.sin(a) * 0.2, 0.24, 0.22, 0.22, (k.v + i) & 63, true);
		}

		if (course == 2) {
			k.mat(CommonTiles.IRON).bow(0, h - 1.2, 0, 0, h - 1.05, 0.42, 0, 0.3, 0.06, 0.02, 5, 4);
			lantern(k, 0, h - 1.48, 0.42);
		}
	}

	/** A board with arrows where a course turns sharply; v & 1: to its left as one looks at it, else to its right. */
	private static void raceTurn(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).box(-1.05, -0.2, -0.05, -0.93, 1.75, 0.05, Kit.STAND).box(0.93, -0.2, -0.05, 1.05, 1.75, 0.05, Kit.STAND);
		k.mat(CommonTiles.WOOD_SIGN, 0xFFF0E8D8).box(-1.3, 0.85, 0.05, 1.3, 1.6, 0.1);
		double s = (k.v & 1) == 0 ? 1 : -1;
		k.mat(CommonTiles.PAINT, 0xFFB4503E);

		for (int i = 0; i < 3; i++) {
			double x = -0.8 + i * 0.75;
			double z = 0.105;
			double t = x + 0.2 * s;
			double f = x - 0.12 * s;
			double w = 0.2 * s;

			if (s > 0) {
				k.quad(Kit.p(f, 1.55, z), Kit.p(t, 1.22, z), Kit.p(t + w, 1.22, z), Kit.p(f + w, 1.55, z), 0, 0, 0.3, 0.4);
				k.quad(Kit.p(t, 1.23, z), Kit.p(f, 0.9, z), Kit.p(f + w, 0.9, z), Kit.p(t + w, 1.23, z), 0, 0, 0.3, 0.4);
			} else {
				k.quad(Kit.p(f + w, 1.55, z), Kit.p(t + w, 1.22, z), Kit.p(t, 1.22, z), Kit.p(f, 1.55, z), 0, 0, 0.3, 0.4);
				k.quad(Kit.p(t + w, 1.23, z), Kit.p(f + w, 0.9, z), Kit.p(f, 0.9, z), Kit.p(t, 1.23, z), 0, 0, 0.3, 0.4);
			}
		}

		// (Somebody did not turn.)
		if (k.r(1) < 0.5) {
			k.mat(CommonTiles.BOARD_GREY).at(0.4, 0.0, 0.7, 30).box(-0.5, 0, -0.08, 0.5, 0.04, 0.08).end();
		}
	}

	/** One big arrow on a board outside a bend, in the course's colour. v & 1: to its left as one looks at it, else to its right; v / 2: which course (the night one shines). */
	private static void raceChevron(Kit k) {
		int course = (k.v >> 1) % 3;
		int c = new int[] {0xFF2F5F88, 0xFFB23E2C, 0xFF20222E}[course];
		k.mat(CommonTiles.BOARD_GREY).box(-0.72, -0.35, -0.06, -0.6, 2.05, 0.04, Kit.STAND).box(0.6, -0.35, -0.06, 0.72, 2.05, 0.04, Kit.STAND);
		k.mat(CommonTiles.PAINT, 0xFFF2EAD6).box(-0.95, 0.72, 0.04, 0.95, 1.98, 0.09);
		double s = (k.v & 1) == 0 ? 1 : -1;
		double z = 0.095;

		// (Two strokes that meet in a point.)
		for (int i = 0; i < 2; i++) {
			double b = -0.62 + i * 0.62;
			double y0 = 0.82;
			double y1 = 1.35;
			double y2 = 1.88;

			if (course == 2) {
				k.mat(CommonTiles.PAINT, 0xFFFFB85A).bright();
			} else {
				k.mat(CommonTiles.PAINT, c);
			}

			double p0 = s * b;
			double p1 = s * (b + 0.34);
			double p2 = s * (b + 0.30);
			double p3 = s * (b + 0.64);

			if (s > 0) {
				k.quad(Kit.p(p0, y2, z), Kit.p(p2, y1, z), Kit.p(p3, y1, z), Kit.p(p1, y2, z), 0, 0, 0.3, 0.4);
				k.quad(Kit.p(p2, y1, z), Kit.p(p0, y0, z), Kit.p(p1, y0, z), Kit.p(p3, y1, z), 0, 0, 0.3, 0.4);
			} else {
				k.quad(Kit.p(p1, y2, z), Kit.p(p3, y1, z), Kit.p(p2, y1, z), Kit.p(p0, y2, z), 0, 0, 0.3, 0.4);
				k.quad(Kit.p(p3, y1, z), Kit.p(p1, y0, z), Kit.p(p0, y0, z), Kit.p(p2, y1, z), 0, 0, 0.3, 0.4);
			}

			k.lit();
		}
	}

	/** Three blocks of rope between two short poles, with rags on it: outside the bends. v % 3: which course. */
	private static void raceRope(Kit k) {
		int c = new int[] {0xFF4A7FA8, 0xFFB4503E, 0xFFE0A24A}[k.kind(3)];

		for (int side = -1; side <= 1; side += 2) {
			k.mat(WildsTiles.BLEACHED, 0xFFE8DCC8).post(side * 1.5, 0, -0.5, 0.98 + 0.06 * k.r(side + 3), 0.05, 0.04, 5);
		}

		k.mat(CommonTiles.ROPE).rope(-1.5, 0.92, 0, 1.5, 0.92, 0, 0.1, 0.022);
		k.rope(-1.5, 0.5, 0, 1.5, 0.5, 0, 0.08, 0.018);

		for (int i = 0; i < 5; i++) {
			double x = -1.2 + i * 0.6;
			double y = 0.92 - 0.1 * (1.0 - x * x / 2.25);
			double w = 0.17;
			double l = 0.34 + 0.08 * k.r(i + 7);
			double sway = 0.1 * (k.r(i + 20) - 0.5);
			k.mat(CommonTiles.PAINT, i % 2 == 0 ? c : 0xFFF0E8D4).both(true);
			k.quad(Kit.p(x - w, y, 0.0), Kit.p(x - w * 0.2 + sway, y - l, 0.04), Kit.p(x + w * 0.2 + sway, y - l, 0.04), Kit.p(x + w, y, 0.0), 0, 0, 0.3, 0.3);
			k.both(false);
		}
	}

	/** A low stake at the edge of a course with a glass in it. v & 1: red (left) or green (right). */
	private static void raceStake(Kit k) {
		int c = (k.v & 1) == 0 ? 0xFFC84A36 : 0xFF3F9A72;
		k.mat(CommonTiles.PAINT, 0xFFF0E8D4).post(0, 0, -0.4, 0.62, 0.075, 0.07, 6);
		k.mat(CommonTiles.PAINT, c).post(0, 0, 0.62, 0.92, 0.078, 0.07, 6);
		k.mat(CommonTiles.PAINT, k.v % 2 == 0 ? 0xFFFF6A4E : 0xFF66E0A4).bright().ball(0, 0.96, 0, 0.07, 6, 4).lit();
	}

	/** v % 4: a dead fish, a wave crossed out, a hand, somebody falling. */
	private static void warning(Kit k) {
		k.at(0, 0, 0, 0, 0, 9 * (k.r(1) - 0.5));
		k.mat(CommonTiles.RUST).box(-0.05, -0.3, -0.05, 0.05, 2.1, 0.05, Kit.STAND);
		k.mat(CommonTiles.PAINT, k.pick(2, 0xFFD2A03E, 0xFFB4503E)).bev(-0.5, 1.15, 0.05, 0.5, 2.05, 0.1, 0.02, Kit.ALL);
		k.mat(WildsTiles.WARNINGS, 0xFF3C342E).quarter(k.kind(4), -0.38, 1.22, 0.38, 1.98, 0.105);
		k.end();
	}

	/** The timetable of a ferry that has not come for a long time. */
	private static void timetable(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).box(-0.72, -0.2, -0.06, -0.6, 2.35, 0.06, Kit.STAND).box(0.6, -0.2, -0.06, 0.72, 2.35, 0.06, Kit.STAND);
		k.mat(CommonTiles.WOOD_PAINTED, Kit.TEAL).box(-0.62, 0.95, -0.03, 0.62, 2.12, 0.03);
		k.mat(WildsTiles.FERRY).onSouth(-0.52, 1.02, 0.52, 2.06, 0.036, 0, 0, 1, 1);
		k.mat(CommonTiles.WOOD_GREY);
		k.at(0, 2.32, 0.0, 0, 24, 0).box(-0.95, 0, 0, 0.95, 0.04, 0.42).end();
		k.at(0, 2.32, 0.0, 0, -24, 0).box(-0.95, 0, -0.42, 0.95, 0.04, 0).end();
	}

	// --- What fell from the sky ------------------------------------------------------------------------------

	/** The ball of a fighter, sunk into the ground, its round window to the front, the hatch open. */
	private static void tieBall(Kit k) {
		k.at(0, 0.85, 0, 0, 16, 9);
		k.mat(ShipsTiles.FIGHTER, 0xFFC8CACC).ball(0, 0, 0, 1.55, 14, 9);
		k.mat(ShipsTiles.FIGHTER_DARK).at(0, 0, 1.28, 0, 90, 0).lathe(14, 1.02, -0.04, 1.02, 0.16, 0.86, 0.2, 0.86, 0.1).end();
		k.mat(WildsTiles.WHEEL_WINDOW).onSouth(-0.88, -0.88, 0.88, 0.88, 1.42, 0, 0, 1, 1);
		// The hatch.
		k.mat(ShipsTiles.FIGHTER_DARK).at(0, 1.42, -0.2, 0, -8, 0).lathe(10, 0.62, 0, 0.62, 0.16, 0.5, 0.18, 0.5, 0.06, 0, 0.05).end();
		k.mat(ShipsTiles.FIGHTER, 0xFFB4B6B8).at(0, 1.55, -0.85, 0, -62, 0).lathe(10, 0.6, 0, 0.6, 0.08, 0, 0.1).end();
		// Torn arms to both sides.
		k.mat(ShipsTiles.FIGHTER_DARK).bar(1.3, 0, 0, 2.1, 0.1, 0.05, 0.42, 0.3, 8).bar(-1.3, 0, 0, -1.75, -0.05, 0, 0.42, 0.36, 8);

		for (int i = 0; i < 5; i++) {
			double a = i * 1.3;
			k.mat(CommonTiles.CABLES).soft(0.03, 4, 2.0, 0.1 + 0.2 * Math.cos(a), 0.2 * Math.sin(a), 2.35, 0.1 + 0.3 * Math.cos(a), 0.3 * Math.sin(a), 2.5 + 0.1 * i, -0.3 - 0.1 * i, 0.45 * Math.sin(a));
		}

		k.end();
		k.spot(ImperialTiles.SCORCH, 0xFFFFFFFF, 0, 0.03, 0.4, 7.5);
		// Sand it pushed up.
		k.mat(CommonTiles.RUBBLE).rock(-0.8, -0.25, -1.4, 1.2, 0.7, 0.7, 5, true).rock(0.9, -0.25, -1.3, 1.0, 0.6, 0.6, 9, true);
	}

	/** One of its wings, a six-sided panel, standing where it fell. v & 1: torn. */
	private static void tieWing(Kit k) {
		boolean torn = (k.v & 1) == 1;
		double[][] p = {{0, 3.1}, {1.75, 1.6}, {1.75, -1.6}, {0, -3.1}, {-1.75, -1.6}, {-1.75, 1.6}};
		k.at(0, 1.9, 0, 0, torn ? 26 : 12, torn ? 38 : -14);

		for (int i = 0; i < 6; i++) {
			if (torn && i > 3) {
				continue;
			}

			double[] a = p[i];
			double[] b = p[(i + 1) % 6];
			int tile = torn && (i == 0 || i == 3) ? WildsTiles.VANE_TORN : WildsTiles.VANE;
			k.mat(tile);

			for (int side = 0; side < 2; side++) {
				double z = side == 0 ? 0.05 : -0.05;
				List<Vector3f> piece = new ArrayList<>();
				piece.add(Kit.p(0, 0, z));
				piece.add(Kit.p(b[0], b[1], z));
				piece.add(Kit.p(a[0], a[1], z));

				if (side == 1) {
					java.util.Collections.reverse(piece);
				}

				if (tile == WildsTiles.VANE_TORN) {
					Vector3f o = piece.get(0);
					Vector3f x = piece.get(1);
					Vector3f y = piece.get(2);
					k.quad(o, x, y, y, 0, 0, 1, 1);
				} else {
					k.scale(1.6).poly(piece, Kit.p(0, 0, side == 0 ? 1 : -1));
				}
			}

			k.mat(ShipsTiles.FIGHTER, 0xFFA8ACB0).beam(a[0], a[1], 0, b[0], b[1], 0, 0.16, 0.16);
			k.beam(0, 0, 0, a[0], a[1], 0, 0.12, 0.18);
		}

		k.mat(ShipsTiles.FIGHTER_DARK).at(0, 0, 0, 0, 90, 0).lathe(8, 0.5, -0.16, 0.5, 0.16, 0.36, 0.2, 0, 0.2).end();
		k.at(0, 0, 0, 0, -90, 0).lathe(8, 0.5, 0.0, 0.36, 0.2, 0, 0.2).end();
		k.end();
		k.mat(CommonTiles.RUBBLE).rock(0, -0.2, 0.3, 1.3, 0.6, 0.6, k.v & 31, true).rock(-0.9, -0.2, -0.3, 0.8, 0.5, 0.6, 8, true);
	}

	/** An escape pod somebody made a bedroom of; one walks in from the front. */
	private static void pod(Kit k) {
		double r = 1.42;
		k.at(0, r - 0.32, 0, 0, 0, 5);
		// Its skin, open below the floor's edge in front; the inside lined.
		k.at(0, 0, 0, 0, 90, 0);
		k.mat(CommonTiles.PAINT_PANEL, 0xFFE8E2D6).lathe(16, 0.0, -2.35, 0.7, -2.25, 1.15, -1.95, r, -1.5, r, -0.4);
		k.mat(CommonTiles.PAINT, 0xFFD0783E).lathe(16, r + 0.005, -0.4, r + 0.005, 0.1);
		k.mat(CommonTiles.PAINT_PANEL, 0xFFE8E2D6).lathe(16, r, 0.1, r, 1.45);
		k.mat(ShipsTiles.BURNT, 0xFFB0A8A0).lathe(16, r + 0.03, 1.4, r + 0.03, 1.62, r - 0.12, 1.62, r - 0.12, 1.4);
		k.mat(ImperialTiles.FELT, 0xFFCDB89A).lathe(16, r - 0.12, 1.5, r - 0.12, -1.4, 0.0, -1.7);
		k.end();
		// Burn marks, pictures.
		k.mat(WildsTiles.WING_MARKS, 0xFF6A4030).both(true);
		k.quad(Kit.p(r + 0.012, 0.45, 1.2), Kit.p(r + 0.02, -0.35, 1.2), Kit.p(r + 0.02, -0.35, 0.4), Kit.p(r + 0.012, 0.45, 0.4), 0.5, 0, 1, 0.5);
		k.both(false);
		// The floor and what is in it.
		double y = -r + 0.42;
		k.mat(CommonTiles.WOOD_GREY).box(-0.88, y - 0.05, -1.7, 0.88, y, 1.5);
		k.mat(CommonTiles.BOARD_BROWN).box(-0.78, y, -1.65, 0.12, y + 0.3, 0.45);
		k.mat(HomeTiles.TICKING).bev(-0.76, y + 0.3, -1.62, 0.1, y + 0.45, 0.43, 0.04);
		k.mat(HomeTiles.QUILT).bev(-0.8, y + 0.41, -1.05, 0.14, y + 0.52, 0.47, 0.04);
		k.mat(HomeTiles.LINEN).bev(-0.62, y + 0.44, -1.58, 0.0, y + 0.6, -1.2, 0.06);
		k.mat(CommonTiles.BOARD_GREY).box(0.45, y + 0.75, -1.3, 1.26, y + 0.79, 0.5);
		k.mat(HomeTiles.CROCKERY).latheAt(0.7, y + 0.79, 0.2, 7, 0.05, 0, 0.06, 0.1, 0.05, 0.1, 0.045, 0.02);
		k.mat(HomeTiles.BOOK_COVER, 0xFF7A5A8A).box(0.6, y + 0.79, -0.4, 0.85, y + 0.84, -0.1);
		k.mat(HomeTiles.BOOK_COVER, 0xFF5A8A7A).box(0.62, y + 0.84, -0.38, 0.83, y + 0.88, -0.12);
		k.mat(HomeTiles.DRAWINGS).both(true).quad(Kit.p(1.17, y + 1.55, -0.2), Kit.p(1.29, y + 1.1, -0.2), Kit.p(1.29, y + 1.1, -0.7), Kit.p(1.17, y + 1.55, -0.7), 0, 0, 0.5, 0.5).both(false);
		k.mat(CommonTiles.ROPE).bar(0, r - 0.15, 0.5, 0, r - 0.4, 0.5, 0.012, 0.012, 3);
		lantern(k, 0, r - 0.84, 0.5);
		k.end();
		// The hatch became a doorstep, a sail an awning.
		k.mat(CommonTiles.PAINT_PANEL, 0xFFD8D0C0).at(0.1, 0.0, 2.35, 8, 0, 0).lathe(12, 0.95, -0.05, 0.95, 0.08, 0.85, 0.12, 0, 0.12).end();
		k.mat(CommonTiles.BOARD_GREY).bar(-1.35, -0.2, 3.1, -1.3, 2.05, 3.05, 0.05, 0.04, 5).bar(1.45, -0.2, 3.0, 1.35, 2.15, 3.0, 0.05, 0.04, 5);
		k.mat(CommonTiles.CANVAS_WORN, 0xFFD8B07A).both(true).scale(0);
		k.surface(4, 4, (a, b) -> Kit.p(-1.4 + 2.8 * a, 2.45 - 0.35 * b - 0.22 * Math.sin(b * Math.PI) * (0.4 + 0.6 * Math.sin(a * Math.PI)) - 0.12 * (1 - Math.sin(a * Math.PI)), 1.2 + 2.0 * b));
		k.both(false);
	}

	/** A white cold box, miles from any kitchen. It still hums. */
	private static void coldbox(Kit k) {
		k.at(0, -0.07, 0, 0, -3, 4);
		k.mat(HomeTiles.ENAMEL, 0xFFF2EEE2).bev(-0.45, 0.06, -0.4, 0.45, 1.75, 0.34, 0.06, Kit.ALL);
		k.mat(HomeTiles.ENAMEL, 0xFFFFFFFF).bev(-0.45, 0.62, 0.35, 0.45, 1.75, 0.44, 0.045, Kit.ALL).bev(-0.45, 0.08, 0.35, 0.45, 0.59, 0.44, 0.045, Kit.ALL);
		k.mat(CommonTiles.STEEL).bev(-0.38, 0.85, 0.46, -0.33, 1.25, 0.52, 0.015, Kit.ALL).box(-0.375, 0.9, 0.44, -0.335, 0.94, 0.47).box(-0.375, 1.16, 0.44, -0.335, 1.2, 0.47);
		k.bev(-0.15, 0.48, 0.45, 0.15, 0.52, 0.5, 0.01, Kit.ALL);
		k.mat(WildsTiles.NOTE).onSouth(-0.16, 1.12, 0.26, 1.58, 0.447, 0, 0, 1, 1);
		k.mat(CommonTiles.PAINT, 0xFF7FE0A0).bright().box(0.32, 1.64, 0.44, 0.36, 1.68, 0.45).lit();
		k.mat(CommonTiles.LOUVRE, 0xFFC8C4B8).onSouth(-0.36, 0.12, 0.36, 0.3, 0.447, 0, 0, 1, 0.4);
		k.end();
		// A cable that goes into the sand.
		k.mat(CommonTiles.PAINT, 0xFF3A3632).soft(0.025, 4, -0.42, 0.25, -0.35, -0.75, 0.05, -0.5, -1.1, 0.03, -0.1, -1.6, 0.02, -0.4, -1.9, -0.1, -0.3);
		k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, 0.2, 0.015, 0.3, 1.8);
	}

	// --- Made to be there --------------------------------------------------------------------------------------

	/** Pipes the wind plays on: exhausts, masts, a gun's barrel. Along x. v & 1: the small one. */
	private static void organ(Kit k) {
		boolean small = (k.v & 1) == 1;
		int n = small ? 5 : 9;
		double step = small ? 0.5 : 0.56;
		int[] tiles = {HarbourTiles.BRONZE, CommonTiles.PIPE, CommonTiles.STEEL, CommonTiles.RUST, DeepTiles.BRASS, HarbourTiles.HEAT_METAL};

		for (int i = 0; i < n; i++) {
			double x = (i - (n - 1) / 2.0) * step;
			double t = i / (double) (n - 1);
			double h = (small ? 1.4 : 2.2) + (small ? 1.5 : 3.6) * Math.pow(t, 1.4) + 0.2 * k.r(i);
			double r = 0.13 + 0.09 * t;
			double z = 0.35 * Math.sin(t * Math.PI);
			double lean = 0.03 * (k.r(i + 20) - 0.5) * h;
			k.mat(tiles[(int) (k.r(i + 40) * tiles.length)]);
			k.at(x + lean, 0, z, 90, 0, 0);
			k.lathe(9, r * 0.72, 0.0, r * 0.72, 0.3, r, 0.42, r, h, r * 1.12, h + 0.02, r * 1.12, h + 0.08, r * 0.84, h + 0.08, r * 0.84, h - 0.5, 0, h - 0.5);
			// Its mouth, cut like a flute's.
			k.mat(CommonTiles.IRON, 0xFF2A2826).at(0, 0.62, r * 0.93).onSouth(-r * 0.55, 0, r * 0.55, 0.17, 0.012, 0, 0, 0.4, 0.3).end();
			k.mat(CommonTiles.STEEL).at(0, 0.8, r * 0.95, 0, 28, 0).box(-r * 0.6, 0, 0, r * 0.6, 0.015, 0.12).end();
			k.end();
		}

		double w = (n - 1) * step / 2 + 0.35;
		k.mat(CommonTiles.BOARD_GREY).box(-w, 1.05, -0.32, w, 1.2, -0.2).box(-w, 0.18, -0.3, w, 0.32, -0.18);

		for (double x : new double[] {-w + 0.1, w - 0.1}) {
			k.box(x - 0.09, -0.25, -0.42, x + 0.09, 1.7, -0.24, Kit.STAND);
			k.beam(x, 1.2, -0.3, x, -0.1, -1.3, 0.12, 0.12);
		}

		for (int i = 0; i < n; i++) {
			k.mat(CommonTiles.ROPE).hoop((i - (n - 1) / 2.0) * step, 1.12, 0.35 * Math.sin(i / (double) (n - 1) * Math.PI) * 0.9, 0.24, 0.025, 7, 3, 1);
		}

		for (int i = 0; i < 6; i++) {
			double r = 0.3 + 0.2 * k.r(i + 60);
			k.mat(CommonTiles.ROCK).rock((i / 5.0 - 0.5) * w * 2, -0.1, 0.5 - 0.4 * k.r(i + 70), r, r * 0.7, r, (k.v + i) & 63, true);
		}

		rag(k, w, 1.65, -0.3, 0.9, 0.18, 0xFFB4503E, 1);
		rag(k, w, 1.5, -0.3, 0.7, 0.16, 0xFFD9A94E, 2);
	}

	/** The old sign, laid into the ground, five blocks across. */
	private static void seven(Kit k) {
		k.mat(DeepTiles.CHOIR_WORN).lathe(21, 2.45, -0.2, 2.45, 0.03, 2.35, 0.06);
		k.scale(1.3).disc(0, 0.06, 0, 2.35, 21, true).scale(1);
		k.mat(UpperTiles.STAR_SEVEN).onTop(-2.2, -2.2, 2.2, 2.2, 0.066, 0, 0, 1, 1);
	}

	/** A standing stone with one of the ten hours of the tide. v % 10. */
	private static void hours(Kit k) {
		int i = k.kind(10);
		double h = 1.7 + 0.5 * k.r(1);
		k.at(0, 0, 0, 0, -3 + 5 * k.r(2), 5 * (k.r(3) - 0.5));
		k.mat(CommonTiles.ROCK_SALT).surface(8, 4, (a, b) -> {
			int n = Math.round(a * 8) % 8;
			double lon = -Math.PI * 2 * (n + 0.5) / 8;
			double wide = b < 0.01 ? 0.5 : b < 0.3 ? 0.86 : 1.0;
			return Kit.p(Math.cos(lon) * 0.5 * wide, -0.3 + (h + 0.3) * (1 - b), Math.sin(lon) * 0.27 * wide);
		});
		k.mat(CommonTiles.ROCK_SALT).disc(0, h - 0.03, 0, 0.25, 8, true);
		double u = (i % 5) * 13 / 64.0;
		double v = (i / 5) * 32 / 64.0;
		k.mat(WildsTiles.HOURS, 0xFF2E2A28).onSouth(-0.26, h * 0.42, 0.26, h * 0.42 + 0.62, 0.262, u, v, u + 11.5 / 64, v + 27 / 64.0);
		k.end();
	}

	/** A board on one long rope; the prop's foot is where it is tied, nine blocks up. */
	private static void ropeSwing(Kit k) {
		double l = 7.6;
		k.mat(CommonTiles.ROPE).bar(0, 0.35, 0, 0.5, -l * 0.5, 0.1, 0.035, 0.035, 5).bar(0.5, -l * 0.5, 0.1, 0.8, -l, 0.12, 0.035, 0.035, 5);
		k.ball(0.8, -l - 0.07, 0.12, 0.08, 6, 4);
		k.at(0.8, -l, 0.12, 25, 0, 6).mat(CommonTiles.BOARD_BROWN).bev(-0.38, -0.02, -0.12, 0.38, 0.03, 0.12, 0.01, Kit.ALL).end();
		k.mat(CommonTiles.ROPE).hoop(0, 0.02, 0, 0.09, 0.035, 8, 4, 0);
	}

	/** Houses for birds on a pole. v % 3: one, three, a whole village of seven; the rest: paint and height. */
	private static void birdhouse(Kit k) {
		int n = new int[] {1, 3, 7}[k.kind(3)];
		double h = (n == 1 ? 1.7 : n == 3 ? 2.4 : 3.6) + 0.6 * k.r(1);
		k.mat(CommonTiles.BOARD_GREY).box(-0.06, -0.3, -0.06, 0.06, h, 0.06, Kit.STAND);

		if (n > 1) {
			k.box(-0.75, h - 0.75, -0.05, 0.75, h - 0.66, 0.05);
		}

		if (n > 3) {
			k.box(-0.05, h - 1.55, -0.7, 0.05, h - 1.46, 0.7).box(-0.65, h - 1.55, -0.05, 0.65, h - 1.46, 0.05);
		}

		double[][] at = {{0, 0, 0}, {-0.62, -0.66, 0}, {0.62, -0.66, 0}, {0.52, -1.46, 0}, {-0.52, -1.46, 0}, {0, -1.46, 0.58}, {0, -1.46, -0.58}};

		for (int i = 0; i < n; i++) {
			int c = k.pick(i + 3, Kit.PAINTS);
			k.at(at[i][0], h + at[i][1], at[i][2], i == 5 ? 0 : i == 6 ? 180 : 30 * (k.r(i + 20) - 0.5));
			double w = 0.2;
			k.mat(CommonTiles.WOOD_PAINTED, c).box(-w, 0, -w, w, 0.34, w);
			// Gables and roof.
			k.quad(Kit.p(0, 0.54, w), Kit.p(-w, 0.34, w), Kit.p(w, 0.34, w), Kit.p(0, 0.54, w), 0, 0, 0.4, 0.3).quad(Kit.p(0, 0.54, -w), Kit.p(w, 0.34, -w), Kit.p(-w, 0.34, -w), Kit.p(0, 0.54, -w), 0, 0, 0.4, 0.3);
			k.mat(CommonTiles.WOOD_GREY).at(0, 0.56, 0, 0, 0, -45).box(0, -0.03, -w - 0.07, 0.36, 0, w + 0.07).end();
			k.at(0, 0.56, 0, 0, 0, 45).box(-0.36, -0.03, -w - 0.07, 0, 0, w + 0.07).end();
			k.mat(CommonTiles.IRON, 0xFF1C1A18).at(0, 0.2, w + 0.004, 0, 90, 0).disc(0, 0, 0, 0.075, 8, true).end();
			k.mat(CommonTiles.BOARD_BROWN).bar(0, 0.07, w, 0, 0.07, w + 0.13, 0.014, 0.014, 4);
			k.end();
		}

		k.mat(CommonTiles.ROCK).rock(0.12, -0.08, 0.1, 0.25, 0.22, 0.2, k.v & 63, true).rock(-0.14, -0.08, -0.06, 0.22, 0.2, 0.24, (k.v + 3) & 63, true);
	}

	/** A salt sledge on runners of whale rib, along z. v % 3: 0 laden, 1 empty, 2 broken down, its load run out. */
	private static void sledge(Kit k) {
		int kind = k.kind(3);
		k.at(0, kind == 2 ? -0.05 : 0, 0, 0, 0, kind == 2 ? 11 : 0);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.BONE).tube(0.075, 5, false, s * 0.72, 0.07, -1.7, s * 0.72, 0.06, 0.6, s * 0.72, 0.16, 1.3, s * 0.72, 0.5, 1.8, s * 0.7, 0.85, 1.92);
			k.mat(CommonTiles.BOARD_GREY);

			for (int i = 0; i < 4; i++) {
				k.box(s * 0.72 - 0.05, 0.1, -1.5 + i * 0.85, s * 0.72 + 0.05, 0.48, -1.4 + i * 0.85);
			}
		}

		for (int i = 0; i < 9; i++) {
			if (kind == 2 && (i == 3 || i == 6)) {
				continue;
			}

			k.mat(CommonTiles.BOARD_GREY).board(-0.85, 0.48, -1.65 + i * 0.36, 0.85, 0.54, -1.33 + i * 0.36);
		}

		k.mat(CommonTiles.BOARD_BROWN).beam(-0.72, 0.85, 1.92, 0.72, 0.85, 1.92, 0.07, 0.07);
		k.mat(CommonTiles.ROPE).soft(0.03, 4, 0, 0.85, 1.95, 0.1, 0.25, 2.4, -0.2, 0.06, 2.9, 0.3, 0.05, 3.4);

		if (kind == 0) {
			k.mat(CommonTiles.CANVAS, Kit.pickOf(k, 1)).surface(8, 6, (a, b) -> {
				double u = (a - 0.5) * 2;
				double v = (b - 0.5) * 2;
				double up = Math.max(0, (1 - Math.pow(Math.abs(u), 3.2)) * (1 - Math.pow(Math.abs(v), 4)));
				return Kit.p(u * 0.88, 0.55 + up * (0.78 + 0.1 * Math.sin(v * 7 + u * 3)), v * 1.5 + 0.02);
			});
			k.mat(CommonTiles.ROPE);

			for (int i = 0; i < 3; i++) {
				double z = -0.85 + i * 0.85;
				k.tube(0.02, 3, false, -0.9, 0.5, z, -0.76, 1.14, z, -0.35, 1.4, z, 0.35, 1.4, z, 0.76, 1.14, z, 0.9, 0.5, z);
			}
		} else if (kind == 1) {
			k.mat(CommonTiles.ROPE_COIL).both(false).onTop(-0.6, -1.2, 0.1, -0.5, 0.56, 0, 0, 1, 1);
			k.mat(CommonTiles.BURLAP).bev(0.1, 0.54, 0.3, 0.7, 0.7, 0.95, 0.06);
		}

		k.end();

		if (kind == 2) {
			k.mat(CommonTiles.GRAIN).heap(1.15, 0, -0.3, 1.3, 0.55, 1.5, k.v & 31, 0.5);
			k.mat(CommonTiles.BURLAP).rock(0.95, 0.15, -0.5, 0.42, 0.3, 0.5, 4, true).rock(1.4, 0.05, 0.5, 0.4, 0.28, 0.45, 6, true);
		}
	}

	/** Tongues of sand that a great heat turned to glass, leaning out from the middle (to the front). */
	private static void glass(Kit k) {
		int n = 4 + (int) (k.r(1) * 4);

		for (int i = 0; i < n; i++) {
			double x = (i - n / 2.0) * 0.5 + 0.4 * k.r(i + 2);
			double z = 0.5 * (k.r(i + 12) - 0.5);
			double h = 0.5 + 1.6 * k.r(i + 22) * k.r(i + 32) + (i == n / 2 ? 0.8 : 0);
			double w = 0.18 + 0.1 * h;
			double lx = 0.3 * h * (k.r(i + 42) - 0.5);
			double lz = h * (0.3 + 0.4 * k.r(i + 52));

			if (i % 3 == 1) {
				k.glass(WildsTiles.MOLTEN, 0xFFB8F0D0, 175);
			} else {
				k.mat(WildsTiles.MOLTEN, Kit.shade(0xFFFFFFFF, 0.9 + 0.3 * k.r(i + 62)));
			}

			Vector3f top = Kit.p(x + lx, h, z + lz);
			Vector3f[] f = {Kit.p(x - w, -0.1, z), Kit.p(x, -0.1, z + w * 0.8), Kit.p(x + w, -0.1, z), Kit.p(x, -0.1, z - w * 0.8)};

			for (int j = 0; j < 4; j++) {
				k.quad(top, f[j], f[(j + 1) % 4], top, 0.1 * j, 0, 0.1 * j + 0.4, 1);
			}

			k.lit();
		}

		k.at(0.3, 0, 0.6).spot(WildsTiles.GLASSY, 0xFFFFFFFF, 0, 0.02, 0, 2.2).end();
	}

	/** Salt running down a rock like water: eight blocks high, its foot on the ground, before a wall at its back. v & 1: narrow; v & 2: without a heap below (more of it comes down under it). */
	private static void saltfall(Kit k) {
		double w = (k.v & 1) == 1 ? 0.75 : 1.5;

		for (int layer = 0; layer < 2; layer++) {
			double z = -0.25 + layer * 0.22;
			double ww = w * (layer == 0 ? 1.0 : 0.72);
			int l = layer;
			k.glass(WildsTiles.SALTFALL, 0xFFFFFFFF, layer == 0 ? 235 : 170).scale(1.5).both(true);
			k.surface(4, 8, (a, b) -> Kit.p((a - 0.5) * 2 * ww * (0.8 + 0.3 * b) + 0.1 * Math.sin(b * 5 + l), 8.0 * (1 - b), -0.25 + (z + 0.25) * Math.min(1, 4 * Math.min(b, 1 - b)) + 0.55 * b * b + 0.14 * Math.sin(a * Math.PI) + 0.05 * Math.sin(b * 11 + a * 4)));
			k.both(false).lit();
		}

		if ((k.v & 2) == 0) {
			k.mat(CommonTiles.GRAIN).heap(0, -0.05, 0.45, w * 1.5, 0.9, 1.3, k.v & 31, 0.35);
		}
	}

	/** Somebody's harbour, knee-high. v % 3: 0 a row of houses, 1 a church of a tower and huts, 2 a lighthouse that shines. */
	private static void tiny(Kit k) {
		int kind = k.kind(3);

		if (kind == 2) {
			k.mat(CommonTiles.ROCK).rock(0, -0.05, 0, 0.4, 0.3, 0.36, k.v & 31, true);
			k.mat(CommonTiles.PAINT, 0xFFE8DFCC).lathe(8, 0.16, 0.2, 0.13, 0.55);
			k.mat(CommonTiles.PAINT, 0xFFB4503E).lathe(8, 0.13, 0.55, 0.115, 0.78);
			k.mat(CommonTiles.PAINT, 0xFFE8DFCC).lathe(8, 0.115, 0.78, 0.1, 1.0, 0.15, 1.02, 0.15, 1.05, 0, 1.05);
			k.mat(CommonTiles.LAMP_WARM).scale(0.2).bright().latheAt(0, 1.05, 0, 6, 0.06, 0, 0.06, 0.12).lit();
			k.mat(CommonTiles.RUST).lathe(6, 0.1, 1.17, 0, 1.3);
			k.holo(CommonTiles.GLOW_SPOT, 0xFFD890, 60).both(true).onSouth(-0.4, 0.75, 0.4, 1.5, 0, 0, 0, 1, 1).both(false).lit();
			return;
		}

		int n = kind == 0 ? 6 : 4;
		double x = -0.9;

		for (int i = 0; i < n; i++) {
			double w = 0.26 + 0.1 * k.r(i);
			double h = 0.26 + 0.24 * k.r(i + 10) + (kind == 1 && i == 1 ? 0.45 : 0);
			double z = 0.12 * (k.r(i + 20) - 0.5);
			double u = 0.25 * (int) (k.r(i + 30) * 4);
			k.mat(CommonTiles.WOOD_PAINTED, k.pick(i + 40, 0xFFD6C098, 0xFF7AA09C, 0xFFCA8C78, 0xFFE2D6BC)).box(x, -0.05, z - 0.14, x + w, h, z + 0.14, Kit.STAND);
			k.mat(WildsTiles.TINY_TOWN).onSouth(x, 0, x + w, h, z + 0.142, u, 0.06, u + 0.25, 1).onNorth(x, 0, x + w, h, z - 0.142, u, 0.06, u + 0.25, 0.7);
			int roof = k.pick(i + 50, 0xFF8E4A3C, 0xFF3F6E72, 0xFF6A5848);
			k.mat(CommonTiles.PAINT, roof);
			double top = h + (kind == 1 && i == 1 ? 0.34 : 0.15);
			k.quad(Kit.p(x - 0.02, top, z), Kit.p(x - 0.02, h - 0.01, z + 0.17), Kit.p(x + w + 0.02, h - 0.01, z + 0.17), Kit.p(x + w + 0.02, top, z), 0, 0, 0.6, 0.4);
			k.quad(Kit.p(x + w + 0.02, top, z), Kit.p(x + w + 0.02, h - 0.01, z - 0.17), Kit.p(x - 0.02, h - 0.01, z - 0.17), Kit.p(x - 0.02, top, z), 0, 0, 0.6, 0.4);
			k.quad(Kit.p(x, top - 0.01, z), Kit.p(x, h, z - 0.14), Kit.p(x, h, z + 0.14), Kit.p(x, top - 0.01, z), 0, 0, 0.3, 0.3).quad(Kit.p(x + w, top - 0.01, z), Kit.p(x + w, h, z + 0.14), Kit.p(x + w, h, z - 0.14), Kit.p(x + w, top - 0.01, z), 0, 0, 0.3, 0.3);
			k.box(x + w * 0.7, h, z - 0.08, x + w * 0.7 + 0.05, h + 0.2, z - 0.03);
			x += w + (kind == 1 ? 0.14 * k.r(i + 60) : 0.01);
		}
	}

	/** A link of a chain that held something very large. v & 1: standing on edge, else lying. */
	private static void link(Kit k) {
		boolean up = (k.v & 1) == 1;
		double[] p = new double[12 * 3];

		for (int i = 0; i < 12; i++) {
			double a = i * Math.PI / 6;
			double x = Math.cos(a) * 0.62;
			double y = Math.sin(a) * 0.62 + Math.signum(Math.round(Math.sin(a) * 100)) * 0.42;
			p[i * 3] = x;
			p[i * 3 + 1] = up ? y + 0.85 : 0.16 + 0.05 * Math.sin(a * 2);
			p[i * 3 + 2] = up ? 0.12 * x : y;
		}

		k.mat(CommonTiles.RUST).tube(0.17, 7, true, p);
		k.mat(CommonTiles.RUST).bar(-0.5, up ? 0.85 : 0.16, 0, 0.5, up ? 0.85 : 0.16, 0, 0.12, 0.12, 6);
	}

	/** A surveyor's instrument that was left standing. */
	private static void tripod(Kit k) {
		k.mat(CommonTiles.PAINT, 0xFF4A4C50);

		for (int i = 0; i < 3; i++) {
			double a = i * 2.094 + 0.4;
			k.bar(Math.cos(a) * 0.1, 1.3, Math.sin(a) * 0.1, Math.cos(a) * 0.62, -0.05, Math.sin(a) * 0.62, 0.03, 0.02, 5);
		}

		k.mat(ImperialTiles.ARMOUR_DARK).lathe(8, 0.14, 1.27, 0.14, 1.34, 0, 1.34);
		k.at(0, 1.34, 0, 0, -6, 0).mat(ImperialTiles.ARMOUR).bev(-0.17, 0, -0.24, 0.17, 0.32, 0.2, 0.03, Kit.ALL);
		k.mat(ImperialTiles.ARMOUR_DARK).at(0, 0.17, 0.2, 0, 90, 0).lathe(9, 0.1, 0, 0.12, 0.14, 0.09, 0.14, 0.08, 0.06, 0, 0.06).end();
		k.mat(CommonTiles.PAINT, 0xFFC04838).bright().box(0.1, 0.33, -0.1, 0.14, 0.37, -0.06).lit();
		k.mat(CommonTiles.SCREEN).quad(Kit.p(0.12, 0.27, -0.243), Kit.p(0.12, 0.08, -0.243), Kit.p(-0.12, 0.08, -0.243), Kit.p(-0.12, 0.27, -0.243), 0, 0, 1, 1).end();
	}

	/** Eight blocks of the old barrier against the open sea: iron masts, torn nets, chains. Along x. */
	private static void barrier(Kit k) {
		double h = 7.4;

		for (int s = -1; s <= 1; s += 2) {
			double lean = 0.7 * (k.r(1) - 0.5);
			k.mat(DeepTiles.TRUSS).beam(s * 4 - 0.01 * s, -0.6, 0, s * 4 - 0.01 * s, h, lean * (s > 0 ? k.r(2) : 1) * 0.0, 0.34, 0.34);
			k.mat(CommonTiles.RUST).box(s * 4 - 0.3, h - 0.25, -0.22, s * 4 + 0.3, h, 0.22);
		}

		k.mat(CommonTiles.RUST).tube(0.09, 5, false, -4, h - 0.4, 0.2, -2, h - 1.2, 0.2, 0, h - 1.5, 0.2, 2, h - 1.2, 0.2, 4, h - 0.4, 0.2);
		k.tube(0.09, 5, false, -4, 1.9, 0.2, -2, 1.3, 0.25, 0, 1.1, 0.3, 2, 1.3, 0.25, 4, 1.9, 0.2);
		k.both(true).mat(CommonTiles.NET_TORN, 0xFFB0A488).scale(1.8);
		int gap = (int) (k.r(4) * 6);
		k.surface(8, 4, (a, b) -> {
			double x = (a - 0.5) * 8;
			double sag = 1 - (x / 4) * (x / 4);
			double top = h - 0.4 - 1.1 * sag;
			double low = 1.9 - 0.8 * sag;
			return Kit.p(x, top + (low - top) * b, 0.22 + 0.7 * Math.sin(b * Math.PI) * sag);
		}, (i, j) -> (i == gap || i == gap + 1) && j > 0 && j < 3);
		k.both(false).scale(1);

		for (int i = 0; i < 5; i++) {
			double x = -3.2 + i * 1.6;
			double sag = 1 - (x / 4) * (x / 4);
			k.mat(CommonTiles.PAINT, k.pick(i + 10, Kit.RED, Kit.OCHRE, Kit.SALT)).ball(x, h - 0.62 - 1.1 * sag, 0.24, 0.24, 7, 5);
		}

		k.chain(-2.5, h - 1.2, 0.3, 2.5 + 2 * k.r(6), 0.3).chain(3.1, h - 0.9, 0.3, 1.5 + 2 * k.r(7), 0.3);
	}

	/** A kite that got away, its tail behind it. */
	private static void kite(Kit k) {
		k.at(0, 0, 0, 0, -20, 25 + 30 * k.r(1)).mat(WildsTiles.KITE).both(true).onSouth(-0.5, 0, 0.5, 1.15, 0, 0, 0, 1, 1).both(false).end();
		rag(k, 0.1, 0.05, 0.05, 1.1, 0.12, 0xFFD9A94E, 1);
		k.mat(CommonTiles.ROPE).soft(0.012, 3, 0, 0.5, 0, -0.4, -0.4, 0.3, 0.1, -1.0, 0.2, -0.2, -1.6, 0.4);
	}

	/** Jars from an old wreck. */
	private static void jars(Kit k) {
		int n = 3 + (int) (k.r(1) * 3);

		for (int i = 0; i < n; i++) {
			double a = i * 2.4 + k.r(2) * 6;
			double d = i == 0 ? 0 : 0.65 + 0.2 * k.r(i + 3);
			boolean lies = k.r(i + 9) < 0.45;
			int c = Kit.shade(0xFFC08A68, 0.8 + 0.3 * k.r(i + 15));
			k.at(Math.cos(a) * d, (lies ? 0.2 : -0.06) + k.low(Math.cos(a) * d, Math.sin(a) * d, 0.15), Math.sin(a) * d, k.r(i + 21) * 360, lies ? 84 : 8 * (k.r(i + 25) - 0.5), 0);
			k.mat(CommonTiles.ROCK_SALT, c).lathe(8, 0.05, 0, 0.17, 0.18, 0.23, 0.45, 0.17, 0.68, 0.08, 0.78, 0.075, 0.92, 0.11, 0.95, 0.07, 0.95, 0.05, 0.8, 0, 0.78);
			k.bow(0.08, 0.9, 0, 0.19, 0.62, 0, 0.12, 0.05, 0, 0.018, 4, 3).bow(-0.08, 0.9, 0, -0.19, 0.62, 0, -0.12, 0.05, 0, 0.018, 4, 3);
			k.end();
		}
	}

	/** Buoys on dry land. v % 3: 0 a tall spar, 1 a can, 2 a cone with a cage; v / 3: paint. Leaning, each with its stone and chain. */
	private static void buoy(Kit k) {
		int kind = k.kind(3);
		int c = new int[] {Kit.RED, Kit.OCHRE, Kit.TEAL, 0xFFE4DCCA, 0xFF6A6E70}[Math.floorMod(k.v / 3, 5)];
		k.at(0, -0.1, 0, 0, kind == 0 ? 9 * k.r(1) : 6 * k.r(1), kind == 0 ? -14 + 6 * k.r(2) : -12 * k.r(2));

		if (kind == 0) {
			double h = 4.6 + 2.2 * k.r(3);
			k.mat(HarbourTiles.HULL_LOW).lathe(9, 0.12, -0.3, 0.3, 0.4, 0.34, 1.3);
			k.mat(HarbourTiles.BUOY_PAINT, c).lathe(9, 0.34, 1.3, 0.3, h * 0.72);
			k.mat(HarbourTiles.BUOY_PAINT, 0xFFE8DFCC).lathe(9, 0.3, h * 0.72, 0.27, h * 0.86);
			k.mat(HarbourTiles.BUOY_PAINT, c).lathe(9, 0.27, h * 0.86, 0.24, h, 0, h + 0.05);
			k.mat(CommonTiles.IRON).bar(0, h, 0, 0, h + 0.7, 0, 0.03, 0.03, 4);
			k.mat(CommonTiles.PAINT, c).latheAt(0, h + 0.6, 0, 6, 0.0, 0, 0.2, 0.28, 0, 0.3);
		} else if (kind == 1) {
			k.mat(HarbourTiles.HULL_LOW).lathe(12, 0.3, -0.35, 0.8, -0.05, 0.86, 0.6);
			k.mat(HarbourTiles.BUOY_PAINT, c).lathe(12, 0.86, 0.6, 0.86, 1.5, 0.8, 1.56, 0, 1.6);
			k.mat(CommonTiles.IRON).hoop(0, 1.72, 0, 0.22, 0.035, 8, 4, 2);
			k.mat(CommonTiles.STENCIL, 0xFFF0E8D8).at(0, 1.05, 0).surface(4, 1, (a, b) -> Kit.p(Math.sin((a - 0.5) * 1.1) * 0.872, 0.32 - 0.64 * b, Math.cos((a - 0.5) * 1.1) * 0.872), null, 0.5, 0.5, 1, 1).end();
		} else {
			k.mat(HarbourTiles.HULL_LOW).lathe(12, 0.4, -0.3, 1.0, 0.0, 1.05, 0.5);
			k.mat(HarbourTiles.BUOY_PAINT, c).lathe(12, 1.05, 0.5, 0.95, 0.85, 0.32, 2.3, 0, 2.34);
			k.mat(CommonTiles.IRON).hoop(0, 2.95, 0, 0.3, 0.025, 8, 3, 1);

			for (int i = 0; i < 4; i++) {
				double a = i * Math.PI / 2;
				k.bar(Math.cos(a) * 0.28, 2.25, Math.sin(a) * 0.28, Math.cos(a) * 0.3, 2.95, Math.sin(a) * 0.3, 0.02, 0.02, 3).bar(Math.cos(a) * 0.3, 2.95, Math.sin(a) * 0.3, 0, 3.4, 0, 0.02, 0.02, 3);
			}

			k.mat(CommonTiles.LAMP_DEAD).latheAt(0, 2.34, 0, 7, 0.14, 0, 0.16, 0.2, 0.1, 0.34, 0, 0.36);
		}

		k.end();
		// Its stone, and dry weed on the chain.
		k.mat(CommonTiles.ROCK_SALT).bev(-1.9, -0.1, 0.5, -1.2, 0.42, 1.2, 0.05);
		k.mat(CommonTiles.RUST).soft(0.055, 4, -0.3, 0.12, 0.2, -0.7, 0.08, 0.75, -1.0, 0.07, 0.6, -1.4, 0.4, 0.85);
		k.cross(CommonTiles.KELP, 0xFFB8A488, 0.45, -0.1, 0.4, 0.7, 0.4, 2, 30);
	}
}
