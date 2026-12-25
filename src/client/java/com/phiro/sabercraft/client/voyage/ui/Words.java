package com.phiro.sabercraft.client.voyage.ui;

import java.util.function.Function;

import net.minecraft.locale.Language;

import com.phiro.sabercraft.voyage.Script;

/** Phase 34: the texts of the second chapter's screens, in the player's language. */
public final class Words {
	/** Where a text comes from (the preview tool has none of the game's languages). */
	static Function<String, String> source = key -> Language.getInstance().getOrDefault(key);

	private Words() {
	}

	/** The text with that key of the chapter's script. */
	public static String of(String key) {
		return source.apply(Script.PREFIX + key);
	}

	/** The same with what is to stand for {@code {0}}, {@code {1}}... */
	public static String of(String key, Object... with) {
		String text = of(key);

		for (int i = 0; i < with.length; i++) {
			text = text.replace("{" + i + "}", String.valueOf(with[i]));
		}

		return text;
	}

	public static boolean has(String key) {
		return Script.has(key);
	}

	/** A text that may be missing. */
	public static String or(String key, String other) {
		return has(key) ? of(key) : other;
	}

	/** For the preview tool. */
	public static void sourceForTest(Function<String, String> from) {
		source = from;
	}
}
