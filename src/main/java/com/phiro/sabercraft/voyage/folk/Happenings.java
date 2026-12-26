package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: chooses the small things that happen in the streets: one at a time, some minutes apart,
 * never while a quest holds the player, those not seen yet first.
 */
public final class Happenings {
	/** Ticks between the end of one and the next. */
	private static final int LEAST = 20 * 60 * 3;
	private static final int MOST = 20 * 60 * 6;
	/** So far from it the player has turned their back on it. */
	private static final double LOST = 75.0;

	private static final List<Supplier<Happening>> ALL = List.of(Trouble.Cart::new, Trouble.Quarrel::new, Trouble.Lamp::new, Trouble.Gull::new, Trouble.Ship::new, Little.Cat::new, Little.Hide::new,
			Little.Letter::new, Little.Bottle::new, Shady.Patrol::new, Shady.Inspection::new, Shady.Thief::new, Shady.Duel::new, Late.Locked::new, Late.Singer::new);

	private @Nullable Happening now;
	private int next = -1;
	/** Things of one that is over, until nobody looks. */
	private final List<Actor> left = new ArrayList<>();
	/** The one before: not twice in a row. */
	private String last = "";

	private static volatile @Nullable List<Place> corners;

	public static Happenings of(VoyageSession s) {
		return s.data(Happenings.class, Happenings::new);
	}

	/** The names of all there are. */
	public static List<String> names() {
		return ALL.stream().map(one -> one.get().id).toList();
	}

	/** Whether one goes on (its name), or empty. */
	public String on() {
		return this.now == null ? "" : this.now.id;
	}

	/** The step of the one that goes on, or {@code none}. */
	public String step() {
		return this.now == null ? "none" : this.now.step;
	}

	/** Its step, for tests. */
	public String tell() {
		Happening now = this.now;
		return now == null ? "nothing, next in " + this.next : now.id + " step " + now.step + " age " + now.age + (now.joined ? " joined" : "") + " at " + now.middle;
	}

	/** Whether the streets are free for it. */
	private static boolean free(VoyageSession s, Life life) {
		return s.on(Where.PLANET) && s.travelRefused() == null && !s.filming() && !life.quiet && !life.indoors(s) && life.most != 0;
	}

	public void tick(VoyageSession s) {
		Life life = Life.of(s);
		int now = s.time();
		this.left.removeIf(a -> {
			if (s.actor(a.key) != a) {
				return true;
			}

			if ((now + a.id) % 10 == 0 && (!a.place.equals(s.place()) || !Sight.seen(s, a.pos()))) {
				s.remove(a);
				return true;
			}

			return false;
		});

		Happening one = this.now;

		if (one == null) {
			if (this.next < 0) {
				this.next = now + LEAST / 2 + s.random.nextInt(LEAST);
			}

			if (now >= this.next && now % 40 == 11) {
				this.next = this.choose(s, life) ? this.next : now + 200;
			}

			return;
		}

		// (A film, a stage that needs the streets, the player gone: it is given up without a word.)
		boolean gone = !s.on(Where.PLANET) || s.pos().distanceTo(one.middle) > LOST;

		if (gone || s.filming() || life.quiet || life.indoors(s) || one.age > Happening.LONGEST + 1200) {
			this.end(s, one);
			return;
		}

		one.age++;
		one.since++;
		one.errands();

		// (Shots in the streets: nobody minds a barrow then.)
		if (s.threatened() && !life.sport) {
			this.end(s, one);
			return;
		}

		if (!s.failing()) {
			one.tick();
		}

		if (one.over) {
			this.end(s, one);
		}
	}

	private void end(VoyageSession s, Happening one) {
		one.end();
		this.left.addAll(one.things);
		this.now = null;
		this.last = one.id;
		this.next = s.time() + LEAST + s.random.nextInt(MOST - LEAST);
	}

	private boolean choose(VoyageSession s, Life life) {
		// (The first steps in the town belong to the story.)
		if (!s.done("m1") || !free(s, life) || s.talking() || s.threatened() || Vehicles.riding(s) || life.fresh < 200) {
			return false;
		}

		List<Happening> can = new ArrayList<>();
		int least = Integer.MAX_VALUE;

		for (Supplier<Happening> kind : ALL) {
			Happening one = kind.get();

			if (!one.id.equals(this.last) && one.fits(s)) {
				can.add(one);
				least = Math.min(least, s.count("ev.n." + one.id));
			}
		}

		// Those seen least often first; of them any.
		while (!can.isEmpty()) {
			List<Happening> first = new ArrayList<>();

			for (Happening one : can) {
				if (s.count("ev.n." + one.id) <= least) {
					first.add(one);
				}
			}

			if (first.isEmpty()) {
				least++;
				continue;
			}

			Happening one = first.get(s.random.nextInt(first.size()));
			can.remove(one);

			if (this.start(s, life, one)) {
				return true;
			}
		}

		return false;
	}

