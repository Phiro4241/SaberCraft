package com.phiro.sabercraft.test.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.phiro.sabercraft.gametest.BlackWatch;

/** Shows every finished picture to {@link BlackWatch}. */
@Mixin(GameRenderer.class)
public abstract class PaintedMixin {
	@Inject(method = "render", at = @At("TAIL"))
	private void sabercraftTest$painted(DeltaTracker delta, boolean advances, CallbackInfo info) {
		BlackWatch.painted(Minecraft.getInstance());
	}
}
