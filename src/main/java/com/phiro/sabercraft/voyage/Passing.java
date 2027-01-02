package com.phiro.sabercraft.voyage;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Phase 34: whoever walks goes round those who stand in the way, and two who come towards each other give way to their
 * right, so that nobody walks through anybody. Where somebody would come too near, their step goes along a circle round
 * the other instead; their way and where it ends stay as they are. Where there is no room for that they go on as before.
 * Of two whose ways cross one waits a moment.
 */
public final class Passing {
	/** So far from somebody's middle one goes past them, and past somebody who comes towards one. */
	private static final double WIDE = 0.85;
	private static final double MEETS = 0.7;
	/** So far off nobody sees it. */
	private static final double NEAR = 64.0;
	/** Where somebody else has one's place, one stops so far before it. */
	private static final double BEFORE = 0.95;
	/** A point of the way is passed when one has been so near to it, on the way round somebody. */
	private static final double BESIDE = 1.1;
	/** From so far off one sees that it is taken, and looks for another beside it. */
	private static final double SEES = 2.4;
	/** After so many ticks of going round (three close together, a dead end) one goes straight on. */
	private static final int PATIENCE = 70;
	/** And after so many blocks, if it is somebody who stands there: that is once round half of them, and on. Where that was not enough they stand in the only way there is. */
	private static final double HALFWAY = 3.6;
	/** For at least so many ticks, then. */
	private static final int STRAIGHT = 30;
	/** Shoulder to shoulder: so near one squeezes past somebody then, and only where that does not help either one goes on regardless. */
	private static final double SQUEEZE = 0.52;
	private static final int SQUEEZES = 60;
	/** So often (ticks) it is looked whether whoever is on their way gets on at all. */
	private static final int HOLDS = 10;
	/** Found so often in a row not to get on: one squeezes past, though one of them was asked to make room. */
	private static final int TIGHT = 3;
	/** Not even where that does not help either does one go nearer than this, for as long as one squeezes: sideways, then. */
	private static final double THIN = 0.34;
	/** So near two whose ways cross do not come: one of them waits. */
	private static final double CROSSES = 0.62;
	/** Not even who may go first comes so near to somebody who does not see them. */
	private static final double CLOSE = 0.5;
	/** So many ticks somebody waits for others to cross at most: an old man with a stick needs them. */
	private static final int WAITS = 40;
	/** After so many whoever only stands about there is asked to make room, see {@link Room}. */
	private static final int ASKS = 14;

	private Passing() {
	}

	/** Somebody has gone one tick of their way on foot: {@code from} there, looking there. */
	static void walked(VoyageSession s, Actor a, Vec3 from, float yaw) {
		Vec3 end = a.goal();

		if (end == null || !person(a) || s.seenFrom(a) > NEAR) {
			return;
		}

		if (a.distance(end) < SEES && s.room.taken(a, end)) {
			// (Somebody stands where they wanted to: beside them, then, or where they are by now.)
			Vec3 other = s.room.free(a, end);

			if (other != null) {
				a.endAt(other);
				end = other;
			} else if (a.distance(end) < BEFORE) {
				a.arriveHere();
				return;
			}
		}

		// (What lies in somebody's place is left out: the next point is behind them. But only once one can go straight on to
		// that from here, or they would cut the corner through what they had gone round.)
		Vec3 last = end;
		Vec3 now = a.pos();
		Ways ways = s.ways(a.place);

		// (And whoever had to go round somebody does not turn back for a point they have just been led past.)
		if (a.leaveOut((point, after) -> (a.round > 0 && Math.hypot(point.x - now.x, point.z - now.z) < BESIDE || taken(s, a, point, last)) && ways.straight(now, after))) {
			// (Without those points on the straight line that lie in somebody's place again: they would never be reached.)
			a.lead(ways.follow(now, a.next()).stream().filter(point -> !taken(s, a, point, last) || point.equals(a.next())).toList());
		}

		Vec3 slid = slide(s, a, from, now, a.next(), end);

		if (slid != now) {
			a.x = slid.x;
			a.y = slid.y;
			a.z = slid.z;
			a.moved = (float) Math.hypot(slid.x - from.x, slid.z - from.z);

			if (a.moved > 0.01F) {
				a.yaw = Mth.approachDegrees(yaw, (float) Math.toDegrees(Math.atan2(from.x - slid.x, slid.z - from.z)), 16.0F);
			}
		}

		if (a.quest.isEmpty()) {
			elbows(s, a, from, end);
		}
	}

