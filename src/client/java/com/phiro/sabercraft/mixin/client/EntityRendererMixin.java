package com.phiro.sabercraft.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import com.phiro.sabercraft.client.interior.InteriorScene;

/** Phase 34: who is drawn by the game itself stands in the same light as everybody else aboard the ships. */
@Mixin(EntityRenderer.class)
abstract class EntityRendererMixin {
	@Inject(method = "getPackedLightCoords", at = @At("RETURN"), cancellable = true)
	private void sabercraft$roomLight(Entity entity, float partialTicks, CallbackInfoReturnable<Integer> info) {
		if (entity instanceof LivingEntity living) {
			int light = info.getReturnValueI();
			int lit = InteriorScene.roomLight(living, partialTicks, light);

			if (lit != light) {
				info.setReturnValue(lit);
			}
		}
	}
}
