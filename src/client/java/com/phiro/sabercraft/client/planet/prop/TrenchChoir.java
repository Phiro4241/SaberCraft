package com.phiro.sabercraft.client.planet.prop;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.DeepTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.prop.TrenchProps;

/**
 * Phase 34: what the old people of the deep left: the singing pillars (in pieces on top of each other), the inlay of the
 * Choir's floor (in squares side by side), figures, reliefs, bowls of cold fire; and the mist and the falling light of the place.
 */
final class TrenchChoir {
	static final int GOLD = 0xFFFFDC9A;
	static final int TEAL = 0xFF8CF0E0;
	/** Lobes of a pillar: as so much down there, seven. */
	private static final int LOBES = 7;

	private TrenchChoir() {
	}

	static void init() {
		PropModels.add("singer", Kit.of(k -> singer(k, false)));
		PropModels.add("singer_lit", Kit.of(k -> singer(k, true)));
		PropModels.add("singer_broken", Kit.of(TrenchChoir::broken));
		PropModels.add("singer_fallen", Kit.of(TrenchChoir::fallen));
		PropModels.add("choir_inlay", Kit.of(k -> inlay(k, false)));
		PropModels.add("choir_inlay_lit", Kit.of(k -> inlay(k, true)));
		PropModels.add("choir_socket", Kit.of(TrenchChoir::socket));
		PropModels.add("mist", Kit.of(TrenchChoir::mist));
		PropModels.add("light_shaft", Kit.of(k -> shaft(k, 0xFFC4DCE6, 32)));
		PropModels.add("light_shaft_gold", Kit.of(k -> shaft(k, 0xFFFFE2A6, 58)));
		PropModels.add("motes", Kit.of(k -> motes(k, 0xFFB8F0E4)));
		PropModels.add("motes_gold", Kit.of(k -> motes(k, 0xFFFFE2A8)));
		PropModels.add("relief", Kit.of(TrenchChoir::relief));
		PropModels.add("statue", Kit.of(TrenchChoir::statue));
		PropModels.add("statue_fallen", Kit.of(k -> {
			k.at(0, 0.62, -2.1, 0, 90, 8);
			figure(k.other(k.v * 3 + 1), false);
			k.end();
			k.mat(DeepTiles.CHOIR_WORN).at(0.9, 0.24 + k.low(0.9, 1.9, 0.2), 1.9, 40, 20, 70).ball(0, 0, 0, 0.3, 0.36, 0.32, 8, 5, -90, 90).end();
			k.rock(-0.9, k.low(-0.9, 0.8, 0.2), 0.8, 0.3, 0.22, 0.26, k.v, true).rock(0.8, k.low(0.8, -1.2, 0.2), -1.2, 0.22, 0.18, 0.24, k.v + 1, true).rock(-0.7, k.low(-0.7, -1.6, 0.2), -1.6, 0.18, 0.14, 0.2, k.v + 2, true);
		}));
		PropModels.add("bowl_flame", Kit.of(k -> bowl(k, true)));
		PropModels.add("bowl_dead", Kit.of(k -> bowl(k, false)));
	}

	// --- Singing pillars ---------------------------------------------------------------------------------

	/** The form of one pillar: radius, twist and crown as functions of the height. */
	private static final class Form {
		final int number;
		final boolean great;
		final double height;
		final double base;
		/** How a pillar ends: 0 a bud, 1 a fork, 2 a cup, 3 an eye. */
		final int crown;
		/** Where the crown begins. */
		final double neck;
		final double twist;
		final double[] collars;

		Form(int number) {
			this.number = number;
			this.great = number >= TrenchProps.SINGERS;
			this.height = TrenchProps.singerHeight(number);
			this.base = TrenchProps.singerRadius(number);
			this.crown = this.great ? 3 : new int[] {0, 2, 1, 0, 3, 2, 0, 1, 2, 3}[Math.floorMod(number * 7 + 3, 10)];
			this.neck = this.height - (this.great ? 5.2 : this.crown == 0 ? 2.4 : 3.0 + 1.0 * this.r(1));
			this.twist = (this.great ? 3.0 : 4.0 + 9.0 * this.r(2)) * (this.r(3) < 0.5 ? -1 : 1);
			double a = 1.6 + 2.2 * this.r(4);
			double b = this.height * (0.42 + 0.2 * this.r(5));
			this.collars = this.great ? new double[] {2.4, this.neck - 0.9, this.neck - 0.4} : new double[] {a, b, b + 0.45, this.neck - 0.2};
		}

		double r(int i) {
			return Noise.hash(this.number, i, 7, 812);
		}

