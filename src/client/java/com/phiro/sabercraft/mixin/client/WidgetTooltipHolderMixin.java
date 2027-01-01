package com.phiro.sabercraft.mixin.client;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.minecraft.client.gui.components.WidgetTooltipHolder;
import net.minecraft.resources.Identifier;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.menu.MenuLook;

/** Phase 34: what a widget of SaberCraft's menu says about itself stands on the menu's glass. */
@Mixin(WidgetTooltipHolder.class)
public abstract class WidgetTooltipHolderMixin {
	private static final String SHOWS = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;IIZLnet/minecraft/resources/Identifier;)V";

	@ModifyArg(method = "refreshTooltipForNextRenderPass", at = @At(value = "INVOKE", target = SHOWS), index = 7)
	private @Nullable Identifier sabercraft$glass(@Nullable Identifier style) {
		return MenuLook.now() == null ? style : SaberCraft.id("menu");
	}

	// (A page that is drawn smaller counts in its own units; what is shown beside the mouse does not.)
	@ModifyArg(method = "refreshTooltipForNextRenderPass", at = @At(value = "INVOKE", target = SHOWS), index = 4)
	private int sabercraft$across(int x) {
		return MenuLook.now() == null ? x : Math.round(x * MenuLook.now().share());
	}

	@ModifyArg(method = "refreshTooltipForNextRenderPass", at = @At(value = "INVOKE", target = SHOWS), index = 5)
	private int sabercraft$down(int y) {
		return MenuLook.now() == null ? y : Math.round(y * MenuLook.now().share());
	}
}
