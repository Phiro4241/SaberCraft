package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Script;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: what people say without being asked: a call now and then ({@code ~call.<who, kind or
 * place>}), a word for the player as they pass ({@code ~greet...}), and exchanges between two of
 * them that one hears in passing ({@code == x.<name>}). Between them it is quiet.
 *
 * <pre>
 * == x.nets
 * [done:m1, !done:m8] &lt;&lt;chat docker,fisher woman quarter.quay 6-19&gt;&gt;
 * a: Dein Netz hat ein Loch. | Your net has a hole.
 * b: Mein Netz besteht aus Löchern. | My net is made of holes.
 * </pre>
 *
 * After {@code chat}: who begins, who answers (kinds, names, {@code any}), where (zones, parted by
 * commas, or {@code -}), when (hours, or {@code -}), and {@code once} or how rarely ({@code w0.5}).
 */
final class Chatter {
	private static final double HEARD = 13.0;

	/** An exchange as written. */
	private record Chat(String id, String[] one, String[] two, String[] where, double[] hours, boolean once, double weight, com.phiro.sabercraft.voyage.Cond when, List<Script.Step> steps) {
	}

	private static volatile @Nullable List<Chat> chats;

	private final Life life;
	/** When somebody may speak again. */
	private int next = 160;
	private final Map<String, Integer> said = new HashMap<>();

	// The exchange that goes on.
	private @Nullable Chat chat;
	private @Nullable Soul one;
	private @Nullable Soul two;
	private int step;
	private int wait;
	private int began;

	Chatter(Life life) {
		this.life = life;
	}

	private static List<Chat> chats() {
		List<Chat> all = chats;

		if (all == null) {
			all = new ArrayList<>();

			for (Script.Talk talk : Script.talks().values()) {
				if (!talk.id().startsWith("x.") || talk.steps().isEmpty()) {
					continue;
				}

				if (!(talk.steps().getFirst() instanceof Script.Do head) || !head.commands().getFirst().word().equals("chat")) {
					Life.warn("exchange " + talk.id() + " does not say between whom");
					continue;
				}

				Script.Command c = head.commands().getFirst();
				String hours = c.arg(3);
				double[] span = {0.0, 24.0};

				if (hours.indexOf('-') > 0) {
					span = new double[] {Double.parseDouble(hours.substring(0, hours.indexOf('-'))), Double.parseDouble(hours.substring(hours.indexOf('-') + 1))};
				}

				String rest = c.arg(4);
				all.add(new Chat(talk.id(), c.arg(0).split(","), c.arg(1).split(","), c.arg(2).equals("-") || c.arg(2).isEmpty() ? new String[0] : c.arg(2).split(","), span,
						rest.equals("once"), rest.startsWith("w") ? Double.parseDouble(rest.substring(1)) : rest.equals("once") ? 2.5 : 1.0, head.when(),
						talk.steps().subList(1, talk.steps().size())));
			}

			chats = all;
		}

		return all;
	}

	/** How many there are (for the tests). */
	static int written() {
		return chats().size();
	}

	// --- A word -------------------------------------------------------------------------------------------------------

	/** Where somebody's words for that are looked for, one after the other. */
	private static String[] pools(Soul soul, String pool) {
		// (Who has no words, or only their own, does not borrow those of the others.)
		String any = soul.key.equals("rorrak") || soul.droid() && soul.named ? "r." + soul.key : soul.droid() && !pool.contains("droid") ? "call." + soul.kind() : pool;
		return new String[] {pool + "." + soul.key, pool + "." + soul.kind(), any};
	}

	/** Whether {@link #say} would find a line. */
	boolean words(VoyageSession s, Soul soul, String pool) {
		if (soul.a.hidden) {
			return false;
		}

		for (String name : pools(soul, pool)) {
			if (s.fits(name)) {
				return true;
			}
		}

		return false;
	}

	/** Somebody says a line of a pool that fits ({@code pool.<name>}, {@code pool.<kind>}, else {@code pool}). */
	boolean say(VoyageSession s, Soul soul, String pool) {
		if (soul.a.hidden || s.filming() || !soul.a.place.equals(s.place()) || soul.a.distance(s.pos()) > 21.0) {
			return false;
		}

		for (String name : pools(soul, pool)) {
			if (Script.talk("~" + name) != null) {
				String key = s.pick(name);

				if (key != null) {
					this.speak(s, soul, key);
					return true;
				}
			}
		}

		return false;
	}

