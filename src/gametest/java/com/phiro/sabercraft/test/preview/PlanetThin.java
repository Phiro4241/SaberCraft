package com.phiro.sabercraft.test.preview;

import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Ways;

/**
 * Thin things between two cells one could walk from one to the other (a rail that stands exactly on the
 * line between them): whoever has their way worked out must not be sent through them.
 */
final class PlanetThin {
	private static final double STEP = 0.62;
	private static final double HALF = 0.28;
	/** What stands about and is higher than this over the ground is gone round, not stepped over. */
	private static final double LOW = 0.32;
	private static final double LEGS = 0.2;

	private record Edge(int x, int z, int dx, int dz, double y) {
		private double middleX() {
			return this.x + 0.5 + this.dx * 0.5;
		}

		private double middleZ() {
			return this.z + 0.5 + this.dz * 0.5;
		}
	}

	private final OsmaraMap map = OsmaraMap.get();
	private final Ways ways = Ways.over(Set.of());
	private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
	private final Method floors;
	private final Method solid;
	private final Method barred;
	private final Method stubbed;
	/** How many such steps there are; {@code found} has those that {@link Ways} does not know of. */
	private int known;
	private int low;

	private PlanetThin() throws ReflectiveOperationException {
		this.floors = Ways.class.getDeclaredMethod("floors", int.class, int.class);
		this.floors.setAccessible(true);
		this.solid = Ways.class.getDeclaredMethod("solid", OsmaraMap.class, Set.class, BlockState.class, int.class, int.class, int.class, BlockPos.MutableBlockPos.class);
		this.solid.setAccessible(true);
		this.barred = Ways.class.getDeclaredMethod("barred", int.class, int.class, int.class, int.class, double.class);
		this.barred.setAccessible(true);
		this.stubbed = Ways.class.getDeclaredMethod("stubbed", int.class, int.class, int.class, int.class, double.class);
		this.stubbed.setAccessible(true);
	}

	static int run() {
		try {
			return new PlanetThin().look();
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	@SuppressWarnings("unchecked")
	private int look() throws ReflectiveOperationException {
		this.map.buildAll();
		List<Edge> found = new ArrayList<>();
		int through = 0;

		for (List<OsmaraMap.Prop> here : this.map.allProps()) {
			for (OsmaraMap.Prop prop : here) {
				// (Only what stands about is thin and off the grid.)
				through += this.round(prop, found);
			}
		}

		Set<Edge> left = new HashSet<>(found);
		int places = 0;

		while (!left.isEmpty()) {
			Edge first = left.iterator().next();
			left.remove(first);
			ArrayDeque<Edge> open = new ArrayDeque<>(List.of(first));
			int size = 0;

			while (!open.isEmpty()) {
				Edge at = open.poll();
				size++;

				for (Edge other : List.copyOf(left)) {
					if (Math.abs(other.middleX() - at.middleX()) < 1.6 && Math.abs(other.middleZ() - at.middleZ()) < 1.6 && Math.abs(other.y - at.y) < 1.5) {
						left.remove(other);
						open.add(other);
					}
				}
			}

			places++;
			System.out.printf("THIN %5.1f %5.1f %5.1f  %2d  %s%n", first.middleX(), first.y, first.middleZ(), size, this.named(first));
		}

		for (String name : new String[] {"rails", "stubs"}) {
			java.lang.reflect.Field field = Ways.class.getDeclaredField(name);
			field.setAccessible(true);
			System.out.println(name + ": " + ((it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<List<AABB>>) field.get(this.ways)).values().stream().mapToInt(List::size).sum() + " boxes");
		}

		System.out.println(through + " steps looked at, " + this.known + " with something thin in between (" + this.low + " of them low), " + found.size() + " of which a walker would not notice, at " + places + " places");
		return places == 0 ? 0 : 1;
	}

	private final Set<Long> seen = new HashSet<>();

	private int round(OsmaraMap.Prop prop, List<Edge> found) throws ReflectiveOperationException {
		int looked = 0;
		int reach = Mth.ceil(3.0);

		for (int x = Mth.floor(prop.x()) - reach; x <= Mth.floor(prop.x()) + reach; x++) {
			for (int z = Mth.floor(prop.z()) - reach; z <= Mth.floor(prop.z()) + reach; z++) {
				if (!this.seen.add(BlockPos.asLong(x, 0, z))) {
					continue;
				}

				for (int side = 0; side < 2; side++) {
					int dx = side == 0 ? 1 : 0;
					int dz = 1 - dx;

					for (double a : (double[]) this.floors.invoke(this.ways, x, z)) {
						for (double b : (double[]) this.floors.invoke(this.ways, x + dx, z + dz)) {
							if (Math.abs(a - b) > STEP) {
								continue;
							}

							looked++;
							double y = Math.max(a, b);

							boolean high = this.blocked(new AABB(x + 0.5 - HALF, y + STEP, z + 0.5 - HALF, x + dx + 0.5 + HALF, Math.min(a, b) + 1.7, z + dz + 0.5 + HALF), false);
							boolean low = !high && this.blocked(new AABB(x + 0.5 - LEGS, y + LOW, z + 0.5 - LEGS, x + dx + 0.5 + LEGS, y + STEP, z + dz + 0.5 + LEGS), true);

							if (!high && !low) {
								continue;
							}

							if ((boolean) (high ? this.barred : this.stubbed).invoke(this.ways, x, z, x + dx, z + dz, y)) {
								this.known++;
								this.low += low ? 1 : 0;
							} else {
								found.add(new Edge(x, z, dx, dz, y));
							}
						}
					}
				}
			}
		}

		return looked;
	}

	/** {@code things}: only what stands about, no steps and slabs. */
	private boolean blocked(AABB body, boolean things) throws ReflectiveOperationException {
		for (BlockPos cell : BlockPos.betweenClosed(Mth.floor(body.minX), Mth.floor(body.minY) - 1, Mth.floor(body.minZ), Mth.floor(body.maxX), Mth.floor(body.maxY), Mth.floor(body.maxZ))) {
			BlockState state = this.map.at(cell.getX(), cell.getY(), cell.getZ());

			if (state == null || state.isAir() || Ways.door(state) || state.getBlock() instanceof LadderBlock || !state.getFluidState().isEmpty()) {
				continue;
			}

			if (things && !OsmaraBlocks.anchor(state) && !state.is(Blocks.BARRIER)) {
				continue;
			}

			for (AABB box : ((VoxelShape) this.solid.invoke(null, this.map, Set.of(), state, cell.getX(), cell.getY(), cell.getZ(), this.pos)).toAabbs()) {
				if (box.move(cell).intersects(body)) {
					return true;
				}
			}
		}

		return false;
	}

	/** The things that stand there. */
	private String named(Edge edge) {
		Vec3 at = new Vec3(edge.middleX(), edge.y, edge.middleZ());
		Set<String> names = new java.util.TreeSet<>();

		for (int dx = -2; dx <= 2; dx++) {
			for (int dy = -1; dy <= 2; dy++) {
				for (int dz = -2; dz <= 2; dz++) {
					for (OsmaraMap.Prop prop : this.map.props(Mth.floor(at.x) + dx, Mth.floor(at.y) + dy, Mth.floor(at.z) + dz)) {
						names.add(prop.type().id);
					}
				}
			}
		}

		return String.join(" ", names);
	}
}
