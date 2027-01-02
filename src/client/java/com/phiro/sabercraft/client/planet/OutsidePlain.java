package com.phiro.sabercraft.client.planet;

import java.nio.ByteBuffer;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.render.ShaderCompat;

/**
 * Phase 34: the view out of the ship ({@link Outside}) in its plain form, for players with a shader pack: the same
 * piece of the planet and a sky of a few colours, drawn as things in the world like any other, large and far enough
 * off that the ship stands before them. (The pack does the light and the haze.) With an Iris that lets the pack rest
 * aboard ({@code IrisPipelineMixin}) the full view is drawn instead.
 */
final class OutsidePlain {
	/** So many times as large and as far as it is: what is right behind a window stays behind it. */
	private static final float LARGE = 3.0F;
	private static final float FAR = 128.0F;
	private static final float SKY = 440.0F;
	private static final int ROUND = 24;
	private static final int STEPS = 10;

	private OutsidePlain() {
	}

	static boolean wanted() {
		return OsmaraAir.plain || ShaderCompat.shaderPackInUse();
	}

	static void init() {
		LevelRenderEvents.COLLECT_SUBMITS.register(OutsidePlain::submit);
	}

	private static void submit(LevelRenderContext context) {
		if (!wanted() || !Outside.aboard() || ShaderCompat.renderingShadowPass()) {
			return;
		}

		Vec3 eye = Outside.eye(context.levelState().cameraRenderState.pos);

		if (eye == null) {
			return;
		}

		float partial = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
		double hour = OsmaraClient.hour(partial);
		int low = OsmaraSky.muted(OsmaraSky.fog(hour, partial), OsmaraSky.grey());
		int high = OsmaraSky.muted(OsmaraSky.lerp(OsmaraClient.weather(partial), OsmaraSky.rgb(hour, 0), low), OsmaraSky.grey());
		PoseStack stack = context.poseStack();
		context.submitNodeCollector().submitCustomGeometry(stack, RenderTypes.entityCutout(InteriorScene.ATLAS), (pose, buffer) -> sky(pose, buffer, low, high));
		ByteBuffer corners = Outside.corners();

		if (corners == null) {
			return;
		}

		Vector3f look = context.levelState().cameraRenderState.orientation.transform(new Vector3f(0.0F, 0.0F, -1.0F));
		Vec3 from = Outside.middle().subtract(eye);
		Matrix4f turn = new Matrix4f().rotationY((float) Math.toRadians(Outside.turn()));
		context.submitNodeCollector().submitCustomGeometry(stack, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (pose, buffer) -> planet(pose, buffer, corners, from, turn, look));
	}

	/** What stands in the way of the eye within reach, each corner in its light. */
	private static void planet(PoseStack.Pose pose, VertexConsumer buffer, ByteBuffer corners, Vec3 from, Matrix4f turn, Vector3f look) {
		Matrix4f to = new Matrix4f(pose.pose()).scale(LARGE).mul(turn).translate((float) from.x, (float) from.y, (float) from.z);
		// Which way one looks, seen from the planet.
		Vector3f ahead = new Matrix4f(turn).transpose().transformDirection(new Vector3f(look));
		Vector3f p = new Vector3f();
		int quads = corners.limit() / (OutsideMesh.CORNER * 4);

		for (int q = 0; q < quads; q++) {
			int at = q * OutsideMesh.CORNER * 4;
			float x = corners.getFloat(at) + (float) from.x;
			float y = corners.getFloat(at + 4) + (float) from.y;
			float z = corners.getFloat(at + 8) + (float) from.z;
			float far = x * x + y * y + z * z;

			if (far > FAR * FAR || far > 16.0F && ahead.dot(x, y, z) < 0.2F * Mth.sqrt(far)) {
				continue;
			}

			for (int i = 0; i < 4; i++) {
				int c = at + i * OutsideMesh.CORNER;
				to.transformPosition(corners.getFloat(c), corners.getFloat(c + 4), corners.getFloat(c + 8), p);
				int colour = 0xFF000000 | (corners.get(c + 20) & 255) << 16 | (corners.get(c + 21) & 255) << 8 | corners.get(c + 22) & 255;
				buffer.addVertex(p.x, p.y, p.z, colour, corners.getFloat(c + 12), corners.getFloat(c + 16), OverlayTexture.NO_OVERLAY, LightCoordsUtil.FULL_BRIGHT, 0.0F, 1.0F, 0.0F);
			}
		}
	}

	/** A sky all round, from the colour over the land to that of its height. */
	private static void sky(PoseStack.Pose pose, VertexConsumer buffer, int low, int high) {
		float u = MeshBuilder.atlasU(InteriorAtlas.WHITE, 0.5F);
		float v = MeshBuilder.atlasV(InteriorAtlas.WHITE, 0.5F);

		for (int k = 0; k < STEPS; k++) {
			float a0 = Mth.lerp(k / (float) STEPS, -30.0F, 90.0F) * Mth.DEG_TO_RAD;
			float a1 = Mth.lerp((k + 1.0F) / STEPS, -30.0F, 90.0F) * Mth.DEG_TO_RAD;
			int c0 = 0xFF000000 | OsmaraSky.lerp(Mth.clamp(Mth.sin(a0) * 2.2F, 0.0F, 1.0F), low, high);
			int c1 = 0xFF000000 | OsmaraSky.lerp(Mth.clamp(Mth.sin(a1) * 2.2F, 0.0F, 1.0F), low, high);

			for (int i = 0; i < ROUND; i++) {
				float b0 = i * Mth.TWO_PI / ROUND;
				float b1 = (i + 1) * Mth.TWO_PI / ROUND;
				corner(pose, buffer, a0, b0, c0, u, v);
				corner(pose, buffer, a0, b1, c0, u, v);
				corner(pose, buffer, a1, b1, c1, u, v);
				corner(pose, buffer, a1, b0, c1, u, v);
			}
		}
	}

	private static void corner(PoseStack.Pose pose, VertexConsumer buffer, float up, float round, int colour, float u, float v) {
		Vector3f p = pose.pose().transformPosition(Mth.cos(up) * Mth.cos(round) * SKY, Mth.sin(up) * SKY, Mth.cos(up) * Mth.sin(round) * SKY, new Vector3f());
		buffer.addVertex(p.x, p.y, p.z, colour, u, v, OverlayTexture.NO_OVERLAY, LightCoordsUtil.FULL_BRIGHT, 0.0F, 1.0F, 0.0F);
	}
}
