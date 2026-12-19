package com.phiro.sabercraft.gametest.video.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;

import com.phiro.sabercraft.gametest.video.SoundLog;

/** Logs the sounds of a clip (see {@link SoundLog}). */
@Mixin(SoundEngine.class)
abstract class SoundEngineVideoMixin {
	@Inject(method = "play", at = @At("RETURN"))
	private void sabercraftVideo$played(SoundInstance instance, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
		if (cir.getReturnValue() != SoundEngine.PlayResult.NOT_STARTED) {
			SoundLog.played(instance, false);
		}
	}

	@Inject(method = "stop(Lnet/minecraft/client/resources/sounds/SoundInstance;)V", at = @At("HEAD"))
	private void sabercraftVideo$stopped(SoundInstance instance, CallbackInfo ci) {
		SoundLog.stopped(instance);
	}

	@Inject(method = "tickInGameSound", at = @At("TAIL"))
	private void sabercraftVideo$ticked(CallbackInfo ci) {
		SoundLog.ticked((SoundEngine) (Object) this);
	}
}
