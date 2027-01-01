package com.phiro.sabercraft.client.voyage.climb;

import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Holds.Hold;
import com.phiro.sabercraft.planet.Holds.Kind;

/**
 * Phase 34: the whole figure of somebody who climbs, for one frame: the body before the hold, the shoulders with the
 * hand that reaches, elbows and knees so that hands and feet are on their rungs.
 */
public final class ClimbPose {
	/** A part of the figure in its own measure (sixteenths, y down): where its joint is, how it is turned, how far its lower half is bent. */
	private static final class Joint {
		final Vector3f at = new Vector3f();
		final Quaternionf turn = new Quaternionf();
		float bend;
	}

	private static final float UNIT = 16.0F / 0.9375F;
	/** From the shoulder to the elbow, to the grip; from the hip to the knee, to the sole. */
	private static final float UPPER = 4.0F;
	private static final float FORE = 5.2F;
	private static final float THIGH = 6.0F;
	private static final float SHIN = 6.0F;
	/** Blocks: how far behind the head one's own eyes are. */
	private static final double EYES = 0.17;

	/** How much of it there is to see. */
	public final float shown;
	/** Which way the body is turned, and how far beside the player it is drawn. */
	public final float yaw;
	public final Vec3 offset;
	/** The same without any movement, for a view that is to stay calm. */
	public final Vec3 calm;
	/** Where the view of whoever climbs is while it moves with the body. */
	public final Vec3 view;
	/** How it moves with it: up (blocks), leaning (degrees). */
	public final float viewUp;
	public final float viewLean;
	/** How far below the eyes each hand is (blocks). */
	private final float[] below = new float[2];
	private final Joint body = new Joint();
	private final Joint[] limbs = {new Joint(), new Joint(), new Joint(), new Joint()};

