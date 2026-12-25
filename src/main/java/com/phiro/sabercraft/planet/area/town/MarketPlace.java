package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.TownKit.G;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Phase 34: the market under the whale ({@link MarketWhale}): bones, sails, stalls between the ribs, the planks along its back, the den in the skull. */
final class MarketPlace {
	/** The skull: its middle, and the height it hangs at. */
	static final double SKULL_X = 271.9;
	static final double SKULL_Y = 96.6;
	static final double SKULL_Z = 246.6;
	/** Feet on the planks in the skull. */
	static final double DEN = 97.5;

	private MarketPlace() {
	}

	static void build(Canvas c) {
		bones(c);
		walk(c);
		den(c);
		stalls(c);
		middle(c);
		lights(c);
		c.zone("quarter.market", 266, G - 1, 250, 306, G + 16, 274, false);
	}

	private static void bones(Canvas c) {
		for (int rib = 0; rib < MarketWhale.RIBS; rib++) {
			for (int side = -1; side <= 1; side += 2) {
				for (int up = 0; up < 2; up++) {
					Vec3 p = MarketWhale.ribFoot(rib, side, up == 1);
					c.prop("whale_rib", p.x, p.y, p.z, 0, rib * 4 + (side > 0 ? 2 : 0) + up);
				}

				for (int h = 0; h < 4; h++) {
					double t = Math.asin((h + 0.5) / MarketWhale.at(MarketWhale.along(rib)).high()) / (Math.PI / 2.0);
					Vec3 p = MarketWhale.arch(MarketWhale.along(rib), side, t, 0.0);
					c.solid(new AABB(p.x - 0.34, G + h, p.z - 0.34, p.x + 0.34, G + h + 1, p.z + 0.34));
				}
			}
		}

		for (int bay = 0; bay < MarketWhale.RIBS - 1; bay++) {
			for (int side = -1; side <= 1; side += 2) {
				int kind = bay * 2 + (side > 0 ? 1 : 0);

				// (Two bays are open to the sky.)
				if (kind != 12 && kind != 15) {
					Vec3 p = MarketWhale.sailFoot(bay, side);
					c.prop("whale_sail", p.x, p.y, p.z, 0, kind);
				}
			}
		}

		for (int i = 0; i < 18; i++) {
			double along = 0.9 + i * 2.15;
			MarketWhale.Spot s = MarketWhale.at(along);
			c.prop("whale_vertebra", s.x(), G + s.high() + 0.3, s.z(), (float) Math.toDegrees(Math.atan2(-s.tx(), s.tz())), 3 + i * 5);
		}

		for (int side = 0; side < 2; side++) {
			// (The gate looks to the square, so left and right change.)
			double x = SKULL_X + (side == 0 ? 4.4 : -4.4);
			c.prop("whale_jaw", x, G + 5.5, SKULL_Z + 2.4, 180, side);
			c.solid(new AABB(x - 0.42, G + 1, SKULL_Z + 2.7, x + 0.42, G + 5, SKULL_Z + 3.7));
		}

		c.prop("whale_skull", SKULL_X, SKULL_Y, SKULL_Z, 180, 0);
	}

