package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Phase 34: a conversation going on: which line is said, who takes part, what follows from it. */
final class VoyageTalk {
	/** Lines worked through at once without one being said: the script goes round in circles. */
	private static final int CIRCLES = 200;
	/** Who is farther away than this is not here (but may well be on the comlink). */
	private static final double HERE = 24.0;

	private final VoyageSession session;
	private final Script.Talk talk;
	private final List<String> people;
	private final @Nullable Runnable then;
	private int at;
	private Script.@Nullable Say line;
	private List<Script.Answer> shown = List.of();
	/** Whose answers those are: of the line said, or of the one that could have been said instead. */
	private Script.@Nullable Say asks;
	private boolean over;
	/** Those of the people who really stand here; the others are somewhere else and only heard. */
	private final List<String> here = new ArrayList<>();

	VoyageTalk(VoyageSession session, Script.Talk talk, List<String> people, @Nullable Runnable then) {
		this.session = session;
		this.talk = talk;
		this.people = people;
		this.then = then;
	}

	boolean with(String key) {
		return this.people.contains(key);
	}

	/** Whether an actor is in the same place and near enough. */
	private boolean about(@Nullable Actor actor, double most) {
		return actor != null && actor.place.equals(this.session.place()) && actor.distance(this.session.pos()) <= most;
	}

	void begin() {
		Vec3 feet = this.session.pos();

		for (String key : this.people) {
			if (this.about(this.session.actor(key), HERE + 8.0)) {
				this.here.add(key);
			}
		}

		for (String key : this.here) {
			Actor actor = this.session.actor(key);

			if (actor != null && !actor.down()) {
				if (actor.brain == null && actor.walking()) {
					actor.stop();
				}

				if (!actor.name.isEmpty() && this.session.progress.people.add(key)) {
					this.session.dirty = true;
				}

				if (actor.pose == Actor.Pose.STAND && actor.attentive) {
					actor.remember("talk.yaw", actor.yaw);
					actor.lookAt(feet.add(0.0, 1.6, 0.0), 180.0F, true);
				}
			}
		}

		this.go();
	}

	void tick() {
		for (String key : this.here) {
			Actor actor = this.session.actor(key);

			if (actor != null && !actor.down() && actor.attentive) {
				actor.lookAt(this.session.eye(), 10.0F, false);
			}
		}

		// Taken away (put in another place by something else): it is over.
		for (String key : this.here) {
			Actor actor = this.session.actor(key);

			if (actor != null && actor.place.equals(this.session.place()) && actor.distance(this.session.pos()) > HERE + 12.0) {
				this.close(true);
				return;
			}
		}
	}

	/** Works on through the script to the next line that is said. */
	private void go() {
		int steps = 0;

		while (!this.over) {
			if (this.at >= this.talk.steps().size() || ++steps > CIRCLES) {
				this.close(true);
				return;
			}

			Script.Step step = this.talk.steps().get(this.at++);

			switch (step) {
				case Script.Jump jump -> {
					if (jump.when().test(this.session) && !this.jump(jump.target())) {
						return;
					}
				}
				case Script.Do now -> {
					if (now.when().test(this.session)) {
						this.session.run(now.commands());

						if (this.session.talk != this) {
							// Something of it began a film or another conversation.
							return;
						}
					}
				}
				case Script.Say say -> {
					if (say.when().test(this.session)) {
						this.say(say);
						return;
					}
				}
			}
		}
	}

	/** Goes on at a label. False: that was the end. */
	private boolean jump(String target) {
		if (Script.END.equals(target)) {
			this.close(true);
			return false;
		}

		this.at = this.talk.labels().getOrDefault(target, this.talk.steps().size());
		return true;
	}

	private String said(Script.Say say, Script.Answer answer) {
		return this.talk.id() + "." + say.number() + "." + answer.number();
	}

