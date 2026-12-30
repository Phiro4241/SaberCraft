package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Folk;
import com.phiro.sabercraft.voyage.Passing;
import com.phiro.sabercraft.voyage.People;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.vehicle.Craft;

/**
 * Phase 34: the people without a name, near the player only. They come out of doors and round
 * corners, go their round for a while and go home again; nobody appears or is gone before the
 * player's eyes. Whoever goes a certain round is always the same person.
 */
public final class Crowd {
	/** So many machines among them at a time at most, and never more than one in four: one meets them everywhere, but it is a town of people. */
	private static final int DROIDS = 5;
	/** So many people near the player at most, with and without a name (animals have their own measure; whoever walks by with a name comes on top: 40 in all). */
	static final int MOST = 37;
	/** So many run to the same door before the next ones look for another. */
	private static final int ROOM = 3;
	/** That near. */
	private static final double NEAR = 52.0;
	private static final String KEY = "folk.";
	private static final double COMES = 50.0;
	private static final double GOES = 72.0;

	private final Life life;
	private final List<Soul> all = new ArrayList<>();
	private int number;
	private int others;
	/** Doors with a room behind, to come from and go to. */
	private static volatile @Nullable List<Place> doors;

	Crowd(Life life) {
		this.life = life;
	}

	int size() {
		return this.all.size();
	}

	List<Soul> all() {
		return this.all;
	}

	/** The people near the player (or the animals: {@code beasts}). */
	static int actors(VoyageSession s, boolean beasts) {
		int n = 0;
		Vec3 me = s.pos();

		for (Actor a : s.actors()) {
			if (!a.hidden && a.place.equals(s.place()) && a.distance(me) < NEAR && !thing(a.look) && a.key.startsWith("wild.") == beasts) {
				n++;
			}
		}

		return n;
	}

	private int near(VoyageSession s) {
		int n = 0;

		for (Soul soul : this.all) {
			if (soul.a.place.equals(s.place()) && soul.a.distance(s.pos()) < NEAR) {
				n++;
			}
		}

		return n;
	}

	private static boolean thing(String look) {
		return switch (Craft.kind(look)) {
			case "falcon", "xwing", "tie", "petrel", "needle", "hulk", "fence", "shuttle", "freighter", "skiff", "fogboat", "speeder", "lift", "crate", "lamp", "windwheel", "pennants" -> true;
			default -> false;
		};
	}

	/** How many there are at this hour, here. */
	private int wanted(VoyageSession s) {
		if (this.life.quiet || this.life.indoors(s) || !s.on(Where.PLANET)) {
			return 0;
		}

		String area = s.zone("area.");
		double hour = s.hour();
		double busy = hour < 5.0 ? 0.15 : hour < 7.0 ? 0.45 : hour < 8.5 ? 0.8 : hour < 17.5 ? 1.0 : hour < 19.5 ? 0.85 : hour < 22.0 ? 0.6 : hour < 23.5 ? 0.35 : 0.2;
		int most = switch (area) {
			case "area.keelhaven" -> 28;
			case "area.uppertown" -> 15;
			case "area.mistwharf" -> 14;
			case "area.names" -> 10;
			case "area.farms" -> 8;
			case "area.oldquay" -> 6;
			default -> 12;
		};

		if (s.weather() > 0.5F) {
			busy *= 0.6;
		}

		return this.life.most >= 0 ? this.life.most : (int) Math.round(most * busy);
	}

	void clear(VoyageSession s) {
		for (Soul soul : List.copyOf(this.all)) {
			if (!soul.kept && !soul.lent) {
				this.gone(s, soul);
			}
		}
	}

	void gone(VoyageSession s, Soul soul) {
		this.all.remove(soul);
		this.life.forget(soul);
		s.remove(soul.a);

		for (Soul other : List.copyOf(this.all)) {
			if (other.leader == soul) {
				this.gone(s, other);
			}
		}
	}

