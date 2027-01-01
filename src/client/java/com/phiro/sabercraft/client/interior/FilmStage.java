package com.phiro.sabercraft.client.interior;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: what the films out in space are drawn with (the arrival, her flight, the end of the Tenebris): large
 * things that stay as they are and are made once, and all that moves, made anew for each picture.
 */
public interface FilmStage {
	/** Where the camera is in the scene and how it looks. */
	ArrivalFilm.Shot eye();

	/** Something round the camera, as far off as the sky (made once). */
	void sky(String name, Consumer<MeshBuilder> maker);

	/** Something in the scene that is made once; {@code at}: where its own zero is in the scene. */
	void still(String name, Consumer<MeshBuilder> maker, Matrix4f at);

	/** Makes such a thing already now, so that it is there without a hitch when it is needed. */
	void ready(String name, Consumer<MeshBuilder> maker);

	/** A pen in the scene's space, for this picture only. */
	MeshBuilder pen();

	/** Nothing of a film is kept longer than it runs. */
	static void clear() {
		Level.KEPT.clear();
	}

	/** In the game. */
	final class Level implements FilmStage {
		/** All is drawn so much nearer and smaller: it looks the same, and no render distance cuts it off. */
		private static final float NEAR = 0.10F;
		private static final Map<String, MeshPainter> KEPT = new HashMap<>();
		private final PoseStack pose;
		private final SubmitNodeCollector collector;
		private final Vec3 scene;
		private final ArrivalFilm.Shot eye;
		private final float seconds;
		private final MeshPainter moving = new MeshPainter();

		/** {@code scene}: the scene's zero as seen from the camera (the pose is the camera's). */
		Level(PoseStack pose, SubmitNodeCollector collector, Vec3 scene, ArrivalFilm.Shot shot, float seconds) {
			this.pose = pose;
			this.collector = collector;
			this.scene = scene;
			this.eye = new ArrivalFilm.Shot(scene.scale(-1.0), shot.yaw(), shot.pitch());
			this.seconds = seconds;
		}

		@Override
		public ArrivalFilm.Shot eye() {
			return this.eye;
		}

		@Override
		public void ready(String name, Consumer<MeshBuilder> maker) {
			this.kept(name, maker);
		}

		private MeshPainter kept(String name, Consumer<MeshBuilder> maker) {
			return KEPT.computeIfAbsent(name, n -> {
				MeshPainter painter = new MeshPainter();
				maker.accept(painter.pen());
				return painter;
			});
		}

		@Override
		public void sky(String name, Consumer<MeshBuilder> maker) {
			this.pose.pushPose();
			this.pose.scale(NEAR, NEAR, NEAR);
			this.kept(name, maker).submitSeen(this.collector, this.pose, this.seconds, MeshPainter.Look.of(Minecraft.getInstance()));
			this.pose.popPose();
		}

		@Override
		public void still(String name, Consumer<MeshBuilder> maker, Matrix4f at) {
			this.pose.pushPose();
			this.pose.scale(NEAR, NEAR, NEAR);
			this.pose.translate(this.scene.x, this.scene.y, this.scene.z);
			this.pose.mulPose(at);
			this.kept(name, maker).submitSeen(this.collector, this.pose, this.seconds, MeshPainter.Look.of(Minecraft.getInstance()));
			this.pose.popPose();
		}

		@Override
		public MeshBuilder pen() {
			return this.moving.pen();
		}

		/** Hands what moves to the picture. */
		void end() {
			if (this.moving.isEmpty()) {
				return;
			}

			this.pose.pushPose();
			this.pose.scale(NEAR, NEAR, NEAR);
			this.pose.translate(this.scene.x, this.scene.y, this.scene.z);
			this.moving.submit(this.collector, this.pose, this.seconds, false);
			this.pose.popPose();
		}
	}
}