	void speak(VoyageSession s, Soul soul, String key) {
		s.bark(soul.key, key);
		soul.spoke = s.time();
		this.next = Math.max(this.next, s.time() + 90);

		if (!soul.droid()) {
			// (Not the words: only that somebody speaks there.)
			String voice = soul.child() ? "high" : switch (soul.kind()) {
				case "woman", "oda", "bexa", "sefa", "ansa", "juna", "caro", "kestrel", "mira", "tamsin", "wenna", "fisher" -> "mid";
				default -> Math.floorMod(soul.a.look.hashCode(), 3) == 0 ? "mid" : "low";
			};
			s.sound("voyage.voice_" + voice, soul.a.eye(), 0.32F, 0.92F + Math.floorMod(soul.key.hashCode(), 9) * 0.02F);
		}
	}

	// --- Every tick ----------------------------------------------------------------------------------------------------

	boolean on() {
		return this.chat != null;
	}

	/** The player speaks to one of the two: that ends it. */
	void stop(VoyageSession s, Soul soul) {
		if (soul == this.one || soul == this.two) {
			this.end(s);
		}
	}

	void tick(VoyageSession s) {
		int now = s.time();

		if (this.chat != null) {
			this.go(s, now);
			return;
		}

		if (now < this.next || now % 10 != 6 || s.talking() || s.filming() || this.life.minds.danger() || this.life.fresh < 60) {
			return;
		}

		List<Soul> near = this.life.near(s, HEARD);
		near.removeIf(soul -> !soul.free(now) || soul.kept);

		if (near.isEmpty()) {
			return;
		}

		java.util.Collections.shuffle(near, new java.util.Random(s.random.nextLong()));

		// A word for whoever passes.
		for (Soul soul : near) {
			if (soul.a.distance(s.pos()) < 3.6 && now - soul.spoke > 1200 && !soul.walker.busy() && s.random.nextInt(3) == 0 && this.faces(s, soul)) {
				if (this.say(s, soul, "greet")) {
					soul.a.lookAt(s.eye(), 30.0F, false);
					this.next = now + 200 + s.random.nextInt(260);
					return;
				}
			}
		}

		if (s.random.nextInt(5) < 3 && this.begin(s, near, now)) {
			return;
		}

		Soul soul = near.getFirst();

		if (now - soul.spoke > 900 && !soul.soldier() | s.random.nextInt(3) == 0) {
			if (this.call(s, soul)) {
				this.next = now + 180 + s.random.nextInt(320);
				return;
			}
		}

		this.next = now + 60;
	}

	private boolean faces(VoyageSession s, Soul soul) {
		Vec3 to = soul.a.eye().subtract(s.eye());
		Vec3 look = s.player().getLookAngle();
		return to.x * look.x + to.z * look.z > 0.2 * to.length() && Sight.clear(s, s.eye(), soul.a.eye());
	}

	/** Something said to nobody: by name, by kind, or as one speaks in that place. */
	private boolean call(VoyageSession s, Soul soul) {
		// (A machine mutters to itself: one has to be near, and see it.)
		if (soul.droid() && (soul.a.distance(s.pos()) > 11.0 || !Sight.clear(s, s.eye(), soul.a.eye()))) {
			return false;
		}

		List<String> pools = new ArrayList<>();
		OsmaraMap.Zone in = Where.PLANET.equals(soul.a.place) ? OsmaraMap.get().zone(soul.a.pos().add(0.0, 0.6, 0.0), "in.") : null;
		OsmaraMap.Zone quarter = Where.PLANET.equals(soul.a.place) ? OsmaraMap.get().zone(soul.a.pos(), "quarter.") : null;
		OsmaraMap.Zone area = Where.PLANET.equals(soul.a.place) ? OsmaraMap.get().zone(soul.a.pos(), "area.") : null;

		if (!soul.named && !soul.soldier() && !soul.droid() && !soul.child()) {
			for (OsmaraMap.Zone zone : new OsmaraMap.Zone[] {in, quarter, area}) {
				if (zone != null && Script.talk("~call." + zone.name().substring(zone.name().indexOf('.') + 1)) != null) {
					pools.add("call." + zone.name().substring(zone.name().indexOf('.') + 1));
				}
			}
		}

		if (Script.talk("~call." + soul.key) != null) {
			pools.add("call." + soul.key);
		} else if (Script.talk("~call." + soul.kind()) != null) {
			pools.add("call." + soul.kind());
		}

		if (pools.isEmpty()) {
			return false;
		}

		String key = s.pick(pools.get(s.random.nextInt(pools.size())));

		if (key == null) {
			return false;
		}

		this.speak(s, soul, key);
		return true;
	}

