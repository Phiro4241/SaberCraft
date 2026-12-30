package com.phiro.sabercraft.mixin.client;

import java.util.concurrent.atomic.AtomicLong;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.client.renderer.chunk.CompiledSectionMesh;

import com.phiro.sabercraft.client.render.Stamped;

/** Phase 34: whoever is asked to draw a section later draws it from fresher blocks. See {@link RenderSectionMixin}. */
@Mixin(targets = "net.minecraft.client.renderer.chunk.SectionRenderDispatcher$RenderSection$CompileTask")
abstract class CompileTaskMixin {
	@Unique
	private static final AtomicLong SABERCRAFT$ASKED = new AtomicLong();
	@Unique
	private long sabercraft$asked;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void sabercraft$asks(CallbackInfo info) {
		this.sabercraft$asked = SABERCRAFT$ASKED.incrementAndGet();
	}

	@ModifyExpressionValue(method = "doTask", at = @At(value = "NEW",
			target = "(Lnet/minecraft/client/renderer/chunk/TranslucencyPointOfView;Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;)Lnet/minecraft/client/renderer/chunk/CompiledSectionMesh;"))
	private CompiledSectionMesh sabercraft$stamps(CompiledSectionMesh mesh) {
		((Stamped) mesh).sabercraft$stamp(this.sabercraft$asked);
		return mesh;
	}
}
