package com.phiro.sabercraft.client.voyage.flight;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.voyage.craft.Stormcraft;

/**
 * Phase 34: a fight with the player at the stick of the petrel. The mouse says where one wants to go; the
 * ship follows as fast as it can turn, leans into the turn and shoots where one looks. Here is how she
 * flies, shoots, is hurt and mends, what it is like to be in a tunnel with her, and the camera; what there
 * is to do is the business of {@link SortieBattle}.
 */
abstract class PilotBattle extends Battle {
	// --- How she flies (blocks and degrees a tick) -----------------------------------------------------
	private static final double SLOW = 0.8;
	static final double CRUISE = 1.6;
	private static final double FAST = 2.35;
	private static final double BOOST = 3.9;
	private static final float TURN = 4.8F;
	private static final float NOD = 4.1F;
	static final int ROLL = 15;
	static final double GUN = 9.5;
	static final double SIZE = 2.3;
	static final int ROCKETS = 4;
	/** The model is made as large as a boat; up here she is a little less. */
	static final float SCALE = 0.8F;
	private static final int GOLD_BOLT = 0xFFD070;
	private static final int THREAD = 15;

	final Ship me = new Ship(Ship.Kind.MATE, false, Vec3.ZERO, 0.0F, 0.0F);
	Vec3 speed = new Vec3(0.0, 0.0, CRUISE);
	float shield = 100.0F;
	/** What is left to boost with, 0..100. */
	float energy = 100.0F;
	private boolean tired;
	private boolean boosting;
	private float boost;
	private float boost0;
	int rolling;
	private int rollWay = 1;
	private float turnYaw;
	private float turnPitch;
	private float aimYaw;
	private float aimYaw0;
	private float aimPitch;
	private float aimPitch0;
	private float sway;
	private float sway0;
	private float lift;
	private float lift0;
	boolean inside;
	private int shots;
	int rockets = ROCKETS;
	private boolean held;
	/** What a rocket is being laid on, and how far that is (0..1). */
	@Nullable Ship lock;
	float locked;
	int failed;
	int won;
	private int spared;
	int scrape;
	private boolean shieldTold;
	/** Ticks since something was missed by a hair. */
	int brushed = 999;
	private float rush;
	private float rush0;
	/** How freely she flies: 1; less with something on the hook or on the hull. */
	double free = 1.0;
	/** How fast this place is flown through. */
	double pace = 1.0;
	/** No power: neither guns nor engine, only what way she has. */
	boolean dead;
	private int whizz;

	/** The tunnel one is in or before. */
	@Nullable Route route;
	boolean within;
	double along;
	private final Deque<Vec3[]> threads = new ArrayDeque<>();
	final List<Hulk> hulks = new ArrayList<>();

	PilotBattle(Out out, float hard, long seed) {
		super(out, hard, seed);
	}

	// --- What the sortie has to say to it ------------------------------------------------------------------

	/** She has come into the tunnel. */
	abstract void entered(Route r);

	/** She has come out of it at its far end. */
	abstract void left(Route r);

	/** She is where there is no wall, but nothing to look for either. */
	void astray() {
	}

	/** Whether that one can be laid on and shot at now. */
	boolean open(Ship ship) {
		return true;
	}

	/** One tick of whatever there is to do. */
	abstract void play();

	/** All others. */
	abstract void others();

	abstract void ending();

	// --- A tick --------------------------------------------------------------------------------------------

	void place(Vec3 at, float yaw) {
		this.me.x = this.me.x0 = at.x;
		this.me.y = this.me.y0 = at.y;
		this.me.z = this.me.z0 = at.z;
		this.me.yaw = this.me.yaw0 = yaw;
		this.me.speed = CRUISE;
		this.aimYaw = this.aimYaw0 = yaw;
		this.speed = this.me.ahead().scale(CRUISE);
	}

	/** Turned there at once, with nothing left of where she came from. */
	void head(float yaw, float pitch) {
		this.me.yaw = this.me.yaw0 = this.aimYaw = this.aimYaw0 = yaw;
		this.me.pitch = this.me.pitch0 = this.aimPitch = this.aimPitch0 = pitch;
		this.me.roll = this.me.roll0 = 0.0F;
		this.turnYaw = this.turnPitch = 0.0F;
		this.sway = this.sway0 = this.lift = this.lift0 = 0.0F;
		this.rolling = 0;
		this.speed = this.me.ahead().scale(CRUISE);
		this.threads.clear();
	}

