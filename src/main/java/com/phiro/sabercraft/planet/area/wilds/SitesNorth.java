package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Phase 34: the small places of the wide north: between the stacks, the bird cliff and the ridge. */
final class SitesNorth {
	private SitesNorth() {
	}

	static void build(Ground g) {
		coldBox(g);
		crash(g);
		birds(g);
		listeningCave(g);
		skyStair(g);
		barrier(g);
	}

	/** In the middle of nothing stands a cold box, and it runs. */
	private static void coldBox(Ground g) {
		double x = 500.5;
		double z = 33.5;
		Make.pad(g, x, z, 4.0, 3.0);
		Make.cover(g, x, z + 1.0, 3.6, OsmaraBlocks.SHELL_GRIT.state(), 901);
		g.put("w_coldbox", x, z - 0.6, 0, 1);
		g.put("generator", x - 1.9, z - 1.4, 0, 2);
		g.c.prop("cable_2", x - 0.8, g.feet(x, z), z - 1.3, 90, 1);
		g.put("chair_wood", x + 1.7, z + 0.2, 150, 5);
		g.put("crate_open", x + 2.2, z - 1.3, 20, 3);
		g.put("w_pole", x - 3.0, z - 2.6, 0, 9);
		Building.light(g.c, x, g.feet(x, z) + 1.0, z + 0.4, 9);

		// Whoever came last came from the east and went on to the town.
		for (int i = 0; i < 6; i++) {
			g.put("w_lying", x + 3.0 + i * 2.6, z + 2.4 + i * 0.9, -70, 4 + 8 * i);
		}

		Make.look(g, "coldbox", x + 0.1, z + 0.8, 180);
		Make.find(g, 22, x - 2.6, z + 1.8, 210);
		Make.keep(g, x, z, 4.0);
	}

	/** A fighter that came down flat, ploughed through the sand and lost a wing. Birds sit on eggs in its hatch. */
	private static void crash(Ground g) {
		double x = 548.5;
		double z = 64.0;
		// The furrow, from the east; what it threw up to both sides.
		double ux = 0.94;
		double uz = -0.34;

		for (int xx = 536; xx <= 584; xx++) {
			for (int zz = 44; zz <= 76; zz++) {
				double along = (xx + 0.5 - x) * ux + (zz + 0.5 - z) * uz;
				double side = Math.abs(-(xx + 0.5 - x) * uz + (zz + 0.5 - z) * ux) + 0.7 * (Noise.hash(xx, 1, zz, 911) - 0.5);

				if (along < -3.0 || along > 32.0 || side > 4.6 || Places.inside(xx, zz)) {
					continue;
				}

				double deep = 1.7 * Math.min(1.0, (33.0 - along) / 14.0) * Math.min(1.0, (along + 3.4) / 2.0);
				double was = g.feet(xx, zz);

				if (side < 2.3) {
					double t = side / 2.3;
					g.lay(xx, zz, was - deep * (1.0 - t * t), g.random(xx, zz, 912) < 0.6 ? OsmaraBlocks.DEEP_SILT.state() : OsmaraBlocks.ABYSS_STONE.state(), OsmaraBlocks.DEEP_SILT.state());
				} else {
					double t = Math.sin((side - 2.3) / 2.3 * Math.PI);
					g.lay(xx, zz, was + deep * 0.7 * t, Ground.cube(g.kind(xx, zz)).state(), OsmaraBlocks.SEAFLOOR.state());
				}

				g.take(xx, zz, 1);
			}
		}

		g.again(544, 60, 552, 68);
		g.put("w_tie_ball", x, z, 0.8, 74, 1);
		g.c.prop("nest_big", x + 0.1, g.feet(x, z) + 3.5, z - 0.1, 20, 3);
		g.put("w_tie_wing", x + 6.4, z - 5.2, -0.3, 20, 0);
		g.put("w_tie_wing", 540.6, 73.4, -0.2, 118, 1);
		g.put("scrap_heap", 553.4, 66.4, 40, 3);
		g.put("scrap_big", 561.6, 61.0, 70, 5);
		g.put("scrap_heap", 570.2, 55.6, 10, 6);
		// The pilot sat here for a while. He left his helmet and went.
		g.put("campfire_off", 543.6, 60.2, 0, 1);
		g.put("crate_imperial", 542.0, 61.0, -0.0625, 30, 1);
		g.c.prop("fort_helmets", 542.0, g.feet(542, 61) + 0.72, 61.0, 100, 1);
		g.put("tarp_heap", 544.2, 57.8, -0.0625, 60, 2);

		for (int i = 0; i < 5; i++) {
			g.put("w_lying", 540.0 - i * 2.8, 58.4 - i * 1.5, 118, 4 + 8 * i);
		}

		Make.look(g, "crash", 545.5, 62.5, -60);
		Make.lookAt(g, "crash.helmet", 543.0, g.feet(543, 61), 62.2, 140);
		Make.find(g, 23, 545.4, 66.8, 230);
		g.take(x, z, 5.0, 2);
		g.take(543, 60, 3.5, 2);
		g.take(x + 6.4, z - 5.2, 2.0, 2);
		g.take(540.6, 73.4, 2.0, 2);
		Make.gulls(g, 5, 545.0, 70.0);
	}

