package com.phiro.sabercraft.planet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.jspecify.annotations.Nullable;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Phase 34: the whole planet as data: the land ({@link Terrain}) and the areas on it, each built once
 * in memory and kept. The server copies it into chunks as they are made, the client takes the
 * props from it, both take the collision shapes. Everything is found by map space, so one map
 * serves every player's planet. Safe to use from many threads at once.
 */
public final class OsmaraMap {
	private static volatile @Nullable OsmaraMap instance;

	/** The map of the game (its areas are {@link OsmaraAreas#all}). */
	public static OsmaraMap get() {
		OsmaraMap map = instance;

		if (map == null) {
			synchronized (OsmaraMap.class) {
				map = instance;

				if (map == null) {
					com.phiro.sabercraft.planet.prop.Props.declare();
					map = new OsmaraMap(OsmaraAreas.all());
					instance = map;
				}
			}
		}

		return map;
	}

	/** A prop placed on the map ({@code cell}: the anchor it hangs on; {@code overlay}: there only while that is shown). */
	public record Prop(PropType type, double x, double y, double z, float yaw, int variant, long cell, @Nullable String overlay) {
	}

	/** A named place to stand and look. */
	public record Mark(String name, double x, double y, double z, float yaw) {
		public Vec3 at() {
			return new Vec3(this.x, this.y, this.z);
		}
	}

	/** A named room or quarter. */
	public record Zone(String name, AABB box, boolean indoors) {
	}

	/** What an area built. */
	static final class Built {
		final int order;
		final Area area;
		/** 16 x 16 x 16 cells each, by section; 0: not touched. */
		private final Long2ObjectOpenHashMap<short[]> sections = new Long2ObjectOpenHashMap<>();
		private final List<BlockState> palette = new ArrayList<>();
		private final Reference2IntOpenHashMap<BlockState> index = new Reference2IntOpenHashMap<>();
		final List<Prop> props = new ArrayList<>();
		final Map<String, Mark> marks = new LinkedHashMap<>();
		final List<Zone> zones = new ArrayList<>();
		/** Collision boxes of cells with a shape of their own (map space cell to boxes in the cell). */
		final Long2ObjectOpenHashMap<List<AABB>> boxes = new Long2ObjectOpenHashMap<>();
		/** Cells where the shapes of the areas before this one no longer count. */
		final LongOpenHashSet cut = new LongOpenHashSet();
		/** Trapdoors one opens by hand. */
		final LongOpenHashSet hatches = new LongOpenHashSet();
		/** What is different while something holds (a gate open, a tower fallen), by its name. */
		final Map<String, Built> overlays = new LinkedHashMap<>();
		private long lastKey = Long.MIN_VALUE;
		private short @Nullable [] last;

		Built(int order, Area area) {
			this.order = order;
			this.area = area;
			this.palette.add(null);
			this.index.defaultReturnValue(-1);
		}

		private static long key(int sx, int sy, int sz) {
			return (long) (sx & 0xFFFFF) << 40 | (long) (sz & 0xFFFFF) << 16 | sy & 0xFFFF;
		}

		private short @Nullable [] section(int sx, int sy, int sz, boolean make) {
			long key = key(sx, sy, sz);

			if (key == this.lastKey && (this.last != null || !make)) {
				return this.last;
			}

			short[] section = this.sections.get(key);

			if (section == null && make) {
				section = new short[4096];
				this.sections.put(key, section);
			}

			this.lastKey = key;
			this.last = section;
			return section;
		}

		private static int cell(int x, int y, int z) {
			return (y & 15) << 8 | (z & 15) << 4 | x & 15;
		}

		private void tops(short[] tops) {
			for (Long2ObjectMap.Entry<short[]> entry : this.sections.long2ObjectEntrySet()) {
				long key = entry.getLongKey();
				int x0 = (int) (key << 4 >> 44) * 16;
				int z0 = (int) (key << 28 >> 44) * 16;
				int y0 = (short) key * 16;
				short[] section = entry.getValue();

				for (int c = 0; c < 256; c++) {
					int x = x0 + (c & 15);
					int z = z0 + (c >> 4);

					if (x < 0 || z < 0 || x >= Osmara.SIZE || z >= Osmara.SIZE) {
						continue;
					}

					for (int y = 15; y >= 0; y--) {
						BlockState state = this.palette.get(section[y << 8 | c]);

						if (state != null && !state.isAir()) {
							tops[x + z * Osmara.SIZE] = (short) Math.max(tops[x + z * Osmara.SIZE], y0 + y);
							break;
						}
					}
				}
			}
		}

