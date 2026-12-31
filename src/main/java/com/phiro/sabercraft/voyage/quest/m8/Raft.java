package com.phiro.sabercraft.voyage.quest.m8;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: how the five boats come in. One rope runs from the winch on the slipway through the ring at
 * every bow to the last boat. When it is hauled in, each boat swings its bow round, comes after the one
 * before it and lies down beside it, bow to the quay, each in a berth of its own; there it swings a little
 * and comes to rest. All of it depends on the tick alone, so that it can be looked through beforehand.
 */
public final class Raft {
	public static final int BOATS = 5;
	/** The drum of the winch: here the rope begins (map). */
	public static final double[] WINCH = {341.0, 281.5};
	/** Where they drift: x, z, yaw (the bows to the north, so the rope lies clear of the decks). The first one can be stepped on from the slipway. */
	private static final double[][] LIE = {{348.2, 280.4, 130.0}, {354.8, 285.0, 190.0}, {361.0, 285.4, 178.0}, {366.6, 284.2, 142.0}, {372.4, 280.4, 164.0}};
	/** The berths: side by side, the bows to the quay (west). */
	private static final double BOW = 345.5;
	private static final double BESIDE = 3.1;
	/** The ring at the bow (in the boat's own space: to the left, up, ahead). */
	public static final double[] RING = {0.0, 1.47, 3.24};
	private static final double YAW = 90.0;
	/** When the rope comes tight for a boat, and when it is in its berth. */
	private static final int[] FROM = {16, 24, 50, 92, 104};
	private static final int[] IN = {140, 162, 228, 254, 280};
	/** How long it keeps to the way it sets out on, and to the way it arrives on. */
	private static final double[] WAY = {0.57, 1.78};
	/** After that nothing moves any more. */
	public static final int LONG = 350;
	/** The outline of the hull at its broadest, fenders and screw with it (to the left, ahead), once round. */
	private static final double[][] HULL = {{0.1, 3.36}, {0.74, 2.35}, {1.12, 1.2}, {1.27, 0.2}, {1.27, -1.8}, {1.06, -3.0}, {0.32, -3.66}, {-0.32, -3.66}, {-1.06, -3.0}, {-1.27, -1.8}, {-1.27, 0.2},
			{-1.12, 1.2}, {-0.74, 2.35}, {-0.1, 3.36}};

	/** Points along the keel (ahead), and how deep it reaches below the boat's zero. */
	private static final double[] KEEL = {-2.8, -2.2, -1.6, -1.0, -0.4, 0.2, 0.8, 1.4};
	private static final double DRAUGHT = 0.42;
	private static final Map<Integer, double[]> GROUND = new ConcurrentHashMap<>();

	/** Where a boat is: x, z, yaw, and how it leans (degrees). */
	public record Pose(double x, double z, float yaw, float pitch, float roll) {
		/** A point of the boat's own space on the map. */
		public double[] at(double left, double ahead) {
			double a = Math.toRadians(this.yaw);
			return new double[] {this.x + left * Math.cos(a) - ahead * Math.sin(a), this.z + left * Math.sin(a) + ahead * Math.cos(a)};
		}
	}

	private Raft() {
	}

	/** Adrift, before anybody pulls. */
	public static Pose adrift(int boat) {
		return new Pose(LIE[boat][0], LIE[boat][1], (float) LIE[boat][2], 0.0F, 0.0F);
	}

	/** At rest in its berth. */
	public static Pose berth(int boat) {
		return new Pose(BOW + 3.36, WINCH[1] + boat * BESIDE, (float) YAW, 0.0F, 0.0F);
	}

