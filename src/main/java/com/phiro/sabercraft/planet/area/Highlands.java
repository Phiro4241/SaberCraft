package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: The Wind Farms and the ship graveyard cemetery on the shelf, with the roads between them. */
public final class Highlands implements Area {
	@Override
	public String id() {
		return "highlands";
	}

	@Override
	public int x0() {
		return 50;
	}

	@Override
	public int z0() {
		return 66;
	}

	@Override
	public int x1() {
		return 238;
	}

	@Override
	public int z1() {
		return 200;
	}

	@Override
	public void build(Canvas c) {
	}
}
