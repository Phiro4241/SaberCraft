package com.phiro.sabercraft.planet.area.upper;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: the upper town, piece by piece, in the order in which they stand on each other. */
public final class UpperBuild {
	private UpperBuild() {
	}

	public static void build(Canvas c) {
		Town.ground(c);
		HouseOfNames.build(c);
		TownHall.build(c);
		School.build(c);
		Homes.build(c);
		Town.outside(c);
		Outskirts.build(c);
		Building.join(c, 140, 88, 200, 236, 134, 336);
	}
}
