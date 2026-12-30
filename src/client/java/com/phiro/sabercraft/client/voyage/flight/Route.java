package com.phiro.sabercraft.client.voyage.flight;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.joml.Vector3f;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;

/**
 * Phase 34: a way through the inside of something large: the wrecks of three star destroyers or the shafts of the
 * relay. A line with a wall round it, ribs, beams across, doors that slide and rings that close; it knows
 * how it is drawn and what a ship in it touches. Places on it: how far along (blocks), to the left and up.
 */
final class Route {
	static final double STEP = 5.0;
	static final int SIDES = 12;

	enum Style {
		WRECK, STATION, CAVE
	}

	/** STILL: it stays; SWING: to and fro; WIRE: it is live and then not; DROP: it comes down before one. */
	enum Move {
		STILL, SWING, WIRE, DROP
	}

	/**
	 * Beams across: at a place along, their direction (radians), their distance from the middle, half their
	 * thickness; much: how far it swings or falls, period and phase: how fast and when.
	 */
	record Bar(double along, float angle, float off, float half, Move move, float much, float period, float phase) {
		Bar(double along, float angle, float off, float half) {
			this(along, angle, off, half, Move.STILL, 0.0F, 1.0F, 0.0F);
		}
	}

	/** Two plates that slide together and apart: the gap between them goes from least to most. */
	record Gate(double along, float angle, float least, float most, float period, float phase) {
		float gap(double time) {
			if (this.period < 0.0F) {
				// The way out: shut until something is done.
				return this.least + (this.most - this.least) * (float) time;
			}

			double t = 0.5 + 0.5 * Math.sin((time / this.period + this.phase) * Math.PI * 2.0);
			// (It rests open for a while.)
			return (float) (this.least + (this.most - this.least) * Mth.clamp(t * 1.5, 0.0, 1.0));
		}
	}

	/** From one ring to another, from one side on so many, so deep; bay: what lies behind is a hangar. */
	record Gash(int from, int to, int side, int sides, float deep, boolean bay) {
		boolean has(int ring, int s) {
			return ring >= this.from && ring < this.to && Math.floorMod(s - this.side, SIDES) < this.sides;
		}
	}

	/** Where something is on the way. */
	record Place(double along, double left, double up) {
		double out() {
			return Math.hypot(this.left, this.up);
		}
	}

	final Style style;
	final int rings;
	final Vec3[] at;
	final Vec3[] way;
	final Vec3[] left;
	final Vec3[] up;
	final float[] wide;
	/** The share of the wall that is gone at each ring (0..1). */
	private final float[] torn;
	/** How wide the wall is open to the sky above (0..1). */
	private final float[] open;
	/** The falling ones that have begun, and when. */
	private final java.util.Map<Bar, Double> began = new java.util.HashMap<>();
	/** All its lamps are out. */
	boolean dark;
	final List<Bar> bars = new ArrayList<>();
	final List<Gate> gates = new ArrayList<>();
	/** Where the wall is ripped away on purpose and one looks into the ship. */
	final List<Gash> gashes = new ArrayList<>();
	/** How far the way out (a gate with a negative period) is open: 0..1. */
	float exit;
	/** A way past everything: left and up at each ring. */
	private double[][] lane;
	/** Places on the wall that burn or spark. */
	final List<Vec3> fires = new ArrayList<>();
	private final int seed;

	/** points: x, y, z, radius, how torn (0..1; 1: nothing there, open space) and how open above (0..1) of each point of the line. */
	Route(Style style, int seed, double[][] points) {
		this.style = style;
		this.seed = seed;
		List<Vec3> line = new ArrayList<>();
		List<float[]> values = new ArrayList<>();

		for (int i = 0; i + 1 < points.length; i++) {
			double[] p0 = points[Math.max(0, i - 1)];
			double[] p1 = points[i];
			double[] p2 = points[i + 1];
			double[] p3 = points[Math.min(points.length - 1, i + 2)];
			double length = Math.sqrt(sq(p2[0] - p1[0]) + sq(p2[1] - p1[1]) + sq(p2[2] - p1[2]));
			int parts = Math.max(1, (int) Math.round(length / (STEP * 0.25)));

			for (int k = 0; k < parts; k++) {
				double t = k / (double) parts;
				line.add(new Vec3(spline(p0[0], p1[0], p2[0], p3[0], t), spline(p0[1], p1[1], p2[1], p3[1], t), spline(p0[2], p1[2], p2[2], p3[2], t)));
				float o1 = p1.length > 5 ? (float) p1[5] : 0.0F;
				float o2 = p2.length > 5 ? (float) p2[5] : 0.0F;
				values.add(new float[] {(float) Mth.lerp(t * t * (3.0 - 2.0 * t), p1[3], p2[3]), (float) Mth.lerp(t, p1[4], p2[4]), Mth.lerp((float) t, o1, o2)});
			}
		}

		// The same step everywhere.
		List<Vec3> even = new ArrayList<>();
		List<float[]> with = new ArrayList<>();
		double left = 0.0;

		for (int i = 0; i + 1 < line.size(); i++) {
			double length = line.get(i).distanceTo(line.get(i + 1));

			while (left < length) {
				even.add(line.get(i).lerp(line.get(i + 1), left / length));
				with.add(values.get(i));
				left += STEP;
			}

			left -= length;
		}

		this.rings = even.size();
		this.at = even.toArray(new Vec3[0]);
		this.way = new Vec3[this.rings];
		this.left = new Vec3[this.rings];
		this.up = new Vec3[this.rings];
		this.wide = new float[this.rings];
		this.torn = new float[this.rings];
		this.open = new float[this.rings];

		for (int i = 0; i < this.rings; i++) {
			this.way[i] = this.at[Math.min(this.rings - 1, i + 1)].subtract(this.at[Math.max(0, i - 1)]).normalize();
			// (Left: x for one who looks to +z.)
			this.left[i] = new Vec3(0.0, 1.0, 0.0).cross(this.way[i]).normalize();
			this.up[i] = this.way[i].cross(this.left[i]);
			this.wide[i] = with.get(i)[0];
			this.torn[i] = with.get(i)[1];
			this.open[i] = with.get(i)[2];
		}
	}

	private static double sq(double v) {
		return v * v;
	}

	private static double spline(double p0, double p1, double p2, double p3, double t) {
		return 0.5 * (2.0 * p1 + (p2 - p0) * t + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * t * t + (3.0 * p1 - p0 - 3.0 * p2 + p3) * t * t * t);
	}

	double length() {
		return (this.rings - 1) * STEP;
	}

	Vec3 at(double along) {
		double i = Mth.clamp(along / STEP, 0.0, this.rings - 1.001);
		int k = (int) i;
		return this.at[k].lerp(this.at[k + 1], i - k);
	}

	Vec3 way(double along) {
		double i = Mth.clamp(along / STEP, 0.0, this.rings - 1.001);
		int k = (int) i;
		return this.way[k].lerp(this.way[k + 1], i - k).normalize();
	}

	float wide(double along) {
		double i = Mth.clamp(along / STEP, 0.0, this.rings - 1.001);
		int k = (int) i;
		return (float) Mth.lerp(i - k, this.wide[k], this.wide[k + 1]);
	}

	Vec3 at(double along, double left, double up) {
		// (Between two rings the frame turns gently, or whatever flies by it would twitch.)
		double i = Mth.clamp(along / STEP, 0.0, this.rings - 1.001);
		int k = (int) i;
		return this.at(along).add(this.left[k].lerp(this.left[k + 1], i - k).normalize().scale(left)).add(this.up[k].lerp(this.up[k + 1], i - k).normalize().scale(up));
	}

