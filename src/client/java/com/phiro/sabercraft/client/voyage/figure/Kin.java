package com.phiro.sabercraft.client.voyage.figure;

import com.phiro.sabercraft.client.interior.tiles.Folk2Tiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;

/**
 * Phase 34: heads of those in the harbour who are not human: the tide folk (fins, spots, round dark
 * eyes), the ridged folk (bony brows, yellow eyes), the tall quiet ones (long smooth heads) and the
 * whiskered ones (fur and a snout). All of our own making.
 */
final class Kin {
	static final int HUMAN = 0;
	static final int TIDE = 1;
	static final int RIDGE = 2;
	static final int TALL = 3;
	static final int WHISKER = 4;

	private Kin() {
	}

	/** What their bare skin is like: to be called before arms and hands are made. */
	static Wardrobe skin(Wardrobe w, int kin) {
		switch (kin) {
			case TIDE -> {
				w.skinTile = Folk2Tiles.SCALES;
				w.earTile = Folk2Tiles.SCALES;
			}
			case RIDGE -> {
				w.skinTile = PeopleTiles.LEATHER;
				w.earTile = PeopleTiles.LEATHER;
			}
			case TALL -> w.earTile = Folk2Tiles.SKIN_TALL;
			case WHISKER -> {
				w.skinTile = PeopleTiles.FUR;
				w.earTile = PeopleTiles.FUR;
				w.handTile = PeopleTiles.FUR;
			}
			default -> {
			}
		}

		return w;
	}

	/** Changes the body before anything is cut to it. */
	static Build body(Build b, int kin) {
		switch (kin) {
			case TIDE -> b.parts(0.98F, 1.0F, 1.0F);
			case RIDGE -> b.broad(1.1F);
			case TALL -> {
				b.size(1.06F).broad(0.84F);
				b.headH *= 1.16F;
				b.headW *= 0.9F;
				b.neck += 0.05F;
			}
			case WHISKER -> {
				b.size(0.9F).broad(1.16F);
				b.headW *= 1.06F;
			}
			default -> {
			}
		}

		return b;
	}

	/** The head: {@code mark} is the colour of fins, crest or muzzle; {@code n} makes small differences. */
	static Wardrobe head(Wardrobe w, int kin, int mark, int n) {
		switch (kin) {
			case TIDE -> tide(w, mark, n);
			case RIDGE -> ridge(w, mark, n);
			case TALL -> tall(w, mark, n);
			case WHISKER -> whisker(w, mark, n);
			default -> {
			}
		}

		return w;
	}

	private static void tide(Wardrobe w, int mark, int n) {
		w.head(PeopleTiles.FACE_GILL, -1, -1, 2, 0.0F).eyesAt(4, 0.5F, 0.53F, 0.3F);
		Tailor t = w.t.solid().on(Rig.HEAD).tint(mark).tile(Folk2Tiles.FIN);
		float hw = w.b.headW;
		float d = w.b.headD;
		float h = w.b.headH;

		// Fins where ears would be, spread backwards.
		for (int side = -1; side <= 1; side += 2) {
			int from = t.mid().quads();
			t.box(side * hw, h * 0.2F, -0.13F, side * (hw + 0.012F), h * 0.78F, 0.03F, Tailor.LEFT | Tailor.RIGHT);
			t.turn(from, 1, side * 34.0F, side * hw, h * 0.5F, 0.03F);
		}

		// The one along the head: high in front, or low and long.
		float up = n % 3 == 0 ? 0.13F : n % 3 == 1 ? 0.07F : 0.0F;

		if (up > 0.0F) {
			t.all().box(-0.007F, h - 0.01F, -d - 0.05F, 0.007F, h + up, d * (n % 3 == 0 ? 0.4F : 0.8F), Tailor.LEFT | Tailor.RIGHT);
			t.mid().on(Rig.HAIR1).box(-0.007F, -h * 0.1F, -d - 0.085F, 0.007F, h * 0.95F, -d, Tailor.LEFT | Tailor.RIGHT);
		} else {
			// Three soft barbels at the chin instead.
			t.near().tint(w.skin).tile(PeopleTiles.SKIN);

			for (int i = -1; i <= 1; i++) {
				t.block(i * 0.06F - 0.012F, -0.09F, d - 0.03F, i * 0.06F + 0.012F, 0.02F, d - 0.006F, 0.0F, 0.0F, 0.006F, 0.006F, Tailor.ALL);
			}
		}

		t.all().white();
	}

