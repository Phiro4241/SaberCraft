package com.phiro.sabercraft.voyage.folk;

import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: which places of people's days have lost what bore them to a change of the world: the
 * boards of a jetty after a fire, the chair that stood on them. Nobody goes there as long as it is so.
 */
public final class Ground {
	/** How much lower the floor may lie then, and what one sits on. */
	private static final double FLOOR = 0.6;
	private static final double SEAT = 0.25;

	private Ground() {
	}

	/** Whether what is there at other times is missing while these changes of the world are shown. */
	public static boolean gone(Set<String> shown, Place place) {
		if (shown.isEmpty() || !Where.PLANET.equals(place.where().place()) || !touched(shown, place.at())) {
			return false;
		}

		double before = top(Set.of(), place.at());
		double now = top(shown, place.at());
		return !Double.isNaN(before) && (Double.isNaN(now) || now < before - (place.kind() == Place.Kind.STAND ? FLOOR : SEAT));
	}

	/** Whether any of them changes something under one's feet there. */
	private static boolean touched(Set<String> shown, Vec3 at) {
		OsmaraMap map = OsmaraMap.get();
		int x = Mth.floor(at.x);
		int z = Mth.floor(at.z);

		for (int y = Mth.floor(at.y + 0.05); y > at.y - 2.0; y--) {
			if (map.shape(x, y, z, shown) != map.shape(x, y, z)) {
				return true;
			}

			for (String name : shown) {
				if (map.overlaid(name, x, y, z) != null) {
					return true;
				}
			}
		}

		return false;
	}

	/** How high what bears one there is, or NaN: nothing within a step below. */
	private static double top(Set<String> shown, Vec3 at) {
		OsmaraMap map = OsmaraMap.get();
		int x = Mth.floor(at.x);
		int z = Mth.floor(at.z);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		for (int y = Mth.floor(at.y + 0.05); y > at.y - 2.0; y--) {
			BlockState state = map.at(x, y, z);

			for (String name : shown) {
				BlockState other = map.overlaid(name, x, y, z);
				state = other == null ? state : other;
			}

			VoxelShape shape = Ways.solid(map, shown, state, x, y, z, pos);

			if (!shape.isEmpty()) {
				double top = y + shape.max(net.minecraft.core.Direction.Axis.Y);
				return top < at.y - 1.0 ? Double.NaN : top;
			}
		}

		return Double.NaN;
	}
}
