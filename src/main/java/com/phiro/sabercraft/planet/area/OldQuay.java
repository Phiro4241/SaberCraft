package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.tech.PlaceTech;

/** Phase 34: The abandoned half of the harbour with the Quay House. */
public final class OldQuay implements Area {
	@Override
	public String id() {
		return "oldquay";
	}

	@Override
	public int x0() {
		return 256;
	}

	@Override
	public int z0() {
		return 322;
	}

	@Override
	public int x1() {
		return 372;
	}

	@Override
	public int z1() {
		return 408;
	}

	@Override
	public void build(Canvas c) {
		com.phiro.sabercraft.planet.area.oldquay.OldTown.build(c);
		PlaceTech.oldQuay(c);
	}
}
