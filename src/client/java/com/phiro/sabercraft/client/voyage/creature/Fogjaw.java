package com.phiro.sabercraft.client.voyage.creature;

import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.CreaturesTiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.voyage.Actor;

/**
 * Phase 34: a fogjaw: the shoulders of a wolf, the smooth body and the paddles of a seal, a mane of
 * fin rays that rises with its temper, gills that glow when it breathes the fog. It trots, bounds
 * and stalks on the ground; in deep fog (bit 1 of its state) it leaves the ground and swims.
 *
 * <p>Acts: windup.lunge, strike.lunge, windup.snap, strike.snap, howl, stalk, sniff, eat, sleep,
 * wake, shake, stagger, dead. {@code oldtooth} is the same beast, old, huge and scarred, with
 * windup/strike of sweep, pounce and roar besides.
 */
final class Fogjaw extends Beast {
	/** Bits of the actor's state. */
	static final int SWIMS = 1;
	/** (The old one's: the net it has worn for years is gone.) */
	static final int FREE = 2;

	private static final int CHEST = 0;
	private static final int WAIST = 1;
	private static final int HIP = 2;
	private static final int TAIL = 3;
	private static final int TAILS = 5;
	private static final int NECK = TAIL + TAILS;
	private static final int HEAD = NECK + 2;
	private static final int JAW = HEAD + 1;
	private static final int EAR = JAW + 1;
	private static final int MANE = EAR + 2;
	private static final int MANES = 6;
	private static final int LEG = MANE + MANES;
	private static final int COUNT = LEG + 4 * 3;

	private static final float[] HOME_X = {0.24F, -0.24F, 0.2F, -0.2F};
	private static final float[] HOME_Z = {0.42F, 0.42F, -0.5F, -0.5F};
	private static final float[] WALK = {0.25F, 0.75F, 0.0F, 0.5F};
	private static final float[] BOUND = {0.5F, 0.62F, 0.0F, 0.1F};

	private static final int GILLS = 0;
	private static final int VEINS = 1;
	private static final int EYES = 2;
	/** The shine of the eyes, all one sees of it in thick fog. */
	private static final int SHINE = 3;
	private static final int THROAT = 3;

	private static final int OPEN = 2;
	private static final int SHUT = 3;

	private static Hide[] hides;
	private static Hide old;

	private final boolean elder;
	private final float[] homeX = HOME_X.clone();
	private final float[] homeZ = HOME_Z.clone();
	private final Feet feet = new Feet(this.homeX, this.homeZ, WALK.clone());
	private final float[] lag = new float[8];
	private float swims;
	private float runs;
	private float stalks;
	private float sleeps;
	/** On its haunches, waiting. */
	private float sits;
	private float howls;
	private float eats;
	private float shakes;
	private float angry;
	private float gape;
	private float crouch;
	private float leap;
	private float rear;
	private float side;
	private float mane;
	private float head;
	private float headUp;
	private float bend;
	private float swim;
	private float pulse;
	private float snapped;
	private float sag;
	/** The old one's net, as long as it hangs on it (or falls); how much it hinders it (1..0); what it does against it. */
	@Nullable
	private Snare net;
	private float bound;
	private float tugs;
	/** Where its weight lies: + on its left feet; how much of it the caught foreleg carries. */
	private float weight;
	private float lame;

	Fogjaw(ActorView a) {
		super(a, COUNT);
		this.elder = a.model.equals("oldtooth");
		this.size = this.elder ? 2.55F : 1.0F;

		if (this.elder) {
			this.net = new Snare(NECK, CHEST, WAIST, HIP, LEG + 1);

			if (old == null) {
				old = make(0x9AA2A2, 0xE4E2D4, 0x4A5A62, true);
			}
		} else if (hides == null) {
			hides = new Hide[] {make(0x6A8A98, 0xF2FAF4, 0x2F5866, false), make(0x7F8E74, 0xF6F4DE, 0x456252, false), make(0x7C7C98, 0xF4ECF2, 0x44486E, false)};
		}
	}

	@Override
	Hide hide() {
		return this.elder ? old : hides[this.seed % hides.length];
	}

	@Override
	float lightAt() {
		return 0.6F;
	}

	// --- Its skin -----------------------------------------------------------------------------------------------------

