package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: the open land, in the order it is made: the ways first, then the small places, then what grows and lies between them. */
public final class WildsBuild {
	private static final boolean TIMES = System.getenv("WILDS_TIMES") != null;
	private static long last;

	private WildsBuild() {
	}

	public static void build(Canvas c) {
		last = System.nanoTime();
		Ground g = new Ground(c);
		Routes.build(g);
		time("ways");
		Races.build(g);
		time("races");
		SitesShelf.build(g);
		time("shelf");
		SitesHarbour.build(g);
		time("harbour");
		SitesNorth.build(g);
		time("north");
		SitesSouth.build(g);
		SitesWest.build(g);
		time("south");
		Lamps.build(g);
		Spots.beasts(g);
		Spots.lanes(c);
		Routes.signs(g);

		for (int i = 0; i < Routes.BASIN.length; i++) {
			Routes.poles(g, Routes.BASIN[i], i);
		}

		time("poles");
		Growth growth = new Growth(g);

		for (double[][] way : Routes.BASIN) {
			growth.way(way);
		}

		for (double[][] way : Routes.shelfWays()) {
			growth.way(way);
		}

		for (double[][] way : new double[][][] {Lines.RACE_A, Lines.RACE_B, Lines.RACE_C}) {
			growth.way(way);
		}

		growth.forms();
		time("forms");
		growth.clusters();
		time("clusters");
		growth.strewn();
		time("strewn");
		Shapes.dunes(g);
		time("dunes");

		if (TIMES) {
			System.out.println("wilds: " + c.props().size() + " props, " + growth.count + " of them growth");
		}
	}

	private static void time(String what) {
		if (TIMES) {
			long now = System.nanoTime();
			System.out.printf("wilds: %s %.0f ms%n", what, (now - last) / 1.0E6);
			last = now;
		}
	}
}
