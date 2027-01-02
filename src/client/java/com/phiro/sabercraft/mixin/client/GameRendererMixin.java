package com.phiro.sabercraft.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;

import com.phiro.sabercraft.client.combat.CombatConfig;
import com.phiro.sabercraft.client.combat.SaberCombat;
import com.phiro.sabercraft.client.planet.OsmaraAir;
import com.phiro.sabercraft.client.story.StoryClient;

/**
 * First person: lets the camera follow rolls and landings a little, by dipping the eyes and
 * tilting the view. Added where vanilla tilts the view when the player is hurt, which applies to
 * both the world and the held items, so the saber moves with the view.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	private static final float[] SABERCRAFT$CAMERA = new float[3];

	/** Phase 34: the painter of the planet's air has to know with what exactly the world is drawn. */
	@ModifyArg(method = "renderLevel", at = @At(value = "INVOKE", ordinal = 0,
			target = "Lnet/minecraft/client/renderer/ProjectionMatrixBuffer;getBuffer(Lorg/joml/Matrix4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"))
	private Matrix4f sabercraft$projection(Matrix4f projection) {
		OsmaraAir.projection(projection);
		com.phiro.sabercraft.client.voyage.flight.SpaceSky.projection(projection);
		return projection;
	}

	@Inject(method = "bobHurt", at = @At("RETURN"))
	private void sabercraft$cameraMotion(CameraRenderState cameraState, PoseStack poseStack, CallbackInfo ci) {
		Minecraft client = Minecraft.getInstance();
		float strength = CombatConfig.get().cameraMotion;

		if (client.player == null || strength <= 0.0F || !client.options.getCameraType().isFirstPerson()
				|| client.getCameraEntity() != client.player) {
			return;
		}

		float[] camera = SABERCRAFT$CAMERA;

		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);

		if (SaberCombat.camera(client.player, partial, camera)) {
			poseStack.translate(0.0F, camera[0] * strength, 0.0F);
			poseStack.mulPose(Axis.ZP.rotationDegrees(camera[2] * strength));
			poseStack.mulPose(Axis.XP.rotationDegrees(camera[1] * strength));
		}

		// Phase 23: the jolt of a story fight (a hit, a clash, the blade lock).
		if (StoryClient.camera(partial, camera)) {
			poseStack.translate(0.0F, camera[0] * strength, 0.0F);
			poseStack.mulPose(Axis.ZP.rotationDegrees(camera[2] * strength));
			poseStack.mulPose(Axis.XP.rotationDegrees(camera[1] * strength));
		}
	}
}
