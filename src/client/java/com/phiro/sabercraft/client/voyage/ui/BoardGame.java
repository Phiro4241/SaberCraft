package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.nbt.CompoundTag;

import com.phiro.sabercraft.voyage.Boards;

/**
 * Phase 34: a table with what was found on it, and one question after the other: under it stand two empty places, and the
 * two things that together answer it go there. What a thing tells is written on it. Whoever puts down a wrong one is told
 * which of the two was right, and that one stays; whoever stays stuck is told what to look for, and in the end the things
 * that fit begin to glow. What was found out stands there until one goes on.
 */
final class BoardGame extends GameSheet {
	/** After so many mistakes, or so many seconds, somebody says what to look for; after so many more the right things glow. */
	private static final int HELP = 2;
	private static final int SHOW = 4;
	private static final float HELP_AFTER = 40.0F;
	private static final float SHOW_AFTER = 90.0F;

	private final Boards.Board board;
	private final List<Boards.Card> cards = new ArrayList<>();
	private final List<Boards.Question> questions = new ArrayList<>();
	/** In the order in which they were put down. */
	private final List<String> picked = new ArrayList<>();
	private int now;
	/** The question is answered, and the answer stands there. */
	private boolean answered;
	private float since = 9.0F;
	private float wrong = 9.0F;
	private int errors;
	private float idle;
	/** What was said to the last pair (empty: nothing). */
	private String said = "";
	private String over = "";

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

	private String name(String card) {
		return Words.of(this.key("card." + card));
	}

