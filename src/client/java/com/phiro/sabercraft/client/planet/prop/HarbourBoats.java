package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Noise;

/** Phase 34: boats on dry ground, whole and broken, and what is left of ships. Bows look to +z. */
final class HarbourBoats {
	private HarbourBoats() {
	}

	static void init() {
		PropModels.add("boat_row", Kit.of(HarbourBoats::boatRow));
		PropModels.add("boat_row_upturned", Kit.of(HarbourBoats::boatRowUpturned));
		PropModels.add("boat_row_broken", Kit.of(HarbourBoats::boatRowBroken));
		PropModels.add("boat_fishing", Kit.of(k -> boatFishing(k, false)));
		PropModels.add("boat_fishing_broken", Kit.of(k -> boatFishing(k, true)));
		PropModels.add("boat_launch", Kit.of(k -> boatLaunch(k, false)));
		PropModels.add("boat_launch_broken", Kit.of(k -> boatLaunch(k, true)));
		PropModels.add("hull_segment", Kit.of(HarbourBoats::hullSegment));
		PropModels.add("hull_ribs", Kit.of(HarbourBoats::hullRibs));
		PropModels.add("hull_bow", Kit.of(HarbourBoats::hullBow));
		PropModels.add("keel_block", Kit.of(HarbourBoats::keelBlock));
		PropModels.add("shore_prop", Kit.of(HarbourBoats::shoreProp));
		PropModels.add("figurehead", Kit.of(HarbourBoats::figurehead));
		PropModels.add("porthole", Kit.of(k -> porthole(k, false)));
		PropModels.add("porthole_lit", Kit.of(k -> porthole(k, true)));
		PropModels.add("propeller", Kit.of(HarbourBoats::propeller));
		PropModels.add("mast", Kit.of(k -> mast(k, false)));
		PropModels.add("mast_rigging", Kit.of(k -> mast(k, true)));
		PropModels.add("oars", Kit.of(HarbourBoats::oars));
	}

	/**
	 * The lines of a boat, bow to +z, keel's lowest point at y = 0.
	 *
	 * @param length from the stern to the stem at the gunwale
	 * @param wide   the greatest width
	 * @param high   the gunwale amidships over the keel
	 * @param stern  how much of the width is left at the stern (0: pointed there too)
	 * @param sheer  how much higher the bow's gunwale is
	 */
	record Lines(double length, double wide, double high, double stern, double sheer) {
		double half(double t) {
			double aft = this.stern + (1 - this.stern) * Math.sin(Math.min(1.0, t / 0.5) * Math.PI / 2);
			double fore = t < 0.5 ? 1.0 : Math.pow(Math.max(0.0, 1 - Math.pow((t - 0.5) / 0.5, 2.4)), 0.8);
			return this.wide / 2 * aft * fore;
		}

		double keel(double t) {
			double up = Math.max(0.0, (t - 0.72) / 0.28);
			double back = Math.max(0.0, (0.22 - t) / 0.22);
			return this.high * (0.42 * up * up + 0.12 * back * back);
		}

		double rail(double t) {
			double f = t - 0.42;
			return this.high + this.sheer * (f > 0 ? f * f / 0.336 : f * f / 0.5);
		}

		/** A point of the skin: t from stern (0) to stem (1), s from the keel (0) to the gunwale (1), side -1 (x < 0) or 1. */
		Vector3f at(double t, double s, double side, double inset) {
			double a = s * Math.PI / 2;
			double w = Math.max(0.0, this.half(t) - inset);
			double k = this.keel(t) + inset;
			double r = this.rail(t);
			double x = w * Math.pow(Math.sin(a), 0.75) * (0.86 + 0.14 * s);
			double y = k + (r - k) * (1 - Math.pow(Math.cos(a), 0.9)) * (s >= 1 ? 1 : 1);
			// The stem leans forward, the stern a little back.
			double z = (t - 0.5) * this.length + (s - 1) * this.length * (0.09 * Math.pow(Math.max(0.0, (t - 0.6) / 0.4), 2) - 0.03 * Math.max(0.0, 0.2 - t) / 0.2);
			return Kit.p(side * x, y, z - (t > 0.9 ? inset : 0));
		}
	}

	/** Skin of a boat between two heights (s), outside or inside; pieces for which {@code hole} says so are missing. */
	static void skin(Kit k, Lines l, double s0, double s1, int na, int nb, double inset, boolean inside, @Nullable BoatHole hole) {
		for (int side = -1; side <= 1; side += 2) {
			int g = side;
			boolean flip = side > 0 != inside;
			k.surface(na, nb, (a, b) -> l.at(flip ? 1 - a : a, s1 + (s0 - s1) * b, g, inset),
					hole == null ? null : (i, j) -> hole.at(((flip ? na - 1 - i : i) + 0.5) / na, s1 + (s0 - s1) * (j + 0.5) / nb, g));
		}
	}

	/** Where a boat's skin is gone. */
	@FunctionalInterface
	interface BoatHole {
		boolean at(double t, double s, int side);
	}

	/** The flat stern board, seen from outside and inside. */
	private static void transom(Kit k, Lines l, double s0, int nb, boolean inside) {
		k.surface(2, nb, (a, b) -> {
			double s = 1 + (s0 - 1) * b;
			Vector3f p = l.at(0, s, 1, inside ? 0.04 : 0);
			return Kit.p((inside ? -1 : 1) * p.x * (1 - 2 * a), p.y, p.z + (inside ? 0.05 : 0));
		});
	}

	/** The gunwale: a strip along the upper edge, standing out a little. */
	static void gunwale(Kit k, Lines l, double wide, double thick, @Nullable BoatHole hole) {
		for (int side = -1; side <= 1; side += 2) {
			int n = 10;

			for (int i = 0; i < n; i++) {
				if (hole != null && hole.at((i + 0.5) / n, 0.97, side)) {
					continue;
				}

				Vector3f a = l.at(i / (double) n, 1, side, 0);
				Vector3f b = l.at((i + 1) / (double) n, 1, side, 0);
				k.beam(a.x, a.y, a.z, b.x, b.y, b.z, wide, thick);
			}
		}
	}

	/** Ribs following the inside of the skin. */
	static void ribs(Kit k, Lines l, double from, double to, int count, double size, double top) {
		for (int i = 0; i < count; i++) {
			double t = count == 1 ? from : from + (to - from) * i / (count - 1);

			for (int side = -1; side <= 1; side += 2) {
				Vector3f before = l.at(t, 0.0, side, size * 0.7);
				double end = top - 0.3 * Noise.hash(i, side, k.v, 88) * (top < 1 ? 1 : 0);

				for (int j = 1; j <= 4; j++) {
					Vector3f p = l.at(t, end * j / 4, side, size * 0.7);
					k.beam(before.x, before.y, before.z, p.x, p.y, p.z, size, size * 0.8);
					before = p;
				}
			}
		}
	}

	/** The keel and the stem before it. */
	static void keel(Kit k, Lines l, double size) {
		Vector3f before = null;

		for (int i = 0; i <= 7; i++) {
			double t = i / 7.0;
			Vector3f p = Kit.p(0, l.keel(t) - size * 0.3, l.at(t, 0, 1, 0).z);

			if (before != null) {
				k.beam(before.x, before.y, before.z, p.x, p.y, p.z, size, size);
			}

			before = p;
		}

		Vector3f top = l.at(1, 1, 1, 0);
		k.beam(0, before.y, before.z, 0, top.y + size * 1.2, top.z + size * 0.2, size, size);
	}

	/** Boards across the boat. */
	static void thwart(Kit k, Lines l, double t, double s, double wide) {
		Vector3f p = l.at(t, s, 1, 0.05);
		k.board(-p.x, p.y - 0.035, p.z - wide / 2, p.x, p.y, p.z + wide / 2);
	}

	static final Lines ROW = new Lines(3.7, 1.4, 0.58, 0.72, 0.24);

	/** A small open boat: paint of a colour above, tar below. */
	static void rowHull(Kit k, int paint, int trim, @Nullable BoatHole hole) {
		k.mat(HarbourTiles.CLINKER_TAR);
		skin(k, ROW, 0, 0.6, 10, 3, 0, false, hole);
		k.mat(HarbourTiles.CLINKER, paint);
		skin(k, ROW, 0.6, 1, 10, 2, 0, false, hole);
		k.mat(HarbourTiles.HULL_INSIDE, 0xFFE8DCC8);
		skin(k, ROW, 0, 1, 10, 4, 0.035, true, hole);
		k.mat(HarbourTiles.CLINKER, paint);
		transom(k, ROW, 0.1, 3, false);
		k.mat(HarbourTiles.HULL_INSIDE);
		transom(k, ROW, 0.1, 2, true);
		k.mat(CommonTiles.WOOD_PAINTED, trim);
		gunwale(k, ROW, 0.075, 0.06, hole);
		Vector3f p = ROW.at(0, 1, 1, 0);
		k.box(-p.x, p.y - 0.05, p.z - 0.04, p.x, p.y + 0.03, p.z + 0.05);
		k.mat(CommonTiles.BOARD_GREY);
		keel(k, ROW, 0.07);
	}

