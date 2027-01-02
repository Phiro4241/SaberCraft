package com.phiro.sabercraft.client.voyage.creature;

import net.minecraft.util.Mth;

/**
 * Phase 34: the bones of a beast: each a turned and moved space of twelve numbers (its x, y and z
 * directions and its place). Everything long lies along its bone's z: a back looks ahead, a leg's
 * bone runs from its joint to the next one, y is its outer (upper) side.
 *
 * <p>Pitch + turns the nose down, yaw + to its left (+x), roll + raises its left side.
 */
final class Bones {
	static final int N = 12;

	final int count;
	final float[] m;

	Bones(int count) {
		this.count = count;
		this.m = new float[count * N];
	}

	/** A bone that stands straight at that place. */
	void one(int bone, float x, float y, float z) {
		float[] m = this.m;
		int o = bone * N;
		m[o] = 1.0F;
		m[o + 1] = 0.0F;
		m[o + 2] = 0.0F;
		m[o + 3] = 0.0F;
		m[o + 4] = 1.0F;
		m[o + 5] = 0.0F;
		m[o + 6] = 0.0F;
		m[o + 7] = 0.0F;
		m[o + 8] = 1.0F;
		m[o + 9] = x;
		m[o + 10] = y;
		m[o + 11] = z;
	}

	/** A child of {@code from} at that place in it, turned as it is. */
	void child(int from, int to, float x, float y, float z) {
		float[] m = this.m;
		int a = from * N;
		int b = to * N;
		float px = m[a] * x + m[a + 3] * y + m[a + 6] * z + m[a + 9];
		float py = m[a + 1] * x + m[a + 4] * y + m[a + 7] * z + m[a + 10];
		float pz = m[a + 2] * x + m[a + 5] * y + m[a + 8] * z + m[a + 11];

		if (a != b) {
			System.arraycopy(m, a, m, b, 9);
		}

		m[b + 9] = px;
		m[b + 10] = py;
		m[b + 11] = pz;
	}

	void pitch(int bone, float degrees) {
		if (degrees != 0.0F) {
			this.turn(bone * N + 3, bone * N + 6, degrees);
		}
	}

	void yaw(int bone, float degrees) {
		if (degrees != 0.0F) {
			this.turn(bone * N + 6, bone * N, degrees);
		}
	}

	void roll(int bone, float degrees) {
		if (degrees != 0.0F) {
			this.turn(bone * N, bone * N + 3, degrees);
		}
	}

	private void turn(int p, int q, float degrees) {
		float[] m = this.m;
		float c = Mth.cos(degrees * Mth.DEG_TO_RAD);
		float s = Mth.sin(degrees * Mth.DEG_TO_RAD);

		for (int i = 0; i < 3; i++) {
			float a = m[p + i];
			float b = m[q + i];
			m[p + i] = a * c + b * s;
			m[q + i] = b * c - a * s;
		}
	}

	/** Larger or smaller from here on (its children too, if they are made afterwards). */
	void scale(int bone, float x, float y, float z) {
		float[] m = this.m;
		int o = bone * N;

		for (int i = 0; i < 3; i++) {
			m[o + i] *= x;
			m[o + 3 + i] *= y;
			m[o + 6 + i] *= z;
		}
	}

	float x(int bone) {
		return this.m[bone * N + 9];
	}

	float y(int bone) {
		return this.m[bone * N + 10];
	}

	float z(int bone) {
		return this.m[bone * N + 11];
	}

	/** Where a point of a bone is: its x, y, z into {@code out}. */
	void point(int bone, float x, float y, float z, float[] out) {
		float[] m = this.m;
		int o = bone * N;
		out[0] = m[o] * x + m[o + 3] * y + m[o + 6] * z + m[o + 9];
		out[1] = m[o + 1] * x + m[o + 4] * y + m[o + 7] * z + m[o + 10];
		out[2] = m[o + 2] * x + m[o + 5] * y + m[o + 8] * z + m[o + 11];
	}