	private static Hide make(int back, int belly, int fin, boolean elder) {
		int hide = elder ? CreaturesTiles.JAW_SCAR : CreaturesTiles.JAW_HIDE;
		int skin = elder ? CreaturesTiles.FIN_TORN : CreaturesTiles.FIN;
		return Sculptor.make(s -> {
			int n = s.fine(12, 8, 5);
			s.tile(hide).tint(back, belly).solid();
			Sculptor.Tube body = s.tube(n, 0.8F).tip(TAIL + 4, 0.0F, 0.0F, -0.16F);

			for (int i = TAILS - 1; i >= 0; i--) {
				float r = 0.135F - i * 0.024F;

				if (s.mid() || i % 2 == 0) {
					body.ring(TAIL + i, 0.0F, 0.0F, 0.0F, r * 0.85F, r * 1.1F, r * 1.05F, 0.96F);
				}
			}

			body.ring(HIP, 0.0F, -0.01F, -0.04F, 0.165F, 0.18F, 0.18F).ring(HIP, 0.0F, -0.02F, 0.14F, 0.19F, 0.2F, 0.2F);

			if (s.mid()) {
				body.ring(WAIST, 0.0F, 0.0F, -0.08F, 0.175F, 0.2F, 0.17F, 1.02F);
			}

			body.ring(WAIST, 0.0F, 0.0F, 0.1F, 0.2F, 0.22F, 0.21F).ring(CHEST, 0.0F, 0.0F, -0.08F, 0.24F, 0.26F, 0.3F).ring(CHEST, 0.0F, 0.0F, 0.12F, 0.255F, 0.285F, 0.33F)
					.ring(CHEST, 0.0F, 0.01F, 0.28F, 0.215F, 0.245F, 0.27F, 0.97F).ring(NECK, 0.0F, 0.0F, 0.06F, 0.165F, 0.19F, 0.19F, 0.96F);

			if (s.mid()) {
				body.ring(NECK, 0.0F, 0.0F, 0.18F, 0.148F, 0.17F, 0.17F);
			}

			body.ring(NECK + 1, 0.0F, 0.0F, 0.08F, 0.138F, 0.155F, 0.15F, 0.97F).ring(HEAD, 0.0F, 0.0F, -0.05F, 0.13F, 0.14F, 0.125F).ring(HEAD, 0.0F, -0.01F, 0.05F, 0.1F, 0.08F, 0.105F, 0.9F)
					.tip(HEAD, 0.0F, -0.045F, 0.13F).done();
			skull(s, hide, back, belly, fin, elder);
			mane(s, skin, back, fin, elder);

			for (int i = 0; i < 4; i++) {
				leg(s, LEG + i * 3, i % 2 == 0 ? 1.0F : -1.0F, i < 2, hide, skin, back, belly, fin);
			}

			// The blade of its tail: high over, deep under the last bones.
			s.tile(skin).tint(fin, elder ? 0x8C8F88 : 0x6FA6A8).glass(0.86F);
			s.fin(1).ray(TAIL + 1, 0.0F, 0.1F, 0.0F, TAIL + 2, 0.0F, 0.2F, 0.02F).ray(TAIL + 2, 0.0F, 0.08F, 0.0F, TAIL + 3, 0.0F, 0.3F, 0.0F).ray(TAIL + 3, 0.0F, 0.06F, 0.0F, TAIL + 4, 0.0F, 0.36F, -0.02F)
					.ray(TAIL + 4, 0.0F, 0.03F, 0.0F, TAIL + 4, 0.0F, 0.38F, -0.26F).ray(TAIL + 4, 0.0F, 0.0F, -0.12F, TAIL + 4, 0.0F, 0.05F, -0.36F).done();
			s.fin(1).ray(TAIL + 4, 0.0F, 0.0F, -0.12F, TAIL + 4, 0.0F, 0.05F, -0.36F).ray(TAIL + 4, 0.0F, -0.03F, 0.0F, TAIL + 4, 0.0F, -0.28F, -0.24F)
					.ray(TAIL + 3, 0.0F, -0.05F, 0.0F, TAIL + 4, 0.0F, -0.26F, -0.02F).ray(TAIL + 2, 0.0F, -0.07F, 0.0F, TAIL + 3, 0.0F, -0.18F, 0.0F).done();

			if (s.mid()) {
				s.tile(CreaturesTiles.GLOW_VEIN).glow(VEINS, elder ? 0xE8C27A : 0x6FE8DC, 0.8F).both(true).wave(0.0F, 0.25F);
				s.fin(1).ray(TAIL + 2, 0.004F, 0.08F, 0.0F, TAIL + 3, 0.004F, 0.27F, 0.0F).ray(TAIL + 3, 0.004F, 0.06F, 0.0F, TAIL + 4, 0.004F, 0.32F, -0.02F)
						.ray(TAIL + 4, 0.004F, 0.03F, 0.0F, TAIL + 4, 0.004F, 0.33F, -0.24F).ray(TAIL + 4, 0.004F, 0.0F, -0.12F, TAIL + 4, 0.004F, 0.04F, -0.32F).done();
				// Dots along its flanks.
				s.tile(CreaturesTiles.GLOW_DOTS).glow(VEINS, elder ? 0xE8C27A : 0x6FE8DC, 0.9F).wave(0.0F, 0.6F);
				body.stripes(84.0F, 106.0F, 0.008F, 0.6F, 2, body.rings() - 5);
			}

			if (elder) {
				relics(s);
			}
		});
	}

