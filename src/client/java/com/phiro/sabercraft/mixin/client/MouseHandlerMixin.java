package com.phiro.sabercraft.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.MouseHandler;

import com.phiro.sabercraft.client.voyage.vehicle.Glass;

/** Phase 34: through a field glass the view turns as slowly as through the game's own. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@ModifyExpressionValue(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isScoping()Z"))
	private boolean sabercraft$throughGlass(boolean scoping) {
		return scoping || Glass.on();
	}
}
