package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.voyage.StepUp;
import com.phiro.sabercraft.voyage.Actor;

/**
 * Phase 34: what people do with their hands (and heads): each act changes the stance the body has
 * anyway, so that it can be done standing, walking and sitting. {@code m.still} is 1 only while it
 * stands: only then hips and feet join in.
 */
final class Acts {
	private Acts() {
	}

	/** A round of {@code seconds}: 0..1 again and again, each person at another place in it. */
	private static float round(Motion m, float seconds) {
		if (m.show) {
			// (Once, from the beginning.)
			float x = m.age / seconds;
			return x - Mth.floor(x);
		}

		float x = m.t * m.b.tempo / seconds + m.own * 7.0F;
		return x - Mth.floor(x);
	}

	/** Which round it is. */
	private static int nth(Motion m, float seconds) {
		return Mth.floor(m.t * m.b.tempo / seconds + m.own * 7.0F);
	}

	private static float wave(Motion m, float seconds) {
		return Mth.sin(round(m, seconds) * Mth.TWO_PI);
	}

	/** The hand an open gesture is made with: the right one, or the left if that has something. */
	private static int free(Motion m) {
		return m.right == null ? -1 : 1;
	}

	/** A hand flat ahead of the body, its palm to the side the thumb is not. */
	private static Stance reach(Stance s, int side, float x, float y, float z) {
		return s.hand(side, x, y, z).hangs(side, 0.0F).belongs(side, 0.0F, 0.0F).elbow(side, 0.6F, -0.7F, -0.4F);
	}

	/** On a step and on a crate: the feet are where {@link StepUp} has them, the body goes over whichever carries. */
	private static void stepUp(Stance s, Motion m) {
		float t = m.a.progress();
		float k = Build.HIP / (m.b.leg * m.a.def.scale());
		double[] body = StepUp.body(t);
		float low = 0.0F;

		for (int side = -1; side <= 1; side += 2) {
			double[] foot = StepUp.foot(t, side < 0);
			float z = (float) (foot[0] - body[0]) * k;
			float y = (float) (foot[1] - body[1]) * k + Build.ANKLE;
			float lift = (float) foot[2];
			// (The one behind rolls off over its toes.)
			float roll = Math.max(0.0F, -z - 0.12F) * 90.0F;
			s.foot(side, 0.1F, y + roll * 0.0011F, z, roll - 10.0F * lift * (z > 0.0F ? 1.0F : 0.0F), 5.0F, 6.0F);

			if (lift < 0.35F) {
				float leg = Build.HIP - Build.ANKLE - 0.004F;
				low = Math.min(low, y + (float) Math.sqrt(Math.max(0.05F, leg * leg - z * z)) - Build.HIP);
			}
		}

		float bend = Mth.sin(Mth.clamp(t, 0.0F, 1.0F) * Mth.PI);
		s.v[Stance.HIP_Y] = Math.max(-0.2F, low);
		s.v[Stance.HIP_X] = 0.0F;
		s.v[Stance.HIP_Z] = 0.03F * bend;
		s.add(Stance.BACK_PITCH, 12.0F * bend);
		s.add(Stance.HEAD_PITCH, t < 0.7F ? 12.0F * bend : -4.0F * bend);
		s.v[Stance.LOOK] = t < 0.7F ? -0.5F : 0.0F;
	}

	static void crossed(Stance s, Motion m) {
		s.hand(-1, -0.215F, 1.085F, 0.195F).hangs(-1, 0.0F).belongs(-1, 0.0F, 0.0F).elbow(-1, 0.55F, -0.95F, 0.12F).wrist(-1, -0.9F, 0.2F, -0.35F, 0.1F, 1.0F, 0.2F).open(-1, 0.35F);
		s.hand(1, -0.2F, 1.1F, 0.125F).hangs(1, 0.0F).belongs(1, 0.0F, 0.0F).elbow(1, 0.55F, -0.95F, 0.15F).wrist(1, -0.95F, 0.2F, -0.25F, 0.0F, 1.0F, 0.1F).open(1, 0.4F);
		s.add(Stance.BACK_PITCH, -2.0F);
	}

	private static void both(Stance s, float x, float y, float z) {
		reach(s, -1, x, y, z);
		reach(s, 1, x, y, z);
	}

	/** Feet apart, one of them a little ahead: nobody pushes them over. */
	private static void planted(Stance s, float still, float wide, float ahead, int first) {
		for (int side = -1; side <= 1; side += 2) {
			int f = Stance.foot(side);
			s.v[f] = Mth.lerp(still, s.v[f], side * wide);
			s.v[f + 2] = Mth.lerp(still, s.v[f + 2], side == first ? ahead : -ahead * 0.6F);
		}
	}

	private static void nods(Stance s, Motion m, float every, float deep) {
		float c = round(m, every);
		float k = Motion.bell(0.05F, 0.12F, 0.3F, 0.42F, c);
		s.add(Stance.HEAD_PITCH, k * deep * (0.5F - 0.5F * Mth.cos(c * every * 13.0F)));
	}

