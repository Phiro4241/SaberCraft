package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.voyage.Actor;

/**
 * Phase 34: how a body stands, goes, sits, lies, swims and rides, what its arms do meanwhile, and
 * the small life in it (breath, weight, blinks, glances). What it does with its hands on top of that
 * is in {@link Acts} and {@link Fighting}.
 */
public final class Moves {
	private Moves() {
	}

	/** Fills in the stance {@code m} wants now. */
	static void pose(Stance s, Motion m) {
		java.util.Arrays.fill(s.v, 0.0F);
		s.v[Stance.LOOK] = 1.0F;
		s.v[Stance.SMILE] = m.b.mood;

		for (int side = -1; side <= 1; side += 2) {
			s.hand(side, 0.325F, 0.735F, 0.045F).hangs(side, 0.85F).elbow(side, 0.35F, 0.0F, -1.0F);
		}

		switch (posture(m)) {
			case SIT -> sit(s, m);
			case GROUND -> ground(s, m);
			case LIE -> lie(s, m);
			case KNEEL -> kneel(s, m);
			case CROUCH -> crouch(s, m);
			case DOWN -> down(s, m);
			case LEAN -> lean(s, m);
			case SWIM -> swim(s, m);
			case RIDE -> ride(s, m);
			default -> stand(s, m);
		}

		if (m.rising > 0.0F && m.pose == Actor.Pose.STAND) {
			rise(s, m);
		}

		Actor.Pose p = m.pose;

		if (p == Actor.Pose.DOWN || p == Actor.Pose.SWIM || p == Actor.Pose.LIE && !m.act.equals("read") && !m.act.startsWith("talk") && !m.act.equals("cry") && !m.act.equals("point")) {
			stoop(s, m, p == Actor.Pose.SWIM ? 0.3F : 0.0F);
			return;
		}

		if (p != Actor.Pose.RIDE || !m.act.isEmpty()) {
			Carry.hold(s, m);
		}

		if (!(m.show && Shows.act(s, m)) && !Fighting.act(s, m)) {
			Acts.act(s, m);
		}

		if (m.a.memory[LED] > 0.0F) {
			led(s, m);
		}

		if (m.addressed && !m.show && s.v[Stance.LOOK] < 0.9F) {
			// (Spoken to at work: the hands go on, the face comes up.)
			s.v[Stance.LOOK] = 0.9F;
			s.v[Stance.HEAD_PITCH] *= 0.25F;
			s.v[Stance.HEAD_YAW] *= 0.25F;
			s.v[Stance.GAZE_Y] *= 0.25F;
		}

		stoop(s, m, 1.0F);
	}

	/**
	 * Of {@link ActorView#memory}, for a body whose hands are led by what they hold (worked out elsewhere, see
	 * {@code ShipFolk}): whether it is, how far its hips are down, how far it leans ahead and to the side
	 * (degrees); then for each hand (right, left) how much it is led and where it is (x to the left, y from
	 * the floor, z ahead; the plain body's blocks).
	 */
	public static final int LED = 0;
	public static final int LED_LOW = 1;
	public static final int LED_LEAN = 2;
	public static final int LED_ROLL = 3;
	public static final int LED_HAND = 4;

	private static void led(Stance s, Motion m) {
		float[] to = m.a.memory;
		s.add(Stance.HIP_Y, -to[LED_LOW]);
		s.add(Stance.HIP_PITCH, to[LED_LEAN]);
		s.add(Stance.HIP_ROLL, to[LED_ROLL]);
		s.v[Stance.SHRUG_R] = 0.0F;
		s.v[Stance.SHRUG_L] = 0.0F;
		s.v[Stance.BOTH] = 0.0F;

		for (int side = -1; side <= 1; side += 2) {
			int o = LED_HAND + (side < 0 ? 0 : 4);
			float k = to[o];

			if (k <= 0.0F) {
				continue;
			}

			Stance hand = TO.get();
			hand.set(s);
			hand.hand(side, side * to[o + 1], to[o + 2], to[o + 3]).belongs(side, 1.0F, 0.0F).hangs(side, 0.0F).elbow(side, 0.9F, -0.8F, -0.2F).loose(side).open(side, 0.0F);
			s.toward(hand, k);
		}
	}

	/** An act may need another posture than the actor was given: praying kneels, sitting on the floor sits. */
	static Actor.Pose posture(Motion m) {
		if (m.pose != Actor.Pose.STAND || m.walk > 0.25F) {
			return m.pose;
		}

		if (m.show && Shows.crouches(m.act)) {
			return Actor.Pose.CROUCH;
		}

		return switch (m.act) {
			case "sit_floor" -> Actor.Pose.GROUND;
			case "pray", "scrub", "kneelhurt", "wardoff" -> Actor.Pose.KNEEL;
			case "cower" -> Actor.Pose.CROUCH;
			default -> Actor.Pose.STAND;
		};
	}

	/** An old or tired back, on top of everything. */
	private static void stoop(Stance s, Motion m, float k) {
		float bend = m.b.stoop * k;
		s.add(Stance.BACK_PITCH, bend);
		s.add(Stance.HEAD_PITCH, -bend * 0.85F);
	}

