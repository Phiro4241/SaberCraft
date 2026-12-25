package com.phiro.sabercraft.planet.area.oldquay;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.lighthouse.Rests;

/** Phase 34: the Old Quay: puts its parts together. */
public final class OldTown {
	private OldTown() {
	}

	public static void build(Canvas c) {
		Ground.build(c);
		Houses.build(c);
		Stores.build(c);
		QuayHouse.build(c);
		Berth.build(c);
		Yard.build(c);

		// Drifts at the foot of the walls: whoever falls off the quay falls soft.
		Rests.soften(c, 331, 369, 366, 394, false);
		Rests.soften(c, 358, 354, 363, 372, false);
		Rests.soften(c, 311, 379, 330, 394, false);
		Rests.soften(c, 344, 350, 357, 356, false);
		Rests.soften(c, 351, 320, 358, 353, false);
	}
}
