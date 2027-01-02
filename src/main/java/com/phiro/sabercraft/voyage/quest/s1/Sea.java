package com.phiro.sabercraft.voyage.quest.s1;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.Wildlife;

/**
 * Phase 34: the boat at night: the player at the tiller, Bo in the bow. What the server knows of the
 * way it goes, where Bo looks, how loud the engine is, and the edge of the water one stays in.
 */
final class Sea {
	/** Faster than that, and everything down there hears it. */
	static final double LOUD = 0.33;
	/** So slow the boat only lies there. */
	static final double STILL = 0.12;
	static final double FOG = VoyageSession.tideHeight(1.0F) + 0.3;
	private static final Vec3 MIDDLE = new Vec3(598.0, 0.0, 494.0);
	private static final double WIDE = 92.0;

	/** How the boat goes. */
	static final class Trim {
		Vec3 last = Vec3.ZERO;
		/** Which way (level, one long). */
		Vec3 way = new Vec3(1.0, 0.0, 0.0);
		double speed;
		/** How long it has lain still, how long it has been loud (ticks). */
		int still;
		int loud;
		/** What Bo looks at; null: ahead. */
		@Nullable Vec3 eyes;
		boolean points;
	}

	private Sea() {
	}

	static Trim trim(VoyageSession s) {
		return s.data(Trim.class, Trim::new);
	}

	static Where on(double x, double z, float yaw) {
		return new Where(Where.PLANET, new Vec3(x, FOG, z), yaw);
	}

	/** Both aboard, whether the stage goes on from the one before or begins here. */
	static void aboard(VoyageSession s, Where where, boolean dark) {
		if (!Vehicles.boating(s) || s.restored()) {
			Vehicles.boat(s, where, true);
			Trim trim = trim(s);
			trim.last = where.at();
			trim.speed = 0.0;
			float rad = (float) Math.toRadians(where.yaw());
			trim.way = new Vec3(-Math.sin(rad), 0.0, Math.cos(rad));
			s.fade(0, 12, 26, "");
		}

		Actor bo = s.actor("bo");

		if (bo == null || !bo.quest.equals("s1")) {
			bo = s.cast("bo", new Where(Where.PLANET, s.pos().add(0.0, 0.1, 2.0), where.yaw()));
		}

		bo.stop();
		bo.attentive = false;
		bo.talk = "";
		bo.talks = false;
		bo.pose(Actor.Pose.STAND).hold("").act("");
		Vehicles.with(s, "bo");
		s.set("tmp.boat.dark", dark);
		// (What lives out there this night is told here; nobody comes to hunt.)
		Wildlife.quiet(s, true);
	}

	/** Ashore again. */
	static void ashore(VoyageSession s) {
		Vehicles.with(s, null);
		Vehicles.off(s);
		s.unset("tmp.boat.dark");
		s.unset("tmp.boat.dead");
	}

	/** Every tick of every stage out there. */
	static Trim tick(VoyageSession s) {
		Trim trim = trim(s);
		Vec3 me = s.pos();
		Vec3 step = me.subtract(trim.last);
		double speed = Math.hypot(step.x, step.z);
		trim.last = me;

		if (speed < 3.0) {
			trim.speed += (speed - trim.speed) * 0.25;

			if (speed > 0.05) {
				trim.way = trim.way.scale(0.9).add(step.x / speed * 0.1, 0.0, step.z / speed * 0.1).normalize();
			}
		}

		trim.still = trim.speed < STILL ? trim.still + 1 : 0;
		trim.loud = trim.speed > LOUD ? trim.loud + 1 : 0;
		bow(s, trim, me);
		edge(s, me);
		return trim;
	}

	/** (Where he stands is the client's business: it knows the boat. Here only which way he looks.) */
	private static void bow(VoyageSession s, Trim trim, Vec3 me) {
		Actor bo = s.actor("bo");

		if (bo == null) {
			return;
		}

		bo.x = me.x + trim.way.x * 2.6;
		bo.y = me.y;
		bo.z = me.z + trim.way.z * 2.6;
		Vec3 to = trim.eyes != null ? trim.eyes : bo.pos().add(trim.way.scale(10.0));
		float yaw = Where.look(bo.pos(), to);
		bo.yaw += Mth.clamp(Mth.wrapDegrees(yaw - bo.yaw), -9.0F, 9.0F);
		bo.headYaw = bo.yaw;
		bo.headPitch = 6.0F;
	}

	/** Bo turns to something, and shows it if it is worth it. */
	static void looks(VoyageSession s, @Nullable Vec3 at, String act) {
		trim(s).eyes = at;
		Actor bo = s.actor("bo");

		if (bo != null && !bo.act.equals(act)) {
			bo.act(act);
		}
	}

	/** The fog draws whoever strays back; far out one begins again. */
	private static void edge(VoyageSession s, Vec3 me) {
		double off = Math.hypot(me.x - MIDDLE.x, me.z - MIDDLE.z);

		if (off > WIDE + 45.0) {
			s.fail("fail.s1.lost");
		} else if (off > WIDE && s.every("s1.edge", 4)) {
			Vehicles.drag(s, new Vec3(MIDDLE.x - me.x, 0.0, MIDDLE.z - me.z).normalize().scale(0.05), 0.08);

			if (s.every("s1.edge.wind", 60)) {
				s.sound("voyage.fog_wind", me, 0.8F, 0.8F);
			}
		}
	}

	static double flat(Vec3 a, Vec3 b) {
		return Math.hypot(a.x - b.x, a.z - b.z);
	}
}
