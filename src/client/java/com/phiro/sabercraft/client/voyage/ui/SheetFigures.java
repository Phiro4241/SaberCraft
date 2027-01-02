package com.phiro.sabercraft.client.voyage.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.character.Outfit;
import com.phiro.sabercraft.client.character.OutfitClient;
import com.phiro.sabercraft.client.menu.ModelPreview;
import com.phiro.sabercraft.saber.SaberVariant;

/** Phase 34: the solid things shown in the chapter's screens: the saber, the player. */
final class SheetFigures {
	private SheetFigures() {
	}

	static boolean saber(GuiGraphicsExtractor graphics, String hilt, String colour, float yaw, float x0, float y0, float x1, float y1) {
		ItemStack stack = new ItemStack(Items.NETHERITE_SWORD);
		new SaberVariant(SaberCraft.id(hilt), SaberCraft.id(colour), SaberVariant.SORESU).applyTo(stack);
		ModelPreview.draw(graphics, stack, yaw, 8.0F, Math.round(x0), Math.round(y0), Math.round(x1), Math.round(y1));
		return true;
	}

	static boolean player(GuiGraphicsExtractor graphics, String outfit, float x0, float y0, float x1, float y1, float mouseX, float mouseY) {
		Minecraft client = Minecraft.getInstance();

		if (client.player == null) {
			return false;
		}

		// (What it wears is written down while it is made ready to be drawn.)
		OutfitClient.tryOn = outfit.isEmpty() ? Outfit.PLAIN : Outfit.clothes(outfit);

		try {
			InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, Math.round(x0), Math.round(y0), Math.round(x1), Math.round(y1), Math.round((y1 - y0) * 0.42F), 0.0625F, mouseX,
					mouseY, client.player);
		} finally {
			OutfitClient.tryOn = null;
		}

		return true;
	}
}
