package com.phiro.sabercraft.test.preview;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.test.preview.PlanetFloats.Placed;
import com.phiro.sabercraft.test.preview.PlanetFloats.Scene;

/**
 * Development tool: does one bump into what one sees, and only into that? ({@code PlanetPreview --ghosts out.txt [x0 z0 x1 z1]})
 *
 * <p>Told are, by kind of thing, the worst first:
 * <ul>
 * <li>GHOST: sides of invisible collision (a prop's declared boxes, barriers an area has set) that are clearly away from anything visible,</li>
 * <li>THROUGH: things as big as a chest or bigger that one can walk through.</li>
 * </ul>
 */
final class PlanetGhosts {
	/** So far from anything visible one may bump into something. */
	private static final double NEAR = 0.22;
	private static final double FAR = 1.6;
	private static final AABB[] WHOLE = {new AABB(0, 0, 0, 1, 1, 1)};
	private static final AABB[] NOTHING = {};
	private static final Map<BlockState, AABB[]> COLLIDE = new ConcurrentHashMap<>();
	/** (One walks through them, and that is right: plants, cloth, nets, heaps of soft things, what lies flat, what is only light.) */
	private static final java.util.regex.Pattern SOFT = java.util.regex.Pattern.compile(
			"(tuft.*|bush.*|flower.*|grass.*|kelp.*|vines.*|weed.*|tamarisk.*|salt_plant.*|.*curtain.*|.*cloth.*|.*papers.*|.*rags.*|.*net.*|door_cords|.*puddle.*|.*glow.*|.*field.*|.*holo.*|span_.*|.*laundry.*|.*flags?.*|.*mist.*steam.*|.*light.*"
					+ "|.*ribbon.*|.*saltfall.*|cobweb.*|.*sail.*|rug.*|.*rug|track_.*)");

	private PlanetGhosts() {
	}

	/** What was found of one kind. */
	private static final class Found {
		int count;
		int of;
		double far;
		String where = "";
	}

	private record Solid(AABB box, OsmaraMap.Prop prop) {
	}

	static int run(String out, String[] area) throws java.io.IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		int x0 = area.length > 3 ? Integer.parseInt(area[0]) : 0;
		int z0 = area.length > 3 ? Integer.parseInt(area[1]) : 0;
		int x1 = area.length > 3 ? Integer.parseInt(area[2]) : Osmara.SIZE;
		int z1 = area.length > 3 ? Integer.parseInt(area[3]) : Osmara.SIZE;
		List<OsmaraMap.Prop> props = map.allProps().stream().flatMap(List::stream).filter(p -> p.overlay() == null && p.x() >= x0 - 8 && p.x() < x1 + 8 && p.z() >= z0 - 8 && p.z() < z1 + 8).toList();
		Scene scene = new Scene(map, props);
		Map<Long, List<Solid>> owners = new HashMap<>();

		for (OsmaraMap.Prop prop : props) {
			for (AABB box : prop.type().solid(prop)) {
				for (BlockPos at : BlockPos.betweenClosed((int) Math.floor(box.minX), (int) Math.floor(box.minY), (int) Math.floor(box.minZ), (int) Math.floor(box.maxX), (int) Math.floor(box.maxY), (int) Math.floor(box.maxZ))) {
					owners.computeIfAbsent(at.asLong(), k -> new ArrayList<>()).add(new Solid(box, prop));
				}
			}
		}

		List<BlockPos> cells = new ArrayList<>();

		for (int cx = x0 >> 4; cx < x1 + 15 >> 4; cx++) {
			for (int cz = z0 >> 4; cz < z1 + 15 >> 4; cz++) {
				map.chunk(cx, cz, (x, y, z, state) -> {
					if (x >= x0 && x < x1 && z >= z0 && z < z1 && (state.is(Blocks.BARRIER) || OsmaraBlocks.anchor(state) && map.shape(x, y, z) != null)) {
						cells.add(new BlockPos(x, y, z));
					}
				});
			}
		}

		Map<String, Found> ghosts = new ConcurrentHashMap<>();
		cells.parallelStream().forEach(at -> ghosts(map, scene, owners, at, ghosts));
		Map<String, Found> through = new ConcurrentHashMap<>();
		props.parallelStream().forEach(prop -> through(map, scene, prop, through));

		try (PrintStream file = new PrintStream(out, java.nio.charset.StandardCharsets.UTF_8)) {
			tell(file, "GHOST", ghosts);
			tell(file, "THROUGH", through);
		}

