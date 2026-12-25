package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: a curve through points at their times, for everything that flies or rides on rails: a
 * ship coming in, a lift, a gull. {@link #at} is where it is, {@link #way} which way it goes.
 */
public final class Track {
	private final List<Vec3> points = new ArrayList<>();
	private final List<Float> times = new ArrayList<>();
	private float bank = 1.0F;
	private boolean level;
	private float tiltFrom = Float.NaN;
	private float tiltTo;

	private Track() {
	}

	/** Begins at a point. */
	public static Track from(double x, double y, double z) {
		Track track = new Track();
		track.points.add(new Vec3(x, y, z));
		track.times.add(0.0F);
		return track;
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
		return Math.round(this.times.getLast());
	}

	public Vec3 at(float time) {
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
		if (!Float.isNaN(this.tiltFrom)) {
			return new float[] {yaw, Mth.lerp((float) Mth.smoothstep(Mth.clamp(time / Math.max(1.0F, this.times.getLast()), 0.0F, 1.0F)), this.tiltFrom, this.tiltTo), 0.0F};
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
}
