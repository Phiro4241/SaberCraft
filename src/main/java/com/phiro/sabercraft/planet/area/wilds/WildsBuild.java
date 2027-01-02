package com.phiro.sabercraft.planet.area.wilds;

import java.util.ArrayList;
import java.util.List;

import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: the open land, in the order it is made: the ways first, then the small places, then what grows and lies between them. */
public final class WildsBuild {
	private WildsBuild() {
	}

	public static void build(Canvas c) {
		List<double[][]> ways = new ArrayList<>(List.of(Routes.BASIN));
		ways.addAll(Routes.shelfWays());
		ways.addAll(List.of(Lines.RACE_A, Lines.RACE_B, Lines.RACE_C));
		Ground.prepare(c, ways);
		Ground g = new Ground(c);
		Routes.build(g);
		Dressing.brooks(g);
		Races.build(g);
		SitesShelf.build(g);
		SitesHarbour.build(g);
		SitesNorth.build(g);
		SitesSouth.build(g);
		SitesWest.build(g);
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

		Growth growth = new Growth(g);

		for (double[][] way : ways) {
			growth.way(way);
		}

		growth.forms();
		Dressing.drift(g);
		growth.clusters();
		growth.meadows();
		growth.strewn();
		growth.fill();
		Shapes.dunes(g);
		// (What comes back to the town in the end does not stop at its edge.)
		c.overlay("town.water", () -> com.phiro.sabercraft.planet.area.town.DockChanges.sea(c));
	}
}
