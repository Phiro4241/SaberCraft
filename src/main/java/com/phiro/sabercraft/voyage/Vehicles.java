package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.folk.Sight;
import com.phiro.sabercraft.voyage.vehicle.Chase;
import com.phiro.sabercraft.voyage.vehicle.Course;
import com.phiro.sabercraft.voyage.vehicle.Drive;
import com.phiro.sabercraft.voyage.vehicle.Race;
import com.phiro.sabercraft.voyage.vehicle.RideBody;

/**
 * Phase 34: the player's speeder and boat, races and chases.
 *
 * <p>Who moves what: the player's own vehicle is reckoned by their client ({@code RideClient}, with
 * {@link RideBody}), and the player's position goes to the server with the game's own move messages.
 * So steering answers in the same frame and nothing is ever pulled back; the server only knows that
 * the player rides (then it lets them float and pass) and where they are. Everyone else's vehicles
 * are driven by the server and drawn between its words like all actors.
 *
 * <p>{@code has.speeder}: the player owns one; it stands where it was left ({@code c.speeder.*}), is
 * mounted with the use key and comes when called ({@link #call}). {@code up.speeder.engine},
 * {@code up.speeder.grip}, {@code up.speeder.shield}, {@code up.speeder.fin} make it better, {@code speeder.paint} is its paint.
 */
public final class Vehicles implements Feature {
	/** Its key among the actors, and of the thing to use it. */
	public static final String SPEEDER = "own.speeder";
	/** From so far off (and a little more) it comes from where it stands. */
	private static final double SEEN = 52.0;
	/** So near its place one can get on, though it still glides in. */
	private static final double NEAR = 2.5;
	/** How it stands when no way leads to its place: across the player's view first, then along it. */
	private static final int[] SIDES = {0, 180, -25, 205, -50, 230};
	/** So far off it can wait for somebody out of doors, and for somebody in a house. */
	private static final double REACH = 50.0;
	private static final double INDOORS = 40.0;
	private static final String MOUNT = "ride.speeder";

	/** What is going on with vehicles in a session. */
	static final class Riding {
		boolean on;
		boolean boat;
		boolean lock;
		/** The speeder hangs over the fog too. */
		boolean fog;
		int age;
		@Nullable Race race;
		@Nullable Chase chase;
		boolean parked;
		/** Called from where it stood: the way it goes as soon as it has turned that way (and the one after it), and how fast it turns by now. */
		@Nullable List<Vec3> way;
		@Nullable List<Vec3> then;
		float turns;
		/** It could not come all the way: a mark shows where it is. */
		boolean waits;
		/** When it was called and could not get away from where it stands. */
		int stuck = -1000;
		/** On its way to there: nobody can get on yet. */
		@Nullable Vec3 due;
		/** Who sits behind the player. */
		@Nullable String with;
	}

	private static Riding of(VoyageSession s) {
		return s.data(Riding.class, Riding::new);
	}

	// --- For the story ---------------------------------------------------------------------------------

	/** Whether the player rides something now. */
	public static boolean riding(VoyageSession s) {
		return of(s).on;
	}

	/** Whether that is the boat. */
	public static boolean boating(VoyageSession s) {
		return of(s).on && of(s).boat;
	}

	/** Parks the player's speeder at a place (and gives it to them, if they had none). */
	public static void park(VoyageSession s, Where where) {
		s.set("has.speeder");
		keep(s, where.at(), where.yaw());
		Riding r = of(s);

		if (!r.on) {
			r.parked = false;
			r.way = null;
			r.then = null;
			r.due = null;
		}
	}

	/** They rode to somewhere (behind black): it stands where a road comes nearest to there. Is there none far and wide, it stays where it was. */
	public static void arrive(VoyageSession s, Where where) {
		List<Vec3> places = Drive.get().places(where.at(), 2.4, 60.0, 1);

		if (!places.isEmpty()) {
			park(s, new Where(Where.PLANET, places.getFirst(), where.yaw()));
		}
	}

	/** The player sits on their speeder at once, where they stand (behind black or as a scene begins). */
	public static void speeder(VoyageSession s) {
		speeder(s, false);
	}

