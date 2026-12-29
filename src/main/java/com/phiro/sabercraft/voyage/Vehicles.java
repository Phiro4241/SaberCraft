package com.phiro.sabercraft.voyage;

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
	/** From so far off it comes from where it stands, if the player sees it there. */
	private static final double SEEN = 52.0;
	/** So near its place one can get on, though it still glides in. */
	private static final double NEAR = 2.5;
	/** How high it goes over what stands in its way. */
	private static final double[] LIFTS = {1.1, 3.0, 6.0};
	/** The sides it comes from when it stood far off (from beside the player first, then from behind), and how high above the ground. */
	private static final int[] SIDES = {0, 180, -25, 205, -50, 230};
	private static final double[] HEIGHTS = {3.0, 7.0, 12.0};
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
		/** Called from where the player saw it stand: where it goes as soon as it has turned that way, and how fast it turns by now. */
		@Nullable Where comes;
		float turns;
		double lift;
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
			r.comes = null;
			r.due = null;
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

	/** Calls the speeder to the player. Returns whether it came (outside, with room, not in a fight). */
	public static boolean call(VoyageSession s) {
		Riding r = of(s);

		if (!s.has("has.speeder") || r.on || !s.on(Where.PLANET) || s.filming() || s.talking() || s.failing()) {
			return false;
		}

		OsmaraMap.Zone room = OsmaraMap.get().zone(s.pos(), "");
		ServerLevel level = s.level();
		Vec3 here = s.world(s.pos());

		if (room != null && room.indoors() || !open(s, level, here)) {
			s.hint("hint.speeder.inside");
			return false;
		}

		Vec3 place = RideBody.room(level, here, s.player().getYRot(), 3.0, 9.0);

		if (place == null) {
			s.hint("hint.speeder.room");
			return false;
		}

		Vec3 to = s.local(place);
		Actor stood = s.actor(SPEEDER);
		// (Who sees it stand there sees it come from there; and whoever knows it is just behind them hears it come from there.)
		double lift = stood == null || stood.hidden || !stood.place.equals(Where.PLANET) || stood.distance(s.pos()) > SEEN ? 0.0 : lift(s, stood.pos(), to);
		Where there = lift > 0.0 ? stood.where() : null;
		float yaw = there != null ? Where.look(there.at(), to) : side(s, to, Where.look(here, place) + 90.0F);
		keep(s, to, yaw);
		r.parked = false;
		r.comes = null;
		r.due = to;
		s.unspot(MOUNT);
		show(s, r);
		Actor actor = s.actor(SPEEDER);

		if (actor != null && there != null) {
			actor.at(there);
			r.comes = new Where(Where.PLANET, to, yaw);
			r.turns = 0.0F;
			r.lift = lift;
		} else if (actor != null) {
			// It comes from a little way off, over the ground, and stops there.
			Vec3 from = afar(s, to, yaw);
			actor.at(new Where(Where.PLANET, from, yaw));
			actor.ride(Track.flight(from.x, from.y, from.z).to(44, to.x, to.y, to.z).stops().level(), null);
		}

		s.sound("voyage.speeder_loop", to, 0.8F, 1.1F);
		return true;
	}

	/** Whether somebody there is out of doors: the sky above them, or a few steps on (under a sail, a rope with laundry, a tree). */
	private static boolean open(VoyageSession s, ServerLevel level, Vec3 here) {
		Vec3 head = here.add(0.0, 1.5, 0.0);
		int sky = level.canSeeSky(BlockPos.containing(head)) ? 2 : 0;

		for (int i = 0; i < 16 && sky < 2; i++) {
			double a = Math.toRadians(i * 45.0);
			double far = i < 8 ? 2.5 : 4.5;
			Vec3 there = head.add(Math.sin(a) * far, 0.0, Math.cos(a) * far);

			if (level.canSeeSky(BlockPos.containing(there)) && Sight.clear(s, s.local(head), s.local(there))) {
				sky++;
			}
		}

		return sky >= 2;
	}

	/** How high it has to go from where it stands to the player, or 0: something is in between, and nobody sees it there. */
	private static double lift(VoyageSession s, Vec3 from, Vec3 to) {
		for (double lift : LIFTS) {
			if (Sight.clear(s, from.add(0.0, lift, 0.0), to.add(0.0, lift, 0.0))) {
				return lift;
			}
		}

		return Sight.seen(s, from.add(0.0, 0.6, 0.0)) ? LIFTS[0] : 0.0;
	}

	/** Which way it flies when it comes from far off: where nothing stands in between, if there is such a way. */
	private static float side(VoyageSession s, Vec3 to, float across) {
		for (double height : HEIGHTS) {
			for (int side : SIDES) {
				if (Sight.clear(s, from(to, across + side, height), to.add(0.0, 1.0, 0.0))) {
					return Mth.wrapDegrees(across + side);
				}
			}
		}

		return Mth.wrapDegrees(across);
	}

	/** Where it begins that way: as low as it can. */
	private static Vec3 afar(VoyageSession s, Vec3 to, float yaw) {
		for (double height : HEIGHTS) {
			Vec3 from = from(to, yaw, height);

			if (Sight.clear(s, from, to.add(0.0, 1.0, 0.0))) {
				return from;
			}
		}

		return from(to, yaw, HEIGHTS[0]);
	}

	private static Vec3 from(Vec3 to, float yaw, double height) {
		double a = Math.toRadians(yaw);
		return to.add(Math.sin(a) * 26.0, height, -Math.cos(a) * 26.0);
	}

	/** Round on the spot, off the ground, and over to the player. */
	private static void comes(VoyageSession s, Riding r, Where to) {
		Actor actor = s.actor(SPEEDER);

		if (actor == null || r.on) {
			r.comes = null;
			return;
		}

		float left = Mth.wrapDegrees(to.yaw() - actor.yaw);

		if (Math.abs(left) > 1.0F) {
			r.turns = Math.min(r.turns + 0.8F, 10.0F);
			actor.yaw += Mth.clamp(left * 0.24F, -r.turns, r.turns) + Math.signum(left) * 0.2F;
			actor.headYaw = actor.yaw;
			return;
		}

		r.comes = null;
		Vec3 at = actor.pos();
		int ticks = (int) Mth.clamp(at.distanceTo(to.at()) * 1.7, 26.0, 70.0);
		actor.ride(Track.flight(at.x, at.y, at.z).to(ticks, to.at().x, to.at().y, to.at().z).starts().stops().level().lift(0, ticks / 3, r.lift).lift(ticks - ticks / 3, ticks, -r.lift), null);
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
		r.comes = null;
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
		r.comes = null;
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

		if (r.comes != null) {
			comes(s, r, r.comes);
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
