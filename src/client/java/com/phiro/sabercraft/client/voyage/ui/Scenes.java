package com.phiro.sabercraft.client.voyage.ui;

/**
 * Phase 34: every ability as a small moving picture: a figure of light on a thin ground, doing it
 * again and again.
 */
final class Scenes {
	private static final int BODY = 0xDCE9E4;
	private static final int BLADE = 0x8CF5B0;
	private static final int FORCE = 0x4FD8C4;
	private static final int WARM = 0xF0B45A;
	private static final int FOE = 0xD8694E;

	private Scenes() {
	}

	private static float smooth(float a, float b, float v) {
		float t = Math.clamp((v - a) / (b - a), 0.0F, 1.0F);
		return t * t * (3.0F - 2.0F * t);
	}

	/** Up between a and b, down again between c and d. */
	private static float hump(float a, float b, float c, float d, float v) {
		return smooth(a, b, v) * (1.0F - smooth(c, d, v));
	}

	/**
	 * A figure standing with its feet at (x, y), {@code s} high. {@code lean}: forward; the arms and
	 * legs in degrees from straight down, forward positive.
	 */
	private static float[] figure(Ink ink, float x, float y, float s, float way, float lean, float arm1, float arm2, float leg1, float leg2, int tone) {
		float hip = y - s * 0.46F;
		float nx = x + way * s * 0.36F * (float) Math.sin(Math.toRadians(lean));
		float ny = hip - s * 0.36F * (float) Math.cos(Math.toRadians(lean));
		float w = s * 0.075F;
		limb(ink, x, hip, way, leg1, s * 0.24F, s * 0.24F, leg1 > 25 ? -25.0F : -6.0F, w, tone);
		limb(ink, x, hip, way, leg2, s * 0.24F, s * 0.24F, -8.0F, w, tone);
		ink.line(x, hip, nx, ny, w * 1.7F, tone);
		ink.spot(nx + way * s * 0.03F, ny - s * 0.115F, s * 0.085F, tone);
		float[] far = limb(ink, nx, ny + s * 0.03F, way, arm2, s * 0.18F, s * 0.17F, 14.0F, w * 0.9F, tone);
		float[] near = limb(ink, nx, ny + s * 0.03F, way, arm1, s * 0.18F, s * 0.17F, 14.0F, w * 0.9F, tone);
		return new float[] {near[0], near[1], far[0], far[1], nx, ny};
	}

	private static float[] limb(Ink ink, float x, float y, float way, float angle, float upper, float lower, float bend, float w, int tone) {
		double a = Math.toRadians(angle);
		double b = Math.toRadians(angle + bend);
		float mx = x + way * upper * (float) Math.sin(a);
		float my = y + upper * (float) Math.cos(a);
		float ex = mx + way * lower * (float) Math.sin(b);
		float ey = my + lower * (float) Math.cos(b);
		ink.line(x, y, mx, my, w, tone);
		ink.line(mx, my, ex, ey, w, tone);
		return new float[] {ex, ey};
	}

	private static void blade(Ink ink, float x, float y, float angle, float length, int rgb) {
		float ex = x + length * (float) Math.sin(Math.toRadians(angle));
		float ey = y - length * (float) Math.cos(Math.toRadians(angle));
		ink.line(x, y, ex, ey, length * 0.24F, Ink.tone(rgb, 0.18F));
		ink.line(x, y, ex, ey, length * 0.12F, Ink.tone(rgb, 0.5F));
		ink.line(x, y, ex, ey, length * 0.05F, Ink.tone(0xF4FFF6, 1.0F));
	}

	private static void ground(Ink ink, float x0, float x1, float y) {
		ink.thread(x0, x1, y, Ink.tone(BODY, 0.45F));
	}

