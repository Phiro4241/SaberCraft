package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.OutpostsTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.area.flats.Hull;
import com.phiro.sabercraft.planet.area.flats.Ship;
import com.phiro.sabercraft.planet.area.flats.Ship.Part;

/**
 * Phase 34: the great wreck's skin, its bare frames and what hangs between them, drawn where {@link Ship} says (placed unturned, all of it in the ship's own
 * crooked axes).
 */
final class WreckModels {
	private static final int CREAM = 0xFFF1EADA;
	private static final int BAND = 0xFF4F938D;
	private static final int KEEL = 0xFFB4553F;
	private static final int BARE = 0xFFB4AEA2;

	private WreckModels() {
	}

	static void init() {
		LiningModels.init();
		WreckThings.init();
		PropModels.add("wreck_skin", Kit.of(WreckModels::skin));
		PropModels.add("wreck_frame", Kit.of(WreckModels::frame));
		PropModels.add("wreck_bay", Kit.of(WreckModels::bay));
	}

	private static Vector3f local(Vec3 at, Vec3 foot) {
		return Kit.p(at.x - foot.x, at.y - foot.y, at.z - foot.z);
	}

	/** A point of the hull: {@code in} 0 on its skin, 1 on the lining. Where it is torn, its edge is bent a little. */
	private static Vector3f point(Part p, double u, double row, int side, double in, Vec3 foot) {
		double[] q = Ship.skin(u, row, side, 0.0);

		if (in > 0.0) {
			double[] l = Ship.lining(u, row, side, Ship.in(u));
			return local(p.at(u, q[0] + (l[0] - q[0]) * in, q[1] + (l[1] - q[1]) * in), foot);
		}

		double gap = Ship.gap(p, u, q[0], q[1]);
		double[] b = Ship.skin(u, row, side, gap > -1.2 && gap < 0.9 ? Ship.bend(u, q[0], q[1], Math.min(gap, 0)) * 0.22 : 0.0);
		return local(p.at(u, b[0], b[1]), foot);
	}

	/** The paint: white, a band of sea green under the windows, red below the waterline; bare and rusty where it is torn. */
	private static int paint(Part p, double u, double row, double v, double gap, float chance) {
		double old = Math.sin(u * 0.55 + row * 0.8) + Math.sin(u * 0.23 - row * 0.37 + p.index * 2.0) + chance * 0.8;
		int base = row < 8 ? KEEL : row >= 10 && row < 12 ? BAND : CREAM;

		if (gap > -1.3) {
			return Kit.mix(0xFF6E5A4C, base, Math.clamp(-gap / 1.6, 0.0, 0.8));
		}

		return old > 1.75 ? Kit.mix(base, 0xFFC08A5E, 0.45) : Kit.shade(base, 0.93 + chance * 0.10);
	}

	/** Whether four pieces that make a block along and a row are all there and uncut. */
	static boolean whole(Hull hull, int side, int i, int j) {
		for (int e = 0; e < 4; e++) {
			if (!hull.plate(side, i + (e & 1), j + (e >> 1)) || hull.cut(side, i + (e & 1), j + (e >> 1)) != 0) {
				return false;
			}
		}

		return true;
	}

	/** A piece (a fore above, b fore below, c aft below, d aft above), one corner of which may be torn off ({@link Hull#cut}). */
	static void torn(Kit k, Vector3f a, Vector3f b, Vector3f c, Vector3f d, double u0, double v0, double u1, double v1, int cut, boolean front) {
		if (cut == 0) {
			quad(k, a, b, c, d, u0, v0, u1, v1, front);
			return;
		}

		Vector3f[] at = {a, b, c, d};
		float[][] uv = {{(float) u0, (float) v0}, {(float) u0, (float) v1}, {(float) u1, (float) v1}, {(float) u1, (float) v0}};
		int gone = cut == 1 ? 1 : cut == 2 ? 2 : cut == 3 ? 0 : 3;
		int x = (gone + (front ? 1 : 3)) % 4;
		int y = (gone + 2) % 4;
		int z = (gone + (front ? 3 : 1)) % 4;
		k.b.quad(at[x], at[y], at[z], at[z], uv[x][0], uv[x][1], uv[y][0], uv[y][1], uv[z][0], uv[z][1], uv[z][0], uv[z][1]);
	}

