package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;
import org.joml.Matrix4f;

import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.MeshBuilder;

/**
 * Phase 34: a figure (or a thing in its hand) made once by a {@link Tailor} and drawn many times:
 * its quads, every corner fastened to a bone of a {@link Rig}. Drawing only turns the corners.
 */
final class FigureModel {
	/** Shown always; only when the eyes are shut, the mouth is open or shut, a hand is a fist or stretched. */
	static final int ALWAYS = 0;
	static final int LIDS = 1;
	static final int SPEAKS = 2;
	static final int SILENT = 3;
	static final int FIST_R = 4;
	static final int OPEN_R = 5;
	static final int FIST_L = 6;
	static final int OPEN_L = 7;
	/** Free ones a look may use as it likes (a lamp on, a blade out). */
	static final int EXTRA_1 = 8;
	static final int EXTRA_2 = 9;

	static final MeshBuilder.Layer[] LAYERS = MeshBuilder.Layer.values();

	/** The body it was made for, and how the look moves. */
	final Build build;
	final int count;
	/** Four corners of a quad: bone, then x, y, z in it. */
	final byte[] bones;
	final float[] places;
	final float[] uvs;
	final int[] colours;
	final byte[] layers;
	/** Lit by the world (0) or bright (1). */
	final boolean[] bright;
	final byte[] anims;
	final byte[] shown;
	/** The quads of each detail (0 far, 1, 2 near). */
	final int[][] details;

	FigureModel(Build build, int count, byte[] bones, float[] places, float[] uvs, int[] colours, byte[] layers, boolean[] bright, byte[] anims, byte[] shown,
			int[][] details) {
		this.build = build;
		this.count = count;
		this.bones = bones;
		this.places = places;
		this.uvs = uvs;
		this.colours = colours;
		this.layers = layers;
		this.bright = bright;
		this.anims = anims;
		this.shown = shown;
		this.details = details;
	}

	private float lowest = Float.NaN;

	/** How far it reaches down from the middle of its bone (a thing for the hand). */
	float lowest() {
		if (Float.isNaN(this.lowest)) {
			float low = 0.0F;

			for (int i = 1; i < this.places.length; i += 3) {
				low = Math.min(low, this.places[i]);
			}

			this.lowest = low;
		}

		return this.lowest;
	}

	/** What the drawing needs again and again. */
	static final class Pen {
		final float[] world = new float[Rig.COUNT * Rig.N];
		final Matrix4f base = new Matrix4f();
		final float[] corners = new float[20];
		final int[] tints = new int[4];
		/** Which of the {@code shown} groups are shown now. */
		int groups = 1;
		/** The light on it (see {@link MeshBuilder#raw}); 0..1 how much of an echo it is; the eye (base space). */
		int light = -2;
		boolean echo;
		float echoStrength = 1.0F;
		/** Sent as light from somewhere else: cold all the way up. */
		boolean sent;
		float tall = 1.8F;
		float eyeX;
		float eyeY;
		float eyeZ;
		float time;
		int seed;

		/** Takes the pen's place and the bones as they are now. */
		void take(MeshBuilder b, float[] m, int bones) {
			Matrix4f t = b.transform(this.base);
			float[] w = this.world;

			for (int bone = 0; bone < bones; bone++) {
				int o = bone * Rig.N;

				for (int c = 0; c < 12; c += 3) {
					float x = m[o + c];
					float y = m[o + c + 1];
					float z = m[o + c + 2];
					w[o + c] = t.m00() * x + t.m10() * y + t.m20() * z;
					w[o + c + 1] = t.m01() * x + t.m11() * y + t.m21() * z;
					w[o + c + 2] = t.m02() * x + t.m12() * y + t.m22() * z;
				}

				w[o + 9] += t.m30();
				w[o + 10] += t.m31();
				w[o + 11] += t.m32();
			}
		}
	}

