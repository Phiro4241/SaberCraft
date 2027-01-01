package com.phiro.sabercraft.client.voyage.ui;

import java.nio.ByteBuffer;
import java.util.Optional;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.event.Event;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.planet.FogSea;
import com.phiro.sabercraft.client.planet.OsmaraAir;
import com.phiro.sabercraft.client.render.ShaderCompat;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.craft.Harbour;

/**
 * Phase 34: the light of the hand lamp: one pass over the finished solid picture, before the air is
 * painted over it, that shows everything within its reach in a warm light (osmara_lamp.fsh); a shine
 * in the fog ({@link FogSea#lamp}); and the lamp itself, low at the left of the picture or at the hip.
 * Costs nothing while the lamp is dark. While a shader pack draws the world, only the lamp and its
 * shine are there.
 */
final class LampLight {
	private static final int BYTES = 64 + 16 * 3;
	private static final int TONE = 0xFFAE68;
	private static RenderPipeline pipeline;
	private static @Nullable MappableRingBuffer numbers;
	private static @Nullable GpuTexture copy;
	private static @Nullable GpuTextureView copyView;
	/** How bright it is now (0..1), and the glass as it swings. */
	private static float bright;
	private static float swing;
	private static float swingSpeed;
	private static float yawBefore;
	private static double walked;

	private LampLight() {
	}

