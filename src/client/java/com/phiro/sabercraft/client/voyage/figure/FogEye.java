package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.DroidsTiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: the one that measures the fog: a ball of enamel under two fans, with cups that turn in the
 * wind, a vane, a striped sock that trails behind it, a gauge on its belly and one yellow lamp to see
 * how far it can see.
 */
final class FogEye extends Machine {
	private static final Frame FRAME = new Frame();
	private static final double Y = 1.5;
	private static final int CASE = FRAME.bone(0, 0.0, Y, 0.0);
	private static final int EYE = FRAME.bone(CASE, 0.0, Y + 0.02, 0.1);
	private static final int CUPS = FRAME.bone(CASE, 0.0, Y + 0.46, 0.0);
	private static final int VANE = FRAME.bone(CASE, 0.0, Y + 0.34, 0.0);
	private static final int POD_R = FRAME.bone(CASE, -0.3, Y + 0.04, 0.0);
	private static final int POD_L = FRAME.bone(CASE, 0.3, Y + 0.04, 0.0);
	private static final int FAN_R = FRAME.bone(POD_R, -0.3, Y + 0.04, 0.0);
	private static final int FAN_L = FRAME.bone(POD_L, 0.3, Y + 0.04, 0.0);
	private static final int SOCK = FRAME.bone(CASE, 0.0, Y + 0.02, -0.22);
	private static final int SOCK_2 = FRAME.bone(SOCK, 0.0, Y + 0.02, -0.35);
	private static final int SOCK_3 = FRAME.bone(SOCK_2, 0.0, Y + 0.02, -0.48);
	private static final int PLUMB = FRAME.bone(CASE, 0.0, Y - 0.2, 0.0);
	private static final int PLUMB_2 = FRAME.bone(PLUMB, 0.0, Y - 0.36, 0.0);

	private static final int CREAM = 0xE8E2D0;
	private static final int STEEL = 0x9AA0A6;
	private static final int DARK = 0x35373C;
	private static final int FOG_LIGHT = 0xFFDC7A;

	private static FigureModel model;

	private float wind;
	private float cups;
	private float tilt;
	private float side;
	private float sag;
	private float swing;
	private float swingV;
	private float drop;

	FogEye(int seed) {
		super(FRAME, seed);
	}

	@Override
	protected FigureModel model(int number) {
		if (model == null) {
			model = make();
		}

		return model;
	}

	@Override
	protected float tread() {
		return 0.0F;
	}

	@Override
	protected float tall() {
		return 1.1F;
	}

	@Override
	protected float curious() {
		return 80.0F;
	}

