package com.phiro.sabercraft.client.lang;

import net.minecraft.client.KeyMapping;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

import com.phiro.sabercraft.SaberCraft;

/**
 * Phase 34: what the keys are called in the mod's own texts: mouse buttons and the keys with a name
 * of their own in the mod's language ({@link SaberLanguage}), which need not be Minecraft's, letters
 * and the rest as Minecraft calls them.
 */
public final class KeyNames {
	private KeyNames() {
	}

	public static Component of(KeyMapping mapping) {
		// (As the options file has it: "key.mouse.right".)
		String own = SaberCraft.MOD_ID + "." + mapping.saveString();
		return Language.getInstance().has(own) ? Component.translatable(own) : mapping.getTranslatedKeyMessage();
	}
}