	private static void skull(Sculptor s, int hide, int back, int belly, int fin, boolean elder) {
		int n = s.fine(10, 7, 5);
		s.tile(hide).tint(back, Sculptor.mix(back, belly, 0.45F)).solid();
		// Skull, brow, the long muzzle: flat underneath.
		Sculptor.Tube skull = s.tube(n, 0.5F).ring(HEAD, 0.0F, 0.0F, -0.1F, 0.1F, 0.1F, 0.08F, 0.92F).ring(HEAD, 0.0F, 0.005F, 0.0F, 0.138F, 0.135F, 0.075F).ring(HEAD, 0.0F, 0.0F, 0.1F, 0.128F, 0.125F, 0.055F);

		if (s.mid()) {
			skull.ring(HEAD, 0.0F, -0.005F, 0.17F, 0.096F, 0.09F, 0.045F, 0.96F);
		}

		skull.ring(HEAD, 0.0F, -0.01F, 0.26F, 0.078F, 0.066F, 0.04F).ring(HEAD, 0.0F, -0.015F, 0.4F, 0.066F, 0.056F, 0.036F, 0.96F).ring(HEAD, 0.0F, -0.015F, 0.47F, 0.06F, 0.054F, 0.034F, 0.7F)
				.ring(HEAD, 0.0F, -0.02F, 0.505F, 0.034F, 0.03F, 0.02F, 0.4F).done().caps(false, true);
		// Under the muzzle: the palate.
		s.tile(CreaturesTiles.MAW).tint(0xFFFFFF);
		skull.stripe(128.0F, 232.0F, 0.002F, 0.3F, 2, skull.rings() - 2);
		s.tile(hide).tint(Sculptor.mix(back, belly, 0.5F), belly);
		Sculptor.Tube jaw = s.tube(n, 0.5F).ring(JAW, 0.0F, 0.0F, -0.05F, 0.085F, 0.03F, 0.075F, 0.9F).ring(JAW, 0.0F, 0.0F, 0.06F, 0.108F, 0.03F, 0.07F).ring(JAW, 0.0F, 0.0F, 0.2F, 0.07F, 0.024F, 0.056F)
				.ring(JAW, 0.0F, 0.004F, 0.36F, 0.056F, 0.02F, 0.045F, 0.96F).ring(JAW, 0.0F, 0.01F, 0.44F, 0.03F, 0.014F, 0.028F, 0.8F).done().caps(true, true);
		s.tile(CreaturesTiles.MAW).tint(0xFFE6E6);
		jaw.stripe(-64.0F, 64.0F, 0.002F, 0.3F, 1, jaw.rings() - 2);

		if (s.near()) {
			// The tongue.
			s.tint(0xFFC0C4);
			s.tube(5, 0.2F).ring(JAW, 0.0F, 0.036F, 0.02F, 0.045F, 0.012F, 0.01F).ring(JAW, 0.0F, 0.04F, 0.18F, 0.036F, 0.012F, 0.01F).ring(JAW, 0.0F, 0.036F, 0.3F, 0.02F, 0.008F, 0.008F).tip(JAW, 0.0F, 0.032F, 0.34F).done();
		}

		// Teeth.
		s.tile(CreaturesTiles.TOOTH).tint(0xFFFFFF, elder ? 0xC8B488 : 0xE8DCC0);
		int teeth = s.fine(7, 4, 0);

		for (int side = 1; side >= -1; side -= 2) {
			for (int i = 0; i < teeth; i++) {
				float k = i / (float) (teeth - 1);
				float z = 0.17F + k * 0.28F;
				float x = side * Mth.lerp(k, 0.082F, 0.05F);
				boolean fang = i == teeth - 2;
				float l = (fang ? 0.105F : 0.034F + 0.022F * Sculptor.hash(i, 5)) * (elder ? 1.15F : 1.0F);

				if (elder && fang && side < 0) {
					l = 0.035F;
				}

				s.spike(HEAD, x, -0.032F, z, x * 1.05F, -0.032F - l, z + 0.012F, fang ? 0.014F : 0.011F, s.fine(4, 3, 3));

				if (s.near()) {
					s.spike(JAW, x * 0.86F, 0.01F, z - 0.03F, x * 0.9F, 0.01F + l * (fang ? 0.72F : 0.85F), z - 0.02F, 0.01F, 3);
				}
			}

			if (!elder || side > 0) {
				s.when(OPEN).tile(PeopleTiles.GLOW_SOFT).glow(SHINE, elder ? 0xFFD070 : 0xE8F08C).both(true).wave(0.0F, 0.0F);
				s.picture(HEAD, side * 0.15F, 0.06F, 0.15F, side, 0.1F, 0.8F, 0.095F, 0.095F).when(0).both(false);
			}

			if (s.mid()) {
				// The eye under its brow.
				s.plain().tint(0x101416).solid().ball(HEAD, side * 0.1F, 0.055F, 0.095F, 0.026F, 0.028F, 0.034F, s.fine(7, 5, 4), s.fine(4, 3, 3));
				boolean blind = elder && side < 0;
				s.when(SHUT).tile(hide).tint(Sculptor.shade(back | 0xFF000000, 0.7F)).ball(HEAD, side * 0.101F, 0.055F, 0.096F, 0.028F, 0.03F, 0.036F, s.fine(7, 5, 4), s.fine(4, 3, 3));
				s.when(OPEN).tile(blind ? CreaturesTiles.EYE_BLIND : CreaturesTiles.EYE_JAW).tint(0xFFFFFF).picture(HEAD, side * 0.125F, 0.058F, 0.112F, side, 0.12F, 0.62F, 0.021F, 0.022F);

				if (!blind) {
					s.tile(PeopleTiles.GLOW_SOFT).glow(EYES, 0xFFE884, 0.75F).both(false).picture(HEAD, side * 0.134F, 0.058F, 0.12F, side, 0.1F, 0.8F, 0.05F, 0.05F);
				}

				s.when(0);

				s.tile(hide).tint(Sculptor.shade(back | 0xFF000000, 0.78F)).solid().both(true);
				s.tube(5, 0.3F).arc(70.0F).ring(HEAD, side * 0.098F, 0.062F, 0.03F, 0.036F, 0.034F, 0.02F).ring(HEAD, side * 0.106F, 0.06F, 0.09F, 0.04F, 0.034F, 0.02F).ring(HEAD, side * 0.092F, 0.052F, 0.15F, 0.03F, 0.02F, 0.02F).done();
				s.both(false);

				// Three gills on its neck, light behind them.
				for (int i = 0; i < 3; i++) {
					s.tile(CreaturesTiles.GLOW_LINE).glow(GILLS, elder ? 0xFFB45A : 0x5CF0E0).wave(i * 0.16F, 0.0F);
					float z = 0.02F + i * 0.075F;
					float r = 0.152F - i * 0.004F;
					s.picture(NECK, side * (r + 0.012F), -0.01F, z + 0.01F, side, 0.0F, 0.12F, side * 0.05F, 0.35F, 1.0F, 0.075F, 0.03F);
				}

				s.solid();
			}

			if (s.near()) {
				// Whiskers, stiff as wires.
				s.plain().tint(0xE8E4D8, 0x8A8A84).solid();

				for (int i = 0; i < 4; i++) {
					float z = 0.36F + i * 0.028F;
					s.spike(HEAD, side * 0.058F, -0.012F + (i % 2) * 0.014F, z, side * (0.24F - i * 0.02F), -0.05F + i * 0.02F, z - 0.05F + i * 0.02F, 0.0035F, 3);
				}
			}

			// The ears: fins.
			int ear = EAR + (side > 0 ? 0 : 1);
			s.tile(elder ? CreaturesTiles.FIN_TORN : CreaturesTiles.FIN).tint(fin, elder ? 0x9A8F84 : 0x7FB2B0).glass(0.92F);
			s.fin(1).ray(ear, 0.0F, 0.0F, 0.06F, 0.0F, 0.08F, 0.08F).ray(ear, 0.0F, 0.0F, 0.03F, 0.0F, 0.2F, 0.02F).ray(ear, 0.0F, 0.0F, -0.02F, 0.0F, 0.24F, -0.1F).ray(ear, 0.0F, 0.0F, -0.06F, 0.0F, 0.14F, -0.2F)
					.ray(ear, 0.0F, 0.0F, -0.08F, 0.0F, 0.02F, -0.2F).done();
			s.solid();
		}
	}

