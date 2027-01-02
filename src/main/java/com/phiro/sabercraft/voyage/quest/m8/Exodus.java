package com.phiro.sabercraft.voyage.quest.m8;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: many who run the same way at the same time, through gaps in which there is room for one. Everybody has a way of
 * their own, found as a whole before they start; whoever has less of it left goes first where two want the same place, and the
 * other slows down behind them or stands and waits. So nobody runs into anybody, nobody runs on the spot, and since the first
 * of them never has to wait for the others, the last one arrives as well.
 */
final class Exodus {
	/** So much room (blocks) is kept to whoever goes ahead: running, and at the least. */
	private static final double BEHIND = 1.45;
	private static final double LEAST = 0.85;
	/** So long somebody who does not move (the player, a guard) is waited for before one goes round them. */
	private static final int PATIENCE = 12;

	private static final class One {
		final String key;
		final List<Vec3> points;
		final double[] at;
		final double pace;
		double along;
		double speed;
		/** Beside its line, when somebody stands on it. */
		double aside;
		double wants;
		int stands;

		One(String key, List<Vec3> points, double pace) {
			this.key = key;
			this.points = points;
			this.pace = pace;
			this.at = new double[points.size()];

			for (int i = 1; i < this.at.length; i++) {
				this.at[i] = this.at[i - 1] + points.get(i - 1).distanceTo(points.get(i));
			}
		}

		double left() {
			return this.at[this.at.length - 1] - this.along;
		}

		Vec3 point(double along) {
			for (int i = 1; i < this.at.length; i++) {
				if (this.at[i] >= along) {
					return this.points.get(i - 1).lerp(this.points.get(i), Mth.clamp((along - this.at[i - 1]) / Math.max(1.0E-4, this.at[i] - this.at[i - 1]), 0.0, 1.0));
				}
			}

			return this.points.getLast();
		}
	}

	private static final class All {
		final List<One> ones = new ArrayList<>();
	}

	private Exodus() {
	}

	/** Whether somebody still runs. */
	static boolean runs(VoyageSession s) {
		return !s.data(All.class, All::new).ones.isEmpty();
	}

	/** From where they are along those places; at the last one they are gone (it is behind a door). {@code speed}: blocks a second. */
	static void go(VoyageSession s, Actor who, List<Where> way, double speed) {
		Ways ways = s.ways(Where.PLANET);
		List<Vec3> points = new ArrayList<>();
		Vec3 from = who.pos();
		points.add(from);

		for (Where where : way) {
			Vec3 to = where.at();
			List<Vec3> found = ways.loaded(from.x, from.z) && ways.loaded(to.x, to.z) ? ways.find(from, to, 24000) : null;

			for (Vec3 point : found == null ? List.of(to) : found) {
				if (points.getLast().distanceTo(point) > 0.05) {
					points.add(point);
				}
			}

			from = points.getLast();
		}

		All all = s.data(All.class, All::new);
		all.ones.removeIf(one -> one.key.equals(who.key));
		who.stop();
		who.pose = Actor.Pose.STAND;
		who.act("");
		who.attentive = false;
		all.ones.add(new One(who.key, points, speed / 20.0));
	}

	static void tick(VoyageSession s) {
		List<One> ones = s.data(All.class, All::new).ones;

		if (ones.isEmpty()) {
			return;
		}

		ones.sort(Comparator.comparingDouble(One::left));

		for (int i = 0; i < ones.size(); i++) {
			One one = ones.get(i);
			Actor a = s.actor(one.key);

			if (a == null || a.down()) {
				ones.remove(i--);
				continue;
			}

			step(s, one, a, ones.subList(0, i));

			if (one.left() < 0.05) {
				s.dismiss(one.key);
				ones.remove(i--);
			}
		}
	}

