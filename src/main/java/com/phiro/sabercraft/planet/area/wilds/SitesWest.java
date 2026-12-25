package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Phase 34: the small places of the empty west: what fell from the sky there, and a cave with a boat in it. */
final class SitesWest {
	private SitesWest() {
	}

	static void build(Ground g) {
		boatCave(g);
		pod(g);
		nose(g);
	}

	/** A dry sea cave in the western cliff. In it somebody has built a boat. It is wider than the way out. */
	private static void boatCave(Ground g) {
		Canvas c = g.c;
		int y = 68;
		Make.passage(g, 32.5, 67, 501.0, 31.5, y, 489.0, 1.7, 3.6);
		Make.hollow(g, 30.0, y, 478.5, 11.5, 15.0, 11.0, 6);
		c.fill(17, y - 1, 466, 43, y - 1, 491, (px, py, pz) -> Noise.hash(px / 3, 1, pz / 3, 1101) < 0.3 ? OsmaraBlocks.SHELL_GRIT.state() : OsmaraBlocks.RIPPLE_SAND.state());
		// The boat on its blocks, tools round it, a stair to the deck.
		c.prop("keel_block", 27.0, y, 477.4, 0, 1);
		c.prop("keel_block", 31.0, y, 477.4, 0, 2);
		c.prop("keel_block", 35.0, y, 477.4, 0, 3);
		c.prop("boat_fishing", 31.0, y + 0.7, 477.4, 90, 2);
		c.prop("ladder_leaning", 30.4, y, 480.2, 180, 1);
		c.prop("workbench", 24.0, y, 484.0, 120, 1);
		c.prop("tool_rack", 37.4, y, 484.6, 200, 3);
		c.prop("crate_long", 35.4, y, 486.0, 20, 1);
		c.prop("rope_coil", 28.0, y, 484.6, 0, 1);
		c.prop("sacks", 38.6, y, 480.6, 60, 1);
		c.prop("campfire_off", 25.8, y, 486.6, 0, 1);
		c.prop("chair_wood", 27.2, y, 487.4, 130, 2);
		Building.lamp(c, "lantern", 34.0, y, 484.4, 0, 1);
		Building.lamp(c, "lantern", 25.2, y, 481.6, 0, 2);

		for (int[] light : new int[][] {{30, 5, 482}, {24, 4, 476}, {36, 4, 476}, {31, 9, 473}, {21, 9, 486}, {28, 2, 479}, {34, 2, 479}, {31, 3, 475}}) {
			Building.light(c, light[0], y + light[1], light[2], 13);
		}

		// Marks on the wall beside the way out: how wide it is. Then again, how wide it is.
		c.prop("chalk_ground", 31.6, y, 489.4, 180, 1);
		// A pool at the back with something glowing in it.
		c.fill(26, y - 1, 469, 31, y - 1, 471, (px, py, pz) -> Blocks.WATER.defaultBlockState());
		c.fill(26, y - 2, 469, 31, y - 2, 471, (px, py, pz) -> px % 3 == 0 ? OsmaraBlocks.KELPSTONE_LIT.state() : OsmaraBlocks.CORAL_TEAL.state());
		c.prop("polyps", 24.4, y, 470.4, 0, 2);
		c.prop("polyps", 33.0, y, 470.0, 0, 5);
		Building.light(c, 28, y + 2, 470, 11);
		// Ledges along the western wall up to a hole that looks out over the sea floor.
		int[][] ledge = {{21, 472}, {20, 474}, {19, 476}, {19, 478}, {19, 480}, {19, 482}, {20, 484}, {20, 486}, {21, 488}};

		for (int i = 0; i < ledge.length; i++) {
			int h = y + i + (i > 4 ? i - 4 : 0);
			// (The fifth is broken: the next one is a leap.)
			for (int k = 0; k < 4; k++) {
				int xx = ledge[i][0] + k % 2;
				int zz = ledge[i][1] + k / 2;
				c.clear(xx, h + 1, zz, xx, h + 3, zz);

				if (i != 5) {
					c.set(xx, h, zz, Make.LOW.at(xx, h, zz));
				}
			}
		}

		int window = y + 13;
		c.fill(20, window - 1, 487, 24, window - 1, 497, Make.LOW);
		Make.passage(g, 22.0, window, 488.0, 23.5, window, 499.5, 1.3, 3.0);
		c.mark("leap.w4", 20.6, y + 9, 485.0, 0);
		c.prop("cushions", 23.2, window, 494.0, 0, 1);
		c.prop("telescope", 24.0, window, 495.4, 0, 1);
		Make.findAt(g, 36, 22.4, window, 492.4, 0);
		Make.findAt(g, 39, 37.0, y, 474.0, 60);
		c.zone("in.wilds.boatcave", 18, y, 467, 43, y + 15, 491, true);
		Make.lookAt(g, "boatcave", 31.0, y, 483.4, 180);
		Make.lookAt(g, "boatcave.door", 32.4, y, 488.6, 0);
		Make.look(g, "boatcave.outside", 33.4, 503.4, 170);
		g.put("cairn", 36.0, 504.0, 0, 2);
		g.take(32, 502, 3.0, 2);
		Make.gulls(g, 7, 30.0, 504.0);
	}

