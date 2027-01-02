package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.DroidsTiles;
import com.phiro.sabercraft.client.interior.tiles.Folk2Tiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: the stacker of the docks: a heavy cart on three wheels with a mast and a fork, a weight
 * behind and a flat head on a bent neck that peers past its load, now left, now right.
 */
final class Lifter extends Machine {
	private static final Frame FRAME = new Frame();
	private static final int BODY = FRAME.bone(0, 0.0, 0.2, -0.1);
	private static final int MAST = FRAME.bone(BODY, 0.0, 0.1, 0.13);
	private static final int FORK = FRAME.bone(MAST, 0.0, 0.1, 0.16);
	private static final int NECK = FRAME.bone(BODY, 0.0, 0.84, -0.1);
	private static final int HEAD = FRAME.bone(NECK, 0.0, 1.12, -0.04);
	private static final int LID = FRAME.bone(HEAD, 0.0, 1.2, 0.05);
	private static final int BEACON = FRAME.bone(BODY, -0.21, 0.79, -0.33);
	private static final int WHEEL_R = FRAME.bone(0, -0.32, 0.14, 0.02);
	private static final int WHEEL_L = FRAME.bone(0, 0.32, 0.14, 0.02);
	private static final int STEER = FRAME.bone(0, 0.0, 0.2, -0.36);
	private static final int WHEEL_B = FRAME.bone(STEER, 0.0, 0.1, -0.36);

	/** The crate on its fork. */
	private static final int G_LOAD = 10;
	private static final int DARK = 0x33353A;
	private static final int STEEL = 0x9AA0A6;

	private static final FigureModel[] MODELS = new FigureModel[PAINTS.length];

	private float high;
	private float peer;
	private float nod;
	private float steer;

	Lifter(int seed) {
		super(FRAME, seed);
	}

	@Override
	protected FigureModel model(int number) {
		int paint = Math.floorMod(number * 3, PAINTS.length);

		if (MODELS[paint] == null) {
			MODELS[paint] = make(PAINTS[paint]);
		}

		return MODELS[paint];
	}

	@Override
	protected float tread() {
		return 0.3F;
	}

	@Override
	protected float curious() {
		return 50.0F;
	}

	@Override
	protected int groups(ActorView a) {
		return this.awake() | (loaded(a) ? 1 << G_LOAD : 0);
	}

	private static boolean loaded(ActorView a) {
		return a.held().startsWith("crate") || a.act().equals("haul") || a.act().equals("hoist") || a.act().equals("carry");
	}

	@Override
	protected void solve(ActorView a) {
		float t = this.t;
		float dt = this.dt;
		float speed = Math.abs(this.ahead);
		boolean load = loaded(a);
		boolean stacks = this.is("haul", "hoist", "open", "count");
		// Up, a moment there, down again: as if it had a shelf to fill.
		float turn = this.sinceTurn(8.0F);
		float lift = stacks ? 0.62F * step(0.6F, 3.0F, turn) * (1.0F - step(4.6F, 7.0F, turn)) : load ? 0.07F + Math.min(0.03F, speed * 0.02F) : this.idle() && this.hash(this.turnOf(8.0F), 5) > 0.7F ? 0.2F * Motion.bell(1.0F, 2.0F, 2.6F, 3.6F, turn) : 0.0F;
		this.high = ease(this.high, lift, dt * 4.0F);
		boolean waves = this.is("wave", "salute", "beckon");
		this.nod = ease(this.nod, this.voice * 7.0F * Mth.sin(t * 5.4F) + (this.is("nod") || waves ? 9.0F * Mth.sin(t * 6.5F) : 0.0F) + (this.is("dance", "hum", "sing", "laugh") ? 8.0F * Mth.sin(t * 6.8F) : 0.0F), dt * 16.0F);
		// It looks past what it carries.
		float side = load && (speed > 0.2F || stacks) ? (this.hash(this.turnOf(3.3F), 8) > 0.5F ? 1.0F : -1.0F) : Mth.clamp(this.look / 60.0F, -0.8F, 0.8F);
		this.peer = ease(this.peer, side, dt * 4.0F);
		float shake = Mth.clamp(speed * 0.003F, 0.0F, 0.005F) * Mth.sin(this.rolled * 37.0F);

		this.root();
		this.place(BODY, 0.0F, shake, 0.0F);
		this.pitch(BODY, Mth.clamp(this.push * -0.7F, -4.0F, 4.0F) + this.high * 1.8F + this.broken * 7.0F);
		this.roll(BODY, this.bump * 5.0F * Mth.sin(t * 24.0F) + Mth.clamp(this.turning * speed * 0.006F, -3.0F, 3.0F));
		this.place(MAST);
		this.pitch(MAST, load ? -3.0F : 0.0F);
		this.place(FORK, 0.0F, this.high, 0.0F);
		this.place(NECK);
		this.roll(NECK, -this.peer * 24.0F * (1.0F - this.asleep));
		this.pitch(NECK, 6.0F + 34.0F * this.asleep + 5.0F * this.heed);
		this.place(HEAD);
		this.roll(HEAD, this.peer * 15.0F);
		this.yaw(HEAD, Mth.clamp(this.look, -110.0F, 110.0F) + (this.is("shakehead") ? 24.0F * Mth.sin(t * 7.0F) : 0.0F));
		this.pitch(HEAD, Mth.clamp(this.down, -40.0F, 45.0F) - 6.0F + this.nod + (load && speed < 0.2F ? 12.0F : 0.0F));
		this.place(LID);
		float beat = t * 0.24F;
		this.pitch(LID, beat - Mth.floor(beat) < 0.04F ? 62.0F : 8.0F + 46.0F * this.asleep - 14.0F * this.heed);
		this.place(BEACON);
		this.yaw(BEACON, t * 260.0F % 360.0F);
		this.place(WHEEL_R);
		this.wheel(WHEEL_R, 0.14F, -0.32F);
		this.place(WHEEL_L);
		this.wheel(WHEEL_L, 0.14F, 0.32F);
		this.steer = ease(this.steer, Mth.clamp(this.turning * (speed > 0.3F ? -0.35F : -0.8F), -70.0F, 70.0F), dt * 9.0F);
		this.place(STEER);
		this.yaw(STEER, this.steer);
		this.place(WHEEL_B);
		this.pitch(WHEEL_B, this.rolled / 0.1F * Mth.RAD_TO_DEG % 360.0F);
	}