	void tick(VoyageSession s) {
		int now = s.time();
		int fresh = this.life.fresh;
		this.all.removeIf(soul -> this.life.soul(soul.key) != soul);

		// Who is done, or far from the player.
		for (Soul soul : List.copyOf(this.all)) {
			if (soul.kept || soul.lent || soul.leader != null || (now + soul.a.id) % 7 != 0 && fresh > 2) {
				continue;
			}

			double far = soul.a.place.equals(s.place()) ? soul.a.distance(s.pos()) : 1000.0;

			if (far > GOES && this.hidden(s, soul) || soul.leaves && !soul.walker.busy() && this.hidden(s, soul)) {
				this.gone(s, soul);
				continue;
			}

			if (!soul.leaves && soul.mood == Soul.Mood.NONE && soul.held < now
					&& (now > soul.ends || this.life.quiet || this.life.indoors(s) || soul.loop != null && !soul.loop.fits(s) && now % 3 == 0)) {
				this.home(s, soul);
			} else if (soul.leaves && !soul.walker.busy() && now % 40 == 0) {
				// (At a door, but watched: in.)
				soul.leaves = false;
				this.home(s, soul);
			}
		}

		if (now % 10 == 0 || fresh <= 1) {
			this.others = actors(s, false) - this.near(s);
		}

		int wanted = Math.min(this.wanted(s), MOST - this.others);

		if (fresh >= 2 && fresh < 9) {
			// (Behind black: all of them at once.)
			for (int i = 0; i < 6 && this.all.size() < wanted; i++) {
				this.come(s, true);
			}
		} else if (now % 9 == 4 && this.all.size() < wanted && !s.filming()) {
			this.come(s, false);
		} else if (now % 50 == 25 && this.all.size() > wanted + 2) {
			for (Soul soul : this.all) {
				if (!soul.leaves && !soul.kept && soul.leader == null) {
					this.home(s, soul);
					break;
				}
			}
		}
	}

	private boolean hidden(VoyageSession s, Soul soul) {
		if (!this.life.unseen(s, soul.a.where())) {
			return false;
		}

		for (Soul other : this.all) {
			if (other.leader == soul && !this.life.unseen(s, other.a.where())) {
				return false;
			}
		}

		return true;
	}

	/** Somebody comes on one of the rounds near the player. */
	private void come(VoyageSession s, boolean at) {
		Vec3 me = s.pos();
		OsmaraMap.Zone room = OsmaraMap.get().zone(me.add(0.0, 0.6, 0.0), "in.");
		boolean inside = room != null && room.indoors();
		List<Loop> loops = new ArrayList<>();
		List<Double> weights = new ArrayList<>();
		double sum = 0.0;
		int free = MOST - this.others - this.all.size();
		int droids = 0;

		for (Soul soul : this.all) {
			droids += soul.droid() ? 1 : 0;
		}

		boolean enough = droids >= Mth.clamp(this.wanted(s) / 4, 2, DROIDS);

		for (Loop loop : Loop.all()) {
			Stop first = loop.stops().getFirst();
			double far = first.place().at().distanceTo(me);

			if (far > COMES || enough && Folk.droid(loop.looks().getFirst()) || loop.with().size() >= free || loop.troops() && this.life.watch.rests(s) || !loop.fits(s) || this.count(loop) >= loop.most()) {
				continue;
			}

			// (Rooms fill as one comes near them; outside counts little while one sits inside.)
			boolean in = Life.inside(first.place());

			if (in && far > (inside ? 30.0 : 24.0)) {
				continue;
			}

			double weight = loop.weight() * (in == inside ? 1.0 : 0.4) * (1.25 - far / COMES);
			loops.add(loop);
			weights.add(weight);
			sum += weight;
		}

		if (loops.isEmpty()) {
			return;
		}

		double pick = s.random.nextDouble() * sum;
		int chosen = 0;

		while (chosen < loops.size() - 1 && pick > weights.get(chosen)) {
			pick -= weights.get(chosen++);
		}

		this.come(s, loops.get(chosen), at);
	}