	/** A rescue capsule. Somebody was not rescued and stayed. */
	private static void pod(Ground g) {
		double x = 66.5;
		double z = 569.5;
		Make.pad(g, x, z, 5.6, 4.0);
		g.put("w_pod", x, z, 25, 1);
		g.put("tarp_heap", x + 3.6, z - 3.4, 30, 3);
		Make.lamp(g, "campfire", x + 0.6, z + 4.4, 0, 2);
		g.put("soup_pot", x + 1.5, z + 4.9, 0, 1);
		g.put("stool", x - 0.8, z + 4.8, -80, 2);
		g.put("kelp_pot", x - 2.6, z + 2.8, 0, 1);
		g.put("kelp_pot", x - 3.1, z + 1.9, 0, 3);
		g.put("kelp_line", x - 4.6, z - 1.4, 80, 1);
		g.put("antenna", x + 3.4, z + 0.6, 0, 1);
		g.put("wash_tub", x + 3.4, z + 3.0, 0, 1);
		g.put("w_jars", x - 1.8, z + 3.6, 0, 2);
		g.put("sign_board", x + 3.2, z + 5.4, 20, 4);
		// Days, counted in stones. They stop in the middle of a row.
		for (int i = 0; i < 17; i++) {
			g.put("rock_small", x - 5.2 + i % 7 * 0.62, z + 7.4 + i / 7 * 0.7, i * 33, i);
		}

		Make.look(g, "pod", x + 1.2, z + 3.2, 200);
		Make.lookAt(g, "pod.days", x - 3.0, g.feet(x - 3.0, z + 9.4), z + 9.4, 180);
		Make.find(g, 27, x - 4.0, z - 3.6, 220);
		Make.keep(g, x, z, 7.0);
		g.take(x - 3.4, z + 8.4, 3.0, 2);
	}