	/**
	 * A piece of the hull (variant = piece x 4 + part) from outside: its plates, the panes, and all edges between skin and lining, where it is torn, at the doors
	 * and round the windows. (They get the light out there, by day and night.)
	 */
	private static void skin(Kit k) {
		Part p = Ship.part(k.v & 3);
		int piece = k.v >> 2;
		int band = piece % 6 / 2;
		int side = piece % 2 == 0 ? -1 : 1;
		int from = Ship.pieceFrom(p, piece) * 2;
		Vec3 foot = Ship.pieceFoot(p, piece);

		if (foot == null) {
			return;
		}

		Hull hull = Hull.of(p);

		for (int i = from; i < from + Ship.PIECE * 2; i += 2) {
			for (int j = Ship.ROW_CUTS[band] * 2; j < Ship.ROW_CUTS[band + 1] * 2; j += 2) {
				if (whole(hull, side, i, j) && i >= hull.from && i + 2 <= hull.to && gapped(p, i, j, side) < -1.4) {
					plate(k, p, i / 2.0, i / 2.0 + 1.0, j / 2.0, j / 2.0 + 1.0, side, foot, 0);

					for (int e = 0; e < 4; e++) {
						edges(k, hull, i + (e & 1), j + (e >> 1), side, foot);
					}
				} else {
					for (int e = 0; e < 4; e++) {
						int ii = i + (e & 1);
						int jj = j + (e >> 1);

						if (ii >= hull.from && ii < hull.to && hull.plate(side, ii, jj)) {
							plate(k, p, ii / 2.0, (ii + 1) / 2.0, jj / 2.0, (jj + 1) / 2.0, side, foot, hull.cut(side, ii, jj));
							edges(k, hull, ii, jj, side, foot);
						}
					}
				}

				panes(k, hull, i, j, side, foot);
			}
		}
	}

	private static double gapped(Part p, int i, int j, int side) {
		double[] m = Ship.skin(i / 2.0 + 0.5, j / 2.0 + 0.5, side, 0.0);
		return Ship.gap(p, i / 2.0 + 0.5, m[0], m[1]);
	}

	private static void plate(Kit k, Part p, double u0, double u1, double r0, double r1, int side, Vec3 foot, int cut) {
		double[] m = Ship.skin((u0 + u1) / 2, (r0 + r1) / 2, side, 0.0);
		double gap = Ship.gap(p, (u0 + u1) / 2, m[0], m[1]);
		float chance = Noise.hash((int) Math.floor(u0 / 2.0), (int) Math.floor(r0 / 2.0), side, 340 + p.index);
		// (Round the shots the paint is burnt, not rusted: black at the edge, brown further out.)
		double shot = Ship.shot(p, (u0 + u1) / 2, m[0], m[1]);
		boolean rust = gap > -0.9 && shot > 0.9;
		int colour = shot < 2.2 ? Kit.mix(0xFF1C1917, paint(p, u0, r0, m[1], -9.0, chance), Math.clamp((shot + chance * 0.5 - 0.5) / 1.7, 0.0, 1.0) * 0.9) : paint(p, u0, r0, m[1], gap, chance);
		// Plates two blocks long, the seams run through.
		double tu = frac(u0 / 2.0);
		double tv = 1.0 - frac(r0 / 2.0);
		double lu = (u1 - u0) / 2.0;
		double lv = (r1 - r0) / 2.0;
		Vector3f a = point(p, u0, r1, side, 0.0, foot);
		Vector3f b = point(p, u0, r0, side, 0.0, foot);
		Vector3f c = point(p, u1, r0, side, 0.0, foot);
		Vector3f d = point(p, u1, r1, side, 0.0, foot);

		if (a.y < -1.2 && b.y < -1.2 && c.y < -1.2) {
			return;
		}

		k.mat(rust ? CommonTiles.RUST : r0 < 8 ? HarbourTiles.HULL_LOW : HarbourTiles.HULL_PLATE, colour);
		torn(k, a, b, c, d, tu, tv - lv, tu + lu, tv, cut, side > 0);
	}

