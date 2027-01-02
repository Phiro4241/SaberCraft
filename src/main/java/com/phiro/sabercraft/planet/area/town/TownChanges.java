package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.TownKit.G;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Loose;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.PropType;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: how the old half of the town looks at other times: held, dark, burnt, without its tower, on a feast day. */
final class TownChanges {
	private static final Set<String> LAMPS = Set.of("lamp_street", "lamp_double", "lamp_crook", "lamp_wall", "lamp_cage", "lantern", "lantern_hung", "span_lights");
	private static final Paint RUBBLE = Canvas.mix(501, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.MASONRY.block, OsmaraBlocks.HULL_RUST);
	/** From here up the tower falls (feet of the ringer's home, less one). */
	private static final int BREAK = G + 12;

	private TownChanges() {
	}

	/** Call it last: it looks for what the others placed. */
	static void build(Canvas c) {
		c.overlay("town.barricades", () -> barricades(c));
		lampsOut(c);
		c.overlay("town.damaged", () -> damaged(c));
		c.overlay("town.tower.cracked", () -> cracked(c));
		c.overlay("town.tower.breaks", () -> broken(c));
		c.overlay("town.tower.fallen", () -> fallen(c));
		c.overlay("town.festive", () -> festive(c));
	}

	private static void barricades(Canvas c) {
		int q = TownGround.SQUARE;
		// Across the main street, a gap at its side for one at a time.
		c.prop("barricade", 288.4, q, 236.6, 90, 0);
		c.prop("crate_stack", 288.6, q, 239.9, 80, 1);
		c.prop("sacks", 287.4, q, 239.4, 70, 0);
		c.prop("barrel", 287.6, q, 235.0, 0, 1);
		c.prop("lantern", 287.6, q + 1.0, 235.0, 0, 0);
		// Across the market's end: what was pushed there by the Force, the rest around and on top of it, a gap at its side here, too.
		c.prop("crate_imperial", 301.4, G, 263.0, 90, 1);
		c.prop("wardrobe", 301.4, G, 264.55, -90, 0);
		c.prop("stove_iron_off", 301.4, G, 265.85, -90, 0);
		c.prop("anchor", 302.5, G, 267.2, -90, 0);
		c.prop("barricade", 302.65, G, 264.3, 92, 1);
		c.prop("crate_wood", 301.3, G, 267.1, 10, 0);
		c.prop("crate_small", 301.4, G + 0.87, 267.1, 30, 1);
		c.prop("sacks", 300.1, G, 267.2, 90, 2);
		c.prop("tarp_heap", 299.75, G, 264.1, 90, 1);
		// What stands ready behind them.
		c.prop("bucket", 286.6, q, 240.8, 0, 1);
		c.prop("bucket", 286.0, q, 241.2, 40, 1);
		c.prop("gas_bottles", 297.4, G, 262.2, 90, 0);
		c.prop("oars", 279.8, q, 243.2, 180, 0);
	}

	/** Every lamp in the open gets its dead twin; the six one can light again have an overlay each. */
	private static void lampsOut(Canvas c) {
		List<OsmaraMap.Prop> all = c.props();

		for (int i = 0; i < TownLife.LAMPS.length; i++) {
			int n = i;
			c.overlay("town.lamp." + (i + 1) + ".out", () -> {
				for (OsmaraMap.Prop p : all) {
					if (isLamp(p, n)) {
						out(c, p);
					}
				}
			});
		}

		c.overlay("town.lamps.out", () -> {
			for (OsmaraMap.Prop p : all) {
				boolean six = false;

				for (int i = 0; i < TownLife.LAMPS.length; i++) {
					six |= isLamp(p, i);
				}

				if (LAMPS.contains(p.type().id) && !six && !c.indoors(p.x(), p.y() + 0.5, p.z())) {
					out(c, p);
				} else if (p.type().id.equals("wheel_chandelier") && !c.indoors(p.x(), p.y() - 1.0, p.z())) {
					// (The great wheel over the market was let down and carried off: only its chain hangs there.)
					BlockPos cell = BlockPos.of(p.cell());
					TownKit.gone(c, cell.getX() - 1, cell.getY() - 4, cell.getZ() - 1, cell.getX() + 1, cell.getY(), cell.getZ() + 1);
				}
			}
		});
	}

