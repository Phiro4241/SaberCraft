package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.voyage.Actor;

/**
 * Phase 34: how one actor moves, kept from frame to frame: what it does now and did before (every
 * change flows into the next, nothing jumps), where its feet stand, how its cloth and hair swing.
 */
final class Motion {
	final FigureModel model;
	final Build b;
	final int seed;
	/** A share of its own (0..1) for whatever shall differ from person to person. */
	final float own;
	final Rig rig = new Rig();

	// The moment.
	ActorView a;
	/** Seconds of the clock, since the last frame, since the act began, since it holds itself so. */
	float t;
	float dt;
	float age;
	float poseAge;
	String act = "";
	/** Whose hand it holds: on which side they are (1: at the left), whether they are taller, and how far out and ahead the hands meet (blocks). */
	int mate = 1;
	boolean mateTall;
	float mateOut = 0.45F;
	float mateAhead = 0.05F;
	private float mateAsked = -1.0F;
	String held = "";
	/** A gesture while they talk: it begins at its beginning ({@link #age}), not somewhere in its round. */
	boolean show;
	Actor.Pose pose = Actor.Pose.STAND;
	Actor.Pose poseBefore = Actor.Pose.STAND;
	/** How it goes: blocks a second; 0 standing .. 1 walking; 0 walking .. 1 running; how far through a stride (0..1). */
	float speed;
	float walk;
	float run;
	float phase;
	/** 1 while it stands still on both feet: an act may move hips and feet. */
	float still = 1.0F;
	/** The head's turn against the body (degrees, + to the left) and down. */
	float turn;
	float look;
	boolean led;
	/** The player talks with it. */
	boolean addressed;
	boolean enemy;
	/** What it pulls at ({@link Ropes}): the rope's other end, for which act and from where that was looked up. */
	net.minecraft.world.phys.Vec3 rope;
	String roped = "";
	String ropeHeld = "";
	boolean ropeWell;
	double ropeX;
	double ropeZ;
	/** What the right hand holds (or what goes with the act), and the left. */
	Things.Thing right;
	Things.Thing left;
	/** What they are holding, as they were told (a gesture may bring it into the hand only later), and what a gesture has made of it. */
	private Things.Thing toldRight;
	private Things.Thing toldLeft;
	private int thing;
	private String swapped = "";
	/** What was put down before them, and where it lies (the place's own coordinates). */
	Things.Thing laid;
	double laidX;
	double laidY;
	double laidZ;
	float laidYaw;
	int laidSide;
	/** How long what was taken up is still on its way into the hand (seconds). */
	private static final float TAKES = 0.35F;
	private float taking;
	/** How far ahead of them the hand comes down on what stands there ({@link #table}). */
	float tableZ = 0.46F;
	private float tableR = Float.NaN;
	private float tableL = Float.NaN;
	private float tableZR;
	private float tableZL;
	private double tableX = Double.NaN;
	private double tableOn;
	private float tableYaw;
	private boolean seated;
	/** Whether their legs hang over an edge, and where they sat when that was looked up. */
	private boolean edge;
	private double edgeX = Double.NaN;
	private double edgeOn;
	private float edgeYaw;
	private float edgeAt;

	final Stance now = new Stance();
	private final Stance goal = new Stance();
	/** What is left of the way from what it did before. */
	private final Stance rest = new Stance();
	private float blend;
	private float blendTime = 0.3F;
	private boolean begun;
	private float lastTime;
	private float lastWalked;
	private float lastYaw;
	private int restStyle = -1;
	/** The feet's own yaw (world), right and left, for turning on the spot. */
	private float footYawR;
	private float footYawL;
	private float stepR = 1.0F;
	private float stepL = 1.0F;
	private float stepFromR;
	private float stepFromL;
	private float turnRate;
	/** Springs: angle and speed for each hanging thing (see {@link Rig#hang}). */
	private final float[] spring = new float[16];
	private final float[] springV = new float[16];
	private float lastSpeed;
	private float lastHipY;
	private float lift;
	/** How far a saber's blade is out (0..1); a ring saber's turning speed and angle (radians). */
	float bladeOut = 1.0F;
	float spin;
	float ringAngle;
	final net.minecraft.core.BlockPos.MutableBlockPos at = new net.minecraft.core.BlockPos.MutableBlockPos();
	/** An act has set the place of the second grip itself. */
	boolean gripSet;
	/** The whole figure turned about itself (degrees): a whirl. */
	float whirl;
	/** The rising from the floor: seconds left. */
	float rising;
	boolean fellForward;
	float fallTurn;