	/** Planks along the back, from the skull to the tail: rope on both sides, not everywhere. */
	private static void walk(Canvas c) {
		double end = MarketWhale.length() - 1.4;

		for (int x = 266; x <= 305; x++) {
			for (int z = 246; z <= 268; z++) {
				double best = 9.0;
				double along = 0.0;

				for (double a = 0.0; a <= end; a += 0.25) {
					MarketWhale.Spot s = MarketWhale.at(a);
					double d = Math.hypot(x + 0.5 - s.x(), z + 0.5 - s.z());

					if (d < best) {
						best = d;
						along = a;
					}
				}

				if (best > 1.1 || z < 249) {
					continue;
				}

				int halves = (int) Math.round(planks(along) * 2.0);
				int y = Math.floorDiv(halves - 1, 2);
				boolean old = Noise.hash(x, 5, z, 91) < 0.25F;
				c.set(x, y, z, Math.floorMod(halves, 2) == 1 ? (old ? OsmaraBlocks.BOATWOOD : OsmaraBlocks.DRIFTWOOD).slab() : (old ? OsmaraBlocks.BOATWOOD : OsmaraBlocks.DRIFTWOOD).topSlab());
			}
		}

		// Posts at the ribs, ropes between them.
		for (int side = -1; side <= 1; side += 2) {
			double[] last = null;

			for (int rib = 0; rib < MarketWhale.RIBS; rib++) {
				MarketWhale.Spot s = MarketWhale.at(MarketWhale.along(rib));
				int x = (int) Math.floor(s.x() - s.tz() * side * 1.75);
				int z = (int) Math.floor(s.z() + s.tx() * side * 1.75);
				int y = (int) Math.floor(planks(MarketWhale.along(rib)) + 0.01);
				c.set(x, y - 1, z, OsmaraBlocks.DRIFTWOOD.topSlab());
				c.set(x, y, z, OsmaraBlocks.DRIFTWOOD.fence);
				double[] now = {x + 0.5, y + 0.9, z + 0.5};

				// (Open where one steps over to the roofs.)
				if (last != null && !(side < 0 && rib == 3) && !(side > 0 && (rib == 2 || rib == 6))) {
					Building.span(c, "span_rope", last[0], last[1], last[2], now[0], now[1], now[2], rib);
				}

				last = now;
			}
		}

		// The lookout at the tail, and the mast with the rungs that begin too high.
		int y = (int) Math.floor(planks(end));

		for (int x = 302; x <= 304; x++) {
			for (int z = 262; z <= 265; z++) {
				if (c.isAir(x, y - 1, z)) {
					c.set(x, y - 1, z, OsmaraBlocks.DRIFTWOOD.topSlab());
				}
			}
		}

		c.fill(304, G, 261, 304, y + 2, 261, TownKit.BEAM);
		Building.ladder(c, 304, G + 2, 262, Direction.SOUTH, y - 1);
		c.prop("crate_wood", 304.5, G, 262.5, 6, 2);
		Building.railing(c, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 0.15, new int[] {305, y, 262}, new int[] {305, y, 266}, new int[] {302, y, 266});
		Building.fence(c, OsmaraBlocks.DRIFTWOOD, 1.0, 1);
		c.prop("barrel_open", 304.3, y, 265.2, 0, 0);
		Building.lamp(c, "lantern", 303.6, y, 265.4, 0, 1);
		TownKit.mark(c, "roofs.tail", 302.5, y, 264.5, -90);
	}

	/** The height of the planks' upper side over the back. */
	static double planks(double along) {
		return Math.round((G + MarketWhale.at(along).high() + 1.25) * 2.0) / 2.0;
	}

	/** Somebody lives in the head: boards behind the eyes, a hammock, treasures. At night the eyes glow. */
	private static void den(Canvas c) {
		int y = 97;

		for (int x = 268; x <= 275; x++) {
			for (int z = 245; z <= 250; z++) {
				double back = SKULL_Z - (z + 0.5);
				double half = back < -3 ? 2.6 : 3.0;

				if (Math.abs(x + 0.5 - SKULL_X) < half) {
					c.set(x, y, z, (Noise.hash(x, 6, z, 92) < 0.3F ? OsmaraBlocks.BOATWOOD : OsmaraBlocks.DRIFTWOOD).slab());
				}
			}
		}

		c.prop("bedroll", 270.2, DEN, 246.6, 30, 1);
		c.prop("cushions", 273.7, DEN, 246.4, 0, 1);
		c.prop("table_low", 272.2, DEN, 245.7, 8, 2);
		Building.lamp(c, "lantern", 272.3, DEN + 0.42, 245.7, 20, 2);
		c.prop("toy_boat", 271.9, DEN + 0.42, 245.8, 30, 3);
		c.prop("chest", 269.6, DEN, 248.6, -80, 1);
		c.prop("shells", 273.6, DEN, 248.4, 0, 2);
		c.prop("music_drum", 274.4, DEN, 247.7, 30, 1);
		c.prop("books_stack", 270.9, DEN, 245.6, 10, 1);
		Building.light(c, 270.5, 99, 245.5, 13);
		Building.light(c, 273.5, 99, 245.5, 13);
		TownKit.mark(c, "roofs.4", 271.9, DEN, 248.5, 180);
		c.mark("find.town.2", 270.6, DEN, 248.6, 80);
		c.zone("in.town.den", 268, 96, 244, 276, 102, 251, true);
	}

