package com.phiro.sabercraft.client.voyage.craft;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.voyage.vehicle.Craft;

/**
 * Development tool, Phase 34: what one bumps into at the ships that stand about, made from their models. The model is
 * looked at in small columns ({@link #CELL}); where its surface goes down there is hull above, where it goes up there is
 * hull below, and equal columns side by side become one box. {@link #write} makes the file the game reads
 * ({@link Craft}), {@link #check} compares it with the models as they are now.
 */
public final class Hulls {
	private static final float CELL = 0.25F;
	/** The surface is felt at points as close as this, and heights are told apart as finely. */
	private static final float STEP = 0.09F;
	private static final float HIGH = 0.1F;
	/** Columns whose floor and roof differ by less become one box. */
	private static final float EVEN = 0.13F;
	/** What is thinner in both directions is a wire, an aerial. */
	private static final float WIRE = 0.15F;

	/** Which way the surface looks there. */
	private static final int UP = 1;
	private static final int DOWN = 2;
	private static final int SIDE = 4;

	private Hulls() {
	}

	/** The crafts by the names under which {@link Craft} looks for them. */
	private static Map<String, Consumer<MeshBuilder>> crafts() {
		Map<String, Consumer<MeshBuilder>> all = new LinkedHashMap<>();
		all.put("falcon.up", b -> Falcon.draw(b, 0.0F, 0.0F, 0.0F, false, 2, 0.0F));
		all.put("falcon.down", b -> Falcon.draw(b, 1.0F, 0.0F, 0.0F, false, 2, 0.0F));
		all.put("freighter.0", b -> Haulers.draw(b, 0, 0.0F, 0.0F, false, 2, 0.0F));
		all.put("freighter.1", b -> Haulers.draw(b, 1, 0.0F, 0.0F, false, 2, 0.0F));
		all.put("freighter.2", b -> Haulers.draw(b, 2, 0.0F, 0.0F, false, 2, 0.0F));

		for (int i = 0; i < Craft.SKIFFS; i++) {
			int kind = i;
			all.put("skiff." + i, b -> Boats.skiff(b, kind, 0.0F, false, 2, 0.0F));
		}

		all.put("shuttle", b -> Shuttle.draw(b, 0.0F, 1.0F, 1.0F, 0.0F, 2, 0.0F));
		all.put("xwing", b -> Fighters.xwing(b, 0xB8402E, 0.0F, 1.0F, 0.0F, 2, 0.0F, false));
		all.put("tie", b -> Ties.fighter(b, 0, 0.0F, 2, 0.0F));
		all.put("petrel", b -> {
			b.translate(0.0, Stormcraft.PETREL_HIGH, 0.0);
			Stormcraft.petrel(b, 0, 1.0F, 0.0F, 2, 0.0F, 0.0F, false);
		});
		all.put("fogboat", b -> Boats.fogboat(b, 0.0F, false, 2, 0.0F, 0.0F));
		return all;
	}

	/** What is made of a few boxes by hand (its floor has to be even, its rails thin): only compared. */
	private static Map<String, Consumer<MeshBuilder>> byHand() {
		Map<String, Consumer<MeshBuilder>> all = new LinkedHashMap<>();
		all.put("lift.0", b -> Harbour.lift(b, 0.0F, 2, false, 4.2F));
		all.put("lift.1", b -> Harbour.tray(b, 0));

		for (int i = 0; i < 3; i++) {
			int kind = i;
			all.put("crate." + i, b -> Harbour.crate(b, kind, 2));
		}

		all.put("lamp.0", b -> Harbour.lamp(b, 0, false, 2, 0.0F));
		all.put("speeder", b -> Speeder.draw(b, 0, 0.0F, false, 2, 0.0F));
		return all;
	}

	/** One small column: where its surface is and which way it looks (by height), and how far it reaches sideways. */
	private static final class Column {
		private final TreeMap<Integer, Integer> hits = new TreeMap<>();
		/** Per height: the lowest and highest point, and how far it goes to each side. */
		private final Map<Integer, float[]> reach = new HashMap<>();