	@Override
	void step(Input in) {
		this.inside = in.inside();
		this.brushed++;
		this.whizz--;
		this.me.keep();
		this.aimYaw0 = this.aimYaw;
		this.aimPitch0 = this.aimPitch;
		this.aimYaw = Mth.wrapDegrees(in.yaw());
		this.aimPitch = Mth.clamp(in.pitch(), -72.0F, 72.0F);
		this.rush0 = this.rush;
		this.rush *= 0.90F;

		if (this.failed > 0) {
			this.boost0 = this.boost;
			this.others();

			if (++this.failed > 56) {
				this.outcome = Outcome.LOST;
			}

			return;
		}

		this.fly(this.won > 0 ? new Input(this.me.yaw, this.me.pitch * 0.9F, 1.0F, 0.0F, this.won < 40, false, false, false, false) : in);
		this.walls();
		this.guns(in);
		this.others();

		if (this.won > 0) {
			this.ending();
			return;
		}

		this.play();
		this.mend();
	}

	/** The player's own ship. */
	private void fly(Input in) {
		Ship m = this.me;
		float dy = Mth.wrapDegrees(this.aimYaw - m.yaw);
		float dp = this.aimPitch - m.pitch;

		if (this.won > 0) {
			dy = 0.0F;
			dp = -m.pitch * 0.2F;
		}

		// Slow ships turn tighter, and one that drags something turns worse.
		float tight = (float) (Mth.clamp(1.5 - m.speed * 0.20, 0.76, 1.36) * (0.55 + 0.45 * this.free) * (this.dead ? 0.5 : 1.0));
		this.turnYaw += (Mth.clamp(dy * 0.17F, -TURN * tight, TURN * tight) - this.turnYaw) * 0.42F;
		this.turnPitch += (Mth.clamp(dp * 0.18F, -NOD * tight, NOD * tight) - this.turnPitch) * 0.45F;
		m.yaw = Mth.wrapDegrees(m.yaw + this.turnYaw);
		m.pitch = Mth.clamp(m.pitch + this.turnPitch, -76.0F, 76.0F);

		if (in.roll() && this.rolling == 0) {
			this.rolling = ROLL;
			this.rollWay = in.side() < -0.1F || in.side() < 0.1F && this.turnYaw < 0.0F ? -1 : 1;
			this.out.sound("voyage.flight_roll", null, 0.7, 1.0);
			this.rolled();
		}

		float bank = Mth.clamp(this.turnYaw * 12.5F + in.side() * 22.0F, -68.0F, 68.0F);

		if (this.rolling > 0) {
			this.rolling--;
			// (All round once, quickest in the middle.)
			float t0 = ease((ROLL - this.rolling - 1) / (float) ROLL);
			float t1 = ease((ROLL - this.rolling) / (float) ROLL);
			m.roll += this.rollWay * 360.0F * (t1 - t0);
		} else {
			float d = Mth.wrapDegrees(bank - m.roll);
			m.roll += d * 0.16F;
		}

		// Speed: thrust, and the boost while there is something left for it.
		boolean wants = in.boost() && this.energy > 0.0F && !this.tired && !this.dead;

		if (wants && !this.boosting) {
			this.out.sound("voyage.flight_boost", null, 0.8, 1.0);
			this.out.shake(0.10, 8);
		}

		this.boosting = wants;
		this.energy = Mth.clamp(this.energy + (wants ? -1.15F : 0.5F), 0.0F, 100.0F);
		this.tired = this.energy <= 0.0F || this.tired && this.energy < 22.0F;
		this.boost0 = this.boost;
		this.boost += ((wants ? 1.0F : 0.0F) - this.boost) * 0.14F;
		double want = (wants ? BOOST : in.throttle() > 0.1F ? FAST : in.throttle() < -0.1F ? SLOW : CRUISE) * this.pace * this.free;

		if (this.dead) {
			want = 0.35;
		}

		m.speed += (want - m.speed) * (wants ? 0.10 : this.dead ? 0.03 : 0.055);
		Vec3 ahead = m.ahead();
		double a = Math.toRadians(m.yaw);
		Vec3 right = new Vec3(-Math.cos(a), 0.0, -Math.sin(a));
		double slide = (in.side() * (this.rolling > 0 ? 1.3 : 0.68) + (this.rolling > 0 && Math.abs(in.side()) < 0.1F ? this.rollWay * 0.75 : 0.0)) * this.free;
		Vec3 to = ahead.scale(m.speed).add(right.scale(slide));
		// She slides a little out of her turns.
		this.speed = this.speed.lerp(to, 0.24);
		m.x += this.speed.x;
		m.y += this.speed.y;
		m.z += this.speed.z;
		this.sway0 = this.sway;
		this.lift0 = this.lift;
		this.sway += (this.turnYaw * 0.55F + in.side() * 0.6F - this.sway) * 0.13F;
		this.lift += (this.turnPitch * 0.42F - this.lift) * 0.13F;

		if (this.hull < 45.0F && this.time % 3 == 0) {
			this.sparks.trail(m.pos().subtract(ahead.scale(3.0)), this.speed.scale(0.3), 0.9);
		}

		// The threads her wing tips leave.
		Matrix4f lie = this.lie(1.0F);
		Vec3[] tips = new Vec3[3];

		for (int side = -1; side <= 1; side += 2) {
			Vector3f tip = lie.transformPosition(Stormcraft.tip(side).mul(SCALE));
			tips[side < 0 ? 0 : 1] = m.pos().add(tip.x, tip.y, tip.z);
		}

		tips[2] = new Vec3(Mth.clamp(Math.abs(this.turnYaw) / TURN * 0.55 + Math.abs(this.turnPitch) / NOD * 0.3 + this.boost * 0.45 + (this.rolling > 0 ? 0.6 : 0.0) - 0.12, 0.0, 1.0), 0.0, 0.0);
		this.threads.addFirst(tips);

		while (this.threads.size() > THREAD) {
			this.threads.removeLast();
		}
	}

