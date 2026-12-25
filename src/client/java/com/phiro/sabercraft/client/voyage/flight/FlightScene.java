package com.phiro.sabercraft.client.voyage.flight;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshPainter;
import com.phiro.sabercraft.client.render.ShaderCompat;

/**
 * Phase 34: brings a fight in space onto the screen. The player hangs still in the world the whole time;
 * the arena is moved past them instead, so that the pilot's eye is always where the game's camera is.
 * What does not change (hulls, the pieces of the tunnels) is drawn once and kept.
 */
final class FlightScene {
	/** How bright the shadow side of a hull is (light of the planet and the stars). */
	static final float AMBIENT = 0.30F;
	private static final Map<String, MeshPainter> KEPT = new HashMap<>();
	/** Quads of the last frame, for the tests. */
	static int quads;

	private FlightScene() {
	}

	static void init() {
		LevelRenderEvents.COLLECT_SUBMITS.register(FlightScene::submit);
	}

	static void clear() {
		KEPT.clear();
	}

	private static void submit(LevelRenderContext context) {
		Battle battle = FlightClient.battle;
		Battle.Eye eye = FlightClient.eye;
		Minecraft client = Minecraft.getInstance();

		if (battle == null || eye == null || client.level == null || ShaderCompat.renderingShadowPass()) {
			return;
		}

		float partial = FlightClient.partial;
		float seconds = (battle.time + partial) / 20.0F;
		Vec3 camera = context.levelState().cameraRenderState.pos;
		PoseStack pose = context.poseStack();
		pose.pushPose();
		pose.translate(FlightClient.base.x - camera.x - eye.at().x, FlightClient.base.y - camera.y - eye.at().y, FlightClient.base.z - camera.z - eye.at().z);
		MeshPainter free = new MeshPainter();
		battle.draw(free.pen().space(SpaceSky.SUN, AMBIENT), eye, partial);
		quads = free.quads();
		float wide = (float) client.getWindow().getWidth() / Math.max(1, client.getWindow().getHeight());
		double half = Math.toRadians(client.gameRenderer.mainCamera().getFov() * 0.5);
		// Half the angle from corner to corner of the picture.
		double corner = Math.atan(Math.tan(half) * Math.sqrt(1.0 + wide * wide)) + 0.05;
		Vector3f ahead = eye.ahead();
		battle.kept((name, maker, lie) -> {
			MeshPainter painter = KEPT.get(name);

			if (painter == null) {
				painter = new MeshPainter();
				maker.accept(painter.pen().space(SpaceSky.SUN, AMBIENT));
				KEPT.put(name, painter);
			}

			if (painter.isEmpty() || !seen(painter.box(), lie, eye.at(), ahead, corner)) {
				return;
			}

			quads += painter.quads();
			pose.pushPose();
			pose.mulPose(lie);
			painter.submit(context.submitNodeCollector(), pose, seconds, false);
			pose.popPose();
		}, eye, partial);

		if (!free.isEmpty()) {
			free.submit(context.submitNodeCollector(), pose, seconds, false);
		}

		pose.popPose();
	}

	/** Whether anything of a box can be in the picture. */
	private static boolean seen(float[] box, Matrix4f lie, Vec3 eye, Vector3f ahead, double corner) {
		Vector3f middle = lie.transformPosition(new Vector3f((box[0] + box[3]) * 0.5F, (box[1] + box[4]) * 0.5F, (box[2] + box[5]) * 0.5F));
		double scale = Math.sqrt(lie.m00() * lie.m00() + lie.m01() * lie.m01() + lie.m02() * lie.m02());
		double r = 0.5 * scale * Math.sqrt(sq(box[3] - box[0]) + sq(box[4] - box[1]) + sq(box[5] - box[2]));
		double dx = middle.x - eye.x;
		double dy = middle.y - eye.y;
		double dz = middle.z - eye.z;
		double far = Math.sqrt(dx * dx + dy * dy + dz * dz);

		if (far <= r * 1.02) {
			return true;
		}

		double off = Math.acos(Mth.clamp((dx * ahead.x + dy * ahead.y + dz * ahead.z) / far, -1.0, 1.0));
		return off - Math.asin(r / far) < corner;
	}

	private static double sq(double v) {
		return v * v;
	}
}
