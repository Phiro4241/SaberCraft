package com.phiro.sabercraft.client.voyage.fight;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import com.phiro.sabercraft.client.ability.SaberAbilityClient;
import com.phiro.sabercraft.client.lang.KeyNames;
import com.phiro.sabercraft.client.story.StoryClient;

/**
 * Phase 34: the player's own keys in a hint: {@code {push} {pull} {lamp} {leap} {jump} {throw}
 * {guard} {dash} {focus} {heal} {use} {attack} {sneak} {sprint} {chart} {speeder} {handlamp}
 * {saber} {stow}} and the like in the text become their names.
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
			text = text.replace("{" + key.getKey() + "}", "[" + word(key.getValue()) + "]");
		}

		return Component.literal(text);
	}

	private static String word(KeyMapping key) {
		return key.isUnbound() ? com.phiro.sabercraft.client.voyage.VoyageClient.text("keys.none").getString() : KeyNames.of(key).getString();
	}

	/** Whether the words name something that has no key now. */
	public static boolean missing(Component words) {
		String text = words.getString();
		known();
		return text.indexOf('{') >= 0 && KEYS.entrySet().stream().anyMatch(key -> key.getValue().isUnbound() && text.contains("{" + key.getKey() + "}"));
	}

	/** The key for something ({@code use}, {@code chart}), or null. */
	public static @org.jspecify.annotations.Nullable KeyMapping mapping(String key) {
		known();
		return KEYS.get(key);
	}

	/** The name of the key the player has set for something ({@code use}, {@code chart}), or empty. */
	public static String name(String key) {
		known();
		KeyMapping mapping = KEYS.get(key);
		return mapping == null ? "" : KeyNames.of(mapping).getString();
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
			KEYS.put("go", options.keyUp);
			KEYS.put("back", options.keyDown);
			KEYS.put("left", options.keyLeft);
			KEYS.put("right", options.keyRight);
			KEYS.put("view", options.keyTogglePerspective);
			KEYS.put("saber", options.keyHotbarSlots[0]);
			KEYS.put("stow", options.keyHotbarSlots[1]);
			KEYS.put("chart", com.phiro.sabercraft.client.voyage.ui.Sheets.CHART);
			KEYS.put("speeder", com.phiro.sabercraft.client.voyage.ui.Sheets.SPEEDER);
			KEYS.put("handlamp", com.phiro.sabercraft.client.voyage.ui.Sheets.LAMP);
			KEYS.put("menu", com.phiro.sabercraft.client.SaberCraftClient.CUSTOMIZE_KEY);
		}
	}
}