	/** Two of whom neither has made way in time (they came round a corner, one leads a child by the hand) go apart while they go on. */
	private static void elbows(VoyageSession s, Actor a, Vec3 from, Vec3 end) {
		double gx = a.x - from.x;
		double gz = a.z - from.z;
		double step = Math.hypot(gx, gz);

		if (step < 0.01) {
			return;
		}

		for (Actor other : s.actors()) {
			if (other == a || !person(other) || !other.place.equals(a.place) || Math.abs(other.y - a.y) > 1.3 || Room.near(a, other) || goal(other, end)) {
				continue;
			}

			double x = a.x - other.x;
			double z = a.z - other.z;
			double far = Math.hypot(x, z);
			double wide = room(other.pos(), SQUEEZE + 0.04, end);

			if (far >= wide) {
				continue;
			}

			// (Only to the side: nobody is held up by this.)
			double side = (z * gx - x * gz) / step;
			double push = Math.min(0.045, wide - far) * (Math.abs(side) > 0.02 ? Math.signum(side) : a.id > other.id ? 1.0 : -1.0);
			double nx = a.x - gz / step * push;
			double nz = a.z + gx / step * push;
			Ways ways = s.ways(a.place);
			double floor = ways.ground(nx, a.y, nz, 0.3);

			if (!Double.isNaN(floor) && !ways.touches(nx, floor, nz)) {
				a.x = nx;
				a.z = nz;
				return;
			}
		}
	}

	/** Whether somebody stands in that point of a way. */
	private static boolean taken(VoyageSession s, Actor a, Vec3 point, Vec3 end) {
		for (Actor other : s.actors()) {
			if (hinders(a, other) && !goal(other, end) && other.moved < 0.004F && Math.abs(other.y - point.y) < 1.3 && Math.hypot(other.x - point.x, other.z - point.z) < room(other.pos(), WIDE, end)) {
				return true;
			}
		}

		// (The player is somebody, too: a point of the way they stand in is never reached.)
		Vec3 me = s.pos();
		return s.film == null && a.place.equals(s.place()) && Math.abs(me.y - point.y) < 1.3 && Math.hypot(me.x - point.x, me.z - point.z) < room(me, WIDE, end);
	}

	private static boolean person(Actor a) {
		return !a.hidden && !a.down() && !a.solid && (a.height > 1.0F || a.height > 0.42F && Folk.droid(a.look)) && a.height < 2.6F && a.radius < 0.7F;
	}

	private static boolean hinders(Actor a, Actor other) {
		if (other == a || !person(other) || !other.place.equals(a.place) || Math.abs(other.y - a.y) > 1.3) {
			return false;
		}

		if (other.moved < 0.004F) {
			return true;
		}

		// (Whoever only crosses the way is gone in a moment. One goes past the slower one, and of two who are as fast one keeps
		// beside the other: never both round each other.)
		double along = Math.cos(Math.toRadians(other.yaw - a.yaw));
		return along < -0.4 || along > 0.6 && (other.speed() < a.speed() - 1.0E-4F || other.speed() < a.speed() + 1.0E-4F && other.id < a.id);
	}

	/** Whether somebody else is just crossing their way so close before them that they had better wait a moment. */
	private static boolean yields(VoyageSession s, Actor a, Vec3 from, Vec3 next) {
		if (s.film != null && !a.quest.isEmpty()) {
			return false;
		}

		for (Actor other : s.actors()) {
			if (other == a || other.moved < 0.004F || !person(other) || !other.place.equals(a.place) || Math.abs(other.y - a.y) > 1.3 || Room.near(a, other) || hinders(a, other)) {
				continue;
			}

			double far = Math.hypot(next.x - other.x, next.z - other.z);

			// (One of the two waits, the other goes on; whoever has stopped holds nobody up.)
			if (far < (other.id > a.id ? CLOSE : CROSSES) && far < Math.hypot(from.x - other.x, from.z - other.z)) {
				return true;
			}
		}

		return false;
	}

