package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

/**
 * Phase 34: the choice of the chapter: both side by side with a picture, how far one is, go on, start
 * anew (asked first), missions once more, the difficulty. Whoever has not finished the first one is
 * asked three questions about it before the second. Within the second chapter the same screen is its
 * menu. Where it gets its answers from and what it sets going is the {@link Link}'s business: the
 * world one is in, or on the title screen the world played last.
 */
public final class ChaptersSheet extends Glass {
	private static final List<String> LEVELS = List.of("easy", "normal", "hard");
	private static final String[][] BEFORE = {{"ch1.trust.hale", "ch1.choice.refuse_hale"}, {"ch1.opt.prisoner", ""}, {"ch1.opt.eavesdrop", "ch1.opt.armour2", "ch1.opt.coolant"}};

	/** What the screen shows and does. */
	public interface Link {
		/** The first chapter: known, saved, active, mission (from 0), missions, completed (numbers), finished, difficulty (easy, normal, hard). */
		CompoundTag first();

		/** The second one, as its state says: started, finished, difficulty, day, main, replay, in; empty: not known (yet). */
		CompoundTag second();

		/** Something is done with a chapter: go, anew, mission, leave, difficulty (its name in {@code text}). */
		void act(int chapter, String what, String text, List<String> before);

		/** The name of a mission of the first chapter (from 0). */
		String mission(int number);

		/** Pages that are not this screen's: {@code journal} of the first chapter, {@code settings}, {@code book}, {@code worlds}. */
		void page(String which);

		/** The world this is about where one is not in it (title screen); null: the one one is in. */
		default @Nullable String world() {
			return null;
		}

		/** Whether there is a story to be asked for at all. */
		default boolean known() {
			return true;
		}

		/** Asks once more how far one is (nothing has come yet). */
		default void ask() {
		}
	}

	private record Mission(String id, int number, String name, String about, boolean open, boolean done, boolean now) {
	}

	private final Link link;
	/** choose, inside, missions, before, level. */
	private String page;
	private int chapter;
	/** What the questions and the difficulty lead to: go or anew. */
	private String then = "go";
	private int question;
	private final List<String> told = new ArrayList<>();
	private String chosen = "";
	/** What is asked before it is done. */
	private String asks = "";
	private float since;

	public ChaptersSheet(Link link, String page) {
		this.link = link;
		this.page = page;
		this.chapter = page.equals("inside") ? 2 : 1;
	}

	@Override
	public boolean careful() {
		return false;
	}

	@Override
	public String name() {
		return Words.of("chap.title");
	}

	// --- What is known ---------------------------------------------------------------------------------------------------

	private boolean known(int chapter) {
		return chapter == 1 ? this.link.first().getBooleanOr("known", false) : this.link.second().contains("main");
	}

	private boolean started(int chapter) {
		return chapter == 1 ? this.link.first().getBooleanOr("saved", false) || this.active(1) : this.link.second().getBooleanOr("started", false);
	}

	private boolean active(int chapter) {
		return chapter == 1 ? this.link.first().getBooleanOr("active", false) : this.link.second().getBooleanOr("in", false);
	}

	private boolean finished(int chapter) {
		return (chapter == 1 ? this.link.first() : this.link.second()).getBooleanOr("finished", false);
	}

	private String level(int chapter) {
		return (chapter == 1 ? this.link.first() : this.link.second()).getStringOr("difficulty", "normal");
	}

	private String again() {
		return this.link.second().getStringOr("replay", "");
	}

	private List<Mission> missions(int chapter) {
		List<Mission> list = new ArrayList<>();

		if (chapter == 1) {
			CompoundTag first = this.link.first();
			int now = first.getIntOr("mission", 0);
			int[] done = first.getIntArray("completed").orElse(new int[0]);
			int next = 0;

			while (contains(done, next)) {
				next++;
			}

			int open = Math.min(first.getIntOr("missions", 6) - 1, Math.max(next, now));

			for (int i = 0; i < first.getIntOr("missions", 6); i++) {
				list.add(new Mission(String.valueOf(i), i + 1, this.link.mission(i), "", i <= open && this.started(1), contains(done, i), i == now && this.started(1) && !first.getBooleanOr("finished", false)));
			}

			return list;
		}

		ListTag main = this.link.second().getListOrEmpty("main");
		boolean before = true;

		for (int i = 0; i < main.size(); i++) {
			CompoundTag one = main.getCompoundOrEmpty(i);
			String id = one.getStringOr("id", "");
			boolean done = one.getBooleanOr("done", false);
			list.add(new Mission(id, one.getIntOr("number", i + 1), Words.or("quest." + id, id), Words.or("quest." + id + ".about", ""), one.getBooleanOr("open", false) || done, done, before && !done && this.started(2)));
			before &= done;
		}

		return list;
	}