	/** The edges of a piece where its neighbours are gone: plate, what lies in the hull, lining. */
	private static void edges(Kit k, Hull hull, int i, int j, int side, Vec3 foot) {
		double u0 = i / 2.0;
		double u1 = u0 + 0.5;
		double r0 = j / 2.0;
		double r1 = r0 + 0.5;
		int cut = hull.cut(side, i, j);

		if (cut != 0) {
			// From the corner beside the lost one to the other.
			boolean falling = cut == 1 || cut == 4;
			edge(k, hull.part, u0, falling ? r1 : r0, u1, falling ? r0 : r1, side, foot, false);
		}

		boolean aft = cut == 2 || cut == 4;
		boolean above = cut > 2;

		if (!hull.plate(side, i - 1, j) && (cut == 0 || aft)) {
			edge(k, hull.part, u0, r0, u0, r1, side, foot, hull.neat(side, i - 1, j));
		}

		if (!hull.plate(side, i + 1, j) && (cut == 0 || !aft)) {
			edge(k, hull.part, u1, r0, u1, r1, side, foot, hull.neat(side, i + 1, j));
		}

		if (!hull.plate(side, i, j - 1) && (cut == 0 || above)) {
			edge(k, hull.part, u0, r0, u1, r0, side, foot, hull.neat(side, i, j - 1));
		}

		if (!hull.plate(side, i, j + 1) && (cut == 0 || !above)) {
			edge(k, hull.part, u0, r1, u1, r1, side, foot, hull.neat(side, i, j + 1));
		}
	}

	/** From skin to lining: smooth where it was built so, else one sees plates, wadding and pipes of the inside. */
	private static void edge(Kit k, Part p, double ua, double ra, double ub, double rb, int side, Vec3 foot, boolean neat) {
		double[] cuts = neat ? new double[] {0.0, 0.5, 1.0} : new double[] {0.0, 0.07, 0.36, 0.64, 0.93, 1.0};
		k.b.twoSided(true);

		for (int n = 0; n + 1 < cuts.length; n++) {
			double at = ua == ub ? Math.min(ra, rb) : Math.min(ua, ub);
			double u0 = neat ? frac(at / 2.0) : 0.0;

			if (neat) {
				k.mat(OutpostsTiles.LINER_PANEL, n == 0 ? 0xFFD4CCB8 : 0xFFE4DCC8);
			} else {
				k.mat(n == 2 ? CommonTiles.CABLES : CommonTiles.RUST, switch (n) {
					case 0, 4 -> 0xFFC8B8A8;
					case 2 -> 0xFF9A948A;
					default -> 0xFF8A7466;
				});
			}

			k.quad(point(p, ua, ra, side, cuts[n], foot), point(p, ua, ra, side, cuts[n + 1], foot), point(p, ub, rb, side, cuts[n + 1], foot), point(p, ub, rb, side, cuts[n], foot),
					u0, n % 2 * 0.5, u0 + 0.25, n % 2 * 0.5 + 0.5);
		}

		k.b.twoSided(false);
	}

