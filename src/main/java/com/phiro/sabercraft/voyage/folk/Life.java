package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.People;
import com.phiro.sabercraft.voyage.Room;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the life of the coast in one session: who is where, and what goes on among them. */
public final class Life {
	/** Hears of everybody who takes fright, and at what (for the tests). */
	public static java.util.function.@Nullable Consumer<String> told;
	/** Everyone, by the name of their actor. */
	final Map<String, Soul> souls = new LinkedHashMap<>();
	/** Who has which place. (Asked by where it is, not by its name: one bench has several names.) */
	private final Map<Soul, Place> taken = new HashMap<>();
	/** Those who sit on what somebody carries. */
	private final Map<String, Day.On> riders = new HashMap<>();
	/** So near to each other two places (or a place and somebody who stands there) are the same one. */
	private static final double ROOM = 0.6;
	/** The same for two who both stand. */
	private static final double STANDS = 0.8;
	/** The same beside somebody who holds their arms over their head: their elbows stick out. */
	private static final double COWERS = 1.45;
	final Crowd crowd = new Crowd(this);
	final Minds minds = new Minds(this);
	final Chatter chatter = new Chatter(this);
	final Watch watch = new Watch(this);
	private final Doors doors = new Doors();

	/** Places somebody found no way to, and when to try again. */
	private final Map<String, Integer> barred = new HashMap<>();

	/** Told by quests: nobody without a name; everyone in their houses. */
	public boolean quiet;
	public boolean alarm;
	/** How many without a name there may be (-1: as the hour and the place have it). */
	public int most = -1;

	/** A bout for fun goes on: nobody runs from it. */
	boolean sport;

	/** Ticks since the player came to where they are all at once (what is set up then is not seen coming). */
	int fresh;
	private @Nullable Vec3 before;
	private String placeBefore = "";
	private double hourBefore = Double.NaN;
	private boolean stage = true;
	private long nanos;
	private long worst;
	private int counted;

	private static volatile boolean ready;
	private static volatile boolean asked;

	/** Reads and places everything ahead of time (not on the server's thread: it takes a moment). */
	public static void prepare() {
		Day.all();
		Loop.all();
		Talks.people();
		Chatter.written();
		Crowd.doors();
		Happenings.prepare();
		ready = true;
	}

	/** Whether everything is read; asks for it otherwise. */
	private static boolean ready() {
		if (!ready && !asked) {
			asked = true;
			Streets.later(Life::prepare);
		}

		return ready;
	}

	public static Life of(VoyageSession s) {
		return s.data(Life.class, Life::new);
	}

	public Collection<Soul> souls() {
		return this.souls.values();
	}

	public @Nullable Soul soul(String key) {
		return this.souls.get(key);
	}

	// --- The day --------------------------------------------------------------------------------------------------

	/** Everyone with a name is where they should be now. */
	public void begin(VoyageSession s) {
		this.fresh = 0;
		this.hourBefore = s.hour();

		if (!ready()) {
			return;
		}

		for (String who : Day.all().keySet()) {
			this.cast(s, who, true);
		}
	}

	/** Makes sure someone with a name is about if they should be, and only then. */
	private void cast(VoyageSession s, String who, boolean now) {
		Day day = Day.of(s, who);
		Soul soul = this.souls.get(who);
		Actor actor = s.actor(who);

		if (Day.still(who)) {
			if (day != null && day.on() != null || actor != null && this.riders.containsKey(who)) {
				this.seat(s, who, day, actor, now);
			} else {
				this.lay(s, who, day, actor, now);
			}

			return;
		}

		if (soul != null && actor != soul.a) {
			// (A quest made another of them, or gave them back for good.)
			this.forget(soul);
			soul = null;
		}

		if (day == null) {
			if (soul != null && !soul.lent && (now || this.unseen(s, soul.a.where()))) {
				this.forget(soul);
				s.remove(soul.a);
			}

			return;
		}

		if (soul == null) {
			if (actor != null) {
				// Somebody else's for now: taken over as soon as they are done with them.
				if (!actor.quest.isEmpty() || actor.brain != null) {
					return;
				}
			}

			Place home = day.home();
			Day.Entry entry = day.entry(s);
			Stop first = entry == null ? null : this.first(s, entry, who);
			Place place = first != null ? first.place() : home;

			if (place == null) {
				return;
			}

			if (actor == null) {
				if (!now && !this.unseen(s, place.where())) {
					if (home == null || !this.unseen(s, home.where())) {
						return;
					}

					place = home;
					first = null;
				}

				actor = People.make(who, place.where());

				if (!day.look().isEmpty()) {
					actor.look = day.look();
				} else {
					s.dress(actor);
				}

				s.add(actor);
				actor.quest = "";
			}

			soul = new Soul(actor, true);
			this.souls.put(who, soul);
			actor.talks = true;
			soul.day = day;
			soul.speed = day.speed();

			if (Walker.near(actor.pos(), place.at(), 0.1)) {
				if (first == null) {
					this.puts(s, soul, place);
				} else {
					soul.walker.put(place);
					this.take(s, soul, place);
				}

				if (first != null && entry != null) {
					soul.entry = entry;
					soul.stops = entry.stops();
					this.arrived(s, soul, first);
				}
			}

			return;
		}

		if (soul.day != day) {
			soul.day = day;
			soul.speed = day.speed();
			soul.entry = null;
		}
	}

