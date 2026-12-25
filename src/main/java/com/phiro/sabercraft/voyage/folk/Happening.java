package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Spot;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: something small that happens in the streets, with a beginning and an end of its own
 * ({@link Happenings} chooses when). Whoever takes part comes round a corner and goes home again;
 * the player may help, make it worse or walk by: it comes to an end anyway. What is said stands in
 * {@code res_events.txt}: conversations {@code == ev.<id>.<name>}, calls {@code == ~ev.<id>.<name>};
 * how it went is kept as {@code ev.<id>.good} or {@code ev.<id>.left} for what people say later.
 */
abstract class Happening {
	/** How long it goes on at most, whatever happens (ticks). */
	static final int LONGEST = 2400;

	final String id;
	VoyageSession s;
	Life life;
	/** Ticks since it began, and since its present step did. */
	int age;
	int since;
	String step = "";
	/** The player has something to do with it: nobody calls for them any more. */
	boolean joined;
	/** It is over: everybody goes home. */
	boolean over;
	/** Where it is. */
	Vec3 middle = Vec3.ZERO;
	final Map<String, Soul> people = new LinkedHashMap<>();
	final List<Actor> things = new ArrayList<>();
	private final List<String> spots = new ArrayList<>();
	private int called = -9999;

	Happening(String id) {
		this.id = id;
	}

	/** Whether it can be now (the hour, the story, where the player is). */
	abstract boolean fits(VoyageSession s);

	/** Begins; false: there is no room for it here just now. */
	abstract boolean begin();

	/** Every tick. */
	abstract void tick();

	/** The player speaks to someone who takes part. */
	void talk(Soul soul) {
		if (this.s.time() - soul.spoke > 30 && !this.say(soul, "busy")) {
			this.life.chatter.say(this.s, soul, "say");
		}
	}

	/** It is taken off the streets, or over: what else has to be put right. */
	void clear() {
	}

	// --- Steps --------------------------------------------------------------------------------------------------------

	void to(String step) {
		this.step = step;
		this.since = 0;
	}

	boolean is(String step) {
		return this.step.equals(step);
	}

	/** How it went: good (the player did something about it) or not. */
	void went(boolean good) {
		this.s.set("ev." + this.id + ".good", good);
		this.s.set("ev." + this.id + ".left", !good);
	}

	/** Whether that answer was given ({@code <<set tmp.ev.pay>>}); it is forgotten then. */
	boolean chose(String answer) {
		String flag = "tmp.ev." + answer;

		if (this.s.has(flag)) {
			this.s.unset(flag);
			return true;
		}

		return false;
	}

	// --- Who ------------------------------------------------------------------------------------------------------------

	/** Somebody takes part; there at once (where nobody looks). */
	@Nullable Soul person(String key, String look, @Nullable Place at) {
		if (at == null || this.s.actor(key) != null) {
			return null;
		}

		Soul soul = this.life.crowd.make(this.s, key, look, at);
		soul.kept = true;
		soul.speed = 1.5;
		this.people.put(key, soul);
		return soul;
	}

	/** Somebody comes to that place from round a corner (or stands there, if nobody can see it). */
	@Nullable Soul comes(String key, String look, @Nullable Place to, double speed, Stop.Acted gait, @Nullable Runnable then) {
		if (to == null) {
			return null;
		}

		boolean seen = Sight.seen(this.s, to.at());
		Soul soul = this.person(key, look, seen ? Happenings.round(this.s, this.life, to.at(), 12.0, 55.0) : to);

		if (soul == null) {
			return null;
		}

		if (seen) {
			soul.walker.go(this.s, to, speed, gait, then);
		} else if (then != null) {
			then.run();
		}

		return soul;
	}

	@Nullable Soul who(String key) {
		Soul soul = this.people.get(key);
		return soul != null && this.life.soul(key) == soul ? soul : null;
	}

	/** Goes there; then {@code then} (also when there is no way). */
	void go(@Nullable Soul soul, @Nullable Place to, double speed, String gait, String held, @Nullable Runnable then) {
		if (soul == null || to == null) {
			if (then != null) {
				then.run();
			}

			return;
		}

		soul.held = 0;
		soul.walker.go(this.s, to, speed, new Stop.Acted(gait, held), then);
	}

	/** Goes home, and is gone there. */
	void home(@Nullable Soul soul) {
		if (soul != null) {
			soul.kept = false;
			soul.held = 0;
			soul.leader = null;
			soul.ends = 0;
			soul.a.mark = 0;
			soul.walker.elsewhere();
			soul.a.stop();
			this.life.crowd.home(this.s, soul);
		}
	}