	Motion(FigureModel model, int seed) {
		this.model = model;
		this.b = model.build;
		this.seed = seed;
		this.own = hash(seed, 77);
	}

	/** An even number 0..1 from two whole ones. */
	static float hash(int a, int b) {
		int h = a * 0x9E3779B1 ^ b * 0x85EBCA77;
		h ^= h >>> 15;
		h *= 0x2C1B3C6D;
		h ^= h >>> 12;
		h *= 0x297A2D39;
		h ^= h >>> 15;
		return (h >>> 8) / 16777216.0F;
	}

	float hash(int k) {
		return hash(this.seed, k);
	}

	/** Wanders smoothly between -1 and 1 as x grows (one turn a unit). */
	float wander(float x, int k) {
		int i = Mth.floor(x);
		float f = x - i;
		f = f * f * (3.0F - 2.0F * f);
		float a = hash(this.seed + k * 131, i);
		float c = hash(this.seed + k * 131, i + 1);
		return (a + (c - a) * f) * 2.0F - 1.0F;
	}

	static float smooth(float x) {
		float k = Mth.clamp(x, 0.0F, 1.0F);
		return k * k * (3.0F - 2.0F * k);
	}

	/** 0 before {@code from}, 1 after {@code to}, smooth between. */
	static float step(float from, float to, float x) {
		return smooth((x - from) / (to - from));
	}

	/** 0 .. 1 .. 0: up between a and b, down between c and d. */
	static float bell(float a, float b, float c, float d, float x) {
		return step(a, b, x) * (1.0F - step(c, d, x));
	}

	/** What it does changes now: flow into it within {@code seconds}. */
	void flow(float seconds) {
		if (this.begun) {
			this.blend = 1.0F;
			this.blendTime = seconds;
		}
	}