	/** Where a point is on the way, sought near a place it was at before. */
	Place place(Vec3 p, double before) {
		int from = (int) Mth.clamp(before / STEP - 4, 0, this.rings - 2);
		int to = (int) Mth.clamp(before / STEP + 7, 1, this.rings - 1);
		double best = Double.MAX_VALUE;
		double along = before;

		for (int i = from; i < to; i++) {
			Vec3 a = this.at[i];
			Vec3 ab = this.at[i + 1].subtract(a);
			double t = Mth.clamp(p.subtract(a).dot(ab) / ab.lengthSqr(), 0.0, 1.0);
			double d = a.add(ab.scale(t)).distanceToSqr(p);

			if (d < best) {
				best = d;
				along = (i + t) * STEP;
			}
		}

		int k = (int) Mth.clamp(Math.round(along / STEP), 0, this.rings - 1);
		Vec3 off = p.subtract(this.at(along));
		return new Place(along, off.dot(this.left[k]), off.dot(this.up[k]));
	}

	/** Rips the wall open: places on the line by their z. */
	void gash(double z0, double z1, int side, int sides, float deep, boolean bay) {
		int from = 0;
		int to = 0;

		for (int i = 0; i < this.rings; i++) {
			from = this.at[i].z < z0 ? i + 1 : from;
			to = this.at[i].z < z1 ? i + 1 : to;
		}

		this.gashes.add(new Gash(from, to, side, sides, deep, bay));
	}

	private @org.jspecify.annotations.Nullable Gash gash(int ring, int side) {
		for (Gash g : this.gashes) {
			if (g.has(ring, side)) {
				return g;
			}
		}

		return null;
	}

	private int ring(double along) {
		return (int) Mth.clamp(Math.round(along / STEP), 0, this.rings - 1);
	}

	/** Whether there is no wall at all: a gap between two halves. */
	boolean gap(double along) {
		return this.torn[this.ring(along)] > 0.93F;
	}

	/** Whether one can look at the sky from there. */
	boolean sky(double along) {
		int ring = this.ring(along);
		return this.torn[ring] > 0.6F || this.open[ring] > 0.3F;
	}

	/** How far to each side of the upright the wall is cut away there (radians). */
	float sector(int ring) {
		return this.open[ring] * 1.75F;
	}

	/** Where the wall really ends beside such an opening: with a whole piece (radians from the upright). */
	double rim(int ring) {
		double piece = Math.PI * 2.0 / SIDES;
		int last = Mth.floor((Math.PI * 0.5 - this.sector(ring)) / piece + 1.0E-4);
		return Math.PI * 0.5 - (last + 0.5) * piece;
	}

	/** Whether that way (left, up) the wall is cut away. */
	private boolean open(int ring, double left, double up) {
		return this.open[ring] > 0.02F && up > 0.0 && Math.abs(Math.atan2(left, up)) < this.sector(ring);
	}

	/** How far from the middle a beam is just now. */
	double off(Bar bar, double time) {
		return switch (bar.move) {
			case SWING -> bar.off + bar.much * Math.sin((time / bar.period + bar.phase) * Math.PI * 2.0);
			case DROP -> {
				Double from = this.began.get(bar);
				double k = from == null ? 0.0 : Mth.clamp((time - from) / bar.period, 0.0, 1.0);
				yield bar.off + bar.much * (1.0 - k * k);
			}
			default -> bar.off;
		};
	}

	/** Whether it hurts just now (a wire is live and then not). */
	boolean live(Bar bar, double time) {
		return bar.move != Move.WIRE || Math.sin((time / bar.period + bar.phase) * Math.PI * 2.0) > -0.25;
	}

	/** Somebody comes: what hangs loose begins to fall. Returns one that has just begun, or null. */
	@org.jspecify.annotations.Nullable Bar nearing(double along, double time) {
		for (Bar bar : this.bars) {
			if (bar.move == Move.DROP && along > bar.along - 118.0 && along < bar.along && !this.began.containsKey(bar)) {
				this.began.put(bar, time);
				return bar;
			}
		}

		return null;
	}

	/**
	 * What a ship of that size touches on its way from one place to the next: null: nothing; else the way it
	 * is pushed (left, up) and how hard (-1: open space, it is only led back; 0: it grazes the wall; 1: a beam or a door).
	 */
	double @org.jspecify.annotations.Nullable [] touch(Place from, Place to, double size, double time) {
		for (Bar bar : this.bars) {
			if (bar.along >= Math.min(from.along, to.along) - bar.half - size && bar.along <= Math.max(from.along, to.along) + bar.half + size && this.live(bar, time)) {
				double nx = -Math.sin(bar.angle);
				double ny = Math.cos(bar.angle);
				double d = to.left * nx + to.up * ny - this.off(bar, time);

				if (Math.abs(d) < bar.half + size) {
					double way = d >= 0.0 ? 1.0 : -1.0;
					return new double[] {nx * way, ny * way, 1.0, bar.along};
				}
			}
		}

		for (Gate gate : this.gates) {
			if (gate.along >= Math.min(from.along, to.along) - size && gate.along <= Math.max(from.along, to.along) + size) {
				double nx = -Math.sin(gate.angle);
				double ny = Math.cos(gate.angle);
				double d = to.left * nx + to.up * ny;

				if (Math.abs(d) > gap(gate, time) - size) {
					double way = d >= 0.0 ? -1.0 : 1.0;
					return new double[] {nx * way, ny * way, 1.0, gate.along};
				}
			}
		}

		double out = to.out();

		if (out > this.wide(to.along) - size - 0.6) {
			boolean free = this.gap(to.along) || this.open(this.ring(to.along), to.left, to.up);
			return new double[] {-to.left / out, -to.up / out, free ? -1.0 : 0.0, to.along};
		}

		return null;
	}

	/** How close (blocks of air) something of that size has just passed a beam or a door's edge; 99: it passed none. */
	double passed(Place from, Place to, double size, double time) {
		double least = 99.0;

		for (Bar bar : this.bars) {
			if (bar.along > from.along && bar.along <= to.along) {
				double d = Math.abs(-Math.sin(bar.angle) * to.left + Math.cos(bar.angle) * to.up - this.off(bar, time)) - bar.half - size;
				least = Math.min(least, d);
			}
		}

		for (Gate gate : this.gates) {
			if (gate.along > from.along && gate.along <= to.along) {
				least = Math.min(least, this.gap(gate, time) - size - Math.abs(-Math.sin(gate.angle) * to.left + Math.cos(gate.angle) * to.up));
			}
		}

		return least;
	}