	@Override
	protected float wide() {
		return 540.0F;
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

	private boolean done() {
		return this.now >= this.questions.size();
	}

	/** Whether a thing says something about the question that is asked now. */
	private boolean fits(String card) {
		return !this.done() && this.questions.get(this.now).answers().stream()
				.anyMatch(pair -> pair.contains(card) && pair.stream().allMatch(id -> this.cards.stream().anyMatch(c -> c.id().equals(id))));
	}

	private void pick(String id) {
		if (this.done() || this.answered) {
			return;
		}

		this.touched = true;
		this.said = "";

		if (this.picked.remove(id)) {
			this.tock();
			return;
		}

		this.picked.add(id);
		this.click();

		if (this.picked.size() < 2) {
			return;
		}

		Boards.Question question = this.questions.get(this.now);

		if (question.answers().stream().anyMatch(Set.copyOf(this.picked)::equals)) {
			this.answered = true;
			this.since = 0.0F;
			this.good(1.0F + this.now * 0.1F);
			return;
		}

		this.wrong = 0.0F;
		this.errors++;
		this.host.sound("voyage.ui_tick", 0.6F, 0.55F);
		String one = this.picked.get(0);
		String other = this.picked.get(1);

		if (this.fits(one) == this.fits(other)) {
			this.said = this.fits(one) ? Words.or(this.key("q." + question.id() + ".both"), Words.of("game.board.no.both")) : Words.of("game.board.no.none", this.name(one), this.name(other));
			this.picked.clear();
		} else {
			String right = this.fits(one) ? one : other;
			this.said = Words.of("game.board.no.half", this.name(right), this.name(right.equals(one) ? other : one));
			this.picked.retainAll(List.of(right));
		}
	}

	private void next() {
		this.answered = false;
		this.picked.clear();
		this.said = "";
		this.errors = 0;
		this.idle = 0.0F;
		this.since = 0.0F;
		this.now++;
	}

	private void end() {
		this.host.sound("voyage.game_done", 0.8F, 1.0F);
		this.host.send("game.done", this.gameId, new CompoundTag());
		this.close();
	}

	@Override
	protected void play(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		this.since += this.passed;
		this.wrong += this.passed;
		this.idle += this.answered || this.done() ? 0.0F : this.passed;
		this.over = "";
		boolean tight = this.tight();
		float cx = (x0 + x1) / 2.0F;

		if (this.done()) {
			this.told(x0, y0, x1, y1);
			return;
		}

		Boards.Question question = this.questions.get(this.now);
		// The question, and which one it is.
		String number = Words.of("game.board.number", this.now + 1, this.questions.size());
		float y = y0;

		if (tight) {
			// (Beside what is to be done, so that the cards below have room for their words.)
			ink.right(number, x1 - 2.0F, y0 - 17.0F, Ink.tone(DIM, 1.0F), SMALL);
		} else {
			ink.middle(number, cx, y0, Ink.tone(DIM, 1.0F), SMALL);
			y += ink.row(SMALL) + 3.0F;
		}

		float shake = this.wrong < 0.35F ? (float) Math.sin(this.wrong * 60.0F) * (0.35F - this.wrong) * 8.0F : 0.0F;
		float half = Math.min(170.0F, (x1 - x0) / 2.0F - 6.0F);
		List<String> rows = ink.split(Words.of(this.key((this.answered ? "a." : "q.") + question.id())), half * 2.0F - 20.0F, BODY);
		// (As high for a question as for its answer, so that nothing jumps.)
		int most = Math.max(ink.split(Words.of(this.key("a." + question.id())), half * 2.0F - 20.0F, BODY).size(), ink.split(Words.of(this.key("q." + question.id())), half * 2.0F - 20.0F, BODY).size());
		float h = most * 10.0F + (tight ? 7.0F : 13.0F);
		int tone = this.answered ? LAMP : TEAL;
		ink.glow(cx, y + h / 2.0F, half * 0.8F, Ink.tone(tone, 0.14F));
		ink.glass(cx - half + shake, y, cx + half + shake, y + h, 6.0F, Ink.tone(this.answered ? 0x3A2E18 : 0x0E3A40, 0.96F), Ink.tone(this.answered ? 0x1C1508 : 0x06191E, 0.97F));
		ink.edge(cx - half + shake, y, cx + half + shake, y + h, 6.0F, Ink.tone(this.wrong < 0.5F ? RUST : tone, 0.9F));
		float ty = y + (h - rows.size() * 10.0F) / 2.0F + 1.0F;

		for (String row : rows) {
			ink.middle(row, cx + shake, ty, Ink.tone(this.answered ? 0xFFE7BF : WORDS, 1.0F), BODY);
			ty += 10.0F;
		}

		y += h + (tight ? 3.0F : 7.0F);
		// Two places for the two things.
		float sw = Math.min(138.0F, (x1 - x0) / 2.0F - 14.0F);
		float sh = tight ? 15.0F : 21.0F;
		ink.middle("+", cx, y + sh / 2.0F - 4.0F, Ink.tone(SALT, 0.9F), BODY);

		for (int i = 0; i < 2; i++) {
			this.place(i, i == 0 ? cx - 10.0F - sw : cx + 10.0F, y, sw, sh);
		}

		y += sh + (tight ? 4.0F : 9.0F);
		// Below everything: what is to be done, what was wrong, what a thing tells.
		float foot = tight ? 21.0F : 40.0F;
		int n = this.cards.size();
		int across = n <= 6 ? 3 : 4;
		int down = (n + across - 1) / across;
		float gap = tight ? 4.0F : 7.0F;
		float cw = Math.min(152.0F, (x1 - x0 - gap * (across - 1)) / across);
		float ch = Math.min(tight ? 46.0F : 62.0F, (y1 - foot - y - gap * (down - 1)) / down);

		for (int i = 0; i < n; i++) {
			int row = i / across;
			int in = Math.min(across, n - row * across);
			float left = cx - (in * cw + (in - 1) * gap) / 2.0F;
			this.card(this.cards.get(i), left + i % across * (cw + gap), y + row * (ch + gap), cw, ch);
		}

		float fy = y1 - foot + (tight ? 2.0F : 6.0F);
		ink.thread(x0, x1, fy - 2.0F, Ink.tone(SALT, 0.25F));

		if (this.answered) {
			this.button("next", Words.of("game.board.next"), cx - 60.0F, fy + 3.0F, cx + 60.0F, fy + (tight ? 19.0F : 22.0F), true, this::next);
			return;
		}

		boolean help = this.errors >= HELP || this.idle > HELP_AFTER;
		String look = !this.said.isEmpty() ? this.said : !this.over.isEmpty() ? Words.of(this.key("card." + this.over + ".about")) : help ? Words.of(this.key("q." + question.id() + ".help"))
				: Words.of(this.picked.isEmpty() ? "game.board.look" : "game.board.second");
		int ink2 = !this.said.isEmpty() ? 0xFFB9A4 : this.over.isEmpty() && help ? 0xFFE7BF : DIM;
		float ly = fy + 2.0F;

		for (String row : ink.split(look, Math.min(x1 - x0 - 10.0F, 440.0F), tight ? SMALL : BODY)) {
			ink.middle(row, cx, ly, Ink.tone(ink2, 1.0F), tight ? SMALL : BODY);
			ly += ink.row(tight ? SMALL : BODY);
		}
	}

	/** All of it once more, one answer after the other. */
	private void told(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		boolean tight = this.tight();
		float cx = (x0 + x1) / 2.0F;
		float w = Math.min(x1 - x0 - 12.0F, 400.0F);
		float left = cx - w / 2.0F;
		float y = y0 + (tight ? 2.0F : 14.0F);

		for (int q = 0; q < this.questions.size(); q++) {
			float in = Math.clamp((this.since - q * 0.5F) / 0.5F, 0.0F, 1.0F);
			String id = this.questions.get(q).id();
			this.lamp(left + 2.0F, y + 4.0F, 2.2F, in);
			ink.text(Words.of(this.key("q." + id)), left + 12.0F, y, Ink.tone(DIM, in), SMALL);
			y += ink.row(SMALL) + 1.0F;

			for (String row : ink.split(Words.of(this.key("a." + id)), w - 14.0F, BODY)) {
				ink.text(row, left + 12.0F, y, Ink.tone(WORDS, in), BODY);
				y += 10.0F;
			}

			y += tight ? 5.0F : 12.0F;
		}

		float in = Math.clamp((this.since - this.questions.size() * 0.5F) / 0.5F, 0.0F, 1.0F);
		y += tight ? 0.0F : 4.0F;

		for (String row : ink.split(Words.of(this.key("end")), w, BODY)) {
			ink.middle(row, cx, y, Ink.tone(0xFFE7BF, in), BODY);
			y += 10.0F;
		}

		this.button("end", Words.of("game.board.end"), cx - 70.0F, y1 - (tight ? 18.0F : 24.0F), cx + 70.0F, y1 - 1.0F, true, this::end);
	}

	/** One of the two places: empty, or with what was put there. */
	private void place(int i, float x, float y, float w, float h) {
		Ink ink = this.ink;
		boolean full = i < this.picked.size();
		boolean turn = !full && i == this.picked.size();
		float breath = 0.5F + 0.5F * (float) Math.sin(this.time * 3.2F);
		ink.glass(x, y, x + w, y + h, 4.0F, Ink.tone(full ? this.answered ? 0x4A3A1C : 0x1F5556 : 0x0B2529, 0.95F), Ink.tone(full ? 0x0A2327 : 0x061519, 0.95F));
		ink.edge(x, y, x + w, y + h, 4.0F, full ? Ink.tone(this.answered ? LAMP : TEAL, 1.0F) : Ink.tone(SALT, turn ? 0.35F + 0.35F * breath : 0.25F));

		if (!full) {
			ink.middle(Words.of("game.board.place", i + 1), x + w / 2.0F, y + (h - ink.row(SMALL)) / 2.0F + 1.0F, Ink.tone(DIM, turn ? 1.0F : 0.6F), SMALL);
			return;
		}

		String id = this.picked.get(i);
		float s = h * 0.62F;
		String icon = this.cards.stream().filter(card -> card.id().equals(id)).findFirst().map(Boards.Card::icon).orElse("finds");
		Icons.draw(ink, icon, x + 6.0F, y + (h - s) / 2.0F, s, Ink.tone(0xFFE7BF, 1.0F), this.time);
		ink.text(this.name(id), x + s + 11.0F, y + (h - ink.row(SMALL)) / 2.0F + 1.0F, Ink.tone(WORDS, 1.0F), SMALL);
	}

	private void card(Boards.Card card, float x0, float y, float w, float h) {
		Ink ink = this.ink;
		boolean picked = this.picked.contains(card.id());
		boolean at = this.box("card." + card.id(), x0, y, x0 + w, y + h, () -> this.pick(card.id()));

		if (at) {
			this.over = card.id();
		}

		float near = this.lit("card." + card.id(), (at || picked) && !this.answered);
		boolean show = !this.answered && (this.errors >= SHOW || this.idle > SHOW_AFTER) && this.fits(card.id());
		float pale = this.answered && !picked ? 0.45F : 1.0F;
		float y0 = y - near;
		float breath = 0.5F + 0.5F * (float) Math.sin(this.time * 2.6F);

		if (show) {
			ink.glow(x0 + w / 2.0F, y0 + h / 2.0F, w * 0.62F, Ink.tone(LAMP, 0.10F + 0.14F * breath));
		}

		ink.fall(x0 + 3.0F, y0 + h, x0 + w - 3.0F, y0 + h + 4.0F, Ink.tone(0, 0.4F), 0);
		ink.glass(x0, y0, x0 + w, y0 + h, 4.0F, Ink.tone(picked ? 0x1F5556 : 0x173F44, 0.97F * pale), Ink.tone(0x0A2327, 0.97F * pale));
		ink.edge(x0, y0, x0 + w, y0 + h, 4.0F, Ink.mix(show ? Ink.tone(LAMP, 0.45F + 0.4F * breath) : Ink.tone(SALT, 0.4F * pale), Ink.tone(picked ? TEAL : LAMP, 1.0F), near));
		boolean tight = this.tight();
		var font = h < 54.0F ? SMALL : BODY;
		float s = tight ? 10.0F : 14.0F;
		float in = tight ? 3.0F : 5.0F;
		Icons.draw(ink, card.icon(), x0 + 5.0F, y0 + in, s, Ink.tone(Ink.mix(0xBFE9DF, 0xFFE7BF, near), pale), this.time);
		List<String> name = ink.split(this.name(card.id()), w - s - 14.0F, font);
		float ty = y0 + in + (s - Math.min(2, name.size()) * ink.row(font)) / 2.0F + 1.0F;

		for (int k = 0; k < Math.min(2, name.size()); k++) {
			ink.text(name.get(k), x0 + s + 9.0F, ty, Ink.tone(0xFFE7BF, pale), font);
			ty += ink.row(font);
		}

		// What it tells, as much as there is room for (all of it stands below when one points at it).
		float fy = y0 + in + Math.max(s, name.size() * ink.row(font)) + (tight ? 1.0F : 2.0F);
		List<String> fact = ink.split(Words.of(this.key("card." + card.id() + ".fact")), w - 11.0F, font);
		int room = Math.clamp((int) ((y0 + h - 1.0F - fy) / ink.row(font)), 0, fact.size());

		for (int k = 0; k < room; k++) {
			boolean more = k == room - 1 && room < fact.size();
			ink.text(more ? ink.fit(fact.get(k) + " …", w - 9.0F, font) : fact.get(k), x0 + 6.0F, fy, Ink.tone(WORDS, 0.88F * pale), font);
			fy += ink.row(font);
		}
	}

	@Override
	public void solveForTest() {
		if (this.done()) {
			this.since = 9.0F;
			this.pressForTest("end");
			return;
		}

		if (this.answered) {
			this.pressForTest("next");
			return;
		}

		for (Set<String> pair : this.questions.get(this.now).answers()) {
			if (this.cards.stream().map(Boards.Card::id).toList().containsAll(pair)) {
				this.picked.clear();
				List.copyOf(pair).forEach(this::pick);
				return;
			}
		}
	}
}
