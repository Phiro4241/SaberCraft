package com.phiro.sabercraft.voyage;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.vehicle.Craft;

/**
 * Phase 34: someone (or something) of the second chapter: a resident, a companion, an enemy, a
 * creature. Not an entity: the server moves it, the client draws it ({@code look} names its model).
 * Its place is in the space of the place it is in ({@link Where}).
 *
 * <p>An actor does one thing at a time: it stands, plays an {@link #act}, walks a way, or is led by
 * a {@link Brain} (fighters, creatures, companions).
 */
public final class Actor {
	/** How it holds itself. */
	public enum Pose {
		STAND, SIT, LIE, KNEEL, CROUCH, DOWN, LEAN, SWIM, RIDE, GROUND
	}

	/** Whose side it is on. */
	public enum Side {
		NEUTRAL, FRIEND, ENEMY, WILD
	}

	private static int nextId = 1;

	public final int id = nextId++;
	/** The name everything calls it by ({@code sefa}, {@code m4.guard3}): one of a kind in a session. */
	public final String key;
	/** The model, with its variant: {@code sefa}, {@code storm}, {@code fogjaw}, {@code docker:12}. */
	public String look;
	/** The text key of its name ({@code who.sefa}), empty: nameless. */
	public String name;
	public String place;
	public double x;
	public double y;
	public double z;
	public float yaw;
	/** Where it looks (world yaw), and how far up or down. */
	public float headYaw;
	public float headPitch;
	/** How it is tilted (degrees; ships, lifts, things that fall). */
	public float pitch;
	public float roll;
	public Pose pose = Pose.STAND;
	/** What it does with its hands ({@code talk}, {@code hammer}, {@code drink}...; empty: nothing), since when. */
	public String act = "";
	public long actSince;
	/** What it holds ({@code e11}, {@code lamp}, {@code saber:ff2a22}, {@code mug}...; empty: nothing). */
	public String held = "";
	public Side side = Side.NEUTRAL;
	public float health = 20.0F;
	public float maxHealth = 20.0F;
	/** Its size (1: as its model is made) and its body (half the width, the height) for hits and the crosshair. */
	public float scale = 1.0F;
	public float radius = 0.35F;
	public float height = 1.85F;
	/** Not drawn, not hit, not spoken to. */
	public boolean hidden;
	/** Whether the player can speak to it now (a conversation or a call of its own). */
	public boolean talks;
	/** Whether an answer would come now, and when that was asked last ({@link VoyageSession#speaks}). */
	boolean answers;
	int answersAt;
	/** Where it was when this tick began. */
	double beganX;
	double beganZ;
	/** Whether it turns its head to a player who stands near. */
	public boolean attentive = true;
	/** Takes no damage. */
	public boolean safe = true;
	/** Something one bumps into and can stand on (a crate, a lift): its body is a box ({@link #radius}, {@link #height}). */
	public boolean solid;
	/** A mark over it: 0 none, 1 a question, 2 noticed, 3 wants to talk (a quest), 4 a trader. */
	public int mark;
	/** Free bits for its model (lit, angry, wounded...), sent along. */
	public int state;
	/** A value for its model (0..1: a wind-up, how far a door is...), sent along. */
	public float progress;
	/** What leads it, if not a script. */
	public @Nullable Brain brain;
	/** The quest it was cast for (empty: it belongs to the world). */
	public String quest = "";
	/** The conversation it opens, when no quest has another for it (empty: {@code == <key>}, else its calls). */
	public String talk = "";
	/**
	 * Whom they are close to on purpose, by name ({@code ""}: the player): held by the hand, embraced, carried, side by side
	 * on a bench. Between all others there is always room, see {@link Room}.
	 */
	public java.util.Set<String> close = java.util.Set.of();
	/** Values of whoever leads it. */
	public final Map<String, Double> memory = new HashMap<>();

