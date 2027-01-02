package com.phiro.sabercraft.client.voyage;

import java.util.Locale;
import java.util.Random;
import java.util.function.Consumer;

/**
 * Phase 34: the large ones glide: whatever the frame rate, and however unevenly the server's words come in, what is shown of a body
 * that goes evenly goes evenly, never back, and not far behind.
 */
public final class ClockCheck {
	private static final double[] RATES = {24.0, 30.0, 60.0, 144.0, 240.0};
	/** The words of the server come every so many ticks. */
	private static final int GAP = 2;

	private ClockCheck() {
	}

	/** How many mistakes there are; each is told. */
	public static int all(Consumer<String> tell) {
		int faults = 0;

		for (double rate : RATES) {
			for (double late : new double[] {0.0, 0.5, 0.9}) {
				faults += one(rate, late, tell);
			}
		}

		return faults;
	}

	private static int one(double rate, double late, Consumer<String> tell) {
		Random random = new Random(7L);
		ActorClock clock = new ActorClock();
		double step = 20.0 / rate;
		long told = 0L;
		double heard = 0.0;
		double next = GAP + random.nextDouble() * late;
		double before = Double.NaN;
		double slow = 9.0;
		double fast = 0.0;
		double behind = 0.0;

		for (double now = 0.0; now < 1200.0; now += step) {
			while (now >= next) {
				told += GAP;
				heard = next;
				next = told + GAP + random.nextDouble() * late;
			}

			double shown = clock.frame(told, now - heard, GAP, step);

			// (It finds its place first.)
			if (now > 100.0) {
				double pace = (shown - before) / step;
				slow = Math.min(slow, pace);
				fast = Math.max(fast, pace);
				behind = Math.max(behind, now - shown);
			}

			before = shown;
		}

		boolean fault = slow < 0.88 || fast > 1.12 || behind > GAP + 2.0;

		if (fault) {
			tell.accept(String.format(Locale.ROOT, "FAULT the large ones at %.0f pictures a second, words up to %.1f ticks late: shown at %.2f to %.2f of their pace, %.1f ticks behind", rate, late, slow, fast, behind));
		}

		return fault ? 1 : 0;
	}
}
