package com.phiro.sabercraft.client.voyage.creature;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.tiles.CreaturesTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: a saltstrider: a drop of a body high up on four thin stilts whose knees stand above its
 * back, a long neck that reaches down to the salt, a snout like a pipe, plates with salt on them and
 * a sail of skin along its back that it raises when it is uneasy.
 *
 * <p>Acts: eat, drink, sleep, wake, call, shake, look, brace (a storm), stagger, dead. Its speed
 * makes the gait: slow stilts, a swinging run above 3 blocks a second.
 */
final class Strider extends Beast {
	private static final int BODY = 0;
	private static final int HIND = 1;
	private static final int NECK = 2;
	private static final int NECKS = 6;
	private static final int HEAD = NECK + NECKS;
	private static final int SNOUT = HEAD + 1;
	private static final int EAR = SNOUT + 1;
	private static final int CREST = EAR + 2;
	private static final int SAIL = CREST + 1;
	private static final int SAILS = 6;
	private static final int TAIL = SAIL + SAILS;
	private static final int TAILS = 5;
	private static final int LEG = TAIL + TAILS;
	private static final int RAKE = LEG + 4 * 3;
	private static final int COUNT = RAKE + 4;

	private static final float FEMUR = 0.86F;
	private static final float SHIN = 2.05F;
	private static final float FOOT = 0.42F;
	private static final float STEP = 0.27F;
	private static final float HIGH = 1.98F;
	private static final float[] HOME_X = {0.6F, -0.6F, 0.56F, -0.56F};
	private static final float[] HOME_Z = {0.78F, 0.78F, -0.72F, -0.72F};
	/** Left fore, right fore, left hind, right hind: one after the other. */
	private static final float[] TURN = {0.25F, 0.75F, 0.0F, 0.5F};

	private static final int DOTS = 0;

	private static final int OPEN = 2;
	private static final int SHUT = 3;

	private static Hide[] hides;

	private final Feet feet = new Feet(HOME_X, HOME_Z, TURN);
	private final float[] lag = new float[NECKS + TAILS];
	private float eats;
	private float sleeps;
	private float braces;
	private float calls;
	private float shakes;
	private float uneasy;
	private float sail;
	private float runs;
	private float bend;
	private float head;
	private float headUp;
	private float lean;
	private float sink;

	Strider(ActorView a) {
		super(a, COUNT);

		if (hides == null) {
			hides = new Hide[] {make(0xE2BF8C, 0xFFF4DE, 0x55727E), make(0xC98F6A, 0xF6E2C8, 0x6E5A60), make(0x9DB4B2, 0xF0F6EE, 0x46606E)};
		}
	}

	@Override
	Hide hide() {
		return hides[this.seed % hides.length];
	}

	@Override
	float lightAt() {
		return 1.0F;
	}

	// --- Its skin -----------------------------------------------------------------------------------------------------

	private static Hide make(int back, int belly, int dark) {
		return Sculptor.make(s -> {
			int n = s.fine(12, 8, 5);
			// The drop: broad before the middle, drawn out to the tail.
			s.tile(CreaturesTiles.STRIDER_HIDE).tint(back, belly).solid();
			Sculptor.Tube body = s.tube(n, 0.9F).ring(HIND, 0.0F, 0.02F, -0.78F, 0.05F, 0.05F, 0.05F, 0.8F).ring(HIND, 0.0F, 0.02F, -0.62F, 0.14F, 0.14F, 0.13F, 0.88F)
					.ring(HIND, 0.0F, 0.0F, -0.42F, 0.235F, 0.24F, 0.23F, 0.95F).ring(HIND, 0.0F, 0.0F, -0.18F, 0.30F, 0.31F, 0.32F);

			if (s.mid()) {
				body.ring(BODY, 0.0F, 0.0F, 0.02F, 0.325F, 0.33F, 0.37F);
			}

			body.ring(BODY, 0.0F, 0.0F, 0.22F, 0.32F, 0.32F, 0.38F).ring(BODY, 0.0F, 0.03F, 0.42F, 0.27F, 0.28F, 0.31F).ring(BODY, 0.0F, 0.1F, 0.58F, 0.185F, 0.2F, 0.2F, 0.96F)
					.ring(NECK, 0.0F, 0.0F, 0.12F, 0.13F, 0.14F, 0.14F, 0.94F);

			for (int i = 1; i < NECKS; i++) {
				float r = 0.112F - i * 0.0085F;

				if (s.mid() || i % 2 == 1) {
					body.ring(NECK + i, 0.0F, 0.0F, 0.02F, r, r * 1.1F, r, i % 2 == 0 ? 0.96F : 1.0F);
				}

				if (s.near()) {
					body.ring(NECK + i, 0.0F, 0.0F, 0.17F, r * 0.92F, r * 1.02F, r * 0.92F);
				}
			}

			body.ring(HEAD, 0.0F, 0.0F, -0.03F, 0.072F, 0.08F, 0.075F).done();
			head(s, back, belly, dark);
			plates(s, back, dark);
			sail(s, dark);
			tail(s, back, belly, dark);

			for (int i = 0; i < 4; i++) {
				leg(s, LEG + i * 3, i % 2 == 0 ? 1.0F : -1.0F, i < 2, back, belly, dark);
			}

			if (s.mid()) {
				for (int side = 0; side < 2; side++) {
					rake(s, RAKE + side * 2, back, dark);
				}

				// Dots of light along its neck and its flanks.
				s.tile(CreaturesTiles.GLOW_DOTS).glow(DOTS, 0x7FE9F2).wave(0.0F, 0.42F);
				int chest = 7;
				body.stripes(94.0F, 122.0F, 0.012F, 0.55F, 1, chest);
				body.stripes(56.0F, 112.0F, 0.01F, 0.4F, chest, body.rings() - 2);
			}
		});
	}

