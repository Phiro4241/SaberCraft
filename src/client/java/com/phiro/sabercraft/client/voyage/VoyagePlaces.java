package com.phiro.sabercraft.client.voyage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: the planet's named rooms, quarters and spots as the ear needs them: in which one is a
 * point, how far is it to the next one. A name stands for the zone called so and for all below it
 * ({@code in.house} also for {@code in.house.hall}, not for {@code in.house2}). What is not on the
 * map is infinitely far away; while the map is still being made nothing is known.
 */
final class VoyagePlaces {
	private static final Map<String, List<OsmaraMap.Zone>> ZONES = new HashMap<>();
	private static final Map<String, List<OsmaraMap.Mark>> MARKS = new HashMap<>();
	static final double FAR = 1.0E6;

	private VoyagePlaces() {
	}

	static boolean known() {
		return OsmaraMap.get().ready();
	}

	private static List<OsmaraMap.Zone> zones(String name) {
		if (!known()) {
			return List.of();
		}

		return ZONES.computeIfAbsent(name, n -> OsmaraMap.get().zones().stream().filter(zone -> zone.name().equals(n) || zone.name().startsWith(n + ".")).toList());
	}

	/** The spots whose names begin so. */
	static List<OsmaraMap.Mark> marks(String prefix) {
		return known() ? MARKS.computeIfAbsent(prefix, OsmaraMap.get()::marks) : List.of();
	}

	/** Whether a point (map space) is in that zone or one below it. */
	static boolean in(Vec3 at, String name) {
		for (OsmaraMap.Zone zone : zones(name)) {
			if (zone.box().contains(at)) {
				return true;
			}
		}

		return false;
	}

	/** Whether a point is in any room. */
	static boolean indoors(Vec3 at) {
		if (known()) {
			for (OsmaraMap.Zone zone : OsmaraMap.get().zones()) {
				if (zone.indoors() && zone.box().contains(at)) {
					return true;
				}
			}
		}

		return false;
	}

	/** The nearest point of that zone (the point itself if it is inside), or null: no such zone. */
	static @Nullable Vec3 nearest(Vec3 at, String... names) {
		Vec3 best = null;
		double least = FAR;

		for (String name : names) {
			for (OsmaraMap.Zone zone : zones(name)) {
				AABB box = zone.box();
				Vec3 point = new Vec3(Mth.clamp(at.x, box.minX, box.maxX), Mth.clamp(at.y, box.minY, box.maxY), Mth.clamp(at.z, box.minZ, box.maxZ));
				double distance = point.distanceTo(at);

				if (distance < least) {
					least = distance;
					best = point;
				}
			}
		}

		return best;
	}

	/** How near one is to a zone: 1 up to {@code full} blocks from it, 0 from {@code none} blocks on. */
	static float near(Vec3 at, double full, double none, String... names) {
		Vec3 point = nearest(at, names);
		return point == null ? 0.0F : share(point.distanceTo(at), full, none);
	}

	/** The nearest spot whose name begins with one of these, or null. */
	static OsmaraMap.@Nullable Mark mark(Vec3 at, double within, String... prefixes) {
		OsmaraMap.Mark best = null;
		double least = within * within;

		for (String prefix : prefixes) {
			for (OsmaraMap.Mark mark : marks(prefix)) {
				double distance = mark.at().distanceToSqr(at);

				if (distance < least) {
					least = distance;
					best = mark;
				}
			}
		}

		return best;
	}

	static float share(double distance, double full, double none) {
		return (float) Mth.clamp((none - distance) / (none - full), 0.0, 1.0);
	}

	/** Another planet, another map (only for tests; the game has one). */
	static void clear() {
		ZONES.clear();
		MARKS.clear();
	}
}
