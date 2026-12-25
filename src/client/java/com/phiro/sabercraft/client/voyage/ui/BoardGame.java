package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.nbt.CompoundTag;

import com.phiro.sabercraft.voyage.Boards;

/**
 * Phase 34: a table with what was found on it, and one question after the other: the two things that
 * together answer it are joined by a thread of light. A wrong pair is only no answer.
 */
final class BoardGame extends GameSheet {
	private final Boards.Board board;
	private final List<Boards.Card> cards = new ArrayList<>();
	private final List<Boards.Question> questions = new ArrayList<>();
	/** What was joined, for each question answered. */
	private final List<Set<String>> joined = new ArrayList<>();
	private final Set<String> picked = new LinkedHashSet<>();
	private int now;
	private float answered = 9.0F;
	private float wrong = 9.0F;
	private int errors;
	private String shown = "";

	BoardGame(CompoundTag tag) {
		super(tag);
		this.board = Boards.of(this.gameId);
		Set<String> known = new java.util.HashSet<>(Book.strings(tag.getListOrEmpty("known")));

		for (Boards.Card card : this.board.cards()) {
			if (known.contains(card.id())) {
				this.cards.add(card);
			}
		}

		for (Boards.Question question : this.board.questions()) {
			if (question.answers().stream().anyMatch(known::containsAll)) {
				this.questions.add(question);
			}
		}
	}

	private String key(String rest) {
		return "board." + this.board.id() + "." + rest;
	}

	@Override
	protected float wide() {
		return 520.0F;
	}

	@Override
	protected float high() {
		return 360.0F;
	}

	@Override
	protected float lingers() {
		return 1.0E9F;
	}

	@Override
	protected String[] hints() {
		return new String[] {};
	}

	private void pick(String id) {
		if (this.now >= this.questions.size() || this.answered < 0.9F) {
			return;
		}

		this.touched = true;
		this.shown = id;

		if (!this.picked.remove(id)) {
			this.picked.add(id);
			this.click();
		} else {
			this.tock();
		}

		if (this.picked.size() < 2) {
			return;
		}

		Boards.Question question = this.questions.get(this.now);

		if (question.answers().stream().anyMatch(this.picked::equals)) {
			this.joined.add(new LinkedHashSet<>(this.picked));
			this.now++;
			this.answered = 0.0F;
			this.errors = 0;
			this.wrong = 9.0F;
			this.good(0.9F + this.now * 0.1F);
		} else {
			this.wrong = 0.0F;
			this.errors++;
			this.host.sound("voyage.ui_tick", 0.6F, 0.55F);
		}

		this.picked.clear();
	}