	/** Works out the figure for this frame. */
	void update(ActorView a) {
		this.a = a;
		float t = a.time;

		if (this.begun && t == this.lastTime) {
			return;
		}

		this.dt = this.begun ? Mth.clamp(t - this.lastTime, 0.0F, 0.1F) : 0.0F;
		this.lastTime = t;
		this.t = t;
		this.enemy = a.flag(VoyageActorsPayload.ENEMY);
		this.led = a.flag(VoyageActorsPayload.LED);

		if (this.addressed != a.flag(VoyageActorsPayload.ADDRESSED)) {
			this.addressed = !this.addressed;
			this.flow(0.4F);
		}

		String act = a.act();
		String held = a.held();
		boolean changed = false;
		float before = this.age;
		this.age = a.actAge / 20.0F;

		this.show = a.shows();

		if (!act.equals(this.act) || this.age < before - 0.3F) {
			boolean fight = act.startsWith("strike") || act.equals("fire") || act.equals("block") || act.equals("cast") || act.equals("push");
			this.flow(fight ? 0.09F : act.startsWith("windup") ? 0.16F : 0.34F);
			changed = true;
			this.act = act;
		}

		if (act.equals("handhold") && (changed || Math.abs(t - this.mateAsked) > 0.2F)) {
			this.mateAsked = t;
			this.mate(a);
		}

		if (!held.equals(this.held) || changed || !this.begun || a.pose != this.pose) {
			if (!held.equals(this.held)) {
				this.flow(0.3F);

				if (this.begun && held.contains("saber")) {
					// Drawn: the blade shoots out.
					this.bladeOut = 0.0F;
				}
			}

			this.held = held;
			this.toldRight = Things.right(held, act);
			this.toldLeft = Things.left(held, act);

			if (this.b.pistol && this.toldRight != null && held.isEmpty() && this.toldRight.is("rifle")) {
				this.toldRight = Things.of("pistol");
			}

			boolean low = a.pose == Actor.Pose.SIT || a.pose == Actor.Pose.GROUND || a.pose == Actor.Pose.KNEEL || a.pose == Actor.Pose.CROUCH;

			if (this.toldRight != null && this.toldRight.hold == Things.Hold.SHOULDER && (low || act.equals("mend"))) {
				// (Nobody sits down with a net over the shoulder: it lies in the lap, and what mends it is in the other hand.)
				if (this.toldRight.is("net") && this.toldLeft == null) {
					this.toldLeft = Things.of("mesh");
				}

				this.toldRight = act.equals("mend") ? Things.of("needle") : null;
			}
		}

		this.things();

		if (a.pose != this.pose) {
			this.poseBefore = this.pose;
			this.pose = a.pose;
			this.poseAge = 0.0F;
			boolean up = this.poseBefore == Actor.Pose.DOWN && this.pose != Actor.Pose.DOWN || this.poseBefore == Actor.Pose.LIE;
			this.rising = up ? 1.1F : 0.0F;
			this.flow(this.pose == Actor.Pose.DOWN ? 0.12F : up ? 0.35F : 0.55F);

			if (this.pose == Actor.Pose.DOWN) {
				// Falls away from what struck it: backwards mostly, forwards when hit from behind.
				float from = Mth.wrapDegrees(a.reactYaw() - a.yaw);
				boolean hit = a.react() != 0 && a.reactAge < 30.0F;
				this.fellForward = hit ? Math.abs(from) > 110.0F : this.hash(5) > 0.62F;
				this.fallTurn = hit ? Mth.clamp(this.fellForward ? Mth.wrapDegrees(from + 180.0F) : from, -60.0F, 60.0F) * -0.5F : (this.hash(6) - 0.5F) * 60.0F;
			}
		} else if (!this.begun) {
			this.pose = a.pose;
			this.poseAge = 10.0F;
			this.fellForward = this.hash(5) > 0.62F;
			this.fallTurn = (this.hash(6) - 0.5F) * 60.0F;
		}

		this.poseAge += this.dt;
		this.rising = Math.max(0.0F, this.rising - this.dt);
		this.bladeOut = Math.min(1.0F, this.bladeOut + this.dt * 3.6F);
		this.gait();
		this.feetTurn();
		float turn = Mth.clamp(-Mth.wrapDegrees(a.head - a.yaw), -80.0F, 80.0F);
		float ease = this.begun ? Math.min(1.0F, this.dt * 9.0F) : 1.0F;
		this.turn += (turn - this.turn) * ease;
		this.look += (Mth.clamp(a.headPitch, -50.0F, 50.0F) - this.look) * ease;
		// The stance wanted now, and what is left of the one before.
		Stance goal = this.goal;
		this.whirl = 0.0F;
		this.gripSet = false;
		Moves.pose(goal, this);

		if (this.blend == 1.0F) {
			for (int i = 0; i < Stance.SIZE; i++) {
				this.rest.v[i] = this.now.v[i] - goal.v[i];
			}
		}

		if (this.blend > 0.0F) {
			this.blend = Math.max(0.0F, this.blend - this.dt / this.blendTime);

			if (this.blend == 1.0F) {
				this.blend = 0.9999F;
			}

			float k = this.blend * this.blend * this.blend * (this.blend * (this.blend * 6.0F - 15.0F) + 10.0F);

			for (int i = 0; i < Stance.SIZE; i++) {
				this.now.v[i] = goal.v[i] + this.rest.v[i] * k;
			}
		} else {
			this.now.set(goal);
		}

		this.begun = true;
		Stance shown = goal;
		shown.set(this.now);
		Moves.alive(shown, this);
		Fighting.react(shown, this);
		this.swing(shown);
		this.rig.carryR = this.right == null ? 0 : this.right.carry;
		this.rig.carryL = this.left == null ? 0 : this.left.carry;

		this.rig.tilt = this.right != null && this.right.hold == Things.Hold.READ ? 38.0F : 0.0F;

		if (this.right != null) {
			this.rig.atX = this.right.atX;
			this.rig.atY = this.right.atY;
			this.rig.atZ = this.right.atZ;

			if (!this.gripSet) {
				this.rig.gripX = this.right.gripX;
				this.rig.gripY = this.right.gripY;
				this.rig.gripZ = this.right.gripZ;
			}
		}

		this.rig.solve(shown, this.b);
		this.taken();
	}

