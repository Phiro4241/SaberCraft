package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Cond;
import com.phiro.sabercraft.voyage.Quests;
import com.phiro.sabercraft.voyage.Script;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: what someone has to say when one speaks to them and no quest needs them. Everything
 * stands in the script ({@code res_*.txt}); a conversation says itself whose it is and when:
 *
 * <pre>
 * == r.sefa.after3
 * [done:m3, !done:m4] &lt;&lt;about sefa 5&gt;&gt;
 * sefa: ...
 * </pre>
 *
 * The first number is its weight: of all that fit and were not said yet the heaviest comes first
 * (9 first meeting and offers of work, 5 after a mission, 3 small talk that waits its turn).
 * {@code with:bexa}: only while that one stands by, who then takes part. What tells where they are
 * or how they sit is only said there: {@code at:town.quay,falcon:hold.table} (places of their day
 * that begin so), {@code sits}, {@code lies} (in bed and awake: else one lets them sleep). Each is held once, but one
 * with {@code quest:s1} (an offer of work) comes again until that quest is begun. When
 * nothing is new: {@code == r.<who>.menu}, else a line of the pool {@code == ~r.<who>}.
 */
final class Talks {
	/** Between two conversations of the light kind with one person. */
	private static final int PAUSE = 1500;
	/** Before an offer is made again that was not taken. */
	private static final int OFFER = 3000;

	private record About(String id, int weight, @Nullable String with, @Nullable String quest, boolean keeps, List<String> at, boolean sits, boolean lies, Cond when) {
		/** Whether they are where it tells of, and as it tells. */
		boolean fits(@Nullable Soul soul) {
			if (soul == null) {
				return this.at.isEmpty() && !this.sits && !this.lies;
			}

			if (soul.a.pose == Actor.Pose.LIE != this.lies || this.lies && soul.a.act.equals("sleep") || this.sits && soul.a.pose != Actor.Pose.SIT && soul.a.pose != Actor.Pose.GROUND) {
				return false;
			}

			Place there = soul.walker.at();
			return this.at.isEmpty() || there != null && !soul.walker.busy() && this.at.stream().anyMatch(there.name()::startsWith);
		}
	}

	private static volatile @Nullable Map<String, List<About>> all;

	private Talks() {
	}

	private static Map<String, List<About>> all() {
		Map<String, List<About>> map = all;

		if (map == null) {
			map = new HashMap<>();

			for (Script.Talk talk : Script.talks().values()) {
				if (!talk.steps().isEmpty() && talk.steps().getFirst() instanceof Script.Do head && head.commands().getFirst().word().equals("about")) {
					Script.Command c = head.commands().getFirst();
					String with = null;
					String quest = null;
					boolean keeps = false;
					List<String> at = List.of();
					boolean sits = false;
					boolean lies = false;

					for (int i = 2; i < 6; i++) {
						sits |= c.arg(i).equals("sits");
						lies |= c.arg(i).equals("lies");

						if (c.arg(i).startsWith("at:")) {
							at = List.of(c.arg(i).substring(3).split(","));
						}

						if (c.arg(i).startsWith("quest:")) {
							quest = c.arg(i).substring(6);
							keeps = true;
						}

						if (c.arg(i).startsWith("with:")) {
							with = c.arg(i).substring(5);
						}
					}

					map.computeIfAbsent(c.arg(0), unused -> new ArrayList<>()).add(new About(talk.id(), c.arg(1).isEmpty() ? 3 : Integer.parseInt(c.arg(1)), with, quest, keeps, at, sits, lies, head.when()));
				}
			}

			map.values().forEach(list -> list.sort(java.util.Comparator.comparingInt((About about) -> -about.weight)));
			all = map;
		}

		return map;
	}

	/** Everything there is of a person's own (for the tests). */
	static List<String> of(String who) {
		return all().getOrDefault(who, List.of()).stream().map(About::id).toList();
	}

	static java.util.Set<String> people() {
		return all().keySet();
	}

	private static @Nullable About next(VoyageSession s, Life life, String who) {
		for (About about : all().getOrDefault(who, List.of())) {
			if (s.has("said." + about.id) || !about.when.test(s)) {
				continue;
			}

			if (about.quest != null && (Quests.get(about.quest) == null || s.active(about.quest) || s.done(about.quest))) {
				continue;
			}

			if (about.keeps && s.actor(who) instanceof Actor asked && asked.memory("offered") > 0.0 && s.time() - asked.memory("offered") < OFFER) {
				continue;
			}

			if (!about.fits(life.soul(who))) {
				continue;
			}

			if (about.with != null) {
				Actor other = s.actor(about.with);
				Actor actor = s.actor(who);

				if (other == null || actor == null || !other.place.equals(actor.place) || other.distance(actor.pos()) > 7.0 || !other.quest.isEmpty()) {
					continue;
				}
			}

			return about;
		}

		return null;
	}

