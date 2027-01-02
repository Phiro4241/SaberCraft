package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.Outposts2Tiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: the shapes of {@link com.phiro.sabercraft.planet.prop.CoveProps}. */
final class CoveModels {
	private static final int[] ALGAE = {0x4FE0C0, 0x62F0A8, 0x58C8E8, 0x6CE8D0};

	private CoveModels() {
	}

	static void init() {
		PropModels.add("cove_rags", Kit.of(k -> rags(k, 12)));
		PropModels.add("cove_rags_short", Kit.of(k -> rags(k, 5)));
		PropModels.add("cove_algae", Kit.of(CoveModels::algae));
		PropModels.add("cove_algae_floor", Kit.of(CoveModels::algaeFloor));
		PropModels.add("cove_film", Kit.of(k -> k.mat(Outposts2Tiles.ALGAE_FILM, Kit.shade(0xFFFFFFFF, k.r(2, 0.8, 1.2))).scale(0).surface(4, 4, (a, b) -> Kit.p(-1.1 + 2.2 * a, 1.6 - 2.7 * b, -0.47 + 0.02 * Math.sin(a * 9 + k.v)))));
		PropModels.add("cove_hang", Kit.of(CoveModels::hang));
		PropModels.add("cove_stand", Kit.of(CoveModels::stand));
		PropModels.add("cove_flow", Kit.of(CoveModels::flow));
		PropModels.add("cove_puddle", Kit.of(CoveModels::puddle));
		PropModels.add("cove_birds", Kit.of(CoveModels::birds));
		PropModels.add("cove_tally", Kit.of(k -> k.mat(Outposts2Tiles.RIME_WALL, k.pick(1, 0xFFEDE4D0, 0xFFD8C8A8, 0xFFE8D8D8)).at(0, 0, 0, 0, 0, k.r(2, -4, 4)).onSouth(-0.85, -0.4, 0.85, 1.3, -0.47, 0, 0, 1, 1).end()));
		PropModels.add("cove_chart_seven", Kit.of(CoveModels::chartSeven));
		PropModels.add("cove_radio", Kit.of(CoveModels::radio));
		PropModels.add("cove_map", Kit.of(CoveModels::map));
		PropModels.add("cove_bunk", Kit.of(CoveModels::bunk));
		PropModels.add("cove_coffee", Kit.of(CoveModels::coffee));
		PropModels.add("cove_rack", Kit.of(CoveModels::rack));
		PropModels.add("cove_basket", Kit.of(CoveModels::basket));
		PropModels.add("cove_false_wall", Kit.of(CoveModels::falseWall));
	}

	// --- The mouth ---------------------------------------------------------------------------------------

	/** Strips of cloth and kelp knotted into a net on a rope, 8 wide, {@code h} long, ragged below. */
	private static void rags(Kit k, double h) {
		double w = 4.1;
		k.mat(CommonTiles.ROPE).rope(-w - 0.2, 0.2, 0, w + 0.2, 0.2, 0, 0.3, 0.05, 10);

		// Its rope is led on to the rock beside it, or up to the rock over it.
		for (int s = -1; s <= 1; s += 2) {
			double e = s * (w + 0.2);
			double side = k.reach(e, 0.2, 0, s, 0, 0, 6.0);

			if (side > 0.0) {
				k.bar(e, 0.2, 0, e + s * side, 0.2, 0, 0.05, 0.04, 5);
			} else {
				k.bar(e, 0.2, 0, e, 0.2 + k.reach(e, 0.2, 0, 0, 1, 0, 9.0), 0, 0.05, 0.04, 5);
			}
		}

		for (int layer = 0; layer < 2; layer++) {
			int l = layer;
			k.mat(Outposts2Tiles.RAG_NET, layer == 0 ? 0xFFFFFFFF : 0xFFB8B4A8).scale(1.6 + layer * 0.35).both(true).surface(14, (int) Math.max(5, h), (a, b) -> {
				double x = -w + 2 * w * a;
				double low = h * (0.8 + 0.2 * Math.sin(a * 11 + k.v + l * 2) * Math.sin(a * 4.3 + k.v * 0.7));
				return Kit.p(x, 0.18 - 0.3 * 4 * a * (1 - a) - low * b, 0.22 * Math.sin(a * 15 + b * 2.4 + k.v) * (0.3 + b * 0.7) + l * 0.35 - 0.17);
			}).both(false);
		}

		for (int i = 0; i < 5; i++) {
			double a = (i + 0.5) / 5;
			k.mat(CommonTiles.ROCK).rock(-w + 2 * w * a, 0.05 - h * (0.8 + 0.2 * Math.sin(a * 11 + k.v) * Math.sin(a * 4.3 + k.v * 0.7)), 0.2 * Math.sin(a * 15 + 2.4 + k.v) - 0.17, 0.16, 0.13, 0.15, k.v + i, false);
		}
	}

