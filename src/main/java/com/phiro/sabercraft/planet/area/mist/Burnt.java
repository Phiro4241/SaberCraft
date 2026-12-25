package com.phiro.sabercraft.planet.area.mist;

import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/** Phase 34: the overlay {@code mist.burnt}: the jetty and the outer houses after a fire: charred poles, boards that end in the air, black ribs of roofs. */
final class Burnt {
	private Burnt() {
	}

	static void build(Canvas c) {
		// The jetty: gone from its middle on; the empty house; the outer nets; the old man's veranda is singed.
		burn(c, 523, 74, 432, 551, 84, 449, 0.72F, 1.0F);
		burn(c, 533, 74, 424, 539, 82, 431, 0.12F, 0.6F);
		burn(c, 506, 74, 419, 524, 90, 433, 0.5F, 0.96F);
		burn(c, 572, 74, 392, 592, 90, 412, 0.6F, 0.95F);
		burn(c, 545, 76, 423, 551, 82, 434, 0.05F, 0.4F);
	}

	/** {@code gone}: the share of blocks that are missing, more the higher they were; {@code black}: up to which share they are charred. */
	private static void burn(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, float gone, float black) {
		MistKit.gone(c, x0, y0, z0, x1, y1, z1);
		Paint char_ = MistKit.burnt(430);

		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				float patch = 0.6F * Noise.hash(Math.floorDiv(x, 2), 0, Math.floorDiv(z, 2), 431) + 0.4F * Noise.hash(x, 0, z, 432);

				for (int y = y0; y <= y1; y++) {
					if (c.open(x, y, z)) {
						continue;
					}

					float up = (y - y0) / (float) (y1 - y0) * 0.35F;
					BlockState state = c.get(x, y, z);
					boolean whole = state.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO);

					if (patch < gone + up || !whole && patch < black) {
						c.air(x, y, z);
					} else if (patch < black) {
						c.set(x, y, z, whole ? char_.at(x, y, z) : OsmaraBlocks.QUAY.slab());
					}
				}
			}
		}
	}
}
