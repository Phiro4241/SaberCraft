package com.phiro.sabercraft.client.voyage.flight;

import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: nobody gets lost in the sortie. Whoever flies away from those they belong to is told so, with the way
 * back and how far it is, and simply goes on once they are there again. Only when it has become too far to be
 * worth the way does the autopilot, after a warning, take her back to them. What happens there meanwhile
 * goes on as it is.
 */
final class Leash {
	/** From here on it is told: further than any turn in a fight takes one. */
	static final double SOFT = 400.0;
	/** From here on it is counted. */
	static final double HARD = 900.0;
	/** Even whoever is on the way back is fetched from here. */
	private static final double LOST = 1700.0;
	static final int WARN = 100;
	private static final int VEIL = 11;

	private final SortieBattle b;
	/** How far she is from where she belongs. */
	private double far;
	private int strayed;
	private int left = WARN;
	/** 0: nothing; up to VEIL it grows dark, and light again after that. */
	private int veil;
	private int veil0;

	Leash(SortieBattle b) {
		this.b = b;
	}

	/** Once a tick. */
	void tick() {
		this.veil0 = this.veil;

		if (this.veil > 0) {
			if (++this.veil == VEIL) {
				this.b.fetch();
				this.b.told("fetched");
				this.strayed = 0;
				this.left = WARN;
			} else if (this.veil > VEIL * 2) {
				this.veil = 0;
			}

			return;
		}

		Vec3 home = this.b.home();

		if (home == null) {
			this.strayed = 0;
			this.left = WARN;
			this.far = 0.0;
			return;
		}

		double before = this.far;
		this.far = this.b.me.distance(home);

		if (this.far < SOFT * (this.strayed > 0 ? 0.85 : 1.0)) {
			this.strayed = 0;
			this.left = WARN;
			return;
		}

		if (++this.strayed == 30) {
			this.b.told("stray." + (this.b.stage + 1));
		}

		boolean coming = this.far < before - 0.4;

		if (this.far < HARD) {
			this.left = WARN;
		} else if (!coming || this.far > LOST) {
			if (--this.left <= 0) {
				this.veil = 1;
			}
		}
	}

	/** Whether the player has to be told that this is the wrong way. */
	boolean strayed() {
		return this.strayed >= 30 && this.veil == 0;
	}

	double far() {
		return this.far;
	}

	/** Seconds until she is taken back; 0: she is not. */
	int seconds() {
		return this.far < HARD || this.strayed == 0 ? 0 : Mth.ceil(this.left / 20.0F);
	}

	/** 0..1: how dark it is while she is taken back. */
	float dark(float partial) {
		float t = this.veil == 0 ? 0.0F : Mth.lerp(partial, this.veil0, this.veil);
		return Mth.clamp(1.35F * (1.0F - Math.abs(t - VEIL) / VEIL), 0.0F, 1.0F);
	}

	/** The nearest point of a way between two others. */
	static Vec3 on(Vec3 from, Vec3 to, @Nullable Vec3 at, double most) {
		Vec3 way = to.subtract(from);
		double t = at == null ? 0.0 : Mth.clamp(at.subtract(from).dot(way) / way.lengthSqr(), 0.0, most);
		return from.add(way.scale(t));
	}
}
