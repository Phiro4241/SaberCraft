package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.trench.Deep;

/** Phase 34: The Trench with its stone kelp forest, the salt lifts, the old railway bridge, and the Choir at its bottom. */
public final class Trench implements Area {
	@Override
	public String id() {
		return "trench";
	}

	@Override
	public int x0() {
		return 580;
	}

	@Override
	public int z0() {
		return 136;
	}

	@Override
	public int x1() {
		return 800;
	}

	@Override
	public int z1() {
		return 640;
	}

	@Override
	public void build(Canvas c) {
		Deep.build(c);
	}
}
