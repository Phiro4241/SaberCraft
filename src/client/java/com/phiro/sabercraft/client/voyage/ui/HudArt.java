package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

/**
 * Phase 34: how the words over the walked world look (drawn by {@code VoyageHud}): breaths of dark
 * glass without frames, thin salt lines, small lamps. The same pen as the screens, so that both are
 * of one hand; and it can be looked at without the game.
 */
public final class HudArt {
	private HudArt() {
	}

	/** A breath of dark glass from the right edge, or from the left one. */
	private static void breath(Ink ink, float x0, float y0, float x1, float y1, float strong, boolean right) {
		int mid = Ink.tone(0x04141A, strong);
		int none = Ink.tone(0x04141A, 0.0F);
		float soft = Math.min(40.0F, (x1 - x0) * 0.4F);

		if (right) {
			ink.sweep(x0, y0, x0 + soft, y1, none, mid);
			ink.fill(x0 + soft, y0, x1, y1, mid);
		} else {
			ink.fill(x0, y0, x1 - soft, y1, mid);
			ink.sweep(x1 - soft, y0, x1, y1, mid, none);
		}
	}

	/** The left edge and the foot of what is to be done as last drawn (words said near by keep clear of it). */
	private static float goalsLeft = Float.MAX_VALUE;
	private static float goalsFoot;
	/** The same as a share of the picture's width. */
	private static float goalsFrom = 1.0F;

	/** Nothing stands at the top right now. */
	public static void noGoals() {
		goalsLeft = Float.MAX_VALUE;
	}

	/**
	 * What is to be done, at the top right: the task on a plumb line, its parts as beads on it.
	 * {@code fresh}: 1 when it has just changed, then down to 0.
	 */
	public static void goals(Ink ink, String title, String goal, List<String> parts, boolean[] done, float fresh, float time) {
		goals(ink, 9.0F, title, goal, parts, done, fresh, time);
	}

	/** The same from another height on (a boss's strength stands over it). */
	public static void goals(Ink ink, float y, String title, String goal, List<String> parts, boolean[] done, float fresh, float time) {
		goals(ink, y, title, goal, parts, done, List.of(), fresh, time);
	}

	/** How things stand while one is at it (somebody's clothes worn, looked for, an alarm), under what is to be done; {@code beats}: it is pressing. */
	public record State(String words, int colour, boolean beats) {
	}

	/** How the words of what is to be done lie: their rows, and the box they take. */
	private record Laid(float size, float step, List<String> rows, List<List<String>> lists, float wide, float high) {
	}

	private static Laid lay(Ink ink, String title, String goal, List<String> parts, boolean[] done, List<State> states) {
		float wide = Math.min(176.0F, ink.width * 0.34F);
		float all = 12.0F + ink.split(goal, wide, Ink.TEXT).size() * 10.0F + states.size() * 12.0F;

		for (String part : parts) {
			all += ink.split(part, wide - 4.0F, Ink.TEXT).size() * 10.0F + 2.0F;
		}

		// (Where it would reach down to the hints: wider and the parts in smaller letters, and where even that is too much only the first line of what is done already.)
		boolean close = all > ink.height * 0.48F;

		if (close) {
			wide = Math.min(200.0F, ink.width * 0.42F);
		}

		float size = close ? Sheet.SMALL : Ink.TEXT;
		float step = ink.row(size);
		List<String> rows = ink.split(goal, wide, Ink.TEXT);
		List<List<String>> lists = new ArrayList<>();
		float w = ink.width(title, Ink.TEXT);
		float h = 12.0F + rows.size() * 10.0F;

		for (String row : rows) {
			w = Math.max(w, ink.width(row, Ink.TEXT));
		}

		boolean shorter = false;

		if (close) {
			float small = h + states.size() * 12.0F;

			for (String part : parts) {
				small += ink.split(part, wide - 4.0F, size).size() * step + 2.0F;
			}

			shorter = small > ink.height * 0.48F;
		}

		for (int i = 0; i < parts.size(); i++) {
			List<String> some = shorter && done[i] ? List.of(ink.fit(parts.get(i), wide - 4.0F, size)) : ink.split(parts.get(i), wide - 4.0F, size);
			lists.add(some);
			h += some.size() * step + 2.0F;

			for (String row : some) {
				w = Math.max(w, ink.width(row, size) + 4.0F);
			}
		}

		for (State state : states) {
			w = Math.max(w, ink.width(state.words, Ink.TEXT) + 4.0F);
			h += 12.0F;
		}

		return new Laid(size, step, rows, lists, w, h);
	}

