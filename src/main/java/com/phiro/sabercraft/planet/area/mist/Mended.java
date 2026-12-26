package com.phiro.sabercraft.planet.area.mist;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the overlay {@code mist.mended}, shown over {@code mist.burnt} (its name comes after it):
 * new boards over the holes of the jetty, a rope round it, a bench. The black boards that held lie
 * between them, and of the charred posts the stumps still stand.
 */
final class Mended {
	private Mended() {
	}

	/** What stands on the jetty again, as boxes of cells (x, z to x, z): the ropes round it, the davits of the old man's boat, a lamp, a bench, the net, a crate. */
	private static final int[][] AGAIN = {{533, 432, 533, 439}, {539, 432, 539, 439}, {530, 440, 534, 440}, {539, 440, 544, 440}, {528, 442, 528, 446}, {545, 442, 545, 446}, {530, 448, 544, 448},
			{538, 431, 538, 432}, {538, 436, 538, 437}, {538, 439, 538, 440}, {530, 443, 532, 445}, {542, 441, 543, 443}, {539, 446, 540, 446}};

	static void build(Canvas c) {
		int y = 76;
		var boards = MistKit.planks(4420, true, 0.0F);

		for (int x = 528; x <= 546; x++) {
			for (int z = 431; z <= 449; z++) {
				// (What the fire left of a board at the edge of a hole is taken out as well.)
				if (!c.open(x, y - 1, z) && !unseen(c.get(x, y - 1, z)) && Burnt.patch(x, z) <= Burnt.JETTY + 0.09F) {
					c.set(x, y - 1, z, boards.at(x, y - 1, z));
				}

				for (int h = y; h <= y + 15; h++) {
					BlockState state = c.get(x, h, z);

					if (unseen(state)) {
						// (Whatever was built there hangs on these cells: with them it is back.)
						// (Not what hung on the wall over the bench.)
						if (again(x, z) && (h == y || x > 532 || z == 440 || z == 448)) {
							c.set(x, h, z, state);
						}
					} else if (post(state)) {
						c.set(x, h, z, stump(x, h - y, z));
					} else if (!c.open(x, h, z)) {
						c.set(x, h, z, MistKit.AIR);
					}
				}
			}
		}

		c.prop("table_plank", 542.6, y, 446.9, 4, 0);
	}

	/** What is left of a post over the new boards: sawn off at the height of a seat, or of a hip. */
	private static BlockState stump(int x, int up, int z) {
		boolean tall = Noise.hash(x, 6, z, 435) < 0.4F;
		return up == 0 && tall ? Blocks.DARK_OAK_LOG.defaultBlockState() : up == (tall ? 1 : 0) ? Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState() : MistKit.AIR;
	}

	private static boolean again(int x, int z) {
		for (int[] box : AGAIN) {
			if (x >= box[0] && z >= box[1] && x <= box[2] && z <= box[3]) {
				return true;
			}
		}

		return false;
	}

	/** A cell on which a prop hangs, or its light or its body. */
	private static boolean unseen(BlockState state) {
		return OsmaraBlocks.anchor(state) || state.is(Blocks.LIGHT) || state.is(Blocks.BARRIER);
	}

	private static boolean post(BlockState state) {
		return state.getBlock() instanceof RotatedPillarBlock && state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y;
	}
}
