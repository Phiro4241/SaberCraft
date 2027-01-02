package com.phiro.sabercraft.voyage.fight;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Brain;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Room;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: what all fighters and beasts have in common: a body that is thrown about and falls, a
 * squad, senses, a round or a post while all is calm, the way to somewhere, blows that are seen
 * coming, and how a hit staggers them (never for good: after a few they strike back).
 */
public abstract class Foe implements Brain {
	/** Bits of {@link Actor#state} the client draws by itself (the models have the lower ones). */
	public static final int LASER = 1 << 20;
	public static final int SHIELD = 1 << 21;
	public static final int STUNNED = 1 << 22;
	public static final int WARNED = 1 << 23;
	/** With {@link #WARNED}: no guard holds what comes. */
	public static final int BREAKS = 1 << 24;

	/** So many ticks from the first move of an arm until the blow has arrived. */
	private static final int SWING = 2;

	public final Actor actor;
	public final FoeKind kind;
	public final Body body = new Body();
	public Squad squad;
	/** How sure it is that the player is there (0..1). */
	public float suspicion;
	/** Someone it fights at close quarters just now (squads send only so many). */
	public boolean pressing;
	/** It wants the player and knows where they are, whatever it sees ({@code Fights.attack}, waves). */
	public boolean relentless;
	/** It does not leave its post. */
	public boolean guard;
	/** What happens when it is beaten. */
	public @Nullable Consumer<VoyageSession> then;
	/** How hard it hits and how much it stands, besides the difficulty. */
	public float power = 1.0F;

	protected Vec3 home;
	protected float homeYaw;
	protected final List<Where> round = new ArrayList<>();
	private int roundAt;
	private int roundWait;

	/** It cannot do anything before that tick. */
	protected int stunned;
	private float shaken;
	private int staggers;
	private int staggerAt = -1000;
	/** After too many blows in a row it does not stagger for a while. */
	protected int firm;

	protected @Nullable Blow blow;
	protected int blowAge;
	protected int blowLength;
	private boolean struck;
	private int blowRest;
	/** No blow (or shot) before that tick. */
	protected int next;

	protected int now;
	protected boolean sees;
	protected int seenAt = -1000;
	protected int reactAt;
	protected double wantX;
	protected double wantZ;
	private @Nullable List<Vec3> way;
	/** The way it has ends before it is there: something is between (a wall, a height), and nobody walks through that. */
	private boolean cut;
	private Vec3 wayTo = Vec3.ZERO;
	private int wayAt = -1000;
	private boolean direct;
	private int stuck;
	/** Where it has been walking about since when, and when it last did. */
	private @Nullable Vec3 pacesAt;
	private int pacesSince;
	private int pacedAt;
	/** Where it was stuck the last time, and how often in a row. */
	private @Nullable Vec3 caughtAt;
	private int caught;
	private int aside;
	private @Nullable Vec3 heard;
	private int heardAt = -1000;
	private int lookUntil;
	private boolean thrownByForce;
	protected int age;

	protected Foe(Actor actor, FoeKind kind) {
		this.actor = actor;
		this.kind = kind;
		this.home = actor.pos();
		this.homeYaw = actor.yaw;
	}

	protected static RandomSource random(VoyageSession s) {
		return s.random;
	}

	// --- What it is told -------------------------------------------------------------------------------

	/** Its round: from one place to the next, a look about at each. */
	public void patrol(List<Where> places) {
		this.round.clear();
		this.round.addAll(places);
		this.guard = false;
		this.roundWait = 0;
		// It begins with the place after the nearest.
		double best = Double.MAX_VALUE;

		for (int i = 0; i < places.size(); i++) {
			double off = places.get(i).at().distanceToSqr(this.actor.pos());

			if (off < best) {
				best = off;
				this.roundAt = off < 4.0 ? (i + 1) % places.size() : i;
			}
		}
	}

	public void post(Vec3 at, float yaw) {
		this.home = at;
		this.homeYaw = yaw;
	}

	/** The first of the places it is meant to be at while all is calm (its post, its round) that no way leads to from where it is; null: it gets to all of them. */
	public @Nullable Vec3 cutOff(VoyageSession s) {
		if (this.round.isEmpty()) {
			return this.reaches(s, this.home) ? null : this.home;
		}

		for (Where goal : this.round) {
			if (!this.reaches(s, goal.at())) {
				return goal.at();
			}
		}

		return null;
	}

	/** Whether any way leads there from where it is, however long. */
	public boolean reaches(VoyageSession s, Vec3 to) {
		return this.actor.pos().distanceToSqr(to) < 1.0 || s.ways(this.actor.place).find(this.actor.pos(), to, this.effort() * 8, this.climbs()) != null;
	}

	/** Forgets the player. */
	public void calm() {
		this.suspicion = 0.0F;
		this.relentless = false;
		this.heard = null;
	}

	public boolean friendly() {
		return this.actor.side == Actor.Side.FRIEND;
	}

