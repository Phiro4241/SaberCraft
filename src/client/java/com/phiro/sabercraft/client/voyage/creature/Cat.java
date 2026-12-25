package com.phiro.sabercraft.client.voyage.creature;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.CreaturesTiles;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.figure.Sparks;

/**
 * Phase 34: a quaycat: a cat like any other, but for the fins on its ears and the one at the tip of
 * its tail. The number of its look chooses the fur.
 *
 * <p>Acts: none (it stands), sit, wash, sleep, pet (somebody strokes it), stretch, eat, call, look,
 * shake, dead.
 */
final class Cat extends Beast {
	private static final int CHEST = 0;
	private static final int HIP = 1;
	private static final int NECK = 2;
	private static final int HEAD = 3;
	private static final int JAW = 4;
	private static final int EAR = 5;
	private static final int TAIL = 7;
	private static final int TAILS = 7;
	private static final int LEG = TAIL + TAILS;
	private static final int COUNT = LEG + 4 * 3;

	private static final float UPPER = 0.135F;
	private static final float LOWER = 0.135F;
	private static final float[] HOME_X = {0.05F, -0.05F, 0.055F, -0.055F};
	private static final float[] HOME_Z = {0.17F, 0.17F, -0.19F, -0.19F};

	private static final int OPEN = 1;
	private static final int SHUT = 2;

	private static Hide[] hides;

	private final Feet feet = new Feet(HOME_X, HOME_Z, new float[] {0.25F, 0.75F, 0.0F, 0.5F});
	private float sits;
	private float washes;
	private float sleeps;
	private float pets;
	private float stretches;
	private float eats;
	private float calls;
	private float runs;
	private float head;
	private float bend;

	Cat(ActorView a) {
		super(a, COUNT);

		if (hides == null) {
			hides = new Hide[] {make(CreaturesTiles.FUR, 0x7C8A98, 0xDDE4E8, 0xA8D86C, 0x5E7C8C), make(CreaturesTiles.FUR_TABBY, 0xE09A54, 0xFFF0DC, 0xE8C04C, 0xC86E50),
					make(CreaturesTiles.FUR_PATCH, 0xFFFFFF, 0xFFFFFF, 0x8CD0E0, 0xD89A84), make(CreaturesTiles.FUR, 0x3A3A42, 0x54545E, 0xF0D040, 0x46606E),
					make(CreaturesTiles.FUR_TABBY, 0xA8A496, 0xF4F0E6, 0x9CC860, 0x6E8E8A), make(CreaturesTiles.FUR, 0xF2E4CC, 0xFFFFFF, 0x78B8E8, 0xE8A890)};
		}
	}

	@Override
	Hide hide() {
		return hides[this.seed % hides.length];
	}

	@Override
	float lightAt() {
		return 0.25F;
	}

