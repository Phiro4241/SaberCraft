package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.story.StoryDifficulty;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Brain;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Lamps;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Residents;
import com.phiro.sabercraft.voyage.Skies;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.Wildlife;
import com.phiro.sabercraft.voyage.fight.Battle;
import com.phiro.sabercraft.voyage.fight.Healing;
import com.phiro.sabercraft.voyage.quest.Side;

/** Phase 34: what every stage of that night has in common: the hour, the fog, the lamps, the bell, those who run, help after failures. */
final class Night {
	/** How high the fog stands: at the edge of the quay, knee-deep in the streets, to the chest. */
	static final float EDGE = 1.33F;
	static final float KNEE = 1.40F;
	static final float CHEST = 1.44F;
	private static final Vec3 BELL = Where.of("town.tower.bell").at();
	/** Where one is pulled out again who fell off the edge of the quay. */
	private static final List<Where> OUT = List.of(Where.map(316.0, 86.0, 273.4, 90.0F), Where.map(308.0, 86.0, 262.8, 90.0F), Where.map(301.6, 86.0, 238.6, 90.0F));

	/** Where all of them run who have no other place: the cellar of the cantina; its door, and out of sight behind it. */
	static final Where SHELTER = Where.map(291.5, 86.0, 271.6, 0.0F);
	static final Where WITHIN = Where.map(292.3, 86.0, 276.1, 0.0F);

	/** What only one stage knows: the next one begins without it (they use the same names). */
	static final String PASSING = "tmp.m8.";

	private Night() {
	}

	/** A stage of the night: nobody else about, no journeys, the clock stands. (A clear sky: the dust of a storm is seen from above the fog only, and one goes through its top all the time.) */
	static Quest.Stage at(Quest quest, String id, double hour, float tide) {
		return quest.stage(id).held().empty().hour(hour, true).tide(tide).weather(0.0F).enter(s -> set(s, tide)).tick(Moorings::swim).tick(Night::fell).tick(Night::over);
	}

	private static void set(VoyageSession s, float tide) {
		s.forget(PASSING);
		s.set("has.lamp");
		s.tideFree();
		Vehicles.off(s);
		Skies.quiet(s, true);
		Wildlife.quiet(s, true);
		Residents.quiet(s, true);
		s.show("town.barricades", s.has("c2.barricades"));
		s.showNow("upper.gate.shut", !s.has("c2.gate") && !s.has("m8.gate.late"));

		if (s.restored()) {
			s.tideNow();
			int failed = s.add("help.m8." + stage(s), 1);

			if (failed >= 2) {
				s.set("tmp.m8.help");
			}

			Lamps.fill(s, 1.0F);

			// (Whoever begins again does not begin with empty pockets.)
			if (s.count("bacta") < 1) {
				s.count("bacta", 1);
			}
		}

		// (What the stage before took away, as it was in the afternoon.)
		s.after(1, () -> {
			if (s.has("c2.nets") && s.actor("m8.net") == null) {
				Nets.hang(s, 1.0F);
			}

			if (s.has("c2.boats") && s.actor("m8.boat.0") == null) {
				Moorings.lie(s);
			}
		});
	}

	/** Over the edge, down in the basin, under the fog: hands get hold of one. */
	private static void fell(VoyageSession s) {
		Vec3 at = s.pos();

		if (at.x < 300.0 || at.y > 83.5 || s.has("tmp.m8.fell")) {
			if (s.count("tmp.m8.under") > 0) {
				s.count("tmp.m8.under", 0);
			}

			return;
		}

		if (at.y > 74.9) {
			// Caught in the timbers under the quay, or on some ledge with no way up: not for long either. (The slipway one can walk, and north of the quay lies the jetty.)
			if (s.every("m8.under", 20) && at.z > 244.0 && Math.abs(at.z - 279.5) > 7.5) {
				s.add("tmp.m8.under", 1);
			}

			if (s.count("tmp.m8.under") < 4) {
				return;
			}
		}

		s.set("tmp.m8.fell");
		s.fade(6, 8, 12, "m8.fell");
		s.after(9, () -> {
			Where near = OUT.get(0);

			for (Where out : OUT) {
				near = out.at().distanceToSqr(at) < near.at().distanceToSqr(at) ? out : near;
			}

			s.tp(near);
			s.unset("tmp.m8.fell");
		});
	}

