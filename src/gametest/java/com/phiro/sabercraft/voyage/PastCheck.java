package com.phiro.sabercraft.voyage;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: ways that have to stay open though something stands beside them. What is moved out of a wall ({@code planet/out.txt}) may not stand in a
 * passage then; each of these was shut or a long way round once because of that. All that was moved is looked at by {@code PlanetPreview --past}.
 */
public final class PastCheck {
	private record Way(String name, Vec3 from, Vec3 to, double most) {
	}

	private static final List<Way> WAYS = List.of(
			way("from the lift to the gate, past the statue", 661.0, 21.0, 304.0, 688.7, 21.0, 308.4, 40.0),
			way("up into the office over the containers", 304.5, 83.0, 230.5, 304.5, 85.5, 223.5, 30.0),
			way("through the office over the containers", 303.5, 85.5, 223.5, 301.5, 86.0, 221.5, 10.0),
			way("past the cold fire on the beach", 347.5, 60.13, 257.5, 349.5, 60.75, 252.5, 12.0),
			way("past the boat that is a bar", 299.5, 84.48, 285.5, 292.5, 84.0, 282.5, 32.0),
			way("through the door with the cords", 288.5, 84.0, 289.5, 293.5, 84.48, 284.5, 28.0),
			way("up to the room over the shop", 326.5, 90.0, 253.5, 322.5, 90.0, 256.5, 12.0),
			way("round the light", 475.5, 132.0, 226.5, 478.5, 132.0, 223.5, 34.0),
			way("on the wall of the fort", 415.5, 106.0, 95.5, 414.5, 106.16, 90.5, 32.0),
			way("between the bunks in the cove", 79.5, 77.0, 440.5, 75.5, 77.0, 438.5, 10.0));

	private PastCheck() {
	}

	private static Way way(String name, double x, double y, double z, double tx, double ty, double tz, double most) {
		return new Way(name, new Vec3(x, y, z), new Vec3(tx, ty, tz), most);
	}

	/** How many of them are shut or too long; each is told. */
	public static int all(Consumer<String> tell) {
		Ways ways = Ways.over(Set.of());
		int faults = 0;

		for (Way way : WAYS) {
			List<Vec3> found = ways.find(way.from, way.to, 20000);
			double length = 0.0;
			Vec3 before = way.from;

			for (Vec3 at : found == null ? List.<Vec3>of() : found) {
				length += at.distanceTo(before);
				before = at;
			}

			if (found == null || length > way.most) {
				faults++;
				tell.accept(way.name + ": " + (found == null ? "no way" : String.format(Locale.ROOT, "%.0f blocks, at most %.0f are right", length, way.most)));
			}
		}

		return faults;
	}
}
