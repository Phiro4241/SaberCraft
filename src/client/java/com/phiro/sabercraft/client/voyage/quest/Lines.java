package com.phiro.sabercraft.client.voyage.quest;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.figure.Figures;
import com.phiro.sabercraft.client.voyage.vehicle.RideClient;

/**
 * Phase 34: one rope through any number of hands and rings, {@code line:[<length>~]<end>><end>[><end>...]}.
 *
 * <p>An end is {@code hands} (the player's own), {@code ride} (the bow of their boat), {@code #x/y/z} (a place),
 * the key of an actor (its middle), {@code key^r} or {@code key^l} (its right or left hand, wherever that is now;
 * {@code ^b}: both, the higher one first) or
 * {@code key@left/up/ahead} (a point fastened to it, that turns and tips with it: a ring at a bow). With a length each
 * piece between two ends is that long and hangs as low as what is left over lets it; without one the actor's progress
 * says how taut it is (0 slack, 1 as taut as it gets).
 */
final class Lines {
	private static final float THICK = 0.035F;
	private static final int ROUND = 6;
	/** One picture of the strands is so long (blocks). */
	private static final float STRAND = 0.7F;

	private Lines() {
	}

	static void draw(MeshBuilder b, ActorView a) {
		int first = a.variant.indexOf('~');
		double length = first < 0 ? 0.0 : Double.parseDouble(a.variant.substring(0, first));
		String[] names = a.variant.substring(first + 1).split(">");
		List<Vec3> ends = new ArrayList<>(names.length);
		List<String> known = new ArrayList<>(names.length);

		for (String name : names) {
			if (name.endsWith("^b")) {
				// Both hands on a rope that comes from above: the higher one first.
				ActorView one = ActorScene.actor(name.substring(0, name.length() - 2));

				if (one != null) {
					Vec3 right = Figures.palm(one, -1);
					Vec3 left = Figures.palm(one, 1);
					ends.add((right.y > left.y ? right : left).subtract(a.x, a.y, a.z));
					ends.add((right.y > left.y ? left : right).subtract(a.x, a.y, a.z));
					known.add(name);
					known.add(name);
				}

				continue;
			}

			Vec3 at = end(name);

			// (Somebody who has gone: the rope goes on from the one before to the next.)
			if (at != null) {
				ends.add(at.subtract(a.x, a.y, a.z));
				known.add(name);
			}
		}

		if (ends.size() < 2) {
			return;
		}

		float tight = Mth.clamp(a.progress(), 0.0F, 1.0F);
		float thick = length > 0.0 && length < 3.0 ? THICK * 0.62F : THICK;
		List<Vec3> points = new ArrayList<>();

		for (int i = 0; i + 1 < ends.size(); i++) {
			Vec3 from = ends.get(i);
			Vec3 to = ends.get(i + 1);
			double far = from.distanceTo(to);
			double sag = length > 0.0 ? Math.min(length * 0.34, Math.sqrt(0.375 * length * Math.max(0.0, length - far))) : (1.0 - tight) * (1.0 - tight) * far * 0.28;
			// (Close to breaking it trembles.)
			double shiver = length <= 0.0 && tight > 0.82F ? (tight - 0.82) * 0.22 * Math.sin(a.time * 44.0) : 0.0;
			int pieces = Mth.clamp((int) Math.ceil(far * 1.6), 8, 18);

			for (int k = i == 0 ? 0 : 1; k <= pieces; k++) {
				double t = k / (double) pieces;
				double hang = 4.0 * t * (1.0 - t);
				points.add(new Vec3(Mth.lerp(t, from.x, to.x), Mth.lerp(t, from.y, to.y) - hang * sag + hang * shiver * (k % 2 == 0 ? 1.0 : -1.0), Mth.lerp(t, from.z, to.z)));
			}
		}

		float strain = length > 0.0 ? 0.0F : Math.max(0.0F, tight - 0.8F) / 0.2F;
		int colour = 0xFF000000 | (int) Mth.lerp(strain, 0xD8, 0xF0) << 16 | (int) Mth.lerp(strain, 0xC8, 0x86) << 8 | (int) Mth.lerp(strain, 0xA0, 0x58);
		b.push().rotateY(a.yaw);
		b.layer(MeshBuilder.Layer.SOLID).worldLight().colour(colour).fit(CommonTiles.ROPE);
		tube(b, points, thick);

		for (int i = 0; i < ends.size(); i++) {
			if (known.get(i).indexOf('@') >= 0 || known.get(i).startsWith("#")) {
				hitch(b, ends.get(i), thick);
			}
		}

		b.white();
		b.pop();
	}

