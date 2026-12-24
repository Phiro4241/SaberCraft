package com.phiro.sabercraft.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;

import com.phiro.sabercraft.client.planet.OsmaraSky;

/** Phase 34: on the planet of chapter 2 the sky, the fog and the light follow the planet's own clock and weather. */
@Mixin(EnvironmentAttributeProbe.class)
abstract class EnvironmentAttributeProbeMixin {
	@Inject(method = "getValue", at = @At("HEAD"), cancellable = true)
	private <V> void sabercraft$planet(EnvironmentAttribute<V> attribute, float partialTicks, CallbackInfoReturnable<V> info) {
		Object value = OsmaraSky.value(attribute, partialTicks);

		if (value != null) {
			@SuppressWarnings("unchecked")
			V own = (V) value;
			info.setReturnValue(own);
		}
	}
}