	private static Hide make(int fur, int back, int belly, int eyes, int fin) {
		return Sculptor.make(s -> {
			int n = s.fine(10, 7, 4);
			s.tile(fur).tint(back, belly).solid();
			s.tube(n, 0.32F).ring(HIP, 0.0F, 0.0F, -0.105F, 0.03F, 0.032F, 0.03F, 0.92F).ring(HIP, 0.0F, 0.0F, -0.08F, 0.062F, 0.068F, 0.062F).ring(HIP, 0.0F, 0.0F, 0.0F, 0.08F, 0.082F, 0.084F).ring(HIP, 0.0F, 0.0F, 0.09F, 0.077F, 0.076F, 0.08F)
					.ring(CHEST, 0.0F, 0.0F, -0.06F, 0.076F, 0.074F, 0.078F).ring(CHEST, 0.0F, 0.0F, 0.03F, 0.077F, 0.078F, 0.088F).ring(CHEST, 0.0F, 0.005F, 0.1F, 0.062F, 0.066F, 0.074F).ring(NECK, 0.0F, 0.0F, 0.022F, 0.052F, 0.056F, 0.06F)
					.ring(NECK, 0.0F, 0.0F, 0.055F, 0.05F, 0.052F, 0.054F).ring(HEAD, 0.0F, -0.004F, 0.012F, 0.044F, 0.044F, 0.04F).done();
			head(s, fur, back, belly, eyes, fin);
			Sculptor.Tube tail = s.tile(fur).tint(back, Sculptor.mix(back, belly, 0.4F)).tube(s.fine(7, 5, 3), 0.3F).flip().ring(HIP, 0.0F, 0.03F, -0.085F, 0.03F, 0.03F, 0.03F);

			for (int i = 0; i < TAILS; i++) {
				if (s.mid() || i % 2 == 0) {
					float r = 0.026F - i * 0.0018F;
					tail.ring(TAIL + i, 0.0F, r);
				}
			}

			tail.tip(TAIL + TAILS - 1, 0.0F, 0.0F, -0.075F).done();
			// The fin at its tip.
			s.tile(CreaturesTiles.FIN).tint(back, fin).glass(0.9F);
			s.fin(1).ray(TAIL + TAILS - 2, 0.0F, 0.015F, 0.0F, 0.0F, 0.055F, -0.03F).ray(TAIL + TAILS - 1, 0.0F, 0.012F, 0.0F, 0.0F, 0.085F, -0.06F).ray(TAIL + TAILS - 1, 0.0F, 0.0F, -0.06F, 0.0F, 0.02F, -0.15F)
					.ray(TAIL + TAILS - 1, 0.0F, -0.01F, 0.0F, 0.0F, -0.06F, -0.08F).ray(TAIL + TAILS - 2, 0.0F, -0.015F, 0.0F, 0.0F, -0.035F, -0.04F).done();
			s.solid();

			for (int i = 0; i < 4; i++) {
				boolean fore = i < 2;
				int bone = LEG + i * 3;
				int low = Sculptor.mix(back, belly, 0.55F);
				float r = fore ? 1.0F : 1.32F;
				s.tile(fur).tint(back, low).tube(s.fine(7, 5, 3), 0.3F).ring(bone, 0.0F, 0.0F, -0.035F, 0.028F * r, 0.03F * r, 0.03F * r).ring(bone, 0.0F, 0.0F, 0.02F, 0.036F * r, 0.044F * r, 0.044F * r).ring(bone, 0.0F, 0.0F, UPPER * 0.9F, 0.025F, 0.028F, 0.027F)
						.ring(bone + 1, 0.0F, 0.0F, 0.02F, 0.023F, 0.026F, 0.024F).ring(bone + 1, 0.0F, 0.0F, LOWER * 0.9F, 0.0185F, 0.019F, 0.019F).ring(bone + 2, 0.0F, 0.002F, 0.0F, 0.021F, 0.02F, 0.018F).done();
				s.tint(low, belly).ball(bone + 2, 0.0F, 0.002F, 0.018F, 0.025F, 0.018F, 0.036F, s.fine(7, 5, 3), s.fine(4, 3, 3));
			}
		});
	}

	private static void head(Sculptor s, int fur, int back, int belly, int eyes, int fin) {
		int n = s.fine(11, 7, 5);
		s.tile(fur).tint(back, Sculptor.mix(back, belly, 0.75F)).solid();
		s.tube(n, 0.26F).tip(HEAD, 0.0F, 0.0F, -0.066F).ring(HEAD, 0.0F, 0.0F, -0.045F, 0.052F, 0.05F, 0.045F).ring(HEAD, 0.0F, 0.0F, 0.0F, 0.081F, 0.071F, 0.062F).ring(HEAD, 0.0F, 0.0F, 0.035F, 0.077F, 0.062F, 0.06F)
				.ring(HEAD, 0.0F, -0.006F, 0.064F, 0.052F, 0.04F, 0.046F).tip(HEAD, 0.0F, -0.014F, 0.078F).done();
		// Two soft cheeks and a chin.
		s.tint(Sculptor.mix(belly, 0xFFFFFF, 0.3F));

		for (int side = 1; side >= -1; side -= 2) {
			s.ball(HEAD, side * 0.017F, -0.024F, 0.071F, 0.024F, 0.019F, 0.021F, s.fine(7, 5, 4), 4);

			if (s.mid()) {
				s.when(OPEN).tile(CreaturesTiles.EYE_CAT).tint(eyes).picture(HEAD, side * 0.037F, 0.01F, 0.0665F, side * 0.52F, 0.12F, 1.0F, 0.0175F, 0.0185F);
				s.when(SHUT).plain().tint(0x2A2226).picture(HEAD, side * 0.037F, 0.006F, 0.0665F, side * 0.52F, 0.12F, 1.0F, 0.017F, 0.0025F).when(0);
			}

			if (s.near()) {
				s.plain().tint(0xFFFFFF, 0xC8C8C8);

				for (int i = 0; i < 3; i++) {
					s.spike(HEAD, side * 0.03F, -0.024F + i * 0.006F, 0.08F, side * 0.125F, -0.045F + i * 0.02F, 0.07F, 0.0014F, 3);
				}
			}

			int ear = EAR + (side > 0 ? 0 : 1);
			// An ear of fur, and round it a fin that opens and shuts.
			s.tile(fur).tint(back, Sculptor.shade(back | 0xFF000000, 0.85F)).solid();
			s.spike(ear, 0.0F, -0.012F, 0.0F, 0.0F, 0.062F, 0.004F, 0.026F, s.fine(5, 4, 3));
			s.tile(CreaturesTiles.FIN).tint(back, fin).glass(0.92F);
			s.fin(1).ray(ear, 0.0F, 0.055F, 0.006F, side * 0.006F, 0.105F, -0.004F).ray(ear, side * 0.016F, 0.03F, -0.004F, side * 0.05F, 0.09F, -0.022F).ray(ear, side * 0.024F, 0.008F, -0.008F, side * 0.078F, 0.046F, -0.034F)
					.ray(ear, side * 0.024F, -0.012F, -0.01F, side * 0.066F, 0.0F, -0.036F).done();
			s.solid();
		}

		s.tile(CreaturesTiles.CAT_FACE).tint(0xFFFFFF).picture(HEAD, 0.0F, -0.017F, 0.0935F, 0.0F, 0.04F, 1.0F, 0.062F, 0.062F);
		s.tile(fur).tint(belly).ball(JAW, 0.0F, -0.006F, 0.03F, 0.02F, 0.012F, 0.026F, s.fine(6, 5, 4), 4);
	}

