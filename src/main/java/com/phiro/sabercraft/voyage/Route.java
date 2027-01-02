package com.phiro.sabercraft.voyage;

import java.util.List;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;


/**
 * Phase 34: a marker for the inside of a house. It does not hang behind three walls where one wants to get in the end, but on the way
 * there: at the last place of it that can be seen from here (the next door, the next corner, the foot of a stair).
 */
public final class Route {
	/** How many places are looked at for a way; how often (ticks) it is looked for anew. */
	private static final int EFFORT = 9000;
	private static final int OFTEN = 20;
	private static final double FAR = 26.0;
	/** Farther off than any house is large. */
	private static final double ELSEWHERE = 160.0;

	private @Nullable List<Vec3> way;
	private @Nullable Vec3 goal;
	private Vec3 from = Vec3.ZERO;
	private int found = -1000;
	private @Nullable Vec3 at;

	private Route() {
	}

	/** Where the marker stands for somebody who wants to get there. */
	public static Vec3 to(VoyageSession s, Vec3 goal) {
		// (Of a house one is not even near, because one is aboard the ship: no way there to be looked for.)
		if (s.pos().distanceToSqr(goal) > ELSEWHERE * ELSEWHERE) {
			return goal.add(0.0, 1.4, 0.0);
		}

		Route route = s.data(Route.class, Route::new);
		boolean other = route.goal == null || route.goal.distanceToSqr(goal) > 1.0;

		if (other || s.time() - route.found > OFTEN && route.from.distanceToSqr(s.pos()) > 2.0) {
			route.found = s.time();
			route.goal = goal;
			route.from = s.pos();
			List<Vec3> way = s.ways(s.place()).find(s.pos(), goal, EFFORT);

			// (In the air, on a crate: the way of a moment ago is still good.)
			if (way != null || other) {
				route.way = way;
			}

			route.at = route.next(s);
		}

		return route.at == null ? goal.add(0.0, 1.4, 0.0) : route.at;
	}

	private @Nullable Vec3 next(VoyageSession s) {
		if (this.way == null) {
			return null;
		}

		Vec3 best = null;

		for (Vec3 point : this.way) {
			Vec3 at = point.add(0.0, 1.4, 0.0);

			if (at.distanceTo(s.eye()) > FAR) {
				break;
			}

			if (best == null || clear(s, at)) {
				best = at;
			}
		}

		return best;
	}

	private static boolean clear(VoyageSession s, Vec3 at) {
		return s.level().clip(new ClipContext(s.world(s.eye()), s.world(at), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, s.player())).getType() == HitResult.Type.MISS;
	}
}