		void hit(float x, float y, float z, int way) {
			int at = (int) Math.floor(y / HIGH);
			this.hits.merge(at, way, (a, b) -> a | b);
			float[] r = this.reach.computeIfAbsent(at, k -> new float[] {y, y, x, x, z, z});
			r[0] = Math.min(r[0], y);
			r[1] = Math.max(r[1], y);
			r[2] = Math.min(r[2], x);
			r[3] = Math.max(r[3], x);
			r[4] = Math.min(r[4], z);
			r[5] = Math.max(r[5], z);
		}

		/** What is hull in it, from below: y0, y1, x0, x1, z0, z1. */
		List<float[]> solid() {
			List<float[]> list = new ArrayList<>();
			float[] now = null;
			int last = 0;
			int lastWay = 0;

			for (Map.Entry<Integer, Integer> hit : this.hits.entrySet()) {
				float[] r = this.reach.get(hit.getKey());
				int way = hit.getValue();
				boolean on = now != null && (hit.getKey() - last <= 4 || (lastWay & UP) == 0 && (lastWay & DOWN) != 0 || (way & UP) != 0 && (way & DOWN) == 0 && (lastWay & UP) == 0);

				if (!on) {
					now = r.clone();
					list.add(now);
				} else {
					now[1] = Math.max(now[1], r[1]);
					now[2] = Math.min(now[2], r[2]);
					now[3] = Math.max(now[3], r[3]);
					now[4] = Math.min(now[4], r[4]);
					now[5] = Math.max(now[5], r[5]);
				}

				last = hit.getKey();
				lastWay = way;
			}

			return list;
		}
	}

	private static Map<Long, Column> columns(Consumer<MeshBuilder> draw) {
		Map<Long, Column> columns = new HashMap<>();
		MeshBuilder builder = new MeshBuilder((layer, p, nx, ny, nz, colours, light, fixed, anim, samples) -> {
			if (layer != Layer.SOLID && layer != Layer.GLASS) {
				return;
			}

			for (int t = 0; t < 2; t++) {
				int b = (t + 1) * 5;
				int c = (t + 2) * 5;
				float ux = p[b] - p[0];
				float uy = p[b + 1] - p[1];
				float uz = p[b + 2] - p[2];
				float vx = p[c] - p[0];
				float vy = p[c + 1] - p[1];
				float vz = p[c + 2] - p[2];
				int n = Math.max(1, (int) Math.ceil(Math.max(Math.sqrt(ux * ux + uy * uy + uz * uz), Math.sqrt(vx * vx + vy * vy + vz * vz)) / STEP));
				double wide = Math.sqrt(Math.pow(uy * vz - uz * vy, 2) + Math.pow(uz * vx - ux * vz, 2) + Math.pow(ux * vy - uy * vx, 2));

				if (wide < 1.0E-7) {
					continue;
				}

				double up = (uz * vx - ux * vz) / wide;
				int way = up > 0.3 ? UP : up < -0.3 ? DOWN : SIDE;

				for (int i = 0; i <= n; i++) {
					for (int k = 0; k <= n - i; k++) {
						float s = (float) i / n;
						float q = (float) k / n;
						float x = p[0] + ux * s + vx * q;
						float y = p[1] + uy * s + vy * q;
						float z = p[2] + uz * s + vz * q;
						int cx = (int) Math.floor(x / CELL);
						int cz = (int) Math.floor(z / CELL);
						columns.computeIfAbsent((long) cx << 32 | cz & 0xFFFFFFFFL, at -> new Column()).hit(x, y, z, way);
					}
				}
			}
		});
		draw.accept(builder);
		return columns;
	}