	private static void head(Sculptor s, int back, int belly, int dark) {
		int n = s.fine(9, 6, 4);
		s.tile(CreaturesTiles.STRIDER_HIDE).tint(back, belly).solid();
		// A narrow skull with a brow, then the pipe.
		s.tube(n, 0.5F).ring(HEAD, 0.0F, 0.0F, -0.09F, 0.05F, 0.05F, 0.05F, 0.9F).ring(HEAD, 0.0F, 0.015F, -0.02F, 0.088F, 0.1F, 0.088F).ring(HEAD, 0.0F, 0.015F, 0.08F, 0.095F, 0.105F, 0.092F)
				.ring(HEAD, 0.0F, 0.0F, 0.18F, 0.07F, 0.076F, 0.075F, 0.97F).ring(SNOUT, 0.0F, 0.0F, 0.02F, 0.043F, 0.046F, 0.05F, 0.95F).ring(SNOUT, 0.0F, -0.004F, 0.16F, 0.032F, 0.034F, 0.036F, 0.92F)
				.ring(SNOUT, 0.0F, -0.01F, 0.3F, 0.034F, 0.034F, 0.036F, 0.9F).ring(SNOUT, 0.0F, -0.016F, 0.36F, 0.052F, 0.046F, 0.046F, 0.8F).ring(SNOUT, 0.0F, -0.016F, 0.375F, 0.03F, 0.026F, 0.026F, 0.35F)
				.done().caps(false, true);

		for (int side = 1; side >= -1; side -= 2) {
			if (s.mid()) {
				// An eye with a lid of horn over it.
				s.plain().tint(0x15191C).ball(HEAD, side * 0.082F, 0.035F, 0.075F, 0.03F, 0.036F, 0.038F, s.fine(7, 5, 4), s.fine(5, 3, 3));
				s.when(SHUT).tile(CreaturesTiles.STRIDER_HIDE).tint(dark).ball(HEAD, side * 0.083F, 0.035F, 0.075F, 0.032F, 0.038F, 0.04F, s.fine(7, 5, 4), s.fine(5, 3, 3));
				s.when(OPEN).tile(CreaturesTiles.EYE_STRIDER).tint(0xFFFFFF).picture(HEAD, side * 0.1135F, 0.037F, 0.082F, side, 0.1F, 0.25F, 0.026F, 0.03F).when(0);
				s.tile(CreaturesTiles.STRIDER_PLATE).tint(dark).tube(5, 0.3F).arc(62.0F).ring(HEAD, side * 0.082F, 0.04F, 0.03F, 0.038F, 0.044F, 0.044F).ring(HEAD, side * 0.086F, 0.043F, 0.075F, 0.042F, 0.047F, 0.047F)
						.ring(HEAD, side * 0.082F, 0.04F, 0.118F, 0.036F, 0.04F, 0.04F).done();
			}

			// Ears like leaves of a fin.
			int ear = EAR + (side > 0 ? 0 : 1);
			s.tile(CreaturesTiles.FIN).tint(back, 0xE8A98C).glass(0.86F).fin(s.fine(2, 1, 1)).ray(ear, 0.0F, 0.0F, 0.05F, 0.0F, 0.12F, 0.12F).ray(ear, 0.0F, 0.0F, 0.02F, 0.0F, 0.24F, 0.03F)
					.ray(ear, 0.0F, 0.0F, -0.02F, 0.0F, 0.23F, -0.08F).ray(ear, 0.0F, 0.0F, -0.05F, 0.0F, 0.1F, -0.13F).done();
		}

		// The crest from its brow back over the nape.
		s.tile(CreaturesTiles.FIN).tint(dark, 0xD98E6E).glass(0.82F);
		Sculptor.Fin crest = s.fin(s.fine(2, 1, 1));

		for (int i = 0; i <= s.fine(6, 4, 2); i++) {
			float k = i / (float) s.fine(6, 4, 2);
			float a = (-20.0F + 118.0F * k) * Mth.DEG_TO_RAD;
			float r = 0.13F + 0.13F * Mth.sin(k * Mth.PI) + 0.04F * (i % 2);
			crest.ray(CREST, 0.0F, 0.02F - 0.03F * k, 0.1F - 0.2F * k, 0.0F, 0.02F + Mth.cos(a) * r, 0.1F - 0.2F * k - Mth.sin(a) * r);
		}

		crest.done();
		s.solid();
	}

