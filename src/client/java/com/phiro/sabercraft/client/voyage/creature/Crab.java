package com.phiro.sabercraft.client.voyage.creature;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.tiles.CreaturesTiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: crabs under stone. A limecrab folded up is a boulder with lichen on it and nothing else;
 * awake it stands on eight legs, a crusher and a smaller claw before it, eyes on stalks, a soft
 * tail end that looks out behind. {@code crabmother} is the same beast grown for a hundred years:
 * plates over her front that break off one by one, a reef on her back, six eyes, joints that glow
 * when they lie bare. {@code crab:bare} has lost its stone: soft, pink, and glad of any pot.
 *
 * <p>State bits: 1 a rock (folded), 2 on its back, 4 it runs sideways (when it is at peace); hers
 * besides: 8 the joints glow, 16 under the ground, 32 &lt;&lt; n (n from 0 to 5) plate n is broken off.
 *
 * <p>Acts: windup/strike of slam, snap, sweep, charge, burst, spit; dig, wave, eat, sleep, wake,
 * stagger, turned, dead.
 */
final class Crab extends Beast {
	static final int ROCK = 1;
	static final int OVER = 2;
	static final int SIDLES = 4;
	static final int BARE = 8;
	static final int UNDER = 16;
	static final int PLATE = 32;
	static final int PLATES = 6;

	private static final int BODY = 0;
	private static final int SHELL = 1;
	private static final int SOFT = 2;
	private static final int EYE = 3;
	private static final int MOUTH = 5;
	private static final int CLAW = 9;
	/** Upper arm, forearm, hand, thumb. */
	private static final int CLAWS = 4;
	private static final int LEG = CLAW + 2 * CLAWS;
	private static final int LEGS = 8;
	private static final int COUNT = LEG + LEGS * 3;

	private static final float THIGH = 0.44F;
	private static final float SHIN = 0.5F;
	private static final float TIP = 0.2F;
	private static final float UPPER = 0.42F;
	private static final float FORE = 0.4F;
	private static final float[] HOME_X = new float[LEGS];
	private static final float[] HOME_Z = new float[LEGS];
	private static final float[] TURN = new float[LEGS];
	private static final float[] ROOT_X = new float[LEGS];
	private static final float[] ROOT_Z = new float[LEGS];

	static {
		for (int i = 0; i < LEGS; i++) {
			float side = i % 2 == 0 ? 1.0F : -1.0F;
			int row = i / 2;
			float a = (62.0F + row * 27.0F) * Mth.DEG_TO_RAD;
			HOME_X[i] = side * Mth.sin(a) * (1.02F - Math.abs(row - 1.5F) * 0.04F);
			HOME_Z[i] = Mth.cos(a) * 0.98F - 0.02F;
			ROOT_X[i] = side * Mth.sin(a) * 0.42F;
			ROOT_Z[i] = Mth.cos(a) * 0.46F;
			// Every other one steps while the rest stand.
			TURN[i] = ((row + (i % 2)) % 2) * 0.5F + row * 0.06F;
		}
	}

	private static final int JOINTS = 0;
	private static final int EYES = 1;
	private static final int CRACKS = 2;
	private static final int THROAT = 3;

	/** Groups 2..7: her plates while they hold. */
	private static final int PLATED = 2;

	private static Hide[] hides;
	private static Hide giant;
	private static Hide naked;

	private final boolean mother;
	private final boolean soft;
	private final Feet feet = new Feet(HOME_X, HOME_Z, TURN);
	private float folds;
	private float over;
	private float sidles;
	private float bare;
	private float under;
	private float sag;
	private float eats;
	private float waves;
	private float rear;
	private float lean;
	private float spit;
	private float angry;
	private float flip;
	/** Where the claws are (in body space), how far they are open: left, right. */
	private final float[] claw = {0.62F, 0.34F, 0.86F, 0.15F, -0.58F, 0.32F, 0.86F, 0.15F};
	private final float[] goal = new float[8];

	Crab(ActorView a) {
		super(a, COUNT);
		this.mother = a.model.equals("crabmother");
		this.soft = a.variant.equals("bare");
		this.size = this.mother ? 3.7F : a.variant.equals("small") ? 0.42F : 1.0F;

		if (this.mother) {
			if (giant == null) {
				giant = make(0xB4AB98, 0xCDBB9C, 0xB07A58, 11, true, false);
			}
		} else if (this.soft) {
			if (naked == null) {
				naked = make(0xF0B6A4, 0xE8A892, 0xD98872, 4, false, true);
			}
		} else if (hides == null) {
			hides = new Hide[] {make(0xE6E0CE, 0xD9C9A8, 0xC98A62, 3, false, false), make(0xCFD2C6, 0xC6C2A8, 0xB9785E, 5, false, false), make(0xE4D2B4, 0xDDBF96, 0xC07050, 8, false, false)};
		}
	}

	@Override
	Hide hide() {
		return this.mother ? giant : this.soft ? naked : hides[this.seed % hides.length];
	}

	@Override
	float lightAt() {
		return 0.6F;
	}

	// --- Its skin -----------------------------------------------------------------------------------------------------

	/** The stone it carries: rough all round, higher behind; v from the top to the rim. */
	private static void dome(float a, float v, int seed, float more, float[] out) {
		float polar = v * 1.72F;
		float sin = Mth.sin(Math.min(polar, 1.5708F)) * (polar > 1.5708F ? 1.0F - (polar - 1.5708F) * 0.5F : 1.0F);
		float cos = Mth.cos(polar);
		float n = Sculptor.noise(a * 1.1F + 9.0F, v * 3.2F, seed) - 0.5F;
		float m = Sculptor.noise(a * 2.6F + 3.0F, v * 7.0F, seed + 5) - 0.5F;
		// (Round the back the noise must meet itself.)
		float seam = Math.min(1.0F, Math.min(a, Mth.TWO_PI - a) * 1.4F);
		float r = 1.0F + (n * 0.3F + m * 0.14F) * seam * Math.min(1.0F, v * 3.0F) + more * Math.min(1.0F, v * 8.0F + 0.2F);
		float x = Mth.sin(a + Mth.PI) * sin;
		float z = Mth.cos(a + Mth.PI) * sin;
		out[0] = x * 0.74F * r;
		out[1] = 0.02F + cos * 0.66F * r + (z < 0.0F ? -z * 0.06F : 0.0F) * cos;
		out[2] = z * (z > 0.0F ? 0.74F : 0.7F) * r;
		out[3] = SHELL;
	}