	/** Whether it knows of a fight. */
	public boolean awake() {
		return this.relentless || this.squad.alarm == Squad.Alarm.ALARM;
	}

	/** Whether it does not suspect anything: one can take it from behind. */
	public boolean unaware() {
		return !this.awake() && this.suspicion < 0.6F && this.squad.alarm == Squad.Alarm.CALM && this.now >= this.stunned && !this.body.held;
	}

	// --- Every tick -----------------------------------------------------------------------------------

	@Override
	public void tick(VoyageSession s, Actor a) {
		long from = System.nanoTime();
		this.now = s.time();
		this.age++;
		this.wantX = 0.0;
		this.wantZ = 0.0;
		FightData d = FightData.of(s);
		boolean slow = d.focusTicks > 0 && !this.friendly() && this.now % 2 == 0;

		if (slow) {
			// The Focus: half their time only.
			this.stunned++;
			this.next++;
			a.driven = a.moved * 0.5F;
			return;
		}

		this.shaken = Math.max(0.0F, this.shaken - this.kind.poise() / 60.0F);

		if (this.body.held) {
			this.cancel();
			this.pressing = false;
		} else if (this.now < this.stunned) {
			this.pressing = false;
			a.state |= STUNNED;
		} else {
			a.state &= ~STUNNED;

			if (a.act.equals("stagger")) {
				a.act("");
			}

			if (this.blow != null) {
				this.strike(s);
			} else if (this.body.thrown()) {
				this.cancel();
			} else if (this.body.climbing()) {
				// (Both hands on the ladder.)
				this.cancel();
				this.sense(s);
			} else {
				this.sense(s);
				this.think(s);
			}
		}

		if (!this.floats()) {
			this.body.shut = this.shut(s);
			boolean gone = this.body.tick(s, a, this.wantX, this.wantZ);
			this.fallen(s, gone);
		}

		d.nanos += System.nanoTime() - from;
	}

	/** Whether it does not walk on the ground (its own {@link #think} moves it). */
	protected boolean floats() {
		return false;
	}

	private void fallen(VoyageSession s, boolean gone) {
		if (gone && this instanceof Mate mate && mate.follows) {
			Companions.catchUp(s, mate, true);
			return;
		}

		if (gone) {
			Fights.hit(s, this.actor, new Hit(Kind.FALL, 999.0F, this.actor.pos(), true));

			if (s.actor(this.actor.key) == this.actor) {
				s.remove(this.actor);
			}

			return;
		}

		float hurt = Body.hurt(this.body.landed);

		if (hurt > 0.0F) {
			s.effect("dust", this.actor.pos(), 1.0);
			Fights.hit(s, this.actor, new Hit(Kind.FALL, hurt, this.actor.pos().add(0.0, 3.0, 0.0), true));
		}

		if (this.body.hitWall > 0.3 && this.thrownByForce) {
			this.thrownByForce = false;
			Fx.send(s, "wall", this.actor.eye(), 0);
			Fights.hit(s, this.actor, new Hit(Kind.FALL, (float) (this.body.hitWall * 11.0), this.actor.pos(), true));
		} else if (!this.body.thrown()) {
			this.thrownByForce = false;
		}
	}

	/** What it does by itself (it stands on its feet and is in no blow). */
	protected abstract void think(VoyageSession s);

	// --- Senses ----------------------------------------------------------------------------------------

	/** Every third tick: does it see the player, does it hear something, does one of its own lie there. */
	protected void sense(VoyageSession s) {
		if ((this.now + this.actor.id) % 3 != 0) {
			return;
		}

		if (this.friendly()) {
			return;
		}

		boolean alert = this.squad.alarm != Squad.Alarm.CALM;
		float rate = Senses.notice(s, this.actor, this.kind.sight(), alert);
		this.sees = rate > 0.0F;

		if (this.sees) {
			this.seenAt = this.now;
			this.suspicion = Math.min(1.0F, this.suspicion + rate * 0.15F);
			this.heard = s.pos();
			this.heardAt = this.now;
		} else {
			this.suspicion = Math.max(0.0F, this.suspicion - (alert ? 0.01F : 0.035F));
		}

		FightData d = FightData.of(s);

		for (FightData.Noise noise : d.noises) {
			if (noise.time() > this.now - 4 && Senses.hears(s, this.actor, noise)) {
				this.heard = noise.at();
				this.heardAt = this.now;
				this.suspicion = Math.max(this.suspicion, Math.min(0.92F, this.suspicion + (noise.radius() > 15.0 ? 0.5F : noise.radius() > 8.0 ? 0.28F : 0.14F)));

				if (noise.radius() > 15.0) {
					this.squad.search(s, noise.at());
				}
			}
		}

		if (this.awake()) {
			if (this.sees || this.relentless) {
				this.squad.rouse(s, s.pos());
			}

			// (An animal of the wilds down in the basin, while one stands up on the quay: no danger to anybody.)
			boolean below = this.actor.quest.isEmpty() && this.kind.gun() == null && Math.abs(this.actor.y - s.pos().y) > 6.0;

			if (below) {
				return;
			} else if (this.sees) {
				s.threat(60);
			} else if (this.relentless && this.actor.distance(s.pos()) < 40.0) {
				s.threat(60);
			}
		} else if (this.suspicion >= 1.0F && this.sees) {
			this.spot(s);
		} else if (this.suspicion > 0.7F && this.squad.alarm == Squad.Alarm.CALM && this.heard != null && this.kind.gun() != null) {
			this.squad.search(s, this.heard);
			Voices.say(s, this.actor, "what", 60);
		}

		if ((this.now + this.actor.id) % 12 == 0 && !this.awake() && this.kind.gun() != null) {
			this.bodies(s);
		}
	}

