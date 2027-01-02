package com.phiro.sabercraft.planet.area.fort;

import net.minecraft.core.Direction;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.fort.Works.Room;

/** Phase 34: what stands in the fort's rooms and in its yard: the Empire's things, the soldiers' own, and what the customs left. */
final class FortFit {
	private FortFit() {
	}

	static void build(Canvas c, Lamps l) {
		gateBlock(c, l);
		cornerTower(c, l);
		store(c, l);
		mess(c, l);
		barracks(c, l);
		southHall(c, l);
		light(c, l);
		cells(c, l);
		vaults(c, l);
		yard(c, l);
		outside(c, l);
	}

	// --- Gate ----------------------------------------------------------------------------------------

	private static void gateBlock(Canvas c, Lamps l) {
		Room guard = new Room(c, 384, 106, 104, 392, 108);
		guard.in("fort_desk", 387.0, 0, 107.9, 0, 0).in("fort_chair", 387.0, 0, 106.7, 10, 0);
		guard.w("fort_roster", 106.6, 1.7, 0).w("fort_papers", 107.9, 1.4, 1).e("fort_helmets", 106.5, 1.5, 3).e("coat_rack", 106.4, 0, 2);
		guard.s("fort_screen", 391.9, 2.4, 2).s("notices", 389.6, 1.4, 4);
		guard.in("bucket", 384.8, 0, 108.5, 0, 1).in("stool", 391.0, 0, 106.1, 0, 0).in("fort_things", 387.7, 0.784, 108.0, 180, 1);
		guard.w("fort_rack", 105.6, 0, 0);

		Works.glow(c, 384, 109, 105, 392, 108, 4, 14);

		Room arms = new Room(c, 384, 106, 116, 392, 120);
		arms.w("fort_rack", 117.4, 0, 0).w("fort_rack", 119.4, 0, 1).s("fort_rack", 390.6, 0, 2).e("fort_locker", 118.7, 0, 1).e("fort_locker", 117.0, 0, 0);
		arms.n("fort_helmets", 386.6, 1.6, 7).n("fort_helmets", 386.6, 2.4, 2).in("workbench", 388.2, 0, 118.2, 0, 1).in("crate_long", 385.8, 0, 116.6, 0, 0);
		arms.in("crate_long", 385.8, 0.5, 116.6, 4, 1).in("crate_imperial", 392.2, 0, 120.3, 0, 1).in("fort_tray", 388.5, 4.2, 118.5, 0, 0).in("fort_tray", 390.5, 4.2, 118.5, 0, 1).in("fort_tray", 386.5, 4.2, 118.5, 0, 2);
		arms.s("fort_wheel", 385.2, 2.6, 0);

		Works.glow(c, 384, 109, 116, 392, 120, 4, 14);

		// The control room: desks in the bay over the yard, a table with the land on it, screens on the back wall.
		Room control = new Room(c, 384, 112, 104, 392, 120);
		int k = 0;

		for (double z : new double[] {108.6, 110.7, 113.6, 115.7}) {
			c.prop("fort_console", 394.45, 112, z, 90, k++);
			c.prop("fort_chair", 393.0, 112, z + 0.15, k * 17 - 40 + 180, 0);
		}

		control.lamp("holo_table", 388.6, 0, 112.4, 0, 0).w("fort_screen", 107.2, 2.6, 0).w("fort_screen", 109.2, 2.6, 1).w("fort_screen", 116.0, 2.6, 2).w("fort_screen", 118.0, 2.6, 0);
		control.w("machine_tall", 106.0, 0, 1).w("fort_locker", 119.6, 0, 3).w("fort_console", 117.0, 0, 5).w("fort_console", 108.2, 0, 3);
		control.in("fort_tray", 389.5, 4.2, 107.5, 90, 0).in("fort_tray", 389.5, 4.2, 109.5, 90, 1).in("fort_tray", 389.5, 4.2, 115.5, 90, 2).in("fort_duct", 391.4, 4.0, 116.5, 90, 0).in("fort_duct", 391.4, 4.0, 114.5, 90, 1).in("fort_duct", 391.4, 4.0, 108.5, 90, 0);
		control.in("fort_desk", 387.6, 0, 119.4, 180, 0).in("fort_chair", 387.6, 0, 120.3, 190, 0).in("fort_things", 388.3, 0.784, 119.2, 0, 3).in("fort_things", 387.0, 0.784, 119.3, 0, 7);
		control.in("fort_things", 393.4, 0.0, 117.6, 0, 0);
		control.light(394, 3, 112, 9).light(385, 3, 118, 9).light(385, 3, 107, 9);

		Works.glow(c, 385, 115, 105, 393, 119, 5, 14);

		l.alarm(392.5, 114.4, 105.6, 90);

		// The passage: hazard lights, a barrier, the guard's hut.
		l.spot(384.5, 110.6, 111.2, 90, 12);
		Works.light(c, 391, 109, 112, 11);
		Building.lamp(c, "lamp_cage", 391.5, 108.4, 110.5, 0, 0);
		Building.lamp(c, "lamp_cage", 386.5, 108.4, 114.5, 180, 1);
		c.prop("fort_papers", 385.9, 107.4, 110.5, 0, 2);
		l.alarm(382.6, 109.4, 110.5, 0);
	}