	private int count(Loop loop) {
		int n = 0;

		for (Soul soul : this.all) {
			if (soul.loop == loop && soul.leader == null) {
				n++;
			}
		}

		return n;
	}

	/** Somebody on that round, now; null: nowhere to come from without being seen. */
	@Nullable Soul come(VoyageSession s, Loop loop, boolean at) {
		List<Stop> stops = new ArrayList<>();

		for (Stop stop : loop.stops()) {
			if (stop.fits(s) && !this.life.isTaken(s, stop.place(), "")) {
				stops.add(stop);
			}
		}

		if (stops.isEmpty()) {
			return null;
		}

		Stop start = stops.get(s.random.nextInt(stops.size()));
		Place from = start.place();
		boolean there = true;

		if (!at && !this.life.unseen(s, from.where())) {
			from = loop.looks().stream().anyMatch(kind -> kind.startsWith("lifter")) ? null : this.door(s, from.at());
			there = false;

			if (from == null) {
				return null;
			}
		}

		// (The same face on the same round each time.)
		int which = 0;

		while (this.named(loop, which)) {
			which++;
		}

		int seed = Math.floorMod((loop.id() + "#" + which).hashCode(), 9973);
		Soul soul = this.make(s, look(loop.looks().get(seed % loop.looks().size()), seed), from);
		soul.a.remember("which", which);
		soul.loop = loop;
		soul.stops = loop.stops();
		soul.speed = 1.2 + (seed % 7) * 0.07;
		soul.ends = s.time() + 2400 + s.random.nextInt(3600);

		if (there) {
			soul.next = loop.stops().indexOf(start) + 1;
			this.life.there(s, soul, start);
		}

		for (int i = 0; i < loop.with().size(); i++) {
			Soul mate = this.make(s, look(loop.with().get(i), seed + 31 * (i + 1)), from);
			mate.leader = soul;
			mate.loop = loop;
			// (Beside whoever sits they stand.)
			mate.a.pose = Actor.Pose.STAND;
			boolean squad = loop.troops();
			mate.side = squad ? (i % 2 == 0 ? 0.62 : -0.62) : i % 2 == 0 ? 0.72 : -0.72;
			mate.back = squad ? 1.1 + i / 2 * 1.3 : i < 2 ? 0.15 : 1.0;
			mate.ends = Integer.MAX_VALUE;
			this.follow(s, mate);
			mate.a.x = mate.goalX;
			mate.a.z = mate.goalZ;
		}

		return soul;
	}

	private boolean named(Loop loop, int which) {
		for (Soul soul : this.all) {
			if (soul.loop == loop && soul.leader == null && (int) soul.a.memory("which") == which) {
				return true;
			}
		}

		return false;
	}

	static String look(String kind, int seed) {
		return kind.indexOf(':') >= 0 ? kind : kind + ":" + seed % 97;
	}

	/** Makes somebody without a name, for the crowd or for a small event. */
	Soul make(VoyageSession s, String look, Place from) {
		return this.make(s, KEY + this.number++, look, from);
	}

	Soul make(VoyageSession s, String key, String look, Place from) {
		Actor a = s.cast(key, look, from.where());
		a.quest = "";
		a.name = "";
		a.talks = true;
		a.pose = from.pose();
		Soul soul = new Soul(a, false);
		soul.walker.put(from);
		this.all.add(soul);
		this.life.souls.put(a.key, soul);
		return soul;
	}

	/** Gives somebody away for good (to a fight, say): their actor stays, they are no more of the crowd. */
	void lend(Soul soul) {
		this.all.remove(soul);
		this.life.forget(soul);
	}