	/** Rays along its back with skin between them: from its nape to its hips. */
	private static void mane(Sculptor s, int skin, int back, int fin, boolean elder) {
		float[] high = {0.17F, 0.27F, 0.34F, 0.31F, 0.24F, 0.14F};
		s.tile(skin).tint(fin, elder ? 0x9A8F84 : 0x7FB2B0).glass(0.84F);
		Sculptor.Fin f = s.fin(1);

		for (int i = 0; i < MANES; i++) {
			f.ray(MANE + i, 0.0F, -0.02F, 0.0F, 0.0F, high[i], 0.0F);
		}

		f.done(1.6F);

		if (s.mid()) {
			s.tile(CreaturesTiles.SHIN).tint(Sculptor.shade(back | 0xFF000000, 0.75F)).solid();

			for (int i = 0; i < MANES; i++) {
				float k = elder && i == 3 ? 0.55F : 1.0F;
				s.spike(MANE + i, 0.0F, -0.03F, 0.0F, 0.0F, (high[i] + 0.05F) * k, 0.0F, 0.014F, 3);
			}
		}
	}

	/** Strong short legs that end in paddles with claws. */
	private static void leg(Sculptor s, int bone, float side, boolean fore, int hide, int skin, int back, int belly, int fin) {
		int n = s.fine(8, 5, 4);
		int low = Sculptor.mix(back, belly, 0.35F);
		s.tile(hide).tint(back, low).solid();
		float a = fore ? 0.34F : 0.31F;
		float c = fore ? 0.33F : 0.32F;
		float r = fore ? 1.0F : 1.08F;
		s.tube(n, 0.5F).ring(bone, 0.0F, 0.0F, -0.1F, 0.06F * r, 0.07F * r, 0.07F * r).ring(bone, 0.0F, 0.0F, 0.0F, 0.1F * r, 0.12F * r, 0.12F * r).ring(bone, 0.0F, 0.0F, a * 0.45F, 0.086F * r, 0.1F * r, 0.095F * r)
				.ring(bone, 0.0F, 0.0F, a * 0.92F, 0.058F, 0.062F, 0.062F, 0.96F).ring(bone + 1, 0.0F, 0.0F, 0.05F, 0.054F, 0.06F, 0.056F, 0.98F).ring(bone + 1, 0.0F, 0.0F, c * 0.5F, 0.046F, 0.05F, 0.046F, 0.94F)
				.ring(bone + 1, 0.0F, 0.0F, c * 0.97F, 0.036F, 0.038F, 0.036F, 0.9F).ring(bone + 2, 0.0F, 0.0F, 0.012F, 0.036F, 0.03F, 0.034F, 0.88F).ring(bone + 2, 0.0F, 0.0F, 0.06F, 0.048F, 0.026F, 0.03F, 0.85F).tip(bone + 2, 0.0F, 0.0F, 0.14F).done();
		if (s.mid()) {
			s.ball(bone + 2, 0.0F, 0.0F, 0.0F, 0.038F, 0.038F, 0.04F, s.fine(7, 5, 4), 4);
		}

		// The paddle: four toes, skin between them, claws.
		float l = fore ? 0.24F : 0.19F;

		if (s.mid()) {
			s.tint(Sculptor.shade(back | 0xFF000000, 0.8F));

			for (int i = 0; i < 4; i++) {
				float k = (i - 1.5F) / 1.5F;
				float tx = k * l * 0.52F;
				float tz = l * (1.0F - 0.16F * k * k);
				s.tile(hide).spike(bone + 2, k * 0.028F, 0.005F, 0.03F, tx, 0.004F, tz, 0.02F, s.fine(4, 3, 3));
				s.tile(CreaturesTiles.TOOTH).spike(bone + 2, tx * 0.93F, 0.004F, tz * 0.9F, tx * 1.12F, -0.024F, tz * 1.24F, 0.011F, 3);
			}
		}

		s.tile(skin).tint(back, fin).leaf();
		s.fin(1).ray(bone + 2, 0.034F, 0.0F, 0.02F, l * 0.6F, 0.0F, l * 0.62F).ray(bone + 2, 0.014F, 0.004F, 0.04F, l * 0.24F, 0.0F, l * 1.02F).ray(bone + 2, -0.014F, 0.004F, 0.04F, -l * 0.24F, 0.0F, l * 1.02F)
				.ray(bone + 2, -0.034F, 0.0F, 0.02F, -l * 0.6F, 0.0F, l * 0.62F).done();

		if (fore) {
			// A fin that trails from the forearm.
			s.tile(skin).tint(back, fin).glass(0.86F);
			s.fin(1).ray(bone, 0.0F, -0.08F, a * 0.5F, bone + 1, 0.0F, -0.07F, 0.0F).ray(bone + 1, 0.0F, -0.04F, 0.06F, 0.0F, -0.17F, 0.08F).ray(bone + 1, 0.0F, -0.035F, c * 0.5F, 0.0F, -0.14F, c * 0.75F)
					.ray(bone + 1, 0.0F, -0.03F, c * 0.8F, 0.0F, -0.05F, c * 0.95F).done();
		}

		s.solid();
	}

	/** What long years left in the old one: a harpoon, and where the rope lay its neck is raw. */
	private static void relics(Sculptor s) {
		s.tile(CreaturesTiles.WARD_ROD).tint(0x8A6A50).solid();
		s.tube(5, 0.4F).flip().ring(WAIST, 0.09F, 0.16F, 0.02F, 0.012F, 0.012F, 0.012F).ring(WAIST, 0.2F, 0.44F, -0.2F, 0.012F, 0.012F, 0.012F).ring(WAIST, 0.26F, 0.58F, -0.32F, 0.011F, 0.011F, 0.011F).done();
		s.tint(0x9A7E5A);
		s.tube(5, 0.2F).flip().ring(WAIST, 0.26F, 0.58F, -0.32F, 0.02F, 0.02F, 0.02F).ring(WAIST, 0.265F, 0.6F, -0.35F, 0.02F, 0.02F, 0.02F).done().caps(true, true);
		// (Hairless, scabbed, pink at its edges: no clean ribbon.)
		s.tile(CreaturesTiles.JAW_SCAR).rough(0.5F, 23).tint(0xB98A82, 0xA87068);
		s.tube(s.fine(14, 9, 5), 0.34F).ring(NECK, 0.0F, 0.0F, 0.075F, 0.166F, 0.191F, 0.191F, 0.96F).ring(NECK, 0.0F, 0.0F, 0.1F, 0.1665F, 0.1905F, 0.19F, 0.8F).ring(NECK, 0.0F, 0.0F, 0.13F, 0.1615F, 0.185F, 0.185F, 0.9F)
				.ring(NECK, 0.0F, 0.0F, 0.16F, 0.153F, 0.175F, 0.175F, 0.96F).done();
		s.tint(0x7A3430, 0x6A2C2A);
		s.tube(s.fine(14, 9, 5), 0.2F).ring(NECK, 0.0F, 0.0F, 0.1F, 0.1685F, 0.1925F, 0.192F, 0.9F).ring(NECK, 0.0F, 0.0F, 0.128F, 0.1635F, 0.187F, 0.187F, 0.9F).done();
		s.rough(0.0F, 0).solid();
	}

