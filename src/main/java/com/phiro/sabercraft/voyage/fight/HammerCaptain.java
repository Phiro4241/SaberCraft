package com.phiro.sabercraft.voyage.fight;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: a big man with a shield and an arc hammer. Behind the shield nothing reaches him: one
 * lets him strike and answers, leads him into a wall or into something charged ({@link #hazard}), or
 * pushes. His hammer on the ground sends a wave out that one jumps over. He calls for help twice
 * ({@link #helpers}, and the flag {@code tmp.called.<key>}). At half his strength he throws the
 * shield and swings the hammer with both hands: faster, wider, and open in between.
 *
 * All its numbers are in the {@link Move}s below.
 *
 * <pre>
 * new HammerCaptain(s, s.cast("stroud", "stroud", Where.of("fort.yard"))).helpers("storm", 2, "fort.door1", "fort.door2")
 *     .arena(middle, 13).hazard(coupling, 2.2, 80, x -> x.has("tmp.power")).beaten(x -> x.next()).begin(s, "who.stroud");
 * </pre>
 */
public class HammerCaptain extends Boss {
	public static final FoeKind KIND = new FoeKind("captain", "stroud", "hammer", 230.0F, 0.42F, 2.05F, 1.5, 4.4, 40.0, null, 0.0, 4.0, List.of(), 20, 30.0F);

	private static final Move SLAM = new Move(new Blow("slam", 25, 3.7, 38.0, 6.0F, 0.0F, 0.9, 0, Blow.BREAKS), 1.0, 0.0, 6.0, 120, 40, 14);
	private static final Move SWING = new Move(new Blow("swing", 18, 3.4, 85.0, 4.0F, 0.21F, 0.7, 0, Blow.CLASH), 1.2, 0.0, 4.4, 20, 28);
	private static final Move BACK = new Move(new Blow("swing", 14, 3.4, 85.0, 4.0F, 0.2F, 0.7, 0, Blow.CLASH), 0.0, 0.0, 4.4, 0, 30);
	private static final Move BASH = new Move(new Blow("bash", 13, 2.6, 52.0, 2.5F, 0.23F, 1.1, 0), 1.0, 0.0, 3.0, 60, 18);
	private static final Move CHARGE = new Move(new Blow("charge", 21, 1.7, 180.0, 5.0F, 0.0F, 1.3, 0, Blow.BREAKS), 1.4, 5.0, 16.0, 150, 26, 7);
	private static final Move FLING = new Move(new Blow("throw", 20, 1.0, 180.0, 4.0F, 0.23F, 0.9, 0), 0.0, 0.0, 30.0, 100000, 20, 5);

	private static final Move WIDE = new Move(new Blow("swing", 16, 3.8, 100.0, 4.5F, 0.23F, 0.8, 0, Blow.CLASH), 1.2, 0.0, 5.0, 20, 28);
	private static final Move CROSS = new Move(new Blow("swing", 12, 3.8, 100.0, 4.0F, 0.21F, 0.7, 0, Blow.CLASH), 0.0, 0.0, 5.0, 0, 30);
	private static final Move OVER = new Move(new Blow("overhead", 19, 3.6, 40.0, 6.0F, 0.32F, 0.8, 0, Blow.CLASH), 0.9, 0.0, 4.6, 50, 34);
	private static final Move WHIRL = new Move(new Blow("spin", 17, 3.4, 180.0, 3.0F, 0.17F, 0.8, 0), 0.7, 0.0, 5.0, 200, 40, 0);
	private static final Move QUAKE = new Move(new Blow("slam", 26, 3.7, 38.0, 6.0F, 0.0F, 0.9, 0, Blow.BREAKS), 1.2, 0.0, 9.0, 110, 44, 14);
	private static final Move STORM = new Move(new Blow("charge", 20, 1.7, 180.0, 5.0F, 0.0F, 1.3, 0, Blow.BREAKS), 1.2, 5.0, 16.0, 140, 28, 7);

	private static final List<Move> FIRST = List.of(SLAM, SWING, BASH, CHARGE);
	private static final List<Move> SECOND = List.of(QUAKE, WIDE, OVER, WHIRL, STORM);

	private String helper = "";
	private int helps;
	private List<Where> doors = List.of();
	private int called;
	private int callAt = -1;
	private boolean shield = true;
	private Vec3 aim = Vec3.ZERO;
	private Vec3 from = Vec3.ZERO;
	private boolean met;
	private int hitAt;

	public HammerCaptain(VoyageSession s, Actor actor) {
		super(s, actor, KIND);
		this.ends = new float[] {0.5F};
		this.rest = 24;
		this.stands = 3.5;
		this.piece = "music.voyage_boss_stroud";
		actor.state |= SHIELD;
	}

	/** Who comes when he calls (at three quarters of his strength and again in the second half). */
	public HammerCaptain helpers(String kind, int count, String... marks) {
		this.helper = kind;
		this.helps = count;
		this.doors = java.util.Arrays.stream(marks).map(Where::of).toList();
		return this;
	}

	public HammerCaptain helpers(String kind, int count, List<Where> doors) {
		this.helper = kind;
		this.helps = count;
		this.doors = doors;
		return this;
	}

	/** Something pulls the shield from his arm (a magnet). Returns whether he still had it. */
	public boolean tearShield(VoyageSession s) {
		if (!this.shield) {
			return false;
		}

		this.drop(s);
		this.opens(s, 60);
		return true;
	}

	private void drop(VoyageSession s) {
		this.shield = false;
		this.actor.state &= ~SHIELD;
		Fx.send(s, "shield_break", this.actor.eye(), 0);
	}

	@Override
	protected List<Move> moves(int phase) {
		return phase == 1 ? FIRST : SECOND;
	}

	@Override
	protected void enters(VoyageSession s, int phase) {
		this.tempo = phase == 1 ? 1.0F : 1.1F;
		this.rest = phase == 1 ? 24 : 18;

		if (phase == 2 && this.shield) {
			// The shield goes first.
			this.pause = 6;
			this.flings = true;
		}
	}

	private boolean flings;

	@Override
	protected List<Move> follows(VoyageSession s, Move move) {
		int roll = s.random.nextInt(10);

		if (move == SWING) {
			return roll < 5 ? List.of(BACK) : roll < 7 ? List.of(BASH) : List.of();
		}

		if (move == WIDE) {
			return roll < 4 ? List.of(CROSS) : roll < 7 ? List.of(CROSS, CROSS) : List.of();
		}

		return move == BASH && roll < 4 ? List.of(BACK) : List.of();
	}

	@Override
	protected double fancy(VoyageSession s, Move move, double distance) {
		boolean turtle = this.turtles(s);
		return move.blow().is(Blow.BREAKS) ? turtle ? 2.4 : 1.0 : move == BASH ? turtle ? 1.8 : 0.9 : 1.0;
	}

	@Override
	protected Move choose(VoyageSession s, double distance) {
		if (this.flings && this.shield) {
			this.flings = false;
			return FLING;
		}

		// Help, twice, when there is room for it.
		float health = this.actor.health / this.actor.maxHealth;

		if (distance > 4.0 && (this.called == 0 && health < 0.78F || this.called == 1 && health < 0.32F)) {
			this.called++;
			this.callAt = this.clock + 26;
			this.actor.act("beckon");
			s.set("tmp.called." + this.actor.key);
			Voices.say(s, this.actor, "call", 0);

			if (!this.helper.isEmpty() && !this.doors.isEmpty()) {
				Fights.wave(s, this.actor.key + ".help", this.helper, this.helps, this.doors);
			}

			this.pause = 26;
			return null;
		}

		return super.choose(s, distance);
	}

	@Override
	protected void warns(VoyageSession s, Move move) {
		Vec3 at = this.actor.eye();
		this.met = false;

		switch (move.name()) {
			case "slam" -> s.sound("voyage.arc_charge", at, 1.0F, 1.0F);
			case "charge" -> s.sound("ship.power_up", at, 1.0F, 1.2F);
			case "bash" -> s.sound("voyage.shield_hit", at, 0.7F, 0.7F);
			case "spin" -> s.sound("voyage.arc_charge", at, 1.0F, 1.3F);
			default -> s.sound("saber.dark.swing", at, 1.0F, 0.5F);
		}
	}

	@Override
	protected void winding(VoyageSession s, Move move, int age, int left) {
		Actor a = this.actor;

		if (move.name().equals("slam") && left == move.lock()) {
			// From here on the hammer falls where it is drawn.
			Fx.draw(s, "zone", a.pos().add(0.0, 0.03, 0.0), a.pos().add(Body.look(a.yaw)), move.blow().reach(), left, 0xE05A3C);
		} else if (move.name().equals("charge") && left == move.lock()) {
			Vec3 way = s.pos().subtract(a.pos());
			double flat = Math.max(0.1, Math.hypot(way.x, way.z));
			this.aim = new Vec3(way.x / flat, 0.0, way.z / flat);
			a.yaw = Body.yaw(this.aim.x, this.aim.z);
			a.headYaw = a.yaw;
		} else if (move.name().equals("throw") && left == move.lock()) {
			this.aim = s.pos().add(FightData.of(s).aimWay.scale(5.0));
		}
	}

	@Override
	protected boolean active(VoyageSession s, Move move, int age) {
		return switch (move.name()) {
			case "slam" -> this.slams(s, move, age);
			case "charge" -> this.charges(s, move, age);
			case "throw" -> this.flung(s, move, age);
			case "spin" -> this.whirls(s, move, age);
			default -> super.active(s, move, age);
		};
	}

	private boolean slams(VoyageSession s, Move move, int age) {
		Actor a = this.actor;
		Vec3 at = a.pos().add(Body.look(a.yaw).scale(2.0));

		if (age == 1) {
			s.sound("voyage.arc_hammer", at, 1.2F, 1.0F);
			s.sound("story.clash_big", at, 0.8F, 0.55F);
			s.effect("dust", at, 1.6);
			s.effect("electric", at.add(0.0, 0.3, 0.0), 1.0);
			s.shake(1.2, 14);
			this.land(s, move.blow());
			Waves.start(s, at.add(0.0, 0.05, 0.0), this.phase == 1 ? 0.42 : 0.48, this.phase == 1 ? 9.0 : 12.0, 3.0F, 0x9CD8FF);
		} else if (age == 16 && this.phase == 2) {
			// A second one after it.
			Waves.start(s, at.add(0.0, 0.05, 0.0), 0.48, 12.0, 3.0F, 0x9CD8FF);
			s.sound("voyage.arc_hammer", at, 0.8F, 1.3F);
		}

		return this.state == State.ACTIVE && age >= (this.phase == 2 ? 19 : 6);
	}

	/** Head down, straight on: into the player, a wall, or something he should have looked at. */
	private boolean charges(VoyageSession s, Move move, int age) {
		Actor a = this.actor;
		this.wantX = this.aim.x * 0.62 * this.tempo;
		this.wantZ = this.aim.z * 0.62 * this.tempo;

		if (age % 4 == 1) {
			s.sound("ship.deck_step", a.pos(), 1.0F, 0.6F);
			s.effect("dust", a.pos(), 0.4);
		}

		if (!this.met && a.distance(s.pos()) < 1.9 && this.ahead(s)) {
			this.met = true;
			Blow.Outcome outcome = this.land(s, move.blow());

			if (outcome == Blow.Outcome.PERFECT || this.state != State.ACTIVE) {
				return false;
			}
		}

		if (age > 4 && a.moved < 0.12F) {
			// Into the wall.
			s.sound("story.clash_big", a.eye(), 1.0F, 0.6F);
			s.effect("dust", a.pos().add(this.aim), 1.6);
			s.shake(1.0, 12);
			FightData.of(s).count("wall");
			this.open(s, 62);
			a.react(3, a.yaw, s.time());
			return false;
		}

		return age > 22;
	}

	private boolean ahead(VoyageSession s) {
		Vec3 to = s.pos().subtract(this.actor.pos());
		return to.x * this.aim.x + to.z * this.aim.z > -0.4;
	}

	/** The shield itself, thrown flat. */
	private boolean flung(VoyageSession s, Move move, int age) {
		Actor a = this.actor;

		if (age == 1) {
			this.shield = false;
			a.state &= ~SHIELD;
			this.from = a.pos().add(0.0, 1.2, 0.0);
			Vec3 way = this.aim.add(0.0, 0.9, 0.0).subtract(this.from).normalize();
			this.aim = this.from.add(way.scale(20.0));
			Fx.draw(s, "shield", this.from, this.aim, 0.6, 22, 0x7CB8F0);
			s.sound("saber.spin", a.eye(), 1.0F, 0.6F);
		}

		Vec3 before = this.from.lerp(this.aim, (age - 1) / 22.0);
		Vec3 at = this.from.lerp(this.aim, age / 22.0);

		if (!this.met && at.distanceTo(s.pos().add(0.0, 0.9, 0.0)) < 1.15) {
			this.met = true;
			Blow.Outcome outcome = move.blow().fall(s, before.subtract(at.subtract(before)), at, s.difficulty().bossDamage * this.power, s.difficulty().bossStrain);

			if (outcome == Blow.Outcome.PERFECT) {
				this.open(s, 40);
				return false;
			}
		}

		return age >= 16;
	}

	private boolean whirls(VoyageSession s, Move move, int age) {
		if (age == 1) {
			this.hitAt = -100;
		}

		this.actor.act("strike.spin");
		double distance = this.actor.distance(s.pos());

		if (distance > 1.8) {
			this.go(s, s.pos(), 2.9, 1.4);
		}

		if (distance <= move.blow().reach() && age - this.hitAt >= 12) {
			this.hitAt = age;
			s.sound("saber.swing", this.actor.eye(), 1.0F, 0.6F);

			if (move.blow().land(s, this.actor, s.difficulty().bossDamage * this.power, s.difficulty().bossStrain) == Blow.Outcome.PERFECT) {
				this.came(s, move.blow(), Blow.Outcome.PERFECT);
				return false;
			}
		}

		return age >= 30;
	}

	@Override
	protected void turned(VoyageSession s, Hit hit, float from) {
		if (this.shield) {
			Fx.send(s, "shield", this.actor.pos().add(0.0, 1.2, 0.0).add(Body.look(from).scale(0.7)), 0);
			// On the shield only full strokes are felt.
			if (!hit.heavy()) {
				this.poise = Math.min(1.0F, this.poise + 0.045F);
			}
		}

		super.turned(s, hit, from);
	}

	@Override
	public boolean force(VoyageSession s, Actor a, boolean push, float strength) {
		// Pulled at the shield while he swings: it is gone for this phase.
		if (!push && this.shield && this.state == State.OPEN) {
			this.drop(s);
			FightData.of(s).count("shield");
			return true;
		}

		return super.force(s, a, push, strength);
	}
}
