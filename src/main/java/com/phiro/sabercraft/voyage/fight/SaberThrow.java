package com.phiro.sabercraft.voyage.fight;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.ability.SaberAbilities;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Brain;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: the thrown blade ({@code up.throw}): out to where the player looks (as far as nothing is
 * in the way) and back into the hand, through everyone on its way. While it flies the hand is empty.
 */
final class SaberThrow {
	static final int OUT = 11;
	static final int BACK = 10;
	private static final double FAR = 12.0;
	private static final int PAUSE = 110;

	private final Vec3 from;
	private final Vec3 far;
	private int age;
	private final Set<Integer> hit = new HashSet<>();
	private Vec3 last;

	private SaberThrow(Vec3 from, Vec3 far) {
		this.from = from;
		this.far = far;
		this.last = from;
	}

	static void use(VoyageSession s) {
		FightData d = FightData.of(s);
		ServerPlayer player = s.player();

		if (!s.has("up.throw") || !Kit.drawn(s) || d.thrown != null || s.filming() || s.talking() || Blow.guardTicks(s) >= 0) {
			return;
		}

		if (s.timer("throw") || !SaberAbilities.draw(player, 22.0F)) {
			s.sound("voyage.force_fail", null, 0.6F, 1.0F);
			return;
		}

		s.timer("throw", PAUSE);
		Vec3 eye = s.eye().subtract(0.0, 0.3, 0.0);
		Vec3 far = eye.add(player.getLookAngle().scale(FAR));
		var stop = s.level().clip(new net.minecraft.world.level.ClipContext(s.world(eye), s.world(far), net.minecraft.world.level.ClipContext.Block.COLLIDER,
				net.minecraft.world.level.ClipContext.Fluid.NONE, player));

		if (stop.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
			far = s.local(stop.getLocation()).subtract(player.getLookAngle().scale(0.5));
		}

		d.thrown = new SaberThrow(eye, far);
		player.getInventory().setItem(0, ItemStack.EMPTY);
		player.inventoryMenu.broadcastChanges();
		Fx.draw(s, "throw", eye, far, 1.0, OUT + BACK, 0x3BFF5A);
		s.sound("saber.spin", s.eye(), 1.0F, 1.2F);
		d.count("throw");
	}

	/** Returns whether it is back in the hand. */
	private boolean fly(VoyageSession s) {
		this.age++;
		Vec3 at = at(this.from, this.far, s.eye().subtract(0.0, 0.4, 0.0), this.age);

		for (Actor actor : s.actors()) {
			if (actor.safe || actor.down() || actor.hidden || actor.side == Actor.Side.FRIEND || actor.side == Actor.Side.NEUTRAL || !actor.place.equals(s.place())) {
				continue;
			}

			int key = actor.id * 2 + (this.age > OUT ? 1 : 0);

			if (!this.hit.contains(key) && (actor.box().inflate(0.45).contains(at) || actor.box().inflate(0.45).clip(this.last, at).isPresent())) {
				this.hit.add(key);
				float took = Fights.hit(s, actor, new Brain.Hit(Brain.Kind.THROWN, 8.0F, this.last, true));
				Fx.send(s, took > 0.0F ? "hit_heavy" : "parried", at, actor.id);
			}
		}

		this.last = at;
		return this.age >= OUT + BACK;
	}

	/** Where the blade is (the client draws the same). */
	static Vec3 at(Vec3 from, Vec3 far, Vec3 hand, float age) {
		if (age < OUT) {
			double t = age / OUT;
			return from.lerp(far, 1.0 - (1.0 - t) * (1.0 - t));
		}

		double t = Math.min(1.0, (age - OUT) / BACK);
		return far.lerp(hand, t * t);
	}

	static void tick(VoyageSession s) {
		FightData d = FightData.of(s);

		if (d.thrown != null && (d.thrown.fly(s) || s.filming())) {
			d.thrown = null;

			if (!s.has("unarmed") && !s.has("tmp.unarmed")) {
				s.player().getInventory().setItem(0, Kit.saber(s));
				s.player().inventoryMenu.broadcastChanges();
				s.sound("saber.parry", s.eye(), 0.5F, 1.3F);
			}
		}
	}
}