		double radius(double y) {
			double t = y / this.height;
			double r = this.base * (1.0 - (this.great ? 0.30 : 0.44) * Math.pow(t, 0.7)) + this.base * 0.7 * Math.exp(-y / 0.4);

			for (double c : this.collars) {
				r += this.base * 0.16 * Math.exp(-Math.pow((y - c) / 0.12, 2.0));
			}

			if (y > this.neck) {
				double q = (y - this.neck) / (this.height - this.neck);

				if (this.crown == 0) {
					r *= (1.0 + 1.1 * Math.sin(Math.min(1.0, q * 1.25) * Math.PI * 0.55)) * Math.sqrt(Math.max(0.0, 1.0 - q * q));
				} else if (this.crown == 2) {
					r *= 1.0 + 1.9 * q * q;
				}
			}

			return r;
		}

		double lobe(double y) {
			double q = Math.max(0.0, (y - this.neck) / (this.height - this.neck));
			return this.crown == 2 ? 0.16 + 0.22 * q : 0.16;
		}
	}

	private static void singer(Kit k, boolean lit) {
		int number = k.v & 63;
		int part = k.v >> 6;
		Form f = new Form(number);
		double start = part * TrenchProps.SINGER_PART;
		double to = Math.min(f.height, start + TrenchProps.SINGER_PART);
		// (Every prop is darker at its foot; the upper pieces stand half a block lower than they begin, so that they are not.)
		double from = part == 0 ? 0 : start - TrenchProps.SINGER_SINK;
		// (The crowns that are no round body are drawn on their own.)
		double end = f.crown == 1 || f.crown == 3 ? Math.min(to, f.neck) : to;

		if (start < end) {
			List<Double> ys = new ArrayList<>();
			double step = f.great ? 0.875 : 1.0;

			for (double y = start; y < end - 0.3; y += step) {
				ys.add(y);
			}

			for (double c : f.collars) {
				for (double y : new double[] {c - 0.16, c, c + 0.16}) {
					if (y > start + 0.05 && y < end - 0.05) {
						ys.add(y);
					}
				}
			}

			if (part == 0) {
				ys.add(0.25);
				ys.add(0.6);
			}

			if (end > f.neck && f.crown == 0) {
				for (double q : new double[] {0.35, 0.6, 0.8, 0.93}) {
					double y = f.neck + (f.height - f.neck) * q;

					if (y > start && y < end) {
						ys.add(y);
					}
				}
			}

			ys.add(end);
			double[] rows = ys.stream().mapToDouble(Double::doubleValue).sorted().distinct().toArray();
			body(k, f, rows, from, lit);
		}

		if (to > f.neck && (f.crown == 1 || f.crown == 3)) {
			// (Drawn once, by the piece its middle lies in.)
			double middle = (f.neck + f.height) / 2;

			if (middle >= start && middle < start + TrenchProps.SINGER_PART) {
				crown(k, f, f.neck - from, lit);
			}
		}

		if (f.great && part == 0) {
			// Which of the five it is: so many round marks, towards the middle of the ring.
			int n = number - TrenchProps.SINGERS + 1;

			for (int i = 0; i < n; i++) {
				double y = 3.3 + i * 0.52;
				double z = f.radius(y) * 1.10 + 0.05;

				if (lit) {
					k.holo(DeepTiles.HALO_SPOT, GOLD, 200).quad(Kit.p(-0.42, y + 0.42, z + 0.05), Kit.p(-0.42, y - 0.42, z + 0.05), Kit.p(0.42, y - 0.42, z + 0.05), Kit.p(0.42, y + 0.42, z + 0.05), 0, 0,
							1, 1);
					k.mat(DeepTiles.GOLD_LIGHT, 0xFFFFF2CE).bright();
				} else {
					k.mat(DeepTiles.GOLD, 0xFFE8D8B8);
				}

				k.at(0, y, z - 0.12, 0, 90, 0).lathe(10, 0.14, -0.4, 0.16, 0, 0.16, 0.10, 0.13, 0.14, 0, 0.13).end().lit();
			}
		}
	}

	private static Vector3f on(Form f, double y, double from, double turn, double out) {
		double a = Math.toRadians(turn + f.twist * y);
		return Kit.p(Math.cos(a) * out, y - from, Math.sin(a) * out);
	}

