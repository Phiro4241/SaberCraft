package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.DroidsTiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: the smallest one in the streets: a round thing of two hands' height that washes the stones
 * with two turning brushes, a tank of water on its back, a wiper before its eye, and a pennant on a
 * rod so that nobody treads on it.
 */
final class Brush extends Machine {
	private static final Frame FRAME = new Frame();
	private static final int BODY = FRAME.bone(0, 0.0, 0.1, 0.0);
	private static final int BRUSH_R = FRAME.bone(BODY, -0.115, 0.03, 0.15);
	private static final int BRUSH_L = FRAME.bone(BODY, 0.115, 0.03, 0.15);
	private static final int HEAD = FRAME.bone(BODY, 0.0, 0.215, 0.02);
	private static final int EYE = FRAME.bone(HEAD, 0.0, 0.275, 0.05);
	private static final int WIPER = FRAME.bone(EYE, 0.0, 0.243, 0.133);
	private static final int ROD = FRAME.bone(BODY, -0.09, 0.2, -0.13);
	private static final int ROD_2 = FRAME.bone(ROD, -0.09, 0.42, -0.13);
	private static final int FLAG = FRAME.bone(ROD_2, -0.09, 0.64, -0.13);
	private static final int WHEEL_R = FRAME.bone(0, -0.17, 0.055, -0.04);
	private static final int WHEEL_L = FRAME.bone(0, 0.17, 0.055, -0.04);

	private static final FigureModel[] MODELS = new FigureModel[PAINTS.length];

	private float work;
	private float spin;
	private float bend;
	private float bendV;
	private float wipe;
	/** Its own small rounds on the spot: where, and which way (left, ahead, degrees). */
	private float ox;
	private float oz;
	private float oyaw;
	private float gone;

	Brush(int seed) {
		super(FRAME, seed);
	}

	@Override
	protected FigureModel model(int number) {
		int paint = Math.floorMod(number * 3 + 1, PAINTS.length);

		if (MODELS[paint] == null) {
			MODELS[paint] = make(PAINTS[paint]);
		}

		return MODELS[paint];
	}

	@Override
	protected float tread() {
		return 0.14F;
	}

	@Override
	protected float tall() {
		return 0.25F;
	}

	@Override
	protected void solve(ActorView a) {
		float t = this.t;
		float dt = this.dt;
		float speed = Math.abs(this.ahead);
		boolean cleans = this.is("sweep", "scrub") && this.heed < 0.4F;
		this.work = ease(this.work, cleans ? 1.0F : 0.0F, dt * 2.0F);
		float whirl = Math.max(this.work, speed > 0.2F ? 0.7F : 0.06F);
		this.spin = (this.spin + dt * 620.0F * whirl) % 360.0F;
		// Small loops about its place, as of somebody who has found a stain.
		float p = t * 0.9F;
		float k = this.work;
		float x = 0.2F * Mth.sin(p) * k;
		float z = 0.13F * Mth.sin(p * 2.0F) * k;
		float dx = x - this.ox;
		float dz = z - this.oz;
		this.ox = x;
		this.oz = z;
		float way = Mth.sqrt(dx * dx + dz * dz);

		if (way > 1.0E-4F && k > 0.05F) {
			float aim = (float) Math.toDegrees(Math.atan2(dx, dz));
			this.oyaw += Mth.wrapDegrees(aim - this.oyaw) * Math.min(1.0F, dt * 7.0F);
		} else {
			this.oyaw += Mth.wrapDegrees(-this.oyaw) * Math.min(1.0F, dt * 5.0F);
		}

		this.gone += way;
		this.root();
		Rig.child(this.m, 0, 0, x, 0.0F, z);
		this.yaw(0, this.oyaw);
		this.place(BODY, 0.0F, 0.0015F * Mth.sin(this.spin * 0.21F) * whirl + this.bump * 0.03F, 0.0F);
		this.pitch(BODY, Mth.clamp(this.push * -1.2F, -7.0F, 7.0F) + this.voice * 3.0F * Mth.sin(t * 7.0F) - 5.0F * this.heed);
		this.roll(BODY, this.bump * 12.0F * Mth.sin(t * 25.0F) + this.broken * 14.0F);
		this.place(BRUSH_R);
		this.yaw(BRUSH_R, this.spin);
		this.place(BRUSH_L);
		this.yaw(BRUSH_L, -this.spin + 20.0F);
		this.place(HEAD);
		this.yaw(HEAD, (this.look + (this.is("shakehead") ? 26.0F * Mth.sin(t * 8.0F) : 0.0F)) * (1.0F - 0.7F * k));
		this.place(EYE, 0.0F, 0.012F * this.heed, 0.0F);
		this.pitch(EYE, Mth.clamp(this.down, -42.0F, 30.0F) * (1.0F - k) + 14.0F * k + 24.0F * this.asleep);
		// The wiper: twice, now and then; while it works all the time.
		float w = this.sinceTurn(4.6F);
		boolean wipes = k > 0.4F || w < 1.0F;
		this.wipe = ease(this.wipe, wipes ? 52.0F * Mth.sin(t * (k > 0.4F ? 7.0F : 12.6F)) : -52.0F, dt * 20.0F);
		this.place(WIPER);
		this.roll(WIPER, this.wipe);
		this.bendV += ((this.push * -4.0F - this.ahead * 5.0F - this.bend) * 90.0F - this.bendV * 5.0F) * dt;
		this.bend = Mth.clamp(this.bend + this.bendV * dt, -40.0F, 40.0F);
		this.place(ROD);
		this.pitch(ROD, this.bend * 0.4F);
		this.place(ROD_2);
		this.pitch(ROD_2, this.bend * 0.6F);
		this.place(FLAG);
		this.yaw(FLAG, 14.0F * Mth.sin(t * 2.7F) + 9.0F * Mth.sin(t * 5.9F));
		this.place(WHEEL_R);
		this.wheel(WHEEL_R, 0.055F, -0.17F);
		this.pitch(WHEEL_R, this.gone / 0.055F * Mth.RAD_TO_DEG % 360.0F);
		this.place(WHEEL_L);
		this.wheel(WHEEL_L, 0.055F, 0.17F);
		this.pitch(WHEEL_L, this.gone / 0.055F * Mth.RAD_TO_DEG % 360.0F);
	}