	/** A point beside the market's middle line: {@code d} blocks to a side, and the yaw of one who looks to the middle. */
	private static double[] beside(double along, int side, double d) {
		MarketWhale.Spot s = MarketWhale.at(along);
		return new double[] {s.x() - s.tz() * side * d, s.z() + s.tx() * side * d, Math.toDegrees(Math.atan2(s.tz() * -side, s.tx() * -side))};
	}

	/** A stall in a bay, its keeper's mark behind it and one for a customer before it. */
	private static void stall(Canvas c, String id, int bay, int side, double shift, int seed, String name) {
		double along = MarketWhale.along(bay) + MarketWhale.every() / 2.0 + shift;
		double[] p = beside(along, side, 4.7);
		Building.stall(c, id, p[0], G, p[1], (float) p[2], seed);

		if (name != null) {
			double[] keeper = beside(along, side, 5.95);
			double[] front = beside(along, side, 3.0);
			TownKit.mark(c, "market." + name, keeper[0], G, keeper[1], (float) p[2]);
			TownKit.mark(c, "market." + name + ".front", front[0], G, front[1], (float) p[2] + 180.0F);
		}
	}

	/** Something at a bay: along the way from the bay's middle, away from the market's middle line, turned. */
	private static void thing(Canvas c, String id, int bay, int side, double shift, double d, double up, double turn, int variant) {
		double[] p = beside(MarketWhale.along(bay) + MarketWhale.every() / 2.0 + shift, side, d);

		if (id.equals("lantern") || id.equals("candles") || id.equals("stove_small") || id.equals("lamp_floor")) {
			Building.lamp(c, id, p[0], G + up, p[1], (float) (p[2] + turn), variant);
		} else {
			c.prop(id, p[0], G + up, p[1], (float) (p[2] + turn), variant);
		}
	}

