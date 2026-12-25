package com.phiro.sabercraft.planet.area.lighthouse;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: the sea stack from the causeway to the lamp: puts its parts together. */
public final class SeaStack {
	private SeaStack() {
	}

	public static void build(Canvas c) {
		Rock rock = new Rock(c);
		Causeway.build(c, rock);
		Climb.build(c, rock);
		Tower.build(c);
		Rests.build(c, rock);
		Rests.soften(c, 430, 192, 508, 268);
		marks(c);
		zones(c);
		Building.join(c, 430, 50, 190, 510, 150, 270);
	}

	private static void zones(Canvas c) {
		c.zone("area.lighthouse", 430, 40, 190, 510, 160, 270, false);
		c.zone("in.light", 465, 112, 219, 480, 131, 233, true);
		c.zone("in.light.room", 465, 112, 219, 479, 118, 233, true);
		c.zone("in.light.shop", 466, 119, 220, 479, 124, 233, true);
		c.zone("in.light.watch", 466, 125, 220, 479, 131, 233, true);
		c.zone("in.light.lens", 466, 132, 220, 479, 139, 233, true);
		c.zone("in.light.behind", 477, 127, 223, 485, 130, 230, true);
		c.zone("in.light.cave", 456, 90, 235, 471, 97, 247, true);
	}

	private static void marks(Canvas c) {
		c.mark("light.causeway", 443.5, 57, 219.5, -90);
		c.mark("light.causeway.gap", 449.5, 78, 215.5, -60);
		c.mark("travel.lighthouse", 439.5, c.ground(439.5, 221.5, 64), 221.5, -80);
		// Where the gusts come: the way they push.
		c.mark("light.wind.1", 453.5, 78, 228.5, -30);
		c.mark("light.wind.2", 454.5, 92, 230.5, 60);
		c.mark("light.wind.3", 457.5, 108, 240.5, 80);
		c.mark("light.foot", 447.5, c.ground(447.5, 230.5, 70), 230.5, -90);
		c.mark("light.climb.1", 450.5, 62, 230.5, 0);
		c.mark("light.climb.2", 454.5, 70, 245.5, -90);
		c.mark("light.climb.3", 454.5, 78, 227.5, 90);
		c.mark("light.climb.4", 462.5, 78, 246.5, -90);
		c.mark("light.climb.5", 461.5, 91, 240.5, 90);
		c.mark("light.climb.6", 455.5, 91, 240.5, 0);
		c.mark("light.climb.7", 460.5, 104, 247.5, 180);
		c.mark("light.climb.8", 457.5, 104, 244.5, 180);
		Keeper.build(c);
	}
}
