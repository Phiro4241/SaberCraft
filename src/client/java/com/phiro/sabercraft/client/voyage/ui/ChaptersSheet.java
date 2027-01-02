package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

/**
 * Phase 34: the choice of the chapter: both side by side with a picture, how far one is, go on, start
 * anew (asked first), missions once more, the difficulty. Whoever has not finished the first one is
 * asked three questions about it before the second. Within a chapter the same screen is its menu.
 * In a world it is the first page of SaberCraft's menu, with all its other areas at the left
 * ({@link Rail}). Nothing here changes any progress before it was said what happens. Where it gets its answers from and what it sets going is the {@link Link}'s business: the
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

		/** The name of the key that opens the menu in a world. */
		default String key() {
			return "I";
		}

		/** What has happened in the first chapter so far, the newest first. */
		default List<String> journal() {
			return List.of();
		}

		/** Pages that are not this screen's: {@code book}, {@code worlds}. */
		void page(String which);

		/** The world this is about where one is not in it (title screen); null: the one one is in. */
		default @Nullable String world() {
			return null;
		}

		/** Whether the chapter one is in has just come to its end: nothing in it is left to be paused. */
		default boolean over() {
			return false;
		}

		/** Whether there is a story to be asked for at all. */
		default boolean known() {
			return true;
		}

		/** The other areas of the menu this screen belongs to; empty: it stands alone (title screen). */
		default List<Rail.Entry> rail() {
			return List.of();
		}

		/** One of those is wanted. */
		default void area(String id) {
		}

		/** Whether the words are German now. */
		default boolean german() {
			return true;
		}

		/** The other language from now on. */
		default void speak(boolean german) {
		}

		/** Asks once more how far one is (nothing has come yet). */
		default void ask() {
		}
	}

	private record Mission(String id, int number, String name, String about, boolean open, boolean done, boolean now) {
	}

	private final Link link;
	/** choose, inside, missions, before, level, journal. */
	private String page;
	/** Where missions and the difficulty were opened from. */
	private String from = "choose";
	private int chapter;
	/** What the questions and the difficulty lead to: go, anew, or only set (the difficulty changes, nothing begins). */
	private String then = "go";
	private int question;
	/** What was answered, question by question. */
	private final List<List<String>> told = new ArrayList<>();
	/** The difficulty that waits for a yes. */
	private String wanted = "";
	private String chosen = "";
	/** What is asked before it is done. */
	private String asks = "";
	private float since;

	public ChaptersSheet(Link link, String page) {
		this.link = link;
		this.page = page;
		this.chapter = this.in() == 0 ? 1 : this.in();
	}

	/** The first chapter has just ended: the second one is what is chosen. */
	public ChaptersSheet onward() {
		this.chapter = 2;
		this.onward = true;
		return this;
	}

	private boolean onward;

	/** It was here a moment ago (as another page of the menu): it does not open anew. */
	public ChaptersSheet stays() {
		this.time = 1.0F;
		return this;
	}

	@Override
	public float least() {
		return this.link.rail().isEmpty() ? 0.0F : 418.0F;
	}

	/** The chapter one is in; 0: none. */
	private int in() {
		return this.active(2) ? 2 : this.active(1) ? 1 : 0;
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
		if ((page.equals("missions") || page.equals("level")) && (this.page.equals("choose") || this.page.equals("inside"))) {
			this.from = this.page;
		}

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
		this.question = 0;

		if (this.in() != 0 && this.in() != chapter && !this.asks.equals("switch") && !this.link.over()) {
			this.asks = "switch";
			return;
		}

		this.asks = "";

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
		if (!this.then.equals("set")) {
			this.link.act(this.chapter, "difficulty", level, List.of());
			this.link.act(this.chapter, this.then, "", this.told.stream().flatMap(List::stream).toList());
			return;
		}

		this.click();

		if (!level.equals(this.level(this.chapter)) && this.chapter == 1 && this.active(1)) {
			// (A mission that runs goes on from its last checkpoint then: that is said first.)
			this.wanted = level;
			this.asks = "level";
			return;
		}

		this.set(level);
	}

	private void set(String level) {
		if (!level.equals(this.level(this.chapter))) {
			this.link.act(this.chapter, "difficulty", level, List.of());
		}

		this.to(this.from);
	}

	/** Looks at the difficulties, one of them can be chosen there. */
	private void lookAtLevels(int chapter) {
		this.click();
		this.chapter = chapter;
		this.then = "set";
		this.to("level");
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
				if (this.in() != 0) {
					this.to("inside");
				} else {
					this.close();
				}
			}
			case "inside" -> this.close();
			case "before" -> {
				if (this.question > 0) {
					this.question--;

					while (this.told.size() > this.question) {
						this.told.removeLast();
					}

					this.to("before");
				} else {
					this.to("choose");
				}
			}
			case "journal" -> this.to("inside");
			default -> this.to(this.from);
		}

		this.tock();
	}

	@Override
	protected String first() {
		return switch (this.page) {
			case "choose" -> this.onward ? "go.2" : this.in() != 0 ? "go." + this.in() : this.started(2) ? "go.2" : "go.1";
			case "inside" -> "on";
			case "missions" -> "mission." + this.chosen;
			case "level" -> "level." + (this.then.equals("set") ? this.level(this.chapter) : "normal");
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
		List<Rail.Entry> rail = this.link.rail();
		float in = tight ? 9.0F : 16.0F;
		float x0;

		if (rail.isEmpty()) {
			this.panel(660.0F, 372.0F);
			x0 = this.px0 + in;
		} else {
			x0 = this.rail(rail);
		}

		float x1 = this.px1 - in;
		float y = this.py0 + (tight ? rail.isEmpty() ? 11.0F : 8.0F : 15.0F);
		String title = switch (this.page) {
			case "missions" -> Words.of("chap.number", this.chapter) + "  ·  " + Words.of("chap.missions");
			case "level" -> Words.of("chap.number", this.chapter) + "  ·  " + Words.of("chap.level");
			case "before" -> Words.of("chap.before.of", this.question + 1);
			case "inside" -> Words.of("chap.number", this.in()) + "  ·  " + Words.of("chap." + Math.max(1, this.in()));
			case "journal" -> Words.of("chap.number", 1) + "  ·  " + Words.of("chap.journal");
			default -> Words.of("chap.title");
		};
		ink.engraved(title, x0 + 1.0F, y, Ink.tone(LAMP, 0.95F), SMALL, 1.0F);
		float right = x1 - 1.0F;

		if (rail.isEmpty()) {
			// (Where it stands alone, the languages stand at the top.)
			float w = tight ? 78.0F : 92.0F;
			this.tongues(new float[][] {{right - w, y - 3.5F, right - w / 2.0F - 1.5F, y + 9.0F - (tight ? 1.5F : 0.0F)}, {right - w / 2.0F + 1.5F, y - 3.5F, right, y + 9.0F - (tight ? 1.5F : 0.0F)}});
			right -= w + 8.0F;
		}

		String world = this.link.world();

		if (world != null && !world.isEmpty()) {
			ink.right(ink.fit(Words.of("chap.world", world), (x1 - x0) * 0.4F, SMALL), right, y, Ink.tone(DIM, 1.0F), SMALL);
		}

		y += tight ? 9.0F : 12.0F;
		ink.thread(x0, x1, y, Ink.tone(SALT, 0.3F));
		y += tight ? 5.0F : 9.0F;
		float foot = this.py1 - (tight ? 20.0F : 26.0F);
		float show = this.glide("page", 1.0F, 0.22F);
		ink.push().pale(show).move(0.0F, (1.0F - show) * 6.0F);

		// (The chapter has ended, or another began, while its menu was open.)
		if (this.page.equals("inside") && this.in() == 0) {
			this.page = "choose";
		}

		if (!this.link.known()) {
			this.nothing(x0, y, x1, foot);
		} else {
			switch (this.page) {
				case "missions" -> this.missions(x0, y, x1, foot);
				case "level" -> this.levels(x0, y, x1, foot);
				case "before" -> this.question(x0, y, x1, foot);
				case "inside" -> this.inside(this.in(), x0, y, x1, foot);
				case "journal" -> this.journal(x0, y, x1, foot);
				default -> {
					float gap = tight ? 8.0F : 14.0F;
					float half = (x1 - x0 - gap) / 2.0F;
					this.card(1, x0, y, x0 + half, foot);
					this.card(2, x1 - half, y, x1, foot);
				}
			}
		}

		ink.pop();
		this.keys(x1, this.py1 - (tight ? 15.0F : 19.0F), "ESC", Words.of(this.page.equals("choose") && this.in() == 0 || this.page.equals("inside") ? "ui.key.close" : "chap.back"));

		if (this.page.equals("choose") && this.asks.isEmpty() && this.link.world() != null && this.link.known()) {
			this.link("worlds", Words.of("chap.world.other"), x0, this.py1 - (tight ? 17.0F : 22.0F));
		}

		if (!this.asks.isEmpty()) {
			this.asked();
		}
	}

	/** The glass with all areas of the menu at its left. Returns where the page begins. */
	private float rail(List<Rail.Entry> entries) {
		Rail.Frame frame = Rail.Frame.of(this.ink.width, this.ink.height);
		this.panel(frame);
		List<Rail.Place> places = Rail.places(entries, frame);
		this.parted(places);

		for (Rail.Place place : places) {
			String id = place.entry().id();
			boolean on = id.equals(this.page.equals("journal") ? "journal" : "story");
			boolean at = this.box("area." + id, place.x0(), place.y0(), place.x1(), place.y1() - 1.0F, () -> this.area(id));
			this.area(place, on, at);
		}

		this.tongues(Rail.tongues(frame));
		return frame.rail() + (frame.tight() ? 5.0F : 9.0F);
	}

	private void tongues(float[][] places) {
		for (int i = 0; i < 2; i++) {
			boolean german = i == 0;
			float[] b = places[i];
			boolean at = this.box(german ? "tongue.de" : "tongue.en", b[0], b[1], b[2], b[3], () -> {
				this.click();
				this.link.speak(german);
			});
			this.tongue(german, b, this.link.german() == german, at);
		}
	}

	private void area(String id) {
		this.click();

		switch (id) {
			case "story" -> this.to(this.in() == 0 || this.page.equals("inside") ? "choose" : "inside");
			case "journal" -> {
				if (this.active(1)) {
					this.to("journal");
				} else {
					this.link.area(id);
				}
			}
			default -> this.link.area(id);
		}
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

		for (String row : this.ink.split(Words.of("chap.world.none", this.link.key()), Math.min(320.0F, x1 - x0 - 20.0F), BODY)) {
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

	/** The same in so much room: shorter words rather than a name that ends with dots. */
	private String status(int chapter, float wide) {
		String all = this.status(chapter);
		Mission now = this.known(chapter) && this.started(chapter) && !this.finished(chapter) ? this.missions(chapter).stream().filter(Mission::now).findFirst().orElse(null) : null;

		if (now == null || this.ink.width(all, SMALL) <= wide) {
			return all;
		}

		String less = Words.of("chap.state.less", now.number, now.name);
		return this.ink.width(less, SMALL) <= wide ? less : now.name;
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
		// (As many lines as the longer of the two needs, so that both pictures stay of one size.)
		int about = tight ? 0 : Math.clamp(Math.max(ink.split(Words.of("chap.1.about"), x1 - x0, SMALL).size(), ink.split(Words.of("chap.2.about"), x1 - x0, SMALL).size()), 2, 4);
		float lines = (tight ? 5.0F : 9.0F) + small + 1.0F + body + 2.0F + (tight ? small : small * about + 3.0F + body) + (tight ? 4.0F : 7.0F);
		float py = y1 - lower - lines;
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
			for (String line : ink.split(Words.of("chap." + chapter + ".about"), x1 - x0, SMALL, about)) {
				ink.text(line, x0, y, Ink.tone(DIM, 1.0F), SMALL);
				y += small;
			}

			y = y1 - lower - 7.0F - body;
		}

		// How far one is: a lamp for each mission.
		List<Mission> missions = this.missions(chapter);

		if (known && started && !missions.isEmpty()) {
			// (Closer together where the name leaves them little room.)
			float step = Math.min(8.0F, (x1 - 10.0F - x0 - ink.width(Words.of("chap." + chapter), BODY) - 2.0F) / Math.max(1, missions.size() - 1));

			for (int i = 0; i < missions.size(); i++) {
				Mission one = missions.get(i);
				float beat = one.now ? 0.5F + 0.4F * (float) Math.sin(this.time * 3.0F) : 0.0F;
				this.lamp(x1 - 5.0F - (missions.size() - 1 - i) * step, lamps, 2.0F, one.done ? 1.0F : beat);
			}
		}

		String status = this.status(chapter, x1 - x0);
		float size = tight || ink.width(status, BODY) > x1 - x0 ? SMALL : BODY;
		// (A long name may reach a little into the gap between the two.)
		ink.text(ink.fit(status, x1 - x0 + 5.0F, size), x0, size == SMALL && !tight ? y + 1.5F : y, Ink.tone(started ? 0xFFE7BF : DIM, 1.0F), size);

		if (!known) {
			// (It is being looked up: a light runs along behind the words.)
			float from = x0 + ink.width(status, size) + 9.0F;

			for (int i = 0; i < 3; i++) {
				this.lamp(from + i * 8.0F, y + 3.5F, 2.0F, Math.max(0.0F, (float) Math.sin(this.time * 6.0F - i * 1.1F)));
			}
		}

		y = y1 - lower;
		boolean in = this.active(chapter);
		boolean other = !in && this.in() != 0;
		String main = !known ? Words.of("chap.wait") : in ? Words.of("chap.on") : !started ? Words.of("chap.begin") : other ? Words.of("chap.switch", chapter)
				: this.finished(chapter) ? Words.of(chapter == 2 ? "chap.walk" : "chap.last") : Words.of("chap.go");
		this.button("go." + chapter, main, x0, y, x1, y + button, true, !known ? null : in ? this::close : () -> this.go(chapter, "go"));
		y = y1 - row;
		// (Each as wide as its words want it.)
		String[] words3 = {Words.of("chap.missions"), Words.of("chap.anew"), Words.of("chap.level." + this.level(chapter))};
		float all = 0.0F;

		for (String one : words3) {
			all += ink.width(one, SMALL);
		}

		// (What the last one is about is said where there is room for it.)
		String named = Words.of("chap.level") + ": " + words3[2];
		float more = ink.width(named, SMALL) - ink.width(words3[2], SMALL);

		if (x1 - x0 - 8.0F - all - more > 24.0F) {
			words3[2] = named;
			all += more;
		}

		if (x1 - x0 - 8.0F - all < 15.0F) {
			all -= ink.width(words3[1], SMALL);
			words3[1] = Words.of("chap.anew.short");
			all += ink.width(words3[1], SMALL);
		}

		float spare = (x1 - x0 - 8.0F - all) / 3.0F;
		float a = x0 + ink.width(words3[0], SMALL) + spare;
		float b = a + 4.0F + ink.width(words3[1], SMALL) + spare;
		this.small("missions." + chapter, words3[0], x0, y, a, y1, !known || !started ? null : () -> {
			this.click();
			this.chapter = chapter;
			this.chosen = missions.stream().filter(Mission::now).map(Mission::id).findFirst().orElse(missions.isEmpty() ? "" : missions.getFirst().id);
			this.to("missions");
		});
		this.small("anew." + chapter, words3[1], a + 4.0F, y, b, y1, !known || !started ? null : () -> {
			this.click();
			this.chapter = chapter;
			this.asks = "anew";
		});
		this.small("turn." + chapter, words3[2], b + 4.0F, y, x1, y1, !known || !started ? null : () -> this.lookAtLevels(chapter));
	}

	/** A small button with small words. */
	private void small(String id, String words, float x0, float y0, float x1, float y1, @Nullable Runnable then) {
		boolean at = then != null && this.box(id, x0, y0, x1, y1, then);
		this.slip(id, x0, y0, x1, y1, false, then != null, at, 0.0F);
		this.ink.middle(this.ink.fit(words, x1 - x0 - 4.0F, SMALL), (x0 + x1) / 2.0F, (y0 + y1) / 2.0F - 3.0F, Ink.tone(then == null ? DIM : at ? 0xFFF3DC : WORDS, then == null ? 0.5F : 1.0F), SMALL);
	}

	/** Within a chapter: its menu. */
	private void inside(int chapter, float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		boolean tight = this.tight();
		float w = Math.min(190.0F, (x1 - x0) * 0.46F);
		float high = tight ? 18.0F : 22.0F;
		float gap = tight ? 4.0F : 6.0F;
		float y = y0;
		String again = chapter == 2 ? this.again() : "";
		this.button("on", Words.of("chap.on"), x0, y, x0 + w, y + high, true, this::close);
		y += high + gap;

		if (chapter == 2) {
			this.button("book", Words.of("chap.book"), x0, y, x0 + w, y + high, false, () -> this.link.page("book"));
		} else {
			this.button("journal", Words.of("chap.journal"), x0, y, x0 + w, y + high, false, () -> this.area("journal"));
		}

		y += high + gap;
		this.button("turn." + chapter, Words.of("chap.level") + ": " + Words.of("chap.level." + this.level(chapter)), x0, y, x0 + w, y + high, false, () -> this.lookAtLevels(chapter));
		y += high + gap;

		if (again.isEmpty()) {
			this.button("chapters", Words.of("chap.title.missions"), x0, y, x0 + w, y + high, false, () -> {
				this.click();
				this.to("choose");
			});
		} else {
			this.button("story", Words.of("chap.back.story"), x0, y, x0 + w, y + high, false, () -> this.link.act(2, "go", "", List.of()));
		}

		this.button("leave", Words.of("chap.leave"), x0, y1 - high, x0 + w, y1, false, () -> {
			this.click();
			this.chapter = chapter;
			this.asks = "leave";
		});

		float px = x0 + w + (tight ? 10.0F : 18.0F);
		float foot = y1 - (tight ? 48.0F : 64.0F);
		this.picture(chapter, px, y0, x1, foot, 0.4F);
		y = foot + (tight ? 6.0F : 9.0F);
		Mission now = this.missions(chapter).stream().filter(Mission::now).findFirst().orElse(null);
		String words = !again.isEmpty() ? Words.of("chap.state.again", Words.or("quest." + again, again)) : this.status(chapter, x1 - px);
		float size = ink.width(words, BODY) > x1 - px ? SMALL : BODY;
		ink.text(ink.fit(words, x1 - px, size), px, y, Ink.tone(0xFFE7BF, 1.0F), size);
		y += 12.0F;
		String about = chapter == 1 ? this.link.first().getStringOr("objective", "") : again.isEmpty() && now != null ? now.about : "";

		float till = y1 - (chapter == 1 ? 0.0F : 10.0F);

		if (!about.isEmpty()) {
			for (String row : ink.split(about, x1 - px, SMALL, (int) ((till - y + 1.0F) / ink.row(SMALL)))) {
				ink.text(row, px, y, Ink.tone(DIM, 1.0F), SMALL);
				y += ink.row(SMALL);
			}
		}

		if (chapter == 2) {
			CompoundTag state = this.link.second();
			long minutes = state.getLongOr("ticks", 0L) / 1200L;
			ink.text(Words.of("chap.state.day", state.getIntOr("day", 1)) + "  ·  " + (minutes >= 60 ? minutes / 60 + " h " : "") + minutes % 60 + " min", px, y1 - 7.0F, Ink.tone(DIM, 0.8F), SMALL);
		}
	}

	/** What has happened in the first chapter. */
	private void journal(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		List<String> lines = this.link.journal();

		if (lines.isEmpty()) {
			ink.middle(Words.of("chap.journal.empty"), (x0 + x1) / 2.0F, (y0 + y1) / 2.0F - 4.0F, Ink.tone(DIM, 1.0F), BODY);
			return;
		}

		float off = this.area("lines", x0, y0, x1, y1);
		float y = y0 - off + 1.0F;

		for (int i = 0; i < lines.size(); i++) {
			ink.diamond(x0 + 4.0F, y + 3.5F, 2.4F, Ink.tone(i == 0 ? LAMP : DIM, 1.0F));

			for (String row : ink.split(lines.get(i), x1 - x0 - 26.0F, BODY)) {
				ink.text(row, x0 + 13.0F, y, Ink.tone(i == 0 ? WORDS : 0xB4C6C3, 1.0F), BODY);
				y += ink.row(BODY);
			}

			y += 6.0F;
		}

		this.endArea("lines", y);
	}

	/** The missions of a chapter, one to be looked at and played once more. */
	private void missions(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		boolean tight = this.tight();
		List<Mission> missions = this.missions(this.chapter);
		float mid = x0 + (x1 - x0) * 0.48F;
		float off = this.area("list", x0, y0, mid - 4.0F, y1);
		float y = y0 - off;
		float least = tight ? 18.0F : 21.0F;
		Mission shown = null;

		for (Mission one : missions) {
			boolean on = one.id.equals(this.chosen);
			shown = on ? one : shown;
			// (A long name takes two lines where there is little room.)
			List<String> name = ink.split(one.open ? one.name : Words.of("chap.mission.hidden"), mid - x0 - 44.0F, BODY);
			float high = Math.max(least, name.size() * 9.0F + 6.0F);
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

			for (int i = 0; i < name.size(); i++) {
				ink.text(name.get(i), x0 + 21.0F, y + high / 2.0F - 4.0F + (i - (name.size() - 1) / 2.0F) * 9.0F, Ink.tone(one.open ? WORDS : DIM, one.open ? 1.0F : 0.6F), BODY);
			}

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

	/** How hard it is to be: before the first start, or changed later. */
	private void levels(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		boolean tight = this.tight();
		float mid = x0 + (x1 - x0) * 0.40F;
		this.picture(this.chapter, x0, y0, mid, y1, 0.3F);
		float px = mid + (tight ? 9.0F : 16.0F);
		float high = (y1 - y0 - 14.0F) / 3.0F;
		boolean set = this.then.equals("set");
		String now = this.level(this.chapter);

		for (int i = 0; i < 3; i++) {
			String level = LEVELS.get(i);
			boolean is = set && level.equals(now);
			float y = y0 + i * high;
			boolean at = this.box("level." + level, px, y, x1, y + high - 5.0F, () -> this.level(level));
			this.slip("level." + level, px, y, x1, y + high - 5.0F, set ? is : i == 1, true, at, 0.0F);
			ink.text(Words.of("chap.level." + level) + (is ? "  ·  " + Words.of("chap.level.now") : ""), px + 9.0F, y + (tight ? 6.0F : 10.0F), Ink.tone(at ? 0xFFF3DC : 0xFFE7BF, 1.0F), BODY);
			float ty = y + (tight ? 18.0F : 24.0F);

			for (String row : ink.split(Words.of("chap.level." + level + ".about." + this.chapter), x1 - px - 18.0F, SMALL)) {
				ink.text(row, px + 9.0F, ty, Ink.tone(DIM, 1.0F), SMALL);
				ty += ink.row(SMALL);
			}

			for (int k = 0; k <= i; k++) {
				ink.diamond(x1 - 10.0F - k * 8.0F, y + (tight ? 10.0F : 14.0F), 2.6F, Ink.tone(LAMP, 0.9F));
			}
		}

		ink.text(Words.of(set && this.chapter == 1 && this.active(1) ? "chap.level.checkpoint" : "chap.level.later"), px, y1 - 8.0F, Ink.tone(DIM, 0.9F), SMALL);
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
		// (The last one may be answered with several things, or with none.)
		boolean several = flags.length > 2;
		List<String> picked = several && this.told.size() > this.question ? this.told.get(this.question) : List.of();
		float high = several ? tight ? 19.0F : 24.0F : tight ? 24.0F : 30.0F;
		y = Math.max(y + 10.0F, y1 - (flags.length + (several ? 1 : 0)) * (high + 5.0F));

		for (int i = 0; i < flags.length; i++) {
			String flag = flags[i];
			String id = "say." + (char) ('a' + i);
			boolean at = this.box(id, px, y, x1, y + high, () -> {
				this.click();

				if (several) {
					this.pick(flag);
				} else {
					this.told.add(List.of(flag));
					this.question++;
					this.to("before");
				}
			});
			boolean on = picked.contains(flag);
			this.slip(id, px, y, x1, y + high, on, true, at, 0.0F);
			float indent = several ? 20.0F : 9.0F;

			if (several) {
				this.lamp(px + 10.0F, y + high / 2.0F, 2.6F, on ? 1.0F : 0.0F);
			}

			List<String> rows = ink.split(Words.of("chap.before." + q + "." + (char) ('a' + i)), x1 - px - indent - 9.0F, BODY);
			float ty = y + high / 2.0F - rows.size() * 5.0F + 1.0F;

			for (String row : rows) {
				ink.text(row, px + indent, ty, Ink.tone(at ? 0xFFF3DC : on ? 0xFFE3B4 : WORDS, 1.0F), BODY);
				ty += 10.0F;
			}

			y += high + 5.0F;
		}

		if (several) {
			this.button("say.on", Words.of("chap.before.on"), px + (x1 - px) * 0.4F, y, x1, y + high, true, () -> {
				this.click();
				this.to("level");
			});
		}
	}

	private void pick(String flag) {
		while (this.told.size() <= this.question) {
			this.told.add(new ArrayList<>());
		}

		List<String> picked = this.told.get(this.question);

		if (!picked.remove(flag)) {
			picked.add(flag);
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
				this.link.act(this.chapter, "leave", "", List.of());
			}, this::back);
			// (What is left is kept, and what comes is as it was: still one should know that one goes.)
			case "switch" -> this.ask(Words.of("chap.switch.sure", this.chapter == 1 ? 2 : 1), Words.of("chap.switch", this.chapter), Words.of("chap.leave.no"), () -> this.go(this.chapter, this.then), this::back);
			case "level" -> this.ask(Words.of("chap.level.sure"), Words.of("chap.level.yes"), Words.of("chap.anew.no"), () -> {
				this.asks = "";
				this.set(this.wanted);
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
