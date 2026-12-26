package com.phiro.sabercraft.voyage.vehicle;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: a way across the land for speeders: gates in their order ({@code race.<name>.0..n}, or
 * {@code <name>.0..n}), and the smooth line through them, cut into points of about two blocks.
 */
public final class Course {
	/** A gate: the middle of its foot, the way it is driven through. */
	public record Gate(Vec3 at, float yaw) {
	}

	public final String name;
	public final List<Gate> gates;
	/** The line, in the planet's map; and how far along it each gate stands. */
	public final Vec3[] line;
	public final int[] gateAt;
	/** How many rounds it is made of. */
	public final int laps;
	/** Whether it ends at the gate it begins with. */
	public final boolean round;
	private static final double STEP = 2.0;

	private Course(String name, List<Gate> gates) {
		this(name, gates, 1);
	}

	private Course(String name, List<Gate> gates, int laps) {
		this.name = name;
		this.laps = laps;
		this.gates = List.copyOf(gates);
		this.round = gates.size() > 3 && gates.getFirst().at.equals(gates.getLast().at);
		List<Vec3> points = new ArrayList<>();
		this.gateAt = new int[gates.size()];

		for (int i = 0; i < gates.size() - 1; i++) {
			this.gateAt[i] = points.size();
			Vec3 a = gates.get(i > 0 ? i - 1 : this.round ? gates.size() - 2 : 0).at;
			Vec3 b = gates.get(i).at;
			Vec3 c = gates.get(i + 1).at;
			Vec3 d = gates.get(i + 2 < gates.size() ? i + 2 : this.round ? 1 : i + 1).at;
			int n = Math.max(1, (int) Math.round(b.distanceTo(c) / STEP));

			for (int k = 0; k < n; k++) {
				points.add(spline(a, b, c, d, k / (double) n));
			}
		}

		this.gateAt[gates.size() - 1] = points.size();
		points.add(gates.getLast().at);
		this.line = points.toArray(new Vec3[0]);
	}

	/** A course by its name, or null: there are no such marks. The race courses are rounds: they end at the gate they begin with. */
	public static @org.jspecify.annotations.Nullable Course of(String name) {
		List<Gate> gates = new ArrayList<>();
		String prefix = Where.known("race." + name + ".0") ? "race." + name + "." : name + ".";

		for (int i = 0; Where.known(prefix + i); i++) {
			Where at = Where.of(prefix + i);
			gates.add(new Gate(at.at(), at.yaw()));
		}

		if (prefix.startsWith("race.") && gates.size() > 2) {
			gates.add(gates.getFirst());
		}

		return gates.size() < 2 ? null : new Course(name, gates);
	}

	/** A course through points of the map, on the ground (tests; a chase that was not marked out). */
	public static Course through(String name, double... xz) {
		List<Gate> gates = new ArrayList<>();
		OsmaraMap map = OsmaraMap.get();

		for (int i = 0; i + 1 < xz.length; i += 2) {
			Vec3 at = new Vec3(xz[i], map.surface((int) Math.floor(xz[i]), (int) Math.floor(xz[i + 1])) + 1.0, xz[i + 1]);
			Vec3 next = i + 3 < xz.length ? new Vec3(xz[i + 2], at.y, xz[i + 3]) : at.scale(2.0).subtract(new Vec3(xz[i - 2], at.y, xz[i - 1]));
			gates.add(new Gate(at, Where.look(at, next)));
		}

		return new Course(name, gates);
	}

	/** A course through gates that someone set up by hand (their feet, the way one drives through). */
	public static Course through(String name, List<Gate> gates) {
		return new Course(name, gates);
	}

	/** The same way so many times round (its last gate is its first one, or stands close behind it). */
	public Course laps(int times) {
		List<Gate> all = new ArrayList<>(this.gates);

		for (int i = 1; i < times; i++) {
			all.addAll(this.gates.subList(1, this.gates.size()));
		}

		return new Course(this.name, all, times);
	}

	/** The same way under another name: its best time and its ghost are kept apart. */
	public Course named(String other) {
		return new Course(other, this.gates, this.laps);
	}

	private static Vec3 spline(Vec3 a, Vec3 b, Vec3 c, Vec3 d, double t) {
		double t2 = t * t;
		double t3 = t2 * t;
		return b.scale(2.0).add(c.subtract(a).scale(t)).add(a.scale(2.0).subtract(b.scale(5.0)).add(c.scale(4.0)).subtract(d).scale(t2))
				.add(b.scale(3.0).subtract(a).subtract(c.scale(3.0)).add(d).scale(t3)).scale(0.5);
	}

	public int length() {
		return this.line.length - 1;
	}

	/** Blocks from the beginning to a point of the line. */
	public double metres(double at) {
		return at * STEP;
	}

	/** The point of the line that far along (points, with their part). */
	public Vec3 at(double along) {
		double a = Math.clamp(along, 0.0, this.length());
		int i = Math.min(this.length() - 1, (int) a);
		return i < 0 ? this.line[0] : this.line[i].lerp(this.line[i + 1], a - i);
	}

	public float yaw(double along) {
		return Where.look(this.at(along - 0.5), this.at(along + 0.5));
	}

	/** How far along the line someone is who was at {@code before}: never much back, never far ahead at once. */
	public double follow(Vec3 where, double before) {
		int from = Math.max(0, (int) before - 6);
		int to = Math.min(this.length() - 1, (int) before + 14);
		double best = Double.MAX_VALUE;
		double at = before;

		for (int i = from; i <= to; i++) {
			Vec3 a = this.line[i];
			Vec3 b = this.line[i + 1];
			double dx = b.x - a.x;
			double dz = b.z - a.z;
			double l = dx * dx + dz * dz;
			double t = l < 1.0E-6 ? 0.0 : Math.clamp(((where.x - a.x) * dx + (where.z - a.z) * dz) / l, 0.0, 1.0);
			double ex = a.x + dx * t - where.x;
			double ez = a.z + dz * t - where.z;
			double d = ex * ex + ez * ez;

			if (d < best) {
				best = d;
				at = i + t;
			}
		}

		return at;
	}

	/** How sharply the line turns ahead of a point (degrees over about 24 blocks). */
	public double bend(double along) {
		return Math.abs(this.turn(along + 2.0, along + 13.0));
	}

	/** By how many degrees it turns between two points of it, to the right positive. */
	public double turn(double from, double to) {
		return net.minecraft.util.Mth.wrapDegrees(this.yaw(to) - this.yaw(from));
	}
}
