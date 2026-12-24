package com.phiro.sabercraft.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;

import com.phiro.sabercraft.client.planet.OsmaraClient;

/** Phase 34: grass, leaves and water in the planet's own colours. */
@Mixin(BiomeColors.class)
abstract class BiomeColorsMixin {
	@Inject(method = "getAverageGrassColor", at = @At("HEAD"), cancellable = true)
	private static void sabercraft$grass(BlockAndTintGetter level, BlockPos pos, CallbackInfoReturnable<Integer> info) {
		if (OsmaraClient.active()) {
			info.setReturnValue(0xFFADA070);
		}
	}

	@Inject(method = "getAverageFoliageColor", at = @At("HEAD"), cancellable = true)
	private static void sabercraft$leaves(BlockAndTintGetter level, BlockPos pos, CallbackInfoReturnable<Integer> info) {
		if (OsmaraClient.active()) {
			info.setReturnValue(0xFF8F9468);
		}
	}

	@Inject(method = "getAverageWaterColor", at = @At("HEAD"), cancellable = true)
	private static void sabercraft$water(BlockAndTintGetter level, BlockPos pos, CallbackInfoReturnable<Integer> info) {
		if (OsmaraClient.active()) {
			info.setReturnValue(0xFF5FA8A6);
		}
	}
}
