package com.phiro.sabercraft.client.voyage;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Phase 34: the end of the chapter, over its last film ({@code cue "credits"}): the pages of a
 * harbour book, one after the other. A page is a big title, some lines of names and what became of
 * them, a sentence, or who made it all.
 */
public final class VoyageCredits {
	private static final int GOLD = 0xE8C46A;
	private static final int CREAM = 0xF2ECDC;
	private static final int PALE = 0xD6CCB4;
	/** Ticks between two rows, and how long one takes to come. */
	private static final int STEP = 11;
	private static final int IN = 16;
	private static final int OUT = 22;
	/** From one column to the other. */
	private static final int WIDE = 232;
	private static final int DOTS = 34;

	private record Row(String name, String state) {
	}

	private static String kind = "";
	private static String head = "";
	private static List<Row> rows = List.of();
	private static int ticks;
	private static int from = -1;

	private VoyageCredits() {
	}

	static void init() {
		VoyageClient.on("credits", VoyageCredits::page);
	}

	private static void page(CompoundTag tag) {
		kind = tag.getStringOr("kind", "");
		head = tag.getStringOr("head", "");
		ticks = tag.getIntOr("ticks", 100);
		from = VoyageClient.age();
		List<Row> read = new ArrayList<>();
		ListTag list = tag.getListOrEmpty("rows");

		for (int i = 0; i < list.size(); i++) {
			String[] parts = list.getStringOr(i, "").split("\\|", 2);
			read.add(new Row(parts[0], parts.length > 1 ? parts[1] : ""));
		}

		rows = read;
	}

	static void clear() {
		from = -1;
	}

	static void draw(GuiGraphicsExtractor graphics, Font font, int width, int height, float partial) {
		if (from < 0) {
			return;
		}

		float t = VoyageClient.age() - from + partial;

		if (t >= ticks) {
			return;
		}

		float all = Mth.clamp((ticks - t) / OUT, 0.0F, 1.0F);

		switch (kind) {
			case "title" -> {
				veil(graphics, width, height, 70, 110, in(t, 0) * all * 0.3F);
				tracked(graphics, font, words(head), width / 2.0F, height * 0.36F, 1.0F, 3, GOLD, in(t, 0) * all);
				rule(graphics, width / 2, Math.round(height * 0.36F) + 15, Math.round(54 * in(t, 6)), in(t, 6) * all);
				large(graphics, font, rows.isEmpty() ? "" : words(rows.getFirst().name), width, Math.round(height * 0.36F) + 25, in(t, 14) * all);
			}
			case "line" -> {
				String text = words(head);
				veil(graphics, width, height, font.width(text) / 2 + 8, 80, in(t, 0) * all * 0.34F);
				graphics.text(font, text, (width - font.width(text)) / 2, height / 2 - 4, colour(CREAM, in(t, 0) * all));
			}
			case "credit" -> {
				// As at the end of the first chapter: a gold rule, and wide capitals under it.
				String text = Component.translatable("sabercraft.story.hud.end_credit").getString();
				int y = height / 2 - 4;
				float strong = Mth.clamp(t / 30.0F, 0.0F, 1.0F) * all;
				int wide = tracked(graphics, font, text, width / 2.0F, y, 1.0F, 2, GOLD, strong);
				rule(graphics, width / 2, y - 6, Math.round((wide / 2.0F + 6) * Mth.clamp(t / 30.0F, 0.0F, 1.0F)), strong);
			}
			default -> book(graphics, font, width, height, t, all);
		}
	}