	/** Where what is to be done would stand: its left edge and its foot. */
	public static float[] goalsBox(Ink ink, float y, String title, String goal, List<String> parts, boolean[] done, List<State> states) {
		Laid laid = lay(ink, title, goal, parts, done, states);
		return new float[] {ink.width - laid.wide - 9.0F - 8.5F - 8.0F, y + laid.high + 3.0F};
	}

	/** What is to be done, and how things stand. */
	public static void goals(Ink ink, float y, String title, String goal, List<String> parts, boolean[] done, List<State> states, float fresh, float time) {
		Laid laid = lay(ink, title, goal, parts, done, states);
		float w = laid.wide;
		float h = laid.high;
		float x = ink.width - w - 9.0F;
		float line = x - 8.5F;
		breath(ink, line - 34.0F, y - 6.0F, ink.width, y + h + 3.0F, 0.62F, true);
		goalsLeft = line - 8.0F;
		goalsFrom = (line - 14.0F) / ink.width;
		goalsFoot = y + h + 3.0F;

		if (fresh > 0.0F) {
			// A light goes through it once, when something is new.
			float at = line - 30.0F + (1.0F - fresh) * (w + 90.0F);
			ink.clip(line - 34.0F, y - 6.0F, ink.width, y + h + 3.0F);
			int light = Ink.tone(Sheet.LAMP, 0.34F * Math.min(1.0F, fresh * 2.5F));
			ink.sweep(at - 46.0F, y - 6.0F, at, y + h + 3.0F, Ink.tone(Sheet.LAMP, 0.0F), light);
			ink.sweep(at, y - 6.0F, at + 14.0F, y + h + 3.0F, light, Ink.tone(Sheet.LAMP, 0.0F));
			ink.unclip();
		}

		float breathing = 0.75F + 0.25F * (float) Math.sin(time * 1.7F);
		ink.glow(line, y + 3.5F, 8.0F, Ink.tone(Sheet.LAMP, 0.22F * breathing + 0.3F * fresh));
		ink.down(line - ink.dot / 2.0F, y + 7.0F, y + h - 3.0F, Ink.tone(Sheet.SALT, 0.34F));
		ink.diamond(line, y + 3.5F, 3.0F, Ink.tone(Sheet.LAMP, 0.95F));
		ink.text(title, x, y, Ink.tone(Sheet.LAMP, 1.0F), Ink.TEXT);
		float at = y + 12.0F;

		for (String row : laid.rows) {
			ink.text(row, x, at, Ink.tone(Sheet.WORDS, 1.0F), Ink.TEXT);
			at += 10.0F;
		}

		for (int i = 0; i < laid.lists.size(); i++) {
			at += 2.0F;

			if (done[i]) {
				ink.diamond(line, at + 3.5F, 2.6F, Ink.tone(Sheet.GOOD, 0.9F));
			} else {
				ink.diamond(line, at + 3.5F, 2.9F, Ink.tone(Sheet.SALT, 0.85F));
				ink.diamond(line, at + 3.5F, 1.8F, Ink.tone(0x04141A, 1.0F));
			}

			for (String row : laid.lists.get(i)) {
				ink.text(row, x + 4.0F, at, done[i] ? Ink.tone(Sheet.DIM, 0.85F) : Ink.tone(0xBDCFCB, 1.0F), laid.size);
				at += laid.step;
			}
		}

		for (State state : states) {
			at += 2.0F;
			float strong = state.beats ? 0.62F + 0.38F * (float) Math.sin(time * 7.0F) : 1.0F;
			ink.glow(line, at + 3.5F, 7.0F, Ink.tone(state.colour, 0.34F * strong));
			ink.diamond(line, at + 3.5F, 2.4F, Ink.tone(state.colour, 0.4F + 0.6F * strong));
			ink.text(state.words, x + 4.0F, at, Ink.tone(state.colour, state.beats ? 0.7F + 0.3F * strong : 1.0F), Ink.TEXT);
			at += 10.0F;
		}
	}

