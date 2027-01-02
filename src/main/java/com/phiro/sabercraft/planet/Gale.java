package com.phiro.sabercraft.planet;

import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: gusts that push whoever climbs in the open: a long calm in which one jumps, a sign one can hear and see, then the
 * gust itself. It slides one over the ground slowly and bends a jump a little, it never throws. Behind a wall, on a ladder and
 * crouching one feels nothing of it. Plain numbers, the same for the game and for the check of the ways
 * ({@code LeapCheck}); the client moves its own player with them ({@code GaleClient}).
 */
public final class Gale {
	/** Ticks: nothing blows, the sign grows, the gust blows. */
	public static final int CALM = 100;
	public static final int SIGN = 40;
	public static final int BLOW = 45;
	public static final int ROUND = CALM + SIGN + BLOW;
	/** Where it blows to: along the wall to the south, a little away from it. */
	public static final Vec3 WAY = new Vec3(-0.35, 0.0, 1.0).normalize();
	/** What a full gust adds to somebody's speed every tick, on the ground and in the air. */
	public static final double GROUND = 0.02;
	public static final double AIR = 0.006;
	/** How far behind a wall one is out of it. */
	private static final double LEE = 2.3;

	private Gale() {
	}

	/** How strong the gust is (0 to 1) at a time since the wind began. */
	public static double force(double time) {
		double t = ((time % ROUND) + ROUND) % ROUND - CALM - SIGN;

		if (t <= 0.0) {
			return 0.0;
		}

		return Math.min(1.0, Math.min(t / 6.0, (BLOW - t) / 10.0));
	}

	/** How clearly one is told that the next gust comes (0 to 1; 1 while it blows). */
	public static double sign(double time) {
		double t = ((time % ROUND) + ROUND) % ROUND - CALM;
		return t <= 0.0 ? 0.0 : Math.min(1.0, Math.min(t / SIGN, (SIGN + BLOW - t) / 12.0));
	}

	/** What a gust of that strength adds to the speed. */
	public static Vec3 push(double force, boolean ground) {
		return WAY.scale(force * (ground ? GROUND : AIR));
	}

	/** Whether a wall keeps the gusts off: something solid close by at the height of the hips and of the chest, towards where they come from. */
	public static boolean lee(Vec3 feet, Predicate<BlockPos> solid) {
		return behind(feet.add(0.0, 0.8, 0.0), solid) && behind(feet.add(0.0, 1.4, 0.0), solid);
	}

	private static boolean behind(Vec3 from, Predicate<BlockPos> solid) {
		for (double d = 0.2; d <= LEE; d += 0.15) {
			if (solid.test(BlockPos.containing(from.subtract(WAY.scale(d))))) {
				return true;
			}
		}

		return false;
	}
}