	// --- On the feet ---------------------------------------------------------------------------------------

	private static void stand(Stance s, Motion m) {
		float w = m.walk;
		float life = m.b.life;
		// The weight goes from one leg to the other now and then, and rests there.
		float over = plateau(m, 0.11F * life, 1) * (1.0F - w);
		float feet = 0.115F + 0.012F * m.hash(8);
		s.hips(over * 0.036F, -0.006F - Math.abs(over) * 0.01F, 0.0F, 0.0F, over * -3.0F, over * 3.6F);
		s.back(1.0F, over * 2.0F, over * -4.6F);
		s.head(-1.0F, 0.0F, over * 1.4F);
		float turnOut = 7.0F + 7.0F * m.hash(9);

		for (int side = -1; side <= 1; side += 2) {
			// The leg without weight stands a little ahead, its knee loose.
			float free = Math.max(0.0F, over * -side);
			s.foot(side, feet + free * 0.012F, Build.ANKLE, 0.012F * side * (m.hash(10) - 0.5F) * 4.0F + free * 0.05F, 0.0F, turnOut + free * 5.0F, 4.0F + free * 6.0F);
			s.v[Stance.hand(side) + Stance.X] += side * m.b.swagger * 0.05F;
		}

		if (w < 1.0F) {
			m.plant(s);
		}

		if (w > 0.0F) {
			Gait.go(s, m, w);
		} else if (m.act.isEmpty() || m.act.equals("idle") || m.act.equals("listen") || m.act.equals("lookout") || m.show && Shows.has(m.act)) {
			rest(s, m);
		}
	}

	/** Goes to a new value now and then, stays there for a while: -1 .. 1. */
	static float plateau(Motion m, float pace, int k) {
		float x = m.t * pace + m.own * 17.0F + k * 3.7F;
		int i = Mth.floor(x);
		float f = x - i;
		float a = Motion.hash(m.seed + k * 977, i) * 2.0F - 1.0F;
		float b = Motion.hash(m.seed + k * 977, i + 1) * 2.0F - 1.0F;
		a = Math.signum(a) * Mth.sqrt(Math.abs(a));
		b = Math.signum(b) * Mth.sqrt(Math.abs(b));
		return Mth.lerp(Motion.step(0.82F, 1.0F, f), a, b);
	}

	/** What the arms do while nothing happens: 0 hang, 1 behind the back, 2 clasped before the belly, 3 thumbs in the belt, 4 one hand on the hip. */
	static void rest(Stance s, Motion m) {
		if (m.right != null || m.left != null) {
			m.restStyle(0);
			fidget(s, m);
			return;
		}

		float x = m.t / 13.0F + m.own * 9.0F;
		int i = Mth.floor(x);
		float pick = Motion.hash(m.seed + 41, i);
		int style = m.b.rest >= 0 ? pick < 0.7F ? m.b.rest : 0 : pick < 0.52F ? 0 : pick < 0.65F ? 2 : pick < 0.78F ? 3 : pick < 0.9F ? 4 : 1;
		// (Whoever uses a hand lets the other one go as well.)
		style = m.restStyle(m.show && Shows.hands(m.act) ? 0 : style);

		switch (style) {
			case 1 -> behind(s);
			case 2 -> clasped(s);
			case 3 -> {
				for (int side = -1; side <= 1; side += 2) {
					s.hand(side, 0.17F, 0.83F, 0.135F).hangs(side, 0.0F).elbow(side, 1.0F, -0.1F, -0.5F).wrist(side, -0.35F, -0.9F, 0.1F, -0.4F, 0.2F, 0.9F);
				}
			}
			case 4 -> {
				int side = m.hash(12) < 0.5F ? -1 : 1;
				hip(s, side);
			}
			case 5 -> Acts.crossed(s, m);
			default -> fidget(s, m);
		}
	}

	static void behind(Stance s) {
		s.hand(-1, 0.03F, 0.84F, -0.16F).hangs(-1, 0.0F).elbow(-1, 0.8F, 0.0F, -0.7F).wrist(-1, -0.8F, -0.55F, -0.1F, -0.4F, 0.6F, -0.6F);
		s.hand(1, 0.01F, 0.81F, -0.2F).hangs(1, 0.0F).elbow(1, 0.8F, 0.0F, -0.7F).wrist(1, -0.8F, -0.55F, -0.1F, -0.4F, 0.6F, -0.6F).open(1, 0.6F);
		s.add(Stance.BACK_PITCH, -3.0F);
	}

	static void clasped(Stance s) {
		s.hand(-1, 0.04F, 0.8F, 0.17F).hangs(-1, 0.0F).elbow(-1, 0.9F, -0.1F, -0.5F).wrist(-1, -0.75F, -0.6F, 0.3F, 0.2F, 0.4F, 0.9F);
		s.hand(1, 0.0F, 0.815F, 0.215F).hangs(1, 0.0F).elbow(1, 0.9F, -0.1F, -0.5F).wrist(1, -0.75F, -0.6F, 0.2F, 0.2F, 0.4F, 0.9F);
	}

