package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.DroidsTiles;
import com.phiro.sabercraft.client.interior.tiles.Folk2Tiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: M-31, who translates and writes everything down: a low black case of overlapping plates on
 * four wheels, large ones behind, a red eye on a neck that slides out when it has something to say, two
 * flaps over it that are as good as eyebrows, and on its back a strip of paper with a small arm that writes.
 */
final class Scribe extends Machine {
	private static final Frame FRAME = new Frame();
	private static final int BODY = FRAME.bone(0, 0.0, 0.09, -0.04);
	private static final int NECK = FRAME.bone(BODY, 0.0, 0.2, 0.075);
	private static final int NECK_2 = FRAME.bone(NECK, 0.0, 0.25, 0.075);
	private static final int HEAD = FRAME.bone(NECK_2, 0.0, 0.3, 0.075);
	private static final int BROW_R = FRAME.bone(HEAD, -0.018, 0.33, 0.088);
	private static final int BROW_L = FRAME.bone(HEAD, 0.018, 0.33, 0.088);
	private static final int PAPER = FRAME.bone(BODY, 0.0, 0.225, -0.115);
	private static final int PEN = FRAME.bone(BODY, -0.082, 0.235, -0.07);
	private static final int PEN_2 = FRAME.bone(PEN, -0.082, 0.31, -0.07);
	private static final int WHEEL_BR = FRAME.bone(0, -0.132, 0.062, -0.1);
	private static final int WHEEL_BL = FRAME.bone(0, 0.132, 0.062, -0.1);
	private static final int WHEEL_FR = FRAME.bone(0, -0.118, 0.042, 0.115);
	private static final int WHEEL_FL = FRAME.bone(0, 0.118, 0.042, 0.115);

	/** What the actor's state says: he stands on the other one's dome. */
	private static final int CARRIED = 1;

	private static final int DARK = 0x2C2C32;
	private static final int STEEL = 0x8E9094;
	private static final int BRASS = 0xB08C4C;
	private static final int RED = 0xFF4A38;

	private static FigureModel model;

	private float neck;
	private float brow;
	private float feed;
	private float write;
	private float dip;

	Scribe(int seed) {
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
		return 0.12F;
	}

	@Override
	protected boolean carried(ActorView a) {
		return (a.state() & CARRIED) != 0;
	}

	@Override
	protected float tall() {
		return 0.3F;
	}

	@Override
	protected float curious() {
		return 62.0F;
	}

	@Override
	protected int groups(ActorView a) {
		return this.asleep < 0.6F && this.broken < 0.6F ? 1 << FigureModel.EXTRA_1 : 1 << FigureModel.EXTRA_2;
	}

