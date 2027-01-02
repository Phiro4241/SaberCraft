package com.phiro.sabercraft.client.voyage.ui;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import com.phiro.sabercraft.client.SaberCraftClient;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageInput;
import com.phiro.sabercraft.client.voyage.VoyageScreens;

/** Phase 34: which screens the second chapter has, and the keys that open them. */
public final class Sheets {
	/** The chart of the coast with its journal. */
	public static final KeyMapping CHART = new KeyMapping("key.sabercraft.chart", InputConstants.Type.KEYSYM, InputConstants.KEY_M, SaberCraftClient.KEY_CATEGORY);
	/** The hand lamp on and off. */
	public static final KeyMapping LAMP = new KeyMapping("key.sabercraft.hand_lamp", InputConstants.Type.KEYSYM, InputConstants.KEY_C, SaberCraftClient.KEY_CATEGORY);

	/** Calls one's own speeder. */
	public static final KeyMapping SPEEDER = new KeyMapping("key.sabercraft.speeder", InputConstants.Type.KEYSYM, InputConstants.KEY_X, SaberCraftClient.KEY_CATEGORY);

	private Sheets() {
	}

	public static void init() {
		KeyMappingHelper.registerKeyMapping(CHART);
		KeyMappingHelper.registerKeyMapping(LAMP);
		KeyMappingHelper.registerKeyMapping(SPEEDER);
		ClientTickEvents.END_CLIENT_TICK.register(Sheets::tick);
		SheetHud.init();
		CountHud.init();
		LampLight.init();
		Chapters.init();
		VoyageScreens.add("read", tag -> SheetScreen.of(new ReadSheet(tag.getStringOr("id", ""))));
		VoyageScreens.add("game", tag -> SheetScreen.of(GameSheet.of(tag)));
		VoyageScreens.add("shop", tag -> SheetScreen.of(new ShopSheet(tag)));
		VoyageScreens.add("book", tag -> SheetScreen.of(Book.page(tag.getStringOr("page", ""))));
		VoyageScreens.add("card", tag -> SheetScreen.of(new StoryCard(tag, com.phiro.sabercraft.client.voyage.VoyageHud.black(), com.phiro.sabercraft.client.voyage.VoyageHud::afterCard)));
		VoyageClient.on("chart", Book::told);
		VoyageClient.on("learnt", AbilitiesSheet::learnt);
		VoyageClient.on("shop", tag -> {
			if (SheetScreen.shown() instanceof ShopSheet shop) {
				shop.told(tag);
			}
		});
		VoyageClient.on("replayed", tag -> SheetHud.say("chap.replayed"));
		VoyageClient.on("travel", tag -> SheetHud.say(tag.getStringOr("refused", "")));
	}

	/** Opens the book of the chapter at one of its pages (empty: where it was open last). */
	public static void book(String page) {
		SheetScreen.open(Book.page(page));
	}

	private static void tick(Minecraft client) {
		SheetHud.tick(client);
		CountHud.tick();
		LampLight.tick(client);
		Chapters.tick(client);
		boolean free = VoyageInput.free(client);

		if (VoyageClient.active()) {
			// (Drawn while one is still busy with other things.)
			ChartLand.get();
		}

		while (CHART.consumeClick()) {
			if (free) {
				book("chart");
				free = false;
			}
		}

		while (SPEEDER.consumeClick()) {
			if (free && VoyageClient.has("has.speeder")) {
				VoyageClient.send("ride.call", "");
			}
		}

		while (LAMP.consumeClick()) {
			if (free) {
				// (Crouching: the call over the comlink, if one has bought it.)
				boolean call = client.player != null && client.player.isShiftKeyDown() && VoyageClient.has("up.call");
				VoyageClient.send(call ? "call" : "lamp", "");
			}
		}
	}
}