	private static void body(Kit k, Form f, double[] ys, double from, boolean lit) {
		int n = LOBES * 2;

		for (int i = 0; i + 1 < ys.length; i++) {
			double y0 = ys[i];
			double y1 = ys[i + 1];
			double r0 = f.radius(y0);
			double r1 = f.radius(y1);
			double l0 = f.lobe(y0);
			double l1 = f.lobe(y1);
			boolean collar = false;

			for (double c : f.collars) {
				collar |= Math.abs((y0 + y1) / 2 - c) < 0.14;
			}

			if (!lit) {
				k.mat(collar ? DeepTiles.GOLD : i % 3 == 1 ? DeepTiles.CHOIR_WORN : DeepTiles.CHOIR, collar ? 0xFFD8C8A4 : Kit.shade(0xFFF4F0FF, 0.92 + 0.12 * f.r(i + 20)));
				double v0 = (y0 / 2.2) % 1.0;
				double v1 = Math.min(1.0, v0 + (y1 - y0) / 2.2);
				// (A cup is seen from inside as well.)
				k.both(f.crown == 2 && y1 > f.neck + 0.5);

				for (int s = 0; s < n; s++) {
					double a0 = 360.0 * s / n;
					double a1 = 360.0 * (s + 1) / n;
					double o0 = s % 2 == 0 ? 1.0 : -1.0;
					k.quad(on(f, y1, from, a1, r1 * (1 - o0 * l1)), on(f, y0, from, a1, r0 * (1 - o0 * l0)), on(f, y0, from, a0, r0 * (1 + o0 * l0)), on(f, y1, from, a0, r1 * (1 + o0 * l1)),
							(s % 4) * 0.25, 1 - v1, (s % 4) * 0.25 + 0.25, 1 - v0);
				}

				k.both(false);
			}

			// The lines in its grooves.
			for (int s = 0; s < LOBES; s++) {
				double a = 360.0 * (s * 2 + 1) / n;
				double g0 = r0 * (1 - l0) + 0.02;
				double g1 = r1 * (1 - l1) + 0.02;

				if (g0 < 0.06 || g1 < 0.06) {
					continue;
				}

				double w0 = Math.toDegrees((f.great ? 0.05 : 0.028) / g0);
				double w1 = Math.toDegrees((f.great ? 0.05 : 0.028) / g1);

				if (lit) {
					k.mat(DeepTiles.GOLD_LIGHT, s % 2 == 0 ? 0xFFFFF0CC : 0xFFE4FFF4).bright();
					k.quad(on(f, y1, from, a + w1, g1 + 0.01), on(f, y0, from, a + w0, g0 + 0.01), on(f, y0, from, a - w0, g0 + 0.01), on(f, y1, from, a - w1, g1 + 0.01), 0, 0, 0.2, 1);
					double h0 = w0 * 5.5;
					double h1 = w1 * 5.5;
					double up = f.great ? 0.09 : 0.06;
					k.lit().holo(DeepTiles.HALO_LINE, s % 2 == 0 ? GOLD : TEAL, 120);
					k.b.quad(on(f, y1, from, a + h1, g1 + up), on(f, y0, from, a + h0, g0 + up), on(f, y0, from, a - h0, g0 + up), on(f, y1, from, a - h1, g1 + up), 0, 0, 1, 0, 1, 1, 0, 1);
					k.lit();
				} else if (Noise.hash(f.number, s, (int) (y0 * 2), 813) > 0.18) {
					k.mat(DeepTiles.GOLD, 0xFFB8A888);
					k.quad(on(f, y1, from, a + w1, g1), on(f, y0, from, a + w0, g0), on(f, y0, from, a - w0, g0), on(f, y1, from, a - w1, g1), 0, 0, 0.2, Math.min(1, y1 - y0));
				}
			}
		}

		if (lit) {
			// One soft ring of light round every collar.
			for (double c : f.collars) {
				if (c < ys[0] || c >= ys[ys.length - 1] || f.great && c == f.collars[2] || !f.great && c == f.collars[2]) {
					continue;
				}

				k.holo(DeepTiles.HALO_LINE, GOLD, 105);
				double rr = f.radius(c) * 1.16 + 0.06;
				double y = c - from;
				double h = f.great ? 0.75 : 0.5;

				for (int s = 0; s < 12; s++) {
					double a0 = Math.PI * 2 * s / 12;
					double a1 = Math.PI * 2 * (s + 1) / 12;
					k.b.quad(Kit.p(Math.cos(a1) * rr, y + h, Math.sin(a1) * rr), Kit.p(Math.cos(a1) * rr, y - h, Math.sin(a1) * rr), Kit.p(Math.cos(a0) * rr, y - h, Math.sin(a0) * rr),
							Kit.p(Math.cos(a0) * rr, y + h, Math.sin(a0) * rr), 0, 0, 0, 1, 1, 1, 1, 0);
				}

				k.lit();
			}
		}
	}

