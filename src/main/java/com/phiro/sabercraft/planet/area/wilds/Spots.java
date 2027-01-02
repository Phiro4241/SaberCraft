package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: the names of places in the open land that are not part of a small place: animals, ships' lanes. */
final class Spots {
	private Spots() {
	}

	/** Names a spot on the ground. */
	static void mark(Ground g, String name, double x, double z, double yaw) {
		double y = g.feet(x, z);
		double cell = Math.floor(y + 1.0E-4);
		// (One stands an eighth lower than a thin layer looks.)
		g.c.mark(name, x, y - cell > 0.05 ? y - 0.125 : y, z, (float) Math.IEEEremainder(yaw, 360.0));
	}

	/** Herds graze where it is wide; rays drift over hollows; packs hunt low, away from the lamps of the ways; crabs lie among stones. */
	static void beasts(Ground g) {
		double[][] herds = {{446, 372, 30}, {268, 545, 120}, {520, 40, -40}, {330, 690, 90}, {90, 350, 200}};
		double[][] rays = {{440, 268, 40}, {556, 246, 160}, {436, 432, 100}, {212, 536, -60}, {560, 716, 20}, {544, 74, 90}};
		double[][] jaws = {{402, 236, 0}, {546, 272, 60}, {452, 404, 120}, {330, 442, -90}, {196, 520, 30}, {86, 604, 150}, {440, 700, 200}, {554, 470, 10}, {470, 122, 70}, {716, 712, -120}};
		double[][] crabs = {{430, 160, 0}, {548, 190, 0}, {494, 226, 0}, {526, 470, 0}, {548, 512, 0}, {212, 454, 0}, {104, 570, 0}, {280, 716, 0}, {580, 712, 0}, {438, 62, 0}};

		for (int i = 0; i < herds.length; i++) {
			mark(g, "herd." + (i + 1), herds[i][0] + 0.5, herds[i][1] + 0.5, herds[i][2]);
		}

		for (int i = 0; i < rays.length; i++) {
			mark(g, "rays." + (i + 1), rays[i][0] + 0.5, rays[i][1] + 0.5, rays[i][2]);
		}

		mark(g, "gulls.9", 566.5, 744.5, 0);
		mark(g, "gulls.10", 392.5, 201.5, 0);

		for (int i = 0; i < jaws.length; i++) {
			mark(g, "jaws." + (i + 1), jaws[i][0] + 0.5, jaws[i][1] + 0.5, jaws[i][2]);
			g.take(jaws[i][0], jaws[i][1], 5.0, 1);
		}

		for (int i = 0; i < crabs.length; i++) {
			mark(g, "crabs." + (i + 1), crabs[i][0] + 0.5, crabs[i][1] + 0.5, 77 * i);
			g.take(crabs[i][0], crabs[i][1], 2.0, 1);
		}
	}

	/** The ways of the ships over the coast: along them they come and go, high over the town and the basin. */
	static void lanes(Canvas c) {
		c.mark("lane.1", 300.5, 152.0, 262.5, -78);
		c.mark("lane.2", 372.5, 156.0, 300.5, 14);
		c.mark("lane.3", 214.5, 160.0, 250.5, -140);
		c.mark("lane.4", 520.5, 150.0, 420.5, 62);
	}
}
