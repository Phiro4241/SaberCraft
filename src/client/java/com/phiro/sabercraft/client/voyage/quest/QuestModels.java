package com.phiro.sabercraft.client.voyage.quest;

import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.client.planet.prop.MovingStones;
import com.phiro.sabercraft.client.voyage.ActorModels;

/**
 * Phase 34: things a mission needs as actors. {@code prop:<id>} or {@code prop:<id>:<variant>} is any
 * prop of the land, so that it can be carried, moved or taken away; {@code stone:<kind>} see
 * {@link MovingStones}; {@code hilt} and {@code hilt:lit} is a lightsaber that nobody holds.
 */
public final class QuestModels {
	private QuestModels() {
	}

	public static void init() {
		SideModels.init();
		DroidEye.init();
		ActorModels.add("prop", 72.0F, 3.0F, (b, a, detail) -> {
			int colon = a.variant.indexOf(':');
			PropModels.Model model = PropModels.of(colon < 0 ? a.variant : a.variant.substring(0, colon));

			if (model != null) {
				model.draw(b, colon < 0 ? 0 : number(a.variant.substring(colon + 1)));
			}
		});
		ActorModels.add("hilt", 48.0F, 1.4F, (b, a, detail) -> MovingStones.hilt(b, a.variant.equals("lit")));
		ActorModels.add("stone", 96.0F, 4.5F, (b, a, detail) -> MovingStones.draw(b, a.variant, detail));
	}

	private static int number(String text) {
		try {
			return Integer.parseInt(text);
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}