	// --- Its life -----------------------------------------------------------------------------------------------------

	@Override
	void pose(ActorView a) {
		float t = this.t;
		float dt = this.dt;
		boolean lives = !this.dead;
		boolean winds = this.act.startsWith("windup");
		boolean strikes = this.act.startsWith("strike");
		boolean swims = lives && ((a.state() & SWIMS) != 0 || this.does("swim"));
		this.swims = this.to(this.swims, swims, 1.8F, 2.2F);
		this.runs = this.to(this.runs, this.speed > 2.4F, 5.0F, 4.0F);
		this.stalks = this.to(this.stalks, lives && (this.does("stalk") || this.does("sniff")), 2.0F, 2.5F);
		this.sleeps = this.to(this.sleeps, lives && this.does("sleep"), 1.0F, 2.6F);
		this.sits = this.to(this.sits, lives && a.pose == Actor.Pose.SIT, 1.6F, 3.0F);
		this.howls = this.to(this.howls, lives && (this.does("howl") || this.does("windup.roar") || this.does("strike.roar")), 4.0F, 3.0F);
		this.eats = this.to(this.eats, lives && this.does("eat"), 3.0F, 3.0F);
		this.shakes = this.to(this.shakes, lives && this.does("shake"), 7.0F, 5.0F);
		this.sag = this.to(this.sag, lives && (this.does("stagger") || this.does("open") || this.does("stunned")), 7.0F, 3.0F);
		boolean cross = winds || strikes || this.howls > 0.2F || this.hit > 0.2F || (a.flag(2) || a.flag(1)) && this.stalks < 0.5F;
		this.angry = this.to(this.angry, lives && cross, 6.0F, 0.8F);
		boolean holds = this.net != null && (a.state() & FREE) == 0;
		this.bound = this.to(this.bound, holds && lives, 30.0F, 1.6F);
		// Again and again it snatches at the net on its shoulder and tugs at the caught leg.
		boolean idle = !cross && this.runs < 0.3F && !swims && this.sleeps < 0.1F && this.sits < 0.1F;
		this.tugs = this.to(this.tugs, lives && holds && (this.does("tug") || this.does("stagger") || idle && this.now(41, 5.2F, 1.7F) > 0.1F), 5.0F, 3.5F);
		// (The mane lies flat under the meshes.)
		this.mane = ease(this.mane, Mth.clamp(0.3F + this.angry * 0.75F - this.sleeps * 0.3F - this.runs * 0.18F - this.down * 0.4F, 0.0F, 1.0F) * (1.0F - this.bound * 0.8F), dt * 7.0F);
		this.strikes(a, winds, strikes);

		boolean bounds = this.runs > 0.5F;
		Feet feet = this.feet;

		for (int i = 0; i < 4; i++) {
			feet.offset[i] = ease(feet.offset[i], bounds ? BOUND[i] : WALK[i], dt * 5.0F);
		}

		feet.stride = 0.95F + this.runs * 1.35F + Math.min(0.5F, this.speed * 0.12F);
		feet.duty = 0.66F - this.runs * 0.24F;
		feet.lift = 0.12F + this.runs * 0.13F;
		feet.slack = 0.09F;
		feet.quick = 4.0F;

		if (this.elder) {
			// The caught leg gets neither as far ahead nor as far to the side as the other.
			this.homeX[0] = HOME_X[0] - 0.03F * this.bound;
			this.homeZ[0] = HOME_Z[0] - 0.13F * this.bound;
			feet.stride *= 1.0F - 0.24F * this.bound;
		}

		feet.step(this, 1.0F + this.crouch * 0.18F, 1.0F);
		float gait = feet.phase() * Mth.TWO_PI;
		float walks = Math.min(1.0F, this.speed * 1.2F) * (1.0F - this.swims);
		float run = this.runs * (1.0F - this.swims);
		this.swim += dt * (3.2F + Math.min(6.0F, this.speed) * 1.25F);
		this.weighs(walks, run);

		// The bones of its back.
		Bones b = this.bones;
		float low = this.stalks * 0.17F + this.crouch * 0.2F + this.sleeps * 0.4F + this.down * 0.4F + this.sag * 0.12F + this.eats * 0.1F + this.sits * 0.03F;
		float bob = Math.abs(sin(gait + 0.6F)) * 0.13F * run + sin(gait * 2.0F) * 0.012F * walks;
		float breath = sin(t * (2.0F + this.angry * 2.0F)) * 0.008F;
		float rise = this.swims * (0.34F + sin(t * 0.9F + this.own(3) * 6.0F) * 0.09F);
		float wave = this.swims;
		float limp = this.bound * walks;
		b.one(CHEST, this.hitX * this.hit * 0.2F + this.weight * 0.55F, 0.66F + this.lame * 0.04F - limp * feet.air[0] * 0.07F - this.bound * 0.03F - low + bob + breath + rise + feet.ground() * (1.0F - this.swims) + this.leap * 0.08F, 0.26F + this.hitZ * this.hit * 0.18F - this.crouch * 0.2F + this.leap * 0.12F);
		this.bend = ease(this.bend, Mth.clamp(-this.turn * 0.16F, -30.0F, 30.0F), dt * 6.0F);
		float shiver = this.shakes * sin(this.age * 34.0F);
		b.yaw(CHEST, this.bend * 0.3F + wave * sin(this.swim) * 7.0F + this.side * -14.0F + this.hitX * this.hit * -14.0F);
		b.pitch(CHEST, sin(gait + 2.4F) * 13.0F * run + this.stalks * 4.0F + this.crouch * 9.0F - this.leap * 14.0F - this.rear * 24.0F - this.howls * 9.0F + this.hitZ * this.hit * 9.0F
				+ this.swims * (-Mth.clamp(this.rise * 9.0F, -32.0F, 32.0F) + sin(t * 1.3F) * 4.0F) - this.sleeps * 2.0F + this.eats * 8.0F - this.sits * 33.0F);
		b.roll(CHEST, this.bend * -0.35F * (1.0F + this.swims) + shiver * 13.0F + this.weight * 26.0F - limp * feet.air[0] * 5.0F + this.tugs * sin(t * 9.0F) * 5.0F - this.hitX * this.hit * 14.0F + this.down * (this.seed % 2 == 0 ? 72.0F : -72.0F) + sin(gait) * 2.0F * walks * (1.0F - run)
				+ this.sag * sin(t * 5.0F) * 5.0F);
		b.child(CHEST, WAIST, 0.0F, 0.0F, -0.32F);
		b.yaw(WAIST, this.bend * -0.5F + wave * sin(this.swim - 0.9F) * -11.0F);
		b.pitch(WAIST, sin(gait + 0.7F) * -15.0F * run + this.crouch * -13.0F + this.leap * 6.0F + this.stalks * -4.0F + this.rear * 12.0F + this.howls * 6.0F - this.sits * 5.0F);
		b.roll(WAIST, shiver * -9.0F);
		b.child(WAIST, HIP, 0.0F, 0.0F, -0.3F);
		b.roll(HIP, this.weight * -14.0F);
		b.yaw(HIP, this.bend * -0.6F + wave * sin(this.swim - 1.8F) * -13.0F);
		b.pitch(HIP, sin(gait + 0.7F) * -17.0F * run + this.crouch * 6.0F + this.leap * 6.0F + this.stalks * 2.0F + this.rear * 14.0F + this.sits * 12.0F);
		b.roll(HIP, shiver * -12.0F);

		for (int i = 0; i < TAILS; i++) {
			this.lag[i] = ease(this.lag[i], i == 0 ? this.bend * -0.7F : this.lag[i - 1], dt * 9.0F);
			b.child(i == 0 ? HIP : TAIL + i - 1, TAIL + i, 0.0F, i == 0 ? 0.02F : 0.0F, i == 0 ? -0.15F : -0.17F);
			float still = 1.0F - this.swims;
			b.yaw(TAIL + i, this.lag[i] + this.swims * sin(this.swim - 2.6F - i * 0.75F) * -(12.0F + i * 2.5F)
					+ still * sin(t * (1.6F + this.angry * 2.6F) - i * 0.8F + this.own(2) * 6.0F) * (5.0F + this.angry * 5.0F) * (1.0F - this.down) + this.sleeps * 24.0F);
			b.pitch(TAIL + i, still * ((i == 0 ? -20.0F : 7.0F - i) + run * (i == 0 ? 14.0F : -4.0F) - this.crouch * 8.0F) * (1.0F - this.down) + sin(gait + 1.0F - i * 0.6F) * 7.0F * run + this.sits * (i == 0 ? 34.0F : i == 1 ? 8.0F : 0.0F));
		}

		this.head(a, gait, walks, run, shiver);
		this.fins(gait, run, shiver);
		this.legs(run);

		if (this.net != null) {
			this.net.move(this, b, holds, feet.ground(), this.swims > 0.5F);

			if (this.net.over()) {
				this.net = null;
			}
		}

		// Its light.
		Hide.Look look = this.look;
		float dim = 1.0F - this.down * 0.92F;
		boolean shut = this.sleeps > 0.5F || this.down > 0.7F || this.now(3, 4.3F, 0.18F) > 0.3F;
		look.groups = 1 | 1 << (shut ? SHUT : OPEN);
		this.pulse = ease(this.pulse, winds ? 1.0F : 0.0F, dt * (winds ? 5.0F : 9.0F));
		look.bright[GILLS] = Math.min(1.0F, 0.45F + this.angry * 0.4F + this.pulse * 0.4F + this.swims * 0.25F - this.sleeps * 0.25F) * dim;
		look.deep[GILLS] = 0.6F;
		look.rate[GILLS] = 0.6F + this.angry * 0.7F;
		look.bright[VEINS] = (0.4F + this.swims * 0.35F + this.pulse * 0.4F) * dim;
		look.deep[VEINS] = 0.65F;
		look.rate[VEINS] = 0.5F + this.angry * 0.6F;
		look.bright[EYES] = dim;
		look.bright[SHINE] = dim * (0.25F + this.swims * 0.6F + this.angry * 0.15F);
		look.deep[SHINE] = 0.0F;
	}