	static void init() {
		pipeline = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
				.withLocation(SaberCraft.id("pipeline/osmara_lamp"))
				.withVertexShader("core/screenquad")
				.withFragmentShader(SaberCraft.id("core/osmara_lamp"))
				.withBindGroupLayout(BindGroupLayout.builder().withSampler("DepthSampler").withSampler("SceneSampler").withUniform("Lamp", UniformType.UNIFORM_BUFFER).build())
				.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
				.build());
		// (Before the air: fog lies over what the lamp shows.)
		LevelRenderEvents.AFTER_SOLID_FEATURES.addPhaseOrdering(SaberCraft.id("hand_lamp"), Event.DEFAULT_PHASE);
		LevelRenderEvents.AFTER_SOLID_FEATURES.register(SaberCraft.id("hand_lamp"), LampLight::draw);
		ActorScene.layer(LampLight::lamp);
	}

	static void tick(Minecraft client) {
		boolean on = SheetHud.lampOn() && client.player != null && !client.player.isSpectator() && !FilmPlayer.running();
		float ember = SheetHud.ember();
		float want = on ? 0.45F + 0.55F * Mth.clamp(ember * 3.0F, 0.0F, 1.0F) : 0.0F;
		bright += Mth.clamp(want - bright, -0.12F, 0.09F);

		if (client.player != null) {
			float turned = Mth.wrapDegrees(client.player.getYRot() - yawBefore);
			yawBefore = client.player.getYRot();
			Vec3 moved = client.player.position().subtract(client.player.xo, client.player.yo, client.player.zo);
			walked += moved.horizontalDistance();
			swingSpeed += Mth.clamp(turned, -30.0F, 30.0F) * 0.10F + (float) Math.cos(walked * 2.1) * (float) Math.min(0.3, moved.horizontalDistance()) * 9.0F - swing * 0.10F;
			swingSpeed *= 0.88F;
			swing = Mth.clamp(swing + swingSpeed, -38.0F, 38.0F);
		}
	}

	private static float flicker(float seconds) {
		float low = 1.0F - Mth.clamp(SheetHud.ember() * 5.0F, 0.0F, 1.0F);
		float f = 0.96F + 0.04F * Mth.sin(seconds * 9.0F) * Mth.sin(seconds * 4.1F);
		return f - low * 0.25F * Math.max(0.0F, Mth.sin(seconds * 13.0F) * Mth.sin(seconds * 3.3F));
	}

	/** Where the lamp hangs in the world. */
	private static Vec3 place(LocalPlayer player, Vec3 eye, float yaw, float pitch, boolean first, float partial) {
		float a = yaw * Mth.DEG_TO_RAD;
		Vec3 right = new Vec3(-Math.cos(a), 0.0, -Math.sin(a));
		Vec3 ahead = new Vec3(-Math.sin(a), 0.0, Math.cos(a));

		if (first) {
			// (It comes along when one looks up, and stays low when one looks down.)
			double down = -0.38 - Mth.clamp(pitch, -30.0F, 50.0F) * 0.0052;
			return eye.add(right.scale(-0.44)).add(ahead.scale(0.62 - Math.max(0.0F, pitch) * 0.003)).add(0.0, down, 0.0);
		}

		Vec3 feet = player.getPosition(partial);
		float body = Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot) * Mth.DEG_TO_RAD;
		return feet.add(new Vec3(-Math.cos(body), 0.0, -Math.sin(body)).scale(-0.42)).add(new Vec3(-Math.sin(body), 0.0, Math.cos(body)).scale(0.24)).add(0.0, 0.82, 0.0);
	}

	/** The lamp itself. */
	private static void lamp(MeshBuilder b, float partial, Vec3 eye, Frustum frustum) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (bright <= 0.01F || player == null || client.gui.hud.isHidden() && client.options.getCameraType().isFirstPerson()) {
			return;
		}

		boolean first = client.options.getCameraType().isFirstPerson();
		float yaw = player.getViewYRot(partial);
		Vec3 at = place(player, client.gameRenderer.mainCamera().position(), yaw, player.getViewXRot(partial), first, partial);
		Vec3 corner = client.gameRenderer.mainCamera().position().subtract(eye);
		Vec3 p = at.subtract(corner);
		float size = first ? 0.36F : 0.50F;
		float seconds = (client.level.getGameTime() % 24000L + partial) / 20.0F;
		b.push().translate(p.x, p.y, p.z).rotateY(-yaw);
		// (It swings from its handle, which the hand holds.)
		b.translate(0.0, 0.62 * size, 0.0).rotateZ(swing + swingSpeed * partial).translate(0.0, -0.62 * size, 0.0).scale(size, size, size);
		Harbour.lamp(b, 1, true, 2, seconds);
		b.pop();
	}

	private static void draw(LevelRenderContext context) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (bright <= 0.01F || player == null || client.level == null || !VoyageClient.active() || ShaderCompat.renderingShadowPass()) {
			return;
		}

		CameraRenderState camera = context.levelState().cameraRenderState;
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		float seconds = (client.level.getGameTime() % 24000L + partial) / 20.0F;
		boolean first = client.options.getCameraType().isFirstPerson();
		Vec3 at = place(player, camera.pos, player.getViewYRot(partial), player.getViewXRot(partial), first, partial).add(0.0, 0.1, 0.0);
		float much = bright * flicker(seconds);
		FogSea.lamp(at, TONE, 0.17 * much);

		if (ShaderCompat.shaderPackInUse()) {
			return;
		}

		RenderTarget target = context.gameRenderer().mainRenderTarget();
		GpuTexture colour = target.getColorTexture();
		GpuTextureView view = target.getColorTextureView();
		GpuTextureView depth = target.getDepthTextureView();

		if (colour == null || view == null || depth == null) {
			return;
		}

		if (copy == null || copy.getWidth(0) != target.width || copy.getHeight(0) != target.height || copy.getFormat() != colour.getFormat()) {
			if (copyView != null) {
				copyView.close();
				copy.close();
			}

			copy = RenderSystem.getDevice().createTexture("SaberCraft hand lamp", GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING, colour.getFormat(), target.width, target.height, 1, 1);
			copyView = RenderSystem.getDevice().createTextureView(copy);
		}

		if (numbers == null) {
			numbers = new MappableRingBuffer(() -> "SaberCraft hand lamp", GpuBuffer.USAGE_MAP_WRITE | GpuBuffer.USAGE_UNIFORM, BYTES);
		}

		boolean zero = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
		Matrix4f back = new Matrix4f(OsmaraAir.projection()).mul(camera.viewRotationMatrix).invert();
		Vector3f from = at.subtract(camera.pos).toVector3f();

		try (GpuBufferSlice.MappedView map = numbers.currentBuffer().map(false, true)) {
			ByteBuffer out = map.data();
			back.get(0, out);
			out.position(64);
			put(out, from.x, from.y, from.z, (SheetHud.lampFar() ? 1.45F : 1.25F) * much);
			put(out, (TONE >> 16 & 255) / 255.0F, (TONE >> 8 & 255) / 255.0F, (TONE & 255) / 255.0F, SheetHud.lampFar() ? 23.0F : 14.5F);
			put(out, zero ? 1.0F : 2.0F, zero ? 0.0F : -1.0F, 1.0F / target.width, 1.0F / target.height);
		}

		RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(colour, copy, 0, 0, 0, 0, 0, target.width, target.height);

		try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "SaberCraft hand lamp", view, Optional.empty())) {
			pass.setPipeline(pipeline);
			RenderSystem.bindDefaultUniforms(pass);
			pass.setUniform("Lamp", numbers.currentBuffer());
			pass.bindTexture("DepthSampler", depth, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
			pass.bindTexture("SceneSampler", copyView, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
			pass.draw(3, 1, 0, 0);
		}

		numbers.rotate();
	}

	private static void put(ByteBuffer out, float a, float b, float c, float d) {
		out.putFloat(a).putFloat(b).putFloat(c).putFloat(d);
	}
}