	/** It has seen the player. */
	protected void spot(VoyageSession s) {
		boolean first = this.squad.alarm != Squad.Alarm.ALARM;
		this.squad.rouse(s, s.pos());
		this.actor.react(8, Body.yaw(s.pos().x - this.actor.x, s.pos().z - this.actor.z), this.now);

		if (first) {
			Voices.say(s, this.actor, "spot", 0);
			s.sound("story.detected", null, 0.7F, 1.0F);

			for (Foe foe : this.squad.men) {
				foe.reactAt = this.now + 6 + random(s).nextInt(12);
				foe.next = Math.max(foe.next, this.now + 14 + random(s).nextInt(14));
				foe.suspicion = 1.0F;
			}
		}
	}

	private void bodies(VoyageSession s) {
		for (Actor other : s.around(this.actor.pos(), 14.0)) {
			if (other.down() && other.side == this.actor.side && other.memory("found") == 0.0 && Math.abs(Mth.wrapDegrees(Body.yaw(other.x - this.actor.x, other.z - this.actor.z) - this.actor.headYaw)) < 70.0F
					&& Senses.clear(s, this.actor.eye(), other.pos().add(0.0, 0.5, 0.0))) {
				other.remember("found", 1.0);
				this.squad.search(s, other.pos());
				this.squad.level++;
				this.suspicion = Math.max(this.suspicion, 0.8F);
				Voices.say(s, this.actor, "body", 0);
				FightData.of(s).count("body");
				return;
			}
		}
	}

	// --- While all is calm, and searching ----------------------------------------------------------------

	/** Its round or its post; a noise makes it look, then go there. */
	protected void routine(VoyageSession s) {
		Actor a = this.actor;
		Vec3 heard = this.heard;

		if (heard != null && this.now - this.heardAt < 140 && this.suspicion > 0.3F) {
			a.mark = 1;

			if (a.act.equals("aim") || a.act.equals("ready")) {
				a.act("");
			}

			if (this.suspicion > 0.5F && !this.guard && this.now - this.heardAt > 16 && a.distance(heard) > 3.0) {
				this.go(s, heard, this.kind.walk() * 1.15, 2.5);
			} else {
				this.face(heard.add(0.0, 1.2, 0.0), 6.0F);
			}

			return;
		}

		a.mark = 0;

		if (a.act.equals("aim") || a.act.equals("ready")) {
			a.act("");
		}

		if (this.round.isEmpty()) {
			if (a.pos().distanceToSqr(this.home) > 1.0) {
				this.go(s, this.home, this.kind.walk(), 0.4);
			} else {
				this.lookAbout(s, this.homeYaw, 34.0F);
			}

			return;
		}

		Where goal = this.round.get(this.roundAt % this.round.size());

		if (this.roundWait > 0) {
			this.roundWait--;
			this.lookAbout(s, goal.yaw(), 46.0F);

			if (this.roundWait == 0) {
				this.roundAt = (this.roundAt + 1) % this.round.size();
			}
		} else if (this.go(s, goal.at(), this.kind.walk(), s.actors().stream().anyMatch(x -> x != a && x.distance(goal.at()) < 1.2 && x.place.equals(a.place) && Room.body(x)) ? 1.8 : 0.6)) {
			// (Beside whoever stands there already.)
			this.roundWait = 50 + random(s).nextInt(70);
		}
	}

	/** To where the player was last, then about there. */
	protected void search(VoyageSession s) {
		Actor a = this.actor;
		a.mark = 1;
		Vec3 last = this.squad.last;

		if (last == null || this.guard) {
			this.lookAbout(s, last == null ? this.homeYaw : Body.yaw(last.x - a.x, last.z - a.z), 60.0F);
			return;
		}

		if (this.lookUntil > this.now) {
			this.lookAbout(s, this.lookYaw, 65.0F);
			return;
		}

		if (this.searchAt == null || this.searchFrom != last) {
			this.searchFrom = last;
			int place = Math.max(0, this.squad.men.indexOf(this));
			double angle = place * 2.4 + random(s).nextDouble();
			double r = place == 0 ? 0.0 : 3.0 + place * 1.5;
			this.searchAt = this.ground(s, last.add(Math.cos(angle) * r, 0.0, Math.sin(angle) * r), last);
		}

		if (this.go(s, this.searchAt, this.kind.walk() * 1.5, 1.2) || this.stuck > 50) {
			this.stuck = 0;
			this.lookUntil = this.now + 40 + random(s).nextInt(40);
			this.lookYaw = random(s).nextFloat() * 360.0F;
			double angle = random(s).nextDouble() * Math.PI * 2.0;
			double r = 5.0 + random(s).nextDouble() * 9.0;
			this.searchAt = this.ground(s, last.add(Math.cos(angle) * r, 0.0, Math.sin(angle) * r), last);

			if (random(s).nextInt(3) == 0) {
				Voices.say(s, this.actor, "search", 120);
			}
		}
	}

