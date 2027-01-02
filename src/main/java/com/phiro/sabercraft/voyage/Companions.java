package com.phiro.sabercraft.voyage;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.fight.Battle;
import com.phiro.sabercraft.voyage.fight.FightData;
import com.phiro.sabercraft.voyage.fight.FoeKind;
import com.phiro.sabercraft.voyage.fight.Mate;

/**
 * Phase 34: who goes with the player, and what they do when asked. A stage that has someone along
 * says so in its {@code enter} (after a failure everything is set up anew).
 *
 * <pre>
 * Companions.follow(s, "kestrel");                                       // comes along, fights too
 * Companions.fights(s, "elin", false);                                   // ... keeps out of it
 * Companions.task(s, "kestrel", Where.of("dusk.panel"), "type", 160, () -> s.set("m9.door"));
 * Companions.stay(s, "tamsin", Where.of("dusk.gallery"));                // holds that place
 * Companions.say(s, "kestrel", "m9.k1");                                 // near by aloud, else over the comlink
 * </pre>
 *
 * Their short calls come from pools: {@code == ~mate.<key>.<what>}, else {@code == ~mate.<what>};
 * what: {@code fight clear idle down up thanks hurt come stay}.
 */
public final class Companions implements Feature {
	/** Where the player walked: there others can walk (and appear) too. */
	private static final class Trail {
		final Deque<Vec3> steps = new ArrayDeque<>();
		final Map<String, Mate> mates = new HashMap<>();
		String place = "";
		int placedAt;
		boolean hurt;
	}

	private static final int STEPS = 48;
	/** Nobody walks as far as this to get to the player. */
	private static final double FAR = 60.0;
	/** How each of them fights ({@link FoeKind}); anyone else with a pistol. */
	private static final Map<String, String> KINDS = new HashMap<>(Map.of("rorrak", "friend.strong", "tamsin", "friend.long", "elin", "friend", "kestrel", "friend", "hale", "friend"));

	private static Trail of(VoyageSession s) {
		return s.data(Trail.class, Trail::new);
	}

	/** How someone fights: {@code friend friend.strong friend.long} or any other kind of {@link FoeKind}. */
	public static void kind(String key, String kind) {
		KINDS.put(key, kind);
	}

	public static @Nullable Mate mate(VoyageSession s, String key) {
		Actor actor = s.actor(key);
		return actor != null && actor.brain instanceof Mate mate ? mate : null;
	}

	/** Everyone who goes with the player now. */
	public static List<Mate> all(VoyageSession s) {
		return new ArrayList<>(of(s).mates.values());
	}

	/** Whether somebody still stands where the player came from: in another place, or a whole journey away from here. */
	private static boolean left(VoyageSession s, Actor actor, Where where) {
		return !actor.place.equals(s.place()) || where.place().equals(actor.place) && actor.distance(where.at()) > FAR && actor.distance(s.pos()) > FAR;
	}

	private static Mate make(VoyageSession s, String key, Where where) {
		Mate known = mate(s, key);

		if (known != null) {
			if (left(s, known.actor, where)) {
				known.actor.at(where);
			}

			return known;
		}

		Actor actor = s.actor(key);

		if (actor == null || left(s, actor, where)) {
			actor = s.cast(key, where);
			actor.at(where);
		}

		FoeKind kind = FoeKind.of(KINDS.getOrDefault(key, "friend"));
		actor.stop();
		actor.rise().health(kind.health()).side(Actor.Side.FRIEND);
		actor.attentive = false;

		// (What they had in their hands for their own day is nothing to go into a fight with.)
		if (actor.held.isEmpty() || actor.quest.isEmpty()) {
			actor.hold(kind.held());
		}

		Mate mate = new Mate(actor, kind);
		actor.brain = mate;
		mate.squad = FightData.of(s).squad("friends");
		mate.squad.men.add(mate);
		mate.squad.size++;
		Trail trail = of(s);
		mate.place = 0;

		while (trail.mates.values().stream().anyMatch(other -> other.place == mate.place)) {
			mate.place++;
		}

		trail.mates.put(key, mate);
		return mate;
	}

	/** Goes with the player from now on (whoever is not about yet comes from behind). */
	public static Mate follow(VoyageSession s, String key) {
		Mate mate = make(s, key, behind(s, of(s).mates.size()));
		mate.follows = true;
		mate.noTask();
		call(s, mate, "come", 200);
		return mate;
	}

