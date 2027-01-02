package com.phiro.sabercraft.planet;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;

/**
 * Phase 34: what a surface does when something very great comes up through it. First it swells over whoever
 * comes, then it breaks along the back of them; round the body there stands a torn lip for as long as it
 * is out, and waves run away from it and grow flat. Told once a tick where the body is, by whoever wants to
 * know: the painters of the fog sea and of real water, the boats that lie on it, the sounds.
 * Works with plain numbers, so the server, the picture and the preview tool see the same sea.
 */
public final class Surge {
	/** How much a surface makes of it. */
	public enum Kind {
		/** A wide sea, seen from a boat on it: long, heavy, calm. */
		SEA(2.5, 1.55, 0.24, 78.0, 2.4, 6.5),
		/** A narrow, deep pool: everything at once and higher. */
		POOL(3.1, 1.45, 0.30, 52.0, 1.7, 9.0);

		final double lift;
		final double waves;
		final double speed;
		final double lasts;
		final double broad;
		/** From how deep down one sees it come. */
		final double deep;

		Kind(double lift, double waves, double speed, double lasts, double broad, double deep) {
			this.lift = lift;
			this.waves = waves;
			this.speed = speed;
			this.lasts = lasts;
			this.broad = broad;
			this.deep = deep;
		}
	}

	/** What has just happened. */
	public enum Beat {
		/** The surface begins to rise. */
		SWELLS,
		/** The body comes through it. */
		BREAKS,
		/** It has gone under again. */
		CLOSES
	}

	/** At most so many waves at a time (the painter of the air has room for no more). */
	public static final int MOST = 7;

	/**
	 * One wave round a line (its middle, its way, half its length; 0: round a point): a hump over the line, and a ring so far
	 * away from it. Froth: how torn and white it is, 0 to 1.
	 */
	public record Wave(double x, double z, double wayX, double wayZ, double half, double hump, double wide, double humpFroth, double ring, double broad, double crest, double froth) {
		/** How far from the line. */
		public double away(double px, double pz) {
			double rx = px - this.x;
			double rz = pz - this.z;
			double along = Mth.clamp(rx * this.wayX + rz * this.wayZ, -this.half, this.half);
			return Math.hypot(rx - this.wayX * along, rz - this.wayZ * along);
		}

		public double height(double px, double pz) {
			double d = this.away(px, pz);
			double a = d / this.wide;
			double b = (d - this.ring) / this.broad;
			double high = 0.0;

			if (a < 3.0) {
				high += this.hump * Math.exp(-a * a);
			}

			if (Math.abs(b) < 3.0) {
				high += this.crest * (1.0 - 1.1 * b * b) * Math.exp(-b * b);
			}

			return high;
		}

		public double torn(double px, double pz) {
			double d = this.away(px, pz);
			double a = d / this.wide;
			double b = (d - this.ring) / this.broad;
			return this.humpFroth * Math.exp(-a * a) + this.froth * Math.exp(-b * b * 1.6);
		}
	}

	/** Waves that have been let go. */
	private static final class Ring {
		double x;
		double z;
		double wayX;
		double wayZ;
		double half;
		double from;
		double high;
		double froth;
		int age;
	}

	/** The body: half its length, its half breadth, how high its back stands over its middle and its belly under it. */
	public record Body(double half, double breadth, double back, double belly) {
		/** The great singer of the deep fog. */
		public static final Body SINGER = new Body(28.5, 6.4, 5.3, 6.0);

		/** How thick it is there, 0..1 (from its tail to its brow). */
		public double thick(double at) {
			double t = at / this.half;
			return t > 0.4 ? 1.0 - 0.55 * Mth.square((t - 0.4) / 0.6) : t > -0.15 ? 1.0 : 0.10 + 0.90 * Math.max(0.0, 1.0 + (t + 0.15) / 0.85);
		}
	}

	private final Kind kind;
	private final Body body;
	private final List<Ring> rings = new ArrayList<>();
	private final List<Integer> still = new ArrayList<>();
	private double x;
	private double z;
	private double wayX = 1.0;
	private double wayZ;
	private double half;
	private double girth = 1.0;
	/** The swelling, the breaking and the lip round the body, 0..1: as they were and as they are. */
	private double swell;
	private double swell0;
	private double burst;
	private double burst0;
	private double lip;
	private double lip0;
	private double lastX = Double.NaN;
	private double lastY;
	private double lastZ;
	private double high = -99.0;
	private double climbs;
	/** How hard it comes, 0.35 (it drifts up) to 1.25. */
	private double power = 0.35;
	private boolean out;
	private boolean told;
	private int since;
	private int age;

	public Surge(Kind kind, Body body) {
		this.kind = kind;
		this.body = body;
	}

	public Kind kind() {
		return this.kind;
	}

	/** Whether the body stands out of it now. */
	public boolean out() {
		return this.out;
	}

	/** How far its highest part stands over the surface (negative: under it). */
	public double high() {
		return this.high;
	}

	/** Where it breaks the surface. */
	public double x() {
		return this.x;
	}

	public double z() {
		return this.z;
	}

