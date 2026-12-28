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
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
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
 * <li>Whoever has walked into somebody, or is walked into, takes a step aside.</li>
 * <li>Whoever stands in the way of somebody who cannot get round them makes room, and comes back.</li>
 * </ul>
 *
 * Those who are to be close (hand in hand, an embrace, a child on somebody's back) say so: {@link Actor#close}.
 */
public final class Room {
	/** So far two bodies may reach into each other's room before it counts. */
	private static final double LEAST = 0.09;
	/** What is looked after: those so near to the player. */
	private static final double NEAR = 64.0;
	/** Farther than one goes in a tick. */
	private static final double JUMP = 0.8;
	/** How far off a free place may be. */
	private static final double FAR = 3.2;
	private static final double SIDE_SPEED = 1.5 / 20.0;

	/** How many places were not free for what reason (no ground, uneven, somebody there, the player, a wall, behind a wall, a thing). */
	private static final int[] WHY = new int[7];
	/** Hears of everybody who had to be moved, for the checks: what is well placed from the start needs none of it. */
	public static @Nullable Consumer<String> told;

	/** Where somebody was when it looked last. */
	private record Was(String place, Vec3 at, boolean hidden, Actor.Pose pose, boolean walks) {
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
	private String wasPlace = "";
	private Vec3 wasAt = Vec3.ZERO;
	private int pressed;
	/** The player was put somewhere, and it is still to be seen whether there is room. */
	private boolean placed;
	/** What one sees now has nothing to do with what one saw before that tick. */
	private int cut;
	/** Black from that tick to that one. */
	private int darkFrom = -1;
	private int darkTo = -1;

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
	private boolean unseen() {
		int now = this.s.time();
		return now <= this.cut || now >= this.darkFrom && now <= this.darkTo;
	}

	// --- Every tick ------------------------------------------------------------------------------------------------------------------

	void tick() {
		VoyageSession s = this.s;
		boolean moved = !s.place().equals(this.wasPlace) || s.pos().distanceToSqr(this.wasAt) > 1.5;
		List<Actor> people = new ArrayList<>();
		List<Actor> fresh = new ArrayList<>();
		List<Actor> rests = new ArrayList<>();
		Map<Integer, Was> now = new HashMap<>();

		for (Actor a : s.actors()) {
			Was before = this.was.get(a.id);
			now.put(a.id, new Was(a.place, a.pos(), a.hidden, a.pose, a.walking()));

			if (!body(a) || !s.on(a.place) || a.distance(s.pos()) > NEAR) {
				continue;
			}

			if (!s.ways(a.place).loaded(a.x, a.z)) {
				// (The ground there comes in a moment: then.)
				now.remove(a.id);
				continue;
			}

			people.add(a);

			if (a.walking() || a.pose == Actor.Pose.RIDE) {
				continue;
			}

			if (before == null || before.hidden || !before.place.equals(a.place) || before.at.distanceTo(a.pos()) > JUMP && !before.walks || up(before.pose) != up(a.pose)) {
				fresh.add(a);
			} else if (before.walks || s.time() % 10 == a.id % 10) {
				rests.add(a);
			}
		}

		this.was.clear();
		this.was.putAll(now);
		this.wasPlace = s.place();
		this.wasAt = s.pos();

		if (moved || !s.ways(s.place()).loaded(s.pos().x, s.pos().z)) {
			this.cut = s.time() + 2;
		}

		// Whoever stays where they are has their room first.
		fresh.sort((a, b) -> Integer.compare(weight(b), weight(a)));

		for (int i = 0; i < fresh.size(); i++) {
			this.settles(fresh.get(i), people, fresh.subList(i + 1, fresh.size()));
		}

		if (moved) {
			this.placed = true;
		}

		if (this.placed && s.ways(s.place()).loaded(s.pos().x, s.pos().z)) {
			this.placed = false;
			this.player(people);
		}

		if (s.film == null) {
			for (Actor a : rests) {
				this.rests(a, people);
			}

			this.presses(people);
		}

		this.steps(people);
	}

	/** Whether that takes up the room of somebody on their feet. */
	private static boolean up(Actor.Pose pose) {
		return pose != Actor.Pose.SIT && pose != Actor.Pose.LIE && pose != Actor.Pose.GROUND;
	}

	/** Whether that is somebody (or a droid) with a body: beasts, ships and what flies have their own rules. */
	static boolean body(Actor a) {
		return !a.hidden && !a.down() && !a.solid && a.pose != Actor.Pose.SWIM && a.side != Actor.Side.WILD && a.radius < 0.7F && a.height < 2.6F && (a.height > 1.0F || Folk.droid(a.look)) && !a.look.endsWith(":helmet") && People.known(a.look);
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

	/** What one can do just as well a step farther on. */
	private static final java.util.Set<String> IDLE = java.util.Set.of("", "talk", "listen", "think", "crossed", "lookout", "warm", "nod", "wave", "point", "shrug", "laugh", "cry", "cheer", "drink", "eat", "serve", "read", "hold", "ready", "salute",
			"shiver", "clap", "whisper", "shout", "hips", "plead", "hug", "look", "fear", "cower");

	// --- Who was put somewhere ------------------------------------------------------------------------------------------------------

	/** Somebody is there who was not a moment ago: they or whoever they were put into finds another place. {@code later}: those of whom the same will be asked yet. */
	private void settles(Actor a, List<Actor> people, List<Actor> later) {
		for (Actor other : people) {
			if (other == a || later.contains(other) || other.walking() || !clash(a, other)) {
				continue;
			}

			// (Whoever has stood there for a while would be moved before everybody's eyes: only for somebody who cannot stand anywhere else.)
			Actor gives = weight(other) < (this.unseen() ? weight(a) : weight(a) >= 5 ? 5 : 0) ? other : a;
			this.moves(gives, gives == a ? other : a, people);
		}

		if (this.meets(a) && weight(a) < 5) {
			this.moves(a, null, people);
		}
	}

	/** To the nearest free place, at once. */
	private void moves(Actor a, @Nullable Actor other, List<Actor> people) {
		Vec3 from = a.pos();
		boolean sat = !up(a.pose);
		java.util.Arrays.fill(WHY, 0);
		Vec3 to = this.free(a, from, sat || other != null && !up(other.pose), people);

		if (told != null) {
			told.accept((to == null ? "NO ROOM FOR " : String.format(java.util.Locale.ROOT, "MOVED %.2f: ", to.distanceTo(from))) + (to == null ? java.util.Arrays.toString(WHY) + " " : "") + who(a) + ", because of " + (other == null ? "the player" : who(other)));
		}

		if (to == null) {
			SaberCraft.LOGGER.debug("Voyage: no room for {} at {} {}", a.key, a.place, from);
			return;
		}

		Vec3 faced = this.faced(a, people);

		if (sat) {
			// (The seat is somebody else's: beside it.)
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

		this.was.put(a.id, new Was(a.place, to, false, a.pose, false));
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
			if (a.walking() || !this.meets(a)) {
				continue;
			}

			if (weight(a) < 5 || s.has("tmp.sits") || s.film != null) {
				if (weight(a) < 6) {
					this.moves(a, null, people);
				}

				continue;
			}

			Vec3 to = this.free(null, s.pos(), true, people);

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

	private boolean absent() {
		return Vehicles.riding(this.s) || !this.s.player().isAlive() || this.s.player().isSpectator();
	}

	// --- Who came there by themselves -----------------------------------------------------------------------------------------------

	/** Somebody who has come to rest (or has long been there) stands in somebody: a step aside. */
	private void rests(Actor a, List<Actor> people) {
		if (a.brain != null || this.steps.containsKey(a) || weight(a) >= 5) {
			return;
		}

		for (Actor other : people) {
			if (other != a && !other.walking() && clash(a, other) && (weight(other) > weight(a) || weight(other) == weight(a) && other.id < a.id || other.brain != null)) {
				Vec3 to = this.free(a, a.pos(), !up(other.pose), people);

				if (to != null) {
					// (For good: that place is taken.)
					Step step = new Step(a, to, other, Integer.MAX_VALUE);
					this.steps.put(a, step);
				}

				return;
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
		if (a.brain != null || a.walking() || weight(a) >= 5 || this.steps.containsKey(a) || this.s.talk != null && this.s.talk.with(a.key)) {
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
			if (this.s.actor(a.key) != a || a.walking() || a.down() || a.brain != null || !up(a.pose) || a.pos().distanceToSqr(step.at) > 1.0E-4) {
				return true;
			}

			Vec3 to = step.back ? step.home : step.to;
			double far = Math.hypot(to.x - a.x, to.z - a.z);

			if (far > 0.02) {
				double k = Math.min(1.0, SIDE_SPEED / far);
				a.driven = (float) Math.min(far, SIDE_SPEED);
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

		return false;
	}

	/** A free place near the end of somebody's way, or null. */
	@Nullable Vec3 free(Actor a, Vec3 end) {
		return this.free(a, end, false, this.s.actors().stream().filter(other -> body(other) && other.place.equals(a.place)).toList());
	}

	/** The nearest place where somebody ({@code null}: the player) can stand instead of that one; {@code seat}: that one is a seat, or beside one. */
	private @Nullable Vec3 free(@Nullable Actor a, Vec3 from, boolean seat, List<Actor> people) {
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
				double cost = far + Math.abs(Math.sin(angle)) * far * 0.25;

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
		Disc[] mine = a == null ? me(at) : discs(a, at, Actor.Pose.STAND);

		for (Actor other : people) {
			if (other == a || other == but || a != null && near(a, other)) {
				continue;
			}

			Vec3 goal = other.goal();

			if (deep(mine, discs(other, other.pos(), other.pose)) > -0.04 && (!other.walking() || other.track() != null) || goal != null && deep(mine, discs(other, goal, Actor.Pose.STAND)) > 0.0) {
				return no(2);
			}
		}

		if (a != null && s.on(place) && !this.absent() && deep(mine, me(s.pos())) > -0.12) {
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

		for (int k = 1; k < cuts; k++) {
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

	private static boolean near(Actor a, Actor b) {
		return a.close.contains(b.key) || b.close.contains(a.key);
	}

	private static boolean clash(Actor a, Actor b) {
		return Math.abs(a.x - b.x) < 2.6 && Math.abs(a.z - b.z) < 2.6 && !near(a, b) && deep(discs(a, a.pos(), a.pose), discs(b, b.pos(), b.pose)) > LEAST;
	}

	/** Whether somebody is where the player is. */
	private boolean meets(Actor a) {
		return !this.absent() && this.s.on(a.place) && a.distance(this.s.pos()) < 2.6 && !a.close.contains("") && deep(discs(a, a.pos(), a.pose), me(this.s.pos())) > LEAST;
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
