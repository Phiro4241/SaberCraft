package com.phiro.sabercraft.client.voyage.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** What the sheet shown now answers to (for tests with the mouse). */
public final class FirstMenu {
	private FirstMenu() {
	}

	/** The middle of that thing (window pixels), or null: it is not there, or does nothing. */
	public static double[] middle(String id) {
		Sheet sheet = SheetScreen.shown();
		float[] box = sheet == null ? null : sheet.boxForTest(id);

		if (box == null) {
			return null;
		}

		double scale = Minecraft.getInstance().getWindow().getGuiScale();
		return new double[] {(box[0] + box[2]) / 2.0 * scale, (box[1] + box[3]) / 2.0 * scale};
	}

	public static boolean answers(String id) {
		return middle(id) != null;
	}

	public static String told() {
		Screen screen = Minecraft.getInstance().gui.screen();
		Sheet sheet = SheetScreen.shown();
		return screen == null ? "the world" : sheet == null ? screen.getClass().getSimpleName() : sheet.getClass().getSimpleName() + " " + sheet.boxesForTest();
	}
}