	@Override
	protected void solve(ActorView a) {
		float t = this.t;
		float dt = this.dt;
		float awake = 1.0F - this.broken;
		boolean measures = this.is("think", "count", "write", "read", "lookout", "light", "tinker");
		// The wind comes in gusts, from the sea.
		float gust = 0.55F + 0.3F * Mth.sin(t * 0.37F) + 0.25F * Mth.sin(t * 0.93F + 1.0F);
		this.wind = ease(this.wind, gust, dt * 1.5F);
		this.cups = (this.cups + dt * (140.0F + 460.0F * this.wind + 120.0F * Math.abs(this.ahead))) % 360.0F;
		// It comes down to whoever talks with it; and sinks now and then to feel how thick the fog is lower down.
		float low = this.heed * 0.42F + (measures ? 0.22F * (0.5F + 0.5F * Mth.sin(t * 0.5F)) : 0.0F) + this.asleep * 0.7F;
		this.sag = ease(this.sag, low, dt * 2.2F);
		this.drop = ease(this.drop, this.broken, dt * 5.0F);
		float bob = (0.05F * Mth.sin(t * 1.5F) + 0.02F * Mth.sin(t * 2.9F)) * awake;
		this.tilt = ease(this.tilt, Mth.clamp(this.ahead * 5.0F, -16.0F, 20.0F), dt * 5.0F);
		this.side = ease(this.side, Mth.clamp(this.aside * -6.0F + this.turning * 0.05F, -18.0F, 18.0F), dt * 5.0F);
		Rig.one(this.m, 0, 0.0F, 0.0F, 0.0F);
		this.place(CASE, 0.03F * Mth.sin(t * 0.8F) * awake, Mth.lerp(this.drop, bob - this.sag, -1.27F), 0.0F);
		this.yaw(CASE, 3.0F * Mth.sin(t * 0.7F));
		this.pitch(CASE, this.tilt + this.drop * 24.0F);
		this.roll(CASE, this.side + 2.5F * Mth.sin(t * 1.1F + 0.4F) * awake + this.bump * 18.0F * Mth.sin(t * 20.0F) + this.drop * 20.0F);
		this.place(EYE);
		this.yaw(EYE, Mth.clamp(this.look, -75.0F, 75.0F) + (this.is("shakehead") ? 26.0F * Mth.sin(t * 7.0F) : 0.0F));
		this.pitch(EYE, Mth.clamp(this.down, -45.0F, 50.0F) - this.tilt * 0.7F + (measures ? 10.0F * Mth.sin(t * 0.9F) : 0.0F) + (this.is("nod") ? 12.0F * Mth.sin(t * 7.0F) : 0.0F) + this.voice * 5.0F * Mth.sin(t * 5.4F));
		this.place(CUPS);
		this.yaw(CUPS, this.cups);
		// The vane points into a wind that does not turn with it.
		float from = -Mth.wrapDegrees(118.0F + 14.0F * Mth.sin(t * 0.41F) + 8.0F * Mth.sin(t * 1.3F) - a.yaw);
		this.place(VANE);
		this.yaw(VANE, from);

		for (int s = -1; s <= 1; s += 2) {
			int pod = s < 0 ? POD_R : POD_L;
			this.place(pod);
			this.pitch(pod, this.tilt * 0.8F + s * this.turning * 0.12F + 4.0F * Mth.sin(t * 1.7F + s) * awake);
			this.place(s < 0 ? FAN_R : FAN_L);
			this.yaw(s < 0 ? FAN_R : FAN_L, s * t * 1450.0F * awake % 360.0F);
		}

		// The sock is blown to where the wind goes, and hangs when there is none.
		float hang = Mth.clamp(62.0F - this.wind * 62.0F - Math.abs(this.ahead) * 14.0F, 0.0F, 70.0F);
		float drift = Mth.clamp(Mth.wrapDegrees(from) * 0.25F, -40.0F, 40.0F);

		for (int i = 0; i < 3; i++) {
			int bone = SOCK + i;
			this.place(bone);
			this.yaw(bone, (i == 0 ? drift : 0.0F) + (5.0F + 5.0F * i) * Mth.sin(t * 6.0F - i * 1.1F) * this.wind);
			this.pitch(bone, (i == 0 ? -hang * 0.7F - this.tilt : -hang * 0.2F) + 6.0F * Mth.sin(t * 7.3F - i * 1.3F) * this.wind);
		}

		this.swingV += ((this.push * -3.0F - this.swing) * 40.0F - this.swingV * 3.0F) * dt;
		this.swing = Mth.clamp(this.swing + this.swingV * dt, -40.0F, 40.0F);
		this.place(PLUMB);
		this.pitch(PLUMB, this.swing - this.tilt + 3.0F * Mth.sin(t * 2.1F));
		this.roll(PLUMB, -this.side + 3.0F * Mth.sin(t * 1.6F));
		this.place(PLUMB_2, 0.0F, measures ? -0.12F * (0.5F - 0.5F * Mth.cos(t * 0.8F)) : 0.0F, 0.0F);
		this.yaw(PLUMB_2, t * 40.0F % 360.0F);
	}