	static void act(Stance s, Motion m) {
		float t = m.t * m.b.tempo + m.own * 20.0F;
		float still = m.still;
		float life = m.b.life;
		int hand = free(m);

		if (m.act.startsWith("talk")) {
			talk(s, m, life);
			return;
		}

		switch (m.act) {
			// Behind a mask: the head and the weight speak, the hands hold on to what they hold.
			case "speaks" -> {
				s.add(Stance.HEAD_PITCH, m.wander(m.t * 1.3F, 63) * 5.0F + Mth.sin(m.t * 6.3F + m.wander(m.t, 60) * 2.0F) * 1.6F);
				s.add(Stance.HEAD_ROLL, m.wander(m.t * 0.8F, 64) * 6.0F);
				s.add(Stance.BACK_YAW, m.wander(m.t * 0.5F, 65) * 4.0F);
				lips(s, m);
			}
			// Two fingers at the ear, the head a little down to them: calls somebody, listens to what comes back.
			case "comlink" -> {
				float press = Mth.sin(m.t * 2.3F) * 0.006F;
				s.v[Stance.BOTH] = 0.0F;
				s.hand(1, 0.235F, 1.535F + press, 0.045F).belongs(1, 0.0F, 1.0F).hangs(1, 0.0F).elbow(1, 0.95F, -0.45F, 0.15F).wrist(1, -0.35F, 0.9F, -0.1F, 0.1F, 0.1F, 0.95F).open(1, 0.6F);
				s.add(Stance.HEAD_PITCH, 9.0F);
				s.add(Stance.HEAD_ROLL, -7.0F);
				s.v[Stance.LOOK] = 0.35F;
				s.face(-0.6F, m.b.mood - 0.2F, 0.0F, 0.0F);
				lips(s, m);
			}
			case "explain" -> talk(s, m, life);
			case "listen" -> {
				nods(s, m, 4.6F, 8.0F);
				s.add(Stance.HEAD_ROLL, Moves.plateau(m, 0.16F, 31) * 6.0F);
				s.add(Stance.HEAD_PITCH, 2.0F);
				s.face(0.25F, m.b.mood + 0.15F, 0.0F, 0.0F);
			}
			case "laugh" -> {
				float burst = Motion.bell(0.0F, 0.08F, 0.62F, 0.85F, round(m, 3.4F));
				float shake = Mth.sin(t * 24.0F) * burst;
				s.add(Stance.BACK_PITCH, -7.0F * burst + shake * 2.2F + (1.0F - burst) * 4.0F);
				s.add(Stance.HEAD_PITCH, -13.0F * burst + shake * 2.0F);
				s.add(Stance.SHRUG_R, 0.018F * burst + shake * 0.012F);
				s.add(Stance.SHRUG_L, 0.018F * burst + shake * 0.012F);
				s.add(Stance.HIP_Y, shake * 0.004F * still);
				reach(s, hand, 0.06F, 0.95F, 0.2F).elbow(hand, 1.0F, -0.1F, -0.3F).wrist(hand, -0.95F, -0.15F, 0.1F, 0.1F, 0.9F, 0.4F).open(hand, 0.9F);
				s.face(0.6F, 1.0F, burst > 0.25F ? 1.0F : 0.0F, burst > 0.6F ? 1.0F : 0.0F);
			}
			case "shrug" -> {
				float k = Motion.bell(0.05F, 0.16F, 0.42F, 0.6F, round(m, 3.6F));
				Stance to = Moves.TO.get();
				to.set(s);

				for (int side = -1; side <= 1; side += 2) {
					if (side == hand || m.right == null && m.left == null) {
						reach(to, side, 0.42F, 1.04F, 0.27F).elbow(side, 0.3F, -0.9F, -0.4F).wrist(side, 0.45F, 0.1F, 0.85F, 0.8F, 0.3F, -0.45F).open(side, 1.0F);
					}
				}

				to.v[Stance.SHRUG_R] = 0.065F;
				to.v[Stance.SHRUG_L] = 0.065F;
				to.add(Stance.HEAD_ROLL, 10.0F);
				to.add(Stance.HEAD_PITCH, -4.0F);
				to.face(1.0F, -0.35F, 0.0F, 0.0F);
				s.toward(to, k);
			}
			case "nod" -> {
				float c = round(m, 2.6F);
				float k = Motion.bell(0.0F, 0.06F, 0.55F, 0.7F, c);
				s.add(Stance.HEAD_PITCH, k * (6.0F + 12.0F * Mth.sin(c * 2.6F * 11.0F)));
				s.face(0.2F, m.b.mood + 0.3F, 0.0F, 0.0F);
			}
			case "shakehead" -> {
				float c = round(m, 2.8F);
				float k = Motion.bell(0.0F, 0.06F, 0.55F, 0.72F, c);
				s.add(Stance.HEAD_YAW, k * 24.0F * Mth.sin(c * 2.8F * 9.0F));
				s.add(Stance.HEAD_PITCH, k * 6.0F);
				s.face(-0.5F, -0.4F, 0.0F, k > 0.5F ? 0.4F : 0.0F);
			}
			case "point" -> {
				float jab = Mth.sin(t * 3.1F) * 0.012F * Motion.bell(0.0F, 0.1F, 0.5F, 0.7F, round(m, 2.9F));
				float a = Mth.clamp(m.turn, -70.0F, 70.0F) * Mth.DEG_TO_RAD * (1.0F - 0.26F);
				float up = Mth.sin(Mth.clamp(-m.look, -40.0F, 50.0F) * Mth.DEG_TO_RAD);
				float ox = 0.2F * hand;
				float x = ox + Mth.sin(a) * (0.68F + jab);
				float z = Mth.cos(a) * (0.68F + jab);
				s.hand(hand, x * hand, 1.37F + up * 0.5F, z).hangs(hand, 0.0F).belongs(hand, 0.0F, 0.0F).elbow(hand, 0.5F, -0.8F, 0.0F).open(hand, 1.0F);
				s.wrist(hand, Mth.sin(a) * hand, up * 0.7F, Mth.cos(a), -0.6F, 0.75F, 0.0F);
				s.add(Stance.BACK_YAW, hand * -9.0F);
				s.add(Stance.HEAD_YAW, hand * 9.0F);
				s.face(0.2F, m.b.mood, 0.0F, 0.0F);
			}
			case "wave" -> {
				float c = round(m, 3.2F);
				float k = Motion.bell(0.0F, 0.1F, 0.68F, 0.82F, c);
				float swing = Mth.sin(c * 3.2F * 11.0F);
				Stance to = Moves.TO.get();
				to.set(s);
				reach(to, hand, 0.5F + swing * 0.095F, 1.82F - Math.abs(swing) * 0.02F, 0.08F).elbow(hand, 0.9F, -0.55F, 0.1F).wrist(hand, 0.1F + swing * 0.5F, 1.0F, 0.05F, -0.8F, 0.1F, 0.1F).open(hand, 1.0F);
				to.add(Stance.BACK_ROLL, hand * -4.0F);
				to.add(Stance.SHRUG_R, hand < 0 ? 0.03F : 0.0F);
				to.add(Stance.SHRUG_L, hand > 0 ? 0.03F : 0.0F);
				to.face(0.5F, 0.9F, 0.0F, 0.0F);
				s.toward(to, k);
			}
			case "think" -> {
				if (m.pose == Actor.Pose.LEAN) {
					break;
				}

				int up = m.right == null ? m.hash(33) < 0.6F ? -1 : 1 : 1;
				float tap = Math.max(0.0F, Mth.sin(t * 7.0F)) * 0.008F * Motion.step(0.3F, 0.5F, m.wander(t * 0.3F, 34));
				s.hand(up, 0.045F, 1.425F + tap, 0.235F).belongs(up, 0.0F, 1.0F).hangs(up, 0.0F).elbow(up, 0.35F, -1.0F, 0.15F).wrist(up, -0.35F, 0.85F, 0.25F, -0.1F, 0.1F, -1.0F).open(up, 0.4F);

				if (m.left == null || up > 0) {
					reach(s, -up, -0.03F, 1.02F, 0.21F).elbow(-up, 0.8F, -0.5F, -0.2F).wrist(-up, -0.95F, 0.1F, 0.1F, 0.0F, 0.9F, 0.3F);
				}

				s.add(Stance.HEAD_ROLL, up * -5.0F);
				s.add(Stance.HEAD_PITCH, 4.0F + 7.0F * Moves.plateau(m, 0.21F, 35));
				s.v[Stance.LOOK] = 0.5F;
				s.v[Stance.GAZE_Y] = 0.8F;
				s.face(-0.35F, m.b.mood, 0.0F, 0.0F);
			}
			case "crossed" -> {
				crossed(s, m);
				s.v[Stance.BROW] = -0.25F;
			}
			case "hips" -> {
				Moves.hip(s, -1);
				Moves.hip(s, 1);
				s.add(Stance.BACK_PITCH, -3.0F);
			}
			case "read" -> {
				float c = round(m, 7.5F);
				float turn = Motion.bell(0.0F, 0.05F, 0.1F, 0.16F, c);
				s.add(Stance.HEAD_PITCH, 23.0F);
				s.add(Stance.HEAD_YAW, Mth.sin(t * 1.9F) * 3.0F);
				s.v[Stance.LOOK] = 0.0F;
				s.v[Stance.GAZE_Y] = -0.7F;
				s.v[Stance.GAZE_X] = Mth.sin(t * 1.9F) * 0.6F;

				if (m.pose == Actor.Pose.LIE) {
					both(s, 0.12F, 1.34F, 0.42F);
				} else if (turn > 0.0F) {
					int h = Stance.HAND_R;
					s.v[h] += 0.13F * turn;
					s.v[h + 1] += 0.05F * Mth.sin(turn * Mth.PI) + 0.02F * turn;
				}

				if (m.right != null && m.right.is("datapad")) {
					reach(s, 1, -0.02F, 1.1F + 0.02F * Mth.sin(t * 5.0F), 0.33F).wrist(1, -0.7F, -0.4F, 0.6F, -0.2F, 0.6F, 0.7F).open(1, 0.6F);
				}
			}
			case "write" -> {
				float line = round(m, 2.6F);
				float x = line < 0.85F ? 0.04F - line * 0.13F : 0.04F - 0.11F * (1.0F - (line - 0.85F) / 0.15F);
				float up = line < 0.85F ? Mth.sin(t * 26.0F) * 0.004F : 0.015F;
				reach(s, 1, 0.1F, 1.0F, 0.27F).wrist(1, -0.35F, 0.4F, 0.85F, 0.2F, 0.85F, -0.45F).open(1, 0.5F);
				reach(s, -1, x + 0.0F, 1.065F + up, 0.32F).elbow(-1, 0.9F, -0.4F, -0.3F).wrist(-1, -0.55F, -0.45F, 0.65F, 0.15F, 0.75F, -0.1F);
				s.add(Stance.HEAD_PITCH, 24.0F);
				s.v[Stance.LOOK] = 0.0F;
				s.v[Stance.GAZE_Y] = -0.6F;
			}
			case "type" -> {
				for (int side = -1; side <= 1; side += 2) {
					float tap = Math.max(0.0F, Mth.sin(t * 15.0F + side * 1.7F) * m.wander(t * 1.4F, 36 + side)) * 0.03F;
					float x = 0.13F + 0.07F * Moves.plateau(m, 1.1F, 38 + side);
					reach(s, side, x, 1.005F + tap, 0.4F).wrist(side, -0.15F, -0.2F, 1.0F, -0.8F, 0.4F, 0.0F).open(side, 0.7F);
				}

				s.add(Stance.HEAD_PITCH, 13.0F);
				s.add(Stance.BACK_PITCH, 4.0F);
				s.add(Stance.HEAD_YAW, Moves.plateau(m, 0.5F, 39) * 9.0F);
				s.v[Stance.LOOK] = 0.25F;
			}
			case "tinker" -> {
				float twist = Mth.sin(t * 7.0F) * Motion.step(-0.2F, 0.2F, m.wander(t * 0.6F, 40));
				reach(s, 1, 0.03F, 1.02F, 0.3F).wrist(1, -0.75F, 0.1F, 0.6F, 0.2F, 0.9F, 0.0F).open(1, 0.2F);
				reach(s, -1, 0.09F, 1.075F + twist * 0.01F, 0.31F).elbow(-1, 0.9F, -0.4F, -0.3F).wrist(-1, -0.72F, -0.25F, 0.6F, 0.35F * twist, 1.0F, 0.5F * twist);
				s.add(Stance.HEAD_PITCH, 25.0F);
				s.add(Stance.HEAD_ROLL, Moves.plateau(m, 0.24F, 41) * 11.0F);
				s.add(Stance.BACK_PITCH, 6.0F);
				s.v[Stance.LOOK] = 0.0F;
				s.v[Stance.GAZE_Y] = -0.6F;
				s.v[Stance.BROW] = -0.3F;
			}
			case "repair" -> {
				// A bolt at breast height ahead: the wrench turns, is set back, turns again.
				float c = round(m, 1.5F);
				float turn = c < 0.55F ? Motion.smooth(c / 0.55F) : 1.0F - Motion.smooth((c - 0.55F) / 0.45F);
				float a = Mth.lerp(turn, 0.9F, -0.75F);
				reach(s, -1, 0.12F + 0.05F * a, 1.18F - 0.035F * (1.0F - turn), 0.42F).elbow(-1, 0.9F, -0.5F, 0.0F).wrist(-1, 0.0F, -0.15F, 1.0F, a, 1.0F, 0.0F);
				reach(s, 1, 0.13F, 1.27F, 0.42F).elbow(1, 0.7F, -0.7F, 0.0F).wrist(1, -0.3F, 0.4F, 0.85F, -0.7F, 0.5F, 0.0F).open(1, 0.6F);
				s.add(Stance.BACK_YAW, 6.0F - 10.0F * turn);
				s.add(Stance.BACK_PITCH, 9.0F);
				s.add(Stance.HEAD_PITCH, 4.0F);
				s.v[Stance.LOOK] = 0.2F;
				s.v[Stance.BROW] = -0.5F;
			}
			case "weld" -> {
				float drift = Mth.sin(t * 0.8F) * 0.06F;
				reach(s, -1, 0.08F + drift, 1.02F + Mth.sin(t * 9.0F) * 0.003F, 0.38F).elbow(-1, 0.9F, -0.4F, 0.0F).wrist(-1, -0.15F, -0.45F, 0.85F, 0.0F, 0.9F, 0.4F);
				// The other hand before the eyes.
				s.hand(1, 0.02F, 1.56F, 0.36F).belongs(1, 0.0F, 0.6F).hangs(1, 0.0F).elbow(1, 0.9F, -0.6F, 0.2F).wrist(1, -0.7F, 0.6F, -0.1F, 0.4F, 0.6F, -0.4F).open(1, 1.0F);
				s.add(Stance.BACK_PITCH, 12.0F);
				s.add(Stance.HEAD_PITCH, 8.0F);
				s.v[Stance.LOOK] = 0.0F;
				s.face(-0.8F, -0.2F, 0.0F, 0.5F);
			}
			case "hammer" -> {
				float c = round(m, 1.05F);
				// Up slowly, down fast, a small jump back.
				float up = c < 0.62F ? Motion.smooth(c / 0.62F) : c < 0.74F ? 1.0F - (c - 0.62F) / 0.12F * ((c - 0.62F) / 0.12F) : 0.12F * Motion.bell(0.74F, 0.79F, 0.79F, 0.95F, c);
				float y = Mth.lerp(up, 0.99F, 1.55F);
				float z = Mth.lerp(up, 0.44F, 0.14F);
				reach(s, -1, 0.17F + 0.09F * up, y, z).elbow(-1, 0.75F, -0.5F, -0.3F);
				float lean = Mth.lerp(up, 1.25F, -0.5F);
				s.wrist(-1, -0.1F, -Mth.sin(lean) * 0.9F, Mth.cos(lean), 0.0F, Mth.cos(lean), Mth.sin(lean));
				reach(s, 1, 0.06F, 0.97F, 0.36F).wrist(1, -0.7F, -0.2F, 0.6F, 0.1F, 1.0F, 0.0F);
				s.add(Stance.BACK_PITCH, 13.0F - 13.0F * up);
				s.add(Stance.BACK_YAW, 8.0F - 16.0F * up);
				s.add(Stance.HEAD_PITCH, 9.0F + 9.0F * up);
				s.add(Stance.HIP_Y, -0.014F * (1.0F - up) * still);
				s.v[Stance.LOOK] = 0.0F;
				s.v[Stance.BROW] = -0.4F;
			}
			case "sweep" -> {
				float c = round(m, 1.9F);
				float push = c < 0.45F ? Motion.smooth(c / 0.45F) : 1.0F - Motion.smooth((c - 0.45F) / 0.55F);
				float side = Moves.plateau(m, 0.25F, 43) * 0.5F;
				float lift = c > 0.5F ? Mth.sin((c - 0.5F) * Mth.TWO_PI) * 0.045F : 0.0F;
				// The broom runs from the upper hand down ahead and to the left; the left hand holds it further down.
				float zx = 0.16F + 0.18F * push + side * 0.12F;
				float dz = 0.42F + 0.32F * push;
				reach(s, -1, 0.17F, 1.17F + lift, 0.13F + 0.09F * push).elbow(-1, 1.0F, -0.1F, -0.4F);
				Carry.blade(s, m, -1, zx, 1.0F, -dz);
				s.v[Stance.BOTH] = 1.0F;
				s.elbow(1, 0.9F, -0.4F, -0.4F).wrist(1, -0.6F, -0.3F, 0.7F, 0.0F, 0.9F, -0.3F);
				s.add(Stance.BACK_PITCH, 9.0F + 4.0F * push);
				s.add(Stance.BACK_YAW, 14.0F * push - 4.0F);
				s.add(Stance.HIP_X, 0.015F * (push - 0.5F) * still);
				s.add(Stance.HEAD_PITCH, 15.0F);
				s.v[Stance.LOOK] = 0.2F;
				s.v[Stance.FOOT_L + Stance.Z] += 0.09F * still;
				s.v[Stance.FOOT_R + Stance.Z] -= 0.07F * still;
			}
			case "scrub" -> {
				float c = Mth.sin(t * 5.4F);
				boolean floor = Moves.posture(m) == Actor.Pose.KNEEL;
				float side = Moves.plateau(m, 0.3F, 44) * 0.08F;

				if (floor) {
					// On all fours over the boards.
					s.v[Stance.HIP_PITCH] = 30.0F;
					s.v[Stance.HIP_Z] = -0.16F;
					s.v[Stance.HIP_Y] = -0.33F;
					s.v[Stance.BACK_PITCH] = 32.0F + c * 3.0F;
					s.v[Stance.HEAD_PITCH] = -16.0F;
					s.hand(-1, 0.1F + side, 0.09F, 0.44F + 0.1F * c).belongs(-1, 1.0F, 0.0F).hangs(-1, 0.0F).elbow(-1, 0.8F, 0.3F, -0.6F).wrist(-1, -0.15F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F);
					s.hand(1, 0.14F, 0.075F, 0.36F).belongs(1, 1.0F, 0.0F).hangs(1, 0.0F).elbow(1, 0.8F, 0.3F, -0.5F).wrist(1, -0.1F, 0.0F, 1.0F, -1.0F, 0.0F, 0.0F).open(1, 1.0F);
				} else {
					reach(s, -1, 0.1F + side + 0.05F * Mth.cos(t * 5.4F), 1.02F, 0.38F + 0.07F * c).wrist(-1, -0.2F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F);
					reach(s, 1, 0.2F, 1.0F, 0.36F).wrist(1, -0.2F, 0.0F, 1.0F, -1.0F, 0.0F, 0.0F).open(1, 1.0F);
					s.add(Stance.BACK_PITCH, 12.0F + 3.0F * c);
					s.add(Stance.HEAD_PITCH, 12.0F);
				}

				s.v[Stance.LOOK] = 0.0F;
				s.v[Stance.BROW] = -0.3F;
			}
			case "steer" -> {
				float turn = (m.wander(t * 0.22F, 45) * 0.8F + m.wander(t * 0.7F, 46) * 0.2F) * 0.7F;
				float r = 0.2F;

				for (int side = -1; side <= 1; side += 2) {
					float a = turn;
					float x = r * Mth.cos(a) * side;
					float y = r * Mth.sin(a) * side;
					s.hand(side, x * side, 1.12F + y, 0.43F).hangs(side, 0.0F).belongs(side, 0.0F, 0.0F).elbow(side, 0.8F, -0.6F, -0.3F).wrist(side, 0.0F, 0.1F, 1.0F, -Mth.sin(a) * side, Mth.cos(a), 0.0F).open(
							side, 0.0F);
				}

				s.add(Stance.HEAD_YAW, turn * 14.0F);
				s.add(Stance.BACK_ROLL, turn * -5.0F);
				s.add(Stance.BACK_PITCH, 3.0F);
			}
			case "drink" -> {
				float c = round(m, 6.5F);
				float k = Motion.bell(0.05F, 0.17F, 0.33F, 0.46F, c);
				float tip = Motion.bell(0.13F, 0.2F, 0.32F, 0.37F, c);

				if (k > 0.0F) {
					Stance to = Moves.TO.get();
					to.set(s);
					to.hand(-1, 0.045F, 1.435F + 0.02F * tip, 0.265F).belongs(-1, 0.0F, 1.0F).hangs(-1, 0.0F).elbow(-1, 0.8F, -0.7F, 0.15F).wrist(-1, -0.65F, 0.2F * tip, 0.6F, 0.0F, 1.0F, -0.15F - 0.8F * tip);
					to.add(Stance.HEAD_PITCH, -14.0F * tip);
					to.v[Stance.LIDS] = tip > 0.6F ? 1.0F : 0.0F;
					s.toward(to, k);
				}

				if (c > 0.46F && c < 0.55F) {
					s.v[Stance.SMILE] += 0.6F;
				}
			}
			case "eat" -> {
				float c = round(m, 4.2F);
				float k = Motion.bell(0.02F, 0.13F, 0.22F, 0.32F, c);
				boolean spoon = m.right != null && m.right.is("spoon");
				Stance to = Moves.TO.get();
				to.set(s);
				to.hand(-1, 0.05F, 1.42F, 0.3F).belongs(-1, 0.0F, 1.0F).hangs(-1, 0.0F).elbow(-1, 0.75F, -0.75F, 0.1F).wrist(-1, -0.45F, 0.35F, -0.65F, 0.1F, 0.8F, 0.4F);
				to.add(Stance.HEAD_PITCH, 5.0F);

				if (spoon) {
					reach(s, -1, 0.06F, 1.0F, 0.36F);
				}

				s.toward(to, k);
				// Chews on it.
				float chew = c > 0.24F && c < 0.85F ? 0.5F + 0.5F * Mth.sin(t * 13.0F) : 0.0F;
				s.v[Stance.MOUTH] = Motion.bell(0.08F, 0.12F, 0.17F, 0.2F, c);
				s.v[Stance.SMILE] += chew * 0.5F - 0.2F;
				s.add(Stance.HEAD_PITCH, chew * 1.5F);
			}
			case "cook" -> {
				float a = t * 3.4F;
				float c = round(m, 11.0F);
				float taste = Motion.bell(0.7F, 0.75F, 0.84F, 0.9F, c);
				reach(s, -1, 0.06F + Mth.cos(a) * 0.07F, 1.12F, 0.42F + Mth.sin(a) * 0.055F).elbow(-1, 1.0F, 0.0F, -0.2F).wrist(-1, -0.6F, -0.1F, 0.7F, -Mth.cos(a) * 0.2F, 1.0F, -Mth.sin(a) * 0.2F);
				Moves.hip(s, 1);
				s.add(Stance.BACK_PITCH, 7.0F);
				s.add(Stance.HEAD_PITCH, 17.0F);
				s.v[Stance.LOOK] = 0.3F;

				if (taste > 0.0F) {
					Stance to = Moves.TO.get();
					to.set(s);
					to.hand(-1, 0.13F, 1.5F, 0.42F).belongs(-1, 0.0F, 0.7F).elbow(-1, 0.9F, -0.4F, 0.1F).wrist(-1, -0.3F, 0.9F, 0.4F, 0.3F, 0.35F, 0.85F);
					to.v[Stance.HEAD_PITCH] = -4.0F;
					to.v[Stance.LIDS] = 1.0F;
					to.v[Stance.SMILE] = 0.8F;
					s.toward(to, taste);
				}
			}
			case "pour" -> {
				float c = round(m, 5.0F);
				float tip = Motion.bell(0.12F, 0.28F, 0.62F, 0.74F, c);
				reach(s, 1, 0.05F, 0.98F, 0.34F).wrist(1, -0.45F, 0.0F, 0.85F, 0.0F, 1.0F, 0.0F);
				reach(s, -1, 0.15F, 1.12F + 0.12F * tip, 0.28F).elbow(-1, 0.95F, 0.0F + 0.3F * tip, -0.3F).wrist(-1, -0.45F * tip, -0.8F * tip, 1.0F - 0.3F * tip, 0.0F, 1.0F, 0.9F * tip);
				s.add(Stance.HEAD_PITCH, 17.0F);
				s.add(Stance.HEAD_ROLL, 5.0F * tip);
				s.v[Stance.LOOK] = 0.3F;
			}
			case "serve" -> {
				float k = Motion.bell(0.1F, 0.25F, 0.6F, 0.75F, round(m, 5.0F));

				for (int side = -1; side <= 1; side += 2) {
					if (side < 0 || m.right != null && m.right.is("tray")) {
						reach(s, side, side < 0 ? 0.1F : 0.13F, 1.05F, 0.33F + 0.11F * k).wrist(side, -0.1F, 0.05F, 1.0F, 0.0F, 1.0F, 0.0F).open(side, 1.0F);
					}
				}

				s.add(Stance.BACK_PITCH, 13.0F * k);
				s.add(Stance.HEAD_PITCH, -5.0F * k);
				s.v[Stance.SMILE] += 0.6F;
			}
			case "carry" -> {
				// (As it is held; the weight shows.)
				s.add(Stance.HEAD_PITCH, 2.0F);
				s.add(Stance.HIP_Y, -0.012F * still);
			}
			case "push" -> push(s, m, t, still);
			case "haul" -> haul(s, m, t, still);
			case "fish" -> {
				float c = round(m, 9.0F);
				float jerk = Motion.bell(0.8F, 0.83F, 0.85F, 0.95F, c);
				float bob = Mth.sin(t * 1.3F) * 0.012F;
				reach(s, -1, 0.09F, 1.0F + bob + 0.1F * jerk, 0.35F).elbow(-1, 0.8F, -0.4F, -0.5F).wrist(-1, -0.05F, 0.38F + 0.55F * jerk + bob * 2.0F, 1.0F, 0.0F, 1.0F, -0.4F);
				s.v[Stance.BOTH] = 1.0F;
				s.elbow(1, 0.9F, -0.4F, -0.3F).wrist(1, -0.5F, 0.2F, 0.7F, 0.0F, 1.0F, -0.3F).open(1, 0.0F);
				s.add(Stance.BACK_PITCH, 3.0F - 13.0F * jerk);
				s.add(Stance.HEAD_PITCH, 7.0F);
				s.v[Stance.LOOK] = 0.3F;
			}
			case "mend" -> {
				if (m.right != null && m.right.is("lute")) {
					tune(s, m);
					break;
				}

				// The needle dives through the net and is drawn out wide.
				float c = round(m, 2.1F);
				float out = Motion.bell(0.25F, 0.55F, 0.62F, 0.95F, c);
				reach(s, 1, 0.03F, 1.05F, 0.34F).elbow(1, 0.9F, -0.4F, -0.2F).wrist(1, -0.6F, 0.1F, 0.75F, 0.0F, 1.0F, 0.0F);
				reach(s, -1, 0.02F + 0.2F * out, 1.03F + 0.17F * out, 0.38F - 0.02F * out).elbow(-1, 0.95F, -0.2F, -0.2F).wrist(-1, -0.85F + 0.7F * out, -0.2F + 0.4F * out, 0.45F, 0.1F, 1.0F, 0.2F);
				s.add(Stance.HEAD_PITCH, 22.0F);
				s.add(Stance.HEAD_ROLL, 5.0F * out);
				s.add(Stance.BACK_PITCH, 7.0F);
				s.v[Stance.LOOK] = 0.0F;
				s.v[Stance.GAZE_Y] = -0.6F;
			}
			case "ring" -> {
				// The bell's rope: up on the toes with it, down with the whole weight.
				float c = round(m, 2.4F);
				float up = c < 0.5F ? Motion.smooth(c / 0.5F) : 1.0F - Motion.smooth((c - 0.5F) / 0.32F);
				reach(s, -1, 0.04F, Mth.lerp(up, 0.98F, 1.86F), 0.25F).elbow(-1, 0.8F, -0.3F, -0.1F).wrist(-1, -0.6F, 0.3F, 0.6F, 0.0F, 1.0F, 0.0F);
				reach(s, 1, 0.03F, Mth.lerp(up, 1.12F, 1.97F), 0.27F).elbow(1, 0.8F, -0.3F, -0.1F).wrist(1, -0.6F, 0.3F, 0.6F, 0.0F, 1.0F, 0.0F);
				s.add(Stance.BACK_PITCH, 19.0F - 26.0F * up);
				s.add(Stance.HEAD_PITCH, -6.0F - 13.0F * up);
				s.add(Stance.HIP_Y, (-0.09F + 0.115F * up) * still);
				s.add(Stance.HIP_Z, -0.03F * (1.0F - up) * still);

				for (int side = -1; side <= 1; side += 2) {
					s.v[Stance.foot(side) + 1] += 0.035F * up * up * still;
					s.v[Stance.foot(side) + Stance.PITCH] += 20.0F * up * up * still;
				}
			}
			case "hoist" -> {
				// A rope that comes down from a wheel: hand over hand, one always holds.
				float c = round(m, 1.9F);

				for (int side = -1; side <= 1; side += 2) {
					float q = (c + (side < 0 ? 0.0F : 0.5F)) % 1.0F;
					boolean holds = q < 0.58F;
					float up = holds ? 1.0F - Motion.smooth(q / 0.58F) : Motion.smooth((q - 0.58F) / 0.42F);
					float off = holds ? 0.0F : Mth.sin((q - 0.58F) / 0.42F * Mth.PI) * 0.07F;
					reach(s, side, 0.035F + off, Mth.lerp(up, 0.98F, 1.78F), 0.27F + off).elbow(side, 0.8F, -0.35F, -0.1F).wrist(side, -0.6F, 0.3F, 0.6F, 0.0F, 1.0F, 0.0F).open(side, holds ? 0.0F : 0.6F);
				}

				float dip = 0.5F - 0.5F * Mth.cos(c * Mth.TWO_PI * 2.0F);
				s.add(Stance.BACK_PITCH, 5.0F + 6.0F * dip);
				s.add(Stance.HEAD_PITCH, -16.0F);
				s.add(Stance.HIP_Y, -0.03F * dip * still);
				s.v[Stance.LOOK] = 0.2F;
				s.v[Stance.BROW] = -0.5F;
			}
			case "stepup" -> stepUp(s, m);
			case "belay" -> {
				// Holds what hangs on the rope: both fists on it, the weight a little back.
				float strain = Mth.sin(t * 1.7F) * 0.008F;
				reach(s, -1, 0.035F, 1.42F + strain, 0.29F).elbow(-1, 0.8F, -0.35F, -0.1F).wrist(-1, -0.6F, 0.2F, 0.6F, 0.0F, 1.0F, 0.0F).open(-1, 0.0F);
				reach(s, 1, 0.035F, 1.12F + strain, 0.27F).elbow(1, 0.8F, -0.35F, -0.3F).wrist(1, -0.6F, 0.2F, 0.6F, 0.0F, 1.0F, 0.0F).open(1, 0.0F);
				s.add(Stance.BACK_PITCH, -5.0F);
				s.add(Stance.HEAD_PITCH, -12.0F);
				s.v[Stance.LOOK] = 0.5F;
			}
			case "crank" -> {
				// Both cranks of a winch, one up when the other is down; the weight goes over them.
				float turned = cranked(m);

				for (int side = -1; side <= 1; side += 2) {
					float a = side < 0 ? turned : turned + Mth.PI;
					reach(s, side, 0.25F, CRANK_Y + Mth.cos(a) * CRANK_R, CRANK_Z + Mth.sin(a) * CRANK_R).elbow(side, 0.9F, -0.4F, -0.3F).wrist(side, -0.1F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F).open(side, 0.0F);
				}

				s.add(Stance.BACK_PITCH, 15.0F);
				s.add(Stance.BACK_YAW, Mth.cos(turned) * 7.0F);
				s.add(Stance.HEAD_PITCH, -9.0F);
				s.add(Stance.HIP_Y, (-0.035F + 0.012F * Mth.cos(turned * 2.0F)) * still);
				s.v[Stance.BROW] = -0.5F;
			}
			case "play" -> play(s, m, t, still);
			case "sing" -> {
				float sway = Mth.sin(t * 1.5F);
				float swell = 0.5F + 0.5F * Mth.sin(t * 0.8F);

				for (int side = -1; side <= 1; side += 2) {
					if (side == hand || m.right == null) {
						reach(s, side, 0.31F + 0.13F * swell, 1.1F + 0.13F * swell, 0.32F).elbow(side, 0.5F, -0.8F, -0.3F).wrist(side, 0.35F, 0.35F, 0.8F, 0.8F, 0.1F, -0.4F).open(side, 1.0F);
					}
				}

				s.add(Stance.HIP_X, sway * 0.03F * still);
				s.add(Stance.BACK_ROLL, sway * 5.0F);
				s.add(Stance.HEAD_ROLL, sway * -5.0F);
				s.add(Stance.HEAD_PITCH, -7.0F - 6.0F * swell);
				s.face(0.6F, 0.4F, Mth.sin(t * 3.1F) + 0.5F * Mth.sin(t * 5.3F) > -0.55F ? 1.0F : 0.0F, swell > 0.75F ? 1.0F : 0.0F);
			}
			case "dance" -> dance(s, m, t, still, life);
			case "pray" -> {
				both(s, 0.028F, 1.13F, 0.22F);

				for (int side = -1; side <= 1; side += 2) {
					s.elbow(side, 0.8F, -0.7F, -0.2F).wrist(side, -0.05F, 0.9F, 0.35F, 0.1F, 0.3F, -0.95F).open(side, 1.0F);
				}

				s.add(Stance.BACK_PITCH, 5.0F + 2.0F * Mth.sin(t * 0.9F));
				s.add(Stance.HEAD_PITCH, 27.0F);
				s.v[Stance.LOOK] = 0.0F;
				s.v[Stance.LIDS] = 1.0F;
			}
			case "light" -> {
				if (m.right != null && m.right.carry == 1) {
					// A lantern held up.
					reach(s, -1, 0.26F, 1.62F + 0.01F * Mth.sin(t * 1.3F), 0.36F).elbow(-1, 0.6F, -0.8F, 0.0F).wrist(-1, 0.0F, 0.2F, 1.0F, 0.0F, 1.0F, 0.0F);
				} else {
					float x = m.wander(t * 0.3F, 47);
					float y = m.wander(t * 0.37F, 48);
					reach(s, -1, 0.15F, 1.28F, 0.38F).elbow(-1, 0.7F, -0.7F, -0.2F).wrist(-1, -0.1F + x * 0.35F, -0.1F + y * 0.2F, 1.0F, 0.0F, 1.0F, 0.0F);
					s.add(Stance.HEAD_YAW, x * -14.0F);
				}

				s.v[Stance.BROW] = 0.2F;
			}
			case "aloft" -> {
				// A lantern as high as the arm goes, so that others see it from afar. (A little before the shoulder: it hangs clear of the arm.)
				reach(s, -1, 0.44F, 1.9F + 0.008F * Mth.sin(t * 1.3F), 0.33F).elbow(-1, 0.95F, -0.35F, 0.0F).wrist(-1, 0.0F, 0.35F, 1.0F, 0.0F, 1.0F, 0.0F);
				s.add(Stance.SHRUG_R, 0.07F);
				s.add(Stance.BACK_ROLL, 5.0F);
				s.v[Stance.BROW] = 0.2F;
			}
			case "lookout" -> {
				float scan = Moves.plateau(m, 0.2F, 49) * 32.0F;
				s.add(Stance.HEAD_YAW, scan * 0.7F);
				s.add(Stance.BACK_YAW, scan * 0.3F);
				s.v[Stance.LOOK] = 0.35F;

				if (m.right != null && m.right.is("binoculars")) {
					for (int side = -1; side <= 1; side += 2) {
						s.hand(side, 0.1F, 1.575F, 0.29F).belongs(side, 0.0F, 1.0F).hangs(side, 0.0F).elbow(side, 0.8F, -0.8F, 0.1F).wrist(side, -0.2F, 0.4F, 0.85F, -0.2F, 0.9F, -0.4F).open(side, 0.0F);
					}
				} else if (m.pose != Actor.Pose.LEAN) {
					s.hand(hand, 0.17F, 1.71F, 0.285F).belongs(hand, 0.0F, 1.0F).hangs(hand, 0.0F).elbow(hand, 0.95F, -0.4F, 0.35F).wrist(hand, -0.95F, 0.12F, 0.05F, 0.1F, 0.2F, -0.95F).open(hand, 1.0F);

					if (m.left == null && hand < 0) {
						Moves.hip(s, 1);
					}
				}

				s.v[Stance.BROW] = -0.3F;
			}
			case "sleep" -> {
				s.v[Stance.LIDS] = 1.0F;
				s.v[Stance.LOOK] = 0.0F;

				if (m.pose != Actor.Pose.LIE) {
					float nod = round(m, 7.0F);
					float sink = Motion.smooth(nod / 0.85F) * (1.0F - Motion.step(0.86F, 0.92F, nod));
					s.add(Stance.HEAD_PITCH, 16.0F + 15.0F * sink);
					s.add(Stance.HEAD_ROLL, 12.0F);
					s.add(Stance.BACK_PITCH, 7.0F + 4.0F * sink);
				}

				s.add(Stance.BACK_PITCH, Mth.sin(t * 1.1F) * 1.4F);
				s.v[Stance.MOUTH] = m.hash(50) < 0.4F && Mth.sin(t * 1.1F) > 0.2F ? 1.0F : 0.0F;
			}
			case "cry" -> {
				float sob = Mth.sin(t * 9.0F) * Motion.bell(0.1F, 0.2F, 0.5F, 0.7F, round(m, 2.3F));

				for (int side = -1; side <= 1; side += 2) {
					if (side == hand || m.right == null) {
						s.hand(side, 0.085F, 1.545F, 0.27F).belongs(side, 0.0F, 1.0F).hangs(side, 0.0F).elbow(side, 0.6F, -0.9F, 0.1F).wrist(side, -0.12F, 1.0F, -0.06F, 0.95F, 0.12F, 0.0F).open(side, 1.0F);
					}
				}

				s.add(Stance.BACK_PITCH, 14.0F + sob * 2.5F);
				s.add(Stance.HEAD_PITCH, 20.0F + sob * 2.0F);
				s.add(Stance.SHRUG_R, 0.025F + sob * 0.014F);
				s.add(Stance.SHRUG_L, 0.025F + sob * 0.014F);
				s.v[Stance.LOOK] = 0.0F;
				s.face(0.7F, -1.0F, 0.0F, 1.0F);
			}
			case "hug" -> {
				float rock = Mth.sin(t * 1.4F);

				if (m.right != null && m.right.hold == Things.Hold.HUG) {
					// Something small is held close, the cheek on it.
					s.add(Stance.BACK_ROLL, rock * 3.0F);
					s.add(Stance.HIP_X, rock * 0.012F * still);
					s.add(Stance.HEAD_ROLL, 12.0F);
					s.add(Stance.HEAD_PITCH, 12.0F);
					s.v[Stance.LOOK] = 0.0F;
					s.face(0.3F, 0.5F, 0.0F, 1.0F);
					return;
				}

				s.hand(-1, 0.03F, 1.24F, 0.42F).belongs(-1, 0.0F, 0.0F).hangs(-1, 0.0F).elbow(-1, 1.0F, -0.35F, 0.2F).wrist(-1, -0.95F, 0.15F, -0.1F, 0.0F, 0.9F, 0.0F).open(-1, 1.0F);
				s.hand(1, 0.01F, 1.08F, 0.44F).belongs(1, 0.0F, 0.0F).hangs(1, 0.0F).elbow(1, 1.0F, -0.35F, 0.2F).wrist(1, -0.95F, 0.0F, -0.1F, 0.0F, 0.9F, 0.0F).open(1, 1.0F);
				s.add(Stance.BACK_PITCH, 7.0F);
				s.add(Stance.BACK_ROLL, rock * 2.5F);
				s.add(Stance.HIP_X, rock * 0.012F * still);
				s.add(Stance.HEAD_ROLL, 13.0F);
				s.add(Stance.HEAD_PITCH, 7.0F);
				s.v[Stance.LOOK] = 0.0F;
				s.face(0.3F, 0.5F, 0.0F, 1.0F);
			}
			case "cower" -> {
				float shiver = Mth.sin(t * 31.0F) * 0.003F;

				// The hands over the ears, the elbows drawn in before the chest.
				for (int side = -1; side <= 1; side += 2) {
					s.hand(side, 0.268F, 1.6F + shiver, -0.01F).belongs(side, 0.0F, 1.0F).hangs(side, 0.0F).elbow(side, 0.75F, -0.75F, 0.55F).wrist(side, -0.05F, 0.92F, -0.35F, 0.0F, -0.3F, -0.95F).open(side, 1.0F);
				}

				s.add(Stance.BACK_PITCH, 20.0F);
				s.v[Stance.HEAD_PITCH] = 20.0F + shiver * 200.0F;
				s.v[Stance.LOOK] = 0.15F;
				s.v[Stance.SHRUG_R] = 0.03F;
				s.v[Stance.SHRUG_L] = 0.03F;
				s.face(1.0F, -1.0F, 0.0F, Mth.sin(t * 0.7F) > -0.3F ? 1.0F : 0.0F);
			}
			case "clutch" -> {
				float shiver = Mth.sin(t * 31.0F) * 0.003F;

				// Frightened, but with others so near that there is only room for one's own arms about oneself.
				s.hand(-1, 0.03F, 1.24F + shiver, 0.42F).belongs(-1, 0.0F, 0.0F).hangs(-1, 0.0F).elbow(-1, 1.0F, -0.35F, 0.2F).wrist(-1, -0.95F, 0.15F, -0.1F, 0.0F, 0.9F, 0.0F).open(-1, 1.0F);
				s.hand(1, 0.01F, 1.08F + shiver, 0.44F).belongs(1, 0.0F, 0.0F).hangs(1, 0.0F).elbow(1, 1.0F, -0.35F, 0.2F).wrist(1, -0.95F, 0.0F, -0.1F, 0.0F, 0.9F, 0.0F).open(1, 1.0F);
				s.add(Stance.BACK_PITCH, 9.0F);
				s.v[Stance.HEAD_PITCH] = 14.0F + shiver * 200.0F;
				s.v[Stance.LOOK] = 0.4F;
				s.v[Stance.SHRUG_R] = 0.04F;
				s.v[Stance.SHRUG_L] = 0.04F;
				s.face(1.0F, -1.0F, 0.0F, Mth.sin(t * 0.7F) > 0.6F ? 1.0F : 0.0F);
			}
			case "handsup" -> {
				float tremble = Mth.sin(t * 17.0F) * 0.004F;

				for (int side = -1; side <= 1; side += 2) {
					s.hand(side, 0.42F, 1.69F + tremble, 0.13F).belongs(side, 0.0F, 0.0F).hangs(side, 0.0F).elbow(side, 0.95F, -0.4F, 0.0F).wrist(side, 0.12F, 1.0F, 0.0F, -1.0F, 0.1F, 0.0F).open(side, 1.0F);
				}

				s.face(0.8F, -0.6F, 0.0F, 0.0F);
			}
			case "handhold" -> {
				// A child reaches up, a grown one down to the side.
				boolean small = m.mateTall;
				int side = m.mate;
				float swing = Mth.sin(t * 1.7F) * 0.03F * life;
				s.hand(side, m.mateOut, small ? 1.46F : 0.83F + Math.max(0.0F, m.mateAhead) * 0.4F, m.mateAhead + swing).belongs(side, 0.0F, 0.0F).hangs(side, small ? 0.0F : 0.7F).elbow(side, 0.7F, 0.0F, -0.7F).open(side, 0.3F).loose(side);

				if (small) {
					s.add(Stance.BACK_ROLL, 4.0F * side);
				}
			}
			case "hum" -> {
				float sway = Mth.sin(t * 2.0F);
				s.add(Stance.BACK_ROLL, sway * 3.0F);
				s.add(Stance.HIP_X, sway * 0.018F * still);
				s.add(Stance.HIP_ROLL, sway * -2.0F * still);
				s.add(Stance.HEAD_ROLL, sway * 6.0F);
				s.add(Stance.HEAD_PITCH, Mth.sin(t * 4.0F) * 2.0F);
				s.face(0.35F, 0.7F, 0.0F, Moves.plateau(m, 0.3F, 51) > 0.3F ? 1.0F : 0.0F);

				// A foot beats time.
				if (still > 0.5F) {
					s.v[Stance.FOOT_L + Stance.PITCH] -= 13.0F * Math.max(0.0F, Mth.sin(t * 4.0F));
				}
			}
			case "count" -> {
				int n = nth(m, 0.85F);
				float c = round(m, 0.85F);
				float tap = Motion.bell(0.0F, 0.25F, 0.4F, 0.8F, c);
				float x = (n % 5 - 2) * 0.085F;
				reach(s, hand, 0.12F + hand * x, 1.2F - 0.03F * tap, 0.42F + 0.07F * tap).elbow(hand, 0.8F, -0.6F, -0.2F).wrist(hand, -0.15F + hand * x * 1.6F, -0.2F, 1.0F, -0.5F, 0.8F, 0.0F).open(hand, 1.0F);
				s.add(Stance.HEAD_YAW, x * 90.0F);
				s.add(Stance.HEAD_PITCH, 7.0F + 4.0F * tap);
				s.v[Stance.LOOK] = 0.3F;
				s.v[Stance.MOUTH] = tap > 0.5F ? 1.0F : 0.0F;

				if (m.left == null && hand < 0) {
					reach(s, 1, 0.12F, 0.98F, 0.26F).wrist(1, -0.4F, 0.3F, 0.8F, 0.9F, 0.4F, 0.0F).open(1, 0.6F);
				}
			}
			case "salute" -> {
				s.hand(hand, 0.235F, 1.69F, 0.2F).belongs(hand, 0.0F, 1.0F).hangs(hand, 0.0F).elbow(hand, 1.0F, 0.1F, 0.1F).wrist(hand, -0.75F, 0.55F, 0.1F, 0.2F, 0.2F, -0.95F).open(hand, 1.0F);
				s.add(Stance.BACK_PITCH, -4.0F);

				if (still > 0.0F) {
					// Heels together, chest out.
					for (int side = -1; side <= 1; side += 2) {
						int f = Stance.foot(side);
						s.v[f] = Mth.lerp(still, s.v[f], side * 0.075F);
						s.v[f + 2] = Mth.lerp(still, s.v[f + 2], 0.0F);
					}
				}
			}
			case "halt" -> {
				// The palm held out against whoever comes, the chest behind it: not one step further.
				float firm = Mth.sin(t * 2.1F) * 0.006F;
				s.hand(hand, 0.17F, 1.4F, 0.5F + firm).belongs(hand, 0.0F, 0.0F).hangs(hand, 0.0F).elbow(hand, 0.65F, -0.8F, -0.1F).wrist(hand, 0.02F, 1.0F, -0.16F, -1.0F, 0.08F, 0.06F).open(hand, 1.0F);
				s.add(Stance.BACK_YAW, hand * -7.0F);
				s.add(Stance.HEAD_YAW, hand * 7.0F);
				s.add(Stance.BACK_PITCH, 2.5F);
				planted(s, still, 0.15F, 0.1F, -hand);
				s.face(-0.8F, -0.6F, 0.0F, 0.1F);
			}
			case "loom" -> {
				// Close to somebody: bent towards them, the chin down, the fists shut.
				float breath = Mth.sin(t * 1.5F);
				s.add(Stance.BACK_PITCH, 9.0F + breath * 0.8F);
				s.add(Stance.HEAD_PITCH, 5.0F);
				s.v[Stance.SHRUG_R] = 0.022F;
				s.v[Stance.SHRUG_L] = 0.022F;

				for (int side = -1; side <= 1; side += 2) {
					if ((side > 0 ? m.right : m.left) == null) {
						s.hand(side, 0.345F, 0.86F + breath * 0.004F, 0.1F).belongs(side, 0.0F, 0.0F).hangs(side, 0.5F).elbow(side, 0.75F, 0.0F, -0.7F).open(side, 0.0F);
					}
				}

				planted(s, still, 0.17F, 0.13F, 1);
				s.v[Stance.LOOK] = 1.0F;
				s.face(-1.0F, -0.8F, 0.0F, 0.25F);
			}
			case "ease" -> {
				// As they stand on parade: feet apart, hands behind the back, eyes ahead.
				for (int side = -1; side <= 1; side += 2) {
					if ((side > 0 ? m.right : m.left) == null) {
						s.hand(side, 0.05F, 0.98F, -0.265F).belongs(side, 0.0F, 0.0F).hangs(side, 0.0F).elbow(side, 1.0F, -0.1F, -0.4F).wrist(side, -1.0F, -0.15F, -0.1F, 0.0F, 0.3F, -1.0F).open(side, 0.7F);
					}
				}

				s.add(Stance.BACK_PITCH, -3.0F);
				s.add(Stance.HEAD_PITCH, -2.0F);
				planted(s, still, 0.17F, 0.0F, 1);
				s.face(-0.55F, -0.35F, 0.0F, 0.15F);
			}
			case "kneelhurt" -> {
				float pant = Mth.sin(t * 4.2F);
				s.v[Stance.BACK_PITCH] = 27.0F + pant * 2.5F;
				s.v[Stance.BACK_ROLL] = 7.0F;
				s.v[Stance.HEAD_PITCH] = -5.0F - pant * 2.0F;
				s.hand(-1, 0.06F, 0.92F, 0.17F).belongs(-1, 0.0F, 0.0F).hangs(-1, 0.0F).elbow(-1, 0.95F, -0.1F, -0.4F).wrist(-1, -0.9F, -0.1F, 0.2F, 0.1F, 0.8F, 0.5F).open(-1, 1.0F);
				s.hand(1, 0.3F, 0.07F, 0.26F).belongs(1, 1.0F, 0.0F).hangs(1, 0.0F).elbow(1, 0.6F, 0.1F, -0.6F).wrist(1, 0.1F, 0.0F, 1.0F, -1.0F, 0.0F, 0.0F).open(1, 1.0F);
				s.v[Stance.LOOK] = 0.6F;
				s.face(-0.9F, -0.8F, pant > 0.3F ? 1.0F : 0.0F, 0.0F);
			}
			case "wardoff" -> {
				// On one knee, one hand on the ground, the other arm over the head against what comes from above.
				float pant = Mth.sin(t * 5.6F);
				s.v[Stance.BACK_PITCH] = 13.0F + pant * 1.6F;
				s.v[Stance.BACK_ROLL] = 9.0F;
				s.v[Stance.HEAD_PITCH] = -24.0F - pant * 1.5F;
				s.hand(-1, 0.10F, 1.30F + pant * 0.006F, 0.27F).belongs(-1, 0.0F, 0.0F).hangs(-1, 0.0F).elbow(-1, 0.85F, 0.25F, 0.45F).wrist(-1, -0.5F, 0.35F, 0.2F, 0.0F, 1.0F, 0.35F).open(-1, 1.0F);
				s.hand(1, 0.33F, 0.07F, 0.12F).belongs(1, 1.0F, 0.0F).hangs(1, 0.0F).elbow(1, 0.6F, 0.1F, -0.6F).wrist(1, 0.1F, 0.0F, 1.0F, -1.0F, 0.0F, 0.0F).open(1, 1.0F);
				s.v[Stance.LOOK] = 0.3F;
				s.face(1.0F, -1.0F, 0.6F, 0.0F);
			}
			case "sit_floor" -> {
			}
			case "whistle" -> {
				float sway = Mth.sin(t * 1.9F);

				for (int side = -1; side <= 1; side += 2) {
					if (side == hand || m.right == null) {
						s.hand(side, 0.2F, 0.8F, 0.085F).belongs(side, 0.0F, 0.0F).hangs(side, 0.0F).elbow(side, 1.0F, -0.1F, -0.6F).wrist(side, -0.15F, -1.0F, 0.1F, -0.3F, 0.0F, 0.9F);
					}
				}

				s.add(Stance.HEAD_ROLL, sway * 6.0F);
				s.add(Stance.HEAD_PITCH, -6.0F);
				s.add(Stance.HIP_Y, Math.abs(Mth.sin(t * 1.9F)) * 0.012F * still);
				s.face(0.5F, 0.0F, 1.0F, 0.0F);
				s.v[Stance.GAZE_Y] = 0.5F;
			}
			case "paint" -> {
				float c = round(m, 2.2F);
				float down = c < 0.62F ? Motion.smooth(c / 0.62F) : 1.0F - Motion.smooth((c - 0.62F) / 0.38F);
				float x = Moves.plateau(m, 0.45F, 52) * 0.1F;
				reach(s, -1, 0.14F + x, 1.52F - 0.42F * down, 0.43F - 0.03F * (c > 0.62F ? 1.0F : 0.0F)).elbow(-1, 0.75F, -0.7F, -0.1F).wrist(-1, 0.0F, 0.5F - 0.9F * down, 0.9F, 1.0F, 0.1F, 0.0F);
				s.add(Stance.BACK_PITCH, 5.0F * down);
				s.add(Stance.HEAD_PITCH, 15.0F * down - 6.0F);
				s.add(Stance.HEAD_ROLL, Moves.plateau(m, 0.2F, 53) * 8.0F);
				s.v[Stance.LOOK] = 0.2F;

				if (m.left == null) {
					Moves.hip(s, 1);
				}
			}
			case "open" -> {
				// A handle: grasped, turned, drawn aside.
				float c = Mth.clamp(m.age / 1.6F, 0.0F, 1.0F);
				float go = Motion.step(0.0F, 0.25F, c);
				float turn = Motion.step(0.28F, 0.5F, c);
				float pull = Motion.step(0.5F, 0.95F, c);
				Stance to = Moves.TO.get();
				to.set(s);
				reach(to, hand, 0.16F + 0.16F * pull, 1.05F, 0.47F - 0.19F * pull).elbow(hand, 0.7F, -0.6F, -0.3F).wrist(hand, -0.1F, 0.0F, 1.0F, 0.9F * turn, 1.0F - turn, 0.0F);
				to.add(Stance.BACK_PITCH, 7.0F - 9.0F * pull);
				to.add(Stance.BACK_YAW, hand * -10.0F + hand * 22.0F * pull);
				s.toward(to, go);
			}
			case "touch" -> {
				// Somebody who sees with the hand: it lies flat on what is before them and goes a little to and fro.
				float go = Motion.step(0.0F, 1.0F, Mth.clamp(m.age / 0.9F, 0.0F, 1.0F));
				float slide = Moves.plateau(m, 0.5F, 57);
				Stance to = Moves.TO.get();
				to.set(s);
				reach(to, hand, 0.12F + 0.05F * slide, 0.98F + 0.05F * Mth.sin(t * 0.8F), 0.41F).elbow(hand, 0.6F, -0.8F, 0.0F).wrist(hand, 0.0F, 0.85F, 0.35F, -0.2F, -0.3F, 0.9F);
				to.add(Stance.BACK_PITCH, 9.0F);
				to.add(Stance.HEAD_YAW, hand * 16.0F);
				to.add(Stance.HEAD_PITCH, -4.0F);
				s.toward(to, go);
			}
			case "knock" -> {
				float c = round(m, 3.2F);
				float k = Motion.bell(0.0F, 0.1F, 0.45F, 0.6F, c);
				float hit = Math.max(0.0F, Mth.sin((c - 0.12F) * 3.2F * 17.0F)) * (c > 0.12F && c < 0.47F ? 1.0F : 0.0F);
				Stance to = Moves.TO.get();
				to.set(s);
				reach(to, hand, 0.15F, 1.36F, 0.36F + 0.07F * hit).elbow(hand, 0.6F, -0.8F, 0.0F).wrist(hand, -0.15F, 0.75F - 0.5F * hit, 0.5F, -0.5F, 0.4F, -0.5F);
				to.add(Stance.BACK_PITCH, 4.0F);
				s.toward(to, k);

				if (k < 0.2F) {
					// Listens at the door.
					s.add(Stance.HEAD_YAW, 22.0F * (1.0F - k * 5.0F) * Motion.step(0.62F, 0.72F, c));
				}
			}
			case "beckon" -> {
				float c = round(m, 2.8F);
				float k = Motion.bell(0.0F, 0.12F, 0.62F, 0.78F, c);
				float curl = 0.5F + 0.5F * Mth.sin(c * 2.8F * 9.5F);
				Stance to = Moves.TO.get();
				to.set(s);
				reach(to, hand, 0.24F, 1.26F + 0.07F * curl, 0.46F - 0.15F * curl).elbow(hand, 0.6F, -0.85F, -0.1F).wrist(hand, -0.1F, 0.15F + 1.1F * curl, 0.9F - 1.0F * curl, 1.0F, 0.0F, 0.0F).open(hand,
						1.0F - 0.6F * curl);
				to.add(Stance.HEAD_PITCH, -4.0F * curl);
				to.add(Stance.BACK_PITCH, -3.0F * curl);
				to.v[Stance.SMILE] += 0.4F;
				s.toward(to, k);
			}
			case "stretch" -> {
				float c = round(m, 5.5F);
				float k = Motion.bell(0.05F, 0.3F, 0.55F, 0.75F, c);
				Stance to = Moves.TO.get();
				to.set(s);
				reach(to, -1, 0.34F, 1.96F, 0.02F).elbow(-1, 1.0F, 0.0F, 0.3F).wrist(-1, 0.1F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F);
				reach(to, 1, 0.31F, 1.99F, 0.05F).elbow(1, 1.0F, 0.0F, 0.3F).wrist(1, 0.1F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F);
				to.add(Stance.BACK_PITCH, -15.0F);
				to.add(Stance.BACK_ROLL, 8.0F * Mth.sin(t * 1.1F));
				to.add(Stance.HEAD_PITCH, -14.0F);
				to.add(Stance.HIP_Y, 0.012F * still);
				to.face(0.6F, -0.2F, 1.0F, 1.0F);
				s.toward(to, k);
			}
			case "warm" -> {
				float rub = Motion.bell(0.55F, 0.62F, 0.85F, 0.93F, round(m, 6.0F));
				float slide = Mth.sin(t * 13.0F) * 0.035F * rub;

				for (int side = -1; side <= 1; side += 2) {
					reach(s, side, Mth.lerp(rub, 0.13F, 0.028F), Mth.lerp(rub, 1.0F, 1.05F), Mth.lerp(rub, 0.47F, 0.3F) + side * slide).elbow(side, 0.7F, -0.7F, -0.3F).wrist(side, 0.0F, Mth.lerp(rub, 0.55F, 0.2F), 1.0F,
							Mth.lerp(rub, -1.0F, 0.0F), Mth.lerp(rub, 0.0F, 1.0F), 0.0F).open(side, 1.0F);
				}

				s.add(Stance.BACK_PITCH, 9.0F);
				s.add(Stance.HEAD_PITCH, 6.0F);
				s.add(Stance.SHRUG_R, 0.018F);
				s.add(Stance.SHRUG_L, 0.018F);
				s.v[Stance.SMILE] += 0.2F;
			}
			case "smoke" -> {
				float c = round(m, 8.0F);
				float k = Motion.bell(0.08F, 0.17F, 0.3F, 0.38F, c);
				Stance to = Moves.TO.get();
				to.set(s);
				to.hand(-1, 0.055F, 1.445F, 0.36F).belongs(-1, 0.0F, 1.0F).hangs(-1, 0.0F).elbow(-1, 0.6F, -0.9F, 0.0F).wrist(-1, 0.1F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F);
				to.v[Stance.LIDS] = k > 0.8F ? 0.6F : 0.0F;
				s.toward(to, k);
				s.v[Stance.MOUTH] = c > 0.42F && c < 0.55F ? 1.0F : 0.0F;
				s.add(Stance.HEAD_PITCH, c > 0.4F && c < 0.58F ? -6.0F * Motion.bell(0.4F, 0.44F, 0.52F, 0.58F, c) : 0.0F);
			}
			case "trade" -> {
				float c = round(m, 4.4F);
				float offer = Motion.bell(0.0F, 0.12F, 0.38F, 0.5F, c);
				float ask = Motion.bell(0.5F, 0.62F, 0.86F, 0.97F, c);

				if (m.right != null) {
					reach(s, -1, 0.17F, 1.05F + 0.06F * offer, 0.3F + 0.16F * offer).wrist(-1, -0.2F, 0.1F, 1.0F, 0.0F, 1.0F, 0.0F);
				}

				reach(s, 1, 0.24F, 1.06F, 0.28F + 0.18F * ask).wrist(1, 0.05F, 0.05F + 0.25F * Mth.sin(t * 5.0F) * ask, 1.0F, 1.0F, 0.15F, 0.0F).open(1, 1.0F);
				s.add(Stance.BACK_PITCH, 5.0F * offer);
				s.add(Stance.HEAD_ROLL, 9.0F * ask);
				s.face(0.5F * ask, m.b.mood + 0.3F, Mth.sin(t * 8.0F) * m.wander(t * 2.0F, 54) > 0.05F ? 1.0F : 0.0F, 0.0F);
			}
			case "weigh" -> {
				float swing = Mth.sin(t * 1.9F) * (0.4F + 0.6F * Math.abs(m.wander(t * 0.2F, 55)));
				reach(s, -1, 0.17F, 1.35F, 0.37F).elbow(-1, 0.7F, -0.8F, 0.0F).wrist(-1, -0.2F, 0.2F, 1.0F, 0.0F, 1.0F, 0.0F);
				m.rig.swingZ += swing * 7.0F;

				if (m.left == null) {
					float add = Motion.bell(0.2F, 0.35F, 0.5F, 0.65F, round(m, 4.0F));
					reach(s, 1, 0.12F - 0.1F * add, 1.0F + 0.12F * add, 0.3F + 0.07F * add).wrist(1, -0.6F, 0.2F, 0.7F, 0.3F, 0.8F, 0.0F);
				}

				s.add(Stance.HEAD_ROLL, 9.0F * Moves.plateau(m, 0.3F, 56));
				s.add(Stance.HEAD_PITCH, 4.0F);
				s.v[Stance.LOOK] = 0.2F;
				s.v[Stance.BROW] = -0.35F;
			}
			default -> Shows.act(s, m);
		}
	}

