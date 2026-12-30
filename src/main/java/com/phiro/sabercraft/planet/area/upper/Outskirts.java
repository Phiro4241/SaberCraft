package com.phiro.sabercraft.planet.area.upper;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Street;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/**
 * Phase 34: the meadows behind the upper town: fog nets over a pond, a ring of old stones, the keeper's kitchen garden, a
 * fallen watchtower, the road to the south with its shrine, and a small boat on the hill that somebody made a summer house of.
 */
final class Outskirts {
	private Outskirts() {
	}

	static void build(Canvas c) {
		paths(c);
		nets(c);
		stones(c);
		kitchenGarden(c);
		watchtower(c);
		southRoad(c);
		summerHouse(c);
		green(c);
	}

	private static void paths(Canvas c) {
		Building.street(c, Street.TRACK, 2.2, 41, new double[] {177, 236}, new double[] {168, 241}, new double[] {161, 252}, new double[] {160, 262}, new double[] {165, 274}, new double[] {173, 283}, new double[] {178, 290});
		Building.street(c, Street.TRACK, 1.8, 42, new double[] {168, 241}, new double[] {158, 230}, new double[] {154, 222});
		Building.street(c, Street.TRACK, 1.8, 43, new double[] {165, 274}, new double[] {158, 288}, new double[] {157, 297}, new double[] {164, 310}, new double[] {166, 318});
	}

	/** Nets that comb water out of the morning fog; it runs through a stone channel into a pond. */
	private static void nets(Canvas c) {
		double[][] at = {{147.5, 210.5, 12}, {153.5, 208.0, 8}, {159.5, 206.5, -4}, {165.8, 206.5, 6}};

		for (int i = 0; i < at.length; i++) {
			c.prop("fog_net", at[i][0], c.ground(at[i][0], at[i][1]), at[i][1], (float) at[i][2], i);
		}

		// The pond lies level in the meadow, stones round it.
		Land land = new Land(c, 140, 208, 172, 232);
		land.flat(Land.disc(154, 219, 6.4, 5.0), 100, 7, null);
		land.lay();

		for (int x = 147; x <= 161; x++) {
			for (int z = 213; z <= 225; z++) {
				double r = Math.hypot((x + 0.5 - 154.0) / 1.35, z + 0.5 - 219.0) + 0.5 * Noise.hash(x, z, 1, 82);

				if (r < 3.7) {
					c.set(x, 99, z, Blocks.WATER);
					c.set(x, 98, z, r < 2.4 ? Blocks.WATER.defaultBlockState() : OsmaraBlocks.SHELFSTONE_DARK.state());
					c.set(x, 97, z, OsmaraBlocks.DRIED_MUD);
				} else if (r < 4.7) {
					c.set(x, 99, z, Noise.hash(x, z, 2, 82) < 0.6 ? OsmaraBlocks.SHELF_MOSS : OsmaraBlocks.SHELFSTONE);
				}
			}
		}

		for (int i = 0; i < 5; i++) {
			double a = i * 1.3 + 0.4;
			double x = 154 + Math.cos(a) * 5.4;
			double z = 219 + Math.sin(a) * 4.2;
			c.prop(i % 2 == 0 ? "salt_plant" : "rock_small", x, c.ground(x, z), z, i * 70, i % 2 == 0 ? 2 + i * 5 : i);
		}

		c.prop("boat_row_broken", 158.6, c.ground(158.6, 222.4), 222.4, 40, 0);
		c.prop("bucket", 155.2, c.ground(155.2, 223.6), 223.6, 0, 0);
		c.mark("upper.pond", 155.0, c.ground(155.0, 224.6), 224.6, 180);
	}

