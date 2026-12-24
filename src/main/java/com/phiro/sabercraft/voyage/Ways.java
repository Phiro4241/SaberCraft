package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Phase 34: ways on foot over the land and through the houses, for everyone the server moves. Each
 * column is read once from the blocks as they stand (with their real shapes: steps, slabs, thin
 * layers, things that stand about) and kept until the world changes.
 */
public final class Ways {
	/** What a walker steps up without a jump, jumps up, and drops down. */
	private static final double STEP = 0.62;
	private static final double JUMP = 1.12;
	private static final double DROP = 1.3;
	private static final double HEAD = 1.75;
	private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

	private final Level level;
	private final BlockPos origin;
	/** The floors of a column (heights in the place's space, low to high). */
	private final Long2ObjectOpenHashMap<double[]> floors = new Long2ObjectOpenHashMap<>();

	Ways(Level level, BlockPos origin) {
		this.level = level;
		this.origin = origin;
	}

	/** The world changed: everything is read anew. */
	void forget() {
		this.floors.clear();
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
		return this.level.hasChunk(this.origin.getX() + Mth.floor(x) >> 4, this.origin.getZ() + Mth.floor(z) >> 4);
	}

	private double[] floors(int x, int z) {
		long key = column(x, z);
		double[] known = this.floors.get(key);

		if (known != null) {
			return known;
		}

		int wx = this.origin.getX() + x;
		int wz = this.origin.getZ() + z;

		if (!this.level.hasChunk(wx >> 4, wz >> 4)) {
			return NONE;
		}

		List<Double> found = new ArrayList<>();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int top = Math.min(this.level.getMaxY(), this.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, wx, wz) + 3);
		// From the sky down: how much room there is over each surface.
		double ceiling = 1.0E9;

		for (int y = top; y >= this.level.getMinY(); y--) {
			BlockState state = this.level.getBlockState(pos.set(wx, y, wz));

			if (state.isAir()) {
				continue;
			}

			if (!state.getFluidState().isEmpty()) {
				ceiling = y;
				continue;
			}

			VoxelShape shape = state.getCollisionShape(this.level, pos);

			if (shape.isEmpty()) {
				continue;
			}

			// Only what is over the middle of the column counts to stand on, and all of it to bump into.
			double up = shape.max(Direction.Axis.Y, 0.5, 0.5);
			double high = up == Double.NEGATIVE_INFINITY ? Double.NaN : y + up;
			double low = y + shape.min(Direction.Axis.Y);

			if (!Double.isNaN(high) && ceiling - high >= HEAD) {
				found.add(high - this.origin.getY());
			}

			ceiling = Math.min(ceiling, Double.isNaN(high) && shape.max(Direction.Axis.Y) < 0.6 ? ceiling : low);
		}

		Collections.reverse(found);
		double[] floors = found.stream().mapToDouble(Double::doubleValue).toArray();
		this.floors.put(key, floors);
		return floors;
	}

	private static final double[] NONE = {};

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
			double next = this.floor(x, y, z, STEP);

			if (Double.isNaN(next) || Double.isNaN(this.floor(x + sx, next, z + sz, STEP)) || Double.isNaN(this.floor(x - sx, next, z - sz, STEP))) {
				return false;
			}

			y = next;
		}

		return Math.abs(y - to.y) < 0.8;
	}

	/**
	 * A way from one point to another (at most {@code limit} places looked at), or null. The points
	 * lie on the floor; the first is left out.
	 */
	public @org.jspecify.annotations.Nullable List<Vec3> find(Vec3 from, Vec3 to, int limit) {
		double startY = this.floor(from.x, from.y, from.z, 1.6);
		double goalY = this.floor(to.x, to.y, to.z, 2.5);

		if (Double.isNaN(startY) || Double.isNaN(goalY)) {
			return null;
		}

		Vec3 end = new Vec3(to.x, goalY, to.z);

		if (from.distanceToSqr(end) < 3600.0 && this.straight(new Vec3(from.x, startY, from.z), end)) {
			return this.follow(new Vec3(from.x, startY, from.z), end);
		}

		int gx = Mth.floor(to.x);
		int gz = Mth.floor(to.z);
		long start = node(Mth.floor(from.x), Mth.floor(from.z), eighths(startY));
		long goal = node(gx, gz, eighths(goalY));
		record Open(long node, double cost) {
		}
		PriorityQueue<Open> open = new PriorityQueue<>((a, b) -> Double.compare(a.cost, b.cost));
		Long2DoubleOpenHashMap costs = new Long2DoubleOpenHashMap();
		Long2LongOpenHashMap came = new Long2LongOpenHashMap();
		LongOpenHashSet done = new LongOpenHashSet();
		costs.defaultReturnValue(Double.MAX_VALUE);
		costs.put(start, 0.0);
		open.add(new Open(start, 0.0));

		while (!open.isEmpty() && done.size() < limit) {
			long node = open.poll().node;

			if (!done.add(node)) {
				continue;
			}

			if (node == goal) {
				return this.trace(came, start, goal, new Vec3(from.x, startY, from.z), end);
			}

			int x = nodeX(node);
			int z = nodeZ(node);
			double y = nodeY(node);
			double cost = costs.get(node);

			for (int side = 0; side < SIDES.length; side++) {
				int nx = x + SIDES[side][0];
				int nz = z + SIDES[side][1];

				if (side >= 4 && (Double.isNaN(this.floor(nx + 0.5, y, z + 0.5, STEP)) || Double.isNaN(this.floor(x + 0.5, y, nz + 0.5, STEP)))) {
					continue;
				}

				for (double floor : this.floors(nx, nz)) {
					double rise = floor - y;

					if (rise > JUMP || rise < -DROP || side >= 4 && Math.abs(rise) > STEP) {
						continue;
					}

					double step = side >= 4 ? 1.4142 : 1.0;

					if (Math.abs(rise) > STEP) {
						step += 3.0;
					}

					// Not along walls and edges when there is room.
					step += this.narrow(nx, floor, nz) * 0.35;
					long next = node(nx, nz, eighths(floor));
					double total = cost + step;

					if (total < costs.get(next)) {
						costs.put(next, total);
						came.put(next, node);
						double dx = Math.abs(gx - nx);
						double dz = Math.abs(gz - nz);
						open.add(new Open(next, total + Math.max(dx, dz) + 0.4142 * Math.min(dx, dz)));
					}
				}
			}
		}

		return null;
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
				if (this.straight(points.get(at), points.get(far))) {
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
	private List<Vec3> follow(Vec3 from, Vec3 to) {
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
