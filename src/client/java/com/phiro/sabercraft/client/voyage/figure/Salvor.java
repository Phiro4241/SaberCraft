package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.DroidsTiles;
import com.phiro.sabercraft.client.interior.tiles.Folk2Tiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: the one that gathers what others have lost: a low case on four long legs, each foot put
 * down where the ground is and left there until the body has gone on, a small crane with a magnet on
 * a wire, a basket full of finds on its back and three eyes of three sizes.
 */
final class Salvor extends Machine {
	private static final Frame FRAME = new Frame();
	private static final double Y = 0.52;
	private static final int BODY = FRAME.bone(0, 0.0, Y, 0.0);
	private static final int HEAD = FRAME.bone(BODY, 0.0, Y + 0.05, 0.25);
	private static final int BOOM = FRAME.bone(BODY, 0.14, Y + 0.12, 0.08);
	private static final int JIB = FRAME.bone(BOOM, 0.14, Y + 0.5, 0.08);
	private static final int WIRE = FRAME.bone(JIB, 0.14, Y + 0.5, 0.48);
	private static final int MAGNET = FRAME.bone(WIRE, 0.14, Y + 0.24, 0.48);
	/** Four legs of a hip, a thigh and a shin: right front, left front, right behind, left behind. */
	private static final int LEG = 7;
	private static final double HIP_X = 0.16;
	private static final double HIP_Z = 0.17;
	private static final double HIP_Y = Y - 0.02;
	private static final float FOOT_X = 0.36F;
	private static final float FOOT_Z = 0.34F;
	private static final float THIGH = 0.34F;
	private static final float SHIN = 0.5F;

	static {
		for (int i = 0; i < 4; i++) {
			double x = (i % 2 == 0 ? -1.0 : 1.0) * HIP_X;
			double z = (i < 2 ? 1.0 : -1.0) * HIP_Z;
			int hip = FRAME.bone(BODY, x, HIP_Y, z);
			int thigh = FRAME.bone(hip, x, HIP_Y, z);
			// (Written hanging straight down, one under the other.)
			FRAME.bone(thigh, x, HIP_Y - THIGH, z);
		}
	}

	private static final int G_LOAD = 10;
	private static final int DARK = 0x35373C;
	private static final int STEEL = 0x9AA0A6;

	private static final FigureModel[] MODELS = new FigureModel[PAINTS.length];

	/** Each foot: where it stands (blocks, as {@link #wx}), how high, where it lifted off, and how far its step is (1: it stands). */
	private final float[] fx = new float[4];
	private final float[] fy = new float[4];
	private final float[] fz = new float[4];
	private final float[] sx = new float[4];
	private final float[] sy = new float[4];
	private final float[] sz = new float[4];
	private final float[] step = {1.0F, 1.0F, 1.0F, 1.0F};
	private boolean stands;
	private float boom;
	private float reach;
	private float slew;
	private float wire;
	private float swing;
	private float swingV;
	private float crouch;
	private float heave;

	Salvor(int seed) {
		super(FRAME, seed);
	}

