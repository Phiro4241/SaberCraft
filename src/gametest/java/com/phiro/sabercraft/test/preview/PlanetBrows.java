package com.phiro.sabercraft.test.preview;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Ways;

/**
 * Looks for places one gets to only by ducking (a step up while the head is still under the edge of a floor or a beam stops
 * whoever does not know that) or only over a table, a crate, a machine. Spreads from every place one travels to over the
 * whole planet: once as it comes, once with a head, once without climbing on things, and tells what only the first reached.
 */
final class PlanetBrows {
	private static final double HIGH = 1.8;
	private static final double STEP = 0.6;
	private static final double JUMP = 1.2;
	private static final double DROP = -6.0;
	/** Smaller corners than this nobody misses. */
	private static final int LEAST = 8;
	/** And up to this size it matters only if something is there (a corner behind a nest, a roof's edge). */
	private static final int CORNER = 40;

	private enum Legs {
		ANY, UPRIGHT, ON_THE_FLOOR
	}

	private record Place(int x, int z, float y) {
	}

	private final OsmaraMap map = OsmaraMap.get();
	private final Ways ways = Ways.over(Set.of());
	private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
	private final Method floors;
	private final Method solid;
	private final Method top;
	private final LongOpenHashSet ladders;

	private PlanetBrows() throws ReflectiveOperationException {
		this.floors = Ways.class.getDeclaredMethod("floors", int.class, int.class);
		this.floors.setAccessible(true);
		this.solid = Ways.class.getDeclaredMethod("solid", OsmaraMap.class, Set.class, BlockState.class, int.class, int.class, int.class, BlockPos.MutableBlockPos.class);
		this.solid.setAccessible(true);
		this.top = Ways.class.getDeclaredMethod("top", double.class, double.class, double.class);
		this.top.setAccessible(true);
		Field field = Ways.class.getDeclaredField("ladders");
		field.setAccessible(true);
		this.ladders = (LongOpenHashSet) field.get(this.ways);
	}

	static int run() {
		try {
			return new PlanetBrows().look();
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	private int look() throws ReflectiveOperationException {
		this.map.buildAll();
		List<Place> starts = new ArrayList<>();

		for (OsmaraMap.Mark mark : this.map.marks()) {
			if (!mark.name().startsWith("travel.") && !mark.name().equals("town.square")) {
				continue;
			}

			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					int x = Mth.floor(mark.x()) + dx;
					int z = Mth.floor(mark.z()) + dz;

					for (double y : this.floors(x, z)) {
						if (Math.abs(y - mark.y()) < 1.5) {
							starts.add(new Place(x, z, (float) y));
						}
					}
				}
			}
		}

		Set<Place> all = this.spread(starts, Legs.ANY);
		int faults = this.told(all, this.spread(starts, Legs.UPRIGHT), "only by ducking") + this.told(all, this.spread(starts, Legs.ON_THE_FLOOR), "only over things");
		System.out.println(all.size() + " places, " + faults + " faults");
		return faults == 0 ? 0 : 1;
	}

	/** What was not reached, in pieces that hang together. */
	private int told(Set<Place> all, Set<Place> reached, String how) throws ReflectiveOperationException {
		Set<Place> left = new HashSet<>(all);
		left.removeAll(reached);
		int faults = 0;

		while (!left.isEmpty()) {
			Place first = left.iterator().next();
			ArrayDeque<Place> open = new ArrayDeque<>(List.of(first));
			left.remove(first);
			int size = 0;
			Place way = null;
			String name = "";

			while (!open.isEmpty()) {
				Place at = open.poll();
				// (The top of a thing itself is nothing anybody misses.)
				size += this.thing(at.x, at.y, at.z) ? 0 : 1;
				name = name.isEmpty() ? this.named(at) : name;

				for (Place next : this.next(at, Legs.ANY)) {
					if (left.remove(next)) {
						open.add(next);
					}

					way = way == null && reached.contains(next) ? next : way;
				}
			}

			if (size >= LEAST) {
				boolean fault = size >= CORNER || !name.isEmpty();
				faults += fault ? 1 : 0;
				System.out.println(String.format(Locale.ROOT, "%s %s: %d places round %d %.1f %d %s, from %s", fault ? "FAULT" : "corner", how, size, first.x, first.y, first.z, name, way));
			}
		}

		return faults;
	}