	static void hip(Stance s, int side) {
		s.hand(side, 0.225F, 0.85F, 0.03F).hangs(side, 0.0F).elbow(side, 1.0F, 0.05F, -0.45F).wrist(side, -0.5F, -0.75F, 0.35F, 0.1F, 0.3F, -0.9F).open(side, 0.4F);
	}

	/** Small things hands do by themselves: scratch the neck, look at the nails, stretch the shoulders. */
	private static void fidget(Stance s, Motion m) {
		if (m.right != null || m.show || m.addressed) {
			return;
		}

		float x = m.t / 7.3F * m.b.life + m.own * 5.0F;
		int i = Mth.floor(x);
		float f = x - i;
		float pick = Motion.hash(m.seed + 7, i);
		int side = Motion.hash(m.seed + 8, i) < 0.6F ? -1 : 1;
		float k = Motion.bell(0.2F, 0.32F, 0.55F, 0.7F, f);

		if (k <= 0.0F || pick > 0.42F) {
			return;
		}

		Stance to = TO.get();
		to.set(s);

		if (pick < 0.12F) {
			// Rubs the neck.
			float rub = Mth.sin(m.t * 13.0F) * 0.018F;
			to.hand(side, 0.1F, 1.42F + rub, -0.13F).belongs(side, 0.0F, 0.0F).hangs(side, 0.0F).elbow(side, 0.75F, 0.25F, 0.5F).wrist(side, -0.75F, 0.25F, -0.55F, -0.3F, 0.7F, 0.6F).open(side, 0.8F);
			to.add(Stance.HEAD_PITCH, 9.0F);
			to.add(Stance.HEAD_ROLL, side * -7.0F);
		} else if (pick < 0.24F) {
			// Wipes the brow or the nose.
			to.hand(side, 0.05F, 1.6F + Mth.sin(m.t * 6.0F) * 0.01F, 0.235F).belongs(side, 0.0F, 1.0F).hangs(side, 0.0F).elbow(side, 0.8F, -0.6F, 0.4F).wrist(side, -0.95F, 0.25F, 0.05F, 0.2F,
					0.8F, 0.5F).open(side, 0.5F);
			to.v[Stance.LIDS] = 0.7F;
		} else if (pick < 0.33F) {
			// Tugs at the sleeve.
			to.hand(side, 0.1F, 1.0F, 0.24F).hangs(side, 0.0F).elbow(side, 0.8F, -0.7F, -0.2F).wrist(side, -0.4F, 0.1F, 0.9F, -0.1F, 1.0F, 0.0F);
			to.hand(-side, 0.02F, 1.0F + Mth.sin(m.t * 9.0F) * 0.012F, 0.28F).hangs(-side, 0.0F).elbow(-side, 0.9F, -0.5F, -0.2F).wrist(-side, -0.9F, 0.0F, 0.1F, 0.0F, 0.4F, 0.9F);
			to.v[Stance.HEAD_PITCH] = 20.0F;
			to.v[Stance.LOOK] = 0.2F;
		} else {
			// Rolls the shoulders.
			to.v[Stance.SHRUG_R] = 0.045F;
			to.v[Stance.SHRUG_L] = 0.045F;
			to.v[Stance.BACK_PITCH] = -6.0F;
			to.v[Stance.HEAD_ROLL] = Mth.sin(m.t * 3.0F) * 9.0F;
		}

		s.toward(to, k);
	}

	/** A spare stance to blend towards. */
	static final ThreadLocal<Stance> TO = ThreadLocal.withInitial(Stance::new);

	private static void crouch(Stance s, Motion m) {
		float w = m.walk;
		float breath = Mth.sin(m.t * 1.7F + m.own * 6.0F) * 0.006F;
		s.hips(0.0F, -0.27F + breath, -0.07F, 16.0F, 6.0F, 0.0F);
		s.back(24.0F, -4.0F, 0.0F);
		s.head(-34.0F, 0.0F, 0.0F);
		s.foot(-1, 0.14F, 0.095F, -0.14F, 16.0F, 12.0F, 14.0F);
		s.foot(1, 0.135F, Build.ANKLE, 0.13F, 0.0F, 8.0F, 10.0F);
		s.hand(-1, 0.2F, 0.86F, 0.3F).hangs(-1, 0.0F).elbow(-1, 0.8F, -0.5F, -0.5F);
		s.hand(1, 0.2F, 0.84F, 0.32F).hangs(1, 0.0F).elbow(1, 0.8F, -0.5F, -0.5F);

		if (w > 0.0F) {
			Gait.go(s, m, w);
		}
	}

	/** Whether somebody who leans there does so on a rail before them (up to their waist), and not with the back against a wall. */
	public static boolean rail(String act) {
		return act.equals("lookout") || act.equals("think") || act.equals("smoke");
	}

