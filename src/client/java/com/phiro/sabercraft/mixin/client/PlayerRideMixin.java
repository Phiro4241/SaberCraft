package com.phiro.sabercraft.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.voyage.vehicle.Seat;

/** Phase 34: who sits on a speeder, in a boat or at a gun is moved by that, not by their own legs. */
@Mixin(Player.class)
public abstract class PlayerRideMixin {
	@Inject(method = "travel", at = @At("HEAD"), cancellable = true)
	private void sabercraft$ride(Vec3 input, CallbackInfo info) {
		if (Seat.travel((Player) (Object) this)) {
			info.cancel();
		}
	}
}
