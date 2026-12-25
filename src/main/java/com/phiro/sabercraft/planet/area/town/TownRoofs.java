package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.TownKit.G;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;

/** Phase 34: the way over the market: from the net maker's roof along the whale's back to the den, to the gulls, into an attic; and what one only reaches with a leap. */
final class TownRoofs {
	/** Feet on the smuggler's roof. */
	static final int GULLS = G + 12;

	private TownRoofs() {
	}

	static void build(Canvas c) {
		// From the nets to the whale's back.
		double[] a = {285.4, G + 9, 251.4};
		double[] b = {279.9, MarketPlace.planks(13.8), 259.4};
		TownKit.planks(c, a[0], a[1], a[2], b[0], b[1], b[2], 0.95, 0.0);
		Building.span(c, "span_rope", a[0] + 1.1, a[1] + 1.0, a[2] + 0.6, b[0] + 1.1, b[1] + 0.9, b[2] + 0.4, 1);
		Building.span(c, "span_flags", a[0] - 1.0, a[1] + 1.0, a[2] - 0.6, b[0] - 0.9, b[1] + 0.9, b[2] - 0.6, 5);
		c.fill(283, G, 255, 283, G + 10, 255, OsmaraBlocks.DRIFTWOOD.fence);
		TownKit.mark(c, "roofs.2", 279.0, MarketPlace.planks(13.4), 260.4, 180);
		MarketWhale.Spot s = MarketWhale.at(24.1);
		TownKit.mark(c, "roofs.3", s.x(), MarketPlace.planks(24.1), s.z(), 85);

		// Over the cloth stall to the gulls: it hangs through and swings.
		double[] d = {275.4, MarketPlace.planks(9.4), 259.0};
		TownKit.planks(c, d[0], d[1], d[2], 275.5, GULLS, 271.0, 0.95, 0.9);
		Building.span(c, "span_rope", d[0] - 0.95, d[1] + 0.9, d[2], 274.5, GULLS + 0.9, 271.2, 2);
		Building.span(c, "span_rope", d[0] + 1.05, d[1] + 0.9, d[2] + 0.4, 276.5, GULLS + 0.9, 271.2, 3);

		for (int x = 274; x <= 276; x++) {
			c.air(x, GULLS, 271);
		}

		gulls(c);
		// Down to the hatch nobody boards up.
		TownKit.planks(c, 271.6, GULLS, 277.0, 265.4, G + 8, 271.4, 0.9, 0.0);
		c.air(272, GULLS, 276);
		c.air(272, GULLS, 277);
		c.air(272, GULLS, 278);
		Building.span(c, "span_rope", 272.4, GULLS + 1.0, 275.6, 266.0, G + 9.0, 270.8, 4);
		leaps(c);
	}

	/** The loft of the messenger gulls and their keeper's chair. */
	private static void gulls(Canvas c) {
		Style s = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_CLAY, 351);
		int y = GULLS;
		int top = Building.storey(c, 277, y, 276, 281, 281, s.foot(s.wall()), 2);
		c.fill(277, y - 1, 276, 281, y - 1, 281, OsmaraBlocks.DECK_PLATE);
		TownKit.pent(c, 277, top, 276, 281, 281, Direction.EAST, s.gable().over(1).pitch(0.5));
		// Open towards the west, wire in the windows.
		c.clear(277, y, 278, 277, y + 1, 279);
		c.fill(278, y + 1, 276, 280, y + 1, 276, net.minecraft.world.level.block.Blocks.IRON_BARS);
		c.fill(281, y + 1, 278, 281, y + 1, 280, net.minecraft.world.level.block.Blocks.IRON_BARS);
		// (The hatch from the house comes up inside.)
		c.set(280, y - 1, 280, Canvas.facing(net.minecraft.world.level.block.Blocks.LADDER, Direction.NORTH));
		TownKit.wall(c, "nest_boxes", 280, y + 0.1, 278, Direction.WEST, 0);
		TownKit.wall(c, "nest_boxes", 278, y + 0.1, 280, Direction.NORTH, 1);
		c.prop("sack_open", 278.5, y, 277.6, 0, 0);
		c.prop("bucket", 279.4, y, 277.4, 0, 0);
		c.prop("nest_boxes", 276.5, y, 276.6, 90, 2);
		TownKit.seat(c, "chair_wood", 274.6, y, 279.6, 90, 1, "roofs.gulls.seat");
		c.prop("table_side", 274.6, y, 280.4, 0, 1);
		Building.lamp(c, "lantern", 274.6, y + 0.6, 280.4, 0, 0);
		c.prop("shells", 275.6, y, 274.6, 0, 0);
		c.prop("water_tank", 279.6, y, 273.6, 0, 0);
		c.prop("antenna", 273.4, y, 273.4, 0, 1);
		c.prop("vent_roof", 276.6, y, 280.8, 0, 2);
		TownKit.mark(c, "roofs.5", 275.6, y, 278.5, -90);
		c.mark("gulls.town", 278.5, y + 3.6, 278.5, 60);
	}

	/** A basket on a mast over the cantina's keel, and a ledge on the clock mender's gable: for somebody who can leap. */
	private static void leaps(Canvas c) {
		int keel = c.top(292, 283);
		c.fill(292, keel + 1, 283, 292, keel + 6, 283, TownKit.BEAM);

		for (int x = 291; x <= 293; x++) {
			for (int z = 282; z <= 284; z++) {
				if (x != 292 || z != 283) {
					c.set(x, keel + 4, z, OsmaraBlocks.BOATWOOD.topSlab());
				}
			}
		}

		c.set(290, keel + 5, 283, OsmaraBlocks.BOATWOOD.fence);
		c.prop("chest", 293.5, keel + 5, 283.5, -90, 2);
		c.prop("weather_vane", 292.5, keel + 7, 283.5, 60, 1);
		TownKit.mark(c, "leap.1", 291.5, keel + 5, 282.5, 160);

		// A board under the great clock with a tin box.
		c.fill(266, G + 12, 229, 270, G + 12, 229, (x, y, z) -> x == 268 ? null : OsmaraBlocks.BOATWOOD.topSlab());
		c.prop("canisters", 266.6, G + 13, 229.6, 20, 2);
		TownKit.mark(c, "leap.2", 270.5, G + 13, 229.5, 0);
	}
}
