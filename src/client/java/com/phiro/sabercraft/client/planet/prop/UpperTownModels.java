package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.UpperTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Noise;
import org.joml.Vector3f;

/** Phase 34: the shapes of {@link com.phiro.sabercraft.planet.prop.UpperTownProps}: gardens, school, hall (the House of Names: {@link NamesModels}). */
final class UpperTownModels {
	private UpperTownModels() {
	}

	static void init() {
		NamesModels.init();
		PropModels.add("salt_plant", Kit.of(UpperTownModels::saltPlant));
		PropModels.add("tamarisk", Kit.of(UpperTownModels::tamarisk));
		PropModels.add("anchor_great", Kit.of(UpperTownModels::anchorGreat));
		PropModels.add("wind_bells", Kit.of(UpperTownModels::windBells));
		PropModels.add("swing", Kit.of(UpperTownModels::swing));
		PropModels.add("school_desk", Kit.of(UpperTownModels::schoolDesk));
		PropModels.add("slate_board", Kit.of(UpperTownModels::slateBoard));
		PropModels.add("globe_sea", Kit.of(UpperTownModels::globe));
		PropModels.add("chalk_ground", Kit.of(k -> k.mat(UpperTiles.CHALK).onTop(-0.95, -0.95, 0.95, 0.95, 0.014, 0, 0, 1, 1)));
		PropModels.add("tide_clock", Kit.of(UpperTownModels::tideClock));
		PropModels.add("crest_banner", Kit.of(UpperTownModels::crest));
		PropModels.add("covered_chair", Kit.of(UpperTownModels::coveredChair));
		PropModels.add("covered_big", Kit.of(UpperTownModels::coveredBig));
		PropModels.add("upper_telescope", Kit.of(UpperTownModels::telescope));
		PropModels.add("well_gear", Kit.of(UpperTownModels::wellGear));
		PropModels.add("sign_scratch", Kit.of(UpperTownModels::scratch));
		PropModels.add("glass_panel", Kit.of(UpperTownModels::glassPanel));
		PropModels.add("ribbons", Kit.of(UpperTownModels::ribbonsHung));
	}

	// --- Plants ------------------------------------------------------------------------------------------

	/** A thick leaf from the middle outwards, bent up and over: {@code r} long, {@code h} high at its highest. */
	private static void leaf(Kit k, double turn, double r, double h, double w, double droop) {
		double c = Math.cos(turn);
		double s = Math.sin(turn);
		k.both(true);
		Vector3f a = Kit.p(c * 0.04, 0.02, s * 0.04);
		Vector3f b = Kit.p(c * r * 0.55, h, s * r * 0.55);
		Vector3f d = Kit.p(c * r, h - droop, s * r);
		Vector3f side = Kit.p(-s * w / 2, 0, c * w / 2);
		k.quad(new Vector3f(b).add(side), new Vector3f(a).add(side), new Vector3f(a).sub(side), new Vector3f(b).sub(side), 0, 0.45, 1, 1);
		k.quad(new Vector3f(d).add(side), new Vector3f(b).add(side), new Vector3f(b).sub(side), new Vector3f(d).sub(side), 0, 0, 1, 0.45);
		k.both(false);
	}

