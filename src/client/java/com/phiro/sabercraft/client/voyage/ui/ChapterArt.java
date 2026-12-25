package com.phiro.sabercraft.client.voyage.ui;

/** Phase 34: the pictures of the chapters, drawn as they are looked at: they move a little. */
final class ChapterArt {
	private static final int SALT = Sheet.SALT;
	private static final int LAMP = Sheet.LAMP;

	private ChapterArt() {
	}

	static void draw(Ink ink, int chapter, float x0, float y0, float x1, float y1, float time, float near) {
		ink.clip(x0, y0, x1, y1);

		if (chapter == 1) {
			shadow(ink, x0, y0, x1, y1, time, near);
		} else {
			sea(ink, x0, y0, x1, y1, time, near);
		}

		ink.unclip();
	}

	private static float part(int n) {
		return Glass.part(n);
	}

	/** Space: a great wedge of a ship across the stars, and a small one on its way there. */
	private static void shadow(Ink ink, float x0, float y0, float x1, float y1, float time, float near) {
		float w = x1 - x0;
		float h = y1 - y0;
		ink.fall(x0, y0, x1, y1, Ink.tone(0x040812, 1.0F), Ink.tone(0x0E1C30, 1.0F));
		ink.glow(x0 + w * 0.78F, y0 + h * 0.22F, h * 0.9F, Ink.tone(0x2A5A8C, 0.30F));

		for (int i = 0; i < 90; i++) {
			float x = x0 + part(i * 5 + 1) * w;
			float y = y0 + part(i * 5 + 2) * h;
			float twinkle = 0.55F + 0.45F * (float) Math.sin(time * (0.6F + part(i * 5 + 3) * 1.6F) + i);
			ink.spot(x, y, 0.35F + part(i * 5 + 4) * 0.5F, Ink.tone(0xDDEBFF, (0.25F + 0.6F * part(i * 5 + 5)) * twinkle));
		}

		// A world below, its rim in the light.
		float px = x0 + w * 0.10F;
		float py = y0 + h * 1.72F;
		float pr = h * 1.05F;
		ink.band(px, py, pr, pr + h * 0.10F, -120.0F, 0.0F, Ink.tone(0x6FC4FF, 0.45F), Ink.tone(0x6FC4FF, 0.0F));
		ink.disc(px, py, pr, Ink.tone(0x04101C, 1.0F), Ink.tone(0x0C2A44, 1.0F));
		ink.arc(px, py, pr, -110.0F, -10.0F, 1.0F, Ink.tone(0xBFE6FF, 0.7F));

		// The ship: a long wedge seen from ahead and below, layer upon layer, with its lights.
		float drift = (float) Math.sin(time * 0.13F) * 2.0F;
		float sx = x0 + w * 0.93F + drift;
		float sy = y0 + h * 0.39F;
		float long_ = w * 0.80F;
		float tall = Math.min(h * 0.28F, w * 0.19F);
		ink.area(new float[] {sx - long_, sy + tall * 0.34F, sx + w * 0.2F, sy - tall * 0.34F, sx + w * 0.2F, sy + tall * 0.16F}, Ink.tone(0x3A4857, 1.0F));
		ink.area(new float[] {sx - long_, sy + tall * 0.34F, sx + w * 0.2F, sy + tall * 0.16F, sx + w * 0.2F, sy + tall * 0.86F}, Ink.tone(0x1A2531, 1.0F));
		ink.line(sx - long_, sy + tall * 0.34F, sx + w * 0.2F, sy + tall * 0.16F, 0.9F, Ink.tone(0x9DB4C8, 0.75F));
		ink.area(new float[] {sx - long_ * 0.46F, sy + tall * 0.02F, sx + w * 0.2F, sy - tall * 0.72F, sx + w * 0.2F, sy - tall * 0.24F}, Ink.tone(0x475666, 1.0F));
		ink.area(new float[] {sx - long_ * 0.14F, sy - tall * 0.40F, sx - long_ * 0.12F, sy - tall * 0.92F, sx - long_ * 0.05F, sy - tall * 0.98F, sx - long_ * 0.03F, sy - tall * 0.44F}, Ink.tone(0x475666, 1.0F));
		ink.area(new float[] {sx - long_ * 0.17F, sy - tall * 0.92F, sx + long_ * 0.02F, sy - tall * 1.02F, sx + long_ * 0.02F, sy - tall * 1.18F, sx - long_ * 0.17F, sy - tall * 1.10F}, Ink.tone(0x55667A, 1.0F));
		ink.spot(sx - long_ * 0.135F, sy - tall * 1.20F, tall * 0.075F, Ink.tone(0x55667A, 1.0F));
		ink.spot(sx - long_ * 0.03F, sy - tall * 1.25F, tall * 0.075F, Ink.tone(0x55667A, 1.0F));

		for (int i = 0; i < 70; i++) {
			float t = 0.10F + 0.9F * part(i * 7 + 400);
			float down = part(i * 7 + 401);
			float x = sx - long_ + (long_ + w * 0.2F) * t;
			float top = sy + tall * (0.34F - 0.18F * t);
			float low = sy + tall * (0.34F + 0.52F * t);
			ink.spot(x, top + (low - top) * (0.14F + 0.7F * down), 0.4F, Ink.tone(i % 9 == 0 ? 0xFF8A70 : 0xFFF0C8, 0.35F + 0.45F * part(i * 7 + 402)));
		}

		// Its beam looks for something.
		float sweep = (float) Math.sin(time * 0.42F) * 0.10F;
		float bx = sx - long_ * 0.34F;
		float by = sy + tall * 0.50F;
		float ex = x0 + w * (0.40F + sweep);
		ink.quad(bx, by, Ink.tone(0x9FD8FF, 0.38F + 0.14F * near), bx + 3.0F, by, Ink.tone(0x9FD8FF, 0.38F + 0.14F * near), ex + h * 0.24F, y1 + 4.0F, Ink.tone(0x9FD8FF, 0.0F), ex - h * 0.14F, y1 + 4.0F, Ink.tone(0x9FD8FF, 0.0F));

		// The small one: a disc with its engines burning, just outside the light.
		float fx = x0 + w * (0.20F + 0.012F * (float) Math.sin(time * 0.7F));
		float fy = y0 + h * (0.66F + 0.012F * (float) Math.sin(time * 1.1F));
		float s = h * 0.055F;
		ink.push().move(fx, fy).turn(-17.0F);
		ink.sweep(-s * 5.0F, -s * 0.30F, -s * 0.8F, s * 0.30F, Ink.tone(0x6FC8FF, 0.0F), Ink.tone(0x9FE0FF, 0.75F + 0.2F * (float) Math.sin(time * 17.0F)));
		ink.push().scale(1.0F, 0.42F);
		ink.spot(0.0F, 0.0F, s, Ink.tone(0x8E9AA4, 1.0F));
		ink.ring(0.0F, 0.0F, s, s * 0.14F, Ink.tone(0xD8E4EC, 0.9F));
		ink.pop();
		ink.area(new float[] {s * 0.5F, -s * 0.34F, s * 1.6F, -s * 0.22F, s * 1.6F, -s * 0.06F, s * 0.6F, -s * 0.04F}, Ink.tone(0x8E9AA4, 1.0F));
		ink.area(new float[] {s * 0.5F, s * 0.34F, s * 1.6F, s * 0.22F, s * 1.6F, s * 0.06F, s * 0.6F, s * 0.04F}, Ink.tone(0x77838D, 1.0F));
		ink.pop();
		ink.glow(fx - s, fy + s * 0.3F, s * 3.0F, Ink.tone(0x6FC8FF, 0.30F));
		ink.fall(x0, y1 - h * 0.22F, x1, y1, 0, Ink.tone(0x03070C, 0.55F));
	}

