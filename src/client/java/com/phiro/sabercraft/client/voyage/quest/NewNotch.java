package com.phiro.sabercraft.client.voyage.quest;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.render.ShaderCompat;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.planet.area.oldquay.HeightMarks;

/** Phase 34: the notches cut into the smooth wood at the top of the door frame on the last morning ({@code m10.frame}). */
public final class NewNotch {
	/** Fresh wood under the knife. */
	private static final int KNIFE = 0xFF6E4A2C;
	private static final double SEEN = 9.0;

	private NewNotch() {
	}

	public static void init() {
		LevelRenderEvents.COLLECT_SUBMITS.register(NewNotch::submit);
	}

	private static void submit(LevelRenderContext context) {
		Minecraft client = Minecraft.getInstance();

		if (client.level == null || client.player == null || !VoyageClient.active() || !VoyageClient.has("m10.frame") || ShaderCompat.renderingShadowPass()) {
			return;
		}

		Vec3 camera = context.levelState().cameraRenderState.pos;
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());

		if (corner.add(HeightMarks.PLACE).distanceTo(camera) > SEEN) {
			return;
		}

		int light = LightCoordsUtil.getLightCoords(client.level, BlockPos.containing(corner.add(HeightMarks.at(0.0, 1.2, 0.5))));
		cut(context, client.font, client.player.getName().getString(), corner.subtract(camera), 1.83, light);

		if (VoyageClient.has("c2.jorin.home")) {
			cut(context, client.font, "Jorin", corner.subtract(camera), 1.93, light);
		}
	}

	private static void cut(LevelRenderContext context, Font font, String name, Vec3 corner, double y, int light) {
		line(context, font, "—", corner.add(HeightMarks.at(HeightMarks.INNER + 0.01, y, 0.004)), HeightMarks.NOTCH / Math.max(1, font.width("—")), light);
		line(context, font, name, corner.add(HeightMarks.at(HeightMarks.INNER + HeightMarks.NOTCH + 0.05, y, 0.004)), Math.min(0.0062, 0.48 / Math.max(1, font.width(name))), light);
	}

	private static void line(LevelRenderContext context, Font font, String words, Vec3 at, double size, int light) {
		PoseStack pose = context.poseStack();
		pose.pushPose();
		pose.translate(at.x, at.y, at.z);
		pose.mulPose(Axis.YP.rotationDegrees(180.0F - HeightMarks.YAW));
		pose.mulPose(Axis.ZP.rotationDegrees(1.6F));
		pose.scale((float) size, (float) -size, (float) size);
		context.submitNodeCollector().submitText(pose, 0.0F, -4.0F, Component.literal(words).getVisualOrderText(), false, Font.DisplayMode.POLYGON_OFFSET, light, KNIFE, 0, 0);
		pose.popPose();
	}
}
