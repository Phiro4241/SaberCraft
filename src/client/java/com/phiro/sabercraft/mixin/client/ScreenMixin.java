package com.phiro.sabercraft.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Panorama;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.phiro.sabercraft.client.menu.TitlePanorama;
import com.phiro.sabercraft.client.menu.TitleStyle;

/**
 * Phase 24: what is behind the title screen and the other menus before a world is loaded (those blur it as they blur the
 * game's own panorama). Phase 34: SaberCraft's own panorama turns there, with a shade of its own in place of the game's.
 */
@Mixin(Screen.class)
public abstract class ScreenMixin {
	@WrapOperation(method = "extractPanorama", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Panorama;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"))
	private void sabercraft$background(Panorama panorama, GuiGraphicsExtractor graphics, int width, int height, Operation<Void> original) {
		if (TitleStyle.enabled()) {
			TitlePanorama.extract();
			TitleStyle.shade(graphics, width, height);
		} else {
			original.call(panorama, graphics, width, height);
		}
	}
}