		/** (Only while building: one thread.) */
		@Nullable BlockState get(int x, int y, int z) {
			short[] section = this.section(x >> 4, y >> 4, z >> 4, false);
			return section == null ? null : this.palette.get(section[cell(x, y, z)]);
		}

		/** (After building: any thread.) */
		@Nullable BlockState read(int x, int y, int z) {
			short[] section = this.sections.get(key(x >> 4, y >> 4, z >> 4));
			return section == null ? null : this.palette.get(section[cell(x, y, z)]);
		}

		void set(int x, int y, int z, BlockState state) {
			int id = this.index.getInt(state);

			if (id < 0) {
				id = this.palette.size();
				this.palette.add(state);
				this.index.put(state, id);
			}

			this.section(x >> 4, y >> 4, z >> 4, true)[cell(x, y, z)] = (short) id;

			if (!state.is(Blocks.BARRIER) && !OsmaraBlocks.anchor(state) && !this.boxes.isEmpty()) {
				this.boxes.remove(BlockPos.asLong(x, y, z));
			}
		}

		void shape(int x, int y, int z, AABB box) {
			this.boxes.computeIfAbsent(BlockPos.asLong(x, y, z), unused -> new ArrayList<>(2)).add(box);
		}

		void finish() {
			this.last = null;
			this.lastKey = Long.MIN_VALUE;
			this.overlays.values().forEach(Built::finish);
		}

		/** Hands on every cell this touched (also those it emptied) in a chunk. */
		void cells(int cx, int cz, Sink out) {
			for (int sy = 0; sy < Osmara.HEIGHT >> 4; sy++) {
				short[] section = this.sections.get(key(cx, sy, cz));

				if (section == null) {
					continue;
				}

				for (int i = 0; i < 4096; i++) {
					if (section[i] != 0) {
						out.set((cx << 4) + (i & 15), (sy << 4) + (i >> 8), (cz << 4) + (i >> 4 & 15), this.palette.get(section[i]));
					}
				}
			}
		}

		/** The chunks this touched. */
		java.util.Set<Long> chunks() {
			java.util.Set<Long> chunks = new java.util.HashSet<>();

			for (long key : this.sections.keySet()) {
				int cx = (int) (key >> 40 << 44 >> 44);
				int cz = (int) (key << 28 >> 44);
				chunks.add((long) cx << 32 | cz & 0xFFFFFFFFL);
			}

			return chunks;
		}
	}

	private final List<Area> areas;
	private final Object[] locks;
	private final Built[] built;
	private final ConcurrentHashMap<Long, short[]> land = new ConcurrentHashMap<>();
	private final List<BlockState> landPalette = Collections.synchronizedList(new ArrayList<>());
	private final ConcurrentHashMap<BlockState, Short> landIndex = new ConcurrentHashMap<>();
	private volatile BlockState[] landStates = {null};
	private volatile @Nullable Names names;

	public OsmaraMap(List<Area> areas) {
		this.areas = List.copyOf(areas);
		this.locks = new Object[areas.size()];
		this.built = new Built[areas.size()];

		for (int i = 0; i < this.locks.length; i++) {
			this.locks[i] = new Object();
		}

		this.landPalette.add(null);
	}

	public List<Area> areas() {
		return this.areas;
	}

	// --- The land ----------------------------------------------------------------------------------

	private static final int LAND_HEIGHT = 224;
	private static final int LAND_KEPT = 4096;
	private static final ThreadLocal<Terrain> TERRAIN = ThreadLocal.withInitial(Terrain::new);

