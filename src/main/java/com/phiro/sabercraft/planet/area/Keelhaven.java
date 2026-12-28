package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.tech.TownTech;
import com.phiro.sabercraft.planet.area.town.DockSide;
import com.phiro.sabercraft.planet.area.town.TownSide;

/** Phase 34: The harbour town: the dry dock, the quay, the market under the ribs, the cantina, the bell tower, the alleys and what lies under them. */
public final class Keelhaven implements Area {
	@Override
	public String id() {
		return "town";
	}

	@Override
	public int x0() {
		return 236;
	}

	@Override
	public int z0() {
		return 196;
	}

	@Override
	public int x1() {
		return 352;
	}

	@Override
	public int z1() {
		return 322;
	}

	@Override
	public void build(Canvas c) {
		TownSide.build(c);
		DockSide.build(c);
		TownTech.build(c);
	}
}