	// Walking.
	private final Deque<Vec3> way = new ArrayDeque<>();
	private @Nullable Runnable arrived;
	private float speed;
	/** Stands still on its way until somebody has caught up (set anew each time it sets off). */
	public boolean waits;
	/** How fast it moved in the last tick (blocks a tick), for the legs. */
	public float moved;
	/** How far its {@link Brain} moved it by itself in this tick (blocks; it is on no way then). */
	public float driven;
	/** Put somewhere at once since {@link Room} last looked; whoever has a {@link Brain} goes, runs, falls or is thrown there otherwise, however fast. */
	boolean put;
	/** Just sitting down or getting up: on its way between a seat and the floor before it. */
	public boolean between;
	/** What it does for a moment on top of what it is doing (the gestures a conversation tells of), or null. */
	@Nullable Show show;
	private float arriveYaw = Float.NaN;
	private int blocked;
	/** For how many ticks it has been going round somebody, see {@link Passing}. */
	int round;
	/** To which side it goes round them (1, -1; 0: not yet chosen). */
	int goesBy;
	/** Whether it gets on: ticks of walking since that was last looked at, where it was then, how often in a row it had not, and whether it has yet to do something about that. */
	int paced;
	double pacedX;
	double pacedZ;
	int stuck;
	boolean urges;
	/** For how many ticks it has waited for somebody to cross. */
	int yielded;
	private @Nullable Track track;
	private int trackAge;
	/** Hit just now: the reaction shown and since when. */
	public int react;
	public long reactSince;
	public float reactYaw;

	public Actor(String key, String look, Where where) {
		this.key = key;
		this.look = look;
		this.name = Script.has("who." + key) ? "who." + key : "";
		this.place = where.place();
		this.at(where);
	}

	// --- Where it is ---------------------------------------------------------------------------------

	public Vec3 pos() {
		return new Vec3(this.x, this.y, this.z);
	}

	public Vec3 eye() {
		return new Vec3(this.x, this.y + this.height * this.scale * 0.88, this.z);
	}

	public Where where() {
		return new Where(this.place, this.pos(), this.yaw);
	}

	public AABB box() {
		double r = this.radius * this.scale;
		return new AABB(this.x - r, this.y, this.z - r, this.x + r, this.y + this.height * this.scale, this.z + r);
	}

	/** Puts it there at once. */
	public Actor at(Where where) {
		this.stop();
		this.put = true;
		this.place = where.place();
		this.x = where.at().x;
		this.y = where.at().y;
		this.z = where.at().z;
		this.yaw = where.yaw();
		this.headYaw = where.yaw();
		this.headPitch = 0.0F;
		return this;
	}

	public double distance(Vec3 point) {
		return Math.sqrt(point.distanceToSqr(this.x, this.y, this.z));
	}

	// --- What it does --------------------------------------------------------------------------------

	/** Plays an animation until told otherwise (empty: none). */
	public Actor act(String act) {
		if (!this.act.equals(act)) {
			this.act = act;
			this.actSince = -1L;
		}

		return this;
	}

	public Actor pose(Pose pose) {
		this.pose = pose;
		return this;
	}

	/** On their feet, whatever chair, bed or wall they were met at: whoever is called away from there has something to do. */
	public Actor rise() {
		if (this.pose == Pose.SIT || this.pose == Pose.LIE || this.pose == Pose.GROUND || this.pose == Pose.LEAN) {
			this.pose = Pose.STAND;
			this.act("");
		}

		return this;
	}

	public Actor hold(String held) {
		this.held = held;
		return this;
	}

	/** How {@link #held} begins for somebody at a rope whose other end the story names: then x/y/z. */
	public static final String TIED = "hawser@";

	/** Hauls (or "hoist", "ring") at a rope that is tied there, in the place's own coordinates. */
	public Actor pulls(String act, Vec3 at) {
		return this.act(act).hold(String.format(java.util.Locale.ROOT, "%s%.2f/%.2f/%.2f", TIED, at.x, at.y, at.z));
	}

	public Actor side(Side side) {
		this.side = side;
		return this;
	}

	public Actor health(float health) {
		this.health = health;
		this.maxHealth = health;
		this.safe = false;
		return this;
	}

