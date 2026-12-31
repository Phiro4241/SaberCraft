package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: ways on foot over the land and through the houses, for everyone the server moves. Each
 * column is read once from the blocks as they stand (with their real shapes: steps, slabs, thin
 * layers, things that stand about) and kept until the world changes.
 *
 * <p>Wooden doors are no walls: a way may lead through them (a little dearer than one without), and
 * whoever comes to one near the player opens it (see {@link com.phiro.sabercraft.voyage.folk.Doors}).
 * Ladders are climbed, where there are no stairs.
 *
 * <p>The residents' long ways are not looked for in the world but in the map it is copied from
 * ({@link #over}), on a thread of their own.
 */
public final class Ways {
	/** What a walker steps up without a jump, jumps up, and drops down. */
	private static final double STEP = 0.62;
	private static final double JUMP = 1.12;
	private static final double DROP = 1.3;
	private static final double HEAD = 1.75;
	/** Half as wide as a body, and so high up things reach into it. */
	private static final double BODY = 0.29;
	private static final double LEGS = 0.2;
	private static final double TALL = 1.7;
	/** So high over the ground a thing that stands on it has a top one does not walk over; what is lower is a mat or a step, what is higher a roof. */
	private static final double LOW = 0.22;
	private static final double HIGH = 1.4;
	/** What it costs to go over such a thing all the same, where there is no other way (in blocks of a detour). */
	private static final double OVER = 32.0;
	/** And to go with one's legs through the edge of something low. */
	private static final double ROUND = 8.0;
	private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

	/** (Null: read from the map.) */
	private final @org.jspecify.annotations.Nullable Level level;
	private final BlockPos origin;
	/** What differs from the map as it was built, when read from it. */
	private final Set<String> overlays;
	/** The floors of a column (heights in the place's space, low to high). */
	private final Long2ObjectOpenHashMap<double[]> floors = new Long2ObjectOpenHashMap<>();
	/** The cells with the foot of a door. */
	private final LongOpenHashSet doors = new LongOpenHashSet();
	/** The cells with a ladder. */
	private final LongOpenHashSet ladders = new LongOpenHashSet();
	/** Those floors that are no floors: the tops of tables, chairs, crates, a bar. One goes round them, not over them. */
	private final LongOpenHashSet tops = new LongOpenHashSet();
	/** How much room there is over a floor, where it is not enough to come up from it or down to it by a whole step: an awning, a beam. */
	private final Long2DoubleOpenHashMap room = new Long2DoubleOpenHashMap();
	/** What leaves the middle of a column free and stands in the way all the same: a rail on the line between two cells, a post at a corner. */
	private final Long2ObjectOpenHashMap<List<AABB>> rails = new Long2ObjectOpenHashMap<>();
	/** The same of what stands about, however low: one could stride over it, and goes round it where that is no trouble (a bench, a crate). */
	private final Long2ObjectOpenHashMap<List<AABB>> stubs = new Long2ObjectOpenHashMap<>();

	/** What stands about and is no block (a parked speeder, a ship): its boxes by column, wider by half a body. */
	private final Long2ObjectOpenHashMap<List<AABB>> things = new Long2ObjectOpenHashMap<>();
	private long thingsNow = 1L;
	private int thingsSeen = -1;

	Ways(Level level, BlockPos origin) {
		this.level = level;
		this.origin = origin;
		this.overlays = Set.of();
	}

	private Ways(Set<String> overlays) {
		this.level = null;
		this.origin = BlockPos.ZERO;
		this.overlays = overlays;
	}

	/** The ways over the whole planet as the map has it, with these overlays: no world needed. (One thread at a time.) */
	public static Ways over(Set<String> overlays) {
		return new Ways(Set.copyOf(overlays));
	}

	/** The world changed: everything is read anew. */
	void forget() {
		this.floors.clear();
		this.doors.clear();
		this.ladders.clear();
		this.tops.clear();
		this.room.clear();
		this.rails.clear();
		this.stubs.clear();
	}

	/** Looks now and then what stands about: {@code key} changes when it does. */
	void things(int when, java.util.function.LongSupplier key, java.util.function.Supplier<List<AABB>> boxes) {
		if (when == this.thingsSeen) {
			return;
		}

		this.thingsSeen = when;
		long now = key.getAsLong();

		if (now == this.thingsNow) {
			return;
		}

		this.thingsNow = now;
		this.things.clear();

		for (AABB box : boxes.get()) {
			AABB wide = box.inflate(0.27, 0.0, 0.27);

			for (int x = Mth.floor(wide.minX); x <= Mth.floor(wide.maxX); x++) {
				for (int z = Mth.floor(wide.minZ); z <= Mth.floor(wide.maxZ); z++) {
					this.things.computeIfAbsent(column(x, z), k -> new ArrayList<>()).add(wide);
				}
			}
		}
	}

	/** Whether something like that is in the way of whoever stands there. */
	private boolean thing(double x, double y, double z) {
		List<AABB> all = this.things.isEmpty() ? null : this.things.get(column(Mth.floor(x), Mth.floor(z)));

		if (all != null) {
			for (AABB box : all) {
				if (x > box.minX && x < box.maxX && z > box.minZ && z < box.maxZ && box.maxY > y + STEP && box.minY < y + HEAD) {
					return true;
				}
			}
		}

		return false;
	}

	/** Whether a rail or a post stands between two cells side by side, or in the corner between them. */
	private boolean barred(int x, int z, int nx, int nz, double y) {
		if (this.rails.isEmpty()) {
			return false;
		}

		if (x == nx || z == nz) {
			AABB body = new AABB(Math.min(x, nx) + 0.5 - BODY, y + STEP, Math.min(z, nz) + 0.5 - BODY, Math.max(x, nx) + 0.5 + BODY, y + TALL, Math.max(z, nz) + 0.5 + BODY);
			return touches(this.rails, x, z, body) || touches(this.rails, nx, nz, body);
		}

		for (int i = 1; i <= 3; i++) {
			if (this.barred(x + 0.5 + (nx - x) * i * 0.25, y, z + 0.5 + (nz - z) * i * 0.25)) {
				return true;
			}
		}

		return false;
	}

	/** Whether a rail or a post reaches into a body that stands there. */
	private boolean barred(double x, double y, double z) {
		if (this.rails.isEmpty()) {
			return false;
		}

		return touches(this.rails, new AABB(x - BODY, y + STEP, z - BODY, x + BODY, y + TALL, z + BODY));
	}

	/** Whether the legs of whoever stands there are in something low. */
	private boolean stubbed(double x, double y, double z) {
		return !this.stubs.isEmpty() && touches(this.stubs, new AABB(x - LEGS, y + LOW, z - LEGS, x + LEGS, y + STEP, z + LEGS));
	}

	/** The same on the way from one cell to the next. */
	private boolean stubbed(int x, int z, int nx, int nz, double y) {
		for (int i = 0; i <= 4 && !this.stubs.isEmpty(); i++) {
			if (this.stubbed(x + 0.5 + (nx - x) * i * 0.25, y, z + 0.5 + (nz - z) * i * 0.25)) {
				return true;
			}
		}

		return false;
	}

	/** Whether somebody there would stand in something that stands about: a rail, a post, a bench, a crate. */
	public boolean touches(double x, double y, double z) {
		this.floors(Mth.floor(x - BODY), Mth.floor(z - BODY));
		this.floors(Mth.floor(x + BODY), Mth.floor(z - BODY));
		this.floors(Mth.floor(x - BODY), Mth.floor(z + BODY));
		this.floors(Mth.floor(x + BODY), Mth.floor(z + BODY));
		return this.barred(x, y, z) || this.stubbed(x, y, z);
	}

	private static boolean touches(Long2ObjectOpenHashMap<List<AABB>> things, AABB body) {
		for (int x = Mth.floor(body.minX); x <= Mth.floor(body.maxX); x++) {
			for (int z = Mth.floor(body.minZ); z <= Mth.floor(body.maxZ); z++) {
				if (touches(things, x, z, body)) {
					return true;
				}
			}
		}

		return false;
	}

	private static boolean touches(Long2ObjectOpenHashMap<List<AABB>> things, int x, int z, AABB body) {
		List<AABB> all = things.get(column(x, z));

		if (all != null) {
			for (AABB box : all) {
				if (box.intersects(body)) {
					return true;
				}
			}
		}

		return false;
	}

	/** Whether people open it by hand as they come to it. */
	public static boolean door(BlockState state) {
		return state.getBlock() instanceof DoorBlock door && door.type().canOpenByHand();
	}

	private static long column(int x, int z) {
		return (long) x << 32 | z & 0xFFFFFFFFL;
	}

	private static long node(int x, int z, int floor) {
		return ((long) (x + 0x100000) & 0x1FFFFF) << 34 | ((long) (z + 0x100000) & 0x1FFFFF) << 12 | floor & 0xFFF;
	}

	private static int nodeX(long node) {
		return (int) (node >>> 34 & 0x1FFFFF) - 0x100000;
	}

	private static int nodeZ(long node) {
		return (int) (node >>> 12 & 0x1FFFFF) - 0x100000;
	}

	private static double nodeY(long node) {
		return (node & 0xFFF) / 8.0;
	}

	private static int eighths(double y) {
		return Mth.clamp((int) Math.round(y * 8.0), 0, 0xFFF);
	}

	/** Whether the blocks at that place are there to be read. */
	public boolean loaded(double x, double z) {
		return this.level == null ? Osmara.land(Mth.floor(x), Mth.floor(z)) : this.level.hasChunk(this.origin.getX() + Mth.floor(x) >> 4, this.origin.getZ() + Mth.floor(z) >> 4);
	}

	private double[] floors(int x, int z) {
		long key = column(x, z);
		double[] known = this.floors.get(key);

		if (known != null) {
			return known;
		}

		if (this.level == null) {
			if (!Osmara.land(x, z)) {
				return NONE;
			}

			this.chunk(x >> 4, z >> 4);
			return this.floors.getOrDefault(key, NONE);
		}

		int wx = this.origin.getX() + x;
		int wz = this.origin.getZ() + z;

		if (!this.level.hasChunk(wx >> 4, wz >> 4)) {
			return NONE;
		}

		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int top = Math.min(this.level.getMaxY(), this.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, wx, wz) + 3);
		double[] floors = this.scan(x, z, top, this.level.getMinY(), y -> this.level.getBlockState(pos.set(wx, y, wz)), (state, y) -> state.getCollisionShape(this.level, pos.set(wx, y, wz)));
		this.floors.put(key, floors);
		return floors;
	}

	/** Reads a whole chunk of the map. */
	private void chunk(int cx, int cz) {
		int height = Osmara.HEIGHT;
		BlockState[] cells = new BlockState[256 * height];
		int[] tops = new int[256];
		OsmaraMap map = OsmaraMap.get();
		map.chunk(cx, cz, this.overlays, (x, y, z, state) -> {
			int column = (x & 15) + (z & 15) * 16;
			cells[column * height + y] = state;
			tops[column] = Math.max(tops[column], y);
		});
		BlockState air = Blocks.AIR.defaultBlockState();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		for (int i = 0; i < 256; i++) {
			int x = (cx << 4) + (i & 15);
			int z = (cz << 4) + (i >> 4);
			int column = i * height;
			this.floors.put(column(x, z), this.scan(x, z, tops[i], 0, y -> cells[column + y] == null ? air : cells[column + y], (state, y) -> solid(map, this.overlays, state, x, y, z, pos)));
		}
	}

	/** What a cell of the map collides with (as the world has it, see the mixin of the block states). */
	public static VoxelShape solid(OsmaraMap map, Set<String> shown, BlockState state, int x, int y, int z, BlockPos.MutableBlockPos pos) {
		boolean anchor = OsmaraBlocks.anchor(state);

		if (anchor || state.is(Blocks.BARRIER) || state.is(Blocks.SNOW)) {
			VoxelShape own = map.shape(x, y, z, shown);
			VoxelShape plain = anchor ? Shapes.empty() : state.getCollisionShape(EmptyBlockGetter.INSTANCE, pos.set(x, y, z));
			return own == null ? plain : state.is(Blocks.SNOW) ? Shapes.or(own, plain) : own;
		}

		return state.getCollisionShape(EmptyBlockGetter.INSTANCE, pos.set(x, y, z));
	}

	private interface Shaped {
		VoxelShape of(BlockState state, int y);
	}

	/** The floors of a column, low to high. */
	private double[] scan(int x, int z, int top, int bottom, java.util.function.IntFunction<BlockState> states, Shaped shapes) {
		List<Double> found = new ArrayList<>();
		// From the sky down: how much room there is over each surface.
		double ceiling = 1.0E9;
		// The top of a thing that may stand on whatever comes below it.
		double thing = Double.NaN;

		for (int y = top; y >= bottom; y--) {
			BlockState state = states.apply(y);

			if (state.isAir()) {
				continue;
			}

			// (A hand of water over something firm: one wades. What is deeper is no ground.)
			if (!state.getFluidState().isEmpty() && (!state.getValueOrElse(BlockStateProperties.WATERLOGGED, false) || shapes.of(state, y).isEmpty())) {
				ceiling = y;
				continue;
			}

			if (door(state)) {
				if (state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) {
					this.doors.add(BlockPos.asLong(x, y - this.origin.getY(), z));
				}

				continue;
			}

			if (state.getBlock() instanceof LadderBlock) {
				this.ladders.add(BlockPos.asLong(x, y - this.origin.getY(), z));
				continue;
			}

			VoxelShape shape = shapes.of(state, y);

			if (shape.isEmpty()) {
				continue;
			}

			// Only what is over the middle of the column counts to stand on, and all of it to bump into.
			double up = shape.max(Direction.Axis.Y, 0.5, 0.5);
			double high = up == Double.NEGATIVE_INFINITY ? Double.NaN : y + up;
			double low = y + shape.min(Direction.Axis.Y);

			boolean prop = OsmaraBlocks.anchor(state) || state.is(Blocks.BARRIER);

			// (What stands higher at the side than in the middle.)
			if (y + shape.max(Direction.Axis.Y) > (Double.isNaN(high) ? y : high + 0.3)) {
				this.beside(this.rails, x, y, z, shape);
			}

			if (prop) {
				this.beside(this.stubs, x, y, z, shape);
			}

			if (Double.isNaN(high) && sliver(shape)) {
				// (The very edge of something that stands in the next column.)
				continue;
			}

			if (!prop && !Double.isNaN(high) && !Double.isNaN(thing)) {
				if (thing - high > LOW && thing - high < HIGH) {
					this.tops.add(node(x, z, eighths(thing - this.origin.getY())));
				}

				thing = Double.NaN;
			}

			if (!Double.isNaN(high) && ceiling - high >= HEAD) {
				found.add(high - this.origin.getY());

				if (ceiling - high < HEAD + DROP) {
					this.room.put(node(x, z, eighths(high - this.origin.getY())), ceiling - high);
				}

				thing = prop ? high : Double.NaN;
			}

			ceiling = Math.min(ceiling, Double.isNaN(high) && shape.max(Direction.Axis.Y) < 0.6 ? ceiling : low);
		}

		Collections.reverse(found);
		return found.stream().mapToDouble(Double::doubleValue).toArray();
	}

	private void beside(Long2ObjectOpenHashMap<List<AABB>> things, int x, int y, int z, VoxelShape shape) {
		List<AABB> all = things.computeIfAbsent(column(x, z), k -> new ArrayList<>());

		for (AABB box : shape.toAabbs()) {
			all.add(box.move(x, y - this.origin.getY(), z));
		}
	}

	/** Whether all of it is so close to the edges that a body in the middle of the column does not touch it. */
	private static boolean sliver(VoxelShape shape) {
		for (net.minecraft.world.phys.AABB box : shape.toAabbs()) {
			if (box.minX < 0.78 && box.maxX > 0.22 && box.minZ < 0.78 && box.maxZ > 0.22) {
				return false;
			}
		}

		return true;
	}

	/** Whether there is a door to go through at that place. */
	public boolean door(int x, double y, int z) {
		return this.doors.contains(BlockPos.asLong(x, Mth.floor(y + 0.1), z));
	}

	/** Whether one can hold on to a ladder there, the feet at that height (at its top: stand over it). */
	private boolean ladder(int x, int y, int z) {
		return this.ladders.contains(BlockPos.asLong(x, y, z)) || this.ladders.contains(BlockPos.asLong(x, y - 1, z));
	}

	/** Whether one holds on to a ladder at that point of a way. */
	public boolean rung(Vec3 at) {
		return this.ladder(Mth.floor(at.x), Mth.floor(at.y + 0.1), Mth.floor(at.z));
	}

	private static final double[] NONE = {};

	/** Every height in a column on which there is room to stand, low to high. */
	public double[] levels(int x, int z) {
		return this.floors(x, z);
	}

	/** Whether that height is the top of a thing (a table, a crate), not of the ground. */
	public boolean thing(int x, double floor, int z) {
		return this.top(x, floor, z);
	}

	/** The floor at that place nearest to a height, or NaN when there is none within reach. */
	public double floor(double x, double y, double z, double reach) {
		double best = Double.NaN;

		for (double floor : this.floors(Mth.floor(x), Mth.floor(z))) {
			if (Math.abs(floor - y) <= reach && (Double.isNaN(best) || Math.abs(floor - y) < Math.abs(best - y))) {
				best = floor;
			}
		}

		return best;
	}

	/** Whether that floor of a column is the top of a table, a chair, a crate: nothing one walks over. */
	private boolean top(double x, double floor, double z) {
		return !this.tops.isEmpty() && this.tops.contains(node(Mth.floor(x), Mth.floor(z), eighths(floor)));
	}

	/** Whether one bumps one's head in getting from a floor to another a step away: over the lower of the two there is no room for whoever still stands on the higher. */
	private boolean bumps(int x, int z, double y, int nx, int nz, double floor) {
		if (this.room.isEmpty() || Math.abs(floor - y) <= STEP) {
			return false;
		}

		double over = floor > y ? this.room.getOrDefault(node(x, z, eighths(y)), 99.0) : this.room.getOrDefault(node(nx, nz, eighths(floor)), 99.0);
		return over < Math.abs(floor - y) + HEAD;
	}

	/** The same as {@link #floor}, but only ground to walk on: NaN over a table, unless one stands on it already. */
	public double ground(double x, double y, double z, double reach) {
		double floor = this.floor(x, y, z, reach);
		return !Double.isNaN(floor) && Math.abs(floor - y) > 0.15 && this.top(x, floor, z) ? Double.NaN : floor;
	}

	/** Whether something solid is in that part of a column a body would fill (read from the map as it was built). */
	private static boolean filled(double x, double y, double z, double low, double high) {
		OsmaraMap map = OsmaraMap.get();
		AABB body = new AABB(x - 0.28, y + low, z - 0.28, x + 0.28, y + high, z + 0.28);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		for (BlockPos cell : BlockPos.betweenClosed(Mth.floor(body.minX), Mth.floor(body.minY) - 1, Mth.floor(body.minZ), Mth.floor(body.maxX), Mth.floor(body.maxY), Mth.floor(body.maxZ))) {
			BlockState state = map.at(cell.getX(), cell.getY(), cell.getZ());

			if (state == null || state.isAir() || door(state)) {
				continue;
			}

			for (AABB box : solid(map, Set.of(), state, cell.getX(), cell.getY(), cell.getZ(), pos).toAabbs()) {
				if (box.move(cell).intersects(body)) {
					return true;
				}
			}
		}

		return false;
	}

	/** Whether a body has room there: nothing solid reaches into it above the knees. Only on the map ({@link #over}). */
	public boolean fits(Vec3 at) {
		return !Osmara.land(Mth.floor(at.x), Mth.floor(at.z)) || !filled(at.x, at.y, at.z, 0.3, 1.7);
	}

	/**
	 * Where one can stand nearest to a place that something fills (a crate, a table that came there later);
	 * the place itself when it is free. Only on the map ({@link #over}).
	 */
	public Vec3 free(Vec3 at) {
		if (!Osmara.land(Mth.floor(at.x), Mth.floor(at.z)) || !filled(at.x, at.y, at.z, 0.3, 1.7)) {
			return at;
		}

		Vec3 best = at;
		double least = 9.0;

		for (int ring = 2; ring <= 12; ring++) {
			for (int i = 0; i < 16; i++) {
				double a = i * Math.PI / 8.0;
				double dx = Math.sin(a) * ring * 0.25;
				double dz = Math.cos(a) * ring * 0.25;
				double y = this.floor(at.x + dx, at.y, at.z + dz, 1.1);
				double far = ring * 0.25 + Math.abs(y - at.y) * 1.5;

				if (Double.isNaN(y) || far >= least || filled(at.x + dx, y, at.z + dz, 0.3, 1.7)) {
					continue;
				}

				// (Not through a wall.)
				boolean wall = false;

				for (int k = 1; k < ring && !wall; k++) {
					wall = filled(at.x + dx * k / ring, at.y, at.z + dz * k / ring, 1.95, 2.2);
				}

				if (!wall) {
					least = far;
					best = new Vec3(at.x + dx, y, at.z + dz);
				}
			}
		}

		return best;
	}

	/**
	 * What a walker finds in a cell on that floor, as a sign (for the tools): "." free, "s" something low at the legs, "r" a rail or a post,
	 * "T" the top of a piece of furniture, "D" a door, "#" nothing to stand on.
	 */
	public char sign(int x, double y, int z) {
		double floor = this.floor(x + 0.5, y, z + 0.5, 0.7);

		if (Double.isNaN(floor)) {
			return '#';
		}

		return this.door(x, floor, z) ? 'D' : this.top(x, floor, z) ? 'T' : this.barred(x + 0.5, floor, z + 0.5) ? 'r' : this.stubbed(x + 0.5, floor, z + 0.5) ? 's' : '.';
	}

	/** Whether one can go straight from one point to another. */
	public boolean straight(Vec3 from, Vec3 to) {
		double length = Math.hypot(to.x - from.x, to.z - from.z);
		int steps = Math.max(1, (int) Math.ceil(length * 2.5));
		double y = from.y;
		double sx = length < 1.0E-4 ? 0.0 : -(to.z - from.z) / length * 0.3;
		double sz = length < 1.0E-4 ? 0.0 : (to.x - from.x) / length * 0.3;

		for (int i = 1; i <= steps; i++) {
			double x = from.x + (to.x - from.x) * i / steps;
			double z = from.z + (to.z - from.z) * i / steps;
			double next = this.ground(x, y, z, STEP);

			if (Double.isNaN(next) || this.shut != null && this.shut.at(x, next, z) || this.thing(x, next, z) || this.barred(x, next, z) || Double.isNaN(this.ground(x + sx, next, z + sz, STEP)) || Double.isNaN(this.ground(x - sx, next, z - sz, STEP))) {
				return false;
			}

			y = next;
		}

		return Math.abs(y - to.y) < 0.8;
	}

	/** The same, with nothing low in the way of the legs, either. */
	private boolean smooth(Vec3 from, Vec3 to) {
		if (!this.straight(from, to)) {
			return false;
		}

		double length = Math.hypot(to.x - from.x, to.z - from.z);
		int steps = this.stubs.isEmpty() ? 0 : Math.max(1, (int) Math.ceil(length * 3.0));
		double y = from.y;

		// (Where one starts and where one ends one stands as one was put.)
		for (int i = 1; i < steps; i++) {
			double x = from.x + (to.x - from.x) * i / steps;
			double z = from.z + (to.z - from.z) * i / steps;
			double next = this.ground(x, y, z, STEP);
			y = Double.isNaN(next) ? y : next;

			if (this.stubbed(x, y, z)) {
				return false;
			}
		}

		return true;
	}

	/**
	 * A way from one point to another (at most {@code limit} places looked at), or null. The points
	 * lie on the floor; the first is left out.
	 */
	public @org.jspecify.annotations.Nullable List<Vec3> find(Vec3 from, Vec3 to, int limit) {
		return this.find(from, to, limit, true);
	}

	/** The same; whoever cannot climb goes round ({@code climbs}: up and down ladders too). */
	public @org.jspecify.annotations.Nullable List<Vec3> find(Vec3 from, Vec3 to, int limit, boolean climbs) {
		double startY = this.floor(from.x, from.y, from.z, 1.6);
		double goalY = this.floor(to.x, to.y, to.z, 2.5);

		if (Double.isNaN(goalY)) {
			return null;
		}

		if (Double.isNaN(startY)) {
			// (Close against a post or a crate: a step away from it first.)
			Vec3 aside = this.aside(from);
			List<Vec3> way = aside == null ? null : this.find(aside, new Vec3(to.x, goalY, to.z), Map.of(), limit, climbs);

			if (way == null) {
				return null;
			}

			List<Vec3> all = new ArrayList<>(way);
			all.addFirst(aside);
			return all;
		}

		return this.find(new Vec3(from.x, startY, from.z), new Vec3(to.x, goalY, to.z), Map.of(), limit, climbs);
	}

	/**
	 * The way there, or if there is none (a wall between, somebody up on a roof) the way as near to it as one gets: so nobody has to run against the wall
	 * that is between. Null: not a step nearer than where one stands.
	 */
	public @org.jspecify.annotations.Nullable List<Vec3> approach(Vec3 from, Vec3 to, int limit, boolean climbs, @org.jspecify.annotations.Nullable Shut shut) {
		double startY = this.floor(from.x, from.y, from.z, 1.6);
		this.shut = shut;

		try {
			if (Double.isNaN(startY)) {
				return this.find(from, to, limit, climbs);
			}

			double goalY = this.floor(to.x, to.y, to.z, 2.5);
			this.nearest = true;
			return this.find(new Vec3(from.x, startY, from.z), new Vec3(to.x, Double.isNaN(goalY) ? to.y : goalY, to.z), Map.of(), limit, climbs);
		} finally {
			this.nearest = false;
			this.shut = null;
		}
	}

	/** Places somebody does not go to though there is a floor. */
	public interface Shut {
		boolean at(double x, double floor, double z);
	}

	/** Whose way is looked for just now: where they do not go. */
	private @org.jspecify.annotations.Nullable Shut shut;

	/** Whether one can go straight from one point to another without coming to where one does not go. */
	public boolean straight(Vec3 from, Vec3 to, @org.jspecify.annotations.Nullable Shut shut) {
		this.shut = shut;

		try {
			return this.straight(from, to);
		} finally {
			this.shut = null;
		}
	}

	/** Set while {@link #approach} searches: a way that ends short of the goal is one too. */
	private boolean nearest;

	/** The nearest place beside one where there is a floor to stand on, a step away at most; null: none. */
	private @org.jspecify.annotations.Nullable Vec3 aside(Vec3 from) {
		for (double far : new double[] {0.5, 0.8, 1.1}) {
			for (int i = 0; i < 8; i++) {
				double x = from.x + Math.sin(i * Math.PI / 4.0) * far;
				double z = from.z + Math.cos(i * Math.PI / 4.0) * far;
				double y = this.floor(x, from.y, z, 0.7);

				if (!Double.isNaN(y)) {
					return new Vec3(x, y, z);
				}
			}
		}

		return null;
	}

	/**
	 * A way to where one can stand beside a point (a seat, a bed, a place behind things), from where
	 * one can stand beside another: the best of both, or null. The first of its points is where it
	 * begins, the last where one stands before sitting down.
	 */
	public @org.jspecify.annotations.Nullable List<Vec3> beside(Where from, boolean leaves, Where to, boolean arrives, int limit) {
		List<Vec3> way = this.beside(from, leaves, to, arrives, limit, 2.05);
		// (Behind a table, in a corner: from a little farther off.)
		return way == null && (leaves || arrives) ? this.beside(from, leaves, to, arrives, limit, 3.1) : way;
	}

	private @org.jspecify.annotations.Nullable List<Vec3> beside(Where from, boolean leaves, Where to, boolean arrives, int limit, double reach) {
		Map<Long, Double> begins = this.stands(from, leaves, reach);
		Map<Long, Double> ends = this.stands(to, arrives, reach);

		if (begins.isEmpty() || ends.isEmpty()) {
			return null;
		}

		List<Vec3> best = null;

		for (long start : begins.entrySet().stream().sorted(Map.Entry.comparingByValue()).limit(reach > 2.1 ? 8 : 3).map(Map.Entry::getKey).toList()) {
			Vec3 first = leaves ? new Vec3(nodeX(start) + 0.5, nodeY(start), nodeZ(start) + 0.5) : new Vec3(from.at().x, nodeY(start), from.at().z);
			Vec3 last = null;

			if (ends.size() == 1) {
				long end = ends.keySet().iterator().next();
				last = arrives ? new Vec3(nodeX(end) + 0.5, nodeY(end), nodeZ(end) + 0.5) : new Vec3(to.at().x, nodeY(end), to.at().z);
			}

			List<Vec3> way = this.find(first, last == null ? new Vec3(to.at().x, to.at().y, to.at().z) : last, last == null ? ends : Map.of(), limit, true);

			if (way != null) {
				List<Vec3> all = new ArrayList<>(way.size() + 1);
				all.add(first);
				all.addAll(way);

				// (Not over the own chair, where one can get up on its other side.)
				if (all.stream().noneMatch(p -> this.top(p.x, p.y, p.z))) {
					return all;
				}

				best = best == null ? all : best;
			}
		}

		return best;
	}

	/** Where one can stand at a place, or round it ({@code beside}: it is a seat or a bed), each with how little it suits. */
	private Map<Long, Double> stands(Where where, boolean beside, double reach) {
		Vec3 at = where.at();
		Map<Long, Double> all = new HashMap<>();
		int x = Mth.floor(at.x);
		int z = Mth.floor(at.z);

		if (!beside) {
			double floor = this.floor(at.x, at.y, at.z, 0.7);

			if (!Double.isNaN(floor)) {
				all.put(node(x, z, eighths(floor)), 0.0);
				return all;
			}
		}

		double rad = Math.toRadians(where.yaw());

		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				double ox = x + dx + 0.5 - at.x;
				double oz = z + dz + 0.5 - at.z;
				double off = Math.hypot(ox, oz);

				if (off > reach) {
					continue;
				}

				for (double floor : this.floors(x + dx, z + dz)) {
					double rise = floor - at.y;

					// (Not on the seat itself, nor on the table before it.)
					if (rise > (beside ? 0.3 : 0.7) || rise < -1.15 || beside && this.top(x + dx, floor, z + dz)) {
						continue;
					}

					double front = off < 0.01 ? 0.0 : (-Math.sin(rad) * ox + Math.cos(rad) * oz) / off;
					all.put(node(x + dx, z + dz, eighths(floor)), off * 2.0 + (front < -0.3 && beside ? 2.5 : 0.0) + Math.abs(rise) * 1.5);
				}
			}
		}

		return all;
	}

	/** The way itself, both ends on the ground; {@code ends}: it may end at any of these instead (each with what that costs). */
	private @org.jspecify.annotations.Nullable List<Vec3> find(Vec3 from, Vec3 end, Map<Long, Double> ends, int limit, boolean climbs) {
		double startY = from.y;
		double goalY = end.y;
		Vec3 to = end;
		boolean one = ends.isEmpty();

		if (one && from.distanceToSqr(end) < 3600.0 && this.smooth(from, end)) {
			return this.follow(from, end);
		}

		int gx = Mth.floor(to.x);
		int gz = Mth.floor(to.z);
		long start = node(Mth.floor(from.x), Mth.floor(from.z), eighths(startY));
		long goal = node(gx, gz, eighths(goalY));
		// (Before one of several places: the way there is not over before what it costs to stand just there.)
		record Open(long node, double cost, boolean last) {
		}
		PriorityQueue<Open> open = new PriorityQueue<>((a, b) -> Double.compare(a.cost, b.cost));
		Long2DoubleOpenHashMap costs = new Long2DoubleOpenHashMap();
		Long2LongOpenHashMap came = new Long2LongOpenHashMap();
		LongOpenHashSet done = new LongOpenHashSet();
		costs.defaultReturnValue(Double.MAX_VALUE);
		costs.put(start, 0.0);
		open.add(new Open(start, 0.0, false));
		long closest = start;
		double least = off(start, end);

		while (!open.isEmpty() && done.size() < limit) {
			Open next0 = open.poll();
			long node = next0.node;

			if (next0.last) {
				return node == start ? List.of(from) : this.trace(came, start, node, from, new Vec3(nodeX(node) + 0.5, nodeY(node), nodeZ(node) + 0.5));
			}

			if (!done.add(node)) {
				continue;
			}

			if (one && node == goal) {
				return this.trace(came, start, goal, from, end);
			}

			if (this.nearest && off(node, end) < least) {
				least = off(node, end);
				closest = node;
			}

			if (!one && ends.containsKey(node)) {
				open.add(new Open(node, costs.get(node) + ends.get(node), true));
			}

			int x = nodeX(node);
			int z = nodeZ(node);
			double y = nodeY(node);
			double cost = costs.get(node);

			// Up and down ladders, slowly, one after the other.
			for (int side = -1; climbs && !this.ladders.isEmpty() && side < 4; side++) {
				int nx = side < 0 ? x : x + SIDES[side][0];
				int nz = side < 0 ? z : z + SIDES[side][1];
				this.floors(nx, nz);

				for (int ny = Mth.ceil(y - 1.1); ny <= y + 1.1; ny++) {
					if (!this.ladder(nx, ny, nz) || side >= 0 && Math.abs(ny - y) > STEP) {
						continue;
					}

					long next = node(nx, nz, eighths(ny));
					double total = cost + (side < 0 ? 2.6 * Math.abs(ny - y) : 2.0);

					if (next != node && total < costs.get(next)) {
						costs.put(next, total);
						came.put(next, node);
						open.add(new Open(next, total + Math.max(0.0, Math.max(Math.abs(gx - nx), Math.abs(gz - nz)) - (one ? 0.0 : 2.5)), false));
					}
				}
			}

			for (int side = 0; side < SIDES.length; side++) {
				int nx = x + SIDES[side][0];
				int nz = z + SIDES[side][1];

				// (Round a corner only where both cells beside it are free, and not a chair or a table.)
				if (side >= 4 && (Double.isNaN(this.ground(nx + 0.5, y, z + 0.5, STEP)) || Double.isNaN(this.ground(x + 0.5, y, nz + 0.5, STEP)))) {
					continue;
				}

				for (double floor : this.floors(nx, nz)) {
					double rise = floor - y;

					if (rise > JUMP || rise < -DROP || side >= 4 && Math.abs(rise) > STEP || this.shut != null && this.shut.at(nx + 0.5, floor, nz + 0.5)) {
						continue;
					}

					double step = side >= 4 ? 1.4142 : 1.0;

					if (Math.abs(rise) > STEP) {
						step += this.bumps(x, z, y, nx, nz, floor) ? OVER : 3.0;
					}

					if (this.top(nx, floor, nz)) {
						step += OVER;
					}

					// (Round a speeder or a ship, unless there is no way but over it.)
					if (this.thing(nx + 0.5, floor, nz + 0.5) || this.thing((x + nx + 1) * 0.5, floor, (z + nz + 1) * 0.5)) {
						step += OVER;
					}

					// (Not through a rail, unless there is no way round it.)
					if (this.barred(x, z, nx, nz, Math.max(y, floor))) {
						step += OVER;
					} else if (this.stubbed(x, z, nx, nz, Math.max(y, floor))) {
						step += ROUND;
					}

					// Not along walls and edges when there is room.
					step += this.narrow(nx, floor, nz) * 0.35;

					if (!this.doors.isEmpty() && this.door(nx, floor, nz)) {
						// Through a door only straight on, and rather not at all.
						if (side >= 4) {
							continue;
						}

						step += 2.5;
					}

					long next = node(nx, nz, eighths(floor));
					double total = cost + step;

					if (total < costs.get(next)) {
						costs.put(next, total);
						came.put(next, node);
						double dx = Math.abs(gx - nx);
						double dz = Math.abs(gz - nz);
						open.add(new Open(next, total + Math.max(0.0, Math.max(dx, dz) + 0.4142 * Math.min(dx, dz) - (one ? 0.0 : 2.5)), false));
					}
				}
			}
		}

		return this.nearest && closest != start && least < off(start, end) - 0.7 ? this.trace(came, start, closest, from, new Vec3(nodeX(closest) + 0.5, nodeY(closest), nodeZ(closest) + 0.5)) : null;
	}

	/** How far a place looked at is from a point (up and down counts more: the floor below is not near). */
	private static double off(long node, Vec3 at) {
		return Math.hypot(nodeX(node) + 0.5 - at.x, nodeZ(node) + 0.5 - at.z) + Math.abs(nodeY(node) - at.y) * 1.5;
	}

	private int narrow(int x, double y, int z) {
		int narrow = 0;

		for (int side = 0; side < 4; side++) {
			if (Double.isNaN(this.floor(x + SIDES[side][0] + 0.5, y, z + SIDES[side][1] + 0.5, 1.2))) {
				narrow++;
			}
		}

		return narrow;
	}

	/** Back from the goal, corners cut where one can go straight. */
	private List<Vec3> trace(Long2LongOpenHashMap came, long start, long goal, Vec3 from, Vec3 end) {
		List<Vec3> points = new ArrayList<>();
		points.add(end);
		long node = goal;

		while (node != start) {
			node = came.get(node);

			if (node != start) {
				points.add(new Vec3(nodeX(node) + 0.5, nodeY(node), nodeZ(node) + 0.5));
			}
		}

		points.add(from);
		Collections.reverse(points);
		List<Vec3> way = new ArrayList<>();
		int at = 0;

		while (at < points.size() - 1) {
			int next = at + 1;

			for (int far = Math.min(points.size() - 1, at + 14); far > at + 1; far--) {
				if (this.smooth(points.get(at), points.get(far))) {
					next = far;
					break;
				}
			}

			way.addAll(this.follow(points.get(at), points.get(next)));
			at = next;
		}

		return way;
	}

	/** A straight piece with the ground's height at each block. */
	List<Vec3> follow(Vec3 from, Vec3 to) {
		List<Vec3> points = new ArrayList<>();
		int steps = Math.max(1, (int) Math.ceil(Math.hypot(to.x - from.x, to.z - from.z)));
		double y = from.y;

		for (int i = 1; i < steps; i++) {
			double x = from.x + (to.x - from.x) * i / steps;
			double z = from.z + (to.z - from.z) * i / steps;
			double floor = this.floor(x, y, z, JUMP);
			y = Double.isNaN(floor) ? y : floor;
			points.add(new Vec3(x, y, z));
		}

		points.add(to);
		return points;
	}
}