	/** A thing that lies about on some days: laid there and taken away while nobody looks. */
	private void lay(VoyageSession s, String who, @Nullable Day day, @Nullable Actor there, boolean now) {
		Place home = day == null ? null : day.home();

		if (home == null) {
			if (there != null && (now || this.unseen(s, there.where()))) {
				s.remove(there);
			}
		} else if (there == null && (now || this.unseen(s, home.where()))) {
			Actor thing = new Actor(who, day.look(), home.where());
			thing.roll = day.lies();
			thing.attentive = false;
			thing.talks = false;
			s.add(thing);
			thing.quest = "";
		}
	}

	/** Somebody small on a beam another one carries: up there while that one has it on the shoulder, let down when they put it away. */
	private void seat(VoyageSession s, String who, @Nullable Day day, @Nullable Actor there, boolean now) {
		Day.On on = day == null ? null : day.on();
		Soul under = on == null ? null : this.souls.get(on.who());
		boolean up = under != null && !under.lent && !under.a.hidden && under.entry != null
				&& under.entry.stops().stream().allMatch(stop -> stop.gait().held().equals(on.held()));

		if (up && there == null) {
			if (now || this.unseen(s, under.a.where())) {
				Actor rider = new Actor(who, day.look(), under.a.where());
				rider.height = 1.2F;
				rider.radius = 0.25F;
				rider.scale = 0.74F;
				rider.pose = Actor.Pose.SIT;
				rider.attentive = false;
				rider.close(on.who());
				s.add(rider);
				rider.quest = "";
				this.riders.put(who, on);
				this.ride(s);
			}
		} else if (!up && there != null) {
			if (now || this.unseen(s, there.where())) {
				this.riders.remove(who);
				s.remove(there);
			} else if (there.pose == Actor.Pose.SIT) {
				// (Down on their own feet, beside who carried them.)
				double floor = s.ways(there.place).floor(there.x, there.y, there.z, 3.0);
				there.at(new Where(there.place, new Vec3(there.x, Double.isNaN(floor) ? under == null ? there.y : under.a.y : floor, there.z), there.yaw));
				there.pose(Actor.Pose.STAND).act("").close();
			}
		}
	}

	/** Keeps those who are carried where they sit. */
	private void ride(VoyageSession s) {
		for (Map.Entry<String, Day.On> entry : this.riders.entrySet()) {
			Actor rider = s.actor(entry.getKey());
			Day.On on = entry.getValue();
			Actor under = s.actor(on.who());

			if (rider == null || under == null || rider.pose != Actor.Pose.SIT) {
				continue;
			}

			Where at = under.where().step(-on.right(), on.up(), on.ahead());
			rider.x = at.at().x;
			rider.y = at.at().y;
			rider.z = at.at().z;
			rider.yaw = under.yaw + on.turn();
			rider.headYaw = rider.yaw;

			if ((s.time() + rider.id * 37) % 130 == 0) {
				rider.act(new String[] {"laugh", "wave", "", "point"}[s.random.nextInt(4)]);
			}
		}
	}

	private @Nullable Stop first(VoyageSession s, Day.Entry entry, String who) {
		int from = Math.floorMod(who.hashCode() + (int) (s.hour() * 3.0), entry.stops().size());

		for (int i = 0; i < entry.stops().size(); i++) {
			Stop stop = entry.stops().get((from + i) % entry.stops().size());

			if (stop.fits(s) && !this.isTaken(s, stop.place(), who)) {
				return stop;
			}
		}

		return null;
	}

