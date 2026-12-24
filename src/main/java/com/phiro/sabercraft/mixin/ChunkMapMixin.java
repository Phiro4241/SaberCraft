package com.phiro.sabercraft.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;

import com.phiro.sabercraft.planet.Osmara;

/** Phase 34: the planet's chunks are never saved: they are made from the map whenever they are needed. */
@Mixin(ChunkMap.class)
abstract class ChunkMapMixin {
	@Shadow
	@Final
	private ServerLevel level;

	@Inject(method = "save", at = @At("HEAD"), cancellable = true)
	private void sabercraft$planet(ChunkAccess chunk, CallbackInfoReturnable<Boolean> info) {
		if (Osmara.is(this.level)) {
			chunk.tryMarkSaved();
			info.setReturnValue(false);
		}
	}
}
