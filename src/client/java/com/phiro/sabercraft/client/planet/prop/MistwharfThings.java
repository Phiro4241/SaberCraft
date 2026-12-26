package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.Outposts2Tiles;
import com.phiro.sabercraft.client.interior.tiles.UpperTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: the stilt village's things of work and home: glass floats, bottled nights, charts of fog, the school boat, the shrine, what children build. */
final class MistwharfThings {
	/** Glass of the floats, and what the nights look like in their bottles. */
	private static final int[] GLASS = {0xFF8FD0B8, 0xFF86B8D8, 0xFFE8B070, 0xFFD88A80, 0xFFB8D890, 0xFFC8A8DC, 0xFFE8E4D0};
	private static final int[] NIGHTS = {0xFF6EE0D0, 0xFF58B8E8, 0xFF9A8CF0, 0xFFA8F0C8, 0xFFF0C8D8, 0xFFE8F0D0, 0xFF60D8A0};

	private MistwharfThings() {
	}

	static void init() {
		PropModels.add("mist_float_bench", Kit.of(MistwharfThings::floatBench));
		PropModels.add("mist_floats", Kit.of(MistwharfThings::floats));
		PropModels.add("mist_fish_row", Kit.of(MistwharfThings::fishRow));
		PropModels.add("mist_nights", Kit.of(MistwharfThings::nights));
		PropModels.add("mist_chart_table", Kit.of(MistwharfThings::chartTable));
		PropModels.add("mist_logs", Kit.of(MistwharfThings::logs));
		PropModels.add("mist_school", Kit.of(MistwharfThings::school));
		PropModels.add("mist_shrine", Kit.of(MistwharfThings::shrine));
		PropModels.add("mist_float_candles", Kit.of(MistwharfThings::floatCandles));
		PropModels.add("mist_kids_hut", Kit.of(MistwharfThings::kidsHut));
		PropModels.add("mist_kids_boat", Kit.of(MistwharfThings::kidsBoat));
		PropModels.add("mist_board", Kit.of(MistwharfThings::board));
		PropModels.add("mist_fog_funnel", Kit.of(MistwharfThings::funnel));
		PropModels.add("mist_hatch", Kit.of(MistwharfThings::hatch));
	}

	/** A float of glass in its net, r across from the middle; lit: a flame in it. */
	private static void ball(Kit k, double x, double y, double z, double r, int colour, boolean lit) {
		if (lit) {
			k.mat(UpperTiles.FLOAT_LAMP, Kit.mix(colour, 0xFFFFFFFF, 0.55)).bright().scale(0).ball(x, y, z, r, 9, 6).lit();
			k.at(x, y, z, 30).holo(CommonTiles.GLOW_SPOT, Kit.mix(colour, 0xFFFFC070, 0.5) & 0xFFFFFF, 90).both(true).onSouth(-r * 2.4, -r * 2.4, r * 2.4, r * 2.4, 0, 0, 0, 1, 1).both(false).lit().end();
		} else {
			k.mat(HarbourTiles.GLASS_PORT, colour).ball(x, y, z, r, 9, 6);
		}

		k.mat(CommonTiles.ROPE, 0xFFE0CCA0).hoop(x, y, z, r * 1.02, r * 0.07, 10, 3, 0).hoop(x, y, z, r * 1.02, r * 0.07, 10, 3, 1).hoop(x, y, z, r * 1.02, r * 0.07, 10, 3, 2);
	}

	/** Floats hung from a beam on cords, a bunch of five; some lit. */
	private static void floats(Kit k) {
		k.mat(CommonTiles.WOOD_GREY).bar(-0.7, 0.9, 0.02, 0.7, 0.95, -0.02, 0.035, 0.03, 6);

		for (int i = 0; i < 5; i++) {
			double x = -0.56 + i * 0.28;
			double z = k.r(i + 40, -0.1, 0.1);
			double y = k.r(i, 0.05, 0.6);
			double r = k.r(i + 10, 0.1, 0.17);
			k.mat(CommonTiles.ROPE).bar(x, y + r, z, x, 0.92, 0, 0.01, 0.01, 3);
			ball(k, x, y, z, r, GLASS[k.pick(i + 20, 0, 1, 2, 3, 4, 5, 6)], k.r(i + 30) < 0.45);
		}
	}

