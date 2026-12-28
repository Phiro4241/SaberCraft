package com.phiro.sabercraft.voyage.folk;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: a place in someone's day as written in {@code days.txt} and {@code loops.txt}: a mark of
 * the map or a spot aboard ({@code town.house1.bed}: a bed, {@code ....seat}: a seat, else one
 * stands), one beside it ({@code town.quay.north+1.5,-0.5} or {@code ...+1.5,-0.5,180}: so far to its
 * left, forward, turned by; then maybe {@code bed} or {@code seat} and how much higher), or a point of the map ({@code @301.5,86,262.5,90}).
 */
public record Place(String name, Where where, Kind kind) {
	public enum Kind {
		STAND, SEAT, BED
	}

	private static final Map<String, Place> KNOWN = new HashMap<>();
	/** (Only used under the lock of {@link #of}.) */
	private static @Nullable Ways WAYS;
	private static final Place NONE = new Place("", Where.map(0.0, 0.0, 0.0, 0.0F), Kind.STAND);

	/** The place, or null when the map has no such mark (yet). */
	public static synchronized @Nullable Place of(String text) {
		Place place = KNOWN.computeIfAbsent(text, Place::read);
		return place == NONE ? null : place;
	}

	/** The marks may have changed (tests set some of their own). */
	public static synchronized void forget() {
		KNOWN.clear();
	}

	/** Just there, for a thing that lies about: no body's room round it. */
	static @Nullable Place exact(String text) {
		Place place = raw(text);
		return place == NONE ? null : place;
	}

	private static Place read(String text) {
		return stand(raw(text));
	}

	/** Beside what stands in the way: marks are set by eye, tables and lamps are not where one thinks. */
	private static Place stand(Place place) {
		if (place == NONE || place.kind != Kind.STAND || !Where.PLANET.equals(place.where.place())) {
			return place;
		}

		Ways ways = WAYS;

		if (ways == null) {
			ways = WAYS = Ways.over(java.util.Set.of());
		}

		Vec3 at = place.at();
		double floor = ways.floor(at.x, at.y, at.z, 0.3);

		if (!Double.isNaN(floor)) {
			// (Half in a counter or a wall: the nearest spot beside it where a body has room.)
			for (int step = 0; step <= 4; step++) {
				for (int way = 0; way < (step == 0 ? 1 : 8); way++) {
					double x = at.x + Math.sin(way * Math.PI / 4.0) * step * 0.13;
					double z = at.z + Math.cos(way * Math.PI / 4.0) * step * 0.13;
					double y = ways.floor(x, floor, z, 0.3);

					if (!Double.isNaN(y) && ways.fits(new Vec3(x, y, z))) {
						return new Place(place.name, new Where(Where.PLANET, new Vec3(x, y, z), place.where.yaw()), Kind.STAND);
					}
				}
			}

			return new Place(place.name, new Where(Where.PLANET, new Vec3(at.x, floor, at.z), place.where.yaw()), Kind.STAND);
		}

		Vec3 best = null;
		double least = 9.0;

		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				double x = Math.floor(at.x) + dx + 0.5;
				double z = Math.floor(at.z) + dz + 0.5;
				double y = ways.floor(x, at.y, z, 1.1);

				// (Not in a doorway: there one is in everybody's way, and the door falls shut on them.)
				if (!Double.isNaN(y) && !Ways.door(OsmaraMap.get().at((int) Math.floor(x), (int) Math.floor(y + 0.1), (int) Math.floor(z)))) {
					double d = Math.hypot(x - at.x, z - at.z) + Math.abs(y - at.y) * 1.5;

					if (d < least) {
						least = d;
						best = new Vec3(x, y, z);
					}
				}
			}
		}

		return best == null ? place : new Place(place.name, new Where(Where.PLANET, best, place.where.yaw()), Kind.STAND);
	}

	private static Place raw(String text) {
		if (text.startsWith("@")) {
			String[] n = text.substring(1).split(",");
			return new Place(text, Where.map(number(n, 0), number(n, 1), number(n, 2), (float) number(n, 3)), kind(n.length > 4 ? "." + n[4] : ""));
		}

		int plus = text.indexOf('+');
		String mark = plus < 0 ? text : text.substring(0, plus);

		if (!Where.known(mark)) {
			return NONE;
		}

		Where where = Where.of(mark);

		if (plus >= 0) {
			String[] n = text.substring(plus + 1).split(",");
			where = where.step(number(n, 0), number(n, 4), number(n, 1));
			where = where.facing(where.yaw() + (float) number(n, 2));

			if (n.length > 3) {
				return new Place(text, where, kind("." + n[3]));
			}
		}

		return new Place(text, where, plus < 0 ? kind(mark) : Kind.STAND);
	}

	private static Kind kind(String mark) {
		return mark.endsWith("bed") ? Kind.BED : mark.contains(".seat") || mark.contains("couch.") || mark.endsWith("pilot") ? Kind.SEAT : Kind.STAND;
	}

	private static double number(String[] n, int index) {
		return index < n.length ? Double.parseDouble(n[index]) : 0.0;
	}

	public Vec3 at() {
		return this.where.at();
	}

	/** How one is there. */
	public Actor.Pose pose() {
		return this.kind == Kind.SEAT ? Actor.Pose.SIT : this.kind == Kind.BED ? Actor.Pose.LIE : Actor.Pose.STAND;
	}
}
