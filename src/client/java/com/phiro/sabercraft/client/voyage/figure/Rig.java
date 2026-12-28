package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;

/**
 * Phase 34: a figure's bones. Each is a turned and moved space of twelve numbers (its x, y and z
 * directions and its place), worked out from a {@link Stance}: hands and feet are put where the
 * stance wants them, arms and legs find their way there; cloth and hair hang from it. While a figure
 * stands upright with hanging arms all bones but the hands' lie straight (x to its left, y up, z ahead).
 */
final class Rig {
	static final int ROOT = 0;
	static final int PELVIS = 1;
	static final int BELLY = 2;
	static final int CHEST = 3;
	static final int HEAD = 4;
	/** Right arm: shoulder pad, upper arm, elbow, forearm, hand; then the left one. */
	static final int PAD_R = 5;
	static final int UPPER_R = 6;
	static final int ELBOW_R = 7;
	static final int FORE_R = 8;
	static final int PALM_R = 9;
	static final int ARM = 5;
	static final int PAD_L = 10;
	static final int UPPER_L = 11;
	static final int ELBOW_L = 12;
	static final int FORE_L = 13;
	static final int PALM_L = 14;
	/** Right leg: thigh, knee, shin, foot; then the left one. */
	static final int THIGH_R = 15;
	static final int KNEE_R = 16;
	static final int SHIN_R = 17;
	static final int FOOT_R = 18;
	static final int LEG = 4;
	static final int THIGH_L = 19;
	static final int KNEE_L = 20;
	static final int SHIN_L = 21;
	static final int FOOT_L = 22;
	/** A skirt's front and back down to the knees, and from there on. */
	static final int SKIRT_F = 23;
	static final int SKIRT_B = 24;
	static final int HEM_F = 25;
	static final int HEM_B = 26;
	/** A coat's front flaps (each goes with its leg). */
	static final int FLAP_R = 27;
	static final int FLAP_L = 28;
	/** A cape's three lengths, a scarf's two ends, long hair's two lengths. */
	static final int CAPE1 = 29;
	static final int CAPE2 = 30;
	static final int CAPE3 = 31;
	static final int SCARF1 = 32;
	static final int SCARF2 = 33;
	static final int HAIR1 = 34;
	static final int HAIR2 = 35;
	/** What dangles from the belt. */
	static final int DANGLE = 36;
	/** The face. */
	static final int EYES = 37;
	static final int LIDS = 38;
	static final int BROW_R = 39;
	static final int BROW_L = 40;
	static final int MOUTH = 41;
	static final int SMILE = 42;
	/** What the right and the left hand hold. */
	static final int ITEM_R = 43;
	static final int ITEM_L = 44;
	/** Where a shawl lies on the right and the left arm: its front goes with an arm that is raised ahead, its back with one drawn back. */
	static final int WRAP_FR = 45;
	static final int WRAP_BR = 46;
	static final int WRAP_FL = 47;
	static final int WRAP_BL = 48;
	/** The flaps of a long coat from the knees on. */
	static final int TAIL_R = 49;
	static final int TAIL_L = 50;
	static final int COUNT = 51;

	static final int N = 12;
	/** How far above a raised thigh a coat's flap lies, as measured before the hips. */
	private static final float LAP = 0.02F;

	final float[] m = new float[COUNT * N];
	/** Which way cloth hangs now (degrees, + is backwards): cape x3, scarf x2, hair x2 and dangling things ahead; then the same sideways. */
	final float[] hang = new float[16];
	/** How far the thing in the hand swings on its handle. */
	float swingX;
	float swingZ;
	/** The second grip of what the right hand holds, in its space. */
	float gripX;
	float gripY;
	float gripZ;
	/** How the things are held: 0 in the fist, 1 hanging from it, 2 between both hands, 3 before the chest, 4 at the face, 5 on the back. */
	int carryR;
	int carryL;
	/** How far a thing between both hands is tilted to the eyes (degrees). */
	float tilt;
	/** Where a thing at the chest or the face is (a place of a stance), for the right hand's. */
	float atX;
	float atY;
	float atZ;
	/** Everything lies on its back or belly (cloth lies flat too). */
	boolean lying;

	private final float[] t = new float[6];

	// --- Turning and moving ----------------------------------------------------------------------------