	/** Just taken up: for a moment the thing is still on its way from where it lay into the hand. */
	private void taken() {
		if (this.taking <= 0.0F) {
			return;
		}

		this.taking -= this.dt;
		Things.Thing one = this.laidSide < 0 ? this.right : this.left;

		if (one == null || this.taking <= 0.0F) {
			this.taking = 0.0F;
			return;
		}

		float k = smooth(this.taking / TAKES);
		float[] from = this.laidAt(one.model(this.laidSide).lowest());
		float[] m = this.rig.m;
		int o = (this.laidSide < 0 ? Rig.ITEM_R : Rig.ITEM_L) * Rig.N;

		for (int i = 0; i < Rig.N; i++) {
			m[o + i] += (from[i] - m[o + i]) * k;
		}

		// (Its three axes, upright to each other again.)
		for (int i = 0; i < 3; i++) {
			int p = o + i * 3;

			for (int j = 0; j < i; j++) {
				int q = o + j * 3;
				float dot = m[p] * m[q] + m[p + 1] * m[q + 1] + m[p + 2] * m[q + 2];
				m[p] -= dot * m[q];
				m[p + 1] -= dot * m[q + 1];
				m[p + 2] -= dot * m[q + 2];
			}

			float length = Math.max(1.0E-4F, Mth.sqrt(m[p] * m[p] + m[p + 1] * m[p + 1] + m[p + 2] * m[p + 2]));
			m[p] /= length;
			m[p + 1] /= length;
			m[p + 2] /= length;
		}
	}

	/** Where what they put down is, as a bone of theirs: upright, turned as it was put down; {@code lowest}: how far its model goes down. */
	float[] laidAt(float lowest) {
		float scale = this.a.def.scale();
		double yaw = this.a.yaw * Mth.DEG_TO_RAD;
		double dx = this.laidX - this.a.x;
		double dz = this.laidZ - this.a.z;
		float turn = (this.a.yaw - this.laidYaw) * Mth.DEG_TO_RAD;
		float c = Mth.cos(turn);
		float n = Mth.sin(turn);
		return new float[] {c, 0.0F, -n, 0.0F, 1.0F, 0.0F, n, 0.0F, c, (float) ((dx * Math.cos(yaw) + dz * Math.sin(yaw)) / scale), (float) ((this.laidY - this.a.y) / scale) - lowest,
				(float) ((-dx * Math.sin(yaw) + dz * Math.cos(yaw)) / scale)};
	}

	/** What is in the hands now: as told, but for a gesture that takes something up, puts it down or puts it away. */
	private void things() {
		int thing = Shows.thing(this);
		String swapped = Shows.swapped(this);
		boolean other = this.held.indexOf('+') >= 0;
		Things.Thing one = other ? this.toldLeft : this.toldRight;

		if (thing != this.thing || !swapped.equals(this.swapped)) {
			this.flow(0.28F);

			if (thing == Shows.LAID && one != null) {
				this.lay(one, other ? 1 : -1);
			}
		} else if (thing == Shows.LAID && this.laid == null && one != null && this.age < 0.1F) {
			this.lay(one, other ? 1 : -1);
		}

		this.thing = thing;
		this.swapped = swapped;
		boolean has = thing == Shows.HAND;
		this.right = !other && !has ? null : this.toldRight;
		this.left = other && !has ? null : this.toldLeft;

		if (has && !swapped.isEmpty() && one != null && Things.of(swapped) != null) {
			if (other) {
				this.left = Things.of(swapped);
			} else {
				this.right = Things.of(swapped);
			}
		}

		// What lies there is taken up again (and goes into the hand from where it was), or left behind.
		if (this.laid != null && has && (this.right == this.laid || this.left == this.laid) && Math.hypot(this.laidX - this.a.x, this.laidZ - this.a.z) <= 1.5) {
			this.taking = TAKES;
		}

		if (this.laid != null && (has && (this.right == this.laid || this.left == this.laid) || Math.hypot(this.laidX - this.a.x, this.laidZ - this.a.z) > 1.5)) {
			this.laid = null;
		}
	}

