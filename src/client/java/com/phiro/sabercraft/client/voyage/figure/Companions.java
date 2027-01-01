package com.phiro.sabercraft.client.voyage.figure;

import java.util.Map;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.DroidsTiles;
import com.phiro.sabercraft.client.interior.tiles.Folk2Tiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: the droids one calls to one's side outside the story, with bodies and manners like those of
 * the second chapter's: two astromechs, the rolling ball, the small black box on wheels, and three that
 * walk on two legs. (The probe is the one of {@link Hover}.)
 */
final class Companions {
	private static final int WHITE = 0xF4F6F8;
	private static final int SILVER = 0xC4CAD0;
	private static final int BLUE = 0x2C55B4;
	private static final int DARK = 0x33363B;
	private static final int STEEL = 0x8E949B;

	private Companions() {
	}

	static void init() {
		Machine.add("r2d2", seed -> new Dome(seed, false));
		Machine.add("chopper", seed -> new Dome(seed, true));
		Machine.add("bb8", Ball::new);
		Machine.add("mouse", Mouse::new);
	}

	static void all(Map<String, Figures.Maker> to) {
		to.put("c3po", v -> golden());
		to.put("k2so", v -> enforcer());
		to.put("b1", v -> battle());
	}

	// --- Round things -----------------------------------------------------------------------------------------

	/**
	 * A piece of a ball round (0, cy, cz): from {@code a0} to {@code a1} round the upright axis (degrees, 0 ahead,
	 * + to its left), from {@code e0} to {@code e1} up from its equator, {@code squash} as high as it is wide.
	 */
	private static void patch(Tailor t, double cy, double cz, double r, double squash, double a0, double a1, double e0, double e1, double fine) {
		int na = Math.max(1, (int) Math.round(Math.abs(a1 - a0) / fine));
		int ne = Math.max(1, (int) Math.round(Math.abs(e1 - e0) / fine));

		for (int i = 0; i < na; i++) {
			for (int k = 0; k < ne; k++) {
				double a = a0 + (a1 - a0) * i / na;
				double b = a0 + (a1 - a0) * (i + 1) / na;
				double lo = e0 + (e1 - e0) * k / ne;
				double hi = e0 + (e1 - e0) * (k + 1) / ne;
				t.free(ball(cy, cz, r, squash, a, hi), ball(cy, cz, r, squash, a, lo), ball(cy, cz, r, squash, b, lo), ball(cy, cz, r, squash, b, hi));
			}
		}
	}

	private static float[] ball(double cy, double cz, double r, double squash, double a, double e) {
		double c = Math.cos(Math.toRadians(e)) * r;
		return Machine.v(Math.sin(Math.toRadians(a)) * c, cy + Math.sin(Math.toRadians(e)) * r * squash, cz + Math.cos(Math.toRadians(a)) * c);
	}

	/** A round limb between two heights on the bone at hand, drawn in at both ends. */
	private static void limb(Tailor t, double y0, double y1, double r0, double r1, int n) {
		double e = (y1 - y0) * 0.1;
		t.round(0.0, y0 + e, 0.0, r0, y1 - e, r1, n, false, false).round(0.0, y0, 0.0, r0 * 0.72, y0 + e, r0, n, false, true).round(0.0, y1 - e, 0.0, r1, y1, r1 * 0.72, n, true, false);
	}

	private static void lamp(Tailor t, int anim, int argb, double x0, double y0, double x1, double y1, double z) {
		t.glow(anim).when(FigureModel.EXTRA_1).tintAlpha(argb).plain().sheet(x0, y0, x1, y1, z, true, false).solid().when(FigureModel.ALWAYS);
	}

	// --- The two astromechs -----------------------------------------------------------------------------------

	/**
	 * A drum under a dome, on two legs; when it drives it leans back on them and a third foot comes out of
	 * its belly. It rocks from leg to leg when it has something to say, and its dome is never still for long.
	 */
	private static final class Dome extends Machine {
		private static final Frame FRAME = new Frame();
		private static final int BODY = FRAME.bone(0, 0.0, 0.66, 0.0);
		private static final int DOME = FRAME.bone(BODY, 0.0, 0.745, 0.0);
		private static final int LEG_R = FRAME.bone(0, -0.27, 0.66, 0.0);
		private static final int LEG_L = FRAME.bone(0, 0.27, 0.66, 0.0);
		private static final int FOOT = FRAME.bone(0, 0.0, 0.0, 0.17);
		private static final int ARM = FRAME.bone(BODY, 0.1, 0.5, 0.12);
		private static final int MAST = FRAME.bone(DOME, -0.07, 0.93, -0.05);
		/** The second one's two thin arms, folded on its dome. */
		private static final int GRAB_R = FRAME.bone(DOME, -0.2, 0.79, 0.02);
		private static final int GRAB_L = FRAME.bone(DOME, 0.2, 0.79, 0.02);
		private static final int TIP_R = FRAME.bone(GRAB_R, -0.2, 0.79, 0.2);
		private static final int TIP_L = FRAME.bone(GRAB_L, 0.2, 0.79, 0.2);

		private static FigureModel first;
		private static FigureModel second;

		private final boolean grumpy;
		private float lean;
		private float rock;
		private float arm;
		private float mast;
		private float spin;
		private float reach;

		Dome(int seed, boolean grumpy) {
			super(FRAME, seed);
			this.grumpy = grumpy;
		}

		@Override
		protected FigureModel model(int number) {
			if (this.grumpy) {
				return second == null ? second = chopper() : second;
			}

			return first == null ? first = r2d2() : first;
		}

		@Override
		protected float curious() {
			return 95.0F;
		}

		@Override
		protected void solve(ActorView a) {
			float t = this.t;
			float dt = this.dt;
			float speed = Math.abs(this.ahead);
			boolean works = this.is("open", "weld", "repair", "tinker", "type", "write");
			boolean plays = this.is("dance", "sing", "cheer", "laugh", "wave");
			this.lean = ease(this.lean, speed > 0.25F && this.broken < 0.5F ? 1.0F : 0.0F, dt * 5.0F);
			this.arm = ease(this.arm, works ? 1.0F : 0.0F, dt * 6.0F);
			this.mast = ease(this.mast, this.is("think", "lookout", "count") || this.idle() && !this.grumpy && this.hash(this.turnOf(6.1F), 31) > 0.8F ? 1.0F : 0.0F, dt * 4.0F);
			this.reach = ease(this.reach, this.grumpy && (works || plays || this.voice > 0.4F) ? 1.0F : 0.0F, dt * 7.0F);
			// A quick turn of the whole dome when it has found something out.
			this.spin = works && this.age < 1.3F || plays ? this.spin + dt * 330.0F : this.spin % 360.0F > 8.0F ? Math.min(360.0F, this.spin % 360.0F + dt * 330.0F) % 360.0F : 0.0F;
			float stamp = this.voice * 5.0F * Mth.sin(t * 8.2F) + (plays ? 7.0F * Mth.sin(t * 6.4F) : 0.0F) + this.bump * 8.0F * Mth.sin(t * 23.0F);
			this.rock = ease(this.rock, stamp, dt * 18.0F);
			float jolt = Mth.clamp(speed * 0.0022F, 0.0F, 0.005F) * (Mth.sin(this.rolled * 31.0F) + Mth.sin(this.rolled * 19.0F));
			float back = -13.0F * this.lean - Mth.clamp(this.push * 1.2F, -7.0F, 7.0F) + (this.is("nod") ? 5.0F * Mth.sin(t * 7.0F) : 0.0F) + 6.0F * this.asleep;
			this.root();
			this.roll(0, this.rock * 0.5F + this.broken * 74.0F);
			this.place(BODY, 0.0F, jolt - 0.025F * this.lean, 0.0F);
			this.pitch(BODY, back);
			this.roll(BODY, this.rock * 0.5F + Mth.clamp(this.turning * speed * 0.015F, -5.0F, 5.0F));

			for (int s = 0; s < 2; s++) {
				int leg = s == 0 ? LEG_R : LEG_L;
				this.place(leg, 0.0F, Math.max(0.0F, (s == 0 ? -1.0F : 1.0F) * this.rock * 0.004F), -0.05F * this.lean);
				this.pitch(leg, -4.0F * this.lean + (s == 0 ? -1.0F : 1.0F) * Mth.clamp(this.turning * 0.02F, -5.0F, 5.0F) * (1.0F - this.lean));
			}

			this.place(FOOT, 0.0F, 0.19F * (1.0F - this.lean), -0.14F * (1.0F - this.lean));
			this.place(DOME);
			this.yaw(DOME, this.look + this.spin + (this.is("shakehead") ? 38.0F * Mth.sin(t * 9.0F) : 0.0F) + this.voice * 14.0F * Mth.sin(t * 4.1F));
			this.pitch(DOME, Mth.clamp(this.down * 0.12F, -5.0F, 5.0F));
			this.place(ARM, 0.0F, 0.0F, -0.17F * (1.0F - this.arm));
			this.roll(ARM, this.arm > 0.9F ? t * 260.0F % 360.0F : 0.0F);
			this.place(MAST, 0.0F, -0.17F * (1.0F - this.mast), 0.0F);
			this.yaw(MAST, this.mast > 0.6F ? 70.0F * Mth.sin(t * 1.6F) : 0.0F);

			for (int s = 0; s < 2; s++) {
				float side = s == 0 ? -1.0F : 1.0F;
				this.place(s == 0 ? GRAB_R : GRAB_L);
				this.pitch(s == 0 ? GRAB_R : GRAB_L, -this.reach * (48.0F + 26.0F * Mth.sin(t * 7.0F + s * 2.1F)));
				this.yaw(s == 0 ? GRAB_R : GRAB_L, side * 20.0F * this.reach);
				this.place(s == 0 ? TIP_R : TIP_L);
				this.yaw(s == 0 ? TIP_R : TIP_L, -side * Mth.lerp(this.reach, 128.0F, 24.0F + 20.0F * Mth.sin(t * 9.0F + s)));
			}
		}

