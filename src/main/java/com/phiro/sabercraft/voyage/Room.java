package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.voyage.fight.Battle;
import com.phiro.sabercraft.voyage.quest.Sit;
import com.phiro.sabercraft.voyage.vehicle.Craft;

/**
 * Phase 34: that nobody ever stands in somebody else, whoever put them there: a quest, a film, a day of their own, a
 * checkpoint, the player's own feet. It asks nobody to tell it anything: at the end of every tick, before the client hears of
 * it, it looks who is somewhere else than a moment ago without having walked there, and who has come to rest.
 *
 * <ul>
 * <li>Whoever has been put into somebody (or into a place somebody sits in) is moved to the nearest place that is free,
 * before anyone sees them there: floor under their feet, no wall and no furniture between, looking at whom they looked at.
 * Whoever sits, lies or works stays; whoever only stands about gives way, those of the town before those of a story, and of
 * two alike the one who came last.</li>
 * <li>Whoever has been put a little above the floor or into it stands on it; whoever has been put into a wall or furniture
 * stands beside it; whoever sits where there is no seat sits on the ground.</li>
 * <li>Whoever has walked into somebody, or is walked into, takes a step aside.</li>
 * <li>Whoever stands in the way of somebody who cannot get round them makes room, and comes back.</li>
 * </ul>
 *
 * Those who are to be close (hand in hand, an embrace, a child on somebody's back) say so: {@link Actor#close}.
 */
public final class Room {
	/** So far two bodies may reach into each other's room before it counts. */
	public static final double LEAST = 0.09;
	/** What is looked after: those so near to the player, or to the camera of a film. */
	private static final double NEAR = 64.0;
	/** Farther than one goes in a tick. */
	private static final double JUMP = 0.8;
	/** So far somebody goes on their feet who is needed somewhere else. */
	private static final double GOES = 26.0;
	/** How far off a free place may be. */
	private static final double FAR = 3.2;
	private static final double SIDE_SPEED = 1.5 / 20.0;

	/** How many places were not free for what reason (no ground, uneven, somebody there, the player, a wall, behind a wall, a thing). */
	private static final int[] WHY = new int[7];
	/** Hears of everybody who had to be moved, for the checks: what is well placed from the start needs none of it. */
	public static @Nullable Consumer<String> told;

	/** Where somebody was when it looked last. */
	private record Was(String place, Vec3 at, float yaw, boolean hidden, Actor.Pose pose, boolean walks) {
	}

	/** A round piece of somebody's body. */
	private record Disc(double x, double z, double r, double low, double high) {
	}

	/** Somebody who made room: where they stood, and with what. */
	private static final class Step {
		final Vec3 home;
		final float yaw;
		final Vec3 to;
		final int since;
		/** Whom they made room for (null: the player). */
		final @Nullable Actor who;
		boolean back;
		/** Where it moved them last: elsewhere, somebody else has something to say about them. */
		Vec3 at;

		Step(Actor a, Vec3 to, @Nullable Actor who, int since) {
			this.home = a.pos();
			this.yaw = a.yaw;
			this.to = to;
			this.who = who;
			this.since = since;
			this.at = this.home;
		}
	}

	private final VoyageSession s;
	private final Map<Integer, Was> was = new HashMap<>();
	private final Map<Actor, Step> steps = new HashMap<>();
	/** Who was moved, and until when it leaves them alone then. */
	private final Map<Integer, Integer> lately = new HashMap<>();
	/** Who fights, and for how many ticks already with their feet in something. */
	private final Map<Integer, Integer> sunk = new HashMap<>();
	private String wasPlace = "";
	private Vec3 wasAt = Vec3.ZERO;
	private int pressed;
	private boolean filmed;
	private boolean talked;
	/** The player was put somewhere, and it is still to be seen whether there is room. */
	private boolean placed;
	/** Looking for a place: only level ground, not half on a stool or a step; and whether a wall may be between. */
	private boolean level;
	private boolean through;
	/** How much air there is to be between two who stand beside each other. */
	private double air = 0.12;
	private static final double[] AIR = {0.8, 0.5, 0.3, 0.12};
	/** What one sees now has nothing to do with what one saw before that tick. */
	private int cut;
	/** Black from that tick to that one. */
	private int darkFrom = -1;
	private int darkTo = -1;
	/** When it last went black because somebody was there at once. */
	private int blinked = -1000;

	Room(VoyageSession s) {
		this.s = s;
	}

	/** The picture goes black in so many ticks, and stays so. */
	void dark(int in, int stay) {
		int now = this.s.time();
		this.darkFrom = this.darkTo >= now ? Math.min(this.darkFrom, now + in) : now + in;
		this.darkTo = now + in + stay;
	}

	/** Whether nobody can see now who is moved: the player has only just come here, or it is dark. */
	boolean unseen() {
		int now = this.s.time();
		return now <= this.cut || now >= this.darkFrom && now <= this.darkTo || this.shot() instanceof Film.Shot shot && this.s.film.age() - shot.from <= 1;
	}

	/** The shot of a film that is to be seen now, if any. */
	private Film.@Nullable Shot shot() {
		FilmRun film = this.s.film;
		return film == null || film.film.shots().isEmpty() ? null : film.film.shots().get(film.film.shotAt(Math.max(0, film.age())));
	}

	// --- Every tick ------------------------------------------------------------------------------------------------------------------