	private static boolean contains(int[] numbers, int number) {
		for (int one : numbers) {
			if (one == number) {
				return true;
			}
		}

		return false;
	}

	/** How long nothing is known yet (ticks): it is asked for again now and then. */
	private int unknown;

	@Override
	protected void tick() {
		this.unknown = this.known(1) && this.known(2) ? 0 : this.unknown + 1;

		if (this.unknown > 0 && this.unknown % 60 == 0) {
			this.link.ask();
		}
	}

	// --- What is done ---------------------------------------------------------------------------------------------------

	private void to(String page) {
		this.page = page;
		this.since = 0.0F;
		this.top("");
		this.glideFrom("page", 0.0F);
	}

	/** Go on, or begin: with questions first where they are needed. */
	private void go(int chapter, String then) {
		this.chapter = chapter;
		this.then = then;
		boolean fresh = then.equals("anew") || !this.started(chapter);
		this.told.clear();

		if (fresh && chapter == 2 && !this.finished(1)) {
			this.asks = "before";
			return;
		}

		if (fresh) {
			this.to("level");
			return;
		}

		this.link.act(chapter, "go", "", List.of());
	}

	private void level(String level) {
		this.link.act(this.chapter, "difficulty", level, List.of());
		this.link.act(this.chapter, this.then, "", List.copyOf(this.told));
	}

	private void turnLevel(int chapter) {
		String next = LEVELS.get((LEVELS.indexOf(this.level(chapter)) + 1) % LEVELS.size());
		this.click();
		this.link.act(chapter, "difficulty", next, List.of());
	}

	@Override
	protected void back() {
		if (!this.asks.isEmpty()) {
			this.asks = "";
			this.tock();
			return;
		}

		switch (this.page) {
			case "choose" -> {
				if (this.active(2)) {
					this.to("inside");
				} else {
					this.close();
				}
			}
			case "inside" -> this.close();
			case "before" -> {
				if (this.question > 0) {
					this.question--;
					this.told.remove(this.told.size() - 1);
					this.to("before");
				} else {
					this.to("choose");
				}
			}
			default -> this.to("choose");
		}

		this.tock();
	}

	@Override
	protected String first() {
		return switch (this.page) {
			case "choose" -> this.started(2) ? "go.2" : "go.1";
			case "inside" -> "on";
			case "missions" -> "mission." + this.chosen;
			case "level" -> "level.normal";
			default -> "";
		};
	}

	// --- How it looks ---------------------------------------------------------------------------------------------------

	@Override
	protected void draw() {
		Ink ink = this.ink;
		this.since += this.passed;
		this.dim(1.0F);
		boolean tight = this.tight();
		this.panel(660.0F, 372.0F);
		float in = tight ? 9.0F : 16.0F;
		float x0 = this.px0 + in;
		float x1 = this.px1 - in;
		float y = this.py0 + (tight ? 11.0F : 15.0F);
		String title = switch (this.page) {
			case "missions" -> Words.of("chap.number", this.chapter) + "  ·  " + Words.of("chap.missions");
			case "level" -> Words.of("chap.level");
			case "before" -> Words.of("chap.before.of", this.question + 1);
			case "inside" -> Words.of("chap.number", 2) + "  ·  " + Words.of("chap.2");
			default -> Words.of("chap.title");
		};
		ink.engraved(title, x0 + 1.0F, y, Ink.tone(LAMP, 0.95F), SMALL, 1.0F);
		String world = this.link.world();

		if (world != null && !world.isEmpty()) {
			ink.right(ink.fit(Words.of("chap.world", world), (x1 - x0) * 0.55F, SMALL), x1 - 1.0F, y, Ink.tone(DIM, 1.0F), SMALL);
		}

		y += tight ? 9.0F : 12.0F;
		ink.thread(x0, x1, y, Ink.tone(SALT, 0.3F));
		y += tight ? 5.0F : 9.0F;
		float foot = this.py1 - (tight ? 20.0F : 26.0F);
		float show = this.glide("page", 1.0F, 0.22F);
		ink.push().pale(show).move(0.0F, (1.0F - show) * 6.0F);

		if (!this.link.known()) {
			this.nothing(x0, y, x1, foot);
		} else {
			switch (this.page) {
				case "missions" -> this.missions(x0, y, x1, foot);
				case "level" -> this.levels(x0, y, x1, foot);
				case "before" -> this.question(x0, y, x1, foot);
				case "inside" -> this.inside(x0, y, x1, foot);
				default -> {
					float gap = tight ? 8.0F : 14.0F;
					float half = (x1 - x0 - gap) / 2.0F;
					this.card(1, x0, y, x0 + half, foot);
					this.card(2, x1 - half, y, x1, foot);
				}
			}
		}

		ink.pop();
		this.keys(x1, this.py1 - (tight ? 15.0F : 19.0F), "ESC", Words.of(this.page.equals("choose") && !this.active(2) || this.page.equals("inside") ? "ui.key.close" : "chap.back"));
		this.footer(x0, this.py1 - (tight ? 17.0F : 22.0F));

		if (!this.asks.isEmpty()) {
			this.asked();
		}
	}

