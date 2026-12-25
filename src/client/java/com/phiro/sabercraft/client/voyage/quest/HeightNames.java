package com.phiro.sabercraft.client.voyage.quest;

import java.util.List;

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
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.area.oldquay.HeightMarks;
import com.phiro.sabercraft.voyage.quest.m6.Children;

/**
 * Phase 34: the writing beside the notches of the door frame in the Quay House. One name is the
 * player's own, so it cannot be part of the prop.
 */
public final class HeightNames {
	/** One line of the font is eight high; the notches lie some six hundredths apart. */
	private static final float LINE = 0.0425F;
	private static final int KNIFE = 0xFF3A281C;
	private static final double SEEN = 9.0;

	private HeightNames() {
	}

	public static void init() {
		LevelRenderEvents.COLLECT_SUBMITS.register(HeightNames::submit);
	}

	private static void submit(LevelRenderContext context) {
		Minecraft client = Minecraft.getInstance();

		if (client.level == null || client.player == null || !VoyageClient.active() || !VoyageClient.has(Children.SEEN) || ShaderCompat.renderingShadowPass()) {
			return;
		}

		Vec3 camera = context.levelState().cameraRenderState.pos;
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());

		if (corner.add(HeightMarks.PLACE).distanceTo(camera) > SEEN) {
			return;
		}

		int light = LightCoordsUtil.getLightCoords(client.level, BlockPos.containing(corner.add(HeightMarks.at(0.0, 1.2, 0.5))));

		for (int i = 0; i < HeightMarks.COUNT; i++) {
			List<String> names = Children.at(i, client.player.getName().getString());

			for (int k = 0; k < names.size(); k++) {
				write(context, client.font, names.get(k), corner.add(HeightMarks.name(i, k > 0)).subtract(camera), i * 2 + k, light, HeightMarks.get(i).room() * (names.size() > 1 ? 0.5 : 1.0));
			}
		}
	}

	/** One name, cut a little crooked; {@code room}: how long it may be. */
	private static void write(LevelRenderContext context, Font font, String name, Vec3 at, int number, int light, double room) {
		Component text = Component.literal(name);
		float size = LINE / 8.0F * (float) (0.92 + 0.16 * Noise.hash(number, 1, 0, 3407));
		size = Math.min(size, (float) (room / Math.max(1, font.width(text))));
		PoseStack pose = context.poseStack();
		pose.pushPose();
		pose.translate(at.x, at.y, at.z);
		pose.mulPose(Axis.YP.rotationDegrees(180.0F - HeightMarks.YAW));
		pose.mulPose(Axis.ZP.rotationDegrees((float) (Noise.hash(number, 2, 0, 3407) - 0.5) * 5.0F));
		pose.scale(size, -size, size);
		context.submitNodeCollector().submitText(pose, 0.0F, -4.0F, text.getVisualOrderText(), false, Font.DisplayMode.POLYGON_OFFSET, light, KNIFE, 0, 0);
		pose.popPose();
	}
}
