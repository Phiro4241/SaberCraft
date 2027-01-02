package com.phiro.sabercraft.planet.area.ribs;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Canvas;

/**
 * Phase 34: single bones of any size for whoever builds with them, and the numbers shared with their models: the young one's back, the planks along the great
 * back.
 */
public final class Bones {
	/** Blocks. */
	public static final double[] LENGTHS = {0.9, 1.4, 2.0, 2.8, 3.8, 5.0, 6.2, 7.4};
	/** Half the thickness. */
	public static final double[] THICK = {0.07, 0.12, 0.20, 0.34};
	/** Degrees up from lying; 0 lies on the ground (its middle at the foot), the others start at the foot and rise to +z, the last hangs down. */
	public static final double[] PITCH = {0, 20, 35, 50, 65, 78, 90, -90};

	private Bones() {
	}

	/** The variant of {@code ribs_bone}. */
	public static int code(int length, int pitch, int thick, int seed) {
		return length | pitch << 3 | thick << 6 | (seed & 1023) << 8;
	}

	/** A bone, solid where it is thick enough to bump into. {@code length, pitch, thick}: numbers of the lists above. */
	public static void put(Canvas c, double x, double y, double z, double yaw, int length, int pitch, int thick, int seed) {
		if (!c.prop("ribs_bone", x, y, z, (float) yaw, code(length, pitch, thick, seed))) {
			return;
		}

		double r = THICK[thick];

		if (thick < 1 || pitch == 7) {
			return;
		}

		double l = LENGTHS[length];
		double a = Math.toRadians(yaw);
		double p = Math.toRadians(PITCH[pitch]);
		double from = pitch == 0 ? -l / 2 : 0.0;

		for (double t = 0.1; t < l; t += 0.35) {
			double px = x - Math.sin(a) * Math.cos(p) * (from + t);
			double pz = z + Math.cos(a) * Math.cos(p) * (from + t);
			double py = y + Math.sin(p) * t + (pitch == 0 ? r * 0.7 : -0.15);
			c.solid(new AABB(px - r * 0.8, py - r, pz - r * 0.8, px + r * 0.8, py + r * 0.9, pz + r * 0.8));
		}
	}

	// --- The young one -----------------------------------------------------------------------------------------

	/** Its back: u from 0 (nape) to 1 (tail): x, height, z round the prop's foot. */
	public static double[] calf(double u) {
		double a = Math.toRadians(-168.0 + 205.0 * u);
		double r = 3.5 - 0.9 * u;
		double high = 0.95 * Math.sin(Math.PI * Math.min(1.0, 0.16 + u * 1.05)) + 0.22;
		return new double[] {Math.cos(a) * r, Math.max(0.12, high), -Math.sin(a) * r * 0.86};
	}

	// --- The way up --------------------------------------------------------------------------------------------

	/** The planks lie so far to the right of the blades (looking to the tail), so wide. */
	public static final double WALK_SIDE = -1.25;
	public static final double WALK_WIDE = 1.7;
	/** Pieces of the way, each a prop. */
	public static final double WALK_STEP = 2.0;
	/** Where the lookout is, along the back. */
	public static final double TOP = 43.5;

	/** How high one walks over the middle of the back at a place. */
	public static double walkHeight(double along) {
		Vec3 at = Leviathan.spine(along);
		return at.y + Leviathan.body(along) * 0.86 + 0.24;
	}

	/** A point on the planks' top. */
	public static Vec3 walk(double along, double side) {
		Vec3 at = Leviathan.spine(along).add(Leviathan.right(along).scale(side));
		return new Vec3(at.x, walkHeight(along), at.z);
	}

	/** Where the way leaves the ground (blocks from the nape). */
	public static double walkEnd() {
		double a = Leviathan.length();

		while (walkHeight(a) < Leviathan.FLOOR + 0.35 && a > 0.0) {
			a -= 0.1;
		}

		return a;
	}

	public static int walkPieces() {
		return (int) Math.floor((walkEnd() - TOP - 2.0) / WALK_STEP);
	}

	public static double walkFrom(int piece) {
		return TOP + 2.0 + piece * WALK_STEP;
	}

	public static Vec3 walkFoot(int piece) {
		Vec3 at = walk(walkFrom(piece) + WALK_STEP / 2, WALK_SIDE - Math.signum(WALK_SIDE) * -1.6);
		return new Vec3(Math.floor(at.x) + 0.5, Math.max(Leviathan.FLOOR, Math.floor(at.y - 1.2)), Math.floor(at.z) + 0.5);
	}

	/** Solid under the planks: every cell under them as high as the way there, free above. */
	static void walk(Canvas c) {
		Map<Long, double[]> cells = new HashMap<>();

		for (double a = TOP + 0.5; a < walkEnd() + 0.6; a += 0.1) {
			Vec3 mid = walk(a, WALK_SIDE);

			for (int x = (int) Math.floor(mid.x - 1.6); x <= mid.x + 1.6; x++) {
				for (int z = (int) Math.floor(mid.z - 1.6); z <= mid.z + 1.6; z++) {
					double d = Math.hypot(x + 0.5 - mid.x, z + 0.5 - mid.z);
					long key = (long) x << 32 | z & 0xFFFFFFFFL;
					double[] best = cells.get(key);

					if (d < WALK_WIDE / 2 + 0.35 && (best == null || d < best[0])) {
						cells.put(key, new double[] {d, mid.y, x, z});
					}
				}
			}
		}

		for (double[] cell : cells.values()) {
			int x = (int) cell[2];
			int z = (int) cell[3];
			double y = cell[1];

			for (int k = (int) Math.floor(y - 0.31); k <= y + 2.5; k++) {
				if (c.get(x, k, z).is(Blocks.BARRIER)) {
					c.air(x, k, z);
				}
			}

			c.solid(new AABB(x, y - 0.3, z, x + 1, y, z + 1));
		}

		for (int i = 0; i < walkPieces(); i++) {
			Vec3 foot = walkFoot(i);
			c.prop("ribs_walk", foot.x, foot.y, foot.z, 0, i);
		}
	}
}