	/** One tube without a seam along all points. */
	private static void tube(MeshBuilder b, List<Vec3> points, float thick) {
		int n = points.size();
		Vector3f[][] rings = new Vector3f[n][ROUND];
		Vector3f[] mid = new Vector3f[n];

		for (int i = 0; i < n; i++) {
			Vec3 way = points.get(Math.min(n - 1, i + 1)).subtract(points.get(Math.max(0, i - 1)));
			way = way.lengthSqr() < 1.0E-10 ? new Vec3(1.0, 0.0, 0.0) : way.normalize();
			Vec3 side = way.cross(Math.abs(way.y) > 0.96 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0)).normalize();
			Vec3 up = side.cross(way);
			Vec3 at = points.get(i);
			mid[i] = at.toVector3f();

			for (int k = 0; k < ROUND; k++) {
				double w = k * Mth.TWO_PI / ROUND;
				rings[i][k] = at.add(side.scale(Math.cos(w) * thick)).add(up.scale(Math.sin(w) * thick)).toVector3f();
			}
		}

		float along = 0.0F;

		for (int i = 0; i + 1 < n; i++) {
			float far = mid[i].distance(mid[i + 1]) / STRAND;
			float v0 = Mth.frac(along);
			float v1 = Math.min(1.0F, v0 + far);

			for (int k = 0; k < ROUND; k++) {
				int next = (k + 1) % ROUND;
				Vector3f out = new Vector3f(rings[i][k]).add(rings[i][next]).mul(0.5F).sub(mid[i]);
				b.quad(rings[i][k], rings[i][next], rings[i + 1][next], rings[i + 1][k], k / (float) ROUND, v0, (k + 1) / (float) ROUND, v1, out);
			}

			along += far;
		}
	}

	/** A few turns where it is made fast. */
	private static void hitch(MeshBuilder b, Vec3 at, float thick) {
		for (int turn = -1; turn <= 1; turn++) {
			float[] round = new float[9 * 3];

			for (int i = 0; i <= 8; i++) {
				round[i * 3] = (float) at.x + Mth.cos(i * Mth.TWO_PI / 8) * 0.075F;
				round[i * 3 + 1] = (float) at.y + turn * thick * 1.5F;
				round[i * 3 + 2] = (float) at.z + Mth.sin(i * Mth.TWO_PI / 8) * 0.075F;
			}

			b.pipe(thick * 0.8F, 5, round);
		}
	}

	private static @Nullable Vec3 end(String name) {
		if (name.equals("ride")) {
			Vec3 bow = RideClient.bow(SideModels.partial());
			return bow == null ? null : bow.subtract(Vec3.atLowerCornerOf(ActorScene.origin()));
		}

		if (name.equals("hands")) {
			// (In a droid's fists: see SideModels.arms.)
			return SideModels.fromEye(-0.02F, -0.42F, 0.95F);
		}

		if (name.startsWith("#")) {
			return point(name.substring(1));
		}

		int hand = name.indexOf('^');

		if (hand > 0) {
			ActorView a = ActorScene.actor(name.substring(0, hand));
			return a == null ? null : Figures.palm(a, name.endsWith("l") ? 1 : -1);
		}

		int fast = name.indexOf('@');

		if (fast > 0) {
			ActorView a = ActorScene.actor(name.substring(0, fast));
			return a == null ? null : on(a, point(name.substring(fast + 1)));
		}

		ActorView a = ActorScene.actor(name);
		return a == null ? null : new Vec3(a.x, a.y + a.def.height() * 0.5, a.z);
	}

	private static Vec3 point(String numbers) {
		String[] n = numbers.split("/");
		return new Vec3(Double.parseDouble(n[0]), Double.parseDouble(n[1]), Double.parseDouble(n[2]));
	}

	/** A point of an actor's own space, as {@link ActorScene} draws it. */
	private static Vec3 on(ActorView a, Vec3 at) {
		Vector3f p = at.toVector3f().mul(a.def.scale());
		p.rotateZ(a.roll * Mth.DEG_TO_RAD).rotateX(a.pitch * Mth.DEG_TO_RAD).rotateY(-a.yaw * Mth.DEG_TO_RAD);
		return new Vec3(a.x + p.x, a.y + p.y, a.z + p.z);
	}
}
