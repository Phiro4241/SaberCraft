package com.phiro.sabercraft.planet.area.mist;

import net.minecraft.core.Direction;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the forest of poles below the wharf: the sea's floor under it with the salt that drips from the nets, gardens of
 * kelp, boats that came down once and stayed; and the children's own small wharf, hung on ropes where no grown-up fits.
 */
final class Under {
	/** The feet on the children's wharf. */
	static final int KIDS = 70;

	private Under() {
	}

	static Decks plan() {
		return new Decks(410).worn(526, 399, 533, 405, KIDS).rect(528, 390, 531, 393, 66).way(1.1, new double[] {530.0, 393.5, 66}, new double[] {530.0, 399.5, KIDS})
				.worn(521, 401, 524, 404, KIDS).way(0.8, new double[] {524, 402.5, KIDS}, new double[] {527, 402.5, KIDS});
	}

	/** The way down: a hatch in the hold's floor, a ladder through the ship's bottom, another one to the ground. */
	static void wharf(Canvas c, Decks plan) {
		plan.lay(c, 0.4F);
		plan.free(531, 406, 531, 406);
		plan.rails(c, 0.1F);

		// (Hung on ropes: from the ship's belly, from the square.)
		for (int[] r : new int[][] {{526, 400}, {533, 400}, {527, 405}, {533, 404}, {521, 402}, {524, 404}}) {
			for (int y = KIDS + 1; y < 76; y += 4) {
				c.prop("mist_rope_4", r[0] + 0.5, y - 0.6, r[1] + 0.5, r[0] * 31, r[1]);
			}
		}

		// The hatch.
		c.clear(530, 70, 391, 530, 73, 391);
		MistKit.climb(c, "ladder_wood_2", 530, 66, 391, Direction.EAST, Ship.HOLD - 1);
		c.prop("mist_hatch", 531.0, Ship.HOLD, 390.0, 0, 0);
		// Down to the ground.
		int ground = c.top(531, 406, KIDS - 2);
		c.down(531, KIDS - 1, 407, (a, b, d) -> Decks.timber(a, b, d, 96));
		MistKit.climb(c, "rope_ladder_2", 531, ground, 406, Direction.NORTH, KIDS - 1);
		c.mark("mist.under.foot", 531.5, c.ground(531.5, 404.6, KIDS - 3), 404.6, 0);
		c.mark("mist.under", 529.6, KIDS, 402.4, 40);
		c.mark("mist.under.hatch", 532.4, Ship.HOLD, 391.6, 90);

		int y = KIDS;
		c.prop("mist_kids_hut", 527.6, y, 400.8, 0, 0);
		c.prop("mist_kids_boat", 534.6, y - 0.3, 402.4, 0, 0);
		c.prop("cushions", 527.4, y, 403.4, 0, 0);
		c.prop("crate_small", 529.2, y, 400.3, 10, 1);
		c.prop("lantern", 529.2, y + 0.46, 400.3, 0, 0);
		c.prop("toy_boat", 530.4, y, 400.4, 30, 5);
		c.prop("toy_boat", 531.0, y, 404.4, -40, 2);
		c.prop("doll", 526.7, y, 402.4, -60, 3);
		c.prop("bucket", 532.4, y, 400.4, 0, 0);
		c.prop("shells", 532.0, y, 403.6, 0, 1);
		// A wind break of old boards, full of drawings.
		c.fill(521, y - 1, 400, 523, y + 1, 400, (a, b, d) -> c.open(a, b, d) ? a == 522 ? OsmaraBlocks.BOATWOOD.full() : OsmaraBlocks.DRIFTWOOD.full() : null);
		c.prop("drawings", 522.5, y + 0.9, 401.5, 0, 9);
		c.prop("stool", 522.6, y, 403.4, 0, 1);
		c.prop("mist_float_candles", 523.4, y, 402.0, 0, 2);
		Building.span(c, "span_flags", 526.4, y + 3.4, 399.4, 533.6, y + 3.0, 405.4, 3);
		MistKit.lamp(c, "hung", 529.5, y + 3.0, 402.5, 0, MistKit.AMBER);
		MistKit.lamp(c, "hung", 522.5, y + 2.6, 402.5, 0, MistKit.ROSE);
		c.mark("find.mist.1", 523.6, y, 403.4, 0);
	}