	/** What has its place there, or "". */
	private String named(Place at) {
		for (OsmaraMap.Mark mark : this.map.marks()) {
			if (Math.abs(mark.x() - at.x - 0.5) < 1.0 && Math.abs(mark.z() - at.z - 0.5) < 1.0 && Math.abs(mark.y() - at.y) < 1.2) {
				return mark.name();
			}
		}

		return "";
	}

	private double[] floors(int x, int z) throws ReflectiveOperationException {
		return (double[]) this.floors.invoke(this.ways, x, z);
	}

	private boolean thing(int x, double y, int z) throws ReflectiveOperationException {
		return (boolean) this.top.invoke(this.ways, (double) x, y, (double) z);
	}

	/** The lowest thing over the head of somebody who stands there. */
	private double ceiling(int x, int z, double y) throws ReflectiveOperationException {
		for (int h = Mth.floor(y + 0.5); h <= y + 3.5; h++) {
			BlockState state = this.map.at(x, h, z);

			if (state == null || state.isAir() || Ways.door(state)) {
				continue;
			}

			double least = Double.MAX_VALUE;

			for (AABB box : ((VoxelShape) this.solid.invoke(null, this.map, Set.of(), state, x, h, z, this.pos)).toAabbs()) {
				if (box.minX < 0.78 && box.maxX > 0.22 && box.minZ < 0.78 && box.maxZ > 0.22 && h + box.minY > y + 1.0) {
					least = Math.min(least, h + box.minY);
				}
			}

			if (least < Double.MAX_VALUE) {
				return least;
			}
		}

		return Double.MAX_VALUE;
	}

	private Set<Place> spread(List<Place> starts, Legs legs) throws ReflectiveOperationException {
		Set<Place> seen = new HashSet<>(starts);
		ArrayDeque<Place> open = new ArrayDeque<>(starts);

		while (!open.isEmpty()) {
			for (Place next : this.next(open.poll(), legs)) {
				if (seen.add(next)) {
					open.add(next);
				}
			}
		}

		return seen;
	}

	private boolean clear(int x, int z, double y) throws ReflectiveOperationException {
		for (double floor : this.floors(x, z)) {
			if (floor < y + JUMP && floor > y + DROP) {
				return true;
			}
		}

		return false;
	}

	private List<Place> next(Place at, Legs legs) throws ReflectiveOperationException {
		List<Place> found = new ArrayList<>();
		boolean head = legs == Legs.UPRIGHT;
		double over = head ? this.ceiling(at.x, at.z, at.y) : Double.MAX_VALUE;

		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				int x = at.x + dx;
				int z = at.z + dz;

				// (Round no corner that is filled.)
				if ((dx != 0 || dz != 0) && (dx == 0 || dz == 0 || this.clear(x, at.z, at.y) && this.clear(at.x, z, at.y))) {
					for (double y : this.floors(x, z)) {
						double up = y - at.y;

						if (legs == Legs.ON_THE_FLOOR && up > STEP && this.thing(x, y, z)) {
							continue;
						}

						if (up <= JUMP && up >= DROP && !(head && (up > 0.05 && over < y + HIGH || this.ceiling(x, z, y) < y + HIGH))) {
							found.add(new Place(x, z, (float) y));
						}
					}
				}

				this.climb(at, x, z, found);
			}
		}

		return found;
	}

	/** Up and down the ladder in that cell, to every floor beside it. */
	private void climb(Place at, int x, int z, List<Place> found) throws ReflectiveOperationException {
		this.floors(x, z);
		int low = Integer.MIN_VALUE;

		for (int y = Mth.floor(at.y + 0.1) - 1; y <= Mth.floor(at.y + 0.1) + 1; y++) {
			low = this.ladders.contains(BlockPos.asLong(x, y, z)) ? y : low;
		}

		if (low == Integer.MIN_VALUE) {
			return;
		}

		int top = low;

		while (this.ladders.contains(BlockPos.asLong(x, top + 1, z))) {
			top++;
		}

		while (this.ladders.contains(BlockPos.asLong(x, low - 1, z))) {
			low--;
		}

		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				for (double y : this.floors(x + dx, z + dz)) {
					if (y >= low - 3 && y <= top + 2.1) {
						found.add(new Place(x + dx, z + dz, (float) y));
					}
				}
			}
		}
	}
}