	private static void ridge(Wardrobe w, int mark, int n) {
		w.head(PeopleTiles.FACE_RIDGE, n % 2 == 0 ? 7 : 1, -1, 2, 0.0F);
		Tailor t = w.t.solid().on(Rig.HEAD).tint(mark).tile(PeopleTiles.LEATHER);
		float hw = w.b.headW;
		float d = w.b.headD;
		float h = w.b.headH;
		// The brow stands out over the eyes; plates run back over the head.
		t.mid().block(-hw * 1.03F, h * 0.63F, d - 0.02F, hw * 1.03F, h * 0.75F, d + 0.032F, 0.02F, 0.006F, 0.0F, 0.01F, Tailor.ALL);

		for (int i = 0; i < 4; i++) {
			float z = d * 0.8F - i * 0.115F;
			float x = hw * (0.6F - 0.07F * i);
			t.block(-x, h - 0.01F, z - 0.05F, x, h + 0.05F - 0.006F * i, z + 0.05F, 0.03F, 0.012F, 0.0F, 0.0F, Tailor.ALL);
		}

		if (n % 3 != 2) {
			// Horns at the jaw, or curved back from the temples.
			t.near().tint(0xD8CDB0).tile(PeopleTiles.WOOD);

			for (int side = -1; side <= 1; side += 2) {
				if (n % 3 == 0) {
					for (int i = 0; i < 3; i++) {
						t.block(side * (hw + 0.018F) - 0.018F, h * (0.08F + i * 0.13F), d * (0.62F - i * 0.32F) - 0.018F, side * (hw + 0.018F) + 0.018F, h * (0.08F + i * 0.13F) + 0.03F,
								d * (0.62F - i * 0.32F) + 0.018F, 0.01F, 0.01F, 0.0F, 0.0F, Tailor.ALL);
					}
				} else {
					t.bar(side * hw * 0.92F, h * 0.82F, 0.04F, side * (hw + 0.07F), h * 0.95F, -0.06F, 0.032F, 0.026F);
					t.bar(side * (hw + 0.07F), h * 0.95F, -0.06F, side * (hw + 0.06F), h * 1.14F, -0.16F, 0.026F, 0.008F);
				}
			}
		}

		t.all().white();
	}

	private static void tall(Wardrobe w, int mark, int n) {
		w.head(Folk2Tiles.FACE_TALL, -1, -1, 2, 0.0F).eyesAt(n % 3 == 1 ? 7 : 1, 0.5F, 0.5F, 0.29F);
		Tailor t = w.t.solid().on(Rig.HEAD).tint(mark).tile(PeopleTiles.SKIN);
		float hw = w.b.headW;
		float d = w.b.headD;
		float h = w.b.headH;
		// The head goes on backwards; soft tendrils or a comb hang from it.
		t.tint(w.skin).tile(Folk2Tiles.SKIN_TALL).block(-hw * 0.9F, h * 0.5F, -d - 0.085F, hw * 0.9F, h * 1.05F, -d + 0.03F, 0.02F, 0.03F, 0.02F, 0.03F, Tailor.ALL);
		// The brow rises to a rounded top.
		t.mid().block(-hw * 0.96F, h - 0.004F, -d * 0.98F, hw * 0.96F, h + 0.045F, d * 0.9F, 0.05F, 0.06F, 0.0F, 0.0F, Tailor.SIDES | Tailor.TOP).tile(PeopleTiles.SKIN).all();

		if (n % 2 == 0) {
			t.tint(mark);

			for (int i = -1; i <= 1; i++) {
				float x = i * hw * 0.55F;
				t.all().on(Rig.HAIR1).block(x - 0.032F, h * -0.12F, -d - 0.1F, x + 0.032F, h * 0.72F, -d - 0.036F, 0.0F, 0.0F, 0.004F, 0.004F, Tailor.ALL);
				t.mid().on(Rig.HAIR2).block(x - 0.028F, h * -0.62F, -d - 0.096F, x + 0.028F, h * -0.1F, -d - 0.04F, 0.0F, 0.0F, 0.014F, 0.014F, Tailor.ALL);
			}
		} else {
			t.mid().tint(mark).tile(Folk2Tiles.FIN);
			t.box(-0.006F, h * 0.6F, -d - 0.14F, 0.006F, h + 0.09F, d * 0.3F, Tailor.LEFT | Tailor.RIGHT);
		}

		// Pale marks on the brow, rings round the long neck.
		t.near().on(Rig.HEAD).tint(mark).plain();

		for (int i = 0; i < 3; i++) {
			t.block(-0.014F, h * (0.7F + i * 0.08F), d, 0.014F, h * (0.74F + i * 0.08F), d + 0.012F, 0.006F, 0.0F, 0.006F, 0.0F, Tailor.ALL);
		}

		t.on(Rig.CHEST).tint(0xC0A060);

		for (int i = 0; i < 2; i++) {
			t.box(-hw * 0.6F, w.b.torso + 0.008F + i * 0.026F, -d * 0.7F, hw * 0.6F, w.b.torso + 0.022F + i * 0.026F, d * 0.58F, Tailor.SIDES);
		}

		t.all().white();
	}

