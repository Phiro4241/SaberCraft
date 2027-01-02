package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: The smugglers' cove in the western cliffs. */
public final class Cove implements Area {
	@Override
	public String id() {
		return "cove";
	}

	@Override
	public int x0() {
		return 52;
	}

	@Override
	public int z0() {
		return 424;
	}

	@Override
	public int x1() {
		return 156;
	}

	@Override
	public int z1() {
		return 524;
	}

	@Override
	public void build(Canvas c) {
		com.phiro.sabercraft.planet.area.cove.Den.build(c);
	}
}