	private @Nullable Vec3 searchAt;
	private @Nullable Vec3 searchFrom;
	private float lookYaw;

	/** The floor at that place, else the other point. */
	protected Vec3 ground(VoyageSession s, Vec3 at, Vec3 other) {
		double floor = s.ways(this.actor.place).floor(at.x, at.y, at.z, 2.5);
		return Double.isNaN(floor) ? other : new Vec3(at.x, floor, at.z);
	}

	protected void lookAbout(VoyageSession s, float middle, float wide) {
		float to = middle + Mth.sin((this.age + this.actor.id * 37) * 0.035F) * wide;
		this.actor.yaw = Mth.approachDegrees(this.actor.yaw, middle, 5.0F);
		this.actor.headYaw = Mth.approachDegrees(this.actor.headYaw, to, 4.0F);
		this.actor.headPitch = Mth.approach(this.actor.headPitch, 0.0F, 2.0F);
	}

	// --- Getting about -----------------------------------------------------------------------------------

	/** Turns to a point. */
	protected void face(Vec3 point, float degrees) {
		this.actor.lookAt(point, degrees, true);
		this.faced = true;
	}

	protected boolean faced;

	/** How many cells it looks at for a way, at most. */
	protected int effort() {
		return 2600;
	}

	@Override
	public boolean climbing() {
		return this.body.climbing();
	}

	/** Whether it goes up and down ladders. */
	protected boolean climbs() {
		return false;
	}

	/** One step of the way there ({@code speed} blocks a second). Returns whether it is there. */
	protected boolean go(VoyageSession s, Vec3 goal, double speed, double near) {
		Actor a = this.actor;
		double dx = goal.x - a.x;
		double dz = goal.z - a.z;
		double flat = Math.hypot(dx, dz);

		if (flat <= near && Math.abs(goal.y - a.y) < 2.2) {
			this.way = null;
			this.cut = false;
			this.stuck = 0;
			return true;
		}

		Ways ways = s.ways(a.place);
		Ways.Shut shut = this.shut(s);

		if ((this.now + a.id) % 6 == 0 || goal.distanceToSqr(this.wayTo) > 9.0 && this.way == null) {
			this.direct = flat < 34.0 && ways.straight(a.pos(), goal, shut);
		}

		if (this.direct) {
			this.way = null;
			this.cut = false;
			this.wayTo = goal;
		} else if ((this.way == null || goal.distanceToSqr(this.wayTo) > 6.0 || this.cut && this.now - this.wayAt > 70) && this.now - this.wayAt > (this.way == null ? 8 : 24) && FightData.of(s).mayPath(s)) {
			this.wayAt = this.now;
			this.wayTo = goal;
			this.way = ways.approach(a.pos(), goal, this.effort(), this.climbs(), shut);
			this.cut = this.way == null || this.way.isEmpty() || this.way.getLast().distanceToSqr(goal) > 4.0 && Math.hypot(this.way.getLast().x - goal.x, this.way.getLast().z - goal.z) > 0.8;
			this.way = this.way == null ? new ArrayList<>() : new ArrayList<>(this.way);
		}

		Vec3 point = goal;
		List<Vec3> way = this.way;

		if (way != null) {
			if (this.climbs() && this.ladder(ways, way)) {
				return false;
			}

			while (way.size() > 1 && Math.hypot(way.getFirst().x - a.x, way.getFirst().z - a.z) < 0.6) {
				way.removeFirst();

				if (this.climbs() && this.ladder(ways, way)) {
					return false;
				}
			}

			if (!way.isEmpty()) {
				point = way.getFirst();
			}

			if (this.cut && (way.isEmpty() || way.size() == 1 && Math.hypot(point.x - a.x, point.z - a.z) < 0.5)) {
				// (As near as it gets: it stands there and looks, it does not run on the spot against a wall.)
				this.stuck = 0;
				this.pacesAt = null;
				this.waits(s, goal);
				return false;
			}
		} else if (!this.direct) {
			// (It has not thought about it yet.)
			this.waits(s, goal);
			return false;
		}

		this.step(s, point, speed);
		this.pacing(ways, goal, flat);

		if (this.body.blocked || a.moved < speed / 20.0 * 0.15) {
			if (++this.stuck > 24) {
				this.stuck = 0;
				this.way = null;
				this.wayAt = -1000;
				this.direct = false;
				this.aside = this.now + 14;
				this.caught(ways, goal);
			}
		} else {
			this.stuck = Math.max(0, this.stuck - 2);
		}

		return false;
	}