	/** The glass of a block along and a row, in its frame. */
	private static void panes(Kit k, Hull hull, int i, int j, int side, Vec3 foot) {
		if (!hull.glass(side, i, j) && !hull.glass(side, i, j + 1)) {
			return;
		}

		double u0 = i / 2.0;
		double u1 = u0 + 1.0;
		double r0 = hull.glass(side, i, j) ? j / 2.0 : j / 2.0 + 0.5;
		double r1 = hull.glass(side, i, j + 1) ? j / 2.0 + 1.0 : j / 2.0 + 0.5;
		boolean canopy = Ship.canopy(hull.part, (int) Math.floor(u0), j / 2);
		double in = Ship.PANE / Ship.in(u0 + 0.5);
		Vector3f a = point(hull.part, u0, r1, side, in, foot);
		Vector3f b = point(hull.part, u0, r0, side, in, foot);
		Vector3f c = point(hull.part, u1, r0, side, in, foot);
		Vector3f d = point(hull.part, u1, r1, side, in, foot);
		k.mat(CommonTiles.STEEL, canopy ? 0xFFB8B4A8 : 0xFFCFC8B6);
		beam(k, a, b);
		beam(k, c, d);

		if (canopy || !hull.glass(side, i, j - 1)) {
			beam(k, b, c);
		}

		if (!hull.glass(side, i, j + 2)) {
			beam(k, d, a);
		}

		double v0 = canopy ? 0.0 : j % 4 == 0 ? 0.0 : 0.5;
		k.glass(OutpostsTiles.WINDOW_SALT, 0xFFFFFF, 215).both(true);
		k.quad(a, b, c, d, 0, v0, 1, canopy ? 1.0 : v0 + 0.5);
		k.both(false).lit();
	}

	private static void beam(Kit k, Vector3f a, Vector3f b) {
		k.beam(a.x, a.y, a.z, b.x, b.y, b.z, 0.13, 0.13);
	}

	private static double frac(double v) {
		return v - Math.floor(v);
	}

	/** a top left, b below, c right of it, d top right (seen from the front if {@code front}). */
	private static void quad(Kit k, Vector3f a, Vector3f b, Vector3f c, Vector3f d, double u0, double v0, double u1, double v1, boolean front) {
		if (front) {
			k.quad(a, b, c, d, u0, v0, u1, v1);
		} else {
			k.quad(d, c, b, a, u1, v0, u0, v1);
		}
	}

	// --- The bare middle ---------------------------------------------------------------------------

	private static final double DEEP = Ship.GIRDER_DEEP;
	private static final double HALF = Ship.GIRDER_HALF;

