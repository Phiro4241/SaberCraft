package com.phiro.sabercraft.voyage;

import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: a point of a film (where the camera is, what it looks at), written once for both sides
 * and worked out by the client in each frame: a fixed place, or one that goes with an actor or the
 * player.
 */
public interface Point {
	/** Who is where, as the client sees it now (the space of the film's place). */
	interface Stage {
		/** The feet of an actor; {@code ""}: the player. Falls back to the player when there is no such actor. */
		Vec3 feet(String key);

		/** Which way they face (degrees). */
		float yaw(String key);
	}

	Vec3 in(Stage stage);

	/** A fixed place (map space on the planet, the plot's aboard). */
	static Point at(double x, double y, double z) {
		Vec3 point = new Vec3(x, y, z);
		return stage -> point;
	}

	static Point at(Vec3 point) {
		return stage -> point;
	}

	/** A mark of the map (or a spot aboard), moved. */
	static Point mark(String name, double x, double y, double z) {
		return stage -> Where.of(name).at().add(x, y, z);
	}

	static Point mark(String name) {
		return mark(name, 0.0, 0.0, 0.0);
	}

	/** Seen from a mark as one stands there: to the left, up, forward. */
	static Point from(String name, double left, double up, double forward) {
		return stage -> Where.of(name).step(left, up, forward).at();
	}

	/** Goes with someone, whichever way they turn (world axes; {@code ""}: the player). */
	static Point near(String who, double x, double y, double z) {
		return stage -> stage.feet(who).add(x, y, z);
	}

	/** Goes with someone and turns with them: to their left, up, forward ({@code ""}: the player). */
	static Point by(String who, double left, double up, double forward) {
		return stage -> {
			double rad = Math.toRadians(stage.yaw(who));
			double fx = -Math.sin(rad);
			double fz = Math.cos(rad);
			return stage.feet(who).add(fx * forward + fz * left, up, fz * forward - fx * left);
		};
	}

	/** Between two others (0: the first, 1: the second). */
	static Point between(Point a, Point b, double share) {
		return stage -> a.in(stage).lerp(b.in(stage), share);
	}

	default Point plus(double x, double y, double z) {
		return stage -> this.in(stage).add(x, y, z);
	}
}