	/** She has just begun to roll. */
	void rolled() {
	}

	static float ease(float t) {
		return t * t * (3.0F - 2.0F * t);
	}

	/** Something was missed by a hair: that feels good, and gives a little for the boost. */
	void brush(double loud) {
		if (this.brushed < 7 || this.won > 0) {
			return;
		}

		if (this.brushed > 300 && loud > 0.6) {
			this.out.event("near");
		}

		this.brushed = 0;
		this.rush = 1.0F;
		this.energy = Math.min(100.0F, this.energy + 11.0F);
		this.out.sound("voyage.flight_roll", null, 0.45 * loud, 1.35 + this.random.nextDouble() * 0.3);
		this.out.shake(0.09, 5);
	}

	/** Tunnels and hulls. */
	private void walls() {
		Ship m = this.me;

		if (this.spared > 0) {
			this.spared--;
		}

		if (this.scrape > 0) {
			this.scrape--;
		}

		if (this.route != null) {
			Route r = this.route;

			if (!this.within) {
				Route.Place p = r.find(m.pos());

				if (p.along() > 4.0 && p.along() < r.length() - 8.0 && p.out() < r.wide(p.along())) {
					this.within = true;
					this.along = p.along();
					this.entered(r);
				} else {
					Vec3 crust = r.crust(m.pos(), SIZE);

					if (crust != null) {
						m.x += crust.x;
						m.y += crust.y;
						m.z += crust.z;
						this.bounce(crust.normalize(), 14.0F);
						return;
					}
				}
			} else {
				Route.Place before = r.place(new Vec3(m.x0, m.y0, m.z0), this.along);
				Route.Place p = r.place(m.pos(), this.along);
				this.along = p.along();

				if (p.along() < 3.0) {
					this.within = false;
				} else if (p.along() > r.length() - 6.0) {
					this.within = false;
					this.left(r);
				} else {
					this.inTunnel(r, before, p);
				}

				return;
			}
		}

		for (Hulk hulk : this.hulks) {
			Vec3 out = hulk.touch(m.pos(), SIZE);

			if (out != null) {
				Vec3 n = out.normalize();
				m.x += out.x;
				m.y += out.y;
				m.z += out.z;
				this.bounce(n, 14.0F);
			}
		}
	}