	@Override
	protected void play(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		this.answered += this.passed;
		this.wrong += this.passed;
		boolean tight = this.tight();
		boolean done = this.now >= this.questions.size();
		float mid = Math.min(150.0F, (x1 - x0) * 0.36F);
		float foot = tight ? 36.0F : 52.0F;
		float cx = (x0 + x1) / 2.0F;
		float cy = (y0 + y1 - foot) / 2.0F;
		int n = this.cards.size();
		float cw = Math.min(tight ? 119.0F : 126.0F, (x1 - x0 - mid) / 2.0F - 8.0F);
		float ch = tight ? 24.0F : 32.0F;
		int left = (n + 1) / 2;
		float[][] at = new float[n][];

		for (int i = 0; i < n; i++) {
			boolean west = i < left;
			int in = west ? left : n - left;
			int k = west ? i : i - left;
			float room = (y1 - y0 - foot) / Math.max(1, in);
			float y = y0 + room * (k + 0.5F);
			float bow = (float) Math.sin((k + 0.5F) / in * Math.PI) * 8.0F;
			at[i] = new float[] {west ? x0 + cw / 2.0F + 8.0F - bow : x1 - cw / 2.0F - 8.0F + bow, y, (part(i * 17 + 3) - 0.5F) * 3.0F};
		}

		// The threads.
		for (int q = 0; q < this.joined.size(); q++) {
			float y = cy - 8.0F + q * 8.0F;
			float in = q == this.joined.size() - 1 ? Math.min(1.0F, this.answered / 0.7F) : 1.0F;

			for (int i = 0; i < n; i++) {
				if (this.joined.get(q).contains(this.cards.get(i).id())) {
					float side = at[i][0] < cx ? 1.0F : -1.0F;
					this.thread(at[i][0] + side * cw / 2.0F, at[i][1], cx - side * mid * 0.42F, y, in, Ink.tone(LAMP, 0.42F));
				}
			}
		}

		for (int i = 0; i < n; i++) {
			if (this.picked.contains(this.cards.get(i).id())) {
				float side = at[i][0] < cx ? 1.0F : -1.0F;
				this.thread(at[i][0] + side * cw / 2.0F, at[i][1], cx - side * mid * 0.5F, cy, this.glide("thread." + i, 1.0F, 0.2F), Ink.tone(TEAL, 0.95F));
			} else {
				this.glideFrom("thread." + i, 0.0F);
			}
		}

		// The question in the middle.
		float shake = this.wrong < 0.35F ? (float) Math.sin(this.wrong * 60.0F) * (0.35F - this.wrong) * 8.0F : 0.0F;
		String words = Words.of(done ? this.key("end") : this.key("q." + this.questions.get(this.now).id()));
		boolean pause = !done && this.answered < 2.6F && this.now > 0;

		if (pause || done && this.answered < 2.6F && this.now > 0) {
			words = Words.of(this.key("a." + this.questions.get(this.now - 1).id()));
		}

		List<String> rows = ink.split(words, mid - 18.0F, BODY);
		float h = Math.max(40.0F, rows.size() * 10.0F + 20.0F);
		boolean warm = done || pause;
		ink.glow(cx, cy, mid * 0.7F, Ink.tone(warm ? LAMP : TEAL, 0.16F));
		ink.glass(cx - mid / 2.0F + shake, cy - h / 2.0F, cx + mid / 2.0F + shake, cy + h / 2.0F, 7.0F, Ink.tone(warm ? 0x3A2E18 : 0x0E3A40, 0.96F), Ink.tone(warm ? 0x1C1508 : 0x06191E, 0.97F));
		ink.edge(cx - mid / 2.0F + shake, cy - h / 2.0F, cx + mid / 2.0F + shake, cy + h / 2.0F, 7.0F, Ink.tone(this.wrong < 0.5F ? RUST : warm ? LAMP : TEAL, 0.9F));

		for (int q = 0; q < this.questions.size(); q++) {
			this.lamp(cx + (q - (this.questions.size() - 1) / 2.0F) * 9.0F, cy - h / 2.0F + 5.0F, 1.6F, q < this.now ? 1.0F : 0.0F);
		}

		float ty = cy - rows.size() * 5.0F + 4.0F;

		for (String row : rows) {
			ink.middle(row, cx + shake, ty, Ink.tone(warm ? 0xFFE7BF : WORDS, 1.0F), BODY);
			ty += 10.0F;
		}

		for (int i = 0; i < n; i++) {
			this.card(i, at[i][0], at[i][1], cw, ch);
		}

		// Below: what the thing one looks at tells.
		float fy = y1 - foot + 6.0F;
		ink.thread(x0, x1, fy - 3.0F, Ink.tone(SALT, 0.25F));

		if (done && this.answered > 2.6F) {
			this.button("end", Words.of("game.board.end"), cx - 70.0F, y1 - (tight ? 22.0F : 27.0F), cx + 70.0F, y1 - (tight ? 5.0F : 9.0F), true, () -> {
				this.host.sound("voyage.game_done", 0.8F, 1.0F);
				this.host.send("game.done", this.gameId, new CompoundTag());
				this.close();
			});
			return;
		}

		String look = this.wrong < 2.4F ? "game.board.no." + ((this.errors - 1) % 3 + 1) : this.shown.isEmpty() ? "game.board.look" : this.key("card." + this.shown + ".about");

		if (this.errors >= 3 && this.wrong >= 2.4F && !done) {
			// (Someone who gets stuck is helped along.)
			look = this.key("q." + this.questions.get(this.now).id() + ".help");
		}

		float w = Math.min(x1 - x0 - 10.0F, 420.0F);
		float y = fy + 1.0F;

		for (String row : ink.split(Words.of(look), w, tight ? SMALL : BODY)) {
			ink.middle(row, cx, y, Ink.tone(this.wrong < 2.4F ? 0xFFB9A4 : DIM, 1.0F), tight ? SMALL : BODY);
			y += ink.row(tight ? SMALL : BODY);
		}
	}