	private static Hide make(int stone, int leg, int soft, int seed, boolean mother, boolean bare) {
		return Sculptor.make(s -> {
			int round = mother ? s.fine(26, 16, 9) : s.fine(16, 11, 7);
			int down = mother ? s.fine(11, 7, 4) : s.fine(8, 5, 4);
			int shell = mother ? CreaturesTiles.MOTHER_PLATE : bare ? CreaturesTiles.CRAB_SOFT : CreaturesTiles.LIMESTONE;
			s.tile(shell).tint(stone, Sculptor.shade(stone | 0xFF000000, 0.78F)).solid().both(true).rough(bare ? 0.02F : 0.07F, seed);
			s.surface(round, down, mother ? 6.0F : 4.0F, mother ? 3.0F : 2.0F, (u, v, out) -> {
				dome(u * Mth.TWO_PI, v, seed, 0.0F, out);

				if (bare) {
					// (What was under the stone: narrow and flat, folded across.)
					out[0] *= 0.7F + 0.02F * Mth.sin(out[2] * 26.0F);
					out[1] = out[1] * 0.46F - 0.02F + 0.012F * Mth.sin(out[2] * 26.0F);
					out[2] *= out[2] > 0.0F ? 0.84F : 0.74F;
				}
			});
			s.rough(0.0F, 1);
			// Underneath, seen when it lies on its back: rings of a pale belly.
			s.tile(CreaturesTiles.CRAB_LEG).tint(0xEADCC4, 0xC9B498);
			s.surface(round * 2 / 3, 3, 3.0F, 1.0F, (u, v, out) -> {
				float a = -u * Mth.TWO_PI;
				float r = (bare ? 0.44F : 0.6F) * (1.0F - v);
				out[0] = Mth.sin(a) * r;
				out[1] = -0.14F - 0.2F * Mth.sin(v * 1.5708F) + (v == 0.0F ? 0.13F : 0.0F);
				out[2] = Mth.cos(a) * r * 0.98F;
				out[3] = BODY;
			});

			if (s.mid()) {
				s.tile(CreaturesTiles.CRAB_SOFT).tint(0xFFE6DA);
				s.tube(s.fine(9, 6, 4), 0.4F).ring(BODY, 0.0F, -0.31F, -0.42F, 0.06F, 0.03F, 0.03F).ring(BODY, 0.0F, -0.33F, -0.25F, 0.17F, 0.03F, 0.05F).ring(BODY, 0.0F, -0.335F, 0.02F, 0.2F, 0.03F, 0.06F)
						.ring(BODY, 0.0F, -0.32F, 0.22F, 0.12F, 0.03F, 0.05F).tip(BODY, 0.0F, -0.3F, 0.34F).done();
			}

			// The soft end that looks out behind.
			s.tile(CreaturesTiles.CRAB_SOFT).tint(Sculptor.mix(soft, 0xFFFFFF, 0.45F), Sculptor.mix(soft, 0xFFFFFF, 0.7F)).solid();
			Sculptor.Tube tail = s.tube(s.fine(11, 7, 5), 0.35F).tip(SOFT, 0.0F, -0.02F, -0.46F);
			float[] fat = {0.12F, 0.2F, 0.27F, 0.3F, 0.32F, 0.3F};

			for (int i = 0; i < fat.length; i++) {
				if (s.mid() || i % 2 == 0) {
					tail.ring(SOFT, 0.0F, 0.0F, -0.4F + i * 0.09F, fat[i] * 1.1F, fat[i] * 0.86F, fat[i] * 0.66F, i % 2 == 0 ? 0.92F : 1.05F);
				}
			}

			tail.done();

			if (s.mid()) {
				s.tile(CreaturesTiles.GLOW_CRACK).glow(JOINTS, mother ? 0xFF9A3C : 0xFFB070, 0.75F).wave(0.0F, 0.8F);
				tail.stripe(-60.0F, 60.0F, 0.008F, 0.4F, 1, tail.rings() - 1);
			}

			face(s, stone, leg, soft, mother);

			for (int side = 0; side < 2; side++) {
				claw(s, CLAW + side * CLAWS, side == 0 ? 1.0F : -1.0F, side == 0 ? 1.0F : 0.78F, stone, leg, soft, mother, bare);
			}

			for (int i = 0; i < LEGS; i++) {
				leg(s, LEG + i * 3, stone, leg, soft, mother);
			}

			if (!bare) {
				barnacles(s, seed, mother);
			}

			if (mother) {
				reef(s, seed);
				plates(s, seed);
			}
		});
	}

