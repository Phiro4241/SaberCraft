package com.phiro.sabercraft.client.voyage.figure;

import java.util.function.Consumer;

import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;

/** Phase 34: the small things conversations go on with: what is taken out of a pocket, shown, given, put on the table. */
final class SmallThings {
	private SmallThings() {
	}

	/** Takes what {@link Things} does: a name, how it is held, how it is made, how it is carried. */
	interface Adder {
		void add(String name, Things.Hold hold, int carry, Consumer<Tailor> make);
	}

	private static Consumer<Tailor> cloth(int tint, double wide, double long_) {
		return t -> t.mid().tint(tint).tile(PeopleTiles.LINEN).block(-wide, -0.02, -0.05, wide, 0.012, 0.09, 0.02, 0.01, 0.0, 0.015, Tailor.ALL).sheet(-wide * 0.9, -long_, wide * 0.9, 0.0, 0.05, true, true)
				.sheet(-wide * 0.7, -long_ * 0.75, wide * 0.8, 0.0, -0.02, true, true);
	}

	private static Consumer<Tailor> helmet(int shell, int stripe) {
		return t -> {
			t.mid().tint(shell).tile(PeopleTiles.METAL).round(0.0, -0.13, 0.0, 0.17, 0.05, 0.185, 8, true, false).round(0.0, 0.05, 0.0, 0.185, 0.16, 0.11, 8, true, false);
			t.near().tint(stripe).plain().box(-0.03, -0.1, -0.19, 0.03, 0.165, 0.12);
			t.tint(0x1A2026).tile(PeopleTiles.LENS).box(-0.13, -0.05, 0.13, 0.13, 0.05, 0.186).tint(0x2A2C30).plain().box(-0.15, -0.145, -0.15, 0.15, -0.125, 0.15);
		};
	}