	/**
	 * Bends a wish (left, up) for a place on the way so that it leads past the beams and through the doors within
	 * so many blocks on, where they will be by then; sees: which of them it notices from afar.
	 */
	void round(double along, double[] to, double reach, double speed, double size, double time, java.util.function.Predicate<Bar> sees) {
		for (Bar bar : this.bars) {
			double far = bar.along - along;

			if (far < -3.0 || far > reach || far > 9.0 && !sees.test(bar) || !this.live(bar, time) && far > 20.0) {
				continue;
			}

			double nx = -Math.sin(bar.angle);
			double ny = Math.cos(bar.angle);
			double off = this.off(bar, time + Math.max(0.0, far) / Math.max(0.5, speed));
			double d = to[0] * nx + to[1] * ny - off;
			double need = bar.half + size + 1.6;

			if (Math.abs(d) < need) {
				double side = d >= 0.0 ? 1.0 : -1.0;
				double room = this.wide(bar.along) - size - 1.0;

				if (Math.abs(off + side * need) > room) {
					side = -side;
				}

				double push = off + side * need - (d + off);
				to[0] += nx * push;
				to[1] += ny * push;
			}
		}

		for (Gate gate : this.gates) {
			double far = gate.along - along;

			if (far > -3.0 && far < reach) {
				double nx = -Math.sin(gate.angle);
				double ny = Math.cos(gate.angle);
				double d = to[0] * nx + to[1] * ny;
				double push = Mth.clamp(d, -1.0, 1.0) - d;
				to[0] += nx * push;
				to[1] += ny * push;
			}
		}
	}

	private float gap(Gate gate, double time) {
		return gate.gap(gate.period < 0.0F ? this.exit : time);
	}

	/** A way past the beams and through the doors: left and up of the middle there. */
	double[] lane(double along) {
		if (this.lane == null) {
			this.lane = new double[this.rings][2];

			for (int pass = 0; pass < 6; pass++) {
				double[][] soft = new double[this.rings][2];

				for (int i = 0; i < this.rings; i++) {
					double[] a = this.lane[Math.max(0, i - 1)];
					double[] c = this.lane[Math.min(this.rings - 1, i + 1)];
					soft[i][0] = (a[0] + this.lane[i][0] * 2.0 + c[0]) * 0.25;
					soft[i][1] = (a[1] + this.lane[i][1] * 2.0 + c[1]) * 0.25;
				}

				this.lane = soft;

				for (Bar bar : this.bars) {
					double room = bar.half + 4.6 + (bar.move == Move.SWING ? bar.much : 0.0F);
					this.press(bar.along, bar.angle, bar.off >= 0.0F ? Double.NEGATIVE_INFINITY : bar.off + room, bar.off >= 0.0F ? bar.off - room : Double.POSITIVE_INFINITY);
				}

				for (Gate gate : this.gates) {
					this.press(gate.along, gate.angle, 0.0, 0.0);
				}
			}
		}

		double i = Mth.clamp(along / STEP, 0.0, this.rings - 1.001);
		int k = (int) i;
		return new double[] {Mth.lerp(i - k, this.lane[k][0], this.lane[k + 1][0]), Mth.lerp(i - k, this.lane[k][1], this.lane[k + 1][1])};
	}

	private void press(double along, double angle, double least, double most) {
		int ring = (int) Math.round(along / STEP);

		for (int i = Math.max(0, ring - 1); i <= Math.min(this.rings - 1, ring + 1); i++) {
			double nx = -Math.sin(angle);
			double ny = Math.cos(angle);
			double d = this.lane[i][0] * nx + this.lane[i][1] * ny;
			double to = Math.max(least, Math.min(most, d));
			this.lane[i][0] += nx * (to - d);
			this.lane[i][1] += ny * (to - d);
		}
	}

	// --- Drawing -------------------------------------------------------------------------------------

	private Vector3f corner(int ring, int side, double more) {
		double a = Math.PI * 2.0 * (side + 0.5) / SIDES;
		double r = this.wide[ring] + more;
		return this.at[ring].add(this.left[ring].scale(Math.cos(a) * r)).add(this.up[ring].scale(Math.sin(a) * r)).toVector3f();
	}

	/** Whether a piece of the wall is there. */
	private boolean there(int ring, int side) {
		double a = Math.PI * 2.0 * (side + 1.0) / SIDES;

		if (this.torn[ring] > 0.97F || this.open(ring, Math.cos(a), Math.sin(a)) || this.gash(ring, side) != null) {
			return false;
		}

		int h = (this.seed * 31 + ring) * 73856093 ^ Math.floorMod(side, SIDES) * 19349663;
		h ^= h >>> 13;
		h *= 0x5bd1e995;
		return (h >>> 9 & 1023) / 1023.0F >= (this.torn[ring] + this.torn[Math.min(this.rings - 1, ring + 1)]) * 0.5F;
	}

	/** The lamps of the walls: where, how bright, which colour. */
	private int lamp(int ring) {
		if (this.torn[ring] > 0.6F) {
			return 0;
		}

		if (this.style == Style.CAVE) {
			return ring % 6 == 3 ? 0xFFC070 : 0;
		}

		if (this.style == Style.STATION) {
			return ring % 4 == 0 ? ring % 12 == 8 ? 0x8CE8DC : 0xFFCE90 : 0;
		}

		int h = new Random(this.seed * 97L + ring).nextInt(100);
		return ring % 5 == 2 && h < 78 ? h < 18 ? 0xFF5038 : 0xFFB060 : 0;
	}

	private float light(int ring) {
		if (this.dark) {
			return 0.13F;
		}

		// (Where the sky looks in, the sun does too.)
		float sum = (this.style == Style.STATION ? 0.42F : this.style == Style.CAVE ? 0.30F : 0.38F) + Math.min(0.42F, this.open[ring] * 0.75F + this.torn[ring] * 0.4F);

		for (int i = Math.max(0, ring - 5); i <= Math.min(this.rings - 1, ring + 5); i++) {
			if (this.lamp(i) != 0) {
				sum += 0.55F / (1.0F + Math.abs(i - ring) * Math.abs(i - ring) * 0.45F);
			}
		}

		return Math.min(1.0F, sum);
	}

	private int lit(int ring, int colour) {
		int tint = this.dark ? 0x8CA0C8 : 0xFFFFFF;
		int best = 99;

		for (int i = Math.max(0, ring - 4); i <= Math.min(this.rings - 1, ring + 4); i++) {
			if (!this.dark && this.lamp(i) != 0 && Math.abs(i - ring) < best) {
				best = Math.abs(i - ring);
				tint = Sparks.mix(this.lamp(i), 0xFFFFFF, 0.25F + best * 0.18F);
			}
		}

		float k = this.light(ring);
		return Math.round((colour >> 16 & 255) * (tint >> 16 & 255) / 255.0F * k) << 16 | Math.round((colour >> 8 & 255) * (tint >> 8 & 255) / 255.0F * k) << 8
				| Math.round((colour & 255) * (tint & 255) / 255.0F * k);
	}

