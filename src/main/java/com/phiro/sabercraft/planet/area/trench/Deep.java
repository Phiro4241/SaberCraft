package com.phiro.sabercraft.planet.area.trench;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;

/**
 * Phase 34: puts the Trench together. From north to south: the gorge, the kelp forest under a cracked roof of rock with the
 * gate of the ruins in its eastern wall, the open shaft with the salt lift, the Choir's cave (its great gate looks to the
 * forest, but is shut from within), the southern canyon with the railway bridge. The halls lie in the eastern rock and lead
 * round to the Choir's balcony; an old mine leads past it in the west.
 */
public final class Deep {
	private Deep() {
	}

	/** Half the width of the crack that is left between the lips, by the way south. */
	private static double crack(double z) {
		double[] p = {150, 30, 165, 12, 192, 8, 199, -4, 208, -4, 216, 5, 236, 5.5, 250, 3.2, 268, 4.4, 284, 3.0, 294, 5.5, 302, 11, 318, 12, 424, 12, 432, 8, 446, 10, 456, 16, 488, 17,
				500, 9, 520, 8, 533, 7, 539, -5, 549, -5, 556, 8, 580, 12, 606, 14, 640, 30};

		for (int i = 0; i + 3 < p.length; i += 2) {
			if (z < p[i + 2]) {
				return Noise.lerp(Noise.smooth(p[i], p[i + 2], z), p[i + 1], p[i + 3]);
			}
		}

		return 30.0;
	}

	public static void build(Canvas c) {
		Rock.Canyon canyon = new Rock.Canyon(c);
		double[] wide = new double[640];

		for (int z = 136; z < 640; z++) {
			for (int x = 580; x < 800; x++) {
				wide[z] = Math.max(wide[z], canyon.away(x, z));
			}
		}

		Rock.lips(c, canyon, 150, 639, (x, z, west) -> {
			// (Where the lift goes down nothing leans over.)
			if (west && z > 286 && z < 326) {
				return 0.0;
			}

			return Math.max(1.0, wide[z] - crack(z));
		});
		// (A boulder of the lip that holds on to nothing.)
		Building.crumbs(c, 618, 36, 188, 634, 54, 206, 20);
		Descent.build(c);
		Arena.build(c);
		Ruins.build(c);
		Choir.cave(c);
		Choir.build(c);
		Arena.door(c);
		Kelp.build(c);
		Bridge.build(c);
		Wrecks.build(c);
		names(c);
	}

	/** The zones along the canyon and the places of what can be found. */
	private static void names(Canvas c) {
		int[][] boxes = {{590, 20, 136, 642, 60, 200}, {606, 14, 200, 664, 54, 240}, {622, 4, 240, 712, 62, 326}, {700, 4, 234, 772, 44, 366}, {696, 4, 366, 774, 44, 446},
				{614, 17, 316, 650, 36, 434}, {652, 6, 424, 750, 62, 560}, {696, 4, 556, 800, 46, 640}};

		for (int[] b : boxes) {
			c.zone("area.trench", b[0], b[1], b[2], b[3], b[4], b[5], false);
		}

		// The nest, the high ledge in the gorge, what is walled up, the gallery, the cave in the chasm, the island with the eye.
		c.mark("find.trench.1", 662.7, c.ground(662.7, 267.6, 40), 267.6, 0);
		c.mark("find.trench.2", 644.5, c.ground(644.5, 215.5, 48), 215.5, 90);
		c.mark("find.trench.3", 720.4, Ruins.Y, 237.8, 0);
		c.mark("find.trench.4", Ruins.HX + 9.6, Ruins.Y + 9, Ruins.HZ + 0.5, 90);
		c.mark("find.trench.5", 753.6, 9, 288.0, 90);
		c.mark("find.trench.6", 756.0, Ruins.Y, 314.6, 0);
		// The freighter's engine room, the bottom of the abyss, the wagon at the end of the line, the hall of salt.
		c.mark("find.trench.7", Wrecks.x(0.84, 2.7), 27, Wrecks.z(0.84, 2.7), 168);
		c.mark("find.trench.8", 676.45, c.ground(676.45, 394.5, 12), 394.5, 180);
		c.mark("find.trench.9", 743.0, c.ground(743.0, 477.6, 60), 477.6, 90);
		c.mark("find.trench.10", 623.4, Descent.FOOT, 365.0, -90);
	}
}
