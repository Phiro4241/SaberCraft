package com.phiro.sabercraft.client.voyage.figure;

import com.phiro.sabercraft.client.interior.CrewActors;
import com.phiro.sabercraft.client.voyage.ActorModels;

/** Phase 34: the droids of the second chapter. */
final class Droids {
	private Droids() {
	}

	static void init() {
		ActorModels.add("r2v7", (b, a, detail) -> CrewActors.astromech(b));
		ActorModels.add("m31", (b, a, detail) -> CrewActors.mouse(b));
	}
}
