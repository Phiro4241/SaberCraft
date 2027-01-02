package com.phiro.sabercraft.client.voyage.creature;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.tiles.CreaturesTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: a dockgull: a stout sea bird with three pairs of wings that beat one after the other. On
 * the ground they lie over each other along its back.
 *
 * <p>Acts: none (it stands and looks about), preen, call, eat, sleep, look, fly, soar, land, dead.
 */
final class Gull extends Beast {
	private static final int BODY = 0;
	private static final int NECK = 1;
	private static final int HEAD = 3;
	private static final int BEAK = 4;
	private static final int FAN = 5;
	private static final int LEG = 6;
	private static final int WING = LEG + 4;
	/** Left and right of three pairs, three bones each. */
	private static final int COUNT = WING + 6 * 3;

	private static final int SHUT = 1;
	private static final int OPEN = 2;
	private static final int LIDS = 3;
	private static final int EYES = 4;

	private static final float[] LONG = {1.0F, 0.86F, 0.6F};
	private static final float[] ROOT_Z = {0.11F, 0.0F, -0.1F};

	private static Hide[] hides;

	private final Feet feet = new Feet(new float[] {0.06F, -0.06F}, new float[] {0.01F, 0.01F}, new float[] {0.0F, 0.5F});
	private float open;
	private float beats;
	private float soars;
	private float preens;
	private float calls;
	private float eats;
	private float sleeps;
	private float phase;
	private float bank;
	private float head;
	private float nod;

	Gull(ActorView a) {
		super(a, COUNT);

		if (hides == null) {
			hides = new Hide[] {make(0xB9C4CC, 0xFFFFFF, 0x3E4A56, 0xF0A040), make(0xE9EDEE, 0xFFFFFF, 0x6C7C88, 0xE8804C), make(0xC9B79E, 0xFFF6E8, 0x5E4C40, 0xE8B050)};
		}
	}

	@Override
	Hide hide() {
		return hides[this.seed % hides.length];
	}

	@Override
	float lightAt() {
		return 0.3F;
	}

	private static Hide make(int back, int belly, int dark, int beak) {
		return Sculptor.make(s -> {
			int n = s.fine(9, 6, 4);
			s.tile(CreaturesTiles.FEATHER).tint(back, belly).solid();
			s.tube(n, 0.3F).tip(BODY, 0.0F, 0.02F, -0.27F).ring(BODY, 0.0F, 0.01F, -0.19F, 0.055F, 0.05F, 0.045F).ring(BODY, 0.0F, 0.0F, -0.08F, 0.1F, 0.09F, 0.09F).ring(BODY, 0.0F, 0.0F, 0.04F, 0.115F, 0.1F, 0.12F)
					.ring(BODY, 0.0F, 0.01F, 0.14F, 0.09F, 0.085F, 0.095F).ring(NECK, 0.0F, 0.0F, 0.05F, 0.06F, 0.065F, 0.065F).ring(NECK + 1, 0.0F, 0.0F, 0.04F, 0.048F, 0.052F, 0.05F)
					.ring(HEAD, 0.0F, 0.0F, -0.02F, 0.05F, 0.052F, 0.046F).ring(HEAD, 0.0F, 0.005F, 0.035F, 0.056F, 0.058F, 0.046F).ring(HEAD, 0.0F, 0.0F, 0.08F, 0.036F, 0.036F, 0.03F).ring(HEAD, 0.0F, -0.004F, 0.1F, 0.02F, 0.02F, 0.012F).done();
			// The beak: long, hooked, a red spot under it.
			s.plain().tint(beak, Sculptor.shade(beak | 0xFF000000, 0.8F));
			s.tube(s.fine(6, 4, 3), 0.2F).ring(HEAD, 0.0F, -0.002F, 0.092F, 0.02F, 0.02F, 0.006F).ring(HEAD, 0.0F, -0.004F, 0.16F, 0.013F, 0.015F, 0.005F).ring(HEAD, 0.0F, -0.007F, 0.2F, 0.009F, 0.01F, 0.01F).tip(HEAD, 0.0F, -0.026F, 0.215F).done();
			s.tube(s.fine(6, 4, 3), 0.2F).ring(BEAK, 0.0F, 0.0F, 0.0F, 0.018F, 0.004F, 0.012F).ring(BEAK, 0.0F, 0.0F, 0.07F, 0.011F, 0.003F, 0.012F, 0.8F).tip(BEAK, 0.0F, 0.0F, 0.105F).done();

			for (int side = 1; side >= -1; side -= 2) {
				if (s.mid()) {
					s.when(EYES).tile(CreaturesTiles.EYE_DEEP).tint(0xFFFFFF).picture(HEAD, side * 0.0565F, 0.016F, 0.045F, side, 0.1F, 0.3F, 0.014F, 0.015F);
					s.when(LIDS).tile(CreaturesTiles.FEATHER).tint(dark).picture(HEAD, side * 0.0565F, 0.016F, 0.045F, side, 0.1F, 0.3F, 0.014F, 0.006F).when(0);
				}

				// Legs with webbed feet.
				int leg = LEG + (side > 0 ? 0 : 2);
				s.tile(CreaturesTiles.FEATHER).tint(belly);
				s.tube(s.fine(6, 4, 3), 0.2F).ring(leg, -0.02F, 0.035F).ring(leg, 0.03F, 0.026F).ring(leg, 0.06F, 0.012F).done();
				s.plain().tint(beak, Sculptor.shade(beak | 0xFF000000, 0.75F));
				s.tube(4, 0.2F).ring(leg, 0.05F, 0.009F).ring(leg, 0.12F, 0.008F).done();

				if (s.mid()) {
					s.both(true).fin(1).ray(leg + 1, 0.0F, 0.004F, -0.02F, 0.042F, 0.002F, 0.055F).ray(leg + 1, 0.0F, 0.006F, 0.0F, 0.0F, 0.003F, 0.075F).ray(leg + 1, 0.0F, 0.004F, -0.02F, -0.042F, 0.002F, 0.055F).done();
					s.both(false);
				}

				folded(s, side, back, dark);

				for (int pair = 0; pair < 3; pair++) {
					wing(s, side, pair, back, belly, dark);
				}
			}

			// The fan of its tail.
			s.tile(CreaturesTiles.PINION).tint(belly, back).leaf();
			Sculptor.Fin fan = s.fin(1);

			for (int i = 0; i <= 4; i++) {
				float k = (i - 2) / 2.0F;
				fan.ray(FAN, k * 0.03F, 0.0F, 0.03F, k * 0.105F, 0.004F * Math.abs(k), -0.17F + 0.03F * k * k);
			}

			fan.done();
			s.solid();
		});
	}