	/** Seven stones older than the harbour, one of them carved. */
	private static void stones(Canvas c) {
		double cx = 152.0;
		double cz = 258.0;

		for (int i = 0; i < 7; i++) {
			double a = Math.toRadians(20 + i * 360.0 / 7);
			double x = cx + Math.sin(a) * 6.2;
			double z = cz - Math.cos(a) * 6.2;

			if (i == 4) {
				// One has fallen.
				c.prop("rock_cluster", x, c.ground(x, z), z, 30, 4);
			} else {
				c.prop("star_stone", x, c.ground(x, z), z, (float) (20 + i * 360.0 / 7), i == 2 ? 6 : i * 2 + 1);
			}
		}

		c.prop("candles_off", cx, c.ground(cx, cz), cz, 0, 0);
		c.prop("shells", cx + 0.8, c.ground(cx + 0.8, cz + 0.4), cz + 0.4, 0, 3);
		c.prop("wind_bells", cx + 8.8, c.ground(cx + 8.8, cz + 0.5), cz + 0.5, 90, 4);
		// (Before the carved one.)
		c.mark("upper.stones", cx + 3.2, c.ground(cx + 3.2, cz + 2.06), cz + 2.06, -57);
		c.mark("find.upper.7", cx - 4.4, c.ground(cx - 4.4, cz - 2.0), cz - 2.0, 60);
	}

