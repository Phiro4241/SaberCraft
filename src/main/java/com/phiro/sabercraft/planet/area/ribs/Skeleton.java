package com.phiro.sabercraft.planet.area.ribs;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: the great skeleton: what one bumps into in cells, what one sees as smooth bones ({@link Leviathan} says where, the client draws them). */
final class Skeleton {
	private Skeleton() {
	}

	static void build(Canvas c) {
		spine(c);
		ribs(c);
	}

	private static void spine(Canvas c) {
		for (int i = 0; i < Leviathan.vertebrae(); i++) {
			Vec3 foot = Leviathan.vertebraFoot(i);
			c.prop("ribs_vertebra", foot.x, foot.y, foot.z, 0, i);
		}

		for (double a = 0.0; a < Leviathan.length(); a += 0.4) {
			Vec3 at = Leviathan.spine(a);
			solid(c, at.add(0.0, -0.25, 0.0), Leviathan.body(a) * 0.92);
		}
	}

	private static void ribs(Canvas c) {
		for (int rib = 0; rib < Leviathan.RIBS; rib++) {
			for (int side = -1; side <= 1; side += 2) {
				double whole = Leviathan.whole(rib, side);

				for (int piece = 0; piece < Leviathan.RIB_PIECES; piece++) {
					if (piece / (double) Leviathan.RIB_PIECES >= whole) {
						continue;
					}

					Vec3 foot = Leviathan.ribFoot(rib, side, piece);
					c.prop("ribs_rib", foot.x, foot.y, foot.z, 0, (rib * 2 + (side > 0 ? 1 : 0)) * Leviathan.RIB_PIECES + piece);
				}

				for (double t = 0.0; t <= whole; t += 0.008) {
					solid(c, Leviathan.rib(rib, side, t), Leviathan.ribThick(rib, t) * 0.92);
				}
			}
		}
	}

	/** Bone in the air: nothing to see (the client draws it), but solid. */
	static void solid(Canvas c, Vec3 at, double radius) {
		int r = (int) Math.ceil(radius);
		int x0 = (int) Math.floor(at.x);
		int y0 = (int) Math.floor(at.y);
		int z0 = (int) Math.floor(at.z);

		for (int x = x0 - r; x <= x0 + r; x++) {
			for (int y = y0 - r; y <= y0 + r; y++) {
				for (int z = z0 - r; z <= z0 + r; z++) {
					double d = Math.sqrt(at.distanceToSqr(x + 0.5, y + 0.5, z + 0.5));

					if (d < Math.max(radius, 0.72) && c.isAir(x, y, z)) {
						c.set(x, y, z, Blocks.BARRIER);
					}
				}
			}
		}
	}
}
