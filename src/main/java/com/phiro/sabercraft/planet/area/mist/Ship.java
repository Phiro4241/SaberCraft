package com.phiro.sabercraft.planet.area.mist;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Door;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the old wooden ship the village grew round: it stands on props high over the ground, its belly hangs over the
 * forest of poles, by night its portholes look just over the fog. The hold is the village's parlour, the stern castle the
 * elder's house, the mast its lookout.
 */
final class Ship {
	/** Bow and stern (cells), the middle line, the deck's feet, the hold's feet, the quarterdeck's feet. */
	static final int BOW = 521;
	static final int STERN = 555;
	static final double Z = 391.5;
	static final int DECK = 79;
	static final int HOLD = 74;
	static final int QUARTER = 83;
	static final int MAST = 537;
	/** Where the stern castle begins. */
	static final int CASTLE = 546;
	private static final double HALF = 5.5;
	private static final double[] FORM = {0.10, 0.34, 0.57, 0.75, 0.87, 0.94, 0.98, 1.0, 1.0};

	private Ship() {
	}

	/** Half the ship's width at x and a height (70: the keel, 78: the deck), or below 0 outside. */
	static double half(int x, int y) {
		int i = Math.clamp(y - 70, 0, 8);
		double low = 78 - Math.min(y, 78);
		double from = BOW + low * 0.75 - Math.max(0, y - 78) * 0.7;
		double to = STERN + 1 - low * 0.3;
		double at = x + 0.5;

		if (at < from || at > to || y < 70) {
			return -1.0;
		}

		double bow = Math.min(1.0, (at - from) / 13.0);
		double stern = Math.max(0.0, (at - 545.0) / 11.0);
		return HALF * FORM[i] * Math.pow(Math.sin(bow * Math.PI / 2.0), 0.62) * (1.0 - 0.16 * stern * stern);
	}

	static boolean in(int x, int y, int z) {
		return Math.abs(z + 0.5 - Z) <= half(x, y);
	}

	private static boolean shell(int x, int y, int z) {
		return in(x, y, z) && (!in(x + 1, y, z) || !in(x - 1, y, z) || !in(x, y, z + 1) || !in(x, y, z - 1) || y < 78 && !in(x, y - 1, z));
	}

	/** Tarred planks in runs, mended with silver ones; below, where the sea grew, barnacles. */
	private static BlockState skin(int x, int y, int z) {
		int board = Math.floorDiv(x + (int) (Noise.hash(y, 1, z > Z ? 1 : 0, 71) * 9), 5);
		float h = Noise.hash(board, y, z > Z ? 1 : 0, 72);
		float g = Noise.hash(x, y, z, 73);

		if (y <= 72 && g < 0.3F + (72 - y) * 0.12F) {
			return g < 0.12F ? OsmaraBlocks.ALGAE_CRUST.state() : OsmaraBlocks.BARNACLE_STONE.state();
		}

		if (y == 77) {
			// The painted strake.
			return g < 0.2F ? OsmaraBlocks.DRIFTWOOD.full() : OsmaraBlocks.HULL_RED.state();
		}

		return h < 0.2F ? OsmaraBlocks.DRIFTWOOD.full() : OsmaraBlocks.BOATWOOD.full();
	}

