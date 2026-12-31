package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.voyage.Actor;

/**
 * Phase 34: fighting: how weapons are held, raised and brought down, and what a hit does to a body.
 * An attack has a pose it is wound up to, one it passes and one it ends in.
 */
final class Fighting {
	private Fighting() {
	}

	private static final ThreadLocal<Stance> A = ThreadLocal.withInitial(Stance::new);
	private static final ThreadLocal<Stance> B = ThreadLocal.withInitial(Stance::new);

	private static boolean gun(Motion m) {
		return m.right != null && (m.right.hold == Things.Hold.RIFLE || m.right.is("pistol"));
	}

	private static boolean rifle(Motion m) {
		return m.right != null && m.right.hold == Things.Hold.RIFLE;
	}

	private static boolean heavy(Motion m) {
		return m.right != null && (m.right.is("archammer") || m.right.hold == Things.Hold.POLE);
	}

	/** Whether {@code m.act} is one of these; then the stance is changed. */
	static boolean act(Stance s, Motion m) {
		String act = m.act;
		float still = m.still;
		float t = m.t + m.own * 10.0F;

		if (act.startsWith("windup")) {
			float k = m.a.progress() > 0.0F ? m.a.progress() : Mth.clamp(m.age / 0.55F, 0.0F, 1.0F);
			Stance to = A.get();
			ready(s, m, still);
			to.set(s);
			wound(to, m, kind(act), still);
			float shake = Math.max(0.0F, k - 0.7F) * 3.0F * Mth.sin(m.t * 47.0F);
			to.add(Stance.BACK_YAW, shake * 0.8F);
			to.v[Stance.HAND_R + 1] += shake * 0.004F;
			s.toward(to, Motion.smooth(k * 1.15F));
			s.v[Stance.BROW] = -1.0F;
			return true;
		}

		if (act.startsWith("strike")) {
			strike(s, m, kind(act), still);
			return true;
		}

		switch (act) {
			case "guard" -> guard(s, m, still);
			case "ready" -> ready(s, m, still);
			case "aim" -> aim(s, m, still, 0.0F);
			case "fire" -> aim(s, m, still, (float) Math.exp(-m.age * 11.0F));
			case "reload" -> {
				aim(s, m, still, 0.0F);
				float c = Mth.clamp(m.age / 1.6F, 0.0F, 1.0F);
				float low = Motion.bell(0.0F, 0.15F, 0.85F, 1.0F, c);
				Stance to = A.get();
				to.set(s);
				to.hand(-1, 0.16F, 1.06F, 0.24F).wrist(-1, -0.4F, 0.35F, 0.85F, -0.45F, 0.85F, 0.0F);
				to.add(Stance.HEAD_PITCH, 19.0F);
				to.v[Stance.LOOK] = 0.2F;
				// The left hand takes the old one out, fetches another from the belt, pushes it home.
				float belt = Motion.bell(0.3F, 0.42F, 0.5F, 0.62F, c);
				to.v[Stance.BOTH] = 1.0F - Math.max(belt, Motion.bell(0.18F, 0.26F, 0.62F, 0.7F, c));
				to.hand(1, Mth.lerp(belt, 0.12F, 0.24F), Mth.lerp(belt, 1.06F, 0.84F), Mth.lerp(belt, 0.38F, 0.1F)).hangs(1, 0.0F).elbow(1, 0.9F, -0.4F, -0.4F).wrist(1, -0.7F, 0.1F, 0.6F, 0.0F, 1.0F, 0.0F);
				s.toward(to, low);
			}
			case "block" -> block(s, m, still);
			case "lock" -> lock(s, m, still);
			case "cast" -> {
				ready(s, m, still);
				float k = Motion.step(0.0F, 0.18F, m.age);
				float shake = Mth.sin(m.t * 37.0F) * 0.006F;
				s.hand(1, 0.16F, 1.33F + shake, Mth.lerp(k, 0.3F, 0.62F)).hangs(1, 0.0F).belongs(1, 0.0F, 0.0F).elbow(1, 0.6F, -0.8F, 0.0F).wrist(1, 0.0F, 0.75F, 0.6F, -0.9F, 0.2F, 0.0F).open(1, 1.0F);
				s.add(Stance.BACK_YAW, -20.0F);
				s.add(Stance.HEAD_YAW, 18.0F);
				s.v[Stance.BROW] = -1.0F;
			}
			case "push", "forcepush" -> {
				if (!m.enemy && !m.act.equals("forcepush")) {
					return false;
				}

				ready(s, m, still);
				float back = Motion.bell(0.0F, 0.1F, 0.12F, 0.2F, m.age);
				float out = Motion.step(0.13F, 0.24F, m.age) * (1.0F - Motion.step(0.6F, 1.0F, m.age));
				float z = 0.3F - 0.14F * back + 0.32F * out;
				s.hand(1, 0.13F, 1.3F, z).hangs(1, 0.0F).belongs(1, 0.0F, 0.0F).elbow(1, 0.7F, -0.7F, 0.0F).wrist(1, 0.0F, 0.9F, 0.35F, -0.95F, 0.1F, 0.0F).open(1, 1.0F);
				s.add(Stance.BACK_PITCH, -9.0F * back + 11.0F * out);
				s.add(Stance.BACK_YAW, 16.0F * back - 24.0F * out);
				s.add(Stance.HIP_Z, 0.08F * out * still);
				s.face(-1.0F, -0.6F, out > 0.5F ? 1.0F : 0.0F, 0.0F);
			}
			case "pull" -> {
				ready(s, m, still);
				float out = Motion.bell(0.0F, 0.14F, 0.2F, 0.42F, m.age);
				s.hand(1, 0.16F, 1.24F, 0.24F + 0.38F * out).hangs(1, 0.0F).belongs(1, 0.0F, 0.0F).elbow(1, 0.8F, -0.6F, -0.3F).wrist(1, 0.0F, 0.4F - 0.3F * out, 0.9F, 0.9F, 0.3F, 0.0F).open(1, out);
				s.add(Stance.BACK_PITCH, 9.0F * out - 5.0F);
				s.add(Stance.BACK_YAW, 18.0F - 36.0F * out);
			}
			case "leap" -> {
				ready(s, m, still);
				float up = Motion.step(0.05F, 0.25F, m.age);
				s.hips(0.0F, Mth.lerp(up, -0.2F, 0.06F), 0.0F, 14.0F, 0.0F, 0.0F);
				s.back(12.0F, 0.0F, 0.0F);
				s.head(-20.0F, 0.0F, 0.0F);
				s.foot(-1, 0.12F, Build.ANKLE + 0.33F * up, -0.27F * up, 45.0F * up, 5.0F, 6.0F);
				s.foot(1, 0.13F, Build.ANKLE + 0.42F * up, 0.17F * up, 18.0F * up, 5.0F, 12.0F);
				wound(s, m, "overhead", 0.0F);
			}
			case "land" -> {
				ready(s, m, still);
				float low = 1.0F - Motion.step(0.15F, 0.55F, m.age);
				s.add(Stance.HIP_Y, -0.24F * low);
				s.add(Stance.HIP_Z, -0.05F * low);
				s.add(Stance.BACK_PITCH, 27.0F * low);
				s.add(Stance.HEAD_PITCH, -24.0F * low);

				if (m.right == null || !m.right.both) {
					Stance to = A.get();
					to.set(s);
					to.hand(1, 0.24F, 0.16F, 0.36F).belongs(1, 1.0F, 0.0F).hangs(1, 0.0F).open(1, 1.0F).wrist(1, 0.0F, -0.4F, 0.9F, -0.9F, 0.0F, 0.0F);
					s.toward(to, low * 0.85F);
				}
			}
			case "throw" -> {
				ready(s, m, still);
				Stance to = A.get();
				to.set(s);
				wound(to, m, "throw", still);
				s.toward(to, Motion.step(0.0F, 0.3F, m.age));
				ended(to, m, "throw", still);
				s.toward(to, Motion.step(0.34F, 0.5F, m.age) * (1.0F - Motion.step(0.75F, 1.1F, m.age)));
			}
			case "stagger" -> {
				float w = Mth.sin(t * 3.3F);
				float w2 = Mth.sin(t * 5.1F + 1.0F);
				s.add(Stance.BACK_PITCH, 14.0F + 5.0F * w2);
				s.add(Stance.BACK_ROLL, 8.0F * w);
				s.add(Stance.HEAD_PITCH, 12.0F + 5.0F * w);
				s.add(Stance.HEAD_ROLL, -9.0F * w2);
				s.add(Stance.HIP_X, 0.055F * w * still);
				s.add(Stance.HIP_Y, (-0.075F + 0.02F * w2) * still);
				s.v[Stance.FOOT_L + 2] += 0.13F * still;
				s.v[Stance.FOOT_R + 2] -= 0.13F * still;
				s.hand(1, 0.44F + 0.05F * w, 1.05F + 0.09F * w2, 0.21F).hangs(1, 0.0F).elbow(1, 0.6F, -0.2F, -0.7F).open(1, 0.8F).loose(1);

				if (m.right == null || m.right.carry < 2 && !m.right.both) {
					s.hand(-1, 0.42F - 0.05F * w2, 0.92F - 0.07F * w, 0.17F).hangs(-1, 0.0F).elbow(-1, 0.6F, -0.2F, -0.7F).loose(-1);
				}

				s.v[Stance.BOTH] = 0.0F;
				s.v[Stance.LOOK] = 0.3F;
				s.face(0.6F, -0.8F, 1.0F, w > 0.2F ? 1.0F : 0.0F);
			}
			case "beaten" -> {
				// Bent over, the hands on the knees, done.
				float pant = Mth.sin(t * 3.7F);
				s.v[Stance.BACK_PITCH] = 34.0F + pant * 3.0F;
				s.v[Stance.HEAD_PITCH] = -6.0F - pant * 2.0F;

				if (still > 0.0F) {
					s.hips(0.0F, -0.1F * still, -0.13F * still, 21.0F * still, 0.0F, 0.0F);
					s.foot(-1, 0.16F, Build.ANKLE, 0.0F, 0.0F, 12.0F, 12.0F);
					s.foot(1, 0.16F, Build.ANKLE, 0.05F, 0.0F, 12.0F, 12.0F);
				}

				for (int side = -1; side <= 1; side += 2) {
					if (side < 0 && m.right != null && m.right.carry < 2) {
						s.hand(-1, 0.33F, 0.8F, 0.12F).hangs(-1, 1.0F).loose(-1);
					} else {
						s.hand(side, 0.17F, 0.5F, 0.16F).belongs(side, 1.0F, 0.0F).hangs(side, 0.0F).elbow(side, 0.8F, 0.0F, -0.5F).wrist(side, -0.2F, -0.5F, 0.8F, -0.9F, 0.2F, 0.2F).open(side, 0.7F);
					}
				}

				s.v[Stance.BOTH] = 0.0F;
				s.v[Stance.LOOK] = 0.55F;
				s.face(-0.4F, -0.7F, pant > 0.0F ? 1.0F : 0.0F, 0.0F);
			}
			case "taunt" -> {
				float k = Motion.bell(0.0F, 0.15F, 0.55F, 0.8F, (m.age % 2.6F) / 2.6F);
				float curl = 0.5F + 0.5F * Mth.sin(m.age * 11.0F);
				s.hand(1, 0.3F, 1.16F, 0.3F + 0.16F * k).hangs(1, 0.0F).belongs(1, 0.0F, 0.0F).elbow(1, 0.6F, -0.8F, -0.2F).wrist(1, 0.0F, 0.2F + 0.9F * curl * k, 0.9F - 0.8F * curl * k, 1.0F, 0.0F, 0.0F).open(1,
						1.0F - 0.7F * curl);
				s.v[Stance.BOTH] = 0.0F;

				if (m.right != null && !m.right.is("lute")) {
					s.hand(-1, 0.5F, 1.0F, 0.12F).hangs(-1, 0.0F).elbow(-1, 0.6F, -0.3F, -0.7F);
					Carry.blade(s, m, -1, 0.55F, 0.35F, 0.6F);
				}

				s.add(Stance.BACK_PITCH, -7.0F * k);
				s.add(Stance.HEAD_PITCH, -8.0F * k);
				s.add(Stance.HEAD_ROLL, 9.0F * k);
				s.face(-0.7F, 0.8F, k > 0.5F && curl > 0.5F ? 1.0F : 0.0F, 0.0F);
			}
			default -> {
				return false;
			}
		}

		return true;
	}

