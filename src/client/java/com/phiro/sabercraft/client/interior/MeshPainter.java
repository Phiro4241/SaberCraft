package com.phiro.sabercraft.client.interior;

import java.util.EnumMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.LightLayer;

/**
 * Phase 34: things drawn with a {@link MeshBuilder} anywhere in the world (not only in a ship's
 * rooms): a set of meshes, one for each layer, filled with {@link #pen}, lit from the level and
 * handed to the frame. A painter may be filled once and drawn for many frames, or emptied and
 * filled anew for each; one that was handed to a frame must not be changed until that frame is drawn.
 */
public final class MeshPainter {
	private final Map<MeshBuilder.Layer, Mesh> meshes = new EnumMap<>(MeshBuilder.Layer.class);

	/** A pen that draws into these meshes. */
	public MeshBuilder pen() {
		return new MeshBuilder((layer, xyzuv, nx, ny, nz, colours, lightMode, fixedLight, anim, samples) -> this.meshes.computeIfAbsent(layer, l -> new Mesh()).add(xyzuv, nx,
				ny, nz, colours, lightMode, fixedLight, anim, samples));
	}

	public void clear() {
		this.meshes.values().forEach(Mesh::clear);
	}

	public boolean isEmpty() {
		return this.meshes.values().stream().allMatch(Mesh::isEmpty);
	}

	public int quads() {
		return this.meshes.values().stream().mapToInt(mesh -> mesh.count).sum();
	}

	/** Looks up the light of what is lit by the world; {@code origin}: where the meshes' zero is. {@code least}: never darker than that block light. */
	public void light(ClientLevel level, BlockPos origin, int least) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		Mesh.LightLookup lookup = (x, y, z) -> {
			pos.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);

			if (level.getBlockState(pos).canOcclude()) {
				return -1;
			}

			return LightCoordsUtil.pack(Math.max(least, level.getBrightness(LightLayer.BLOCK, pos)), level.getBrightness(LightLayer.SKY, pos));
		};
		this.meshes.values().forEach(mesh -> mesh.relight(lookup));
	}

	/** Hands everything to the frame; the pose is where the meshes' zero is. {@code solid}: only what is solid (a shadow pass). */
	public void submit(SubmitNodeCollector collector, PoseStack pose, float seconds, boolean solid) {
		this.meshes.forEach((layer, mesh) -> {
			if (mesh.isEmpty() || solid && layer != MeshBuilder.Layer.SOLID) {
				return;
			}

			boolean alpha = layer == MeshBuilder.Layer.GLASS || layer == MeshBuilder.Layer.HOLO;
			collector.submitCustomGeometry(pose, InteriorScene.renderType(layer), (at, buffer) -> mesh.emit(at, buffer, (anim, quad) -> InteriorScene.factor(anim, quad, seconds),
					alpha));
		});
	}
}
