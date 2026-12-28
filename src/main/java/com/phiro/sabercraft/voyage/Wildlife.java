package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.fight.Body;
import com.phiro.sabercraft.voyage.fight.Crab;

/**
 * Phase 34: the creatures of the dry sea, only near the player and never more than {@link #MOST} at
 * a time. They come and go where nobody sees it: far off, behind a hill, behind the player, in the
 * fog.
 *
 * <p>Marks: {@code herd.N} (saltstriders: they graze and wander from one to the next),
 * {@code rays.N} (at night, along the top of the fog), {@code jaws.N} (packs, at night where the fog
 * stands high), {@code crabs.N} (rocks that are none), {@code gulls.N} (they sit there by day),
 * {@code cat.N} (else they lie at the residents' idle marks in the town). What is not there is left
 * out. On nights with full fog a great singer passes far out.
 *
 * <p>For quests: {@link #quiet} (none at all for a while), {@link #startle} (something loud),
 * {@link #calm} (no packs for a while).
 */
public final class Wildlife implements Feature {
	public static final int MOST = 14;
	private static final String KEY = "wild.";

	private enum Kind {
		/** The mark's name, how near one must be for them to come, how far before they go, from where on nobody sees them come. */
		HERD("herd.", 170.0, 200.0, 115.0),
		RAYS("rays.", 120.0, 160.0, 74.0),
		JAWS("jaws.", 64.0, 112.0, 54.0),
		CRABS("crabs.", 84.0, 116.0, 56.0),
		GULLS("gulls.", 92.0, 124.0, 62.0),
		CATS("cat.", 60.0, 86.0, 36.0);

		final String marks;
		final double comes;
		final double goes;
		final double far;

		Kind(String marks, double comes, double goes, double far) {
			this.marks = marks;
			this.comes = comes;
			this.goes = goes;
			this.far = far;
		}
	}

	/** One animal. */
	private static final class Life {
		final Actor a;
		Vec3 goal = Vec3.ZERO;
		boolean goes;
		/** What it does until when; when it was frightened until when. */
		int until;
		int flees;
		double speed;
		double vy;
		float turn;
		int number;
		/** (Gulls: 0 sits, 1 flies up, 2 circles, 3 comes down. Cats: how often stroked.) */
		int mood;
		Vec3 perch = Vec3.ZERO;

		Life(Actor a, int number) {
			this.a = a;
			this.number = number;
		}
	}

	/** Those of one mark. */
	private static final class Group {
		final Kind kind;
		final String mark;
		Vec3 home;
		final List<Life> lives = new ArrayList<>();
		int until;
		String before = "";
		double turned;
		double r = 20.0;

		Group(Kind kind, String mark, Vec3 home) {
			this.kind = kind;
			this.mark = mark;
			this.home = home;
		}
	}

	private static final class Wild {
		final List<Group> groups = new ArrayList<>();
		/** Marks where nobody comes before that time. */
		final Map<String, Integer> rests = new HashMap<>();
		List<OsmaraMap.Mark> marks = List.of();
		int read = -1;
		int number;
		int packs;
		boolean quiet;
		int calm;
		@Nullable Actor singer;
		double round;
		int sings;
		float deep = 1.0F;
		long nanos;
		int ticks;
	}

	private static Wild wild(VoyageSession s) {
		return s.data(Wild.class, Wild::new);
	}

	// --- For quests ------------------------------------------------------------------------------------------------------

	/** No animals at all (a scene that has the land to itself), until told otherwise or the session is put back. */
	public static void quiet(VoyageSession s, boolean on) {
		Wild w = wild(s);
		w.quiet = on;

		if (on) {
			for (Group g : List.copyOf(w.groups)) {
				gone(s, w, g, 0);
			}

			if (w.singer != null) {
				s.remove(w.singer);
				w.singer = null;
			}
		}
	}

	/** No packs of hunters for so many ticks (they have enough of the player, or the quest has). */
	public static void calm(VoyageSession s, int ticks) {
		Wild w = wild(s);
		w.packs = Math.max(w.packs, s.time() + ticks);
	}

	/** Something loud or frightening there: whoever is near runs or flies. */
	public static void startle(VoyageSession s, Vec3 at, double radius) {
		for (Group g : wild(s).groups) {
			for (Life l : g.lives) {
				if (l.a.distance(at) < radius) {
					flee(s, g, l, at);
				}
			}
		}
	}

	/**
	 * Those of a mark are there at once, whether somebody looks or not (before a scene opens, behind a
	 * black screen). False if there is no such mark, no room for them, or they have no reason to be there now.
	 */
	public static boolean bring(VoyageSession s, String name) {
		Wild w = wild(s);
		OsmaraMap map = OsmaraMap.get();

		if (!map.hasMark(name) || !s.on(Where.PLANET)) {
			return false;
		}

		OsmaraMap.Mark mark = map.mark(name);
		Kind kind = kind(mark);
		int n = size(s, w, kind);
		return !taken(w, kind, mark) && wanted(s, kind, mark.at()) && n > 0 && count(s) + n <= MOST && come(s, w, kind, mark, n, true);
	}

	/** How many there are now (for tests and whoever is curious). */
	public static int count(VoyageSession s) {
		Wild w = wild(s);
		int n = w.singer == null ? 0 : 1;

		for (Group g : w.groups) {
			n += g.lives.size();
		}

		return n;
	}

	/** Who is there and what it costs (for tests). */
	public static String tell(VoyageSession s) {
		Wild w = wild(s);
		StringBuilder out = new StringBuilder(String.format(java.util.Locale.ROOT, "wild %d, %.3f ms a tick:", count(s), w.nanos / 1.0E6 / Math.max(1, w.ticks)));
		w.nanos = 0L;
		w.ticks = 0;

		for (Group g : w.groups) {
			out.append(' ').append(g.mark).append(" [");

			for (Life l : g.lives) {
				out.append(String.format(java.util.Locale.ROOT, "%s %.0f %.1f %.0f d%.0f %s v%.2f; ", l.a.look, l.a.x, l.a.y, l.a.z, l.a.distance(s.pos()), l.a.act, l.speed));
			}

			out.append(']');
		}

		if (w.singer != null) {
			out.append(String.format(java.util.Locale.ROOT, " singer %.0f %.1f %.0f d%.0f %s", w.singer.x, w.singer.y, w.singer.z, w.singer.distance(s.pos()), w.singer.act));
		}

		return out.toString();
	}

