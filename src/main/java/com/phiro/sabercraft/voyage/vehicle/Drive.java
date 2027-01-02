package com.phiro.sabercraft.voyage.vehicle;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.Terrain;
import com.phiro.sabercraft.voyage.Ways;

/**
 * Phase 34: where a speeder can get to by itself: all ground that hangs together with the roads and is
 * wide and even enough for it, and in it the places where it can stand without being in the way (level,
 * wide, under the open sky, no door beside it). Roofs, balconies, towers, rooms and ledges are not in it,
 * because no way for a speeder leads there.
 *
 * <p>Reckoned once from the map ({@link #reckon}, PlanetPreview --drive) and kept as a file; read when the
 * speeder is called for the first time.
 */
public final class Drive {
	private static final String FILE = "/assets/sabercraft/planet/drive.bin";
	private static final int SIZE = Osmara.SIZE;
	/** So many heights over each other are kept in a column (a bridge over a road). */
	private static final int LAYERS = 3;
	/** What it climbs from one cell to the next, and how uneven the ground under it may be. */
	private static final double STEP = 1.02;
	private static final double UNEVEN = 1.6;
	private static final double LEVEL = 0.56;
/** Streets of their own, with stairs or a cliff between them and the roads: the quays of the towns, the valley of the bones. */
	private static final double[][] OWN = {{284.2, 87.0, 238.6}, {321.5, 80.0, 205.5}, {300.5, 86.0, 235.5}, {244.5, 86.4, 271.5}, {345.0, 86.0, 268.0}, {287.2, 84.0, 322.8}, {286.5, 84.0, 328.5}, {313.5, 84.0, 363.5},
			{594.5, 47.8, 588.5}};
	private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
	private static @Nullable Drive known;

	/** The heights in halves (+ 1; 0: none), layer by layer. */
	private final short[] high;
	/** Whether it can stand there. */
	private final boolean[] stand;

	private Drive(short[] high, boolean[] stand) {
		this.high = high;
		this.stand = stand;
	}

	public static synchronized Drive get() {
		if (known == null) {
			known = read();
		}

		return known;
	}

	/** Where it can wait, and the way it comes there (first the far end), in the planet's space. */
	public record Arrival(Vec3 at, List<Vec3> way) {
	}

	// --- For the call ---------------------------------------------------------------------------------------

	/** Whether one stands on ground a speeder can come to. */
	public boolean on(Vec3 at) {
		return this.cell(at, 1.7) >= 0;
	}