	private static String kind(String act) {
		int dot = act.indexOf('.');
		String name = dot < 0 ? "" : act.substring(dot + 1);

		return switch (name) {
			case "sweep", "slash", "side", "cut", "slice" -> "sweep";
			case "backhand", "slash2", "back", "return" -> "backhand";
			case "thrust", "stab", "lunge", "poke" -> "thrust";
			case "spin", "whirl", "circle" -> "spin";
			case "bash", "shield", "butt" -> "bash";
			case "kick" -> "kick";
			case "punch", "claw", "grab" -> "punch";
			case "jab" -> "jab";
			case "hook" -> "hook";
			case "lowsweep" -> "lowsweep";
			case "tackle" -> "tackle";
			case "throw", "saberthrow", "toss" -> "throw";
			case "rise", "uppercut", "rising" -> "rise";
			case "leap", "dive" -> "leap";
			default -> "overhead";
		};
	}

	/** The feet apart, one ahead, the knees loose. */
	private static void fighter(Stance s, float still, float low) {
		if (still <= 0.0F) {
			return;
		}

		s.v[Stance.HIP_Y] = Mth.lerp(still, s.v[Stance.HIP_Y], -0.05F - low);
		s.v[Stance.HIP_X] *= 1.0F - still;
		s.v[Stance.HIP_YAW] = Mth.lerp(still, s.v[Stance.HIP_YAW], -14.0F);
		s.v[Stance.HIP_ROLL] *= 1.0F - still;
		s.v[Stance.BACK_YAW] += 8.0F * still;
		s.v[Stance.HEAD_YAW] += 6.0F * still;
		int r = Stance.FOOT_R;
		int l = Stance.FOOT_L;
		s.v[r] = Mth.lerp(still, s.v[r], -0.16F);
		s.v[r + 2] = Mth.lerp(still, s.v[r + 2], -0.17F);
		s.v[r + Stance.YAW] = Mth.lerp(still, s.v[r + Stance.YAW], -32.0F);
		s.v[l] = Mth.lerp(still, s.v[l], 0.13F);
		s.v[l + 2] = Mth.lerp(still, s.v[l + 2], 0.17F);
		s.v[l + Stance.YAW] = Mth.lerp(still, s.v[l + Stance.YAW], 4.0F);
	}

