package com.phiro.sabercraft.voyage;

import java.util.function.Consumer;

/** Development tool, Phase 34: tells of every line in a conversation whose speaker stands nowhere (one would look at somebody else while they speak). */
public final class TalkWatch {
	private TalkWatch() {
	}

	public static void listen(Consumer<String> told) {
		VoyageTalk.UNSEEN = told;
	}
}
