package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: a curve through points at their times, for everything that flies or rides on rails: a
 * ship coming in, a lift, a gull. {@link #at} is where it is, {@link #way} which way it goes.
 *
 * <p>Two kinds: {@link #from} goes from point to point (a cage, a thrown thing, the traffic of the sky),
 * {@link #flight} is how a ship of the story flies: one smooth path through all points, its speed never
 * jumps, never turns back, and at both ends it is in full flight unless it is told to {@link #starts start} or
 * to {@link #stops stop}; the nose lies along the path, and it leans into its turns.
 */
public final class Track {
	private final List<Vec3> points = new ArrayList<>();
	private final List<Float> times = new ArrayList<>();
	private float bank = 1.0F;
	private boolean level;
	/** Somebody goes it on foot: the body turns to where the feet go, and stays upright. */
	private boolean walks;
	/** What carries whoever is on this track, where on it they stand (its own space), and what they look at. */
	private @Nullable Track ship;
	private Vec3 stands = Vec3.ZERO;
	private Vec3 looks = Vec3.ZERO;
	private float tiltFrom = Float.NaN;
	private float tiltTo;
	/** A ship's flight: smooth, see {@link Flying}. */
	private boolean flight;
	private boolean starts;
	private boolean stops;
	/** The yaw it has at its beginning (NaN: as the path goes), and how fast it is there (NaN: as it comes). */
	private double headingFrom = Double.NaN;
	private double headingTo = Double.NaN;
	private double speedFrom = Double.NaN;
	/** What it rises or sinks beside its path: from tick, to tick, by how much. */
	private final List<double[]> lifts = new ArrayList<>();
	/** What throws it about without changing its path: at which tick, yaw, pitch, roll. */
	private final List<double[]> knocks = new ArrayList<>();
	/** Where it swings round while it hovers: from tick, to tick, by how many degrees. */
	private final List<double[]> swings = new ArrayList<>();
	/** From which tick on it turns over and over, and how fast (pitch, roll; degrees a tick). */
	private double @Nullable [] tumble;
	private @Nullable Flying flying;

	private Track() {
	}

	/** Begins at a point. */
	public static Track from(double x, double y, double z) {
		Track track = new Track();
		track.points.add(new Vec3(x, y, z));
		track.times.add(0.0F);
		return track;
	}

	/** Goes with a ship on its flight, standing at a place of its deck (its own space: to its left, up, ahead), and looks at a place of the world all the while. */
	public static Track aboard(Track ship, double x, double y, double z, Vec3 looks) {
		Track track = new Track();
		track.ship = ship;
		track.stands = new Vec3(x, y, z);
		track.looks = looks;
		track.points.add(Vec3.ZERO);
		track.times.add((float) ship.length());
		track.points.set(0, track.at(0.0F));
		return track;
	}

	/** Whether something else moves whoever is on it: the feet rest. */
	public boolean carried() {
		return this.ship != null;
	}

	/** Begins the flight of a ship at a point. */
	public static Track flight(double x, double y, double z) {
		Track track = from(x, y, z);
		track.flight = true;
		return track;
	}

	/** (A flight) it stands at its first point and gathers speed. */
	public Track starts() {
		this.starts = true;
		return this;
	}

	/** (A flight) it brakes and stands at its last point. */
	public Track stops() {
		this.stops = true;
		return this;
	}

	/** (A flight) which way it flies at its first point, and how fast (blocks a tick; NaN: as it comes). */
	public Track heading(double yaw, double speed) {
		this.headingFrom = yaw;
		this.speedFrom = speed;
		return this;
	}

	/** (A flight) which way it flies at its last point. */
	public Track arrives(double yaw) {
		this.headingTo = yaw;
		return this;
	}

	/** (A flight) it rises (or sinks) by so much between two ticks, whatever else it does: off its legs, down onto a pad. */
	public Track lift(int from, int to, double by) {
		this.lifts.add(new double[] {from, Math.max(from + 1, to), by});
		return this;
	}

	/** (A flight) it swings round between two ticks, by so many degrees, whichever way it flies: a ship that comes up nose first and turns its ramp to the edge. */
	public Track swing(int from, int to, double by) {
		this.swings.add(new double[] {from, to, by});
		return this;
	}

	/** At that tick something hits it: it is thrown round by so many degrees, swings back and over, and comes to rest. */
	public Track knock(int at, double yaw, double pitch, double roll) {
		this.knocks.add(new double[] {at, yaw, pitch, roll});
		return this;
	}

	/** From that tick on nobody steers it any more: it turns over and over (degrees a tick). */
	public Track tumble(int from, double pitch, double roll) {
		this.tumble = new double[] {from, pitch, roll};
		return this;
	}

	/** Whether something throws it about on the way ({@link #knock}, {@link #tumble}): it may turn and tip as no pilot would let it. */
	public boolean thrown() {
		return this.tumble != null || !this.knocks.isEmpty();
	}

	/** Whether it is a ship's flight (the nose is where the path says from the first tick on). */
	public boolean smooth() {
		return this.flight;
	}

	/** How long it still flies on, straight ahead, when it has passed its last point and nothing else is to follow (ticks). */
	public int beyond() {
		return this.flight && !this.stops && this.points.size() > 1 ? 1200 : 0;
	}

	/** On to the next point in that many ticks. */
	public Track to(int ticks, double x, double y, double z) {
		this.points.add(new Vec3(x, y, z));
		this.times.add(this.times.getLast() + ticks);
		return this;
	}

	/** Stands still there. */
	public Track rest(int ticks) {
		Vec3 last = this.points.getLast();
		return this.to(ticks, last.x, last.y, last.z);
	}

	/** How far it leans into its turns (0: not at all). */
	public Track bank(double bank) {
		this.bank = (float) bank;
		return this;
	}

	/** Whoever goes it goes on foot: they look and turn where they go, a little ahead of each corner, and stay upright. */
	public Track walks() {
		this.walks = true;
		return this;
	}

	/** It keeps its nose level and its yaw (a lift, a hovering ship). */
	public Track level() {
		this.level = true;
		return this;
	}

	/** It keeps its yaw, and its nose goes from one pitch to another on the way (something huge that rises and then looks down). */
	public Track tilt(double from, double to) {
		this.tiltFrom = (float) from;
		this.tiltTo = (float) to;
		return this;
	}

	public int length() {
		int length = Math.round(this.times.getLast());

		for (double[] lift : this.lifts) {
			length = Math.max(length, (int) Math.ceil(lift[1]));
		}

		return length;
	}

	private Flying flying() {
		if (this.flying == null) {
			this.flying = new Flying(this);
		}

		return this.flying;
	}

	public Vec3 at(float time) {
		if (this.ship != null) {
			double a = Math.toRadians(this.ship.way(time, 0.0F)[0]);
			return this.ship.at(time).add(this.stands.x * Math.cos(a) - this.stands.z * Math.sin(a), this.stands.y, this.stands.x * Math.sin(a) + this.stands.z * Math.cos(a));
		}

		if (this.flight) {
			return this.flying().at(time);
		}

		int last = this.points.size() - 1;

		if (time <= 0.0F || last == 0) {
			return this.points.getFirst();
		}

		if (time >= this.times.get(last)) {
			return this.points.get(last);
		}

		int i = 0;

		while (time > this.times.get(i + 1)) {
			i++;
		}

		Vec3 p1 = this.points.get(i);
		Vec3 p2 = this.points.get(i + 1);

		if (p1.equals(p2)) {
			return p1;
		}

		Vec3 p0 = i > 0 ? this.points.get(i - 1) : p1;
		Vec3 p3 = i + 2 <= last ? this.points.get(i + 2) : p2;
		float t1 = this.times.get(i);
		float t2 = this.times.get(i + 1);
		float t0 = i > 0 ? this.times.get(i - 1) : t1 - (t2 - t1);
		float t3 = i + 2 <= last ? this.times.get(i + 2) : t2 + (t2 - t1);
		// Hermite with the speed at each point from its neighbours (their times may be uneven).
		double span = t2 - t1;
		Vec3 m1 = p2.subtract(p0).scale(span / Math.max(1.0E-3, t2 - t0));
		Vec3 m2 = p3.subtract(p1).scale(span / Math.max(1.0E-3, t3 - t1));

		if (p0.equals(p1)) {
			m1 = i == 0 ? p2.subtract(p1).scale(0.6) : Vec3.ZERO;
		}

		if (p3.equals(p2)) {
			m2 = Vec3.ZERO;
		}

		double u = (time - t1) / span;
		double u2 = u * u;
		double u3 = u2 * u;
		return p1.scale(2 * u3 - 3 * u2 + 1).add(m1.scale(u3 - 2 * u2 + u)).add(p2.scale(-2 * u3 + 3 * u2)).add(m2.scale(u3 - u2));
	}

	/** Yaw, pitch and roll (degrees) at that time. {@code yaw}: the one before, kept while it stands. */
	public float[] way(float time, float yaw) {
		float[] way = this.lies(time, yaw);

		for (double[] swing : this.swings) {
			double u = Math.clamp((time - swing[0]) / (swing[1] - swing[0]), 0.0, 1.0);
			way[0] = Mth.wrapDegrees(way[0] + (float) (swing[2] * u * u * u * (u * (u * 6.0 - 15.0) + 10.0)));
		}

		for (double[] knock : this.knocks) {
			double since = time - knock[0];

			if (since > 0.0) {
				double much = since < 2.5 ? since / 2.5 : Math.exp((2.5 - since) / 15.0) * Math.cos((since - 2.5) * 0.19);
				way[0] = Mth.wrapDegrees(way[0] + (float) (knock[1] * much));
				way[1] += (float) (knock[2] * much);
				way[2] += (float) (knock[3] * much);
			}
		}

		if (this.tumble != null && time > this.tumble[0]) {
			way[1] = Mth.wrapDegrees(way[1] + (float) (this.tumble[1] * (time - this.tumble[0])));
			way[2] = Mth.wrapDegrees(way[2] + (float) (this.tumble[2] * (time - this.tumble[0])));
		}

		return way;
	}

	/** The same without what is done to it. */
	private float[] lies(float time, float yaw) {
		if (this.ship != null) {
			Vec3 to = this.looks.subtract(this.at(time));
			return new float[] {Mth.approachDegrees(yaw, (float) Math.toDegrees(Math.atan2(-to.x, to.z)), 6.0F), 0.0F, 0.0F};
		}

		if (this.walks) {
			Vec3 go = this.at(time + 4.0F).subtract(this.at(time));
			return new float[] {go.horizontalDistanceSqr() < 1.0E-3 ? yaw : Mth.approachDegrees(yaw, (float) Math.toDegrees(Math.atan2(-go.x, go.z)), 11.0F), 0.0F, 0.0F};
		}

		if (!Float.isNaN(this.tiltFrom)) {
			return new float[] {yaw, Mth.lerp((float) Mth.smoothstep(Mth.clamp(time / Math.max(1.0F, this.times.getLast()), 0.0F, 1.0F)), this.tiltFrom, this.tiltTo), 0.0F};
		}

		if (this.flight) {
			return this.flying().way(time, yaw, this.bank, this.level);
		}

		Vec3 move = this.at(time + 1.0F).subtract(this.at(time - 1.0F));

		if (this.level || move.horizontalDistanceSqr() < 1.0E-4) {
			return new float[] {yaw, 0.0F, 0.0F};
		}

		float heading = (float) Math.toDegrees(Math.atan2(-move.x, move.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(move.y, move.horizontalDistance()));
		Vec3 later = this.at(time + 6.0F).subtract(this.at(time + 4.0F));
		float next = later.horizontalDistanceSqr() < 1.0E-4 ? heading : (float) Math.toDegrees(Math.atan2(-later.x, later.z));
		float roll = Mth.clamp(Mth.wrapDegrees(next - heading) * 2.2F * this.bank, -55.0F, 55.0F);
		return new float[] {heading, pitch, roll};
	}

	/**
	 * How a ship flies: a path without corners (a cubic spline over the length between the points: place,
	 * direction and curve are all steady), and a clock that says how far along it the ship is (steady in
	 * place and speed, never backwards).
	 */
	private static final class Flying {
		private static final int CUTS = 48;
		private final Track track;
		/** The points of the path (each one once), and the curve's direction there. */
		private final Vec3[] points;
		private final Vec3[] ways;
		private final double[] spans;
		/** The length of the path up to each cut. */
		private final double[] lengths;
		/** The clock: times, how far, how fast. */
		private final double[] times;
		private final double[] far;
		private final double[] fast;

		Flying(Track track) {
			this.track = track;
			int n = track.points.size();
			List<Vec3> unique = new ArrayList<>();
			int[] index = new int[n];

			for (int i = 0; i < n; i++) {
				if (unique.isEmpty() || unique.getLast().distanceToSqr(track.points.get(i)) > 1.0E-8) {
					unique.add(track.points.get(i));
				}

				index[i] = unique.size() - 1;
			}

			this.points = unique.toArray(Vec3[]::new);
			int legs = this.points.length - 1;
			this.spans = new double[Math.max(1, legs)];

			for (int i = 0; i < legs; i++) {
				this.spans[i] = this.points[i].distanceTo(this.points[i + 1]);
			}

			this.ways = ways(this.points, this.spans, way(track.headingFrom), way(track.headingTo));
			this.lengths = new double[legs * CUTS + 1];

			for (int i = 0; i < legs * CUTS; i++) {
				// (Three points a cut, by Simpson.)
				double h = this.spans[i / CUTS] / CUTS;
				double u = (double) (i % CUTS) / CUTS;
				double a = this.tangent(i / CUTS, u).length();
				double b = this.tangent(i / CUTS, u + 0.5 / CUTS).length();
				double c = this.tangent(i / CUTS, u + 1.0 / CUTS).length();
				this.lengths[i + 1] = this.lengths[i] + h * (a + 4.0 * b + c) / 6.0;
			}

			this.times = new double[n];
			this.far = new double[n];

			for (int i = 0; i < n; i++) {
				this.times[i] = track.times.get(i);
				this.far[i] = this.lengths[index[i] * CUTS];
			}

			this.fast = clock(this.times, this.far, track.starts, track.stops, track.speedFrom);
		}

		private static @Nullable Vec3 way(double yaw) {
			return Double.isNaN(yaw) ? null : new Vec3(-Math.sin(Math.toRadians(yaw)), 0.0, Math.cos(Math.toRadians(yaw)));
		}

		/** The spline's direction at each point (per block of the straight line between them). */
		private static Vec3[] ways(Vec3[] p, double[] h, @Nullable Vec3 first, @Nullable Vec3 last) {
			int n = p.length;
			Vec3[] m = new Vec3[n];

			if (n == 1) {
				m[0] = first == null ? Vec3.ZERO : first;
				return m;
			}

			double[] a = new double[n];
			double[] b = new double[n];
			double[] c = new double[n];
			Vec3[] d = new Vec3[n];

			for (int i = 0; i < n; i++) {
				if (i == 0) {
					// (Straight at a free end, else as it is told.)
					Vec3 leg = p[1].subtract(p[0]).scale(1.0 / h[0]);
					b[0] = first == null ? 2.0 : 1.0;
					c[0] = first == null ? 1.0 : 0.0;
					d[0] = first == null ? leg.scale(3.0) : first.scale(Math.max(0.2, leg.horizontalDistance())).add(0.0, leg.y, 0.0);
				} else if (i == n - 1) {
					Vec3 leg = p[i].subtract(p[i - 1]).scale(1.0 / h[i - 1]);
					a[i] = last == null ? 1.0 : 0.0;
					b[i] = last == null ? 2.0 : 1.0;
					d[i] = last == null ? leg.scale(3.0) : last.scale(Math.max(0.2, leg.horizontalDistance())).add(0.0, leg.y, 0.0);
				} else {
					a[i] = h[i];
					b[i] = 2.0 * (h[i - 1] + h[i]);
					c[i] = h[i - 1];
					d[i] = p[i].subtract(p[i - 1]).scale(3.0 * h[i] / h[i - 1]).add(p[i + 1].subtract(p[i]).scale(3.0 * h[i - 1] / h[i]));
				}
			}

			for (int i = 1; i < n; i++) {
				double k = a[i] / b[i - 1];
				b[i] -= k * c[i - 1];
				d[i] = d[i].subtract(d[i - 1].scale(k));
			}

			m[n - 1] = d[n - 1].scale(1.0 / b[n - 1]);

			for (int i = n - 2; i >= 0; i--) {
				m[i] = d[i].subtract(m[i + 1].scale(c[i])).scale(1.0 / b[i]);
			}

			return m;
		}

		/** How fast it is at each time, so that the way never runs back and the speed is steady. */
		private static double[] clock(double[] t, double[] s, boolean starts, boolean stops, double begin) {
			int n = t.length;
			double[] v = new double[n];

			if (n == 1) {
				return v;
			}

			double[] mean = new double[n - 1];

			for (int i = 0; i + 1 < n; i++) {
				mean[i] = (s[i + 1] - s[i]) / Math.max(1.0E-3, t[i + 1] - t[i]);
			}

			for (int i = 1; i + 1 < n; i++) {
				if (mean[i - 1] <= 0.0 || mean[i] <= 0.0) {
					continue;
				}

				double before = t[i] - t[i - 1];
				double after = t[i + 1] - t[i];
				double w1 = 2.0 * after + before;
				double w2 = after + 2.0 * before;
				v[i] = (w1 + w2) / (w1 / mean[i - 1] + w2 / mean[i]);
			}

			v[0] = starts ? 0.0 : !Double.isNaN(begin) ? Math.min(begin, 2.9 * mean[0]) : n == 2 && stops ? mean[0] * 1.5 : n == 2 ? mean[0] : Mth.clamp(1.5 * mean[0] - 0.5 * v[1], 0.4 * mean[0], 2.0 * mean[0]);
			v[n - 1] = stops ? 0.0 : n == 2 && starts ? mean[0] * 1.5 : n == 2 ? mean[0] : Mth.clamp(1.5 * mean[n - 2] - 0.5 * v[n - 2], 0.4 * mean[n - 2], 2.0 * mean[n - 2]);
			return v;
		}

		private Vec3 tangent(int leg, double u) {
			Vec3 p = this.points[leg];
			Vec3 q = this.points[leg + 1];
			double h = this.spans[leg];
			double u2 = u * u;
			return q.subtract(p).scale((6.0 * u - 6.0 * u2) / h).add(this.ways[leg].scale(3.0 * u2 - 4.0 * u + 1.0)).add(this.ways[leg + 1].scale(3.0 * u2 - 2.0 * u));
		}

		private Vec3 place(int leg, double u) {
			double h = this.spans[leg];
			double u2 = u * u;
			double u3 = u2 * u;
			return this.points[leg].scale(2.0 * u3 - 3.0 * u2 + 1.0).add(this.ways[leg].scale(h * (u3 - 2.0 * u2 + u))).add(this.points[leg + 1].scale(-2.0 * u3 + 3.0 * u2)).add(this.ways[leg + 1].scale(h * (u3 - u2)));
		}

		/** How far along the path at that time. */
		private double far(double time) {
			int n = this.times.length;

			if (time <= this.times[0] || n == 1) {
				return this.far[0];
			}

			if (time >= this.times[n - 1]) {
				return this.far[n - 1];
			}

			int i = 0;

			while (time > this.times[i + 1]) {
				i++;
			}

			double span = this.times[i + 1] - this.times[i];
			double u = (time - this.times[i]) / span;
			double u2 = u * u;
			double u3 = u2 * u;
			return this.far[i] * (2.0 * u3 - 3.0 * u2 + 1.0) + this.fast[i] * span * (u3 - 2.0 * u2 + u) + this.far[i + 1] * (-2.0 * u3 + 3.0 * u2) + this.fast[i + 1] * span * (u3 - u2);
		}

		/** The same, going on before its beginning and after its end as fast as it is there. */
		private double beyond(double time) {
			double end = this.times[this.times.length - 1];
			return this.far(time) + Math.min(0.0, time) * this.fast[0] + Math.max(0.0, time - end) * this.fast[this.fast.length - 1];
		}

		/** Which leg of the path that is, and where on it (0 to 1). */
		private double[] spot(double far) {
			int low = 0;
			int high = this.lengths.length - 1;

			if (high <= 0 || far <= 0.0) {
				return new double[] {0, 0.0};
			}

			if (far >= this.lengths[high]) {
				return new double[] {this.points.length - 2, 1.0};
			}

			while (high - low > 1) {
				int middle = (low + high) / 2;

				if (this.lengths[middle] <= far) {
					low = middle;
				} else {
					high = middle;
				}
			}

			// (Between two cuts by the slope at both, so that its speed is steady there too.)
			int leg = low / CUTS;
			double cut = this.lengths[low + 1] - this.lengths[low];
			double u = (far - this.lengths[low]) / Math.max(1.0E-9, cut);
			double wide = this.spans[leg] / CUTS;
			double a = cut / wide / Math.max(1.0E-6, this.tangent(leg, (double) (low % CUTS) / CUTS).length());
			double b = cut / wide / Math.max(1.0E-6, this.tangent(leg, (double) (low % CUTS + 1) / CUTS).length());
			double u2 = u * u;
			double u3 = u2 * u;
			double on = a * (u3 - 2.0 * u2 + u) - 2.0 * u3 + 3.0 * u2 + b * (u3 - u2);
			return new double[] {leg, (low % CUTS + Mth.clamp(on, 0.0, 1.0)) / CUTS};
		}

		Vec3 at(double time) {
			Vec3 at;

			if (this.points.length == 1) {
				at = this.points[0];
			} else {
				double[] spot = this.spot(this.far(time));
				at = this.place((int) spot[0], spot[1]);
				double over = time - this.times[this.times.length - 1];

				if (over > 0.0 && !this.track.stops) {
					at = at.add(this.tangent((int) spot[0], spot[1]).normalize().scale(over * this.fast[this.fast.length - 1]));
				}
			}

			double up = 0.0;

			for (double[] lift : this.track.lifts) {
				double u = Mth.clamp((time - lift[0]) / (lift[1] - lift[0]), 0.0, 1.0);
				up += lift[2] * u * u * u * (u * (u * 6.0 - 15.0) + 10.0);
			}

			return up == 0.0 ? at : at.add(0.0, up, 0.0);
		}

		/** The way it goes there; where the path is as good as upright: as it went before (or will go). */
		private @Nullable Vec3 going(double far) {
			if (this.points.length == 1) {
				return this.ways[0].horizontalDistanceSqr() > 0.0 ? this.ways[0] : null;
			}

			double all = this.lengths[this.lengths.length - 1];

			for (int side = -1; side <= 1; side += 2) {
				for (int i = 0; i <= 60; i++) {
					double there = far + side * i * all / 60.0;

					if (there < 0.0 || there > all) {
						break;
					}

					double[] spot = this.spot(there);
					Vec3 way = this.tangent((int) spot[0], spot[1]);

					if (way.horizontalDistance() > 0.12 * way.length() && way.length() > 1.0E-6) {
						return way;
					}
				}
			}

			return null;
		}

		private double heading(double time, double yaw) {
			Vec3 way = this.going(this.far(time));
			return way == null ? yaw : Math.toDegrees(Math.atan2(-way.x, way.z));
		}

		float[] way(double time, float yaw, float bank, boolean level) {
			double end = this.times[this.times.length - 1];
			double t = Mth.clamp(time, 0.0, end);
			double heading = this.heading(t, yaw);

			if (level) {
				return new float[] {(float) heading, 0.0F, 0.0F};
			}

			// It leans as fast as it turns, seen over half a second; what lies before its beginning goes on as it begins.
			double sum = 0.0;
			double weights = 0.0;

			for (int i = -3; i <= 3; i++) {
				double a = Mth.clamp(t + i * 3.0 - 2.0, 0.0, end);
				double b = Mth.clamp(t + i * 3.0 + 2.0, 0.0, end);

				if (b - a < 1.0) {
					continue;
				}

				double weight = 4.0 - Math.abs(i);
				sum += weight * Mth.wrapDegrees(this.heading(b, yaw) - this.heading(a, yaw)) / (b - a);
				weights += weight;
			}

			double turn = weights == 0.0 ? 0.0 : sum / weights;
			double speed = (this.far(t + 1.0) - this.far(t - 1.0)) / (t < 1.0 || t > end - 1.0 ? 1.0 : 2.0);
			double roll = 50.0 * Math.tanh(turn * 24.0 * bank * Math.min(1.0, speed / 0.5) / 50.0);
			// The nose along the path where it flies, level where it floats; up a little when it brakes, down when it gains.
			Vec3 way = this.going(this.far(t));
			double nose = way == null ? 0.0 : -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance()));
			double gain = (this.beyond(t + 6.0) - 2.0 * this.far(t) + this.beyond(t - 6.0)) / 36.0;
			double k = Mth.clamp(speed / 0.9, 0.0, 1.0);
			double pitch = Mth.clamp(nose, -50.0, 50.0) * k * k * (3.0 - 2.0 * k) + Mth.clamp(gain * 160.0, -7.0, 7.0) * Mth.smoothstep(Mth.clamp(speed / 0.5, 0.0, 1.0));
			return new float[] {(float) heading, (float) pitch, (float) roll};
		}
	}
}
