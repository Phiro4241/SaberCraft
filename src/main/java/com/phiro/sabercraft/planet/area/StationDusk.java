package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.dusk.DuskPlan;
import com.phiro.sabercraft.planet.area.tech.PlaceTech;

/** Phase 34: The station on the ridge. */
public final class StationDusk implements Area {
	@Override
	public String id() {
		return "dusk";
	}

	@Override
	public int x0() {
		return 596;
	}

	@Override
	public int z0() {
		return 0;
	}

	@Override
	public int x1() {
		return 768;
	}

	@Override
	public int z1() {
		return 136;
	}

	@Override
	public void build(Canvas c) {
		DuskPlan.build(c);
		PlaceTech.dusk(c);
	}
}
