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