	/** Below the cliff where they nest somebody has built the gulls a village, with a street and a town hall; stairs lead down to it. */
	private static void birds(Ground g) {
		Canvas c = g.c;
		// The street: two rows of small houses on poles.
		Make.pad(g, 426, 27, 6.0, 5.0, 67);
		Make.pad(g, 418, 27, 4.0, 3.0, 67);
		Make.pad(g, 434, 28, 4.0, 4.0, 66);

		for (int i = 0; i < 9; i++) {
			double x = 417.4 + i * 2.35;
			double bend = 0.9 * Math.sin(i * 0.6);
			g.put("w_birdhouse", x, 24.4 + bend + 0.4 * Noise.hash(i, 1, 1, 921), 0 + 14 * (Noise.hash(i, 2, 1, 921) - 0.5), i);

			if (i != 4) {
				g.put("w_birdhouse", x + 0.5, 30.2 + bend, 180 + 14 * (Noise.hash(i, 3, 1, 921) - 0.5), i * 2 + 1);
			}

			Make.cover(g, x, 27.3 + bend, 1.9, OsmaraBlocks.SHELL_GRIT.state(), 922);
		}

		g.put("sign_board", 438.6, 25.0, -90, 5);
		g.put("trough", 427.4, 32.6, 0, 2);
		g.put("bucket", 428.9, 32.8, 40, 2);
		g.put("bench_wood", 422.2, 33.2, 170, 1);
		g.put("feathers", 420.4, 27.2, 0, 1);
		g.put("feathers", 431.0, 27.8, 90, 2);
		// Bunting across the street for a feast nobody here has announced.
		Building.span(c, "span_flags", 419.8, 69.3, 24.8, 420.3, 69.3, 30.4, 2);
		Building.span(c, "span_flags", 429.2, 69.2, 23.8, 429.7, 69.2, 30.0, 4);
		Make.look(g, "birds", 425.6, 28.2, 180);
		Make.find(g, 4, 415.45, 28.8, 90);
		Make.gulls(g, 4, 422.4, 29.8);
		Make.keep(g, 426, 27.5, 12.0);

		// The stairs: five flights before the cliff, posts and braces, a landing at each turn.
		BirdStairs.build(g);

		// Nests on the ledges.
		double[][] nests = {{407.5, 20.5}, {410.5, 17.5}, {404.5, 19.5}, {413.5, 13.5}, {411.5, 20.5}, {403.5, 14.5}, {417.5, 9.5}};

		for (int i = 0; i < nests.length; i++) {
			int x = (int) nests[i][0];
			int z = (int) nests[i][1];

			if (g.taken(nests[i][0], nests[i][1]) < 2) {
				g.put("nest_big", x + 0.5, z + 0.5, 60 * i, i);
				g.take(nests[i][0], nests[i][1], 1.5, 2);
			}
		}
	}