	static void all(Adder to) {
		Things.Hold fore = Things.Hold.FORE;
		Things.Hold down = Things.Hold.DOWN;
		// --- For the table
		to.add("glass", fore, 0, t -> t.mid().tint(0xBFDAD8).tile(PeopleTiles.GLAZE).round(0.016, -0.05, 0.02, 0.03, 0.055, 0.037, 8, false, true).near().tint(0x9A5A2A).plain()
				.round(0.016, 0.005, 0.02, 0.031, 0.007, 0.031, 8, true, false));
		to.add("bottle", fore, 0, t -> {
			t.mid().tint(0x3E6A58).tile(PeopleTiles.GLAZE).round(0.016, -0.12, 0.02, 0.042, 0.05, 0.042, 8, false, true).round(0.016, 0.05, 0.02, 0.042, 0.09, 0.016, 8, false, false).round(0.016, 0.09,
					0.02, 0.016, 0.16, 0.017, 8, true, false);
			t.near().tint(0xE0D2AC).tile(PeopleTiles.LINEN).round(0.016, -0.08, 0.02, 0.0435, 0.0, 0.0435, 8, false, false).tint(0x8A6A44).plain().round(0.016, 0.16, 0.02, 0.012, 0.18, 0.013, 6, true, false);
		});
		to.add("plate", Things.Hold.PALM, 0, t -> t.mid().tint(0xD8CDB4).tile(PeopleTiles.GLAZE).round(0.0, 0.045, 0.02, 0.06, 0.066, 0.105, 10, false, true).near().tint(0xC2B496).round(0.0, 0.058, 0.02,
				0.078, 0.06, 0.078, 10, true, false));
		to.add("can", fore, 0, t -> t.mid().tint(0x9AA2A6).tile(PeopleTiles.METAL).round(0.014, -0.075, 0.02, 0.043, 0.07, 0.043, 8, true, true).near().tint(0xB9502A).plain().round(0.014, -0.045, 0.02,
				0.0445, 0.035, 0.0445, 8, false, false));
		to.add("kettle", down, 1, t -> {
			t.mid().tint(0x6A7276).tile(PeopleTiles.METAL).round(0.0, -0.3, 0.0, 0.11, -0.15, 0.085, 8, true, true).bar(0.08, -0.25, 0.0, 0.17, -0.17, 0.0, 0.014, 0.01);
			t.near().tint(0x3A2A20).bar(-0.08, -0.16, 0.0, -0.05, -0.02, 0.0, 0.007).bar(-0.05, -0.02, 0.0, 0.05, -0.02, 0.0, 0.011).bar(0.05, -0.02, 0.0, 0.08, -0.16, 0.0, 0.007);
		});
		to.add("apple", fore, 0, t -> t.mid().tint(0xB8402E).tile(PeopleTiles.FELT).round(0.02, -0.03, 0.03, 0.024, 0.005, 0.042, 7, false, true).round(0.02, 0.005, 0.03, 0.042, 0.042, 0.02, 7, true, false).near()
				.tint(0x5A3A20).plain().bar(0.02, 0.04, 0.03, 0.026, 0.062, 0.03, 0.004));
		to.add("onion", fore, 0, t -> t.mid().tint(0xC88A48).tile(PeopleTiles.FELT).round(0.02, -0.03, 0.03, 0.02, 0.0, 0.04, 7, false, true).round(0.02, 0.0, 0.03, 0.04, 0.045, 0.01, 7, true, false).near()
				.tint(0xE0C890).plain().bar(0.02, 0.04, 0.03, 0.022, 0.075, 0.03, 0.006, 0.003));
		to.add("chip", fore, 0, t -> t.mid().tint(0x2F4A3A).plain().box(-0.006, -0.02, 0.03, 0.03, -0.012, 0.075).near().tint(0xD8B048).box(0.0, -0.0115, 0.036, 0.024, -0.009, 0.05));
		// --- Written, folded, wrapped
		to.add("paper", fore, 0, t -> t.mid().tint(0xF0E6CC).tile(PeopleTiles.LINEN).box(-0.012, -0.004, 0.0, 0.15, 0.0, 0.19).near().tint(0x5A4A3A).plain().box(0.01, 0.0005, 0.03, 0.125, 0.0015, 0.038).box(0.01,
				0.0005, 0.06, 0.13, 0.0015, 0.068).box(0.01, 0.0005, 0.09, 0.11, 0.0015, 0.098).box(0.01, 0.0005, 0.12, 0.128, 0.0015, 0.128));
		to.add("card", fore, 0, t -> t.mid().tint(0xE8DDC0).plain().box(-0.004, -0.004, 0.035, 0.05, 0.0, 0.115).near().tint(0x7A2A24).box(0.006, 0.0005, 0.05, 0.04, 0.0015, 0.1));
		to.add("tag", fore, 0, t -> t.mid().tint(0xB08A56).tile(PeopleTiles.LEATHER).box(0.0, -0.006, 0.05, 0.04, -0.001, 0.13).near().tint(0xE8DDBC).tile(PeopleTiles.ROPE).bar(0.02, -0.003, 0.05, 0.0, 0.0, -0.02,
				0.004));
		to.add("tome", fore, 0, t -> t.mid().tint(0x7A3A2A).tile(PeopleTiles.LEATHER).box(-0.03, -0.09, 0.0, 0.03, 0.11, 0.15).near().tint(0xE8DCC0).tile(PeopleTiles.LINEN).box(-0.022, -0.085, 0.146, 0.022, 0.105,
				0.153).box(-0.022, 0.106, 0.008, 0.022, 0.112, 0.148).tint(0xC9A34A).plain().box(-0.031, 0.02, 0.04, 0.031, 0.03, 0.11));
		to.add("packet", fore, 0, t -> t.mid().tint(0xC2A878).tile(PeopleTiles.CANVAS).box(-0.03, -0.05, 0.0, 0.06, 0.04, 0.12).near().tint(0x7A5A38).tile(PeopleTiles.ROPE).box(-0.033, -0.008, -0.003, 0.063, 0.002,
				0.123).box(0.01, -0.053, -0.003, 0.02, 0.043, 0.123));
		to.add("pencil", fore, 0, t -> t.mid().tint(0xC9A24A).tile(PeopleTiles.WOOD).bar(0.012, 0.05, -0.04, 0.012, -0.03, 0.07, 0.006).near().tint(0x2A2C30).plain().bar(0.012, -0.03, 0.07, 0.012, -0.038, 0.081,
				0.005, 0.001));
		// --- Out of a pocket
		to.add("key", fore, 0, t -> t.mid().tint(0xA8823C).tile(PeopleTiles.METAL).bar(0.01, 0.0, 0.03, 0.01, 0.0, 0.125, 0.006).box(-0.006, -0.018, -0.012, 0.026, 0.018, 0.03).near().box(0.004, -0.026, 0.1, 0.016,
				0.0, 0.108).box(0.004, -0.02, 0.116, 0.016, 0.0, 0.123));
		to.add("comlink", fore, 0, t -> {
			t.mid().tint(0x4A5258).tile(PeopleTiles.METAL).box(-0.012, -0.065, 0.0, 0.034, 0.075, 0.035);
			t.near().tint(0xC98A3A).plain().box(-0.008, 0.04, 0.034, 0.03, 0.062, 0.037).glow(InteriorScene.ANIM_BLINK).tint(0x7FE0FF).box(0.004, 0.066, 0.012, 0.018, 0.077, 0.024);
		});
		to.add("flask", fore, 0, t -> t.mid().tint(0x8A9298).tile(PeopleTiles.METAL).box(-0.012, -0.06, 0.0, 0.026, 0.065, 0.075).near().tint(0x6A4A2C).tile(PeopleTiles.LEATHER).box(-0.014, -0.05, -0.002, 0.028, 0.02,
				0.077).tint(0x5A6066).plain().box(0.0, 0.065, 0.028, 0.014, 0.09, 0.046));
		to.add("pebble", fore, 0, t -> t.mid().tint(0x8E9A9C).tile(PeopleTiles.FELT).block(-0.004, -0.02, 0.03, 0.046, 0.018, 0.085, 0.01, 0.008, 0.012, 0.01, Tailor.ALL));
		to.add("stone", fore, 0, t -> t.mid().tint(0x7E8486).tile(PeopleTiles.FELT).block(-0.012, -0.035, 0.01, 0.07, 0.035, 0.1, 0.016, 0.014, 0.012, 0.016, Tailor.ALL));
		to.add("nail", fore, 0, t -> t.mid().tint(0x9A7A5A).tile(PeopleTiles.METAL).bar(0.012, 0.0, 0.0, 0.012, 0.0, 0.12, 0.005, 0.002).box(0.002, -0.01, -0.006, 0.022, 0.01, 0.0));
		to.add("scrap", fore, 0, t -> t.mid().tint(0x8A8478).tile(PeopleTiles.PLATE).block(-0.02, -0.016, 0.0, 0.07, 0.0, 0.13, 0.02, 0.0, 0.0, 0.02, Tailor.ALL).near().tint(0xB9502A).plain().box(0.0, 0.0005, 0.03, 0.05,
				0.002, 0.05));
		to.add("wick", fore, 0, t -> t.mid().tint(0xE8DDBC).tile(PeopleTiles.ROPE).bar(0.01, -0.06, 0.03, 0.01, 0.06, 0.035, 0.009).bar(0.01, -0.06, 0.03, 0.03, -0.09, 0.05, 0.008, 0.005));
		to.add("string", fore, 0, t -> t.near().tint(0xE8DDBC).plain().bar(0.0, 0.0, 0.03, 0.05, -0.06, 0.05, 0.003).bar(0.05, -0.06, 0.05, 0.0, -0.15, 0.06, 0.003).bar(0.0, -0.15, 0.06, 0.03, -0.22, 0.04, 0.003));
		to.add("lens", fore, 0, t -> {
			t.mid().tint(0xC9A34A).tile(PeopleTiles.METAL).round(0.02, -0.006, 0.075, 0.056, 0.008, 0.056, 10, false, false);
			t.near().tint(0xBFE0EC).tile(PeopleTiles.LENS).round(0.02, -0.004, 0.075, 0.05, 0.006, 0.05, 10, true, true);
		});
		to.add("hilt", fore, 0, t -> {
			t.mid().tint(0xB9BDC2).tile(PeopleTiles.METAL).box(-0.02, -0.085, -0.02, 0.022, 0.12, 0.022);
			t.near().tint(0x2A2C30).tile(PeopleTiles.LEATHER).box(-0.024, -0.06, -0.024, 0.026, 0.04, 0.026, Tailor.SIDES).tint(0xD8C07A).tile(PeopleTiles.METAL).box(-0.026, 0.06, -0.026, 0.028, 0.076, 0.028);
		});
		to.add("die", fore, 0, t -> t.mid().tint(0xE8DDC0).plain().box(0.0, -0.012, 0.03, 0.03, 0.018, 0.06));
		// --- To put on, to wrap in
		to.add("rag", down, 0, cloth(0xC8BEA4, 0.075, 0.17));
		to.add("cloth", fore, 0, cloth(0xD8CDB8, 0.085, 0.2));
		to.add("bandage", fore, 0, t -> t.mid().tint(0xEFE8D8).tile(PeopleTiles.LINEN).round(0.014, -0.035, 0.03, 0.036, 0.04, 0.036, 8, true, true).sheet(-0.02, -0.14, 0.045, 0.0, 0.066, true, true));
		to.add("sheet", Things.Hold.LOAD, 2, t -> t.mid().tint(0xDCE0DC).tile(PeopleTiles.LINEN).box(-0.21, -0.05, -0.1, 0.21, 0.04, 0.14).near().tint(0xC2C8C4).box(-0.213, -0.012, -0.1, 0.213, -0.004, 0.143));
		to.add("blanket", Things.Hold.LOAD, 2, t -> t.mid().tint(0x8A5A4A).tile(PeopleTiles.WOOL).block(-0.23, -0.07, -0.12, 0.23, 0.07, 0.15, 0.02, 0.02, 0.02, 0.02, Tailor.ALL).near().tint(0xC9A070).box(-0.232, -0.005,
				-0.122, 0.232, 0.012, 0.152));
		to.add("jacket", Things.Hold.LOAD, 2, t -> t.mid().tint(0x6A4A30).tile(PeopleTiles.LEATHER).block(-0.2, -0.06, -0.11, 0.2, 0.06, 0.14, 0.02, 0.02, 0.02, 0.02, Tailor.ALL).sheet(-0.17, -0.26, 0.12, 0.0, 0.13, true,
				true).near().tint(0xE0D2B4).tile(PeopleTiles.WOOL).box(-0.1, 0.05, -0.06, 0.1, 0.085, 0.05));
		to.add("hat", fore, 0, t -> t.mid().tint(0x6A5236).tile(PeopleTiles.FELT).round(-0.09, -0.01, 0.06, 0.17, 0.004, 0.17, 10, true, true).round(-0.09, 0.004, 0.06, 0.095, 0.1, 0.075, 8, true, false).near()
				.tint(0x3A2A20).round(-0.09, 0.005, 0.06, 0.098, 0.03, 0.096, 8, false, false));
		to.add("cap", fore, 0, t -> t.mid().tint(0x46586A).tile(PeopleTiles.FELT).round(-0.06, -0.02, 0.05, 0.1, 0.05, 0.08, 8, true, true).box(-0.11, -0.022, 0.1, -0.01, -0.006, 0.21));
		to.add("glove", fore, 0, t -> t.mid().tint(0x7A5A3A).tile(PeopleTiles.LEATHER).box(-0.03, -0.1, 0.01, 0.05, 0.02, 0.05).box(-0.03, -0.17, 0.014, -0.006, -0.1, 0.044).box(0.0, -0.18, 0.014, 0.022, -0.1, 0.044).box(
				0.028, -0.165, 0.014, 0.05, -0.1, 0.044).near().tint(0x5A4028).box(-0.036, 0.02, 0.004, 0.056, 0.05, 0.056));
		to.add("goggles", fore, 0, t -> t.mid().tint(0x7A5230).tile(PeopleTiles.LEATHER).box(-0.07, -0.03, 0.02, 0.09, 0.03, 0.05).near().tint(0x9AD0D8).tile(PeopleTiles.LENS).box(-0.06, -0.022, 0.05, 0.002, 0.022, 0.056).box(
				0.018, -0.022, 0.05, 0.08, 0.022, 0.056).tint(0x3A2A20).plain().bar(-0.07, 0.0, 0.03, -0.05, -0.1, 0.0, 0.006).bar(0.09, 0.0, 0.03, 0.06, -0.1, 0.0, 0.006));
		to.add("helmet", Things.Hold.LOAD, 2, helmet(0xD8D4C8, 0xC8602E));
		// A boot, held by its shaft.
		to.add("boot", fore, 0, t -> t.mid().tint(0x2C221A).tile(PeopleTiles.BOOT_SMOOTH).box(-0.055, -0.2, -0.035, 0.075, 0.09, 0.095).box(-0.052, -0.29, -0.04, 0.072, -0.2, 0.19).near().tint(0x14100C).plain().box(-0.058, -0.305, -0.045,
				0.078, -0.285, 0.196).box(-0.043, 0.0905, -0.023, 0.063, 0.092, 0.083));
		to.add("binders", down, 0, t -> t.mid().tint(0x5A6066).tile(PeopleTiles.METAL).box(-0.07, -0.035, 0.02, 0.0, 0.035, 0.06).box(0.03, -0.035, 0.02, 0.1, 0.035, 0.06).near().glow(InteriorScene.ANIM_BLINK).tint(
				0xFF5A3A).plain().box(0.008, -0.008, 0.034, 0.022, 0.008, 0.048));
		// --- Longer ones
		to.add("board", Things.Hold.LOAD, 2, t -> t.mid().tint(0xA97C4A).tile(PeopleTiles.WOOD).box(-0.42, -0.02, -0.07, 0.42, 0.015, 0.11));
		to.add("plank", Things.Hold.SHOULDER, 0, t -> t.mid().tint(0xA97C4A).tile(PeopleTiles.WOOD).box(-0.07, -0.02, -0.7, 0.07, 0.02, 0.8));
		// (Two squared beams, one on the other.)
		to.add("timber", Things.Hold.SHOULDER, 0, t -> t.mid().tint(0x9A7450).tile(PeopleTiles.WOOD).box(-0.09, -0.02, -1.0, 0.08, 0.13, 1.1).tint(0xB08A5E).box(-0.085, 0.133, -0.92, 0.075, 0.28, 1.2));
		// (A lamp for the hand, which shines ahead; no piece of wood.)
		to.add("beam", fore, 0, t -> {
			t.mid().tint(0x3C4246).tile(PeopleTiles.METAL).box(-0.024, -0.024, -0.08, 0.026, 0.024, 0.09);
			t.all().glow(0).tint(0xFFF0C8).plain().box(-0.02, -0.02, 0.09, 0.022, 0.02, 0.094);
		});
		to.add("fin", down, 0, t -> t.mid().tint(0xB04A30).tile(PeopleTiles.PLATE).block(-0.012, -0.05, 0.0, 0.012, 0.06, 0.3, 0.0, 0.0, 0.0, 0.05, Tailor.ALL));
		// --- Alive
		to.add("cat", Things.Hold.HUG, 3, t -> {
			t.mid().tint(0xC8843E).tile(PeopleTiles.WOOL).block(-0.15, -0.07, -0.06, 0.12, 0.07, 0.06, 0.02, 0.02, 0.02, 0.02, Tailor.ALL).box(0.09, 0.02, -0.055, 0.2, 0.125, 0.055).near().box(0.11, 0.12, -0.05, 0.14, 0.16, -0.02)
					.box(0.11, 0.12, 0.02, 0.14, 0.16, 0.05).bar(-0.14, 0.0, 0.0, -0.2, -0.16, 0.03, 0.017, 0.012).tint(0x2A2018).plain().box(0.2, 0.07, -0.035, 0.203, 0.09, -0.015).box(0.2, 0.07, 0.015, 0.203, 0.09, 0.035);
		});
		to.add("chicken", Things.Hold.HUG, 3, t -> {
			t.mid().tint(0xE8E0D0).tile(PeopleTiles.WOOL).block(-0.12, -0.08, -0.075, 0.1, 0.07, 0.075, 0.03, 0.03, 0.02, 0.02, Tailor.ALL).box(0.06, 0.05, -0.035, 0.13, 0.17, 0.035);
			t.near().tint(0xE0A030).plain().box(0.13, 0.1, -0.015, 0.165, 0.12, 0.015).tint(0xB8402E).box(0.07, 0.17, -0.01, 0.12, 0.2, 0.01).tint(0x20242A).box(0.1, 0.13, 0.035, 0.115, 0.145, 0.037);
		});
	}
}
