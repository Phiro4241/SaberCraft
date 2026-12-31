package com.phiro.sabercraft.voyage.fight;

import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Lamps;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;

/**
 * Phase 34: a fogjaw. The pack circles in the fog, comes nearer, one of them (never all) ducks and
 * leaps; the others go on circling. Light keeps them off: they do not enter the shine of a lamp,
 * and a blade just lit makes them start back for a moment. Alone at last, they run.
 *
 * <p>They stay out in the open: not through a door, not into people's rooms. Whoever stands behind a wall or in a house is waited for round about, and after
 * a while (if nothing else drives them) they lose interest.
 */
public final class Jaw extends Foe {
	/** Bit of {@link Actor#state}: the fog stands over it, it swims. */
	public static final int SWIMS = 1;

	private double ring = 9.0;
	private boolean left;
	private int scared;
	/** Where it runs from the light just now, and until when it does not look for another place. */
	private @Nullable Vec3 refuge;
	private int refugeAt;
	private int leapt;
	private boolean flees;
	/** Somebody else it is after (null: the player). */
	private @Nullable Actor prey;
	private static final int BITE = 34;
	/** Which way it goes round just now (null: neither way is free), and when it looks again. */
	private double drift = Double.NaN;
	private int looksAt;
	/** It cannot get at them: where it waits, until when, and until when it does not try again. */
	private @Nullable Vec3 lair;
	private int lairUntil;
	private int shutOut;
	private Vec3 shutAt = Vec3.ZERO;
	private int pressedAt;

	public Jaw(Actor actor, FoeKind kind) {
		super(actor, kind);
		this.left = actor.id % 2 == 0;
	}

	/** It goes for that one instead of the player, until it is struck or they are down or gone (null: the player again). */
	public void prey(@Nullable Actor prey) {
		this.prey = prey;

		if (prey != null) {
			this.suspicion = 1.0F;
		}
	}

	public @Nullable Actor prey() {
		return this.prey;
	}

	@Override
	protected Target target(VoyageSession s) {
		if (this.prey != null) {
			Target target = new Target(this.prey);

			if (target.stands(s)) {
				return target;
			}

			this.prey = null;
		}

		return super.target(s);
	}

	@Override
	public float struck(VoyageSession s, Actor a, Hit hit) {
		if (a.distance(s.pos()) < 7.0) {
			this.prey = null;
		}

		return super.struck(s, a, hit);
	}

