package com.phiro.sabercraft.test.preview;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Two surfaces in one and the same place that look the same way flicker as soon as the camera moves: this finds them, between
 * things and blocks and between one thing and another. ({@code PlanetPreview --flicker FILE [x0 z0 x1 z1]})
 */
public final class PlanetFlicker {
	/** So close to one another two surfaces cannot be told apart from a few steps away. */
	private static final double NEAR = 0.0035;
	/** What is smaller nobody sees. */
	private static final double LEAST = 0.004;
	/** What one thing has in one plane by itself. */
	private static final double SAME = 0.0018;

	private PlanetFlicker() {
	}

	/** A flat piece of a thing: its corners, which way it looks and how far from the origin its plane is. */
	private record Face(OsmaraMap.Prop prop, double[] corners, double nx, double ny, double nz, double d, double[] box) {
	}

	/** What flickers with more than {@code least} square blocks. */
	public static List<String> faults(double least) {
		return measure(new String[0]).entrySet().stream().flatMap(e -> e.getValue().stream().filter(line -> Double.parseDouble(line.strip().split(" ")[0]) > least).map(line -> e.getKey() + ": " + line)).toList();
	}

	static int run(String out, String[] area) throws java.io.IOException {
		Map<String, List<String>> told = measure(area);
		int count = 0;

		try (PrintStream file = new PrintStream(out, java.nio.charset.StandardCharsets.UTF_8)) {
			for (Map.Entry<String, List<String>> entry : told.entrySet()) {
				file.println("== " + entry.getKey() + " (" + entry.getValue().size() + ")");
				entry.getValue().stream().sorted(java.util.Comparator.reverseOrder()).forEach(file::println);
				count += entry.getValue().size();
			}
		}

		System.out.println("FLICKER: " + count + " in " + told.size() + " kinds");
		return 0;
	}

	private static Map<String, List<String>> measure(String[] area) {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		double x0 = area.length > 3 ? Double.parseDouble(area[0]) : 0;
		double z0 = area.length > 3 ? Double.parseDouble(area[1]) : 0;
		double x1 = area.length > 3 ? Double.parseDouble(area[2]) : Osmara.SIZE;
		double z1 = area.length > 3 ? Double.parseDouble(area[3]) : Osmara.SIZE;
		List<OsmaraMap.Prop> props = map.allProps().stream().flatMap(List::stream).filter(p -> p.x() >= x0 && p.x() < x1 && p.z() >= z0 && p.z() < z1).toList();
		List<List<Face>> faces = props.parallelStream().map(p -> faces(map, p)).toList();
		Map<String, List<String>> told = new TreeMap<>();

		// --- Things on blocks.
		List<double[]> walls = faces.parallelStream().map(list -> blocks(map, list)).toList();

		for (int i = 0; i < props.size(); i++) {
			double[] found = walls.get(i);

			if (found[0] > LEAST) {
				tell(told, "BLOCK " + props.get(i).type().id, props.get(i), found);
			}
		}

		// --- A thing in itself: one of every kind.
		Map<String, Integer> kinds = new java.util.LinkedHashMap<>();

		for (int i = 0; i < props.size(); i++) {
			kinds.putIfAbsent(props.get(i).type().id + " " + props.get(i).variant(), i);
		}

		List<Map.Entry<Integer, double[]>> own = kinds.values().parallelStream().map(i -> Map.entry(i, itself(faces.get(i)))).toList();

		for (Map.Entry<Integer, double[]> entry : own) {
			if (entry.getValue()[0] > LEAST) {
				tell(told, "ITSELF " + props.get(entry.getKey()).type().id, props.get(entry.getKey()), entry.getValue());
			}
		}

		// --- Things on things.
		List<Object[]> pairs = pairs(faces, NEAR);
		Map<List<Integer>, double[]> both = new HashMap<>();
		Map<List<Integer>, Object[]> which = new HashMap<>();

		for (Object[] pair : pairs) {
			Face a = (Face) pair[0];
			Face b = (Face) pair[1];
			List<Integer> key = List.of(System.identityHashCode(a.prop), System.identityHashCode(b.prop));
			double[] sum = both.computeIfAbsent(key, k -> new double[] {0, (a.box[0] + a.box[3]) / 2, (a.box[1] + a.box[4]) / 2, (a.box[2] + a.box[5]) / 2, a.nx, a.ny, a.nz});
			sum[0] += (double) pair[2];
			which.putIfAbsent(key, pair);
		}

		both.forEach((key, sum) -> {
			Face a = (Face) which.get(key)[0];
			Face b = (Face) which.get(key)[1];
			String one = a.prop.type().id;
			String other = b.prop.type().id;
			tell(told, "THING " + (one.compareTo(other) < 0 ? one + " " + other : other + " " + one), a.prop, sum);
		});

		return told;
	}