	/** The boxes of a model (x0 y0 z0 x1 y1 z1). */
	static List<double[]> boxes(String name, Consumer<MeshBuilder> draw) {
		record Piece(int x, int z, float[] at) {
		}

		Map<Long, List<float[]>> solid = new TreeMap<>();
		columns(draw).forEach((at, column) -> solid.put(at, new ArrayList<>(column.solid())));
		List<Piece> pieces = new ArrayList<>();

		solid.forEach((at, list) -> {
			for (float[] one : list) {
				pieces.add(new Piece((int) (at >> 32), (int) (long) at, one));
			}
		});

		// (The ramp has steps of its own, see Craft.)
		if (name.equals("falcon.down")) {
			double[] r = Craft.RAMP;

			for (Piece piece : pieces) {
				double x = (piece.x + 0.5) * CELL;
				double z = (piece.z + 0.5) * CELL;

				if (Math.abs(x - r[0]) < r[4] + 0.25 && z < r[2] + 0.1 && z > r[2] - r[3] - 0.3) {
					List<float[]> list = solid.get((long) piece.x << 32 | piece.z & 0xFFFFFFFFL);

					boolean shaft = Math.abs(x - r[0]) < r[4] && z < r[2] - 1.0 && z > r[2] - 6.1;
					// (The shaft it closes is hollow up to its ceiling; over that there is the roof.)
					float ceiling = (float) Craft.ceiling(z);

					if (piece.at[0] < 2.45F && piece.at[1] < 4.0F || shaft && piece.at[1] < ceiling + 0.1F) {
						list.remove(piece.at);
					} else if (shaft) {
						piece.at[0] = Math.max(piece.at[0], ceiling);
					}
				}
			}
		}

		List<double[]> boxes = new ArrayList<>();

		for (Piece first : pieces) {
			List<float[]> list = solid.get((long) first.x << 32 | first.z & 0xFFFFFFFFL);

			if (!list.contains(first.at)) {
				continue;
			}

			float[] range = {first.at[0], first.at[0], first.at[1], first.at[1]};
			List<List<float[]>> rows = new ArrayList<>();
			int x1 = first.x;

			for (int z = first.z;; z++) {
				List<float[]> row = new ArrayList<>();

				for (int x = first.x; z == first.z || x <= x1; x++) {
					float[] next = like(solid.get((long) x << 32 | z & 0xFFFFFFFFL), range);

					if (next == null) {
						break;
					}

					row.add(next);

					if (z == first.z) {
						x1 = x;
					}
				}

				if (row.size() < x1 - first.x + 1) {
					break;
				}

				rows.add(row);
			}

			float[] all = first.at.clone();

			for (int k = 0; k < rows.size(); k++) {
				for (int i = 0; i < rows.get(k).size(); i++) {
					float[] one = rows.get(k).get(i);
					solid.get((long) (first.x + i) << 32 | (first.z + k) & 0xFFFFFFFFL).remove(one);
					all[0] = Math.min(all[0], one[0]);
					all[1] = Math.max(all[1], one[1]);
					all[2] = Math.min(all[2], one[2]);
					all[3] = Math.max(all[3], one[3]);
					all[4] = Math.min(all[4], one[4]);
					all[5] = Math.max(all[5], one[5]);
				}
			}

			if (all[3] - all[2] < WIRE && all[5] - all[4] < WIRE || all[1] - all[0] < 0.05F && all[0] > 0.3F && (all[3] - all[2]) * (all[5] - all[4]) < 0.1F) {
				continue;
			}

			// (A little thickness, or one falls through a sheet.)
			boxes.add(new double[] {all[2], Math.min(all[0], all[1] - 0.06F), all[4], Math.max(all[3], all[2] + 0.04F), all[1], Math.max(all[5], all[4] + 0.04F)});
		}

		return boxes;
	}

	/** One of a column's pieces that is as high as what is there already (which then holds it too), or null. */
	private static float @org.jspecify.annotations.Nullable [] like(@org.jspecify.annotations.Nullable List<float[]> list, float[] range) {
		if (list != null) {
			for (float[] one : list) {
				float low = Math.min(range[0], one[0]);
				float lowest = Math.max(range[1], one[0]);
				float high = Math.min(range[2], one[1]);
				float highest = Math.max(range[3], one[1]);

				if (lowest - low <= EVEN && highest - high <= EVEN) {
					range[0] = low;
					range[1] = lowest;
					range[2] = high;
					range[3] = highest;
					return one;
				}
			}
		}

		return null;
	}

