package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Phase 34: a conversation going on: which line is said, who takes part, what follows from it. */
final class VoyageTalk {
	/** Lines worked through at once without one being said: the script goes round in circles. */
	private static final int CIRCLES = 200;
	/** Whoever is further away than that does not take part. */
	private static final double REACH = 24.0;
	/** How far round a head comes on its neck, and somebody on their seat, in degrees. */
	private static final float NECK = 70.0F;
	private static final float SEAT = 75.0F;
	/** What nobody lets go of to talk: how they are, not what they are busy with. */
	private static final Set<String> STAYS = Set.of("cower", "handsup", "handhold", "kneelhurt", "sit_floor", "sleep", "cry", "hug", "pray", "crossed", "hips", "carry", "push", "haul");
	/** What a script has somebody do along with a line: with the next line it is over. */
	private static final Set<String> GESTURES = Set.of("laugh", "shrug", "nod", "shakehead", "point", "wave", "think", "beckon", "salute", "stretch", "touch", "knock", "open");

	private final VoyageSession session;
	private final Script.Talk talk;
	/** The quest whose code began it (empty: none). */
	final String quest;
	private List<String> people;
	private final @Nullable Runnable then;
	/** Those who stood by when it began (somebody may be named who is elsewhere in this story). */
	private final List<String> here = new ArrayList<>();
	/** What those were busy with who had to turn away from it. */
	private final Map<String, String> work = new HashMap<>();
	/** Who makes a gesture along with the line said now. */
	private final Set<String> gestures = new HashSet<>();
	/** Who has turned to the player. */
	private final Set<String> turned = new HashSet<>();
	private int at;
	private Script.@Nullable Say line;
	/** The line whose answers are offered: the one that is said, or another way of saying it. */
	private Script.Say asks;
	private List<Script.Answer> shown = List.of();
	private boolean over;

	VoyageTalk(VoyageSession session, Script.Talk talk, String quest, List<String> people, @Nullable Runnable then) {
		this.session = session;
		this.talk = talk;
		this.quest = quest;
		this.people = people;
		this.then = then;
	}

	boolean with(String key) {
		return this.people.contains(key);
	}