	/** A fork of two tines, or an eye: two arms that meet again. */
	private static void crown(Kit k, Form f, double y0, boolean lit) {
		double h = f.height - f.neck;
		double r = f.radius(f.neck);
		int steps = f.great ? 9 : 7;
		k.at(0, 0, 0, f.great ? 0 : f.r(9) * 180);

		for (int side = -1; side <= 1; side += 2) {
			double[] line = new double[(steps + 1) * 3];
			double[] inner = new double[(steps + 1) * 3];
			double wide = f.crown == 1 ? (0.30 + 0.25 * f.r(10)) : f.great ? 1.75 : 0.62 + 0.3 * f.r(10);
			double tall = f.crown == 1 && side > 0 ? h * (0.7 + 0.25 * f.r(11)) : h;

			for (int i = 0; i <= steps; i++) {
				double t = i / (double) steps;
				double x = f.crown == 1 ? wide * Math.sin(Math.min(1.0, t * 1.7) * Math.PI / 2) + r * 0.25 : wide * Math.sin(t * Math.PI * 0.94 + 0.12) + r * 0.12;
				line[i * 3] = side * x;
				line[i * 3 + 1] = y0 + tall * t - 0.05;
				line[i * 3 + 2] = 0;
				inner[i * 3] = side * (x - (f.great ? 0.36 : 0.16));
				inner[i * 3 + 1] = line[i * 3 + 1];
			}

			if (!lit) {
				k.mat(DeepTiles.CHOIR, 0xFFF4F0FF);

				// (Thinner towards the end.)
				for (int i = 0; i < steps; i++) {
					double q0 = (f.great ? 0.52 : 0.24) * (1.0 - 0.45 * i / steps) * r / (f.great ? 0.95 : 0.36);
					double q1 = (f.great ? 0.52 : 0.24) * (1.0 - 0.45 * (i + 1) / steps) * r / (f.great ? 0.95 : 0.36);
					k.bar(line[i * 3], line[i * 3 + 1], 0, line[i * 3 + 3], line[i * 3 + 4], 0, Math.min(q0, 0.6), Math.min(q1, 0.6), f.great ? 8 : 6);
				}
			} else {
				for (int i = 0; i < steps; i++) {
					double w = f.great ? 0.45 : 0.22;
					double x0 = inner[i * 3];
					double x1 = inner[i * 3 + 3];
					double a0 = line[i * 3 + 1];
					double a1 = line[i * 3 + 4];
					k.both(true).holo(DeepTiles.HALO_LINE, GOLD, 170);
					k.b.quad(Kit.p(x1, a1, -w), Kit.p(x0, a0, -w), Kit.p(x0, a0, w), Kit.p(x1, a1, w), 1, 0, 0, 0, 0, 1, 1, 1);
					k.both(false).lit();
				}
			}
		}

		if (f.crown == 3 && !lit) {
			double s = f.great ? 0.36 : 0.16;
			k.ball(0, y0 + h - 0.05, 0, s * 1.3, s * 1.5, s * 1.3, 8, 5, -90, 90);
		}

		if (lit && f.crown == 3) {
			// What stands in the eye when it sings.
			double w = f.great ? 1.7 : 0.7;
			k.both(true).holo(DeepTiles.HALO_SPOT, GOLD, 110).onSouth(-w, y0 + h * 0.5 - h * 0.46, w, y0 + h * 0.5 + h * 0.46, 0, 0, 0, 1, 1);
			k.onEast(-w, y0 + h * 0.04, w, y0 + h * 0.96, 0, 0, 0, 1, 1).both(false).lit();
		}

		k.end();
	}

	/** The 28th: broken off over the height of a man, its upper part gone. */
	private static void broken(Kit k) {
		Form f = new Form(k.v & 63);
		double[] rows = {0, 0.25, 0.6, 1.3, 2.0, 2.4};
		body(k, f, rows, 0, false);
		k.mat(DeepTiles.CHOIR_WORN);
		double r = f.radius(2.4);
		k.at(0, 2.25, 0, 0, 14, 11).lathe(9, r * 1.02, 0, r * 0.92, 0.34, r * 0.5, 0.44, r * 0.3, 0.22, 0, 0.2).end();
		k.rock(0.95, 0, 0.5, 0.3, 0.22, 0.26, 3, true).rock(-0.8, 0, 0.8, 0.2, 0.16, 0.22, 4, true);
	}

	/** Its shaft in three drums on the ground, along x. */
	private static void fallen(Kit k) {
		k.mat(DeepTiles.CHOIR, 0xFFF4F0FF);
		drum(k, -3.4, 0.0, 2.6, 0.46, 4);
		drum(k, 0.2, 0.35, 2.9, 0.42, -7);
		drum(k, 3.5, -0.3, 2.0, 0.37, 16);
		k.mat(DeepTiles.CHOIR_WORN).rock(-1.6, 0, 0.6, 0.3, 0.2, 0.24, 7, true).rock(1.9, 0, 0.5, 0.24, 0.2, 0.28, 8, true).rock(2.0, 0, -0.6, 0.18, 0.14, 0.16, 9, true).rock(-1.7, 0, -0.5, 0.16, 0.12,
				0.14, 10, true);
	}