		@Override
		protected void lights(MeshBuilder b, ActorView a, float[] w) {
			if (this.is("weld", "open") && this.arm > 0.9F) {
				this.sparks(b, w, ARM, 0.5F, 0x9FD4FF, 0.1, 0.5, 0.33);
			}

			if (this.broken > 0.5F) {
				this.smoke(b, w, DOME, 0.0F, 0.95F, 0.0F, 0x4A4C50, 0.4F);
			}
		}

		/** A leg: the shoulder's drum, the strut, the ankle, the foot with its battery and its cable. */
		private static void leg(Tailor t, int s, int plate, int stripe, int foot, double w) {
			double in = s * 0.232;
			double out = s * 0.315;
			t.all().solid().on(s < 0 ? LEG_R : LEG_L).tint(plate).tile(PeopleTiles.PLATE);
			drum(t, Math.min(in, out), Math.max(in, out), 0.66, 0.0, 0.092, 0.092, 12, true, true);
			double x0 = Math.min(s * 0.242, s * 0.306);
			double x1 = Math.max(s * 0.242, s * 0.306);
			t.block(x0, 0.24, -w, x1, 0.66, w, 0.0, 0.006, 0.0, 0.008, Tailor.ALL);
			t.mid().tint(stripe).box(Math.min(s * 0.3, s * 0.312), 0.3, -w * 0.45, Math.max(s * 0.3, s * 0.312), 0.56, w * 0.45);
			drum(t, Math.min(s * 0.312, s * 0.324), Math.max(s * 0.312, s * 0.324), 0.66, 0.0, 0.052, 0.046, 10, true, true);
			t.all().tint(STEEL).tile(PeopleTiles.METAL).box(x0 + 0.008, 0.15, -w * 0.62, x1 - 0.008, 0.25, w * 0.62);
			double f0 = Math.min(s * 0.212, s * 0.342);
			double f1 = Math.max(s * 0.212, s * 0.342);
			t.tint(foot).tile(PeopleTiles.PLATE).block(f0, 0.03, -0.16, f1, 0.17, 0.16, 0.022, 0.065, 0.0, 0.0, Tailor.ALL);
			t.tint(0x1C1E21).tile(Folk2Tiles.TREAD).box(f0 + 0.014, 0.0, -0.135, f1 - 0.014, 0.035, 0.135);
			t.mid().tint(SILVER).tile(PeopleTiles.METAL);
			int from = t.quads();
			t.round(s * 0.342, -0.065, 0.0, 0.026, 0.065, 0.026, 8, true, true).turn(from, 0, 90.0F, 0.0, 0.0, 0.0).move(from, 0.0, 0.085, 0.0);
			t.near().tint(0x2A2C30).tile(PeopleTiles.HOSE);
			hose(t, s * 0.3, 0.25, w * 0.7, s * 0.35, 0.22, w + 0.07, s * 0.318, 0.14, 0.1, 0.0075, 4);
			hose(t, s * 0.3, 0.25, -w * 0.7, s * 0.35, 0.22, -w - 0.07, s * 0.318, 0.14, -0.1, 0.0075, 4);
		}

		/** The foot that comes out of the belly. */
		private static void middle(Tailor t, int plate) {
			t.all().solid().on(FOOT).tint(STEEL).tile(PeopleTiles.METAL).box(-0.04, 0.12, 0.13, 0.04, 0.3, 0.2);
			t.tint(plate).tile(PeopleTiles.PLATE).block(-0.075, 0.03, 0.06, 0.075, 0.13, 0.28, 0.02, 0.05, 0.0, 0.0, Tailor.ALL);
			t.tint(0x1C1E21).tile(Folk2Tiles.TREAD).box(-0.06, 0.0, 0.08, 0.06, 0.035, 0.26);
		}

		/** What its body opens for: a rod with a contact that turns. */
		private static void tool(Tailor t) {
			t.mid().solid().on(ARM).tint(STEEL).tile(PeopleTiles.METAL).bar(0.1, 0.5, 0.1, 0.1, 0.5, 0.31, 0.011).tint(0x2A2C30);
			barrel(t, 0.1, 0.5, 0.29, 0.325, 0.019, 0.014, 8, true, true);
			t.near().tint(0xD8B050).bar(0.092, 0.5, 0.32, 0.092, 0.5, 0.345, 0.003).bar(0.108, 0.5, 0.32, 0.108, 0.5, 0.345, 0.003);
		}