	private static void lean(Stance s, Motion m) {
		if (rail(m.act)) {
			// The forearms on a rail before it.
			float over = plateau(m, 0.09F, 2);
			s.hips(over * 0.04F, -0.03F, -0.17F, 22.0F, 0.0F, over * 3.0F);
			s.back(22.0F, 0.0F, over * -3.0F);
			s.head(-36.0F, 0.0F, 0.0F);

			for (int side = -1; side <= 1; side += 2) {
				s.hand(side, 0.06F + side * 0.03F, 1.06F + (side < 0 ? 0.03F : 0.0F), 0.42F).hangs(side, 0.0F).belongs(side, 1.0F, 0.0F).elbow(side, 0.9F, -0.35F, -0.2F).wrist(side, -0.7F, -0.35F, 0.5F, 0.3F, 0.7F,
						0.5F);
				s.foot(side, 0.12F, side > 0 ? 0.13F : Build.ANKLE, side > 0 ? -0.27F : -0.12F, side > 0 ? 38.0F : 0.0F, 8.0F, 5.0F);
			}

			return;
		}

		// The back against a wall, one sole up on it.
		int up = m.hash(13) < 0.5F ? -1 : 1;
		s.hips(up * -0.02F, -0.045F, -0.09F, -7.0F, up * 4.0F, 0.0F);
		s.back(-3.0F, 0.0F, 0.0F);
		s.head(8.0F, 0.0F, 0.0F);
		s.foot(-up, 0.12F, Build.ANKLE, 0.13F, 0.0F, 8.0F, 4.0F);
		s.foot(up, 0.1F, 0.3F, -0.13F, 52.0F, 5.0F, 9.0F);

		if (m.act.isEmpty() && m.right == null && m.left == null) {
			if (m.hash(14) < 0.6F) {
				Acts.crossed(s, m);
			} else {
				s.hand(-1, 0.17F, 0.83F, 0.12F).hangs(-1, 0.0F).elbow(-1, 1.0F, -0.1F, -0.5F).wrist(-1, -0.35F, -0.9F, 0.1F, -0.4F, 0.2F, 0.9F);
				s.hand(1, 0.17F, 0.83F, 0.12F).hangs(1, 0.0F).elbow(1, 1.0F, -0.1F, -0.5F).wrist(1, -0.35F, -0.9F, 0.1F, -0.4F, 0.2F, 0.9F);
			}
		}
	}

	/** After lying on the floor: first up on hand and knee, then to the feet. */
	private static void rise(Stance s, Motion m) {
		float k = Mth.clamp(m.rising / 1.1F, 0.0F, 1.0F);
		float low = Motion.step(0.0F, 0.75F, k);
		Stance to = TO.get();
		to.set(s);
		kneelOn(to, 0.0F);
		to.back(34.0F, 0.0F, 0.0F);
		to.hand(-1, 0.3F, 0.1F, 0.32F).hangs(-1, 0.0F).belongs(-1, 1.0F, 0.0F).elbow(-1, 0.7F, 0.0F, -0.7F).wrist(-1, 0.1F, -0.1F, 1.0F, -1.0F, 0.0F, 0.0F).open(-1, 1.0F);
		to.hand(1, 0.17F, 0.95F, 0.3F).hangs(1, 0.0F).elbow(1, 0.8F, -0.3F, -0.5F);
		s.toward(to, low);
	}

	// --- Off the feet ---------------------------------------------------------------------------------------

	/** The seat of every chair of the chapter (blocks). */
	public static final float SEAT = 0.5F;

	private static void sit(Stance s, Motion m) {
		Build b = m.b;
		float scale = m.a == null ? 1.0F : m.a.def.scale();
		float legK = b.leg / Build.HIP;
		float seat = SEAT / scale;
		float hip = seat + b.thighW * 0.94F;
		float over = plateau(m, 0.07F * b.life, 3);
		s.hips(over * 0.02F, (hip - b.leg) / legK, -0.09F, -4.0F, over * 4.0F, over * 1.5F);
		s.back(5.0F, over * -2.0F, over * -4.0F);
		s.head(-1.0F, 0.0F, over * 2.0F);
		float ankle = Build.ANKLE * b.footL / 0.24F;
		float half = (b.leg - ankle) * 0.5F;
		// The shins of a grown one reach the floor; a child's feet dangle, and everybody's over an edge.
		float need = (hip - ankle) / half - 1.0F;
		float drop = Mth.clamp(need, 0.0F, 0.62F);
		boolean edge = m.edge();
		boolean dangles = need > 0.78F || edge;
		float knee = half / legK * 0.985F;

		for (int side = -1; side <= 1; side += 2) {
			float ahead = side * plateau(m, 0.05F * b.life, 4) * 0.07F;

			if (dangles) {
				float swing = Mth.sin(m.t * 3.1F * b.life * 0.7F + side * 1.5F) * (edge ? 0.045F : 0.07F) * Motion.smooth(m.wander(m.t * 0.2F, 5) * 2.0F + 0.8F);
				float y = Build.ANKLE + (hip - ankle - half * 1.05F) / legK;
				s.foot(side, 0.11F, y + Math.abs(swing) * 0.2F, knee - 0.06F + swing, -8.0F - swing * 60.0F, 4.0F, 4.0F);
			} else {
				s.foot(side, 0.135F, Build.ANKLE, knee - 0.075F + ahead, 0.0F, 7.0F, 7.0F);
				s.v[Stance.foot(side) + Stance.LONG] = drop;
			}

			s.hand(side, 0.13F, 0.885F, 0.235F + ahead * 0.3F).hangs(side, 0.0F).elbow(side, 0.75F, -0.4F, -0.6F).wrist(side, -0.25F, -0.25F, 1.0F, -0.9F, 0.35F, -0.1F).open(side, 0.75F);
		}

		int style = (int) (m.hash(15) * 4.0F);

		if (m.act.isEmpty() && m.right == null && (!dangles || edge)) {
			if (style == 1) {
				// The hands together between the knees, leaning forward.
				s.back(20.0F, 0.0F, over * -2.0F);
				s.v[Stance.HEAD_PITCH] = -17.0F;
				s.hand(-1, 0.035F, 0.95F, 0.36F).wrist(-1, -0.55F, -0.4F, 0.75F, 0.1F, 0.8F, 0.4F).open(-1, 0.0F);
				s.hand(1, 0.0F, 0.95F, 0.4F).wrist(1, -0.55F, -0.4F, 0.75F, 0.1F, 0.8F, 0.4F).open(1, 0.0F);
			} else if (style == 2 && m.b.stoop < 8.0F) {
				Acts.crossed(s, m);
			}
		}
	}

