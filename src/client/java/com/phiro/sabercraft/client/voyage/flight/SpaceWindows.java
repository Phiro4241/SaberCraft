package com.phiro.sabercraft.client.voyage.flight;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import org.joml.Matrix4f;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.MeshPainter;
import com.phiro.sabercraft.client.render.ShaderCompat;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.craft.Destroyer;
import com.phiro.sabercraft.interior.ShipInteriors;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: what one sees out of the Falcon's windows before she has landed: hyperspace until she comes out of the
 * jump ({@code m1.out}), then the planet ahead of her with the star destroyers of the blockade, and the fighters' shots
 * going past while they are after her. It is the same space as in the films and at the guns (see {@link SpaceSky} and
 * {@link TurretBattle}), only that the rooms of the ship point north while the ship itself flies to +z.
 */
public final class SpaceWindows {
	/** Where she is while one walks about in her, as at the guns. */
	private static final Vec3 SHIP = new Vec3(0.0, 120.0, 0.0);
	/** Her nose points down at the planet, so that it stands before the pilots and not under their feet (degrees). */
	private static final float DOWN = 17.0F;
	/** Large things far away are drawn near and small: they look the same, and nothing cuts them off. */
	private static final float NEAR = 0.125F;
	private static final Map<Integer, MeshPainter> FLEET = new HashMap<>();
	/** 0..1: how wildly she flies just now. */
	private static float wild;
	private static double last;

	private SpaceWindows() {
	}

	static void init() {
		LevelRenderEvents.COLLECT_SUBMITS.register(SpaceWindows::submit);
	}

	/** Whether the player is aboard of her in space (a shader pack rests then as well, see {@code IrisPipelineMixin}: it would draw its own sky behind the windows). */
	public static boolean aboard() {
		return VoyageClient.active() && VoyageClient.state().getStringOr("place", "").equals(Where.FALCON) && !VoyageClient.has("falcon.landed");
	}

	/** Whether she is still on her way through hyperspace. */
	public static boolean jumping() {
		return aboard() && !VoyageClient.has("m1.out");
	}

	/** From the space round her to the rooms' directions. */
	private static Matrix4f turn(double seconds) {
		float t = (float) (seconds % 4096.0);
		float yaw = 0.5F * Mth.sin(t * 0.21F) + wild * 5.0F * Mth.sin(t * 0.43F);
		float nod = 0.4F * Mth.sin(t * 0.17F + 1.0F) + wild * 3.0F * Mth.sin(t * 0.61F + 0.6F);
		float roll = 0.6F * Mth.sin(t * 0.13F + 2.0F) + wild * 9.0F * Mth.sin(t * 0.37F + 1.9F);
		return new Matrix4f().rotateZ((float) Math.toRadians(roll)).rotateY((float) Math.toRadians(180.0F + yaw)).rotateX((float) Math.toRadians(-DOWN + nod));
	}

	private static double seconds(Minecraft client) {
		return client.level.getGameTime() % 81920L / 20.0 + client.getDeltaTracker().getGameTimeDeltaPartialTick(false) / 20.0;
	}

	/** Draws the stars and the planet in place of the sky of the rooms; false: there is nothing of it to draw. */
	public static boolean draw(RenderTarget target) {
		Minecraft client = Minecraft.getInstance();

		if (!aboard() || jumping() || client.level == null || ShaderCompat.shaderPackInUse() || ShaderCompat.renderingShadowPass()) {
			return false;
		}

		SpaceSky.paint(target, SHIP, new Matrix4f(RenderSystem.getModelViewMatrixCopy()).mul(turn(seconds(client))), seconds(client));
		RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(target.getDepthTexture(), 0.0);
		return true;
	}

	private static void submit(LevelRenderContext context) {
		Minecraft client = Minecraft.getInstance();

		if (!aboard()) {
			FLEET.clear();
			return;
		}

		Vec3 camera = context.levelState().cameraRenderState.pos;

		if (jumping() || client.level == null || ShaderCompat.renderingShadowPass() || ShipInteriors.originAt(camera.x, camera.z) == null) {
			return;
		}

		double seconds = seconds(client);
		float past = (float) Mth.clamp(seconds - last, 0.0, 0.1);
		last = seconds;
		wild = Mth.clamp(wild + (VoyageClient.has("tmp.hunted") ? past : -past) * 0.4F, 0.0F, 1.0F);
		PoseStack pose = context.poseStack();
		pose.pushPose();
		pose.mulPose(turn(seconds));
		MeshPainter.Look look = MeshPainter.Look.of(client);

		for (int i = 0; i < TurretBattle.FLEET.length; i++) {
			MeshPainter painter = FLEET.get(i);
			Vec3 at = TurretBattle.fleet(i, 0.0).subtract(SHIP).scale(NEAR);

			if (painter == null) {
				painter = new MeshPainter();
				float[] f = TurretBattle.FLEET[i];
				Destroyer.whole(painter.pen().space(SpaceSky.SUN, FlightScene.AMBIENT).rotateY(f[0]).rotateX(f[1]).rotateZ(f[2]).scale(f[3], f[3], f[3]));
				FLEET.put(i, painter);
			}

			pose.pushPose();
			pose.translate(at.x, at.y, at.z);
			pose.scale(NEAR, NEAR, NEAR);

			if (FlightScene.seen(painter.box(), pose.last().pose(), Vec3.ZERO, look)) {
				painter.submitSeen(context.submitNodeCollector(), pose, (float) seconds, look);
			}

			pose.popPose();
		}

		if (wild > 0.1F) {
			MeshPainter shots = new MeshPainter();
			shots(shots, seconds);

			if (!shots.isEmpty()) {
				shots.submit(context.submitNodeCollector(), pose, (float) seconds, false);
			}
		}

		pose.popPose();
	}

	/** The fighters behind her fire past her: a pair of shots now on this side, now on that, never through the hull. */
	private static void shots(MeshPainter painter, double seconds) {
		var pen = painter.pen().layer(Layer.LIGHT).fullBright();
		Battle.Eye eye = new Battle.Eye(Vec3.ZERO, 0.0F, 0.0F, 0.0F);

		for (int row = 0; row < 3; row++) {
			double clock = seconds + row * 0.83;
			long turn = (long) Math.floor(clock / 2.5);
			RandomSource r = RandomSource.create(turn * 31L + row);
			double round = r.nextDouble() * Math.PI * 2.0;
			double off = 34.0 + r.nextDouble() * 26.0;
			Vec3 way = new Vec3((r.nextDouble() - 0.5) * 0.10, (r.nextDouble() - 0.5) * 0.10, 1.0).normalize();

			for (int i = 0; i < 6; i++) {
				double t = (clock - turn * 2.5 - i / 2 * 0.16) * 260.0 - 120.0;

				if (t > -110.0 && t < 300.0) {
					Vec3 from = new Vec3(Math.cos(round) * off + (i % 2 - 0.5) * 2.4, Math.sin(round) * off * 0.7, 0.0);
					Battle.streak(pen, from.add(way.scale(t)), way, 14.0F, 0.35F, Battle.GREEN_BOLT, eye);
				}
			}
		}
	}
}
