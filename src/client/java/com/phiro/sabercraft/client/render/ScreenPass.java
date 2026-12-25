package com.phiro.sabercraft.client.render;

import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.RenderPipelines;

import com.phiro.sabercraft.SaberCraft;

/**
 * Phase 34: paints over the whole picture with a shader of the mod that knows how far away everything
 * is ("DepthSampler"), has a noise picture ("NoiseSampler") and one block of numbers ("Air"). Its
 * colours come in multiplied by how much they cover, so it can hide, shine or both.
 */
public final class ScreenPass {
	private static @Nullable GpuTexture noise;
	private static @Nullable GpuTextureView noiseView;
	private final String name;
	private final int bytes;
	private final RenderPipeline pipeline;
	private @Nullable MappableRingBuffer numbers;

	/** (To be made when the game starts, before it loads the shaders.) */
	public ScreenPass(String name, int bytes) {
		this.name = name;
		this.bytes = bytes;
		this.pipeline = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
				.withLocation(SaberCraft.id("pipeline/" + name))
				.withVertexShader("core/screenquad")
				.withFragmentShader(SaberCraft.id("core/" + name))
				.withBindGroupLayout(BindGroupLayout.builder().withSampler("DepthSampler").withSampler("NoiseSampler").withUniform("Air", UniformType.UNIFORM_BUFFER).build())
				.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
				.build());
	}

	/** Paints over a picture; the numbers are written in the shader's order. */
	public void draw(RenderTarget target, Consumer<ByteBuffer> write) {
		GpuTextureView colour = target.getColorTextureView();
		GpuTextureView depth = target.getDepthTextureView();
		GpuTextureView grains = noise();

		if (colour == null || depth == null || grains == null) {
			return;
		}

		if (this.numbers == null) {
			this.numbers = new MappableRingBuffer(() -> "SaberCraft " + this.name, GpuBuffer.USAGE_MAP_WRITE | GpuBuffer.USAGE_UNIFORM, this.bytes);
		}

		try (GpuBufferSlice.MappedView view = this.numbers.currentBuffer().map(false, true)) {
			write.accept(view.data());
		}

		try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "SaberCraft " + this.name, colour, Optional.empty())) {
			pass.setPipeline(this.pipeline);
			RenderSystem.bindDefaultUniforms(pass);
			pass.setUniform("Air", this.numbers.currentBuffer());
			pass.bindTexture("DepthSampler", depth, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
			pass.bindTexture("NoiseSampler", grains, RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR, true));
			pass.draw(3, 1, 0, 0);
		}

		this.numbers.rotate();
	}

	/** The noise with its smaller and smaller copies (for far away). */
	private static @Nullable GpuTextureView noise() {
		if (noiseView != null) {
			return noiseView;
		}

		try (NativeImage image = NativeImage.read(Minecraft.getInstance().getResourceManager().open(SaberCraft.id("textures/planet/air_noise.png")))) {
			int size = image.getWidth();
			int levels = 8;
			noise = RenderSystem.getDevice().createTexture("SaberCraft air noise", GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING, GpuFormat.RGBA8_UNORM, size, size, 1,
					levels);
			CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
			int[] pixels = new int[size * size];

			for (int i = 0; i < pixels.length; i++) {
				pixels[i] = image.getPixel(i % size, i / size);
			}

			for (int level = 0; level < levels; level++) {
				int n = size >> level;

				if (level > 0) {
					int[] smaller = new int[n * n];

					for (int i = 0; i < smaller.length; i++) {
						int x = i % n * 2;
						int y = i / n * 2;
						smaller[i] = mean(pixels[x + y * n * 2], pixels[x + 1 + y * n * 2], pixels[x + (y + 1) * n * 2], pixels[x + 1 + (y + 1) * n * 2]);
					}

					pixels = smaller;
				}

				try (NativeImage part = new NativeImage(n, n, false)) {
					for (int i = 0; i < pixels.length; i++) {
						part.setPixel(i % n, i / n, pixels[i]);
					}

					encoder.writeToTexture(noise, part, level, 0, 0, 0);
				}
			}

			noiseView = RenderSystem.getDevice().createTextureView(noise);
		} catch (java.io.IOException e) {
			SaberCraft.LOGGER.error("No noise for the air of the planet", e);
		}

		return noiseView;
	}

	private static int mean(int a, int b, int c, int d) {
		int out = 0;

		for (int shift = 0; shift < 32; shift += 8) {
			out |= ((a >>> shift & 255) + (b >>> shift & 255) + (c >>> shift & 255) + (d >>> shift & 255) + 2 >> 2) << shift;
		}

		return out;
	}
}
