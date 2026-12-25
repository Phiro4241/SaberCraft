package com.phiro.sabercraft.client.voyage.creature;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.tiles.CreaturesTiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: a veilray: dark wings thin as cloth that let the light through at their edges, a wave
 * that runs out along them with every beat, lines of light under the skin, two veils and a whip of a
 * tail drawn behind. It never stands: its place is the middle of its body, up in the fog.
 *
 * <p>Acts: glide (wings still), call (all of its light at once), dead.
 */
final class Ray extends Beast {
	private static final int BODY = 0;
	private static final int HEAD = 1;
	private static final int WING = 2;
	private static final int PARTS = 5;
	private static final int LOBE = WING + 2 * PARTS;
	private static final int TAIL = LOBE + 4;
	private static final int TAILS = 9;
	private static final int VEIL = TAIL + TAILS;
	private static final int VEILS = 5;
	private static final int COUNT = VEIL + 2 * VEILS;

	/** Half the span, how much of it each part takes. */
	private static final float SPAN = 1.75F;
	private static final float PART = SPAN / PARTS;

	private static final int VEINS = 0;
	private static final int DOTS = 1;

	private static Hide[] hides;

	private final float[] lag = new float[TAILS];
	private final float[] high = new float[TAILS];
	private float beat;
	private float glides;
	private float calls;
	private float bank;

