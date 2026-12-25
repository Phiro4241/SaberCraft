package com.phiro.sabercraft.voyage.quest.s5;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: a voice that counts somebody's steps: in the rooms one for every step that is taken, outside along the stakes the number that belongs to the
 * place where one stands. She never says two at once, so whoever runs is ahead of her and has to wait.
 */
public final class Count {
	public static final int ALL = 48;
	/** From the door of the hatch to the last stake. */
	private static final double[][] WAY = {{175.9, 635.5}, {175.7, 632.6}, {173.6, 630.4}, {169.5, 629.2}, {163.5, 627.6}, {158.2, 624.4}, {152.8, 620.4}, {147.8, 616.2}, {143.6, 612.6}, {141.4, 611.2}};
	/** One step in the rooms. */
	private static final double STEP = 1.55;
	/** The horns she speaks from. */
	private static final Vec3[] HORNS = {new Vec3(164.3, 46.0, 638.2), new Vec3(165.9, 46.0, 629.2), new Vec3(161.0, 40.6, 638.2), new Vec3(164.5, 33.9, 638.2), new Vec3(172.5, 40.0, 623.6)};
	private static final Vec3 MAST = new Vec3(165.5, 58.0, 642.5);

	private static final class Kept {
		double walked;
		Vec3 last = Vec3.ZERO;
		int said;
		int want;
		int stood;
		int next;
		int off;
	}

	private Count() {
	}

	private static Kept kept(VoyageSession s) {
		return s.data(Kept.class, Kept::new);
	}

	/** The next word from her. */
	static void word(VoyageSession s, int number, Vec3 from, float loud) {
		CompoundTag tag = new CompoundTag();
		tag.putInt("n", number);
		s.cue("count", tag);
		s.sound("voyage.voice_mid_" + (1 + Math.floorMod(number * 7, 4)), from, loud, 0.74F + (number % 3) * 0.03F);
	}

	private static Vec3 horn(VoyageSession s) {
		Vec3 best = HORNS[0];

		for (Vec3 horn : HORNS) {
			if (horn.distanceToSqr(s.eye()) < best.distanceToSqr(s.eye())) {
				best = horn;
			}
		}

		return best;
	}

	// --- In the rooms ------------------------------------------------------------------------------------------------------------

	/** Somebody walks about down there; at forty-eight she asks. */
	public static void rooms(VoyageSession s) {
		Kept k = kept(s);
		Vec3 now = s.pos();
		double moved = now.subtract(k.last).multiply(1.0, 0.0, 1.0).length();
		k.last = now;

		if (!s.in("in.gauge") || s.talking() || moved > 1.5) {
			return;
		}

		k.walked += moved;
		k.stood = moved > 0.01 ? 0 : k.stood + 1;
		k.next--;

		if (k.stood == 70 && k.said > 4 && !s.has("s5.met.wait")) {
			s.set("s5.met.wait");
			Finds.say(s, "s5.dark.2");
		}

		if (k.walked < STEP || k.next > 0) {
			return;
		}

		k.walked = 0.0;
		k.next = 7;

		if (++k.said > ALL) {
			k.said = 1;
		}

		word(s, k.said, horn(s), 0.5F);

		if (k.said == 7 && !s.has("s5.met.steps")) {
			s.set("s5.met.steps");
			Finds.say(s, "s5.dark.1");
		}

		if (k.said == ALL) {
			k.next = 90;
			s.after(44, () -> {
				if (s.at("s5.hatch")) {
					s.radio("nine.voice", "s5.dark.3");
				}
			});
		}
	}

	// --- Outside -------------------------------------------------------------------------------------------------------------------

	/** A point of the way, {@code at} blocks from the door. */
	public static Vec3 point(double at) {
		for (int i = 0; i + 1 < WAY.length; i++) {
			double long_ = Math.hypot(WAY[i + 1][0] - WAY[i][0], WAY[i + 1][1] - WAY[i][1]);

			if (at <= long_ || i + 2 == WAY.length) {
				double t = Math.clamp(at / long_, 0.0, 1.0);
				return ground(WAY[i][0] + (WAY[i + 1][0] - WAY[i][0]) * t, WAY[i][1] + (WAY[i + 1][1] - WAY[i][1]) * t);
			}

			at -= long_;
		}

		return ground(WAY[0][0], WAY[0][1]);
	}