	/** Five plates of horn that overlap like tiles, salt on their edges. */
	private static void plates(Sculptor s, int back, int dark) {
		int n = s.fine(9, 6, 4);
		float[][] p = {{-0.6F, 0.15F, 0.16F}, {-0.38F, 0.245F, 0.255F}, {-0.12F, 0.31F, 0.325F}, {0.14F, 0.335F, 0.34F}, {0.37F, 0.3F, 0.315F}};

		for (int i = 0; i < p.length; i++) {
			int bone = p[i][0] < 0.0F ? HIND : BODY;
			float z = p[i][0];
			float rx = p[i][1];
			float up = p[i][2];
			s.tile(CreaturesTiles.STRIDER_PLATE).tint(Sculptor.mix(dark, back, 0.25F), Sculptor.mix(dark, back, 0.6F)).solid().both(true).rough(0.05F, 3 + i);
			Sculptor.Tube t = s.tube(n, 0.36F).arc(74.0F - i % 2 * 5.0F);
			// (The after edge stands off, the fore edge lies under the next one.)
			t.ring(bone, 0.0F, 0.0F, z - 0.17F, rx * 0.93F + 0.045F, up * 0.93F + 0.055F, up * 0.7F, 1.12F).ring(bone, 0.0F, 0.0F, z - 0.02F, rx + 0.03F, up + 0.035F, up * 0.8F)
					.ring(bone, 0.0F, 0.0F, z + 0.15F, rx * 0.97F + 0.002F, up * 0.97F + 0.004F, up * 0.8F, 0.75F).done();
			s.rough(0.0F, 1);

			if (s.near()) {
				s.plain().tint(0xF4F1E8, 0xD9D4C6);

				for (int k = 0; k < 5; k++) {
					float a = (Sculptor.hash(i * 7 + 1, k) - 0.5F) * 2.0F * 62.0F * Mth.DEG_TO_RAD;
					float zz = z - 0.17F + Sculptor.hash(i * 7 + 2, k) * 0.1F;
					float r = 0.012F + Sculptor.hash(i * 7 + 3, k) * 0.016F;
					s.spike(bone, Mth.sin(a) * (rx + 0.03F), Mth.cos(a) * (up + 0.035F), zz, Mth.sin(a) * (rx + 0.055F), Mth.cos(a) * (up + 0.075F), zz - 0.015F, r, 4);
				}
			}
		}
	}

	/** The sail: skin between six rays of its own. */
	private static void sail(Sculptor s, int dark) {
		s.tile(CreaturesTiles.FIN).tint(dark, 0xE0997A).glass(0.78F);
		Sculptor.Fin sail = s.fin(1);
		float[] z = {0.46F, 0.27F, 0.05F, -0.17F, -0.4F, -0.62F};
		float[] up = {0.29F, 0.34F, 0.36F, 0.34F, 0.27F, 0.16F};
		float[] high = {0.2F, 0.4F, 0.5F, 0.47F, 0.36F, 0.18F};

		for (int i = 0; i < SAILS; i++) {
			sail.ray(i < 3 ? BODY : HIND, 0.0F, up[i], z[i], SAIL + i, 0.0F, high[i], 0.0F);
		}

		sail.done();

		if (s.mid()) {
			s.tile(CreaturesTiles.STRIDER_PLATE).tint(dark).solid();

			for (int i = 0; i < SAILS; i++) {
				s.spike(SAIL + i, 0.0F, -0.02F, 0.0F, 0.0F, high[i] + 0.05F, 0.0F, 0.016F, s.fine(4, 3, 3));
			}
		}
	}