	private static void cornerTower(Canvas c, Lamps l) {
		// Below the washroom of the old customs: green tiles, cold water, soap.
		Room wash = new Room(c, 385, 106, 123, 392, 133);
		wash.s("sink", 386.6, 0, 0).s("sink", 387.7, 0, 1).s("sink", 388.8, 0, 0).s("mirror", 386.6, 1.4, 0).s("mirror", 387.7, 1.4, 1).s("mirror", 388.8, 1.4, 2);
		wash.in("wash_tub", 386.2, 0, 130.6, 80, 1).in("wash_tub", 386.2, 0, 128.8, 95, 0).in("airer", 388.8, 0, 129.6, 80, 2).w("fort_locker", 126.0, 0, 2).in("bucket", 387.2, 0, 127.4, 0, 0).in("broom", 389.9, 0, 123.5, 0, 1);
		wash.in("bench_wood", 388.6, 0, 126.4, 90, 0).tubeS(388, 3, 11).tubeN(389.8, 3, 11).in("fort_things", 388.6, 0.45, 126.8, 40, 6);
		Building.run(c, "pipe", 1, Direction.EAST, new int[] {385, 109, 132}, new int[] {385, 109, 124});

		Works.glow(c, 385, 109, 123, 391, 133, 5, 13);

		// Above the watch: a stove, a telescope nobody uses, the wait for nothing.
		Room watch = new Room(c, 385, 112, 122, 392, 133);
		watch.lamp("stove_iron", 389.6, 0, 122.6, 0, 0).in("table_round", 387.4, 0, 129.0, 0, 0).in("chair_wood", 386.3, 0, 129.2, -80, 2).in("chair_wood", 388.4, 0, 128.2, 60, 0).in("fort_things", 387.4, 0.76, 129.0, 20, 2);
		watch.w("fort_rack", 127.6, 0, 1).s("settle", 387.6, 0, 1).s("map_wall", 389.8, 1.0, 2).in("rug_round", 387.4, 0, 129.0, 0, 1).w("fort_scratch", 129.0, 1.2, 6).in("fort_things", 387.1, 0.46, 132.6, 0, 4);
		watch.lamp("lamp_oil_hung", 387.5, 4, 128.5, 0, 0).in("crate_open", 390.6, 0, 131.9, 0, 0).e("poster", 131.0, 1.2, 1).light(388, 3, 125, 9);
	}

	// --- Customs house -------------------------------------------------------------------------------

	private static void store(Canvas c, Lamps l) {
		Room store = new Room(c, 391, 106, 86, 399, 96);
		store.in("crate_stack", 391.9, 0, 91.9, 90, 0).in("crate_imperial", 391.7, 0, 89.8, 0, 0).in("crate_imperial", 391.75, 0.9, 89.5, 184, 2).in("crate_stack", 392.4, 0, 87.0, 0, 2).in("crate_metal", 394.6, 0, 86.6, 5, 1);
		store.in("barrel", 392.0, 0, 96.3, 0, 0).in("barrel", 392.9, 0, 96.2, 0, 1).in("sacks", 399.0, 0, 91.6, 90, 0).in("cargo_pallet", 398.5, 0, 86.7, 0, 1).in("handcart", 394.6, 0, 95.0, 80, 1);
		store.w("fort_roster", 94.0, 2.0, 1).in("fort_duct", 395.5, 4.6, 86.6, 0, 1).e("tool_rack", 95.4, 1.3, 2).in("scale_floor", 399.2, 0, 89.9, 90, 0);
		store.in("fort_lever", 392.6, 0, 94.7, -120, 1);

		Works.glow(c, 392, 109, 88, 398, 95, 5, 13);

		// The loft: old goods that nobody ever claimed.
		c.prop("crate_wood", 394.0, 112, 86.5, 10, 1);
		c.prop("crate_open", 395.2, 112, 86.4, 0, 5);
		c.prop("barrel_open", 396.4, 112, 86.5, 0, 3);
		c.prop("rope_coil", 397.5, 112, 86.5, 0, 2);
		c.prop("chain_hung", 397.5, 115, 91.5, 0, 1);
		Works.light(c, 395, 114, 87, 8);
		c.prop("lantern_hung", 394.5, 115, 87.5, 0, 0);

		// Steel tubes on the frames.
		l.tube(391.5, 110.0, 91.5, -90, 11);
		l.tube(399.5, 110.0, 92.5, 90, 11);
	}

