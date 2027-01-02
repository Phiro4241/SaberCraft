package com.phiro.sabercraft.planet.area;

import com.phiro.sabercraft.planet.Area;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.gauge.Station;
import com.phiro.sabercraft.planet.area.tech.PlaceTech;

/** Phase 34: The tide gauge half sunk in salt. */
public final class Gauge9 implements Area {
	@Override
	public String id() {
		return "gauge";
	}

	@Override
	public int x0() {
		return 126;
	}

	@Override
	public int z0() {
		return 590;
	}

	@Override
	public int x1() {
		return 216;
	}

	@Override
	public int z1() {
		return 684;
	}

	@Override
	public void build(Canvas c) {
		Station.build(c);
		PlaceTech.gauge(c);
	}
}
