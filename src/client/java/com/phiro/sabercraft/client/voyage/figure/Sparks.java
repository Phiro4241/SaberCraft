package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorScene;

/** Phase 34: small lights and smoke that go with what someone does: welding sparks, a lamp's beam, a pipe's smoke, notes, a memory's drifting dust. */
public final class Sparks {
	private Sparks() {
	}

	/** Pictures that face the camera are put down in the pen's base space. */
	private static final float[] CORNERS = new float[20];
	private static final int[] TINTS = new int[4];

	/** A small square facing the eye, round a point of the base space. */
	public static void puff(MeshBuilder b, MeshBuilder.Layer layer, int tile, float x, float y, float z, float half, float turn, int argb) {
		Vec3 eye = ActorScene.eye();
		float ex = (float) eye.x - x;
		float ey = (float) eye.y - y;
		float ez = (float) eye.z - z;
		float l = Math.max(1.0E-4F, Mth.sqrt(ex * ex + ey * ey + ez * ez));
		ex /= l;
		ey /= l;
		ez /= l;
		// Right and up of the picture.
		float rx = ez;
		float rz = -ex;
		float rl = Math.max(1.0E-4F, Mth.sqrt(rx * rx + rz * rz));
		rx /= rl;
		rz /= rl;
		float ux = ey * rz;
		float uy = ez * rx - ex * rz;
		float uz = -ey * rx;
		float c = Mth.cos(turn) * half;
		float s = Mth.sin(turn) * half;

		for (int i = 0; i < 4; i++) {
			// Top left, bottom left, bottom right, top right.
			float p = i == 0 || i == 1 ? -1.0F : 1.0F;
			float q = i == 0 || i == 3 ? 1.0F : -1.0F;
			float a = p * c - q * s;
			float d = p * s + q * c;
			int k = i * 5;
			CORNERS[k] = x + rx * a + ux * d;
			CORNERS[k + 1] = y + uy * d;
			CORNERS[k + 2] = z + rz * a + uz * d;
			CORNERS[k + 3] = MeshBuilder.atlasU(tile, p * 0.5F + 0.5F);
			CORNERS[k + 4] = MeshBuilder.atlasV(tile, 0.5F - q * 0.5F);
			TINTS[i] = argb;
		}

		b.raw(layer, CORNERS, ex, ey, ez, TINTS, layer == MeshBuilder.Layer.GLASS ? -2 : -1, 0);
	}

	private static int alpha(float a, int rgb) {
		return (int) (Mth.clamp(a, 0.0F, 1.0F) * 255.0F) << 24 | rgb & 0xFFFFFF;
	}