	private static void mess(Canvas c, Lamps l) {
		Room mess = new Room(c, 401, 106, 86, 413, 96);
		mess.in("fort_table", 405.6, 0, 88.6, 0, 1).in("fort_table", 409.6, 0, 88.6, 0, 0).in("fort_table", 405.6, 0, 92.4, 0, 2).in("fort_table", 409.6, 0, 92.4, 0, 3);
		mess.in("campfire", 414.4, 0, 90.9, 0, 0).in("found_stew", 414.4, 0, 90.9, -90, 0).light(413, 1, 90, 13).in("chair_arm", 412.4, 0, 92.8, -134, 0).in("chair_arm", 412.6, 0, 88.8, -40, 1).in("rug_round", 412.0, 0, 90.9, 0, 0);

		Works.glow(c, 402, 109, 87, 413, 96, 4, 13);

		// The kitchen corner: a hatch of steel in front of the old range.
		mess.n("stove_iron_off", 403.0, 0, 1).n("counter_2", 404.9, 0, 1).n("pots_hung", 404.9, 1.3, 0).in("fort_things", 401.6, 0, 87.3, 0, 3).w("shelf_crockery", 87.2, 1.4, 1);
		mess.n("fort_banner", 408.5, 4.6, 0);
		// The Empire's sign as a target for knives; the great scales as a hat stand.
		mess.in("fort_balance", 412.9, 0, 95.3, 20, 0).s("fort_papers", 411.0, 1.5, 3).s("notices", 406.7, 1.4, 1);
		mess.in("accordion", 413.0, 0.46, 87.0, 60, 1).in("bench_wood", 413.0, 0, 87.0, 90, 1).e("clock_wall", 87.5, 2.2, 0).e("fort_helmets", 94.6, 2.0, 1);
		mess.lamp("lamp_oil_hung", 405.5, 4, 90.5, 0, 0).lamp("lamp_oil_hung", 409.5, 4, 90.5, 0, 1).s("fort_tube", 403.0, 2.6, 0).in("fort_arms", 413.5, 4.0, 90.9, 90, 1);
		mess.s("poster", 402.6, 1.2, 4).s("map_wall", 404.0, 1.0, 0);
	}

	private static void barracks(Canvas c, Lamps l) {
		Room beds = new Room(c, 401, 112, 86, 413, 96);
		double[] north = {404.6, 406.4, 409.6, 411.2};

		for (int i = 0; i < north.length; i++) {
			beds.in("fort_bunk", north[i], 0, 87.1, 0, i);
		}

		beds.in("fort_bunk", 405.0, 0, 95.9, 180, 4).in("fort_bunk", 406.6, 0, 95.9, 180, 5).in("fort_bunk", 410.6, 0, 95.9, 180, 2);
		beds.e("fort_locker", 88.0, 0, 1).e("fort_locker", 89.7, 0, 3).e("fort_locker", 91.4, 0, 2).e("fort_locker", 95.9, 0, 0).e("fort_papers", 94.2, 1.2, 1);
		beds.in("table_low", 408.5, 0, 91.4, 0, 2).in("fort_things", 408.4, 0.42, 91.4, 0, 2).in("stool", 407.4, 0, 91.2, 0, 1).in("stool", 409.6, 0, 91.7, 0, 0).in("cushions", 408.4, 0, 92.6, 0, 1);
		beds.in("rug_long", 408.5, 0, 91.4, 0, 1).in("fort_things", 412.4, 0, 87.2, 0, 6).in("lute", 412.8, 0, 93.3, 100, 0).in("fort_things", 407.9, 0, 86.7, 0, 5).in("radio", 409.0, 0.42, 91.2, 20, 0);
		beds.in("fort_things", 403.9, 0, 86.5, 0, 0).n("fort_scratch", 403.0, 2.4, 6).w("fort_roster", 88.2, 1.7, 2).in("drum", 403.4, 0, 94.6, 0, 1).in("fort_things", 403.4, 0.9, 94.6, 0, 1);
		beds.lamp("lamp_oil_hung", 408.5, 4, 91.5, 0, 1).light(405, 3, 91, 9).light(412, 3, 91, 9);
		Building.span(c, "span_laundry", 402.0, 117.6, 93.4, 413.0, 118.1, 93.4, 5);
	}