	private void inTunnel(Route r, Route.Place before, Route.Place p) {
		Ship m = this.me;
		Route.Bar loose = r.nearing(p.along(), this.time);

		if (loose != null) {
			this.out.sound("voyage.flight_scrape", r.at(loose.along()), 1.4, 0.55);
			this.out.shake(0.16, 10);
			this.sparks.shower(r.at(loose.along(), -Math.sin(loose.angle()) * loose.off() * 2.0, Math.cos(loose.angle()) * loose.off() * 2.0), Vec3.ZERO, 14);
		}

		double[] hit = r.touch(before, p, SIZE, this.time);

		if (hit == null) {
			double air = r.passed(before, p, SIZE, this.time);

			if (air < 2.6 && m.speed > 1.2) {
				this.brush(1.0);
			}

			return;
		}

		if (hit[2] < -0.5) {
			// No wall here: only led back, and less gently the further one goes.
			double far = p.out() - r.wide(p.along()) + SIZE + 0.6;
			Vec3 home = r.at(p.along(), hit[0], hit[1]).subtract(r.at(p.along()));
			this.speed = this.speed.add(home.scale(Math.min(0.9, 0.05 + far * 0.03)));

			if (far > 7.0) {
				this.astray();
			}

			if (far > 34.0) {
				Vec3 at = r.at(p.along(), p.left() * (p.out() - far + 34.0) / p.out(), p.up() * (p.out() - far + 34.0) / p.out());
				m.x = at.x;
				m.y = at.y;
				m.z = at.z;
			}
		} else if (hit[2] < 0.5) {
			// Along the wall: back to where there is room, sparks fly.
			double room = r.wide(p.along()) - SIZE - 0.6;
			double k = room / p.out();
			Vec3 at = r.at(p.along(), p.left() * k, p.up() * k);
			Vec3 n = at.subtract(m.pos()).normalize();
			m.x = at.x;
			m.y = at.y;
			m.z = at.z;
			this.bounce(n, 4.0F);
		} else if (this.spared == 0) {
			// A beam or a door: that hurts, and throws her aside.
			this.spared = 28;
			Vec3 n = r.at(p.along(), p.left() + hit[0], p.up() + hit[1]).subtract(r.at(p.along(), p.left(), p.up())).normalize();
			this.speed = this.speed.scale(0.5).add(n.scale(0.9));
			m.speed *= 0.6;
			this.sparks.hit(m.pos().add(m.ahead().scale(3.0)), Vec3.ZERO, 0xFFC880, false);
			this.sparks.shower(m.pos().add(m.ahead().scale(2.0)), this.speed.scale(0.7), 22);
			this.out.sound("voyage.flight_crash", null, 1.0, 1.0);
			this.wound(26.0F * this.hard, null);
			this.out.shake(0.9, 16);
		}
	}

	/** She touches something large: turned away from it, a little hurt. */
	void bounce(Vec3 n, float much) {
		double into = this.speed.dot(n);

		if (into < 0.0) {
			this.speed = this.speed.subtract(n.scale(into * 1.25));
		}

		Vec3 at = this.me.pos().subtract(n.scale(SIZE));
		this.sparks.shower(at, this.speed.scale(0.75).add(n.scale(0.1)), 5);

		if (this.scrape == 0) {
			this.scrape = 9;
			this.out.sound("voyage.flight_scrape", null, 0.8, 0.9 + this.random.nextDouble() * 0.2);
			this.out.shake(0.22, 8);
			this.wound(much, null);
		}
	}