	private int cell(Vec3 at, double reach) {
		int best = -1;
		double least = reach;

		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				int x = Mth.floor(at.x) + dx;
				int z = Mth.floor(at.z) + dz;

				for (int l = 0; l < LAYERS && inside(x, z); l++) {
					int i = index(x, z, l);
					double off = Math.abs(this.y(i) - at.y) + 0.2 * (Math.abs(dx) + Math.abs(dz));

					if (this.high[i] > 0 && off < least) {
						least = off;
						best = i;
					}
				}
			}
		}

		return best;
	}

	/**
	 * The best places for it to wait at round somebody, the best first: near by, rather on the same height than
	 * far below, and with room.
	 *
	 * @param least how near it may come
	 */
	public List<Vec3> places(Vec3 near, double least, double most, int count) {
		record Place(Vec3 at, double far) {
		}

		List<Place> all = new ArrayList<>();
		int r = Mth.ceil(most);

		for (int x = Mth.floor(near.x) - r; x <= Mth.floor(near.x) + r; x++) {
			for (int z = Mth.floor(near.z) - r; z <= Mth.floor(near.z) + r; z++) {
				double far = Math.hypot(x + 0.5 - near.x, z + 0.5 - near.z);

				if (!inside(x, z) || far > most) {
					continue;
				}

				for (int l = 0; l < LAYERS; l++) {
					int i = index(x, z, l);

					if (this.high[i] > 0 && this.stand[i]) {
						double off = Math.abs(this.y(i) - near.y);

						if (far >= least || off > 3.0) {
							all.add(new Place(new Vec3(x + 0.5, this.y(i), z + 0.5), far + off * 1.6));
						}
					}
				}
			}
		}

		all.sort(java.util.Comparator.comparingDouble(Place::far));
		List<Vec3> best = new ArrayList<>();

		// (Not ten cells of the same corner.)
		for (Place place : all) {
			if (best.stream().noneMatch(at -> at.distanceToSqr(place.at) < 4.0)) {
				best.add(place.at);

				if (best.size() == count) {
					break;
				}
			}
		}

		return best;
	}

	/** The ground of the roads round a point beside them (a yard, a landing), the nearest first. */
	public List<Vec3> beside(Vec3 at, double most, int count) {
		List<Vec3> all = new ArrayList<>();
		int r = Mth.ceil(most);

		for (int x = Mth.floor(at.x) - r; x <= Mth.floor(at.x) + r; x++) {
			for (int z = Mth.floor(at.z) - r; z <= Mth.floor(at.z) + r; z++) {
				for (int l = 0; l < LAYERS && inside(x, z); l++) {
					Vec3 cell = this.at(index(x, z, l));

					if (this.high[index(x, z, l)] > 0 && Math.abs(cell.y - at.y) < 3.0 && cell.distanceTo(at) <= most) {
						all.add(cell);
					}
				}
			}
		}

		all.sort(java.util.Comparator.comparingDouble(at::distanceToSqr));
		return all.size() > count ? all.subList(0, count) : all;
	}

	/**
	 * A way for it to a place, along the ground: from as near as {@code least} to as far as {@code most} blocks off,
	 * and there from where {@code hidden} says that nobody sees it begin; null: there is none that long.
	 */
	public @Nullable List<Vec3> way(Vec3 to, double least, double most, Predicate<Vec3> hidden) {
		return this.search(to, most, (at, far) -> far >= least && hidden.test(at));
	}

	/** The way from where it stands, null: too far or none. */
	public @Nullable List<Vec3> way(Vec3 from, Vec3 to, double most) {
		int start = this.cell(from, 2.2);
		return start < 0 ? null : this.search(to, most, (at, far) -> at.distanceToSqr(this.at(start)) < 0.3);
	}

	private @Nullable List<Vec3> search(Vec3 to, double most, BiPredicate<Vec3, Double> done) {
		int goal = this.cell(to, 1.2);

		if (goal < 0) {
			return null;
		}

		it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap before = new it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap();
		it.unimi.dsi.fastutil.ints.Int2DoubleOpenHashMap far = new it.unimi.dsi.fastutil.ints.Int2DoubleOpenHashMap();
		record Node(int cell, double far) {
		}

		java.util.PriorityQueue<Node> queue = new java.util.PriorityQueue<>(java.util.Comparator.comparingDouble(Node::far));
		queue.add(new Node(goal, 0.0));
		far.put(goal, 0.0);
		before.put(goal, -1);

		while (!queue.isEmpty()) {
			Node node = queue.poll();

			if (node.far > far.get(node.cell) + 1.0E-9) {
				continue;
			}

			if (done.test(this.at(node.cell), node.far)) {
				List<Vec3> way = new ArrayList<>();

				for (int i = node.cell; i >= 0; i = before.get(i)) {
					way.add(this.at(i));
				}

				return way;
			}

			int column = node.cell % (SIZE * SIZE);
			int x = column % SIZE;
			int z = column / SIZE;

			for (int[] side : SIDES) {
				int next = this.next(x, z, this.y(node.cell), side);
				// (Rather in the middle of a road than along its edge.)
				double cost = node.far + Math.hypot(side[0], side[1]) * (next >= 0 && this.stand[next] ? 1.0 : 1.35);

				if (next >= 0 && cost < most * 1.3 && cost < far.getOrDefault(next, Double.MAX_VALUE)) {
					far.put(next, cost);
					before.put(next, node.cell);
					queue.add(new Node(next, cost));
				}
			}
		}

		return null;
	}

	private int next(int x, int z, double y, int[] side) {
		int nx = x + side[0];
		int nz = z + side[1];

		if (!inside(nx, nz) || side[0] != 0 && side[1] != 0 && (this.near(x + side[0], z, y) < 0 || this.near(x, z + side[1], y) < 0)) {
			return -1;
		}

		return this.near(nx, nz, y);
	}

	private int near(int x, int z, double y) {
		for (int l = 0; l < LAYERS && inside(x, z); l++) {
			int i = index(x, z, l);

			if (this.high[i] > 0 && Math.abs(this.y(i) - y) <= STEP + 0.5) {
				return i;
			}
		}

		return -1;
	}

	private Vec3 at(int i) {
		int column = i % (SIZE * SIZE);
		return new Vec3(column % SIZE + 0.5, this.y(i), column / SIZE + 0.5);
	}

	private double y(int i) {
		return (this.high[i] - 1) * 0.5;
	}

	private static int index(int x, int z, int layer) {
		return (layer * SIZE + z) * SIZE + x;
	}

	private static boolean inside(int x, int z) {
		return x >= 0 && z >= 0 && x < SIZE && z < SIZE;
	}

	// --- The file -------------------------------------------------------------------------------------------

	private static Drive read() {
		short[] high = new short[LAYERS * SIZE * SIZE];
		boolean[] stand = new boolean[high.length];

		try (InputStream file = Drive.class.getResourceAsStream(FILE)) {
			if (file == null) {
				throw new IOException("missing");
			}

			DataInputStream in = new DataInputStream(new java.io.BufferedInputStream(new GZIPInputStream(file)));

			for (int i = 0; i < high.length; i++) {
				short v = in.readShort();
				high[i] = (short) (v & 0x3FFF);
				stand[i] = (v & 0x4000) != 0;
			}
		} catch (IOException e) {
			SaberCraft.LOGGER.error("Could not read {}", FILE, e);
		}

		return new Drive(high, stand);
	}

	public void write(OutputStream file) throws IOException {
		try (DataOutputStream out = new DataOutputStream(new java.io.BufferedOutputStream(new GZIPOutputStream(file)))) {
			for (int i = 0; i < this.high.length; i++) {
				out.writeShort(this.high[i] | (this.stand[i] ? 0x4000 : 0));
			}
		}
	}

	/** How many cells differ from another one's (the file from the map of now). */
	public int differs(Drive other) {
		int n = 0;

		for (int i = 0; i < this.high.length; i++) {
			n += this.high[i] != other.high[i] || this.stand[i] != other.stand[i] ? 1 : 0;
		}

		return n;
	}

	/** 0: nothing, 1: it gets there, 2: it can stand there. */
	public int kind(int x, int z) {
		int kind = 0;

		for (int l = 0; l < LAYERS; l++) {
			int i = index(x, z, l);
			kind = Math.max(kind, this.high[i] == 0 ? 0 : this.stand[i] ? 2 : 1);
		}

		return kind;
	}

	/** Reads it off the map: slow, for the tools. */
	public static Drive reckon() {
		Ways ways = Ways.over(Set.of());
		double[][] floors = new double[SIZE * SIZE][];

		for (int cz = 0; cz < SIZE; cz += 16) {
			for (int cx = 0; cx < SIZE; cx += 16) {
				for (int i = 0; i < 256; i++) {
					int x = cx + (i & 15);
					int z = cz + (i >> 4);
					double[] all = ways.levels(x, z);
					floors[z * SIZE + x] = Arrays.stream(all).filter(y -> !ways.thing(x, y, z)).toArray();
				}
			}
		}

		// Wide enough: the eight cells round it are ground of about the same height.
		double[][] wide = new double[SIZE * SIZE][];

		for (int z = 0; z < SIZE; z++) {
			for (int x = 0; x < SIZE; x++) {
				int fx = x;
				int fz = z;
				wide[z * SIZE + x] = Arrays.stream(floors[z * SIZE + x]).filter(y -> uneven(floors, fx, fz, y, 1) <= UNEVEN).toArray();
			}
		}

		// From the roads on: whatever hangs together.
		short[] high = new short[LAYERS * SIZE * SIZE];
		ArrayDeque<double[]> queue = new ArrayDeque<>();

		for (double[] road : Terrain.roads()) {
			for (int i = 0; i < road.length; i += 3) {
				start(wide, queue, road[i], road[i + 2], road[i + 1]);
			}
		}

		for (OsmaraMap.Mark mark : OsmaraMap.get().marks()) {
			if (mark.name().startsWith("race.")) {
				start(wide, queue, mark.x(), mark.y(), mark.z());
			}
		}

		for (double[] own : OWN) {
			for (int i = 0; i < 81; i++) {
				start(wide, queue, own[0] + i % 9 - 4, own[1], own[2] + i / 9 - 4);
			}
		}

		while (!queue.isEmpty()) {
			double[] at = queue.poll();
			int x = (int) at[0];
			int z = (int) at[2];
			short y = (short) (Math.round(at[1] * 2.0) + 1);
			int free = -1;
			boolean had = false;

			for (int l = LAYERS - 1; l >= 0; l--) {
				int i = index(x, z, l);
				free = high[i] == 0 ? i : free;
				had |= high[i] == y;
			}

			if (had || free < 0) {
				continue;
			}

			high[free] = y;

			for (int s = 0; s < 4; s++) {
				int nx = x + SIDES[s][0];
				int nz = z + SIDES[s][1];

				if (inside(nx, nz)) {
					for (double next : wide[nz * SIZE + nx]) {
						if (Math.abs(next - at[1]) <= STEP) {
							queue.add(new double[] {nx, next, nz});
						}
					}
				}
			}
		}

		islands(wide, high, floors);
		Drive drive = new Drive(high, new boolean[high.length]);
		OsmaraMap map = OsmaraMap.get();

		for (int i = 0; i < high.length; i++) {
			if (high[i] > 0) {
				Vec3 at = drive.at(i);
				drive.stand[i] = drive.roomy(floors, ways, i, at) && !indoors(map, at);
			}
		}

		return drive;
	}

	/** Tells of the larger grounds no road leads to (roofs, decks, and what was forgotten above). */
	private static void islands(double[][] wide, short[] high, double[][] floors) {
		it.unimi.dsi.fastutil.longs.LongOpenHashSet seen = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
		OsmaraMap map = OsmaraMap.get();

		for (int c = 0; c < wide.length; c++) {
			for (double floor : wide[c]) {
				if (!seen.add((long) c << 12 | Math.round(floor * 8.0))) {
					continue;
				}

				ArrayDeque<double[]> queue = new ArrayDeque<>();
				queue.add(new double[] {c % SIZE, floor, c / SIZE});
				int cells = 0;
				boolean had = false;
				double[] sum = new double[3];

				while (!queue.isEmpty()) {
					double[] at = queue.poll();
					int x = (int) at[0];
					int z = (int) at[2];
					cells++;

					for (int n = 0; n < 3; n++) {
						sum[n] += at[n];
					}

					for (int l = 0; l < LAYERS; l++) {
						had |= high[index(x, z, l)] == (short) (Math.round(at[1] * 2.0) + 1);
					}

					for (int s = 0; s < 4; s++) {
						int nx = x + SIDES[s][0];
						int nz = z + SIDES[s][1];

						if (inside(nx, nz)) {
							for (double next : wide[nz * SIZE + nx]) {
								if (Math.abs(next - at[1]) <= STEP && seen.add((long) (nz * SIZE + nx) << 12 | Math.round(next * 8.0))) {
									queue.add(new double[] {nx, next, nz});
								}
							}
						}
					}
				}

				if (!had && cells >= 90) {
					Vec3 at = new Vec3(c % SIZE + 0.5, floor, c / SIZE + 0.5);
					SaberCraft.LOGGER.info(String.format(java.util.Locale.ROOT, "island of %5d cells round %.0f %.0f %.0f, from %.1f %.1f %.1f%s", cells, sum[0] / cells, sum[1] / cells, sum[2] / cells, at.x, at.y, at.z, indoors(map, at) ? " (indoors)" : ""));
				}
			}
		}
	}

	private static boolean indoors(OsmaraMap map, Vec3 at) {
		OsmaraMap.Zone zone = map.zone(at.add(0.0, 0.5, 0.0), "");
		return zone != null && zone.indoors();
	}

	private static void start(double[][] wide, ArrayDeque<double[]> queue, double x, double y, double z) {
		if (inside(Mth.floor(x), Mth.floor(z))) {
			for (double floor : wide[Mth.floor(z) * SIZE + Mth.floor(x)]) {
				if (Math.abs(floor - y) < 2.5) {
					queue.add(new double[] {Mth.floor(x), floor, Mth.floor(z)});
				}
			}
		}
	}

	/** How much the ground round a cell differs in height, or a lot: there is a wall, or an edge. */
	private static double uneven(double[][] floors, int x, int z, double y, int r) {
		double low = y;
		double top = y;

		for (int dx = -r; dx <= r; dx++) {
			for (int dz = -r; dz <= r; dz++) {
				if (!inside(x + dx, z + dz)) {
					return 99.0;
				}

				double best = Double.NaN;

				for (double floor : floors[(z + dz) * SIZE + x + dx]) {
					if (Double.isNaN(best) || Math.abs(floor - y) < Math.abs(best - y)) {
						best = floor;
					}
				}

				if (Double.isNaN(best) || Math.abs(best - y) > STEP * r) {
					return 99.0;
				}

				low = Math.min(low, best);
				top = Math.max(top, best);
			}
		}

		return top - low;
	}

	/** Level, five cells wide, no door beside it, and the sky over most of it. */
	private boolean roomy(double[][] floors, Ways ways, int i, Vec3 at) {
		int x = Mth.floor(at.x);
		int z = Mth.floor(at.z);

		if (uneven(floors, x, z, at.y, 1) > LEVEL || uneven(floors, x, z, at.y, 2) > UNEVEN) {
			return false;
		}

		int sky = 0;

		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				for (int y = -1; y <= 2; y++) {
					if (ways.door(x + dx, at.y + y, z + dz)) {
						return false;
					}
				}

				if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) {
					double[] all = floors[(z + dz) * SIZE + x + dx];
					sky += all.length > 0 && all[all.length - 1] < at.y + 1.8 ? 1 : 0;
				}
			}
		}

		return sky >= 15;
	}
}
