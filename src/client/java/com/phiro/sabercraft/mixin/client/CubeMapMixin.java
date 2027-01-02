package com.phiro.sabercraft.mixin.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.minecraft.client.renderer.CubeMap;
import net.minecraft.resources.Identifier;

import com.phiro.sabercraft.client.menu.TitlePanorama;

/** Phase 34: SaberCraft's panorama is seen through a longer lens than the game's own. */
@Mixin(CubeMap.class)
public abstract class CubeMapMixin {
	@Shadow
	@Final
	private Identifier location;

	@ModifyArg(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Projection;setupPerspective(FFFFF)V"), index = 2)
	private float sabercraft$view(float high) {
		return this.location == TitlePanorama.PLACE ? TitlePanorama.VIEW : high;
	}
}
