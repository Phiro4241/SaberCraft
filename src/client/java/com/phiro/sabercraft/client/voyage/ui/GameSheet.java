package com.phiro.sabercraft.client.voyage.ui;

import java.util.Random;

import org.lwjgl.glfw.GLFW;

import net.minecraft.nbt.CompoundTag;

/**
 * Phase 34: what all small games have in common: the frame with a line that says what is wanted,
 * the light when it is done, the word to the server, and that nobody is held up for long: after two
 * failures it becomes easier. One may always leave; then nothing was won and nothing lost.
 */
abstract class GameSheet extends Glass {
	protected final String game;
	protected final String gameId;
	/** 0 (very easy) to 3. */
	protected final int level;
	protected final Random random;
	private float won = -1.0F;
	private boolean told;
	private float failed = 9.0F;
	protected boolean touched;

	GameSheet(CompoundTag tag) {
		this.game = tag.getStringOr("game", "");
		this.gameId = tag.getStringOr("id", "");
		this.level = Math.clamp(tag.getIntOr("level", 1), 0, 3);
		// (The same riddle each time one comes back to it.)
		this.random = new Random(this.gameId.hashCode() * 31L + this.level * 7919L + tag.getIntOr("turn", 0) * 104729L);
	}

	static GameSheet of(CompoundTag tag) {
		return switch (tag.getStringOr("game", "")) {
			case "gears" -> new GearsGame(tag);
			case "tuner" -> new TunerGame(tag);
			case "lens" -> new LensGame(tag);
			case "board" -> new BoardGame(tag);
			case "slice" -> new SliceGame(tag);
			case "hook" -> new HookGame(tag);
			default -> new RouterGame(tag);
		};
	}

	/** The game itself, between these edges. */
	protected abstract void play(float x0, float y0, float x1, float y1);

	/** How large its frame is at most. */
	protected float wide() {
		return 430.0F;
	}

	protected float high() {
		return 330.0F;
	}

	/** What the keys do (pairs). */
	protected abstract String[] hints();

	protected boolean over() {
		return this.won >= 0.0F;
	}

	/** 0..1 since it was won. */
	protected float glory() {
		return this.won < 0.0F ? 0.0F : Math.min(1.0F, this.won / 0.6F);
	}

	/** Light that fades after a failure (1..0). */
	protected float sorry() {
		return Math.max(0.0F, 1.0F - this.failed / 0.9F);
	}

	protected void win() {
		if (this.won < 0.0F) {
			this.won = 0.0F;
			this.host.sound("voyage.game_done", 0.8F, 1.0F);
		}
	}

	/** It went wrong: said to the server, which makes it easier after the second time. */
	protected void fail() {
		this.failed = 0.0F;
		this.host.sound("voyage.game_bad", 0.6F, 1.0F);
		this.host.send("game.failed", this.gameId, new CompoundTag());
	}

	protected void good(float pitch) {
		this.host.sound("voyage.game_ok", 0.5F, pitch);
	}

	/** How long one has to look at it after winning (seconds). */
	protected float lingers() {
		return 1.3F;
	}

