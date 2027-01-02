package com.phiro.sabercraft.client.voyage.climb;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

import com.phiro.sabercraft.mixin.client.ModelPartAccessor;

/**
 * Phase 34: elbows and knees for the game's own figure. Its limbs are one box each; here such a box is cut through at
 * the joint, the lower half is turned, and both halves keep the edge they share, so nothing gapes. The picture on the
 * limb (any skin, sleeves too) stays where it was.
 */
public final class Bent {
	/** Limbs that are bent just now, with the boxes they really have. */
	private static final List<ModelPart> PARTS = new ArrayList<>();
	private static final List<List<ModelPart.Cube>> STRAIGHT = new ArrayList<>();

	private Bent() {
	}

	/** Puts back every limb that was bent for the figure drawn last (all of them share one model). */
	public static void straighten() {
		for (int i = PARTS.size() - 1; i >= 0; i--) {
			((ModelPartAccessor) (Object) PARTS.get(i)).sabercraft$cubes(STRAIGHT.get(i));
		}

		PARTS.clear();
		STRAIGHT.clear();
	}

	/** Bends a limb until {@link #straighten}: {@code turn} is the angle of its lower half (radians, about its x axis). */
	public static void bend(ModelPart part, float joint, float turn) {
		ModelPartAccessor access = (ModelPartAccessor) (Object) part;

		if (Math.abs(turn) < 0.02F || access.sabercraft$cubes().isEmpty()) {
			return;
		}

		PARTS.add(part);
		STRAIGHT.add(access.sabercraft$cubes());
		access.sabercraft$cubes(cubes(access.sabercraft$cubes(), joint, turn));
	}

	/** The boxes of a limb, bent. */
	public static List<ModelPart.Cube> cubes(List<ModelPart.Cube> straight, float joint, float turn) {
		List<ModelPart.Cube> bent = new ArrayList<>(straight.size() * 2);

		for (ModelPart.Cube cube : straight) {
			cut(cube, joint, turn, bent);
		}

		return bent;
	}

	private static void cut(ModelPart.Cube cube, float joint, float turn, List<ModelPart.Cube> into) {
		// (A sharp bend: the outer edge would run away to a spike.)
		float slope = Mth.clamp((float) Math.tan(turn * 0.5F), -1.15F, 1.15F);
		List<ModelPart.Polygon> faces = new ArrayList<>(10);

		for (ModelPart.Polygon face : cube.polygons) {
			ModelPart.Vertex[] v = face.vertices();

			if (v.length != 4) {
				faces.add(face);
				continue;
			}

			boolean over = v[0].y() <= joint && v[1].y() <= joint && v[2].y() <= joint && v[3].y() <= joint;
			boolean under = v[0].y() >= joint && v[1].y() >= joint && v[2].y() >= joint && v[3].y() >= joint;

			if (over) {
				faces.add(face);
			} else if (under) {
				faces.add(face(turned(v[0], joint, turn), turned(v[1], joint, turn), turned(v[2], joint, turn), turned(v[3], joint, turn), face, turn));
			} else {
				// A side: its edges run from corner 0 to 3 and from 1 to 2.
				ModelPart.Vertex a = middle(v[0], v[3], joint, slope);
				ModelPart.Vertex b = middle(v[1], v[2], joint, slope);

				if (v[0].y() < v[3].y()) {
					faces.add(face(v[0], v[1], b, a, face, 0.0F));
					faces.add(face(a, b, turned(v[2], joint, turn), turned(v[3], joint, turn), face, turn));
				} else {
					faces.add(face(a, b, v[2], v[3], face, 0.0F));
					faces.add(face(turned(v[0], joint, turn), turned(v[1], joint, turn), b, a, face, turn));
				}
			}
		}

		into.add(new Limb(cube, faces));
	}

	/**
	 * A limb that is bent: it draws its own faces. (Not left to the game's box: Sodium replaces how a box is drawn and goes by the corner of the skin the box was
	 * made with, not by its faces. There every bent limb was a straight box with the head's picture on it.)
	 */
	private static final class Limb extends ModelPart.Cube {
		private final ModelPart.Polygon[] faces;

		private Limb(ModelPart.Cube from, List<ModelPart.Polygon> faces) {
			super(0, 0, from.minX, from.minY, from.minZ, from.maxX - from.minX, from.maxY - from.minY, from.maxZ - from.minZ, 0.0F, 0.0F, 0.0F, false, 64.0F, 64.0F, java.util.EnumSet.noneOf(Direction.class));
			this.faces = faces.toArray(ModelPart.Polygon[]::new);
		}

		@Override
		public void compile(PoseStack.Pose pose, VertexConsumer builder, int light, int overlay, int colour) {
			Matrix4f matrix = pose.pose();
			Vector3f normal = new Vector3f();
			Vector3f at = new Vector3f();

			for (ModelPart.Polygon face : this.faces) {
				pose.transformNormal(face.normal(), normal);

				for (ModelPart.Vertex v : face.vertices()) {
					matrix.transformPosition(v.x() / 16.0F, v.y() / 16.0F, v.z() / 16.0F, at);
					builder.addVertex(at.x(), at.y(), at.z(), colour, v.u(), v.v(), overlay, light, normal.x(), normal.y(), normal.z());
				}
			}
		}
	}

	private static ModelPart.Vertex middle(ModelPart.Vertex a, ModelPart.Vertex b, float joint, float slope) {
		float t = (joint - a.y()) / (b.y() - a.y());
		return new ModelPart.Vertex(a.x(), joint - a.z() * slope, a.z(), Mth.lerp(t, a.u(), b.u()), Mth.lerp(t, a.v(), b.v()));
	}

	private static ModelPart.Vertex turned(ModelPart.Vertex v, float joint, float turn) {
		float cos = Mth.cos(turn);
		float sin = Mth.sin(turn);
		float y = v.y() - joint;
		return new ModelPart.Vertex(v.x(), joint + y * cos - v.z() * sin, y * sin + v.z() * cos, v.u(), v.v());
	}

	private static ModelPart.Polygon face(ModelPart.Vertex a, ModelPart.Vertex b, ModelPart.Vertex c, ModelPart.Vertex d, ModelPart.Polygon from, float turn) {
		Vector3f normal = new Vector3f(from.normal()).rotateX(turn);
		return new ModelPart.Polygon(new ModelPart.Vertex[] {a, b, c, d}, normal);
	}
}