	/** On the floor, the legs drawn up or crossed. */
	private static void ground(Stance s, Motion m) {
		Build b = m.b;
		float legK = b.leg / Build.HIP;
		float hip = b.thighW * 1.02F + 0.01F;
		float over = plateau(m, 0.06F, 3);

		if (m.act.equals("spent")) {
			spent(s, m, (hip - b.leg) / legK);
			return;
		}

		s.hips(0.0F, (hip - b.leg) / legK, -0.06F, -9.0F, 0.0F, over * 1.5F);
		s.back(18.0F, 0.0F, over * -3.0F);
		s.head(-9.0F, 0.0F, 0.0F);

		if (m.right != null && m.right.is("lute") || m.hash(16) < 0.5F || m.act.equals("sit_floor") && m.hash(16) < 0.62F) {
			// Cross-legged.
			s.foot(-1, -0.045F, 0.08F, 0.23F, 55.0F, 55.0F, 68.0F);
			s.foot(1, -0.045F, 0.085F, 0.3F, 55.0F, 55.0F, 68.0F);

			for (int side = -1; side <= 1; side += 2) {
				s.hand(side, 0.24F, 0.9F, 0.26F).hangs(side, 0.0F).elbow(side, 0.9F, -0.3F, -0.4F).wrist(side, -0.1F, -0.35F, 1.0F, -0.9F, 0.3F, 0.0F).open(side, 0.6F);
			}
		} else {
			// The knees up, the arms round them.
			s.foot(-1, 0.09F, Build.ANKLE, 0.33F, 0.0F, 4.0F, 3.0F);
			s.foot(1, 0.09F, Build.ANKLE, 0.38F, 0.0F, 4.0F, 3.0F);
			s.hand(-1, 0.02F, 1.0F, 0.43F).hangs(-1, 0.0F).elbow(-1, 1.0F, -0.2F, -0.1F).wrist(-1, -0.9F, 0.0F, 0.35F, 0.0F, 1.0F, 0.0F);
			s.hand(1, 0.0F, 0.97F, 0.455F).hangs(1, 0.0F).elbow(1, 1.0F, -0.2F, -0.1F).wrist(1, -0.9F, 0.0F, 0.35F, 0.0F, 1.0F, 0.0F);
		}
	}

	/** Sat down where the legs gave way, the back against something: one leg out before him, the other knee up with an arm over it, a hand on the ground beside him. */
	private static void spent(Stance s, Motion m, float down) {
		float breath = Mth.sin(m.t * 2.1F + m.own * 5.0F);
		s.hips(0.0F, down, -0.04F, -17.0F, 0.0F, 0.0F);
		s.back(8.0F + breath * 1.4F, 0.0F, 0.0F);
		s.head(6.0F, 0.0F, 0.0F);
		s.foot(-1, 0.12F, Build.ANKLE + 0.04F, 0.70F, -58.0F, 16.0F, 6.0F);
		s.foot(1, 0.10F, Build.ANKLE, 0.36F, 0.0F, 9.0F, 7.0F);
		s.hand(-1, 0.33F, 0.755F, -0.02F).hangs(-1, 0.0F).elbow(-1, 0.7F, -0.1F, -0.8F).wrist(-1, 0.25F, -0.35F, 0.9F, 0.0F, 1.0F, 0.3F).open(-1, 0.9F);
		s.hand(1, 0.12F, 1.05F, 0.40F).hangs(1, 0.0F).elbow(1, 0.9F, -0.2F, -0.3F).wrist(1, -0.35F, -0.45F, 0.85F, 0.0F, 0.9F, 0.4F).open(1, 0.1F);
	}

