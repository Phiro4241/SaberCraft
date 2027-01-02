package com.phiro.sabercraft.mixin.client;

import java.util.List;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.client.planet.SlideScene;
import com.phiro.sabercraft.client.voyage.fight.FightClient;

/** Phase 34: the player bumps into the second chapter's crates, slabs and lifts, which are no entities, and stands on them. */
@Mixin(Entity.class)
abstract class EntityCollideMixin {
	@ModifyExpressionValue(method = "collide", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;getEntityCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
	private List<VoxelShape> sabercraft$voyageSolids(List<VoxelShape> known, Vec3 movement) {
		Entity self = (Entity) (Object) this;

		if (self != Minecraft.getInstance().player) {
			return known;
		}

		AABB area = self.getBoundingBox().expandTowards(movement).expandTowards(0.0, self.maxUpStep(), 0.0);
		return SlideScene.solids(area, FightClient.solids(area, known));
	}
}