		private static FigureModel r2d2() {
			Tailor t = FRAME.tailor();
			double r = 0.226;
			// The drum, drawn in below, a dark slit under the dome.
			t.all().solid().on(BODY).tint(WHITE).tile(PeopleTiles.PLATE).cloth(PeopleTiles.PLATE, 0.5F).round(0.0, 0.24, 0.0, r, 0.712, r, 16, false, false);
			t.tint(SILVER).cloth(PeopleTiles.METAL, 0.5F).round(0.0, 0.18, 0.0, r * 0.74, 0.24, r, 16, false, true).round(0.0, 0.712, 0.0, r, 0.73, r * 0.97, 16, false, false);
			t.tint(0x1B1D20).plain().round(0.0, 0.73, 0.0, r * 0.94, 0.746, r * 0.94, 16, false, false);

			// Panels all the way round: ahead the two long arms, the vents and the slots for coins, blue ones behind.
			double z = r * Math.cos(Math.PI / 16.0);
			t.mid().tint(BLUE).tile(PeopleTiles.PLATE);
			panel(t, -0.088, 0.644, 0.088, 0.676, z - 0.014, 0.026, 0.004);
			panel(t, -0.088, 0.6, 0.088, 0.632, z - 0.014, 0.026, 0.004);
			t.tint(SILVER).tile(PeopleTiles.METAL);
			panel(t, -0.036, 0.505, 0.036, 0.58, z - 0.006, 0.014, 0.005);
			panel(t, -0.036, 0.395, 0.036, 0.495, z - 0.006, 0.014, 0.005);
			t.tint(0x5D7FC8).tile(PeopleTiles.GRILLE).sheet(-0.028, 0.513, 0.028, 0.572, z + 0.0095, true, false).sheet(-0.028, 0.403, 0.028, 0.487, z + 0.0095, true, false);
			t.near().tint(0xA8AEB6).tile(PeopleTiles.PLATE);
			panel(t, -0.03, 0.285, 0.03, 0.375, z - 0.006, 0.011, 0.004);

			for (int i = 0; i < 12; i++) {
				if (i == 0) {
					continue;
				}

				int from = t.quads();
				boolean blue = i % 3 != 0;
				t.mid().tint(blue ? BLUE : 0xDDE2E8).tile(PeopleTiles.PLATE);
				double h0 = i == 1 || i == 11 ? 0.29 : 0.3;
				double h1 = i == 1 || i == 11 ? 0.47 : i % 2 == 0 ? 0.56 : 0.66;
				panel(t, -0.036, h0, 0.036, h1, z - 0.004, 0.011, 0.005);

				if (i == 1 || i == 11) {
					panel(t, -0.036, 0.49, 0.036, 0.57, z - 0.004, 0.011, 0.005);
					t.near().tint(0x17191C).plain().sheet(-0.006, 0.503, 0.006, 0.557, z + 0.0085, true, false);
				} else if (i % 2 == 0) {
					t.near().tint(SILVER).tile(PeopleTiles.GRILLE).sheet(-0.034, 0.585, 0.034, 0.655, z + 0.004, true, false);
				}

				t.turn(from, 1, i * 30.0F, 0.0, 0.0, 0.0);
			}

			// The dome: silver, a blue band, blue fields between its seams.
			double cy = 0.75;
			double d = 0.222;
			t.all().on(DOME).tint(BLUE).tile(PeopleTiles.METAL).round(0.0, cy - 0.005, 0.0, d + 0.003, cy + 0.026, d + 0.002, 16, false, false);
			t.tint(SILVER).cloth(PeopleTiles.METAL, 0.6F);
			patch(t, cy + 0.02, 0.0, d, 0.97, 11.25, 371.25, 0.0, 88.0, 22.0);
			t.mid().tint(BLUE).tile(PeopleTiles.METAL);

			for (int i = 0; i < 6; i++) {
				double a = 30.0 + i * 60.0;
				patch(t, cy + 0.02, 0.0, d + 0.004, 0.97, a - 15.0, a + 15.0, 50.0, 72.0, 15.0);

				if (i % 2 == 1 || i == 4) {
					patch(t, cy + 0.02, 0.0, d + 0.004, 0.97, a - 11.0, a + 11.0, 12.0, 38.0, 13.0);
				}
			}

			t.tint(0xE8ECEF);
			patch(t, cy + 0.02, 0.0, d + 0.005, 0.97, 0.0, 360.0, 78.0, 89.0, 45.0);
			// The eye in its blue housing; the small round lamps; the two bars that count; three little projectors.
			t.all().tint(BLUE).tile(PeopleTiles.PLATE).block(-0.056, cy + 0.088, 0.12, 0.056, cy + 0.19, 0.242, 0.008, 0.02, 0.0, 0.0, Tailor.ALL);
			t.tint(0x0B0C0E).tile(PeopleTiles.METAL);
			barrel(t, 0.0, cy + 0.137, 0.23, 0.262, 0.04, 0.036, 12, true, false);
			t.near().tint(0x2A3038).plain();
			barrel(t, 0.0, cy + 0.137, 0.258, 0.266, 0.031, 0.022, 12, true, false);
			t.glow(InteriorScene.ANIM_SLOW).when(FigureModel.EXTRA_1).tintAlpha(0xB0FF4030).tile(Folk2Tiles.EYE_GLOW).sheet(-0.012, cy + 0.125, 0.012, cy + 0.149, 0.2675, true, false).tintAlpha(0xA0FFFFFF).plain().sheet(-0.02, cy + 0.147, -0.01, cy + 0.155, 0.2672, true, false).solid().when(FigureModel.ALWAYS);

			for (int s = -1; s <= 1; s += 2) {
				int from = t.quads();
				t.mid().tint(SILVER).tile(PeopleTiles.METAL);
				barrel(t, 0.0, cy + 0.055, 0.2, 0.226, 0.021, 0.019, 8, true, false);
				t.glow(InteriorScene.ANIM_BLINK).when(FigureModel.EXTRA_1).tintAlpha(s < 0 ? 0xFFFF4A38 : 0xFF58A8FF).tile(Folk2Tiles.EYE_GLOW).sheet(-0.016, cy + 0.039, 0.016, cy + 0.071, 0.2275, true, false).solid().when(FigureModel.ALWAYS);
				t.turn(from, 1, s < 0 ? -9.0F : 158.0F, 0.0, 0.0, 0.0);
				from = t.quads();
				t.near().tint(0x101318).plain().box(-0.036, cy + 0.045 + s * 0.016 - 0.011, 0.2, 0.036, cy + 0.045 + s * 0.016 + 0.011, 0.221);

				for (int i = 0; i < 6; i++) {
					lamp(t, i % 2 == 0 ? InteriorScene.ANIM_BLINK : InteriorScene.ANIM_SLOW, i % 3 == 0 ? 0xFFF4FAFF : 0xFF6AA8FF, -0.031 + i * 0.011, cy + 0.045 + s * 0.016 - 0.006, -0.024 + i * 0.011, cy + 0.045 + s * 0.016 + 0.006, 0.2222);
				}

				t.turn(from, 1, 26.0F, 0.0, 0.0, 0.0);
			}

			for (int i = 0; i < 3; i++) {
				int from = t.quads();
				double e = i == 0 ? 36.0 : i == 1 ? 62.0 : 30.0;
				t.near().tint(0xA8AEB6).tile(PeopleTiles.METAL);
				barrel(t, 0.0, 0.0, 0.0, 0.028, 0.017, 0.013, 8, false, false);
				t.tint(0x15171A);
				barrel(t, 0.0, 0.0, 0.02, 0.036, 0.008, 0.007, 6, true, false);
				t.turn(from, 0, (float) -e, 0.0, 0.0, 0.0).move(from, 0.0, cy + 0.02 + Math.sin(Math.toRadians(e)) * d * 0.97, Math.cos(Math.toRadians(e)) * d).turn(from, 1, i == 0 ? -42.0F : i == 1 ? 74.0F : 196.0F, 0.0, 0.0, 0.0);
			}

			// What it puts up to look over others: a tube with a small glass.
			t.mid().on(MAST).tint(SILVER).tile(PeopleTiles.METAL).bar(-0.07, 0.78, -0.05, -0.07, 0.985, -0.05, 0.01).tint(BLUE).box(-0.088, 0.965, -0.07, -0.052, 1.0, -0.022);
			lamp(t, InteriorScene.ANIM_SHIMMER, 0xFF8FD0FF, -0.081, 0.973, -0.059, 0.993, -0.0215);
			t.solid();
			leg(t, -1, WHITE, BLUE, WHITE, 0.056);
			leg(t, 1, WHITE, BLUE, WHITE, 0.056);
			middle(t, WHITE);
			tool(t);
			return t.all().white().done();
		}

		private static FigureModel chopper() {
			int orange = 0xD2691E;
			int cream = 0xE8DDB8;
			int grey = 0x8C9298;
			Tailor t = FRAME.tailor();
			double r = 0.212;
			// A squat drum, wider below the middle, patched together.
			t.all().solid().on(BODY).tint(orange).cloth(DroidsTiles.SHELL, 0.5F).round(0.0, 0.4, 0.0, r * 1.06, 0.69, r * 0.96, 14, false, false);
			t.tint(cream).round(0.0, 0.24, 0.0, r * 0.94, 0.4, r * 1.06, 14, false, false).tint(grey).tile(PeopleTiles.METAL).round(0.0, 0.19, 0.0, r * 0.7, 0.24, r * 0.94, 14, false, true);
			t.tint(0x2A2C30).round(0.0, 0.69, 0.0, r * 0.98, 0.745, r * 0.98, 14, false, false);
			double z = r * 0.985;
			t.mid().tint(cream).tile(DroidsTiles.HATCH);
			panel(t, -0.07, 0.5, 0.07, 0.655, z - 0.002, 0.02, 0.006);
			t.tint(0xC8A040).tile(PeopleTiles.PLATE);
			panel(t, -0.085, 0.415, -0.01, 0.48, z + 0.002, 0.016, 0.004);
			t.tint(0x4A4E54).tile(PeopleTiles.GRILLE);
			panel(t, 0.005, 0.415, 0.085, 0.48, z + 0.002, 0.016, 0.004);

			for (int i = 1; i < 8; i++) {
				int from = t.quads();
				t.mid().tint(i % 3 == 0 ? grey : i % 3 == 1 ? 0xE0913C : cream).tile(i % 2 == 0 ? DroidsTiles.HATCH : DroidsTiles.SHELL);
				panel(t, -0.05, 0.43, 0.05, i % 2 == 0 ? 0.58 : 0.64, z + 0.001, 0.014, 0.005);
				t.turn(from, 1, i * 45.0F, 0.0, 0.0, 0.0);
			}

			// The head: a low, broad dome with a brow, one big eye and two small ones.
			double cy = 0.75;
			double d = 0.224;
			t.all().on(DOME).tint(grey).tile(PeopleTiles.METAL).round(0.0, cy - 0.004, 0.0, d * 0.98, cy + 0.03, d, 14, false, true);
			t.tint(orange).cloth(DroidsTiles.SHELL, 0.5F);
			patch(t, cy + 0.03, 0.0, d, 0.72, 0.0, 360.0, 0.0, 44.0, 22.0);
			t.tint(cream);
			patch(t, cy + 0.03, 0.0, d, 0.72, 0.0, 360.0, 44.0, 88.0, 22.0);
			t.mid().tint(0xE0B23C).tile(PeopleTiles.PLATE);
			patch(t, cy + 0.03, 0.0, d + 0.004, 0.72, 130.0, 230.0, 8.0, 34.0, 20.0);
			t.all().tint(0x3A3E44).tile(PeopleTiles.PLATE).block(-0.125, cy + 0.05, 0.13, 0.125, cy + 0.118, 0.234, 0.01, 0.02, 0.0, 0.0, Tailor.ALL);
			lens(t, -0.045, cy + 0.084, 0.228, 0.027, 0.026, 0xFFD070, InteriorScene.ANIM_SHIMMER);
			lens(t, 0.038, cy + 0.084, 0.228, 0.019, 0.022, 0xFF9A50, InteriorScene.ANIM_SHIMMER);
			lens(t, 0.09, cy + 0.084, 0.224, 0.012, 0.018, 0xFF5040, InteriorScene.ANIM_BLINK);
			t.mid().tint(grey).tile(PeopleTiles.METAL).bar(0.13, cy + 0.12, -0.06, 0.155, cy + 0.31, -0.085, 0.006, 0.003).near().tint(0xD04028).plain().box(0.15, cy + 0.305, -0.092, 0.162, cy + 0.32, -0.078);
			// The thin arms on its head.

			for (int s = -1; s <= 1; s += 2) {
				t.all().on(DOME).tint(grey).tile(PeopleTiles.METAL);
				drum(t, Math.min(s * 0.19, s * 0.232), Math.max(s * 0.19, s * 0.232), 0.79, 0.02, 0.036, 0.036, 10, true, true);
				t.on(s < 0 ? GRAB_R : GRAB_L).tint(0xB8BEC4).bar(s * 0.215, 0.79, 0.02, s * 0.2, 0.79, 0.2, 0.013, 0.01);
				t.on(s < 0 ? TIP_R : TIP_L).tint(orange).bar(s * 0.2, 0.79, 0.19, s * 0.2, 0.79, 0.34, 0.01, 0.012).mid().tint(0x4A4E54).bar(s * 0.2 - 0.012, 0.79, 0.335, s * 0.2 - 0.028, 0.79, 0.385, 0.006).bar(s * 0.2 + 0.012, 0.79, 0.335, s * 0.2 + 0.028, 0.79, 0.385, 0.006);
			}

			// (The mast stays in: it has none.)
			leg(t, -1, cream, orange, orange, 0.066);
			leg(t, 1, grey, 0xC8A040, grey, 0.056);
			middle(t, cream);
			tool(t);
			return t.all().white().done();
		}
	}

