package com.phiro.sabercraft.client.voyage.ui;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import com.phiro.sabercraft.client.SaberCraftClient;
import com.phiro.sabercraft.client.voyage.VoyageInput;

/** Phase 34: which screens the second chapter has, and the keys that open them. */
public final class Sheets {
	/** The chart of the coast with its journal. */
	public static final KeyMapping CHART = new KeyMapping("key.sabercraft.chart", InputConstants.Type.KEYSYM, InputConstants.KEY_M, SaberCraftClient.KEY_CATEGORY);
	/** The hand lamp on and off. */
	public static final KeyMapping LAMP = new KeyMapping("key.sabercraft.hand_lamp", InputConstants.Type.KEYSYM, InputConstants.KEY_C, SaberCraftClient.KEY_CATEGORY);

	private Sheets() {
	}

	public static void init() {
		KeyMappingHelper.registerKeyMapping(CHART);
		KeyMappingHelper.registerKeyMapping(LAMP);
		ClientTickEvents.END_CLIENT_TICK.register(Sheets::tick);
	}

	private static void tick(Minecraft client) {
		boolean free = VoyageInput.free(client);

		while (CHART.consumeClick()) {
			if (free) {
				free = false;
			}
		}

		while (LAMP.consumeClick()) {
		}
	}
}
