package com.phiro.sabercraft.client.voyage.quest;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.client.planet.prop.MovingStones;
import com.phiro.sabercraft.client.voyage.ActorModels;

/**
 * Phase 34: things a mission needs as actors. {@code prop:<id>} or {@code prop:<id>:<variant>} is any
 * prop of the land, so that it can be carried, moved or taken away; {@code stone:<kind>} see
 * {@link MovingStones}; {@code hat}; {@code crumpled} is three sheets of a letter that did not work
 * out; {@code hilt} and {@code hilt:lit} is a lightsaber that nobody holds.
 */
public final class QuestModels {
	private QuestModels() {
	}

	public static void init() {
		SideModels.init();
		DroidEye.init();
		Pennants.init();
		GaleClient.init();
		ActorModels.add("prop", 72.0F, 3.0F, (b, a, detail) -> {
			int colon = a.variant.indexOf(':');
			PropModels.Model model = PropModels.of(colon < 0 ? a.variant : a.variant.substring(0, colon));

			if (model != null) {
				model.draw(b, colon < 0 ? 0 : number(a.variant.substring(colon + 1)));
			}
		});
		ActorModels.add("hilt", 48.0F, 1.4F, (b, a, detail) -> MovingStones.hilt(b, a.variant.equals("lit")));
		ActorModels.add("hat", 48.0F, 0.5F, (b, a, detail) -> hat(b));
		ActorModels.add("crumpled", 32.0F, 0.6F, (b, a, detail) -> crumpled(b));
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

	/** Three times the same first line, each time a little harder. */
	private static void crumpled(MeshBuilder b) {
		float[][] sheets = {{0.0F, 0.0F, 0.062F, 20.0F}, {0.19F, 0.05F, 0.052F, 75.0F}, {0.12F, -0.11F, 0.044F, 130.0F}};
		b.layer(MeshBuilder.Layer.SOLID).worldLight().fit(PeopleTiles.LINEN).colour(0xF0E6CC);

		for (float[] sheet : sheets) {
			float r = sheet[2];
			b.push().translate(sheet[0], r * 0.8F, sheet[1]).rotateY(sheet[3]).rotateZ(24.0F).rotateX(sheet[3] * 0.3F);
			b.box(-r * 0.78F, -r * 0.6F, -r * 0.7F, r * 0.78F, r * 0.62F, r * 0.7F);
			b.push().rotateY(41.0F).rotateX(37.0F).box(-r * 0.72F, -r * 0.66F, -r * 0.6F, r * 0.7F, r * 0.6F, r * 0.74F).pop();
			b.push().rotateZ(48.0F).rotateX(-22.0F).box(-r * 0.6F, -r * 0.74F, -r * 0.72F, r * 0.66F, r * 0.7F, r * 0.56F).pop();
			b.pop();
		}

		b.white();
	}

	private static int number(String text) {
		try {
			return Integer.parseInt(text);
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}