	@Override
	protected void draw() {
		Ink ink = this.ink;
		boolean tight = this.tight();
		this.failed += this.passed;

		if (this.won >= 0.0F) {
			this.won += this.passed;

			if (this.won > this.lingers() && !this.told) {
				this.told = true;
				this.host.send("game.done", this.gameId, new CompoundTag());
				this.close();
			}
		}

		this.dim(1.0F);
		this.panel(this.wide(), this.high());
		float in = tight ? 9.0F : 14.0F;
		float y = this.py0 + (tight ? 11.0F : 14.0F);
		String title = Words.or("game." + this.gameId + ".title", Words.of("game." + this.game + ".title"));
		String wanted = Words.or("game." + this.gameId + ".goal", Words.of("game." + this.game + ".goal"));
		ink.engraved(title, this.px0 + in + 2.0F, y, Ink.tone(LAMP, 0.95F), SMALL, 1.0F);
		this.lamp(this.px1 - in - 5.0F, y + 3.5F, 2.4F, this.glory());
		y += ink.row(SMALL) + 2.0F;

		for (String row : ink.split(wanted, this.px1 - this.px0 - in * 2.0F - 4.0F, BODY)) {
			ink.text(row, this.px0 + in + 2.0F, y, Ink.tone(WORDS, 1.0F), BODY);
			y += 10.0F;
		}

		y += 2.0F;
		ink.thread(this.px0 + in, this.px1 - in, y, Ink.tone(SALT, 0.3F));
		float foot = this.py1 - (tight ? 20.0F : 24.0F);
		String[] hints = this.hints();
		String[] pairs = java.util.Arrays.copyOf(hints, hints.length + 2);
		pairs[hints.length] = "ESC";
		pairs[hints.length + 1] = Words.of("game.leave");
		this.keys(this.px1 - in, this.py1 - (tight ? 15.0F : 17.0F), pairs);
		this.play(this.px0 + in, y + 5.0F, this.px1 - in, foot);
		ink.layer();
		float sorry = this.sorry();

		if (sorry > 0.0F) {
			ink.edge(this.px0, this.py0, this.px1, this.py1, 9.0F, Ink.tone(RUST, sorry));
			ink.fall(this.px0 + 9.0F, this.py0, this.px1 - 9.0F, this.py0 + 26.0F, Ink.tone(RUST, 0.22F * sorry), 0);
			ink.fall(this.px0 + 9.0F, this.py1 - 26.0F, this.px1 - 9.0F, this.py1, 0, Ink.tone(RUST, 0.22F * sorry));
		}

		if (this.won >= 0.0F) {
			float t = Math.min(1.0F, this.won / 0.9F);
			float x = this.px0 - 80.0F + (this.px1 - this.px0 + 160.0F) * t;
			float l = Math.clamp(x - 70.0F, this.px0 + 9.0F, this.px1 - 9.0F);
			float m = Math.clamp(x, this.px0 + 9.0F, this.px1 - 9.0F);
			float r = Math.clamp(x + 40.0F, this.px0 + 9.0F, this.px1 - 9.0F);
			ink.sweep(l, this.py0 + 1.0F, m, this.py1 - 1.0F, Ink.tone(LAMP, 0.0F), Ink.tone(LAMP, 0.16F));
			ink.sweep(m, this.py0 + 1.0F, r, this.py1 - 1.0F, Ink.tone(LAMP, 0.16F), Ink.tone(LAMP, 0.0F));
			ink.edge(this.px0, this.py0, this.px1, this.py1, 9.0F, Ink.tone(LAMP, 0.9F * Math.min(1.0F, this.won * 4.0F)));
		}
	}

	/** How much time is left, as a thin fuse. */
	protected void fuse(float x0, float x1, float y, float left) {
		Ink ink = this.ink;
		float to = x0 + (x1 - x0) * Math.clamp(left, 0.0F, 1.0F);
		int tone = left < 0.25F ? RUST : LAMP;
		ink.across(x0, x1, y, Ink.tone(SALT, 0.16F));
		ink.line(x0, y, Ink.tone(tone, 0.25F), to, y, Ink.tone(tone, 0.95F), 1.2F);
		ink.glow(to, y, 5.0F + (float) Math.sin(this.time * 23.0F), Ink.tone(tone, 0.8F));
	}

	@Override
	protected void back() {
		if (this.over()) {
			return;
		}

		this.host.send("game.quit", this.gameId, new CompoundTag());
		this.close();
	}

	protected static boolean go(int key) {
		return key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
	}

	protected static float turned(float from, float to) {
		float d = (to - from) % 360.0F;
		return d > 180.0F ? d - 360.0F : d < -180.0F ? d + 360.0F : d;
	}

	@Override
	protected boolean quick() {
		return true;
	}
}