	@Override
	protected void solve(ActorView a) {
		float t = this.t;
		float dt = this.dt;
		float speed = Math.abs(this.ahead);
		boolean writes = this.is("write", "read", "type", "count", "think") || this.voice > 0.4F || this.heed > 0.5F && this.hash(this.turnOf(2.3F), 11) > 0.35F
				|| this.idle() && speed < 0.1F && this.hash(this.turnOf(4.1F), 12) > 0.62F;
		boolean plays = this.is("dance", "sing", "play", "hum", "whistle", "laugh");
		// The neck: in while it drives, out when somebody is there, all the way when it speaks.
		float out = this.asleep > 0.3F || this.is("cower") ? -0.25F : this.voice > 0.3F ? 1.0F : this.heed > 0.3F ? 0.85F : this.is("lookout") ? 1.0F : speed > 0.3F ? 0.0F : 0.35F + 0.25F * (this.hash(this.turnOf(4.7F), 13) - 0.3F);
		this.neck = ease(this.neck, out, dt * 7.0F);
		float high = this.neck * 0.052F;
		// One brow goes up when it has doubts.
		float doubt = this.hash(this.turnOf(2.9F), 14) > 0.55F ? 1.0F : 0.0F;
		this.brow = ease(this.brow, Math.max(doubt * (0.4F + 0.6F * this.heed), this.is("think") ? 1.0F : 0.0F), dt * 9.0F);
		this.write = ease(this.write, writes ? 1.0F : 0.0F, dt * 6.0F);
		// The paper goes on line by line.
		float line = this.t * 1.4F;
		this.feed = (step(0.0F, 0.25F, line - Mth.floor(line)) - 0.5F) * 0.012F * this.write;
		this.dip = ease(this.dip, this.voice * 3.0F * Mth.sin(t * 5.6F + Mth.sin(t * 1.7F) * 2.0F) + (plays ? 5.0F * Mth.sin(t * 6.8F) : 0.0F)
				+ (this.is("nod") ? 6.0F * Mth.sin(t * 7.0F) : 0.0F) + this.bump * 9.0F * Mth.sin(t * 24.0F), dt * 18.0F);

		this.root();
		this.yaw(0, plays ? 16.0F * Mth.sin(t * 3.4F) : 0.0F);
		this.place(BODY, 0.0F, Mth.clamp(speed * 0.0016F, 0.0F, 0.004F) * (Mth.sin(this.rolled * 43.0F) + Mth.sin(this.rolled * 27.0F)) - 0.012F * this.asleep, 0.0F);
		this.pitch(BODY, Mth.clamp(this.push * -1.6F, -9.0F, 9.0F) + this.dip * 0.6F - 3.0F * this.heed);
		this.roll(BODY, Mth.clamp(this.turning * speed * 0.02F, -8.0F, 8.0F) + this.broken * 20.0F);
		this.place(NECK, 0.0F, high, 0.0F);
		this.pitch(NECK, 4.0F * this.heed + Mth.clamp(this.push * 1.6F, -14.0F, 14.0F));
		this.place(NECK_2, 0.0F, high, 0.0F);
		this.place(HEAD, 0.0F, high * 0.6F, 0.0F);
		this.yaw(HEAD, this.look + (this.is("shakehead") ? 24.0F * Mth.sin(t * 8.0F) : 0.0F));
		this.pitch(HEAD, Mth.clamp(this.down, -48.0F, 40.0F) - this.dip * 0.8F + (this.write > 0.5F && this.voice < 0.3F && this.heed < 0.3F ? 12.0F : 0.0F) + 30.0F * this.asleep);
		this.roll(HEAD, (this.brow - 0.3F) * 7.0F * this.heed);
		float beat = t * 0.27F + 0.4F;
		float blink = beat - Mth.floor(beat) < 0.045F || this.asleep > 0.5F ? 1.0F : 0.0F;
		float squint = this.voice * 7.0F * Mth.sin(t * 4.3F);
		this.place(BROW_R);
		this.pitch(BROW_R, Mth.lerp(blink, -14.0F - 30.0F * this.brow + squint, 74.0F));
		this.place(BROW_L);
		this.pitch(BROW_L, Mth.lerp(blink, -6.0F + squint - 8.0F * this.heed, 74.0F));
		this.place(PAPER, 0.0F, this.feed, 0.0F);
		this.pitch(PAPER, Mth.clamp(this.ahead * -5.0F, -16.0F, 8.0F) + 1.6F * Mth.sin(t * 2.2F));
		// The writing arm: left, right, left, and back to the beginning of the line.
		float hand = line - Mth.floor(line);
		float over = (hand < 0.8F ? hand / 0.8F : (1.0F - hand) / 0.2F) - 0.5F;
		this.place(PEN);
		this.yaw(PEN, Mth.lerp(this.write, 0.0F, over * 44.0F));
		this.pitch(PEN, Mth.lerp(this.write, 28.0F, -12.0F));
		this.roll(PEN, Mth.lerp(this.write, 0.0F, -7.0F));
		this.place(PEN_2);
		this.roll(PEN_2, Mth.lerp(this.write, -20.0F, -64.0F + 5.0F * Mth.sin(t * 34.0F)));

		for (int bone = WHEEL_BR; bone <= WHEEL_FL; bone++) {
			this.place(bone);
			this.wheel(bone, bone <= WHEEL_BL ? 0.062F : 0.042F, (bone - WHEEL_BR) % 2 == 0 ? -0.125F : 0.125F);
		}
	}