	/**
	 * A chunk of the bare land: for each of its cells the number of its block, by column (x + z * 16)
	 * times {@link #LAND_HEIGHT} plus y; after them the 256 surface heights.
	 */
	private short[] land(int cx, int cz) {
		long key = (long) cx << 32 | cz & 0xFFFFFFFFL;
		short[] chunk = this.land.get(key);

		if (chunk != null) {
			return chunk;
		}

		chunk = new short[256 * LAND_HEIGHT + 256];
		Terrain terrain = TERRAIN.get();
		Terrain.Column column = new Terrain.Column();
		BlockState[] cells = new BlockState[LAND_HEIGHT];

		for (int z = 0; z < 16; z++) {
			for (int x = 0; x < 16; x++) {
				int i = x + z * 16;
				terrain.column(cx * 16 + x, cz * 16 + z, column);
				terrain.cells(column, cells);

				for (int y = 0; y < LAND_HEIGHT; y++) {
					if (cells[y] != null) {
						chunk[i * LAND_HEIGHT + y] = this.landId(cells[y]);
					}
				}

				chunk[256 * LAND_HEIGHT + i] = (short) column.surface;
			}
		}

		if (this.land.size() > LAND_KEPT) {
			// (Simply made again when asked for once more.)
			this.land.clear();
		}

		this.land.put(key, chunk);
		return chunk;
	}

	private short landId(BlockState state) {
		Short id = this.landIndex.get(state);

		if (id != null) {
			return id;
		}

		synchronized (this.landPalette) {
			id = this.landIndex.get(state);

			if (id == null) {
				id = (short) this.landPalette.size();
				this.landPalette.add(state);
				this.landStates = this.landPalette.toArray(new BlockState[0]);
				this.landIndex.put(state, id);
			}

			return id;
		}
	}

	private static final BlockState AIR = Blocks.AIR.defaultBlockState();

	private BlockState landAt(int x, int y, int z) {
		if (y < 0 || y >= LAND_HEIGHT) {
			return AIR;
		}

		short id = this.land(x >> 4, z >> 4)[((x & 15) + (z & 15) * 16) * LAND_HEIGHT + y];
		return id == 0 ? AIR : this.landStates[id];
	}

	/** The highest solid cell of the bare land. */
	public int surface(int x, int z) {
		return this.land(x >> 4, z >> 4)[256 * LAND_HEIGHT + (x & 15) + (z & 15) * 16];
	}

	// --- The areas ---------------------------------------------------------------------------------

	private static boolean covers(Area area, int x, int z) {
		return x >= area.x0() && x < area.x1() && z >= area.z0() && z < area.z1();
	}

	private static boolean meets(Area area, int x0, int z0, int x1, int z1) {
		return area.x0() < x1 && area.x1() > x0 && area.z0() < z1 && area.z1() > z0;
	}

	/** An area as built (built now if it is not yet; whoever comes meanwhile waits). */
	Built built(int i) {
		Built done = this.built[i];

		if (done != null) {
			return done;
		}

		synchronized (this.locks[i]) {
			if (this.built[i] == null) {
				Area area = this.areas.get(i);
				Built made = new Built(i, area);
				area.build(new Canvas(this, made, area));
				made.finish();
				this.built[i] = made;
			}

			return this.built[i];
		}
	}

	/** Builds everything (in the background, before a story needs it). */
	public void buildAll() {
		for (int i = 0; i < this.built.length; i++) {
			this.built(i);
		}

		this.names();
	}

	/** Whether everything is built (names and shapes can be asked for without waiting). */
	public boolean ready() {
		return this.names != null;
	}

	/** What is in a cell before an area adds to it: the last earlier area that touched it, or the land. */
	BlockState before(int order, int x, int y, int z) {
		for (int i = order - 1; i >= 0; i--) {
			if (covers(this.areas.get(i), x, z)) {
				BlockState state = this.built(i).read(x, y, z);

				if (state != null) {
					return state;
				}
			}
		}

		return this.landAt(x, y, z);
	}

