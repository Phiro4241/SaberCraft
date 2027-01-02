package com.phiro.sabercraft.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.client.renderer.chunk.CompiledSectionMesh;

import com.phiro.sabercraft.client.render.Stamped;

/** Phase 34: see {@link RenderSectionMixin}. */
@Mixin(CompiledSectionMesh.class)
abstract class CompiledSectionMeshMixin implements Stamped {
	@Unique
	private volatile long sabercraft$stamp;

	@Override
	public long sabercraft$stamp() {
		return this.sabercraft$stamp;
	}

	@Override
	public void sabercraft$stamp(long stamp) {
		this.sabercraft$stamp = stamp;
	}
}
