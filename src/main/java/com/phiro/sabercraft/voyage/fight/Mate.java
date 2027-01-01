package com.phiro.sabercraft.voyage.fight;

import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Script;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: someone who goes with the player. They keep a step behind and aside, never in the way
 * and never in the picture for long; crouch when the player sneaks, settle down when nothing goes
 * on; fight beside the player but leave the last stroke to them; do what they are asked
 * ({@link Companions#task}); and beaten they are on their knees until somebody helps them up.
 */
public final class Mate extends Soldier {
	/** Further off than that they catch up unseen. */
	private static final double LOST = 20.0;
	/** As fast as anybody runs (blocks a second), however far the player leaps ahead. */
	private static final double RUN = 6.8;
	/** How long one stays down without help. */
	private static final int DOWN = 500;

	/** Which of the player's companions this is (0, 1...): its side. */
	public int place;
	public boolean follows = true;
	public boolean fights = true;
	private boolean downed;
	private int downAt;
	private int quiet;
	private int far;
	private int stillFor;
	private boolean fought;
	/** If nobody helps in time the stage fails with that word (empty: they get up by themselves). */
	public String mustLive = "";

	// What it was asked to do.
	private @Nullable Where taskAt;
	private String taskAct = "";
	private int taskLength;
	private int taskDone;
	private boolean taskThere;
	/** Since when it has been on its way there (0: not yet). */
	private int taskAway;
	private @Nullable Runnable taskThen;

	public Mate(Actor actor, FoeKind kind) {
		super(actor, kind);
	}

	// --- What it is told ----------------------------------------------------------------------------------------

	public void task(Where where, String act, int ticks, @Nullable Runnable then) {
		this.taskAt = where;
		this.taskAct = act;
		this.taskLength = ticks;
		this.taskDone = 0;
		this.taskThere = false;
		this.taskAway = 0;
		this.taskThen = then;
		this.sitUp();
	}

	public void noTask() {
		this.taskAt = null;
		this.taskThen = null;
		this.actor.progress = 0.0F;
		this.actor.act("");
	}

	public boolean busy() {
		return this.taskAt != null;
	}

	/** Whether it is at its work now (not on the way there). */
	public boolean working() {
		return this.taskAt != null && this.taskThere && !this.downed;
	}

	public boolean downed() {
		return this.downed;
	}

	/** How much of a friend's hit counts: the fight is the player's, and so is the end of it. */
	static float share(VoyageSession s, Actor by, Actor to, float damage) {
		if (!(by.brain instanceof Mate)) {
			return damage;
		}

		float dealt = damage * 0.55F;
		return to.health - dealt < to.maxHealth * 0.22F && to.distance(s.pos()) < 16.0 ? 0.0F : dealt;
	}

	@Override
	protected @Nullable Vec3 anchor(VoyageSession s) {
		return this.follows ? s.pos() : this.home;
	}

	@Override
	protected double leash() {
		return this.follows ? 7.5 : 6.0;
	}

	// --- Every tick ------------------------------------------------------------------------------------------------

	@Override
	protected void choose(VoyageSession s) {
		if (this.fights && !this.busy()) {
			super.choose(s);
		} else {
			this.target = Target.PLAYER;
		}
	}

	@Override
	protected void think(VoyageSession s) {
		Actor a = this.actor;

		if (this.downed) {
			this.lies(s);
			return;
		}

		if ((this.now + a.id) % 10 == 0 || !this.target.stands(s)) {
			this.choose(s);
		}

		if (!s.threatened() && a.health < a.maxHealth && this.now % 20 == 0) {
			a.health = Math.min(a.maxHealth, a.health + a.maxHealth * 0.05F);
		}

		if (this.taskAt != null) {
			this.work(s);
			return;
		}

		if (!this.target.player()) {
			this.sitUp();

			if (!this.fought) {
				this.fought = true;
				Companions.call(s, this, "fight", 400);
			}

			// Too far from the player: there first, the gun up.
			if (this.follows && a.distance(s.pos()) > this.leash() + 5.0) {
				this.lower();
				this.go(s, s.pos(), this.kind.run() * 1.15, 2.0);
			} else {
				this.fight(s);
			}

			this.keepApart(s);
			return;
		}

		if (this.fought && !s.threatened()) {
			this.fought = false;
			this.lower();
			a.act("");
			Companions.call(s, this, "clear", 600);
		}

		if (this.follows) {
			this.follow(s);
		} else {
			this.idle(s);
		}

		this.keepApart(s);
	}

	/** At its post, or a step behind the player. */
	private void follow(VoyageSession s) {
		Actor a = this.actor;
		this.lower();
		Vec3 me = s.pos();
		double off = Math.hypot(me.x - a.x, me.z - a.z);
		Vec3 way = FightData.of(s).aimWay;
		double speed = Math.hypot(way.x, way.z);
		boolean moving = speed > 0.03;

		if (a.act.equals("ready") || a.act.equals("aim")) {
			a.act("");
		}

		if (s.talking()) {
			this.quiet = 0;
			this.sitUp();
			this.face(s.eye(), 8.0F);
			return;
		}

		if (moving || off > 5.0) {
			this.stillFor = 0;
			this.sitUp();
		} else {
			this.stillFor++;
		}

		a.pose = s.player().isShiftKeyDown() && a.pose != Actor.Pose.GROUND ? Actor.Pose.CROUCH : a.pose == Actor.Pose.CROUCH ? Actor.Pose.STAND : a.pose;

		// In the player's way: aside.
		double ahead = moving ? ((a.x - me.x) * way.x + (a.z - me.z) * way.z) / speed : 0.0;

		if (moving && off < 2.2 && ahead > 0.2) {
			double cross = (a.x - me.x) * way.z - (a.z - me.z) * way.x;
			double side = cross >= 0.0 ? 1.0 : -1.0;
			Vec3 to = a.pos().add(way.z / speed * side * 1.8, 0.0, -way.x / speed * side * 1.8);
			this.step(s, to, this.kind.run());
			return;
		}

		Vec3 slot = this.slot(s, way, speed);
		double left = Math.hypot(slot.x - a.x, slot.z - a.z);

		if (off > LOST || Math.abs(me.y - a.y) > 5.0 && off > 3.0) {
			this.far++;
		} else {
			this.far = Math.max(0, this.far - 2);
		}

		if (this.far > 30 && Companions.catchUp(s, this, this.far > 160 || off > 46.0)) {
			this.far = 0;
			return;
		}

		if (off > 3.4 && left > 1.0 || moving && left > 2.4) {
			// As fast as it takes: strolling beside, running after.
			double pace = off > 9.0 ? RUN : off > 5.0 ? Math.min(RUN, Math.max(4.4, speed * 21.0)) : Math.max(1.8, Math.min(6.0, speed * 20.0 * (left > 2.0 ? 1.12 : 0.95)));
			this.go(s, slot, pace, 0.7);
			return;
		}

		this.rest(s, off);
	}

	/** Its place: behind the player and to its own side, as they go (not as they look). */
	private Vec3 slot(VoyageSession s, Vec3 way, double speed) {
		Vec3 me = s.pos();
		Actor a = this.actor;
		Vec3 ahead = speed > 0.03 ? new Vec3(way.x / speed, 0.0, way.z / speed) : new Vec3(me.x - a.x, 0.0, me.z - a.z).normalize();
		double side = (this.place % 2 == 0 ? 1.0 : -1.0) * (1.4 + 0.5 * (this.place / 2));
		double back = 2.0 + this.place * 0.7;
		Vec3 at = me.add(-ahead.x * back - ahead.z * side, 0.0, -ahead.z * back + ahead.x * side);
		double floor = s.ways(a.place).floor(at.x, at.y, at.z, 1.6);
		return Double.isNaN(floor) || !s.ways(a.place).straight(me, new Vec3(at.x, floor, at.z)) ? me.subtract(ahead.scale(1.6)) : new Vec3(at.x, floor, at.z);
	}

	/** Nothing goes on: looks about, now and then at the player; after a while sits down. */
	private void rest(VoyageSession s, double off) {
		Actor a = this.actor;
		int turn = (this.now + a.id * 71) / 90 % 4;

		if (turn == 0 && off < 6.0) {
			a.lookAt(s.eye(), 5.0F, a.pose != Actor.Pose.GROUND);
		} else {
			this.lookAbout(s, a.yaw, 48.0F);
		}

		if (this.stillFor > 500 && a.pose == Actor.Pose.STAND && !s.threatened() && s.every("tmp.mate.sits." + a.key, 200)) {
			a.pose = Actor.Pose.GROUND;
		} else if (this.stillFor > 240 && a.pose == Actor.Pose.STAND && a.act.isEmpty()) {
			a.act(a.id % 2 == 0 ? "crossed" : "hips");
		}

		if (++this.quiet > 2400) {
			this.quiet = 0;
			Companions.call(s, this, "idle", 2400);
		}
	}

	private void sitUp() {
		Actor a = this.actor;

		if (a.pose == Actor.Pose.GROUND || a.pose == Actor.Pose.SIT || a.pose == Actor.Pose.LEAN) {
			a.pose = Actor.Pose.STAND;
		}

		if (a.act.equals("crossed") || a.act.equals("hips")) {
			a.act("");
		}
	}

	@Override
	protected void idle(VoyageSession s) {
		if (this.actor.pos().distanceToSqr(this.home) > 0.6) {
			this.sitUp();
			this.go(s, this.home, 2.6, 0.5);
		} else if (s.near(this.actor.pos(), 5.0)) {
			this.rest(s, this.actor.distance(s.pos()));
		} else {
			this.lookAbout(s, this.homeYaw, 40.0F);
		}
	}

	private void work(VoyageSession s) {
		Actor a = this.actor;
		Where at = this.taskAt;

		if (!this.taskThere) {
			this.sitUp();
			double off = a.pos().distanceTo(at.at());

			if (this.go(s, at.at(), off > 6.0 ? this.kind.run() : 3.0, 0.45)) {
				this.taskThere = true;
			} else if (this.taskAway == 0) {
				this.taskAway = this.now;
			} else if (this.now - this.taskAway > 360 && (this.now - this.taskAway > 700 || !Battle.watched(s, at.at()) && !Battle.watched(s, a.pos()))) {
				// (No way there, or none that is found: nobody has to wait for that.)
				a.at(at);
				this.taskAway = 0;
			} else if (off > 26.0 && ++this.far > 60 && !Battle.watched(s, at.at()) && !Battle.watched(s, a.pos())) {
				a.at(at);
				this.far = 0;
			}

			return;
		}

		a.yaw = Mth.approachDegrees(a.yaw, at.yaw(), 12.0F);
		a.headYaw = Mth.approachDegrees(a.headYaw, a.yaw, 8.0F);
		a.act(this.taskAct);

		if (this.taskLength < 0) {
			return;
		}

		this.taskDone++;
		a.progress = Mth.clamp((float) this.taskDone / Math.max(1, this.taskLength), 0.0F, 1.0F);

		if (this.taskDone >= this.taskLength) {
			Runnable then = this.taskThen;
			this.noTask();

			if (then != null) {
				then.run();
			}
		}
	}

	// --- Beaten -------------------------------------------------------------------------------------------------------

	@Override
	protected float guarded(VoyageSession s, Hit hit, float damage, float from) {
		// They look after themselves: not every bolt meets them.
		return hit.kind() == Kind.BOLT && random(s).nextFloat() < 0.4F ? 0.0F : damage;
	}

	@Override
	public void fell(VoyageSession s, Actor a, Hit hit) {
		if (this.downed) {
			return;
		}

		this.cancel();
		this.lower();
		this.downed = true;
		this.downAt = s.time();
		this.pressing = false;
		a.health = 1.0F;
		a.safe = true;
		a.pose = Actor.Pose.KNEEL;
		a.act("kneelhurt");
		a.react(3, Body.yaw(hit.from().x - a.x, hit.from().z - a.z), s.time());
		s.sound("story.body_fall", a.pos(), 0.9F, 1.0F);
		FightData.of(s).count("mate_down");
		Companions.fell(s, this);
	}

	private void lies(VoyageSession s) {
		Actor a = this.actor;
		a.pose = Actor.Pose.KNEEL;
		a.act("kneelhurt");

		if (this.now - this.downAt > DOWN) {
			if (!this.mustLive.isEmpty()) {
				s.fail(this.mustLive);
			} else if (!s.threatened()) {
				this.up(s, 0.4F);
			}
		}
	}

	/** How much of the time is left in which help helps (1..0). */
	public float bleeding() {
		return this.downed ? Mth.clamp(1.0F - (this.now - this.downAt) / (float) DOWN, 0.0F, 1.0F) : 0.0F;
	}

	/** On their feet again. */
	public void up(VoyageSession s, float health) {
		if (!this.downed) {
			return;
		}

		Actor a = this.actor;
		this.downed = false;
		a.safe = false;
		a.health = a.maxHealth * health;
		a.pose = Actor.Pose.STAND;
		a.act("");
		this.next = s.time() + 20;
		Companions.stood(s, this);
	}

	@Override
	public boolean unaware() {
		return false;
	}

	/** What they call: their own pool ({@code ~mate.<key>.<what>}), else everyone's. */
	public @Nullable String pool(String what) {
		for (String pool : List.of("mate." + this.actor.key + "." + what, "mate." + what)) {
			if (Script.talk("~" + pool) != null) {
				return pool;
			}
		}

		return null;
	}
}
