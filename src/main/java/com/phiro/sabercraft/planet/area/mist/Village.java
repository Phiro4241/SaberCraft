package com.phiro.sabercraft.planet.area.mist;

import java.util.List;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the stilt village of the fog fishers. An old ship stands in its middle, its walks lie a little over the sea of fog
 * that rises every night. West: the landing with the lift, the net makers' house, the glass blower. North: the brothers, the boat
 * hall, the school boat, the shrine at the end of a bridge. East: the smoke tower, the net loft, the walks between the great nets.
 * South: the jetty, the old fisherman's house, the taster's barrel.
 */
public final class Village {
	private Village() {
	}

	public static void build(Canvas c) {
		Under.floor(c);
		Ship.hull(c);
		Ship.cradle(c);
		Decks plan = plan();
		plan.lay(c, 0.12F);
		plan.legs(c, 4, 5);
		Style ship = Style.boards(OsmaraBlocks.BOATWOOD, OsmaraBlocks.ROOF_SEA, 80).post(MistKit.TAR);
		Ship.deck(c);
		Ship.castle(c, ship);
		Ship.masts(c);
		Homes.bo(c);
		Homes.nettie(c);
		Homes.brothers(c);
		Homes.hall(c);
		Homes.taster(c);
		Homes.empty(c);
		Works.shop(c);
		Works.loft(c);
		Works.smoke(c);
		Works.landing(c);
		Works.shrine(c);
		Works.nets(c);
		bridges(c);
		List<int[]> poles = plan.rails(c, 0.06F);
		Works.jetty(c);
		Works.school(c);
		Parlour.hold(c);
		Parlour.elder(c);
		Parlour.decks(c);
		Under.wharf(c, Under.plan());
		square(c);
		walks(c);
		lamps(c, poles);
		names(c);
		Building.join(c, 492, 64, 346, 594, 106, 449);
		c.overlay("mist.boats.afloat", () -> Works.afloat(c));
		c.overlay("mist.boat.gone", () -> Works.take(c, 541.3, 434.0));
		c.overlay("mist.lift.out", () -> MistKit.gone(c, 496, 75, 402, 499, 77, 405));
		c.overlay("mist.burnt", () -> Burnt.build(c));
	}

	/** All walks in one drawing. */
	private static Decks plan() {
		Decks d = new Decks(400);
		// Round the ship: the square to the south, the long deck to the north, steps up to her two gangways.
		d.rect(533, 397, 535, 397, 78.5).rect(533, 385, 535, 385, 78.5);
		d.worn(526, 397, 549, 411, 78).worn(524, 380, 556, 385, 78);
		d.rect(533, 397, 535, 397, 78.5).rect(533, 385, 535, 385, 78.5);
		// West.
		d.worn(500, 398, 510, 410, 76).rect(505, 390, 514, 397, 76).rect(505, 380, 514, 389, 76);
		d.way(1.6, new double[] {526, 404.5, 78}, new double[] {520, 404.5, 76}, new double[] {509, 404.5, 76});
		d.rect(511, 406, 521, 406, 76).rect(511, 407, 520, 416, 76);
		d.way(1.6, new double[] {507.5, 410, 76}, new double[] {507.5, 420, 76}).worn(506, 419, 523, 423, 76).rect(509, 424, 513, 431, 76).rect(514, 424, 521, 431, 76).rect(522, 424, 523, 430, 76);
		// South: the street, the jetty.
		d.way(1.6, new double[] {536.5, 411, 78}, new double[] {536.5, 418, 76}, new double[] {536.5, 424, 76});
		d.rect(534, 424, 538, 440, 76).worn(529, 441, 544, 447, 76);
		d.rect(547, 424, 551, 433, 77).rect(552, 424, 561, 433, 77);
		// East.
		d.rect(557, 379, 558, 379, 77.5).rect(556, 381, 556, 384, 77.5).rect(557, 380, 562, 402, 77);
		d.way(1.6, new double[] {549, 400.5, 78}, new double[] {557, 400.5, 77});
		d.rect(563, 377, 565, 383, 77).rect(566, 376, 573, 383, 77);
		d.rect(563, 386, 563, 387, 76.5).rect(564, 386, 588, 387, 76).rect(563, 394, 563, 395, 76.5).rect(564, 394, 588, 395, 76);
		d.rect(586, 386, 588, 410, 76).rect(558, 403, 567, 412, 77).rect(568, 405, 570, 411, 77).rect(571, 409, 571, 410, 76.5).rect(572, 409, 588, 410, 76);
		d.rect(555, 402, 557, 414, 77).rect(558, 413, 564, 415, 77).rect(562, 416, 564, 433, 77);
		d.way(1.6, new double[] {565, 427.5, 77}, new double[] {573, 427.5, 76}).round(577.5, 427.5, 6.2, 76);
		// North.
		d.rect(541, 369, 552, 379, 78).rect(553, 371, 558, 378, 78).rect(553, 358, 564, 370, 78);
		d.rect(533, 369, 538, 373, 78).rect(531, 371, 532, 372, 78).round(536.5, 356.5, 4.8, 79);
		d.hole(505, 401, 505, 401).free(505, 401, 505, 401);
		d.free(496, 401, 499, 406).free(500, 402, 500, 405);
		// Bridges begin here.
		d.free(524, 427, 524, 428).free(533, 427, 533, 428).free(539, 427, 539, 428).free(546, 427, 546, 428);
		d.free(535, 379, 536, 379).free(535, 374, 536, 374).free(535, 368, 536, 368).free(535, 361, 536, 361).free(530, 370, 532, 373);
		// Boats lie here: no poles.
		d.bare(539, 429, 545, 440).bare(529, 430, 533, 440).bare(545, 440, 550, 449).bare(523, 440, 528, 449);
		return d;
	}

