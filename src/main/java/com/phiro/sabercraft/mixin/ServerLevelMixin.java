package com.phiro.sabercraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;

import com.phiro.sabercraft.planet.Osmara;

/** Phase 34: nothing grows, melts, freezes or snows by itself on the planet. */
@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {
	@Inject(method = "tickChunk", at = @At("HEAD"), cancellable = true)
	private void sabercraft$planet(LevelChunk chunk, int tickSpeed, CallbackInfo info) {
		if (Osmara.is((ServerLevel) (Object) this)) {
			info.cancel();
		}
	}
}
