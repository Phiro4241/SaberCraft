package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.tech.PlaceTech;
import com.phiro.sabercraft.planet.area.upper.UpperBuild;

/** Phase 34: Keelhaven's upper town on its terrace, and the House of Names. */
public final class UpperTown implements Area {
	@Override
	public String id() {
		return "upper";
	}

	@Override
	public int x0() {
		return 140;
	}

	@Override
	public int z0() {
		return 200;
	}

	@Override
	public int x1() {
		return 236;
	}

	@Override
	public int z1() {
		return 336;
	}

	@Override
	public void build(Canvas c) {
		UpperBuild.build(c);
		PlaceTech.upper(c);
	}
}
