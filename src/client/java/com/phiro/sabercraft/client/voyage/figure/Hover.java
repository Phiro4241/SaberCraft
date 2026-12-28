package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.Folk2Tiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorModels;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.voyage.Actor;

/**
 * Phase 34: droids that hover: the scouting probe with its hanging arms, and the black ball that asks
 * the questions. Their bones: the case, the ring with the eyes, the gun, and arms of three lengths
 * that trail behind and swing.
 */
final class Hover {
	private static final int ROOT = 0;
	private static final int CASE = 1;
	private static final int RING = 2;
	private static final int LENS = 3;
	private static final int GUN = 4;
	private static final int ARM = 5;
	private static final int BONES = 5 + 15;
	private static final int N = Rig.N;
	private static final int DARK = 0x3A3E44;
	private static final int STEEL = 0x8C9298;

	private static FigureModel probe;
	private static FigureModel ball;

	private final boolean ask;
	private final int seed;
	private final float[] m = new float[Rig.COUNT * N];
	private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
	private boolean begun;
	private float last;
	private float t;
	private float dt;
	private double x;
	private double z;
	/** How fast it goes ahead and aside (its own, smoothed), and how the arms swing after that. */
	private float ahead;
	private float aside;
	private float swingX;
	private float swingZ;
	private float speedX;
	private float speedZ;
	private float turn;
	private float look;
	/** 0 hovering .. 1 fallen; 0..1 the gun (or the needle) out; the arms spread. */
	private float down;
	private float fall;
	private float gun;
	private float spread;
	private float glow;

	private Hover(boolean ask, int seed) {
		this.ask = ask;
		this.seed = seed;
	}

	static void init() {
		ActorModels.add("probe", (b, a, detail) -> draw(b, a, detail, false));
		ActorModels.add("interrogator", (b, a, detail) -> draw(b, a, detail, true));
	}

	private static float ease(float from, float to, float rate) {
		return from + (to - from) * Math.min(1.0F, rate);
	}

	private void update(ActorView a) {
		float now = a.time;

		if (this.begun && now == this.last) {
			return;
		}

		this.dt = this.begun ? Mth.clamp(now - this.last, 0.0F, 0.1F) : 0.0F;
		this.last = now;
		this.t = now + Motion.hash(this.seed, 1) * 40.0F;
		float dt = this.dt;
		float yaw = a.yaw * Mth.DEG_TO_RAD;
		float vx = dt > 0.0F ? (float) ((a.x - this.x) / dt) : 0.0F;
		float vz = dt > 0.0F ? (float) ((a.z - this.z) / dt) : 0.0F;
		this.x = a.x;
		this.z = a.z;
		// (Yaw 0 looks along +z; its left is +x.)
		float f = Mth.clamp(-Mth.sin(yaw) * vx + Mth.cos(yaw) * vz, -8.0F, 8.0F);
		float s = Mth.clamp(Mth.cos(yaw) * vx + Mth.sin(yaw) * vz, -8.0F, 8.0F);

		if (a.speed > 0.01F && Math.abs(f) + Math.abs(s) < 0.05F) {
			// (A strip without a place: only its speed is known.)
			f = a.speed * 20.0F;
		}

		this.ahead = ease(this.ahead, f, dt * 5.0F);
		this.aside = ease(this.aside, s, dt * 5.0F);
		String act = a.act();
		boolean winds = act.startsWith("windup");
		boolean strikes = act.startsWith("strike") || act.equals("fire");
		boolean armed = winds || strikes || act.equals("aim") || act.equals("ready");
		boolean wide = act.equals("cast") || act.equals("taunt") || act.equals("windup.spin") || act.equals("strike.spin") || act.equals("push");
		boolean fallen = a.pose == Actor.Pose.DOWN || act.equals("beaten");

		if (!this.begun) {
			this.down = fallen ? 1.0F : 0.0F;
			this.gun = armed ? 1.0F : 0.0F;
		}

		this.gun = ease(this.gun, armed && !fallen ? 1.0F : 0.0F, dt * 9.0F);
		this.spread = ease(this.spread, wide && !fallen ? 1.0F : 0.0F, dt * 8.0F);
		this.glow = ease(this.glow, winds ? 1.0F : 0.0F, dt * (winds ? 2.4F : 12.0F));

		// It drops, faster and faster, and jumps a little when it strikes the floor.
		if (fallen) {
			this.fall += dt * 5.2F;
			this.down += this.fall * dt;

			if (this.down > 1.0F) {
				this.down = 1.0F;
				this.fall = this.fall > 1.2F ? -this.fall * 0.3F : 0.0F;
			}
		} else {
			this.fall = 0.0F;
			this.down = ease(this.down, 0.0F, dt * 2.2F);
		}

		float look = Mth.clamp(-Mth.wrapDegrees(a.head - a.yaw), -150.0F, 150.0F);

		if (act.isEmpty() || act.equals("idle") || act.equals("lookout") || act.equals("light")) {
			// It looks about in jerks.
			float p = this.t * 0.45F;
			int i = Mth.floor(p);
			float one = Motion.hash(this.seed + 7, i) * 2.0F - 1.0F;
			float two = Motion.hash(this.seed + 7, i + 1) * 2.0F - 1.0F;
			look += (one + (two - one) * Motion.step(0.8F, 0.92F, p - i)) * (act.isEmpty() || act.equals("idle") ? 32.0F : 58.0F);
		}

		this.turn = ease(this.turn, look, dt * 11.0F);
		this.look = ease(this.look, Mth.clamp(a.headPitch, -50.0F, 60.0F) + (act.equals("lookout") || act.equals("light") ? 24.0F + 10.0F * Mth.sin(this.t * 1.1F) : 0.0F), dt * 9.0F);
		// The arms are weights on threads.
		float goalX = Mth.clamp(this.ahead * 7.5F, -48.0F, 48.0F);
		float goalZ = Mth.clamp(this.aside * 7.5F, -48.0F, 48.0F);
		this.speedX += ((goalX - this.swingX) * 34.0F - this.speedX * 5.0F) * dt;
		this.speedZ += ((goalZ - this.swingZ) * 34.0F - this.speedZ * 5.0F) * dt;
		this.swingX += this.speedX * dt;
		this.swingZ += this.speedZ * dt;
		this.solve(a, act, strikes);
		this.begun = true;
	}

