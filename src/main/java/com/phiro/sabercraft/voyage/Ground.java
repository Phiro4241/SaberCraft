package com.phiro.sabercraft.voyage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: how high one really stands on the open ground of the coast (map space), also where nothing is loaded yet.
 * {@link OsmaraMap#surface} knows only the bare land in whole blocks: what an area dug away, put on top or
 * smoothed with thin layers is not in it, so that people put there hover or sink.
 */
public final class Ground {
	private Ground() {
	}

	/** The height of the ground there, as feet feel it. */
	public static double at(double x, double z) {
		return at(x, z, false);
	}

	/** The height of the ground as one sees it: thin layers look an eighth higher than they feel. What lies flat on it goes there. */
	public static double seen(double x, double z) {
		return at(x, z, true);
	}

	private static double at(double x, double z, boolean seen) {
		OsmaraMap map = OsmaraMap.get();
		int cx = Mth.floor(x);
		int cz = Mth.floor(z);
		int land = map.surface(cx, cz);
		int y = land + 1;

		// (Raised by somebody: up until it is free.)
		while (y < land + 8 && !Double.isNaN(top(map, cx, y, cz))) {
			y++;
		}

		for (; y > land - 14; y--) {
			double top = top(map, cx, y, cz);

			if (!Double.isNaN(top)) {
				return y + (seen ? map.at(cx, y, cz).getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).max(Direction.Axis.Y) : top);
			}
		}

		return land + 1.0;
	}

	/** The same, as a place. */
	public static Vec3 point(double x, double z) {
		return new Vec3(x, at(x, z), z);
	}

	public static Where where(double x, double z, float yaw) {
		return Where.map(x, at(x, z), z, yaw);
	}

	private static double top(OsmaraMap map, int x, int y, int z) {
		BlockState state = map.at(x, y, z);

		if (state.isAir() || state.is(Blocks.BARRIER) || !state.getFluidState().isEmpty()) {
			return Double.NaN;
		}

		var shape = state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
		return shape.isEmpty() ? state.is(Blocks.SNOW) ? 0.0 : Double.NaN : shape.max(Direction.Axis.Y);
	}
}