	private static void tail(Sculptor s, int back, int belly, int dark) {
		int n = s.fine(7, 5, 3);
		s.tile(CreaturesTiles.STRIDER_HIDE).tint(back, belly).solid();
		Sculptor.Tube t = s.tube(n, 0.6F).flip().ring(HIND, 0.0F, 0.02F, -0.66F, 0.11F, 0.11F, 0.11F, 0.88F);

		for (int i = 0; i < TAILS; i++) {
			float r = 0.075F - i * 0.013F;
			t.ring(TAIL + i, 0.0F, 0.0F, 0.0F, r, r, r, 0.95F);
		}

		t.tip(TAIL + TAILS - 1, 0.0F, 0.0F, -0.2F).done();
		s.tile(CreaturesTiles.FIN).tint(dark, 0xE0997A).glass(0.75F);
		s.fin(1).ray(TAIL + 2, 0.0F, 0.03F, 0.0F, TAIL + 3, 0.0F, 0.2F, 0.0F).ray(TAIL + 3, 0.0F, 0.02F, 0.0F, TAIL + 4, 0.0F, 0.27F, -0.08F).ray(TAIL + 4, 0.0F, 0.0F, 0.0F, 0.0F, 0.22F, -0.3F)
				.ray(TAIL + 4, 0.0F, 0.0F, -0.08F, 0.0F, 0.02F, -0.42F).ray(TAIL + 4, 0.0F, 0.0F, 0.0F, 0.0F, -0.14F, -0.28F).ray(TAIL + 3, 0.0F, -0.02F, 0.0F, TAIL + 3, 0.0F, -0.13F, -0.1F).done();
		s.solid();
	}

	/** Thigh up and out to the knee, the long shin down, a foot that gives. */
	private static void leg(Sculptor s, int bone, float side, boolean fore, int back, int belly, int dark) {
		int n = s.fine(8, 5, 4);
		int thin = s.fine(7, 5, 3);
		s.tile(CreaturesTiles.STRIDER_HIDE).tint(back, belly).solid();
		s.tube(n, 0.6F).ring(bone, 0.0F, 0.0F, -0.1F, 0.08F, 0.08F, 0.08F).ring(bone, 0.0F, 0.0F, 0.08F, 0.115F, 0.1F, 0.13F).ring(bone, 0.0F, 0.0F, 0.32F, 0.082F, 0.075F, 0.095F, 0.97F)
				.ring(bone, 0.0F, 0.0F, 0.62F, 0.05F, 0.05F, 0.055F, 0.94F).ring(bone, 0.0F, 0.0F, FEMUR - 0.05F, 0.058F, 0.062F, 0.058F).tip(bone, 0.0F, 0.0F, FEMUR + 0.05F).done();
		s.tile(CreaturesTiles.SHIN).tint(back, Sculptor.mix(back, dark, 0.5F));
		Sculptor.Tube shin = s.tube(thin, 0.7F).ring(bone + 1, 0.0F, 0.01F, -0.05F, 0.04F, 0.045F, 0.04F).ring(bone + 1, 0.0F, 0.0F, 0.06F, 0.06F, 0.062F, 0.06F);

		if (s.mid()) {
			// (A little bow outwards: horn, not a stick.)
			shin.ring(bone + 1, 0.0F, 0.035F, 0.5F, 0.044F, 0.044F, 0.05F, 0.97F).ring(bone + 1, 0.0F, 0.045F, 1.05F, 0.036F, 0.036F, 0.04F, 0.92F).ring(bone + 1, 0.0F, 0.025F, 1.6F, 0.031F, 0.031F, 0.033F, 0.86F);
		}

		shin.ring(bone + 1, 0.0F, 0.0F, SHIN - 0.04F, 0.044F, 0.044F, 0.044F, 0.84F).ring(bone + 1, 0.0F, 0.0F, SHIN + 0.03F, 0.03F, 0.03F, 0.03F, 0.8F).done();
		s.tint(dark, Sculptor.mix(dark, 0x101418, 0.3F));
		s.tube(thin, 0.5F).ring(bone + 2, 0.0F, 0.0F, -0.02F, 0.034F, 0.034F, 0.034F).ring(bone + 2, 0.0F, 0.0F, 0.2F, 0.03F, 0.03F, 0.03F, 0.95F).ring(bone + 2, 0.0F, 0.0F, 0.33F, 0.05F, 0.05F, 0.05F, 0.85F)
				.ring(bone + 2, 0.0F, 0.0F, FOOT, 0.07F, 0.07F, 0.07F, 0.6F).done().caps(false, true);

		if (s.mid()) {
			// The knee's cap with its spur, thorns down the shin.
			s.tile(CreaturesTiles.STRIDER_PLATE).tint(dark, Sculptor.mix(dark, back, 0.5F)).both(true);
			s.tube(n, 0.3F).arc(100.0F).ring(bone + 1, 0.0F, 0.0F, -0.1F, 0.04F, 0.05F, 0.03F, 1.1F).ring(bone + 1, 0.0F, 0.0F, 0.0F, 0.075F, 0.085F, 0.06F).ring(bone + 1, 0.0F, 0.0F, 0.14F, 0.066F, 0.074F, 0.055F, 0.85F).done();
			s.both(false).spike(bone + 1, 0.0F, 0.06F, -0.02F, 0.0F, 0.15F, -0.17F, 0.028F, s.fine(5, 4, 3));

			if (s.near()) {
				for (int i = 0; i < 4; i++) {
					s.spike(bone + 1, 0.0F, 0.06F - i * 0.003F, 0.3F + i * 0.33F, 0.0F, 0.115F - i * 0.008F, 0.36F + i * 0.33F, 0.012F, 3);
				}
			}

			// Skin from the hip to the flank.
			s.tile(CreaturesTiles.STRIDER_HIDE).tint(back, belly);
			s.ball(fore ? BODY : HIND, side * 0.25F, 0.02F, fore ? 0.3F : -0.34F, 0.115F, 0.14F, 0.15F, s.fine(8, 6, 4), s.fine(5, 4, 3));
			s.tile(CreaturesTiles.GLOW_LINE).glow(DOTS, 0x7FE9F2, 0.8F).wave(0.0F, 0.42F);
			shin.stripe(-22.0F, 22.0F, 0.006F, 0.8F, 1, shin.rings() - 2);
			s.solid();
		}
	}

