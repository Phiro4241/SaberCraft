package com.phiro.sabercraft.planet.area.dusk;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.fort.Lamps;

/** Phase 34: the station put together. */
public final class DuskPlan {
	private DuskPlan() {
	}

	public static void build(Canvas c) {
		Lamps lamps = new Lamps(c);
		DuskLand.ground(c);
		DuskLow.shells(c);
		DuskWings.shells(c);
		DuskWings.rooms(c);
		DuskCore.shell(c);
		DuskCore.build(c);
		DuskLow.build(c);
		DuskCore.openings(c);
		DuskCore.portal(c, 90.0, 14.0, 18.0, 3.2, Plans.GROUND, Soft.AIR);
		DuskCore.portal(c, 270.0, 14.0, 18.0, 2.4, Plans.GROUND, Soft.AIR);
		DuskCore.ways(c);
		DuskGear.build(c);
		DuskCliff.build(c);
		DuskFit.build(c, lamps);
		DuskHeart.build(c, lamps);
		DuskChange.shut(c);
		DuskLand.snow(c);
		DuskMarks.build(c);
		DuskChange.build(c, lamps);
		Building.join(c, 596, 60, 0, 767, 170, 135);
	}
}