	boolean unseen(VoyageSession s, Where where) {
		return !where.place().equals(s.place()) || this.fresh > 0 && this.fresh < 9 || !Sight.seen(s, where.at());
	}

	void forget(Soul soul) {
		this.leave(soul);
		this.souls.remove(soul.key, soul);
	}

	/** Gives up the place it had. */
	void leave(Soul soul) {
		this.taken.remove(soul);
	}

	/** Has a place kept for them, and gives up the one before. False: somebody else has it, or stands there. */
	boolean take(VoyageSession s, Soul soul, Place place) {
		if (this.isTaken(s, place, soul.key)) {
			return false;
		}

		this.taken.put(soul, place);
		return true;
	}

	/** Whether somebody other than {@code who} has that place, or is there. */
	boolean isTaken(VoyageSession s, Place place, String who) {
		for (Map.Entry<Soul, Place> entry : this.taken.entrySet()) {
			if (!entry.getKey().key.equals(who) && same(entry.getValue().where(), entry.getValue().kind() == Place.Kind.STAND, place)) {
				return true;
			}
		}

		return this.blocked(s, place) || this.somebody(s, place, who) != null;
	}

	/** Whether something solid stands there now that does not at other times (barricades, rubble, what a quest has put down), or what bore one there is gone. */
	private boolean blocked(VoyageSession s, Place place) {
		if (Ground.gone(Streets.shown(s), place)) {
			return true;
		}

		Vec3 at = place.at();

		if (place.kind() != Place.Kind.STAND || !Where.PLANET.equals(place.where().place()) || !s.on(Where.PLANET) || !s.ways(Where.PLANET).loaded(at.x, at.z)) {
			return false;
		}

		Vec3 world = s.world(at);
		return !s.level(Where.PLANET).noCollision(new AABB(world.x - 0.18, world.y + 0.3, world.z - 0.18, world.x + 0.18, world.y + 1.5, world.z + 0.18));
	}

	private static boolean same(Where one, boolean stands, Place place) {
		Vec3 at = place.at();
		// (Seats are closer to each other than two who stand can be.)
		double room = stands && place.kind() == Place.Kind.STAND ? STANDS : ROOM;
		return one.place().equals(place.where().place()) && Math.abs(one.at().y - at.y) < 1.3 && Math.hypot(one.at().x - at.x, one.at().z - at.z) < room;
	}

	/** Whom a quest, a small event or anything else but their own day has put there, or null. */
	private @Nullable Actor somebody(VoyageSession s, Place place, String who) {
		for (Actor actor : s.actors()) {
			if (actor.key.equals(who) || actor.hidden || actor.walking() || actor.down() || Day.still(actor.key) || !same(actor.where(), actor.pose == Actor.Pose.STAND, place)) {
				continue;
			}

			Soul soul = this.souls.get(actor.key);

			if (soul == null || soul.lent || soul.kept) {
				return actor;
			}
		}

		return null;
	}

	/** Where one can stand a step beside that place, or null: nowhere (or nobody is there to see it). */
	private @Nullable Place beside(VoyageSession s, Soul soul, Place at) {
		return this.beside(s, soul, at, false);
	}

	/** {@code near}: only what lies on the same side of walls and railings. */
	private @Nullable Place beside(VoyageSession s, Soul soul, Place at, boolean near) {
		Vec3 from = at.at();
		String place = at.where().place();
		Ways ways = s.ways(place);

		if (!s.on(place) || !ways.loaded(from.x, from.z)) {
			return null;
		}

		for (double far : new double[] {0.95, 1.3, 1.8}) {
			for (int i = 0; i < 8; i++) {
				double x = from.x + Math.cos(i * Math.PI / 4.0) * far;
				double z = from.z + Math.sin(i * Math.PI / 4.0) * far;
				double floor = ways.floor(x, from.y, z, 0.3);

				if (!Double.isNaN(floor) && Crowd.even(s, ways, x, floor, z) && this.free(s, soul.a, x, floor, z) && Room.open(s, place, x, floor, z)
						&& (!near || ways.straight(from, new Vec3(x, floor, z)))) {
					return new Place(at.name() + " beside", new Where(place, new Vec3(x, floor, z), at.where().yaw()), Place.Kind.STAND);
				}
			}
		}

		return null;
	}