	// --- The ball ------------------------------------------------------------------------------------------------

	/** A ball that rolls under a head that stays on top: it leans into its way and tilts when it is spoken to. */
	private static final class Ball extends Machine {
		private static final double R = 0.25;
		private static final Frame FRAME = new Frame();
		private static final int SHELL = FRAME.bone(0, 0.0, R, 0.0);
		private static final int ROUND = FRAME.bone(0, 0.0, R, 0.0);
		private static final int HEAD = FRAME.bone(ROUND, 0.0, R, 0.0);

		private static FigureModel model;
		private float lean;
		private float tilt;
		private float hop;

		Ball(int seed) {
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
		protected float tall() {
			return 0.5F;
		}

		@Override
		protected float curious() {
			return 70.0F;
		}

		@Override
		protected void solve(ActorView a) {
			float t = this.t;
			boolean plays = this.is("dance", "sing", "cheer", "laugh", "wave", "open");
			this.lean = ease(this.lean, Mth.clamp(this.ahead * 5.0F + this.push * 2.2F, -24.0F, 30.0F), this.dt * 7.0F);
			this.tilt = ease(this.tilt, this.heed * 13.0F * (this.hash(this.turnOf(2.7F), 7) > 0.5F ? 1.0F : -1.0F) + this.voice * 8.0F * Mth.sin(t * 6.0F) + (plays ? 12.0F * Mth.sin(t * 7.0F) : 0.0F), this.dt * 8.0F);
			this.hop = ease(this.hop, plays ? 0.05F * Math.abs(Mth.sin(t * 7.0F)) : 0.0F, this.dt * 20.0F);
			this.root();
			this.place(SHELL, 0.0F, this.hop, 0.0F);
			float way = (float) (1.0 / R) * Mth.RAD_TO_DEG;
			this.roll(SHELL, -this.drifted * way % 360.0F);
			this.pitch(SHELL, this.rolled * way % 360.0F + 14.0F + (this.ahead == 0.0F ? 1.5F * Mth.sin(t * 1.1F) : 0.0F));
			// (The head goes round the ball's middle.)
			this.place(ROUND, 0.0F, this.hop, 0.0F);
			this.pitch(ROUND, this.lean + 14.0F * this.asleep + 62.0F * this.broken + 2.0F * Mth.sin(t * 1.3F));
			this.roll(ROUND, this.tilt * 0.6F + Mth.clamp(this.turning * 0.04F, -9.0F, 9.0F) + this.bump * 14.0F * Mth.sin(t * 20.0F));
			this.place(HEAD);
			this.yaw(HEAD, this.look + (this.is("shakehead") ? 30.0F * Mth.sin(t * 9.0F) : 0.0F));
			this.pitch(HEAD, Mth.clamp(this.down * 0.35F, -14.0F, 16.0F) - this.lean * 0.35F + (this.is("nod") ? 9.0F * Mth.sin(t * 8.0F) : 0.0F));
		}

		private static FigureModel make() {
			int orange = 0xE07A28;
			int grey = 0xB4BAC0;
			Tailor t = FRAME.tailor();
			t.all().solid().on(SHELL).tint(WHITE).cloth(PeopleTiles.PLATE, 0.6F);
			patch(t, R, 0.0, R, 1.0, 0.0, 360.0, -88.0, 88.0, 22.5);

			// Six round fields, a ring of orange with grey works inside; thin seams between them.
			for (int i = 0; i < 6; i++) {
				int from = t.quads();
				t.all().tint(orange).tile(PeopleTiles.METAL);
				ring(t, 0.126, 0.168, orange);
				t.tint(grey);
				ring(t, 0.052, 0.118, grey);
				t.mid().tint(orange).tile(PeopleTiles.METAL);
				barrel(t, 0.0, 0.0, R - 0.012, R + 0.004, 0.046, 0.042, 8, true, false);
				t.near().tint(0x6A7076).tile(PeopleTiles.PLATE);

				for (int k = 0; k < 4; k++) {
					int one = t.quads();
					t.box(-0.014, 0.062, R * 0.93, 0.014, 0.1, R * 0.945 + 0.004).turn(one, 2, k * 90.0F + i * 20.0F, 0.0, 0.0, 0.0);
				}

				if (i < 4) {
					t.turn(from, 0, i * 90.0F, 0.0, 0.0, 0.0);
				} else {
					t.turn(from, 1, i == 4 ? 90.0F : -90.0F, 0.0, 0.0, 0.0);
				}

				t.move(from, 0.0, R, 0.0);
			}

			// The head: a dome on a ring, orange lines round it, one large black eye and a small one beside it.
			double y = R + R * 0.9;
			double r = 0.158;
			t.all().on(HEAD).tint(grey).tile(PeopleTiles.METAL).round(0.0, y - 0.012, 0.0, r * 0.84, y + 0.022, r, 14, false, true);
			t.tint(orange).round(0.0, y + 0.022, 0.0, r + 0.002, y + 0.036, r + 0.002, 14, false, false);
			t.tint(WHITE).cloth(PeopleTiles.PLATE, 0.6F).round(0.0, y + 0.036, 0.0, r, y + 0.062, r * 0.985, 14, false, false);
			patch(t, y + 0.06, 0.0, r * 0.985, 0.86, 0.0, 360.0, 0.0, 88.0, 25.7);
			t.mid().tint(orange).tile(PeopleTiles.METAL);
			patch(t, y + 0.06, 0.0, r * 0.985 + 0.003, 0.86, 0.0, 360.0, 44.0, 52.0, 25.7);
			t.tint(grey);
			patch(t, y + 0.06, 0.0, r * 0.985 + 0.003, 0.86, 120.0, 240.0, 4.0, 34.0, 20.0);
			t.all().tint(0x25282C).tile(PeopleTiles.METAL);
			barrel(t, 0.0, y + 0.098, 0.1, 0.163, 0.045, 0.043, 12, true, false);
			t.near().tint(0x08090A).plain();
			barrel(t, 0.0, y + 0.098, 0.16, 0.168, 0.036, 0.025, 12, true, false);
			t.glow(InteriorScene.ANIM_SLOW).when(FigureModel.EXTRA_1).tintAlpha(0xA0FF6040).tile(Folk2Tiles.EYE_GLOW).sheet(-0.01, y + 0.088, 0.01, y + 0.108, 0.1695, true, false).tintAlpha(0xB0FFFFFF).plain().sheet(-0.022, y + 0.112, -0.011, y + 0.121, 0.1692, true, false).solid().when(FigureModel.ALWAYS);
			t.mid().tint(grey).tile(PeopleTiles.METAL);
			barrel(t, 0.066, y + 0.062, 0.12, 0.155, 0.021, 0.019, 8, true, false);
			lamp(t, InteriorScene.ANIM_SHIMMER, 0xFF80D8FF, 0.056, y + 0.052, 0.076, y + 0.072, 0.1565);
			t.tint(0xA8AEB4).tile(PeopleTiles.METAL).bar(-0.05, y + 0.16, -0.045, -0.05, y + 0.29, -0.045, 0.004, 0.003).bar(0.03, y + 0.18, -0.03, 0.03, y + 0.235, -0.03, 0.006, 0.005);
			return t.all().white().done();
		}

		/** A ring on the ball's surface, ahead, between two distances from its middle line. */
		private static void ring(Tailor t, double inner, double outer, int tint) {
			double far = R + 0.0035;
			double z0 = Math.sqrt(far * far - inner * inner);
			double z1 = Math.sqrt(far * far - outer * outer);
			int n = 16;
			t.tint(tint);

			for (int i = 0; i < n; i++) {
				double a = Math.PI * 2.0 * i / n;
				double b = Math.PI * 2.0 * (i + 1) / n;
				t.free(Machine.v(Math.sin(a) * outer, Math.cos(a) * outer, z1), Machine.v(Math.sin(a) * inner, Math.cos(a) * inner, z0), Machine.v(Math.sin(b) * inner, Math.cos(b) * inner, z0),
						Machine.v(Math.sin(b) * outer, Math.cos(b) * outer, z1));
			}
		}
	}

	// --- The box on wheels -----------------------------------------------------------------------------------------