	/** What the use key does now, under the crosshair; what must be held fills a ring round it. */
	public static void prompt(Ink ink, String key, String words, boolean hold, float held) {
		float cx = ink.width / 2.0F;
		float cy = ink.height / 2.0F;
		float keyWide = Math.max(13.0F, ink.width(key, Ink.TEXT) + 8.0F);
		float wide = keyWide + 6.0F + ink.width(words, Ink.TEXT);
		float x = Math.round(cx - wide / 2.0F);
		float y = cy + 18.0F;

		// (A long list of what is to be done reaches down beside the crosshair: the words end before it.)
		if (y - 4.0F < goalsFoot && x + wide + 12.0F > goalsLeft) {
			x = Math.round(Math.max(8.0F, goalsLeft - wide - 12.0F));
		}

		int mid = Ink.tone(0x04141A, 0.66F);
		int none = Ink.tone(0x04141A, 0.0F);
		ink.sweep(x - 22.0F, y - 4.0F, x - 2.0F, y + 11.0F, none, mid);
		ink.fill(x - 2.0F, y - 4.0F, x + wide + 2.0F, y + 11.0F, mid);
		ink.sweep(x + wide + 2.0F, y - 4.0F, x + wide + 22.0F, y + 11.0F, mid, none);
		ink.glass(x, y - 2.0F, x + keyWide, y + 9.0F, 2.0F, Ink.tone(Sheet.LAMP, 0.26F + 0.3F * held), Ink.tone(Sheet.EMBER, 0.16F + 0.3F * held));
		ink.edge(x, y - 2.0F, x + keyWide, y + 9.0F, 2.0F, Ink.tone(Sheet.LAMP, 0.85F));
		ink.middle(key, x + keyWide / 2.0F, y, Ink.tone(0xFFE2B0, 1.0F), Ink.TEXT);
		ink.text(words, x + keyWide + 6.0F, y, Ink.tone(Sheet.WORDS, 1.0F), Ink.TEXT);

		if (hold) {
			ink.arc(cx, cy, 10.0F, 0.0F, 360.0F, 1.0F, Ink.tone(Sheet.SALT, 0.30F));

			for (int i = 0; i < 4; i++) {
				double turn = Math.PI / 2.0 * i;
				float dx = (float) Math.cos(turn);
				float dy = (float) Math.sin(turn);
				ink.line(cx + dx * 10.0F, cy + dy * 10.0F, cx + dx * 12.5F, cy + dy * 12.5F, 0.8F, Ink.tone(Sheet.SALT, 0.45F));
			}
		}

		if (held > 0.0F) {
			float end = 270.0F + 360.0F * held;
			ink.arc(cx, cy, 10.0F, 270.0F, end, 2.0F, Ink.tone(Sheet.LAMP, 0.95F));
			double turn = Math.toRadians(end);
			ink.glow(cx + 10.0F * (float) Math.cos(turn), cy + 10.0F * (float) Math.sin(turn), 6.0F, Ink.tone(Sheet.LAMP, 0.7F));
		}
	}

	/** Something found, met, done: a small plate from the left edge. */
	public static void toast(Ink ink, String icon, String kind, String words, float foot, float low, float in, float time) {
		List<String> rows = ink.split(words, Math.min(190.0F, ink.width * 0.42F), Ink.TEXT);
		float w = ink.width(kind, Ink.TEXT);

		for (String row : rows) {
			w = Math.max(w, ink.width(row, Ink.TEXT));
		}

		float h = 20.0F + rows.size() * 10.0F;
		float y = Math.round(ink.height / 3.0F);

		// (In a small window what is said low in the picture may reach up to here: above it then, below the radio.)
		if (low > 0.0F && y + h + 4.0F > low) {
			y = Math.max(foot + 2.0F, low - h - 6.0F);
		}

		taken(0.0F, y - 2.0F, 34.0F + w, y + h + 2.0F);
		float slow = 1.0F - (1.0F - in) * (1.0F - in);
		ink.push().move((slow - 1.0F) * 34.0F, 0.0F).pale(in);
		breath(ink, 0.0F, y, 30.0F + w + 34.0F, y + h, 0.68F, false);
		ink.sweep(0.0F, y, 30.0F + w, y + ink.dot, Ink.tone(Sheet.LAMP, 0.7F), Ink.tone(Sheet.LAMP, 0.0F));
		ink.sweep(0.0F, y + h - ink.dot, 30.0F + w, y + h, Ink.tone(Sheet.SALT, 0.35F), Ink.tone(Sheet.SALT, 0.0F));
		float my = y + h / 2.0F;
		ink.glow(15.0F, my, 15.0F, Ink.tone(Sheet.LAMP, 0.20F + 0.05F * (float) Math.sin(time * 2.0F)));
		Icons.draw(ink, icon, 7.5F, my - 7.5F, 15.0F, Ink.tone(Sheet.LAMP, 1.0F), time);
		ink.text(kind, 29.0F, y + 5.0F, Ink.tone(Sheet.LAMP, 0.95F), Ink.TEXT);

		for (int i = 0; i < rows.size(); i++) {
			ink.text(rows.get(i), 29.0F, y + 16.0F + i * 10.0F, Ink.tone(Sheet.WORDS, 1.0F), Ink.TEXT);
		}

		ink.pop();
	}

