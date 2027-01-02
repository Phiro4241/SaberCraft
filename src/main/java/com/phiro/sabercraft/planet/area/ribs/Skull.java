package com.phiro.sabercraft.planet.area.ribs;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Noise;

/**
 * Phase 34: the shape of the great skull: 25 long from the nape to the tip of its jaws, 14 wide, its mouth open to the north. Pure numbers in the skull's own
 * axes: {@code t} along it (0 at the nape), {@code s} to the east, {@code v} over the valley's floor. For the builder ({@link Head}) and the client's models.
 */
public final class Skull {
	public static final double LENGTH = 25.2;
	private static final Vec3 NAPE = new Vec3(572.0, Leviathan.FLOOR, 618.0);
	private static final Vec3 ALONG = new Vec3(-1.6, 0.0, -25.0).normalize();
	private static final Vec3 SIDE = new Vec3(-ALONG.z, 0.0, ALONG.x);

	private static final double[] AT = {0.0, 3.0, 6.0, 9.0, 12.0, 16.0, 20.0, 23.0, 25.2};
	private static final double[] HALF = {2.0, 5.5, 7.0, 6.9, 5.6, 4.6, 4.1, 3.4, 1.5};
	private static final double[] HIGH = {8.9, 11.2, 12.0, 11.3, 9.8, 8.8, 8.2, 7.5, 6.3};
	private static final double[] EDGE = {2.4, 0.2, 0.0, 1.8, 3.8, 4.5, 4.4, 4.6, 5.1};
	private static final double[] ROOF = {2.6, 1.9, 4.2, 5.6, 6.1, 6.1, 5.9, 5.7, 5.4};

	/** Hollows of the outer face: along, share of the way up, their half axes, how deep: the eye, behind it, before it, the nostrils. */
	private static final double[][] HOLLOWS = {{8.5, 0.44, 2.2, 0.17, 2.1}, {3.5, 0.42, 1.4, 0.18, 1.3}, {13.0, 0.46, 1.3, 0.12, 0.8}, {17.2, 0.84, 2.0, 0.07, 0.9}};

	/** Teeth: 0 below, 1 above; along; length; how far they lean outwards. */
	public static final double[][] TEETH = {{1, 12.6, 1.0, 0.1}, {1, 14.2, 1.3, 0.15}, {1, 15.8, 1.6, 0.2}, {1, 17.5, 1.9, 0.2}, {1, 19.3, 2.3, 0.25}, {1, 21.0, 2.0, 0.3}, {1, 22.6, 1.7, 0.3}, {1, 24.2, 2.5, 0.2},
			{0, 11.8, 0.9, 0.15}, {0, 13.4, 1.2, 0.2}, {0, 15.0, 1.4, 0.3}, {0, 16.7, 1.6, 0.35}, {0, 18.4, 1.9, 0.4}, {0, 20.2, 1.7, 0.4}, {0, 21.9, 1.5, 0.35}, {0, 23.6, 2.1, 0.25}};

	private Skull() {
	}

	public static Vec3 at(double t, double s, double v) {
		return NAPE.add(ALONG.scale(t)).add(SIDE.scale(s)).add(0.0, v, 0.0);
	}

	/** Along, to the side, height of a point of the map. */
	public static double[] local(double x, double y, double z) {
		Vec3 d = new Vec3(x, y, z).subtract(NAPE);
		return new double[] {d.dot(ALONG), d.dot(SIDE), d.y};
	}

	private static double line(double[] of, double t) {
		double u = Noise.clamp(t, 0.0, LENGTH);
		int i = 0;

		while (i < AT.length - 2 && u > AT[i + 1]) {
			i++;
		}

		double h = AT[i + 1] - AT[i];
		double x = (u - AT[i]) / h;
		double m0 = i == 0 ? (of[1] - of[0]) / h : (of[i + 1] - of[i - 1]) / (AT[i + 1] - AT[i - 1]);
		double m1 = i == AT.length - 2 ? (of[i + 1] - of[i]) / h : (of[i + 2] - of[i]) / (AT[i + 2] - AT[i]);
		double x2 = x * x;
		double x3 = x2 * x;
		return of[i] * (2 * x3 - 3 * x2 + 1) + m0 * h * (x3 - 2 * x2 + x) + of[i + 1] * (3 * x2 - 2 * x3) + m1 * h * (x3 - x2);
	}

	public static double half(double t) {
		return line(HALF, t);
	}

	public static double high(double t) {
		return line(HIGH, t);
	}

	/** The lower edge of the upper jaw. */
	public static double edge(double t) {
		return line(EDGE, t);
	}

	/** Where its widest part lies. */
	private static double middle(double t) {
		double b = edge(t);
		return b + (high(t) - b) * 0.38;
	}

	/** How much the bone sinks in at a place of the outer face (q from 0 at the lower edge to 1 on the ridge). */
	public static double hollow(double t, double q) {
		double most = 0.0;

		for (double[] h : HOLLOWS) {
			double d = Math.hypot((t - h[0]) / h[2], (q - h[1]) / h[3]);
			most = Math.max(most, h[4] * (1.0 - Noise.smooth(0.55, 1.0, d)));
		}

		return most;
	}