	private static void stalls(Canvas c) {
		stall(c, "stall_spices", 1, -1, 0.0, 3, "spices");
		stall(c, "stall_curios", 2, -1, 0.0, 6, "curios");
		stall(c, "stall_fruit", 3, -1, 0.0, 9, "fruit");
		stall(c, "stall_scrap", 1, 1, 0.0, 12, "nilo");
		stall(c, "stall_cloth", 2, 1, 0.1, 15, "bexa");
		stall(c, "stall_fish", 7, 1, -0.2, 21, "fish");

		// What Nilo has not sold yet.
		thing(c, "scrap_heap", 1, 1, 1.6, 6.6, 0, 40, 7);
		thing(c, "engine_nacelle", 1, 1, -2.4, 6.4, 0, 90, 1);
		thing(c, "poster", 1, 1, 0.9, 3.9, 0.05, 0, 4);
		// Bexa's bales and carpets.
		thing(c, "airer", 2, 1, 1.9, 5.6, 0, 20, 3);
		thing(c, "rug_long", 2, 1, 0.0, 3.4, 0, 3, 1);
		// Fish: tubs, a scale, ice that runs over the stones.
		thing(c, "scale_tripod", 7, 1, 1.9, 4.6, 0, 0, 2);
		thing(c, "fish_crate", 7, 1, -2.1, 4.1, 0, 14, 0);
		thing(c, "fish_crate", 7, 1, -2.0, 4.2, 0.3, 4, 1);
		thing(c, "barrel_open", 7, 1, -2.2, 5.3, 0, 0, 2);

		// Lamps and candles on an empty stall's table.
		double along = MarketWhale.along(6) + 2.2;
		double[] p = beside(along, 1, 4.8);
		Building.stall(c, "stall_empty", p[0], G, p[1], (float) p[2], 18);
		int[] kinds = {0, 1, 2, 0, 2};

		for (int i = 0; i < 5; i++) {
			double[] q = beside(along - 1.0 + i * 0.5, 1, 4.65 + (i % 2) * 0.3);
			c.prop(i == 3 ? "candles" : "lantern", q[0], G + 0.9, q[1], i * 40, kinds[i]);
		}

		p = beside(along, 1, 6.0);
		TownKit.mark(c, "market.lamps", p[0], G, p[1], (float) p[2]);

		// Pots, beside the alley to the main street.
		along = MarketWhale.along(4) + 2.0;
		p = beside(along, -1, 4.9);
		Building.stall(c, "stall_empty", p[0], G, p[1], (float) p[2], 25);

		for (int i = 0; i < 3; i++) {
			double[] q = beside(along - 0.9 + i * 0.85, -1, 4.9);
			c.prop(i == 1 ? "fruit_bowl" : "cups", q[0], G + 0.9, q[1], i * 50, i);
		}

		thing(c, "pots", 4, -1, -1.0, 3.7, 0, 0, 1);
		thing(c, "pots", 4, -1, 1.5, 3.8, 0, 10, 3);
		p = beside(along, -1, 6.1);
		TownKit.mark(c, "market.pots", p[0], G, p[1], (float) p[2]);
		hesk(c);
		kitchen(c);
	}

	/** The booth nobody looks at: tarred cloth, one red lamp, faces on paper. */
	private static void hesk(Canvas c) {
		int x0 = 298;
		int z0 = 258;
		c.fill(x0, G, z0, x0 + 3, G + 2, z0, TownKit.TAR_BEAM);
		c.fill(x0, G, z0 + 1, x0, G + 2, z0 + 1, TownKit.TAR_BEAM);
		c.fill(x0 + 3, G, z0 + 1, x0 + 3, G + 2, z0 + 1, TownKit.TAR_BEAM);
		c.fill(x0, G + 3, z0, x0 + 3, G + 3, z0 + 1, TownKit.TAR_BEAM);
		c.fill(x0, G + 3, z0 + 2, x0 + 3, G + 3, z0 + 2, OsmaraBlocks.QUAY.topSlab());
		c.prop("desk_papers", 300.0, G, 260.1, 180, 1);
		c.prop("holo_table_off", 299.0, G, 259.9, 0, 2);
		TownKit.seat(c, "chair_wood", 300.0, G, 259.45, 0, 2, null);
		Building.lamp(c, "lantern_hung", 300.5, G + 2, 259.5, 0, 2);
		c.prop("notices", 302.5, G + 0.9, 260.5 - 1.0, -90, 5);
		c.prop("poster", 299.6, G + 1.0, 259.5, 0, 0);
		c.prop("poster", 300.9, G + 1.1, 259.5, 0, 0);
		c.prop("poster", 297.5, G + 1.0, 259.5, 90, 0);
		c.prop("crate_long", 302.6, G, 260.9, 80, 0);
		TownKit.mark(c, "market.hesk", 300.5, G, 259.35, 0);
		TownKit.mark(c, "market.hesk.front", 300.2, G, 261.9, 180);
	}