	/** Whether it can open a door. */
	public boolean hands() {
		return true;
	}

	/** Nothing leads any nearer to where it wants to go just now. */
	protected void waits(VoyageSession s, Vec3 goal) {
		if (!this.faced) {
			this.face(goal.add(0.0, 1.0, 0.0), 9.0F);
		}

		this.faced = false;
	}

	/** Where it does not go though there is a floor (a beast: through doors, into people's rooms); null: anywhere. */
	protected Ways.@Nullable Shut shut(VoyageSession s) {
		return null;
	}

	/** At a ladder on its way: on to it, up or down to where it can stand again. */
	private boolean ladder(Ways ways, List<Vec3> way) {
		if (way.isEmpty() || !ways.rung(way.getFirst())) {
			return false;
		}

		Vec3 at = this.actor.pos();
		int end = 0;

		if (Math.abs(way.getFirst().y - at.y) < 0.7 && Math.hypot(way.getFirst().x - at.x, way.getFirst().z - at.z) < 1.3 && Double.isNaN(ways.floor(way.getFirst().x, at.y, way.getFirst().z, 0.7))) {
			// Down from the edge: its first rung hangs over the hole.
			at = way.get(end++);
		}

		while (end < way.size() && upright(at, way.get(end)) && ways.rung(way.get(end))) {
			at = way.get(end++);
		}

		// (The last rung may hang over a hole: off it, on to the floor beside it.)
		if (end > 0 && end < way.size()) {
			end++;
		}

		if (end == 0 || Double.isNaN(ways.floor(way.get(end - 1).x, way.get(end - 1).y, way.get(end - 1).z, 0.5))) {
			return false;
		}

		this.stuck = 0;
		this.pacesAt = null;
		this.body.climb(way.subList(0, end));
		way.subList(0, end).clear();
		return true;
	}

	/** Whether one of two points of a way is right over the other. */
	private static boolean upright(Vec3 a, Vec3 b) {
		return Math.abs(a.y - b.y) > 0.7 && Math.hypot(a.x - b.x, a.z - b.z) < 0.6;
	}

	/** Whether it knows of no way to where it wants to go. */
	protected final boolean noWay() {
		return !this.direct && (this.way == null || this.cut);
	}

	/** Stuck again at the same spot (on a cart, between crates): the other side next time, and at last a hop out of it. */
	private void caught(Ways ways, Vec3 goal) {
		Actor a = this.actor;

		if (this.caughtAt == null || a.distance(this.caughtAt) > 1.2) {
			this.caughtAt = a.pos();
			this.caught = 0;
			return;
		}

		if (++this.caught >= 3) {
			List<Vec3> out = ways.find(a.pos(), goal, this.effort(), this.climbs());

			this.out(out);
			this.caughtAt = null;
		}
	}

	/** Out of a gap it does not get through, to the next place on the way where there is room again. */
	private void out(@Nullable List<Vec3> way) {
		Actor a = this.actor;

		if (way != null) {
			for (Vec3 at : way) {
				if (at.distanceTo(a.pos()) > 1.3 && at.y < a.y + 0.6) {
					// (It climbs out, for everybody to see; it is not suddenly there.)
					this.body.up(at);
					break;
				}
			}
		}
	}

	/** To and fro between things that stand close together and yet no farther: that counts as stuck too. */
	private void pacing(Ways ways, Vec3 goal, double flat) {
		Actor a = this.actor;

		if (this.pacesAt == null || this.now - this.pacedAt > 10 || a.distance(this.pacesAt) > 1.6 || flat < 2.5) {
			this.pacesAt = a.pos();
			this.pacesSince = this.now;
		} else if (this.now - this.pacesSince > 90) {
			this.pacesSince = this.now;
			this.way = null;
			this.out(ways.find(a.pos(), goal, this.effort(), this.climbs()));
		}

		this.pacedAt = this.now;
	}