	/** The glass blower's bench: pipes, tongs, a glowing gather on the stone, floats that cool in sand. */
	private static void floatBench(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN).box(-0.95, 0.82, -0.42, 0.95, 0.9, 0.42);
		k.mat(CommonTiles.WOOD_TAR);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * 0.85, 0, -0.34, s * 0.8, 0.82, -0.3, 0.1, 0.1).beam(s * 0.85, 0, 0.34, s * 0.8, 0.82, 0.3, 0.1, 0.1);
		}

		k.mat(CommonTiles.BOARD_GREY).box(-0.8, 0.25, -0.3, 0.8, 0.3, 0.3);
		k.mat(CommonTiles.ROCK).bev(-0.25, 0.9, -0.15, 0.2, 0.95, 0.25, 0.02);
		k.mat(CommonTiles.EMBER, 0xFFFFC890).bright().ball(-0.03, 1.03, 0.05, 0.1, 9, 6).lit();
		k.mat(CommonTiles.STEEL).bar(0.05, 1.03, 0.05, 1.0, 1.0, 0.24, 0.016, 0.014, 5).bar(-0.75, 0.93, 0.3, 0.1, 0.93, 0.36, 0.014, 0.014, 5).bar(-0.5, 0.92, 0.22, -0.3, 0.93, 0.38, 0.012, 0.012, 4);
		k.mat(CommonTiles.PAINT_PANEL, Kit.OCHRE).box(-0.92, 0.9, -0.38, -0.4, 1.0, 0.1, Kit.STAND);
		k.mat(CommonTiles.GRAIN, 0xFFE8D8B0).box(-0.9, 0.98, -0.36, -0.42, 1.01, 0.08, Kit.UP);

		for (int i = 0; i < 4; i++) {
			ball(k, -0.8 + i % 2 * 0.26, 1.08, -0.24 + i / 2 * 0.24, 0.1, GLASS[(k.v + i * 2) % 7], false);
		}

		for (int i = 0; i < 5; i++) {
			ball(k, -0.62 + i * 0.32, 0.42, k.r(i, -0.1, 0.12), 0.13, GLASS[(k.v + i) % 7], false);
		}

		k.mat(CommonTiles.BURLAP).box(0.45, 0.9, -0.34, 0.85, 0.93, -0.05, Kit.STAND);
		ball(k, 0.65, 1.07, -0.2, 0.15, GLASS[(k.v + 3) % 7], true);
	}

	/** Smoked fish on a pole, 3.8 long: hung by twos (origin: the pole). */
	private static void fishRow(Kit k) {
		k.mat(CommonTiles.WOOD_TAR).bar(-1.95, 0.02, 0, 1.95, 0.02, 0, 0.03, 0.03, 5);
		k.mat(HarbourTiles.FISH_SMOKED).both(true);

		for (int i = 0; i < 6; i++) {
			if (k.r(i) < 0.12) {
				continue;
			}

			double x = -1.6 + i * 0.64;
			k.at(x, 0.02, k.r(i + 10, -0.04, 0.04), k.r(i + 20, -14, 14)).onSouth(-0.31, -0.74, 0.31, 0.0, 0, 0, 0, 1, 1).end();
		}

		k.both(false);
	}

	/** Shelves of bottles, 1.9 wide, 2.4 high: in every one a night's fog, with its label. The back at z -0.5. */
	private static void nights(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN).box(-0.95, 0, -0.5, -0.89, 2.35, -0.12).box(0.89, 0, -0.5, 0.95, 2.35, -0.12);
		k.mat(CommonTiles.WOOD_TAR).box(-0.89, 0, -0.5, 0.89, 2.35, -0.47, Kit.SOUTH);

		for (int row = 0; row < 5; row++) {
			double y = 0.1 + row * 0.46;
			k.mat(CommonTiles.BOARD_BROWN).box(-0.92, y - 0.04, -0.48, 0.92, y, -0.12);
			double x = -0.82;
			int i = row * 11;

			while (x < 0.8) {
				double r = k.r(i, 0.05, 0.085);
				double h = k.r(i + 100, 0.2, 0.34);
				int c = NIGHTS[(int) (k.r(i + 200) * 6.99F)];

				if (k.r(i + 300) > 0.08) {
					double z = -0.29 + k.r(i + 400, -0.04, 0.05);
					k.at(x + r, y, z);

					if (k.r(i + 500) < 0.82) {
						k.mat(Outposts2Tiles.NIGHT_MIST, Kit.shade(c, 0.82)).bright().lathe(7, r, 0.01, r, h * 0.62, r * 0.35, h * 0.8).lit();
					} else {
						k.mat(UpperTiles.GLASS_GREEN).lathe(7, r, 0.01, r, h * 0.62, r * 0.35, h * 0.8);
					}

					k.mat(HarbourTiles.GLASS_PORT, 0xFFD8F0E8).lathe(6, r * 0.36, h * 0.78, r * 0.32, h * 0.95);
					k.mat(CommonTiles.BOARD_BROWN).lathe(5, r * 0.3, h * 0.94, r * 0.34, h * 1.04, 0, h * 1.04);
					int q = i % 4;
					k.mat(Outposts2Tiles.NIGHT_LABEL).onSouth(-r * 0.75, h * 0.16, r * 0.75, h * 0.44, r + 0.004, q % 2 * 0.5, q / 2 * 0.5, q % 2 * 0.5 + 0.5, q / 2 * 0.5 + 0.5);
					k.end();
				}

				x += r * 2 + 0.035;
				i++;
			}
		}

		k.at(0, 1.2, -0.1).holo(CommonTiles.GLOW_SPOT, 0x5FC8C0, 70).onSouth(-1.3, -1.4, 1.3, 1.4, 0, 0, 0, 1, 1).lit().end();
	}

	/** The elder's table: the great chart of the fog, pins and red thread, weights of sea glass, a wooden model of the wharf. */
	private static void chartTable(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN).bev(-1.25, 0.72, -0.7, 1.25, 0.8, 0.7, 0.02);
		k.mat(HomeTiles.DRAWER, 0xFFB89870);

		for (int i = 0; i < 3; i++) {
			k.onSouth(-1.05 + i * 0.72, 0.5, -0.41 + i * 0.72, 0.72, 0.66, 0, 0.5, 1, 1);
		}

		k.mat(CommonTiles.WOOD_BROWN).box(-1.12, 0.48, -0.6, 1.12, 0.72, 0.655);

		for (int s = -1; s <= 1; s += 2) {
			for (int e = -1; e <= 1; e += 2) {
				k.latheAt(e * 1.08, 0, s * 0.56, 7, 0.07, 0, 0.05, 0.08, 0.08, 0.2, 0.05, 0.3, 0.08, 0.5);
			}
		}

		k.mat(Outposts2Tiles.FOG_CHART).both(true).onTop(-1.0, -0.62, 0.55, 0.62, 0.812, 0, 0, 1, 1).at(0.62, 0.815, 0, -12).onTop(-0.02, -0.5, 0.62, 0.45, 0, 0.2, 0, 0.8, 0.9).end().both(false);
		int[] glass = {0xFF8FD0B8, 0xFFE8B070, 0xFF86B8D8, 0xFFD88A80};

		for (int i = 0; i < 4; i++) {
			k.mat(HarbourTiles.GLASS_PORT, glass[i]).ball(i % 2 == 0 ? -0.94 : 0.5, 0.85, i < 2 ? -0.55 : 0.55, 0.055, 7, 4);
		}

		// Pins with thread between them, over the lines of the chart.
		double[][] pins = {{-0.76, 0.3}, {-0.47, 0.13}, {-0.27, -0.16}, {0.07, -0.24}, {0.36, -0.45}};

		for (int i = 0; i < pins.length; i++) {
			k.mat(CommonTiles.STEEL).bar(pins[i][0], 0.81, pins[i][1], pins[i][0], 0.9, pins[i][1], 0.006, 0.006, 3);
			k.mat(CommonTiles.PAINT, 0xFFC04838).ball(pins[i][0], 0.91, pins[i][1], 0.018, 5, 4);

			if (i > 0) {
				k.rope(pins[i - 1][0], 0.895, pins[i - 1][1], pins[i][0], 0.895, pins[i][1], 0.01, 0.004, 2);
			}
		}

		// Dividers, a lens, a pencil, an open log.
		k.mat(HarbourTiles.BRONZE).bar(0.1, 0.82, 0.3, 0.26, 0.83, 0.08, 0.009, 0.006, 4).bar(0.26, 0.83, 0.08, 0.36, 0.82, 0.32, 0.006, 0.009, 4).hoop(-0.3, 0.825, 0.42, 0.1, 0.014, 10, 4, 1).bar(-0.2, 0.825, 0.42, -0.02, 0.825, 0.46, 0.012, 0.012, 4);
		k.mat(HarbourTiles.LEDGER).at(0.98, 0.83, -0.25, 14).onTop(-0.24, -0.2, 0.24, 0.2, 0.02, 0, 0, 1, 1).mat(CommonTiles.LEATHER, 0xFF6A4A3A).box(-0.26, -0.01, -0.22, 0.26, 0.015, 0.22).end();
		// A little wharf on matchstick poles.
		k.at(0.92, 0.8, 0.34, 20).mat(CommonTiles.BOARD_GREY).box(-0.22, 0.12, -0.12, 0.22, 0.14, 0.12);

		for (int i = 0; i < 9; i++) {
			double x = -0.2 + i % 5 * 0.1;
			k.bar(x, 0, -0.1 + i / 5 * 0.2, x, 0.13, -0.1 + i / 5 * 0.2, 0.006, 0.006, 3);
		}

		k.mat(HarbourTiles.CLINKER, Kit.RED).box(-0.1, 0.14, -0.05, 0.12, 0.2, 0.05).mat(CommonTiles.WOOD_BROWN).bar(0, 0.2, 0, 0, 0.4, 0, 0.007, 0.004, 3).end();
	}

	/** Forty years of logs, 1.7 wide, 2 high, back at z -0.5. */
	private static void logs(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN).box(-0.85, 0, -0.5, -0.79, 2.0, -0.16).box(0.79, 0, -0.5, 0.85, 2.0, -0.16).box(-0.88, 1.96, -0.5, 0.88, 2.02, -0.13).box(-0.79, 0.0, -0.5, 0.79, 0.06, -0.16);
		k.mat(Outposts2Tiles.LOG_BOOKS);

		for (int i = 0; i < 2; i++) {
			k.onSouth(-0.79, 0.06 + i * 0.95, 0.0, 1.01 + i * 0.95, -0.2, 0, 0, 1, 1).onSouth(0.0, 0.06 + i * 0.95, 0.79, 1.01 + i * 0.95, -0.2, 0, 0, 1, 1);
		}

		k.mat(CommonTiles.WOOD_BROWN).box(-0.79, 0.5, -0.24, 0.79, 0.54, -0.16).box(-0.79, 0.98, -0.24, 0.79, 1.03, -0.16).box(-0.79, 1.46, -0.24, 0.79, 1.5, -0.16);
		k.mat(HarbourTiles.BRONZE).bar(-0.8, 1.06, -0.12, 0.8, 1.06, -0.12, 0.012, 0.012, 4);
	}

	/** The school: an old boat with four benches, chalk and slates, a paper chart of letters, a small sail as its roof, hung on four ropes. */
	private static void school(Kit k) {
		HarbourBoats.Lines l = new HarbourBoats.Lines(6.8, 2.5, 1.0, 0.76, 0.3);
		k.at(0, -0.22, 0);
		k.mat(HarbourTiles.CLINKER_TAR);
		HarbourBoats.skin(k, l, 0, 0.55, 12, 3, 0, false, null);
		k.mat(HarbourTiles.CLINKER, 0xFFE0B45C);
		HarbourBoats.skin(k, l, 0.55, 0.8, 12, 1, 0, false, null);
		k.mat(HarbourTiles.CLINKER, 0xFF6EA6A0);
		HarbourBoats.skin(k, l, 0.8, 1, 12, 1, 0, false, null);
		k.mat(Outposts2Tiles.KID_BOARDS).scale(1.4);
		HarbourBoats.skin(k, l, 0, 1, 12, 4, 0.05, true, null);
		k.mat(CommonTiles.WOOD_PAINTED, Kit.RED);
		HarbourBoats.gunwale(k, l, 0.1, 0.08, null);
		k.mat(CommonTiles.WOOD_TAR);
		HarbourBoats.keel(k, l, 0.12);
		k.end();

		for (int i = 0; i < 7; i++) {
			double x = -0.9 + i * 0.26;
			double z = 2.6 - Math.pow(Math.abs(x + 0.12) / 0.9, 2) * 1.2;
			k.mat(CommonTiles.BOARD_GREY).board(x, 0.34, -3.2, x + 0.25, 0.4, z);
		}

		// Benches, two by two, each child's sign on its place.
		for (int i = 0; i < 2; i++) {
			double z = 0.6 + i * 1.2;
			double w = i == 0 ? 0.95 : 0.78;
			k.mat(CommonTiles.WOOD_BROWN).box(-w, 0.76, z - 0.16, w, 0.82, z + 0.16).box(-w + 0.1, 0.4, z - 0.05, -w + 0.18, 0.76, z + 0.05).box(w - 0.18, 0.4, z - 0.05, w - 0.1, 0.76, z + 0.05);
			k.mat(UpperTiles.SLATE).at(-0.45, 0.83, z, 8).onTop(-0.15, -0.13, 0.15, 0.13, 0.012, 0, 0, 1, 1).end();
		}

		k.mat(HomeTiles.DRAWINGS).onNorth(-0.34, 0.5, 0.34, 0.96, 2.75, 0, 0, 1, 1);
		// The roof: two hoops with a small sail.
		k.mat(CommonTiles.WOOD_BROWN);

		for (double z : new double[] {-1.4, 0.4, 2.0}) {
			double w = z > 1 ? 1.0 : 1.18;
			k.tube(0.03, 5, false, -w, 0.8, z, -w * 0.95, 1.9, z, -w * 0.5, 2.45, z, 0, 2.6, z, w * 0.5, 2.45, z, w * 0.95, 1.9, z, w, 0.8, z);
		}

		k.mat(Outposts2Tiles.SAIL_OLD, 0xFFE8D8B8).scale(1.8).both(true).surface(8, 8, (a, b) -> {
			double z = -1.7 + 3.9 * b;
			double w = 1.24 - (z > 0.4 ? (z - 0.4) * 0.12 : 0);
			double t = (a - 0.5) * 2;
			return Kit.p(w * Math.sin(t * 1.35) / Math.sin(1.35), 2.66 - 0.62 * t * t - 0.09 * Math.sin((b * 2.2) % 1 * Math.PI), z);
		}).both(false);
		// The ropes it swings on.
		k.mat(CommonTiles.ROPE);

		for (int s = -1; s <= 1; s += 2) {
			k.bar(s * 0.98, 0.95, -3.0, s * 1.6, 7.2, -3.9, 0.04, 0.04, 4).bar(s * 0.85, 0.95, 2.2, s * 1.6, 7.2, 4.0, 0.04, 0.04, 4);
		}

		// A bell to call them, at the stern.
		k.mat(CommonTiles.IRON).tube(0.02, 4, false, -0.9, 0.8, -3.1, -0.9, 1.9, -3.1, -0.7, 2.0, -3.1).mat(HarbourTiles.BRONZE).at(-0.68, 1.98, -3.1).lathe(9, 0.13, -0.24, 0.1, -0.15, 0.07, -0.04, 0, 0).end();
	}

	/** The shrine: a ship's bell in a frame of ribs, seven lamps of glass before it, bowls of salt, ribbons. */
	private static void shrine(Kit k) {
		k.mat(CommonTiles.ROCK_SALT).bev(-0.9, 0, -0.45, 0.9, 0.42, 0.4, 0.06);
		k.mat(CommonTiles.WOOD_GREY).box(-0.95, 0.42, -0.48, 0.95, 0.5, 0.45);
		k.mat(UpperTiles.RIB);

		for (int s = -1; s <= 1; s += 2) {
			k.tube(0.09, 6, false, s * 0.8, 0.3, -0.25, s * 0.92, 1.2, -0.25, s * 0.66, 2.0, -0.25, s * 0.2, 2.42, -0.25, 0, 2.5, -0.25);
		}

		k.mat(HarbourTiles.BRONZE).at(0, 2.3, -0.25).lathe(14, 0.4, -0.82, 0.38, -0.76, 0.3, -0.6, 0.25, -0.35, 0.22, -0.12, 0.12, -0.02, 0, 0).mat(HarbourTiles.BRONZE_BAND).lathe(14, 0.395, -0.74, 0.325, -0.62).end();
		k.mat(CommonTiles.IRON).bar(0, 2.3, -0.25, 0, 2.5, -0.25, 0.03, 0.03, 5).bar(0, 2.3, -0.25, 0, 1.45, -0.25, 0.014, 0.014, 4).ball(0, 1.45, -0.25, 0.06, 6, 4);

		for (int i = 0; i < 7; i++) {
			double a = Math.PI * (0.08 + 0.84 * i / 6);
			ball(k, -Math.cos(a) * 0.76, 0.595 + (i % 2) * 0.03, -0.22 + Math.sin(a) * 0.5, 0.1, GLASS[i], i != 4);
		}

		k.mat(HomeTiles.CROCKERY).latheAt(0.0, 0.5, 0.0, 10, 0.05, 0, 0.15, 0.03, 0.18, 0.1, 0.16, 0.1, 0.1, 0.05).mat(CommonTiles.GRAIN).disc(0, 0.58, 0, 0.15, 9, true);
		k.mat(UpperTiles.RIBBON);

		for (int i = 0; i < 4; i++) {
			k.mat(UpperTiles.RIBBON, Kit.CLOTHS[(i * 3 + 2) % 8]).both(true).at(-0.75 + i * 0.5, 1.9 + (i % 3 == 0 ? -0.25 : 0.3), -0.2, k.r(i, -25, 25)).onSouth(-0.14, -0.9, 0.14, 0, 0.055, 0, 0, 1, 1).end().both(false);
		}
	}

	/** Floats cut open, a candle in each, on a board. */
	private static void floatCandles(Kit k) {
		k.mat(CommonTiles.WOOD_GREY).at(0, 0, 0, k.r(1, -20, 20)).box(-0.4, 0, -0.18, 0.4, 0.05, 0.18);

		for (int i = 0; i < 3; i++) {
			int c = GLASS[(k.v + i * 2) % 7];
			double x = -0.26 + i * 0.26;
			k.mat(HarbourTiles.GLASS_PORT, c).both(true).latheAt(x, 0.05, 0, 9, 0.04, 0, 0.1, 0.05, 0.11, 0.12, 0.09, 0.18).both(false);
			k.mat(HomeTiles.WAX).latheAt(x, 0.07, 0, 6, 0.035, 0, 0.035, 0.1, 0, 0.1);
			k.mat(CommonTiles.FLAME).bright().both(true).at(x, 0.17, 0, 40).onSouth(-0.05, 0, 0.05, 0.13, 0, 0, 0, 1, 1).end().at(x, 0.17, 0, 130).onSouth(-0.05, 0, 0.05, 0.13, 0, 0, 0, 1, 1).end().both(false).lit();
		}

		k.at(0, 0.2, 0).holo(CommonTiles.GLOW_SPOT, 0xFFC080, 110).both(true).onSouth(-0.6, -0.5, 0.6, 0.6, 0, 0, 0, 1, 1).both(false).lit().end().end();
	}

	/** A house for three small people: crates, a door for a dog, a roof of a broken oar and a coat. */
	private static void kidsHut(Kit k) {
		k.mat(Outposts2Tiles.KID_BOARDS).scale(1.1);
		k.box(-0.8, 0.0, -0.75, 0.8, 0.1, 0.8);
		k.box(-0.8, 0.1, -0.75, -0.72, 1.3, 0.7).box(0.72, 0.1, -0.75, 0.8, 1.2, 0.7).box(-0.72, 0.1, -0.75, 0.72, 1.3, -0.68);
		k.box(-0.72, 0.1, 0.64, -0.3, 1.2, 0.7).box(0.3, 0.1, 0.64, 0.72, 1.15, 0.7).box(-0.3, 0.95, 0.64, 0.3, 1.2, 0.7);
		k.mat(CommonTiles.CANVAS_WORN, 0xFFB8604C).scale(1.6).both(true).surface(7, 6, (a, b) -> {
			double x = -1.0 + 2 * a;
			return Kit.p(x, 1.62 - 0.36 * Math.abs(x) + 0.03 * Math.sin(b * 9 + a * 4), -0.95 + 1.95 * b);
		}).both(false);
		HarbourBoats.oar(k, 0, 1.6, -1.2, 0.02, 1.62, 1.35);
		k.mat(CommonTiles.SIGNS_D).both(true).onSouth(-0.2, 0.98, 0.2, 1.36, 0.72, 0.5, 0, 1, 0.5).both(false);
		k.mat(HomeTiles.QUILT).box(-0.65, 0.1, -0.6, 0.2, 0.2, 0.3, Kit.STAND);
		k.mat(HomeTiles.CUSHION, 0xFFD8B061).ball(-0.4, 0.26, -0.42, 0.2, 0.08, 0.16, 8, 4, -90, 90);
		k.mat(CommonTiles.PAINT, 0xFFC8D0D0).latheAt(0.55, 0.1, 0.1, 8, 0.09, 0, 0.09, 0.22, 0.07, 0.22, 0.07, 0.04);
	}

	/** The boat of the small wharf: a wash trough with a name, tied on. */
	private static void kidsBoat(Kit k) {
		k.at(0, 0.02, 0, 0, 0, 4);
		HarbourBoats.Lines l = new HarbourBoats.Lines(2.2, 0.95, 0.42, 0.8, 0.12);
		k.mat(HarbourTiles.CLINKER, k.pick(1, Kit.TEAL, Kit.RED, Kit.OCHRE));
		HarbourBoats.skin(k, l, 0, 1, 8, 3, 0, false, null);
		k.mat(Outposts2Tiles.KID_BOARDS);
		HarbourBoats.skin(k, l, 0, 1, 8, 3, 0.03, true, null);
		k.mat(CommonTiles.BOARD_GREY);
		HarbourBoats.gunwale(k, l, 0.05, 0.05, null);
		HarbourBoats.thwart(k, l, 0.4, 0.8, 0.18);
		k.mat(CommonTiles.BOARD_GREY).bar(0, 0.02, 0.35, 0.02, 1.5, 0.35, 0.03, 0.02, 5);
		k.mat(CommonTiles.CANVAS_WORN, 0xFFE8D8A8).scale(0).both(true).surface(3, 3, (a, b) -> Kit.p(0.1 * Math.sin(a * 3), 1.42 - 0.9 * b, 0.345 - 0.8 * a * (0.2 + 0.8 * b))).both(false).end();
		k.mat(CommonTiles.ROPE).tube(0.02, 4, false, 0, 0.5, 1.0, -0.4, 0.2, 1.1, -0.9, 0.3, 0.9);
	}

	/** A small board painted by a hand in a hurry; pictures v & 15. */
	private static void board(Kit k) {
		k.at(0, 0, 0, 0, 0, k.r(1, -5, 5)).mat(CommonTiles.WOOD_PAINTED, Kit.PAINTS[k.v / 16 % 8]).box(-0.42, 0, -0.5, 0.42, 0.5, -0.45);
		k.sign(k.v & 15, 0xFF403830, 0, 0.25, -0.445, 0.4).end();
		k.mat(CommonTiles.ROPE).rope(-0.36, 0.48, -0.47, 0.36, 0.48, -0.47, -0.16, 0.012, 4);
	}

	/** The taster's instrument: a brass funnel that turns to the fog, a coil of glass, a bottle under it. */
	private static void funnel(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN);

		for (int i = 0; i < 3; i++) {
			double a = Math.PI * 2 * i / 3 + 0.4;
			k.bar(Math.cos(a) * 0.42, 0, Math.sin(a) * 0.42, Math.cos(a) * 0.06, 1.1, Math.sin(a) * 0.06, 0.03, 0.025, 5);
		}

		k.mat(HomeTiles.COPPER).both(true).at(0, 1.35, 0.1, -20, -62, 0).lathe(12, 0.05, -0.3, 0.07, 0, 0.16, 0.25, 0.4, 0.5, 0.42, 0.52).end().both(false);
		k.mat(HarbourTiles.GLASS_PORT, 0xFFC8F0E4).hoop(0, 0.95, 0, 0.11, 0.02, 10, 4, 1).hoop(0, 0.88, 0, 0.11, 0.02, 10, 4, 1).hoop(0, 0.81, 0, 0.11, 0.02, 10, 4, 1).bar(0, 0.8, 0.1, 0, 0.55, 0.02, 0.018, 0.018, 4);
		k.mat(Outposts2Tiles.NIGHT_MIST, NIGHTS[k.v % 7]).bright().latheAt(0, 0.2, 0, 8, 0.08, 0, 0.1, 0.03, 0.1, 0.2, 0.03, 0.3).lit();
		k.mat(CommonTiles.WOOD_BROWN).box(-0.2, 0.15, -0.2, 0.2, 0.2, 0.2);
	}

	/** A hatch cover leaning back on its rope, a ring in it. */
	private static void hatch(Kit k) {
		k.at(0, 0, 0, 0, -14, 0).mat(CommonTiles.WOOD_TAR).box(-0.46, 0.02, -0.04, 0.46, 0.92, 0.04).mat(CommonTiles.BOARD_GREY).box(-0.4, 0.2, 0.04, 0.4, 0.28, 0.07).box(-0.4, 0.66, 0.04, 0.4, 0.74, 0.07);
		k.mat(CommonTiles.IRON).hoop(0, 0.5, 0.06, 0.08, 0.016, 9, 4, 2).end();
	}
}