	/** The soup that is always warm: a stove without a house, one long table for everybody. */
	private static void kitchen(Canvas c) {
		thing(c, "stove_small", 4, 1, -1.2, 5.6, 0, 0, 1);
		thing(c, "table_long", 4, 1, 0.5, 4.9, 0, 0, 1);
		thing(c, "soup_pot", 4, 1, 0.2, 4.9, 0.77, 0, 0);
		thing(c, "plates", 4, 1, 1.1, 4.8, 0.77, 0, 2);
		thing(c, "bread", 4, 1, 1.4, 5.0, 0.77, 30, 1);
		thing(c, "table_long", 4, 1, 0.1, 2.9, 0, 4, 2);
		thing(c, "meal", 4, 1, -0.6, 2.75, 0.77, 180, 3);
		thing(c, "meal", 4, 1, 0.7, 3.05, 0.77, 0, 3);
		thing(c, "cups", 4, 1, 0.2, 2.9, 0.77, 60, 1);
		double along = MarketWhale.along(4) + 2.25;

		for (int i = 0; i < 2; i++) {
			double[] p = beside(along, 1, i == 0 ? 3.7 : 2.1);
			float yaw = (float) p[2] + (i == 0 ? 4 : 184);
			c.prop("bench_wood", p[0], G, p[1], yaw, i);
			TownKit.mark(c, "market.seat" + (i + 1), p[0], G, p[1], yaw);
		}

		double[] p = beside(along + 0.3, 1, 5.9);
		TownKit.mark(c, "market.soup", p[0], G, p[1], (float) p[2]);
		thing(c, "canisters", 4, 1, -2.0, 5.2, 0, 0, 1);
	}

	/** The middle: the old capstan everybody leans on, and the ship's wheel with lamps over it. */
	private static void middle(Canvas c) {
		MarketWhale.Spot s = MarketWhale.at(17.0);
		c.prop("capstan", s.x() + 0.2, G, s.z() - 0.2, 20, 1);
		c.prop("notices", s.x() + 0.2, G + 0.1, s.z() + 1.6, 0, 9);
		double y = G + 5.8;
		c.prop("wheel_chandelier", s.x(), y, s.z(), 15, 1);
		Building.light(c, s.x(), y - 2.6, s.z(), 15);

		for (int i = 1; i <= 3; i++) {
			c.prop("chain_hung", s.x(), y + i * 1.9 - 0.9, s.z(), 15, i);
		}

		MarketWhale.Spot a = MarketWhale.at(4.4);
		TownKit.mark(c, "market", a.x(), G, a.z(), -38);
		a = MarketWhale.at(20.2);
		TownKit.mark(c, "market.mid", a.x(), G, a.z(), 108);
		a = MarketWhale.at(35.5);
		TownKit.mark(c, "market.quay", a.x(), G, a.z(), 90);
		// A small lookout for cats at the clay lane's corner.
		c.prop("cat_corner", 267.4, G, 256.6, -100, 0);
	}

	/** Warm strings from rib to rib. */
	private static void lights(Canvas c) {
		for (int rib = 0; rib + 1 < MarketWhale.RIBS; rib++) {
			// Zig-zag from side to side under the sails.
			int side = rib % 2 == 0 ? 1 : -1;
			Vec3 a = MarketWhale.arch(MarketWhale.along(rib), side, 0.42, -0.35);
			Vec3 b = MarketWhale.arch(MarketWhale.along(rib + 1), -side, 0.42, -0.35);

			if (rib == 3) {
				continue;
			}

			Building.lights(c, a.x, a.y, a.z, b.x, b.y, b.z, rib % 3 == 1 ? 1 : 0, 12);
		}

		// A round paper lantern under every second rib's arch on the walk to the quay.
		for (int rib = 5; rib < 9; rib += 2) {
			MarketWhale.Spot s = MarketWhale.at(MarketWhale.along(rib));
			Building.lamp(c, "lantern_hung", s.x(), G + s.high() - 2.0, s.z(), 0, 2);
		}
	}
}
