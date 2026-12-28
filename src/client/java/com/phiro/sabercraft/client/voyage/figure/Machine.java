package com.phiro.sabercraft.client.voyage.figure;

import java.util.function.IntFunction;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.Folk2Tiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorModels;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.voyage.Actor;

/**
 * Phase 34: a droid that is not built like a person: it rolls, crawls or hovers on bones of its own.
 * Here is what all of them have in common: how fast they go, turn and brake, how far their wheels
 * have rolled, how the ground lies under them, where they look (their necks are servos: they start
 * late, go fast and stop hard) and what they feel like doing when nobody wants anything of them.
 *
 * <p>Each kind has a {@link Frame}, its bones where they are at rest, a {@link FigureModel} sewn
 * once in that same space (x to its left, y up from the ground, z ahead) and a {@link #solve} that
 * turns the bones.
 */
abstract class Machine {
	static final int N = Rig.N;

	/** The bones of a kind: whose child each is, and where it begins while the machine stands at rest. */
	static final class Frame {
		private final int[] parent = new int[Rig.COUNT];
		private final float[] at = new float[Rig.COUNT * 3];
		private int count = 1;

		int bone(int parent, double x, double y, double z) {
			int o = this.count++;
			this.parent[o] = parent;
			this.at[o * 3] = (float) x;
			this.at[o * 3 + 1] = (float) y;
			this.at[o * 3 + 2] = (float) z;
			return o;
		}

		/** A needle that writes every piece where it is on the whole machine at rest. */
		Tailor tailor() {
			Build b = new Build();
			b.leg = 0.0F;
			b.torso = 0.0F;
			b.headH = 0.0F;
			b.headD = 0.0F;
			b.chestD = -0.012F;
			Tailor t = new Tailor(b);

			for (int i = 0; i < this.count; i++) {
				t.rest(i, this.at[i * 3], this.at[i * 3 + 1], this.at[i * 3 + 2]);
			}

			return t;
		}

		int count() {
			return this.count;
		}
	}

	protected final Frame frame;
	protected final float[] m = new float[Rig.COUNT * N];
	protected final int seed;
	protected final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
	private boolean begun;
	private float last;
	/** The time it goes by (its own beginning), and how long this frame is (seconds). */
	protected float t;
	protected float dt;
	private double x;
	private double z;
	private float yaw;
	/** How far it went in this frame, ahead and to its left; and where that has brought it (blocks from where it was first seen). */
	protected float wentAhead;
	protected float wentAside;
	protected float wx;
	protected float wz;
	/** How fast it goes ahead and to its left (blocks a second), and how hard it speeds up or brakes. */
	protected float ahead;
	protected float aside;
	protected float push;
	/** How fast it turns to its left (degrees a second). */
	protected float turning;
	/** How far it has rolled ahead and to its left (blocks), and turned to its left (degrees), all told. */
	protected float rolled;
	protected float drifted;
	protected float turned;
	/** Where its head looks now: to its left and down (degrees), and how fast that servo runs. */
	protected float look;
	protected float down;
	private float lookSpeed;
	private float downSpeed;
	/** How the ground lies: how much higher than its own place, and how it leans ahead and to its right (degrees). */
	protected float ground;
	protected float slope;
	protected float bank;
	/** What it does, for how long (seconds), and what it did before. */
	protected String act = "";
	protected float age;
	/** 0..1: somebody is talking with it; it is talking itself; it has been bumped; it lies there broken; it sleeps. */
	protected float heed;
	protected float voice;
	protected float bump;
	protected float broken;
	protected float asleep;

	protected Machine(Frame frame, int seed) {
		this.frame = frame;
		this.seed = seed;
	}

	/** A look that is drawn by a machine. */
	static void add(String name, IntFunction<Machine> maker) {
		ActorModels.add(name, (b, a, detail) -> {
			Machine k;

			if (a.kept instanceof Machine kept) {
				k = kept;
			} else {
				k = maker.apply(a.variant.isEmpty() ? a.def.key().hashCode() : Troops.number(a.variant));
				a.kept = k;
			}

			k.draw(b, a, detail);
		});
	}

	// --- What each kind does its own way ---------------------------------------------------------------------------

