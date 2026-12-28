package com.phiro.sabercraft.planet;

import java.util.LinkedHashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: round things that only the client draws (great bones), made solid as closely as boxes allow: what they fill is taken down in quarters of a block,
 * and each half of a cell gets one box round what is filled there. Whole barriers would stand up to a block beside what one sees.
 */
public final class Cast {
	private static final double GRAIN = 0.25;

	/** By cell: a bit for each of its 64 parts (x, then z, then y). */
	private final Map<Long, Long> cells = new LinkedHashMap<>();

	/** Whether a point (map space) is in the thing. */
	@FunctionalInterface
	public interface Inside {
		boolean test(double x, double y, double z);
	}

	public Cast ball(Vec3 at, double radius) {
		return this.fill(at.x - radius, at.y - radius, at.z - radius, at.x + radius, at.y + radius, at.z + radius, (x, y, z) -> at.distanceToSqr(x, y, z) <= radius * radius);
	}

	/** Takes down what of a region is in the thing. */
	public Cast fill(double x0, double y0, double z0, double x1, double y1, double z1, Inside inside) {
		for (int x = part(x0); x <= part(x1); x++) {
			for (int y = part(y0); y <= part(y1); y++) {
				for (int z = part(z0); z <= part(z1); z++) {
					if (inside.test((x + 0.5) * GRAIN, (y + 0.5) * GRAIN, (z + 0.5) * GRAIN)) {
						this.cells.merge(BlockPos.asLong(x >> 2, y >> 2, z >> 2), 1L << ((y & 3) << 4 | (z & 3) << 2 | x & 3), (a, b) -> a | b);
					}
				}
			}
		}

		return this;
	}

	private static int part(double v) {
		return (int) Math.floor(v / GRAIN);
	}

	/** Makes it solid where nothing else is. */
	public void into(Canvas c) {
		this.cells.forEach((cell, parts) -> {
			int x = BlockPos.getX(cell);
			int y = BlockPos.getY(cell);
			int z = BlockPos.getZ(cell);
			AABB low = box(parts & 0xFFFFFFFFL, x, y, z);
			AABB high = box(parts & 0xFFFFFFFF00000000L, x, y, z);

			// (Under water as well, and the water stays.)
			if (c.get(x, y, z).is(Blocks.WATER)) {
				c.set(x, y, z, OsmaraBlocks.ANCHOR_WET);
			}

			if (low != null && high != null && low.minX == high.minX && low.maxX == high.maxX && low.minZ == high.minZ && low.maxZ == high.maxZ && low.maxY == high.minY) {
				c.solid(low.minmax(high));
				return;
			}

			if (low != null) {
				c.solid(low);
			}

			if (high != null) {
				c.solid(high);
			}
		});
	}

	/** The box round some parts of a cell. */
	private static @Nullable AABB box(long parts, int x, int y, int z) {
		if (parts == 0) {
			return null;
		}

		int[] low = {4, 4, 4};
		int[] high = {0, 0, 0};

		for (int i = 0; i < 64; i++) {
			if ((parts >> i & 1) != 0) {
				int[] at = {i & 3, i >> 4, i >> 2 & 3};

				for (int k = 0; k < 3; k++) {
					low[k] = Math.min(low[k], at[k]);
					high[k] = Math.max(high[k], at[k] + 1);
				}
			}
		}

		return new AABB(x + low[0] * GRAIN, y + low[1] * GRAIN, z + low[2] * GRAIN, x + high[0] * GRAIN, y + high[1] * GRAIN, z + high[2] * GRAIN);
	}
}
