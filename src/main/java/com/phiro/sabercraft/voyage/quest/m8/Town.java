package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;
import java.util.Set;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Lamps;
import com.phiro.sabercraft.voyage.People;
import com.phiro.sabercraft.voyage.Residents;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Battle;

/** Phase 34: what the eighth mission does with the town: what has been built by now, people carrying, places on the ground. */
final class Town {
	/** The lamps of the streets that play a part. */
	static final int LAMPS = 6;

	private Town() {
	}

	/**
	 * Everyone and everything of the mission is given back, besides these. (Whoever lies beaten and whatever lies
	 * about before the player's eyes stays there until the next time: nothing vanishes while one looks at it.)
	 */
	static void clear(VoyageSession s, String... keep) {
		Set<String> kept = Set.of(keep);
		boolean seen = !s.restored() && !s.filming() && !s.blind();

		for (Actor actor : List.copyOf(s.actors())) {
			if (!actor.quest.equals(Afternoon.ID) || kept.contains(actor.key)) {
				continue;
			}

			boolean lies = actor.down() && actor.memory("fell") > 0.0 || actor.look.startsWith("prop:") && actor.track() == null;

			if (!seen || !Battle.watched(s, actor.pos())) {
				s.dismiss(actor.key);
			} else if (!lies) {
				if (actor.key.startsWith("m8.") && People.known(actor.look) && actor.side != Actor.Side.ENEMY && !actor.down() && actor.pose != Actor.Pose.RIDE && actor.track() == null) {
					// (Whoever is still on their feet goes on foot.)
					Fights.calm(actor);
					actor.safe = true;
					actor.talk = "";
					actor.talks = false;
					actor.pose(Actor.Pose.STAND).act("");
					leaves(s, actor, s.pos(), 13.0, 3.6, 3);
				} else {
					s.dismiss(actor.key);
				}
			}
		}

		if (s.blind() || s.restored()) {
			// (Whoever is not needed any more is at home, and does not first walk through the middle of what comes now.)
			Residents.settle(s);
		}
	}

	/** Away from there, and on until nobody sees them any more: only then are they gone. */
	static void leaves(VoyageSession s, Actor actor, Vec3 from, double far, double speed, int more) {
		s.walk(actor, away(s, actor.pos(), from, far), speed, () -> {
			if (more > 0 && Battle.watched(s, actor.pos())) {
				leaves(s, actor, from, 9.0, speed, more - 1);
			} else if (s.actor(actor.key) == actor) {
				s.dismiss(actor.key);
			}
		});
	}

	/** A place on the ground so far away from a point, about in that direction of the player's look, or none. */
	static @Nullable Where near(VoyageSession s, Vec3 at, double far, float turn) {
		Ways ways = s.ways(Where.PLANET);
		float yaw = s.player().getYRot();

		for (float more : new float[] {0.0F, 25.0F, -25.0F, 50.0F, -50.0F, 80.0F}) {
			double angle = Math.toRadians(yaw + turn + more);
			double x = at.x - Math.sin(angle) * far;
			double z = at.z + Math.cos(angle) * far;

			if (!ways.loaded(x, z)) {
				continue;
			}

			double floor = ways.floor(x, at.y + 0.5, z, 2.5);

			if (!Double.isNaN(floor) && Math.abs(floor - at.y) < 2.6 && ways.find(new Vec3(x, floor, z), at, 1600) != null) {
				return Where.map(x, floor, z, Where.look(new Vec3(x, floor, z), at));
			}
		}

		return null;
	}

	/** A place on the ground as far as that away from a point (or a little less, a little to the side), with a way there; else where they stand. */
	static Where away(VoyageSession s, Vec3 at, Vec3 from, double far) {
		Ways ways = s.ways(Where.PLANET);
		double out = Math.atan2(at.z - from.z, at.x - from.x);

		for (double share : new double[] {1.0, 0.7, 0.45}) {
			for (int more : new int[] {0, 25, -25, 50, -50, 80, -80}) {
				double angle = out + Math.toRadians(more);
				double x = at.x + Math.cos(angle) * far * share;
				double z = at.z + Math.sin(angle) * far * share;

				if (!ways.loaded(x, z)) {
					continue;
				}

				double floor = ways.floor(x, at.y + 0.5, z, 2.5);

				if (!Double.isNaN(floor) && ways.find(at, new Vec3(x, floor, z), 900) != null) {
					return Where.map(x, floor, z, Float.NaN);
				}
			}
		}

		return new Where(Where.PLANET, at, Float.NaN);
	}

	/** On the ground there, whatever height was asked for. */
	static Where ground(VoyageSession s, double x, double y, double z, float yaw) {
		double floor = s.ways(Where.PLANET).floor(x, y + 0.3, z, 2.8);
		return Where.map(x, Double.isNaN(floor) ? y : floor, z, yaw);
	}

	/** What the afternoon has changed so far. */
	static void built(VoyageSession s) {
		s.show("town.barricades", s.has("c2.barricades"));

		for (int i = 1; i <= LAMPS; i++) {
			Lamps.put(s, lamp(i), s.has("c2.lamps") || s.has("m8.lamp." + i));
		}

		if (s.has("c2.nets")) {
			Nets.hang(s, 1.0F);
		}

		if (s.has("c2.boats")) {
			Moorings.lie(s);
		}
	}

	static String lamp(int i) {
		return "town.lamp." + i;
	}

	/** Somebody (or something) without a part: not spoken to, looks at nobody. */
	static Actor thing(VoyageSession s, String key, String look, Where where) {
		Actor actor = s.cast(key, look, where);
		actor.attentive = false;
		actor.talks = false;
		return actor;
	}

	/** Goes to and fro between two places with something in the arms, back with empty hands, for as long as the stage lasts. */
	static void carries(VoyageSession s, String key, String look, String load, Where from, Where to, double speed) {
		Actor actor = s.cast(key, look, from);
		actor.attentive = false;
		walks(s, actor, load, from, to, speed);
	}

	private static void walks(VoyageSession s, Actor actor, String load, Where from, Where to, double speed) {
		actor.hold(load);
		s.walk(actor, to, speed, () -> {
			actor.hold("");
			s.after(20 + s.random.nextInt(30), () -> {
				if (s.actor(actor.key) == actor && !actor.down()) {
					s.walk(actor, from, speed * 1.2, () -> s.after(16 + s.random.nextInt(24), () -> {
						if (s.actor(actor.key) == actor && !actor.down()) {
							walks(s, actor, load, from, to, speed);
						}
					}));
				}
			});
		});
	}

	/** Goes along a straight line from one point to another in so many ticks. */
	static Track line(Vec3 from, Vec3 to, int ticks) {
		return Track.from(from.x, from.y, from.z).to(ticks, to.x, to.y, to.z).level();
	}
}
