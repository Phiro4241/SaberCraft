package com.phiro.sabercraft.client.voyage.creature;

import com.phiro.sabercraft.client.voyage.ActorModels;

/** Phase 34: the beasts of the second chapter, by the first part of an actor's look. */
public final class Beasts {
	private Beasts() {
	}

	public static void init() {
		ActorModels.add("strider", 160.0F, (b, a, detail) -> Beast.draw(b, a, detail, Strider::new));
	}
}