	private static List<String> under(Ink ink, @Nullable String under) {
		return under == null || under.isEmpty() ? List.of() : ink.split(under, Math.min(320.0F, ink.width - 60.0F), Ink.TEXT);
	}

	/** How high large words begin. (A second line below makes them begin higher: what stands under them keeps clear of the crosshair.) */
	private static float begins(Ink ink, int rows) {
		return Math.round(ink.height * 0.24F) - Math.max(0, rows - 1) * 11.0F;
	}

	/** Large engraved words in the upper third, a plumb line under them, and smaller ones below. Returns where those end. */
	public static float title(Ink ink, String words, @Nullable String under, float in, float time) {
		float slow = in * in * (3.0F - 2.0F * in);
		float size = 2.0F;
		float air = 3.0F;

		while (size > 1.0F && ink.engravedWidth(words, size, air) > ink.width - 60.0F) {
			size -= 0.25F;
			air = Math.max(1.0F, air - 0.5F);
		}

		boolean tall = ink.engravedWidth(words, size, air) > ink.width - 24.0F;
		float w = tall ? Math.min(ink.width - 24.0F, ink.width(words, 1.5F)) : ink.engravedWidth(words, size, air);
		float cx = ink.width / 2.0F;
		List<String> rows = under(ink, under);
		float y = begins(ink, rows.size());
		float high = size * 9.0F;
		float low = y + high + 12.0F + rows.size() * 11.0F;
		int none = Ink.tone(0x04141A, 0.0F);
		int mid = Ink.tone(0x04141A, 0.50F * slow);
		ink.fall(0.0F, y - 26.0F, ink.width, y - 4.0F, none, mid);
		ink.fill(0.0F, y - 4.0F, ink.width, low, mid);
		ink.fall(0.0F, low, ink.width, low + 26.0F, mid, none);
		int argb = Ink.tone(0xF4EFE4, slow);

		if (tall) {
			List<String> parts = ink.split(words, ink.width - 24.0F, 1.0F);

			for (int i = 0; i < parts.size(); i++) {
				ink.middle(parts.get(i), cx, y + high - 9.0F - (parts.size() - 1 - i) * 10.0F, argb, 1.0F);
			}
		} else {
			ink.engraved(words, cx - w / 2.0F, y, argb, size, air);
		}

		float half = (w / 2.0F + 26.0F) * (0.3F + 0.7F * slow);
		float line = y + high + 4.0F;
		ink.thread(cx - half, cx + half, line, Ink.tone(Sheet.LAMP, 0.8F * slow));
		ink.glow(cx, line, 11.0F, Ink.tone(Sheet.LAMP, 0.4F * slow));
		ink.diamond(cx, line + ink.dot / 2.0F, 2.6F, Ink.tone(Sheet.LAMP, slow));
		float at = line + 9.0F;

		for (String row : rows) {
			ink.middle(row, cx, at, Ink.tone(0xC2D0CE, slow), Ink.TEXT);
			at += 11.0F;
		}

		return at;
	}

	/** A voice in the ear, at the top left. Returns where the next one may begin. */
	public static float radio(Ink ink, String name, String words, int colour, float y, float in, float time) {
		return radio(ink, name, words, colour, y, in, time, true);
	}

