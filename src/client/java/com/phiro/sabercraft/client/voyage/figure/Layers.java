package com.phiro.sabercraft.client.voyage.figure;

/**
 * Phase 34: clothes lie on one another. Where a piece put on later lies in the very plane of an earlier one (a cuff that ends with
 * its sleeve, a patch on a coat, lids over eyes), both would be drawn at the same depth and flicker as soon as anybody moves; so
 * the later one is lifted off by the thickness of its cloth.
 */
final class Layers {
	/** Nearer than this (blocks) is one plane. */
	private static final float SAME = 0.0012F;
	private static final float CLOTH = 0.0018F;

	private Layers() {
	}

	/** {@code places}: twelve numbers a quad in the space of their bones; {@code rest}: where the bones are at rest (x, y, z). */
	static void part(int count, byte[] bones, float[] places, byte[] shown, float[][] rest) {
		float[] n = new float[count * 4];
		float[] at = new float[count * 12];

		for (int q = 0; q < count; q++) {
			plane(q, bones, places, rest, at, n);
		}

		for (int q = 1; q < count; q++) {
			float up = 0.0F;
			float x = n[q * 4];
			float y = n[q * 4 + 1];
			float z = n[q * 4 + 2];

			if (x == 0.0F && y == 0.0F && z == 0.0F) {
				continue;
			}

			// (Lifted off one it can come to lie on the next.)
			for (int again = 0; again < 3; again++) {
				float d = n[q * 4 + 3] + up;
				float most = up;

				for (int p = 0; p < q; p++) {
					float apart = n[p * 4 + 3] - d;

					if (apart > SAME || apart < -SAME || x * n[p * 4] + y * n[p * 4 + 1] + z * n[p * 4 + 2] < 0.9996F
							|| shown[p] != shown[q] && shown[p] != FigureModel.ALWAYS && shown[q] != FigureModel.ALWAYS || !over(at, q, p, x, y, z)) {
						continue;
					}

					most = Math.max(most, up + apart + CLOTH);
				}

				if (most <= up) {
					break;
				}

				up = most;
			}

			if (up > 0.0F) {
				for (int i = q * 4; i < q * 4 + 4; i++) {
					places[i * 3] += x * up;
					places[i * 3 + 1] += y * up;
					places[i * 3 + 2] += z * up;
				}

				plane(q, bones, places, rest, at, n);
			}
		}
	}

	private static void plane(int q, byte[] bones, float[] places, float[][] rest, float[] at, float[] n) {
		for (int i = q * 4; i < q * 4 + 4; i++) {
			for (int k = 0; k < 3; k++) {
				at[i * 3 + k] = places[i * 3 + k] + rest[k][bones[i]];
			}
		}

		int o = q * 12;
		float ax = at[o + 6] - at[o];
		float ay = at[o + 7] - at[o + 1];
		float az = at[o + 8] - at[o + 2];
		float bx = at[o + 9] - at[o + 3];
		float by = at[o + 10] - at[o + 4];
		float bz = at[o + 11] - at[o + 5];
		float x = ay * bz - az * by;
		float y = az * bx - ax * bz;
		float z = ax * by - ay * bx;
		float l = (float) Math.sqrt(x * x + y * y + z * z);

		if (l < 1.0E-7F) {
			n[q * 4] = n[q * 4 + 1] = n[q * 4 + 2] = n[q * 4 + 3] = 0.0F;
			return;
		}

		x /= l;
		y /= l;
		z /= l;
		n[q * 4] = x;
		n[q * 4 + 1] = y;
		n[q * 4 + 2] = z;
		n[q * 4 + 3] = (x * (at[o] + at[o + 3] + at[o + 6] + at[o + 9]) + y * (at[o + 1] + at[o + 4] + at[o + 7] + at[o + 10]) + z * (at[o + 2] + at[o + 5] + at[o + 8] + at[o + 11])) / 4.0F;
	}

	/** Whether two in one plane have more in common than an edge: no line along any of their sides parts them. */
	private static boolean over(float[] at, int one, int other, float nx, float ny, float nz) {
		return !parted(at, one, other, nx, ny, nz) && !parted(at, other, one, nx, ny, nz);
	}

	private static boolean parted(float[] at, int one, int other, float nx, float ny, float nz) {
		for (int i = 0; i < 4; i++) {
			int a = one * 12 + i * 3;
			int b = one * 12 + (i + 1) % 4 * 3;
			float ex = at[b] - at[a];
			float ey = at[b + 1] - at[a + 1];
			float ez = at[b + 2] - at[a + 2];
			// Outwards from this side, in the plane.
			float ox = ey * nz - ez * ny;
			float oy = ez * nx - ex * nz;
			float oz = ex * ny - ey * nx;
			float l = (float) Math.sqrt(ox * ox + oy * oy + oz * oz);

			if (l < 1.0E-6F) {
				continue;
			}

			boolean outside = true;

			for (int k = 0; k < 4 && outside; k++) {
				int c = other * 12 + k * 3;
				outside = (at[c] - at[a]) * ox + (at[c + 1] - at[a + 1]) * oy + (at[c + 2] - at[a + 2]) * oz > -0.0015F * l;
			}

			if (outside) {
				return true;
			}
		}

		return false;
	}
}