	@Override
	protected void lights(MeshBuilder b, ActorView a, float[] w) {
		if (this.work > 0.3F || Math.abs(this.ahead) > 0.3F && this.broken < 0.5F) {
			// Foam before its brushes.
			for (int i = 0; i < 5; i++) {
				float f = this.t * 0.8F + i * 0.2F;
				int n = Mth.floor(f);
				f -= n;
				float side = (Motion.hash(this.seed + n, i) - 0.5F) * 0.42F;
				float[] p = this.point(w, BODY, side, 0.012, 0.2 + 0.07 * Motion.hash(this.seed + n, i + 9));
				float size = 0.018F + 0.02F * Motion.hash(n, i + 4);
				Sparks.puff(b, MeshBuilder.Layer.GLASS, PeopleTiles.SMOKE, p[0], p[1], p[2], size * (0.6F + f), i, alpha(0.75F * (1.0F - f) * Math.min(1.0F, f * 8.0F), 0xF2F8FA));
			}
		}
	}

	private static FigureModel make(int paint) {
		Tailor t = FRAME.tailor();
		// A rubber skirt, a round shell, a rim of brass.
		t.all().solid().on(BODY).tint(0x2B2C2F).tile(DroidsTiles.HOSE).round(0.0, 0.028, 0.0, 0.196, 0.07, 0.2, 12, false, true);
		t.tint(paint).cloth(DroidsTiles.SHELL, 0.32F).round(0.0, 0.075, 0.0, 0.2, 0.15, 0.192, 12, false, true).round(0.0, 0.15, 0.0, 0.19, 0.205, 0.11, 12, true, false);
		t.mid().tint(0xB48C48).tile(PeopleTiles.METAL).round(0.0, 0.066, 0.0, 0.207, 0.078, 0.207, 12, true, true);
		t.near().tint(0x34363A);

		for (int i = 0; i < 12; i++) {
			// Screws round the shell.
			int from = t.quads();
			t.plain().sheet(-0.005, 0.108, 0.005, 0.118, 0.1885, true, false).turn(from, 1, i * 30.0F, 0.0, 0.0, 0.0);
		}

		// The front: a warning strip, two arms that hold the brushes.
		int from = t.quads();
		t.mid().white().part(DroidsTiles.HAZARD, 0.0F, 0.0F, 1.0F, 0.4F).sheet(-0.049, 0.086, 0.049, 0.126, 0.1905, true, false);

		for (int side = -1; side <= 1; side += 2) {
			t.mid().tint(0x6A6E74).tile(PeopleTiles.METAL).bar(side * 0.09, 0.09, 0.1, side * 0.115, 0.072, 0.15, 0.014).round(side * 0.115, 0.034, 0.15, 0.02, 0.085, 0.016, 6, true, false);
			t.all().on(side < 0 ? BRUSH_R : BRUSH_L).white().tile(DroidsTiles.BRISTLES);
			double r = 0.118;
			double x = side * 0.115;
			t.free(v(x - r, 0.03, 0.15 - r), v(x - r, 0.03, 0.15 + r), v(x + r, 0.03, 0.15 + r), v(x + r, 0.03, 0.15 - r));
			t.mid().tint(0x8C7C50).tile(DroidsTiles.V7_TIRE).round(x, 0.003, 0.15, 0.112, 0.029, 0.07, 10, false, false);
			t.on(BODY);
		}

		// The tank behind: a glass one, half full, with a tap and a hose.
		t.all().tint(0x3E4448).tile(PeopleTiles.METAL).box(-0.1, 0.15, -0.17, 0.1, 0.168, -0.07).box(-0.1, 0.262, -0.17, 0.1, 0.276, -0.07);
		t.tint(0x4E8CA0).tile(PeopleTiles.PLATE).box(-0.088, 0.168, -0.16, 0.088, 0.225, -0.08);
		t.mid().glow(InteriorScene.ANIM_SHIMMER).tintAlpha(0x5090D8E8).plain().box(-0.092, 0.168, -0.164, 0.092, 0.262, -0.076, Tailor.SIDES).solid();
		t.near().tint(0xB48C48).tile(PeopleTiles.METAL).round(0.05, 0.276, -0.12, 0.018, 0.292, 0.016, 6, true, false).tint(0x7A4030).tile(DroidsTiles.HOSE);
		hose(t, 0.085, 0.18, -0.12, 0.2, 0.2, -0.02, 0.13, 0.1, 0.13, 0.008, 5);

		// The turning head: a collar, a small box, the eye with its wiper.
		t.all().on(HEAD).tint(0x4A4E54).tile(PeopleTiles.METAL).round(0.0, 0.2, 0.02, 0.07, 0.232, 0.062, 8, true, false);
		t.on(EYE).tint(paint).tile(DroidsTiles.HATCH).block(-0.062, 0.232, -0.01, 0.062, 0.322, 0.095, 0.014, 0.014, 0.006, 0.006, Tailor.ALL);
		lens(t, 0.0, 0.278, 0.09, 0.034, 0.04, 0x8FE8F0, InteriorScene.ANIM_SHIMMER);
		t.near().on(WIPER).tint(0x1E2022).tile(PeopleTiles.METAL).box(-0.0035, 0.243, 0.1335, 0.0035, 0.312, 0.1375).box(-0.008, 0.238, 0.13, 0.008, 0.25, 0.139);
		t.on(EYE).glow(InteriorScene.ANIM_FLICKER).when(FigureModel.SPEAKS).tintAlpha(0xD08FE8F0).plain().box(-0.064, 0.25, 0.03, 0.064, 0.256, 0.06).solid().when(FigureModel.ALWAYS);
		// The rod with its pennant.
		t.mid().on(ROD).tint(0x8A8E92).tile(PeopleTiles.METAL).round(-0.09, 0.17, -0.13, 0.013, 0.215, 0.01, 6, true, false).bar(-0.09, 0.2, -0.13, -0.09, 0.424, -0.13, 0.0045);
		t.on(ROD_2).bar(-0.09, 0.418, -0.13, -0.09, 0.665, -0.13, 0.004, 0.0032);
		t.all().on(FLAG).tint(0xE86A2C).tile(PeopleTiles.CANVAS);
		t.free(v(-0.09, 0.66, -0.13), v(-0.09, 0.57, -0.13), v(-0.09, 0.61, -0.2), v(-0.09, 0.625, -0.24)).free(v(-0.09, 0.625, -0.24), v(-0.09, 0.61, -0.2), v(-0.09, 0.57, -0.13), v(-0.09, 0.66, -0.13));

		for (int side = -1; side <= 1; side += 2) {
			t.mid().on(side < 0 ? WHEEL_R : WHEEL_L).tint(0x9A9894).tile(DroidsTiles.V7_TIRE);
			drum(t, side * 0.17 - 0.018, side * 0.17 + 0.018, 0.055, -0.04, 0.055, 0.055, 8, false, false);
			from = t.quads();
			t.white().tile(DroidsTiles.V7_HUB).sheet(-0.054, -0.054, 0.054, 0.054, 0.1865, true, false).turn(from, 1, side * 90.0F, 0.0, 0.0, 0.0).move(from, 0.0, 0.055, -0.04);
		}

		return t.all().white().done();
	}
}