	/** Whether an area before that one gave a cell a shape. */
	boolean shapedBefore(int order, int x, int y, int z) {
		long key = BlockPos.asLong(x, y, z);

		for (int i = order - 1; i >= 0; i--) {
			if (covers(this.areas.get(i), x, z)) {
				Built built = this.built(i);

				if (built.boxes.containsKey(key)) {
					return true;
				}

				if (built.cut.contains(key)) {
					return false;
				}
			}
		}

		return false;
	}

	/** The block of a cell of the planet (map space). */
	public BlockState at(int x, int y, int z) {
		return this.before(this.built.length, x, y, z);
	}

	/** Takes the cells of a chunk (map space chunk): everything but air. */
	public void chunk(int cx, int cz, Sink out) {
		int x0 = cx << 4;
		int z0 = cz << 4;

		if (!Osmara.land(x0, z0)) {
			return;
		}

		short[] land = this.land(cx, cz);
		List<Built> here = new ArrayList<>();

		for (int i = this.built.length - 1; i >= 0; i--) {
			if (meets(this.areas.get(i), x0, z0, x0 + 16, z0 + 16)) {
				here.add(this.built(i));
			}
		}

		BlockState[] states = this.landStates;

		for (int sy = 0; sy < Osmara.HEIGHT >> 4; sy++) {
			short[][] over = new short[here.size()][];

			for (int i = 0; i < over.length; i++) {
				over[i] = here.get(i).sections.get(Built.key(cx, sy, cz));
			}

			for (int y = sy << 4; y < sy + 1 << 4; y++) {
				for (int z = 0; z < 16; z++) {
					for (int x = 0; x < 16; x++) {
						BlockState state = null;

						for (int i = 0; i < over.length && state == null; i++) {
							if (over[i] != null) {
								state = here.get(i).palette.get(over[i][Built.cell(x, y, z)]);
							}
						}

						if (state == null && y < LAND_HEIGHT) {
							short id = land[(x + z * 16) * LAND_HEIGHT + y];

							if (id >= states.length) {
								states = this.landStates;
							}

							state = id == 0 ? null : states[id];
						}

						if (state != null && !state.isAir()) {
							out.set(x0 + x, y, z0 + z, state);
						}
					}
				}
			}
		}
	}

	/** The same with what some overlays change (also where they leave nothing: air is handed on there). */
	public void chunk(int cx, int cz, java.util.Collection<String> overlays, Sink out) {
		this.chunk(cx, cz, out);

		for (String name : overlays) {
			this.overlay(name, cx, cz, out);
		}
	}

	/** Every kind of block there is on the planet, overlays too. (For checks: builds everything.) */
	public java.util.Set<BlockState> kinds() {
		java.util.Set<BlockState> kinds = new java.util.LinkedHashSet<>();

		for (int i = 0; i < this.built.length; i++) {
			kinds.addAll(this.built(i).palette);
		}

		for (List<Built> overlays : this.names().overlays.values()) {
			for (Built built : overlays) {
				kinds.addAll(built.palette);
			}
		}

		for (int c = 0; c < Osmara.SIZE >> 4; c++) {
			this.land(c, c);
		}

		kinds.addAll(java.util.Arrays.asList(this.landStates));
		kinds.remove(null);
		return kinds;
	}

	/** The block an overlay puts into a cell, or null: it leaves it alone. */
	public @Nullable BlockState overlaid(String name, int x, int y, int z) {
		for (Built built : this.names().overlays.getOrDefault(name, List.of())) {
			BlockState state = built.get(x, y, z);

			if (state != null) {
				return state;
			}
		}

		return null;
	}

	/** What an overlay changes in a chunk. */
	public void overlay(String name, int cx, int cz, Sink out) {
		for (Built built : this.names().overlays.getOrDefault(name, List.of())) {
			built.cells(cx, cz, out);
		}
	}

	/**
	 * How high what was built stands in each column of the map (x + z * size; 0: nothing there), for
	 * drawing a chart. Builds everything if it is not yet: not for the thread of the picture.
	 */
	public short[] roofs() {
		short[] tops = new short[Osmara.SIZE * Osmara.SIZE];

		for (int i = 0; i < this.built.length; i++) {
			this.built(i).tops(tops);
		}

		return tops;
	}

