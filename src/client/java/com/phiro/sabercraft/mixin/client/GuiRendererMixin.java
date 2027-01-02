package com.phiro.sabercraft.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.texture.TextureManager;

import com.phiro.sabercraft.client.menu.TitlePanorama;

/** Phase 34: SaberCraft's own panorama where the game would draw its own (see {@link TitlePanorama}). */
@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin {
	@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/CubeMap;render(FF)V"))
	private void sabercraft$panorama(CubeMap cube, float down, float spin, Operation<Void> original) {
		if (!TitlePanorama.draw(spin)) {
			original.call(cube, down, spin);
		}
	}

	@Inject(method = "registerPanoramaTextures", at = @At("TAIL"))
	private void sabercraft$registerPanorama(TextureManager textures, CallbackInfo info) {
		TitlePanorama.register(textures);
	}

	@Inject(method = "close", at = @At("TAIL"))
	private void sabercraft$closePanorama(CallbackInfo info) {
		TitlePanorama.close();
	}
}