	static void hull(Canvas c) {
		for (int x = BOW - 3; x <= STERN; x++) {
			for (int z = 384; z <= 398; z++) {
				for (int y = 70; y <= 78; y++) {
					if (!in(x, y, z)) {
						continue;
					}

					if (y == 78) {
						c.set(x, y, z, shell(x, y, z) ? Building.axis(MistKit.TAR, Direction.Axis.X) : MistKit.planks(81, true, 0.12F).at(x, y, z));
					} else if (y == HOLD - 1) {
						c.set(x, y, z, shell(x, y, z) ? skin(x, y, z) : MistKit.planks(82, true, 0.75F).at(x, y, z));
					} else if (shell(x, y, z)) {
						c.set(x, y, z, skin(x, y, z));
					} else {
						c.air(x, y, z);
					}
				}
			}
		}

		// The keel and the stem, a beam that shows.
		for (int x = BOW + 6; x <= STERN - 2; x++) {
			c.set(x, 69, 391, Building.axis(MistKit.WET, Direction.Axis.X));
		}

		for (int y = 69; y <= 82; y++) {
			int x = (int) Math.floor(BOW + Math.max(0, 78 - y) * 0.75 - Math.max(0, y - 78) * 0.7) - 1;
			c.set(x, y, 391, MistKit.TAR);
			c.set(x + 1, y, 391, MistKit.TAR);
		}

		// Ribs in the hold.
		for (int x = BOW + 6; x < CASTLE - 1; x += 4) {
			for (int y = HOLD; y <= 77; y++) {
				for (int s = -1; s <= 1; s += 2) {
					int z = (int) Math.floor(Z + s * (half(x, y) - 1.4));

					if (c.isAir(x, y, z)) {
						c.set(x, y, z, y == 77 ? OsmaraBlocks.BOATWOOD.stairs(s < 0 ? Direction.NORTH : Direction.SOUTH, true) : MistKit.TAR);
					}
				}
			}

			for (int z = 387; z <= 395; z++) {
				if (c.isAir(x, 77, z) && (x < 540 || z < 389 || z > 392)) {
					c.set(x, 77, z, Building.axis(MistKit.TAR, Direction.Axis.Z));
				}
			}
		}
	}

	/** The bulwark, higher at the bow, with its two gangways; the forecastle's little deck. */
	static void deck(Canvas c) {
		for (int x = BOW - 3; x < CASTLE; x++) {
			for (int z = 384; z <= 398; z++) {
				boolean rim = in(x, 78, z) && shell(x, 78, z);
				boolean gate = x >= 533 && x <= 535;

				if (rim && !gate) {
					c.set(x, DECK, z, Noise.hash(x, 79, z, 74) < 0.15F ? OsmaraBlocks.DRIFTWOOD.full() : OsmaraBlocks.BOATWOOD.full());

					if (x < 527) {
						c.set(x, DECK + 1, z, OsmaraBlocks.BOATWOOD.slab());
					}
				}
			}
		}

		// (The bow's two rails run on over the stem.)
		c.set(BOW - 1, DECK, 391, MistKit.TAR);
		c.set(BOW - 1, DECK + 1, 391, MistKit.TAR);
	}

	/** The stern castle: the elder's house, the quarterdeck on its roof. */
	static void castle(Canvas c, Style s) {
		Paint wall = MistKit.patched(75, OsmaraBlocks.BOATWOOD, OsmaraBlocks.HULL_TEAL, 0.12F);

		for (int x = CASTLE; x <= STERN; x++) {
			for (int z = 384; z <= 398; z++) {
				if (!in(x, 78, z)) {
					continue;
				}

				boolean edge = shell(x, 78, z) || x == CASTLE;

				for (int y = DECK; y < QUARTER - 1; y++) {
					if (edge) {
						c.set(x, y, z, wall.at(x, y, z));
					} else {
						c.air(x, y, z);
					}
				}

				c.set(x, QUARTER - 1, z, edge ? Building.axis(MistKit.TAR, x == CASTLE || x == STERN ? Direction.Axis.Z : Direction.Axis.X)
						: MistKit.planks(83, true, 0.2F).at(x, QUARTER - 1, z));

				if (edge && x > CASTLE) {
					c.set(x, QUARTER, z, OsmaraBlocks.BOATWOOD.full());
				}
			}
		}

		// The timbers at its corners, the door, the stern's windows in two rows, one on each side.
		for (int z : new int[] {386, 396}) {
			c.fill(CASTLE, DECK, z, CASTLE, QUARTER - 1, z, MistKit.TAR);
		}

		Building.door(c, Door.PLAIN, CASTLE, DECK, 393, Direction.WEST, s, 3);
		Building.window(c, Window.SMALL, CASTLE, DECK + 1, 389, Direction.WEST, s, 4);

		for (int z = 388; z <= 394; z++) {
			if (z != 391 && !c.open(STERN, DECK + 1, z)) {
				c.set(STERN, DECK, z, Blocks.GLASS_PANE);
				c.set(STERN, DECK + 1, z, Blocks.GLASS_PANE);
			}
		}

		for (int x : new int[] {549, 552}) {
			for (int out = -1; out <= 1; out += 2) {
				int z = (int) Math.floor(Z + out * (half(x, 78) - 0.5));
				Building.window(c, Window.SMALL, x, DECK + 1, z, out < 0 ? Direction.NORTH : Direction.SOUTH, s, 5);
			}
		}
	}

