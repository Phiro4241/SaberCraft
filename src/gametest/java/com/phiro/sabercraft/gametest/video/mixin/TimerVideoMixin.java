package com.phiro.sabercraft.gametest.video.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.DeltaTracker;

import com.phiro.sabercraft.gametest.video.Video;

/** Under the video clock a frame ticks exactly every third frame (60 fps) or every frame. */
@Mixin(DeltaTracker.Timer.class)
abstract class TimerVideoMixin {
	@Shadow
	private float deltaTicks;
	@Shadow
	private float deltaTickResidual;
	@Shadow
	private long lastMs;

	@Inject(method = "advanceGameTime", at = @At("HEAD"), cancellable = true)
	private void sabercraftVideo$advance(long currentMs, CallbackInfoReturnable<Integer> cir) {
		if (Video.clockOn()) {
			this.lastMs = currentMs;
			this.deltaTicks = Video.deltaTicks();
			this.deltaTickResidual = Video.partialThisFrame();
			cir.setReturnValue(Video.ticksThisFrame());
		}
	}
}
