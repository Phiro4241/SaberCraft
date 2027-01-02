package com.phiro.sabercraft.client.story;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.TalkScreen;
import com.phiro.sabercraft.client.voyage.ui.Sheet;
import com.phiro.sabercraft.client.voyage.ui.SheetScreen;

/**
 * Phase 34: the second half of a double click means the same as the first. When the first one has
 * changed what is there (a menu has opened, a page turned, a line of a conversation stands whole, a
 * screen has closed), the second one, right after it, would hit something nobody has seen yet:
 * an answer, a button of the next page, a stroke in the world. It is kept from the game.
 *
 * <p>Only the story's own screens are looked after, on the way in and on the way out. As long as nothing changes, every
 * click counts, however quick they are: strokes and shots in the world, the pieces of the small games.
 */
public final class StoryClicks {
	/** The second click of a double click comes within so many ticks. */
	private static final int DOUBLE = 6;

	/** What a click is about: which kind of screen, and what stands on it. */
	private record Shown(String kind, int what) {
		boolean ours() {
			return !this.kind.isEmpty();
		}
	}

	private static @Nullable Shown meant;
	private static int last = -1;
	private static int ago = 1000;
	private static int kept;
	private static int count;

	private StoryClicks() {
	}

	public static void init() {
		ClientTickEvents.START_CLIENT_TICK.register(client -> ago = Math.min(1000, ago + 1));
	}

	/** Every mouse button of the game window, before Minecraft handles it. Returns whether it is kept from the game. */
	public static boolean onButton(Minecraft client, long window, int button, boolean pressed) {
		if (window != client.getWindow().handle() || button < 0 || button > 7) {
			return false;
		}

		if (!pressed) {
			boolean was = (kept & 1 << button) != 0;
			kept &= ~(1 << button);
			return was;
		}

		Shown now = shown(client);

		if (meant != null && button == last && ago <= DOUBLE && !now.equals(meant) && (now.ours() || meant.ours())) {
			kept |= 1 << button;
			count++;
			return true;
		}

		meant = now;
		last = button;
		ago = 0;
		return false;
	}

	private static Shown shown(Minecraft client) {
		Screen screen = client.gui.screen();
		Sheet sheet = SheetScreen.shown();

		if (sheet != null) {
			return new Shown("sheet", sheet.stands());
		}

		if (screen instanceof TalkScreen talk) {
			return new Shown("talk", talk.stands());
		}

		if (screen instanceof DialogScreen dialog) {
			return new Shown("dialog", dialog.stands());
		}

		return FilmPlayer.isScreen(screen) || StoryCinema.isFilmScreen(screen) ? new Shown("film", 0) : new Shown("", screen == null ? 0 : System.identityHashCode(screen));
	}

	/** For the tests: how many clicks were kept from the game. */
	public static int keptForTest() {
		return count;
	}
}
