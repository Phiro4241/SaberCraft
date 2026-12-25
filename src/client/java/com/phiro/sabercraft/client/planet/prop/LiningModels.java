package com.phiro.sabercraft.client.planet.prop;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.OutpostsTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.area.flats.Decks;
import com.phiro.sabercraft.planet.area.flats.Decks.Gap;
import com.phiro.sabercraft.planet.area.flats.Decks.Panel;
import com.phiro.sabercraft.planet.area.flats.Decks.Style;
import com.phiro.sabercraft.planet.area.flats.Ship;
import com.phiro.sabercraft.planet.area.flats.Ship.Part;

/** Phase 34: the rooms of the great wreck: floors, ceilings, bulkheads, the hull's lining, all as crooked as the ship ({@link Decks} says where). */
final class LiningModels {
	private static final int CREAM = 0xFFEDE4CF;
	private static final int GREEN = 0xFF5F978E;
	private static final int STEEL = 0xFF9DA39A;
	private static final int BARE = 0xFFC6BCAE;

	private LiningModels() {
	}

	static void init() {
		PropModels.add("wreck_panel", Kit.of(k -> {
			Panel p = Decks.PANELS.get(Math.floorMod(k.v, Decks.PANELS.size()));
			Vec3 foot = Decks.foot(p);

			switch (p.kind()) {
				case SIDE -> side(k, p, foot);
				case FLOOR -> floor(k, p, foot);
				case SALT -> salt(k, p, foot);
				default -> wall(k, p, foot);
			}
		}));
	}

	private static Vector3f at(Part p, double u, double s, double v, Vec3 foot) {
		Vec3 at = p.at(u, s, v);
		return Kit.p(at.x - foot.x, at.y - foot.y, at.z - foot.z);
	}

	private static double frac(double v) {
		return v - Math.floor(v);
	}

	/** Four corners round, the first one top left; {@code turned}: seen from the other side. */
	private static void quad(Kit k, Vector3f a, Vector3f b, Vector3f c, Vector3f d, double u0, double v0, double u1, double v1, boolean turned) {
		if (turned) {
			k.quad(d, c, b, a, u1, v0, u0, v1);
		} else {
			k.quad(a, b, c, d, u0, v0, u1, v1);
		}
	}

	/** The paint of a wall at a height over its floor. */
	private static void paint(Kit k, Style style, double up, double u, int row) {
		float chance = Decks.chance((int) Math.floor(u / 2.0), row / 2, 5);
		double tone = 0.92 + chance * 0.10;

		switch (style) {
			case CABIN -> k.mat(OutpostsTiles.LINER_PANEL, Kit.shade(up > -0.2 && up < 0.95 ? GREEN : CREAM, tone));
			case BRIDGE -> k.mat(OutpostsTiles.LINER_PANEL, Kit.shade(up > -0.2 && up < 0.95 ? 0xFF6D8580 : 0xFFB9C0B2, tone));
			default -> {
				double rust = 0.5 + 0.5 * Math.sin(u * 0.7 + row * 0.5) * Math.sin(u * 0.31 - row * 0.45 + 2.0);
				k.mat(OutpostsTiles.LINER_PANEL, Kit.shade(Kit.mix(0xFF8C9590, 0xFFA8745A, Math.clamp(rust * 1.6 - 0.7, 0.0, 0.85)), 0.90 + chance * 0.12));
			}
		}
	}

	// --- The hull's lining ---------------------------------------------------------------------------

	private static double in(Panel p) {
		return Ship.in((p.u0() + p.u1()) / 2.0);
	}

	private static Vector3f lining(Panel p, double u, double row, double out, Vec3 foot) {
		double[] q = Ship.lining(u, row, p.side(), in(p));

		if (out > 0.0) {
			double[] o = Ship.skin(u, row, p.side(), -0.12);
			q = new double[] {q[0] + (o[0] - q[0]) * out, q[1] + (o[1] - q[1]) * out};
		}

		return at(p.part(), u, q[0], q[1], foot);
	}

