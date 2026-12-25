package com.phiro.sabercraft.planet.area.highlands;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: everything of the highlands in the order it must be laid. */
public final class HighlandsBuild {
	private HighlandsBuild() {
	}

	public static void build(Canvas c) {
		Wild.road(c);
		Farms.build(c);
		Cemetery.build(c);
		Wild.build(c);
		Building.join(c, 50, 88, 66, 238, 140, 200);
	}
}
