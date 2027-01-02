package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

import com.phiro.sabercraft.voyage.VoyageProgress;

/**
 * Phase 34: the journal: the story so far in one piece, the mission with what has happened on it and
 * what was learnt, tasks beside it with their steps, notes and the people one has met. What is
 * chosen on the left is told on the right.
 */
final class JournalSheet extends Book {
	private static final String STORY = "story";
	private static String kept = "";
	private String chosen = kept;

	@Override
	protected String id() {
		return "journal";
	}

	private record Row(String id, String icon, String words, String under, int tone, boolean over) {
	}

	private List<List<Row>> rows() {
		CompoundTag state = this.host.state();
		ListTag quests = state.getListOrEmpty("quests");
		List<Row> main = new ArrayList<>();
		List<Row> side = new ArrayList<>();
		List<Row> done = new ArrayList<>();
		String tracked = state.getStringOr("tracked", "");

		for (int i = 0; i < quests.size(); i++) {
			CompoundTag quest = quests.getCompoundOrEmpty(i);
			String id = quest.getStringOr("id", "");

			if (!Words.has("quest." + id)) {
				continue;
			}

			boolean big = quest.getIntOr("number", 0) > 0;
			boolean over = quest.getStringOr("stage", "").equals(VoyageProgress.DONE);
			Row row = new Row("quest." + id, over ? "done" : big ? "main" : "side", Words.of("quest." + id), id.equals(tracked) && !over ? Words.of("ui.tracked") : "",
					over ? DIM : big ? LAMP : TEAL, over);
			(over ? done : big ? main : side).add(row);
		}

		List<Row> notes = new ArrayList<>();

		for (String id : strings(state.getListOrEmpty("journal")).reversed()) {
			notes.add(new Row("note." + id, "journal", Words.or("note." + id + ".title", id), "", SALT, false));
		}

		List<Row> people = new ArrayList<>();

		for (String id : strings(state.getListOrEmpty("people"))) {
			if (Words.has("who." + id)) {
				people.add(new Row("who." + id, "person", Words.of("who." + id), "", 0xBFE9DF, false));
			}
		}

		List<Row> story = state.getListOrEmpty("story").isEmpty() ? List.of() : List.of(new Row(STORY, "journal", Words.of("ui.story"), "", LAMP, false));
		return List.of(story, main, side, notes, people, done.reversed());
	}

	/** What is open at first: the mission one is on, else whatever comes first. */
	private String first(List<List<Row>> all) {
		String tracked = "quest." + this.host.state().getStringOr("tracked", "");
		List<String> ids = all.stream().flatMap(List::stream).map(Row::id).toList();
		return ids.contains(tracked) ? tracked : ids.isEmpty() ? "" : ids.getFirst();
	}