	/** So many ticks after the winch has begun to turn. */
	public static Pose pose(int boat, double tick) {
		Pose lies = adrift(boat);
		Pose berth = berth(boat);

		if (tick <= FROM[boat]) {
			return lies;
		}

		double u = go((tick - FROM[boat]) / (IN[boat] - FROM[boat]));
		double dx = berth.x - lies.x;
		double dz = berth.z - lies.z;
		double far = Math.hypot(dx, dz);
		// It starts towards its berth and arrives with the bow to the quay.
		double ax = dx * WAY[0];
		double az = dz * WAY[0];
		double bx = -far * WAY[1];
		double x = hermite(u, lies.x, ax, berth.x, bx);
		double z = hermite(u, lies.z, az, berth.z, 0.0);
		double tx = slope(u, lies.x, ax, berth.x, bx);
		double tz = slope(u, lies.z, az, berth.z, 0.0);
		// The bow comes round towards the quay, on the way it looks a little to where the boat goes.
		double nose = Mth.wrapDegrees(Math.toDegrees(Math.atan2(-tx, tz)) - YAW);
		float yaw = Mth.rotLerp((float) smooth(u / 0.6), lies.yaw, (float) (YAW + Math.clamp(nose, -34.0, 34.0) * smooth(u / 0.4) * (1.0 - smooth((u - 0.5) / 0.5))));
		double pull = u < 1.0 ? Math.sin(Math.PI * u) : 0.0;
		double after = Math.max(0.0, tick - IN[boat]);
		double swing = fade(after, 20.0) * Math.sin(after / 8.0);
		// The next one lies down beside it: it gives a little.
		double pushed = boat + 1 < BOATS && tick > IN[boat + 1] - 6 ? fade(tick - IN[boat + 1] + 6, 16.0) * Math.sin((tick - IN[boat + 1] + 6) / 9.0) : 0.0;
		return new Pose(x + 0.10 * swing, z - 0.09 * pushed, (float) (yaw + 1.7 * swing - 0.8 * pushed), (float) (-1.8 * pull + 0.9 * swing), (float) (1.6 * Math.sin(tick / 13.0 + boat) * Math.min(1.0, pull * 2.0) + 1.5 * pushed));
	}

	/**
	 * How a boat lies in its berth with the fog at that height: {y, pitch}. While there is fog enough under it, level on
	 * that; else its keel comes down on the slope and it leans back as the ground lets it.
	 */
	public static double[] rest(int boat, double fog) {
		double[] ground = GROUND.computeIfAbsent(boat, Raft::ground);
		boolean dry = false;

		for (double floor : ground) {
			dry |= floor + DRAUGHT > fog;
		}

		if (!dry) {
			return new double[] {fog, 0.0};
		}

		double best = Double.MAX_VALUE;
		double lean = 0.0;

		// (As a boat does it: with its middle as low as it can get, but never below the fog.)
		for (double pitch = 0.0; pitch >= -26.0; pitch -= 1.0) {
			double slope = -Math.sin(Math.toRadians(pitch));
			double y = Double.NEGATIVE_INFINITY;

			for (int i = 0; i < KEEL.length; i++) {
				y = Math.max(y, ground[i] + DRAUGHT - KEEL[i] * slope);
			}

			y = Math.max(y, fog);

			if (y < best - 0.01) {
				best = y;
				lean = pitch;
			}
		}

		return new double[] {best, lean};
	}

	/** The highest ground below each point of the keel in a berth. */
	private static double[] ground(int boat) {
		OsmaraMap map = OsmaraMap.get();
		Pose berth = berth(boat);
		double[] ground = new double[KEEL.length];

		for (int i = 0; i < KEEL.length; i++) {
			ground[i] = -100.0;

			for (double left = -0.6; left <= 0.61; left += 0.6) {
				double[] at = berth.at(left, KEEL[i]);

				for (int y = 72; y > 40; y--) {
					VoxelShape shape = map.at(Mth.floor(at[0]), y, Mth.floor(at[1])).getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);

					if (!shape.isEmpty()) {
						ground[i] = Math.max(ground[i], y + shape.max(Direction.Axis.Y));
						break;
					}
				}
			}
		}