	private void solve(ActorView a, String act, boolean strikes) {
		float[] m = this.m;
		float t = this.t;
		float own = Motion.hash(this.seed, 2);
		float up = 1.0F - this.down;
		float bob = 0.055F * Mth.sin(t * 1.7F) + 0.02F * Mth.sin(t * 3.1F + 1.0F);
		float high = this.ask ? 1.42F : 1.62F;
		float low = this.ask ? 0.2F : 0.36F;
		float y = Mth.lerp(this.down, high + bob, low);
		float pitch = Mth.clamp(this.ahead * 4.5F, -16.0F, 20.0F) * up + this.down * (own > 0.5F ? 38.0F : -32.0F);
		float roll = Mth.clamp(this.aside * -5.0F, -20.0F, 20.0F) * up + 2.5F * Mth.sin(t * 1.1F) * up + this.down * (26.0F * (own - 0.5F) + 14.0F);
		float yaw = 0.0F;
		float forth = 0.0F;
		float age = a.actAge / 20.0F;

		if (strikes) {
			// The shot throws it back; the needle goes ahead.
			float k = Motion.bell(0.0F, 0.06F, 0.1F, 0.5F, age);
			forth += (this.ask ? 0.45F : -0.16F) * k;
			pitch += (this.ask ? 12.0F : -13.0F) * k;
		}

		if (act.equals("taunt") || act.equals("windup.spin") || act.equals("strike.spin")) {
			yaw += t * 540.0F % 360.0F;
		}

		int react = a.react();
		float hit = react == 0 ? 0.0F : Math.max(0.0F, 1.0F - a.reactAge / 18.0F);

		if (hit > 0.0F || act.equals("stagger")) {
			float k = Math.max(hit * hit, act.equals("stagger") ? 0.6F : 0.0F);
			roll += Mth.sin(t * 21.0F) * 22.0F * k;
			pitch += Mth.cos(t * 17.0F) * 15.0F * k;
			yaw += Mth.sin(a.reactAge * 0.35F) * 70.0F * k;
			y -= 0.12F * k * up;
			forth -= 0.2F * k * up;
		}

		Rig.one(m, 0, 0.0F, 0.0F, 0.0F);
		Rig.one(m, CASE * N, 0.0F, y, forth);
		Rig.yaw(m, CASE, yaw);
		Rig.pitch(m, CASE, pitch);
		Rig.roll(m, CASE, roll);
		Rig.child(m, CASE, RING, 0.0F, 0.0F, 0.0F);
		Rig.yaw(m, RING, this.turn * up);
		Rig.child(m, RING, LENS, 0.0F, this.ask ? 0.03F : 0.1F, this.ask ? 0.2F : 0.24F);
		Rig.pitch(m, LENS, this.look * up + this.down * 24.0F - pitch * 0.7F * up);
		Rig.child(m, CASE, GUN, 0.0F, this.ask ? -0.12F : -0.28F, (this.ask ? 0.14F : 0.12F) + this.gun * (this.ask ? 0.16F : 0.1F));
		Rig.pitch(m, GUN, Mth.lerp(this.gun, 74.0F, this.look - pitch));

		// The arms: round the lower bowl, hanging straight whatever the case does, a little outwards.
		for (int i = 0; i < 5; i++) {
			int first = ARM + i * 3;
			float angle = this.ask ? (i - 1) * 110.0F + 180.0F : 36.0F + i * 72.0F;
			float r = this.ask ? 0.17F : 0.25F;
			float sin = Mth.sin(angle * Mth.DEG_TO_RAD);
			float cos = Mth.cos(angle * Mth.DEG_TO_RAD);
			Rig.child(m, CASE, first, sin * r, this.ask ? -0.16F : -0.24F, cos * r);
			float wave = 5.0F * Mth.sin(t * 1.3F + i * 1.9F) + 3.0F * Mth.sin(t * 2.7F + i);
			// Out: away from the middle.
			float out = 12.0F + wave + this.spread * 62.0F + this.down * (62.0F + 20.0F * Motion.hash(this.seed + i, 9));
			float sx = this.swingX * up - pitch * up;
			float sz = this.swingZ * up;

			for (int k = 0; k < 3; k++) {
				int bone = first + k;

				if (k > 0) {
					Rig.child(m, bone - 1, bone, 0.0F, -length(this.ask, k - 1), 0.0F);
				}

				float bend = k == 0 ? out : k == 1 ? -out * 0.62F + 16.0F * this.spread : -out * 0.45F + 10.0F + wave - 34.0F * this.gun * (i % 2);
				// (The first joint turns to its side; the others bend in that plane.)
				if (k == 0) {
					Rig.pitch(m, bone, sx * 0.7F);
					Rig.roll(m, bone, sz * 0.7F);
					Rig.yaw(m, bone, angle);
				}

				Rig.pitch(m, bone, -bend + (k > 0 ? 0.35F * (sx * cos + sz * sin) : 0.0F));
			}
		}
	}