	// --- South hall ----------------------------------------------------------------------------------

	private static void southHall(Canvas c, Lamps l) {
		Room garage = new Room(c, 395, 106, 126, 407, 133);
		garage.in("fort_skimmer", 397.6, 0, 130.0, 180, 0).in("fort_skimmer", 399.6, 0, 130.2, 176, 2).in("fort_skimmer", 403.6, 0, 129.6, 150, 1);
		garage.s("workbench", 401.8, 0, 2).s("tool_rack", 401.6, 1.4, 1).s("tool_rack", 403.6, 1.4, 4).in("tool_rack", 395.5, 1.4, 129.0, -90, 3).in("drum", 396.0, 0, 132.8, 0, 2).in("drum", 397.1, 0, 133.0, 0, 0);
		garage.in("fuel_hose", 398.4, 0, 132.6, 90, 0).in("gas_bottles", 406.9, 0, 128.0, 90, 1).in("crate_metal", 406.6, 0, 132.9, 90, 3).in("crate_imperial", 406.8, 0, 126.9, 0, 2).in("scrap_heap", 405.5, 0, 131.9, 30, 3);
		garage.in("fort_duct", 398.0, 4.0, 133.0, 0, 1).in("fort_duct", 400.0, 4.0, 133.0, 0, 0).in("chain_hung", 403.5, 3, 129.5, 0, 0).w("fort_papers", 131.0, 1.5, 0).w("poster", 127.4, 1.3, 1).in("fort_things", 402.3, 0.9, 133.0, 0, 1);

		Works.glow(c, 396, 109, 126, 407, 133, 4, 14);

		Room power = new Room(c, 409, 106, 126, 418, 133);
		power.in("fort_transformer", 414.6, 0, 132.0, 180, 0).in("fort_transformer", 417.2, 0, 129.0, 90, 0).s("machine_tall", 412.4, 0, 1).s("machine_tall", 411.3, 0, 0).e("machine_tall", 132.6, 0, 2);
		power.w("fort_console", 129.9, 0, 4).e("fort_screen", 126.9, 2.4, 1).in("fort_lever", 415.4, 0, 127.4, 180, 0).in("fort_tray", 413.5, 4.2, 129.5, 0, 0).in("fort_tray", 415.5, 4.2, 129.5, 0, 1).in("fort_tray", 411.5, 4.2, 129.5, 0, 2);
		power.in("fort_floor_cable", 413.5, 0, 129.5, 90, 0).in("fort_things", 411.0, 0, 126.7, 0, 4);
		Works.glow(c, 409, 109, 126, 418, 133, 5, 12);
		l.alarm(415.5, 108.2, 126.5, 0);
	}

	// --- The old light -------------------------------------------------------------------------------

