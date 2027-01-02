package com.phiro.sabercraft.client.voyage.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Phase 34: the grounds and bars of the displays that are not part of a story (ships, droids, blasters, abilities, the lift,
 * the one-time hints), in the same dark glass, thin salt lines and lamps as the words over the walked world ({@link HudArt}).
 */
public final class HudPlate {
	/** The colours of the words: what matters, what stands beside it, a lamp, something wrong, something ready. */
	public static final int WORDS = 0xFF000000 | Sheet.WORDS;
	public static final int QUIET = 0xFF9DB0B2;
	public static final int LAMP = 0xFF000000 | Sheet.LAMP;
	public static final int WRONG = 0xFFFF8068;
	public static final int READY = 0xFF8FD6A8;

	private HudPlate() {
	}

	private static int glass(float strong) {
		return Ink.tone(0x04141A, strong);
	}

	/** A plate that comes in from the left edge of the picture: it thins out to the right. */
	public static void left(GuiGraphicsExtractor graphics, float x0, float y0, float x1, float y1, float in) {
		Ink ink = new GameInk(graphics);
		float soft = Math.min(36.0F, (x1 - x0) * 0.35F);
		ink.fill(x0, y0, x1 - soft, y1, glass(0.68F * in));
		ink.sweep(x1 - soft, y0, x1, y1, glass(0.68F * in), glass(0.0F));
		ink.sweep(x0, y0, x1 - soft * 0.5F, y0 + ink.dot, Ink.tone(Sheet.LAMP, 0.7F * in), Ink.tone(Sheet.LAMP, 0.0F));
		ink.sweep(x0, y1 - ink.dot, x1 - soft * 0.5F, y1, Ink.tone(Sheet.SALT, 0.35F * in), Ink.tone(Sheet.SALT, 0.0F));
		ink.layer();
	}

	/** A plate in the middle of the picture: it thins out to both sides, a fine line above and below. */
	public static void middle(GuiGraphicsExtractor graphics, float x0, float y0, float x1, float y1, float in) {
		Ink ink = new GameInk(graphics);
		float soft = Math.min(28.0F, (x1 - x0) * 0.25F);
		float mid = (x0 + x1) / 2.0F;
		ink.sweep(x0 - soft * 0.5F, y0, x0 + soft * 0.5F, y1, glass(0.0F), glass(0.62F * in));
		ink.fill(x0 + soft * 0.5F, y0, x1 - soft * 0.5F, y1, glass(0.62F * in));
		ink.sweep(x1 - soft * 0.5F, y0, x1 + soft * 0.5F, y1, glass(0.62F * in), glass(0.0F));

		for (int i = 0; i < 2; i++) {
			float y = i == 0 ? y0 : y1 - ink.dot;
			int tint = i == 0 ? Sheet.LAMP : Sheet.SALT;
			float strong = (i == 0 ? 0.6F : 0.35F) * in;
			ink.sweep(x0, y, mid, y + ink.dot, Ink.tone(tint, 0.0F), Ink.tone(tint, strong));
			ink.sweep(mid, y, x1, y + ink.dot, Ink.tone(tint, strong), Ink.tone(tint, 0.0F));
		}

		ink.layer();
	}

	/** How much there is of something: a dark groove, its share in light, a brighter end. */
	public static void bar(GuiGraphicsExtractor graphics, float x, float y, float w, float h, float share, int rgb, float in) {
		Ink ink = new GameInk(graphics);
		share = Math.clamp(share, 0.0F, 1.0F);
		ink.fill(x - 1.0F, y - 1.0F, x + w + 1.0F, y + h + 1.0F, glass(0.55F * in));
		ink.fill(x, y, x + w, y + h, Ink.tone(Sheet.SALT, 0.14F * in));

		if (share > 0.0F) {
			float end = x + w * share;
			ink.sweep(x, y, end, y + h, Ink.tone(Ink.mix(0xFF000000 | rgb, 0xFF04141A, 0.45F), 0.95F * in), Ink.tone(rgb, 0.95F * in));
			ink.fill(Math.max(x, end - 1.0F), y, end, y + h, Ink.tone(Ink.mix(0xFF000000 | rgb, 0xFFFFFFFF, 0.6F), in));

			if (share < 1.0F) {
				ink.glow(end, y + h / 2.0F, h + 3.0F, Ink.tone(rgb, 0.35F * in));
			}
		}

		ink.layer();
	}

	/** A small lamp. */
	public static void lamp(GuiGraphicsExtractor graphics, float x, float y, int rgb, float strong) {
		Ink ink = new GameInk(graphics);
		ink.glow(x, y, 6.0F, Ink.tone(rgb, 0.45F * strong));
		ink.diamond(x, y, 2.0F, Ink.tone(rgb, strong));
		ink.layer();
	}
}
