package com.phiro.sabercraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.interior.ProxyShapes;
import com.phiro.sabercraft.interior.ShipInteriors;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.OsmaraWorld;

/**
 * Phase 16: in the ship interiors some invisible barriers collide with a shape instead of a full
 * block (the curved walls of the Falcon, slim seats), see {@link ProxyShapes}. On the server and
 * on modded clients alike, so movement agrees on both sides.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class BlockStateBaseMixin {
	@Inject(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
			at = @At("HEAD"), cancellable = true)
	private void sabercraft$shapedBarrier(BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> info) {
		this.sabercraft$shape(level, pos, info);
	}

	@Inject(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
			at = @At("HEAD"), cancellable = true)
	private void sabercraft$shapedBarrierNoContext(BlockGetter level, BlockPos pos, CallbackInfoReturnable<VoxelShape> info) {
		this.sabercraft$shape(level, pos, info);
	}

	/**
	 * Phase 18: the outline (what the crosshair hits) is the same shape: a full invisible block
	 * round a seat or a console took the click before (the couch, the hyperdrive lever). The slim
	 * columns where the crew stand have no outline at all (a click there is meant for them).
	 */
	@Inject(method = "getShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
			at = @At("HEAD"), cancellable = true)
	private void sabercraft$shapedOutline(BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> info) {
		this.sabercraft$shape(level, pos, info, true);
	}

	@Inject(method = "getShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
			at = @At("HEAD"), cancellable = true)
	private void sabercraft$shapedOutlineNoContext(BlockGetter level, BlockPos pos, CallbackInfoReturnable<VoxelShape> info) {
		this.sabercraft$shape(level, pos, info, true);
	}

	/**
	 * Phase 19: a shaped barrier does not suffocate. Minecraft pushes a player out of every cell
	 * that holds a suffocating block anywhere at their height (the client, each tick, from the
	 * corners of the player): a barrier counted as a whole block there whatever its shape, so a
	 * slim post or rail kept people out of its whole cell, an invisible wall up to most of a
	 * block before what is drawn (the reactor's lift could not be walked onto from below). The
	 * collision itself stays as shaped. Blocks are looked up through chunks here, so the level is
	 * found from the chunk too.
	 */
	@Inject(method = "isSuffocating(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z", at = @At("HEAD"), cancellable = true)
	private void sabercraft$shapedNotSuffocating(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Boolean> info) {
		if (!((BlockState) (Object) this).is(Blocks.BARRIER)) {
			return;
		}

		Level world = level instanceof Level direct ? direct : level instanceof LevelChunk chunk ? chunk.getLevel() : null;

		if (world != null && ShipInteriors.isInterior(world) && ProxyShapes.at(pos) != null) {
			info.setReturnValue(false);
		}

		// Phase 34: and the props of the planet.
		if (world != null && Osmara.is(world) && OsmaraMap.get().shape(Osmara.mapX(pos.getX()), pos.getY(), Osmara.mapZ(pos.getZ())) != null) {
			info.setReturnValue(false);
		}
	}

	private void sabercraft$shape(BlockGetter level, BlockPos pos, CallbackInfoReturnable<VoxelShape> info) {
		this.sabercraft$shape(level, pos, info, false);
	}

	private void sabercraft$shape(BlockGetter level, BlockPos pos, CallbackInfoReturnable<VoxelShape> info, boolean outline) {
		if (level instanceof Level world && ((BlockState) (Object) this).is(Blocks.BARRIER) && ShipInteriors.isInterior(world)) {
			VoxelShape shape = ProxyShapes.at(pos, outline);

			if (shape != null) {
				info.setReturnValue(shape);
			}
		} else if (level instanceof Level world && Osmara.is(world)) {
			this.sabercraft$prop(world, pos, info, outline);
		}
	}

	/**
	 * Phase 34: on the planet barriers, the cells props hang on and thin layers collide with what
	 * the props there look like.
	 */
	private void sabercraft$prop(Level level, BlockPos pos, CallbackInfoReturnable<VoxelShape> info, boolean outline) {
		BlockState state = (BlockState) (Object) this;
		boolean anchor = OsmaraBlocks.anchor(state);

		if (!anchor && !state.is(Blocks.BARRIER) && !state.is(Blocks.SNOW)) {
			return;
		}

		VoxelShape shape = OsmaraMap.get().shape(Osmara.mapX(pos.getX()), pos.getY(), Osmara.mapZ(pos.getZ()), OsmaraWorld.shown(level, pos));

		if (shape != null) {
			info.setReturnValue(state.is(Blocks.SNOW) ? Shapes.or(shape, Block.column(16.0, 0.0, (state.getValue(SnowLayerBlock.LAYERS) - (outline ? 0 : 1)) * 2.0)) : shape);
		} else if (anchor) {
			info.setReturnValue(Shapes.empty());
		}
	}

	/** Phase 34: on the planet nothing changes because something beside it did (note blocks keep their looks, sand hangs). */
	@Inject(method = "updateShape", at = @At("HEAD"), cancellable = true)
	private void sabercraft$fixedShape(LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos other, BlockState otherState,
			RandomSource random, CallbackInfoReturnable<BlockState> info) {
		if (level instanceof Level world && Osmara.is(world) && OsmaraWorld.fixed((BlockState) (Object) this)) {
			info.setReturnValue((BlockState) (Object) this);
		}
	}

	@Inject(method = "handleNeighborChanged", at = @At("HEAD"), cancellable = true)
	private void sabercraft$fixedNeighbour(Level level, BlockPos pos, Block block, Orientation orientation, boolean moved, CallbackInfo info) {
		if (Osmara.is(level)) {
			info.cancel();
		}
	}

	/**
	 * What the planet is built of is no thing to use: a click does not tune a "note block" (it would show another material then) and closes no shutter.
	 * Doors, gates and hatches still open.
	 */
	@Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
	private void sabercraft$fixedForItems(ItemStack stack, Level level, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> info) {
		if (Osmara.is(level) && !OsmaraWorld.opens((BlockState) (Object) this, hit.getBlockPos())) {
			info.setReturnValue(InteractionResult.TRY_WITH_EMPTY_HAND);
		}
	}

	@Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
	private void sabercraft$fixedForHands(Level level, Player player, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> info) {
		if (Osmara.is(level) && !OsmaraWorld.opens((BlockState) (Object) this, hit.getBlockPos())) {
			info.setReturnValue(InteractionResult.PASS);
		}
	}

	/** (A note block sounds when it is struck.) */
	@Inject(method = "attack", at = @At("HEAD"), cancellable = true)
	private void sabercraft$silentWhenStruck(Level level, BlockPos pos, Player player, CallbackInfo info) {
		if (Osmara.is(level)) {
			info.cancel();
		}
	}
}
