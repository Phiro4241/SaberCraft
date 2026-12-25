package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.voyage.Actor;

/** Phase 34: walking and running, step by step: a foot on the ground goes back exactly as fast as the body goes on. */
final class Gait {
	private Gait() {
	}

	private static void leg(Stance s, Motion m, int side, float w) {
		Build b = m.b;
		float run = m.run;
		float stride = m.strideOfStance();
		float duty = Mth.lerp(run, 0.6F, Math.min(0.36F, 0.78F / stride));
		float ground = stride * duty;
		float middle = Mth.lerp(run, -0.035F, -0.1F);
		float q = m.phase + (side < 0 ? 0.0F : 0.5F);
		q -= Mth.floor(q);
		float limp = side > 0 ? m.b.limp : 0.0F;
		float x = Mth.lerp(run, 0.1F, 0.065F);
		float z;
		float y = Build.ANKLE;
		float pitch;

		if (q < duty) {
			float u = q / duty;
			z = middle + ground * (0.5F - u);
			// The heel strikes, the sole comes down, then the heel comes off and the toes push.
			float strike = 1.0F - Motion.step(0.0F, 0.2F, u);
			float off = Motion.step(Mth.lerp(run, 0.56F, 0.4F), 1.0F, u);
			pitch = -Mth.lerp(run, 20.0F, 6.0F) * strike * (1.0F - limp) + Mth.lerp(run, 42.0F, 52.0F) * off * off * (1.0F - limp * 0.6F);
			float r = pitch * Mth.DEG_TO_RAD;

			if (pitch > 0.0F) {
				// Round the ball of the foot.
				y += Mth.sin(r) * 0.115F;
				z += (1.0F - Mth.cos(r)) * 0.115F + Mth.sin(r) * 0.03F;
			} else {
				// Round the heel.
				y += Mth.sin(-r) * 0.05F;
			}
		} else {
			float u = (q - duty) / (1.0F - duty);
			float from = middle - ground * 0.5F;
			float to = middle + ground * 0.5F;
			float off = Mth.lerp(run, 42.0F, 52.0F);
			float k = u * u * (3.0F - 2.0F * u);
			// It leaves and lands as fast as the ground goes.
			float slope = -ground * (1.0F - duty) / duty;
			float h1 = u * (1.0F - u) * (1.0F - u);
			float h2 = -u * u * (1.0F - u);
			z = Mth.lerp(k, from, to) + (h1 + h2) * slope * 0.7F + 0.04F * (1.0F - u);
			float lift = Mth.lerp(run, 0.075F + 0.02F * Math.min(2.0F, m.speed) * m.b.life, 0.26F);
			float up = Mth.sin((float) Math.pow(u, Mth.lerp(run, 0.72F, 0.68F)) * Mth.PI);
			float r = off * Mth.DEG_TO_RAD;
			y += up * lift + Mth.sin(r) * 0.115F * (1.0F - u) * (1.0F - u) * (1.0F - limp * 0.6F);
			pitch = Mth.lerp(Motion.step(0.0F, 0.75F, u), off * (1.0F - limp * 0.6F), -Mth.lerp(run, 20.0F, 6.0F)) + run * 26.0F * Motion.bell(0.0F, 0.25F, 0.3F, 0.7F, u);
			x += 0.012F * up;
		}

		int f = Stance.foot(side);
		s.v[f] += (side * x - s.v[f]) * w;
		s.v[f + 1] += (y - s.v[f + 1]) * w;
		s.v[f + 2] += (z - s.v[f + 2]) * w;
		s.v[f + Stance.PITCH] += (pitch - s.v[f + Stance.PITCH]) * w;
		s.v[f + Stance.YAW] += (side * Mth.lerp(run, 6.0F, 2.0F) - s.v[f + Stance.YAW]) * w;
		s.v[f + Stance.KNEE] += (Mth.lerp(run, 3.0F, 1.0F) - s.v[f + Stance.KNEE]) * w;
	}

