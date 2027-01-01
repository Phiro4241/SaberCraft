package com.phiro.sabercraft.client.droid;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

import com.phiro.sabercraft.client.interior.MeshPainter;
import com.phiro.sabercraft.client.voyage.ShipFolk;
import com.phiro.sabercraft.droid.DroidType;

/**
 * A large, turning droid in the droid menu (Phase 11), with all its parts and animations, like the
 * blaster preview of the blaster menu. It walks on the spot now and then, so arms, legs and BB-8's
 * rolling ball show.
 */
public final class DroidPreview {
	private DroidPreview() {
	}

	public static void init() {
		PictureInPictureRendererRegistry.register(context -> new Renderer());
	}

	/**
	 * Draws {@code droid}, turned by {@code yaw} and {@code pitch}, into the rectangle.
	 *
	 * @param event what it does just now ({@link DroidClient#TALK}), or 0
	 * @param walks how fast it goes on the spot (blocks a second)
	 * @param head  how far its head is turned (degrees)
	 */
	public static void draw(GuiGraphicsExtractor graphics, DroidType droid, byte event, float walks, float head, float yaw, float pitch, int x0, int y0, int x1, int y1) {
		float size = Math.max(droid.height(), droid.width() * 1.4F);
		float scale = (y1 - y0) * 0.86F / size;
		ScreenRectangle scissor = graphics.scissorStack.peek();
		graphics.guiRenderState.addPicturesInPictureState(new State(droid, event, walks, head, yaw, pitch, x0, y0, x1, y1, scale, scissor, PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissor)));
	}

	public record State(DroidType droid, byte event, float walks, float head, float yaw, float pitch, int x0, int y0, int x1, int y1, float scale, @Nullable ScreenRectangle scissorArea,
			@Nullable ScreenRectangle bounds) implements PictureInPictureRenderState {
	}

	static final class Renderer extends PictureInPictureRenderer<State> {
		@Override
		public Class<State> getRenderStateClass() {
			return State.class;
		}

		@Override
		protected void renderToTexture(State state, PoseStack poseStack, SubmitNodeCollector collector) {
			Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
			poseStack.scale(1.0F, -1.0F, -1.0F);
			poseStack.mulPose(Axis.XP.rotationDegrees(state.pitch()));
			poseStack.translate(0.0F, -state.droid().height() / 2.0F, 0.0F);
			// (Turned before it is drawn: the light stays where it is.)
			double ticks = net.minecraft.util.Util.getMillis() % 3_600_000L / 50.0;
			MeshPainter painter = new MeshPainter();
			painter.pen().push().rotateY(state.yaw() + 180.0F);
			ShipFolk.picture(painter.pen(), state.droid().id(), state.event(), state.walks(), state.head(), ticks);
			painter.pen().pop();
			painter.light(0xF000F0);
			painter.submit(collector, poseStack, (float) (ticks / 20.0), false);
		}

		@Override
		protected float getTranslateY(int height, int guiScale) {
			return height / 2.0F;
		}

		@Override
		protected String getTextureLabel() {
			return "sabercraft_droid_preview";
		}
	}
}
