package com.phiro.sabercraft.mixin;

import java.util.concurrent.CompletableFuture;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.WorldGenContext;

import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraWorld;

/** Phase 34: the chunks of the planet's dimension are filled from the mod's own map. */
@Mixin(ChunkStatusTasks.class)
abstract class ChunkStatusTasksMixin {
	@Inject(method = "generateSurface", at = @At("HEAD"), cancellable = true)
	private static void sabercraft$planet(WorldGenContext context, ChunkStep step, StaticCache2D<GenerationChunkHolder> chunks, ChunkAccess chunk,
			CallbackInfoReturnable<CompletableFuture<ChunkAccess>> info) {
		if (Osmara.is(context.level())) {
			OsmaraWorld.fill(chunk);
			OsmaraWorld.name(context.level(), chunk);
			info.setReturnValue(CompletableFuture.completedFuture(chunk));
		}
	}
}