	void tick() {
		VoyageSession s = this.s;
		boolean moved = !s.place().equals(this.wasPlace) || s.pos().distanceToSqr(this.wasAt) > 1.5;
		List<Actor> people = new ArrayList<>();
		List<Actor> fresh = new ArrayList<>();
		List<Actor> rests = new ArrayList<>();
		List<Actor> rises = new ArrayList<>();
		List<Actor> passers = new ArrayList<>();
		List<Actor> strollers = new ArrayList<>();
		List<Actor> cast = new ArrayList<>();
		Map<Integer, Was> now = new HashMap<>();

		// (A film ends as it begins: with a cut.)
		if (this.filmed != (s.film != null)) {
			this.filmed = s.film != null;
			this.cut = s.time() + 2;
		}

		// (In a film the player is moved about while one sees something else.)
		if (moved && (this.shot() == null || this.shot().eyes) || !s.ways(s.place()).loaded(s.pos().x, s.pos().z)) {
			this.cut = s.time() + 2;
		}

		boolean first = this.was.isEmpty();
		// (At a cut everybody is looked at, not one after the other.)
		boolean blind = this.unseen();

		for (Actor a : s.actors()) {
			Was before = this.was.get(a.id);

			if (before != null && this.leapt(a, before)) {
				this.comes(a, before);
			}

			a.put = false;

			// (Whoever is just sitting down is not there yet.)
			boolean walks = a.walking() || a.quest.isEmpty() && a.between;
			now.put(a.id, new Was(a.place, a.pos(), a.yaw, a.hidden, a.pose, walks));

			if (!body(a) || !s.on(a.place) || s.seenFrom(a) > NEAR) {
				continue;
			}

			if (!s.ways(a.place).loaded(a.x, a.z)) {
				// (The ground there comes in a moment: then.)
				now.remove(a.id);
				continue;
			}

			people.add(a);

			if (walks || a.pose == Actor.Pose.RIDE) {
				if (a.quest.isEmpty() && a.walking() && a.track() == null) {
					(blind && s.film != null ? passers : strollers).add(a);
				}

				continue;
			}

			boolean put = before == null || before.hidden || !before.place.equals(a.place);

			if (put && !first && this.appears(a)) {
				this.blinks(a);
			}

			if (!put && (a.brain != null || a.quest.isEmpty() && s.time() < this.lately.getOrDefault(a.id, 0))) {
				// (Whoever fights is where the fight takes them; who lives here and was just moved gets up from a chair, maybe.)
				rests.add(a);
			} else if (!put && a.quest.isEmpty() && !blind && up(a.pose) && up(before.pose) && Math.abs(before.at.y - a.y) > 0.13 && Math.abs(before.at.y - a.y) < 0.6 && Math.hypot(before.at.x - a.x, before.at.z - a.z) < 0.15) {
				// (Down from a step, or up on one: they have not been put there.)
				rests.add(a);
			} else if (put || before.at.distanceTo(a.pos()) > (a.moved + a.driven > 0.01F || before.walks ? JUMP : 0.15)) {
				fresh.add(a);

				if (put && !a.quest.isEmpty()) {
					cast.add(a);
				}
			} else if (before.pose != a.pose && (up(before.pose) != up(a.pose) || a.pose == Actor.Pose.SIT) || before.walks && !up(a.pose)) {
				(up(a.pose) ? rises : fresh).add(a);
			} else if (before.walks || blind || s.film != null || s.time() % 10 == a.id % 10) {
				rests.add(a);
			}
		}

		this.was.clear();
		this.was.putAll(now);
		this.lately.keySet().retainAll(now.keySet());
		this.sunk.keySet().retainAll(now.keySet());
		this.wasPlace = s.place();
		this.wasAt = s.pos();

		// Whoever stays where they are has their room first.
		fresh.sort((a, b) -> Integer.compare(weight(b), weight(a)));

		for (Actor a : fresh) {
			this.grounds(a, people);
		}

		for (int i = 0; i < fresh.size(); i++) {
			this.settles(fresh.get(i), people, fresh.subList(i + 1, fresh.size()));
		}

		for (Actor a : rises) {
			this.rises(a, people);
		}

		for (Actor a : passers) {
			this.passes(a, people);
		}

		// (Somebody of the story is put there in the very moment in which somebody of the town goes past.)
		for (Actor a : strollers) {
			if (cast.stream().anyMatch(b -> Math.hypot(a.x - b.x, a.z - b.z) < 0.9)) {
				this.passes(a, people);
			}
		}

		if (moved || s.talk != null && !this.talked) {
			this.placed = true;
		}

		this.talked = s.talk != null;

		if (this.placed && s.ways(s.place()).loaded(s.pos().x, s.pos().z)) {
			this.placed = false;
			this.player(people);
		}

		for (Actor a : rests) {
			// (In a film everybody of the story stands where the film wants them.)
			if (s.film == null || a.quest.isEmpty()) {
				this.rests(a, people);
			}
		}

		if (s.film == null) {
			this.presses(people);
		}

		this.steps(people);

		// (Whoever is held back by somebody or something does not march on the spot: the legs go as far as they get.)
		for (Actor a : people) {
			if (a.brain != null && !a.brain.climbing()) {
				a.moved = Math.min(a.moved, (float) Math.hypot(a.x - a.beganX, a.z - a.beganZ));
			}
		}
	}

	/** Whether somebody of the town is on the move without a way of their own: beside whoever leads them, or up from a chair. */
	private static boolean goes(Actor a) {
		return a.quest.isEmpty() && a.brain == null && (a.between || a.driven > 0.01F);
	}

	/** Whether that takes up the room of somebody on their feet. */
	private static boolean up(Actor.Pose pose) {
		return pose != Actor.Pose.SIT && pose != Actor.Pose.LIE && pose != Actor.Pose.GROUND;
	}

	/** Whether that is somebody (or a droid) with a body: beasts, ships, what flies and who is in somebody's arms (no radius) have their own rules. */
	public static boolean body(Actor a) {
		return !a.hidden && !a.down() && !a.solid && a.radius > 0.0F && a.pose != Actor.Pose.SWIM && a.side != Actor.Side.WILD && a.radius < 0.7F && a.height < 2.6F && (a.height > 1.0F || Folk.droid(a.look)) && !a.look.endsWith(":helmet") && People.known(a.look);
	}

	/** Who stays where they are: the more, the less one can ask it of them to stand somewhere else. */
	private static int weight(Actor a) {
		if (a.track() != null || a.pose == Actor.Pose.RIDE) {
			return 6;
		}

		if (!up(a.pose) || a.pose == Actor.Pose.LEAN || a.held.startsWith(Actor.TIED)) {
			return 5;
		}

		int of = a.quest.isEmpty() ? 0 : 1;
		return IDLE.contains(a.act) ? 1 + of : 3 + of;
	}

	/** The same as things are just now: in a film whoever of the town stands about makes room, whatever they do. */
	private int weighs(Actor a) {
		return this.s.film != null && a.quest.isEmpty() && up(a.pose) ? 0 : weight(a);
	}

	/** What one can do just as well a step farther on. */
	private static final java.util.Set<String> IDLE = java.util.Set.of("", "talk", "listen", "think", "crossed", "lookout", "warm", "nod", "wave", "point", "shrug", "laugh", "cry", "cheer", "drink", "eat", "serve", "read", "hold", "ready", "salute",
			"shiver", "clap", "whisper", "shout", "hips", "plead", "hug", "look", "fear", "cower", "clutch");

	// --- Who is somewhere else at once ---------------------------------------------------------------------------------------------

	/** Whether somebody of a story was put somewhere else on foot, and the player could see it. */
	private boolean leapt(Actor a, Was before) {
		VoyageSession s = this.s;

		if (a.quest.isEmpty() && a.brain == null || before.hidden || a.hidden || !before.place.equals(a.place) || !s.on(a.place) || before.at.distanceToSqr(a.pos()) < 0.4) {
			return false;
		}

		if (!body(a) || a.pose == Actor.Pose.RIDE || a.track() != null || a.side == Actor.Side.ENEMY || this.unseen() || flies(a)) {
			return false;
		}

		if (a.brain != null) {
			// (Whoever keeps up with a player who leaps is fast, and one who falls faster still: nobody put them there. And
			// a companion who comes after does so behind the player's back, which is nothing the picture has to go black for.)
			return a.put && s.film == null && !this.borne(a) && (Battle.pictured(s, before.at) || Battle.pictured(s, a.pos())) && s.ways(a.place).loaded(before.at.x, before.at.z) && s.ways(a.place).loaded(a.x, a.z);
		}

		if (s.film != null && before.at.distanceTo(a.pos()) > 2.6 || this.borne(a)) {
			return false;
		}

		return (com.phiro.sabercraft.voyage.folk.Sight.seen(s, before.at) || com.phiro.sabercraft.voyage.folk.Sight.seen(s, a.pos())) && s.ways(a.place).loaded(before.at.x, before.at.z) && s.ways(a.place).loaded(a.x, a.z);
	}

