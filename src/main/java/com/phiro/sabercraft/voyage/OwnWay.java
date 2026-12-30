package com.phiro.sabercraft.voyage;

import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * Where the way on is plain ({@link Quest.Stage#plain}): what the player is after stands on the screen, the next step does not. Only who gets no nearer to it for a
 * good while is told, in so many words and with the marker.
 */
final class OwnWay {
	/** So long nobody says anything (ticks). */
	static final int PATIENCE = 20 * 40;
	/** So much nearer counts as getting on. */
	private static final double NEARER = 2.5;

	private String step = "";
	private int idle;
	private double nearest;
	private boolean told;

	/** Whether the step they are at has been told. */
	boolean told(String step) {
		return this.told && this.step.equals(step);
	}

	/**
	 * Every tick.
	 *
	 * @param step what is to be done now (null: something that is told anyway)
	 * @param at   where it is, or null
	 * @return whether it has to be told from now on
	 */
	boolean tick(VoyageSession s, @Nullable String step, @Nullable Vec3 at) {
		if (step == null) {
			this.step = "";
			this.told = false;
			return false;
		}

		if (!step.equals(this.step)) {
			this.step = step;
			this.idle = 0;
			this.nearest = Double.MAX_VALUE;
			this.told = false;
		}

		if (this.told || s.talking() || s.filming()) {
			return false;
		}

		double far = at == null ? Double.MAX_VALUE : at.distanceTo(s.pos());

		if (far < this.nearest - NEARER) {
			this.nearest = far;
			this.idle = 0;
		}

		this.told = ++this.idle > PATIENCE;
		return this.told;
	}
}