	private static void light(Canvas c, Lamps l) {
		// Below: the keepers' room. The lens was set down here when the lamp went out.
		Room keeper = new Room(c, 427, 106, 107, 438, 118);
		keeper.in("fort_lens", 435.0, 0, 114.8, 60, 0).in("crate_open", 436.4, 0, 112.6, 90, 5).in("table_plank", 431.6, 0, 111.4, 20, 0).in("fort_things", 431.8, 0.76, 111.4, 0, 5).in("chair_wood", 431.4, 0, 112.4, 190, 2);
		keeper.in("barrel", 434.6, 0, 109.0, 0, 2).in("rope_coil", 433.4, 0, 108.2, 0, 1).in("clock_stand", 436.2, 0, 110.0, 60, 0).light(432, 3, 113, 10).lamp("lamp_oil_hung", 432.5, 3, 112.9, 0, 1).in("crate_imperial", 429.7, 0, 109.4, 30, 1);

		Works.glow(c, 428, 109, 109, 436, 117, 5, 12);

		// In the middle the captain sleeps, or does not.
		Room sleep = new Room(c, 427, 112, 107, 438, 118);
		sleep.in("bed_iron", 435.4, 0, 114.6, -50, 2).in("table_side", 436.4, 0, 112.8, 0, 1).in("fort_things", 436.4, 0.6, 112.8, 0, 7).in("rug_big", 432.4, 0, 112.6, 0, 1).in("wardrobe", 430.0, 0, 116.6, 145, 2);
		sleep.in("bookcase", 433.0, 0, 117.5, 180, 0).in("chair_arm", 431.6, 0, 113.8, 150, 2).in("table_low", 430.6, 0, 112.9, 30, 0).in("fort_things", 430.6, 0.42, 112.9, 60, 4).in("chest", 434.0, 0, 109.4, 10, 1);
		sleep.lamp("lamp_oil_hung", 432.5, 3, 112.9, 0, 0).light(431, 2, 114, 8);

		Works.glow(c, 428, 115, 109, 436, 117, 5, 12);

		// Above the office: glass, a desk with its back to the sea, a rest for a hammer.
		Room office = new Room(c, 427, 118, 107, 438, 118);
		office.in("fort_desk", 434.6, 0, 112.5, 90, 0).in("fort_chair", 435.9, 0, 112.5, 80, 0).in("fort_hammer", 432.5, 0, 117.2, 180, 0).in("fort_wheel", 432.4, 3.0, 118.6, 180, 0);
		office.lamp("holo_table", 430.6, 0, 113.9, 40, 0).in("fort_console", 436.6, 0, 115.6, 128, 1).in("fort_banner", 429.6, 3.9, 117.2, 210, 0).in("fort_things", 434.8, 0.784, 113.3, 90, 0).in("found_ledger", 434.7, 0.806, 112.66, -96, 0);
		Works.glow(c, 428, 121, 109, 436, 117, 4, 15);
	}

	// --- Under the ground ----------------------------------------------------------------------------