	// --- Water and time ----------------------------------------------------------------------------------

	/** Algae that shine on a wall, about 2.6 across (origin: the middle, the wall at z -0.5). */
	private static void algae(Kit k) {
		int c = ALGAE[k.pick(1, 0, 1, 2, 3)];
		k.at(k.r(3, -0.3, 0.3), 0.5 + k.r(4, -0.3, 0.3), 0, 0, 0, 0);
		// A chain of patches that runs down the wet part of the wall, thinner towards its end.
		double x = 0.0;
		double y = 0.7;
		double way = k.r(5, -1.0, 1.0);

		for (int i = 0; i < 6; i++) {
			double s = k.r(20 + i, 0.42, 0.95) * (1.0 - i * 0.09);
			double turn = k.r(30 + i, 0, 6.283);
			double px = x;
			double py = y;
			double z = -0.46 + i * 0.012;
			k.holo(Outposts2Tiles.ALGAE_GLOW, Kit.shade(0xFF000000 | c, 0.75 + 0.25 * k.r(40 + i, 0, 1)) & 0xFFFFFF, 215 - i * 12).scale(0).both(true).surface(1, 1, (a, b) -> {
				double u = (a * 2 - 1) * s;
				double v = (1 - b * 2) * s;
				return Kit.p(px + u * Math.cos(turn) - v * Math.sin(turn), py + u * Math.sin(turn) + v * Math.cos(turn), z);
			}).both(false);
			way += k.r(50 + i, -0.9, 0.9);
			x += Math.sin(way) * s * 0.8;
			y -= 0.18 + Math.abs(Math.cos(way)) * s * 0.55;
		}

		k.holo(CommonTiles.GLOW_SPOT, Kit.shade(0xFF000000 | c, 0.8) & 0xFFFFFF, 60).onSouth(-1.5, -1.9, 1.5, 1.5, -0.38, 0, 0, 1, 1).lit().end();
	}

	private static void algaeFloor(Kit k) {
		int c = ALGAE[k.pick(1, 0, 1, 2, 3)];
		double s = k.r(2, 0.9, 1.6);
		k.at(0, 0.03, 0, k.r(5, 0, 360)).holo(Outposts2Tiles.ALGAE_GLOW, c, 220).onTop(-s, -s, s, s, 0, 0, 0, 1, 1).holo(CommonTiles.GLOW_SPOT, c, 60).onTop(-s * 1.3, -s * 1.3, s * 1.3, s * 1.3, 0.03, 0, 0, 1, 1).lit().end();
	}

	/** Pale stone that hangs from the ceiling in a group of three (origin: the cell under the ceiling); a drop on the longest. */
	private static void hang(Kit k) {
		k.mat(Outposts2Tiles.FLOWSTONE, k.pick(1, 0xFFFFFFFF, 0xFFE8DCC8, 0xFFD8D4C8));

		for (int i = 0; i < 3; i++) {
			double a = Math.PI * 2 * i / 3 + k.r(2) * 6;
			double r = i == 0 ? 0 : k.r(3 + i, 0.3, 0.6);
			double l = i == 0 ? k.r(8, 1.2, 3.2) : k.r(8 + i, 0.5, 1.5);
			double w = 0.1 + l * 0.11;
			k.at(Math.cos(a) * r, 1.0, Math.sin(a) * r, i * 40).lathe(8, 0.012, -l, w * 0.3, -l * 0.72, w * 0.55, -l * 0.45, w * 0.72, -l * 0.2, w, -0.06, w * 1.5, 0.12).end();

			if (i == 0) {
				k.mat(CommonTiles.PAINT, 0xFFD0F0EC).bright().ball(0, 1.0 - l - 0.02, 0, 0.025, 5, 4).lit().mat(Outposts2Tiles.FLOWSTONE, 0xFFF0E8D8);
			}
		}
	}