	/** The two short arms under its breast that rake the salt to its snout. */
	private static void rake(Sculptor s, int bone, int back, int dark) {
		s.tile(CreaturesTiles.SHIN).tint(back, dark).solid();
		s.tube(s.fine(6, 4, 3), 0.4F).ring(bone, 0.0F, 0.036F).ring(bone, 0.2F, 0.026F).ring(bone, 0.31F, 0.032F).tip(bone, 0.0F, 0.0F, 0.34F).done();
		s.tube(s.fine(6, 4, 3), 0.4F).ring(bone + 1, -0.02F, 0.026F).ring(bone + 1, 0.18F, 0.02F).ring(bone + 1, 0.24F, 0.035F, 0.85F).tip(bone + 1, 0.0F, 0.0F, 0.27F).done();
		s.tint(dark);

		for (int i = -1; i <= 1; i++) {
			s.spike(bone + 1, i * 0.02F, 0.0F, 0.23F, i * 0.055F, -0.05F, 0.38F, 0.013F, 3);
		}
	}

	// --- Its life -----------------------------------------------------------------------------------------------------

	@Override
	void pose(ActorView a) {
		float t = this.t;
		boolean calm = !this.dead;
		this.eats = this.to(this.eats, calm && (this.does("eat") || this.does("drink")) && this.speed < 0.7F, 1.7F, 2.2F);
		this.sleeps = this.to(this.sleeps, calm && this.does("sleep"), 0.9F, 1.4F);
		this.braces = this.to(this.braces, calm && this.does("brace"), 1.2F, 1.0F);
		this.calls = this.to(this.calls, calm && this.does("call"), 2.6F, 2.4F);
		this.shakes = this.to(this.shakes, calm && this.does("shake"), 6.0F, 5.0F);
		this.runs = this.to(this.runs, this.speed > 2.6F, 2.5F, 2.0F);
		this.uneasy = this.to(this.uneasy, calm && (this.does("look") || this.does("wake") || this.runs > 0.4F || this.hit > 0.1F || this.act.startsWith("stagger")), 3.0F, 0.6F);
		this.sail = ease(this.sail, Mth.clamp(0.42F + this.uneasy * 0.6F + this.calls * 0.4F - this.braces * 0.6F - this.sleeps * 0.35F - this.down * 0.4F, 0.0F, 1.0F), this.dt * 4.0F);

		// Feet.
		Feet feet = this.feet;
		feet.stride = 1.55F + this.runs * 1.5F + Math.min(0.7F, this.speed * 0.25F);
		feet.duty = 0.74F - this.runs * 0.22F;
		feet.lift = 0.34F + this.runs * 0.22F;
		feet.slack = 0.2F;
		feet.quick = 1.6F + this.runs * 1.5F;
		feet.step(this, 1.0F + this.eats * 0.28F + this.braces * 0.25F, 1.0F + this.eats * 0.1F + this.braces * 0.15F);
		float gait = feet.phase() * Mth.TWO_PI;
		float walks = Math.min(1.0F, this.speed * 1.3F);

		// The body: hung between the stilts, it follows them a little late.
		float breath = sin(t * 1.5F) * 0.012F;
		float low = this.sleeps * 1.5F + this.eats * 0.3F + this.braces * 0.42F + this.runs * 0.1F + this.down * 1.62F;
		this.sink = ease(this.sink, feet.ground(), this.begun ? this.dt * 4.0F : 1.0F);
		float bob = sin(gait * 2.0F) * 0.035F * walks + Math.abs(sin(gait)) * 0.1F * this.runs;
		float sway = sin(gait + 0.6F) * 0.045F * walks * (1.0F - this.runs * 0.5F);
		float accel = Mth.clamp(this.ahead * 2.0F, 0.0F, 7.0F);
		this.lean = ease(this.lean, accel, this.dt * 2.0F);
		Bones b = this.bones;
		b.one(BODY, sway + this.hitX * this.hit * 0.22F, HIGH + breath + bob + this.sink - low, 0.02F + this.hitZ * this.hit * 0.2F);
		float shiver = this.shakes * sin(this.age * 30.0F);
		b.yaw(BODY, sin(gait) * 2.4F * walks);
		b.pitch(BODY, -3.0F + this.lean * 0.7F + this.eats * 15.0F + this.braces * 5.0F + sin(gait * 2.0F + 1.0F) * 1.6F * walks - this.calls * 6.0F + this.hitZ * this.hit * 12.0F);
		b.roll(BODY, sin(gait) * 2.2F * walks + shiver * 9.0F - this.hitX * this.hit * 16.0F + this.down * (this.seed % 2 == 0 ? 26.0F : -26.0F));
		b.child(BODY, HIND, 0.0F, 0.0F, 0.0F);
		b.yaw(HIND, -sin(gait) * 3.0F * walks + Mth.clamp(this.turn * 0.12F, -9.0F, 9.0F));
		b.pitch(HIND, 2.0F - sin(t * 1.5F) * 0.8F);
		b.roll(HIND, -shiver * 6.0F);

		this.neck(a, gait, walks, shiver);
		this.back(gait, walks, shiver);
		this.legs();
		this.rakes(t);

		// Its light: slow at rest, quick when it runs or calls.
		Hide.Look look = this.look;
		float dim = 1.0F - this.down * 0.85F;
		look.bright[DOTS] = (0.75F + this.calls * 0.4F + this.uneasy * 0.25F - this.sleeps * 0.3F) * dim;
		look.deep[DOTS] = 0.6F;
		look.rate[DOTS] = 0.22F;
		look.groups = 1 | 1 << (this.sleeps > 0.6F || this.down > 0.7F || this.now(3, 5.1F, 0.2F) > 0.3F ? SHUT : OPEN);
	}

