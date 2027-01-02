package com.phiro.sabercraft.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.entity.LivingEntity;

/** Phase 34: whether somebody has jumped in this very tick. */
@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
	/** Ticks until a key that is held jumps once more (10: they have just jumped). */
	@Accessor("noJumpDelay")
	int sabercraft$noJumpDelay();
}