	/** Eyes on stalks, feelers, four mouth parts that never rest. */
	private static void face(Sculptor s, int stone, int leg, int soft, boolean mother) {
		if (!s.mid()) {
			return;
		}

		for (int side = 0; side < 2; side++) {
			float d = side == 0 ? 1.0F : -1.0F;
			int eye = EYE + side;
			s.tile(CreaturesTiles.CRAB_LEG).tint(leg, soft).solid();
			s.tube(s.fine(6, 5, 3), 0.2F).ring(eye, -0.03F, 0.036F).ring(eye, 0.08F, 0.026F).ring(eye, 0.15F, 0.034F, 0.9F).done();
			s.tile(CreaturesTiles.EYE_CRAB).tint(0xFFFFFF).ball(eye, 0.0F, 0.0F, 0.18F, 0.046F, 0.046F, 0.05F, s.fine(8, 6, 4), s.fine(5, 4, 3));
			s.tile(PeopleTiles.GLOW_SOFT).glow(EYES, mother ? 0xFFB04A : 0xFFD27A, 0.8F).picture(eye, 0.0F, 0.052F, 0.2F, 0.0F, 1.0F, 0.35F, 0.0F, 0.0F, 1.0F, 0.03F, 0.03F);

			if (mother) {
				// Two smaller pairs that only glow, under the rim.
				for (int i = 0; i < 2; i++) {
					s.tile(CreaturesTiles.EYE_CRAB).tint(0xFFFFFF).solid().ball(BODY, d * (0.2F + i * 0.1F), 0.01F + i * 0.03F, 0.6F - i * 0.05F, 0.022F, 0.022F, 0.02F, 6, 4);
					s.tile(PeopleTiles.GLOW_SOFT).glow(EYES, 0xFFB04A, 0.9F).picture(BODY, d * (0.2F + i * 0.1F), 0.01F + i * 0.03F, 0.627F - i * 0.05F, d * 0.3F, 0.0F, 1.0F, 0.03F, 0.03F);
				}
			}

			s.solid();

			if (s.near()) {
				// Feelers.
				s.tile(CreaturesTiles.SHIN).tint(soft, leg);
				s.spike(BODY, d * 0.07F, -0.03F, 0.6F, d * 0.2F, 0.12F, 0.86F, 0.012F, 3);
				s.spike(BODY, d * 0.045F, -0.04F, 0.6F, d * 0.1F, 0.02F, 0.88F, 0.01F, 3);
			}

			for (int i = 0; i < 2; i++) {
				int part = MOUTH + side * 2 + i;
				s.tile(CreaturesTiles.CRAB_LEG).tint(Sculptor.mix(leg, soft, 0.5F), soft).solid();
				s.tube(s.fine(6, 4, 3), 0.25F).ring(part, 0.0F, 0.0F, -0.02F, 0.045F, 0.03F, 0.03F).ring(part, 0.0F, 0.0F, 0.09F, 0.05F, 0.026F, 0.026F).tip(part, -d * 0.03F, -0.01F, 0.19F).done();

				if (s.near()) {
					s.tile(CreaturesTiles.TOOTH).tint(0xFFFFFF, 0xC8B090);

					for (int k = 0; k < 3; k++) {
						s.spike(part, -d * 0.035F, 0.0F, 0.02F + k * 0.045F, -d * 0.075F, -0.012F, 0.035F + k * 0.045F, 0.01F, 3);
					}
				}
			}
		}

		// The throat behind them.
		s.tile(CreaturesTiles.MAW).tint(0xFFFFFF).solid().picture(BODY, 0.0F, -0.1F, 0.585F, 0.0F, -0.1F, 1.0F, 0.13F, 0.08F);
		s.tile(PeopleTiles.GLOW_SOFT).glow(THROAT, 0xBFF6FF).picture(BODY, 0.0F, -0.1F, 0.6F, 0.0F, -0.1F, 1.0F, 0.2F, 0.16F);
		s.solid();
	}

	private static void claw(Sculptor s, int bone, float d, float k, int stone, int leg, int soft, boolean mother, boolean bare) {
		int n = s.fine(9, 6, 4);
		s.tile(CreaturesTiles.CRAB_LEG).tint(leg, Sculptor.mix(leg, soft, 0.6F)).solid();
		s.tube(n, 0.5F).ring(bone, 0.0F, 0.0F, -0.08F, 0.08F, 0.08F, 0.08F).ring(bone, 0.0F, 0.0F, 0.08F, 0.12F * k, 0.13F * k, 0.12F * k).ring(bone, 0.0F, 0.0F, UPPER - 0.1F, 0.1F * k, 0.105F * k, 0.1F * k)
				.ring(bone, 0.0F, 0.0F, UPPER, 0.07F, 0.07F, 0.07F, 0.85F).done();
		s.tube(n, 0.5F).ring(bone + 1, 0.0F, 0.0F, -0.02F, 0.07F, 0.07F, 0.07F, 0.85F).ring(bone + 1, 0.0F, 0.0F, 0.1F, 0.12F * k, 0.13F * k, 0.12F * k).ring(bone + 1, 0.0F, 0.0F, FORE - 0.08F, 0.105F * k, 0.11F * k, 0.11F * k)
				.ring(bone + 1, 0.0F, 0.0F, FORE, 0.075F, 0.075F, 0.075F, 0.85F).done();
		// The hand under stone, its lower finger fast, the thumb above it moves.
		s.tile(mother ? CreaturesTiles.MOTHER_PLATE : bare ? CreaturesTiles.CRAB_LEG : CreaturesTiles.LIMESTONE).tint(stone, leg);
		s.tube(n, 0.6F).square(0.3F).ring(bone + 2, 0.0F, 0.0F, -0.03F, 0.08F * k, 0.08F * k, 0.08F * k, 0.85F).ring(bone + 2, 0.0F, 0.0F, 0.08F, 0.13F * k, 0.17F * k, 0.16F * k)
				.ring(bone + 2, 0.0F, -0.01F, 0.26F, 0.14F * k, 0.2F * k, 0.21F * k).ring(bone + 2, 0.0F, -0.05F * k, 0.4F, 0.12F * k, 0.13F * k, 0.17F * k).ring(bone + 2, 0.0F, -0.11F * k, 0.54F, 0.085F * k, 0.075F * k, 0.1F * k, 0.95F)
				.ring(bone + 2, 0.0F, -0.1F * k, 0.68F, 0.055F * k, 0.05F * k, 0.06F * k, 0.8F).tip(bone + 2, 0.0F, -0.05F * k, 0.82F).done();
		s.tint(Sculptor.shade(stone | 0xFF000000, 0.92F), leg);
		s.tube(n, 0.6F).square(0.3F).ring(bone + 3, 0.0F, 0.0F, -0.05F, 0.08F * k, 0.08F * k, 0.07F * k).ring(bone + 3, 0.0F, 0.02F, 0.08F, 0.105F * k, 0.095F * k, 0.075F * k).ring(bone + 3, 0.0F, 0.03F, 0.24F, 0.08F * k, 0.07F * k, 0.06F * k, 0.95F)
				.ring(bone + 3, 0.0F, 0.0F, 0.38F, 0.05F * k, 0.045F * k, 0.045F * k, 0.8F).tip(bone + 3, 0.0F, -0.06F, 0.49F).done();

		if (s.mid()) {
			// Its teeth, blunt; knobs on the back of the hand; the joint between arm and hand.
			s.tile(CreaturesTiles.TOOTH).tint(0xFFF6E4, 0xBFA884);

			for (int i = 0; i < s.fine(4, 2, 0); i++) {
				s.spike(bone + 2, 0.0F, -0.03F * k - i * 0.012F, 0.44F + i * 0.085F, 0.0F, 0.035F * k - i * 0.012F, 0.45F + i * 0.085F, 0.036F * k, 4);
				s.spike(bone + 3, 0.0F, -0.035F * k + i * 0.006F, 0.12F + i * 0.085F, 0.0F, -0.1F * k + i * 0.004F, 0.13F + i * 0.085F, 0.032F * k, 4);
			}

			s.tile(mother ? CreaturesTiles.MOTHER_PLATE : bare ? CreaturesTiles.CRAB_LEG : CreaturesTiles.LIMESTONE).tint(stone, stone);

			for (int i = 0; i < s.fine(5, 2, 0); i++) {
				float x = (Sculptor.hash(i, 3) - 0.5F) * 0.16F * k;
				float z = 0.08F + i * 0.075F;
				s.spike(bone + 2, x, 0.13F * k, z, x * 1.4F, 0.245F * k, z - 0.02F, 0.036F, s.fine(5, 4, 3));
			}

			s.tile(CreaturesTiles.GLOW_CRACK).glow(JOINTS, 0xFF9A3C).both(false);
			s.tube(n, 0.3F).ring(bone + 1, 0.0F, 0.0F, -0.05F, 0.082F, 0.082F, 0.082F).ring(bone + 1, 0.0F, 0.0F, 0.04F, 0.095F, 0.095F, 0.095F).done();
			s.tube(n, 0.3F).ring(bone + 2, 0.0F, 0.0F, -0.07F, 0.08F, 0.08F, 0.08F).ring(bone + 2, 0.0F, 0.0F, 0.02F, 0.1F, 0.1F, 0.1F).done();
			s.solid();
		}
	}

