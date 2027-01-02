package com.phiro.sabercraft.voyage.fight;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.ability.AbilityConfig;
import com.phiro.sabercraft.ability.SaberAbilities;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: a blow someone deals at close quarters: what it is called (the figure's act is
 * {@code windup.<name>}, then {@code strike.<name>}), how long it is seen coming, how far and how
 * wide it reaches, what it takes. {@link #land} decides what becomes of it on the player, in the
 * order that proved fair: beside it, out of reach or dodged, on the guard, else it hurts.
 */
public record Blow(String name, int windup, double reach, double arc, float damage, float strain, double push, int rest, int flags) {
	/** No guard holds it: one gets out of its way. */
	public static final int BREAKS = 1;
	/** It goes along the ground: one jumps over it. */
	public static final int LOW = 2;
	/** It may be answered with a stroke of one's own at the last moment (the blades meet). */
	public static final int CLASH = 4;

	/** A guard raised at most so long ago parries perfectly. */
	public static final int PERFECT = 6;
	/** Below this share of the stamina the guard shakes. */
	public static final float UNSTABLE = 0.35F;

	/** For so long after a blow has hurt the player nobody else's does (ticks, by the difficulty): a moment to get out of it, as with any creature of this game. */
	private static final int[] MERCY = {16, 12, 8};

	public enum Outcome {
		MISSED, BESIDE, DODGED, BLOCKED, STRAINED, PERFECT, BROKEN, HURT;

		public boolean held() {
			return this == BLOCKED || this == STRAINED || this == PERFECT;
		}
	}

	public Blow(String name, int windup, double reach, double arc, float damage, float strain, double push, int rest) {
		this(name, windup, reach, arc, damage, strain, push, rest, 0);
	}

	public boolean is(int flag) {
		return (this.flags & flag) != 0;
	}

	/** It falls on the player now. {@code power}, {@code weight}: how hard it hurts and presses on the guard (the difficulty). */
	public Outcome land(VoyageSession s, Actor by, float power, float weight) {
		FightData d = FightData.of(s);
		ServerPlayer player = s.player();
		Vec3 me = s.pos();
		double dx = me.x - by.x;
		double dz = me.z - by.z;
		double distance = Math.hypot(dx, dz) - Math.max(0.0, by.radius * by.scale - 0.35);
		Vec3 at = by.eye().lerp(s.eye(), 0.55).subtract(0.0, 0.25, 0.0);
		d.blowAt = s.time();

		if (distance > this.reach || me.y - by.y > 2.2 || by.y - me.y > 2.4) {
			d.count("missed");
			return Outcome.MISSED;
		}

		if (this.is(LOW) && !player.onGround() && me.y - by.y > 0.25) {
			d.count("jumped");
			return Outcome.DODGED;
		}

		if (distance > 0.3 && Math.abs(Mth.wrapDegrees(Body.yaw(dx, dz) - by.yaw)) > this.arc) {
			d.count("beside");
			return Outcome.BESIDE;
		}

		if (!Senses.clear(s, by.eye(), s.eye()) && !Senses.clear(s, by.eye(), me.add(0.0, 0.9, 0.0))) {
			d.count("wall");
			return Outcome.MISSED;
		}

		if (!(by.brain instanceof Boss) && mercy(s)) {
			d.count("mercy");
			return Outcome.MISSED;
		}

		return this.fall(s, by.pos(), at, power, weight);
	}

	/** Whether the player has only just been hurt. */
	static boolean mercy(VoyageSession s) {
		return s.time() - FightData.of(s).hurtAt < MERCY[s.difficulty().ordinal()];
	}

	/** It has reached the player, from that side ({@code at}: where one sees it): dodged, on the guard, or it hurts. */
	public Outcome fall(VoyageSession s, Vec3 from, Vec3 at, float power, float weight) {
		FightData d = FightData.of(s);
		ServerPlayer player = s.player();
		Vec3 me = s.pos();
		double dx = me.x - from.x;
		double dz = me.z - from.z;
		double distance = Math.hypot(dx, dz);
		d.blowAt = s.time();

		if (evading(s)) {
			d.count("dodged");
			Fx.send(s, "dodged", at, 0);
			return Outcome.DODGED;
		}

		Vec3 look = player.getLookAngle();
		Vec3 flat = new Vec3(look.x, 0.0, look.z);
		boolean facing = distance < 0.3 || flat.lengthSqr() < 1.0E-4 || flat.normalize().dot(new Vec3(-dx, 0.0, -dz).normalize()) > 0.35;
		long guard = guardTicks(s);

		if (guard >= 0 && facing) {
			boolean perfect = guard <= PERFECT + (s.difficulty().ordinal() == 0 ? 2 : 0) && perfectReady(s);

			if (this.is(BREAKS) && !perfect) {
				SaberAbilities.strainGuard(player, 2.0F, UNSTABLE, s.difficulty().guardBreak);
				d.count("broken");
				Fx.send(s, "guard_break", at, 0);
				hurt(s, from, this.damage * power * 0.7F, this.push);
				return Outcome.BROKEN;
			}

			int held = braced(s) ? SaberAbilities.draw(player, this.strain * 90.0F * weight * (perfect ? 0.3F : 1.0F)) ? SaberAbilities.GUARD_HELD : SaberAbilities.GUARD_BROKEN
					: SaberAbilities.strainGuard(player, (perfect ? 0.06F : this.strain) * weight, UNSTABLE, s.difficulty().guardBreak, !perfect);

			if (held == SaberAbilities.GUARD_BROKEN) {
				d.count("broken");
				Fx.send(s, "guard_break", at, 0);
				hurt(s, from, this.damage * power * 0.5F, this.push);
				return Outcome.BROKEN;
			}

			Outcome outcome = perfect ? Outcome.PERFECT : held == SaberAbilities.GUARD_STRAINED ? Outcome.STRAINED : Outcome.BLOCKED;
			d.count(outcome.name().toLowerCase(java.util.Locale.ROOT));
			d.focus = Math.min(Focus.most(s), d.focus + (perfect ? 0.4F : 0.16F));

			if (perfect) {
				d.riposteUntil = s.time() + 34;
			} else {
				shove(s, from, this.push * (outcome == Outcome.STRAINED ? 0.6 : 0.4), 0.0);
			}

			Fx.send(s, perfect ? "perfect" : outcome == Outcome.STRAINED ? "strained" : "blocked", at, 0);
			return outcome;
		}

		d.count("hurt." + this.name);
		hurt(s, from, this.damage * power, this.push);
		return Outcome.HURT;
	}

	/** It hurts: what a blow takes, and which way it throws the player. */
	public static void hurt(VoyageSession s, Vec3 from, float damage, double push) {
		ServerPlayer player = s.player();
		FightData d = FightData.of(s);

		if (damage <= 0.0F || s.filming() || s.talking() || s.failing()) {
			return;
		}

		// Everyone's blows keep their own pace: no half second in which nothing hurts.
		player.invulnerableTime = 0;
		d.hurtFrom = from;
		d.hurtAt = s.time();

		if (player.hurtServer(s.level(), s.level().damageSources().generic(), damage)) {
			shove(s, from, push, 0.22);
		}

		d.hurtFrom = null;
	}

	/** Throws the player away from a point. */
	public static void shove(VoyageSession s, Vec3 from, double speed, double up) {
		Vec3 me = s.pos();
		Vec3 way = new Vec3(me.x - from.x, 0.0, me.z - from.z);
		way = way.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : way.normalize();
		s.player().push(way.x * speed, up, way.z * speed);
		s.player().hurtMarked = true;
	}

	/** Whether the player is just getting out of the way (the dash, or a slip without a blade). */
	public static boolean evading(VoyageSession s) {
		int slip = s.time() - FightData.of(s).slipAt;
		return SaberAbilities.evading(s.player()) || slip >= 0 && slip <= 7;
	}

	/** Whether the guard is held with bare hands. */
	static boolean braced(VoyageSession s) {
		return FightData.of(s).braceSince >= 0;
	}

	/** How long the guard is up, or -1. */
	public static long guardTicks(VoyageSession s) {
		FightData d = FightData.of(s);
		return d.braceSince >= 0 ? s.time() - d.braceSince : SaberAbilities.guardLocked(s.player()) ? -1L : SaberAbilities.guardTicks(s.player());
	}

	/** Whether the guard raised now may parry perfectly: rested, and not raised over and over. */
	static boolean perfectReady(VoyageSession s) {
		FightData d = FightData.of(s);
		AbilityConfig config = AbilityConfig.get();

		if (config.staminaEnabled && SaberAbilities.stamina(s.player()) < 0.2F * config.staminaMax) {
			return false;
		}

		return d.braceSince >= 0 ? d.braceSince - d.braceBefore >= 14 : !SaberAbilities.tired(s.player()) && SaberAbilities.parryReady(s.player());
	}
}