	/** Over which feet it stands: a heavy beast sways from the one that is lifted to those that carry it. */
	private void weighs(float walks, float run) {
		Feet feet = this.feet;
		float sum = 0.0F;
		float all = 0.0F;

		for (int i = 0; i < 4; i++) {
			float stands = 1.0F - Math.min(1.0F, feet.air[i] * 1.4F);
			sum += feet.ox[i] * stands;
			all += stands;
		}

		float quiet = (1.0F - walks) * (1.0F - this.swims) * sin(this.t * 0.55F + this.own(9) * 6.0F) * 0.035F;
		float to = (all > 0.5F ? Mth.clamp(sum / all, -0.12F, 0.12F) : 0.0F) * (1.0F - run) * (1.0F - this.swims) + quiet * (1.0F - this.sleeps);
		this.weight = ease(this.weight, to * (1.0F - this.down), this.dt * 6.0F);
		// The caught leg is relieved as soon as may be: the head goes up while it has to carry.
		this.lame = ease(this.lame, this.bound * walks * (feet.air[0] < 0.1F && feet.air[1] > 0.1F ? 1.0F : 0.0F), this.dt * 11.0F);
	}

	@Override
	void more(MeshBuilder b, ActorView a, int detail) {
		if (this.net != null) {
			this.net.draw(b, this.bones, this.size, this.look.light, detail);
		}
	}

