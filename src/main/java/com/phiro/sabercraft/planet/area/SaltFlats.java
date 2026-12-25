package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.flats.Flats;

/** Phase 34: The salt pans with the great wreck. */
public final class SaltFlats implements Area {
	@Override
	public String id() {
		return "flats";
	}

	@Override
	public int x0() {
		return 300;
	}

	@Override
	public int z0() {
		return 480;
	}

	@Override
	public int x1() {
		return 470;
	}

	@Override
	public int z1() {
		return 640;
	}

	@Override
	public void build(Canvas c) {
		Flats.build(c);
	}
}