	/** Half the length, and half the breadth, of the hole it makes in it. */
	public double half() {
		return this.half;
	}

	public double girth() {
		return this.girth;
	}

	public double wayX() {
		return this.wayX;
	}

	public double wayZ() {
		return this.wayZ;
	}

	/** Ticks since it came out or went under. */
	public int since() {
		return this.since;
	}

	/** How hard it comes, 0.35 (it drifts up) to 1.25. */
	public double power() {
		return this.power;
	}

	/** How much the surface has risen over it, 0..1. */
	public double swelling() {
		return this.swell * (1.0 - this.burst);
	}

	/** Whether nothing moves any more. */
	public boolean calm() {
		return this.rings.isEmpty() && this.still.isEmpty() && this.swell < 0.004 && this.lip < 0.004;
	}

	/**
	 * A tick more. The body's middle, where it looks (degrees, as an actor), the height of the surface.
	 *
	 * @return what has just begun, or null
	 */
	public Beat tick(double bx, double by, double bz, double yaw, double pitch, double surface) {
		this.age++;
		this.since++;

		if (Double.isNaN(this.lastX) || Mth.square(bx - this.lastX) + Mth.square(by - this.lastY) + Mth.square(bz - this.lastZ) > 64.0) {
			// (Put there, not come there.)
			this.rings.clear();
			this.still.clear();
			this.swell = this.swell0 = this.burst = this.burst0 = this.lip = this.lip0 = 0.0;
			this.out = false;
			this.told = false;
			this.climbs = 0.0;
			this.power = 0.35;
			this.lastY = by;
			this.lastX = Double.NaN;
		}

		this.climbs += (by - this.lastY - this.climbs) * 0.2;
		this.power += (Mth.clamp(0.3 + 5.5 * Math.abs(this.climbs), 0.35, 1.25) - this.power) * 0.08;
		boolean fresh = Double.isNaN(this.lastX);
		this.lastX = bx;
		this.lastY = by;
		this.lastZ = bz;
		this.look(bx, by, bz, Math.toRadians(yaw), Math.toRadians(pitch), surface, fresh);
		this.swell0 = this.swell;
		this.burst0 = this.burst;
		this.lip0 = this.lip;
		Beat beat = null;
		double near = smooth((this.high + this.kind.deep) / (this.kind.deep - 0.4));
		this.swell += (near - this.swell) * 0.22;

		if (!this.out && this.high > 0.15) {
			this.out = true;
			this.since = 0;
			beat = Beat.BREAKS;

			if (fresh) {
				// (It stood there already.)
				this.burst = this.burst0 = 1.0;
				this.lip = this.lip0 = 0.4;
			} else {
				this.ring(1.0, 1.0);
				this.still.add(this.age + 13);
				this.still.add(this.age + 30);
				this.still.add(this.age + 52);
			}
		} else if (this.out && this.high < -0.5) {
			this.out = false;
			this.since = 0;
			this.told = true;
			beat = Beat.CLOSES;
			this.ring(0.75, 0.8);
			this.still.add(this.age + 18);
			this.still.add(this.age + 40);
		} else if (!this.out && !this.told && near > 0.12 && this.climbs > 0.0) {
			this.told = true;
			beat = Beat.SWELLS;
		} else if (near <= 0.0) {
			this.told = false;
		}

		this.burst += ((this.out ? 1.0 : this.high < -2.0 ? 0.0 : this.burst) - this.burst) * (this.out ? 0.17 : 0.05);
		double hard = this.out ? 0.42 + Math.min(0.58, Math.abs(this.climbs) * 2.2) : 0.0;
		this.lip += (hard - this.lip) * (this.out ? 0.16 : 0.07);

		for (int i = this.still.size() - 1; i >= 0; i--) {
			if (this.still.get(i) <= this.age) {
				int late = this.since;
				this.still.remove(i);
				this.ring(Math.max(0.24, 0.72 - late * 0.008), Math.max(0.2, 0.75 - late * 0.01));
			}
		}

		// Whoever goes on along the surface goes on pushing it away.
		if (this.out && this.since > 60 && this.since % 34 == 0) {
			this.ring(0.30 + Math.min(0.4, Math.abs(this.climbs) * 1.6), 0.35);
		}

		this.rings.removeIf(r -> ++r.age > this.kind.lasts * 2.6);
		return beat;
	}

	/** A tick more, with whoever made it all gone: what is on its way runs out. */
	public void rest() {
		this.swell0 = this.swell;
		this.burst0 = this.burst;
		this.lip0 = this.lip;
		this.swell *= 0.88;
		this.lip *= 0.90;
		this.out = false;
		this.still.clear();
		this.lastX = Double.NaN;
		this.rings.removeIf(r -> ++r.age > this.kind.lasts * 2.6);
	}

