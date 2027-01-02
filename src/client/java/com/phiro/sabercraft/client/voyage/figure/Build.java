package com.phiro.sabercraft.client.voyage.figure;

/**
 * Phase 34: the proportions of a body (blocks), and how it carries itself. The plain one is 1.8 tall,
 * as chapter one's crew.
 */
final class Build {
	/** The body all stances are written for. */
	static final float HIP = 0.72F;
	static final float SHOULDER = 1.32F;
	static final float SHOULDER_X = 0.3F;
	static final float TOP = 1.8F;
	static final float ARM = 0.62F;
	static final float ANKLE = 0.075F;

	/** From the floor to the hip joints, from there to the neck, the head's height and half its width and depth. */
	float leg = 0.72F;
	float torso = 0.66F;
	float headH = 0.42F;
	float headW = 0.21F;
	float headD = 0.21F;
	/** Half the width of chest, waist and hips; half the depth of chest, belly and seat. */
	float chestW = 0.21F;
	float waistW = 0.19F;
	float hipW = 0.2F;
	float chestD = 0.125F;
	float bellyD = 0.12F;
	float hipD = 0.12F;
	/** Half the thickness of upper arm, forearm and wrist; of thigh, knee and shin. */
	float armW = 0.088F;
	float foreW = 0.08F;
	float handW = 0.062F;
	float thighW = 0.098F;
	float shinW = 0.088F;
	/** Upper arm and forearm (to the middle of the hand). */
	float upper = 0.31F;
	float fore = 0.31F;
	/** The neck between body and head. */
	float neck = 0.02F;
	float footL = 0.24F;
	float footW = 0.09F;

	/** How they carry themselves: the back bent forward (degrees), the head pushed forward (blocks), the arms held off the body. */
	float stoop;
	float poke;
	float swagger;
	/** How quick and how lively they move (1 as most), how far their steps go. */
	float tempo = 1.0F;
	float life = 1.0F;
	float stride = 1.0F;
	/** What their hands do while nothing happens: see {@link Moves#rest}. */
	int rest = -1;
	/** How the face is at rest. */
	float mood;
	/** Feet apart (blocks from the middle). */
	float feet = 0.115F;
	/** Has a pistol at the belt, not a rifle: aims with that. */
	boolean pistol;
	/** A limp, 0..1. */
	float limp;

	/** Taller or shorter all over. */
	Build size(float k) {
		this.leg *= k;
		this.torso *= k;
		this.headH *= k;
		this.headW *= k;
		this.headD *= k;
		this.chestW *= k;
		this.waistW *= k;
		this.hipW *= k;
		this.chestD *= k;
		this.bellyD *= k;
		this.hipD *= k;
		this.armW *= k;
		this.foreW *= k;
		this.handW *= k;
		this.thighW *= k;
		this.shinW *= k;
		this.upper *= k;
		this.fore *= k;
		this.neck *= k;
		this.footL *= k;
		this.footW *= k;
		this.feet *= k;
		return this;
	}

	/** Broader or slimmer (the head stays). */
	Build broad(float k) {
		this.chestW *= k;
		this.waistW *= k;
		this.hipW *= k;
		this.armW *= (1.0F + k) / 2.0F;
		this.foreW *= (1.0F + k) / 2.0F;
		this.handW *= (1.0F + k) / 2.0F;
		this.thighW *= (1.0F + k) / 2.0F;
		this.shinW *= (1.0F + k) / 2.0F;
		this.chestD *= (1.0F + k) / 2.0F;
		this.bellyD *= (1.0F + k) / 2.0F;
		this.hipD *= (1.0F + k) / 2.0F;
		this.feet *= (1.0F + k) / 2.0F;
		// (Longer arms go with broad shoulders: they still meet before the chest.)
		this.upper *= 1.0F + (k - 1.0F) * 0.3F;
		this.fore *= 1.0F + (k - 1.0F) * 0.3F;
		return this;
	}

	/** Longer or shorter legs, back and head than the rest. */
	Build parts(float legs, float back, float head) {
		this.leg *= legs;
		this.torso *= back;
		this.headH *= head;
		this.headW *= head;
		this.headD *= head;
		return this;
	}

	/** A child of that height: a big head, short legs, thin arms. */
	static Build child(float height) {
		Build b = new Build();
		b.headH = 0.36F;
		b.headW = 0.18F;
		b.headD = 0.175F;
		float rest = height - b.headH - b.neck;
		b.leg = rest * 0.49F;
		b.torso = rest * 0.51F;
		float k = rest / 1.36F;
		b.chestW = 0.165F * (0.35F + 0.65F * k) / 0.82F;
		b.waistW = b.chestW * 0.95F;
		b.hipW = b.chestW * 0.97F;
		b.chestD = 0.1F;
		b.bellyD = 0.1F;
		b.hipD = 0.098F;
		b.armW = 0.066F;
		b.foreW = 0.06F;
		b.handW = 0.05F;
		b.thighW = 0.075F;
		b.shinW = 0.068F;
		b.upper = 0.3F * k;
		b.fore = 0.29F * k;
		b.footL = 0.18F;
		b.footW = 0.07F;
		b.feet = 0.082F;
		b.tempo = 1.2F;
		b.life = 1.5F;
		b.stride = 1.1F;
		return b;
	}

	/** An old body: shorter, bent, thinner limbs. */
	Build old(float bend) {
		this.stoop += 16.0F * bend;
		this.poke += 0.035F * bend;
		this.leg *= 1.0F - 0.05F * bend;
		this.armW *= 0.94F;
		this.foreW *= 0.92F;
		this.thighW *= 0.95F;
		this.tempo *= 1.0F - 0.22F * bend;
		this.stride *= 1.0F - 0.25F * bend;
		this.life *= 0.8F;
		return this;
	}

	float hipJoint() {
		return this.hipW * 0.52F;
	}

	float shoulderX() {
		return this.chestW + this.armW * 0.92F;
	}

	float shoulderY() {
		return this.leg + this.torso - 0.06F;
	}

	float height() {
		return this.leg + this.torso + this.neck + this.headH;
	}

	float reach() {
		return (this.upper + this.fore) / ARM;
	}
}