	/** One page of the book: whose it is, and a line for each: the name, dots, what is written behind it. */
	private static void book(GuiGraphicsExtractor graphics, Font font, int width, int height, float t, float all) {
		int high = 24 + rows.size() * 17;
		int y = (height - high) / 2;
		int wide = WIDE;

		// As wide as its longest line needs, with a few dots left between the name and what is written behind it.
		for (Row row : rows) {
			wide = Math.max(wide, font.width(row.name.equals("me") ? own() : words(row.name)) + font.width(words(row.state)) + DOTS);
		}

		wide = Math.min(wide, width - 16);
		int left = (width - wide) / 2;
		veil(graphics, width, height, wide / 2 + 16, 92, in(t, 0) * all * 0.62F);
		tracked(graphics, font, words(head), width / 2.0F, y, 1.0F, 2, GOLD, in(t, 0) * all);
		rule(graphics, width / 2, y + 13, Math.round(wide / 2.0F * in(t, 4)), in(t, 4) * all * 0.8F);
		y += 24;

		for (int i = 0; i < rows.size(); i++) {
			Row row = rows.get(i);
			float in = in(t, 14 + i * STEP) * all;

			if (in > 0.02F) {
				String name = row.name.equals("me") ? own() : words(row.name);
				String state = words(row.state);
				int slide = Math.round((1.0F - in(t, 14 + i * STEP)) * 4.0F);
				graphics.text(font, name, left, y + slide, colour(CREAM, in));
				// What is behind the name comes after it, as if somebody were still writing.
				float later = in(t, 14 + i * STEP + 9) * all;
				int right = left + wide - font.width(state);
				int dot = font.width(".") + 3;

				for (int x = left + font.width(name) + 6; x < right - 5; x += dot) {
					int snapped = left + (x - left + dot - 1) / dot * dot;

					if (snapped < right - 5) {
						graphics.text(font, ".", snapped, y + slide, colour(PALE, later * 0.4F));
					}
				}

				graphics.text(font, state, right, y + slide, colour(PALE, later));
			}

			y += 17;
		}
	}

	/** The picture goes a little darker behind the words, softly to both sides. */
	private static void veil(GuiGraphicsExtractor graphics, int width, int height, int half, int soft, float strong) {
		for (int x = 0; x < width; x += 2) {
			float off = (Math.abs(x + 1 - width / 2.0F) - half) / soft;
			float share = 1.0F - Mth.clamp(off, 0.0F, 1.0F);
			int alpha = Math.round(share * share * (3.0F - 2.0F * share) * strong * 255.0F);

			if (alpha > 3) {
				graphics.fill(x, 0, x + 2, height, alpha << 24 | 0x0B0D12);
			}
		}
	}

	private static String own() {
		Minecraft client = Minecraft.getInstance();
		return client.player == null ? "" : client.player.getGameProfile().name();
	}

	private static String words(String key) {
		return VoyageClient.text(key).getString();
	}

	private static float in(float t, int from) {
		float x = Mth.clamp((t - from) / IN, 0.0F, 1.0F);
		return x * x * (3.0F - 2.0F * x);
	}

	private static int colour(int rgb, float strong) {
		return Math.max(4, Math.round(Mth.clamp(strong, 0.0F, 1.0F) * 255.0F)) << 24 | rgb;
	}

	private static void rule(GuiGraphicsExtractor graphics, int x, int y, int half, float strong) {
		if (half > 0 && strong > 0.02F) {
			graphics.fill(x - half, y, x + half, y + 1, Math.round(Mth.clamp(strong, 0.0F, 1.0F) * 140.0F) << 24 | GOLD);
		}
	}

	private static void large(GuiGraphicsExtractor graphics, Font font, String text, int width, int y, float strong) {
		if (strong > 0.02F) {
			graphics.pose().pushMatrix();
			graphics.pose().translate(width / 2.0F, y);
			graphics.pose().scale(2.6F, 2.6F);
			graphics.text(font, text, -font.width(text) / 2, 0, colour(CREAM, strong));
			graphics.pose().popMatrix();
		}
	}

	/** Capitals with air between them; returns how wide they are. */
	private static int tracked(GuiGraphicsExtractor graphics, Font font, String words, float middle, float y, float scale, int track, int rgb, float strong) {
		String text = words.toUpperCase(Locale.ROOT);
		int wide = -track;

		for (int i = 0; i < text.length(); i++) {
			wide += font.width(String.valueOf(text.charAt(i))) + track;
		}

		if (strong > 0.02F) {
			graphics.pose().pushMatrix();
			graphics.pose().translate(middle, y);
			graphics.pose().scale(scale, scale);
			int x = -wide / 2;

			for (int i = 0; i < text.length(); i++) {
				String letter = String.valueOf(text.charAt(i));
				graphics.text(font, letter, x, 0, colour(rgb, strong));
				x += font.width(letter) + track;
			}

			graphics.pose().popMatrix();
		}

		return wide;
	}
}