	/** How somebody speaks: how fast one gesture follows the other, how large they are, head and back meanwhile, the face. */
	private record Mood(float pace, float size, float head, float back, float brow, float smile, float still) {
	}

	private static final Mood PLAIN = new Mood(1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.18F);
	private static final java.util.Map<String, Mood> MOODS = java.util.Map.of(
			// One who gives orders, or threatens: the chin down, the brows too, few gestures, and each of them means it.
			"hard", new Mood(0.6F, 0.85F, 4.0F, 3.0F, -1.0F, -0.45F, 0.34F),
			// The same one, shouting.
			"fury", new Mood(1.15F, 1.45F, 1.0F, 8.0F, -1.0F, -0.45F, 0.1F),
			// A question: open hands, the head aside, the brows up.
			"ask", new Mood(0.85F, 1.0F, -2.0F, 3.0F, 0.6F, 0.1F, 0.22F),
			// Called out, or in anger: large, quick, leaning into it.
			"loud", new Mood(1.35F, 1.7F, -4.0F, 6.0F, -0.4F, 0.0F, 0.06F),
			// Under one's breath, or with stops: close to the body, and seldom.
			"low", new Mood(0.6F, 0.55F, 7.0F, 5.0F, -0.1F, 0.0F, 0.45F),
			// It is hard to say: the head down, the hands with oneself.
			"sad", new Mood(0.5F, 0.4F, 12.0F, 6.0F, 0.7F, -0.7F, 0.5F),
			// Glad.
			"warm", new Mood(1.05F, 1.15F, -2.0F, 0.0F, 0.35F, 0.8F, 0.12F));