	/** Watchful: the weapon in both hands, not raised. */
	private static void guard(Stance s, Motion m, float still) {
		if (m.right != null && !gun(m) && m.right.hold != Things.Hold.POLE) {
			ready(s, m, still);
			return;
		}

		fighter(s, still * 0.6F, 0.0F);
		float scan = Moves.plateau(m, 0.22F, 80) * 26.0F * (Math.abs(m.turn) < 5.0F ? 1.0F : 0.0F);
		s.add(Stance.HEAD_YAW, scan);
		s.add(Stance.BACK_YAW, scan * 0.25F);
		s.v[Stance.BROW] = -0.35F;

		if (m.right != null && m.right.is("pistol")) {
			s.hand(-1, 0.07F, 0.99F, 0.27F).hangs(-1, 0.0F).elbow(-1, 0.8F, -0.5F, -0.4F).wrist(-1, -0.2F, -0.55F, 0.75F, 0.0F, 0.8F, 0.5F);
			s.hand(1, 0.02F, 0.97F, 0.3F).hangs(1, 0.0F).elbow(1, 0.8F, -0.5F, -0.4F).wrist(1, -0.6F, -0.3F, 0.65F, 0.2F, 0.8F, 0.3F);
		}
	}

	/** The gun at the cheek, {@code kick}: how much of a shot's blow is left. */
	private static void aim(Stance s, Motion m, float still, float kick) {
		fighter(s, still, 0.0F);
		float sway = m.wander(m.t * 0.9F, 81) * 0.012F;
		float lift = m.wander(m.t * 0.7F, 82) * 0.008F;
		float look = Mth.clamp(m.turn, -70.0F, 70.0F);
		// The body turns with what it aims at, the arms go with the body.
		s.v[Stance.LOOK] = 0.0F;
		s.add(Stance.BACK_YAW, look);
		float up = -m.look;
		float pitch = Mth.sin(up * Mth.DEG_TO_RAD);
		float ahead = Mth.cos(up * Mth.DEG_TO_RAD);

		if (rifle(m)) {
			boolean big = m.right.is("cannon");
			float y = big ? 1.03F : 1.375F;
			float z = big ? 0.17F : 0.27F;
			s.hand(-1, (big ? 0.24F : 0.1F) + sway, y + lift + pitch * z + kick * 0.02F, z * ahead - kick * 0.055F).hangs(-1, 0.0F).belongs(-1, 0.0F, 0.0F).elbow(-1, 0.95F, -0.45F, -0.1F).wrist(-1, -0.02F + sway,
					pitch + lift + kick * 0.13F, ahead, 0.0F, ahead, -pitch).open(-1, 0.0F);
			s.v[Stance.BOTH] = 1.0F;
			s.elbow(1, 0.45F, -0.95F, 0.0F).wrist(1, -0.15F, 0.35F, 0.9F, 0.7F, 0.5F, 0.0F).open(1, 0.0F);

			if (!big) {
				s.add(Stance.HEAD_ROLL, 9.0F);
				s.add(Stance.HEAD_PITCH, 5.0F);
			}
		} else {
			s.hand(-1, 0.05F + sway, 1.4F + lift + pitch * 0.55F + kick * 0.05F, 0.56F * ahead - kick * 0.05F).hangs(-1, 0.0F).belongs(-1, 0.0F, 0.0F).elbow(-1, 0.7F, -0.7F, 0.0F).wrist(-1, 0.0F, pitch + kick * 0.45F,
					ahead, 0.0F, ahead, -pitch).open(-1, 0.0F);

			if (m.left == null) {
				s.hand(1, -0.01F - sway, 1.365F + lift + pitch * 0.53F + kick * 0.04F, 0.53F * ahead - kick * 0.05F).hangs(1, 0.0F).belongs(1, 0.0F, 0.0F).elbow(1, 0.7F, -0.7F, 0.0F).wrist(1, -0.4F, 0.1F, 0.8F, 0.3F, 0.7F, 0.2F)
						.open(1, 0.0F);
			}
		}

		s.add(Stance.HEAD_PITCH, -up * 0.7F);
		s.add(Stance.BACK_PITCH, 5.0F - kick * 5.0F - up * 0.15F);
		s.v[Stance.BROW] = -0.7F;
	}

	/** The weapon up between itself and the other, light on its feet. */
	private static void ready(Stance s, Motion m, float still) {
		if (gun(m)) {
			guard(s, m, still);
			return;
		}

		fighter(s, still, 0.02F + 0.012F * Mth.sin(m.t * 3.1F + m.own * 6.0F));
		float bob = Mth.sin(m.t * 2.2F + m.own * 9.0F) * 0.012F;
		s.add(Stance.BACK_PITCH, 7.0F);
		s.add(Stance.HEAD_PITCH, -5.0F);
		s.v[Stance.BROW] = -0.7F;

		if (heavy(m)) {
			s.hand(-1, 0.19F, 0.98F + bob, 0.2F).hangs(-1, 0.0F).elbow(-1, 0.8F, -0.4F, -0.5F);
			Carry.blade(s, m, -1, -0.45F, 0.75F, 0.5F);

			if (m.left == null) {
				grip(s, m, 1.0F);
			}
		} else if (m.right != null && m.right.hold == Things.Hold.RING) {
			s.hand(-1, 0.21F, 1.04F + bob, 0.33F).hangs(-1, 0.0F).elbow(-1, 0.8F, -0.6F, -0.3F);
			Carry.blade(s, m, -1, -0.5F, 0.86F, 0.1F);
			s.hand(1, 0.28F, 1.12F - bob, 0.27F).hangs(1, 0.0F).elbow(1, 0.7F, -0.7F, -0.3F).open(1, 0.8F).loose(1);
		} else if (m.right != null) {
			// A blade: up before the face, a little to the side.
			s.hand(-1, 0.1F, 1.05F + bob, 0.31F).hangs(-1, 0.0F).elbow(-1, 0.75F, -0.6F, -0.3F);
			Carry.blade(s, m, -1, -0.12F, 0.93F, 0.32F);

			if (m.left == null) {
				grip(s, m, 1.0F);
			}
		} else {
			// Fists.
			s.hand(-1, 0.13F, 1.3F + bob, 0.27F).hangs(-1, 0.0F).elbow(-1, 0.6F, -0.85F, 0.0F).wrist(-1, -0.25F, 0.75F, 0.55F, -0.3F, 0.4F, -0.6F).open(-1, 0.0F);

			if (m.left == null) {
				s.hand(1, 0.13F, 1.27F - bob, 0.38F).hangs(1, 0.0F).elbow(1, 0.6F, -0.85F, 0.0F).wrist(1, -0.25F, 0.75F, 0.55F, -0.3F, 0.4F, -0.6F).open(1, 0.0F);
			}
		}
	}

