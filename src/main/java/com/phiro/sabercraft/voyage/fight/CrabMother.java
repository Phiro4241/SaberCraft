package com.phiro.sabercraft.voyage.fight;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Brain;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: the great crab. Her plates turn every stroke from the front. What helps:
 *
 * <ul>
 * <li>her charge: whoever stands before a pillar ({@link #pillar}) and gets out of the way lets her
 * run into it. The pillar breaks, one of her plates with it, and she stands dazed for long;</li>
 * <li>the Force: she rears before her claws come down (her joints glow then), and while she stands
 * open after a blow of her own; pushed then she goes over on her back and shows her soft side;</li>
 * <li>the joints glow whenever strokes count.</li>
 * </ul>
 *
 * In the second third she digs in and comes up under one's feet and spits salt; in the last she
 * charges twice and her claws send two waves. Beaten she only lies there: what becomes of her is
 * for the player to say ({@link #leaves}, {@link #dies}).
 *
 * <pre>
 * CrabMother mother = new CrabMother(s, s.cast("mother", "crabmother", Where.of("ruin.arena")));
 * for (int i = 1; i &lt;= 6; i++) {
 *     String name = "ruin.pillar." + i;
 *     mother.pillar(Where.of(name).at(), 1.2, x -&gt; x.showNow(name + ".broken", true));
 * }
 * mother.arena(Where.of("ruin.arena").at(), 14).beaten(x -&gt; x.next()).begin(s, "who.crabmother");
 * ...
 * mother.leaves(s, Where.of("ruin.arena.out").at(), x -&gt; x.next());
 * </pre>
 */
public class CrabMother extends Boss {
	public static final FoeKind KIND = new FoeKind("crabmother", "crabmother", "", 380.0F, 2.6F, 3.8F, 1.3, 3.3, 60.0, null, 0.0, 7.0, List.of(), 20, 60.0F);
	/** Bits of {@link Actor#state} (as the small ones have them, and more). */
	public static final int OVER = 2;
	public static final int SIDLES = 4;
	public static final int BARE = 8;
	public static final int UNDER = 16;
	/** {@code PLATE << n}: plate n (0..5) is broken off. */
	public static final int PLATE = 32;

	private static final int SALT = 0xE8F0E4;
	private static final int WARNS = 0xE0803C;

	private static final Move SWEEP = new Move(new Blow("sweep", 21, 3.0, 100.0, 4.5F, 0.24F, 1.0, 0), 1.1, 0.0, 6.6, 40, 26, 5);
	private static final Move BACK = new Move(new Blow("sweep", 16, 3.0, 100.0, 4.5F, 0.22F, 1.0, 0), 0.0, 0.0, 7.0, 0, 28, 4);
	private static final Move SNAP = new Move(new Blow("snap", 15, 2.5, 42.0, 4.0F, 0.18F, 0.7, 0), 0.9, 0.0, 5.6, 30, 18, 4);
	private static final Move SLAM = new Move(new Blow("slam", 28, 3.1, 40.0, 6.5F, 0.0F, 1.0, 0, Blow.BREAKS), 1.2, 0.0, 9.0, 110, 40, 10);
	private static final Move CHARGE = new Move(new Blow("charge", 25, 1.0, 180.0, 6.0F, 0.0F, 1.4, 0, Blow.BREAKS), 1.6, 6.5, 30.0, 130, 24, 9);
	private static final Move AGAIN = new Move(new Blow("charge", 18, 1.0, 180.0, 6.0F, 0.0F, 1.4, 0, Blow.BREAKS), 0.0, 0.0, 40.0, 0, 30, 8);
	/** Down, under the player's feet and up again; its last ticks are the warning. */
	private static final Move BURST = new Move(new Blow("burst", 74, 0.9, 180.0, 6.5F, 0.0F, 1.1, 0, Blow.BREAKS), 1.1, 5.0, 30.0, 260, 36, 17);
	private static final Move SPIT = new Move(new Blow("spit", 22, 1.0, 180.0, 3.0F, 0.0F, 0.4, 0), 0.9, 6.0, 30.0, 150, 16, 4);

	private static final List<Move> FIRST = List.of(SWEEP, SNAP, SLAM, CHARGE);
	private static final List<Move> THEN = List.of(SWEEP, SNAP, SLAM, CHARGE, BURST, SPIT);
	/** How deep down she is before she travels. */
	private static final int DIGS = 20;

	private static final class Pillar {
		final Vec3 at;
		final double radius;
		final @Nullable Consumer<VoyageSession> then;
		boolean stands = true;

		Pillar(Vec3 at, double radius, @Nullable Consumer<VoyageSession> then) {
			this.at = at;
			this.radius = radius;
			this.then = then;
		}
	}

	private record Lump(Vec3 at, int falls) {
	}

	private final List<Pillar> pillars = new ArrayList<>();
	private final List<Lump> lumps = new ArrayList<>();
	private Vec3 aim = Vec3.ZERO;
	private boolean met;
	private int plates;
	private int turnedAt = -1000;
	private int stepped;

	public CrabMother(VoyageSession s, Actor actor) {
		super(s, actor, KIND);
		this.ends = new float[] {0.66F, 0.33F};
		this.rest = 24;
		this.stands = 5.4;
		this.piece = "music.voyage_boss_crab";
		this.body.hops = false;
	}

	/** One of the pillars of the arena: where, how thick, what happens when she runs into it. */
	public CrabMother pillar(Vec3 at, double radius, @Nullable Consumer<VoyageSession> breaks) {
		this.pillars.add(new Pillar(at, radius, breaks));
		return this;
	}

	/** How many pillars still stand. */
	public int pillars() {
		return (int) this.pillars.stream().filter(p -> p.stands).count();
	}

	// --- Afterwards ----------------------------------------------------------------------------------------------------

	/** She is let go: she gets up, goes sideways to that place and digs herself in; then {@code then}. */
	public void leaves(VoyageSession s, Vec3 to, @Nullable Consumer<VoyageSession> then) {
		Actor a = this.actor;
		a.side = Actor.Side.NEUTRAL;
		a.safe = true;
		a.act("");
		a.state = a.state & ~(OVER | BARE | UNDER) | SIDLES;
		s.sound("voyage.mother_roar", a.eye(), 0.6F, 1.25F);
		a.brain = new Goes(to, then);
	}

	/** She does not get up any more. */
	public void dies(VoyageSession s) {
		Actor a = this.actor;
		a.state &= ~(OVER | BARE | UNDER);
		a.act("dead");
		a.safe = true;
		a.brain = null;
		s.sound("voyage.mother_roar", a.eye(), 0.9F, 0.55F);
		s.after(16, () -> {
			s.effect("dust", a.pos(), 3.0);
			s.shake(0.8, 12);
		});
	}

	private static final class Goes implements Brain {
		private final Vec3 to;
		private final @Nullable Consumer<VoyageSession> then;
		private int age;
		private int digs = -1;
		private double speed;

		Goes(Vec3 to, @Nullable Consumer<VoyageSession> then) {
			this.to = to;
			this.then = then;
		}

		@Override
		public void tick(VoyageSession s, Actor a) {
			this.age++;

			if (this.age < 46) {
				// (She looks at whoever let her go, and understands.)
				a.lookAt(s.eye(), 3.0F, false);

				if (this.age == 20) {
					a.act("wave");
				}

				return;
			}

			double dx = this.to.x - a.x;
			double dz = this.to.z - a.z;
			double off = Math.hypot(dx, dz);

			if (this.digs < 0 && off > 0.6 && this.age < 900) {
				a.act("");
				this.speed = Math.min(0.12, this.speed + 0.004);
				a.x += dx / off * Math.min(off, this.speed);
				a.z += dz / off * Math.min(off, this.speed);
				double floor = s.ways(a.place).floor(a.x, a.y, a.z, 2.5);
				a.y += Double.isNaN(floor) ? 0.0 : Mth.clamp(floor - a.y, -0.2, 0.2);
				a.driven = (float) this.speed;
				// Sideways, as crabs do.
				a.yaw = Mth.approachDegrees(a.yaw, Body.yaw(dx, dz) + 90.0F, 3.0F);
				a.headYaw = a.yaw;

				if (this.age % 13 == 0) {
					s.sound("voyage.mother_step", a.pos(), 0.7F, 1.0F);
				}

				return;
			}

			if (this.digs < 0) {
				this.digs = 0;
				a.act("dig");
				a.state |= UNDER;
				s.sound("voyage.crab_wake", a.pos(), 1.2F, 0.6F);
			}

			if (++this.digs % 8 == 0 && this.digs < 50) {
				s.effect("dust", a.pos(), 2.2);
			}

			if (this.digs == 64) {
				a.brain = null;
				s.remove(a);

				if (this.then != null) {
					s.asQuest(a.quest, () -> this.then.accept(s));
				}
			}
		}
	}

	// --- What she does ----------------------------------------------------------------------------------------------------

	@Override
	protected List<Move> moves(int phase) {
		return phase == 1 ? FIRST : THEN;
	}

	@Override
	protected void enters(VoyageSession s, int phase) {
		this.tempo = phase == 1 ? 1.0F : phase == 2 ? 1.06F : 1.16F;
		this.rest = phase == 1 ? 26 : phase == 2 ? 22 : 16;
		s.sound("voyage.mother_roar", this.actor.eye(), 1.2F, phase == 3 ? 0.9F : 1.0F);
		s.shake(0.7, 20);

		if (phase == 1) {
			this.actor.act("wave");
		} else if (this.plates < phase - 1) {
			this.plate(s);
		}
	}

	@Override
	protected List<Move> follows(VoyageSession s, Move move) {
		int roll = s.random.nextInt(10);

		if (move == SWEEP && roll < (this.phase == 1 ? 3 : 6)) {
			return List.of(BACK);
		}

		if (move == SNAP && this.phase > 1 && roll < 5) {
			return List.of(SNAP);
		}

		return move == CHARGE && this.phase == 3 && roll < 7 ? List.of(AGAIN) : List.of();
	}

	@Override
	protected double fancy(VoyageSession s, Move move, double distance) {
		if (move == CHARGE) {
			// Gladly at whoever stands before a pillar: that is how one gets her there.
			return this.pillars() > 0 && this.behind(s) ? 2.6 : 1.0;
		}

		return move == SLAM && this.turtles(s) ? 1.8 : 1.0;
	}

	/** Whether a pillar stands on the way through the player. */
	private boolean behind(VoyageSession s) {
		Vec3 a = this.actor.pos();
		Vec3 way = s.pos().subtract(a);
		double flat = Math.max(0.1, Math.hypot(way.x, way.z));

		for (Pillar p : this.pillars) {
			double dx = p.at.x - a.x;
			double dz = p.at.z - a.z;
			double along = (dx * way.x + dz * way.z) / flat;
			double off = Math.abs(dx * way.z - dz * way.x) / flat;

			if (p.stands && along > flat - 0.5 && along < 22.0 && off < 2.2 + p.radius) {
				return true;
			}
		}

		return false;
	}

	@Override
	protected boolean closes(Move move) {
		return move == SWEEP || move == SNAP;
	}

	/** She does not leap: she goes under. */
	@Override
	protected void reachOut(VoyageSession s) {
		this.chain.clear();
		this.wind(s, this.actor.distance(s.pos()) > 6.0 && this.phase > 1 || Math.abs(s.pos().y - this.actor.y) > 1.8 ? BURST : CHARGE, 1.0);
	}

	@Override
	protected void warns(VoyageSession s, Move move) {
		Vec3 at = this.actor.eye();
		this.met = false;

		switch (move.name()) {
			case "slam" -> s.sound("voyage.mother_roar", at, 0.8F, 1.3F);
			case "charge" -> s.sound("voyage.mother_roar", at, 1.1F, 0.8F);
			case "burst" -> {
				s.sound("voyage.crab_wake", at, 1.3F, 0.55F);
				this.actor.state |= UNDER;
			}
			case "spit" -> s.sound("voyage.crab_click", at, 1.3F, 0.5F);
			default -> s.sound("voyage.crab_click", at, 1.2F, 0.75F);
		}
	}

	@Override
	protected void lives(VoyageSession s) {
		Actor a = this.actor;
		a.state &= ~SIDLES;

		if (this.state != State.OPEN) {
			a.state &= ~OVER;
		}

		boolean rears = this.state == State.WINDUP && this.move == SLAM && this.t > 5;
		a.state = this.state == State.OPEN || rears ? a.state | BARE : a.state & ~BARE;

		if (this.move != BURST) {
			a.state &= ~UNDER;
		}

		if (a.moved > 0.03F && (a.state & UNDER) == 0 && ++this.stepped % (a.moved > 0.25F ? 6 : 11) == 0) {
			s.sound("voyage.mother_step", a.pos(), 0.9F, 0.9F + s.random.nextFloat() * 0.2F);
			s.shake(0.12, 4);
		}

		for (int i = this.lumps.size() - 1; i >= 0; i--) {
			Lump lump = this.lumps.get(i);

			if (this.clock >= lump.falls) {
				this.lumps.remove(i);
				s.sound("voyage.crab_slam", lump.at, 0.6F, 1.6F);
				s.effect("dust", lump.at, 0.9);

				if (Math.hypot(s.pos().x - lump.at.x, s.pos().z - lump.at.z) < 1.75 && Math.abs(s.pos().y - lump.at.y) < 1.6) {
					SPIT.blow().fall(s, lump.at, lump.at.add(0.0, 1.2, 0.0), s.difficulty().bossDamage * this.power, s.difficulty().bossStrain);
				}
			}
		}
	}

	@Override
	protected void winding(VoyageSession s, Move move, int age, int left) {
		Actor a = this.actor;

		if (move == SLAM && left == move.lock()) {
			Fx.draw(s, "zone", a.pos().add(0.0, 0.03, 0.0), a.pos().add(Body.look(a.yaw)), move.blow().reach() + 2.25, left, WARNS);
		} else if (move.name().equals("charge") && left == move.lock()) {
			Vec3 way = s.pos().subtract(a.pos());
			double flat = Math.max(0.1, Math.hypot(way.x, way.z));
			this.aim = new Vec3(way.x / flat, 0.0, way.z / flat);
			a.yaw = Body.yaw(this.aim.x, this.aim.z);
			a.headYaw = a.yaw;
		} else if (move == BURST) {
			this.travels(s, move, age, left);
		} else if (move.name().equals("charge") && age % 9 == 4) {
			// She scrapes the ground.
			s.effect("dust", a.pos().subtract(Body.look(a.yaw).scale(1.5)), 1.2);
			s.sound("voyage.mother_step", a.pos(), 0.7F, 1.3F);
		}
	}

	/** Under the ground: a trail of dust follows the player; where it stops she comes up. */
	private void travels(VoyageSession s, Move move, int age, int left) {
		Actor a = this.actor;

		if (age < DIGS) {
			if (age % 6 == 2) {
				s.effect("dust", a.pos(), 2.4);
			}

			return;
		}

		// (Over a rock or down from it the trail climbs, it does not jump.)
		double floor = s.ways(a.place).floor(a.x, a.y, a.z, 2.5);
		a.y += Double.isNaN(floor) ? 0.0 : Mth.clamp(floor - a.y, -0.4, 0.4);

		if (left > move.lock()) {
			Vec3 me = s.pos();
			double dx = me.x - a.x;
			double dz = me.z - a.z;
			double off = Math.hypot(dx, dz);
			double pace = Math.min(off, 0.42 * this.tempo * Math.max(0.8, s.difficulty().speed));

			if (off > 0.2) {
				a.x += dx / off * pace;
				a.z += dz / off * pace;
			}

			if (age % 3 == 0) {
				s.effect("dust", a.pos(), 0.9);
			}

			if (age % 8 == 0) {
				s.sound("voyage.mother_step", a.pos(), 0.8F, 0.6F);
				s.shake(0.2, 6);
			}
		} else if (left == move.lock()) {
			Fx.draw(s, "zone", a.pos().add(0.0, 0.03, 0.0), a.pos(), move.blow().reach() + 2.25, left, WARNS);
			s.sound("voyage.crab_wake", a.pos(), 1.3F, 0.8F);
			s.shake(0.5, left);
		}
	}

	@Override
	protected boolean active(VoyageSession s, Move move, int age) {
		return switch (move.name()) {
			case "slam" -> this.slams(s, move, age);
			case "charge" -> this.charges(s, move, age);
			case "burst" -> this.bursts(s, move, age);
			case "spit" -> this.spits(s, age);
			default -> super.active(s, move, age);
		};
	}

	@Override
	protected Blow.Outcome land(VoyageSession s, Blow blow) {
		s.sound("voyage.crab_slam", this.actor.eye(), 1.0F, blow.name().equals("snap") ? 1.5F : 1.1F);
		Blow.Outcome outcome = blow.land(s, this.actor, s.difficulty().bossDamage * this.power, s.difficulty().bossStrain);
		this.came(s, blow, outcome);
		return outcome;
	}

	private boolean slams(VoyageSession s, Move move, int age) {
		Actor a = this.actor;
		Vec3 at = a.pos().add(Body.look(a.yaw).scale(3.6));

		if (age == 1) {
			s.sound("voyage.crab_slam", at, 1.4F, 0.7F);
			s.effect("dust", at, 2.4);
			s.shake(1.3, 16);
			this.land(s, move.blow());
			Waves.start(s, at.add(0.0, 0.05, 0.0), 0.42 + this.phase * 0.03, 11.0, 3.0F, SALT);
		} else if (age == 17 && this.phase == 3) {
			Waves.start(s, at.add(0.0, 0.05, 0.0), 0.5, 13.0, 3.0F, SALT);
			s.sound("voyage.crab_slam", at, 1.1F, 0.9F);
			s.effect("dust", at, 1.8);
			s.shake(0.8, 10);
		}

		return this.state == State.ACTIVE && age >= (this.phase == 3 ? 20 : 7);
	}

	/** Straight on, until something stops her. */
	private boolean charges(VoyageSession s, Move move, int age) {
		Actor a = this.actor;
		double pace = Math.min(0.62, 0.2 + age * 0.05) * this.tempo;
		this.wantX = this.aim.x * pace;
		this.wantZ = this.aim.z * pace;

		if (age % 5 == 1) {
			s.effect("dust", a.pos(), 1.2);
		}

		for (Pillar p : this.pillars) {
			double dx = p.at.x - a.x;
			double dz = p.at.z - a.z;

			if (p.stands && Math.hypot(dx, dz) < p.radius + 2.9 && dx * this.aim.x + dz * this.aim.z > 0.4) {
				this.breaks(s, p);
				return false;
			}
		}

		if (!this.met && Math.hypot(s.pos().x - a.x, s.pos().z - a.z) < 3.3 && Math.abs(s.pos().y - a.y) < 2.4 && this.ahead(s)) {
			this.met = true;
			Blow.Outcome outcome = this.land(s, move.blow());

			if (this.state != State.ACTIVE) {
				return false;
			}
		}

		if (age > 5 && a.moved < 0.14F) {
			// Into the rock.
			s.sound("voyage.crab_slam", a.eye(), 1.2F, 0.6F);
			s.effect("dust", a.pos().add(this.aim.scale(2.4)), 2.2);
			s.shake(1.0, 12);
			FightData.of(s).count("wall");
			this.chain.clear();
			this.open(s, 40);
			a.react(3, a.yaw, s.time());
			return false;
		}

		return age > 34;
	}

	private boolean ahead(VoyageSession s) {
		Vec3 to = s.pos().subtract(this.actor.pos());
		double off = Math.max(0.1, Math.hypot(to.x, to.z));
		return (to.x * this.aim.x + to.z * this.aim.z) / off > 0.2;
	}

	/** She runs into one of the pillars. */
	private void breaks(VoyageSession s, Pillar p) {
		p.stands = false;
		s.sound("voyage.crab_slam", p.at, 1.5F, 0.5F);
		s.sound("story.clash_big", p.at, 0.9F, 0.45F);
		s.effect("dust", p.at.add(0.0, 1.0, 0.0), 3.4);
		s.effect("dust", p.at.add(0.0, 3.2, 0.0), 2.4);
		s.shake(1.6, 22);
		FightData.of(s).count("pillar");

		if (p.then != null) {
			s.asQuest(this.actor.quest, () -> p.then.accept(s));
		}

		this.plate(s);
		this.chain.clear();
		this.open(s, 78);
		this.counts = 5;
		this.actor.react(3, this.actor.yaw, s.time());
	}

	/** One of her plates comes off: from now on every stroke goes a little deeper. */
	private void plate(VoyageSession s) {
		if (this.plates < 6) {
			this.actor.state |= PLATE << this.plates++;
			this.soft = 1.0F + this.plates * 0.05F;
			Fx.send(s, "shield_break", this.actor.eye(), 0);
		}
	}

	private boolean bursts(VoyageSession s, Move move, int age) {
		Actor a = this.actor;

		if (age == 1) {
			a.state &= ~UNDER;
			s.sound("voyage.crab_slam", a.pos(), 1.5F, 0.6F);
			s.sound("voyage.mother_roar", a.pos(), 1.0F, 1.1F);
			s.effect("dust", a.pos(), 3.6);
			s.shake(1.5, 18);

			if (this.land(s, move.blow()) == Blow.Outcome.HURT) {
				s.player().push(0.0, 0.42, 0.0);
				s.player().hurtMarked = true;
			}
		}

		return this.state == State.ACTIVE && age >= 14;
	}

	/** Lumps of salt in a high bow: where they fall is drawn. */
	private boolean spits(VoyageSession s, int age) {
		int most = this.phase == 2 ? 3 : 5;

		if (age % 5 == 1 && age / 5 < most) {
			int i = age / 5;
			Vec3 way = FightData.of(s).aimWay;
			double a = s.random.nextDouble() * Math.PI * 2.0;
			double r = i == 0 ? 0.0 : 1.2 + s.random.nextDouble() * 2.0;
			Vec3 at = s.pos().add(way.scale(i % 2 == 0 ? 9.0 : 2.0)).add(Math.cos(a) * r, 0.0, Math.sin(a) * r);
			double floor = s.ways(this.actor.place).floor(at.x, at.y, at.z, 2.0);
			at = new Vec3(at.x, Double.isNaN(floor) ? this.actor.y : floor, at.z);
			Fx.draw(s, "zone", at.add(0.0, 0.03, 0.0), at, 1.6, 26, SALT);
			Fx.draw(s, "salt", this.actor.eye().add(Body.look(this.actor.yaw).scale(2.2)), at, 0.32, 26, SALT);
			s.sound("voyage.crab_click", this.actor.eye(), 1.0F, 1.6F);
			this.lumps.add(new Lump(at, this.clock + 26));
		}

		return age >= most * 5 + 3;
	}

	// --- What reaches her ----------------------------------------------------------------------------------------------------------

	@Override
	protected void open(VoyageSession s, int ticks) {
		this.counts = 4;
		super.open(s, ticks);
	}

	@Override
	protected float share(VoyageSession s, Hit hit, float from, boolean behind) {
		if ((this.actor.state & UNDER) != 0) {
			return 0.0F;
		}

		// Her back end is soft; the plates before it only give a little once some are gone.
		return behind ? 0.5F : hit.heavy() && this.plates >= 3 ? 0.12F : 0.0F;
	}

	@Override
	protected void turned(VoyageSession s, Hit hit, float from) {
		Actor a = this.actor;

		if ((a.state & UNDER) != 0) {
			return;
		}

		Vec3 at = s.eye().lerp(a.pos().add(0.0, 1.6, 0.0), 0.45);
		Fx.send(s, "armour", at, a.id);

		if (this.state == State.GUARD) {
			a.react(6, from, s.time());
			this.poise = Math.max(0.0F, this.poise - (hit.kind() == Kind.THROWN ? 0.12F : hit.heavy() ? 0.09F : 0.03F));

			if (this.poise <= 0.0F) {
				this.guardBreaks(s);
			}
		}
	}

	/** Under her when she rears, or while she stands open: over she goes. */
	@Override
	public boolean force(VoyageSession s, Actor a, boolean push, float strength) {
		if (!this.awake() || this.state == State.TURN || (a.state & UNDER) != 0) {
			return false;
		}

		boolean rears = this.state == State.WINDUP && this.move == SLAM;

		if (push && (rears || this.state == State.OPEN && (a.state & OVER) == 0) && this.clock - this.turnedAt > 360) {
			this.turnedAt = this.clock;
			this.chain.clear();
			this.open(s, 74);
			this.counts = 7;
			a.state |= OVER;
			a.act("turned");
			a.react(2, Body.yaw(s.pos().x - a.x, s.pos().z - a.z), s.time());
			this.body.push(a, s.pos(), 0.3, 0.0);
			s.sound("voyage.mother_roar", a.eye(), 1.0F, 1.5F);
			s.after(9, () -> {
				s.effect("dust", a.pos(), 3.0);
				s.sound("voyage.crab_slam", a.pos(), 1.3F, 0.6F);
				s.shake(1.1, 14);
			});
			FightData.of(s).count("turned");
			return true;
		}

		a.react(2, Body.yaw(s.pos().x - a.x, s.pos().z - a.z), s.time());
		s.sound("voyage.mother_step", a.pos(), 1.0F, 0.7F);

		if (this.state == State.GUARD || this.state == State.RECOIL) {
			this.body.push(a, s.pos(), 0.16, 0.0);
			this.poise = Math.max(0.0F, this.poise - 0.12F);
		}

		return true;
	}

	/** (Too heavy to be stunned by a trifle.) */
	@Override
	public void stun(VoyageSession s, int ticks) {
		if (ticks >= 40) {
			super.stun(s, ticks);
		}
	}

	// --- Between the thirds ----------------------------------------------------------------------------------------------------------

	@Override
	protected boolean between(VoyageSession s, int age) {
		Actor a = this.actor;
		a.state &= ~UNDER;

		if (age == 14) {
			double off = a.distance(s.pos());

			if (off < 9.0) {
				Blow.shove(s, a.pos(), 1.2 - off * 0.07, 0.34);
			}

			Fx.draw(s, "ring", a.pos().add(0.0, 0.1, 0.0), a.pos(), 9.0, 14, SALT);
			s.sound("voyage.mother_roar", a.eye(), 1.4F, 0.85F);
			s.shake(1.2, 24);
			a.act("wave");
		}

		return age >= 50;
	}

	@Override
	protected void yields(VoyageSession s) {
		this.lumps.clear();
		this.actor.state &= ~(OVER | UNDER);
		this.actor.act("stagger");
		s.sound("voyage.mother_roar", this.actor.eye(), 0.9F, 0.7F);
	}
}