	/** Gestures while speaking: another every second or two, a beat with the words, the head with them. */
	private static void talk(Stance s, Motion m, float life) {
		Mood mood = m.act.length() > 5 ? MOODS.getOrDefault(m.act.substring(5), PLAIN) : PLAIN;
		float pace = 0.62F * m.b.tempo * (0.75F + 0.25F * life) * mood.pace;
		float x = m.t * pace + m.own * 31.0F;
		int n = Mth.floor(x);
		float f = x - n;
		float beat = Mth.sin(m.t * 6.3F + m.wander(m.t, 60) * 2.0F) * mood.size;
		boolean right = m.right == null || m.right.hold == Things.Hold.DOWN && m.right.carry != 1;
		boolean left = m.left == null && (m.right == null || !m.right.both && m.right.carry != 2 && m.right.carry != 3);
		Stance to = Moves.TO.get();
		s.add(Stance.HEAD_PITCH, mood.head);
		s.add(Stance.BACK_PITCH, mood.back);

		// Out of the gesture before into this one.
		float in = Motion.step(0.0F, 0.32F / Math.max(1.0F, mood.pace * 0.8F), f);

		if (in < 1.0F) {
			to.set(s);
			gesture(to, m, n - 1, beat, right, left, mood);
			Stance was = WAS.get();
			was.set(to);
			to.set(s);
			gesture(to, m, n, beat, right, left, mood);
			was.toward(to, in);
			s.set(was);
		} else {
			gesture(s, m, n, beat, right, left, mood);
		}

		lips(s, m);
		float lively = life * (0.5F + 0.5F * mood.size);
		s.add(Stance.HEAD_PITCH, m.wander(m.t * 1.3F, 63) * 4.5F * lively + beat * 1.2F);
		s.add(Stance.HEAD_ROLL, m.wander(m.t * 0.8F, 64) * 6.0F * lively + (mood.brow > 0.5F && mood.smile > 0.0F ? 4.0F : 0.0F));
		s.add(Stance.HEAD_YAW, m.wander(m.t * 0.7F, 65) * 6.0F * lively);
		s.v[Stance.BROW] = mood.brow + m.wander(m.t * 0.9F, 66) * (mood.brow < -0.9F ? 0.1F : 0.6F);
		s.v[Stance.SMILE] += mood.smile;

		if (mood.smile < -0.5F && m.wander(m.t * 0.4F, 67) > 0.35F) {
			s.v[Stance.LIDS] = 1.0F;
		}
	}