	/** A step straight to a point, keeping apart from the others and from the player. */
	protected void step(VoyageSession s, Vec3 point, double speed) {
		Actor a = this.actor;
		double dx = point.x - a.x;
		double dz = point.z - a.z;
		double flat = Math.max(1.0E-4, Math.hypot(dx, dz));
		double pace = speed / 20.0 * (this.friendly() ? 1.0 : s.difficulty().speed);
		double share = Math.min(1.0, flat / pace);
		dx = dx / flat * share;
		dz = dz / flat * share;

		if (this.aside > this.now) {
			// Stuck: past it, to a side of its own.
			double turn = (a.id + this.caught) % 2 == 0 ? 1.0 : -1.0;
			double x = dx;
			dx = dx * 0.3 - dz * turn;
			dz = dz * 0.3 + x * turn;
		}

		for (Foe other : this.squad.men) {
			if (other != this && !other.actor.down()) {
				double ox = a.x - other.actor.x;
				double oz = a.z - other.actor.z;
				double off = Math.hypot(ox, oz);

				if (off < 1.3 && off > 1.0E-3) {
					dx += ox / off * (1.3 - off) * 0.9;
					dz += oz / off * (1.3 - off) * 0.9;
				}
			}
		}

		// (Whoever has no part in the fight is gone round, not through: a captain who looks after his men, a prisoner, a friend.)
		for (Actor other : s.actors()) {
			if (other.brain == null && other != a && Math.abs(other.y - a.y) < 1.2 && other.place.equals(a.place) && Math.abs(other.x - a.x) < 1.1 && Math.abs(other.z - a.z) < 1.1 && Room.body(other)) {
				double ox = a.x - other.x;
				double oz = a.z - other.z;
				double off = Math.hypot(ox, oz);

				if (off < 1.1 && off > 1.0E-3) {
					double push = (1.1 - off) * 2.2;
					// (To the side it is on already, so that nobody comes to a stop in front of them.)
					double side = dx * oz - dz * ox >= 0.0 ? 1.0 : -1.0;
					dx += (ox / off + oz / off * side * 0.8) * push;
					dz += (oz / off - ox / off * side * 0.8) * push;
				}
			}
		}

		Vec3 me = s.pos();
		double px = a.x - me.x;
		double pz = a.z - me.z;
		double close = Math.hypot(px, pz);
		double room = 0.7 + a.radius * a.scale;

		if (close < room && close > 1.0E-3 && Math.abs(me.y - a.y) < 1.5) {
			dx += px / close * (room - close) * 2.0;
			dz += pz / close * (room - close) * 2.0;
		}

		this.wantX = dx * pace;
		this.wantZ = dz * pace;

		if (!this.faced) {
			float goal = Body.yaw(dx, dz);
			a.yaw = Mth.approachDegrees(a.yaw, goal, 14.0F);
			a.headYaw = Mth.approachDegrees(a.headYaw, a.yaw, 14.0F);
			a.headPitch = Mth.approach(a.headPitch, 0.0F, 3.0F);
		}

		this.faced = false;
	}

	/** Not on top of each other nor of the player, standing too. */
	protected void keepApart(VoyageSession s) {
		if (this.wantX == 0.0 && this.wantZ == 0.0) {
			boolean faced = this.faced;
			this.faced = true;
			this.step(s, this.actor.pos(), this.kind.walk());
			this.faced = faced;

			if (this.wantX * this.wantX + this.wantZ * this.wantZ < 1.0E-4) {
				this.wantX = 0.0;
				this.wantZ = 0.0;
			}
		}
	}

	// --- Blows ----------------------------------------------------------------------------------------------

	/** Begins a blow: it is seen coming from now on. */
	protected void begin(VoyageSession s, Blow blow) {
		this.blow = blow;
		this.blowAge = 0;
		this.struck = false;
		this.blowLength = Math.max(8, s.difficulty().ticks(blow.windup(), 1.0 / Math.min(1.25F, s.difficulty().bossTempo)));
		this.actor.act("windup." + blow.name());
		this.actor.progress = 0.0F;
		this.actor.state |= WARNED | (blow.is(Blow.BREAKS) ? BREAKS : 0);
		this.blowBegins(s, blow);
	}

	/** Its sound. */
	protected void blowBegins(VoyageSession s, Blow blow) {
		s.sound("saber.dark.swing", this.actor.eye(), 0.55F, 0.66F + random(s).nextFloat() * 0.08F);
	}

	protected void cancel() {
		if (this.blow != null) {
			this.blow = null;
			this.actor.act("");
		}

		this.actor.progress = 0.0F;
		this.actor.state &= ~(WARNED | BREAKS);
	}

	/** Whether its blow is about to fall (the last ticks of the wind-up). */
	public boolean falling(int ticks) {
		return this.blow != null && !this.struck && this.blowLength - this.blowAge <= ticks;
	}

	public @Nullable Blow blow() {
		return this.struck ? null : this.blow;
	}

	/** Goes on with its blow: wind-up (it turns less and less), the blow, the rest. */
	protected void strike(VoyageSession s) {
		Blow blow = this.blow;

		if (blow == null) {
			return;
		}

		this.blowAge++;

		if (!this.struck) {
			Actor a = this.actor;
			a.progress = Math.min(1.0F, (float) this.blowAge / this.blowLength);
			int left = this.blowLength - this.blowAge;
			Target target = this.target(s);

			if (left > 3) {
				this.face(target.eye(s), left > this.blowLength / 2 ? 12.0F : 5.0F);
				// A step after them while it winds up, so that a step back is not enough.
				double off = Math.hypot(target.pos(s).x - a.x, target.pos(s).z - a.z);

				if (off > blow.reach() * 0.7) {
					this.step(s, target.pos(s), this.kind.run() * 0.5);
				}
			}

			if (left == SWING && this.swings()) {
				// (So that what one sees arrives when it hurts, not a moment later.)
				a.act("strike." + blow.name());
			}

			if (left <= 0) {
				this.struck = true;
				a.act("strike." + blow.name());
				a.progress = 1.0F;
				a.state &= ~(WARNED | BREAKS);
				this.blowRest = blow.rest();
				this.lands(s, blow, target);
			}
		} else if (--this.blowRest <= 0) {
			this.next = this.now + s.difficulty().ticks(this.kind.rest() + random(s).nextInt(Math.max(1, this.kind.rest())), s.difficulty().cooldown);
			this.cancel();
		}
	}

