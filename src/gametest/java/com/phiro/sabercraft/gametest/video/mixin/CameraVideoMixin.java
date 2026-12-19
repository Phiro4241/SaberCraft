package com.phiro.sabercraft.gametest.video.mixin;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.gametest.video.Video;

/** A video camera path, when one is set, places the camera (after everything else did). */
@Mixin(value = Camera.class, priority = 2000)
abstract class CameraVideoMixin {
	@Shadow
	private boolean detached;
	@Shadow
	@Final
	private Quaternionf rotation;
	@Shadow
	@Final
	private Vector3f forwards;
	@Shadow
	@Final
	private Vector3f up;
	@Shadow
	@Final
	private Vector3f left;

	@Shadow
	protected abstract void setRotation(float yRot, float xRot);

	@Shadow
	protected abstract void setPosition(Vec3 position);

	@Inject(method = "alignWithEntity", at = @At("TAIL"))
	private void sabercraftVideo$path(float partialTicks, CallbackInfo ci) {
		Video.Pose pose = Video.cameraPose(partialTicks);

		if (pose == null) {
			return;
		}

		this.setRotation(pose.yaw(), pose.pitch());

		if (pose.roll() != 0.0F) {
			this.rotation.rotateZ((float) Math.toRadians(-pose.roll()));
			this.forwards.set(0.0F, 0.0F, -1.0F).rotate(this.rotation);
			this.up.set(0.0F, 1.0F, 0.0F).rotate(this.rotation);
			this.left.set(-1.0F, 0.0F, 0.0F).rotate(this.rotation);
		}

		this.setPosition(pose.position());
		this.detached = true;
	}

	@Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
	private void sabercraftVideo$fov(float partialTicks, CallbackInfoReturnable<Float> cir) {
		Video.Pose pose = Video.cameraPose(partialTicks);

		if (pose != null && pose.fov() > 0.0F) {
			cir.setReturnValue(pose.fov());
		} else if (Video.clockOn() && Video.fovOverride > 0.0F) {
			cir.setReturnValue(Video.fovOverride);
		}
	}
}