	/** {@code ear}: it comes over the comlink (else somebody says it near by who is not in the picture). */
	public static float radio(Ink ink, String name, String words, int colour, float y, float in, float time, boolean ear) {
		float wide = Math.min(220.0F, ink.width * 0.40F);
		List<String> rows = ink.split(words, wide, Ink.TEXT);
		float w = ink.width(name, Ink.TEXT) + 22.0F;

		for (String row : rows) {
			w = Math.max(w, ink.width(row, Ink.TEXT));
		}

		float h = 15.0F + rows.size() * 10.0F;
		ink.push().pale(in);
		breath(ink, 0.0F, y - 2.0F, 14.0F + w + 34.0F, y + h, 0.64F, false);
		int tint = Ink.tone(colour, 0.95F);
		ink.fill(0.0F, y - 2.0F, 1.5F, y + h, tint);
		ink.text(name, 9.0F, y + 2.0F, tint, Ink.TEXT);
		float at = 9.0F + ink.width(name, Ink.TEXT) + 7.0F;

		for (int i = 0; i < 6 && ear; i++) {
			// The voice as a few strokes that move.
			float tall = 1.0F + 3.2F * (float) Math.abs(Math.sin(time * (5.0F + i * 1.3F) + i * 1.9F));
			ink.line(at + i * 2.6F, y + 5.6F - tall, at + i * 2.6F, y + 5.6F + tall, 0.9F, Ink.tone(colour, 0.62F));
		}

		for (int i = 0; i < rows.size(); i++) {
			ink.text(rows.get(i), 9.0F, y + 13.0F + i * 10.0F, Ink.tone(0xD6E6EC, 1.0F), Ink.TEXT);
		}

		ink.pop();
		taken(0.0F, y - 2.0F, 14.0F + w + 20.0F, y + h);
		return y + h + 6.0F;
	}

	/** Whether what comes over the radio at that height reaches into large words (in a small window it may). */
	public static boolean reaches(Ink ink, String name, String words, float y, String title, String under) {
		List<String> rows = ink.split(words, Math.min(220.0F, ink.width * 0.40F), Ink.TEXT);
		float right = ink.width(name, Ink.TEXT) + 22.0F;

		for (String row : rows) {
			right = Math.max(right, ink.width(row, Ink.TEXT));
		}

		float wide = Math.min(ink.engravedWidth(title, 2.0F, 3.0F), ink.width - 24.0F);
		return y + 15.0F + rows.size() * 10.0F > begins(ink, under(ink, under).size()) - 3.0F && right + 14.0F > (ink.width - wide) / 2.0F;
	}

	/** Something added, at the lower right. */
	public static void gain(Ink ink, String icon, String words, int colour, float y, float in, float time) {
		float w = ink.width(words, Ink.TEXT);
		float x = ink.width - 11.0F - w + (1.0F - in) * 14.0F;
		ink.push().pale(in);
		breath(ink, x - 44.0F, y - 3.0F, ink.width, y + 10.0F, 0.5F, true);
		Icons.draw(ink, icon, x - 14.5F, y - 1.9F, 11.0F, Ink.tone(colour, 1.0F), time);
		ink.text(words, x, y, Ink.tone(colour, 1.0F), Ink.TEXT);
		ink.pop();
	}

	/** The way: a small lamp where it is, or at the edge with a pointer to the side one has to turn to. */
	public static void marker(Ink ink, float x, float y, boolean seen, String far, float strong, float time, boolean speeder) {
		int light = speeder ? 0x6FD6F2 : Sheet.LAMP;
		float beat = 0.5F + 0.5F * (float) Math.sin(time * 2.4F);
		boolean behind = false;

		// (Behind words that stand there: faint, and without its number.)
		for (float[] said : SAID) {
			behind |= x + 9.0F > said[0] && x - 9.0F < said[2] && y + 17.0F > said[1] && y - 5.0F < said[3];
		}

		ink.push().pale(behind ? strong * 0.3F : strong);
		ink.glow(x, y, 9.0F + 2.0F * beat, Ink.tone(light, 0.38F));
		ink.diamond(x, y, 5.0F, Ink.tone(0x04141A, 0.7F));
		ink.path(new float[] {x, y - 5.0F, x + 5.0F, y, x, y + 5.0F, x - 5.0F, y}, true, 1.0F, Ink.tone(light, 1.0F));

		if (speeder) {
			// (A nose, a seat, two fins: small and seen from above.)
			ink.path(new float[] {x, y - 2.8F, x, y + 1.6F}, false, 1.6F, Ink.tone(light, 1.0F));
			ink.path(new float[] {x - 1.8F, y + 2.0F, x, y + 0.6F, x + 1.8F, y + 2.0F}, false, 1.0F, Ink.tone(light, 1.0F));
		} else {
			ink.diamond(x, y, 2.0F, Ink.tone(light, 1.0F));
		}

		if (!seen) {
			float side = x < ink.width / 2.0F ? -1.0F : 1.0F;
			float tip = x + side * (10.0F + beat);
			ink.path(new float[] {tip - side * 3.0F, y - 3.5F, tip, y, tip - side * 3.0F, y + 3.5F}, false, 1.2F, Ink.tone(light, 0.9F));
		}

		if (!behind) {
			ink.middle(far, x, y + 8.0F, Ink.tone(Sheet.WORDS, 0.95F), Ink.TEXT);
		}

		ink.pop();
	}