	/** A black box that always has somewhere to be: it nods when it brakes and spins when it is pleased. */
	private static final class Mouse extends Machine {
		private static final Frame FRAME = new Frame();
		private static final int BODY = FRAME.bone(0, 0.0, 0.06, 0.0);
		private static final int WHEEL = FRAME.bone(0, -0.115, 0.045, -0.12);

		static {
			FRAME.bone(0, 0.115, 0.045, -0.12);
			FRAME.bone(0, -0.115, 0.045, 0.12);
			FRAME.bone(0, 0.115, 0.045, 0.12);
		}

		private static FigureModel model;
		private float spin;
		private float dip;

		Mouse(int seed) {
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
		protected float tall() {
			return 0.3F;
		}

		@Override
		protected void solve(ActorView a) {
			float t = this.t;
			float speed = Math.abs(this.ahead);
			boolean plays = this.is("dance", "sing", "cheer", "laugh", "wave");
			this.spin = plays ? this.spin + this.dt * 420.0F : this.spin % 360.0F > 8.0F ? Math.min(360.0F, this.spin % 360.0F + this.dt * 420.0F) % 360.0F : 0.0F;
			this.dip = ease(this.dip, Mth.clamp(this.push * -1.6F, -9.0F, 9.0F) + this.voice * 4.0F * Mth.sin(t * 12.0F) + this.bump * 9.0F * Mth.sin(t * 24.0F), this.dt * 16.0F);
			this.root();
			this.yaw(0, this.spin + (this.idle() && this.hash(this.turnOf(3.3F), 5) > 0.7F ? 9.0F * Mth.sin(t * 9.0F) * this.hash(this.turnOf(3.3F), 6) : 0.0F));
			this.roll(0, this.broken * 84.0F);
			this.place(BODY, 0.0F, Mth.clamp(speed * 0.0016F, 0.0F, 0.004F) * (Mth.sin(this.rolled * 43.0F) + Mth.sin(this.rolled * 27.0F)), 0.0F);
			this.pitch(BODY, this.dip);
			this.roll(BODY, Mth.clamp(this.turning * speed * 0.02F, -7.0F, 7.0F));

			for (int i = 0; i < 4; i++) {
				this.place(WHEEL + i);
				this.wheel(WHEEL + i, 0.045F, i % 2 == 0 ? -0.115F : 0.115F);
			}
		}

		private static FigureModel make() {
			Tailor t = FRAME.tailor();
			int black = 0x3A3D44;
			t.all().solid().on(BODY).tint(0x24262A).tile(PeopleTiles.METAL).box(-0.1, 0.035, -0.19, 0.1, 0.07, 0.19);
			t.tint(0xFFFFFF).tile(DroidsTiles.M31_SHELL).block(-0.135, 0.065, -0.215, 0.135, 0.19, 0.215, 0.0, 0.0, 0.012, 0.018, Tailor.ALL);
			t.tile(DroidsTiles.M31_TOP).block(-0.135, 0.19, -0.215, 0.135, 0.268, 0.215, 0.035, 0.06, 0.0, 0.0, Tailor.ALL);
			// Ahead: a grille and two lamps; on its back a hatch, pipes along its sides, a stub of an antenna.
			t.mid().tint(0x9AA0A8).tile(PeopleTiles.GRILLE).sheet(-0.08, 0.095, 0.08, 0.17, 0.2165, true, false);
			t.tint(black).tile(PeopleTiles.PLATE);
			panel(t, -0.116, 0.205, 0.0, 0.245, 0.178, 0.022, 0.004);

			for (int s = -1; s <= 1; s += 2) {
				t.mid().tint(0x6A7078).tile(PeopleTiles.METAL).bar(s * 0.139, 0.165, -0.16, s * 0.139, 0.165, 0.15, 0.008).bar(s * 0.139, 0.145, -0.16, s * 0.139, 0.145, 0.06, 0.006);
				t.near().tint(0x50545C).tile(PeopleTiles.PLATE).box(Math.min(s * 0.13, s * 0.146), 0.09, -0.06, Math.max(s * 0.13, s * 0.146), 0.13, 0.05);
				lamp(t, s < 0 ? InteriorScene.ANIM_BLINK : InteriorScene.ANIM_SHIMMER, s < 0 ? 0xFFFF4A38 : 0xFFF4F0D0, s * 0.105 - 0.011, 0.122, s * 0.105 + 0.011, 0.144, 0.2172);
			}

			t.near().tint(0x8A9098).tile(DroidsTiles.HATCH).box(-0.055, 0.262, -0.1, 0.055, 0.274, 0.03).tint(0x6A7078).tile(PeopleTiles.METAL).bar(0.075, 0.262, -0.12, 0.075, 0.33, -0.12, 0.004);

			for (int i = 0; i < 4; i++) {
				double x = i % 2 == 0 ? -0.115 : 0.115;
				double z = i < 2 ? -0.12 : 0.12;
				t.all().on(WHEEL + i).tint(0x3A3A3C).tile(DroidsTiles.V7_TIRE);
				drum(t, x - 0.018, x + 0.018, 0.045, z, 0.045, 0.045, 10, true, true);
				t.near().tint(0x9AA0A8).tile(PeopleTiles.METAL);
				drum(t, x - 0.021, x + 0.021, 0.045, z, 0.016, 0.016, 6, true, true);
			}

			return t.all().white().done();
		}
	}

	// --- The three who walk ----------------------------------------------------------------------------------------

