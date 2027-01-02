package com.phiro.sabercraft;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.phiro.sabercraft.ability.SaberAbilities;
import com.phiro.sabercraft.ability.SaberFinishers;
import com.phiro.sabercraft.advancement.SaberAdvancements;
import com.phiro.sabercraft.blaster.Blasters;
import com.phiro.sabercraft.character.OutfitSync;
import com.phiro.sabercraft.command.SaberCraftCommands;
import com.phiro.sabercraft.droid.Droids;
import com.phiro.sabercraft.duel.Duels;
import com.phiro.sabercraft.network.SaberNetworking;
import com.phiro.sabercraft.saber.SaberSwords;
import com.phiro.sabercraft.ship.Starships;

/**
 * Common entrypoint for SaberCraft. Runs on both the dedicated server and the client.
 *
 * <p>The saber itself (blade, animation, sounds) lives entirely on the client and works from the
 * held items and swings that vanilla already syncs. The hilt and color of each saber are stored in
 * a vanilla item component (see {@link com.phiro.sabercraft.saber.SaberVariant}), so the server
 * does not need the mod to show them. The only server part is the packet that changes the variant
 * of a held saber in survival, and the abilities (stance, spin, push, lunge), which the server
 * decides about: damage, cooldowns and motion.
 */
public class SaberCraft implements ModInitializer {
	public static final String MOD_ID = "sabercraft";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		SaberNetworking.init();
		SaberAbilities.init();
		SaberFinishers.init();
		OutfitSync.init();
		Blasters.init();
		SaberCraftCommands.init();
		Duels.init();
		SaberAdvancements.init();
		Droids.init();
		Starships.init();
		com.phiro.sabercraft.interior.ShipInteriors.init();
		// Phase 16: seats, doors, consoles, the hyperdrive and the guns aboard.
		com.phiro.sabercraft.interior.Seats.init();
		com.phiro.sabercraft.interior.InteriorSystems.init();
		SaberSwords.init();
		// Phase 19: the story mode.
		com.phiro.sabercraft.story.Story.init();
		// Phase 34: the planet of chapter 2.
		com.phiro.sabercraft.planet.OsmaraWorld.init();
		com.phiro.sabercraft.voyage.Voyage.init();
		LOGGER.info("SaberCraft initialized");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