	public Actor body(float radius, float height) {
		this.radius = radius;
		this.height = height;
		return this;
	}

	public Actor talk(String conversation) {
		this.talk = conversation;
		this.talks = true;
		return this;
	}

	/** Close to these on purpose (see {@link #close}); none: to nobody any more. */
	public Actor close(String... keys) {
		this.close = java.util.Set.of(keys);
		return this;
	}

	public Actor named(String key) {
		this.name = key;
		return this;
	}

	public boolean down() {
		return this.pose == Pose.DOWN || this.health <= 0.0F;
	}

	/** Shows a reaction (see the client's figures), from that direction. */
	public void react(int kind, float yaw, long time) {
		this.react = kind;
		this.reactSince = time;
		this.reactYaw = yaw;
	}

	// --- Walking -------------------------------------------------------------------------------------

	/** Walks along these points (a way found, or one written by hand); then {@code arrived} is called. */
	public void walk(List<Vec3> points, float blocksPerSecond, float endYaw, @Nullable Runnable arrived) {
		this.way.clear();
		this.way.addAll(points);
		this.speed = blocksPerSecond / 20.0F;
		this.arrived = arrived;
		this.arriveYaw = endYaw;
		this.blocked = 0;
		this.paced = 0;
		this.waits = false;

		if (points.isEmpty()) {
			this.arrive();
		}
	}

	/** On the way already, but from farther off: first along these points. */
	void comesBy(List<Vec3> points) {
		List<Vec3> rest = List.copyOf(this.way);
		this.way.clear();
		this.way.addAll(points);
		this.way.addAll(rest);
	}

	public void stop() {
		this.way.clear();
		this.track = null;
		this.arrived = null;
		this.arriveYaw = Float.NaN;
		this.moved = 0.0F;
		this.waits = false;
	}

	/** Goes along a track from now on (ships, lifts); then {@code arrived} is called. */
	public Actor ride(Track track, @Nullable Runnable arrived) {
		this.stop();
		this.track = track;
		this.trackAge = 0;
		this.arrived = arrived;
		Vec3 at = track.at(0.0F);
		this.x = at.x;
		this.y = at.y;
		this.z = at.z;

		if (track.smooth()) {
			// (A ship in flight lies as it flies from the first moment on, and flies on in the next.)
			this.lie(track.way(0.0F, this.yaw));
			this.trackAge = 1;
		}

		return this;
	}

	private void lie(float[] way) {
		this.yaw = way[0];
		this.headYaw = way[0];
		this.pitch = way[1];
		this.roll = way[2];
	}

	/** How far, and where to, its track takes it in the next tick. */
	public Vec3 going() {
		return this.track == null ? Vec3.ZERO : this.track.at(this.trackAge + 1).subtract(this.track.at(this.trackAge));
	}

	/** The track it is on now, null: none. */
	public @Nullable Track track() {
		return this.track;
	}

	/** Where its track ends, at once (a film skipped). */
	public void endRide() {
		Track last = this.track;

		if (last != null) {
			this.trackAge = last.length();
			this.rideOn();

			if (this.track == last) {
				this.track = null;
				this.moved = 0.0F;
			}
		}
	}

	private void rideOn() {
		Track track = this.track;

		if (track == null) {
			return;
		}

		Vec3 at = track.at(this.trackAge);
		float[] way = track.way(this.trackAge, this.yaw);
		// (Whoever has feet walks as far as they go over the ground, and not at all in a lift or on a deck.)
		this.moved = track.carried() ? 0.0F : (float) (Craft.vessel(this.look) ? at.distanceTo(this.pos()) : Math.hypot(at.x - this.x, at.z - this.z));
		this.x = at.x;
		this.y = at.y;
		this.z = at.z;

		if (track.smooth()) {
			this.lie(way);
		} else {
			this.yaw = way[0];
			this.headYaw = way[0];
			this.pitch = Mth.approach(this.pitch, way[1], 4.0F);
			this.roll = Mth.approach(this.roll, way[2], 4.0F);
		}

		// (A ship nobody waits for does not stop in the middle of the sky: it flies on, until it is gone.)
		if (this.trackAge++ >= track.length() + (this.arrived == null ? track.beyond() : 0)) {
			Runnable then = this.arrived;
			this.track = null;
			this.arrived = null;
			this.moved = 0.0F;

			if (then != null) {
				then.run();
			}
		}
	}