	ClimbPose(Climber climber, float partial, Vec3 at, float bodyYaw, float size) {
		float time = climber.age - 1 + partial;
		float raw = Mth.lerp(partial, climber.shownBefore, climber.shown);
		this.shown = raw * raw * (3.0F - 2.0F * raw);
		Hold hold = climber.hold;
		Climber.Limb right = climber.limbs[Climber.RIGHT_HAND];
		Climber.Limb left = climber.limbs[Climber.LEFT_HAND];
		float loose = (float) hold.kind().loose;
		float pace = (float) Mth.clamp(Math.abs(climber.speed) / 0.1, 0.0, 1.0);
		// A pull: the body hangs a little lower while a hand is on its way, and comes up with the next grip.
		float reaching = Math.max(bow(right.way(time)), bow(left.way(time)));
		float breath = Mth.sin(time * 0.09F);
		float higher = (float) Mth.clamp((right.y(time) - left.y(time)) / (0.6 * size), -1.0, 1.0);
		float sway = higher * (0.022F + 0.03F * loose) + loose * 0.03F * Mth.sin(time * 0.21F) * (0.4F + 0.6F * pace);
		float dip = -0.05F * pace * reaching + 0.006F * breath * (1.0F - pace);
		float yaw = Mth.rotLerp(this.shown, bodyYaw, hold.yaw());
		Vec3 beside = climber.offset(at, size).add(-hold.rightX() * sway * size, dip * size, -hold.rightZ() * sway * size);
		this.yaw = yaw;
		this.offset = beside.scale(this.shown);
		// (One's own eyes stay a little further back than the head really is, so that there is something to see of the hands.)
		Vec3 back = new Vec3(-hold.aheadX() * EYES, 0.0, -hold.aheadZ() * EYES);
		this.calm = climber.offset(at, size).add(back).scale(this.shown);
		this.view = beside.add(back).scale(this.shown);
		this.viewUp = dip * 0.55F * this.shown;
		this.viewLean = higher * (0.9F + 0.9F * loose) * pace * this.shown;

		// The trunk: bent towards the hold, the shoulder up and forward on the side that reaches.
		float roll = higher * (0.12F + 0.05F * loose);
		float twist = -higher * 0.13F;
		float pitch = switch (hold.kind()) {
			case LADDER, BROAD -> 0.10F;
			case ROPE -> -0.05F;
			case NET -> 0.03F;
			case ROOTS -> 0.14F;
		} + 0.03F * reaching * pace + 0.01F * breath;
		Vector3f hips = new Vector3f(0.0F, 12.0F, 0.9F);
		this.body.turn.rotationZYX(roll, twist, pitch);
		Vector3f spine = this.body.turn.transform(new Vector3f(0.0F, 12.0F, 0.0F));
		this.body.at.set(hips).sub(spine);

		Vec3 from = at.add(this.offset);

		for (int i = 0; i < 2; i++) {
			Climber.Limb limb = climber.limbs[i];
			float sign = i == 0 ? -1.0F : 1.0F;
			Vector3f shoulder = this.body.turn.transform(new Vector3f(sign * 5.0F, 2.0F, 0.0F)).add(this.body.at);
			float arc = bow(limb.way(time));
			// A hand comes off towards the body, and lies down flat on an edge.
			double off = 0.02 + 0.13 * arc - (limb.ledge ? 0.16 : 0.0);
			Vector3f to = this.place(hold, limb.side(time) + sign * -0.03 * arc, limb.y(time) + (limb.ledge ? 0.06 : 0.0), off * size, from, size);
			float over = (shoulder.y - to.y) / 9.0F;
			this.below[i] = (float) (at.y + 1.62 * size - limb.y(time)) / size;
			// (The shoulder goes up with the arm.)
			shoulder.y -= 1.9F * Mth.clamp(over * 1.2F, 0.0F, 1.0F);
			// Reaching up the elbow points out and down; pushing down it goes back.
			Vector3f pole = new Vector3f(sign * 0.75F, 0.75F, 0.25F).lerp(new Vector3f(sign * 0.6F, -0.1F, 0.95F), Mth.clamp(0.5F - over * 1.4F, 0.0F, 1.0F));
			this.reach(this.limbs[i], shoulder, to, pole, UPPER, FORE, sign * 1.0F, true);
		}

		boolean wide = hold.kind().wide;

		for (int i = 2; i < 4; i++) {
			Climber.Limb limb = climber.limbs[i];
			float sign = i == 2 ? -1.0F : 1.0F;
			Vector3f hip = this.body.turn.transform(new Vector3f(sign * 1.9F, 0.0F, 0.0F)).add(hips);
			float arc = bow(limb.way(time));
			double off = 0.06 + 0.16 * arc;
			Vector3f to = this.place(hold, limb.side(time), limb.y(time) + 0.03, off * size, from, size);
			Vector3f pole = new Vector3f(sign * (wide ? 0.95F : 0.62F), -0.25F, -0.8F);
			this.reach(this.limbs[i], hip, to, pole, THIGH, SHIN, 0.0F, false);
		}
	}

	private static float bow(float way) {
		return Mth.sin(way * Mth.PI);
	}

	/** A place at the hold in the figure's measure. */
	private Vector3f place(Hold hold, double side, double y, double off, Vec3 from, float size) {
		double x = hold.x() + hold.rightX() * side - hold.aheadX() * off - from.x;
		double z = hold.z() + hold.rightZ() * side - hold.aheadZ() * off - from.z;
		double turn = Math.toRadians(this.yaw);
		double ahead = -x * Math.sin(turn) + z * Math.cos(turn);
		double right = -x * Math.cos(turn) - z * Math.sin(turn);
		float unit = UNIT / size;
		return new Vector3f((float) -right * unit, 24.016F - (float) (y - from.y) * unit, (float) -ahead * unit);
	}

