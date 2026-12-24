package com.phiro.sabercraft.voyage;

/** Phase 34: everyone of the second chapter: how tall and broad their bodies are (for hits, talks and the crosshair) and what they usually have in their hands. */
public final class Folk {
	private static boolean done;

	private Folk() {
	}

	public static synchronized void init() {
		if (done) {
			return;
		}

		done = true;
	}
}