	/** A panel's cells along the ship: cut at whole blocks, so that patterns run on from one to the next. */
	private static List<Double> cuts(Panel p) {
		List<Double> us = new ArrayList<>();
		us.add(p.u0());

		for (double u = Math.floor(p.u0()) + 1.0; u < p.u1() - 0.01; u++) {
			if (u - p.u0() > 0.02) {
				us.add(u);
			}
		}

		us.add(p.u1());
		return us;
	}

	private static void side(Kit k, Panel p, Vec3 foot) {
		boolean south = p.side() > 0;
		List<Double> us = cuts(p);

		for (int i = 0; i + 1 < us.size(); i++) {
			double u0 = us.get(i);
			double u1 = us.get(i + 1);
			double um = (u0 + u1) / 2.0;

			for (int row = (int) p.v0(); row < p.v1(); row++) {
				boolean open = Decks.open(p.part(), um, row + 0.5, p.side());
				double[] m = Ship.lining(um, row + 0.5, 1, in(p));
				double up = m[1] < Ship.UPPER - 0.5 ? m[1] - Ship.MAIN : m[1] - Ship.UPPER;
				double tu = frac(u0 / 2.0);
				double tv = row % 2 == 0 ? 0.5 : 0.0;

				if (!open) {
					paint(k, p.style(), up, um, row);
					quad(k, lining(p, u0, row + 1, 0, foot), lining(p, u0, row, 0, foot), lining(p, u1, row, 0, foot), lining(p, u1, row + 1, 0, foot), tu, tv, tu + (u1 - u0) / 2.0,
							tv + 0.5, south);
					continue;
				}

				boolean window = Ship.window(p.part(), (int) Math.floor(um), row);
				boolean canopy = Ship.canopy(p.part(), (int) Math.floor(um), row);
				reveal(k, p, foot, u0, u1, row, window || canopy);

				if (window || canopy) {
					glass(k, p, foot, u0, u1, row, canopy);
				}
			}

			// A rib in every fourth place.
			if (Math.floorMod((int) Math.floor(u0), 4) == 2 || p.style() == Style.BARE && Math.floorMod((int) Math.floor(u0), 2) == 0) {
				rib(k, p, foot, u0 + 0.36, u0 + 0.64);
			}
		}
	}

	/** Between lining and skin, where the lining ends beside an opening. */
	private static void reveal(Kit k, Panel p, Vec3 foot, double u0, double u1, int row, boolean neat) {
		double um = (u0 + u1) / 2.0;
		k.mat(neat ? CommonTiles.PAINT : CommonTiles.RUST, neat ? 0xFFD8D0BC : 0xFFB09A88);
		k.b.twoSided(true);

		if (!Decks.open(p.part(), um, row + 1.5, p.side())) {
			k.quad(lining(p, u0, row + 1, 0, foot), lining(p, u0, row + 1, 1, foot), lining(p, u1, row + 1, 1, foot), lining(p, u1, row + 1, 0, foot), 0, 0, 1, 1);
		}

		if (!Decks.open(p.part(), um, row - 0.5, p.side())) {
			k.quad(lining(p, u0, row, 0, foot), lining(p, u0, row, 1, foot), lining(p, u1, row, 1, foot), lining(p, u1, row, 0, foot), 0, 0, 1, 1);
		}

		if (!Decks.open(p.part(), u0 - 0.5, row + 0.5, p.side())) {
			k.quad(lining(p, u0, row + 1, 0, foot), lining(p, u0, row, 0, foot), lining(p, u0, row, 1, foot), lining(p, u0, row + 1, 1, foot), 0, 0, 1, 1);
		}

		if (!Decks.open(p.part(), u1 + 0.5, row + 0.5, p.side())) {
			k.quad(lining(p, u1, row + 1, 0, foot), lining(p, u1, row, 0, foot), lining(p, u1, row, 1, foot), lining(p, u1, row + 1, 1, foot), 0, 0, 1, 1);
		}

		k.b.twoSided(false);
	}

