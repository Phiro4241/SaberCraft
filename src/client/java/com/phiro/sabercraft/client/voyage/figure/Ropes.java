package com.phiro.sabercraft.client.voyage.figure;

import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Actor;

/**
 * Phase 34: the rope somebody pulls at: from the wheel or the bell it hangs on (a mark {@code rope.*} of the map before the one
 * who pulls, or the point the story names: {@link Actor#pulls}) through both hands, wherever these are in the movement, and down
 * to what lies coiled beside the feet. Who hauls where there is no such point has a load on the floor at the rope's end. So nobody
 * pulls at nothing.
 */
final class Ropes {
	/** How far away the other end may be (blocks along the ground). */
	private static final double FAR = 14.0;
	private static final float[] AT = new float[9];
	/** What lies at the rope's end, by what one "has" while hauling: the prop, its variant, half its depth, the height the rope is tied at. */
	private static final Map<String, Load> LOADS = Map.of("sack", new Load("sacks", 1, 0.3F, 0.3F), "basket", new Load("basket", 1, 0.24F, 0.3F), "net", new Load("net_heap", 1, 0.5F, 0.22F), "bucket",
			new Load("bucket", 0, 0.16F, 0.28F));
	private static final Load CRATE = new Load("crate_small", 1, 0.23F, 0.36F);
	/** How far ahead the load lies, and how far below its wheel a well's bucket hangs at first and at last. */
	private static final float AHEAD = 1.9F;
	private static final float DEEP = 2.7F;
	private static final float HIGH = 0.75F;

	private record Load(String prop, int variant, float half, float tied) {
	}

	private Ropes() {
	}

	/** Whether this act is done with a rope. */
	static boolean pulls(String act) {
		return act.equals("haul") || act.equals("hoist") || act.equals("ring") || act.equals("crank");
	}

