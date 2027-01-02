package com.phiro.sabercraft.voyage.fight;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.ability.SaberAbilities;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Brain;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: the player's strokes: whom one reaches (in front, near, nothing between), a light or a
 * full stroke (rested, falling or running, as in the first chapter), up to three at once with a
 * full one, and what was learnt: {@code up.wide} (further, wider, one more), {@code up.riposte}
 * (after a perfect parry), {@code up.air} (from above: all round), {@code up.throw}.
 */
public final class Strikes {
	public static final float LIGHT = 5.0F;
	public static final float HEAVY = 10.0F;
	static final float FIST = 3.5F;
	/** Ticks between two strokes, and after how many one is a full one. */
	private static final int GAP = 5;
	private static final int RESTED = 16;
	private static final double REACH = 3.1;
	/** What a stroke does that comes as soon as it may, and from when on one from above counts as a full one. */
	private static final float HASTE = 0.12F;
	private static final int SWUNG = 10;

	private Strikes() {
	}

	/** The attack key. */
	public static void strike(VoyageSession s) {
		ServerPlayer player = s.player();
		FightData d = FightData.of(s);
		boolean fists = s.has("tmp.fists");
		boolean blade = !fists && Kit.drawn(s);

		if (s.filming() || s.talking() || s.failing() || !blade && !fists || d.thrown != null || Blow.guardTicks(s) >= 0 || player.isSpectator()) {
			return;
		}

		int gap = s.time() - d.lastStroke;

		if (gap < GAP) {
			return;
		}

		boolean falls = !player.onGround() && player.getDeltaMovement().y < -0.08 && player.getVehicle() == null;
		// (As with every weapon of this game: what counts is the time since the last stroke. Clicking away is worth little.)
		boolean heavy = gap >= RESTED || falls && gap >= SWUNG;
		boolean great = gap >= RESTED || falls || player.isSprinting();
		d.lastStroke = s.time();
		d.hasty = gap < SWUNG;
		d.count(heavy ? "stroke.heavy" : "stroke.light");
		boolean riposte = s.time() <= d.riposteUntil;
		boolean wide = blade && s.has("up.wide");
		double reach = fists ? 2.3 : REACH + (wide ? 0.7 : 0.0);
		double cone = fists ? 0.55 : wide ? 0.1 : 0.5;
		List<Actor> near = targets(s, reach, cone);
		int most = fists ? 1 : heavy ? wide ? 4 : 3 : wide ? 2 : 1;
		float damage = fists ? heavy ? FIST * 1.7F : FIST : heavy ? HEAVY : HEAVY * strength(gap);
		// (Great opponents have a measure of their own: a light stroke and a full one.)
		float measured = fists ? great ? FIST * 1.7F : FIST : great ? HEAVY : LIGHT;

		if (riposte) {
			d.riposteUntil = -100;
			damage *= s.has("up.riposte") ? 1.7F : 1.2F;
			measured *= s.has("up.riposte") ? 1.7F : 1.2F;
		}

		for (int i = 0; i < Math.min(most, near.size()); i++) {
			boolean boss = near.get(i).brain instanceof Boss;
			float own = boss ? measured : damage;
			one(s, near.get(i), i == 0 ? own : own * 0.7F, boss ? great : heavy, riposte);
		}

		if (blade && falls && s.has("up.air") && player.fallDistance > 0.3) {
			air(s, near);
		}
	}

	/** How much of a full stroke one is that comes so many ticks after the last. */
	static float strength(int gap) {
		float t = Mth.clamp((float) gap / RESTED, 0.0F, 1.0F);
		return HASTE + (1.0F - HASTE) * t * t;
	}

	/** Everyone a stroke reaches, the one looked at first. */
	private static List<Actor> targets(VoyageSession s, double reach, double cone) {
		Vec3 eye = s.eye();
		Vec3 look = s.player().getLookAngle();
		Vec3 flat = new Vec3(look.x, 0.0, look.z);
		flat = flat.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0.0F, s.player().getYRot()) : flat.normalize();
		record Found(Actor actor, double score) {
		}
		List<Found> found = new ArrayList<>();

