package com.phiro.sabercraft.client.voyage.ui;

import java.util.List;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.nbt.CompoundTag;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageHud;

/**
 * Phase 34: what the screens' own things leave on the picture while one walks: a thought written low
 * in it (what is read or looked at), and the ember of the hand lamp while it burns.
 */
public final class SheetHud implements HudElement {
	private static String thought = "";
	private static int thoughtAge;
	private static int thoughtLong;
	private static boolean lamp;
	private static boolean far;
	private static float ember = 1.0F;
	private static float emberShown = 1.0F;
	private static float shown;
	/** How far the low lines make way for the one the game itself writes there (the name of a room, of a thing taken in hand). */
	private static float raise;
	private static float narrow;
	/** Whether the thought has gone over the crosshair: it stays there then, instead of jumping back. */
	private static boolean over;

	private SheetHud() {
	}

	static void init() {
		HudElementRegistry.addLast(SaberCraft.id("voyage_sheets"), new SheetHud());
		VoyageClient.on("thought", tag -> say(tag.getStringOr("key", ""), tag.getIntOr("ticks", 80)));
		VoyageClient.on("lamp", SheetHud::lamp);
	}

	static void say(String key) {
		say(key, 70);
	}

	private static void say(String key, int ticks) {
		thought = key;
		over = false;
		thoughtLong = ticks;
		thoughtAge = 0;
	}

	private static void lamp(CompoundTag tag) {
		lamp = tag.getBooleanOr("on", false);
		ember = tag.getFloatOr("ember", 1.0F);
		far = tag.getBooleanOr("far", false);
	}

	/** Whether the hand lamp burns, and how much ember is left. */
	static boolean lampOn() {
		return lamp && VoyageClient.active();
	}

	/** Whether it has the glass of a lighthouse, whose light goes further. */
	static boolean lampFar() {
		return far;
	}

	static float ember() {
		return ember;
	}

	static void tick(Minecraft client) {
		raise += ((((com.phiro.sabercraft.mixin.client.HudAccessor) client.gui.hud).sabercraft$overlayMessageTime() > 0 ? 14.0F : 0.0F) - raise) * 0.4F;

		if (!VoyageClient.active()) {
			lamp = false;
			thought = "";
			return;
		}

		if (!client.isPaused() && !thought.isEmpty() && ++thoughtAge > thoughtLong) {
			thought = "";
		}

		emberShown += (ember - emberShown) * 0.15F;
		shown += ((lamp ? 1.0F : 0.0F) - shown) * 0.2F;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();

		if (!VoyageClient.active() || client.gui.hud.isHidden() || FilmPlayer.running()) {
			return;
		}

		GameInk ink = new GameInk(graphics);
		float time = VoyageClient.age() / 20.0F;

		if (!thought.isEmpty()) {
			float in = Math.clamp(Math.min(thoughtAge / 6.0F, (thoughtLong - thoughtAge) / 10.0F), 0.0F, 1.0F);
			ink.push().move(0.0F, -over(ink));
			thought(ink, Words.of(thought), in);
			ink.pop();
		}

		if (shown > 0.02F) {
			ember(ink, ink.width / 2.0F + 104.0F, ink.height - 13.0F, emberShown, shown, time);
		}

		ink.layer();
	}

	/** Whether a thought stands there. */
	public static boolean thinking() {
		return !thought.isEmpty();
	}

	/** How much room a thought takes just now: hints stand above it. */
	public static float thoughtHigh(Ink ink) {
		return thought.isEmpty() || over(ink) > 0.0F ? 0.0F : high(ink, Words.of(thought));
	}

	/** How much room a thought takes over the crosshair just now. */
	public static float overHigh(Ink ink) {
		return over(ink) > 0.0F ? high(ink, Words.of(thought)) : 0.0F;
	}

	/** How much of a thought that went over the crosshair shows just now. */
	public static float above() {
		return thought.isEmpty() || !over ? 0.0F : Math.clamp(Math.min(thoughtAge / 6.0F, (thoughtLong - thoughtAge) / 10.0F), 0.0F, 1.0F);
	}