	/** Takes in somebody who stands about already. */
	Soul adopt(Actor a) {
		a.quest = "";
		a.name = "";
		a.talks = true;
		a.attentive = true;
		Soul soul = new Soul(a, false);
		this.all.add(soul);
		this.life.souls.put(a.key, soul);
		return soul;
	}

	/** Goes home: to the nearest door with a room behind it, and is gone there. */
	void home(VoyageSession s, Soul soul) {
		if (soul.leaves) {
			return;
		}

		if (soul.heavy() && !this.hidden(s, soul)) {
			// (No stairs and no house door for that one: it works on until nobody looks.)
			soul.ends = Math.max(soul.ends, s.time() + 100);
			return;
		}

		this.life.leave(soul);
		soul.leaves = true;
		soul.now = null;
		Place door = soul.heavy() ? null : this.nearest(soul.a.pos(), 90.0);

		if (door != null) {
			soul.walker.go(s, door, soul.speed, Stop.Acted.NONE, null);
		}
	}

	static List<Place> doors() {
		List<Place> all = doors;

		if (all == null) {
			all = new ArrayList<>();

			for (OsmaraMap.Mark mark : OsmaraMap.get().marks()) {
				String name = mark.name();

				if (name.matches("(town\\.(house[1-57-8]|cabin|cantina|medic)|upper\\.(house\\d|hall)|names|farms\\.house2?|mist\\..*)\\.in") || name.equals("town.shed.bench") || name.equals("upper.school")) {
					Place place = Place.of(name);

					if (place != null) {
						all.add(place);
					}
				}
			}

			doors = all;
		}

		return all;
	}

	/** The nearest room to run to, null: none within that. One that others have filled already is as good as farther off. */
	@Nullable Place nearest(Vec3 at, double within) {
		Place best = null;
		double least = within;

		for (Place place : doors()) {
			long there = this.life.souls().stream().filter(soul -> soul.mood == Soul.Mood.FLEE).map(soul -> soul.walker.busy() ? soul.walker.goal() : soul.walker.at())
					.filter(goal -> goal != null && goal.at().distanceToSqr(place.at()) < 9.0).count();
			double d = place.at().distanceTo(at) + Math.abs(place.at().y - at.y) * 1.5 + Math.max(0, there - ROOM) * 14.0;

			if (d < least) {
				least = d;
				best = place;
			}
		}

		return best;
	}

	/** A room near a point the player does not see into. */
	@Nullable Place door(VoyageSession s, Vec3 near) {
		List<Place> all = new ArrayList<>(doors());
		all.removeIf(place -> place.at().distanceTo(near) > 70.0 || place.at().distanceTo(s.pos()) < 5.0);
		all.sort(java.util.Comparator.comparingDouble(place -> place.at().distanceTo(near) + Math.floorMod(place.name().hashCode() + s.time() / 40, 17)));

		for (int i = 0; i < Math.min(5, all.size()); i++) {
			if (this.life.unseen(s, all.get(i).where())) {
				return all.get(i);
			}
		}

		return null;
	}

	// --- Who goes with somebody ----------------------------------------------------------------------------------------