	private static void glass(Kit k, Panel p, Vec3 foot, double u0, double u1, int row, boolean canopy) {
		Vector3f a = lining(p, u0, row + 1, 1, foot);
		Vector3f b = lining(p, u0, row, 1, foot);
		Vector3f c = lining(p, u1, row, 1, foot);
		Vector3f d = lining(p, u1, row + 1, 1, foot);
		float chance = Decks.chance((int) Math.floor(u0), row, p.side());

		// The frame.
		k.mat(CommonTiles.STEEL, canopy ? 0xFFB8B4A8 : 0xFFCFC8B6);
		beam(k, a, b, 0.14);
		beam(k, b, c, 0.14);

		if (!canopy) {
			beam(k, c, d, 0.14);
			beam(k, d, a, 0.14);
		}

		if (canopy && chance < 0.34) {
			return;
		}

		k.glass(OutpostsTiles.WINDOW_SALT, 0xFFFFFF, 235).both(true);
		k.quad(a, b, c, d, 0, 0, 1, 1);
		k.lit();
	}

	private static void beam(Kit k, Vector3f a, Vector3f b, double w) {
		k.beam(a.x, a.y, a.z, b.x, b.y, b.z, w, w);
	}

	private static void rib(Kit k, Panel p, Vec3 foot, double u0, double u1) {
		boolean south = p.side() > 0;
		double um = (u0 + u1) / 2.0;
		k.mat(p.style() == Style.BARE ? CommonTiles.RUST : CommonTiles.PAINT, p.style() == Style.BARE ? 0xFFD0BCA8 : p.style() == Style.CABIN ? 0xFFD9CFB8 : 0xFF93A098);

		for (int row = (int) p.v0(); row < p.v1(); row++) {
			if (Decks.open(p.part(), um, row + 0.5, p.side())) {
				continue;
			}

			Vector3f[] q = new Vector3f[8];

			for (int e = 0; e < 2; e++) {
				double[] o = Ship.lining(um, row + e, p.side(), in(p));
				double[] n = Ship.skin(um, row + e, 1, -in(p) - 0.16);
				double s = Math.max(0.0, n[0]) * p.side();
				q[e * 4] = at(p.part(), u0, o[0], o[1], foot);
				q[e * 4 + 1] = at(p.part(), u0, s, n[1], foot);
				q[e * 4 + 2] = at(p.part(), u1, s, n[1], foot);
				q[e * 4 + 3] = at(p.part(), u1, o[0], o[1], foot);
			}

			quad(k, q[5], q[1], q[2], q[6], 0, 0, 0.3, 1, south);
			quad(k, q[4], q[0], q[1], q[5], 0.3, 0, 0.46, 1, south);
			quad(k, q[6], q[2], q[3], q[7], 0.46, 0, 0.62, 1, south);
		}
	}

	// --- Floors and ceilings -------------------------------------------------------------------------

