package com.phiro.sabercraft.test.preview;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

import net.minecraft.world.phys.AABB;

import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Looks for furniture on furniture: a whole desk set upon a table (where only its papers were meant), a chair
 * upon a crate; for chairs at the back of a desk, whose drawers and letters look the other way; and for what
 * belongs in a yard and stands on the roof above it.
 */
final class PlanetPiled {
	/** What stands on the floor of a room, as tall as somebody's knee at least. */
	private static final double TALL = 0.55;
	/** Desks one can sit at from one side only: that side is where they look. */
	private static final Pattern DESKS = Pattern.compile("desk_papers|desk_.*|school_desk|harmonium|workbench|console.*");
	private static final Pattern CHAIRS = Pattern.compile("chair_wood|chair_arm|stool|stool_.*");
	private static final Pattern PILED = Pattern.compile("crate.*|barrel.*|sack.*|basket.*|canister.*|drum.*|container.*|scrap.*|books.*|pot.*|wreck.*|oq_boat.*|tire.*");

	/** What belongs on the ground or on a floor. */
	private static final Pattern GROUND = Pattern.compile("bench.*|chair.*|stool.*|bucket|barrel.*|oars|crate.*|table_.*|chest|basket|sack.*|trough|boat_row|wash_tub|kelp_pot|crop_.*|broom|workbench|campfire|desk.*|bed.*|rug.*|cushions|kettle|soup_pot|scarecrow|sign_board");

	private PlanetPiled() {
	}

	static int run() {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		List<OsmaraMap.Prop> props = map.allProps().stream().flatMap(List::stream).toList();
		Map<Long, List<OsmaraMap.Prop>> near = new java.util.HashMap<>();

		for (OsmaraMap.Prop prop : props) {
			near.computeIfAbsent(key(prop.x(), prop.z(), 0, 0), unused -> new ArrayList<>()).add(prop);
		}

		Map<String, List<String>> told = new TreeMap<>();
		int found = 0;

		for (OsmaraMap.Prop prop : props) {
			List<AABB> own = prop.type().solid(prop);

			if (own.isEmpty() || PILED.matcher(prop.type().id).matches()) {
				continue;
			}

			double top = own.stream().mapToDouble(b -> b.maxY).max().orElse(0.0);
			double foot = own.stream().mapToDouble(b -> b.minY).min().orElse(0.0);

			if (top - foot < TALL || Math.abs(foot - prop.y()) > 0.1) {
				continue;
			}

			for (OsmaraMap.Prop other : around(near, prop)) {
				if (other == prop || !together(prop, other)) {
					continue;
				}

				for (AABB box : other.type().solid(other)) {
					if (box.maxY > prop.y() - 0.15 && box.maxY < prop.y() + 0.08 && box.maxY - other.y() > 0.25
							&& own.stream().anyMatch(b -> b.minX < box.maxX - 0.1 && b.maxX > box.minX + 0.1 && b.minZ < box.maxZ - 0.1 && b.maxZ > box.minZ + 0.1 && b.minY < box.maxY + 0.1)) {
						told.computeIfAbsent("PILED " + prop.type().id + " on " + other.type().id, unused -> new ArrayList<>()).add(place(prop));
						found++;
						break;
					}
				}
			}
		}

		for (OsmaraMap.Prop desk : props) {
			if (!DESKS.matcher(desk.type().id).matches()) {
				continue;
			}

			double sin = Math.sin(Math.toRadians(desk.yaw()));
			double cos = Math.cos(Math.toRadians(desk.yaw()));
			OsmaraMap.Prop best = null;
			double least = 1.45;

			for (OsmaraMap.Prop chair : around(near, desk)) {
				double far = Math.hypot(chair.x() - desk.x(), chair.z() - desk.z());

				if (CHAIRS.matcher(chair.type().id).matches() && Math.abs(chair.y() - desk.y()) < 0.9 && far < least && together(desk, chair)) {
					least = far;
					best = chair;
				}
			}

			if (best != null) {
				// (Local south turned: where one sits.)
				double side = -(best.x() - desk.x()) * sin + (best.z() - desk.z()) * cos;

				if (side < 0.2) {
					told.computeIfAbsent("BEHIND " + desk.type().id + ": " + best.type().id, unused -> new ArrayList<>()).add(place(desk) + String.format(Locale.ROOT, " chair %.1f %.1f", best.x(), best.z()));
					found++;
				}
			}
		}

		for (OsmaraMap.Prop prop : props) {
			if (GROUND.matcher(prop.type().id).matches() && perched(map, prop)) {
				told.computeIfAbsent("PERCHED " + prop.type().id, unused -> new ArrayList<>()).add(place(prop));
				found++;
			}
		}

		told.forEach((what, places) -> System.out.println(what + "  x" + places.size() + "  " + String.join(" | ", places.subList(0, Math.min(8, places.size())))));
		System.out.println("piled or turned: " + found);
		return 0;
	}

	/** Whether a thing of a yard or a room stands on top of a roof or a wall: nearly all round it one would fall. */
	private static boolean perched(OsmaraMap map, OsmaraMap.Prop prop) {
		int falls = 0;

		for (int i = 0; i < 16; i++) {
			double a = i * Math.PI / 8;
			int x = (int) Math.floor(prop.x() + Math.cos(a) * 2.4);
			int z = (int) Math.floor(prop.z() + Math.sin(a) * 2.4);
			int y = (int) Math.floor(prop.y() + 0.6);
			int deep = 0;

			while (deep < 4 && !map.at(x, y - deep, z).blocksMotion()) {
				deep++;
			}

			falls += deep >= 4 ? 1 : 0;
		}

		return falls >= 9;
	}

	private static boolean together(OsmaraMap.Prop a, OsmaraMap.Prop b) {
		return a.overlay() == null || b.overlay() == null || a.overlay().equals(b.overlay());
	}

	private static String place(OsmaraMap.Prop p) {
		return String.format(Locale.ROOT, "%.1f %.1f %.1f%s", p.x(), p.y(), p.z(), p.overlay() == null ? "" : " (" + p.overlay() + ")");
	}

	private static List<OsmaraMap.Prop> around(Map<Long, List<OsmaraMap.Prop>> near, OsmaraMap.Prop prop) {
		List<OsmaraMap.Prop> out = new ArrayList<>();

		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				out.addAll(near.getOrDefault(key(prop.x(), prop.z(), dx, dz), List.of()));
			}
		}

		return out;
	}

	private static long key(double x, double z, int dx, int dz) {
		return (long) (Math.floorDiv((int) Math.floor(x), 4) + dx) << 32 ^ (Math.floorDiv((int) Math.floor(z), 4) + dz) & 0xFFFFFFFFL;
	}
}
