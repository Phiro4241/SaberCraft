package com.phiro.sabercraft.client.voyage.vehicle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;

/** Phase 34: how the player looks from outside while they ride: astride, leaning along, hands on the bar. */
public final class RiderPose {
	/** Pitch, roll, yaw of the vehicle, 1 = astride (0 = standing at the wheel, 2 = on a seat, hands on the knees, 3 = standing, an arm stretched out, 4 = hanging by one hand), degrees of the handlebar. */
	public static final RenderStateDataKey<float[]> POSTURE = RenderStateDataKey.create(() -> "sabercraft:riding");

	private RiderPose() {
	}

	/** While the figure is worked out for a frame. */
	public static void extract(AvatarRenderState state, float[] p) {
		float look = Mth.wrapDegrees(state.bodyRot + state.yRot - p[2]);
		state.bodyRot = p[2];
		// The head turns with the view, as far as a neck does.
		state.yRot = Mth.clamp(look, -70.0F, 70.0F);
		state.isPassenger = p[3] > 0.5F && p[3] < 2.5F || p[3] > 4.5F;
		state.isCrouching = false;
		state.walkAnimationSpeed = 0.0F;
		state.walkAnimationPos = 0.0F;
		state.attackTime = 0.0F;
		state.rightHandItemState.clear();
		state.leftHandItemState.clear();
	}

	/** How much lower one sits than one stands. */
	public static final float LOW = 0.64F;

	public static void lean(PoseStack pose, float[] p) {
		if (p[3] > 1.5F) {
			// On an edge the feet hang below it; on a seat the feet of the player are on top of it, and the hips have to be.
			pose.translate(0.0F, p[3] > 4.5F ? -0.6F : p[3] > 2.5F ? 0.0F : -LOW, 0.0F);
			return;
		}

		pose.mulPose(Axis.XP.rotationDegrees(-p[0]));
		pose.mulPose(Axis.ZP.rotationDegrees(-p[1]));
	}

	public static void pose(HumanoidModel<?> model, float[] p) {
		float turn = p[4] * Mth.DEG_TO_RAD;

		if (p[3] > 2.5F && p[3] < 4.5F) {
			// The one arm that holds what cannot be held; the other a little off the body.
			boolean hangs = p[3] > 3.5F;
			float shiver = Mth.sin(System.currentTimeMillis() * 0.045F) * 0.025F;
			model.rightArm.xRot = (hangs ? -3.0F : -1.72F) + shiver;
			model.rightArm.yRot = -0.08F;
			model.rightArm.zRot = hangs ? 0.10F : 0.05F + shiver;
			model.leftArm.xRot = hangs ? 0.10F : 0.30F;
			model.leftArm.yRot = 0.0F;
			model.leftArm.zRot = -0.34F;
			model.rightLeg.xRot = hangs ? 0.16F : 0.34F;
			model.leftLeg.xRot = hangs ? -0.10F : -0.30F;
			model.rightLeg.yRot = 0.0F;
			model.leftLeg.yRot = 0.0F;
			model.rightLeg.zRot = 0.04F;
			model.leftLeg.zRot = -0.04F;
			return;
		}

		if (p[3] > 4.5F) {
			model.rightLeg.xRot = -1.42F;
			model.leftLeg.xRot = -1.42F;
			model.rightLeg.yRot = 0.10F;
			model.leftLeg.yRot = -0.10F;
			model.rightLeg.zRot = 0.0F;
			model.leftLeg.zRot = 0.0F;
			model.rightArm.xRot = -0.72F;
			model.leftArm.xRot = -0.72F;
			model.rightArm.yRot = -0.12F;
			model.leftArm.yRot = 0.12F;
			model.rightArm.zRot = 0.03F;
			model.leftArm.zRot = -0.03F;
			return;
		}

		if (p[3] > 1.5F) {
			// On an edge: legs over it, hands beside, leaning back a little.
			model.rightLeg.xRot = -1.02F;
			model.leftLeg.xRot = -1.14F;
			model.rightLeg.yRot = 0.14F;
			model.leftLeg.yRot = -0.10F;
			model.rightLeg.zRot = 0.02F;
			model.leftLeg.zRot = -0.02F;
			model.rightArm.xRot = 0.34F;
			model.leftArm.xRot = -0.62F;
			model.rightArm.yRot = 0.0F;
			model.leftArm.yRot = 0.22F;
			model.rightArm.zRot = 0.20F;
			model.leftArm.zRot = -0.04F;
			return;
		}

		if (p[3] > 0.5F) {
			// Astride: bent forward over the bar, knees out, feet back.
			model.body.xRot = 0.32F;
			model.body.z += 0.0F;
			model.rightArm.xRot = -1.18F + turn * 0.55F;
			model.leftArm.xRot = -1.18F - turn * 0.55F;
			model.rightArm.yRot = 0.10F;
			model.leftArm.yRot = -0.10F;
			model.rightArm.zRot = 0.06F;
			model.leftArm.zRot = -0.06F;
			model.rightLeg.xRot = -0.92F;
			model.leftLeg.xRot = -0.92F;
			model.rightLeg.yRot = 0.42F;
			model.leftLeg.yRot = -0.42F;
			model.rightLeg.zRot = 0.10F;
			model.leftLeg.zRot = -0.10F;
		} else {
			// Standing at the wheel.
			model.rightArm.xRot = -1.05F + turn * 0.8F;
			model.leftArm.xRot = -1.05F - turn * 0.8F;
			model.rightArm.yRot = -0.18F;
			model.leftArm.yRot = 0.18F;
			model.rightArm.zRot = 0.0F;
			model.leftArm.zRot = 0.0F;
			model.rightLeg.xRot = 0.06F;
			model.leftLeg.xRot = -0.10F;
		}
	}
}
