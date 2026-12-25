package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.DockKit.AIR;
import static com.phiro.sabercraft.planet.area.town.DockKit.STONE;
import static com.phiro.sabercraft.planet.area.town.DockKit.WALL;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Phase 34: the dry dock itself: a chamber cut 6 deep into the shelf (its floor's feet at 80, the town at 86), with ledges as steps along its sides, a hall
 * driven into the hill in the north, a sill high over the sea floor in the east and two sliding gates on it, one of them stuck half way.
 */
final class DockBasin {
	/** The feet on the dock's floor, on the ledges, in the town. */
	static final int FLOOR = 80;
	static final int LEDGE = 83;
	static final int RIM = 86;

	private DockBasin() {
	}

	static void build(Canvas c) {
		mass(c);
		dig(c);
		ledges(c);
		hall(c);
		stairs(c);
		gates(c, false);
		sluices(c);
	}

	/** What carries dock and bastion out over the edge of the cliff: built up from the sea floor, thicker at its foot. */
	private static void mass(Canvas c) {
		for (int z = 209; z <= 250; z++) {
			for (int x = 326; x <= 350; x++) {
				int top = x <= 347 ? 79 : 0;
				boolean pier = z >= 211 && z <= 212 || z >= 224 && z <= 225 || z >= 237 && z <= 238 || z >= 249;

				if (x == 348) {
					top = pier ? 76 : 69;
				} else if (x == 349) {
					top = pier ? 72 : 65;
				} else if (x == 350 && pier) {
					top = 67;
				}

				if (top > 0) {
					c.down(x, top, z, WALL);

					// The buttresses end in slopes.
					if (x >= 348 && pier && c.isAir(x, top + 1, z)) {
						c.set(x, top + 1, z, OsmaraBlocks.QUAY.stairs(Direction.WEST));
					}
				}
			}
		}

		// Its outer skin, also where the cliff comes through.
		DockKit.face(c, 346, 58, 209, 347, 79, 250, WALL);
		DockKit.face(c, 326, 58, 249, 347, 84, 250, WALL);
	}

	private static void dig(Canvas c) {
		c.clear(302, FLOOR, 209, 351, 126, 242);
		// The rim in the west and the south.
		DockKit.level(c, 294, 209, 301, 248, RIM - 1, 126, DockKit.PROMENADE, WALL);
		DockKit.level(c, 302, 243, 330, 248, RIM - 1, 126, DockKit.PROMENADE, WALL);

		for (int x = 302; x <= 347; x++) {
			for (int z = 197; z <= 242; z++) {
				if (z >= 209 || x <= 335) {
					c.set(x, FLOOR - 1, z, DockKit.floor(x, z));
					c.set(x, FLOOR - 2, z, OsmaraBlocks.QUAY.full());
				}
			}
		}

		// Drains: along the hall, from there to the sill.
		for (int x = 306; x <= 346; x++) {
			c.set(x, FLOOR - 1, 209, x % 5 == 0 ? OsmaraBlocks.COBBLES_WET : OsmaraBlocks.GRATING);
			c.set(x, FLOOR - 1, 239, x % 7 == 3 ? OsmaraBlocks.COBBLES_WET : OsmaraBlocks.GRATING);
		}

		// The cut in the hill, west side and north side: dressed stone below, the living rock above.
		DockKit.face(c, 297, 80, 208, 337, 95, 208, STONE);
		DockKit.face(c, 297, 85, 206, 303, 103, 208, (x, y, z) -> y < 93 ? STONE.at(x, y, z) : null);
	}

	private static void ledges(Canvas c) {
		// West.
		c.fill(302, 78, 209, 305, LEDGE - 1, 234, WALL);
		c.fill(301, 78, 209, 301, RIM - 1, 248, WALL);
		c.fill(302, 78, 240, 309, RIM - 1, 244, WALL);
		// South.
		c.fill(323, 78, 240, 339, LEDGE - 1, 242, WALL);
		c.fill(323, 78, 243, 347, RIM - 1, 243, WALL);
		c.fill(310, 78, 245, 322, RIM - 1, 245, WALL);

		// Copings: a line of carved stone, worn, patched with plates.
		Paint coping = DockKit.COPING;
		c.fill(301, RIM - 1, 209, 301, RIM - 1, 234, coping);
		c.fill(305, LEDGE - 1, 209, 305, LEDGE - 1, 234, coping);
		c.fill(302, RIM - 1, 240, 309, RIM - 1, 240, coping);
		c.fill(310, RIM - 1, 245, 322, RIM - 1, 245, coping);
		c.fill(323, RIM - 1, 243, 339, RIM - 1, 243, coping);
		c.fill(323, LEDGE - 1, 240, 339, LEDGE - 1, 240, coping);
		c.fill(302, LEDGE - 1, 209, 304, LEDGE - 1, 234, (x, y, z) -> DockKit.floor(x + 9, z));
		c.fill(323, LEDGE - 1, 241, 339, LEDGE - 1, 242, (x, y, z) -> DockKit.floor(x, z + 7));

		// The way up for whatever has wheels or floats: along the south side, half a step on every block.
		for (int x = 310; x <= 322; x++) {
			int halves = RIM * 2 - (x - 309);
			int base = Math.floorDiv(halves, 2) - 1;

			for (int z = 240; z <= 244; z++) {
				boolean kerb = z == 240;
				c.fill(x, 78, z, x, base, z, WALL);
				c.clear(x, base + 1, z, x, 100, z);

				if (base >= FLOOR) {
					c.set(x, base, z, kerb ? OsmaraBlocks.QUAY_BLOCK.state() : DockKit.floor(x, z + 31));
				}

				if (kerb && base >= FLOOR - 1 && x < 321) {
					c.set(x, base + 1, z, OsmaraBlocks.QUAY.full());
				} else if (Math.floorMod(halves, 2) == 1) {
					c.set(x, base + 1, z, OsmaraBlocks.QUAY.slab());
				}
			}
		}
	}

	/** Four bays driven into the hill; between their piers one looks from the pad at the ship that is taken apart in there. */
	private static void hall(Canvas c) {
		for (int x = 304; x <= 335; x++) {
			int bay = Math.floorMod(x - 304, 10);
			boolean pier = bay < 2;
			// The arch over a bay.
			int off = pier ? 9 : Math.max(4 - (bay - 1), bay - 6);
			int arch = pier ? 0 : off >= 3 ? 89 : off == 2 ? 90 : 91;

			for (int z = 197; z <= 208; z++) {
				int ceiling = z >= 207 ? arch : z >= 199 ? 92 : 90;

				if (z < 207 && pier) {
					ceiling = 90;
				}

				if (ceiling > 0) {
					c.clear(x, FLOOR, z, x, ceiling, z);
				}

				if (z >= 207) {
					c.fill(x, Math.max(FLOOR, ceiling + 1), z, x, 94, z, pier && Noise.hash(x, 0, z, 9) < 2.0F ? STONE : STONE);
				} else if (pier) {
					// A rib of iron across.
					c.set(x, 91, z, OsmaraBlocks.HULL_RUST);
					c.set(x, 92, z, OsmaraBlocks.HULL_GREY);
				}
			}
		}

		// Walls and piers as the dock's.
		DockKit.face(c, 303, 80, 196, 336, 92, 196, WALL);
		DockKit.face(c, 303, 80, 197, 303, 92, 208, WALL);
		DockKit.face(c, 336, 80, 197, 337, 92, 208, WALL);

		for (int x = 304; x <= 334; x += 10) {
			c.fill(x, FLOOR, 206, x + 1, LEDGE - 1, 209, WALL);
			c.fill(x, LEDGE, 206, x + 1, LEDGE, 206, OsmaraBlocks.QUAY.stairs(Direction.SOUTH));
			c.fill(x, LEDGE, 209, x + 1, LEDGE, 209, OsmaraBlocks.QUAY.stairs(Direction.NORTH));
			c.fill(x, LEDGE, 207, x + 1, 88, 208, WALL);
			// Iron bands and brackets under the arches.
			c.fill(x, 88, 208, x + 1, 88, 208, OsmaraBlocks.HULL_RUST);
		}

		for (int x = 306; x <= 326; x += 10) {
			c.set(x, 88, 208, OsmaraBlocks.QUAY.stairs(Direction.WEST, true));
			c.set(x + 7, 88, 208, OsmaraBlocks.QUAY.stairs(Direction.EAST, true));
		}

		// A cornice over the arches, a gutter in it that broke.
		c.fill(302, 95, 209, 337, 95, 209, (x, y, z) -> Noise.hash(x, y, z, 3) < 0.1F ? null : OsmaraBlocks.QUAY.stairs(Direction.NORTH, true));
		c.fill(302, 95, 208, 337, 95, 208, OsmaraBlocks.QUAY);
	}

	private static void stairs(Canvas c) {
		// From the gate down to the pad, 5 wide.
		c.clear(302, FLOOR, 235, 309, 100, 239);
		DockKit.flight(c, 307, FLOOR, 239, Direction.WEST, 6, 5, OsmaraBlocks.QUAY, WALL);

		for (int x = 302; x <= 307; x++) {
			int y = RIM - 1 - (x - 302);
			// The cheek beside it: a stone one could sit on.
			c.fill(x, 78, 234, x, y, 234, WALL);
			c.set(x, y + 1, 234, OsmaraBlocks.QUAY.slab());
		}

		// Up to the ledges: iron ladders and a few steps.
		DockKit.flight(c, 308, FLOOR, 233, Direction.WEST, 3, 2, OsmaraBlocks.QUAY, WALL);
		c.fill(302, LEDGE, 232, 302, RIM - 1, 232, Canvas.facing(Blocks.LADDER, Direction.EAST));
		c.fill(331, FLOOR, 239, 331, LEDGE - 1, 239, Canvas.facing(Blocks.LADDER, Direction.NORTH));
		c.fill(331, LEDGE, 242, 331, RIM - 1, 242, Canvas.facing(Blocks.LADDER, Direction.NORTH));
	}

	/** The two leaves of the sea gate, 12 wide, 11 high. Open: the northern one in its slot but for its edge, the southern one stuck half way. */
	static void gates(Canvas c, boolean shut) {
		c.fill(344, FLOOR - 1, 203, 345, FLOOR - 1, 247, (x, y, z) -> z % 4 == 1 ? OsmaraBlocks.GRATING.state() : OsmaraBlocks.STEEL.full());

		if (shut) {
			c.clear(343, FLOOR, 213, 346, 92, 236);
			leaf(c, 213, 1);
			leaf(c, 225, -1);
		} else {
			leaf(c, 203, 1);
			leaf(c, 230, -1);
		}
	}

	/** One leaf from z0 on; {@code edge} 1: its leading edge in the south, -1: in the north. */
	private static void leaf(Canvas c, int z0, int edge) {
		for (int i = 0; i < 12; i++) {
			int z = z0 + i;
			int u = edge > 0 ? 11 - i : i;

			for (int v = 0; v <= 10; v++) {
				int y = FLOOR + v;
				float r = Noise.hash(z, y, 344, 91);
				boolean frame = u == 0 || u == 11 || v == 0 || v == 5 || v == 10;
				boolean low = v < 4;
				BlockState plate;

				if (u == 0) {
					plate = (v & 1) == 0 ? OsmaraBlocks.HULL_YELLOW.state() : OsmaraBlocks.IMP_HAZARD.state();
				} else if (frame) {
					plate = (r < 0.35F ? OsmaraBlocks.HULL_RUST : OsmaraBlocks.HULL_GREY).state();
				} else if (low) {
					plate = (r < 0.55F ? OsmaraBlocks.HULL_RUST : r < 0.62F ? OsmaraBlocks.BARNACLE_STONE : OsmaraBlocks.HULL_TEAL).state();
				} else {
					plate = (r < 0.14F ? OsmaraBlocks.HULL_RUST : r < 0.2F ? OsmaraBlocks.HULL_GREY : OsmaraBlocks.HULL_TEAL).state();
				}

				c.set(344, y, z, plate);
				c.set(345, y, z, plate);

				// Ribs on both sides, a girder half way up.
				if ((u == 1 || u == 4 || u == 7 || u == 10) && v < 10 && v != 0) {
					c.set(346, y, z, v == 9 ? OsmaraBlocks.STEEL.stairs(Direction.WEST) : v == 5 ? OsmaraBlocks.HULL_GREY.state() : OsmaraBlocks.HULL_RUST.state());
				} else if (v == 5) {
					c.set(346, y, z, OsmaraBlocks.STEEL.stairs(Direction.WEST));
					c.set(343, y, z, OsmaraBlocks.STEEL.stairs(Direction.EAST));
				}
			}

			c.set(344, FLOOR + 11, z, i % 4 == 2 ? OsmaraBlocks.STEEL.slab() : AIR);
		}
	}

	/** Under the sill the water went out: three mouths with bars, white with salt that ran from them. */
	private static void sluices(Canvas c) {
		for (int z : new int[] {218, 231, 243}) {
			Building.arch(c, 347, 69, z, Direction.EAST, 3, 4, 3, OsmaraBlocks.QUAY);
			c.fill(346, 69, z - 1, 346, 72, z + 1, (x, y, zz) -> c.isAir(x, y, zz) && !(zz == z + 1 && y < 71 && z == 231) ? DockKit.BARS : null);

			for (int y = 60; y < 69; y++) {
				for (int zz = z - 1; zz <= z + 1; zz++) {
					if (Noise.hash(z, y, zz, 5) < 0.75F - (69 - y) * 0.03F) {
						int x = 350;

						while (x > 346 && c.open(x, y, zz)) {
							x--;
						}

						if (x < 350) {
							c.set(x, y, zz, Noise.hash(z, y, zz, 6) < 0.5F ? OsmaraBlocks.SALT_DIRTY : OsmaraBlocks.SALT);
						}
					}
				}
			}
		}
	}
}