	Ray(ActorView a) {
		super(a, COUNT);

		if (hides == null) {
			hides = new Hide[] {make(0x2E3E66, 0xA9C4D6, 0x6FE4F0), make(0x24505A, 0xB4D8CC, 0x7CF0C4), make(0x4A3A64, 0xCDBCDA, 0xA8B4FF)};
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

	/** The wing's fore and after edge at a share of the span (0 at the body). */
	private static float fore(float u) {
		return 0.62F - 0.1F * u - 0.95F * u * u + 0.12F * Mth.sin(u * Mth.PI);
	}

	private static float after(float u) {
		return -0.62F + 0.34F * Mth.sin(Math.min(1.0F, u * 1.15F) * Mth.PI) * (1.0F - u * 0.5F) - 0.02F * u;
	}

	/** A point of a wing: u out along the span, v from the fore to the after edge; {@code lift} over its middle. */
	private static void wing(int side, float u, float v, float lift, float[] out) {
		float x = u * SPAN;
		int part = Math.min(PARTS - 1, (int) (u * PARTS - 1.0E-4F));
		float z = Mth.lerp(v, fore(u), after(u));
		float thick = 0.13F * (1.0F - u) * (1.0F - u) * Mth.sin(Mth.PI * Mth.clamp(v * 0.94F + 0.04F, 0.0F, 1.0F));
		out[0] = side * (x - part * PART);
		out[1] = lift * (thick + 0.006F);
		out[2] = z;
		out[3] = WING + (side > 0 ? 0 : PARTS) + part;
	}

	private static Hide make(int back, int belly, int light) {
		return Sculptor.make(s -> {
			int across = s.fine(10, 5, 5);
			int along = s.fine(7, 4, 2);

			for (int side = 1; side >= -1; side -= 2) {
				int d = side;

				for (int face = 1; face >= -1; face -= 2) {
					int f = face;
					boolean flip = side * face < 0;
					int top = face > 0 ? back : belly;
					// The inner half is flesh, the outer half cloth.
					s.solid().tile(CreaturesTiles.RAY_BACK).tint(top, Sculptor.mix(Sculptor.mix(top, back, 0.35F), light, 0.1F));
					float half = 0.6F;
					s.surface(along, across * 3 / 5, 1.0F, 1.0F, (u, v, out) -> wing(d, v * half, flip ? 1.0F - u : u, f, out));

					if (face > 0) {
						s.tile(CreaturesTiles.RAY_BACK).tint(Sculptor.mix(back, light, 0.1F), Sculptor.mix(back, light, 0.75F)).glass(1.0F, 0.32F);
						s.surface(along, across * 2 / 5, 1.0F, 1.0F, (u, v, out) -> wing(d, half + v * (1.0F - half), flip ? 1.0F - u : u, 0.0F, out));
					}

					if (s.mid()) {
						// Light under the skin: the wave runs from the body to the tips.
						s.part(CreaturesTiles.GLOW_VEIN, 0.0F, 0.0F, 0.6F, 1.0F).glow(VEINS, light, face > 0 ? 0.85F : 1.0F).both(face < 0).wave(0.0F, 0.16F);
						s.surface(Math.max(3, along - 1), across, 1.0F, 1.0F, (u, v, out) -> wing(d, 0.05F + v * 0.93F, flip ? 0.95F - u * 0.9F : 0.05F + u * 0.9F, f * 1.12F, out));
					}
				}

				if (s.mid()) {
					// Dots along the fore edge.
					s.tile(CreaturesTiles.GLOW_DOTS).glow(DOTS, light).both(true).wave(0.0F, 0.2F);
					s.surface(1, across, 1.0F, 3.0F, (u, v, out) -> {
						wing(d, 0.06F + v * 0.88F, 0.0F, 0.0F, out);
						out[1] += 0.02F;
						out[2] += (u - 0.5F) * 0.12F;
					});
				}
			}

			for (int side = 0; side < 2; side++) {
				// A little lamp at each wing's tip: what one sees of them from afar.
				int d = side == 0 ? 1 : -1;
				float[] tip = new float[4];
				wing(d, 0.97F, 0.3F, 0.0F, tip);
				s.tile(PeopleTiles.GLOW_SOFT).glow(DOTS, light).both(true).wave(0.0F, 0.0F);
				s.picture((int) tip[3], tip[0], tip[1], tip[2], 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.17F, 0.17F);
				s.picture((int) tip[3], tip[0], tip[1], tip[2], 0.0F, 0.0F, 1.0F, 0.17F, 0.17F);
				s.picture((int) tip[3], tip[0], tip[1], tip[2], 1.0F, 0.0F, 0.0F, 0.17F, 0.17F).solid();
			}

			body(s, back, belly, light);
			tail(s, back, belly, light);
		});
	}

	private static void body(Sculptor s, int back, int belly, int light) {
		int n = s.fine(10, 7, 5);
		s.tile(CreaturesTiles.RAY_BACK).tint(Sculptor.shade(back | 0xFF000000, 0.9F), belly).solid();
		s.tube(n, 0.9F).ring(BODY, 0.0F, 0.0F, -0.72F, 0.05F, 0.05F, 0.05F).ring(BODY, 0.0F, 0.0F, -0.45F, 0.13F, 0.1F, 0.09F).ring(BODY, 0.0F, 0.0F, -0.1F, 0.23F, 0.165F, 0.13F)
				.ring(BODY, 0.0F, 0.0F, 0.25F, 0.27F, 0.19F, 0.15F).ring(BODY, 0.0F, 0.0F, 0.5F, 0.25F, 0.16F, 0.13F).ring(HEAD, 0.0F, 0.0F, 0.12F, 0.2F, 0.12F, 0.1F).ring(HEAD, 0.0F, -0.01F, 0.24F, 0.15F, 0.065F, 0.05F, 0.9F)
				.ring(HEAD, 0.0F, -0.015F, 0.27F, 0.1F, 0.03F, 0.025F, 0.6F).done().caps(false, true);

		for (int side = 1; side >= -1; side -= 2) {
			int lobe = LOBE + (side > 0 ? 0 : 2);
			// The curled lobes beside its mouth.
			s.tile(CreaturesTiles.RAY_BACK).tint(back, belly).leaf();
			s.fin(s.fine(2, 1, 1)).ray(lobe, side * 0.02F, 0.0F, -0.03F, side * 0.04F, 0.09F, -0.02F).ray(lobe, side * 0.02F, -0.02F, 0.1F, side * 0.05F, 0.085F, 0.12F)
					.ray(lobe + 1, 0.0F, -0.02F, 0.02F, side * 0.02F, 0.07F, 0.03F).ray(lobe + 1, 0.0F, -0.01F, 0.12F, 0.0F, 0.035F, 0.15F).done();
			s.solid();

			if (s.mid()) {
				s.plain().tint(0x0E1216).ball(HEAD, side * 0.185F, 0.035F, 0.1F, 0.032F, 0.034F, 0.04F, s.fine(7, 5, 4), s.fine(5, 3, 3));
				s.tile(CreaturesTiles.EYE_DEEP).tint(0xFFFFFF).picture(HEAD, side * 0.2185F, 0.038F, 0.107F, side, 0.1F, 0.2F, 0.026F, 0.028F);
				// The gills underneath, and the holes behind the eyes.
				s.tile(CreaturesTiles.GLOW_LINE).glow(VEINS, light);

				for (int i = 0; i < 4; i++) {
					s.wave(0.1F * i, 0.0F).picture(BODY, side * 0.13F, -0.138F + i * 0.004F, 0.42F - i * 0.1F, side * 0.35F, -1.0F, 0.0F, 0.2F * side, 0.0F, 1.0F, 0.07F, 0.018F);
				}

				s.solid();
			}
		}

		if (s.mid()) {
			// A line down its back.
			s.tile(CreaturesTiles.GLOW_DOTS).glow(DOTS, light, 0.9F).wave(0.0F, 0.5F);
			s.tube(6, 0.8F).ring(BODY, 0.0F, 0.0F, -0.66F, 0.07F, 0.075F, 0.05F).ring(BODY, 0.0F, 0.0F, -0.45F, 0.13F, 0.108F, 0.09F).ring(BODY, 0.0F, 0.0F, -0.1F, 0.23F, 0.173F, 0.13F).ring(BODY, 0.0F, 0.0F, 0.25F, 0.27F, 0.198F, 0.15F)
					.ring(BODY, 0.0F, 0.0F, 0.5F, 0.25F, 0.168F, 0.13F).stripe(-10.0F, 10.0F, 0.004F, 0.7F, 0, 4);
			s.solid();
		}
	}

	private static void tail(Sculptor s, int back, int belly, int light) {
		int n = s.fine(6, 4, 3);
		s.tile(CreaturesTiles.RAY_BACK).tint(back, belly).solid();
		Sculptor.Tube t = s.tube(n, 0.7F).flip().ring(BODY, 0.0F, 0.0F, -0.55F, 0.09F, 0.075F, 0.07F);

		for (int i = 0; i < TAILS; i++) {
			if (s.mid() || i % 2 == 0) {
				float r = 0.045F * (1.0F - i / (TAILS + 1.5F));
				t.ring(TAIL + i, 0.0F, r);
			}
		}

		t.tip(TAIL + TAILS - 1, 0.0F, 0.0F, -0.3F).done();
		s.tile(CreaturesTiles.RAY_VEIL).tint(Sculptor.mix(back, light, 0.4F), Sculptor.mix(back, light, 0.8F)).glass(0.6F);
		s.fin(1).ray(TAIL, 0.0F, 0.03F, 0.05F, 0.0F, 0.09F, 0.0F).ray(TAIL, 0.0F, 0.03F, -0.1F, 0.0F, 0.24F, -0.18F).ray(TAIL, 0.0F, 0.03F, -0.2F, TAIL + 1, 0.0F, 0.12F, -0.15F).done();

		// The veils: long soft bands from the after edge of the wings.
		for (int side = 0; side < 2; side++) {
			int from = VEIL + side * VEILS;
			int d = side == 0 ? 1 : -1;
			s.tile(CreaturesTiles.RAY_VEIL).tint(Sculptor.mix(back, light, 0.3F), Sculptor.mix(back, light, 0.85F)).glass(0.6F);
			s.surface(2, VEILS * 2 - 1, 1.0F, 1.0F, (u, v, out) -> {
				float z = v * VEILS;
				int part = Math.min(VEILS - 1, (int) z);
				out[0] = (u - 0.5F) * (0.34F - 0.2F * v) + d * 0.06F * Mth.sin(v * 7.0F);
				out[1] = Math.abs(u - 0.5F) * 0.1F;
				out[2] = -(z - part) * 0.32F;
				out[3] = from + part;
			});

			if (s.mid()) {
				s.tile(CreaturesTiles.GLOW_DOTS).glow(DOTS, light, 0.8F).both(true).wave(0.6F, 0.22F);
				Sculptor.Tube line = s.tube(4, 0.8F).flip();

				for (int i = 0; i < VEILS; i++) {
					line.ring(from + i, 0.0F, 0.0F, 0.0F, 0.03F, 0.008F, 0.008F);
				}

				line.stripe(-90.0F, 90.0F, 0.002F, 0.8F, 0, VEILS - 1);
			}
		}

		{
			// A light at the end of the whip.
			s.tile(PeopleTiles.GLOW_SOFT).glow(DOTS, light).both(true);
			s.picture(TAIL + TAILS - 1, 0.0F, 0.0F, -0.3F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.13F, 0.13F);
			s.picture(TAIL + TAILS - 1, 0.0F, 0.0F, -0.3F, 1.0F, 0.0F, 0.0F, 0.13F, 0.13F);
		}

		s.solid();
	}

	@Override
	void pose(ActorView a) {
		float t = this.t;
		float dt = this.dt;
		this.calls = this.to(this.calls, this.does("call"), 2.5F, 1.2F);
		float slow = 0.5F + 0.5F * sin(t * 0.27F + this.own(3) * 6.0F);
		boolean glide = this.does("glide") || slow > 0.72F && this.rise < 0.4F;
		this.glides = this.to(this.glides, glide, 0.9F, 1.1F);
		this.beat += dt * (2.0F + Math.min(4.0F, this.speed) * 0.55F + Math.max(0.0F, this.rise) * 0.8F);
		this.bank = ease(this.bank, Mth.clamp(this.turn * 0.55F, -48.0F, 48.0F), dt * 2.4F);
		float strong = (0.45F + 0.55F * Math.min(1.0F, this.speed * 0.5F)) * (1.0F - this.glides * 0.8F) * (1.0F - this.down);
		float phase = this.beat;
		Bones b = this.bones;
		b.one(BODY, 0.0F, 0.3F - sin(phase) * 0.07F * strong + sin(t * 0.7F + this.own(1) * 6.0F) * 0.05F - this.down * 0.12F, 0.0F);
		b.pitch(BODY, -Mth.clamp(this.rise * 10.0F, -36.0F, 36.0F) + sin(phase + 0.6F) * 3.5F * strong + this.hitZ * this.hit * 14.0F);
		// (A turn to its right: the right side goes down, the left one up.)
		b.roll(BODY, this.bank + sin(t * 0.5F + this.own(2) * 6.0F) * 4.0F - this.hitX * this.hit * 20.0F);
		b.child(BODY, HEAD, 0.0F, 0.0F, 0.5F);
		b.yaw(HEAD, -this.bank * 0.25F);
		b.pitch(HEAD, sin(phase - 0.4F) * -4.0F * strong);

		for (int side = 0; side < 2; side++) {
			float s = side == 0 ? 1.0F : -1.0F;

			for (int i = 0; i < PARTS; i++) {
				int bone = WING + side * PARTS + i;

				if (i == 0) {
					b.child(BODY, bone, 0.0F, 0.0F, 0.0F);
				} else {
					b.child(bone - 1, bone, s * PART, 0.0F, 0.0F);
				}

				// The beat runs out along the wing, larger and later; at rest they are bent a little upwards.
				float up = sin(phase - i * 0.62F) * (8.0F + i * 6.0F) * strong + (i == 0 ? -4.0F : 3.0F + i * 2.2F) * (0.4F + this.glides) + sin(t * 1.9F - i * 0.9F + side) * 1.6F;
				up += -s * this.bank * 0.09F - this.down * (6.0F + i * 5.0F);
				b.roll(bone, s * up);
				b.pitch(bone, sin(phase - i * 0.62F - 1.3F) * (3.0F + i * 1.6F) * strong);
			}

			int lobe = LOBE + side * 2;
			b.child(HEAD, lobe, s * 0.15F, -0.03F, 0.18F);
			b.yaw(lobe, -s * (10.0F + sin(t * 1.3F + side) * 6.0F + this.calls * -26.0F));
			b.pitch(lobe, 14.0F + sin(t * 1.1F + side * 2.0F) * 8.0F);
			b.child(lobe, lobe + 1, 0.0F, 0.0F, 0.13F);
			b.yaw(lobe + 1, -s * (24.0F + sin(t * 1.3F + side - 0.6F) * 10.0F));
			b.pitch(lobe + 1, 16.0F);

			for (int i = 0; i < VEILS; i++) {
				int bone = VEIL + side * VEILS + i;

				if (i == 0) {
					b.child(WING + side * PARTS, bone, s * 0.22F, -0.01F, -0.5F);
				} else {
					b.child(bone - 1, bone, 0.0F, 0.0F, -0.32F);
				}

				b.pitch(bone, sin(phase - 1.4F - i * 0.8F) * (7.0F + i * 3.0F) * (0.4F + strong * 0.7F) + this.down * (i == 0 ? 20.0F : 2.0F));
				b.yaw(bone, sin(t * 0.9F - i * 0.7F + side * 1.7F) * 7.0F + Mth.clamp(this.turn * 0.12F, -12.0F, 12.0F) + (i == 0 ? -s * 6.0F : 0.0F));
			}
		}

		for (int i = 0; i < TAILS; i++) {
			this.lag[i] = ease(this.lag[i], i == 0 ? Mth.clamp(this.turn * 0.16F, -13.0F, 13.0F) : this.lag[i - 1], dt * 6.0F);
			this.high[i] = ease(this.high[i], i == 0 ? sin(phase) * 5.0F * strong : this.high[i - 1], dt * 8.0F);
			b.child(i == 0 ? BODY : TAIL + i - 1, TAIL + i, 0.0F, 0.0F, i == 0 ? -0.68F : -0.27F);
			b.yaw(TAIL + i, this.lag[i] + sin(t * 1.1F - i * 0.6F) * 3.0F);
			b.pitch(TAIL + i, this.high[i] + sin(t * 0.8F - i * 0.5F) * 1.8F + this.down * 3.0F);
		}

		Hide.Look look = this.look;
		float dim = 1.0F - this.down * 0.9F;
		look.bright[VEINS] = Math.min(1.0F, 0.95F + this.calls * 0.05F) * dim;
		look.deep[VEINS] = 0.6F - this.calls * 0.4F;
		look.rate[VEINS] = 0.32F + this.calls * 0.4F;
		look.bright[DOTS] = Math.min(1.0F, 0.9F + this.calls * 0.1F) * dim;
		look.deep[DOTS] = 0.45F;
		look.rate[DOTS] = 0.32F;
	}
}
