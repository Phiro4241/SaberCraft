package com.phiro.sabercraft.planet.area.mist;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/** Phase 34: the life in and on the old ship: the parlour in her hold, the galley behind the stairs, the elder's cabin with sixty years of charts, the deck, the quarterdeck. */
final class Parlour {
	private Parlour() {
	}

	/** The hold (feet 74): at night the fog glows right under its portholes. */
	static void hold(Canvas c) {
		int y = Ship.HOLD;

		// Portholes along both sides, a string of eyes in the dark.
		for (int x : new int[] {529, 532, 535, 539, 543, 547, 550}) {
			for (int s = -1; s <= 1; s += 2) {
				int z = 391;

				while (Ship.in(x, y + 2, z + s)) {
					z += s;
				}

				c.set(x, y + 2, z, Blocks.GLASS_PANE);
				c.prop("porthole", x + 0.5, y + 2, z + s + 0.5, s < 0 ? 180 : 0, 0);
			}
		}

		// Down from the deck: two wide, with a rail; beside the stairs one goes aft to the galley.
		MistKit.flight(c, OsmaraBlocks.DRIFTWOOD, 545, y, 391, Direction.WEST, 5, 2);
		c.prop("mist_rail_4", 543.0, Ship.DECK, 389.5, 0, 3);
		c.prop("mist_rail_4", 543.0, Ship.DECK, 392.5, 180, 9);

		c.prop("bar_counter_2", 533.0, y, 390.4, 0, 1);
		c.prop("bar_counter_2", 535.0, y, 390.4, 0, 6);
		c.prop("bar_corner", 536.5, y, 390.4, 0, 0);
		c.prop("bar_taps", 534.0, y + 1.08, 390.2, 0, 1);
		c.prop("bottle_shelf", 533.0, y, 388.5, 0, 3);
		c.prop("bottle_shelf", 535.0, y, 388.5, 0, 8);
		c.prop("stool_bar", 532.6, y, 391.6, 180, 0);
		c.prop("stool_bar", 534.0, y, 391.6, 180, 1);
		c.prop("stool_bar", 535.4, y, 391.6, 180, 0);
		c.mark("mist.tavern.keeper", 534.0, y, 389.5, 0);
		c.mark("mist.tavern.bar.1.seat", 532.6, y + 0.32, 391.6, 180);
		c.mark("mist.tavern.bar.2.seat", 535.4, y + 0.32, 391.6, 180);
		c.prop("table_round", 533.4, y, 393.9, 0, 0);
		MistKit.seat(c, "stool", 532.4, y, 393.9, -90, 2, "tavern.1.seat");
		MistKit.seat(c, "stool", 534.4, y, 393.9, 90, 0, "tavern.2.seat");
		c.prop("cups", 533.3, y + 0.76, 393.8, 0, 2);
		c.prop("candles", 533.6, y + 0.76, 394.0, 0, 1);
		// (Between two ribs of the hull.)
		c.prop("table_long", 541.2, y, 394.1, 0, 1);
		c.prop("bench_wood", 541.2, y, 393.2, 0, 2);
		c.mark("mist.tavern.3.seat", 540.8, y, 393.2, 0);
		c.mark("mist.tavern.4.seat", 541.7, y, 393.2, 0);
		c.prop("fish_plate", 540.7, y + 0.76, 394.0, 0, 0);
		c.prop("cups", 541.8, y + 0.76, 394.1, 0, 0);
		c.prop("bread", 541.3, y + 0.76, 394.2, 10, 2);
		MistKit.against(c, "stove_iron", 539, y, 388, Direction.SOUTH, 1);
		c.prop("chair_arm", 541.4, y, 388.7, 20, 1);
		c.mark("mist.tavern.5.seat", 541.37, y, 388.79, 20);

		// The bow: whoever can play sits here.
		c.prop("bench_wood", 528.42, y, 393.0, -120, 1);
		c.mark("mist.tavern.stage.seat", 528.45, y, 392.98, -120);
		c.prop("music_drum", 527.6, y, 389.8, 0, 1);
		c.prop("accordion", 529.2, y, 393.8, 60, 2);
		c.prop("wheel_chandelier", 534.5, y + 3, 392.5, 0, 0);
		Building.light(c, 534.5, y + 2, 392.5, 13);
		Building.lamp(c, "lantern_hung", 528.5, y + 3, 391.5, 0, 0);
		Building.lamp(c, "lantern_hung", 541.5, y + 3, 394.5, 0, 1);
		c.prop("mist_floats", 531.5, y + 3, 394.4, 0, 1);
		c.prop("sign_scratch", 537.5, y + 1.4, 392.5, 0, 2);
		c.mark("mist.tavern", 531.4, y, 392.6, -100);

		// The galley aft.
		c.prop("counter_2", 549.0, y, 388.5, 0, 2);
		MistKit.against(c, "stove_iron", 551, y, 388, Direction.SOUTH, 2);
		c.prop("pots_hung", 549.0, y + 1.4, 388.5, 0, 4);
		c.prop("barrel", 548.5, y, 394.4, 0, 1);
		c.prop("barrel_lying", 550.0, y, 394.4, 90, 0);
		c.prop("sacks", 552.2, y, 392.4, 90, 1);
		c.prop("sack_open", 552.5, y, 390.4, 0, 4);
		c.prop("hammock", 549.8, y + 0.3, 392.9, 0, 0);
		Building.lamp(c, "lantern_hung", 549.5, y + 3, 391.5, 0, 0);
		c.mark("mist.tavern.galley", 549.6, y, 390.4, 180);
		c.zone("in.mist.tavern", 521, y - 0.6, 385.3, 555.6, Ship.DECK - 1, 397.7, true);
	}

