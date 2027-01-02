package com.phiro.sabercraft.voyage.quest.m9;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: who stands guard in the station while all is calm, and what the house does once somebody has
 * called: red lamps, more of them, and more of them later on as well. Only the officer calls; whoever sees
 * to that one first (or passes unseen) keeps the house asleep.
 */
final class Sentries {
	/** The house has been woken before its time. */
	static final String WOKEN = "m9.woken";
	private static final String HOUSE = "house";
	private static final String NORTH = "north";
	/** So near one hears what they say to each other, and sees them oneself. */
	private static final double HEARD = 19.0;

	private Sentries() {
	}

	private static final class State {
		int talks;
		boolean told;
		boolean fights;
		int over = -1;
		/** What the people of the house were at when it began. */
		final Map<String, String> work = new HashMap<>();
	}

	/**
	 * One of them at what they do there: from one stage to the next they go on from where they are. Whoever was beaten in an earlier stage stays so, also when this
	 * one begins again after a defeat; whoever was beaten in this one is there again then.
	 */
	private static void post(VoyageSession s, String key, String kind, String group, Where at, Consumer<Actor> duty) {
		String down = "m9.down." + key;
		String gone = "m9.gone." + key;
		Actor before = s.restored() ? null : s.actor(key);

		if (!s.restored() && s.has(down)) {
			s.set(gone);
		}

		if (s.has(gone)) {
			return;
		}

		s.unset(down);
		Actor man = Fights.group(Fights.foe(s, key, kind, before == null || before.hidden ? at : before.where()), group);
		Fights.then(man, x -> x.set(down));
		duty.accept(Fights.post(man, at));
	}

	/** Before the ward and in the ring round the reactor. */
	static void house(VoyageSession s) {
		boolean south = List.of("kestrel", "tamsin").contains(Dusk.mate(s));
		String near = south ? "dusk.patrol.b.3" : "dusk.patrol.b.2";
		post(s, "house.door", "storm", HOUSE, Where.map(638.9, 140.0, 64.2, -90.0F), man -> { });
		// (He gives his orders at the door first, then he goes round.)
		post(s, "house.officer", "officer", HOUSE, Where.map(641.3, 140.0, 65.4, 65.0F), man -> Fights.patrol(man, List.of(Where.map(641.3, 140.0, 65.4, 65.0F), Where.of("dusk.patrol.b.2"), Where.of("dusk.patrol.b.1"),
				Where.of("dusk.patrol.b.4"), Where.of("dusk.patrol.b.3"))));
		post(s, "house.round", "storm", HOUSE, Where.of(near), man -> Fights.patrol(man, south ? new String[] {"dusk.patrol.b.3", "dusk.patrol.b.4", "dusk.patrol.b.1", "dusk.patrol.b.2"}
				: new String[] {"dusk.patrol.b.2", "dusk.patrol.b.1", "dusk.patrol.b.4", "dusk.patrol.b.3"}));
	}

	/** Before the archive and on the way to it. */
	static void north(VoyageSession s) {
		post(s, "north.door", "storm", NORTH, Where.map(656.4, 140.0, 27.8, 0.0F), man -> { });
		post(s, "north.round", "storm", NORTH, Where.of("dusk.patrol.c.4"), man -> Fights.patrol(man, "dusk.patrol.c.4", "dusk.patrol.c.3"));

		if (s.has(WOKEN)) {
			post(s, "north.staff", "shock", NORTH, Where.map(657.6, 140.0, 31.0, 0.0F), man -> { });
		}
	}

	/** Red lamps all over the house: they come down into the ring from both sides, more of them if they had been woken before. */
	static void red(VoyageSession s) {
		Fights.wave(s, "ring", "storm", 2, List.of(Where.of("dusk.lobby.desk"), Where.of("dusk.hall.5"), Where.of("dusk.lobby.seat")));

		if (s.has(WOKEN)) {
			Fights.wave(s, "ring", "shock", 1, List.of(Where.of("dusk.hall.5"), Where.of("dusk.lobby.desk")));
		}
	}