	/** Goes ({@code w}: how much of it is walking, not standing). */
	static void go(Stance s, Motion m, float w) {
		Build b = m.b;
		float run = m.run;
		float p = m.phase * Mth.TWO_PI;
		boolean low = m.pose == Actor.Pose.CROUCH;
		leg(s, m, -1, w);
		leg(s, m, 1, w);
		// The hips: highest over the standing leg, dipping when both feet are down; running it is the other way round.
		float half = m.strideOfStance() * 0.3F;
		float full = 0.643F;
		float dip = 0.645F - Mth.sqrt(Math.max(0.12F, full * full - half * half * 0.8F)) - 0.02F;
		dip = Mth.clamp(dip, 0.012F, 0.1F);
		float bobWalk = -0.008F - dip * (0.5F - 0.5F * Mth.cos(2.0F * (p - 0.3F * Mth.TWO_PI)));
		float bobRun = -0.045F - 0.042F * Mth.cos(2.0F * (p - 0.17F * Mth.TWO_PI));
		float limp = b.limp * 0.035F * Mth.cos(p);
		float hip = Mth.lerp(run, bobWalk, bobRun) - limp;
		float swing = Mth.cos(p);
		float side = Mth.sin(p + 0.3F);
		float swagger = 1.0F + b.swagger;
		float v = Math.min(1.4F, m.speed / 2.0F);

		if (!low) {
			s.v[Stance.HIP_X] = Mth.lerp(w, s.v[Stance.HIP_X], -side * Mth.lerp(run, 0.024F, 0.008F) * swagger);
			s.v[Stance.HIP_Y] = Mth.lerp(w, s.v[Stance.HIP_Y], hip);
			s.v[Stance.HIP_Z] = Mth.lerp(w, s.v[Stance.HIP_Z], Mth.lerp(run, 0.0F, 0.02F));
			s.v[Stance.HIP_PITCH] = Mth.lerp(w, s.v[Stance.HIP_PITCH], Mth.lerp(run, 1.5F, 8.0F));
			s.v[Stance.HIP_YAW] = Mth.lerp(w, s.v[Stance.HIP_YAW], swing * Mth.lerp(run, 7.0F, 10.0F) * v);
			s.v[Stance.HIP_ROLL] = Mth.lerp(w, s.v[Stance.HIP_ROLL], -side * Mth.lerp(run, 2.8F, 1.5F) * swagger);
			s.v[Stance.BACK_PITCH] = Mth.lerp(w, s.v[Stance.BACK_PITCH], Mth.lerp(run, 1.5F + 2.0F * v, 7.0F));
			s.v[Stance.BACK_YAW] = Mth.lerp(w, s.v[Stance.BACK_YAW], -swing * Mth.lerp(run, 13.0F, 22.0F) * v);
			s.v[Stance.BACK_ROLL] = Mth.lerp(w, s.v[Stance.BACK_ROLL], side * Mth.lerp(run, 2.8F, 2.0F) * swagger + b.limp * 6.0F * swing);
			s.v[Stance.HEAD_PITCH] = Mth.lerp(w, s.v[Stance.HEAD_PITCH], Mth.lerp(run, -2.5F, -14.0F));
			s.v[Stance.HEAD_YAW] = Mth.lerp(w, s.v[Stance.HEAD_YAW], swing * Mth.lerp(run, 6.0F, 11.0F) * v);
			s.v[Stance.HEAD_ROLL] = Mth.lerp(w, s.v[Stance.HEAD_ROLL], 0.0F);
		} else {
			s.v[Stance.HIP_Y] += Mth.cos(2.0F * p) * 0.015F * w;
			s.v[Stance.HIP_YAW] += swing * 8.0F * w;
			s.v[Stance.BACK_YAW] -= swing * 10.0F * w;
		}

		if (low) {
			return;
		}

		// The arms swing against the legs; running, bent at the elbow.
		float swagger2 = 1.0F + b.swagger * 0.6F;

		for (int k = -1; k <= 1; k += 2) {
			// (a > 0: this arm is ahead. The right foot is ahead at phase 0, then the left arm is.)
			float a = k < 0 ? -swing : swing;
			float lag = Mth.cos(p - 0.35F) * (k < 0 ? -1.0F : 1.0F);
			float reach = (0.09F + 0.1F * v) * swagger2;
			float wx = 0.33F + b.swagger * 0.05F - Math.max(0.0F, lag) * 0.045F;
			float wy = 0.735F + 0.035F * lag * lag + Math.max(0.0F, lag) * 0.045F * v;
			float wz = 0.035F + lag * reach + Math.max(0.0F, lag) * 0.03F;
			float rx = 0.255F - 0.09F * Math.max(0.0F, a) + 0.045F * Math.max(0.0F, -a);
			float ry = 1.03F + 0.2F * a;
			float rz = 0.13F + 0.25F * a;
			int h = Stance.hand(k);
			float x = Mth.lerp(run, wx, rx);
			float y = Mth.lerp(run, wy, ry);
			float z = Mth.lerp(run, wz, rz);
			s.v[h] = Mth.lerp(w, s.v[h], k * x);
			s.v[h + 1] = Mth.lerp(w, s.v[h + 1], y);
			s.v[h + 2] = Mth.lerp(w, s.v[h + 2], z);
			s.v[h + Stance.HANG] = Mth.lerp(w, s.v[h + Stance.HANG], 0.85F * (1.0F - run));
			s.v[h + Stance.EX] = Mth.lerp(w, s.v[h + Stance.EX], k * Mth.lerp(run, 0.3F, 0.35F));
			s.v[h + Stance.EY] = Mth.lerp(w, s.v[h + Stance.EY], Mth.lerp(run, 0.0F, -0.35F));
			s.v[h + Stance.EZ] = Mth.lerp(w, s.v[h + Stance.EZ], -1.0F);
			s.v[h + Stance.OPEN] = 0.0F;
			s.v[h + Stance.WRIST] *= 1.0F - w;
		}
	}
}