	@Override
	protected double weight() {
		return 0.8;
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
	protected void cries(VoyageSession s, boolean loud) {
		s.sound("voyage.jaw_yelp", this.actor.eye(), loud ? 0.8F : 0.5F, 1.12F + random(s).nextFloat() * 0.25F);
	}

	/** Struck twice it springs back out of reach, and comes again. */
	@Override
	protected void answers(VoyageSession s) {
		this.pressing = false;
		this.ring = 6.5;
		this.next = s.time() + 30 + random(s).nextInt(16);
		this.body.push(this.actor, s.pos(), 0.22, this.body.ground ? 0.26 : 0.0);
	}

	@Override
	protected void think(VoyageSession s) {
		Actor a = this.actor;

		if ((this.now + a.id) % 10 == 0) {
			double deep = VoyageSession.tideHeight(s.tide()) - a.y;
			a.state = deep > ((a.state & SWIMS) != 0 ? 1.4 : 2.0) ? a.state | SWIMS : a.state & ~SWIMS;
		}

		if (this.flees) {
			double dx = a.x - s.pos().x;
			double dz = a.z - s.pos().z;
			double distance = Math.max(0.2, Math.hypot(dx, dz));
			this.go(s, this.ground(s, new Vec3(a.x + dx / distance * 9.0, a.y, a.z + dz / distance * 9.0), this.home), this.kind.run(), 1.0);

			if (distance > 26.0 && !Senses.sees(s, a.eye()) || distance > 50.0) {
				s.remove(a);
				this.squad.men.remove(this);
			}

			return;
		}

		Target target = this.target(s);

		if (target.player() && !this.awake()) {
			this.pressing = false;
			this.routine(s);

			if (this.suspicion > 0.5F && this.now % 60 == 0) {
				s.sound("voyage.jaw_growl", a.eye(), 0.9F, 0.9F + random(s).nextFloat() * 0.2F);
			}

			return;
		}

		a.mark = 0;
		Vec3 at = target.pos(s);
		double dx = a.x - at.x;
		double dz = a.z - at.z;
		double distance = Math.max(0.2, Math.hypot(dx, dz));

		boolean lit = Lamps.safe(s, at) || Force.shines(s, at);

		if (lit && this.scared < this.now) {
			// Not into the light: round it, further out.
			this.pressing = false;
			this.ring = Math.max(this.ring, 11.0);
		} else if (Lamps.safe(s, a.pos()) || Force.shines(s, a.pos())) {
			this.scare(s, 30);
		}

		if (this.scared > this.now) {
			this.pressing = false;
			this.go(s, this.dark(s, at), this.kind.run(), 0.5);
			return;
		}

		if (this.now % 70 == a.id % 70) {
			s.sound(random(s).nextInt(3) == 0 ? "voyage.jaw_bark" : "voyage.jaw_growl", a.eye(), 0.8F, 0.85F + random(s).nextFloat() * 0.3F);
		}

		// (Whoever comes out again, or down from there, is seen at once.)
		if (this.shutOut > this.now && this.shutAt.distanceToSqr(at) > 6.0 && Math.floorMod(this.now + a.id, 8) == 0 && !this.shut(s).at(at.x, at.y, at.z) && Senses.clear(s, a.eye(), target.eye(s))) {
			this.shutOut = this.now;
			this.next = Math.min(this.next, this.now + 10);
		}

		if (this.shutOut > this.now) {
			this.pressing = false;
			this.lurk(s, at, target);
			return;
		}

		int most = Math.max(1, s.difficulty().ordinal() + 1);
		boolean turn = this.pressing || !lit && this.now >= this.next && this.squad.pressing(a) < most && this.ring < 6.5;

		if (!turn) {
			this.ring = Math.max(5.0, this.ring - 0.025);
			this.round(s, at, distance, lit ? Math.max(10.0, this.ring) : this.ring + a.id % 3 * 0.8);
			return;
		}

		if (!this.pressing) {
			this.pressedAt = this.now;
		}

		this.pressing = true;

		if (distance > 5.2 || target.player() && !Senses.sees(s, a.eye())) {
			this.go(s, at, this.kind.run() * 0.9, 1.0);

			if (this.noWay() && this.now - this.pressedAt > 30 || this.now - this.pressedAt > 200) {
				// (A wall, a house, a roof: no way in. It does not run against that for ever.)
				this.shutOut = this.now + 90 + random(s).nextInt(80);
				this.shutAt = at;
				this.lair = null;
			}

			return;
		}

		this.face(target.eye(s), 16.0F);
		FightData d = FightData.of(s);

		if (this.now >= this.next && (!target.player() || this.now - d.blowAt >= 9 && !Blow.mercy(s))) {
			this.begin(s, this.kind.blows().get(distance > 2.2 ? 0 : 1));
			s.sound("voyage.jaw_growl", a.eye(), 1.0F, 1.25F);
		}
	}

	/** Where it runs from the light: away from whoever it hunts, but above all to where it is dark and there is ground (not into the next corner, still in the light). */
	private Vec3 dark(VoyageSession s, Vec3 from) {
		Actor a = this.actor;

		if (this.refuge != null && this.now < this.refugeAt) {
			return this.refuge;
		}

		Vec3 here = a.pos();
		Vec3 best = here;
		double most = Double.NEGATIVE_INFINITY;

		for (int i = 0; i < 12; i++) {
			double turn = Math.PI / 6.0 * i;
			Vec3 at = this.ground(s, new Vec3(a.x + Math.cos(turn) * 5.0, a.y, a.z + Math.sin(turn) * 5.0), here);

			if (at == here) {
				continue;
			}

			double worth = Math.hypot(at.x - from.x, at.z - from.z) + random(s).nextDouble() * 2.0 - (Lamps.safe(s, at) || Force.shines(s, at) ? 8.0 : 0.0);

			if (worth > most) {
				most = worth;
				best = at;
			}
		}

		this.refuge = best;
		this.refugeAt = this.now + 24;
		return best;
	}

	private void round(VoyageSession s, Vec3 at, double distance, double wanted) {
		Actor a = this.actor;

		if (distance > wanted + 6.0) {
			if (this.go(s, at, this.kind.run(), wanted) || !this.noWay()) {
				return;
			}

			this.shutOut = this.now + 90 + random(s).nextInt(80);
			this.shutAt = at;
			return;
		}

		if ((this.now + a.id * 31) % 140 == 0) {
			this.left = !this.left;
		}

		double out = Mth.clamp((wanted - distance) * 0.5, -1.2, 1.2);

		if (this.now >= this.looksAt || this.body.blocked) {
			// Which way is free: first the one it is going, outwards or inwards as it likes, then just round, then the other way about.
			this.looksAt = this.now + 5;
			this.drift = Double.NaN;
			Ways ways = s.ways(a.place);
			Ways.Shut shut = this.shut(s);

			for (int i = 0; i < 6 && Double.isNaN(this.drift); i++) {
				double way = i % 3 == 0 ? out : i % 3 == 1 ? 0.0 : -out;
				Vec3 to = this.beside(at, distance, way);

				if (ways.straight(a.pos(), this.ground(s, to, to), shut)) {
					this.drift = way;
				} else if (i == 2) {
					this.left = !this.left;
				}
			}
		}

		if (Double.isNaN(this.drift)) {
			// A corner: out of it, to some other place round about.
			this.lurk(s, at, this.target(s));
			return;
		}

		this.step(s, this.beside(at, distance, this.drift), this.kind.run() * 0.62);
	}

	/** A few steps on round whoever it hunts, and so much further out. */
	private Vec3 beside(Vec3 at, double distance, double out) {
		Actor a = this.actor;
		double dx = (a.x - at.x) / distance;
		double dz = (a.z - at.z) / distance;
		double side = this.left ? 1.0 : -1.0;
		return new Vec3(a.x + dx * out * 2.0 - dz * side * 2.2, a.y, a.z + dz * out * 2.0 + dx * side * 2.2);
	}

	/** Waits for them where it can stand: goes to one place round about and to another, and looks at where they are. */
	private void lurk(VoyageSession s, Vec3 at, Target target) {
		Actor a = this.actor;

		if ((this.lair == null || this.now > this.lairUntil) && FightData.of(s).mayPath(s)) {
			Ways ways = s.ways(a.place);
			Ways.Shut shut = this.shut(s);
			this.lair = a.pos();
			this.lairUntil = this.now + 60 + random(s).nextInt(80);

			for (int i = 0; i < 5; i++) {
				double turn = Math.atan2(a.z - at.z, a.x - at.x) + (random(s).nextDouble() - 0.5) * 2.6;
				double off = 6.0 + random(s).nextDouble() * 5.0;
				Vec3 to = this.ground(s, new Vec3(at.x + Math.cos(turn) * off, a.y, at.z + Math.sin(turn) * off), at);

				if (to == at || shut.at(to.x, to.y, to.z)) {
					continue;
				}

				List<Vec3> way = ways.approach(a.pos(), to, 500, false, shut);

				if (way != null && !way.isEmpty() && way.getLast().distanceTo(to) < 1.5) {
					this.lair = to;
					break;
				}
			}
		}

		if (this.lair == null || this.go(s, this.lair, this.kind.run() * 0.5, 0.8)) {
			this.face(target.eye(s), 8.0F);
			this.faced = false;
		}
	}

	@Override
	protected void blowBegins(VoyageSession s, Blow blow) {
		this.leapt = 0;
	}

	@Override
	protected void strike(VoyageSession s) {
		Blow blow = this.blow();

		// The leap itself: the last ticks of the wind-up it is in the air, straight at where the player was.
		if (blow != null && blow.name().equals("lunge") && this.falling(5) && this.leapt == 0) {
			this.leapt = 1;
			Actor a = this.actor;
			Vec3 to = this.target(s).pos(s).subtract(a.pos());
			double flat = Math.max(0.1, Math.hypot(to.x, to.z));
			double speed = Math.min(0.8, Math.max(0.0, flat - 0.9) / 5.0);
			this.body.vx = to.x / flat * speed;
			this.body.vz = to.z / flat * speed;
			this.body.vy = 0.26;
			this.body.ground = false;
			s.sound("voyage.jaw_bark", a.eye(), 1.0F, 1.0F);
		}

		super.strike(s);
	}

	@Override
	protected void lands(VoyageSession s, Blow blow, Target target) {
		super.lands(s, blow, target);
		s.sound("voyage.jaw_bite", this.actor.eye(), 1.0F, 1.0F);
		this.pressing = false;
		this.ring = 5.5 + random(s).nextDouble() * 2.5;
		this.next = this.now + BITE + random(s).nextInt(30);
	}

	/** Back from the light. */
	public void scare(VoyageSession s, int ticks) {
		if (this.scared < this.now) {
			s.sound("voyage.jaw_yelp", this.actor.eye(), 0.9F, 1.0F);
		}

		this.cancel();
		this.pressing = false;
		this.scared = this.now + ticks;
		this.ring = 9.0;
		this.actor.react(8, this.actor.yaw, this.now);
	}

	@Override
	public void dazzle(VoyageSession s, int ticks) {
		super.dazzle(s, ticks / 2);
		this.scared = s.time() + ticks * 2;
		this.ring = 11.0;
	}

	@Override
	public void fell(VoyageSession s, Actor a, Hit hit) {
		s.sound("voyage.jaw_yelp", a.eye(), 1.0F, 0.8F);
		super.fell(s, a, hit);

		// The last of a pack does not stay.
		if (this.squad.size >= 3 && this.squad.alive() == 1 && !this.relentless) {
			for (Foe foe : this.squad.men) {
				if (!foe.actor.down() && foe instanceof Jaw jaw) {
					jaw.flees = true;
					jaw.pressing = false;
					jaw.actor.side = Actor.Side.NEUTRAL;
					jaw.actor.safe = true;
				}
			}

			Fights.gone(s, this.squad);
		}
	}

	/** The blade was lit just now near them. */
	static void blade(VoyageSession s) {
		for (Actor actor : s.around(s.pos(), 9.0)) {
			if (actor.brain instanceof Jaw jaw && !actor.down()) {
				jaw.scare(s, 24 + s.random.nextInt(12));
			}
		}
	}
}
