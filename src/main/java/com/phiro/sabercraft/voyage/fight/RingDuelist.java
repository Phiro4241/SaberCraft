package com.phiro.sabercraft.voyage.fight;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: a duel with someone who fights with a ring of light and knows everything the player
 * knows. Three ways to fight, one for each phase (or any order, {@link #styles}):
 *
 * <ul>
 * <li>{@link Style#HUNTER}: combinations of sweeps, blows and thrusts, the ring whirling round him,
 * thrown and coming back, a rush, a push against whoever hides behind the guard, a leap, and steps
 * through the fog from which he comes out beside one;</li>
 * <li>{@link Style#SILENCE}: no blades, no Force: nothing but fists, feet and a shoulder. Slow, heavy, with
 * breath to be drawn between; one braces, slips aside, steps over the low sweep;</li>
 * <li>{@link Style#TIDE}: everything once more, faster and in longer combinations, and blows on the
 * ground that send waves out.</li>
 * </ul>
 *
 * All its numbers are in the {@link Move}s below.
 *
 * <pre>
 * RingDuelist him = new RingDuelist(s, s.actor("jorin"));
 * him.arena(middle, 15).film(2, "m10.silence").turn(2, x -> x.set("tmp.fists")).beaten(x -> x.next());
 * him.begin(s, "who.jorin");
 * </pre>
 */
public class RingDuelist extends Boss {
	/** A way to fight. */
	public enum Style {
		HUNTER, SILENCE, TIDE
	}

	public static final FoeKind KIND = new FoeKind("duelist", "jorin", "ringsaber", 370.0F, 0.36F, 1.92F, 1.9, 5.4, 40.0, null, 0.0, 4.0, List.of(), 20, 20.0F);

	// name, wind-up, reach, arc, damage, strain, push, rest, flags | weight, from, to, pause, opening, lock
	private static final Move SWEEP = new Move(new Blow("sweep", 16, 3.3, 80.0, 3.5F, 0.17F, 0.45, 0, Blow.CLASH), 1.0, 0.0, 4.4, 20, 26);
	private static final Move THRUST = new Move(new Blow("thrust", 14, 3.9, 30.0, 3.5F, 0.16F, 0.4, 0, Blow.CLASH), 1.0, 1.6, 5.2, 24, 26);
	private static final Move OVERHEAD = new Move(new Blow("overhead", 18, 3.3, 42.0, 4.5F, 0.24F, 0.5, 0, Blow.CLASH), 0.8, 0.0, 4.2, 40, 30);
	private static final Move QUICK = new Move(new Blow("sweep", 11, 3.3, 80.0, 3.0F, 0.15F, 0.4, 0, Blow.CLASH), 0.0, 0.0, 4.0, 0, 24);
	private static final Move STAB = new Move(new Blow("thrust", 10, 3.8, 30.0, 3.0F, 0.14F, 0.4, 0), 0.0, 0.0, 4.6, 0, 26);
	private static final Move FELL = new Move(new Blow("overhead", 13, 3.3, 42.0, 4.0F, 0.23F, 0.5, 0, Blow.CLASH), 0.0, 0.0, 4.0, 0, 30);
	private static final Move SPIN = new Move(new Blow("spin", 13, 3.0, 180.0, 2.4F, 0.13F, 0.5, 0), 0.7, 0.0, 4.5, 210, 30, 0);
	private static final Move THROW = new Move(new Blow("throw", 21, 1.2, 180.0, 3.5F, 0.19F, 0.5, 0), 1.4, 5.0, 16.0, 150, 14, 6);
	private static final Move RUSH = new Move(new Blow("rush", 17, 1.5, 180.0, 4.0F, 0.21F, 0.8, 0), 1.3, 5.0, 12.0, 130, 26, 5);
	private static final Move PALM = new Move(new Blow("palm", 17, 6.0, 32.0, 2.0F, 0.0F, 1.25, 0, Blow.BREAKS), 0.6, 0.0, 6.0, 190, 14, 8);
	private static final Move SLAM = new Move(new Blow("slam", 18, 3.4, 180.0, 4.5F, 0.0F, 0.7, 0, Blow.BREAKS | Blow.LOW), 0.8, 3.0, 11.0, 220, 36, 0);
	/** Out of the fog: not a blow of its own, one follows. */
	private static final Move STEP = new Move(new Blow("mist", 9, 0.0, 0.0, 0.0F, 0.0F, 0.0, 0), 0.8, 3.0, 14.0, 230, 0, 0);

	private static final Move PUNCH = new Move(new Blow("punch", 15, 2.3, 45.0, 2.5F, 0.09F, 0.35, 0), 1.2, 0.0, 3.2, 20, 26);
	private static final Move JAB = new Move(new Blow("jab", 11, 2.3, 45.0, 2.0F, 0.08F, 0.3, 0), 0.0, 0.0, 3.2, 0, 26);
	private static final Move KICK = new Move(new Blow("kick", 17, 2.6, 40.0, 3.0F, 0.14F, 0.9, 0), 0.9, 0.0, 3.6, 40, 30);
	private static final Move FOOT = new Move(new Blow("lowsweep", 19, 2.8, 100.0, 2.5F, 0.0F, 0.3, 0, Blow.LOW | Blow.BREAKS), 0.8, 0.0, 3.4, 90, 32);
	private static final Move GRAB = new Move(new Blow("grab", 21, 2.1, 50.0, 4.0F, 0.0F, 1.0, 0, Blow.BREAKS), 0.5, 0.0, 3.2, 150, 36, 6);
	private static final Move HOOK = new Move(new Blow("hook", 18, 2.5, 70.0, 3.5F, 0.17F, 0.5, 0), 0.9, 0.0, 3.4, 50, 32);
	private static final Move DIVE = new Move(new Blow("tackle", 19, 1.4, 180.0, 3.0F, 0.15F, 0.8, 0), 1.0, 4.5, 11.0, 90, 34, 6);

	private static final Move TIDAL = new Move(new Blow("slam", 24, 3.2, 180.0, 5.0F, 0.0F, 0.8, 0, Blow.BREAKS | Blow.LOW), 1.0, 0.0, 12.0, 170, 40, 0);

	private static final List<Move> HUNTS = List.of(SWEEP, THRUST, OVERHEAD, SPIN, THROW, RUSH, PALM, SLAM, STEP);
	private static final List<Move> SILENT = List.of(PUNCH, KICK, FOOT, GRAB, HOOK, DIVE);
	private static final List<Move> TIDES = List.of(SWEEP, THRUST, OVERHEAD, SPIN, THROW, RUSH, PALM, TIDAL, STEP);

	// The ring on its way.
	static final int OUT = 13;
	static final int BACK = 15;
	private static final double RING = 1.05;
	/** The whirl: how long, how fast he comes along, how often it hits. */
	private static final int WHIRL = 24;
	private static final int REHIT = 12;

	private Style[] styles = {Style.HUNTER, Style.SILENCE, Style.TIDE};
	private Style style = Style.HUNTER;
	private Vec3 aim = Vec3.ZERO;
	private Vec3 from = Vec3.ZERO;
	private boolean met;
	private int hitAt;
	private boolean leapt;
	private int throwsLeft;

	public RingDuelist(VoyageSession s, Actor actor) {
		super(s, actor, KIND);
		this.ends = new float[] {0.68F, 0.36F};
		this.rest = 20;
		this.stands = 3.6;
	}

	/** Which way he fights in each phase, and where the phases end (shares of his strength). */
	public RingDuelist styles(float[] ends, Style... styles) {
		this.ends = ends;
		this.styles = styles;
		return this;
	}

	public Style style() {
		return this.style;
	}

	@Override
	protected List<Move> moves(int phase) {
		return switch (this.style) {
			case HUNTER -> HUNTS;
			case SILENCE -> SILENT;
			case TIDE -> TIDES;
		};
	}

	@Override
	protected void enters(VoyageSession s, int phase) {
		this.style = this.styles[Math.min(this.styles.length, phase) - 1];
		this.piece = switch (this.style) {
			case HUNTER -> "music.voyage_jorin_1";
			case SILENCE -> "music.voyage_jorin_2";
			case TIDE -> "music.voyage_jorin_3";
		};
		this.tempo = switch (this.style) {
			case HUNTER -> 1.0F;
			case SILENCE -> 0.95F;
			case TIDE -> 1.12F;
		};
		this.soft = this.style == Style.SILENCE ? 2.6F : 1.0F;
		this.rest = this.style == Style.SILENCE ? 34 : this.style == Style.TIDE ? 15 : 20;
		this.stands = this.style == Style.SILENCE ? 2.9 : 3.6;
		this.actor.hold(this.style == Style.SILENCE ? "" : "ringsaber");
	}

	@Override
	protected String swish() {
		return this.style == Style.SILENCE ? "voyage.fist_swing" : super.swish();
	}

	@Override
	protected List<Move> follows(VoyageSession s, Move move) {
		int roll = s.random.nextInt(10);
		boolean late = this.actor.health < this.actor.maxHealth * 0.84F;

		if (this.style == Style.SILENCE) {
			return move == PUNCH ? roll < 4 ? List.of(JAB, KICK) : roll < 8 ? List.of(JAB) : List.of(HOOK) : List.of();
		}

		if (this.style == Style.TIDE) {
			if (move == SWEEP) {
				return roll < 4 ? List.of(QUICK, STAB, FELL) : roll < 7 ? List.of(FELL, QUICK) : List.of(STAB);
			}

			if (move == THRUST) {
				return roll < 5 ? List.of(QUICK, FELL) : List.of(STAB, QUICK);
			}

			return move == THROW && roll < 6 ? List.of(THROW) : move == OVERHEAD && roll < 5 ? List.of(QUICK) : List.of();
		}

		if (move == SWEEP) {
			return roll < 3 ? List.of() : roll < 6 || !late ? List.of(FELL) : List.of(FELL, STAB);
		}

		if (move == THRUST) {
			return roll < 5 ? List.of(QUICK) : List.of();
		}

		return move == OVERHEAD && late && roll < 4 ? List.of(QUICK) : List.of();
	}

	@Override
	protected double fancy(VoyageSession s, Move move, double distance) {
		boolean turtle = this.turtles(s);

		if (move == PALM || move == GRAB || move == FOOT) {
			return turtle ? 3.2 : 0.8;
		}

		if (move == SLAM || move == TIDAL) {
			return turtle ? 2.2 : 1.0;
		}

		if (move == STEP) {
			// Only once he has shown what else he can.
			return this.actor.health < this.actor.maxHealth * 0.9F ? turtle ? 1.8 : 1.0 : 0.0;
		}

		return 1.0;
	}

	@Override
	protected void warns(VoyageSession s, Move move) {
		Vec3 at = this.actor.eye();

		switch (move.name()) {
			case "spin" -> s.sound("story.ring_spin", at, 1.0F, 1.0F);
			case "throw" -> s.sound("saber.dark.swing", at, 1.0F, 0.55F);
			case "palm" -> s.sound("force.grip", at, 1.0F, 0.8F);
			case "slam" -> s.sound("saber.dark.swing", at, 1.0F, 0.45F);
			case "rush" -> s.sound("saber.dark.ignite", at, 0.8F, 1.4F);
			case "tackle" -> s.sound("voyage.breath", at, 1.0F, 1.2F);
			case "mist" -> s.sound("saber.dash", at, 0.6F, 0.6F);
			case "punch", "jab", "hook", "kick", "lowsweep", "grab" -> s.sound("voyage.breath", at, 1.0F, move.blow().is(Blow.BREAKS) ? 0.75F : 1.0F);
			default -> s.sound("saber.dark.swing", at, 0.8F, move.name().equals("overhead") ? 0.62F : 0.78F);
		}

		this.met = false;
		this.leapt = false;
	}

	@Override
	protected void winding(VoyageSession s, Move move, int age, int left) {
		Actor a = this.actor;

		switch (move.name()) {
			case "throw" -> {
				if (left == move.lock()) {
					this.aim = this.beyond(s.pos().add(FightData.of(s).aimWay.scale(6.0)), 3.0);
				}
			}
			case "rush", "tackle" -> {
				if (left == move.lock()) {
					this.aim = this.beyond(s.pos(), 2.6);
				}
			}
			case "palm" -> {
				if (left == move.lock()) {
					Fx.draw(s, "zone", a.pos().add(0.0, 0.03, 0.0), a.pos().add(Body.look(a.yaw)), move.blow().reach(), left, 0x8C5AE0);
				}
			}
			case "slam" -> {
				// Up, and down where the player stood: the last half of it he is in the air.
				if (left == 9 && !this.leapt) {
					this.leapt = true;
					Vec3 to = this.near(s, s.pos(), 0.7);
					to = to == null ? a.pos() : to;
					Fx.draw(s, "zone", to.add(0.0, 0.03, 0.0), to.add(0.0, 0.03, 0.0), move.blow().reach(), 9, 0xE05A3C);
					this.leapTo(to);
				}
			}
			default -> {
			}
		}
	}

	private void leapTo(Vec3 to) {
		this.fly(to, 9, this.style == Style.TIDE ? 3.0 : 2.2);
		this.actor.act("windup.slam");
	}

	/** Behind a point, as seen from him. */
	private Vec3 beyond(Vec3 at, double more) {
		Vec3 way = at.subtract(this.actor.pos());
		double flat = Math.max(0.1, Math.hypot(way.x, way.z));
		return this.actor.pos().add(way.x / flat * (flat + more), way.y, way.z / flat * (flat + more));
	}

	@Override
	protected void touches(VoyageSession s) {
		if (this.state == State.WINDUP && this.move != null && this.move.name().equals("slam")) {
			// He is down: it falls at once.
			this.t = this.blowLength;
			return;
		}

		super.touches(s);
	}

	@Override
	protected boolean active(VoyageSession s, Move move, int age) {
		return switch (move.name()) {
			case "spin" -> this.whirls(s, move, age);
			case "throw" -> this.flung(s, move, age);
			case "rush", "tackle" -> this.rushes(s, move, age);
			case "palm" -> this.pushes(s, move, age);
			case "slam" -> this.slams(s, move, age);
			case "mist" -> this.vanishes(s, age);
			case "grab" -> this.grabs(s, move, age);
			default -> super.active(s, move, age);
		};
	}

	/** The ring goes round him while he comes nearer: it hurts whoever stays in it, again and again. */
	private boolean whirls(VoyageSession s, Move move, int age) {
		if (age == 1) {
			this.hitAt = -100;
			Fx.draw(s, "zone", this.actor.pos().add(0.0, 0.03, 0.0), this.actor.pos().add(0.0, 0.03, 0.0), move.blow().reach(), 8, 0xE05A3C);
		}

		this.actor.act("strike.spin");
		double distance = this.actor.distance(s.pos());

		if (distance > 1.4) {
			this.go(s, s.pos(), 2.5 * this.tempo, 1.0);
		}

		if (distance <= move.blow().reach() + 0.2 && age - this.hitAt >= REHIT) {
			this.hitAt = age;
			Blow.Outcome outcome = move.blow().land(s, this.actor, s.difficulty().bossDamage * this.power, s.difficulty().bossStrain);

			if (outcome == Blow.Outcome.PERFECT) {
				this.came(s, move.blow(), outcome);
				return true;
			}
		}

		return age >= WHIRL;
	}

	/** The ring flies out to where the player was and comes back over their head. */
	private boolean flung(VoyageSession s, Move move, int age) {
		Actor a = this.actor;

		if (age == 1) {
			this.from = a.pos().add(0.0, 1.15, 0.0).add(Body.look(a.yaw).scale(0.6));
			this.aim = new Vec3(this.aim.x, Math.max(s.pos().y, a.y) + 1.0, this.aim.z);
			a.hold("");
			Fx.draw(s, "disc", this.from, this.aim, RING, OUT + BACK, 0xFF2A22);
			s.sound("story.ring_spin", a.eye(), 1.0F, 1.2F);
		}

		Vec3 at = this.ring(age);
		Vec3 me = s.pos();

		if (!this.met && age <= OUT + 2) {
			Vec3 before = this.ring(age - 1);
			double off = near(before, at, me.add(0.0, 0.9, 0.0));

			if (off < RING + 0.35 && Senses.clear(s, before, s.eye())) {
				this.met = true;
				Blow.Outcome outcome = move.blow().fall(s, before.subtract(at.subtract(before)), at, s.difficulty().bossDamage * this.power, s.difficulty().bossStrain);

				if (outcome == Blow.Outcome.PERFECT) {
					// Sent back into his hand sooner than he likes.
					FightData.of(s).count("ring.back");
					a.hold("ringsaber");
					Fx.draw(s, "disc.off", at, at, 1.0, 1, 0);
					this.chain.clear();
					this.open(s, 36);
					return false;
				}
			}
		}

		if (age >= OUT + BACK) {
			a.hold("ringsaber");
			s.sound("saber.parry", a.eye(), 0.6F, 0.8F);
			return true;
		}

		return false;
	}

	/** Where the ring is (the client draws the same). */
	private Vec3 ring(int age) {
		return path(this.from, this.aim, age);
	}

	public static Vec3 path(Vec3 from, Vec3 far, float age) {
		if (age < OUT) {
			double t = age / OUT;
			return from.lerp(far, Math.sin(t * Math.PI / 2.0));
		}

		double t = Math.min(1.0, (age - OUT) / BACK);
		return far.lerp(from, t * t * (3.0 - 2.0 * t)).add(0.0, Math.sin(t * Math.PI) * 1.9, 0.0);
	}

	private static double near(Vec3 a, Vec3 b, Vec3 point) {
		Vec3 way = b.subtract(a);
		double length = way.lengthSqr();
		double t = length < 1.0E-6 ? 0.0 : Math.clamp(point.subtract(a).dot(way) / length, 0.0, 1.0);
		Vec3 off = point.subtract(a.add(way.scale(t)));
		return Math.hypot(Math.hypot(off.x, off.z), Math.max(0.0, Math.abs(off.y) - 0.8));
	}

	/** Straight through where the player stood. */
	private boolean rushes(VoyageSession s, Move move, int age) {
		Actor a = this.actor;
		Vec3 way = this.aim.subtract(a.pos());
		double flat = Math.hypot(way.x, way.z);
		double speed = 0.72 * this.tempo;

		if (age == 1) {
			s.sound(this.style == Style.SILENCE ? "voyage.fist_swing" : "saber.dash", a.eye(), 1.0F, 0.8F);
		}

		if (flat > 0.5) {
			this.wantX = way.x / flat * Math.min(flat, speed);
			this.wantZ = way.z / flat * Math.min(flat, speed);
		}

		if (!this.met && a.distance(s.pos()) < 1.7) {
			this.met = true;
			this.land(s, move.blow());

			if (this.state != State.ACTIVE) {
				return false;
			}
		}

		return flat <= 0.6 || age > 18 || age > 3 && this.body.blocked;
	}

	/** The Force, straight ahead: no guard holds it. */
	private boolean pushes(VoyageSession s, Move move, int age) {
		if (age == 1) {
			this.actor.act("cast");
			s.sound("voyage.force_push", this.actor.eye(), 1.2F, 0.85F);
			Fx.draw(s, "ring", this.actor.pos().add(0.0, 0.1, 0.0), this.actor.pos(), 5.0, 9, 0xA888F0);
			s.shake(0.5, 8);
			Blow.Outcome outcome = move.blow().land(s, this.actor, s.difficulty().bossDamage * this.power, 1.0F);

			if (outcome == Blow.Outcome.PERFECT) {
				outcome = Blow.Outcome.BLOCKED;
			}
		}

		return age >= 9;
	}

	/** Down on the ground: the ring of it, and in the last phase a wave that runs far. */
	private boolean slams(VoyageSession s, Move move, int age) {
		Actor a = this.actor;

		if (age == 1) {
			s.sound("story.clash_big", a.pos(), 1.0F, 0.7F);
			s.effect("dust", a.pos(), 2.0);
			s.shake(1.0, 12);

			if (a.distance(s.pos()) <= move.blow().reach() && s.pos().y - a.y < 0.5) {
				move.blow().fall(s, a.pos(), s.eye(), s.difficulty().bossDamage * this.power, 1.0F);
			}

			if (this.style == Style.TIDE) {
				Waves.start(s, a.pos().add(0.0, 0.05, 0.0), 0.5, 13.0, 3.5F, 0x9CD8E8);
			}
		}

		return age >= 7;
	}

	/** Gone in a puff of fog, and out of it again beside the player: then a blow, with a full wind-up. */
	private boolean vanishes(VoyageSession s, int age) {
		Actor a = this.actor;

		if (age == 1) {
			s.effect("mist", a.pos().add(0.0, 1.0, 0.0), 1.2);
			a.hidden = true;
			double side = s.random.nextBoolean() ? 1.0 : -1.0;
			Vec3 look = s.player().getLookAngle();
			double angle = Math.atan2(look.z, look.x) + side * (1.1 + s.random.nextDouble() * 0.9);
			Vec3 to = s.pos().add(Math.cos(angle) * 3.1, 0.0, Math.sin(angle) * 3.1);
			double floor = s.ways(a.place).floor(to.x, to.y, to.z, 1.6);
			this.aim = Double.isNaN(floor) || !Senses.clear(s, s.eye(), to.add(0.0, 1.2, 0.0)) ? a.pos() : new Vec3(to.x, floor, to.z);
		} else if (age == 9) {
			// (Heard before it is seen.)
			s.sound("saber.dark.hum", this.aim.add(0.0, 1.2, 0.0), 1.0F, 1.2F);
			s.effect("mist", this.aim.add(0.0, 1.0, 0.0), 1.2);
		} else if (age >= 14) {
			this.fly(this.aim, 1, 0.0);
			a.x = this.aim.x;
			a.y = this.aim.y;
			a.z = this.aim.z;
			a.hidden = false;
			a.yaw = Body.yaw(s.pos().x - a.x, s.pos().z - a.z);
			a.headYaw = a.yaw;
			this.chain.clear();
			this.chain.add(s.random.nextInt(3) == 0 ? OVERHEAD : SWEEP);
			return true;
		}

		return false;
	}

	private boolean grabs(VoyageSession s, Move move, int age) {
		if (age == 1) {
			Blow.Outcome outcome = this.land(s, move.blow());

			if (outcome == Blow.Outcome.HURT || outcome == Blow.Outcome.BROKEN) {
				Blow.shove(s, this.actor.pos(), 0.7, 0.42);
				s.shake(0.9, 12);
			}

			return false;
		}

		return age >= 6;
	}

	@Override
	protected void breath(VoyageSession s) {
		if (this.style == Style.SILENCE) {
			s.sound("voyage.breath", this.actor.eye(), 1.0F, 0.85F);
		}
	}

	@Override
	protected void turned(VoyageSession s, Hit hit, float from) {
		if (this.style == Style.SILENCE) {
			// Fists on arms: heard differently.
			Fx.send(s, "armour_soft", this.actor.eye().subtract(0.0, 0.4, 0.0), this.actor.id);
		}

		super.turned(s, hit, from);
	}

	@Override
	protected void open(VoyageSession s, int ticks) {
		if (this.actor.held.isEmpty() && this.style != Style.SILENCE) {
			this.actor.hold("ringsaber");
			Fx.draw(s, "disc.off", this.actor.pos(), this.actor.pos(), 1.0, 1, 0);
		}

		super.open(s, ticks);
		this.breath(s);
	}

	@Override
	public @Nullable Blow blow() {
		return this.move != null && this.move.name().equals("mist") ? null : super.blow();
	}
}
