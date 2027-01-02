package com.phiro.sabercraft.planet.area.fort;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the stump of the old harbour light at the promontory's tip: broken off above its third floor, clasped by concrete and
 * crowned with a box of glass and steel (the captain's office); at its western foot a building with the stairs down to the cells.
 */
final class FortTower {
	static final double CX = 432.5;
	static final double CZ = 112.5;
	private static final Paint OLD = Works.old(61, 107);

	private FortTower() {
	}

	private static double angle(int x, int z) {
		return Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(z + 0.5 - CZ, x + 0.5 - CX))), 360);
	}

	private static double radius(int x, int z) {
		return Math.hypot(x + 0.5 - CX, z + 0.5 - CZ);
	}

	/** Whether an angle lies between two others, going up from the first. */
	private static boolean between(double a, double from, double to) {
		return from <= to ? a >= from && a <= to : a >= from || a <= to;
	}

	static void build(Canvas c) {
		foot(c);
		shaft(c);
		rooms(c);
		crown(c);
		gallery(c);
		front(c);
	}

	private static void foot(Canvas c) {
		for (int x = 423; x <= 441; x++) {
			for (int z = 103; z <= 121; z++) {
				double r = radius(x, z);

				if (r <= 8.0) {
					c.down(x, 104, z, OLD);
					c.set(x, 105, z, OsmaraBlocks.QUAY_BLOCK);
				} else if (r <= 9.0) {
					// A plinth of great quay stones.
					c.down(x, 105, z, Canvas.worn(3, 0.3F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.QUAY, OsmaraBlocks.BARNACLE_STONE));
				}
			}
		}
	}

	/** Plaster in the old bands of white and red, fallen off in patches. */
	private static final Paint BANDS = (x, y, z) -> {
		double gone = Works.noise(x * 0.17 + 40.0, y * 0.16, z * 0.17) + (y < 109 ? 0.5 : 0.0);

		if (gone > 0.22) {
			return OLD.at(x, y, z);
		}

		return (Math.floorMod(Math.floorDiv(y - 109, 4), 2) == 0 ? OsmaraBlocks.PLASTER_SAND : OsmaraBlocks.PLASTER_ROSE).state();
	};

	private static void shaft(Canvas c) {
		c.tube(CX, 106, CZ, 6.0, 8.0, 118, BANDS);

		// Where it broke: higher towards the sea.
		for (int x = 424; x <= 441; x++) {
			for (int z = 104; z <= 121; z++) {
				double r = radius(x, z);

				if (r > 6.0 && r <= 8.0) {
					double a = Math.toRadians(angle(x, z));
					double sea = Math.max(0.0, Math.cos(a - 0.45));
					double top = 118.6 + 9.6 * Math.pow(sea, 1.3) + 3.0 * Works.noise(Math.cos(a) * 2.6 + 3.0, r * 0.2, Math.sin(a) * 2.6);

					// (Its lamp room had windows all round: empty now, one looks through them from the office behind.)
					double pier = Math.abs(Math.floorMod((int) angle(x, z) + 14, 32) - 16.0);

					for (int y = 119; y <= top; y++) {
						if (r <= 7.0 || pier < 9.0 && y >= 119 && y <= 121) {
							continue;
						}

						c.set(x, y, z, y == 122 && pier < 9.0 ? OsmaraBlocks.QUAY.full() : BANDS.at(x, y, z));
					}

					if (top % 1.0 > 0.5 && c.isAir(x, (int) top + 1, z)) {
						c.set(x, (int) top + 1, z, OsmaraBlocks.MASONRY.slab());
					}
				}
			}
		}

		// Clasps of concrete with steel rings.
		for (int a : new int[] {200, 285, 20, 100}) {
			double cos = Math.cos(Math.toRadians(a));
			double sin = Math.sin(Math.toRadians(a));

			for (int y = 105; y <= 120; y++) {
				double out = y < 108 ? 10.2 : y < 118 ? 9.4 : 8.8;
				c.line(CX + cos * 7.6, y + 0.5, CZ + sin * 7.6, CX + cos * out, y + 0.5, CZ + sin * out, 0.75, Works.concrete(a));
			}
		}

		for (int y : new int[] {110, 117}) {
			c.tube(CX, y, CZ, 8.0, 8.8, y, Works.panels(y, true));
		}

		// Windows: narrow old ones over the sea.
		for (int a : new int[] {330, 60}) {
			for (int y : new int[] {108, 114}) {
				for (double r = 5.5; r < 9.5; r += 0.4) {
					int x = (int) Math.floor(CX + Math.cos(Math.toRadians(a)) * r);
					int z = (int) Math.floor(CZ + Math.sin(Math.toRadians(a)) * r);
					c.clear(x, y, z, x, y + 1, z);

					if (Math.abs(r - 7.1) < 0.3) {
						c.set(x, y, z, Blocks.GLASS_PANE);
						c.set(x, y + 1, z, Blocks.GLASS_PANE);
					}
				}
			}
		}
	}

	private static void rooms(Canvas c) {
		Paint boards = Canvas.worn(62, 0.14F, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD);

		for (int floor : new int[] {105, 111, 117}) {
			c.disc(CX, floor, CZ, 6.0, floor == 105 ? Canvas.worn(63, 0.2F, OsmaraBlocks.TILES_FLOOR, OsmaraBlocks.QUAY_BLOCK) : floor == 111 ? boards : FortWalls.METAL_FLOOR);
			c.cylinder(CX, floor + 1, CZ, 6.0, floor + 5, Canvas.mix(1, Blocks.AIR));
		}

		// Beams of the lower ceilings.
		for (int y : new int[] {110, 116}) {
			for (int z : new int[] {109, 112, 115}) {
				for (int x = 426; x <= 438; x++) {
					if (radius(x, z) <= 6.0) {
						c.set(x, y, z, com.phiro.sabercraft.planet.Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), Direction.Axis.X));
					}
				}
			}
		}

		// Stairs along the wall: the old stone ones, then steel.
		Works.curved(c, CX, CZ, 4.4, 6.0, 106, 112, 118, -140, OsmaraBlocks.QUAY, OsmaraBlocks.QUAY.topSlab());
		Works.curved(c, CX, CZ, 4.4, 6.0, 112, 118, 330, -140, OsmaraBlocks.STEEL, null);
	}

	/** The captain's box: glass between dark posts on the broken wall, a flat lid that stands out over it. */
	private static void crown(Canvas c) {
		for (int x = 423; x <= 442; x++) {
			for (int z = 103; z <= 122; z++) {
				double r = radius(x, z);
				double a = angle(x, z);

				if (r > 6.0 && r <= 7.0) {
					boolean post = Math.floorMod((int) a + 8, 30) < 8;

					for (int y = 118; y <= 122; y++) {
						if (c.isAir(x, y, z) || y == 118 && r <= 7.0) {
							c.set(x, y, z, y == 118 || post ? OsmaraBlocks.IMP_PANEL_DARK.state() : y == 122 ? OsmaraBlocks.IMP_PANEL.state() : Blocks.TINTED_GLASS.defaultBlockState());
						}
					}
				}

				boolean ruin = r > 7.0 && !c.isAir(x, 123, z);

				if (r <= 9.2 && !ruin && !(r > 8.0 && between(a, 325, 90))) {
					c.set(x, 123, z, r > 8.2 ? OsmaraBlocks.IMP_PANEL_DARK.state() : Works.concrete(66).at(x, 123, z));

					if (r > 7.0 && r <= 8.2 && c.isAir(x, 122, z)) {
						c.set(x, 122, z, OsmaraBlocks.STEEL.topSlab());
					}
				}

				if (r > 8.2 && r <= 9.2 && !between(a, 325, 90)) {
					c.set(x, 124, z, OsmaraBlocks.FORT.slab());
				}
			}
		}

		// A ring of lamps in the office's ceiling.
		for (int a = 0; a < 360; a += 45) {
			int x = (int) Math.floor(CX + Math.cos(Math.toRadians(a + 20)) * 3.6);
			int z = (int) Math.floor(CZ + Math.sin(Math.toRadians(a + 20)) * 3.6);
			c.set(x, 123, z, OsmaraBlocks.IMP_LIGHT);
		}

		Works.light(c, 432, 121, 112, 11);
		c.cylinder(CX, 124, CZ, 2.3, 125, Works.panels(67, true));
		c.set(432, 126, 112, OsmaraBlocks.STEEL.slab());
	}

	/** The old lamp keeper's gallery round it, half eaten by salt; on the yard's side a terrace on the building below. */
	private static void gallery(Canvas c) {
		for (int x = 421; x <= 443; x++) {
			for (int z = 101; z <= 124; z++) {
				double r = radius(x, z);
				double a = angle(x, z);

				if (r <= 8.0 || r > 10.3 || !between(a, 215, 55)) {
					continue;
				}

				float broken = Noise.hash(x, 111, z, 71);

				if (r > 8.8 && between(a, 335, 352) || r > 9.4 && broken < 0.12F) {
					continue;
				}

				if (c.isAir(x, 111, z) || r > 8.8) {
					c.set(x, 111, z, broken < 0.3F ? OsmaraBlocks.QUAY.full() : broken < 0.42F ? OsmaraBlocks.GRATING.state() : OsmaraBlocks.QUAY_BLOCK.state());
				}

				c.clear(x, 112, z, x, 114, z);

				if (r <= 9.3 && (x + z) % 3 == 0) {
					c.set(x, 110, z, OsmaraBlocks.QUAY.full());
				}

				if (r > 9.3 && broken > 0.24F) {
					c.set(x, 112, z, OsmaraBlocks.QUAY.fence);
				}
			}
		}

		// Its door into the captain's room, on the terrace.
		c.clear(424, 112, 112, 426, 114, 112);
		c.set(424, 115, 112, Blocks.CHISELED_NETHER_BRICKS);
	}

	/** The building at the yard's eastern side: the stair to the cells in its northern half, the light's old porch in its southern one. */
	private static void front(Canvas c) {
		Paint old = Works.old(68, 106);

		for (int x = 421; x <= 426; x++) {
			for (int z = 101; z <= 119; z++) {
				if (radius(x, z) > 8.0) {
					c.fill(x, 104, z, x, 110, z, old);
					c.set(x, 111, z, Canvas.worn(69, 0.2F, OsmaraBlocks.FORT_CONCRETE, OsmaraBlocks.GRATING, OsmaraBlocks.TILES_FLOOR).at(x, 111, z));
					c.clear(x, 112, z, x, 115, z);
				}
			}
		}

		Works.Face west = new Works.Face(c, 421, 119, Direction.NORTH, Direction.WEST);
		// (The casing stands in the wall's own line here: the yard keeps its width.)
		for (int i = 0; i <= 18; i++) {
			for (int y = 106; y <= 111; y++) {
				if (west.cased(i, y, 88, 0.42)) {
					west.set(i, y, 0, Works.concrete(70).at(421, y, 119 - i));
				}
			}

			west.set(i, 112, 0, i % 3 == 1 ? OsmaraBlocks.IMP_PANEL_DARK.state() : OsmaraBlocks.MASONRY.wall.defaultBlockState());
		}

		// The way down to the cells.
		c.fill(421, 106, 102, 421, 110, 104, OsmaraBlocks.IMP_PANEL_DARK);
		c.fill(421, 109, 103, 421, 109, 103, OsmaraBlocks.IMP_STRIP);
		c.clear(421, 106, 103, 424, 108, 103);
		c.fill(422, 105, 103, 424, 105, 103, OsmaraBlocks.IMP_FLOOR);

		cellStair(c);
		c.set(424, 107, 103, Blocks.AIR.defaultBlockState());
		c.fill(422, 110, 103, 423, 110, 110, OsmaraBlocks.FORT.topSlab());
		c.set(422, 111, 104, OsmaraBlocks.IMP_LIGHT);
		c.air(422, 110, 104);
		Works.light(c, 422, 108, 104, 10);

		// The porch: a door of the old light, a stone bench, the way in.
		c.clear(422, 106, 114, 424, 109, 118);
		c.fill(422, 105, 114, 424, 105, 118, OsmaraBlocks.TILES_FLOOR);
		c.clear(421, 106, 116, 421, 107, 116);
		com.phiro.sabercraft.planet.Building.arch(c, 421, 106, 116, Direction.WEST, 1, 2, 1, OsmaraBlocks.QUAY);
		c.clear(425, 106, 116, 428, 108, 116);
		c.fill(425, 105, 116, 428, 105, 116, OsmaraBlocks.TILES_FLOOR);
		Works.light(c, 423, 108, 116, 9);
	}

	/** The flight from the yard's level down to the cells' corridor (laid again after the corridor is cut). */
	static void cellStair(Canvas c) {
		for (int z = 104; z <= 110; z++) {
			// (The highest step is level with the yard, the lowest one stands on the corridor's floor: nobody has to jump.)
			int y = 210 - z;

			for (int x = 422; x <= 423; x++) {
				c.set(x, y - 2, z, OsmaraBlocks.QUAY_BLOCK);
				c.set(x, y - 1, z, OsmaraBlocks.QUAY.stairs(Direction.NORTH));
				c.clear(x, y, z, x, Math.max(y + 2, Math.min(109, y + 5)), z);
			}
		}
	}
}