	private static boolean isLamp(OsmaraMap.Prop p, int n) {
		double[] at = TownLife.LAMPS[n];
		return p.type().id.startsWith("lamp_") && Math.abs(p.x() - at[0]) < 0.01 && Math.abs(p.z() - at[2]) < 0.01 && Math.abs(p.y() - at[1]) < 0.01;
	}

	/** Puts a lamp out: its light goes, its cell lets it go, the dead twin hangs on the cell beside. */
	private static void out(Canvas c, OsmaraMap.Prop p) {
		BlockPos cell = BlockPos.of(p.cell());
		boolean line = p.type().id.equals("span_lights");
		int wide = line ? 8 : 1;
		int low = line ? 3 : 1;

		for (int x = cell.getX() - wide; x <= cell.getX() + wide; x++) {
			for (int z = cell.getZ() - wide; z <= cell.getZ() + wide; z++) {
				for (int y = cell.getY() - low; y <= cell.getY() + (line ? 3 : 4); y++) {
					if (c.get(x, y, z).is(Blocks.LIGHT) && (!line || near(p, x + 0.5, z + 0.5)) && !c.indoors(x + 0.5, y + 0.5, z + 0.5)) {
						c.set(x, y, z, TownKit.AIR);
					}
				}
			}
		}

		c.unhang(cell, prop -> prop == p);
		c.prop(PropType.of(p.type().id + "_off"), p.x(), p.y(), p.z(), p.yaw(), p.variant());
	}

	/** Whether a point lies under a string of lamps (its yaw: the way it goes). */
	private static boolean near(OsmaraMap.Prop p, double x, double z) {
		double a = Math.toRadians(p.yaw());
		double dx = x - p.x();
		double dz = z - p.z();
		return Math.abs(-Math.sin(a) * dx + Math.cos(a) * dz) < 1.0 && Math.abs(Math.cos(a) * dx + Math.sin(a) * dz) < 8.0;
	}

	/** Takes a stall away with everything on and round it, and leaves what burns down to. */
	private static void burntStall(Canvas c, int bay, int side, int seed) {
		double along = MarketWhale.along(bay) + MarketWhale.every() / 2.0;
		double[] p = MarketPlace.beside(along, side, 4.2);
		int x = (int) Math.floor(p[0]);
		int z = (int) Math.floor(p[1]);
		TownKit.gone(c, x - 2, G, z - 2, x + 2, G + 2, z + 2);
		scorch(c, p[0], p[1], 2.6, seed);
		c.prop("stall_burnt", p[0], G, p[1], (float) p[2], seed);
		double[] beside = MarketPlace.beside(along + 1.9, side, 3.4);
		c.prop("rubble", beside[0], G, beside[1], seed * 40, seed);
	}

	/** Soot on the ground round a point: black in the middle, only dirty at the rim. */
	private static void scorch(Canvas c, double cx, double cz, double radius, int seed) {
		Paint black = Canvas.mix(seed, Blocks.BLACKSTONE, Blocks.BLACKSTONE, Blocks.CRACKED_NETHER_BRICKS);
		Paint dirty = Canvas.mix(seed + 1, Blocks.BLACKSTONE, OsmaraBlocks.SHELFSTONE_DARK, Blocks.CRACKED_NETHER_BRICKS, OsmaraBlocks.COBBLES_WET);

		for (int x = (int) Math.floor(cx - radius); x <= cx + radius; x++) {
			for (int z = (int) Math.floor(cz - radius); z <= cz + radius; z++) {
				double d = Math.hypot(x + 0.5 - cx, z + 0.5 - cz) / radius + Noise.hash(x, 2, z, seed + 502) * 0.35;

				if (d >= 1.0) {
					continue;
				}

				for (int y = G + 3; y >= G - 2; y--) {
					BlockState state = c.get(x, y, z);

					if (OsmaraBlocks.cubeOf(state) != null || state.is(Blocks.NETHER_BRICKS) || state.is(Blocks.END_STONE_BRICKS)) {
						c.set(x, y, z, (d < 0.45 ? black : dirty).at(x, y, z));
						break;
					}
				}
			}
		}
	}

