package com.phiro.sabercraft.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;

import com.phiro.sabercraft.client.menu.MenuLook;

/** Phase 34: a slider on the pages of SaberCraft's menu. */
@Mixin(AbstractSliderButton.class)
public abstract class AbstractSliderButtonMixin {
	@Shadow
	protected double value;

	@Shadow
	protected abstract void handleCursor(GuiGraphicsExtractor graphics);

	@Inject(method = "extractWidgetRenderState", at = @At("HEAD"), cancellable = true)
	private void sabercraft$slider(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo info) {
		MenuLook look = MenuLook.now();

		if (look != null) {
			look.slider((AbstractSliderButton) (Object) this, this.value);
			this.handleCursor(graphics);
			info.cancel();
		}
	}
}
