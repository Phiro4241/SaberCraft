package com.phiro.sabercraft.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

import com.phiro.sabercraft.client.menu.MenuLook;
import com.phiro.sabercraft.client.menu.SaberMenuScreen;
import com.phiro.sabercraft.client.voyage.VoyageSounds;

/** Phase 34: on the pages of SaberCraft's menu the widgets' words and their sound are the menu's own. */
@Mixin(AbstractWidget.class)
public abstract class AbstractWidgetMixin {
	@Inject(method = "extractScrollingStringOverContents", at = @At("HEAD"), cancellable = true)
	private void sabercraft$words(ActiveTextCollector output, Component message, int margin, CallbackInfo info) {
		MenuLook look = MenuLook.now();

		if (look != null) {
			look.label((AbstractWidget) (Object) this, message);
			info.cancel();
		}
	}

	@Inject(method = "playDownSound", at = @At("HEAD"), cancellable = true)
	private void sabercraft$sound(SoundManager sounds, CallbackInfo info) {
		if (net.minecraft.client.Minecraft.getInstance().gui.screen() instanceof SaberMenuScreen) {
			VoyageSounds.ui("voyage.ui_tick", 0.45F, 0.9F);
			info.cancel();
		}
	}
}