	private static void cells(Canvas c, Lamps l) {
		// Six cells, six people. (Each room is x..x+4, z0..z0+4; the northern ones have their bars in the south.)
		Room[] cell = new Room[6];

		for (int i = 0; i < 6; i++) {
			int x = FortCells.CELL_X[i % 3];
			cell[i] = i < 3 ? new Room(c, x, 99, 104, x + 4, 108) : new Room(c, x, 99, 116, x + 4, 120);
		}

		// A fisherman: nets knotted from the blanket's threads, a boat over the bed.
		cell[0].n("fort_cot", 405.6, 0, 0).n("fort_scratch", 405.6, 1.6, 0).in("net_heap", 407.6, 0, 105.4, 10, 0).in("shells", 407.4, 0, 107.0, 0, 2).in("bucket", 404.6, 0, 107.6, 0, 0).w("fort_tally", 106.8, 1.5, 0);
		// Somebody who taught: verses round all walls, books that were bricks.
		cell[1].n("fort_cot", 411.6, 0, 1).n("fort_scratch", 411.4, 1.6, 5).n("fort_scratch", 413.6, 1.5, 5).e("fort_scratch", 106.2, 1.4, 5).w("fort_scratch", 106.6, 1.5, 4).in("books_stack", 413.9, 0, 104.8, 20, 1).in("bucket", 414.4, 0, 107.6, 0, 3);
		// A player: a board on the floor's stones, buttons for men.
		cell[2].n("fort_cot", 417.6, 0, 2).n("fort_scratch", 419.6, 1.4, 6).in("fort_things", 418.6, 0, 106.6, 0, 2).in("cushions", 419.9, 0, 107.2, 0, 2).in("bucket", 416.6, 0, 107.6, 0, 2).e("fort_tally", 106.6, 1.5, 5);
		// One who was good with his hands: he loosened the grille's stones and was moved before he was through.
		cell[3].s("fort_cot", 405.4, 0, 1).in("rubble", 407.0, 0, 120.0, 0, 1).in("fort_things", 407.8, 0, 118.4, 40, 4).w("fort_tally", 118.0, 1.6, 2).in("bucket", 404.6, 0, 116.6, 0, 3).e("fort_soot", 118.6, 0.8, 0);
		// Two who were held together: two names in one rope, one blanket.
		cell[4].s("fort_cot", 411.4, 0, 0).s("fort_scratch", 413.4, 1.5, 7).in("cushions", 413.6, 0, 119.6, 0, 0).e("fort_scratch", 118.4, 1.4, 2).in("candles", 414.3, 0, 117.0, 0, 1).in("bucket", 410.6, 0, 116.6, 0, 0);
		// An old one who fed birds through the grille and knew the days of the year.
		cell[5].s("fort_cot", 417.6, 0, 2).s("fort_scratch", 419.6, 1.5, 4).w("fort_scratch", 118.6, 1.4, 1).e("fort_scratch", 118.2, 1.5, 1).in("sack_open", 420.2, 0, 119.9, 0, 0).in("tuft", 419.0, 0, 120.4, 0, 1).in("bucket", 416.6, 0, 116.6, 0, 1);

		for (int i = 0; i < 6; i++) {
			cell[i].light(cell[i].x0() + 2, 3, i < 3 ? 106 : 118, 13);
		}

		// The corridor.
		c.prop("fort_desk", 420.4, 99, 113.6, 180, 0);
		c.prop("fort_chair", 420.4, 99, 114.5, 190, 0);
		c.prop("fort_things", 419.9, 99.784, 113.4, 0, 3);
		c.prop("fort_roster", 409.5, 101.0, 110.5, 0, 1);
		// (The bell of the tower: whoever comes in from the wall passes under its rope.)
		c.prop("bell_hung", 423.5, 109, 115.4, 0, 1);
		c.prop("found_keypad", 421.5, 100.45, 110.01, 0, 0);
		l.alarm(415.5, 101.6, 110.5, 0);
		l.alarm(403.5, 101.6, 110.5, 0);
		c.prop("lifebuoy", 403.5, 100.4, 114.5, 180, 1);

		// The round room. A child was here for a long time.
		Room round = new Room(c, 428, 99, 108, 437, 117);
		round.in("bed_child", 432.0, 0, 109.6, 90, 1).in("toy_boat", 435.4, 0, 113.6, 40, 1).in("shells", 434.6, 0, 114.6, 0, 1).in("shells", 433.4, 0, 115.5, 70, 3).in("doll", 431.3, 0.42, 109.5, 60, 2).in("bucket", 429.6, 0, 115.0, 0, 0);
		round.in("rug_round", 432.6, 0, 112.8, 0, 1).in("books_stack", 433.9, 0, 109.7, 0, 0).in("stool", 435.6, 0, 111.4, 0, 0);
		double[][] tally = {{432.5, 116.5, 180}, {430.0, 115.6, -142}, {435.2, 115.4, 140}, {429.0, 110.0, -52}};

		for (int i = 0; i < tally.length; i++) {
			c.prop("fort_tally", tally[i][0], 100.2 + (i & 1) * 0.2, tally[i][1], (float) tally[i][2], i);
		}

		c.prop("drawings", 435.7, 99.7, 109.9, 44, 3);
		c.prop("fort_scratch", 428.6, 100.3, 113.2, -90, 0);
	}

