package com.phiro.sabercraft.voyage;

import com.phiro.sabercraft.SaberCraft;

/** Writes down when the picture had to go black for a moment because somebody of the story could not come on their feet ({@link Room}). */
public final class RoomLog {
	private RoomLog() {
	}

	public static void init() {
		com.phiro.sabercraft.voyage.folk.Life.told = text -> SaberCraft.LOGGER.info("PLAY fright: {}", text);
		Room.told = text -> {
			if (text.contains("CUT") || text.startsWith("BLACK")) {
				SaberCraft.LOGGER.info("PLAY room {}", text);
			}
		};
	}
}