	/** One of several things to begin with: a small light where it is. */
	public static void choice(Ink ink, float x, float y, float strong) {
		ink.push().pale(strong);
		ink.glow(x, y, 6.0F, Ink.tone(Sheet.LAMP, 0.30F));
		ink.diamond(x, y, 3.4F, Ink.tone(0x04141A, 0.7F));
		ink.path(new float[] {x, y - 3.4F, x + 3.4F, y, x, y + 3.4F, x - 3.4F, y}, true, 0.9F, Ink.tone(Sheet.LAMP, 1.0F));
		ink.pop();
	}

	/** What the light is that one looks at: over it, on dark glass. */
	public static void chosen(Ink ink, String words, float x, float y) {
		float half = ink.width(words, Ink.TEXT) / 2.0F + 5.0F;
		float right = y - 22.0F < goalsFoot ? goalsLeft - 4.0F : ink.width - 4.0F;
		float cx = Math.max(half + 4.0F, Math.min(x, right - half));
		int glass = Ink.tone(0x04141A, 0.62F);
		ink.glass(cx - half, y - 22.0F, cx + half, y - 9.0F, 3.0F, glass, glass);
		ink.middle(words, cx, y - 19.0F, Ink.tone(Sheet.LAMP, 0.95F), Ink.TEXT);
	}

	/** Where words over heads stand already in this picture. */
	private static final List<float[]> SAID = new ArrayList<>();
	/** Where low lines, notices and calls stand: words over heads keep off them (in the picture after). */
	private static final List<float[]> TAKEN = new ArrayList<>();

	/** A new picture: nobody has said anything in it yet. */
	public static void hush() {
		SAID.clear();
		SAID.addAll(TAKEN);
		TAKEN.clear();
	}

	/** Something stands there in this picture: words over heads keep off it. */
	public static void taken(float left, float top, float right, float foot) {
		if (TAKEN.size() > 8) {
			// (Nobody has asked for them: a picture without words over heads.)
			TAKEN.clear();
		}

		TAKEN.add(new float[] {left, top, right, foot});
	}

	/** What someone near says, over their head ({@code y}: the lower edge). */
	public static void bark(Ink ink, float x, float y, List<String> rows, float strong) {
		float w = 0.0F;

		for (String row : rows) {
			w = Math.max(w, ink.width(row, Ink.TEXT));
		}

		float h = rows.size() * 10.0F;
		float cx = Math.clamp(x, w / 2.0F + 9.0F, Math.max(w / 2.0F + 9.0F, ink.width - w / 2.0F - 9.0F));
		float top = Math.max(7.0F, y - h - 7.0F);

		if (top - 4.0F < goalsFoot && cx + w / 2.0F + 6.0F > goalsLeft) {
			cx = Math.max(w / 2.0F + 9.0F, goalsLeft - w / 2.0F - 6.0F);
		}

		// Two who stand together and both say something: the one over the other (or under it, where there is no room above).
		boolean under = false;

		for (int i = 0; i < SAID.size(); i++) {
			float[] other = SAID.get(i);

			if (cx - w / 2.0F - 6.0F < other[2] && cx + w / 2.0F + 6.0F > other[0] && top - 4.0F < other[3] && top + h + 6.0F > other[1]) {
				under |= other[1] - h - 7.0F <= 3.0F;
				top = under ? other[3] + 5.0F : other[1] - h - 7.0F;
				i = -1;

				if (top - 4.0F < goalsFoot && cx + w / 2.0F + 6.0F > goalsLeft) {
					cx = Math.max(w / 2.0F + 9.0F, goalsLeft - w / 2.0F - 6.0F);
				}
			}
		}

		SAID.add(new float[] {cx - w / 2.0F - 6.0F, top - 4.0F, cx + w / 2.0F + 6.0F, top + h + 6.0F});
		ink.push().pale(strong);
		int glass = Ink.tone(0x04141A, 0.62F);
		ink.glass(cx - w / 2.0F - 6.0F, top - 4.0F, cx + w / 2.0F + 6.0F, top + h + 2.0F, 3.0F, glass, glass);
		float tip = Math.clamp(x, cx - w / 2.0F, cx + w / 2.0F);
		ink.quad(tip - 3.5F, top + h + 2.0F, glass, tip + 3.5F, top + h + 2.0F, glass, tip, top + h + 6.0F, glass, tip, top + h + 6.0F, glass);

		for (int i = 0; i < rows.size(); i++) {
			ink.middle(rows.get(i), cx, top + i * 10.0F, Ink.tone(0xE8F0EC, 1.0F), Ink.TEXT);
		}

		ink.pop();
	}