	private static void drum(Kit k, double x, double z, double length, double r, double yaw) {
		k.at(x, r * 0.86, z, yaw, 0, 90);
		k.lathe(14, 0, -length / 2, r * 0.8, -length / 2 + 0.04, r, -length / 2 + 0.1, r * 1.02, 0, r * 0.96, length / 2 - 0.12, r * 0.7, length / 2, 0, length / 2 - 0.05);
		k.end();
	}

	// --- The inlay ---------------------------------------------------------------------------------------

	private record Strip(double ax, double az, double bx, double bz, double wide, boolean cold) {
	}

	private static List<List<Strip>> patches;

	/** The whole ornament (middle 0, 0), sorted into the squares it is laid in. */
	private static synchronized List<Strip> strips(int patch) {
		if (patches == null) {
			List<List<Strip>> out = new ArrayList<>();

			for (int i = 0; i < 49; i++) {
				out.add(new ArrayList<>());
			}

			Ornament o = new Ornament(out);

			// Seven circles that share one point: a flower with seven leaves.
			for (int i = 0; i < 7; i++) {
				double a = Math.PI * 2 * i / 7;
				o.circle(Math.sin(a) * 2.3, Math.cos(a) * 2.3, 2.3, 26, 0.07, false);
			}

			o.circle(0, 0, 0.55, 12, 0.10, false);
			o.circle(0, 0, 5.05, 44, 0.12, false);
			o.circle(0, 0, 5.75, 48, 0.05, true);

			// Seven arms that wind outwards, each to a ring of its own.
			for (int i = 0; i < 7; i++) {
				double at = Math.PI * 2 * i / 7;
				double lastX = 0;
				double lastZ = 0;

				for (int line = 0; line < 3; line++) {
					for (int s = 0; s <= 22; s++) {
						double t = s / 22.0;
						double r = 5.75 + t * 8.1;
						double a = at + 1.05 * Math.log(r / 5.75) + (line - 1) * (0.05 + 0.035 * Math.sin(t * Math.PI)) * 5.75 / r * 1.6;
						double x = Math.sin(a) * r;
						double z = Math.cos(a) * r;

						if (s > 0) {
							o.line(lastX, lastZ, x, z, line == 1 ? 0.09 : 0.04, line != 1);
						}

						lastX = x;
						lastZ = z;
					}
				}

				double a = at + 1.05 * Math.log(15.25 / 5.75);
				double x = Math.sin(a) * 15.25;
				double z = Math.cos(a) * 15.25;
				o.circle(x, z, 1.4, 22, 0.09, false);
				// (One of the seven is this one: it is filled.)
				o.circle(x, z, i == 0 ? 0.85 : 0.35, 14, i == 0 ? 0.16 : 0.07, i != 0);

				if (i == 0) {
					o.circle(x, z, 0.35, 10, 0.16, false);
				}

				// Waves between the arms.
				for (int w = 0; w < 3; w++) {
					double r = 11.4 + w * 1.7;
					double mid = at + 1.05 * Math.log(r / 5.75) + Math.PI / 7;

					for (int s = 0; s <= 14; s++) {
						double q = (s / 14.0 - 0.5) * (0.46 - 0.05 * w);
						double rr = r + 0.34 * Math.sin(s / 14.0 * Math.PI * 4);
						double wx = Math.sin(mid + q) * rr;
						double wz = Math.cos(mid + q) * rr;

						if (s > 0) {
							o.line(lastX, lastZ, wx, wz, 0.045, true);
						}

						lastX = wx;
						lastZ = wz;
					}
				}
			}

			o.circle(0, 0, 17.3, 96, 0.05, true);
			o.circle(0, 0, 20.3, 120, 0.05, true);
			o.circle(0, 0, 21.0, 120, 0.12, false);

			// A line to every pillar of the ring.
			for (int i = 0; i < 28; i++) {
				double a = Math.PI * 2 * (i + 0.5) / 28;
				o.line(Math.sin(a) * 20.3, Math.cos(a) * 20.3, Math.sin(a) * 22.6, Math.cos(a) * 22.6, 0.06, false);
				double b = Math.PI * 2 * i / 28;
				o.circle(Math.sin(b) * 20.65, Math.cos(b) * 20.65, 0.16, 6, 0.06, i % 4 != 0);
			}

			patches = out;
		}

		return patches.get(Math.floorMod(patch, 49));
	}

	private static final class Ornament {
		private final List<List<Strip>> out;

		Ornament(List<List<Strip>> out) {
			this.out = out;
		}