	/** How far up a long thought goes in a small window: not across what the use key does now, but over the crosshair. */
	private static float over(Ink ink) {
		over = !thought.isEmpty() && (over || VoyageHud.prompts() && top(ink, Words.of(thought)) < ink.height / 2.0F + 34.0F);
		return over ? ink.height / 2.0F - 44.0F : 0.0F;
	}

	/** Lets what stands low in the picture be no wider than this for now; 0: as wide as always. */
	public static void narrow(float wide) {
		narrow = wide;
	}

	/** How wide such a line may be. */
	private static float most(Ink ink) {
		float most = Math.min(320.0F, ink.width * 0.74F);
		return narrow > 0.0F ? Math.min(most, Math.max(narrow, 150.0F)) : most;
	}

	/** How much room such a line takes. */
	public static float high(Ink ink, String words) {
		return ink.split(words, most(ink), Ink.TEXT).size() * 10.0F + 16.0F;
	}

	/** How wide such a line is, at its longest row. */
	public static float wide(Ink ink, String words) {
		float w = 0.0F;

		for (String row : ink.split(words, most(ink), Ink.TEXT)) {
			w = Math.max(w, ink.width(row, Ink.TEXT));
		}

		return w;
	}

	/** Where such a line begins, at the top. */
	public static float top(Ink ink, String words) {
		return ink.height - 53.0F - high(ink, words) - raise;
	}

	/** A line low in the picture, on a breath of dark glass. */
	static void thought(Ink ink, String words, float in) {
		float wide = most(ink);
		List<String> rows = ink.split(words, wide, Ink.TEXT);
		float w = wide(ink, words);
		float h = rows.size() * 10.0F;
		float cx = ink.width / 2.0F;
		float y = ink.height - 64.0F - h - raise;
		int mid = Ink.tone(0x04141A, 0.74F * in);
		int none = Ink.tone(0x04141A, 0.0F);
		ink.sweep(cx - w / 2.0F - 34.0F, y - 5.0F, cx - w / 2.0F, y + h + 4.0F, none, mid);
		ink.fill(cx - w / 2.0F, y - 5.0F, cx + w / 2.0F, y + h + 4.0F, mid);
		ink.sweep(cx + w / 2.0F, y - 5.0F, cx + w / 2.0F + 34.0F, y + h + 4.0F, mid, none);
		ink.thread(cx - w / 2.0F - 20.0F, cx + w / 2.0F + 20.0F, y - 5.0F, Ink.tone(Sheet.LAMP, 0.55F * in));

		for (String row : rows) {
			ink.middle(row, cx, y, Ink.tone(Sheet.WORDS, in), Ink.TEXT);
			y += 10.0F;
		}
	}

	/** The ember in its little glass: how much is left, trembling when it is not much. */
	static void ember(Ink ink, float x, float y, float left, float in, float time) {
		ink.push().pale(in);
		boolean low = left < 0.22F;
		float beat = low ? 0.55F + 0.45F * (float) Math.abs(Math.sin(time * 4.2F)) : 1.0F;
		float flame = 0.9F + 0.1F * (float) Math.sin(time * 9.0F) * (float) Math.sin(time * 3.7F);
		int warm = low ? Sheet.RUST : Sheet.LAMP;
		ink.glow(x, y, 15.0F * flame, Ink.tone(warm, 0.34F * beat));
		ink.glass(x - 5.0F, y - 6.5F, x + 5.0F, y + 6.5F, 2.5F, Ink.tone(0x0A252B, 0.75F), Ink.tone(0x041115, 0.85F));
		float top = y + 5.5F - 11.0F * Math.clamp(left, 0.0F, 1.0F);
		ink.fall(x - 4.0F, top, x + 4.0F, y + 5.5F, Ink.tone(0xFFE0A0, 0.95F * beat), Ink.tone(Sheet.EMBER, 0.75F * beat));
		ink.edge(x - 5.0F, y - 6.5F, x + 5.0F, y + 6.5F, 2.5F, Ink.tone(Sheet.SALT, 0.7F));
		ink.line(x - 3.0F, y - 7.6F, x + 3.0F, y - 7.6F, 1.0F, Ink.tone(Sheet.SALT, 0.7F));
		ink.arc(x, y - 7.6F, 2.4F, 180.0F, 360.0F, 0.7F, Ink.tone(Sheet.SALT, 0.7F));
		ink.pop();
	}
}
