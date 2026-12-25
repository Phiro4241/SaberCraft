package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Noise;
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

	private static Vector3f point(Part p, double u, double row, int side, double out, Vec3 foot) {
		double[] q = Ship.skin(u, row, side, 0.0);
		double gap = Ship.gap(p, u, q[0], q[1]);
		double[] b = Ship.skin(u, row, side, out + (gap > -1.6 && gap < 0.9 ? Ship.bend(u, q[0], q[1], Math.min(gap, 0)) * 0.6 : 0.0));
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

	/** A piece of the skin (variant = piece x 4 + part): plates a block long, windows and holes left open, its torn edges bent. */
	private static void skin(Kit k) {
		Part p = Ship.part(k.v & 3);
		int piece = k.v >> 2;
		int band = piece % 6 / 2;
		int side = piece % 2 == 0 ? -1 : 1;
		int from = Ship.pieceFrom(p, piece);
		Vec3 foot = Ship.pieceFoot(p, piece);

		if (foot == null) {
			return;
		}

		for (int i = from; i < from + Ship.PIECE; i++) {
			for (int row = Ship.ROW_CUTS[band]; row < Ship.ROW_CUTS[band + 1]; row++) {
				if (Ship.window(p, i, row) || Ship.canopy(p, i, row)) {
					continue;
				}

				double[] m = Ship.skin(i + 0.5, row + 0.5, side, 0.0);
				double near = Ship.gap(p, i + 0.5, m[0], m[1]);
				int parts = near > -1.4 ? 2 : 1;

				for (int a = 0; a < parts; a++) {
					for (int b = 0; b < parts; b++) {
						double u0 = i + a / (double) parts;
						double u1 = i + (a + 1.0) / parts;
						double r0 = row + b / (double) parts;
						double r1 = row + (b + 1.0) / parts;

						if (u0 < p.u0 || u1 > p.u1 + 0.01) {
							continue;
						}

						double[] mm = Ship.skin((u0 + u1) / 2, (r0 + r1) / 2, side, 0.0);
						double gap = Ship.gap(p, (u0 + u1) / 2, mm[0], mm[1]);

						if (gap > 0.0) {
							continue;
						}

						plate(k, p, u0, u1, r0, r1, side, foot, mm[1], gap);
					}
				}
			}
		}
	}

	private static void plate(Kit k, Part p, double u0, double u1, double r0, double r1, int side, Vec3 foot, double v, double gap) {
		float chance = Noise.hash((int) Math.floor(u0 / 2.0), (int) Math.floor(r0 / 2.0), side, 340 + p.index);
		boolean rust = gap > -0.9;
		int colour = paint(p, u0, r0, v, gap, chance);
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
		quad(k, a, b, c, d, tu, tv - lv, tu + lu, tv, side > 0);

		if (gap > -3.5) {
			// One sees its back, too.
			k.mat(CommonTiles.RUST, 0xFFA89080);
			Vector3f aa = point(p, u0, r1, side, -0.08, foot);
			Vector3f bb = point(p, u0, r0, side, -0.08, foot);
			Vector3f cc = point(p, u1, r0, side, -0.08, foot);
			Vector3f dd = point(p, u1, r1, side, -0.08, foot);
			quad(k, aa, bb, cc, dd, tu, tv - lv, tu + lu, tv, side < 0);
		}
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

	private static final double DEEP = 0.95;
	private static final double HALF = 0.26;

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

			if (gone0 && gone1 || chance < 0.14 && row != Ship.ROWS) {
				continue;
			}

			double[] o = Ship.skin(u0, row, side, -0.3);
			double a = gone0 ? u0 + 1.7 : u0;
			double b = gone1 ? u1 - 2.0 : chance < 0.3 ? u1 - 1.4 : u1;
			double sag = chance < 0.3 ? -0.5 : 0.0;
			Vector3f from = local(p.at(a, o[0], o[1] + (gone0 ? -0.6 : 0)), foot);
			Vector3f to = local(p.at(b, o[0], o[1] + sag), foot);
			double thick = row == Ship.ROWS ? 0.42 : 0.2;
			k.mat(CommonTiles.RUST, 0xFFD0BCA8).beam(from.x, from.y, from.z, to.x, to.y, to.z, thick, thick * 1.2);
		}

		int n = 5;

		for (int i = 0; i < n; i++) {
			double a = u0 + (u1 - u0) * i / n;
			double b = u0 + (u1 - u0) * (i + 1) / n;

			for (int row = Ship.ROW_CUTS[band]; row < Ship.ROW_CUTS[band + 1]; row++) {
				double[] m = Ship.skin((a + b) / 2, row + 0.5, side, 0.0);
				double there = Ship.plate((a + b) / 2, m[0], m[1]);

				if (there <= 0.0) {
					continue;
				}

				double curl = there < 0.8 ? 0.25 * Math.sin(a * 3.1 + row * 1.7) : 0.0;
				Vector3f aa = mark(p, a, row + 1, side, curl, foot);
				Vector3f bb = mark(p, a, row, side, 0.0, foot);
				Vector3f cc = mark(p, b, row, side, curl * 0.6, foot);
				Vector3f dd = mark(p, b, row + 1, side, -curl, foot);
				float chance = Noise.hash((int) Math.floor(a / 2), row / 2, side, 343);

				if (aa.y + foot.y < 51.0) {
					continue;
				}

				int colour = there < 0.7 ? 0xFFB08A6C : row < 8 ? KEEL : row >= 10 && row < 12 ? BAND : Kit.shade(CREAM, 0.88 + chance * 0.12);
				k.mat(there < 0.7 ? CommonTiles.RUST : row < 8 ? HarbourTiles.HULL_LOW : HarbourTiles.HULL_PLATE, colour);
				double tu = frac(a / 2.0);
				double tv = 1.0 - frac(row / 2.0);
				double w = Math.min(0.44, 1 - tu);
				quad(k, aa, bb, cc, dd, tu, tv - 0.5, tu + w, tv, side > 0);
				k.mat(CommonTiles.RUST, 0xFFA08672);
				quad(k, mark(p, a, row + 1, side, curl - 0.07, foot), mark(p, a, row, side, -0.07, foot), mark(p, b, row, side, curl * 0.6 - 0.07, foot),
						mark(p, b, row + 1, side, -curl - 0.07, foot), tu, tv - 0.5, tu + w, tv, side < 0);
			}
		}
	}

	private static Vector3f mark(Part p, double u, double row, int side, double out, Vec3 foot) {
		double[] q = Ship.skin(u, row, side, out);
		return local(p.at(u, q[0], q[1]), foot);
	}
}
