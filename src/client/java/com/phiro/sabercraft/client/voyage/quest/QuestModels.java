package com.phiro.sabercraft.client.voyage.quest;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.client.planet.prop.MovingStones;
import com.phiro.sabercraft.client.voyage.ActorModels;

/**
 * Phase 34: things a mission needs as actors. {@code prop:<id>} or {@code prop:<id>:<variant>} is any
 * prop of the land, so that it can be carried, moved or taken away; {@code stone:<kind>} see
 * {@link MovingStones}; {@code hat}; {@code hilt} and {@code hilt:lit} is a lightsaber that nobody holds.
 */
public final class QuestModels {
	private QuestModels() {
	}

	public static void init() {
		ActorModels.add("prop", 72.0F, 3.0F, (b, a, detail) -> {
			int colon = a.variant.indexOf(':');
			PropModels.Model model = PropModels.of(colon < 0 ? a.variant : a.variant.substring(0, colon));

			if (model != null) {
				model.draw(b, colon < 0 ? 0 : number(a.variant.substring(colon + 1)));
			}
		});
		ActorModels.add("hilt", 48.0F, 1.4F, (b, a, detail) -> MovingStones.hilt(b, a.variant.equals("lit")));
		ActorModels.add("hat", 48.0F, 0.5F, (b, a, detail) -> hat(b));
		ActorModels.add("stone", 96.0F, 4.5F, (b, a, detail) -> MovingStones.draw(b, a.variant, detail));
	}

	/** A gentleman's hat, size fifty-eight, brushed every morning. */
	private static void hat(MeshBuilder b) {
		b.layer(MeshBuilder.Layer.SOLID).worldLight().fit(ShipsTiles.LEATHER).twoSided(true).colour(0x6E6A66);
		b.can(new Vector3f(0.0F, 0.015F, 0.0F), new Vector3f(0.0F, 0.022F, 0.0F), 0.205F, 0.20F, 16, 2.0F, true, true);
		b.can(new Vector3f(0.0F, 0.03F, 0.0F), new Vector3f(0.0F, 0.13F, 0.0F), 0.118F, 0.10F, 14, 2.0F, false, true);
		b.colour(0x2E2A2A).can(new Vector3f(0.0F, 0.036F, 0.0F), new Vector3f(0.0F, 0.030F, 0.0F), 0.122F, 0.119F, 14, 2.0F, false, false);
		b.twoSided(false).white();
	}

	private static int number(String text) {
		try {
			return Integer.parseInt(text);
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}
