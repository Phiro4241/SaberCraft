package com.phiro.sabercraft.voyage.fight;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: a probe droid: it hovers over its round, calls the others when it has seen the player
 * and stings with light bolts, always a little out of reach. The Force brings it down.
 */
public final class Probe extends Foe {
	private double height = 3.2;
	private double vx;
	private double vz;
	private int aiming = -1;
	private int grounded;
	private boolean called;
	private boolean left;

	public Probe(Actor actor, FoeKind kind) {
		super(actor, kind);
		this.left = actor.id % 2 == 0;
		actor.y += this.height;
	}

	@Override
	protected boolean floats() {
		return this.grounded <= 0;
	}

	@Override
	protected void think(VoyageSession s) {
		Actor a = this.actor;

		if (this.grounded > 0) {
			this.grounded--;
			return;
		}

		Vec3 goal;
		double speed = this.kind.walk();

		if (this.awake()) {
			a.mark = 0;

			if (!this.called) {
				this.called = true;
				this.next = this.now + 40;
				s.sound("voyage.probe_alert", a.eye(), 1.0F, 1.0F);
				s.set("tmp.called." + this.squad.id);
				Fights.alert(s, a.pos(), 30.0);
			}

			Vec3 at = s.pos();
			double dx = a.x - at.x;
			double dz = a.z - at.z;
			double flat = Math.max(0.5, Math.hypot(dx, dz));

			if ((this.now + a.id * 7) % 110 == 0) {
				this.left = !this.left;
			}

			double turn = this.left ? 0.5 : -0.5;
			// After every second shot it comes down for a closer look: within reach of a blade.
			boolean low = this.now < this.lowUntil;
			double want = low ? 2.2 : 6.5;
			double angle = Math.atan2(dz, dx) + turn;
			goal = new Vec3(at.x + Math.cos(angle) * want, at.y, at.z + Math.sin(angle) * want);
			speed = this.kind.run();
			this.height = low ? 1.3 : 2.7 + Math.sin(this.age * 0.05) * 0.5;
			this.face(s.eye(), 12.0F);
			boolean clear = (this.now + a.id) % 4 != 0 || Senses.clear(s, a.eye(), s.eye());

			if (this.aiming >= 0) {
				this.aiming++;
				a.progress = Math.min(1.0F, this.aiming / (float) this.kind.gun().aim());

				if (this.aiming >= this.kind.gun().aim() && this.squad.volley(s)) {
					this.aiming = -1;
					a.progress = 0.0F;
					a.act("");

					if (++this.shots % 2 == 0) {
						this.lowUntil = this.now + 60;
					}

					this.next = (this.lowUntil > this.now ? 60 : 0) + this.now + s.difficulty().ticks(this.kind.gun().pause() + random(s).nextInt(14), s.difficulty().cooldown);
					Vec3 from = a.pos().add(0.0, 0.2, 0.0).add(Body.look(a.yaw).scale(0.5));
					Vec3 to = Bolts.aim(s, this, this.kind.gun(), from, Target.PLAYER, 0.9F);
					Bolts.shoot(s, this, this.kind.gun(), from, to.subtract(from).normalize(), Target.PLAYER);
				}
			} else if (this.now >= this.next && clear && flat < 20.0 && this.now >= FightData.of(s).truceUntil) {
				this.aiming = 0;
				a.act("aim");
			}
		} else {
			this.aiming = -1;
			a.progress = 0.0F;
			a.act("");
			Vec3 last = this.squad.alarm == Squad.Alarm.SEARCH ? this.squad.last : null;
			goal = last != null ? last : this.next(s);
			this.height = 3.0 + Math.sin(this.age * 0.04) * 0.3;
			float to = Body.yaw(goal.x - a.x, goal.z - a.z);
			a.yaw = Mth.approachDegrees(a.yaw, to + Mth.sin(this.age * 0.05F) * 40.0F, 5.0F);
			a.headYaw = a.yaw;
			a.headPitch = 20.0F;
			a.mark = this.suspicion > 0.3F ? 1 : 0;
		}

		this.fly(s, goal, speed);
	}

	private int at;
	private int shots;
	private int lowUntil;

	/** The next place of its round (it hovers from one to the next). */
	private Vec3 next(VoyageSession s) {
		if (this.round.isEmpty()) {
			return this.home;
		}

		Vec3 goal = this.round.get(this.at % this.round.size()).at();

		if (Math.hypot(goal.x - this.actor.x, goal.z - this.actor.z) < 1.0) {
			this.at++;
		}

		return goal;
	}

	private void fly(VoyageSession s, Vec3 goal, double speed) {
		Actor a = this.actor;
		double dx = goal.x - a.x;
		double dz = goal.z - a.z;
		double flat = Math.hypot(dx, dz);
		double most = speed / 20.0;
		double wx = flat < 0.3 ? 0.0 : dx / flat * most;
		double wz = flat < 0.3 ? 0.0 : dz / flat * most;
		this.vx += (wx - this.vx) * 0.12;
		this.vz += (wz - this.vz) * 0.12;
		Vec3 to = a.pos().add(this.vx, 0.0, this.vz);

		if (Senses.clear(s, a.eye(), to.add(this.vx * 6.0, 0.4, this.vz * 6.0))) {
			a.x = to.x;
			a.z = to.z;
		} else {
			this.vx *= -0.3;
			this.vz *= -0.3;
			this.left = !this.left;
			this.height = Math.min(5.0, this.height + 0.6);
		}

		// Over the floor under it (or the player's height, over an abyss).
		double floor = s.ways(a.place).floor(a.x, a.y - this.height, a.z, 3.0);
		double want = (Double.isNaN(floor) ? s.pos().y : floor) + this.height;
		a.y += Mth.clamp((want - a.y) * 0.1, -0.12, 0.12);
		a.driven = (float) Math.hypot(this.vx, this.vz);
	}

	@Override
	public boolean force(VoyageSession s, Actor a, boolean push, float strength) {
		boolean done = super.force(s, a, push, strength);
		this.grounded = 50;
		this.body.ground = false;
		this.aiming = -1;
		a.act("");
		this.stun(s, 55);
		return done;
	}

	@Override
	public float struck(VoyageSession s, Actor a, Hit hit) {
		float damage = super.struck(s, a, hit);

		if (hit.kind() == Kind.BOLT) {
			this.vx *= 0.2;
			this.vz *= 0.2;
		}

		return damage;
	}

	@Override
	public void fell(VoyageSession s, Actor a, Hit hit) {
		super.fell(s, a, hit);
		this.body.ground = false;
		s.effect("sparks", a.pos(), 1.0);
		s.sound("ship.small_blast", a.pos(), 0.8F, 1.4F);
	}

	@Override
	protected String fallSound() {
		return "ship.impact";
	}
}