	/** Small ways to other pages, at the lower left. */
	private void footer(float x0, float y) {
		if (!this.page.equals("choose") || !this.asks.isEmpty()) {
			return;
		}

		float x = x0;

		if (this.link.world() != null && this.link.known()) {
			this.link("worlds", Words.of("chap.world.other"), x, y);
			return;
		}

		x = this.link("journal", Words.of("chap.first.page"), x, y) + 12.0F;
		this.link("settings", Words.of("chap.settings"), x, y);
	}

	private float link(String page, String words, float x, float y) {
		float w = this.ink.width(words, SMALL);
		boolean at = this.box("page." + page, x - 2.0F, y - 2.0F, x + w + 2.0F, y + 10.0F, () -> this.link.page(page));
		float near = this.lit("page." + page, at);
		this.ink.text(words, x, y + 2.0F, Ink.mix(Ink.tone(DIM, 1.0F), Ink.tone(0xFFE7BF, 1.0F), near), SMALL);
		this.ink.thread(x, x + w, y + 10.0F, Ink.tone(LAMP, 0.7F * near + 0.12F));
		return x + w;
	}

	private void nothing(float x0, float y0, float x1, float y1) {
		float cy = (y0 + y1) / 2.0F - 24.0F;
		Icons.draw(this.ink, "lighthouse", (x0 + x1) / 2.0F - 14.0F, cy - 34.0F, 28.0F, Ink.tone(LAMP, 0.9F), this.time);

		for (String row : this.ink.split(Words.of("chap.world.none"), Math.min(320.0F, x1 - x0 - 20.0F), BODY)) {
			this.ink.middle(row, (x0 + x1) / 2.0F, cy + 6.0F, Ink.tone(WORDS, 1.0F), BODY);
			cy += 10.0F;
		}

		this.button("page.worlds", Words.of("chap.world.pick"), (x0 + x1) / 2.0F - 70.0F, cy + 16.0F, (x0 + x1) / 2.0F + 70.0F, cy + 34.0F, true, () -> this.link.page("worlds"));
	}

	private void picture(int chapter, float x0, float y0, float x1, float y1, float near) {
		Ink ink = this.ink;
		ink.glow((x0 + x1) / 2.0F, y1, (x1 - x0) * 0.55F, Ink.tone(chapter == 1 ? 0x3F7FB8 : LAMP, 0.10F + 0.08F * near));
		ChapterArt.draw(ink, chapter, x0, y0, x1, y1, this.time + chapter * 40.0F, near);
		ink.frame(x0, y0, x1, y1, Ink.mix(Ink.tone(SALT, 0.45F), Ink.tone(LAMP, 0.95F), near));
		// Corners, as on an old print.
		for (int i = 0; i < 4; i++) {
			float cx = i % 2 == 0 ? x0 : x1;
			float cy = i < 2 ? y0 : y1;
			float sx = i % 2 == 0 ? 1.0F : -1.0F;
			float sy = i < 2 ? 1.0F : -1.0F;
			ink.line(cx + sx * 3.0F, cy + sy * 3.0F, cx + sx * 9.0F, cy + sy * 3.0F, 0.7F, Ink.tone(SALT, 0.7F));
			ink.line(cx + sx * 3.0F, cy + sy * 3.0F, cx + sx * 3.0F, cy + sy * 9.0F, 0.7F, Ink.tone(SALT, 0.7F));
		}
	}

