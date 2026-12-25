package com.phiro.sabercraft.planet.area.wilds;

import java.util.ArrayList;
import java.util.List;

import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: the open land, in the order it is made: the ways first, then the small places, then what grows and lies between them. */
public final class WildsBuild {
	private static final boolean TIMES = System.getenv("WILDS_TIMES") != null;
	private static long last;

	private WildsBuild() {
	}

	public static void build(Canvas c) {
		last = now();
		List<double[][]> ways = new ArrayList<>(List.of(Routes.BASIN));
		ways.addAll(Routes.shelfWays());
		ways.addAll(List.of(Lines.RACE_A, Lines.RACE_B, Lines.RACE_C));
		Ground.prepare(c, ways);
		time("land");
		Ground g = new Ground(c);
		Routes.build(g);
		Dressing.brooks(g);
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
		Dressing.ramps(g);
		Dressing.roads(g);
		RaceGear.build(g);
		Dressing.westEdge(g);
		Spots.beasts(g);
		Spots.lanes(c);
		Routes.signs(g);

		for (int i = 0; i < Routes.BASIN.length; i++) {
			Routes.poles(g, Routes.BASIN[i], i);
		}

		time("poles");
		Growth growth = new Growth(g);

		for (double[][] way : ways) {
			growth.way(way);
		}

		growth.forms();
		time("forms");
		growth.count += Dressing.drift(g);
		growth.clusters();
		growth.meadows();
		time("clusters");
		growth.strewn();
		growth.fill();
		time("strewn");
		Shapes.dunes(g);
		time("dunes");
		// (What comes back to the town in the end does not stop at its edge.)
		c.overlay("town.water", () -> com.phiro.sabercraft.planet.area.town.DockChanges.sea(c));

		if (TIMES) {
			System.out.println("wilds: " + c.props().size() + " props, " + growth.count + " of them growth");
		}
	}

	/** The time this thread has worked (others may be busy on the same machine). */
	private static long now() {
		return TIMES ? java.lang.management.ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime() : 0L;
	}

	private static void time(String what) {
		if (TIMES) {
			long now = now();
			System.out.printf("wilds: %s %.0f ms%n", what, (now - last) / 1.0E6);
			last = now;
		}
	}
}
