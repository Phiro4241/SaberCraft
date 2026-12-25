package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: The sea stack with the blind lighthouse. */
public final class Lighthouse implements Area {
	@Override
	public String id() {
		return "lighthouse";
	}

	@Override
	public int x0() {
		return 430;
	}

	@Override
	public int z0() {
		return 190;
	}

	@Override
	public int x1() {
		return 510;
	}

	@Override
	public int z1() {
		return 270;
	}

	@Override
	public void build(Canvas c) {
		com.phiro.sabercraft.planet.area.lighthouse.SeaStack.build(c);
	}
}
