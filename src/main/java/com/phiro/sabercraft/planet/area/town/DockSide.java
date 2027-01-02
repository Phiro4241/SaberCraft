package com.phiro.sabercraft.planet.area.town;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;

/**
 * Phase 34: the eastern half of the harbour town (x from 306 on, in the north from 292 on): the dry dock, the quay with its lamp, the slip and the lift, the
 * houses along the edge, the headland in the south, the wall below and the strip of sea floor in front of it. What the story changes: {@link DockChanges}.
 */
public final class DockSide {
	private DockSide() {
	}

	public static void build(Canvas c) {
		DockBasin.build(c);
		DockTower.build(c);
		DockYard.build(c);
		DockGate.build(c);
		DockShip.build(c);
		DockCrane.build(c);
		QuayEdge.build(c);
		QuaySlip.build(c);
		DockWorkshop.build(c);
		QuayHouse.build(c);
		QuayHill.build(c);
		QuayFloor.build(c);
		DockLamps.build(c);
		c.mark("town.barricade.3", 300.6, 86, 235.6, 90);
		c.mark("town.barricade.4", 309.25, 86, 279.4, -90);
		c.mark("gulls.1", 346.8, 86, 268.6, 0);
		c.mark("gulls.2", 334.5, 86, 247.3, 0);
		c.mark("gulls.3", 339.4, 97, 302.4, 0);
		c.zone("quarter.dock", 292, 50, 196, 352, 126, 249, false);
		c.zone("quarter.quay", 306, 50, 249, 352, 126, 322, false);
		Building.join(c, 292, 55, 196, 351, 126, 321);
		DockChanges.build(c);
	}
}