	@Override
	protected void lights(MeshBuilder b, ActorView a, float[] w) {
		if (this.broken > 0.5F) {
			this.smoke(b, w, CASE, 0.0F, 1.7F, 0.0F, 0x4A4C50, 0.4F);
			return;
		}

		if (this.asleep < 0.5F) {
			float k = this.is("lookout", "light", "think") ? 0.5F : this.heed > 0.5F ? 0.12F : 0.28F;
			Sparks.cone(b, w, EYE * N, 0.2F, 0.07F, 0.75F, 3.4F, FOG_LIGHT, k);
		}
	}

	private static FigureModel make() {
		Tailor t = FRAME.tailor();
		// The ball: cream above, blue-green below, a belt between.
		t.all().solid().on(CASE).tint(CREAM).cloth(DroidsTiles.SHELL, 0.42F).round(0.0, Y + 0.03, 0.0, 0.225, Y + 0.13, 0.19, 12, false, false).round(0.0, Y + 0.13, 0.0, 0.19, Y + 0.21, 0.1, 12, true, false);
		t.tint(0x4E8A8C).round(0.0, Y - 0.13, 0.0, 0.16, Y - 0.03, 0.225, 12, false, false).round(0.0, Y - 0.2, 0.0, 0.08, Y - 0.13, 0.16, 12, false, true);
		t.tint(0xB48C48).tile(PeopleTiles.METAL).round(0.0, Y - 0.032, 0.0, 0.232, Y + 0.032, 0.232, 12, true, true);

		for (int i = 0; i < 12; i++) {
			int from = t.quads();
			t.near().tint(0x5A4420).plain().sheet(-0.007, Y - 0.007, 0.007, Y + 0.007, 0.2245, true, false).turn(from, 1, i * 30.0F, 0.0, 0.0, 0.0);
		}

		// The lamp that is its eye, in a gimbal.
		t.mid().tint(DARK).tile(PeopleTiles.METAL);
		barrel(t, 0.0, Y + 0.02, 0.16, 0.236, 0.098, 0.104, 10, false, false);
		t.all().on(EYE).tint(0x6A6E74);
		barrel(t, 0.0, Y + 0.02, 0.13, 0.28, 0.07, 0.082, 10, false, false);
		t.tint(0x1A1A16).plain().sheet(-0.07, Y - 0.05, 0.07, Y + 0.09, 0.262, true, false);
		t.glow(InteriorScene.ANIM_SHIMMER).when(FigureModel.EXTRA_1).tintAlpha(0xFFFFE69A).tile(com.phiro.sabercraft.client.interior.tiles.Folk2Tiles.EYE_GLOW).sheet(-0.078, Y - 0.058, 0.078, Y + 0.098, 0.268, true, false).solid().when(FigureModel.ALWAYS);
		t.near().tint(0x8A5638).tile(PeopleTiles.METAL).bar(0.0, Y - 0.062, 0.283, 0.0, Y + 0.102, 0.283, 0.004).bar(-0.082, Y + 0.02, 0.283, 0.082, Y + 0.02, 0.283, 0.004);
		t.mid().tint(0x4E8A8C).tile(DroidsTiles.SHELL).block(-0.09, Y + 0.095, 0.2, 0.09, Y + 0.108, 0.33, 0.0, 0.0, 0.0, 0.0, Tailor.ALL);

		// A gauge on its belly, a card of notes behind glass at its side, a grille that hums.
		int from = t.quads();
		t.on(CASE).tint(0xB48C48).tile(PeopleTiles.METAL);
		barrel(t, 0.0, 0.0, 0.0, 0.022, 0.055, 0.052, 10, false, false);
		t.white().tile(DroidsTiles.DIAL).sheet(-0.05, -0.05, 0.05, 0.05, 0.018, true, false).turn(from, 0, 33.0F, 0.0, 0.0, 0.0).move(from, 0.0, Y - 0.105, 0.19);
		from = t.quads();
		t.near().white().tile(DroidsTiles.PAPER).sheet(-0.05, Y + 0.045, 0.05, Y + 0.125, 0.218, true, false).turn(from, 0, -14.0F, 0.0, Y + 0.085, 0.218).turn(from, 1, 60.0F, 0.0, 0.0, 0.0);
		from = t.quads();
		t.tint(0x8A8E92).tile(DroidsTiles.V7_GRILLE).sheet(-0.05, Y + 0.05, 0.05, Y + 0.12, 0.219, true, false).turn(from, 0, -14.0F, 0.0, Y + 0.085, 0.219).turn(from, 1, -60.0F, 0.0, 0.0, 0.0);

		// The mast: vane below, cups above.
		t.mid().tint(DARK).tile(PeopleTiles.METAL).round(0.0, Y + 0.2, 0.0, 0.05, Y + 0.235, 0.03, 8, true, false).tint(STEEL).bar(0.0, Y + 0.22, 0.0, 0.0, Y + 0.47, 0.0, 0.009, 0.007);
		t.on(VANE).tint(0xB48C48).bar(0.0, Y + 0.34, -0.15, 0.0, Y + 0.34, 0.17, 0.006).tint(0xC0462E).tile(DroidsTiles.SHELL);
		t.free(v(0.0, Y + 0.4, -0.2), v(0.0, Y + 0.29, -0.2), v(0.0, Y + 0.32, -0.08), v(0.0, Y + 0.36, -0.08)).free(v(0.0, Y + 0.36, -0.08), v(0.0, Y + 0.32, -0.08), v(0.0, Y + 0.29, -0.2), v(0.0, Y + 0.4, -0.2));
		t.tint(0xB48C48).tile(PeopleTiles.METAL).bar(0.0, Y + 0.34, 0.16, 0.0, Y + 0.34, 0.2, 0.018, 0.001);
		t.on(CUPS).tint(DARK).round(0.0, Y + 0.45, 0.0, 0.018, Y + 0.478, 0.012, 6, true, true);

		for (int i = 0; i < 3; i++) {
			from = t.quads();
			t.tint(STEEL).tile(PeopleTiles.METAL).bar(0.0, Y + 0.465, 0.0, 0.13, Y + 0.465, 0.0, 0.004);
			t.tint(i == 0 ? 0xC0462E : CREAM).tile(DroidsTiles.SHELL);
			barrel(t, 0.15, Y + 0.465, -0.022, 0.022, 0.012, 0.034, 6, false, true);
			int in = t.quads();
			t.tint(0x4A4A48);
			barrel(t, 0.15, Y + 0.465, -0.018, 0.022, 0.008, 0.031, 6, false, true);
			t.flip(in).turn(from, 1, i * 120.0F, 0.0, 0.0, 0.0);
		}

		// Two fans in rings, on short arms.
		for (int s = -1; s <= 1; s += 2) {
			double x = s * 0.33;
			t.mid().on(CASE).tint(STEEL).tile(PeopleTiles.METAL).bar(s * 0.2, Y + 0.04, 0.0, s * 0.245, Y + 0.04, 0.0, 0.022, 0.016);
			t.all().on(s < 0 ? POD_R : POD_L).tint(CREAM).tile(DroidsTiles.HATCH).round(x, Y + 0.005, 0.0, 0.108, Y + 0.075, 0.112, 10, false, false);
			from = t.quads();
			t.tint(0x6A6E74).round(x, Y + 0.005, 0.0, 0.1, Y + 0.075, 0.104, 10, false, false).flip(from);
			t.mid().tint(0x4E8A8C).tile(PeopleTiles.METAL).round(x, Y + 0.075, 0.0, 0.112, Y + 0.077, 0.104, 10, false, false);
			t.tint(DARK).bar(x - 0.1, Y + 0.02, 0.0, x + 0.1, Y + 0.02, 0.0, 0.006).bar(x, Y + 0.02, -0.1, x, Y + 0.02, 0.1, 0.006);
			// (The bone of the blades stands a little beside: they are written round their hub.)
			t.on(s < 0 ? FAN_R : FAN_L).tint(0x8A8E92).tile(PeopleTiles.METAL);
			double c = s * 0.3;

			for (int i = 0; i < 3; i++) {
				from = t.quads();
				t.free(v(c - 0.012, Y + 0.05, 0.012), v(c - 0.014, Y + 0.05, 0.094), v(c + 0.02, Y + 0.036, 0.094), v(c + 0.012, Y + 0.036, 0.012)).free(v(c + 0.012, Y + 0.036, 0.012), v(c + 0.02, Y + 0.036, 0.094), v(c - 0.014, Y + 0.05, 0.094), v(c - 0.012, Y + 0.05, 0.012)).turn(from, 1, i * 120.0F, c, 0.0, 0.0);
			}

			t.round(c, Y + 0.025, 0.0, 0.016, Y + 0.06, 0.012, 6, true, true);
			t.glow(InteriorScene.ANIM_BLINK).when(FigureModel.EXTRA_1).on(s < 0 ? POD_R : POD_L).tintAlpha(s < 0 ? 0xE08FE8A0 : 0xE0FF5038).plain().box(x + s * 0.106, Y + 0.03, -0.012, x + s * 0.12, Y + 0.05, 0.012).solid().when(FigureModel.ALWAYS);
		}

		// The sock: a ring, then three lengths, striped.
		t.mid().on(CASE).tint(0xB48C48).tile(PeopleTiles.METAL).bar(0.0, Y + 0.02, -0.2, 0.0, Y + 0.02, -0.235, 0.012);
		double[] r = {0.062, 0.054, 0.045, 0.034};

		for (int i = 0; i < 3; i++) {
			t.all().on(SOCK + i);
			double z0 = -0.225 - i * 0.13;

			for (int k = 0; k < 2; k++) {
				double p = Mth.lerp(k * 0.5, r[i], r[i + 1]);
				double q = Mth.lerp(k * 0.5 + 0.5, r[i], r[i + 1]);
				t.tint(k == 0 ? 0xD0502E : 0xF0EADA).tile(PeopleTiles.CANVAS);
				from = t.quads();
				barrel(t, 0.0, Y + 0.02, z0 - 0.065 * (k + 1), z0 - 0.065 * k, q, p, 6, false, false);
				int in = t.quads();
				barrel(t, 0.0, Y + 0.02, z0 - 0.065 * (k + 1), z0 - 0.065 * k, q - 0.002, p - 0.002, 6, false, false);
				t.flip(in);
			}
		}

		// What it lets down into the fog: a line with a glass bulb.
		t.mid().on(PLUMB).tint(DARK).tile(PeopleTiles.METAL).round(0.0, Y - 0.225, 0.0, 0.03, Y - 0.19, 0.045, 8, false, true).tint(STEEL).bar(0.0, Y - 0.22, 0.0, 0.0, Y - 0.36, 0.0, 0.0035);
		t.on(PLUMB_2).bar(0.0, Y - 0.24, 0.0, 0.0, Y - 0.37, 0.0, 0.003).tint(0xB48C48).round(0.0, Y - 0.38, 0.0, 0.018, Y - 0.36, 0.01, 6, true, false).tint(0x6A8A90).plain().round(0.0, Y - 0.43, 0.0, 0.011, Y - 0.38, 0.018, 6, false, true);
		t.glow(InteriorScene.ANIM_SLOW).when(FigureModel.EXTRA_1).tintAlpha(0xC08FE0F0).round(0.0, Y - 0.431, 0.0, 0.0115, Y - 0.3795, 0.0185, 6, false, true).solid().when(FigureModel.ALWAYS);
		return t.all().white().done();
	}
}
