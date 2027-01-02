package com.phiro.sabercraft.planet.area.flats;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/** Phase 34: the lie of the Salt Flats: where the pools, vents, ridges, hills and the arch are. */
final class Land {
	/** The vents: x, z, radius, steps, colour. */
	static final double[][] GEYSERS = {
			{443.5, 519.5, 8.5, 3, 2}, {429.5, 527.5, 4.5, 1, 1}, {456.5, 527.5, 6.5, 2, 1}, {460.5, 497.5, 7.0, 3, 2},
			{446.5, 500.5, 5.0, 2, 0}, {424.5, 511.5, 5.5, 2, 1}, {344.5, 548.5, 4.0, 1, 0}, {426.5, 624.5, 4.5, 1, 2}};

	private Land() {
	}

	static void build(Canvas c) {
		hill(c);
		arch(c);
		vents(c);
		pools(c);
		ridges(c);
		tiles(c);
	}

	/** The old reef in the south west from which one sees everything: a long back, steep to the wreck, a way up behind. */
	private static void hill(Canvas c) {
		Plain.mass(c, 320, 52, 586, 360, 66, 622, Plain::reef, (x, y, z) -> {
			double ax = x - 341.0;
			double az = z - 604.0;
			double along = ax * 0.80 - az * 0.60;
			double across = az * 0.80 + ax * 0.60;
			double long1 = 15.0;
			double high = 9.6 * Math.max(0.0, 1.0 - Math.pow(Math.abs(along) / long1, 2.4));
			// Steep to the north east, gentle to the south west.
			double wide = across < 0.0 ? 5.4 : 10.5;
			double h = high * Math.max(0.0, 1.0 - Math.pow(Math.abs(across) / wide, 1.7)) + Plain.rough(x, y, z) * 1.6 - 0.4;
			double step = Math.floor(h / 2.6) * 2.6 + Math.min(2.6, (h - Math.floor(h / 2.6) * 2.6) * 1.7);
			return (y - 52.0 - (across < 0.0 ? step : h)) * 0.75;
		});
	}

	/** An arch of halite, grown over a spring that dried up; the way leads through: 12 wide at its foot, 9 high. */
	private static void arch(Canvas c) {
		Plain.mass(c, 362, 52, 500, 400, 68, 538, Plain::crystal, (x, y, z) -> {
			// Its plane stands across the way (which runs east south east here).
			double dx = x - 380.5;
			double dz = z - 519.0;
			double along = dx * 0.956 + dz * 0.292;
			double across = dz * 0.956 - dx * 0.292;
			double up = y - 52.0;
			// A lopsided bow: the northern leg stands steeper.
			double wide = across < 0.0 ? 8.0 : 9.2;
			double ring = (Math.hypot(across / wide, (up + 1.0) / 11.6) - 1.0) * 8.4;
			double foot = Math.max(0.0, 1.0 - up / 4.0);
			double thick = 1.55 + 1.3 * foot * foot + Plain.rough(x, y * 0.6, z) * 0.9;
			return Math.hypot(ring, along * (0.92 - 0.25 * foot)) - thick;
		});
	}

	private static void vents(Canvas c) {
		for (int i = 0; i < GEYSERS.length; i++) {
			double[] g = GEYSERS[i];
			int feet = Plain.terraces(c, g[0], g[1], g[2], (int) g[3], (int) g[4], i + 1);
			// Whoever looks at it stands on the rim, not in the hole.
			double x = g[0] + 1.6;
			Building.light(c, g[0], feet, g[1], 8);
			Building.light(c, g[0] - 2.5, feet + 1, g[1] + 1.5, 7);
			c.mark("flats.geyser." + (i + 1), x, c.ground(x, g[1], feet + 2), g[1], 90);
		}
	}