	/** The chunks an overlay changes something in (x in the upper, z in the lower half). */
	public java.util.Set<Long> overlayChunks(String name) {
		java.util.Set<Long> chunks = new java.util.HashSet<>();

		for (Built built : this.names().overlays.getOrDefault(name, List.of())) {
			chunks.addAll(built.chunks());
		}

		return chunks;
	}

	public java.util.Set<String> overlays() {
		return Collections.unmodifiableSet(this.names().overlays.keySet());
	}

	@FunctionalInterface
	public interface Sink {
		void set(int x, int y, int z, BlockState state);
	}

	// --- Props, places, rooms, shapes --------------------------------------------------------------

	/** All names, props and shapes together (once everything is built). */
	private static final class Names {
		final Map<String, Mark> marks = new HashMap<>();
		final List<Zone> zones = new ArrayList<>();
		final Long2ObjectOpenHashMap<List<Prop>> props = new Long2ObjectOpenHashMap<>();
		final Long2ObjectOpenHashMap<VoxelShape> shapes = new Long2ObjectOpenHashMap<>();
		/** The cells in which something collides only while an overlay is shown. */
		final Long2ObjectOpenHashMap<Sometimes> sometimes = new Long2ObjectOpenHashMap<>();
		final LongOpenHashSet hatches = new LongOpenHashSet();
		final Map<String, List<Built>> overlays = new java.util.TreeMap<>();
	}

	/** What a cell collides with by itself (null: nothing said), and what each overlay adds to it. */
	private record Sometimes(@Nullable VoxelShape always, Map<String, VoxelShape> with, Map<Set<String>, java.util.Optional<VoxelShape>> known) {
		Sometimes(@Nullable VoxelShape always) {
			this(always, new java.util.TreeMap<>(), new ConcurrentHashMap<>());
		}

		@Nullable VoxelShape shape(Set<String> shown) {
			Set<String> here = new java.util.HashSet<>(this.with.keySet());
			here.retainAll(shown);
			return this.known.computeIfAbsent(here, names -> {
				VoxelShape shape = this.always;

				for (String name : names) {
					shape = shape == null ? this.with.get(name) : Shapes.or(shape, this.with.get(name));
				}

				return java.util.Optional.ofNullable(shape);
			}).orElse(null);
		}
	}

	private Names names() {
		Names names = this.names;

		if (names != null) {
			return names;
		}

		synchronized (this) {
			if (this.names != null) {
				return this.names;
			}

			names = new Names();

			for (int i = 0; i < this.built.length; i++) {
				Built built = this.built(i);

				for (Mark mark : built.marks.values()) {
					if (names.marks.put(mark.name(), mark) != null) {
						throw new IllegalStateException("Mark named twice: " + mark.name());
					}
				}

				names.zones.addAll(built.zones);
				names.hatches.addAll(built.hatches);

				add(names, built);

				for (Map.Entry<String, Built> overlay : built.overlays.entrySet()) {
					names.overlays.computeIfAbsent(overlay.getKey(), unused -> new ArrayList<>(1)).add(overlay.getValue());
					add(names, overlay.getValue());
				}
			}

			this.sometimes(names);
			this.names = names;
			return names;
		}
	}

	/** What collides only while an overlay is shown: a barricade that is not there yet must not be in the way. */
	private void sometimes(Names names) {
		LongOpenHashSet cells = new LongOpenHashSet();
		names.overlays.values().forEach(overlay -> overlay.forEach(built -> cells.addAll(built.boxes.keySet())));

		for (int i = 0; i < this.built.length; i++) {
			Built built = this.built(i);

			for (long key : cells) {
				Sometimes cell = names.sometimes.get(key);

				if (cell != null && built.cut.contains(key)) {
					cell = null;
				}

				List<AABB> boxes = built.boxes.get(key);

				if (boxes != null) {
					VoxelShape own = shape(boxes);
					cell = cell == null ? new Sometimes(own) : new Sometimes(cell.always == null ? own : Shapes.or(cell.always, own), cell.with, cell.known);
				}

				for (Map.Entry<String, Built> overlay : built.overlays.entrySet()) {
					List<AABB> more = overlay.getValue().boxes.get(key);

					if (more != null) {
						cell = cell == null ? new Sometimes(null) : cell;
						cell.with.merge(overlay.getKey(), shape(more), Shapes::or);
					}
				}

				if (cell == null) {
					names.sometimes.remove(key);
				} else {
					names.sometimes.put(key, cell);
				}
			}
		}
	}

