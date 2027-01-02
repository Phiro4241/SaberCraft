package com.phiro.sabercraft.client.interior;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;

import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.render.ShaderCompat;

/**
 * Phase 25: how the ships' thrown light is drawn ({@link MeshBuilder.Layer#LIGHT}): like the
 * glowing parts (the entity shader, unlit), but added to what is behind it (it brightens and tints
 * the surface it lies on, black adds nothing) and without writing depth, so it never hides a lamp,
 * a screen or a hologram behind or under it. Vanilla rendering only; a shader pack draws it as it
 * draws glowing entity parts.
 *
 * <p>Phase 34: without a shader pack it grows weaker in fog (light.fsh) instead of taking on the
 * fog's colour, which showed the whole square of every glow.
 */
final class InteriorLight {
	private static final RenderPipeline PACKS = RenderPipelines.register(pipeline("interior_light").withFragmentShader("core/entity").build());
	private static final RenderPipeline PIPELINE = RenderPipelines.register(pipeline("interior_light_fog").withFragmentShader(SaberCraft.id("core/light")).build());
	private static final RenderType WITH_PACKS = type("sabercraft_interior_light", PACKS);
	private static final RenderType TYPE = type("sabercraft_interior_light_fog", PIPELINE);

	private InteriorLight() {
	}

	static RenderType type() {
		return ShaderCompat.shaderPackInUse() ? WITH_PACKS : TYPE;
	}

	private static RenderType type(String name, RenderPipeline pipeline) {
		return RenderType.create(name, RenderSetup.builder(pipeline).withTexture("Sampler0", InteriorScene.ATLAS).createRenderSetup());
	}

	private static RenderPipeline.Builder pipeline(String name) {
		return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
				.withLocation(SaberCraft.id("pipeline/" + name))
				.withVertexShader("core/entity")
				.withShaderDefine("EMISSIVE")
				.withShaderDefine("NO_OVERLAY")
				.withShaderDefine("NO_CARDINAL_LIGHTING")
				.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
				.withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
				.withVertexBinding(0, DefaultVertexFormat.ENTITY)
				.withPrimitiveTopology(PrimitiveTopology.QUADS)
				.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false));
	}
}
