package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Spot;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Battle;

/** Phase 34: what the side quests share: whether they may have somebody now, thoughts one after the other, a foot on the ground. */
public final class Side {
	/** From how far off somebody is fetched from their day, and from how far off they are let go again. */
	private static final double FETCH = 44.0;
	private static final double LET_GO = 60.0;

	/** Until when one is still reading one's own thoughts. */
	private static final class Thoughts {
		long until;
	}

	private Side() {
	}

	/**
	 * Whether a side quest may have the player, the clock and the people now: nothing else holds them
	 * (the stage it asks from must not hold them itself). If not, a thought says so.
	 */
	public static boolean free(VoyageSession s) {
		boolean free = quiet(s);

		if (!free && !s.filming() && !s.talking() && !s.failing()) {
			s.bark("me", "side.busy");
		}

		return free;
	}

	/** The same without a word. */
	public static boolean quiet(VoyageSession s) {
		return s.travelRefused() == null && s.life() && !s.still();
	}

	/**
	 * Somebody a talk needs, at a place where the story wants them: whoever is close to it anyway stays
	 * as they are; else they are fetched from their day as soon as the player comes near. Call it every
	 * tick; {@link #release} lets them go.
	 */
	public static @Nullable Actor fetch(VoyageSession s, String key, Where where, double about, String act) {
		Actor actor = s.actor(key);

		if (actor != null && actor.quest.equals(s.current())) {
			return actor;
		}

		if (!s.on(where.place()) || !s.near(where.at(), FETCH) || !quiet(s)) {
			return actor;
		}

		if (actor != null && actor.pose != Actor.Pose.LIE && actor.pos().distanceTo(where.at()) < about) {
			return actor;
		}

		if (actor != null && !actor.hidden && s.near(actor.pos(), 16.0)) {
			// (Nobody vanishes before one's eyes.)
			return actor;
		}

		return s.cast(key, where).act(act);
	}

	/** Those this quest has fetched go back to their day once nobody sees it. */
	public static void release(VoyageSession s, String... keys) {
		for (String key : keys) {
			Actor actor = s.actor(key);

			if (actor != null && actor.quest.equals(s.current()) && !s.talking() && !s.near(actor.pos(), LET_GO)) {
				s.dismiss(key);
			}
		}
	}

	/** There on foot, but round the player if they stand in the way. */
	public static void past(VoyageSession s, Actor actor, Where to, double speed, @Nullable Runnable then) {
		Vec3 from = actor.pos();
		Vec3 way = new Vec3(to.at().x - from.x, 0.0, to.at().z - from.z);
		Vec3 me = new Vec3(s.pos().x - from.x, 0.0, s.pos().z - from.z);
		double far = way.length();
		double along = far < 0.5 ? -1.0 : me.dot(way) / far;
		double beside = far < 0.5 ? 9.0 : (me.x * way.z - me.z * way.x) / far;

		if (along < 0.0 || along > far || Math.abs(beside) > 1.3) {
			s.walk(actor, to, speed, then);
			return;
		}

		// (On the side of them where there is more room already.)
		double off = beside > 0.0 ? beside - 1.7 : beside + 1.7;
		Where round = ground(s, from.x + way.x / far * along + way.z / far * off, from.y, from.z + way.z / far * along - way.x / far * off, to.yaw());
		s.walk(actor, round, speed, () -> s.walk(actor, to, speed, then));
	}

	/** A thing to use on the planet, wherever the player is while it is laid out (aboard, after a login there). */
	public static Spot spot(VoyageSession s, String id, Vec3 at) {
		return s.spot(id, new Where(Where.PLANET, at, 0.0F));
	}

	/** One's own thoughts about something, one after the other, never over those before; how many ticks until the last is read. */
	public static int think(VoyageSession s, String... keys) {
		Thoughts thoughts = s.data(Thoughts.class, Thoughts::new);
		int at = (int) Math.max(0, Math.min(400, thoughts.until - s.time()));

		for (String key : List.of(keys)) {
			if (at == 0) {
				s.bark("me", key);
			} else {
				s.after(at, () -> s.bark("me", key));
			}

			at += Film.reading(key);
		}

		thoughts.until = s.time() + at;
		return at;
	}

	/** That place with its feet on whatever is there. */
	public static Where ground(VoyageSession s, double x, double y, double z, float yaw) {
		Vec3 from = new Vec3(x, y + 1.6, z);
		HitResult hit = s.level().clip(new ClipContext(s.world(from), s.world(from.subtract(0.0, 6.0, 0.0)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, s.player()));
		return Where.map(x, hit.getType() == HitResult.Type.MISS ? y : y + 1.6 - (s.world(from).y - hit.getLocation().y), z, yaw);
	}

	/** Where somebody can begin to come from on foot without the player seeing them appear: that place, or if it is in view another one about as far from where they go. */
	public static Where unseen(VoyageSession s, Where wanted, Vec3 to) {
		if (!Battle.watched(s, wanted.at())) {
			return wanted;
		}

		Ways ways = s.ways(wanted.place());
		double from = Math.atan2(wanted.at().z - to.z, wanted.at().x - to.x);
		double far = Math.max(14.0, wanted.at().distanceTo(to));

		for (int i = 0; i < 48; i++) {
			int k = i % 16;
			double angle = from + (k % 2 == 0 ? 1 : -1) * (k + 1) / 2 * Math.PI / 8.0;
			double x = to.x + Math.cos(angle) * (far + i / 16 * 5.0);
			double z = to.z + Math.sin(angle) * (far + i / 16 * 5.0);

			if (!ways.loaded(x, z)) {
				continue;
			}

			Vec3 at = new Vec3(x, ways.floor(x, to.y, z, 4.0), z);

			if (!Double.isNaN(at.y) && at.distanceTo(s.pos()) > 8.0 && !Battle.watched(s, at) && ways.find(at, to, 4000) != null) {
				return new Where(wanted.place(), at, Where.look(at, to));
			}
		}

		return wanted;
	}
}