	static void one(float[] m, int o, float x, float y, float z) {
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

	/** A child of {@code from} at that place in it. */
	static void child(float[] m, int from, int to, float x, float y, float z) {
		int a = from * N;
		int b = to * N;
		System.arraycopy(m, a, m, b, 9);
		m[b + 9] = m[a] * x + m[a + 3] * y + m[a + 6] * z + m[a + 9];
		m[b + 10] = m[a + 1] * x + m[a + 4] * y + m[a + 7] * z + m[a + 10];
		m[b + 11] = m[a + 2] * x + m[a + 5] * y + m[a + 8] * z + m[a + 11];
	}

	static void pitch(float[] m, int bone, float degrees) {
		if (degrees != 0.0F) {
			turn(m, bone * N + 3, bone * N + 6, degrees);
		}
	}

	static void yaw(float[] m, int bone, float degrees) {
		if (degrees != 0.0F) {
			turn(m, bone * N + 6, bone * N, degrees);
		}
	}

	static void roll(float[] m, int bone, float degrees) {
		if (degrees != 0.0F) {
			turn(m, bone * N, bone * N + 3, degrees);
		}
	}

	private static void turn(float[] m, int p, int q, float degrees) {
		float c = Mth.cos(degrees * Mth.DEG_TO_RAD);
		float s = Mth.sin(degrees * Mth.DEG_TO_RAD);

		for (int i = 0; i < 3; i++) {
			float a = m[p + i];
			float b = m[q + i];
			m[p + i] = a * c + b * s;
			m[q + i] = b * c - a * s;
		}
	}

	private static void scale(float[] m, int axis, float k) {
		m[axis] *= k;
		m[axis + 1] *= k;
		m[axis + 2] *= k;
	}

	private static float normal(float[] m, int o) {
		float l = Mth.sqrt(m[o] * m[o] + m[o + 1] * m[o + 1] + m[o + 2] * m[o + 2]);

		if (l > 1.0E-6F) {
			m[o] /= l;
			m[o + 1] /= l;
			m[o + 2] /= l;
		}

		return l;
	}

	/** z = x cross y. */
	private static void cross(float[] m, int x, int y, int z) {
		m[z] = m[x + 1] * m[y + 2] - m[x + 2] * m[y + 1];
		m[z + 1] = m[x + 2] * m[y] - m[x] * m[y + 2];
		m[z + 2] = m[x] * m[y + 1] - m[x + 1] * m[y];
	}

	// --- The body ----------------------------------------------------------------------------------------

	void solve(Stance s, Build b) {
		float[] m = this.m;
		float[] v = s.v;
		float legK = b.leg / Build.HIP;
		one(m, 0, 0.0F, 0.0F, 0.0F);
		one(m, PELVIS * N, v[Stance.HIP_X] * legK, b.leg + v[Stance.HIP_Y] * legK, v[Stance.HIP_Z] * legK);
		yaw(m, PELVIS, v[Stance.HIP_YAW]);
		pitch(m, PELVIS, v[Stance.HIP_PITCH]);
		roll(m, PELVIS, v[Stance.HIP_ROLL]);
		child(m, PELVIS, BELLY, 0.0F, b.torso * 0.12F, 0.0F);
		yaw(m, BELLY, v[Stance.BACK_YAW] * 0.4F);
		pitch(m, BELLY, v[Stance.BACK_PITCH] * 0.45F);
		roll(m, BELLY, v[Stance.BACK_ROLL] * 0.5F);
		child(m, BELLY, CHEST, 0.0F, b.torso * 0.3F, 0.0F);
		yaw(m, CHEST, v[Stance.BACK_YAW] * 0.6F);
		pitch(m, CHEST, v[Stance.BACK_PITCH] * 0.55F);
		roll(m, CHEST, v[Stance.BACK_ROLL] * 0.5F);
		child(m, CHEST, HEAD, 0.0F, b.torso * 0.58F + b.neck, b.poke);
		// (Turned as on an upright neck, or a face over the shoulder of a bent back would hang to one side.)
		float bent = Mth.clamp(v[Stance.HIP_PITCH] + v[Stance.BACK_PITCH], -40.0F, 40.0F);
		pitch(m, HEAD, -bent);
		yaw(m, HEAD, v[Stance.HEAD_YAW]);
		pitch(m, HEAD, bent + v[Stance.HEAD_PITCH]);
		roll(m, HEAD, v[Stance.HEAD_ROLL]);
		this.face(v, b);

		for (int side = -1; side <= 1; side += 2) {
			this.leg(v, b, side, legK);
		}

		this.arm(v, b, -1, 0.0F);
		this.item(ITEM_R, PALM_R, this.carryR);

		if (this.carryR >= 3) {
			int bone = this.carryR == 4 ? HEAD : CHEST;
			float up = bone == HEAD ? b.leg + b.torso + b.neck : b.leg + b.torso * 0.42F;
			float side = this.carryR == 5 ? -1.0F : 1.0F;
			child(m, bone, ITEM_R, fitX(this.atX, b), fitY(this.atY, b) - up, side * fitZ(this.atZ * side, b));
		}

		this.arm(v, b, 1, v[Stance.BOTH]);
		this.item(ITEM_L, PALM_L, this.carryL);

		if (this.carryR == 2) {
			// Between the hands: turned as the chest is, held level.
			int a = PALM_R * N + 9;
			int c = PALM_L * N + 9;
			System.arraycopy(m, CHEST * N, m, ITEM_R * N, 9);
			pitch(m, ITEM_R, -this.lean(CHEST) * 0.8F - this.tilt);

			for (int i = 0; i < 3; i++) {
				m[ITEM_R * N + 9 + i] = (m[a + i] + m[c + i]) * 0.5F;
			}
		}

		this.cloth(v, b);
	}

	/** How far a bone leans forward (degrees). */
	float lean(int bone) {
		return (float) Math.atan2(this.m[bone * N + 5], this.m[bone * N + 4]) * Mth.RAD_TO_DEG;
	}

	private void face(float[] v, Build b) {
		float[] m = this.m;
		float k = b.headW / 0.21F;
		child(m, HEAD, EYES, Mth.clamp(v[Stance.GAZE_X], -1.0F, 1.0F) * 0.014F * k, Mth.clamp(v[Stance.GAZE_Y], -1.0F, 1.0F) * 0.008F * k, 0.0F);
		child(m, HEAD, LIDS, 0.0F, 0.0F, 0.0F);
		float brow = Mth.clamp(v[Stance.BROW], -1.0F, 1.0F);

		for (int side = -1; side <= 1; side += 2) {
			int bone = side < 0 ? BROW_R : BROW_L;
			child(m, HEAD, bone, side * b.headW * 0.42F, b.headH * 0.615F + (brow > 0.0F ? brow * 0.022F : brow * 0.012F) * k, 0.0F);
			roll(m, bone, side * (brow < 0.0F ? -brow * 16.0F : -brow * 5.0F) - side * 2.5F);
		}

		child(m, HEAD, MOUTH, 0.0F, 0.0F, 0.0F);
		child(m, HEAD, SMILE, 0.0F, Mth.clamp(v[Stance.SMILE], -1.0F, 1.0F) * 0.011F * k, 0.0F);
	}

	/** A bone at the shoulder between its pad (0) and the upper arm (1). */
	private void wrap(int pad, int upper, int bone, float k) {
		float[] m = this.m;
		int o = bone * N;

		for (int i = 0; i < 3; i++) {
			m[o + 3 + i] = m[pad + 3 + i] + (m[upper + 3 + i] - m[pad + 3 + i]) * k;
			m[o + 6 + i] = m[pad + 6 + i];
			m[o + 9 + i] = m[pad + 9 + i];
		}

		normal(m, o + 3);
		cross(m, o + 3, o + 6, o);
		normal(m, o);
		cross(m, o, o + 3, o + 6);
	}

	/** A place of a stance fitted to this body, relative to where the chest is when it stands. */
	private static float fitX(float x, Build b) {
		float a = Math.abs(x);
		float r = a <= Build.SHOULDER_X ? a * b.shoulderX() / Build.SHOULDER_X : b.shoulderX() + (a - Build.SHOULDER_X) * b.reach();
		return x < 0.0F ? -r : r;
	}

	private static float fitY(float y, Build b) {
		float shoulder = b.shoulderY();

		if (y <= Build.HIP) {
			return y * b.leg / Build.HIP;
		} else if (y <= Build.SHOULDER) {
			return b.leg + (y - Build.HIP) / (Build.SHOULDER - Build.HIP) * (shoulder - b.leg);
		} else if (y <= Build.TOP) {
			return shoulder + (y - Build.SHOULDER) / (Build.TOP - Build.SHOULDER) * (b.height() - shoulder);
		}

		return b.height() + (y - Build.TOP) * b.reach();
	}

	private static float fitZ(float z, Build b) {
		return z * b.reach() + Mth.clamp(z / 0.15F, -1.0F, 1.0F) * (Math.max(b.chestD, b.bellyD) - 0.125F);
	}

	/** An arm; the left one is drawn by {@code both} to the second grip of what the right one holds. */
	/** Moves the point kept in {@code t} out of a (rounded) box fastened to a bone, straight away from its middle. */
	private void round(int bone, float w, float y0, float y1, float d) {
		float[] m = this.m;
		float[] t = this.t;
		int o = bone * N;
		float dx = t[0] - m[o + 9];
		float dy = t[1] - m[o + 10];
		float dz = t[2] - m[o + 11];
		float middle = (y0 + y1) * 0.5F;
		float half = (y1 - y0) * 0.5F;
		float x = (m[o] * dx + m[o + 1] * dy + m[o + 2] * dz) / w;
		float y = (m[o + 3] * dx + m[o + 4] * dy + m[o + 5] * dz - middle) / half;
		float z = (m[o + 6] * dx + m[o + 7] * dy + m[o + 8] * dz) / d;
		float in = (float) Math.pow(x * x * x * x * x * x + y * y * y * y * y * y + z * z * z * z * z * z, 1.0 / 6.0);

		if (in >= 1.0F || in < 0.2F) {
			return;
		}

		x *= w / in;
		y = y * half / in + middle;
		z *= d / in;
		t[0] = m[o] * x + m[o + 3] * y + m[o + 6] * z + m[o + 9];
		t[1] = m[o + 1] * x + m[o + 4] * y + m[o + 7] * z + m[o + 10];
		t[2] = m[o + 2] * x + m[o + 5] * y + m[o + 8] * z + m[o + 11];
	}

	private void arm(float[] v, Build b, int side, float both) {
		float[] m = this.m;
		int h = Stance.hand(side);
		int pad = side < 0 ? PAD_R : PAD_L;
		float chestY = b.leg + b.torso * 0.42F;
		float sx = side * b.shoulderX();
		float sy = b.shoulderY();
		int c = CHEST * N;
		float shrug = v[side < 0 ? Stance.SHRUG_R : Stance.SHRUG_L];
		child(m, CHEST, pad, sx, sy - chestY + shrug, 0.0F);
		int s = pad * N + 9;
		// Where the hand goes: with the chest, the floor, the head, or hanging from the shoulder.
		float floor = v[h + Stance.FLOOR];
		float face = v[h + Stance.FACE];
		float hang = v[h + Stance.HANG];
		float with = 1.0F - floor - face - hang;
		float x = fitX(v[h], b);
		float y = fitY(v[h + 1], b);
		float z = fitZ(v[h + 2], b);
		float px = 0.0F;
		float py = 0.0F;
		float pz = 0.0F;

		if (with != 0.0F) {
			float cy = y - chestY;
			px += with * (m[c] * x + m[c + 3] * cy + m[c + 6] * z + m[c + 9]);
			py += with * (m[c + 1] * x + m[c + 4] * cy + m[c + 7] * z + m[c + 10]);
			pz += with * (m[c + 2] * x + m[c + 5] * cy + m[c + 8] * z + m[c + 11]);
		}

		if (floor != 0.0F) {
			px += floor * v[h];
			py += floor * v[h + 1];
			pz += floor * v[h + 2];
		}

		if (face != 0.0F) {
			int o = HEAD * N;
			float hy = y - (b.leg + b.torso + b.neck);
			px += face * (m[o] * x + m[o + 3] * hy + m[o + 6] * z + m[o + 9]);
			py += face * (m[o + 1] * x + m[o + 4] * hy + m[o + 7] * z + m[o + 10]);
			pz += face * (m[o + 2] * x + m[o + 5] * hy + m[o + 8] * z + m[o + 11]);
		}

		// (Upright: turned as the shoulders are, but not bent with them.)
		float ux = m[c];
		float uz = m[c + 2];
		float ul = Math.max(1.0E-4F, Mth.sqrt(ux * ux + uz * uz));
		ux /= ul;
		uz /= ul;

		if (hang != 0.0F) {
			float dx = x - sx;
			float dy = y - sy;
			px += hang * (m[s] + ux * dx - uz * z);
			py += hang * (m[s + 1] + dy);
			pz += hang * (m[s + 2] + uz * dx + ux * z);
		}

		if (both > 0.0F) {
			int o = ITEM_R * N;
			px += both * (m[o] * this.gripX + m[o + 3] * this.gripY + m[o + 6] * this.gripZ + m[o + 9] - px);
			py += both * (m[o + 1] * this.gripX + m[o + 4] * this.gripY + m[o + 7] * this.gripZ + m[o + 10] - py);
			pz += both * (m[o + 2] * this.gripX + m[o + 5] * this.gripY + m[o + 8] * this.gripZ + m[o + 11] - pz);
		}

		if (both < 0.5F) {
			// (Whatever a hand is on its way to: it goes round the trunk and the head, not through them.)
			float half = v[h + Stance.OPEN] > 0.5F ? b.handW * 0.72F : b.handW;
			float[] t = this.t;
			t[0] = px;
			t[1] = py;
			t[2] = pz;
			this.round(CHEST, b.chestW + half * 0.6F, -b.torso * 0.42F, b.torso * 0.5F, b.chestD + half * 0.6F);
			this.round(HEAD, b.headW + half, -half, b.headH + half, b.headD + half);
			px = t[0];
			py = t[1];
			pz = t[2];
		}

		// The elbow's side, turned with the chest.
		float ex = v[h + Stance.EX];
		float ey = v[h + Stance.EY];
		float ez = v[h + Stance.EZ];
		float qx = m[c] * ex + m[c + 3] * ey + m[c + 6] * ez;
		float qy = m[c + 1] * ex + m[c + 4] * ey + m[c + 7] * ez;
		float qz = m[c + 2] * ex + m[c + 5] * ey + m[c + 8] * ez;
		int upper = side < 0 ? UPPER_R : UPPER_L;
		this.bend(m[s], m[s + 1], m[s + 2], px, py, pz, qx, qy, qz, b.upper, b.fore, upper, -1);
		// The shoulder's pad: between the chest and the arm.
		int p = pad * N;
		int u = upper * N;

		for (int i = 0; i < 3; i++) {
			m[p + 3 + i] = m[c + 3 + i] * 0.62F + m[u + 3 + i] * 0.38F;
		}

		normal(m, p + 3);
		cross(m, p, p + 3, p + 6);
		normal(m, p + 6);
		cross(m, p + 3, p + 6, p);
		// (How far the arm is raised ahead of the chest.)
		float raised = -(m[u + 3] * m[c + 6] + m[u + 4] * m[c + 7] + m[u + 5] * m[c + 8]);
		this.wrap(p, u, side < 0 ? WRAP_FR : WRAP_FL, Motion.step(-0.06F, 0.3F, raised) * 0.82F);
		this.wrap(p, u, side < 0 ? WRAP_BR : WRAP_BL, Motion.step(-0.06F, 0.3F, -raised) * 0.82F);
		// The hand: as the forearm runs, or as the stance wants it.
		int fore = upper + 2;
		int palm = upper + 3;
		int f = fore * N;
		int w = palm * N;
		float wrist = v[h + Stance.WRIST];
		m[w + 9] = m[f + 9] - m[f + 3] * b.fore;
		m[w + 10] = m[f + 10] - m[f + 4] * b.fore;
		m[w + 11] = m[f + 11] - m[f + 5] * b.fore;

		for (int i = 0; i < 3; i++) {
			m[w + 6 + i] = -m[f + 3 + i];
			m[w + 3 + i] = m[f + 6 + i];
		}

		if (wrist > 0.001F) {
			for (int k = 0; k < 2; k++) {
				float ax = v[h + Stance.FX + k * 3];
				float ay = v[h + Stance.FY + k * 3];
				float az = v[h + Stance.FZ + k * 3];
				int to = w + (k == 0 ? 6 : 3);

				for (int i = 0; i < 3; i++) {
					float turned = with * (m[c + i] * ax + m[c + 3 + i] * ay + m[c + 6 + i] * az) + floor * (i == 0 ? ax : i == 1 ? ay : az)
							+ face * (m[HEAD * N + i] * ax + m[HEAD * N + 3 + i] * ay + m[HEAD * N + 6 + i] * az)
							+ hang * (i == 0 ? ux * ax - uz * az : i == 1 ? ay : uz * ax + ux * az);
					m[to + i] += (turned - m[to + i]) * wrist;
				}
			}
		}

		normal(m, w + 6);
		cross(m, w + 3, w + 6, w);

		if (normal(m, w) < 1.0E-3F) {
			m[w] = m[f];
			m[w + 1] = m[f + 1];
			m[w + 2] = m[f + 2];
		}

		cross(m, w + 6, w, w + 3);
	}

	/** What a hand holds: as the fist is turned, or hanging from it. */
	private void item(int item, int palm, int carry) {
		System.arraycopy(this.m, palm * N, this.m, item * N, N);

		if (carry == 1) {
			float[] m = this.m;
			int o = item * N;
			float fx = m[CHEST * N + 6];
			float fz = m[CHEST * N + 8];
			float l = Math.max(1.0E-4F, Mth.sqrt(fx * fx + fz * fz));
			float x = m[o + 9];
			float y = m[o + 10];
			float z = m[o + 11];
			one(m, o, x, y, z);
			m[o] = fz / l;
			m[o + 2] = -fx / l;
			m[o + 6] = fx / l;
			m[o + 8] = fz / l;
			pitch(m, item, this.swingX);
			roll(m, item, this.swingZ);
		}
	}

	private void leg(float[] v, Build b, int side, float legK) {
		float[] m = this.m;
		int f = Stance.foot(side);
		int thigh = side < 0 ? THIGH_R : THIGH_L;
		int foot = thigh + 3;
		int p = PELVIS * N;
		float hx = side * b.hipJoint();
		float ax = m[p] * hx + m[p + 9];
		float ay = m[p + 1] * hx + m[p + 10];
		float az = m[p + 2] * hx + m[p + 11];
		float ankle = Build.ANKLE * b.footL / 0.24F;
		float x = v[f] * b.feet / 0.115F;
		float y = ankle + (v[f + 1] - Build.ANKLE) * legK;
		float z = v[f + 2] * legK;
		float toe = v[f + Stance.YAW];
		float turn = (toe * 0.7F - side * -v[f + Stance.KNEE]) * Mth.DEG_TO_RAD;
		float kx = Mth.sin(turn);
		float kz = Mth.cos(turn);
		// Which way the knee goes: ahead of the hips (up when they lie).
		float qx = m[p] * kx + m[p + 6] * kz;
		float qy = m[p + 1] * kx + m[p + 7] * kz;
		float qz = m[p + 2] * kx + m[p + 8] * kz;
		float half = (b.leg - ankle) * 0.5F;
		int shin = (thigh + 2) * N;
		float more = 1.0F + v[f + Stance.LONG];
		this.bend(ax, ay, az, x, y, z, qx, qy, qz, half, half * more, thigh, 1);
		scale(m, shin + 3, more);
		one(m, foot * N, m[shin + 9] - m[shin + 3] * half, m[shin + 10] - m[shin + 4] * half, m[shin + 11] - m[shin + 5] * half);
		yaw(m, foot, toe);
		pitch(m, foot, v[f + Stance.PITCH]);
	}

	/**
	 * Two lengths from a joint to a goal, bent towards q in the middle: fills the bones {@code first}
	 * (the upper length), {@code first + 1} (the joint in the middle, turned half way, for a clean
	 * bend) and {@code first + 2} (the lower length). {@code way}: -1 an arm (it bends forwards), 1 a leg.
	 */
	private void bend(float ax, float ay, float az, float bx, float by, float bz, float qx, float qy, float qz, float l1, float l2, int first, int way) {
		float[] m = this.m;
		float dx = bx - ax;
		float dy = by - ay;
		float dz = bz - az;
		float d = Mth.sqrt(dx * dx + dy * dy + dz * dz);
		float most = (l1 + l2) * 0.9985F;
		float least = Math.abs(l1 - l2) + (l1 + l2) * 0.16F;

		if (d < 1.0E-5F) {
			dy = -1.0F;
			d = 1.0F;
		}

		dx /= d;
		dy /= d;
		dz /= d;
		d = Mth.clamp(d, least, most);
		float dot = qx * dx + qy * dy + qz * dz;
		qx -= dot * dx;
		qy -= dot * dy;
		qz -= dot * dz;
		float ql = Mth.sqrt(qx * qx + qy * qy + qz * qz);

		if (ql < 1.0E-4F) {
			// (Straight at the elbow's side: any side will do.)
			qx = dy;
			qy = -dx;
			qz = 0.0F;
			ql = Math.max(1.0E-4F, Mth.sqrt(qx * qx + qy * qy));
		}

		qx /= ql;
		qy /= ql;
		qz /= ql;
		float along = (l1 * l1 - l2 * l2 + d * d) / (2.0F * d);
		float off = Mth.sqrt(Math.max(0.0F, l1 * l1 - along * along));
		float mx = ax + dx * along + qx * off;
		float my = ay + dy * along + qy * off;
		float mz = az + dz * along + qz * off;
		float a = along / l1;
		float o = off / l1;
		int u = first * N;
		int j = u + N;
		int l = j + N;
		// The upper length: y back to the joint it comes from, z to the side the bend opens to (an arm: ahead).
		m[u + 3] = -(dx * a + qx * o);
		m[u + 4] = -(dy * a + qy * o);
		m[u + 5] = -(dz * a + qz * o);
		m[u + 6] = way * (qx * a - dx * o);
		m[u + 7] = way * (qy * a - dy * o);
		m[u + 8] = way * (qz * a - dz * o);
		cross(m, u + 3, u + 6, u);
		m[u + 9] = ax;
		m[u + 10] = ay;
		m[u + 11] = az;
		m[l + 3] = (mx - (ax + dx * d)) / l2;
		m[l + 4] = (my - (ay + dy * d)) / l2;
		m[l + 5] = (mz - (az + dz * d)) / l2;
		normal(m, l + 3);
		System.arraycopy(m, u, m, l, 3);
		cross(m, l, l + 3, l + 6);
		m[l + 9] = mx;
		m[l + 10] = my;
		m[l + 11] = mz;
		System.arraycopy(m, u, m, j, 3);

		for (int i = 0; i < 3; i++) {
			m[j + 3 + i] = m[u + 3 + i] + m[l + 3 + i];
			m[j + 9 + i] = m[l + 9 + i];
		}

		float half = normal(m, j + 3) * 0.5F;
		cross(m, j, j + 3, j + 6);
		// The cut across a bent limb is longer than across a straight one.
		scale(m, j + 6, Math.min(1.42F, 1.0F / Math.max(0.3F, half)));
	}

	// --- Cloth ---------------------------------------------------------------------------------------------

	/** How far a leg's length swings ahead of the hips' upright (degrees). */
	private float ahead(int from, int to, float left) {
		float dx = this.m[to * N + 9] - this.m[from * N + 9];
		float dy = this.m[to * N + 10] - this.m[from * N + 10];
		float dz = this.m[to * N + 11] - this.m[from * N + 11];
		int p = PELVIS * N;
		// (Ahead as the hips are turned.)
		float z = dx * this.m[p + 6] + dy * this.m[p + 7] + dz * this.m[p + 8];
		float y = dx * this.m[p + 3] + dy * this.m[p + 4] + dz * this.m[p + 5];
		return (float) Math.atan2(z, -y + left) * Mth.RAD_TO_DEG;
	}

	/** The same for a shin; one that lies crossed before them goes to the side, and the cloth hangs down from the knee. */
	private float shin(int knee, int foot) {
		return this.ahead(knee, foot, 0.0F) * Mth.clamp((0.75F - this.across(knee, foot)) / 0.25F, 0.0F, 1.0F);
	}

	/** How much of a shin's length goes to the side. */
	private float across(int knee, int foot) {
		float dx = this.m[foot * N + 9] - this.m[knee * N + 9];
		float dy = this.m[foot * N + 10] - this.m[knee * N + 10];
		float dz = this.m[foot * N + 11] - this.m[knee * N + 11];
		return Math.abs(this.aside(foot) - this.aside(knee)) / Math.max(0.01F, Mth.sqrt(dx * dx + dy * dy + dz * dz));
	}

	/** How far a joint is to the left of the hips' middle. */
	private float aside(int bone) {
		int p = PELVIS * N;
		int o = bone * N + 9;
		return (this.m[o] - this.m[p + 9]) * this.m[p] + (this.m[o + 1] - this.m[p + 10]) * this.m[p + 1] + (this.m[o + 2] - this.m[p + 11]) * this.m[p + 2];
	}

	/** How much closer to the leg the cloth before the hips lies when the thigh is raised so far (degrees). */
	private static float lay(Build b, float thigh) {
		float lay = b.thighW + LAP - b.hipD - b.torso * 0.1F * Mth.sin(thigh * Mth.DEG_TO_RAD);
		return Math.min(0.0F, lay) * Motion.step(25.0F, 80.0F, thigh);
	}

	/**
	 * A front flap of a coat: it goes with its leg. Over a raised thigh it lies on it (and not as far from it as it hangs before
	 * the hips), and from the knee on it falls down before the shin; on the floor, with the knees drawn up, those go outwards, and
	 * the flap with them.
	 */
	private void flap(Build b, int flap, int tail, float thigh, float shin, float wide, float drag) {
		float[] m = this.m;
		float rise = b.torso * 0.1F;
		float up = Motion.step(25.0F, 80.0F, thigh);
		float turn = thigh * Mth.lerp(up, 0.9F, 1.0F) - drag * 0.3F;
		child(m, PELVIS, flap, 0.0F, rise, 0.0F);
		pitch(m, flap, -turn);
		child(m, flap, flap, 0.0F, 0.0F, lay(b, turn));
		scale(m, flap * N, Mth.lerp(Motion.step(95.0F, 115.0F, thigh), 1.0F, Mth.clamp(wide, 1.0F, 1.7F)));
		child(m, flap, tail, 0.0F, -b.leg * 0.47F - rise, 0.0F);
		pitch(m, tail, Mth.clamp(turn - Math.max(shin, -8.0F - drag * 0.4F) + Mth.clamp((thigh - 30.0F) / 60.0F, 0.0F, 1.0F) * 26.0F, 0.0F, 150.0F));
		child(m, tail, tail, 0.0F, 0.0F, 0.02F * up);
	}

	private void cloth(float[] v, Build b) {
		float[] m = this.m;
		float[] h = this.hang;
		// A skirt: its front before the foremost thigh, its back behind the other; below the knees the shins.
		float right = this.ahead(THIGH_R, KNEE_R, 0.0F);
		float left = this.ahead(THIGH_L, KNEE_L, 0.0F);
		float front = Math.max(right, left);
		float back = Math.min(right, left);
		float drag = h[0] * 0.35F;
		float knee = b.leg * 0.47F;
		float rise = b.torso * 0.1F;
		// (It goes with the knees sideways, and spreads when they are apart.)
		float kr = this.aside(KNEE_R);
		float kl = this.aside(KNEE_L);
		float aside = (kr + kl) * 0.4F;
		float wide = Mth.clamp((Math.max(kl - aside, aside - kr) + b.shinW + 0.02F) / (b.hipW + 0.014F), 1.0F, 1.6F);
		child(m, PELVIS, SKIRT_F, aside, rise, 0.0F);
		child(m, PELVIS, SKIRT_B, aside, rise, 0.0F);
		scale(m, SKIRT_F * N, wide);
		scale(m, SKIRT_B * N, wide);
		pitch(m, SKIRT_F, -Math.max(front * 0.96F - 1.0F, -drag * 0.4F));
		// (Legs crossed on the floor lie higher where the shins meet.)
		float crossed = Mth.clamp((Math.max(this.across(KNEE_R, FOOT_R), this.across(KNEE_L, FOOT_L)) - 0.5F) / 0.25F, 0.0F, 1.0F);
		child(m, SKIRT_F, SKIRT_F, 0.0F, 0.0F, lay(b, front) * (1.0F - crossed));
		pitch(m, SKIRT_B, -Math.min(back * 0.96F + 1.0F, 6.0F - drag + Math.max(0.0F, back)));
		float fr = this.aside(FOOT_R);
		float fl = this.aside(FOOT_L);
		float low = Mth.clamp((Math.max(fl - aside, aside - fr) + b.shinW + 0.03F) / ((b.hipW + 0.03F) * wide), 1.0F, 1.5F);
		child(m, SKIRT_F, HEM_F, 0.0F, -knee - rise, 0.0F);
		child(m, SKIRT_B, HEM_B, 0.0F, -knee - rise, 0.0F);
		scale(m, HEM_F * N, low);
		scale(m, HEM_B * N, low);
		float shinR = this.shin(KNEE_R, FOOT_R);
		float shinL = this.shin(KNEE_L, FOOT_L);
		float f = Math.max(shinR, shinL);
		float k = Math.min(shinR, shinL);
		// (Over raised knees the cloth falls down before the shins, it does not stand out.)
		float over = Mth.clamp((front - 30.0F) / 60.0F, 0.0F, 1.0F) * 21.0F;
		pitch(m, HEM_F, Math.max(front * 0.96F - 1.0F, -drag * 0.4F) - Math.max(f, -8.0F - drag * 0.4F) + over);
		pitch(m, HEM_B, Math.min(back * 0.96F + 1.0F, 6.0F - drag + Math.max(0.0F, back)) - Math.min(k * 0.9F, 4.0F - drag + Math.max(0.0F, k)));
		this.flap(b, FLAP_R, TAIL_R, right, shinR, (b.shinW + 0.03F - kr) / (b.hipW + 0.02F), drag);
		this.flap(b, FLAP_L, TAIL_L, left, shinL, (b.shinW + 0.03F + kl) / (b.hipW + 0.02F), drag);
		// A cape hangs down from the shoulders, over the back; so does long hair.
		float chest = this.lean(CHEST);
		float head = this.lean(HEAD);
		child(m, CHEST, CAPE1, 0.0F, b.torso * 0.56F, -b.chestD - 0.012F);
		float one = this.lying ? 0.0F : Math.max(h[0], chest + 1.0F) - chest;
		pitch(m, CAPE1, one);
		roll(m, CAPE1, h[8] * 0.6F);
		child(m, CAPE1, CAPE2, 0.0F, -b.torso * 0.5F, 0.0F);
		float two = this.lying ? 0.0F : Math.max(h[1], -back * 0.35F + 2.0F) - one - chest;
		pitch(m, CAPE2, Mth.clamp(two, -55.0F, 60.0F));
		roll(m, CAPE2, h[9] * 0.5F);
		child(m, CAPE2, CAPE3, 0.0F, -b.torso * 0.5F, 0.0F);
		float three = this.lying ? 0.0F : Math.max(h[2], -back * 0.55F + 2.0F) - one - two - chest;
		pitch(m, CAPE3, Mth.clamp(three, -45.0F, 50.0F));
		roll(m, CAPE3, h[10] * 0.5F);
		child(m, CHEST, SCARF1, 0.0F, b.torso * 0.55F, 0.0F);
		pitch(m, SCARF1, this.lying ? 0.0F : Math.max(h[3], chest) - chest);
		roll(m, SCARF1, h[11]);
		child(m, SCARF1, SCARF2, 0.0F, -b.torso * 0.32F, 0.0F);
		pitch(m, SCARF2, this.lying ? 0.0F : h[4] - Math.max(h[3], chest));
		roll(m, SCARF2, h[12]);
		child(m, HEAD, HAIR1, 0.0F, b.headH * 0.5F, -b.headD);
		float hairOne = this.lying ? 0.0F : Mth.clamp(Math.max(h[5], Math.min(head, chest) - 2.0F) - head, -50.0F, 70.0F);
		pitch(m, HAIR1, hairOne);
		roll(m, HAIR1, h[13]);
		child(m, HAIR1, HAIR2, 0.0F, -b.headH * 0.62F, 0.0F);
		pitch(m, HAIR2, this.lying ? 0.0F : Mth.clamp(Math.max(h[6], chest) - hairOne - head, -50.0F, 60.0F));
		roll(m, HAIR2, h[14]);
		child(m, PELVIS, DANGLE, 0.0F, b.torso * 0.08F, 0.0F);
		pitch(m, DANGLE, this.lying ? 0.0F : h[7] - this.lean(PELVIS) - Math.max(0.0F, Math.max(right, left) - 30.0F));
	}
}