	/** Polished from head to foot, one shin of another metal: upright, careful, always a little worried. */
	private static FigureModel golden() {
		Build b = new Build();
		b.leg = 0.86F;
		b.torso = 0.54F;
		b.neck = 0.07F;
		b.headH = 0.27F;
		b.headW = 0.1F;
		b.headD = 0.115F;
		b.chestW = 0.17F;
		b.waistW = 0.105F;
		b.hipW = 0.135F;
		b.chestD = 0.105F;
		b.bellyD = 0.085F;
		b.hipD = 0.1F;
		b.armW = 0.046F;
		b.foreW = 0.046F;
		b.handW = 0.042F;
		b.thighW = 0.062F;
		b.shinW = 0.055F;
		b.upper = 0.29F;
		b.fore = 0.29F;
		b.footL = 0.25F;
		b.footW = 0.06F;
		b.feet = 0.085F;
		b.stoop = 4.0F;
		b.poke = 0.02F;
		b.life = 0.75F;
		b.tempo = 0.8F;
		b.stride = 0.75F;
		b.rest = 2;
		int gold = 0xE8B23A;
		int deep = 0xB98425;
		float h = b.torso;
		float w = b.chestW;
		float d = b.chestD;
		Tailor t = new Tailor(b);
		// The breastplate with its round middle, the collar, the back.
		t.all().solid().on(Rig.CHEST).tint(gold).tile(PeopleTiles.METAL).block(-w, h * 0.46F, -d, w, h * 0.86F, d, 0.0F, 0.0F, 0.045F, 0.022F, Tailor.ALL).block(-w, h * 0.86F, -d, w, h + 0.01F, d, 0.075F, 0.045F, 0.0F, 0.0F, Tailor.ALL);
		t.mid().tint(deep);
		Machine.barrel(t, 0.0, h * 0.68, d - 0.004, d + 0.012, 0.062, 0.058, 14, true, false);
		t.tint(0xF6CC62);
		Machine.barrel(t, 0.0, h * 0.68, d + 0.01, d + 0.019, 0.044, 0.04, 14, true, false);
		t.near().tint(deep);
		Machine.barrel(t, 0.0, h * 0.68, d + 0.018, d + 0.024, 0.018, 0.016, 10, true, false);
		t.tint(deep).box(-w - 0.002F, h * 0.845F, -d - 0.002F, w + 0.002F, h * 0.86F, d + 0.002F);
		t.mid().tile(PeopleTiles.PLATE).tint(gold);
		t.box(-0.08F, h * 0.55F, -d - 0.022F, 0.08F, h * 0.82F, -d + 0.01F).near().tint(0x5A4218).tile(PeopleTiles.GRILLE).sheet(-0.055F, h * 0.6F, 0.055F, h * 0.77F, -d - 0.0235F, false, false);
		// The belly has no cover: black hoses and a few coloured wires.
		t.all().tint(0x3A3632).tile(PeopleTiles.HOSE).tube(Tailor.SIDES, new Tailor.Ring(Rig.CHEST, Rig.CHEST, -b.waistW * 0.96F, h * 0.5F, -b.bellyD, b.waistW * 0.96F, b.bellyD, 0.75F),
				new Tailor.Ring(Rig.BELLY, Rig.BELLY, -b.waistW * 0.88F, h * 0.3F, -b.bellyD * 0.9F, b.waistW * 0.88F, b.bellyD * 0.9F, 0.9F), new Tailor.Ring(Rig.PELVIS, Rig.PELVIS, -b.waistW * 0.95F, h * 0.1F, -b.bellyD, b.waistW * 0.95F, b.bellyD, 0.75F));
		int[] wires = {0xB03A2C, 0xD8C070, 0x3E6A9C, 0x8A8E92, 0xC87A30};

		for (int i = 0; i < wires.length; i++) {
			float x = -0.062F + i * 0.031F;
			t.near().on(Rig.BELLY).tint(wires[i]).plain().bar(x, h * 0.47F, b.bellyD + 0.002F, x * 0.8F + 0.012F * (i % 2 * 2 - 1), h * 0.3F, b.bellyD * 0.96F + 0.006F, 0.0055F).bar(x * 0.8F + 0.012F * (i % 2 * 2 - 1), h * 0.3F, b.bellyD * 0.96F + 0.006F, x, h * 0.13F, b.bellyD + 0.002F, 0.0055F);
		}

		t.all().on(Rig.PELVIS).tint(gold).tile(PeopleTiles.METAL).block(-b.hipW, -0.055F, -b.hipD, b.hipW, h * 0.14F, b.hipD, 0.012F, 0.008F, 0.045F, 0.02F, Tailor.ALL);
		t.mid().tint(deep).box(-b.hipW * 0.94F, h * 0.085F, -b.hipD - 0.003F, b.hipW * 0.94F, h * 0.105F, b.hipD + 0.003F);
		// The head: a smooth skull, round discs for ears, two wide eyes that glow, a mouth that is always open a little.
		float hh = b.headH;
		float hw = b.headW;
		float hd = b.headD;
		t.all().on(Rig.HEAD).tint(0x4A4038).tile(PeopleTiles.HOSE).round(0.0F, -0.1F, -0.012F, 0.044F, 0.03F, 0.04F, 10, false, false);
		t.tint(gold).tile(PeopleTiles.METAL).round(0.0F, -0.1F, -0.012F, 0.056F, -0.075F, 0.05F, 10, true, false);
		t.block(-hw * 0.72F, 0.005F, -hd * 0.72F, hw * 0.72F, hh * 0.36F, hd * 0.84F, -0.02F, -0.012F, 0.016F, 0.026F, Tailor.ALL);
		t.round(0.0F, hh * 0.34F, -0.006F, hw * 1.04F, hh * 0.66F, hw * 1.08F, 14, false, false);
		patch(t, hh * 0.66F, -0.006F, hw * 1.08F, 0.86F, 0.0, 360.0, 0.0, 88.0, 25.7);
		t.mid().tint(deep);
		patch(t, hh * 0.66F, -0.006F, hw * 1.08F + 0.003F, 0.86F, 0.0, 360.0, 2.0, 9.0, 25.7);

		for (int s = -1; s <= 1; s += 2) {
			t.all().tint(gold).tile(PeopleTiles.METAL);
			Machine.drum(t, Math.min(s * 0.098, s * 0.122), Math.max(s * 0.098, s * 0.122), hh * 0.46, -0.012, 0.036, 0.034, 10, true, true);
			t.near().tint(deep);
			Machine.drum(t, Math.min(s * 0.12, s * 0.128), Math.max(s * 0.12, s * 0.128), hh * 0.46, -0.012, 0.018, 0.016, 8, true, true);
			t.all().tint(gold);
			Machine.barrel(t, s * 0.043, hh * 0.56, hd * 0.7, hd * 1.0, 0.037, 0.035, 12, false, false);
			t.tint(0x2A2016).plain();
			Machine.barrel(t, s * 0.043, hh * 0.56, hd * 0.8, hd * 0.985, 0.032, 0.031, 12, true, false);
			t.glow(InteriorScene.ANIM_SHIMMER).tintAlpha(0xFFFFE9A0).tile(Folk2Tiles.EYE_GLOW).on(Rig.EYES).sheet(s * 0.043 - 0.031, hh * 0.56 - 0.031, s * 0.043 + 0.031, hh * 0.56 + 0.031, hd * 0.995, true, false).solid().on(Rig.HEAD);
		}

		t.mid().tint(0x1E1812).plain().box(-0.024F, hh * 0.17F, hd * 0.8F, 0.024F, hh * 0.225F, hd * 0.875F).tint(deep).tile(PeopleTiles.METAL).box(-0.032F, hh * 0.225F, hd * 0.8F, 0.032F, hh * 0.25F, hd * 0.885F).box(-0.03F, hh * 0.135F, hd * 0.78F, 0.03F, hh * 0.17F, hd * 0.87F);
		t.near().glow(InteriorScene.ANIM_FLICKER).when(FigureModel.SPEAKS).tintAlpha(0xE0FFD890).plain().sheet(-0.019F, hh * 0.178F, 0.019F, hh * 0.215F, hd * 0.877F, true, false).solid().when(FigureModel.ALWAYS);

		for (int side = -1; side <= 1; side += 2) {
			int pad = side < 0 ? Rig.PAD_R : Rig.PAD_L;
			t.all().on(pad).tint(gold).tile(PeopleTiles.METAL);
			Machine.drum(t, -0.05, 0.05, -0.005, 0.0, 0.06, 0.06, 10, true, true);
			t.on(pad + 1).tint(0x6A6458).tile(PeopleTiles.METAL).bar(0.0F, -b.upper, 0.0F, 0.0F, 0.0F, 0.0F, 0.02F).tint(gold);
			limb(t, -b.upper + 0.035F, -0.035F, 0.041F, 0.046F, 8);
			t.tint(deep);
			Droids.drum(t, pad + 2, 0.0, 0.0, 0.036, 0.04, 8);
			t.mid().on(pad + 3).tint(0x6A6458).bar(0.014F, -b.fore + 0.02F, 0.018F, 0.014F, 0.0F, 0.018F, 0.006F).bar(-0.014F, -b.fore + 0.02F, 0.018F, -0.014F, 0.0F, 0.018F, 0.006F);
			t.all().tint(gold);
			limb(t, -b.fore + 0.045F, -0.03F, 0.036F, 0.046F, 8);
			Droids.gripper(t, b, side, gold);
			int k = side < 0 ? 0 : Rig.LEG;
			float ankle = Build.ANKLE * b.footL / 0.24F;
			float half = (b.leg - ankle) * 0.5F;
			int shin = side < 0 ? 0xC4CAD0 : gold;
			t.all().on(Rig.THIGH_R + k).tint(0x6A6458).tile(PeopleTiles.METAL).bar(0.0F, -half, 0.0F, 0.0F, 0.03F, 0.0F, 0.022F).tint(gold);
			limb(t, -half + 0.035F, -0.01F, 0.048F, 0.064F, 8);
			t.tint(deep);
			Droids.drum(t, Rig.KNEE_R + k, 0.0, 0.0, 0.048, 0.052, 10);
			t.on(Rig.SHIN_R + k).tint(shin);
			limb(t, -half + 0.01F, -0.03F, 0.042F, 0.056F, 8);
			t.mid().tint(shin).box(-0.022F, -half * 0.72F, 0.04F, 0.022F, -half * 0.2F, 0.06F);
			t.all().on(Rig.FOOT_R + k).tint(side < 0 ? 0xD9A636 : gold).block(-b.footW, -ankle + 0.008F, -0.085F, b.footW, 0.012F, b.footL - 0.085F, 0.018F, 0.05F, 0.0F, 0.0F, Tailor.ALL).tint(0x4A3A1C).box(-b.footW - 0.002F, -ankle, -0.087F, b.footW + 0.002F, -ankle + 0.01F, b.footL - 0.083F);
		}

		return t.all().white().done();
	}

