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

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.client.voyage.OfflineActor;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Development tool, Phase 34: whether a craft (a lift, a ship, a crate) that stands still somewhere has surfaces in one plane with
 * the blocks or the props around it, seen from the same side: such surfaces flicker. It reads the places from a file, one a line:
 *
 * <pre>
 * name look x y z yaw [state] [overlay,-prop,...]      (map coordinates; # are remarks; -prop: things of that kind are away then)
 * </pre>
 *
 * Every craft that rested during a play is told in its log as such a line ({@code STOP ...}, see VoyageAudit).
 */
final class CraftPlanes {
	/** So near to each other (blocks) two surfaces cannot be told apart from some distance. */
	private static final double NEAR = 0.004;
	/** Less than this in common is not seen (square blocks). */
	private static final double LEAST = 0.004;
	private static final Map<String, List<Face>> PROPS = new HashMap<>();

	private CraftPlanes() {
	}

	/** A flat piece at right angles to an axis; side: 1 or -1, the way it looks; the corners in the other two axes, one after the other. */
	private record Face(int axis, int side, double at, double[] a, double[] b, String of) {
	}

	private record Stop(String name, String look, double x, double y, double z, float yaw, int state, List<String> overlays) {
	}

	static int run(BlockQuads quads, String out, String file) throws IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		List<String> told = new ArrayList<>();
		int stops = 0;

		for (String line : Files.readAllLines(Path.of(file))) {
			String text = line.contains("#") ? line.substring(0, line.indexOf('#')).strip() : line.strip();

			if (text.isEmpty()) {
				continue;
			}

			String[] f = text.split("\\s+");
			Stop stop = new Stop(f[0], f[1], Double.parseDouble(f[2]), Double.parseDouble(f[3]), Double.parseDouble(f[4]), Float.parseFloat(f[5]), f.length > 6 ? Integer.parseInt(f[6]) : 0,
					f.length > 7 ? List.of(f[7].split(",")) : List.of());
			stops++;
			look(map, quads, stop, told);
		}

		Files.write(Path.of(out), told);

		for (String line : told) {
			System.out.println(line);
		}

		System.out.println(told.size() + " surfaces in one plane with something else, " + stops + " places");
		return told.isEmpty() ? 0 : 1;
	}

	private static void look(OsmaraMap map, BlockQuads quads, Stop stop, List<String> told) {
		List<Face> craft = craft(stop);
		double[] box = {1.0E9, 1.0E9, 1.0E9, -1.0E9, -1.0E9, -1.0E9};

		for (Face face : craft) {
			int u = face.axis == 0 ? 1 : 0;
			int v = face.axis == 2 ? 1 : 2;
			box[face.axis] = Math.min(box[face.axis], face.at);
			box[face.axis + 3] = Math.max(box[face.axis + 3], face.at);

			for (int i = 0; i < face.a.length; i++) {
				box[u] = Math.min(box[u], face.a[i]);
				box[u + 3] = Math.max(box[u + 3], face.a[i]);
				box[v] = Math.min(box[v], face.b[i]);
				box[v + 3] = Math.max(box[v + 3], face.b[i]);
			}
		}

		// By axis, side and height (in steps of a hundredth), so that only a few have to be compared.
		Map<Long, List<Face>> around = new HashMap<>();

		for (int x = (int) Math.floor(box[0]) - 1; x <= box[3] + 1; x++) {
			for (int z = (int) Math.floor(box[2]) - 1; z <= box[5] + 1; z++) {
				for (int y = (int) Math.floor(box[1]) - 1; y <= box[4] + 1; y++) {
					blocks(map, quads, x, y, z, around);
				}
			}
		}

		for (int x = (int) Math.floor(box[0]) - 3; x <= box[3] + 3; x++) {
			for (int z = (int) Math.floor(box[2]) - 3; z <= box[5] + 3; z++) {
				for (int y = (int) Math.floor(box[1]) - 3; y <= box[4] + 3; y++) {
					for (OsmaraMap.Prop prop : map.props(x, y, z)) {
						if ((prop.overlay() == null || stop.overlays.contains(prop.overlay())) && !stop.overlays.contains("-" + prop.type().id)) {
							for (Face face : prop(prop)) {
								around.computeIfAbsent(key(face.axis, face.side, face.at), k -> new ArrayList<>()).add(face);
							}
						}
					}
				}
			}
		}

		Map<String, double[]> found = new TreeMap<>();

		for (Face mine : craft) {
			for (int step = -1; step <= 1; step++) {
				for (Face other : around.getOrDefault(key(mine.axis, mine.side, mine.at + step * 0.01), List.of())) {
					if (Math.abs(other.at - mine.at) >= NEAR) {
						continue;
					}

					double[] common = common(mine, other);

					if (common[0] < LEAST || buried(map, mine, common)) {
						continue;
					}

					String name = String.format(Locale.ROOT, "%s of the %s at %s %.3f and %s", new String[] {"side (x)", "top or bottom", "side (z)"}[mine.axis], stop.look, new String[] {"x", "y", "z"}[mine.axis], mine.at,
							other.of);
					double[] sum = found.computeIfAbsent(name, k -> new double[] {0.0, common[1], common[2]});
					sum[0] += common[0];
				}
			}
		}

		found.forEach((name, sum) -> told.add(String.format(Locale.ROOT, "FLICKER %s: %s, %.2f square blocks, near %.2f/%.2f", stop.name, name, sum[0], sum[1], sum[2])));
	}

	private static long key(int axis, int side, double at) {
		return (Math.round(at * 100.0) * 8 + axis * 2L + (side > 0 ? 1 : 0));
	}

	/** Whether something solid lies right on both of them there: then neither is seen. */
	private static boolean buried(OsmaraMap map, Face face, double[] common) {
		double out = face.at + face.side * 0.03;
		double x = face.axis == 0 ? out : common[1];
		double y = face.axis == 1 ? out : face.axis == 0 ? common[1] : common[2];
		double z = face.axis == 2 ? out : common[2];
		BlockState state = map.at((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
		return state.isSolidRender();
	}

	// --- What they consist of ------------------------------------------------------------------------------------------

	private static List<Face> craft(Stop stop) {
		OfflineActor actor = new OfflineActor(stop.look, 7, 100.0F);
		actor.state = stop.state;
		actor.yaw = stop.yaw;
		actor.head = stop.yaw;
		MeshBuilder none = new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
		});

		for (int i = 0; i < 80; i++) {
			actor.frame(1.0F / 20.0F);
			actor.draw(none, 2, Vec3.ZERO);
		}

		actor.view.x = stop.x;
		actor.view.y = stop.y;
		actor.view.z = stop.z;
		List<Face> faces = new ArrayList<>();
		// (Small numbers: at 8000 blocks a float is too coarse to compare thousandths.)
		actor.draw(new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
			if (layer != MeshBuilder.Layer.SOLID) {
				return;
			}

			double[][] at = new double[4][];

			for (int i = 0; i < 4; i++) {
				at[i] = new double[] {p[i * 5], p[i * 5 + 1], p[i * 5 + 2]};
			}

			face(faces, at, stop.look);
		}), 2, new Vec3(stop.x, stop.y + 1.0, stop.z + 4.0));
		return faces;
	}

	private static List<Face> prop(OsmaraMap.Prop prop) {
		return PROPS.computeIfAbsent(prop.type().id + " " + prop.x() + " " + prop.y() + " " + prop.z(), key -> {
			PropModels.Model model = PropModels.of(prop.type().id);
			List<Face> faces = new ArrayList<>();

			if (model != null) {
				List<BlockQuads.Quad> list = new ArrayList<>();
				model.draw(new MeshBuilder(PlanetPreview.sink(list, prop.x(), prop.y(), prop.z(), prop.yaw())), prop.variant());
				String name = String.format(Locale.ROOT, "the prop %s at %.2f %.2f %.2f", prop.type().id, prop.x(), prop.y(), prop.z());

				for (BlockQuads.Quad q : list) {
					double[][] at = new double[4][];

					for (int i = 0; i < 4; i++) {
						at[i] = new double[] {q.xyz[i * 3], q.xyz[i * 3 + 1], q.xyz[i * 3 + 2]};
					}

					face(faces, at, name);
				}
			}

			return faces;
		});
	}

	private static void blocks(OsmaraMap map, BlockQuads quads, int x, int y, int z, Map<Long, List<Face>> into) {
		BlockState state = map.at(x, y, z);

		if (state.isAir() || OsmaraBlocks.anchor(state) || state.is(Blocks.BARRIER) || state.is(Blocks.LIGHT) || state.is(Blocks.WATER)) {
			return;
		}

		List<BlockQuads.Quad> list = quads.of(state).getFirst();

		if (state.is(Blocks.SNOW)) {
			OsmaraBlocks.Cube below = OsmaraBlocks.cubeOf(map.at(x, y - 1, z));

			if (below != null) {
				list = quads.layer(below, state.getValue(net.minecraft.world.level.block.SnowLayerBlock.LAYERS) / 8.0F);
			}
		}

		List<Face> faces = new ArrayList<>();
		String name = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath() + " blocks";

		for (BlockQuads.Quad q : list) {
			if (q.cull != null && map.at(x + q.cull.getStepX(), y + q.cull.getStepY(), z + q.cull.getStepZ()).isSolidRender()) {
				continue;
			}

			double[][] at = new double[4][];

			for (int i = 0; i < 4; i++) {
				at[i] = new double[] {x + q.xyz[i * 3], y + q.xyz[i * 3 + 1], z + q.xyz[i * 3 + 2]};
			}

			face(faces, at, name);
		}

		for (Face face : faces) {
			into.computeIfAbsent(key(face.axis, face.side, face.at), k -> new ArrayList<>()).add(face);
		}
	}

	/** Notes a quad if it lies at right angles to an axis. */
	private static void face(List<Face> into, double[][] at, String of) {
		for (int axis = 0; axis < 3; axis++) {
			double low = Math.min(Math.min(at[0][axis], at[1][axis]), Math.min(at[2][axis], at[3][axis]));
			double high = Math.max(Math.max(at[0][axis], at[1][axis]), Math.max(at[2][axis], at[3][axis]));

			if (high - low > 0.0015) {
				continue;
			}

			int u = axis == 0 ? 1 : 0;
			int v = axis == 2 ? 1 : 2;
			double[] a = new double[4];
			double[] b = new double[4];
			double turned = 0.0;

			for (int i = 0; i < 4; i++) {
				a[i] = at[i][u];
				b[i] = at[i][v];
			}

			for (int i = 0; i < 4; i++) {
				turned += a[i] * b[(i + 1) % 4] - a[(i + 1) % 4] * b[i];
			}

			if (Math.abs(turned) < 1.0E-5) {
				return;
			}

			// (Counterclockwise in y/z and x/y is seen from +x and +z, in x/z from below.)
			int side = turned > 0.0 == (axis != 1) ? 1 : -1;

			if (turned < 0.0) {
				for (int i = 0; i < 2; i++) {
					double c = a[i];
					a[i] = a[3 - i];
					a[3 - i] = c;
					c = b[i];
					b[i] = b[3 - i];
					b[3 - i] = c;
				}
			}

			into.add(new Face(axis, side, (low + high) / 2.0, a, b, of));
			return;
		}
	}

	/** What two of them have in common: how much, and the middle of it. */
	private static double[] common(Face one, Face other) {
		List<double[]> left = new ArrayList<>();

		for (int i = 0; i < 4; i++) {
			left.add(new double[] {one.a[i], one.b[i]});
		}

		for (int i = 0; i < 4 && !left.isEmpty(); i++) {
			double ax = other.a[i];
			double ay = other.b[i];
			double bx = other.a[(i + 1) % 4];
			double by = other.b[(i + 1) % 4];

			if (Math.hypot(bx - ax, by - ay) < 1.0E-6) {
				continue;
			}

			List<double[]> next = new ArrayList<>();

			for (int j = 0; j < left.size(); j++) {
				double[] p = left.get(j);
				double[] q = left.get((j + 1) % left.size());
				double sp = (bx - ax) * (p[1] - ay) - (by - ay) * (p[0] - ax);
				double sq = (bx - ax) * (q[1] - ay) - (by - ay) * (q[0] - ax);

				if (sp >= 0.0) {
					next.add(p);
				}

				if (sp >= 0.0 != sq >= 0.0) {
					double t = sp / (sp - sq);
					next.add(new double[] {p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t});
				}
			}

			left = next;
		}

		double area = 0.0;
		double mx = 0.0;
		double my = 0.0;

		for (int i = 0; i < left.size(); i++) {
			double[] p = left.get(i);
			double[] q = left.get((i + 1) % left.size());
			area += (p[0] * q[1] - q[0] * p[1]) / 2.0;
			mx += p[0] / left.size();
			my += p[1] / left.size();
		}

		return new double[] {Math.max(0.0, area), mx, my};
	}
}