	/** Turns and bends a limb so that its end is at {@code to}, or as near as it reaches; its joint points to {@code pole}. */
	private void reach(Joint joint, Vector3f from, Vector3f to, Vector3f pole, float first, float second, float middle, boolean arm) {
		joint.at.set(from);
		Matrix3f frame = new Matrix3f();
		Vector3f across = new Vector3f();

		// (The box of an arm is not in the middle of its shoulder: what is worked out is the line through its middle.)
		for (int turn = 0; turn < 2; turn++) {
			Vector3f way = new Vector3f(to).sub(from).sub(new Vector3f(across).mul(middle));
			float far = way.length();
			float most = first + second;
			float length = Mth.clamp(far, Math.abs(first - second) + 0.6F, most - 0.03F);
			way.normalize();
			Vector3f side = new Vector3f(pole).sub(new Vector3f(way).mul(pole.dot(way)));

			if (side.lengthSquared() < 1.0E-4F) {
				side.set(way.z, 0.0F, -way.x);
			}

			side.normalize();
			float cos = Mth.clamp((first * first + length * length - second * second) / (2.0F * first * length), -1.0F, 1.0F);
			float sin = Mth.sqrt(Math.max(0.0F, 1.0F - cos * cos));
			Vector3f down = new Vector3f(way).mul(cos).add(new Vector3f(side).mul(sin)).normalize();
			// The side the joint points to is the back of an elbow, the front of a knee.
			Vector3f back = new Vector3f(side).mul(cos).sub(new Vector3f(way).mul(sin)).normalize();

			if (!arm) {
				back.negate();
			}

			across.set(new Vector3f(down).cross(back)).normalize();
			frame.set(across, down, back);
			float inner = Mth.clamp((first * first + second * second - length * length) / (2.0F * first * second), -1.0F, 1.0F);
			float bend = Mth.PI - (float) Math.acos(inner);
			joint.bend = arm ? -bend : bend;
		}

		joint.turn.setFromNormalized(frame);
	}

	/** Puts a figure drawn with the game's own model into it. */
	public void apply(HumanoidModel<?> model) {
		put(model.body, this.body, this.shown);
		model.head.setPos(Mth.lerp(this.shown, model.head.x, this.body.at.x), Mth.lerp(this.shown, model.head.y, this.body.at.y), Mth.lerp(this.shown, model.head.z, this.body.at.z));
		ModelPart[] parts = {model.rightArm, model.leftArm, model.rightLeg, model.leftLeg};

		for (int i = 0; i < 4; i++) {
			put(parts[i], this.limbs[i], this.shown);
			this.bend(parts[i], i);
		}

		if (model instanceof PlayerModel player) {
			this.bend(player.rightSleeve, 0);
			this.bend(player.leftSleeve, 1);
			this.bend(player.rightPants, 2);
			this.bend(player.leftPants, 3);
		}
	}

	private void bend(ModelPart part, int limb) {
		Bent.bend(part, limb < 2 ? UPPER : THIGH, this.limbs[limb].bend * this.shown);
	}

	/** How far the knee of that leg is bent just now (radians). */
	public float knee(boolean left) {
		return this.limbs[left ? 3 : 2].bend * this.shown;
	}

	/** An arm by itself (0: right, 1: left), for the view through one's own eyes. */
	java.util.List<ModelPart.Cube> arm(int arm, java.util.List<ModelPart.Cube> straight) {
		return Bent.cubes(straight, UPPER, this.limbs[arm].bend * this.shown);
	}

	/** Hangs a part where that arm is; before and after a climb it comes from below, and one that pushes itself up from an edge stays down there. */
	void hang(ModelPart part, int arm) {
		part.setPos(arm == 0 ? -5.0F : 5.0F, 7.0F, 2.0F);
		part.setRotation(0.0F, 0.0F, 0.0F);
		put(part, this.limbs[arm], this.shown);
		part.y += 11.0F * Mth.clamp((this.below[arm] - 0.45F) / 0.4F, 0.0F, 1.0F);
	}

	private static void put(ModelPart part, Joint joint, float shown) {
		Quaternionf turn = new Quaternionf().rotationZYX(part.zRot, part.yRot, part.xRot).slerp(joint.turn, shown);
		Vector3f angles = new Matrix3f().rotation(turn).getEulerAnglesZYX(new Vector3f());
		part.setRotation(angles.x, angles.y, angles.z);
		part.setPos(Mth.lerp(shown, part.x, joint.at.x), Mth.lerp(shown, part.y, joint.at.y), Mth.lerp(shown, part.z, joint.at.z));
	}

	/** Whether this way of climbing gives under one's weight. */
	static boolean gives(Kind kind) {
		return kind.loose > 0.5;
	}
}