	/** The stone that grows under it. */
	private static void stand(Kit k) {
		double h = k.r(1, 0.7, 1.9);
		k.mat(Outposts2Tiles.FLOWSTONE, 0xFFF0E8D8).lathe(9, 0.5, -0.1, 0.4, 0.1, 0.3, h * 0.35, 0.24, h * 0.6, 0.18, h * 0.85, 0.08, h, 0, h);
		k.latheAt(0.42, 0, 0.18, 7, 0.24, -0.1, 0.18, 0.12, 0.12, h * 0.3, 0, h * 0.38).latheAt(-0.3, 0, -0.36, 7, 0.2, -0.1, 0.14, 0.1, 0.08, h * 0.24, 0, h * 0.28);
		k.mat(CommonTiles.WATER_DARK, 0xFFC0E8E4).disc(0, h + 0.005, 0, 0.07, 7, true);
	}

	/** A curtain of stone running down a wall, 2 wide, 4 high. */
	private static void flow(Kit k) {
		k.mat(Outposts2Tiles.FLOWSTONE, k.pick(1, 0xFFFFFFFF, 0xFFE8DCC8)).scale(1.6).surface(9, 8, (a, b) -> {
			double w = 1.1 - 0.3 * Math.sin(b * 5 + k.v);
			double out = Math.pow(Math.max(0, Math.sin(Math.PI * a)), 0.5) * (0.3 + 0.12 * Math.sin(b * 7 + k.v)) + 0.1 * Math.abs(Math.sin(a * 13 + k.v));
			return Kit.p(-w + 2 * w * a, 3.1 - 4.1 * b, -0.55 + out);
		});
	}

	private static void puddle(Kit k) {
		double r = k.r(1, 0.6, 1.3);
		k.mat(CommonTiles.WATER_DARK, 0xFF9AD0C8).surface(10, 1, (a, b) -> {
			double lon = -Math.PI * 2 * a;
			double w = r * (0.8 + 0.2 * Math.sin(lon * 3 + k.v)) * b;
			return Kit.p(Math.cos(lon) * w, 0.022, Math.sin(lon) * w * 0.8);
		});
	}

	// --- What people left on the rock ----------------------------------------------------------------------

	/** Painted birds in flight: variant % 3: one, a row of three, a swarm of eight (up to 5 wide). */
	private static void birds(Kit k) {
		int kind = k.kind(3);
		int n = kind == 0 ? 1 : kind == 1 ? 3 : 8;
		k.mat(Outposts2Tiles.BIRDS);

		for (int i = 0; i < n; i++) {
			double s = kind == 0 ? 0.75 : k.r(i, 0.3, 0.55);
			double x = kind == 0 ? 0 : kind == 1 ? -1.1 + i * 1.1 : k.r(i + 10, -2.3, 2.3);
			double y = kind == 0 ? 0.5 : kind == 1 ? 0.3 + i * 0.35 : 0.4 + (x + 2.3) * 0.3 + k.r(i + 20, -0.7, 0.7);
			int q = (k.v + i * 3) % 4;
			k.at(x, y, -0.46 + i * 0.002, 0, 0, k.r(i + 30, -18, 18)).onSouth(-s, -s, s, s, 0, q % 2 * 0.5, q / 2 * 0.5, q % 2 * 0.5 + 0.5, q / 2 * 0.5 + 0.5).end();
		}
	}