	/** On the back; the actor's place is the middle of the bed, its head lies behind (where its back looks). */
	private static void lie(Stance s, Motion m) {
		Build b = m.b;
		float legK = b.leg / Build.HIP;
		float y = b.hipD * 1.0F + 0.015F;
		float breath = Mth.sin(m.t * 1.25F + m.own * 5.0F);
		s.hips(0.0F, (y - b.leg) / legK, 0.02F, -90.0F, 0.0F, 0.0F);
		// (Whoever is spoken to in bed lifts the head; and one or the other tries to sit up, and does not get far.)
		boolean tries = m.show && m.act.endsWith("upright");
		float sat = tries ? Motion.step(0.1F, 1.0F, m.age) * (1.0F - 0.75F * Motion.step(1.7F, 2.5F, m.age)) : 0.0F;
		float awake = Math.max(sat, m.addressed || m.show ? 0.35F : 0.0F);
		s.back(1.0F + breath * 0.6F + sat * 34.0F, 0.0F, 0.0F);
		float aside = m.hash(17) < 0.5F ? -1.0F : 1.0F;
		s.head(3.0F + awake * 26.0F, aside * 14.0F * (0.4F + m.hash(18)) * (1.0F - awake), 0.0F);
		s.v[Stance.LOOK] = awake > 0.0F ? 0.7F : 0.0F;
		s.v[Stance.LIDS] = awake == 0.0F && (m.act.equals("sleep") || m.act.isEmpty() && m.hash(19) < 0.7F) ? 1.0F : 0.0F;
		float up = m.hash(20) < 0.35F ? 1.0F : 0.0F;
		s.foot(-1, 0.105F, Build.ANKLE + 0.045F, 0.66F, -76.0F, 14.0F, 5.0F);
		s.foot(1, 0.11F, Build.ANKLE + 0.045F * (1.0F - up), Mth.lerp(up, 0.65F, 0.42F), Mth.lerp(up, -76.0F, 0.0F), 14.0F, 5.0F);
		s.hand(-1, 0.33F, 0.76F, 0.0F).hangs(-1, 0.0F).elbow(-1, 0.8F, 0.0F, -0.5F).wrist(-1, 0.05F, -1.0F, 0.0F, 0.1F, 0.0F, 1.0F).open(-1, 0.4F);
		s.hand(1, 0.03F, 0.98F, 0.165F + breath * 0.004F).hangs(1, 0.0F).elbow(1, 0.9F, -0.3F, -0.35F).wrist(1, -0.95F, -0.25F, 0.0F, 0.2F, -0.1F, 0.95F).open(1, 0.7F);
	}

	/** One knee on the floor: the right one; {@code deep} 1: both knees, sitting on the heels. */
	static void kneelOn(Stance s, float deep) {
		s.hips(0.0F, Mth.lerp(deep, -0.29F, -0.36F), Mth.lerp(deep, -0.03F, -0.1F), 4.0F, Mth.lerp(deep, 8.0F, 0.0F), 0.0F);
		s.foot(-1, 0.12F, 0.1F, Mth.lerp(deep, -0.33F, -0.3F), 62.0F, 3.0F, 5.0F);
		s.foot(1, 0.12F, Mth.lerp(deep, Build.ANKLE, 0.1F), Mth.lerp(deep, 0.29F, -0.3F), Mth.lerp(deep, 0.0F, 62.0F), 5.0F, 8.0F);
	}

	private static void kneel(Stance s, Motion m) {
		boolean both = m.act.equals("pray") || m.act.equals("scrub") || m.act.equals("kneelhurt") || m.act.equals("handsup") || m.act.isEmpty() && m.hash(22) < 0.3F;
		kneelOn(s, both ? 1.0F : 0.0F);
		float over = plateau(m, 0.07F, 3);
		s.back(8.0F, over * 3.0F, over * -2.0F);
		s.head(-6.0F, 0.0F, 0.0F);

		if (!both) {
			s.hand(1, 0.13F, 1.03F, 0.33F).hangs(1, 0.0F).elbow(1, 0.9F, -0.3F, -0.4F).wrist(1, -0.45F, -0.35F, 0.85F, -0.7F, 0.5F, -0.2F).open(1, 0.7F);
			s.hand(-1, 0.27F, 0.8F, 0.1F).hangs(-1, 0.4F);
		} else {
			for (int side = -1; side <= 1; side += 2) {
				s.hand(side, 0.13F, 0.88F, 0.19F).hangs(side, 0.0F).elbow(side, 0.8F, -0.3F, -0.6F).wrist(side, -0.3F, -0.35F, 0.9F, -0.9F, 0.3F, -0.1F).open(side, 0.7F);
			}
		}
	}