	/** Whoever comes to a place where others crouch or stand already goes a step aside; false: there is room, or none anywhere. */
	boolean apart(VoyageSession s, Soul soul) {
		Place at = soul.walker.at();

		if (at == null || this.free(s, soul.a, soul.a.x, soul.a.y, soul.a.z)) {
			return false;
		}

		Place beside = this.beside(s, soul, at, true);

		if (beside == null) {
			return false;
		}

		soul.walker.go(s, beside, 2.6, Stop.Acted.NONE, null);
		return true;
	}

	/** Whether nobody stands there, or so near that one would stand in the other. */
	boolean free(VoyageSession s, Actor who, double x, double y, double z) {
		for (Actor actor : s.actors()) {
			if (actor != who && !actor.hidden && !actor.down() && actor.height > 1.0F && actor.radius < 0.7F && actor.place.equals(who.place) && Math.abs(actor.y - y) < 1.3
					&& Math.hypot(actor.x - x, actor.z - z) < (actor.act.equals("cower") ? COWERS : STANDS)) {
				return false;
			}
		}

		return !s.on(who.place) || Math.abs(s.pos().y - y) >= 1.3 || Math.hypot(s.pos().x - x, s.pos().z - z) >= STANDS;
	}

	/** A quest has put somebody where they are: they get up and go on to the next place of their day (at once, where nobody sees it). */
	private void makeRoom(VoyageSession s, Soul soul, int now) {
		Place at = soul.walker.at();

		if (at == null || soul.walker.busy() || soul.kept || s.talking(soul.key) || this.somebody(s, at, soul.key) == null) {
			return;
		}

		this.leave(soul);
		this.barred.put(at.name(), now + 2400);
		soul.now = null;
		soul.held = 0;
		Place home = soul.day == null ? null : soul.day.home();

		if (home != null && this.unseen(s, soul.a.where()) && this.unseen(s, home.where()) && !this.isTaken(s, home, soul.key)) {
			soul.walker.put(home);
			this.rests(s, soul);
			this.take(s, soul, home);
		}
	}

	/** At home at once; where somebody is there already, a step beside them. */
	private void puts(VoyageSession s, Soul soul, Place home) {
		this.leave(soul);
		Place beside = this.isTaken(s, home, soul.key) ? this.beside(s, soul, home) : null;
		Place place = beside == null ? home : beside;
		soul.walker.put(place);
		this.take(s, soul, place);
	}

	/** Everyone at once where the hour has them (behind black, after a jump of the clock). */
	public void settle(VoyageSession s) {
		if (ready()) {
			// (Also those a quest brought in by itself and has just given back.)
			for (String who : Day.all().keySet()) {
				if (s.actor(who) != null) {
					this.cast(s, who, true);
				}
			}
		}

		for (Soul soul : List.copyOf(this.souls.values())) {
			if (!soul.named || s.actor(soul.key) != soul.a || this.lend(soul)) {
				continue;
			}

			this.back(soul);
			soul.mood = Soul.Mood.NONE;
			soul.held = 0;
			soul.entry = null;
			this.plan(s, soul);
			Stop stop = soul.entry == null ? null : this.first(s, soul.entry, soul.key);

			if (this.indoors(s)) {
				Place home = soul.day == null ? null : soul.day.home();

				if (home != null) {
					this.puts(s, soul, home);
					this.rests(s, soul);
					soul.now = null;
				}
			} else if (stop == null) {
				// (Every place of this hour is somebody else's.)
				if (soul.day != null && soul.day.home() != null) {
					this.puts(s, soul, soul.day.home());
					this.rests(s, soul);
					soul.now = null;
				}
			} else {
				soul.walker.put(stop.place());
				this.take(s, soul, stop.place());
				soul.next = soul.stops.indexOf(stop);
				this.arrived(s, soul, stop);
			}
		}

		this.crowd.clear(s);
		this.fresh = 0;
	}

	/** Whether everyone has to be in their houses. */
	boolean indoors(VoyageSession s) {
		return this.alarm || !s.life();
	}