	/** Whether somebody drags a load of their own over the floor, whatever ropes hang nearby (a bucket hangs in a well where there is one). */
	static boolean drags(String act, String held) {
		return act.equals("haul") && (held.equals("crate") || LOADS.containsKey(held) && !held.equals("bucket"));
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

	/** Where the story says the rope is tied, or null. */
	private static @Nullable Vec3 named(String held) {
		if (!held.startsWith(Actor.TIED)) {
			return null;
		}

		String[] at = held.substring(Actor.TIED.length()).split("/");
		return at.length != 3 ? null : new Vec3(Double.parseDouble(at[0]), Double.parseDouble(at[1]), Double.parseDouble(at[2]));
	}

	/** Draws it in the space of the figure (at its feet, turned its way); false: there is nothing here to pull at ("none" held: the story draws the rope). */
	static boolean draw(MeshBuilder b, Motion m, ActorView a) {
		if (m.held.equals("none")) {
			return false;
		}

		if (!m.act.equals(m.roped) || !m.held.equals(m.ropeHeld) || Math.abs(a.x - m.ropeX) + Math.abs(a.z - m.ropeZ) > 0.5) {
			m.roped = m.act;
			m.ropeHeld = m.held;
			m.ropeX = a.x;
			m.ropeZ = a.z;
			m.rope = named(m.held);
			m.ropeWell = false;

			// (Only the planet has marks: its corner is every so many blocks; the preview has none.)
			BlockPos corner = ActorScene.origin();

			if (m.rope == null && (corner.equals(BlockPos.ZERO) || corner.getZ() == Osmara.SPACING && Math.floorMod(corner.getX(), Osmara.SPACING) == 0)) {
				OsmaraMap.Mark end = drags(m.act, m.held) ? null : end(a.x, a.y, a.z, a.yaw);
				m.rope = end == null ? null : end.at();
				m.ropeWell = end != null && end.name().endsWith(".well");
			}
		}

		float scale = a.def.scale();
		float x = 0.0F;
		float y;
		float z;

		if (m.rope != null) {
			Vec3 to = m.rope.subtract(a.x, a.y, a.z).scale(1.0 / scale);
			float turn = -a.yaw * Mth.DEG_TO_RAD;
			x = (float) (to.x * Mth.cos(turn) - to.z * Mth.sin(turn));
			y = (float) to.y;
			z = (float) (to.x * Mth.sin(turn) + to.z * Mth.cos(turn));

			if (m.ropeWell) {
				bucket(b, m, x, y, z + 0.27F / scale);
			}
		} else if (m.act.equals("crank")) {
			y = 0.0F;
			z = 0.0F;
		} else if (m.act.equals("haul")) {
			Load load = LOADS.getOrDefault(m.held, CRATE);
			PropModels.Model model = PropModels.of(load.prop);

			if (model == null) {
				return false;
			}

			// Heavy: with every pull its front comes up a little, then it sits down again.
			float tilt = 7.0F * Acts.pull(m);
			double turn = Math.toRadians(a.yaw);
			double floor = Figures.floor(a.x - Math.sin(turn) * AHEAD * scale, a.y, a.z + Math.cos(turn) * AHEAD * scale, 0.7, 1.1, m.at);
			y = Double.isNaN(floor) ? 0.0F : (float) (floor - a.y) / scale;
			b.push().translate(0.0, y, AHEAD + load.half).rotateX(tilt).translate(0.0, 0.0, -load.half);
			model.draw(b, load.variant);
			b.pop();
			y += load.tied + 2.0F * load.half * Mth.sin(tilt * Mth.DEG_TO_RAD);
			z = AHEAD - load.half;
		} else {
			return false;
		}

		if (m.act.equals("crank")) {
			winch(b, m, x, y, z);
			return true;
		}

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

	/** The bucket of a well under its wheel: up a piece with every pull, and down again when it has been emptied. */
	private static void bucket(MeshBuilder b, Motion m, float x, float y, float z) {
		float rounds = m.t * m.b.tempo / Acts.HAUL + m.own * 7.0F;
		int nth = Math.floorMod(Mth.floor(rounds), 8);
		float up = nth == 7 ? 1.0F - Motion.smooth(Mth.clamp((rounds - Mth.floor(rounds)) * 1.2F, 0.0F, 1.0F)) : Math.min(1.0F, (nth + Acts.pull(m) * (Mth.frac(rounds) < 0.3F ? 0.0F : 1.0F)) / 6.0F);
		float hangs = Mth.lerp(up, DEEP, HIGH);
		b.layer(MeshBuilder.Layer.SOLID).worldLight().white().anim(0).fit(PeopleTiles.ROPE).colour(0xC2A468);
		b.pipe(0.022F, 5, x, y, z, x, y - hangs + 0.3F, z);
		b.white();
		PropModels.Model model = PropModels.of("bucket");

		if (model != null) {
			b.push().translate(x, y - hangs, z);
			model.draw(b, 0);
			b.pop();
			b.white();
		}
	}

	/** The winch somebody cranks: a post with a drum, a crank on either side that turns with the hands, its rope up to the wheel (0, 0, 0: none). */
	private static void winch(MeshBuilder b, Motion m, float x, float y, float z) {
		float y0 = Acts.CRANK_Y;
		float z0 = Acts.CRANK_Z;
		float turned = Acts.cranked(m);
		b.layer(MeshBuilder.Layer.SOLID).worldLight().white().anim(0).fit(PeopleTiles.METAL).colour(0x5E686C);
		b.box(-0.24F, 0.0F, z0 - 0.2F, 0.24F, 0.06F, z0 + 0.2F).box(-0.17F, 0.06F, z0 - 0.05F, -0.12F, y0 + 0.05F, z0 + 0.05F).box(0.12F, 0.06F, z0 - 0.05F, 0.17F, y0 + 0.05F, z0 + 0.05F);
		b.pipe(0.022F, 6, -0.2F, y0, z0, 0.2F, y0, z0);

		for (int side = -1; side <= 1; side += 2) {
			// (Seen from ahead the right hand is on the side of -x.)
			float a = side < 0 ? turned : turned + Mth.PI;
			float y1 = y0 + Mth.cos(a) * Acts.CRANK_R;
			float z1 = z0 + Mth.sin(a) * Acts.CRANK_R;
			b.colour(0x5E686C).pipe(0.02F, 5, side * 0.2F, y0, z0, side * 0.2F, y1, z1);
			b.colour(0x8A5A34).pipe(0.024F, 6, side * 0.2F, y1, z1, side * 0.33F, y1, z1);
		}

		b.fit(PeopleTiles.ROPE).colour(0xC2A468).pipe(0.085F, 10, -0.11F, y0, z0, 0.11F, y0, z0);

		if (y > 0.0F) {
			b.pipe(0.02F, 5, 0.0F, y0 + 0.03F, z0 + 0.08F, x, y, z);
		}

		b.white();
	}

	/** The barrow somebody pushes or stands at who has a "cart": before them, its handles to their hands. */
	static void cart(MeshBuilder b) {
		PropModels.Model model = PropModels.of("handcart");

		if (model != null) {
			b.push().translate(0.0, 0.0, AHEAD).rotateY(180.0F);
			model.draw(b, 1);
			b.pop();
			b.white();
		}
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
