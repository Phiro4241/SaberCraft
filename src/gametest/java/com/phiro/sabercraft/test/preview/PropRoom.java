package com.phiro.sabercraft.test.preview;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.PropType;
import com.phiro.sabercraft.planet.prop.TechProps;

/**
 * Phase 34: how much room props take. {@code --sizes out.txt} writes the bounds of every model, all its variants together: the areas' last pass, which hangs technology on
 * walls where there is room ({@code planet.area.tech}), reads them from {@code assets/sabercraft/planet/sizes.txt}. {@code --clash out.txt [x0 z0 x1 z1]} says where one of
 * those things and another one, or a wall, are in each other's way all the same.
 */
final class PropRoom {
	private static final java.util.regex.Pattern LONG = java.util.regex.Pattern.compile("(span_.*|lattice|guide_rope.*)");

	private PropRoom() {
	}

	static int sizes(String out) throws IOException {
		com.phiro.sabercraft.planet.prop.Props.declare();
		StringBuilder text = new StringBuilder();

		for (PropType type : PropType.all()) {
			if (LONG.matcher(type.id).matches() || PropModels.of(type.id) == null) {
				continue;
			}

			double[] box = {99, 99, 99, -99, -99, -99};

			for (int variant = 0; variant < 48; variant++) {
				try {
					for (float[] q : PlanetFloats.local(new OsmaraMap.Prop(type, 0, 0, 0, 0.0F, variant, 0L, null))) {
						grow(box, q);
					}
				} catch (IndexOutOfBoundsException none) {
					// (It has fewer forms than that.)
					break;
				}
			}

			if (box[0] < box[3]) {
				text.append(String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.2f %.2f %.2f%n", type.id, box[0], box[1], box[2], box[3], box[4], box[5]));
			}
		}

		Files.writeString(Path.of(out), text);
		System.out.println(text.toString().lines().count() + " kinds");
		return 0;
	}

	private static void grow(double[] box, float[] xyz) {
		for (int i = 0; i < xyz.length; i++) {
			box[i % 3] = Math.min(box[i % 3], xyz[i]);
			box[3 + i % 3] = Math.max(box[3 + i % 3], xyz[i]);
		}
	}

	/** A thing where it stands: its corners' points and its bounds. */
	private record There(OsmaraMap.Prop prop, List<float[]> quads, double[] box) {
	}

	private static There there(OsmaraMap.Prop prop) {
		double cos = Math.cos(Math.toRadians(prop.yaw()));
		double sin = Math.sin(Math.toRadians(prop.yaw()));
		List<float[]> quads = new ArrayList<>();
		double[] box = {1e9, 1e9, 1e9, -1e9, -1e9, -1e9};

		for (float[] q : PlanetFloats.local(prop)) {
			float[] turned = new float[12];

			for (int i = 0; i < 12; i += 3) {
				turned[i] = (float) (prop.x() + q[i] * cos - q[i + 2] * sin);
				turned[i + 1] = (float) (prop.y() + q[i + 1]);
				turned[i + 2] = (float) (prop.z() + q[i] * sin + q[i + 2] * cos);
			}

			grow(box, turned);
			quads.add(turned);
		}

		return new There(prop, quads, box);
	}

	static int clash(String out, String[] area) throws IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		double x0 = area.length > 3 ? Double.parseDouble(area[0]) : 0;
		double z0 = area.length > 3 ? Double.parseDouble(area[1]) : 0;
		double x1 = area.length > 3 ? Double.parseDouble(area[2]) : Osmara.SIZE;
		double z1 = area.length > 3 ? Double.parseDouble(area[3]) : Osmara.SIZE;
		List<OsmaraMap.Prop> props = map.allProps().stream().flatMap(List::stream).filter(p -> p.x() >= x0 && p.x() < x1 && p.z() >= z0 && p.z() < z1).toList();
		Map<Long, List<There>> grid = new HashMap<>();
		List<There> mine = new ArrayList<>();

		for (OsmaraMap.Prop prop : props) {
			There there = there(prop);

			if (there.quads.isEmpty()) {
				continue;
			}

			if (TechProps.ours(prop.type().id)) {
				mine.add(there);
			}

			for (int x = (int) Math.floor(there.box[0]) >> 2; x <= (int) Math.floor(there.box[3]) >> 2; x++) {
				for (int z = (int) Math.floor(there.box[2]) >> 2; z <= (int) Math.floor(there.box[5]) >> 2; z++) {
					grid.computeIfAbsent((long) x << 32 | z & 0xFFFFFFFFL, unused -> new ArrayList<>()).add(there);
				}
			}
		}

		Map<String, List<String>> told = new TreeMap<>();

		for (There one : mine) {
			java.util.Set<There> near = new java.util.LinkedHashSet<>();

			for (int x = (int) Math.floor(one.box[0]) >> 2; x <= (int) Math.floor(one.box[3]) >> 2; x++) {
				for (int z = (int) Math.floor(one.box[2]) >> 2; z <= (int) Math.floor(one.box[5]) >> 2; z++) {
					near.addAll(grid.getOrDefault((long) x << 32 | z & 0xFFFFFFFFL, List.of()));
				}
			}

			for (There other : near) {
				if (other == one || TechProps.ours(other.prop.type().id) && System.identityHashCode(other) < System.identityHashCode(one)) {
					continue;
				}

				if (other.prop.x() == one.prop.x() && other.prop.y() == one.prop.y() && other.prop.z() == one.prop.z() && other.prop.type() == one.prop.type()) {
					// (The same one with its light out.)
					continue;
				}

				if (other.prop.x() == one.prop.x() && other.prop.z() == one.prop.z() && (one.prop.type().id + other.prop.type().id).matches("holo_padholo_picture|holo_pictureholo_pad")) {
					// (The rods of a picture's pane stand on the projector.)
					continue;
				}

				int in = Math.max(within(one, other), within(other, one));

				if (in > 0) {
					told.computeIfAbsent(one.prop.type().id + " and " + other.prop.type().id, unused -> new ArrayList<>()).add(String.format(Locale.ROOT, "%d: %s | %s", in, words(one.prop), words(other.prop)));
				}
			}

			int walls = 0;
			String wall = "";

			for (float[] q : one.quads) {
				float[] points = PlanetFloats.points(q, 0.2, 40);

				for (int i = 0; i < points.length; i += 3) {
					int x = (int) Math.floor(points[i]);
					int y = (int) Math.floor(points[i + 1]);
					int z = (int) Math.floor(points[i + 2]);
					BlockState state = map.at(x, y, z);

					if (!state.isAir() && state.isSolidRender()) {
						double deep = Math.min(Math.min(Math.min(points[i] - x, x + 1 - points[i]), Math.min(points[i + 1] - y, y + 1 - points[i + 1])), Math.min(points[i + 2] - z, z + 1 - points[i + 2]));

						if (deep > 0.06) {
							walls++;
							wall = BlockPos.asLong(x, y, z) == 0 ? wall : state.getBlock().getDescriptionId() + " " + x + " " + y + " " + z;
						}
					} else if (!state.isAir() && state.blocksMotion() && !state.is(net.minecraft.world.level.block.Blocks.BARRIER)) {
						for (AABB box : state.getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs()) {
							if (box.inflate(-0.05).contains(points[i] - x, points[i + 1] - y, points[i + 2] - z)) {
								walls++;
								wall = state.getBlock().getDescriptionId() + " " + x + " " + y + " " + z;
								break;
							}
						}
					}
				}
			}

			if (walls > 2) {
				told.computeIfAbsent("WALL " + one.prop.type().id, unused -> new ArrayList<>()).add(walls + ": " + words(one.prop) + " | " + wall);
			}
		}

		StringBuilder text = new StringBuilder();
		told.forEach((what, lines) -> {
			text.append("== ").append(what).append(" (").append(lines.size()).append(")\n");
			lines.stream().sorted().forEach(line -> text.append("   ").append(line).append('\n'));
		});
		Files.writeString(Path.of(out), text);
		System.out.println(mine.size() + " things, " + told.values().stream().mapToInt(List::size).sum() + " in the way of something");
		return 0;
	}

