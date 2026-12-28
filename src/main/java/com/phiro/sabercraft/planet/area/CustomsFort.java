package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.fort.FortPlan;
import com.phiro.sabercraft.planet.area.tech.PlaceTech;

/**
 * Phase 34: the Empire's garrison on the promontory: a customs castle of the old harbour, cased in concrete, steel and cold light.
 * Three ways in cross each other ({@link FortPlan} tells which): over the crane, along the cliff and the roofs, through the gate.
 */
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
		FortPlan.build(c);
		PlaceTech.fort(c);
	}
}
