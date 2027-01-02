package com.phiro.sabercraft.client.voyage.ui;

import java.util.List;

import net.minecraft.nbt.CompoundTag;
import org.lwjgl.glfw.GLFW;

import com.phiro.sabercraft.voyage.Reading;

/**
 * Phase 34: words that have the picture for themselves, white on black. The card of a mission (what was brought to
 * its end, what time it is, what it is called and what it is about) stays until the player puts it away; a time of day
 * or a sentence between two scenes goes by itself once it can have been read, or sooner if the player wants. The story
 * waits meanwhile ({@code VoyageSession.waits}), and the key that puts it away does nothing else.
 */
public final class StoryCard extends Glass {
	/** For the tests: nobody reads there. */
	public static boolean hastyForTest;
	/** How long the last one stood there, or was to stand (ticks; the card of a mission: 0). */
	private static int neededForTest;

	private final String quest;
	private final int number;
	private final String done;
	private final String words;
	/** After the story: what there is still to be done, or null. */
	private final net.minecraft.nbt.@org.jspecify.annotations.Nullable ListTag free;
	private final boolean race;
	/** Seconds after which it goes by itself; 0: never. */
	private final float until;
	/** It was black already when it came. */
	private final boolean dark;
	private final Runnable after;
	private boolean told;
	/** Seconds when it was put away, below 0: it is not. */
	private float away = -1.0F;

	/** {@code dark}: the picture is black already; {@code after}: what the picture does once it is gone. */
	public StoryCard(CompoundTag tag, boolean dark, Runnable after) {
		this.quest = tag.getStringOr("quest", "");
		this.number = tag.getIntOr("number", 0);
		this.done = tag.getStringOr("done", "");
		this.words = tag.getStringOr("words", "");
		this.free = tag.contains("free") ? tag.getListOrEmpty("free") : null;
		this.race = tag.getBooleanOr("race", false);
		this.dark = dark || !this.words.isEmpty();
		this.after = after;
		// (Part of the time the black before and after it gives already.)
		int needed = this.words.isEmpty() ? 0 : Reading.ticks(Words.of(this.words));
		this.until = this.words.isEmpty() ? 0.0F : Math.max(0.05F, (needed - tag.getIntOr("stay", 0)) / 20.0F);
		neededForTest = needed;
	}

	/** Whether it is the card of a mission. */
	public boolean mission() {
		return this.words.isEmpty();
	}

	/** Whether nothing of the world is seen behind it any more. */
	public boolean covers() {
		return this.dark || this.opening(0.0F, 0.45F) >= 1.0F;
	}

	public static int neededForTest() {
		return neededForTest;
	}

	@Override
	protected void draw() {
		Ink ink = this.ink;
		float black = this.dark ? 1.0F : this.opening(0.0F, 0.45F);
		ink.fill(0.0F, 0.0F, ink.width, ink.height, Ink.tone(0x000000, black));

		if (this.free != null) {
			this.free(this.free);
		} else if (this.mission()) {
			this.card();
		} else {
			line(ink, Words.of(this.words), 1.0F);

			if (this.until > 1.2F) {
				this.goesOn(this.opening(0.5F, 0.5F) * 0.7F);
			}
		}

		if (this.away >= 0.0F ? this.time - this.away > 0.22F : this.until > 0.0F && this.time > this.until || hastyForTest && this.time > 0.6F) {
			this.close();
		}
	}

	/** Words between two scenes, in the middle of the black picture. */
	public static void line(Ink ink, String words, float in) {
		boolean brief = words.length() <= 34;
		float size = brief ? 1.5F : 1.0F;
		List<String> rows = brief ? ink.split(words, ink.width - 40.0F, size) : even(ink, words, Math.min(300.0F, ink.width - 40.0F));
		float high = brief ? 15.0F : 12.0F;
		float cx = ink.width / 2.0F;
		float y = Math.round(ink.height / 2.0F - rows.size() * high / 2.0F - 6.0F);

		for (String row : rows) {
			ink.middle(row, cx, y, Ink.tone(0xE8E2D4, in), size);
			y += high;
		}

		y += 5.0F;
		ink.thread(cx - 46.0F, cx + 46.0F, y, Ink.tone(LAMP, 0.55F * in));
		ink.diamond(cx, y + ink.dot / 2.0F, 2.0F, Ink.tone(LAMP, 0.9F * in));
	}