	/** The outer face: to the side (positive), height. */
	public static double[] outer(double t, double q) {
		double w = half(t);
		double h = high(t);
		double b = edge(t);
		double m = middle(t);
		double s;
		double v;

		if (q < 0.25) {
			double f = 1.0 - q / 0.25;
			s = w * (1.0 - 0.16 * f * f);
			v = m - (m - b) * f;
		} else {
			double a = (q - 0.25) / 0.75 * Math.PI / 2.0;
			s = w * Math.pow(Math.max(0.0, Math.cos(a)), 0.85);
			v = m + (h - m) * Math.pow(Math.sin(a), 0.92);
		}

		double ds = -s;
		double dv = (m - v) * 0.7;
		double l = Math.max(0.01, Math.hypot(ds, dv));
		double in = hollow(t, q);
		// A brow over the eye, a ridge along the middle, small bumps.
		in -= 0.55 * Math.exp(-Math.pow((t - 8.4) / 2.6, 2.0) - Math.pow((q - 0.66) / 0.07, 2.0));
		in -= 0.6 * Noise.smooth(0.90, 1.0, q) * Math.exp(-Math.pow((t - 7.0) / 5.0, 2.0));
		in -= 0.12 * Math.sin(t * 1.9 + q * 11.0) * Math.sin(q * 23.0 + t);
		return new double[] {Math.max(0.0, s + ds / l * in), v + dv / l * in - (q > 0.97 ? 0.0 : 0.0)};
	}

	/** The roof of the mouth. */
	public static double roof(double t, double s) {
		double w = half(t) * 0.84;
		double b = edge(t);
		double k = Math.min(1.0, Math.abs(s) / w);
		return Math.max(b, line(ROOF, t)) - (Math.max(b, line(ROOF, t)) - b) * Math.pow(k, 2.6);
	}

	/** How far a point lies inside the bone of the upper skull (about blocks; negative: outside). */
	public static double inside(double t, double s, double v) {
		if (t < 0.0 || t > LENGTH) {
			return -1.0;
		}

		double a = Math.abs(s);
		double best = 9.0;
		double m = middle(t);
		double want = Math.atan2(v - m, a);
		double near = 9.0;
		double radius = 0.0;

		for (int i = 0; i <= 48; i++) {
			double[] o = outer(t, i / 48.0);
			double d = Math.abs(Math.atan2(o[1] - m, o[0]) - want);

			if (d < near) {
				near = d;
				radius = Math.hypot(o[0], o[1] - m);
			}
		}

		best = Math.min(best, radius - Math.hypot(a, v - m));
		best = Math.min(best, v - roof(t, s));
		return Math.min(best, Math.min(t, LENGTH - t) + 0.6);
	}

	/** A half of the lower jaw: the middle of the bone (side, height). */
	public static double[] jaw(double t) {
		double x = Noise.clamp((t - 5.8) / (25.8 - 5.8), 0.0, 1.0);
		double s = 6.7 - 0.6 * x - 4.6 * Math.pow(x, 2.6);
		return new double[] {s, 0.85 - 0.75 * x};
	}

	/** Its half height and half thickness. */
	public static double[] jawThick(double t) {
		return new double[] {0.85 + 1.7 * Math.exp(-Math.pow((t - 7.6) / 1.7, 2.0)), 0.62 - 0.012 * t};
	}

	/** A bone of the crest: number 0 to 5, u from its root (0) to its tip (1). */
	public static Vec3 crest(int i, double u) {
		double[] length = {3.4, 4.8, 5.4, 5.0, 4.0, 2.7};
		double t = 1.6 + i * 2.0;
		double l = length[i];
		return at(t - l * 0.75 * u * u, 0.16 * Math.sin(i * 2.1) * u * l * 0.4, high(t) + 0.3 + l * (u - 0.12 * u * u) - 0.8 * (1.0 - u));
	}

	// --- Pieces ------------------------------------------------------------------------------------------------

	/** Where the thirds end. */
	public static final double[] CUTS = {0.0, 8.5, 17.0, LENGTH};
	/** The faces' lower and upper half meet here. */
	public static final double SEAM = 0.45;

	/** The foot of a piece: 0 to 5 the lower halves of the faces (third + 3 for the eastern side), 6 to 11 the upper ones, 12 to 14 the roof of the mouth, 15 the crest. */
	public static Vec3 foot(int piece) {
		if (piece == 15) {
			return cell(at(6.0, 0.6, high(6.0) + 0.2));
		}

		double t = (CUTS[piece % 3] + CUTS[piece % 3 + 1]) / 2.0;

		if (piece >= 12) {
			return cell(at(t, 0.0, 1.0));
		}

		int side = piece / 3 % 2 == 0 ? -1 : 1;

		if (piece < 6) {
			return cell(at(t, side * (half(t) + 1.1), 0.0));
		}

		double[] o = outer(t, SEAM);
		return cell(at(t, side * (o[0] - 0.2), o[1] - 1.0));
	}

	/** Lower jaw: 0 and 1 the western half from the hinge on, 2 and 3 the eastern. */
	public static Vec3 jawFoot(int piece) {
		double t = piece % 2 == 0 ? 10.5 : 20.5;
		return cell(at(t, (piece < 2 ? -1 : 1) * (jaw(t)[0] + 1.6), 0.0));
	}

	private static Vec3 cell(Vec3 at) {
		return new Vec3(Math.floor(at.x) + 0.5, Math.floor(at.y + 0.01), Math.floor(at.z) + 0.5);
	}
}