	private void neck(ActorView a, float gait, float walks, float shiver) {
		Bones b = this.bones;
		float t = this.t;
		float goal = headYaw(a, 75.0F) * (1.0F - this.sleeps) * (1.0F - this.down);
		// Grazing it swings over the ground from tuft to tuft.
		goal += this.eats * (sin(t * 0.55F + this.own(4) * 6.0F) * 22.0F);
		goal += (1.0F - this.eats - this.sleeps) * (1.0F - walks) * sin(t * 0.23F + this.own(5) * 6.0F) * 16.0F * (1.0F - this.down);
		this.head = ease(this.head, goal, this.dt * 2.6F);
		this.headUp = ease(this.headUp, Mth.clamp(a.headPitch, -35.0F, 40.0F) * (1.0F - this.eats) * (1.0F - this.sleeps), this.dt * 3.0F);
		this.bend = ease(this.bend, Mth.clamp(-this.turn * 0.25F, -24.0F, 24.0F), this.dt * 3.0F);
		// (Yaw + is to its right, the bones turn to the left with +.)
		float side = -this.head + this.bend;
		float peck = this.eats * (0.5F + 0.5F * sin(t * 2.1F));
		// Upright, grazing, asleep along its flank, stretched out in a run, tucked in a storm.
		float[] up = {-46.0F, -18.0F, -6.0F, 4.0F, 14.0F, 22.0F};
		float[] eat = {22.0F, 30.0F, 18.0F, 4.0F, -8.0F, -12.0F};
		float[] sleep = {-30.0F, 22.0F, 34.0F, 26.0F, 14.0F, 6.0F};
		float[] run = {-24.0F, -14.0F, -8.0F, 2.0F, 12.0F, 18.0F};
		float[] brace = {-6.0F, 22.0F, 30.0F, 24.0F, 16.0F, 10.0F};
		float dead = this.down;
		float rest = Math.max(0.0F, 1.0F - this.eats - this.sleeps - this.runs * 0.8F - this.braces - dead);

		for (int i = 0; i < NECKS; i++) {
			this.lag[i] = ease(this.lag[i], i == 0 ? sin(gait * 2.0F) * 3.0F * walks : this.lag[i - 1], this.dt * 9.0F);
			float pitch = up[i] * rest + eat[i] * this.eats + sleep[i] * this.sleeps + run[i] * this.runs * 0.8F * (1.0F - dead) + brace[i] * this.braces + (i == 0 ? 20.0F : 7.0F) * dead;
			pitch += this.lag[i] * 0.8F + sin(t * 0.8F - i * 0.5F) * 1.2F - this.calls * (i < 3 ? 6.0F : 9.0F) + peck * (i < 3 ? 3.0F : -4.0F) + this.hitZ * this.hit * 9.0F;
			float yaw = side * (i < 2 ? 0.12F : 0.19F) + this.sleeps * (this.seed % 2 == 0 ? 26.0F : -26.0F) + dead * (i % 2 == 0 ? 12.0F : 4.0F) * (this.seed % 2 == 0 ? 1.0F : -1.0F);

			if (i == 0) {
				b.child(BODY, NECK, 0.0F, 0.1F, 0.5F);
			} else {
				b.child(NECK + i - 1, NECK + i, 0.0F, 0.0F, i == 1 ? 0.33F : STEP);
			}

			b.yaw(NECK + i, yaw);
			b.pitch(NECK + i, pitch);
			b.roll(NECK + i, shiver * 4.0F * sin(i * 1.3F));
		}

		b.child(NECK + NECKS - 1, HEAD, 0.0F, 0.0F, STEP - 0.02F);
		b.yaw(HEAD, side * 0.2F);
		// (Upright the neck ends steep: the head bows to look ahead.)
		b.pitch(HEAD, rest * 46.0F + this.runs * 20.0F * (1.0F - dead) - this.eats * 16.0F + this.sleeps * 20.0F + this.braces * 18.0F + this.headUp - this.calls * 52.0F + this.now(1, 7.0F, 0.7F) * 8.0F);
		b.roll(HEAD, shiver * 16.0F + sin(t * 0.31F + this.own(6) * 5.0F) * 5.0F * rest + dead * 40.0F);
		b.child(HEAD, SNOUT, 0.0F, -0.01F, 0.2F);
		b.pitch(SNOUT, 6.0F + peck * 7.0F + sin(t * 9.0F) * 2.0F * this.eats);
		float call = this.calls * (0.7F + 0.3F * sin(t * 11.0F));
		b.scale(SNOUT, 1.0F + call * 0.35F, 1.0F + call * 0.35F, 1.0F);

		for (int i = 0; i < 2; i++) {
			float s = i == 0 ? 1.0F : -1.0F;
			float flick = this.now(11 + i, 5.0F, 0.25F) * 34.0F;
			b.child(HEAD, EAR + i, s * 0.075F, 0.075F, -0.035F);
			b.roll(EAR + i, -s * (52.0F - this.uneasy * 26.0F + flick + this.sleeps * 30.0F + this.runs * 14.0F + sin(t * 1.1F + i) * 4.0F));
			b.pitch(EAR + i, -20.0F - this.runs * 34.0F - this.braces * 40.0F);
		}

		b.child(HEAD, CREST, 0.0F, 0.075F, 0.0F);
		b.scale(CREST, 1.0F, 0.35F + this.sail * 0.75F, 1.0F);
	}