		void circle(double x, double z, double r, int n, double wide, boolean cold) {
			for (int i = 0; i < n; i++) {
				double a = Math.PI * 2 * i / n;
				double b = Math.PI * 2 * (i + 1) / n;
				this.line(x + Math.sin(a) * r, z + Math.cos(a) * r, x + Math.sin(b) * r, z + Math.cos(b) * r, wide, cold);
			}
		}

		void line(double ax, double az, double bx, double bz, double wide, boolean cold) {
			double p = TrenchProps.PATCH;
			double length = Math.hypot(bx - ax, bz - az);
			int n = Math.max(1, (int) Math.ceil(length / 1.3));

			for (int k = 0; k < n; k++) {
				double s = k / (double) n;
				double t = (k + 1) / (double) n;
				Strip strip = new Strip(ax + (bx - ax) * s, az + (bz - az) * s, ax + (bx - ax) * t, az + (bz - az) * t, wide, cold);
				int i = Math.clamp((int) Math.floor((strip.ax + strip.bx) / 2 / p + 3.5), 0, 6);
				int j = Math.clamp((int) Math.floor((strip.az + strip.bz) / 2 / p + 3.5), 0, 6);
				this.out.get(i + j * 7).add(strip);
			}
		}
	}

	/** A quarter of the ring in the floor out of which one of the five plates rises. */
	private static void socket(Kit k) {
		double from = k.v * 90.0;
		k.at(-TrenchProps.socketX(k.v), 0.0, -TrenchProps.socketZ(k.v));
		k.mat(DeepTiles.GOLD, 0xFFC8B894).latheArc(16, from, from + 90.0, 4.20, 0.0, 4.10, 0.06, 3.62, 0.06, 3.52, 0.0);
		k.mat(DeepTiles.GOLD, 0xFF6E6452);

		for (int i = 0; i < 5; i++) {
			k.at(0, 0, 0, -(from + 9 + i * 18)).box(3.60, 0.03, -0.05, 4.12, 0.085, 0.05).end();
		}

		k.lit().mat(DeepTiles.GOLD_LIGHT, 0xFFB8E8DC).bright().latheArc(16, from, from + 90.0, 3.90, 0.064, 3.82, 0.064);
		k.end().lit();
	}

	private static void inlay(Kit k, boolean lit) {
		double p = TrenchProps.PATCH;
		double ox = (k.v % 7 - 3) * p;
		double oz = (k.v / 7 - 3) * p;
		int n = 0;

		for (Strip s : strips(k.v)) {
			n++;

			if (lit) {
				k.lit().holo(DeepTiles.HALO_LINE, s.cold ? TEAL : GOLD, s.cold ? 110 : 150);
				flat(k, s, ox, oz, 0.012 + (n % 4) * 0.002, s.wide * 3.0 + 0.16, true);
				k.lit().mat(DeepTiles.GOLD_LIGHT, s.cold ? 0xFFD8FFF6 : 0xFFFFF0C4).bright();
				flat(k, s, ox, oz, 0, s.wide * 0.9, false);
			} else if (Noise.hash(n, k.v, 2, 814) > 0.07) {
				// (Here and there a piece has come out.)
				k.mat(DeepTiles.GOLD, s.cold ? 0xFFA8B8B0 : Kit.shade(0xFFF0E4CC, 0.8 + 0.3 * Noise.hash(n, k.v, 3, 814)));
				flat(k, s, ox, oz, 0, s.wide, false);
			}
		}

		k.lit();
	}

	private static void flat(Kit k, Strip s, double ox, double oz, double y, double w, boolean across) {
		double dx = s.bx - s.ax;
		double dz = s.bz - s.az;
		double l = Math.max(1.0E-6, Math.hypot(dx, dz));
		double nx = -dz / l * w;
		double nz = dx / l * w;
		// (A little longer than it is, so that bends stay closed.)
		double ex = dx / l * w * 0.3;
		double ez = dz / l * w * 0.3;
		Vector3f a = Kit.p(s.ax - ex - nx - ox, y, s.az - ez - nz - oz);
		Vector3f b = Kit.p(s.ax - ex + nx - ox, y, s.az - ez + nz - oz);
		Vector3f c = Kit.p(s.bx + ex + nx - ox, y, s.bz + ez + nz - oz);
		Vector3f d = Kit.p(s.bx + ex - nx - ox, y, s.bz + ez - nz - oz);

		if (across) {
			k.b.quad(a, b, c, d, 0, 0, 0, 1, 1, 1, 1, 0);
		} else {
			k.b.quad(a, b, c, d, 0, 0, 0, 0.1F, (float) Math.min(1, l), 0.1F, (float) Math.min(1, l), 0);
		}
	}

	// --- Air ---------------------------------------------------------------------------------------------

