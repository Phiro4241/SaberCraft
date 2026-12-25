package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;

/** Development tool, Phase 34: the chapter's screens filled with something to look at. */
final class Samples {
	private Samples() {
	}

	static Sheet sheet(String name, String how, SheetPreview host) {
		return switch (name) {
			case "icons" -> new IconSheet();
			default -> throw new IllegalArgumentException("no sheet " + name);
		};
	}

	/** All signs, large and small. */
	private static final class IconSheet extends Glass {
		@Override
		protected void draw() {
			this.dim(1.0F);
			this.panel(900.0F, 500.0F);
			List<String> names = new ArrayList<>(Icons.namesForTest());
			float w = (this.px1 - this.px0 - 30.0F) / 13.0F;

			for (int i = 0; i < names.size(); i++) {
				float x = this.px0 + 18.0F + i % 13 * w;
				float y = this.py0 + 14.0F + i / 13 * 46.0F;
				Icons.draw(this.ink, names.get(i), x, y, 24.0F, Ink.tone(SALT, 1.0F), this.time);
				Icons.draw(this.ink, names.get(i), x + 30.0F, y + 10.0F, 11.0F, Ink.tone(LAMP, 1.0F), this.time);
				this.ink.text(names.get(i).replace("skill.", "s.").replace("up.", "u."), x, y + 28.0F, Ink.tone(DIM, 1.0F), SMALL);
			}

			this.dial(this.px1 - 40.0F, this.py1 - 40.0F, 22.0F, 20.5F, 1.0F);
			this.dial(this.px1 - 90.0F, this.py1 - 30.0F, 9.0F, 9.0F, 0.0F);
			this.lamp(this.px1 - 120.0F, this.py1 - 30.0F, 2.5F, 1.0F);
			this.lamp(this.px1 - 130.0F, this.py1 - 30.0F, 2.5F, 0.0F);
			this.button("a", "Zurück zum Schiff", this.px0 + 20.0F, this.py1 - 36.0F, this.px0 + 130.0F, this.py1 - 19.0F, true, () -> {
			});
			this.button("b", "Reisen", this.px0 + 140.0F, this.py1 - 36.0F, this.px0 + 210.0F, this.py1 - 19.0F, false, () -> {
			});
			this.keys(this.px1 - 160.0F, this.py1 - 16.0F, "ESC", "Schließen", "TAB", "Seite");
		}
	}
}
