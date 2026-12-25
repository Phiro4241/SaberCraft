package com.phiro.sabercraft.planet.area.town;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: how the whale lies over the market: the line of its back, its ribs, the sails tied between them. Pure numbers (map space), used by
 * the builder of the market and by the client's models of the bones, so that everything meets.
 */
public final class MarketWhale {
	/** The market's floor (feet). */
	public static final double FLOOR = 86.0;
	/** The line of the back: x, z, half the width there, the height under it. From the skull at the square to the tail at the quay. */
	private static final double[][] LINE = {{271.9, 249.6, 3.9, 10.4}, {274.2, 256.2, 6.3, 11.4}, {280.4, 261.2, 7.3, 12.0}, {289.0, 263.7, 6.9, 11.6}, {297.4, 264.4, 5.7, 9.8}, {304.8, 264.2, 4.2, 7.4}};
	/** Ribs along the line. */
	public static final int RIBS = 9;
	private static final double FIRST = 2.6;
	private static final double EVERY = 4.3;
	/** The rib that broke once and is mended with a ship's girder. */
	public static final int MENDED = 5;

	/** A place on the back: {@code tx, tz} the way it goes there (towards the tail). */
	public record Spot(double x, double z, double half, double high, double tx, double tz) {
	}

	private static final List<Spot> SPOTS = new ArrayList<>();
	private static final double STEP = 0.05;

	static {
		// Evenly spaced points on a soft curve.
		double carry = 0.0;
		double[] last = curve(0.0);
		SPOTS.add(spot(0.0));

		for (double u = 0.002; u <= LINE.length - 1; u += 0.002) {
			double[] now = curve(u);
			carry += Math.hypot(now[0] - last[0], now[1] - last[1]);
			last = now;

			while (carry >= STEP) {
				carry -= STEP;
				SPOTS.add(spot(u));
			}
		}
	}

	private MarketWhale() {
	}

	private static double[] curve(double u) {
		int i = Math.min((int) u, LINE.length - 2);
		double t = u - i;
		double[] a = LINE[Math.max(0, i - 1)];
		double[] b = LINE[i];
		double[] c = LINE[i + 1];
		double[] d = LINE[Math.min(LINE.length - 1, i + 2)];
		double[] out = new double[4];

		for (int k = 0; k < 4; k++) {
			out[k] = 0.5 * (2 * b[k] + (c[k] - a[k]) * t + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * t * t + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * t * t * t);
		}

		return out;
	}

	private static Spot spot(double u) {
		double[] p = curve(u);
		double[] q = curve(Math.min(LINE.length - 1, u + 0.02));
		double[] r = curve(Math.max(0.0, u - 0.02));
		double dx = q[0] - r[0];
		double dz = q[1] - r[1];
		double l = Math.hypot(dx, dz);
		return new Spot(p[0], p[1], p[2], p[3], dx / l, dz / l);
	}

	public static double length() {
		return (SPOTS.size() - 1) * STEP;
	}

	/** The back at so many blocks from the skull. */
	public static Spot at(double along) {
		return SPOTS.get(Math.clamp((int) Math.round(along / STEP), 0, SPOTS.size() - 1));
	}

	public static double along(int rib) {
		return FIRST + EVERY * rib;
	}

	/**
	 * A point on the skeleton's arch: {@code along} the back, {@code side} -1 (left of the way to the tail: towards the square) or 1, {@code t} 0 at the ground to 1
	 * at the back; {@code out} blocks outside of the bones.
	 */
	public static Vec3 arch(double along, int side, double t, double out) {
		Spot s = at(along);
		double a = t * Math.PI / 2.0;
		double w = s.half() * (Math.cos(a) + 0.07 * Math.sin(2.0 * a)) + out * Math.cos(a);
		double y = s.high() * Math.sin(a) + out * Math.sin(a);
		// To the right of the way: (-tz, tx) in a map whose z looks south.
		double nx = -s.tz() * side;
		double nz = s.tx() * side;
		return new Vec3(s.x() + nx * w, FLOOR + y, s.z() + nz * w);
	}

	/** Where the model of one half of a rib hangs: the lower halves at 2.5 blocks, the upper ones at two thirds. */
	public static Vec3 ribFoot(int rib, int side, boolean upper) {
		Vec3 p = arch(along(rib), side, upper ? 0.62 : 0.0, 0.0);
		return upper ? p.add(0.0, -1.0, 0.0) : p;
	}

	/** Where the model of a sail hangs. */
	public static Vec3 sailFoot(int bay, int side) {
		Vec3 p = arch(along(bay) + EVERY / 2.0, side, 0.62, 0.0);
		return p.add(0.0, -1.0, 0.0);
	}

	public static double every() {
		return EVERY;
	}
}