	private String status(int chapter) {
		if (!this.known(chapter)) {
			return Words.of("chap.state.unknown");
		}

		if (!this.started(chapter)) {
			return Words.of("chap.state.new");
		}

		if (this.finished(chapter)) {
			return Words.of("chap.state.done");
		}

		List<Mission> missions = this.missions(chapter);
		Mission now = missions.stream().filter(Mission::now).findFirst().orElse(null);
		return now == null ? Words.of("chap.state.done") : Words.of("chap.state.at", now.number, missions.size(), now.name);
	}

	/** One chapter. */
	private void card(int chapter, float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		boolean tight = this.tight();
		boolean at = this.at.endsWith("." + chapter) || this.mx > x0 && this.mx < x1 && this.my > y0 && this.my < y1;
		float near = this.lit("card." + chapter, at && this.asks.isEmpty());
		boolean known = this.known(chapter);
		boolean started = this.started(chapter);
		float button = tight ? 17.0F : 20.0F;
		float row = tight ? 15.0F : 17.0F;
		float lower = button + row + (tight ? 4.0F : 6.0F);
		float small = ink.row(SMALL);
		float body = ink.row(BODY);
		float words = (tight ? 5.0F : 9.0F) + small + 1.0F + body + 2.0F + (tight ? small : small * 2.0F + 3.0F + body) + (tight ? 4.0F : 7.0F);
		float py = y1 - lower - words;
		this.picture(chapter, x0, y0, x1, py, near);
		float y = py + (tight ? 5.0F : 9.0F);
		ink.engraved(Words.of("chap.number", chapter), x0 + 1.0F, y, Ink.tone(DIM, 1.0F), SMALL, 0.8F);

		if (this.active(chapter)) {
			ink.right(Words.of("chap.mission.now"), x1 - 1.0F, y, Ink.tone(LAMP, 1.0F), SMALL);
		}

		y += small + 1.0F;
		float lamps = y + 3.5F;
		ink.text(Words.of("chap." + chapter), x0, y, Ink.tone(0xFFF0D6, 1.0F), BODY);
		y += body + 2.0F;

		if (!tight) {
			String about = Words.of("chap." + chapter + ".about");
			List<String> rows = ink.split(about, x1 - x0, SMALL);

			for (int i = 0; i < Math.min(2, rows.size()); i++) {
				ink.text(rows.get(i), x0, y, Ink.tone(DIM, 1.0F), SMALL);
				y += small;
			}

			y = y1 - lower - 7.0F - body;
		}

		// How far one is: a lamp for each mission.
		List<Mission> missions = this.missions(chapter);

		if (known && started && !missions.isEmpty()) {
			for (int i = 0; i < missions.size(); i++) {
				Mission one = missions.get(i);
				float beat = one.now ? 0.5F + 0.4F * (float) Math.sin(this.time * 3.0F) : 0.0F;
				this.lamp(x1 - 5.0F - (missions.size() - 1 - i) * 8.0F, lamps, 2.0F, one.done ? 1.0F : beat);
			}
		}

		ink.text(ink.fit(this.status(chapter), x1 - x0, tight ? SMALL : BODY), x0, y, Ink.tone(started ? 0xFFE7BF : DIM, 1.0F), tight ? SMALL : BODY);

		if (!known) {
			// (It is being looked up: a light runs along behind the words.)
			float from = x0 + ink.width(this.status(chapter), tight ? SMALL : BODY) + 9.0F;

			for (int i = 0; i < 3; i++) {
				this.lamp(from + i * 8.0F, y + 3.5F, 2.0F, Math.max(0.0F, (float) Math.sin(this.time * 6.0F - i * 1.1F)));
			}
		}

		y = y1 - lower;
		boolean in = this.active(chapter);
		String main = !known ? Words.of("chap.wait") : in ? Words.of("chap.on") : started ? Words.of(this.finished(chapter) && chapter == 2 ? "chap.walk" : "chap.go") : Words.of("chap.begin");
		this.button("go." + chapter, main, x0, y, x1, y + button, true, !known ? null : in ? this::close : () -> this.go(chapter, "go"));
		y = y1 - row;
		float third = (x1 - x0 - 8.0F) / 3.0F;
		this.small("missions." + chapter, Words.of("chap.missions"), x0, y, x0 + third, y1, !known || !started ? null : () -> {
			this.click();
			this.chapter = chapter;
			this.chosen = missions.stream().filter(Mission::now).map(Mission::id).findFirst().orElse(missions.isEmpty() ? "" : missions.getFirst().id);
			this.to("missions");
		});
		this.small("anew." + chapter, Words.of("chap.anew"), x0 + third + 4.0F, y, x0 + third * 2.0F + 4.0F, y1, !known || !started ? null : () -> {
			this.click();
			this.chapter = chapter;
			this.asks = "anew";
		});
		this.small("turn." + chapter, Words.of("chap.level." + this.level(chapter)), x1 - third, y, x1, y1, !known || !started ? null : () -> this.turnLevel(chapter));
	}