	void begin() {
		Vec3 feet = this.session.pos();
		// (Whoever goes about their day at the other end of the town has no part in it: else it would be over at once.)
		this.people = this.people.stream().filter(key -> !this.gone(key)).toList();

		for (String key : this.people) {
			Actor actor = this.session.actor(key);

			if (!this.near(actor)) {
				continue;
			}

			this.here.add(key);

			if (!actor.down()) {
				if (actor.brain == null && actor.walking()) {
					actor.stop();
				}

				if (!actor.name.isEmpty() && this.session.progress.people.add(key)) {
					this.session.dirty = true;
				}

				if (actor.pose == Actor.Pose.STAND && actor.attentive) {
					// (Up from the work, round to who is there; what they did they take up again afterwards.)
					actor.remember("talk.yaw", actor.yaw);
					this.rests(actor);
				} else if (actor.pose == Actor.Pose.SIT && actor.attentive) {
					// (Spoken to from behind: round on the seat as far as the head alone does not come.)
					float round = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(actor.pos().x - feet.x, feet.z - actor.pos().z)) - actor.yaw);
					float body = Math.clamp(Math.abs(round) - NECK, 0.0F, SEAT) * Math.signum(round);

					if (body != 0.0F) {
						actor.remember("talk.yaw", actor.yaw);
						actor.remember("talk.seat", actor.yaw + body);
					}

					this.rests(actor);
				}
			}
		}

		this.go();
	}

	/** Lets go of what they are busy with, until the talk is over. */
	private void rests(Actor actor) {
		if (!actor.act.isEmpty() && !STAYS.contains(actor.act)) {
			this.work.put(actor.key, actor.act);
			actor.act("");
		}
	}

	void tick() {
		for (String key : this.people) {
			Actor actor = this.session.actor(key);

			if (this.near(actor) && !actor.down() && actor.attentive) {
				if (actor.memory.containsKey("talk.seat")) {
					actor.yaw = Mth.approachDegrees(actor.yaw, (float) actor.memory("talk.seat"), 7.0F);
				}

				actor.lookAt(this.session.eye(), 14.0F, this.turns(actor));
			}
		}

		// Taken away, the player or all of the others (put in another place by something else): it is over. Those who only left the scene are no reason.
		boolean away = false;

		for (String key : this.here) {
			Actor actor = this.session.actor(key);

			if (this.near(actor)) {
				return;
			}

			away |= actor != null && actor.place.equals(this.session.place());
		}

		if (away) {
			this.close(true);
		}
	}

	/** Whether the body comes round as well: at the beginning, and when the player walks round further than the neck goes. */
	private boolean turns(Actor actor) {
		if (actor.pose != Actor.Pose.STAND || actor.walking() || STAYS.contains(actor.act)) {
			return false;
		}

		Vec3 to = this.session.pos().subtract(actor.pos());
		float off = Math.abs(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-to.x, to.z)) - actor.yaw));

		if (off > (this.turned.contains(actor.key) ? 50.0F : 5.0F)) {
			this.turned.remove(actor.key);
			return true;
		}

		this.turned.add(actor.key);
		return false;
	}

	private boolean near(@Nullable Actor actor) {
		return actor != null && actor.place.equals(this.session.place()) && actor.distance(this.session.pos()) <= REACH;
	}

	private boolean gone(String key) {
		Actor actor = this.session.actor(key);
		return actor != null && actor.place.equals(this.session.place()) && actor.distance(this.session.pos()) > 24.0;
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

	private void answers() {
		for (Script.Answer answer : this.asks.answers()) {
			if (answer.when().test(this.session) && !(answer.once() && this.session.progress.said.contains(this.said(this.asks, answer)))) {
				this.shown.add(answer);
			}
		}
	}

	/** A line said in one of several ways ({@code [a] ..} and {@code [!a] ..}) has its answers under the last of them: they belong to whichever is said. */
	private void lend() {
		for (int i = this.at; i < this.talk.steps().size() && this.talk.steps().get(i) instanceof Script.Say next && !next.when().test(this.session); i++) {
			if (!next.answers().isEmpty()) {
				this.asks = next;
				this.at = i + 1;
				this.answers();
				return;
			}
		}
	}

	/** What was asked before is asked again right after this line ({@code -> ask}): its answers stand under what was said last. */
	private void again() {
		int at = this.at;

		for (int i = 0; i < CIRCLES && at < this.talk.steps().size(); i++) {
			Script.Step step = this.talk.steps().get(at++);

			if (step instanceof Script.Jump jump && jump.when().test(this.session)) {
				if (!this.talk.labels().containsKey(jump.target())) {
					return;
				}

				at = this.talk.labels().get(jump.target());

				if (this.talk.asks(jump.target())) {
					while (at < this.talk.steps().size() && this.talk.steps().get(at) instanceof Script.Say say) {
						if (!say.answers().isEmpty()) {
							this.asks = say;
							this.at = at + 1;
							this.answers();
							return;
						}

						at++;
					}

					return;
				}
			} else if (step instanceof Script.Say say && say.when().test(this.session) || step instanceof Script.Do now && now.when().test(this.session)) {
				return;
			}
		}
	}

	private void say(Script.Say say) {
		this.line = say;
		this.shown = new ArrayList<>();
		this.asks = say;
		this.answers();
		this.session.run(say.commands());

		if (this.session.talk != this) {
			return;
		}

		if (say.answers().isEmpty()) {
			this.lend();

			if (this.asks == say) {
				this.again();
			}
		}

		Actor speaker = this.session.actor(say.speaker());
		CompoundTag tag = new CompoundTag();
		tag.putString("key", this.talk.id() + "." + say.number());
		tag.putString("speaker", say.speaker());
		tag.putString("name", speaker != null && !speaker.name.isEmpty() ? speaker.name : say.speaker().isEmpty() ? "" : "who." + say.speaker());
		tag.putString("voice", say.voice().name());
		tag.putInt("line", say.number());
		tag.putInt("actor", speaker != null && speaker.place.equals(this.session.place()) && speaker.distance(this.session.pos()) <= REACH + 12.0 && say.voice() == Script.Voice.HERE ? speaker.id : 0);

		if (!this.people.isEmpty()) {
			Actor partner = this.session.actor((this.here.isEmpty() ? this.people : this.here).getFirst());
			tag.putInt("partner", partner == null || !partner.place.equals(this.session.place()) ? 0 : partner.id);
		}

		ListTag answers = new ListTag();

		for (Script.Answer answer : this.shown) {
			CompoundTag one = new CompoundTag();
			one.putInt("number", answer.number());
			one.putString("key", this.talk.id() + "." + this.asks.number() + "." + answer.number());
			// (Asked before: shown paler.)
			one.putBoolean("said", this.session.progress.said.contains(this.said(this.asks, answer)));
			answers.add(one);
		}

		tag.put("answers", answers);

		for (String key : this.people) {
			Actor actor = this.session.actor(key);

			if (actor == null || actor.pose != Actor.Pose.STAND && (actor.pose != Actor.Pose.SIT || !actor.attentive)) {
				continue;
			}

			boolean made = this.gestures.remove(key);

			if (GESTURES.contains(actor.act) && !made) {
				// (Told to by the script for this line.)
				this.gestures.add(key);
			} else if (actor.act.isEmpty() || actor.act.equals("talk") || actor.act.equals("listen") || GESTURES.contains(actor.act)) {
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
				this.session.progress.said.add(this.said(this.asks, one));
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
				if (actor.act.equals("talk") || actor.act.equals("listen") || this.gestures.contains(key)) {
					actor.act("");
				}

				if (this.work.containsKey(key) && actor.act.isEmpty()) {
					actor.act(this.work.get(key));
				}

				if ((actor.brain == null || actor.memory.containsKey("talk.seat")) && !actor.walking() && actor.memory.containsKey("talk.yaw")) {
					this.back(actor, (float) actor.memory("talk.yaw"));
				}

				actor.memory.remove("talk.yaw");
				actor.memory.remove("talk.seat");
			}
		}

		this.session.cue("talk.end", new CompoundTag());
		this.session.dirty = true;

		if (ended && this.then != null) {
			this.then.run();
		}
	}

	/** Turns back to what it did before, unless something else has become of it meanwhile. */
	private void back(Actor actor, float yaw) {
		if (this.session.actor(actor.key) != actor || actor.walking() || actor.down() || this.session.talk != null && this.session.talk.with(actor.key)) {
			return;
		}

		actor.yaw = Mth.approachDegrees(actor.yaw, yaw, 12.0F);

		if (Math.abs(Mth.wrapDegrees(actor.yaw - yaw)) > 0.1F) {
			this.session.after(1, () -> this.back(actor, yaw));
		} else {
			actor.yaw = yaw;
		}
	}
}