	/** Whether its arm needs a moment from the end of the wind-up until it has reached the player. */
	protected boolean swings() {
		return false;
	}

	/** The blow falls. */
	protected void lands(VoyageSession s, Blow blow, Target target) {
		s.sound("saber.swing", this.actor.eye(), 0.9F, 0.8F + random(s).nextFloat() * 0.2F);

		if (target.actor() != null) {
			Actor other = target.actor();

			if (this.actor.distance(other.pos()) <= blow.reach() + other.radius) {
				Fights.hit(s, other, new Hit(Kind.SABER, Mate.share(s, this.actor, other, blow.damage() * 1.2F), this.actor.pos(), false));
			}

			return;
		}

		Blow.Outcome outcome = blow.land(s, this.actor, s.difficulty().bossDamage * this.power, s.difficulty().bossStrain);

		switch (outcome) {
			case PERFECT -> this.parried(s, blow);
			case MISSED, DODGED, BESIDE -> this.blowRest += 8;
			case BLOCKED, STRAINED -> this.actor.react(6, this.actor.yaw + 180.0F, this.now);
			default -> {
			}
		}
	}

	/** Its blow was parried at the right moment: it stands open. */
	protected void parried(VoyageSession s, Blow blow) {
		this.cancel();
		this.actor.react(6, this.actor.yaw + 180.0F, this.now);
		this.actor.act("stagger");
		this.stun(s, 26);
	}

	/** It cannot do anything for so long. */
	public void stun(VoyageSession s, int ticks) {
		this.cancel();
		this.stunned = Math.max(this.stunned, s.time() + ticks);
		this.pressing = false;
	}

	public boolean isStunned() {
		return this.now < this.stunned;
	}

	/** Whom it is after. */
	protected Target target(VoyageSession s) {
		return Target.PLAYER;
	}

	// --- Being hit -------------------------------------------------------------------------------------------

	@Override
	public float struck(VoyageSession s, Actor a, Hit hit) {
		boolean unaware = this.unaware() && !this.friendly();
		float damage = hit.damage();
		float from = Body.yaw(hit.from().x - a.x, hit.from().z - a.z);

		if (hit.kind() == Kind.SABER || hit.kind() == Kind.BOLT || hit.kind() == Kind.THROWN) {
			if (unaware) {
				damage *= 2.5F;
			}

			damage = this.guarded(s, hit, damage, from);
		}

		if (!this.friendly() && s.place().equals(a.place) && hit.kind() != Kind.FALL) {
			this.suspicion = 1.0F;
			this.squad.rouse(s, s.pos());
		}

		if (damage <= 0.0F) {
			return 0.0F;
		}

		this.shake(s, hit, damage, from);
		return damage;
	}

	/** What its guard, armour or shield leaves of a hit (0: nothing). */
	protected float guarded(VoyageSession s, Hit hit, float damage, float from) {
		return damage;
	}

	/** Whether a hit comes from in front ({@code wide} degrees to each side). */
	protected boolean front(float from, float wide) {
		return Math.abs(Mth.wrapDegrees(from - this.actor.yaw)) <= wide;
	}

	/**
	 * What a hit does to it besides hurting, as with everything that lives in this game: it is thrown back a little by each one, by a full stroke off its feet
	 * for a moment. A full stroke (or enough small ones) makes it stagger too, so that it does nothing for a moment; quick strokes one after the other do not
	 * hold it for ever: after the second time it stands firm, gets out of reach and answers.
	 */
	private void shake(VoyageSession s, Hit hit, float damage, float from) {
		Actor a = this.actor;
		int now = s.time();
		this.shaken += damage * (hit.heavy() ? 1.4F : 0.8F);
		boolean winding = this.blow != null && !this.struck;

		if (now - this.staggerAt > 70) {
			this.staggers = 0;
		}

		if (now < this.firm || this.shaken < this.kind.poise() || winding && !hit.heavy() && this.kind.poise() > 5.0F) {
			a.react(1, from, now);
			this.knock(hit, false);
			this.cry(s, false);
			return;
		}

		this.shaken = 0.0F;
		this.staggers++;
		this.staggerAt = now;
		a.react(hit.heavy() ? 3 : 1, from, now);
		this.stun(s, hit.heavy() ? 13 : 8);
		this.knock(hit, hit.heavy());
		this.cry(s, true);

		if (this.staggers >= 2) {
			// Not for ever: now it stands firm and answers.
			this.staggers = 0;
			this.firm = now + 55;
			this.next = Math.min(this.next, this.stunned);
			this.answers(s);
		}
	}