	/** A sheet of mist 13 wide; from 16 on: the thick one that lies in the abyss. */
	private static void mist(Kit k) {
		boolean deep = k.v >= 16;
		k.both(true).holo(DeepTiles.MIST, deep ? 0xFF6FC4C0 : 0xFFA4C4CC, deep ? 170 : 80);
		double s = deep ? 7.6 : 6.6;
		k.onTop(-s, -s, s, s, 0, 0, 0, 1, 1);

		if (deep) {
			k.holo(DeepTiles.MIST, 0xFF9CE0D4, 100).at(1.5, 0.7, -1, 70).onTop(-6, -6, 6, 6, 0, 0, 0, 1, 1).end();
		}

		k.both(false).lit();
	}

	/** Light that falls, 7 high; variant: how many pieces lie under it + 8 * which leaf. The lowest one fades towards the ground. */
	private static void shaft(Kit k, int colour, int alpha) {
		int part = k.v & 7;
		double h = TrenchProps.SINGER_PART;
		double w = 2.7 + 0.7 * Noise.hash(k.v >> 3, 1, 1, 815);
		k.both(true).holo(part == 0 ? DeepTiles.SHAFT_END : DeepTiles.SHAFT, colour, alpha);

		for (int i = 0; i < 3; i++) {
			double turn = new double[] {0, 38, 90}[i];
			double q = i == 2 ? w * 0.6 : w;
			k.at(i == 1 ? 0.6 : 0, 0, 0, turn).onSouth(-q, 0, q, h, 0, 0, 0, 1, 1).end();
		}

		if (part == 0) {
			k.holo(DeepTiles.HALO_SPOT, colour, Math.max(104, alpha * 2)).onTop(-w, -w * 0.55, w, w * 0.55, 0.05, 0, 0, 1, 1);
		}

		k.both(false).lit();
	}

	private static void motes(Kit k, int colour) {
		for (int i = 0; i < 16; i++) {
			double s = k.r(i, 0.018, 0.05);
			double x = k.r(i + 20, -2.8, 2.8);
			double y = k.r(i + 40, -1.8, 2.6);
			double z = k.r(i + 60, -2.8, 2.8);
			k.both(true).holo(DeepTiles.HALO_SPOT, colour, 255);
			k.at(x, y, z, k.r(i + 80, 0, 180)).onSouth(-s * 2.4, -s * 2.4, s * 2.4, s * 2.4, 0, 0, 0, 1, 1).onEast(-s * 2.4, -s * 2.4, s * 2.4, s * 2.4, 0, 0, 0, 1, 1).end();
		}

		k.both(false).lit();
	}

	// --- Figures and pictures ------------------------------------------------------------------------------

	/** A panel in a frame, 3.4 square, back at z -0.5; which picture: 0 to 6. */
	private static void relief(Kit k) {
		int[] tiles = {DeepTiles.RELIEF_1, DeepTiles.RELIEF_2, DeepTiles.RELIEF_3, DeepTiles.RELIEF_4, DeepTiles.RELIEF_5, DeepTiles.RELIEF_6, DeepTiles.RELIEF_7};
		k.mat(DeepTiles.CHOIR).box(-1.7, 0, -0.5, 1.7, 3.4, -0.36, Kit.ALL & ~Kit.NORTH);
		k.mat(tiles[k.v % 7], 0xFFF6F2FF).onSouth(-1.45, 0.25, 1.45, 3.15, -0.352, 0, 0, 1, 1);
		k.mat(DeepTiles.CHOIR_WORN);
		k.bev(-1.75, 0, -0.5, -1.42, 3.4, -0.27, 0.04, Kit.ALL).bev(1.42, 0, -0.5, 1.75, 3.4, -0.27, 0.04, Kit.ALL);
		k.bev(-1.85, 3.12, -0.5, 1.85, 3.45, -0.24, 0.05, Kit.ALL).bev(-1.85, -0.08, -0.5, 1.85, 0.27, -0.2, 0.05, Kit.ALL);
		k.mat(DeepTiles.GOLD, 0xFFD8C49A);

		for (int i = 0; i < 7; i++) {
			k.box(-1.2 + i * 0.4 - 0.04, 3.24, -0.25, -1.2 + i * 0.4 + 0.04, 3.32, -0.232);
		}
	}

	private static void statue(Kit k) {
		k.mat(DeepTiles.CHOIR_WORN).bev(-0.8, 0, -0.7, 0.8, 0.36, 0.7, 0.07);
		k.mat(DeepTiles.GOLD, 0xFFC8B48A).onSouth(-0.6, 0.12, 0.6, 0.2, 0.702, 0, 0, 1, 0.1);
		figure(k, k.v % 3 != 1);

		if (k.v % 3 == 1) {
			k.mat(DeepTiles.CHOIR_WORN).at(0.7, 0.16, 0.95, 60, 40, 80).ball(0, 0, 0, 0.3, 0.36, 0.32, 8, 5, -90, 90).end();
		}
	}