	/** The floor: cones of salt under the nets, gardens, wrecks, what fell down in forty years. */
	static void floor(Canvas c) {
		// Under the nets: where the fog drips, the salt grows upwards.
		for (int[] n : new int[][] {{568, 388}, {574, 388}, {580, 389}, {570, 396}, {577, 396}, {583, 395}, {576, 408}, {580, 411}, {589, 394}, {588, 402}}) {
			double h = 1.6 + Noise.hash(n[0], 1, n[1], 411) * 3.6;
			double r = 1.5 + Noise.hash(n[0], 2, n[1], 411) * 1.6;

			for (int x = (int) (n[0] - r - 1); x <= n[0] + r + 1; x++) {
				for (int z = (int) (n[1] - r - 1); z <= n[1] + r + 1; z++) {
					double d = Math.hypot(x - n[0], z - n[1]) / r;

					if (d >= 1.0) {
						continue;
					}

					int ground = c.top(x, z, 66);
					double high = h * Math.pow(1.0 - d, 1.25);

					for (int y = ground; y < ground + Math.floor(high); y++) {
						if (c.open(x, y, z)) {
							c.set(x, y, z, Noise.hash(x, y, z, 412) < 0.75F ? OsmaraBlocks.SALT : OsmaraBlocks.SALT_CRACKED);
						}
					}

					int eighths = (int) Math.round((high - Math.floor(high)) * 7);

					if (eighths > 0 && c.isAir(x, ground + (int) Math.floor(high), z)) {
						c.set(x, ground + (int) Math.floor(high), z, OsmaraBlocks.layer(eighths));
					}
				}
			}
		}

		put(c, "boat_fishing_broken", 551.5, 402.5, 35, 1);
		put(c, "boat_row_broken", 519.5, 398.0, 70, 0);
		put(c, "boat_row_upturned", 509.6, 397.6, 120, 1);
		put(c, "hull_ribs", 545.0, 418.0, 24, 1);
		put(c, "anchor_big", 540.4, 407.4, 60, 0);
		put(c, "anchor_big", 527.0, 437.6, 200, 1);
		put(c, "crab_pots", 508.4, 401.8, 40, 2);
		put(c, "crab_pots", 502.6, 407.4, 0, 0);
		put(c, "boat_row", 508.0, 406.4, 30, 3);
		put(c, "driftwood_big", 536.6, 398.4, 110, 0);
		put(c, "driftwood", 523.6, 409.6, 10, 1);
		put(c, "rubble", 556.0, 392.0, 0, 4);
		put(c, "buoy_big", 558.4, 419.6, 40, 1);
		put(c, "buoy_small", 512.6, 418.6, 40, 2);
		put(c, "buoy_small", 547.0, 377.6, 0, 0);
		put(c, "bones", 566.4, 420.4, 50, 1);
		put(c, "skull", 584.6, 380.4, -120, 3);
		put(c, "sign_post", 503.0, 411.8, 200, 1);
		put(c, "cairn_lamp_off", 500.6, 412.6, 0, 2);
		put(c, "handcart", 507.4, 409.8, 60, 1);
		put(c, "sacks", 503.0, 400.2, 10, 1);
		put(c, "campfire_off", 538.6, 404.6, 0, 1);

		// Rows of kelp and tubers, watered by what drips.
		for (int i = 0; i < 4; i++) {
			for (int k = 0; k < 3; k++) {
				put(c, "veg_row", 515.4 + k * 2.4, 383.4 + i * 1.6, 0, i * 5 + k * 3);
			}
		}

		put(c, "scarecrow", 521.4, 381.6, 30, 1);

		for (int i = 0; i < 90; i++) {
			double x = 500 + Noise.hash(i, 1, 0, 415) * 92;
			double z = 350 + Noise.hash(i, 2, 0, 415) * 94;
			float h = Noise.hash(i, 3, 0, 415);
			put(c, h < 0.3F ? "tuft" : h < 0.45F ? "rock_small" : h < 0.6F ? "lichen" : h < 0.72F ? "shells" : h < 0.86F ? "shrub_dry" : "driftwood", x, z, h * 9999, i);
		}
	}

	/** Something on the ground below everything. */
	private static void put(Canvas c, String id, double x, double z, double yaw, int variant) {
		double y = c.ground(x, z, 66);

		if (c.isAir((int) Math.floor(x), (int) Math.floor(y + 0.01), (int) Math.floor(z))) {
			c.prop(id, x, y, z, (float) (yaw % 360.0), variant);
		}
	}
}