	/** The wings at rest: three long leaves over each other, their dark tips crossed over the tail. */
	private static void folded(Sculptor s, int side, int back, int dark) {
		s.when(SHUT);

		for (int pair = 2; pair >= 0; pair--) {
			float z = ROOT_Z[pair] + 0.05F;
			float l = 0.36F - pair * 0.04F;
			float out = 0.112F - pair * 0.007F;
			float y = 0.045F - pair * 0.03F;
			s.tile(CreaturesTiles.PINION).tint(Sculptor.mix(back, 0xFFFFFF, pair * 0.16F), dark).solid().both(true);
			s.surface(3, s.fine(4, 3, 1), 1.0F, 1.0F, (u, v, p) -> {
				float w = (u - 0.5F) * 2.0F * (0.055F * Mth.sin(Math.min(1.0F, v * 1.1F + 0.25F) * Mth.PI * 0.9F) + 0.006F);
				p[0] = side * (out - v * v * 0.085F - Math.abs(w) * 0.4F);
				p[1] = y + 0.035F + w - v * 0.012F + 0.022F * v * v;
				p[2] = z - v * l;
				p[3] = BODY;
			});
		}

		s.when(0).solid();
	}

	private static void wing(Sculptor s, int side, int pair, int back, int belly, int dark) {
		int bone = WING + pair * 6 + (side > 0 ? 0 : 3);
		float k = LONG[pair];
		float a = 0.15F * k;
		float f = 0.19F * k;
		float h = 0.27F * k;
		s.when(OPEN).tile(CreaturesTiles.PINION).tint(Sculptor.mix(back, 0xFFFFFF, pair * 0.16F), Sculptor.mix(back, dark, 0.35F)).leaf();
		s.fin(1).ray(bone, 0.0F, 0.0F, 0.03F, 0.0F, 0.0F, -0.12F * k).ray(bone, side * a * 0.5F, 0.0F, 0.035F, side * a * 0.5F, 0.0F, -0.15F * k)
				.ray(bone + 1, 0.0F, 0.0F, 0.035F, side * 0.01F, 0.0F, -0.16F * k).ray(bone + 1, side * f * 0.55F, 0.0F, 0.03F, side * f * 0.6F, 0.0F, -0.155F * k).ray(bone + 2, 0.0F, 0.0F, 0.022F, side * h * 0.12F, 0.0F, -0.15F * k).done(2.0F);
		s.tint(Sculptor.mix(back, dark, 0.35F), dark);
		s.fin(1).ray(bone + 2, 0.0F, 0.0F, 0.022F, side * h * 0.12F, 0.0F, -0.15F * k).ray(bone + 2, side * h * 0.35F, 0.0F, 0.016F, side * h * 0.55F, 0.0F, -0.125F * k)
				.ray(bone + 2, side * h * 0.65F, 0.0F, 0.0F, side * h * 0.86F, 0.0F, -0.085F * k).ray(bone + 2, side * h * 0.85F, 0.0F, -0.02F, side * h * 1.05F, 0.0F, -0.04F * k).done();

		if (s.mid()) {
			s.tile(CreaturesTiles.FEATHER).tint(back, belly).solid();
			// The arm in it: a thin roll of small feathers along the fore edge.
			s.spike(bone, 0.0F, 0.0F, 0.02F, side * a, 0.0F, 0.022F, 0.026F * k, s.fine(5, 4, 3));
			s.spike(bone + 1, -side * 0.01F, 0.0F, 0.022F, side * f, 0.0F, 0.016F, 0.022F * k, s.fine(5, 4, 3));
			s.spike(bone + 2, -side * 0.01F, 0.0F, 0.012F, side * h * 0.6F, 0.0F, 0.004F, 0.016F * k, 3);
		}

		s.when(0).solid();
	}

