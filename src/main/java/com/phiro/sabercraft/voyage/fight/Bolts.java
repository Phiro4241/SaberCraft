package com.phiro.sabercraft.voyage.fight;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.blaster.BlasterBolt;
import com.phiro.sabercraft.interior.ShipInteriors;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Brain;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: bolts in the second chapter. One aimed at the player is a real bolt (the saber sends it
 * back, back to who shot it if the player looks about there); one between two others is only drawn
 * and arrives a few ticks later.
 */
public final class Bolts {
	/** What a bolt sent back takes. */
	public static final float RETURNED = 10.0F;
	/** Within how many degrees of the look it finds its way back. */
	private static final double CONE = 50.0;

	private static final class Flying {
		final BlasterBolt bolt;
		final @Nullable Actor by;
		boolean returned;

		Flying(BlasterBolt bolt, @Nullable Actor by) {
			this.bolt = bolt;
			this.by = by;
		}
	}

	/** The bolts in the air of a session. */
	public static final class Air {
		final List<Flying> all = new ArrayList<>();
		public int shot;
		public int returned;
	}

	private Bolts() {
	}

	private static Air air(VoyageSession s) {
		return s.data(Air.class, Air::new);
	}

	/** How many bolts were shot and sent back (for the tests). */
	public static int[] counted(VoyageSession s) {
		return new int[] {air(s).shot, air(s).returned};
	}

	/**
	 * Where someone aims: some bolts are meant to hit (ahead of who runs), the others go close by,
	 * so that a fight is loud and fair. Nearer, standing still and on Hard they hit more often.
	 */
	static Vec3 aim(VoyageSession s, Foe by, Gun gun, Vec3 from, Target target, float share) {
		Vec3 chest = target.chest(s);
		double distance = from.distanceTo(chest);
		double chance = Mth.clampedLerp((distance - 3.0) / 17.0, 0.6, 0.2) * share;
		Vec3 way = Vec3.ZERO;

		if (target.player()) {
			way = FightData.of(s).aimWay;
			double speed = Math.hypot(way.x, way.z) * 20.0;

			if (speed > 5.0) {
				chance *= 0.8;
			}

			Vec3 line = chest.subtract(from).normalize();
			double across = Math.abs(way.x * line.z - way.z * line.x) * 20.0;

			if (across > 2.5) {
				chance *= 0.75;
			}

			chance /= s.difficulty().spread;
		} else {
			chance = Math.min(0.55, chance * 1.4);
		}

		chance = Mth.clamp(chance, 0.05, 0.9);

		if (s.random.nextDouble() < chance) {
			double ticks = distance / gun.type().speed();
			return chest.add(way.x * ticks * (0.8 + s.random.nextDouble() * 0.2), 0.0, way.z * ticks * (0.8 + s.random.nextDouble() * 0.2));
		}

		// Close by: heard, seen, not felt.
		Vec3 line = chest.subtract(from).normalize();
		double side = (s.random.nextBoolean() ? 1.0 : -1.0) * (1.2 + s.random.nextDouble() * 0.7);
		return chest.add(-line.z * side, (s.random.nextDouble() - 0.35) * 0.9, line.x * side);
	}

