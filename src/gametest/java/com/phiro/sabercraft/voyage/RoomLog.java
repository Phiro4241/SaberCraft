package com.phiro.sabercraft.voyage;

import com.phiro.sabercraft.SaberCraft;

/** Writes down when the picture had to go black for a moment because somebody of the story could not come on their feet ({@link Room}). */
public final class RoomLog {
	private static volatile String last = "";
	private static volatile int cuts;

	private RoomLog() {
	}

	/** The last time somebody had to be somewhere else at once. */
	public static String last() {
		return last;
	}

	/** How often the picture went black for that so far. */
	public static int cuts() {
		return cuts;
	}

	public static void init() {
		com.phiro.sabercraft.voyage.folk.Life.told = text -> SaberCraft.LOGGER.info("PLAY fright: {}", text);
		Room.told = text -> {
			if (text.contains("CUT") || text.startsWith("BLACK")) {
				last = text;
				cuts += text.startsWith("NO CUT") ? 0 : 1;
				SaberCraft.LOGGER.info("PLAY room {}", text);
			}
		};
	}
}
