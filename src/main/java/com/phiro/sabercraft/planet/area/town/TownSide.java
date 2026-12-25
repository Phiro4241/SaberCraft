package com.phiro.sabercraft.planet.area.town;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;

/**
 * Phase 34: the old half of the harbour town, west of the quay: the square with the bell tower, the market under the whale's ribs, the cantina, the medic, eight houses,
 * the ways up the hill, the roofs one can walk on and what lies under it all. The dock and the quay are built by somebody else ({@code DockSide}).
 */
public final class TownSide {
	private TownSide() {
	}

	public static void build(Canvas c) {
		TownGround.build(c);
		TownTower.build(c);
		MarketPlace.build(c);
		HousesNorth.build(c);
		HousesMarket.build(c);
		HousesWest.build(c);
		CantinaHouse.build(c);
		SouthQuarter.build(c);
		TownRoofs.build(c);
		TownTunnels.build(c);
		TownLife.build(c);
		TownChanges.build(c);
		Building.join(c, 236, 70, 196, 305, 135, 321);
	}
}