	/** The nearest point at which something of that half width does not stand in the words of the goals. */
	public static float[] besideGoals(float x, float y, float half) {
		float left = goalsLeft - 26.0F - half;

		if (x <= left || y - 8.0F >= goalsFoot) {
			return new float[] {x, y};
		}

		return x - left < goalsFoot + 8.0F - y ? new float[] {left, y} : new float[] {x, goalsFoot + 8.0F};
	}

	/** Where what is to be done begins, as a share of the picture's width (1: nothing stands there). */
	public static float goalsFrom() {
		return goalsLeft == Float.MAX_VALUE ? 1.0F : goalsFrom;
	}

	/** Where the list of what is to be done ends, at the bottom. */
	public static float goalsFoot() {
		return goalsFoot;
	}

	/** How wide a line may be that has the foot of the goals beside it, from the left edge of the picture; 0: they are not in its way. */
	public static float beside(Ink ink, float top, float wide) {
		return top - 2.0F < goalsFoot && ink.width / 2.0F + wide / 2.0F + 6.0F > goalsLeft && wide + 14.0F > goalsLeft ? goalsLeft - 14.0F : 0.0F;
	}

	/** A line low in the picture: a hint, or a thought. {@code lift}: how much higher than usual. */
	public static void low(Ink ink, String words, float in, float lift) {
		float half = SheetHud.wide(ink, words) / 2.0F + 6.0F;
		float top = SheetHud.top(ink, words) - lift;
		float cx = ink.width / 2.0F;

		// (Beside a long list of what is to be done, not across it.)
		if (top - 2.0F < goalsFoot && cx + half > goalsLeft) {
			cx = Math.min(cx, Math.max(half + 2.0F, goalsLeft - half));
		}

		ink.push().move(cx - ink.width / 2.0F, -lift);
		SheetHud.thought(ink, words, in);
		ink.pop();
		taken(cx - half, top, cx + half, top + SheetHud.high(ink, words) - 7.0F);
	}

	/** An answer one may give. */
	public record Offer(String words, boolean said) {
	}

	/** What stands low in the picture in a conversation. {@code shown}: how many letters by now; {@code since}: ticks since the line was whole, below 0: not yet; {@code lit}: how much each answer glows. */
	public record Talk(String name, int colour, boolean radio, boolean scene, String words, int shown, List<Offer> offers, float[] lit, float since, float in) {
	}