	private static void pools(Canvas c) {
		// The great mirror.
		Plain.pool(c, 384.0, 619.0, 21.0, 11.0, -8.0, 0, 1, 1);
		Plain.pool(c, 361.0, 625.0, 7.0, 5.0, 20.0, 1, 1, 2);
		// Inside the bend of the way: a round one, deep.
		Plain.pool(c, 427.0, 606.5, 5.4, 5.0, 0.0, 3, 3, 3);
		double[][] small = {
				{352, 575, 5, 3.4, 30, 1, 2}, {338, 560, 3.6, 3.0, 0, 2, 1}, {322, 524, 5.5, 3.2, 15, 1, 1}, {366, 498, 6.5, 4.0, -20, 0, 1}, {354, 490, 3.0, 2.6, 0, 2, 1},
				{398, 508, 4.4, 3.6, 40, 2, 2}, {410, 520, 3.0, 2.4, 0, 1, 1}, {416, 540, 5.6, 3.8, 25, 1, 1}, {452, 545, 6.4, 4.6, -30, 0, 1}, {463, 556, 3.4, 3.0, 0, 3, 2},
				{458, 580, 5.0, 3.0, 60, 1, 1}, {404, 588, 4.0, 3.0, 0, 0, 1}, {374, 592, 6.0, 3.6, -12, 0, 1}, {356, 636, 3.0, 2.4, 0, 2, 1}, {408, 632, 5.0, 3.0, 10, 1, 1},
				{448, 628, 6.0, 4.0, 35, 0, 1}, {464, 610, 3.4, 2.8, 0, 2, 2}, {316, 604, 4.6, 3.4, 50, 1, 1}, {308, 628, 6.0, 4.0, 0, 0, 1}, {330, 632, 3.6, 3.0, 0, 3, 2},
				{312, 572, 3.4, 2.6, 0, 1, 1}, {436, 494, 3.2, 2.8, 0, 3, 2}, {434, 541, 3.0, 2.4, 0, 2, 1}, {465, 536, 2.8, 2.4, 0, 1, 1}, {360, 560, 2.6, 2.2, 0, 2, 1},
				{446, 511, 2.6, 2.2, 0, 1, 1}, {452, 508, 2.2, 1.9, 0, 3, 1}, {437, 510, 2.8, 2.0, 40, 2, 1}, {467, 515, 3.0, 2.0, 0, 2, 1}};

		for (int i = 0; i < small.length; i++) {
			double[] p = small[i];
			Plain.pool(c, p[0], p[1], p[2], p[3], p[4], (int) p[5], (int) p[6], 10 + i);
		}
	}

	private static void ridges(Canvas c) {
		Plain.ridge(c, 2.0, 1, 300, 556, 311, 545, 322, 541, 334, 530);
		Plain.ridge(c, 2.4, 2, 356, 505, 366, 508, 374, 511);
		Plain.ridge(c, 2.4, 3, 386, 528, 392, 531, 403, 530, 414, 533);
		Plain.ridge(c, 1.6, 4, 342, 580, 352, 583, 362, 581, 370, 586);
		Plain.ridge(c, 2.2, 5, 446, 566, 454, 570, 463, 568, 470, 572);
		Plain.ridge(c, 1.8, 6, 394, 600, 399, 607, 407, 612);
		Plain.ridge(c, 2.0, 7, 300, 586, 310, 590, 318, 588);
		Plain.ridge(c, 1.8, 8, 402, 480, 408, 487, 420, 490, 428, 498);
		Plain.ridge(c, 1.6, 9, 340, 480, 347, 484, 352, 482);
		Plain.ridge(c, 2.0, 10, 448, 640, 455, 632, 468, 630);
	}

	private static void tiles(Canvas c) {
		Plain.tiles(c, 344.0, 534.0, 13.0, 0);
		Plain.tiles(c, 406.0, 546.0, 12.0, 0);
		Plain.tiles(c, 330.0, 572.0, 12.0, 1);
		Plain.tiles(c, 398.0, 590.0, 11.0, 0);
		Plain.tiles(c, 448.0, 552.0, 13.0, 1);
		Plain.tiles(c, 344.0, 624.0, 12.0, 0);
		Plain.tiles(c, 390.0, 492.0, 14.0, 1);
	}

	static final Canvas.Paint WHITE = (x, y, z) -> Noise.hash(x, y, z, 361) < 0.2F ? OsmaraBlocks.SALT_CRACKED.state() : OsmaraBlocks.SALT.state();
}
