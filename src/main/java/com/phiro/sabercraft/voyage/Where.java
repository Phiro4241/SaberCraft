package com.phiro.sabercraft.voyage;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: a place to stand in the second chapter: which of its places (the planet, the Falcon,
 * the space above), where in it (map space on the planet, the ship's plot aboard) and the look.
 *
 * <p>Written as a name: {@code town.quay} is a mark of the map, {@code falcon:hold} a spot aboard.
 */
public record Where(String place, Vec3 at, float yaw) {
	public static final String PLANET = Osmara.ID;
	public static final String FALCON = "falcon";
	public static final String SPACE = Osmara.ORBIT;

	/** Spots aboard the Falcon by name (its plot's space). */
	private static final Map<String, Where> ABOARD = new HashMap<>();

	public static void aboard(String name, double x, double y, double z, float yaw) {
		ABOARD.put(name, new Where(FALCON, new Vec3(x, y, z), yaw));
	}

	public static Where of(String name) {
		if (name.startsWith("falcon:")) {
			Where spot = ABOARD.get(name.substring(7));

			if (spot == null) {
				throw new IllegalArgumentException("No spot aboard the Falcon named " + name);
			}

			return spot;
		}

		OsmaraMap.Mark mark = OsmaraMap.get().mark(name);
		return new Where(PLANET, mark.at(), mark.yaw());
	}

	/** Whether there is a place with that name. */
	public static boolean known(String name) {
		return name.startsWith("falcon:") ? ABOARD.containsKey(name.substring(7)) : OsmaraMap.get().hasMark(name);
	}

	/** Whether a point is one of the ship's own space (its rooms lie at small numbers, the land at large ones). */
	static boolean isAboard(Vec3 at) {
		return at.x < 64.0 && at.z < 64.0 && at.y < 24.0;
	}

	public static Where map(double x, double y, double z, float yaw) {
		return new Where(PLANET, new Vec3(x, y, z), yaw);
	}

	public static Where falcon(double x, double y, double z, float yaw) {
		return new Where(FALCON, new Vec3(x, y, z), yaw);
	}

	public static Where space(double x, double y, double z, float yaw) {
		return new Where(SPACE, new Vec3(x, y, z), yaw);
	}

	/** The same place, moved. */
	public Where plus(double x, double y, double z) {
		return new Where(this.place, this.at.add(x, y, z), this.yaw);
	}

	/** The same place, looking another way. */
	public Where facing(float yaw) {
		return new Where(this.place, this.at, yaw);
	}

	/** The same place moved to the side (its left), up and forward, as one looks there. */
	public Where step(double left, double up, double forward) {
		double rad = Math.toRadians(this.yaw);
		double fx = -Math.sin(rad);
		double fz = Math.cos(rad);
		return new Where(this.place, this.at.add(fx * forward + fz * left, up, fz * forward - fx * left), this.yaw);
	}

	/** The yaw to look from one point to another. */
	public static float look(Vec3 from, Vec3 to) {
		return (float) Math.toDegrees(Math.atan2(from.x - to.x, to.z - from.z));
	}
}