	/** What of two things looks the same way and is not further apart than {@code near}: the two pieces, the area they have in common. */
	private static List<Object[]> pairs(List<List<Face>> faces, double near) {
		Map<Long, List<Face>> grid = new HashMap<>();

		for (List<Face> list : faces) {
			for (Face f : list) {
				grid.computeIfAbsent(BlockPos.asLong((int) Math.floor((f.box[0] + f.box[3]) / 4), (int) Math.floor((f.box[1] + f.box[4]) / 4), (int) Math.floor((f.box[2] + f.box[5]) / 4)), k -> new ArrayList<>()).add(f);
			}
		}

		return grid.entrySet().parallelStream().flatMap(e -> {
			List<Object[]> found = new ArrayList<>();
			int cx = BlockPos.getX(e.getKey());
			int cy = BlockPos.getY(e.getKey());
			int cz = BlockPos.getZ(e.getKey());

			for (int n = 0; n < 27; n++) {
				List<Face> others = grid.get(BlockPos.asLong(cx + n % 3 - 1, cy + n / 3 % 3 - 1, cz + n / 9 - 1));

				if (others == null) {
					continue;
				}

				for (Face a : e.getValue()) {
					for (Face b : others) {
						if (a.prop == b.prop || System.identityHashCode(a.prop) > System.identityHashCode(b.prop) || a.prop.overlay() != null && b.prop.overlay() != null && !a.prop.overlay().equals(b.prop.overlay())
								|| instead(a.prop, b.prop)) {
							continue;
						}

						if (a.nx * b.nx + a.ny * b.ny + a.nz * b.nz < 0.9999 || apart(a, b) > near || a.box[0] > b.box[3] || b.box[0] > a.box[3] || a.box[1] > b.box[4] + 0.01 || b.box[1] > a.box[4] + 0.01
								|| a.box[2] > b.box[5] || b.box[2] > a.box[5]) {
							continue;
						}

						double shared = shared(a, b);

						if (shared > 0.0006 && (near > NEAR || shared > LEAST)) {
							found.add(new Object[] {a, b, shared});
						}
					}
				}
			}

			return found.stream();
		}).toList();
	}

	/**
	 * Writes by how little things have to move so that none lies in the plane of a wall or of another any more ({@code apart.txt}): what lies on
	 * something comes to the front, no thing moves further than needed. Run it with {@code -Dsabercraft.unparted=true}.
	 */
	static int apart(String out) throws java.io.IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		List<OsmaraMap.Prop> props = map.allProps().stream().flatMap(List::stream).toList();
		List<List<Face>> faces = props.parallelStream().map(p -> faces(map, p)).toList();
		Map<OsmaraMap.Prop, double[]> moved = new java.util.IdentityHashMap<>();
		// (What each may meet: the other or nothing for a block; the area, how far this one is before it, which way they look, whether this one is the smaller.)
		record Near(OsmaraMap.@org.jspecify.annotations.Nullable Prop other, double area, double before, double nx, double ny, double nz, boolean small, boolean even) {
		}

		Map<OsmaraMap.Prop, List<Near>> nears = new java.util.IdentityHashMap<>();
		List<List<Near>> walls = faces.parallelStream().map(list -> {
			List<Near> found = new ArrayList<>();
			blocks(map, list, 0.022, n -> found.add(new Near(null, n[0], n[1], n[2], n[3], n[4], true, false)));
			return found;
		}).toList();

		for (int i = 0; i < props.size(); i++) {
			if (!walls.get(i).isEmpty()) {
				nears.computeIfAbsent(props.get(i), k -> new ArrayList<>()).addAll(walls.get(i));
			}
		}