	/** Behind the birds' street a cave goes in under the mirror: here the listeners heard the sea when there was no wind. */
	private static void listeningCave(Ground g) {
		Canvas c = g.c;
		int y = 68;
		Make.passage(g, 401.0, 67, 41.0, 394.5, y, 38.5, 1.7, 3.4);
		Make.passage(g, 394.5, y, 38.5, 391.5, y, 30.0, 1.7, 3.4);
		Make.hollow(g, 389.0, y, 25.0, 9.5, 11.0, 7.5, 1);
		c.fill(379, y - 1, 17, 399, y - 1, 33, Make.LOW);
		// Water that drips; a ring of shells, each with its opening to the chair in the middle.
		c.fill(382, y - 1, 21, 385, y - 1, 23, (px, py, pz) -> Blocks.WATER.defaultBlockState());
		c.fill(382, y - 2, 21, 385, y - 2, 23, OsmaraBlocks.CORAL_TEAL);
		double mx = 390.0;
		double mz = 26.0;

		for (int i = 0; i < 9; i++) {
			double a = Math.toRadians(i * 40.0 + 10.0);
			double px = mx - Math.sin(a) * 3.9;
			double pz = mz + Math.cos(a) * 3.9;

			if (i != 7) {
				c.prop("shell_big", px, y, pz, (float) Math.toDegrees(a) + 180.0F, i);
			}
		}

		c.prop("chair_wood", mx, y, mz, 200, 6);
		c.prop("candles", mx + 0.9, y, mz + 0.4, 0, 2);
		Building.light(c, mx + 0.9, y + 1.2, mz + 0.4, 12);
		Building.lamp(c, "lantern", 396.4, y, 28.6, 0, 1);
		Building.lamp(c, "lantern", 391.8, y, 20.0, 0, 2);
		Building.light(c, 387, y + 4, 27, 12);
		Building.light(c, 391, y + 2, 24, 13);
		Building.light(c, 384, y + 3, 28, 12);
		c.prop("fort_tally", 392.0, y + 1.2, 34.5, 180, 2);

		for (int i = 0; i < 9; i++) {
			double px = 383.0 + 13.0 * Noise.hash(i, 1, 1, 931);
			double pz = 19.0 + 12.0 * Noise.hash(i, 2, 1, 931);

			if (Math.hypot(px - mx, pz - mz) > 4.6 && c.isAir((int) px, y, (int) pz)) {
				c.prop(i % 3 == 0 ? "polyps" : "stalagmite", px, y, pz, i * 50, i);
			}
		}

		Building.light(c, 384, y + 1, 22, 12);
		c.prop("stalactite", 388.5, ceiling(c, 388, y, 22), 22.5, 0, 1);
		c.prop("stalactite", 393.5, ceiling(c, 393, y, 24), 24.5, 0, 2);
		c.zone("in.wilds.listeners", 380, y, 17, 399, y + 11, 33, true);
		Make.lookAt(g, "shells", mx + 1.4, y, mz + 1.6, 140);
		Make.findAt(g, 25, 384.6, y, 27.4, 60);

		// Up through the rock: a gallery half way with a slit to the sea, then the hut.
		int gallery = 96;
		Make.passage(g, 387.5, y, 32.5, 385.5, y, 36.5, 1.2, 3.0);
		c.fill(384, y, 37, 386, gallery + 2, 37, Make.SHELF);
		c.clear(385, y, 36, 385, gallery + 2, 36);
		Building.ladder(c, 385, y, 36, Direction.NORTH, gallery - 1);
		Make.hollow(g, 388.0, gallery, 35.0, 4.6, 5.0, 4.0, 2);
		c.fill(384, gallery - 1, 31, 392, gallery - 1, 39, Make.SHELF);
		c.set(385, gallery - 1, 36, Canvas.facing(Blocks.LADDER, Direction.NORTH));
		c.fill(385, gallery, 37, 385, gallery + 1, 37, Make.SHELF);
		Make.passage(g, 391.0, gallery, 34.5, 395.0, gallery, 34.5, 0.9, 2.4);
		c.set(392, gallery, 34, OsmaraBlocks.FORT.wall.defaultBlockState());
		c.prop("bench_wood", 389.6, gallery, 37.0, 180, 4);
		c.prop("fort_tray", 387.4, gallery, 33.0, 30, 1);
		Building.lamp(c, "lantern", 390.6, gallery, 32.8, 0, 1);
		c.zone("in.wilds.gallery", 384, gallery, 31, 393, gallery + 5, 39, true);
		Make.findAt(g, 26, 390.4, gallery, 35.6, 270);
		int hut = SitesShelf.hut;
		// The second ladder ends in the corner of the hut.
		c.fill(380, gallery - 1, 35, 384, gallery - 1, 38, Make.SHELF);
		Make.passage(g, 384.5, gallery, 36.0, 381.5, gallery, 36.5, 1.0, 2.6);
		c.clear(381, gallery, 37, 381, hut - 1, 37);
		c.fill(381, gallery, 38, 381, hut - 1, 38, Make.SHELF);
		Building.ladder(c, 381, gallery, 37, Direction.NORTH, hut - 1);
	}

	private static int ceiling(Canvas c, int x, int y, int z) {
		int yy = y;

		while (yy < y + 20 && c.isAir(x, yy, z)) {
			yy++;
		}

		return yy;
	}

	/** Stairs up the side of the ridge, from the time when people climbed it to be nearer to the stars. They end where the new masters took the rest away. */
	private static void skyStair(Ground g) {
		Canvas c = g.c;
		SkyStair.build(g);
		int y = SkyStair.LEDGE;
		// A ledge with a shrine and a bench, its back to the wall.
		c.prop("w_shrine", 594.6, y, 40.6, 90, 1);
		Building.light(c, 593.6, y + 1, 40.6, 11);
		c.prop("bench_stone", 594.2, y, 43.6, 90, 2);
		c.prop("flag_pole", 592.4, y, 38.6, 0, 4);
		Make.findAt(g, 24, 594.4, y, 38.2, 60);
		c.mark("view.w4", 592.6, y, 42.4, 80);
		Make.lookAt(g, "skystair", 592.9, y, 40.6, -90);
	}

	/** The coast's northern end: a fence across the bay, and signs that say so. */
	private static void barrier(Ground g) {
		int n = 0;

		for (double x = 436; x < 592; x += 8.4, n++) {
			double z = 5.5 + 1.2 * Math.sin(x * 0.07);
			boolean down = n == 5 || n == 12;

			if (!down) {
				double low = Math.min(g.feet(x - 4, z), g.feet(x + 4, z));
				g.put("w_barrier", x, z, low - g.feet(x, z), 4 * Math.cos(x * 0.07), n);
			}

			if (n % 4 == 1) {
				g.put("w_warning", x + 1.0, z + 3.2, 0, n / 4);
				g.take(x + 1.0, z + 3.2, 1.5, 2);
			}

			g.takeBox((int) x - 5, 3, (int) x + 5, 8, 2);
		}

		g.put("scrap_big", 482.0, 6.8, 20, 2);
		Make.look(g, "barrier", 479.2, 12.2, 180);
	}
}