	private static void leg(Sculptor s, int bone, int stone, int leg, int soft, boolean mother) {
		int n = s.fine(7, 5, 3);
		s.tile(CreaturesTiles.CRAB_LEG).tint(leg, Sculptor.mix(leg, soft, 0.5F)).solid();
		s.tube(n, 0.5F).ring(bone, 0.0F, 0.0F, -0.06F, 0.06F, 0.06F, 0.06F).ring(bone, 0.0F, 0.0F, 0.1F, 0.075F, 0.095F, 0.08F).ring(bone, 0.0F, 0.0F, THIGH - 0.08F, 0.06F, 0.075F, 0.065F).ring(bone, 0.0F, 0.0F, THIGH, 0.046F, 0.05F, 0.046F, 0.85F).done();
		s.tube(n, 0.5F).ring(bone + 1, 0.0F, 0.0F, -0.03F, 0.05F, 0.056F, 0.05F, 0.85F).ring(bone + 1, 0.0F, 0.0F, 0.1F, 0.058F, 0.068F, 0.056F).ring(bone + 1, 0.0F, 0.0F, SHIN, 0.04F, 0.042F, 0.04F, 0.9F).done();
		s.tint(Sculptor.mix(leg, 0x4A3A34, 0.5F), Sculptor.mix(leg, 0x2A2224, 0.75F));
		s.tube(n, 0.5F).ring(bone + 2, -0.02F, 0.04F).ring(bone + 2, 0.08F, 0.032F, 0.9F).tip(bone + 2, 0.0F, -0.012F, TIP + 0.02F).done();

		if (s.near()) {
			s.tile(CreaturesTiles.TOOTH).tint(0xE6D8BE, leg);

			for (int i = 0; i < 3; i++) {
				s.spike(bone + 1, 0.0F, 0.055F, 0.08F + i * 0.13F, 0.0F, 0.1F, 0.12F + i * 0.13F, 0.016F, 3);
			}
		}

		if (mother && s.mid()) {
			// A shield of stone over the thigh.
			s.tile(CreaturesTiles.MOTHER_PLATE).tint(stone, leg).both(true);
			s.tube(n, 0.4F).arc(80.0F).ring(bone, 0.0F, 0.0F, 0.02F, 0.09F, 0.12F, 0.06F, 1.1F).ring(bone, 0.0F, 0.0F, 0.18F, 0.105F, 0.13F, 0.07F).ring(bone, 0.0F, 0.0F, 0.36F, 0.085F, 0.1F, 0.06F, 0.85F).done();
			s.tile(CreaturesTiles.GLOW_CRACK).glow(JOINTS, 0xFF9A3C);
			s.tube(n, 0.3F).ring(bone + 1, 0.0F, 0.0F, -0.045F, 0.056F, 0.062F, 0.056F).ring(bone + 1, 0.0F, 0.0F, 0.045F, 0.062F, 0.07F, 0.06F).done();
			s.solid();
		}
	}

	/** Small life on the stone. */
	private static void barnacles(Sculptor s, int seed, boolean mother) {
		int count = mother ? s.fine(34, 12, 0) : s.fine(14, 5, 0);
		float[] a = new float[4];
		float[] b = new float[4];

		for (int i = 0; i < count; i++) {
			float az = 0.3F + Sculptor.hash(seed, i * 3) * 5.7F;
			float v = 0.18F + Sculptor.hash(seed, i * 3 + 1) * 0.62F;
			float r = (0.022F + Sculptor.hash(seed, i * 3 + 2) * 0.03F) * (mother ? 0.7F : 1.0F);
			dome(az, v, seed, -0.05F, a);
			dome(az, v, seed, 0.06F, b);
			s.tile(CreaturesTiles.CORAL).tint(i % 4 == 0 ? 0xE8B49A : 0xF2EEDF, 0xB8AF98).solid();
			// (A little cone, open on top: a dark mouth in it.)
			s.spike(SHELL, a[0], a[1], a[2], b[0], b[1], b[2], r * 1.5F, s.fine(6, 4, 3));
		}
	}