	private static void floor(Kit k, Panel p, Vec3 foot) {
		Part part = p.part();
		double v = p.v0();
		List<Double> us = cuts(p);

		for (int i = 0; i + 1 < us.size(); i++) {
			double u0 = us.get(i);
			double u1 = us.get(i + 1);
			double h0 = Ship.half(u0, v, in(p) - 0.35);
			double h1 = Ship.half(u1, v, in(p) - 0.35);

			for (int s = -7; s < 7; s++) {
				boolean near = false;

				for (int e = 0; e < 4; e++) {
					near |= !Decks.floor(p, e % 2 == 0 ? u0 + 0.01 : u1 - 0.01, Math.clamp(s + e / 2, p.s0(), p.s1()));
				}

				int parts = near ? 2 : 1;

				for (int a = 0; a < parts; a++) {
					for (int b = 0; b < parts; b++) {
						double ua = u0 + (u1 - u0) * a / parts;
						double ub = u0 + (u1 - u0) * (a + 1) / parts;
						double sa = s + b / (double) parts;
						double sb = s + (b + 1.0) / parts;

						if (near && !Decks.floor(p, (ua + ub) / 2, (sa + sb) / 2)) {
							continue;
						}

						double ha = h0 + (h1 - h0) * a / parts;
						double hb = h0 + (h1 - h0) * (a + 1) / parts;
						cell(k, p, foot, ua, ub, sa, sb, ha, hb, v, near);
					}
				}
			}

			// Joists under the plates.
			if (v == Ship.UPPER && h0 > 1.0 && Decks.floor(p, u0 + 0.4, 0.0) && Decks.floor(p, u0 + 0.4, -3.0)) {
				double h = Math.min(h0, h1);
				Vector3f a = at(part, u0 + 0.4, -h, v - 0.40, foot);
				Vector3f b = at(part, u0 + 0.4, h, v - 0.40, foot);
				k.mat(CommonTiles.PAINT, 0xFFCFC6B0).beam(a.x, a.y, a.z, b.x, b.y, b.z, 0.20, 0.16);
			}
		}
	}

	private static void cell(Kit k, Panel p, Vec3 foot, double ua, double ub, double sa, double sb, double ha, double hb, double v, boolean near) {
		double[] s = {Math.clamp(sa, -ha, ha), Math.clamp(sb, -ha, ha), Math.clamp(sb, -hb, hb), Math.clamp(sa, -hb, hb)};

		if (s[1] - s[0] < 0.01 && s[2] - s[3] < 0.01) {
			return;
		}

		Part part = p.part();
		float chance = Decks.chance((int) Math.floor(ua), (int) Math.floor(sa), 9);
		double drop = near && chance < 0.4 ? 0.06 : 0.0;
		// Seen from above: a: far left ... along the ship runs to the right.
		Vector3f a = at(part, ua, s[0], v - drop, foot);
		Vector3f b = at(part, ua, s[1], v, foot);
		Vector3f c = at(part, ub, s[2], v - drop, foot);
		Vector3f d = at(part, ub, s[3], v, foot);
		double tu = frac(ua / 2.0);
		double tv = frac(sa / 2.0);
		double w = Math.min(1.0 - tu, (ub - ua) / 2.0);
		double h = (sb - sa) / 2.0;

		switch (p.style()) {
			case TILES -> k.mat(OutpostsTiles.LINER_TILES, Kit.shade(0xFFFFFFFF, 0.90 + chance * 0.10));
			case GRATE -> k.mat(CommonTiles.GRATE, 0xFFE0D8CC);
			default -> k.mat(HarbourTiles.CHEQUER, Kit.shade(0xFFD8D4C8, 0.90 + chance * 0.10));
		}

		if (p.style() == Style.GRATE) {
			k.b.twoSided(true);
			quad(k, a, b, c, d, tu, tv, tu + w, tv + h, false);
			k.b.twoSided(false);
			return;
		}

		quad(k, a, b, c, d, tu, tv, tu + w, tv + h, false);
		double under = 0.34;
		k.mat(p.style() == Style.TILES ? CommonTiles.STEEL : OutpostsTiles.LINER_PANEL, Kit.shade(p.style() == Style.TILES ? 0xFFB0A898 : 0xFFE4DAC4, 0.9 + chance * 0.1));
		Vector3f aa = at(part, ua, s[0], v - under, foot);
		Vector3f bb = at(part, ua, s[1], v - under, foot);
		Vector3f cc = at(part, ub, s[2], v - under, foot);
		Vector3f dd = at(part, ub, s[3], v - under, foot);
		quad(k, aa, bb, cc, dd, tu, tv, tu + w, tv + h, true);

		if (near) {
			// The broken edge.
			k.mat(CommonTiles.RUST, 0xFFB8A090);
			k.b.twoSided(true);
			k.quad(a, aa, bb, b, 0, 0, 0.5, 0.2);
			k.quad(b, bb, cc, c, 0, 0, 0.5, 0.2);
			k.quad(c, cc, dd, d, 0, 0, 0.5, 0.2);
			k.quad(d, dd, aa, a, 0, 0, 0.5, 0.2);
			k.b.twoSided(false);
		}
	}

