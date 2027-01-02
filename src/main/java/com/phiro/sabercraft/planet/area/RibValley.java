package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.ribs.Valley;

/** Phase 34: The bones of a great singer, the hunters' camp, the cave under the skull. */
public final class RibValley implements Area {
	@Override
	public String id() {
		return "ribs";
	}

	@Override
	public int x0() {
		return 520;
	}

	@Override
	public int z0() {
		return 566;
	}

	@Override
	public int x1() {
		return 690;
	}

	@Override
	public int z1() {
		return 730;
	}

	@Override
	public void build(Canvas c) {
		Valley.build(c);
	}
}