	/** What it is made of. */
	protected abstract FigureModel model(int number);

	/** Puts every bone in its place for this frame. */
	protected abstract void solve(ActorView a);

	/** Lamps, sparks and smoke (the bones as they stand in the pen's space). */
	protected void lights(MeshBuilder b, ActorView a, float[] w) {
	}

	/** Which of its {@link FigureModel} groups are shown besides those of a voice. */
	protected int groups(ActorView a) {
		return this.awake();
	}

	/** How far ahead and behind, and how far to the sides, it stands on the ground (0: it hovers). */
	protected float tread() {
		return 0.2F;
	}

	/** Whether it stands on something the ground knows nothing of (somebody's back): then no wheel looks for a floor. */
	protected boolean carried(ActorView a) {
		return false;
	}

	/** How high the light is taken. */
	protected float tall() {
		return 0.6F;
	}

	/** How far its head turns when it looks round for itself (degrees). */
	protected float curious() {
		return 40.0F;
	}

	// --- Every frame ------------------------------------------------------------------------------------------------

	static float ease(float from, float to, float rate) {
		return from + (to - from) * Mth.clamp(rate, 0.0F, 1.0F);
	}

	/** 0 before {@code from}, 1 from {@code to} on, soft at both ends. */
	static float step(float from, float to, float at) {
		return Motion.step(from, to, at);
	}

	/** Goes on for {@code period} seconds each time; which time this is, and how far into it (seconds). */
	protected int turnOf(float period) {
		return Mth.floor(this.t / period);
	}

	protected float sinceTurn(float period) {
		return this.t - Mth.floor(this.t / period) * period;
	}

	protected float hash(int n, int salt) {
		return Motion.hash(this.seed * 31 + n, salt);
	}

	protected boolean is(String... acts) {
		for (String one : acts) {
			if (this.act.equals(one)) {
				return true;
			}
		}

		return false;
	}

	/** It has nothing to do just now. */
	protected boolean idle() {
		return this.act.isEmpty() || this.act.equals("idle");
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
		float dx = this.begun ? (float) (a.x - this.x) : 0.0F;
		float dz = this.begun ? (float) (a.z - this.z) : 0.0F;
		float left = this.begun ? -Mth.wrapDegrees(a.yaw - this.yaw) : 0.0F;
		this.x = a.x;
		this.z = a.z;
		this.yaw = a.yaw;
		// (Yaw 0 looks along +z; its left is +x.)
		float f = -Mth.sin(yaw) * dx + Mth.cos(yaw) * dz;
		float s = Mth.cos(yaw) * dx + Mth.sin(yaw) * dz;

		if (Math.abs(f) + Math.abs(s) > 1.5F) {
			// (Put somewhere else.)
			f = 0.0F;
			s = 0.0F;
		} else if (a.speed > 0.01F && Math.abs(f) + Math.abs(s) < 1.0E-5F) {
			// (A strip without a place: only its speed is known.)
			f = a.speed * 20.0F * dt;
		}

		this.wentAhead = f;
		this.wentAside = s;
		this.wx += -Mth.sin(yaw) * f + Mth.cos(yaw) * s;
		this.wz += Mth.cos(yaw) * f + Mth.sin(yaw) * s;
		this.rolled += f;
		this.drifted += s;
		this.turned += left;

		if (dt > 0.0F) {
			float before = this.ahead;
			this.ahead = ease(this.ahead, Mth.clamp(f / dt, -8.0F, 8.0F), dt * 7.0F);
			this.aside = ease(this.aside, Mth.clamp(s / dt, -8.0F, 8.0F), dt * 7.0F);
			this.turning = ease(this.turning, Mth.clamp(left / dt, -500.0F, 500.0F), dt * 9.0F);
			this.push = ease(this.push, Mth.clamp((this.ahead - before) / dt, -14.0F, 14.0F), dt * 9.0F);
		}

		this.act = a.act();
		this.age = a.actAge / 20.0F;
		boolean fallen = a.pose == Actor.Pose.DOWN || this.act.equals("beaten");
		boolean talks = this.act.equals("talk") || this.act.equals("sing") || this.act.equals("hum") || this.act.equals("whistle");
		int react = a.react();
		float hit = react == 0 ? 0.0F : Math.max(0.0F, 1.0F - a.reactAge / 16.0F);
		float all = this.begun ? dt : 1.0F;
		this.heed = ease(this.heed, a.flag(VoyageActorsPayload.ADDRESSED) || this.act.equals("listen") ? 1.0F : 0.0F, this.begun ? dt * 5.0F : 1.0F);
		this.voice = ease(this.voice, talks ? 1.0F : 0.0F, this.begun ? dt * 9.0F : 1.0F);
		this.bump = Math.max(hit, this.act.equals("stagger") ? 0.7F : 0.0F);
		this.broken = ease(this.broken, fallen ? 1.0F : 0.0F, all * 4.0F);
		this.asleep = ease(this.asleep, this.act.equals("sleep") || a.pose == Actor.Pose.LIE ? 1.0F : 0.0F, all * 1.6F);
		this.look(a);
		this.floor(a);
		this.solve(a);
		this.begun = true;
	}