	/** Evening on a coast without water: a light on a rock, a town that lights its lamps, fog that comes in. */
	private static void sea(Ink ink, float x0, float y0, float x1, float y1, float time, float near) {
		float w = x1 - x0;
		float h = y1 - y0;
		float line = y0 + h * 0.60F;
		ink.fall(x0, y0, x1, y0 + h * 0.34F, Ink.tone(0x0B1B33, 1.0F), Ink.tone(0x2B4A63, 1.0F));
		ink.fall(x0, y0 + h * 0.34F, x1, line + h * 0.06F, Ink.tone(0x2B4A63, 1.0F), Ink.tone(0xE09A5C, 1.0F));

		for (int i = 0; i < 26; i++) {
			ink.spot(x0 + part(i * 4 + 900) * w, y0 + part(i * 4 + 901) * h * 0.28F, 0.4F, Ink.tone(0xE6F0FF, 0.25F + 0.35F * (0.5F + 0.5F * (float) Math.sin(time * 0.9F + i * 2.0F))));
		}

		// The sun, large and tired, and the small one that follows it.
		float sx = x0 + w * 0.60F;
		float sy = line - h * 0.06F;
		ink.glow(sx, sy, h * 0.75F, Ink.tone(0xFFB468, 0.55F));
		ink.spot(sx, sy, h * 0.13F, Ink.tone(0xFFE2B0, 1.0F));
		ink.spot(sx + h * 0.27F, sy - h * 0.16F, h * 0.030F, Ink.tone(0xFFD0A0, 1.0F));

		for (int i = 0; i < 5; i++) {
			float cy = y0 + h * (0.24F + i * 0.058F);
			float cx = x0 + ((part(i + 950) + time * 0.004F * (1.0F + i * 0.3F)) % 1.4F - 0.2F) * w;
			float cw = w * (0.10F + 0.14F * part(i + 960));
			ink.sweep(cx - cw, cy, cx, cy + 1.4F, Ink.tone(0xFFD6A8, 0.0F), Ink.tone(0xFFD6A8, 0.30F));
			ink.sweep(cx, cy, cx + cw, cy + 1.4F, Ink.tone(0xFFD6A8, 0.30F), Ink.tone(0xFFD6A8, 0.0F));
		}

		// Far ribs of something that once swam here.
		for (int i = 0; i < 6; i++) {
			float rx = x0 + w * (0.76F + i * 0.034F);
			float rh = h * (0.17F - Math.abs(i - 2.2F) * 0.026F);
			ink.arc(rx - rh * 0.5F, line + h * 0.03F, rh, -75.0F, 4.0F, 1.1F, Ink.tone(0x3A3A44, 0.8F));
		}

		// The fog: bands of waves, and a shadow that passes in it.
		int bands = 6;

		for (int band = 0; band < bands; band++) {
			float by = line + band * h * 0.068F;
			int top = Ink.mix(0xC9A98A, 0x1F6B6A, band / (float) (bands - 1));
			int low = Ink.mix(0x5E8F8C, 0x07262B, band / (float) (bands - 1));

			if (band == 3) {
				float t = time * 0.012F % 1.0F;
				float bx = x0 + w * (1.25F - 1.5F * t);
				float bs = h * 0.13F;
				ink.push().move(bx, by + h * 0.05F).turn((float) Math.sin(time * 0.5F) * 2.0F);
				ink.area(new float[] {-bs * 1.5F, 0.0F, -bs * 0.6F, -bs * 0.34F, bs * 0.6F, -bs * 0.26F, bs * 1.6F, 0.0F, bs * 0.4F, bs * 0.3F, -bs * 0.7F, bs * 0.3F}, Ink.tone(0x05262B, 0.55F));
				ink.area(new float[] {bs * 1.4F, 0.0F, bs * 2.0F, -bs * 0.42F, bs * 1.8F, 0.0F, bs * 2.0F, bs * 0.34F}, Ink.tone(0x05262B, 0.55F));

				for (int i = 0; i < 5; i++) {
					ink.spot(-bs * 0.9F + i * bs * 0.4F, bs * 0.02F, 0.55F, Ink.tone(0x9FF8EA, 0.8F));
				}

				ink.pop();
			}

			int n = 26;

			for (int i = 0; i < n; i++) {
				float ax = x0 + w * i / n;
				float cx = x0 + w * (i + 1) / n;
				float ya = by + wave(ax, band, time) * h * 0.013F;
				float yb = by + wave(cx, band, time) * h * 0.013F;
				float to = y1 + 1.0F;
				ink.quad(ax, ya, Ink.tone(top, 0.75F), cx, yb, Ink.tone(top, 0.75F), cx, to, Ink.tone(low, 0.60F), ax, to, Ink.tone(low, 0.60F));
			}
		}

		ink.glow(sx, line + h * 0.10F, h * 0.36F, Ink.tone(0xFFC890, 0.26F));

		// The rock and its light.
		float lx = x0 + w * 0.24F;
		float ly = line + h * 0.04F;
		float turn = time * 0.45F;
		float gone = (float) Math.sin(turn);
		float wide = Math.abs((float) Math.cos(turn));
		float top = y0 + h * 0.215F;
		float reach = w * 0.9F * gone;
		float beam = 0.30F * (0.35F + 0.65F * Math.abs(gone)) + 0.08F * near;
		ink.quad(lx, top - 1.0F, Ink.tone(0xFFE2A8, beam), lx, top + 1.0F, Ink.tone(0xFFE2A8, beam), lx + reach, top + h * (0.10F + 0.05F * wide), Ink.tone(0xFFE2A8, 0.0F), lx + reach, top - h * (0.06F + 0.05F * wide),
				Ink.tone(0xFFE2A8, 0.0F));
		ink.area(new float[] {lx - h * 0.34F, ly + h * 0.12F, lx - h * 0.18F, ly - h * 0.05F, lx + h * 0.02F, ly - h * 0.09F, lx + h * 0.17F, ly - h * 0.02F, lx + h * 0.30F, ly + h * 0.12F}, Ink.tone(0x0D1C22, 1.0F));
		// (Fog round its foot.)
		for (int i = 0; i < 18; i++) {
			float ax = lx + h * (-0.46F + 0.9F * i / 18.0F);
			float cx = lx + h * (-0.46F + 0.9F * (i + 1) / 18.0F);
			float fa = (float) Math.sin(Math.PI * i / 18.0) * 0.85F;
			float fb = (float) Math.sin(Math.PI * (i + 1) / 18.0) * 0.85F;
			float ya = ly + h * 0.05F + wave(ax, 7, time) * h * 0.014F;
			float yb = ly + h * 0.05F + wave(cx, 7, time) * h * 0.014F;
			int tone = Ink.mix(0x8FA79A, 0x4F8A88, 0.5F);
			ink.quad(ax, ya, Ink.tone(tone, 0.0F), cx, yb, Ink.tone(tone, 0.0F), cx, ly + h * 0.125F, Ink.tone(tone, fb), ax, ly + h * 0.125F, Ink.tone(tone, fa));
			ink.quad(ax, ly + h * 0.125F, Ink.tone(tone, fa), cx, ly + h * 0.125F, Ink.tone(tone, fb), cx, ly + h * 0.20F, Ink.tone(tone, 0.0F), ax, ly + h * 0.20F, Ink.tone(tone, 0.0F));
		}

		ink.area(new float[] {lx - h * 0.042F, ly - h * 0.06F, lx - h * 0.028F, top + h * 0.03F, lx + h * 0.028F, top + h * 0.03F, lx + h * 0.042F, ly - h * 0.06F}, Ink.tone(0x13262D, 1.0F));
		ink.fill(lx - h * 0.040F, top + h * 0.020F, lx + h * 0.040F, top + h * 0.036F, Ink.tone(0x0D1C22, 1.0F));
		ink.area(new float[] {lx - h * 0.034F, top - h * 0.03F, lx, top - h * 0.075F, lx + h * 0.034F, top - h * 0.03F}, Ink.tone(0x0D1C22, 1.0F));
		ink.fill(lx - h * 0.020F, top - h * 0.03F, lx + h * 0.020F, top + h * 0.02F, Ink.tone(0xFFE9B8, 1.0F));
		ink.glow(lx, top, h * (0.16F + 0.06F * wide), Ink.tone(LAMP, 0.9F));

		// The quay in front: a roof that was a hull once, masts, a lamp somebody has lit.
		float q = y1 - h * 0.13F;
		ink.area(new float[] {x1 - w * 0.40F, y1 + 1.0F, x1 - w * 0.40F, q + h * 0.02F, x1 + 1.0F, q, x1 + 1.0F, y1 + 1.0F}, Ink.tone(0x061014, 1.0F));
		ink.area(new float[] {x1 - w * 0.17F, q + 1.0F, x1 - w * 0.17F, q - h * 0.11F, x1 - w * 0.13F, q - h * 0.20F, x1 - w * 0.02F, q - h * 0.23F, x1 + 1.0F, q - h * 0.19F, x1 + 1.0F, q + 1.0F}, Ink.tone(0x081519, 1.0F));
		ink.fill(x1 - w * 0.12F, q - h * 0.10F, x1 - w * 0.095F, q - h * 0.045F, Ink.tone(0xFFC878, 0.9F));
		ink.fill(x1 - w * 0.06F, q - h * 0.10F, x1 - w * 0.035F, q - h * 0.045F, Ink.tone(0xFFC878, 0.75F));

		for (int i = 0; i < 3; i++) {
			float mx = x1 - w * (0.36F - i * 0.022F);
			ink.line(mx, q + h * 0.02F, mx + w * 0.004F, q - h * (0.18F + 0.05F * i), 0.9F, Ink.tone(0x061014, 1.0F));
		}

		float px = x1 - w * 0.245F;
		float f = 0.9F + 0.1F * (float) Math.sin(time * 9.0F) * (float) Math.sin(time * 3.7F);
		ink.line(px, q + 1.0F, px, q - h * 0.26F, 1.3F, Ink.tone(0x061014, 1.0F));
		ink.line(px, q - h * 0.26F, px - h * 0.05F, q - h * 0.27F, 1.0F, Ink.tone(0x061014, 1.0F));
		ink.glow(px - h * 0.05F, q - h * 0.235F, h * (0.20F + 0.06F * near) * f, Ink.tone(LAMP, 0.95F));
		ink.spot(px - h * 0.05F, q - h * 0.235F, h * 0.018F, Ink.tone(0xFFF2D0, 1.0F));
		ink.fall(x0, y1 - h * 0.16F, x1, y1, 0, Ink.tone(0x03090B, 0.5F));
		ink.line(x0, y0, x1, y0, 0.6F, Ink.tone(SALT, 0.1F));
	}

	private static float wave(float x, int band, float time) {
		return (float) (Math.sin(x * 0.045 + time * (0.5 + band * 0.12) + band * 1.7) + 0.6 * Math.sin(x * 0.11 - time * 0.4 + band * 2.9));
	}
}
