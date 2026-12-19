package com.phiro.sabercraft.gametest.video.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;

import com.phiro.sabercraft.gametest.video.Video;

/** Each frame advances the video clock; each drawn frame of a clip is kept (see {@link Video}). */
@Mixin(Minecraft.class)
abstract class MinecraftVideoMixin {
	@Inject(method = "runTick", at = @At("HEAD"))
	private void sabercraftVideo$beginFrame(boolean advanceGameTime, CallbackInfo ci) {
		Video.beginFrame();
	}

	@Inject(method = "renderFrame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;render(Lnet/minecraft/client/DeltaTracker;Z)V", shift = At.Shift.AFTER))
	private void sabercraftVideo$capture(boolean advanceGameTime, CallbackInfo ci) {
		Video.captureFrame((Minecraft) (Object) this);
	}
}