	/** Where the head goes: whoever it looks at, else here and there. */
	private void look(ActorView a) {
		float left = Mth.clamp(-Mth.wrapDegrees(a.head - a.yaw), -160.0F, 160.0F);
		float low = Mth.clamp(a.headPitch, -50.0F, 50.0F);
		boolean told = Math.abs(left) > 3.0F || Math.abs(low) > 3.0F;

		if (!told && this.heed < 0.5F && (this.idle() || this.act.equals("lookout"))) {
			// It looks round, stays on something, and now and then looks at the same thing twice.
			float period = this.act.equals("lookout") ? 2.1F : 3.4F;
			int n = this.turnOf(period);
			float wide = this.curious() * (this.act.equals("lookout") ? 1.7F : 1.0F);
			boolean rests = this.hash(n, 21) < (this.act.equals("lookout") ? 0.0F : 0.34F);
			left += rests || this.asleep > 0.3F ? 0.0F : (this.hash(n, 22) * 2.0F - 1.0F) * wide;
			low += rests || this.asleep > 0.3F ? 0.0F : (this.hash(n, 23) - 0.35F) * 18.0F;
		}

		if (this.dt <= 0.0F) {
			this.look = left;
			this.down = low;
			return;
		}

		// A servo: as fast as it can, then it stops (and rings a little).
		this.lookSpeed = ease(this.lookSpeed, Mth.clamp((left - this.look) * 9.0F, -260.0F, 260.0F), this.dt * 16.0F);
		this.downSpeed = ease(this.downSpeed, Mth.clamp((low - this.down) * 9.0F, -160.0F, 160.0F), this.dt * 16.0F);
		this.look += this.lookSpeed * this.dt;
		this.down += this.downSpeed * this.dt;
	}

	/** Its wheels feel the ground: it leans on a step and stands on what is under it. */
	private void floor(ActorView a) {
		float r = this.tread() * a.def.scale();

		if (r <= 0.0F || this.carried(a)) {
			this.ground = 0.0F;
			this.slope = 0.0F;
			this.bank = 0.0F;
			return;
		}

		float yaw = a.yaw * Mth.DEG_TO_RAD;
		float fx = -Mth.sin(yaw) * r;
		float fz = Mth.cos(yaw) * r;
		float front = this.under(a, fx, fz);
		float back = this.under(a, -fx, -fz);
		float left = this.under(a, fz, -fx);
		float right = this.under(a, -fz, fx);
		float rate = this.dt <= 0.0F ? 1.0F : this.dt * 12.0F;
		float high = (Math.max(front, back) + Math.max(left, right)) * 0.5F;
		float low = (front + back) * 0.5F;
		this.ground = ease(this.ground, Mth.clamp(Math.min(high, Math.max(low, (left + right) * 0.5F)), -0.3F, 0.3F), rate);
		this.slope = ease(this.slope, Mth.clamp((float) Math.toDegrees(Math.atan2(back - front, 2.0F * r)), -16.0F, 16.0F), rate);
		this.bank = ease(this.bank, Mth.clamp((float) Math.toDegrees(Math.atan2(left - right, 2.0F * r)), -12.0F, 12.0F), rate);
	}