		for (Actor actor : s.around(s.pos(), reach + 3.0)) {
			if (actor.safe || actor.down() || actor.side == Actor.Side.FRIEND || actor.side == Actor.Side.NEUTRAL && actor.brain == null) {
				continue;
			}

			AABB box = actor.box();
			Vec3 near = new Vec3(Mth.clamp(eye.x, box.minX, box.maxX), Mth.clamp(eye.y, box.minY, box.maxY), Mth.clamp(eye.z, box.minZ, box.maxZ));
			double off = near.distanceTo(eye);

			if (off > reach) {
				continue;
			}

			Vec3 to = new Vec3(actor.x - eye.x, 0.0, actor.z - eye.z);
			double dot = to.lengthSqr() < 0.3 ? 1.0 : to.normalize().dot(flat);
			boolean straight = box.inflate(0.1).clip(eye, eye.add(look.scale(reach))).isPresent();

			if (dot < cone && !straight) {
				continue;
			}

			Vec3 chest = new Vec3(actor.x, Mth.clamp(eye.y - 0.2, box.minY + 0.1, box.maxY - 0.1), actor.z);

			if (!Senses.clear(s, eye, chest) && !Senses.clear(s, eye, near)) {
				continue;
			}

			found.add(new Found(actor, (straight ? 3.0 : 0.0) + dot * 2.0 - off * 0.5));
		}

		found.sort((a, b) -> Double.compare(b.score, a.score));
		return found.stream().map(Found::actor).toList();
	}

	private static void one(VoyageSession s, Actor actor, float damage, boolean heavy, boolean riposte) {
		Vec3 at = new Vec3(actor.x, Mth.clamp(s.eye().y - 0.35, actor.y + 0.3, actor.y + actor.height * actor.scale), actor.z).lerp(s.eye(), 0.25);
		FightData d = FightData.of(s);

		// Two blades meet: a full stroke into a blow that is just about to fall.
		if (actor.brain instanceof Foe foe && heavy && foe.blow() != null && foe.blow().is(Blow.CLASH) && foe.falling(6)) {
			Blow.shove(s, actor.pos(), 0.35, 0.0);
			foe.clash(s);
			Fx.send(s, "clash", at, 0);
			d.count("clash");
			d.focus = Math.min(Focus.most(s), d.focus + 0.25F);
			return;
		}

		float took = Fights.hit(s, actor, new Brain.Hit(s.has("tmp.fists") ? Brain.Kind.FIST : Brain.Kind.SABER, damage, s.pos(), heavy));

		if (took > 0.0F) {
			d.count("hit");
			Fx.send(s, riposte && s.has("up.riposte") ? "hit_riposte" : heavy ? "hit_heavy" : "hit", at, actor.id);
		}
	}

	/** From above into the midst of them: everyone round about is thrown back. */
	private static void air(VoyageSession s, List<Actor> struck) {
		if (!s.every("air", 60)) {
			return;
		}

		Fx.draw(s, "ring", s.pos().add(0.0, 0.1, 0.0), s.pos(), 3.6, 10, 0x9CE0A0);
		s.sound("saber.push", s.pos(), 1.0F, 0.8F);
		s.shake(0.5, 8);
		FightData.of(s).count("air");

		for (Actor actor : s.around(s.pos(), 3.8)) {
			if (actor.safe || actor.down() || actor.side == Actor.Side.FRIEND || actor.side == Actor.Side.NEUTRAL) {
				continue;
			}

			if (!struck.contains(actor)) {
				Fights.hit(s, actor, new Brain.Hit(Brain.Kind.SABER, LIGHT, s.pos(), true));
			}

			if (!actor.down() && actor.brain instanceof Foe foe && foe.weight() < 1.6) {
				foe.stun(s, 24);
				foe.body.push(actor, s.pos(), 0.4, 0.18);
			}
		}
	}

	/** Bare hands ({@code tmp.fists}): the guard key braces, the dash key slips aside. */
	public static void brace(VoyageSession s, boolean on) {
		FightData d = FightData.of(s);

		if (!on) {
			if (d.braceSince >= 0) {
				d.braceBefore = s.time();
			}

			d.braceSince = -1;
		} else if (d.braceSince < 0 && s.has("tmp.fists") && !s.filming()) {
			d.braceSince = s.time();
		}
	}

	public static void slip(VoyageSession s) {
		FightData d = FightData.of(s);
		ServerPlayer player = s.player();

		if (!s.has("tmp.fists") || s.time() - d.slipAt < 22 || s.filming() || !SaberAbilities.draw(player, 12.0F)) {
			return;
		}

		d.slipAt = s.time();
		d.braceSince = -1;
	}
}