	/** Puts it down where the hand comes down on what stands there; without anything there it is in a pocket. */
	private void lay(Things.Thing one, int side) {
		float[] lies = Shows.lies(this.act);
		float top = lies != null ? lies[1] : this.table(side);

		if (Float.isNaN(top)) {
			return;
		}

		float scale = this.a.def.scale();
		double yaw = this.a.yaw * Mth.DEG_TO_RAD;
		double x = (lies != null ? lies[0] : side * 0.15) * scale;
		double z = (lies != null ? lies[2] : this.tableZ) * scale;
		this.laid = one;
		this.laidSide = side;
		this.laidX = this.a.x + Math.cos(yaw) * x - Math.sin(yaw) * z;
		this.laidZ = this.a.z + Math.sin(yaw) * x + Math.cos(yaw) * z;
		this.laidY = this.a.y + top * scale;
		this.laidYaw = this.a.yaw;
	}

	/** How high the top of what stands before them is, there where that hand comes down (in a stance's own measure), NaN: nothing. */
	float table(int side) {
		ActorView a = this.a;
		boolean sits = this.pose == Actor.Pose.SIT;

		if (this.tableX != a.x + a.z * 31.0 || this.tableOn != a.y || Math.abs(Mth.wrapDegrees(a.yaw - this.tableYaw)) > 6.0F || this.seated != sits) {
			this.tableX = a.x + a.z * 31.0;
			this.tableOn = a.y;
			this.tableYaw = a.yaw;
			this.seated = sits;

			for (int k = -1; k <= 1; k += 2) {
				float top = Float.NaN;
				float ahead = 0.46F;

				for (float z : new float[] {0.36F, 0.44F, 0.52F, 0.6F}) {
					float found = Figures.table(a, k * 0.15F, z, sits, this.at);

					if (!Float.isNaN(found)) {
						top = found;
						ahead = Math.min(0.54F, z + 0.06F);
						break;
					}
				}

				if (k < 0) {
					this.tableR = top;
					this.tableZR = ahead;
				} else {
					this.tableL = top;
					this.tableZL = ahead;
				}
			}
		}

		this.tableZ = side < 0 ? this.tableZR : this.tableZL;
		return side < 0 ? this.tableR : this.tableL;
	}

	/** Whether their legs hang over an edge. */
	boolean edge() {
		ActorView a = this.a;

		if (a == null) {
			return false;
		}

		// (Asked anew now and then: the ground they sit on may have come only after them.)
		if (this.edgeX != a.x + a.z * 31.0 || this.edgeOn != a.y || Math.abs(Mth.wrapDegrees(a.yaw - this.edgeYaw)) > 6.0F || this.t - this.edgeAt > 2.0F || this.t < this.edgeAt) {
			this.edgeX = a.x + a.z * 31.0;
			this.edgeOn = a.y;
			this.edgeYaw = a.yaw;
			this.edgeAt = this.t;
			this.edge = Figures.edge(a, this.at);
		}

		return this.edge;
	}

	/** The stance last shown (the face, the fingers). */
	Stance shown() {
		return this.goal;
	}