	private static void vaults(Canvas c, Lamps l) {
		Room hall = new Room(c, 391, 99, 98, 401, 121);
		hall.w("fort_evidence", 103.0, 0, 0).w("fort_evidence", 105.2, 0, 1).in("fort_evidence", 392.4, 0, 106.5, 180, 2).in("crate_open", 393.4, 0, 102.6, 0, 4).in("chest", 393.0, 0, 103.3, 30, 2);
		hall.in("barrel_lying", 391.8, 0, 99.2, 90, 0).in("barrel_lying", 391.8, 0, 100.4, 90, 1).in("barrel", 393.3, 0, 98.5, 0, 2).in("crate_stack", 400.7, 0, 104.4, 90, 0).in("crate_stack", 400.6, 0, 107.0, 90, 1);
		hall.in("sacks", 394.0, 0, 110.4, 90, 1).in("salt_heap", 392.0, 0, 109.4, 0, 1).in("crate_wood", 398.0, 0, 110.2, 0, 2).in("crate_wood", 398.2, 0, 109.1, 18, 3).in("crate_imperial", 398.1, 0.9, 109.7, 5, 0);
		hall.in("bones", 400.4, 0, 119.6, 0, 0).in("crab_pots", 400.7, 0, 117.4, 90, 2).in("boat_row_upturned", 395.8, 0, 116.0, 20, 1).in("fort_tray", 399.5, 4.0, 112.5, 0, 0).in("fort_tray", 397.5, 4.0, 112.5, 0, 1);
		hall.lamp("lamp_cage", 401.5, 1.7, 113.9, 90, 0).lamp("lamp_cage", 391.5, 1.7, 118.5, -90, 2).lamp("lantern", 393.1, 0.45, 103.2, 0, 0).w("fort_arms", 113.6, 2.2, 1);
		Works.glow(c, 392, 102, 99, 400, 121, 6, 12);
		// (Somebody's things: they were to be thrown away long ago.)
		hall.in("stool", 393.4, 0, 105.9, 20, 1).in("found_box", 393.4, 0.52, 105.9, 200, 0).in("found_lists", 393.4, 0.62, 102.6, 20, 0);
		hall.e("fort_papers", 100.6, 1.4, 2).in("vines_hung", 392.5, 3, 119.5, 0, 0);

		l.alarm(401.5, 101.6, 109.6, 90);
		l.alarm(389.5, 101.4, 110.4, 90);

		Room ask = new Room(c, 384, 99, 109, 389, 115);
		ask.in("fort_question", 386.4, 0, 112.4, -90, 0).w("fort_screen", 110.6, 2.2, 1).w("medicine_cabinet", 113.6, 1.2, 1).s("fort_console", 387.4, 0, 2).n("fort_locker", 385.0, 0, 0).in("fort_chair", 388.4, 0, 111.4, 60, 0).in("bucket", 384.8, 0, 114.6, 0, 1);
		ask.light(386, 3, 113, 15).tubeN(387.4, 3, 11);
	}

	// --- Under the sky -------------------------------------------------------------------------------

	private static void yard(Canvas c, Lamps l) {
		for (double[] at : FortYard.COUPLINGS) {
			c.prop("fort_coupling", at[0], 106, at[1], 0, 0);
			Works.light(c, (int) at[0], 109, (int) at[1], 9);
		}

		for (int i = 0; i < FortYard.COVER.length; i++) {
			double[] at = FortYard.COVER[i];
			c.prop("fort_barricade", at[0], 106, at[1], (float) at[2], i);
		}

		// Cables from the couplings to the hall, under steel mats.
		c.prop("fort_floor_cable", 406.5, 106, 122.1, 90, 0);
		c.prop("fort_floor_cable", 418.9, 106, 111.6, 90, 0);
		c.prop("fort_floor_cable", 397.4, 106, 106.5, 0, 0);
		c.prop("fort_magnet", 408.0, 115.6, 112.0, 15, 0);
		c.prop("fort_scorch", 404.0, 106, 109.0, 0, 3);

		// Along the arcade and in the porch: what is waiting to be put away, a bench for the ones who wait.
		c.prop("bench_stone", 393.0, 106, 98.4, 0, 1);
		c.prop("crate_imperial", 399.0, 106, 98.7, 10, 1);
		c.prop("crate_imperial", 400.2, 106, 98.6, 0, 0);
		c.prop("barrel_open", 401.6, 106, 98.6, 0, 0);
		c.prop("bench_wood", 412.2, 106, 98.4, 0, 0);
		c.prop("fort_things", 411.8, 106.45, 98.4, 0, 7);
		c.prop("notices", 406.6, 107.4, 98.5, 0, 2);
		c.prop("fort_things", 407.2, 106, 98.5, 0, 0);
		c.prop("gas_bottles", 396.2, 106, 124.4, 180, 1);
		c.prop("crate_stack", 407.8, 106, 124.3, 0, 1);
		c.prop("cargo_pallet", 417.2, 106, 124.0, 0, 3);
		c.prop("fuel_hose", 400.4, 106, 124.2, 0, 1);
		c.prop("fort_papers", 411.0, 107.6, 124.5, 180, 0);
		Building.run(c, "pipe", 1, Direction.NORTH, new int[] {409, 109, 124}, new int[] {418, 109, 124});
		Building.run(c, "cable", 2, Direction.SOUTH, new int[] {397, 114, 98}, new int[] {397, 107, 98});

		// Signs and lamps on the walls; the lane by the curtain wall and the arcade's western end stay dark.
		c.prop("fort_arms", 420.5, 109.2, 111.5, 90, 0);
		c.prop("fort_banner", 420.5, 110.8, 107.5, 90, 0);
		l.spot(420.5, 108.8, 104.9, 90, 12);
		l.spot(420.5, 108.8, 114.3, 90, 11);
		l.alarm(420.5, 108.4, 101.6, 90);
		l.alarm(394.5, 108.4, 121.4, -90);
		l.alarm(403.5, 114.2, 102.5, 0);
		l.spot(415.5, 110.6, 102.5, 0, 11);
		l.spot(405.5, 113.0, 122.5, 180, 11);

		// The gallery over the arcade: guards lean here; a kettle, a chair out of the hall.
		Building.lamp(c, "lamp_cage", 410.5, 112.8, 98.5, 0, 2);
		c.prop("chair_wood", 411.6, 112, 98.6, 20, 1);
		c.prop("fort_things", 412.4, 112, 98.4, 0, 3);
		c.prop("crate_metal", 393.4, 112, 98.7, 0, 2);
		c.prop("crate_small", 398.2, 112, 98.4, 30, 0);
		l.alarm(399.5, 114.0, 99.5, 0);

		// The terrace at the light.
		l.search(422.6, 112, 117.9, 120, 11);
		c.prop("crate_imperial", 422.8, 112, 104.4, 0, 1);
		c.prop("fort_cannon", 422.8, 112, 109.6, 90, 0);
		c.prop("bench_stone", 424.4, 106, 114.8, 90, 0);
		Building.lamp(c, "lantern", 422.5, 106, 118.4, 0, 1);

		// The bastion: the old gun and the new one.
		c.prop("fort_turret", 418.4, 106, 98.4, 180, 2);
		c.prop("crate_imperial", 415.8, 106, 97.4, 0, 0);
		c.prop("crate_long", 422.6, 106, 99.4, 30, 1);
	}