	/** How fast it goes (blocks a tick) when nobody holds it up. */
	float speed() {
		return this.way.isEmpty() ? this.moved : this.speed;
	}

	public boolean walking() {
		return !this.way.isEmpty() || this.track != null;
	}

	/** For the log: how it gets past the others just now (see {@link Passing}): ticks of going round, the side, ticks of waiting, how often it was held up. */
	public String passes() {
		return this.round + "/" + this.goesBy + "/" + this.yielded + "/" + this.stuck;
	}

	/** Whether it has just stood still to let somebody cross its way (two seconds at most, see {@link Passing}). */
	public boolean lets() {
		return this.yielded > 0;
	}

	public @Nullable Vec3 goal() {
		return this.way.isEmpty() ? null : this.way.peekLast();
	}

	/** Its way ends there instead: a little beside where it was to end. */
	void endAt(Vec3 end) {
		if (!this.way.isEmpty()) {
			this.way.removeLast();
			this.way.addLast(end);
		}
	}

	/** The points of its way within that distance (for doors that open before it). */
	public List<Vec3> ahead(double distance) {
		List<Vec3> points = new java.util.ArrayList<>();
		Vec3 last = this.pos();
		double left = distance;

		for (Vec3 point : this.way) {
			left -= point.distanceTo(last);
			points.add(point);
			last = point;

			if (left < 0.0) {
				break;
			}
		}

		return points;
	}

	/** The next point of its way (there must be one). */
	Vec3 next() {
		return this.way.getFirst();
	}

	/** The first point of its way that is so far off, or its end (there must be one). */
	public Vec3 wayPoint(double far) {
		for (Vec3 point : this.way) {
			if (Math.hypot(point.x - this.x, point.z - this.z) >= far) {
				return point;
			}
		}

		return this.way.getLast();
	}

	/** Leaves out the next points of its way as long as that holds for them and the one after; never the last one. Whether it left out any. */
	boolean leaveOut(java.util.function.BiPredicate<Vec3, Vec3> which) {
		boolean any = false;

		while (this.way.size() > 1) {
			Vec3 first = this.way.removeFirst();

			if (!which.test(first, this.way.getFirst())) {
				this.way.addFirst(first);
				break;
			}

			any = true;
		}

		return any;
	}

	/** Goes by these points first (the last of them is the next one of its way). */
	void lead(List<Vec3> points) {
		for (int i = points.size() - 2; i >= 0; i--) {
			this.way.addFirst(points.get(i));
		}
	}

	/** At the end of its way, at once. */
	public void arriveNow() {
		Vec3 goal = this.goal();

		if (goal != null) {
			this.x = goal.x;
			this.y = goal.y;
			this.z = goal.z;
			this.way.clear();
			this.arrive();
		}
	}

	/** At the end of its way where it is now (somebody else has the place it wanted). */
	void arriveHere() {
		this.way.clear();
		this.arrive();
	}

	private void arrive() {
		Runnable then = this.arrived;

		if (!Float.isNaN(this.arriveYaw)) {
			this.yaw = this.arriveYaw;
			this.headYaw = this.arriveYaw;
		}

		this.stop();

		if (then != null) {
			then.run();
		}
	}