	/** Goes there and stays. */
	public static Mate stay(VoyageSession s, String key, Where where) {
		Mate mate = make(s, key, where);
		mate.follows = false;
		mate.noTask();
		mate.post(where.at(), where.yaw());
		call(s, mate, "stay", 200);
		return mate;
	}

	/**
	 * Goes there, does that ({@code act}: how it looks) for so long, then {@code then}; and then goes
	 * on as before. Beaten in the meantime they go on when they are up again. {@code ticks} -1:
	 * until told otherwise ({@link #done}). {@link Mate#working}: whether they are at it.
	 */
	public static Mate task(VoyageSession s, String key, Where where, String act, int ticks, @Nullable Runnable then) {
		Mate mate = make(s, key, behind(s, of(s).mates.size()));
		String quest = s.current();
		mate.task(where, act, ticks, then == null ? null : () -> s.asQuest(quest, then));
		return mate;
	}

	/** Lets go of what they were asked to do. */
	public static void done(VoyageSession s, String key) {
		Mate mate = mate(s, key);

		if (mate != null) {
			mate.noTask();
		}
	}

	/** Whether they fight (else they keep behind the player, and nobody shoots at them). */
	public static void fights(VoyageSession s, String key, boolean fights) {
		Mate mate = mate(s, key);

		if (mate != null) {
			mate.fights = fights;
			mate.actor.safe = !fights;

			if (!fights) {
				mate.actor.hold("");
			} else if (mate.actor.held.isEmpty()) {
				// (Out with it again.)
				mate.actor.hold(mate.kind.held());
			}
		}
	}

	/** Without help in time the stage fails with that word ({@code fail.<...>}). */
	public static void mustLive(VoyageSession s, String key, String words) {
		Mate mate = mate(s, key);

		if (mate != null) {
			mate.mustLive = words;
		}
	}

	/** Goes their own way from here (they stand where they are, as anyone). */
	public static void leave(VoyageSession s, String key) {
		Mate mate = mate(s, key);
		of(s).mates.remove(key);

		if (mate != null) {
			Actor actor = mate.actor;
			mate.squad.men.remove(mate);
			s.unspot("mate." + key);
			actor.brain = null;
			actor.side = Actor.Side.NEUTRAL;
			actor.safe = true;
			actor.attentive = true;
			actor.held = "";
			actor.act("");
			actor.pose = Actor.Pose.STAND;
			actor.state = 0;
			actor.progress = 0.0F;
		}
	}

	/** Says a line: aloud near by, else over the comlink. */
	public static void say(VoyageSession s, String key, String line) {
		Actor actor = s.actor(key);

		if (actor != null && actor.place.equals(s.place()) && actor.distance(s.pos()) < 16.0) {
			s.bark(key, line);
		} else {
			s.radio(key, line);
		}
	}

	/** A call from their pools, if nothing else is said just now; {@code gap}: not the same again so soon. */
	public static void call(VoyageSession s, Mate mate, String what, int gap) {
		if (s.filming() || s.talking() || !mate.actor.place.equals(s.place()) || mate.actor.distance(s.pos()) > 24.0) {
			return;
		}

		String pool = mate.pool(what);

		if (pool != null && s.every("tmp.mate." + what, Math.max(60, gap)) && s.every("tmp.voices", 40)) {
			s.call(mate.actor.key, pool);
		}
	}

	// --- Beaten and helped ------------------------------------------------------------------------------------------

	/** Only for {@link Mate}: they are down. */
	public static void fell(VoyageSession s, Mate mate) {
		String id = "mate." + mate.actor.key;
		call(s, mate, "down", 60);
		s.asQuest("", () -> s.spot(new Spot(id, mate.actor.place, mate.actor.pos().add(0.0, 0.9, 0.0)).text("helpup").radius(0.9F).reach(3.0F).hold(30).then(session -> {
			mate.up(session, 0.6F);
			FightData.of(session).count("helped");
			session.sound("voyage.ui_item", null, 0.6F, 1.1F);
			call(session, mate, "thanks", 60);
		})));
	}

	public static void stood(VoyageSession s, Mate mate) {
		s.unspot("mate." + mate.actor.key);
	}

	// --- Coming after ---------------------------------------------------------------------------------------------------