	/** The lips: syllables, with stops between the phrases. */
	static void lips(Stance s, Motion m) {
		float phrase = m.wander(m.t * 0.55F, 61);
		float syllable = Mth.sin(m.t * 17.0F + m.wander(m.t * 2.1F, 62) * 5.0F);
		s.v[Stance.MOUTH] = phrase > -0.55F && syllable > -0.1F ? 1.0F : 0.0F;
	}

	private static final ThreadLocal<Stance> WAS = ThreadLocal.withInitial(Stance::new);

	/** What the hands of somebody do who does not ask twice: a finger at whoever is meant, a cut through the air, a fist; else behind the back. */
	private static void orders(Stance s, Motion m, float pick, float beat, int side, boolean both) {
		planted(s, m.still, 0.15F, 0.07F, -side);

		if (pick < 0.0F || pick > 0.82F) {
			if (both) {
				for (int hand = -1; hand <= 1; hand += 2) {
					s.hand(hand, 0.05F, 0.98F, -0.265F).belongs(hand, 0.0F, 0.0F).hangs(hand, 0.0F).elbow(hand, 1.0F, -0.1F, -0.4F).wrist(hand, -1.0F, -0.15F, -0.1F, 0.0F, 0.3F, -1.0F).open(hand, 0.7F);
				}
			}
		} else if (pick < 0.32F) {
			float a = Mth.clamp(m.turn, -50.0F, 50.0F) * Mth.DEG_TO_RAD;
			float far = 0.55F + 0.035F * Math.max(0.0F, beat);
			s.hand(side, (0.16F * side + Mth.sin(a) * far) * side, 1.33F, Mth.cos(a) * far).hangs(side, 0.0F).belongs(side, 0.0F, 0.0F).elbow(side, 0.6F, -0.8F, -0.1F).wrist(side, Mth.sin(a) * side, 0.06F, Mth.cos(a), -0.6F, 0.75F, 0.0F).open(side, 1.0F);
			s.add(Stance.BACK_YAW, side * -6.0F);
		} else if (pick < 0.6F) {
			reach(s, side, 0.2F, 1.12F - 0.05F * Math.max(0.0F, beat), 0.4F).elbow(side, 0.6F, -0.8F, -0.2F).wrist(side, -0.15F, 0.05F, 1.0F, 0.1F, 1.0F, 0.0F).open(side, 1.0F);
			s.add(Stance.BACK_YAW, side * -4.0F);
		} else {
			reach(s, side, 0.13F, 1.24F - 0.03F * Math.max(0.0F, beat), 0.3F).elbow(side, 0.6F, -0.9F, -0.1F).wrist(side, -0.35F, 0.85F, 0.25F, -0.7F, -0.2F, 0.5F).open(side, 0.0F);
			s.add(Stance.BACK_PITCH, 3.0F);
		}
	}