	/** How much higher the ground is there than where it stands (0 where there is none, or a wall). */
	private float under(ActorView a, float dx, float dz) {
		double y = Figures.floor(a.x + dx, a.y, a.z + dz, 0.35, 0.4, this.at);
		return Double.isNaN(y) ? 0.0F : (float) (y - a.y);
	}

	private void draw(MeshBuilder b, ActorView a, int detail) {
		this.update(a);
		FigureModel.Pen pen = Figures.PEN;
		pen.take(b, this.m, this.frame.count);
		pen.light = Figures.light(a, this.tall(), this.at);
		pen.time = this.t;
		pen.seed = this.seed;
		pen.echo = false;
		pen.groups = 1 | (this.act.equals("talk") ? 1 << FigureModel.SPEAKS : 1 << FigureModel.SILENT) | this.groups(a);
		this.model(number(a)).draw(b, pen, detail);

		if (detail > 0) {
			this.lights(b, a, pen.world);
		}
	}

	// --- Bones ---------------------------------------------------------------------------------------------------------

	/** The first bone: on the ground as the ground lies. */
	protected void root() {
		Rig.one(this.m, 0, 0.0F, this.ground, 0.0F);
		Rig.pitch(this.m, 0, this.slope);
		Rig.roll(this.m, 0, this.bank);
	}

	/** A bone where it is at rest on its parent (which must stand already). */
	protected void place(int bone) {
		this.place(bone, 0.0F, 0.0F, 0.0F);
	}

	/** The same, moved in its parent's space. */
	protected void place(int bone, float x, float y, float z) {
		int p = this.frame.parent[bone];
		float[] r = this.frame.at;
		Rig.child(this.m, p, bone, r[bone * 3] - r[p * 3] + x, r[bone * 3 + 1] - r[p * 3 + 1] + y, r[bone * 3 + 2] - r[p * 3 + 2] + z);
	}

	protected void pitch(int bone, float degrees) {
		Rig.pitch(this.m, bone, degrees);
	}

	protected void yaw(int bone, float degrees) {
		Rig.yaw(this.m, bone, degrees);
	}

	protected void roll(int bone, float degrees) {
		Rig.roll(this.m, bone, degrees);
	}

	/** Turns a wheel of radius {@code r} that stands {@code left} of the middle, as far as it has rolled. */
	protected void wheel(int bone, float r, float left) {
		float way = this.rolled - left * this.turned * Mth.DEG_TO_RAD;
		Rig.pitch(this.m, bone, way / r * Mth.RAD_TO_DEG % 360.0F);
	}

	// --- Pieces ----------------------------------------------------------------------------------------------------------

	/** The paints of what works in the harbour. */
	static final int[] PAINTS = {0xD9A032, 0x5F86A0, 0xB9603A, 0x6E8C5A, 0xD8CDB0, 0x8A6C98, 0x4E9A94};

	static float[] v(double x, double y, double z) {
		return new float[] {(float) x, (float) y, (float) z};
	}

	/** Its number, for its paint and what it carries. */
	static int number(ActorView a) {
		return a.variant.isEmpty() ? a.def.key().hashCode() & 63 : Troops.number(a.variant);
	}

	/** An eye that looks ahead at z: a barrel, dark glass, light (out when it sleeps). */
	static void lens(Tailor t, double x, double y, double z, double r, double out, int light, int anim) {
		t.solid().mid().tint(0x3A3C40).tile(PeopleTiles.METAL);
		barrel(t, x, y, z, z + out, r * 1.18, r * 1.26, 8, false, false);
		t.all().tint(0x121416).tile(Folk2Tiles.EYE_GLOW).sheet(x - r * 1.26, y - r * 1.26, x + r * 1.26, y + r * 1.26, z + out * 0.55, true, false);
		t.glow(anim).when(FigureModel.EXTRA_1).tintAlpha(0xF8000000 | light).sheet(x - r, y - r, x + r, y + r, z + out * 0.62, true, false);
		t.near().tintAlpha(0xE0FFFFFF).plain().sheet(x - r * 0.45, y + r * 0.2, x - r * 0.2, y + r * 0.45, z + out * 0.66, true, false).solid().when(FigureModel.ALWAYS).all();
	}

