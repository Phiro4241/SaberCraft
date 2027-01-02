package com.phiro.sabercraft.client.voyage.figure;

/**
 * Phase 34: how a figure holds itself in one moment: a row of numbers that can be blended. Places
 * are those of a person 1.8 blocks tall who stands (x to their left, y up from the floor, z ahead);
 * {@link Rig} fits them to the body at hand. Angles are degrees: pitch + is forward (down for the
 * head), yaw + to the left, roll + to the right.
 */
final class Stance {
	/** The hips: moved from where they are standing, and turned. */
	static final int HIP_X = 0;
	static final int HIP_Y = 1;
	static final int HIP_Z = 2;
	static final int HIP_PITCH = 3;
	static final int HIP_YAW = 4;
	static final int HIP_ROLL = 5;
	/** The back, bent from the hips to the shoulders. */
	static final int BACK_PITCH = 6;
	static final int BACK_YAW = 7;
	static final int BACK_ROLL = 8;
	/** The head on the neck. */
	static final int HEAD_PITCH = 9;
	static final int HEAD_YAW = 10;
	static final int HEAD_ROLL = 11;
	/** The shoulders raised (blocks): right, left; how much of the actor's own look the head follows (0..1). */
	static final int SHRUG_R = 12;
	static final int SHRUG_L = 13;
	static final int LOOK = 14;
	/** The face: brows up (+) or knitted (-), a smile (+) or the opposite, the mouth open 0..1, the lids closed 0..1, the eyes aside and up. */
	static final int BROW = 15;
	static final int SMILE = 16;
	static final int MOUTH = 17;
	static final int LIDS = 18;
	static final int GAZE_X = 19;
	static final int GAZE_Y = 20;
	/** How firmly the left hand holds on to the second grip of what the right hand holds (0..1). */
	static final int BOTH = 21;
	/** How far the thing in the hand is held as {@link #WRIST} says, not as the arm runs. */
	static final int SPARE = 22;

	/** The hands: right, then left; what each has. */
	static final int HAND_R = 23;
	static final int HAND = 17;
	static final int HAND_L = HAND_R + HAND;
	/** Where the hand is; how much that place belongs to the floor (not to the chest), to the head. */
	static final int X = 0;
	static final int Y = 1;
	static final int Z = 2;
	static final int FLOOR = 3;
	static final int FACE = 4;
	/** Which way the elbow points. */
	static final int EX = 5;
	static final int EY = 6;
	static final int EZ = 7;
	/** Which way the fingers point, which way the thumb (a rod held runs that way), how much that counts (else: as the forearm runs). */
	static final int FX = 8;
	static final int FY = 9;
	static final int FZ = 10;
	static final int UX = 11;
	static final int UY = 12;
	static final int UZ = 13;
	static final int WRIST = 14;
	/** The fingers: 0 a fist, 1 stretched out. */
	static final int OPEN = 15;
	/** How far the arm hangs from its shoulder as it is (upright, however the back is bent), not from the chest. */
	static final int HANG = 16;

	/** The feet: right, then left: the ankle's place, the foot's pitch (+ toes down) and yaw, which way the knee points (degrees outwards). */
	static final int FOOT_R = HAND_L + HAND;
	static final int FOOT = 7;
	static final int FOOT_L = FOOT_R + FOOT;
	static final int PITCH = 3;
	static final int YAW = 4;
	static final int KNEE = 5;
	/** How much longer the shin is than when standing (a share): on a chair, which is made for longer legs. */
	static final int LONG = 6;

	static final int SIZE = FOOT_L + FOOT;

	final float[] v = new float[SIZE];

	void set(Stance other) {
		System.arraycopy(other.v, 0, this.v, 0, SIZE);
	}

	/** Towards another stance by {@code k}. */
	void toward(Stance other, float k) {
		for (int i = 0; i < SIZE; i++) {
			this.v[i] += (other.v[i] - this.v[i]) * k;
		}
	}

	void add(int channel, float value) {
		this.v[channel] += value;
	}

	static int hand(int side) {
		return side < 0 ? HAND_R : HAND_L;
	}

	static int foot(int side) {
		return side < 0 ? FOOT_R : FOOT_L;
	}

	/** Puts a hand somewhere beside the chest; {@code x} is outwards (+) from the body's middle to that hand's side. */
	Stance hand(int side, float x, float y, float z) {
		int h = hand(side);
		this.v[h + X] = side * x;
		this.v[h + Y] = y;
		this.v[h + Z] = z;
		return this;
	}

	/** The elbow points there ({@code x} outwards). */
	Stance elbow(int side, float x, float y, float z) {
		int h = hand(side);
		this.v[h + EX] = side * x;
		this.v[h + EY] = y;
		this.v[h + EZ] = z;
		return this;
	}

	/** The fingers point to f, the thumb to u ({@code x} outwards for both). */
	Stance wrist(int side, float fx, float fy, float fz, float ux, float uy, float uz) {
		int h = hand(side);
		this.v[h + FX] = side * fx;
		this.v[h + FY] = fy;
		this.v[h + FZ] = fz;
		this.v[h + UX] = side * ux;
		this.v[h + UY] = uy;
		this.v[h + UZ] = uz;
		this.v[h + WRIST] = 1.0F;
		return this;
	}

	/** The hand as the forearm runs. */
	Stance loose(int side) {
		this.v[hand(side) + WRIST] = 0.0F;
		return this;
	}

	Stance open(int side, float open) {
		this.v[hand(side) + OPEN] = open;
		return this;
	}

	/** The hand's place goes with the head (a hand at the face), with the floor (a hand on something that stands there), or with neither. */
	Stance belongs(int side, float floor, float face) {
		int h = hand(side);
		this.v[h + FLOOR] = floor;
		this.v[h + FACE] = face;
		return this;
	}

	/** The arm hangs down from its shoulder, whatever the back does. */
	Stance hangs(int side, float hang) {
		this.v[hand(side) + HANG] = hang;
		return this;
	}

	Stance foot(int side, float x, float y, float z, float pitch, float yaw, float knee) {
		int f = foot(side);
		this.v[f + X] = side * x;
		this.v[f + Y] = y;
		this.v[f + Z] = z;
		this.v[f + PITCH] = pitch;
		this.v[f + YAW] = side * yaw;
		this.v[f + KNEE] = knee;
		return this;
	}

	Stance hips(float x, float y, float z, float pitch, float yaw, float roll) {
		this.v[HIP_X] = x;
		this.v[HIP_Y] = y;
		this.v[HIP_Z] = z;
		this.v[HIP_PITCH] = pitch;
		this.v[HIP_YAW] = yaw;
		this.v[HIP_ROLL] = roll;
		return this;
	}

	Stance back(float pitch, float yaw, float roll) {
		this.v[BACK_PITCH] = pitch;
		this.v[BACK_YAW] = yaw;
		this.v[BACK_ROLL] = roll;
		return this;
	}

	Stance head(float pitch, float yaw, float roll) {
		this.v[HEAD_PITCH] = pitch;
		this.v[HEAD_YAW] = yaw;
		this.v[HEAD_ROLL] = roll;
		return this;
	}

	Stance face(float brow, float smile, float mouth, float lids) {
		this.v[BROW] = brow;
		this.v[SMILE] = smile;
		this.v[MOUTH] = mouth;
		this.v[LIDS] = lids;
		return this;
	}
}
