package com.phiro.sabercraft.voyage.quest.m6;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.voyage.Voyage;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: has the player be five years old for a while: everything is higher then. It ends with the
 * stage it belongs to, whichever way that ends (also when they leave the chapter in the middle of it).
 */
public final class Small {
	private static final Identifier ID = SaberCraft.id("voyage_small");
	/** As tall as the lowest notch in the door frame. */
	private static final double LESS = -0.48;
	private static final Set<UUID> NOW = new HashSet<>();
	private static String stage = "";

	private Small() {
	}

	/** Once, at the start: in this stage they may be small. */
	public static void in(String stage) {
		Small.stage = stage;
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (NOW.isEmpty()) {
				return;
			}

			for (UUID id : Set.copyOf(NOW)) {
				ServerPlayer player = server.getPlayerList().getPlayer(id);
				VoyageSession session = player == null ? null : Voyage.session(player);

				if (player == null) {
					NOW.remove(id);
				} else if (session == null || !session.at(Small.stage)) {
					grow(player);
				}
			}
		});
	}

	public static void shrink(VoyageSession s) {
		ServerPlayer player = s.player();
		NOW.add(player.getUUID());
		AttributeInstance scale = player.getAttribute(Attributes.SCALE);

		if (scale != null) {
			scale.addOrUpdateTransientModifier(new AttributeModifier(ID, LESS, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}
	}

	private static void grow(ServerPlayer player) {
		NOW.remove(player.getUUID());
		AttributeInstance scale = player.getAttribute(Attributes.SCALE);

		if (scale != null) {
			scale.removeModifier(ID);
		}
	}

	public static void grow(VoyageSession s) {
		grow(s.player());
	}
}
