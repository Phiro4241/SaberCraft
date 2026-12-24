package com.phiro.sabercraft.client.voyage.figure;

import java.util.Map;

import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;

/** Phase 34: everyone with a name of their own. */
final class Looks {
	private Looks() {
	}

	static void all(Map<String, Figures.Maker> to) {
		to.put("man", v -> test());
	}

	private static FigureModel test() {
		Build b = new Build();
		Wardrobe w = new Wardrobe(b).colours(0xD9A47C, 0x5A3A22, 0x5A7A8A);
		w.shirt(PeopleTiles.SHIRT, PeopleTiles.BACK, 0xD8CDB4);
		w.over(PeopleTiles.VEST, PeopleTiles.BACK, 0x3E7A78, 0.016F, -0.05F);
		w.belt(0x5A3A26, 0.026F, false);
		w.pouches(0x6A4A30, 0.026F, 3);
		w.sleeves(PeopleTiles.SLEEVE, 0xD8CDB4, 0.0F, 0.62F).bareArm(-1, 0.6F).bareArm(1, 0.6F).hands(0);
		w.legs(PeopleTiles.TROUSERS, 0x5A5248, 0.0F, 1.0F).boots(PeopleTiles.BOOT, 0x4A3626, 0.012F, 0.6F);
		w.head(PeopleTiles.FACE_PLAIN, 0, 1, 0, 1.0F).hair(Wardrobe.PART);
		return w.done();
	}
}