	/** Shown while its lamps are lit, or while they are out. */
	protected int awake() {
		return this.asleep < 0.6F && this.broken < 0.6F ? 1 << FigureModel.EXTRA_1 : 1 << FigureModel.EXTRA_2;
	}

	/** Eight points round a box with cut corners, from the left end of its front (seen from there) on. */
	private static float[][] points(float hx, float hz, float c, float y) {
		return new float[][] {{-hx + c, y, hz}, {hx - c, y, hz}, {hx, y, hz - c}, {hx, y, -hz + c}, {hx - c, y, -hz}, {-hx + c, y, -hz}, {-hx, y, -hz + c}, {-hx, y, hz - c}};
	}

	/** An upright box with cut corners round the machine's middle, from one height and size to another. */
	static void prism(Tailor t, double hx0, double hz0, double c0, double y0, double hx1, double hz1, double c1, double y1, boolean top, boolean bottom) {
		float[][] l = points((float) hx0, (float) hz0, (float) c0, (float) y0);
		float[][] h = points((float) hx1, (float) hz1, (float) c1, (float) y1);

		for (int i = 0; i < 8; i++) {
			int k = (i + 1) % 8;
			t.free(h[i], l[i], l[k], h[k]);
		}

		if (top) {
			t.free(h[7], h[0], h[1], h[2]).free(h[6], h[7], h[2], h[3]).free(h[5], h[6], h[3], h[4]);
		}

		if (bottom) {
			t.free(l[0], l[7], l[2], l[1]).free(l[7], l[6], l[3], l[2]).free(l[6], l[5], l[4], l[3]);
		}
	}

	/** A plate that stands off a wall which looks ahead at z: its rim is drawn in, so its edges catch the light. */
	static void panel(Tailor t, double x0, double y0, double x1, double y1, double z, double out, double rim) {
		float[] a = {(float) x0, (float) y1, (float) z};
		float[] b = {(float) x0, (float) y0, (float) z};
		float[] c = {(float) x1, (float) y0, (float) z};
		float[] d = {(float) x1, (float) y1, (float) z};
		float o = (float) (z + out);
		float r = (float) rim;
		float[] e = {a[0] + r, a[1] - r, o};
		float[] f = {b[0] + r, b[1] + r, o};
		float[] g = {c[0] - r, c[1] + r, o};
		float[] h = {d[0] - r, d[1] - r, o};
		t.free(e, f, g, h).free(a, b, f, e).free(h, g, c, d).free(a, e, h, d).free(f, b, c, g);
	}

	/** A lying drum from {@code x0} to {@code x1}. */
	static void drum(Tailor t, double x0, double x1, double y, double z, double r0, double r1, int n, boolean near, boolean far) {
		int from = t.quads();
		// (Upright round its own middle first, then laid down: its top looks to the left.)
		t.round(0.0, x0, 0.0, r0, x1, r1, n, near, far).turn(from, 2, -90.0F, 0.0, 0.0, 0.0);
		t.move(from, 0.0, y, z);
	}

	/** A drum that looks ahead, from {@code z0} to {@code z1}. */
	static void barrel(Tailor t, double x, double y, double z0, double z1, double r0, double r1, int n, boolean front, boolean back) {
		int from = t.quads();
		t.round(0.0, z0, 0.0, r0, z1, r1, n, front, back).turn(from, 0, 90.0F, 0.0, 0.0, 0.0);
		t.move(from, x, y, 0.0);
	}

	/** A hose that hangs or bows between two points through a third, in {@code parts} pieces. */
	static void hose(Tailor t, double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz, double half, int parts) {
		double px = ax;
		double py = ay;
		double pz = az;

		for (int i = 1; i <= parts; i++) {
			double k = (double) i / parts;
			double u = 1.0 - k;
			double x = u * u * ax + 2.0 * u * k * bx + k * k * cx;
			double y = u * u * ay + 2.0 * u * k * by + k * k * cy;
			double z = u * u * az + 2.0 * u * k * bz + k * k * cz;
			t.bar(px, py, pz, x, y, z, half);
			px = x;
			py = y;
			pz = z;
		}
	}

