package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: what grows, lies and was left behind outdoors: plants, stones, bones, shells, wood, camps. */
final class CommonWild {
	private CommonWild() {
	}

	static void init() {
		PropModels.add("tuft", Kit.of(CommonWild::tuft));
		PropModels.add("tuft_flower", Kit.of(CommonWild::tuftFlower));
		PropModels.add("shrub_dry", Kit.of(CommonWild::shrub));
		PropModels.add("vines_wall", Kit.of(CommonWild::vinesWall));
		PropModels.add("vines_hung", Kit.of(CommonWild::vinesHung));
		PropModels.add("kelp_pot", Kit.of(CommonWild::kelpPot));
		PropModels.add("planter", Kit.of(CommonWild::planter));
		PropModels.add("lichen", Kit.of(CommonWild::lichen));
		PropModels.add("rock_small", Kit.of(CommonWild::rockSmall));
		PropModels.add("rock_cluster", Kit.of(CommonWild::rockCluster));
		PropModels.add("rock_big", Kit.of(CommonWild::rockBig));
		PropModels.add("rubble", Kit.of(k -> rubble(k, 0.8, 0.35, 9)));
		PropModels.add("rubble_big", Kit.of(k -> rubble(k, 1.8, 0.95, 18)));
		PropModels.add("salt_heap", Kit.of(CommonWild::saltHeap));
		PropModels.add("driftwood", Kit.of(CommonWild::driftwood));
		PropModels.add("driftwood_big", Kit.of(CommonWild::driftwoodBig));
		PropModels.add("bones", Kit.of(CommonWild::bones));
		PropModels.add("bone_rib", Kit.of(CommonWild::boneRib));
		PropModels.add("skull", Kit.of(CommonWild::skull));
		PropModels.add("shells", Kit.of(CommonWild::shells));
		PropModels.add("shell_big", Kit.of(CommonWild::shellBig));
		PropModels.add("campfire", Kit.of(k -> campfire(k, true)));
		PropModels.add("campfire_off", Kit.of(k -> campfire(k, false)));
		PropModels.add("tent", Kit.of(CommonWild::tent));
		PropModels.add("bedroll", Kit.of(CommonWild::bedroll));
		PropModels.add("cairn", Kit.of(k -> cairn(k, 0)));
		PropModels.add("cairn_lamp", Kit.of(k -> cairn(k, 1)));
		PropModels.add("cairn_lamp_off", Kit.of(k -> cairn(k, 2)));
	}

	// --- Plants ----------------------------------------------------------------------------------------

	private static void tuft(Kit k) {
		int n = 1 + k.kind(3);

		for (int i = 0; i < n; i++) {
			int c = k.pick(i, 0xFFFFFFFF, 0xFFE8E0C8, 0xFFF0D8A8);
			double s = k.r(i + 10, 0.55, 0.95);
			k.cross(CommonTiles.TUFT, c, i == 0 ? 0 : k.r(i + 20, -0.35, 0.35), 0, i == 0 ? 0 : k.r(i + 30, -0.35, 0.35), s, s * k.r(i + 40, 0.7, 1.1), 3, k.r(i + 50, 0, 60));
		}
	}

	private static void tuftFlower(Kit k) {
		int n = 2 + k.kind(2);

		for (int i = 0; i < n; i++) {
			double s = k.r(i + 10, 0.45, 0.75);
			k.cross(i == n - 1 && n == 3 ? CommonTiles.TUFT : CommonTiles.TUFT_GREEN, 0xFFFFFFFF, k.r(i + 20, -0.3, 0.3), 0, k.r(i + 30, -0.3, 0.3), s, s * k.r(i + 40, 0.8, 1.1), 3,
					k.r(i + 50, 0, 60));
		}
	}

	private static void shrub(Kit k) {
		double s = new double[] {0.9, 1.35, 0.7}[k.kind(3)];
		k.cross(CommonTiles.SHRUB, k.pick(1, 0xFFFFFFFF, 0xFFE0D8D0, 0xFFF4DCC0), 0, -0.02, 0, s, s * 0.85, 4, k.r(2, 0, 45));
		k.cross(CommonTiles.TUFT, 0xFFE0D8C0, k.r(3, -0.2, 0.2), 0, k.r(4, -0.2, 0.2), s * 0.7, s * 0.3, 2, 30);
	}

	/** Creepers on a wall, 1 wide and down from 1 above the origin, 1.6 to 2.8 long. */
	private static void vinesWall(Kit k) {
		double l = k.r(1, 1.6, 2.8);
		int c = k.pick(2, 0xFFFFFFFF, 0xFFE8E0B8, 0xFFD8E8D0);
		k.mat(CommonTiles.VINE, c).both(true);

		for (int i = 0; i < 3; i++) {
			double w = 0.62 + 0.3 * k.r(i + 5);
			double x = (i - 1) * 0.24 + k.r(i + 10, -0.08, 0.08);
			double len = l * (i == 1 ? 1.0 : k.r(i + 15, 0.55, 0.9));
			double z = -0.485 + i * 0.035;
			k.surface(2, 3, (a, b) -> Kit.p(x + (a - 0.5) * w, 1.02 - b * len, z + 0.06 * Math.sin(b * 5 + a * 4) * b + (a == 0.5F ? 0.05 : 0)));
		}

		k.both(false);
	}

	/** Creepers from a ceiling or an eave (origin: the cell under it). */
	private static void vinesHung(Kit k) {
		k.mat(CommonTiles.VINE, k.pick(2, 0xFFFFFFFF, 0xFFE8E0B8, 0xFFD8E8D0)).both(true);

		for (int i = 0; i < 4; i++) {
			double len = k.r(i, 0.8, 1.9);
			double x = k.r(i + 10, -0.25, 0.25);
			double z = k.r(i + 20, -0.25, 0.25);
			double w = k.r(i + 30, 0.4, 0.7);
			k.at(x, 1.0, z, i * 47);
			k.surface(1, 3, (a, b) -> Kit.p((a - 0.5) * w * (1 - 0.3 * b), -b * len, 0.08 * Math.sin(b * 4)));
			k.end();
		}

		k.both(false);
		// The stems they all grow from, along whatever is above.
		k.mat(CommonTiles.WOOD_BROWN, 0xFFB8C090).bar(-0.42, 0.985, -0.3, 0.42, 0.985, 0.3, 0.02, 0.016, 4).bar(-0.3, 0.985, 0.36, 0.3, 0.985, -0.36, 0.016, 0.014, 4);
	}

