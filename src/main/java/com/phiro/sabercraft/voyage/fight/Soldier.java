package com.phiro.sabercraft.voyage.fight;

import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: everyone who fights on two legs, on whichever side: with a gun (they look for a place
 * with a clear line and something to hide behind, spread out round the player and shoot in turns) or
 * hand to hand (they come one or two at a time, the others wait round about). What makes a kind its
 * own is in {@link #special}: the long rifle's visible line, the rapid gun that turns slowly and
 * overheats, the shield, the electro staff that parries, the officer who calls for help.
 */
public class Soldier extends Foe {
	// Places to shoot from: how many are looked at, how long one stays.
	private static final int PLACES = 6;
	private static final int STAY = 70;

	protected @Nullable Vec3 spot;
	private int spotUntil;
	private int looked;
	private @Nullable Vec3 best;
	private double bestScore;
	private boolean covered;
	/** Its line to the target is clear. */
	protected boolean clear;
	private int clearAt = -1000;
	private int blindSince;
	/** The last tick of the fight, and since when it has not had a line to its target in it. */
	private int foughtAt = -1000;
	private int lostSince;
	/** Whether one of the places it looked at just now has a line. */
	private boolean stands;

	// The gun.
	protected int aiming = -1;
	private int aimLength;
	private int again = -1;
	private int burst;
	private float heat;
	/** The rapid gun's bolt sent back at it. */
	private int singed;
	private @Nullable Vec3 locked;

	/** The shield it has left (elite; 0: none). */
	private float shield;
	private boolean raised;
	private int parries;
	private int callAt = -1;
	/** It gets out of reach until then. */
	private int awayUntil = -1000;
	private boolean strafeLeft;
	protected Target target = Target.PLAYER;

	public Soldier(Actor actor, FoeKind kind) {
		super(actor, kind);
		this.shield = kind.id().equals("elite") ? 36.0F : 0.0F;

		if (this.shield > 0.0F) {
			actor.state |= SHIELD;
		}

		this.strafeLeft = actor.id % 2 == 0;
	}

	private boolean is(String id) {
		return this.kind.id().equals(id);
	}

	@Override
	protected boolean climbs() {
		return true;
	}

	@Override
	protected boolean swings() {
		return true;
	}

	@Override
	protected void cries(VoyageSession s, boolean loud) {
		boolean helmet = this.is("storm") || this.is("shock") || this.is("heavy") || this.is("scout") || this.is("elite");
		// (Everybody has a voice of their own.)
		float voice = 0.92F + Math.floorMod(this.actor.key.hashCode(), 9) * 0.02F;
		s.sound(helmet ? "voyage.grunt_helmet" : "voyage.grunt", this.actor.eye(), loud ? 0.9F : 0.55F, voice + random(s).nextFloat() * 0.05F);
	}

	/** Struck twice in a row whoever has a gun gets out of the blade's reach first. */
	@Override
	protected void answers(VoyageSession s) {
		if (this.kind.gun() != null && this.weight() < 1.5 && !this.guard) {
			this.awayUntil = this.stunned + 16;
		}
	}

	@Override
	protected double weight() {
		return this.is("heavy") ? 2.2 : this.is("elite") ? 1.3 : 1.0;
	}

	@Override
	protected Target target(VoyageSession s) {
		return this.target;
	}

	@Override
	protected void think(VoyageSession s) {
		if ((this.now + this.actor.id) % 10 == 0 || !this.target.stands(s)) {
			this.choose(s);
		}

		if (this.friendly()) {
			if (this.target.player()) {
				this.idle(s);
			} else {
				this.fight(s);
			}

			this.keepApart(s);
			return;
		}

		if (this.awake()) {
			this.actor.mark = 0;

			if (this.now >= this.reactAt) {
				this.fight(s);
			} else {
				this.face(this.squad.last == null ? s.eye() : this.squad.last.add(0.0, 1.4, 0.0), 18.0F);
			}
		} else {
			this.pressing = false;
			this.lower();

			if (this.squad.alarm == Squad.Alarm.SEARCH) {
				this.search(s);

				if (this.kind.gun() != null) {
					this.actor.act("ready");
				}
			} else {
				this.routine(s);
			}
		}

		this.keepApart(s);
	}

	/** A friend without an enemy: at its post. */
	protected void idle(VoyageSession s) {
		this.pressing = false;
		this.lower();

		if (this.actor.pos().distanceToSqr(this.home) > 1.5) {
			this.go(s, this.home, this.kind.run() * 0.7, 0.6);
		} else {
			this.lookAbout(s, this.homeYaw, 40.0F);
		}
	}

	/** Where a friend holds on to while it fights (its post; {@code Mate}: the player), or null: it goes where it likes. */
	protected @Nullable Vec3 anchor(VoyageSession s) {
		return this.friendly() ? this.home : null;
	}

	/** How far from there it goes. */
	protected double leash() {
		return 6.0;
	}

	/** Whom it fights: the player, or whoever of the other side is nearest (the player's friends too). */
	protected void choose(VoyageSession s) {
		if (this.actor.side == Actor.Side.ENEMY && !Fights.crowded(s)) {
			this.target = Target.PLAYER;
			return;
		}

		Target best = Target.PLAYER;
		double nearest = this.friendly() ? 40.0 : Math.max(3.0, this.actor.distance(s.pos()) * 0.75);

		for (Actor other : s.actors()) {
			if (other == this.actor || other.safe || other.down() || other.hidden || !other.place.equals(this.actor.place) || other.brain == null || !Fights.foes(this.actor, other)) {
				continue;
			}

			if (this.friendly() && other.brain instanceof Foe foe && !foe.awake()) {
				continue;
			}

			double off = other.pos().distanceTo(this.actor.pos());
			Vec3 anchor = this.anchor(s);

			// With bare hands only at whoever comes near what it holds.
			if (this.friendly() && this.kind.gun() == null && anchor != null && other.pos().distanceTo(anchor) > this.leash() + 3.0) {
				continue;
			}

			if (off < nearest) {
				nearest = off;
				best = new Target(other);
			}
		}

		if (!best.equals(this.target)) {
			this.target = best;
			this.spot = null;
			this.clear = false;
		}
	}

	/** The rifle comes down. */
	protected void lower() {
		if (this.aiming >= 0) {
			this.aiming = -1;
			this.actor.act("");
			this.actor.progress = 0.0F;
		}

		this.burst = 0;
		this.again = -1;
		this.actor.state &= ~(LASER | WARNED);
	}

	// --- In a fight ------------------------------------------------------------------------------------------

	protected void fight(VoyageSession s) {
		Actor a = this.actor;
		Vec3 at = this.target.pos(s);
		double distance = Math.hypot(at.x - a.x, at.z - a.z);

		if (this.now - this.foughtAt > 40) {
			this.lostSince = this.now;
		}

		this.foughtAt = this.now;

		if ((this.now + a.id) % 4 == 0) {
			boolean clear = distance < 70.0 && (Senses.clear(s, a.eye(), this.target.chest(s)) || Senses.clear(s, a.eye(), this.target.eye(s)));

			if (clear) {
				this.clearAt = this.now;
				this.blindSince = this.now;
				this.lostSince = this.now;
			}

			this.clear = clear;
		}

		this.anew(s);

		if (this.actor.side == Actor.Side.ENEMY && this.target.player() && !this.relentless && this.now - this.clearAt > 40 && this.squad.last != null
				&& this.now - this.squad.seenAt > 40) {
			// Lost: to where they were last.
			at = this.squad.last;
		}

		if (this.special(s, distance)) {
			return;
		}

		if (this.now < this.awayUntil && distance < 5.0) {
			Vec3 back = a.pos().add((a.x - at.x) / Math.max(0.2, distance) * 1.6, 0.0, (a.z - at.z) / Math.max(0.2, distance) * 1.6);
			this.face(this.target.eye(s), 20.0F);

			if (s.ways(a.place).straight(a.pos(), this.ground(s, back, back))) {
				this.step(s, back, this.kind.run() * 0.9);
				return;
			}

			this.awayUntil = this.now;
		}

		if (this.kind.gun() == null || this.shield > 0.0F || this.is("elite")) {
			this.closeIn(s, at, distance);
		} else {
			this.shootout(s, at, distance);
		}
	}

	/**
	 * One of those who come straight for the player, and for more than half a minute there was no way (fallen
	 * off a quay, behind a crate): it comes once more from where it came, unless somebody looks.
	 */
	private void anew(VoyageSession s) {
		if (this.relentless && !this.guard && this.actor.side == Actor.Side.ENEMY && this.target.player() && this.now - this.lostSince > 700) {
			this.lostSince = this.now;

			if (this.actor.pos().distanceTo(this.home) > 3.0 && !Battle.watched(s, this.actor.pos()) && !Battle.watched(s, this.home) && s.pos().distanceTo(this.home) > 5.0) {
				this.actor.at(new Where(this.actor.place, this.home, this.homeYaw));
				this.spot = null;
			}
		}
	}

	/** What only its kind does. Returns whether that is all for this tick. */
	private boolean special(VoyageSession s, double distance) {
		if (this.is("officer") && !this.friendly()) {
			if (this.callAt < 0 && !this.squad.called && this.squad.size > 0 && (this.squad.alive() <= Math.max(1, this.squad.size / 2) || this.age > 240) && distance > 6.0) {
				this.callAt = this.now + 44;
				this.squad.called = true;
				Voices.say(s, this.actor, "call", 0);
			}

			if (this.callAt > 0) {
				this.actor.act("lookout");
				this.actor.progress = 1.0F - (this.callAt - this.now) / 44.0F;
				this.face(s.eye(), 8.0F);

				if (this.now >= this.callAt) {
					this.callAt = 0;
					this.actor.act("");
					this.actor.progress = 0.0F;
					s.set("tmp.called." + this.squad.id);
					s.sound("voyage.comm_out", this.actor.eye(), 0.9F, 1.0F);
				}

				return true;
			}
		}

		return false;
	}

	@Override
	protected void dropped(VoyageSession s) {
		this.lower();
		this.callAt = this.callAt > 0 ? 0 : this.callAt;

		if (this.shield > 0.0F) {
			this.loseShield(s);
		}
	}

	private void loseShield(VoyageSession s) {
		this.shield = 0.0F;
		this.actor.state &= ~SHIELD;
		Fx.send(s, "shield_break", this.actor.eye(), 0);
		FightData.of(s).count("shield");
	}

	// Hand to hand.

	private void closeIn(VoyageSession s, Vec3 at, double distance) {
		Actor a = this.actor;
		int most = 1 + Math.max(0, s.difficulty().ordinal());
		boolean level = Math.abs(at.y - a.y) < 2.0;
		boolean turn = this.pressing || this.squad.pressing(a) < most;
		this.face(this.target.eye(s), distance < 6.0 ? 14.0F : 10.0F);
		a.act(this.kind.held().isEmpty() ? "" : "ready");

		if (!turn || this.now < this.next && distance < 6.0 && this.waits()) {
			// The others wait round about, never quite still.
			this.pressing = false;
			this.circle(s, at, distance, 4.6 + (a.id % 3) * 0.7);

			// Someone with a pistol does not wait idly.
			if (this.kind.gun() != null && this.clear && distance > 4.0) {
				this.gun(s, distance);
			}

			return;
		}

		this.pressing = true;
		double reach = this.reach();

		if (distance > reach - 0.35 || !level) {
			this.go(s, at, this.kind.run() * (distance > 7.0 ? 1.0 : 0.85), 0.9);

			// (No way there: whoever stands in water is not safe from those who can shoot.)
			if (this.noWay() && this.kind.gun() != null && this.clear) {
				this.gun(s, distance);
			}

			return;
		}

		this.circle(s, at, distance, reach - 0.7);

		if (this.now >= this.next && level && this.mayStrike(s)) {
			List<Blow> known = this.kind.blows();
			this.begin(s, known.get(this.pick(s, known, distance)));
		}
	}

	private boolean waits() {
		return this.kind.gun() == null && !this.is("shock");
	}

	private double reach() {
		double reach = 0.0;

		for (Blow blow : this.kind.blows()) {
			reach = Math.max(reach, blow.reach());
		}

		return Math.max(1.6, reach - 0.4);
	}

	private int lastBlow = -1;

	private int pick(VoyageSession s, List<Blow> known, double distance) {
		double sum = 0.0;
		double[] weights = new double[known.size()];

		for (int i = 0; i < weights.length; i++) {
			Blow blow = known.get(i);
			weights[i] = distance > blow.reach() - 0.2 ? 0.05 : (i == this.lastBlow ? 0.4 : 1.0) * (blow.name().equals("bash") && Blow.guardTicks(s) > 30 ? 2.5 : 1.0);
			sum += weights[i];
		}

		double roll = random(s).nextDouble() * sum;

		for (int i = 0; i < weights.length; i++) {
			roll -= weights[i];

			if (roll <= 0.0) {
				this.lastBlow = i;
				return i;
			}
		}

		return 0;
	}

	/** Not two blows of different enemies at once. */
	private boolean mayStrike(VoyageSession s) {
		if (!this.target.player()) {
			return true;
		}

		FightData d = FightData.of(s);

		if (this.now < d.truceUntil || this.now - d.blowAt < 8 || Blow.mercy(s)) {
			return false;
		}

		for (Squad squad : d.squads.values()) {
			for (Foe foe : squad.men) {
				if (foe != this && foe.blow() != null && !foe.falling(0) && foe.blowAge < 9) {
					return false;
				}
			}
		}

		return true;
	}

	/** Round the target at that distance. */
	private void circle(VoyageSession s, Vec3 at, double distance, double wanted) {
		Actor a = this.actor;
		double dx = (a.x - at.x) / Math.max(0.1, distance);
		double dz = (a.z - at.z) / Math.max(0.1, distance);

		if (this.body.blocked || (this.now + a.id * 13) % 90 == 0) {
			this.strafeLeft = !this.strafeLeft;
		}

		double side = this.strafeLeft ? 1.0 : -1.0;
		double out = Mth.clamp((wanted - distance) * 0.8, -1.0, 1.0);
		Vec3 to = a.pos().add(dx * out * 2.0 - dz * side, 0.0, dz * out * 2.0 + dx * side);
		this.step(s, to, distance > wanted + 3.0 ? this.kind.run() : this.kind.walk() * 1.35);
	}

	// With a gun.

	private void shootout(VoyageSession s, Vec3 at, double distance) {
		Actor a = this.actor;
		Gun gun = this.kind.gun();
		boolean close = distance < this.reach() && Math.abs(at.y - a.y) < 1.6;

		if (close && this.clear && this.now >= this.next && this.burst == 0 && this.mayStrike(s)) {
			this.lower();
			this.begin(s, this.kind.blows().get(0));
			return;
		}

		boolean steady = this.aiming >= 0 && (gun == Gun.LONG || gun == Gun.RAPID);
		this.place(s, at, distance);

		if (!steady && this.spot != null) {
			double off = Math.hypot(this.spot.x - a.x, this.spot.z - a.z);

			if (off > 0.7 || Math.abs(this.spot.y - a.y) > 2.2) {
				// Backwards or sideways slowly, the eyes on the target; a long way running.
				boolean runs = off > 6.0 && this.aiming < 0;

				if (!runs) {
					this.face(this.target.eye(s), this.turn());
				}

				this.go(s, this.spot, runs ? this.kind.run() : this.kind.run() * 0.62, 0.6);
				a.pose = Actor.Pose.STAND;
			} else {
				this.face(this.target.eye(s), this.turn());
				// Behind low cover it kneels between its shots.
				a.pose = this.covered && this.aiming < 0 && this.burst == 0 && this.next - this.now > 8 ? Actor.Pose.CROUCH : Actor.Pose.STAND;
			}
		} else {
			this.face(this.target.eye(s), this.turn());
			a.pose = Actor.Pose.STAND;
		}

		this.gun(s, distance);
	}

	private float turn() {
		return this.is("heavy") ? this.burst > 0 ? 1.9F : 5.0F : this.is("scout") ? this.aiming >= 0 ? 7.0F : 12.0F : 20.0F;
	}

	/** Looks for a better place, one a tick: a clear line, the right distance, something to hide behind, away from the others. */
	private void place(VoyageSession s, Vec3 at, double distance) {
		Actor a = this.actor;
		Vec3 anchor = this.anchor(s);
		boolean strayed = anchor != null && this.now % 10 == 0 && a.pos().distanceTo(anchor) > this.leash() + 2.5;
		boolean bad = strayed || this.now - this.blindSince > 30 || distance < this.kind.near() * 0.75 && this.now % 20 == 0 || distance > this.kind.far() * 1.35;

		if (this.guard && !bad) {
			return;
		}

		if (this.looked == 0 && (this.spot == null || this.now > this.spotUntil || bad && this.spotUntil - this.now < STAY - 20)) {
			this.looked = PLACES;
			this.best = null;
			this.bestScore = -1.0E9;
			this.stands = false;
		}

		if (this.looked <= 0 || (this.now + a.id) % 2 != 0) {
			return;
		}

		this.looked--;
		Vec3 to = this.candidate(s, at, distance);
		double floor = s.ways(a.place).floor(to.x, to.y, to.z, 3.0);

		if (!Double.isNaN(floor)) {
			to = new Vec3(to.x, floor, to.z);
			double off = Math.hypot(to.x - at.x, to.z - at.z);
			double score = random(s).nextDouble() * 1.5 - Math.abs(off - (this.kind.near() + this.kind.far()) / 2.0) * 0.25 - to.distanceTo(a.pos()) * 0.22;
			Vec3 chest = this.target.chest(s);
			boolean stands = Senses.clear(s, to.add(0.0, 1.6, 0.0), chest);
			score += stands ? 7.0 : 0.0;
			this.stands |= stands;

			if (stands && !Senses.clear(s, to.add(0.0, 0.7, 0.0), chest)) {
				score += 3.5;
			}

			score += Mth.clamp(to.y - at.y, -2.0, 3.0) * 0.4;

			for (Foe foe : this.squad.men) {
				if (foe != this && !foe.actor.down()) {
					double apart = foe instanceof Soldier other && other.spot != null ? other.spot.distanceTo(to) : foe.actor.distance(to);
					score -= apart < 3.5 ? (3.5 - apart) * 1.6 : 0.0;
				}
			}

			if (score > this.bestScore) {
				this.bestScore = score;
				this.best = to;
				this.covered = stands && score > 6.0 && !Senses.clear(s, to.add(0.0, 0.7, 0.0), chest);
			}
		}

		if (this.looked == 0) {
			// (No line for long, and from nowhere round about: up to them.)
			boolean near = !this.stands && !this.guard && anchor == null && this.now - this.lostSince > 100;
			this.spot = this.best != null && !near ? this.best : at;
			this.spotUntil = this.now + STAY + random(s).nextInt(60);
			this.blindSince = this.now;
		}
	}

	private Vec3 candidate(VoyageSession s, Vec3 at, double distance) {
		Actor a = this.actor;
		Vec3 anchor = this.anchor(s);

		if (anchor != null) {
			double angle = random(s).nextDouble() * Math.PI * 2.0;
			double r = 1.8 + random(s).nextDouble() * (this.leash() - 1.8);
			return anchor.add(Math.cos(angle) * r, 0.0, Math.sin(angle) * r);
		}

		// (On another floor than its target and blind there: down the stairs, or up.)
		boolean other = Math.abs(at.y - a.y) > 1.8 && this.now - this.clearAt > 60;
		List<Vec3> marks = Fights.coverMarks(s, a.pos(), 18.0);

		if (!marks.isEmpty() && this.looked % 2 == 0) {
			return marks.get(random(s).nextInt(marks.size()));
		}

		// Everyone from a side of their own.
		int place = Math.max(0, this.squad.men.indexOf(this));
		double base = Math.atan2(a.z - at.z, a.x - at.x);
		double spread = (place % 2 == 0 ? 1.0 : -1.0) * (0.25 + 0.4 * (place / 2)) * (this.looked % 3 == 0 ? 1.8 : 1.0);
		double angle = base + (this.looked == PLACES - 1 ? 0.0 : spread * random(s).nextDouble() + (random(s).nextDouble() - 0.5) * 0.9);
		double want = this.kind.near() + (this.kind.far() - this.kind.near()) * (0.25 + 0.6 * random(s).nextDouble());
		double r = this.now - this.clearAt > 60 ? Math.max(3.0, distance * 0.55) : Mth.lerp(0.65, distance, want);
		return new Vec3(at.x + Math.cos(angle) * r, other && (this.looked % 2 == 0 || !marks.isEmpty()) ? at.y : a.y, at.z + Math.sin(angle) * r);
	}

	/** The gun: a pause, it comes up and aims (seen, heard), the shot; now and then a second at once. */
	private void gun(VoyageSession s, double distance) {
		Actor a = this.actor;
		Gun gun = this.kind.gun();
		FightData d = FightData.of(s);

		if (gun == null) {
			return;
		}

		this.heat = Math.max(0.0F, this.heat - 0.01F);

		if (this.burst > 0) {
			this.burstOn(s, gun);
			return;
		}

		if (this.again > 0 && this.now >= this.again) {
			this.again = -1;

			if (this.clear) {
				this.fire(s, gun, 0.6F);
			}
		}

		if (this.aiming >= 0) {
			this.aiming++;
			a.act("aim");
			a.progress = Math.min(1.0F, (float) this.aiming / this.aimLength);
			boolean longGun = gun == Gun.LONG;

			if (longGun) {
				a.state |= LASER;
				int left = this.aimLength - this.aiming;

				if (left == 9) {
					// From here on the line stands still: out of it, and it misses.
					this.locked = this.target.chest(s);
					a.state |= WARNED;
				}

				if (this.locked != null) {
					this.face(this.locked, 20.0F);
				}
			}

			if (this.now - this.clearAt > (longGun ? 26 : 10)) {
				this.lower();
				this.locked = null;
				this.next = this.now + 12;
				return;
			}

			if (this.aiming >= this.aimLength) {
				if (gun == Gun.RAPID) {
					this.aiming = -1;
					this.burst = 48;
					return;
				}

				if (!longGun && !this.squad.volley(s)) {
					return;
				}

				this.fire(s, gun, 1.0F);
				this.aiming = -1;
				a.state &= ~(LASER | WARNED);
				a.progress = 0.0F;
				this.locked = null;
				this.next = this.now + s.difficulty().ticks(gun.pause() + random(s).nextInt(gun.random()), s.difficulty().cooldown);

				if (random(s).nextFloat() < gun.again()) {
					this.again = this.now + 7;
				}

				if (longGun && (distance < 14.0 || random(s).nextInt(3) == 0)) {
					this.spotUntil = this.now;
				}
			}

			return;
		}

		if (a.act.equals("aim") || a.act.equals("fire") && this.now - a.actSince > 8) {
			a.act("ready");
		}

		boolean facing = Math.abs(Mth.wrapDegrees(Body.yaw(this.target.pos(s).x - a.x, this.target.pos(s).z - a.z) - a.yaw)) < 35.0F;

		if (this.now >= this.next && this.clear && facing && distance <= gun.range() && (this.now >= d.truceUntil || !this.target.player())) {
			this.aiming = 0;
			this.aimLength = Math.max(6, s.difficulty().ticks(gun.aim(), s.difficulty().aim));
			this.locked = null;

			if (gun == Gun.LONG) {
				s.sound("ship.power_up", a.eye(), 0.8F, 2.0F);
			} else if (gun == Gun.RAPID) {
				s.sound("ship.power_up", a.eye(), 1.0F, 1.4F);
			}
		}
	}

	/** The rapid gun: a bolt every third tick where it looks, and it turns slowly: run round it. */
	private void burstOn(VoyageSession s, Gun gun) {
		Actor a = this.actor;
		this.burst--;
		a.act("fire");
		a.progress = 1.0F;
		this.face(this.target.eye(s), this.turn());

		if (this.burst % 3 == 0) {
			Vec3 from = this.muzzle();
			Vec3 chest = this.target.chest(s);
			double distance = from.distanceTo(chest);
			Vec3 look = Body.look(a.yaw);
			double up = (chest.y - from.y) / Math.max(1.0, distance);
			double wide = 0.035 * s.difficulty().spread;
			Vec3 way = new Vec3(look.x + (random(s).nextDouble() - 0.5) * wide * 2.0, up + (random(s).nextDouble() - 0.5) * wide, look.z + (random(s).nextDouble() - 0.5) * wide * 2.0);
			Bolts.shoot(s, this, gun, from, way.normalize(), this.target);
		}

		if (this.burst == 0) {
			a.act("ready");
			a.progress = 0.0F;
			this.next = this.now + s.difficulty().ticks(gun.pause() + random(s).nextInt(gun.random()), s.difficulty().cooldown);
		}
	}

	public Vec3 muzzle() {
		Vec3 look = Body.look(this.actor.yaw);
		double h = this.actor.height * this.actor.scale * (this.actor.pose == Actor.Pose.CROUCH ? 0.55 : 0.74);
		return this.actor.pos().add(look.x * 0.75 - look.z * 0.12, h, look.z * 0.75 + look.x * 0.12);
	}

	private void fire(VoyageSession s, Gun gun, float aim) {
		Actor a = this.actor;
		a.act("fire");
		a.actSince = this.now;
		Vec3 from = this.muzzle();
		Vec3 to = this.locked != null ? this.locked : Bolts.aim(s, this, gun, from, this.target, aim);
		Vec3 way = to.subtract(from);

		// Never into a wall right before the barrel, nor backwards.
		if (!Senses.clear(s, a.eye(), from) || way.lengthSqr() < 0.5) {
			from = a.eye().add(Body.look(a.yaw).scale(0.35));
			way = to.subtract(from);
		}

		Bolts.shoot(s, this, gun, from, way.normalize(), this.target);
	}

	// --- Being hit ----------------------------------------------------------------------------------------------

	@Override
	protected float guarded(VoyageSession s, Hit hit, float damage, float from) {
		Actor a = this.actor;

		if (this.shield > 0.0F && !this.isStunned() && this.front(from, 65.0F) && this.blow() == null) {
			this.shield -= hit.kind() == Kind.BOLT ? 6.0F : damage * (hit.heavy() ? 1.2F : 0.7F);
			a.react(6, from, s.time());
			Fx.send(s, "shield", a.pos().add(0.0, 1.1, 0.0).add(Body.look(a.yaw).scale(0.5)), 0);

			if (this.shield <= 0.0F) {
				this.loseShield(s);
				a.act("stagger");
				this.stun(s, 28);
			}

			return 0.0F;
		}

		if (this.is("shock") && hit.kind() != Kind.THROWN && !this.isStunned() && this.awake() && this.front(from, 70.0F) && this.blow == null) {
			// It parries in front; a full stroke wears it out, and after a few it must open.
			this.parries += hit.heavy() ? 2 : 1;
			a.react(6, from, s.time());
			a.act("block");
			Fx.send(s, hit.kind() == Kind.BOLT ? "blocked_bolt" : "parried", a.pos().add(0.0, 1.2, 0.0).add(Body.look(a.yaw).scale(0.6)), 0);

			if (this.parries >= 4) {
				this.parries = 0;
				a.act("stagger");
				this.stun(s, 26);
				return hit.heavy() ? damage * 0.5F : 0.0F;
			}

			// ... and it answers.
			if (hit.kind() == Kind.SABER) {
				this.next = Math.min(this.next, s.time() + 5);
			}

			return 0.0F;
		}

		if (this.is("heavy")) {
			if (hit.kind() == Kind.BOLT && this.front(from, 80.0F)) {
				// Its own bolts: the gun runs hot.
				if (++this.singed >= 5) {
					this.singed = 0;
					this.lower();
					a.react(7, from, s.time());
					a.act("stagger");
					Fx.send(s, "overheat", this.muzzle(), 0);
					FightData.of(s).count("overheat");
					this.stun(s, 60);
				}

				return damage * 0.35F;
			}

			if (this.front(from, 60.0F) && !this.isStunned()) {
				Fx.send(s, "armour", a.pos().add(0.0, 1.2, 0.0), 0);
				return damage * 0.5F;
			}
		}

		return damage;
	}

	@Override
	public void stun(VoyageSession s, int ticks) {
		this.lower();
		this.locked = null;
		this.actor.pose = Actor.Pose.STAND;
		super.stun(s, ticks);

		if (this.actor.act.equals("aim") || this.actor.act.equals("fire")) {
			this.actor.act("");
		}
	}

	@Override
	protected void parried(VoyageSession s, Blow blow) {
		super.parried(s, blow);

		if (this.shield > 0.0F) {
			this.loseShield(s);
		}
	}

	@Override
	public void calm() {
		super.calm();
		this.lower();
	}
}