	/** A patch of light on the ground before it. */
	protected void pool(MeshBuilder b, float[] w, float x, float z, float half, int argb) {
		for (int i = 0; i < 4; i++) {
			// Back left, front left, front right, back right.
			float px = x + (i < 2 ? -half : half);
			float pz = z + (i == 0 || i == 3 ? -half : half);
			int k = i * 5;
			CORNERS[k] = w[0] * px + w[3] * 0.012F + w[6] * pz + w[9];
			CORNERS[k + 1] = w[1] * px + w[4] * 0.012F + w[7] * pz + w[10];
			CORNERS[k + 2] = w[2] * px + w[5] * 0.012F + w[8] * pz + w[11];
			CORNERS[k + 3] = MeshBuilder.atlasU(PeopleTiles.GLOW_SOFT, i < 2 ? 0.0F : 1.0F);
			CORNERS[k + 4] = MeshBuilder.atlasV(PeopleTiles.GLOW_SOFT, i == 0 || i == 3 ? 0.0F : 1.0F);
			TINTS[i] = argb;
		}

		b.raw(MeshBuilder.Layer.GLOW, CORNERS, w[3], w[4], w[5], TINTS, -1, 0);
	}

	private static final float[] CORNERS = new float[20];
	private static final int[] TINTS = new int[4];

	/** Sparks that fly from a place on a bone, {@code much} of the time. */
	protected void sparks(MeshBuilder b, float[] w, int bone, float much, int rgb, double x, double y, double z) {
		int beat = Mth.floor(this.t * 20.0F);

		if (Motion.hash(this.seed + Mth.floor(this.t * 5.0F), 91) > much) {
			return;
		}

		float[] p = this.point(w, bone, x, y, z);
		Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, p[0], p[1], p[2], 0.13F + 0.05F * Motion.hash(beat, 1), 0.0F, alpha(0.6F, rgb));

		for (int i = 0; i < 5; i++) {
			float r = 0.03F + 0.13F * Motion.hash(beat, i + 10);
			float s = Motion.hash(beat, i + 20) * Mth.TWO_PI;
			Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.SPARK, p[0] + Mth.sin(s) * r, p[1] + (Motion.hash(beat, i + 30) - 0.45F) * 0.16F, p[2] + Mth.cos(s) * r, 0.018F + 0.03F * Motion.hash(beat, i + 40), s,
					alpha(0.95F, i % 2 == 0 ? 0xFFE2A8 : rgb));
		}
	}

	/** Smoke or steam that rises from a place on a bone. */
	protected void smoke(MeshBuilder b, float[] w, int bone, float x, float y, float z, int rgb, float thick) {
		float[] p = this.point(w, bone, x, y, z);

		for (int i = 0; i < 4; i++) {
			float f = this.t * 0.36F + i * 0.25F;
			f -= Mth.floor(f);
			Sparks.puff(b, MeshBuilder.Layer.GLASS, PeopleTiles.SMOKE, p[0] + 0.05F * Mth.sin(f * 6.0F + i), p[1] + f * 0.7F, p[2] + 0.04F * Mth.cos(f * 5.0F + i), 0.05F + 0.15F * f, i + f,
					alpha(thick * (1.0F - f) * Math.min(1.0F, f * 6.0F), rgb));
		}
	}

	static int alpha(float a, int rgb) {
		return (int) (Mth.clamp(a, 0.0F, 1.0F) * 255.0F) << 24 | rgb & 0xFFFFFF;
	}

	/** The point of a bone's space (written as on the machine at rest) as it is in the pen's space now. */
	protected float[] point(float[] w, int bone, double x, double y, double z) {
		float[] r = this.frame.at;
		float px = (float) x - r[bone * 3];
		float py = (float) y - r[bone * 3 + 1];
		float pz = (float) z - r[bone * 3 + 2];
		int o = bone * N;
		float[] out = new float[3];

		for (int i = 0; i < 3; i++) {
			out[i] = w[o + i] * px + w[o + 3 + i] * py + w[o + 6 + i] * pz + w[o + 9 + i];
		}

		return out;
	}

}