	/** Stands there and does that. */
	void act(@Nullable Soul soul, String act, String held) {
		if (soul != null && soul.mood == Soul.Mood.NONE) {
			soul.act(new Stop.Acted(act, held));
		}
	}

	void look(@Nullable Soul soul, Vec3 at) {
		if (soul != null && !soul.walker.busy() && soul.mood == Soul.Mood.NONE) {
			soul.face(at, 9.0F);
		}
	}

	/** Says a line of {@code ~ev.<id>.<pool>}. */
	boolean say(@Nullable Soul soul, String pool) {
		return soul != null && this.life.chatter.say(this.s, soul, "ev." + this.id + "." + pool);
	}

	/** Calls out to the player, now and then, until they come. */
	void call(@Nullable Soul soul, String pool, int every) {
		if (soul == null || this.joined || this.s.talking() || this.s.time() - this.called < every) {
			return;
		}

		double d = soul.a.distance(this.s.pos());

		if (d < 17.0 && Math.abs(soul.a.y - this.s.pos().y) < 9.0) {
			this.called = this.s.time();
			this.say(soul, pool);

			if (d < 11.0 && !soul.walker.busy()) {
				soul.face(this.s.pos(), 180.0F);
			}
		}
	}

	/** A conversation {@code == ev.<id>.<name>} with those. */
	void open(String name, @Nullable Runnable then, Soul... with) {
		this.joined = true;
		String[] keys = new String[with.length];

		for (int i = 0; i < with.length; i++) {
			keys[i] = with[i].key;
			Talks.halt(with[i], this.s.time() + 60);
		}

		this.s.talk("ev." + this.id + "." + name, () -> {
			for (Soul soul : with) {
				soul.held = this.s.time() + 10;
				soul.a.act("");
			}

			if (then != null && !this.over) {
				then.run();
			}
		}, keys);
	}

	// --- What ---------------------------------------------------------------------------------------------------------------

	/** A thing that lies or stands about while it goes on. */
	Actor thing(String key, String look, Vec3 at, float yaw) {
		Actor a = this.s.cast(key, look, new Where(Where.PLANET, at, yaw));
		a.quest = "";
		a.name = "";
		a.talks = false;
		a.attentive = false;
		a.radius = 0.4F;
		a.height = 0.7F;
		this.things.add(a);
		return a;
	}

	void drop(Actor thing) {
		this.things.remove(thing);
		this.s.remove(thing);
	}

	/** On the ground there, or null: nothing to stand on. */
	@Nullable Vec3 ground(Vec3 at, double most) {
		double floor = this.s.ways(Where.PLANET).floor(at.x, at.y, at.z, most);
		return Double.isNaN(floor) ? null : new Vec3(at.x, floor, at.z);
	}

	/** Something to use, with the words {@code use.ev.<text>}. */
	Spot spot(String name, Vec3 at, String text, int hold, Runnable then) {
		String key = "ev." + this.id + "." + name;
		this.spots.add(key);
		Spot[] made = new Spot[1];
		this.s.asQuest("", () -> made[0] = this.s.spot(key, at).text("ev." + text).hold(hold).then(unused -> then.run()));
		return made[0];
	}

	void unspot(String name) {
		this.s.unspot("ev." + this.id + "." + name);
	}

	/** Takes everything of it off the player's hands (its people go home by themselves). */
	final void end() {
		this.over = true;

		for (String spot : this.spots) {
			this.s.unspot(spot);
		}

		this.spots.clear();
		this.clear();

		for (Soul soul : List.copyOf(this.people.values())) {
			if (this.life.soul(soul.key) == soul && soul.kept) {
				this.home(soul);
			}
		}
	}

	// --- Small things --------------------------------------------------------------------------------------------------------

	double far(Vec3 at) {
		return this.s.pos().distanceTo(at);
	}

	/** Beside a place, on the ground (or the place itself). */
	Place beside(Place place, double left, double forward, float turn) {
		Place found = Place.of(place.name() + "+" + left + "," + forward + "," + turn);
		return found == null ? place : found;
	}

	/** So many steps ahead of someone. */
	static Vec3 ahead(Actor a, double by) {
		double rad = Math.toRadians(a.yaw);
		return new Vec3(a.x - Math.sin(rad) * by, a.y, a.z + Math.cos(rad) * by);
	}

	/** Pushed or held at that distance ahead of someone who walks (a barrow). */
	static void push(Actor thing, Actor a, double by) {
		Vec3 at = ahead(a, by);
		thing.x = Mth.lerp(0.5, thing.x, at.x);
		thing.z = Mth.lerp(0.5, thing.z, at.z);
		thing.y = Mth.lerp(0.4, thing.y, at.y);
		thing.yaw = Mth.approachDegrees(thing.yaw, a.yaw + 180.0F, 12.0F);
	}
}
