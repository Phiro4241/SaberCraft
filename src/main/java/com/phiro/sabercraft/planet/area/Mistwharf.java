package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.tech.PlaceTech;

/** Phase 34: The stilt village of the fog fishers. */
public final class Mistwharf implements Area {
	@Override
	public String id() {
		return "mistwharf";
	}

	@Override
	public int x0() {
		return 490;
	}

	@Override
	public int z0() {
		return 344;
	}

	@Override
	public int x1() {
		return 596;
	}

	@Override
	public int z1() {
		return 450;
	}

	@Override
	public void build(Canvas c) {
		com.phiro.sabercraft.planet.area.mist.Village.build(c);
		PlaceTech.mistwharf(c);
	}
}