	/** Beside or behind the one they go with, along where that one went. */
	void follow(VoyageSession s, Soul soul) {
		Soul leader = soul.leader;

		if (leader == null) {
			return;
		}

		if (this.life.soul(leader.key) != leader) {
			soul.leader = null;
			this.home(s, soul);
			return;
		}

		Actor a = soul.a;
		Actor l = leader.a;
		boolean first = soul.trail.isEmpty();
		Vec3 at = l.pos();

		if (first || soul.trail.getLast().distanceToSqr(at) > 0.04) {
			soul.trail.add(at);

			if (soul.trail.size() > 40) {
				soul.trail.removeFirst();
			}
		}

		// (Whoever leads and stands may turn to them, look about: their own place does not go round with that.)
		boolean goes = leader.walker.busy() && l.goal() != null;

		if (first) {
			soul.heading = l.yaw;
			soul.turns = 0;
		} else if (goes && soul.stood != null) {
			// (Off again: beside them on the way they take now, before they have turned to it.)
			Vec3 to = l.wayPoint(1.2);
			soul.heading = Math.hypot(to.x - at.x, to.z - at.z) > 0.3 ? Math.toDegrees(Math.atan2(at.x - to.x, to.z - at.z)) : l.yaw;
			soul.turns = 25;
		} else if (goes && soul.turns > 0 && Math.abs(Mth.wrapDegrees(l.yaw - soul.heading)) > 30.0) {
			soul.turns--;
		} else if (goes) {
			soul.heading = l.yaw;
			soul.turns = 0;
		}

		double rad = Math.toRadians(soul.heading);
		double fx = -Math.sin(rad);
		double fz = Math.cos(rad);
		// Back along its trail, then to the side.
		Vec3 base = trail(soul, at, soul.back, fx, fz);

		if (!first && (goes ? soul.stood != null : !at.equals(soul.stood))) {
			// (Come to rest, or off the other way: each stays on the side they stand on, nobody goes through another to the
			// far side. The first of them decides that for all who go along.)
			double beside = 0.0;
			boolean hand = false;

			for (Soul one : this.all) {
				if (one.leader == leader) {
					beside += ((one.a.x - at.x) * -fz + (one.a.z - at.z) * fx) * one.side;
					hand |= one.child();
				}
			}

			if (beside < 0.0 && !hand) {
				for (Soul one : this.all) {
					if (one.leader == leader) {
						one.side = -one.side;
					}
				}
			}
		}

		soul.stood = goes || first ? null : at;

		Ways ways = s.ways(Where.PLANET);
		boolean near = a.place.equals(s.place()) && ways.loaded(base.x, base.z);
		double side = soul.side;
		double x = base.x - fz * side;
		double z = base.z + fx * side;
		double floor = near ? ways.floor(x, base.y, z, 0.7) : base.y;

		if (Double.isNaN(floor) || near && goes && ways.touches(x, floor, z)) {
			// (No room beside, or something stands there, a board, a desk: close behind, one after the other.)
			double behind = 0.7;

			for (Soul one : this.all) {
				if (one == soul) {
					break;
				}

				behind += one.leader == leader && one.back <= soul.back + 0.1 ? 0.75 : 0.0;
			}

			// (Along the way they came: on a stair or round a corner there is nothing straight behind.)
			Vec3 last = trail(soul, at, soul.back + behind, fx, fz);
			x = last.x;
			z = last.z;
			floor = near ? ways.floor(x, last.y, z, 0.8) : last.y;

			if (Double.isNaN(floor)) {
				floor = last.y;
			}
		}

		if (goes) {
			soul.asideX = 0.0;
			soul.asideZ = 0.0;

			if (near) {
				// (Round those who stand along the way.)
				Vec3 clear = Passing.clear(s, a, x, floor, z, soul.back > 0.6 ? base : base.subtract(fx * 0.7, 0.0, fz * 0.7));
				x = clear.x;
				floor = clear.y;
				z = clear.z;
			}
		} else if (near && (first || (s.time() + a.id) % 10 == 0)
				&& !(even(s, ways, x + soul.asideX, floor, z + soul.asideZ) && this.life.free(s, a, x + soul.asideX, floor, z + soul.asideZ))) {
			this.aside(s, ways, soul, x, floor, z, fx, fz);
		}

		x += soul.asideX;
		z += soul.asideZ;

		if (near && (soul.asideX != 0.0 || soul.asideZ != 0.0)) {
			// (A step aside may be a step up.)
			double there = ways.floor(x, floor, z, 0.7);
			floor = Double.isNaN(there) ? floor : there;
		}

		soul.goalX = x;
		soul.goalZ = z;

		if (first) {
			a.y = floor;
			a.yaw = l.yaw;
			return;
		}

		double dx = x - a.x;
		double dz = z - a.z;
		double d = Math.hypot(dx, dz);
		double most = Math.max(0.06, l.moved * 1.35 + 0.012);

		if (d > 6.0) {
			// (Left behind: they run, where one can see it.)
			most = near && d < 24.0 && (Sight.seen(s, a.pos()) || Sight.seen(s, new Vec3(x, floor, z))) ? Math.max(most, 0.3) : d;
		}

		// (Quite up to their own place, or two stand in each other half.)
		boolean comes = goes && l.moved > 0.004F || d > 0.35;
		soul.settles = comes || soul.settles && d > 0.1;
		boolean walks = comes || soul.settles;

		if (walks && d > 0.02) {
			double step = Math.min(d, most);
			Vec3 from = a.pos();
			Vec3 next = from.add(dx / d * step, 0.0, dz / d * step);

			if (near) {
				Vec3 there = new Vec3(x, floor, z);
				next = Passing.slide(s, a, from, next, there, there);
				double close = Math.min(0.6, Math.hypot(x - l.x, z - l.z) - 0.05);
				double then = Math.hypot(next.x - l.x, next.z - l.z);

				if (l.moved >= 0.004F && then < close && then < Math.hypot(from.x - l.x, from.z - l.z)) {
					// (The one who leads comes past them, turned round where it is narrow: that one first.)
					next = from;
				}
			}

			a.x = next.x;
			a.z = next.z;
			a.driven = (float) Math.hypot(next.x - from.x, next.z - from.z);
			a.yaw = Mth.approachDegrees(a.yaw, step > 0.02 ? (float) Math.toDegrees(Math.atan2(from.x - next.x, next.z - from.z)) : (float) soul.heading, 12.0F);
			a.headYaw = Mth.approachDegrees(a.headYaw, a.yaw, 12.0F);
		}

		if (near && goes && l.moved >= 0.004F) {
			this.letBy(ways, soul, l);
		}

		// (On what is under them, not under where they are going.)
		double under = near ? ways.ground(a.x, a.y, a.z, 0.8) : floor;
		a.y += Mth.clamp((Double.isNaN(under) ? floor : under) - a.y, -0.35, 0.3);

		if (soul.held >= s.time() || soul.mood != Soul.Mood.NONE) {
			return;
		}

		if (walks) {
			String gait = soul.child() && soul.side > 0.0 && !leader.child() && !soul.loop.troops() ? "handhold" : "";
			a.act(gait);
			soul.actUntil = 0;
		} else if (s.time() >= soul.actUntil) {
			// What the others do, or something of their own.
			String[] own = soul.child() ? CHILD : soul.soldier() ? TROOP : MATE;
			a.act(own[s.random.nextInt(own.length)]);
			soul.actUntil = s.time() + 80 + s.random.nextInt(140);
			a.lookAt(l.eye(), 60.0F, !soul.soldier());
		}
	}