	/** lock: they cannot get off (a scene, a race). */
	public static void speeder(VoyageSession s, boolean lock) {
		s.set("has.speeder");
		mount(s, false, lock, s.pos(), s.player().getYRot());
	}

	public static void speeder(VoyageSession s, Where where, boolean lock) {
		s.set("has.speeder");
		s.tp(where);
		mount(s, false, lock, where.at(), where.yaw());
	}

	/** The player stands in the boat at a place on the fog; it floats at the height of the tide. */
	public static void boat(VoyageSession s, Where where, boolean lock) {
		s.tp(where);
		mount(s, true, lock, where.at(), where.yaw());
	}

	/** The boat where the player is. */
	public static void boat(VoyageSession s) {
		mount(s, true, false, s.pos(), s.player().getYRot());
	}

	/** Someone sits behind the player on the speeder (null: nobody any more). A stage says it anew when it begins. */
	public static void with(VoyageSession s, @Nullable String actor) {
		Riding r = of(s);

		if (r.with != null && !r.with.equals(actor)) {
			s.unset("tmp.pillion." + r.with);
		}

		r.with = actor;

		if (actor != null) {
			s.set("tmp.pillion." + actor);
		}
	}

	/** Whether the speeder hangs over the fog as over ground (else it dives into it). */
	public static void overFog(VoyageSession s, boolean on) {
		of(s).fog = on;
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "fog");
		tag.putBoolean("fog", on);
		s.cue("ride", tag);
	}

	/** Gets the player off, if they ride. The speeder stays there. */
	public static void off(VoyageSession s) {
		Riding r = of(s);

		if (!r.on) {
			return;
		}

		boolean boat = r.boat;
		r.on = false;
		r.lock = false;
		s.player().noPhysics = false;

		if (!boat) {
			keep(s, s.pos(), s.player().getYRot());
			r.parked = false;
		}

		CompoundTag tag = new CompoundTag();
		tag.putString("what", "off");
		s.cue("ride", tag);
		s.dirty();
	}

	/**
	 * Calls the speeder. It stays on the ground: it comes to the player where there is a road or open country, and
	 * waits at the nearest such place, with a mark over it, for whoever stands on a roof, in a house, in an alley.
	 * Returns whether it came (not in a fight, not where there is none far and wide).
	 */
	public static boolean call(VoyageSession s) {
		Riding r = of(s);

		if (!s.has("has.speeder") || r.on || !s.on(Where.PLANET) || s.filming() || s.talking() || s.failing()) {
			return false;
		}

		Vec3 me = s.pos();
		OsmaraMap.Zone room = OsmaraMap.get().zone(me, "");
		boolean inside = room != null && room.indoors();
		Vec3 to = waits(s, me, inside ? INDOORS : REACH);

		if (to == null) {
			s.hint(inside ? "hint.speeder.inside" : "hint.speeder.room");
			// (The mark of an earlier call would send them back to where they came from.)
			r.waits = false;
			return false;
		}

		// (Called again while it stands there: it is shown once more.)
		Actor stood = s.actor(SPEEDER);
		boolean there = stood != null && !stood.hidden && stood.place.equals(Where.PLANET);
		boolean still = there && stood.track() == null && r.way == null;
		boolean seen = there && stood.distance(me) < SEEN * 1.8 && Sight.seen(s, stood.pos().add(0.0, 0.6, 0.0));

		// (It stands before them already: they only have to get on.)
		if (still && (stood.pos().distanceTo(to) < 5.0 || seen && stood.distance(me) < 4.2)) {
			return stays(s, r, stood);
		}

		Where from = there ? stood.where() : null;
		List<Vec3> out = there && (seen || stood.distance(me) < SEEN * 1.5) ? out(s, stood) : null;
		Vec3 road = out == null ? null : out.getLast();
		List<Vec3> way = road != null && stood.distance(me) < SEEN * 1.5 ? Drive.get().way(road, to, 95.0) : null;
		List<Vec3> away = null;

		if (way == null && seen && road != null) {
			// (No way from there to here: it drives off, and comes by another road.)
			away = Drive.get().way(road, 12.0, 50.0, unseen(s, true));
			away = away != null ? away : Drive.get().way(road, 12.0, 50.0, unseen(s, false));
			away = away == null ? null : away.reversed();
		}

		way = joined(out, way);
		away = joined(out, away);

		if (still && seen && way == null && away == null && s.time() - r.stuck > 300) {
			// (It cannot get away from there, and nothing vanishes before their eyes. Whoever calls once more cannot get to it either.)
			r.stuck = s.time();
			return stays(s, r, stood);
		}

		r.waits = to.distanceTo(me) > 13.0 || Math.abs(to.y - me.y) > 3.0 || !Sight.seen(s, to.add(0.0, 0.9, 0.0));

		if (r.waits) {
			s.hint("hint.speeder.waits");
		}

		List<Vec3> comes = way != null ? way : comes(s, to);
		float yaw = comes.size() < 2 ? side(s, to, Where.look(me, to) + 90.0F) : Where.look(comes.get(Math.max(0, comes.size() - 4)), to);
		keep(s, to, yaw);
		r.parked = false;
		r.due = to;
		r.turns = 0.0F;
		s.unspot(MOUNT);
		show(s, r);
		Actor actor = s.actor(SPEEDER);

		if (actor != null && (way != null || away != null)) {
			actor.at(from);
			r.way = way != null ? way : away;
			r.then = way != null ? null : comes;
		} else if (actor != null && comes.size() > 1) {
			r.way = null;
			drive(actor, comes, false, null);
		}

		s.sound("voyage.speeder_loop", to, 0.8F, 1.1F);
		s.dirty();
		return true;
	}

	/** It stands well where it stands. If that is a good way off, one is told why nothing moves. */
	private static boolean stays(VoyageSession s, Riding r, Actor stood) {
		Vec3 me = s.pos();
		Vec3 at = stood.pos();
		r.waits = at.distanceTo(me) > 7.0 || Math.abs(at.y - me.y) > 3.0 || !Sight.seen(s, at.add(0.0, 0.4, 0.0));

		if (r.waits) {
			s.hint("hint.speeder.waits");
		}

		s.sound("voyage.speeder_loop", at, 0.5F, 1.1F);
		s.dirty();
		return true;
	}

	/**
	 * How it gets from where it stands to a road: straight on where it has room and nobody stands, six points, the last one
	 * on the road; only that one if it stands on a road already; null: it is shut in.
	 */
	private static @Nullable List<Vec3> out(VoyageSession s, Actor stood) {
		Vec3 from = stood.pos();

		if (Drive.get().on(from)) {
			return List.of(from);
		}

		RideBody probe = new RideBody(false);

		for (Vec3 road : Drive.get().beside(from, 14.0, 90)) {
			int steps = Math.max(2, Mth.ceil(road.distanceTo(from) / 0.6));
			float yaw = Where.look(from, road);
			boolean free = true;

			for (int k = 1; k <= steps && free; k++) {
				Vec3 at = from.lerp(road, k / (double) steps);
				Vec3 world = s.world(at);
				free = at.distanceTo(s.pos()) > 1.5 && probe.fits(s.level(), world.x, world.y + RideBody.SPEEDER.hover(), world.z, yaw);

				for (Actor actor : s.actors()) {
					free &= actor == stood || actor.hidden || !actor.place.equals(Where.PLANET) || actor.distance(at) > 0.9 + actor.radius;
				}
			}

			if (free) {
				List<Vec3> way = new ArrayList<>();

				for (int k = 0; k <= 5; k++) {
					way.add(from.lerp(road, k / 5.0));
				}

				return way;
			}
		}

		return null;
	}

	/** First to the road, then along it. */
	private static @Nullable List<Vec3> joined(@Nullable List<Vec3> out, @Nullable List<Vec3> way) {
		if (out == null || way == null || out.size() < 2) {
			return way;
		}

		List<Vec3> all = new ArrayList<>(out);
		all.addAll(way.subList(Math.min(1, way.size() - 1), way.size()));
		return all;
	}

	/** Where it can wait for somebody there: the nearest place that is free, or null. */
	private static @Nullable Vec3 waits(VoyageSession s, Vec3 me, double reach) {
		ServerLevel level = s.level();
		RideBody probe = new RideBody(false);
		Vec3 ahead = me.add(Vec3.directionFromRotation(0.0F, s.player().getYRot()).scale(Drive.get().on(me) ? 4.0 : 0.0));

		for (Vec3 place : Drive.get().places(ahead, 0.0, reach, 60)) {
			Vec3 world = s.world(place);

			// (From a tower one looks down on it; out of a cave there is no way up to it.)
			if (Math.abs(place.y - me.y) > (reach > INDOORS ? 75.0 : 14.0) || place.distanceToSqr(me) < 8.0 || !level.hasChunk(Mth.floor(world.x) >> 4, Mth.floor(world.z) >> 4)) {
				continue;
			}

			boolean free = true;

			for (int turn = 0; turn < 4 && free; turn++) {
				free = probe.fits(level, world.x, world.y + RideBody.SPEEDER.hover(), world.z, turn * 45.0F);
			}

			for (Actor actor : s.actors()) {
				free &= actor.hidden || actor.key.equals(SPEEDER) || !actor.place.equals(Where.PLANET) || actor.distance(place) > 1.8 + actor.radius;
			}

			if (free) {
				return place.add(0.0, RideBody.SPEEDER.hover(), 0.0);
			}
		}

		return null;
	}

	/** Where nobody sees it, not even through a net or a railing if that can be had (looked at now and then only: it is asked very often). */
	private static java.util.function.Predicate<Vec3> unseen(VoyageSession s, boolean strict) {
		int[] asked = {0};
		return at -> asked[0]++ % 4 == 0 && asked[0] < 1200 && !Sight.seen(s, at) && !(strict && Sight.glimpsed(s, at));
	}

	/** The way it comes, from out of sight if it can. */
	private static List<Vec3> comes(VoyageSession s, Vec3 to) {
		List<Vec3> way = Drive.get().way(to, 24.0, 46.0, unseen(s, true));
		way = way != null ? way : Drive.get().way(to, 24.0, 46.0, unseen(s, false));

		for (double least = 34.0; way == null && least > 5.0; least -= 9.0) {
			way = Drive.get().way(to, least, 46.0, at -> true);
		}

		return way == null ? List.of(to) : way;
	}

	/** Along the ground, slower where it bends, and it stops at the end. */
	private static void drive(Actor actor, List<Vec3> way, boolean starts, @Nullable Runnable then) {
		List<Vec3> points = new ArrayList<>();
		double hover = RideBody.SPEEDER.hover();

		for (int i = 0; i < way.size(); i += 5) {
			// (Over the steps, not down each of them.)
			double y = 0.0;
			int n = 0;

			for (int k = Math.max(0, i - 2); k <= Math.min(way.size() - 1, i + 2); k++) {
				y += way.get(k).y;
				n++;
			}

			points.add(new Vec3(way.get(i).x, Math.max(y / n, way.get(i).y) + hover, way.get(i).z));
		}

		Vec3 end = way.getLast();

		if (points.size() > 1 && points.getLast().distanceToSqr(end) < 6.0) {
			points.removeLast();
		}

		points.add(end.add(0.0, hover, 0.0));

		if (starts) {
			points.set(0, actor.pos());
		}

		double length = 0.0;

		for (int i = 1; i < points.size(); i++) {
			length += points.get(i).distanceTo(points.get(i - 1));
		}

		double pace = Mth.clamp(length / 62.0, 0.38, 1.05);
		Track track = Track.flight(points.getFirst().x, points.getFirst().y, points.getFirst().z).bank(0.4);

		for (int i = 1; i < points.size(); i++) {
			double slow = 1.0 + Math.max(bend(points, i - 1), bend(points, i)) / 50.0;
			track.to(Math.max(2, (int) Math.round(points.get(i).distanceTo(points.get(i - 1)) / pace * Math.min(slow, 3.0) * (i == points.size() - 1 ? 1.7 : 1.0))), points.get(i).x, points.get(i).y, points.get(i).z);
		}

		actor.ride((starts ? track.starts().heading(actor.yaw, Double.NaN) : track).stops(), then);
	}

	/** By how much its way bends at a point, degrees. */
	private static double bend(List<Vec3> points, int i) {
		return i < 1 || i > points.size() - 2 ? 0.0 : Math.abs(Mth.wrapDegrees(Where.look(points.get(i), points.get(i + 1)) - Where.look(points.get(i - 1), points.get(i))));
	}

	/** Which way it stands when it comes out of nowhere: where nothing stands in between, if there is such a way. */
	private static float side(VoyageSession s, Vec3 to, float across) {
		for (int side : SIDES) {
			double a = Math.toRadians(across + side);

			if (Sight.clear(s, to.add(Math.sin(a) * 6.0, 1.0, -Math.cos(a) * 6.0), to.add(0.0, 1.0, 0.0))) {
				return Mth.wrapDegrees(across + side);
			}
		}

		return Mth.wrapDegrees(across);
	}

	/** Round on the spot, off the ground, and along its way. */
	private static void comes(VoyageSession s, Riding r, List<Vec3> way) {
		Actor actor = s.actor(SPEEDER);

		if (actor == null || r.on || way.size() < 2) {
			r.way = null;
			return;
		}

		float left = Mth.wrapDegrees(Where.look(actor.pos(), way.get(Math.min(5, way.size() - 1))) - actor.yaw);

		if (Math.abs(left) > 1.0F) {
			r.turns = Math.min(r.turns + 0.8F, 8.0F);
			actor.yaw += Mth.clamp(left * 0.24F, -r.turns, r.turns) + Math.signum(left) * 0.2F;
			actor.headYaw = actor.yaw;
			return;
		}

		r.way = null;
		List<Vec3> then = r.then;
		r.then = null;
		drive(actor, way, true, then == null ? null : () -> {
			if (!r.on && r.due != null) {
				drive(actor, then, false, null);
			}
		});
	}

	/**
	 * A race along {@code race.<course>.0..n} against rivals (looks of people; none: against the clock and
	 * the ghost of the best time). The player is put on the start; {@code then} hears how it ended.
	 */
	public static void race(VoyageSession s, String course, List<String> rivals, Consumer<Race.Result> then) {
		Course c = Course.of(course);

		if (c == null) {
			com.phiro.sabercraft.SaberCraft.LOGGER.warn("Voyage: no course {}", course);
			then.accept(new Race.Result(1, 0, false, false));
			return;
		}

		race(s, c, rivals, then);
	}

	public static void race(VoyageSession s, Course course, List<String> rivals, Consumer<Race.Result> then) {
		List<Race.Rival> all = new java.util.ArrayList<>();

		for (int i = 0; i < rivals.size(); i++) {
			all.add(new Race.Rival(rivals.get(i), i + 1, 0.97 + 0.03 * i));
		}

		race(s, course, all, new Race.Show() {
		}, then);
	}

	/** A race with rivals who have their own speeders and habits, and somebody who makes something of it. */
	public static void race(VoyageSession s, Course course, List<Race.Rival> rivals, Race.Show show, Consumer<Race.Result> then) {
		Riding r = of(s);
		stopGames(s, r);
		// (Its end is told outside of any quest: whose it is must be remembered.)
		String quest = s.current();
		r.race = new Race(s, course, rivals, show, result -> s.asQuest(quest, () -> then.accept(result)));
	}

	/**
	 * After someone on a speeder along a course ({@code chase.<course>.0..n} or its whole name): they keep
	 * ahead, throw things, the ground bursts; who falls too far back loses them ({@code fail.lost}).
	 * {@code then}: the end of the course is reached.
	 */
	public static Chase chase(VoyageSession s, Actor actor, String course, Runnable then) {
		Course c = Course.of(course);

		if (c == null) {
			c = Course.of("chase." + course);
		}

		if (c == null) {
			throw new IllegalArgumentException("No course " + course);
		}

		return chase(s, actor, c, then);
	}

	public static Chase chase(VoyageSession s, Actor actor, Course course, Runnable then) {
		Riding r = of(s);
		stopGames(s, r);
		String quest = s.current();
		r.chase = new Chase(s, actor, course, () -> s.asQuest(quest, then));
		return r.chase;
	}

	/** The race that is on, or null. */
	public static @Nullable Race race(VoyageSession s) {
		return of(s).race;
	}

	/** Whether a race or a chase is on. */
	public static boolean playing(VoyageSession s) {
		return of(s).race != null || of(s).chase != null;
	}

	// --- Within -----------------------------------------------------------------------------------------

	/** Puts the player on it and tells their client, which takes over from here. */
	public static void mount(VoyageSession s, boolean boat, boolean lock, Vec3 at, float yaw) {
		Riding r = of(s);
		r.on = true;
		r.boat = boat;
		r.lock = lock;
		r.age = 0;
		r.parked = false;
		r.way = null;
		r.then = null;
		r.due = null;
		s.unspot(MOUNT);

		if (s.actor(SPEEDER) instanceof Actor actor && !boat) {
			s.remove(actor);
		}

		s.player().noPhysics = true;
		Vec3 world = s.world(at);
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "on");
		VoyageSession.put(tag, world);
		tag.putFloat("yaw", yaw);
		tag.putBoolean("boat", boat);
		tag.putBoolean("lock", lock);
		tag.putBoolean("fog", r.fog);
		tag.putInt("paint", s.count("speeder.paint"));
		tag.putFloat("engine", (s.has("up.speeder.engine") ? 0.12F : 0.0F) + (s.has("up.speeder.fin") ? 0.04F : 0.0F));
		tag.putFloat("grip", (s.has("up.speeder.grip") ? 0.35F : 0.0F) + (s.has("up.speeder.fin") ? 0.20F : 0.0F));
		s.cue("ride", tag);

		if (!s.has("seen.ride." + (boat ? "boat" : "speeder"))) {
			s.set("seen.ride." + (boat ? "boat" : "speeder"));
			keys(s);
		}

		// (Once more on the first ride of their own: only there one can get off.)
		if (!boat && !lock && !s.has("seen.ride.free")) {
			s.set("seen.ride.free");
			keys(s);
		}
	}

	private static void keys(VoyageSession s) {
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "keys");
		s.cue("ride", tag);
	}

	/** Whether the player may get off now. */
	public static void lock(VoyageSession s, boolean lock) {
		of(s).lock = lock;
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "lock");
		tag.putBoolean("lock", lock);
		s.cue("ride", tag);
	}

	/** Whether its lamp burns when it is dark (off: a ride without light; it burns again when one gets on anew). */
	public static void lamp(VoyageSession s, boolean on) {
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "lamp");
		tag.putBoolean("lamp", on);
		s.cue("ride", tag);
	}

	/** Phase 34: how much of its power the player's speeder has until they get off it (1: all; below that no boost either). */
	public static void calm(VoyageSession s, float share) {
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "calm");
		tag.putFloat("share", share);
		s.cue("ride", tag);
	}

	/** Something pushes the player's vehicle (blocks a tick), and slows it: a hit, a geyser. */
	public static void push(VoyageSession s, Vec3 way, double slow) {
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "push");
		VoyageSession.put(tag, way);
		tag.putDouble("slow", slow);
		s.cue("ride", tag);
	}

	/** As {@link #push}, but nobody feels a knock: a current, a line that draws the boat along. */
	public static void drag(VoyageSession s, Vec3 way, double slow) {
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "push");
		VoyageSession.put(tag, way);
		tag.putDouble("slow", slow);
		tag.putBoolean("soft", true);
		s.cue("ride", tag);
	}

	private static void keep(VoyageSession s, Vec3 at, float yaw) {
		s.count("speeder.x", (int) Math.round(at.x * 10.0));
		s.count("speeder.y", (int) Math.round(at.y * 10.0));
		s.count("speeder.z", (int) Math.round(at.z * 10.0));
		s.count("speeder.yaw", Math.floorMod(Math.round(yaw), 360));
	}

	/** Lets the speeder stand where it was left, with the thing to use it. */
	private static void show(VoyageSession s, Riding r) {
		if (r.parked || r.on || !s.has("has.speeder") || s.count("speeder.y") == 0) {
			return;
		}

		r.parked = true;
		Vec3 at = new Vec3(s.count("speeder.x") / 10.0, s.count("speeder.y") / 10.0, s.count("speeder.z") / 10.0);
		Actor actor = new Actor(SPEEDER, "speeder:" + s.count("speeder.paint"), new Where(Where.PLANET, at, s.count("speeder.yaw")));
		actor.radius = 0.8F;
		actor.height = 1.3F;
		actor.attentive = false;
		s.add(actor);

		if (r.due == null) {
			seat(s, at);
		}
	}

	/** One can get on there. */
	private static void seat(VoyageSession s, Vec3 at) {
		s.spot(new Spot(MOUNT, Where.PLANET, at.add(0.0, 0.85, 0.0)).radius(1.35F).reach(4.2F)).quest = "";
	}

	/** One can get on as soon as it is there. */
	private static void arrives(VoyageSession s, Riding r) {
		Actor actor = s.actor(SPEEDER);

		if (r.on || actor == null) {
			r.due = null;
		} else if (actor.pos().distanceTo(r.due) < NEAR) {
			seat(s, r.due);
			r.due = null;
		}
	}

	private static void stopGames(VoyageSession s, Riding r) {
		if (r.race != null) {
			r.race.stop(s);
			r.race = null;
		}

		if (r.chase != null) {
			r.chase.stop(s);
			r.chase = null;
		}
	}

	/** Ends a race or a chase without a word. */
	public static void stopGame(VoyageSession s) {
		stopGames(s, of(s));
	}

	@Override
	public void begin(VoyageSession s) {
		// (After a failure or a new start of a stage everything a session kept is gone; the client is told.)
		Riding r = of(s);
		r.on = false;
		r.way = null;
		r.then = null;
		r.due = null;
		s.player().noPhysics = false;
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "off");
		tag.putBoolean("quiet", true);
		s.cue("ride", tag);
		tag = new CompoundTag();
		tag.putString("what", "clear");
		s.cue("ride.game", tag);
		show(s, r);
	}

	@Override
	public void end(VoyageSession s) {
		Riding r = of(s);
		stopGames(s, r);

		if (r.on) {
			if (!r.boat) {
				keep(s, s.pos(), s.player().getYRot());
			}

			r.on = false;
			s.player().noPhysics = false;
			CompoundTag tag = new CompoundTag();
			tag.putString("what", "off");
			tag.putBoolean("quiet", true);
			s.cue("ride", tag);
		}
	}

	@Override
	public void tick(VoyageSession s) {
		Riding r = of(s);
		show(s, r);

		if (r.way != null) {
			comes(s, r, r.way);
		}

		if (r.waits && (r.on || !s.on(Where.PLANET) || s.pos().distanceTo(due(s)) < 4.5)) {
			r.waits = false;
			s.dirty();
		}

		if (r.due != null) {
			arrives(s, r);
		}

		if (r.race != null && !s.failing() && !r.race.tick(s)) {
			Race race = r.race;
			r.race = null;
			race.stop(s);
			race.tell(s);
		}

		if (r.chase != null && !s.failing() && !r.chase.tick(s)) {
			Chase chase = r.chase;
			r.chase = null;
			chase.stop(s);
			chase.tell(s);
		}

		Actor behind = r.with == null ? null : s.actor(r.with);

		if (behind != null && r.on) {
			// (Their place is only a rough one here: the player's client knows it exactly.)
			behind.stop();
			behind.at(new Where(s.place(), s.pos(), s.player().getYRot()));
			behind.pose = Actor.Pose.RIDE;
		}

		if (!r.on) {
			if (com.phiro.sabercraft.voyage.vehicle.Craft.onLift(s)) {
				// (A lift carries the player on their own side.)
				s.player().noPhysics = true;
				s.player().resetFallDistance();
			}

			return;
		}

		r.age++;
		ServerPlayer player = s.player();

		if (!s.on(Where.PLANET) && !s.on(Where.SPACE)) {
			off(s);
			return;
		}

		player.noPhysics = true;
		player.resetFallDistance();
		player.connection.resetFlyingTicks();

		// Where it is found if the game ends now.
		if (!r.boat && r.age % 40 == 0) {
			keep(s, s.pos(), player.getYRot());
		}
	}

	/** Where it stands or will stand. */
	private static Vec3 due(VoyageSession s) {
		return new Vec3(s.count("speeder.x") / 10.0, s.count("speeder.y") / 10.0, s.count("speeder.z") / 10.0);
	}

	@Override
	public void state(VoyageSession s, CompoundTag state) {
		if (of(s).waits && s.on(Where.PLANET)) {
			CompoundTag at = new CompoundTag();
			VoyageSession.put(at, due(s).add(0.0, 1.1, 0.0));
			state.put("speeder", at);
		}
	}

	@Override
	public boolean uses(VoyageSession s, Spot spot) {
		return spot.id.equals(MOUNT);
	}

	@Override
	public boolean use(VoyageSession s, Spot spot) {
		if (!spot.id.equals(MOUNT)) {
			return false;
		}

		Actor actor = s.actor(SPEEDER);
		Vec3 at = actor == null ? spot.at.add(0.0, -0.85, 0.0) : actor.pos();
		mount(s, false, false, at, actor == null ? s.count("speeder.yaw") : actor.yaw);
		return true;
	}

	@Override
	public boolean action(VoyageSession s, String action, String text, CompoundTag data) {
		Riding r = of(s);

		switch (action) {
			case "ride.off" -> {
				if (r.on && !r.lock) {
					boolean boat = r.boat;
					r.on = false;
					s.player().noPhysics = false;

					if (!boat) {
						// (Where it stands says the client, near where the player is.)
						Vec3 at = new Vec3(data.getDoubleOr("x", 0.0), data.getDoubleOr("y", 0.0), data.getDoubleOr("z", 0.0));
						Vec3 local = s.local(at);

						if (local.distanceTo(s.pos()) > 8.0) {
							local = s.pos();
						}

						keep(s, local, data.getFloatOr("yaw", s.player().getYRot()));
						r.parked = false;
					}

					s.dirty();
				} else if (r.on) {
					// (It asked too late: it still rides.)
					mount(s, r.boat, r.lock, s.pos(), s.player().getYRot());
				}

				return true;
			}
			case "ride.call" -> {
				call(s);
				return true;
			}
			case "ride.bump" -> {
				int id = data.getIntOr("id", -1);

				for (Actor actor : r.on && r.boat && !s.filming() ? s.actors() : java.util.List.<Actor>of()) {
					if (actor.id == id && com.phiro.sabercraft.voyage.vehicle.Floats.is(actor.look) && actor.distance(s.pos()) < 9.0) {
						Vec3 way = new Vec3(data.getDoubleOr("x", 0.0), 0.0, data.getDoubleOr("z", 0.0)).normalize();
						com.phiro.sabercraft.voyage.vehicle.Floats.push(s, actor, way, Mth.clamp(data.getDoubleOr("speed", 0.0), 0.0, 0.7));
						break;
					}
				}

				return true;
			}
			case "ride.hit" -> {
				if (r.on && !s.filming()) {
					float hard = Mth.clamp(data.getFloatOr("speed", 0.0F), 0.0F, 2.0F) - 0.75F;

					// (In a race a wall costs time enough.)
					if (hard > 0.0F && r.race == null && !s.has("up.speeder.shield")) {
						s.player().hurtServer(s.level(), s.level().damageSources().flyIntoWall(), hard * 5.0F);
					}
				}

				return true;
			}
			default -> {
				if (r.race != null && r.race.action(s, action)) {
					if (r.race.restarts()) {
						Race race = r.race;
						s.fade(0, 8, 12, "");
						race.stop(s);
						r.race = race.again(s);
					}

					return true;
				}

				return r.chase != null && r.chase.action(s, action);
			}
		}
	}
}