		for (Object[] pair : pairs(faces, 0.03)) {
			Face a = (Face) pair[0];
			Face b = (Face) pair[1];
			double before = 0.0;

			for (int k = 0; k < 12; k++) {
				before += (a.corners[k] - b.corners[k]) / 4 * (k % 3 == 0 ? a.nx : k % 3 == 1 ? a.ny : a.nz);
			}

			before = Math.copySign(apart(a, b), before);
			double first = shared(a, a);
			double second = shared(b, b);
			boolean even = Math.max(first, second) < 1.3 * Math.min(first, second);
			nears.computeIfAbsent(a.prop, k -> new ArrayList<>()).add(new Near(b.prop, (double) pair[2], before, a.nx, a.ny, a.nz, first < second, even));
			nears.computeIfAbsent(b.prop, k -> new ArrayList<>()).add(new Near(a.prop, (double) pair[2], -before, a.nx, a.ny, a.nz, second < first, even));
		}

		List<double[]> ways = new ArrayList<>();
		double[] steps = {0.0, 0.005, -0.005, 0.01, -0.01, 0.015, -0.015};

		for (double x : steps) {
			for (double y : steps) {
				for (double z : steps) {
					ways.add(new double[] {x, y, z});
				}
			}
		}

		ways.sort(java.util.Comparator.comparingDouble(w -> w[0] * w[0] + w[1] * w[1] + w[2] * w[2]));
		java.util.function.BiFunction<OsmaraMap.Prop, double[], Double> cost = (prop, by) -> {
			double sum = 0.0;

			for (Near n : nears.get(prop)) {
				double[] other = n.other == null ? null : moved.get(n.other);
				double before = n.before + n.nx * (by[0] - (other == null ? 0 : other[0])) + n.ny * (by[1] - (other == null ? 0 : other[1])) + n.nz * (by[2] - (other == null ? 0 : other[2]));

				if (Math.abs(before) < NEAR + 0.0004) {
					sum += n.area;
				} else if (!n.even && before < 0 == n.small && Math.abs(n.before) < NEAR) {
					// (What should be seen has gone behind the other.)
					sum += n.area * 0.4;
				}
			}

			return sum;
		};
		List<OsmaraMap.Prop> all = new ArrayList<>(nears.keySet());
		double[] none = new double[3];
		Map<OsmaraMap.Prop, Double> first = new java.util.IdentityHashMap<>();
		all.forEach(p -> first.put(p, cost.apply(p, none)));
		all.sort(java.util.Comparator.<OsmaraMap.Prop>comparingDouble(p -> -first.get(p)).thenComparingDouble(OsmaraMap.Prop::x).thenComparingDouble(OsmaraMap.Prop::z).thenComparingDouble(OsmaraMap.Prop::y));

		for (int round = 0; round < 6; round++) {
			for (OsmaraMap.Prop prop : all) {
				double[] now = moved.getOrDefault(prop, none);
				double least = cost.apply(prop, now);

				if (least < LEAST) {
					continue;
				}

				double[] best = now;

				for (double[] way : ways) {
					double here = cost.apply(prop, way) + 0.02 * Math.sqrt(way[0] * way[0] + way[1] * way[1] + way[2] * way[2]);

					if (here < least - 0.0005) {
						least = here;
						best = way;
					}
				}

				if (best != now) {
					moved.put(prop, best);
				}
			}
		}

		double left = 0.0;
		int count = 0;
		List<String> lines = new ArrayList<>();

		for (OsmaraMap.Prop prop : all) {
			double[] by = moved.getOrDefault(prop, none);
			double rest = cost.apply(prop, by);

			if (rest > LEAST) {
				count++;
				left += rest;
			}

			if (by[0] != 0 || by[1] != 0 || by[2] != 0) {
				lines.add(String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.3f %.3f %.3f", prop.type().id, prop.x(), prop.y(), prop.z(), by[0], by[1], by[2]));
			}
		}

		try (PrintStream file = new PrintStream(out, java.nio.charset.StandardCharsets.UTF_8)) {
			lines.stream().distinct().sorted().forEach(file::println);
		}

		System.out.printf(Locale.ROOT, "APART: %d things moved by a hair, %d left with %.2f m2%n", lines.size(), count, left);
		return 0;
	}