	@Override
	void pose(ActorView a) {
		float t = this.t;
		float dt = this.dt;
		boolean lives = !this.dead;
		boolean still = lives && this.speed < 0.3F;
		this.washes = this.to(this.washes, still && this.does("wash"), 3.0F, 3.0F);
		this.sits = this.to(this.sits, still && (this.does("sit") || this.does("wash") || this.does("call") && this.before.equals("sit")), 3.0F, 3.4F);
		this.sleeps = this.to(this.sleeps, still && this.does("sleep"), 1.6F, 2.2F);
		this.pets = this.to(this.pets, still && this.does("pet"), 3.0F, 1.5F);
		this.stretches = this.to(this.stretches, still && this.does("stretch"), 2.2F, 2.0F);
		this.eats = this.to(this.eats, still && this.does("eat"), 3.0F, 3.0F);
		this.calls = this.to(this.calls, lives && this.does("call"), 8.0F, 4.0F);
		this.runs = this.to(this.runs, this.speed > 1.9F, 5.0F, 4.0F);
		Feet feet = this.feet;
		feet.offset[0] = 0.25F + this.runs * 0.25F;
		feet.offset[1] = 0.75F - this.runs * 0.13F;
		feet.offset[3] = 0.5F - this.runs * 0.38F;
		feet.stride = 0.34F + this.runs * 0.55F + Math.min(0.2F, this.speed * 0.08F);
		feet.duty = 0.66F - this.runs * 0.22F;
		feet.lift = 0.05F + this.runs * 0.05F;
		feet.slack = 0.035F;
		feet.quick = 5.0F;
		feet.step(this, 1.0F, 1.0F);
		float gait = feet.phase() * Mth.TWO_PI;
		float walks = Math.min(1.0F, this.speed * 1.8F);
		float run = this.runs;
		float curl = this.seed % 2 == 0 ? 1.0F : -1.0F;
		float awake = (1.0F - this.sleeps) * (1.0F - this.down);
		float arch = this.pets * (0.7F + 0.3F * sin(t * 1.9F));
		float shake = this.does("shake") ? sin(this.age * 40.0F) * Math.min(1.0F, this.age * 5.0F) : 0.0F;

		// The chest and, hung behind it, the hips.
		Bones b = this.bones;
		float breath = sin(t * (this.sleeps > 0.5F ? 1.5F : 2.6F)) * 0.004F;
		float low = this.sleeps * 0.19F + this.stretches * 0.13F + this.eats * 0.045F + this.down * 0.2F;
		b.one(CHEST, sin(gait) * 0.006F * walks, 0.29F - low + breath + this.sits * 0.02F + Math.abs(sin(gait + 0.5F)) * 0.035F * run + arch * 0.01F, 0.13F - this.sits * 0.06F + this.stretches * 0.02F);
		this.bend = ease(this.bend, Mth.clamp(-this.turn * 0.12F, -24.0F, 24.0F), dt * 6.0F);
		b.yaw(CHEST, this.bend * 0.4F + this.sleeps * curl * 40.0F);
		b.pitch(CHEST, -this.sits * 40.0F + this.stretches * 26.0F + this.eats * 12.0F + sin(gait + 2.2F) * 14.0F * run + this.hitZ * this.hit * 12.0F);
		b.roll(CHEST, shake * 14.0F + sin(gait) * 2.5F * walks + this.down * 88.0F * curl + this.pets * sin(t * 1.4F) * 7.0F);
		b.child(CHEST, HIP, 0.0F, arch * 0.012F, -0.21F);
		b.yaw(HIP, -this.bend * 0.7F - this.sleeps * curl * 84.0F);
		b.pitch(HIP, -this.sits * 24.0F - this.stretches * 6.0F - sin(gait + 0.5F) * 22.0F * run - arch * 8.0F);
		b.roll(HIP, -shake * 10.0F - sin(gait) * 3.0F * walks);

		this.headAndTail(a, t, gait, walks, run, curl, awake, shake);
		this.legs(curl);
		boolean shut = this.sleeps > 0.4F || this.down > 0.5F || this.pets > 0.5F && sin(t * 0.7F) > -0.5F || this.washes > 0.6F && sin(t * 1.1F) > 0.2F || this.now(3, 4.4F, 0.16F) > 0.3F;
		this.look.groups = 1 | 1 << (shut ? SHUT : OPEN);
	}

