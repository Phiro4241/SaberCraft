package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Lamps;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Battle;
import com.phiro.sabercraft.voyage.fight.Jaw;

/**
 * Phase 34: somebody in the fog with the creatures after them. They call; whoever drives the
 * creatures off (or brings light) saves them, and they run home. Left alone too long they go down
 * and are carried to the infirmary: nobody dies of it, but it is counted.
 */
final class Plea {
	/** Whose voice, what they hold, where they stand, where they run to, how many are after them and from where. */
	record Case(String id, String look, String held, Where at, Where home, int jaws, Where from) {
		String key() {
			return "m8.plea." + this.id;
		}
	}

	/** Ticks somebody can be hunted for without either end. */
	private static final int LONG = 2400;

	private Plea() {
	}

	/** They crouch there already before anything comes for them, so that nobody appears before the player's eyes. */
	static void waits(VoyageSession s, Case plea) {
		if (s.actor(plea.key()) != null || s.has("tmp." + plea.key()) || s.has("m8.saved." + plea.id) || s.has("m8.lost." + plea.id) || Battle.watched(s, plea.at.at())) {
			return;
		}

		Actor who = s.cast(plea.key(), plea.look, plea.at);
		who.talks = false;
		who.safe = true;
		who.hold(plea.held);
		who.act("cower");
	}

	static void begin(VoyageSession s, Case plea) {
		String done = "m8.saved." + plea.id;

		if (s.has(done) || s.has("m8.lost." + plea.id) || s.has("tmp." + plea.key())) {
			return;
		}

		s.set("tmp." + plea.key());
		Actor who = s.actor(plea.key()) instanceof Actor there ? there : s.cast(plea.key(), plea.look, plea.at);
		who.talks = false;
		who.side = Actor.Side.FRIEND;
		who.safe = false;
		who.health(Night.help(s) ? 120.0F : switch (s.difficulty()) {
			case EASY -> 90.0F;
			case NORMAL -> 62.0F;
			case HARD -> 46.0F;
		});
		who.hold(plea.held);
		who.act(plea.held.isEmpty() ? "cower" : "sweep");
		List<Actor> jaws = Fights.pack(s, plea.key() + ".jaws", "fogjaw", plea.jaws, plea.from);

		for (Actor jaw : jaws) {
			Fights.prey(jaw, who);
		}

		s.after(6, () -> s.overhear(who.key, "m8.call." + plea.id));
	}

	/** Every tick while it goes on. */
	static void tick(VoyageSession s, Case plea) {
		if (!s.has("tmp." + plea.key()) || s.has("m8.saved." + plea.id) || s.has("m8.lost." + plea.id)) {
			return;
		}

		Actor who = s.actor(plea.key());

		if (who == null) {
			return;
		}

		if (who.down()) {
			s.set("m8.lost." + plea.id);
			Night.hurt(s, plea.key());
			return;
		}

		if (s.every(plea.key() + ".calls", 150) && s.count("tmp.called." + plea.id) < 3 && s.add("tmp.called." + plea.id, 1) > 1) {
			s.overhear(who.key, "m8.call." + plea.id + ".2");
		}

		if (s.every(plea.key() + ".back", 30)) {
			// (Whoever is chased off by a stroke comes back as soon as nobody stands in between.)
			for (Actor jaw : s.around(who.pos(), 30.0)) {
				if (jaw.key.startsWith(plea.key() + ".jaws") && !jaw.down() && jaw.brain instanceof Jaw brain && brain.prey() == null
						&& (!s.near(jaw.pos(), 11.0) || Math.abs(s.pos().y - jaw.y) > 3.0)) {
					Fights.prey(jaw, who);
				}
			}
		}

		// Hunted: one of them is at him or on its way. About: some are left, but they have turned to the player.
		boolean hunted = false;
		boolean about = false;

		if (!Lamps.safe(s, who.pos())) {
			for (Actor other : s.around(who.pos(), 11.0)) {
				if (other.key.startsWith(plea.key() + ".jaws") && !other.down() && other.side == Actor.Side.WILD) {
					about = true;
					hunted |= !(other.brain instanceof Jaw jaw) || jaw.prey() == who || other.distance(who.pos()) < 5.0;
				}
			}
		}

		// (Whoever has held out as long as that has got through: they lose their taste for it.)
		if (hunted && s.add("tmp.hunted." + plea.id, 1) < LONG) {
			s.count("tmp.calm." + plea.id, 0);
		} else if (s.add("tmp.calm." + plea.id, about ? 1 : 4) > 104) {
			saved(s, plea, who);
		}
	}

	private static void saved(VoyageSession s, Case plea, Actor who) {
		s.set("m8.saved." + plea.id);
		s.add("m8.saved", 1);
		who.safe = true;
		who.side = Actor.Side.NEUTRAL;
		who.pose(Actor.Pose.STAND).act("");
		who.lookAt(s.eye(), 60.0F, true);
		s.bark(who.key, "m8.thanks." + plea.id);
		s.after(44, () -> s.walk(who, plea.home, 4.4, () -> s.gone(who.key)));

		for (Actor other : List.copyOf(s.actors())) {
			if (other.key.startsWith(plea.key() + ".jaws") && !other.down()) {
				Fights.prey(other, null);
			}
		}
	}
}
