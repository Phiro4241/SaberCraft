package com.phiro.sabercraft.planet.area.dusk;

import static com.phiro.sabercraft.planet.area.dusk.Plans.GROUND;
import static com.phiro.sabercraft.planet.area.dusk.Plans.LOW;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.fort.Works;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Phase 34: the way up the south face beside the rope: rungs, ledges, two caves, a tunnel that ends under the station. */
final class DuskCliff {
	private static final Paint ROCK = Works.rock(43);

	private DuskCliff() {
	}

	static void build(Canvas c) {
		int low = DuskGear.low(c);
		// From the landing to the foot of the first rungs.
		c.fill(680, low - 1, 124, 685, low - 1, 128, ROCK);
		c.clear(680, low, 124, 685, low + 3, 128);
		// The first cave: dry, somebody cooked here.
		cave(c, 678, 685, 80, 116, 123);
		// A shelf in the open, planks where the rock is gone, one of them missing; and one higher.
		shelf(c, 671, 682, 94, 119, 121, 676);
		shelf(c, 671, 684, 108, 117, 119, 679);
		// Too far to jump: a dry hole in the rock, west of the ledge.
		cave(c, 657, 664, 108, 109, 116);
		cave(c, 676, 684, 120, 113, 118);
		// Before the tunnel, and up to the edge.
		shelf(c, 665, 679, LOW, 114, 117, 673);
		c.clear(674, GROUND, 111, 676, GROUND + 2, 116);
		c.fill(674, GROUND - 1, 111, 676, GROUND - 1, 113, OsmaraBlocks.FORT_CONCRETE);
		// The rungs last: they cut through the floors.
		rungs(c, 682, 123, low, 79);
		rungs(c, 680, 117, 80, 93);
		c.clear(679, 94, 117, 681, 96, 119);
		c.fill(679, 93, 118, 681, 93, 118, ROCK);
		rungs(c, 672, 119, 94, 107);
		rungs(c, 681, 117, 108, 119);
		rungs(c, 677, 115, 120, 129);
		rungs(c, 675, 114, LOW, GROUND - 1);

		// The tunnel's mouth, its grate.
		c.fill(665, LOW, 113, 670, LOW + 3, 113, OsmaraBlocks.FORT_CONCRETE);
		c.clear(666, LOW, 113, 669, LOW + 2, 113);
		c.fill(666, LOW, 112, 669, LOW + 2, 112, Blocks.IRON_BARS);
	}

	/** Rungs up the rock: there is stone behind them, and room before their foot. */
	private static void rungs(Canvas c, int x, int z, int y0, int y1) {
		for (int y = y0; y <= y1; y++) {
			for (int px = x - 1; px <= x + 1; px++) {
				if (c.open(px, y, z - 1)) {
					c.set(px, y, z - 1, ROCK.at(px, y, z - 1));
				}
			}

			c.clear(x, y, z, x, y, y < y0 + 3 ? z + 1 : z);
		}

		c.clear(x, y1 + 1, z - 1, x, y1 + 3, z + 1);
		Building.ladder(c, x, y0, z, Direction.SOUTH, y1);

		if (c.open(x, y1, z - 1)) {
			c.set(x, y1, z - 1, ROCK.at(x, y1, z - 1));
		}
	}

	private static void cave(Canvas c, int x0, int x1, int y, int z0, int z1) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				double side = Math.min(x - x0, x1 - x) * 0.9 + 1.6 + Works.noise(x * 0.4, y, z * 0.4);
				double back = (z - z0) * 0.8 + 1.8;
				c.clear(x, y, z, x, y + (int) Math.min(3.4, Math.min(side, back)), z);
				c.set(x, y - 1, z, ROCK.at(x, y - 1, z));
			}
		}
	}

	/** A ledge along the face: rock where there is rock, planks on beams where there is none; {@code gap}: two cells one has to jump. */
	private static void shelf(Canvas c, int x0, int x1, int y, int z0, int z1, int gap) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean rock = !c.open(x, y - 1, z);
				c.clear(x, y, z, x, y + 2, z);

				if (rock) {
					c.set(x, y - 1, z, ROCK.at(x, y - 1, z));
				} else if (x != gap && x != gap + 1 && z < z1) {
					c.set(x, y - 1, z, OsmaraBlocks.DRIFTWOOD.topSlab());
				}
			}

			if ((x - x0) % 4 == 1 && c.isAir(x, y - 2, z0 + 1) && x != gap && x != gap + 1) {
				c.set(x, y - 2, z0, OsmaraBlocks.DRIFTWOOD.stairs(Direction.NORTH, true));
			}
		}
	}
}