	/** Whether somebody of a story is there out of nothing, and the player looks on. */
	private boolean appears(Actor a) {
		VoyageSession s = this.s;
		return s.film == null && !a.quest.isEmpty() && (a.brain == null || a.side == Actor.Side.FRIEND) && a.side != Actor.Side.ENEMY && a.pose != Actor.Pose.RIDE && a.track() == null && a.distance(s.pos()) < 16.0 && !this.unseen()
				&& com.phiro.sabercraft.voyage.folk.Sight.seen(s, a.pos());
	}

	/** The picture goes black for a moment, as when a film cuts: whoever is there afterwards has come in the meantime. Never in a fight, and not over and over. */
	private void blinks(Actor a) {
		VoyageSession s = this.s;

		if (s.time() < this.blinked + 100 || s.actors().stream().anyMatch(other -> other.brain != null && other.side == Actor.Side.ENEMY && !other.down() && !other.hidden && s.on(other.place) && other.distance(s.pos()) < 24.0)) {
			if (told != null && s.time() >= this.blinked + 4) {
				told.accept("NO CUT FOR " + who(a) + (s.time() < this.blinked + 100 ? " (lately)" : " (a fight)"));
			}

			return;
		}

		if (told != null) {
			told.accept("BLACK FOR " + who(a));
		}

		this.blinked = s.time();
		s.fade(0, 3, 12, "");
	}

	/** Whether a boat, a lift, a crate near them has moved: they go with it. */
	private boolean borne(Actor a) {
		for (Actor other : this.s.actors()) {
			Was before = other == a || body(other) || !other.place.equals(a.place) || other.distance(a.pos()) > 7.0 ? null : this.was.get(other.id);

			if (before != null && before.at.distanceToSqr(other.pos()) > 1.0E-4) {
				return true;
			}
		}

		return false;
	}

	/** They go there on their feet, and do there what they were to do; too far for that, or in the middle of a talk, the picture goes black for a moment. */
	private void comes(Actor a, Was before) {
		VoyageSession s = this.s;
		Where to = a.where();
		boolean walks = a.goal() != null;
		boolean sits = !up(a.pose);
		boolean stays = a.brain != null || s.film != null || s.talk != null && s.talk.with(a.key);
		List<Vec3> way = stays ? null : s.ways(a.place).beside(new Where(a.place, before.at, a.yaw), !up(before.pose), to, sits, 8000);
		double far = 0.0;

		if (way != null) {
			way = new ArrayList<>(way);

			if (sits) {
				way.add(to.at());
			}

			Vec3 last = before.at;

			for (Vec3 point : way) {
				far += point.distanceTo(last);
				last = point;
			}
		} else if (a.brain == null && before.at.distanceTo(to.at()) < 2.7 && Math.abs(before.at.y - to.at().y) < 1.2) {
			way = List.of(to.at());
		}

		if (way == null && s.film != null) {
			return;
		}

		if (way == null || far > GOES) {
			if (told != null) {
				told.accept("CUT: " + who(a) + ", was at " + before.at);
			}

			s.fade(0, 3, 12, "");
			return;
		}

		a.x = before.at.x;
		a.y = before.at.y;
		a.z = before.at.z;
		a.yaw = before.yaw;
		a.headYaw = before.yaw;

		if (walks) {
			a.comesBy(way);
			return;
		}

		Actor.Pose pose = a.pose;
		String act = a.act;
		a.pose = Actor.Pose.STAND;
		a.act("");
		a.walk(way, far > 7.0 ? 3.4F : 2.3F, to.yaw(), () -> {
			if (a.pose == Actor.Pose.STAND && a.act.isEmpty()) {
				a.pose = pose;
				a.act(act);
			}
		});
	}

	// --- Who was put somewhere ------------------------------------------------------------------------------------------------------

	/** Somebody is there who was not a moment ago: they or whoever they were put into finds another place. {@code later}: those of whom the same will be asked yet. */
	private void settles(Actor a, List<Actor> people, List<Actor> later) {
		for (Actor other : people) {
			if (other == a || later.contains(other) || other.walking() || !clash(a, other)) {
				continue;
			}

			// (Whoever has stood there for a while would be moved before everybody's eyes: only for somebody who cannot stand anywhere else.)
			Actor gives = this.weighs(other) < (this.unseen() ? this.weighs(a) : weight(a) >= 5 ? 5 : 0) ? other : a;
			this.moves(gives, gives == a ? other : a, "", people);
		}

		if (this.meets(a) && weight(a) < 5) {
			this.moves(a, null, "the player", people);
		}
	}

	/** Acts of somebody whose feet are not on the ground. */
	private static final java.util.Set<String> FLIES = java.util.Set.of("leap", "dive", "fall", "fly", "drop", "hang", "climb", "swim");

	private static boolean flies(Actor a) {
		return FLIES.contains(a.act) || a.look.startsWith("probe") || a.look.startsWith("interrogator") || a.brain != null && a.brain.climbing();
	}

	/** Somebody was put there: their feet on the floor, a seat under them, nothing solid in them. */
	private void grounds(Actor a, List<Actor> people) {
		VoyageSession s = this.s;

		if (a.track() != null || a.pose == Actor.Pose.LIE || flies(a) || carried(s, a) || this.borne(a)) {
			return;
		}

		if (!a.place.equals(s.place())) {
			return;
		}

		Vec3 at = s.world(a.pos());

		// (Aboard, unseen lids keep the player off tables and seats: what begins above the feet is none of the floor.)
		boolean ship = !a.place.equals(Where.PLANET);

		if (a.pose == Actor.Pose.SIT) {
			double seat = top(s, a.place, new AABB(at.x - 0.2, at.y - 0.05, at.z - 0.2, at.x + 0.2, at.y + 0.75, at.z + 0.2), Double.MAX_VALUE);

			if (Double.isNaN(seat) || seat < at.y + 0.25) {
				double floor = top(s, a.place, new AABB(at.x - 0.2, at.y - 1.1, at.z - 0.2, at.x + 0.2, at.y + 0.3, at.z + 0.2), Double.MAX_VALUE);

				if (!Double.isNaN(floor)) {
					this.tells("SAT DOWN ON THE GROUND", floor - at.y, a);
					a.pose = Actor.Pose.GROUND;
					a.y += floor - at.y;
				}
			}

			return;
		}

		double floor = top(s, a.place, new AABB(at.x - 0.2, at.y - 1.1, at.z - 0.2, at.x + 0.2, at.y + 0.6, at.z + 0.2), ship ? at.y + 0.05 : Double.MAX_VALUE);

		if (Double.isNaN(floor)) {
			floor = top(s, a.place, new AABB(at.x - 0.2, at.y - 2.8, at.z - 0.2, at.x + 0.2, at.y - 1.0, at.z + 0.2), Double.MAX_VALUE);
		}

		if (!Double.isNaN(floor) && Math.abs(floor - at.y) > 0.1 && floor < at.y + 0.3) {
			this.tells("SET", floor - at.y, a);
			a.y += floor - at.y;
			at = s.world(a.pos());
		}

		if (weight(a) < 6 && !(ship && a.look.startsWith("prop:")) && (floor > at.y + 0.1 || walled(s, at, a))) {
			this.moves(a, null, floor > at.y + 0.1 ? "what stands there" : "a wall", people);
		}
	}