	private void headAndTail(ActorView a, float t, float gait, float walks, float run, float curl, float awake, float shake) {
		Bones b = this.bones;
		float dt = this.dt;
		float lick = this.washes * sin(t * 7.0F);
		float idle = (Sculptor.hash(this.seed, Mth.floor(t * 0.4F)) - 0.5F) * 70.0F * (1.0F - walks) * (1.0F - this.eats) * (1.0F - this.washes) * (1.0F - this.pets);
		this.head = ease(this.head, (headYaw(a, 70.0F) + idle) * awake, dt * 5.0F);
		float turned = -this.head + this.bend;
		b.child(CHEST, NECK, 0.0F, 0.035F, 0.09F);
		b.yaw(NECK, turned * 0.4F + this.sleeps * curl * 58.0F + this.washes * 16.0F);
		b.pitch(NECK, -34.0F * awake + this.sits * 26.0F + this.eats * 52.0F + this.sleeps * 30.0F - this.stretches * 32.0F + this.washes * 26.0F - this.pets * 16.0F + sin(gait * 2.0F) * 2.0F * walks + run * 10.0F);
		b.child(NECK, HEAD, 0.0F, 0.012F, 0.085F);
		b.yaw(HEAD, turned * 0.6F + this.sleeps * curl * 44.0F + this.washes * 10.0F);
		b.pitch(HEAD, 34.0F * awake + this.sits * 12.0F - this.eats * 8.0F + lick * 9.0F + this.washes * 14.0F - this.pets * (14.0F + 8.0F * sin(t * 1.9F)) - this.calls * 14.0F + Mth.clamp(a.headPitch, -30.0F, 30.0F) * awake * (1.0F - this.eats)
				- this.stretches * 14.0F);
		b.roll(HEAD, this.pets * (18.0F * sin(t * 1.9F + 1.0F)) + this.sleeps * curl * 24.0F + shake * 30.0F + this.now(7, 8.0F, 1.6F) * 14.0F * awake);
		b.child(HEAD, JAW, 0.0F, -0.036F, 0.034F);
		b.pitch(JAW, this.calls * 26.0F + this.eats * (8.0F + 8.0F * sin(t * 12.0F)) + Math.max(0.0F, lick) * 7.0F);

		for (int i = 0; i < 2; i++) {
			float s = i == 0 ? 1.0F : -1.0F;
			b.child(HEAD, EAR + i, s * 0.044F, 0.057F, -0.004F);
			b.roll(EAR + i, -s * (16.0F + this.now(20 + i, 4.0F, 0.18F) * 30.0F + this.pets * 26.0F + this.sleeps * 16.0F));
			b.pitch(EAR + i, -6.0F - run * 24.0F - this.pets * 14.0F - this.hit * 40.0F);
		}

		// Up like a hook when it is stroked, round the paws when it sits.
		for (int i = 0; i < TAILS; i++) {
			b.child(i == 0 ? HIP : TAIL + i - 1, TAIL + i, 0.0F, i == 0 ? 0.03F : 0.0F, i == 0 ? -0.09F : -0.066F);
			float stand = Math.max(0.0F, 1.0F - this.sits - this.sleeps - this.pets - this.down);
			float hook = i == 0 ? 34.0F : i < 4 ? 3.0F : -15.0F;
			float wave = sin(t * (1.5F + this.pets * 1.2F) - i * 0.75F + this.own(2) * 6.0F);
			b.pitch(TAIL + i, stand * (i == 0 ? -34.0F : i < 3 ? 6.0F : 15.0F) + this.pets * hook + this.sits * (i == 0 ? 18.0F : i == 1 ? 12.0F : 5.0F) + this.sleeps * (i == 0 ? -4.0F : 0.0F) + wave * 3.0F * stand - run * (i == 0 ? -14.0F : 2.0F)
					+ this.stretches * (i == 0 ? 40.0F : 8.0F));
			b.yaw(TAIL + i, (this.sits * (i == 0 ? 34.0F : 25.0F) + this.sleeps * (i == 0 ? 44.0F : 30.0F)) * -curl + wave * (6.0F + i * 1.5F) * (stand + this.pets * 0.8F) + this.sits * (i > 4 ? wave * 14.0F : 0.0F) - this.bend * 0.3F);
		}
	}