	/** Whether that is a thing one goes to: the stool one is to sit on is not gone round. */
	private static boolean goal(Actor other, Vec3 end) {
		return !Room.body(other) && Math.hypot(end.x - other.x, end.z - other.z) < 0.45;
	}

	/** How far one stays away from them: less, where one is to stand nearer to them than that. */
	private static double room(Vec3 other, double wide, Vec3 end) {
		return Math.min(wide, Math.max(0.3, Math.hypot(end.x - other.x, end.z - other.z) - 0.02));
	}

	/**
	 * Where a step from one point to the next leads: there, or round those who are in the way. {@code to}: where one goes to
	 * with it, {@code end}: where one is to stand at last.
	 */
	public static Vec3 slide(VoyageSession s, Actor a, Vec3 from, Vec3 next, Vec3 to, Vec3 end) {
		double step = Math.hypot(next.x - from.x, next.z - from.z);
		Vec3 now = next;

		if (step < 1.0E-3 || step > 1.0) {
			return next;
		}

		paces(a, from, step);

		if (a.round > PATIENCE) {
			// (Straight on for a while, and until they are out of it: else two who are both on their way turn round each other for good.)
			a.round = a.round < PATIENCE + STRAIGHT || taken(s, a, from, end) ? a.round + 1 : 0;
			return a.round > PATIENCE + SQUEEZES ? next : squeeze(s, a, from, next, to, end, step);
		}

		if (a.yielded < WAITS && yields(s, a, from, next)) {
			a.yielded++;
			a.paced = 0;
			return from;
		}

		a.yielded = Math.max(0, a.yielded - 1);
		boolean asked = false;
		boolean stands = false;

		for (Actor other : s.actors()) {
			if (!hinders(a, other) || goal(other, end)) {
				continue;
			}

			double wide = room(other.pos(), other.moved < 0.004F ? WIDE : MEETS, end);

			if (Math.hypot(now.x - other.x, now.z - other.z) >= wide) {
				continue;
			}

			if ((a.urges || a.round > ASKS && a.round % 12 == 0) && other.moved < 0.004F && s.room.asks(other, a, to)) {
				// (Past them there is no way: they make room.)
				a.round = Math.clamp((int) (HALFWAY / step) - 24, 1, Math.max(1, Math.min(a.round, PATIENCE - 24)));
				asked = true;
			}

			now = round(s, a, from, now, to, other.x, other.z, wide, step);
			stands |= now != next && other.moved < 0.004F;
		}

		Vec3 me = s.pos();
		double wide = room(me, WIDE, end);

		if (s.film == null && a.place.equals(s.place()) && Math.abs(me.y - a.y) < 1.3 && Math.hypot(now.x - me.x, now.z - me.z) < wide) {
			now = round(s, a, from, now, to, me.x, me.z, wide, step);
		}

		a.round = now == next ? Math.max(0, a.round - 1) : a.round + 1;

		if (a.round == 0) {
			a.goesBy = 0;
		}

		if (stands && !asked && a.round > HALFWAY / step) {
			a.round = PATIENCE + 1;
		}

		if (a.urges && now != next) {
			// (To and fro between two, before a gap too narrow for this: that is no going round, it is walking on the spot. Straight on, then.)
			a.round = asked && a.stuck < TIGHT ? a.round : PATIENCE + 1;
			a.urges = false;
		}

		return now;
	}

	/**
	 * Looks whether somebody gets on: by where they are, never by how long they have been going round. (Between two who stand
	 * close together every other step is one round somebody, and the next is not.)
	 */
	private static void paces(Actor a, Vec3 from, double step) {
		if (a.paced++ % HOLDS != 0) {
			return;
		}

		if (a.paced > 1) {
			a.urges = Math.hypot(from.x - a.pacedX, from.z - a.pacedZ) < step * HOLDS * 0.3;
			a.stuck = a.urges ? a.stuck + 1 : 0;
		}

		a.pacedX = from.x;
		a.pacedZ = from.z;
	}

