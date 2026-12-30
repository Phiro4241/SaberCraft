package com.phiro.sabercraft.mixin.client;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.model.geom.ModelPart;

/** Phase 34: the boxes of a limb, to bend them at its joint. */
@Mixin(ModelPart.class)
public interface ModelPartAccessor {
	@Accessor("cubes")
	List<ModelPart.Cube> sabercraft$cubes();

	@Mutable
	@Accessor("cubes")
	void sabercraft$cubes(List<ModelPart.Cube> cubes);
}
