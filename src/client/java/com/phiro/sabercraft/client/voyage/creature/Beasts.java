package com.phiro.sabercraft.client.voyage.creature;

import com.phiro.sabercraft.client.voyage.ActorModels;

/** Phase 34: the beasts of the second chapter, by the first part of an actor's look. */
public final class Beasts {
	private Beasts() {
	}

	public static void init() {
		ActorModels.add("strider", 160.0F, (b, a, detail) -> Beast.draw(b, a, detail, Strider::new));
		ActorModels.add("fogjaw", 128.0F, (b, a, detail) -> Beast.draw(b, a, detail, Fogjaw::new));
		ActorModels.add("gull", 110.0F, (b, a, detail) -> Beast.draw(b, a, detail, Gull::new));
		ActorModels.add("cat", 64.0F, (b, a, detail) -> Beast.draw(b, a, detail, Cat::new));
		ActorModels.add("crab", (b, a, detail) -> Beast.draw(b, a, detail, Crab::new));
		ActorModels.add("crabmother", 200.0F, 5.0F, (b, a, detail) -> Beast.draw(b, a, detail, Crab::new));
		ActorModels.add("ray", 160.0F, 2.6F, (b, a, detail) -> Beast.draw(b, a, detail, Ray::new));
		ActorModels.add("singer", 420.0F, 34.0F, (b, a, detail) -> Beast.draw(b, a, detail, Deep::new));
		ActorModels.add("calf", 200.0F, 4.5F, (b, a, detail) -> Beast.draw(b, a, detail, Deep::new));
		ActorModels.add("warden", 200.0F, 6.0F, (b, a, detail) -> Beast.draw(b, a, detail, Warden::new));
		ActorModels.add("anchor", 200.0F, 13.0F, (b, a, detail) -> Beast.draw(b, a, detail, Anchor::new));
		ActorModels.add("oldtooth", 160.0F, 3.0F, (b, a, detail) -> Beast.draw(b, a, detail, Fogjaw::new));
	}
}
