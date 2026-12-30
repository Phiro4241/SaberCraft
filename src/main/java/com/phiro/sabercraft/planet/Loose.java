package com.phiro.sabercraft.planet;

import java.util.ArrayDeque;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Phase 34: what no longer hangs together with anything once a fire or a fall has taken blocks out of a building: it does
 * not stay in the air.
 */
public final class Loose {
	private static final double TOUCH = 1.0E-4;

	private Loose() {
	}

	/**
	 * Takes every block out of a box of cells that nothing holds: from the edge of the box inwards all is kept that touches
	 * what is held at a side.
	 *
	 * @param edges whether it is enough to touch along an edge, as the steps of a roof do
	 * @param air what is put where such a block was
	 */
	public static void clear(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, boolean edges, BlockState air) {
		int w = x1 - x0 + 1;
		int h = y1 - y0 + 1;
		int d = z1 - z0 + 1;
		BlockState[] cells = new BlockState[w * h * d];
		BitSet held = new BitSet(cells.length);
		ArrayDeque<Integer> open = new ArrayDeque<>();

		for (int i = 0; i < cells.length; i++) {
			int x = i % w;
			int y = i / w % h;
			int z = i / w / h;
			BlockState state = c.get(x0 + x, y0 + y, z0 + z);

			if (seen(state)) {
				cells[i] = state;

				if (x == 0 || y == 0 || z == 0 || x == w - 1 || y == h - 1 || z == d - 1) {
					held.set(i);
					open.add(i);
				}
			}
		}

		Map<BlockState, List<AABB>> shapes = new HashMap<>();

		while (!open.isEmpty()) {
			int i = open.poll();
			int x = i % w;
			int y = i / w % h;
			int z = i / w / h;

			for (int k = 0; k < 27; k++) {
				int dx = k % 3 - 1;
				int dy = k / 3 % 3 - 1;
				int dz = k / 9 - 1;

				// (Over a corner nothing holds.)
				if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) > (edges ? 2 : 1) || x + dx < 0 || y + dy < 0 || z + dz < 0 || x + dx >= w || y + dy >= h || z + dz >= d) {
					continue;
				}

				int next = ((z + dz) * h + y + dy) * w + x + dx;

				if (cells[next] != null && !held.get(next) && touch(shapes(shapes, cells[i]), shapes(shapes, cells[next]), dx, dy, dz)) {
					held.set(next);
					open.add(next);
				}
			}
		}

		for (int i = 0; i < cells.length; i++) {
			if (cells[i] != null && !held.get(i)) {
				c.set(x0 + i % w, y0 + i / w % h, z0 + i / w / h, air);
			}
		}
	}

	private static boolean seen(BlockState state) {
		return !state.isAir() && !state.is(Blocks.BARRIER) && !state.is(Blocks.LIGHT) && !OsmaraBlocks.anchor(state) && state.getFluidState().isEmpty();
	}

	private static List<AABB> shapes(Map<BlockState, List<AABB>> shapes, BlockState state) {
		return shapes.computeIfAbsent(state, s -> s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs());
	}

	private static boolean touch(List<AABB> one, List<AABB> other, int dx, int dy, int dz) {
		for (AABB a : one) {
			for (AABB b : other) {
				if (a.inflate(TOUCH).intersects(b.move(dx, dy, dz))) {
					return true;
				}
			}
		}

		return false;
	}

	/** In an overlay: takes a thing of the base away that stands at a place, wherever it hangs, and leaves the light of its cell. */
	public static void take(Canvas c, String id, double x, double y, double z) {
		for (OsmaraMap.Prop prop : c.props()) {
			if (prop.type().id.equals(id) && Math.abs(prop.x() - x) < 0.3 && Math.abs(prop.y() - y) < 0.3 && Math.abs(prop.z() - z) < 0.3) {
				BlockPos cell = BlockPos.of(prop.cell());
				BlockState there = c.get(cell.getX(), cell.getY(), cell.getZ());
				c.unhang(cell, other -> other == prop);

				if (there.is(Blocks.LIGHT)) {
					c.set(cell.getX(), cell.getY(), cell.getZ(), there);
				}
			}
		}
	}
}