	/** A piece of a frame (variant = frame x 16 + piece): a girder with holes in its web, bent to the hull's form. */
	private static void frame(Kit k) {
		int frame = k.v >> 4;
		int piece = k.v & 15;
		int side = piece < 3 ? -1 : 1;
		int row0 = Ship.ROW_CUTS[piece % 3];
		int row1 = Ship.ROW_CUTS[piece % 3 + 1];
		double u = Ship.frame(frame);
		Vec3 foot = Ship.frameFoot(frame, piece);
		Part p = Ship.NAVE;

		for (int row = row0; row < row1; row++) {
			if (Ship.brokenFrame(frame, side, row + 0.5)) {
				continue;
			}

			boolean end = Ship.brokenFrame(frame, side, row + 1.5) || Ship.brokenFrame(frame, side, row - 0.5);
			Vector3f[][] q = new Vector3f[4][2];

			for (int e = 0; e < 2; e++) {
				double r = row + e;
				double[] o = Ship.skin(u, r, side, -0.02);
				double[] n = Ship.skin(u, r, side, -DEEP * (end && e == 1 ? 0.7 : 1.0));
				q[0][e] = local(p.at(u - HALF, o[0], o[1]), foot);
				q[1][e] = local(p.at(u + HALF, o[0], o[1]), foot);
				q[2][e] = local(p.at(u - HALF * 0.7, n[0], n[1]), foot);
				q[3][e] = local(p.at(u + HALF * 0.7, n[0], n[1]), foot);
			}

			if (q[0][1].y + foot.y < 51.0) {
				continue;
			}

			float chance = Noise.hash(frame, row, side, 341);
			k.mat(CommonTiles.RUST, chance < 0.3 ? 0xFFE8D8C8 : chance < 0.6 ? 0xFFD8C4B0 : 0xFFC8B8A8);
			k.b.twoSided(true);
			// Outer and inner band.
			quad(k, q[0][1], q[0][0], q[1][0], q[1][1], 0, 0, 0.5, 1, side > 0);
			quad(k, q[2][1], q[2][0], q[3][0], q[3][1], 0.5, 0, 0.9, 1, side < 0);
			// The web: a plate with a round hole every second row.
			Vector3f wo0 = mid(q[0][0], q[1][0], 0.5F);
			Vector3f wo1 = mid(q[0][1], q[1][1], 0.5F);
			Vector3f wi0 = mid(q[2][0], q[3][0], 0.5F);
			Vector3f wi1 = mid(q[2][1], q[3][1], 0.5F);

			if (row % 2 == 0) {
				k.quad(wo1, wo0, wi0, wi1, 0, 0, 1, 1);
			} else {
				float in = 0.26F;
				Vector3f a = mid(wo1, wi1, in);
				Vector3f b = mid(wo0, wi0, in);
				Vector3f c = mid(wo0, wi0, 1 - in);
				Vector3f d = mid(wo1, wi1, 1 - in);
				k.quad(wo1, wo0, b, a, 0, 0, 0.26, 1);
				k.quad(d, c, wi0, wi1, 0.74, 0, 1, 1);
				k.quad(mid(a, b, 0.0F), mid(a, b, in), mid(d, c, in), mid(d, c, 0.0F), 0.26, 0, 0.74, 0.26);
				k.quad(mid(a, b, 1 - in), mid(a, b, 1.0F), mid(d, c, 1.0F), mid(d, c, 1 - in), 0.26, 0.74, 0.74, 1);
			}

			k.b.twoSided(false);

			// Little plates that once carried the skin.
			if (chance > 0.55) {
				Vector3f m = mid(q[0][0], q[1][1], 0.5F);
				k.mat(CommonTiles.STEEL, BARE).box(m.x - 0.2, m.y - 0.16, m.z - 0.2, m.x + 0.2, m.y + 0.16, m.z + 0.2);
			}
		}

		if (piece % 3 == 2 && !Ship.brokenFrame(frame, side, Ship.ROWS - 0.5)) {
			// The ridge's knot, half of it.
			double[] o = Ship.skin(u, Ship.ROWS, side, 0);
			Vector3f m = local(p.at(u, o[0], o[1] - 0.5), foot);
			k.mat(CommonTiles.IRON).ball(m.x, m.y, m.z, 0.62, 0.62, 0.62, 8, 5, -90, 90);
		}
	}

	private static Vector3f mid(Vector3f a, Vector3f b, float t) {
		return new Vector3f(a).lerp(b, t);
	}

