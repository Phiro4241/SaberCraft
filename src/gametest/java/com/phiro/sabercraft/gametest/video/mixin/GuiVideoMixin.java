package com.phiro.sabercraft.gametest.video.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

import com.phiro.sabercraft.gametest.video.Video;

/** In a clip the film's own frame (bars, subtitles, skip hint) and, if asked, every screen stay out of the picture. */
@Mixin(Gui.class)
abstract class GuiVideoMixin {
	@WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
	private void sabercraftVideo$screen(Screen screen, GuiGraphicsExtractor graphics, int x, int y, float a, Operation<Void> original) {
		if (Video.clockOn() && (Video.hideScreens || Video.hideFilmScreen && screen.getClass().getName().contains("StoryCinema"))) {
			return;
		}

		original.call(screen, graphics, x, y, a);
	}
}
