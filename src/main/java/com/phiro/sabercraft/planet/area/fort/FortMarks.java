package com.phiro.sabercraft.planet.area.fort;

import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: the names of the Customs Fort: where one stands, looks, hides and patrols. */
final class FortMarks {
	private FortMarks() {
	}

	static void build(Canvas c) {
		places(c);
		ways(c);
		guards(c);
		zones(c);
	}

	private static void places(Canvas c) {
		c.mark("travel.fort", 366.5, c.ground(366, 127), 127.5, -110);
		c.mark("fort.road", 371.5, c.ground(371, 120), 120.5, -130);
		c.mark("fort.gate", 379.5, 106, 112.5, -90);
		c.mark("fort.gate.in", 391.5, 106, 112.5, -90);
		c.mark("fort.lookout", 372.4, 135, 82.6, -52);
		c.mark("fort.lookout.2", 370.9, 129, 81.6, -52);
		c.mark("fort.wreck", 368.6, 121, 84.6, -50);

		c.mark("fort.yard", 396.5, 106, 112.5, -90);
		c.mark("fort.yard.middle", 408.0, 106, 112.0, 90);
		c.mark("fort.magnet", 408.0, 106, 112.0, 0);

		for (int i = 0; i < 3; i++) {
			c.mark("fort.coupling." + (i + 1), FortYard.COUPLINGS[i][0], 106, FortYard.COUPLINGS[i][1], 0);
		}

		// Doors the captain's soldiers come through; where he stands first.
		c.mark("fort.yard.door.1", 409.5, 106, 99.5, 0);
		c.mark("fort.yard.door.2", 413.5, 106, 124.2, 180);
		c.mark("fort.yard.door.3", 392.6, 106, 112.5, -90);
		c.mark("fort.yard.boss", 418.6, 106, 116.5, 90);

		c.mark("fort.barracks", 408.5, 112, 94.6, 180);
		c.mark("fort.mess", 409.4, 106, 95.0, 180);
		c.mark("fort.mess.seat", 405.6, 106.45, 89.35, 180);
		c.mark("fort.mess.seat.2", 409.6, 106.45, 91.65, 0);
		c.mark("fort.mess.fire.seat", 412.4, 106.44, 92.8, -40);
		c.mark("fort.store", 395.5, 106, 95.2, 180);
		c.mark("fort.armoury", 390.4, 106, 118.4, 90);
		c.mark("fort.guardroom", 389.6, 106, 106.8, 60);
		c.mark("fort.guardroom.seat", 387.0, 106.46, 106.7, 0);
		c.mark("fort.washroom", 389.5, 106, 125.2, 0);
		c.mark("fort.watch", 389.5, 112, 126.6, 30);
		c.mark("fort.garage", 401.5, 106, 128.4, 0);
		c.mark("fort.power", 414.6, 106, 128.6, 0);
		c.mark("fort.control", 390.6, 112, 112.5, -90);
		c.mark("fort.control.desk", 392.6, 112, 113.7, -90);
		c.mark("fort.control.seat", 393.0, 112.46, 110.85, -90);
		c.mark("fort.light", 430.4, 106, 113.8, -90);
		c.mark("fort.captain.bed", 435.4, 112.55, 114.6, -50);
		c.mark("fort.office", 432.6, 118, 112.5, -90);
		c.mark("fort.office.seat", 435.9, 118.46, 112.5, 90);
		c.mark("fort.office.window", 429.4, 118, 111.5, 90);

		c.mark("fort.cells", 419.5, 99, 112.5, 90);
		c.mark("fort.cells.stair", 422.5, 106, 103.5, 0);
		double[][] cell = {{406.5, 106.6, 0}, {412.5, 106.6, 0}, {417.4, 106.3, 0}, {406.3, 118.0, 180}, {412.5, 118.0, 180}, {418.5, 118.2, 180}};

		for (int i = 0; i < 6; i++) {
			c.mark("fort.cell." + (i + 1), cell[i][0], 99, cell[i][1], (float) cell[i][2]);
			c.mark("fort.cell." + (i + 1) + ".door", cell[i][0] + 0.0, 99, i < 3 ? 110.6 : 114.4, i < 3 ? 180 : 0);
		}

		c.mark("fort.elin", 433.0, 99, 113.4, 90);
		c.mark("fort.elin.door", 425.5, 99, 112.5, -90);
		c.mark("fort.elin.bed", 432.0, 99.42, 109.6, 90);
		c.mark("fort.elin.wall", 432.5, 99, 115.4, 0);
		c.mark("fort.question", 388.0, 99, 112.6, 90);
		c.mark("fort.evidence", 393.0, 99, 104.6, 90);
		c.mark("fort.vaults", 397.0, 99, 113.0, -90);

		c.mark("fort.pad", 432.5, 110, 136.6, 180);
		c.mark("fort.pad.edge", 432.5, 110, 124.5, 0);
	}