	/** A small reef on her back: branches, fans of dead weed, an anchor somebody lost. */
	private static void reef(Sculptor s, int seed) {
		float[] p = new float[4];
		int branches = s.fine(13, 7, 3);

		for (int i = 0; i < branches; i++) {
			float az = 0.6F + Sculptor.hash(seed + 1, i) * 5.0F;
			float v = 0.08F + Sculptor.hash(seed + 2, i) * 0.4F;
			dome(az, v, seed, -0.06F, p);
			float x = p[0];
			float y = p[1];
			float z = p[2];
			float h = 0.14F + Sculptor.hash(seed + 3, i) * 0.2F;
			int tone = i % 3 == 0 ? 0xE9A08A : i % 3 == 1 ? 0xE7E2D0 : 0x9FC2B4;
			s.tile(CreaturesTiles.CORAL).tint(tone, Sculptor.shade(tone | 0xFF000000, 0.7F)).solid();
			s.spike(SHELL, x, y, z, x * 1.25F, y + h, z * 1.25F, 0.034F, s.fine(6, 4, 3));

			if (s.mid()) {
				for (int k = 0; k < 3; k++) {
					float t = 0.35F + k * 0.2F;
					float ang = Sculptor.hash(i, k) * 6.28F;
					float bx = Mth.lerp(t, x, x * 1.25F);
					float by = y + h * t;
					float bz = Mth.lerp(t, z, z * 1.25F);
					s.spike(SHELL, bx, by, bz, bx + Mth.cos(ang) * h * 0.45F, by + h * 0.42F, bz + Mth.sin(ang) * h * 0.45F, 0.02F, s.fine(5, 3, 3));
				}
			}
		}

		for (int i = 0; i < s.fine(6, 4, 0); i++) {
			float az = 0.9F + i * 0.85F;
			dome(az, 0.5F + Sculptor.hash(seed + 5, i) * 0.2F, seed, 0.02F, p);
			s.tile(CreaturesTiles.WEED).tint(0x9A9468, 0x6E7050).leaf();
			float nx = Mth.sin(az + Mth.PI);
			float nz = Mth.cos(az + Mth.PI);
			float w = 0.16F;
			s.fin(1).ray(SHELL, p[0] - nz * w, p[1], p[2] + nx * w, p[0] - nz * w + nx * 0.07F, p[1] - 0.42F, p[2] + nx * w + nz * 0.07F)
					.ray(SHELL, p[0] + nz * w, p[1], p[2] - nx * w, p[0] + nz * w + nx * 0.07F, p[1] - 0.36F, p[2] - nx * w + nz * 0.07F).done();
		}

		if (s.mid()) {
			// The anchor.
			s.tile(CreaturesTiles.WARD_ROD).tint(0x8C5A40, 0x6A4434).solid();
			s.spike(SHELL, -0.16F, 0.5F, -0.2F, -0.34F, 0.92F, -0.32F, 0.026F, 5);
			s.spike(SHELL, -0.33F, 0.9F, -0.31F, -0.16F, 0.98F, -0.22F, 0.022F, 4);
			s.spike(SHELL, -0.33F, 0.9F, -0.31F, -0.48F, 0.8F, -0.44F, 0.022F, 4);
			s.tube(6, 0.3F).ring(SHELL, -0.25F, 0.71F, -0.36F, 0.02F, 0.02F, 0.02F).ring(SHELL, -0.25F, 0.71F, -0.14F, 0.02F, 0.02F, 0.02F).done().caps(true, true);
		}
	}

	/** Six plates over her front; where one is gone the flesh glows between cracks. */
	private static void plates(Sculptor s, int seed) {
		// From her left to her right: three high, three low.
		for (int i = 0; i < PLATES; i++) {
			int row = i / 3;
			float middle = Mth.PI - (1 - i % 3) * 0.78F;
			float half = 0.41F;
			float v0 = row == 0 ? 0.3F : 0.6F;
			float v1 = row == 0 ? 0.64F : 0.95F;
			int k = i;
			s.when(PLATED + i).tile(CreaturesTiles.MOTHER_PLATE).tint(0xFFFAEA, 0xD8C49C).solid().both(true).rough(0.08F, seed + i);
			s.surface(s.fine(5, 3, 2), s.fine(4, 3, 1), 1.0F, 1.0F, (u, v, out) -> {
				float edge = Math.abs(u - 0.5F) * 2.0F;
				float lip = v > 0.95F ? 0.2F : 0.09F + v * 0.09F;
				dome(middle - half + u * half * 2.0F, Mth.lerp(v, v0, v1) - edge * edge * 0.03F, seed, lip - edge * edge * edge * 0.05F + 0.03F * (Sculptor.hash(k * 9 + (int) (u * 10.0F), (int) (v * 10.0F)) - 0.5F), out);
			});
			s.rough(0.0F, 1);

			if (s.mid()) {
				// A ridge of knobs down its middle.
				float[] a = new float[4];
				float[] b = new float[4];
				s.tile(CreaturesTiles.CORAL).tint(0xF4ECD8, 0xA89878).solid();

				for (int j = 0; j < s.fine(3, 2, 0); j++) {
					float v = Mth.lerp((j + 0.5F) / 3.0F, v0, v1);
					dome(middle, v, seed, 0.07F, a);
					dome(middle, v - 0.02F, seed, 0.24F, b);
					s.spike(SHELL, a[0], a[1], a[2], b[0], b[1], b[2], 0.045F, s.fine(6, 4, 3));
				}
			}

			// Under it.
			s.when(PLATED + PLATES + i).tile(CreaturesTiles.CRAB_SOFT).tint(0xD49C88, 0x8E5850).solid();
			s.surface(s.fine(5, 3, 2), s.fine(4, 3, 1), 1.0F, 1.0F, (u, v, out) -> dome(middle - half + u * half * 2.0F, Mth.lerp(v, v0, v1), seed, 0.018F, out));
			s.tile(CreaturesTiles.GLOW_CRACK).glow(CRACKS, 0xFF8A34).wave(i * 0.17F, 0.3F);
			s.surface(s.fine(5, 3, 2), s.fine(4, 3, 1), 1.0F, 1.0F, (u, v, out) -> dome(middle - half + u * half * 2.0F, Mth.lerp(v, v0, v1), seed, 0.027F, out));
			s.when(0).solid();
		}
	}

	// --- Its life -----------------------------------------------------------------------------------------------------

	private void claws(float lx, float ly, float lz, float lo, float rx, float ry, float rz, float ro) {
		float[] g = this.goal;
		g[0] = lx;
		g[1] = ly;
		g[2] = lz;
		g[3] = lo;
		g[4] = rx;
		g[5] = ry;
		g[6] = rz;
		g[7] = ro;
	}

