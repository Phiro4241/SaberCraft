package com.phiro.sabercraft.planet.area.flats;

/**
 * Phase 34: the way of the chase over the Salt Flats: gates x, z, feet. Inside the area they are marks ({@code chase.m3.N}); the last ones, out to the old
 * railway bridge, are only points ({@code voyage.quest.m3.ChaseCourse}).
 */
public final class Way {
	/** From behind the ridge, through the buoys, the arch, the open frames, round the deep pool, through the stern, past the vents. */
	public static final double[] INSIDE = {
			331, 592, 322, 577, 318, 558, 326, 539, 342, 526, 360, 519.6, 380.5, 519, 393, 529, 392, 543, 396.6, 557.6, 403.6, 565.1, 411.6, 573.7, 415, 588, 415.6, 602,
			423, 615.5, 434, 615, 438.5, 603, 436.5, 590, 435.0, 579, 433.6, 567, 433, 553, 436.5, 538, 450.5, 531.5, 452.5, 513, 464, 507};
	/** Then over the dunes to the bridge. */
	public static final double[] OUTSIDE = {
			482, 503, 501, 495, 522, 488, 544, 482, 566, 478.5, 588, 477, 609, 475.5, 630, 475.5, 645, 475.5, 660, 475.5};

	private Way() {
	}

	/** How far a point lies beside the way (blocks), for whoever puts something near it. */
	public static double beside(double x, double z) {
		double best = Double.MAX_VALUE;

		for (int i = 0; i + 3 < INSIDE.length; i += 2) {
			double ex = INSIDE[i + 2] - INSIDE[i];
			double ez = INSIDE[i + 3] - INSIDE[i + 1];
			double t = Math.clamp(((x - INSIDE[i]) * ex + (z - INSIDE[i + 1]) * ez) / (ex * ex + ez * ez), 0.0, 1.0);
			best = Math.min(best, Math.hypot(x - INSIDE[i] - ex * t, z - INSIDE[i + 1] - ez * t));
		}

		return best;
	}
}