	private void guns(Input in) {
		if (this.won > 0) {
			return;
		}

		boolean can = !this.dead;
		boolean shot = can && in.fire() && !this.hot && this.time % 3 == 0;
		this.warm(shot, 4.8F, can && in.fire() && !this.hot ? 0.0F : 2.2F);
		Vec3 eye = this.eye(1.0F).at();
		Vec3 way = Vec3.directionFromRotation(this.aimPitch, this.aimYaw);
		// Not much further round than the nose points.
		Vec3 nose = this.me.ahead();
		double off = Math.toDegrees(Math.acos(Mth.clamp(way.dot(nose), -1.0, 1.0)));

		if (off > 16.0) {
			way = nose.lerp(way, 16.0 / off).normalize();
		}

		if (shot) {
			Vec3 to = this.assist(eye, way);
			Matrix4f lie = this.lie(1.0F);
			this.shots++;

			for (int side = -1; side <= 1; side += 2) {
				Vector3f muzzle = lie.transformPosition(new Vector3f(side * Stormcraft.GUN_X, Stormcraft.GUN_Y, Stormcraft.GUN_Z).mul(SCALE));
				Vec3 at = this.me.pos().add(muzzle.x, muzzle.y, muzzle.z);
				Bolt bolt = this.shoot(null, at, to.subtract(at), GUN, 8.0F, false, GOLD_BOLT);
				bolt.life = 32;
				bolt.fine = this.fine;
				bolt.longer = 5.0F;
				bolt.along = this.along;
				this.sparks.flash(at.add(this.speed), 1.1, 0xFFE0A0, 2);
			}

			this.out.sound("voyage.flight_xwing_gun", null, 0.5, 0.82 + this.random.nextDouble() * 0.1);
		}

		// Rockets: hold the eye on something until it is caught.
		Ship best = null;
		double least = 10.0;

		for (Ship ship : this.ships) {
			if (!ship.foe || ship.dead || ship.dying > 0 || ship.kind == Ship.Kind.MINE || ship.kind == Ship.Kind.CLEANER || this.dead || !this.open(ship)) {
				continue;
			}

			Vec3 d = ship.pos().subtract(eye);
			double far = d.length();
			double o = Math.toDegrees(Math.acos(Mth.clamp(d.dot(way) / Math.max(1.0E-3, far), -1.0, 1.0))) - (ship == this.lock ? 3.0 : 0.0);

			if (far < 290.0 && o < least) {
				least = o;
				best = ship;
			}
		}

		if (best != this.lock) {
			this.lock = best;
			this.locked = 0.0F;
		} else if (best != null && this.rockets > 0 && this.locked < 1.0F) {
			this.locked = Math.min(1.0F, this.locked + 1.0F / 20.0F);

			if (this.locked >= 1.0F) {
				this.out.sound("voyage.flight_lock", null, 0.6, 1.0);
			}
		}

		if (in.torpedo() && !this.held && this.rockets > 0 && this.lock != null && this.locked >= 1.0F) {
			this.rockets--;
			Bolt bolt = this.shoot(null, this.me.pos().add(nose.scale(2.0)).add(0.0, -0.6, 0.0), nose, 2.6 + this.me.speed, 90.0F, false, 0xFFC890);
			bolt.torpedo = true;
			bolt.target = this.lock;
			bolt.life = 120;
			bolt.along = this.along;
			this.locked = 0.0F;
			this.out.sound("voyage.flight_torpedo", null, 0.9, 1.0);
			this.out.shake(0.12, 6);
		}

		this.held = in.torpedo();
	}

	/** Whom the last shot was aimed at very well. */
	private @Nullable Ship fine;

	/** Where a shot goes: whoever flies very near the line of the sight is met by itself. */
	private Vec3 assist(Vec3 eye, Vec3 way) {
		Ship best = null;
		double least = 4.8 - (this.hard - 1.0) * 3.0;

		for (Ship ship : this.ships) {
			if (!ship.foe || ship.dying > 0 || !this.open(ship)) {
				continue;
			}

			Vec3 lead = meet(this.me.pos(), ship.pos(), ship.moved(), GUN);
			double off = off(eye, way, ship, lead) - near(eye, ship);

			if (off < least && lead.distanceTo(eye) < 300.0) {
				least = off;
				best = ship;
			}
		}

		this.fine = null;

		if (best == null) {
			return eye.add(way.scale(190.0));
		}

		Vec3 lead = meet(this.me.pos(), best.pos(), best.moved(), GUN);
		this.fine = fine(eye, way, best, lead) ? best : null;
		return this.fine != null ? lead : helped(eye, way, best, lead);
	}

	/** Whether nothing keeps the shield from coming back. */
	boolean mends() {
		return this.hurt > 90;
	}

	private void mend() {
		if (this.mends() && this.shield < 100.0F) {
			this.shield = Math.min(100.0F, this.shield + 0.6F / this.hard);

			if (this.shield >= 30.0F) {
				this.shieldTold = false;
			}
		}
	}

	void wound(float much, @Nullable Vec3 from) {
		if (this.failed > 0 || this.outcome != Outcome.GOING || this.won > 0) {
			return;
		}

		this.hurt = 0;
		this.hurtFrom = from;
		float through = Math.max(0.0F, much - this.shield);
		this.shield = Math.max(0.0F, this.shield - much);
		this.hull -= through;
		this.out.sound(through > 0.0F ? "voyage.flight_hull" : "voyage.flight_shield", null, Math.min(1.0, 0.5 + much * 0.03), 0.9 + this.random.nextDouble() * 0.2);
		this.out.shake(Math.min(0.5, 0.06 + much * 0.018), 7);

		if (this.shield <= 0.0F && !this.shieldTold) {
			this.shieldTold = true;
			this.out.event("shield.gone");
			this.out.sound("voyage.flight_alarm", null, 0.6, 1.1);
		}

		if (this.hull <= 0.0F) {
			this.fall();
		}
	}

