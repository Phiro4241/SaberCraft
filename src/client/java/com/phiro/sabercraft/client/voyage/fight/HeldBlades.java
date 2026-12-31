package com.phiro.sabercraft.client.voyage.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.combat.ThirdPersonPose;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.planet.Shine;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageEffects;
import com.phiro.sabercraft.voyage.fight.Blades;

/**
 * Phase 34: the client's part of {@link Blades}. The hands are where the poses put them; the blade
 * in each is turned round its grip until it goes through the one point both share, so they touch
 * whichever hand the player uses and however the two have come to stand. The touch itself (sound,
 * sparks, light) comes from here too, in the very frame in which the blades are there.
 */
public final class HeldBlades {
	/** The dim moments of a blade that dies (from, to: ticks). */
	private static final float[][] DIM = {{2.0F, 4.0F}, {7.0F, 8.0F}, {10.0F, 13.0F}, {16.0F, 17.0F}, {19.0F, 23.0F}};
	private static final Vector3f BASE = new Vector3f();
	private static final Vector3f WAY = new Vector3f(0.0F, 1.0F, 0.0F);

	private static Vec3 point = Vec3.ZERO;
	private static Vec3 before = Vec3.ZERO;
	private static int age = -1;
	private static float closed;
	private static float closedBefore;
	private static int dead = -1;
	/** The space round the grip in which the player's blade was turned last, while it is being drawn. */
	private static @Nullable Matrix4f grip;
	private static boolean known;

	private HeldBlades() {
	}

	static void tick(Minecraft client) {
		boolean here = client.level != null && client.player != null && VoyageClient.active();
		boolean on = here && VoyageClient.count(Blades.LOCK) != 0;
		dead = !here || VoyageClient.count(Blades.DEAD) == 0 ? -1 : dead + 1;
		before = point;
		closedBefore = closed;

		if (!on) {
			age = -1;
			closed = Math.max(0.0F, closed - 0.25F);
			return;
		}

		Vec3 told = new Vec3(VoyageClient.count(Blades.LOCK + ".x") / 100.0, VoyageClient.count(Blades.LOCK + ".y") / 100.0, VoyageClient.count(Blades.LOCK + ".z") / 100.0);

		if (age++ < 0) {
			point = told;
			before = told;
			known = false;
		}

		point = point.add(told.subtract(point).scale(0.2));
		float t = Math.min(1.0F, (age + 1) / (float) Blades.CLOSE);
		closed = t * t;

		if (age == Blades.CLOSE - 1) {
			touches(true);
		} else if (age >= Blades.CLOSE && dead < 0) {
			if (age % 14 == 0) {
				touches(false);
			} else if (age % 3 == 0) {
				VoyageEffects.show("sparks", point, 0.16);
			}
		}
	}

	private static void touches(boolean first) {
		if (first) {
			FightFx.sound("story.blade_lock", 1.2F, 1.0F, point);
			VoyageEffects.show("sparks", point, 0.8);
			VoyageEffects.show("glow", point, 0.9);
			VoyageEffects.shake(0.5F, 7);
		} else {
			FightFx.sound("saber.clash", 0.35F, 0.62F, point);
			VoyageEffects.show("sparks", point, 0.4);
			VoyageEffects.shake(0.12F, 4);
		}
	}

	/** How near the blades are to the point they share (0: each as it is held, 1: there). */
	public static float closed(float partial) {
		return Mth.lerp(partial, closedBefore, closed);
	}

	private static Vec3 shared(float partial) {
		Vec3 at = before.lerp(point, partial);

		if (age < Blades.CLOSE) {
			return at;
		}

		// Two who press against each other are never quite still.
		float t = age + partial;
		return at.add(Mth.sin(t * 1.9F) * 0.007, Mth.sin(t * 2.7F + 1.0F) * 0.009, Mth.sin(t * 0.31F) * 0.035 + Mth.sin(t * 2.3F) * 0.005);
	}

	/** Whether the player's own blade is out of their hands' doing just now. */
	public static boolean holds() {
		return closed > 0.0F || closedBefore > 0.0F;
	}

	/** The body behind it: both hands on the hilt, a step apart, the weight on the front foot. */
	public static ThirdPersonPose lean(ThirdPersonPose pose, float partial) {
		ThirdPersonPose held = ThirdPersonPose.rest();
		set(held.mainArm, -80.0F, -24.0F, 0.0F);
		set(held.offArm, -78.0F, 44.0F, 0.0F);
		held.offArmWeight = 1.0F;
		held.body[0] = 4.0F;
		held.body[1] = -6.0F;
		set(held.item, 0.0F, 0.0F, 38.0F);
		set(held.mainLeg, 24.0F, 0.0F, 6.0F);
		set(held.offLeg, -26.0F, 0.0F, -5.0F);
		held.legWeight = 1.0F;
		held.lean = 9.0F + Mth.sin((age + partial) * 0.31F) * 2.0F;
		held.crouch = 0.05F;
		return pose.copy().lerpTo(held, closed(partial));
	}