	private static Where behind(VoyageSession s, int place) {
		Vec3 look = Vec3.directionFromRotation(0.0F, s.player().getYRot());

		for (int turn = 0; turn < 12; turn++) {
			double angle = Math.PI + (turn % 2 == 0 ? 1.0 : -1.0) * (0.35 + (turn + place) % 6 * 0.35);
			double r = turn < 8 ? 2.2 : 1.3;
			double x = s.pos().x + (look.x * Math.cos(angle) - look.z * Math.sin(angle)) * r;
			double z = s.pos().z + (look.z * Math.cos(angle) + look.x * Math.sin(angle)) * r;
			double floor = s.ways(s.place()).floor(x, s.pos().y, z, 1.2);

			if (!Double.isNaN(floor) && s.ways(s.place()).straight(s.pos(), new Vec3(x, floor, z))) {
				Vec3 at = new Vec3(x, floor, z);
				return new Where(s.place(), at, Where.look(at, s.pos()));
			}
		}

		return new Where(s.place(), s.pos(), s.player().getYRot());
	}

	/** Where the player walked a moment ago and does not look now, or null: there somebody who fell behind can be all at once. */
	public static @Nullable Vec3 step(VoyageSession s) {
		Vec3 found = null;

		for (Vec3 step : of(s).steps) {
			double off = step.distanceTo(s.pos());

			if (off > 4.0 && off < 15.0 && !Battle.pictured(s, step)) {
				// (Where the player jumped or climbed there is nothing to stand on.)
				double floor = s.ways(s.place()).floor(step.x, step.y, step.z, 0.6);
				found = Double.isNaN(floor) ? found : new Vec3(step.x, floor, step.z);
			}
		}

		return found;
	}

	/**
	 * Only for {@link Mate}: it cannot keep up. Unseen it is nearer all at once, where the player has
	 * walked. {@code must}: where that is nowhere, right behind the player. Never while the player can see
	 * them go or come: then they wait for the next moment, and the picture has nothing to hide.
	 */
	public static boolean catchUp(VoyageSession s, Mate mate, boolean must) {
		Actor a = mate.actor;

		if (Battle.pictured(s, a.pos())) {
			return false;
		}

		Vec3 found = step(s);

		if (found == null && must) {
			Where behind = behind(s, mate.place);
			found = behind.at().distanceToSqr(s.pos()) > 1.0 && !Battle.pictured(s, behind.at()) ? behind.at() : null;
		}

		if (found == null) {
			return false;
		}

		a.at(new Where(s.place(), found, Where.look(found, s.pos())));
		mate.body.rest();
		return true;
	}

	@Override
	public void tick(VoyageSession s) {
		Trail trail = of(s);
		trail.mates.values().removeIf(mate -> s.actor(mate.actor.key) != mate.actor || mate.actor.brain != mate);

		if (!trail.place.equals(s.place())) {
			trail.place = s.place();
			trail.placedAt = s.time();
			trail.steps.clear();
		}

		Vec3 me = s.pos();

		if (s.player().onGround() && (trail.steps.isEmpty() || trail.steps.peekLast().distanceToSqr(me) > 1.0)) {
			trail.steps.addLast(me);

			if (trail.steps.size() > STEPS) {
				trail.steps.removeFirst();
			}
		}

		for (Mate mate : trail.mates.values()) {
			// The player went somewhere else altogether: they came along.
			if (mate.follows && !mate.actor.place.equals(s.place()) && s.time() - trail.placedAt > 2) {
				mate.actor.at(behind(s, mate.place));
				mate.body.rest();
			}
		}

		boolean hurt = s.player().getHealth() < 7.0F && s.threatened();

		if (hurt && !trail.hurt) {
			for (Mate mate : trail.mates.values()) {
				if (!mate.downed()) {
					call(s, mate, "hurt", 900);
					break;
				}
			}
		}

		trail.hurt = hurt;
	}

	/** What the screen shows of them: who is hurt, who is down and for how long. */
	public static void told(VoyageSession s, CompoundTag tag) {
		ListTag list = new ListTag();

		for (Mate mate : of(s).mates.values()) {
			Actor actor = mate.actor;

			if (actor.place.equals(s.place()) && (mate.downed() || actor.health < actor.maxHealth * 0.95F || mate.working() && actor.progress > 0.0F)) {
				CompoundTag one = new CompoundTag();
				one.putInt("id", actor.id);
				one.putInt("health", Math.round(20.0F * actor.health / actor.maxHealth) * 5);
				one.putInt("down", mate.downed() ? Math.max(1, Math.round(mate.bleeding() * 50.0F) * 2) : 0);
				one.putInt("work", mate.working() ? Math.round(actor.progress * 50.0F) * 2 : 0);
				list.add(one);
			}
		}

		tag.put("mates", list);
	}
}