	/** The left hand under the right one on the same handle. */
	private static void grip(Stance s, Motion m, float k) {
		if (m.left != null || m.right == null || m.right.hold == Things.Hold.RING || m.right.hold == Things.Hold.SHIELD) {
			return;
		}

		if (!m.right.both) {
			m.rig.gripX = 0.0F;
			m.rig.gripY = m.right.is("archammer") ? -0.22F : -0.09F;
			m.rig.gripZ = 0.0F;
			m.gripSet = true;
		}

		s.v[Stance.BOTH] = k;
		int r = Stance.HAND_R;
		int l = Stance.HAND_L;
		s.elbow(1, 0.75F, -0.6F, -0.2F).open(1, 0.0F);

		// Turned as the right one is, mirrored.
		for (int i = Stance.FX; i <= Stance.WRIST; i++) {
			s.v[l + i] = s.v[r + i];
		}

		s.v[l + Stance.FX] = -s.v[r + Stance.FX] - 0.2F;
	}

	/** The pose an attack is wound up to. */
	private static void wound(Stance s, Motion m, String kind, float still) {
		boolean two = m.left == null && m.right != null && m.right.hold != Things.Hold.RING;

		switch (kind) {
			case "sweep" -> {
				s.hand(-1, 0.42F, 1.36F, 0.02F).hangs(-1, 0.0F).elbow(-1, 0.8F, -0.3F, -0.5F);
				Carry.blade(s, m, -1, 0.75F, 0.55F, -0.6F);
				s.add(Stance.BACK_YAW, -46.0F);
				s.add(Stance.HEAD_YAW, 40.0F);
				s.add(Stance.HIP_YAW, -16.0F * still);
				s.add(Stance.HIP_Z, -0.05F * still);
				s.add(Stance.HIP_Y, -0.03F * still);
			}
			case "backhand" -> {
				s.hand(-1, -0.27F, 1.24F, 0.16F).hangs(-1, 0.0F).elbow(-1, 0.3F, -0.5F, 0.8F);
				Carry.blade(s, m, -1, -0.75F, 0.5F, -0.4F);
				s.add(Stance.BACK_YAW, 42.0F);
				s.add(Stance.HEAD_YAW, -34.0F);
				two = false;
			}
			case "thrust" -> {
				s.hand(-1, 0.3F, 1.05F, -0.1F).hangs(-1, 0.0F).elbow(-1, 0.6F, 0.0F, -0.9F);
				Carry.blade(s, m, -1, -0.12F, 0.12F, 1.0F);
				s.hand(1, 0.17F, 1.25F, 0.4F).hangs(1, 0.0F).elbow(1, 0.7F, -0.7F, 0.0F).open(1, 1.0F).loose(1);
				s.add(Stance.BACK_YAW, -34.0F);
				s.add(Stance.HEAD_YAW, 30.0F);
				s.add(Stance.HIP_Z, -0.09F * still);
				s.add(Stance.HIP_Y, -0.05F * still);
				two = false;
			}
			case "spin" -> {
				s.hand(-1, 0.36F, 1.02F, -0.05F).hangs(-1, 0.0F).elbow(-1, 0.8F, 0.0F, -0.6F);
				Carry.blade(s, m, -1, 0.9F, 0.05F, -0.4F);
				s.hand(1, 0.12F, 1.1F, 0.33F).hangs(1, 0.0F).elbow(1, 0.8F, -0.6F, 0.0F).open(1, 0.6F).loose(1);
				s.add(Stance.BACK_YAW, -38.0F);
				s.add(Stance.HEAD_YAW, 34.0F);
				s.add(Stance.HIP_Y, -0.13F * still);
				s.add(Stance.BACK_PITCH, 9.0F);
				two = false;
			}
			case "bash" -> {
				if (m.left != null) {
					s.hand(1, 0.14F, 1.1F, 0.16F).hangs(1, 0.0F).elbow(1, 0.9F, -0.4F, -0.3F);
				} else {
					s.hand(-1, 0.3F, 1.16F, -0.03F).hangs(-1, 0.0F).elbow(-1, 0.7F, -0.2F, -0.8F);
				}

				s.add(Stance.BACK_YAW, m.left != null ? 24.0F : -28.0F);
				s.add(Stance.HEAD_YAW, m.left != null ? -20.0F : 24.0F);
				s.add(Stance.HIP_Z, -0.08F * still);
				s.add(Stance.HIP_Y, -0.05F * still);
				two = false;
			}
			case "kick" -> {
				s.add(Stance.HIP_Y, -0.02F);
				s.add(Stance.HIP_YAW, -12.0F);
				s.back(-3.0F, 10.0F, 0.0F);
				s.foot(-1, 0.13F, 0.4F, 0.12F, 30.0F, 5.0F, 8.0F);
				two = false;
			}
			case "jab" -> {
				// The left hand, short: hardly drawn back.
				s.hand(1, 0.2F, 1.28F, 0.14F).hangs(1, 0.0F).elbow(1, 0.6F, -0.5F, -0.6F).wrist(1, 0.0F, 0.1F, 1.0F, -0.6F, 0.7F, 0.0F).open(1, 0.0F);
				s.add(Stance.BACK_YAW, 22.0F);
				s.add(Stance.HEAD_YAW, -20.0F);
				two = false;
			}
			case "hook" -> {
				// The whole arm out to the side, the shoulder behind it.
				s.hand(-1, 0.56F, 1.28F, -0.16F).hangs(-1, 0.0F).elbow(-1, 0.75F, 0.25F, -0.6F).wrist(-1, 0.3F, 0.2F, 0.9F, -0.4F, 0.8F, 0.0F).open(-1, 0.0F);
				s.add(Stance.BACK_YAW, -48.0F);
				s.add(Stance.BACK_ROLL, 6.0F);
				s.add(Stance.HEAD_YAW, 42.0F);
				s.add(Stance.HIP_YAW, -14.0F * still);
				s.add(Stance.HIP_Y, -0.05F * still);
				two = false;
			}
			case "lowsweep" -> {
				// Down on the left leg, the right one far behind.
				s.add(Stance.HIP_Y, -0.3F);
				s.add(Stance.HIP_YAW, -26.0F);
				s.back(24.0F, -8.0F, 0.0F);
				s.head(-20.0F, 30.0F, 0.0F);
				s.foot(-1, 0.42F, Build.ANKLE + 0.02F, -0.36F, 0.0F, 30.0F, 24.0F);
				s.foot(1, 0.1F, Build.ANKLE, 0.12F, 0.0F, 6.0F, 4.0F);
				s.hand(1, 0.3F, 0.62F, 0.34F).hangs(1, 0.0F).elbow(1, 0.7F, -0.3F, -0.5F).open(1, 0.8F);
				two = false;
			}
			case "tackle" -> {
				// The left shoulder ahead, low, both arms before the chest.
				s.add(Stance.HIP_Y, -0.13F * still);
				s.add(Stance.HIP_Z, -0.1F * still);
				s.back(26.0F, -30.0F, 0.0F);
				s.add(Stance.HEAD_YAW, 26.0F);
				s.add(Stance.HEAD_PITCH, -18.0F);
				s.hand(-1, 0.06F, 1.12F, 0.24F).hangs(-1, 0.0F).elbow(-1, 0.8F, -0.6F, -0.2F).open(-1, 0.0F);
				s.hand(1, 0.02F, 1.2F, 0.3F).hangs(1, 0.0F).elbow(1, 0.8F, -0.4F, 0.4F).open(1, 0.0F);
				two = false;
			}
			case "punch" -> {
				s.hand(-1, 0.31F, 1.2F, -0.08F).hangs(-1, 0.0F).elbow(-1, 0.6F, -0.1F, -0.9F).wrist(-1, 0.0F, 0.1F, 1.0F, -0.6F, 0.7F, 0.0F);
				s.add(Stance.BACK_YAW, -34.0F);
				s.add(Stance.HEAD_YAW, 30.0F);
				two = false;
			}
			case "throw" -> {
				s.hand(-1, 0.38F, 1.62F, -0.24F).hangs(-1, 0.0F).elbow(-1, 0.9F, 0.1F, -0.3F).wrist(-1, 0.1F, 0.8F, -0.5F, 0.3F, 0.5F, 0.8F);
				s.hand(1, 0.2F, 1.35F, 0.5F).hangs(1, 0.0F).elbow(1, 0.6F, -0.8F, 0.0F).open(1, 1.0F).loose(1);
				s.add(Stance.BACK_YAW, -42.0F);
				s.add(Stance.BACK_PITCH, -13.0F);
				s.add(Stance.HEAD_YAW, 36.0F);
				s.add(Stance.HIP_Z, -0.07F * still);
				two = false;
			}
			case "rise" -> {
				s.hand(-1, 0.33F, 0.8F, 0.0F).hangs(-1, 0.0F).elbow(-1, 0.7F, 0.1F, -0.8F);
				Carry.blade(s, m, -1, 0.35F, -0.75F, -0.45F);
				s.add(Stance.BACK_YAW, -28.0F);
				s.add(Stance.BACK_PITCH, 14.0F);
				s.add(Stance.HEAD_YAW, 24.0F);
				s.add(Stance.HIP_Y, -0.13F * still);
			}
			default -> {
				// Overhead: behind the head, the back arched.
				s.hand(-1, 0.1F, 1.86F, -0.02F).hangs(-1, 0.0F).elbow(-1, 0.85F, 0.1F, 0.4F);
				Carry.blade(s, m, -1, 0.05F, 0.45F, -0.85F);
				s.add(Stance.BACK_PITCH, -19.0F);
				s.add(Stance.HEAD_PITCH, 13.0F);
				s.add(Stance.HIP_Z, -0.05F * still);
				s.add(Stance.HIP_Y, 0.02F * still);
			}
		}

		if (two) {
			grip(s, m, 1.0F);
		} else if (m.right != null && !m.right.both) {
			s.v[Stance.BOTH] = 0.0F;
		}

		s.v[Stance.BROW] = -1.0F;
	}

