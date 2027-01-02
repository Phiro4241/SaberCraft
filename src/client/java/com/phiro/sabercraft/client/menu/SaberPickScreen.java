package com.phiro.sabercraft.client.menu;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import com.phiro.sabercraft.client.select.SaberSelection;
import com.phiro.sabercraft.saber.SaberVariant;

/**
 * Phase 34: the saber area of the menu while nothing is held that is a saber or could be one: which
 * of the swords in the hotbar is it to be? It is taken into the hand, and the area goes on with it
 * ({@link com.phiro.sabercraft.client.select.SaberCustomizeScreen}, {@link SaberConvertScreen}).
 */
public class SaberPickScreen extends SaberMenuScreen {
	private final List<Button> slots = new ArrayList<>();
	/** What the page was built for. */
	private String shown = "";

	public SaberPickScreen() {
		super(Component.translatable("sabercraft.menu.pick.title"));
	}

	@Override
	protected Tab tab() {
		return Tab.SABER;
	}

	private ItemStack at(int slot) {
		return this.minecraft == null || this.minecraft.player == null ? ItemStack.EMPTY : this.minecraft.player.getInventory().getItem(slot);
	}

	private String bar() {
		StringBuilder out = new StringBuilder();

		for (int i = 0; i < Inventory.getSelectionSize(); i++) {
			ItemStack stack = this.at(i);
			out.append(SaberVariant.canHold(stack) || SaberVariant.isSword(stack) ? stack.getHoverName().getString() : "").append('/');
		}

		return out.toString();
	}

	@Override
	protected void initPanel() {
		this.slots.clear();
		this.shown = this.bar();
		int row = 2;
		int column = 0;

		for (int i = 0; i < Inventory.getSelectionSize(); i++) {
			ItemStack stack = this.at(i);

			if (!SaberVariant.canHold(stack) && !SaberVariant.isSword(stack)) {
				this.slots.add(null);
				continue;
			}

			int slot = i;
			Button button = this.button(column, row, Component.literal("     ").append(stack.getHoverName()), () -> {
				this.minecraft.player.getInventory().setSelectedSlot(slot);
				return true;
			});
			this.slots.add(this.slots.stream().allMatch(java.util.Objects::isNull) ? this.look.warm(button) : button);
			column++;

			if (column == 2) {
				column = 0;
				row++;
			}
		}

		this.closeButton();
	}

	@Override
	public void tick() {
		if (this.minecraft == null || this.minecraft.player == null) {
			return;
		}

		if (SaberSelection.saberHand(this.minecraft.player) != null || SaberSelection.plainSwordHand(this.minecraft.player) != null) {
			open(this.minecraft, Tab.SABER);
		} else if (!this.bar().equals(this.shown)) {
			this.rebuildWidgets();
		}
	}

	@Override
	protected void extractPanel(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		boolean some = this.slots.stream().anyMatch(java.util.Objects::nonNull);
		graphics.textWithWordWrap(this.font, Component.translatable(some ? "sabercraft.menu.pick.some" : "sabercraft.menu.pick.none"), this.left + 10, this.row(0) + 2, this.wide - 20, TEXT);

		for (int i = 0; i < this.slots.size(); i++) {
			Button button = this.slots.get(i);

			if (button != null) {
				graphics.fakeItem(this.at(i), button.getX() + 4, button.getY() + 2);
			}
		}
	}
}