	private static void step(VoyageSession s, One one, Actor a, List<One> before) {
		Vec3 here = one.point(one.along);
		Vec3 ahead = one.point(one.along + 0.9);
		double dx = ahead.x - here.x;
		double dz = ahead.z - here.z;
		double length = Math.max(1.0E-4, Math.hypot(dx, dz));
		dx /= length;
		dz /= length;
		double goal = one.pace;

		// Whoever goes first in the same direction: as fast as they are, a stride behind.
		for (One other : before) {
			Actor b = s.actor(other.key);

			if (b != null) {
				goal = Math.min(goal, room(a, b.pos(), dx, dz, other.speed, one.pace));
			}
		}

		// Whoever does not run with them: wait a moment, then round them.
		Vec3 wall = null;

		if (s.on(a.place)) {
			wall = nearer(a, s.pos(), wall, dx, dz);
		}

		for (Actor b : s.actors()) {
			if (b != a && !b.hidden && !b.down() && !b.solid && b.radius > 0.1F && b.radius < 1.0F && b.height > 0.7F && b.place.equals(a.place) && Math.abs(b.y - a.y) < 1.5 && one(before, b.key) == null && !runs(s, b.key)) {
				wall = nearer(a, b.pos(), wall, dx, dz);
			}
		}

		if (wall == null) {
			one.stands = 0;
			one.wants = 0.0;
		} else {
			one.stands++;

			if (one.wants == 0.0) {
				one.wants = side(s, a, wall, dx, dz);
			}

			if (one.stands < PATIENCE || one.wants == 0.0 && one.stands < PATIENCE * 6) {
				goal = Math.min(goal, room(a, wall, dx, dz, 0.0, one.pace));
			}
		}

		one.speed = goal < one.speed ? Math.max(goal, one.speed - 0.05) : Math.min(goal, one.speed + 0.02);

		if (one.speed < 0.015) {
			one.speed = 0.0;
		}

		one.along += one.speed;
		one.aside = Mth.approach((float) one.aside, (float) one.wants, (float) Math.min(0.09, one.speed * 0.7));
		Vec3 at = one.point(one.along);
		double x = at.x - dz * one.aside;
		double z = at.z + dx * one.aside;
		Ways ways = s.ways(Where.PLANET);
		double floor = ways.ground(x, a.y, z, 0.62);
		floor = Double.isNaN(floor) ? ways.ground(x, at.y, z, 1.1) : floor;
		double y = Double.isNaN(floor) ? at.y : floor;
		double moved = Math.hypot(x - a.x, z - a.z);

		if (moved > 0.004) {
			a.yaw = Mth.approachDegrees(a.yaw, (float) Math.toDegrees(Math.atan2(-(x - a.x), z - a.z)), 15.0F);
			a.headYaw = Mth.approachDegrees(a.headYaw, a.yaw, 15.0F);
		}

		a.x = x;
		a.y += Mth.clamp(y - a.y, -0.16, 0.14);
		a.z = z;
		a.driven = (float) moved;
		// Whoever has to wait stands there out of breath, and looks where it is stuck.
		a.act(one.speed > 0.0 ? "" : a.id % 3 == 0 ? "clutch" : a.id % 3 == 1 ? "beckon" : "lookout");
	}

	/** How fast one may go on towards somebody who goes that fast. */
	private static double room(Actor a, Vec3 other, double dx, double dz, double theirs, double pace) {
		double ox = other.x - a.x;
		double oz = other.z - a.z;
		double far = Math.hypot(ox, oz);

		if (far > 2.6 || Math.abs(other.y - a.y) > 1.6 || ox * dx + oz * dz < 0.15 * far || Math.abs(ox * dz - oz * dx) > 0.75) {
			return pace;
		}

		return far < LEAST ? 0.0 : far < BEHIND ? Math.min(pace, theirs * (far - LEAST) / (BEHIND - LEAST)) : Math.min(pace, theirs + (far - BEHIND) * 0.12);
	}

	private static @Nullable Vec3 nearer(Actor a, Vec3 other, @Nullable Vec3 known, double dx, double dz) {
		double ox = other.x - a.x;
		double oz = other.z - a.z;
		double far = Math.hypot(ox, oz);

		if (far > 1.9 || Math.abs(other.y - a.y) > 1.5 || ox * dx + oz * dz < 0.0 || Math.abs(ox * dz - oz * dx) > 0.7) {
			return known;
		}

		return known == null || known.distanceToSqr(a.pos()) > far * far ? other : known;
	}

	/** To which side there is room to pass somebody: 0 to neither. */
	private static double side(VoyageSession s, Actor a, Vec3 other, double dx, double dz) {
		Ways ways = s.ways(Where.PLANET);
		// (On the side one is on already, if there is room.)
		double on = (other.x - a.x) * -dz + (other.z - a.z) * dx > 0.0 ? -1.0 : 1.0;

		for (double side : new double[] {on, -on}) {
			Vec3 beside = new Vec3(other.x - dz * side * 0.9, a.y, other.z + dx * side * 0.9);

			if (!Double.isNaN(ways.ground(beside.x, beside.y, beside.z, 0.7)) && ways.straight(a.pos(), beside)) {
				return side * 0.9;
			}
		}

		return 0.0;
	}

	private static @Nullable One one(List<One> ones, String key) {
		for (One one : ones) {
			if (one.key.equals(key)) {
				return one;
			}
		}

		return null;
	}

	private static boolean runs(VoyageSession s, String key) {
		return one(s.data(All.class, All::new).ones, key) != null;
	}
}
