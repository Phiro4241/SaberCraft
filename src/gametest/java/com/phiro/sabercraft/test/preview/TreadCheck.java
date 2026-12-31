package com.phiro.sabercraft.test.preview;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import net.minecraft.world.phys.AABB;

import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Development tool, Phase 34 ({@code PlanetPreview --treads out.txt latest.log...}): goes along the ways people went on foot in the plays
 * ({@code TREAD} lines in their logs, see {@code VoyageAudit}) and tells who walked over a sofa, through a table or on a bed.
 */
final class TreadCheck {
	/** What one may step on or brush against. */
	private static final java.util.regex.Pattern FREE = java.util.regex.Pattern.compile(
			"(rug.*|door_cords|toy_boat|candles.*|net_poles|tamarisk|mat.*|tuft.*|crop.*|grass.*|reed.*|kelp.*|turf.*|lichen|papers|oq_papers|chalk.*|puddle.*|door_frame.*|curtain.*|span.*|vines.*|gangway.*|plank.*|mist_plank.*|catwalk.*|stairs.*|ladder.*|rope_ladder.*|salt_plant.*|shells|feathers|cable.*|track_.*|wreck_.*)");

	private TreadCheck() {
	}

	private record Tread(String who, double x, double y, double z, Set<String> shown) {
	}

	static int run(String out, String[] logs) throws IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		Map<String, Tread> all = new java.util.LinkedHashMap<>();

		for (String log : logs) {
			for (String line : Files.readAllLines(Path.of(log), java.nio.charset.StandardCharsets.UTF_8)) {
				int at = line.indexOf("TREAD ");

				if (at >= 0) {
					String[] n = line.substring(at + 6).split(" ");
					Set<String> shown = n.length > 4 ? new HashSet<>(List.of(n[4].split(","))) : Set.of();
					all.putIfAbsent(n[0] + " " + n[1] + " " + n[2] + " " + n[3], new Tread(n[0], Double.parseDouble(n[1]), Double.parseDouble(n[2]), Double.parseDouble(n[3]), shown));
				}
			}
		}

		Map<String, List<String>> told = new TreeMap<>();
		List<Map.Entry<Tread, String>> found = all.values().parallelStream().map(t -> Map.entry(t, look(map, t))).filter(e -> !e.getValue().isEmpty()).toList();

		for (Map.Entry<Tread, String> e : found) {
			Tread t = e.getKey();
			String[] what = e.getValue().split("\\|");
			told.computeIfAbsent(t.who + " " + what[0], k -> new ArrayList<>()).add(String.format(Locale.ROOT, "%.2f %.2f %.2f %s", t.x, t.y, t.z, what[1]));
		}