	static void pot(Kit k, double r, double h, int colour) {
		k.mat(CommonTiles.LEATHER, colour).lathe(10, r * 0.68, 0, r * 0.78, h * 0.1, r * 0.98, h * 0.7, r * 0.94, h * 0.8, r * 1.08, h * 0.84, r * 1.08, h, r * 0.92, h, r * 0.86, h * 0.82);
	}

	private static void kelpPot(Kit k) {
		int kind = k.kind(3);
		double r = kind == 1 ? 0.3 : 0.24;
		double h = kind == 1 ? 0.36 : kind == 2 ? 0.5 : 0.32;
		pot(k, r, h, k.pick(1, 0xFFE0906C, 0xFF9CC0B8, 0xFFE8DCC0, 0xFF8090A8));

		if (k.r(2) < 0.6) {
			k.mat(CommonTiles.STENCIL, 0xFFF4ECDC).quarter(1, -0.12, h * 0.25, 0.12, h * 0.62, r * 0.95 + 0.015);
		}

		k.mat(CommonTiles.RUBBLE, 0xFF90806C).disc(0, h * 0.86, 0, r * 0.9, 10, true);
		k.cross(CommonTiles.KELP, 0xFFFFFFFF, 0, h * 0.84, 0, r * 2.6, kind == 2 ? 0.75 : 0.95, 3, k.r(3, 0, 60));
		k.cross(CommonTiles.KELP, 0xFFE8F0C0, 0.03, h * 0.84, 0.04, r * 2.0, 0.6, 2, k.r(4, 0, 60));
	}

	/** A long box of boards with herbs, sea lavender or young kelp. */
	private static void planter(Kit k) {
		int kind = k.kind(3);
		k.mat(CommonTiles.WOOD_GREY).box(-0.62, 0.04, -0.2, 0.62, 0.34, 0.2, Kit.SIDES, 0);
		k.mat(CommonTiles.BOARD_GREY).board(-0.66, 0.3, -0.24, 0.66, 0.37, -0.18).board(-0.66, 0.3, 0.18, 0.66, 0.37, 0.24).board(-0.68, 0, -0.23, -0.6, 0.34, 0.23).board(0.6, 0, -0.23, 0.68, 0.34, 0.23);
		k.mat(CommonTiles.RUBBLE, 0xFF7C6C58).box(-0.6, 0.0, -0.18, 0.6, 0.3, 0.18, Kit.UP);

		for (int i = 0; i < 5; i++) {
			double x = -0.48 + i * 0.24 + k.r(i, -0.04, 0.04);
			int tile = kind == 0 ? CommonTiles.TUFT_GREEN : kind == 1 ? CommonTiles.KELP : i % 2 == 0 ? CommonTiles.TUFT_GREEN : CommonTiles.TUFT;
			k.cross(tile, 0xFFFFFFFF, x, 0.29, k.r(i + 10, -0.05, 0.05), 0.42, k.r(i + 20, 0.3, 0.55), 2, k.r(i + 30, 0, 90));
		}
	}

