package com.phiro.sabercraft.test.preview;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.folk.ActPlaces;

/**
 * Development tool, Phase 34: whether what people pull at, push or work on is there. For every act of the days and rounds that
 * needs something in front of the hands it looks what is within their reach; who hauls, hoists or rings needs the other end of a rope
 * (a mark {@code rope.*}) or room on the floor for the load at the end of theirs.
 */
final class WorkCheck {
	/** By act: how far ahead (from, to) and how high (from, to) the hands work. */
	private static final Map<String, double[]> REACH = Map.of("hammer", new double[] {0.2, 0.95, 0.5, 1.25}, "repair", new double[] {0.25, 1.0, 0.6, 1.7}, "weld", new double[] {0.2, 0.95, 0.5, 1.4},
			"type", new double[] {0.15, 0.95, 0.6, 1.5}, "cook", new double[] {0.15, 0.95, 0.5, 1.4}, "push", new double[] {0.3, 1.0, 0.6, 1.7}, "knock", new double[] {0.25, 1.1, 0.9, 1.9},
			"touch", new double[] {0.2, 1.1, 0.6, 1.9}, "paint", new double[] {0.2, 1.1, 0.6, 1.9}, "open", new double[] {0.2, 1.1, 0.5, 1.9});
	private static final Map<String, List<float[]>> MESHES = new HashMap<>();

	private WorkCheck() {
	}

	static int run(String out) throws IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		List<String> good = new ArrayList<>();
		List<String> bad = new ArrayList<>();

		for (ActPlaces.Row row : ActPlaces.all()) {
			boolean rope = List.of("haul", "hoist", "ring").contains(row.act());

			if (!rope && !REACH.containsKey(row.act()) || !Where.PLANET.equals(row.where().place())) {
				continue;
			}

			String name = String.format(Locale.ROOT, "%-14s %-10s %-34s %.1f %.1f %.1f yaw %.0f", row.who(), (row.walking() ? "~" : "") + row.act() + (row.held().isEmpty() ? "" : ":" + row.held()), row.place(), row.where().at().x,
					row.where().at().y, row.where().at().z, row.where().yaw());

			if (row.walking()) {
				(row.act().equals("push") && !row.held().equals("cart") ? bad : good).add(name + "   goes along with it");
				continue;
			}

			if (rope) {
				String end = rope(map, row);
				(end.startsWith("!") ? bad : good).add(name + "   " + end);
				continue;
			}

			TreeSet<String> there = things(map, row.where(), REACH.get(row.act()), row.pose());
			(there.isEmpty() ? bad : good).add(name + "   " + (there.isEmpty() ? "! nothing there; " + next(map, row, REACH.get(row.act())) : String.join(", ", there)));
		}

