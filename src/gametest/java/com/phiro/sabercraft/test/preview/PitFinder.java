package com.phiro.sabercraft.test.preview;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntConsumer;
import java.util.stream.Collectors;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Development tool: finds every place of the map one can fall into and never climbs out of again (pits, gaps between houses, wells), and writes them down for the
 * game ({@code voyage.Pits}), which puts back whoever lies there. To be run again when an area has changed: {@code PitFinder out.txt [mark,mark...]}.
 */
public final class PitFinder {
	private static final int WIDE = 768;
	private static final int LOW = -16;
	private static final int HIGH = 288;
	private static final byte WATER = 20;
	private static final byte LADDER = 21;
	/** Where one may begin: every closed part of the map needs one. */
	private static final String FROM = "town.quay.lamp,dusk.lobby,dusk.reactor.door,dusk.deck,dusk.observation,choir.gate,choir.gate.in,fort.yard,fort.cells,light.room,light.foot,trench.crabs";
	private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

	/** What stands in a cell: nothing, a height in eighths (12: a fence), water, a ladder. */
	private final byte[] cells = new byte[WIDE * WIDE * HIGH];
	private final boolean leaps;

	private PitFinder(OsmaraMap map, Set<String> overlays, boolean leaps) {
		this.leaps = leaps;
		Map<BlockState, Byte> known = new HashMap<>();

		for (int cx = 0; cx < WIDE >> 4; cx++) {
			for (int cz = 0; cz < WIDE >> 4; cz++) {
				map.chunk(cx, cz, overlays, (x, y, z, state) -> {
					if (x >= 0 && z >= 0 && x < WIDE && z < WIDE && y >= LOW && y < LOW + HIGH) {
						this.cells[index(x, y, z)] = known.computeIfAbsent(state, PitFinder::height);
					}
				});
			}
		}
	}

	private static byte height(BlockState state) {
		if (state.getBlock() instanceof LadderBlock || state.getBlock() instanceof VineBlock || state.getBlock() instanceof GrowingPlantBlock) {
			return LADDER;
		}

		if (state.getBlock() instanceof DoorBlock || state.getBlock() instanceof FenceGateBlock || state.getBlock() instanceof TrapDoorBlock) {
			return 0;
		}

		VoxelShape shape = state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);

		if (shape.isEmpty()) {
			return state.getFluidState().isEmpty() ? 0 : WATER;
		}

