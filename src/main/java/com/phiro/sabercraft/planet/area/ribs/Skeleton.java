package com.phiro.sabercraft.planet.area.ribs;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Cast;

/** Phase 34: the great skeleton: what one bumps into in cells, what one sees as smooth bones ({@link Leviathan} says where, the client draws them). */
final class Skeleton {
	private Skeleton() {
	}

	static void build(Canvas c) {
		// (Bone in the air: nothing to see, the client draws it, but solid.)
		Cast bone = new Cast();
		spine(c, bone);
		ribs(c, bone);
		bone.into(c);
	}

	private static void spine(Canvas c, Cast bone) {
		for (int i = 0; i < Leviathan.vertebrae(); i++) {
			Vec3 foot = Leviathan.vertebraFoot(i);
			c.prop("ribs_vertebra", foot.x, foot.y, foot.z, 0, i);
		}

		for (double a = 0.0; a < Leviathan.length(); a += 0.4) {
			Vec3 at = Leviathan.spine(a);
			bone.ball(at.add(0.0, -0.25, 0.0), Math.max(0.4, Leviathan.body(a) * 0.85));
		}
	}

	private static void ribs(Canvas c, Cast bone) {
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
					bone.ball(Leviathan.rib(rib, side, t), Math.max(0.35, Leviathan.ribThick(rib, t) * 0.95));
				}
			}
		}
	}
}
