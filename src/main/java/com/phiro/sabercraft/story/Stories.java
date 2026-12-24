package com.phiro.sabercraft.story;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.droid.DroidType;
import com.phiro.sabercraft.voyage.Voyage;
import com.phiro.sabercraft.voyage.VoyageLinks;

/**
 * Phase 34: what the rest of the mod asks of the stories, answered for both chapters: the first
 * ({@link Story}) as before, then the second ({@link Voyage}). A player is only ever in one.
 */
public final class Stories {
	private Stories() {
	}

	/** Whether the player is in a story. */
	public static boolean playing(ServerPlayer player) {
		return Story.playing(player) || Voyage.playing(player);
	}

	/** Refuses a normal SaberCraft function while the player is in a story, and tells them so. */
	public static boolean refuse(ServerPlayer player) {
		if (Story.refuse(player)) {
			return true;
		}

		if (!Voyage.playing(player)) {
			return false;
		}

		player.sendOverlayMessage(Story.lockedMessage());
		return true;
	}

	/** Whether the ship with that plot corner is a story's. */
	public static boolean holds(BlockPos origin) {
		return Story.at(origin) != null || VoyageLinks.holds(origin);
	}

	public static boolean keepSaber(ServerPlayer player, ItemStack stack) {
		return Story.keepSaber(player, stack) || VoyageLinks.keepSaber(player, stack);
	}

	/** The way out of a story's ship. Returns whether the story took it. */
	public static boolean exit(ServerPlayer player) {
		return Story.exit(player) || VoyageLinks.exit(player);
	}

	public static @Nullable Component sitterAt(BlockPos origin, Vec3 at) {
		Component sitter = Story.sitterAt(origin, at);
		return sitter != null ? sitter : VoyageLinks.sitterAt(origin, at);
	}

	public static void figuresAt(BlockPos origin, Story.FigureSink out) {
		Story.figuresAt(origin, out);
		VoyageLinks.figuresAt(origin, out);
	}

	/** Whether that ability of the saber's bearer works now (the story may take it over). */
	public static boolean allows(ServerPlayer player, String ability) {
		return Voyage.playing(player) ? VoyageLinks.allows(player, ability) : Story.allows(player, ability);
	}

	public static @Nullable Component droidAbility(ServerPlayer player, DroidType type) {
		Component first = Story.droidAbility(player, type);
		return first != null ? first : VoyageLinks.droidAbility(player, type);
	}
}
