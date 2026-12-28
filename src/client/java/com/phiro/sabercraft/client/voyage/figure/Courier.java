package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.DroidsTiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: the post: a droid on one single wheel, which leans into its bends like a cyclist and never
 * quite stands still, two satchels at its sides, rolled papers in a quiver, and a cap with a badge.
 */
final class Courier extends Machine {
	private static final Frame FRAME = new Frame();
	private static final double R = 0.2;
	private static final int WHEEL = FRAME.bone(0, 0.0, R, 0.0);
	private static final int BODY = FRAME.bone(0, 0.0, R, 0.0);
	private static final int NECK = FRAME.bone(BODY, 0.0, 0.78, 0.02);
	private static final int HEAD = FRAME.bone(NECK, 0.0, 0.88, 0.04);
	private static final int LID = FRAME.bone(HEAD, 0.0, 0.985, 0.11);
	private static final int BAG_R = FRAME.bone(BODY, -0.12, 0.7, 0.0);
	private static final int BAG_L = FRAME.bone(BODY, 0.12, 0.7, 0.0);
	private static final int ARM = FRAME.bone(BODY, -0.125, 0.76, 0.06);
	private static final int FORE = FRAME.bone(ARM, -0.125, 0.56, 0.06);
	private static final int HAND = FRAME.bone(FORE, -0.125, 0.37, 0.06);
	private static final int WING_R = FRAME.bone(HEAD, -0.085, 0.92, 0.01);
	private static final int WING_L = FRAME.bone(HEAD, 0.085, 0.92, 0.01);

	/** The letter in its hand. */
	private static final int G_LETTER = 10;
	private static final int DARK = 0x35373C;
	private static final int STEEL = 0xA2A6AA;
	private static final int[] CLOTH = {0xA8432F, 0x3C6478, 0x6E7A3C};

	private static final FigureModel[] MODELS = new FigureModel[CLOTH.length];

	private float lean;
	private float bank;
	private float out;
	private float swing;
	private float swingV;

	Courier(int seed) {
		super(FRAME, seed);
	}

	@Override
	protected FigureModel model(int number) {
		int n = Math.floorMod(number, CLOTH.length);

		if (MODELS[n] == null) {
			MODELS[n] = make(CLOTH[n]);
		}

		return MODELS[n];
	}

	@Override
	protected float tread() {
		return 0.1F;
	}

	@Override
	protected float curious() {
		return 70.0F;
	}

	@Override
	protected int groups(ActorView a) {
		return this.awake() | (this.out > 0.3F ? 1 << G_LETTER : 0);
	}

