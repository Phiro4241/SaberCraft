package com.phiro.sabercraft.voyage.quest.m4;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: who stands where in the fort during the fourth mission, and what they do when nobody is looking. */
public final class Garrison {
	private Garrison() {
	}

	/** One of them, awake, of a group that hears of the player together. */
	static Actor man(VoyageSession s, String key, String kind, String group, String at) {
		return Fights.group(Fights.foe(s, key, kind, Where.of(at)), group);
	}

	/**
	 * One of them at what he does there. From one stage to the next he goes on from where he is just now, not suddenly somewhere else;
	 * and whoever was beaten stays so until it all begins anew.
	 */
	private static void post(VoyageSession s, String key, String kind, String group, String at, Consumer<Actor> duty) {
		Actor before = s.restored() ? null : s.actor(key);

		if (before == null || !before.down()) {
			Actor man = Fights.group(Fights.foe(s, key, kind, before == null || before.hidden ? Where.of(at) : before.where()), group);
			duty.accept(Fights.post(man, Where.of(at)));
		}
	}

	/** Outside and on the walls: what one sees from the lookout and has to pass. */
	public static void outside(VoyageSession s) {
		wall(s);
		court(s);
	}

	private static void wall(VoyageSession s) {
		post(s, "g.wall.1", "storm", "wall", "fort.patrol.b.1", man -> Fights.patrol(man, "fort.patrol.b.1", "fort.patrol.b.2", "fort.patrol.b.3", "fort.patrol.b.2"));
		post(s, "g.wall.2", "storm", "wall", "fort.patrol.b.3", man -> Fights.patrol(man, "fort.patrol.b.3", "fort.patrol.b.4", "fort.patrol.b.3", "fort.patrol.b.2"));
	}

	/** Those before the gate. */
	static void court(VoyageSession s) {
		post(s, "g.gate.1", "storm", "court", "fort.post.1", Fights::guard);
		post(s, "g.gate.2", "officer", "court", "fort.post.2", Fights::guard);
		post(s, "g.court", "storm", "court", "fort.patrol.c.4", man -> Fights.patrol(man, "fort.patrol.c.4", "fort.patrol.c.1", "fort.patrol.c.2", "fort.patrol.c.1"));
	}

	/** The yard. */
	public static void yard(VoyageSession s) {
		post(s, "g.yard.1", "storm", "yard", "fort.patrol.a.1", man -> Fights.patrol(man, "fort.patrol.a.1", "fort.patrol.a.2", "fort.patrol.a.3", "fort.patrol.a.4"));
		post(s, "g.yard.2", "storm", "yard", "fort.post.15", Fights::guard);
	}

	/** Under the ground: one goes round, one sits before the cells. */
	public static void under(VoyageSession s, boolean cells) {
		post(s, "g.under", "storm", "under", "fort.patrol.d.4", man -> Fights.patrol(man, "fort.patrol.d.4", "fort.patrol.d.3", "fort.patrol.d.2", "fort.patrol.d.3"));

		if (cells) {
			post(s, "g.cells", "storm", "under", "fort.cells", man -> Fights.patrol(man, "fort.cells", "fort.cell.1.door"));
		}
	}

	/** The house and what is behind it. */
	public static void house(VoyageSession s) {
		post(s, "g.service", "storm", "service", "fort.patrol.e.1", man -> Fights.patrol(man, "fort.patrol.e.1", "fort.patrol.e.2", "fort.patrol.e.3", "fort.patrol.e.4"));

		// (At supper they hear and see little: they are people here, not guards.)
		if (!s.has("m4.stew")) {
			sits(s, "f.mess.1", "storm", "fort.mess.seat", "eat");
			sits(s, "f.mess.2", "storm", "fort.mess.seat.2", "drink");
		}
	}

	/** Someone who only sits there. */
	static Actor sits(VoyageSession s, String key, String look, String at, String act) {
		return s.cast(key, look, Where.of(at)).pose(Actor.Pose.SIT).act(act);
	}

	/** When an officer has called for help: two more come, once a stage. */
	public static void answer(VoyageSession s) {
		if (called(s) && !s.has("tmp.waved")) {
			s.set("tmp.waved");
			s.set("m4.loud");
			Fights.wave(s, "wave", "storm", 2, List.of(Where.of("fort.guardroom"), Where.of("fort.barracks")));
		}
	}

	/** All of them elsewhere: what comes now is only between a few. */
	public static void gone(VoyageSession s) {
		for (Actor actor : List.copyOf(s.actors())) {
			if (actor.side == Actor.Side.ENEMY && !actor.key.equals("stroud")) {
				s.dismiss(actor.key);
			}
		}
	}

	private static boolean called(VoyageSession s) {
		return s.has("tmp.called.court") || s.has("tmp.called.yard");
	}

	/** The nearest of them the player cannot see, or null: what a child hears. */
	public static Actor heard(VoyageSession s, double far) {
		Actor best = null;
		double near = far;
		Vec3 at = s.pos();

		for (Actor actor : s.actors()) {
			if (actor.side == Actor.Side.ENEMY && !actor.down() && !actor.hidden && Math.abs(actor.y - at.y) < 3.5 && actor.distance(at) < near) {
				near = actor.distance(at);
				best = actor;
			}
		}

		return best;
	}
}
