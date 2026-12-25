package com.phiro.sabercraft.test.mixin;

import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;

import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.phiro.sabercraft.gametest.Sparse;

/** Leaves out the painting of the world in the frames nobody looks at; it is built up and culled as ever. */
@Mixin(LevelRenderer.class)
public abstract class SparseMixin {
	@Redirect(method = "render", at = @At(value = "INVOKE",
			target = "Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;execute(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder$Inspector;)V"))
	private void sabercraftTest$skips(FrameGraphBuilder builder, GraphicsResourceAllocator allocator, FrameGraphBuilder.Inspector inspector) {
		if (!Sparse.skips()) {
			builder.execute(allocator, inspector);
		}
	}
}