	static Vec3 ground(double x, double z) {
		return new Vec3(x, OsmaraMap.get().surface((int) Math.floor(x), (int) Math.floor(z)) + 1.0, z);
	}

	public static double length() {
		double sum = 0.0;

		for (int i = 0; i + 1 < WAY.length; i++) {
			sum += Math.hypot(WAY[i + 1][0] - WAY[i][0], WAY[i + 1][1] - WAY[i][1]);
		}

		return sum;
	}

	/** How far along the way that is, and how far beside it (to the right of who goes out: above 0). */
	static double[] along(Vec3 at) {
		double best = Double.MAX_VALUE;
		double[] found = {0.0, 0.0};
		double before = 0.0;

		for (int i = 0; i + 1 < WAY.length; i++) {
			double dx = WAY[i + 1][0] - WAY[i][0];
			double dz = WAY[i + 1][1] - WAY[i][1];
			double long_ = Math.hypot(dx, dz);
			double t = Math.clamp(((at.x - WAY[i][0]) * dx + (at.z - WAY[i][1]) * dz) / (long_ * long_), 0.0, 1.0);
			double off = Math.hypot(at.x - WAY[i][0] - dx * t, at.z - WAY[i][1] - dz * t);

			if (off < best) {
				best = off;
				double side = (at.x - WAY[i][0]) * dz - (at.z - WAY[i][1]) * dx;
				found = new double[] {before + long_ * t, side > 0.0 ? -off : off};
			}

			before += long_;
		}

		return found;
	}

	/** She counts somebody out ({@code home}: back to the door). Returns the number she has said last. */
	public static int outside(VoyageSession s, boolean home) {
		Kept k = kept(s);
		double[] at = along(s.pos());
		double share = s.near(point(home ? 0.0 : length()), 2.3) ? home ? 0.0 : 1.0 : Math.clamp(at[0] / length(), 0.0, 1.0);
		int here = (int) Math.floor((home ? 1.0 - share : share) * (ALL + 0.4));
		k.next--;

		if (s.in("in.gauge") || s.talking() || s.filming()) {
			return k.said;
		}

		k.off = Math.abs(at[1]) > 5.0 ? k.off + 1 : 0;

		if (k.off > 24 && s.every("s5.off", 130)) {
			// Too far beside it: she hears it at the stakes.
			boolean right = at[1] > 0.0 != home;
			s.radio("nine", right ? "s5.off.left" : "s5.off.right");
			return k.said;
		}

		if (k.off > 0 || k.next > 0) {
			return k.said;
		}

		if (here < k.said - 3) {
			k.said = here;
			k.next = 40;

			if (!s.has("s5.met.back")) {
				s.set("s5.met.back");
				s.radio("nine", "s5.off.back");
			}

			return k.said;
		}

		if (here > k.said) {
			k.said = Math.max(k.said + 1, here - 9);
			k.next = 6;
			word(s, k.said, k.said % 2 == 0 || home ? MAST : point(length() * (home ? 1.0 - share : share) + 3.0).add(0.0, 1.2, 0.0), 0.7F);

			if (k.said == 24 && !s.has(home ? "s5.met.half.home" : "s5.met.half")) {
				s.set(home ? "s5.met.half.home" : "s5.met.half");
				s.radio("nine", home ? "s5.home.half" : "s5.half");
			}
		}

		return k.said;
	}

	/** From one on again. */
	public static void again(VoyageSession s) {
		Kept k = kept(s);
		k.said = 0;
		k.next = 20;
		k.off = 0;
	}

	/** She counts for whoever walks in the fog near her: the numbers rise towards the door. */
	public static void everybody(VoyageSession s) {
		double far = Math.hypot(s.pos().x - WAY[0][0], s.pos().z - WAY[0][1]);
		int here = (int) Math.round(ALL - far);

		if (here < 1 || s.in("in.gauge")) {
			return;
		}

		Kept k = kept(s);
		k.next--;

		if (k.next <= 0 && here != k.said) {
			k.said = here;
			k.next = 14;
			word(s, here, MAST, 0.8F);
		}
	}

	/** Where one stands who comes out of the hatch. */
	public static Where door() {
		Vec3 at = ground(177.2, 635.5);
		return new Where(Where.PLANET, at, 120.0F);
	}

	/** Beside the last stake. */
	public static Where last() {
		return new Where(Where.PLANET, ground(142.6, 612.4), 128.0F);
	}
}