		List<String> all = new ArrayList<>();
		all.add("== nothing there (" + bad.size() + ")");
		all.addAll(bad);
		all.add("== there (" + good.size() + ")");
		all.addAll(good);
		Files.write(Path.of(out), all);
		bad.forEach(System.out::println);
		System.out.println(bad.size() + " acts with nothing to work on, " + good.size() + " with something");
		return bad.isEmpty() ? 0 : 1;
	}

	/** What comes first a little farther ahead or to the sides, to know where to stand instead. */
	private static String next(OsmaraMap map, ActPlaces.Row row, double[] reach) {
		Where w = row.where();
		List<String> near = new ArrayList<>();

		for (int turn : new int[] {0, 90, -90, 180}) {
			for (double more = 0.0; more < 2.4; more += 0.15) {
				Where there = new Where(w.place(), w.at(), w.yaw() + turn);
				double[] farther = {reach[0] + more, reach[1] + more, reach[2], reach[3]};
				TreeSet<String> things = things(map, there, farther, row.pose());

				if (!things.isEmpty()) {
					near.add(String.format(Locale.ROOT, "%s %.2f: %s", turn == 0 ? "ahead" : turn == 90 ? "right" : turn == -90 ? "left" : "behind", more, String.join("+", things)));
					break;
				}
			}
		}

		return String.join("; ", near);
	}

	/** The other end of the rope: a mark ahead of or over whoever pulls; else the load on the floor before them. */
	private static String rope(OsmaraMap map, ActPlaces.Row row) {
		Where w = row.where();

		for (OsmaraMap.Mark mark : map.marks("rope.")) {
			double dx = mark.x() - w.at().x;
			double dz = mark.z() - w.at().z;
			double far = Math.hypot(dx, dz);
			double turned = net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(Math.atan2(-dx, dz)) - w.yaw());

			if (far < 14.0 && mark.y() > w.at().y - 6.0 && mark.y() < w.at().y + 24.0 && (far < 0.8 || Math.abs(turned) < 70.0)) {
				return mark.name();
			}
		}

		if (!row.act().equals("haul")) {
			return "! no rope there";
		}

		// (The load is 1.45 to 2.3 blocks ahead, as wide as two feet.)
		double sin = -Math.sin(Math.toRadians(w.yaw()));
		double cos = Math.cos(Math.toRadians(w.yaw()));

		for (double f = 0.9; f <= 2.3; f += 0.2) {
			for (double s = -0.4; s <= 0.41; s += 0.4) {
				double x = w.at().x + sin * f + cos * s;
				double z = w.at().z + cos * f - sin * s;

				if (!solid(map, new AABB(x - 0.05, w.at().y + 0.2, z - 0.05, x + 0.05, w.at().y + 1.0, z + 0.05)).isEmpty()) {
					return String.format(Locale.ROOT, "! no room for the load: %s is %.1f ahead", solid(map, new AABB(x - 0.05, w.at().y + 0.2, z - 0.05, x + 0.05, w.at().y + 1.0, z + 0.05)).first(), f);
				}

				if (solid(map, new AABB(x - 0.05, w.at().y - 0.2, z - 0.05, x + 0.05, w.at().y + 0.1, z + 0.05)).isEmpty()) {
					return String.format(Locale.ROOT, "! no floor for the load %.1f ahead", f);
				}
			}
		}

		return "a load on the floor";
	}

	/** Names of what is solid in a box. */
	private static TreeSet<String> solid(OsmaraMap map, AABB box) {
		TreeSet<String> names = new TreeSet<>();

		for (int x = (int) Math.floor(box.minX) - 1; x <= box.maxX + 1; x++) {
			for (int y = (int) Math.floor(box.minY) - 1; y <= box.maxY; y++) {
				for (int z = (int) Math.floor(box.minZ) - 1; z <= box.maxZ + 1; z++) {
					BlockState state = map.at(x, y, z);

					if (state.isAir()) {
						continue;
					}

					VoxelShape said = map.shape(x, y, z);
					boolean prop = said != null && (state.is(Blocks.BARRIER) || OsmaraBlocks.anchor(state) || state.is(Blocks.SNOW));

					for (AABB part : (prop ? said : state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)).toAabbs()) {
						if (part.move(x, y, z).intersects(box)) {
							names.add(prop ? "a prop" : BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath());
						}
					}
				}
			}
		}

		return names;
	}

	/** What is before somebody, within reach of the hands: blocks, and props by their surfaces. */
	private static TreeSet<String> things(OsmaraMap map, Where w, double[] reach, Actor.Pose pose) {
		TreeSet<String> names = new TreeSet<>();
		double sin = -Math.sin(Math.toRadians(w.yaw()));
		double cos = Math.cos(Math.toRadians(w.yaw()));
		double low = pose == Actor.Pose.SIT ? 0.1 : pose == Actor.Pose.STAND ? 0.0 : -0.4;

		for (double f = reach[0]; f <= reach[1] + 0.01; f += 0.15) {
			for (double s = -0.3; s <= 0.31; s += 0.15) {
				double x = w.at().x + sin * f + cos * s;
				double z = w.at().z + cos * f - sin * s;
				names.addAll(solid(map, new AABB(x - 0.04, w.at().y + reach[2] + low, z - 0.04, x + 0.04, w.at().y + reach[3] + low, z + 0.04)));
			}
		}

		for (int x = (int) Math.floor(w.at().x) - 3; x <= w.at().x + 3; x++) {
			for (int z = (int) Math.floor(w.at().z) - 3; z <= w.at().z + 3; z++) {
				for (int y = (int) Math.floor(w.at().y) - 2; y <= w.at().y + 3; y++) {
					for (OsmaraMap.Prop prop : map.props(x, y, z)) {
						if (prop.overlay() == null && touches(prop, w, sin, cos, reach, low)) {
							names.add(prop.type().id);
						}
					}
				}
			}
		}

		return names;
	}

	private static boolean touches(OsmaraMap.Prop prop, Where w, double sin, double cos, double[] reach, double low) {
		for (float[] p : points(prop)) {
			double dx = p[0] - w.at().x;
			double dy = p[1] - w.at().y - low;
			double dz = p[2] - w.at().z;
			double ahead = dx * sin + dz * cos;
			double side = dx * cos - dz * sin;

			if (ahead >= reach[0] && ahead <= reach[1] && Math.abs(side) <= 0.4 && dy >= reach[2] && dy <= reach[3]) {
				return true;
			}
		}

		return false;
	}

	/** Points on the surfaces of a prop, close enough to each other for a hand. */
	private static List<float[]> points(OsmaraMap.Prop prop) {
		return MESHES.computeIfAbsent(prop.type().id + " " + prop.x() + " " + prop.y() + " " + prop.z(), key -> {
			List<float[]> points = new ArrayList<>();
			PropModels.Model model = PropModels.of(prop.type().id);

			if (model == null) {
				return points;
			}

			List<BlockQuads.Quad> quads = new ArrayList<>();
			model.draw(new MeshBuilder(PlanetPreview.sink(quads, prop.x(), prop.y(), prop.z(), prop.yaw())), prop.variant());

			for (BlockQuads.Quad q : quads) {
				for (float u = 0.0F; u <= 1.0F; u += 0.25F) {
					for (float v = 0.0F; v <= 1.0F; v += 0.25F) {
						float[] p = new float[3];

						for (int i = 0; i < 3; i++) {
							p[i] = (q.xyz[i] * (1 - u) + q.xyz[i + 3] * u) * (1 - v) + (q.xyz[i + 9] * (1 - u) + q.xyz[i + 6] * u) * v;
						}

						points.add(p);
					}
				}
			}

			return points;
		});
	}
}
