package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Phase 34: whoever walks goes round those who stand in the way, and two who come towards each other give way to their
 * right, so that nobody walks through anybody. Only a way that is there already is bent a little, where the floor beside
 * it allows it; where it ends is never changed.
 */
public final class Passing {
	/** So far from somebody's middle one goes past them. */
	private static final double WIDE = 0.85;
	/** What lies farther ahead is looked at later. */
	private static final double AHEAD = 3.2;
	private static final double NEAR = 48.0;
	private static final int EVERY = 3;
	/** How far one goes aside, the smallest step first, rather to the right (the positive ones). */
	private static final double[] ASIDE = {0.2, -0.2, 0.4, -0.4, 0.6, -0.6, 0.85, -0.85, 1.1, -1.1, 1.4, -1.4};

	private Passing() {
	}

	/** One tick of somebody on their way. */
	static void tick(VoyageSession s, Actor a) {
		if ((s.time() + a.id) % EVERY != 0 || !a.onFoot() || !person(a) || a.distance(s.pos()) > NEAR) {
			return;
		}

		List<Vec3> them = new ArrayList<>();

		for (Actor other : s.actors()) {
			if (other != a && person(other) && other.place.equals(a.place) && Math.abs(other.y - a.y) < 1.5 && Math.hypot(other.x - a.x, other.z - a.z) < AHEAD + WIDE) {
				Vec3 at = where(a, other);

				if (at != null) {
					them.add(at);
				}
			}
		}

		if (!them.isEmpty()) {
			Ways ways = s.ways(a.place);
			a.bend(AHEAD, (from, point, to) -> past(ways, from, point, to, them));
		}
	}

	private static boolean person(Actor a) {
		return !a.hidden && !a.down() && !a.solid && a.height > 1.0F && a.height < 2.6F && a.radius < 0.7F;
	}

	/** Where one has to go round them: where they stand, or where one would meet them. Null: they are no hindrance. */
	private static @Nullable Vec3 where(Actor a, Actor other) {
		if (other.moved < 0.004F) {
			return other.pos();
		}

		double dx = -Math.sin(Math.toRadians(other.yaw));
		double dz = Math.cos(Math.toRadians(other.yaw));

		if (dx * -Math.sin(Math.toRadians(a.yaw)) + dz * Math.cos(Math.toRadians(a.yaw)) > -0.4) {
			return null;
		}

		double share = other.moved / Math.max(0.01, other.moved + a.moved) * Math.hypot(other.x - a.x, other.z - a.z);
		return new Vec3(other.x + dx * share, other.y, other.z + dz * share);
	}

	/** How near the nearest of them is to that point. */
	private static double nearest(List<Vec3> them, double x, double y, double z) {
		double nearest = Double.MAX_VALUE;

		for (Vec3 one : them) {
			if (Math.abs(one.y - y) < 1.3) {
				nearest = Math.min(nearest, Math.hypot(one.x - x, one.z - z));
			}
		}

		return nearest;
	}

	/** That point of a way, moved so far to the side that one touches nobody; where there is no room, as far as it goes. */
	private static Vec3 past(Ways ways, Vec3 from, Vec3 point, Vec3 to, List<Vec3> them) {
		double wx = to.x - from.x;
		double wz = to.z - from.z;
		double length = Math.hypot(wx, wz);
		double best = nearest(them, point.x, point.y, point.z);

		if (length < 1.0E-3 || best >= WIDE - 0.01) {
			return point;
		}

		double rx = -wz / length;
		double rz = wx / length;
		Vec3 found = point;

		for (double by : ASIDE) {
			double x = point.x + rx * by;
			double z = point.z + rz * by;
			double free = Math.min(WIDE, nearest(them, x, point.y, z));

			if (free < best + 0.1) {
				continue;
			}

			// (Room for the shoulder as well, and no bench or crate to climb.)
			double floor = ways.floor(x, point.y, z, 0.3);
			double edge = by + Math.signum(by) * 0.32;

			if (!Double.isNaN(floor) && !Double.isNaN(ways.floor(point.x + rx * edge, point.y, point.z + rz * edge, 0.3))) {
				best = free;
				found = new Vec3(x, floor, z);

				if (free >= WIDE - 0.01) {
					break;
				}
			}
		}

		return found;
	}

	/**
	 * Where somebody who goes along beside another is to be: there, or so far from whoever stands there that they do not
	 * touch; where there is no room for that, right behind the other ({@code behind}: where that one went).
	 */
	public static Vec3 clear(VoyageSession s, Actor a, double x, double y, double z, Vec3 behind) {
		for (Actor other : s.actors()) {
			if (other == a || !person(other) || other.moved >= 0.004F || !other.place.equals(a.place) || Math.abs(other.y - y) > 1.3) {
				continue;
			}

			double dx = x - other.x;
			double dz = z - other.z;
			double d = Math.hypot(dx, dz);

			if (d < WIDE && d > 1.0E-3) {
				double nx = other.x + dx / d * WIDE;
				double nz = other.z + dz / d * WIDE;
				double floor = s.ways(a.place).floor(nx, y, nz, 0.3);
				return Double.isNaN(floor) ? behind : new Vec3(nx, floor, nz);
			}
		}

		return new Vec3(x, y, z);
	}
}
