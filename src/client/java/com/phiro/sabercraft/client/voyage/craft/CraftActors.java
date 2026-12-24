package com.phiro.sabercraft.client.voyage.craft;

import com.phiro.sabercraft.client.voyage.ActorModels;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.vehicle.RideClient;
import com.phiro.sabercraft.voyage.Vehicles;

/** Phase 34: ships, boats and speeders among the actors. */
public final class CraftActors {
	private CraftActors() {
	}

	public static void init() {
		ActorModels.add("speeder", 128.0F, (b, a, detail) -> {
			// (The player sits on it: then it is drawn where the player is.)
			if (!a.key().equals(Vehicles.SPEEDER) || !RideClient.riding()) {
				Speeder.draw(b, number(a), a.speed < 0.03F ? 0.0F : 0.25F + 0.75F * a.progress(), a.speed > 0.03F && Lamps.on(), detail, a.time);
			}
		});
		ActorModels.add("fogboat", 160.0F, (b, a, detail) -> Boats.fogboat(b, Math.min(1.0F, a.speed * 2.0F), Lamps.on(), detail, a.time, 0.0F));
		ActorModels.add("skiff", 200.0F, (b, a, detail) -> Boats.skiff(b, number(a), Math.min(1.0F, a.speed * 1.5F), Lamps.on(), detail, a.time));
	}

	/** The number after the colon of its look. */
	static int number(ActorView a) {
		try {
			return a.variant.isEmpty() ? 0 : Integer.parseInt(a.variant);
		} catch (NumberFormatException e) {
			return a.variant.hashCode();
		}
	}
}