		List<String> lines = new ArrayList<>();
		told.entrySet().stream().sorted(java.util.Comparator.comparingInt(e -> -e.getValue().size())).forEach(e -> {
			lines.add(e.getKey() + " (" + e.getValue().size() + ")");
			e.getValue().stream().limit(6).forEach(l -> lines.add("     " + l));
		});
		Files.write(Path.of(out), lines);
		System.out.println("TREADS: " + all.size() + " places, " + found.size() + " of them on or in something, " + told.size() + " cases");
		return 0;
	}

	/** Things that ought to be solid and are not: one walks right through them ({@code --hollow out.txt}). */
	static int hollow(String out) throws IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		List<String> lines = new ArrayList<>();
		net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();

		for (List<OsmaraMap.Prop> props : map.allProps()) {
			for (OsmaraMap.Prop prop : props) {
				Set<String> shown = prop.overlay() == null ? Set.of() : Set.of(prop.overlay());
				double all = 0.0;
				double missing = 0.0;
				Set<String> states = new java.util.TreeSet<>();

				for (AABB box : prop.type().solid(prop)) {
					for (double x = box.minX + 0.05; x < box.maxX; x += 0.2) {
						for (double y = box.minY + 0.05; y < box.maxY; y += 0.25) {
							for (double z = box.minZ + 0.05; z < box.maxZ; z += 0.2) {
								int cx = (int) Math.floor(x);
								int cy = (int) Math.floor(y);
								int cz = (int) Math.floor(z);
								boolean held = false;

								net.minecraft.world.phys.shapes.VoxelShape own = map.shape(cx, cy, cz, shown);

								for (AABB part : (own != null ? own : com.phiro.sabercraft.voyage.Ways.solid(map, shown, map.at(cx, cy, cz), cx, cy, cz, pos)).toAabbs()) {
									held |= part.move(cx, cy, cz).inflate(0.02).contains(x, y, z);
								}

								all++;
								missing += held ? 0 : 1;

								if (!held) {
									states.add(map.at(cx, cy, cz).toString().replaceAll("Block.minecraft:(\\w+).*", "$1"));
								}
							}
						}
					}
				}

				if (missing > 1 && missing / all > 0.34) {
					lines.add(String.format(Locale.ROOT, "%s %.2f %.2f %.2f yaw %.0f %s missing %.0f of %.0f %s", prop.type().id, prop.x(), prop.y(), prop.z(), prop.yaw(), prop.overlay(), missing, all, states));
				}
			}
		}

		lines.sort(null);
		Files.write(Path.of(out), lines);
		System.out.println("HOLLOW: " + lines.size());
		return 0;
	}

	/**
	 * Whether one still gets past whatever was moved out of a wall ({@code planet/out.txt}, the first file): from all sides of each of them to all the others, a line for each way
	 * and how long it is. Run once with {@code -Dsabercraft.unfreed=true} and once without, and compared: a way that is gone or much longer now is blocked.
	 */
	static int past(String list, String out) throws java.io.IOException {
		OsmaraMap.get().buildAll();
		List<String> all = java.nio.file.Files.readAllLines(java.nio.file.Path.of(list));
		com.phiro.sabercraft.voyage.Ways ways = com.phiro.sabercraft.voyage.Ways.over(Set.of());
		List<String> lines = new java.util.ArrayList<>();

		for (String line : all) {
			String[] words = line.split(" ");
			double x = Double.parseDouble(words[1]);
			double y = Double.parseDouble(words[2]);
			double z = Double.parseDouble(words[3]);
			List<net.minecraft.world.phys.Vec3> round = new java.util.ArrayList<>();

			for (int i = 0; i < 16; i++) {
				double far = i % 2 == 0 ? 3.0 : 5.0;
				double px = Math.floor(x + Math.sin(i * Math.PI / 8.0) * far) + 0.5;
				double pz = Math.floor(z + Math.cos(i * Math.PI / 8.0) * far) + 0.5;
				double floor = ways.floor(px, y, pz, 1.6);
				round.add(Double.isNaN(floor) ? null : new net.minecraft.world.phys.Vec3(px, floor, pz));
			}

			for (int i = 0; i < round.size(); i++) {
				for (int k = i + 1; k < round.size(); k++) {
					if (round.get(i) != null && round.get(k) != null) {
						List<net.minecraft.world.phys.Vec3> way = ways.find(round.get(i), round.get(k), 4000);
						double length = 0.0;
						net.minecraft.world.phys.Vec3 before = round.get(i);

						for (net.minecraft.world.phys.Vec3 at : way == null ? List.<net.minecraft.world.phys.Vec3>of() : way) {
							length += at.distanceTo(before);
							before = at;
						}

						lines.add(String.format(Locale.ROOT, "%s %s %s %s | %.1f,%.2f,%.1f %.1f,%.2f,%.1f | %.0f", words[0], words[1], words[2], words[3], round.get(i).x, round.get(i).y, round.get(i).z,
								round.get(k).x, round.get(k).y, round.get(k).z, way == null ? -1.0 : length));
					}
				}
			}
		}

		java.nio.file.Files.write(java.nio.file.Path.of(out), lines);
		return 0;
	}

	/** Many ways at once, a line each ({@code name x,y,z x,y,z overlay,overlay}): how long they are, or that there is none. */
	static int ways(String file) throws java.io.IOException {
		OsmaraMap.get().buildAll();
		int none = 0;

		for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of(file))) {
			String[] part = line.trim().split("\\s+");

			if (part.length < 4) {
				continue;
			}

			com.phiro.sabercraft.voyage.Ways ways = com.phiro.sabercraft.voyage.Ways.over(part[3].equals("-") ? Set.of() : new HashSet<>(List.of(part[3].split(","))));
			net.minecraft.world.phys.Vec3 before = point(part[1]);
			List<net.minecraft.world.phys.Vec3> way = ways.find(before, point(part[2]), 600000);
			double length = 0.0;
			StringBuilder up = new StringBuilder();

			for (net.minecraft.world.phys.Vec3 at : way == null ? List.<net.minecraft.world.phys.Vec3>of() : way) {
				length += at.distanceTo(before);

				// (Where one has to jump, or to get over something.)
				if (at.y - before.y > 0.62 || ways.thing((int) Math.floor(at.x), at.y, (int) Math.floor(at.z))) {
					up.append(String.format(Locale.ROOT, " %.1f,%.1f,%.1f", at.x, at.y, at.z));
				}

				before = at;
			}

			none += way == null ? 1 : 0;
			System.out.println("WAY " + part[0] + ": " + (way == null ? "NONE" : String.format(Locale.ROOT, "%.0f blocks", length)) + (up.isEmpty() ? "" : ", over" + up));
		}

		return none;
	}

	/** One way as people take it ({@code x,y,z x,y,z overlay,overlay}, "-": none), and what lies on it. */
	static int way(String from, String to, String overlays) {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		Set<String> shown = overlays.equals("-") ? Set.of() : new HashSet<>(List.of(overlays.split(",")));
		net.minecraft.world.phys.Vec3 at = point(from);
		com.phiro.sabercraft.voyage.Ways ways = com.phiro.sabercraft.voyage.Ways.over(shown);
		List<net.minecraft.world.phys.Vec3> way = ways.find(at, point(to), 20000);
		net.minecraft.world.phys.Vec3 end = point(to);

		for (int z = (int) Math.floor(at.z) - 4; z <= Math.floor(at.z) + 4; z++) {
			for (int x = (int) Math.floor(at.x) - 4; x <= Math.floor(at.x) + 4; x++) {
				for (int y = (int) Math.floor(at.y) - 1; y <= at.y + 1; y++) {
					for (OsmaraMap.Prop prop : map.props(x, y, z)) {
						if (prop.overlay() == null || shown.contains(prop.overlay())) {
							System.out.println(String.format(Locale.ROOT, "     %s %.2f %.2f %.2f yaw %.0f %s %s", prop.type().id, prop.x(), prop.y(), prop.z(), prop.yaw(), prop.overlay(), prop.type().solid(prop)));
						}
					}
				}
			}
		}

		for (int z = (int) Math.floor(Math.min(at.z, end.z)) - 3; z <= Math.max(at.z, end.z) + 3 && Math.abs(at.z - end.z) < 40.0; z++) {
			StringBuilder row = new StringBuilder(String.format(Locale.ROOT, "   z %d x %d ", z, (int) Math.floor(Math.min(at.x, end.x)) - 3));

			for (int x = (int) Math.floor(Math.min(at.x, end.x)) - 3; x <= Math.max(at.x, end.x) + 3; x++) {
				row.append(ways.sign(x, at.y, z));
			}

			System.out.println(row);
		}

		System.out.println("WAY " + from + " -> " + to + (way == null ? ": none" : ""));

		for (net.minecraft.world.phys.Vec3 next : way == null ? List.<net.minecraft.world.phys.Vec3>of() : way) {
			int steps = Math.max(1, (int) Math.ceil(at.distanceTo(next) * 5.0));
			Set<String> on = new java.util.LinkedHashSet<>();

			for (int i = 0; i <= steps; i++) {
				net.minecraft.world.phys.Vec3 p = at.lerp(next, (double) i / steps);
				String what = look(map, new Tread("way", p.x, p.y, p.z, shown));

				if (!what.isEmpty()) {
					on.add(what);
				}
			}

			System.out.printf(Locale.ROOT, "   %.2f %.2f %.2f  %s%n", next.x, next.y, next.z, on);
			at = next;
		}

		return 0;
	}

	private static net.minecraft.world.phys.Vec3 point(String text) {
		String[] n = text.split(",");
		return new net.minecraft.world.phys.Vec3(Double.parseDouble(n[0]), Double.parseDouble(n[1]), Double.parseDouble(n[2]));
	}

	private static String look(OsmaraMap map, Tread t) {
		Map<String, Double> deep = new HashMap<>();

		for (int x = (int) Math.floor(t.x) - 3; x <= t.x + 3; x++) {
			for (int z = (int) Math.floor(t.z) - 3; z <= t.z + 3; z++) {
				for (int y = (int) Math.floor(t.y) - 2; y <= t.y + 3; y++) {
					for (OsmaraMap.Prop prop : map.props(x, y, z)) {
						if (prop.overlay() != null && !t.shown.contains(prop.overlay()) || FREE.matcher(prop.type().id).matches()) {
							continue;
						}

						float[] points = SeatCheck.surface(prop);
						int in = 0;
						int under = 0;

						for (int p = 0; p < points.length; p += 3) {
							double dx = points[p] - t.x;
							double dz = points[p + 2] - t.z;
							double dy = points[p + 1] - t.y;

							if (dx * dx + dz * dz < 0.0225 && dy > 0.2 && dy < 1.5) {
								in++;
							} else if (dx * dx + dz * dz < 0.0225 && dy > -0.12 && dy < 0.06) {
								under++;
							}
						}

						if (in > 3) {
							deep.merge("through " + prop.type().id + "|" + String.format(Locale.ROOT, "thing at %.2f %.2f %.2f yaw %.0f%s", prop.x(), prop.y(), prop.z(), prop.yaw(), firm(prop, t)), (double) in, Double::sum);
						} else if (under > 3 && over(map, t) > 0.28) {
							deep.merge("over " + prop.type().id + "|" + String.format(Locale.ROOT, "thing at %.2f %.2f %.2f yaw %.0f%s", prop.x(), prop.y(), prop.z(), prop.yaw(), firm(prop, t)), (double) under, Double::sum);
						}
					}
				}
			}
		}

		return deep.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("");
	}

	/** SOFT: nothing of it is solid. HARD: the one who goes there is in the midst of what is. Else it is only drawn wider than it is. */
	private static String firm(OsmaraMap.Prop prop, Tread t) {
		List<net.minecraft.world.phys.AABB> boxes = prop.type().solid(prop);
		net.minecraft.world.phys.AABB body = new net.minecraft.world.phys.AABB(t.x - 0.1, t.y + 0.3, t.z - 0.1, t.x + 0.1, t.y + 1.5, t.z + 0.1);
		return boxes.isEmpty() ? " SOFT" : boxes.stream().anyMatch(body::intersects) ? " HARD" : "";
	}

	/** How high over the next block below. */
	private static double over(OsmaraMap map, Tread t) {
		int x = (int) Math.floor(t.x);
		int z = (int) Math.floor(t.z);

		for (int y = (int) Math.floor(t.y + 0.1); y > t.y - 3; y--) {
			net.minecraft.world.level.block.state.BlockState state = map.at(x, y, z);

			if (state.isAir() || state.is(net.minecraft.world.level.block.Blocks.BARRIER) || com.phiro.sabercraft.planet.OsmaraBlocks.anchor(state)) {
				continue;
			}

			double top = -1.0;

			for (AABB box : state.getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO).toAabbs()) {
				top = Math.max(top, box.maxY);
			}

			if (top >= 0.0) {
				return t.y - y - top;
			}
		}

		return 3.0;
	}
}