	/** Two heads taller than everybody, black, long in the arms, and not sorry about any of it. */
	private static FigureModel enforcer() {
		Build b = new Build();
		b.leg = 1.14F;
		b.torso = 0.66F;
		b.neck = 0.08F;
		b.headH = 0.25F;
		b.headW = 0.105F;
		b.headD = 0.12F;
		b.chestW = 0.21F;
		b.waistW = 0.085F;
		b.hipW = 0.14F;
		b.chestD = 0.12F;
		b.bellyD = 0.07F;
		b.hipD = 0.095F;
		b.armW = 0.045F;
		b.foreW = 0.055F;
		b.handW = 0.05F;
		b.thighW = 0.055F;
		b.shinW = 0.06F;
		b.upper = 0.42F;
		b.fore = 0.45F;
		b.footL = 0.3F;
		b.footW = 0.07F;
		b.feet = 0.11F;
		b.stoop = 7.0F;
		b.poke = 0.06F;
		b.life = 0.55F;
		b.tempo = 0.78F;
		b.swagger = 0.4F;
		b.rest = 0;
		b.pistol = true;
		int black = 0x5C626C;
		int dim = 0x3C4048;
		float h = b.torso;
		float w = b.chestW;
		float d = b.chestD;
		Tailor t = new Tailor(b);
		// A chest like a shield, hollow cheeks of steel below it, a thin waist of pistons.
		t.all().solid().on(Rig.CHEST).tint(black).tile(DroidsTiles.SHELL).block(-w, h * 0.62F, -d, w, h * 0.92F, d, 0.0F, 0.0F, 0.02F, 0.01F, Tailor.ALL).block(-w, h * 0.92F, -d, w, h + 0.02F, d, 0.08F, 0.05F, 0.0F, 0.0F, Tailor.ALL);
		t.tint(dim).block(-w * 0.9F, h * 0.44F, -d * 0.9F, w * 0.9F, h * 0.62F, d * 0.9F, 0.0F, 0.0F, 0.085F, 0.04F, Tailor.ALL);
		t.mid().tint(0x777E8A).tile(PeopleTiles.PLATE).box(-0.05F, h * 0.66F, d - 0.004F, 0.05F, h * 0.88F, d + 0.014F).tint(0x2A2D33).tile(PeopleTiles.GRILLE).box(-w * 0.82F, h * 0.68F, d - 0.002F, -w * 0.38F, h * 0.84F, d + 0.007F).box(w * 0.38F, h * 0.68F, d - 0.002F, w * 0.82F, h * 0.84F, d + 0.007F);
		lamp(t, InteriorScene.ANIM_BLINK, 0xFFE8F4FF, 0.012, h * 0.82F, 0.034, h * 0.845F, d + 0.0155);
		t.tint(0x4A4F58).tile(DroidsTiles.HATCH).box(-0.1F, h * 0.58F, -d - 0.05F, 0.1F, h * 0.9F, -d + 0.01F);
		t.all().on(Rig.BELLY).tint(0x2A2C30).tile(PeopleTiles.HOSE).tube(Tailor.SIDES, new Tailor.Ring(Rig.CHEST, Rig.CHEST, -b.waistW, h * 0.47F, -b.bellyD, b.waistW, b.bellyD, 0.8F), new Tailor.Ring(Rig.BELLY, Rig.BELLY, -b.waistW * 0.7F, h * 0.28F, -b.bellyD * 0.7F, b.waistW * 0.7F, b.bellyD * 0.7F, 0.9F),
				new Tailor.Ring(Rig.PELVIS, Rig.PELVIS, -b.waistW, h * 0.1F, -b.bellyD, b.waistW, b.bellyD, 0.8F));

		for (int s = -1; s <= 1; s += 2) {
			t.mid().on(Rig.BELLY).tint(0x9AA0A8).tile(PeopleTiles.METAL).bar(s * 0.07F, h * 0.46F, 0.02F, s * 0.05F, h * 0.12F, 0.02F, 0.009F);
		}

		t.all().on(Rig.PELVIS).tint(black).tile(DroidsTiles.SHELL).block(-b.hipW, -0.06F, -b.hipD, b.hipW, h * 0.13F, b.hipD, 0.03F, 0.02F, 0.05F, 0.02F, Tailor.ALL);
		// The head: small, flat, longer behind, two white points of light.
		float hh = b.headH;
		float hw = b.headW;
		float hd = b.headD;
		t.on(Rig.HEAD).tint(0x33363C).tile(PeopleTiles.HOSE).round(0.0F, -0.12F, -0.03F, 0.036F, 0.03F, 0.034F, 8, false, false);
		t.tint(black).tile(DroidsTiles.SHELL).block(-hw, hh * 0.42F, -hd * 1.25F, hw, hh * 0.86F, hd * 0.9F, 0.016F, 0.04F, 0.0F, 0.0F, Tailor.ALL);
		t.tint(0x6C727C).block(-hw * 0.8F, hh * 0.86F - 0.004F, -hd * 1.0F, hw * 0.8F, hh, hd * 0.55F, 0.035F, 0.06F, 0.0F, 0.0F, Tailor.ALL);
		t.tint(dim).block(-hw * 0.9F, 0.0F, -hd * 0.8F, hw * 0.9F, hh * 0.42F, hd * 0.82F, 0.0F, 0.0F, 0.026F, 0.035F, Tailor.ALL);
		t.mid().tint(0x121417).plain().box(-hw * 0.86F, hh * 0.5F, hd * 0.8F, hw * 0.86F, hh * 0.68F, hd * 0.905F);
		t.tint(0x2A2D33).tile(PeopleTiles.GRILLE).sheet(-0.045F, hh * 0.1F, 0.045F, hh * 0.32F, hd * 0.795F, true, false);

		for (int s = -1; s <= 1; s += 2) {
			t.all().glow(InteriorScene.ANIM_SHIMMER).on(Rig.EYES).tintAlpha(0xFFF2FAFF).tile(Folk2Tiles.EYE_GLOW).sheet(s * 0.045 - 0.019, hh * 0.59 - 0.019, s * 0.045 + 0.019, hh * 0.59 + 0.019, hd * 0.925, true, false).solid().on(Rig.HEAD);
			t.tint(0x4A4F58).tile(PeopleTiles.METAL);
			Machine.drum(t, Math.min(s * 0.1, s * 0.122), Math.max(s * 0.1, s * 0.122), hh * 0.55, -0.03, 0.034, 0.032, 8, true, true);
		}

		t.near().glow(InteriorScene.ANIM_FLICKER).when(FigureModel.SPEAKS).tintAlpha(0xC0D8ECFF).plain().sheet(-0.035F, hh * 0.18F, 0.035F, hh * 0.22F, hd * 0.8F, true, false).solid().when(FigureModel.ALWAYS);

		for (int side = -1; side <= 1; side += 2) {
			int pad = side < 0 ? Rig.PAD_R : Rig.PAD_L;
			t.all().on(pad).tint(black).tile(DroidsTiles.SHELL).block(-0.07F, -0.075F, -0.08F, 0.075F, 0.07F, 0.08F, 0.03F, 0.03F, 0.01F, 0.01F, Tailor.ALL);
			// (A pale disc on each shoulder, where its first owners had their mark.)
			t.mid().tint(0xC8CED6).tile(PeopleTiles.METAL);
			Machine.drum(t, Math.min(side * 0.066, side * 0.074), Math.max(side * 0.066, side * 0.074), -0.012, 0.0, 0.034, 0.033, 12, true, true);
			t.tint(0x34383F);
			Machine.drum(t, Math.min(side * 0.072, side * 0.077), Math.max(side * 0.072, side * 0.077), -0.012, 0.0, 0.02, 0.019, 6, true, true);
			t.all().on(pad + 1).tint(0x8A9098).tile(PeopleTiles.METAL).bar(0.0F, -b.upper, 0.0F, 0.0F, 0.0F, 0.0F, 0.02F).tint(black).tile(DroidsTiles.SHELL).block(-0.04F, -b.upper * 0.84F, -0.045F, 0.04F, -0.07F, 0.045F, 0.004F, 0.004F, 0.014F, 0.014F, Tailor.ALL);
			t.tint(dim).tile(PeopleTiles.METAL);
			Droids.drum(t, pad + 2, 0.0, 0.0, 0.042, 0.044, 8);
			t.on(pad + 3).tint(0x8A9098).bar(0.0F, -b.fore, 0.0F, 0.0F, 0.0F, 0.0F, 0.018F).tint(black).tile(DroidsTiles.SHELL).block(-0.05F, -b.fore + 0.08F, -0.055F, 0.05F, -0.045F, 0.055F, 0.012F, 0.016F, 0.006F, 0.006F, Tailor.ALL);
			t.mid().tint(0x2A2D33).tile(PeopleTiles.GRILLE).box(Math.min(side * 0.046F, side * 0.056F), -b.fore * 0.66F, -0.03F, Math.max(side * 0.046F, side * 0.056F), -b.fore * 0.3F, 0.03F);
			Droids.gripper(t, b, side, 0x6C727C);
			int k = side < 0 ? 0 : Rig.LEG;
			float ankle = Build.ANKLE * b.footL / 0.24F;
			float half = (b.leg - ankle) * 0.5F;
			t.all().on(Rig.THIGH_R + k).tint(0x8A9098).tile(PeopleTiles.METAL).bar(0.0F, -half, 0.0F, 0.0F, 0.03F, 0.0F, 0.022F).tint(black).tile(DroidsTiles.SHELL).block(-0.052F, -half * 0.8F, -0.06F, 0.052F, -0.02F, 0.06F, 0.0F, 0.0F, 0.016F, 0.02F, Tailor.ALL);
			t.tint(dim).tile(PeopleTiles.METAL);
			Droids.drum(t, Rig.KNEE_R + k, 0.0, 0.0, 0.054, 0.056, 10);
			t.on(Rig.SHIN_R + k).tint(0x8A9098).bar(0.0F, -half, -0.02F, 0.0F, 0.0F, -0.02F, 0.014F).tint(black).tile(DroidsTiles.SHELL).block(-0.048F, -half + 0.05F, -0.045F, 0.048F, -0.05F, 0.06F, 0.006F, 0.012F, 0.014F, 0.018F, Tailor.ALL);
			t.on(Rig.FOOT_R + k).tint(dim).tile(PeopleTiles.PLATE).block(-b.footW, -ankle + 0.012F, -0.11F, b.footW, 0.02F, b.footL - 0.11F, 0.025F, 0.07F, 0.0F, 0.0F, Tailor.ALL).tint(0x1E2024).tile(Folk2Tiles.TREAD).box(-b.footW - 0.002F, -ankle, -0.112F, b.footW + 0.002F, -ankle + 0.014F, b.footL - 0.108F);
		}

		return t.all().white().done();
	}

