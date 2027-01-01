package com.phiro.sabercraft.client.interior;

import java.util.Arrays;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import org.jspecify.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;

/**
 * Phase 15: a list of textured quads for one layer of one cell of an interior scene (see
 * {@link InteriorScene}). Every quad keeps its four corners (plot space), their atlas UVs and colours,
 * one normal, how it is lit and how it is animated. The light of the corners that are lit by the
 * world is looked up again from time to time ({@link #relight}), so the panels are as bright as the
 * blocks around them.
 */
final class Mesh {
	/** Floats per quad: 4 x (x, y, z, u, v) and the normal. */
	static final int FLOATS = 23;
	/** Ints per quad: 4 colours, 4 lights, light mode, animation, 5 x 3 sample cells (the corners, then the middle). */
	static final int INTS = 25;

	/** How a quad gets its light. */
	static final int LIGHT_WORLD = 0;
	static final int LIGHT_FULL = 1;
	static final int LIGHT_FIXED = 2;
	/** Phase 17: a bit of the animation int: the quad is part of the rooms (dimmed with the ship's lights). */
	static final int INSIDE = 1 << 16;
	/** Phase 34: a bit of the animation int: whoever this belongs to has just been hurt (the red of the game's own creatures). */
	static final int HURT = 1 << 17;

	/** Phase 34: a bit of the animation int: its light is in its colours already ({@link InteriorBake}), whichever way it faces. */
	static final int BAKED = 1 << 18;

	private static final int RED = OverlayTexture.pack(0, OverlayTexture.RED_OVERLAY_V);

	float[] floats = new float[FLOATS * 64];
	int[] ints = new int[INTS * 64];
	int count;

	void add(float[] xyzuv, float nx, float ny, float nz, int[] colours, int lightMode, int fixedLight, int anim, int[] samples) {
		if ((this.count + 1) * FLOATS > this.floats.length) {
			this.floats = Arrays.copyOf(this.floats, this.floats.length * 2);
			this.ints = Arrays.copyOf(this.ints, this.ints.length * 2);
		}

		int f = this.count * FLOATS;
		System.arraycopy(xyzuv, 0, this.floats, f, 20);
		this.floats[f + 20] = nx;
		this.floats[f + 21] = ny;
		this.floats[f + 22] = nz;
		int i = this.count * INTS;
		System.arraycopy(colours, 0, this.ints, i, 4);
		int light = lightMode == LIGHT_FULL ? LightCoordsUtil.FULL_BRIGHT : lightMode == LIGHT_FIXED ? fixedLight : LightCoordsUtil.pack(8, 0);
		this.ints[i + 4] = light;
		this.ints[i + 5] = light;
		this.ints[i + 6] = light;
		this.ints[i + 7] = light;
		this.ints[i + 8] = lightMode;
		this.ints[i + 9] = anim;
		System.arraycopy(samples, 0, this.ints, i + 10, 15);
		this.count++;
	}

	/** Looks up the light of every world-lit corner again. */
	void relight(LightLookup lookup) {
		for (int q = 0; q < this.count; q++) {
			int i = q * INTS;

			if (this.ints[i + 8] != LIGHT_WORLD) {
				continue;
			}

			int m = i + 22;
			int middle = lookup.light(this.ints[m], this.ints[m + 1], this.ints[m + 2]);

			for (int v = 0; v < 4; v++) {
				int s = i + 10 + v * 3;
				int light = lookup.light(this.ints[s], this.ints[s + 1], this.ints[s + 2]);
				// A corner whose cell is solid (in a wall) takes the light of the middle.
				this.ints[i + 4 + v] = light < 0 ? Math.max(0, middle) : light;
			}
		}
	}

	/** The light of a cell in plot space, packed, or -1 if the cell is a solid block. */
	interface LightLookup {
		int light(int x, int y, int z);
	}

	/** Brightness of an animated quad (1 = as painted). */
	interface Animator {
		float factor(int anim, int quad);
	}

	/** Floats per quad in {@link #faces}: its middle, the way it looks (as long as its area), and how far its corners are from its middle. */
	static final int FACE = 7;