	/** Writes the file of all crafts. */
	public static void write(Path out) throws IOException {
		StringBuilder text = new StringBuilder("# What one bumps into at the ships that stand about (centimetres: x0 y0 z0 x1 y1 z1), made from their models:\n# PlanetPreview --hulls <this file>. Not to be changed by hand.\n");

		for (Map.Entry<String, Consumer<MeshBuilder>> craft : crafts().entrySet()) {
			List<double[]> boxes = boxes(craft.getKey(), craft.getValue());
			text.append("== ").append(craft.getKey()).append('\n');

			for (double[] box : boxes) {
				for (int i = 0; i < 6; i++) {
					text.append(i == 0 ? "" : " ").append(Math.round(box[i] * 100.0));
				}

				text.append('\n');
			}

			System.out.println(craft.getKey() + " " + boxes.size() + " boxes");
		}

		Files.writeString(out, text, StandardCharsets.UTF_8);
	}

	/** Compares what one bumps into with what one sees, at every craft one can walk up to. One line each that does not fit. */
	public static List<String> check() {
		List<String> bad = new ArrayList<>();
		Map<String, Consumer<MeshBuilder>> all = new LinkedHashMap<>(crafts());
		all.putAll(byHand());

		for (Map.Entry<String, Consumer<MeshBuilder>> craft : all.entrySet()) {
			String name = craft.getKey();
			String kind = name.contains(".") ? name.substring(0, name.indexOf('.')) : name;
			int number = kind.equals("falcon") || !name.contains(".") ? 0 : Integer.parseInt(name.substring(name.indexOf('.') + 1));
			double[][] boxes = Craft.list(kind, number, name.endsWith("down") ? 1 : 0);
			// (By hand: chains, rails and beams over one's head are left out.)
			String told = compare(name, columns(craft.getValue()), boxes, crafts().containsKey(name) ? 0.08 : 0.65);

			if (told != null) {
				bad.add(told);
			}
		}

		return bad;
	}

	/**
	 * Walks, jumps and drops everywhere at every craft, straight and turned: one line per place where one gets into what
	 * is seen. Small places (an edge, a corner) count from so many cells on.
	 */
	public static List<String> walk(String only, double least) {
		List<String> bad = new ArrayList<>();
		// (What is made by hand has ropes, beams and arms over one's head, only those are asked for by name.)
		Map<String, Consumer<MeshBuilder>> all = new LinkedHashMap<>(crafts());

		if (!only.isEmpty()) {
			all.putAll(byHand());
		}

		all.forEach((name, draw) -> {
			if (only.isEmpty() || name.startsWith(only)) {
				String kind = name.contains(".") ? name.substring(0, name.indexOf('.')) : name;
				int number = kind.equals("falcon") || !name.contains(".") ? 0 : Integer.parseInt(name.substring(name.indexOf('.') + 1));

				for (float yaw : new float[] {0.0F, 35.0F}) {
					bad.addAll(HullWalk.check(name, kind, number, name.endsWith("down") ? 1 : 0, draw, yaw, least));
				}
			}
		});
		return bad;
	}

