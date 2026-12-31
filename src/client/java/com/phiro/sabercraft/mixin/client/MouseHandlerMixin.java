package com.phiro.sabercraft.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;

import com.phiro.sabercraft.client.story.StoryClicks;
import com.phiro.sabercraft.client.voyage.vehicle.Glass;

/** Phase 34: through a field glass the view turns as slowly as through the game's own. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	/** Phase 34: the second half of a double click does not hit what the first one has only just brought. */
	@Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
	private void sabercraft$secondHalf(long window, MouseButtonInfo button, int action, CallbackInfo info) {
		if (StoryClicks.onButton(this.minecraft, window, button.button(), action == 1)) {
			info.cancel();
		}
	}

	@ModifyExpressionValue(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isScoping()Z"))
	private boolean sabercraft$throughGlass(boolean scoping) {
		return scoping || Glass.on();
	}
}