	private void thread(float ax, float ay, float bx, float by, float in, int argb) {
		float px = ax;
		float py = ay;
		int n = 14;

		for (int i = 1; i <= Math.round(n * in); i++) {
			float t = i / (float) n;
			float nx = ax + (bx - ax) * t;
			float ny = ay + (by - ay) * (t * t * (3.0F - 2.0F * t)) + (float) Math.sin(t * Math.PI) * 4.0F;
			this.ink.line(px, py, nx, ny, 3.0F, Ink.tone(argb, (argb >>> 24) / 255.0F * 0.25F));
			this.ink.line(px, py, nx, ny, 1.0F, argb);
			px = nx;
			py = ny;
		}
	}

	private void card(int i, float x, float y, float w, float h) {
		Ink ink = this.ink;
		Boards.Card card = this.cards.get(i);
		boolean picked = this.picked.contains(card.id());
		boolean at = this.box("card." + card.id(), x - w / 2.0F, y - h / 2.0F, x + w / 2.0F, y + h / 2.0F, () -> this.pick(card.id()));

		if (at) {
			this.shown = card.id();
		}

		float near = this.lit("card." + i, at || picked);
		float x0 = x - w / 2.0F;
		float y0 = y - h / 2.0F - near * 1.0F;
		ink.fall(x0 + 3.0F, y0 + h, x0 + w - 3.0F, y0 + h + 4.0F, Ink.tone(0, 0.4F), 0);
		ink.glass(x0, y0, x0 + w, y0 + h, 4.0F, Ink.tone(picked ? 0x1F5556 : 0x173F44, 0.97F), Ink.tone(0x0A2327, 0.97F));
		ink.edge(x0, y0, x0 + w, y0 + h, 4.0F, Ink.mix(Ink.tone(SALT, 0.4F), Ink.tone(picked ? TEAL : LAMP, 1.0F), near));
		float s = Math.min(16.0F, h * 0.56F);
		Icons.draw(ink, card.icon(), x0 + 6.0F, y0 + (h - s) / 2.0F, s, Ink.tone(Ink.mix(0xBFE9DF, 0xFFE7BF, near), 1.0F), this.time);
		List<String> rows = ink.split(Words.of(this.key("card." + card.id())), w - s - 16.0F, SMALL);
		float ty = y0 + h / 2.0F - Math.min(3, rows.size()) * ink.row(SMALL) / 2.0F + 1.0F;

		for (int k = 0; k < Math.min(3, rows.size()); k++) {
			ink.text(rows.get(k), x0 + s + 11.0F, ty, Ink.tone(WORDS, 1.0F), SMALL);
			ty += ink.row(SMALL);
		}
	}

	@Override
	public void solveForTest() {
		this.answered = 9.0F;

		if (this.now < this.questions.size()) {
			for (Set<String> pair : this.questions.get(this.now).answers()) {
				if (this.cards.stream().map(Boards.Card::id).toList().containsAll(pair)) {
					this.picked.clear();
					List.copyOf(pair).forEach(this::pick);
					return;
				}
			}
		} else {
			this.pressForTest("end");
		}
	}
}
