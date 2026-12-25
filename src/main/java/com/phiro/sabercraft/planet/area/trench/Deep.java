package com.phiro.sabercraft.planet.area.trench;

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
		Descent.build(c);
		Arena.build(c);
		Ruins.build(c);
		Choir.cave(c);
		Choir.build(c);
		Kelp.build(c);
	}
}
