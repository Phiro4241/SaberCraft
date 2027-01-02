package com.phiro.sabercraft.planet.area.ribs;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Noise;

/**
 * Phase 34: how the great singer lies in the valley: the line of its back, its ribs, its skull with the mouth open to the north. Pure numbers (map space),
 * used by the builder ({@link Skeleton}) and by the client's models of the bones ({@code BoneModels}), so that everything meets.
 */
public final class Leviathan {
	/** The valley's floor (feet). */
	public static final double FLOOR = 44.0;
	/** The line of the back, from the nape to the tip of the tail: x, z, height of the vertebrae's middle over the floor. */
	private static final double[][] LINE = {
			{572.0, 618.0, 7.4}, {576.5, 627.0, 12.4}, {585.0, 634.0, 17.2}, {597.0, 639.5, 20.9}, {611.0, 641.5, 22.0}, {625.0, 640.0, 20.0}, {638.0, 640.0, 16.0},
			{650.0, 644.5, 11.8}, {659.5, 653.0, 7.8}, {665.0, 664.0, 4.4}, {666.0, 676.0, 1.9}, {662.0, 687.0, 0.6}, {653.0, 694.0, -0.1}};
	/** Ribs along the back. */
	public static final int RIBS = 13;
	private static final double RIB_FIRST = 9.0;
	private static final double RIB_EVERY = 5.0;
	/** So many pieces has a side of a rib. */
	public static final int RIB_PIECES = 4;
	/** Vertebrae, a step apart. */
	public static final double STEP = 3.0;

	private static final List<Vec3> POINTS = new ArrayList<>();
	private static final double FINE = 0.1;

	static {
		double carry = 0.0;
		Vec3 last = curve(0.0);
		POINTS.add(last);

		for (double u = 0.002; u <= LINE.length - 1; u += 0.002) {
			Vec3 now = curve(u);
			carry += now.distanceTo(last);
			last = now;

			while (carry >= FINE) {
				carry -= FINE;
				POINTS.add(now);
			}
		}
	}

	private Leviathan() {
	}

	private static Vec3 curve(double u) {
		int i = Math.min((int) u, LINE.length - 2);
		double t = u - i;
		double[] a = LINE[Math.max(0, i - 1)];
		double[] b = LINE[i];
		double[] c = LINE[i + 1];
		double[] d = LINE[Math.min(LINE.length - 1, i + 2)];
		double[] out = new double[3];

		for (int k = 0; k < 3; k++) {
			out[k] = 0.5 * (2 * b[k] + (c[k] - a[k]) * t + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * t * t + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * t * t * t);
		}

		return new Vec3(out[0], FLOOR + out[2], out[1]);
	}

	public static double length() {
		return (POINTS.size() - 1) * FINE;
	}

	/** The middle of the back at so many blocks from the nape. */
	public static Vec3 spine(double along) {
		double a = Noise.clamp(along / FINE, 0, POINTS.size() - 1.001);
		int i = (int) a;
		return POINTS.get(i).lerp(POINTS.get(i + 1), a - i);
	}

	/** The way it runs there, towards the tail. */
	public static Vec3 way(double along) {
		return spine(along + 0.6).subtract(spine(along - 0.6)).normalize();
	}

	/** To the right of the way, level. */
	public static Vec3 right(double along) {
		Vec3 w = way(along);
		return new Vec3(-w.z, 0.0, w.x).normalize();
	}

	/** How thick the vertebrae are there (half). */
	public static double body(double along) {
		double t = along / length();
		return Noise.lerp(Noise.smooth(0.0, 0.16, t), 1.15, 1.75) * Noise.lerp(Noise.smooth(0.42, 1.0, t), 1.0, 0.2);
	}

	public static int vertebrae() {
		return (int) (length() / STEP);
	}

	public static double ribAt(int rib) {
		return RIB_FIRST + RIB_EVERY * rib;
	}

	/** Ribs that broke: how much of them (from the back on) still hangs there. */
	public static double whole(int rib, int side) {
		int k = rib * 2 + (side > 0 ? 1 : 0);
		return switch (k) {
			case 3 -> 0.52;
			case 8 -> 0.70;
			case 13 -> 0.34;
			case 18 -> 0.60;
			case 21 -> 0.0;
			case 24 -> 0.45;
			default -> 1.0;
		};
	}

	/** A point of a rib: t from 0 (at the back) to 1 (its tip in the ground). */
	public static Vec3 rib(int rib, int side, double t) {
		double along = ribAt(rib);
		Vec3 top = spine(along).add(0.0, -0.5, 0.0);
		Vec3 right = right(along);
		Vec3 way = way(along);
		double k = (rib + 0.5) / RIBS;
		double high = top.y - FLOOR + 1.2;
		double wide = 5.2 + 9.4 * Math.sin(Math.PI * Math.pow(k, 0.86) * 0.94 + 0.12);
		double a = t * 1.98;
		double out = wide * Math.pow(Math.sin(Math.max(0.0001, a)), 0.88);
		double down = high * (1.0 - Math.cos(a)) / (1.0 - Math.cos(1.98));
		// They lean back a little, each its own way.
		double back = Math.sin(t * 2.2) * (2.6 + 1.2 * Math.sin(rib * 2.3 + side)) + t * t * (Math.sin(rib * 1.7 + side * 2.0) * 1.3);
		return top.add(right.scale(side * (0.7 + out))).add(way.x * back, -down, way.z * back);
	}

	/** Its thickness (half). */
	public static double ribThick(int rib, double t) {
		double k = (rib + 0.5) / RIBS;
		return (0.62 + 0.42 * Math.sin(Math.PI * k)) * (1.0 - 0.52 * t) * (1.0 + 0.35 * Math.exp(-t * 14.0));
	}

	/** Where the prop of a rib's piece stands (whole cells). */
	public static Vec3 ribFoot(int rib, int side, int piece) {
		Vec3 mid = rib(rib, side, (piece + 0.5) / RIB_PIECES);
		Vec3 end = rib(rib, side, (piece + 1.0) / RIB_PIECES);
		Vec3 right = right(ribAt(rib)).scale(side * 1.8);
		return new Vec3(Math.floor(mid.x + right.x) + 0.5, Math.max(FLOOR, Math.floor(Math.min(end.y, mid.y) - 0.6)), Math.floor(mid.z + right.z) + 0.5);
	}

	/** How high the blade on a vertebra stands. */
	public static double blade(int vertebra) {
		double t = vertebra / (double) vertebrae();
		double chance = Noise.hash(vertebra, 9, 9, 375);
		// (Where the lookout stands they were cut off.)
		if (Math.abs(vertebra * STEP + 1.5 - 43.0) < 3.5) {
			return 0.0;
		}

		return chance < 0.14 ? 0.0 : (1.0 + 1.5 * Math.sin(Math.PI * Math.min(1.0, t * 1.5))) * Noise.lerp(Noise.smooth(0.5, 0.95, t), 1.0, 0.25) * (0.8 + chance * 0.4);
	}

	public static Vec3 vertebraFoot(int vertebra) {
		double a = vertebra * STEP + 1.5;
		Vec3 at = spine(a);
		return new Vec3(Math.floor(at.x) + 0.5, Math.max(FLOOR, Math.floor(at.y - body(a) - 0.6)), Math.floor(at.z) + 0.5);
	}
}