	/** A bone at a that points to b, its y as near to u as can be. Returns how far b is. */
	float aim(int bone, float ax, float ay, float az, float bx, float by, float bz, float ux, float uy, float uz) {
		float[] m = this.m;
		int o = bone * N;
		float zx = bx - ax;
		float zy = by - ay;
		float zz = bz - az;
		float l = Mth.sqrt(zx * zx + zy * zy + zz * zz);

		if (l < 1.0E-5F) {
			zx = 0.0F;
			zy = -1.0F;
			zz = 0.0F;
		} else {
			zx /= l;
			zy /= l;
			zz /= l;
		}

		// x = y cross z.
		float xx = uy * zz - uz * zy;
		float xy = uz * zx - ux * zz;
		float xz = ux * zy - uy * zx;
		float k = Mth.sqrt(xx * xx + xy * xy + xz * xz);

		if (k < 1.0E-5F) {
			xx = Math.abs(zy) > 0.9F ? 1.0F : zz;
			xy = 0.0F;
			xz = Math.abs(zy) > 0.9F ? 0.0F : -zx;
			k = Math.max(1.0E-5F, Mth.sqrt(xx * xx + xz * xz));
		}

		xx /= k;
		xy /= k;
		xz /= k;
		m[o] = xx;
		m[o + 1] = xy;
		m[o + 2] = xz;
		m[o + 3] = zy * xz - zz * xy;
		m[o + 4] = zz * xx - zx * xz;
		m[o + 5] = zx * xy - zy * xx;
		m[o + 6] = zx;
		m[o + 7] = zy;
		m[o + 8] = zz;
		m[o + 9] = ax;
		m[o + 10] = ay;
		m[o + 11] = az;
		return l;
	}

	/**
	 * Two bones from a joint to a goal, bent towards q (a direction): {@code first} and the one after
	 * it. Out of reach they stretch towards it. Returns how much of its reach is used (over 1: too far).
	 */
	float limb(int first, float sx, float sy, float sz, float gx, float gy, float gz, float qx, float qy, float qz, float upper, float lower) {
		float dx = gx - sx;
		float dy = gy - sy;
		float dz = gz - sz;
		float d = Mth.sqrt(dx * dx + dy * dy + dz * dz);
		float used = d / (upper + lower);

		if (d < 1.0E-4F) {
			dy = -1.0F;
			d = 1.0F;
			dx = 0.0F;
			dz = 0.0F;
		}

		dx /= d;
		dy /= d;
		dz /= d;
		float r = Mth.clamp(d, Math.abs(upper - lower) + 0.01F * upper, (upper + lower) * 0.998F);
		float along = (upper * upper - lower * lower + r * r) / (2.0F * r);
		float out = Mth.sqrt(Math.max(0.0F, upper * upper - along * along));
		// Of q only what is square to the way there.
		float dot = qx * dx + qy * dy + qz * dz;
		qx -= dx * dot;
		qy -= dy * dot;
		qz -= dz * dot;
		float l = Mth.sqrt(qx * qx + qy * qy + qz * qz);

		if (l < 1.0E-4F) {
			qx = dy;
			qy = -dx;
			qz = 0.0F;
			l = Math.max(1.0E-4F, Mth.sqrt(qx * qx + qy * qy));
		}

		qx /= l;
		qy /= l;
		qz /= l;
		float kx = sx + dx * along + qx * out;
		float ky = sy + dy * along + qy * out;
		float kz = sz + dz * along + qz * out;
		this.aim(first, sx, sy, sz, kx, ky, kz, qx, qy, qz);
		this.aim(first + 1, kx, ky, kz, sx + dx * r, sy + dy * r, sz + dz * r, qx, qy, qz);
		return used;
	}

	/** Between two bones: {@code to} lies at a place of {@code a}, turned by {@code k} towards how {@code b} is turned. */
	void between(int a, int b, int to, float x, float y, float z, float k) {
		this.child(a, to, x, y, z);
		float[] m = this.m;
		int o = to * N;
		int p = b * N;

		for (int i = 0; i < 9; i++) {
			m[o + i] += (m[p + i] - m[o + i]) * k;
		}

		normal(m, o + 6);
		cross(m, o + 3, o + 6, o);
		normal(m, o);
		cross(m, o + 6, o, o + 3);
	}

	private static void normal(float[] m, int o) {
		float l = Math.max(1.0E-6F, Mth.sqrt(m[o] * m[o] + m[o + 1] * m[o + 1] + m[o + 2] * m[o + 2]));
		m[o] /= l;
		m[o + 1] /= l;
		m[o + 2] /= l;
	}

	private static void cross(float[] m, int x, int y, int z) {
		m[z] = m[x + 1] * m[y + 2] - m[x + 2] * m[y + 1];
		m[z + 1] = m[x + 2] * m[y] - m[x] * m[y + 2];
		m[z + 2] = m[x] * m[y + 1] - m[x + 1] * m[y];
	}
}