	/** Salt on a floor: a soft sheet, level where it lies deep. */
	private static void salt(Kit k, Panel p, Vec3 foot) {
		double step = 0.5;
		k.mat(CommonTiles.GRAIN, 0xFFFBF7F0);

		for (double u = p.u0(); u < p.u1() - 0.01; u += step) {
			for (double s = -7.0; s < 7.0; s += step) {
				double[] h = {Decks.salt(p.part(), p.v0(), u, s), Decks.salt(p.part(), p.v0(), u, s + step), Decks.salt(p.part(), p.v0(), u + step, s + step), Decks.salt(p.part(), p.v0(), u + step, s)};

				if (h[0] + h[1] + h[2] + h[3] < 0.02 || !Decks.floor(p.part(), p.v0(), u + step / 2, s + step / 2) || Ship.depth(u + step / 2, s + step / 2, p.v0() + 0.3) < Ship.IN - 0.7) {
					continue;
				}

				for (int i = 0; i < 4; i++) {
					h[i] = h[i] <= 0.0 ? -0.02 : h[i];
				}

				double tu = frac(u / 2.0);
				double tv = frac(s / 2.0);
				quad(k, at(p.part(), u, s, p.v0() + h[0], foot), at(p.part(), u, s + step, p.v0() + h[1], foot), at(p.part(), u + step, s + step, p.v0() + h[2], foot),
						at(p.part(), u + step, s, p.v0() + h[3], foot), tu, tv, tu + step / 2, tv + step / 2, false);
			}
		}
	}

	// --- Bulkheads -------------------------------------------------------------------------------------

	/** How deep in the hull a bulkhead's edge ends: behind the lining on both its sides. */
	private static double edge(Panel p) {
		return p.u0() <= Ship.BRIDGE ? 0.5 : Ship.IN - 0.3;
	}

