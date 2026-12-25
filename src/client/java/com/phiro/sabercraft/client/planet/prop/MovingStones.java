package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.DeepTiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;

/**
 * Phase 34: stones of the old halls that do not stay where they are (the props are baked into the
 * land and cannot move): a block that belongs onto a pier, a lintel, a piece of the vault.
 */
public final class MovingStones {
	private static final int PALE = 0xFFF4F0FF;
	private static final int BRASS = 0xFFE0CC9C;

	private MovingStones() {
	}

	/** {@code block} (1.6 wide, 1.7 high), {@code lintel} (7 long, 2 high, 4 deep, its foot at 0), {@code rock:n} (a piece of the vault). */
	public static void draw(MeshBuilder b, String kind, int detail) {
		int colon = kind.indexOf(':');
		String name = colon < 0 ? kind : kind.substring(0, colon);
		int number = 0;

		if (colon >= 0) {
			try {
				number = Integer.parseInt(kind.substring(colon + 1));
			} catch (NumberFormatException e) {
				number = kind.hashCode();
			}
		}

		Kit k = new Kit(b, number);

		switch (name) {
			case "lintel" -> lintel(k);
			case "rock" -> rock(k, detail);
			case "pier" -> pier(k);
			default -> block(k);
		}
	}

	/** The same mark on top as on the pier it belongs to, a groove round its foot, worn edges. */
	private static void block(Kit k) {
		k.mat(DeepTiles.CHOIR_WORN).bev(-0.8, 0.0, -0.8, 0.8, 0.3, 0.8, 0.05);
		k.mat(DeepTiles.CHOIR, PALE).scale(2).bev(-0.74, 0.3, -0.74, 0.74, 1.5, 0.74, 0.06, Kit.SIDES);
		k.mat(DeepTiles.CHOIR_WORN).scale(1).bev(-0.8, 1.46, -0.8, 0.8, 1.7, 0.8, 0.05);

		for (int i = 0; i < 4; i++) {
			k.at(0, 0, 0, i * 90);
			k.mat(DeepTiles.GOLD, BRASS).box(-0.5, 0.86, 0.742, 0.5, 0.92, 0.756);
			k.at(0, 0.89, 0.75, 0, 90, 0).disc(0, 0.012, 0, 0.17, 10, true).end();
			k.end();
		}

		k.mat(DeepTiles.GOLD_LIGHT, 0xFFFFF0CC).disc(0, 1.712, 0, 0.42, 14, true);
		k.mat(DeepTiles.CHOIR_WORN).disc(0, 1.718, 0, 0.27, 14, true);
	}

	private static void lintel(Kit k) {
		k.mat(DeepTiles.CHOIR_WORN).scale(2).bev(-3.5, 0.0, -2.0, 3.5, 2.0, 2.0, 0.09, Kit.ALL);
		int[] tiles = {DeepTiles.RELIEF_2, DeepTiles.RELIEF_5, DeepTiles.RELIEF_4};
		k.scale(1);

		for (int side = 0; side < 2; side++) {
			k.at(0, 0, 0, side * 180);

			for (int i = 0; i < 3; i++) {
				k.mat(tiles[(i + side) % 3], 0xFFF6F2FF).onSouth(-2.9 + i * 2.0, 0.2, -1.1 + i * 2.0, 1.8, 2.008, 0, 0, 1, 1);
			}

			k.mat(DeepTiles.GOLD, 0xFFC8B48A).box(-3.3, 0.08, 2.0, 3.3, 0.14, 2.02);
			k.end();
		}

		// The crack that goes through it.
		k.mat(DeepTiles.CHOIR_WORN, 0xFF2A2830);
		k.beam(0.5, 0.0, 2.02, 0.9, 1.1, 2.02, 0.05, 0.03).beam(0.9, 1.1, 2.02, 0.4, 2.0, 2.02, 0.05, 0.03);
		k.beam(-0.5, 0.0, -2.02, -0.9, 1.1, -2.02, 0.05, 0.03).beam(-0.9, 1.1, -2.02, -0.4, 2.0, -2.02, 0.05, 0.03);
	}

	/** The head of a pier as it comes up: 3 by 3, its top at 0 (a hair wider than the blocks it grows out of). */
	private static void pier(Kit k) {
		k.mat(DeepTiles.CHOIR_WORN).scale(2).bev(-1.52, -3.4, -1.52, 1.52, 0.0, 1.52, 0.04, Kit.SIDES);
		k.mat(DeepTiles.CHOIR).bev(-1.52, -0.3, -1.52, 1.52, 0.01, 1.52, 0.04);
		k.scale(1);

		for (int i = 0; i < 4; i++) {
			k.at(0, 0, 0, i * 90);
			k.mat(DeepTiles.RELIEF_2, 0xFFF6F2FF).onSouth(-1.0, -1.5, 1.0, -0.5, 1.53, 0, 0, 1, 1);
			k.end();
		}

		k.mat(DeepTiles.GOLD_LIGHT, 0xFFFFF0CC).disc(0, 0.022, 0, 0.42, 14, true);
	}

	/** The hilt of a lightsaber on its side, lit or not: what one has let go of. */
	public static void hilt(MeshBuilder b, boolean lit) {
		Kit k = new Kit(b, 0);
		k.mat(PeopleTiles.METAL, 0xFFD0D4DA).box(-0.028, 0.0, -0.13, 0.028, 0.056, 0.16);
		k.mat(PeopleTiles.LEATHER, 0xFF34363C).box(-0.033, -0.004, -0.09, 0.033, 0.061, 0.07);
		k.mat(PeopleTiles.METAL, 0xFFE8C878).box(-0.036, -0.006, 0.075, 0.036, 0.063, 0.097);
		k.mat(PeopleTiles.METAL, 0xFF9A9EA6).box(-0.036, -0.006, 0.14, 0.036, 0.063, 0.172);

		if (lit) {
			k.mat(DeepTiles.GOLD_LIGHT, 0xFFBFE2FF).box(-0.02, 0.008, 0.172, 0.02, 0.048, 1.12);
		}
	}

	private static void rock(Kit k, int detail) {
		double s = 0.5 + 0.35 * k.r(1);
		k.mat(k.r(2) < 0.5 ? DeepTiles.CHOIR_WORN : DeepTiles.CHOIR, 0xFFD8D4E2).rock(0, s * 0.6, 0, s, s * 0.7, s * 0.85, 3 + k.v, true);

		if (detail > 1) {
			k.rock(s * 1.3, 0.16, s * 0.4, 0.2, 0.16, 0.24, 7 + k.v, true);
		}
	}
}