	/** How much of what is seen up to a man's height over any floor has nothing in it, and the other way round (blocks²). */
	private static @org.jspecify.annotations.Nullable String compare(String name, Map<Long, Column> columns, double[][] boxes, double most) {
		double open = 0.0;
		double empty = 0.0;
		double all = 0.0;
		String where = "";
		Map<Long, List<float[]>> solid = new HashMap<>();
		columns.forEach((at, column) -> solid.put(at, column.solid()));
		int reach = Math.round(20.0F / CELL);
		int high = Math.round(8.0F / HIGH);
		java.util.BitSet[] full = new java.util.BitSet[4 * reach * reach];

		for (double[] b : boxes) {
			for (int i = (int) Math.ceil(b[0] / CELL - 0.5); (i + 0.5) * CELL <= b[3]; i++) {
				for (int k = (int) Math.ceil(b[2] / CELL - 0.5); (k + 0.5) * CELL <= b[5]; k++) {
					int at = (i + reach) * 2 * reach + k + reach;
					full[at] = full[at] == null ? new java.util.BitSet(high) : full[at];
					full[at].set(Math.clamp((int) Math.ceil((b[1] - 0.05) / HIGH), 0, high), Math.clamp((int) Math.floor((b[4] - 0.05) / HIGH) + 1, 0, high));
				}
			}
		}

		for (int i = -reach; i < reach; i++) {
			for (int k = -reach; k < reach; k++) {
				double mx = (i + 0.5) * CELL;
				double mz = (k + 0.5) * CELL;
				java.util.BitSet in = full[(i + reach) * 2 * reach + k + reach];
				List<float[]> seen = solid.getOrDefault((long) (int) Math.floor(mx / CELL) << 32 | (int) Math.floor(mz / CELL) & 0xFFFFFFFFL, List.of());

				for (int j = 0; j < high; j++) {
					float my = 0.05F + j * HIGH;
					boolean mesh = seen.stream().anyMatch(s -> my >= s[0] && my <= s[1] && mx >= s[2] && mx <= s[3] && mz >= s[4] && mz <= s[5]);
					boolean box = in != null && in.get(j);
					double part = CELL * CELL * HIGH;
					all += mesh ? part : 0.0;

					if (mesh && !box) {
						open += part;
						where = String.format(Locale.ROOT, "%.1f %.1f %.1f", mx, my, mz);
					} else if (box && !mesh) {
						empty += part;
					}
				}
			}
		}

		String told = String.format(Locale.ROOT, "%s: hull %.1f, open %.1f, bumps into nothing %.1f blocks³, %d boxes (open last at %s)", name, all, open, empty, boxes.length, where);
		System.out.println(told);
		// (Thin and slanting things, a wing, a panel, are a little thicker as boxes.)
		return open > most * all || empty > 0.10 * all + 3.0 ? told : null;
	}

	// --- To look at ---------------------------------------------------------------------------------------

	private static void show(MeshBuilder b, String name) {
		String kind = name.contains(".") ? name.substring(0, name.indexOf('.')) : name;
		int number = kind.equals("falcon") || !name.contains(".") ? 0 : Integer.parseInt(name.substring(name.indexOf('.') + 1));
		b.layer(Layer.SOLID).worldLight();
		int i = 0;

		for (double[] box : Craft.list(kind, number, name.endsWith("down") ? 1 : 0)) {
			int shade = 0x90 + Math.floorMod(i++ * 37, 0x60);
			b.colour(shade << 16 | shade << 8 | 0x70).box(box[0], box[1], box[2], box[3], box[4], box[5]);
		}

		b.white();
	}

	static void falconDown(MeshBuilder b) {
		show(b, "falcon.down");
	}

	static void falconUp(MeshBuilder b) {
		show(b, "falcon.up");
	}

	static void freighter0(MeshBuilder b) {
		show(b, "freighter.0");
	}

	static void freighter1(MeshBuilder b) {
		show(b, "freighter.1");
	}

	static void freighter2(MeshBuilder b) {
		show(b, "freighter.2");
	}

	static void skiff(MeshBuilder b) {
		show(b, "skiff.0");
	}

	static void shuttle(MeshBuilder b) {
		show(b, "shuttle");
	}

	static void xwing(MeshBuilder b) {
		show(b, "xwing");
	}

	static void tie(MeshBuilder b) {
		show(b, "tie");
	}

	static void petrel(MeshBuilder b) {
		show(b, "petrel");
	}

	static void fogboat(MeshBuilder b) {
		show(b, "fogboat");
	}
}
