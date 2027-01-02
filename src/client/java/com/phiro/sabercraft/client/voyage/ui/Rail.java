package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Phase 34: the left side of SaberCraft's menu, the same on every one of its pages: all its areas one
 * under the other (the game's first, then the settings), and at the foot the language. Where they
 * stand is said here; what opens is the business of whoever shows them ({@code menu.MenuPages} in the game).
 */
public final class Rail {
	/** An area: its name (also of its words, {@code menu.<id>}), its sign, whether it belongs to the settings, whether it can be opened now. */
	public record Entry(String id, String icon, boolean settings, boolean open) {
	}

	/** Where an area stands. */
	public record Place(Entry entry, float x0, float y0, float x1, float y1) {
	}

	/** The glass all pages of the menu lie on. {@code rail}: where the page itself begins. */
	public record Frame(float x0, float y0, float x1, float y1, float rail, boolean tight) {
		public static Frame of(float width, float height) {
			boolean tight = Glass.tight(width, height);
			float air = tight ? 5.0F : 12.0F;
			float w = Math.min(660.0F, width - air * 2.0F);
			float h = Math.min(Math.max(Math.min(372.0F, height - air * 2.0F), 236.0F), height);
			float x0 = Math.round((width - w) / 2.0F);
			float y0 = Math.round((height - h) / 2.0F);
			float rail = Math.round(Math.clamp(w * (tight ? 0.2F : 0.18F), 74.0F, 112.0F));
			return new Frame(x0, y0, x0 + Math.round(w), y0 + Math.round(h), x0 + rail + (tight ? 7.0F : 12.0F), tight);
		}

		float railX0() {
			return this.x0 + (this.tight ? 4.0F : 8.0F);
		}

		float railX1() {
			return this.rail - (this.tight ? 2.0F : 4.0F);
		}
	}

	private Rail() {
	}

	/** Where they all stand. */
	public static List<Place> places(List<Entry> entries, Frame f) {
		List<Place> out = new ArrayList<>();
		float y = f.y0 + (f.tight ? 21.0F : 32.0F);
		float foot = tongues(f)[0][1] - (f.tight ? 4.0F : 10.0F);
		boolean parted = entries.stream().anyMatch(Entry::settings);
		float gap = parted ? f.tight ? 5.0F : 9.0F : 0.0F;
		float high = (float) Math.floor(Math.min(f.tight ? 17.0F : 21.0F, (foot - y - gap) / Math.max(1, entries.size())));
		boolean before = false;

		for (Entry one : entries) {
			if (one.settings && !before && !out.isEmpty()) {
				y += gap;
			}

			before = one.settings;
			out.add(new Place(one, f.railX0(), y, f.railX1(), y + high));
			y += high;
		}

		return out;
	}

	/** The two slips for the language: German, English (x0, y0, x1, y1). */
	public static float[][] tongues(Frame f) {
		float x0 = f.railX0();
		float x1 = f.railX1() - 2.0F;
		float high = f.tight ? 13.0F : 15.0F;
		float y1 = f.y1 - (f.tight ? 8.0F : 13.0F);
		float mid = (x0 + x1) / 2.0F;
		return new float[][] {{x0 + 2.0F, y1 - high, mid - 1.5F, y1}, {mid + 1.5F, y1 - high, x1, y1}};
	}
}