	@Override
	protected void lights(MeshBuilder b, ActorView a, float[] w) {
		if (this.asleep < 0.6F && this.broken < 0.6F) {
			float[] e = this.point(w, HEAD, 0.0, 0.312, 0.13);
			float k = 0.3F + 0.12F * Mth.sin(this.t * 2.0F) + this.voice * 0.3F * this.hash(Mth.floor(this.t * 9.0F), 31);
			Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, e[0], e[1], e[2], 0.075F, 0.0F, alpha(k, RED));
		}

		if (this.broken > 0.7F) {
			this.smoke(b, w, BODY, 0.0F, 0.25F, 0.0F, 0x4A4C50, 0.36F);
		}
	}

	// --- What it looks like -----------------------------------------------------------------------------------------------

	/** A plate over the back from z0 to z1 (z1 further ahead): how wide and high it is at both ends. */
	private static void plate(Tailor t, double z0, double w0, double h0, double z1, double w1, double h1, int top) {
		double low = 0.066;

		for (int side = -1; side <= 1; side += 2) {
			float[] a = v(side * w0, h0 * 0.66, z0);
			float[] b = v(side * w0, low, z0);
			float[] c = v(side * w1, low, z1);
			float[] d = v(side * w1, h1 * 0.66, z1);
			float[] e = v(side * w0 * 0.72, h0, z0);
			float[] f = v(side * w1 * 0.72, h1, z1);
			t.tile(DroidsTiles.M31_SHELL);

			if (side > 0) {
				t.free(d, c, b, a).part(DroidsTiles.M31_SHELL, 0.0F, 0.0F, 1.0F, 0.35F).free(f, d, a, e);
			} else {
				t.free(a, b, c, d).part(DroidsTiles.M31_SHELL, 0.0F, 0.0F, 1.0F, 0.35F).free(e, a, d, f);
			}
		}

		if (top < 0) {
			t.part(DroidsTiles.M31_SHELL, 0.0F, 0.0F, 1.0F, 0.6F);
		} else {
			t.tile(top);
		}

		t.free(v(-w0 * 0.72, h0, z0), v(-w1 * 0.72, h1, z1), v(w1 * 0.72, h1, z1), v(w0 * 0.72, h0, z0));
	}

	/** The open end of such a plate, looking ahead or behind. */
	private static void end(Tailor t, double z, double w, double h, boolean ahead) {
		double low = 0.066;
		float[] a = v(-w, h * 0.66, z);
		float[] b = v(-w, low, z);
		float[] c = v(w, low, z);
		float[] d = v(w, h * 0.66, z);
		float[] e = v(-w * 0.72, h, z);
		float[] f = v(w * 0.72, h, z);

		if (ahead) {
			t.free(a, b, c, d).free(e, a, d, f);
		} else {
			t.free(d, c, b, a).free(f, d, a, e);
		}
	}

	private static FigureModel make() {
		Tailor t = FRAME.tailor();
		t.all().solid().on(BODY).tint(0x26262A).tile(PeopleTiles.METAL).box(-0.1, 0.045, -0.165, 0.1, 0.08, 0.17);
		// Four plates, each a little under the one before it.
		t.white();
		plate(t, 0.115, 0.108, 0.172, 0.19, 0.074, 0.105, -1);
		plate(t, 0.02, 0.118, 0.214, 0.118, 0.106, 0.165, -1);
		plate(t, -0.1, 0.118, 0.226, 0.024, 0.122, 0.226, DroidsTiles.M31_TOP);
		plate(t, -0.178, 0.09, 0.15, -0.096, 0.114, 0.214, -1);
		t.tint(0x8C8C94).part(DroidsTiles.M31_SHELL, 0.0F, 0.0F, 1.0F, 0.6F);
		end(t, 0.19, 0.074, 0.105, true);
		end(t, -0.178, 0.09, 0.15, false);
		t.mid().tint(0xB0B0B8).part(DroidsTiles.M31_SHELL, 0.0F, 0.0F, 1.0F, 0.12F);
		end(t, 0.024, 0.122, 0.226, true);
		end(t, -0.1, 0.118, 0.226, false);
		// A bumper with two worn corners, its voice behind slots, a lamp at the tail.
		t.tint(STEEL).tile(PeopleTiles.METAL).box(-0.09, 0.05, 0.186, 0.09, 0.066, 0.2).near().tint(0xB04A34).box(-0.094, 0.047, 0.17, -0.07, 0.069, 0.204).box(0.07, 0.047, 0.17, 0.094, 0.069, 0.204);

		for (int i = 0; i < 4; i++) {
			double y = 0.083 + i * 0.0115;
			t.near().tint(0x0E0E10).plain().sheet(-0.048 + i * 0.004, y, 0.048 - i * 0.004, y + 0.006, 0.1906, true, false);
			t.glow(InteriorScene.ANIM_FLICKER).when(FigureModel.SPEAKS).tintAlpha(0xE0FF5A40).sheet(-0.044 + i * 0.004, y + 0.001, 0.044 - i * 0.004, y + 0.005, 0.1912, true, false).solid().when(FigureModel.ALWAYS);
		}

		t.mid().tint(0x3A1410).plain().box(-0.07, 0.118, -0.186, -0.046, 0.13, -0.176).box(0.046, 0.118, -0.186, 0.07, 0.13, -0.176);
		t.glow(InteriorScene.ANIM_SLOW).when(FigureModel.EXTRA_1).tintAlpha(0xE0FF4A38).box(-0.0715, 0.1165, -0.1875, -0.0445, 0.1315, -0.1765).box(0.0445, 0.1165, -0.1875, 0.0715, 0.1315, -0.1765).solid().when(FigureModel.ALWAYS);
		// Brass: a rail to carry it by, and a plate that somebody has polished.
		t.near().tint(BRASS).tile(PeopleTiles.METAL);

		for (int side = -1; side <= 1; side += 2) {
			t.bar(side * 0.126, 0.158, -0.075, side * 0.13, 0.158, 0.035, 0.0055).bar(side * 0.114, 0.152, -0.07, side * 0.127, 0.158, -0.07, 0.0045).bar(side * 0.114, 0.152, 0.03, side * 0.129, 0.158, 0.03, 0.0045);
		}

		// The printer: a slot between two rollers; the strip goes up, bows and hangs behind.
		t.mid().tint(0x3C3C42).tile(DroidsTiles.HATCH).box(-0.07, 0.205, -0.142, 0.07, 0.24, -0.09);
		t.near().tint(BRASS).tile(PeopleTiles.METAL);
		drum(t, -0.075, 0.075, 0.244, -0.13, 0.01, 0.01, 8, true, true);
		t.tint(DARK);
		drum(t, -0.072, 0.072, 0.244, -0.1, 0.009, 0.009, 8, true, true);
		t.mid().on(PAPER).white().tile(DroidsTiles.PAPER);
		double[][] strip = {{0.236, -0.115}, {0.28, -0.118}, {0.312, -0.142}, {0.304, -0.186}, {0.258, -0.212}, {0.196, -0.216}, {0.15, -0.206}};

		for (int i = 1; i < strip.length; i++) {
			double[] p = strip[i - 1];
			double[] q = strip[i];
			// (The written side looks ahead, up and out as the strip bows.)
			float[] a = v(-0.046, p[0], p[1]);
			float[] b = v(0.046, p[0], p[1]);
			float[] c = v(-0.046, q[0], q[1]);
			float[] d = v(0.046, q[0], q[1]);
			t.part(DroidsTiles.PAPER, 0.0F, i % 2 * 0.5F, 1.0F, i % 2 * 0.5F + 0.5F).free(c, a, b, d).free(d, b, a, c);
		}

		// The arm that writes, with half a pencil.
		t.near().on(PEN).tint(STEEL).tile(PeopleTiles.METAL).round(-0.082, 0.222, -0.07, 0.013, 0.24, 0.011, 6, true, false).bar(-0.082, 0.235, -0.07, -0.082, 0.31, -0.07, 0.0055, 0.0045);
		t.on(PEN_2).tint(BRASS).box(-0.09, 0.303, -0.077, -0.074, 0.317, -0.063).tint(STEEL).bar(-0.082, 0.31, -0.07, -0.082, 0.36, -0.07, 0.004).tint(0xE0A83C).plain().bar(-0.082, 0.35, -0.07, -0.082, 0.392, -0.07, 0.0052).tint(0x2A2622).bar(-0.082, 0.392, -0.07, -0.082, 0.401, -0.07, 0.0045, 0.0015);
		// The neck in two tubes out of a collar.
		t.mid().on(BODY).tint(DARK).tile(PeopleTiles.METAL).round(0.0, 0.18, 0.075, 0.036, 0.206, 0.031, 8, true, false);
		t.on(NECK).tint(0x6A6C72).round(0.0, 0.14, 0.075, 0.021, 0.252, 0.021, 8, true, false);
		t.on(NECK_2).tint(0xB4B6BA).round(0.0, 0.19, 0.075, 0.0145, 0.332, 0.0145, 8, true, false);
		// The head: a small black box with one red eye that is much too large for it.
		t.all().on(HEAD).white().part(DroidsTiles.M31_SHELL, 0.0F, 0.0F, 1.0F, 0.6F).block(-0.036, 0.287, 0.044, 0.036, 0.334, 0.106, 0.004, 0.006, 0.003, 0.004, Tailor.ALL);
		t.mid().tint(0x4A4A50).tile(PeopleTiles.METAL);
		barrel(t, 0.0, 0.3105, 0.1, 0.126, 0.027, 0.0285, 8, false, false);
		t.all().tint(0x1C0A0A).plain().sheet(-0.0255, 0.285, 0.0255, 0.336, 0.1165, true, false);
		t.glow(InteriorScene.ANIM_SHIMMER).when(FigureModel.EXTRA_1).tintAlpha(0xFFFF4A38).tile(Folk2Tiles.EYE_GLOW).sheet(-0.0265, 0.284, 0.0265, 0.337, 0.1175, true, false);
		t.near().tintAlpha(0xFFFFE6DC).plain().sheet(-0.012, 0.316, -0.005, 0.323, 0.118, true, false).solid().when(FigureModel.ALWAYS);
		t.tint(BRASS).tile(PeopleTiles.METAL);
		drum(t, 0.034, 0.045, 0.311, 0.07, 0.013, 0.011, 8, true, false);
		drum(t, -0.045, -0.034, 0.311, 0.07, 0.011, 0.013, 8, false, true);
		t.tint(STEEL).bar(0.028, 0.332, 0.056, 0.034, 0.388, 0.04, 0.003, 0.002);
		// The brows.
		t.mid().on(BROW_R).white().part(DroidsTiles.M31_SHELL, 0.0F, 0.0F, 1.0F, 0.4F).box(-0.036, 0.326, 0.086, -0.0015, 0.3315, 0.135).on(BROW_L).box(0.0015, 0.326, 0.086, 0.036, 0.3315, 0.135);

		// The wheels.
		for (int bone = WHEEL_BR; bone <= WHEEL_FL; bone++) {
			double s = (bone - WHEEL_BR) % 2 == 0 ? -1.0 : 1.0;
			boolean behind = bone <= WHEEL_BL;
			double r = behind ? 0.062 : 0.042;
			double x = behind ? 0.132 : 0.118;
			double z = behind ? -0.1 : 0.115;
			t.all().on(bone).tint(0x8A8684).tile(DroidsTiles.V7_TIRE);
			drum(t, s * x - 0.016, s * x + 0.016, r, z, r, r, 10, false, false);
			int from = t.quads();
			t.mid().tint(0xC8A8A0).tile(DroidsTiles.V7_HUB).sheet(-r, -r, r, r, x + 0.0145, true, false).turn(from, 1, (float) (s * 90.0), 0.0, 0.0, 0.0).move(from, 0.0, r, z);
			t.near().tint(BRASS).tile(PeopleTiles.METAL);
			drum(t, Math.min(s * (x + 0.013), s * (x + 0.021)), Math.max(s * (x + 0.013), s * (x + 0.021)), r, z, r * 0.24, r * 0.24, 6, s > 0, s < 0);
		}

		return t.all().white().done();
	}
}