	/** A hole blown into walls or a roof: a ragged ball of air, soot round it. */
	private static void hole(Canvas c, double cx, double cy, double cz, double radius, int seed) {
		Paint burnt = TownKit.burnt(seed);

		for (int x = (int) Math.floor(cx - radius - 2); x <= cx + radius + 2; x++) {
			for (int y = (int) Math.floor(cy - radius - 2); y <= cy + radius + 2; y++) {
				for (int z = (int) Math.floor(cz - radius - 2); z <= cz + radius + 2; z++) {
					double d = Math.sqrt((x + 0.5 - cx) * (x + 0.5 - cx) + (y + 0.5 - cy) * (y + 0.5 - cy) + (z + 0.5 - cz) * (z + 0.5 - cz)) + Noise.hash(x, y, z, seed + 503) * 1.1;
					BlockState state = c.get(x, y, z);

					if (state.isAir() || state.is(Blocks.LIGHT) || OsmaraBlocks.anchor(state) || state.is(Blocks.BARRIER)) {
						continue;
					}

					if (d < radius) {
						c.set(x, y, z, TownKit.AIR);
					} else if (d < radius + 0.9 && Noise.hash(x, y, z, seed + 504) < 0.6F && !c.open(x, y, z)) {
						c.set(x, y, z, burnt.at(x, y, z));
					}
				}
			}
		}
	}

	/** After the night of the landing: three stalls burnt, two sails gone, holes in four houses, rubble one has to walk round. */
	private static void damaged(Canvas c) {
		burntStall(c, 2, -1, 1);
		burntStall(c, 3, -1, 2);
		burntStall(c, 7, 1, 3);

		// Two sails burnt off their ribs: only their cells know it.
		for (OsmaraMap.Prop p : c.props()) {
			if (p.type().id.equals("whale_sail") && (p.variant() == 4 || p.variant() == 8 || p.variant() == 13)) {
				BlockPos cell = BlockPos.of(p.cell());
				c.set(cell.getX(), cell.getY(), cell.getZ(), TownKit.NOTHING);
			}
		}

		// (The strings of lamps that hung on that cloth went with it.)
		for (int[] cell : new int[][] {{273, 92, 253}, {275, 92, 258}, {278, 93, 259}}) {
			c.set(cell[0], cell[1], cell[2], TownKit.NOTHING);
		}

		// The net maker's corner, the sisters' roof, the cantina's front, the gate house.
		hole(c, 289.5, G + 7.0, 251.0, 2.6, 11);
		c.set(288, 92, 249, TownKit.NOTHING);
		c.prop("rubble_big", 290.8, G, 254.4, 40, 1);
		hole(c, 301.0, G + 6.0, 254.0, 2.4, 12);
		c.prop("rubble", 301.4, G, 257.6, 0, 4);
		hole(c, 303.4, G + 7.4, 275.0, 2.6, 13);
		c.prop("rubble_big", 303.2, G, 271.4, 100, 2);
		hole(c, 281.0, G + 10.4, 272.0, 2.2, 14);
		c.prop("rubble", 282.4, G, 271.8, 60, 5);
		scorch(c, 293.0, 266.0, 2.6, 21);
		scorch(c, 283.0, 260.4, 2.0, 22);
		scorch(c, 299.0, 263.0, 2.2, 23);
		scorch(c, 283.6, 239.6, 2.4, 24);
		scorch(c, 276.0, 243.6, 1.8, 25);
		c.prop("rubble", 283.8, TownGround.SQUARE, 241.6, 20, 6);
		c.prop("driftwood_big", 294.0, G, 267.2, 30, 1);
		c.prop("scrap_heap", 296.4, G, 262.0, 70, 9);
		c.prop("campfire", 299.2, G, 267.0, 0, 0);
		c.prop("bucket", 286.2, G, 261.0, 80, 3);
		c.prop("bucket", 287.0, G, 260.2, 10, 1);
		c.prop("crate_open", 281.6, G, 262.6, 120, 4);
	}