	private static void gesture(Stance s, Motion m, int n, float beat, boolean right, boolean left, Mood mood) {
		// (Some of the time the hands rest: more so for whoever speaks low, less so for the lively.)
		float rests = mood.still / Mth.clamp(m.b.life, 0.6F, 1.4F);
		float pick = (Motion.hash(m.seed + 201, n) - rests) / (1.0F - rests);
		int side = Motion.hash(m.seed + 202, n) < 0.62F ? -1 : 1;

		if (side < 0 && !right) {
			side = 1;
		}

		if (side > 0 && !left) {
			side = -1;

			if (!right) {
				return;
			}
		}

		if (mood.brow < -0.9F) {
			orders(s, m, pick, beat, side, right && left);
			return;
		}

		if (pick < 0.0F) {
			return;
		}

		float up = beat * 0.02F * m.b.life;
		float big = mood.size - 1.0F;
		boolean both = right && left;

		if (mood.smile < -0.5F) {
			// Hands that do not know where to go: at the heart, round the other arm, one in the other.
			if (pick < 0.3F) {
				reach(s, side, -0.02F, 1.17F, 0.19F).elbow(side, 0.9F, -0.5F, 0.1F).wrist(side, -0.95F, 0.2F, 0.0F, 0.1F, 0.95F, 0.2F).open(side, 1.0F);
			} else if (pick < 0.6F && both) {
				reach(s, side, -0.17F, 1.04F, 0.23F).elbow(side, 0.9F, -0.6F, 0.0F).wrist(side, -0.95F, 0.05F, -0.1F, 0.0F, 0.9F, 0.3F).open(side, 0.7F);
			} else if (both) {
				Moves.clasped(s);
			}

			return;
		}

		if (pick < 0.2F) {
			// An open palm.
			reach(s, side, 0.31F + big * 0.05F, 1.08F + up + big * 0.05F, 0.33F + big * 0.05F).elbow(side, 0.35F, -0.9F, -0.4F).wrist(side, 0.2F, 0.2F, 0.95F, 0.85F, 0.5F, 0.0F).open(side, 1.0F);
			s.add(Stance.BACK_YAW, side * 3.0F);
		} else if (pick < 0.34F && both) {
			// Both hands, as if they held it.
			for (int k = -1; k <= 1; k += 2) {
				reach(s, k, 0.2F + big * 0.06F, 1.1F + up * 1.2F + big * 0.04F, 0.35F).elbow(k, 0.7F, -0.7F, -0.3F).wrist(k, -0.05F, 0.25F, 0.95F, -0.2F, 0.95F, 0.0F).open(k, 1.0F);
			}
		} else if (pick < 0.44F) {
			// A finger raised.
			reach(s, side, 0.27F, 1.34F + up * 1.5F, 0.28F).elbow(side, 0.5F, -0.9F, 0.0F).wrist(side, -0.05F, 1.0F, 0.15F, -0.4F, 0.1F, -0.8F).open(side, 0.6F);
		} else if (pick < 0.52F) {
			// A hand on the heart.
			reach(s, side, -0.02F, 1.17F + up * 0.3F, 0.19F).elbow(side, 0.9F, -0.5F, 0.1F).wrist(side, -0.95F, 0.2F, 0.0F, 0.1F, 0.95F, 0.2F).open(side, 1.0F);
		} else if (pick < 0.6F && both) {
			// Counts it on the fingers.
			reach(s, -1, 0.02F, 1.13F + up, 0.3F).elbow(-1, 0.8F, -0.6F, -0.2F).wrist(-1, -0.7F, -0.1F, 0.6F, 0.1F, 0.9F, 0.0F).open(-1, 0.4F);
			reach(s, 1, 0.08F, 1.06F, 0.33F).elbow(1, 0.8F, -0.6F, -0.2F).wrist(1, -0.45F, 0.4F, 0.75F, 0.8F, 0.5F, 0.0F).open(1, 1.0F);
		} else if (pick < 0.68F) {
			Moves.hip(s, side);
		} else if (pick < 0.76F) {
			// More or less: a flat hand, tipped to and fro.
			float tip = Mth.sin(m.t * 7.5F) * 0.45F;
			reach(s, side, 0.25F, 1.1F + up, 0.38F).elbow(side, 0.6F, -0.8F, -0.3F).wrist(side, -0.05F, 0.1F, 1.0F, -0.9F, 0.15F + tip, 0.0F).open(side, 1.0F);
			s.add(Stance.HEAD_ROLL, -side * 4.0F);
		} else if (pick < 0.84F && both) {
			// The edge of one hand into the other: that is how it is.
			float chop = Math.max(0.0F, Mth.sin(m.t * 6.3F));
			reach(s, 1, 0.05F, 1.02F, 0.33F).elbow(1, 0.85F, -0.6F, -0.2F).wrist(1, -0.45F, 0.1F, 0.85F, 0.95F, 0.2F, 0.3F).open(1, 1.0F);
			reach(s, -1, 0.03F, 1.12F + chop * 0.07F, 0.35F).elbow(-1, 0.8F, -0.5F, -0.2F).wrist(-1, -0.25F, 0.15F, 0.95F, 0.1F, 1.0F, 0.0F).open(-1, 1.0F);
		} else if (pick < 0.92F) {
			// Over there, with the thumb or the whole hand.
			reach(s, side, 0.38F, 1.2F + up, 0.24F).elbow(side, 0.3F, -0.95F, -0.2F).wrist(side, 0.6F, 0.55F, 0.45F, 0.3F, 0.3F, -0.85F).open(side, 0.8F);
			s.add(Stance.HEAD_YAW, side * 7.0F);
		} else if (both) {
			// Calm down: both palms to the floor.
			for (int k = -1; k <= 1; k += 2) {
				reach(s, k, 0.25F, 1.0F + up * 1.6F, 0.36F).elbow(k, 0.7F, -0.6F, -0.3F).wrist(k, -0.05F, 0.05F, 1.0F, -1.0F, 0.1F, 0.0F).open(k, 1.0F);
			}
		}
	}

