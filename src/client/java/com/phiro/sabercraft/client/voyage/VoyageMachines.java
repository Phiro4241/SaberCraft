package com.phiro.sabercraft.client.voyage;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.planet.OsmaraClient;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.prop.TechProps;

/**
 * Phase 34: which of the planet's machines are near the ear, for {@link VoyageAmbience}: what hums, what shines, what the wind plays on, what moves, what talks to
 * other machines. They are where their props are; those without power are silent.
 */
final class VoyageMachines {
	enum Kind {
		/** Transformers, racks of cells, chargers. */
		POWER,
		/** Pictures of light. */
		LIGHT,
		/** Masts, dishes, aerials. */
		MAST,
		/** What turns or lifts. */
		MOTOR,
		/** Screens and panels. */
		SCREEN,
		/** Fins and vents. */
		VENT
	}

	private static final Map<String, Kind> KINDS = Map.ofEntries(Map.entry("transformer", Kind.POWER), Map.entry("cell_rack", Kind.POWER), Map.entry("charger", Kind.POWER), Map.entry("vending", Kind.POWER),
			Map.entry("holo_pad", Kind.LIGHT), Map.entry("holo_stand", Kind.LIGHT), Map.entry("holo_sign", Kind.LIGHT), Map.entry("holo_billboard", Kind.LIGHT), Map.entry("fog_mast", Kind.MAST), Map.entry("sensor_mast", Kind.MAST),
			Map.entry("wall_arms", Kind.MAST), Map.entry("antenna", Kind.MAST), Map.entry("loading_arm", Kind.MOTOR), Map.entry("condenser", Kind.MOTOR), Map.entry("roof_pod", Kind.MOTOR), Map.entry("terminal", Kind.SCREEN),
			Map.entry("wall_screen", Kind.SCREEN), Map.entry("wall_panel", Kind.SCREEN), Map.entry("door_frame", Kind.SCREEN), Map.entry("wall_fins", Kind.VENT), Map.entry("roof_fins", Kind.VENT), Map.entry("cooker", Kind.VENT));
	/** How wide the squares are they are sorted into, and so the farthest that is asked for. */
	private static final int SQUARE = 24;
	/** Where the lamps of the town are out, its machines are, too. */
	private static final String DARK = "town.lamps.out";

	private record Machine(Vec3 at, boolean town, boolean inside) {
	}

	private static @Nullable OsmaraMap of;
	private static final Map<Kind, Map<Long, List<Machine>>> ALL = new EnumMap<>(Kind.class);

	private VoyageMachines() {
	}

	private static long square(double x, double z) {
		return (long) Math.floor(x / SQUARE) << 32 | (long) Math.floor(z / SQUARE) & 0xFFFFFFFFL;
	}

	private static void sort(OsmaraMap map) {
		ALL.clear();
		map.allProps().stream().flatMap(Collection::stream).forEach(prop -> {
			Kind kind = prop.overlay() == null && (!TechProps.ours(prop.type().id) || (prop.variant() & TechProps.DARK) == 0) ? KINDS.get(prop.type().id) : null;

			if (kind != null) {
				Vec3 at = new Vec3(prop.x(), prop.y() + 1.0, prop.z());
				ALL.computeIfAbsent(kind, k -> new HashMap<>()).computeIfAbsent(square(at.x, at.z), k -> new ArrayList<>()).add(new Machine(at, VoyagePlaces.in(at, "area.keelhaven"), VoyagePlaces.indoors(at)));
			}
		});
		of = map;
	}

	/** The nearest of a kind within so many blocks (at most {@value #SQUARE}), or null. */
	static @Nullable Vec3 nearest(Vec3 ear, Kind kind, double within) {
		Machine machine = find(ear, kind, within);
		return machine == null ? null : machine.at;
	}

	/** How much is heard of the nearest: 1 up to {@code full} blocks, 0 from {@code none} on, little of it through a wall. */
	static float share(Vec3 ear, Kind kind, double full, double none) {
		Machine machine = find(ear, kind, none);

		if (machine == null) {
			return 0.0F;
		}

		float through = machine.inside == VoyagePlaces.indoors(ear) ? 1.0F : 0.2F;
		return VoyagePlaces.share(machine.at.distanceTo(ear), full, none) * through;
	}

	private static @Nullable Machine find(Vec3 ear, Kind kind, double within) {
		OsmaraMap map = OsmaraMap.get();

		if (map != of) {
			if (!map.ready()) {
				return null;
			}

			sort(map);
		}

		Map<Long, List<Machine>> squares = ALL.get(kind);
		Machine best = null;
		double least = within * within;

		if (squares == null) {
			return null;
		}

		boolean dark = OsmaraClient.shown(DARK);

		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				for (Machine machine : squares.getOrDefault(square(ear.x + dx * SQUARE, ear.z + dz * SQUARE), List.of())) {
					double far = machine.at.distanceToSqr(ear);

					if (far < least && !(dark && machine.town && kind != Kind.MAST)) {
						least = far;
						best = machine;
					}
				}
			}
		}

		return best;
	}
}
