package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Phase 34: a mission or a side quest of the second chapter: stages in their order. A stage says
 * what the player knows is to be done (its text {@code goal.<quest>.<stage>}), what is set up when
 * it begins, what goes on in it and when it is over.
 *
 * <p>Whenever the player is put back (a failure, a login), every running quest begins its stage
 * again: {@code enter} is called with {@link VoyageSession#restored()} true and has to set up
 * everything the stage needs from nothing.
 */
public final class Quest {
	public final String id;
	/** The number of a main mission (1 to 10), 0: a side quest. */
	public final int number;
	private final Map<String, Stage> stages = new LinkedHashMap<>();
	private final List<String> order = new ArrayList<>();
	/** When it begins by itself (looked at now and then), or null: something starts it. */
	@Nullable Predicate<VoyageSession> opens;
	/** Done once, when it is over (rewards), however it was reached. */
	@Nullable Consumer<VoyageSession> reward;
	/** A quest that is not told of in the menu until it is begun (all are not), nor when it is over. */
	boolean secret;
	/** What its code notes with {@code tmp.} is gone when the stage is over, not only when it begins again. */
	boolean tidy;

	private Quest(String id, int number) {
		this.id = id;
		this.number = number;
	}

	/** A main mission. */
	public static Quest main(int number, String id) {
		return new Quest(id, number);
	}

	/** A side quest. */
	public static Quest side(String id) {
		return new Quest(id, 0);
	}

	/** It begins by itself as soon as that holds. */
	public Quest opens(Predicate<VoyageSession> when) {
		this.opens = when;
		return this;
	}

	/** What is given when it is over. */
	public Quest reward(Consumer<VoyageSession> reward) {
		this.reward = reward;
		return this;
	}

	public Quest secret() {
		this.secret = true;
		return this;
	}

	/**
	 * What its code notes with {@code tmp.} lasts for one stage only: gone at the next one too, not only
	 * when the player is put back. (Not: overlays, the lamp in the hand, empty hands.)
	 */
	public Quest tidy() {
		this.tidy = true;
		return this;
	}

	public boolean main() {
		return this.number > 0;
	}

	/** A new stage at the end. */
	public Stage stage(String id) {
		Stage stage = new Stage(this, id);

		if (this.stages.put(id, stage) != null) {
			throw new IllegalArgumentException("Stage twice: " + this.id + "." + id);
		}

		this.order.add(id);
		return stage;
	}

	public @Nullable Stage get(String stage) {
		return this.stages.get(stage);
	}

	public Stage first() {
		return this.stages.get(this.order.getFirst());
	}

	public List<String> order() {
		return this.order;
	}

	/** The stage after that one, or null: the quest is over. */
	@Nullable String after(String stage) {
		int index = this.order.indexOf(stage);
		return index >= 0 && index + 1 < this.order.size() ? this.order.get(index + 1) : null;
	}

	/** One stage. */
	public static final class Stage {
		public final Quest quest;
		public final String id;
		/** Where one is put back in it (null: at the last safe place). */
		@Nullable Function<VoyageSession, Where> back;
		/** Where the marker is (null: none; what is to be done is found out by oneself). */
		@Nullable Function<VoyageSession, @Nullable Vec3> goal;
		String goalPlace = Where.PLANET;
		/** Whoever it leads to ({@code @who}), or none: they speak of it before anything else. */
		String goalWho = "";
		/** Whether the marker is over {@link #goalWho} (not somewhere else, said later). */
		boolean goalOver;
		/** Where one goes for each of its parts, if one may choose between them (null: they are not shown one by one). */
		@Nullable Function<VoyageSession, Map<String, Vec3>> choices;
		/** Its text on the screen ({@code goal.<quest>.<stage>}), or none. */
		boolean silent;
		@Nullable Consumer<VoyageSession> enter;
		@Nullable Consumer<VoyageSession> tick;
		@Nullable Consumer<VoyageSession> leave;
		@Nullable Predicate<VoyageSession> until;
		/** Conversations with people while it goes on. */
		final Map<String, Function<VoyageSession, @Nullable String>> talks = new HashMap<>();
		/** Things to use while it goes on. */
		final Map<String, Consumer<VoyageSession>> uses = new HashMap<>();
		/** Parts of it that may be left out, with their own text ({@code goal.<quest>.<stage>.<part>}): done as soon as that holds. */
		final Map<String, Predicate<VoyageSession>> parts = new LinkedHashMap<>();
		/** When the line of a part is there at all (no entry: always). */
		final Map<String, Predicate<VoyageSession>> shown = new HashMap<>();
		/** What follows its key in the text on the screen (null: nothing), for a stage whose words change. */
		@Nullable Function<VoyageSession, String> words;
		/** Whether the way on is plain (null: no), and with which of its words (none: with all). */
		@Nullable List<String> plain;
		/** The marker is there from the beginning nevertheless. */
		boolean marked;
		/** The hour set when it begins (NaN: as it is) and whether the clock stands still. */
		double hour = Double.NaN;
		boolean still;
		float tide = Float.NaN;
		float weather = Float.NaN;
		/** One is put back in it with the saber in hand (else with empty hands). */
		boolean armed;
		/** The piece of music (null: as the place has it). */
		@Nullable String music;
		/** Whether one may travel from place to place, and whether the residents live their day. */
		boolean travel = true;
		boolean life = true;

		private Stage(Quest quest, String id) {
			this.quest = quest;
			this.id = id;
		}

		/** Where one is put back in it (null: at the last safe place). */
		public @Nullable Where begins(VoyageSession session) {
			return this.back == null ? null : this.back.apply(session);
		}

		/** One is put back here in this stage. */
		public Stage at(String where) {
			this.back = session -> Where.of(where);
			return this;
		}

		public Stage at(Function<VoyageSession, Where> where) {
			this.back = where;
			return this;
		}

		/** The marker: a mark of the map ({@code town.quay}), a spot aboard ({@code falcon:hold}) or a person ({@code @sefa}). */
		public Stage goal(String where) {
			if (where.startsWith("@")) {
				String key = where.substring(1);
				this.goalWho = key;
				this.goalOver = true;
				this.goal = session -> {
					Actor actor = session.actor(key);
					return actor == null || !actor.place.equals(session.place()) ? null : actor.pos().add(0.0, actor.height * actor.scale + 0.4, 0.0);
				};
				return this;
			}

			this.goalOver = false;
			this.goalPlace = where.startsWith("falcon:") ? Where.FALCON : Where.PLANET;
			this.goal = session -> Where.of(where).at().add(0.0, 1.0, 0.0);
			return this;
		}

		public Stage goal(Function<VoyageSession, @Nullable Vec3> where) {
			this.goalOver = false;
			this.goal = where;
			return this;
		}

		/** Of several things one begins with whichever one likes: where each of them is (by its part), besides the marker. */
		public Stage choices(Function<VoyageSession, Map<String, Vec3>> where) {
			this.choices = where;
			return this;
		}

		/** Nothing is shown to be done. */
		public Stage silent() {
			this.silent = true;
			return this;
		}

		public Stage enter(Consumer<VoyageSession> enter) {
			this.enter = this.enter == null ? enter : this.enter.andThen(enter);
			return this;
		}

		public Stage tick(Consumer<VoyageSession> tick) {
			this.tick = this.tick == null ? tick : this.tick.andThen(tick);
			return this;
		}

		public Stage leave(Consumer<VoyageSession> leave) {
			this.leave = this.leave == null ? leave : this.leave.andThen(leave);
			return this;
		}

		/** The next stage begins as soon as that holds. */
		public Stage until(Predicate<VoyageSession> until) {
			this.until = until;
			return this;
		}

		/** Over as soon as that flag is set. */
		public Stage until(String flag) {
			return this.until(session -> session.has(flag));
		}

		/** Speaking to that person opens this conversation. */
		public Stage talk(String person, String conversation) {
			this.talks.put(person, session -> conversation);
			return this;
		}

		public Stage talk(String person, Function<VoyageSession, @Nullable String> conversation) {
			this.talks.put(person, conversation);
			return this;
		}

		/** Using that thing does this. */
		public Stage use(String spot, Consumer<VoyageSession> use) {
			this.uses.put(spot, use);
			return this;
		}

		/** A part of it with its own line on the screen, done as soon as that holds (it need not be done). */
		public Stage part(String id, Predicate<VoyageSession> done) {
			this.parts.put(id, done);
			return this;
		}

		/** The same, but its line is only there while {@code shown} holds. */
		public Stage part(String id, Predicate<VoyageSession> done, Predicate<VoyageSession> shown) {
			this.shown.put(id, shown);
			return this.part(id, done);
		}

		public Stage part(String id, String flag) {
			return this.part(id, session -> session.has(flag));
		}

		/** Its text on the screen changes: {@code goal.<quest>.<stage>.<what this gives>} (null or "": {@code goal.<quest>.<stage>}). */
		public Stage words(Function<VoyageSession, String> words) {
			this.words = words;
			return this;
		}

		/**
		 * How it goes on is plain to see (a door that has just opened, somebody who comes up to one): its text says only what one is after, and there is no marker. Who does not
		 * get on for a while reads {@code goal.<quest>.<stage>.way} instead, and has the marker too.
		 *
		 * @param when only while its text is one of these ({@link #words}; none: always, "": while it is the one without words)
		 */
		public Stage plain(String... when) {
			this.plain = List.of(when);
			return this;
		}

		/** The same, but the marker shows the way from the beginning (a long climb, a house with many rooms). */
		public Stage brief(String... when) {
			this.marked = true;
			return this.plain(when);
		}

		/** The text on the screen now, without what is added for those who do not get on. */
		String line(VoyageSession session) {
			String more = this.word(session);
			return more.isEmpty() ? this.text() : this.text() + "." + more;
		}

		boolean plain(VoyageSession session) {
			if (this.plain == null || this.plain.isEmpty()) {
				return this.plain != null;
			}

			return this.plain.contains(this.word(session));
		}

		private String word(VoyageSession session) {
			String more = this.words == null ? null : this.words.apply(session);
			return more == null ? "" : more;
		}

		public Stage hour(double hour) {
			this.hour = hour;
			return this;
		}

		/** The hour does not go on during it. */
		public Stage hour(double hour, boolean still) {
			this.hour = hour;
			this.still = still;
			return this;
		}

		/** How high the fog stands (0..1), instead of what the hour brings. */
		public Stage tide(float tide) {
			this.tide = tide;
			return this;
		}

		public Stage weather(float weather) {
			this.weather = weather;
			return this;
		}

		public Stage music(String piece) {
			this.music = piece;
			return this;
		}

		/** A fight: whoever is put back in it has the saber in hand. */
		public Stage armed() {
			this.armed = true;
			return this;
		}

		/** No journeys on the map while it goes on. */
		public Stage held() {
			this.travel = false;
			return this;
		}

		/** Whether one may go where one likes meanwhile. */
		public boolean travels() {
			return this.travel;
		}

		/** The residents stay at home while it goes on (the quest has the town to itself). */
		public Stage empty() {
			this.life = false;
			return this;
		}

		/** The stage is a film; the next begins after it (also when it is skipped). */
		public Stage film(String film) {
			this.silent = true;
			this.travel = false;
			return this.enter(session -> session.film(film, s -> s.next(this.quest.id, this.id)));
		}

		/** The stage is a conversation that opens by itself; the next begins when it is over. */
		public Stage says(String conversation, String... people) {
			this.silent = true;
			this.travel = false;
			return this.enter(session -> session.after(session.restored() ? 30 : 5, () -> session.talk(conversation, () -> session.next(this.quest.id, this.id), people)));
		}

		public String text() {
			return "goal." + this.quest.id + "." + this.id;
		}
	}
}