	/** The three ways in, the places where they cross, what one can do on them. */
	private static void ways(Canvas c) {
		// The crane.
		c.mark("fort.crane", 378.6, 105, 97.0, 180);
		c.mark("fort.crate", FortGear.LIFT_LOW[0], 105.16, FortGear.LIFT_LOW[2] + 0.2, -90);
		c.mark("fort.crate.in", FortGear.LIFT_IN[0], 106, FortGear.LIFT_IN[2] + 0.2, -90);
		c.mark("fort.crane.in", 392.6, 106, 93.6, 0);
		c.mark("fort.fence", 364.6, c.ground(364, 98), 98.5, -90);

		// The cliff and the roofs.
		c.mark("fort.cliff", 364.8, c.ground(364, 136), 136.5, -90);
		c.mark("fort.cliff.1", 380.5, 102, 138.5, -90);
		c.mark("fort.cliff.2", 396.2, 102, 138.5, -90);
		c.mark("fort.cliff.3", 400.5, 88, 138.6, -90);
		c.mark("fort.cliff.4", 420.5, 88, 129.5, 180);
		c.mark("fort.cliff.5", 440.5, 88, 120.5, 180);
		c.mark("fort.cliff.6", 442.0, 103, 113.5, 180);
		c.mark("fort.catwalk", 430.5, 104, 128.6, 0);
		c.mark("fort.grate", 412.0, 88, 123.5, 90);
		c.mark("fort.grate.in", 392.5, 99, 120.0, 180);
		c.mark("fort.roofs.1", 439.6, 112, 106.6, 140);
		c.mark("fort.roofs.2", 423.6, 112, 106.6, 0);
		c.mark("fort.roofs.3", 405.5, 112, 99.0, 0);
		c.mark("fort.roofs.4", 398.4, 118, 91.6, 90);
		c.mark("fort.roofs.5", 390.4, 118, 116.6, 0);
		c.mark("fort.roofs.6", 408.5, 112, 129.5, 0);
		c.mark("fort.duct.1", 410.5, 106, 127.0, 0);
		c.mark("fort.duct.2", 401.4, 99, 121.4, 90);

		// What draws them away, what can be switched.
		c.mark("fort.distract.generator", 388.9, 104, 79.6, 180);
		c.mark("fort.distract.kennel", 397.2, 104, 81.6, 180);
		c.mark("fort.distract.bell", 423.5, 106, 115.4, 0);
		c.mark("fort.distract.radio", 403.4, 112, 93.6, 0);
		c.mark("fort.switch.power", 415.4, 106, 128.4, 180);
		c.mark("fort.switch.cells", 420.4, 99, 112.6, 0);
		c.mark("fort.switch.gate", 389.0, 112, 118.4, 0);
		c.mark("fort.switch.alarm", 391.2, 112, 106.0, -90);
		c.mark("fort.wall.hole", 382.8, c.ground(382, 82, 110), 82.5, -90);

		double[][] hide = {{388.6, 106, 90.6}, {393.6, 106, 87.7}, {393.5, 106, 99.4}, {401.4, 106, 124.4}, {419.4, 106, 123.9}, {385.5, 104, 83.6}, {372.9, 105, 95.0}, {399.6, 99, 105.7}, {413.6, 112, 98.6}, {381.6, c.ground(381, 123, 110), 123.6}};

		for (int i = 0; i < hide.length; i++) {
			c.mark("fort.hide." + (i + 1), hide[i][0], hide[i][1], hide[i][2], -90);
		}
	}