	/** The pose it ends in. */
	private static void ended(Stance s, Motion m, String kind, float still) {
		boolean two = m.left == null && m.right != null && m.right.hold != Things.Hold.RING;
		// A step into it.
		s.add(Stance.HIP_Z, 0.1F * still);
		s.add(Stance.HIP_Y, -0.05F * still);
		s.v[Stance.FOOT_L + 2] += 0.14F * still;
		s.v[Stance.FOOT_R + 2] -= 0.05F * still;
		s.v[Stance.FOOT_R + 1] += 0.05F * still;
		s.v[Stance.FOOT_R + Stance.PITCH] += 28.0F * still;

		switch (kind) {
			case "sweep" -> {
				s.hand(-1, -0.3F, 1.0F, 0.33F).hangs(-1, 0.0F).elbow(-1, 0.4F, -0.4F, 0.7F);
				Carry.blade(s, m, -1, -0.93F, -0.12F, 0.15F);
				s.add(Stance.BACK_YAW, 42.0F);
				s.add(Stance.BACK_PITCH, 9.0F);
				s.add(Stance.HEAD_YAW, -34.0F);
				s.add(Stance.HIP_YAW, 24.0F * still);
			}
			case "backhand" -> {
				s.hand(-1, 0.5F, 1.12F, 0.24F).hangs(-1, 0.0F).elbow(-1, 0.6F, -0.5F, -0.4F);
				Carry.blade(s, m, -1, 0.92F, 0.05F, 0.1F);
				s.add(Stance.BACK_YAW, -34.0F);
				s.add(Stance.HEAD_YAW, 28.0F);
				two = false;
			}
			case "thrust" -> {
				s.hand(-1, 0.06F, 1.22F, 0.64F).hangs(-1, 0.0F).elbow(-1, 0.6F, -0.7F, 0.0F);
				Carry.blade(s, m, -1, -0.04F, 0.0F, 1.0F);
				s.hand(1, 0.42F, 1.1F, -0.18F).hangs(1, 0.0F).elbow(1, 0.6F, 0.0F, -0.7F).open(1, 0.8F).loose(1);
				s.add(Stance.BACK_YAW, 30.0F);
				s.add(Stance.BACK_PITCH, 13.0F);
				s.add(Stance.HEAD_YAW, -26.0F);
				s.add(Stance.HEAD_PITCH, -9.0F);
				s.add(Stance.HIP_Z, 0.06F * still);
				s.add(Stance.HIP_Y, -0.06F * still);
				two = false;
			}
			case "spin" -> {
				s.hand(-1, 0.55F, 1.14F, 0.24F).hangs(-1, 0.0F).elbow(-1, 0.5F, -0.6F, -0.3F);
				Carry.blade(s, m, -1, 0.95F, 0.0F, 0.3F);
				s.hand(1, 0.5F, 1.16F, 0.0F).hangs(1, 0.0F).elbow(1, 0.5F, -0.4F, -0.6F).open(1, 1.0F).loose(1);
				s.add(Stance.HIP_Y, -0.05F * still);
				s.add(Stance.BACK_PITCH, 7.0F);
				two = false;
			}
			case "bash" -> {
				if (m.left != null) {
					s.hand(1, 0.05F, 1.2F, 0.56F).hangs(1, 0.0F).elbow(1, 0.8F, -0.5F, 0.0F);
					s.add(Stance.BACK_YAW, -24.0F);
					s.add(Stance.HEAD_YAW, 20.0F);
				} else {
					s.hand(-1, 0.02F, 1.28F, 0.5F).hangs(-1, 0.0F).elbow(-1, 0.9F, -0.1F, 0.0F).wrist(-1, -0.85F, -0.1F, -0.4F, 0.1F, 0.95F, 0.0F);
					s.add(Stance.BACK_YAW, 26.0F);
					s.add(Stance.HEAD_YAW, -22.0F);
				}

				s.add(Stance.BACK_PITCH, 13.0F);
				s.add(Stance.HEAD_PITCH, -10.0F);
				two = false;
			}
			case "kick" -> {
				s.foot(-1, 0.05F, 0.72F, 0.58F, -32.0F, 0.0F, 2.0F);
				s.foot(1, 0.11F, Build.ANKLE, 0.02F, 0.0F, 12.0F, 6.0F);
				s.v[Stance.HIP_Z] = 0.0F;
				s.v[Stance.HIP_Y] = -0.02F;
				s.add(Stance.HIP_PITCH, -14.0F);
				s.add(Stance.BACK_PITCH, -13.0F);
				s.add(Stance.HEAD_PITCH, 16.0F);
				two = false;
			}
			case "jab" -> {
				s.hand(1, 0.02F, 1.42F, 0.62F).hangs(1, 0.0F).elbow(1, 0.7F, -0.6F, 0.0F).wrist(1, 0.0F, 0.0F, 1.0F, -0.95F, 0.2F, 0.0F).open(1, 0.0F);
				s.add(Stance.BACK_YAW, -26.0F);
				s.add(Stance.BACK_PITCH, 7.0F);
				s.add(Stance.HEAD_YAW, 23.0F);
				two = false;
			}
			case "hook" -> {
				s.hand(-1, -0.2F, 1.4F, 0.46F).hangs(-1, 0.0F).elbow(-1, 0.9F, -0.05F, 0.3F).wrist(-1, -0.9F, 0.0F, 0.4F, 0.0F, 1.0F, 0.0F).open(-1, 0.0F);
				s.add(Stance.BACK_YAW, 32.0F);
				s.add(Stance.BACK_ROLL, -3.0F);
				s.add(Stance.BACK_PITCH, 6.0F);
				s.add(Stance.HEAD_YAW, -32.0F);
				s.add(Stance.HIP_YAW, 18.0F * still);
				two = false;
			}
			case "lowsweep" -> {
				s.add(Stance.HIP_Y, -0.32F);
				s.add(Stance.HIP_YAW, 34.0F);
				s.back(20.0F, 10.0F, 0.0F);
				s.head(-20.0F, -34.0F, 0.0F);
				s.foot(-1, -0.1F, Build.ANKLE + 0.05F, 0.74F, -10.0F, -40.0F, 60.0F);
				s.foot(1, 0.12F, Build.ANKLE, -0.04F, 0.0F, 10.0F, 6.0F);
				s.hand(1, 0.34F, 0.4F, -0.1F).hangs(1, 0.0F).elbow(1, 0.7F, 0.0F, -0.8F).open(1, 1.0F);
				two = false;
			}
			case "tackle" -> {
				s.add(Stance.HIP_Y, -0.16F * still);
				s.back(29.0F, -30.0F, 0.0F);
				s.add(Stance.HEAD_YAW, 26.0F);
				s.add(Stance.HEAD_PITCH, -20.0F);
				s.hand(-1, 0.06F, 1.16F, 0.36F).hangs(-1, 0.0F).elbow(-1, 0.9F, -0.4F, -0.1F).open(-1, 0.0F);
				s.hand(1, -0.02F, 1.26F, 0.46F).hangs(1, 0.0F).elbow(1, 0.9F, -0.1F, 0.6F).open(1, 0.0F);
				two = false;
			}
			case "punch" -> {
				s.hand(-1, 0.03F, 1.36F, 0.63F).hangs(-1, 0.0F).elbow(-1, 0.7F, -0.6F, 0.0F).wrist(-1, 0.0F, 0.0F, 1.0F, -0.95F, 0.2F, 0.0F);
				s.add(Stance.BACK_YAW, 32.0F);
				s.add(Stance.BACK_PITCH, 9.0F);
				s.add(Stance.HEAD_YAW, -28.0F);
				two = false;
			}
			case "throw" -> {
				s.hand(-1, 0.0F, 1.22F, 0.6F).hangs(-1, 0.0F).elbow(-1, 0.7F, -0.4F, 0.0F).wrist(-1, -0.2F, -0.6F, 0.8F, -0.4F, 0.6F, 0.4F).open(-1, 1.0F);
				s.hand(1, 0.38F, 0.95F, -0.14F).hangs(1, 0.0F).elbow(1, 0.6F, 0.0F, -0.8F).loose(1);
				s.add(Stance.BACK_YAW, 34.0F);
				s.add(Stance.BACK_PITCH, 21.0F);
				s.add(Stance.HEAD_YAW, -28.0F);
				s.add(Stance.HEAD_PITCH, -14.0F);
				two = false;
			}
			case "rise" -> {
				s.hand(-1, 0.02F, 1.72F, 0.34F).hangs(-1, 0.0F).elbow(-1, 0.7F, -0.6F, 0.2F);
				Carry.blade(s, m, -1, -0.45F, 0.85F, 0.15F);
				s.add(Stance.BACK_YAW, 22.0F);
				s.add(Stance.BACK_PITCH, -11.0F);
				s.add(Stance.HEAD_YAW, -18.0F);
			}
			default -> {
				s.hand(-1, 0.06F, 0.95F, 0.47F).hangs(-1, 0.0F).elbow(-1, 0.8F, -0.4F, -0.2F);
				Carry.blade(s, m, -1, -0.05F, -0.32F, 0.95F);
				s.add(Stance.BACK_PITCH, 25.0F);
				s.add(Stance.HEAD_PITCH, -17.0F);
				s.add(Stance.HIP_Y, -0.08F * still);
			}
		}

		if (two) {
			grip(s, m, 1.0F);
		} else if (m.right != null && !m.right.both) {
			s.v[Stance.BOTH] = 0.0F;
		}

		s.face(-1.0F, -0.7F, 1.0F, 0.0F);
	}