	/** A small button with small words. */
	private void small(String id, String words, float x0, float y0, float x1, float y1, @Nullable Runnable then) {
		boolean at = then != null && this.box(id, x0, y0, x1, y1, then);
		this.slip(id, x0, y0, x1, y1, false, then != null, at, 0.0F);
		this.ink.middle(this.ink.fit(words, x1 - x0 - 4.0F, SMALL), (x0 + x1) / 2.0F, (y0 + y1) / 2.0F - 3.0F, Ink.tone(then == null ? DIM : at ? 0xFFF3DC : WORDS, then == null ? 0.5F : 1.0F), SMALL);
	}

	/** Within the second chapter: its menu. */
	private void inside(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		boolean tight = this.tight();
		float w = Math.min(190.0F, (x1 - x0) * 0.44F);
		float high = tight ? 18.0F : 22.0F;
		float gap = tight ? 4.0F : 6.0F;
		float y = y0;
		String again = this.again();
		this.button("on", Words.of("chap.on"), x0, y, x0 + w, y + high, true, this::close);
		y += high + gap;
		this.button("book", Words.of("chap.book"), x0, y, x0 + w, y + high, false, () -> this.link.page("book"));
		y += high + gap;

		if (again.isEmpty()) {
			this.button("chapters", Words.of("chap.title") + ", " + Words.of("chap.missions"), x0, y, x0 + w, y + high, false, () -> this.to("choose"));
		} else {
			this.button("story", Words.of("chap.back.story"), x0, y, x0 + w, y + high, false, () -> this.link.act(2, "go", "", List.of()));
		}

		y += high + gap;
		this.button("turn.2", Words.of("chap.level") + ": " + Words.of("chap.level." + this.level(2)), x0, y, x0 + w, y + high, false, () -> this.turnLevel(2));
		y += high + gap;
		this.button("page.settings", Words.of("chap.settings"), x0, y, x0 + w, y + high, false, () -> this.link.page("settings"));
		this.button("leave", Words.of("chap.leave"), x0, y1 - high, x0 + w, y1, false, () -> {
			this.click();
			this.asks = "leave";
		});

		float px = x0 + w + (tight ? 10.0F : 18.0F);
		float foot = y1 - (tight ? 48.0F : 64.0F);
		this.picture(2, px, y0, x1, foot, 0.4F);
		y = foot + (tight ? 6.0F : 9.0F);
		Mission now = this.missions(2).stream().filter(Mission::now).findFirst().orElse(null);
		String words = !again.isEmpty() ? Words.of("chap.state.again", Words.or("quest." + again, again)) : this.status(2);
		ink.text(ink.fit(words, x1 - px, BODY), px, y, Ink.tone(0xFFE7BF, 1.0F), BODY);
		y += 12.0F;

		if (again.isEmpty() && now != null) {
			for (String row : ink.split(now.about, x1 - px, SMALL)) {
				if (y + 7.0F < y1 - 8.0F) {
					ink.text(row, px, y, Ink.tone(DIM, 1.0F), SMALL);
					y += ink.row(SMALL);
				}
			}
		}

		CompoundTag state = this.link.second();
		long minutes = state.getLongOr("ticks", 0L) / 1200L;
		ink.text(Words.of("chap.state.day", state.getIntOr("day", 1)) + "  ·  " + (minutes >= 60 ? minutes / 60 + " h " : "") + minutes % 60 + " min", px, y1 - 7.0F, Ink.tone(DIM, 0.8F), SMALL);
	}

