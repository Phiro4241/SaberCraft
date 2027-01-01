package com.phiro.sabercraft.planet;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: doors, gates, grates and floors of the planet that do not just come and go, but are seen moving: into the wall, into
 * the ground, out of it. Each belongs to an overlay of the map ({@link Canvas#overlay}) that puts its blocks there or takes them
 * away; what moves in between is drawn by the client ({@code SlideScene}), and the server holds the blocks back until it has
 * arrived ({@code Gates}). Both ask here which one moves how, and where it is after so many ticks.
 */
public final class Slides {
	/** Where it goes when it gives the way free. */
	public enum Way {
		UP, DOWN,
		/** Two leaves, into both sides. */
		PARTED,
		/** The same, where the middle belongs to one of them. */
		LEAVES,
		/** Down, and there it stays to be seen ({@link #SINKS} deep). */
		SINK,
		/** One leaf, into one side. */
		SIDE
	}

	/**
	 * How one moves.
	 *
	 * @param shuts  the overlay puts it there (else it takes it away)
	 * @param opens  so many ticks until the way is free
	 * @param closes so many until it is shut
	 * @param runs   what is heard while it moves ("": whoever moves it says so)
	 * @param ends   what is heard when it has arrived
	 * @param floor  it is there to be stood upon: it comes up out of the floor and takes along whoever stands on it
	 */
	public record Kind(Way way, boolean shuts, int opens, int closes, String runs, String ends, float pitch, boolean floor) {
		public int ticks(boolean opens) {
			return opens ? this.opens : this.closes;
		}
	}

	/** One part that moves as a whole (places on the map). */
	public static final class Leaf {
		/** The cells it fills while it is shut. */
		public final List<BlockPos> cells;
		/** What it fills: shut, and never beyond that while it moves. */
		public final AABB box;
		/** The whole opening it belongs to. */
		public final AABB opening;
		/** Where it goes, in all. */
		public final Vec3 goes;
		/** Its solid parts while it is shut. */
		public final List<AABB> solid;
		/** How far open it has to be for somebody to get through. */
		public final double gap;

		private Leaf(List<BlockPos> cells, AABB box, AABB opening, Vec3 goes, double gap) {
			this.cells = cells;
			this.box = box;
			this.opening = opening;
			this.goes = goes;
			this.solid = merged(cells);
			this.gap = gap;
		}

		/** Its solid parts when it is so far open. */
		public List<AABB> solid(double open) {
			List<AABB> parts = new ArrayList<>(this.solid.size());

			for (AABB part : this.solid) {
				AABB moved = part.move(this.goes.scale(open));
				double x0 = Math.max(moved.minX, this.box.minX);
				double y0 = Math.max(moved.minY, this.box.minY);
				double z0 = Math.max(moved.minZ, this.box.minZ);
				double x1 = Math.min(moved.maxX, this.box.maxX);
				double y1 = Math.min(moved.maxY, this.box.maxY);
				double z1 = Math.min(moved.maxZ, this.box.maxZ);

				if (x1 - x0 > 1.0E-4 && y1 - y0 > 1.0E-4 && z1 - z0 > 1.0E-4) {
					parts.add(new AABB(x0, y0, z0, x1, y1, z1));
				}
			}

			return parts;
		}
	}

	private static final Kind DUSK = new Kind(Way.PARTED, false, 20, 20, "voyage.slide_runs", "voyage.slide_ends", 1.0F, false);
	private static final Kind DUSK_LARGE = new Kind(Way.PARTED, false, 34, 30, "voyage.slide_runs", "voyage.slide_ends", 0.8F, false);
	private static final Kind DUSK_UP = new Kind(Way.UP, false, 16, 16, "voyage.slide_runs", "voyage.slide_ends", 1.15F, false);
	private static final Kind BULKHEAD = new Kind(Way.UP, true, 30, 24, "voyage.slide_runs", "voyage.slide_ends", 0.8F, false);
	private static final Kind GATE = new Kind(Way.UP, false, 34, 12, "voyage.slide_runs", "voyage.slide_ends", 0.7F, false);
	private static final Kind SHUTTER = new Kind(Way.UP, true, 20, 16, "voyage.slide_runs", "voyage.slide_ends", 1.0F, false);
	private static final Kind BARS = new Kind(Way.SIDE, false, 16, 14, "", "voyage.slide_ends", 1.3F, false);
	private static final Kind GRATE = new Kind(Way.UP, false, 16, 14, "", "voyage.slide_ends", 1.35F, false);
	private static final Kind STONE = new Kind(Way.DOWN, false, 64, 44, "", "voyage.stone_ends", 0.9F, false);
	private static final Kind STONE_PARTED = new Kind(Way.PARTED, false, 64, 44, "", "voyage.stone_ends", 0.8F, false);
	private static final Kind SLAB = new Kind(Way.DOWN, false, 40, 30, "", "voyage.stone_ends", 1.1F, false);
	/** So long a floor trembles before it sinks. */
	public static final int TREMBLES = 24;
	private static final Kind PLATE = new Kind(Way.DOWN, true, TREMBLES + 28, 28, "", "voyage.stone_ends", 1.0F, true);
	/** A wooden gate of two leaves, drawn into the walls. */
	private static final Kind LEAVES = new Kind(Way.LEAVES, true, 34, 30, "", "voyage.slide_ends", 0.75F, false);
	/** A floor that gives way for good. */
	private static final Kind GIVES = new Kind(Way.SINK, false, 12, 12, "", "voyage.stone_ends", 0.75F, false);
	/** So deep such a floor sinks. */
	public static final int SINKS = 3;
	private static final Map<String, Kind> KINDS = new LinkedHashMap<>();

	static {
		for (int n : new int[] {6, 7, 8}) {
			KINDS.put("dusk.door." + n, DUSK);
		}

		for (int n : new int[] {1, 3, 4, 14}) {
			KINDS.put("dusk.door." + n, DUSK_LARGE);
		}

		for (int n : new int[] {2, 5, 9, 10, 11, 12, 13, 15}) {
			KINDS.put("dusk.door." + n, DUSK_UP);
		}

		KINDS.put("dusk.deck.north", DUSK_UP);
		KINDS.put("dusk.sealed", BULKHEAD);
		KINDS.put("fort.gate.open", GATE);
		KINDS.put("fort.gate.half", GATE);

		for (String door : List.of("garage", "stair", "vaults")) {
			KINDS.put("fort.shut." + door, SHUTTER);
		}

		KINDS.put("fort.shed.shut", SHUTTER);

		for (int n = 1; n <= 6; n++) {
			KINDS.put("fort.cell." + n + ".open", BARS);
		}

		KINDS.put("fort.cells.open", BARS);
		KINDS.put("fort.elin.open", BARS);

		for (String grate : List.of("dusk.grate", "dusk.vent", "fort.grate", "fort.hole", "town.grate", "w3")) {
			KINDS.put("open." + grate, GRATE);
		}

		for (String stone : List.of("w1", "w2", "trench.1")) {
			KINDS.put("open." + stone, SLAB);
		}

		for (int n = 1; n <= 3; n++) {
			KINDS.put("ruin.door" + n + ".open", STONE);
		}

		KINDS.put("choir.gate.open", STONE_PARTED);
		KINDS.put("upper.gate.shut", LEAVES);

		for (int n = 1; n <= 4; n++) {
			KINDS.put("choir.sunk." + n, GIVES);
		}

		for (int n = 1; n <= 5; n++) {
			KINDS.put("choir.rise." + n, PLATE);
		}
	}

	private Slides() {
	}

	/** How what this overlay changes moves, or null: it is there or not. */
	public static @Nullable Kind kind(String overlay) {
		return KINDS.get(overlay);
	}

	public static Collection<String> all() {
		return KINDS.keySet();
	}

	/** How far open it is after so many ticks (0: shut, 1: the way is free). */
	public static double open(Kind kind, boolean opens, double age) {
		if (kind.floor) {
			// (Off slowly, and to rest slowly: somebody stands on it. Before it sinks one feels that it will.)
			double warns = opens ? TREMBLES : 0.0;
			double t = Math.clamp((age - warns) / (kind.ticks(opens) - warns), 0.0, 1.0);
			double s = t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
			double trembles = opens && age < warns ? Math.sin(Math.PI * age / warns) * (0.5 - 0.5 * Math.cos(age * 2.1)) * 0.03 : 0.0;
			return opens ? Math.max(s, trembles) : 1.0 - s;
		}

		double t = Math.clamp(age / kind.ticks(opens), 0.0, 1.0);

		if (opens) {
			return t * t * (3.0 - 2.0 * t);
		}

		// (It gains speed and ends where it ends.)
		return 1.0 - Math.pow(t, 1.5) * (1.0 + 0.5 * (1.0 - t));
	}

	/** After how many ticks it is so far open (for one that turns round on its way). */
	public static double age(Kind kind, boolean opens, double open) {
		int ticks = kind.ticks(opens);

		if (opens && open < 1.0E-6) {
			return 0.0;
		}

		for (int i = kind.floor && opens ? TREMBLES * 4 : 0; i <= ticks * 4; i++) {
			if (opens ? open(kind, true, i * 0.25) >= open - 1.0E-6 : open(kind, false, i * 0.25) <= open + 1.0E-6) {
				return i * 0.25;
			}
		}

		return ticks;
	}

	/** What moves when this overlay comes or goes while those are shown. */
	public static List<Leaf> leaves(String overlay, Collection<String> shown) {
		Kind kind = kind(overlay);

		if (kind == null) {
			return List.of();
		}

		Set<String> with = new TreeSet<>(shown);
		with.add(overlay);
		Set<String> without = new TreeSet<>(shown);
		without.remove(overlay);
		Set<String> shut = kind.shuts ? with : without;
		Set<String> open = kind.shuts ? without : with;
		OsmaraMap map = OsmaraMap.get();
		Set<BlockPos> cells = new HashSet<>();

		for (long key : map.overlayChunks(overlay)) {
			map.overlay(overlay, (int) (key >> 32), (int) key, (x, y, z, state) -> {
				BlockState leaf = state(map, shut, x, y, z);

				if (!leaf.isAir() && !leaf.is(Blocks.LIGHT) && leaf != state(map, open, x, y, z)) {
					cells.add(new BlockPos(x, y, z));
				}
			});
		}

		List<Leaf> leaves = new ArrayList<>();

		while (!cells.isEmpty()) {
			part(kind, together(cells), leaves);
		}

		return leaves;
	}

	/** The block in a cell of the map while those overlays are shown (in the order of their names: the last one is seen). */
	public static BlockState state(OsmaraMap map, Set<String> shown, int x, int y, int z) {
		BlockState state = null;

		for (String name : shown) {
			BlockState other = map.overlaid(name, x, y, z);
			state = other == null ? state : other;
		}

		return state == null ? map.at(x, y, z) : state;
	}

	/** Takes one that hangs together out of these cells. */
	private static List<BlockPos> together(Set<BlockPos> cells) {
		List<BlockPos> part = new ArrayList<>();
		ArrayDeque<BlockPos> next = new ArrayDeque<>();
		BlockPos first = cells.iterator().next();
		cells.remove(first);
		next.add(first);

		while (!next.isEmpty()) {
			BlockPos at = next.poll();
			part.add(at);

			for (Direction side : Direction.values()) {
				BlockPos beside = at.relative(side);

				if (cells.remove(beside)) {
					next.add(beside);
				}
			}
		}

		return part;
	}

	private static void part(Kind kind, List<BlockPos> cells, List<Leaf> to) {
		AABB all = around(cells);
		boolean wide = all.getXsize() >= all.getZsize();
		double width = wide ? all.getXsize() : all.getZsize();
		Way way = kind.way == Way.PARTED && (width < 2.0 || ((int) width & 1) != 0) ? Way.UP : kind.way;

		switch (way) {
			case UP -> to.add(new Leaf(cells, all, all, new Vec3(0.0, all.getYsize(), 0.0), Math.min(1.0, 2.0 / all.getYsize())));
			case DOWN -> to.add(new Leaf(cells, all, all, new Vec3(0.0, -all.getYsize(), 0.0), 1.0));
			case SINK -> to.add(new Leaf(cells, all.expandTowards(0.0, -SINKS, 0.0), all, new Vec3(0.0, -SINKS, 0.0), 1.0));
			case SIDE -> to.add(new Leaf(cells, all, all, wide ? new Vec3(width, 0.0, 0.0) : new Vec3(0.0, 0.0, width), Math.min(1.0, 1.0 / width)));
			case PARTED, LEAVES -> {
				double middle = Math.ceil(wide ? (all.minX + all.maxX) * 0.5 : (all.minZ + all.maxZ) * 0.5);
				double half = Math.ceil(width * 0.5);

				for (int side = -1; side <= 1; side += 2) {
					int s = side;
					List<BlockPos> own = cells.stream().filter(cell -> ((wide ? cell.getX() : cell.getZ()) + 0.5 < middle) == s < 0).toList();

					if (!own.isEmpty()) {
						AABB box = wide ? new AABB(s < 0 ? all.minX : middle, all.minY, all.minZ, s < 0 ? middle : all.maxX, all.maxY, all.maxZ)
								: new AABB(all.minX, all.minY, s < 0 ? all.minZ : middle, all.maxX, all.maxY, s < 0 ? middle : all.maxZ);
						to.add(new Leaf(own, box, all, wide ? new Vec3(s * half, 0.0, 0.0) : new Vec3(0.0, 0.0, s * half), Math.min(1.0, 1.0 / width)));
					}
				}
			}
		}
	}

	private static AABB around(List<BlockPos> cells) {
		int x0 = Integer.MAX_VALUE;
		int y0 = Integer.MAX_VALUE;
		int z0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int y1 = Integer.MIN_VALUE;
		int z1 = Integer.MIN_VALUE;

		for (BlockPos cell : cells) {
			x0 = Math.min(x0, cell.getX());
			y0 = Math.min(y0, cell.getY());
			z0 = Math.min(z0, cell.getZ());
			x1 = Math.max(x1, cell.getX() + 1);
			y1 = Math.max(y1, cell.getY() + 1);
			z1 = Math.max(z1, cell.getZ() + 1);
		}

		return new AABB(x0, y0, z0, x1, y1, z1);
	}

	/** Cells put together to as few boxes as rows allow: upwards, then along x, then along z. */
	private static List<AABB> merged(List<BlockPos> cells) {
		List<AABB> boxes = new ArrayList<>(cells.stream().map(AABB::new).toList());

		for (Direction.Axis axis : new Direction.Axis[] {Direction.Axis.X, Direction.Axis.Z, Direction.Axis.Y}) {
			boolean again = true;

			while (again) {
				again = false;

				for (int i = 0; i < boxes.size() && !again; i++) {
					for (int k = 0; k < boxes.size(); k++) {
						AABB a = boxes.get(i);
						AABB b = boxes.get(k);

						if (i != k && a.max(axis) == b.min(axis) && same(a, b, axis)) {
							boxes.set(i, a.minmax(b));
							boxes.remove(k);
							again = true;
							break;
						}
					}
				}
			}
		}

		return List.copyOf(boxes);
	}

	private static boolean same(AABB a, AABB b, Direction.Axis but) {
		for (Direction.Axis axis : Direction.Axis.values()) {
			if (axis != but && (a.min(axis) != b.min(axis) || a.max(axis) != b.max(axis))) {
				return false;
			}
		}

		return true;
	}
}