	/** Wind-ups and blows: crouched and drawn back, then all of it at once. */
	private void strikes(ActorView a, boolean winds, boolean strikes) {
		float dt = this.dt;
		float w = smooth(this.wind(a, 14.0F));
		float crouch = 0.0F;
		float leap = 0.0F;
		float rear = 0.0F;
		float side = 0.0F;
		float gape = this.howls * 0.75F + this.angry * 0.12F + this.eats * (0.3F + 0.3F * sin(this.t * 9.0F)) + this.sag * 0.25F + this.tugs * (0.35F + 0.25F * sin(this.t * 11.0F));
		float rate = 12.0F;

		switch (this.act) {
			case "windup.lunge", "windup.pounce", "windup.charge" -> {
				crouch = ramp(w, 0.0F, 0.6F) * (1.0F - ramp(w, 0.72F, 0.9F));
				leap = ramp(w, 0.72F, 1.0F);
				gape = Math.max(gape, 0.25F + leap * 0.75F);
			}
			case "strike.lunge", "strike.pounce", "strike.charge" -> {
				leap = 1.0F - ramp(this.age, 0.1F, 0.4F);
				gape = this.age < 0.12F ? 1.0F : 0.05F;
				rate = 24.0F;
			}
			case "windup.snap" -> {
				crouch = 0.35F * w;
				side = w;
				gape = Math.max(gape, w * 0.8F);
			}
			case "strike.snap" -> {
				side = -1.1F * (1.0F - ramp(this.age, 0.12F, 0.4F));
				gape = this.age < 0.09F ? 0.9F : 0.0F;
				rate = 26.0F;
			}
			case "windup.sweep" -> {
				crouch = 0.5F * w;
				side = 1.6F * w;
			}
			case "strike.sweep" -> {
				side = -2.0F * (1.0F - ramp(this.age, 0.2F, 0.6F));
				gape = 0.5F;
				rate = 20.0F;
			}
			case "windup.slam" -> {
				rear = w;
				gape = Math.max(gape, w * 0.6F);
			}
			case "strike.slam" -> {
				crouch = 1.0F - ramp(this.age, 0.1F, 0.5F);
				rate = 26.0F;
			}
			case "windup.roar", "strike.roar", "howl" -> rear = 0.25F;
			default -> {
			}
		}

		this.crouch = ease(this.crouch, crouch, dt * rate);
		this.leap = ease(this.leap, leap, dt * rate);
		this.rear = ease(this.rear, rear, dt * rate);
		this.side = ease(this.side, side, dt * rate);
		this.gape = ease(this.gape, gape, dt * (gape < this.gape ? 34.0F : 16.0F));
	}

	private void head(ActorView a, float gait, float walks, float run, float shiver) {
		Bones b = this.bones;
		float t = this.t;
		float free = (1.0F - this.sleeps) * (1.0F - this.down);
		float goal = headYaw(a, 65.0F) * free + (1.0F - this.angry) * (1.0F - run) * sin(t * 0.4F + this.own(5) * 6.0F) * 20.0F * free;
		this.head = ease(this.head, goal, this.dt * 6.0F);
		this.headUp = ease(this.headUp, Mth.clamp(a.headPitch, -40.0F, 40.0F) * free, this.dt * 6.0F);
		float turned = -this.head + this.bend * 0.5F;
		float sniff = this.does("sniff") ? 1.0F : 0.0F;
		float still = 1.0F - this.swims;
		b.child(CHEST, NECK, 0.0F, 0.03F, 0.3F);
		float freed = this.elder ? 1.0F - this.bound : 0.0F;
		turned *= 1.0F - this.tugs * 0.8F;
		b.yaw(NECK, turned * 0.35F + this.tugs * (40.0F + 9.0F * sin(t * 9.0F)) + this.bound * 5.0F + this.side * 24.0F - this.swims * sin(this.swim + 0.8F) * 5.0F);
		b.pitch(NECK, still * (-36.0F + sin(gait + 1.0F) * -9.0F * run + sin(gait * 2.0F) * 2.0F * walks) + this.stalks * 24.0F + this.crouch * 6.0F + this.leap * 14.0F - this.howls * 26.0F + this.sleeps * 34.0F + this.eats * 38.0F
				+ this.rear * 12.0F + this.sag * 22.0F + sin(t * 1.2F) * 1.5F + this.sits * 20.0F + still * (this.bound * 11.0F - freed * 6.0F) - this.lame * 11.0F + this.tugs * 10.0F);
		b.roll(NECK, shiver * 8.0F);
		b.child(NECK, NECK + 1, 0.0F, 0.0F, 0.2F);
		b.yaw(NECK + 1, turned * 0.35F + this.tugs * 34.0F + this.side * 20.0F);
		b.pitch(NECK + 1, still * 8.0F - this.howls * 24.0F + this.eats * 12.0F + this.sag * 10.0F);
		b.child(NECK + 1, HEAD, 0.0F, 0.01F, 0.16F);
		b.yaw(HEAD, turned * 0.3F + this.tugs * (20.0F + 12.0F * sin(t * 11.0F + 1.0F)) + this.side * 12.0F + this.sag * sin(t * 6.0F) * 12.0F);
		b.pitch(HEAD, still * 25.0F + this.headUp - this.stalks * 18.0F - this.gape * 15.0F - this.howls * 10.0F - this.sleeps * 22.0F + this.eats * (4.0F + 9.0F * sin(t * 4.5F)) - this.leap * 6.0F + sniff * 5.0F * sin(t * 14.0F) + this.sits * 11.0F);
		b.roll(HEAD, shiver * 22.0F + this.side * -16.0F + sin(t * 0.7F + this.own(7) * 6.0F) * 4.0F + this.sag * sin(t * 6.0F + 1.0F) * 10.0F);
		b.scale(HEAD, 1.14F, 1.2F, 0.86F);
		b.child(HEAD, JAW, 0.0F, -0.055F, 0.02F);
		// (At peace it is not quite shut.)
		b.pitch(JAW, 2.0F + this.gape * 46.0F + sin(t * 3.0F) * 1.5F * (1.0F - this.angry) + this.down * 16.0F);

		for (int i = 0; i < 2; i++) {
			float s = i == 0 ? 1.0F : -1.0F;
			b.child(HEAD, EAR + i, s * 0.1F, 0.09F, -0.02F);
			b.roll(EAR + i, -s * (28.0F + this.now(20 + i, 6.0F, 0.2F) * 28.0F + sin(t * 1.7F + i) * 3.0F - this.stalks * 8.0F));
			b.pitch(EAR + i, -10.0F - this.angry * 44.0F - run * 26.0F - this.swims * 30.0F - this.sag * 30.0F);
		}
	}