	/** A conversation: who speaks, the words, the answers. Returns where the answers are (x0, y0, x1, y1), none while they are not there. */
	public static List<float[]> talk(Ink ink, Talk talk, float time) {
		List<float[]> boxes = new ArrayList<>();
		float wide = Math.min(ink.width - 44.0F, 400.0F);
		float left = Math.round((ink.width - wide) / 2.0F);
		List<String> rows = ink.split(talk.words, wide, Ink.TEXT);
		List<List<String>> offered = new ArrayList<>();
		float answersHigh = 0.0F;

		for (Offer offer : talk.offers) {
			List<String> parts = ink.split(offer.words, wide - 34.0F, Ink.TEXT);
			offered.add(parts);
			answersHigh += parts.size() * 10.0F + 8.0F;
		}

		float bottom = ink.height - 22.0F;
		float top = Math.round(bottom - answersHigh - (answersHigh > 0.0F ? 9.0F : 0.0F) - rows.size() * 11.0F - 17.0F);
		int words = talk.scene ? 0xA9BBBB : talk.radio ? 0xD2E6EE : 0xF0F1E9;
		hush(ink, talk.in, top);
		ink.push().pale(talk.in);

		if (!talk.scene) {
			float w = ink.engravedWidth(talk.name, Ink.TEXT, 1.0F);
			ink.glow(left - 7.0F, top + 3.8F, 9.0F, Ink.tone(talk.colour, 0.30F));
			ink.diamond(left - 7.0F, top + 3.8F, 2.6F, Ink.tone(talk.colour, 1.0F));
			ink.engraved(talk.name, left, top, Ink.tone(talk.colour, 1.0F), Ink.TEXT, 1.0F);
			ink.sweep(left - 7.0F, top + 11.0F, left + w + 70.0F, top + 11.0F + ink.dot, Ink.tone(talk.colour, 0.6F), Ink.tone(talk.colour, 0.0F));

			if (talk.radio) {
				boolean speaks = talk.since < 0.0F;

				for (int i = 0; i < 7; i++) {
					float tall = speaks ? 1.0F + 3.4F * (float) Math.abs(Math.sin(time * (5.0F + i * 1.3F) + i * 1.9F)) : 0.8F;
					ink.line(left + w + 9.0F + i * 2.6F, top + 3.8F - tall, left + w + 9.0F + i * 2.6F, top + 3.8F + tall, 0.9F, Ink.tone(talk.colour, speaks ? 0.7F : 0.4F));
				}
			}
		}

		float y = top + 17.0F;
		int still = talk.shown;

		for (String row : rows) {
			if (still <= 0) {
				break;
			}

			ink.text(row.length() <= still ? row : row.substring(0, still), left, y, Ink.tone(words, 1.0F), Ink.TEXT);
			still -= row.length() + 1;
			y += 11.0F;
		}

		y = top + 17.0F + rows.size() * 11.0F + 7.0F;

		if (talk.since >= 0.0F && offered.isEmpty()) {
			// It goes on: a small lamp that sinks and rises.
			float x = left + wide - 5.0F;
			float down = ink.height - 17.0F + 1.6F * (float) Math.sin(time * 3.4F);
			ink.glow(x, down, 8.0F, Ink.tone(Sheet.LAMP, 0.35F));
			ink.path(new float[] {x - 4.0F, down - 1.8F, x, down + 2.2F, x + 4.0F, down - 1.8F}, false, 1.3F, Ink.tone(Sheet.LAMP, 1.0F));
		}

		for (int i = 0; i < offered.size() && talk.since >= 0.0F; i++) {
			// (One after the other, but all of them at once to be chosen.)
			float come = Math.clamp((talk.since - i * 1.6F) / 5.0F, 0.0F, 1.0F);
			float on = i < talk.lit.length ? talk.lit[i] : 0.0F;
			List<String> parts = offered.get(i);
			float high = parts.size() * 10.0F + 8.0F;
			boxes.add(new float[] {left - 9.0F, y, left + wide, y + high});
			ink.push().move((1.0F - come) * -7.0F, 0.0F).pale(come);

			if (on > 0.01F) {
				ink.sweep(left - 9.0F, y + 0.5F, left + wide, y + high - 0.5F, Ink.tone(Sheet.LAMP, 0.24F * on), Ink.tone(Sheet.LAMP, 0.02F * on));
				ink.fill(left - 9.0F, y + 0.5F, left - 7.5F, y + high - 0.5F, Ink.tone(Sheet.LAMP, on));
			}

			boolean said = talk.offers.get(i).said;
			int tone = Ink.mix(said ? 0x6F8786 : 0xB4C6C2, 0xFFFFFF, on) & 0xFFFFFF;
			ink.glass(left - 1.0F, y + 2.5F, left + 11.0F, y + 13.5F, 2.0F, Ink.tone(Sheet.LAMP, 0.08F + 0.20F * on), Ink.tone(0x04141A, 0.45F));
			ink.edge(left - 1.0F, y + 2.5F, left + 11.0F, y + 13.5F, 2.0F, Ink.tone(on > 0.5F ? Sheet.LAMP : Sheet.SALT, said ? 0.22F : 0.35F + 0.5F * on));
			ink.middle(Integer.toString(i + 1), left + 5.3F, y + 4.5F, Ink.tone(Ink.mix(said ? 0x6F8786 : 0xA9BBBB, Sheet.LAMP, on) & 0xFFFFFF, 1.0F), Ink.TEXT);

			for (int r = 0; r < parts.size(); r++) {
				ink.text(parts.get(r), left + 18.0F, y + 4.5F + r * 10.0F, Ink.tone(tone, 1.0F), Ink.TEXT);
			}

			ink.pop();
			y += high;
		}

		ink.pop();
		return boxes;
	}

	/** The dark that rises from below in a conversation (to a little above the words), and the bar on top. */
	private static void hush(Ink ink, float in, float top) {
		float low = Math.min(ink.height * 0.62F, top + 14.0F);
		ink.fill(0.0F, 0.0F, ink.width, in * Math.min(22.0F, ink.height / 14.0F), 0xF0000000);
		ink.fall(0.0F, low - ink.height * 0.28F, ink.width, low, Ink.tone(0x031014, 0.0F), Ink.tone(0x031014, 0.58F * in));
		ink.fall(0.0F, low, ink.width, ink.height, Ink.tone(0x031014, 0.58F * in), Ink.tone(0x020A0D, 0.90F * in));
	}
}