	private static void push(Stance s, Motion m, float t, float still) {
		float c = round(m, 1.5F);
		both(s, 0.17F, 1.24F, 0.5F);

		for (int side = -1; side <= 1; side += 2) {
			s.elbow(side, 0.7F, -0.7F, -0.1F).wrist(side, 0.0F, 0.75F, 0.5F, -0.95F, 0.1F, 0.0F).open(side, 1.0F);
		}

		s.add(Stance.BACK_PITCH, 11.0F);
		s.v[Stance.LOOK] = 0.3F;
		s.v[Stance.BROW] = -0.7F;

		if (still > 0.0F) {
			// Braced: the back leg stretched, the feet work.
			float strain = Mth.sin(t * 11.0F) * 0.003F;
			s.v[Stance.HIP_Y] = Mth.lerp(still, s.v[Stance.HIP_Y], -0.13F + strain);
			s.v[Stance.HIP_Z] = Mth.lerp(still, s.v[Stance.HIP_Z], 0.02F);
			s.v[Stance.HIP_PITCH] = Mth.lerp(still, s.v[Stance.HIP_PITCH], 24.0F);
			s.v[Stance.HEAD_PITCH] -= 24.0F * still;
			float slip = c < 0.8F ? c / 0.8F : 1.0F - (c - 0.8F) / 0.2F;
			float lift = c > 0.8F ? Mth.sin((c - 0.8F) / 0.2F * Mth.PI) * 0.05F : 0.0F;
			s.foot(-1, 0.12F, Build.ANKLE + 0.045F + lift, -0.36F - 0.05F * slip, 26.0F, 6.0F, 3.0F);
			s.foot(1, 0.12F, Build.ANKLE, 0.13F, 0.0F, 5.0F, 6.0F);
		} else {
			s.add(Stance.HIP_PITCH, 12.0F);
			s.add(Stance.HEAD_PITCH, -14.0F);
		}
	}