	private static VoxelShape shape(List<AABB> boxes) {
		VoxelShape shape = Shapes.empty();

		for (AABB box : boxes) {
			shape = Shapes.or(shape, Shapes.box(box.minX, box.minY, box.minZ, Math.max(box.maxX, box.minX + 0.01), Math.max(box.maxY, box.minY + 0.01),
					Math.max(box.maxZ, box.minZ + 0.01)));
		}

		return shape;
	}

	private static void add(Names names, Built built) {
		for (long key : built.cut) {
			names.shapes.remove(key);
		}

		for (Prop prop : built.props) {
			names.props.computeIfAbsent(prop.cell(), unused -> new ArrayList<>(1)).add(prop);
		}

		for (Long2ObjectMap.Entry<List<AABB>> entry : built.boxes.long2ObjectEntrySet()) {
			names.shapes.merge(entry.getLongKey(), shape(entry.getValue()), Shapes::or);
		}
	}

	/** A named place; there must be one. */
	public Mark mark(String name) {
		Mark mark = this.names().marks.get(name);

		if (mark == null) {
			throw new IllegalArgumentException("No such place on the map: " + name);
		}

		return mark;
	}

	public boolean hasMark(String name) {
		return this.names().marks.containsKey(name);
	}

	public java.util.Collection<Mark> marks() {
		return Collections.unmodifiableCollection(this.names().marks.values());
	}

	/** All named places that begin so, by name. */
	public List<Mark> marks(String prefix) {
		return this.names().marks.values().stream().filter(mark -> mark.name().startsWith(prefix)).sorted(java.util.Comparator.comparing(Mark::name)).toList();
	}

	public List<Zone> zones() {
		return Collections.unmodifiableList(this.names().zones);
	}

	/** The smallest named room or quarter a point (map space) is in whose name begins so, or null. */
	public @Nullable Zone zone(Vec3 at, String prefix) {
		Zone best = null;

		for (Zone zone : this.names().zones) {
			if (zone.box().contains(at) && zone.name().startsWith(prefix) && (best == null || volume(zone.box()) < volume(best.box()))) {
				best = zone;
			}
		}

		return best;
	}

	private static double volume(AABB box) {
		return box.getXsize() * box.getYsize() * box.getZsize();
	}

	/** The props that hang on a cell (map space). */
	public List<Prop> props(int x, int y, int z) {
		List<Prop> props = this.names().props.get(BlockPos.asLong(x, y, z));
		return props == null ? List.of() : props;
	}

	public java.util.Collection<List<Prop>> allProps() {
		return Collections.unmodifiableCollection(this.names().props.values());
	}

	/** What the props in a cell collide with (map space) with every overlay, or null: nothing said (a barrier is a full block then, an anchor nothing). */
	public @Nullable VoxelShape shape(int x, int y, int z) {
		return this.names().shapes.get(BlockPos.asLong(x, y, z));
	}

	/** The same while just these overlays are shown. */
	public @Nullable VoxelShape shape(int x, int y, int z, Set<String> shown) {
		Names names = this.names();
		long key = BlockPos.asLong(x, y, z);
		VoxelShape all = names.shapes.get(key);
		Sometimes cell = all == null ? null : names.sometimes.get(key);
		return cell == null ? all : cell.shape(shown);
	}

	/** Whether the trapdoor in a cell is one to open ({@link Canvas#hatch}). */
	public boolean hatch(int x, int y, int z) {
		return this.names().hatches.contains(BlockPos.asLong(x, y, z));
	}

	/** For reports: how much an area built (cells kept, props, places). */
	public String report(int i) {
		Built built = this.built(i);
		return built.area.id() + ": " + built.sections.size() + " sections, " + built.props.size() + " props, " + built.marks.size() + " marks, " + built.zones.size()
				+ " zones";
	}
}