	/** Kinds v % 5: 0 a rosette of stiff leaves, 1 sea kale, 2 samphire, 3 sea lavender, 4 a mixed clump. */
	private static void saltPlant(Kit k) {
		int kind = k.kind(5);

		switch (kind) {
			case 0 -> {
				double size = 0.42 + 0.28 * k.r(1);

				for (int i = 0; i < 13; i++) {
					double q = i < 7 ? 1.0 : 0.62;
					k.mat(UpperTiles.KALE, Kit.shade(0xFF9FB6A4, 0.84 + 0.3 * k.r(10 + i)));
					leaf(k, i * 2.4 + k.r(2), size * q, size * (i < 7 ? 0.62 : 1.05), 0.17, i < 7 ? 0.05 : -0.1);
				}

				if (k.r(3) < 0.3) {
					// It flowers once, then never again.
					k.mat(UpperTiles.BARK, 0xFFB9C09A).post(0, 0, 0, 1.7, 0.03, 0.015, 5);
					k.cross(UpperTiles.LAVENDER, 0xFFFFE8B0, 0, 1.2, 0, 0.4, 0.75, 2, 30);
				}
			}
			case 1 -> {
				for (int i = 0; i < 11; i++) {
					double q = 0.5 + 0.5 * (i % 3) / 2.0;
					k.mat(UpperTiles.KALE, Kit.shade(0xFFDDEBD8, 0.8 + 0.3 * k.r(10 + i)));
					leaf(k, i * 2.4 + k.r(2) * 6, 0.44 * q, 0.42 - 0.24 * q, 0.34, 0.08);
				}

				k.cross(UpperTiles.LAVENDER, 0xFFFFFFFF, 0, 0.12, 0, 0.36, 0.4, 2, 10);
			}
			case 2 -> k.cross(UpperTiles.SAMPHIRE, 0xFFFFFFFF, 0, 0, 0, 0.8, 0.55 + 0.2 * k.r(1), 3, 360 * k.r(2)).cross(UpperTiles.SAMPHIRE, 0xFFE8D8D0, 0.25, 0, 0.2, 0.5, 0.36, 2, 50);
			case 3 -> k.cross(UpperTiles.LAVENDER, 0xFFFFFFFF, 0, 0, 0, 0.85, 0.75 + 0.2 * k.r(1), 3, 360 * k.r(2)).cross(UpperTiles.LAVENDER, 0xFFF0E4F4, -0.26, 0, 0.18, 0.55, 0.55, 2, 20);
			default -> {
				k.cross(UpperTiles.GRASS_NEW, 0xFFFFFFFF, 0, 0, 0, 0.8, 0.7, 2, 15).cross(UpperTiles.LAVENDER, 0xFFFFFFFF, 0.2, 0, -0.18, 0.5, 0.6, 2, 60);
				k.mat(UpperTiles.KALE, 0xFFC8DAC4);

				for (int i = 0; i < 5; i++) {
					leaf(k, i * 1.26 + 0.4, 0.4, 0.16, 0.24, 0.06);
				}

				k.cross(UpperTiles.FLOWERS, 0xFFFFFFFF, -0.22, 0, 0.16, 0.4, 0.42, 2, 0);
			}
		}
	}

	/** A bush of tamarisk, 1.8 to 2.8 high. */
	private static void tamarisk(Kit k) {
		double h = 1.9 + 0.9 * k.r(1);
		k.mat(UpperTiles.BARK);

		for (int i = 0; i < 4; i++) {
			double a = i * 1.7 + k.r(2) * 3;
			double r = 0.3 + 0.25 * k.r(5 + i);
			double y = h * (0.45 + 0.12 * i % 0.3);
			k.bar(Math.cos(a) * 0.05, 0, Math.sin(a) * 0.05, Math.cos(a) * r, y, Math.sin(a) * r, 0.07, 0.03, 5);
			k.cross(UpperTiles.TAMARISK, Kit.shade(0xFFFFFFFF, 0.84 + 0.2 * k.r(20 + i)), Math.cos(a) * r, y * 0.72, Math.sin(a) * r, 1.5, h - y * 0.6, 3, 40 * i);
			k.mat(UpperTiles.BARK);
		}

		k.cross(UpperTiles.TAMARISK, 0xFFF4F0E8, 0, 0.3, 0, 1.9, h * 0.75, 3, 20);
	}

	/** Ribbons tied to something: {@code n} of them from a height. */
	/** A bunch of them on a ring; where the ceiling is higher the ring hangs on a cord. */
	private static void ribbonsHung(Kit k) {
		double up = k.reach(0, 1.0, 0, 0, 1, 0, 4.0);
		k.mat(CommonTiles.ROPE).hoop(0, 1.0, 0, 0.1, 0.014, 8, 4, 1);

		if (up > 0.03) {
			k.bar(0, 1.12, 0, 0, 1.0 + up, 0, 0.01, 0.01, 3);

			for (int i = 0; i < 3; i++) {
				double a = Math.PI * 2 * i / 3;
				k.bar(Math.cos(a) * 0.1, 1.0, Math.sin(a) * 0.1, 0, 1.13, 0, 0.008, 0.008, 3);
			}
		}

		ribbons(k, 0, 1.0, 0, 5, 0.1);
	}