	private static void whisker(Wardrobe w, int mark, int n) {
		w.head(PeopleTiles.FUR, -1, -1, -1, 0.0F).eyesAt(4, 0.5F, 0.56F, 0.2F);
		Tailor t = w.t.solid().on(Rig.HEAD);
		float hw = w.b.headW;
		float d = w.b.headD;
		float h = w.b.headH;
		// The snout: pale, a dark nose, a mouth below it that opens; whiskers; small round ears.
		t.mid().tint(mark).cloth(PeopleTiles.FUR, 0.6F).block(-hw * 0.52F, h * 0.12F, d - 0.01F, hw * 0.52F, h * 0.46F, d + 0.075F, 0.02F, 0.014F, 0.0F, 0.0F, Tailor.ALL);
		t.tint(0x2A2424).plain().block(-0.036F, h * 0.38F, d + 0.05F, 0.036F, h * 0.49F, d + 0.092F, 0.006F, 0.0F, 0.012F, 0.0F, Tailor.ALL);
		t.near().tint(0x5A3430).when(FigureModel.SILENT).box(-0.05F, h * 0.2F, d + 0.074F, 0.05F, h * 0.215F, d + 0.077F, Tailor.FRONT);
		t.when(FigureModel.SPEAKS).tint(0x4A1C1C).box(-0.055F, h * 0.13F, d + 0.074F, 0.055F, h * 0.25F, d + 0.078F, Tailor.FRONT | Tailor.BOTTOM);
		t.when(FigureModel.ALWAYS).tint(0xE8E2D2);

		for (int side = -1; side <= 1; side += 2) {
			for (int i = 0; i < 2; i++) {
				t.bar(side * hw * 0.42F, h * (0.27F + i * 0.05F), d + 0.06F, side * hw * 1.25F, h * (0.22F + i * 0.13F), d + 0.03F, 0.003F);
			}
		}

		t.all().tint(w.skin).cloth(PeopleTiles.FUR, 0.6F);

		for (int side = -1; side <= 1; side += 2) {
			float x = side * hw * 0.92F;
			t.block(x - 0.05F, h * 0.86F, -0.05F, x + 0.05F, h + 0.045F, 0.012F, 0.014F, 0.006F, 0.0F, 0.0F, Tailor.ALL);
			t.near().tint(mark).box(x - 0.028F, h * 0.9F, 0.013F, x + 0.028F, h + 0.016F, 0.015F, Tailor.FRONT);
			t.all().tint(w.skin);
		}

		if (n % 2 == 0) {
			// A thick mane down the neck.
			t.mid().on(Rig.HEAD).tint(Tailor.shade(0xFF000000 | w.skin, 0.8F)).block(-hw * 0.7F, h * -0.05F, -d - 0.05F, hw * 0.7F, h + 0.03F, -d + 0.05F, 0.03F, 0.0F, 0.02F, 0.0F, Tailor.ALL);
		}

		t.all().white();
	}
}
