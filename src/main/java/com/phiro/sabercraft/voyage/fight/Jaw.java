package com.phiro.sabercraft.voyage.fight;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Lamps;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: a fogjaw. The pack circles in the fog, comes nearer, one of them (never all) ducks and
 * leaps; the others go on circling. Light keeps them off: they do not enter the shine of a lamp,
 * and a blade just lit makes them start back for a moment. Alone at last, they run.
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

		int most = Math.max(1, s.difficulty().ordinal() + 1);
		boolean turn = this.pressing || !lit && this.now >= this.next && this.squad.pressing(a) < most && this.ring < 6.5;

		if (!turn) {
			this.ring = Math.max(5.0, this.ring - 0.025);
			this.round(s, at, distance, lit ? Math.max(10.0, this.ring) : this.ring + a.id % 3 * 0.8);
			return;
		}

		this.pressing = true;

		if (distance > 5.2 || target.player() && !Senses.sees(s, a.eye())) {
			this.go(s, at, this.kind.run() * 0.9, 1.0);
			return;
		}

		this.face(target.eye(s), 16.0F);
		FightData d = FightData.of(s);

		if (this.now >= this.next && (!target.player() || this.now - d.blowAt >= 9)) {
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
		double dx = (a.x - at.x) / distance;
		double dz = (a.z - at.z) / distance;

		if (this.body.blocked || (this.now + a.id * 31) % 140 == 0) {
			this.left = !this.left;
		}

		double side = this.left ? 1.0 : -1.0;
		double out = Mth.clamp((wanted - distance) * 0.5, -1.2, 1.2);
		Vec3 to = new Vec3(a.x + dx * out * 3.0 - dz * side * 2.5, a.y, a.z + dz * out * 3.0 + dx * side * 2.5);

		if (distance > wanted + 6.0) {
			this.go(s, at, this.kind.run(), wanted);
		} else {
			this.step(s, to, this.kind.run() * 0.62);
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
