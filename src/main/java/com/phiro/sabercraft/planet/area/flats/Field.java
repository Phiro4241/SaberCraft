package com.phiro.sabercraft.planet.area.flats;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: what lies about on the Salt Flats: the field of buoys that stayed up on their chains, boats half sunk round the great mirror, a lightship, the salt
 * people, a hole full of crystals, chimneys.
 */
final class Field {
	private static final int Y = Plain.TOP + 1;
	private static final BlockState AIR = Blocks.AIR.defaultBlockState();
	private static final BlockState BARRIER = Blocks.BARRIER.defaultBlockState();

	private Field() {
	}

	static void build(Canvas c) {
		chimneys(c);
		sinkhole(c);
		lightship(c);
		buoys(c);
		boats(c);
		people(c);
		arch(c);
		litter(c);
	}

	// --- Buoys -------------------------------------------------------------------------------------------------

	/** Dry chains with their buoys on top: thick between the way's first gates, thinner outwards. */
	private static void buoys(Canvas c) {
		int n = 0;

		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 10; j++) {
				double x = 300.5 + i * 5.6 + Noise.hash(i, 1, j, 381) * 3.6;
				double z = 535.0 + j * 5.4 + Noise.hash(i, 2, j, 381) * 3.4;
				double out = Math.hypot((x - 319.0) / 19.0, (z - 560.0) / 28.0);
				double beside = Way.beside(x, z);

				if (x < 301.5 || out > 1.0 || beside < 3.4 || Noise.hash(i, 3, j, 381) < 0.10 + 0.45 * out * out) {
					continue;
				}

				double y = c.ground(x, z, Y + 6);

				if (c.get((int) Math.floor(x), Plain.TOP, (int) Math.floor(z)) == Plain.WATER || y > Y + 0.5) {
					continue;
				}

				// Near the way low ones to steer round, further out high ones.
				int high = beside < 6.0 ? 1 + (int) (Noise.hash(i, 4, j, 381) * 2.5) : 1 + (int) (Noise.hash(i, 4, j, 381) * 5.0);
				boolean lamp = n % 5 == 1;
				int kind = (int) (Noise.hash(i, 5, j, 381) * 4.0);

				if (lamp && kind > 1) {
					kind = 1;
				}

				if (c.prop("flats_float", x, y, z, 0, high | kind << 3 | (lamp ? 32 : 0) | n * 64)) {
					double h = high + 2.0;
					c.solid(new AABB(x - 0.2, y, z - 0.2, x + 0.2, y + h, z + 0.2));
					c.solid(new AABB(x - 0.6, y + h, z - 0.6, x + 0.6, y + h + 1.4, z + 0.6));

					if (lamp) {
						Building.light(c, x + 1.0, y + Math.min(h, 5.0), z, 11);
					}
				}

				n++;
			}
		}

		// Two that fell, their chains across the ground.
		c.prop("buoy_big", 311.6, c.ground(311.6, 581.4), 581.4, 30, 2);
		c.prop("buoy_big", 334.4, c.ground(334.4, 556.0), 556.0, -60, 5);
		c.prop("anchor_big", 326.4, c.ground(326.4, 567.6), 567.6, 100, 1);
		c.prop("chain_big", 313.2, c.ground(313.2, 551.4), 551.4, 20, 0);
		c.prop("chain_big", 330.4, c.ground(330.4, 550.6), 550.6, 75, 1);
		c.mark("flats.buoys", 324.5, c.ground(324.5, 548.5), 548.5, 30);
	}

	// --- Boats -------------------------------------------------------------------------------------------------

	/** A boat that lies tipped in the salt, solid under its deck. {@code sunk}: how deep. */
	private static void boat(Canvas c, String id, double x, double z, double sunk, float yaw, double pitch, double roll, int variant, double length, double wide, double high) {
		double y = c.ground(x, z, Y + 3);

		if (!Leaning.ground(c, id, x, y, z, yaw, pitch, roll, sunk, variant)) {
			throw new IllegalStateException("No room for " + id + " at " + x + ", " + z);
		}

		double cos = Math.cos(Math.toRadians(yaw));
		double sin = Math.sin(Math.toRadians(yaw));

		for (int xx = (int) Math.floor(x - length); xx <= x + length; xx++) {
			for (int zz = (int) Math.floor(z - length); zz <= z + length; zz++) {
				double dx = xx + 0.5 - x;
				double dz = zz + 0.5 - z;
				double along = -dx * sin + dz * cos;
				double across = dx * cos + dz * sin;

				if (Math.hypot(along / (length / 2), across / (wide / 2)) > 1.0) {
					continue;
				}

				for (int yy = Y; yy < y + high - 0.4; yy++) {
					if (c.open(xx, yy, zz)) {
						c.set(xx, yy, zz, BARRIER);
					}
				}

				// The salt climbed up on it.
				if (c.open(xx, Y - 1, zz)) {
					c.set(xx, Y - 1, zz, Plain.SALT);
				}
			}
		}
	}

	private static void boats(Canvas c) {
		boat(c, "boat_fishing", 365.4, 611.0, 1.0, 118, -10, 20, 1, 7.0, 3.2, 1.4);
		boat(c, "boat_launch", 401.6, 626.6, 1.1, -30, 10, -20, 0, 5.4, 2.4, 1.0);
		boat(c, "boat_row", 372.6, 607.2, 0.35, 40, 0, 20, 2, 3.0, 1.2, 0.4);
		boat(c, "boat_row", 379.6, 631.4, 0.45, -80, -20, 10, 5, 3.0, 1.2, 0.4);
		boat(c, "boat_row", 407.4, 618.8, 0.3, 10, 0, -10, 7, 3.0, 1.2, 0.4);
		boat(c, "boat_fishing_broken", 352.4, 616.4, 0.5, 60, 0, 0, 2, 6.0, 2.4, 1.0);
		boat(c, "hull_bow", 394.4, 633.6, 0.9, 200, 20, 10, 0, 3.0, 2.4, 1.6);
		boat(c, "boat_row_broken", 330.4, 606.8, 0.15, 65, 0, 10, 1, 0.1, 0.1, 0.0);
		Leaning.ground(c, "mast", 390.4, Y, 611.4, 30, 10, -20, 2.5, 3);
		Leaning.ground(c, "mast", 402.6, c.ground(402.6, 634.0, Y + 1), 634.0, 70, -10, 10, 3.0, 1);
		Leaning.ground(c, "tide_gauge", 396.6, Y, 620.8, 20, 0, 10, 1.6, 0);
		Leaning.ground(c, "crate_small", 398.4, Y, 620.0, 50, 10, 20, 1.1, 0);
		c.prop("anchor_big", 375.6, c.ground(375.6, 634.6), 634.6, 210, 0);
		c.prop("chain_big", 377.4, c.ground(377.4, 633.4), 633.4, 30, 0);
		c.prop("oars", 371.0, c.ground(371.0, 604.6), 604.6, 0, 1);
		c.prop("net_heap", 369.4, c.ground(369.4, 613.6), 613.6, 0, 0);
		c.mark("flats.mirror", 366.5, c.ground(366.5, 605.5), 605.5, -50);
	}

	// --- The lightship -----------------------------------------------------------------------------------------

	private static double beam(double x) {
		double t = (x - 410.5) / 9.5;
		return Math.abs(t) >= 1.0 ? -1.0 : 3.3 * Math.pow(1.0 - Math.pow(Math.abs(t), t > 0 ? 2.0 : 4.0), 0.7);
	}

	/** She marked the channel; nobody ever called her home. Bows to the east, up to the wales in salt; one goes down into her cabin and up to her lamp. */
	private static void lightship(Canvas c) {
		double mid = 496.5;
		int deck = Y + 2;
		Canvas.Paint red = Canvas.worn(391, 0.22F, OsmaraBlocks.HULL_RED, OsmaraBlocks.HULL_RUST, OsmaraBlocks.HULL_RED);
		Canvas.Paint white = Canvas.worn(392, 0.25F, OsmaraBlocks.HULL_WHITE, OsmaraBlocks.HULL_RUST);

		for (int x = 401; x <= 419; x++) {
			for (int z = 492; z <= 500; z++) {
				double w = beam(x + 0.5);
				double side = Math.abs(z + 0.5 - mid);

				if (w < 0.0 || side > w) {
					continue;
				}

				boolean skin = side > w - 1.0 || side > beam(x - 0.5) || side > beam(x + 1.5) || beam(x - 0.5) < 0.6 || beam(x + 1.5) < 0.6;
				c.clear(x, Y - 1, z, x, Y + 9, z);

				for (int y = Y - 3; y < deck; y++) {
					c.set(x, y, z, skin ? y == deck - 1 ? white.at(x, y, z) : red.at(x, y, z) : y == Y - 3 ? OsmaraBlocks.DRIFTWOOD.full() : AIR);
				}

				if (skin) {
					c.set(x, deck, z, x > 414 ? white.at(x, deck, z) : OsmaraBlocks.STEEL.slab());

					if (x > 416) {
						c.set(x, deck + 1, z, OsmaraBlocks.STEEL.slab());
					}
				} else {
					c.set(x, deck - 1, z, Canvas.mix(393, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD).at(x, deck, z));
				}
			}
		}

		// The lamp's tower amidships, a ladder up inside from the cabin.
		int up = deck + 7;

		for (int y = deck; y < up; y++) {
			c.disc(410.5, y, mid, 1.9, y % 4 < 2 ? red : white);
			c.set(410, y, 496, AIR);
		}

		c.set(410, deck - 1, 496, AIR);
		c.disc(410.5, up, mid, 2.6, Canvas.mix(394, OsmaraBlocks.DECK_PLATE));
		c.set(410, up, 496, AIR);
		Building.ladder(c, 410, Y - 2, 496, Direction.SOUTH, up);

		for (int i = 0; i < 16; i++) {
			double a = Math.PI * 2 * i / 16;
			int x = (int) Math.floor(410.5 + Math.cos(a) * 2.2);
			int z = (int) Math.floor(mid + Math.sin(a) * 2.2);

			if (!c.open(x, up, z)) {
				c.set(x, up + 1, z, Blocks.IRON_BARS);
			}
		}

		// The lamp hangs in a cage of four posts under a little roof.
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				for (int y = up + 1; y <= up + 3; y++) {
					c.set(410 + sx, y, 496 + sz, Blocks.IRON_BARS);
				}
			}
		}

		c.disc(410.5, up + 4, mid, 2.4, (x, y, z) -> OsmaraBlocks.ROOF_CLAY.slab());
		c.disc(410.5, up + 4, mid, 1.3, (x, y, z) -> OsmaraBlocks.ROOF_CLAY.full());
		c.set(410, up + 5, 496, OsmaraBlocks.ROOF_CLAY.slab());
		Building.lamp(c, "lantern_hung", 410.5, up + 3, mid, 0, 1);
		c.prop("weather_vane", 410.5, up + 5.5, mid, 30, 0);
		// Down: a hatch aft with a ladder.
		c.set(405, deck - 1, 496, AIR);
		c.set(405, deck - 1, 497, AIR);
		Building.ladder(c, 405, Y - 2, 496, Direction.SOUTH, deck - 1);
		c.set(405, deck, 495, OsmaraBlocks.BOATWOOD.slab());
		// On deck.
		c.prop("fog_horn", 415.4, deck, 496.5, -90, 1);
		c.prop("capstan", 417.0, deck, 496.5, 0, 0);
		c.prop("boat_row_upturned", 407.2, deck, 494.8, 90, 2);
		c.prop("lifebuoy", 409.0, deck + 1.0, 499.4, 0, 1);
		c.prop("barrel", 403.4, deck, 497.6, 0, 1);
		c.prop("rope_coil", 403.6, deck, 495.4, 0, 2);
		// Below: whoever kept the lamp.
		int f = Y - 2;
		c.prop("bed_bunk", 412.6, f, 495.0, -90, 3);
		c.prop("desk_papers", 407.7, f, 495.0, 0, 1);
		c.prop("chair_wood", 407.7, f, 495.9, 180, 2);
		c.prop("map_wall", 407.7, f + 1.0, 494.5, 0, 0);
		c.prop("stove_small_off", 408.6, f, 498.3, 180, 0);
		c.prop("table_round", 412.4, f, 497.8, 0, 0);
		c.prop("cups", 412.3, f + 0.77, 497.8, 40, 1);
		c.prop("shelf_books", 406.6, f + 1.0, 498.5, 180, 4);
		Building.lamp(c, "lantern", 412.8, f + 0.77, 498.0, 20, 0);
		Building.light(c, 407.5, f + 2.0, 496.5, 8);
		c.prop("barrel_open", 415.0, f, 496.2, 0, 0);
		c.prop("photos", 413.8, f + 1.2, 498.5, 180, 7);
		c.mark("flats.lightship", 405.5, deck, 498.5, -120);
		c.mark("flats.lightship.lamp", 411.5, up + 1, 496.5, -90);
		c.mark("flats.lightship.cabin", 409.5, f, 497.5, 100);
		c.zone("in.flats.lightship", 402, f - 0.5, 493.5, 418, deck - 1, 499.5, true);
		// A plank up to the rail on the lee side, salt piled against her.
		c.fill(404, Y, 500, 406, Y, 502, OsmaraBlocks.SALT);
		c.fill(404, Y + 1, 500, 406, Y + 1, 500, OsmaraBlocks.SALT);
		Building.stairs(c, OsmaraBlocks.DRIFTWOOD, null, null, 1, new int[] {404, Y, 504}, new int[] {404, deck, 500});
		Plain.mass(c, 399, Y, 488, 422, Y + 3, 494, (x, y, z) -> Plain.reef(x, y, z) == Plain.DIRTY ? Plain.CRACKED : Plain.SALT,
				(x, y, z) -> Math.abs(z - mid) < beam(x) ? 9.0 : y - Y - 2.3 * Math.max(0.0, 1.0 - Math.abs(x - 411.0) / 11.0) * Math.max(0.0, 1.0 - Math.abs(z - 494.0) / 4.5) - Plain.rough(x, y, z) * 0.5);
	}

	// --- Salt people -------------------------------------------------------------------------------------------

	/** Each of them stands for somebody the sea kept: a family, looking out to where the water was. */
	private static void people(Canvas c) {
		c.prop("shells", 361.0, c.ground(361.0, 539.6, Y + 3), 539.6, 0, 1);
		c.prop("candles_off", 360.6, c.ground(360.6, 544.6, Y + 3), 544.6, 0, 0);
		double[][] at = {{356.4, 533.0, 0}, {357.6, 536.0, 1}, {358.6, 538.6, 5}, {359.4, 541.4, 2}, {359.8, 544.4, 4}, {359.4, 547.4, 6}, {358.4, 549.8, 3}, {361.6, 542.6, 11}};

		for (int i = 0; i < at.length; i++) {
			c.prop("flats_figure", at[i][0], c.ground(at[i][0], at[i][1], Y + 3), at[i][1], (float) (-90 + 6 * (3 - i) + 5 * Math.sin(i * 7)), (int) at[i][2] + 12 * i);
		}

		Building.light(c, 359.0, Y + 1.0, 550.6, 9);
		c.mark("flats.people", 364.5, c.ground(364.5, 540.5), 540.5, 90);
	}

	// --- A hole in the crust -----------------------------------------------------------------------------------

	/** The crust fell in: a ledge winds down to a chamber of crystals round a spring. */
	private static void sinkhole(Canvas c) {
		double cx = 452.0;
		double cz = 612.0;
		int deep = 8;

		for (int x = 440; x <= 464; x++) {
			for (int z = 600; z <= 624; z++) {
				double dx = x + 0.5 - cx;
				double dz = z + 0.5 - cz;
				double r = Math.hypot(dx, dz) + Plain.rough(x, 3.0, z) * 0.9;
				double a = Math.atan2(dz, dx) / (Math.PI * 2) + 0.5;
				int foot = r < 3.0 ? deep : r < 5.7 ? (int) Math.floor(a * (deep + 0.99)) : 0;

				if (r < 5.7) {
					for (int y = Plain.TOP - deep - 1; y <= Plain.TOP + 2; y++) {
						boolean rock = y <= Plain.TOP - foot;
						c.set(x, y, z, rock ? wall(x, y, z) : AIR);
					}
				} else if (r < 7.6 && !c.isAir(x, Plain.TOP, z) && c.open(x, Y, z)) {
					// The broken rim.
					c.set(x, Y, z, OsmaraBlocks.layer(1 + (int) (Noise.hash(x, 5, z, 395) * 5)));
				}
			}
		}

		// The chamber under the northern lip.
		int floor = Plain.TOP - deep;

		for (int x = 442; x <= 464; x++) {
			for (int z = 596; z <= 618; z++) {
				for (int y = floor + 1; y <= floor + 6; y++) {
					double d = Math.sqrt(Math.pow((x + 0.5 - cx) / 6.4, 2) + Math.pow((z + 0.5 - 604.6) / 5.6, 2) + Math.pow((y - floor - 0.5) / 5.2, 2)) + Plain.rough(x, y, z) * 0.16;

					if (d < 1.0) {
						c.air(x, y, z);

						if (y == floor + 1) {
							c.set(x, floor, z, wall(x, floor, z));
						}
					} else if (d < 1.3 && !c.isAir(x, y, z)) {
						c.set(x, y, z, wall(x, y, z));
					}
				}
			}
		}

		c.disc(454.5, floor, 603.5, 2.1, (x, y, z) -> Plain.WATER);
		c.disc(454.5, floor - 1, 603.5, 2.4, (x, y, z) -> Plain.GREEN);
		Building.light(c, 454.5, floor + 1.0, 603.5, 7);
		Building.light(c, 449.0, floor + 2.0, 605.5, 8);
		Building.light(c, 452.5, floor + 3.0, 601.0, 8);

		for (int i = 0; i < 26; i++) {
			double a = i * 2.39996;
			double r = 0.45 + 0.55 * Math.sqrt((i + 0.5) / 26);
			double x = cx + Math.cos(a) * r * 5.6;
			double z = 604.6 + Math.sin(a) * r * 4.8;
			double y = c.ground(x, z, floor + 3);

			if (y < floor + 1 || y > floor + 1.6 || Math.hypot(x - 454.5, z - 603.5) < 2.4 || Math.hypot(x - 452.5, z - 608.5) < 2.2 || !c.open((int) Math.floor(x), floor + 1, (int) Math.floor(z))) {
				continue;
			}

			c.prop("flats_crystals", x, y, z, i * 50, (int) (Noise.hash(i, 1, 1, 396) * 4) + 4 * (int) (Noise.hash(i, 2, 1, 396) * 4) + 16 * i + (i % 3 != 1 ? 1024 : 0));
		}

		for (int i = 0; i < 16; i++) {
			double x = cx + (Noise.hash(i, 3, 1, 396) - 0.5) * 9.0;
			double z = 604.6 + (Noise.hash(i, 4, 1, 396) - 0.5) * 7.0;
			hang(c, x, floor + 2, z, 6, i);
		}

		c.prop("flats_crystals", 447.4, c.ground(447.4, 611.0, Plain.TOP), 611.0, 0, 7);
		c.prop("flats_crystals", 455.8, c.ground(455.8, 614.6, Plain.TOP), 614.6, 0, 22);
		c.prop("ladder_leaning", 451.4, floor + 1.0, 614.0, 180, 1);
		c.prop("lantern_off", 450.4, floor + 1.0, 613.4, 0, 1);
		c.mark("flats.crystals", 451.5, floor + 1, 609.5, 200);
		c.zone("in.flats.crystals", 445, floor, 598, 459, floor + 6, 610, true);
	}

	private static BlockState wall(int x, int y, int z) {
		float h = Noise.hash(x, y, z, 397);
		int band = Math.floorMod(y + (int) Math.round(Plain.rough(x, 0, z) * 1.5), 5);
		return h < 0.14F ? Plain.CRYSTAL : band == 1 ? Plain.ROSE : band == 3 ? Plain.OCHRE : h < 0.5F ? Plain.CRACKED : Plain.SALT;
	}

	/** Hangs a bunch of crystals under the first ceiling above a point. */
	private static void hang(Canvas c, double x, int y, double z, int reach, int seed) {
		int xx = (int) Math.floor(x);
		int zz = (int) Math.floor(z);

		for (int k = 0; k < reach; k++) {
			if (!c.open(xx, y + k, zz)) {
				return;
			}

			if (!c.open(xx, y + k + 1, zz)) {
				c.prop("flats_drip", x, y + k, z, 0, seed % 4 + 4 * (seed / 4 % 3) + 16 * seed);
				return;
			}
		}
	}

	// --- Chimneys and the arch ---------------------------------------------------------------------------------

	/** What springs built under water: hollow pipes of salt, in groups, some broken. */
	private static void chimneys(Canvas c) {
		double[][] at = {{441, 545.6, 7, 1.5}, {443.4, 543.8, 4, 1.2}, {439.4, 548.4, 3, 1.1}, {445.6, 536.0, 5, 1.3}, {426.6, 541.0, 8, 1.7}, {424.4, 544.0, 4, 1.2}, {429.0, 545.6, 3, 1.0}, {459.6, 518.4, 8, 1.6},
				{462.4, 520.8, 5, 1.3}, {446.6, 507.0, 4, 1.2}, {444.6, 590.6, 6, 1.5}, {447.0, 593.0, 3, 1.1}, {390.6, 549.8, 5, 1.4}, {387.6, 552.4, 3, 1.1}, {407.0, 581.2, 6, 1.5}, {404.8, 583.4, 3, 1.1},
				{350.6, 556.4, 4, 1.2}, {466.4, 561.6, 6, 1.5}};

		for (int i = 0; i < at.length; i++) {
			double cx = at[i][0];
			double cz = at[i][1];
			double high = at[i][2];
			double wide = at[i][3];

			// Never in the way: it moves aside.
			for (int k = 0; k < 20 && Way.beside(cx, cz) < wide + 2.0; k++) {
				double gx = Way.beside(cx + 0.1, cz) - Way.beside(cx - 0.1, cz);
				double gz = Way.beside(cx, cz + 0.1) - Way.beside(cx, cz - 0.1);
				double g = Math.max(0.01, Math.hypot(gx, gz));
				cx += gx / g * 0.4;
				cz += gz / g * 0.4;
			}

			double px = cx;
			double pz = cz;
			int seed = i;
			Plain.mass(c, (int) cx - 4, Y, (int) cz - 4, (int) cx + 4, Y + 10, (int) cz + 4, (x, y, z) -> {
				// Every flood left its layer.
				double band = Math.sin((y - Y) * 1.25 + Plain.rough(x * 0.7, seed * 5.0, z * 0.7) * 1.4 + seed);
				return y > Y + high - 2 && band > -0.5 ? Plain.OCHRE : band > 0.7 ? Plain.ROSE : band < -0.7 ? Plain.CRACKED : Plain.SALT;
			}, (x, y, z) -> {
				double t = (y - Y) / high;
				double lean = Math.sin(seed * 2.1) * 0.7 * t * t;
				double r = Math.hypot(x - px - lean, z - pz - lean * 0.6) + Plain.rough(x + seed * 9, y * 1.6, z) * 0.35;
				double at0 = wide * (1.25 - 0.55 * t + 0.35 * Math.max(0.0, 0.3 - t) * 3.0);
				return t > 1.0 ? (t - 1.0) * high : Math.max(r - at0, t > 0.75 ? 0.62 - r : -9.0);
			});
		}
	}

	private static void arch(Canvas c) {
		for (int i = 0; i < 9; i++) {
			hang(c, 380.5 - 0.29 * (i - 4) * 1.2 + (i % 2 - 0.5), Y + 4, 519.0 + (i - 4) * 1.25, 9, i * 5 + 1);
		}

		double[][] at = {{377.4, 512.2}, {384.6, 513.0}, {376.6, 527.0}, {381.8, 528.6}, {383.4, 510.6}};

		for (int i = 0; i < at.length; i++) {
			c.prop("flats_crystals", at[i][0], c.ground(at[i][0], at[i][1], Y + 3), at[i][1], 0, 8 + i % 4 + (i % 2) * 4 + i * 16);
		}
	}

	// --- Small things ------------------------------------------------------------------------------------------

	/** Bones, shells, stones, crystals and grass, more of them near water. */
	private static void litter(Canvas c) {
		String[] dry = {"flats_crystals", "bones", "rock_small", "shells", "flats_slabs", "rock_cluster", "driftwood", "skull", "flats_crystals", "shell_big", "rubble", "crab_pots"};
		String[] wet = {"tuft", "tuft_flower", "tuft", "lichen", "shells", "shrub_dry"};

		for (int i = 0; i < 26; i++) {
			for (int j = 0; j < 24; j++) {
				double x = 302.0 + i * 6.5 + Noise.hash(i, 1, j, 399) * 5.0;
				double z = 482.0 + j * 6.5 + Noise.hash(i, 2, j, 399) * 5.0;
				float h = Noise.hash(i, 3, j, 399);

				if (h > 0.5F || x > 468 || z > 638 || Way.beside(x, z) < 3.4 || x < 356 && z < 522) {
					continue;
				}

				int xx = (int) Math.floor(x);
				int zz = (int) Math.floor(z);

				if (!Plain.bare(c, xx, zz) || x > 352 && x < 458 && z > 552 && z < 592) {
					continue;
				}

				boolean water = false;

				for (int k = 0; k < 8 && !water; k++) {
					water = c.get(xx + (int) Math.round(Math.cos(k * 0.785) * 4), Plain.TOP, zz + (int) Math.round(Math.sin(k * 0.785) * 4)) == Plain.WATER;
				}

				String id = water ? wet[(int) (h * 2 * wet.length)] : dry[(int) (h * 2 * dry.length)];

				if (!water && Noise.hash(i, 4, j, 399) < 0.35F) {
					continue;
				}

				c.prop(id, x, c.ground(x, z, Y + 2), z, h * 720.0F, (int) (h * 9000));
			}
		}
	}
}
