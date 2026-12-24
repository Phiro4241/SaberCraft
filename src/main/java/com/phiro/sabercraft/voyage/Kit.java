package com.phiro.sabercraft.voyage;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import com.phiro.sabercraft.saber.SaberVariant;

/**
 * Phase 34: what the player carries in the second chapter: the lightsaber won in the first, in the
 * looks chosen for it. A quest may take it away for a while ({@code tmp.unarmed}, {@code unarmed}).
 */
public final class Kit {
	private Kit() {
	}

	/** Everything the player should carry now, nothing else. */
	public static void fit(VoyageSession session) {
		ServerPlayer player = session.player();
		player.getInventory().clearContent();

		if (!session.has("unarmed") && !session.has("tmp.unarmed")) {
			player.getInventory().setItem(0, saber(session));
		}

		hands(session, session.stages().stream().anyMatch(stage -> stage.armed));

		player.inventoryMenu.broadcastChanges();
	}

	/** The saber into the hand, or put away (the empty place beside it). */
	public static void hands(VoyageSession session, boolean saber) {
		ServerPlayer player = session.player();
		int slot = saber ? 0 : 1;

		if (player.getInventory().getSelectedSlot() != slot) {
			player.getInventory().setSelectedSlot(slot);
			player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket(slot));
		}
	}

	/** Whether the player has a lit saber in the hand. */
	public static boolean drawn(VoyageSession session) {
		return SaberVariant.canHold(session.player().getMainHandItem());
	}

	/** The saber as it is now. */
	public static ItemStack saber(VoyageSession session) {
		ItemStack stack = new ItemStack(Items.NETHERITE_SWORD);
		new SaberVariant(SaberVariant.SENTINEL, SaberVariant.GREEN, SaberVariant.SORESU).applyTo(stack);
		stack.set(DataComponents.CUSTOM_NAME, Component.translatable("sabercraft.story.item.ilyra_saber"));
		return stack;
	}
}
