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
	private static final Set<String> STAYS = Set.of("cower", "handsup", "handhold", "kneelhurt", "wardoff", "sit_floor", "sleep", "cry", "hug", "pray", "carry", "push", "haul");
	/** How somebody stands (or sits) who listens: they come back to it after every line of their own. */
	private static final Set<String> STANDS = Set.of("crossed", "hips", "loom", "ease");
	/** What a script can say about how somebody speaks, instead of what the line itself tells. */
	private static final Set<String> MOODS = Set.of("ask", "loud", "low", "sad", "warm", "plain", "hard");
	/** Who speaks to others as one who gives orders or threatens, as long as the script says nothing else ({@code mood}), and stands like that while others speak. */
	private static final Set<String> HARD = Set.of("stroud", "officer", "trooper", "storm", "vane", "thorne");
	/** What a script has somebody do along with a line: with the next line it is over. */
	private static final Set<String> GESTURES = Set.of("laugh", "shrug", "nod", "shakehead", "point", "wave", "think", "beckon", "salute", "stretch", "touch", "knock", "open", "halt");

	/** The label of a line that asks once more before something is decided for good: nobody answers it by accident. */
	private static final String SURE = "sure";

	/** Told of every line of somebody who stands nowhere (for tests). */
	static java.util.function.Consumer<String> UNSEEN = line -> {
	};
	/** Told of every line in which somebody does something whom one cannot see from here (for tests). */
	static java.util.function.Consumer<String> BLIND = line -> {
	};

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
	/** How they speak by order of the script. */
	private final Map<String, String> moods = new HashMap<>();
	/** Who has turned to the player. */
	private final Set<String> turned = new HashSet<>();
	/** Who is on the way round to the player with their eyes elsewhere. */
	private final Set<String> round = new HashSet<>();
	private int at;
	private Script.@Nullable Say line;
	/** The line whose answers are offered: the one that is said, or another way of saying it. */
	private Script.Say asks;
	private List<Script.Answer> shown = List.of();
	private boolean over;
	/** What the player was told last. */
	private @Nullable CompoundTag told;
	/** Where it began. */
	private final String place;

	VoyageTalk(VoyageSession session, Script.Talk talk, String quest, List<String> people, @Nullable Runnable then) {
		this.session = session;
		this.talk = talk;
		this.quest = quest;
		this.people = people;
		this.then = then;
		this.place = session.place();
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

				if (actor.show != null && actor.show.lowers() && this.comesRound(actor)) {
					// (Nobody only lowers their eyes who still has their back to whoever they talk to.)
					actor.lookAt(this.session.eye(), 14.0F, true);
					actor.show.again(this.session, actor);
				} else if (actor.show != null && actor.show.looks()) {
					// (For a moment something else is worth a look.)
					this.turned.remove(actor.key);
				} else {
					actor.lookAt(this.session.eye(), 14.0F, this.turns(actor));
				}
			}
		}

		// Taken away, the player or all of the others (put in another place by something else): it is over. Those who only left the scene are no reason.
		boolean away = !this.here.isEmpty() && !this.place.equals(this.session.place());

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

	/** Whether they are on the way round to the player, from further off than the neck goes. */
	private boolean comesRound(Actor actor) {
		if (this.stays(actor)) {
			return false;
		}

		if (this.off(actor) > (this.round.contains(actor.key) ? 8.0F : 70.0F)) {
			this.round.add(actor.key);
			return true;
		}

		this.round.remove(actor.key);
		return false;
	}

	/** Whether they stay as they are, whoever talks to them. */
	private boolean stays(Actor actor) {
		return actor.pose != Actor.Pose.STAND || actor.walking() || STAYS.contains(actor.act);
	}

	/** How far the player is from straight before them. */
	private float off(Actor actor) {
		Vec3 to = this.session.pos().subtract(actor.pos());
		return Math.abs(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-to.x, to.z)) - actor.yaw));
	}

	/** Whether the body comes round as well: at the beginning, and when the player walks round further than the neck goes. */
	private boolean turns(Actor actor) {
		if (this.stays(actor)) {
			return false;
		}

		if (this.off(actor) > (this.turned.contains(actor.key) ? 50.0F : 5.0F)) {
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

	/**
	 * Who that is in the scripts: the actor of that name; or else, where somebody without a name of their own is spoken to (a fisher,
	 * a guard), the only one who stands there.
	 */
	@Nullable Actor who(String name) {
		Actor actor = this.session.actor(name);

		if (actor != null || name.isEmpty()) {
			return actor;
		}

		// (Somebody without a name, called by what they are: the officer at the gate is whoever takes part and is one.)
		for (String key : this.here) {
			Actor one = this.session.actor(key);

			if (one != null && kind(one).equals(name)) {
				return one;
			}
		}

		if (this.here.size() != 1 || People.all().containsKey(name)) {
			return null;
		}

		for (Script.Step step : this.talk.steps()) {
			if (step instanceof Script.Say say && say.speaker().equals(this.here.getFirst())) {
				return null;
			}
		}

		return this.session.actor(this.here.getFirst());
	}

	private static String kind(Actor actor) {
		int colon = actor.look.indexOf(':');
		return colon < 0 ? actor.look : actor.look.substring(0, colon);
	}

	/** Told by the script: from now on they speak like that ({@code plain}: as each line tells). */
	void mood(String who, String mood) {
		Actor actor = this.who(who);

		if (actor != null && MOODS.contains(mood)) {
			this.moods.put(actor.key, mood);
		}
	}

	private String mood(String key) {
		Actor actor = this.session.actor(key);
		return this.moods.getOrDefault(key, HARD.contains(key) || actor != null && HARD.contains(kind(actor)) ? "hard" : "plain");
	}

	/** The act of whoever says that line: a question goes with other hands than a shout. */
	private String speech(Script.Say say, String key) {
		String mood = this.mood(key);
		String text = Script.texts(false).getOrDefault(Script.PREFIX + this.talk.id() + "." + say.number(), "");
		String own = text.endsWith("?") ? "ask" : text.endsWith("!") || text.endsWith("!\"") ? "loud" : text.endsWith("…") || text.endsWith("...") ? "low" : "plain";

		if (mood.equals("hard")) {
			return own.equals("loud") ? "talk.fury" : "talk.hard";
		}

		String is = mood.equals("plain") || mood.equals("warm") && own.equals("ask") ? own : mood;
		return is.equals("plain") ? "talk" : "talk." + is;
	}

	private void say(Script.Say say) {
		this.line = say;
		this.shown = new ArrayList<>();
		this.asks = say;
		this.answers();

		for (Actor actor : this.session.actors()) {
			if (actor.show != null) {
				actor.show.rest(actor);
			}
		}

		this.session.run(say.commands());

		for (String key : this.people) {
			Actor actor = this.session.actor(key);

			if (actor != null && actor.show != null) {
				actor.show.work(this.work.getOrDefault(key, actor.act));
			}
		}

		if (this.session.talk != this) {
			return;
		}

		if (say.answers().isEmpty()) {
			this.lend();

			if (this.asks == say) {
				this.again();
			}
		}

		Actor speaker = this.who(say.speaker());

		if (speaker == null && !say.speaker().isEmpty() && say.voice() == Script.Voice.HERE) {
			UNSEEN.accept(this.talk.id() + "." + say.number() + " by " + say.speaker());
		}

		CompoundTag tag = new CompoundTag();
		tag.putString("key", this.talk.id() + "." + say.number());
		tag.putString("speaker", say.speaker());
		tag.putString("name", speaker != null && !speaker.name.isEmpty() ? speaker.name : say.speaker().isEmpty() ? "" : "who." + say.speaker());
		tag.putString("voice", say.voice().name());
		tag.putInt("line", say.number());

		if (this.talk.labels().getOrDefault(SURE, -1) == this.at - 1) {
			tag.putBoolean("sure", true);
		}

		tag.putInt("actor", speaker != null && speaker.place.equals(this.session.place()) && speaker.distance(this.session.pos()) <= REACH + 12.0 && say.voice() == Script.Voice.HERE ? speaker.id : 0);

		Actor about = say.speaker().isEmpty() ? this.about(say) : null;

		if (about != null) {
			tag.putInt("about", about.id);
		} else if (say.speaker().isEmpty()) {
			// (Somebody does something in it, and nobody of them can be seen from here.)
			say.commands().stream().filter(command -> command.word().equals("does") || command.word().equals("see")).findFirst()
					.ifPresent(command -> BLIND.accept(this.talk.id() + "." + say.number() + " about " + command.arg(0)));
		}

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
			} else if (actor.act.isEmpty() || actor.act.startsWith("talk") || actor.act.equals("listen") || STANDS.contains(actor.act) || GESTURES.contains(actor.act)) {
				boolean speaks = speaker != null && key.equals(speaker.key);
				String stands = this.work.getOrDefault(key, "");
				actor.act(speaks ? this.speech(say, key) : STANDS.contains(stands) ? stands : this.mood(key).equals("hard") ? "ease" : "listen");
			}
		}

		this.told = tag;
		this.session.cue("talk", tag);
	}

	/** Whom a line without a speaker tells about: the first in it who does something ({@code <<does dax ...>>}), if they are near enough to be seen. */
	private @Nullable Actor about(Script.Say say) {
		for (Script.Command command : say.commands()) {
			if (command.word().equals("does") || command.word().equals("see")) {
				Actor actor = this.who(command.arg(0));

				if (actor != null && !actor.hidden && actor.place.equals(this.session.place()) && actor.distance(this.session.pos()) <= REACH + 12.0
						&& (!actor.place.equals(Where.PLANET) || com.phiro.sabercraft.voyage.fight.Senses.sees(this.session, actor.pos().add(0.0, 1.4 * actor.scale, 0.0)))) {
					return actor;
				}
			}
		}

		return null;
	}

	/** The player uses something or speaks to somebody, so they do not see that a conversation is open: the line is told once more. */
	void remind() {
		if (this.told != null && !this.over) {
			this.session.cue("talk", this.told);
		}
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
				if (actor.show != null) {
					actor.show.end(this.session, actor);
				}

				if (actor.act.startsWith("talk") || actor.act.equals("listen") || STANDS.contains(actor.act) && (this.work.containsKey(key) || actor.act.equals("ease") && this.mood(key).equals("hard")) || this.gestures.contains(key)) {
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