	/** Somebody of the old people in a long robe, the hands before the breast, singing. */
	private static void figure(Kit k, boolean head) {
		k.mat(DeepTiles.CHOIR, 0xFFF0ECFA).scale(2);
		double lean = k.r(1, -3, 3);
		k.at(0, 0.34, 0, 0, 0, lean);
		k.surface(18, 9, (a, b) -> {
			double t = 1 - b;
			double y = t * 2.95;
			double r = 0.66 - 0.36 * Math.pow(Math.min(1, t * 1.35), 0.8) + 0.20 * Math.exp(-Math.pow((t - 0.88) / 0.10, 2)) + (t > 0.95 ? -0.16 : 0);
			double fold = 1 + 0.10 * Math.cos(a * Math.PI * 2 * 9 + t * 2) * (1 - t * 0.8);
			double g = -a * Math.PI * 2 + Math.PI;
			return Kit.p(Math.sin(g) * r * fold, y, Math.cos(g) * r * fold * 0.78);
		});

		// The sleeves, the hands around a small bowl.
		boolean arms = k.v % 5 != 2;

		for (int side = -1; side <= 1; side += 2) {
			if (arms || side < 0) {
				k.bar(side * 0.40, 2.58, 0.02, side * 0.52, 1.98, 0.22, 0.15, 0.17, 7);
				k.bar(side * 0.52, 1.98, 0.22, side * 0.12, 2.18, 0.56, 0.19, 0.09, 7);
			}
		}

		if (arms) {
			k.mat(DeepTiles.GOLD, 0xFFD0BC90).at(0, 2.16, 0.6).lathe(9, 0.05, 0, 0.15, 0.05, 0.19, 0.14, 0.15, 0.13, 0, 0.06).end();
		}

		if (head) {
			k.mat(DeepTiles.CHOIR, 0xFFF0ECFA);
			k.bar(0, 2.8, 0, 0, 3.12, 0.02, 0.13, 0.12, 8);
			k.at(0, 3.36, 0.03, 0, -12, 0);
			k.ball(0, 0, 0, 0.25, 0.33, 0.27, 10, 7, -90, 90);
			k.mat(DeepTiles.STATUE_FACE, 0xFFF6F2FF).surface(6, 5, (a, b) -> {
				double lon = (a - 0.5) * Math.PI * 0.86;
				double lat = (0.5 - b) * Math.PI * 0.80;
				return Kit.p(Math.sin(lon) * Math.cos(lat) * 0.262, Math.sin(lat) * 0.345, Math.cos(lon) * Math.cos(lat) * 0.282);
			}, null, 0.18, 0.18, 0.82, 0.98);
			// A hood.
			k.mat(DeepTiles.CHOIR_WORN).both(true).surface(10, 4, (a, b) -> {
				double lon = Math.PI * (0.38 + a * 1.24);
				double lat = Math.PI * (0.5 - b * 0.72);
				return Kit.p(Math.sin(lon) * Math.cos(lat) * 0.29 * (1 + b * 0.25), Math.sin(lat) * 0.36 + 0.005, Math.cos(lon) * Math.cos(lat) * 0.31 * (1 + b * 0.1));
			}).both(false);
			k.end();
		}

		k.end();
	}

	private static void bowl(Kit k, boolean lit) {
		k.mat(DeepTiles.CHOIR_WORN).lathe(7, 0.44, 0, 0.40, 0.14, 0.2, 0.24, 0.13, 0.6, 0.16, 0.86, 0.44, 1.06, 0.52, 1.24, 0.46, 1.25, 0.36, 1.1, 0, 1.04);
		k.mat(DeepTiles.GOLD, 0xFFC8B48A).latheAt(0, 0, 0, 7, 0.535, 1.19, 0.545, 1.22, 0.535, 1.25);

		if (lit) {
			k.both(true).holo(DeepTiles.COLD_FLAME, 0xFFFFFFFF, 235);

			for (int i = 0; i < 3; i++) {
				k.at(0, 1.08, 0, i * 60 + 10).onSouth(-0.3, 0, 0.3, 0.86 - i * 0.12, 0, 0, 0, 1, 1).end();
			}

			k.holo(DeepTiles.HALO_SPOT, 0xFF6FE0D0, 110).at(0, 1.45, 0, 30).onSouth(-1, -1, 1, 1, 0, 0, 0, 1, 1).end().at(0, 1.45, 0, 120).onSouth(-1, -1, 1, 1, 0, 0, 0, 1, 1).end();
			k.both(false).lit();
		} else {
			k.mat(CommonTiles.RUBBLE, 0xFF5C5C68).disc(0, 1.11, 0, 0.38, 8, true);
		}
	}
}