	@Override
	protected void body() {
		Ink ink = this.ink;
		boolean tight = this.tight();
		List<List<Row>> all = this.rows();

		if (this.chosen.isEmpty() || all.stream().flatMap(List::stream).noneMatch(row -> row.id.equals(this.chosen))) {
			this.chosen = this.first(all);
		}

		if (this.chosen.isEmpty()) {
			this.nothing("ui.journal.empty");
			return;
		}

		float mid = this.bx0 + Math.clamp((this.bx1 - this.bx0) * 0.36F, 130.0F, 250.0F);
		String[] heads = {"", "ui.journal.main", "ui.journal.side", "ui.journal.notes", "ui.journal.people", "ui.journal.done"};
		float off = this.area("list", this.bx0, this.by0, mid, this.by1);
		float y = this.by0 - off;

		for (int k = 0; k < all.size(); k++) {
			if (all.get(k).isEmpty()) {
				continue;
			}

			y = heads[k].isEmpty() ? y + 2.0F : this.heading(Words.of(heads[k]), this.bx0, mid - 6.0F, y + 2.0F) + 1.0F;

			for (Row row : all.get(k)) {
				float high = row.under.isEmpty() ? 13.0F : 13.0F + ink.row(SMALL);
				boolean on = row.id.equals(this.chosen);
				boolean at = this.box(row.id, this.bx0, y, mid - 5.0F, y + high, () -> {
					this.click();
					this.chosen = row.id;
					kept = row.id;
					this.glideFrom("page", 0.0F);
					this.top("text");
				});
				float lit = this.lit("on." + row.id, on);
				float near = this.lit("at." + row.id, at);

				if (lit + near > 0.01F) {
					ink.sweep(this.bx0, y, mid - 5.0F, y + high, Ink.tone(row.over ? SALT : row.tone, 0.18F * lit + 0.09F * near), Ink.tone(row.tone, 0.0F));
					ink.fill(this.bx0, y, this.bx0 + 1.2F, y + high, Ink.tone(LAMP, lit));
				}

				Icons.draw(ink, row.icon, this.bx0 + 4.0F, y + 2.0F, 9.0F, Ink.tone(Ink.mix(row.tone, LAMP, lit * (row.over ? 1.0F : 0.0F)), 1.0F), this.time);
				ink.text(ink.fit(row.words, mid - this.bx0 - 25.0F, BODY), this.bx0 + 17.0F, y + 2.5F, Ink.tone(row.over ? Ink.mix(DIM, WORDS, Math.max(lit, near)) : WORDS, 1.0F), BODY);

				if (!row.under.isEmpty()) {
					ink.text(row.under, this.bx0 + 17.0F, y + 12.5F, Ink.tone(row.tone, 0.9F), SMALL);
				}

				y += high + 1.0F;
			}

			y += 4.0F;
		}

		this.endArea("list", y);
		ink.down(mid + 1.0F, this.by0 + 2.0F, this.by1 - 2.0F, Ink.tone(SALT, 0.16F));
		float in = this.glide("page", 1.0F, 0.18F);
		ink.push().pale(in).move((1.0F - in) * 5.0F, 0.0F);
		float x0 = mid + (tight ? 9.0F : 18.0F);

		if (this.chosen.startsWith("quest.")) {
			this.quest(this.chosen.substring(6), x0, this.by0, this.bx1, this.by1);
		} else if (this.chosen.equals(STORY)) {
			this.story(x0);
		} else if (this.chosen.startsWith("note.")) {
			this.leaf(this.chosen, x0);
		} else {
			this.person(this.chosen.substring(4), x0);
		}

		ink.pop();
	}