	@Override
	void pose(ActorView a) {
		float t = this.t;
		float dt = this.dt;
		int state = a.state();
		boolean lives = !this.dead;
		this.folds = this.to(this.folds, lives && (state & ROCK) != 0, 2.6F, 3.4F);
		this.bare = this.to(this.bare, lives && (state & BARE) != 0, 5.0F, 3.0F);
		this.under = this.to(this.under, (state & UNDER) != 0 || this.does("dig"), 2.0F, 7.0F);
		this.sidles = this.to(this.sidles, (state & SIDLES) != 0 && this.speed > 0.15F, 3.0F, 3.0F);
		this.sag = this.to(this.sag, lives && (this.does("stagger") || this.does("open") || this.does("stunned")), 6.0F, 3.0F);
		this.eats = this.to(this.eats, lives && this.does("eat"), 3.0F, 3.0F);
		this.waves = this.to(this.waves, lives && this.does("wave"), 4.0F, 3.0F);
		this.spit = this.to(this.spit, this.does("windup.spit"), 2.0F, 6.0F);
		this.angry = this.to(this.angry, lives && (this.act.startsWith("windup") || this.act.startsWith("strike") || a.flag(1) || a.flag(2)), 4.0F, 1.0F);
		// Over it goes with a swing, beyond, and back a little.
		boolean turned = (state & OVER) != 0 || this.does("turned") || this.dead;
		float push = ((turned ? 1.0F : 0.0F) - this.over) * 60.0F - this.flip * 8.5F;
		this.flip += push * dt;
		this.over = this.begun ? this.over + this.flip * dt : turned ? 1.0F : 0.0F;
		float over = this.over;

		this.strikes(a);

		Feet feet = this.feet;
		feet.stride = 0.5F + Math.min(0.55F, this.speed * 0.16F);
		feet.duty = 0.56F;
		feet.lift = 0.15F;
		feet.slack = 0.13F;
		feet.quick = 4.4F;
		feet.together = 3;
		float quarter = this.sidles * 82.0F * (this.seed % 2 == 0 ? 1.0F : -1.0F);
		feet.step(this, 1.0F + this.sag * 0.12F, 1.0F);
		float gait = feet.phase() * Mth.TWO_PI;
		float walks = Math.min(1.0F, this.speed);

		// The body hangs low between its knees.
		Bones b = this.bones;
		float fold = this.folds;
		float breath = sin(t * 1.6F) * 0.012F;
		float lift = 0.46F + breath + Math.abs(sin(gait * 2.0F)) * 0.03F * walks - this.sag * 0.12F + this.rear * 0.16F + feet.ground() * 0.8F;
		lift = Mth.lerp(fold, lift, 0.0F);
		lift = Mth.lerp(Mth.clamp(over, 0.0F, 1.0F), lift, 0.62F) + Mth.sin(Mth.clamp(over, 0.0F, 1.0F) * Mth.PI) * 0.45F;
		lift -= this.under * 1.6F;
		b.one(BODY, this.hitX * this.hit * 0.12F * (1.0F - fold) + sin(this.age * 40.0F) * this.under * (1.0F - this.under) * 0.12F, lift, this.lean * 0.2F + this.hitZ * this.hit * 0.12F * (1.0F - fold));
		b.yaw(BODY, sin(gait) * 3.0F * walks + quarter);
		b.pitch(BODY, (-4.0F - this.rear * 20.0F + this.lean * 9.0F + this.sag * 9.0F + this.eats * 7.0F + sin(t * 1.1F) * 1.0F + this.hitZ * this.hit * 10.0F) * (1.0F - fold) * (1.0F - over));
		b.roll(BODY, sin(gait + 1.0F) * 3.0F * walks - this.hitX * this.hit * 10.0F * (1.0F - fold) + this.sag * sin(t * 7.0F) * 3.0F + over * (this.seed % 2 == 0 ? 180.0F : -180.0F) + (over > 0.6F && lives ? sin(t * 7.3F) * 7.0F : 0.0F));
		b.child(BODY, SHELL, 0.0F, 0.0F, 0.0F);
		b.pitch(SHELL, (3.0F + sin(gait * 2.0F) * 1.2F * walks) * (1.0F - fold));
		b.child(BODY, SOFT, 0.0F, 0.02F + 0.1F * fold, Mth.lerp(fold, -0.52F, -0.05F));
		b.pitch(SOFT, 12.0F + sin(t * 1.6F) * 3.0F);
		float shrink = 1.0F - fold * 0.35F;
		b.scale(SOFT, shrink, shrink, shrink * (1.0F + sin(t * 1.6F) * 0.03F));

		this.face(t, fold);
		this.arms(fold, over);
		this.legs(fold, over, lives);

		// Which plates it still has, and its light.
		int groups = 1;

		for (int i = 0; i < PLATES; i++) {
			groups |= 1 << ((state & PLATE << i) == 0 ? PLATED + i : PLATED + PLATES + i);
		}

		Hide.Look look = this.look;
		look.groups = groups;
		float dim = (1.0F - this.down * 0.95F) * (1.0F - fold);
		look.bright[JOINTS] = Math.max(this.bare, this.mother ? this.sag * 0.6F : Math.max(0.0F, over) * 0.55F) * dim;
		look.deep[JOINTS] = 0.55F;
		look.rate[JOINTS] = 1.1F;
		look.bright[EYES] = (0.45F + this.angry * 0.5F) * dim;
		look.bright[CRACKS] = (0.55F + this.bare * 0.45F) * (1.0F - this.down);
		look.deep[CRACKS] = 0.6F;
		look.rate[CRACKS] = 0.5F + this.angry * 0.5F;
		look.bright[THROAT] = this.spit * dim;
		look.deep[THROAT] = 0.3F;
		look.rate[THROAT] = 3.0F;
	}

