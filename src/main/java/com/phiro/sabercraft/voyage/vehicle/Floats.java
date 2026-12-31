package com.phiro.sabercraft.voyage.vehicle;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: what floats about on the fog and is no wall: buoys on their chains and other boats. Whoever drives
 * into one feels it ({@link RideBody} loses way and is turned aside, on the client that reckons the boat), and it
 * gives way: a buoy swings on its chain and comes back, a boat rocks and drifts off a little.
 */
public final class Floats {
	/** How far a buoy gets from where it is moored (blocks). */
	public static final double CHAIN = 1.3;

	/**
	 * One of them, in the world, seen from above: a line {@code half} to both ends of its middle (0: it is round), {@code wide} thick all round; how fast it
	 * goes (blocks a tick), and the share of its way a boat loses that runs straight into it.
	 */
	public record Floater(int id, double x, double z, double vx, double vz, double yaw, double half, double wide, double heavy) {
	}

	/** What a boat touched: which, how fast it ran into it, and where that pushes it to. */
	public record Bump(int id, double speed, double x, double z) {
	}

	/** How something swings that has been pushed: how far it is from its place, how fast it goes, how it rocks. */
	private static final class Sway {
		double x;
		double z;
		double vx;
		double vz;
		double pitch;
		double roll;
		double vPitch;
		double vRoll;
	}

	private static final class All {
		final Map<String, Sway> sways = new HashMap<>();
	}

	private Floats() {
	}

	/** Whether that is something a boat bumps into without its being a wall. */
	public static boolean is(String look) {
		return look.equals("prop:w_buoy") || look.equals("prop:buoy_big") || Craft.kind(look).equals("fogboat");
	}

	/** One of the actors as it lies in the world, or null: it is none. */
	public static Floater of(int id, String look, double x, double z, float yaw, double speed) {
		double a = Math.toRadians(yaw);
		return Craft.kind(look).equals("fogboat") ? new Floater(id, x, z, -Math.sin(a) * speed, Math.cos(a) * speed, yaw, 1.9, 1.0, 0.75)
				: new Floater(id, x, z, 0.0, 0.0, yaw, 0.0, look.endsWith("big") ? 1.1 : 0.85, 0.55);
	}

	/** Somebody's boat has run into it: {@code way} the direction it is pushed in (one long), {@code speed} blocks a tick. */
	public static void push(VoyageSession s, Actor actor, Vec3 way, double speed) {
		Sway sway = s.data(All.class, All::new).sways.computeIfAbsent(actor.key, key -> new Sway());
		boolean boat = Craft.kind(actor.look).equals("fogboat");
		double gets = speed * (boat ? 0.35 : 0.85);
		sway.vx = Mth.clamp(sway.vx + way.x * gets, -0.5, 0.5);
		sway.vz = Mth.clamp(sway.vz + way.z * gets, -0.5, 0.5);
		// (It leans away from the blow, seen from the way it lies.)
		double a = Math.toRadians(actor.yaw);
		double ahead = -way.x * Math.sin(a) + way.z * Math.cos(a);
		double right = -way.x * Math.cos(a) - way.z * Math.sin(a);
		double hard = speed * (boat ? 7.0 : 16.0);
		sway.vPitch = Mth.clamp(sway.vPitch + ahead * hard, -6.0, 6.0);
		sway.vRoll = Mth.clamp(sway.vRoll + right * hard, -6.0, 6.0);
	}

	/** A tick of something moored: how far it is from its place now (x, z), and how it rocks (y: nose down, w: to the right). */
	public static double[] moored(VoyageSession s, String key) {
		Sway w = s.data(All.class, All::new).sways.get(key);

		if (w == null) {
			return new double[4];
		}

		w.x += w.vx;
		w.z += w.vz;
		double far = Math.hypot(w.x, w.z);
		double pull = far > CHAIN ? 0.30 : 0.012;
		double slack = far > CHAIN ? (far - CHAIN) / far : 1.0;
		// (The chain comes taut: from there on it holds.)
		w.vx = (w.vx - w.x * slack * pull) * (far > CHAIN ? 0.80 : 0.94);
		w.vz = (w.vz - w.z * slack * pull) * (far > CHAIN ? 0.80 : 0.94);
		rocks(w);
		return new double[] {w.x, w.z, w.pitch, w.roll};
	}

	/** A tick of something that drifts: how far it goes in this tick because it was pushed (x, z), and how it rocks. */
	public static double[] adrift(VoyageSession s, String key) {
		Sway w = s.data(All.class, All::new).sways.get(key);

		if (w == null) {
			return new double[4];
		}

		w.vx *= 0.94;
		w.vz *= 0.94;
		rocks(w);
		return new double[] {w.vx, w.vz, w.pitch, w.roll};
	}

	private static void rocks(Sway w) {
		w.vPitch = (w.vPitch - w.pitch * 0.035) * 0.95;
		w.vRoll = (w.vRoll - w.roll * 0.035) * 0.95;
		w.pitch = Mth.clamp(w.pitch + w.vPitch, -38.0, 38.0);
		w.roll = Mth.clamp(w.roll + w.vRoll, -38.0, 38.0);
	}

	/**
	 * Where two lines lie nearest to each other, seen from above (middle, direction one long, half length; both ways): from the
	 * second to the first (x, z), and how far along the first that is (-half..half).
	 */
	static double[] nearest(double x, double z, double dx, double dz, double half, double ox, double oz, double odx, double odz, double other) {
		double rx = x - ox;
		double rz = z - oz;
		double b = dx * odx + dz * odz;
		double c = dx * rx + dz * rz;
		double f = odx * rx + odz * rz;
		double even = 1.0 - b * b;
		double t = even > 1.0E-6 ? Mth.clamp((b * f - c) / even, -half, half) : Mth.clamp(-c, -half, half);
		double u = Mth.clamp(b * t + f, -other, other);
		t = Mth.clamp(b * u - c, -half, half);
		return new double[] {rx + dx * t - odx * u, rz + dz * t - odz * u, t};
	}
}