	/** The front of a freighter, on its belly in the sand; the rest came down along the way behind it. */
	private static void nose(Ground g) {
		Canvas c = g.c;
		double cz = 652.0;
		int x0 = 41;
		int x1 = 59;
		int y = 53;

		// The furrow it ploughed, from the east.
		for (int x = 57; x <= 92; x++) {
			for (int z = 642; z <= 662; z++) {
				double side = Math.abs(z + 0.5 - cz) + 0.8 * (Noise.hash(x, 2, z, 1121) - 0.5);
				double fade = Math.min(1.0, (93.0 - x) / 18.0);

				if (side > 9.0) {
					continue;
				}

				double was = g.feet(x, z);
				double target = side < 5.0 ? was + (Math.min(was, y + 0.5 + (x - 57) * 0.12) - was) * fade * (1.0 - side / 11.0) : was + 1.6 * fade * Math.sin((side - 5.0) / 4.0 * Math.PI);
				g.lay(x, z, target, side < 5.0 ? g.random(x, z, 1122) < 0.5 ? OsmaraBlocks.DEEP_SILT.state() : OsmaraBlocks.DRIED_MUD.state() : Ground.cube(g.kind(x, z)).state(), OsmaraBlocks.SEAFLOOR.state());
				g.take(x, z, 1);
			}
		}

		Canvas.Paint skin = Make.patchy(1123, 5.0, 0.28, OsmaraBlocks.HULL_WHITE, OsmaraBlocks.HULL_GREY);
		Canvas.Paint worn = Make.patchy(1124, 3.5, 0.3, OsmaraBlocks.HULL_GREY, OsmaraBlocks.HULL_RUST);
		int deck = y + 1;

		for (int x = x0; x <= x1; x++) {
			double t = (x - x0) / (double) (x1 - x0);
			double r = Math.min(1.0, Math.pow(t / 0.42 + 0.06, 0.55));
			double wide = 6.2 * r;
			double up = 5.4 * Math.min(1.0, Math.pow(t / 0.5 + 0.05, 0.7));
			double down = 2.4 * r;
			// (The torn edge.)
			for (int z = 644; z <= 660; z++) {
				for (int yy = y - 4; yy <= y + 9; yy++) {
					double dy = yy + 0.5 - (y + 1.5);
					double q = Math.pow(Math.abs(z + 0.5 - cz) / wide, 2.4) + Math.pow(Math.abs(dy) / (dy > 0 ? up : down), 2.4);
					double inner = Math.pow(Math.abs(z + 0.5 - cz) / Math.max(0.5, wide - 1.05), 2.4) + Math.pow(Math.abs(dy) / Math.max(0.5, (dy > 0 ? up : down) - 1.05), 2.4);
					boolean torn = x > x1 - 3 && Noise.hash(z, yy / 2, x / 2, 1125) < 0.28 * (x - x1 + 3);

					if (q > 1.0 || torn) {
						continue;
					}

					if (inner > 1.0 || x == x0) {
						boolean window = x >= x0 + 2 && x <= x0 + 6 && yy >= y + 3 && yy <= y + 4;
						boolean stripe = yy == y + 2;
						c.set(x, yy, z, window ? (z + x) % 3 == 0 ? OsmaraBlocks.HULL_GREY.state() : Blocks.GLASS.defaultBlockState() : stripe ? OsmaraBlocks.HULL_TEAL.state() : yy < y ? worn.at(x, yy, z) : skin.at(x, yy, z));
					} else if (yy < deck) {
						c.set(x, yy, z, OsmaraBlocks.DECK_PLATE);
					} else {
						c.air(x, yy, z);
					}
				}
			}
		}

		// The wall between the hold and the bridge: its door is jammed. (Pushed open: {@code open.w1}.)
		int wall = x0 + 8;

		for (int z = 645; z <= 659; z++) {
			for (int yy = deck; yy <= y + 8; yy++) {
				double r = Math.min(1.0, Math.pow((wall - x0) / (double) (x1 - x0) / 0.42 + 0.06, 0.55));
				double q = Math.pow(Math.abs(z + 0.5 - cz) / (6.2 * r), 2.4) + Math.pow((yy - y - 1.0) / 5.4, 2.4);

				if (q < 1.0 && c.isAir(wall, yy, z)) {
					c.set(wall, yy, z, OsmaraBlocks.HULL_GREY);
				}
			}
		}

		c.fill(wall, deck, 651, wall, deck + 2, 652, OsmaraBlocks.STEEL.full());
		c.overlay("open.w1", () -> c.fill(wall, deck, 651, wall, deck + 2, 652, Blocks.AIR));
		c.mark("push.w1", wall + 2.6, deck, 652.0, 90);
		// The bridge.
		c.prop("console", 44.6, deck, 652.0, -90, 3);
		c.prop("chair_arm", 46.0, deck, 650.8, 90, 1);
		c.prop("chair_arm", 46.0, deck, 653.2, 90, 2);
		c.prop("photos", 48.94, deck + 1.4, 654.6, 90, 1);
		c.prop("doll", 45.9, deck + 0.5, 653.2, 90, 2);
		Building.light(c, 46, deck + 2, 652, 8);
		c.mark("find.w2", 47.4, deck, 654.6, 200);
		c.zone("in.wilds.nose", x0 + 1, deck, 646, x1 - 2, y + 7, 658, true);
		// The hold and what it carried.
		c.prop("crate_stack", 52.4, deck, 648.6, 10, 2);
		c.prop("crate_open", 54.2, deck, 655.8, 100, 1);
		c.prop("oq_boots", 53.0, deck, 654.4, 40, 1);
		c.prop("oq_boots", 55.0, deck, 653.6, 150, 2);
		c.prop("oq_boots", 56.4, deck, 650.2, 250, 3);
		c.prop("cargo_net_4", 51.0, deck + 2.6, 657.2, 180, 1);
		Building.lamp(c, "lantern", 50.8, deck, 654.0, 0, 1);
		g.again(38, 642, 62, 662);
		g.takeBox(38, 643, 62, 662, 2);
		// What is strewn behind it.
		g.put("container_open", 68.0, 658.4, 60, 1);
		g.put("crate_open", 65.4, 655.6, 20, 2);
		g.put("oq_boots", 63.6, 653.2, 80, 1);
		g.put("oq_boots", 66.2, 651.2, 200, 2);
		g.put("scrap_big", 74.4, 646.4, 20, 1);
		g.put("scrap_heap", 80.2, 655.2, 0, 2);
		g.put("engine_nacelle", 86.0, 649.0, 70, 1);
		g.put("hull_segment", 71.4, 643.0, 110, 2);

		for (double[] at : new double[][] {{68, 658.4}, {74.4, 646.4}, {86, 649}, {71.4, 643}}) {
			g.take(at[0], at[1], 2.6, 2);
		}

		// Its foremost point has pushed the sand up.
		for (int i = 0; i < 26; i++) {
			double a = Math.toRadians(90.0 + 130.0 * (Noise.hash(i, 1, 1, 1126) - 0.5));
			int px = (int) Math.floor(x0 + 2 - Math.sin(a) * (3.0 + 2.0 * Noise.hash(i, 2, 1, 1126)));
			int pz = (int) Math.floor(cz + Math.cos(a) * 5.0);

			if (g.taken(px, pz) < 1) {
				g.lay(px, pz, g.feet(px, pz) + 0.5 + 0.8 * Noise.hash(i, 3, 1, 1126), OsmaraBlocks.SEAFLOOR.state(), OsmaraBlocks.SEAFLOOR.state());
				g.take(px, pz, 1);
			}
		}

		Make.lookAt(g, "nose", 56.6, deck, 654.6, 60);
		Make.look(g, "nose.trail", 65.0, 653.6, 100);
		Make.gulls(g, 8, 64.0, 662.0);
	}
}