	/** Draws the scene into a box. */
	static void draw(Ink ink, String id, float x0, float y0, float x1, float y1, float time) {
		float w = x1 - x0;
		float h = y1 - y0;
		float s = h * 0.56F;
		float g = y1 - h * 0.14F;
		float cx = (x0 + x1) / 2.0F;
		float t = time / 2.8F % 1.0F;
		int tone = Ink.tone(BODY, 0.92F);
		int foe = Ink.tone(FOE, 0.80F);

		switch (id) {
			case "skill.echo" -> {
				ground(ink, x0, x1, g);
				figure(ink, cx - w * 0.2F, g, s, 1, 0, 20, 5, 4, -4, tone);
				float on = hump(0.1F, 0.4F, 0.75F, 0.98F, t);
				ink.glow(cx + w * 0.18F, g - s * 0.5F, s * 0.8F, Ink.tone(FORCE, 0.35F * on));
				figure(ink, cx + w * 0.18F, g, s * 0.94F, -1, 0, 60 + 14 * (float) Math.sin(time * 2), 8, 4, -4, Ink.tone(FORCE, 0.65F * on));

				for (int i = 0; i < 3; i++) {
					float r = (t + i / 3.0F) % 1.0F;
					ink.arc(cx - w * 0.2F, g - s * 0.75F, s * (0.25F + r * 0.9F), -40, 40, 0.8F, Ink.tone(FORCE, 0.5F * (1 - r)));
				}
			}
			case "skill.push", "up.push2" -> {
				boolean strong = id.startsWith("up");
				ground(ink, x0, x1, g);
				float go = smooth(0.25F, 0.4F, t) * (1.0F - smooth(0.9F, 1.0F, t));
				float[] hand = figure(ink, cx - w * 0.26F, g, s, 1, 8 * go, 25 + 65 * go, 10 - 20 * go, 18 * go, -14 * go, tone);
				float flies = smooth(0.32F, 0.62F, t);

				for (int k = 0; k < (strong ? 2 : 1); k++) {
					figure(ink, cx + w * (0.04F + 0.12F * k) + flies * w * (strong ? 0.26F : 0.20F), g - hump(0.32F, 0.45F, 0.5F, 0.64F, t) * s * 0.28F, s * 0.92F, -1, -40 * flies, 40 * flies, 70 * flies,
							30 * flies, 50 * flies, Ink.tone(FOE, 0.8F * (1 - smooth(0.85F, 0.95F, t))));
				}

				float r = smooth(0.28F, 0.6F, t);

				for (int i = 0; i < (strong ? 4 : 3); i++) {
					ink.arc(hand[0], hand[1], w * (0.06F + 0.42F * Math.max(0, r - i * 0.09F)), strong ? -48 : -32, strong ? 48 : 32, 1.0F, Ink.tone(FORCE, 0.8F * (1 - r) * hump(0.26F, 0.3F, 0.55F, 0.62F, t)));
				}
			}
			case "skill.pull" -> {
				ground(ink, x0, x1, g);
				float go = hump(0.15F, 0.3F, 0.7F, 0.9F, t);
				float[] hand = figure(ink, cx - w * 0.26F, g, s, 1, -6 * go, 25 + 60 * go, 10, 12 * go, -14 * go, tone);
				float near = smooth(0.25F, 0.65F, t) * (1.0F - smooth(0.92F, 1.0F, t));
				float bx = cx + w * 0.32F - near * w * 0.34F;
				float by = g - s * 0.22F - near * s * 0.12F;
				ink.push().move(bx, by).turn(near * 60.0F);
				ink.fill(-s * 0.2F, -s * 0.2F, s * 0.2F, s * 0.2F, Ink.tone(WARM, 0.22F));
				ink.frame(-s * 0.2F, -s * 0.2F, s * 0.2F, s * 0.2F, Ink.tone(WARM, 0.9F));
				ink.line(-s * 0.2F, -s * 0.2F, s * 0.2F, s * 0.2F, 0.7F, Ink.tone(WARM, 0.6F));
				ink.pop();

				for (int i = 0; i < 5; i++) {
					float r = (time * 0.9F + i / 5.0F) % 1.0F;
					float px = bx + (hand[0] - bx) * r;
					float py = by + (hand[1] - by) * r + (float) Math.sin(r * 6 + i) * s * 0.06F;
					ink.spot(px, py, 0.9F, Ink.tone(FORCE, go * (float) Math.sin(r * Math.PI)));
				}
			}
			case "skill.leap", "up.leap2" -> {
				boolean far = id.startsWith("up");
				ink.across(x0 + w * 0.06F, cx - w * 0.14F, g, Ink.tone(BODY, 0.5F));
				ink.across(cx + w * 0.14F, x1 - w * 0.06F, g - s * (far ? 0.75F : 0.45F), Ink.tone(BODY, 0.5F));
				float go = smooth(0.2F, 0.62F, t);
				float px = cx - w * 0.28F + go * w * 0.56F;
				float up = (float) Math.sin(go * Math.PI) * s * (far ? 0.75F : 0.6F) + go * s * (far ? 0.75F : 0.45F);
				float bend = hump(0.2F, 0.35F, 0.5F, 0.62F, t);

				for (int i = 1; i < 9; i++) {
					float q = Math.max(0, go - i * 0.05F);
					float qx = cx - w * 0.28F + q * w * 0.56F;
					float qy = g - ((float) Math.sin(q * Math.PI) * s * (far ? 0.75F : 0.6F) + q * s * (far ? 0.75F : 0.45F)) - s * 0.4F;
					ink.spot(qx, qy, 1.2F, Ink.tone(FORCE, bend * 0.6F * (1 - i / 9.0F)));
				}

				figure(ink, px, g - up, s * 0.9F, 1, 14 * bend, -30 * bend + 10, 100 * bend, 60 * bend, -30 * bend, tone);
				ink.arc(cx - w * 0.28F, g, s * 0.5F * smooth(0.2F, 0.4F, t), 190, 350, 0.9F, Ink.tone(FORCE, 0.7F * (1 - smooth(0.2F, 0.45F, t)) * smooth(0.18F, 0.22F, t)));
			}
			case "skill.lamplight" -> {
				ground(ink, x0, x1, g);
				float on = hump(0.15F, 0.3F, 0.8F, 0.97F, t);
				float[] hand = figure(ink, cx, g, s, 1, 0, 40 + 125 * on, 12, 5, -5, tone);
				ink.glow(hand[0], hand[1] - s * 0.4F * on, s * 1.9F, Ink.tone(WARM, 0.55F * on));
				blade(ink, hand[0], hand[1], 70 - 70 * on, s * 0.62F, BLADE);

				for (int i = 0; i < 2; i++) {
					float side = i == 0 ? -1 : 1;
					float ex = cx + side * w * (0.24F + 0.17F * on);
					// Two that would rather be somewhere else.
					ink.line(ex, g - s * 0.2F, ex - side * s * 0.36F, g - s * 0.22F, s * 0.12F, Ink.tone(0x6E8A88, 0.75F));
					ink.spot(ex - side * s * 0.42F, g - s * 0.27F, s * 0.075F, Ink.tone(0x6E8A88, 0.75F));
					ink.line(ex, g - s * 0.2F, ex + side * s * 0.05F, g, 1.0F, Ink.tone(0x6E8A88, 0.75F));
					ink.line(ex - side * s * 0.3F, g - s * 0.2F, ex - side * s * 0.34F, g, 1.0F, Ink.tone(0x6E8A88, 0.75F));
				}
			}
			case "skill.focus", "up.focus2" -> {
				ground(ink, x0, x1, g);
				float[] hand = figure(ink, cx - w * 0.16F, g, s, 1, 4, 62, 48, 14, -12, tone);
				blade(ink, hand[0], hand[1], 28, s * 0.62F, BLADE);
				int many = id.equals("up.focus2") ? 2 : 1;

				for (int k = 0; k < many; k++) {
					float r = s * 0.24F;
					float px = cx + w * 0.17F + k * r * 1.5F;
					ink.ring(px, y0 + h * 0.34F, r, 0.8F, Ink.tone(BODY, 0.7F));
					ink.line(px, y0 + h * 0.34F, px + r * 0.7F * (float) Math.cos(time * 0.8F + k), y0 + h * 0.34F + r * 0.7F * (float) Math.sin(time * 0.8F + k), 1.0F, Ink.tone(WARM, 1.0F));
				}

				for (int i = 0; i < 3; i++) {
					float bx = x1 - w * 0.05F - (time * 0.07F + i * 0.34F) % 1.0F * w * 0.36F;
					ink.line(bx, g - s * (0.5F + 0.13F * i), bx + w * 0.07F, g - s * (0.5F + 0.13F * i), 1.4F, Ink.tone(FOE, 0.85F));
				}
			}
			case "up.wide" -> {
				ground(ink, x0, x1, g);
				float go = smooth(0.25F, 0.5F, t);
				float[] hand = figure(ink, cx, g, s, 1, 10 * go, 120 - 90 * go, 100 - 80 * go, 16, -16, tone);

				for (int i = 1; i < 14; i++) {
					float q = go - i * 0.035F;

					if (q > 0 && t < 0.7F) {
						ink.push().pale((1 - i / 14.0F) * (1 - smooth(0.5F, 0.7F, t)));
						ink.arc(cx, g - s * 0.62F, s * 0.78F, -85 + q * 170, -85 + (q + 0.035F) * 170, s * 0.15F, Ink.tone(BLADE, 0.5F));
						ink.pop();
					}
				}

				blade(ink, hand[0], hand[1], 5 + go * 130, s * 0.68F, BLADE);
			}
			case "up.riposte" -> {
				ground(ink, x0, x1, g);
				float block = hump(0.12F, 0.24F, 0.4F, 0.48F, t);
				float hit = hump(0.44F, 0.54F, 0.72F, 0.9F, t);
				float[] hand = figure(ink, cx - w * 0.13F, g, s, 1, 12 * hit, 45 + 50 * block + 40 * hit, 40 + 40 * block, 10 + 20 * hit, -14, tone);
				blade(ink, hand[0], hand[1], -10 + 95 * hit + 20 * block, s * 0.62F, BLADE);
				float[] other = figure(ink, cx + w * 0.16F, g, s, -1, -14 * hit, 60 + 60 * hump(0.05F, 0.2F, 0.36F, 0.5F, t), 20, 10, -12, foe);
				blade(ink, other[0], other[1], -20 - 30 * block, s * 0.6F, FOE);
				float spark = hump(0.2F, 0.24F, 0.28F, 0.4F, t);
				ink.glow(cx + w * 0.015F, g - s * 0.9F, s * 0.55F, Ink.tone(0xFFF2C8, 0.9F * spark));
			}
			case "up.return" -> {
				ground(ink, x0, x1, g);
				float go = smooth(0.1F, 0.4F, t);
				float back = smooth(0.42F, 0.7F, t);
				float[] hand = figure(ink, cx - w * 0.24F, g, s, 1, 0, 70, 55, 10, -10, tone);
				blade(ink, hand[0], hand[1], 8 + 18 * hump(0.38F, 0.42F, 0.45F, 0.6F, t), s * 0.62F, BLADE);
				float hx = hand[0] + s * 0.1F;
				float bx = t < 0.41F ? x1 - (x1 - hx) * go : hx + (cx + w * 0.3F - hx) * back;
				float by = g - s * 0.78F;
				boolean strong = t > 0.41F;
				ink.line(bx, by, bx + w * 0.08F, by, strong ? 2.4F : 1.3F, Ink.tone(strong ? WARM : FOE, 1 - smooth(0.68F, 0.74F, t)));
				ink.glow(hx, by, s * 0.5F, Ink.tone(0xFFF2C8, 0.9F * hump(0.38F, 0.42F, 0.44F, 0.55F, t)));
				float down = smooth(0.7F, 0.82F, t);
				figure(ink, cx + w * 0.3F, g, s * 0.92F, -1, -60 * down, 75 - 60 * down, 60, 10 + 30 * down, -10, Ink.tone(FOE, 0.8F * (1 - smooth(0.9F, 1.0F, t))));
				ink.glow(cx + w * 0.3F, by, s * 0.6F, Ink.tone(WARM, 0.8F * hump(0.68F, 0.72F, 0.74F, 0.9F, t)));
			}
			case "up.throw" -> {
				ground(ink, x0, x1, g);
				float go = (float) Math.sin(Math.clamp((t - 0.2F) / 0.6F, 0.0F, 1.0F) * Math.PI);
				boolean away = t > 0.2F && t < 0.8F;
				float[] hand = figure(ink, cx - w * 0.28F, g, s, 1, 6 * go, 60 + 30 * go, 10, 14, -12, tone);

				if (away) {
					float bx = hand[0] + go * w * 0.52F;
					ink.push().move(bx, hand[1] - go * s * 0.1F).turn(time * 900.0F % 360.0F);
					ink.disc(0, 0, s * 0.42F, Ink.tone(BLADE, 0.28F), Ink.tone(BLADE, 0.04F));
					ink.line(-s * 0.06F, 0, s * 0.42F, 0, s * 0.05F, Ink.tone(0xF4FFF6, 1.0F));
					ink.line(-s * 0.06F, 0, s * 0.42F, 0, s * 0.14F, Ink.tone(BLADE, 0.45F));
					ink.pop();
				} else {
					blade(ink, hand[0], hand[1], 30, s * 0.6F, BLADE);
				}

				ink.push().pale(0.8F);
				figure(ink, cx + w * 0.26F, g, s * 0.9F, -1, -26 * hump(0.42F, 0.52F, 0.7F, 0.9F, t), 50, 40, 8, -8, foe);
				ink.pop();
			}
			case "up.air" -> {
				ground(ink, x0, x1, g);
				float down = smooth(0.38F, 0.5F, t);
				float up = hump(0.05F, 0.3F, 0.38F, 0.5F, t) * s * 0.8F;
				float[] hand = figure(ink, cx, g - up, s, 1, 16 * down * (1 - smooth(0.8F, 1.0F, t)), 150 - 110 * down, 140 - 105 * down, 30 * (up > 1 ? 1 : 0.6F), -30, tone);
				blade(ink, hand[0], hand[1], 10 + 125 * down, s * 0.62F, BLADE);
				float r = smooth(0.48F, 0.85F, t);
				ink.push().move(cx, g).scale(1.0F, 0.28F);

				for (int i = 0; i < 2; i++) {
					ink.ring(0, 0, w * (0.05F + 0.36F * Math.max(0, r - i * 0.12F)), 2.2F, Ink.tone(BLADE, 0.8F * (1 - r) * smooth(0.47F, 0.5F, t)));
				}

				ink.pop();
			}
			default -> Icons.draw(ink, id, cx - h * 0.3F, y0 + h * 0.2F, h * 0.6F, tone, time);
		}
	}
}
