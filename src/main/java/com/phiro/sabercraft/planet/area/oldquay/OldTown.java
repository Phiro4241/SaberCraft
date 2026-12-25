package com.phiro.sabercraft.planet.area.oldquay;

import com.phiro.sabercraft.planet.Canvas;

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
	}
}