	/**
	 * Phase 34: an eye in the space of a mesh, and the way it looks.
	 *
	 * @param side 1, or -1 where the pose mirrors
	 * @param back whether backs are drawn
	 * @param least what a quad has to cover of the eye's view (the square of an angle)
	 * @param sin the sine of half the angle of its view
	 * @param cos the cosine of it
	 */
	record Sight(float x, float y, float z, float ax, float ay, float az, float side, boolean back, float least, float sin, float cos) {
		/** The eye that a pose leads to (it is at zero there). */
		static Sight of(Matrix4f pose, boolean back, MeshPainter.Look look) {
			Matrix4f home = pose.invertAffine(new Matrix4f());
			Vector3f eye = home.transformPosition(new Vector3f());
			Vector3f ahead = home.transformDirection(new Vector3f(look.ahead())).normalize();
			return new Sight(eye.x, eye.y, eye.z, ahead.x, ahead.y, ahead.z, pose.determinant3x3() < 0.0F ? -1.0F : 1.0F, back, (float) (look.pixel() * look.pixel() * SHARE),
					(float) Math.sin(look.corner()), (float) Math.cos(look.corner()));
		}

		/** Whether nobody would see the quad whose face starts at {@code o}. (One that is bent has no single way it looks, NaN: it is drawn from both sides.) */
		boolean misses(float[] faces, int o) {
			float dx = faces[o] - this.x;
			float dy = faces[o + 1] - this.y;
			float dz = faces[o + 2] - this.z;
			// Its area as it looks from there, times the distance.
			float seen = -(faces[o + 3] * dx + faces[o + 4] * dy + faces[o + 5] * dz) * this.side;
			float square = dx * dx + dy * dy + dz * dz;

			if ((this.back ? Math.abs(seen) : seen) < this.least * square * (float) Math.sqrt(square)) {
				return true;
			}

			// How far it is outside the cone of the view.
			float along = this.ax * dx + this.ay * dy + this.az * dz;
			return (float) Math.sqrt(Math.max(0.0F, square - along * along)) * this.cos - along * this.sin > faces[o + 6];
		}
	}

	/** How much of a pixel something has to cover to be drawn by {@link MeshPainter#submitSeen}. */
	private static final float SHARE = 0.04F;

	private float[] faces = new float[0];
	private int measured;

	/** Works out the faces of the quads that came since the last time. */
	private void measure() {
		if (this.measured == this.count) {
			return;
		}

		if (this.faces.length < this.count * FACE) {
			this.faces = Arrays.copyOf(this.faces, this.count * FACE);
		}

		Vector3f[] p = {new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};
		Vector3f one = new Vector3f();
		Vector3f two = new Vector3f();
		Vector3f side = new Vector3f();

		for (int q = this.measured; q < this.count; q++) {
			for (int v = 0; v < 4; v++) {
				int o = q * FLOATS + v * 5;
				p[v].set(this.floats[o], this.floats[o + 1], this.floats[o + 2]);
			}

			// The two triangles it is drawn as; one of them may have no area.
			p[1].sub(p[0], one).cross(p[2].sub(p[0], side)).mul(0.5F);
			p[2].sub(p[0], two).cross(p[3].sub(p[0], side)).mul(0.5F);
			boolean bent = one.dot(two) < 0.9999F * one.length() * two.length();
			int o = q * FACE;
			this.faces[o] = (p[0].x + p[1].x + p[2].x + p[3].x) * 0.25F;
			this.faces[o + 1] = (p[0].y + p[1].y + p[2].y + p[3].y) * 0.25F;
			this.faces[o + 2] = (p[0].z + p[1].z + p[2].z + p[3].z) * 0.25F;
			this.faces[o + 3] = bent ? Float.NaN : one.x + two.x;
			this.faces[o + 4] = one.y + two.y;
			this.faces[o + 5] = one.z + two.z;
			float far = 0.0F;

			for (Vector3f corner : p) {
				far = Math.max(far, corner.distance(this.faces[o], this.faces[o + 1], this.faces[o + 2]));
			}

			this.faces[o + 6] = far;
		}

		this.measured = this.count;
	}

	private final Vector3f point = new Vector3f();
	private final Vector3f normal = new Vector3f();

	/**
	 * Writes the quads. {@code alphaAnim}: animation changes the alpha (translucent layers) instead
	 * of the brightness (additive glow).
	 */
	/** Phase 34: the light of the hour on the ship's own hull while it stands on a planet (null: in space, the sun on it). */
	static float @Nullable [] daylight;

	void emit(PoseStack.Pose pose, VertexConsumer buffer, Animator animator, boolean alphaAnim) {
		this.emit(pose, buffer, animator, alphaAnim, 1.0F, 1.0F);
	}

	/**
	 * Phase 17: as above; the quads of the rooms ({@link #INSIDE}) darker by the ship's lights:
	 * {@code lit} those lit by the world, {@code glow} the glowing ones (lamps, screens).
	 */
	void emit(PoseStack.Pose pose, VertexConsumer buffer, Animator animator, boolean alphaAnim, float lit, float glow) {
		this.emit(pose, buffer, animator, alphaAnim, lit, glow, null);
	}