	private static void wall(Kit k, Panel p, Vec3 foot) {
		TreeSet<Double> vs = new TreeSet<>();
		TreeSet<Double> as = new TreeSet<>();
		vs.add(p.v0());
		vs.add(p.v1());
		boolean cabin = p.v0() == Ship.MAIN || p.v0() == Ship.UPPER;

		if (cabin) {
			vs.add(p.v0() + 0.95);
		}

		for (double v = p.v0() + 0.5; v < p.v1() - 0.2; v += 0.5) {
			vs.add(v);
		}

		double from = p.across() ? -7.0 : p.u0();
		double to = p.across() ? 7.0 : p.u1();

		for (double a = from; a < to - 0.01; a++) {
			as.add(a);
		}

		as.add(to);

		for (Gap gap : p.gaps()) {
			as.add(Math.max(from, gap.from()));
			as.add(Math.min(to, gap.to()));
			vs.add(p.v0() + gap.top());

			if (gap.sill() > 0.0) {
				vs.add(p.v0() + gap.sill());
			}
		}

		Double[] v = vs.toArray(new Double[0]);
		Double[] a = as.toArray(new Double[0]);

		for (int j = 0; j + 1 < v.length; j++) {
			double v0 = v[j];
			double v1 = v[j + 1];

			if (v1 - v0 < 0.02) {
				continue;
			}

			double h0 = p.across() ? Ship.half(p.u0(), v0, edge(p)) : 99.0;
			double h1 = p.across() ? Ship.half(p.u0(), v1, edge(p)) : 99.0;

			for (int i = 0; i + 1 < a.length; i++) {
				double a0 = a[i];
				double a1 = a[i + 1];

				if (a1 - a0 < 0.02 || Decks.passage(p, (a0 + a1) / 2, (v0 + v1) / 2)) {
					continue;
				}

				double b0 = Math.clamp(a0, -h0, h0);
				double b1 = Math.clamp(a1, -h0, h0);
				double t0 = Math.clamp(a0, -h1, h1);
				double t1 = Math.clamp(a1, -h1, h1);

				if (b1 - b0 < 0.01 && t1 - t0 < 0.01) {
					continue;
				}

				double up = cabin ? (v0 + v1) / 2 - p.v0() : 2.0;
				double tu = frac(a0 / 2.0);
				double w = Math.min(1.0 - tu, (a1 - a0) / 2.0);
				double tv = 1.0 - frac((v0 - p.v0()) / 2.0);
				double h = Math.min(tv, (v1 - v0) / 2.0);

				for (int face = 0; face < 2; face++) {
					double off = face == 0 ? -0.12 : 0.12;
					paint(k, p.style(), up, a0 + 40.0, (int) Math.floor(v0 + 20.0));
					quad(k, wall(p, t0, v1, off, foot), wall(p, b0, v0, off, foot), wall(p, b1, v0, off, foot), wall(p, t1, v1, off, foot), tu, tv - h, tu + w, tv, face == 1);
				}
			}
		}

		for (Gap gap : p.gaps()) {
			frame(k, p, foot, gap);
		}
	}

	private static Vector3f wall(Panel p, double along, double v, double off, Vec3 foot) {
		return p.across() ? at(p.part(), p.u0() + off, along, v, foot) : at(p.part(), along, p.s0() - off, v, foot);
	}

	/** A door's frame: a collar round the opening. */
	private static void frame(Kit k, Panel p, Vec3 foot, Gap gap) {
		double h = p.across() ? Ship.half(p.u0(), p.v0() + gap.top(), Ship.IN) : 99.0;
		double a0 = Math.max(gap.from(), -h - 0.2);
		double a1 = Math.min(gap.to(), h + 0.2);
		double v0 = p.v0() + gap.sill();
		double v1 = p.v0() + gap.top();
		k.mat(CommonTiles.PAINT, p.style() == Style.BARE ? 0xFFC8A24E : 0xFF7FA79C);

		for (int face = -1; face <= 1; face += 2) {
			double off = face * 0.15;

			if (gap.from() > -8.0) {
				beam(k, wall(p, a0, v0, off, foot), wall(p, a0, v1, off, foot), 0.17);
			}

			if (gap.to() < 8.0) {
				beam(k, wall(p, a1, v0, off, foot), wall(p, a1, v1, off, foot), 0.17);
			}

			beam(k, wall(p, a0 - 0.08, v1, off, foot), wall(p, a1 + 0.08, v1, off, foot), 0.17);
		}

		// Its jambs.
		k.mat(CommonTiles.PAINT, 0xFFBFB6A2);
		k.b.twoSided(true);
		k.quad(wall(p, a0, v1, -0.13, foot), wall(p, a0, v0, -0.13, foot), wall(p, a0, v0, 0.13, foot), wall(p, a0, v1, 0.13, foot), 0, 0, 0.2, 1);
		k.quad(wall(p, a1, v1, -0.13, foot), wall(p, a1, v0, -0.13, foot), wall(p, a1, v0, 0.13, foot), wall(p, a1, v1, 0.13, foot), 0, 0, 0.2, 1);
		k.quad(wall(p, a0, v1, -0.13, foot), wall(p, a1, v1, -0.13, foot), wall(p, a1, v1, 0.13, foot), wall(p, a0, v1, 0.13, foot), 0, 0, 1, 0.2);
		k.b.twoSided(false);
	}
}
