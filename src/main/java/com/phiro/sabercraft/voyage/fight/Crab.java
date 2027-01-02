package com.phiro.sabercraft.voyage.fight;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;

/**
 * Phase 34: a limecrab: a rock until someone steps near. Its shell stops everything from in front;
 * its back is soft, and it turns slowly; a push throws it over and leaves it kicking for a while.
 */
public final class Crab extends Foe {
	/** Bit of {@link Actor#state}: still a rock; lying on its back. */
	public static final int ROCK = 1;
	public static final int OVER = 2;
	/** It runs home sideways. */
	public static final int SIDLES = 4;
	private static final double WAKES = 5.0;
	/** So much higher or lower somebody is out of its reach. */
	private static final double REACH = 3.2;

	private boolean rock = true;
	private int over;
	/** For how long the player has been out of its reach. */
	private int apart;

	public Crab(Actor actor, FoeKind kind) {
		super(actor, kind);
		actor.state |= ROCK;
		actor.act("sleep");
	}

	public boolean asleep() {
		return this.rock;
	}

	@Override
	protected Ways.@Nullable Shut shut(VoyageSession s) {
		return Rooms.shut(s, this.actor, this.home);
	}

	@Override
	public boolean hands() {
		return false;
	}

	@Override
	protected double weight() {
		return 1.4;
	}

	@Override
	protected void think(VoyageSession s) {
		Actor a = this.actor;

		if (this.rock) {
			// (Whoever drives past is gone before it has its legs out: then it stays a rock.)
			boolean past = Vehicles.riding(s) && s.player().getKnownMovement().horizontalDistance() > 0.2;
			boolean near = a.distance(s.pos()) < (s.player().isShiftKeyDown() ? WAKES * 0.45 : WAKES) && Math.abs(a.y - s.pos().y) <= REACH && !past && !s.has("tmp.unseen");

			if (near || this.relentless) {
				this.wake(s);
			}

			return;
		}

		if (this.over > 0) {
			a.state |= OVER;

			if (--this.over == 0) {
				a.state &= ~OVER;
				this.next = this.now + 16;
			}

			return;
		}

		Vec3 at = s.pos();
		double distance = Math.hypot(at.x - a.x, at.z - a.z);

		// (Up on the quay or down in the basin: it does not get there. After a moment it gives up, and nobody has anything to fear from it.)
		this.apart = Math.abs(at.y - a.y) > REACH ? this.apart + 1 : 0;

		if (!this.relentless && (distance > 16.0 || at.distanceTo(this.home) > 22.0 || this.apart > 30)) {
			// Back to its place, and a rock again.
			a.state |= SIDLES;

			if (this.go(s, this.home, this.kind.run(), 0.7)) {
				this.rock = true;
				this.squad.alarm = Squad.Alarm.CALM;
				this.calm();
				a.state = a.state & ~SIDLES | ROCK;
				a.act("sleep");
				a.health = a.maxHealth;
			}

			return;
		}

		a.state &= ~SIDLES;

		if (this.apart == 0) {
			s.threat(50);
		}

		// It turns slowly: go round it.
		this.face(s.eye(), 3.2F);
		double off = Math.abs(Mth.wrapDegrees(Body.yaw(at.x - a.x, at.z - a.z) - a.yaw));

		if (distance > 2.1) {
			if (off < 60.0) {
				this.go(s, at, this.kind.run(), 1.6);
			}
		} else if (this.now >= this.next && off < 40.0 && this.now - FightData.of(s).blowAt > 8) {
			this.pressing = true;
			this.begin(s, this.kind.blows().get(random(s).nextInt(3) == 0 || Blow.guardTicks(s) > 25 ? 0 : 1));
		}
	}

	private void wake(VoyageSession s) {
		this.rock = false;
		this.actor.state &= ~ROCK;
		this.actor.act("");
		this.actor.react(8, this.actor.yaw, this.now);
		this.squad.rouse(s, s.pos());
		this.next = this.now + 22;
		s.sound("voyage.crab_wake", this.actor.eye(), 1.0F, 1.0F);
		s.effect("dust", this.actor.pos(), 1.0);
	}

	@Override
	protected void sense(VoyageSession s) {
	}

	@Override
	protected void blowBegins(VoyageSession s, Blow blow) {
		s.sound("voyage.crab_click", this.actor.eye(), 1.0F, blow.name().equals("slam") ? 0.8F : 1.1F);
	}

	@Override
	protected void lands(VoyageSession s, Blow blow, Target target) {
		super.lands(s, blow, target);

		if (blow.name().equals("slam")) {
			s.sound("voyage.crab_slam", this.actor.pos(), 1.0F, 1.0F);
			s.effect("dust", this.actor.pos().add(Body.look(this.actor.yaw).scale(1.4)), 1.0);
			s.shake(0.4, 6);
		}
	}

	@Override
	protected float guarded(VoyageSession s, Hit hit, float damage, float from) {
		if (this.over > 0 || this.isStunned() && !this.rock) {
			return damage * 1.4F;
		}

		if (this.rock) {
			this.wake(s);
		}

		if (this.front(from, 95.0F)) {
			Fx.send(s, "armour", this.actor.pos().add(0.0, 0.8, 0.0).add(Body.look(from).scale(0.6)), 0);
			return hit.heavy() ? damage * 0.12F : 0.0F;
		}

		return damage * 1.25F;
	}

	@Override
	public boolean force(VoyageSession s, Actor a, boolean push, float strength) {
		if (this.rock) {
			this.wake(s);
		}

		boolean done = super.force(s, a, push, strength);

		if (push) {
			this.over = 90;
			a.state |= OVER;
			a.react(4, a.yaw, s.time());
			this.stun(s, 20);
			FightData.of(s).count("crab_over");
		}

		return done;
	}

	@Override
	protected String fallSound() {
		return "voyage.crab_slam";
	}
}