		return shape.min(Direction.Axis.Y) > 0.01 ? 8 : (byte) Math.clamp(Math.round(shape.max(Direction.Axis.Y) * 8.0), 1, 12);
	}

	private static int index(int x, int y, int z) {
		return (x * WIDE + z) * HIGH + y - LOW;
	}

	private int cell(int x, int y, int z) {
		return x < 0 || z < 0 || x >= WIDE || z >= WIDE || y < LOW ? 8 : y >= LOW + HIGH ? 0 : this.cells[index(x, y, z)];
	}

	private static boolean free(int cell) {
		return cell == 0 || cell >= WATER;
	}

	/** How high the feet are if one stands (swims, hangs) in that cell, or not a number. */
	private double feet(int x, int y, int z) {
		int here = this.cell(x, y, z);
		int under = this.cell(x, y - 1, z);

		if (here >= 8 && here < WATER || here == 0 && (under < 8 || under >= WATER)) {
			return Double.NaN;
		}

		double at = here >= WATER ? y : here > 0 ? y + here / 8.0 : y + (under - 8) / 8.0;
		return free(this.cell(x, y + 1, z)) && (at + 1.8 <= y + 2.01 || free(this.cell(x, y + 2, z))) ? at : Double.NaN;
	}

	private boolean open(int x, int z, double from, double to) {
		for (int y = (int) Math.floor(from + 1.0E-6); y < to - 1.0E-6; y++) {
			int cell = this.cell(x, y, z);

			if (!free(cell) && y + Math.min(cell, 8) / 8.0 > from + 1.0E-6) {
				return false;
			}
		}

		return true;
	}

	/** Where one gets to from a cell with one step, jump, fall (or leap). */
	private void ways(int x, int y, int z, IntConsumer to) {
		double feet = this.feet(x, y, z);
		boolean swims = this.cell(x, y, z) == WATER;

		for (int d = -1; d <= 1; d += 2) {
			if ((this.cell(x, y, z) >= WATER || this.cell(x, y + d, z) >= WATER) && !Double.isNaN(this.feet(x, y + d, z))) {
				to.accept(index(x, y + d, z));
			}
		}

		for (int[] side : SIDES) {
			if (side[0] == 0 || side[1] == 0 || this.open(x + side[0], z, feet + 0.6, feet + 1.8) && this.open(x, z + side[1], feet + 0.6, feet + 1.8)) {
				this.step(x, y, z, x + side[0], z + side[1], feet, swims ? 1.0 : 1.26, to);
			}

			if (swims) {
				continue;
			}

			for (int far = 2; far <= 4; far++) {
				this.over(x, y, z, side, far, feet, 1.2, far == 2 ? 1.1 : far == 3 ? 0.6 : 0.1, to);
			}

			for (int far = 1; this.leaps && far <= 7; far++) {
				// (Up high or far, not both: see force.Leap.)
				for (double up = 1.7; up < (far <= 2 ? 4.6 : far <= 4 ? 3.9 : 2.5); up += 0.7) {
					this.over(x, y, z, side, far, feet, up, up - 0.1, to);
				}
			}
		}
	}

	private void step(int x, int y, int z, int nx, int nz, double feet, double up, IntConsumer to) {
		for (int ny = y + 2; ny >= y - 26; ny--) {
			double there = this.feet(nx, ny, nz);

			if (Double.isNaN(there) || there > feet + up) {
				continue;
			}

			if (there > feet) {
				if (this.open(x, z, feet + 0.7, there + 1.8)) {
					to.accept(index(nx, ny, nz));
				}
			} else {
				if (this.open(nx, nz, Math.max(there, ny), feet + 1.8)) {
					to.accept(index(nx, ny, nz));
				}

				return;
			}
		}
	}

	/** Over a gap (or on to something): up here, across, down there. */
	private void over(int x, int y, int z, int[] side, int far, double feet, double up, double rise, IntConsumer to) {
		if (!this.open(x, z, feet + 0.7, feet + up + 1.8)) {
			return;
		}

		for (int k = 1; k < far; k++) {
			if (!this.open(x + side[0] * k, z + side[1] * k, feet + Math.max(0.3, up - 0.9), feet + up + 1.8)) {
				return;
			}
		}

		int nx = x + side[0] * far;
		int nz = z + side[1] * far;

		for (int ny = y + 5; ny >= y - 6; ny--) {
			double there = this.feet(nx, ny, nz);

			if (!Double.isNaN(there) && there <= feet + rise) {
				if (this.open(nx, nz, Math.max(there, ny), Math.max(feet + up * 0.8, there) + 1.8)) {
					to.accept(index(nx, ny, nz));
				}

				return;
			}
		}
	}

	/** What one reaches from there and never leaves again (water counts as a way out: nobody has to stay in it); {@code fine}: what one does leave. */
	private BitSet pits(OsmaraMap map, String[] marks, BitSet fine) {
		BitSet reached = new BitSet(this.cells.length);
		BitSet out = new BitSet(this.cells.length);
		ArrayDeque<Integer> todo = new ArrayDeque<>();

		for (String name : marks) {
			var at = map.mark(name).at();

			for (int d : new int[] {0, 1, -1}) {
				int x = (int) Math.floor(at.x);
				int y = (int) Math.floor(at.y + 0.3) + d;
				int z = (int) Math.floor(at.z);

				if (!Double.isNaN(this.feet(x, y, z)) && !reached.get(index(x, y, z))) {
					reached.set(index(x, y, z));
					out.set(index(x, y, z));
					todo.add(index(x, y, z));
					break;
				}
			}
		}

		int[][] ways = new int[2][1 << 24];
		int[] n = {0};

		while (!todo.isEmpty()) {
			int from = todo.poll();
			this.ways(from / HIGH / WIDE, from % HIGH + LOW, from / HIGH % WIDE, to -> {
				if (n[0] == ways[0].length) {
					ways[0] = Arrays.copyOf(ways[0], n[0] * 3 / 2);
					ways[1] = Arrays.copyOf(ways[1], n[0] * 3 / 2);
				}

				ways[0][n[0]] = from;
				ways[1][n[0]++] = to;

				if (!reached.get(to)) {
					reached.set(to);
					todo.add(to);
				}
			});
		}

		reached.stream().filter(i -> this.cells[i] == WATER).forEach(out::set);

		for (boolean more = true; more; ) {
			more = false;

			for (int i = n[0] - 1; i >= 0; i--) {
				more |= way(ways, out, i);
			}

			for (int i = 0; i < n[0]; i++) {
				more |= way(ways, out, i);
			}
		}

		System.out.println("reached " + reached.cardinality() + ", ways " + n[0]);
		out.and(reached);
		fine.or(out);
		reached.andNot(out);
		System.out.println("no way out of " + reached.cardinality());
		return reached;
	}

	/** All one reaches from there. */
	private BitSet reach(OsmaraMap map, String[] marks) {
		BitSet reached = new BitSet(this.cells.length);
		ArrayDeque<Integer> todo = new ArrayDeque<>();
		IntConsumer add = to -> {
			if (!reached.get(to)) {
				reached.set(to);
				todo.add(to);
			}
		};

		for (String name : marks) {
			this.near(map.mark(name).at(), 0, add);
		}

		while (!todo.isEmpty()) {
			int from = todo.poll();
			this.ways(from / HIGH / WIDE, from % HIGH + LOW, from / HIGH % WIDE, add);
		}

		return reached;
	}

	/** The cells round a place where one can stand. */
	private void near(net.minecraft.world.phys.Vec3 at, int far, IntConsumer to) {
		int y = (int) Math.floor(at.y + 0.3);

		for (int x = (int) Math.floor(at.x) - far; x <= Math.floor(at.x) + far; x++) {
			for (int z = (int) Math.floor(at.z) - far; z <= Math.floor(at.z) + far; z++) {
				for (int d = -1; d <= 1; d++) {
					if (!Double.isNaN(this.feet(x, y + d, z))) {
						to.accept(index(x, y + d, z));
					}
				}
			}
		}
	}

	/** Every named place of the map (what is to be found, where people stand and scenes play): which of them nobody gets to on foot? */
	static int reach(String only) {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		Set<String> opened = opened(map);
		String[] marks = FROM.split(",");
		List<PitFinder> worlds = List.of(new PitFinder(map, Set.of(), false), new PitFinder(map, opened, false), new PitFinder(map, opened, true));
		List<BitSet> reached = worlds.parallelStream().map(world -> world.reach(map, marks)).toList();
		String[] how = {"from the start", "when something is open", "with a leap", "NEVER"};
		Map<String, List<String>> told = new java.util.TreeMap<>();
		int bad = 0;

		for (OsmaraMap.Mark mark : map.marks()) {
			if (!mark.name().startsWith(only)) {
				continue;
			}

			int i = 0;

			for (; i < worlds.size(); i++) {
				BitSet at = reached.get(i);
				// (On the spot itself; only where nobody can stand on it, beside it.)
				int[] there = new int[2];
				worlds.get(i).near(mark.at(), 0, cell -> there[at.get(cell) ? 1 : 0]++);

				if (there[0] + there[1] == 0) {
					worlds.get(i).near(mark.at(), 1, cell -> there[at.get(cell) ? 1 : 0]++);
				}

				if (there[1] > 0) {
					break;
				}
			}

			bad += i == 3 ? 1 : 0;
			told.computeIfAbsent(how[i], k -> new ArrayList<>()).add(String.format(Locale.ROOT, "%s %.1f %.1f %.1f", mark.name(), mark.at().x, mark.at().y, mark.at().z));
		}

		told.forEach((k, list) -> {
			System.out.println("REACH " + k + ": " + list.size());

			if (!k.equals(how[0])) {
				list.forEach(line -> System.out.println("REACH    " + line));
			}
		});
		return bad == 0 ? 0 : 1;
	}

	/** What stands open by and by: a room one leaves through a door that opens later is no pit. */
	private static Set<String> opened(OsmaraMap map) {
		return map.overlays().stream().filter(name -> name.startsWith("open.") || name.contains(".open") || name.contains(".door.") && !name.endsWith("shut") || name.contains(".cell.")
				|| name.endsWith(".broken") || name.endsWith(".gone") || name.equals("dusk.rope")).collect(Collectors.toSet());
	}

	private static boolean way(int[][] ways, BitSet out, int i) {
		if (out.get(ways[0][i]) || !out.get(ways[1][i])) {
			return false;
		}

		out.set(ways[0][i]);
		return true;
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		String[] marks = (args.length > 1 ? args[1] : FROM).split(",");
		Set<String> opened = opened(map);
		System.out.println("opened " + new java.util.TreeSet<>(opened));
		List<BitSet> found = new ArrayList<>();

		for (boolean leaps : new boolean[] {true, false}) {
			BitSet fine = new BitSet();
			BitSet pits = new PitFinder(map, Set.of(), leaps).pits(map, marks, fine);
			pits.or(new PitFinder(map, opened, leaps).pits(map, marks, fine));
			pits.andNot(fine);
			found.add(pits);
		}

		BitSet all = (BitSet) found.get(0).clone();
		all.or(found.get(1));
		List<String> lines = new ArrayList<>();
		lines.add("# Where nobody climbs out by themselves (written by PitFinder): x y z0 z1, and a 1 where a leap helps.");

		for (int i = all.nextSetBit(0); i >= 0; i = all.nextSetBit(i + 1)) {
			boolean deep = found.get(0).get(i);
			int x = i / HIGH / WIDE;
			int z = i / HIGH % WIDE;
			int last = z;
			all.clear(i);

			while (last + 1 < WIDE && all.get(i + (last + 1 - z) * HIGH) && found.get(0).get(i + (last + 1 - z) * HIGH) == deep) {
				last++;
				all.clear(i + (last - z) * HIGH);
			}

			lines.add(String.format(Locale.ROOT, "%d %d %d %d%s", x, i % HIGH + LOW, z, last, deep ? "" : " 1"));
		}

		Files.write(Path.of(args[0]), lines);
		System.out.println(lines.size() - 1 + " lines, deep " + found.get(0).cardinality() + ", without a leap " + found.get(1).cardinality());
		System.exit(0);
	}
}