	/** Whether someone has something of weight to say (they are seen to look for the player's eye). */
	static boolean wants(VoyageSession s, Life life, String who) {
		About about = next(s, life, who);
		return about != null && about.weight >= 5;
	}

	/** Whether {@link #talk} would bring an answer (the same questions in the same order; nothing happens). */
	static boolean speaks(VoyageSession s, Life life, Actor actor) {
		Soul soul = life.soul(actor.key);

		if (soul == null || soul.lent) {
			return false;
		}

		if (soul.kept && soul.mood == Soul.Mood.NONE && Happenings.of(s).takes(soul)) {
			return life.chatter.words(s, soul, "say");
		}

		if (actor.pose == Actor.Pose.LIE && (!soul.named || next(s, life, soul.key) == null)) {
			return life.chatter.words(s, soul, "asleep");
		}

		if (life.minds.afraid(s, soul)) {
			return life.chatter.words(s, soul, soul.child() ? "react.flee.child" : "react.flee");
		}

		if (!soul.named) {
			return life.chatter.words(s, soul, "say");
		}

		About about = next(s, life, soul.key);
		return about != null && (about.weight >= 5 || s.time() - (int) actor.memory("talked") > PAUSE || actor.memory("talked") <= 0.0) || Script.talk("r." + soul.key + ".menu") != null
				|| life.chatter.words(s, soul, "r");
	}

	/** Speaks to someone. False: they are not ours to speak for. */
	static boolean talk(VoyageSession s, Life life, Actor actor) {
		Soul soul = life.soul(actor.key);
		int now = s.time();

		if (soul == null || soul.lent) {
			return false;
		}

		if (life.chatter.on()) {
			life.chatter.stop(s, soul);
		}

		if (soul.kept && soul.mood == Soul.Mood.NONE && Happenings.of(s).talk(soul)) {
			return true;
		}

		if (actor.pose == Actor.Pose.LIE && (!soul.named || next(s, life, soul.key) == null)) {
			if (s.every("life.asleep", 60)) {
				life.chatter.say(s, soul, "asleep");
			}

			return true;
		}

		if (life.minds.afraid(s, soul)) {
			// (One cry, not another one for every press of the key.)
			if (now - soul.spoke > 60) {
				soul.spoke = now;
				life.chatter.say(s, soul, soul.child() ? "react.flee.child" : "react.flee");
			}

			return true;
		}

		life.minds.calms(s, soul);

		if (!soul.named) {
			if (now - soul.spoke > 30) {
				halt(soul, now + 90);
				soul.face(s.pos(), 180.0F);
				life.chatter.say(s, soul, "say");

				if (!soul.soldier() && !soul.droid() && soul.a.pose == Actor.Pose.STAND) {
					soul.act(new Stop.Acted("talk", soul.a.held));
				}
			}

			return true;
		}

		About about = next(s, life, soul.key);

		if (about != null && (about.weight >= 5 || now - (int) actor.memory("talked") > PAUSE || actor.memory("talked") <= 0.0)) {
			if (about.keeps) {
				actor.remember("offered", s.time());
			} else {
				s.set("said." + about.id);
			}

			halt(soul, now + 60);

			if (about.with != null) {
				Soul other = life.soul(about.with);

				if (other != null) {
					halt(other, now + 60);
				}

				s.talk(about.id, () -> after(s, soul), soul.key, about.with);
			} else {
				s.talk(about.id, () -> after(s, soul), soul.key);
			}

			return true;
		}

		if (Script.talk("r." + soul.key + ".menu") != null) {
			halt(soul, now + 60);
			s.talk("r." + soul.key + ".menu", () -> after(s, soul), soul.key);
			return true;
		}

		if (now - soul.spoke > 30) {
			halt(soul, now + 80);
			soul.a.lookAt(s.eye(), 90.0F, soul.a.pose == Actor.Pose.STAND);
			life.chatter.say(s, soul, "r");
		}

		return true;
	}

	private static void after(VoyageSession s, Soul soul) {
		soul.a.remember("talked", s.time());
		soul.held = s.time() + 25;
		soul.spoke = s.time();
		soul.walker.turnBack();
	}

	/** Stands still for the talk; afterwards it goes on where it was going. */
	static void halt(Soul soul, int until) {
		if (soul.walker.busy()) {
			soul.walker.elsewhere();
			soul.a.stop();
			soul.now = null;
			soul.next = Math.max(0, soul.next - 1);
		}

		soul.held = Math.max(soul.held, until);
	}
}