	/** The elder's cabin (feet 79): the fog of sixty years on paper. */
	static void elder(Canvas c) {
		int y = Ship.DECK;
		c.prop("mist_chart_table", 550.6, y, 392.0, 0, 0);
		c.mark("mist.elder", 550.6, y, 390.4, 0);
		c.prop("lamp_table", 551.6, y + 0.8, 391.5, 0, 0);
		Building.light(c, 551.5, y + 1.6, 391.5, 12);
		c.prop("bed_box", 548.6, y, 387.8, 0, 2);
		c.mark("mist.elder.bed", 548.6, y + 0.65, 387.9, -90);
		c.prop("chair_arm", 553.8, y, 391.5, -90, 2);
		c.mark("mist.elder.seat", 553.7, y, 391.5, -90);
		c.prop("telescope", 554.0, y, 393.3, -90, 1);
		c.prop("globe_sea", 553.6, y, 389.5, 0, 0);
		c.prop("bookcase", 551.6, y, 387.3, 0, 3);
		c.prop("map_wall", 548.0, y + 0.8, 395.4, 180, 0);
		c.prop("photos", 550.9, y + 1.3, 395.5, 180, 4);
		c.prop("mist_logs", 552.9, y, 395.1, 180, 0);
		c.prop("photos", 547.5, y + 1.3, 391.2, -90, 4);
		c.prop("coat_rack", 547.5, y, 394.8, -90, 3);
		c.prop("rug_big", 550.6, y, 391.5, 0, 2);
		c.prop("books_stack", 549.3, y, 390.3, 40, 1);
		c.prop("tide_clock", 547.5, y + 1.3, 389.6, -90, 0);
		Building.lamp(c, "lamp_oil_hung", 549.0, y + 2, 392.5, 0, 0);
		c.mark("mist.elder.door", 545.0, y, 393.5, 90);
		c.mark("mist.elder.in", 548.2, y, 393.3, -60);
		c.zone("in.mist.elder", 547, y - 0.5, 386, 556, Ship.QUARTER - 1, 397, true);
	}

	/** The deck (79) and the quarterdeck (83). */
	static void decks(Canvas c) {
		int y = Ship.DECK;
		int q = Ship.QUARTER;
		MistKit.flight(c, OsmaraBlocks.DRIFTWOOD, 542, y, 395, Direction.EAST, 4, 1);
		c.air(546, q, 395);
		c.prop("ship_wheel", 547.6, q, 391.5, 90, 0);
		c.mark("mist.wheel", 548.8, q, 391.5, 90);
		c.prop("bench_wood", 554.2, q, 391.5, 90, 0);
		c.mark("mist.quarter.seat", 554.2, q, 391.5, -90);
		c.prop("mist_stern_lamp", 555.4, q + 0.6, 391.5, -90, 0);
		Building.light(c, 555.5, q + 3, 391.5, 14);
		c.prop("kelp_pot", 553.0, q, 388.0, 0, 1);
		c.prop("planter", 549.4, q, 394.9, 180, 0);
		c.prop("planter", 549.4, q, 388.0, 0, 1);
		c.prop("telescope", 553.6, q, 394.0, -40, 0);
		c.mark("mist.telescope", 552.9, q, 393.4, -60);

		c.prop("capstan", 526.0, y, 389.2, 0, 1);
		c.prop("figurehead", 517.6, y + 0.6, 391.5, 90, 2);
		c.prop("mist_bowsprit", 519.5, y + 2.6, 391.5, 90, 0);
		c.prop("boat_row_upturned", 530.4, y, 388.2, 78, 1);
		c.prop("barrel_open", 536.4, y, 388.0, 0, 0);
		c.prop("barrel", 537.4, y, 387.8, 0, 2);
		c.prop("table_plank", 530.4, y, 393.6, 0, 1);
		c.prop("bench_wood", 530.4, y, 394.5, 180, 0);
		c.mark("mist.deck.1.seat", 530.0, y, 394.5, 180);
		c.prop("bench_wood", 530.4, y, 392.6, 0, 1);
		c.mark("mist.deck.2.seat", 530.8, y, 392.6, 0);
		c.prop("cups", 530.6, y + 0.76, 393.6, 0, 1);
		c.prop("bucket", 539.0, y, 389.0, 0, 0);
		c.prop("broom", 539.6, y, 386.9, 0, 1);
		c.prop("rope_coil", 524.6, y, 392.0, 20, 2);
		c.prop("rope_coil", 543.6, y, 387.4, 0, 1);
	}
}
