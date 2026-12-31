package com.phiro.sabercraft.client.planet;

import java.util.List;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.render.ScreenPass;
import com.phiro.sabercraft.client.render.ShaderCompat;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.Swell;

/**
 * Phase 34: the air of the planet in the game: once per frame, after everything solid is drawn, one
 * pass over the picture paints sky, fog sea, storm, haze and the shine of lamps
 * ({@link AirFrame}, osmara_air.fsh). While a shader pack draws the world, the game's own sky and
 * fog in the planet's colours are used instead.
 */
public final class OsmaraAir {
	private static final AirFrame FRAME = new AirFrame();
	private static final Matrix4f PROJECTION = new Matrix4f();
	private static ScreenPass pass;
	private static List<AirFrame.Room> rooms = List.of();
	private static boolean painted;
	/** For the tests: as if a shader pack drew the world. */
	public static boolean plain;

	private OsmaraAir() {
	}

	static void init() {
		pass = new ScreenPass("osmara_air", AirFrame.BYTES);
		LevelRenderEvents.AFTER_SOLID_FEATURES.register(OsmaraAir::draw);
	}

	/** Whether the air is painted by this class (so the game must not draw a sky of its own). */
	public static boolean painting() {
		return OsmaraClient.active() && !OsmaraClient.space() && !plain && !ShaderCompat.shaderPackInUse();
	}

	/** What the world is drawn with in this frame (the camera's own and its swaying). */
	public static void projection(Matrix4fc projection) {
		PROJECTION.set(projection);
	}

	/** What the world is drawn with in this frame. */
	public static Matrix4fc projection() {
		return PROJECTION;
	}

	/** The rooms the air stays out of (planet's map). */
	static List<AirFrame.Room> rooms() {
		return rooms;
	}

	/** Height of the bare land at a place of the map, 0 while the map is still being built. */
	static double ground(double x, double z) {
		OsmaraMap map = OsmaraMap.get();
		return map.ready() ? map.surface((int) Math.floor(x), (int) Math.floor(z)) : 0.0;
	}

	static void tick() {
		if (rooms.isEmpty() && OsmaraMap.get().ready()) {
			rooms = OsmaraMap.get().zones().stream().filter(OsmaraMap.Zone::indoors).map(zone -> {
				AABB b = zone.box();
				return new AirFrame.Room(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ);
			}).toList();
		}
	}

	/** Whether a place of the map is in a room. */
	static boolean indoors(double x, double y, double z) {
		for (AirFrame.Room r : rooms) {
			if (x > r.x0() && x < r.x1() && y > r.y0() && y < r.y1() && z > r.z0() && z < r.z1()) {
				return true;
			}
		}

		return false;
	}

	private static double away(AirFrame.Room r, Vec3 eye) {
		double dx = Math.max(0.0, Math.max(r.x0() - eye.x, eye.x - r.x1()));
		double dy = Math.max(0.0, Math.max(r.y0() - eye.y, eye.y - r.y1()));
		double dz = Math.max(0.0, Math.max(r.z0() - eye.z, eye.z - r.z1()));
		return dx * dx + dy * dy + dz * dz;
	}

	private static void draw(LevelRenderContext context) {
		if (!painting() || ShaderCompat.renderingShadowPass()) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		BlockPos origin = OsmaraClient.origin();
		RenderTarget target = context.gameRenderer().mainRenderTarget();

		if (client.level == null || origin == null) {
			return;
		}

		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		CameraRenderState camera = context.levelState().cameraRenderState;
		AirFrame f = FRAME;
		f.x = camera.pos.x - origin.getX();
		f.y = camera.pos.y;
		f.z = camera.pos.z - origin.getZ();
		f.seconds = Swell.seconds(client.level.getGameTime(), partial);
		f.hour = OsmaraClient.hour(partial);
		f.tide = OsmaraClient.tide(partial);
		// (A field glass sees through most of the dust.)
		f.weather = OsmaraClient.weather(partial) * (1.0F - 0.75F * com.phiro.sabercraft.client.voyage.vehicle.Glass.raised(partial));
		f.grey = OsmaraSky.grey();
		f.wind = Weather.wind(partial);
		f.zeroToOne = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
		f.camera(new Matrix4f(PROJECTION).mul(camera.viewRotationMatrix), (float) target.width / target.height);
		f.rays = !camera.isPanoramicMode;
		f.pixel = 2.0F / (target.height * Math.abs(camera.projectionMatrix.m11()));
		f.rooms.clear();
		Vec3 eye = new Vec3(f.x, f.y, f.z);
		rooms.stream().filter(r -> away(r, eye) < 80.0 * 80.0).sorted((a, b) -> Double.compare(away(a, eye), away(b, eye))).limit(AirFrame.ROOMS).forEach(f.rooms::add);
		FogSea.fill(f, origin, partial);
		pass.draw(target, f::write);
		painted = true;
	}

	/** Paints the air over a picture of the planet that is not the world the player is in. */
	static void paint(RenderTarget target, AirFrame frame) {
		pass.draw(target, frame::write);
	}

	/** For the tests: whether the air was painted since the last question. */
	public static boolean painted() {
		boolean was = painted;
		painted = false;
		return was;
	}

	/** The numbers of the last picture (read only). */
	public static @Nullable AirFrame last() {
		return FRAME;
	}
}
