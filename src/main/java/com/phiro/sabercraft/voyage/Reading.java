package com.phiro.sabercraft.voyage;

/**
 * Phase 34: how long words stay in the picture. It goes by how much there is to read, in the language it is read in:
 * a time of day stands there for three and a half seconds, a sentence for five to seven, a paragraph for as long as it takes.
 */
public final class Reading {
	/** Nothing is gone sooner (ticks). */
	public static final int LEAST = 70;
	private static final int MOST = 700;

	private Reading() {
	}

	/** Ticks for so many letters: a moment to notice them, then fourteen a second. */
	public static int ticks(int letters) {
		return Math.clamp(26 + Math.round(letters * 1.4F), LEAST, MOST);
	}

	public static int ticks(String words) {
		return ticks(words.length());
	}
}