	@Override
	protected void solve(ActorView a) {
		float t = this.t;
		float dt = this.dt;
		float still = 1.0F - Mth.clamp(Math.abs(this.ahead) * 1.4F, 0.0F, 1.0F);
		float awake = 1.0F - Math.max(this.asleep, this.broken);
		// On the spot it rolls to and fro under itself, for it would fall over.
		float sway = still * awake * (0.045F * Mth.sin(t * 1.9F) + 0.018F * Mth.sin(t * 3.3F + 1.0F));
		float swayV = still * awake * (0.0855F * Mth.cos(t * 1.9F) + 0.06F * Mth.cos(t * 3.3F + 1.0F));
		this.lean = ease(this.lean, Mth.clamp(this.ahead * 5.0F + this.push * 2.2F, -20.0F, 26.0F) + swayV * -26.0F, dt * 9.0F);
		this.bank = ease(this.bank, Mth.clamp(this.turning * this.ahead * 0.055F, -24.0F, 24.0F) + this.bump * 14.0F * Mth.sin(t * 19.0F) + still * awake * 1.6F * Mth.sin(t * 1.1F), dt * 7.0F);
		boolean gives = this.is("knock", "serve", "trade", "give", "write", "read", "point", "think");
		boolean waves = this.is("wave", "salute", "beckon");
		this.out = ease(this.out, gives || waves ? 1.0F : 0.0F, dt * 5.0F);

		this.root();
		// (It leans about where its wheel touches the ground; asleep, against nothing in particular.)
		this.roll(0, this.bank + this.asleep * 13.0F + this.broken * 74.0F);
		this.place(WHEEL, 0.0F, 0.0F, sway);
		this.pitch(WHEEL, (this.rolled + sway) / (float) R * Mth.RAD_TO_DEG % 360.0F);
		this.place(BODY, 0.0F, 0.0F, sway);
		this.pitch(BODY, this.lean + this.voice * 4.0F * Mth.sin(t * 5.0F));
		// The satchels fly up a little when it goes over something or turns sharply.
		this.swingV += ((this.turning * 0.1F - this.swing) * 80.0F - this.swingV * 6.0F) * dt;
		this.swing = Mth.clamp(this.swing + this.swingV * dt, -26.0F, 26.0F);
		float flap = 2.0F * Mth.sin(this.rolled * 9.0F) * Math.min(1.0F, Math.abs(this.ahead));
		this.place(BAG_R);
		this.roll(BAG_R, -Math.max(0.0F, 2.0F - this.swing * 0.6F + flap));
		this.place(BAG_L);
		this.roll(BAG_L, Math.max(0.0F, 2.0F + this.swing * 0.6F - flap));

		float nods = this.is("nod") ? 11.0F * Mth.sin(t * 7.0F) : 0.0F;
		this.place(NECK);
		this.pitch(NECK, -this.lean * 0.6F);
		this.place(HEAD);
		this.yaw(HEAD, this.look + (this.is("shakehead") ? 28.0F * Mth.sin(t * 8.0F) : 0.0F));
		this.pitch(HEAD, Mth.clamp(this.down, -40.0F, 40.0F) - this.lean * 0.4F + nods + 26.0F * this.asleep + (gives ? 12.0F * (1.0F - this.heed) : 0.0F));
		this.roll(HEAD, this.bank * -0.6F + this.heed * 6.0F * (this.hash(this.turnOf(2.7F), 3) - 0.5F) * 2.0F);
		float beat = t * 0.29F + 0.3F;
		this.place(LID);
		this.pitch(LID, beat - Mth.floor(beat) < 0.045F || this.asleep > 0.5F ? 68.0F : 0.0F);
		// Two small vanes at its head tell what it thinks of all this.
		float mood = 14.0F + 16.0F * Math.min(1.0F, this.ahead * 0.4F) - 22.0F * this.heed + 10.0F * this.voice * Mth.sin(t * 9.0F) + 60.0F * this.asleep;
		this.place(WING_R);
		this.pitch(WING_R, -mood);
		this.place(WING_L);
		this.pitch(WING_L, -mood + 6.0F * Mth.sin(t * 0.8F));

		float up = waves ? 128.0F : this.is("write", "read", "think") ? 46.0F : 72.0F + 6.0F * Mth.sin(t * 2.0F);
		this.place(ARM);
		this.pitch(ARM, -Mth.lerp(this.out, -6.0F + this.lean * 0.6F, up));
		this.roll(ARM, waves ? -14.0F - 14.0F * Mth.sin(t * 8.0F) : -4.0F);
		this.place(FORE);
		this.pitch(FORE, -Mth.lerp(this.out, 34.0F, this.is("write", "read", "think") ? 74.0F : 20.0F));
		this.place(HAND);
		this.pitch(HAND, this.is("knock") && this.age % 1.6F < 0.7F ? 24.0F * Mth.sin(t * 24.0F) : 0.0F);
	}