	/** Lichen and small growth on the ground, flat. */
	private static void lichen(Kit k) {
		for (int i = 0; i < 3; i++) {
			k.spot(CommonTiles.LICHEN, k.pick(i, 0xFFFFFFFF, 0xFFE0F0D0, 0xFFF4DCC0), k.r(i + 5, -0.4, 0.4), 0.012 + i * 0.004, k.r(i + 10, -0.4, 0.4), k.r(i + 15, 0.6, 1.2));
		}

		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, k.r(20, -0.3, 0.3), 0, k.r(21, -0.3, 0.3), 0.4, 0.22, 2, 10);
	}

	// --- Stones ------------------------------------------------------------------------------------------

	private static int stone(Kit k) {
		return k.kind(2) == 0 ? CommonTiles.ROCK : CommonTiles.ROCK_SALT;
	}

	private static void rockSmall(Kit k) {
		k.mat(stone(k));
		k.rock(0, 0, 0, k.r(1, 0.3, 0.42), k.r(2, 0.24, 0.36), k.r(3, 0.26, 0.4), k.v, true);
		k.rock(k.r(4, 0.3, 0.42), 0, k.r(5, -0.2, 0.2), 0.16, 0.13, 0.15, k.v + 1, true).rock(-0.32, 0, k.r(6, -0.3, 0.3), 0.11, 0.09, 0.12, k.v + 2, true);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.1, 0, 0.36, 0.45, 0.3, 2, k.r(8, 0, 90));
	}

	private static void rockCluster(Kit k) {
		int tile = stone(k);

		for (int i = 0; i < 6; i++) {
			double a = i * 1.15 + k.r(1);
			double d = i == 0 ? 0 : 0.55 + 0.3 * k.r(i + 5);
			double s = i == 0 ? 0.75 : k.r(i + 10, 0.28, 0.5);
			k.mat(tile, Kit.shade(0xFFFFFFFF, 0.9 + 0.1 * k.r(i + 60)));
			k.at(Math.cos(a) * d, 0, Math.sin(a) * d, 0, k.r(i + 40, -10, 10), k.r(i + 50, -10, 10)).rock(0, -0.04, 0, s * k.r(i + 20, 0.8, 1.2), s * k.r(i + 30, 0.8, 1.3), s, k.v + i, true).end();
		}

		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.5, 0, 0.6, 0.7, 0.5, 3, 15);
		k.cross(CommonTiles.TUFT_GREEN, 0xFFFFFFFF, -0.6, 0, 0.45, 0.5, 0.4, 2, 50);
		k.spot(CommonTiles.LICHEN, 0xFFFFFFFF, -0.3, 0.012, 0.75, 1.0);
	}

	private static void rockBig(Kit k) {
		int tile = stone(k);
		k.mat(tile).at(0, -0.1, 0, 0, k.r(1, -6, 6), k.r(2, -9, 9)).rock(0, 0, 0, 1.25, 1.35, 1.05, k.v, true).end();
		k.mat(tile, 0xFFE8E4DC).at(0.95, -0.08, 0.35, 0, 0, -14).rock(0, 0, 0, 0.7, 0.8, 0.6, k.v + 3, true).end();
		k.at(-0.85, -0.05, 0.55, 0, 10, 12).rock(0, 0, 0, 0.55, 0.45, 0.5, k.v + 5, true).end();
		k.rock(0.3, -0.03, 1.15, 0.35, 0.3, 0.3, k.v + 7, true);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, -0.2, 0, 1.15, 0.9, 0.6, 3, 15).cross(CommonTiles.TUFT_GREEN, 0xFFFFFFFF, 1.3, 0, 0.9, 0.6, 0.45, 2, 50);
		k.spot(CommonTiles.LICHEN, 0xFFFFFFFF, 0.8, 0.012, 1.2, 1.3);
	}

	/** Fallen masonry, boards and beams in it. */
	private static void rubble(Kit k, double r, double h, int parts) {
		k.mat(CommonTiles.RUBBLE).heap(0, 0, 0, r, h, r * 0.8, k.v, 0.5);

		for (int i = 0; i < parts; i++) {
			double a = i * 2.4 + k.r(1) * 6;
			double t = Math.sqrt((i + 0.6) / parts) * 1.08;
			double x = Math.cos(a) * r * t;
			double z = Math.sin(a) * r * 0.82 * t;
			double y = Math.max(0, h * Math.cos(Math.min(1.0, t) * Math.PI / 2) * 0.9 - 0.03);

			if (y < 0.2 && !k.grounded(x, z)) {
				continue;
			}

			// (At the rim they lie on the ground, whatever it does.)
			y = y < 0.2 ? Math.min(y, k.low(x, z, 0.15)) : y;
			double s = k.r(i + 10, 0.1, 0.2) * (r > 1 ? 1.4 : 1.0);

			if (i % 3 == 0) {
				k.mat(CommonTiles.PAINT, k.pick(i + 100, 0xFFC8AC84, 0xFF8C6A54, 0xFFB8A890)).at(x, y, z, k.r(i + 20, 0, 360), k.r(i + 30, -30, 30), k.r(i + 40, -30, 30))
						.bev(-s, 0, -s * 0.6, s, s * 0.8, s * 0.6, 0.02, Kit.ALL).end();
			} else {
				k.mat(CommonTiles.ROCK, k.pick(i + 100, 0xFFFFFFFF, 0xFFE0D8D0)).rock(x, y, z, s * 1.1, s, s, k.v + i, true);
			}
		}

		int beams = r > 1 ? 4 : 2;

		for (int i = 0; i < beams; i++) {
			k.mat(i % 2 == 0 ? CommonTiles.BOARD_GREY : CommonTiles.BOARD_BROWN).at(k.r(i + 70, -0.4, 0.4) * r, h * 0.45, k.r(i + 80, -0.4, 0.4) * r, k.r(i + 90, 0, 360), k.r(i + 95, -28, -8), 0);
			k.box(-0.05, 0, -r * 0.7, 0.05, 0.07, r * 0.7).end();
		}

		k.spot(CommonTiles.SALT_CRUST, 0xFFD8D0C4, r * 0.5, 0.012, r * 0.6, r * 1.6);
	}

	/** Salt as it lies when it was poured: a cone with a round top, its foot running out flat. */
	private static void saltCone(Kit k, double x, double z, double r, double top, int seed) {
		double[] rs = {0.0, 0.12, 0.34, 0.6, 0.84, 1.08};
		double[] hs = {1.0, 0.95, 0.68, 0.34, 0.1, 0.0};
		k.surface(16, 5, (a, b) -> {
			int j = Math.round(b * 5);
			double lon = -Math.PI * 2 * a;
			double wave = 1.0 + 0.07 * Math.sin(lon * 2 + seed) + 0.05 * Math.sin(lon * 3 + seed * 2.3) + (j == 5 ? 0.07 * Math.sin(lon * 7 + seed) : 0.02 * Math.sin(lon * 6 + j));
			return Kit.p(x + Math.cos(lon) * rs[j] * r * wave, hs[j] * top + (j == 5 ? 0.004 : 0), z + Math.sin(lon) * rs[j] * r * wave);
		});
	}

	/** Raked salt, by variant with a shovel in it, boarded round, or half carted off. */
	private static void saltHeap(Kit k) {
		int kind = k.kind(3);
		double r = kind == 2 ? 1.5 : 1.05;
		double top = kind == 2 ? 1.1 : 0.85;
		saltCone(k.mat(CommonTiles.GRAIN, 0xFFFFFFFF), 0, 0, r, top, k.v);
		saltCone(k.mat(CommonTiles.GRAIN, 0xFFF6F6F4), r * 0.75, r * 0.45, r * 0.5, top * 0.33, k.v + 3);
		k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, -r * 0.3, 0.012, r * 0.8, r * 1.6).spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, r * 0.8, 0.014, -r * 0.4, r * 1.6);

		if (kind == 0) {
			k.mat(CommonTiles.BOARD_GREY).bar(-0.45, 0.35, 0.3, -0.75, 1.55, 0.5, 0.02, 0.018, 6).box(-0.82, 1.54, 0.485, -0.68, 1.57, 0.515);
			k.mat(CommonTiles.STEEL).at(-0.42, 0.25, 0.28, -30, 0, 14).box(-0.12, -0.12, -0.01, 0.12, 0.2, 0.01).end();
		} else if (kind == 1) {
			k.mat(CommonTiles.BOARD_GREY).board(-1.1, 0, -1.05, 1.1, 0.34, -0.99).board(-1.14, 0, -1.02, -1.08, 0.34, 0.5).board(1.08, 0, -1.02, 1.14, 0.34, 0.5);
			k.box(-1.18, 0, -1.09, -1.08, 0.5, -0.99).box(1.08, 0, -1.09, 1.18, 0.5, -0.99);
		}
	}

	// --- Wood and bones ---------------------------------------------------------------------------------

	private static void driftwood(Kit k) {
		int n = 2 + k.kind(3);

		for (int i = 0; i < n; i++) {
			double l = k.r(i, 0.5, 0.95);
			k.mat(CommonTiles.BOARD_GREY, k.pick(i + 5, 0xFFFFFFFF, 0xFFE8E4DC, 0xFFD8D0C4)).at(k.r(i + 10, -0.25, 0.25), 0.06 + (i == 2 ? 0.1 : 0), k.r(i + 20, -0.25, 0.25), k.r(i + 30, 0, 180));
			k.tube(0.055, 6, false, -l, 0, 0, -l * 0.4, 0.05, 0.06, l * 0.2, 0.02, -0.03, l, 0.07, 0.05);
			k.bar(l * 0.15, 0.03, -0.02, l * 0.5, 0.26, -0.18, 0.03, 0.012, 5).bar(-l * 0.45, 0.05, 0.05, -l * 0.6, 0.18, 0.2, 0.026, 0.01, 5).end();
		}
	}

	/** A bleached trunk with its roots, 4 long; one can sit on it. */
	private static void driftwoodBig(Kit k) {
		int bare = k.kind(2);
		k.mat(CommonTiles.BOARD_GREY, 0xFFF4F0E8).tube(0.24, 9, false, -1.7, 0.3, 0, -1.0, 0.25, 0.08, 0.2, 0.22, 0.04, 1.2, 0.2, -0.12, 2.0, 0.26, -0.2);
		k.mat(CommonTiles.WOOD_END).at(2.0, 0.26, -0.2, -6, 0, -90).disc(0, 0.01, 0, 0.23, 9, true).end();
		k.mat(CommonTiles.BOARD_GREY, 0xFFE8E0D4);

		for (int i = 0; i < 8; i++) {
			double a = i * 0.785 + k.r(1);
			double l = k.r(i + 5, 0.35, 0.75);
			double y = 0.3 + Math.sin(a) * l;
			k.tube(0.05, 5, false, -1.6, 0.3 + Math.sin(a) * 0.14, Math.cos(a) * 0.14, -1.85, 0.3 + Math.sin(a) * l * 0.5, Math.cos(a) * l * 0.55, -2.0 - k.r(i + 20) * 0.25, Math.max(0.05, y), Math.cos(a) * l);
		}

		k.bar(0.4, 0.38, 0.05, 0.75, 0.95, 0.25, 0.07, 0.025, 6).bar(0.6, 0.7, 0.17, 0.5, 1.0, 0.45, 0.03, 0.01, 5).bar(-0.4, 0.36, 0.1, -0.55, 0.62, 0.35, 0.05, 0.02, 5);

		if (bare == 1) {
			k.mat(CommonTiles.NET_TORN, 0xFFC8D8C8).both(true).surface(4, 4, (a, b) -> Kit.p(-0.7 + a * 1.1, 0.49 - Math.pow(Math.abs(b - 0.35) * 1.5, 2) * 0.52, (b - 0.35) * 0.95 + 0.05 * Math.sin(a * 9)))
					.both(false);
		}

		k.spot(CommonTiles.LICHEN, 0xFFFFFFFF, 0.2, 0.012, 0.5, 1.0);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 1.3, 0, 0.25, 0.7, 0.4, 2, 0);
	}

	/** One long bone with its two knuckles along x. */
	static void bone(Kit k, double l, double r) {
		k.mat(CommonTiles.BONE);
		k.at(0, 0, 0, 0, 0, -90).staves(6, 0, -l / 2 - r * 0.5, r * 1.8, -l / 2, r * 1.5, -l / 2 + r * 1.6, r * 0.85, -l / 2 + r * 3.5, r * 0.8, l / 2 - r * 3.5, r * 1.4, l / 2 - r * 1.6, r * 1.8, l / 2, 0,
				l / 2 + r * 0.5).end();
	}

	/** A small animal's remains: a spine, ribs, long bones. */
	private static void bones(Kit k) {
		int kind = k.kind(3);

		if (kind == 0) {
			for (int i = 0; i < 7; i++) {
				double x = -0.55 + i * 0.17;
				double s = Math.sin((i + 1) / 8.0 * Math.PI) * 0.26 + 0.06;
				k.mat(CommonTiles.BONE).at(x, 0.03, 0.02 * Math.sin(i), 0, 0, k.r(i, -8, 8)).box(-0.05, 0, -0.04, 0.05, 0.07, 0.04);
				k.tube(0.018, 4, false, 0, 0.05, 0.03, 0.01, s * 0.9, s * 0.75, 0.0, s * 0.62, s * 1.25).tube(0.018, 4, false, 0, 0.05, -0.03, 0.01, s * 0.9, -s * 0.75, 0.0, s * 0.62, -s * 1.25).end();
			}

			k.at(0.78, 0, 0.04, 80);
			smallSkull(k, 0.5);
			k.end();
		} else {
			for (int i = 0; i < 5; i++) {
				k.at(k.r(i, -0.35, 0.35), 0.05 + (i > 2 ? 0.035 : 0), k.r(i + 10, -0.3, 0.3), k.r(i + 20, 0, 180), k.r(i + 30, -6, 6), 0);
				bone(k, k.r(i + 40, 0.4, 0.8), k.r(i + 50, 0.028, 0.042));
				k.end();
			}

			if (kind == 2) {
				k.at(0.2, 0.02, 0.32, 30);
				smallSkull(k, 0.55);
				k.end();
			}
		}

		k.spot(CommonTiles.DIRT, 0xFFD0C0A0, 0, 0.01, 0, 1.3);
	}

	/** A long flat skull with eye holes and teeth, looking to +z, s long. */
	static void smallSkull(Kit k, double s) {
		k.mat(CommonTiles.BONE);
		k.surface(8, 6, (a, b) -> {
			double lon = -Math.PI * 2 * a;
			double[] w = {0.02, 0.2, 0.25, 0.17, 0.11, 0.09, 0.02};
			double[] h = {0.02, 0.2, 0.24, 0.16, 0.09, 0.06, 0.02};
			double[] z = {-0.34, -0.3, -0.1, 0.12, 0.36, 0.58, 0.64};
			int j = Math.round(b * 6);
			return Kit.p(Math.cos(lon) * w[j] * s, Math.max(0.0, h[j] * s * 0.55 + Math.sin(lon) * h[j] * s), z[j] * s);
		});
		k.mat(CommonTiles.PAINT, 0xFF2C2622);

		for (int q = -1; q <= 1; q += 2) {
			k.at(q * 0.185 * s, 0.24 * s, 0.05 * s, q * 62, -20, 0).onSouth(-0.06 * s, -0.05 * s, 0.06 * s, 0.05 * s, 0.03 * s, 0.4, 0.4, 0.5, 0.5).end();
			k.at(q * 0.04 * s, 0.13 * s, 0.6 * s, q * 30, -25, 0).onSouth(-0.02 * s, -0.02 * s, 0.02 * s, 0.03 * s, 0.03 * s, 0.4, 0.4, 0.5, 0.5).end();
		}

		k.mat(CommonTiles.BONE, 0xFFFFFFFF);

		for (int i = 0; i < 5; i++) {
			for (int q = -1; q <= 1; q += 2) {
				k.quad(Kit.p(q * (0.14 - i * 0.014) * s, 0.07 * s, (0.2 + i * 0.085) * s), Kit.p(q * (0.14 - i * 0.014) * s, 0, (0.22 + i * 0.085) * s), Kit.p(q * (0.14 - i * 0.014) * s, 0.07 * s, (0.24 + i * 0.085) * s),
						Kit.p(q * (0.14 - i * 0.014) * s, 0.07 * s, (0.24 + i * 0.085) * s), 0, 0, 0.05, 0.05);
			}
		}
	}

	/** One great rib standing in the ground, bent to the front, 2.6 to 4 high; two of them make a gate. */
	private static void boneRib(Kit k) {
		double h = k.r(1, 2.8, 4.0);
		double w = h * 0.42;
		int n = 9;
		k.mat(CommonTiles.BONE).surface(7, n, (a, b) -> {
			double t = 1.0 - b;
			double lon = Math.PI * 2 * a;
			double y = h * Math.sin(t * 1.75) / Math.sin(1.5707);
			double z = w * (1 - Math.cos(t * 1.75)) - 0.2;
			double r = 0.17 * (1 - 0.75 * t) + 0.02 + (t < 0.05 ? 0.05 : 0);
			double tilt = t * 1.75;
			return Kit.p(Math.cos(lon) * r * 0.75 + 0.04 * Math.sin(t * 6 + k.v), y + Math.sin(lon) * r * 1.3 * Math.sin(tilt) - (t == 0 ? 0.1 : 0), z + Math.sin(lon) * r * 1.3 * -Math.cos(tilt));
		});
		k.mat(CommonTiles.RUBBLE, 0xFFE8E0D0).heap(0, -0.02, -0.2, 0.45, 0.2, 0.42, k.v, 0.5);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.25, 0, 0.12, 0.5, 0.35, 2, 20);

		if (k.kind(3) == 1) {
			k.mat(CommonTiles.ROPE).lathe(7, 0.13, 1.1, 0.17, 1.14, 0.17, 1.24, 0.13, 1.28);
			k.mat(CommonTiles.CANVAS, k.pick(3, Kit.CLOTHS)).both(true).surface(1, 3, (a, b) -> Kit.p(0.15 + b * 0.12, 1.2 - b * 0.5, a * 0.14 + 0.04 * Math.sin(b * 6))).both(false);
		}
	}

	/** A great sea beast's skull half in the ground, 1.7 long, its jaws to the front. */
	private static void skull(Kit k) {
		k.at(0, -0.06, 0, 0, k.r(1, 2, 10), k.r(2, -9, 9));
		k.mat(CommonTiles.BONE).surface(10, 8, (a, b) -> {
			double lon = -Math.PI * 2 * a;
			int j = Math.round(b * 8);
			double[] w = {0.05, 0.38, 0.5, 0.46, 0.34, 0.27, 0.22, 0.16, 0.03};
			double[] h = {0.05, 0.36, 0.47, 0.42, 0.29, 0.21, 0.16, 0.12, 0.03};
			double[] z = {-0.62, -0.55, -0.3, 0.0, 0.3, 0.6, 0.85, 1.05, 1.12};
			double brow = j == 3 && Math.sin(lon) > 0.3 ? 1.12 : 1.0;
			return Kit.p(Math.cos(lon) * w[j] * brow, 0.42 + Math.max(-0.42, Math.sin(lon) * h[j] * brow), z[j]);
		});
		k.mat(CommonTiles.PAINT, 0xFF241F1C);

		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 0.40, 0.56, 0.12, s * 62, -14, 0).lathe(7, 0.0, 0, 0.0, 0);
			k.poly(java.util.List.of(Kit.p(-0.14, 0.02, 0.05), Kit.p(-0.07, -0.11, 0.05), Kit.p(0.09, -0.1, 0.05), Kit.p(0.14, 0.03, 0.05), Kit.p(0.04, 0.12, 0.05), Kit.p(-0.08, 0.11, 0.05)), Kit.p(0, 0, 1)).end();
			k.at(s * 0.1, 0.5, 0.98, s * 24, -50, 0).onSouth(-0.035, -0.05, 0.035, 0.05, 0.075, 0.4, 0.4, 0.5, 0.5).end();
			// A brow ridge and a horn, one of them broken.
			k.mat(CommonTiles.BONE).tube(0.06, 5, false, s * 0.24, 0.8, 0.24, s * 0.43, 0.74, 0.16, s * 0.5, 0.6, -0.02);
			k.tube(0.07, 6, false, s * 0.3, 0.78, -0.35, s * 0.5, 0.95, -0.6, s * 0.6, 1.02, s > 0 ? -0.9 : -0.72).mat(CommonTiles.PAINT, 0xFF241F1C);
		}

		k.mat(CommonTiles.BONE, 0xFFFFFFFF);

		for (int i = 0; i < 8; i++) {
			for (int s = -1; s <= 1; s += 2) {
				double z = 0.28 + i * 0.1;
				double w = 0.33 - i * 0.022;

				if (k.r(i * 2 + s + 30) > 0.2) {
					k.at(s * w, 0.3, z, 0, 180, s * -8).lathe(4, 0.035, 0, 0.0, 0.14 + 0.06 * k.r(i + 50)).end();
				}
			}
		}

		// The lower jaw, slipped to the side.
		k.at(0.12, 0.02, 0.1, 9);
		k.tube(0.05, 5, false, -0.4, 0.16, -0.3, -0.36, 0.08, 0.3, -0.2, 0.06, 0.85, 0, 0.06, 1.0, 0.2, 0.06, 0.85, 0.36, 0.08, 0.3, 0.4, 0.16, -0.3).end();
		k.end();
		k.mat(CommonTiles.RUBBLE, 0xFFE8E0D0).heap(-0.35, 0, -0.35, 0.5, 0.16, 0.45, k.v, 0.5);
		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.5, 0, 0.4, 0.6, 0.4, 2, 20);
	}

	/** A fan-shaped shell of a size s, lying a little tilted. */
	static void shell(Kit k, double x, double y, double z, double s) {
		int c = k.pick(1, 0xFFFFFFFF, 0xFFF4C8B0, 0xFFC8DCE0, 0xFFE8D8F0, 0xFFFFE0A8);
		k.at(x, y, z, k.r(2, 0, 360), k.r(3, -32, 32), k.r(4, -20, 20));
		k.mat(CommonTiles.SHELL, c).both(true);
		int n = 5;

		for (int i = 0; i < n; i++) {
			double a0 = Math.toRadians(-62 + 124.0 * i / n);
			double a1 = Math.toRadians(-62 + 124.0 * (i + 1) / n);
			double r0 = s * (0.92 + 0.08 * Math.cos(a0));
			double r1 = s * (0.92 + 0.08 * Math.cos(a1));
			double u0 = (double) i / n;
			double u1 = (i + 1.0) / n;
			k.quad(Kit.p(Math.sin(a0) * r0, 0.01, -Math.cos(a0) * r0 + s * 0.5), Kit.p(0, 0.03, s * 0.5), Kit.p(Math.sin(a1) * r1, 0.01, -Math.cos(a1) * r1 + s * 0.5),
					Kit.p((Math.sin(a0) + Math.sin(a1)) * r0 * 0.5, s * 0.25, -(Math.cos(a0) + Math.cos(a1)) * r0 * 0.25 + s * 0.5), u0, 0, u1, 1);
		}

		k.both(false).end();
	}

	/** A sea snail's house, s long, turning about x. */
	static void snail(Kit k, double s, int colour) {
		int n = 7;

		for (int i = 0; i < n; i++) {
			double t = i / (double) n;
			double r = s * 0.42 * Math.pow(1 - t, 1.25);
			double q = s * 0.42 * Math.pow(Math.max(0, 1 - (i + 1.0) / n), 1.25);
			k.mat(CommonTiles.SHELL, Kit.shade(colour, 0.82 + 0.2 * (i % 2))).at(-s * 0.4 + t * s, 0, 0, 0, 0, -90);
			k.lathe(9, r * 0.8, 0, r, s * 0.05, r * 0.96, s * 0.1, q * 0.78, s * 0.146).end();
		}
	}

	private static void shells(Kit k) {
		int n = 7 + k.kind(4);

		for (int i = 0; i < n; i++) {
			double a = i * 2.4;
			double d = 0.12 + 0.13 * Math.sqrt(i) + k.r(i) * 0.05;

			if (i % 4 == 3) {
				k.at(Math.cos(a) * d, 0.04, Math.sin(a) * d, k.r(i + 10, 0, 360));
				snail(k, k.r(i + 20, 0.14, 0.24), k.pick(i + 30, 0xFFF4E0C8, 0xFFE8B8A0, 0xFFC0D0D0));
				k.end();
			} else {
				shell(k.other(k.v * 13 + i), Math.cos(a) * d, 0.02, Math.sin(a) * d, k.r(i + 20, 0.08, 0.17));
			}
		}

		k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, 0, 0.01, 0, 1.1);
	}

	/** A great empty snail shell one could sit in, 1.2 long; or a giant clam. */
	private static void shellBig(Kit k) {
		if (k.kind(2) == 0) {
			k.at(0.1, 0.42, 0, 0, 0, k.r(1, -10, 10));
			snail(k, 1.25, k.pick(2, 0xFFF4E4D0, 0xFFE8C8B4, 0xFFD0DCD8));
			k.end();
			k.mat(CommonTiles.PAINT, 0xFFD89080).at(-0.44, 0.42, 0, 0, 0, 90).disc(0, 0.01, 0, 0.4, 10, true).end();
			k.mat(CommonTiles.RUBBLE, 0xFFE8E0D0).heap(0.1, 0, 0.05, 0.75, 0.12, 0.5, k.v, 0.5);
		} else {
			int c = k.pick(2, 0xFFE8DCC8, 0xFFC8D4D0, 0xFFE0C8C0);

			for (int half = 0; half < 2; half++) {
				int h = half;
				k.at(0, 0.18, -0.3, 0, half == 0 ? 0 : -58, 0);
				k.mat(CommonTiles.SHELL, c).both(true).scale(0).surface(12, 4, (a, b) -> {
					double lon = Math.toRadians(-85 + 170 * a);
					double q = 1 - b;
					double wave = q > 0.9 ? 0.09 * Math.sin(a * Math.PI * 9) : 0.04 * Math.sin(a * Math.PI * 9) * q;
					double r = 0.85 * q;
					double y = (h == 0 ? -1 : 1) * 0.24 * Math.sin(q * Math.PI * 0.8);
					return Kit.p(Math.sin(lon) * r * 0.95, y + wave, Math.cos(lon) * r);
				}).both(false).end();
			}

			k.mat(CommonTiles.CANVAS, 0xFFFFF4F0).ball(0.05, 0.14, 0.1, 0.1, 8, 5);
		}

		k.cross(CommonTiles.KELP, 0xFFD8D0A0, -0.6, 0, -0.2, 0.5, 0.35, 2, 30);
	}

	// --- Camps -------------------------------------------------------------------------------------------

	private static void campfire(Kit k, boolean lit) {
		for (int i = 0; i < 10; i++) {
			double a = i * Math.PI / 5;
			k.mat(CommonTiles.ROCK, i % 3 == 0 ? 0xFF988C80 : 0xFFC8BCB0).rock(Math.cos(a) * 0.5, 0, Math.sin(a) * 0.5, k.r(i, 0.11, 0.17), k.r(i + 10, 0.12, 0.18), 0.13, k.v + i, true);
		}

		k.mat(lit ? CommonTiles.EMBER : CommonTiles.DIRT, lit ? 0xFFFFFFFF : 0xFFB0A8A0);

		if (lit) {
			k.bright();
		}

		k.disc(0, 0.045, 0, 0.42, 10, true).lit();

		for (int i = 0; i < 5; i++) {
			double a = i * 1.257 + 0.3;
			k.mat(CommonTiles.BOARD_BROWN, lit ? 0xFF7C6858 : 0xFF50463E).bar(Math.cos(a) * 0.36, 0.05, Math.sin(a) * 0.36, Math.cos(a) * -0.04, 0.36, Math.sin(a) * -0.04, 0.045, 0.035, 6);
		}

		if (lit) {
			k.b.fullBright().twoSided(true);

			for (int i = 0; i < 3; i++) {
				double a = i * Math.PI / 3 + 0.2;
				double w = 0.32;
				k.mat(CommonTiles.FLAME).quad(Kit.p(-Math.cos(a) * w, 0.72, -Math.sin(a) * w), Kit.p(-Math.cos(a) * w, 0.05, -Math.sin(a) * w), Kit.p(Math.cos(a) * w, 0.05, Math.sin(a) * w), Kit.p(Math.cos(a) * w, 0.72,
						Math.sin(a) * w), 0, 0, 1, 1);
			}

			k.lit();
		}

		if (k.kind(2) == 1) {
			// A pot on a tripod.
			k.mat(CommonTiles.BOARD_GREY);

			for (int i = 0; i < 3; i++) {
				double a = i * 2.094 + 0.5;
				k.bar(Math.cos(a) * 0.72, 0, Math.sin(a) * 0.72, -Math.cos(a) * 0.06, 1.42, -Math.sin(a) * 0.06, 0.026, 0.02, 5);
			}

			k.chain(0, 1.34, 0, 0.42, 0.045);
			k.mat(CommonTiles.IRON).lathe(10, 0.09, 0.56, 0.17, 0.6, 0.19, 0.7, 0.16, 0.8, 0.18, 0.82, 0.15, 0.82, 0.14, 0.74).bow(-0.17, 0.8, 0, 0.17, 0.8, 0, 0, 0.13, 0, 0.009, 6, 4);
			k.mat(CommonTiles.WATER_DARK, 0xFFE8B070).disc(0, 0.76, 0, 0.15, 10, true);
		} else {
			k.at(0.75, 0, 0.35, 30);
			k.mat(CommonTiles.BOARD_GREY).bar(-0.25, 0.05, 0, 0.25, 0.05, 0, 0.045, 0.04, 6).bar(-0.22, 0.05, 0.1, 0.26, 0.05, 0.1, 0.045, 0.04, 6).bar(-0.2, 0.13, 0.05, 0.24, 0.13, 0.05, 0.045, 0.04, 6);
			k.end();
		}

		k.spot(CommonTiles.DIRT, 0xFFFFFFFF, 0, 0.008, 0, 1.9);
	}

	/** A ridge tent of patched sailcloth, 2.6 long, open to the front. */
	private static void tent(Kit k) {
		int c = k.pick(1, 0xFFE0D0B0, 0xFF9CB0A0, 0xFFC89878, 0xFF90A0B0);
		double w = 1.15;
		double h = 1.55;
		double l = 1.3;
		k.both(true);

		for (int s = -1; s <= 1; s += 2) {
			double side = s;
			k.mat(CommonTiles.CANVAS, s < 0 ? c : Kit.shade(c, 1.04)).surface(6, 4, (a, b) -> {
				double z = (a - 0.5) * 2 * l * -side;
				double sag = 0.06 * Math.sin(b * Math.PI) + 0.05 * Math.sin(a * Math.PI) * (1 - b);
				return Kit.p(side * (b * w - sag * 0.8), h - b * h - 0.07 * Math.sin(a * Math.PI) * (1 - b) + (b == 1 ? 0.01 : 0), z);
			});
		}

		// The back wall, and a flap thrown open in front.
		k.mat(CommonTiles.CANVAS, Kit.shade(c, 0.85)).quad(Kit.p(0, h, -l), Kit.p(-w, 0, -l), Kit.p(w, 0, -l), Kit.p(0, h, -l), 0, 0, 1, 1);
		k.quad(Kit.p(0, h, l), Kit.p(-w, 0, l), Kit.p(-w * 0.72, 0.02, l + 0.3), Kit.p(-0.16, h * 0.86, l + 0.12), 0, 0, 0.5, 1);
		k.quad(Kit.p(0, h, l), Kit.p(w * 0.8, 0.02, l + 0.35), Kit.p(w, 0, l), Kit.p(w, 0, l), 0, 0, 0.5, 1);
		k.mat(CommonTiles.CANVAS_WORN, Kit.shade(c, 0.9)).surface(3, 3, (a, b) -> {
			// A patch, sewn onto the left side and hanging as it does.
			double z = 0.4 + 0.48 * a;
			double t = 0.3 + 0.27 * b;
			double sag = 0.06 * Math.sin(t * Math.PI) + 0.05 * Math.sin((z / l + 1) * 0.5 * Math.PI) * (1 - t);
			return Kit.p(-(t * w - sag * 0.8) - 0.012, h - t * h - 0.07 * Math.sin((z / l + 1) * 0.5 * Math.PI) * (1 - t) + 0.008, z);
		}, null, 0.1, 0.1, 0.5, 0.5);
		k.both(false);
		k.mat(CommonTiles.BOARD_GREY).bar(0, 0, l, 0, h + 0.18, l, 0.03, 0.025, 6).bar(0, 0, -l, 0, h + 0.16, -l, 0.03, 0.025, 6).bar(0, h, -l - 0.05, 0, h, l + 0.05, 0.022, 0.022, 5);
		k.mat(CommonTiles.ROPE);

		for (int s = -1; s <= 1; s += 2) {
			k.bar(0, h + 0.06, s * l, 0.05, 0, s * (l + 1.0), 0.01, 0.01, 4);

			for (int i = -1; i <= 1; i += 2) {
				k.bar(s * w * 0.55, h * 0.45, i * l * 0.96, s * (w + 0.5), 0, i * l, 0.01, 0.01, 4);
			}
		}

		k.mat(CommonTiles.BOARD_BROWN);

		for (int s = -1; s <= 1; s += 2) {
			for (int i = -1; i <= 1; i += 2) {
				k.bar(s * (w + 0.5), 0.12, i * l, s * (w + 0.45), 0, i * l, 0.02, 0.012, 4);
			}
		}

		// Somebody's bed in it.
		k.mat(CommonTiles.CANVAS, 0xFF8890A0).at(-0.3, 0, -0.1, 0).bev(-0.36, 0, -0.95, 0.36, 0.1, 0.8, 0.04).mat(CommonTiles.CANVAS, 0xFFE8DCC8).bev(-0.26, 0.09, -0.92, 0.26, 0.2, -0.62, 0.05).end();
		k.spot(CommonTiles.DIRT, 0xFFD8C8A8, 0, 0.008, 0.4, 2.4);
	}

	/** A sleeping place: a mat with blankets, or all of it rolled up. */
	private static void bedroll(Kit k) {
		int kind = k.kind(3);
		int c = k.pick(1, Kit.CLOTHS);

		if (kind == 2) {
			k.mat(CommonTiles.CANVAS, c).at(0, 0.17, 0, k.r(2, -30, 30)).bar(-0.4, 0, 0, 0.4, 0, 0, 0.17, 0.17, 10);
			k.mat(CommonTiles.CANVAS, 0xFFF0E8D8).hoop(0.401, 0, 0, 0.1, 0.02, 9, 4, 0).hoop(-0.401, 0, 0, 0.1, 0.02, 9, 4, 0);
			k.mat(CommonTiles.LEATHER, 0xFF8A6040).bar(-0.22, 0, 0, -0.17, 0, 0, 0.176, 0.176, 10).bar(0.17, 0, 0, 0.22, 0, 0, 0.176, 0.176, 10).end();
			return;
		}

		k.mat(CommonTiles.BURLAP, 0xFFE0D0B0).bev(-0.42, 0, -0.95, 0.42, 0.06, 0.95, 0.025);
		k.mat(CommonTiles.CANVAS, 0xFFEFE6D4).bev(-0.3, 0.05, -0.9, 0.3, 0.19, -0.58, 0.05);
		k.mat(CommonTiles.CANVAS, c).both(true).surface(5, 6, (a, b) -> {
			double z = -0.5 + b * 1.4;
			double x = (a - 0.5) * (1.02 + 0.06 * Math.sin(b * 9));
			double body = Math.max(0, 1 - Math.pow(Math.abs(a - 0.5) * 2.1, 2.4));
			return Kit.p(x + (kind == 1 && b < 0.3 ? 0.18 * (0.3 - b) * 3 : 0), 0.05 + body * (0.12 + 0.03 * Math.sin(b * 13 + a * 5)), z);
		}).both(false);
		k.mat(CommonTiles.CANVAS, Kit.shade(c, 0.75)).bev(-0.48, 0.11, 0.35, 0.48, 0.2, 0.5, 0.04);
		k.at(0.62, 0, -0.6, 20);
		k.mat(CommonTiles.LEATHER, 0xFFB08058).bev(-0.14, 0, -0.1, 0.14, 0.26, 0.1, 0.05).bev(-0.15, 0.17, -0.11, 0.15, 0.27, 0.12, 0.03).end();
	}

	/** Stones piled as a waymark; kind 1: with an old iron lamp burning on it, 2: with the lamp out. */
	private static void cairn(Kit k, int lamp) {
		int n = lamp == 0 ? 6 : 5;
		double y = 0;
		double r = 0.52;

		for (int i = 0; i < n; i++) {
			double h = 0.24 - i * 0.02;
			k.mat(CommonTiles.ROCK, k.pick(i, 0xFFFFFFFF, 0xFFE4DCD4, 0xFFD4D4D0)).at(k.r(i + 10, -0.04, 0.04), y - 0.02, k.r(i + 20, -0.04, 0.04), k.r(i + 30, 0, 360)).rock(0, 0, 0, r, h, r * 0.86, k.v + i, true).end();
			y += h * 1.12;
			r *= 0.83;
		}

		for (int i = 0; i < 5; i++) {
			double a = i * 1.3 + k.r(40);
			k.mat(CommonTiles.ROCK).rock(Math.cos(a) * 0.55, k.low(Math.cos(a) * 0.55, Math.sin(a) * 0.52, 0.14), Math.sin(a) * 0.52, 0.17, 0.13, 0.15, k.v + 20 + i, true);
		}

		if (lamp > 0) {
			double top = y;
			k.mat(CommonTiles.IRON, 0xFFE0C8B8).lathe(6, 0.17, y - 0.06, 0.17, y, 0.05, y + 0.03).lathe(6, 0.035, y, 0.03, y + 0.34, 0.09, y + 0.38);
			k.at(0, y + 0.38, 0, k.r(50, 0, 60), k.r(51, -3, 3), k.r(52, -3, 3));
			CommonLamps.lantern(k, 6, 0.17, 0.44, lamp == 1, 0xFFE0C8B8);
			k.end();
			k.mat(CommonTiles.CANVAS_WORN, k.pick(60, Kit.CLOTHS)).both(true).surface(1, 3, (a, b) -> Kit.p(0.05 + b * 0.32, top + 0.26 - b * 0.12 - a * 0.1, 0.05 * Math.sin(b * 6))).both(false);
			// What people laid down here: shells, a coin, a flower.
			for (int s = -1; s <= 1; s += 2) {
				if (k.grounded(s * 0.29, 0.73)) {
					shell(k.other(k.v + (s > 0 ? 3 : 4)), s * 0.29, k.ground(s * 0.29, 0.73), 0.73, s > 0 ? 0.12 : 0.1);
				}
			}
		}

		k.cross(CommonTiles.TUFT, 0xFFFFFFFF, -0.55, 0, 0.3, 0.6, 0.4, 2, 30);
		k.cross(CommonTiles.TUFT_GREEN, 0xFFFFFFFF, 0.5, 0, 0.4, 0.45, 0.32, 2, 70);
	}
}