	private static void strike(Stance s, Motion m, String kind, float still) {
		boolean slow = m.right != null && m.right.is("archammer");
		float len = slow ? 0.24F : kind.equals("lowsweep") ? 0.3F : 0.17F;
		float go = Mth.clamp(m.age / len, 0.0F, 1.0F);
		go *= go * (3.0F - 2.0F * go);
		// (Who runs into somebody stays like that for as long as they run.)
		float stays = kind.equals("tackle") ? 0.55F : 0.0F;
		float home = Motion.step(len + 0.32F + stays, len + 0.75F + stays, m.age);
		ready(s, m, still);
		Stance from = A.get();
		Stance to = B.get();
		from.set(s);
		wound(from, m, kind, still);
		to.set(s);
		ended(to, m, kind, still);
		// Through an arc, not straight: in the middle the arms are stretched out ahead.
		Stance rest = Moves.TO.get();
		rest.set(s);
		s.set(from);
		s.toward(to, go);
		float arc = Mth.sin(go * Mth.PI);

		if (!kind.equals("thrust") && !kind.equals("punch") && !kind.equals("jab") && !kind.equals("kick") && !kind.equals("bash") && !kind.equals("lowsweep") && !kind.equals("tackle")) {
			s.v[Stance.HAND_R + 2] += arc * 0.3F;

			if (kind.equals("overhead") || kind.equals("leap")) {
				s.v[Stance.HAND_R + 1] += arc * 0.22F;
			}

			if (go > 0.15F && go < 0.85F) {
				if (kind.equals("sweep") || kind.equals("backhand")) {
					Carry.blade(s, m, -1, Mth.lerp(go, 0.6F, -0.6F) * (kind.equals("sweep") ? 1.0F : -1.0F), 0.05F, 1.0F);
				} else if (kind.equals("overhead") || kind.equals("leap")) {
					Carry.blade(s, m, -1, 0.0F, Mth.lerp(go, 1.2F, -0.2F), 0.9F);
				}
			}
		}

		if (kind.equals("spin")) {
			m.whirl = 360.0F * Motion.smooth(Mth.clamp(m.age / 0.42F, 0.0F, 1.0F));
		}

		if (home > 0.0F) {
			s.toward(rest, home);
		}
	}

