package com.phiro.sabercraft.gametest.video.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.util.Util;

import com.phiro.sabercraft.client.story.FilmCamera;

/** The film camera's smoothing runs on the video clock too. */
@Mixin(FilmCamera.class)
abstract class FilmCameraVideoMixin {
	@Redirect(method = "place", at = @At(value = "INVOKE", target = "Ljava/lang/System;nanoTime()J"))
	private static long sabercraftVideo$now() {
		return Util.getNanos();
	}
}