	/** Eyes, a star or a name painted on both bows. */
	static void bowMark(Kit k, Lines l, int picture, int colour, double t0, double t1, double s0, double s1) {
		for (int side = -1; side <= 1; side += 2) {
			int g = side;
			k.mat(HarbourTiles.BOW_MARKS, colour);
			double u = (picture & 1) * 0.5;
			double w = (picture >> 1) * 0.5;
			// Seen from the side of +x the bow lies to the left; pictures look ahead, script runs as it is read.
			boolean turn = g > 0 || picture == 3;
			k.surface(4, 2, (a, c) -> l.at(g > 0 ? t1 + (t0 - t1) * a : t0 + (t1 - t0) * a, s1 + (s0 - s1) * c, g, -0.022), null, turn ? u : u + 0.5, w, turn ? u + 0.5 : u, w + 0.5);
		}
	}

	private static int boatPaint(Kit k, int i) {
		return k.pick(i, Kit.TEAL, Kit.RED, Kit.SALT, Kit.OCHRE, Kit.NAVY, Kit.SEA);
	}

	private static int boatTrim(Kit k, int i, int paint) {
		int c = k.pick(i, Kit.SALT, Kit.RED, Kit.OCHRE, Kit.NAVY);
		return c == paint ? Kit.TEAL : c;
	}

	private static void boatRow(Kit k) {
		int paint = boatPaint(k, 1);
		// It lies on its bilge, a stone under it.
		double roll = k.r(2) < 0.5 ? 9 : -9;
		k.at(0, 0.06, 0, 0, 0, roll);
		rowHull(k, paint, boatTrim(k, 3, paint), null);
		bowMark(k, ROW, k.pick(4, 0, 0, 2, 3), 0xFFFFFFFF, 0.76, 0.89, 0.66, 0.94);
		k.mat(CommonTiles.BOARD_GREY);
		ribs(k, ROW, 0.16, 0.8, 5, 0.05, 1);
		thwart(k, ROW, 0.18, 0.62, 0.28);
		thwart(k, ROW, 0.46, 0.62, 0.24);
		thwart(k, ROW, 0.72, 0.64, 0.22);

		// The floor boards.
		for (int i = -1; i <= 1; i++) {
			k.board(i * 0.17 - 0.075, 0.1, -1.2, i * 0.17 + 0.075, 0.125, 0.95);
		}

		// Rowlocks, and what somebody left in it.
		k.mat(CommonTiles.IRON);

		for (int s = -1; s <= 1; s += 2) {
			Vector3f p = ROW.at(0.55, 1, s, 0);
			k.bow(p.x, p.y + 0.03, p.z - 0.045, p.x, p.y + 0.03, p.z + 0.045, 0, -0.045, 0, 0.012, 4, 4).post(p.x, p.z, p.y, p.y + 0.02, 0.012, 0.012, 4);
		}

		if (k.r(6) < 0.75) {
			oar(k, 0.2, 0.405, -1.35, 0.12, 0.565, 1.05);
			oar(k, 0.32, 0.405, -1.2, 0.3, 0.545, 1.2);
		}

		if (k.r(7) < 0.5) {
			k.mat(HarbourTiles.NET_HEAP, 0xFFFFFFFF).heap(-0.05, 0.12, -0.95, 0.42, 0.34, 0.32, 5, 0.5);
			k.mat(CommonTiles.PAINT, Kit.ORANGE).ball(-0.2, 0.42, -0.85, 0.07, 6, 4).ball(0.12, 0.36, -1.05, 0.07, 6, 4);
		}

		k.mat(CommonTiles.ROPE_COIL).disc(0, 0.33, 1.02, 0.17, 8, true);
		k.end();
		k.mat(CommonTiles.ROCK).rock(roll > 0 ? -0.5 : 0.5, 0, 0.5, 0.16, 0.15, 0.16, 4, true).rock(roll > 0 ? -0.52 : 0.52, 0, -0.7, 0.17, 0.13, 0.15, 7, true);
	}

	/** An oar from its handle to its blade. */
	static void oar(Kit k, double ax, double ay, double az, double bx, double by, double bz) {
		k.mat(CommonTiles.BOARD_GREY, 0xFFF4E4C8).bar(ax, ay, az, ax + (bx - ax) * 0.76, ay + (by - ay) * 0.76, az + (bz - az) * 0.76, 0.022, 0.026, 5);
		k.mat(CommonTiles.WOOD_PAINTED, Kit.pickOf(k, 77)).beam(ax + (bx - ax) * 0.74, ay + (by - ay) * 0.74, az + (bz - az) * 0.74, bx, by, bz, 0.13, 0.022);
	}

