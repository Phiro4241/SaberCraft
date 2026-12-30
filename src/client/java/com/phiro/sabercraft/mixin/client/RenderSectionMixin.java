package com.phiro.sabercraft.mixin.client;

import java.util.concurrent.atomic.AtomicReference;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.renderer.chunk.SectionMesh;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;

import com.phiro.sabercraft.client.render.Stamped;

/**
 * Phase 34: a section that was drawn twice between two pictures (its chunk had just come when the
 * story changed the place) could end with the older drawing of the two, as they are handed over in
 * no order: a piece of today then stood in the past until something else changed there. The older
 * one is thrown away now.
 */
@Mixin(SectionRenderDispatcher.RenderSection.class)
abstract class RenderSectionMixin {
	@Shadow
	@Final
	public AtomicReference<SectionMesh> sectionMesh;

	@Inject(method = "setSectionMesh", at = @At("HEAD"), cancellable = true)
	private void sabercraft$keepsFresher(SectionMesh mesh, CallbackInfoReturnable<SectionMesh> info) {
		if (mesh instanceof Stamped late && this.sectionMesh.get() instanceof Stamped now && now.sabercraft$stamp() > late.sabercraft$stamp()) {
			// (What is handed back here is what the caller lets go of.)
			info.setReturnValue(mesh);
		}
	}
}
