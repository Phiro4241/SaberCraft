package com.phiro.sabercraft.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.phiro.sabercraft.client.planet.OsmaraClient;
import com.phiro.sabercraft.client.planet.Outside;
import com.phiro.sabercraft.client.render.ShaderCompat;
import com.phiro.sabercraft.client.voyage.flight.SpaceWindows;

/**
 * Phase 34: in the space over the planet a shader pack rests, and aboard the ship of the second chapter.
 * Packs draw their own sky over everything far away, with clouds and haze by day, so that neither stars
 * nor the planet were to be seen there; the rooms of the ship they take for the End, with a violet sky
 * behind every window and violet light inside.
 *
 * <p>Iris asks its pipeline manager before every picture what to draw with; it gets its own plain
 * pipeline there, the one it uses while no pack is chosen. Nothing is loaded anew and no setting is
 * touched, so the pack is back at once afterwards. Without Iris, or with one that is built in another
 * way, nothing happens.
 */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.pipeline.PipelineManager", remap = false)
public abstract class IrisPipelineMixin {
	@Inject(method = "preparePipeline", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
	private void sabercraft$space(CallbackInfoReturnable<Object> info) {
		if (OsmaraClient.space() || SpaceWindows.aboard() || Outside.aboard()) {
			Object plain = ShaderCompat.plainPipeline(this);

			if (plain != null) {
				info.setReturnValue(plain);
			}
		}
	}
}