	private static void outside(Canvas c, Lamps l) {
		// Before the gate.
		c.prop("fort_sentry", 375.4, 106, 107.8, 90, 0);
		Works.light(c, 374, 108, 107, 10);
		c.prop("fort_boom", 375.3, 106, 109.4, 90, 0);
		c.prop("fort_barricade", 373.0, 106, 116.0, 70, 1);
		c.prop("fort_barricade", 376.8, 106, 118.4, 30, 2);
		c.prop("fort_barricade", 377.2, 106, 105.3, 110, 0);
		Building.lamp(c, "lamp_double", 370.6, c.ground(370, 116, 112), 116.2, 90, 0);
		c.prop("sign_board", 372.6, 107.2, 106.4, 90, 9);

		// Loading yard.
		l.spot(382.5, 109.0, 99.0, 90, 11);
		c.prop("fort_things", 380.9, 105, 96.6, 0, 3);

		// The landing pad.
		c.prop("fuel_pump", 424.8, 110, 131.2, -40, 1);
		c.prop("fuel_hose", 426.4, 110, 131.6, 30, 2);
		c.prop("crate_imperial", 424.4, 110, 137.8, 10, 1);
		c.prop("crate_imperial", 424.6, 110, 139.0, 0, 0);
		c.prop("fort_barricade", 429.4, 110, 128.2, 0, 1);
		c.prop("pad_ring", 432.5, 110, 135.5, 0, 0);
		l.spot(429.5, 112.0, 121.5, 0, 10);

		// The mechanics' catwalk, the cave, the ledge.
		c.prop("crate_small", 435.6, 104, 128.6, 0, 1);
		c.prop("tool_rack", 429.5, 105.3, 127.5, -90, 2);
		c.prop("lantern_off", 434.6, 104, 128.7, 0, 0);
		c.prop("boat_row_broken", 420.8, 88, 126.0, 160, 0);
		c.prop("crab_pots", 417.0, 88, 128.4, 60, 0);
		c.prop("chain_pile", 423.6, 88, 126.0, 0, 1);
		c.prop("net_heap", 418.4, 88, 121.9, 0, 0);
		Building.lamp(c, "lantern", 416.6, 88, 125.4, 0, 0);
		c.prop("bones", 389.0, 88, 140.0, 40, 1);
		c.prop("boat_row_upturned", 401.0, 88, 140.4, 70, 0);
		c.prop("driftwood_big", 394.0, 88, 141.0, 10, 1);
		c.prop("fort_net", 442.5, 107, 111.5, -90, 0);
		c.prop("lantern_off", 380.6, 102, 137.6, 0, 1);
		c.prop("barrel", 386.4, 102, 137.6, 0, 2);
	}
}