		return ground;
	}

	/** How tight the rope is: slack before, taut while it is hauled in, at rest a little loose. */
	public static float tight(double tick) {
		return (float) (tick < 0.0 ? 0.3 : tick < 16.0 ? Mth.lerp(tick / 16.0, 0.3, 0.8) : tick < IN[BOATS - 1] ? 0.8 : Mth.lerp(Math.min(1.0, (tick - IN[BOATS - 1]) / 50.0), 0.8, 0.55));
	}

	/** Whether it still moves. */
	public static boolean moves(double tick) {
		return tick < LONG;
	}

	/** The gap between two hulls (blocks); 0: they touch or lie in each other. */
	public static double gap(Pose a, Pose b) {
		double[][] one = outline(a);
		double[][] two = outline(b);

		if (inside(one, two[0]) || inside(two, one[0])) {
			return 0.0;
		}

		double least = Double.MAX_VALUE;

		for (int i = 0; i < one.length; i++) {
			for (int k = 0; k < two.length; k++) {
				double[] p = one[i];
				double[] q = one[(i + 1) % one.length];
				double[] r = two[k];
				double[] s = two[(k + 1) % two.length];

				if (side(p, q, r) * side(p, q, s) < 0.0 && side(r, s, p) * side(r, s, q) < 0.0) {
					return 0.0;
				}

				least = Math.min(least, Math.min(off(p, r, s), off(r, p, q)));
			}
		}

		return least;
	}

	/** The hull's outline on the map. */
	public static double[][] outline(Pose p) {
		double[][] points = new double[HULL.length][];

		for (int i = 0; i < HULL.length; i++) {
			points[i] = p.at(HULL[i][0], HULL[i][1]);
		}

		return points;
	}

	private static boolean inside(double[][] shape, double[] p) {
		int sign = 0;

		for (int i = 0; i < shape.length; i++) {
			int s = (int) Math.signum(side(shape[i], shape[(i + 1) % shape.length], p));

			if (s != 0 && sign != 0 && s != sign) {
				return false;
			}

			sign = s == 0 ? sign : s;
		}

		return true;
	}

	private static double side(double[] a, double[] b, double[] p) {
		return (b[0] - a[0]) * (p[1] - a[1]) - (b[1] - a[1]) * (p[0] - a[0]);
	}

	private static double off(double[] p, double[] a, double[] b) {
		double dx = b[0] - a[0];
		double dz = b[1] - a[1];
		double t = Math.clamp(((p[0] - a[0]) * dx + (p[1] - a[1]) * dz) / (dx * dx + dz * dz), 0.0, 1.0);
		return Math.hypot(p[0] - a[0] - t * dx, p[1] - a[1] - t * dz);
	}

	/** Slowly off, then at one pace, and gently in. */
	private static double go(double t) {
		double c = Math.clamp(t, 0.0, 1.0);
		double in = 0.22;
		double out = 0.4;
		double pace = 1.0 / (1.0 - in * 0.5 - out * 0.5);
		return c < in ? pace * c * c / (2.0 * in) : c <= 1.0 - out ? pace * (c - in * 0.5) : 1.0 - pace * (1.0 - c) * (1.0 - c) / (2.0 * out);
	}

	private static double fade(double ticks, double half) {
		return Math.exp(-ticks / half);
	}

	private static double smooth(double t) {
		double c = Math.clamp(t, 0.0, 1.0);
		return c * c * (3.0 - 2.0 * c);
	}

	private static double hermite(double t, double p, double a, double q, double b) {
		double t2 = t * t;
		double t3 = t2 * t;
		return (2.0 * t3 - 3.0 * t2 + 1.0) * p + (t3 - 2.0 * t2 + t) * a + (3.0 * t2 - 2.0 * t3) * q + (t3 - t2) * b;
	}

	private static double slope(double t, double p, double a, double q, double b) {
		double t2 = t * t;
		return (6.0 * t2 - 6.0 * t) * p + (3.0 * t2 - 4.0 * t + 1.0) * a + (6.0 * t - 6.0 * t2) * q + (3.0 * t2 - 2.0 * t) * b;
	}
}