	/**
	 * Whoever of them goes over the edge of the quay does not come back up: they are out of it (else one
	 * would wait up here for ever for something that swims about down there). Only the great one climbs up again.
	 */
	private static void over(VoyageSession s) {
		if (!s.every("m8.over", 20)) {
			return;
		}

		for (Actor actor : List.copyOf(s.actors())) {
			if (actor.side != Actor.Side.ENEMY && actor.side != Actor.Side.WILD || !actor.key.startsWith("m8.") || actor.down() || actor.safe || actor.hidden) {
				continue;
			}

			boolean great = actor.key.equals("m8.crab");
			// (North of the quay a jetty lies lower than the streets: there only the bottom counts.)
			boolean deep = actor.x > 300.0 && actor.y < (great || actor.z < 244.0 ? 76.0 : 83.5);
			actor.remember("over", deep ? actor.memory("over") + 1.0 : 0.0);

			if (actor.memory("over") < 3.0) {
				continue;
			}

			if (great) {
				actor.at(Where.of("town.slip.middle").facing(90.0F));
				continue;
			}

			Fights.hit(s, actor, new Brain.Hit(Brain.Kind.FALL, 999.0F, actor.pos().add(0.0, 3.0, 0.0), true));

			if (s.has("m8.over") || !s.near(actor.pos(), 40.0)) {
				continue;
			}

			s.set("m8.over");
			s.after(16, () -> s.bark(s.actor("m8.d1") == null ? "marl" : "m8.d1", "m8.over"));
		}
	}

	static String stage(VoyageSession s) {
		Quest.Stage stage = s.stage(Afternoon.ID);
		return stage == null ? "" : stage.id;
	}

	/** Whether it has gone wrong twice here: everything a little easier then. */
	static boolean help(VoyageSession s) {
		return s.has("tmp.m8.help");
	}

	/** How many of them, by the difficulty and what went wrong. */
	static int many(VoyageSession s, int normal) {
		int more = s.difficulty() == StoryDifficulty.EASY ? -1 : s.difficulty() == StoryDifficulty.HARD ? 1 : 0;
		return Math.max(1, normal + (normal >= 3 ? more : 0) - (help(s) ? 1 : 0));
	}

	/** The same for {@link Fights#wave}, which counts the difficulty in by itself. */
	static int wave(VoyageSession s, int normal) {
		return Math.max(1, normal - (help(s) ? 1 : 0));
	}

	// --- The bell ------------------------------------------------------------------------------------------------------

	/** So many strokes: one the quay, two the market, three the tower. */
	static void bell(VoyageSession s, int strokes) {
		for (int i = 0; i < strokes; i++) {
			s.after(1 + i * 30, () -> s.sound("voyage.bell", BELL, 6.0F, 1.0F));
		}
	}

	// --- The lamps -----------------------------------------------------------------------------------------------------

	/** Every lamp of the streets burns, or none does. */
	static void lamps(VoyageSession s, boolean burn) {
		s.showNow("town.lamps.out", !burn);

		for (int i = 1; i <= Town.LAMPS; i++) {
			Lamps.put(s, Town.lamp(i), burn);
		}
	}

	/** Whether the place lies in a light that keeps them off. */
	static boolean light(VoyageSession s, Vec3 at) {
		return Lamps.safe(s, at) || com.phiro.sabercraft.voyage.Force.shines(s, at);
	}

	// --- People ----------------------------------------------------------------------------------------------------------

	/** Somebody who stands at their post and fights when it comes to it: nobody dies of it, they go down and are carried off. */
	static Actor defender(VoyageSession s, String key, String look, String kind, String held, Where where) {
		Actor actor = s.actor(key);

		if (actor == null || actor.down()) {
			actor = look.isEmpty() ? s.cast(key, where) : s.cast(key, look, where);
		} else {
			actor.at(where);
		}

		actor.talks = false;
		Fights.ally(s, key, kind, where);
		actor.hold(held);
		actor.health(help(s) ? 90.0F : 60.0F);
		Fights.then(actor, x -> hurt(x, key));
		return actor;
	}