	/** Steps go exactly as far as the ground passes below: the planted foot stays where it is. */
	private void gait() {
		ActorView a = this.a;
		float moved = this.begun ? a.walked - this.lastWalked : 0.0F;
		this.lastWalked = a.walked;

		if (moved < 0.0F || moved > 3.0F) {
			moved = 0.0F;
		}

		// (Whoever climbs is moved by their legs, step by step: see Acts.)
		this.speed = a.act().equals("stepup") ? 0.0F : a.speed * 20.0F;
		boolean walks = this.pose == Actor.Pose.STAND || this.pose == Actor.Pose.CROUCH || this.pose == Actor.Pose.LEAN;
		float leg = this.b.leg * a.def.scale();
		float goal = walks ? smooth((this.speed - 0.08F) / 0.7F) : 0.0F;
		float ease = this.begun ? Math.min(1.0F, this.dt * 10.0F) : 1.0F;
		this.walk += (goal - this.walk) * ease;

		if (this.walk < 0.004F && goal == 0.0F) {
			this.walk = 0.0F;
		}

		float run = smooth((this.speed - 3.1F * leg / 0.72F) / 1.2F);
		this.run += (run - this.run) * (this.begun ? Math.min(1.0F, this.dt * 6.0F) : 1.0F);
		this.phase += moved / this.stride();
		this.phase -= Mth.floor(this.phase);

		if (this.walk == 0.0F) {
			// The next walk begins with the feet passing.
			this.phase = 0.35F + (this.hash(3) > 0.5F ? 0.5F : 0.0F);
		}

		this.still = Math.max(0.0F, 1.0F - this.walk * 1.6F) * (this.pose == Actor.Pose.STAND ? 1.0F : 0.0F);
	}

	/** How far one goes with two steps (blocks). */
	float stride() {
		float leg = this.b.leg * this.a.def.scale();
		float v = this.speed * 0.72F / leg;
		float walk = leg * Mth.clamp(0.95F + 0.36F * v, 0.95F, 1.95F) * this.b.stride;
		float run = leg * Mth.clamp(2.1F + 0.34F * v, 2.6F, 4.6F);
		return Math.max(0.15F, Mth.lerp(this.run, walk, run));
	}

	/** The same in a stance's own measure. */
	float strideOfStance() {
		return this.stride() / this.a.def.scale() * Build.HIP / this.b.leg;
	}

	/** Standing, the feet stay where they are while the body turns a little; turned further they step after it, one by one. */
	private void feetTurn() {
		float yaw = this.a.yaw;

		if (!this.begun || this.walk > 0.3F || this.pose != Actor.Pose.STAND) {
			this.footYawR = yaw;
			this.footYawL = yaw;
			this.stepR = 1.0F;
			this.stepL = 1.0F;
			this.turnRate = 0.0F;
			this.lastYaw = yaw;
			return;
		}

		float d = Mth.wrapDegrees(yaw - this.lastYaw);
		this.lastYaw = yaw;
		this.turnRate += ((this.dt > 0.0F ? d / this.dt : 0.0F) - this.turnRate) * Math.min(1.0F, this.dt * 8.0F);
		float right = Mth.wrapDegrees(yaw - this.footYawR);
		float left = Mth.wrapDegrees(yaw - this.footYawL);
		boolean calm = Math.abs(this.turnRate) < 12.0F;
		float most = calm ? 7.0F : 34.0F;

		// (The foot on the side it turns to goes first.)
		if (this.stepR >= 1.0F && this.stepL >= 1.0F) {
			boolean toRight = right + left > 0.0F;

			if (Math.abs(right) > most && (toRight || Math.abs(left) <= most)) {
				this.stepR = 0.0F;
				this.stepFromR = this.footYawR;
			} else if (Math.abs(left) > most) {
				this.stepL = 0.0F;
				this.stepFromL = this.footYawL;
			}
		}

		float pace = this.dt / 0.26F * this.b.tempo * (1.0F + Math.abs(this.turnRate) / 220.0F);

		if (this.stepR < 1.0F) {
			this.stepR = Math.min(1.0F, this.stepR + pace);
			float ahead = Mth.clamp(this.turnRate * 0.1F, -30.0F, 30.0F);
			this.footYawR = this.stepFromR + Mth.wrapDegrees(yaw + ahead - this.stepFromR) * smooth(this.stepR);
		}

		if (this.stepL < 1.0F) {
			this.stepL = Math.min(1.0F, this.stepL + pace);
			float ahead = Mth.clamp(this.turnRate * 0.1F, -30.0F, 30.0F);
			this.footYawL = this.stepFromL + Mth.wrapDegrees(yaw + ahead - this.stepFromL) * smooth(this.stepL);
		}
	}