	private void strikes(ActorView a) {
		float w = smooth(this.wind(a, this.mother ? 26.0F : 18.0F));
		float t = this.t;
		float rear = this.waves * 0.5F;
		float lean = 0.0F;
		float rate = 9.0F;
		// At rest: held before its mouth, weaving a little.
		this.claws(0.6F, 0.02F + sin(t * 1.3F) * 0.03F, 0.92F, 0.12F + 0.1F * this.now(3, 4.0F, 0.6F), -0.55F, 0.0F + sin(t * 1.3F + 1.2F) * 0.03F, 0.9F, 0.12F + 0.12F * this.now(4, 3.0F, 0.5F));

		switch (this.act) {
			case "windup.slam", "windup.burst" -> {
				rear = w;
				float shake = w > 0.7F ? sin(this.age * 38.0F) * 0.02F : 0.0F;
				this.claws(0.6F, 0.05F + w * 1.05F + shake, 0.72F - w * 0.1F, 0.6F * w, -0.6F, 0.05F + w * 0.98F - shake, 0.72F - w * 0.1F, 0.6F * w);
			}
			case "strike.slam", "strike.burst" -> {
				lean = 1.0F - ramp(this.age, 0.25F, 0.7F);
				rate = 26.0F;
				this.claws(0.42F, -0.4F, 1.16F, 0.0F, -0.42F, -0.4F, 1.12F, 0.0F);
			}
			case "windup.snap" -> {
				lean = -0.4F * w;
				this.claws(0.86F, 0.24F, 0.5F - w * 0.2F, 0.2F + w * 0.9F, -0.5F, 0.0F, 0.86F, 0.2F);
			}
			case "strike.snap" -> {
				boolean out = this.age < 0.22F;
				lean = out ? 0.8F : 0.0F;
				rate = out ? 30.0F : 8.0F;
				this.claws(out ? 0.16F : 0.6F, 0.02F, out ? 1.42F : 0.9F, this.age < 0.08F ? 1.0F : 0.0F, -0.55F, 0.0F, 0.8F, 0.1F);
			}
			case "windup.sweep" -> {
				lean = -0.2F * w;
				this.claws(1.12F, 0.1F, 0.1F + (1.0F - w) * 0.8F, 0.5F * w, -0.62F, 0.12F, 0.72F, 0.1F);
			}
			case "strike.sweep" -> {
				float s = ramp(this.age, 0.0F, 0.34F);
				rate = 30.0F;
				float ang = Mth.lerp(s, 88.0F, -46.0F) * Mth.DEG_TO_RAD;
				lean = 0.4F * (1.0F - ramp(this.age, 0.4F, 0.8F));
				this.claws(sin(ang) * 1.2F, -0.1F, Mth.cos(ang) * 1.2F, 0.35F, -0.8F, 0.05F, 0.4F, 0.1F);
			}
			case "windup.charge", "strike.charge", "charge" -> {
				lean = 0.5F;
				float scrape = this.act.startsWith("windup") ? sin(this.age * 16.0F) * 0.14F : 0.0F;
				this.claws(0.4F, 0.06F, 1.06F + scrape, 0.0F, -0.4F, 0.06F, 1.06F - scrape, 0.0F);
			}
			case "windup.spit", "strike.spit" -> {
				rear = this.act.startsWith("windup") ? 0.45F * w : 0.1F;
				rate = this.act.startsWith("windup") ? 9.0F : 22.0F;
				this.claws(0.92F, 0.2F, 0.62F, 0.4F, -0.9F, 0.2F, 0.62F, 0.4F);
			}
			case "stagger", "open", "stunned" -> this.claws(0.72F, -0.36F, 0.88F, 0.3F, -0.72F, -0.36F, 0.84F, 0.3F);
			case "wave" -> this.claws(0.8F, 0.55F + sin(t * 5.0F) * 0.2F, 0.66F, 0.5F + 0.4F * sin(t * 10.0F), -0.8F, 0.55F - sin(t * 5.0F) * 0.2F, 0.66F, 0.5F - 0.4F * sin(t * 10.0F));
			case "eat" -> this.claws(0.24F + sin(t * 3.0F) * 0.08F, -0.2F + sin(t * 3.0F) * 0.16F, 0.92F, 0.2F, -0.24F + sin(t * 3.0F) * 0.08F, -0.2F - sin(t * 3.0F) * 0.16F, 0.92F, 0.2F);
			default -> {
			}
		}

		this.rear = ease(this.rear, rear, this.dt * rate);
		this.lean = ease(this.lean, lean, this.dt * rate);

		for (int i = 0; i < 8; i++) {
			this.claw[i] = this.begun ? ease(this.claw[i], this.goal[i], this.dt * rate * (i % 4 == 3 ? 1.6F : 1.0F)) : this.goal[i];
		}
	}

	private void face(float t, float fold) {
		Bones b = this.bones;

		for (int i = 0; i < 2; i++) {
			float s = i == 0 ? 1.0F : -1.0F;
			float duck = Math.max(fold, Math.max(this.hit, this.now(10 + i, 5.0F, 0.4F) * 0.6F));
			b.child(BODY, EYE + i, s * 0.17F, 0.1F - fold * 0.16F, Mth.lerp(fold, 0.6F, 0.3F));
			b.yaw(EYE + i, s * (16.0F + sin(t * 0.9F + i * 2.0F) * 10.0F));
			b.pitch(EYE + i, -62.0F + duck * 58.0F + sin(t * 0.7F + i) * 6.0F + this.sag * 40.0F * (0.8F + 0.2F * sin(t * 8.0F + i)));

			for (int k = 0; k < 2; k++) {
				int part = MOUTH + i * 2 + k;
				float chew = sin(t * (3.2F + this.angry * 4.0F + this.eats * 5.0F) + k * 1.7F + i * 0.5F);
				b.child(BODY, part, s * (0.115F - k * 0.03F), -0.07F - k * 0.07F, Mth.lerp(fold, 0.585F, 0.4F));
				b.yaw(part, s * (12.0F + chew * 12.0F + this.spit * 34.0F + this.angry * 6.0F));
				b.pitch(part, 30.0F + k * 16.0F - this.spit * 14.0F);
				b.roll(part, s * 40.0F);
			}
		}
	}

