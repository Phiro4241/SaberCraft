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
		java.util.Map<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState> way = Climb.way(c);
		Rests.soften(c, 430, 192, 508, 268);
		way.forEach((at, state) -> {
			if (c.get(at.getX(), at.getY(), at.getZ()) != state) {
				c.set(at.getX(), at.getY(), at.getZ(), state);
			}
		});
		Climb.flags(c);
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
		// Where the gusts push: along the gallery, on the last stairs.
		c.zone("gale.light.1", 452, 89, 222, 461, 99, 243, false);
		c.zone("gale.light.2", 452, 104, 232, 461, 114, 246, false);
	}

	private static void marks(Canvas c) {
		c.mark("light.causeway", 443.5, c.ground(443.5, 219.5, 60), 219.5, -90);
		c.mark("light.causeway.gap", 449.5, 78, 215.5, -60);
		c.mark("travel.lighthouse", 431.5, c.ground(431.5, 235.5, 64), 235.5, -90);
		// Along these the wind blows from behind and from ahead (the gusts themselves: Climb.LEGS).
		c.mark("light.wind.1", 456.5, 92, 229.5, 20);
		c.mark("light.wind.2", 458.5, 109, 238.5, 200);
		c.mark("light.foot", 443.5, Climb.COURT, 235.5, -90);
		c.mark("light.lift.foot", Climb.LIFT_X, Climb.COURT, Climb.LIFT_Z, 90);
		c.mark("light.lift.top", Climb.LIFT_X + 4.0, Climb.TOP, Climb.LIFT_Z, 90);
		// The way, piece by piece.
		c.mark("light.climb.1", 454.5, 65, 240.5, 0);
		c.mark("light.climb.2", 455.2, 67, 249.5, -90);
		c.mark("light.climb.3", 461.5, Climb.LANDING, 249.0, 116);
		c.mark("light.climb.4", 456.5, Climb.LANDING, 236.5, 160);
		c.mark("light.climb.5", 453.5, Climb.LANDING, 226.5, 180);
		c.mark("light.climb.6", 458.0, Climb.CAVE, 223.0, 0);
		c.mark("light.climb.7", 459.5, Climb.CAVE, 240.5, 75);
		c.mark("light.climb.8", 454.6, 92, 249.5, -90);
		c.mark("light.climb.9", 460.5, Climb.TERRACE, 249.5, 135);
		c.mark("light.climb.10", 458.5, Climb.TERRACE, 247.5, 180);
		Keeper.build(c);
	}
}
