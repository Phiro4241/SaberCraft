package com.phiro.sabercraft.client.voyage.flight;

import java.nio.ByteBuffer;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.planet.OsmaraClient;
import com.phiro.sabercraft.client.render.ScreenPass;
import com.phiro.sabercraft.client.render.ShaderCompat;

/** Phase 34: stars, sun and the planet round the arena in space ({@code osmara_space.fsh}). */
public final class SpaceSky {
	/** The way to the sun: from the left before one, a little high. */
	public static final Vector3f SUN = new Vector3f(0.78F, 0.36F, 0.51F).normalize();
	private static final Matrix4f PROJECTION = new Matrix4f();
	private static final Frame FRAME = new Frame();
	private static ScreenPass pass;
	/** Where the arena's zero is in the world. */
	private static Vec3 base = Vec3.ZERO;
	private static float flash;
	private static int flashColour = 0xFFFFFF;

	private SpaceSky() {
	}

	/** The numbers the shader is told, in its order. */
	public static final class Frame {
		public static final int BYTES = 64 + 6 * 16;
		private final Matrix4f back = new Matrix4f();
		public double x;
		public double y;
		public double z;
		public double seconds;
		public float pixel;
		public boolean zeroToOne = true;
		public float flash;
		public int colour = 0xFFFFFF;

		public void camera(Matrix4fc toPicture) {
			this.back.set(toPicture).invert();
		}

		public void write(ByteBuffer out) {
			int start = out.position();
			this.back.get(start, out);
			out.position(start + 64);
			put(out, this.x, this.y, this.z, this.seconds % 1024.0);
			put(out, this.zeroToOne ? 1.0 : 2.0, this.zeroToOne ? 0.0 : -1.0, this.pixel, 0.0);
			put(out, SUN.x, SUN.y, SUN.z, 1.0);
			// (Its middle 7400 below and ahead, so that its rim stands in the lower half of the picture.)
			put(out, -900.0, -6900.0, 3300.0, 6500.0);
			double turn = 2.2 + this.seconds * 0.0009;
			put(out, Math.cos(turn), Math.sin(turn), this.seconds * 0.0006, this.flash);
			put(out, (this.colour >> 16 & 255) / 255.0, (this.colour >> 8 & 255) / 255.0, (this.colour & 255) / 255.0, 0.0);
		}

		private static void put(ByteBuffer out, double a, double b, double c, double d) {
			out.putFloat((float) a).putFloat((float) b).putFloat((float) c).putFloat((float) d);
		}
	}

	public static void init() {
		pass = new ScreenPass("osmara_space", Frame.BYTES);
		LevelRenderEvents.AFTER_SOLID_FEATURES.register(SpaceSky::draw);
	}

	/** What the world is drawn with in this frame. */
	public static void projection(Matrix4fc projection) {
		PROJECTION.set(projection);
	}

	public static void base(Vec3 at) {
		base = at;
	}

	/** Lights the whole sky up for a moment. */
	public static void flash(float strength, int colour) {
		flash = Math.max(flash, strength);
		flashColour = colour;
	}

	public static void tick() {
		flash *= 0.80F;
	}

	private static void draw(LevelRenderContext context) {
		if (!OsmaraClient.active() || !OsmaraClient.space() || ShaderCompat.shaderPackInUse() || ShaderCompat.renderingShadowPass()) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		RenderTarget target = context.gameRenderer().mainRenderTarget();

		if (client.level == null) {
			return;
		}

		CameraRenderState camera = context.levelState().cameraRenderState;
		paint(target, camera.pos.subtract(base), camera.viewRotationMatrix, client.level.getGameTime() % 20480L / 20.0 + client.getDeltaTracker().getGameTimeDeltaPartialTick(false) / 20.0);
	}

	/** Draws it as seen from a point of the arena, wherever nothing stands before it. */
	static void paint(RenderTarget target, Vec3 eye, Matrix4fc view, double seconds) {
		FRAME.x = eye.x;
		FRAME.y = eye.y;
		FRAME.z = eye.z;
		FRAME.seconds = seconds;
		FRAME.zeroToOne = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
		FRAME.camera(new Matrix4f(PROJECTION).mul(view));
		FRAME.pixel = 2.0F / (target.height * Math.abs(PROJECTION.m11()));
		FRAME.flash = flash;
		FRAME.colour = flashColour;
		pass.draw(target, FRAME::write);
	}
}