	/** Those who are still about when nobody has any more to do with them. */
	static void leave(VoyageSession s) {
		for (Actor actor : List.copyOf(s.actors())) {
			if (actor.side == Actor.Side.ENEMY && !actor.down() && (actor.key.startsWith("house") || actor.key.startsWith("north") || actor.key.startsWith("ring"))) {
				s.dismiss(actor.key);
			}
		}
	}

	/** There is fighting in the house: nobody has time for a talk. */
	static boolean roused(VoyageSession s) {
		return Fights.alarm(s, HOUSE) && !Fights.cleared(s, HOUSE) || Fights.alarm(s, NORTH) && !Fights.cleared(s, NORTH);
	}

	static void tick(VoyageSession s) {
		State state = s.data(State.class, State::new);
		boolean roused = roused(s);
		talk(s, state, roused);

		// Whoever came along keeps quiet as long as the player does, and helps as soon as it is no longer quiet.
		if (roused != state.fights && (roused || !s.threatened())) {
			state.fights = roused;
			Companions.fights(s, Dusk.mate(s), roused);
			hide(s, state, roused);
		}

		if ((s.has("tmp.called." + HOUSE) || s.has("tmp.called." + NORTH)) && !s.has("tmp.m9.called")) {
			s.set("tmp.m9.called");
			s.set(WOKEN);
			Dusk.alarm(s);
			s.sound("story.siren");
			s.after(24, () -> Dusk.voice(s, "woken"));
			String group = Fights.alarm(s, NORTH) ? NORTH : HOUSE;
			List<Where> from = List.of(Where.of("dusk.lobby.desk"), Where.of("dusk.hall.5"), Where.of("dusk.hall.4"), Where.of("dusk.lobby.seat"));
			s.after(50, () -> {
				Fights.wave(s, group, "storm", 2, from);
				Fights.wave(s, group, "shock", 1, from);
			});
		}

		// All of them beaten: it is quiet again, and somebody asks what has become of them.
		if (s.has("tmp.m9.called") && state.over < 0 && s.age() > 100 && !roused && !s.threatened()) {
			state.over = s.age();
			s.after(60, () -> {
				s.showNow("dusk.alarm", false);
				Dusk.voice(s, "quiet");
			});
		}
	}

	/** Whoever works here ducks as long as there is shooting. */
	private static void hide(VoyageSession s, State state, boolean roused) {
		for (String key : List.of("nurse", "helper", "rounds", "lab")) {
			Actor one = s.actor(key);

			if (one == null) {
				continue;
			}

			if (roused) {
				if (!one.act.equals("cower")) {
					state.work.put(key, one.act);
				}

				one.act("cower");
			} else if (state.work.containsKey(key)) {
				one.act(state.work.remove(key));
			}
		}
	}

	/** What they say to each other while they feel safe; and what whoever came along says about them. */
	private static void talk(VoyageSession s, State state, boolean roused) {
		Actor door = s.actor("house.door");
		Actor officer = s.actor("house.officer");

		if (roused || s.talking() || s.age() < 30) {
			return;
		}

		if (!state.told && s.at("m9.ward")) {
			for (Actor one : s.actors()) {
				if (one.key.startsWith("house") && !one.down() && s.near(one.pos(), HEARD) && com.phiro.sabercraft.voyage.fight.Senses.sees(s, one.eye())) {
					state.told = true;
					s.after(10, () -> Dusk.say(s, "watch"));
					break;
				}
			}
		}

		if (door == null || officer == null || door.down() || officer.down() || state.talks >= 3 || !s.near(door.pos(), HEARD) || officer.distance(door.pos()) > 5.0 || !s.every("tmp.m9.orders", 96)) {
			return;
		}

		state.talks++;
		s.bark(state.talks == 2 ? "house.door" : "house.officer", "m9.watch." + state.talks);
	}
}