	private void back(float gait, float walks, float shiver) {
		Bones b = this.bones;
		float t = this.t;
		float[] z = {0.46F, 0.27F, 0.05F, -0.17F, -0.4F, -0.62F};
		float[] up = {0.29F, 0.34F, 0.36F, 0.34F, 0.27F, 0.16F};

		for (int i = 0; i < SAILS; i++) {
			b.child(i < 3 ? BODY : HIND, SAIL + i, 0.0F, up[i], z[i]);
			b.pitch(SAIL + i, -72.0F + this.sail * (62.0F - i * 5.0F) + sin(t * 2.2F - i * 0.7F) * 2.5F);
			b.roll(SAIL + i, sin(t * 1.3F - i * 0.5F) * 4.0F + shiver * 12.0F * sin(i + 1.0F) + sin(gait - i * 0.4F) * 5.0F * walks);
		}

		for (int i = 0; i < TAILS; i++) {
			int k = NECKS + i;
			this.lag[k] = ease(this.lag[k], i == 0 ? Mth.clamp(this.turn * 0.3F, -30.0F, 30.0F) + sin(gait) * 7.0F * walks : this.lag[k - 1], this.dt * 7.0F);

			if (i == 0) {
				b.child(HIND, TAIL, 0.0F, 0.02F, -0.74F);
			} else {
				b.child(TAIL + i - 1, TAIL + i, 0.0F, 0.0F, -0.19F);
			}

			b.yaw(TAIL + i, this.lag[k] * 0.5F + sin(t * 1.4F - i * 0.7F + this.own(8) * 6.0F) * (5.0F + i));
			b.pitch(TAIL + i, (i == 0 ? -26.0F : i < 3 ? 6.0F : 13.0F) * (1.0F - this.down) + this.runs * (i == 0 ? 20.0F : -2.0F) - this.sleeps * 14.0F + sin(t * 1.1F - i * 0.6F) * 3.0F);
		}
	}

