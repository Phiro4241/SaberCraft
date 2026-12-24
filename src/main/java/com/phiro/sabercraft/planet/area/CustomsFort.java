package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: The Empire's garrison on the promontory. */
public final class CustomsFort implements Area {
	@Override
	public String id() {
		return "fort";
	}

	@Override
	public int x0() {
		return 362;
	}

	@Override
	public int z0() {
		return 56;
	}

	@Override
	public int x1() {
		return 466;
	}

	@Override
	public int z1() {
		return 164;
	}

	@Override
	public void build(Canvas c) {
	}
}