	private void cry(VoyageSession s, boolean loud) {
		if (s.time() - this.criedAt >= 9 && this.actor.health > 0.0F) {
			this.criedAt = s.time();
			this.cries(s, loud);
		}
	}

	private int criedAt = -1000;

	/** What one hears of it when it is hurt. */
	protected void cries(VoyageSession s, boolean loud) {
	}

	/** Thrown back by a hit. */
	private void knock(Hit hit, boolean far) {
		if (this.body.held || this.body.climbing() || hit.kind() == Kind.FALL) {
			return;
		}

		double share = 1.0 / Math.max(1.0, this.weight() * this.weight());

		if (far) {
			// (Measured beside a zombie: it is thrown two blocks by the same stroke, whoever wears armour a little less.)
			this.body.push(this.actor, hit.from(), 0.27 * share, this.body.ground ? 0.28 * share : 0.0);
		} else if (hit.kind() != Kind.BOLT) {
			this.body.push(this.actor, hit.from(), 0.2 * share, this.body.ground ? 0.14 * share : 0.0);
		} else {
			this.body.push(this.actor, hit.from(), 0.16 * share, 0.0);
		}
	}

	/** It has been struck twice in a row and has had enough of it. */
	protected void answers(VoyageSession s) {
	}

	@Override
	public void fell(VoyageSession s, Actor a, Hit hit) {
		FightData d = FightData.of(s);
		this.cancel();
		this.pressing = false;
		a.held = "";
		a.state &= ~(LASER | SHIELD | STUNNED | WARNED);
		boolean flying = this.body.thrown();
		s.fall(a);
		a.react(hit.heavy() ? 4 : 3, Body.yaw(hit.from().x - a.x, hit.from().z - a.z), s.time());

		if (!flying && hit.kind() != Kind.FALL) {
			this.body.held = false;
			this.body.push(a, hit.from(), hit.heavy() ? 0.32 : 0.18, 0.12);
		}

		this.body.held = false;
		d.falling.put(a, this.body);
		d.count("felled");
		s.sound(this.fallSound(), a.pos(), 0.9F, 0.95F + random(s).nextFloat() * 0.1F);

		this.then(s);

		for (Foe foe : this.squad.men) {
			if (foe != this && !foe.actor.down() && foe.awake() && foe.actor.distance(a.pos()) < 16.0 && random(s).nextInt(3) == 0) {
				Voices.say(s, foe.actor, "mandown", 100);
				break;
			}
		}
	}

	protected String fallSound() {
		return "story.body_fall";
	}

	// --- The Force -------------------------------------------------------------------------------------------

	/** How hard it is to throw about (1: a man). */
	protected double weight() {
		return 1.0;
	}

	@Override
	public boolean force(VoyageSession s, Actor a, boolean push, float strength) {
		Vec3 me = s.pos();
		double weight = this.weight();
		this.suspicion = 1.0F;
		this.squad.rouse(s, me);
		this.cancel();
		this.thrownByForce = true;

		if (push) {
			this.body.push(a, me, (0.55 + 0.75 * strength) / weight, 0.26 / weight);
			a.react(weight > 1.5 ? 2 : 4, Body.yaw(me.x - a.x, me.z - a.z), s.time());
			this.stun(s, (int) Math.round(34 / Math.min(2.0, weight)));
			this.dropped(s);
		} else {
			double off = Math.max(0.0, Math.hypot(me.x - a.x, me.z - a.z) - 1.9);
			// Just so far that it lands at arm's length.
			this.body.push(a, new Vec3(a.x * 2.0 - me.x, me.y, a.z * 2.0 - me.z), Math.min(1.1, off * 0.115 + 0.1) / weight, 0.24);
			a.react(5, Body.yaw(me.x - a.x, me.z - a.z), s.time());
			this.stun(s, (int) Math.round(30 / Math.min(2.0, weight)));
			this.dropped(s);
		}

		return true;
	}

	/** The Force took hold of it: what it loses by that (a shield). */
	protected void dropped(VoyageSession s) {
	}

	/** What was to happen when it is beaten. */
	void then(VoyageSession s) {
		if (this.then != null) {
			s.asQuest(this.actor.quest, () -> this.then.accept(s));
		}
	}

	/** Its blade met the player's: thrown back, it stands open for a moment. */
	void clash(VoyageSession s) {
		this.stun(s, 20);
		this.actor.react(2, Body.yaw(s.pos().x - this.actor.x, s.pos().z - this.actor.z), s.time());
		this.actor.act("stagger");
		this.body.push(this.actor, s.pos(), 0.3, 0.0);
	}

	/** Dazzled (a light, a charge): it does not see for so long. */
	public void dazzle(VoyageSession s, int ticks) {
		this.actor.react(7, this.actor.yaw, s.time());
		this.stun(s, ticks);
	}
}