	@Override
	void lose() {
		if (this.failed == 0) {
			this.fall();
		}
	}

	private void fall() {
		this.hull = 0.0F;
		this.failed = 1;
		this.out.event("lost");
		this.sparks.blast(this.me.pos(), this.speed.scale(0.4), 6.0);
		this.sparks.blast(this.me.pos().add(this.me.ahead().scale(3.0)), this.speed.scale(0.6), 3.5);
		this.out.shake(1.1, 36);
		this.out.sound("voyage.flight_blast", null, 1.0, 0.7);
	}

	@Override
	boolean hitsPlayer(Bolt bolt, Vec3 a, Vec3 b) {
		double far = this.failed > 0 ? 99.0 : near(a, b, this.me.pos());

		if (far > 3.0) {
			if (far < 7.0 && this.whizz <= 0) {
				// It hisses past.
				this.whizz = 9;
				this.out.sound("voyage.flight_scrape", bolt.pos(), 0.5, 1.8);
			}

			return false;
		}

		if (this.rolling > 2 && this.random.nextInt(5) < 4) {
			// Turned aside: it flies on somewhere else.
			bolt.move = bolt.move.scale(-0.4).add(new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian()).scale(2.5));
			bolt.foe = false;
			bolt.damage = 4.0F;
			this.sparks.hit(this.me.pos(), this.speed, bolt.colour, true);
			return false;
		}

