package com.phiro.sabercraft.planet.area.mist;

import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Loose;
import com.phiro.sabercraft.planet.Noise;

/** Phase 34: the overlay {@code mist.burnt}: the jetty and the outer houses after a fire: charred poles, boards that end in the air, black ribs of roofs. */
final class Burnt {
	private static final Noise PATCH = new Noise(4310);
	/** The share of the jetty's boards that is gone. */
	static final float JETTY = 0.60F;
	private static final BlockState CHAR = Blocks.DYED_TERRACOTTA.pick(DyeColor.BLACK).defaultBlockState();

	private Burnt() {
	}

	static void build(Canvas c) {
		// The jetty: gone from its middle on; the empty house; the outer nets; the old man's veranda is singed.
		burn(c, 523, 432, 551, 449, 76, JETTY);
		burn(c, 506, 419, 524, 433, 76, 0.42F);
		burn(c, 572, 392, 592, 412, 76, 0.52F);
		// (A pole that broke in two, a rafter with no wall under it: nothing of that hangs on in the air.)
		Loose.clear(c, 500, 72, 386, 598, 94, 456, true, MistKit.AIR);
		singe(c, 533, 424, 539, 431, 75, 0.5F);
		singe(c, 546, 423, 552, 434, 76, 0.45F);
		singe(c, 505, 416, 510, 418, 75, 0.6F);

		for (double[] p : new double[][] {{536.5, 76, 429.5, 3}, {536.8, 76, 426.6, 1}, {549.4, 77, 430.2, 2}, {508.0, 76, 417.4, 4}, {571.4, 76, 410.0, 5}}) {
			c.prop("fort_soot", p[0], p[1], p[2], (float) (p[3] * 77), (int) p[3]);
		}

		c.prop("rubble", 535.6, 76, 431.0, 30, 1);
		c.prop("barrel_lying", 537.8, 76, 430.0, 70, 1);
		Building.join(c, 505, 74, 418, 593, 92, 450);
	}

	/** 0 to 1, in patches of a few cells. */
	static float patch(int x, int z) {
		return (float) Math.clamp(0.5 + PATCH.fbm(x + 0.5, z + 0.5, 5.0, 2) * 0.95 + (Noise.hash(x, 0, z, 432) - 0.5) * 0.22, 0.0, 1.0);
	}

	/**
	 * What a block is after a fire: its form, charred. {@code far}: 0 where it burnt longest (coal) to 1 where the fire only passed (brown boards);
	 * boards of one length keep one colour.
	 */
	private static BlockState black(BlockState state, int x, int y, int z, float far) {
		float f = far + (Noise.hash(Math.floorDiv(x, 3), y, z, 433) - 0.5F) * 0.22F;

		if (state.getBlock() instanceof StairBlock) {
			return (f < 0.6F ? Blocks.DEEPSLATE_TILE_STAIRS : Blocks.DARK_OAK_STAIRS).defaultBlockState().setValue(StairBlock.FACING, state.getValue(StairBlock.FACING))
					.setValue(StairBlock.HALF, state.getValue(StairBlock.HALF)).setValue(StairBlock.SHAPE, state.getValue(StairBlock.SHAPE));
		}

		if (state.getBlock() instanceof SlabBlock) {
			return slab(f, state.getValue(SlabBlock.TYPE));
		}

		if (state.getBlock() instanceof RotatedPillarBlock) {
			return f < 0.3F ? Blocks.COAL_BLOCK.defaultBlockState() : f < 0.7F ? CHAR : Building.axis(Blocks.DARK_OAK_LOG.defaultBlockState(), state.getValue(RotatedPillarBlock.AXIS));
		}

		return f < 0.2F ? Blocks.COAL_BLOCK.defaultBlockState() : f < 0.68F ? CHAR : Blocks.DARK_OAK_PLANKS.defaultBlockState();
	}

	private static BlockState slab(float far, SlabType type) {
		return (far < 0.6F ? Blocks.DEEPSLATE_TILE_SLAB : Blocks.DARK_OAK_SLAB).defaultBlockState().setValue(SlabBlock.TYPE, type);
	}

	/**
	 * A deck and what stands on it: boards are gone in patches ({@code gone}: their share), poles end at some height, walls are low black stumps, of roofs
	 * only the rafters are left. {@code deck}: the height of the feet.
	 */
	private static void burn(Canvas c, int x0, int z0, int x1, int z1, int deck, float gone) {
		MistKit.gone(c, x0, deck - 2, z0, x1, deck + 14, z1);

		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				float patch = patch(x, z);
				int cut = deck + (int) (Noise.hash(x, 5, z, 434) * 6.0F);
				int stump = deck + (int) (patch * 5.2F) - 1;

				for (int y = deck - 4; y <= deck + 15; y++) {
					if (c.open(x, y, z)) {
						continue;
					}

					BlockState state = c.get(x, y, z);
					boolean beam = state.getBlock() instanceof RotatedPillarBlock;
					boolean up = beam && state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y;
					boolean roof = y > deck + 2 && !beam;
					boolean stays;

					if (y < deck - 1) {
						stays = up || patch > gone * 0.7F;
					} else if (y == deck - 1) {
						stays = up || patch > gone;
					} else if (up) {
						stays = y <= cut;
					} else if (roof || beam) {
						stays = (x % 3 == 0 || z % 5 == 0) && patch > gone * 0.9F && state.getBlock() instanceof StairBlock || beam && patch > gone;
					} else {
						stays = y <= stump;
					}

					// (The edge of a hole burnt longest; what stands high and what hangs low had less of it.)
					float far = Math.clamp((patch - gone) * 2.2F + Math.max(0, deck - 2 - y) * 0.3F, 0.0F, 1.0F);
					// (And no post ends in a clean cut.)
					boolean end = up && y >= deck && y == cut;
					c.set(x, y, z, !stays ? MistKit.AIR : end ? slab(far, SlabType.BOTTOM) : y == deck - 1 && patch < gone + 0.07F && !up ? slab(0.0F, SlabType.TOP) : black(state, x, y, z, far));
				}
			}
		}
	}

	/** Boards near the fire: black in patches, nothing is lost. */
	private static void singe(Canvas c, int x0, int z0, int x1, int z1, int y, float share) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				if (patch(x, z) < share && !c.open(x, y, z)) {
					c.set(x, y, z, black(c.get(x, y, z), x, y, z, 1.0F - (share - patch(x, z)) * 2.4F));
				}
			}
		}
	}
}