	/** The old chart, 2.4 across, on a hide stretched in a frame of oars; pins in its seven rings. */
	private static void chartSeven(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).beam(-1.3, 2.5, -0.44, 1.3, 2.42, -0.44, 0.06, 0.1).beam(-1.32, -0.02, -0.44, 1.3, 0.04, -0.44, 0.06, 0.1).beam(-1.24, -0.1, -0.46, -1.2, 2.6, -0.46, 0.08, 0.05).beam(1.22, -0.1, -0.46, 1.2, 2.6, -0.46, 0.08, 0.05);
		k.mat(Outposts2Tiles.CHART_SEVEN).both(true).surface(6, 6, (a, b) -> Kit.p((-1.12 + 2.24 * a) * (1 - 0.05 * Math.sin(b * Math.PI)), (2.34 - 2.2 * b) - 0.03 * Math.sin(a * Math.PI), -0.42 + 0.02 * Math.sin(a * 6) * Math.sin(b * 5)), null, 0, 0, 1, 1).both(false);
		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < 5; i++) {
			k.bar(-1.12 + i * 0.56, 2.32, -0.41, -1.05 + i * 0.52, 2.46, -0.41, 0.012, 0.012, 3).bar(-1.12 + i * 0.56, 0.14, -0.41, -1.05 + i * 0.52, 0.02, -0.41, 0.012, 0.012, 3);
		}

		double[][] pins = {{12, 14}, {27, 7}, {47, 13}, {54, 32}, {42, 50}, {22, 53}, {9, 36}};

		for (double[] p : pins) {
			k.mat(HarbourTiles.BRONZE).ball(-1.12 + 2.24 * p[0] / 64, 2.34 - 2.2 * p[1] / 64, -0.38, 0.032, 6, 4);
		}
	}

	// --- Living ------------------------------------------------------------------------------------------

	/** The radio: three sets of three makers on a long desk, the sector's map on the largest screen, headphones, a mug, notes; the operator at +z. */
	private static void radio(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN).box(-1.35, 0.76, -0.45, 1.35, 0.84, 0.35);
		k.mat(CommonTiles.PAINT, 0xFF7A8078).box(-1.3, 0, -0.4, -0.7, 0.76, 0.28).box(0.75, 0, -0.4, 1.3, 0.76, 0.28);
		k.mat(HomeTiles.DRAWER, 0xFFA0A8A0).onSouth(-1.28, 0.05, -0.72, 0.72, 0.285, 0, 0, 1, 1).onSouth(0.77, 0.05, 1.28, 0.72, 0.285, 0, 0, 1, 1);
		// The big set with the map.
		k.mat(CommonTiles.PAINT_PANEL, 0xFF8C9A92).bev(-0.55, 0.84, -0.45, 0.55, 1.85, -0.15, 0.03);
		k.mat(Outposts2Tiles.SECTOR_MAP).bright().onSouth(-0.45, 0.96, 0.45, 1.74, -0.142, 0, 0, 1, 1).lit();
		k.mat(CommonTiles.PAINT_PANEL, 0xFFB08850).bev(-1.3, 0.84, -0.42, -0.62, 1.4, -0.1, 0.03);
		k.mat(HomeTiles.RADIO).onSouth(-1.27, 0.87, -0.65, 1.37, -0.095, 0, 0, 1, 1);
		k.mat(CommonTiles.PAINT_PANEL, 0xFF6A7480).bev(0.62, 0.84, -0.42, 1.3, 1.3, -0.1, 0.03);
		k.mat(CommonTiles.SWITCHES).onSouth(0.65, 0.87, 1.0, 1.27, -0.095, 0, 0, 1, 1).mat(CommonTiles.GAUGES).onSouth(1.02, 0.87, 1.27, 1.27, -0.095, 0, 0, 1, 1);
		// A receiver on top, valves glowing, wires over the back.
		k.mat(CommonTiles.STEEL).box(0.68, 1.3, -0.4, 1.24, 1.42, -0.14);

		for (int i = 0; i < 4; i++) {
			k.mat(HarbourTiles.GLASS_PORT, 0xFFFFD8A0).latheAt(0.76 + i * 0.13, 1.42, -0.27, 6, 0.035, 0, 0.04, 0.09, 0.02, 0.14, 0, 0.15).mat(CommonTiles.EMBER).bright().latheAt(0.76 + i * 0.13, 1.43, -0.27, 5, 0.012, 0, 0.012, 0.08, 0, 0.08).lit();
		}

		k.mat(CommonTiles.CABLES).tube(0.025, 4, false, -0.9, 1.4, -0.35, -0.8, 1.9, -0.44, -0.3, 2.3, -0.48, 0.4, 2.35, -0.46, 0.95, 1.95, -0.44, 1.0, 1.42, -0.35).tube(0.02, 4, false, 0, 1.85, -0.35, 0.1, 2.3, -0.44, 0.0, 3.0, -0.46);
		// Headphones on their hook, a stand microphone, a mug, notes, a painted bird on the case.
		k.mat(CommonTiles.LEATHER, 0xFF5A4A44).bow(-0.98, 0.93, 0.08, -0.72, 0.93, 0.08, 0, 0.24, 0, 0.014, 7, 4).ball(-0.98, 0.91, 0.08, 0.035, 0.06, 0.06, 7, 5, -90, 90).ball(-0.72, 0.91, 0.08, 0.035, 0.06, 0.06, 7, 5, -90, 90);
		k.mat(CommonTiles.IRON).latheAt(0.35, 0.84, 0.12, 8, 0.09, 0, 0.09, 0.02, 0.02, 0.04, 0.015, 0.2).mat(CommonTiles.STEEL).ball(0.35, 1.08, 0.13, 0.045, 7, 5);
		k.mat(CommonTiles.PAINT, Kit.RED).latheAt(0.62, 0.84, 0.18, 8, 0.045, 0, 0.05, 0.11, 0.042, 0.11, 0.038, 0.04).mat(HarbourTiles.LEDGER).at(-0.2, 0.845, 0.12, 9).onTop(-0.2, -0.15, 0.2, 0.15, 0, 0, 0, 1, 1).end();
		k.mat(Outposts2Tiles.STICKER).onSouth(-0.7, 0.44, -0.42, 0.72, 0.29, 0, 0, 1, 1).onSouth(1.08, 1.32, 1.22, 1.4, -0.138, 0, 0, 1, 1);
		k.mat(Outposts2Tiles.BIRDS).onSouth(0.85, 0.2, 1.2, 0.55, 0.29, 0, 0, 0.5, 0.5);
		k.at(0, 1.35, 0.1).holo(CommonTiles.GLOW_SPOT, 0x58C8D8, 60).onSouth(-1.0, -0.8, 1.0, 0.8, 0, 0, 0, 1, 1).lit().end();
	}

	/** The planning table: a ship's hatch on crates, charts pinned over each other, a lamp's light, models of ships, a mug as a weight. */
	private static void map(Kit k) {
		k.mat(CommonTiles.WOOD_PAINTED, 0xFF8A8C78).box(-0.8, 0, -0.55, -0.15, 0.72, 0.5).mat(CommonTiles.WOOD_GREY).box(0.2, 0, -0.5, 0.82, 0.72, 0.52);
		k.mat(CommonTiles.WOOD_BROWN).bev(-0.95, 0.72, -0.7, 0.95, 0.82, 0.7, 0.02);
		k.mat(HarbourTiles.CHART).both(true).at(0, 0.826, 0, 4).onTop(-0.85, -0.6, 0.45, 0.6, 0, 0, 0, 1, 1).end().mat(HomeTiles.MAP_BIG).at(0.42, 0.832, 0.05, -11).onTop(-0.42, -0.42, 0.42, 0.42, 0, 0, 0, 1, 1).end().both(false);

		for (int i = 0; i < 3; i++) {
			// (Little ships cut from tin, a string between them.)
			double x = -0.55 + i * 0.35;
			double z = 0.25 - i * 0.22;
			k.mat(CommonTiles.STEEL, i == 2 ? 0xFFD88060 : 0xFFE0E8E8).at(x, 0.84, z, 40 + i * 20).box(-0.02, 0.02, -0.09, 0.02, 0.05, 0.08).box(-0.09, 0.03, -0.05, 0.09, 0.04, 0.0).end();
		}

		k.mat(HomeTiles.ENAMEL, 0xFFB8D0E0).latheAt(-0.7, 0.82, -0.42, 8, 0.045, 0, 0.05, 0.1, 0.043, 0.1, 0.038, 0.04);
		k.mat(CommonTiles.STEEL).bar(0.6, 0.83, 0.45, 0.72, 0.84, 0.2, 0.01, 0.006, 4);
		k.mat(CommonTiles.WOOD_BROWN).bar(0.1, 0.84, 0.5, 0.3, 0.84, 0.42, 0.01, 0.01, 4);
	}

	/** Two beds one over the other, of cargo straps and pipes; under the upper one, where only the sleeper sees it, a sticker. Head -z. */
	private static void bunk(Kit k) {
		k.mat(CommonTiles.PIPE, 0xFF8A9490);

		for (int s = -1; s <= 1; s += 2) {
			for (int e = -1; e <= 1; e += 2) {
				k.bar(s * 0.52, 0, e * 1.06, s * 0.52, 2.1, e * 1.06, 0.035, 0.035, 6);
			}

			k.bar(s * 0.52, 0.32, -1.06, s * 0.52, 0.32, 1.06, 0.03, 0.03, 5).bar(s * 0.52, 1.45, -1.06, s * 0.52, 1.45, 1.06, 0.03, 0.03, 5);
		}

		for (int i = 0; i < 2; i++) {
			double y = i == 0 ? 0.32 : 1.45;
			k.mat(CommonTiles.BOARD_GREY).box(-0.5, y - 0.03, -1.04, 0.5, y, 1.04);
			k.mat(HomeTiles.TICKING).bev(-0.49, y, -1.04, 0.49, y + 0.13, 1.04, 0.04);
			int c = k.pick(3 + i, Kit.CLOTHS);
			double kick = k.r(6 + i, 0.2, 0.7);
			k.mat(i == 0 ? HomeTiles.QUILT : HomeTiles.KNIT, i == 0 ? 0xFFFFFFFF : c).scale(1.1).both(true).surface(6, 5, (a, b) -> Kit.p(Kit.overEdge(a, 0.17, 0.98, 0.22), y + 0.15 + 0.05 * Math.sin(a * 5 + b * 7 + k.v) * Math.sin(Math.PI * a), -0.35 + kick * 0.4 + (1.42 - kick * 0.4) * b)).both(false);
			k.mat(HomeTiles.CUSHION, k.pick(9 + i, Kit.CLOTHS)).ball(k.r(11 + i, -0.1, 0.1), y + 0.19, -0.8, 0.34, 0.1, 0.2, 10, 5, -90, 90);
		}

		k.mat(Outposts2Tiles.STICKER).at(0.1, 1.415, -0.62, 180 + 8, 90, 0).onSouth(-0.17, -0.17, 0.17, 0.17, 0, 0, 0, 1, 1).end();
		k.mat(HomeTiles.PHOTOS).at(-0.2, 1.413, -0.55, 186, 90, 0).onSouth(-0.09, -0.12, 0.09, 0.1, 0, 0, 0, 0.5, 0.5).end();
		// A curtain pushed aside, boots, a string of small lamps along the frame.
		k.mat(HomeTiles.CURTAIN, k.pick(15, Kit.CLOTHS)).both(true).surface(6, 1, (a, b) -> Kit.p(0.56 + 0.05 * Math.sin(a * 22), 1.4 - 1.0 * b, -1.0 + 0.5 * a), null, 0, 0, 1, 1).both(false);
		k.mat(CommonTiles.LEATHER, 0xFF6A5444).bev(-0.78, 0, 0.55, -0.66, 0.26, 0.68, 0.02).bev(-0.78, 0, 0.55, -0.66, 0.09, 0.84, 0.02).bev(-0.62, 0, 0.6, -0.5, 0.26, 0.73, 0.02).bev(-0.62, 0, 0.6, -0.5, 0.09, 0.88, 0.02);

		for (int i = 0; i < 6; i++) {
			k.mat(CommonTiles.LAMP_WARM, i % 2 == 0 ? 0xFFFFE0B0 : 0xFFFFC890).bright().ball(-0.55, 2.0 - 0.06 * Math.sin(i * 1.9), -0.95 + i * 0.38, 0.026, 6, 4).lit();
		}

		k.mat(CommonTiles.ROPE).tube(0.008, 3, false, -0.55, 2.04, -1.05, -0.55, 1.98, -0.4, -0.55, 2.0, 0.3, -0.55, 2.04, 1.05);
	}

	/** The corner everybody meets in: a burner on a drum, a coffee machine built of a pump, mugs on hooks, a tin with a slot. */
	private static void coffee(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN).box(-0.8, 0.84, -0.5, 0.8, 0.92, 0.2);
		k.mat(CommonTiles.RUST).latheAt(-0.42, 0, -0.14, 12, 0.32, 0, 0.32, 0.28, 0.34, 0.3, 0.32, 0.32, 0.32, 0.84);
		k.mat(CommonTiles.PAINT, 0xFF7C94A0).latheAt(0.42, 0, -0.14, 12, 0.32, 0, 0.32, 0.28, 0.34, 0.3, 0.32, 0.32, 0.32, 0.84);
		// The machine: a copper boiler on a pump's foot, a gauge, a spout.
		k.mat(HomeTiles.COPPER).latheAt(-0.35, 0.92, -0.2, 12, 0.16, 0, 0.2, 0.05, 0.2, 0.42, 0.12, 0.54, 0.05, 0.56, 0.05, 0.62, 0, 0.64);
		k.mat(HarbourTiles.DIAL).at(-0.35, 1.2, 0.01).onSouth(-0.07, -0.07, 0.07, 0.07, 0, 0, 0, 1, 1).end();
		k.mat(CommonTiles.STEEL).tube(0.02, 5, false, -0.17, 1.1, -0.16, 0.0, 1.12, -0.1, 0.02, 1.04, -0.08).tube(0.014, 4, false, -0.35, 1.5, -0.2, -0.2, 1.8, -0.3, -0.1, 2.3, -0.46);
		k.mat(CommonTiles.PAINT, Kit.OCHRE).latheAt(0.02, 0.92, -0.08, 8, 0.045, 0, 0.05, 0.09, 0.042, 0.09, 0.038, 0.03);
		k.mat(CommonTiles.WOOD_GREY).box(-0.7, 1.52, -0.5, 0.75, 1.6, -0.46);

		for (int i = 0; i < 5; i++) {
			k.mat(CommonTiles.PAINT, Kit.PAINTS[(k.v + i * 3) % 8]).latheAt(0.0 + i * 0.16, 1.36, -0.4, 7, 0.038, 0, 0.044, 0.09, 0.037, 0.09, 0.033, 0.03).mat(CommonTiles.IRON).bar(i * 0.16, 1.54, -0.47, i * 0.16, 1.45, -0.41, 0.007, 0.007, 3);
		}

		k.mat(CommonTiles.PAINT, Kit.TEAL).box(0.5, 0.92, -0.4, 0.68, 1.14, -0.24).mat(HomeTiles.LABELS).onSouth(0.51, 0.95, 0.67, 1.1, -0.236, 0, 0, 0.5, 0.5);
		k.mat(CommonTiles.BURLAP).latheAt(0.3, 0.92, -0.3, 8, 0.1, 0, 0.13, 0.08, 0.1, 0.22, 0.04, 0.26, 0.07, 0.32);
		k.mat(CommonTiles.EMBER).bright().onSouth(-0.52, 0.35, -0.32, 0.5, 0.19, 0, 0, 1, 1).lit();
	}

	/** A rack of pipes with what a rebellion needs: helmets, packs, coils, tins, a folded flag, boxes with painted birds. */
	private static void rack(Kit k) {
		k.mat(CommonTiles.PIPE, 0xFF7C8680);

		for (int s = -1; s <= 1; s += 2) {
			k.bar(s * 0.92, 0, -0.45, s * 0.92, 2.0, -0.45, 0.03, 0.03, 5).bar(s * 0.92, 0, 0.0, s * 0.92, 2.0, 0.0, 0.03, 0.03, 5);
		}

		for (int row = 0; row < 3; row++) {
			double y = 0.2 + row * 0.62;
			k.mat(CommonTiles.GRATE).box(-0.92, y - 0.03, -0.46, 0.92, y, 0.01);
			double x = -0.85;

			for (int i = 0; x < 0.6; i++) {
				int id = row * 7 + i;

				switch (k.pick(id, 0, 1, 2, 3, 4)) {
					case 0 -> {
						k.mat(CommonTiles.PAINT, k.pick(id + 30, 0xFFE8E0D0, 0xFFC88850, 0xFF8A9A7A)).ball(x + 0.18, y, -0.22, 0.17, 0.3, 0.2, 10, 5, 0, 90);
						k.mat(CommonTiles.PAINT, k.pick(id + 40, Kit.RED, Kit.TEAL)).box(x + 0.15, y + 0.06, -0.03, x + 0.21, y + 0.24, -0.01);
						x += 0.42;
					}
					case 1 -> {
						k.mat(CommonTiles.PAINT_PANEL, k.pick(id + 30, 0xFF8A9080, 0xFF9A7A5A, 0xFF6A7A88)).bev(x, y, -0.42, x + 0.46, y + 0.34, -0.04, 0.02);
						int q = k.pick(id + 50, 0, 1, 2, 3);
						k.mat(Outposts2Tiles.BIRDS).onSouth(x + 0.1, y + 0.04, x + 0.36, y + 0.3, -0.035, q % 2 * 0.5, q / 2 * 0.5, q % 2 * 0.5 + 0.5, q / 2 * 0.5 + 0.5);
						x += 0.52;
					}
					case 2 -> {
						k.mat(CommonTiles.CANVAS, k.pick(id + 30, 0xFF8A8468, 0xFFA08860, 0xFF708078)).bev(x, y, -0.4, x + 0.34, y + 0.42, -0.08, 0.07);
						k.mat(CommonTiles.LEATHER, 0xFF5A4438).box(x + 0.08, y + 0.05, -0.08, x + 0.12, y + 0.4, -0.06).box(x + 0.22, y + 0.05, -0.08, x + 0.26, y + 0.4, -0.06);
						x += 0.4;
					}
					case 3 -> {
						k.mat(CommonTiles.ROPE).hoop(x + 0.18, y + 0.05, -0.22, 0.14, 0.035, 10, 4, 1).hoop(x + 0.18, y + 0.11, -0.22, 0.13, 0.035, 10, 4, 1);
						x += 0.42;
					}
					default -> {
						for (int j = 0; j < 3; j++) {
							k.mat(CommonTiles.PAINT, k.pick(id * 3 + j + 60, Kit.PAINTS)).latheAt(x + 0.08 + j * 0.14, y, -0.24 + (j % 2) * 0.12, 7, 0.055, 0, 0.055, 0.17, 0, 0.17);
						}

						x += 0.48;
					}
				}
			}
		}
	}

	/** The rope way's basket on its two wheels (origin: the basket's floor; the cable 2.4 above it). */
	private static void basket(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).box(-0.7, 0.05, -0.7, 0.7, 0.12, 0.7);
		k.mat(HomeTiles.WICKER).box(-0.7, 0.12, -0.7, 0.7, 0.5, -0.64).box(-0.7, 0.12, 0.64, 0.7, 0.5, 0.7).box(-0.7, 0.12, -0.64, -0.64, 0.5, 0.64).box(0.64, 0.12, -0.64, 0.7, 0.5, 0.64);
		k.mat(CommonTiles.ROPE);

		for (int s = -1; s <= 1; s += 2) {
			for (int e = -1; e <= 1; e += 2) {
				k.bar(s * 0.66, 0.5, e * 0.66, 0, 2.1, 0, 0.018, 0.018, 4);
			}
		}

		k.mat(CommonTiles.IRON).box(-0.4, 2.1, -0.04, 0.4, 2.2, 0.04);

		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 0.32, 2.34, 0, 0, 90, 0).lathe(10, 0, -0.05, 0.14, -0.05, 0.1, 0, 0.14, 0.05, 0, 0.05).end();
		}
	}

	/** A wall that is none: boulders of painted sailcloth and plaster on a frame, 3.8 wide, 3.2 high, with a gap at its foot where the air comes through. */
	private static void falseWall(Kit k) {
		// (Its front is hidden by real stone; from behind one sees the props and the boards.)
		k.mat(CommonTiles.ROCK);
		k.surface(12, 10, (a, b) -> {
			double x = -1.95 + 3.9 * a;
			double y = 3.3 - 3.2 * b;
			double n = com.phiro.sabercraft.planet.Noise.hash((int) Math.round(a * 12), (int) Math.round(b * 10), 3, 455);
			return Kit.p(x, y, 0.1 + 0.42 * n);
		});
		k.mat(CommonTiles.WOOD_TAR);

		for (int i = 0; i < 4; i++) {
			k.box(-1.8 + i * 1.13, 0, -0.2, -1.66 + i * 1.13, 3.1, -0.06);
		}

		k.box(-1.8, 1.4, -0.24, 1.75, 1.55, -0.1);
	}
}