	// --- Two of them ----------------------------------------------------------------------------------------------------

	private static boolean is(Soul soul, String[] who) {
		for (String one : who) {
			if (one.equals(soul.key) || !soul.named && (one.equals(soul.kind()) || one.equals("any") && !soul.soldier() && !soul.droid() && !soul.child()
					|| one.equals("troop") && soul.soldier())) {
				return true;
			}
		}

		return false;
	}

	private static boolean there(Soul soul, String[] where) {
		if (where.length == 0) {
			return true;
		}

		if (!Where.PLANET.equals(soul.a.place)) {
			return java.util.Arrays.asList(where).contains(soul.a.place);
		}

		Vec3 at = soul.a.pos().add(0.0, 0.5, 0.0);

		for (String zone : where) {
			if (OsmaraMap.get().zone(at, zone) != null) {
				return true;
			}
		}

		return false;
	}

	private boolean begin(VoyageSession s, List<Soul> near, int now) {
		record Pair(Chat chat, Soul one, Soul two) {
		}

		List<Pair> pairs = new ArrayList<>();
		double sum = 0.0;
		double hour = s.hour();

		for (Chat chat : chats()) {
			if (hour < chat.hours[0] || hour >= chat.hours[1] || chat.once && s.has("said." + chat.id) || now - this.said.getOrDefault(chat.id, -99999) < 36000 || !chat.when.test(s)) {
				continue;
			}

			for (Soul one : near) {
				if (!is(one, chat.one) || !there(one, chat.where) || one.walker.busy() && !one.soldier()) {
					continue;
				}

				Soul two = null;

				for (Soul other : near) {
					if (other != one && is(other, chat.two) && Math.abs(other.a.y - one.a.y) < 1.5 && (two == null || other.a.distance(one.a.pos()) < two.a.distance(one.a.pos()))) {
						two = other;
					}
				}

				if (two != null && two.a.distance(one.a.pos()) < 9.0) {
					// (Who is named, and what is told once only, comes first.)
					pairs.add(new Pair(chat, one, two));
					sum += this.weight(chat);
					break;
				}
			}
		}

		if (pairs.isEmpty()) {
			return false;
		}

		double pick = s.random.nextDouble() * sum;

		for (Pair pair : pairs) {
			pick -= this.weight(pair.chat);

			if (pick <= 0.0) {
				this.start(s, pair.chat, pair.one, pair.two, now);
				return true;
			}
		}

		return false;
	}

	private double weight(Chat chat) {
		boolean named = com.phiro.sabercraft.voyage.People.all().containsKey(chat.one[0]) || com.phiro.sabercraft.voyage.People.all().containsKey(chat.two[0]);
		return chat.weight * (named ? 2.0 : 1.0);
	}

	/** Begins one by its name between two (for the tests and small events). */
	boolean start(VoyageSession s, String id, Soul one, Soul two) {
		for (Chat chat : chats()) {
			if (chat.id.equals(id)) {
				this.end(s);
				this.start(s, chat, one, two, s.time());
				return true;
			}
		}

		return false;
	}

