package com.phiro.sabercraft.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.saber.SaberVariant;

/**
 * Server side of the variant selection, and registration of all SaberCraft packets.
 *
 * <p>Only needed to change a saber in survival on a multiplayer server. Showing variants needs no
 * server support at all, and in singleplayer the built-in server always has the mod. The ability
 * packets are handled in {@link com.phiro.sabercraft.ability.SaberAbilities}.
 */
public final class SaberNetworking {
	private SaberNetworking() {
	}

	public static void init() {
		PayloadTypeRegistry.serverboundPlay().register(SelectSaberVariantPayload.TYPE, SelectSaberVariantPayload.CODEC);
		// Phase 22: no changing the saber while a story runs (the story's saber is Ilyra's).
		ServerPlayNetworking.registerGlobalReceiver(SelectSaberVariantPayload.TYPE, (payload, context) -> {
			if (!com.phiro.sabercraft.story.Stories.refuse(context.player())) {
				handle(context.player(), payload);
			}
		});
		PayloadTypeRegistry.serverboundPlay().register(UseAbilityPayload.TYPE, UseAbilityPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(AbilityEventPayload.TYPE, AbilityEventPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(AbilityCooldownPayload.TYPE, AbilityCooldownPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(AbilitySettingsPayload.TYPE, AbilitySettingsPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(StaminaPayload.TYPE, StaminaPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ChooseOutfitPayload.TYPE, ChooseOutfitPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(OutfitSyncPayload.TYPE, OutfitSyncPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(BlasterHeatPayload.TYPE, BlasterHeatPayload.CODEC);
		// Phase 30: the reactor's lift on its way (the HUD shows it).
		PayloadTypeRegistry.clientboundPlay().register(LiftPayload.TYPE, LiftPayload.CODEC);
		// Phase 11: the muzzle flash for everyone, and the blaster menu.
		PayloadTypeRegistry.clientboundPlay().register(BlasterShotPayload.TYPE, BlasterShotPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(SaberFinisherPayload.TYPE, SaberFinisherPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(SelectBlasterPayload.TYPE, SelectBlasterPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(BlasterSettingsPayload.TYPE, BlasterSettingsPayload.CODEC);
		// Phase 11: the droids.
		PayloadTypeRegistry.serverboundPlay().register(DroidCommandPayload.TYPE, DroidCommandPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(DroidStatusPayload.TYPE, DroidStatusPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(DroidEventPayload.TYPE, DroidEventPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ShipCommandPayload.TYPE, ShipCommandPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ShipFirePayload.TYPE, ShipFirePayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(ShipStatusPayload.TYPE, ShipStatusPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(ShipShotPayload.TYPE, ShipShotPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(ShipEnergyPayload.TYPE, ShipEnergyPayload.CODEC);
		// Phase 15: where the detailed interiors and hulls stand.
		PayloadTypeRegistry.clientboundPlay().register(InteriorPlotsPayload.TYPE, InteriorPlotsPayload.CODEC);
		// Phase 16: the guns from the seats of an interior; the story's hyperspace jump inside the Falcon
		// (Phase 31: no player starts a jump any more, see InteriorJump).
		PayloadTypeRegistry.serverboundPlay().register(InteriorActionPayload.TYPE, InteriorActionPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(InteriorJumpPayload.TYPE, InteriorJumpPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(InteriorActionPayload.TYPE, (payload, context) -> {
			if (payload.action() == InteriorActionPayload.FIRE) {
				com.phiro.sabercraft.interior.Turrets.fire(context.player());
			} else if (payload.action() == InteriorActionPayload.TALK) {
				com.phiro.sabercraft.interior.CrewTalk.talk(context.player());
			} else if (payload.action() == InteriorActionPayload.HATCH) {
				com.phiro.sabercraft.interior.Vents.closeLooked(context.player());
			}
		});
		// Phase 12: choosing sabers in the menu, and droid commands for the droid looked at.
		PayloadTypeRegistry.serverboundPlay().register(ConvertSaberPayload.TYPE, ConvertSaberPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(DroidTargetPayload.TYPE, DroidTargetPayload.CODEC);
		// Phase 19: the story mode (the menu and what one does in it; what the client is to show).
		PayloadTypeRegistry.serverboundPlay().register(StoryActionPayload.TYPE, StoryActionPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(StoryStatePayload.TYPE, StoryStatePayload.CODEC);
		// Phase 34: the planet's hour, tide, weather and what is shown on it.
		PayloadTypeRegistry.clientboundPlay().register(PlanetStatePayload.TYPE, PlanetStatePayload.CODEC);
		// Phase 34: the second chapter (what it tells the client, who is near, what the player does).
		PayloadTypeRegistry.clientboundPlay().register(VoyagePayload.TYPE, VoyagePayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(VoyageActorsPayload.TYPE, VoyageActorsPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(VoyageActionPayload.TYPE, VoyageActionPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(StoryFiguresPayload.TYPE, StoryFiguresPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(StoryDialogPayload.TYPE, StoryDialogPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(StoryCuePayload.TYPE, StoryCuePayload.CODEC);
	}

	/**
	 * Applies a selection if it is valid: the player is alive, holds a netherite sword in that hand
	 * and asks for a known hilt and color. Anything else is ignored. Runs on the server thread.
	 */
	static void handle(ServerPlayer player, SelectSaberVariantPayload payload) {
		if (!player.isAlive() || player.isSpectator()) {
			return;
		}

		if (!payload.variant().isKnown()) {
			SaberCraft.LOGGER.warn("{} asked for an unknown saber variant {}", player.getPlainTextName(), payload.variant());
			return;
		}

		ItemStack stack = player.getItemInHand(payload.hand());

		if (!SaberVariant.canHold(stack)) {
			return;
		}

		payload.variant().applyTo(stack);
	}
}