	void draw(MeshBuilder b, Pen pen, int detail) {
		float[] w = pen.world;
		float[] c = pen.corners;
		int[] tints = pen.tints;

		for (int q : this.details[detail]) {
			if ((pen.groups >> this.shown[q] & 1) == 0) {
				continue;
			}

			int at = q * 4;

			for (int i = 0; i < 4; i++) {
				int o = this.bones[at + i] * Rig.N;
				int p = (at + i) * 3;
				float x = this.places[p];
				float y = this.places[p + 1];
				float z = this.places[p + 2];
				int k = i * 5;
				c[k] = w[o] * x + w[o + 3] * y + w[o + 6] * z + w[o + 9];
				c[k + 1] = w[o + 1] * x + w[o + 4] * y + w[o + 7] * z + w[o + 10];
				c[k + 2] = w[o + 2] * x + w[o + 5] * y + w[o + 8] * z + w[o + 11];
				c[k + 3] = this.uvs[(at + i) * 2];
				c[k + 4] = this.uvs[(at + i) * 2 + 1];
				tints[i] = this.colours[at + i];
			}

			if (this.anims[q] != 0) {
				float k = waver(this.anims[q], pen.seed + q, pen.time);

				for (int i = 0; i < 4; i++) {
					tints[i] = Tailor.shade(tints[i], k);
				}
			}

			// The normal: across the diagonals.
			float ax = c[10] - c[0];
			float ay = c[11] - c[1];
			float az = c[12] - c[2];
			float bx = c[15] - c[5];
			float by = c[16] - c[6];
			float bz = c[17] - c[7];
			float nx = ay * bz - az * by;
			float ny = az * bx - ax * bz;
			float nz = ax * by - ay * bx;
			float l = nx * nx + ny * ny + nz * nz;

			if (l < 1.0E-14F) {
				continue;
			}

			l = 1.0F / Mth.sqrt(l);
			nx *= l;
			ny *= l;
			nz *= l;

			if (pen.echo) {
				this.echo(b, pen, q, nx, ny, nz);
			} else {
				b.raw(LAYERS[this.layers[q]], c, nx, ny, nz, tints, this.bright[q] ? -1 : pen.light, 0);
			}
		}
	}

	/** How bright a lamp is now (as {@link InteriorScene} has it, but the same lamp keeps its own beat in every frame). */
	private static float waver(int anim, int seed, float t) {
		float own = Motion.hash(seed, 3);

		return switch (anim) {
			case InteriorScene.ANIM_BLINK -> (t / (0.8F + own) + own) % 1.0F < 0.55F ? 1.0F : 0.15F;
			case InteriorScene.ANIM_FLICKER -> 0.8F + 0.12F * Mth.sin(t * 9.0F + own * 30.0F) + 0.08F * Mth.sin(t * 23.0F + own * 15.0F);
			case InteriorScene.ANIM_PULSE -> 0.74F + 0.26F * Mth.sin(t * 2.3F + own * 6.0F);
			case InteriorScene.ANIM_SLOW -> 0.4F + 0.6F * (0.5F + 0.5F * Mth.sin(t * 1.2F + own * 6.0F));
			case InteriorScene.ANIM_SCREEN -> 0.94F + 0.06F * Mth.sin(t * 5.0F + own * 6.0F);
			default -> 0.88F + 0.12F * Mth.sin(t * 3.0F + own * 6.0F);
		};
	}

	/** A quad of a memory: pale light, brightest where the body turns away from the eye, blue below, gold above. */
	private void echo(MeshBuilder b, Pen pen, int q, float nx, float ny, float nz) {
		float[] c = pen.corners;

		if (this.layers[q] == MeshBuilder.Layer.LIGHT.ordinal()) {
			return;
		}

		for (int i = 0; i < 4; i++) {
			int k = i * 5;
			float ex = pen.eyeX - c[k];
			float ey = pen.eyeY - c[k + 1];
			float ez = pen.eyeZ - c[k + 2];
			float d = Math.max(1.0E-3F, Mth.sqrt(ex * ex + ey * ey + ez * ez));
			float face = Math.abs(nx * ex + ny * ey + nz * ez) / d;
			float rim = 1.0F - face;
			rim *= rim;
			float up = Mth.clamp((c[k + 1] - pen.world[10]) / pen.tall, 0.0F, 1.0F);
			// Bands of light that wander up through it.
			float band = 0.5F + 0.5F * Mth.sin(c[k + 1] * 9.0F - pen.time * 2.6F + c[k] * 2.0F);
			int colour = this.colours[q * 4 + i];
			float grey = ((colour >> 16 & 255) * 0.35F + (colour >> 8 & 255) * 0.5F + (colour & 255) * 0.15F) / 255.0F;
			float bright = this.bright[q] ? 1.0F : 0.3F + 0.7F * Mth.sqrt(grey);
			float alpha = (0.13F + 0.2F * grey + 0.5F * rim + 0.07F * band) * pen.echoStrength * (0.35F + 0.65F * Mth.clamp(up * 5.0F, 0.0F, 1.0F));
			float gold = pen.sent ? 0.0F : Mth.clamp(up * 1.25F - 0.3F + 0.25F * (band - 0.5F), 0.0F, 1.0F);
			int red = (int) (Mth.lerp(gold, 120.0F, 255.0F) * bright);
			int green = (int) (Mth.lerp(gold, 186.0F, 226.0F) * bright);
			int blue = (int) (Mth.lerp(gold, 255.0F, 168.0F) * bright);
			pen.tints[i] = (int) (Mth.clamp(alpha, 0.0F, 0.9F) * 255.0F) << 24 | red << 16 | green << 8 | blue;
		}

		b.raw(MeshBuilder.Layer.GLOW, c, nx, ny, nz, pen.tints, -1, 0);
	}
}
