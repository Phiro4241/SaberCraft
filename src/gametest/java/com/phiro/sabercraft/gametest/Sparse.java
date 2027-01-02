package com.phiro.sabercraft.gametest;

/**
 * Draws the world only every so many frames while a play script runs: without a graphics card
 * drawing is nearly all a test waits for. Pictures are always drawn in full.
 */
public final class Sparse {
	/** One frame in so many ({@code VOYAGE_SPARSE}; 1: all of them). */
	private static final int USUAL = Integer.parseInt(System.getenv().getOrDefault("VOYAGE_SPARSE", "1"));
	private static int every = 1;
	private static int frame;

	private Sparse() {
	}

	/** Nothing is left out from now on (or: as little is drawn as was asked for). */
	public static void full(boolean full) {
		every = full ? 1 : USUAL;
	}

	/** Whether anything is left out at all. */
	public static boolean used() {
		return USUAL > 1;
	}

	/** Whether this frame's world is left out. */
	public static boolean skips() {
		return every > 1 && ++frame % every != 0;
	}
}
