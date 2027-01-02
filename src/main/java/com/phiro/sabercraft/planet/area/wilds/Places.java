package com.phiro.sabercraft.planet.area.wilds;

/** Phase 34: where the named places lie: the wilds leave the land inside them alone. */
final class Places {
	/** x0, z0, x1, z1, how far a way of the wilds may run in. */
	private static final int[][] BOXES = {{50, 66, 238, 200, 0}, {140, 200, 236, 336, 0}, {236, 196, 352, 322, 0}, {256, 322, 372, 408, 0}, {430, 190, 510, 270, 0}, {490, 344, 596, 450, 8}, {300, 480, 470, 640, 8}, {520, 566, 690, 730, 8},
			{580, 136, 768, 640, 34}, {362, 56, 466, 164, 0}, {596, 0, 768, 136, 0}, {126, 590, 216, 684, 8}, {52, 424, 156, 524, 8}};

	private Places() {
	}

	/** Whether a spot belongs to a named place (and lies deeper in it than the ways lead). */
	static boolean inside(int x, int z) {
		for (int[] b : BOXES) {
			if (x >= b[0] + b[4] && x < b[2] - b[4] && z >= b[1] + b[4] && z < b[3] - b[4]) {
				return true;
			}
		}

		return false;
	}

	/** Whether it is within a named place's bounds or nearer to them than {@code margin}. */
	static boolean near(double x, double z, double margin) {
		for (int[] b : BOXES) {
			if (x >= b[0] - margin && x < b[2] + margin && z >= b[1] - margin && z < b[3] + margin) {
				return true;
			}
		}

		return false;
	}
}