	private void plan(VoyageSession s, Soul soul) {
		if (soul.day == null) {
			return;
		}

		Day.Entry entry = soul.day.entry(s);

		if (entry != soul.entry) {
			soul.entry = entry;
			soul.stops = entry == null ? List.of() : entry.stops();
			soul.next = 0;
			soul.now = null;
			soul.until = 0;
		}
	}

	// --- Every tick --------------------------------------------------------------------------------------------------

	public void tick(VoyageSession s) {
		if (!ready()) {
			this.fresh = 0;
			return;
		}

		long start = System.nanoTime();
		int now = s.time();
		Vec3 me = s.pos();

		if (this.before == null || !this.placeBefore.equals(s.place()) || me.distanceToSqr(this.before) > 400.0) {
			this.fresh = 0;
		}

		this.fresh++;
		this.before = me;
		this.placeBefore = s.place();
		double hour = s.hour();
		double jump = Double.isNaN(this.hourBefore) ? 0.0 : Math.abs(Mth.wrapDegrees((hour - this.hourBefore) * 15.0) / 15.0);
		this.hourBefore = hour;

		if (jump > 0.3) {
			this.settle(s);
		}

		if (now % 20 == 3 || this.fresh == 1) {
			for (String who : Day.all().keySet()) {
				this.cast(s, who, false);
			}

			boolean life = !this.indoors(s);

			if (life != this.stage) {
				this.stage = life;
				this.changed(s, life);
			}
		}

		for (Soul soul : this.souls.values()) {
			this.lend(soul);
		}

		this.minds.tick(s);

		for (Soul soul : List.copyOf(this.souls.values())) {
			this.soul(s, soul, now);
		}

		this.ride(s);
		this.crowd.tick(s);
		this.watch.tick(s);
		this.chatter.tick(s);
		this.doors.tick(s);

		long took = System.nanoTime() - start;
		this.nanos += took;
		this.worst = Math.max(this.worst, took);
		this.counted++;
	}

	/** The streets are given to a quest, or back to the people. */
	private void changed(VoyageSession s, boolean life) {
		for (Soul soul : List.copyOf(this.souls.values())) {
			if (soul.lent || this.lend(soul)) {
				continue;
			}

			soul.now = null;
			soul.until = 0;

			if (!life && soul.named && soul.day != null) {
				Place home = soul.day.home();

				if (home != null && this.unseen(s, soul.a.where()) && this.unseen(s, home.where())) {
					this.puts(s, soul, home);
				}
			}
		}
	}

	/** Whether a quest (or something else) has them now: from then on nobody here moves them. */
	private boolean lend(Soul soul) {
		Actor a = soul.a;

		if (a.quest.isEmpty() && a.brain == null && !a.down()) {
			return false;
		}

		if (!soul.lent) {
			soul.lent = true;
			soul.walker.elsewhere();
			soul.mood = Soul.Mood.NONE;
			soul.now = null;
			this.leave(soul);
		}

		return true;
	}

	/** A quest has given them back: on with their own day. */
	private void back(Soul soul) {
		if (soul.lent) {
			soul.lent = false;
			soul.walker.elsewhere();
			soul.entry = null;
			soul.until = 0;
			soul.held = 0;
			soul.a.talks = true;
			soul.a.attentive = true;
			soul.a.mark = 0;
			soul.a.side = Actor.Side.NEUTRAL;
			soul.a.hold(soul.holds);
		}
	}

	private void soul(VoyageSession s, Soul soul, int now) {
		Actor a = soul.a;

		if (s.actor(soul.key) != a) {
			this.forget(soul);
			return;
		}

		if (this.lend(soul)) {
			return;
		}

		this.back(soul);

		if (s.talking() && s.talking(soul.key)) {
			soul.held = Math.max(soul.held, now + 20);
		}

		if (soul.leader != null) {
			this.crowd.follow(s, soul);
			return;
		}

		soul.walker.tick(s);

		if (soul.mood != Soul.Mood.NONE) {
			this.minds.go(s, soul, now);
			return;
		}

		// (Even in the middle of a greeting: nobody stays standing in somebody else.)
		if ((now + a.id) % 10 == 0 || this.fresh < 9) {
			this.makeRoom(s, soul, now);
		}

		if (soul.held >= now) {
			return;
		}

		if (soul.kept) {
			return;
		}

		if (soul.named) {
			if ((now + a.id) % 20 == 0 || soul.entry == null) {
				this.plan(s, soul);
			}

			if (this.indoors(s)) {
				this.home(s, soul);
				return;
			}
		}

		if (soul.walker.busy() || soul.leaves) {
			return;
		}

		if (soul.now != null && !soul.now.place().equals(soul.walker.at())) {
			if (soul.walker.lost() > 1) {
				this.barred.put(soul.now.place().name(), now + 6000);
			}

			// (No way there, or something took them off it: the next one, in a moment.)
			soul.now = null;
			soul.held = now + 30;
			return;
		}

		if (soul.now == null) {
			this.next(s, soul);
		} else if (now >= soul.until && soul.stops.size() > 1) {
			soul.now = null;
			this.next(s, soul);
		} else if (now >= soul.actUntil && soul.stops.size() > 0) {
			this.act(s, soul, soul.now);
		}
	}

