package com.phiro.sabercraft.client.voyage.ui;

/** Phase 34: a datapad just found, held in the hand to be read. */
final class ReadSheet extends Glass {
	private final String id;

	ReadSheet(String id) {
		this.id = id;
	}

	@Override
	protected void draw() {
		Ink ink = this.ink;
		this.dim(0.8F);
		float w = Math.min(260.0F, ink.width - 24.0F);
		String text = Words.of(this.id + ".text");
		String hand = Words.or(this.id + ".hand", "");
		float high = 58.0F + ink.split(text, w - 44.0F, BODY).size() * 10.0F + (hand.isEmpty() ? 0.0F : 12.0F + ink.split(hand, w - 54.0F, BODY).size() * 10.0F);
		float h = Math.min(high + 16.0F, ink.height - 34.0F);
		float x0 = ink.snap((ink.width - w) / 2.0F);
		float y0 = ink.snap((ink.height - h) / 2.0F - 6.0F + (1.0F - this.opening(0.0F, 0.3F)) * 16.0F);
		// The case: worn metal round a small bright pane.
		ink.fall(x0 + 5.0F, y0 + h, x0 + w - 5.0F, y0 + h + 8.0F, Ink.tone(0, 0.4F), 0);
		ink.glass(x0, y0, x0 + w, y0 + h, 8.0F, Ink.tone(0x3A4644, 1.0F), Ink.tone(0x1C2524, 1.0F));
		ink.edge(x0, y0, x0 + w, y0 + h, 8.0F, Ink.tone(SALT, 0.5F));
		ink.glass(x0 + 9.0F, y0 + 9.0F, x0 + w - 9.0F, y0 + h - 17.0F, 4.0F, Ink.tone(0x0A2A2E, 1.0F), Ink.tone(0x04161A, 1.0F));
		ink.edge(x0 + 9.0F, y0 + 9.0F, x0 + w - 9.0F, y0 + h - 17.0F, 4.0F, Ink.tone(TEAL, 0.4F));

		for (float y = y0 + 11.0F; y < y0 + h - 19.0F; y += 2.0F) {
			ink.across(x0 + 11.0F, x0 + w - 11.0F, y, Ink.tone(TEAL, 0.03F));
		}

		this.lamp(x0 + w / 2.0F, y0 + h - 8.0F, 2.2F, 1.0F);

		for (int i = 0; i < 5; i++) {
			ink.fill(x0 + 16.0F + i * 5.0F, y0 + h - 10.0F, x0 + 19.0F + i * 5.0F, y0 + h - 6.0F, Ink.tone(0x0A1213, 0.9F));
		}

		float off = this.area("text", x0 + 14.0F, y0 + 14.0F, x0 + w - 12.0F, y0 + h - 20.0F);
		float y = y0 + 16.0F - off;
		float show = this.time * 60.0F;
		y = this.heading(Words.of(this.id + ".title"), x0 + 20.0F, x0 + w - 20.0F, y) + 4.0F;

		for (String row : ink.split(text, w - 44.0F, BODY)) {
			// (It comes up line by line, as on an old pane.)
			if (show > 0.0F) {
				ink.text(row.substring(0, Math.min(row.length(), (int) show)), x0 + 20.0F, y, Ink.tone(0xBFF3E6, 1.0F), BODY);
			}

			show -= row.length();
			y += 10.0F;
		}

		if (!hand.isEmpty()) {
			y = ink.block(hand, x0 + 25.0F, y + 8.0F, w - 54.0F, Ink.tone(0xFFDDA6, 0.95F * this.opening(1.2F, 0.8F)), BODY);
		}

		this.endArea("text", y + 4.0F);
		this.keys(x0 + w - 2.0F, Math.min(ink.height - 12.0F, y0 + h + 9.0F), "ESC", Words.of("ui.key.close"));
	}

	@Override
	protected boolean key(int key) {
		if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER || key == org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE || key == org.lwjgl.glfw.GLFW.GLFW_KEY_E) {
			this.close();
			return true;
		}

		return false;
	}

	@Override
	protected boolean grab(float x, float y, int button) {
		if (this.time > 0.5F) {
			this.close();
		}

		return true;
	}
}
