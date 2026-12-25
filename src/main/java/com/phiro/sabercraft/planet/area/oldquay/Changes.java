package com.phiro.sabercraft.planet.area.oldquay;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/** Phase 34: what time does to a place, and how an overlay undoes it. */
final class Changes {
	private static final Noise ROUGH = new Noise(3405L);

	private Changes() {
	}

	/**
	 * Inside an overlay: takes away all props of the base that hang in a box (their cells become invisible light of the given
	 * level, on which nothing is drawn) together with what they collide with.
	 */
	static void hide(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, int level) {
		for (int x = x0; x <= x1; x++) {
			for (int y = y0; y <= y1; y++) {
				for (int z = z0; z <= z1; z++) {
					BlockState s = c.get(x, y, z);

					if (OsmaraBlocks.anchor(s) || s.is(Blocks.SNOW)) {
						c.set(x, y, z, Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, level));
					} else if (s.is(Blocks.BARRIER)) {
						c.air(x, y, z);
					}
				}
			}
		}
	}

	/** A drift of salt over whatever lies there (streets, steps, floors): whole blocks and thin layers; {@code h} high in its middle. */
	static void drift(Canvas c, double x, double z, double rx, double rz, double h, int from) {
		for (int i = (int) Math.floor(x - rx); i <= x + rx; i++) {
			for (int j = (int) Math.floor(z - rz); j <= z + rz; j++) {
				double e = Math.hypot((i + 0.5 - x) / rx, (j + 0.5 - z) / rz) + ROUGH.at(i * 0.21, j * 0.21) * 0.3 + (Noise.hash(i, 8, j, 631) - 0.5) * 0.1;

				if (e >= 1.0) {
					continue;
				}

				int top = c.top(i, j, from);
				BlockState on = c.get(i, top, j);

				if (from - top > 8 || !c.isAir(i, top + 1, j) || OsmaraBlocks.anchor(on) || on.is(Blocks.BARRIER) || on.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) || on.is(OsmaraBlocks.DRIFTWOOD.fence)) {
					continue;
				}

				int eighths = (int) Math.round(h * (1.0 - e * e) * 8.0);

				for (int k = 1; eighths > 0; k++) {
					c.set(i, top + k, j, eighths >= 8 ? OsmaraBlocks.SALT.state() : OsmaraBlocks.layer(eighths));
					eighths -= 8;
				}
			}
		}
	}
}
