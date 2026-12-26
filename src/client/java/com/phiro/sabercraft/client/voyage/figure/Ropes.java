package com.phiro.sabercraft.client.voyage.figure;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: the rope somebody pulls at: from the wheel, the bell or the load it hangs on (a mark {@code rope.*} of the map before
 * the one who pulls) through both hands, wherever these are in the movement, and down to what lies coiled beside the feet.
 */
final class Ropes {
	/** How far away the other end may be (blocks along the ground). */
	private static final double FAR = 14.0;
	private static final float[] AT = new float[9];

	private Ropes() {
	}

	/** Whether this act is done with a rope. */
	static boolean pulls(String act) {
		return act.equals("haul") || act.equals("hoist") || act.equals("ring");
	}

	/** The other end of the rope for somebody who stands there and looks that way (relative to the planet's corner), or null: there is none. */
	static OsmaraMap.Mark end(double x, double y, double z, float yaw) {
		List<OsmaraMap.Mark> marks = OsmaraMap.get().marks("rope.");
		OsmaraMap.Mark best = null;
		double nearest = FAR;

		for (OsmaraMap.Mark mark : marks) {
			double dx = mark.x() - x;
			double dz = mark.z() - z;
			double far = Math.hypot(dx, dz);

			if (far >= nearest || mark.y() < y - 6.0 || mark.y() > y + 24.0) {
				continue;
			}

			// (Right overhead it does not matter which way one looks.)
			double turned = Mth.wrapDegrees(Math.toDegrees(Math.atan2(-dx, dz)) - yaw);

			if (far < 0.8 || Math.abs(turned) < 70.0) {
				nearest = far;
				best = mark;
			}
		}

		return best;
	}

	/** Draws it in the space of the figure (at its feet, turned its way); false: there is nothing here to pull at. */
	static boolean draw(MeshBuilder b, Motion m, ActorView a) {
		// (Only the planet has marks: its corner is every so many blocks; the preview has none.)
		BlockPos corner = ActorScene.origin();

		if (!corner.equals(BlockPos.ZERO) && (corner.getZ() != Osmara.SPACING || Math.floorMod(corner.getX(), Osmara.SPACING) != 0)) {
			return false;
		}

		if (!m.act.equals(m.roped) || Math.abs(a.x - m.ropeX) + Math.abs(a.z - m.ropeZ) > 0.5) {
			OsmaraMap.Mark end = end(a.x, a.y, a.z, a.yaw);
			m.roped = m.act;
			m.ropeX = a.x;
			m.ropeZ = a.z;
			m.rope = end == null ? null : end.at();
		}

		if (m.rope == null) {
			return false;
		}

		float scale = a.def.scale();
		Vec3 to = m.rope.subtract(a.x, a.y, a.z).scale(1.0 / scale);
		float turn = -a.yaw * Mth.DEG_TO_RAD;
		float x = (float) (to.x * Mth.cos(turn) - to.z * Mth.sin(turn));
		float y = (float) to.y;
		float z = (float) (to.x * Mth.sin(turn) + to.z * Mth.cos(turn));
		hand(m, Rig.PALM_R, 0);
		hand(m, Rig.PALM_L, 3);
		// The hand nearer to the other end comes first.
		int first = along(0, x, y, z) >= along(3, x, y, z) ? 0 : 3;
		int second = 3 - first;
		b.layer(MeshBuilder.Layer.SOLID).worldLight().white().anim(0).fit(PeopleTiles.ROPE).colour(0xC2A468);
		// Taut while it is pulled, a little slack between two pulls.
		float far = Mth.sqrt(x * x + y * y + z * z);
		float sag = far * 0.012F;
		b.pipe(0.022F, 5, x, y, z, Mth.lerp(0.5F, x, AT[first]), Mth.lerp(0.5F, y, AT[first + 1]) - sag, Mth.lerp(0.5F, z, AT[first + 2]), AT[first], AT[first + 1], AT[first + 2], AT[second],
				AT[second + 1], AT[second + 2]);
		// Its end: past the hip to the floor, a few turns of it lie there.
		float side = AT[second] < 0.0F ? -0.34F : 0.34F;
		b.pipe(0.022F, 5, AT[second], AT[second + 1], AT[second + 2], side * 0.8F, AT[second + 1] * 0.55F, 0.10F, side, 0.25F, -0.12F, side * 1.2F, 0.03F, -0.3F);

		for (int ring = 0; ring < 3; ring++) {
			float r = 0.24F - ring * 0.03F;
			float[] way = new float[13 * 3];

			for (int i = 0; i <= 12; i++) {
				way[i * 3] = side * 1.2F + Mth.cos(i * Mth.TWO_PI / 12) * r;
				way[i * 3 + 1] = 0.022F + ring * 0.04F;
				way[i * 3 + 2] = -0.5F + Mth.sin(i * Mth.TWO_PI / 12) * r;
			}

			b.pipe(0.022F, 4, way);
		}

		b.white();
		return true;
	}

	private static float along(int o, float x, float y, float z) {
		return AT[o] * x + AT[o + 1] * y + AT[o + 2] * z;
	}

	private static void hand(Motion m, int bone, int to) {
		int o = bone * Rig.N;

		for (int i = 0; i < 3; i++) {
			AT[to + i] = m.rig.m[o + 9 + i];
		}
	}
}