	/** The feet of someone standing, turned against the body as they still stand; lifted while they step. */
	void plant(Stance s) {
		float right = Mth.wrapDegrees(this.a.yaw - this.footYawR);
		float left = Mth.wrapDegrees(this.a.yaw - this.footYawL);

		if (right != 0.0F || this.stepR < 1.0F) {
			this.plant(s, -1, right, this.stepR);
		}

		if (left != 0.0F || this.stepL < 1.0F) {
			this.plant(s, 1, left, this.stepL);
		}

		float mean = (right + left) * 0.5F;
		s.add(Stance.HIP_YAW, Mth.clamp(mean * 0.55F, -30.0F, 30.0F));
		s.add(Stance.BACK_YAW, Mth.clamp(-mean * 0.55F, -30.0F, 30.0F));
	}

	private void plant(Stance s, int side, float off, float step) {
		int f = Stance.foot(side);
		float r = off * Mth.DEG_TO_RAD;
		float c = Mth.cos(r);
		float n = Mth.sin(r);
		float x = s.v[f];
		float z = s.v[f + 2];
		// (Off + : the body has turned right, the foot is left behind to its left.)
		s.v[f] = x * c + z * n;
		s.v[f + 2] = z * c - x * n;
		s.v[f + Stance.YAW] += off;

		if (step < 1.0F) {
			float up = Mth.sin(step * Mth.PI);
			s.v[f + 1] += up * 0.06F;
			s.v[f + Stance.PITCH] += up * 14.0F;
		}
	}

	// --- What hangs ---------------------------------------------------------------------------------------------

	/** A weight on a thread: drawn to its goal, swinging on, coming to rest. */
	private void pull(int i, float goal, float stiff, float damp) {
		float h = Math.min(this.dt, 0.05F);
		int steps = this.dt > 0.025F ? 2 : 1;

		for (int k = 0; k < steps; k++) {
			this.springV[i] += (goal - this.spring[i]) * stiff * h / steps;
			this.springV[i] *= Math.max(0.0F, 1.0F - damp * h / steps);
			this.spring[i] += this.springV[i] * h / steps;
		}

		this.rig.hang[i] = this.spring[i];
	}