	/** Somebody has got up from a chair, a bed, the ground: a step out of it, to where there is a floor. */
	private void rises(Actor a, List<Actor> people) {
		// (Whoever lives here has their own way to get up.)
		if (a.quest.isEmpty() || a.track() != null || carried(this.s, a) || this.borne(a) || !this.stuck(a)) {
			return;
		}

		Vec3 to = this.free(a, a.pos(), true, true, people);

		if (to == null) {
			this.settles(a, people, List.of());
			return;
		}

		if (this.unseen()) {
			a.x = to.x;
			a.y = to.y;
			a.z = to.z;
		} else {
			this.steps.put(a, new Step(a, to, null, Integer.MAX_VALUE));
		}
	}

	/** Whether somebody on their feet stands in something, or beside the floor. */
	private boolean stuck(Actor a) {
		VoyageSession s = this.s;
		Vec3 at = s.world(a.pos());
		boolean ship = !a.place.equals(Where.PLANET);
		double floor = top(s, a.place, new AABB(at.x - 0.2, at.y - 1.1, at.z - 0.2, at.x + 0.2, at.y + 0.6, at.z + 0.2), ship ? at.y + 0.05 : Double.MAX_VALUE);
		return !Double.isNaN(floor) && Math.abs(floor - at.y) > 0.13 || !(ship && a.look.startsWith("prop:")) && walled(s, at, a);
	}

	private void tells(String what, double up, Actor a) {
		if (told != null) {
			told.accept(String.format(java.util.Locale.ROOT, "%s %+.2f: ", what, up) + who(a));
		}
	}

	/** Whether somebody sits on somebody else's back, in a boat (both by a mark), or on a thing that was put there: that carries them, whatever is under it. */
	static boolean carried(VoyageSession s, Actor a) {
		for (Actor other : s.actors()) {
			if (other == a || other.hidden || !other.place.equals(a.place)) {
				continue;
			}

			double far = Math.hypot(other.x - a.x, other.z - a.z);

			if (near(a, other) && (!body(other) || far < 0.5 && a.y - other.y > 0.3)
					|| other.look.startsWith("prop:") && a.pose == Actor.Pose.SIT && far < 0.5 && Math.abs(other.y - a.y) < 0.6 || other.solid && other.box().inflate(0.1).intersects(a.box())) {
				return true;
			}
		}

		return false;
	}

	/** Whether the body of somebody on their feet (or knees) there is in something solid. */
	static boolean walled(VoyageSession s, Vec3 at, Actor a) {
		boolean low = a.pose == Actor.Pose.GROUND || a.pose == Actor.Pose.KNEEL || a.pose == Actor.Pose.CROUCH;
		return !Double.isNaN(top(s, a.place, new AABB(at.x - 0.12, at.y + (low ? 0.35 : 0.75), at.z - 0.12, at.x + 0.12, at.y + (low ? 1.0 : 1.65) * Math.min(1.0, a.height * a.scale / 1.8), at.z + 0.12), Double.MAX_VALUE));
	}

	/** The highest solid thing in a box of the world (cut off at its lid) that begins below that height, blocks and whatever ships stand there; or NaN. */
	static double top(VoyageSession s, String place, AABB box, double below) {
		double top = Double.NaN;
		List<VoxelShape> shapes = new ArrayList<>();
		s.level(place).getBlockCollisions(null, box).forEach(shapes::add);

		for (VoxelShape shape : place.equals(s.place()) ? Craft.solids(s.player(), box, shapes) : shapes) {
			for (AABB part : shape.toAabbs()) {
				if (part.intersects(box) && part.minY < below) {
					double y = Math.min(part.maxY, box.maxY);
					top = Double.isNaN(top) ? y : Math.max(top, y);
				}
			}
		}

		return top;
	}

	/** To the nearest free place, at once: because of somebody, or of something. */
	private void moves(Actor a, @Nullable Actor other, String what, List<Actor> people) {
		Vec3 from = a.pos();
		boolean sat = !up(a.pose);
		java.util.Arrays.fill(WHY, 0);
		Vec3 to = this.free(a, from, sat || other != null && !up(other.pose), false, people);

		if (told != null) {
			told.accept((to == null ? "NO ROOM FOR " : String.format(java.util.Locale.ROOT, "MOVED %.2f: ", to.distanceTo(from))) + (to == null ? java.util.Arrays.toString(WHY) + " " : "") + who(a) + (to == null ? "" : String.format(java.util.Locale.ROOT, " -> %.2f %.2f %.2f", to.x, to.y, to.z)) + ", because of " + (other == null ? what : who(other)));
		}

		if (to == null) {
			SaberCraft.LOGGER.debug("Voyage: no room for {} at {} {}", a.key, a.place, from);
			return;
		}

		this.lately.put(a.id, this.s.time() + 40);
		Vec3 faced = this.faced(a, people);

		if (sat || a.pose == Actor.Pose.LEAN) {
			// (The seat is somebody else's: beside it. And there is no wall to lean on there.)
			a.pose = Actor.Pose.STAND;
			a.act("");
		}

		a.x = to.x;
		a.y = to.y;
		a.z = to.z;

		if (faced != null) {
			a.yaw = (float) Math.toDegrees(Math.atan2(to.x - faced.x, faced.z - to.z));
			a.headYaw = a.yaw;
		}

		this.was.put(a.id, new Was(a.place, to, a.yaw, false, a.pose, false));
	}

	private static String who(Actor a) {
		return String.format(java.util.Locale.ROOT, "%s at %s %.2f %.2f %.2f, %s%s%s", a.key, a.place, a.x, a.y, a.z, a.pose, a.act.isEmpty() ? "" : " " + a.act, a.quest.isEmpty() ? "" : ", of " + a.quest);
	}