	/** Falls and lies: the knees give, the body drops away from what struck it, bounces once, lies still. */
	private static void down(Stance s, Motion m) {
		Build b = m.b;
		float legK = b.leg / Build.HIP;
		float t = m.poseAge;
		float way = m.fellForward ? 1.0F : -1.0F;
		float sag = Motion.step(0.0F, 0.34F, t);
		float fall = Mth.clamp((t - 0.1F) / 0.55F, 0.0F, 1.0F);
		fall *= fall;
		float bounce = t > 0.65F ? Math.abs(Mth.sin((t - 0.65F) * 11.0F)) * 0.05F * (float) Math.exp(-(t - 0.65F) * 6.0F) : 0.0F;
		float flat = (b.hipD + 0.012F - b.leg) / legK;
		float half = Mth.lerp(sag, 0.0F, -0.24F);
		float y = Mth.lerp(fall, half, flat + bounce);
		float z = way * Mth.lerp(fall, 0.02F * sag, 0.34F);
		s.hips(m.fallTurn * 0.003F * fall, y, z, way * (90.0F - bounce * 90.0F) * fall, m.fallTurn * fall, 0.0F);
		float limp = m.hash(23);
		s.back(way * -14.0F * (1.0F - fall) + way * -2.0F, (limp - 0.5F) * 16.0F * fall, (m.hash(24) - 0.5F) * 14.0F * fall);
		s.head(way * -28.0F * (1.0F - fall) + (way < 0.0F ? 4.0F : -4.0F), (m.hash(25) < 0.5F ? -1.0F : 1.0F) * (28.0F + 24.0F * limp) * fall, 0.0F);
		s.v[Stance.LOOK] = 0.0F;
		s.v[Stance.LIDS] = Motion.step(0.4F, 0.7F, t);
		s.v[Stance.MOUTH] = Motion.bell(0.0F, 0.1F, 0.6F, 0.9F, t);
		s.v[Stance.BROW] = -0.7F;

		for (int side = -1; side <= 1; side += 2) {
			boolean bent = side < 0 ? m.hash(26) < 0.5F : m.hash(27) < 0.4F;
			float reach = bent ? 0.36F : 0.6F;
			float fz = Mth.lerp(fall, 0.05F * side, z - way * reach);
			float fy = Mth.lerp(fall, Build.ANKLE, way > 0.0F ? 0.09F : bent ? Build.ANKLE : 0.12F) + (fall > 0.0F && fall < 1.0F ? 0.1F * Mth.sin(fall * Mth.PI) : 0.0F);
			float pitch = way > 0.0F ? 70.0F * fall : bent ? 0.0F : -66.0F * fall;
			s.foot(side, 0.12F + 0.08F * m.hash(28 + side) * fall, fy, fz, pitch, 10.0F + 22.0F * fall, 6.0F + 26.0F * fall * (bent ? 1.0F : 0.3F));
			// The arms fly up, then lie beside the head or the body.
			float fling = Motion.bell(0.0F, 0.2F, 0.4F, 0.7F, t);
			boolean high = m.hash(30 + side) < 0.45F;
			float hx = Mth.lerp(fling, high ? 0.42F : 0.44F, 0.5F);
			float hy = Mth.lerp(fling, high ? 1.62F : 0.92F, 1.45F);
			float hz = Mth.lerp(fling, way > 0.0F ? 0.0F : -0.03F, way > 0.0F ? 0.3F : 0.1F);
			s.hand(side, hx, hy, hz).hangs(side, 0.0F).elbow(side, 0.8F, high ? -0.5F : 0.3F, way > 0.0F ? -0.3F : -0.25F).open(side, 0.7F).loose(side);
		}
	}

	private static void swim(Stance s, Motion m) {
		// The breast stroke when it goes, treading water when it does not.
		float go = Mth.clamp(m.speed / 1.2F, 0.0F, 1.0F);
		float c = m.t * Mth.lerp(go, 0.55F, 0.72F) + m.own;
		c -= Mth.floor(c);
		float pull = Motion.bell(0.0F, 0.32F, 0.45F, 0.75F, c);
		float kick = Motion.bell(0.42F, 0.62F, 0.66F, 0.85F, c);
		float bob = Mth.sin(c * Mth.TWO_PI) * 0.03F;
		float flat = Mth.lerp(go, 12.0F, 68.0F);
		s.hips(0.0F, Mth.lerp(go, 0.0F, 0.32F) + bob, -0.1F * go, flat - pull * 10.0F * go, 0.0F, Mth.sin(m.t * 0.9F) * 3.0F);
		s.back(-6.0F * go - pull * 8.0F * go, 0.0F, 0.0F);
		s.head(-flat * 0.7F + kick * 14.0F * go, 0.0F, 0.0F);

		for (int side = -1; side <= 1; side += 2) {
			if (go > 0.0F || true) {
				// Ahead over the head, out and down, in under the chest.
				float round = c * Mth.TWO_PI;
				float ax = Mth.lerp(go, 0.42F + 0.1F * Mth.sin(round), 0.1F + 0.42F * Motion.bell(0.02F, 0.3F, 0.35F, 0.6F, c));
				float ay = Mth.lerp(go, 1.12F, 1.85F - 0.62F * Motion.bell(0.05F, 0.5F, 0.6F, 1.0F, c));
				float az = Mth.lerp(go, 0.24F + 0.12F * Mth.cos(round), 0.05F + 0.24F * Motion.bell(0.1F, 0.4F, 0.5F, 0.8F, c));
				s.hand(side, ax, ay, az).hangs(side, 0.0F).elbow(side, 0.9F, -0.2F, -0.3F).open(side, 1.0F);
			}

			float tread = Mth.sin(m.t * 5.0F + side * Mth.HALF_PI);
			float draw = go * kick;
			float hipY = Mth.lerp(go, 0.0F, 0.32F) + bob;
			float fy = Mth.lerp(go, Build.ANKLE + 0.1F + 0.08F * tread, Build.HIP + hipY - 0.26F + 0.05F * draw + 0.04F * tread * (1.0F - draw));
			float fz = Mth.lerp(go, 0.14F * tread, -0.67F + 0.32F * draw);
			s.foot(side, 0.12F + 0.14F * draw, fy, fz, Mth.lerp(go, 25.0F, 72.0F - 40.0F * draw), 10.0F + 25.0F * draw, 10.0F + 40.0F * draw);
		}
	}