	static void ribbons(Kit k, double x, double y, double z, int n, double r) {
		k.both(true);

		for (int i = 0; i < n; i++) {
			int c = (int) (4 * Noise.hash(i, k.v, 1, 905));
			double a = Math.PI * 2 * i / n + Noise.hash(i, k.v, 2, 905);
			double l = 0.5 + 0.5 * Noise.hash(i, k.v, 3, 905);
			double w = 0.055 + 0.02 * Noise.hash(i, k.v, 4, 905);
			double px = x + Math.cos(a) * r;
			double pz = z + Math.sin(a) * r;
			double blow = 0.18 + 0.2 * Noise.hash(i, k.v, 5, 905);
			double sx = -Math.sin(a) * w;
			double sz = Math.cos(a) * w;
			k.mat(UpperTiles.RIBBON, Kit.CLOTHS[(int) (Noise.hash(i, k.v, 6, 905) * Kit.CLOTHS.length)]);
			Vector3f m0 = Kit.p(px + sx + blow * 0.5, y - l * 0.5, pz + sz);
			Vector3f m1 = Kit.p(px - sx + blow * 0.5, y - l * 0.5, pz - sz);
			k.quad(Kit.p(px + sx, y, pz + sz), m0, m1, Kit.p(px - sx, y, pz - sz), c * 0.25 + 0.03, 0, c * 0.25 + 0.2, 0.5);
			k.quad(m0, Kit.p(px + sx + blow, y - l, pz + sz * 1.4), Kit.p(px - sx + blow, y - l, pz - sz * 1.4), m1, c * 0.25 + 0.03, 0.5, c * 0.25 + 0.2, 1);
		}

		k.both(false);
	}

	// --- Outdoors ------------------------------------------------------------------------------------------