	/** The walls sing: a slow wave of light goes along them from one place to another. */
	void sing(MeshBuilder b, double from, double to, float seconds, float much) {
		int first = Math.max(0, this.ring(from));
		int last = Math.min(this.rings - 2, this.ring(to));

		for (int i = first; i <= last; i++) {
			Vec3 middle = this.at[i].lerp(this.at[i + 1], 0.5);

			for (int s = 0; s < SIDES; s++) {
				if (!this.there(i, s)) {
					continue;
				}

				float turn = Mth.TWO_PI * s / SIDES;
				float wave = 0.5F + 0.5F * Mth.sin(i * 0.62F - seconds * 2.6F + 0.8F * Mth.sin(turn * 2.0F + seconds * 0.5F));
				float k = much * (0.10F + 0.90F * wave * wave * wave) * (0.86F + 0.14F * Mth.sin(i * 5.3F + s * 3.1F + seconds * 3.0F));
				int colour = Sparks.mix(0xFFB870, 0x78C8F0, 0.5F + 0.5F * Mth.sin(i * 0.21F + turn));
				Vector3f p = this.corner(i, s, -0.12);
				Vector3f q = this.corner(i + 1, s, -0.12);
				Vector3f r = this.corner(i + 1, s + 1, -0.12);
				Vector3f t = this.corner(i, s + 1, -0.12);
				Vector3f in = middle.toVector3f().sub(new Vector3f(p).add(r).mul(0.5F)).normalize();
				b.layer(Layer.LIGHT).fullBright().fit(ShipsTiles.STATION).colour(Sparks.shade(colour, 0.62F * k)).quad(p, q, r, t, 0, 0, 1, 1, in);

				if (i % 2 == 0) {
					Vector3f x = this.corner(i, s, -0.4);
					Vector3f y = this.corner(i, s + 1, -0.4);
					b.layer(Layer.GLOW).fit(ShipsTiles.LAMP).colour(Sparks.shade(Sparks.mix(colour, 0xFFFFFF, 0.4F * k), 0.05F + 0.95F * k)).pipe(0.10F + 0.10F * k, 4, x.x, x.y, x.z, y.x, y.y, y.z);
				}
			}
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** The walls from one ring to another, everything that does not move. The pen gives no light of its own (no sun in here). */
	void draw(MeshBuilder b, int from, int to) {
		b.layer(Layer.SOLID).fullBright();
		boolean station = this.style == Style.STATION;
		boolean cave = this.style == Style.CAVE;

		for (int i = from; i < Math.min(to, this.rings - 1); i++) {
			if (this.torn[i] > 0.97F) {
				continue;
			}

			Vec3 middle = this.at[i].lerp(this.at[i + 1], 0.5);

			for (int s = 0; s < SIDES; s++) {
				if (!this.there(i, s)) {
					if (this.style == Style.WRECK) {
						this.room(b, i, s);
					}

					// (Torn: what is behind the wall shows its edge.)
					if (this.torn[i] < 0.55F && this.there(i, s + 1)) {
						b.fit(ShipsTiles.PLATE).colour(this.lit(i, 0x6A6660));
						Vector3f a = this.corner(i, s + 1, 0.0);
						Vector3f c = this.corner(i + 1, s + 1, 0.0);
						b.twoSided(true).quad(a, c, this.corner(i + 1, s + 1, 1.6), this.corner(i, s + 1, 1.2), 0, 0, 1, 0.3F, new Vector3f(0.0F, 1.0F, 0.0F)).twoSided(false);
					}

					continue;
				}

				Vector3f p = this.corner(i, s, 0.0);
				Vector3f q = this.corner(i + 1, s, 0.0);
				Vector3f r = this.corner(i + 1, s + 1, 0.0);
				Vector3f t = this.corner(i, s + 1, 0.0);
				Vector3f in = middle.toVector3f().sub(new Vector3f(p).add(r).mul(0.5F)).normalize();
				int h = Math.floorMod(i * 7 + s * 13 + this.seed, 11);
				int tile = cave ? ShipsTiles.ROCK : station ? h < 7 ? ShipsTiles.STATION : ShipsTiles.CAPITAL_TRENCH : this.metal(i, h);
				int tint = cave ? 0xB4AEA4 : station ? 0xF0E4CC : METALS[Math.floorMod(i / 13 * 5 + this.seed, METALS.length)];
				float shade = 0.82F + 0.06F * (h % 4) + (float) in.y * 0.10F;
				int parts = Math.max(1, Math.round(p.distance(t) / 9.0F));

				for (int k = 0; k < parts; k++) {
					Vector3f p1 = new Vector3f(p).lerp(t, k / (float) parts);
					Vector3f t1 = new Vector3f(p).lerp(t, (k + 1) / (float) parts);
					Vector3f q1 = new Vector3f(q).lerp(r, k / (float) parts);
					Vector3f r1 = new Vector3f(q).lerp(r, (k + 1) / (float) parts);

					if (tile == ShipsTiles.BURNT) {
						// (Burnt metal has holes: what lies behind it.)
						Vector3f o = new Vector3f(in).mul(-0.12F);
						b.layer(Layer.SOLID).fit(ShipsTiles.DECKS).colour(Sparks.shade(this.lit(i, tint), 0.45F)).quad(new Vector3f(p1).add(o), new Vector3f(q1).add(o), new Vector3f(r1).add(o), new Vector3f(t1).add(o), 0, 0, 0.5F, 0.375F, in);
					}

					b.layer(Layer.SOLID).fit(tile).colour(Sparks.shade(this.lit(i, tint), shade));
					b.twoSided(this.torn[i] > 0.1F).quad(p1, q1, r1, t1, 0, 0, 1, 1, in).twoSided(false);

					if (station && !this.dark && tile == ShipsTiles.STATION && s % 3 == 0) {
						b.layer(Layer.GLOW).fit(ShipsTiles.STATION_GLOW).colour(i / 6 % 3 == 0 ? 0x9CE8E0 : 0xFFC890).quad(p1, q1, r1, t1, 0, 0, 1, 1, in);
					}
				}
			}

			if (!cave) {
				this.rib(b, i, station);
				this.pipes(b, i);
			}

			int lamp = this.dark ? 0 : this.lamp(i);

			if (lamp != 0) {
				for (int k = 0; k < (station ? 4 : 2); k++) {
					int s = station ? k * 3 + 1 : Math.floorMod(i * 5 + k * 5, SIDES);

					if (!station && !this.there(i, s)) {
						continue;
					}

					Vector3f p = new Vector3f(this.corner(i, s, -0.35)).lerp(this.corner(i, s + 1, -0.35), 0.3F);
					Vector3f q = new Vector3f(this.corner(i, s, -0.35)).lerp(this.corner(i, s + 1, -0.35), 0.7F);
					b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(lamp).pipe(0.16F, 5, p.x, p.y, p.z, q.x, q.y, q.z);
					Vector3f m = new Vector3f(p).lerp(q, 0.5F);
					b.layer(Layer.LIGHT).twoSided(true).fit(EffectsTiles.DOT).colour(Sparks.shade(lamp, 0.55F));
					Vector3f u = this.left[i].toVector3f();
					Vector3f v = this.up[i].toVector3f();
					Sparks.board(b, m.x, m.y, m.z, 4.2F, 0.0F, u, v, this.way[i].toVector3f());
					b.twoSided(false).layer(Layer.SOLID);
				}
			}
		}

		for (Bar bar : this.bars) {
			int ring = (int) (bar.along / STEP);

			if (ring >= from && ring < to && bar.move == Move.STILL) {
				this.beam(b, bar, ring, bar.off);
			}
		}

		for (Gash g : this.gashes) {
			if (g.bay && g.from >= from && g.from < to) {
				this.racks(b, g);
			}
		}
	}

	/** What the walls of the wrecks are made of, from one compartment to the next: grey, rusty, bluish, brownish. */
	private static final int[] METALS = {0xC8C8CA, 0xC4B29C, 0xB0BCC8, 0xD0CCC0, 0xB8A690};

	private int metal(int ring, int h) {
		if (this.torn[ring] > 0.12F && h < 3) {
			return ShipsTiles.BURNT;
		}

		return switch (ring / 13 % 4) {
			case 0 -> h < 7 ? ShipsTiles.INNER : ShipsTiles.CAPITAL_TRENCH;
			case 1 -> h < 5 ? ShipsTiles.WEDGE_FINE : h < 9 ? ShipsTiles.INNER : ShipsTiles.RUST;
			case 2 -> h < 6 ? ShipsTiles.CAPITAL_TRENCH : h < 9 ? ShipsTiles.INNER : ShipsTiles.PLATE;
			default -> h < 4 ? ShipsTiles.DECKS : h < 8 ? ShipsTiles.INNER : ShipsTiles.CAPITAL_TRENCH;
		};
	}

	/** How deep it goes behind a missing piece of the wall; 0: the wall is there, or open space is behind it. */
	private float deep(int ring, int side) {
		double a = Math.PI * 2.0 * (side + 1.0) / SIDES;

		if (ring < 0 || ring >= this.rings - 1 || !Wreckage.within(this.at[ring].z) || !Wreckage.within(this.at[ring + 1].z) || this.torn[ring] > 0.97F || this.open(ring, Math.cos(a), Math.sin(a)) || this.there(ring, side)) {
			return 0.0F;
		}

		Gash g = this.gash(ring, side);
		return g == null ? Wreckage.ROOMS : g.deep;
	}

	/** What one sees where the wall is gone: rooms, corridors and decks of the ship, dark, some with a lamp that still burns. */
	private void room(MeshBuilder b, int i, int s) {
		float deep = this.deep(i, s);

		if (deep <= 0.0F) {
			return;
		}

		Gash g = this.gash(i, s);
		int h = Math.floorMod(i / 3 * 37 + s * 13 + this.seed * 5, 101);
		float dim = g == null ? 0.62F : 0.84F;
		Vector3f middle = this.at[i].lerp(this.at[i + 1], 0.5).toVector3f();
		Vector3f p = this.corner(i, s, deep);
		Vector3f q = this.corner(i + 1, s, deep);
		Vector3f r = this.corner(i + 1, s + 1, deep);
		Vector3f t = this.corner(i, s + 1, deep);
		Vector3f in = new Vector3f(middle).sub(new Vector3f(p).add(r).mul(0.5F)).normalize();
		int kind = g != null ? h % 4 == 3 ? ShipsTiles.DECKS : ShipsTiles.CORRIDOR : h % 3 == 0 ? ShipsTiles.CORRIDOR : h % 3 == 1 ? ShipsTiles.DECKS : ShipsTiles.CAPITAL_TRENCH;
		// (The tiles stand upright on the walls: their foot is where down is.)
		boolean left = p.y > t.y;
		int light = this.lit(i, 0xC0BEB8);
		b.layer(Layer.SOLID).fullBright().fit(kind).colour(Sparks.shade(light, dim));
		this.upright(b, p, q, r, t, left, i, in);

		if (kind == ShipsTiles.CORRIDOR && !this.dark && (g != null ? h % 5 < 3 : h % 4 == 0)) {
			b.layer(Layer.GLOW).fit(ShipsTiles.CORRIDOR_GLOW).colour(h % 7 < 2 ? 0xB04028 : h % 7 < 5 ? 0xC09A60 : 0x88A8B8);
			this.upright(b, p, q, r, t, left, i, in);
			b.layer(Layer.SOLID);
		}

		// Its four sides, where the next one is not as deep.
		int[][] next = {{i, s - 1}, {i, s + 1}, {i - 1, s}, {i + 1, s}};

		for (int n = 0; n < 4; n++) {
			float other = this.deep(next[n][0], next[n][1]);

			if (other >= deep - 0.1F) {
				// A deck runs through between two open cells.
				if (n == 1 && (g != null || h % 2 == 0)) {
					this.deck(b, i, s + 1, 1.5F + h % 4 * 0.6F, deep, light, dim);
				}

				continue;
			}

			int r0 = n == 3 ? i + 1 : i;
			int r1 = n == 2 ? i : i + 1;
			int s0 = n == 1 ? s + 1 : s;
			int s1 = n == 0 ? s : s + 1;
			Vector3f a = this.corner(r0, s0, other);
			Vector3f c = n < 2 ? this.corner(r1, s0, other) : this.corner(r0, s1, other);
			Vector3f d = n < 2 ? this.corner(r1, s0, deep) : this.corner(r0, s1, deep);
			Vector3f e = this.corner(r0, s0, deep);
			Vector3f to = new Vector3f(middle).add(new Vector3f(p).add(r).mul(0.5F)).mul(0.5F).sub(new Vector3f(a).add(d).mul(0.5F));
			b.fit(n < 2 ? ShipsTiles.CAPITAL_TRENCH : ShipsTiles.DECKS).colour(Sparks.shade(light, dim * 0.86F)).quad(a, c, d, e, 0, 0, 0.6F, 1, to);
		}
	}

	/** A picture on the back wall of a room, the right way up. */
	private void upright(MeshBuilder b, Vector3f p, Vector3f q, Vector3f r, Vector3f t, boolean left, int i, Vector3f in) {
		// (p, q: one long edge, t, r: the other; a room is two rings wide, its picture too.)
		float u0 = i % 2 * 0.5F;

		if (left) {
			b.quad(p, q, r, t, u0, 0, u0 + 0.5F, 1, in);
		} else {
			b.quad(p, q, r, t, u0, 1, u0 + 0.5F, 0, in);
		}
	}

	/** The floor between two decks, its torn edge bright. */
	private void deck(MeshBuilder b, int i, int s, float from, float to, int light, float dim) {
		Vector3f a = this.corner(i, s, from);
		Vector3f c = this.corner(i + 1, s, from);
		Vector3f d = this.corner(i + 1, s, to);
		Vector3f e = this.corner(i, s, to);
		b.fit(ShipsTiles.CAPITAL_TRENCH).colour(Sparks.shade(light, dim * 0.95F)).twoSided(true).quad(a, c, d, e, 0, 0, 0.6F, 1, new Vector3f(0.0F, 1.0F, 0.0F)).twoSided(false);
		b.fit(ShipsTiles.PLATE).colour(Sparks.shade(light, 1.15F)).pipe(0.22F, 4, a.x, a.y, a.z, c.x, c.y, c.z);
	}

	/** What hangs in the hangars: racks with fighters nobody will fly again, two of them fallen. */
	private void racks(MeshBuilder b, Gash g) {
		for (int i = g.from + 2; i < g.to - 1; i += 4) {
			double turn = Math.PI * 2.0 * (g.side + (g.sides + 1) * 0.5) / SIDES;
			double side = Math.cos(turn) < 0.0 ? -1.0 : 1.0;
			boolean fell = (i - g.from) / 4 % 3 == 1;
			double far = this.wide[i] + g.deep * 0.50;
			Vec3 at = this.at[i].add(this.left[i].scale(side * far)).add(0.0, fell ? -this.wide[i] * 0.52 : 7.0, 0.0);
			int light = this.lit(i, 0xC8CCD4);
			b.push().translate(at.x, at.y, at.z);

			if (fell) {
				b.rotateY(30.0F + i % 7 * 20.0F).rotateZ(28.0F).rotateX(14.0F);
			} else {
				b.rotateY(side > 0.0 ? 90.0F : -90.0F);
				b.layer(Layer.SOLID).fullBright().fit(ShipsTiles.PLATE).colour(Sparks.shade(light, 0.7F)).pipe(0.35F, 4, -1.5F, 2.0F, 0.0F, -1.5F, 26.0F, 0.0F).pipe(0.35F, 4, 1.5F, 2.0F, 0.0F, 1.5F, 26.0F, 0.0F).pipe(0.5F, 4, -5.0F, 5.0F, 0.0F, 5.0F, 5.0F, 0.0F);
			}

			b.layer(Layer.SOLID).worldLight().white();
			com.phiro.sabercraft.client.voyage.craft.Ties.fighter(b, 0, 0.0F, 1, 0.0F);
			b.pop();
			b.layer(Layer.SOLID).fullBright().white();
		}
	}

	/** Where an old warning light is, or -1. */
	private int warning(int ring) {
		if (this.style != Style.WRECK || ring % 9 != 4 || this.torn[ring] > 0.6F) {
			return -1;
		}

		for (int k = 0; k < SIDES; k++) {
			int s = Math.floorMod(ring * 5 + k * 5, SIDES);

			if (this.there(ring, s)) {
				return s;
			}
		}

		return -1;
	}

	/** The warning lights that still come and go, and the small things that drift about in here. */
	private void alive(MeshBuilder b, double time, Vec3 eye) {
		float seconds = (float) time / 20.0F;

		for (int i = 0; i < this.rings - 1; i++) {
			double far = this.at[i].distanceTo(eye);

			if (far > 300.0) {
				continue;
			}

			int s = this.warning(i);
			float on = s < 0 ? 0.0F : Wreckage.flicker(seconds, i * 1.7F);

			if (on > 0.04F) {
				Vector3f u = this.way[i].toVector3f();
				Vector3f m = new Vector3f(this.corner(i, s, -0.5)).lerp(this.corner(i, s + 1, -0.5), 0.5F);
				Vector3f v = new Vector3f(this.corner(i, s + 1, 0.0)).sub(this.corner(i, s, 0.0)).normalize();
				Vector3f in = this.at[i].toVector3f().sub(m).normalize();
				b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(Sparks.shade(0xFF6A48, on)).can(m, new Vector3f(in).mul(0.45F), 0.42F, 0.30F, 6, 1.0F, false, true);
				b.layer(Layer.LIGHT).twoSided(true).fit(EffectsTiles.DOT).colour(Sparks.shade(0xE03018, on * 0.75F));
				// Its shine on the wall, and round it.
				Sparks.board(b, m.x, m.y, m.z, 6.5F, 0.0F, u, v, in);
				Sparks.board(b, m.x + in.x, m.y + in.y, m.z + in.z, 2.6F, 0.0F, this.left[i].toVector3f(), this.up[i].toVector3f(), this.way[i].toVector3f().negate());
				b.twoSided(false).layer(Layer.SOLID);
			}

			if (far > 130.0 || this.torn[i] > 0.9F) {
				continue;
			}

			for (int k = 0; k < 2; k++) {
				int h = (i * 73856093 ^ k * 19349663 ^ this.seed * 83492791) >>> 3;
				double turn = h % 628 / 100.0 + seconds * 0.02 * (h % 5 - 2);
				double r = this.wide[i] * (0.62 + (h >> 5) % 30 / 100.0);
				float size = 0.14F + (h >> 9) % 10 * 0.045F;
				Vec3 at = this.at[i].add(this.way[i].scale((h >> 7) % 5 + Math.sin(seconds * 0.3 + h % 9))).add(this.left[i].scale(Math.cos(turn) * r)).add(this.up[i].scale(Math.sin(turn) * r));
				b.push().translate(at.x, at.y, at.z).rotateY(h % 360 + seconds * (h % 50 - 25)).rotateX(h % 271 + seconds * (h % 34 - 17));
				b.layer(Layer.SOLID).fullBright().fit(h % 3 == 0 ? ShipsTiles.RUST : h % 3 == 1 ? ShipsTiles.PLATE : ShipsTiles.WEDGE_FINE).colour(this.lit(i, 0xB8B4AC));

				if (h % 4 == 0) {
					b.pipe(size * 0.2F, 4, 0.0F, 0.0F, -size * 2.4F, size * 0.6F, 0.0F, size * 2.0F);
				} else {
					b.box(-size, -size * 0.3F, -size * 0.7F, size, size * 0.3F, size * 0.7F);
				}

				b.pop();
			}
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** The two ends of a beam that far off the middle. */
	private Vec3[] ends(Bar bar, double off) {
		float r = this.wide(bar.along);
		// (In the wrecks they go on into the rooms behind the wall, or onto the slopes of the trench.)
		double reach = Math.sqrt(Math.max(1.0, r * r - off * off)) + (this.style == Style.WRECK ? 13.0 : 1.0);
		double c = Math.cos(bar.angle);
		double s = Math.sin(bar.angle);
		return new Vec3[] {this.at(bar.along, -s * off - c * reach, c * off - s * reach), this.at(bar.along, -s * off + c * reach, c * off + s * reach)};
	}

	private void beam(MeshBuilder b, Bar bar, int ring, double off) {
		if (Math.abs(off) > this.wide(bar.along) + bar.half) {
			return;
		}

		boolean station = this.style == Style.STATION;
		Vec3[] ends = this.ends(bar, off);
		Vec3 p = ends[0];
		Vec3 q = ends[1];
		b.layer(Layer.SOLID).fullBright().fit(this.style == Style.CAVE ? ShipsTiles.PLANK : station ? ShipsTiles.CAPITAL_TRENCH : ShipsTiles.PLATE).colour(this.lit(ring, station ? 0xC8CED6 : 0xB8A898));
		b.pipe(bar.half, 6, (float) p.x, (float) p.y, (float) p.z, (float) q.x, (float) q.y, (float) q.z);
		// What makes it seen in time: a band of warning paint round its middle, small lamps on it.
		Vector3f a = p.lerp(q, 0.38).toVector3f();
		Vector3f d = p.lerp(q, 0.62).toVector3f();
		b.fit(ShipsTiles.STRIPES).colour(this.dark ? 0x606468 : 0xE8E0D0).pipe(bar.half * 1.06F, 6, a.x, a.y, a.z, d.x, d.y, d.z);

		if (!this.dark) {
			b.layer(Layer.LIGHT).twoSided(true).fit(EffectsTiles.DOT).colour(bar.move == Move.STILL ? 0xB85A28 : 0xE8B040);

			for (int k = 0; k < 2; k++) {
				Vec3 m = p.lerp(q, k == 0 ? 0.36 : 0.64).add(this.way[ring].scale(-bar.half * 1.3));
				Sparks.board(b, (float) m.x, (float) m.y, (float) m.z, 1.5F, 0.0F, this.left[ring].toVector3f(), this.up[ring].toVector3f(), this.way[ring].toVector3f());
			}
		}

		b.twoSided(false).layer(Layer.SOLID).white();
	}

	/** A torn cable from wall to wall: dull, and then alive with light. */
	private void wire(MeshBuilder b, Bar bar, int ring, double time) {
		Vec3[] ends = this.ends(bar, bar.off);
		boolean live = this.live(bar, time);
		java.util.Random r = new java.util.Random((long) (time * 0.7) * 31L + ring);
		int parts = 9;
		Vector3f[] line = new Vector3f[parts + 1];
		Vector3f[] flash = new Vector3f[parts + 1];

		for (int i = 0; i <= parts; i++) {
			double t = i / (double) parts;
			Vec3 at = ends[0].lerp(ends[1], t).subtract(0.0, Math.sin(t * Math.PI) * 0.9, 0.0);
			line[i] = at.toVector3f();
			double jump = i == 0 || i == parts ? 0.0 : 0.75;
			flash[i] = at.add(this.left[ring].scale(r.nextGaussian() * jump * 0.6)).add(this.up[ring].scale(r.nextGaussian() * jump)).toVector3f();
		}

		b.layer(Layer.SOLID).fullBright().fit(ShipsTiles.PLATE).colour(this.lit(ring, 0x8A7A6A));

		for (int i = 0; i < parts; i++) {
			b.pipe(0.16F, 4, line[i].x, line[i].y, line[i].z, line[i + 1].x, line[i + 1].y, line[i + 1].z);
		}

		// (It crackles a moment before it is live.)
		boolean soon = !live && this.live(bar, time + 9.0);
		b.layer(Layer.LIGHT).twoSided(true);
		Vector3f to = this.way[ring].toVector3f().negate();
		Vector3f u = this.left[ring].toVector3f();
		Vector3f v = this.up[ring].toVector3f();

		for (int i = 0; i < parts && (live || soon && r.nextInt(3) == 0); i++) {
			Vector3f way = new Vector3f(flash[i + 1]).sub(flash[i]);
			Vector3f side = new Vector3f(way).cross(to).normalize();

			for (int k = 0; k < 2; k++) {
				Vector3f w = new Vector3f(side).mul(k == 0 ? 0.85F : 0.22F);
				b.fit(EffectsTiles.STREAK).colour(k == 0 ? 0x4C90E8 : 0xF0F8FF);
				b.quad(new Vector3f(flash[i]).add(w), new Vector3f(flash[i + 1]).add(w), new Vector3f(flash[i + 1]).sub(w), new Vector3f(flash[i]).sub(w), 0.4F, 0, 0.6F, 1, new Vector3f(to));
			}
		}

		if (live || soon) {
			b.fit(EffectsTiles.DOT).colour(live ? 0x5C9CE8 : 0x304C70);
			Sparks.board(b, line[0].x, line[0].y, line[0].z, 3.2F, 0.0F, u, v, new Vector3f(to));
			Sparks.board(b, line[parts].x, line[parts].y, line[parts].z, 3.2F, 0.0F, u, v, new Vector3f(to));
		}

		b.twoSided(false).layer(Layer.SOLID).white();
	}

	// --- From outside --------------------------------------------------------------------------------

	private Vec3 @org.jspecify.annotations.Nullable [] spine;
	private double[] thick;

	private void outside() {
		if (this.spine != null) {
			return;
		}

		Vec3[] line = new Vec3[this.rings];
		double[] r = new double[this.rings];
		int reach = this.style == Style.STATION ? 1 : 9;

		for (int i = 0; i < this.rings; i++) {
			Vec3 sum = Vec3.ZERO;
			int n = 0;

			for (int k = Math.max(0, i - reach); k <= Math.min(this.rings - 1, i + reach); k++) {
				sum = sum.add(this.at[k]);
				n++;
			}

			line[i] = sum.scale(1.0 / n);
		}

		for (int i = 0; i < this.rings; i++) {
			double most = 0.0;

			for (int k = Math.max(0, i - 4); k <= Math.min(this.rings - 1, i + 4); k++) {
				if (this.torn[k] <= 0.93F || k == i) {
					most = Math.max(most, this.at[k].distanceTo(line[i]) * (this.style == Style.STATION ? 0.0 : 0.9) + this.wide[k] * (k == i ? 1.0 : 0.92));
				}
			}

			r[i] = most + (this.style == Style.STATION ? 5.0 : 6.5);
		}

		this.thick = r;
		this.spine = line;
	}

	/** Whether a place outside is in the hull round it: the way out of it, or null. (Not where one comes in. The wrecks are something to bump into of their own, see {@link Wreckage}.) */
	@org.jspecify.annotations.Nullable Vec3 crust(Vec3 p, double size) {
		if (this.style == Style.WRECK) {
			return null;
		}

		this.outside();
		int best = -1;
		double least = Double.MAX_VALUE;

		for (int i = 0; i < this.rings; i++) {
			double d = this.spine[i].distanceToSqr(p);

			if (d < least) {
				least = d;
				best = i;
			}
		}

		Vec3 d = p.subtract(this.spine[best]);
		double on = d.dot(this.way[best]);
		double left = d.dot(this.left[best]);
		double up = d.dot(this.up[best]);
		double out = Math.hypot(left, up);

		if (Math.abs(on) > STEP * 1.5 || this.torn[best] > 0.6F || out > this.thick[best] + size || out < this.wide[best] || this.open(best, left, up)) {
			return null;
		}

		return this.left[best].scale(left / out).add(this.up[best].scale(up / out)).scale(this.thick[best] + size - out);
	}

	/** About how far along a place is, wherever one comes from; out: how far from the middle. */
	Place find(Vec3 p) {
		int best = 0;

		for (int i = 0; i < this.rings; i++) {
			if (this.at[i].distanceToSqr(p) < this.at[best].distanceToSqr(p)) {
				best = i;
			}
		}

		return this.place(p, best * STEP);
	}

	private Vector3f shell(int ring, int side, double more) {
		double a = Math.PI * 2.0 * (side + 0.5) / SIDES;
		double r = this.thick[ring] + more;
		return this.spine[ring].add(this.left[ring].scale(Math.cos(a) * r)).add(this.up[ring].scale(Math.sin(a) * r)).toVector3f();
	}

	/** The hull from outside: plates, burnt and torn where the wall is, a flat back with things on it. (The pen is one of open space.) */
	void hull(MeshBuilder b, int from, int to) {
		this.outside();
		boolean station = this.style == Style.STATION;
		int step = 2;

		for (int i = from; i < Math.min(to, this.rings - 1); i += step) {
			int k = Math.min(this.rings - 1, i + step);

			if (this.torn[i] > 0.9F && this.torn[k] > 0.9F) {
				continue;
			}

			float torn = Math.max(this.torn[i], this.torn[k]);

			for (int s = 0; s < SIDES; s++) {
				double a = Math.PI * 2.0 * (s + 1.0) / SIDES;
				int h = Math.floorMod(i * 29 + s * 53 + this.seed * 7, 97);

				if (this.open(i, Math.cos(a), Math.sin(a)) || h < torn * 80.0F - 6.0F) {
					continue;
				}

				Vector3f p = this.shell(i, s, 0.0);
				Vector3f q = this.shell(k, s, 0.0);
				Vector3f r = this.shell(k, s + 1, 0.0);
				Vector3f t = this.shell(i, s + 1, 0.0);
				Vector3f out = new Vector3f(p).add(r).mul(0.5F).sub(this.spine[i].lerp(this.spine[k], 0.5).toVector3f()).normalize();
				float shade = 0.86F + 0.04F * (h % 5);
				b.layer(Layer.SOLID).worldLight().colour(Sparks.shade(station ? s % 4 == 1 ? 0xD8CDB6 : 0xC6C2B8 : h % 9 == 0 ? 0x5E5450 : 0x868A90, shade));
				b.twoSided(torn > 0.1F || this.open[i] > 0.02F);
				com.phiro.sabercraft.client.voyage.craft.Capital.sheet(b, 11.0F, p, q, r, t, out);
				b.twoSided(false);

				// The cut edge of the trench, so that the hull has a thickness.
				for (int e = 0; e < 2; e++) {
					double n = Math.PI * 2.0 * (s + (e == 0 ? 0.0 : 2.0)) / SIDES;

					if (this.open(i, Math.cos(n), Math.sin(n))) {
						Vector3f in = this.corner(i, e == 0 ? s : s + 1, 0.0);
						Vector3f on = this.corner(k, e == 0 ? s : s + 1, 0.0);
						b.colour(0x6A6C70).fit(ShipsTiles.CAPITAL_TRENCH).twoSided(true).quad(new Vector3f(e == 0 ? p : t), new Vector3f(e == 0 ? q : r), on, in, 0, 0, 1, 0.6F, new Vector3f(0.0F, 1.0F, 0.0F)).twoSided(false);
					}
				}

				if (h % 4 == 1) {
					// Something on it: a hatch, a housing, a mast.
					Vector3f m = new Vector3f(p).add(q).add(r).add(t).mul(0.25F);
					float high = 1.2F + h % 7 * 0.45F;
					Vector3f top = new Vector3f(m).add(new Vector3f(out).mul(high));
					b.colour(station ? 0xA8A294 : 0x64686E).fit(ShipsTiles.CAPITAL_TRENCH).can(new Vector3f(m).sub(new Vector3f(out).mul(0.8F)), new Vector3f(out).mul(high), 2.4F + h % 3, 1.6F + h % 3, 6, 2.0F, false, true);

					if (h % 8 == 1) {
						b.fit(ShipsTiles.PLATE).pipe(0.22F, 4, top.x, top.y, top.z, top.x + out.x * 9.0F, top.y + out.y * 9.0F, top.z + out.z * 9.0F);
					}

					if (station) {
						b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(0xFFD8A0).can(top, new Vector3f(out).mul(0.25F), 0.5F, 0.4F, 6, 1.0F, false, true);
					}
				}
			}
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	private void rib(MeshBuilder b, int i, boolean station) {
		boolean thick = i % (station ? 4 : 5) == 0;

		if (!thick && (station || i % 5 != 3)) {
			return;
		}

		float in = thick ? -1.0F : -0.45F;
		float deep = thick ? 0.7F : 0.35F;
		Vec3 way = this.way[i];
		b.layer(Layer.SOLID).fullBright();

		for (int s = 0; s < SIDES; s++) {
			if (!station && this.torn[i] > 0.3F && Math.floorMod(i * 3 + s * 7 + this.seed, 9) < 3) {
				continue;
			}

			double a = Math.PI * 2.0 * (s + 1.0) / SIDES;

			if (!station && (this.open(i, Math.cos(a), Math.sin(a)) && Math.floorMod(i * 7 + s * 5, 11) < 5 || !thick && this.gash(i, s) != null)) {
				// (Over the trench most of its frames are broken.)
				continue;
			}

			Vector3f p = this.corner(i, s, in);
			Vector3f q = this.corner(i, s + 1, in);
			Vector3f po = this.corner(i, s, 0.2);
			Vector3f qo = this.corner(i, s + 1, 0.2);
			Vector3f d = way.scale(deep).toVector3f();
			Vector3f to = this.at[i].toVector3f().sub(new Vector3f(p).add(q).mul(0.5F)).normalize();
			b.fit(ShipsTiles.CAPITAL_TRENCH).colour(this.lit(i, station ? 0xAEB4BE : 0x9A948C));
			b.quad(new Vector3f(p).sub(d), new Vector3f(p).add(d), new Vector3f(q).add(d), new Vector3f(q).sub(d), 0, 0, 0.4F, 1, to);
			b.colour(Sparks.shade(this.lit(i, station ? 0xAEB4BE : 0x9A948C), 0.75F));
			b.quad(new Vector3f(p).sub(d), new Vector3f(q).sub(d), new Vector3f(qo).sub(d), new Vector3f(po).sub(d), 0, 0, 1, 0.4F, way.scale(-1.0).toVector3f());
			b.quad(new Vector3f(p).add(d), new Vector3f(q).add(d), new Vector3f(qo).add(d), new Vector3f(po).add(d), 0, 0, 1, 0.4F, way.toVector3f());
		}
	}

	private void pipes(MeshBuilder b, int i) {
		for (int k = 0; k < 3; k++) {
			int s = Math.floorMod(this.seed + k * 4 + i / 24, SIDES);

			if (!this.there(i, s) || Math.floorMod(i * 11 + k * 5, 13) == 0) {
				continue;
			}

			Vector3f p = new Vector3f(this.corner(i, s, -0.4)).lerp(this.corner(i, s + 1, -0.4), 0.5F);
			Vector3f q = new Vector3f(this.corner(i + 1, s, -0.4)).lerp(this.corner(i + 1, s + 1, -0.4), 0.5F);
			b.layer(Layer.SOLID).fullBright().fit(k == 0 ? ShipsTiles.COPPER : ShipsTiles.PLATE).colour(this.lit(i, 0xC0B8AE)).pipe(k == 0 ? 0.34F : 0.22F, 5, p.x, p.y, p.z, q.x, q.y, q.z);
		}
	}

	/** The doors and whatever else moves. */
	void moving(MeshBuilder b, double time, Vec3 eye, double see) {
		if (this.style == Style.WRECK) {
			this.alive(b, time, eye);
		}

		for (Bar bar : this.bars) {
			int ring = (int) Mth.clamp(bar.along / STEP, 0, this.rings - 1);

			if (bar.move != Move.STILL && this.at[ring].distanceTo(eye) < see) {
				if (bar.move == Move.WIRE) {
					this.wire(b, bar, ring, time);
				} else {
					this.beam(b, bar, ring, this.off(bar, time));
				}
			}
		}

		for (Gate gate : this.gates) {
			int ring = (int) Mth.clamp(gate.along / STEP, 0, this.rings - 1);

			if (this.at[ring].distanceTo(eye) > see) {
				continue;
			}

			float gap = gap(gate, time);
			float r = this.wide(gate.along) + 1.0F;
			Vector3f way = this.way[ring].toVector3f();

			for (int side = -1; side <= 1; side += 2) {
				double c = Math.cos(gate.angle);
				double s = Math.sin(gate.angle);
				Vec3 a = this.at(gate.along, -s * side * gap - c * r, c * side * gap - s * r);
				Vec3 d = this.at(gate.along, -s * side * gap + c * r, c * side * gap + s * r);
				Vec3 e = this.at(gate.along, -s * side * r * 1.5 + c * r, c * side * r * 1.5 + s * r);
				Vec3 f = this.at(gate.along, -s * side * r * 1.5 - c * r, c * side * r * 1.5 - s * r);
				Vector3f half = new Vector3f(way).mul(0.7F);

				for (int face = -1; face <= 1; face += 2) {
					Vector3f o = new Vector3f(half).mul(face);
					b.layer(Layer.SOLID).fullBright().colour(this.lit(ring, 0xB8BEC8));
					com.phiro.sabercraft.client.voyage.craft.Capital.sheet(b, new Vector3f(a.toVector3f()).add(o), new Vector3f(d.toVector3f()).add(o), new Vector3f(e.toVector3f()).add(o), new Vector3f(f.toVector3f()).add(o),
							new Vector3f(way).mul(face));
				}

				// Its edge: warning paint, a line of light.
				Vector3f edge = new Vector3f(d.toVector3f()).sub(a.toVector3f()).normalize().cross(way).mul(-side);
				b.fit(ShipsTiles.STRIPES).colour(0xE8E0D0).quad(new Vector3f(a.toVector3f()).sub(half), new Vector3f(a.toVector3f()).add(half), new Vector3f(d.toVector3f()).add(half), new Vector3f(d.toVector3f()).sub(half), 0, 0, 1, 1,
						edge);
				b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(0xFF5A40);
				Vector3f p = new Vector3f(a.toVector3f()).sub(new Vector3f(half).mul(1.05F));
				Vector3f q = new Vector3f(d.toVector3f()).sub(new Vector3f(half).mul(1.05F));
				b.pipe(0.12F, 4, p.x, p.y, p.z, q.x, q.y, q.z);
				b.layer(Layer.SOLID).white();
			}
		}
	}
}