	// --- Coming and going ----------------------------------------------------------------------------------------------

	@Override
	public void begin(VoyageSession s) {
		for (Actor actor : List.copyOf(s.actors())) {
			if (actor.key.startsWith(KEY)) {
				s.remove(actor);
			}
		}
	}

	@Override
	public void tick(VoyageSession s) {
		Wild w = wild(s);

		if (!s.on(Where.PLANET)) {
			if (!w.groups.isEmpty()) {
				w.groups.clear();
			}

			return;
		}

		if (w.quiet) {
			return;
		}

		long from = System.nanoTime();

		if (s.time() % 10 == 0) {
			this.look(s, w);
		}

		for (int i = 0; i < w.groups.size(); i++) {
			Group g = w.groups.get(i);
			this.live(s, w, g);
		}

		this.singer(s, w);
		w.nanos += System.nanoTime() - from;
		w.ticks++;
	}

	@Override
	public void end(VoyageSession s) {
		wild(s).groups.clear();
	}

	/** Whether nobody would see something appear or go there. */
	private static boolean unseen(VoyageSession s, Vec3 at, double far) {
		Vec3 eye = s.eye();
		double distance = at.distanceTo(eye);

		if (distance > far) {
			return true;
		}

		if (distance < 22.0) {
			return false;
		}

		Vec3 look = s.player().getLookAngle();
		Vec3 to = at.subtract(eye).scale(1.0 / distance);

		// (Behind them, but not so near that they turn round at once.)
		if (distance > 30.0 && look.dot(to) < 0.1) {
			return true;
		}

		double fog = VoyageSession.tideHeight(s.tide());

		if (fog > at.y + 2.5 && (eye.y < fog && distance > 42.0 || eye.y >= fog && (fog - at.y) / Math.max(0.08, -to.y) > 34.0)) {
			return true;
		}

		Vec3 a = s.world(eye);
		Vec3 b = s.world(at.add(0.0, 1.5, 0.0));
		return s.level().clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, s.player())).getType() != HitResult.Type.MISS;
	}

	private static boolean wanted(VoyageSession s, Kind kind, Vec3 at) {
		double hour = s.hour();
		double fog = VoyageSession.tideHeight(s.tide());
		return switch (kind) {
			case HERD, CRABS -> true;
			case RAYS -> s.night() && fog > at.y + 3.0;
			case JAWS -> s.night() && fog > at.y + 2.2;
			case GULLS -> hour > 5.4 && hour < 20.4;
			case CATS -> s.life();
		};
	}

	/** Every half second: who is to come, who may go. */
	private void look(VoyageSession s, Wild w) {
		if (w.read < 0 || s.time() - w.read > 200) {
			w.read = s.time();
			w.marks = marks();
		}

		Vec3 at = s.pos();

		for (Group g : List.copyOf(w.groups)) {
			g.lives.removeIf(l -> s.actor(l.a.key) != l.a);
			double distance = g.lives.isEmpty() ? g.home.distanceTo(at) : g.lives.getFirst().a.distance(at);

			if (g.lives.isEmpty()) {
				// (Beaten or fled: that place is empty for a while.)
				w.groups.remove(g);
				w.rests.put(g.mark, s.time() + (g.kind == Kind.JAWS ? 8400 : g.kind == Kind.CRABS ? 12000 : 2400));

				if (g.kind == Kind.JAWS) {
					w.packs = Math.max(w.packs, s.time() + (s.difficulty().ordinal() == 0 ? 4800 : 3000));
				}

				continue;
			}

			boolean wanted = wanted(s, g.kind, g.home);
			boolean hidden = true;

			for (Life l : g.lives) {
				hidden &= unseen(s, l.a.pos(), g.kind.far + 8.0);
			}

			if (distance > g.kind.goes && hidden || !wanted && hidden && !(g.kind == Kind.JAWS && s.threatened() && distance < 50.0)) {
				gone(s, w, g, wanted ? 0 : 600);
			}
		}

		if (s.filming() || s.failing()) {
			return;
		}

		OsmaraMap.Mark best = null;
		Kind kind = null;
		double nearest = 1.0;

		for (OsmaraMap.Mark mark : w.marks) {
			Kind k = kind(mark);
			double distance = mark.at().distanceTo(at) / k.comes;

			if (distance < nearest && w.rests.getOrDefault(mark.name(), 0) <= s.time() && wanted(s, k, mark.at()) && !taken(w, k, mark)) {
				if (k == Kind.JAWS && (w.packs > s.time() || s.threatened() || s.talking() || s.player().getHealth() < 7.0F || !s.life() || pack(w))) {
					continue;
				}

				best = mark;
				kind = k;
				nearest = distance;
			}
		}

		if (best == null) {
			return;
		}

		int n = size(s, w, kind);

		if (count(s) + n > MOST || n == 0) {
			w.rests.put(best.name(), s.time() + 60);
			return;
		}

		if (!come(s, w, kind, best, n, false)) {
			w.rests.put(best.name(), s.time() + 40);
		}
	}

	private static Kind kind(OsmaraMap.Mark mark) {
		for (Kind kind : Kind.values()) {
			if (mark.name().startsWith(kind.marks)) {
				return kind;
			}
		}

		return Kind.CATS;
	}

	private static List<OsmaraMap.Mark> marks() {
		OsmaraMap map = OsmaraMap.get();
		List<OsmaraMap.Mark> all = new ArrayList<>();

		for (Kind kind : Kind.values()) {
			List<OsmaraMap.Mark> found = map.marks(kind.marks);

			if (kind == Kind.CATS && found.isEmpty()) {
				// The town's own places to be idle: every third belongs to a cat.
				List<OsmaraMap.Mark> idle = map.marks("town.idle.");

				for (int i = 1; i < idle.size(); i += 3) {
					all.add(idle.get(i));
				}
			}

			all.addAll(found);
		}

		return all;
	}

	private static boolean pack(Wild w) {
		for (Group g : w.groups) {
			if (g.kind == Kind.JAWS) {
				return true;
			}
		}

		return false;
	}

	private static boolean taken(Wild w, Kind kind, OsmaraMap.Mark mark) {
		for (Group g : w.groups) {
			if (g.kind == kind && (g.mark.equals(mark.name()) || kind == Kind.HERD && g.home.distanceTo(mark.at()) < 60.0)) {
				return true;
			}
		}

		return false;
	}

	private static int size(VoyageSession s, Wild w, Kind kind) {
		int free = MOST - count(s);
		int n = switch (kind) {
			case HERD -> 3 + s.random.nextInt(3);
			case RAYS -> 3 + s.random.nextInt(3);
			case JAWS -> s.difficulty().ordinal() >= 2 ? 4 + s.random.nextInt(2) : 3 + s.random.nextInt(2);
			case CRABS -> 1 + s.random.nextInt(3);
			case GULLS -> 3 + s.random.nextInt(3);
			case CATS -> 1;
		};
		// (Fewer rather than none, but no pack of two.)
		int least = kind == Kind.JAWS || kind == Kind.RAYS ? 3 : kind == Kind.HERD ? 2 : 1;
		return free >= least ? Math.min(n, free) : 0;
	}

	private static void gone(VoyageSession s, Wild w, Group g, int rest) {
		for (Life l : g.lives) {
			s.remove(l.a);
			s.unspot(l.a.key);
		}

		w.groups.remove(g);

		if (rest > 0) {
			w.rests.put(g.mark, s.time() + rest);
		}
	}

	private static boolean come(VoyageSession s, Wild w, Kind kind, OsmaraMap.Mark mark, int count, boolean seen) {
		Group g = new Group(kind, mark.name(), mark.at());
		Ways ways = s.ways(Where.PLANET);
		List<Vec3> places = new ArrayList<>();
		double wide = switch (kind) {
			case HERD -> 6.5;
			case RAYS -> 5.0;
			case JAWS -> 2.6;
			case CRABS -> 5.0;
			case GULLS -> 3.0;
			case CATS -> 0.0;
		};

		for (int i = 0; i < count; i++) {
			Vec3 found = null;

			for (int turn = 0; turn < 9 && found == null; turn++) {
				double a = s.random.nextDouble() * Math.PI * 2.0;
				double r = i == 0 && turn == 0 ? 0.0 : wide * (0.45 + s.random.nextDouble() * 0.75);
				Vec3 at = mark.at().add(Math.cos(a) * r, 0.0, Math.sin(a) * r);

				if (kind == Kind.RAYS) {
					found = new Vec3(at.x, VoyageSession.tideHeight(s.tide()) - 5.0, at.z);
					break;
				}

				if (!ways.loaded(at.x, at.z)) {
					// (The land there is not made yet: its bare height will do for a herd on the horizon.)
					if (kind != Kind.HERD) {
						return false;
					}

					found = new Vec3(at.x, OsmaraMap.get().surface(Mth.floor(at.x), Mth.floor(at.z)) + 1.0, at.z);
					break;
				}

				double floor = ways.floor(at.x, at.y, at.z, kind == Kind.GULLS || kind == Kind.CATS ? 1.4 : 5.0);

				if (Double.isNaN(floor)) {
					continue;
				}

				boolean room = true;

				for (Vec3 other : places) {
					room &= Mth.square(other.x - at.x) + Mth.square(other.z - at.z) > (kind == Kind.HERD ? 7.0 : kind == Kind.GULLS ? 0.4 : 2.6);
				}

				if (room) {
					found = new Vec3(at.x, floor, at.z);
				}
			}

			if (found != null) {
				if (!seen && !unseen(s, found, kind.far)) {
					return false;
				}

				places.add(found);
			}
		}

		if (places.isEmpty() || kind == Kind.JAWS && places.size() < 3) {
			return false;
		}

		int number = ++w.number;
		String key = KEY + mark.name() + "." + number;

		if (kind == Kind.JAWS) {
			for (Actor a : Fights.pack(s, key, "fogjaw", places.size(), new Where(Where.PLANET, places.getFirst(), mark.yaw()))) {
				a.quest = "";
				a.state |= com.phiro.sabercraft.voyage.fight.Jaw.SWIMS;
				g.lives.add(new Life(a, g.lives.size()));
			}
		} else {
			for (Vec3 at : places) {
				int i = g.lives.size();
				Where where = new Where(Where.PLANET, at, kind == Kind.GULLS || kind == Kind.CATS ? mark.yaw() : s.random.nextFloat() * 360.0F);
				int own = s.random.nextInt(60);
				Actor a = kind == Kind.CRABS ? Fights.creature(s, key + "." + i, "limecrab", where) : s.cast(key + "." + i, switch (kind) {
					case HERD -> "strider:";
					case RAYS -> "ray:";
					case GULLS -> "gull:";
					default -> "cat:";
				} + own, where);
				a.quest = "";

				if (kind != Kind.CRABS) {
					a.side = Actor.Side.WILD;
					a.attentive = false;
				}

				if (kind == Kind.HERD) {
					a.scale = i == 2 || i == 4 ? 0.62F : 0.92F + s.random.nextFloat() * 0.18F;
				} else if (kind == Kind.RAYS) {
					// An old one leads them.
					a.scale = i == 0 ? 1.75F : 1.05F + s.random.nextFloat() * 0.35F;
				}

				Life l = new Life(a, i);
				l.perch = at;
				l.until = s.time() + s.random.nextInt(60);
				g.lives.add(l);
			}
		}

		g.turned = s.random.nextDouble() * Math.PI * 2.0;
		g.until = s.time() + (kind == Kind.JAWS ? 60 : 400 + s.random.nextInt(400));
		w.groups.add(g);
		return true;
	}

	// --- Living ------------------------------------------------------------------------------------------------------------

	private void live(VoyageSession s, Wild w, Group g) {
		switch (g.kind) {
			case HERD -> this.herd(s, w, g);
			case RAYS -> this.rays(s, g);
			case GULLS -> {
				for (Life l : g.lives) {
					this.gull(s, g, l);
				}
			}
			case CATS -> {
				for (Life l : g.lives) {
					this.cat(s, g, l);
				}
			}
			case JAWS -> this.prowl(s, g);
			default -> {
				// (Crabs are led by the fights.)
			}
		}
	}

	/**
	 * A pack nobody has met yet goes through the fog, nose down, and its ways lead nearer to the player.
	 * Close by it has their scent: a howl, a moment to draw or to get to a lamp, then it comes. (From
	 * then on, and whenever it has seen the player itself, the fights lead it.)
	 */
	private void prowl(VoyageSession s, Group g) {
		int now = s.time();
		Life first = null;
		double x = 0.0;
		double z = 0.0;
		int n = 0;

		for (Life l : g.lives) {
			if (l.a.down() || !(l.a.brain instanceof com.phiro.sabercraft.voyage.fight.Jaw jaw)) {
				continue;
			}

			if (jaw.awake()) {
				g.home = l.a.pos();
				return;
			}

			first = first == null ? l : first;
			x += l.a.x;
			z += l.a.z;
			n++;
		}

		if (first == null) {
			return;
		}

		Vec3 me = s.pos();
		Vec3 pack = new Vec3(x / n, first.a.y, z / n);
		double d = Math.max(0.5, Math.hypot(me.x - pack.x, me.z - pack.z));

		if (now % 10 == 0) {
			boolean scent = d < 17.0 && Math.abs(me.y - pack.y) < 5.0 && !Lamps.safe(s, me) && s.life() && !s.talking();
			first.mood = scent ? first.mood + 1 : Math.max(0, first.mood - 1);

			if (first.mood == 9) {
				first.a.act("howl");
				s.sound("voyage.jaw_growl", first.a.eye(), 1.8F, 1.5F);
				g.until = now + 200;

				for (Life l : g.lives) {
					l.a.lookAt(s.eye(), 40.0F, true);
				}
			} else if (first.mood >= 13) {
				first.mood = 0;
				first.a.act("");
				Fights.raise(s, first.a.key.substring(0, first.a.key.lastIndexOf('.')));
				return;
			}
		}

		if (now < g.until) {
			return;
		}

		// On, in a wide bow round where the player is, a little nearer every time.
		g.until = now + 150 + s.random.nextInt(130);
		double angle = Math.atan2(pack.z - me.z, pack.x - me.x) + (s.random.nextBoolean() ? 1.0 : -1.0) * (0.35 + s.random.nextDouble() * 0.7);
		double r = Math.max(11.0, d - 5.0 - s.random.nextDouble() * 6.0);
		Vec3 to = me.add(Math.cos(angle) * r, 0.0, Math.sin(angle) * r);
		double far = Math.max(0.5, Math.hypot(to.x - pack.x, to.z - pack.z));
		double step = Math.min(1.0, 16.0 / far);
		Vec3 middle = new Vec3(pack.x + (to.x - pack.x) * step, pack.y, pack.z + (to.z - pack.z) * step);
		float yaw = (float) Math.toDegrees(Math.atan2(-(me.x - middle.x), me.z - middle.z));
		var ways = s.ways(Where.PLANET);

		for (Life l : g.lives) {
			if (l.a.brain instanceof com.phiro.sabercraft.voyage.fight.Jaw jaw && !l.a.down()) {
				double turn = l.number * 2.4 + now * 0.01;
				Vec3 own = middle.add(Math.cos(turn) * (1.5 + l.number * 0.7), 0.0, Math.sin(turn) * (1.5 + l.number * 0.7));
				double floor = ways.floor(own.x, own.y + 1.0, own.z, 5.0);

				if (!Double.isNaN(floor) && !Lamps.safe(s, own) && VoyageSession.tideHeight(s.tide()) > floor + 1.6) {
					jaw.post(new Vec3(own.x, floor, own.z), yaw + s.random.nextFloat() * 80.0F - 40.0F);
					l.a.act(s.random.nextInt(3) == 0 ? "sniff" : "");
				}
			}
		}

		g.home = middle;

		if (s.random.nextInt(3) == 0) {
			s.sound("voyage.jaw_growl", first.a.eye(), 1.2F, 0.8F + s.random.nextFloat() * 0.2F);
		}
	}

	private static void flee(VoyageSession s, Group g, Life l, Vec3 from) {
		if (l.a.down() || l.flees > s.time() + 60) {
			return;
		}

		switch (g.kind) {
			case HERD -> {
				double dx = l.a.x - from.x;
				double dz = l.a.z - from.z;
				double d = Math.max(0.5, Math.hypot(dx, dz));
				double off = (l.number - 1.5) * 0.12;
				l.goal = new Vec3(l.a.x + (dx / d - dz / d * off) * 42.0, l.a.y, l.a.z + (dz / d + dx / d * off) * 42.0);
				l.goes = true;
				l.a.act("");
				l.flees = s.time() + 150 + s.random.nextInt(60);
				l.until = l.flees;

				if (l.number == 0) {
					s.sound("voyage.strider_call", l.a.eye(), 1.6F, 1.15F);
				}
			}
			case GULLS -> {
				if (l.mood == 0) {
					l.mood = 1;
					l.flees = s.time() + 1 + s.random.nextInt(14);
				}
			}
			case CATS -> {
				l.flees = s.time() + 100;
				l.until = 0;
			}
			default -> {
			}
		}
	}

	/** What frightens herds: a fight near them, a vehicle that comes quickly, a blade that is lit right beside them. */
	private static @Nullable Vec3 fright(VoyageSession s, Life l) {
		Vec3 at = s.pos();
		double d = l.a.distance(at);
		boolean rides = Vehicles.riding(s) || Vehicles.boating(s);

		if (d < 26.0 && rides && s.player().getKnownMovement().horizontalDistance() > 0.32 || d < 24.0 && s.threatened() || d < 5.5 && s.player().isSprinting() || d < 6.0 && Force.shines(s, l.a.pos())) {
			return at;
		}

		return null;
	}

	private void herd(VoyageSession s, Wild w, Group g) {
		int now = s.time();
		boolean storm = s.weather() > 0.55F;
		boolean night = s.hour() > 23.0 || s.hour() < 4.2;

		// On to the next place, after a while; the old one leads, the others follow.
		if (now > g.until && !storm && !night) {
			OsmaraMap.Mark next = null;
			double best = 150.0;

			for (OsmaraMap.Mark mark : w.marks) {
				double d = mark.at().distanceTo(g.home);

				if (mark.name().startsWith(Kind.HERD.marks) && d > 12.0 && d < best && !mark.name().equals(g.before)) {
					best = d;
					next = mark;
				}
			}

			g.until = now + 1500 + s.random.nextInt(1500);

			if (next != null) {
				g.before = g.mark;
				g.home = next.at();
			}
		}

		for (Life l : g.lives) {
			Actor a = l.a;

			if (a.down()) {
				continue;
			}

			if ((now + a.id) % 5 == 0) {
				Vec3 from = fright(s, l);

				if (from != null) {
					flee(s, g, l, from);
				}
			}

			boolean flees = l.flees > now;

			if (storm && !flees) {
				// They stand with their heads low until it is over.
				a.act("brace");
				l.goes = false;
				l.speed = Math.max(0.0, l.speed - 0.01);
				l.until = now + 40;
				continue;
			}

			double home = Math.hypot(g.home.x - a.x, g.home.z - a.z);

			if (now >= l.until && !flees) {
				this.graze(s, g, l, home, night);
			}

			if (l.goes) {
				double left = Math.hypot(l.goal.x - a.x, l.goal.z - a.z);

				if (left < 1.2) {
					l.goes = false;
					l.until = Math.min(l.until, now + 5);
				} else if (!this.stride(s, g, l, flees ? 0.27 : home > 30.0 ? 0.078 : 0.055)) {
					l.goes = false;
					l.until = now + 8;
				}
			} else {
				l.speed = Math.max(0.0, l.speed - 0.006);

				if (a.act.equals("look")) {
					a.lookAt(s.eye(), 3.0F, false);
				} else {
					a.lookAhead(2.0F);
				}
			}

			a.driven = (float) l.speed;

			// (A step one hears when one stands beside it.)
			if (l.speed > 0.02 && (now + a.id * 7) % (flees ? 9 : 26) == 0 && a.distance(s.pos()) < 18.0) {
				s.sound("voyage.strider_step", a.pos(), 0.5F, 0.9F + s.random.nextFloat() * 0.2F);
			}
		}
	}

	private void graze(VoyageSession s, Group g, Life l, double home, boolean night) {
		Actor a = l.a;
		int now = s.time();
		double near = a.distance(s.pos());

		if (home > 15.0 + l.number * 1.5) {
			double angle = l.number * 2.1 + g.turned;
			this.to(l, g.home.add(Math.cos(angle) * 6.0, 0.0, Math.sin(angle) * 6.0));
			a.act("");
			l.until = now + 1200;
			return;
		}

		if (near < 17.0 && !a.act.equals("look") && s.random.nextInt(3) != 0) {
			a.act("look");
			l.until = now + 50 + s.random.nextInt(70);
			return;
		}

		if (night && s.random.nextInt(4) != 0) {
			a.act("sleep");
			l.until = now + 500 + s.random.nextInt(600);
			return;
		}

		int what = s.random.nextInt(20);

		if (what < 10) {
			a.act("eat");
			l.until = now + 140 + s.random.nextInt(220);
		} else if (what < 16) {
			a.act("");
			double angle = s.random.nextDouble() * Math.PI * 2.0;
			double r = 3.0 + s.random.nextDouble() * 9.0;
			this.to(l, g.home.add(Math.cos(angle) * r, 0.0, Math.sin(angle) * r));
			l.until = now + 400;
		} else if (what == 16) {
			a.act("shake");
			l.until = now + 26;
		} else if (what == 17) {
			a.act("call");
			l.until = now + 56;
			s.sound("voyage.strider_call", a.eye(), 1.8F, (a.scale < 0.8F ? 1.35F : 0.92F) + s.random.nextFloat() * 0.12F);
		} else {
			a.act("");
			l.until = now + 60 + s.random.nextInt(80);
		}
	}

	private void to(Life l, Vec3 goal) {
		l.goal = goal;
		l.goes = true;
	}

	/** One tick on its stilts: it turns as slowly as it is large, goes round what is steep, keeps from the others. */
	private boolean stride(VoyageSession s, Group g, Life l, double quick) {
		Actor a = l.a;
		Ways ways = s.ways(Where.PLANET);
		double dx = l.goal.x - a.x;
		double dz = l.goal.z - a.z;

		for (Life other : g.lives) {
			if (other != l) {
				double ox = a.x - other.a.x;
				double oz = a.z - other.a.z;
				double d = ox * ox + oz * oz;

				if (d < 11.0 && d > 1.0E-3) {
					double push = (11.0 - d) / Math.sqrt(d) * 0.9;
					dx += ox * push;
					dz += oz * push;
				}
			}
		}

		float want = Body.yaw(dx, dz);
		float off = Mth.wrapDegrees(want - a.yaw);
		l.turn = Mth.approach(l.turn, Mth.clamp(off * 0.12F, quick > 0.2 ? -5.5F : -2.6F, quick > 0.2 ? 5.5F : 2.6F), 0.4F);
		a.yaw = Mth.wrapDegrees(a.yaw + l.turn);
		a.headYaw = Mth.approachDegrees(a.headYaw, a.yaw + Mth.clamp(off, -40.0F, 40.0F), 3.0F);
		double go = quick * (Math.abs(off) > 70.0F ? 0.4 : 1.0);
		l.speed += Mth.clamp(go - l.speed, -0.012, 0.012);
		Vec3 look = Body.look(a.yaw);

		if (!ways.loaded(a.x, a.z)) {
			a.x += look.x * l.speed;
			a.z += look.z * l.speed;
			a.y = OsmaraMap.get().surface(Mth.floor(a.x), Mth.floor(a.z)) + 1.0;
			return true;
		}

		// Ahead of its feet, every few ticks.
		if ((s.time() + a.id) % 4 == 0) {
			double ahead = ways.floor(a.x + look.x * 1.6 * a.scale, a.y, a.z + look.z * 1.6 * a.scale, 2.1);

			if (Double.isNaN(ahead)) {
				l.speed *= 0.4;
				// Round it: along one side.
				double side = a.id % 2 == 0 ? 1.0 : -1.0;
				l.goal = new Vec3(a.x - look.z * side * 7.0 - look.x * 2.0, a.y, a.z + look.x * side * 7.0 - look.z * 2.0);
				return l.flees > s.time() || s.random.nextInt(3) != 0;
			}
		}

		double floor = ways.floor(a.x + look.x * l.speed, a.y, a.z + look.z * l.speed, 2.1);

		if (Double.isNaN(floor)) {
			return false;
		}

		a.x += look.x * l.speed;
		a.z += look.z * l.speed;
		a.y += Mth.clamp(floor - a.y, -0.16, 0.16);
		return true;
	}

	/** They drift in a wide round along the top of the fog, now under it, now over it; at the end of the night they sink. */
	private void rays(VoyageSession s, Group g) {
		int now = s.time();
		double fog = VoyageSession.tideHeight(s.tide());
		boolean leaves = !wanted(s, Kind.RAYS, g.home);
		double speed = 0.115;
		g.r += Mth.clamp(20.0 + 6.0 * Math.sin(now * 0.0023) - g.r, -0.02, 0.02);
		g.turned += speed / g.r;

		for (Life l : g.lives) {
			Actor a = l.a;
			// Like geese: each a little behind and beside the one before it.
			int rank = (l.number + 1) / 2;
			double side = l.number % 2 == 0 ? 1.0 : -1.0;
			double angle = g.turned - rank * 3.4 / g.r;
			double r = g.r + side * rank * 3.0 + Math.sin(now * 0.011 + l.number * 1.7) * 0.8;
			double x = g.home.x + Math.cos(angle) * r + Math.sin(angle * 2.0) * 5.0;
			double z = g.home.z + Math.sin(angle) * r * 0.8 + Math.cos(angle * 3.0) * 2.5;
			double wave = Math.sin(now * 0.0125 + l.number * 0.55);
			double y = fog + 0.6 + wave * 3.0 - (leaves ? 9.0 : 0.0);
			Vec3 at = s.pos();
			double near = Math.hypot(x - at.x, z - at.z);

			if (near < 6.0) {
				// Over whoever stands there, not through them.
				y = Math.max(y, at.y + 4.2 + (6.0 - near) * 0.3);
			}

			if ((now + l.number * 5) % 10 == 0) {
				l.vy = Math.max(OsmaraMap.get().surface(Mth.floor(x), Mth.floor(z)) + 2.6, 0.0);
			}

			y = Math.max(y, l.vy);
			double fromX = a.x;
			double fromZ = a.z;
			double k = l.mood == 0 ? 1.0 : 0.06;
			l.mood = 1;
			a.x += (x - a.x) * k;
			a.y += Mth.clamp((y - a.y) * 0.05, -0.12, 0.12);
			a.z += (z - a.z) * k;
			double dx = a.x - fromX;
			double dz = a.z - fromZ;

			if (k < 1.0 && dx * dx + dz * dz > 1.0E-4) {
				a.yaw = Mth.approachDegrees(a.yaw, Body.yaw(dx, dz), 3.0F);
				a.headYaw = a.yaw;
				a.driven = (float) Math.sqrt(dx * dx + dz * dz);
			}

			if (l.number == 0 && now >= l.until) {
				l.until = now + 260 + s.random.nextInt(420);
				a.act("call");
				s.sound("voyage.ray_song", a.pos(), 2.2F, 0.9F + s.random.nextFloat() * 0.2F);
			} else if (l.number == 0 && a.act.equals("call") && now - a.actSince > 50) {
				a.act("");
			} else if (l.number > 0 && now >= l.until) {
				// (The others answer with their light.)
				Life first = g.lives.getFirst();
				a.act(first.a.act.equals("call") ? "call" : "");
				l.until = now + 6 + l.number * 3;
			}
		}
	}

	private void gull(VoyageSession s, Group g, Life l) {
		Actor a = l.a;
		int now = s.time();

		if (a.down()) {
			return;
		}

		Vec3 at = s.pos();
		double d = a.distance(at);

		switch (l.mood) {
			case 0 -> {
				boolean quick = s.player().isSprinting() || Vehicles.riding(s);

				if ((now + a.id) % 4 == 0 && (d < (quick ? 9.0 : s.player().isShiftKeyDown() ? 2.2 : 5.0) || d < 18.0 && s.threatened())) {
					startle(s, a.pos(), 7.0);
					return;
				}

				if (now >= l.until) {
					int what = s.random.nextInt(14);
					a.act(what < 4 ? "" : what < 7 ? "preen" : what < 9 ? "eat" : what == 9 ? "call" : what < 12 ? "look" : "sleep");
					l.until = now + (a.act.equals("call") ? 34 : a.act.equals("sleep") ? 300 : 60 + s.random.nextInt(120));

					if (what == 3) {
						a.yaw += s.random.nextFloat() * 120.0F - 60.0F;
						a.headYaw = a.yaw;
					}
				}
			}
			case 1 -> {
				if (now < l.flees) {
					a.act("look");
					return;
				}

				if (now == l.flees || l.goal == Vec3.ZERO) {
					// (A whole row takes off at once: one cries, and seldom; of the others one hears the wings.)
					if (d < 26.0 && s.every("gulls.cry", 700)) {
						s.sound("voyage.gull", a.eye(), 0.45F, 1.05F + s.random.nextFloat() * 0.2F);
					} else if (d < 16.0 && s.every("gulls.wings", 50)) {
						s.sound("voyage.bird_wings", a.eye(), 0.5F, 0.92F + s.random.nextFloat() * 0.2F);
					}

					// Away from whoever comes, and up.
					double ax = a.x - at.x;
					double az = a.z - at.z;
					double r = Math.max(0.5, Math.hypot(ax, az));
					l.turn = Body.yaw(ax / r, az / r) + s.random.nextFloat() * 50.0F - 25.0F;
					l.goal = l.perch;
					l.speed = 0.06;
					l.until = now + 500 + s.random.nextInt(500);
				}

				a.act("fly");
				a.yaw = Mth.approachDegrees(a.yaw, l.turn, 12.0F);
				l.speed = Math.min(0.34, l.speed + 0.022);
				l.vy = Math.min(0.24, l.vy + 0.03);
				this.wing(a, l);

				if (a.y > l.perch.y + 9.0 + l.number) {
					l.mood = 2;
				}
			}
			case 2 -> {
				// Round and round over its place, one with the others.
				double angle = now * 0.021 + l.number * 1.1 + a.id % 3 * 0.4;
				double r = 13.0 + l.number * 1.7;
				Vec3 to = new Vec3(l.perch.x + Math.cos(angle) * r, l.perch.y + 11.0 + l.number + Math.sin(now * 0.02 + l.number) * 1.5, l.perch.z + Math.sin(angle) * r);
				this.fly(a, l, to, 0.32);
				a.act(l.vy > 0.045 || (now + a.id * 13) % 90 < 26 ? "fly" : "soar");

				if (now > l.until && l.perch.distanceTo(at) > 13.0 && !s.threatened()) {
					l.mood = 3;
				}
			}
			default -> {
				double left = a.distance(l.perch);
				this.fly(a, l, l.perch.add(0.0, Math.min(5.0, left * 0.22), 0.0), Mth.clamp(left * 0.05, 0.05, 0.3));
				a.act(left < 5.0 ? "land" : "soar");

				if (left < 0.35) {
					a.x = l.perch.x;
					a.y = l.perch.y;
					a.z = l.perch.z;
					l.mood = 0;
					l.goal = Vec3.ZERO;
					l.vy = 0.0;
					a.act("");
					l.until = now + 40;
				} else if (l.perch.distanceTo(at) < 4.5) {
					l.mood = 2;
					l.until = now + 300;
				}
			}
		}
	}

	private void fly(Actor a, Life l, Vec3 to, double quick) {
		double dx = to.x - a.x;
		double dz = to.z - a.z;
		float off = Mth.wrapDegrees(Body.yaw(dx, dz) - a.yaw);
		a.yaw = Mth.wrapDegrees(a.yaw + Mth.clamp(off * 0.2F, -9.0F, 9.0F));
		l.speed += Mth.clamp(quick * (Math.abs(off) > 90.0F ? 0.6 : 1.0) - l.speed, -0.02, 0.02);
		l.vy += Mth.clamp(Mth.clamp((to.y - a.y) * 0.08, -0.16, 0.16) - l.vy, -0.02, 0.02);
		this.wing(a, l);
	}

	private void wing(Actor a, Life l) {
		Vec3 look = Body.look(a.yaw);
		a.x += look.x * l.speed;
		a.y += l.vy;
		a.z += look.z * l.speed;
		a.headYaw = a.yaw;
		a.driven = (float) l.speed;
	}

	private void cat(VoyageSession s, Group g, Life l) {
		Actor a = l.a;
		int now = s.time();
		double d = a.distance(s.pos());
		boolean still = !a.walking();

		// One can stroke it while it sits still and one is near.
		boolean strokes = still && d < 5.0 && l.flees < now && !a.act.equals("pet");

		if (strokes != (s.spot(a.key) != null)) {
			if (strokes) {
				Spot spot = new Spot(a.key, a.place, a.pos().add(0.0, 0.25, 0.0)).text("pet").radius(0.45F).reach(2.6F).secret().then(x -> this.stroke(x, l));
				s.spot(spot);
				spot.quest = "";
			} else {
				s.unspot(a.key);
			}
		}

		if (l.flees > now || s.threatened() && d < 14.0) {
			if (still) {
				double ax = a.x - s.pos().x;
				double az = a.z - s.pos().z;
				double r = Math.max(0.5, Math.hypot(ax, az));
				a.act("");
				this.walk(s, a, new Vec3(a.x + ax / r * 9.0, a.y, a.z + az / r * 9.0), 4.4);
			}

			return;
		}

		if (still && d < 7.0 && !a.act.equals("sleep") && !a.act.equals("wash")) {
			a.lookAt(s.eye(), 6.0F, false);
		} else if (still) {
			a.lookAhead(4.0F);
		}

		if (now < l.until || !still) {
			return;
		}

		int what = s.random.nextInt(20);

		// It knows who has been kind, and comes by itself.
		if (l.mood > 0 && d < 11.0 && d > 2.0 && what < 9) {
			Vec3 to = s.pos().add(a.pos().subtract(s.pos()).normalize().scale(1.2));
			a.act("");
			this.walk(s, a, to, 1.3);
			l.until = now + 30;

			if (what < 3) {
				s.sound("voyage.cat_meow", a.eye(), 0.7F, 0.95F + s.random.nextFloat() * 0.2F);
			}
		} else if (what < 7) {
			a.act("sit");
			l.until = now + 160 + s.random.nextInt(260);
		} else if (what < 11) {
			a.act("wash");
			l.until = now + 140 + s.random.nextInt(160);
		} else if (what < 14) {
			a.act("sleep");
			l.until = now + 700 + s.random.nextInt(900);
		} else if (what == 14) {
			a.act("stretch");
			l.until = now + 46;
		} else if (what == 15 && d < 14.0) {
			a.act("call");
			l.until = now + 14;
			s.sound("voyage.cat_meow", a.eye(), 0.7F, 0.95F + s.random.nextFloat() * 0.2F);
		} else {
			double angle = s.random.nextDouble() * Math.PI * 2.0;
			double r = 2.0 + s.random.nextDouble() * 6.0;
			a.act("");
			this.walk(s, a, g.home.add(Math.cos(angle) * r, 0.0, Math.sin(angle) * r), 0.95);
			l.until = now + 20;
		}
	}

	private void walk(VoyageSession s, Actor a, Vec3 to, double speed) {
		Ways ways = s.ways(Where.PLANET);
		double floor = ways.loaded(to.x, to.z) ? ways.floor(to.x, a.y, to.z, 1.6) : Double.NaN;

		if (!Double.isNaN(floor)) {
			s.walk(a, new Where(Where.PLANET, new Vec3(to.x, floor, to.z), Float.NaN), speed, null);
		}
	}

	/** A hand on its back: it leans into it and purrs, and for a moment nothing is urgent. */
	private void stroke(VoyageSession s, Life l) {
		Actor a = l.a;
		a.act("pet");
		a.lookAt(s.eye(), 180.0F, true);
		l.until = s.time() + 90;
		s.unspot(a.key);
		s.sound("voyage.cat_purr", a.eye(), 1.0F, 0.95F + s.random.nextFloat() * 0.1F);
		s.player().heal(l.mood == 0 ? 4.0F : 1.0F);

		if (l.mood++ == 0) {
			s.add("cats", 1);
		}
	}

	// --- Far out -------------------------------------------------------------------------------------------------------------

	/** One of the great singers, on nights when the fog is full: it goes its round far from the player, mostly under. */
	private void singer(VoyageSession s, Wild w) {
		int now = s.time();
		double fog = VoyageSession.tideHeight(s.tide());
		boolean wanted = s.night() && s.tide() > 0.85F && s.weather() < 0.6F && s.life();
		Actor a = w.singer;

		if (a == null) {
			if (!wanted || now % 100 != 50 || s.filming()) {
				return;
			}

			// (Somewhere on its round where it is far enough off.)
			for (int turn = 0; turn < 8; turn++) {
				double round = s.random.nextDouble() * Math.PI * 2.0;
				Vec3 at = round(round, fog - 26.0);

				if (Math.hypot(at.x - s.pos().x, at.z - s.pos().z) > 100.0) {
					w.round = round;
					w.deep = 1.0F;
					w.sings = now + 500;
					w.singer = s.cast(KEY + "singer", "singer", new Where(Where.PLANET, at, 0.0F));
					w.singer.quest = "";
					w.singer.side = Actor.Side.WILD;
					w.singer.attentive = false;
					return;
				}
			}

			return;
		}

		if (s.actor(a.key) != a) {
			w.singer = null;
			return;
		}

		double speed = 0.13;
		w.round += speed / 135.0;
		Vec3 at = round(w.round, 0.0);
		Vec3 next = round(w.round + 0.01, 0.0);
		double near = Math.hypot(a.x - s.pos().x, a.z - s.pos().z);
		// Its back out of the fog while it sings; under it otherwise, and deep when somebody is near.
		boolean sings = a.act.equals("sing");
		float deep = !wanted || near < 70.0 ? 1.0F : sings ? 0.0F : 0.42F;
		w.deep += Mth.clamp(deep - w.deep, -0.0035F, 0.0035F);
		double y = fog - 4.6 - w.deep * 21.0;
		a.x = at.x;
		a.z = at.z;

		if (now % 10 == 0) {
			w.sings = Math.max(w.sings, sings ? 0 : near < 90.0 ? now + 200 : 0);
			a.memory.put("floor", OsmaraMap.get().surface(Mth.floor(at.x), Mth.floor(at.z)) + 7.0);
		}

		y = Math.max(y, Math.min(fog - 6.0, a.memory("floor")));
		a.y += Mth.clamp(y - a.y, -0.09, 0.09);
		a.yaw = Body.yaw(next.x - at.x, next.z - at.z);
		a.headYaw = a.yaw;
		a.driven = (float) speed;

		if (now >= w.sings) {
			if (sings) {
				a.act("");
				w.sings = now + 900 + s.random.nextInt(1000);
			} else {
				a.act("sing");
				w.sings = now + 260;
				w.calm = now + 150;
			}
		}

		if (w.calm > 0 && now >= w.calm) {
			// (Heard from where it is, however far that is.)
			w.calm = 0;
			Vec3 to = a.pos().subtract(s.eye());
			double far = to.length();
			s.sound(s.random.nextInt(3) == 0 ? "voyage.singer_deep" : "voyage.singer_call", s.eye().add(to.scale(Math.min(1.0, 30.0 / far))), (float) Mth.clamp(1.6 - far / 300.0, 0.4, 1.4), 0.9F + s.random.nextFloat() * 0.15F);
		}

		if (!wanted && w.deep > 0.98F) {
			s.remove(a);
			w.singer = null;
		}
	}

	/** Its round through the basin. */
	private static Vec3 round(double a, double y) {
		return new Vec3(500.0 + Math.cos(a) * 150.0 + Math.sin(a * 3.0) * 12.0, y, 420.0 + Math.sin(a) * 118.0 + Math.cos(a * 2.0) * 14.0);
	}
}