	/** What the keeper of the House grows: kale, samphire, flowers for the graves; a shed, a rain butt, a scarecrow. */
	private static void kitchenGarden(Canvas c) {
		int y = 103;
		Land land = new Land(c, 160, 270, 179, 300);
		land.flat(Land.rect(166, 280, 177, 294), y, 5, null);
		land.lay();

		for (int row = 0; row < 3; row++) {
			int z = 281 + row * 4;
			c.fill(167, y - 1, z, 176, y - 1, z + 1, OsmaraBlocks.HEATH);

			for (int i = 0; i < 5; i++) {
				boolean kale = (row + i) % 3 != 1;
				c.prop(kale ? "crop_kale" : "crop", 168 + i * 2, y, z + 1, 0, kale ? row * 7 + i : 3 + 4 * i);
			}
		}

		for (int z = 279; z <= 295; z += 4) {
			c.prop("drystone_4", 165.0, c.ground(165.0, z), z + 0.5, 90, z);
		}

		c.prop("scarecrow", 171.6, y, 283.6, 150, 1);
		// A shed of old hatches.
		Style s = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_SEA, 141);
		int top = Building.shell(c, 173, y, 291, 177, 295, s, 3);
		Building.gable(c, 173, top, 291, 177, 295, Direction.Axis.X, s.gable().pitch(1.0));
		Building.door(c, Building.Door.PLAIN, 175, y, 291, Direction.NORTH, s, 1);
		Building.window(c, Building.Window.SMALL, 173, y + 1, 293, Direction.WEST, s, 1);
		c.prop("tool_rack", 176.5, y + 1.3, 293.4, 90, 2);
		c.prop("sack_open", 174.6, y, 294.4, 180, 4);
		c.prop("basket", 176.3, y, 294.3, 200, 1);
		c.prop("barrel_open", 172.4, y, 291.6, 0, 0);
		c.prop("handcart", 170.4, y, 292.6, 70, 0);
		c.prop("bench_wood", 171.0, y, 280.4, 0, 2);
		Building.lamp(c, "lamp_cage", 174.0, y + 1.6, 290.5, 180, 0);
		c.mark("names.garden", 171.0, y, 288.0, 150);
	}

	/** A watchtower that fell long ago: a stump one can enter, a piece of floor on high that only a leap reaches. */
	private static void watchtower(Canvas c) {
		double cx = 150.5;
		double cz = 296.5;
		int y = c.land(150, 296) + 1;
		Canvas.Paint old = Canvas.worn(151, 0.35F, OsmaraBlocks.SHELFSTONE, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE_DARK, OsmaraBlocks.SHELF_MOSS);

		for (int x = 145; x <= 156; x++) {
			for (int z = 291; z <= 302; z++) {
				double r = Math.hypot(x + 0.5 - cx, z + 0.5 - cz);

				if (r > 5.4) {
					continue;
				}

				c.down(x, y - 1, z, old);
				c.clear(x, y, z, x, y + 8, z);

				if (r > 4.2) {
					// The wall stands high in the north west, and is gone towards the road.
					double a = Math.atan2(z + 0.5 - cz, x + 0.5 - cx);
					double high = 6.4 + 4.6 * Math.cos(a - Math.toRadians(-140)) + 1.4 * (Noise.hash(x, z, 1, 83) - 0.5);

					for (int h = 0; h < high; h++) {
						c.set(x, y + h, z, old.at(x, y + h, z));
					}
				} else {
					c.set(x, y - 1, z, Noise.hash(x, z, 2, 83) < 0.4 ? OsmaraBlocks.SHELL_GRIT : OsmaraBlocks.SHELFSTONE);
					double a = Math.atan2(z + 0.5 - cz, x + 0.5 - cx);

					// What is left of the upper floor.
					if (Math.cos(a - Math.toRadians(-140)) > 0.45 && r > 1.6) {
						c.set(x, y + 3, z, r > 3.4 || Noise.hash(x, z, 3, 83) < 0.8 ? OsmaraBlocks.DRIFTWOOD.full() : OsmaraBlocks.DRIFTWOOD.topSlab());
					}
				}
			}
		}

		c.clear(150, y, 301, 151, y + 2, 302);
		c.prop("rubble_big", 155.4, c.ground(155.4, 300.4), 300.4, 30, 2);
		c.prop("rubble", 152.4, y, 298.6, 0, 5);
		c.prop("campfire_off", 150.6, y, 297.0, 0, 1);
		c.prop("bones", 153.2, y, 295.4, 0, 2);
		c.prop("vines_hung", 149.4, y + 2, 295.6, 0, 7);
		// On high: a chest, a lamp somebody still fills.
		c.prop("chest", 147.6, y + 4, 294.4, -45, 2);
		Building.lamp(c, "lantern", 148.6, y + 4, 293.4, 0, 1);
		c.prop("bedroll", 149.6, y + 4, 293.6, 90, 0);
		c.prop("upper_telescope", 147.4, y + 4, 296.0, 90, 0);
		c.mark("upper.leap1", 148.8, y + 4, 295.0, 135);
		c.mark("find.upper.8", 148.4, y + 4, 294.8, 135);
		c.mark("upper.ruin", 150.9, y, 299.4, 180);
	}

	/** The road to the south: its fork, a shrine at the spring, a cart that lost a wheel. */
	private static void southRoad(Canvas c) {
		double[] fork = {206.4, 317.4};
		c.prop("sign_post", fork[0], c.ground(fork[0], fork[1]), fork[1], 20, 1);
		c.prop("cairn", 214.6, c.ground(214.6, 316.6), 316.6, 0, 2);
		// The shrine: a bow set upright in a niche of stone, water before it.
		int y = (int) Math.floor(c.ground(182.5, 319.5));
		c.clear(179, y, 316, 186, y + 7, 319);
		c.fill(180, y - 2, 313, 185, y + 3, 315, Town.STONE);
				Building.arch(c, 182, y, 315, Direction.SOUTH, 3, 3, 1, OsmaraBlocks.MASONRY);
		c.clear(181, y, 314, 183, y + 1, 314);
		c.fill(180, y + 4, 313, 185, y + 4, 315, OsmaraBlocks.ROOF_SEA.slab());
		c.fill(179, y - 1, 316, 186, y - 1, 318, OsmaraBlocks.MASONRY);
		c.prop("grave_bow", 182.5, y, 314.6, 0, 9);
		Bits.glow(c, "grave_lamp", 181.4, y, 315.5, 0, 1, 11);
		c.prop("dew_basin", 185.4, y, 317.2, 0, 1);
		c.prop("bench_stone", 180.2, y, 317.2, -60, 2);
		c.prop("ribbons", 183.6, y + 2.0, 316.1, 0, 5);
		c.mark("upper.shrine", 182.5, y, 317.6, 180);
		double gx = 196.4;
		double gz = 317.0;
		c.prop("cart_hay", gx, c.ground(gx, gz), gz, 70, 1);
		c.prop("sacks", gx + 2.2, c.ground(gx + 2.2, gz + 0.6), gz + 0.6, 30, 0);
		c.prop("cairn_lamp_off", 163.6, c.ground(163.6, 316.4), 316.4, 0, 1);

		// Walls along the road's cut, where it leaves the town.
		for (int i = 0; i < 4; i++) {
			double z = 279 + i * 9.0;
			double x = 208.4 - 0.2 * i;
			c.prop(i % 2 == 0 ? "shrub_dry" : "rock_small", x, c.ground(x, z, 101), z, 40 * i, i);
		}

		Building.lamp(c, "lamp_crook", 216.4, c.ground(216.4, 280.0, 101), 280.0, 90, 2);
		Building.lamp(c, "lamp_crook", 206.0 + 1.6, c.ground(207.6, 304.0, 101), 304.0, -90, 3);
	}

	/** On the hill south of the lookout: a small boat on dry land, curtains in its wheelhouse. */
	private static void summerHouse(Canvas c) {
		double x = 226.5;
		double z = 315.5;
		int y = (int) Math.floor(c.ground(x, z));
		Land land = new Land(c, 216, 304, 235, 328);
		land.flat(Land.disc(x, z, 6.5, 7.0), y, 4, null);
		land.lay();
		c.prop("boat_fishing", x, y, z, 200, 2);
		c.prop("table_low", 222.6, y, 317.4, 20, 1);
		c.prop("chair_arm", 221.6, y, 318.4, -130, 2);
		c.prop("cushions", 223.4, y, 318.6, 0, 1);
		c.prop("campfire_off", 222.4, y, 313.6, 0, 0);
		c.prop("fish_rack", 230.6, y, 311.4, 20, 0);
		c.prop("planter", 229.6, y, 318.6, 0, 0);
		c.prop("lute", 221.0, y, 316.8, -60, 1);
		Building.lamp(c, "lantern", 222.7, y + 0.43, 317.3, 0, 2);
		c.fill(219, y, 311, 219, y + 2, 311, OsmaraBlocks.DRIFTWOOD.fence);
		Building.lights(c, 219.5, y + 2.8, 311.5, x - 1.0, y + 4.0, z - 1.0, 1, 9);
		c.mark("upper.summer", 223.1, y, 315.1, 60);
		c.mark("upper.summer.seat", 221.6, y, 318.4, -130);
		Building.street(c, Street.TRACK, 1.8, 44, new double[] {227, 298}, new double[] {226.5, 303}, new double[] {224.5, 309});
	}

	/** Plants, stones, trees, thin on the wide ground and thicker at walls. */
	private static void green(Canvas c) {
		String[] kinds = {"tuft", "tuft", "tuft_flower", "salt_plant", "shrub_dry", "rock_small", "lichen", "tuft"};
		int n = 0;

		for (int i = 0; i < 260 && n < 62; i++) {
			double x = 141 + 94 * Noise.hash(i, 1, 0, 84);
			double z = 201 + 134 * Noise.hash(i, 2, 0, 84);
			int top = c.top((int) x, (int) z);

			if (x > 177 && z > 205 && z < 300 && x < 219 || x > 210 && z < 264 || !turf(c, (int) x, top, (int) z)) {
				continue;
			}

			c.prop(kinds[(int) (Noise.hash(i, 3, 0, 84) * kinds.length)], x, c.ground(x, z), z, 360 * Noise.hash(i, 4, 0, 84), i);
			n++;
		}

		double[][] trees = {{171.0, 228.0, 1}, {173.6, 252.0, 2}, {167.0, 262.6, 6}, {145.6, 238.0, 8}, {176.4, 306.0, 11}, {221.0, 299.0, 13}, {232.4, 303.0, 4}, {147.0, 312.0, 17}};

		for (double[] t : trees) {
			c.prop("tree_wind", t[0], c.ground(t[0], t[1]), t[1], (float) (24 * (Noise.hash((int) t[0], 1, 1, 84) - 0.5)), (int) t[2]);
		}

		for (double[] t : new double[][] {{183.4, 256.4, 1}, {204.0, 258.0, 2}, {216.6, 252.0, 5}, {229.0, 264.6, 3}, {178.0, 270.0, 9}, {162.0, 232.0, 6}}) {
			c.prop("tamarisk", t[0], c.ground(t[0], t[1]), t[1], 0, (int) t[2]);
		}
	}

	private static boolean turf(Canvas c, int x, int y, int z) {
		var state = c.get(x, y, z);
		var cube = OsmaraBlocks.cubeOf(state);
		return cube == OsmaraBlocks.SALT_TURF || cube == OsmaraBlocks.HEATH || cube == OsmaraBlocks.SHELF_MOSS;
	}
}