	/** Who they stand face to face with, so that they go on looking at them: null for somebody who looks elsewhere. */
	private @Nullable Vec3 faced(Actor a, List<Actor> people) {
		Vec3 best = null;
		double least = 3.0;

		for (int i = -1; i < people.size(); i++) {
			if (i >= 0 && people.get(i) == a) {
				continue;
			}

			Vec3 at = i < 0 ? this.s.pos() : people.get(i).pos();
			double far = Math.hypot(at.x - a.x, at.z - a.z);

			if (far > 0.4 && far < least && Math.abs(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(a.x - at.x, at.z - a.z)) - a.yaw)) < 28.0F) {
				least = far;
				best = at;
			}
		}

		return best;
	}

	/** The player was put there: beside whoever sits or works there; whoever only stands about there makes room at once. */
	private void player(List<Actor> people) {
		VoyageSession s = this.s;

		if (this.absent()) {
			return;
		}

		for (Actor a : people) {
			if (a.walking() || goes(a) || !this.meets(a)) {
				continue;
			}

			if (weight(a) < 5 || s.has("tmp.sits") || Sit.sits(s) || s.film != null) {
				if (this.unseen() && weight(a) < 6) {
					this.moves(a, null, "the player", people);
				} else if (weight(a) < 5 && a.brain == null && !this.steps.containsKey(a)) {
					// (Before their eyes, as when they begin to talk: a step back.)
					Vec3 to = this.free(a, a.pos(), false, false, people);

					if (to != null) {
						this.steps.put(a, new Step(a, to, null, Integer.MAX_VALUE));
					}
				}

				continue;
			}

			Vec3 to = this.free(null, s.pos(), true, false, people);

			if (told != null) {
				told.accept((to == null ? "NO ROOM FOR " : String.format(java.util.Locale.ROOT, "MOVED %.2f: ", to.distanceTo(s.pos()))) + "the player at " + s.place() + " " + s.pos() + ", because of " + who(a));
			}

			if (to != null) {
				s.tp(new Where(s.place(), to, s.player().getYRot()));
				this.wasAt = to;
			}

			return;
		}
	}

	/** Whether the player's body is nowhere: they ride, or the film shows the place without them. */
	private boolean absent() {
		return this.shot() instanceof Film.Shot shot && shot.without || Vehicles.riding(this.s) || !this.s.player().isAlive() || this.s.player().isSpectator();
	}

	// --- Who came there by themselves -----------------------------------------------------------------------------------------------

	/** Somebody who has come to rest (or has long been there) stands in somebody: a step aside. */
	private void rests(Actor a, List<Actor> people) {
		if (this.steps.containsKey(a) || weight(a) >= 5 || goes(a)) {
			return;
		}

		if (a.brain != null) {
			// (Whoever fights only gets out of what they were pushed into, a step.)
			boolean in = !flies(a) && !carried(this.s, a) && !this.borne(a) && this.stuck(a);
			int since = in ? this.sunk.merge(a.id, 1, Integer::sum) : 0;
			Was before = this.was.get(a.id);

			if (!in) {
				this.sunk.remove(a.id);
			}

			// (A stride through the edge of a crate is a stride; whoever goes on fighting in it is stuck.)
			Vec3 to = !in || before == null || (before.walks || a.moved > 0.01F) && since < 8 ? null : this.free(a, a.pos(), true, false, people);

			if (to != null && to.distanceTo(a.pos()) < 1.6) {
				this.tells("FOUGHT INTO SOMETHING", to.y - a.y, a);
				this.steps.put(a, new Step(a, to, null, Integer.MAX_VALUE));
			} else if (!flies(a) && up(a.pose)) {
				this.elbows(a, people);
			}

			return;
		}

		if (!flies(a) && !carried(this.s, a) && !this.borne(a) && this.stuck(a)) {
			Vec3 to = this.free(a, a.pos(), true, false, people);

			if (to != null) {
				this.tells("CAME INTO SOMETHING", to.y - a.y, a);

				if (this.hops(a)) {
					a.x = to.x;
					a.y = to.y;
					a.z = to.z;
				} else {
					this.steps.put(a, new Step(a, to, null, Integer.MAX_VALUE));
				}
			}

			return;
		}

		for (Actor other : people) {
			if (other != a && !other.walking() && clash(a, other) && (this.weighs(other) > this.weighs(a) || this.weighs(other) == this.weighs(a) && other.id < a.id || other.brain != null)) {
				// (Before anybody sees it, if they do not come from somewhere just now.)
				if (this.hops(a)) {
					this.moves(a, other, "", people);
					return;
				}

				Vec3 to = this.free(a, a.pos(), !up(other.pose), false, people);

				if (to != null) {
					// (For good: that place is taken.)
					Step step = new Step(a, to, other, Integer.MAX_VALUE);
					this.steps.put(a, step);
				}

				return;
			}
		}
	}

	/** Somebody of the town is just on their way through the place a film cuts to, or somebody of the story is put: beside those who stand there, not in them. */
	private void passes(Actor a, List<Actor> people) {
		Actor in = null;

		for (Actor other : people) {
			if (other != a && (!other.quest.isEmpty() || !other.walking() && !other.between) && !near(a, other) && Math.abs(a.y - other.y) < 1.2 && Math.hypot(a.x - other.x, a.z - other.z) < 0.9) {
				in = other;
				break;
			}
		}

		if (in == null) {
			return;
		}

		Vec3 best = null;
		double least = 99.0;
		this.level = true;
		this.air = 0.12;

		for (int i = 0; i < 32; i++) {
			// (Rather beside them or behind them than where they are going.)
			double angle = Math.toRadians(in.yaw) + i % 16 * Math.PI / 8.0;
			double far = i < 16 ? 1.0 : 1.5;
			double x = in.x - Math.sin(angle) * far;
			double z = in.z + Math.cos(angle) * far;
			double cost = Math.hypot(x - a.x, z - a.z) + Math.max(0.0, Math.cos(i % 16 * Math.PI / 8.0));

			if (cost < least && people.stream().noneMatch(other -> other != a && Math.abs(a.y - other.y) < 1.2 && Math.hypot(x - other.x, z - other.z) < 0.9)) {
				Vec3 at = this.stands(a, a.pos(), x, z, people, null, false);

				if (at != null) {
					least = cost;
					best = at;
				}
			}
		}

		if (best != null) {
			this.tells("PASSED THROUGH THE PICTURE", best.y - a.y, a);
			a.x = best.x;
			a.y = best.y;
			a.z = best.z;
		}
	}

	/** Whether they may stand somewhere else at once: nobody sees it, and they do not come from somewhere just now (at the cut to a film nobody asks where from). */
	private boolean hops(Actor a) {
		return this.unseen() && a.driven < 0.01F && (a.moved < 0.01F || this.s.film != null);
	}

	/** Two who fight side by side drift apart until neither has an arm in the other. */
	private void elbows(Actor a, List<Actor> people) {
		for (Actor other : people) {
			double x = a.x - other.x;
			double z = a.z - other.z;
			double far = Math.hypot(x, z);

			if (other == a || other.brain == null || other.walking() || !up(other.pose) || near(a, other) || Math.abs(a.y - other.y) > 1.0 || far >= apart(a, other)) {
				continue;
			}

			if (far < 0.01) {
				x = Math.cos(a.id);
				z = Math.sin(a.id);
				far = 1.0;
			}

			x = a.x + x / far * 0.05;
			z = a.z + z / far * 0.05;
			// (On stairs a step up or down, too.)
			double y = this.s.ways(a.place).ground(x, a.y, z, 0.55);

			if (!Double.isNaN(y) && Math.abs(y - a.y) < 0.55 && open(this.s, a.place, x, y, z)) {
				a.x = x;
				a.y = y;
				a.z = z;
			}
		}
	}

	/** Whom the player leans on for a moment makes room for them. */
	private void presses(List<Actor> people) {
		VoyageSession s = this.s;
		Vec3 me = s.pos();
		Vec3 goes = s.player().getKnownMovement();
		boolean pressed = false;

		if (!this.absent() && s.talk == null) {
			for (Actor a : people) {
				double dx = a.x - me.x;
				double dz = a.z - me.z;
				double d = Math.hypot(dx, dz);

				// (Whoever walks straight at somebody and does not stop is let by.)
				double speed = goes.horizontalDistance();

				if (speed > 0.12 && d < 1.2 && d > 0.3 && dx * goes.x + dz * goes.z > 0.85 * d * speed && Math.abs(a.y - me.y) < 1.0 && !a.close.contains("")
						&& !a.walking() && a.brain == null && weight(a) < 5 && !this.steps.containsKey(a)) {
					this.aside(a, null, me, new Vec3(me.x + goes.x / speed * 2.0, me.y, me.z + goes.z / speed * 2.0), people);
					continue;
				}

				if (d < 0.75 && Math.abs(a.y - me.y) < 1.0 && !a.close.contains("")) {
					pressed = true;

					if (this.pressed > 5 && !a.walking() && a.brain == null && weight(a) < 5 && !this.steps.containsKey(a)) {
						double gx = d < 0.05 ? 0.0 : dx / d;
						double gz = d < 0.05 ? 1.0 : dz / d;
						this.aside(a, null, me, new Vec3(me.x + gx * 2.0, me.y, me.z + gz * 2.0), people);
						this.pressed = 0;
					}
				}
			}
		}

		this.pressed = pressed && (goes.horizontalDistanceSqr() > 1.0E-5 || this.pressed > 0) ? this.pressed + 1 : 0;
	}

	/** Somebody who cannot get past them asks this one to make room; whether they do. */
	boolean asks(Actor a, Actor who, Vec3 to) {
		// (A stool in the way does not step aside.)
		if (!body(a) || a.brain != null || a.walking() || weight(a) >= 5 || this.steps.containsKey(a) || this.s.talk != null && this.s.talk.with(a.key)) {
			return false;
		}

		List<Actor> people = this.s.actors().stream().filter(other -> body(other) && other.place.equals(a.place)).toList();
		return this.aside(a, who, who.pos(), to, people);
	}

	/** A step out of the line from one point to another. */
	private boolean aside(Actor a, @Nullable Actor who, Vec3 from, Vec3 to, List<Actor> people) {
		double length = Math.max(1.0E-3, Math.hypot(to.x - from.x, to.z - from.z));
		double gx = (to.x - from.x) / length;
		double gz = (to.z - from.z) / length;
		Vec3 best = null;
		double least = 99.0;
		this.level = true;

		for (int i = 0; i < 16; i++) {
			for (double far : new double[] {0.5, 0.8, 1.1, 1.5}) {
				double x = a.x + Math.sin(i * Math.PI / 8.0) * far;
				double z = a.z + Math.cos(i * Math.PI / 8.0) * far;
				double off = Math.abs((x - from.x) * -gz + (z - from.z) * gx);
				double cost = far + Math.max(0.0, 0.8 - off) * 4.0;

				if (cost >= least || off < 0.5) {
					continue;
				}

				Vec3 at = this.stands(a, a.pos(), x, z, people, who, false);

				if (at != null) {
					least = cost;
					best = at;
				}
			}
		}

		if (best == null) {
			return false;
		}

		this.steps.put(a, new Step(a, best, who, this.s.time()));
		return true;
	}

	/** Those who make room, or go back to where they stood. */
	private void steps(List<Actor> people) {
		this.steps.entrySet().removeIf(entry -> {
			Actor a = entry.getKey();
			Step step = entry.getValue();

			// (Gone, sent somewhere, put somewhere: that is over.)
			if (this.s.actor(a.key) != a || a.walking() || a.down() || a.brain != null && step.since != Integer.MAX_VALUE || !up(a.pose) || a.pos().distanceToSqr(step.at) > 1.0E-4) {
				return true;
			}

			Vec3 to = step.back ? step.home : step.to;
			double far = Math.hypot(to.x - a.x, to.z - a.z);

			if (far > 0.02) {
				// (Quicker out of the way of the player, who does not wait for it.)
				double speed = step.who == null && !step.back && step.since != Integer.MAX_VALUE ? SIDE_SPEED * 2.0 : SIDE_SPEED;
				double k = Math.min(1.0, speed / far);
				a.driven = (float) Math.min(far, speed);
				a.x = Mth.lerp(k, a.x, to.x);
				a.y = Mth.lerp(k, a.y, to.y);
				a.z = Mth.lerp(k, a.z, to.z);
				step.at = a.pos();
				return false;
			}

			if (step.back) {
				return true;
			}

			if (step.since == Integer.MAX_VALUE) {
				return true;
			}

			// (Back as soon as there is room, and nobody comes along any more.)
			Vec3 who = step.who == null ? this.s.pos() : step.who.pos();

			if (this.s.time() - step.since > 40 && Math.hypot(who.x - step.home.x, who.z - step.home.z) > 1.7 && this.stands(a, a.pos(), step.home.x, step.home.z, people, null, false) != null) {
				step.back = true;
			}

			return this.s.time() - step.since > 1200;
		});
	}

	// --- Where there is room -------------------------------------------------------------------------------------------------------

	/** Whether that place (the end of a way) is somebody else's: they stand there, or will before this one comes. */
	boolean taken(Actor a, Vec3 end) {
		Disc[] mine = discs(a, end, Actor.Pose.STAND);

		for (Actor other : this.s.actors()) {
			if (other == a || !body(other) || !other.place.equals(a.place) || other.distance(end) > 4.0 && other.goal() == null || near(a, other)) {
				continue;
			}

			Vec3 goal = other.goal();

			if (goal == null ? !other.walking() && deep(mine, discs(other, other.pos(), other.pose)) > LEAST
					: other.distance(goal) < a.distance(end) && deep(mine, discs(other, goal, Actor.Pose.STAND)) > LEAST) {
				return true;
			}
		}

		Vec3 me = this.s.pos();
		return this.s.film == null && !this.absent() && this.s.on(a.place) && !a.close.contains("") && Math.abs(me.y - end.y) < 1.3 && Math.hypot(me.x - end.x, me.z - end.z) < 0.9;
	}

	/** A free place near the end of somebody's way, or null. */
	@Nullable Vec3 free(Actor a, Vec3 end) {
		return this.free(a, end, false, false, this.s.actors().stream().filter(other -> body(other) && other.place.equals(a.place)).toList());
	}

	/** The nearest place where somebody ({@code null}: the player) can stand instead of that one; {@code seat}: that one is a seat, or beside one; {@code ahead}: rather in front of them. */
	private @Nullable Vec3 free(@Nullable Actor a, Vec3 from, boolean seat, boolean ahead, List<Actor> people) {
		this.level = true;
		this.through = false;
		Vec3 to = null;

		// (So far apart that one can talk with one's hands, if that is not too far off; else an arm's length; else shoulder to shoulder.)
		for (double air : AIR) {
			this.air = air;

			if (to == null || to.distanceTo(from) > 1.7) {
				Vec3 near = this.search(a, from, seat, ahead, people);
				to = to == null || near != null && near.distanceTo(from) < to.distanceTo(from) - 0.5 ? near : to;
			}
		}

		if (to == null) {
			// (On stairs, then.)
			this.level = false;
			to = this.search(a, from, seat, ahead, people);
		}

		if (to == null && a != null && !open(this.s, a.place, from.x, from.y, from.z)) {
			// (Out of a wall there is a wall in between, on either side.)
			this.through = true;
			to = this.search(a, from, seat, ahead, people);
			this.through = false;
		}

		return to;
	}

	private @Nullable Vec3 search(@Nullable Actor a, Vec3 from, boolean seat, boolean ahead, List<Actor> people) {
		Vec3 best = null;
		double least = 99.0;
		Vec3 me = this.s.pos();
		boolean talks = a != null && this.s.talk != null && this.s.talk.with(a.key);
		double turn = a == null ? 0.0 : Math.toRadians(a.yaw);

		for (int ring = 1; ring <= 16; ring++) {
			double far = ring * 0.2;

			if (far >= least || far > FAR) {
				break;
			}

			for (int i = 0; i < 16; i++) {
				// (To the side first: that is where one looks the same way from.)
				double angle = turn + i * Math.PI / 8.0;
				double x = from.x + Math.cos(angle) * far;
				double z = from.z + Math.sin(angle) * far;
				double front = Math.sin(angle - turn);
				double cost = far + (ahead ? 0.4 * (1.0 - front) : Math.abs(front) * far * 0.25);

				if (talks && Math.hypot(x - me.x, z - me.z) > Math.max(3.5, Math.hypot(from.x - me.x, from.z - me.z) + 0.3)) {
					cost += 3.0;
				}

				if (cost >= least) {
					continue;
				}

				Vec3 at = this.stands(a, from, x, z, people, null, seat);

				if (at != null) {
					cost += Math.abs(at.y - from.y) * 1.5 + (seat || this.s.ways(this.place(a)).straight(from, at) ? 0.0 : 2.0);

					if (cost < least) {
						least = cost;
						best = at;
					}
				}
			}
		}

		return best;
	}

	private String place(@Nullable Actor a) {
		return a == null ? this.s.place() : a.place;
	}

	/** That place on the ground, if there is room for them, and nothing between it and where they come from; or null. */
	private @Nullable Vec3 stands(@Nullable Actor a, Vec3 from, double x, double z, List<Actor> people, @Nullable Actor but, boolean seat) {
		VoyageSession s = this.s;
		String place = this.place(a);
		Ways ways = s.ways(place);

		if (!ways.loaded(x, z)) {
			return no(0);
		}

		double y = ways.ground(x, from.y, z, seat ? 1.1 : 0.6);

		if (Double.isNaN(y)) {
			return no(0);
		}

		// (With both feet.)
		for (int i = 0; i < 4; i++) {
			double side = ways.ground(x + (i == 0 ? 0.24 : i == 1 ? -0.24 : 0.0), y, z + (i == 2 ? 0.24 : i == 3 ? -0.24 : 0.0), 0.55);

			if (Double.isNaN(side) || Math.abs(side - y) > 0.55) {
				return no(1);
			}
		}

		Vec3 at = new Vec3(x, y, z);

		// (Nobody waits in a doorway.)
		if (Ways.door(s.level(place).getBlockState(BlockPos.containing(at.add(Vec3.atLowerCornerOf(s.origin(place))).add(0.0, 0.1, 0.0))))) {
			return no(1);
		}

		if (this.level) {
			Vec3 feet = at.add(Vec3.atLowerCornerOf(s.origin(place)));

			if (top(s, place, new AABB(feet.x - 0.2, feet.y - 0.3, feet.z - 0.2, feet.x + 0.2, feet.y + 0.56, feet.z + 0.2), place.equals(Where.PLANET) ? Double.MAX_VALUE : feet.y + 0.05) > feet.y + 0.13) {
				return no(1);
			}
		}

		Disc[] mine = a == null ? me(at) : discs(a, at, Actor.Pose.STAND);

		for (Actor other : people) {
			if (other == a || other == but || a != null && near(a, other)) {
				continue;
			}

			Vec3 goal = other.goal();

			if (deep(mine, discs(other, other.pos(), other.pose)) > (a == null || apart(a, other) < 0.6 || !up(other.pose) ? -0.04 : -this.air) && (!other.walking() || other.track() != null) || goal != null && deep(mine, discs(other, goal, Actor.Pose.STAND)) > 0.0) {
				return no(2);
			}

			if (a != null && !other.walking() && Math.hypot(x - other.x, z - other.z) < apart(a, other) && Math.abs(y - other.y) < 1.2) {
				return no(2);
			}
		}

		if (a != null && s.on(place) && !this.absent() && (deep(mine, me(s.pos())) > -0.12 || a.quest.isEmpty() && Math.hypot(x - s.pos().x, z - s.pos().z) < 0.92 && Math.abs(y - s.pos().y) < 1.2)) {
			return no(3);
		}

		Vec3 world = at.add(Vec3.atLowerCornerOf(s.origin(place)));
		double high = a == null ? 1.8 : Math.min(2.2, a.height * a.scale);
		double wide = a == null ? 0.3 : Math.clamp(a.radius * a.scale, 0.2, 0.45) * 0.85;
		ServerLevel level = s.level(place);

		if (!room(level, new AABB(world.x - wide, world.y + Math.min(0.55, high * 0.5), world.z - wide, world.x + wide, world.y + high, world.z + wide))) {
			return no(4);
		}

		// Not on the other side of a wall.
		Vec3 begin = from.add(Vec3.atLowerCornerOf(s.origin(place)));
		int cuts = (int) Math.ceil(begin.distanceTo(world) / 0.2);

		for (int k = 1; k < cuts && !this.through; k++) {
			Vec3 mid = begin.lerp(world, k / (double) cuts);

			if (!room(level, new AABB(mid.x - 0.04, mid.y + 1.25, mid.z - 0.04, mid.x + 0.04, mid.y + 1.45, mid.z + 0.04))) {
				return no(5);
			}
		}

		for (Actor other : s.actors()) {
			if (other.solid && !other.hidden && other.place.equals(place) && other.box().intersects(x - wide, y + 0.1, z - wide, x + wide, y + high, z + wide)) {
				return no(6);
			}
		}

		return Craft.solids(s.player(), new AABB(world.x - wide, world.y + 0.5, world.z - wide, world.x + wide, world.y + high, world.z + wide), List.of()).stream()
				.anyMatch(shape -> shape.bounds().intersects(world.x - wide, world.y + 0.5, world.z - wide, world.x + wide, world.y + high, world.z + wide)) ? null : at;
	}

	private static @Nullable Vec3 no(int why) {
		WHY[why]++;
		return null;
	}

	/** Whether somebody on their feet there reaches into no wall, no roof and no furniture. */
	public static boolean open(VoyageSession s, String place, double x, double y, double z) {
		Vec3 corner = Vec3.atLowerCornerOf(s.origin(place));
		return room(s.level(place), new AABB(corner.x + x - 0.27, corner.y + y + 0.55, corner.z + z - 0.27, corner.x + x + 0.27, corner.y + y + 1.8, corner.z + z + 0.27));
	}

	private static boolean room(ServerLevel level, AABB box) {
		for (BlockPos cell : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY) - 1, Mth.floor(box.minZ), Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
			var state = level.getBlockState(cell);

			if (!state.isAir() && !Ways.door(state) && state.getCollisionShape(level, cell).toAabbs().stream().anyMatch(part -> part.move(cell).intersects(box))) {
				return false;
			}
		}

		return true;
	}

	// --- Bodies ----------------------------------------------------------------------------------------------------------------------

	/** Whether those two are close to each other on purpose. */
	static boolean near(Actor a, Actor b) {
		return a.close.contains(b.key) || b.close.contains(a.key);
	}

	private boolean clash(Actor a, Actor b) {
		if (Math.abs(a.x - b.x) > 2.6 || Math.abs(a.z - b.z) > 2.6 || near(a, b)) {
			return false;
		}

		return (this.s.film == null || a.quest.isEmpty() || b.quest.isEmpty()) && apart(a, b) > Math.hypot(a.x - b.x, a.z - b.z) && Math.abs(a.y - b.y) < 1.2 || deep(discs(a, a.pos(), a.pose), discs(b, b.pos(), b.pose)) > LEAST;
	}

	/** What somebody does with their elbows out. */
	private static final java.util.Set<String> ELBOWS = java.util.Set.of("cower", "carry", "push", "haul", "stretch");

	static boolean elbows(Actor a) {
		return ELBOWS.contains(a.act);
	}

	/** Acts with a hand out to the side now and then: those of the town keep clear of it. */
	private static final java.util.Set<String> HANDS = java.util.Set.of("talk", "shrug", "wave", "point", "cheer", "clap", "count", "salute");

	/** So far apart two who stand about are at the least (in a film they may stand closer, shoulder to shoulder). */
	static double apart(Actor a, Actor b) {
		if (!up(a.pose) || !up(b.pose)) {
			return 0.0;
		}

		if (Folk.droid(a.look) || Folk.droid(b.look)) {
			// (Beside those of a story they are as they were put.)
			return a.quest.isEmpty() && b.quest.isEmpty() ? 0.88 : 0.0;
		}

		if (Math.min(a.height * a.scale, b.height * b.scale) < 1.4) {
			// (Whoever crouches down has their head where a child's is.)
			return a.quest.isEmpty() && b.quest.isEmpty() && (a.act.equals("cower") || b.act.equals("cower")) ? 0.95 : 0.52;
		}

		if (a.act.equals("cower") && b.act.equals("cower")) {
			// (Bent down towards each other, head to head.)
			return 1.4;
		}

		if (ELBOWS.contains(a.act) || ELBOWS.contains(b.act)) {
			return ELBOWS.contains(a.act) && ELBOWS.contains(b.act) || a.act.equals("cower") || b.act.equals("cower") ? 1.05 : 0.95;
		}

		return !a.quest.isEmpty() || !b.quest.isEmpty() ? 0.7 : HANDS.contains(a.act) || HANDS.contains(b.act) ? 0.9 : 0.76;
	}

	/** Whether somebody is where the player is. */
	private boolean meets(Actor a) {
		Vec3 me = this.s.pos();

		if (this.absent() || !this.s.on(a.place) || a.distance(me) > 2.6 || a.close.contains("")) {
			return false;
		}

		// (Who only lives here gives them an arm's length; whoever belongs to the scene may stand shoulder to shoulder with them.)
		return a.quest.isEmpty() && up(a.pose) && !Folk.droid(a.look) && Math.hypot(a.x - me.x, a.z - me.z) < (ELBOWS.contains(a.act) ? 0.95 : 0.88) && Math.abs(a.y - me.y) < 1.2 || deep(discs(a, a.pos(), a.pose), me(me)) > LEAST * 0.5;
	}

	private static Disc[] me(Vec3 at) {
		return new Disc[] {new Disc(at.x, at.z, 0.33, at.y, at.y + 1.8)};
	}

	/** The room somebody takes, seen from above. */
	private static Disc[] discs(Actor a, Vec3 at, Actor.Pose pose) {
		double sin = -Math.sin(Math.toRadians(a.yaw));
		double cos = Math.cos(Math.toRadians(a.yaw));
		double k = a.scale;
		double high = a.height * k;
		double r = (Folk.droid(a.look) ? a.radius : Math.max(0.3, a.radius * 0.94)) * k;

		return switch (pose) {
			case SIT -> new Disc[] {new Disc(at.x, at.z, r * 0.94, at.y + 0.1, at.y + high * 0.76), new Disc(at.x + sin * 0.42, at.z + cos * 0.42, 0.2, at.y, at.y + 0.65)};
			case GROUND -> new Disc[] {new Disc(at.x, at.z, r, at.y, at.y + high * 0.5), new Disc(at.x + sin * 0.38 * k, at.z + cos * 0.38 * k, 0.22, at.y, at.y + 0.55 * k)};
			case LIE -> new Disc[] {new Disc(at.x - sin * 0.72 * k, at.z - cos * 0.72 * k, 0.22, at.y, at.y + 0.4), new Disc(at.x - sin * 0.36 * k, at.z - cos * 0.36 * k, 0.28, at.y, at.y + 0.4),
					new Disc(at.x, at.z, 0.26, at.y, at.y + 0.4), new Disc(at.x + sin * 0.36 * k, at.z + cos * 0.36 * k, 0.22, at.y, at.y + 0.35), new Disc(at.x + sin * 0.72 * k, at.z + cos * 0.72 * k, 0.2, at.y, at.y + 0.35)};
			case KNEEL -> new Disc[] {new Disc(at.x, at.z, r, at.y, at.y + high * 0.72)};
			default -> new Disc[] {new Disc(at.x, at.z, r, at.y, at.y + high)};
		};
	}

	/** How deep two bodies are in each other (blocks; below 0: so far apart). */
	private static double deep(Disc[] a, Disc[] b) {
		double most = -99.0;

		for (Disc one : a) {
			for (Disc two : b) {
				most = Math.max(most, Math.min(one.r + two.r - Math.hypot(one.x - two.x, one.z - two.z), Math.min(one.high, two.high) - Math.max(one.low, two.low)));
			}
		}

		return most;
	}
}