	private static float length(boolean ask, int k) {
		return ask ? new float[] {0.13F, 0.12F, 0.1F}[k] : new float[] {0.36F, 0.34F, 0.26F}[k];
	}

	private static void draw(MeshBuilder b, ActorView a, int detail, boolean ask) {
		Hover h;

		if (a.kept instanceof Hover kept) {
			h = kept;
		} else {
			h = new Hover(ask, a.seed() * 31 + a.def.key().hashCode());
			a.kept = h;
		}

		h.update(a);

		if (probe == null) {
			probe = probe();
			ball = ball();
		}

		FigureModel.Pen pen = Figures.PEN;
		pen.take(b, h.m, BONES);
		pen.light = Figures.light(a, 1.1F, h.at);
		pen.time = h.t;
		pen.seed = h.seed;
		pen.echo = false;
		boolean awake = h.down < 0.7F;
		// Its lamps go out when it lies there.
		pen.groups = 1 | (awake ? 1 << FigureModel.EXTRA_1 : 1 << FigureModel.EXTRA_2) | (a.act().startsWith("talk") || a.act().startsWith("windup") ? 1 << FigureModel.SPEAKS : 1 << FigureModel.SILENT);
		(ask ? ball : probe).draw(b, pen, detail);

		if (detail > 0) {
			h.lights(b, a, pen.world);
		}
	}