	/** In rows of about one length: no single word is left over for the last. */
	private static List<String> even(Ink ink, String words, float wide) {
		List<String> rows = ink.split(words, wide, BODY);

		for (float less = wide - 8.0F; rows.size() > 1 && less > wide * 0.6F && ink.width(rows.getLast(), BODY) < wide * 0.5F; less -= 8.0F) {
			List<String> next = ink.split(words, less, BODY);

			if (next.size() > rows.size()) {
				break;
			}

			rows = next;
		}

		return rows;
	}

	private void card() {
		Ink ink = this.ink;
		float gone = this.away < 0.0F ? 1.0F : Math.clamp(1.0F - (this.time - this.away) / 0.2F, 0.0F, 1.0F);
		float cx = ink.width / 2.0F;
		float wide = Math.min(310.0F, ink.width - 44.0F);
		List<String> about = even(ink, Words.or("quest." + this.quest + ".about", ""), wide);
		String called = Words.of("quest." + this.quest);
		float size = 2.0F;

		while (size > 1.0F && ink.width(called, size) > wide) {
			size -= 0.25F;
		}

		List<String> name = ink.split(called, wide, size);
		String when = Words.or(this.quest + ".next", "");
		boolean over = !this.done.isEmpty() && Words.has("quest." + this.done);
		float high = (over ? 26.0F : 0.0F) + 14.0F + name.size() * 21.0F + 16.0F + about.size() * 12.0F;
		float y = Math.max(8.0F, Math.round((ink.height - 18.0F - high) / 2.0F));
		ink.push().pale(gone);

		if (over) {
			String words = Words.of("card.done", Words.of("quest." + this.done));
			float in = this.opening(0.1F, 0.6F);
			float w = ink.width(words, BODY);
			ink.path(new float[] {cx - w / 2.0F - 13.0F, y + 4.0F, cx - w / 2.0F - 10.5F, y + 6.6F, cx - w / 2.0F - 5.5F, y + 1.0F}, false, 1.4F, Ink.tone(TEAL, in));
			ink.middle(words, cx, y, Ink.tone(0x9ADCCF, in), BODY);
			y += 26.0F;
		}

		float in = this.opening(over ? 0.7F : 0.2F, 0.7F);
		String number = Words.of("card.mission", this.number);
		ink.middle(when.isEmpty() ? number : number + "  \u00b7  " + when, cx, y, Ink.tone(LAMP, in), BODY);
		y += 14.0F;

		for (String row : name) {
			ink.middle(row, cx, y, Ink.tone(0xF4EFE4, in), size);
			y += 21.0F;
		}

		y += 2.0F;
		float half = 30.0F + 60.0F * in;
		ink.thread(cx - half, cx + half, y, Ink.tone(LAMP, 0.7F * in));
		ink.glow(cx, y, 9.0F, Ink.tone(LAMP, 0.35F * in));
		ink.diamond(cx, y + ink.dot / 2.0F, 2.6F, Ink.tone(LAMP, in));
		y += 14.0F;

		for (int i = 0; i < about.size(); i++) {
			// (One line after the other, faster than anybody reads.)
			ink.middle(about.get(i), cx, y, Ink.tone(0xD0DAD6, this.opening((over ? 1.1F : 0.6F) + i * 0.12F, 0.5F)), BODY);
			y += 12.0F;
		}

		this.goesOn(this.opening(over ? 1.6F : 1.1F, 0.6F) * (0.82F + 0.18F * (float) Math.sin(this.time * 3.0F)));
		ink.pop();
	}

