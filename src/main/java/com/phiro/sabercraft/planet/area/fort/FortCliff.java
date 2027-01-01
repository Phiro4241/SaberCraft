package com.phiro.sabercraft.planet.area.fort;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/** Phase 34: the seaward side of the fort: the landing pad out over the cliff, the old customs' path below the wall, the boat cave, the climb to the gallery. */
final class FortCliff {
	static final double PX = 432.5;
	static final double PZ = 135.5;
	private static final Paint ROCK = Works.rock(3);
	private static final Paint PLANKS = Canvas.worn(111, 0.3F, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD);

	private FortCliff() {
	}

	static void build(Canvas c) {
		pad(c);
		path(c);
		hoist(c);
		cave(c);
		climb(c);
		bastion(c);
	}

	// --- The landing pad -----------------------------------------------------------------------------

	private static void pad(Canvas c) {
		// The ramp from the yard, between two low walls.
		for (int x = 421; x <= 428; x++) {
			int half = x - 420;

			for (int z = 120; z <= 122; z++) {
				int y = 106 + (half - 1) / 2;
				c.down(x, y - 1, z, Works.concrete(112));
				c.clear(x, y, z, x, y + 4, z);
				c.set(x, y, z, half % 2 == 1 ? OsmaraBlocks.FORT.slab() : OsmaraBlocks.FORT.full());

				if (half % 2 == 0) {
					c.set(x, y, z, OsmaraBlocks.FORT_CONCRETE);
				}
			}

			int top = 106 + half / 2;
			c.down(x, top, 123, Works.concrete(113));
			c.set(x, top + 1, 123, x % 3 == 0 ? OsmaraBlocks.FORT_CONCRETE.state() : OsmaraBlocks.FORT.slab());

			if (x < 426) {
				c.down(x, top, 119, Works.concrete(113));
			}
		}

		c.fill(422, 106, 119, 425, 110, 119, Works.concrete(113));

		// The deck.
		for (int x = 420; x <= 445; x++) {
			for (int z = 120; z <= 147; z++) {
				double r = Math.hypot(x + 0.5 - PX, z + 0.5 - PZ);
				boolean neck = x >= 429 && x <= 435 && z >= 120 && z < 130;

				if (r <= 10.2 || neck) {
					boolean rim = !neck && r > 9.2;
					boolean line = Math.abs(r - 7.0) < 0.5;
					c.clear(x, 110, z, x, 114, z);
					c.set(x, 109, z, rim ? (Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(z + 0.5 - PZ, x + 0.5 - PX))), 30) < 9 ? OsmaraBlocks.IMP_HAZARD : OsmaraBlocks.IMP_PANEL_DARK).state() : line ? OsmaraBlocks.FORT_CONCRETE_STAINED.state()
							: Noise.hash(x, 1, z, 114) < 0.1F ? OsmaraBlocks.GRATING.state() : OsmaraBlocks.DECK_PLATE.state());

					if (r <= 9.4 && !neck) {
						boolean rib = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(z + 0.5 - PZ, x + 0.5 - PX))), 45) < 8 || r > 8.4 || r < 2.2;
						c.set(x, 108, z, rib ? OsmaraBlocks.FORT_CONCRETE.state() : OsmaraBlocks.STEEL.topSlab());
					} else if (neck) {
						c.down(x, 108, z, (a, y, b) -> y > 106 || (a == 429 || a == 435) && (Math.floorMod(b, 5) == 0 || y == 106 && Math.floorMod(b, 5) != 2) ? OsmaraBlocks.FORT_CONCRETE.state() : null);
					}
				}
			}
		}

		// Three struts, from the cliff to the deck's far side.
		c.line(425, 92, 126, 427, 107, 140, 1.5, Works.concrete(115));
		c.line(436, 86, 124, 437, 107, 141, 1.5, Works.concrete(115));
		c.line(441, 86, 121, 441, 107, 134, 1.2, Works.concrete(115));
		c.line(426, 98, 133, 437, 98, 133, 0.6, Works.panels(5, true));
		c.line(427, 98, 133, 432, 107, 135, 0.6, Works.panels(5, true));
		c.line(437, 98, 133, 433, 107, 135, 0.6, Works.panels(5, true));

		// A catwalk for the mechanics under it, with a hatch in the deck.
		c.fill(428, 103, 127, 436, 103, 129, OsmaraBlocks.GRATING);
		c.fill(431, 103, 130, 433, 103, 134, OsmaraBlocks.GRATING);
		c.clear(428, 104, 127, 436, 107, 129);
		c.clear(431, 104, 130, 433, 107, 134);
		Building.ladder(c, 432, 104, 134, Direction.NORTH, 109);
		c.fill(432, 104, 135, 432, 108, 135, OsmaraBlocks.IMP_PANEL_DARK);
		c.air(432, 110, 134);
		FortWalls.hatch(c, 432, 110, 134, Direction.NORTH);

		for (int x = 428; x <= 436; x += 8) {
			c.fill(x, 104, 127, x, 108, 127, OsmaraBlocks.IMP_PANEL_DARK);
		}

		// Its rim: posts and lamps; the side to the sea is open.
		for (int a = 0; a < 360; a += 30) {
			double cos = Math.cos(Math.toRadians(a));
			double sin = Math.sin(Math.toRadians(a));

			if (a >= 240 && a <= 300) {
				continue;
			}

			Building.lamp(c, "landing_light", PX + cos * 9.0, 110, PZ + sin * 9.0, 0, a % 60 == 0 ? 2 : 0);
		}
	}

	// --- Below the wall ------------------------------------------------------------------------------

	/** One stretch of the old path: planks on beams that stick in the rock, a rope along the outer side. */
	private static void planks(Canvas c, int x0, int y, int z0, int x1, int z1, double gone) {
		for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
			for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
				c.clear(x, y, z, x, y + 2, z);

				if (Noise.hash(x, y, z, 116) >= gone) {
					c.set(x, y - 1, z, PLANKS.at(x, y - 1, z));

					if ((x + z) % 4 == 0) {
						c.set(x, y - 2, z, Building.axis(Blocks.CRIMSON_STEM.defaultBlockState(), Direction.Axis.Z));
					}
				}
			}
		}
	}

	/**
	 * What shows from afar where the old path begins: the hoist of those who brought their goods up here at night, its lantern (somebody still fills it), what they left.
	 * It stands across the view from the wreck above the fort: from there one sees only grass otherwise.
	 */
	private static void hoist(Canvas c) {
		BlockState log = Blocks.WARPED_STEM.defaultBlockState();
		c.down(366, 106, 135, ROCK);
		c.fill(366, 107, 135, 366, 112, 135, log);
		c.fill(365, 113, 135, 371, 113, 135, Building.axis(log, Direction.Axis.X));
		c.set(367, 112, 135, OsmaraBlocks.BOATWOOD.stairs(Direction.WEST, true));
		Building.lamp(c, "lantern_hung", 368.5, 112, 135.5, 0, 0);
		c.prop("chain_hung", 370.5, 112, 135.5, 90, 1);
		c.prop("buoys_hung", 366.5, 109, 134.5, 180, 0);
		c.prop("crate_stack", 366.6, c.ground(366, 132) - 0.125, 132.4, 20, 1);
		c.prop("barrel", 362.1, c.ground(362, 134), 134.4, 0, 1);

		// Worn steps up to it from the road: nobody has to look for where one gets up here.
		for (int x = 363; x <= 364; x++) {
			c.set(x, 104, 132, OsmaraBlocks.QUAY.slab());

			for (int i = 0; i < 3; i++) {
				c.down(x, 103 + i, 133 + i, ROCK);
				c.set(x, 104 + i, 133 + i, OsmaraBlocks.QUAY.stairs(Direction.SOUTH));
				c.clear(x, 105 + i, 133 + i, x, 109 + i, 133 + i);
			}

			c.set(x, 106, 136, OsmaraBlocks.QUAY_BLOCK);
			c.clear(x, 107, 136, x, 110, 136);
		}
	}

	private static void path(Canvas c) {
		// From the plateau's edge down to the ledge under the wall: worn steps of the customs' men.
		int[][] ledge = {{368, 137}, {372, 138}, {378, 138}, {384, 138}, {389, 138}, {393, 138}};
		Building.stairs(c, OsmaraBlocks.QUAY, ROCK, null, 2, new int[] {364, 107, 136}, new int[] {369, 102, 136});

		for (int i = 0; i + 1 < ledge.length; i++) {
			for (int x = ledge[i][0]; x <= ledge[i + 1][0]; x++) {
				for (int z = 137; z <= 139; z++) {
					int y = 102;
					c.clear(x, y, z, x, y + 3, z);

					if (z < 139 || Noise.hash(x, 5, z, 117) < 0.55F) {
						c.set(x, y - 1, z, Noise.hash(x, 6, z, 118) < 0.3F ? OsmaraBlocks.QUAY_BLOCK : OsmaraBlocks.SHELFSTONE);
						c.set(x, y - 2, z, OsmaraBlocks.SHELFSTONE_DARK);
						c.set(x, y - 3, z, OsmaraBlocks.SHELFSTONE);
					}
				}
			}
		}

		// Where the ledge ends: a landing stage of planks, a ladder and a fallen flight down to the green terrace.
		planks(c, 393, 102, 137, 398, 138, 0.0);
		planks(c, 393, 102, 139, 398, 139, 0.3);
		Building.stilts(c, 394, 100, 137, 398, 139, 4, OsmaraBlocks.BOATWOOD, Blocks.CRIMSON_STEM.defaultBlockState());

		for (int y = 88; y <= 101; y++) {
			c.set(398, y, 136, ROCK.at(398, y, 136));
		}

		c.clear(398, 88, 138, 398, 90, 139);

		// The terrace: ground at 87, some steps down to the east.
		for (int x = 383; x <= 408; x++) {
			for (int z = 137; z <= 142; z++) {
				int land = c.land(x, z);

				if (land >= 80 && land <= 89 || x >= 396 && z <= 139) {
					c.fill(x, Math.min(land, 86), z, x, 86, z, ROCK);
					c.set(x, 87, z, Works.noise(x * 0.2, 1, z * 0.2) > 0.0 ? OsmaraBlocks.SALT_TURF : OsmaraBlocks.SHELFSTONE);
					c.clear(x, 88, z, x, 91, z);
				}
			}
		}

		c.air(398, 101, 137);
		// (It stands out over the planks, with a light beside it: one sees from the ledge where it goes down.)
		c.fill(398, 102, 136, 398, 103, 136, ROCK.at(398, 102, 136));
		Building.ladder(c, 398, 88, 137, Direction.SOUTH, 103);
		Building.lamp(c, "lantern", 399.5, 103, 137.5, 0, 1);

		// Round the corner on planks to the cave.
		planks(c, 408, 88, 136, 413, 137, 0.1);
		planks(c, 412, 88, 133, 414, 137, 0.1);
		planks(c, 414, 88, 130, 419, 133, 0.12);
		Building.stilts(c, 408, 86, 136, 413, 137, 5, OsmaraBlocks.BOATWOOD, Blocks.CRIMSON_STEM.defaultBlockState());
		Building.stilts(c, 415, 86, 132, 419, 133, 4, OsmaraBlocks.BOATWOOD, Blocks.CRIMSON_STEM.defaultBlockState());

		// And on from the cave to the eastern terrace under the light: here two fields are gone (one jumps), then it goes round the pad's strut.
		planks(c, 424, 88, 128, 427, 130, 0.08);
		planks(c, 430, 88, 127, 433, 129, 0.08);
		planks(c, 436, 88, 125, 437, 128, 0.0);
		planks(c, 433, 88, 129, 437, 131, 0.0);
		Building.stilts(c, 424, 86, 129, 427, 130, 3, OsmaraBlocks.BOATWOOD, Blocks.CRIMSON_STEM.defaultBlockState());
		Building.stilts(c, 430, 86, 128, 433, 129, 3, OsmaraBlocks.BOATWOOD, Blocks.CRIMSON_STEM.defaultBlockState());
		Building.stilts(c, 434, 86, 130, 437, 131, 3, OsmaraBlocks.BOATWOOD, Blocks.CRIMSON_STEM.defaultBlockState());

		// The mechanics' ladder up to the catwalk under the pad.
		c.fill(431, 87, 126, 431, 103, 126, OsmaraBlocks.IMP_PANEL_DARK);
		c.air(431, 103, 127);
		Building.ladder(c, 431, 88, 127, Direction.SOUTH, 103);
	}

	/** The customs' boat cave: a grotto in the cliff with a slip, davits, the drain's mouth at its back. */
	private static void cave(Canvas c) {
		for (int x = 413; x <= 427; x++) {
			for (int z = 120; z <= 131; z++) {
				for (int y = 87; y <= 96; y++) {
					double d = Math.hypot((x + 0.5 - 420.5) / 5.4, (z + 0.5 - 126.0) / 5.2);
					double h = 5.2 * Math.sqrt(Math.max(0.0, 1.0 - d * d)) + Works.noise(x * 0.3, y * 0.3, z * 0.3) * 1.3;

					if (d < 1.0 && y - 88 < h) {
						if (y >= 88) {
							c.air(x, y, z);
						} else {
							c.set(x, y, z, Noise.hash(x, y, z, 119) < 0.5F ? OsmaraBlocks.COBBLES_WET : OsmaraBlocks.BARNACLE_STONE);
						}
					}
				}
			}
		}

		// Its mouth, wide open to the south.
		for (int x = 418; x <= 424; x++) {
			for (int z = 128; z <= 133; z++) {
				c.clear(x, 88, z, x, 91 + (x > 419 && x < 423 ? 1 : 0), z);
				c.set(x, 87, z, z > 130 ? PLANKS.at(x, 87, z) : OsmaraBlocks.QUAY_BLOCK.state());
			}
		}

		// An arch of masonry round the drain.
		c.fill(415, 88, 122, 416, 90, 124, Works.old(120, 88));
		c.clear(415, 88, 123, 417, 89, 123);
		c.set(416, 90, 123, Blocks.CHISELED_NETHER_BRICKS);
		Works.light(c, 420, 91, 126, 6);
	}

	/** Up the promontory's tip: rungs, a ledge, a cargo net under the gallery. */
	private static void climb(Canvas c) {
		// The terrace at 86..88.
		for (int x = 437; x <= 443; x++) {
			for (int z = 118; z <= 127; z++) {
				int land = c.land(x, z);

				if (land >= 80 && land < 92) {
					c.fill(x, land, z, x, 87, z, ROCK);
					c.set(x, 87, z, Noise.hash(x, 2, z, 121) < 0.6F ? OsmaraBlocks.SALT_TURF : OsmaraBlocks.SHELFSTONE);
					c.clear(x, 88, z, x, 90, z);
				}
			}
		}

		// A chimney in the rock with iron rungs, 88 to 103.
		for (int y = 86; y <= 102; y++) {
			c.set(441, y, 117, ROCK.at(441, y, 117));
			c.set(440, y, 117, ROCK.at(440, y, 117));
			c.set(442, y, 117, ROCK.at(442, y, 117));
		}

		c.clear(441, 88, 118, 441, 105, 118);
		Building.ladder(c, 441, 88, 118, Direction.SOUTH, 102);

		for (int x = 438; x <= 443; x++) {
			for (int z = 107; z <= 117; z++) {
				double r = Math.hypot(x + 0.5 - FortTower.CX, z + 0.5 - FortTower.CZ);

				if (r > 9.0 && r < 11.6) {
					c.down(x, 102, z, ROCK);
					c.clear(x, 103, z, x, 106, z);
				}
			}
		}

		// The net: from the ledge up to the gallery, where its floor is broken.
		c.fill(441, 103, 110, 441, 110, 110, OsmaraBlocks.QUAY_BLOCK);
		c.clear(442, 103, 110, 442, 114, 110);
		Building.ladder(c, 442, 103, 110, Direction.EAST, 111);
		c.set(441, 111, 110, OsmaraBlocks.QUAY_BLOCK);
		c.air(441, 112, 110);
		c.air(441, 113, 110);
	}

	/** The sea bastion in the yard's north-eastern corner: an old battery with a new gun. */
	private static void bastion(Canvas c) {
		for (int x = 415; x <= 428; x++) {
			for (int z = 96; z <= 104; z++) {
				boolean in = z >= 96 + Math.max(0, x - 421) * 0.8 && Math.hypot(x + 0.5 - FortTower.CX, z + 0.5 - FortTower.CZ) > 9.0;

				if (!in || x >= 421 && z >= 101) {
					continue;
				}

				boolean edge = z - 1 < 96 + Math.max(0, x - 421) * 0.8;
				c.down(x, 104, z, Works.old(122, 96));
				c.set(x, 105, z, edge ? OsmaraBlocks.QUAY_BLOCK : Noise.hash(x, 1, z, 123) < 0.3F ? OsmaraBlocks.COBBLES : OsmaraBlocks.QUAY_BLOCK);
				c.clear(x, 106, z, x, 110, z);

				if (edge) {
					c.set(x, 106, z, OsmaraBlocks.MASONRY.full());

					if (x % 3 != 0) {
						c.set(x, 107, z, OsmaraBlocks.MASONRY.full());
					}
				}
			}
		}

		// The catwalk from the arcade's gallery to the terrace at the light.
		for (int x = 415; x <= 424; x++) {
			for (int z = 98; z <= 99; z++) {
				c.set(x, 111, z, x == 424 || x == 419 ? OsmaraBlocks.IMP_PANEL_DARK : OsmaraBlocks.GRATING);
			}
		}

		for (int z = 100; z <= 102; z++) {
			c.set(423, 111, z, OsmaraBlocks.GRATING);
			c.set(424, 111, z, OsmaraBlocks.GRATING);
		}

		c.fill(419, 106, 98, 419, 110, 98, Works.concrete(124));
		c.fill(424, 106, 99, 424, 110, 99, Works.concrete(124));
		c.set(418, 110, 98, OsmaraBlocks.FORT.stairs(Direction.EAST, true));
		c.set(420, 110, 98, OsmaraBlocks.FORT.stairs(Direction.WEST, true));

		// The yard's corner: a low wall between.
		c.fill(416, 106, 100, 416, 108, 100, Works.old(125, 106));
		c.fill(420, 106, 100, 420, 108, 100, Works.old(125, 106));
		c.fill(421, 106, 100, 421, 109, 100, Works.old(125, 106));
	}
}