	private void legs() {
		Bones b = this.bones;
		Feet f = this.feet;
		float[] p = new float[3];

		for (int i = 0; i < 4; i++) {
			float side = i % 2 == 0 ? 1.0F : -1.0F;
			boolean fore = i < 2;
			b.point(fore ? BODY : HIND, side * 0.25F, 0.04F, fore ? 0.3F : -0.34F, p);
			float x = f.ox[i];
			float y = f.oy[i];
			float z = f.oz[i];
			float in = f.air[i];

			// The foot stands steep, tips forward as it lifts off and hangs back in the air.
			float back = -Mth.clamp((z - (fore ? HOME_Z[0] : HOME_Z[2])) * 0.22F, -0.16F, 0.16F) + in * 0.13F;
			float ax = x - side * 0.03F;
			float ay = y + FOOT - in * 0.05F;
			float az = z - back;
			// The knees stand up and out.
			float px = side * 0.8F;
			float py = 1.0F;
			float pz = fore ? 0.35F : -0.5F;

			if (this.sleeps > 0.0F) {
				// Kneeling: the knee goes ahead and down, the shin lies along its body.
				float k = this.sleeps;
				float lz = fore ? -0.95F : -1.72F;
				float lx = side * (fore ? 0.66F : 0.86F);
				x = Mth.lerp(k, x, lx);
				z = Mth.lerp(k, z, lz - FOOT);
				y = Mth.lerp(k, y, 0.05F);
				ax = Mth.lerp(k, ax, lx);
				ay = Mth.lerp(k, ay, 0.07F);
				az = Mth.lerp(k, az, lz);
				px = Mth.lerp(k, px, side * 0.55F);
				py = Mth.lerp(k, py, 0.12F);
				pz = Mth.lerp(k, pz, 1.0F);
			}

			if (this.down > 0.0F) {
				// They give way and lie as they fell.
				float k = this.down;
				float lx = side * (fore ? 2.15F : 1.75F) + (this.own(20 + i) - 0.5F) * 0.5F;
				float lz = (fore ? 1.25F : -1.6F) + (this.own(30 + i) - 0.5F) * 0.7F;
				x = Mth.lerp(k, x, lx + side * 0.3F);
				z = Mth.lerp(k, z, lz + (fore ? 0.28F : -0.28F));
				y = Mth.lerp(k, y, 0.05F);
				ax = Mth.lerp(k, ax, lx);
				ay = Mth.lerp(k, ay, 0.08F);
				az = Mth.lerp(k, az, lz);
				px = Mth.lerp(k, px, side * 0.3F);
				py = Mth.lerp(k, py, 0.35F);
				pz = Mth.lerp(k, pz, i == 0 || i == 3 ? 1.0F : -1.0F);
			}

			int bone = LEG + i * 3;
			b.limb(bone, p[0], p[1], p[2], ax, ay, az, px, py, pz, FEMUR, SHIN);
			b.point(bone + 1, 0.0F, 0.0F, SHIN, p);
			b.aim(bone + 2, p[0], p[1], p[2], x, y, z, side, 0.2F, fore ? 0.3F : -0.3F);
		}
	}

	private void rakes(float t) {
		Bones b = this.bones;

		for (int i = 0; i < 2; i++) {
			float s = i == 0 ? 1.0F : -1.0F;
			int bone = RAKE + i * 2;
			float work = this.eats * sin(t * 4.2F + i * Mth.PI);
			b.child(BODY, bone, s * 0.13F, -0.22F, 0.46F);
			b.yaw(bone, s * 14.0F);
			b.pitch(bone, 74.0F - this.eats * 20.0F + work * 16.0F + sin(t * 1.3F + i) * 3.0F);
			b.child(bone, bone + 1, 0.0F, 0.0F, 0.32F);
			b.pitch(bone + 1, 68.0F - this.eats * 54.0F - work * 24.0F);
		}
	}
}