	private static void guards(Canvas c) {
		double[][] post = {
			{376.6, 106, 109.6, 90}, {376.6, 106, 116.6, 70}, {380.0, 105, 97.4, 90}, {386.2, 112, 90.5, 90}, {386.6, 118, 109.2, 90},
			{410.4, 112, 99.2, 0}, {423.8, 112, 114.6, 100}, {391.0, 106, 107.0, 160}, {391.6, 112, 112.6, -90}, {419.4, 99, 113.0, 90},
			{429.8, 110, 130.5, 20}, {400.4, 106, 127.2, 180}, {394.2, 104, 82.0, 180}, {388.6, 118, 124.4, 90}, {418.9, 106, 105.0, 90}, {396.8, 99, 108.0, 0}
		};

		for (int i = 0; i < post.length; i++) {
			c.mark("fort.post." + (i + 1), post[i][0], post[i][1], post[i][2], (float) post[i][3]);
		}

		// a: round the yard. b: the walls and the roofs in the south. c: outside, gate and loading yard. d: under the ground. e: the service yard and the store.
		patrol(c, "a", new double[][] {{397.5, 106, 103.5}, {417.0, 106, 103.0}, {416.6, 106, 121.0}, {397.5, 106, 120.6}});
		patrol(c, "b", new double[][] {{386.0, 112, 88.5}, {386.0, 112, 101.4}, {386.4, 112, 124.4}, {406.8, 112, 129.0}});
		patrol(c, "c", new double[][] {{377.2, 106, 109.3}, {374.6, 105, 101.0}, {373.4, 105, 90.6}, {374.6, 106, 116.8}});
		patrol(c, "d", new double[][] {{417.5, 99, 112.5}, {404.0, 99, 112.5}, {396.2, 99, 101.0}, {396.2, 99, 119.6}});
		patrol(c, "e", new double[][] {{388.8, 104, 80.8}, {397.0, 104, 82.4}, {396.6, 106, 87.4}, {389.5, 106, 95.6}});

		double[][] cover = {{402.0, 114.4}, {413.9, 105.7}, {396.7, 112.2}, {413.9, 118.0}, {408.6, 102.5}, {419.5, 113.8}, {405.5, 124.6}, {415.5, 124.6}, {407.4, 101.4}, {395.4, 101.8}};

		for (int i = 0; i < cover.length; i++) {
			c.mark("fort.cover." + (i + 1), cover[i][0], 106, cover[i][1], 0);
		}

		double[][] idle = {{389.6, 106, 95.0, 0}, {412.2, 106, 99.4, 0}, {388.7, 112, 107.2, 90}, {392.4, 118, 95.4, 90}, {424.6, 112, 109.6, 90}, {405.4, 112, 91.6, -90}};

		for (int i = 0; i < idle.length; i++) {
			c.mark("fort.idle." + (i + 1), idle[i][0], idle[i][1], idle[i][2], (float) idle[i][3]);
		}

		// The wall walk, for whoever passes the walls: north to south and on over the hall.
		double[][] wall = {{386.4, 112, 86.6, 90}, {386.0, 112, 94.5, 90}, {386.4, 112, 102.4, 180}, {386.5, 112, 121.6, 0}, {394.6, 112, 129.0, -90}, {414.6, 112, 126.2, 0}};

		for (int i = 0; i < wall.length; i++) {
			c.mark("fort.wall." + (i + 1), wall[i][0], wall[i][1], wall[i][2], (float) wall[i][3]);
		}

		// What is hidden.
		c.mark("find.fort.1", 369.4, 107, 58.6, 180);
		c.mark("find.fort.2", 397.2, 112, 87.4, 0);
		c.mark("find.fort.3", 406.2, 99, 99.8, 180);
		c.mark("find.fort.4", 413.4, 91, 126.4, 90);
		c.mark("find.fort.5", 438.4, 112, 118.6, -45);
		c.mark("find.fort.6", 439.5, 128, 115.5, -60);
		c.mark("leap.fort.1", 415.4, 91, 126.4, 90);
		c.mark("leap.fort.2", 438.6, 128, 115.4, -60);
		c.mark("push.fort.1", 417.0, 88, 123.5, 90);
	}

	private static void patrol(Canvas c, String name, double[][] at) {
		for (int i = 0; i < at.length; i++) {
			double[] to = at[(i + 1) % at.length];
			c.mark("fort.patrol." + name + "." + (i + 1), at[i][0], at[i][1], at[i][2], (float) -Math.toDegrees(Math.atan2(to[0] - at[i][0], to[2] - at[i][2])));
		}
	}

	private static void zones(Canvas c) {
		c.zone("area.fort", 362, 78, 56, 466, 150, 164, false);
		c.zone("in.fort.gate", 384, 106, 110, 394, 111, 115, false);
		c.zone("in.fort.guardroom", 384, 106, 104, 393, 111, 109, true);
		c.zone("in.fort.armoury", 384, 106, 116, 393, 111, 121, true);
		c.zone("in.fort.control", 384, 112, 104, 395, 117, 121, true);
		c.zone("in.fort.washroom", 385, 106, 123, 393, 111, 134, true);
		c.zone("in.fort.watch", 385, 112, 122, 393, 117, 134, true);
		c.zone("in.fort.store", 391, 106, 86, 400, 117, 97, true);
		c.zone("in.fort.mess", 401, 106, 86, 415, 111, 97, true);
		c.zone("in.fort.barracks", 401, 112, 86, 414, 122, 97, true);
		c.zone("in.fort.garage", 395, 106, 126, 408, 111, 134, true);
		c.zone("in.fort.power", 409, 105, 126, 419, 111, 134, true);
		c.zone("in.fort.light", 422, 106, 107, 438, 111, 119, true);
		c.zone("in.fort.captain", 427, 111, 107, 438, 117, 118, true);
		c.zone("in.fort.office", 427, 117, 107, 438, 123, 118, true);
		c.zone("in.fort.vaults", 391, 98, 97, 403, 105, 122, true);
		c.zone("in.fort.strongroom", 403, 98, 98, 409, 103, 103, true);
		c.zone("in.fort.question", 384, 98, 109, 391, 105, 116, true);
		c.zone("in.fort.cells", 403, 98, 104, 424, 105, 121, true);
		c.zone("in.fort.stair", 422, 99, 103, 424, 110, 111, true);
		c.zone("in.fort.elin", 424, 98, 107, 438, 105, 118, true);
		c.zone("in.fort.duct", 402, 98, 121, 411, 105, 129, true);
		c.zone("in.fort.drain", 391, 87, 121, 417, 98, 124, true);
		c.zone("in.fort.wreck", 366, 107, 57, 374, 125, 83, true);
	}
}
