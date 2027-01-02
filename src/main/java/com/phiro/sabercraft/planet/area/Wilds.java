package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.wilds.WildsBuild;

/** Phase 34: The open land between the places: plants, coral, stranded boats, lamp shrines, viewpoints, small secrets. */
public final class Wilds implements Area {
	@Override
	public String id() {
		return "wilds";
	}

	@Override
	public int x0() {
		return 0;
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
		return 768;
	}

	@Override
	public void build(Canvas c) {
		WildsBuild.build(c);
	}
}