	/** Whether one is there instead of the other (a lamp that has gone out). */
	private static boolean instead(OsmaraMap.Prop a, OsmaraMap.Prop b) {
		return (a.overlay() == null) != (b.overlay() == null) && (a.cell() == b.cell() || Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y()) + Math.abs(a.z() - b.z()) < 0.1);
	}

	private static void tell(Map<String, List<String>> told, String kind, OsmaraMap.Prop prop, double[] at) {
		// (Seen from before the surface.)
		double far = 2.0;
		double cx = at[1] + at[4] * far + (Math.abs(at[5]) > 0.9 ? 0.6 : 0.4);
		double cy = at[2] + at[5] * far + 0.3;
		double cz = at[3] + at[6] * far;
		double yaw = Math.toDegrees(Math.atan2(-(at[1] - cx), at[3] - cz));
		double pitch = Math.toDegrees(-Math.atan2(at[2] - cy, Math.hypot(at[1] - cx, at[3] - cz)));
		told.computeIfAbsent(kind, k -> new ArrayList<>()).add(String.format(Locale.ROOT, "   %6.3f at %.2f %.2f %.2f v%d%s yaw %.0f way %.0f %.0f %.0f of %.2f %.2f %.2f @%.1f,%.1f,%.1f,%.0f,%.0f,60", at[0], at[1], at[2], at[3], prop.variant(),
				prop.overlay() == null ? "" : " [" + prop.overlay() + "]", prop.yaw(), at[4], at[5], at[6], prop.x(), prop.y(), prop.z(), cx, cy, cz, yaw, pitch));
	}

	private static List<Face> faces(OsmaraMap map, OsmaraMap.Prop prop) {
		List<Face> faces = new ArrayList<>();

		for (PlanetFloats.Placed placed : PlanetFloats.place(map, prop)) {
			float[] q = placed.quads;

			for (int i = 0; i + 11 < q.length; i += 12) {
				double[] c = new double[12];

				for (int k = 0; k < 12; k++) {
					c[k] = q[i + k];
				}

				// (Across the two diagonals: also right where two corners are one.)
				double ax = c[6] - c[0];
				double ay = c[7] - c[1];
				double az = c[8] - c[2];
				double bx = c[9] - c[3];
				double by = c[10] - c[4];
				double bz = c[11] - c[5];
				double nx = ay * bz - az * by;
				double ny = az * bx - ax * bz;
				double nz = ax * by - ay * bx;
				double length = Math.sqrt(nx * nx + ny * ny + nz * nz);

				if (length < LEAST) {
					continue;
				}

				nx /= length;
				ny /= length;
				nz /= length;
				double d = nx * c[0] + ny * c[1] + nz * c[2];

				if (Math.abs(nx * c[3] + ny * c[4] + nz * c[5] - d) > 0.002) {
					continue;
				}

				double[] box = {1e9, 1e9, 1e9, -1e9, -1e9, -1e9};

				for (int k = 0; k < 12; k++) {
					box[k % 3] = Math.min(box[k % 3], c[k]);
					box[3 + k % 3] = Math.max(box[3 + k % 3], c[k]);
				}

				faces.add(new Face(prop, c, nx, ny, nz, d, box));
			}
		}

		return faces;
	}

	/** How far the planes of two of them are apart, where the smaller one is (the planet's origin is too far away for that). */
	private static double apart(Face a, Face b) {
		Face large = size(a) > size(b) ? a : b;
		Face small = large == a ? b : a;
		double sum = 0.0;

		for (int k = 0; k < 4; k++) {
			sum += large.nx * (small.corners[k * 3] - (large.box[0] + large.box[3]) / 2) + large.ny * (small.corners[k * 3 + 1] - (large.box[1] + large.box[4]) / 2) + large.nz * (small.corners[k * 3 + 2] - (large.box[2] + large.box[5]) / 2);
		}

		return Math.abs(sum / 4);
	}

	private static double size(Face f) {
		return f.box[3] - f.box[0] + f.box[4] - f.box[1] + f.box[5] - f.box[2];
	}

	/** How much of a thing's own surfaces lie in one another. */
	private static double[] itself(List<Face> faces) {
		double[] all = new double[7];
		double most = 0.0;
		Map<Long, List<Face>> planes = new HashMap<>();

		for (Face f : faces) {
			long key = Math.round(f.nx * 40) * 1_000_003L + Math.round(f.ny * 40) * 10_007L + Math.round(f.nz * 40);
			planes.computeIfAbsent(key, k -> new ArrayList<>()).add(f);
		}

		for (List<Face> list : planes.values()) {
			for (int i = 0; i < list.size(); i++) {
				Face a = list.get(i);

				for (int k = i + 1; k < list.size(); k++) {
					Face b = list.get(k);

					if (apart(a, b) > SAME || a.nx * b.nx + a.ny * b.ny + a.nz * b.nz < 0.99995 || a.box[0] > b.box[3] || b.box[0] > a.box[3] || a.box[1] > b.box[4] + 0.01 || b.box[1] > a.box[4] + 0.01
							|| a.box[2] > b.box[5] || b.box[2] > a.box[5]) {
						continue;
					}

					double area = shared(a, b);

					if (area < 0.0006) {
						continue;
					}

					all[0] += area;

					if (Boolean.getBoolean("sabercraft.flicker")) {
						System.out.printf(Locale.ROOT, "PAIR %s %.4f: apart %.5f n %.4f %.4f %.4f / %.4f %.4f %.4f at %.3f %.3f %.3f size %.3f %.3f %.3f / %.3f %.3f %.3f%n", a.prop.type().id, area, apart(a, b), a.nx, a.ny, a.nz, b.nx, b.ny, b.nz, a.box[0] - a.prop.x(),
								a.box[1] - a.prop.y(), a.box[2] - a.prop.z(), a.box[3] - a.box[0], a.box[4] - a.box[1], a.box[5] - a.box[2], b.box[3] - b.box[0], b.box[4] - b.box[1], b.box[5] - b.box[2]);
					}

					if (area > most) {
						most = area;
						Face least = shared(a, a) < shared(b, b) ? a : b;

						for (int n = 0; n < 3; n++) {
							all[1 + n] = (least.box[n] + least.box[n + 3]) / 2;
						}

						all[4] = a.nx;
						all[5] = a.ny;
						all[6] = a.nz;
					}
				}
			}
		}

		return all;
	}

	/** How much of a thing lies in the plane of a block's face that can be seen: the area, and where the largest piece of it is. */
	private static double[] blocks(OsmaraMap map, List<Face> faces) {
		return blocks(map, faces, NEAR, null);
	}

	/** (With {@code each}: every piece that is not further than {@code near} from such a face: its area, how far before it, which way it looks.) */
	private static double[] blocks(OsmaraMap map, List<Face> faces, double near, java.util.function.@org.jspecify.annotations.Nullable Consumer<double[]> each) {
		double[] all = new double[7];
		double most = 0.0;

		for (Face f : faces) {
			int axis = Math.abs(f.nx) > 0.9999 ? 0 : Math.abs(f.ny) > 0.9999 ? 1 : Math.abs(f.nz) > 0.9999 ? 2 : -1;

			if (axis < 0) {
				continue;
			}

			boolean up = (axis == 0 ? f.nx : axis == 1 ? f.ny : f.nz) > 0;
			Direction way = Direction.fromAxisAndDirection(Direction.Axis.values()[axis], up ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE);
			double plane = f.box[axis];
			int u = (axis + 1) % 3;
			int v = (axis + 2) % 3;
			// (The block whose face it is lies behind it.)
			int[] cell = new int[3];
			cell[axis] = (int) Math.floor(plane + (up ? -0.004 - near : 0.004 + near));

			for (cell[u] = (int) Math.floor(f.box[u] + 1e-4); cell[u] <= (int) Math.floor(f.box[u + 3] - 1e-4); cell[u]++) {
				for (cell[v] = (int) Math.floor(f.box[v] + 1e-4); cell[v] <= (int) Math.floor(f.box[v + 3] - 1e-4); cell[v]++) {
					BlockState state = state(map, f.prop.overlay(), cell[0], cell[1], cell[2]);

					if (state.isAir() || state.is(Blocks.BARRIER) || state.is(Blocks.LIGHT) || OsmaraBlocks.anchor(state) || !state.getFluidState().isEmpty()) {
						continue;
					}

					List<AABB> boxes = new ArrayList<>(state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs());

					// (Open and closed.)
					if (state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock) {
						boxes.addAll(state.cycle(net.minecraft.world.level.block.DoorBlock.OPEN).getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs());
					}

					for (AABB box : boxes) {
						double face = cell[axis] + (up ? box.max(way.getAxis()) : box.min(way.getAxis()));

						if (Math.abs(face - plane) > near) {
							continue;
						}

						double border = up ? box.max(way.getAxis()) : 1.0 - box.min(way.getAxis());

						if (border > 0.9999) {
							BlockState before = state(map, f.prop.overlay(), cell[0] + way.getStepX(), cell[1] + way.getStepY(), cell[2] + way.getStepZ());

							if (before.canOcclude() && Block.isFaceFull(before.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO), way.getOpposite())) {
								continue;
							}
						}

						Direction.Axis au = Direction.Axis.values()[u];
						Direction.Axis av = Direction.Axis.values()[v];
						double[] corners = new double[12];
						double[][] uv = {{box.min(au), box.min(av)}, {box.max(au), box.min(av)}, {box.max(au), box.max(av)}, {box.min(au), box.max(av)}};

						for (int k = 0; k < 4; k++) {
							corners[k * 3 + axis] = plane;
							corners[k * 3 + u] = cell[u] + uv[k][0];
							corners[k * 3 + v] = cell[v] + uv[k][1];
						}

						double area = shared(f, new Face(f.prop, corners, f.nx, f.ny, f.nz, f.d, f.box));
						all[0] += area;

						if (each != null && area > 0.0006) {
							each.accept(new double[] {area, (plane - face) * (up ? 1 : -1), f.nx, f.ny, f.nz});
						}

						if (area > most) {
							most = area;
							all[1 + axis] = plane;
							all[1 + u] = Math.clamp(cell[u] + 0.5, f.box[u], f.box[u + 3]);
							all[1 + v] = Math.clamp(cell[v] + 0.5, f.box[v], f.box[v + 3]);
							all[4] = f.nx;
							all[5] = f.ny;
							all[6] = f.nz;
						}
					}
				}
			}
		}

		return all;
	}

	private static BlockState state(OsmaraMap map, @org.jspecify.annotations.Nullable String overlay, int x, int y, int z) {
		BlockState state = overlay == null ? null : map.overlaid(overlay, x, y, z);
		return state == null ? map.at(x, y, z) : state;
	}

	/** The area two pieces of one plane have in common. */
	private static double shared(Face a, Face b) {
		// (Along the axis they look most, all fall together to two numbers.)
		int axis = Math.abs(a.nx) > Math.abs(a.ny) ? Math.abs(a.nx) > Math.abs(a.nz) ? 0 : 2 : Math.abs(a.ny) > Math.abs(a.nz) ? 1 : 2;
		double slope = Math.abs(axis == 0 ? a.nx : axis == 1 ? a.ny : a.nz);
		int u = (axis + 1) % 3;
		int v = (axis + 2) % 3;
		double[] one = flat(a.corners, u, v);
		double[] other = flat(b.corners, u, v);

		// (One cut off along every side of the other.)
		for (int i = 0; i < 4 && one.length > 0; i++) {
			int n = (i + 1) % 4;
			double ex = other[n * 2] - other[i * 2];
			double ey = other[n * 2 + 1] - other[i * 2 + 1];

			if (ex * ex + ey * ey < 1e-12) {
				continue;
			}

			one = cut(one, other[i * 2], other[i * 2 + 1], ex, ey);
		}

		return one.length < 6 ? 0.0 : Math.abs(area(one)) / slope;
	}

	private static double[] flat(double[] corners, int u, int v) {
		double[] out = new double[8];

		for (int k = 0; k < 4; k++) {
			out[k * 2] = corners[k * 3 + u];
			out[k * 2 + 1] = corners[k * 3 + v];
		}

		if (area(out) < 0) {
			double[] turned = new double[8];

			for (int k = 0; k < 4; k++) {
				turned[k * 2] = out[(3 - k) * 2];
				turned[k * 2 + 1] = out[(3 - k) * 2 + 1];
			}

			return turned;
		}

		return out;
	}

	private static double area(double[] p) {
		double sum = 0.0;

		for (int i = 0; i < p.length; i += 2) {
			int n = (i + 2) % p.length;
			sum += p[i] * p[n + 1] - p[n] * p[i + 1];
		}

		return sum / 2.0;
	}

	private static double[] cut(double[] p, double x, double y, double ex, double ey) {
		double[] out = new double[p.length * 2 + 4];
		int count = 0;

		for (int i = 0; i < p.length; i += 2) {
			int n = (i + 2) % p.length;
			double a = ex * (p[i + 1] - y) - ey * (p[i] - x);
			double b = ex * (p[n + 1] - y) - ey * (p[n] - x);

			if (a >= 0) {
				out[count++] = p[i];
				out[count++] = p[i + 1];
			}

			if (a >= 0 != b >= 0) {
				double t = a / (a - b);
				out[count++] = p[i] + (p[n] - p[i]) * t;
				out[count++] = p[i + 1] + (p[n + 1] - p[i + 1]) * t;
			}
		}

		return Arrays.copyOf(out, count);
	}
}