	/** The story is over: the coast stays open, and there is this left to be done on it. */
	private void free(net.minecraft.nbt.ListTag open) {
		Ink ink = this.ink;
		float gone = this.away < 0.0F ? 1.0F : Math.clamp(1.0F - (this.time - this.away) / 0.2F, 0.0F, 1.0F);
		float cx = ink.width / 2.0F;
		float wide = Math.min(392.0F, ink.width - 36.0F);
		List<String> about = even(ink, Words.of(open.isEmpty() ? "card.free.all" : "card.free.about"), Math.min(320.0F, wide));
		List<String> last = even(ink, Words.of(this.race ? "card.free.race" : "card.free.map"), Math.min(320.0F, wide));
		float high = 38.0F + about.size() * 12.0F + (open.isEmpty() ? 0.0F : 8.0F + open.size() * 14.0F) + 8.0F + last.size() * 12.0F;
		float y = Math.max(6.0F, Math.round((ink.height - 18.0F - high) / 2.0F));
		ink.push().pale(gone);
		float in = this.opening(0.2F, 0.7F);
		ink.middle(Words.of("card.free"), cx, y, Ink.tone(0xF4EFE4, in), 2.0F);
		y += 23.0F;
		float half = 30.0F + 60.0F * in;
		ink.thread(cx - half, cx + half, y, Ink.tone(LAMP, 0.7F * in));
		ink.glow(cx, y, 9.0F, Ink.tone(LAMP, 0.35F * in));
		ink.diamond(cx, y + ink.dot / 2.0F, 2.6F, Ink.tone(LAMP, in));
		y += 14.0F;

		for (int i = 0; i < about.size(); i++) {
			ink.middle(about.get(i), cx, y, Ink.tone(0xD0DAD6, this.opening(0.6F + i * 0.12F, 0.5F)), BODY);
			y += 12.0F;
		}

		y += open.isEmpty() ? 0.0F : 8.0F;

		for (int i = 0; i < open.size(); i++) {
			CompoundTag one = open.getCompoundOrEmpty(i);
			float at = this.opening(1.0F + i * 0.1F, 0.4F);
			String where = one.contains("x") ? ChartSheet.nearest((float) one.getDoubleOr("x", 0.0), (float) one.getDoubleOr("z", 0.0)) : "";
			String asks = one.getBooleanOr("begun", false) ? Words.of("card.free.begun") : ChartSheet.asks(one);
			String place = where.isEmpty() || one.getStringOr("who", "").isEmpty() && !one.getBooleanOr("begun", false) ? "" : "  \u00b7  " + Words.of("place." + where);
			float x0 = cx - wide / 2.0F;
			Icons.draw(ink, "side", x0, y - 1.0F, 9.0F, Ink.tone(TEAL, at), this.time);
			String name = ink.fit(Words.of("quest." + one.getStringOr("quest", "")), wide * 0.38F, BODY);
			// (Where there is no room for the place as well, it is on the chart.)
			float room = wide - 24.0F - ink.width(name, BODY);
			ink.text(name, x0 + 14.0F, y, Ink.tone(0xFFE7BF, at), BODY);
			ink.right(ink.width(asks + place, BODY) <= room ? asks + place : ink.fit(asks, room, BODY), cx + wide / 2.0F, y, Ink.tone(0xBFE9DF, at), BODY);
			y += 14.0F;
		}

		y += 8.0F;

		for (String row : last) {
			ink.middle(row, cx, y, Ink.tone(DIM, this.opening(1.5F, 0.5F)), BODY);
			y += 12.0F;
		}

		this.goesOn(this.opening(1.8F, 0.6F) * (0.82F + 0.18F * (float) Math.sin(this.time * 3.0F)));
		ink.pop();
	}

	/** Low in the picture: how to go on. */
	private void goesOn(float in) {
		Ink ink = this.ink;
		String key = Words.of("card.key");
		String words = Words.of("card.go");
		float w = ink.width(key, SMALL) + 6.0F;
		float all = w + 5.0F + ink.width(words, SMALL);
		float x = ink.width / 2.0F - all / 2.0F;
		float y = ink.height - 19.0F;
		ink.push().pale(in);
		this.cap(key, x, y, SMALL);
		ink.text(words, x + w + 5.0F, y, Ink.tone(SALT, 0.9F), SMALL);
		ink.pop();
	}

	/** The player has read it. */
	private void put() {
		// (Not by a key that was on its way when it came.)
		if (this.away < 0.0F && this.time > (this.mission() ? 0.5F : 0.3F)) {
			this.away = this.time;
			this.click();
		}
	}

	@Override
	protected boolean key(int key) {
		if (key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
			this.put();
		}

		return true;
	}

	@Override
	protected boolean grab(float x, float y, int button) {
		if (button == 0) {
			this.put();
		}

		return true;
	}

	@Override
	protected void back() {
		this.put();
	}

	@Override
	public boolean careful() {
		return false;
	}

	@Override
	public boolean blurs() {
		return false;
	}

	@Override
	protected void gone() {
		if (!this.told) {
			this.told = true;
			this.host.send("read", "", new CompoundTag());
			this.after.run();
		}
	}
}
