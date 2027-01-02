package com.phiro.sabercraft.client.voyage;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;

import com.phiro.sabercraft.SaberCraft;

/** Phase 34: the screens the server opens in the second chapter: a trader's wares, the small games... */
public final class VoyageScreens {
	private static final Map<String, Function<CompoundTag, Screen>> ALL = new HashMap<>();

	private VoyageScreens() {
	}

	/** A screen by the name the server opens it with ({@code VoyageSession.open}). */
	public static void add(String name, Function<CompoundTag, Screen> make) {
		ALL.put(name, make);
	}

	static void init() {
		VoyageClient.on("open", tag -> {
			Function<CompoundTag, Screen> make = ALL.get(tag.getStringOr("screen", ""));

			if (make == null) {
				SaberCraft.LOGGER.warn("Voyage: no screen {}", tag.getStringOr("screen", ""));
			} else {
				Minecraft.getInstance().gui.setScreen(make.apply(tag));
			}
		});
	}
}