	/** The point so far back on the way the one before them came; where that is not known yet, straight back from there. */
	private static Vec3 trail(Soul soul, Vec3 at, double back, double fx, double fz) {
		Vec3 base = at;
		double left = back;

		for (int i = soul.trail.size() - 1; i > 0 && left > 0.0; i--) {
			Vec3 p = soul.trail.get(i);
			Vec3 q = soul.trail.get(i - 1);
			double d = p.distanceTo(q);

			if (d >= left) {
				return p.lerp(q, left / d);
			}

			left -= d;
			base = q;
		}

		return left > 0.01 ? base.subtract(fx * left, 0.0, fz * left) : base;
	}

	/** Whether one stands level there: not half in a bench or on the edge of a step. */
	static boolean even(VoyageSession s, Ways ways, double x, double y, double z) {
		for (int i = 0; i < 4; i++) {
			double floor = ways.floor(x + (i % 2 == 0 ? 0.2 : -0.2), y, z + (i < 2 ? 0.2 : -0.2), 0.7);

			if (Double.isNaN(floor) || Math.abs(floor - y) > 0.13) {
				return false;
			}
		}

		// (The ways know a bench only where it is under the middle of a block.)
		Vec3 at = s.world(new Vec3(x, y, z));
		return s.level(s.place()).noCollision(new AABB(at.x - 0.24, at.y + 0.15, at.z - 0.24, at.x + 0.24, at.y + 1.6, at.z + 0.24));
	}

