package com.phiro.sabercraft.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.blaster.BlasterClient;
import com.phiro.sabercraft.client.voyage.VoyageClient;

/**
 * Phase 10: a shot is sent to the server as an item use that vanilla would answer with an arm
 * swing. A blaster has its own recoil instead and stays aimed; Ezra's hilt plays its own shot.
 * Only the swing of that use is left out, so neither this player nor anyone else sees it; attacks
 * still swing.
 *
 * <p>Phase 34: whoever jumps in the second chapter just as their feet meet something low (the side of a boat, a kerb) steps
 * up on it, and the game takes the jump for done: one runs over the edge of the boat without a leap. There the jump goes on.
 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	@Unique
	private double sabercraft$before;

	@Inject(method = "aiStep", at = @At("HEAD"))
	private void sabercraft$beforeStep(CallbackInfo info) {
		this.sabercraft$before = ((LocalPlayer) (Object) this).getY();
	}

	@Inject(method = "aiStep", at = @At("TAIL"))
	private void sabercraft$jumpOverStep(CallbackInfo info) {
		LocalPlayer self = (LocalPlayer) (Object) this;
		Vec3 speed = self.getDeltaMovement();

		// (A jump alone comes 0.42 up in its first tick, a head that bumps into something less.)
		if (((LivingEntityAccessor) self).sabercraft$noJumpDelay() == 10 && speed.y <= 0.0 && self.getY() - this.sabercraft$before > 0.43 && VoyageClient.active()) {
			self.setDeltaMovement(speed.x, 0.33, speed.z);
		}
	}

	@Inject(method = "swing(Lnet/minecraft/world/InteractionHand;)V", at = @At("HEAD"), cancellable = true)
	private void sabercraft$noBlasterSwing(InteractionHand hand, CallbackInfo info) {
		if (BlasterClient.takeShotSwing(hand)) {
			info.cancel();
		}
	}
}