	/** A bolt leaves: from there, that way (the space of the place). */
	public static void shoot(VoyageSession s, @Nullable Foe by, Gun gun, Vec3 from, Vec3 way, Target target) {
		ServerLevel level = s.level();
		Vec3 at = s.world(from);
		level.playSound(null, at.x, at.y, at.z, ShipInteriors.sound(gun.sound()), SoundSource.HOSTILE, 1.3F, 0.94F + s.random.nextFloat() * 0.12F);
		FightData d = FightData.of(s);

		if (d.noises.size() < 12) {
			d.noises.add(new FightData.Noise(from, 26.0, s.time()));
		}

		if (target.actor() != null) {
			Vec3 chest = target.chest(s);
			double distance = from.distanceTo(chest);
			int ticks = Math.max(1, (int) Math.ceil(distance / gun.type().speed()));
			// It hits if it was aimed to.
			Vec3 toward = chest.subtract(from).normalize();
			double off = toward.subtract(way).length() * distance;
			boolean hits = off < 0.7 && Senses.clear(s, from, chest);
			Vec3 end = hits ? chest : from.add(way.scale(Math.min(40.0, distance + 6.0)));
			Fx.draw(s, "bolt", from, end, 1.0, ticks, com.phiro.sabercraft.blaster.Blasters.boltRgb(gun.type()));

			if (by != null) {
				d.tracers.add(new FightData.Tracer(by.actor, target.actor(), gun.damage() * 1.6F, hits, s.time() + ticks));
			}

			return;
		}

		BlasterBolt bolt = new BlasterBolt(level, at, gun.type(), gun.damage() * s.difficulty().bossDamage * (by == null ? 1.0F : by.power));
		bolt.setDeltaMovement(way.scale(gun.type().speed()));
		bolt.setYRot((float) Math.toDegrees(Math.atan2(way.x, way.z)));
		bolt.setXRot((float) Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())));
		level.addFreshEntity(bolt);
		air(s).all.add(new Flying(bolt, by == null ? null : by.actor));
		air(s).shot++;
	}

	static void tick(VoyageSession s) {
		FightData d = FightData.of(s);

		for (Iterator<FightData.Tracer> it = d.tracers.iterator(); it.hasNext();) {
			FightData.Tracer tracer = it.next();

			if (s.time() >= tracer.arrives()) {
				it.remove();

				if (tracer.hits() && !tracer.to().down()) {
					Fights.hit(s, tracer.to(), new Brain.Hit(Brain.Kind.BOLT, Mate.share(s, tracer.by(), tracer.to(), tracer.damage()), tracer.by().pos(), false));
				}
			}
		}

		Air air = air(s);

		if (air.all.isEmpty()) {
			return;
		}

		ServerPlayer player = s.player();
		List<Actor> solid = new ArrayList<>();

		for (Actor actor : s.actors()) {
			if (actor.solid && !actor.hidden && actor.place.equals(s.place())) {
				solid.add(actor);
			}
		}

		for (Iterator<Flying> it = air.all.iterator(); it.hasNext();) {
			Flying flying = it.next();
			BlasterBolt bolt = flying.bolt;

			if (!bolt.isAlive() || bolt.level() != s.level()) {
				it.remove();
				continue;
			}

			Vec3 from = s.local(bolt.position());
			Vec3 to = from.add(bolt.getDeltaMovement());
			boolean mine = bolt.getOwner() == player;

			if (mine && !flying.returned) {
				flying.returned = true;
				air.returned++;
				d.count("returned");
				d.focus = Math.min(Focus.most(s), d.focus + 0.14F);
				sendBack(s, bolt, flying.by);
				to = from.add(bolt.getDeltaMovement());
			}

			if (!mine) {
				for (Actor box : solid) {
					if (box.box().clip(from, to).isPresent()) {
						spark(s, box.box().clip(from, to).get());
						bolt.discard();
						it.remove();
						break;
					}
				}

				continue;
			}

			for (Actor actor : s.actors()) {
				if (actor.hidden || actor.down() || actor.safe && !actor.solid || actor.side == Actor.Side.FRIEND || !actor.place.equals(s.place())) {
					continue;
				}

				AABB box = actor.box().inflate(0.15);

				if (box.contains(from) || box.clip(from, to).isPresent()) {
					Vec3 at = box.clip(from, to).orElse(from);

					if (!actor.safe) {
						float damage = RETURNED * (s.has("up.return") ? 1.6F : 1.0F);
						Fights.hit(s, actor, new Brain.Hit(Brain.Kind.BOLT, damage, from.subtract(bolt.getDeltaMovement()), false));
						Fx.send(s, "bolt_hit", at, 0);
						d.count("returned_hit");
					}

					spark(s, at);
					bolt.discard();
					it.remove();
					break;
				}
			}
		}
	}

	private static void spark(VoyageSession s, Vec3 at) {
		Vec3 world = s.world(at);
		s.level().sendParticles(ParticleTypes.ELECTRIC_SPARK, world.x, world.y, world.z, 6, 0.06, 0.06, 0.06, 0.25);
	}

	/** Back to who shot it, if the player looks about there; learnt better, to any enemy looked at. */
	private static void sendBack(VoyageSession s, BlasterBolt bolt, @Nullable Actor by) {
		ServerPlayer player = s.player();
		Vec3 look = player.getLookAngle();
		Actor to = null;

		if (by != null && !by.down() && !by.hidden && within(s, by, look, CONE)) {
			to = by;
		} else if (s.has("up.return")) {
			double best = Math.cos(Math.toRadians(30.0));

			for (Actor actor : s.around(s.pos(), 36.0)) {
				if (actor.side == Actor.Side.ENEMY && !actor.safe && !actor.down()) {
					double dot = chest(actor).subtract(s.eye()).normalize().dot(look);

					if (dot > best && Senses.clear(s, s.eye(), chest(actor))) {
						best = dot;
						to = actor;
					}
				}
			}
		}

		if (to != null) {
			Vec3 way = s.world(chest(to)).subtract(bolt.position()).normalize();
			bolt.setDeltaMovement(way.scale(Math.max(1.2, bolt.getDeltaMovement().length()) * 1.1));
			bolt.needsSync = true;
		}
	}

	private static boolean within(VoyageSession s, Actor actor, Vec3 look, double degrees) {
		return chest(actor).subtract(s.eye()).normalize().dot(look) >= Math.cos(Math.toRadians(degrees));
	}

	static Vec3 chest(Actor actor) {
		return actor.pos().add(0.0, actor.height * actor.scale * 0.65, 0.0);
	}
}
