package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexConsumer;

import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.texture.DynamicTexture;

/** Phase 34: {@link Ink} in the running game: all shapes of a layer go out as one element. */
public final class GameInk extends Ink {
	private static final Map<String, Shown> PICTURES = new HashMap<>();

	private record Word(String text, float x, float y, float size, int argb, boolean shadow) {
	}

	/** A picture as the graphics card has it. */
	private static final class Shown {
		final DynamicTexture texture;
		int version = -1;

		Shown(Picture picture) {
			this.texture = new DynamicTexture(() -> "SaberCraft " + picture.name, new NativeImage(picture.width, picture.height, false));
		}
	}

	private final GuiGraphicsExtractor graphics;
	private final Font font;
	private final List<Word> texts = new ArrayList<>();
	private boolean bound;
	/** Whether all is drawn smaller than the interface's own units, and not as what is drawn round it is placed. */
	private final boolean own;

	public GameInk(GuiGraphicsExtractor graphics) {
		this(graphics, 1.0F);
	}

	/** {@code share}: everything so much smaller, and so much more room for it (where the window is very small). */
	public GameInk(GuiGraphicsExtractor graphics, float share) {
		super(graphics.guiWidth() / share, graphics.guiHeight() / share, Math.round(Minecraft.getInstance().getWindow().getGuiScale() * share));
		this.graphics = graphics;
		this.font = Minecraft.getInstance().font;
		this.own = share != 1.0F;

		if (this.own) {
			this.scale(share);
		}
	}

	/** Only to measure by: nothing can be drawn with it. */
	@SuppressWarnings("NullAway")
	private GameInk(float width, float height) {
		super(width, height, Math.round(Minecraft.getInstance().getWindow().getGuiScale()));
		this.graphics = null;
		this.font = Minecraft.getInstance().font;
		this.own = false;
	}

	/** How wide and high things would be in a picture of that size, without drawing any. */
	public static Ink measure(float width, float height) {
		return new GameInk(width, height);
	}

	/** What draws the rest of the interface (after {@link #layer}). */
	public GuiGraphicsExtractor graphics() {
		return this.graphics;
	}

	@Override
	public void layer() {
		if (this.waiting > 0) {
			float[] corners = Arrays.copyOf(this.corners, this.waiting * 2);
			int[] colours = Arrays.copyOf(this.colours, this.waiting);
			this.waiting = 0;
			float x0 = Float.MAX_VALUE;
			float y0 = Float.MAX_VALUE;
			float x1 = -Float.MAX_VALUE;
			float y1 = -Float.MAX_VALUE;

			for (int i = 0; i < corners.length; i += 2) {
				x0 = Math.min(x0, corners[i]);
				x1 = Math.max(x1, corners[i]);
				y0 = Math.min(y0, corners[i + 1]);
				y1 = Math.max(y1, corners[i + 1]);
			}

			ScreenRectangle scissor = this.graphics.scissorStack.peek();
			ScreenRectangle box = box(x0, y0, x1, y1);
			box = scissor == null ? box : scissor.intersection(box);

			if (box != null) {
				this.graphics.guiRenderState.addGuiElement(new Shapes(corners, colours, scissor, box));
			}
		}

		for (Word word : this.texts) {
			var pose = this.graphics.pose();
			pose.pushMatrix();

			if (this.own) {
				pose.identity();
			}

			pose.translate(word.x, word.y);
			pose.scale(word.size, word.size);
			this.graphics.text(this.font, word.text, 0, 0, word.argb, word.shadow);
			pose.popMatrix();
		}

		this.texts.clear();
	}

	private static ScreenRectangle box(float x0, float y0, float x1, float y1) {
		int left = (int) Math.floor(x0);
		int top = (int) Math.floor(y0);
		return new ScreenRectangle(left, top, Math.max(1, (int) Math.ceil(x1) - left), Math.max(1, (int) Math.ceil(y1) - top));
	}

	@Override
	protected void words(String text, float x, float y, float size, int argb, boolean shadow) {
		this.texts.add(new Word(text, x, y, size, argb, shadow));
	}

	@Override
	public float wide(String text) {
		return this.font.width(text);
	}

	@Override
	protected void bound(float x0, float y0, float x1, float y1) {
		if (this.bound) {
			this.graphics.disableScissor();
		}

		this.bound = true;
		this.graphics.enableScissor(Math.round(x0), Math.round(y0), Math.round(x1), Math.round(y1));
	}

	@Override
	public void unclip() {
		this.layer();

		if (this.bound) {
			this.bound = false;
			this.graphics.disableScissor();
		}
	}

	@Override
	protected void paint(Picture picture, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int argb) {
		Shown shown = PICTURES.computeIfAbsent(picture.name, name -> new Shown(picture));

		if (shown.version != picture.version) {
			shown.version = picture.version;
			NativeImage image = shown.texture.getPixels();

			if (image == null || image.getWidth() != picture.width || image.getHeight() != picture.height) {
				return;
			}

			for (int i = 0; i < picture.points.length; i++) {
				image.setPixel(i % picture.width, i / picture.width, picture.points[i]);
			}

			shown.texture.upload();
		}

		ScreenRectangle scissor = this.graphics.scissorStack.peek();
		ScreenRectangle box = box(x0, y0, x1, y1);
		box = scissor == null ? box : scissor.intersection(box);

		if (box != null) {
			TextureSetup texture = TextureSetup.singleTexture(shown.texture.getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
			this.graphics.guiRenderState.addGuiElement(new Painted(texture, x0, y0, x1, y1, u0, v0, u1, v1, argb, scissor, box));
		}
	}

	private static final Matrix3x2fc PLAIN = new Matrix3x2f();

	private record Shapes(float[] corners, int[] colours, @Nullable ScreenRectangle scissorArea, ScreenRectangle bounds) implements GuiElementRenderState {
		@Override
		public void buildVertices(VertexConsumer out) {
			for (int i = 0; i < this.colours.length; i++) {
				out.addVertexWith2DPose(PLAIN, this.corners[i * 2], this.corners[i * 2 + 1]).setColor(this.colours[i]);
			}
		}

		@Override
		public RenderPipeline pipeline() {
			return RenderPipelines.GUI;
		}

		@Override
		public TextureSetup textureSetup() {
			return TextureSetup.noTexture();
		}
	}

	private record Painted(TextureSetup textureSetup, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int argb,
			@Nullable ScreenRectangle scissorArea, ScreenRectangle bounds) implements GuiElementRenderState {
		@Override
		public void buildVertices(VertexConsumer out) {
			out.addVertexWith2DPose(PLAIN, this.x0, this.y0).setUv(this.u0, this.v0).setColor(this.argb);
			out.addVertexWith2DPose(PLAIN, this.x0, this.y1).setUv(this.u0, this.v1).setColor(this.argb);
			out.addVertexWith2DPose(PLAIN, this.x1, this.y1).setUv(this.u1, this.v1).setColor(this.argb);
			out.addVertexWith2DPose(PLAIN, this.x1, this.y0).setUv(this.u1, this.v0).setColor(this.argb);
		}

		@Override
		public RenderPipeline pipeline() {
			return RenderPipelines.GUI_TEXTURED;
		}
	}
}