	/**
	 * {@code --inside out.txt [x0 z0 x1 z1]}: every prop that sticks in a wall, a roof or a ceiling, by kind: how deep, how much of what is seen of it, and in what.
	 * (What it stands on does not count: posts and roots go into the ground.) A kind that is always in something was made that way (a bracket, a pipe through a wall).
	 */
	static int inside(String out, String[] area) throws IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		double x0 = area.length > 3 ? Double.parseDouble(area[0]) : 0;
		double z0 = area.length > 3 ? Double.parseDouble(area[1]) : 0;
		double x1 = area.length > 3 ? Double.parseDouble(area[2]) : Osmara.SIZE;
		double z1 = area.length > 3 ? Double.parseDouble(area[3]) : Osmara.SIZE;
		Map<String, Integer> all = new HashMap<>();
		Map<String, List<Sunk>> told = new TreeMap<>();

		for (OsmaraMap.Prop prop : map.allProps().stream().flatMap(List::stream).toList()) {
			if (prop.x() < x0 || prop.x() >= x1 || prop.z() < z0 || prop.z() >= z1 || prop.overlay() != null) {
				continue;
			}

			There there = there(prop);
			all.merge(prop.type().id, 1, Integer::sum);
			int in = 0;
			int of = 0;
			double most = 0.0;
			BlockPos where = null;

			for (float[] q : there.quads) {
				float[] points = PlanetFloats.points(q, 0.12, 60);

				for (int i = 0; i < points.length; i += 3) {
					of++;
					double deep = deep(map, points[i], points[i + 1], points[i + 2], prop.y());

					if (deep > 0.035) {
						in++;

						if (deep > most) {
							most = deep;
							where = BlockPos.containing(points[i], points[i + 1], points[i + 2]);
						}
					}
				}
			}

			if (in > 0 && where != null) {
				told.computeIfAbsent(prop.type().id, unused -> new ArrayList<>()).add(new Sunk((double) in / of, most, words(prop) + " | "
						+ map.at(where.getX(), where.getY(), where.getZ()).getBlock().getDescriptionId().replace("block.minecraft.", "") + " " + where.getX() + " " + where.getY() + " " + where.getZ()));
			}
		}

