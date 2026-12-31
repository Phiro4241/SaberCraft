package com.phiro.sabercraft.client.voyage.creature;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.render.ShaderCompat;
import com.phiro.sabercraft.client.voyage.ActorScene;

/**
 * Phase 34: the body of a beast, made once by a {@link Sculptor} and drawn many times: points that
 * hang on {@link Bones}, and quads between them. Drawing turns the points and leaves out what looks
 * away from the eye. What glows belongs to a channel whose brightness (and the wave that runs
 * through it) the beast sets in every frame.
 */
final class Hide {
	static final int CHANNELS = 14;
	private static final MeshBuilder.Layer[] LAYERS = MeshBuilder.Layer.values();

	/** The body at one distance. */
	static final class Level {
		int points;
		int quads;
		byte[] bones;
		float[] places;
		/** Four points of a quad (top left, bottom left, bottom right, top right as seen from the front). */
		int[] corners;
		float[] uvs;
		int[] colours;
		byte[] layers;
		/** The channel of its light, -1: lit by the world. */
		byte[] channels;
		/** How far along the wave of its channel it lies. */
		float[] phases;
		/** Seen from both sides. */
		boolean[] both;
		/** Shown only while that group is (0: always). */
		byte[] groups;
	}

	final Level[] levels;

	Hide(Level[] levels) {
		this.levels = levels;
	}

	/** What changes from frame to frame, kept by the beast. */
	static final class Look {
		/** Which groups are shown (bit 0 always). */
		int groups = 1;
		/** The light on it (see {@link MeshBuilder#raw}). */
		int light = -2;
		float time;
		/** For each channel: how bright (0..1), how much of that comes and goes with the wave, how many waves a second. */
		final float[] bright = new float[CHANNELS];
		final float[] deep = new float[CHANNELS];
		final float[] rate = new float[CHANNELS];
		/** Everything a little darker or lighter (1: as it is). */
		float shade = 1.0F;
		/** How much is seen of what one sees through (thick fog swallows it first). */
		float glass = 1.0F;
	}

	private static float[] at = new float[3 * 4096];
	private static final float[] BASE = new float[12];
	private static final float[] CORNERS = new float[20];
	private static final int[] TINTS = new int[4];
	private static final Matrix4f MATRIX = new Matrix4f();
	private static final float[] WORLD = new float[Bones.N * 128];

	/** The bones in the pen's base space as they were drawn last (for lights that are put down by hand). */
	static float[] world() {
		return WORLD;
	}