	private boolean start(VoyageSession s, Life life, Happening one) {
		one.s = s;
		one.life = life;
		one.middle = s.pos();

		if (one.begin()) {
			this.now = one;
			s.add("ev.n." + one.id, 1);
			return true;
		}

		// (Nothing of it stays.)
		one.over = true;

		for (Soul soul : List.copyOf(one.people.values())) {
			life.crowd.gone(s, soul);
		}

		one.things.forEach(s::remove);
		one.things.clear();
		one.end();
		return false;
	}

	/** One of them at once (for tests). False: no such one, or no room for it. */
	public boolean start(VoyageSession s, String id) {
		if (this.now != null) {
			this.end(s, this.now);
		}

		for (Supplier<Happening> kind : ALL) {
			Happening one = kind.get();

			if (one.id.equals(id)) {
				return this.start(s, Life.of(s), one);
			}
		}

		return false;
	}

	/** Whether someone takes part in one: then it answers for them. */
	boolean takes(Soul soul) {
		Happening one = this.now;
		return one != null && one.people.containsKey(soul.key);
	}

	/** The player speaks to someone who takes part in one. */
	boolean talk(Soul soul) {
		Happening one = this.now;

		if (one == null || !one.people.containsKey(soul.key)) {
			return false;
		}

		one.talk(soul);
		return true;
	}

	// --- Where people come from ------------------------------------------------------------------------------------------------

	private static List<Place> corners() {
		List<Place> all = corners;

		if (all == null) {
			all = new ArrayList<>();

			for (OsmaraMap.Mark mark : OsmaraMap.get().marks()) {
				String name = mark.name();

				if (name.matches("(town|upper|mist)\\.idle\\.\\d+|town\\.gate\\.(north|south|west)|town\\.quay(\\.(north|south|plaza))?|town\\.square|town\\.terrace|town\\.slip\\.top|town\\.wash|town\\.house\\d\\.door|upper\\.house\\d\\.door")) {
					Place place = Place.of(name);

					if (place != null) {
						all.add(place);
					}
				}
			}

			corners = all;
		}

		return all;
	}

	/** Reads them ahead of time. */
	static void prepare() {
		corners();
	}

	/** A place in the streets so far from a point that the player does not see, or a room if there is none. */
	static @Nullable Place round(VoyageSession s, Life life, Vec3 near, double least, double most) {
		List<Place> all = new ArrayList<>();

		for (Place place : corners()) {
			double d = place.at().distanceTo(near);

			if (d >= least && d <= most && Math.abs(place.at().y - near.y) < 9.0) {
				all.add(place);
			}
		}

		java.util.Collections.shuffle(all, new java.util.Random(s.random.nextLong()));

		for (int i = 0; i < Math.min(14, all.size()); i++) {
			if (!Sight.seen(s, all.get(i).at())) {
				return all.get(i);
			}
		}

		return life.crowd.door(s, near);
	}

	/** Places in the streets where somebody small can hide, first those that cannot be seen from that point. One can walk up to each. */
	static List<Place> nooks(VoyageSession s, Life life, Vec3 from, double least, double most) {
		List<Place> hidden = new ArrayList<>();
		List<Place> open = new ArrayList<>();

		for (Place place : corners()) {
			double d = place.at().distanceTo(from);

			if (d >= least && d <= most && Math.abs(place.at().y - from.y) < 9.0 && !Life.inside(place) && !life.isTaken(s, place, "") && reached(s, place)) {
				(Sight.clear(s, from.add(0.0, 1.6, 0.0), place.at().add(0.0, 0.8, 0.0)) ? open : hidden).add(place);
			}
		}

		java.util.Random random = new java.util.Random(s.random.nextLong());
		java.util.Collections.shuffle(hidden, random);
		java.util.Collections.shuffle(open, random);
		hidden.addAll(open);
		return hidden;
	}

	/** Whether somebody can stand a step from it with nothing between. */
	private static boolean reached(VoyageSession s, Place place) {
		Vec3 at = place.at();

		for (int i = 0; i < 8; i++) {
			double a = i * Math.PI / 4.0;
			Vec3 one = at.add(Math.sin(a) * 1.6, 0.0, Math.cos(a) * 1.6);
			double floor = s.ways(place.where().place()).floor(one.x, one.y, one.z, 1.0);

			if (!Double.isNaN(floor)) {
				Vec3 on = new Vec3(one.x, floor, one.z);

				if (s.ways(place.where().place()).straight(on, at) && Sight.clear(s, on.add(0.0, 1.6, 0.0), at.add(0.0, 0.9, 0.0))) {
					return true;
				}
			}
		}

		return false;
	}

	/** Of those marks one at that distance from the player (unseen, if that is asked), or null. */
	static @Nullable Place near(VoyageSession s, double least, double most, boolean unseen, String... marks) {
		List<Place> all = new ArrayList<>();

		for (String mark : marks) {
			Place place = Place.of(mark);

			if (place == null) {
				continue;
			}

			double d = place.at().distanceTo(s.pos());

			if (d >= least && d <= most && Math.abs(place.at().y - s.pos().y) < 16.0) {
				all.add(place);
			}
		}

		while (!all.isEmpty()) {
			Place place = all.remove(s.random.nextInt(all.size()));

			if (!unseen || !Sight.seen(s, place.at())) {
				return place;
			}
		}

		return null;
	}
}