	private static void bridges(Canvas c) {
		MistKit.bridge(c, 524, 76, 428, 534, 76, 428, 1);
		MistKit.bridge(c, 539, 76, 428, 547, 77, 428, 2);
		MistKit.bridge(c, 536, 78, 380, 536, 78, 374, 3);
		MistKit.bridge(c, 536, 78, 369, 536, 79, 361, 4);
	}

	private static void square(Canvas c) {
		int y = 78;
		c.prop("stall_fish", 530.0, y, 409.4, 180, 2);
		c.mark("mist.stall", 530.0, y, 410.6, 180);
		c.prop("campfire_off", 541.4, y, 405.4, 0, 1);
		c.prop("table_plank", 545.0, y, 399.4, 0, 2);
		c.prop("bench_wood", 545.0, y, 400.3, 180, 2);
		c.mark("mist.square.1.seat", 544.6, y, 400.3, 180);
		c.mark("mist.square.2.seat", 545.4, y, 400.3, 180);
		c.prop("table_round", 541.6, y, 399.4, 0, 2);
		c.prop("stool", 540.6, y, 399.4, -90, 0);
		c.mark("mist.square.3.seat", 540.6, y, 399.4, -90);
		c.prop("cups", 541.6, y + 0.76, 399.4, 0, 0);
		c.prop("cups", 545.2, y + 0.76, 399.4, 0, 1);
		c.prop("fish_plate", 544.6, y + 0.76, 399.4, 0, 1);
		c.prop("fish_rack", 546.4, y, 408.6, 90, 0);
		c.prop("fish_rack", 543.6, y, 409.8, 0, 1);
		c.prop("bench_wood", 528.2, y, 402.4, -90, 1);
		c.mark("mist.square.4.seat", 528.2, y, 402.4, -90);
		c.prop("barrel_open", 527.4, y, 399.4, 0, 0);
		c.prop("net_heap", 540.6, y, 408.8, 180, 1);
		c.prop("bell_hung", 531.5, y + 3, 397.9, 0, 0);
		c.prop("harbour_board", 527.4, y, 408.0, -90, 5);
		c.prop("crate_stack", 547.6, y, 403.6, 90, 1);
	}

	private static void walks(Canvas c) {
		// Sails over the deck and the square, washing between the houses, flags from the mast.
		c.prop("mist_sail_6", 532.0, 83.4, 391.5, 0, 0);
		c.prop("mist_sail_6", 543.0, 81.8, 401.0, 0, 1);
		c.prop("mist_sail_4", 561.0, 81.0, 391.0, 0, 2);
		Building.span(c, "span_laundry", 515, 81.5, 394.5, 509, 80.5, 397.5, 3);
		Building.span(c, "span_laundry", 554, 82.5, 373.5, 558, 82.5, 377.5, 7);
		Building.span(c, "span_flags", 537.5, 97, 391.5, 551.5, 94, 391.5, 2);
		Building.span(c, "span_flags", 537.5, 97, 391.5, 527.5, 86, 391.5, 5);

		c.prop("fish_crate", 559.4, 77, 381.4, 0, 0);
		c.prop("barrel_open", 561.4, 77, 384.0, 0, 1);
		c.prop("workbench", 560.0, 77, 397.4, 90, 0);
		c.prop("net_poles", 552.0, 78, 384.4, 0, 1);
		c.prop("bench_wood", 527.6, 78, 384.2, 180, 1);
		c.mark("mist.north.seat", 527.6, 78, 384.2, 180);
		c.prop("crab_pots", 539.4, 78, 381.0, 0, 1);
		c.prop("kelp_pot", 545.2, 78, 380.6, 0, 1);
		c.prop("kelp_pot", 548.0, 78, 380.6, 0, 2);
		c.prop("rope_coil", 502.0, 76, 409.4, 0, 1);
		c.prop("cargo_pallet", 508.4, 76, 399.6, 10, 1);
		c.prop("crate_stack", 502.0, 76, 399.6, 90, 0);
		c.prop("bench_wood", 509.6, 76, 394.0, 0, 1);
		c.mark("mist.west.seat", 509.6, 76, 394.0, 0);
		c.prop("net_poles", 512.0, 76, 396.6, 0, 0);
		c.prop("wash_tub", 512.6, 76, 392.4, 0, 0);
		c.prop("barrel_open", 507.0, 76, 391.0, 0, 0);
		c.prop("planter", 563.6, 77, 431.4, 90, 1);
		c.prop("barrel_open", 580.0, 76, 432.0, 0, 0);
		c.prop("mist_fog_funnel", 575.0, 76, 432.0, 0, 0);
		c.prop("sign_post", 551.6, 78, 398.6, 30, 0);

		for (int i = 0; i < 5; i++) {
			c.prop("barrel_open", 566.4 + i * 4, 76, 386.6, 0, 0);
			c.prop("mist_gutter_4", 568.4 + i * 4, 76, 387.7, 0, i);
			c.prop("mist_gutter_4", 568.4 + i * 4, 76, 395.7, 0, i + 5);
		}
	}