	void draw(MeshBuilder b, Bones bones, Look look, int detail) {
		Level l = this.levels[detail];
		Matrix4f t = b.transform(MATRIX);
		float[] w = WORLD;
		float[] m = bones.m;
		int length = bones.count * Bones.N;

		for (int o = 0; o < length; o += 3) {
			float x = m[o];
			float y = m[o + 1];
			float z = m[o + 2];
			w[o] = t.m00() * x + t.m10() * y + t.m20() * z;
			w[o + 1] = t.m01() * x + t.m11() * y + t.m21() * z;
			w[o + 2] = t.m02() * x + t.m12() * y + t.m22() * z;

			if (o % Bones.N == 9) {
				w[o] += t.m30();
				w[o + 1] += t.m31();
				w[o + 2] += t.m32();
			}
		}

		if (at.length < l.points * 3) {
			at = new float[l.points * 3 + 1024];
		}

		float[] p = at;
		float[] places = l.places;

		for (int i = 0, k = 0; i < l.points; i++, k += 3) {
			int o = l.bones[i] * Bones.N;
			float x = places[k];
			float y = places[k + 1];
			float z = places[k + 2];
			p[k] = w[o] * x + w[o + 3] * y + w[o + 6] * z + w[o + 9];
			p[k + 1] = w[o + 1] * x + w[o + 4] * y + w[o + 7] * z + w[o + 10];
			p[k + 2] = w[o + 2] * x + w[o + 5] * y + w[o + 8] * z + w[o + 11];
		}

		Vec3 eye = ActorScene.eye();
		float ex = (float) eye.x;
		float ey = (float) eye.y;
		float ez = (float) eye.z;
		// (The shadows of a shader pack are seen from the sun.)
		boolean all = ShaderCompat.renderingShadowPass();
		float[] c = CORNERS;
		int[] tints = TINTS;

		for (int q = 0; q < l.quads; q++) {
			if ((look.groups >> l.groups[q] & 1) == 0) {
				continue;
			}

			int k = q * 4;
			int i0 = l.corners[k] * 3;
			int i1 = l.corners[k + 1] * 3;
			int i2 = l.corners[k + 2] * 3;
			int i3 = l.corners[k + 3] * 3;
			// The normal: across the diagonals.
			float ax = p[i2] - p[i0];
			float ay = p[i2 + 1] - p[i0 + 1];
			float az = p[i2 + 2] - p[i0 + 2];
			float bx = p[i3] - p[i1];
			float by = p[i3 + 1] - p[i1 + 1];
			float bz = p[i3 + 2] - p[i1 + 2];
			float nx = ay * bz - az * by;
			float ny = az * bx - ax * bz;
			float nz = ax * by - ay * bx;
			float n = nx * nx + ny * ny + nz * nz;

			if (n < 1.0E-16F) {
				continue;
			}

			boolean away = nx * (ex - p[i0]) + ny * (ey - p[i0 + 1]) + nz * (ez - p[i0 + 2]) < 0.0F
					&& nx * (ex - p[i2]) + ny * (ey - p[i2 + 1]) + nz * (ez - p[i2 + 2]) < 0.0F;

			if (away && !l.both[q] && !all) {
				// (A bent one may still show one of its halves.)
				float cx = p[i1] - p[i0];
				float cy = p[i1 + 1] - p[i0 + 1];
				float cz = p[i1 + 2] - p[i0 + 2];
				float dx = p[i3] - p[i0];
				float dy = p[i3 + 1] - p[i0 + 1];
				float dz = p[i3 + 2] - p[i0 + 2];
				float vx = ex - p[i0];
				float vy = ey - p[i0 + 1];
				float vz = ez - p[i0 + 2];
				away = vx * (cy * az - cz * ay) + vy * (cz * ax - cx * az) + vz * (cx * ay - cy * ax) <= 0.0F
						&& vx * (ay * dz - az * dy) + vy * (az * dx - ax * dz) + vz * (ax * dy - ay * dx) <= 0.0F;
			}

			if (away && !l.both[q] && !all) {
				continue;
			}

			boolean turned = away && l.both[q];
			n = (turned ? -1.0F : 1.0F) / Mth.sqrt(n);
			int channel = l.channels[q];
			float light = 1.0F;
			float glass = 1.0F;

			if (channel >= 0) {
				float deep = look.deep[channel];
				light = look.bright[channel];

				if (deep > 0.0F) {
					// A crest that runs along, with a slow swell under it.
					float s = 0.5F + 0.5F * Mth.sin((look.time * look.rate[channel] - l.phases[q]) * Mth.TWO_PI);
					light *= 1.0F - deep + deep * s * s;
				}

				if (light < 0.02F) {
					continue;
				}
			} else if (look.glass < 1.0F && LAYERS[l.layers[q]] == MeshBuilder.Layer.GLASS) {
				if (look.glass < 0.03F) {
					continue;
				}

				glass = look.glass;
			}

			for (int j = 0; j < 4; j++) {
				// (Seen from behind: the same corners the other way round.)
				int f = k + (turned ? 3 - j : j);
				int from = l.corners[f] * 3;
				int o = j * 5;
				c[o] = p[from];
				c[o + 1] = p[from + 1];
				c[o + 2] = p[from + 2];
				c[o + 3] = l.uvs[f * 2];
				c[o + 4] = l.uvs[f * 2 + 1];
				int colour = l.colours[f];
				tints[j] = channel >= 0 ? Math.min(255, (int) ((colour >>> 24) * light)) << 24 | colour & 0xFFFFFF : look.shade == 1.0F ? colour : Sculptor.shade(colour, look.shade);

				if (glass < 1.0F) {
					tints[j] = (int) ((tints[j] >>> 24) * glass) << 24 | tints[j] & 0xFFFFFF;
				}
			}

			b.raw(LAYERS[l.layers[q]], c, nx * n, ny * n, nz * n, tints, channel >= 0 ? -1 : look.light, 0);
		}
	}

	int quads(int detail) {
		return this.levels[detail].quads;
	}
}
