package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: the open land, in the order it is made: the ways first, then the small places, then what grows and lies between them. */
public final class WildsBuild {
	private WildsBuild() {
	}

	public static void build(Canvas c) {
		Ground g = new Ground(c);
		Races.build(g);
		Lamps.build(g);
		Spots.beasts(g);
		Spots.lanes(c);
	}
}