	@Override
	protected FigureModel model(int number) {
		int paint = Math.floorMod(number * 3 + 2, PAINTS.length);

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
	protected int groups(ActorView a) {
		return this.awake() | (this.is("haul", "scrub", "repair", "tinker", "count", "hoist") && this.sinceTurn(7.0F) > 3.2F && this.sinceTurn(7.0F) < 6.1F ? 1 << G_LOAD : 0);
	}

	private void feet(ActorView a) {
		float yaw = a.yaw * Mth.DEG_TO_RAD;
		float sin = Mth.sin(yaw);
		float cos = Mth.cos(yaw);
		float speed = Mth.sqrt(this.ahead * this.ahead + this.aside * this.aside);
		float quick = 0.24F - Math.min(0.1F, speed * 0.05F);

		for (int i = 0; i < 4; i++) {
			// Where this foot would like to stand: under its corner, a little further on the way it goes.
			float hx = (i % 2 == 0 ? -FOOT_X : FOOT_X) + this.aside * quick * 0.8F;
			float hz = (i < 2 ? FOOT_Z : -FOOT_Z) + this.ahead * quick * 0.8F;
			float turn = this.turning * Mth.DEG_TO_RAD * quick * 0.8F;
			float tx = hx + hz * turn;
			float tz = hz - hx * turn;
			float gx = this.wx - sin * tz + cos * tx;
			float gz = this.wz + cos * tz + sin * tx;

			if (!this.stands) {
				this.fx[i] = gx;
				this.fz[i] = gz;
				this.fy[i] = this.under(a, tx, tz, sin, cos);
				continue;
			}

			if (this.step[i] < 1.0F) {
				this.step[i] = Math.min(1.0F, this.step[i] + this.dt / quick);
				float k = Motion.smooth(this.step[i]);
				float goal = this.under(a, tx, tz, sin, cos);
				this.fx[i] = Mth.lerp(k, this.sx[i], gx);
				this.fz[i] = Mth.lerp(k, this.sz[i], gz);
				this.fy[i] = Mth.lerp(k, this.sy[i], goal) + 0.11F * Mth.sin(this.step[i] * Mth.PI);
				continue;
			}

			float dx = gx - this.fx[i];
			float dz = gz - this.fz[i];
			float far = dx * dx + dz * dz;
			// (Two that stand crosswise go together, never two at one side.)
			boolean free = this.step[i ^ 1] >= 1.0F && this.step[i ^ 2] >= 1.0F;

			if (far > (speed > 0.1F ? 0.018F : 0.006F) && free || far > 0.2F) {
				this.step[i] = 0.001F;
				this.sx[i] = this.fx[i];
				this.sy[i] = this.fy[i];
				this.sz[i] = this.fz[i];
			}
		}

		this.stands = true;
	}

	/** How high the ground is there above where it stands. */
	private float under(ActorView a, float left, float ahead, float sin, float cos) {
		double y = Figures.floor(a.x - sin * ahead + cos * left, a.y, a.z + cos * ahead + sin * left, 0.55, 0.7, this.at);
		return Double.isNaN(y) ? 0.0F : (float) (y - a.y);
	}

	@Override
	protected void solve(ActorView a) {
		float t = this.t;
		float dt = this.dt;
		this.feet(a);
		boolean works = this.is("haul", "scrub", "repair", "tinker", "count", "hoist", "hammer", "weld");
		float turn = this.sinceTurn(7.0F);
		// It swings out, lets the magnet down, waits for the click, and brings it back over the basket.
		float down = works ? Motion.bell(1.9F, 3.0F, 3.5F, 4.4F, turn) : 0.0F;
		float over = works ? step(4.7F, 5.4F, turn) : 0.0F;
		// (High over its own legs while it turns.)
		float high = works ? Math.max(step(3.9F, 4.7F, turn), 1.0F - step(0.8F, 1.6F, turn)) : 1.0F;
		float goalSlew = works ? Mth.lerp(over, 24.0F * (this.hash(this.turnOf(7.0F), 4) - 0.7F), 198.0F) : 204.0F;
		this.slew = ease(this.slew, goalSlew, dt * 3.2F);
		// (On the way the magnet lies in the basket, on top of everything.)
		this.boom = ease(this.boom, Mth.lerp(high, 30.0F, -20.0F), dt * 4.0F);
		this.reach = ease(this.reach, Mth.lerp(high, 22.0F, 20.0F), dt * 4.0F);
		this.wire = ease(this.wire, Mth.lerp(high, 0.02F, -0.05F) + down * 0.2F, dt * 5.0F);
		this.crouch = ease(this.crouch, works ? 0.06F : this.heed * 0.04F + this.asleep * 0.3F + this.broken * 0.36F, dt * 3.0F);
		float mean = 0.0F;

		for (int i = 0; i < 4; i++) {
			mean += (this.step[i] < 1.0F ? this.under(a, (i % 2 == 0 ? -FOOT_X : FOOT_X), (i < 2 ? FOOT_Z : -FOOT_Z), Mth.sin(a.yaw * Mth.DEG_TO_RAD), Mth.cos(a.yaw * Mth.DEG_TO_RAD)) : this.fy[i]) * 0.25F;
		}

		this.heave = ease(this.heave, mean, dt * 8.0F);
		float gait = Math.min(1.0F, Math.abs(this.ahead) + Math.abs(this.turning) * 0.01F);
		Rig.one(this.m, 0, 0.0F, 0.0F, 0.0F);
		this.place(BODY, 0.012F * Mth.sin(this.rolled * 7.0F) * gait, this.heave - this.crouch + 0.014F * Mth.sin(this.rolled * 14.0F) * gait + 0.008F * Mth.sin(t * 1.6F), 0.0F);
		this.pitch(BODY, this.slope * 0.8F + Mth.clamp(this.push * -1.0F, -6.0F, 6.0F) + (works ? 5.0F * down : 0.0F) - 5.0F * this.heed + this.voice * 3.0F * Mth.sin(t * 5.0F) + this.broken * 9.0F);
		this.roll(BODY, this.bank * 0.8F + 2.0F * Mth.sin(this.rolled * 7.0F) * gait + this.bump * 9.0F * Mth.sin(t * 22.0F));
		this.place(HEAD);
		this.yaw(HEAD, Mth.clamp(works && this.heed < 0.4F ? this.slew * 0.5F * (1.0F - over) : this.look, -95.0F, 95.0F) + (this.is("shakehead") ? 24.0F * Mth.sin(t * 7.0F) : 0.0F));
		this.pitch(HEAD, Mth.clamp(this.down, -42.0F, 40.0F) + (works ? 16.0F * down : 0.0F) + 24.0F * this.asleep + (this.is("nod") ? 11.0F * Mth.sin(t * 7.0F) : 0.0F));
		this.roll(HEAD, this.heed * 12.0F * (this.hash(this.turnOf(3.1F), 6) - 0.5F));
		this.place(BOOM);
		this.yaw(BOOM, this.slew);
		this.pitch(BOOM, this.boom);
		this.place(JIB);
		this.pitch(JIB, this.reach);
		this.swingV += ((this.push * -3.0F - this.swing) * 30.0F - this.swingV * 2.6F) * dt;
		this.swing = Mth.clamp(this.swing + this.swingV * dt, Mth.lerp(high, -45.0F, -8.0F), Mth.lerp(high, 45.0F, 8.0F));
		this.place(WIRE);
		// (A wire hangs straight, whatever it hangs from.)
		this.pitch(WIRE, -(this.boom + this.reach) + this.swing + 2.0F * Mth.sin(t * 2.3F));
		this.place(MAGNET, 0.0F, -this.wire, 0.0F);
		this.legs(a);
	}

	/** From each hip to its foot: thigh and shin as long as they are, the knee up and out. */
	private void legs(ActorView a) {
		float yaw = a.yaw * Mth.DEG_TO_RAD;
		float sin = Mth.sin(yaw);
		float cos = Mth.cos(yaw);
		float[] m = this.m;

		for (int i = 0; i < 4; i++) {
			int hip = LEG + i * 3;
			this.place(hip);
			// The foot in the machine's own space, then from the hip.
			float dx = this.fx[i] - this.wx;
			float dz = this.fz[i] - this.wz;
			float x = cos * dx + sin * dz;
			float z = -sin * dx + cos * dz;
			int o = hip * N;
			float ex = x - m[o + 9];
			float ey = this.fy[i] + 0.03F - m[o + 10];
			float ez = z - m[o + 11];
			float flat = Mth.sqrt(ex * ex + ez * ez);
			float far = Mth.clamp(Mth.sqrt(flat * flat + ey * ey), Math.abs(THIGH - SHIN) + 0.02F, THIGH + SHIN - 0.01F);
			// (The hip turns upright, however the body leans.)
			Rig.one(m, o, m[o + 9], m[o + 10], m[o + 11]);
			this.yaw(hip, (float) Math.toDegrees(Math.atan2(ex, ez)));
			// How far down the straight line to the foot points, and how much the thigh is lifted off it.
			float line = (float) Math.toDegrees(Math.atan2(flat, -ey));
			float lift = (float) Math.toDegrees(Math.acos(Mth.clamp((THIGH * THIGH + far * far - SHIN * SHIN) / (2.0F * THIGH * far), -1.0F, 1.0F)));
			float knee = (float) Math.toDegrees(Math.acos(Mth.clamp((THIGH * THIGH + SHIN * SHIN - far * far) / (2.0F * THIGH * SHIN), -1.0F, 1.0F)));
			this.place(hip + 1);
			this.pitch(hip + 1, -(line + lift));
			this.place(hip + 2);
			this.pitch(hip + 2, 180.0F - knee);
		}
	}

	@Override
	protected void lights(MeshBuilder b, ActorView a, float[] w) {
		if (this.broken > 0.5F) {
			this.smoke(b, w, BODY, 0.0F, 0.7F, 0.0F, 0x4A4C50, 0.4F);
			return;
		}

		if (this.asleep < 0.5F) {
			Sparks.cone(b, w, HEAD * N, 0.14F, 0.03F, 0.3F, 1.3F, 0xCFE8FF, 0.16F);
		}

		if (this.is("haul", "scrub", "repair", "tinker", "count", "hoist")) {
			float turn = this.sinceTurn(7.0F);

			if (turn > 3.0F && turn < 3.5F) {
				float[] p = this.point(w, MAGNET, 0.14, Y + 0.15, 0.48);
				Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, p[0], p[1], p[2], 0.16F, 0.0F, alpha(0.8F * (1.0F - (turn - 3.0F) * 2.0F), 0x9FD4FF));
			}
		}
	}