	/** Lanterns: every house has its own colour; strings of light hang from the mast. */
	private static void lamps(Canvas c, List<int[]> poles) {
		Building.lights(c, 537.5, 95, 391.5, 541.5, 84, 410.5, 2, 12);
		Building.lights(c, 537.5, 95, 391.5, 528.5, 83, 409.5, 1, 12);
		Building.lights(c, 537.5, 95, 391.5, 547.5, 86, 376.5, 2, 12);
		Building.lights(c, 537.5, 95, 391.5, 526.5, 84, 380.5, 1, 12);

		for (int[] p : poles) {
			float h = Noise.hash(p[0], p[1], p[2], 420);

			if (h < 0.5F) {
				MistKit.lamp(c, "post", p[0] + 0.5, p[1], p[2] + 0.5, h * 720.0F, (int) (h * 997) % 8);
			}
		}

		MistKit.lamp(c, "pole", 548.6, 78, 398.6, 0, MistKit.AMBER);
		MistKit.lamp(c, "pole", 526.6, 78, 398.6, 0, MistKit.AMBER);
		MistKit.lamp(c, "pole", 527.0, 78, 410.4, 180, MistKit.ROSE);
		MistKit.lamp(c, "pole", 548.4, 78, 410.4, 180, MistKit.GREEN);
		MistKit.lamp(c, "pole", 541.0, 79, 387.6, 0, MistKit.AMBER);
		MistKit.lamp(c, "pole", 525.4, 79, 393.6, 180, MistKit.AMBER);
		MistKit.lamp(c, "pole", 587.6, 76, 386.6, 0, MistKit.WHITE);
		MistKit.lamp(c, "pole", 587.6, 76, 402.6, 90, MistKit.WHITE);
		MistKit.lamp(c, "pole", 575.6, 76, 394.4, 0, MistKit.WHITE);
		MistKit.lamp(c, "pole", 540.4, 79, 356.4, 90, MistKit.WHITE);
		MistKit.lamp(c, "pole", 533.4, 78, 372.6, 0, MistKit.ROSE);
		MistKit.lamp(c, "pole", 508.4, 76, 421.0, 0, MistKit.AMBER);
	}

	private static void names(Canvas c) {
		c.mark("mist.square", 537.0, 78, 403.0, 180);
		c.mark("travel.mistwharf", 506.0, 76, 405.0, -90);
		c.mark("mist.idle.1", 531.6, 78, 405.6, -60);
		c.mark("mist.idle.2", 546.4, 78, 406.0, -40);
		c.mark("mist.idle.3", 539.8, 79, 394.4, 20);
		c.mark("mist.idle.4", 559.6, 77, 389.4, -90);
		c.mark("mist.idle.5", 529.4, 78, 381.4, 180);
		c.mark("mist.idle.6", 508.6, 76, 408.4, 60);
		c.mark("mist.idle.7", 541.6, 76, 444.6, -30);
		c.mark("mist.idle.8", 556.4, 77, 412.4, 90);
		c.mark("mist.work.1", 573.6, 76, 387.2, 0);
		c.mark("mist.work.2", 579.0, 76, 395.2, 0);
		c.mark("mist.work.3", 564.2, 77, 379.0, 180);
		c.mark("mist.work.4", 540.6, 78, 410.0, 180);
		c.mark("mist.work.5", 538.6, 79, 388.6, 120);
		c.mark("mist.work.6", 537.8, 76, 436.4, -90);
		c.mark("find.mist.2", 517.6, 80, 428.5, -40);
		c.mark("find.mist.3", 587.4, 76, 409.4, -90);
		c.mark("find.mist.4", 525.0, 79, 391.0, 90);
		c.mark("find.mist.5", 552.6, c.ground(552.6, 406.4, 66), 406.4, 20);
		c.mark("rays.m1", 556.5, c.ground(556.5, 440.5, 62), 440.5, 0);
		c.mark("rays.m2", 512.5, c.ground(512.5, 372.5, 62), 372.5, 0);
		c.mark("rays.m3", 584.5, c.ground(584.5, 366.5, 62), 366.5, 0);
		c.mark("gulls.m1", 535.6, 76, 442.6, 0);
		c.mark("cat.m1", 550.4, 77, 431.6, 90);
		c.mark("cat.m2", 544.6, 78, 404.4, 40);
		c.zone("area.mistwharf", 490, 40, 344, 597, 130, 451, false);
	}
}