	@Override
	void pose(ActorView a) {
		float t = this.t;
		float dt = this.dt;
		boolean lives = !this.dead;
		boolean flies = lives && (this.does("fly") || this.does("land") || this.does("soar"));
		this.open = this.to(this.open, flies, 7.0F, 5.0F);
		this.soars = this.to(this.soars, this.does("soar") && this.rise < 1.2F, 2.0F, 4.0F);
		this.preens = this.to(this.preens, lives && this.does("preen"), 3.0F, 4.0F);
		this.calls = this.to(this.calls, lives && this.does("call"), 5.0F, 4.0F);
		this.eats = this.to(this.eats, lives && this.does("eat"), 4.0F, 4.0F);
		this.sleeps = this.to(this.sleeps, lives && this.does("sleep"), 1.5F, 3.0F);
		float land = this.does("land") ? 1.0F : 0.0F;
		this.beats = ease(this.beats, flies ? 1.0F - this.soars * 0.86F : 0.0F, dt * 5.0F);
		this.phase += dt * (17.0F + Math.max(0.0F, this.rise) * 2.5F + land * 5.0F) * (0.35F + this.beats * 0.65F);
		this.bank = ease(this.bank, Mth.clamp(this.turn * 0.4F, -50.0F, 50.0F) * this.open, dt * 4.0F);
		Bones b = this.bones;
		float air = this.open;
		Feet feet = this.feet;
		feet.stride = 0.2F;
		feet.duty = 0.6F;
		feet.lift = 0.05F;
		feet.slack = 0.03F;
		feet.quick = 7.0F;

		if (air > 0.5F) {
			feet.free();
		} else {
			feet.step(this, 1.0F, 1.0F);
		}

		float walks = Math.min(1.0F, this.speed * 3.0F) * (1.0F - air);
		float gait = feet.phase() * Mth.TWO_PI;
		float heave = sin(this.phase + 0.7F) * 0.03F * this.beats;
		float high = Mth.lerp(air, 0.215F - this.sleeps * 0.07F - this.eats * 0.02F + Math.abs(sin(gait)) * 0.012F * walks, 0.24F);
		b.one(BODY, 0.0F, high + heave - this.down * 0.13F, 0.0F);
		b.pitch(BODY, Mth.lerp(air, -22.0F + this.eats * 34.0F + this.preens * 4.0F + this.sleeps * 8.0F, 2.0F - Mth.clamp(this.rise * 8.0F, -26.0F, 34.0F) * (1.0F - land) - land * 34.0F));
		b.roll(BODY, this.bank + sin(gait) * 7.0F * walks + this.down * 100.0F + this.preens * sin(t * 1.5F) * 3.0F);

		// The head keeps still while the body goes, and then jerks after it.
		float side = headYaw(a, 80.0F) * (1.0F - this.sleeps);
		float look = (Sculptor.hash(this.seed, Mth.floor(t * 0.7F)) - 0.5F) * 110.0F * (1.0F - air) * (1.0F - this.preens) * (1.0F - this.eats) * (1.0F - this.sleeps) * (1.0F - this.down);
		this.head = ease(this.head, side + look, dt * 14.0F);
		this.nod = ease(this.nod, walks * sin(gait * 2.0F), dt * 20.0F);
		float peck = this.eats * (0.5F + 0.5F * sin(t * 11.0F));
		float back = this.seed % 2 == 0 ? 1.0F : -1.0F;
		float tuck = Math.max(this.sleeps, this.preens);
		b.child(BODY, NECK, 0.0F, 0.045F, 0.13F);
		b.yaw(NECK, -this.head * 0.25F + tuck * back * 52.0F);
		b.pitch(NECK, Mth.lerp(air, -44.0F, 8.0F) + this.eats * 40.0F + peck * 26.0F - this.calls * 12.0F + this.nod * 9.0F + this.preens * 12.0F);
		b.child(NECK, NECK + 1, 0.0F, 0.0F, 0.06F);
		b.yaw(NECK + 1, -this.head * 0.25F + tuck * back * 52.0F);
		b.pitch(NECK + 1, Mth.lerp(air, 18.0F, -4.0F) + this.eats * 14.0F - this.calls * 16.0F);
		b.child(NECK + 1, HEAD, 0.0F, 0.0F, 0.055F);
		b.yaw(HEAD, -this.head * 0.5F + tuck * back * 44.0F);
		b.pitch(HEAD, Mth.lerp(air, 46.0F, 0.0F) - this.calls * 34.0F + this.preens * (18.0F + sin(t * 15.0F) * 9.0F) + this.sleeps * 10.0F - this.eats * 20.0F);
		b.roll(HEAD, this.now(6, 5.0F, 0.8F) * 22.0F * (1.0F - air) - this.bank * 0.6F);
		b.child(HEAD, BEAK, 0.0F, -0.012F, 0.095F);
		b.pitch(BEAK, this.calls * (16.0F + 14.0F * sin(t * 19.0F)) + peck * 14.0F + this.preens * (6.0F + 6.0F * sin(t * 15.0F)));
		b.child(BODY, FAN, 0.0F, 0.015F, -0.2F);
		b.pitch(FAN, Mth.lerp(air, -8.0F, land * 44.0F) + this.calls * -6.0F + sin(this.phase) * 4.0F * this.beats);
		float wide = 0.62F + air * 0.4F + land * 0.8F;
		b.scale(FAN, wide, 1.0F, 1.0F);

		float[] p = new float[3];

		for (int i = 0; i < 2; i++) {
			float s = i == 0 ? 1.0F : -1.0F;
			int leg = LEG + i * 2;
			b.point(BODY, s * 0.05F, -0.08F, -0.01F, p);
			float x = feet.ox[i];
			float y = feet.oy[i] + 0.004F;
			float z = feet.oz[i];

			if (air > 0.0F || this.down > 0.0F) {
				float k = Math.max(air, this.down);
				float hang = land * air;
				float[] q = this.goal;
				b.point(BODY, s * 0.045F, -0.1F - hang * 0.1F, Mth.lerp(hang, -0.17F, 0.09F), q);
				x = Mth.lerp(k, x, q[0]);
				y = Mth.lerp(k, y, q[1]);
				z = Mth.lerp(k, z, q[2]);
			}

			float l = b.aim(leg, p[0], p[1], p[2], x, y, z, 0.0F, 0.2F, 1.0F);
			b.scale(leg, 1.0F, 1.0F, l / 0.12F);
			b.one(leg + 1, x, y, z);
			b.pitch(leg + 1, air * 70.0F * (1.0F - land * 0.7F) + feet.air[i] * 40.0F * (1.0F - air));
		}

		for (int pair = 0; pair < 3; pair++) {
			float k = LONG[pair];

			for (int i = 0; i < 2; i++) {
				float s = i == 0 ? 1.0F : -1.0F;
				int bone = WING + pair * 6 + i * 3;
				float beat = this.phase - pair * 1.15F;
				float up = sin(beat) * 46.0F * this.beats * (0.75F + pair * 0.14F) + this.soars * (9.0F - pair * 7.0F + sin(t * 2.1F + pair) * 2.0F) + land * 16.0F;
				float grown = smooth(air * 1.25F);
				b.child(BODY, bone, s * 0.085F, 0.05F - pair * 0.02F, ROOT_Z[pair]);
				b.yaw(bone, s * (pair * 9.0F - 11.0F + sin(beat + 1.2F) * 9.0F * this.beats));
				b.roll(bone, s * up);
				b.pitch(bone, -sin(beat - 1.2F) * 13.0F * this.beats - land * 16.0F);
				b.scale(bone, 0.35F + grown * 0.65F, 1.0F, 0.6F + grown * 0.4F);
				b.child(bone, bone + 1, s * 0.15F * k, 0.0F, 0.0F);
				b.roll(bone + 1, s * (sin(beat - 0.55F) * 26.0F * this.beats - 7.0F * this.soars + (1.0F - this.soars) * 6.0F * this.beats));
				b.yaw(bone + 1, s * 7.0F);
				b.child(bone + 1, bone + 2, s * 0.19F * k, 0.0F, 0.0F);
				b.roll(bone + 2, s * (sin(beat - 1.1F) * 34.0F * this.beats - 5.0F * this.soars));
				b.yaw(bone + 2, s * (9.0F + pair * 4.0F));
			}
		}

		boolean lids = this.sleeps > 0.5F || this.down > 0.5F || this.now(3, 3.6F, 0.14F) > 0.3F;
		this.look.groups = 1 | 1 << (air > 0.16F ? OPEN : SHUT) | 1 << (lids ? LIDS : EYES);
	}

	private final float[] goal = new float[3];
}