	/** The missions of a chapter, one to be looked at and played once more. */
	private void missions(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		boolean tight = this.tight();
		List<Mission> missions = this.missions(this.chapter);
		float mid = x0 + (x1 - x0) * 0.48F;
		float off = this.area("list", x0, y0, mid - 4.0F, y1);
		float y = y0 - off;
		float high = tight ? 18.0F : 21.0F;
		Mission shown = null;

		for (Mission one : missions) {
			boolean on = one.id.equals(this.chosen);
			shown = on ? one : shown;
			boolean at = this.box("mission." + one.id, x0, y, mid - 8.0F, y + high, () -> {
				if (!this.chosen.equals(one.id)) {
					this.click();
					this.chosen = one.id;
					this.glideFrom("one", 0.0F);
				}
			});
			float lit = this.lit("on." + one.id, on);
			float near = this.lit("near." + one.id, at);
			ink.sweep(x0, y, mid - 8.0F, y + high - 1.0F, Ink.tone(LAMP, 0.17F * lit + 0.08F * near), Ink.tone(LAMP, 0.02F * lit));
			ink.fill(x0, y, x0 + 1.2F, y + high - 1.0F, Ink.tone(LAMP, lit));
			ink.right(String.valueOf(one.number), x0 + 15.0F, y + high / 2.0F - 4.0F, Ink.tone(one.open ? LAMP : DIM, one.open ? 1.0F : 0.6F), BODY);
			ink.text(ink.fit(one.open ? one.name : Words.of("chap.mission.hidden"), mid - x0 - 44.0F, BODY), x0 + 21.0F, y + high / 2.0F - 4.0F, Ink.tone(one.open ? WORDS : DIM, one.open ? 1.0F : 0.6F), BODY);
			float beat = one.now ? 0.5F + 0.4F * (float) Math.sin(this.time * 3.0F) : 0.0F;
			this.lamp(mid - 15.0F, y + high / 2.0F, 2.2F, one.done ? 1.0F : beat);
			y += high;
		}

		this.endArea("list", y);
		ink.down(mid, y0 + 1.0F, y1, Ink.tone(SALT, 0.16F));

		if (shown == null) {
			return;
		}

		Mission one = shown;
		float px = mid + (tight ? 9.0F : 14.0F);
		float show = this.glide("one", 1.0F, 0.18F);
		String again = this.chapter == 2 ? this.again() : "";
		String button = this.chapter == 2 && again.equals(one.id) && !this.active(2) ? "chap.mission.on" : one.done || this.chapter == 1 ? "chap.mission.play" : "chap.mission.back";
		String note = this.chapter == 1 ? "chap.mission.first" : one.done ? "chap.mission.kept" : "chap.mission.rewind";
		ink.push().pale(show).move((1.0F - show) * 5.0F, 0.0F);
		float foot = y1 - (one.open ? 20.0F : 0.0F);
		List<String> rows = one.open ? ink.split(Words.of(note), x1 - px, SMALL) : List.of();
		foot -= rows.size() * ink.row(SMALL) + 4.0F;
		float art = Math.min((x1 - px) * 0.5F, foot - y0 - (tight ? 34.0F : 52.0F));

		if (art > 34.0F) {
			this.picture(this.chapter, px, y0, x1, y0 + art, 0.0F);
		} else {
			art = -4.0F;
		}

		y = y0 + art + 9.0F;
		ink.engraved(Words.of(one.now ? "chap.mission.now" : one.done ? "chap.mission.done" : "chap.mission.new"), px, y, Ink.tone(one.done ? GOOD : one.now ? LAMP : DIM, 1.0F), SMALL, 0.6F);
		y += ink.row(SMALL) + 3.0F;
		y = ink.block(one.open ? one.name : Words.of("chap.mission.hidden"), px, y, x1 - px, Ink.tone(0xFFF0D6, 1.0F), BODY) + 2.0F;

		if (one.open && !one.about.isEmpty()) {
			for (String row : ink.split(one.about, x1 - px, SMALL)) {
				if (y + 8.0F < foot) {
					ink.text(row, px, y, Ink.tone(DIM, 1.0F), SMALL);
					y += ink.row(SMALL);
				}
			}
		}

		y = foot;

		for (String row : rows) {
			ink.text(row, px, y, Ink.tone(DIM, 0.95F), SMALL);
			y += ink.row(SMALL);
		}

		ink.pop();

		if (one.open) {
			boolean goesOn = button.equals("chap.mission.on");
			this.holdButton("play", Words.of(button), px, y1 - 18.0F, x1, y1, 14, () -> this.link.act(this.chapter, goesOn ? "again" : "mission", one.id, List.of()));
		}
	}