	private static void boatRowUpturned(Kit k) {
		int kind = k.kind(3);
		int paint = boatPaint(k, 1);
		double y = kind == 0 ? 0.73 : 0.6;
		double lift = kind == 0 ? 0.5 : 0.02;

		if (kind == 0) {
			// Up on trestles, to be tarred.
			k.mat(CommonTiles.BOARD_GREY);

			for (int s = -1; s <= 1; s += 2) {
				double z = s * 0.95;
				k.box(-0.75, 0.42, z - 0.05, 0.75, 0.51, z + 0.05);

				if (s < 0) {
					// (The stern lies on a wedge: the boat has more sheer in front.)
					k.box(-0.68, 0.51, z - 0.045, 0.68, 0.6, z + 0.045);
				}

				for (int e = -1; e <= 1; e += 2) {
					k.beam(e * 0.6, 0.45, z, e * 0.68, 0, z - 0.2, 0.06, 0.06).beam(e * 0.6, 0.45, z, e * 0.68, 0, z + 0.2, 0.06, 0.06);
				}
			}

			double beside = k.grounded(0.95, 0.7) ? 1 : -1;
			k.mat(HarbourTiles.TAR).at(beside * 0.95, k.ground(beside * 0.95, 0.7), 0.7).lathe(8, 0.1, 0, 0.13, 0.24, 0.11, 0.24, 0.11, 0.19, 0, 0.19).end();
			k.mat(HarbourTiles.TAR).heap(beside * 0.98, 0.005 + k.ground(beside * 0.98, 0.5), 0.5, 0.2, 0.012, 0.26, 2, 0.5);
		}

		k.at(0, y + lift - 0.02 * kind, 0, 0, kind == 0 ? 0 : 3.4, 180 + (kind == 2 ? 6 : 0));
		rowHull(k, paint, boatTrim(k, 3, paint), null);
		bowMark(k, ROW, k.pick(4, 0, 0, 2, 3), 0xFFFFFFFF, 0.76, 0.89, 0.66, 0.94);
		k.end();

		if (kind > 0) {
			// It has been lying a while: grass, a rope, a crate that keeps the wind off.
			k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.75, 0, 0.4, 0.5, 0.4, 2, 20).cross(CommonTiles.TUFT, 0xFFF0E8D0, -0.72, 0, -0.6, 0.45, 0.36, 2, 50);
			k.mat(CommonTiles.ROPE);
			k.soft(0.02, 4, 0.76, 0.02, -0.2, 0.62, 0.42, -0.22, 0.3, 0.6, -0.24, 0, 0.64, -0.25, -0.3, 0.6, -0.24, -0.62, 0.42, -0.22, -0.78, 0.02, -0.2);
			k.mat(CommonTiles.ROCK).rock(0.84, 0, -0.2, 0.14, 0.13, 0.13, 3, true).rock(-0.86, 0, -0.18, 0.15, 0.12, 0.13, 5, true);
		}
	}

	private static void boatRowBroken(Kit k) {
		int kind = k.kind(2);
		int paint = Kit.mix(boatPaint(k, 1), 0xFFB8B0A0, 0.35);
		k.at(0, 0.0, 0, 0, 2, kind == 0 ? 14 : -11);
		BoatHole hole = (t, s, side) -> kind == 0 ? side > 0 && t > 0.3 && t < 0.62 && s > 0.28 || t > 0.8 && side < 0 && s > 0.5 : t < 0.3 && s > 0.3 || side < 0 && t > 0.5 && t < 0.72 && s > 0.1 && s < 0.8;
		k.mat(HarbourTiles.CLINKER_TAR);
		skin(k, ROW, 0, 0.6, 10, 3, 0, false, hole);
		k.mat(HarbourTiles.CLINKER, paint);
		skin(k, ROW, 0.6, 1, 10, 2, 0, false, hole);
		k.mat(HarbourTiles.HULL_INSIDE);
		skin(k, ROW, 0, 0.6, 10, 3, 0.03, true, hole);
		skin(k, ROW, 0.6, 1, 10, 2, 0.03, true, hole);
		k.mat(CommonTiles.BOARD_GREY, 0xFFE0D8CC);
		gunwale(k, ROW, 0.07, 0.05, hole);
		keel(k, ROW, 0.07);
		ribs(k, ROW, 0.08, 0.84, 7, 0.05, 0.98);

		if (kind == 0) {
			k.mat(HarbourTiles.CLINKER, paint);
			transom(k, ROW, 0.1, 3, false);
			k.mat(HarbourTiles.HULL_INSIDE);
			transom(k, ROW, 0.1, 2, true);
		}

		k.mat(CommonTiles.BOARD_GREY);
		thwart(k, ROW, 0.72, 0.64, 0.22);
		// Half a thwart hangs down.
		k.beam(-0.55, 0.36, -0.2, 0.1, 0.16, -0.1, 0.2, 0.03);
		k.end();

		// Planks beside it, sand and salt in it, grass through its floor.
		k.mat(HarbourTiles.PLANKS_BROKEN).both(true);
		k.at(kind == 0 ? 1.05 : -1.0, 0.03, 0.3, 24, 0, 3).surface(1, 1, (a, b) -> Kit.p(-0.5 + a, 0, -0.18 + 0.36 * b)).end();
		k.at(kind == 0 ? 0.9 : 0.3, 0.05, kind == 0 ? -0.5 : -1.95, -50, 0, -5).surface(1, 1, (a, b) -> Kit.p(-0.45 + 0.9 * a, 0, -0.12 + 0.24 * b)).end().both(false);
		k.mat(CommonTiles.ROCK, 0xFFF0E8DC).heap(0.05, 0.02, -0.4, 0.4, 0.16, 0.8, 9, 0.4);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.1, 0.1, 0.0, 0.7, 0.62, 3, 10).cross(CommonTiles.TUFT, 0xFFF0E8D0, -0.1, 0.1, -0.8, 0.5, 0.45, 2, 40);
		k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, 0.5, 0.015, 0.9, 0.9);
	}

	// --- The fishing boat ----------------------------------------------------------------------------------

	private static final Lines FISHER = new Lines(7.4, 2.7, 1.45, 0.62, 0.62);

	/** A decked wooden boat on keel blocks, with a wheelhouse, a stump of a mast, a net winch; broken: thrown on its side, open. */
	private static void boatFishing(Kit k, boolean broken) {
		int paint = broken ? Kit.mix(boatPaint(k, 1), 0xFFB0A898, 0.4) : boatPaint(k, 1);
		int trim = boatTrim(k, 2, paint);
		BoatHole hole = broken ? (t, s, side) -> side > 0 && t > 0.36 && t < 0.72 && s > 0.12 && s < 0.88 && (s + t * 7) % 1.0 < 0.86 || side < 0 && t > 0.1 && t < 0.3 && s > 0.4 : null;
		double y0 = broken ? -0.05 : 0.36;
		k.at(0, y0, 0, 0, broken ? 2.5 : 0, broken ? 13 : 0);
		k.mat(HarbourTiles.CLINKER_TAR);
		skin(k, FISHER, 0, 0.62, 15, 4, 0, false, hole);
		k.mat(HarbourTiles.CLINKER, paint);
		skin(k, FISHER, 0.62, 0.93, 15, 2, 0, false, hole);
		k.mat(CommonTiles.WOOD_PAINTED, trim);
		skin(k, FISHER, 0.93, 1, 15, 1, -0.025, false, hole);
		k.mat(HarbourTiles.CLINKER, paint);
		transom(k, FISHER, 0.1, 5, false);
		k.mat(CommonTiles.BOARD_GREY);
		keel(k, FISHER, 0.16);
		k.mat(CommonTiles.WOOD_PAINTED, Kit.shade(trim, 0.9));
		gunwale(k, FISHER, 0.12, 0.09, hole);
		bowMark(k, FISHER, 0, 0xFFFFFFFF, 0.83, 0.915, 0.7, 0.9);
		bowMark(k, FISHER, 3, 0xFFEFE8D8, 0.62, 0.74, 0.7, 0.88);

		if (broken) {
			k.mat(HarbourTiles.HULL_INSIDE);
			skin(k, FISHER, 0, 0.62, 15, 4, 0.05, true, hole);
			skin(k, FISHER, 0.62, 1, 15, 2, 0.05, true, hole);
			transom(k, FISHER, 0.1, 3, true);
			k.mat(CommonTiles.BOARD_GREY);
			ribs(k, FISHER, 0.14, 0.86, 9, 0.1, 0.98);
		} else {
			k.mat(HarbourTiles.HULL_INSIDE);
			skin(k, FISHER, 0.72, 1, 15, 1, 0.05, true, null);
			transomInside(k);
		}

		// The deck, in pieces between two frames; the broken one has lost some.
		int n = 12;
		k.mat(HarbourTiles.DECK).both(broken);

		for (int i = 0; i < n; i++) {
			if (broken && (i == 5 || i == 6 || i == 8 || i == 2)) {
				continue;
			}

			Vector3f a = FISHER.at(0.01 + 0.93 * i / n, 0.72, 1, 0.05);
			Vector3f b = FISHER.at(0.01 + 0.93 * (i + 1) / n, 0.72, 1, 0.05);
			// The grain runs along the boat: u from the stern to the bow.
			float u = i % 2 * 0.5F;

			for (int h = 0; h < 2; h++) {
				double q = h == 0 ? -1 : 0;
				k.b.quad(Kit.p(a.x * q, a.y, a.z), Kit.p(b.x * q, b.y, b.z), Kit.p(b.x * (q + 1), b.y, b.z), Kit.p(a.x * (q + 1), a.y, a.z), u, 0, u + 0.5F, 0, u + 0.5F, 1, u, 1);
			}
		}

		k.both(false);
		double deck = FISHER.at(0.4, 0.72, 1, 0).y;

		if (!broken) {
			// Hatch, the net winch, coils and a heap of net.
			k.mat(CommonTiles.WOOD_BROWN).bev(-0.45, deck, 0.35, 0.45, deck + 0.22, 1.15, 0.03);
			k.mat(CommonTiles.IRON).box(-0.47, deck + 0.14, 0.42, 0.47, deck + 0.17, 0.47).box(-0.47, deck + 0.14, 1.03, 0.47, deck + 0.17, 1.08);
			k.mat(CommonTiles.PAINT, Kit.shade(trim, 0.85)).box(-0.55, deck, -2.75, -0.45, deck + 0.5, -2.45).box(0.45, deck, -2.75, 0.55, deck + 0.5, -2.45);
			k.mat(HarbourTiles.NET_HEAP, 0xFFFFFFFF).bar(-0.45, deck + 0.42, -2.6, 0.45, deck + 0.42, -2.6, 0.24, 0.24, 9);
			k.mat(HarbourTiles.NET_HEAP, 0xFFD8E8D8).heap(0.35, deck, -3.1, 0.5, 0.34, 0.35, 3, 0.5);
			k.mat(CommonTiles.ROPE_COIL).disc(-0.55, FISHER.at(0.5 + 1.6 / FISHER.length, 0.72, 1, 0).y + 0.02, 1.6, 0.26, 8, true);
			k.mat(CommonTiles.PAINT, Kit.ORANGE).ball(0.75, deck + 0.12, -1.9, 0.13, 7, 5).mat(CommonTiles.PAINT, Kit.SALT).ball(0.8, deck + 0.12, -1.62, 0.12, 7, 5);
		}

		wheelhouse(k, deck, paint, trim, broken);

		// The mast before the house, with a lamp and stays.
		double mz = 0.05;
		double top = broken ? deck + 1.9 : deck + 3.4;
		k.mat(CommonTiles.BOARD_GREY, 0xFFF0E0C8).staves(7, 0.09, broken ? 0.1 : deck, 0.08, deck + 1.5, 0.055, top, 0, top + 0.02);

		if (broken) {
			k.at(0.1, top - 0.1, mz, 20, 104, 0).staves(6, 0.055, 0, 0.045, 1.4, 0, 1.42).end();
		} else {
			k.mat(CommonTiles.ROPE);
			Vector3f stem = FISHER.at(1, 1, 1, 0);
			k.rope(0, top - 0.12, 0, 0, stem.y + 0.1, stem.z, 0.05, 0.014, 4);

			for (int s = -1; s <= 1; s += 2) {
				Vector3f p = FISHER.at(0.42, 1, s, 0);
				k.rope(0, top - 0.15, 0, p.x, p.y, p.z, 0.02, 0.014, 3);
			}

			k.mat(CommonTiles.BOARD_GREY).beam(0, deck + 1.55, 0.1, 0, deck + 1.9, 2.3, 0.07, 0.07);
			k.mat(CommonTiles.CANVAS, k.pick(8, 0xFFB9654A, 0xFFE0D4BC, 0xFF7FA39B)).beam(0, deck + 1.62, 0.25, 0, deck + 1.93, 2.1, 0.18, 0.2);
			k.mat(CommonTiles.ROPE).hoop(0, deck + 1.7, 0.7, 0.12, 0.012, 6, 3, 2).hoop(0, deck + 1.82, 1.5, 0.12, 0.012, 6, 3, 2);
			k.at(0, top - 0.55, 0.16);
			CommonLamps.lantern(k, 6, 0.075, 0.2, false, 0xFFFFFFFF);
			k.end();
		}

		k.end();

		if (broken) {
			k.mat(CommonTiles.ROCK, 0xFFF4ECE0).heap(0.9, 0, 0.3, 1.0, 0.32, 1.8, 6, 0.5).heap(-1.0, 0, -1.2, 0.7, 0.25, 1.4, 8, 0.5);
			k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 1.35, 0.1, 0.9, 0.7, 0.6, 3, 10).cross(CommonTiles.TUFT, 0xFFF0E8D0, -1.4, 0, -0.4, 0.7, 0.55, 3, 40).cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.8, 0.2, -0.7, 0.6, 0.5, 2, 70);
			k.mat(HarbourTiles.PLANKS_BROKEN).both(true);
			k.at(1.7, 0.05, -0.3, 65, 0, 4).surface(2, 1, (a, b) -> Kit.p(-0.9 + 1.8 * a, 0, -0.2 + 0.4 * b)).end();
			k.at(1.55, 0.09, 1.0, 110, 0, -5).surface(1, 1, (a, b) -> Kit.p(-0.6 + 1.2 * a, 0, -0.14 + 0.28 * b)).end().both(false);
			k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, 1.4, 0.03, 1.8, 1.4);
		} else {
			// Blocks under the keel, shores against the bilge.
			for (int i = -1; i <= 1; i++) {
				keelPile(k.other(k.v + i), i * 2.2, 0.27, 0.8);
			}

			k.mat(CommonTiles.BOARD_GREY);

			for (int s = -1; s <= 1; s += 2) {
				for (int i = -1; i <= 1; i += 2) {
					Vector3f p = FISHER.at(0.46 + i * 0.2, 0.62, s, 0);
					k.beam(p.x * 1.02, p.y + y0, p.z, s * 1.75, 0, p.z + 0.1, 0.12, 0.12).box(s * 1.75 - 0.18, 0, p.z - 0.05, s * 1.75 + 0.18, 0.06, p.z + 0.25);
				}
			}
		}
	}

	private static void transomInside(Kit k) {
		transom(k, FISHER, 0.72, 1, true);
	}

	/** The little house on deck: walls that lean in, windows, a roof with a rim, a chimney. */
	private static void wheelhouse(Kit k, double deck, int paint, int trim, boolean broken) {
		double z0 = -1.95;
		double z1 = -0.55;
		double h = 1.75;
		double w0 = 0.68;
		double w1 = 0.6;
		int wall = Kit.mix(paint, Kit.SALT, 0.72);
		k.at(0, deck - 0.02, 0, 0, 0, broken ? 3 : 0);
		k.mat(CommonTiles.WOOD_PAINTED, wall);
		Vector3f[][] c = {{Kit.p(-w0, 0, z1), Kit.p(w0, 0, z1), Kit.p(w1, h, z1 - 0.12), Kit.p(-w1, h, z1 - 0.12)}, {Kit.p(w0, 0, z1), Kit.p(w0, 0, z0), Kit.p(w1, h, z0 + 0.04), Kit.p(w1, h, z1 - 0.12)},
				{Kit.p(w0, 0, z0), Kit.p(-w0, 0, z0), Kit.p(-w1, h, z0 + 0.04), Kit.p(w1, h, z0 + 0.04)}, {Kit.p(-w0, 0, z0), Kit.p(-w0, 0, z1), Kit.p(-w1, h, z1 - 0.12), Kit.p(-w1, h, z0 + 0.04)}};

		for (Vector3f[] s : c) {
			// A wall of boards standing upright: u runs up.
			for (int i = 0; i < 2; i++) {
				float a = i / 2.0F;
				Vector3f lo = new Vector3f(s[0]).lerp(s[3], a);
				Vector3f ro = new Vector3f(s[1]).lerp(s[2], a);
				Vector3f lu = new Vector3f(s[0]).lerp(s[3], a + 0.5F);
				Vector3f ru = new Vector3f(s[1]).lerp(s[2], a + 0.5F);
				k.b.quad(lu, lo, ro, ru, 0.9F, 1, 0, 1, 0, 0, 0.9F, 0);
			}
		}

		// Windows before and at the sides, a door behind.
		int glass = broken ? 0xFF303638 : 0xFFFFFFFF;

		for (int i = 0; i < 2; i++) {
			double x = i == 0 ? -0.3 : 0.3;
			k.at(x, 1.25, z1 - 0.075, 0, -3.8, 0);
			window(k, 0.46, 0.5, glass, trim);
			k.end();
		}

		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 0.632, 1.25, -1.2, s * 90, -2.6, 0);
			window(k, 0.6, 0.46, glass, trim);
			k.end();
		}

		k.at(0.08, 0, z0 - 0.012, 180);
		k.mat(CommonTiles.WOOD_BROWN).box(-0.32, 0.08, 0, 0.32, 1.55, 0.03, Kit.ALL, 1);
		k.mat(CommonTiles.STEEL, 0xFFE8C070).ball(0.24, 0.8, 0.05, 0.03, 5, 4);
		k.end();

		// The roof and its rail, the chimney, a lamp and a horn.
		k.at(0, h, 0, 0, broken ? -4 : -1.5, 0).mat(CommonTiles.PAINT, trim).bev(-0.8, 0, z0 - 0.12, 0.8, 0.08, z1 + 0.12, 0.03, Kit.ALL);
		k.mat(CommonTiles.PIPE, Kit.DARK).at(-0.42, 0.05, -1.6).lathe(7, 0.07, 0, 0.07, 0.5, 0.1, 0.5, 0.1, 0.56, 0, 0.62).end();

		if (!broken) {
			k.mat(CommonTiles.IRON).bar(-0.7, 0.2, z1 + 0.05, 0.7, 0.2, z1 + 0.05, 0.015, 0.015, 4).post(-0.7, z1 + 0.05, 0.05, 0.2, 0.015, 0.015, 4).post(0.7, z1 + 0.05, 0.05, 0.2, 0.015, 0.015, 4);
			k.mat(HarbourTiles.BRONZE).bar(0.35, 0.16, -0.9, 0.35, 0.18, -0.5, 0.025, 0.09, 7);
			k.mat(CommonTiles.PAINT, Kit.SALT).at(0.0, 0.08, -1.3);
			lifeRing(k.at(0, 0.03, 0, 0, -90, 0), 0.26);
			k.end().end();
		}

		k.end().end();
	}

	/** A window with a frame and a sill, its middle at the origin, looking to +z. */
	static void window(Kit k, double w, double h, int glass, int frame) {
		k.mat(HarbourTiles.GLASS_PORT, glass).onSouth(-w / 2, -h / 2, w / 2, h / 2, 0.004, 0, 0, 1, 1);
		k.mat(CommonTiles.WOOD_PAINTED, frame);
		k.box(-w / 2 - 0.04, h / 2, 0, w / 2 + 0.04, h / 2 + 0.05, 0.035).box(-w / 2 - 0.05, -h / 2 - 0.05, 0, w / 2 + 0.05, -h / 2, 0.05);
		k.box(-w / 2 - 0.04, -h / 2, 0, -w / 2, h / 2, 0.035).box(w / 2, -h / 2, 0, w / 2 + 0.04, h / 2, 0.035).box(-0.012, -h / 2, 0, 0.012, h / 2, 0.02);
	}

	/** A life ring in the plane of x and y, its middle at the origin. */
	static void lifeRing(Kit k, double r) {
		for (int i = 0; i < 4; i++) {
			Vector3f[] at = new Vector3f[4];

			for (int j = 0; j < 4; j++) {
				double a = Math.toRadians(i * 90 + j * 30);
				at[j] = Kit.p(Math.cos(a) * r, Math.sin(a) * r, 0);
			}

			k.mat(CommonTiles.PAINT, i % 2 == 0 ? 0xFFC8502E : 0xFFF0EADC).tube(r * 0.24, 7, false, at);
		}

		k.mat(CommonTiles.ROPE).hoop(0, 0, 0, r * 1.28, 0.012, 12, 3, 2);
	}

	// --- The steel launch ------------------------------------------------------------------------------------

	private static final Lines LAUNCH = new Lines(5.6, 2.1, 1.15, 0.8, 0.3);

	/** The harbour's steel launch with a cabin; broken: half in the ground, plates gone, open to the sky. */
	private static void boatLaunch(Kit k, boolean broken) {
		int paint = broken ? Kit.mix(boatPaint(k, 1), 0xFFA88870, 0.45) : boatPaint(k, 1);
		BoatHole hole = broken ? (t, s, side) -> side < 0 && t > 0.5 && t < 0.8 && s > 0.3 && s < 0.9 || side > 0 && t > 0.15 && t < 0.36 && s > 0.45 : null;
		k.at(0, broken ? -0.28 : 0.34, 0, 0, broken ? -4 : 0, broken ? -9 : 0);
		k.mat(HarbourTiles.HULL_LOW);
		skin(k, LAUNCH, 0, 0.66, 12, 4, 0, false, hole);
		k.mat(HarbourTiles.HULL_PLATE, paint);
		skin(k, LAUNCH, 0.66, 1, 12, 2, 0, false, hole);
		transom(k, LAUNCH, 0.1, 4, false);
		k.mat(CommonTiles.RUST);
		skin(k, LAUNCH, broken ? 0 : 0.7, 1, 12, broken ? 6 : 1, 0.03, true, hole);
		transom(k, LAUNCH, broken ? 0.1 : 0.7, 1, true);
		k.mat(broken ? CommonTiles.RUST : CommonTiles.IRON);
		gunwale(k, LAUNCH, 0.07, 0.07, hole);
		keel(k, LAUNCH, 0.1);
		bowMark(k, LAUNCH, 3, 0xFFF4EEE0, 0.7, 0.86, 0.72, 0.94);

		if (broken) {
			k.mat(CommonTiles.RUST);
			ribs(k, LAUNCH, 0.12, 0.84, 7, 0.06, 1);
		}

		// The deck.
		int n = 8;
		k.mat(HarbourTiles.CHEQUER, broken ? 0xFFD8B8A0 : 0xFFFFFFFF).both(broken);

		for (int i = 0; i < n; i++) {
			if (broken && (i == 4 || i == 5 || i == 1)) {
				continue;
			}

			Vector3f a = LAUNCH.at(0.01 + 0.94 * i / n, 0.72, 1, 0.03);
			Vector3f b = LAUNCH.at(0.01 + 0.94 * (i + 1) / n, 0.72, 1, 0.03);

			for (int s = 0; s < 2; s++) {
				float q = s == 0 ? -1 : 0;
				k.quad(Kit.p(a.x * q, a.y, a.z), Kit.p(b.x * q, b.y, b.z), Kit.p(b.x * (q + 1), b.y, b.z), Kit.p(a.x * (q + 1), a.y, a.z), 0, 0, 1, 0.7);
			}
		}

		k.both(false);
		double deck = LAUNCH.at(0.45, 0.72, 1, 0).y;
		int house = Kit.mix(paint, Kit.SALT, 0.8);
		k.mat(CommonTiles.PAINT_PANEL, house).at(0, deck, 0.25);

		// The cabin: a box with a sloping front.
		double w = 0.72;
		double h = 1.0;
		k.quad(Kit.p(-w, h, 0.55), Kit.p(-w, 0, 0.95), Kit.p(w, 0, 0.95), Kit.p(w, h, 0.55), 0, 0, 1, 0.8);
		k.quad(Kit.p(w, h, -0.75), Kit.p(w, 0, -0.75), Kit.p(-w, 0, -0.75), Kit.p(-w, h, -0.75), 0, 0, 1, 0.8);
		k.quad(Kit.p(-w, h, -0.75), Kit.p(-w, 0, -0.75), Kit.p(-w, 0, 0.95), Kit.p(-w, h, 0.55), 0, 0, 1, 0.8);
		k.quad(Kit.p(w, h, 0.55), Kit.p(w, 0, 0.95), Kit.p(w, 0, -0.75), Kit.p(w, h, -0.75), 0, 0, 1, 0.8);
		k.mat(CommonTiles.PAINT, paint).bev(-w - 0.08, h, -0.85, w + 0.08, h + 0.07, 0.68, 0.025, Kit.ALL);

		for (int s = -1; s <= 1; s += 2) {
			for (int i = 0; i < 2; i++) {
				k.at(s * (w + 0.005), 0.58, -0.4 + i * 0.6, s * 90);
				portRing(k, 0.15, broken ? 0xFF282C2E : 0xFFFFFFFF, false);
				k.end();
			}

			k.at(s * 0.36, 0.6, 0.72, 0, -21.8, 0);
			window(k, 0.5, 0.46, broken ? 0xFF303638 : 0xFFFFFFFF, 0xFF606468);
			k.end();
		}

		k.mat(CommonTiles.PIPE, Kit.DARK).at(-0.4, h, -0.5).lathe(7, 0.06, 0, 0.06, 0.45, 0, 0.46).end();

		if (!broken) {
			k.mat(CommonTiles.IRON).post(0.3, -0.4, h, h + 0.9, 0.02, 0.014, 5).bar(0.1, h + 0.7, -0.4, 0.5, h + 0.7, -0.4, 0.01, 0.01, 4);
			k.mat(CommonTiles.PAINT, 0xFFC04838).ball(0.3, h + 0.94, -0.4, 0.05, 6, 4);
			k.at(0.0, h + 0.25, 0.3).mat(CommonTiles.STEEL).bar(0, 0, -0.1, 0, 0, 0.1, 0.1, 0.13, 8).bar(0, -0.2, -0.02, 0, -0.08, -0.02, 0.05, 0.03, 6);
			k.mat(HarbourTiles.LENS_LIGHT, 0xFFB8B4A8).onSouth(-0.1, -0.1, 0.1, 0.1, 0.105, 0, 0, 1, 1).end();
		}

		k.end();
		// The engine box behind, open in the broken one.
		k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.9)).bev(-0.42, deck, -1.9, 0.42, deck + 0.45, -1.05, 0.03);
		k.mat(CommonTiles.LOUVRE, Kit.shade(paint, 0.9)).onNorth(-0.3, deck + 0.08, 0.3, deck + 0.38, -1.906, 0, 0, 1, 1);

		if (broken) {
			k.mat(CommonTiles.MACHINE).onTop(-0.36, -1.84, 0.36, -1.1, deck + 0.455, 0, 0, 1, 1);
		} else {
			// Tyres along the side.
			for (int s = -1; s <= 1; s += 2) {
				for (int i = 0; i < 2; i++) {
					Vector3f p = LAUNCH.at(0.3 + 0.3 * i, 0.9, s, 0);
					k.mat(HarbourTiles.HOSE).hoop(p.x + s * 0.09, p.y - 0.1, p.z, 0.17, 0.075, 9, 5, 0);
					k.mat(CommonTiles.ROPE).bar(p.x + s * 0.03, p.y + 0.28, p.z, p.x + s * 0.09, p.y + 0.05, p.z, 0.012, 0.012, 3);
				}
			}

			// Propeller and rudder.
			k.mat(HarbourTiles.BRONZE).at(0, 0.24, -2.72, 180);
			screw(k, 0.26, 3);
			k.end();
			k.mat(CommonTiles.RUST).box(-0.02, 0.05, -3.05, 0.02, 0.62, -2.85);
		}

		k.end();

		if (broken) {
			k.mat(CommonTiles.ROCK_SALT, 0xFFF4ECE0).heap(0.2, 0, 1.2, 1.5, 0.34, 1.5, 6, 0.5).heap(-0.9, 0, -0.9, 0.7, 0.26, 1.7, 8, 0.5).heap(1.1, 0, -0.8, 0.5, 0.2, 1.4, 9, 0.5);
			k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 1.25, 0.1, 0.9, 0.7, 0.55, 3, 10).cross(CommonTiles.TUFT, 0xFFF0E8D0, -1.3, 0, -0.4, 0.6, 0.5, 3, 40);
			k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, -1.4, 0.03, 1.6, 1.6);
			k.mat(HarbourTiles.HULL_TORN, paint).both(true).at(-1.45, 0.04, 0.8, 30, 6, 4).surface(1, 1, (a, b) -> Kit.p(-0.6 + 1.2 * a, 0, -0.45 + 0.9 * b)).end().both(false);
		} else {
			for (int i = -1; i <= 1; i++) {
				keelPile(k.other(k.v + i), i * 1.7, 0.28, 0.7);
			}

			k.mat(CommonTiles.RUST);

			for (int s = -1; s <= 1; s += 2) {
				for (int i = -1; i <= 1; i += 2) {
					Vector3f p = LAUNCH.at(0.46 + i * 0.22, 0.6, s, 0);
					k.bar(p.x, p.y + 0.34, p.z, s * 1.25, 0.02, p.z, 0.04, 0.04, 6).box(s * 1.25 - 0.14, 0, p.z - 0.14, s * 1.25 + 0.14, 0.03, p.z + 0.14);
				}
			}
		}
	}

	// --- Parts of ships ------------------------------------------------------------------------------------------

	/** Timber blocks crossed under a keel, their upper side at h, at z. */
	private static void keelPile(Kit k, double z, double h, double w) {
		k.mat(CommonTiles.WOOD_TAR, 0xFFF0E0CC);
		k.bev(-w / 2, 0, z - 0.17, w / 2, h * 0.52, z + 0.17, 0.02);
		k.at(0, 0, z, k.r(3, -6, 6)).bev(-0.16, h * 0.52, -0.26, 0.16, h, 0.26, 0.02).end();
	}

	/** Blocks for a keel: 0: high crossed timbers, 1: one with a wedge, 2: an iron stand with a wooden saddle. */
	private static void keelBlock(Kit k) {
		switch (k.kind(3)) {
			case 0 -> {
				for (int i = 0; i < 4; i++) {
					boolean turn = i % 2 == 1;
					k.at(0, i * 0.24, 0, k.r(i, -4, 4) + (turn ? 90 : 0));

					for (int s = -1; s <= 1; s += 2) {
						k.mat(CommonTiles.WOOD_TAR, k.r(9 + i * 2 + s) < 0.4 ? 0xFFE8D0B4 : 0xFFFFF4E4).bev(-0.55, 0, s * 0.32 - 0.13, 0.55, 0.24, s * 0.32 + 0.13, 0.02);
					}

					k.end();
				}

				k.mat(CommonTiles.WOOD_BROWN).bev(-0.3, 0.96, -0.2, 0.3, 1.08, 0.2, 0.02);
			}
			case 1 -> {
				k.mat(CommonTiles.WOOD_TAR).bev(-0.6, 0, -0.2, 0.6, 0.34, 0.2, 0.03);
				k.mat(CommonTiles.WOOD_BROWN).bev(-0.42, 0.34, -0.17, 0.42, 0.56, 0.17, 0.02);
				k.mat(CommonTiles.BOARD_GREY).beam(-0.4, 0.6, 0.02, 0.36, 0.585, 0, 0.16, 0.06);
				k.mat(CommonTiles.IRON).box(-0.5, 0.1, -0.21, -0.44, 0.345, 0.21).box(0.44, 0.1, -0.21, 0.5, 0.345, 0.21);
			}
			default -> {
				k.mat(CommonTiles.RUST);

				for (int s = -1; s <= 1; s += 2) {
					k.beam(s * 0.5, 0, -0.3, s * 0.2, 0.7, 0, 0.07, 0.07).beam(s * 0.5, 0, 0.3, s * 0.2, 0.7, 0, 0.07, 0.07).box(s * 0.5 - 0.1, 0, -0.38, s * 0.5 + 0.1, 0.02, 0.38).box(s * 0.38 - 0.03, 0.25, -0.2, s * 0.38 + 0.03, 0.31, 0.2);
				}

				k.box(-0.42, 0.25, -0.03, 0.42, 0.31, 0.03).box(-0.3, 0.7, -0.14, 0.3, 0.76, 0.14);
				k.mat(CommonTiles.WOOD_BROWN).beam(-0.42, 0.95, 0, -0.02, 0.8, 0, 0.24, 0.1).beam(0.42, 0.95, 0, 0.02, 0.8, 0, 0.24, 0.1);
			}
		}
	}

	/** A shore leaning to -z, 2.4 high, against whatever stands behind it. */
	private static void shoreProp(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).beam(0, 0.06, 0.55, 0, 2.4, -0.4, 0.14, 0.14).box(-0.25, 0, 0.35, 0.25, 0.07, 0.8).box(-0.2, 2.2, -0.5, 0.2, 2.55, -0.42);
		k.mat(CommonTiles.WOOD_BROWN).beam(-0.12, 0.11, 0.66, 0.16, 0.13, 0.62, 0.1, 0.05);

		if (k.kind(2) == 1) {
			k.mat(CommonTiles.IRON).at(0, 1.2, 0.09, 0, -22, 0).box(-0.08, -0.03, -0.09, 0.08, 0.03, 0.09).end();
			k.mat(CommonTiles.ROPE).at(0, 0.7, 0.29, 0, -22, 0).hoop(0, 0, 0, 0.11, 0.018, 7, 4, 1).hoop(0, 0.04, 0, 0.11, 0.018, 7, 4, 1).end();
		}
	}

	/** Plating of a big ship with its frames behind it: 0 standing, 1 leaning back, 2 lying on the ground with the frames up. */
	private static void hullSegment(Kit k) {
		int kind = k.kind(3);
		int paint = k.pick(2, Kit.SALT, Kit.TEAL, Kit.GREY, Kit.RED, Kit.NAVY);

		if (kind == 2) {
			k.at(0, 0.2, 0, 0, 86, 0).at(0, -1.7, 0);
		} else {
			k.at(0, -0.05, 0, 0, kind == 1 ? -17 : -3, k.r(3, -4, 4));
		}

		double r = 5.0;
		Kit.Surface f = (a, b) -> {
			double y = 3.5 * (1 - b);
			double bulge = Math.sqrt(r * r - (y - 2.2) * (y - 2.2)) - r;
			return Kit.p(-1.7 + 3.4 * a, y, bulge + 0.25);
		};
		boolean[][] gone = new boolean[6][6];

		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < 6; j++) {
				gone[i][j] = i == 5 && j < 1 + k.r(20 + j) * 3 || i == 0 && j == 0 || i == 2 && j == 1 && k.r(5) < 0.6;
			}
		}

		k.mat(HarbourTiles.HULL_PLATE, paint).surface(6, 6, f, (i, j) -> gone[i][j] || j >= 4);
		k.mat(HarbourTiles.HULL_LOW).surface(6, 6, f, (i, j) -> gone[i][j] || j < 4);
		// The torn edges: a strip that ends in rags.
		k.mat(HarbourTiles.HULL_TORN, paint).both(true);

		for (int j = 0; j < 4; j++) {
			Vector3f a = f.at(1, j / 6.0F);
			Vector3f b = f.at(1, (j + 1) / 6.0F);
			double x = gone[5][j] ? 1.13 : 1.69;
			k.quad(Kit.p(x, a.y, a.z), Kit.p(x, b.y, b.z), Kit.p(x + 0.5, b.y, b.z + 0.07), Kit.p(x + 0.5, a.y, a.z + 0.05), 0.35, j * 0.25, 1, j * 0.25 + 0.25);
			k.quad(Kit.p(-2.1, a.y, a.z - 0.05), Kit.p(-2.1, b.y, b.z - 0.04), Kit.p(-1.69, b.y, b.z), Kit.p(-1.69, a.y, a.z), 0.9, j * 0.25, 0.4, j * 0.25 + 0.25);
		}

		// Inside: rust, frames and stringers.
		k.both(false).mat(CommonTiles.RUST).surface(6, 6, (a, b) -> f.at(1 - a, b).add(0, 0, -0.02F), (i, j) -> gone[5 - i][j]);

		for (int i = 0; i < 4; i++) {
			double x = -1.45 + i * 0.95;
			double top = i == 3 ? 0.55 : i == 0 ? 0.9 : 1.06;
			Vector3f before = f.at(0, 1);

			for (int j = 1; j <= 5; j++) {
				Vector3f p = f.at(0, (float) (1 - top * j / 5));
				k.beam(x, before.y, before.z - 0.12, x, p.y, p.z - 0.12, 0.07, 0.2);
				before = p;
			}
		}

		for (int i = 0; i < 2; i++) {
			Vector3f p = f.at(0, 0.32F + i * 0.36F);
			k.box(-1.65, p.y - 0.04, p.z - 0.16, i == 0 ? 0.95 : 1.65, p.y + 0.04, p.z - 0.02);
		}

		if (k.r(7) < 0.6) {
			Vector3f p = f.at(0, 0.38F);
			k.at(-0.6, p.y, p.z + 0.01);
			portRing(k, 0.17, 0xFF30383A, false);
			k.end();
		}

		k.mat(HarbourTiles.FREIGHT_MARKS, 0xFFF4EEE0).quarter(3, 0.05, 1.55, 0.95, 2.35, 0.275);

		if (kind == 2) {
			k.end().end();
			k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 1.2, 0, 1.6, 0.7, 0.55, 3, 10).cross(CommonTiles.TUFT, 0xFFF0E8D0, -1.4, 0, -1.5, 0.6, 0.5, 3, 40);
		} else {
			k.end();
			k.mat(CommonTiles.ROCK, 0xFFF4ECE0).heap(-0.5, 0, 0.35, 1.3, 0.28, 0.6, 6, 0.6).heap(0.9, 0, -0.2, 1.0, 0.24, 0.6, 8, 0.6);
			k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 1.0, 0.1, 0.4, 0.6, 0.5, 3, 10);

			if (kind == 1) {
				k.mat(CommonTiles.RUST).beam(0.7, 0, -1.6, 0.6, 1.8, -0.5, 0.1, 0.1).beam(-0.9, 0, -1.6, -0.9, 1.8, -0.5, 0.1, 0.1);
			}
		}
	}

	/** A keel with its ribs standing up, the planks long gone: 0 wood, 1 steel. */
	private static void hullRibs(Kit k) {
		boolean steel = k.kind(2) == 1;
		Lines l = new Lines(9.0, 3.4, 2.3, 0.7, 0.4);
		k.at(0, -0.12, 0, 0, 0, k.r(2, -5, 5)).mat(steel ? CommonTiles.RUST : CommonTiles.WOOD_GREY, 0xFFF0E8DC);
		Vector3f before = null;

		for (int i = 0; i <= 4; i++) {
			Vector3f p = Kit.p(0, 0.14, -2.7 + i * 1.35);

			if (before != null) {
				k.beam(0, before.y, before.z, 0, p.y, p.z, 0.26, 0.3);
			}

			before = p;
		}

		for (int i = 0; i < 6; i++) {
			double t = 0.2 + i * 0.12;

			for (int side = -1; side <= 1; side += 2) {
				double end = k.r(10 + i * 2 + (side + 1) / 2);
				end = end < 0.2 ? 0.45 : end < 0.45 ? 0.72 : 1.0;
				Vector3f a = l.at(t, 0.02, side, 0.05);

				for (int j = 1; j <= 5; j++) {
					Vector3f p = l.at(t, end * j / 5, side, 0.05);
					k.beam(a.x, a.y + 0.1, a.z, p.x, p.y + 0.1, p.z, steel ? 0.07 : 0.15, steel ? 0.2 : 0.17);
					a = p;
				}
			}

			k.box(-0.5, 0.26, (t - 0.5) * 9 - 0.07, 0.5, 0.4, (t - 0.5) * 9 + 0.07);
		}

		// A few planks still hold.
		k.mat(steel ? CommonTiles.RUST : HarbourTiles.CLINKER, steel ? 0xFFFFFFFF : Kit.mix(boatPaint(k, 3), 0xFFB8B0A0, 0.5)).both(true);

		for (int side = -1; side <= 1; side += 2) {
			double s0 = 0.38 + 0.2 * k.r(30 + side);
			int g = side;
			k.surface(4, 1, (a, b) -> l.at(0.2 + 0.36 * a + (g > 0 ? 0.2 : 0), s0 + 0.14 * (1 - b), g, 0));
			k.surface(2, 1, (a, b) -> l.at(0.44 + 0.24 * a - (g > 0 ? 0.2 : 0), s0 - 0.16 + 0.13 * (1 - b), g, 0));
		}

		k.both(false).end();
		k.mat(CommonTiles.ROCK, 0xFFF4ECE0).heap(0, 0, 0, 1.3, 0.2, 2.8, 6, 0.6);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.5, 0.1, 0.9, 0.7, 0.55, 3, 10).cross(CommonTiles.TUFT, 0xFFF0E8D0, -0.6, 0.1, -1.2, 0.7, 0.5, 3, 40).cross(CommonTiles.TUFT, 0xFFFFFFFF, 1.3, 0, -0.4, 0.6, 0.5, 2, 70);
	}

	/** The bow of a wooden ship standing out of the ground, cut off behind. */
	private static void hullBow(Kit k) {
		int paint = Kit.mix(boatPaint(k, 1), 0xFFB8B0A0, 0.25);
		int trim = boatTrim(k, 2, paint);
		Lines l = new Lines(8.0, 3.4, 2.2, 0.8, 1.2);
		k.at(0, -0.25, -2.3, 0, k.kind(2) == 1 ? -9 : 0, k.r(4, -4, 4));
		BoatHole cut = (t, s, side) -> t < 0.62;
		k.mat(HarbourTiles.CLINKER_TAR);
		skin(k, l, 0, 0.6, 16, 4, 0, false, cut);
		k.mat(HarbourTiles.CLINKER, paint);
		skin(k, l, 0.6, 0.92, 16, 2, 0, false, cut);
		k.mat(CommonTiles.WOOD_PAINTED, trim);
		skin(k, l, 0.92, 1, 16, 1, -0.03, false, cut);
		k.mat(HarbourTiles.HULL_INSIDE);
		skin(k, l, 0, 1, 16, 5, 0.06, true, cut);
		k.mat(CommonTiles.BOARD_GREY);
		ribs(k, l, 0.65, 0.9, 4, 0.12, 0.99);
		bowMark(k, l, k.pick(5, 0, 0, 2), 0xFFFFFFFF, 0.83, 0.92, 0.66, 0.88);
		Vector3f a = l.at(0.62, 0, 1, 0);
		Vector3f before = Kit.p(0, a.y, a.z);
		k.mat(CommonTiles.BOARD_GREY);

		for (int i = 1; i <= 4; i++) {
			double t = 0.62 + 0.095 * i;
			Vector3f p = Kit.p(0, l.keel(t) - 0.04, l.at(t, 0, 1, 0).z);
			k.beam(0, before.y, before.z, 0, p.y, p.z, 0.2, 0.22);
			before = p;
		}

		Vector3f top = l.at(1, 1, 1, 0);
		k.beam(0, before.y, before.z, 0, top.y + 0.35, top.z + 0.06, 0.2, 0.22);
		k.mat(CommonTiles.WOOD_PAINTED, trim);

		for (int side = -1; side <= 1; side += 2) {
			for (int i = 10; i < 16; i++) {
				Vector3f p = l.at(i / 16.0, 1, side, 0);
				Vector3f q = l.at((i + 1) / 16.0, 1, side, 0);
				k.beam(p.x, p.y, p.z, q.x, q.y, q.z, 0.14, 0.1);
			}
		}

		k.end();
		k.mat(CommonTiles.ROCK, 0xFFF4ECE0).heap(0.2, 0, -0.6, 1.7, 0.4, 1.4, 6, 0.5);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 1.2, 0.1, 0.3, 0.7, 0.55, 3, 10).cross(CommonTiles.TUFT, 0xFFF0E8D0, -1.1, 0.1, 0.4, 0.7, 0.55, 3, 40);
	}

	/** A porthole's brass ring with bolts, its middle at the origin, looking to +z. */
	static void portRing(Kit k, double r, int glass, boolean lit) {
		if (lit) {
			k.mat(CommonTiles.LAMP_WARM).bright();
		} else {
			k.mat(HarbourTiles.GLASS_PORT, glass);
		}

		k.at(0, 0, 0.012, 0, 90, 0).disc(0, 0, 0, r * 0.86, 12, true).end();
		k.lit().mat(HarbourTiles.BRONZE);
		k.at(0, 0, 0, 0, 90, 0).lathe(12, r * 1.22, 0, r * 1.18, 0.03, r * 0.92, 0.045, r * 0.84, 0.0).end();
		k.mat(CommonTiles.IRON);

		for (int i = 0; i < 6; i++) {
			double a = i * Math.PI / 3 + 0.3;
			double x = Math.cos(a) * r * 1.06;
			double y = Math.sin(a) * r * 1.06;
			k.box(x - 0.014, y - 0.014, 0.03, x + 0.014, y + 0.014, 0.052, Kit.ALL & ~Kit.NORTH);
		}
	}

	private static void porthole(Kit k, boolean lit) {
		k.at(0, 0.5, -0.5);
		int kind = k.kind(3);
		portRing(k, kind == 1 ? 0.24 : 0.3, 0xFFFFFFFF, lit);

		if (kind == 2) {
			// The storm cover stands open.
			k.at(-0.37, 0, 0.03, -62).at(0.33, 0, 0, 0, 90, 0).mat(HarbourTiles.BRONZE).lathe(12, 0.32, 0, 0.32, 0.03, 0.26, 0.045, 0, 0.05).disc(0, 0, 0, 0.32, 12, false).end().end();
		}

		k.mat(CommonTiles.SALT_CRUST).onSouth(-0.28, -0.42, 0.28, -0.1, 0.05, 0, 0.3, 1, 0.8);
		k.end();
	}

	/** A ship's screw turning about z, its hub at the origin. */
	private static void screw(Kit k, double r, int blades) {
		k.at(0, 0, 0, 0, 90, 0).lathe(8, 0, -0.14 * r * 2, r * 0.17, -0.12 * r * 2, r * 0.2, 0, r * 0.15, 0.14 * r * 2, 0, 0.2 * r * 2).end();
		k.both(true);

		for (int i = 0; i < blades; i++) {
			k.at(0, 0, 0, 0, 0, i * 360.0 / blades);
			k.surface(3, 4, (a, b) -> {
				double q = 1 - b;
				double rr = r * (0.12 + 0.88 * q);
				double w = r * (0.12 + 0.62 * Math.sin(Math.PI * Math.min(1, 0.15 + q * 0.8)));
				double x = (a - 0.5) * w * (q > 0.99 ? 0.5 : 1) + 0.12 * r * q * q;
				return Kit.p(x, rr, -(a - 0.5) * w * (0.75 - 0.4 * q));
			});
			k.end();
		}

		k.both(false);
	}

	/** 0: a big bronze screw leaning back against something, 1: a rusty one lying flat, 2: one on a wooden stand. */
	private static void propeller(Kit k) {
		switch (k.kind(3)) {
			case 0 -> {
				k.at(0, 0.84, -0.12, 0, -14, k.r(1, 0, 90)).mat(HarbourTiles.BRONZE);
				screw(k, 0.88, 4);
				k.end();
				k.mat(CommonTiles.WOOD_TAR).box(-0.4, 0, 0.15, 0.4, 0.09, 0.25);
			}
			case 1 -> {
				k.at(0, 0.24, 0, k.r(1, 0, 90), -84, 0).mat(CommonTiles.RUST);
				screw(k, 0.9, 3);
				k.end();
				k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.3, 0, 0.35, 0.5, 0.4, 2, 10).cross(CommonTiles.TUFT, 0xFFF0E8D0, -0.4, 0, -0.2, 0.5, 0.42, 2, 60);
				k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, 0, 0.012, 0, 1.4);
			}
			default -> {
				k.at(0, 0.98, 0.0, 0, 0, 45).mat(HarbourTiles.BRONZE);
				screw(k, 0.62, 4);
				k.end();
				k.mat(CommonTiles.IRON).bar(0, 0.98, -0.4, 0, 0.98, 0.25, 0.05, 0.05, 7);
				k.mat(CommonTiles.WOOD_BROWN).beam(-0.4, 0, -0.35, 0, 1.0, -0.35, 0.1, 0.1).beam(0.4, 0, -0.35, 0, 1.0, -0.35, 0.1, 0.1).box(-0.5, 0, -0.45, 0.5, 0.08, -0.25);
				k.box(-0.05, 0, -0.35, 0.05, 0.09, 0.4).beam(0, 0.06, 0.35, 0, 0.7, -0.33, 0.07, 0.07);
			}
		}
	}

	/** A mast standing alone, 7.6 high; {@code rigged}: with shrouds, rope steps and a furled sail. */
	private static void mast(Kit k, boolean rigged) {
		int sail = k.pick(1, 0xFFB9654A, 0xFFE4D8C0, 0xFF7FA39B, 0xFFD8B061);
		k.mat(CommonTiles.BOARD_GREY, 0xFFF4E4CC).staves(8, 0.17, 0, 0.16, 2.4, 0.13, 5.0, 0.12, 5.2, 0.08, 7.5, 0, 7.55);
		k.mat(CommonTiles.IRON).lathe(8, 0.185, 0, 0.185, 0.12, 0.165, 0.12).lathe(8, 0.155, 4.9, 0.155, 5.0, 0.12, 5.0).lathe(8, 0.135, 5.15, 0.135, 5.24, 0.11, 5.24);
		// The yard, a little askew.
		double tip = rigged ? 0.0 : 0.25;
		k.at(0, 5.0, 0.17, rigged ? 4 : 12, 0, rigged ? 1.5 : 9);
		k.mat(CommonTiles.BOARD_GREY).bar(-2.1, 0, 0, 0, 0, 0, 0.05, 0.075, 6).bar(0, 0, 0, 2.1 - tip * 3, 0, 0, 0.075, 0.05, 6);

		if (rigged) {
			k.mat(CommonTiles.CANVAS, sail);

			for (int i = 0; i < 4; i++) {
				double x0 = -1.8 + i * 0.9;
				k.bar(x0 + 0.03, -0.13, 0.03, x0 + 0.87, -0.13 - 0.02 * (i % 2), 0.03, 0.12 + 0.02 * (i % 2), 0.13, 7);
			}

			k.mat(CommonTiles.ROPE);

			for (int i = 0; i < 5; i++) {
				k.at(-1.8 + i * 0.9, -0.08, 0.02).hoop(0, 0, 0, 0.17, 0.018, 7, 3, 0).end();
			}
		} else {
			// Rags of what was a sail.
			k.mat(CommonTiles.CANVAS_WORN, Kit.mix(sail, 0xFFB8B0A0, 0.3)).both(true).surface(3, 3, (a, b) -> Kit.p(-1.8 + 1.5 * a, -0.05 - 1.7 * b, 0.12 * Math.sin(b * 4 + a * 5) * b)).both(false);
			k.mat(CommonTiles.ROPE).rope(1.3, 0, 0, 1.36, -1.9, 0.05, 0, 0.016, 3);
		}

		k.end();
		k.mat(CommonTiles.PAINT, Kit.RED).ball(0, 7.58, 0, 0.09, 6, 4);

		if (!rigged) {
			return;
		}

		// Shrouds to both sides with rope steps, a stay ahead.
		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.ROPE);

			for (int i = -1; i <= 1; i++) {
				k.rope(s * 0.1, 5.1, 0, s * 1.5, 0.25, i * 0.42, 0.03, 0.017, 3);
				k.mat(CommonTiles.IRON).bar(s * 1.5, 0.27, i * 0.42, s * 1.56, 0, i * 0.42, 0.03, 0.03, 5).mat(CommonTiles.ROPE);
			}

			for (int i = 0; i < 10; i++) {
				double y = 0.65 + i * 0.4;
				double t = (y - 0.25) / 4.85;
				double x = s * (1.5 - 1.4 * t);
				double w = 0.42 * (1 - t);
				k.rope(x, y, -w, x, y, w, 0.03, 0.012, 2);
			}

			k.mat(CommonTiles.WOOD_BROWN).box(s * 1.42 - 0.06, 0.24, -0.55, s * 1.42 + 0.06, 0.3, 0.55);
		}

		k.mat(CommonTiles.ROPE).rope(0, 7.3, 0, 0.06, 4.95, 0.25, 0.1, 0.012, 3);
		k.at(0, 3.2, 0.24);
		CommonLamps.lantern(k, 6, 0.09, 0.24, false, 0xFFFFFFFF);
		k.end();
		k.mat(CommonTiles.ROPE_COIL).both(true).at(0, 1.2, 0.17, 0, 90, 0).disc(0, 0, 0, 0.17, 8, true).end().both(false);
	}

	/** Oars and a boat hook leaning in a corner of the wall. */
	private static void oars(Kit k) {
		for (int i = 0; i < 2 + k.kind(2); i++) {
			double x = -0.22 + i * 0.2;
			k.at(x, 0, -0.18 + i * 0.03, 0, -7, k.r(i, -5, 5));
			k.mat(CommonTiles.BOARD_GREY, 0xFFF4E4C8).post(0, 0, 0.0, 1.75, 0.024, 0.028, 5);
			k.mat(CommonTiles.WOOD_PAINTED, Kit.PAINTS[Math.floorMod(k.v + i / 2, 5)]).bev(-0.075, 1.7, -0.012, 0.075, 2.35, 0.012, 0.01, Kit.ALL).end();
		}

		k.at(0.34, 0, -0.2, 0, -7, -6).mat(CommonTiles.BOARD_GREY).post(0, 0, 0, 2.3, 0.02, 0.02, 5);
		k.mat(CommonTiles.IRON).post(0, 0, 2.28, 2.52, 0.026, 0.004, 5).bow(0, 2.34, 0, 0.12, 2.36, 0, 0.03, 0.12, 0, 0.012, 4, 4).end();
	}

	// --- Figureheads ----------------------------------------------------------------------------------------------

	/** Carved figures from bows, mounted on a wall: 0 a woman holding a lamp ahead, 1 a deep singer's head, 2 a gull with six wings. */
	private static void figurehead(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN).bev(-0.22, 0.05, -0.5, 0.22, 1.5, -0.42, 0.03, Kit.ALL & ~Kit.NORTH);
		k.mat(CommonTiles.IRON).bolts(-0.16, 0.12, -0.41, 0.16, 0.12, -0.41, 2, 0.04).bolts(-0.16, 1.43, -0.41, 0.16, 1.43, -0.41, 2, 0.04);
		int paint = k.pick(2, Kit.TEAL, Kit.RED, Kit.OCHRE, Kit.NAVY);
		int skin = 0xFFE8D4B8;

		switch (k.kind(3)) {
			case 0 -> {
				// The dress flows out of the scroll below; she leans out over the sea.
				k.mat(HarbourTiles.CARVED, paint);
				k.at(0, 0.0, -0.4, 0, 24, 0);
				k.staves(9, 0.06, 0.05, 0.14, 0.12, 0.17, 0.35, 0.16, 0.6, 0.125, 0.82, 0.15, 1.0, 0.14, 1.12, 0.06, 1.2);
				k.mat(HarbourTiles.CARVED, skin).staves(7, 0.055, 1.18, 0.05, 1.28);
				k.at(0, 1.4, 0.02, 0, -16, 0);
				k.mat(CommonTiles.PAINT, skin).ball(0, 0, 0.0, 0.105, 0.135, 0.11, 8, 6, -90, 90).box(-0.018, -0.03, 0.1, 0.018, 0.02, 0.135);
				k.mat(CommonTiles.PAINT, 0xFF4A4238).box(-0.055, 0.015, 0.095, -0.025, 0.03, 0.112).box(0.025, 0.015, 0.095, 0.055, 0.03, 0.112);
				k.mat(HarbourTiles.CARVED, 0xFF8A5A38).ball(0, 0.03, -0.03, 0.125, 0.135, 0.125, 8, 4, -10, 90);

				for (int s = -1; s <= 1; s += 2) {
					k.tube(0.05, 5, false, s * 0.09, 0.05, -0.05, s * 0.14, -0.12, -0.08, s * 0.13, -0.3, -0.14, s * 0.18, -0.48, -0.22);
				}

				k.end();
				// Arms ahead, a lamp between the hands.
				k.mat(HarbourTiles.CARVED, paint);

				for (int s = -1; s <= 1; s += 2) {
					k.tube(0.045, 6, false, s * 0.14, 1.08, 0.02, s * 0.2, 0.9, 0.18, s * 0.06, 0.92, 0.4);
					k.mat(CommonTiles.PAINT, skin).ball(s * 0.05, 0.93, 0.42, 0.04, 5, 4).mat(HarbourTiles.CARVED, paint);
				}

				k.at(0, 0.8, 0.45, 0, -24, 0);
				CommonLamps.lantern(k, 6, 0.07, 0.17, false, 0xFFFFFFFF);
				k.end().end();
			}
			case 1 -> {
				k.at(0, 0.7, -0.42, 0, 6, 0).mat(HarbourTiles.CARVED, 0xFF8FB0B0);
				// A long head: rings growing and narrowing along z.
				double[] z = {0, 0.2, 0.42, 0.62, 0.82, 0.95};
				double[] w = {0.3, 0.32, 0.27, 0.2, 0.13, 0.0};
				double[] h = {0.36, 0.38, 0.3, 0.2, 0.12, 0.0};
				k.surface(10, 5, (a, b) -> {
					int j = Math.round(b * 5);
					double lon = Math.PI * 2 * a;
					double up = Math.sin(lon) * h[5 - j] + 0.08 * z[5 - j];
					return Kit.p(Math.cos(lon) * w[5 - j], up, z[5 - j]);
				});
				// The mouth, the teeth's comb, eyes, a crown of fins.
				k.mat(CommonTiles.PAINT, 0xFF6A3430).at(0, -0.1, 0.52, 0, 4, 0).box(-0.24, -0.015, 0, 0.24, 0.015, 0.34).end();
				k.mat(CommonTiles.BONE);

				for (int i = 0; i < 7; i++) {
					k.box(-0.2 + i * 0.062, -0.16, 0.6 + 0.22 * (1 - Math.abs(i - 3) / 3.0), -0.175 + i * 0.062, -0.08, 0.63 + 0.22 * (1 - Math.abs(i - 3) / 3.0));
				}

				for (int s = -1; s <= 1; s += 2) {
					k.mat(CommonTiles.STEEL, 0xFFE8C070).ball(s * 0.27, 0.12, 0.4, 0.055, 6, 5);
					k.mat(CommonTiles.PAINT, 0xFF1C2024).ball(s * 0.305, 0.12, 0.42, 0.028, 5, 4);
					int g = s;
					k.mat(HarbourTiles.CARVED, paint).both(true).surface(1, 2, (a, b) -> Kit.p(g * (0.28 + 0.3 * b), 0.05 + 0.24 * b + (a - 0.5) * 0.3 * (1 - b * 0.6), 0.1 - 0.12 * b)).both(false);
				}

				k.mat(HarbourTiles.CARVED, paint).both(true).surface(4, 1, (a, b) -> Kit.p(0, 0.36 + (1 - b) * (0.28 - 0.2 * a), 0.05 + 0.5 * a - 0.12 * (1 - b))).both(false);
				k.end();
			}
			default -> {
				k.at(0, 0.62, -0.38, 0, 34, 0).mat(HarbourTiles.CARVED, 0xFFF0EADC);
				k.staves(8, 0.02, -0.2, 0.1, 0.05, 0.15, 0.3, 0.14, 0.5, 0.08, 0.68, 0.075, 0.76);
				k.at(0, 0.84, 0.02, 0, -20, 0).mat(CommonTiles.PAINT, 0xFFF0EADC).ball(0, 0, 0, 0.1, 0.1, 0.12, 7, 5, -90, 90);
				k.mat(CommonTiles.PAINT, Kit.ORANGE).bar(0, 0.0, 0.1, 0, -0.03, 0.3, 0.04, 0.008, 5);
				k.mat(CommonTiles.PAINT, 0xFF1C2024).box(-0.1, 0.02, 0.03, -0.085, 0.05, 0.06).box(0.085, 0.02, 0.03, 0.1, 0.05, 0.06).end();
				k.both(true);

				for (int s = -1; s <= 1; s += 2) {
					for (int i = 0; i < 3; i++) {
						int n = i;
						int g = s;
						k.mat(HarbourTiles.CARVED, i == 1 ? paint : 0xFFF0EADC);
						k.surface(3, 1, (a, b) -> Kit.p(g * (0.1 + 0.72 * a * (1 - n * 0.16)), 0.52 - n * 0.16 + 0.34 * a - 0.24 * a * a - b * (0.2 - 0.1 * a), -0.06 - 0.2 * a - n * 0.02));
					}
				}

				k.both(false).end();
			}
		}
	}
}