	/** The tower without its head: open walls above the stair, the bow of the spire across the square's edge, the bell where it struck. */
	private static void fallen(Canvas c) {
		broken(c);

		// The point of the spire: a boat again, hanging from the stump over the landing; one goes up to the hill under its keel.
		double[] from = {260.4, BREAK + 2.6, 247.5};
		double[] to = {261.4, G + 9.6, 233.6};

		for (int x = 256; x <= 266; x++) {
			for (int y = G + 7; y <= BREAK + 7; y++) {
				for (int z = 232; z <= 248; z++) {
					double t = Math.clamp((from[2] - z - 0.5) / (from[2] - to[2]), 0.0, 1.0);
					double w = 0.35 + 2.75 * Math.pow(1.0 - t, 0.6);
					double dx = x + 0.5 - from[0] - (to[0] - from[0]) * t;
					double dy = y + 0.5 - from[1] - (to[1] - from[1]) * t;
					// (A boat's section, turned: round below, open above, one side stove in.)
					double d = Math.hypot(dx, dy * (dy > 0 ? 1.25 : 1.0)) / w;

					if (d > 1.0 || (w > 1.1 && d < 1.0 - 1.05 / w) || dy > w * 0.45 || !open(c, x, y, z) || (dx > 0 && Noise.hash(x, y, z, 524) < 0.22F)) {
						continue;
					}

					c.set(x, y, z, Noise.hash(x, y / 2, z, 525) < 0.16F ? OsmaraBlocks.HULL_RUST.state() : Noise.hash(x, y, z / 3, 526) < 0.3F ? OsmaraBlocks.DRIFTWOOD.full() : OsmaraBlocks.BOATWOOD.full());
				}
			}
		}

		// What came down: against the tower's foot, at the stairs, behind the corner. All ways stay open.
		heap(c, 264.8, 241.6, 1.4, 2.4, 521);
		heap(c, 270.4, 236.4, 1.8, 1.7, 522);
		heap(c, 262.6, 255.6, 2.4, 2.2, 523);
		heap(c, 274.9, 242.9, 1.6, 1.5, 527);
		c.prop("bell_great_fallen", 280.5, TownGround.SQUARE, 237.4, 30, 0);
		c.prop("rubble", 278.4, TownGround.SQUARE, 239.4, 200, 3);
		c.prop("rubble_big", 268.2, TownGround.SQUARE, 233.4, 200, 3);
		c.prop("rubble", 266.6, TownGround.SQUARE, 235.6, 50, 7);
		c.prop("rubble", 277.2, TownGround.SQUARE, 241.6, 120, 8);
		c.prop("rubble", 262.0, G, 258.6, 10, 9);
		c.prop("rubble", 272.6, TownGround.SQUARE, 239.6, 310, 2);
		c.prop("rubble", 268.0, TownGround.SQUARE, 239.6, 80, 5);
		c.prop("rubble", 272.0, TownGround.SQUARE, 244.4, 150, 4);
		c.prop("rubble", 275.0, TownGround.SQUARE, 236.0, 20, 6);
	}

	/** Where the charge at its back has torn the shaft open: from the stair one looks out through it, over what is left of the wall. */
	private static void cracked(Canvas c) {
		for (int x = 251; x <= 260; x++) {
			for (int z = 251; z <= 260; z++) {
				double out = Math.max(Math.max(Math.abs(x - 260.0), Math.abs(z - 250.0)), (Math.abs(x - 260.0) + Math.abs(z - 250.0)) * 0.72);

				if (out <= 4.1 || out > 6.2) {
					continue;
				}

				for (int y = TownGround.SQUARE + 4; y <= TownGround.SQUARE + 9; y++) {
					double d = Math.hypot(Math.hypot(x + 0.5 - 257.0, z + 0.5 - 254.0), (y + 0.5 - 93.4) * 0.8) + (Noise.hash(x, y, z, 541) - 0.5) * 0.9;

					if (d < 2.1) {
						c.set(x, y, z, TownKit.AIR);
					} else if (d < 2.7 && !OsmaraBlocks.anchor(c.get(x, y, z)) && c.get(x, y, z).isSolidRender()) {
						c.set(x, y, z, Noise.hash(x, y, z, 542) < 0.5F ? OsmaraBlocks.MASONRY.slab() : OsmaraBlocks.HULL_RUST.state());
					}
				}
			}
		}
	}

	/** The tower without its head, open walls above the stair. */
	private static void broken(Canvas c) {
		int cx = 260;
		int cz = 250;

		for (int x = cx - 9; x <= cx + 13; x++) {
			for (int z = cz - 9; z <= cz + 9; z++) {
				double edge = BREAK + Noise.hash(x / 2, 1, z / 2, 511) * 5.0 - (x > cx ? 2.0 : 0.0);

				for (int y = BREAK - 3; y <= BREAK + 46; y++) {
					// (The skull and the planks behind it stay.)
					if (y < edge || x >= 268 || Math.hypot(x + 0.5 - 260.5, z + 0.5 - 250.5) > 9.0 + Math.max(0, x - cx) * 0.4) {
						continue;
					}

					BlockState state = c.get(x, y, z);

					if (state.isAir()) {
						continue;
					}

					c.set(x, y, z, OsmaraBlocks.anchor(state) ? TownKit.NOTHING : TownKit.AIR);
				}
			}
		}

		c.set(260, 107, 248, TownKit.NOTHING);
		Loose.clear(c, cx - 12, BREAK - 6, cz - 12, cx + 7, BREAK + 12, cz + 12, false, TownKit.AIR);
	}