	/** One tick along its way. {@code stand}: a point it must not walk into (the player), or null. */
	void step(@Nullable Vec3 stand) {
		if (this.track != null) {
			this.rideOn();
			return;
		}

		if (this.way.isEmpty()) {
			this.moved = this.driven;
			this.driven = 0.0F;
			return;
		}

		if (this.waits) {
			this.moved = 0.0F;
			return;
		}

		double left = this.speed;
		double fromX = this.x;
		double fromZ = this.z;

		// Someone in the way: it waits a moment, then goes on past them.
		if (stand != null && this.blocked < 14) {
			Vec3 next = this.way.peekFirst();
			double dx = next.x - this.x;
			double dz = next.z - this.z;
			double length = Math.max(1.0E-4, Math.hypot(dx, dz));
			double ahead = ((stand.x - this.x) * dx + (stand.z - this.z) * dz) / length;

			// (With a barrow or a crate before one, a hand farther off.)
			if (stand.distanceToSqr(this.x, this.y, this.z) < (Room.elbows(this) ? 1.5 : 1.0) && ahead > 0.1) {
				this.blocked++;
				this.moved = 0.0F;
				return;
			}
		}

		while (left > 1.0E-5 && !this.way.isEmpty()) {
			Vec3 next = this.way.peekFirst();
			double dx = next.x - this.x;
			double dy = next.y - this.y;
			double dz = next.z - this.z;
			double flat = Math.hypot(dx, dz);

			if (flat < 0.06 && Math.abs(dy) > 0.7) {
				// A ladder: hand over hand.
				this.y += Mth.clamp(dy, -0.11, 0.1);
				this.moved = 0.09F;
				this.headYaw = Mth.approachDegrees(this.headYaw, this.yaw, 14.0F);
				return;
			}

			if (flat > 0.02) {
				float goal = (float) Math.toDegrees(Math.atan2(-dx, dz));
				this.yaw = Mth.approachDegrees(this.yaw, goal, 16.0F);
			}

			if (flat <= left) {
				this.x = next.x;
				this.y = next.y;
				this.z = next.z;
				left -= flat;
				this.way.pollFirst();
			} else {
				double share = left / flat;
				this.x += dx * share;
				this.z += dz * share;
				// Up a step quickly, down it as soon as it is over the edge.
				double rise = dy * Math.min(1.0, share * 1.6);
				this.y += dy > 0.0 ? Math.max(rise, Math.min(dy, 0.12)) : rise;
				left = 0.0;
			}
		}

		this.headYaw = Mth.approachDegrees(this.headYaw, this.yaw, 14.0F);
		this.moved = (float) Math.hypot(this.x - fromX, this.z - fromZ);

		if (this.way.isEmpty()) {
			this.arrive();
		}
	}

	/** Turns the head (and, when far round, the body too if {@code body}) towards a point. */
	public void lookAt(Vec3 point, float degreesPerTick, boolean body) {
		Vec3 eye = this.eye();
		double dx = point.x - eye.x;
		double dz = point.z - eye.z;

		if (dx * dx + dz * dz < 1.0E-4) {
			return;
		}

		float goal = (float) Math.toDegrees(Math.atan2(-dx, dz));
		float pitch = (float) -Math.toDegrees(Math.atan2(point.y - eye.y, Math.hypot(dx, dz)));

		if (body) {
			this.yaw = Mth.approachDegrees(this.yaw, goal, degreesPerTick);
		}

		float turn = Mth.clamp(Mth.wrapDegrees(goal - this.yaw), -70.0F, 70.0F);
		this.headYaw = Mth.approachDegrees(this.headYaw, this.yaw + turn, degreesPerTick);
		// (Looked for over the shoulder, further round than the neck goes: then up or down less as well.)
		pitch *= Math.max(0.0F, Mth.cos((Mth.wrapDegrees(goal - this.yaw) - turn) * Mth.DEG_TO_RAD));
		this.headPitch = Mth.approach(this.headPitch, Mth.clamp(pitch, -45.0F, 45.0F), degreesPerTick * 0.6F);
	}

	/** The head back to straight ahead. */
	public void lookAhead(float degreesPerTick) {
		this.headYaw = Mth.approachDegrees(this.headYaw, this.yaw, degreesPerTick);
		this.headPitch = Mth.approach(this.headPitch, 0.0F, degreesPerTick * 0.6F);
	}

	public double memory(String name) {
		return this.memory.getOrDefault(name, 0.0);
	}

	public void remember(String name, double value) {
		this.memory.put(name, value);
	}
}