	private void start(VoyageSession s, Chat chat, Soul one, Soul two, int now) {
		this.chat = chat;
		this.one = one;
		this.two = two;
		this.step = 0;
		this.wait = 8;
		this.began = now;
		this.said.put(chat.id, now);

		if (chat.once) {
			s.set("said." + chat.id);
		}

		one.held = now + 400;
		two.held = now + 400;
		// The one who stands freely goes to the other.
		double apart = one.a.distance(two.a.pos());

		if (apart > 2.6 && one.a.place.equals(Where.PLANET)) {
			Soul comes = two.a.pose == Actor.Pose.STAND && (!two.named || one.a.pose != Actor.Pose.STAND) ? two : one;
			Soul stays = comes == two ? one : two;

			if (comes.a.pose == Actor.Pose.STAND && comes.leader == null) {
				Vec3 way = comes.a.pos().subtract(stays.a.pos());
				double l = Math.max(0.1, Math.hypot(way.x, way.z));
				Ways ways = s.ways(Where.PLANET);
				Vec3 at = stays.a.pos().add(way.x / l * 1.35, 0.0, way.z / l * 1.35);
				double floor = ways.floor(at.x, at.y, at.z, 0.7);

				if (!Double.isNaN(floor)) {
					Vec3 goal = new Vec3(at.x, floor, at.z);
					comes.now = null;
					comes.next = Math.max(0, comes.next - 1);
					comes.walker.go(s, new Place("meet." + now, new Where(Where.PLANET, goal, Where.look(goal, stays.a.pos())), Place.Kind.STAND), 1.45, Stop.Acted.NONE, null);
				}
			}
		}
	}

	private void end(VoyageSession s) {
		int now = s.time();

		for (Soul soul : new Soul[] {this.one, this.two}) {
			if (soul != null) {
				soul.held = now + 10;

				if (soul.a.act.equals("talk") || soul.a.act.equals("listen") || soul.a.act.equals("laugh")) {
					soul.a.act("");
				}

				soul.actUntil = 0;
				soul.spoke = now;

				if (soul.leader == null && !soul.lent && soul.mood == Soul.Mood.NONE) {
					soul.walker.turnBack();
				}
			}
		}

		this.chat = null;
		this.one = null;
		this.two = null;
		this.next = now + 260 + s.random.nextInt(420);
	}

	private boolean out(VoyageSession s, @Nullable Soul soul) {
		return soul == null || soul.lent || soul.mood != Soul.Mood.NONE || this.life.soul(soul.key) != soul || soul.a.distance(s.pos()) > 24.0;
	}

	private void go(VoyageSession s, int now) {
		Soul one = this.one;
		Soul two = this.two;
		Chat chat = this.chat;

		if (chat == null || one == null || two == null || this.out(s, one) || this.out(s, two) || s.talking() || s.filming()) {
			this.end(s);
			return;
		}

		one.held = Math.max(one.held, now + 40);
		two.held = Math.max(two.held, now + 40);
		boolean comes = one.walker.busy() && !one.soldier() || two.walker.busy() && !two.soldier();

		if (comes && now - this.began < 260) {
			return;
		}

		if (one.a.distance(two.a.pos()) > 5.0 && !one.soldier()) {
			this.end(s);
			return;
		}

		this.turn(one, two);
		this.turn(two, one);

		if (--this.wait > 0) {
			return;
		}

		while (this.step < chat.steps.size()) {
			Script.Step step = chat.steps.get(this.step++);

			if (step instanceof Script.Do now0 && now0.when().test(s)) {
				s.run(now0.commands());
			} else if (step instanceof Script.Say say && say.when().test(s)) {
				Soul by = say.speaker().equals("b") || say.speaker().equals(two.key) ? two : one;
				Soul other = by == one ? two : one;
				String key = chat.id + "." + say.number();
				this.speak(s, by, key);

				if (by.a.pose != Actor.Pose.LIE && !by.soldier()) {
					by.act(new Stop.Acted("talk", by.a.held));
				}

				if (!other.soldier()) {
					other.act(new Stop.Acted("listen", other.a.held));
				}

				s.run(say.commands());
				this.wait = Film.reading(key) + 12;
				return;
			}
		}

		this.end(s);
	}

	private void turn(Soul soul, Soul other) {
		if (soul.a.pose == Actor.Pose.STAND && !soul.walker.busy() && soul.leader == null) {
			soul.face(other.a.pos(), 8.0F);
		} else if (!soul.walker.busy()) {
			soul.a.lookAt(other.a.eye(), 9.0F, false);
		}
	}
}