	private void fins(float gait, float run, float shiver) {
		Bones b = this.bones;
		int[] on = {NECK, CHEST, CHEST, WAIST, WAIST, HIP};
		float[] z = {0.1F, 0.22F, 0.0F, 0.08F, -0.12F, 0.02F};
		float[] y = {0.17F, 0.24F, 0.24F, 0.2F, 0.19F, 0.17F};

		for (int i = 0; i < MANES; i++) {
			b.child(on[i], MANE + i, 0.0F, y[i], z[i]);
			b.pitch(MANE + i, -76.0F + this.mane * (62.0F - i * 4.0F) + sin(this.t * 2.4F - i * 0.7F) * (2.5F + this.angry * 3.0F));
			b.roll(MANE + i, sin(this.t * 1.7F - i * 0.6F) * 5.0F + shiver * 18.0F * sin(i * 1.2F) + this.swims * sin(this.swim - i * 0.5F) * 14.0F + sin(gait - i * 0.5F) * 4.0F * run);
		}
	}

	private void legs(float run) {
		Bones b = this.bones;
		Feet f = this.feet;
		float[] p = new float[3];

		for (int i = 0; i < 4; i++) {
			float side = i % 2 == 0 ? 1.0F : -1.0F;
			boolean fore = i < 2;
			int bone = LEG + i * 3;
			b.point(fore ? CHEST : HIP, side * (fore ? 0.17F : 0.13F), fore ? -0.08F : -0.05F, fore ? 0.14F : 0.06F, p);
			float sx = p[0];
			float sy = p[1];
			float sz = p[2];
			float x = f.ox[i];
			float y = f.oy[i] + 0.035F;
			float z = f.oz[i];
			float lift = f.air[i];
			float flat = 1.0F - lift * 0.75F;

			if (i == 0 && this.tugs > 0.01F) {
				// It pulls and kicks with the caught leg.
				float kick = this.tugs * (0.5F + 0.5F * sin(this.t * 8.0F));
				y += kick * 0.17F;
				z += this.tugs * (0.05F + 0.11F * sin(this.t * 8.0F - 0.8F));
				flat *= 1.0F - kick * 0.7F;
			}

			// Ankle a little over and behind the paddle.
			float ax = x;
			float ay = y + 0.05F + lift * 0.05F;
			float az = z - 0.05F;

			if (this.swims > 0.0F) {
				// Fore paddles row, hind ones trail.
				float k = this.swims;
				float beat = sin(this.swim * 0.8F + (side > 0.0F ? 0.0F : 0.5F));
				b.point(fore ? CHEST : HIP, side * (fore ? 0.52F : 0.24F), fore ? -0.24F - beat * 0.16F : -0.1F + sin(this.swim * 1.6F + i) * 0.06F, fore ? -0.14F + beat * 0.12F : -0.52F, p);
				ax = Mth.lerp(k, ax, p[0]);
				ay = Mth.lerp(k, ay, p[1]);
				az = Mth.lerp(k, az, p[2]);
				b.point(fore ? CHEST : HIP, side * (fore ? 0.78F : 0.3F), fore ? -0.34F - beat * 0.26F : -0.12F, fore ? -0.36F + beat * 0.1F : -0.8F, p);
				x = Mth.lerp(k, x, p[0]);
				y = Mth.lerp(k, y, p[1]);
				z = Mth.lerp(k, z, p[2]);
				flat *= 1.0F - k;
			}

			float off = Math.max(this.leap, this.rear * (fore ? 1.0F : 0.0F));

			if (off > 0.01F) {
				// In the leap the fore paddles reach out, the hind legs push.
				float k = off * (1.0F - this.swims * 0.4F);
				b.point(fore ? CHEST : HIP, side * 0.24F, fore ? -0.16F : -0.4F, fore ? 0.56F : -0.36F, p);
				ax = Mth.lerp(k, ax, p[0]);
				ay = Mth.lerp(k, ay, p[1]);
				az = Mth.lerp(k, az, p[2]);
				b.point(fore ? CHEST : HIP, side * 0.28F, fore ? -0.2F : -0.55F, fore ? 0.8F : -0.6F, p);
				x = Mth.lerp(k, x, p[0]);
				y = Mth.lerp(k, y, p[1]);
				z = Mth.lerp(k, z, p[2]);
				flat *= 1.0F - k;
			}

			float lies = Math.max(this.sleeps, this.down);

			if (lies > 0.0F) {
				b.point(fore ? CHEST : HIP, side * (0.2F + this.down * 0.08F), fore ? -0.27F : -0.2F - this.down * 0.15F, (fore ? 0.42F : 0.2F) + this.own(30 + i) * 0.12F, p);
				ax = Mth.lerp(lies, ax, p[0]);
				ay = Mth.lerp(lies, ay, Math.max(0.05F, p[1]));
				az = Mth.lerp(lies, az, p[2]);
				x = Mth.lerp(lies, x, p[0] + side * 0.06F);
				y = Mth.lerp(lies, y, Math.max(0.03F, p[1] - 0.03F));
				z = Mth.lerp(lies, z, p[2] + 0.2F);
				flat *= 1.0F - lies;
			}

			// Elbows back, knees ahead.
			b.limb(bone, sx, sy, sz, ax, ay, az, side * (0.25F + this.crouch * 0.5F + this.swims * 0.6F), fore ? 0.15F : 0.1F, fore ? -1.0F : 1.0F, fore ? 0.34F : 0.31F, fore ? 0.33F : 0.32F);
			b.point(bone + 1, 0.0F, 0.0F, fore ? 0.33F : 0.32F, p);
			// On the ground the paddle lies flat ahead, in the air it hangs.
			float tx = Mth.lerp(flat, x, p[0] + side * 0.05F);
			float ty = Mth.lerp(flat, y, p[1] - 0.045F) - lift * 0.09F * (1.0F - lies);
			float tz = Mth.lerp(flat, z, p[2] + 0.22F) + lift * 0.05F;
			b.aim(bone + 2, p[0], p[1], p[2], tx, ty, tz, side * 0.1F, 1.0F, 0.3F);
		}
	}
}