	/**
	 * Of several lines with conditions one behind the other the answers stand below the last one. If
	 * that one is not said, they are the answers to the one said instead of it.
	 */
	private Script.Say asks(Script.Say say) {
		if (say.when() == Cond.ALWAYS || !say.answers().isEmpty()) {
			return say;
		}

		for (int i = this.at; i < this.talk.steps().size(); i++) {
			if (!(this.talk.steps().get(i) instanceof Script.Say next) || next.when() == Cond.ALWAYS || next.when().test(this.session)) {
				return say;
			}

			if (!next.answers().isEmpty()) {
				this.at = i + 1;
				return next;
			}
		}

		return say;
	}

	private void say(Script.Say say) {
		this.line = say;
		this.shown = new ArrayList<>();
		Script.Say asks = this.asks(say);
		this.asks = asks;

		for (Script.Answer answer : asks.answers()) {
			if (answer.when().test(this.session) && !(answer.once() && this.session.progress.said.contains(this.said(asks, answer)))) {
				this.shown.add(answer);
			}
		}

		this.session.run(say.commands());

		if (this.session.talk != this) {
			return;
		}

		Actor speaker = this.session.actor(say.speaker());
		CompoundTag tag = new CompoundTag();
		tag.putString("key", this.talk.id() + "." + say.number());
		tag.putString("speaker", say.speaker());
		tag.putString("name", speaker != null && !speaker.name.isEmpty() ? speaker.name : say.speaker().isEmpty() ? "" : "who." + say.speaker());
		tag.putString("voice", say.voice().name());
		tag.putInt("line", say.number());
		tag.putInt("actor", speaker != null && this.about(speaker, HERE + 12.0) && say.voice() == Script.Voice.HERE ? speaker.id : 0);

		if (!this.people.isEmpty()) {
			Actor partner = this.session.actor(this.people.getFirst());
			tag.putInt("partner", partner != null && this.about(partner, HERE + 12.0) ? partner.id : 0);
		}

		ListTag answers = new ListTag();

		for (Script.Answer answer : this.shown) {
			CompoundTag one = new CompoundTag();
			one.putInt("number", answer.number());
			one.putString("key", this.said(asks, answer));
			// (Asked before: shown paler.)
			one.putBoolean("said", this.session.progress.said.contains(this.said(asks, answer)));
			answers.add(one);
		}

		tag.put("answers", answers);

		for (String key : this.here) {
			Actor actor = this.session.actor(key);

			if (actor != null && actor.pose == Actor.Pose.STAND && (actor.act.isEmpty() || actor.act.equals("talk") || actor.act.equals("listen"))) {
				actor.act(key.equals(say.speaker()) ? "talk" : "listen");
			}
		}

		this.session.cue("talk", tag);
	}

	/** The player has read the line. */
	void next(int number) {
		if (this.line == null || this.line.number() != number || !this.shown.isEmpty()) {
			return;
		}

		this.line = null;
		this.go();
	}

	void answer(int number, int answer) {
		if (this.line == null || this.line.number() != number) {
			return;
		}

		for (Script.Answer one : this.shown) {
			if (one.number() == answer) {
				this.session.progress.said.add(this.said(this.asks == null ? this.line : this.asks, one));
				this.line = null;
				this.session.run(one.commands());

				if (this.session.talk != this) {
					return;
				}

				if (one.target() == null || this.jump(one.target())) {
					this.go();
				}

				return;
			}
		}
	}

	/** It is over; what waited for it goes on if it came to its end. */
	void close(boolean ended) {
		if (this.over) {
			return;
		}

		this.over = true;

		if (this.session.talk == this) {
			this.session.talk = null;
		}

		for (String key : this.people) {
			Actor actor = this.session.actor(key);

			if (actor != null) {
				if (actor.act.equals("talk") || actor.act.equals("listen")) {
					actor.act("");
				}

				if (actor.brain == null && !actor.walking() && actor.memory.containsKey("talk.yaw")) {
					actor.yaw = (float) actor.memory("talk.yaw");
				}

				actor.memory.remove("talk.yaw");
			}
		}

		this.session.cue("talk.end", new CompoundTag());
		this.session.dirty = true;

		if (ended && this.then != null) {
			this.then.run();
		}
	}
}