	private static FigureModel make(int paint) {
		Tailor t = FRAME.tailor();
		// The case: a flat body with sloping sides, dark below.
		t.all().solid().on(BODY).tint(0x3A3C40).tile(DroidsTiles.V7_FRAME);
		prism(t, 0.14, 0.2, 0.05, Y - 0.1, 0.2, 0.27, 0.07, Y - 0.03, false, true);
		t.tint(paint).tile(DroidsTiles.HATCH);
		prism(t, 0.21, 0.28, 0.07, Y - 0.03, 0.185, 0.25, 0.07, Y + 0.09, false, true);
		t.tile(DroidsTiles.SHELL);
		prism(t, 0.185, 0.25, 0.07, Y + 0.09, 0.14, 0.2, 0.06, Y + 0.12, true, false);
		t.mid().white().part(DroidsTiles.HAZARD, 0.0F, 0.0F, 1.0F, 0.3F);
		panel(t, -0.12, Y - 0.02, 0.12, Y + 0.02, 0.277, 0.012, 0.003);
		// The basket behind, wire round a heap of finds.
		t.tint(0x6A6E74).tile(PeopleTiles.METAL);

		for (int i = 0; i < 2; i++) {
			double y = Y + 0.17 + i * 0.09;
			double g = i * 0.02;
			t.bar(-0.17 - g, y, -0.26 - g, 0.17 + g, y, -0.26 - g, 0.007).bar(-0.17 - g, y, 0.02 + g * 0.5, 0.17 + g, y, 0.02 + g * 0.5, 0.007).bar(-0.17 - g, y, -0.26 - g, -0.17 - g, y, 0.02 + g * 0.5, 0.007).bar(0.17 + g, y, -0.26 - g, 0.17 + g, y, 0.02 + g * 0.5, 0.007);
		}

		t.near();

		for (int i = 0; i < 5; i++) {
			double x = -0.17 + i * 0.085;
			t.bar(x * 0.9, Y + 0.11, -0.25, x * 1.12, Y + 0.262, -0.281, 0.005);
		}

		for (int side = -1; side <= 1; side += 2) {
			for (int i = 0; i < 4; i++) {
				double z = -0.23 + i * 0.08;
				t.bar(side * 0.155, Y + 0.11, z, side * 0.19, Y + 0.262, z * 1.1, 0.005);
			}
		}

		t.all().white().tile(DroidsTiles.JUNK).block(-0.155, Y + 0.11, -0.245, 0.155, Y + 0.24, 0.005, 0.03, 0.03, 0.0, 0.0, Tailor.ALL & ~Tailor.BOTTOM);
		t.near().tint(0xB0683C).tile(PeopleTiles.METAL).bar(-0.08, Y + 0.2, -0.12, -0.13, Y + 0.38, -0.2, 0.012);
		int from = t.quads();
		t.tint(0x8C9094).round(0.05, Y + 0.23, -0.15, 0.06, Y + 0.25, 0.06, 8, true, true).turn(from, 0, 38.0F, 0.05, Y + 0.24, -0.15);
		t.tint(0x4E8A8C).tile(PeopleTiles.GLAZE).round(-0.03, Y + 0.2, -0.05, 0.035, Y + 0.3, 0.02, 6, true, false).tint(0xC0462E).tile(DroidsTiles.HOSE);
		hose(t, 0.09, Y + 0.22, -0.03, 0.16, Y + 0.36, -0.1, 0.17, Y + 0.18, -0.2, 0.01, 5);

		// The head: a wedge with three eyes and a grille.
		t.mid().on(BODY).tint(DARK).tile(DroidsTiles.HOSE).bar(0.0, Y + 0.03, 0.2, 0.0, Y + 0.05, 0.27, 0.045, 0.04);
		t.all().on(HEAD).tint(paint).tile(DroidsTiles.SHELL).block(-0.1, Y - 0.02, 0.23, 0.1, Y + 0.12, 0.38, 0.02, 0.03, 0.01, 0.02, Tailor.ALL);
		t.mid().tint(0x1C1E22).tile(PeopleTiles.PLATE).box(-0.085, Y + 0.0, 0.36, 0.085, Y + 0.1, 0.372);
		lens(t, -0.035, Y + 0.055, 0.368, 0.04, 0.05, 0xCFE8FF, InteriorScene.ANIM_SHIMMER);
		lens(t, 0.05, Y + 0.068, 0.368, 0.022, 0.035, 0xFFB04A, InteriorScene.ANIM_SHIMMER);
		lens(t, 0.052, Y + 0.022, 0.368, 0.014, 0.025, 0xFF6A48, InteriorScene.ANIM_BLINK);
		t.near().glow(InteriorScene.ANIM_FLICKER).when(FigureModel.SPEAKS).tintAlpha(0xD0CFE8FF).plain().sheet(-0.04, Y - 0.008, 0.04, Y - 0.002, 0.3765, true, false).solid().when(FigureModel.ALWAYS);
		t.tint(STEEL).tile(PeopleTiles.METAL).bar(-0.08, Y + 0.11, 0.27, -0.11, Y + 0.27, 0.22, 0.005, 0.003).bar(-0.06, Y + 0.115, 0.27, -0.05, Y + 0.22, 0.23, 0.005, 0.003);

		// The crane.
		t.mid().on(BODY).tint(DARK).round(0.14, Y + 0.09, 0.08, 0.055, Y + 0.13, 0.05, 8, true, false);
		t.all().on(BOOM).tint(0xD9A032).tile(PeopleTiles.METAL).bar(0.14, Y + 0.11, 0.08, 0.14, Y + 0.5, 0.08, 0.02, 0.017);
		t.near().tint(0xC8CACC).bar(0.165, Y + 0.18, 0.09, 0.165, Y + 0.42, 0.09, 0.008);
		t.all().on(JIB).tint(0xD9A032).bar(0.14, Y + 0.5, 0.06, 0.14, Y + 0.5, 0.48, 0.016, 0.012);
		t.mid().tint(DARK);
		drum(t, 0.118, 0.162, Y + 0.5, 0.08, 0.028, 0.028, 8, true, true);
		drum(t, 0.126, 0.154, Y + 0.5, 0.48, 0.022, 0.022, 8, true, true);
		// (The wire is long enough for all it lets down; what is not out yet hides in the magnet's block.)
		t.on(WIRE).tint(0x6A6E74).bar(0.14, Y + 0.5, 0.48, 0.14, Y + 0.24, 0.48, 0.0035);
		t.on(MAGNET).bar(0.14, Y + 0.42, 0.48, 0.14, Y + 0.23, 0.48, 0.0032);
		t.all().tint(0xB4382C).tile(PeopleTiles.PLATE).round(0.14, Y + 0.17, 0.48, 0.05, Y + 0.23, 0.03, 8, true, false);
		t.mid().tint(0xC8CACC).tile(PeopleTiles.METAL).round(0.14, Y + 0.15, 0.48, 0.055, Y + 0.17, 0.055, 8, true, true);
		t.when(G_LOAD).tint(0x8A6A4A).tile(PeopleTiles.METAL).box(0.1, Y + 0.08, 0.45, 0.19, Y + 0.15, 0.51).tint(0x6A8088).bar(0.12, Y + 0.14, 0.47, 0.05, Y + 0.03, 0.5, 0.012).when(FigureModel.ALWAYS);

		// The legs.
		for (int i = 0; i < 4; i++) {
			double x = (i % 2 == 0 ? -1.0 : 1.0) * HIP_X;
			double z = (i < 2 ? 1.0 : -1.0) * HIP_Z;
			int hip = LEG + i * 3;
			t.mid().on(hip).tint(DARK).tile(PeopleTiles.METAL).round(x, HIP_Y - 0.06, z, 0.052, HIP_Y + 0.05, 0.05, 8, true, true);
			t.all().on(hip + 1).tint(paint).tile(DroidsTiles.SHELL).block(x - 0.032, HIP_Y - THIGH + 0.03, z - 0.035, x + 0.032, HIP_Y - 0.03, z + 0.035, 0.0, 0.0, 0.01, 0.01, Tailor.ALL);
			t.near().tint(0xC8CACC).tile(PeopleTiles.METAL).bar(x, HIP_Y - 0.06, z - 0.05, x, HIP_Y - THIGH + 0.05, z - 0.045, 0.01).tint(DARK).bar(x, HIP_Y - 0.05, z - 0.05, x, HIP_Y - 0.18, z - 0.05, 0.015);
			double k = HIP_Y - THIGH;
			t.mid().on(hip + 2).tint(DARK);
			drum(t, x - 0.042, x + 0.042, k, z, 0.036, 0.036, 8, true, true);
			t.all().tint(STEEL).tile(PeopleTiles.METAL).block(x - 0.018, k - SHIN + 0.06, z - 0.02, x + 0.018, k, z + 0.02, 0.0, 0.0, 0.004, 0.004, Tailor.ALL);
			t.mid().tint(paint).tile(DroidsTiles.SHELL).block(x - 0.027, k - 0.27, z - 0.03, x + 0.027, k - 0.04, z + 0.03, 0.002, 0.002, 0.008, 0.008, Tailor.ALL);
			t.tint(0x2C2E32).tile(Folk2Tiles.TREAD).round(x, k - SHIN - 0.03, z, 0.05, k - SHIN + 0.02, 0.034, 8, true, true).tint(DARK).tile(PeopleTiles.METAL).round(x, k - SHIN + 0.01, z, 0.026, k - SHIN + 0.07, 0.022, 6, false, false);
		}

		return t.all().white().done();
	}
}