	/** What carries the ship: pairs of thick poles under the turn of her bilge, crossed by beams, some slanted. */
	static void cradle(Canvas c) {
		for (int x : new int[] {528, 534, 540, 546, 552}) {
			for (int s = -1; s <= 1; s += 2) {
				int z = 391 + s * 4;
				int y = 78;

				while (in(x, y, z) || in(x + 1, y, z)) {
					y--;
				}

				c.down(x, y, z, (px, py, pz) -> Decks.timber(px, py, pz, 88));
				c.down(x + 1, y, z, (px, py, pz) -> Decks.timber(px, py, pz, 89));
				int foot = c.top(x, 391 + s * 8, 66) - 1;
				c.line(x, y - 1, z, x, foot, 391 + s * 8, 0.5, (px, py, pz) -> Decks.timber(px, py, pz, 90));
			}

			for (int z = 386; z <= 396; z++) {
				if (c.open(x, 68, z)) {
					c.set(x, 68, z, Building.axis(MistKit.WET, Direction.Axis.Z));
				}
			}
		}
	}

	/** The mast with its hold for hands and the crow's nest; a broken foremast; the small one on the quarterdeck. */
	static void masts(Canvas c) {
		c.fill(MAST, HOLD, 391, MAST, 102, 391, MistKit.BEAM);
		MistKit.climb(c, "ladder_wood_2", MAST + 1, DECK, 391, Direction.EAST, 98);

		for (int x = MAST - 2; x <= MAST + 2; x++) {
			for (int z = 389; z <= 393; z++) {
				double d = Math.hypot(x - MAST, z - 391);

				if (d < 2.4 && (x != MAST || z != 391) && (x != MAST + 1 || z != 391)) {
					c.set(x, 98, z, d > 1.6 ? OsmaraBlocks.DRIFTWOOD.topSlab() : OsmaraBlocks.DRIFTWOOD.full());
				}
			}
		}

		// Ropes round it, a glass, something to sit on: whoever has the watch stays till morning.
		c.prop("railing_rope_2", 537.5, 99, 389.12, 0, 1);
		c.prop("railing_rope_2", 537.5, 99, 393.88, 180, 2);
		c.prop("railing_rope_2", 535.12, 99, 391.5, 90, 3);
		c.prop("railing_rope_2", 539.88, 99, 391.5, -90, 4);
		c.prop("telescope", 538.6, 99, 392.6, -50, 1);
		c.prop("cushions", 535.8, 99, 391.6, 0, 3);
		Building.lamp(c, "lantern", 538.7, 99, 389.6, 0, 1);
		c.mark("view.3", MAST - 0.6, 99, 390.2, 158);
		c.mark("mist.mast", MAST - 0.6, 99, 392.9, 20);

		c.fill(527, HOLD, 391, 527, 86, 391, MistKit.BEAM);
		c.fill(551, QUARTER, 391, 551, 95, 391, MistKit.BEAM);
	}
}