	/** Cheap, thin, the colour of sand: a long face that looks at the ground, a pack with an antenna. */
	private static FigureModel battle() {
		Build b = new Build();
		b.leg = 0.98F;
		b.torso = 0.5F;
		b.neck = 0.15F;
		b.headH = 0.3F;
		b.headW = 0.055F;
		b.headD = 0.1F;
		b.chestW = 0.115F;
		b.waistW = 0.05F;
		b.hipW = 0.105F;
		b.chestD = 0.075F;
		b.bellyD = 0.045F;
		b.hipD = 0.07F;
		b.armW = 0.028F;
		b.foreW = 0.032F;
		b.handW = 0.036F;
		b.thighW = 0.04F;
		b.shinW = 0.038F;
		b.upper = 0.33F;
		b.fore = 0.34F;
		b.footL = 0.25F;
		b.footW = 0.052F;
		b.feet = 0.08F;
		b.stoop = 6.0F;
		b.poke = 0.02F;
		b.life = 0.9F;
		b.tempo = 0.95F;
		b.rest = 0;
		int sand = 0xD8B98A;
		int shade = 0xA98A60;
		int dark = 0x4A4238;
		float h = b.torso;
		float w = b.chestW;
		float d = b.chestD;
		Tailor t = new Tailor(b);
		// The chest: a wedge with two long plates, the pack behind it.
		t.all().solid().on(Rig.CHEST).tint(sand).tile(Folk2Tiles.DOCK_PLAIN).block(-w, h * 0.5F, -d, w, h, d, 0.012F, 0.022F, 0.045F, 0.03F, Tailor.ALL);
		t.mid().tint(0xE6CA9C);
		Machine.panel(t, -w * 0.84, h * 0.66, -0.008, h * 0.95, d - 0.008, 0.016, 0.008);
		Machine.panel(t, 0.008, h * 0.66, w * 0.84, h * 0.95, d - 0.008, 0.016, 0.008);
		t.near().tint(0xB05030).plain().sheet(-w * 0.72F, h * 0.86F, -w * 0.4F, h * 0.9F, d + 0.009F, true, false);
		t.all().tint(shade).tile(DroidsTiles.HATCH).block(-0.085F, h * 0.56F, -d - 0.085F, 0.085F, h * 1.02F, -d + 0.01F, 0.012F, 0.012F, 0.016F, 0.02F, Tailor.ALL);
		t.mid().tint(dark).tile(PeopleTiles.METAL).bar(0.055F, h * 1.0F, -d - 0.05F, 0.055F, h * 1.0F + 0.28F, -d - 0.06F, 0.005F, 0.003F).round(-0.045F, h * 1.0F, -d - 0.045F, 0.016F, h * 1.0F + 0.05F, 0.012F, 8, true, false);
		t.all().tint(dark).tile(PeopleTiles.HOSE).tube(Tailor.SIDES, new Tailor.Ring(Rig.CHEST, Rig.CHEST, -b.waistW, h * 0.52F, -b.bellyD, b.waistW, b.bellyD, 0.8F), new Tailor.Ring(Rig.BELLY, Rig.BELLY, -b.waistW * 0.7F, h * 0.3F, -b.bellyD * 0.75F, b.waistW * 0.7F, b.bellyD * 0.75F, 1.0F),
				new Tailor.Ring(Rig.PELVIS, Rig.PELVIS, -b.waistW, h * 0.1F, -b.bellyD, b.waistW, b.bellyD, 0.8F));
		t.on(Rig.PELVIS).tint(sand).tile(Folk2Tiles.DOCK_PLAIN).block(-b.hipW, -0.045F, -b.hipD, b.hipW, h * 0.14F, b.hipD, 0.03F, 0.02F, 0.03F, 0.02F, Tailor.ALL);
		t.mid().tint(shade).tile(PeopleTiles.METAL).box(-b.hipW * 0.8F, h * 0.06F, -b.hipD - 0.004F, b.hipW * 0.8F, h * 0.1F, b.hipD + 0.004F);
		// A long thin neck; a head like a beak that points down.
		float hh = b.headH;
		t.all().on(Rig.HEAD).tint(dark).tile(PeopleTiles.HOSE).round(0.0F, -0.17F, -0.03F, 0.022F, 0.1F, 0.02F, 6, false, false);
		int from = t.quads();
		t.tint(sand).tile(Folk2Tiles.DOCK_PLAIN).block(-0.052F, hh * 0.5F, -0.075F, 0.052F, hh * 0.98F, 0.075F, 0.018F, 0.03F, 0.0F, 0.0F, Tailor.ALL);
		t.block(-0.052F, -0.06F, -0.005F, 0.052F, hh * 0.5F, 0.078F, 0.0F, 0.0F, 0.02F, 0.012F, Tailor.ALL);
		t.mid().tint(shade).block(-0.03F, -0.055F, 0.07F, 0.03F, hh * 0.42F, 0.092F, 0.004F, 0.0F, 0.01F, 0.0F, Tailor.ALL);
		t.near().tint(dark).plain().box(-0.02F, -0.045F, 0.088F, 0.02F, -0.02F, 0.0945F);

		for (int s = -1; s <= 1; s += 2) {
			t.all().tint(dark).tile(PeopleTiles.METAL);
			Machine.barrel(t, s * 0.034, hh * 0.62, 0.05, 0.088, 0.019, 0.017, 8, true, false);
			t.glow(InteriorScene.ANIM_SHIMMER).tintAlpha(0xE0FFC070).tile(Folk2Tiles.EYE_GLOW).sheet(s * 0.034 - 0.009, hh * 0.62 - 0.009, s * 0.034 + 0.009, hh * 0.62 + 0.009, 0.0895, true, false).solid();
			t.mid().tint(shade).tile(PeopleTiles.METAL);
			Machine.drum(t, Math.min(s * 0.05, s * 0.064), Math.max(s * 0.05, s * 0.064), hh * 0.72, -0.03, 0.026, 0.024, 8, true, true);
		}

		t.near().glow(InteriorScene.ANIM_FLICKER).when(FigureModel.SPEAKS).tintAlpha(0xD0FFC070).plain().sheet(-0.014F, -0.038F, 0.014F, -0.028F, 0.0955F, true, false).solid().when(FigureModel.ALWAYS);
		t.turn(from, 0, -24.0F, 0.0, hh * 0.6F, 0.0);

		for (int side = -1; side <= 1; side += 2) {
			int pad = side < 0 ? Rig.PAD_R : Rig.PAD_L;
			t.all().on(pad).tint(sand).tile(Folk2Tiles.DOCK_PLAIN).block(-0.04F, -0.045F, -0.045F, 0.045F, 0.045F, 0.045F, 0.016F, 0.016F, 0.008F, 0.008F, Tailor.ALL);
			t.on(pad + 1).tint(shade).tile(PeopleTiles.METAL).bar(0.0F, -b.upper, 0.0F, 0.0F, 0.0F, 0.0F, 0.016F).tint(sand).tile(Folk2Tiles.DOCK_PLAIN).block(-0.026F, -b.upper * 0.7F, -0.026F, 0.026F, -0.05F, 0.026F, 0.004F, 0.004F, 0.008F, 0.008F, Tailor.ALL);
			t.tint(shade).tile(PeopleTiles.METAL);
			Droids.drum(t, pad + 2, 0.0, 0.0, 0.026, 0.028, 8);
			t.on(pad + 3).bar(0.0F, -b.fore, 0.0F, 0.0F, 0.0F, 0.0F, 0.014F).tint(sand).tile(Folk2Tiles.DOCK_PLAIN).block(-0.03F, -b.fore + 0.06F, -0.03F, 0.03F, -b.fore * 0.34F, 0.03F, 0.01F, 0.01F, 0.004F, 0.004F, Tailor.ALL);
			Droids.gripper(t, b, side, sand);
			int k = side < 0 ? 0 : Rig.LEG;
			float ankle = Build.ANKLE * b.footL / 0.24F;
			float half = (b.leg - ankle) * 0.5F;
			t.all().on(Rig.THIGH_R + k).tint(shade).tile(PeopleTiles.METAL).bar(0.0F, -half, 0.0F, 0.0F, 0.03F, 0.0F, 0.018F).tint(sand).tile(Folk2Tiles.DOCK_PLAIN).block(-0.034F, -half * 0.72F, -0.036F, 0.034F, -0.015F, 0.036F, 0.0F, 0.0F, 0.012F, 0.012F, Tailor.ALL);
			t.tint(shade).tile(PeopleTiles.METAL);
			Droids.drum(t, Rig.KNEE_R + k, 0.0, 0.0, 0.034, 0.036, 8);
			t.on(Rig.SHIN_R + k).bar(0.0F, -half, 0.0F, 0.0F, 0.0F, 0.0F, 0.015F).tint(sand).tile(Folk2Tiles.DOCK_PLAIN).block(-0.033F, -half + 0.035F, -0.034F, 0.033F, -half * 0.25F, 0.034F, 0.01F, 0.01F, 0.0F, 0.0F, Tailor.ALL);
			t.on(Rig.FOOT_R + k).tint(sand).block(-b.footW, -ankle + 0.006F, -0.08F, b.footW, 0.01F, b.footL - 0.08F, 0.02F, 0.07F, 0.0F, 0.0F, Tailor.ALL).tint(dark).tile(Folk2Tiles.TREAD).box(-b.footW - 0.002F, -ankle, -0.082F, b.footW + 0.002F, -ankle + 0.008F, b.footL - 0.078F);
		}

		return t.all().white().done();
	}
}