		StringBuilder text = new StringBuilder();
		told.entrySet().stream().sorted(java.util.Comparator.comparingDouble(e -> (double) e.getValue().size() / all.get(e.getKey()))).forEach(e -> {
			text.append(String.format(Locale.ROOT, "== %s: %d of %d%n", e.getKey(), e.getValue().size(), all.get(e.getKey())));
			e.getValue().stream().sorted(java.util.Comparator.comparingDouble(line -> -line.share)).forEach(line -> text.append(String.format(Locale.ROOT, "   %3.0f%% %.2f  %s%n", line.share * 100.0, line.deep, line.words)));
		});
		Files.writeString(Path.of(out), text);
		System.out.println(told.values().stream().mapToInt(List::size).sum() + " things of " + told.size() + " kinds stick in something");
		return 0;
	}

	/** Grown, strewn, made to go into something, or stretched between two walls: these are left as they are. */
	private static final java.util.regex.Pattern ROOTED = java.util.regex.Pattern.compile("(w_|span_|kelp_(branch|frond|hang|crown)|flats_(slabs|crystals|drip|sluice)|rock|stala|tuft|lichen|drystone"
			+ "|ribs_(bone|skull|rib|vertebra|beast)|wreck_|shells|tree|rubble|truss|track|cove_(film|hang|flow|birds)|bone|shrub|driftwood|salt_|whale_|names_vault|crystal|vines|tamarisk|hull"
			+ "|ship_frame|cairn|polyps|chain|guide_rope|fog_net|mist_(brace|gutter|rope|net|rail|lift_ropes)|lattice|cable|pipe|dusk_(rail|ring|ceiling|needle)|choir_inlay|catwalk|skull|star_stone"
			+ "|nest_big|crab_moult|boat_.*broken|feathers|statue_fallen|engine|mast|rug|grave|door_frame|slip_|gears_wall|keel_block|oq_boom|cove_(false_wall|rags|tally)|holo_anchor|light_clockwork"
			+ "|gauge_|buoy_big|singer|dusk_(mural|waves|curtain|cage_lid)).*");

	/**
	 * {@code --free out.txt left.txt}: moves whatever sticks in a wall out of it, as little as will do ({@code planet/out.txt}); what stands on it goes along. To be run
	 * with {@code -Dsabercraft.unfreed=true -Dsabercraft.unparted=true}. What no small step sets free is told in the second file.
	 */
	static int free(String out, String left) throws IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		Map<Long, List<There>> grid = new HashMap<>();
		List<There> all = new ArrayList<>();
		java.util.Set<There> moved = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

		for (OsmaraMap.Prop prop : map.allProps().stream().flatMap(List::stream).toList()) {
			if (prop.overlay() == null) {
				There there = there(prop);

				if (!there.quads.isEmpty()) {
					all.add(there);
					cells(there).forEach(cell -> grid.computeIfAbsent(cell, unused -> new ArrayList<>()).add(there));
				}
			}
		}

		// How deep a kind is in its wall as a rule.
		Map<String, List<Double>> usual = new HashMap<>();
		Map<There, Double> depths = new java.util.IdentityHashMap<>();
		List<Double> found = all.parallelStream().map(there -> ROOTED.matcher(there.prop.type().id).matches() ? 0.0 : deepest(map, there, 0, 0, 0)).toList();

		for (int i = 0; i < all.size(); i++) {
			depths.put(all.get(i), found.get(i));
			usual.computeIfAbsent(all.get(i).prop.type().id, unused -> new ArrayList<>()).add(found.get(i));
		}

		usual.values().forEach(java.util.Collections::sort);
		List<String> lines = new ArrayList<>();
		List<String> stuck = new ArrayList<>();

		for (There one : all) {
			List<Double> kind = usual.get(one.prop.type().id);
			double rule = kind.size() < 4 ? 0.035 : Math.min(0.2, Math.max(0.035, kind.get(kind.size() / 2) + 0.02));
			double deep = depths.get(one);

			if (deep < Math.max(0.08, rule) || moved.contains(one)) {
				continue;
			}

			java.util.Set<There> near = new java.util.LinkedHashSet<>();

			for (long cell : cells(one)) {
				near.addAll(grid.getOrDefault(cell, List.of()));
			}

			near.remove(one);
			List<There> load = new ArrayList<>();

			for (There other : near) {
				// (Whatever stands on it.)
				if (other.prop.y() > one.prop.y() + 0.2 && other.prop.x() > one.box[0] - 0.02 && other.prop.x() < one.box[3] + 0.02 && other.prop.z() > one.box[2] - 0.02 && other.prop.z() < one.box[5] + 0.02
						&& other.prop.y() < one.box[4] + 0.06 && !ROOTED.matcher(other.prop.type().id).matches() && size(other) < size(one)) {
					load.add(other);
				}
			}

			near.removeAll(load);
			Map<There, Integer> before = new java.util.IdentityHashMap<>();
			near.forEach(other -> before.put(other, Math.max(within(one, other), within(other, one))));
			double[] best = null;

			// (Up to two thirds of a block; out in the open further, and a step up or down with it.)
			for (int r = 1; r <= 60 && best == null; r++) {
				double dy = r <= 13 ? 0.0 : LEVELS[(r - 14) % LEVELS.length];
				int far = r <= 13 ? r : (r - 14) / LEVELS.length * 2 + (dy == 0.0 ? 14 : 0);

				best = java.util.stream.IntStream.range(0, far == 0 ? 1 : 16).parallel().mapToObj(k -> {
					// (Straight away from the wall first.)
					double angle = Math.toRadians((k < 4 ? k * 90.0 : k < 8 ? 45.0 + k * 90.0 : 22.5 + (k - 8) * 45.0));
					double dx = Math.round(Math.cos(angle) * far * 5.0) / 100.0;
					double dz = Math.round(Math.sin(angle) * far * 5.0) / 100.0;

					if (!stands(map, one, dx, dy, dz, dy != 0.0) || deepest(map, one, dx, dy, dz) > rule) {
						return null;
					}

					There then = moved(one, dx, dy, dz);

					for (There other : near) {
						if (Math.max(within(then, other), within(other, then)) > before.get(other) + 1) {
							return null;
						}
					}

					for (There other : load) {
						if (deepest(map, other, dx, dy, dz) > Math.max(0.035, depths.get(other))) {
							return null;
						}
					}

					return new double[] {dx, dy, dz};
				}).filter(java.util.Objects::nonNull).findFirst().orElse(null);
			}

			if (best == null) {
				stuck.add(String.format(Locale.ROOT, "%.2f %s", deep, words(one.prop)));
				continue;
			}

			List<There> group = new ArrayList<>(load);
			group.add(0, one);

			for (There each : group) {
				if (moved.add(each)) {
					lines.add(String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.3f %.3f %.3f", each.prop.type().id, each.prop.x(), each.prop.y(), each.prop.z(), best[0], best[1], best[2]));
					There then = moved(each, best[0], best[1], best[2]);
					each.quads.clear();
					each.quads.addAll(then.quads);
					System.arraycopy(then.box, 0, each.box, 0, 6);
				}
			}
		}

		java.util.Collections.sort(lines);
		java.util.Collections.sort(stuck, java.util.Comparator.comparing(line -> line.substring(line.indexOf(' '))));
		Files.write(Path.of(out), lines);
		Files.write(Path.of(left), stuck);
		System.out.println(lines.size() + " moved, " + stuck.size() + " stay in something");
		return 0;
	}

	private static final double[] LEVELS = {0.0, 0.5, 1.0, -0.5, 0.25, -1.0};

	private static double size(There there) {
		return (there.box[3] - there.box[0]) * (there.box[4] - there.box[1]) * (there.box[5] - there.box[2]);
	}

	private static List<Long> cells(There there) {
		List<Long> cells = new ArrayList<>();

		for (int x = (int) Math.floor(there.box[0] - 0.7) >> 2; x <= (int) Math.floor(there.box[3] + 0.7) >> 2; x++) {
			for (int z = (int) Math.floor(there.box[2] - 0.7) >> 2; z <= (int) Math.floor(there.box[5] + 0.7) >> 2; z++) {
				cells.add((long) x << 32 | z & 0xFFFFFFFFL);
			}
		}

		return cells;
	}

	private static There moved(There one, double dx, double dy, double dz) {
		List<float[]> quads = new ArrayList<>(one.quads.size());

		for (float[] q : one.quads) {
			float[] then = q.clone();

			for (int i = 0; i < 12; i += 3) {
				then[i] += (float) dx;
				then[i + 1] += (float) dy;
				then[i + 2] += (float) dz;
			}

			quads.add(then);
		}

		return new There(one.prop, quads, new double[] {one.box[0] + dx, one.box[1] + dy, one.box[2] + dz, one.box[3] + dx, one.box[4] + dy, one.box[5] + dz});
	}

	private static double deepest(OsmaraMap map, There there, double dx, double dy, double dz) {
		double most = 0.0;

		for (float[] q : there.quads) {
			float[] points = PlanetFloats.points(q, 0.12, 60);

			for (int i = 0; i < points.length; i += 3) {
				most = Math.max(most, deep(map, points[i] + dx, points[i + 1] + dy, points[i + 2] + dz, there.prop.y() + dy));
			}
		}

		return most;
	}

	/** Whether it has as much ground under it there as where it stands now (what hangs has none, and none is asked for). */
	private static boolean stands(OsmaraMap map, There one, double dx, double dy, double dz, boolean firm) {
		int before = 0;
		int then = 0;

		for (float[] q : one.quads) {
			for (int i = 0; i < 12; i += 3) {
				if (q[i + 1] < one.prop.y() + 0.07) {
					before += ground(map, q[i], one.prop.y(), q[i + 2]) ? 1 : 0;
					then += ground(map, q[i] + dx, one.prop.y() + dy, q[i + 2] + dz) ? 1 : 0;
				}
			}
		}

		// (Whatever is lifted has to stand somewhere.)
		return then >= before && (!firm || then > 0);
	}

	private static boolean ground(OsmaraMap map, double x, double y, double z) {
		BlockPos at = BlockPos.containing(x, y - 0.03, z);
		BlockState state = map.at(at.getX(), at.getY(), at.getZ());
		return state.blocksMotion() && state.getShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs().stream()
				.anyMatch(box -> box.inflate(0.001).contains(x - at.getX(), y - 0.03 - at.getY(), z - at.getZ()));
	}

	private record Sunk(double share, double deep, String words) {
	}

	/** How deep a point lies in a block that is not the ground under the thing (0: free). */
	private static double deep(OsmaraMap map, double px, double py, double pz, double foot) {
		int x = (int) Math.floor(px);
		int y = (int) Math.floor(py);
		int z = (int) Math.floor(pz);
		BlockState state = map.at(x, y, z);

		if (state.isAir() || state.is(net.minecraft.world.level.block.Blocks.BARRIER)) {
			return 0.0;
		}

		double most = 0.0;

		for (AABB box : state.getShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs()) {
			double qx = px - x;
			double qy = py - y;
			double qz = pz - z;

			// (A plant; a carpet, planks laid on the floor, snow; and what it stands on.)
			if (!state.blocksMotion() || !box.contains(qx, qy, qz) || box.getYsize() < 0.13 || y + box.maxY <= foot + 0.05) {
				continue;
			}

			double deep = 9.0;
			deep = Math.min(deep, box.minX > 0.001 || open(map, x - 1, y, z) ? qx - box.minX : 1.0);
			deep = Math.min(deep, box.maxX < 0.999 || open(map, x + 1, y, z) ? box.maxX - qx : 1.0);
			deep = Math.min(deep, box.minZ > 0.001 || open(map, x, y, z - 1) ? qz - box.minZ : 1.0);
			deep = Math.min(deep, box.maxZ < 0.999 || open(map, x, y, z + 1) ? box.maxZ - qz : 1.0);
			deep = Math.min(deep, box.minY > 0.001 || open(map, x, y - 1, z) ? qy - box.minY : 1.0);
			deep = Math.min(deep, box.maxY < 0.999 || open(map, x, y + 1, z) ? box.maxY - qy : 1.0);
			most = Math.max(most, deep);
		}

		return most;
	}

	private static boolean open(OsmaraMap map, int x, int y, int z) {
		return !map.at(x, y, z).isSolidRender();
	}

	private static String words(OsmaraMap.Prop p) {
		return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.0f v%d%s", p.type().id, p.x(), p.y(), p.z(), p.yaw(), p.variant(), p.overlay() == null ? "" : " [" + p.overlay() + "]");
	}

	/** How many points of one thing lie in the bounds of a sheet of the other (a finger's breadth thick). */
	private static int within(There one, There other) {
		if (one.box[0] > other.box[3] || one.box[3] < other.box[0] || one.box[1] > other.box[4] || one.box[4] < other.box[1] || one.box[2] > other.box[5] || one.box[5] < other.box[2]) {
			return 0;
		}

		int in = 0;

		for (float[] q : one.quads) {
			double[] flat = {1e9, 1e9, 1e9, -1e9, -1e9, -1e9};
			grow(flat, q);

			if (flat[0] > other.box[3] || flat[3] < other.box[0] || flat[1] > other.box[4] || flat[4] < other.box[1] || flat[2] > other.box[5] || flat[5] < other.box[2]) {
				continue;
			}

			float[] points = PlanetFloats.points(q, 0.1, 30);

			for (int i = 0; i < points.length; i += 3) {
				if (points[i] < other.box[0] || points[i] > other.box[3] || points[i + 1] < other.box[1] || points[i + 1] > other.box[4] || points[i + 2] < other.box[2] || points[i + 2] > other.box[5]) {
					continue;
				}

				for (float[] p : other.quads) {
					if (PlanetFloats.toQuad(points[i], points[i + 1], points[i + 2], p, 0) < 0.012) {
						in++;
						break;
					}
				}
			}
		}

		return in;
	}
}