	private void home(VoyageSession s, Soul soul) {
		Place home = soul.day == null ? null : soul.day.home();

		if (home == null || soul.walker.busy() || home.equals(soul.walker.at())) {
			return;
		}

		this.leave(soul);
		soul.now = null;

		if (soul.walker.lost() > 1 && this.unseen(s, soul.a.where()) && this.unseen(s, home.where())) {
			// (No way there: they are home as soon as nobody looks.)
			this.puts(s, soul, home);
			this.rests(s, soul);
			return;
		}

		if (soul.walker.lost() > 3) {
			return;
		}

		soul.walker.go(s, home, this.alarm ? 3.8 : soul.speed * 1.3, Stop.Acted.NONE, () -> this.rests(s, soul));
	}

	/** Home before their time: by night they sleep, by day (and while the town is in danger) they lie awake there; whatever they were busy with has stayed where it was. */
	private void rests(VoyageSession s, Soul soul) {
		boolean lies = soul.a.pose == Actor.Pose.LIE;
		boolean sleeps = (s.hour() > 21.0 || s.hour() < 7.0) && !this.alarm && !s.active("m8");
		soul.act(new Stop.Acted(!lies ? "" : sleeps ? "sleep" : "listen", "_"));

		if (lies) {
			soul.a.held = "";
		}
	}

	/** On to the next stop of the round. */
	void next(VoyageSession s, Soul soul) {
		int n = soul.stops.size();

		for (int i = 0; i < n; i++) {
			int at = (soul.next + i) % n;
			Stop stop = soul.stops.get(at);

			if (!stop.fits(s) || this.wet(s, stop) || this.barred.getOrDefault(stop.place().name(), 0) > s.time() || !this.take(s, soul, stop.place())) {
				continue;
			}

			if (soul.loop != null && soul.loop.once() && at < soul.next) {
				break;
			}

			soul.next = at + 1;
			soul.now = stop;
			soul.until = Integer.MAX_VALUE;
			soul.actUntil = Integer.MAX_VALUE;
			soul.walker.go(s, stop.place(), stop.speed() > 0.0F ? stop.speed() : soul.speed, stop.gait(), () -> this.arrived(s, soul, stop));
			return;
		}

		// Nowhere to go: here is as good as anywhere.
		if (soul.loop != null) {
			this.crowd.home(s, soul);
			return;
		}

		soul.held = s.time() + 100;
		Place at = soul.walker.at();
		Place beside = at == null || this.somebody(s, at, soul.key) == null ? null : this.beside(s, soul, at);

		if (beside != null) {
			// (But not in somebody a quest has put there.)
			if (this.unseen(s, at.where()) && this.unseen(s, beside.where())) {
				soul.walker.put(beside);
			} else {
				soul.walker.go(s, beside, soul.speed, Stop.Acted.NONE, null);
			}
		}
	}

	/** Whether the weather keeps one from it. */
	private boolean wet(VoyageSession s, Stop stop) {
		return s.weather() > 0.7F && Where.PLANET.equals(stop.place().where().place()) && !inside(stop.place());
	}

	private static final Map<String, Boolean> INSIDE = new java.util.concurrent.ConcurrentHashMap<>();

	/** Whether a place is under a roof of its own. */
	static boolean inside(Place place) {
		return INSIDE.computeIfAbsent(place.name(), unused -> {
			if (!Where.PLANET.equals(place.where().place())) {
				return true;
			}

			OsmaraMap.Zone zone = OsmaraMap.get().zone(place.at().add(0.0, 0.6, 0.0), "in.");
			return zone != null && zone.indoors();
		});
	}

