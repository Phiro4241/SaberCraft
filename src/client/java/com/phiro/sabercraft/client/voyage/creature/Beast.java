package com.phiro.sabercraft.client.voyage.creature;

import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.planet.FogSea;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.figure.Figures;
import com.phiro.sabercraft.voyage.Actor;

/**
 * Phase 34: a living beast, kept by its actor from frame to frame: how it really moves (measured, not
 * told), what it does and for how long, blows that shake it, its fall. The kinds build their pose on
 * that once a frame.
 */
abstract class Beast {
	final int seed;
	final Bones bones;
	final Hide.Look look = new Hide.Look();
	final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
	/** The clock (each beast has its own) and how long this frame is (seconds). */
	float t;
	float dt;
	/** Its place; without a game: as if it had gone on. */
	double x;
	double y;
	double z;
	float yaw;
	float scale = 1.0F;
	/** How much larger its kind is than it is built (an old one of a small kind). */
	float size = 1.0F;
	/** Blocks a second in the world, and ahead, aside (+ to its left) and up, measured in its own size. */
	float vx;
	float vz;
	float ahead;
	float aside;
	float rise;
	float speed;
	/** Degrees a second (+ to its right). */
	float turn;
	/** What it does, what it did before, and how long (seconds) it has done it. */
	String act = "";
	String before = "";
	float age;
	/** A blow just now: how much of it is left (1..0), and the way it was thrown in its own space. */
	float hit;
	float hitX;
	float hitZ;
	/** Fallen: 0..1. */
	float down;
	boolean dead;
	boolean begun;
	private float fall;
	private float clock;
	private double lastX;
	private double lastY;
	private double lastZ;
	private double driftX;
	private double driftZ;
	private float still;
	/** What is dead comes to rest: 0 while it lives and falls, 1 when nothing on it moves any more. */
	private float rest;
	private float beat;

	Beast(ActorView a, int bones) {
		this.seed = Math.abs(a.seed() * 31 + a.model.hashCode());
		this.bones = new Bones(bones);
	}

	static float ease(float from, float to, float rate) {
		return from + (to - from) * Mth.clamp(rate, 0.0F, 1.0F);
	}

	static float smooth(float v) {
		float c = Mth.clamp(v, 0.0F, 1.0F);
		return c * c * (3.0F - 2.0F * c);
	}

	/** 0 before a, 1 after b, soft between. */
	static float ramp(float v, float a, float b) {
		return smooth((v - a) / (b - a));
	}

	/** Up and down again: 0 at the ends of a..b, 1 in the middle. */
	static float bump(float v, float a, float b) {
		return v <= a || v >= b ? 0.0F : Mth.sin((v - a) / (b - a) * Mth.PI);
	}

	static float sin(float v) {
		return Mth.sin(v);
	}

	/** A number of its own, 0..1. */
	float own(int salt) {
		return Sculptor.hash(this.seed, salt);
	}

	/** Something that comes again and again for a short while (a blink, a twitch): 1 at its height. */
	float now(int salt, float every, float length) {
		float p = this.t / every + this.own(salt);
		int n = Mth.floor(p);
		float at = Sculptor.hash(this.seed + salt, n) * (every - length);
		float in = (p - n) * every - at;
		return bump(in, 0.0F, length);
	}

	/** How much is left in it: 1 as long as it lives, 0 once it lies still. */
	float life() {
		return 1.0F - this.rest;
	}

	/** Easing towards {@code on}, faster in than out. */
	float to(float value, boolean on, float in, float out) {
		return !this.begun ? on ? 1.0F : 0.0F : ease(value, on ? 1.0F : 0.0F, this.dt * (on ? in : out));
	}

	boolean does(String name) {
		return this.act.equals(name);
	}

	/** How far a wind-up has come (0..1); without a game as if it took {@code ticks}. */
	float wind(ActorView a, float ticks) {
		return this.act.startsWith("windup") ? a.progress() > 0.0F ? a.progress() : Math.min(1.0F, a.actAge / ticks) : 0.0F;
	}