	/** The anchor before the House of Names: 5.4 high, upright in its stones, ribbons on its ring. */
	private static void anchorGreat(Kit k) {
		k.mat(CommonTiles.RUST, 0xFFD8C8BC).beam(0, 0.4, 0, 0, 4.9, 0, 0.42, 0.34);
		k.beam(-0.02, 1.0, 0, -1.5, 1.75, 0, 0.36, 0.42).beam(0.02, 1.0, 0, 1.5, 1.75, 0, 0.36, 0.42).beam(-1.45, 1.7, 0, -2.0, 2.65, 0, 0.32, 0.34).beam(1.45, 1.7, 0, 2.0, 2.65, 0, 0.32, 0.34);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * 1.62, 2.1, 0, s * 2.1, 2.85, 0, 0.7, 0.12).beam(s * 1.9, 2.5, 0, s * 2.3, 2.45, 0, 0.5, 0.1);
		}

		k.mat(UpperTiles.RIB, 0xFFD8CCB8).beam(0, 4.35, -1.45, 0, 4.35, 1.45, 0.34, 0.34);
		k.mat(CommonTiles.IRON).beam(0, 4.35, -0.9, 0, 4.35, -0.78, 0.4, 0.4).beam(0, 4.35, 0.78, 0, 4.35, 0.9, 0.4, 0.4).hoop(0, 5.25, 0, 0.42, 0.07, 12, 5, 2);
		k.mat(CommonTiles.RUST).tube(0.075, 5, false, 0.4, 5.2, 0.05, 0.75, 4.2, 0.35, 0.55, 3.0, 0.5, 0.95, 1.9, 0.55, 1.2, 0.8, 0.8, 1.6, 0.35, 1.0, 1.9, 0.12, 0.6);
		k.mat(CommonTiles.ROCK_SALT);

		for (int i = 0; i < 9; i++) {
			double a = i * 0.7;
			k.rock(Math.cos(a) * 0.85, 0, Math.sin(a) * 0.55, 0.36 + 0.12 * k.r(i), 0.42 + 0.3 * k.r(i + 10), 0.32, i + 3, true);
		}

		k.mat(HarbourTiles.BARNACLES).both(true).onSouth(-0.2, 1.6, 0.2, 3.0, 0.18, 0, 0, 0.6, 1).both(false);
		ribbons(k, 0, 5.0, 0, 9, 0.3);
		ribbons(k, 0, 4.3, 1.2, 4, 0.12);
		ribbons(k, 0, 4.3, -1.2, 5, 0.12);
	}

	/** A frame hung with tubes, shells and glass that ring in the wind. */
	private static void windBells(Kit k) {
		k.mat(CommonTiles.WOOD_GREY).box(-1.13, 0, -0.08, -0.97, 2.95, 0.08).box(0.97, 0, -0.08, 1.13, 2.95, 0.08).beam(-1.4, 2.82, 0, 1.4, 2.82, 0, 0.16, 0.14);
		k.mat(CommonTiles.WOOD_BROWN).beam(-1.0, 2.3, 0, 1.0, 2.3, 0, 0.07, 0.07);

		for (int i = 0; i < 13; i++) {
			double x = -0.86 + i * 0.143;
			double y = i % 2 == 0 ? 2.76 : 2.27;
			double l = 0.35 + 0.6 * k.r(i);
			double z = 0.03 * (i % 3 - 1);
			k.mat(CommonTiles.ROPE).bar(x, y, z, x, y - 0.3, z, 0.008, 0.008, 3);

			switch ((i + k.v) % 4) {
				case 0, 1 -> k.mat(HarbourTiles.BRONZE, Kit.shade(0xFFFFF0D8, 0.8 + 0.4 * k.r(30 + i))).bar(x, y - 0.3 - l, z, x, y - 0.3, z, 0.026, 0.026, 6);
				case 2 -> k.mat(CommonTiles.SHELL).ball(x, y - 0.37, z, 0.07, 0.085, 0.04, 6, 4, -90, 90).ball(x + 0.01, y - 0.55, z, 0.05, 0.06, 0.03, 6, 4, -90, 90);
				default -> k.glass(UpperTiles.GLASS_GREEN, k.pick(50 + i, 0xFF9ED8C4, 0xFFE8B070, 0xFF90B8D8, 0xFFFFFFFF), 200).ball(x, y - 0.4, z, 0.075, 7, 4).lit();
			}
		}

		ribbons(k, -1.05, 2.9, 0, 2, 0.1);
		ribbons(k, 1.05, 2.9, 0, 3, 0.1);
		k.mat(CommonTiles.ROCK).rock(-1.05, 0, 0.12, 0.24, 0.2, 0.22, 3, true).rock(1.05, 0, -0.1, 0.25, 0.22, 0.2, 7, true);
	}

	/** Two swings in a frame made of oars and a yard. */
	private static void swing(Kit k) {
		k.mat(CommonTiles.WOOD_GREY);

		for (int s = -1; s <= 1; s += 2) {
			k.bar(s * 1.24, 0, -0.62, s * 1.2, 2.65, 0, 0.06, 0.055, 6).bar(s * 1.24, 0, 0.62, s * 1.2, 2.65, 0, 0.06, 0.055, 6);
		}

		k.bar(-1.5, 2.62, 0, 1.5, 2.62, 0, 0.07, 0.06, 7);

		for (int i = 0; i < 2; i++) {
			double x = i == 0 ? -0.52 : 0.52;
			double z = i == 0 ? 0.12 : -0.05;
			k.mat(CommonTiles.ROPE).bar(x - 0.22, 0.5, z, x - 0.2, 2.6, 0, 0.016, 0.016, 4).bar(x + 0.22, 0.5, z, x + 0.2, 2.6, 0, 0.016, 0.016, 4);
			k.mat(i == 0 ? CommonTiles.WOOD_PAINTED : CommonTiles.BOARD_GREY, i == 0 ? Kit.RED : 0xFFFFFFFF).box(x - 0.27, 0.46, z - 0.11, x + 0.27, 0.5, z + 0.11);
		}

		k.spot(CommonTiles.DIRT, 0xFFC8B8A0, -0.52, 0.012, 0.1, 0.9).spot(CommonTiles.DIRT, 0xFFC8B8A0, 0.52, 0.013, 0.0, 0.9);
	}

	// --- The school ----------------------------------------------------------------------------------------

	/** A small desk with its bench for two children; they look to +z. */
	private static void schoolDesk(Kit k) {
		int paint = k.pick(1, Kit.TEAL, Kit.OCHRE, Kit.SALT, Kit.RED);
		k.mat(CommonTiles.WOOD_BROWN).at(0, 0.58, 0.12, 0, 9, 0).box(-0.6, 0, -0.22, 0.6, 0.035, 0.22).end();
		k.mat(CommonTiles.WOOD_PAINTED, paint).box(-0.55, 0.4, -0.05, 0.55, 0.54, 0.31).box(-0.58, 0, -0.5, -0.52, 0.56, 0.3, Kit.EAST | Kit.WEST | Kit.UP).box(0.52, 0, -0.5, 0.58, 0.56, 0.3, Kit.EAST | Kit.WEST | Kit.UP);
		k.box(-0.58, 0.0, 0.26, -0.52, 0.56, 0.3).box(0.52, 0, 0.26, 0.58, 0.56, 0.3).box(-0.58, 0, -0.54, -0.52, 0.34, -0.48).box(0.52, 0, -0.54, 0.58, 0.34, -0.48);
		k.mat(CommonTiles.WOOD_BROWN).box(-0.6, 0.32, -0.56, 0.6, 0.36, -0.28);

		// A slate, a pencil, an apple of the sea, or a carved name.
		if (k.r(2) < 0.7) {
			k.mat(UpperTiles.SLATE).at(-0.3, 0.62, 0.1, 8, 9, 0).onTop(-0.13, -0.1, 0.13, 0.1, 0.012, 0, 0, 1, 1).end();
		}

		if (k.r(3) < 0.5) {
			k.mat(HomeTiles.BOOK_COVER, k.pick(4, 0xFFB9654A, 0xFF7FA39B)).at(0.28, 0.61, 0.08, -12, 9, 0).box(-0.09, 0.005, -0.12, 0.09, 0.04, 0.12).end();
		} else {
			k.mat(CommonTiles.SHELL).ball(0.3, 0.65, 0.1, 0.05, 6, 4);
		}

		if (k.r(5) < 0.3) {
			k.mat(UpperTiles.BIRD, 0xFF4A3626).at(0.02, 0.622, 0.1, 20, 9, 0).onTop(-0.07, -0.07, 0.07, 0.07, 0.006, 0, 0, 1, 1).end();
		}
	}

	/** The teacher's board on its frame, 2.2 wide; writing to +z. */
	private static void slateBoard(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN);

		for (int s = -1; s <= 1; s += 2) {
			k.box(s * 1.08 - 0.04, 0, -0.05, s * 1.08 + 0.04, 1.95, 0.05).box(s * 1.08 - 0.04, 0, -0.35, s * 1.08 + 0.04, 0.06, 0.35);
		}

		k.at(0, 1.25, 0, 0, -5, 0);
		k.box(-1.05, -0.6, -0.03, 1.05, 0.62, 0.0).box(-1.05, 0.56, 0, 1.05, 0.62, 0.04).box(-1.05, -0.62, 0, 1.05, -0.56, 0.1);
		k.mat(UpperTiles.SLATE).onSouth(-1.04, -0.56, 0.0, 0.56, 0.012, 0, 0, 1, 1).onSouth(0.0, -0.56, 1.04, 0.56, 0.012, 1, 0, 0, 1);
		k.mat(CommonTiles.PAINT, 0xFFF4F0E4).box(0.3, -0.555, 0.04, 0.42, -0.53, 0.06).box(0.5, -0.555, 0.05, 0.56, -0.53, 0.07);
		k.mat(HomeTiles.CUSHION, 0xFFC8B8A8).box(-0.6, -0.555, 0.02, -0.4, -0.49, 0.09);
		k.end();
	}

	/** A globe of the planet as it was, with its sea; on a stand, 1.3 high. */
	private static void globe(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN).lathe(8, 0.32, 0, 0.32, 0.05, 0.1, 0.1, 0.06, 0.3, 0.08, 0.5, 0.05, 0.62);
		k.at(0, 0.98, 0, 0, 0, 22);
		k.mat(HarbourTiles.BRONZE).hoop(0, 0, 0, 0.37, 0.018, 18, 4, 2);
		k.mat(UpperTiles.OLD_SEA);
		k.surface(14, 8, (a, b) -> Kit.p(Math.cos(-a * Math.PI * 2) * Math.sin(b * Math.PI) * 0.32, Math.cos(b * Math.PI) * 0.32, Math.sin(-a * Math.PI * 2) * Math.sin(b * Math.PI) * 0.32), null, 0, 0, 2, 1);
		k.mat(HarbourTiles.BRONZE).post(0, 0, -0.42, 0.42, 0.016, 0.016, 4);
		k.end();
	}

	// --- The hall --------------------------------------------------------------------------------------------

	/** The tide clock, 2.6 across, flat on a wall: the foot is the cell before the wall at its lower edge. */
	private static void tideClock(Kit k) {
		k.at(0, 1.35, -0.5);
		k.mat(CommonTiles.WOOD_BROWN).at(0, 0, 0, 0, 90, 0).lathe(20, 1.4, 0, 1.42, 0.12, 1.28, 0.16).end();
		k.mat(UpperTiles.TIDE_CLOCK);
		int n = 16;

		for (int i = 0; i < n; i += 2) {
			double[] a = {Math.PI * 2 * i / n, Math.PI * 2 * (i + 1) / n, Math.PI * 2 * (i + 2) / n};
			Vector3f[] p = new Vector3f[3];
			float[] uv = new float[8];
			uv[0] = uv[1] = 0.5F;

			for (int j = 0; j < 3; j++) {
				p[j] = Kit.p(Math.cos(a[j]) * 1.3, Math.sin(a[j]) * 1.3, 0.13);
				uv[2 + j * 2] = (float) (0.5 + 0.5 * Math.cos(a[j]));
				uv[3 + j * 2] = (float) (0.5 - 0.5 * Math.sin(a[j]));
			}

			k.b.quad(Kit.p(0, 0, 0.13), p[0], p[1], p[2], uv);
		}

		k.end();
	}

	/** The town's banner, 1.5 wide and 3 long: from y + 1 down to y - 2, on a wall. */
	private static void crest(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN).bar(-0.86, 0.96, -0.36, 0.86, 0.96, -0.36, 0.035, 0.035, 6);
		k.mat(CommonTiles.PAINT, 0xFFC9A458).ball(-0.88, 0.96, -0.36, 0.06, 6, 4).ball(0.88, 0.96, -0.36, 0.06, 6, 4);
		k.mat(UpperTiles.CREST).both(true);
		k.surface(4, 3, (a, b) -> Kit.p(-0.74 + 1.48 * a, 0.95 - 1.5 * b, -0.37 + 0.05 * Math.sin(a * 9 + b * 2)), null, 0, 0, 1, 1);
		k.mat(CommonTiles.CANVAS, 0xFF7FA08F);
		k.surface(4, 3, (a, b) -> Kit.p(-0.74 + 1.48 * a, -0.55 - (1.45 - 0.35 * Math.abs(2 * a - 1)) * b, -0.37 + 0.05 * Math.sin(a * 9 + 2 + b * 2)));
		k.both(false);
		k.mat(CommonTiles.PAINT, 0xFFD8B061);

		for (int i = 0; i <= 4; i++) {
			double a = i / 4.0;
			k.ball(-0.74 + 1.48 * a, -2.03 + 0.35 * Math.abs(2 * a - 1), -0.36, 0.045, 5, 3);
		}
	}

	/** An armchair under a dust sheet. */
	private static void coveredChair(Kit k) {
		k.mat(CommonTiles.CANVAS, 0xFFF2EDE2);
		double t = 0.08 * k.r(1);
		sheet(k, new double[][] {{-0.42, 0.42, 0.62}, {-0.34, 0.34, 0.7}}, 0.5, 1.02 + t, 0.42);
	}

	/** Something long under a sheet, a sofa or a sideboard, 2.2 wide. */
	private static void coveredBig(Kit k) {
		k.mat(CommonTiles.CANVAS, 0xFFEEE8DC);
		boolean sofa = k.kind(2) == 0;
		sheet(k, new double[][] {{-1.05, 1.05, sofa ? 0.62 : 0.95}, {-0.95, 0.95, 0.7}}, sofa ? 0.48 : 1.1, sofa ? 1.0 : 1.18, 0.46);

		if (!sofa) {
			k.mat(CommonTiles.CANVAS, 0xFFE2DACA).box(-0.4, 1.1, -0.2, 0.0, 1.5, 0.15);
			k.mat(HomeTiles.BOOK_COVER, 0xFF9A7A6A).box(0.4, 1.15, -0.1, 0.62, 1.2, 0.2);
		}
	}

	/** A cloth over a seat (low in front, high at the back). */
	private static void sheet(Kit k, double[][] w, double seat, double back, double deep) {
		double x = w[0][1];
		int n = 6;
		k.both(true);
		// Over the back, the seat, down to the ground: one long surface with folds at its foot.
		double[][] line = {{0.02, -deep - 0.02}, {back - 0.1, -deep}, {back, -deep + 0.08}, {back - 0.02, -deep + 0.24}, {seat + 0.06, -deep + 0.34}, {seat, 0.1}, {seat - 0.02, deep - 0.06}, {seat - 0.1, deep}, {0.02, deep + 0.06}};
		k.surface(n, line.length - 1, (a, b) -> {
			int j = Math.round(b * (line.length - 1));
			int i = Math.round(a * n);
			boolean foot = j == 0 || j == line.length - 1;
			double z = line[j][1] + (foot ? (i % 2 == 0 ? 0.05 : -0.03) : 0);
			return Kit.p(x * (2 * a - 1), line[j][0] + (foot ? 0 : 0.015 * (i % 2)), z);
		});

		for (int s = -1; s <= 1; s += 2) {
			double g = s;

			for (int j = 0; j + 1 < line.length; j++) {
				double[] p = line[j];
				double[] q = line[j + 1];

				if (p[0] < 0.1 && q[0] < 0.1) {
					continue;
				}

				k.quad(Kit.p(g * x, Math.max(p[0], 0.02), p[1]), Kit.p(g * (x + flare(j)), 0.02, p[1] + (j == 0 ? 0.05 : 0)), Kit.p(g * (x + flare(j + 1)), 0.02, q[1] + (j + 2 == line.length ? 0.05 : 0)), Kit.p(g * x, Math.max(q[0], 0.02), q[1]), 0, 0, 0.4, 0.9);
			}
		}

		k.both(false);
	}

	private static double flare(int j) {
		return j >= 3 && j <= 5 && j % 2 == 1 ? 0.06 : 0.0;
	}

	/** A brass telescope on three legs, 1.6 high; it looks to +z, a little down. */
	private static void telescope(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN);

		for (int i = 0; i < 3; i++) {
			double a = Math.PI * 2 * i / 3 + 0.5;
			k.bar(0, 1.25, 0, Math.cos(a) * 0.42, 0, Math.sin(a) * 0.42, 0.028, 0.022, 5);
		}

		k.mat(HarbourTiles.BRONZE).ball(0, 1.28, 0, 0.07, 6, 4);
		k.at(0, 1.4, 0, 0, 8, 0);
		k.bar(0, 0, -0.55, 0, 0, 0.1, 0.055, 0.06, 9).bar(0, 0, 0.1, 0, 0, 0.75, 0.075, 0.08, 9).bar(0, 0, 0.72, 0, 0, 0.8, 0.095, 0.095, 9).bar(0, 0, -0.66, 0, 0, -0.54, 0.035, 0.035, 7);
		k.mat(CommonTiles.LEATHER).bar(0, 0, 0.18, 0, 0, 0.6, 0.084, 0.086, 9);
		k.mat(HarbourTiles.GLASS_PORT).at(0, 0, 0.802, 0, 90, 0).disc(0, 0, 0, 0.08, 8, true).end();
		k.end();
	}

	/** What stands on a well: two posts, a roller with rope and crank, a bucket, a small roof. */
	private static void wellGear(Kit k) {
		k.mat(CommonTiles.WOOD_GREY).box(-1.08, 0, -0.1, -0.92, 2.1, 0.1).box(0.92, 0, -0.1, 1.08, 2.1, 0.1);
		k.mat(CommonTiles.WOOD_BROWN).bar(-0.95, 1.15, 0, 0.95, 1.15, 0, 0.11, 0.11, 9);
		k.mat(CommonTiles.ROPE_COIL, 0xFFE8DCC0).bar(-0.35, 1.15, 0, 0.35, 1.15, 0, 0.145, 0.145, 9);
		k.mat(CommonTiles.IRON).bar(1.08, 1.15, 0, 1.3, 1.15, 0, 0.025, 0.025, 5).bar(1.3, 1.15, 0, 1.3, 0.85, 0.12, 0.025, 0.025, 5).bar(1.3, 0.85, 0.12, 1.5, 0.85, 0.12, 0.03, 0.03, 5);
		k.mat(CommonTiles.ROPE).bar(0.05, 1.1, 0.13, 0.05, 0.35, 0.13, 0.016, 0.016, 4);
		k.mat(CommonTiles.STAVES).at(0.05, -0.05, 0.13).staves(9, 0.13, 0, 0.17, 0.32).end();
		k.mat(CommonTiles.IRON).at(0.05, -0.05, 0.13).lathe(9, 0.166, 0.22, 0.172, 0.26).bow(-0.165, 0.3, 0, 0.165, 0.3, 0, 0, 0.14, 0, 0.01, 6, 3).end();
		k.mat(UpperTiles.HULL_TAR, 0xFFF0E0C8);

		for (int s = -1; s <= 1; s += 2) {
			for (int i = 0; i < 3; i++) {
				double y0 = 2.62 - i * 0.24;
				double z0 = i * 0.27;
				k.b.colour(Kit.shade(0xFFE8DCC8, 0.86 + 0.24 * k.r(i + s * 3 + 9)));
				k.beam(-1.32, y0 - 0.12, s * (z0 + 0.15), 1.32, y0 - 0.12, s * (z0 + 0.15), 0.3, 0.05);
			}
		}

		k.mat(CommonTiles.WOOD_GREY).box(-1.06, 2.0, -0.05, -0.94, 2.56, 0.05).box(0.94, 2.0, -0.05, 1.06, 2.56, 0.05).beam(-1.0, 2.05, -0.62, -1.0, 2.6, 0, 0.08, 0.08).beam(-1.0, 2.05, 0.62, -1.0, 2.6, 0, 0.08, 0.08).beam(1.0, 2.05, -0.62, 1.0, 2.6, 0, 0.08, 0.08).beam(1.0, 2.05, 0.62, 1.0, 2.6, 0,
				0.08, 0.08);
	}

	/** Signs scratched into walls: v % 3: 0 a small bird, 1 the ring of seven, 2 a lamp and two strokes. */
	private static void scratch(Kit k) {
		switch (k.kind(3)) {
			case 0 -> k.mat(UpperTiles.BIRD, 0xFF3C3430).onSouth(-0.14, 0, 0.14, 0.28, -0.488, 0, 0, 1, 1);
			case 1 -> k.mat(UpperTiles.STAR_SEVEN).onSouth(-0.4, 0, 0.4, 0.8, -0.488, 0, 0, 1, 1);
			default -> {
				k.mat(CommonTiles.PAINT, 0xFF4A403A);
				k.box(-0.12, 0.1, -0.5, -0.1, 0.4, -0.488).box(0.1, 0.1, -0.5, 0.12, 0.4, -0.488).box(-0.12, 0.38, -0.5, 0.12, 0.4, -0.488).box(-0.12, 0.1, -0.5, 0.12, 0.12, -0.488).box(-0.02, 0.2, -0.5, 0.02, 0.3, -0.488);
				k.box(0.24, 0.1, -0.5, 0.26, 0.42, -0.488).box(0.32, 0.12, -0.5, 0.34, 0.4, -0.488);
			}
		}
	}

	/** Sea glass in a wooden frame, 2 wide and 2 high, to stand in the opening of a wall (in the middle of its cell). */
	private static void glassPanel(Kit k) {
		k.mat(CommonTiles.WOOD_GREY).box(-1.0, 0, -0.08, 1.0, 0.09, 0.08).box(-1.0, 1.91, -0.08, 1.0, 2.0, 0.08).box(-1.0, 0.09, -0.08, -0.91, 1.91, 0.08).box(0.91, 0.09, -0.08, 1.0, 1.91, 0.08).box(-0.04, 0.09, -0.05, 0.04,
				1.91, 0.05);
		k.glass(UpperTiles.SEA_GLASS, Kit.shade(0xFFFFFFFF, 1.0), 226).both(true);

		for (int i = 0; i < 4; i++) {
			double x0 = i % 2 == 0 ? -0.91 : 0.04;
			double y0 = i < 2 ? 0.09 : 1.0;
			boolean flip = (k.v >> i & 1) == 1;
			k.onSouth(x0, y0, x0 + 0.87, y0 + 0.91, 0, flip ? 1 : 0, 0, flip ? 0 : 1, 1);
		}

		k.both(false).lit();
	}
}
