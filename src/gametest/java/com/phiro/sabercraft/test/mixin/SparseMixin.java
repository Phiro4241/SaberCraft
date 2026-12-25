package com.phiro.sabercraft.test.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.phiro.sabercraft.gametest.Sparse;

/** Leaves out the drawing of the world in the frames nobody looks at. */
@Mixin(GameRenderer.class)
public abstract class SparseMixin {
	@Inject(method = "renderLevel", at = @At("HEAD"), cancellable = true)
	private void sabercraftTest$skips(DeltaTracker deltaTracker, CallbackInfo info) {
		if (Sparse.skips()) {
			info.cancel();
		}
	}
}