	private void lights(MeshBuilder b, ActorView a, float[] w) {
		int g = GUN * N;
		String act = a.act();
		float age = a.actAge / 20.0F;
		float reach = this.ask ? 0.3F : 0.34F;
		float x = w[g + 6] * reach + w[g + 9];
		float y = w[g + 7] * reach + w[g + 10];
		float z = w[g + 8] * reach + w[g + 11];
		int colour = this.ask ? 0x8FD0FF : 0xFF5A3C;

		if (this.glow > 0.05F) {
			float k = this.glow * (0.85F + 0.15F * Mth.sin(this.t * 40.0F));
			Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, x, y, z, 0.1F + 0.2F * k, 0.0F, alpha(0.9F * k, colour));
			Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.SPARK, x, y, z, 0.03F + 0.07F * k, this.t * 5.0F, alpha(k, 0xFFFFFF));
		}

		if ((act.equals("fire") || act.startsWith("strike")) && age < 0.16F) {
			Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, x, y, z, 0.42F, 0.0F, alpha(1.0F - age * 6.0F, colour));
			Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.SPARK, x, y, z, 0.2F, age * 20.0F, alpha(1.0F - age * 5.0F, 0xFFF0D8));
		}

		if (this.down > 0.7F) {
			// Smoke and a spark now and then.
			int c = CASE * N;

			for (int i = 0; i < 4; i++) {
				float f = this.t * 0.36F + i * 0.25F;
				f -= Mth.floor(f);
				Sparks.puff(b, MeshBuilder.Layer.GLASS, PeopleTiles.SMOKE, w[c + 9] + 0.08F * Mth.sin(f * 6.0F + i), w[c + 10] + 0.12F + f * 0.8F, w[c + 11] + 0.06F * Mth.cos(f * 5.0F + i), 0.08F + 0.2F * f, i + f,
						alpha(0.42F * (1.0F - f) * Math.min(1.0F, f * 6.0F), 0x4A4C50));
			}
		} else if (act.equals("lookout") || act.equals("light") || act.equals("read")) {
			int l = LENS * N;
			Sparks.cone(b, w, l, 0.12F, 0.05F, 0.62F, 3.4F, this.ask ? 0xFF6048 : 0x9FE0FF, 0.3F);
		}

		if (a.react() == 7 && a.reactAge < 36.0F || this.ask && (act.equals("cast") || act.startsWith("windup")) || this.down > 0.7F && Motion.hash(this.seed, Mth.floor(this.t * 3.0F)) > 0.8F) {
			int beat = Mth.floor(this.t * 18.0F);

			for (int i = 0; i < 6; i++) {
				int o = (ARM + (int) (Motion.hash(beat, i) * 15.0F) % 15) * N;
				Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.SPARK, w[o + 9] + (Motion.hash(beat, i + 20) - 0.5F) * 0.16F, w[o + 10] + (Motion.hash(beat, i + 40) - 0.5F) * 0.16F,
						w[o + 11] + (Motion.hash(beat, i + 60) - 0.5F) * 0.16F, 0.04F + 0.06F * Motion.hash(beat, i + 80), Motion.hash(beat, i + 100) * 6.0F, alpha(0.95F, 0x9FD4FF));
			}
		}
	}

	private static int alpha(float a, int rgb) {
		return (int) (Mth.clamp(a, 0.0F, 1.0F) * 255.0F) << 24 | rgb & 0xFFFFFF;
	}

	// --- What they look like --------------------------------------------------------------------------------------

	/** A needle whose bones all begin in their own middle. */
	private static Tailor loose() {
		Build b = new Build();
		b.leg = 0.0F;
		b.torso = 0.0F;
		b.headH = 0.0F;
		b.headD = 0.0F;
		b.chestD = -0.012F;
		return new Tailor(b);
	}

	/** An eye that looks along z: a barrel, dark glass, light (out when it lies there). */
	private static void eye(Tailor t, int bone, float x, float y, float z, float r, float yaw, float out, int light, int anim) {
		int from = t.quads();
		t.solid().on(bone).tint(DARK).tile(PeopleTiles.METAL).round(x, y - out, z, r * 1.15F, y, r * 1.25F, 8, false, false).turn(from, 0, 90.0F, x, y, z);
		t.tint(0x101215).tile(Folk2Tiles.EYE_GLOW).sheet(x - r * 1.32F, y - r * 1.32F, x + r * 1.32F, y + r * 1.32F, z + out * 0.62F, true, false);
		t.glow(anim).when(FigureModel.EXTRA_1).tintAlpha(0xF8000000 | light).tile(Folk2Tiles.EYE_GLOW).sheet(x - r * 0.9F, y - r * 0.9F, x + r * 0.9F, y + r * 0.9F, z + out * 0.7F, true, false);
		t.solid().when(FigureModel.ALWAYS).turn(from, 1, yaw, 0.0, 0.0, 0.0);
	}

	private static FigureModel probe() {
		Tailor t = loose();
		// The upper shell in three steps, the groove with its lamps, the lower bowl.
		t.on(CASE).tint(0xDDE2E8).cloth(Folk2Tiles.PROBE_SHELL, 0.7F);
		t.round(0.0F, 0.2F, 0.0F, 0.43F, 0.31F, 0.37F, 10, false, true).round(0.0F, 0.31F, 0.0F, 0.33F, 0.41F, 0.22F, 10, true, false);
		t.mid().tint(STEEL).tile(PeopleTiles.METAL).round(0.0F, 0.31F, 0.0F, 0.375F, 0.325F, 0.36F, 10, true, false).round(0.0F, 0.41F, 0.0F, 0.1F, 0.46F, 0.07F, 6, true, false);
		t.all().tint(0x2A2D32).tile(Folk2Tiles.JOINT).round(0.0F, 0.0F, 0.0F, 0.33F, 0.2F, 0.33F, 10, false, false);
		t.tint(0xDDE2E8).cloth(Folk2Tiles.PROBE_SHELL, 0.7F).round(0.0F, -0.1F, 0.0F, 0.36F, 0.0F, 0.42F, 10, true, false).round(0.0F, -0.3F, 0.0F, 0.18F, -0.1F, 0.36F, 10, false, true);
		// A dish and two aerials, all at one side: nobody's face, but one knows it again.
		t.mid().tint(STEEL).tile(PeopleTiles.METAL).bar(-0.16F, 0.36F, -0.1F, -0.2F, 0.72F, -0.16F, 0.012F, 0.007F).bar(-0.08F, 0.38F, -0.14F, -0.1F, 0.95F, -0.24F, 0.01F, 0.005F);
		t.near().glow(InteriorScene.ANIM_BLINK).when(FigureModel.EXTRA_1).tintAlpha(0xFFFF5038).plain().box(-0.112F, 0.94F, -0.252F, -0.088F, 0.966F, -0.228F).solid().when(FigureModel.ALWAYS);
		int from = t.quads();
		t.all().tint(0xB4B8BC).tile(PeopleTiles.PLATE).round(0.2F, 0.4F, -0.1F, 0.03F, 0.45F, 0.12F, 8, false, false).tint(DARK).round(0.2F, 0.401F, -0.1F, 0.02F, 0.449F, 0.11F, 8, false, false).turn(from, 0, 38.0F, 0.2F, 0.4F, -0.1F);

		// Lamps in the groove, all round.
		for (int i = 0; i < 10; i++) {
			from = t.quads();
			t.mid().glow(InteriorScene.ANIM_PULSE).when(FigureModel.EXTRA_1).tintAlpha(0xB08FD8FF).plain().sheet(-0.022F, 0.02F, 0.022F, 0.035F, 0.327F, true, false).turn(from, 1, 18.0F + i * 36.0F, 0.0, 0.0, 0.0).solid().when(FigureModel.ALWAYS);
		}

		// The eyes: a great one with a shade, three lesser ones, each of another size, one behind.
		t.all();
		eye(t, RING, 0.21F, 0.1F, 0.24F, 0.05F, 0.0F, 0.12F, 0xFF6A48, InteriorScene.ANIM_SHIMMER);
		eye(t, RING, 0.0F, 0.13F, 0.27F, 0.042F, 78.0F, 0.1F, 0x9FE0FF, InteriorScene.ANIM_SLOW);
		eye(t, RING, 0.0F, 0.09F, 0.27F, 0.06F, -62.0F, 0.1F, 0xFF6A48, InteriorScene.ANIM_SHIMMER);
		eye(t, RING, 0.0F, 0.1F, 0.28F, 0.046F, 180.0F, 0.08F, 0x9FE0FF, InteriorScene.ANIM_BLINK);
		eye(t, LENS, 0.0F, 0.0F, 0.02F, 0.088F, 0.0F, 0.18F, 0xFF4A30, InteriorScene.ANIM_SHIMMER);
		t.mid().on(LENS).tint(0x5A6068).tile(PeopleTiles.PLATE).block(-0.12F, 0.09F, 0.02F, 0.12F, 0.115F, 0.24F, 0.0F, 0.0F, 0.0F, 0.0F, Tailor.ALL);
		// The gun below.
		t.all().on(GUN).tint(DARK).tile(PeopleTiles.METAL).box(-0.045F, -0.045F, -0.08F, 0.045F, 0.045F, 0.1F);
		t.tint(STEEL).bar(0.0F, 0.0F, 0.08F, 0.0F, 0.0F, 0.32F, 0.022F, 0.018F).mid().tint(DARK).box(-0.03F, -0.03F, 0.28F, 0.03F, 0.03F, 0.34F).box(-0.032F, -0.03F, 0.15F, 0.032F, 0.03F, 0.19F);

		for (int i = 0; i < 5; i++) {
			int first = ARM + i * 3;
			float[] thick = {0.042F, 0.034F, 0.024F};

			for (int k = 0; k < 3; k++) {
				float len = length(false, k);
				float a = thick[k];
				t.all().on(first + k).tint(k == 1 ? 0xB0B6BC : 0x787E86).cloth(k == 1 ? PeopleTiles.METAL : Folk2Tiles.PROBE_SHELL, 0.4F).block(-a, -len, -a, a, 0.0F, a, 0.0F, 0.0F, a * 0.2F, a * 0.2F, Tailor.ALL);
				t.mid().tint(DARK).tile(Folk2Tiles.JOINT).box(-a * 1.35F, -a * 1.2F, -a * 1.35F, a * 1.35F, a * 1.2F, a * 1.35F);
			}

			int tip = first + 2;
			float len = length(false, 2);
			t.on(tip).tint(0xC4C8CC).tile(PeopleTiles.METAL);

			switch (i) {
				case 0, 3 -> {
					// Three claws.
					for (int c = 0; c < 3; c++) {
						double angle = c * Math.PI * 2.0 / 3.0;
						double sx = Math.sin(angle);
						double sz = Math.cos(angle);
						t.bar(sx * 0.02, -len + 0.01, sz * 0.02, sx * 0.075, -len - 0.07, sz * 0.075, 0.013, 0.011).bar(sx * 0.075, -len - 0.07, sz * 0.075, sx * 0.03, -len - 0.15, sz * 0.03, 0.011, 0.004);
					}
				}
				case 1 -> t.bar(0.0F, -len, 0.0F, 0.0F, -len - 0.2F, 0.0F, 0.012F, 0.003F);
				case 2 -> {
					// A saw.
					from = t.quads();
					t.round(0.0F, -len - 0.052F, 0.0F, 0.08F, -len - 0.04F, 0.08F, 8, true, true).turn(from, 2, 90.0F, 0.0F, -len - 0.045F, 0.0F);
				}
				default -> t.tint(0x9A5A3C).box(-0.03F, -len - 0.1F, -0.03F, 0.03F, -len, 0.03F).glow(InteriorScene.ANIM_PULSE).when(FigureModel.EXTRA_1).tintAlpha(0xD08FD8FF).plain().box(-0.018F, -len - 0.112F, -0.018F, 0.018F, -len - 0.1F, 0.018F).solid().when(FigureModel.ALWAYS);
			}
		}

		return t.white().done();
	}

	private static FigureModel ball() {
		Tailor t = loose();
		t.on(CASE).white().tile(Folk2Tiles.HEAVY_SIDE).tint(0x4A4E56);
		t.round(0.0F, 0.17F, 0.0F, 0.24F, 0.27F, 0.12F, 10, true, false);
		t.white().cloth(Folk2Tiles.PROBE_SHELL, 0.5F).tint(0x9298A2).round(0.0F, 0.05F, 0.0F, 0.29F, 0.17F, 0.24F, 10, false, false).round(0.0F, -0.27F, 0.0F, 0.12F, -0.17F, 0.24F, 10, false, true).round(0.0F, -0.17F, 0.0F, 0.24F, -0.05F, 0.29F, 10, false, false);

		// The belt of red lamps.
		for (int i = 0; i < 2; i++) {
			t.white().part(Folk2Tiles.INTER_SHELL, 0.0F, 0.4F, 1.0F, 0.6F).round(0.0F, -0.05F, 0.0F, 0.292F, 0.05F, 0.292F, 10, false, false);
		}

		for (int i = 0; i < 10; i++) {
			int from = t.quads();
			t.mid().glow(InteriorScene.ANIM_PULSE).when(FigureModel.EXTRA_1).tintAlpha(0xD0FF3828).tile(PeopleTiles.GLOW_SOFT).sheet(-0.045F, -0.045F, 0.045F, 0.045F, 0.284F, true, false).turn(from, 1, i * 36.0F, 0.0, 0.0, 0.0).solid().when(FigureModel.ALWAYS);
		}

		t.all();
		eye(t, LENS, 0.0F, 0.06F, 0.02F, 0.06F, 0.0F, 0.12F, 0xFF3A28, InteriorScene.ANIM_SHIMMER);
		eye(t, RING, 0.1F, 0.13F, 0.19F, 0.026F, 0.0F, 0.05F, 0xFF8A68, InteriorScene.ANIM_BLINK);
		// Its voice: a grille that glows while it asks.
		t.near().on(RING).tint(0x2A2D32).tile(PeopleTiles.GRILLE).box(-0.075F, -0.15F, 0.24F, 0.075F, -0.08F, 0.275F);
		t.glow(InteriorScene.ANIM_FLICKER).when(FigureModel.SPEAKS).tintAlpha(0xC0FF5038).plain().sheet(-0.06F, -0.125F, 0.06F, -0.105F, 0.279F, true, false).solid().when(FigureModel.ALWAYS);
		// On top: a short mast with a turning thing.
		t.mid().on(RING).tint(STEEL).tile(PeopleTiles.METAL).round(0.0F, 0.27F, 0.0F, 0.05F, 0.31F, 0.05F, 6, true, false).bar(0.0F, 0.3F, 0.0F, 0.0F, 0.42F, 0.0F, 0.01F).box(-0.07F, 0.4F, -0.015F, 0.07F, 0.425F, 0.015F);
		// The needle in its glass.
		t.all().on(GUN).tint(DARK).tile(PeopleTiles.METAL).box(-0.035F, -0.035F, -0.06F, 0.035F, 0.035F, 0.04F);
		t.mid().glow(InteriorScene.ANIM_SHIMMER).when(FigureModel.EXTRA_1).tintAlpha(0xA078E0A0).plain().box(-0.022F, -0.022F, 0.04F, 0.022F, 0.022F, 0.15F).solid().when(FigureModel.ALWAYS);
		t.all().tint(STEEL).tile(PeopleTiles.METAL).bar(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.32F, 0.007F, 0.002F).box(-0.03F, -0.03F, 0.145F, 0.03F, 0.03F, 0.165F).box(-0.045F, -0.045F, -0.075F, 0.045F, 0.045F, -0.06F);

		for (int i = 0; i < 3; i++) {
			int first = ARM + i * 3;
			float[] thick = {0.022F, 0.018F, 0.014F};

			for (int k = 0; k < 3; k++) {
				float len = length(true, k);
				float a = thick[k];
				t.all().on(first + k).tint(k == 1 ? 0x9AA0A8 : 0x6A7078).tile(PeopleTiles.METAL).box(-a, -len, -a, a, 0.0F, a).mid().tint(DARK).box(-a * 1.4F, -a * 1.3F, -a * 1.4F, a * 1.4F, a * 1.3F, a * 1.4F);
			}

			t.on(first + 2).tint(0xC4C8CC);

			if (i == 1) {
				// A round blade.
				int from = t.quads();
				t.round(0.0F, -0.13F, 0.0F, 0.05F, -0.12F, 0.05F, 8, true, true).turn(from, 2, 90.0F, 0.0F, -0.125F, 0.0F);
			} else {
				t.bar(-0.012F, -0.1F, 0.0F, -0.035F, -0.18F, 0.0F, 0.007F, 0.004F).bar(0.012F, -0.1F, 0.0F, 0.035F, -0.18F, 0.0F, 0.007F, 0.004F);
			}
		}

		return t.white().done();
	}
}
