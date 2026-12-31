package com.phiro.sabercraft.voyage;

import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: somebody climbs on a crate: over a low step before it, one foot after the other. The server moves the body by it, the
 * client sets the feet by the same numbers (act {@code stepup}, the actor's progress is how far along it is), so every foot that
 * carries stands still on its board.
 *
 * <p>Measured from where they stand before it, along the way they look: the step's middle is {@link #STEP} ahead and
 * {@link #LOW} high, the crate's middle {@link #CRATE} ahead and {@link #HIGH} high.
 */
public final class StepUp {
	public static final int TICKS = 46;
	public static final double STEP = 0.46;
	public static final double LOW = 0.31;
	public static final double CRATE = 1.3;
	public static final double HIGH = 0.62;
	/** Where on the crate the foot comes down first. */
	private static final double FIRST = 0.95;

	private StepUp() {
	}

	private static double part(double t, double from, double to) {
		double k = Math.max(0.0, Math.min(1.0, (t - from) / (to - from)));
		return k * k * (3.0 - 2.0 * k);
	}

	/** Where the body is: {ahead, up}. */
	public static double[] body(double t) {
		double on = part(t, 0.12, 0.36);
		double over = part(t, 0.46, 0.7);
		double in = part(t, 0.74, 0.95);
		return new double[] {0.42 * on + (0.9 - 0.42) * over + (CRATE - 0.9) * in, LOW * part(t, 0.17, 0.36) + (HIGH - LOW) * part(t, 0.51, 0.7)};
	}

	/** Where a foot is: {ahead, up, how far off its board (0..1)}; {@code first}: the one that goes on the step. */
	public static double[] foot(double t, boolean first) {
		return first ? step(t, 0.0, 0.18, 0.0, 0.0, STEP, LOW, 0.62, 0.84, CRATE, HIGH) : step(t, 0.28, 0.52, 0.0, 0.0, FIRST, HIGH, 0.82, 1.0, CRATE, HIGH);
	}

	private static double[] step(double t, double a, double b, double x0, double y0, double x1, double y1, double c, double d, double x2, double y2) {
		return t < c ? swing(t, a, b, x0, y0, x1, y1) : swing(t, c, d, x1, y1, x2, y2);
	}

	/** Up first, then ahead, then down on it. */
	private static double[] swing(double t, double from, double to, double x0, double y0, double x1, double y1) {
		double k = Math.max(0.0, Math.min(1.0, (t - from) / (to - from)));
		double lift = Math.sin(Math.PI * k);
		return new double[] {x0 + (x1 - x0) * part(k, 0.25, 1.0), y0 + (y1 - y0) * part(k, 0.0, 0.62) + 0.09 * lift, lift};
	}

	/** Goes up there from where they stand; the crate stands {@link #CRATE} ahead of them. */
	public static void begin(VoyageSession s, Actor who, Runnable then) {
		climb(s, who.key, who.pos(), who.yaw, 1, then);
	}

	private static void climb(VoyageSession s, String key, Vec3 from, float yaw, int tick, Runnable then) {
		Actor who = s.actor(key);

		// (Set down somewhere else meanwhile, because the film was left: it ends there.)
		if (who == null || tick > 1 && !who.act.equals("stepup")) {
			return;
		}

		double t = Math.min(1.0, tick / (double) TICKS);
		double[] at = body(t);
		double r = Math.toRadians(yaw);
		who.at(new Where(Where.PLANET, from.add(-Math.sin(r) * at[0], at[1], Math.cos(r) * at[0]), yaw));
		who.act(t < 1.0 ? "stepup" : "");
		who.progress = t < 1.0 ? (float) t : 0.0F;

		if (t < 1.0) {
			s.after(1, () -> climb(s, key, from, yaw, tick + 1, then));
		} else {
			then.run();
		}
	}
}
