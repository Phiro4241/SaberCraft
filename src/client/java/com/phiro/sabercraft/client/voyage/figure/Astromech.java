package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.DroidsTiles;
import com.phiro.sabercraft.client.interior.tiles.Folk2Tiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: the crew's own astromech, R2-V7. A chest of cream and copper plates screwed to a frame one
 * can look into, hung between two big spoked wheels, with a small wheel that trails behind; an
 * eight-sided dome with one great eye beside its middle and lids like a welder's visor; a dish for an
 * ear, a whip of an aerial with a strip of orange cloth, a warm lamp that shines on people's shoes, and
 * a copper door with his treasures behind it. Nothing on him is from one and the same machine.
 *
 * <p>{@code state}: {@link #DRAWING} a child's drawing sticks to his dome; {@link #SOOT} his left side
 * is black from a fire, with thanks in chalk upon it; {@link #LOADED} somebody small stands on his dome.
 */
final class Astromech extends Machine {
	/** What the story has left on him (bits of the actor's state). */
	static final int DRAWING = 1;
	static final int SOOT = 2;
	static final int LOADED = 4;

	private static final Frame FRAME = new Frame();
	private static final int BODY = FRAME.bone(0, 0.0, 0.56, 0.0);
	private static final int DOME = FRAME.bone(BODY, 0.0, 0.735, 0.0);
	private static final int EYE = FRAME.bone(DOME, 0.04, 0.855, 0.185);
	private static final int LID_T = FRAME.bone(EYE, 0.04, 0.855, 0.185);
	private static final int LID_B = FRAME.bone(EYE, 0.04, 0.855, 0.185);
	private static final int DISH = FRAME.bone(DOME, 0.215, 0.905, -0.03);
	private static final int WHIP = FRAME.bone(DOME, -0.1, 0.93, -0.09);
	private static final int WHIP_2 = FRAME.bone(WHIP, -0.1, 1.06, -0.09);
	private static final int WHIP_3 = FRAME.bone(WHIP_2, -0.1, 1.19, -0.09);
	private static final int FLAP = FRAME.bone(BODY, 0.0, 0.268, 0.205);
	private static final int FAN = FRAME.bone(BODY, 0.062, 0.56, -0.2);
	private static final int CAP = FRAME.bone(BODY, -0.165, 0.815, -0.187);
	private static final int ARM_1 = FRAME.bone(BODY, -0.183, 0.63, 0.183);
	private static final int ARM_2 = FRAME.bone(ARM_1, -0.183, 0.43, 0.183);
	private static final int CLAW = FRAME.bone(ARM_2, -0.183, 0.24, 0.183);
	private static final int FINGER_A = FRAME.bone(CLAW, -0.183, 0.205, 0.183);
	private static final int FINGER_B = FRAME.bone(CLAW, -0.183, 0.205, 0.183);
	private static final int LAMP = FRAME.bone(BODY, 0.0, 0.2, 0.19);
	private static final int WHEEL_R = FRAME.bone(0, -0.345, 0.155, 0.0);
	private static final int WHEEL_L = FRAME.bone(0, 0.345, 0.155, 0.0);
	private static final int FORK = FRAME.bone(0, 0.0, 0.2, -0.16);
	private static final int CASTER = FRAME.bone(FORK, 0.0, 0.065, -0.215);

	/** Groups of the model shown by the state. */
	private static final int G_DRAWING = 10;
	private static final int G_SOOT = 11;

	private static final int DARK = 0x3E3C3C;
	private static final int STEEL = 0x9DA0A2;
	private static final int LAMP_LIGHT = 0xFFD28A;
	private static final int BLUE = 0x7FC4FF;

	private static FigureModel model;

	private float whipX;
	private float whipZ;
	private float whipVx;
	private float whipVz;
	private float fork;
	private float flap;
	private float arm;
	private float reachUp;
	private float reachSide;
	private float grip;
	private float lid = 1.0F;
	private float glow;
	private float fan;
	private float sunk;
	private float nod;
	private float rock;

	Astromech(int seed) {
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
	protected int groups(ActorView a) {
		boolean awake = this.asleep < 0.6F && this.broken < 0.6F;
		int state = a.state();
		return (awake ? 1 << FigureModel.EXTRA_1 : 1 << FigureModel.EXTRA_2) | ((state & DRAWING) != 0 ? 1 << G_DRAWING : 0) | ((state & SOOT) != 0 ? 1 << G_SOOT : 0);
	}

	// --- How he moves ------------------------------------------------------------------------------------------------

	@Override
	protected void solve(ActorView a) {
		float t = this.t;
		float dt = this.dt;
		float speed = Math.abs(this.ahead);
		boolean moves = speed > 0.15F || Math.abs(this.turning) > 25.0F;
		boolean works = this.is("repair", "weld", "tinker", "hammer", "mend", "type", "write", "crank", "scrub", "paint", "cook", "knock", "touch");
		boolean waves = this.is("wave", "salute", "beckon", "handsup", "cheer");
		boolean points = this.is("point", "serve", "trade", "give", "ring");
		boolean plays = this.is("dance", "sing", "play", "hum", "whistle", "laugh");
		boolean afraid = this.is("cower") || a.react() != 0 && a.reactAge < 20.0F;

		// What he feels like doing: one small thing every ten seconds, or nothing.
		float period = 9.5F;
		float w = this.sinceTurn(period);
		boolean loaded = (a.state() & LOADED) != 0;
		int whim = this.idle() && !moves && this.heed < 0.3F && this.asleep < 0.2F ? Mth.floor(this.hash(this.turnOf(period), 41) * (loaded ? 2.0F : 9.0F)) : -1;
		float whole = 1.0F - this.heed;

		// The door of his treasure box.
		// (Once more: shut, and open again, so that one really looks.)
		boolean open = this.is("open") || this.is("count") && this.age > 0.9F || whim == 0 && w > 1.0F && w < 6.2F;
		this.flap = ease(this.flap, open ? 1.0F : 0.0F, dt * (open ? 5.0F : 7.0F));

		// The dome.
		float look = this.look;
		float low = this.down;
		float tilt = 0.0F;

		if (whim == 0) {
			float k = Motion.bell(1.2F, 1.8F, 5.6F, 6.4F, w);
			look = Mth.lerp(k, look, 6.0F * Mth.sin(t * 1.7F));
			low = Mth.lerp(k, low, 38.0F);
		} else if (whim == 1) {
			// The claw is looked at from both sides.
			float k = Motion.bell(1.0F, 1.6F, 5.0F, 5.8F, w);
			look = Mth.lerp(k, look, -34.0F);
			low = Mth.lerp(k, low, 16.0F);
		} else if (whim == 3) {
			look += 360.0F * step(1.0F, 3.4F, w);
		} else if (whim == 4) {
			float k = Motion.bell(1.0F, 1.7F, 6.0F, 7.0F, w);
			low = Mth.lerp(k, low, -34.0F);
			look = Mth.lerp(k, look, 24.0F * Mth.sin(t * 0.8F));
		}

		if (this.is("open", "count")) {
			// To and fro between what lies in there and who is to admire it.
			low = Mth.lerp(this.heed > 0.3F ? Mth.clamp(0.5F + 0.9F * Mth.sin(t * 1.1F), 0.0F, 1.0F) : 1.0F, low, 36.0F);
		} else if (works) {
			look = Mth.lerp(0.85F, look, -14.0F + 9.0F * Mth.sin(t * 1.3F));
			low = Mth.lerp(0.8F, low, 12.0F + 5.0F * Mth.sin(t * 2.1F));
		} else if (this.is("think")) {
			look += 16.0F * Mth.sin(t * 0.7F);
			low -= 10.0F;
			tilt += 7.0F * Mth.sin(t * 0.5F);
		} else if (this.is("shakehead")) {
			look += 26.0F * Mth.sin(t * 7.5F) * Motion.bell(0.0F, 0.2F, 1.6F, 2.2F, this.age % 3.4F);
		} else if (plays) {
			look += 24.0F * Mth.sin(t * 3.4F);
			tilt += 6.0F * Mth.sin(t * 6.8F);
		} else if (this.is("dance") && Mth.floor(t / 4.0F) % 3 == 0) {
			look += t * 220.0F % 360.0F;
		}

		// Speaking and hearing: small turns and tilts, as if words had places.
		int word = Mth.floor(t * 2.6F);
		float soft = step(0.0F, 0.45F, t * 2.6F - word);
		look += this.voice * 7.0F * Mth.lerp(soft, this.hash(word - 1, 51) * 2.0F - 1.0F, this.hash(word, 51) * 2.0F - 1.0F);
		tilt += this.voice * 4.0F * Mth.lerp(soft, this.hash(word - 1, 52) * 2.0F - 1.0F, this.hash(word, 52) * 2.0F - 1.0F);
		int thought = Mth.floor(t / 3.1F);
		tilt += this.heed * (1.0F - this.voice) * 7.0F * Mth.lerp(step(0.0F, 0.14F, t / 3.1F - thought), this.hash(thought - 1, 53) * 2.0F - 1.0F, this.hash(thought, 53) * 2.0F - 1.0F);

		if (loaded) {
			look = 0.0F;
			tilt = 0.0F;
		}

		// The body rocks on the wheels' axle: back when he drives off, ahead when he brakes; and to look up at people.
		float up = Mth.clamp(-low - 14.0F, 0.0F, 26.0F);
		float lean = -Mth.clamp(this.push * 1.5F, -11.0F, 11.0F) - up * 0.42F * whole - this.heed * (4.0F + up * 0.5F);
		float goal = 0.0F;

		if (this.is("nod")) {
			goal += 9.0F * Math.max(0.0F, Mth.sin(t * 7.0F)) * Motion.bell(0.0F, 0.1F, 1.3F, 1.7F, this.age % 3.0F);
		}

		if (this.voice > 0.01F) {
			goal += this.voice * 5.0F * Math.max(0.0F, Mth.sin(t * 5.2F + 2.0F * Mth.sin(t * 1.3F)));
		}

		if (plays) {
			goal += 7.0F * Mth.sin(t * 6.8F);
		}

		if (works) {
			goal += 5.0F;
		}

		if (this.is("push", "haul")) {
			goal += 11.0F;
		}

		if (loaded) {
			lean *= 0.1F;
			goal *= 0.2F;
		}

		goal += loaded ? 0.0F : this.flap * 4.0F;
		this.nod = ease(this.nod, goal, dt * 16.0F);
		this.rock = ease(this.rock, this.bump * 13.0F * Mth.sin(t * 24.0F) + (whim == 2 ? 6.0F * Mth.sin(t * 46.0F) * Motion.bell(1.0F, 1.15F, 1.7F, 2.2F, w) : 0.0F), dt * 40.0F);
		float jolt = Mth.clamp(speed * 0.0024F, 0.0F, 0.006F) * (Mth.sin(this.rolled * 31.0F) + Mth.sin(this.rolled * 19.0F + 1.0F));
		this.sunk = ease(this.sunk, this.is("cower") ? 1.0F : Math.max(this.asleep, this.broken), dt * 5.0F);

		float swivel = 0.0F;

		if (whim == 5) {
			swivel = 13.0F * Mth.sin(w * 3.4F) * Motion.bell(1.0F, 1.6F, 4.4F, 5.2F, w);
		} else if (plays && !this.is("laugh")) {
			swivel = 15.0F * Mth.sin(t * 3.4F);
		}

		this.root();
		this.yaw(0, swivel);
		this.place(BODY, 0.0F, jolt, 0.0F);
		this.pitch(BODY, lean + this.nod + (this.broken > 0.01F ? this.broken * 17.0F : 0.0F) - this.sunk * 4.0F * (1.0F - this.broken));
		this.roll(BODY, Mth.clamp(this.turning * speed * 0.011F, -7.0F, 7.0F) + this.rock + this.broken * 6.0F);
		this.place(DOME, 0.0F, -0.03F * this.sunk, 0.0F);
		this.roll(DOME, tilt);
		this.yaw(DOME, look * (1.0F - 0.8F * this.asleep));

		// The eye reaches up and down a little by itself, the rest is the body's.
		this.place(EYE, 0.0F, 0.0F, 0.012F * this.heed - 0.02F * this.sunk);
		this.pitch(EYE, Mth.clamp(low + lean * -0.4F, -30.0F, 30.0F) + 10.0F * this.asleep);
		float want = this.is("cower") ? 0.12F : this.asleep > 0.3F ? 0.0F : afraid ? 1.25F : works ? 0.55F : this.is("think") ? 0.62F : plays ? 0.72F : 0.9F + 0.22F * this.heed;
		float beat = t * 0.31F + this.hash(3, 3) * 5.0F;
		float blink = beat - Mth.floor(beat);
		boolean twice = this.hash(Mth.floor(beat), 61) > 0.7F;
		float shut = blink < 0.05F || twice && blink > 0.085F && blink < 0.135F ? 0.0F : 1.0F;
		this.lid = ease(this.lid, want * (this.asleep > 0.3F ? 1.0F : shut), dt * 26.0F);
		this.place(LID_T);
		this.pitch(LID_T, -62.0F * this.lid + 4.0F);
		this.place(LID_B);
		this.pitch(LID_B, 58.0F * Math.min(1.15F, this.lid + 0.1F) - 4.0F);

		// The dish listens: to whoever speaks, else to the sky.
		this.place(DISH);
		int sky = this.turnOf(5.3F);
		float from = this.hash(sky - 1, 71) * 250.0F - 125.0F;
		float to = this.hash(sky, 71) * 250.0F - 125.0F;
		float ear = Mth.lerp(step(0.0F, 1.1F, this.sinceTurn(5.3F)), from, to);
		this.yaw(DISH, Mth.lerp(this.heed, ear, -80.0F) * (1.0F - this.asleep) + (this.is("lookout", "think") ? 30.0F * Mth.sin(t * 2.0F) : 0.0F));

		// The aerial is a spring.
		float gx = -this.push * 2.6F - this.nod * 0.6F;
		float gz = Mth.clamp(this.turning * 0.06F, -12.0F, 12.0F) - this.rock * 1.2F;
		this.whipVx += ((gx - this.whipX) * 130.0F - this.whipVx * 4.2F) * dt;
		this.whipVz += ((gz - this.whipZ) * 130.0F - this.whipVz * 4.2F) * dt;
		this.whipX = Mth.clamp(this.whipX + this.whipVx * dt, -34.0F, 34.0F);
		this.whipZ = Mth.clamp(this.whipZ + this.whipVz * dt, -34.0F, 34.0F);

		for (int bone = WHIP; bone <= WHIP_3; bone++) {
			this.place(bone);
			this.pitch(bone, this.whipX * 0.5F + (bone == WHIP ? loaded ? -28.0F : -7.0F : -2.0F) + 0.7F * Mth.sin(t * 1.9F));
			this.roll(bone, this.whipZ * 0.5F + (bone == WHIP ? -4.0F : 0.0F));
		}

		this.place(FLAP);
		this.pitch(FLAP, 97.0F * this.flap + (this.flap > 0.9F ? 1.5F * Mth.sin(t * 30.0F) * Math.max(0.0F, this.flap - 0.97F) : 0.0F));
		this.fan = (this.fan + dt * (160.0F + 420.0F * Math.min(1.0F, speed * 0.4F + (works ? 0.7F : 0.0F))) * (1.0F - this.asleep) * (1.0F - this.broken)) % 360.0F;
		this.place(FAN);
		this.roll(FAN, this.fan);
		this.place(CAP);
		this.pitch(CAP, -(10.0F + 16.0F * Math.min(1.0F, speed * 0.5F) * (0.6F + 0.4F * Mth.sin(t * 23.0F)) + 5.0F * Mth.sin(t * 9.0F) * Math.max(0.0F, Mth.sin(t * 0.7F))) * (1.0F - this.asleep));
		this.arm(works, waves, points, whim, w);

		// The wheels.
		this.place(WHEEL_R);
		this.wheel(WHEEL_R, 0.155F, -0.345F, swivel);
		this.place(WHEEL_L);
		this.wheel(WHEEL_L, 0.155F, 0.345F, swivel);
		// (The small one trails behind wherever he goes.)
		float vx = this.aside + this.turning * Mth.DEG_TO_RAD * -0.2F;
		float vz = this.ahead;

		if (vx * vx + vz * vz > 0.01F) {
			float aim = (float) Math.toDegrees(Math.atan2(vx, vz));
			this.fork += Mth.wrapDegrees(aim - this.fork) * Math.min(1.0F, dt * 6.0F);
		}

		this.place(FORK);
		this.yaw(FORK, this.fork);
		this.place(CASTER);
		this.pitch(CASTER, (Math.abs(this.rolled) + Math.abs(this.turned) * 0.004F) / 0.065F * Mth.RAD_TO_DEG % 360.0F);
		this.place(LAMP);
		this.pitch(LAMP, 21.0F - lean - this.nod);

		// The lamp breathes; when he speaks it speaks too.
		float breath = 0.4F + 0.32F * Mth.sin(t * 1.15F);
		float beep = this.hash(Mth.floor(t * 7.0F), 81) > 0.42F ? 1.0F : 0.12F;
		float light = Mth.lerp(this.voice, plays ? 0.5F + 0.5F * Mth.sin(t * 6.8F) : breath, beep);
		this.glow = ease(this.glow, light * (1.0F - this.asleep * 0.8F) * (1.0F - this.broken), dt * 20.0F);
	}

	/** The wheels turn when he swivels on the spot, too. */
	private void wheel(int bone, float r, float left, float swivel) {
		this.wheel(bone, r, left);
		this.pitch(bone, -left * swivel * Mth.DEG_TO_RAD / r * Mth.RAD_TO_DEG);
	}

	/** The arm at his right front corner: folded up, or out to whatever is before him. */
	private void arm(boolean works, boolean waves, boolean points, int whim, float w) {
		float t = this.t;
		float dt = this.dt;
		boolean out = works || waves || points || whim == 1 && w > 1.0F && w < 5.4F;
		this.arm = ease(this.arm, out ? 1.0F : 0.0F, dt * 5.5F);
		float up = waves ? 118.0F : points ? 78.0F : works ? 62.0F + 11.0F * Mth.sin(t * 2.3F) : 58.0F;
		float side = works ? 8.0F * Mth.sin(t * 1.7F) + 8.0F : waves ? -80.0F + 34.0F * Mth.sin(t * 8.0F) : 0.0F;
		this.reachUp = ease(this.reachUp, up, dt * 9.0F);
		this.reachSide = ease(this.reachSide, side, dt * 12.0F);
		// (Unfolding: first the upper arm goes out, then the lower one.)
		float first = step(0.0F, 0.6F, this.arm);
		float second = step(0.3F, 1.0F, this.arm);
		this.place(ARM_1);
		this.yaw(ARM_1, first * (this.reachSide * 0.6F));
		this.pitch(ARM_1, -Mth.lerp(first, 4.0F, this.reachUp));
		this.place(ARM_2);
		this.pitch(ARM_2, -Mth.lerp(second, 168.0F, works ? 34.0F - 14.0F * Mth.sin(t * 2.3F + 1.0F) : points ? 12.0F : waves ? 20.0F : 52.0F));
		this.place(CLAW);
		this.pitch(CLAW, -Mth.lerp(second, 0.0F, works ? 14.0F : 0.0F));
		this.yaw(CLAW, second * (works ? 50.0F * Mth.sin(t * 3.1F) : whim == 1 ? 90.0F * step(2.0F, 3.0F, w) - 90.0F * step(3.6F, 4.6F, w) : 0.0F));
		float bite = whim == 1 ? 14.0F + 14.0F * Mth.sin(w * 9.0F) : works ? 6.0F + 6.0F * Mth.sin(t * 6.0F) : waves ? 30.0F : points ? 2.0F : 8.0F;
		this.grip = ease(this.grip, out ? bite : 6.0F, dt * 14.0F);
		this.place(FINGER_A);
		this.pitch(FINGER_A, -this.grip);
		this.place(FINGER_B);
		this.pitch(FINGER_B, this.grip);
	}

	// --- Light --------------------------------------------------------------------------------------------------------

	@Override
	protected void lights(MeshBuilder b, ActorView a, float[] w) {
		if (this.glow > 0.04F) {
			Sparks.cone(b, w, LAMP * N, 0.075F, 0.03F, 0.17F, 0.62F, LAMP_LIGHT, 0.34F * this.glow);
			this.pool(b, w, 0.0F, 0.62F, 0.34F, alpha(0.42F * this.glow, LAMP_LIGHT));
		}

		if (this.asleep < 0.6F && this.broken < 0.6F) {
			float[] e = this.point(w, EYE, 0.04, 0.855, 0.25);
			Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, e[0], e[1], e[2], 0.1F, 0.0F, alpha(0.34F * Mth.clamp(this.lid, 0.0F, 1.0F), BLUE));
		}

		if (this.is("weld", "repair") && this.arm > 0.9F) {
			this.sparks(b, w, CLAW, this.is("weld") ? 0.75F : 0.3F, 0x9FD4FF, -0.183, 0.13, 0.183);
		}

		if (this.broken > 0.7F) {
			this.smoke(b, w, BODY, 0.0F, 0.75F, 0.0F, 0x4A4C50, 0.42F);
		}
	}

	// --- What he looks like --------------------------------------------------------------------------------------------

	private static FigureModel make() {
		Tailor t = FRAME.tailor();
		frame(t);
		front(t);
		sides(t);
		back(t);
		dome(t);
		eye(t);
		arms(t);
		wheels(t);
		return t.done();
	}

	/** The frame under the plates, the skirt below it, the collar above. */
	private static void frame(Tailor t) {
		t.all().solid().on(BODY).white().cloth(DroidsTiles.V7_FRAME, 0.42F);
		// (Its front has a hole: there his box is.)
		int from = t.quads();
		prism(t, 0.212, 0.19, 0.07, 0.245, 0.212, 0.19, 0.07, 0.69, false, false);
		t.drop(from, 1);
		t.free(v(-0.142, 0.69, 0.19), v(-0.142, 0.458, 0.19), v(0.142, 0.458, 0.19), v(0.142, 0.69, 0.19));
		t.free(v(0.068, 0.458, 0.19), v(0.068, 0.245, 0.19), v(0.142, 0.245, 0.19), v(0.142, 0.458, 0.19));
		t.tile(DroidsTiles.V7_COPPER);
		prism(t, 0.165, 0.145, 0.05, 0.185, 0.228, 0.206, 0.076, 0.25, false, true);
		prism(t, 0.228, 0.206, 0.076, 0.25, 0.228, 0.206, 0.076, 0.262, true, false);
		prism(t, 0.228, 0.206, 0.076, 0.685, 0.228, 0.206, 0.076, 0.7, false, true);
		prism(t, 0.228, 0.206, 0.076, 0.7, 0.175, 0.17, 0.066, 0.737, true, false);
		// From far off he is a cream box.
		t.far().tile(DroidsTiles.V7_PLATE);
		prism(t, 0.222, 0.2, 0.074, 0.262, 0.222, 0.2, 0.074, 0.685, false, false);
		t.all();
	}

	private static void front(Tailor t) {
		t.on(BODY).mid().solid().white();
		// A row of lamps in a deep frame under the collar.
		t.tint(0x1A1C20).plain().sheet(-0.136, 0.612, 0.136, 0.678, 0.1925, true, false);
		t.white().part(DroidsTiles.V7_COPPER, 0.0F, 0.0F, 1.0F, 0.2F).box(-0.142, 0.67, 0.19, 0.142, 0.683, 0.214, Tailor.ALL).box(-0.142, 0.602, 0.19, 0.142, 0.614, 0.214, Tailor.ALL);
		t.part(DroidsTiles.V7_COPPER, 0.0F, 0.0F, 0.2F, 1.0F).box(-0.142, 0.614, 0.19, -0.13, 0.67, 0.214).box(0.13, 0.614, 0.19, 0.142, 0.67, 0.214);
		int[] lamps = {0xFF6A48, 0xFFC04A, 0x8FE8A0, 0x7FC4FF, 0xF4F0E0};

		for (int i = 0; i < 5; i++) {
			double x = -0.1 + i * 0.05;
			double r = i == 1 ? 0.017 : 0.012;
			t.near().tint(DARK).tile(PeopleTiles.METAL);
			barrel(t, x, 0.642, 0.19, 0.203, r * 1.5, r * 1.35, 6, false, false);
			t.mid().tint(0x35302C).plain().sheet(x - r, 0.642 - r, x + r, 0.642 + r, 0.2, true, false);
			t.glow(i % 2 == 0 ? InteriorScene.ANIM_BLINK : InteriorScene.ANIM_PULSE).when(FigureModel.EXTRA_1).tintAlpha(0xF0000000 | lamps[i]).tile(Folk2Tiles.EYE_GLOW).sheet(x - r * 1.5, 0.642 - r * 1.5, x + r * 1.5, 0.642 + r * 1.5, 0.2055, true, false)
					.solid().when(FigureModel.ALWAYS);
		}

		// The plate with his name; the loudspeaker beside it, whose slots shine while he speaks.
		t.white().tile(DroidsTiles.V7_MARK);
		panel(t, -0.142, 0.466, 0.012, 0.596, 0.19, 0.018, 0.005);
		t.tile(DroidsTiles.V7_GRILLE);
		panel(t, 0.022, 0.466, 0.142, 0.596, 0.19, 0.014, 0.003);
		t.glow(InteriorScene.ANIM_FLICKER).when(FigureModel.SPEAKS).tintAlpha(0xB0FFC878).plain();

		for (int i = 0; i < 3; i++) {
			double y = 0.493 + i * 0.032;
			t.sheet(0.036, y, 0.128, y + 0.0055, 0.2055, true, false);
		}

		t.solid().when(FigureModel.ALWAYS).white();
		// His box: a real hole, lined, with a shelf of treasures and a small light.
		t.near();
		double x0 = -0.136;
		double x1 = 0.062;
		double y0 = 0.272;
		double y1 = 0.452;
		double z0 = 0.085;
		double z1 = 0.192;
		t.tint(0xA08A74).tile(PeopleTiles.PLATE);
		t.free(v(x0, y1, z0), v(x0, y0, z0), v(x1, y0, z0), v(x1, y1, z0));
		t.tint(0x7C6A58).free(v(x0, y1, z1), v(x0, y0, z1), v(x0, y0, z0), v(x0, y1, z0)).free(v(x1, y1, z0), v(x1, y0, z0), v(x1, y0, z1), v(x1, y1, z1));
		t.tint(0x8E7A66).free(v(x0, y0, z0), v(x0, y0, z1), v(x1, y0, z1), v(x1, y0, z0));
		t.tint(0x5C5048).free(v(x0, y1, z1), v(x0, y1, z0), v(x1, y1, z0), v(x1, y1, z1));
		t.white().tile(DroidsTiles.V7_COPPER).box(-0.142, y1, 0.19, 0.068, y1 + 0.008, 0.2).box(-0.142, 0.262, 0.19, 0.068, y0, 0.2).box(-0.142, y0, 0.19, x0, y1, 0.2).box(x1, y0, 0.19, 0.068, y1, 0.2);
		treasures(t, y0);
		t.notNear().tint(0x4A3C32).plain().sheet(-0.142, 0.262, 0.068, 0.458, 0.1905, true, false);
		// The door before it.
		t.mid().on(FLAP).white().tile(DroidsTiles.V7_DOOR);
		int from = t.quads();
		t.box(-0.138, 0.268, 0.203, 0.064, 0.456, 0.213, Tailor.FRONT);
		t.part(DroidsTiles.V7_COPPER, 0.0F, 0.0F, 1.0F, 0.1F).box(-0.138, 0.268, 0.203, 0.064, 0.456, 0.213, Tailor.SIDES & ~Tailor.FRONT & ~Tailor.BACK | Tailor.TOP | Tailor.BOTTOM);
		t.tint(0xB08464).tile(DroidsTiles.V7_COPPER).box(-0.138, 0.268, 0.203, 0.064, 0.456, 0.213, Tailor.BACK);
		t.near().tint(STEEL).tile(PeopleTiles.METAL).bar(-0.075, 0.42, 0.226, 0.001, 0.42, 0.226, 0.0055).box(-0.079, 0.412, 0.212, -0.069, 0.428, 0.23).box(-0.005, 0.412, 0.212, 0.005, 0.428, 0.23);
		t.on(BODY).tint(DARK);
		drum(t, -0.13, -0.07, 0.267, 0.206, 0.0085, 0.0085, 6, true, true);
		drum(t, -0.004, 0.056, 0.267, 0.206, 0.0085, 0.0085, 6, true, true);

		// Beside it: a gauge, a valve wheel, a cable that goes in below.
		t.near().tint(0xB08050).tile(PeopleTiles.METAL);
		barrel(t, 0.106, 0.418, 0.19, 0.21, 0.036, 0.034, 8, false, false);
		t.mid().white().tile(DroidsTiles.DIAL).sheet(0.078, 0.39, 0.134, 0.446, 0.2075, true, false);
		t.near().tint(0xA03A2C).tile(PeopleTiles.METAL);
		barrel(t, 0.106, 0.342, 0.206, 0.214, 0.024, 0.024, 8, true, true);
		t.tint(STEEL).bar(0.106, 0.342, 0.19, 0.106, 0.342, 0.222, 0.006);
		t.tint(0x4A5C70).tile(DroidsTiles.HOSE);
		hose(t, 0.088, 0.31, 0.196, 0.08, 0.27, 0.235, 0.12, 0.27, 0.196, 0.0085, 4);
		t.tint(0xA8503A);
		hose(t, 0.126, 0.375, 0.196, 0.15, 0.33, 0.24, 0.128, 0.285, 0.196, 0.0075, 4);

		// His lamp, low at the front, in a guard.
		t.mid().on(LAMP).tint(0x8A5638).tile(PeopleTiles.METAL);
		barrel(t, 0.0, 0.2, 0.17, 0.235, 0.03, 0.043, 8, false, false);
		t.near().tint(0x504840);
		barrel(t, 0.0, 0.2, 0.235, 0.262, 0.049, 0.047, 8, false, false);
		t.mid().tint(0x2A241E).plain().sheet(-0.042, 0.158, 0.042, 0.242, 0.236, true, false);
		t.glow(0).when(FigureModel.EXTRA_1).tintAlpha(0xFFFFE2B0).tile(Folk2Tiles.EYE_GLOW).sheet(-0.04, 0.16, 0.04, 0.24, 0.244, true, false).solid().when(FigureModel.ALWAYS);
		t.near().tint(DARK).tile(PeopleTiles.METAL).bar(0.0, 0.155, 0.262, 0.0, 0.245, 0.262, 0.0035).bar(-0.045, 0.2, 0.262, 0.045, 0.2, 0.262, 0.0035);
		t.on(BODY).white();
	}

	/** A screw, a button, a small shell and a sweet in its paper. */
	private static void treasures(Tailor t, double y) {
		t.near().tint(0xC8CCD0).tile(PeopleTiles.METAL).bar(-0.112, y, 0.15, -0.112, y + 0.045, 0.15, 0.006, 0.004);
		int from = t.quads();
		t.round(-0.112, y + 0.045, 0.15, 0.013, y + 0.054, 0.012, 6, true, true);
		t.tint(0x8A3A5C).round(-0.066, y + 0.004, 0.155, 0.02, y + 0.012, 0.02, 8, true, false).turn(from, 0, 0.0F, 0.0, 0.0, 0.0);
		t.tint(0x4A1C30).plain();

		for (int i = 0; i < 4; i++) {
			double x = -0.066 + (i % 2 == 0 ? -0.006 : 0.006);
			double z = 0.155 + (i < 2 ? -0.006 : 0.006);
			t.box(x - 0.0025, y + 0.0125, z - 0.0025, x + 0.0025, y + 0.0132, z + 0.0025, Tailor.TOP);
		}

		// The shell stands against the wall: a fan of ribs.
		for (int i = 0; i < 5; i++) {
			double a = Math.toRadians(-52 + i * 26);
			t.tint(i % 2 == 0 ? 0xF2D8C0 : 0xE0A890).bar(-0.02, y + 0.004, 0.125, -0.02 + Math.sin(a) * 0.034, y + 0.004 + Math.cos(a) * 0.034, 0.118, 0.004, 0.0075);
		}

		t.tint(0xE0503C).box(0.018, y + 0.002, 0.143, 0.04, y + 0.02, 0.161).tint(0xF4E8C8).box(0.0245, y + 0.0015, 0.1425, 0.0335, y + 0.0205, 0.1615);
		t.tint(0xF0A088).free(v(0.004, y + 0.022, 0.152), v(0.004, y + 0.0, 0.152), v(0.018, y + 0.009, 0.152), v(0.018, y + 0.013, 0.152)).free(v(0.04, y + 0.013, 0.152), v(0.04, y + 0.009, 0.152), v(0.054, y, 0.152), v(0.054, y + 0.022, 0.152));
		t.glow(InteriorScene.ANIM_PULSE).tintAlpha(0x60FFC070).tile(PeopleTiles.GLOW_SOFT).sheet(-0.12, y + 0.02, 0.05, y + 0.17, 0.088, true, false).solid().white();
	}

	private static void sides(Tailor t) {
		t.on(BODY).mid().solid().white();
		double hx = 0.212;
		double w = 0.115;
		int from = t.quads();
		// His left: a teal plate that was somebody else's above, a cream one with two covers below.
		t.tile(DroidsTiles.V7_PATCH);
		panel(t, -w, 0.482, w, 0.678, hx, 0.012, 0.006);
		t.tile(DroidsTiles.V7_PORT);
		panel(t, -w, 0.27, w, 0.47, hx, 0.014, 0.006);
		t.when(G_SOOT).part(DroidsTiles.V7_SOOT, 0.0F, 0.0F, 1.0F, 0.33F).sheet(-w + 0.004, 0.5, w - 0.004, 0.674, hx + 0.0135, true, false).part(DroidsTiles.V7_SOOT, 0.0F, 0.62F, 1.0F, 1.0F).sheet(-w + 0.004, 0.276, w - 0.01, 0.462, hx + 0.0155, true, false);
		t.when(FigureModel.ALWAYS).turn(from, 1, 90.0F, 0.0, 0.0, 0.0);
		// His right: a cream plate, and copper slats with something warm behind them.
		from = t.quads();
		t.tile(DroidsTiles.V7_PLATE);
		panel(t, -w, 0.482, w, 0.678, hx, 0.014, 0.006);
		t.tile(DroidsTiles.V7_COPPER).box(-w, 0.27, hx, -w + 0.02, 0.47, hx + 0.014).box(w - 0.02, 0.27, hx, w, 0.47, hx + 0.014);
		t.tint(0x1C1614).plain().sheet(-w + 0.02, 0.272, w - 0.02, 0.468, hx + 0.001, true, false);
		t.glow(InteriorScene.ANIM_SLOW).when(FigureModel.EXTRA_1).tintAlpha(0x70FF7A3C).tile(PeopleTiles.GLOW_SOFT).sheet(-w, 0.27, w, 0.47, hx + 0.002, true, false).solid().when(FigureModel.ALWAYS).white().tile(DroidsTiles.V7_COPPER);

		for (int i = 0; i < 6; i++) {
			double y = 0.282 + i * 0.031;
			t.free(v(-w + 0.02, y + 0.021, hx + 0.002), v(-w + 0.02, y, hx + 0.016), v(w - 0.02, y, hx + 0.016), v(w - 0.02, y + 0.021, hx + 0.002));
		}

		t.turn(from, 1, -90.0F, 0.0, 0.0, 0.0);

		// The corners: cables run down in the open one at his left front, copper covers those behind.
		double d = (0.212 + 0.19 - 0.07) / Math.sqrt(2.0);
		from = t.quads();
		t.near().tile(DroidsTiles.HOSE);
		int[] colours = {0xB04A34, 0xC89A44, 0x4A7894};

		for (int i = 0; i < 3; i++) {
			double x = -0.024 + i * 0.024;
			t.tint(colours[i]);
			hose(t, x, 0.68, d + 0.004, x + 0.012 * (i - 1), 0.47 + 0.05 * i, d + 0.035, x * 0.7, 0.27, d + 0.004, 0.009, 5);
		}

		t.tint(STEEL).tile(PeopleTiles.METAL).box(-0.046, 0.56, d - 0.01, 0.046, 0.578, d + 0.031).box(-0.046, 0.36, d - 0.01, 0.046, 0.378, d + 0.028);
		t.turn(from, 1, 45.0F + 1.5F, 0.0, 0.0, 0.0);
		from = t.quads();
		t.white().tile(DroidsTiles.V7_COPPER);
		panel(t, -0.044, 0.27, 0.044, 0.678, d, 0.014, 0.005);
		t.turn(from, 1, 133.5F, 0.0, 0.0, 0.0);
		// The bearings the wheels' legs hang on.
		t.all().tint(0x55504C).tile(PeopleTiles.METAL);
		drum(t, 0.2, 0.262, 0.56, 0.0, 0.078, 0.07, 10, false, false);
		drum(t, -0.262, -0.2, 0.56, 0.0, 0.07, 0.078, 10, false, false);
	}

	private static void back(Tailor t) {
		t.on(BODY).mid().solid();
		int from = t.quads();
		double z = 0.19;
		// (Written as a front, then turned round: its x is his other way.)
		// A battery with a bar of light that says how full it is.
		t.tint(0x5A544E).tile(DroidsTiles.HATCH).box(0.0, 0.27, z - 0.01, 0.135, 0.42, z + 0.055);
		t.tint(0xC8A24A).tile(PeopleTiles.METAL).box(-0.004, 0.292, z - 0.004, 0.139, 0.306, z + 0.06).box(-0.004, 0.384, z - 0.004, 0.139, 0.398, z + 0.06);
		t.near().tint(0x1A1C1E).plain().sheet(0.02, 0.33, 0.115, 0.36, z + 0.0565, true, false);

		for (int i = 0; i < 6; i++) {
			t.glow(i == 5 ? InteriorScene.ANIM_BLINK : 0).when(FigureModel.EXTRA_1).tintAlpha(i < 2 ? 0xE0FFB04A : 0xE08FE8A0).plain().sheet(0.024 + i * 0.015, 0.335, 0.034 + i * 0.015, 0.355, z + 0.058, true, false).solid().when(FigureModel.ALWAYS);
		}

		// Two hoses from it up into the collar.
		t.near().tint(0x3C3A3A).tile(DroidsTiles.HOSE);
		hose(t, 0.035, 0.415, z + 0.035, 0.03, 0.56, z + 0.1, 0.055, 0.7, z + 0.004, 0.013, 6);
		t.tint(0xA8503A);
		hose(t, 0.105, 0.415, z + 0.035, 0.13, 0.55, z + 0.075, 0.1, 0.7, z + 0.004, 0.011, 6);
		// The fan's ring and its guard.
		t.white().tile(DroidsTiles.V7_COPPER);
		barrel(t, -0.062, 0.56, z - 0.002, z + 0.026, 0.082, 0.082, 10, false, false);
		barrel(t, -0.062, 0.56, z + 0.026, z + 0.028, 0.082, 0.066, 10, false, false);
		t.tint(0x141414).tile(Folk2Tiles.EYE_GLOW).plain();
		barrel(t, -0.062, 0.56, z - 0.001, z + 0.001, 0.07, 0.07, 10, true, false);
		t.near().tint(STEEL).tile(PeopleTiles.METAL).bar(-0.062, 0.488, z + 0.03, -0.062, 0.632, z + 0.03, 0.004).bar(-0.134, 0.56, z + 0.03, 0.01, 0.56, z + 0.03, 0.004);
		// Below it a small cover, a socket, a warning.
		t.white().tile(DroidsTiles.HAZARD);
		panel(t, -0.138, 0.272, -0.016, 0.31, z, 0.008, 0.003);
		t.mid().tint(0xB8B2A4).tile(DroidsTiles.HATCH);
		panel(t, -0.138, 0.322, -0.016, 0.452, z, 0.012, 0.004);
		// The rail one can pull him by.
		t.near().tint(0x8A5638).tile(PeopleTiles.METAL).bar(-0.12, 0.664, z + 0.05, 0.12, 0.664, z + 0.05, 0.0095).bar(-0.12, 0.664, z - 0.004, -0.12, 0.664, z + 0.05, 0.008).bar(0.12, 0.664, z - 0.004, 0.12, 0.664, z + 0.05, 0.008);
		t.turn(from, 1, 180.0F, 0.0, 0.0, 0.0);
		// The fan.
		t.near().on(FAN).tint(0x8E9296).tile(PeopleTiles.METAL);

		for (int i = 0; i < 5; i++) {
			from = t.quads();
			t.free(v(0.047, 0.62, -0.203), v(0.056, 0.57, -0.203), v(0.068, 0.57, -0.211), v(0.077, 0.62, -0.211)).free(v(0.077, 0.62, -0.211), v(0.068, 0.57, -0.211), v(0.056, 0.57, -0.203), v(0.047, 0.62, -0.203)).turn(from, 2, i * 72.0F, 0.062, 0.56, 0.0);
		}

		from = t.quads();
		t.tint(0xB0683C).round(0.062, 0.0, 0.56, 0.016, 0.016, 0.012, 6, true, false).turn(from, 0, -90.0F, 0.0, 0.0, 0.0).move(from, 0.0, 0.0, -0.203);
		// The small stack at his right behind, its flap clattering.
		t.mid().on(BODY).tint(0x6A5248).tile(PeopleTiles.METAL).round(-0.165, 0.4, -0.165, 0.028, 0.74, 0.028, 8, false, true);
		t.tint(0x4A3C36).round(-0.165, 0.74, -0.165, 0.028, 0.81, 0.036, 8, false, false);
		t.tint(0x141210).plain().round(-0.165, 0.8, -0.165, 0.03, 0.801, 0.03, 8, true, false);
		t.near().white().tile(DroidsTiles.V7_COPPER).round(-0.165, 0.46, -0.165, 0.034, 0.482, 0.034, 8, true, true).round(-0.165, 0.64, -0.165, 0.034, 0.662, 0.034, 8, true, true);
		t.mid().on(CAP).tint(0x8A6A54).tile(PeopleTiles.METAL).round(-0.165, 0.812, -0.165, 0.038, 0.819, 0.036, 8, true, true);
		t.white();
	}

	/** One of the dome's eight faces, between two heights. */
	private static void facet(Tailor t, int i, double r0, double y0, double r1, double y1) {
		double a = Math.PI * 2.0 * (i - 0.5) / 8.0;
		double c = Math.PI * 2.0 * (i + 0.5) / 8.0;
		t.free(v(Math.sin(a) * r1, y1, Math.cos(a) * r1), v(Math.sin(a) * r0, y0, Math.cos(a) * r0), v(Math.sin(c) * r0, y0, Math.cos(c) * r0), v(Math.sin(c) * r1, y1, Math.cos(c) * r1));
	}

	private static void dome(Tailor t) {
		t.all().solid().on(DOME).tint(0x2A2626).plain().round(0.0, 0.7, 0.0, 0.15, 0.745, 0.15, 8, false, false);
		t.white().part(DroidsTiles.V7_COPPER, 0.0F, 0.0F, 1.0F, 0.25F).round(0.0, 0.744, 0.0, 0.2, 0.772, 0.2, 8, true, true);

		for (int i = 0; i < 8; i++) {
			// (0 looks ahead, 2 to his left.)
			t.all().white().tile(i % 2 == 0 ? DroidsTiles.V7_DOME : i == 3 ? DroidsTiles.V7_DOME_B : DroidsTiles.V7_PLATE).mirror(i == 5 || i == 6);
			facet(t, i, 0.19, 0.772, 0.183, 0.862);
			t.part(DroidsTiles.V7_PLATE, 0.0F, 0.0F, 1.0F, 0.6F);
			facet(t, i, 0.183, 0.868, 0.118, 0.94);
			t.mirror(false);
			t.mid().part(DroidsTiles.V7_COPPER, 0.0F, 0.4F, 1.0F, 0.5F);
			facet(t, i, 0.189, 0.86, 0.189, 0.87);
			t.near();
			t.free(v(Math.sin(Math.PI * (i - 0.5) / 4.0) * 0.18, 0.87, Math.cos(Math.PI * (i - 0.5) / 4.0) * 0.18), v(Math.sin(Math.PI * (i - 0.5) / 4.0) * 0.189, 0.87, Math.cos(Math.PI * (i - 0.5) / 4.0) * 0.189),
					v(Math.sin(Math.PI * (i + 0.5) / 4.0) * 0.189, 0.87, Math.cos(Math.PI * (i + 0.5) / 4.0) * 0.189), v(Math.sin(Math.PI * (i + 0.5) / 4.0) * 0.18, 0.87, Math.cos(Math.PI * (i + 0.5) / 4.0) * 0.18));
		}

		// The cap with a lamp under wire.
		t.all().tile(DroidsTiles.V7_COPPER).round(0.0, 0.94, 0.0, 0.122, 0.956, 0.08, 8, true, false);
		t.near().tint(DARK).tile(PeopleTiles.METAL).round(0.0, 0.956, 0.0, 0.036, 0.966, 0.034, 8, true, false);
		t.mid().tint(0x7A4A20).plain().round(0.0, 0.966, 0.0, 0.024, 0.992, 0.015, 6, true, false);
		t.glow(InteriorScene.ANIM_PULSE).when(FigureModel.EXTRA_1).tintAlpha(0xD0FFA83C).round(0.0, 0.966, 0.0, 0.0255, 0.994, 0.0165, 6, true, false).solid().when(FigureModel.ALWAYS);
		t.near().tint(STEEL).tile(PeopleTiles.METAL).bar(-0.031, 0.964, 0.0, 0.0, 1.0, 0.0, 0.0026).bar(0.031, 0.964, 0.0, 0.0, 1.0, 0.0, 0.0026).bar(0.0, 0.964, -0.031, 0.0, 1.0, 0.0, 0.0026).bar(0.0, 0.964, 0.031, 0.0, 1.0, 0.0, 0.0026);
		// A small amber sensor beside the eye.
		t.near().tint(DARK).tile(PeopleTiles.METAL);
		barrel(t, -0.045, 0.818, 0.165, 0.192, 0.021, 0.019, 6, false, false);
		t.mid().tint(0x20140C).plain().sheet(-0.062, 0.801, -0.028, 0.835, 0.184, true, false);
		t.glow(InteriorScene.ANIM_BLINK).when(FigureModel.EXTRA_1).tintAlpha(0xF0FFB04A).tile(Folk2Tiles.EYE_GLOW).sheet(-0.063, 0.8, -0.027, 0.836, 0.188, true, false).solid().when(FigureModel.ALWAYS);
		// The ear: a dish on a stalk at his left.
		t.mid().tint(0x6E6660).tile(PeopleTiles.METAL).bar(0.13, 0.9, -0.03, 0.205, 0.9, -0.03, 0.012, 0.009).box(0.2, 0.888, -0.044, 0.226, 0.91, -0.016);
		t.on(DISH).tint(STEEL).round(0.215, 0.905, -0.03, 0.012, 0.94, 0.01, 6, false, false).box(0.203, 0.936, -0.041, 0.227, 0.974, -0.0145);
		int from = t.quads();
		t.tint(0xD8CDB4).tile(DroidsTiles.SHELL);
		barrel(t, 0.215, 0.955, -0.012, 0.016, 0.022, 0.066, 10, false, false);
		from = t.quads();
		// (Its inside.)
		t.near();
		t.tint(0xA89478);
		barrel(t, 0.215, 0.955, -0.008, 0.016, 0.018, 0.062, 10, false, false);
		t.flip(from);
		t.tint(0x5C544C).tile(PeopleTiles.METAL);
		barrel(t, 0.215, 0.955, -0.016, -0.008, 0.02, 0.02, 6, true, true);
		t.near().tint(0xB0683C).bar(0.215, 0.955, -0.006, 0.215, 0.955, 0.042, 0.0045, 0.0035).glow(InteriorScene.ANIM_BLINK).when(FigureModel.EXTRA_1).tintAlpha(0xFF8FE8A0).plain().box(0.209, 0.949, 0.042, 0.221, 0.961, 0.053).solid().when(FigureModel.ALWAYS);
		// The aerial with its strip of cloth.
		t.mid().on(DOME).tint(DARK).tile(PeopleTiles.METAL).round(-0.1, 0.895, -0.09, 0.022, 0.935, 0.016, 6, true, false);
		t.on(WHIP).tint(0x8E8A84).tile(DroidsTiles.HOSE).round(-0.1, 0.93, -0.09, 0.0095, 0.99, 0.008, 6, false, false).tint(STEEL).tile(PeopleTiles.METAL).bar(-0.1, 0.99, -0.09, -0.1, 1.062, -0.09, 0.0045);
		t.on(WHIP_2).bar(-0.1, 1.058, -0.09, -0.1, 1.192, -0.09, 0.0042, 0.0036);
		t.on(WHIP_3).bar(-0.1, 1.188, -0.09, -0.1, 1.315, -0.09, 0.0036, 0.003);
		t.tint(0x5A1C14).plain().box(-0.108, 1.31, -0.098, -0.092, 1.33, -0.082).glow(InteriorScene.ANIM_BLINK).when(FigureModel.EXTRA_1).tintAlpha(0xF0FF5038).box(-0.1095, 1.3085, -0.0995, -0.0905, 1.3315, -0.0805).solid().when(FigureModel.ALWAYS);
		t.on(WHIP_2).tint(0xC23A30).tile(PeopleTiles.CANVAS).box(-0.109, 1.1, -0.099, -0.091, 1.118, -0.081).near().tile(PeopleTiles.RAGGED);
		t.free(v(-0.1, 1.116, -0.098), v(-0.1, 1.04, -0.108), v(-0.1, 1.034, -0.19), v(-0.1, 1.1, -0.175)).free(v(-0.1, 1.1, -0.175), v(-0.1, 1.034, -0.19), v(-0.1, 1.04, -0.108), v(-0.1, 1.116, -0.098));

		// What the story has left on him.
		t.mid().on(DOME).white().when(G_DRAWING).tile(DroidsTiles.V7_DRAWING);
		from = t.quads();
		t.free(v(-0.052, 0.862, 0.1785), v(-0.054, 0.765, 0.196), v(0.05, 0.762, 0.198), v(0.052, 0.86, 0.1785)).turn(from, 1, -45.0F, 0.0, 0.0, 0.0);
		t.when(G_SOOT).part(DroidsTiles.V7_SOOT, 0.0F, 0.0F, 1.0F, 0.34F);

		for (int i = 2; i <= 3; i++) {
			facet(t, i, 0.1915, 0.775, 0.1845, 0.859);
			facet(t, i, 0.1845, 0.872, 0.1195, 0.936);
		}

		t.when(FigureModel.ALWAYS).all().white();
	}

	private static void eye(Tailor t) {
		double x = 0.04;
		double y = 0.855;
		double z = 0.185;
		// The socket in the dome, the barrel in it, the glass.
		t.all().solid().on(DOME).white().tile(DroidsTiles.V7_COPPER);
		barrel(t, x, y, 0.12, 0.172, 0.082, 0.078, 10, true, false);
		t.on(EYE).tint(0x4A4440).tile(PeopleTiles.METAL);
		barrel(t, x, y, 0.13, 0.225, 0.062, 0.062, 10, false, false);
		t.white().tile(DroidsTiles.V7_COPPER).mid();
		barrel(t, x, y, 0.212, 0.236, 0.069, 0.0665, 10, false, false);
		// (Its rim is a ring one looks into.)
		t.near();
		int from = t.quads();
		t.tint(0x3A3028).tile(PeopleTiles.METAL);
		barrel(t, x, y, 0.216, 0.236, 0.056, 0.0665, 10, false, false);
		t.flip(from);
		t.all().white().tile(DroidsTiles.V7_EYE).sheet(x - 0.055, y - 0.055, x + 0.055, y + 0.055, 0.2165, true, false);
		t.glow(InteriorScene.ANIM_SHIMMER).when(FigureModel.EXTRA_1).tintAlpha(0x907FC4FF).tile(Folk2Tiles.EYE_GLOW).sheet(x - 0.04, y - 0.04, x + 0.04, y + 0.04, 0.2185, true, false);
		t.tintAlpha(0xFFEAF6FF).plain().sheet(x - 0.028, y + 0.014, x - 0.012, y + 0.03, 0.22, true, false).solid().when(FigureModel.ALWAYS);
		// The pivots of the lids.
		t.near().tint(0x6A625C).tile(PeopleTiles.METAL);
		drum(t, x + 0.066, x + 0.088, y, z, 0.02, 0.018, 8, true, true);
		drum(t, x - 0.088, x - 0.066, y, z, 0.018, 0.02, 8, true, true);
		lid(t, LID_T, x, y, z, 1.0);
		lid(t, LID_B, x, y, z, -1.0);
		t.all().white();
	}

	/** A visor that turns about the eye's cross axis; written shut: from the eye's middle up (or down) to seventy degrees. */
	private static void lid(Tailor t, int bone, double x, double y, double z, double up) {
		double r = 0.084;
		double half = 0.073;
		int parts = 4;
		double[] ys = new double[parts + 1];
		double[] zs = new double[parts + 1];

		for (int i = 0; i <= parts; i++) {
			double a = Math.toRadians(-1.0 + i * 71.0 / parts);
			ys[i] = y + up * Math.sin(a) * r;
			zs[i] = z + Math.cos(a) * r;
		}

		t.on(bone).all();

		for (int i = 0; i < parts; i++) {
			float v0 = (float) i / parts;
			t.white().part(DroidsTiles.V7_COPPER, 0.0F, 1.0F - v0 - 1.0F / parts, 1.0F, 1.0F - v0);
			float[] a = v(x - half, ys[i + 1], zs[i + 1]);
			float[] b = v(x - half, ys[i], zs[i]);
			float[] c = v(x + half, ys[i], zs[i]);
			float[] d = v(x + half, ys[i + 1], zs[i + 1]);

			if (up > 0.0) {
				t.free(a, b, c, d).tint(0x6A4430).free(d, c, b, a);
			} else {
				t.free(d, c, b, a).tint(0x6A4430).free(a, b, c, d);
			}
		}

		// Its cheeks.
		t.near().tint(0xE8B48C).tile(DroidsTiles.V7_COPPER);

		for (int side = -1; side <= 1; side += 2) {
			double s = x + side * (half + 0.0015);

			for (int i = 0; i < parts; i += 2) {
				float[] a = v(s, y, z);
				float[] b = v(s, ys[i], zs[i]);
				float[] c = v(s, ys[i + 1], zs[i + 1]);
				float[] d = v(s, ys[Math.min(parts, i + 2)], zs[Math.min(parts, i + 2)]);
				t.free(a, b, c, d).free(d, c, b, a);
			}
		}
	}

	private static void arms(Tailor t) {
		double x = -0.183;
		double z = 0.183;
		t.mid().solid().on(BODY).tint(0x55504C).tile(PeopleTiles.METAL).bar(-0.15, 0.63, 0.15, x, 0.63, z, 0.026, 0.022);
		t.on(ARM_1).white().tile(DroidsTiles.V7_COPPER);
		drum(t, x - 0.024, x + 0.024, 0.63, z, 0.026, 0.026, 8, true, true);
		t.tint(0xD8CDB4).tile(DroidsTiles.SHELL).block(x - 0.017, 0.44, z - 0.015, x + 0.017, 0.612, z + 0.015, 0.0, 0.0, 0.004, 0.003, Tailor.ALL);
		t.near().tint(STEEL).tile(PeopleTiles.METAL).bar(x - 0.023, 0.6, z, x - 0.023, 0.46, z, 0.0055).tint(DARK).bar(x - 0.023, 0.54, z, x - 0.023, 0.45, z, 0.008);
		t.mid().on(ARM_2).tint(DARK).tile(PeopleTiles.METAL);
		drum(t, x - 0.022, x + 0.022, 0.43, z, 0.02, 0.02, 8, true, true);
		t.tint(STEEL).bar(x, 0.42, z, x, 0.26, z, 0.012, 0.01).near().tint(0xB0683C).tile(DroidsTiles.HOSE);
		hose(t, x + 0.012, 0.41, z + 0.012, x + 0.03, 0.34, z + 0.03, x + 0.008, 0.27, z + 0.01, 0.0055, 4);
		t.mid().on(CLAW).tint(0x8A5638).tile(PeopleTiles.METAL).round(x, 0.205, z, 0.018, 0.25, 0.022, 8, true, true);
		t.on(FINGER_A).tint(0xB8BABC).bar(x, 0.21, z + 0.012, x, 0.172, z + 0.026, 0.0075, 0.007).bar(x, 0.174, z + 0.026, x, 0.136, z + 0.006, 0.007, 0.004);
		t.on(FINGER_B).bar(x, 0.21, z - 0.012, x, 0.172, z - 0.026, 0.0075, 0.007).bar(x, 0.174, z - 0.026, x, 0.136, z - 0.006, 0.007, 0.004);
		t.white();
	}

	private static void wheels(Tailor t) {
		for (int side = -1; side <= 1; side += 2) {
			double s = side;
			int wheel = side < 0 ? WHEEL_R : WHEEL_L;
			// The leg: two rails from the bearing down to the axle, a damper between them.
			t.all().solid().on(0).tint(0x5A5450).tile(PeopleTiles.METAL);
			box(t, s, 0.258, 0.12, -0.05, 0.292, 0.5, -0.026);
			box(t, s, 0.258, 0.12, 0.026, 0.292, 0.5, 0.05);
			t.near();
			drum(t, Math.min(s * 0.25, s * 0.306), Math.max(s * 0.25, s * 0.306), 0.155, 0.0, 0.052, 0.052, 8, true, true);
			t.near().tint(0xC8CACC).bar(s * 0.275, 0.2, 0.0, s * 0.275, 0.34, 0.0, 0.008).tint(0xB0683C).tile(DroidsTiles.HOSE).round(s * 0.275, 0.21, 0.0, 0.017, 0.33, 0.017, 6, false, false);
			// The cover over it, cream, with a copper head; it hangs over the wheel.
			t.all().white().tile(DroidsTiles.V7_PLATE).block(s * 0.25, 0.334, -0.1, s * 0.372, 0.6, 0.1, 0.008, 0.022, 0.0, 0.0, Tailor.ALL);
			t.mid().tile(DroidsTiles.V7_COPPER).block(s * 0.254, 0.6, -0.08, s * 0.368, 0.638, 0.08, 0.02, 0.03, 0.0, 0.0, Tailor.ALL & ~Tailor.BOTTOM);
			t.near().part(DroidsTiles.V7_COPPER, 0.0F, 0.0F, 1.0F, 0.3F);
			drum(t, Math.min(s * 0.371, s * 0.38), Math.max(s * 0.371, s * 0.38), 0.555, 0.0, side > 0 ? 0.04 : 0.034, side > 0 ? 0.034 : 0.04, 8, side > 0, side < 0);
			t.tint(DARK).tile(PeopleTiles.METAL);
			drum(t, Math.min(s * 0.379, s * 0.385), Math.max(s * 0.379, s * 0.385), 0.555, 0.0, 0.012, 0.012, 6, side > 0, side < 0);
			// On the outside: at his right a hatch, at his left a second-hand plate.
			int from = t.quads();
			t.mid().white().tile(side < 0 ? DroidsTiles.HATCH : DroidsTiles.V7_PATCH).tint(side < 0 ? 0xE4DCC8 : 0xFFFFFF);
			panel(t, -0.068, 0.378, 0.068, 0.5, 0.3715, 0.007, 0.003);

			if (side > 0) {
				t.white().when(G_SOOT).tile(DroidsTiles.V7_SOOT).sheet(-0.094, 0.366, 0.094, 0.545, 0.3795, true, false).when(FigureModel.ALWAYS);
			}

			t.turn(from, 1, side * 90.0F, 0.0, 0.0, 0.0);
			// The mudguard: a bent sheet over the wheel, with stripes in front.
			t.mid();
			double[] angles = {-78.0, -46.0, -16.0, 16.0, 46.0, 78.0};

			for (int i = 0; i < 5; i++) {
				if (i == 2) {
					// (Here the cover is.)
					continue;
				}

				double a0 = Math.toRadians(angles[i]);
				double a1 = Math.toRadians(angles[i + 1]);
				double r = 0.183;
				double x0 = Math.min(s * 0.298, s * 0.392);
				double x1 = Math.max(s * 0.298, s * 0.392);
				double ya = 0.155 + Math.cos(a0) * r;
				double za = Math.sin(a0) * r;
				double yb = 0.155 + Math.cos(a1) * r;
				double zb = Math.sin(a1) * r;
				t.white().tile(i == 4 ? DroidsTiles.HAZARD : DroidsTiles.V7_COPPER);
				t.free(v(x0, ya, za), v(x0, yb, zb), v(x1, yb, zb), v(x1, ya, za));
				t.tint(0x6A5040).tile(PeopleTiles.METAL).free(v(x1, ya - 0.004, za), v(x1, yb - 0.004, zb), v(x0, yb - 0.004, zb), v(x0, ya - 0.004, za));
			}

			// The wheel.
			t.on(wheel).all().white().tile(DroidsTiles.V7_TIRE);
			drum(t, Math.min(s * 0.315, s * 0.375), Math.max(s * 0.315, s * 0.375), 0.155, 0.0, 0.155, 0.155, 14, false, false);
			from = t.quads();
			t.tile(DroidsTiles.V7_HUB).sheet(-0.154, 0.001, 0.154, 0.309, 0.367, true, false).turn(from, 1, side * 90.0F, 0.0, 0.0, 0.0);
			from = t.quads();
			t.mid().tint(0x9A9A9A).sheet(-0.154, 0.001, 0.154, 0.309, -0.322, true, false).turn(from, 1, side * -90.0F, 0.0, 0.0, 0.0);
			t.near().white().tile(DroidsTiles.V7_COPPER);
			drum(t, Math.min(s * 0.366, s * 0.384), Math.max(s * 0.366, s * 0.384), 0.155, 0.0, side > 0 ? 0.04 : 0.028, side > 0 ? 0.028 : 0.04, 8, side > 0, side < 0);
		}

		// The one behind, on its fork.
		t.mid().solid().on(0).tint(DARK).tile(PeopleTiles.METAL).box(-0.05, 0.165, -0.2, 0.05, 0.19, -0.1);
		t.on(FORK).tint(0x7A726C).round(0.0, 0.142, -0.16, 0.024, 0.168, 0.024, 8, false, true).bar(-0.034, 0.142, -0.165, -0.034, 0.065, -0.215, 0.009).bar(0.034, 0.142, -0.165, 0.034, 0.065, -0.215, 0.009).box(-0.043, 0.132, -0.178, 0.043, 0.148, -0.145);
		t.all().on(CASTER).tint(0x6A6662).tile(DroidsTiles.V7_TIRE);
		drum(t, -0.022, 0.022, 0.065, -0.215, 0.065, 0.065, 10, false, false);

		for (int side = -1; side <= 1; side += 2) {
			int from = t.quads();
			t.white().mid().tile(DroidsTiles.V7_HUB).sheet(-0.0645, -0.0645, 0.0645, 0.0645, 0.0205, true, false).turn(from, 1, side * 90.0F, 0.0, 0.0, 0.0).move(from, 0.0, 0.065, -0.215);
		}

		t.all().white();
	}

	private static void box(Tailor t, double s, double x0, double y0, double z0, double x1, double y1, double z1) {
		t.box(Math.min(s * x0, s * x1), y0, z0, Math.max(s * x0, s * x1), y1, z1);
	}
}