	/** The one who leads has turned round and comes straight at them: out of the way, to the side they stand on. */
	private void letBy(Ways ways, Soul soul, Actor l) {
		Actor a = soul.a;
		double x = a.x - l.x;
		double z = a.z - l.z;

		if (Math.hypot(x, z) > 0.62) {
			return;
		}

		Vec3 to = l.wayPoint(1.2);
		double far = Math.hypot(to.x - l.x, to.z - l.z);
		double yaw = Math.toRadians(l.yaw);
		double fx = far > 0.3 ? (to.x - l.x) / far : -Math.sin(yaw);
		double fz = far > 0.3 ? (to.z - l.z) / far : Math.cos(yaw);

		if (x * fx + z * fz < -0.25) {
			return;
		}

		double beside = z * fx - x * fz;
		double way = Math.abs(beside) < 0.03 ? Math.signum(soul.side) : Math.signum(beside);
		double nx = a.x - fz * way * 0.075;
		double nz = a.z + fx * way * 0.075;

		if (!Double.isNaN(ways.ground(nx - fz * way * 0.25, a.y, nz + fx * way * 0.25, 0.55))) {
			a.x = nx;
			a.z = nz;
			a.driven = Math.max(a.driven, 0.075F);
		}
	}

	/** Whether no wall is between the two of them (a table may be). */
	private static boolean open(Ways ways, Vec3 from, double x, double z) {
		int steps = Math.max(1, (int) Math.ceil(Math.hypot(x - from.x, z - from.z) * 4.0));
		double y = from.y;

		for (int i = 1; i <= steps; i++) {
			y = ways.floor(from.x + (x - from.x) * i / steps, y, from.z + (z - from.z) * i / steps, 0.8);

			if (Double.isNaN(y)) {
				return false;
			}
		}

		return true;
	}

	/** Somebody stands there already (a guard at their post, say): the nearest place round the other one where nobody does. */
	private void aside(VoyageSession s, Ways ways, Soul soul, double x, double y, double z, double fx, double fz) {
		soul.asideX = 0.0;
		soul.asideZ = 0.0;

		for (double far : new double[] {0.0, 0.7, 1.1, 1.6, 2.2, 2.9}) {
			for (int i = 0; i < (far == 0.0 ? 1 : 8); i++) {
				// (Rather back or to the side than before the others.)
				double turn = Math.PI + (i % 2 == 0 ? 1 : -1) * (i + 1) / 2 * Math.PI / 4.0;
				double dx = (fx * Math.cos(turn) - fz * Math.sin(turn)) * far;
				double dz = (fz * Math.cos(turn) + fx * Math.sin(turn)) * far;
				double floor = ways.floor(x + dx, y, z + dz, 0.7);

				if (!Double.isNaN(floor) && even(s, ways, x + dx, floor, z + dz) && this.life.free(s, soul.a, x + dx, floor, z + dz)
						&& (soul.leader == null || open(ways, soul.leader.a.pos(), x + dx, z + dz))) {
					soul.asideX = dx;
					soul.asideZ = dz;
					return;
				}
			}
		}
	}

	private static final String[] CHILD = {"", "stretch", "point", "count", "hum", "dance", "wave"};
	private static final String[] TROOP = {"", "guard", "", "lookout"};
	private static final String[] MATE = {"listen", "nod", "", "crossed", "talk", "think", "laugh"};
}
