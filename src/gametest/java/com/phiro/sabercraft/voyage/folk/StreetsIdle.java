package com.phiro.sabercraft.voyage.folk;

import java.util.concurrent.CompletableFuture;

/** Development tool, Phase 34: waits until all ways asked for by the people of the coast are found (for whoever lets their days go by faster than the clock). */
public final class StreetsIdle {
	private StreetsIdle() {
	}

	public static void await() {
		CompletableFuture<Void> done = new CompletableFuture<>();
		Streets.later(() -> done.complete(null));
		done.join();
	}
}