	/** Cloth, hair and dangling things lag behind the body, stream in a run, swing out after a turn. */
	private void swing(Stance s) {
		float v = this.speed;
		float push = this.dt > 0.0F ? Mth.clamp((v - this.lastSpeed) / this.dt, -20.0F, 20.0F) : 0.0F;
		this.lastSpeed = v;
		float hip = s.v[Stance.HIP_Y];
		float rise = this.dt > 0.0F ? Mth.clamp((hip - this.lastHipY) / this.dt, -4.0F, 4.0F) : 0.0F;
		this.lastHipY = hip;
		this.lift += (rise - this.lift) * Math.min(1.0F, this.dt * 14.0F);
		float air = Math.min(58.0F, v * 7.0F + v * v * 0.55F) - this.lift * 16.0F + push * 0.7F;
		float beat = Mth.sin(this.phase * Mth.TWO_PI * 2.0F) * (2.0F + this.run * 5.0F) * this.walk;
		float gust = this.wander(this.t * 0.7F, 21) * 2.0F + this.wander(this.t * 2.3F, 22) * (0.6F + Math.min(5.0F, v * 0.8F));
		float round = Mth.clamp(this.turnRate * 0.09F, -30.0F, 30.0F);
		float sway = Mth.sin(this.phase * Mth.TWO_PI) * 4.0F * this.walk;
		this.pull(0, air * 0.75F + beat * 0.5F + gust * 0.5F, 90.0F, 11.0F);
		this.pull(1, air + beat + gust, 60.0F, 8.0F);
		this.pull(2, air * 1.15F - beat + gust * 1.6F, 40.0F, 6.0F);
		this.pull(3, air * 1.05F + beat + gust, 70.0F, 8.0F);
		this.pull(4, air * 1.35F - beat * 1.4F + gust * 2.0F, 45.0F, 5.5F);
		this.pull(5, air * 0.6F + beat + gust * 0.5F, 80.0F, 8.0F);
		this.pull(6, air * 0.95F - beat * 1.5F + gust, 50.0F, 6.0F);
		this.pull(7, air * 0.15F + Mth.sin(this.phase * Mth.TWO_PI) * 9.0F * this.walk, 60.0F, 4.0F);
		this.pull(8, round + sway * 0.4F, 60.0F, 7.0F);
		this.pull(9, round * 1.3F + sway * 0.6F, 45.0F, 6.0F);
		this.pull(10, round * 1.5F - sway * 0.6F, 35.0F, 5.0F);
		this.pull(11, round + sway * 0.6F, 60.0F, 7.0F);
		this.pull(12, round * 1.4F - sway, 45.0F, 5.5F);
		this.pull(13, round * 0.8F + sway * 0.8F, 60.0F, 7.0F);
		this.pull(14, round * 1.2F - sway, 45.0F, 6.0F);
		this.rig.lying = s.v[Stance.HIP_PITCH] < -55.0F || s.v[Stance.HIP_PITCH] > 65.0F || Math.abs(s.v[Stance.HIP_ROLL]) > 55.0F;
		// What hangs from the hand swings with the arm.
		this.rig.swingX = Mth.clamp(air * 0.25F + Mth.sin(this.phase * Mth.TWO_PI + 0.8F) * 13.0F * this.walk + this.wander(this.t * 0.4F, 30) * 2.5F, -40.0F, 40.0F);
		this.rig.swingZ = this.wander(this.t * 0.5F, 31) * 3.0F + sway * 0.5F;
	}

	/** Which way of standing about it has now (see {@link Moves#rest}); a change flows. */
	int restStyle(int style) {
		if (style != this.restStyle) {
			if (this.restStyle >= 0) {
				this.flow(0.6F);
			}

			this.restStyle = style;
		}

		return this.restStyle;
	}

	/** Who stands beside it, whose hand it can take: whoever holds one out too, else whoever is nearest. */
	private void mate(ActorView a) {
		ActorView with = null;
		double best = 4.0;

		for (ActorView o : ActorScene.actors()) {
			if (o == a || !(o.kept instanceof Motion) || Math.abs(o.y - a.y) > 1.2) {
				continue;
			}

			double far = (o.x - a.x) * (o.x - a.x) + (o.z - a.z) * (o.z - a.z) + (o.act().equals("handhold") ? 0.0 : 1.0);

			if (far < best) {
				best = far;
				with = o;
			}
		}

		if (with == null || !(with.kept instanceof Motion other)) {
			this.mateTall = this.b.height() < 1.4F;
			return;
		}

		float yaw = a.yaw * Mth.DEG_TO_RAD;
		double left = (with.x - a.x) * Mth.cos(yaw) + (with.z - a.z) * Mth.sin(yaw);
		double ahead = (with.z - a.z) * Mth.cos(yaw) - (with.x - a.x) * Mth.sin(yaw);
		this.mateTall = this.b.height() < other.b.height() * 0.82F;

		if (Math.abs(left) > 0.15 && (left > 0.0) != this.mate > 0) {
			this.mate = -this.mate;
			this.flow(0.3F);
		}

		// (Half way between the two: beside them, or before them where they stand face to face.)
		double scale = Math.max(0.4, a.def.scale());
		double half = Math.max(0.01, Math.hypot(left, ahead));
		double reach = Mth.clamp(half * 0.5 / scale, 0.30, 0.52);
		this.mateOut = (float) Math.max(0.1, left * this.mate / half * reach);
		this.mateAhead = (float) Mth.clamp(ahead / half * reach, -0.12, 0.5);
	}
}