	/**
	 * Phase 20: as above, the rooms' quads also tinted (a story's ship on emergency lights or in an
	 * alarm): {@code tint} holds red, green, blue for the lit quads, then for the glowing ones.
	 */
	void emit(PoseStack.Pose pose, VertexConsumer buffer, Animator animator, boolean alphaAnim, float lit, float glow, float @Nullable [] tint) {
		this.emit(pose, buffer, animator, alphaAnim, lit, glow, tint, null);
	}

	/**
	 * Phase 34: as above, but only what can be seen of it: {@code sight} leaves out the quads that show the eye their
	 * back and those far smaller than a pixel. For large things that stay as they are (a star destroyer has twenty
	 * thousand quads); null: all of them.
	 */
	void emit(PoseStack.Pose pose, VertexConsumer buffer, Animator animator, boolean alphaAnim, float lit, float glow, float @Nullable [] tint, @Nullable Sight sight) {
		Matrix4f matrix = pose.pose();
		Matrix3f normals = pose.normal();
		// (A shader pack works the light out by itself: it gets the real way a face looks.)
		boolean packs = com.phiro.sabercraft.client.render.ShaderCompat.shaderPackInUse();

		if (sight != null) {
			this.measure();
		}

		for (int q = 0; q < this.count; q++) {
			if (sight != null && sight.misses(this.faces, q * FACE)) {
				continue;
			}

			int f = q * FLOATS;
			int i = q * INTS;
			int raw = this.ints[i + 9];
			int anim = raw & 0xFFFF;
			float factor = anim == 0 ? 1.0F : animator.factor(anim, q);
			float dim = (raw & INSIDE) == 0 ? 1.0F : this.ints[i + 8] != LIGHT_FULL ? lit : glow;

			if (factor <= 0.004F) {
				continue;
			}

			if ((raw & BAKED) != 0 && !packs) {
				normals.transform(this.normal.set(0.0F, 1.0F, 0.0F));
			} else {
				normals.transform(this.normal.set(this.floats[f + 20], this.floats[f + 21], this.floats[f + 22]));
			}

			for (int v = 0; v < 4; v++) {
				int o = f + v * 5;
				matrix.transformPosition(this.floats[o], this.floats[o + 1], this.floats[o + 2], this.point);
				int colour = this.ints[i + v];

				if (factor != 1.0F) {
					colour = scale(colour, factor, alphaAnim);
				}

				if (dim != 1.0F) {
					colour = scale(colour, dim, false);
				}

				if (tint != null && (raw & INSIDE) != 0) {
					int k = this.ints[i + 8] != LIGHT_FULL ? 0 : 3;
					colour = tint(colour, tint[k], tint[k + 1], tint[k + 2]);
				}

				if (daylight != null && (raw & INSIDE) == 0 && this.ints[i + 8] == LIGHT_FULL) {
					colour = tint(colour, daylight[0], daylight[1], daylight[2]);
				}

				buffer.addVertex(this.point.x, this.point.y, this.point.z, colour, this.floats[o + 3], this.floats[o + 4], (raw & HURT) == 0 ? OverlayTexture.NO_OVERLAY : RED,
						this.ints[i + 4 + v], this.normal.x, this.normal.y, this.normal.z);
			}
		}
	}

	static int tint(int argb, float r, float g, float b) {
		int red = Math.min(255, Math.round((argb >> 16 & 0xFF) * r));
		int green = Math.min(255, Math.round((argb >> 8 & 0xFF) * g));
		int blue = Math.min(255, Math.round((argb & 0xFF) * b));
		return argb & 0xFF000000 | red << 16 | green << 8 | blue;
	}

	static int scale(int argb, float factor, boolean alpha) {
		if (alpha) {
			int a = Math.min(255, Math.round((argb >>> 24) * factor));
			return a << 24 | argb & 0xFFFFFF;
		}

		int r = Math.min(255, Math.round((argb >> 16 & 0xFF) * factor));
		int g = Math.min(255, Math.round((argb >> 8 & 0xFF) * factor));
		int b = Math.min(255, Math.round((argb & 0xFF) * factor));
		return argb & 0xFF000000 | r << 16 | g << 8 | b;
	}

	void clear() {
		this.count = 0;
		this.measured = 0;
	}

	boolean isEmpty() {
		return this.count == 0;
	}
}