	private void quest(String id, float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		CompoundTag quest = new CompoundTag();
		ListTag quests = this.host.state().getListOrEmpty("quests");

		for (int i = 0; i < quests.size(); i++) {
			if (quests.getCompoundOrEmpty(i).getStringOr("id", "").equals(id)) {
				quest = quests.getCompoundOrEmpty(i);
			}
		}

		int number = quest.getIntOr("number", 0);
		boolean over = quest.getStringOr("stage", "").equals(VoyageProgress.DONE);
		boolean tracked = this.host.state().getStringOr("tracked", "").equals(id);
		int tone = over ? GOOD : number > 0 ? LAMP : TEAL;
		float bottom = y1;

		if (!over) {
			bottom -= 21.0F;
			float w = Math.min(130.0F, (x1 - x0) / 2.0F - 3.0F);
			this.button("track", Words.of(tracked ? "ui.tracked" : "ui.track"), x0, y1 - 17.0F, x0 + w, y1, true, tracked ? null : () -> {
				this.click();
				this.host.send("track", id, new CompoundTag());
			});
			this.button("show", Words.of("ui.show"), x0 + w + 6.0F, y1 - 17.0F, x0 + w * 2.0F + 6.0F, y1, false, () -> this.turn("chart"));
		}

		float off = this.area("text", x0, y0, x1, bottom);
		float y = y0 - off + 2.0F;
		String over0 = over ? Words.of("ui.journal.over") : number > 0 ? Words.of("ui.mission", number) : Words.of("ui.journal.side");
		ink.engraved(over0, x0, y, Ink.tone(tone, 0.95F), SMALL, 1.0F);
		y += ink.row(SMALL) + 3.0F;
		float big = this.tight() ? 1.0F : 2.0F;

		for (String row : ink.split(Words.of("quest." + id), x1 - x0 - 8.0F, big)) {
			ink.text(row, x0, y, Ink.tone(0xFFF0D6, 1.0F), big);
			y += ink.row(big);
		}

		y += 2.0F;

		if (Words.has("quest." + id + ".about")) {
			y = ink.block(Words.of("quest." + id + ".about"), x0, y, x1 - x0 - 8.0F, Ink.tone(DIM, 1.0F), BODY) + 6.0F;
		}

		if (quest.contains("goal")) {
			ink.thread(x0, x1 - 6.0F, y, Ink.tone(tone, 0.4F));
			y = ink.block(Words.of(quest.getStringOr("goal", "")), x0, y + 6.0F, x1 - x0 - 8.0F, Ink.tone(WORDS, 1.0F), BODY) + 3.0F;
			ListTag parts = quest.getListOrEmpty("parts");

			for (int i = 0; i < parts.size(); i++) {
				CompoundTag part = parts.getCompoundOrEmpty(i);
				boolean done = part.getBooleanOr("done", false);
				ink.edge(x0 + 1.0F, y, x0 + 8.0F, y + 7.0F, 1.5F, Ink.tone(done ? GOOD : SALT, 0.7F));

				if (done) {
					Icons.draw(ink, "done", x0 + 1.0F, y - 0.5F, 8.0F, Ink.tone(GOOD, 1.0F), this.time);
				}

				y = ink.block(Words.of(part.getStringOr("key", "")), x0 + 13.0F, y, x1 - x0 - 20.0F, Ink.tone(done ? DIM : WORDS, 1.0F), BODY) + 2.0F;
			}
		}

		// What has happened on it.
		List<String> recap = strings(quest.getListOrEmpty("recap"));

		if (!recap.isEmpty()) {
			y = this.heading(Words.of("ui.story.recap"), x0, x1 - 8.0F, y + 7.0F) + 1.0F;
			y = this.told(recap, x0, x1, y, tone, WORDS);
		}

		// What was learnt on it.
		List<String> learnt = strings(this.host.state().getListOrEmpty("journal")).stream().filter(note -> note.startsWith(id + ".")).toList();

		if (!learnt.isEmpty()) {
			y = this.heading(Words.of("ui.journal.learnt"), x0, x1 - 8.0F, y + 7.0F) + 1.0F;

			for (String note : learnt) {
				ink.diamond(x0 + 2.5F, y + 3.5F, 1.4F, Ink.tone(tone, 0.8F));
				y = ink.block(Words.or("note." + note + ".title", note), x0 + 9.0F, y, x1 - x0 - 17.0F, Ink.tone(0xFFE7BF, 0.95F), BODY);

				if (Words.has("note." + note)) {
					y = ink.block(Words.of("note." + note), x0 + 9.0F, y, x1 - x0 - 17.0F, Ink.tone(DIM, 1.0F), SMALL);
				}

				y += 4.0F;
			}
		}

		this.endArea("text", y);
	}

	/** Short paragraphs under each other, each with its mark. */
	private float told(List<String> lines, float x0, float x1, float y, int tone, int words) {
		for (String line : lines) {
			this.ink.diamond(x0 + 2.5F, y + 3.5F, 1.4F, Ink.tone(tone, 0.8F));
			y = this.ink.block(Words.of(line), x0 + 9.0F, y, x1 - x0 - 17.0F, Ink.tone(words, 1.0F), BODY) + 4.0F;
		}

		return y;
	}

