package com.phiro.sabercraft.client.voyage.fight;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import com.phiro.sabercraft.client.ability.SaberAbilityClient;
import com.phiro.sabercraft.client.story.StoryClient;

/**
 * Phase 34: the player's own keys in a hint: {@code {push} {pull} {lamp} {leap} {jump} {throw}
 * {guard} {dash} {focus} {heal} {use} {attack} {sneak} {sprint}} in the text become their names.
 */
public final class KeyWords {
	private static final Map<String, KeyMapping> KEYS = new LinkedHashMap<>();

	private KeyWords() {
	}

	public static Component fill(Component words) {
		String text = words.getString();

		if (text.indexOf('{') < 0) {
			return words;
		}

		known();

		for (Map.Entry<String, KeyMapping> key : KEYS.entrySet()) {
			text = text.replace("{" + key.getKey() + "}", "[" + key.getValue().getTranslatedKeyMessage().getString() + "]");
		}

		return Component.literal(text);
	}

	/** The name of the key the player has set for something ({@code use}, {@code chart}), or empty. */
	public static String name(String key) {
		known();
		KeyMapping mapping = KEYS.get(key);
		return mapping == null ? "" : mapping.getTranslatedKeyMessage().getString();
	}

	private static void known() {
		if (KEYS.isEmpty()) {
			var options = Minecraft.getInstance().options;
			KEYS.put("push", SaberAbilityClient.PUSH_KEY);
			KEYS.put("pull", SaberAbilityClient.PULL_KEY);
			KEYS.put("lamp", SaberAbilityClient.GRIP_KEY);
			KEYS.put("leap", SaberAbilityClient.JUMP_KEY);
			KEYS.put("throw", SaberAbilityClient.SPIN_KEY);
			KEYS.put("guard", SaberAbilityClient.GUARD_KEY);
			KEYS.put("dash", SaberAbilityClient.DASH_KEY);
			KEYS.put("focus", StoryClient.FOCUS_KEY);
			KEYS.put("heal", options.keySwapOffhand);
			KEYS.put("jump", options.keyJump);
			KEYS.put("use", options.keyUse);
			KEYS.put("attack", options.keyAttack);
			KEYS.put("sneak", options.keyShift);
			KEYS.put("sprint", options.keySprint);
			KEYS.put("chart", com.phiro.sabercraft.client.voyage.ui.Sheets.CHART);
			KEYS.put("speeder", com.phiro.sabercraft.client.voyage.ui.Sheets.SPEEDER);
			KEYS.put("handlamp", com.phiro.sabercraft.client.voyage.ui.Sheets.LAMP);
		}
	}
}
