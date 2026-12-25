package com.phiro.sabercraft.planet.area.fort;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: the Customs Fort put together. */
public final class FortPlan {
	private FortPlan() {
	}

	public static void build(Canvas c) {
		Lamps lamps = new Lamps(c);
		FortLand.ground(c);
		FortLand.wreck(c);
		FortWalls.build(c);
		FortHouse.build(c);
		FortYard.build(c);
		FortTower.build(c);
		FortCells.build(c);
		FortCliff.build(c);
		FortGear.build(c, lamps);
		FortFit.build(c, lamps);
		FortLand.wild(c);
		FortSecrets.build(c);
		FortMarks.build(c);
		FortChange.build(c, lamps);
		Building.join(c, 362, 84, 56, 446, 128, 148);
	}
}
