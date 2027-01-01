package com.phiro.sabercraft.client.interior;

import java.util.EnumMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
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
	/** The corners of what was drawn: least x y z, most x y z. */
	private final float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

	/** A pen that draws into these meshes. */
	public MeshBuilder pen() {
		return new MeshBuilder((layer, xyzuv, nx, ny, nz, colours, lightMode, fixedLight, anim, samples) -> {
			for (int i = 0; i < 4; i++) {
				for (int k = 0; k < 3; k++) {
					this.box[k] = Math.min(this.box[k], xyzuv[i * 5 + k]);
					this.box[k + 3] = Math.max(this.box[k + 3], xyzuv[i * 5 + k]);
				}
			}

			this.meshes.computeIfAbsent(layer, l -> new Mesh()).add(xyzuv, nx, ny, nz, colours, lightMode, fixedLight, anim, samples);
		});
	}

	public void clear() {
		this.meshes.values().forEach(Mesh::clear);
	}

	/** What was drawn lies in this box (least x y z, most x y z) since the painter was made. */
	public float[] box() {
		return this.box;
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

	/** Lights all of what is lit by the world alike ({@code packed}: as the game packs it). */
	public void light(int packed) {
		this.meshes.values().forEach(mesh -> mesh.relight((x, y, z) -> packed));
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

	/** The way the camera looks, half the angle from corner to corner of its picture and the angle of one pixel (radians). */
	public record Look(Vector3f ahead, double corner, double pixel) {
		/** That of the game's camera; {@code ahead}: the way it looks. */
		public static Look of(Minecraft client, Vector3f ahead) {
			double high = Math.tan(Math.toRadians(client.gameRenderer.mainCamera().getFov() * 0.5));
			double wide = (double) client.getWindow().getWidth() / Math.max(1, client.getWindow().getHeight());
			return new Look(ahead, Math.atan(high * Math.sqrt(1.0 + wide * wide)) + 0.05, high * 2.0 / Math.max(1, client.getWindow().getHeight()));
		}

		public static Look of(Minecraft client) {
			return of(client, new Vector3f(client.gameRenderer.mainCamera().forwardVector()));
		}
	}

	/**
	 * As {@link #submit} for a large thing that stays as it is: only what the eye can see of it is worked out for the
	 * picture. The pose must lead to the camera (it is at zero).
	 */
	public void submitSeen(SubmitNodeCollector collector, PoseStack pose, float seconds, Look look) {
		this.meshes.forEach((layer, mesh) -> {
			if (mesh.isEmpty()) {
				return;
			}

			boolean alpha = layer == MeshBuilder.Layer.GLASS || layer == MeshBuilder.Layer.HOLO;
			collector.submitCustomGeometry(pose, InteriorScene.renderType(layer), (at, buffer) -> mesh.emit(at, buffer, (anim, quad) -> InteriorScene.factor(anim, quad, seconds),
					alpha, 1.0F, 1.0F, null, Mesh.Sight.of(at.pose(), layer != MeshBuilder.Layer.SOLID, look)));
		});
	}
}