		Vec3 at = this.me.pos().subtract(bolt.move.normalize().scale(1.6));
		this.sparks.hit(at, this.speed, this.shield > 0.0F ? 0x9CE8FF : bolt.colour, this.shield > 0.0F);
		this.wound(bolt.damage, bolt.from == null ? at : bolt.from.pos());
		return true;
	}

	@Override
	boolean blocked(Bolt bolt, Vec3 a, Vec3 b) {
		if (bolt.torpedo && bolt.age < 4) {
			return false;
		}

		if (this.within && this.route != null) {
			Route.Place from = this.route.place(a, bolt.along);
			Route.Place p = this.route.place(b, from.along());
			bolt.along = p.along();

			if (p.along() > 1.0 && p.along() < this.route.length() - 1.0) {
				double[] hit = this.route.touch(from, p, 0.2, this.time);

				if (hit != null && hit[2] > -0.5) {
					Vec3 at = hit[2] > 0.5 ? a : this.route.at(p.along(), p.left() / p.out() * (this.route.wide(p.along()) - 0.8), p.up() / p.out() * (this.route.wide(p.along()) - 0.8));
					this.sparks.hit(at, Vec3.ZERO, bolt.colour, false);
					return true;
				}
			}

			return false;
		}

		for (Hulk hulk : this.hulks) {
			if (hulk.touch(b, 0.0) != null) {
				this.sparks.hit(b, Vec3.ZERO, bolt.colour, false);
				return true;
			}
		}

		return false;
	}

	// --- The picture ---------------------------------------------------------------------------------------

	/** The camera of the ending; t: ticks since it began. */
	abstract Eye last(Vec3 at, float t);

	@Override
	Eye eye(float partial) {
		Vec3 at = this.me.pos(partial);
		float yaw = this.liveYaw(Mth.rotLerp(partial, this.aimYaw0, this.aimYaw));
		float pitch = Mth.clamp(this.livePitch(Mth.lerp(partial, this.aimPitch0, this.aimPitch)), -72.0F, 72.0F);
		float bank = Mth.wrapDegrees(this.me.roll0 + (this.me.roll - this.me.roll0) * partial);

		if (this.won > 0) {
			return this.last(at, this.won - 1 + partial);
		}

		if (this.inside && this.failed == 0) {
			Vector3f head = this.lie(partial).transformPosition(new Vector3f(0.0F, 1.22F, 0.25F).mul(SCALE));
			return new Eye(at.add(new Vec3(head)), yaw, pitch, Math.abs(this.rolling) > 0 ? bank : bank * 0.55F);
		}

		Eye flat = new Eye(at, yaw, pitch, Mth.clamp(bank, -80.0F, 80.0F) * 0.24F);
		Vec3 ahead = new Vec3(flat.ahead());
		Vector3f[] s = flat.sides();
		float fast = Mth.lerp(partial, this.boost0, this.boost);
		double back = 12.6 + fast * 2.9 + Mth.clamp((this.me.speed - CRUISE) * 0.6, -0.8, 1.2);
		double side = Mth.lerp(partial, this.sway0, this.sway);
		double up = 4.1 - Mth.lerp(partial, this.lift0, this.lift);
		Vec3 off = ahead.scale(-back).add(new Vec3(s[0]).scale(-side)).add(new Vec3(s[1]).scale(up));
		Vec3 eye = at.add(off);

		if (this.within && this.route != null) {
			// Never behind the wall.
			Route.Place p = this.route.place(eye, this.along);
			double room = this.route.wide(p.along()) - 1.6;

			if (p.out() > room && !this.route.sky(p.along())) {
				eye = this.route.at(p.along(), p.left() * room / p.out(), p.up() * room / p.out());
			}
		}

		return new Eye(eye, yaw, pitch, flat.roll());
	}

	@Override
	float fov(float partial) {
		return 1.0F + 0.19F * Mth.lerp(partial, this.boost0, this.boost) + 0.035F * Mth.lerp(partial, this.rush0, this.rush) + (float) Mth.clamp((this.me.speed - CRUISE) * 0.03, -0.03, 0.03);
	}

	/** How the own ship lies (without her place). */
	Matrix4f lie(float partial) {
		return new Matrix4f().rotateY((float) Math.toRadians(-Mth.rotLerp(partial, this.me.yaw0, this.me.yaw))).rotateX((float) Math.toRadians(Mth.lerp(partial, this.me.pitch0, this.me.pitch)))
				.rotateZ((float) Math.toRadians(this.me.roll0 + (this.me.roll - this.me.roll0) * partial));
	}

	/** The way the ship herself points, for the HUD. */
	Vec3 nose(float partial) {
		return Vec3.directionFromRotation(Mth.lerp(partial, this.me.pitch0, this.me.pitch), Mth.rotLerp(partial, this.me.yaw0, this.me.yaw));
	}

	double pace() {
		return this.speed.length();
	}

	boolean gone() {
		return this.failed > 0;
	}

	/** In a tunnel the light is another: from its lamps, or none. (Ends with {@link #sun}.) */
	void shade(MeshBuilder b, float more) {
		if (this.within && this.route != null && !this.route.sky(this.along)) {
			if (this.route.dark) {
				b.space(new Vector3f(0.3F, 1.0F, 0.2F), 0.07F * more, 0.20F);
			} else {
				b.space(new Vector3f(0.3F, 1.0F, 0.2F), Math.min(0.62F, 0.34F * more), 0.86F);
			}
		} else {
			b.space(SpaceSky.SUN, Math.min(0.6F, FlightScene.AMBIENT * more));
		}
	}

	static void sun(MeshBuilder b) {
		b.space(SpaceSky.SUN, FlightScene.AMBIENT).layer(Layer.SOLID).worldLight().white();
	}

	/** The own ship and what belongs to her: her wake, the wheelhouse round one, the threads, the lines of speed. */
	void drawMe(MeshBuilder b, Eye eye, float partial) {
		if (this.failed > 0) {
			return;
		}

		float seconds = (this.time + partial) / 20.0F;
		Vec3 at = this.me.pos(partial);
		// (A little lighter than all else: one looks at her the whole time.)
		this.shade(b, 1.3F);
		b.push().translate(at.x, at.y, at.z).multiply(this.lie(partial)).scale(SCALE, SCALE, SCALE);
		float power = this.dead ? 0.0F : 0.55F + (float) Mth.clamp(this.me.speed * 0.12, 0.0, 0.3) + 0.5F * this.boost;
		boolean in = this.inside && this.won == 0;
		Stormcraft.petrel(b, 0, 0.0F, power, in ? 3 : 2, seconds, Mth.clamp(this.turnYaw / TURN, -1.0F, 1.0F), !this.dead);

		if (in) {
			this.wheelhouse(b, seconds, partial);
		} else {
			this.wake(b, partial);
		}

		b.pop();
		sun(b);
		this.thread(b, eye, partial);
		this.lines(b, eye, partial);
	}

	/** Light behind the engines at speed. (In the ship's own measure.) */
	private void wake(MeshBuilder b, float partial) {
		float k = Mth.lerp(partial, this.boost0, this.boost);

		if (k < 0.03F) {
			return;
		}

		b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(EffectsTiles.STREAK).colour(Sparks.shade(0x7CFFE0, 0.85F * k));
		float l = 5.0F + 12.0F * k;

		for (int side = -1; side <= 1; side += 2) {
			float x = side * 3.35F;
			float y = 1.12F;
			float w = 0.5F;
			b.quad(new Vector3f(x - w, y, -2.9F), new Vector3f(x + w, y, -2.9F), new Vector3f(x + w * 0.4F, y, -2.9F - l), new Vector3f(x - w * 0.4F, y, -2.9F - l), 0, 0, 1, 1, new Vector3f(0.0F, 1.0F, 0.0F));
			b.quad(new Vector3f(x, y - w, -2.9F), new Vector3f(x, y + w, -2.9F), new Vector3f(x, y + w * 0.4F, -2.9F - l), new Vector3f(x, y - w * 0.4F, -2.9F - l), 0, 0, 1, 1, new Vector3f(1.0F, 0.0F, 0.0F));
		}

		b.twoSided(false).layer(Layer.SOLID).worldLight().white();
	}

	private void thread(MeshBuilder b, Eye eye, float partial) {
		if (this.threads.size() < 3 || this.inside && this.won == 0) {
			return;
		}

		b.layer(Layer.LIGHT).fullBright();
		Vec3[][] all = this.threads.toArray(new Vec3[0][]);

		for (int i = 0; i + 1 < all.length; i++) {
			float k = (float) (all[i][2].x + all[i + 1][2].x) * 0.5F * (1.0F - (i + partial) / THREAD);

			if (k < 0.03F) {
				continue;
			}

			for (int side = 0; side < 2; side++) {
				// (The newest piece only grows in the course of the tick.)
				Vec3 head = i == 0 ? all[1][side].lerp(all[0][side], partial) : all[i][side];
				Vec3 way = head.subtract(all[i + 1][side]);

				if (way.lengthSqr() > 1.0E-4) {
					streak(b, head, way, (float) way.length() * 1.12F, 0.05F + 0.05F * k, Sparks.shade(0xD8ECF4, 0.6F * k), eye);
				}
			}
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** Lines of light that rush past at the edge of the picture when she goes as fast as she can. */
	private void lines(MeshBuilder b, Eye eye, float partial) {
		float k = Mth.lerp(partial, this.boost0, this.boost) * 0.8F + 0.5F * Mth.lerp(partial, this.rush0, this.rush);

		if (k < 0.08F || this.won > 0) {
			return;
		}

		Random fixed = new Random(12L);
		Vector3f[] s = eye.sides();
		Vec3 ahead = new Vec3(eye.ahead());
		b.layer(Layer.LIGHT).fullBright();

		for (int i = 0; i < 26; i++) {
			double turn = fixed.nextDouble() * Math.PI * 2.0;
			double r = 7.0 + fixed.nextDouble() * 12.0;
			double z = 62.0 - (fixed.nextDouble() * 74.0 + (this.time + partial) * (5.0 + fixed.nextDouble() * 3.0)) % 74.0;
			Vec3 at = eye.at().add(ahead.scale(z)).add(new Vec3(s[0]).scale(Math.cos(turn) * r)).add(new Vec3(s[1]).scale(Math.sin(turn) * r));
			float in = (float) Math.min(1.0, (62.0 - z) / 20.0);
			streak(b, at, ahead.scale(-1.0), 7.0F + 6.0F * k, 0.028F, Sparks.shade(0xC0DCEC, Math.min(0.5F, 0.42F * k) * in), eye);
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** What the one at the wheel has round them: the frame of the windows, the dials, the wheel, something on a string. (In the ship's own measure.) */
	private void wheelhouse(MeshBuilder b, float seconds, float partial) {
		this.shade(b, 1.4F);
		float hang = Mth.clamp(-Mth.lerp(partial, this.sway0, this.sway) * 15.0F, -60.0F, 60.0F);
		com.phiro.sabercraft.client.voyage.craft.Stormcraft.wheelhouse(b, this.dead ? null : new float[] {this.shield / 100.0F, this.hull / 100.0F, this.heat / 100.0F}, this.hull < 35.0F, this.hot, this.turnYaw * 17.0F, hang, seconds);
		sun(b);
	}

}