	private static boolean open(Canvas c, int x, int y, int z) {
		BlockState state = c.get(x, y, z);
		return state.isAir() || state.is(Blocks.LIGHT);
	}

	/** A heap of stones. */
	private static void heap(Canvas c, double cx, double cz, double radius, double high, int seed) {
		for (int x = (int) Math.floor(cx - radius); x <= cx + radius; x++) {
			for (int z = (int) Math.floor(cz - radius); z <= cz + radius; z++) {
				double d = Math.hypot(x + 0.5 - cx, z + 0.5 - cz) / radius;
				double h = high * (1.0 - d) + (Noise.hash(x, 1, z, seed) - 0.5) * 1.4;

				if (d >= 1.0 || h < 0.3) {
					continue;
				}

				int y = c.top(x, z, G + 8) + 1;

				for (int k = 0; k < (int) h; k++) {
					if (open(c, x, y + k, z)) {
						c.set(x, y + k, z, RUBBLE.at(x, y + k, z));
					}
				}

				if (h - (int) h > 0.4 && open(c, x, y + (int) h, z)) {
					c.set(x, y + (int) h, z, OsmaraBlocks.MASONRY.slab());
				}
			}
		}
	}

	/** A morning when everybody has carried their table out. */
	private static void festive(Canvas c) {
		int q = TownGround.SQUARE;

		for (int i = 0; i < 4; i++) {
			double x = 270.2 + i * 3.0;
			c.prop("table_long", x, q, 242.4, 0, i);
			c.prop("bench_wood", x - 0.3, q, 243.4, 180, i);
			c.prop("bench_wood", x + 0.2, q, 241.4, 0, i + 1);
			c.prop(i % 2 == 0 ? "meal" : "fish_plate", x - 0.6, q + 0.77, 242.3, 10 * i, i);
			c.prop(i % 2 == 0 ? "soup_pot" : "fruit_bowl", x + 0.1, q + 0.77, 242.4, 0, i);
			c.prop("cups", x + 0.8, q + 0.77, 242.5, 40 * i, i);
		}

		// Cloth from house to house, paper lanterns lower than usual, a carpet before the board.
		Building.span(c, "span_flags", 263.98, q + 6.4, 246.3, 281.0, q + 5.0, 243.6, 0);
		Building.span(c, "span_flags", 273.0, q + 6.6, 228.8, 282.4, q + 5.4, 243.0, 4);
		Building.span(c, "span_flags", 283.0, q + 5.6, 228.6, 284.6, q + 5.0, 242.6, 9);
		Building.span(c, "span_flags", 261.8, q + 9.0, 233.7, 272.4, q + 8.0, 229.0, 11);
		Building.lights(c, 266.4, q + 5.2, 248.6, 276.2, q + 4.6, 236.4, 1, 12);
		Building.lights(c, 276.8, q + 4.6, 236.4, 286.8, q + 5.0, 243.4, 1, 12);
		Building.span(c, "span_flags", 281.8, G + 7.0, 273.4, 285.8, G + 7.6, 277.0, 2);
		Building.span(c, "span_flags", 279.2, G + 6.0, 252.4, 283.0, G + 6.6, 269.6, 6);
		Building.span(c, "span_flags", 290.4, G + 5.8, 256.8, 288.0, G + 6.2, 270.4, 13);
		Building.span(c, "span_flags", 297.8, G + 5.2, 258.6, 297.4, G + 5.4, 270.0, 3);
		c.prop("rug_big", 274.0, q, 239.2, 5, 0);
		c.prop("music_drum", 280.2, q, 238.0, 0, 0);
		c.prop("music_drum", 281.0, q, 238.6, 60, 1);
		c.prop("lute", 279.6, q, 238.8, 20, 1);
		c.prop("shell_big", 272.6, q, 236.0, 40, 1);
		c.prop("planter", 270.4, q, 240.6, 90, 1);
		c.prop("planter", 283.6, q, 243.4, 0, 1);
		c.prop("table_long", 290.4, G, 262.0, 84, 2);
		c.prop("bread", 290.4, G + 0.77, 261.6, 0, 1);
		c.prop("cups", 290.5, G + 0.77, 262.6, 0, 0);
		c.prop("bench_wood", 291.4, G, 262.0, 96, 0);
	}
}