	static void set(float[] angles, float x, float y, float z) {
		angles[0] = x;
		angles[1] = y;
		angles[2] = z;
	}

	/**
	 * Turns the player's saber round its grip (the origin of the space given): from the way the pose
	 * has it to the way in which the blade goes through the shared point.
	 */
	public static void turn(PoseStack pose, Quaternionf held, float partial) {
		Quaternionf turn = new Quaternionf(held);
		float share = closed(partial);

		if (known && share > 0.0F) {
			Vec3 camera = Minecraft.getInstance().gameRenderer.mainCamera().position();
			Vec3 to = shared(partial).subtract(camera);
			Vector3f goal = new Matrix4f(pose.last().pose()).invert().transformPosition((float) to.x, (float) to.y, (float) to.z, new Vector3f());
			Quaternionf aimed = new Quaternionf(held);

			// (The blade does not begin in the grip itself: a few steps, and it is there.)
			for (int i = 0; i < 5; i++) {
				Vector3f want = new Vector3f(goal).sub(aimed.transform(new Vector3f(BASE)));

				if (want.lengthSquared() > 1.0E-6F) {
					aimed.premul(new Quaternionf().rotationTo(aimed.transform(new Vector3f(WAY)), want.normalize()));
				}
			}

			turn.slerp(aimed, share);
		}

		pose.mulPose(turn);
		grip = new Matrix4f(pose.last().pose());
	}

	/** The blade is drawn now, from the origin of this space upwards: where it is, seen from the grip. */
	public static void drawn(PoseStack pose) {
		Matrix4f from = grip;

		if (from == null) {
			return;
		}

		grip = null;
		Matrix4f in = from.invert().mul(pose.last().pose());
		in.transformPosition(0.0F, 0.0F, 0.0F, BASE);
		in.transformDirection(0.0F, 1.0F, 0.0F, WAY).normalize();
		known = true;
	}

	/**
	 * The same for a ring saber in the space of whoever holds it: the ring turns in the fist until
	 * one of its blades goes through the point. {@code out}: how far its middle lies out of the fist.
	 */
	public static void ring(MeshBuilder b, Vec3 origin, float[] fist, float[] grip, float[] blade, float out, float partial) {
		float share = closed(partial);

		if (share <= 0.0F) {
			return;
		}

		Vec3 at = shared(partial);
		Vector3f way = b.toLocal(new Vector3f((float) (at.x - origin.x), (float) (at.y - origin.y), (float) (at.z - origin.z))).sub(fist[0], fist[1], fist[2]);
		float far = way.length();

		if (far > out * 1.5F) {
			Vector3f to = new Vector3f(way).div(far);
			Vector3f axis = new Vector3f(grip[0], grip[1], grip[2]).normalize();
			axis.sub(new Vector3f(to).mul(axis.dot(to)));

			if (axis.lengthSquared() < 1.0E-4F) {
				axis.set(blade[0], blade[1], blade[2]);
				axis.sub(new Vector3f(to).mul(axis.dot(to)));
			}

			// The blades run across the grip, from a middle that lies in front of the fist.
			float sin = out / far;
			axis.normalize().mul(Mth.sqrt(1.0F - sin * sin)).add(new Vector3f(to).mul(sin));
			Vector3f along = new Vector3f(way).sub(new Vector3f(axis).mul(out)).normalize();
			Vector3f held = new Vector3f(blade[0], blade[1], blade[2]).normalize();

			if (held.dot(along) < 0.0F) {
				held.negate();
			}

			Vector3f a = new Vector3f(grip[0], grip[1], grip[2]).normalize().lerp(axis, share).normalize();
			held.lerp(along, share).normalize();
			grip[0] = a.x;
			grip[1] = a.y;
			grip[2] = a.z;
			blade[0] = held.x;
			blade[1] = held.y;
			blade[2] = held.z;
		}

		if (age >= Blades.CLOSE - 1 && dead < 8) {
			Shine.here(at, 0xFFF2D0, 5.0, 0.7 + 0.35 * Mth.sin((age + partial) * 2.1F) * Mth.sin((age + partial) * 0.9F));
		}
	}

	// --- Blades that go out ------------------------------------------------------------------------------

	/** How long a blade in a film still is (1: as ever, 0: out). */
	public static float length(float partial) {
		return dead < 0 ? 1.0F : Mth.clamp((Blades.DIES - dead - partial) / 6.0F, 0.0F, 1.0F);
	}

	/** Whether it is dim just now, while it goes out. */
	public static boolean dim() {
		for (float[] when : DIM) {
			if (dead >= when[0] && dead <= when[1]) {
				return true;
			}
		}

		return false;
	}

	/** Whether nothing is left of it. */
	public static boolean dead() {
		return dead >= Blades.DIES;
	}
}