	@Override
	protected void lights(MeshBuilder b, ActorView a, float[] w) {
		if (this.asleep > 0.5F || this.broken > 0.5F) {
			return;
		}

		if (Math.abs(this.ahead) > 0.15F || this.high > 0.12F) {
			// The turning lamp: it only shines when it looks at one.
			float[] p = this.point(w, BEACON, -0.21, 0.845, -0.33);
			float k = Math.max(0.0F, Mth.sin(this.t * 260.0F * Mth.DEG_TO_RAD));
			Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, p[0], p[1], p[2], 0.08F + 0.16F * k, 0.0F, alpha(0.2F + 0.6F * k, 0xFFA040));
		}

		float[] e = this.point(w, HEAD, -0.05, 1.15, 0.1);
		Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, e[0], e[1], e[2], 0.12F, 0.0F, alpha(0.24F, 0xFFD08A));
	}

	private static FigureModel make(int paint) {
		Tailor t = FRAME.tailor();
		// The floor of it, the weight behind, the case in front.
		t.all().solid().on(BODY).tint(DARK).tile(PeopleTiles.METAL).box(-0.25, 0.09, -0.44, 0.25, 0.2, 0.08);
		t.tint(paint).tile(DroidsTiles.SHELL).block(-0.29, 0.2, -0.46, 0.29, 0.62, -0.17, 0.05, 0.05, 0.0, 0.0, Tailor.ALL & ~Tailor.BOTTOM);
		t.block(-0.21, 0.2, -0.17, 0.21, 0.86, 0.06, 0.03, 0.03, 0.0, 0.0, Tailor.ALL & ~Tailor.BOTTOM & ~Tailor.FRONT);
		t.tint(0x4A4C50).tile(DroidsTiles.V7_FRAME).block(-0.21, 0.2, -0.17, 0.21, 0.86, 0.06, 0.03, 0.03, 0.0, 0.0, Tailor.FRONT);
		int from = t.quads();
		t.mid().white().tile(DroidsTiles.HAZARD);
		panel(t, -0.24, 0.23, 0.24, 0.34, 0.459, 0.01, 0.004);
		t.tint(paint).tile(DroidsTiles.HATCH);
		panel(t, -0.13, 0.36, 0.13, 0.57, 0.44, 0.02, 0.006);
		t.near().tint(0x3A1410).plain().box(-0.25, 0.38, 0.43, -0.18, 0.41, 0.462).box(0.18, 0.38, 0.43, 0.25, 0.41, 0.462).glow(InteriorScene.ANIM_SLOW).when(FigureModel.EXTRA_1).tintAlpha(0xD0FF5038).box(-0.252, 0.378, 0.43, -0.178, 0.412, 0.464).box(0.178, 0.378, 0.43, 0.252, 0.412, 0.464);
		t.solid().when(FigureModel.ALWAYS).turn(from, 1, 180.0F, 0.0, 0.0, 0.0);

		for (int side = -1; side <= 1; side += 2) {
			// Slats before the engine.
			from = t.quads();
			double x0 = side > 0 ? 0.2 : -0.38;
			double x1 = x0 + 0.18;
			t.mid().tint(0x26282C).plain().sheet(x0, 0.26, x1, 0.46, 0.2895, true, false).near().tint(STEEL).tile(PeopleTiles.METAL);

			for (int i = 0; i < 6; i++) {
				t.free(v(x0, 0.29 + i * 0.031, 0.289), v(x0, 0.268 + i * 0.031, 0.3), v(x1, 0.268 + i * 0.031, 0.3), v(x1, 0.29 + i * 0.031, 0.289));
			}

			t.turn(from, 1, side * 90.0F, 0.0, 0.0, 0.0);
			t.mid().tint(paint).tile(DroidsTiles.SHELL).block(side * 0.21, 0.27, -0.12, side * 0.39, 0.3, 0.16, 0.0, 0.03, 0.0, 0.0, Tailor.ALL);
			t.white().tile(DroidsTiles.HAZARD).box(Math.min(side * 0.21, side * 0.392), 0.235, 0.155, Math.max(side * 0.21, side * 0.392), 0.3, 0.168);
			t.near().tint(0x2E3034).tile(DroidsTiles.HOSE);
			hose(t, side * 0.215, 0.7, -0.04, side * 0.3, 0.6, 0.02, side * 0.17, 0.36, 0.1, 0.014, 5);
		}

		// Lamps and a gauge on the case, bars over the weight to hold on to.
		t.near().white().tile(DroidsTiles.DIAL).sheet(0.05, 0.72, 0.15, 0.82, 0.062, true, false);
		int[] lamps = {0xFF6A48, 0xFFC04A, 0x8FE8A0};

		for (int i = 0; i < 3; i++) {
			t.glow(i == 1 ? InteriorScene.ANIM_BLINK : InteriorScene.ANIM_PULSE).when(FigureModel.EXTRA_1).tintAlpha(0xF0000000 | lamps[i]).plain().sheet(-0.14 + i * 0.05, 0.76, -0.112 + i * 0.05, 0.788, 0.0625, true, false).solid().when(FigureModel.ALWAYS);
		}

		t.mid().tint(DARK).tile(PeopleTiles.METAL).bar(0.2, 0.6, -0.4, 0.2, 0.76, -0.38, 0.013).bar(0.2, 0.76, -0.38, 0.2, 0.76, -0.16, 0.013);
		// The turning lamp.
		t.bar(-0.21, 0.58, -0.33, -0.21, 0.79, -0.33, 0.012).round(-0.21, 0.785, -0.33, 0.04, 0.805, 0.04, 6, true, false);
		t.on(BEACON).tint(0x8A4A14).plain().round(-0.21, 0.805, -0.33, 0.032, 0.87, 0.026, 6, true, false).glow(0).when(FigureModel.EXTRA_1).tintAlpha(0xE0FFA040).box(-0.232, 0.812, -0.302, -0.188, 0.86, -0.3, Tailor.FRONT).solid().when(FigureModel.ALWAYS);

		// The mast: rails, crossbars, the ram and two chains.
		t.all().on(MAST).tint(0xC8963A).tile(PeopleTiles.METAL);

		for (int side = -1; side <= 1; side += 2) {
			t.box(side * 0.165 - 0.02, 0.06, 0.1, side * 0.165 + 0.02, 1.04, 0.15);
			t.near().tint(0x6A6C70).bar(side * 0.07, 0.14, 0.13, side * 0.07, 1.0, 0.13, 0.007).all().tint(0xC8963A);
		}

		t.mid().box(-0.185, 1.0, 0.095, 0.185, 1.05, 0.155).box(-0.145, 0.52, 0.1, 0.145, 0.56, 0.12).tint(0x55585E).round(0.0, 0.08, 0.115, 0.028, 0.6, 0.028, 8, false, false).tint(0xD4D8DA).round(0.0, 0.6, 0.115, 0.016, 1.0, 0.016, 6, false, false);
		t.near().tint(DARK);
		drum(t, -0.09, -0.05, 1.02, 0.128, 0.034, 0.034, 8, true, true);
		drum(t, 0.05, 0.09, 1.02, 0.128, 0.034, 0.034, 8, true, true);
		// The carriage with its two tines.
		t.all().on(FORK).tint(paint).tile(DroidsTiles.HATCH).box(-0.22, 0.12, 0.155, 0.22, 0.2, 0.18).box(-0.22, 0.3, 0.155, 0.22, 0.36, 0.18);
		t.mid().white().tile(DroidsTiles.HAZARD).box(-0.02, 0.2, 0.158, 0.02, 0.3, 0.177);

		for (int side = -1; side <= 1; side += 2) {
			t.all().tint(0x6E7278).tile(PeopleTiles.METAL).box(side * 0.12 - 0.028, 0.07, 0.18, side * 0.12 + 0.028, 0.36, 0.2).block(side * 0.12 - 0.028, 0.055, 0.18, side * 0.12 + 0.028, 0.08, 0.56, 0.0, 0.0, 0.0, 0.0, Tailor.ALL);
		}

		// What is on it: a crate with a rope round it.
		t.mid().when(G_LOAD).tint(0xC49A62).tile(PeopleTiles.CRATE).box(-0.22, 0.082, 0.205, 0.22, 0.45, 0.55).near().tint(0x7A5A38).tile(PeopleTiles.WOOD).box(-0.23, 0.39, 0.202, 0.23, 0.43, 0.56, Tailor.SIDES).box(-0.23, 0.1, 0.202, 0.23, 0.14, 0.56, Tailor.SIDES);
		t.tint(0xB8A070).tile(PeopleTiles.ROPE).box(-0.236, 0.08, 0.36, 0.236, 0.456, 0.39);
		t.far().tint(0xB08A56).tile(PeopleTiles.CRATE).box(-0.22, 0.082, 0.205, 0.22, 0.45, 0.55).when(FigureModel.ALWAYS);

		// The neck and the flat head.
		t.mid().on(BODY).tint(DARK).tile(PeopleTiles.METAL).round(0.0, 0.82, -0.1, 0.07, 0.875, 0.06, 8, true, false);
		t.all().on(NECK).tint(0x8A8E92).tile(DroidsTiles.HOSE).bar(0.0, 0.83, -0.1, 0.0, 0.99, -0.11, 0.032).bar(0.0, 0.99, -0.11, 0.0, 1.125, -0.04, 0.032, 0.026);
		t.on(HEAD).tint(paint).tile(DroidsTiles.SHELL).block(-0.17, 1.075, -0.08, 0.17, 1.225, 0.075, 0.03, 0.03, 0.01, 0.02, Tailor.ALL);
		t.mid().tint(0x1C1E22).tile(PeopleTiles.PLATE).box(-0.15, 1.09, 0.055, 0.15, 1.2, 0.082);
		lens(t, -0.065, 1.148, 0.078, 0.047, 0.045, 0xFFC880, InteriorScene.ANIM_SHIMMER);
		lens(t, 0.075, 1.14, 0.078, 0.03, 0.035, 0xFF8A50, InteriorScene.ANIM_BLINK);
		t.near().tint(DARK).tile(PeopleTiles.METAL);
		drum(t, 0.165, 0.185, 1.15, -0.01, 0.04, 0.034, 8, true, false);
		drum(t, -0.185, -0.165, 1.15, -0.01, 0.034, 0.04, 8, false, true);
		t.glow(InteriorScene.ANIM_FLICKER).when(FigureModel.SPEAKS).tintAlpha(0xD0FFC880).plain().sheet(-0.03, 1.095, 0.03, 1.103, 0.0835, true, false).solid().when(FigureModel.ALWAYS);
		t.mid().on(LID).tint(paint).tile(DroidsTiles.SHELL).box(-0.155, 1.196, 0.05, 0.155, 1.208, 0.165);

		// Its wheels.
		for (int bone : new int[] {WHEEL_R, WHEEL_L}) {
			double s = bone == WHEEL_R ? -1.0 : 1.0;
			t.all().on(bone).tint(0xB0AEAA).tile(DroidsTiles.V7_TIRE);
			drum(t, Math.min(s * 0.27, s * 0.37), Math.max(s * 0.27, s * 0.37), 0.14, 0.02, 0.14, 0.14, 12, false, false);
			from = t.quads();
			t.tint(0xC8C4BC).tile(DroidsTiles.V7_HUB).sheet(-0.139, -0.139, 0.139, 0.139, 0.366, true, false).turn(from, 1, (float) (s * 90.0), 0.0, 0.0, 0.0).move(from, 0.0, 0.14, 0.02);
			t.near().tint(paint).tile(PeopleTiles.METAL);
			drum(t, Math.min(s * 0.364, s * 0.384), Math.max(s * 0.364, s * 0.384), 0.14, 0.02, 0.034, 0.034, 6, s > 0, s < 0);
		}

		t.mid().on(STEER).tint(DARK).tile(PeopleTiles.METAL).box(-0.07, 0.19, -0.42, 0.07, 0.21, -0.3).box(-0.062, 0.09, -0.38, -0.05, 0.2, -0.34).box(0.05, 0.09, -0.38, 0.062, 0.2, -0.34);
		t.all().on(WHEEL_B).tint(0xA8A6A2).tile(DroidsTiles.V7_TIRE);
		drum(t, -0.045, 0.045, 0.1, -0.36, 0.1, 0.1, 10, true, true);
		return t.white().done();
	}
}