	private void arrived(VoyageSession s, Soul soul, Stop stop) {
		int now = s.time();
		soul.now = stop;
		soul.until = now + stop.stay(s.random);

		if (stop.pose() != null) {
			soul.a.pose = stop.pose();
		}

		this.act(s, soul, stop);
	}

	private void act(VoyageSession s, Soul soul, Stop stop) {
		if (soul.a.pose == Actor.Pose.LIE) {
			// (Awake in bed only where the day says so: somebody who is ill.)
			boolean awake = stop.act(s.random).act().equals("listen");
			soul.act(new Stop.Acted(awake ? "listen" : "sleep", "_"));
			soul.a.held = "";
			soul.actUntil = Integer.MAX_VALUE;
			return;
		}

		soul.act(stop.act(s.random));
		soul.actUntil = s.time() + 110 + s.random.nextInt(170);
	}

	/** Puts a soul without a name down at a stop, as if it had been there a while. */
	void there(VoyageSession s, Soul soul, Stop stop) {
		soul.walker.put(stop.place());
		this.take(s, soul, stop.place());
		this.arrived(s, soul, stop);
		soul.until = s.time() + s.random.nextInt(Math.max(1, soul.until - s.time()));
	}

	/** Whether someone who does not belong to the coast has a day here now. */
	public static boolean has(VoyageSession s, String who) {
		return Day.of(s, who) != null;
	}

	public void scare(VoyageSession s, Vec3 at, double radius, int ticks) {
		this.minds.scare(s, at, radius, ticks);
	}

	public boolean talk(VoyageSession s, Actor actor) {
		return Talks.talk(s, this, actor);
	}

	/** Whether speaking to them would bring an answer now ({@link #talk}). */
	public boolean speaks(VoyageSession s, Actor actor) {
		return Talks.speaks(s, this, actor);
	}

	// --- For quests and tests --------------------------------------------------------------------------------------------

	/** Where someone with a name would be now by themselves, or null. */
	public @Nullable Where wouldBe(VoyageSession s, String who) {
		Day day = Day.of(s, who);
		Day.Entry entry = day == null ? null : day.entry(s);
		return entry == null ? null : entry.stops().getFirst().place().where();
	}

	public List<Soul> near(VoyageSession s, double radius) {
		List<Soul> list = new ArrayList<>();
		Vec3 me = s.pos();

		for (Soul soul : this.souls.values()) {
			if (soul.a.place.equals(s.place()) && !soul.a.hidden && soul.a.distance(me) < radius) {
				list.add(soul);
			}
		}

		return list;
	}

	/** What it costs and who is about (for tests). */
	public String tell(VoyageSession s) {
		StringBuilder text = new StringBuilder(String.format(java.util.Locale.ROOT, "life at %.1f: %.3f ms a tick, worst %.2f, %d souls, %d without a name, %d people and %d animals near", s.hour(),
				this.nanos / 1.0E6 / Math.max(1, this.counted), this.worst / 1.0E6, this.souls.size(), this.crowd.size(), Crowd.actors(s, false), Crowd.actors(s, true)));
		this.nanos = 0L;
		this.worst = 0L;
		this.counted = 0;

		for (Soul soul : this.souls.values()) {
			Actor a = soul.a;
			text.append(String.format(java.util.Locale.ROOT, "%n  %-12s %-14s %s %.1f %.1f %.1f d%.0f %s %s%s%s", soul.key, a.look, a.place.equals(Where.PLANET) ? "" : a.place, a.x, a.y, a.z,
					a.place.equals(s.place()) ? a.distance(s.pos()) : -1.0, a.pose, a.act, soul.walker.busy() ? " -> " + (soul.walker.goal() == null ? "?" : soul.walker.goal().name())
							: soul.walker.at() == null ? "" : " @" + soul.walker.at().name(), (soul.lent ? " LENT " + a.quest : "") + (soul.mood == Soul.Mood.NONE ? "" : " " + soul.mood)
									+ (soul.walker.lost() > 0 ? " LOST " + soul.walker.lost() : "") + (soul.loop == null ? "" : " [" + soul.loop.id() + (soul.leaves ? ", leaves]" : "]"))));
		}

		return text.toString();
	}

	static void warn(String text) {
		SaberCraft.LOGGER.warn("Voyage life: {}", text);
	}
}