	private void move(ActorView a) {
		float now = a.time;
		this.dt = this.begun ? Mth.clamp(now - this.clock, 0.0F, 0.1F) : 0.0F;
		this.clock = now;
		// (Everything that moves by itself goes by this clock: it runs out in what lies dead.)
		this.rest = !this.dead || this.down < 1.0F ? 0.0F : Math.min(1.0F, this.rest + this.dt * 0.9F);
		this.beat = !this.begun || !this.dead ? now + (this.seed % 977) * 0.13F : this.beat + this.dt * (1.0F - this.rest);
		this.t = this.beat;
		this.scale = a.def.scale() * this.size;
		double dx = a.x - this.lastX;
		double dy = a.y - this.lastY;
		double dz = a.z - this.lastZ;
		this.lastX = a.x;
		this.lastY = a.y;
		this.lastZ = a.z;
		boolean far = !this.begun || dx * dx + dz * dz > 16.0 * Math.max(1.0F, this.scale * this.scale);
		float yaw = a.yaw * Mth.DEG_TO_RAD;
		float s = Mth.sin(yaw);
		float c = Mth.cos(yaw);

		if (far) {
			dx = 0.0;
			dy = 0.0;
			dz = 0.0;
			this.yaw = a.yaw;
		}

		if (this.dt > 0.0F) {
			// (A strip without a place: only its speed is known. It goes on as if.)
			this.still = dx == 0.0 && dz == 0.0 && a.speed > 0.004F ? this.still + this.dt : 0.0F;

			if (this.still > 0.12F || this.still > 0.0F && this.driftX != 0.0) {
				dx = -s * a.speed * 20.0F * this.dt;
				dz = c * a.speed * 20.0F * this.dt;
				this.driftX += dx;
				this.driftZ += dz;
			}

			float k = Math.min(1.0F, this.dt * 9.0F);
			this.vx = ease(this.vx, (float) (dx / this.dt), k);
			this.vz = ease(this.vz, (float) (dz / this.dt), k);
			this.rise = ease(this.rise, (float) (dy / this.dt) / this.scale, k);
			this.turn = ease(this.turn, Mth.clamp(Mth.wrapDegrees(a.yaw - this.yaw) / this.dt, -400.0F, 400.0F), k * 0.7F);
		}

		this.yaw = a.yaw;
		this.x = a.x + this.driftX;
		this.y = a.y;
		this.z = a.z + this.driftZ;
		this.ahead = (-s * this.vx + c * this.vz) / this.scale;
		this.aside = (c * this.vx + s * this.vz) / this.scale;
		this.speed = Mth.sqrt(this.ahead * this.ahead + this.aside * this.aside);

		if (!a.act().equals(this.act)) {
			this.before = this.act;
			this.act = a.act();
		}

		this.age = a.actAge / 20.0F;
		int react = a.react();
		float since = a.reactAge / 20.0F;
		float length = react == 2 ? 0.7F : react == 3 || react == 5 ? 0.9F : react == 4 ? 1.3F : react == 7 ? 1.4F : react == 8 ? 0.6F : 0.35F;
		this.hit = react > 0 && since < length ? (1.0F - since / length) * Math.min(1.0F, since / 0.05F) : 0.0F;

		if (this.hit > 0.0F) {
			float from = (a.reactYaw() - a.yaw) * Mth.DEG_TO_RAD;
			float force = (react == 1 ? 0.5F : react == 8 ? 0.35F : 1.0F) * (react == 5 ? -1.0F : 1.0F);
			// (The yaw says from where it came: it gives way to the other side.)
			this.hitX = Mth.sin(from) * force;
			this.hitZ = -Mth.cos(from) * force;
		}

		this.dead = a.pose == Actor.Pose.DOWN || this.act.equals("dead");

		if (!this.begun) {
			this.down = this.dead ? 1.0F : 0.0F;
			this.rest = this.down;
		}

		if (this.dead) {
			this.fall += this.dt * 4.6F;
			this.down += this.fall * this.dt;

			if (this.down >= 1.0F) {
				this.down = 1.0F;
				this.fall = this.fall > 0.7F ? -this.fall * 0.18F : 0.0F;
			}
		} else {
			this.fall = 0.0F;
			this.down = ease(this.down, 0.0F, this.dt * 2.5F);
		}
	}

	/** Own space to the world's x and z (as distances from its place). */
	double worldX(float lx, float lz) {
		float r = this.yaw * Mth.DEG_TO_RAD;
		return (lx * Mth.cos(r) - lz * Mth.sin(r)) * this.scale;
	}

	double worldZ(float lx, float lz) {
		float r = this.yaw * Mth.DEG_TO_RAD;
		return (lx * Mth.sin(r) + lz * Mth.cos(r)) * this.scale;
	}

	/** The ground under a place of the world: NaN for none near its feet. */
	double floor(double wx, double wz, double up, double deep) {
		return Figures.floor(wx - this.driftX, this.y, wz - this.driftZ, up, deep, this.at);
	}

	/** Its head to where it looks: degrees from straight ahead, no more than {@code most}. */
	static float headYaw(ActorView a, float most) {
		return Mth.clamp(Mth.wrapDegrees(a.head - a.yaw), -most, most);
	}

	abstract Hide hide();

	/** Everything that moves by itself, and then the bones. */
	abstract void pose(ActorView a);

	/** How high over its feet the light is taken. */
	abstract float lightAt();

	/** The one light for all of it. */
	int light(ActorView a) {
		return Figures.light(a, this.lightAt() * this.size, this.at);
	}

	/** What is drawn besides its skin (sparks, breath). */
	void more(MeshBuilder b, ActorView a, int detail) {
	}

	static void draw(MeshBuilder b, ActorView a, int detail, Function<ActorView, Beast> maker) {
		Beast beast = a.kept instanceof Beast one ? one : null;

		if (beast == null) {
			beast = maker.apply(a);
			a.kept = beast;
		}

		if (!beast.begun || a.time != beast.clock) {
			beast.move(a);
			beast.look.time = beast.t;
			beast.pose(a);
			beast.begun = true;

			if (beast.size != 1.0F) {
				float[] m = beast.bones.m;

				for (int i = 0; i < m.length; i++) {
					m[i] *= beast.size;
				}
			}
		}

		beast.look.light = beast.light(a);
		// (Membranes are painted after the fog: what of them lies deep in it has to go by itself.)
		beast.look.glass = a.distance > 7.0 && Minecraft.getInstance() != null && FogSea.depth(Vec3.atCenterOf(beast.at), 1.0F) > 0.8 ? 1.0F - ramp((float) a.distance, 7.0F, 21.0F) : 1.0F;
		beast.hide().draw(b, beast.bones, beast.look, detail);
		beast.more(b, a, detail);
	}
}
