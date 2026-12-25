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
 * Phase 34: a way through the inside of something large: the torn hull of a cruiser or the shafts of the
 * relay. A line with a wall round it, ribs, beams across, doors that slide and rings that close; it knows
 * how it is drawn and what a ship in it touches. Places on it: how far along (blocks), to the left and up.
 */
final class Route {
	static final double STEP = 5.0;
	static final int SIDES = 12;

	enum Style {
		WRECK, STATION
	}

	/** Beams across: at a place along, their direction (radians), their distance from the middle, half their thickness. */
	record Bar(double along, float angle, float off, float half) {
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
	final List<Bar> bars = new ArrayList<>();
	final List<Gate> gates = new ArrayList<>();
	/** How far the way out (a gate with a negative period) is open: 0..1. */
	float exit;
	/** A way past everything: left and up at each ring. */
	private double[][] lane;
	/** Places on the wall that burn or spark. */
	final List<Vec3> fires = new ArrayList<>();
	private final int seed;

	/** points: x, y, z, radius, how torn (0..1) of each point of the line. */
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
				values.add(new float[] {(float) Mth.lerp(t * t * (3.0 - 2.0 * t), p1[3], p2[3]), (float) Mth.lerp(t, p1[4], p2[4])});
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

		for (int i = 0; i < this.rings; i++) {
			this.way[i] = this.at[Math.min(this.rings - 1, i + 1)].subtract(this.at[Math.max(0, i - 1)]).normalize();
			// (Left: x for one who looks to +z.)
			this.left[i] = new Vec3(0.0, 1.0, 0.0).cross(this.way[i]).normalize();
			this.up[i] = this.way[i].cross(this.left[i]);
			this.wide[i] = with.get(i)[0];
			this.torn[i] = with.get(i)[1];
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
		int k = (int) Mth.clamp(Math.round(along / STEP), 0, this.rings - 1);
		return this.at(along).add(this.left[k].scale(left)).add(this.up[k].scale(up));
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

	/**
	 * What a ship of that size touches on its way from one place to the next: null: nothing; else the way it
	 * is pushed (left, up) and how hard (0: it only grazes the wall, 1: a beam or a door).
	 */
	double @org.jspecify.annotations.Nullable [] touch(Place from, Place to, double size, double time) {
		for (Bar bar : this.bars) {
			if (bar.along >= Math.min(from.along, to.along) - bar.half - size && bar.along <= Math.max(from.along, to.along) + bar.half + size) {
				double nx = -Math.sin(bar.angle);
				double ny = Math.cos(bar.angle);
				double d = to.left * nx + to.up * ny - bar.off;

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
			return new double[] {-to.left / out, -to.up / out, 0.0, to.along};
		}

		return null;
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
					double room = bar.half + 4.6;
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
		int h = (this.seed * 31 + ring) * 73856093 ^ Math.floorMod(side, SIDES) * 19349663;
		h ^= h >>> 13;
		h *= 0x5bd1e995;
		return (h >>> 9 & 1023) / 1023.0F >= (this.torn[ring] + this.torn[Math.min(this.rings - 1, ring + 1)]) * 0.5F;
	}

	/** The lamps of the walls: where, how bright, which colour. */
	private int lamp(int ring) {
		if (this.style == Style.STATION) {
			return ring % 4 == 0 ? 0xD8ECFF : ring % 12 == 2 ? 0xFF5040 : 0;
		}

		int h = new Random(this.seed * 97L + ring).nextInt(100);
		return ring % 5 == 2 && h < 62 ? h < 14 ? 0xFF5038 : 0xFFB060 : 0;
	}

	private float light(int ring) {
		float sum = this.style == Style.STATION ? 0.40F : 0.26F;

		for (int i = Math.max(0, ring - 5); i <= Math.min(this.rings - 1, ring + 5); i++) {
			if (this.lamp(i) != 0) {
				sum += 0.55F / (1.0F + Math.abs(i - ring) * Math.abs(i - ring) * 0.45F);
			}
		}

		return Math.min(1.0F, sum);
	}

	private int lit(int ring, int colour) {
		int tint = 0xFFFFFF;
		int best = 99;

		for (int i = Math.max(0, ring - 4); i <= Math.min(this.rings - 1, ring + 4); i++) {
			if (this.lamp(i) != 0 && Math.abs(i - ring) < best) {
				best = Math.abs(i - ring);
				tint = Sparks.mix(this.lamp(i), 0xFFFFFF, 0.25F + best * 0.18F);
			}
		}

		float k = this.light(ring);
		return Math.round((colour >> 16 & 255) * (tint >> 16 & 255) / 255.0F * k) << 16 | Math.round((colour >> 8 & 255) * (tint >> 8 & 255) / 255.0F * k) << 8
				| Math.round((colour & 255) * (tint & 255) / 255.0F * k);
	}

	/** The walls from one ring to another, everything that does not move. The pen gives no light of its own (no sun in here). */
	void draw(MeshBuilder b, int from, int to) {
		b.layer(Layer.SOLID).fullBright();
		boolean station = this.style == Style.STATION;

		for (int i = from; i < Math.min(to, this.rings - 1); i++) {
			Vec3 middle = this.at[i].lerp(this.at[i + 1], 0.5);

			for (int s = 0; s < SIDES; s++) {
				if (!this.there(i, s)) {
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
				int tile = station ? h < 7 ? ShipsTiles.STATION : ShipsTiles.CAPITAL_TRENCH : this.torn[i] > 0.12F && h < 4 ? ShipsTiles.BURNT : h < 8 ? ShipsTiles.INNER : ShipsTiles.CAPITAL_TRENCH;
				float shade = 0.82F + 0.06F * (h % 4) + (float) in.y * 0.10F;
				int parts = Math.max(1, Math.round(p.distance(t) / 9.0F));

				for (int k = 0; k < parts; k++) {
					Vector3f p1 = new Vector3f(p).lerp(t, k / (float) parts);
					Vector3f t1 = new Vector3f(p).lerp(t, (k + 1) / (float) parts);
					Vector3f q1 = new Vector3f(q).lerp(r, k / (float) parts);
					Vector3f r1 = new Vector3f(q).lerp(r, (k + 1) / (float) parts);
					b.layer(Layer.SOLID).fit(tile).colour(Sparks.shade(this.lit(i, station ? 0xD4DAE2 : 0xC8C4BC), shade));
					b.twoSided(this.torn[i] > 0.1F).quad(p1, q1, r1, t1, 0, 0, 1, 1, in).twoSided(false);

					if (station && tile == ShipsTiles.STATION && s % 3 == 0) {
						b.layer(Layer.GLOW).fit(ShipsTiles.STATION_GLOW).colour(i / 6 % 2 == 0 ? 0xBFE2FF : 0xFFC890).quad(p1, q1, r1, t1, 0, 0, 1, 1, in);
					}
				}
			}

			this.rib(b, i, station);
			this.pipes(b, i);
			int lamp = this.lamp(i);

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

			if (ring < from || ring >= to) {
				continue;
			}

			float r = this.wide(bar.along);
			double reach = Math.sqrt(Math.max(1.0, r * r - bar.off * bar.off)) + 1.0;
			double c = Math.cos(bar.angle);
			double s = Math.sin(bar.angle);
			Vec3 p = this.at(bar.along, -s * bar.off - c * reach, c * bar.off - s * reach);
			Vec3 q = this.at(bar.along, -s * bar.off + c * reach, c * bar.off + s * reach);
			b.layer(Layer.SOLID).fullBright().fit(station ? ShipsTiles.CAPITAL_TRENCH : ShipsTiles.PLATE).colour(this.lit(ring, station ? 0xC8CED6 : 0xB8A898));
			b.pipe(bar.half, 6, (float) p.x, (float) p.y, (float) p.z, (float) q.x, (float) q.y, (float) q.z);
			// What makes it seen in time: a band of warning paint round its middle, small lamps on it.
			Vector3f a = p.lerp(q, 0.38).toVector3f();
			Vector3f d = p.lerp(q, 0.62).toVector3f();
			b.fit(ShipsTiles.STRIPES).colour(0xE8E0D0).pipe(bar.half * 1.06F, 6, a.x, a.y, a.z, d.x, d.y, d.z);
			b.layer(Layer.LIGHT).twoSided(true).fit(EffectsTiles.DOT).colour(0xB85A28);

			for (int k = 0; k < 2; k++) {
				Vec3 m = p.lerp(q, k == 0 ? 0.36 : 0.64).add(this.way[ring].scale(-bar.half * 1.3));
				Sparks.board(b, (float) m.x, (float) m.y, (float) m.z, 1.5F, 0.0F, this.left[ring].toVector3f(), this.up[ring].toVector3f(), this.way[ring].toVector3f());
			}

			b.twoSided(false).layer(Layer.SOLID).white();
		}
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

	/** The doors, which move. */
	void moving(MeshBuilder b, double time, Vec3 eye, double see) {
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