	/** Everything one has to know, a paragraph for each mission, then where one is and what is still unknown. */
	private void story(float x0) {
		Ink ink = this.ink;
		CompoundTag state = this.host.state();
		float off = this.area("text", x0, this.by0, this.bx1, this.by1);
		float y = this.by0 - off + 2.0F;
		ink.engraved(Words.of("ui.story.kind"), x0, y, Ink.tone(LAMP, 0.95F), SMALL, 1.0F);
		y += ink.row(SMALL) + 3.0F;
		y = ink.block(Words.of("ui.story"), x0, y, this.bx1 - x0 - 8.0F, Ink.tone(0xFFF0D6, 1.0F), this.tight() ? 1.0F : 2.0F) + 5.0F;
		y = this.told(strings(state.getListOrEmpty("story")), x0, this.bx1, y, LAMP, WORDS);
		String tracked = state.getStringOr("tracked", "");
		ListTag quests = state.getListOrEmpty("quests");

		for (int i = 0; i < quests.size(); i++) {
			CompoundTag quest = quests.getCompoundOrEmpty(i);

			if (quest.getStringOr("id", "").equals(tracked) && quest.contains("goal")) {
				y = this.heading(Words.of("ui.story.now"), x0, this.bx1 - 8.0F, y + 5.0F) + 1.0F;
				y = this.told(List.of(quest.getStringOr("goal", "")), x0, this.bx1, y, LAMP, 0xFFE7BF);
			}
		}

		List<String> open = strings(state.getListOrEmpty("open"));

		if (!open.isEmpty()) {
			y = this.heading(Words.of("ui.story.open"), x0, this.bx1 - 8.0F, y + 5.0F) + 1.0F;
			y = this.told(open, x0, this.bx1, y, TEAL, WORDS);
		}

		this.endArea("text", y);
	}

	private void leaf(String key, float x0) {
		Ink ink = this.ink;
		float off = this.area("text", x0, this.by0, this.bx1, this.by1);
		float y = this.by0 - off + 2.0F;
		ink.engraved(Words.of("ui.journal.note"), x0, y, Ink.tone(LAMP, 0.95F), SMALL, 1.0F);
		y += ink.row(SMALL) + 3.0F;
		y = ink.block(Words.or(key + ".title", ""), x0, y, this.bx1 - x0 - 8.0F, Ink.tone(0xFFF0D6, 1.0F), this.tight() ? 1.0F : 2.0F) + 5.0F;
		y = ink.block(Words.or(key, ""), x0, y, this.bx1 - x0 - 8.0F, Ink.tone(WORDS, 1.0F), BODY);
		this.endArea("text", y);
	}

	private void person(String id, float x0) {
		Ink ink = this.ink;
		float off = this.area("text", x0, this.by0, this.bx1, this.by1);
		float y = this.by0 - off + 2.0F;
		float r = this.tight() ? 13.0F : 20.0F;
		// A small cut-out of them, no more than a shape and a letter.
		ink.disc(x0 + r, y + r, r, Ink.tone(0x2D6A68, 0.55F), Ink.tone(0x0B2A2E, 0.55F));
		ink.ring(x0 + r, y + r, r, 0.9F, Ink.tone(SALT, 0.6F));
		String name = Words.of("who." + id);
		float letter = this.tight() ? 1.0F : 2.0F;
		ink.middle(name.substring(0, 1), x0 + r + 0.5F, y + r - 4.0F * ink.size(letter), Ink.tone(0xBFE9DF, 1.0F), letter);
		float tx = x0 + r * 2.0F + 10.0F;
		ink.text(name, tx, y + r - 8.0F, Ink.tone(0xFFF0D6, 1.0F), this.tight() ? 1.0F : 2.0F);
		String where = this.where(id);
		ink.text(where, tx, y + r + (this.tight() ? 3.0F : 11.0F), Ink.tone(DIM, 1.0F), SMALL);
		y += r * 2.0F + 9.0F;
		y = ink.block(Words.or("about." + id, Words.of("ui.about.none")), x0, y, this.bx1 - x0 - 8.0F, Ink.tone(WORDS, 1.0F), BODY);
		this.endArea("text", y);
	}

	/** Where they are now, if one can know. */
	private String where(String id) {
		ListTag marks = chart.getListOrEmpty("marks");

		for (int i = 0; i < marks.size(); i++) {
			CompoundTag mark = marks.getCompoundOrEmpty(i);

			if (mark.getStringOr("kind", "").equals("person") && mark.getStringOr("id", "").equals(id)) {
				String near = ChartSheet.nearest((float) mark.getDoubleOr("x", 0.0), (float) mark.getDoubleOr("z", 0.0));
				return Words.of("ui.where", Words.of("place." + near));
			}
		}

		return Words.of("ui.where.unknown");
	}
}