	/** Between two frames (variant = bay x 8 + band x 2 + 1 for the south): long bars, plates that still hang there, a cable. */
	private static void bay(Kit k) {
		int bay = k.v >> 3;
		int band = k.v >> 1 & 3;
		int side = (k.v & 1) != 0 ? 1 : -1;
		Vec3 foot = Ship.bayFoot(bay, side, band);
		Part p = Ship.NAVE;
		double u0 = Ship.frame(bay);
		double u1 = Ship.frame(bay + 1);

		for (int row = Ship.ROW_CUTS[band]; row <= Ship.ROW_CUTS[band + 1]; row++) {
			boolean bar = row == 6 || row == 10 || row == 14 || row == 17 || row == 21 || row == 24 || row == Ship.ROWS && side > 0;

			if (!bar || row == Ship.ROW_CUTS[band + 1] && row != Ship.ROWS) {
				continue;
			}

			float chance = Noise.hash(bay, row, side, 342);
			boolean gone0 = Ship.brokenFrame(bay, side, row - 0.1);
			boolean gone1 = Ship.brokenFrame(bay + 1, side, row - 0.1);
			// (One end has to hang on a frame.)
			boolean torn = chance < 0.3 && !gone0;

			if (gone0 && gone1 || chance < 0.14 && row != Ship.ROWS) {
				continue;
			}

			double[] o = Ship.skin(u0, row, side, -0.3);
			double a = gone0 ? u0 + 1.7 : u0;
			double b = gone1 ? u1 - 2.0 : torn ? u1 - 1.4 : u1;
			double sag = torn ? -0.5 : 0.0;
			Vector3f from = local(p.at(a, o[0], o[1] + (gone0 ? -0.6 : 0)), foot);
			Vector3f to = local(p.at(b, o[0], o[1] + sag), foot);
			double thick = row == Ship.ROWS ? 0.42 : 0.2;
			k.mat(CommonTiles.RUST, 0xFFD0BCA8).beam(from.x, from.y, from.z, to.x, to.y, to.z, thick, thick * 1.2);
		}

		// The plates, half a block each: from outside painted, from inside rust.
		Hull hull = Hull.of(p);

		for (int i = (int) Math.floor(u0 * 2.0); i < Math.ceil(u1 * 2.0); i++) {
			if (Math.floor((i / 2.0 + 0.25 - Ship.FRAME_FIRST) / Ship.FRAME_EVERY) != bay) {
				continue;
			}

			for (int j = Ship.ROW_CUTS[band] * 2; j < Ship.ROW_CUTS[band + 1] * 2; j++) {
				if (!hull.plate(side, i, j)) {
					continue;
				}

				double a = i / 2.0;
				double b = a + 0.5;
				double r0 = j / 2.0;
				double r1 = r0 + 0.5;
				Vector3f[] q = new Vector3f[8];

				for (int e = 0; e < 8; e++) {
					q[e] = hang(p, e % 4 < 2 ? a : b, e % 4 == 0 || e % 4 == 3 ? r1 : r0, side, e < 4 ? 0.0 : -0.07, foot);
				}

				if (q[0].y + foot.y < 51.0) {
					continue;
				}

				int row = (int) r0;
				double[] m = Ship.skin(a + 0.25, r0 + 0.25, side, 0.0);
				double there = Ship.plate(a + 0.25, m[0], m[1]);
				float chance = Noise.hash((int) Math.floor(a / 2), row / 2, side, 343);
				int colour = there < 0.35 ? 0xFFB08A6C : row < 8 ? KEEL : row >= 10 && row < 12 ? BAND : Kit.shade(CREAM, 0.88 + chance * 0.12);
				int cut = hull.cut(side, i, j);
				double tu = frac(a / 2.0);
				double tv = 1.0 - frac(r0 / 2.0);
				k.mat(there < 0.35 ? CommonTiles.RUST : row < 8 ? HarbourTiles.HULL_LOW : HarbourTiles.HULL_PLATE, colour);
				torn(k, q[0], q[1], q[2], q[3], tu, tv - 0.25, tu + 0.25, tv, cut, side > 0);
				k.mat(CommonTiles.RUST, 0xFFA08672);
				torn(k, q[4], q[5], q[6], q[7], tu, tv - 0.25, tu + 0.25, tv, cut, side < 0);
			}
		}
	}

	/** A point of a plate that hangs there; at its torn edges it is bent. */
	private static Vector3f hang(Part p, double u, double row, int side, double out, Vec3 foot) {
		double[] q = Ship.skin(u, row, side, 0.0);
		double near = Math.clamp(0.9 - Ship.plate(u, q[0], q[1]), 0.0, 1.0);
		return mark(p, u, row, side, out + near * 0.16 * Math.sin(u * 3.1 + row * 1.7), foot);
	}

	private static Vector3f mark(Part p, double u, double row, int side, double out, Vec3 foot) {
		double[] q = Ship.skin(u, row, side, out);
		return local(p.at(u, q[0], q[1]), foot);
	}
}
