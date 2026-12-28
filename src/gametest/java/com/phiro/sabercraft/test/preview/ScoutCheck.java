package com.phiro.sabercraft.test.preview;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.quest.m4.Scout;
import com.phiro.sabercraft.voyage.quest.m4.Watch;

/**
 * Whether what the player shall find with the field glass can be seen from there at all: of every
 * thing the share of its boxes that nothing hides, how large that is, with the bare eye and in the glass,
 * and where to turn. A thing nobody can make out is a fault.
 */
final class ScoutCheck {
	/** A thing has to show so much of itself (degrees across, as a square of the same size), or have people standing in the open in it. */
	private static final double SIZE = 2.2;
	private static final double STEP = 0.2;

	private ScoutCheck() {
	}

	static int run() {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		int bad = 0;
		Vec3 eye = Watch.PLACE.at().add(0.0, 1.62, 0.0);
		System.out.printf(Locale.ROOT, "from %s%n", eye);

		for (Scout.Thing thing : Scout.THINGS) {
			for (AABB box : thing.boxes()) {
				double[] seen = seen(map, eye, box);
				boolean small = seen[0] < SIZE && box == thing.boxes().getFirst();
				bad += small ? 1 : 0;
				Vec3 to = box.getCenter().subtract(eye);
				System.out.printf(Locale.ROOT, "%-8s %s yaw %6.1f pitch %5.1f far %5.1f: %4.1f degrees across, %3.0f%% of it to be seen; in the glass %3.0f%% of the picture's height%s%n", thing.id(), thing.way() ? "way " : "weak",
						-Math.toDegrees(Math.atan2(to.x, to.z)), Math.toDegrees(-Math.asin(to.y / to.length())), to.length(), seen[0], seen[1] * 100.0, seen[0] / (70.0 * 0.27) * 100.0, small ? "  TOO SMALL" : "");
			}
		}

		System.out.println(bad == 0 ? "scout: everything can be made out" : "scout: " + bad + " faults");
		return bad;
	}

	/** Where somebody on that floor could be seen from up there: tenths of him, a cell each. */
	static void floor(int y, int x0, int z0, int x1, int z1) {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		Vec3 eye = Watch.PLACE.at().add(0.0, 1.62, 0.0);

		for (int z = z0; z <= z1; z++) {
			StringBuilder line = new StringBuilder(String.format(Locale.ROOT, "z %3d  ", z));

			for (int x = x0; x <= x1; x++) {
				BlockState in = map.at(x, y, z);
				boolean room = !in.blocksMotion() && !map.at(x, y + 1, z).blocksMotion() && map.at(x, y - 1, z).blocksMotion();
				int free = 0;

				for (double up = 0.1; up < 1.9 && room; up += 0.2) {
					Vec3 to = new Vec3(x + 0.5, y + up, z + 0.5).subtract(eye);
					free += hit(map, eye, to.normalize()) > to.length() - 0.5 ? 1 : 0;
				}

				line.append(!room ? "." : free >= 9 ? "#" : Integer.toString(free));
			}

			System.out.println(line);
		}
	}

	/** How large what is seen of a box is (degrees), and which share of what it would cover that is. */
	private static double[] seen(OsmaraMap map, Vec3 eye, AABB box) {
		Vec3 to = box.getCenter().subtract(eye).normalize();
		Vec3 right = to.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
		Vec3 up = right.cross(to);
		int in = 0;
		int free = 0;

		for (double a = -30.0; a <= 30.0; a += STEP) {
			for (double b = -30.0; b <= 30.0; b += STEP) {
				Vec3 view = to.add(right.scale(Math.tan(Math.toRadians(a)))).add(up.scale(Math.tan(Math.toRadians(b)))).normalize();
				Vec3 end = eye.add(view.scale(160.0));
				Vec3 first = box.clip(eye, end).orElse(null);

				if (first == null) {
					continue;
				}

				in++;
				double hit = hit(map, eye, view);
				// (Something stands in the box, and nothing before it.)
				free += box.inflate(0.05).contains(eye.add(view.scale(hit + 0.02))) ? 1 : 0;
			}
		}

		return new double[] {Math.sqrt(free) * STEP, in == 0 ? 0.0 : free / (double) in};
	}

	/** How far a view goes until it meets a block or a thing. */
	private static double hit(OsmaraMap map, Vec3 eye, Vec3 view) {
		BlockPos last = null;

		for (double far = 0.0; far < 160.0; far += 0.1) {
			Vec3 at = eye.add(view.scale(far));
			BlockPos cell = new BlockPos(Mth.floor(at.x), Mth.floor(at.y), Mth.floor(at.z));

			if (cell.equals(last)) {
				continue;
			}

			last = cell;
			BlockState state = map.at(cell.getX(), cell.getY(), cell.getZ());
			VoxelShape shape = state.isAir() ? null : state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
			VoxelShape thing = map.shape(cell.getX(), cell.getY(), cell.getZ(), Set.of());

			for (VoxelShape one : new VoxelShape[] {shape, thing}) {
				if (one != null && !one.isEmpty()) {
					var met = one.clip(eye, eye.add(view.scale(200.0)), cell);

					if (met != null) {
						return met.getLocation().distanceTo(eye);
					}
				}
			}
		}

		return 160.0;
	}
}