	@Override
	protected void lights(MeshBuilder b, ActorView a, float[] w) {
		if (this.asleep < 0.5F && this.broken < 0.5F) {
			for (int side = -1; side <= 1; side += 2) {
				float[] e = this.point(w, HEAD, side * 0.043, 0.935, 0.14);
				Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, e[0], e[1], e[2], 0.075F, 0.0F, alpha(0.26F, 0xFFF0C0));
			}
		}
	}

	private static FigureModel make(int cloth) {
		Tailor t = FRAME.tailor();
		// The one wheel: a broad tyre, spokes on both sides.
		t.all().solid().on(WHEEL).tint(0xC0BEBA).tile(DroidsTiles.V7_TIRE);
		drum(t, -0.042, 0.042, R, 0.0, R, R, 16, false, false);

		for (int side = -1; side <= 1; side += 2) {
			int from = t.quads();
			t.all().white().tile(DroidsTiles.V7_HUB).sheet(-R + 0.002, -R + 0.002, R - 0.002, R - 0.002, 0.036, true, false).turn(from, 1, side * 90.0F, 0.0, 0.0, 0.0).move(from, 0.0, R, 0.0);
			// The fork at both sides of it, a mudguard over it.
			t.on(BODY).tint(STEEL).tile(PeopleTiles.METAL).bar(side * 0.062, R, 0.0, side * 0.07, 0.5, -0.02, 0.016, 0.02);
			t.near().tint(DARK);
			drum(t, Math.min(side * 0.045, side * 0.078), Math.max(side * 0.045, side * 0.078), R, 0.0, 0.03, 0.03, 8, side > 0, side < 0);
			t.tint(0xC8CACC).bar(side * 0.062, R + 0.04, -0.045, side * 0.066, 0.48, -0.06, 0.007).on(WHEEL);
		}

		t.mid().on(BODY);
		double[] angles = {-70.0, -36.0, -6.0, 26.0, 52.0};

		for (int i = 0; i < 4; i++) {
			double a0 = Math.toRadians(angles[i]);
			double a1 = Math.toRadians(angles[i + 1]);
			double r = R + 0.03;
			t.tint(cloth).tile(DroidsTiles.SHELL).free(v(-0.052, R + Math.cos(a0) * r, Math.sin(a0) * r), v(-0.052, R + Math.cos(a1) * r, Math.sin(a1) * r), v(0.052, R + Math.cos(a1) * r, Math.sin(a1) * r), v(0.052, R + Math.cos(a0) * r, Math.sin(a0) * r));
			t.tint(DARK).tile(PeopleTiles.METAL).free(v(0.052, R + Math.cos(a0) * r - 0.004, Math.sin(a0) * r), v(0.052, R + Math.cos(a1) * r - 0.004, Math.sin(a1) * r), v(-0.052, R + Math.cos(a1) * r - 0.004, Math.sin(a1) * r), v(-0.052, R + Math.cos(a0) * r - 0.004, Math.sin(a0) * r));
		}

		// A lamp on the mudguard, a small red one behind.
		t.near().tint(0xB48C48).tile(PeopleTiles.METAL);
		barrel(t, 0.0, 0.415, 0.14, 0.19, 0.022, 0.03, 8, false, true);
		t.glow(0).when(FigureModel.EXTRA_1).tintAlpha(0xFFFFE8B8).plain().sheet(-0.021, 0.394, 0.021, 0.436, 0.186, true, false).tintAlpha(0xE0FF4A38).box(-0.02, 0.4, -0.232, 0.02, 0.425, -0.216).solid().when(FigureModel.ALWAYS);
		t.tint(DARK).tile(PeopleTiles.METAL).bar(0.0, 0.47, -0.09, 0.0, 0.4125, -0.21, 0.009).box(-0.026, 0.394, -0.216, 0.026, 0.431, -0.2);

		// The narrow body: a frame with a drawer in front, open behind.
		t.all().tint(0xE6E0CE).tile(DroidsTiles.SHELL).block(-0.1, 0.48, -0.1, 0.1, 0.77, 0.11, 0.015, 0.02, 0.02, 0.03, Tailor.ALL);
		t.mid().tint(cloth).tile(DroidsTiles.SHELL).block(-0.082, 0.767, -0.075, 0.082, 0.797, 0.085, 0.02, 0.02, 0.0, 0.0, Tailor.ALL & ~Tailor.BOTTOM);
		t.white().part(DroidsTiles.HATCH, 0.05F, 0.05F, 0.75F, 0.72F);
		panel(t, -0.07, 0.62, 0.07, 0.74, 0.099, 0.012, 0.004);
		t.near().tint(DARK).plain().box(-0.052, 0.688, 0.111, 0.052, 0.696, 0.1125).tint(0xF0EAD4).tile(DroidsTiles.PAPER).free(v(-0.04, 0.694, 0.112), v(-0.04, 0.655, 0.131), v(0.036, 0.65, 0.133), v(0.036, 0.692, 0.112));
		t.tint(0xB48C48).tile(PeopleTiles.METAL).box(-0.03, 0.545, 0.09, 0.03, 0.575, 0.1);
		// The quiver of papers on its back.
		t.mid().tint(0x7A5638).tile(PeopleTiles.LEATHER).round(0.045, 0.52, -0.14, 0.05, 0.8, 0.058, 8, false, true).tint(0x2A2018).plain().round(0.045, 0.78, -0.14, 0.052, 0.785, 0.052, 8, true, false);
		t.near().white().tile(DroidsTiles.PAPER).bar(0.03, 0.7, -0.14, 0.02, 0.9, -0.15, 0.014).bar(0.06, 0.7, -0.135, 0.075, 0.86, -0.13, 0.012).tint(0xD8C8A0).bar(0.05, 0.7, -0.155, 0.055, 0.93, -0.18, 0.012);
		t.tint(0x4A3020).tile(PeopleTiles.LEATHER).box(-0.105, 0.665, -0.105, 0.105, 0.685, 0.115, Tailor.SIDES);

		// The satchels hang from its shoulders.
		for (int side = -1; side <= 1; side += 2) {
			t.all().on(side < 0 ? BAG_R : BAG_L).tint(cloth).tile(DroidsTiles.CANVAS);
			int from = t.quads();
			t.block(-0.125, 0.47, 0.115, 0.125, 0.715, 0.185, 0.008, 0.018, 0.0, 0.0, Tailor.FRONT);
			t.cloth(PeopleTiles.CANVAS, 0.4F).block(-0.125, 0.47, 0.115, 0.125, 0.715, 0.185, 0.008, 0.018, 0.0, 0.0, Tailor.ALL & ~Tailor.FRONT);
			t.near().tint(0xF0EAD4).tile(DroidsTiles.PAPER).box(-0.08, 0.7, 0.135, -0.01, 0.74, 0.14).tint(0xE0D2B0).box(0.01, 0.69, 0.148, 0.09, 0.728, 0.152);
			t.turn(from, 1, side * 90.0F, 0.0, 0.0, 0.0);
		}

		// Neck and head: two round lamps for eyes under the peak of a cap.
		t.mid().on(NECK).tint(DARK).tile(DroidsTiles.HOSE).round(0.0, 0.77, 0.02, 0.034, 0.89, 0.028, 8, false, false);
		t.all().on(HEAD).tint(0xE6E0CE).tile(DroidsTiles.SHELL).block(-0.09, 0.865, -0.065, 0.09, 0.985, 0.105, 0.012, 0.014, 0.02, 0.02, Tailor.ALL);
		lens(t, -0.043, 0.932, 0.1, 0.03, 0.03, 0xFFF0C0, InteriorScene.ANIM_SHIMMER);
		lens(t, 0.043, 0.932, 0.1, 0.03, 0.03, 0xFFF0C0, InteriorScene.ANIM_SHIMMER);
		t.near().glow(InteriorScene.ANIM_FLICKER).when(FigureModel.SPEAKS).tintAlpha(0xD0FFC880).plain().sheet(-0.03, 0.884, 0.03, 0.89, 0.0945, true, false).solid().when(FigureModel.ALWAYS);
		t.all().tint(cloth).tile(PeopleTiles.FELT).block(-0.096, 0.98, -0.075, 0.096, 1.045, 0.1, 0.018, 0.022, 0.0, 0.0, Tailor.ALL);
		t.mid().tint(0x26262A).tile(PeopleTiles.LEATHER).box(-0.098, 0.978, -0.077, 0.098, 0.994, 0.102).block(-0.082, 0.972, 0.1, 0.082, 0.982, 0.175, 0.0, 0.0, 0.0, 0.0, Tailor.ALL);
		t.near().tint(0xE0B850).tile(PeopleTiles.METAL);
		barrel(t, 0.0, 1.016, 0.085, 0.099, 0.018, 0.015, 6, true, false);
		t.on(LID).tint(0xC8C2B0).tile(DroidsTiles.SHELL).box(-0.078, 0.978, 0.128, 0.078, 0.986, 0.134);

		for (int side = -1; side <= 1; side += 2) {
			t.mid().on(HEAD).tint(DARK).tile(PeopleTiles.METAL);
			drum(t, Math.min(side * 0.084, side * 0.1), Math.max(side * 0.084, side * 0.1), 0.92, 0.01, 0.022, 0.022, 8, side > 0, side < 0);
			t.on(side < 0 ? WING_R : WING_L).tint(cloth).tile(DroidsTiles.SHELL).block(side * 0.099, 0.91, -0.01, side * 0.107, 1.06, 0.035, 0.0, 0.014, 0.0, 0.0, Tailor.ALL);
		}

		// The one arm.
		t.mid().on(ARM).tint(cloth).tile(DroidsTiles.SHELL).block(-0.165, 0.72, 0.03, -0.112, 0.79, 0.09, 0.008, 0.01, 0.0, 0.0, Tailor.ALL).tint(STEEL).tile(PeopleTiles.METAL).bar(-0.14, 0.74, 0.06, -0.14, 0.56, 0.06, 0.013);
		t.on(FORE).tint(DARK);
		drum(t, -0.158, -0.122, 0.56, 0.06, 0.02, 0.02, 8, true, true);
		t.tint(0xE6E0CE).tile(DroidsTiles.SHELL).block(-0.157, 0.39, 0.043, -0.123, 0.54, 0.077, 0.004, 0.004, 0.0, 0.0, Tailor.ALL);
		t.on(HAND).tint(STEEL).tile(PeopleTiles.METAL).box(-0.153, 0.355, 0.047, -0.127, 0.392, 0.073).bar(-0.14, 0.362, 0.069, -0.14, 0.31, 0.075, 0.0065, 0.005).bar(-0.149, 0.362, 0.05, -0.147, 0.312, 0.062, 0.0065, 0.005).bar(-0.131, 0.362, 0.05, -0.133, 0.312, 0.062, 0.0065, 0.005);
		t.when(G_LETTER).white().tile(DroidsTiles.PAPER).box(-0.142, 0.22, 0.02, -0.138, 0.34, 0.105).when(FigureModel.ALWAYS);
		return t.all().white().done();
	}
}
