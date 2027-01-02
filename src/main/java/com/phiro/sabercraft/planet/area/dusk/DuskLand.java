package com.phiro.sabercraft.planet.area.dusk;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.dusk.Soft.Plan;
import com.phiro.sabercraft.planet.area.fort.Works;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: the ridge: a levelled plateau, foundations, bare rock with snow the wind has left, a paved way round the buildings. */
final class DuskLand {
	private DuskLand() {
	}

	/** Levels the ground where the station stands and gives it foundations down to the rock. */
	static void ground(Canvas c) {
		for (int x = 596; x < 768; x++) {
			for (int z = 0; z < 136; z++) {
				int land = c.land(x, z);
				double out = Plans.outside(x, z);
				double bed = 139.0;

				if (Plans.PAD.cell(x, z) < 1.0) {
					c.clear(x, Plans.GROUND, z, x, Math.max(Plans.GROUND, land + 3), z);
					continue;
				}

				if (out < 0.0) {
					c.clear(x, Plans.GROUND, z, x, Math.max(Plans.GROUND, land + 3), z);

					for (int y = Math.min(land, 138) - 2; y <= 139; y++) {
						c.set(x, y, z, OsmaraBlocks.FORT_CONCRETE);
					}

					continue;
				}

				if (out < 7.0 && land > 132) {
					// Level near the walls, then in steps into the slope.
					double t = Math.max(0.0, out - 4.5) / 2.5;
					int y = (int) Math.round(bed + (land - bed) * t);

					if (y < land) {
						c.clear(x, y + 1, z, x, land + 3, z);
					}

					for (int yy = land; yy <= y; yy++) {
						c.set(x, yy, z, Works.rock(41).at(x, yy, z));
					}

					c.set(x, y, z, paved(c, x, y, z, out));
				} else if (land > 100 && land < 158) {
					c.set(x, land, z, bare(c, x, land, z));
				}
			}
		}
	}

	private static BlockState paved(Canvas c, int x, int y, int z, double out) {
		float r = c.random(x, y, z, 11);

		if (out > 3.4 || r < 0.08F) {
			return bare(c, x, y, z);
		}

		return (r < 0.2F ? OsmaraBlocks.FORT_CONCRETE_STAINED : OsmaraBlocks.FORT_CONCRETE).state();
	}

	/** Bare rock; snow lies where the wind drops it. */
	static BlockState bare(Canvas c, int x, int y, int z) {
		double lee = Works.noise(x * 0.055 + 3.0, 1.7, z * 0.055) + 0.35 * Works.noise(x * 0.21, 8.0, z * 0.21);
		double slope = Math.abs(c.land(x + 1, z) - c.land(x - 1, z)) + Math.abs(c.land(x, z + 1) - c.land(x, z - 1));

		if (lee > 0.12 + slope * 0.08 && y > 128) {
			return Blocks.SNOW_BLOCK.defaultBlockState();
		}

		return Works.rock(42).at(x, y, z);
	}

	/** Snow on the ground (thin, thicker against walls and in hollows). After everything else outside. */
	static void snow(Canvas c) {
		for (int x = 597; x < 767; x++) {
			for (int z = 1; z < 135; z++) {
				int y = c.top(x, z) + 1;
				BlockState under = c.get(x, y - 1, z);

				if (y < 130 || y > 172 || !c.isAir(x, y, z) || !(under.is(Blocks.SNOW_BLOCK) || OsmaraBlocks.cubeOf(under) != null) || Plans.PAD.cell(x, z) < 0.5 || DuskGear.swept(x, z)) {
					continue;
				}

				double lee = Works.noise(x * 0.09 + 13.0, 3.1, z * 0.09) + 0.4 * Works.noise(x * 0.33, 5.0, z * 0.33);
				boolean wall = !c.open(x + 1, y, z) || !c.open(x, y, z + 1) || !c.open(x + 1, y, z + 1);
				double deep = lee * 5.0 + (wall ? 2.4 : 0.0) + (under.is(Blocks.SNOW_BLOCK) ? 1.6 : -0.6);

				if (deep >= 1.0) {
					c.set(x, y, z, OsmaraBlocks.layer((int) Math.min(6.0, deep)));
				}
			}
		}
	}

	/** Foundations and an apron for something that stands alone. */
	static void footing(Canvas c, Plan plan, int y) {
		Soft.each(plan, (x, z, d) -> {
			for (int yy = Math.min(c.land(x, z), y) - 1; yy <= y; yy++) {
				c.set(x, yy, z, OsmaraBlocks.FORT_CONCRETE);
			}
		});
	}
}