	/** One of the crew at their post: there at once if they were somewhere out of sight, else they walk. */
	static void posted(VoyageSession s, String key, Where where) {
		Actor actor = s.actor(key);
		// (Whoever looks at that post does not see them turn up out of nothing: they come from where the player has been.)
		Vec3 from = s.restored() || !Battle.watched(s, where.at()) ? null : Companions.step(s);
		Where begins = from == null ? where : new Where(where.place(), from, Where.look(from, where.at()));

		if (actor == null && from != null) {
			s.cast(key, begins);
		} else if (actor != null && actor.distance(where.at()) > 9.0 && !s.near(actor.pos(), 15.0)) {
			actor.stop();
			actor.at(begins);
		}

		Companions.stay(s, key, where);
	}

	/**
	 * A word from the doctor, and a vial with it: she has her hands free for that, if she has beds. (The
	 * first word comes in any case, the others only when there is something to fill up.)
	 */
	static void vial(VoyageSession s, int word, int wait) {
		if (!s.has("c2.infirmary") || s.restored()) {
			return;
		}

		s.after(wait, () -> {
			int most = Healing.most(s);

			if (s.count("bacta") < most || word == 1) {
				s.count("bacta", Math.max(most, s.count("bacta")));
				s.sound("voyage.ui_item", null, 0.7F, 1.0F);
				s.radio("ansa", "m8.vial." + word);
			}
		});
	}

	/** Somebody was hurt: a number for the infirmary, a word, and hands that carry them off. */
	static void hurt(VoyageSession s, String key) {
		// (With twenty beds and three colours it goes quickly.)
		boolean beds = s.has("c2.infirmary");
		s.add("m8.hurt", 1);
		s.after(30, () -> s.call(key, "~m8.hurt"));
		s.after(beds ? 80 : 160, () -> carried(s, key, beds, 6));
	}

	/** Somebody comes for them from where the player does not look, takes them up and carries them to the doctor; if there is no such place just now, a moment later. */
	private static void carried(VoyageSession s, String key, boolean beds, int again) {
		Actor actor = s.actor(key);

		if (actor == null || !actor.down()) {
			return;
		}

		Where beside = new Where(Where.PLANET, actor.pos().add(1.2, 0.0, 0.4), 0.0F);
		Where from = Side.unseen(s, beside, actor.pos());

		if (from == beside && again > 0 && Battle.watched(s, beside.at())) {
			s.after(30, () -> carried(s, key, beds, again - 1));
			return;
		}

		Actor bearer = Town.thing(s, "m8.bearer." + key, "docker:" + (s.count("m8.hurt") % 7 + 1), from);
		Runnable takes = () -> {
			bearer.act("hug");

			if (beds) {
				s.bark(bearer.key, "m8.ribbon");
			}

			s.after(50, () -> {
				s.dismiss(key);
				s.walk(bearer, Where.of("town.medic"), 3.0, () -> s.gone(bearer.key));
			});
		};

		if (from == beside) {
			takes.run();
		} else {
			s.walk(bearer, beside, 4.6, takes);
		}
	}

	/** People run past, one after the other, with what they could carry, and are gone at the end of their way. */
	static void run(VoyageSession s, String group, List<String> looks, List<Where> way, int apart) {
		String[] loads = {"basket", "", "doll", "bucket", "", "sack", "lantern", ""};

		for (int i = 0; i < looks.size(); i++) {
			int number = i;
			s.after(1 + i * apart, () -> {
				Actor one = Town.thing(s, group + "." + number, looks.get(number), way.get(0));
				one.hold(loads[Math.floorMod(number * 3 + looks.size(), loads.length)]);
				Exodus.go(s, one, way.subList(1, way.size()), 4.2 + number * 7 % 5 * 0.12);
			});
		}
	}

	/** Everyone who still fights lets go of it. */
	static void rest(VoyageSession s) {
		for (Actor actor : List.copyOf(s.actors())) {
			if (actor.quest.equals(Afternoon.ID) && actor.side == Actor.Side.FRIEND && !actor.down()) {
				Fights.rest(s, actor);
			}
		}
	}
}