	static void draw(MeshBuilder b, Motion m, FigureModel.Pen pen, int detail) {
		float[] w = pen.world;

		if (pen.echo) {
			dust(b, m, pen);
			return;
		}

		int r = Rig.ITEM_R * Rig.N;

		switch (m.act) {
			case "weld" -> {
				float x = w[r + 6] * 0.24F + w[r + 9];
				float y = w[r + 7] * 0.24F + w[r + 10];
				float z = w[r + 8] * 0.24F + w[r + 11];
				float on = Motion.step(-0.55F, -0.4F, m.wander(m.t * 0.5F, 111));

				if (on < 0.1F) {
					return;
				}

				float flick = 0.75F + 0.25F * Mth.sin(m.t * 61.0F) * Mth.sin(m.t * 37.0F);
				puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, x, y, z, 0.34F * flick * on, 0.0F, alpha(0.55F * on, 0x8FC8FF));
				puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.SPARK, x, y, z, 0.1F * flick, m.t * 9.0F, alpha(on, 0xFFFFFF));

				for (int i = 0; i < 9; i++) {
					// Each flies off in an arc and dies.
					float life = 0.34F + 0.3F * Motion.hash(i, 5);
					float p = m.t / life + i * 0.37F;
					int n = Mth.floor(p);
					float f = p - n;
					float a = Motion.hash(n * 31 + i, 1) * Mth.TWO_PI;
					float out = (0.25F + 0.45F * Motion.hash(n * 31 + i, 2)) * f;
					float up = f * (0.55F * Motion.hash(n * 31 + i, 3) + 0.1F) - f * f * 0.75F;
					puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.SPARK, x + Mth.sin(a) * out, y + up, z + Mth.cos(a) * out, 0.022F * (1.2F - f), a, alpha((1.0F - f) * on, 0xFFC46A));
				}
			}
			case "smoke" -> {
				if (m.right == null || !m.right.is("pipe")) {
					return;
				}

				float x = w[r + 3] * 0.06F + w[r + 6] * 0.05F + w[r + 9];
				float y = w[r + 4] * 0.06F + w[r + 7] * 0.05F + w[r + 10];
				float z = w[r + 5] * 0.06F + w[r + 8] * 0.05F + w[r + 11];

				for (int i = 0; i < 5; i++) {
					float f = m.t * 0.42F + i * 0.2F;
					f -= Mth.floor(f);
					puff(b, MeshBuilder.Layer.GLASS, PeopleTiles.SMOKE, x + 0.05F * Mth.sin(f * 7.0F + i), y + f * 0.55F, z + 0.04F * Mth.cos(f * 5.0F + i), 0.03F + 0.09F * f, i + f * 2.0F,
							alpha(0.4F * (1.0F - f) * Math.min(1.0F, f * 6.0F), 0xD8DCE0));
				}
			}
			case "light", "guard", "aim" -> {
				if (m.right == null || !m.right.is("torch")) {
					return;
				}

				beam(b, w, r);
			}
			default -> {
				if (m.right != null && m.right.is("torch")) {
					beam(b, w, r);
				}
			}
		}

		if (m.right != null && m.right.is("lantern") || m.right != null && m.right.name.startsWith("lantern:")) {
			glow(b, w, r, m.right.colour, m);
		}

		if (m.a.react() == 7 && m.a.reactAge < 36.0F) {
			arcs(b, m, w);
		}
	}

	private static void glow(MeshBuilder b, float[] w, int r, int colour, Motion m) {
		float x = w[r + 3] * -0.27F + w[r + 9];
		float y = w[r + 4] * -0.27F + w[r + 10];
		float z = w[r + 5] * -0.27F + w[r + 11];
		float k = 0.9F + 0.1F * Mth.sin(m.t * 9.0F + m.own * 9.0F) * Mth.sin(m.t * 5.3F);
		puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, x, y, z, 0.42F * k, 0.0F, alpha(0.34F * k, colour));
	}

	private static void beam(MeshBuilder b, float[] w, int r) {
		cone(b, w, r, 0.15F, 0.025F, 0.42F, 2.6F, 0xFFF0C8, 0.3F);
	}

	/** A cone of light out of a lamp that looks along its bone's z: from {@code start} on, so wide at its two ends, so long. */
	static void cone(MeshBuilder b, float[] w, int r, float start, float near, float far, float len, int colour, float strength) {
		float[] at = {w[r + 6] * start + w[r + 9], w[r + 7] * start + w[r + 10], w[r + 8] * start + w[r + 11]};
		puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, at[0], at[1], at[2], 0.115F + near, 0.0F, alpha(0.7F, colour));

		for (int side = 0; side < 2; side++) {
			// Two crossed sheets that fade out.
			int o = r + (side == 0 ? 0 : 3);
			for (int face = 0; face < 2; face++) {
				float s = face == 0 ? 1.0F : -1.0F;

				for (int i = 0; i < 4; i++) {
					boolean end = i == 1 || i == 2;
					float e = (i < 2 ? -s : s) * (end ? far : near);
					float d = end ? len : 0.0F;
					int k = i * 5;
					CORNERS[k] = at[0] + w[o] * e + w[r + 6] * d;
					CORNERS[k + 1] = at[1] + w[o + 1] * e + w[r + 7] * d;
					CORNERS[k + 2] = at[2] + w[o + 2] * e + w[r + 8] * d;
					CORNERS[k + 3] = MeshBuilder.atlasU(PeopleTiles.GLOW_SOFT, i < 2 ? 0.04F : 0.96F);
					CORNERS[k + 4] = MeshBuilder.atlasV(PeopleTiles.GLOW_SOFT, 0.5F);
					TINTS[i] = alpha(end ? 0.0F : strength, colour);
				}

				int n = r + (side == 0 ? 3 : 0);
				b.raw(MeshBuilder.Layer.GLOW, CORNERS, w[n] * s, w[n + 1] * s, w[n + 2] * s, TINTS, -1, 0);
			}
		}
	}

	/** Lightning that runs over the body. */
	private static void arcs(MeshBuilder b, Motion m, float[] w) {
		int beat = Mth.floor(m.t * 18.0F);
		int[] bones = {Rig.CHEST, Rig.HEAD, Rig.FORE_R, Rig.FORE_L, Rig.BELLY, Rig.THIGH_R, Rig.THIGH_L, Rig.PELVIS};

		for (int i = 0; i < 7; i++) {
			int o = bones[(int) (Motion.hash(beat, i) * bones.length) % bones.length] * Rig.N;
			float x = w[o + 9] + (Motion.hash(beat, i + 20) - 0.5F) * 0.45F;
			float y = w[o + 10] + (Motion.hash(beat, i + 40) - 0.4F) * 0.35F;
			float z = w[o + 11] + (Motion.hash(beat, i + 60) - 0.5F) * 0.45F;
			puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.SPARK, x, y, z, 0.05F + 0.06F * Motion.hash(beat, i + 80), Motion.hash(beat, i + 100) * 6.0F, alpha(0.95F, 0x9FD4FF));
		}
	}

	/** What crumbles off a memory: specks that leave the outline and rise. */
	private static void dust(MeshBuilder b, Motion m, FigureModel.Pen pen) {
		float[] w = pen.world;
		int[] bones = {Rig.HEAD, Rig.CHEST, Rig.BELLY, Rig.PELVIS, Rig.UPPER_R, Rig.UPPER_L, Rig.FORE_R, Rig.FORE_L, Rig.THIGH_R, Rig.THIGH_L, Rig.SHIN_R, Rig.SHIN_L, Rig.CAPE3, Rig.HAIR2};

		for (int i = 0; i < 26; i++) {
			float life = 1.5F + 1.3F * Motion.hash(i, 7);
			float p = m.t / life + i * 0.613F;
			int n = Mth.floor(p);
			float f = p - n;
			int o = bones[(int) (Motion.hash(n * 53 + i, 1) * bones.length) % bones.length] * Rig.N;
			float a = Motion.hash(n * 53 + i, 2) * Mth.TWO_PI;
			float out = 0.12F + 0.05F * Motion.hash(n * 53 + i, 3) + f * 0.16F;
			float x = w[o + 9] + Mth.sin(a) * out + 0.05F * Mth.sin(m.t * 1.3F + i);
			float y = w[o + 10] + (Motion.hash(n * 53 + i, 4) - 0.5F) * 0.3F + f * f * 0.5F;
			float z = w[o + 11] + Mth.cos(a) * out;
			float bright = Math.min(1.0F, f * 5.0F) * (1.0F - f) * pen.echoStrength;
			boolean gold = Motion.hash(n * 53 + i, 5) < 0.55F;
			puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.SPARK, x, y, z, 0.012F + 0.018F * Motion.hash(n * 53 + i, 6), a, alpha(bright, gold ? 0xFFE2A8 : 0x9CCBFF));
		}
	}

	static Vector3f of(float[] w, int o) {
		return new Vector3f(w[o], w[o + 1], w[o + 2]);
	}
}