	/** Before the first start: how hard it is to be. */
	private void levels(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		boolean tight = this.tight();
		float mid = x0 + (x1 - x0) * 0.40F;
		this.picture(this.chapter, x0, y0, mid, y1, 0.3F);
		float px = mid + (tight ? 9.0F : 16.0F);
		float high = (y1 - y0 - 14.0F) / 3.0F;

		for (int i = 0; i < 3; i++) {
			String level = LEVELS.get(i);
			float y = y0 + i * high;
			boolean at = this.box("level." + level, px, y, x1, y + high - 5.0F, () -> this.level(level));
			this.slip("level." + level, px, y, x1, y + high - 5.0F, i == 1, true, at, 0.0F);
			ink.text(Words.of("chap.level." + level), px + 9.0F, y + (tight ? 6.0F : 10.0F), Ink.tone(at ? 0xFFF3DC : 0xFFE7BF, 1.0F), BODY);
			float ty = y + (tight ? 18.0F : 24.0F);

			for (String row : ink.split(Words.of("chap.level." + level + ".about"), x1 - px - 18.0F, SMALL)) {
				ink.text(row, px + 9.0F, ty, Ink.tone(DIM, 1.0F), SMALL);
				ty += ink.row(SMALL);
			}

			for (int k = 0; k <= i; k++) {
				ink.diamond(x1 - 10.0F - k * 8.0F, y + (tight ? 10.0F : 14.0F), 2.6F, Ink.tone(LAMP, 0.9F));
			}
		}

		ink.text(Words.of("chap.level.later"), px, y1 - 8.0F, Ink.tone(DIM, 0.9F), SMALL);
	}

	/** What has been in the first chapter, for those who have not finished it. */
	private void question(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		boolean tight = this.tight();
		float mid = x0 + (x1 - x0) * 0.40F;
		this.picture(1, x0, y0, mid, y1, 0.3F);
		float px = mid + (tight ? 9.0F : 16.0F);
		int q = this.question + 1;
		float y = y0 + (tight ? 4.0F : 14.0F);

		for (String row : ink.split(Words.of("chap.before." + q), x1 - px, BODY)) {
			ink.text(row, px, y, Ink.tone(WORDS, 1.0F), BODY);
			y += 10.0F;
		}

		String[] flags = BEFORE[this.question];
		float high = tight ? 24.0F : 30.0F;
		y = Math.max(y + 10.0F, y1 - flags.length * (high + 5.0F));

		for (int i = 0; i < flags.length; i++) {
			String flag = flags[i];
			String id = "say." + (char) ('a' + i);
			boolean at = this.box(id, px, y, x1, y + high, () -> {
				this.click();
				this.told.add(flag);

				if (++this.question >= BEFORE.length) {
					this.question = BEFORE.length - 1;
					this.to("level");
				} else {
					this.to("before");
				}
			});
			this.slip(id, px, y, x1, y + high, false, true, at, 0.0F);
			List<String> rows = ink.split(Words.of("chap.before." + q + "." + (char) ('a' + i)), x1 - px - 18.0F, BODY);
			float ty = y + high / 2.0F - rows.size() * 5.0F + 1.0F;

			for (String row : rows) {
				ink.text(row, px + 9.0F, ty, Ink.tone(at ? 0xFFF3DC : WORDS, 1.0F), BODY);
				ty += 10.0F;
			}

			y += high + 5.0F;
		}
	}

	private void asked() {
		switch (this.asks) {
			case "anew" -> this.ask(Words.of("chap.anew.sure." + this.chapter), Words.of("chap.anew.yes"), Words.of("chap.anew.no"), () -> {
				this.asks = "";
				this.go(this.chapter, "anew");
			}, this::back);
			case "leave" -> this.ask(Words.of("chap.leave.sure"), Words.of("chap.leave"), Words.of("chap.leave.no"), () -> {
				this.asks = "";
				this.link.act(2, "leave", "", List.of());
			}, this::back);
			case "before" -> this.ask(Words.of("chap.before.ask"), Words.of("chap.before.go"), Words.of("chap.before.first"), () -> {
				this.asks = "";
				this.question = 0;
				this.to("before");
			}, () -> {
				this.asks = "";
				this.go(1, "go");
			});
			default -> this.asks = "";
		}
	}
}