	/** The axle of the winch somebody cranks, before them (blocks over the floor, ahead), and how long its cranks are. */
	static final float CRANK_Y = 1.02F;
	static final float CRANK_Z = 0.46F;
	static final float CRANK_R = 0.17F;

	/** How far the cranks are turned (radians). */
	static float cranked(Motion m) {
		return round(m, 1.5F) * Mth.TWO_PI;
	}

	/** One pull at a rope (seconds). */
	static final float HAUL = 2.2F;

	/** How far a pull is: 0 the arms stretched ahead, 1 the whole weight thrown back. */
	static float pull(Motion m) {
		float c = round(m, HAUL);
		return c < 0.3F ? 1.0F - Motion.smooth(c / 0.3F) : Motion.smooth((c - 0.3F) / 0.6F);
	}

	/** Hand over hand on a rope that comes from ahead. */
	private static void haul(Stance s, Motion m, float t, float still) {
		// Reaches ahead (both arms), then throws its weight back.
		float pull = pull(m);
		s.hand(-1, 0.03F, Mth.lerp(pull, 1.12F, 0.98F), Mth.lerp(pull, 0.42F, 0.19F)).hangs(-1, 0.0F).belongs(-1, 0.0F, 0.0F).elbow(-1, 0.85F, -0.4F, -0.4F).wrist(-1, -0.45F, 0.0F, 0.8F, 0.0F, 0.0F, 1.0F);
		s.hand(1, 0.03F, Mth.lerp(pull, 1.14F, 1.02F), Mth.lerp(pull, 0.58F, 0.37F)).hangs(1, 0.0F).belongs(1, 0.0F, 0.0F).elbow(1, 0.85F, -0.4F, -0.4F).wrist(1, -0.45F, 0.0F, 0.8F, 0.0F, 0.0F, 1.0F);
		float lean = Mth.lerp(pull, 10.0F, -13.0F);
		s.add(Stance.BACK_PITCH, lean);
		s.add(Stance.HEAD_PITCH, -lean * 0.6F);
		s.v[Stance.BROW] = -0.8F;
		s.v[Stance.SMILE] = -0.5F;

		if (still > 0.0F) {
			s.v[Stance.HIP_Y] = Mth.lerp(still, s.v[Stance.HIP_Y], Mth.lerp(pull, -0.06F, -0.14F));
			s.v[Stance.HIP_Z] = Mth.lerp(still, s.v[Stance.HIP_Z], Mth.lerp(pull, 0.03F, -0.17F));
			s.v[Stance.HIP_PITCH] = Mth.lerp(still, s.v[Stance.HIP_PITCH], Mth.lerp(pull, 5.0F, -12.0F));
			s.foot(-1, 0.13F, Build.ANKLE, -0.2F, 0.0F, 30.0F, 12.0F);
			s.foot(1, 0.11F, Build.ANKLE, 0.24F, -6.0F * pull, 3.0F, 4.0F);
		}
	}

	private static void play(Stance s, Motion m, float t, float still) {
		float sway = Mth.sin(t * 2.2F);

		if (m.right != null && m.right.is("flute")) {
			// Held to the right, the mouth at its end.
			s.hand(-1, 0.33F, 1.45F, 0.27F).belongs(-1, 0.0F, 1.0F).hangs(-1, 0.0F).elbow(-1, 0.8F, -0.8F, 0.1F).wrist(-1, 1.0F, -0.08F, 0.0F, 0.0F, 0.9F, 0.4F).open(-1, 0.0F);
			s.v[Stance.BOTH] = 1.0F;
			s.elbow(1, 0.5F, -0.9F, 0.2F).wrist(1, -0.7F, 0.4F, 0.2F, 0.2F, 0.7F, -0.5F).open(1, 0.3F);
			s.add(Stance.HEAD_ROLL, 4.0F + sway * 3.0F);
			s.v[Stance.LIDS] = Moves.plateau(m, 0.25F, 67) > 0.0F ? 1.0F : 0.0F;
		} else if (m.right != null && m.right.is("lute")) {
			float strum = Mth.sin(t * 8.8F);
			float slide = Moves.plateau(m, 0.8F, 68) * 0.06F;
			s.hand(-1, 0.09F + 0.015F * strum, 0.97F - 0.05F * strum, 0.285F).hangs(-1, 0.0F).belongs(-1, 0.0F, 0.0F);
			s.hand(1, 0.27F + slide, 1.13F + slide * 0.45F, 0.285F).hangs(1, 0.0F).belongs(1, 0.0F, 0.0F);
			s.add(Stance.HEAD_PITCH, 8.0F + 3.0F * Mth.sin(t * 4.4F));
			s.add(Stance.HEAD_ROLL, 7.0F);
			s.v[Stance.SMILE] += 0.4F;
		} else {
			// A drum on the knee, or whatever is at hand.
			for (int side = -1; side <= 1; side += 2) {
				float tap = Math.max(0.0F, Mth.sin(t * 8.8F + (side < 0 ? 0.0F : Mth.PI)));
				reach(s, side, 0.13F, 0.96F + tap * 0.09F, 0.3F).wrist(side, -0.2F, -0.2F + 0.4F * tap, 1.0F, -0.9F, 0.3F, 0.0F).open(side, 1.0F);
			}
		}

		s.add(Stance.BACK_ROLL, sway * 2.5F);
		s.add(Stance.HIP_X, sway * 0.014F * still);

		if (still > 0.5F || m.pose == Actor.Pose.SIT && m.b.height() > 1.3F) {
			s.v[Stance.FOOT_R + Stance.PITCH] -= 13.0F * Math.max(0.0F, Mth.sin(t * 4.4F));
		}
	}

	/** A string is struck, listened after, and drawn a little tighter at the peg; the lute lies as it does to be played. */
	private static void tune(Stance s, Motion m) {
		float c = round(m, 3.4F);
		float strike = Motion.bell(0.04F, 0.1F, 0.12F, 0.2F, c);
		float turn = Motion.bell(0.3F, 0.42F, 0.72F, 0.86F, c);
		float to = turn * Mth.sin(m.t * 5.0F);
		s.hand(-1, 0.09F, 0.99F - 0.06F * strike, 0.285F).hangs(-1, 0.0F).belongs(-1, 0.0F, 0.0F).elbow(-1, 0.8F, -0.5F, -0.4F).open(-1, 0.3F);
		s.hand(1, 0.42F, 1.19F + 0.008F * to, 0.25F).hangs(1, 0.0F).belongs(1, 0.0F, 0.0F).elbow(1, 0.6F, -0.8F, -0.1F).wrist(1, -0.5F, 0.55F + 0.2F * to, 0.5F, -0.3F, 0.4F, -0.8F).open(1, 0.1F);
		s.add(Stance.HEAD_PITCH, 9.0F);
		s.add(Stance.HEAD_ROLL, 9.0F - 4.0F * turn);
		s.add(Stance.HEAD_YAW, -14.0F * turn);
		s.v[Stance.LOOK] = 0.3F;
		s.v[Stance.LIDS] = c > 0.14F && c < 0.32F ? 1.0F : 0.0F;
	}

	/** Steps from foot to foot with turns of the hips; two ways of it, by the seed. */
	private static void dance(Stance s, Motion m, float t, float still, float life) {
		float a = t * 5.2F;
		float beat = Mth.sin(a);
		float hop = Math.abs(beat);
		boolean wild = m.hash(70) < 0.5F;
		float clap = Motion.step(0.2F, 0.4F, m.wander(t * 0.25F, 71));

		if (still > 0.0F) {
			s.add(Stance.HIP_X, beat * 0.055F * still);
			s.add(Stance.HIP_Y, (-0.04F + 0.035F * hop) * still);
			s.add(Stance.HIP_YAW, Mth.sin(a * 0.5F) * 14.0F * still);
			s.add(Stance.HIP_ROLL, beat * 6.0F * still);

			for (int side = -1; side <= 1; side += 2) {
				float up = Math.max(0.0F, side * beat) * still;
				int f = Stance.foot(side);
				// (The foot the weight is not on lifts, taps ahead.)
				float free = Math.max(0.0F, -side * -beat);
				free = side * beat < 0.0F ? -side * beat : 0.0F;
				s.v[f + 1] += free * (wild ? 0.11F : 0.05F) * still;
				s.v[f + 2] += free * (wild ? 0.13F : 0.06F) * still;
				s.v[f + Stance.PITCH] += free * 16.0F * still - up * 0.0F;
				s.v[f] += side * 0.03F * still;
			}
		}

		s.add(Stance.BACK_ROLL, beat * -7.0F * life);
		s.add(Stance.BACK_YAW, Mth.sin(a * 0.5F) * -20.0F);
		s.add(Stance.HEAD_ROLL, beat * 6.0F);
		s.face(0.5F, 1.0F, 0.0F, 0.0F);

		for (int side = -1; side <= 1; side += 2) {
			if (side < 0 && m.right != null) {
				continue;
			}

			float ph = Mth.sin(a + side * 0.6F);

			if (wild) {
				s.hand(side, 0.4F + 0.06F * ph, 1.55F + 0.14F * ph * side, 0.18F + 0.08F * Mth.cos(a)).elbow(side, 0.9F, -0.6F, 0.0F);
			} else {
				s.hand(side, 0.36F + 0.05F * ph, 1.12F + 0.07F * ph * side, 0.26F + 0.1F * ph).elbow(side, 0.8F, -0.5F, -0.5F);
			}

			s.hangs(side, 0.0F).belongs(side, 0.0F, 0.0F).loose(side).open(side, wild ? 1.0F : 0.3F);

			if (clap > 0.0F && m.right == null) {
				float shut = 0.5F - 0.5F * Mth.cos(a * 2.0F);
				int h = Stance.hand(side);
				s.v[h] += (side * (0.03F + 0.17F * shut) - s.v[h]) * clap;
				s.v[h + 1] += (1.42F - s.v[h + 1]) * clap;
				s.v[h + 2] += (0.34F - s.v[h + 2]) * clap;

				if (clap > 0.5F) {
					s.wrist(side, 0.05F, 0.75F, 0.65F, -0.2F, 0.6F, -0.6F).open(side, 1.0F);
				}
			}
		}
	}
}