	private void legs(float curl) {
		Bones b = this.bones;
		Feet f = this.feet;
		float[] p = new float[3];

		for (int i = 0; i < 4; i++) {
			float s = i % 2 == 0 ? 1.0F : -1.0F;
			boolean fore = i < 2;
			int bone = LEG + i * 3;
			b.point(fore ? CHEST : HIP, s * 0.05F, fore ? -0.035F : -0.012F, fore ? 0.05F : -0.02F, p);
			float sx = p[0];
			float sy = p[1];
			float sz = p[2];
			float x = f.ox[i];
			float y = f.oy[i] + 0.02F;
			float z = f.oz[i];
			float flat = 1.0F;

			if (this.sits > 0.0F && !fore) {
				x = Mth.lerp(this.sits, x, s * 0.085F);
				z = Mth.lerp(this.sits, z, sz + 0.075F);
			}

			if (this.sits > 0.0F && fore) {
				z = Mth.lerp(this.sits, z, sz + 0.0F);
			}

			if (this.stretches > 0.0F && fore) {
				z += this.stretches * 0.13F;
			}

			if (this.washes > 0.0F && i == 0) {
				// One paw to its mouth, then over its ear.
				float over = 0.5F + 0.5F * sin(this.t * 1.1F);
				b.point(HEAD, 0.035F + 0.03F * over, -0.045F + 0.075F * over, 0.095F - 0.03F * over + 0.012F * sin(this.t * 7.0F), p);
				x = Mth.lerp(this.washes, x, p[0]);
				y = Mth.lerp(this.washes, y, p[1]);
				z = Mth.lerp(this.washes, z, p[2]);
				flat = 1.0F - this.washes;
			}

			float lies = Math.max(this.sleeps, this.down);

			if (lies > 0.0F) {
				b.point(fore ? CHEST : HIP, s * 0.045F + curl * 0.05F * this.sleeps, -0.075F - this.down * 0.13F, (fore ? 0.12F : 0.08F) + this.down * 0.04F, p);
				x = Mth.lerp(lies, x, p[0]);
				y = Mth.lerp(lies, y, Math.max(0.02F, p[1]));
				z = Mth.lerp(lies, z, p[2]);
			}

			b.limb(bone, sx, sy, sz, x, y + 0.004F, z - 0.012F, s * 0.12F, 0.0F, fore ? -1.0F : 1.0F, UPPER, LOWER);
			b.point(bone + 1, 0.0F, 0.0F, LOWER, p);
			float air = f.air[i] * (1.0F - this.sits);
			b.aim(bone + 2, p[0], p[1], p[2], p[0], p[1] - air * 0.03F - (1.0F - flat) * -0.02F, p[2] + 0.04F, 0.0F, 1.0F, 0.0F);
		}
	}

	/** Three small hearts of light that rise from its head while it is stroked. */
	@Override
	void more(MeshBuilder b, ActorView a, int detail) {
		if (this.pets < 0.05F || detail < 1) {
			return;
		}

		float[] m = this.bones.m;
		int o = HEAD * Bones.N;

		for (int i = 0; i < 3; i++) {
			float age = Mth.frac(this.t / 34.0F + i / 3.0F);
			float shows = this.pets * Mth.sin(Math.min(1.0F, age * 1.15F) * Mth.PI);
			float sway = Mth.sin(age * 7.0F + i * 2.1F) * 0.045F;
			int alpha = (int) (shows * 210.0F);

			if (alpha > 8) {
				Sparks.puff(b, MeshBuilder.Layer.GLOW, CreaturesTiles.GLOW_HEART, m[o + 9] + sway + (i - 1) * 0.07F, m[o + 10] + 0.14F + age * 0.42F, m[o + 11] + sway * 0.6F, 0.035F + 0.035F * shows, 0.0F, alpha << 24 | 0xFF9CB0);
			}
		}
	}
}