	/** Blade against blade: both hands behind it, the weight ahead, neither gives way. */
	private static void lock(Stance s, Motion m, float still) {
		fighter(s, still, 0.12F);
		float press = Mth.sin(m.t * 6.2F) * 0.5F + 0.5F;
		s.add(Stance.BACK_PITCH, 13.0F + 3.0F * press);
		s.add(Stance.HIP_Z, (0.05F + 0.02F * press) * still);
		s.v[Stance.BROW] = -1.0F;
		s.hand(-1, 0.19F, 1.30F, 0.44F + 0.015F * press).hangs(-1, 0.0F).belongs(-1, 0.0F, 0.0F).elbow(-1, 0.9F, -0.4F, -0.1F);
		Carry.blade(s, m, -1, -0.7F, 0.75F, 0.1F);
		grip(s, m, 1.0F);
	}

	private static void block(Stance s, Motion m, float still) {
		fighter(s, still, 0.06F);
		float shock = (float) Math.exp(-m.age * 9.0F);
		s.add(Stance.BACK_PITCH, 6.0F - 9.0F * shock);
		s.add(Stance.HIP_Z, (-0.03F - 0.04F * shock) * still);
		s.v[Stance.BROW] = -1.0F;

		if (m.left != null && m.left.hold == Things.Hold.SHIELD) {
			s.hand(1, 0.04F, 1.2F, 0.4F - 0.07F * shock).hangs(1, 0.0F).elbow(1, 0.85F, -0.5F, 0.0F).wrist(1, -0.97F, 0.12F, 0.15F, 0.0F, 1.0F, -0.1F);
			s.add(Stance.HEAD_PITCH, 9.0F);
		} else if (m.right != null) {
			s.hand(-1, 0.21F, 1.3F, 0.36F - 0.07F * shock).hangs(-1, 0.0F).belongs(-1, 0.0F, 0.0F).elbow(-1, 0.9F, -0.3F, 0.0F);
			Carry.blade(s, m, -1, -0.86F, 0.5F, 0.1F);

			grip(s, m, 1.0F);
		} else {
			// The forearms crossed before the face.
			for (int side = -1; side <= 1; side += 2) {
				s.hand(side, -0.03F, 1.5F + side * 0.03F, 0.31F - 0.05F * shock + side * 0.03F).hangs(side, 0.0F).belongs(side, 0.0F, 0.0F).elbow(side, 0.75F, -0.8F, 0.2F).open(side, 0.0F).loose(side);
			}

			s.add(Stance.HEAD_PITCH, 13.0F);
		}
	}

	// --- Hits -----------------------------------------------------------------------------------------------