	/** Where the body and the surface meet. */
	private void look(double bx, double by, double bz, double yaw, double pitch, double surface, boolean fresh) {
		double level = Math.cos(pitch);
		double fx = -Math.sin(yaw) * level;
		double fy = -Math.sin(pitch);
		double fz = Math.cos(yaw) * level;
		double most = -99.0;
		double sum = 0.0;
		double first = 0.0;
		double square = 0.0;
		double broad = 0.0;

		for (int i = -10; i <= 10; i++) {
			double s = this.body.half * i / 10.0;
			double thick = this.body.thick(s);
			double middle = by + s * fy;
			double top = middle + this.body.back * thick * Math.abs(level) - surface;
			double under = middle - this.body.belly * thick * Math.abs(level) - surface;
			most = Math.max(most, top);
			// How much this part has to do with the surface: most where it is in it, less the deeper it is, nothing once it is over it.
			double w = top > 0.0 ? under < 0.0 ? 1.0 : 0.0 : Math.max(0.0, 1.0 + top / 4.0) * 0.6;

			if (top > 0.0 && Math.abs(fy) > 0.5) {
				// (One who comes up steeply: only the part that is in the surface just now.)
				w = Math.max(0.0, 1.0 - Math.abs(middle - surface) / (this.body.half * 0.11));
			}

			sum += w;
			first += w * s;
			square += w * s * s;
			broad += w * thick;
		}

		this.high = most;
		double at;
		double half;
		double girth;

		if (sum < 0.02) {
			// Nothing near it: over what comes nearest.
			at = fy >= 0.0 ? this.body.half * 0.8 : -this.body.half * 0.2;
			half = 2.0 * level;
			girth = 2.0;
		} else {
			at = first / sum;
			half = Math.sqrt(Math.max(0.0, square / sum - at * at)) * 1.55 * level;
			girth = this.body.breadth * broad / sum * (most < 0.0 ? 1.0 : Math.min(1.0, 0.45 + most * 0.16));
		}

		double tx = bx + fx * at;
		double tz = bz + fz * at;
		double flat = Math.hypot(fx, fz);
		double ease = fresh ? 1.0 : 0.16;
		// (Along with the body at once, along it softly.)
		this.x += (tx - this.x) * (fresh ? 1.0 : 0.30);
		this.z += (tz - this.z) * (fresh ? 1.0 : 0.30);
		this.half += (half - this.half) * ease;
		this.girth += (girth - this.girth) * ease;
		this.wayX = flat < 1.0E-4 ? 1.0 : fx / flat;
		this.wayZ = flat < 1.0E-4 ? 0.0 : fz / flat;
	}

	private void ring(double strength, double froth) {
		Ring r = new Ring();
		r.x = this.x;
		r.z = this.z;
		r.wayX = this.wayX;
		r.wayZ = this.wayZ;
		r.half = this.half;
		r.from = this.girth * 0.8;
		r.high = this.kind.waves * strength * this.power;
		r.froth = froth * Math.min(1.0, 0.3 + 0.7 * this.power);
		this.rings.add(r);
	}

	/** The waves of this moment, the greatest first. */
	public List<Wave> waves(double partial) {
		List<Wave> list = new ArrayList<>();
		double swell = this.swell0 + (this.swell - this.swell0) * partial;
		double burst = this.burst0 + (this.burst - this.burst0) * partial;
		double lip = this.lip0 + (this.lip - this.lip0) * partial;
		double hump = this.kind.lift * this.power * swell * (1.0 - burst) - 0.55 * burst * lip;

		if (Math.abs(hump) > 0.01 || lip > 0.01) {
			list.add(new Wave(this.x, this.z, this.wayX, this.wayZ, this.half, hump, this.girth * 0.75 + 2.2, 0.75 * swell * swell * (1.0 - burst * 0.4), this.girth + 0.9, this.kind.broad * 0.75, this.kind.waves * 0.9 * lip,
					Math.min(1.0, lip * 1.5)));
		}

		List<Wave> away = new ArrayList<>();

		for (Ring r : this.rings) {
			double t = r.age + partial;
			double left = Math.exp(-t / this.kind.lasts);
			double high = r.high * left * Math.min(1.0, t / 7.0);

			if (high > 0.015) {
				away.add(new Wave(r.x, r.z, r.wayX, r.wayZ, r.half, 0.0, 1.0, 0.0, r.from + this.kind.speed * t, this.kind.broad * (1.0 + 0.006 * t), high, r.froth * left * left * Math.min(1.0, t / 4.0)));
			}
		}

		away.sort((a, b) -> Double.compare(b.crest, a.crest));
		list.addAll(away.subList(0, Math.min(away.size(), MOST - list.size())));
		return list;
	}

	/** How much higher the surface stands at a place. */
	public static double height(List<Wave> waves, double x, double z) {
		double sum = 0.0;

		for (Wave wave : waves) {
			sum += wave.height(x, z);
		}

		return sum;
	}

	/** How torn and white it is there, 0..1. */
	public static double froth(List<Wave> waves, double x, double z) {
		double sum = 0.0;

		for (Wave wave : waves) {
			sum += wave.torn(x, z);
		}

		return Mth.clamp(sum, 0.0, 1.0);
	}

	private static double smooth(double t) {
		double c = Mth.clamp(t, 0.0, 1.0);
		return c * c * (3.0 - 2.0 * c);
	}
}