	/** Straight on, but between those who stand there and not through them. */
	private static Vec3 squeeze(VoyageSession s, Actor a, Vec3 from, Vec3 next, Vec3 to, Vec3 end, double step) {
		Vec3 now = next;

		for (Actor other : s.actors()) {
			if (other.moved < 0.004F && hinders(a, other) && !goal(other, end)) {
				// (The longer it does not help, the nearer: between two who stand there it is the middle, and never one of them.)
				double wide = room(other.pos(), Math.max(THIN, SQUEEZE - 0.07 * a.stuck), end);

				if (Math.hypot(now.x - other.x, now.z - other.z) < wide) {
					now = round(s, a, from, now, to, other.x, other.z, wide, step);

					if (a.urges) {
						s.room.asks(other, a, to);
					}
				}
			}
		}

		a.urges &= now == next;
		return now;
	}

	/** One step along the circle round somebody who stands at {@code ox}, {@code oz}; {@code now} where there is no room for that. */
	private static Vec3 round(VoyageSession s, Actor a, Vec3 from, Vec3 now, Vec3 to, double ox, double oz, double wide, double step) {
		double nx = from.x - ox;
		double nz = from.z - oz;
		double d = Math.hypot(nx, nz);

		if (d < 1.0E-3) {
			return now;
		}

		nx /= d;
		nz /= d;
		double gx = to.x - from.x;
		double gz = to.z - from.z;
		double length = Math.max(1.0E-3, Math.hypot(gx, gz));

		// (Already on the way out.)
		if ((gx * nx + gz * nz) / length > 0.2) {
			return now;
		}

		// Along the circle, to the side that is nearer to where one goes; straight ahead of them, to one's own right.
		double side = (gx * -nz + gz * nx) / length;

		// (Once chosen it stays the same side: where there is no room on one of them they would turn round at every step.)
		int first = a.goesBy != 0 ? a.goesBy : side > 0.08 ? 1 : -1;
		Ways ways = s.ways(a.place);

		// (Rather to the side where nothing else stands, no crate and no rail; where there is something on both, along the nearer one.)
		for (int i = 0; i < 4; i++) {
			int turn = i % 2 == 0 ? first : -first;
			double ring = Math.max(d, Math.min(wide, d + 0.05));
			double x = nx * ring - nz * turn * step;
			double z = nz * ring + nx * turn * step;
			double l = Math.hypot(x, z);
			x = ox + x / l * ring;
			z = oz + z / l * ring;
			double floor = ways.ground(x, from.y, z, 0.62);

			if (!Double.isNaN(floor) && (i > 1 || !ways.touches(x, floor, z))) {
				a.goesBy = turn;
				return new Vec3(x, from.y + Mth.clamp(floor - from.y, -0.25, 0.2), z);
			}
		}

		return now;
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

			if (Math.hypot(x - other.x, z - other.z) < WIDE) {
				return beside(s, a, x, y, z, other.pos(), behind);
			}
		}

		// (The same for the player: whoever is led by the hand past them does not walk through them.)
		Vec3 me = s.pos();
		boolean there = s.on(a.place) && !Vehicles.riding(s) && Math.abs(me.y - y) < 1.3 && Math.hypot(x - me.x, z - me.z) < WIDE;
		return there ? beside(s, a, x, y, z, me, behind) : new Vec3(x, y, z);
	}

	private static Vec3 beside(VoyageSession s, Actor a, double x, double y, double z, Vec3 other, Vec3 behind) {
		double dx = x - other.x;
		double dz = z - other.z;
		double d = Math.hypot(dx, dz);

		if (d < 1.0E-3) {
			return behind;
		}

		double nx = other.x + dx / d * WIDE;
		double nz = other.z + dz / d * WIDE;
		Ways ways = s.ways(a.place);
		double floor = ways.ground(nx, y, nz, 0.3);
		return Double.isNaN(floor) || ways.touches(nx, floor, nz) ? behind : new Vec3(nx, floor, nz);
	}
}