	/** Astride, the hands on the bars; the actor's place is below the saddle, whose top is half a block up. */
	private static void ride(Stance s, Motion m) {
		Build b = m.b;
		float legK = b.leg / Build.HIP;
		float hip = 0.5F / Math.max(0.2F, m.a == null ? 1.0F : m.a.def.scale()) + b.thighW * 0.9F;
		float fast = Mth.clamp(m.speed / 10.0F, 0.0F, 1.0F);
		float shake = (m.wander(m.t * 6.0F, 9) + m.wander(m.t * 11.0F, 10) * 0.5F) * 0.012F * fast;
		s.hips(0.0F, (hip - b.leg) / legK + shake, -0.12F, 12.0F + 12.0F * fast, 0.0F, 0.0F);
		s.back(14.0F + 14.0F * fast + shake * 60.0F, 0.0F, 0.0F);
		s.head(-24.0F - 24.0F * fast, 0.0F, 0.0F);

		for (int side = -1; side <= 1; side += 2) {
			s.foot(side, 0.2F, Build.ANKLE + (hip - 0.42F) / legK, 0.02F, 12.0F, 10.0F, 24.0F);
			s.hand(side, 0.24F, 1.02F, 0.43F).hangs(side, 0.0F).elbow(side, 0.9F, -0.25F, -0.3F).wrist(side, 0.0F, -0.1F, 1.0F, -0.9F, 0.4F, 0.0F);
		}
	}

	// --- What lives in it ------------------------------------------------------------------------------------

	/** Breath, blinks, where the eyes wander, the head's own look: on top of whatever it does. */
	static void alive(Stance s, Motion m) {
		boolean dead = m.pose == Actor.Pose.DOWN;
		float t = m.t + m.own * 100.0F;

		if (!dead) {
			float hard = Mth.clamp(m.run + (m.act.equals("beaten") || m.act.equals("stagger") || m.act.equals("kneelhurt") ? 0.9F : 0.0F), 0.0F, 1.0F);
			float breath = Mth.sin(t * (1.5F + 0.2F * m.own) + hard * Mth.sin(t * 0.1F)) * (1.0F + hard * 1.4F);

			if (hard > 0.5F) {
				breath = Mth.sin(t * 4.4F) * 2.0F;
			}

			s.add(Stance.SHRUG_R, breath * 0.0045F);
			s.add(Stance.SHRUG_L, breath * 0.0045F);
			s.add(Stance.BACK_PITCH, breath * -0.7F);
			s.add(Stance.HEAD_PITCH, breath * 0.5F);
			// Never quite still.
			s.add(Stance.HEAD_YAW, m.wander(t * 0.35F, 11) * 2.2F);
			s.add(Stance.HEAD_ROLL, m.wander(t * 0.3F, 12) * 1.4F);
			s.add(Stance.BACK_YAW, m.wander(t * 0.23F, 13) * 1.2F);
		}

		// The head follows where the actor looks, the shoulders a little too; when nobody is looked at, glances about.
		float look = Mth.clamp(s.v[Stance.LOOK], 0.0F, 1.0F);
		float yaw = m.turn;
		float pitch = m.look;

		if (Math.abs(yaw) < 3.0F && look > 0.5F && m.pose != Actor.Pose.LIE && m.act.isEmpty()) {
			yaw += plateau(m, 0.23F * m.b.life, 6) * (m.walk > 0.5F ? 10.0F : 24.0F) * Motion.smooth(m.wander(m.t * 0.13F, 14) * 1.5F + 0.6F);
			pitch += plateau(m, 0.19F, 7) * 5.0F;
		}

		s.add(Stance.HEAD_YAW, yaw * 0.74F * look);
		s.add(Stance.BACK_YAW, yaw * 0.26F * look);
		s.add(Stance.HEAD_PITCH, pitch * look);
		// The eyes go first and wander.
		float dart = t * 0.9F;
		int i = Mth.floor(dart);
		s.add(Stance.GAZE_X, Mth.clamp((yaw * look) / 45.0F, -0.8F, 0.8F) + (Motion.hash(m.seed + 91, i) - 0.5F) * 0.8F * (Motion.hash(m.seed + 92, i) < 0.55F ? 1.0F : 0.2F));
		s.add(Stance.GAZE_Y, -pitch * look / 60.0F + (Motion.hash(m.seed + 93, i) - 0.5F) * 0.5F);
		// Blinks: every two to six seconds, sometimes twice.
		float beat = t / 3.7F;
		int n = Mth.floor(beat);
		float at = (beat - n) * 3.7F - Motion.hash(m.seed + 94, n) * 3.0F;

		if (at > 0.0F && at < 0.14F || at > 0.3F && at < 0.42F && Motion.hash(m.seed + 95, n) < 0.25F) {
			s.v[Stance.LIDS] = 1.0F;
		}
	}
}
