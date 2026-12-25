package com.phiro.sabercraft.voyage.quest.m3;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.area.flats.Way;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.vehicle.Course;

/**
 * Phase 34: the way of the chase from the flats to the old railway bridge: the marks {@code chase.m3.0..n} (inside the Salt Flats) and then the points outside
 * them ({@link Way#OUTSIDE}), all on the ground. {@code Vehicles.chase(s, actor, ChaseCourse.get(), then)}.
 */
public final class ChaseCourse {
	public static final String NAME = "chase.m3";

	private ChaseCourse() {
	}

	public static Course get() {
		List<Vec3> at = new ArrayList<>();

		for (int i = 0; Where.known(NAME + "." + i); i++) {
			at.add(Where.of(NAME + "." + i).at());
		}

		for (int i = 0; i + 1 < Way.OUTSIDE.length; i += 2) {
			at.add(feet(Way.OUTSIDE[i], Way.OUTSIDE[i + 1]));
		}

		List<Course.Gate> gates = new ArrayList<>();

		for (int i = 0; i < at.size(); i++) {
			Vec3 from = at.get(Math.max(0, i - 1));
			Vec3 to = at.get(Math.min(at.size() - 1, i + 1));
			gates.add(new Course.Gate(at.get(i), Where.look(from, to)));
		}

		return Course.through(NAME, gates);
	}

	/** Where the ground is: the highest solid cell near the bare land's. */
	private static Vec3 feet(double x, double z) {
		OsmaraMap map = OsmaraMap.get();
		int xx = (int) Math.floor(x);
		int zz = (int) Math.floor(z);
		int y = map.surface(xx, zz) + 4;

		while (y > 1) {
			BlockState state = map.at(xx, y, zz);

			if (!state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty()) {
				break;
			}

			y--;
		}

		return new Vec3(x, y + 1.0, z);
	}
}