		System.out.println(cells.size() + " invisible cells; GHOST: " + ghosts.values().stream().filter(f -> f.count > 0).count() + " kinds, THROUGH: " + through.values().stream().filter(f -> f.count > 0).count() + " kinds");
		return 0;
	}

	private static void tell(PrintStream file, String what, Map<String, Found> found) {
		found.entrySet().stream().filter(e -> e.getValue().count > 0).sorted(java.util.Comparator.comparingDouble(e -> -e.getValue().far * Math.sqrt(e.getValue().count))).forEach(e -> {
			Found f = e.getValue();
			file.printf(Locale.ROOT, "%s %s: %d of %d, %.2f, %s%n", what, e.getKey(), f.count, f.of, f.far, f.where);
		});
	}

	// --- Bumping into the air ----------------------------------------------------------------------------------------

	private static void ghosts(OsmaraMap map, Scene scene, Map<Long, List<Solid>> owners, BlockPos at, Map<String, Found> found) {
		for (AABB box : collision(map, at.getX(), at.getY(), at.getZ())) {
			for (int side = 0; side < 6; side++) {
				int axis = side / 2;
				double[] from = {box.minX, box.minY, box.minZ};
				double[] to = {box.maxX, box.maxY, box.maxZ};
				int u = (axis + 1) % 3;
				int v = (axis + 2) % 3;
				int nu = Math.max(1, (int) Math.ceil((to[u] - from[u]) / 0.26));
				int nv = Math.max(1, (int) Math.ceil((to[v] - from[v]) / 0.26));

				for (int i = 0; i < nu * nv; i++) {
					double[] p = new double[3];
					p[axis] = side % 2 == 0 ? from[axis] : to[axis];
					p[u] = from[u] + (i % nu + 0.5) / nu * (to[u] - from[u]);
					p[v] = from[v] + (i / nu + 0.5) / nv * (to[v] - from[v]);
					double x = at.getX() + p[0];
					double y = at.getY() + p[1];
					double z = at.getZ() + p[2];
					double by = side % 2 == 0 ? -0.03 : 0.03;

					if (collides(map, x + (axis == 0 ? by : 0), y + (axis == 1 ? by : 0), z + (axis == 2 ? by : 0), 0.0)) {
						continue;
					}

					// (Where nobody comes it does not matter.)
					if (!stood(map, x + (axis == 0 ? by * 8 : 0), y + (axis == 1 ? by : 0), z + (axis == 2 ? by * 8 : 0))) {
						continue;
					}

					OsmaraMap.Prop prop = null;

					for (Solid solid : owners.getOrDefault(at.asLong(), List.of())) {
						if (solid.box.inflate(1e-3).contains(x, y, z)) {
							prop = solid.prop;
						}
					}

					// (A side that lies within a thing is none: one stops at what one sees before.)
					double far = seen(map, scene, x, y, z, NEAR) || hidden(scene, new double[] {x, y, z}, axis, side % 2 == 0 ? -1 : 1) ? 0.0 : FAR;

					for (double r = NEAR + 0.1; far > 0.0 && r < FAR; r += 0.1) {
						if (seen(map, scene, x, y, z, r)) {
							far = r;
							break;
						}
					}

					String kind = (prop == null ? "cells round " + (at.getX() >> 4 << 4) + " " + (at.getZ() >> 4 << 4) : prop.type().id) + (axis == 1 ? " (above, below)" : "");
					Found f = found.computeIfAbsent(kind, k -> new Found());

					synchronized (f) {
						f.of++;

						if (far > 0.0) {
							f.count++;

							if (far > f.far) {
								f.far = far;
								f.where = String.format(Locale.ROOT, "%.2f %.2f %.2f%s", x, y, z, prop == null ? "" : String.format(Locale.ROOT, " of the one at %.2f %.2f %.2f yaw %.0f v%d", prop.x(), prop.y(), prop.z(), prop.yaw(), prop.variant()));
							}
						}
					}
				}
			}
		}
	}

	/** Whether somebody who stands on something there could touch the point. */
	private static boolean stood(OsmaraMap map, double x, double y, double z) {
		for (double down = 0.0; down < 1.9; down += 0.24) {
			if (collides(map, x, y - down, z, 0.0)) {
				double floor = y - down;
				int clear = 0;

				for (double up = 0.3; up < 1.8; up += 0.3) {
					clear += collides(map, x, floor + up, z, 0.0) ? 0 : 1;
				}

				return clear >= 4;
			}
		}

		return false;
	}

	/** Whether something visible is before a point, seen from outside along an axis. */
	private static boolean hidden(Scene scene, double[] at, int axis, int way) {
		int u = (axis + 1) % 3;
		int v = (axis + 2) % 3;
		double[] box = {at[0], at[1], at[2], at[0], at[1], at[2]};
		box[way > 0 ? axis + 3 : axis] += way * 3.0;

		for (Placed p : scene.around(box)) {
			if (!PlanetFloats.meet(box, p.box, 0.0)) {
				continue;
			}

			for (int q = 0; q < p.quads.length; q += 12) {
				for (int half = 0; half < 2; half++) {
					int a = q;
					int b = q + 3 + half * 3;
					int c = b + 3;
					double au = p.quads[a + u] - at[u];
					double av = p.quads[a + v] - at[v];
					double bu = p.quads[b + u] - at[u];
					double bv = p.quads[b + v] - at[v];
					double cu = p.quads[c + u] - at[u];
					double cv = p.quads[c + v] - at[v];
					double wa = bu * cv - bv * cu;
					double wb = cu * av - cv * au;
					double wc = au * bv - av * bu;
					double all = wa + wb + wc;

					if (Math.abs(all) < 1e-9 || Math.min(wa, Math.min(wb, wc)) < 0 && Math.max(wa, Math.max(wb, wc)) > 0) {
						continue;
					}

					double there = ((p.quads[a + axis] * wa + p.quads[b + axis] * wb + p.quads[c + axis] * wc) / all - at[axis]) * way;

					if (there > 0.0 && there < 3.0) {
						return true;
					}
				}
			}
		}

		return false;
	}

	/** What one bumps into in a cell (as in the game, without overlays). */
	private static AABB[] collision(OsmaraMap map, int x, int y, int z) {
		if (y < 0 || y >= Osmara.HEIGHT) {
			return NOTHING;
		}

		BlockState state = map.at(x, y, z);

		if (state.is(Blocks.BARRIER) || OsmaraBlocks.anchor(state)) {
			VoxelShape shape = map.shape(x, y, z);
			return shape != null ? shape.toAabbs().toArray(AABB[]::new) : state.is(Blocks.BARRIER) ? WHOLE : NOTHING;
		}

		return COLLIDE.computeIfAbsent(state, s -> s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs().toArray(AABB[]::new));
	}

	private static boolean collides(OsmaraMap map, double x, double y, double z, double by) {
		for (int bx = (int) Math.floor(x - by); bx <= Math.floor(x + by); bx++) {
			for (int bz = (int) Math.floor(z - by); bz <= Math.floor(z + by); bz++) {
				for (int h = (int) Math.floor(y - by); h <= Math.floor(y + by); h++) {
					for (AABB box : collision(map, bx, h, bz)) {
						if (x >= bx + box.minX - by && x <= bx + box.maxX + by && y >= h + box.minY - by && y <= h + box.maxY + by && z >= bz + box.minZ - by && z <= bz + box.maxZ + by) {
							return true;
						}
					}
				}
			}
		}

		return false;
	}

	/** Whether something visible is as near to a point as that. */
	private static boolean seen(OsmaraMap map, Scene scene, double x, double y, double z, double most) {
		for (int bx = (int) Math.floor(x - most); bx <= Math.floor(x + most); bx++) {
			for (int by = (int) Math.floor(y - most); by <= Math.floor(y + most); by++) {
				for (int bz = (int) Math.floor(z - most); bz <= Math.floor(z + most); bz++) {
					for (AABB box : PlanetFloats.shape(map, null, bx, by, bz)) {
						if (box.distanceToSqr(new net.minecraft.world.phys.Vec3(x - bx, y - by, z - bz)) <= most * most) {
							return true;
						}
					}
				}
			}
		}

		double[] box = {x - most, y - most, z - most, x + most, y + most, z + most};

		for (Placed p : scene.around(box)) {
			if (!PlanetFloats.meet(box, p.box, 0.0)) {
				continue;
			}

			for (int q = 0; q < p.quads.length; q += 12) {
				if (PlanetFloats.toQuad(x, y, z, p.quads, q) <= most * most) {
					return true;
				}
			}
		}

		return false;
	}

	// --- Walking through things --------------------------------------------------------------------------------------

	private static void through(OsmaraMap map, Scene scene, OsmaraMap.Prop prop, Map<String, Found> found) {
		List<Placed> own = scene.byProp.get(prop);

		if (own.isEmpty() || SOFT.matcher(prop.type().id).matches()) {
			return;
		}

		double foot = own.stream().mapToDouble(p -> p.box[1]).min().orElse(0);
		double[] box = {1e9, 1e9, 1e9, -1e9, -1e9, -1e9};
		int count = 0;
		int open = 0;

		for (Placed p : own) {
			for (int i = 0; i < p.points.length; i += 3) {
				double y = p.points[i + 1];

				if (y < foot + 0.25 || y > foot + 1.7) {
					continue;
				}

				count++;

				if (!collides(map, p.points[i], y, p.points[i + 2], 0.25)) {
					open++;

					for (int k = 0; k < 3; k++) {
						box[k] = Math.min(box[k], p.points[i + k]);
						box[k + 3] = Math.max(box[k + 3], p.points[i + k]);
					}
				}
			}
		}

		if (count == 0) {
			return;
		}

		double w = box[3] - box[0];
		double h = box[4] - box[1];
		double d = box[5] - box[2];
		boolean bad = open > count * 0.4 && Math.min(w, d) > 0.55 && Math.max(w, d) > 0.85 && h > 0.5;
		Found f = found.computeIfAbsent(prop.type().id, k -> new Found());

		synchronized (f) {
			f.of++;

			if (bad) {
				f.count++;

				if (w * h * d > f.far) {
					f.far = w * h * d;
					f.where = String.format(Locale.ROOT, "%.1fx%.1fx%.1f, %d %% of it, %.2f %.2f %.2f yaw %.0f v%d%s", w, h, d, open * 100 / count, prop.x(), prop.y(), prop.z(), prop.yaw(), prop.variant(), scene.look(prop));
				}
			}
		}
	}

	// --- Boxes that fit ----------------------------------------------------------------------------------------------

	private static final double GRAIN = 0.125;

	/**
	 * What the declared boxes of a kind would be if they held only what one sees ({@code --fit}). By the models of all numbers that stand on the
	 * planet: a place counts if at least half of them have something there. {@code kind}: never more than they are now; {@code kind+}: wherever there
	 * is something thick; {@code kind/3}: each of its three forms (number modulo three) for itself.
	 */
	static int fit(String out, List<String> kinds) throws java.io.IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		Map<String, Map<Integer, OsmaraMap.Prop>> used = new java.util.TreeMap<>();

		for (List<OsmaraMap.Prop> list : map.allProps()) {
			for (OsmaraMap.Prop prop : list) {
				used.computeIfAbsent(prop.type().id, k -> new java.util.TreeMap<>()).putIfAbsent(prop.variant(), prop);
			}
		}

		try (PrintStream file = new PrintStream(out, java.nio.charset.StandardCharsets.UTF_8)) {
			for (String kind : kinds) {
				boolean more = kind.endsWith("+");
				String[] parts = kind.replace("+", "").split("/");
				int forms = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;

				for (int form = 0; form < forms; form++) {
					int which = form;
					List<OsmaraMap.Prop> props = used.getOrDefault(parts[0], Map.of()).values().stream().filter(p -> Math.floorMod(p.variant(), forms) == which).limit(40).toList();

					if (!props.isEmpty()) {
						file.println(parts[0] + (forms > 1 ? "/" + forms + ":" + form : "") + " " + fit(props, more));
					}
				}
			}
		}

		return 0;
	}

	private static String fit(List<OsmaraMap.Prop> props, boolean more) {
		OsmaraMap.Prop first = props.getFirst();
		List<AABB> boxes = first.type().solid(new OsmaraMap.Prop(first.type(), 0, 0, 0, 0, 0, 0L, null));

		if (boxes.isEmpty() || more) {
			// (Not solid at all, or not enough: then what it could be.)
			boxes = List.of(props.stream().flatMap(p -> PlanetFloats.local(p).stream()).map(q -> new AABB(Math.min(q[0], q[6]), Math.min(q[1], q[7]), Math.min(q[2], q[8]), Math.max(q[0], q[6]), Math.max(q[1], q[7]), Math.max(q[2], q[8]))).reduce(AABB::minmax).orElseThrow());
		}

		List<AABB> bounds = boxes;
		AABB all = boxes.stream().reduce(AABB::minmax).orElseThrow();
		int w = (int) Math.ceil(all.getXsize() / GRAIN);
		int h = (int) Math.ceil(all.getYsize() / GRAIN);
		int d = (int) Math.ceil(all.getZsize() / GRAIN);
		int[] count = new int[w * h * d];
		List<float[]> clouds = new ArrayList<>();

		for (OsmaraMap.Prop prop : props) {
			boolean[] has = new boolean[w * h * d];
			List<float[]> quads = PlanetFloats.local(prop);

			for (float[] quad : quads) {
				float[] points = PlanetFloats.points(quad, 0.07, 160);
				clouds.add(points);

				for (int i = 0; i < points.length; i += 3) {
					int x = (int) Math.floor((points[i] - all.minX) / GRAIN);
					int y = (int) Math.floor((points[i + 1] - all.minY) / GRAIN);
					int z = (int) Math.floor((points[i + 2] - all.minZ) / GRAIN);

					// (What only just reaches out belongs to the edge.)
					x = x == -1 ? 0 : x == w ? w - 1 : x;
					y = y == -1 ? 0 : y == h ? h - 1 : y;
					z = z == -1 ? 0 : z == d ? d - 1 : z;

					if (x >= 0 && y >= 0 && z >= 0 && x < w && y < h && z < d) {
						has[(x * h + y) * d + z] = true;
					}
				}
			}

			// What is between two sides of a thing is in it: from left to right and from front to back, or below its top.
			boolean[] in = has.clone();

			for (int x = 0; x < w; x++) {
				for (int y = 0; y < h; y++) {
					for (int z = 0; z < d; z++) {
						if (!has[(x * h + y) * d + z]) {
							int sides = 0;

							for (int side = 0; side < 6; side++) {
								int dx = side == 0 ? -1 : side == 1 ? 1 : 0;
								int dy = side == 2 ? -1 : side == 3 ? 1 : 0;
								int dz = side == 4 ? -1 : side == 5 ? 1 : 0;

								for (int xx = x, yy = y, zz = z; xx >= 0 && yy >= 0 && zz >= 0 && xx < w && yy < h && zz < d; xx += dx, yy += dy, zz += dz) {
									if (has[(xx * h + yy) * d + zz]) {
										sides |= 1 << side;
										break;
									}
								}
							}

							boolean across = (sides & 3) == 3 && (sides & 48) == 48;
							boolean over = (sides & 8) == 8 && ((sides & 3) == 3 || (sides & 48) == 48);
							in[(x * h + y) * d + z] = across || over && (y == 0 || (sides & 4) == 4);
						}
					}
				}
			}

			for (int i = 0; i < in.length; i++) {
				count[i] += in[i] ? 1 : 0;
			}
		}

		boolean[] full = new boolean[count.length];

		for (int x = 0; x < w; x++) {
			for (int y = 0; y < h; y++) {
				for (int z = 0; z < d; z++) {
					double px = all.minX + (x + 0.5) * GRAIN;
					double py = all.minY + (y + 0.5) * GRAIN;
					double pz = all.minZ + (z + 0.5) * GRAIN;
					full[(x * h + y) * d + z] = count[(x * h + y) * d + z] * 2 >= props.size() && bounds.stream().anyMatch(b -> b.inflate(0.03).contains(px, py, pz));
				}
			}
		}

		if (more) {
			// (Ropes, twigs and points do not count.)
			boolean[] thick = new boolean[full.length];

			for (int x = 0; x < w; x++) {
				for (int y = 0; y < h; y++) {
					for (int z = 0; z < d; z++) {
						int near = 0;

						for (int i = 0; i < 27 && full[(x * h + y) * d + z]; i++) {
							int xx = x + i % 3 - 1;
							int yy = y + i / 3 % 3 - 1;
							int zz = z + i / 9 - 1;
							near += xx >= 0 && yy >= 0 && zz >= 0 && xx < w && yy < h && zz < d && full[(xx * h + yy) * d + zz] ? 1 : 0;
						}

						thick[(x * h + y) * d + z] = near >= 10;
					}
				}
			}

			System.arraycopy(thick, 0, full, 0, full.length);
		}

		// Cut in two where it leaves out the most air, again and again, as long as another box is worth it.
		List<int[]> parts = new ArrayList<>();
		int[] whole = shrink(full, h, d, new int[] {0, 0, 0, w, h, d});

		if (whole == null) {
			return "nothing";
		}

		parts.add(whole);

		while (parts.size() < 9) {
			int[] best = null;
			int[] one = null;
			int[] two = null;
			double most = Math.max(0.11, volume(whole) * GRAIN * GRAIN * GRAIN * 0.035);

			for (int[] part : parts) {
				for (int axis = 0; axis < 3; axis++) {
					for (int cut = part[axis] + 1; cut < part[axis + 3]; cut++) {
						int[] a = part.clone();
						int[] b = part.clone();
						a[axis + 3] = cut;
						b[axis] = cut;
						a = shrink(full, h, d, a);
						b = shrink(full, h, d, b);

						if (a == null || b == null) {
							continue;
						}

						double saved = (volume(part) - volume(a) - volume(b)) * GRAIN * GRAIN * GRAIN;

						if (saved > most) {
							most = saved;
							best = part;
							one = a;
							two = b;
						}
					}
				}
			}

			if (best == null) {
				break;
			}

			parts.remove(best);
			parts.add(one);
			parts.add(two);
		}

		int seen = 0;

		for (boolean f : full) {
			seen += f ? 1 : 0;
		}

		StringBuilder text = new StringBuilder();
		double after = 0;

		for (int[] p : parts) {
			double[] box = {all.minX + p[0] * GRAIN, all.minY + p[1] * GRAIN, all.minZ + p[2] * GRAIN, all.minX + p[3] * GRAIN, all.minY + p[4] * GRAIN, all.minZ + p[5] * GRAIN};
			double[] tight = {1e9, 1e9, 1e9, -1e9, -1e9, -1e9};

			for (float[] cloud : clouds) {
				for (int i = 0; i < cloud.length; i += 3) {
					if (cloud[i] >= box[0] - 0.01 && cloud[i + 1] >= box[1] - 0.01 && cloud[i + 2] >= box[2] - 0.01 && cloud[i] <= box[3] + 0.01 && cloud[i + 1] <= box[4] + 0.01 && cloud[i + 2] <= box[5] + 0.01) {
						for (int k = 0; k < 3; k++) {
							tight[k] = Math.min(tight[k], cloud[i + k]);
							tight[k + 3] = Math.max(tight[k + 3], cloud[i + k]);
						}
					}
				}
			}

			if (tight[3] - tight[0] < 0.04 || tight[4] - tight[1] < 0.04 || tight[5] - tight[2] < 0.04) {
				tight = box;
			}

			for (int k = 0; k < 6; k++) {
				double v = k < 3 ? Math.max(box[k], Math.min(tight[k], box[k] + GRAIN)) : Math.min(box[k], Math.max(tight[k], box[k] - GRAIN));
				// (Never beyond what it was.)
				v = k == 0 ? Math.max(v, all.minX) : k == 1 ? Math.max(v, all.minY) : k == 2 ? Math.max(v, all.minZ) : k == 3 ? Math.min(v, all.maxX) : k == 4 ? Math.min(v, all.maxY) : Math.min(v, all.maxZ);
				text.append(text.isEmpty() ? "" : ", ").append(java.math.BigDecimal.valueOf(Math.round(v * 100) / 100.0).stripTrailingZeros().toPlainString());
			}

			after += volume(p) * GRAIN * GRAIN * GRAIN;
		}

		double before = boxes.stream().mapToDouble(b -> b.getXsize() * b.getYsize() * b.getZsize()).sum();
		return String.format(Locale.ROOT, "[%d numbers, %d boxes %.2f -> %d boxes %.2f, seen %.2f] %s", props.size(), boxes.size(), before, parts.size(), after, seen * GRAIN * GRAIN * GRAIN, text);
	}

	private static double volume(int[] p) {
		return (p[3] - p[0]) * (double) (p[4] - p[1]) * (p[5] - p[2]);
	}

	/** A part made as small as what is in it (null: nothing is). */
	private static int @org.jspecify.annotations.Nullable [] shrink(boolean[] full, int h, int d, int[] part) {
		int[] out = {99999, 99999, 99999, -1, -1, -1};

		for (int x = part[0]; x < part[3]; x++) {
			for (int y = part[1]; y < part[4]; y++) {
				for (int z = part[2]; z < part[5]; z++) {
					if (full[(x * h + y) * d + z]) {
						out[0] = Math.min(out[0], x);
						out[1] = Math.min(out[1], y);
						out[2] = Math.min(out[2], z);
						out[3] = Math.max(out[3], x + 1);
						out[4] = Math.max(out[4], y + 1);
						out[5] = Math.max(out[5], z + 1);
					}
				}
			}
		}

		return out[3] < 0 ? null : out;
	}
}
