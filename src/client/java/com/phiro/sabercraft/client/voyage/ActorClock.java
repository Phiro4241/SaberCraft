package com.phiro.sabercraft.client.voyage;

import net.minecraft.util.Mth;

/**
 * Phase 34: the time of the server as it is shown. What the server tells comes in steps, now a
 * little early, now a little late; whoever drew every figure by the moment the last word came in
 * would have the large ones stop and jump. So this clock runs on evenly, a little behind, and is
 * only drawn gently towards where it should be.
 */
final class ActorClock {
	/** So much more than the time between two words it stays behind (ticks). */
	private static final double BEHIND = 0.6;
	/** Further off than this it is set right at once. */
	private static final double LOST = 4.0;

	private double shown = Double.NaN;

	void clear() {
		this.shown = Double.NaN;
	}

	/** The time to be shown in this frame: {@code told} the last word's time, {@code since} ticks ago, {@code gap} after the one before; {@code passed} ticks after the last frame. */
	double frame(long told, double since, double gap, double passed) {
		double due = told + since - gap - BEHIND;

		if (Double.isNaN(this.shown) || Math.abs(due - this.shown) > LOST) {
			this.shown = due;
		} else {
			this.shown += passed;
			this.shown += (due - this.shown) * Math.min(1.0, passed * 0.06);
		}

		return this.shown;
	}

	/** How far between two words (0 at the first, 1 at the second; a little beyond them if need be). */
	static float share(double shown, long from, long to) {
		return (float) Mth.clamp((shown - from) / Math.max(1L, to - from), -0.4, 1.3);
	}
}