	/** What the last blow still does to it, on top of everything else. */
	static void react(Stance s, Motion m) {
		int kind = m.a.react();
		float t = m.a.reactAge / 20.0F;

		if (kind == 0 || t > 2.0F || m.pose == Actor.Pose.DOWN) {
			return;
		}

		float from = Mth.wrapDegrees(m.a.reactYaw() - m.a.yaw) * Mth.DEG_TO_RAD;
		// Which way it is thrown (x to its left, z ahead).
		float px = Mth.sin(from);
		float pz = -Mth.cos(from);
		boolean afoot = m.pose == Actor.Pose.STAND || m.pose == Actor.Pose.CROUCH;
		float feet = afoot ? 1.0F - m.walk * 0.7F : 0.0F;

		switch (kind) {
			case 1 -> lurch(s, px, pz, 0.7F * hit(t, 0.05F, 0.45F), feet, 0.0F);
			case 2 -> {
				float k = hit(t, 0.07F, 0.8F);
				lurch(s, px, pz, 1.2F * k, feet, Mth.sin(Mth.clamp(t / 0.5F, 0.0F, 1.0F) * Mth.PI));
				flail(s, m, k * 0.6F, t);
			}
			case 3 -> {
				float k = hit(t, 0.08F, 1.2F);
				lurch(s, px, pz, 1.6F * k, feet, Mth.sin(Mth.clamp(t / 0.6F, 0.0F, 1.0F) * Mth.PI));
				s.add(Stance.HIP_Y, -0.11F * k * feet);
				flail(s, m, k * 0.8F, t);
			}
			case 4 -> thrown(s, m, px, pz, t, feet);
			case 5 -> {
				float k = hit(t, 0.12F, 1.0F);
				lurch(s, -px, -pz, -1.1F * -k, feet, Mth.sin(Mth.clamp(t / 0.7F, 0.0F, 1.0F) * Mth.PI));
				flail(s, m, k * 0.7F, t);
			}
			case 6 -> {
				// The weapon is thrown up and back.
				float k = hit(t, 0.06F, 0.75F);
				Stance to = A.get();
				to.set(s);
				to.hand(-1, 0.42F, 1.75F, -0.05F).hangs(-1, 0.0F).belongs(-1, 0.0F, 0.0F).elbow(-1, 0.9F, 0.0F, 0.0F);
				Carry.blade(to, m, -1, 0.5F, 0.6F, -0.7F);
				to.v[Stance.BOTH] = 0.0F;
				to.hand(1, 0.45F, 1.2F, 0.1F).hangs(1, 0.0F).belongs(1, 0.0F, 0.0F).open(1, 1.0F).loose(1);
				to.add(Stance.BACK_PITCH, -16.0F);
				to.add(Stance.BACK_YAW, -24.0F);
				to.face(0.6F, -0.8F, 1.0F, 0.0F);
				s.toward(to, k);
				s.add(Stance.HIP_Z, -0.09F * k * feet);
				s.v[Stance.FOOT_R + 2] -= 0.16F * k * feet;
			}
			case 7 -> {
				float k = Motion.step(0.0F, 0.08F, t) * (1.0F - Motion.step(1.4F, 2.0F, t));
				float q = m.t * 38.0F;
				s.add(Stance.BACK_PITCH, k * (-9.0F + 5.0F * Mth.sin(q)));
				s.add(Stance.BACK_ROLL, k * 5.0F * Mth.sin(q * 1.3F));
				s.add(Stance.HEAD_PITCH, k * (-15.0F + 6.0F * Mth.sin(q * 1.7F)));
				s.add(Stance.SHRUG_R, k * 0.045F);
				s.add(Stance.SHRUG_L, k * 0.045F);
				s.add(Stance.HIP_Y, k * -0.035F * feet);
				s.v[Stance.BOTH] *= 1.0F - k;
				Stance to = A.get();
				to.set(s);

				for (int side = -1; side <= 1; side += 2) {
					float j = Mth.sin(q * (1.1F + 0.2F * side)) * 0.022F;
					to.hand(side, 0.42F + j, 0.96F + j, 0.13F - j).hangs(side, 0.0F).belongs(side, 0.0F, 0.0F).elbow(side, 0.6F, 0.0F, -0.8F).loose(side).open(side, 0.6F);
				}

				s.toward(to, k * 0.85F);
				s.face(0.8F, -1.0F, k > 0.3F ? 1.0F : 0.0F, Mth.sin(q * 0.4F) > 0.0F ? k : 0.0F);
			}
			case 8 -> {
				float k = hit(t, 0.07F, 0.7F);
				float hop = t < 0.24F ? Mth.sin(t / 0.24F * Mth.PI) : 0.0F;
				s.add(Stance.SHRUG_R, 0.05F * k);
				s.add(Stance.SHRUG_L, 0.05F * k);
				s.add(Stance.BACK_PITCH, -8.0F * k);
				s.add(Stance.HEAD_PITCH, -5.0F * k);
				s.add(Stance.HIP_Y, 0.05F * hop * feet);
				s.v[Stance.FOOT_R + 1] += 0.05F * hop * feet;
				s.v[Stance.FOOT_L + 1] += 0.05F * hop * feet;

				if (m.right == null && m.left == null) {
					flail(s, m, k * 0.5F, 0.3F);
				}

				if (k > 0.15F) {
					s.face(1.0F, -0.3F, 1.0F, 0.0F);
				}
			}
			default -> {
			}
		}

		if (kind <= 5 && t < 0.45F) {
			s.face(-0.8F, -0.9F, 1.0F, t < 0.25F ? 1.0F : 0.0F);
		}
	}

	/** At once there, slowly gone. */
	private static float hit(float t, float in, float out) {
		return t < in ? t / in : 1.0F - Motion.smooth((t - in) / (out - in));
	}

	private static void lurch(Stance s, float px, float pz, float k, float feet, float step) {
		s.add(Stance.BACK_PITCH, pz * 21.0F * k);
		s.add(Stance.BACK_ROLL, -px * 19.0F * k);
		s.add(Stance.HEAD_PITCH, -pz * 15.0F * k);
		s.add(Stance.HEAD_ROLL, px * 10.0F * k);
		s.add(Stance.HIP_X, px * 0.075F * k * feet);
		s.add(Stance.HIP_Z, pz * 0.085F * k * feet);
		s.add(Stance.HIP_Y, -0.03F * k * feet);
		// A foot goes after the body and catches it.
		int side = px > 0.3F ? 1 : px < -0.3F ? -1 : pz < 0.0F ? -1 : 1;
		int f = Stance.foot(side);
		float go = Math.min(1.0F, k * 1.3F) * feet;
		s.v[f] += px * 0.12F * go;
		s.v[f + 2] += pz * 0.2F * go;
		s.v[f + 1] += step * 0.05F * feet * (step > 0.0F && step < 1.0F ? 1.0F : 0.0F);
	}

	private static void flail(Stance s, Motion m, float k, float t) {
		Stance to = A.get();
		to.set(s);
		boolean holds = m.right != null && (m.right.both || m.right.carry >= 2);

		for (int side = -1; side <= 1; side += 2) {
			float w = Mth.sin(t * 13.0F + side);
			to.hand(side, 0.5F, 1.16F + 0.1F * w, 0.2F + 0.08F * w).hangs(side, 0.0F).belongs(side, 0.0F, 0.0F).elbow(side, 0.6F, -0.3F, -0.6F).open(side, 1.0F).loose(side);
		}

		s.toward(to, holds ? k * 0.35F : k);
	}

	/** Off its feet: through the air on its back, down, and up again. */
	private static void thrown(Stance s, Motion m, float px, float pz, float t, float feet) {
		float fly = Motion.step(0.0F, 0.16F, t);
		float up = Motion.step(0.95F, 1.5F, t);
		float k = fly * (1.0F - up);

		if (k <= 0.0F || feet <= 0.0F) {
			return;
		}

		Stance to = A.get();
		to.set(s);
		float drop = Motion.step(0.18F, 0.5F, t);
		float flat = m.b.hipD * Build.HIP / m.b.leg - Build.HIP + 0.02F;
		float way = pz > 0.35F ? 1.0F : -1.0F;
		to.hips(0.0F, Mth.lerp(drop, 0.06F, flat), way * 0.2F, way * Mth.lerp(drop, 38.0F, 84.0F), 0.0F, 0.0F);
		to.back(way * -12.0F * (1.0F - drop), 0.0F, 0.0F);
		to.head(way * -22.0F, 0.0F, 0.0F);

		for (int side = -1; side <= 1; side += 2) {
			float kick = Mth.sin(t * 9.0F + side * 1.4F) * (1.0F - drop);
			to.foot(side, 0.15F, Mth.lerp(drop, 0.38F + 0.12F * kick, 0.13F), 0.2F * way - way * Mth.lerp(drop, 0.5F, 0.6F), way * 35.0F * (way < 0.0F ? 1.0F : 2.0F), 12.0F, 14.0F);
			to.hand(side, 0.52F, 1.5F - 0.35F * drop, 0.1F + 0.14F * kick).hangs(side, 0.0F).belongs(side, 0.0F, 0.0F).elbow(side, 0.6F, -0.2F, -0.6F).open(side, 1.0F).loose(side);
		}

		to.v[Stance.BOTH] = 0.0F;
		to.v[Stance.LOOK] = 0.2F;
		s.toward(to, k);
	}
}