	private void arms(float fold, float over) {
		Bones b = this.bones;
		float[] p = new float[3];
		float[] q = new float[3];
		float swing = Mth.clamp(over, 0.0F, 1.0F);

		for (int i = 0; i < 2; i++) {
			float s = i == 0 ? 1.0F : -1.0F;
			int bone = CLAW + i * CLAWS;
			float gx = this.claw[i * 4];
			float gy = this.claw[i * 4 + 1];
			float gz = this.claw[i * 4 + 2];

			if (swing > 0.0F) {
				// On its back they grope for the ground beside it.
				gx = Mth.lerp(swing, gx, s * (0.86F + 0.12F * sin(this.t * 6.0F + i * 2.0F)) * (1.0F - this.down * 0.4F));
				gy = Mth.lerp(swing, gy, -0.42F + (this.dead ? 0.0F : 0.24F * sin(this.t * 5.0F + i * 1.3F)));
				gz = Mth.lerp(swing, gz, 0.6F);
			}

			if (fold > 0.0F) {
				gx = Mth.lerp(fold, gx, s * 0.2F);
				gy = Mth.lerp(fold, gy, 0.16F);
				gz = Mth.lerp(fold, gz, 0.2F);
			}

			float k = 1.0F - fold * 0.62F;
			b.point(BODY, s * 0.36F * (1.0F - fold * 0.4F), -0.06F + fold * 0.16F, 0.42F * (1.0F - fold * 0.8F), p);
			// (The hand's middle is the goal, not the wrist.)
			b.point(BODY, gx - s * 0.02F, gy, gz - 0.3F * k, q);
			float bx = p[0];
			float by = p[1];
			float bz = p[2];
			b.point(BODY, 0.0F, 0.0F, 0.0F, p);
			float ox = p[0];
			float oy = p[1];
			float oz = p[2];
			b.point(BODY, s, 0.55F, 0.1F, p);
			b.limb(bone, bx, by, bz, q[0], q[1], q[2], p[0] - ox, p[1] - oy, p[2] - oz, UPPER * k, FORE * k);
			b.point(bone + 1, 0.0F, 0.0F, FORE * k, p);
			b.point(BODY, gx * 0.72F, gy - 0.02F, gz + 0.5F, q);
			b.point(BODY, 0.0F, 1.0F, 0.0F, this.up);
			b.aim(bone + 2, p[0], p[1], p[2], q[0], q[1], q[2], this.up[0] - ox, this.up[1] - oy, this.up[2] - oz);
			b.roll(bone + 2, s * 18.0F);

			if (k < 1.0F) {
				b.scale(bone, k, k, k);
				b.scale(bone + 1, k, k, k);
				b.scale(bone + 2, k, k, k);
			}

			b.child(bone + 2, bone + 3, 0.0F, 0.13F * (i == 0 ? 1.0F : 0.78F), 0.36F);
			b.pitch(bone + 3, 4.0F - this.claw[i * 4 + 3] * 48.0F);
		}
	}

	private final float[] up = new float[3];

	private void legs(float fold, float over, boolean lives) {
		Bones b = this.bones;
		Feet f = this.feet;
		float[] p = new float[3];
		float[] q = new float[3];
		float swing = Mth.clamp(over, 0.0F, 1.0F);
		b.point(BODY, 0.0F, 0.0F, 0.0F, p);
		float ox = p[0];
		float oy = p[1];
		float oz = p[2];

		for (int i = 0; i < LEGS; i++) {
			float s = i % 2 == 0 ? 1.0F : -1.0F;
			int bone = LEG + i * 3;
			b.point(BODY, ROOT_X[i] * (1.0F - fold * 0.5F), -0.08F + fold * 0.18F, ROOT_Z[i] * (1.0F - fold * 0.5F), p);
			float rx = p[0];
			float ry = p[1];
			float rz = p[2];
			float x = f.ox[i];
			float y = f.oy[i];
			float z = f.oz[i];

			if (this.sidles > 0.0F) {
				// (The feet belong to the turned body.)
				float r = this.sidles * 82.0F * (this.seed % 2 == 0 ? 1.0F : -1.0F) * Mth.DEG_TO_RAD;
				float c = Mth.cos(r);
				float n = Mth.sin(r);
				float dx = x - HOME_X[i];
				float dz = z - HOME_Z[i];
				x = HOME_X[i] * c + HOME_Z[i] * n + dx;
				z = -HOME_X[i] * n + HOME_Z[i] * c + dz;
			}

			if (swing > 0.0F) {
				// They kick in the air, or curl up for good.
				float kick = lives ? sin(this.t * 8.0F + i * 1.9F) : 0.0F;
				float far = lives ? 1.55F : 0.75F;
				b.point(BODY, ROOT_X[i] * far + s * 0.1F * kick, -0.62F - 0.1F * kick, ROOT_Z[i] * far + 0.12F * kick, q);
				x = Mth.lerp(swing, x, q[0]);
				y = Mth.lerp(swing, y, q[1]);
				z = Mth.lerp(swing, z, q[2]);
			}

			if (fold > 0.0F) {
				b.point(BODY, ROOT_X[i] * 0.7F, 0.1F, ROOT_Z[i] * 0.7F, q);
				x = Mth.lerp(fold, x, q[0]);
				y = Mth.lerp(fold, y, q[1]);
				z = Mth.lerp(fold, z, q[2]);
			}

			if (this.under > 0.0F) {
				y -= this.under * 1.6F;
				x *= 1.0F - this.under * 0.35F;
				z *= 1.0F - this.under * 0.35F;
			}

			float k = 1.0F - fold * 0.62F;
			// Knees high over the body's rim, turned outwards.
			float hx = rx - ox;
			float hz = rz - oz;
			float l = Math.max(0.1F, Mth.sqrt(hx * hx + hz * hz));
			b.point(BODY, 0.0F, 1.0F, 0.0F, this.up);
			float out = 0.55F;
			float upX = this.up[0] - ox;
			float upY = this.up[1] - oy;
			float upZ = this.up[2] - oz;
			b.limb(bone, rx, ry, rz, x - hx / l * 0.05F, y + upY * TIP * k * 0.9F, z - hz / l * 0.05F, upX + hx / l * out, upY, upZ + hz / l * out, THIGH * k, SHIN * k);
			b.point(bone + 1, 0.0F, 0.0F, SHIN * k, p);
			b.aim(bone + 2, p[0], p[1], p[2], x, y, z, hx, 0.4F, hz);

			if (k < 1.0F) {
				b.scale(bone, k, k, k);
				b.scale(bone + 1, k, k, k);
				b.scale(bone + 2, k, k, k);
			}
		}
	}
}
