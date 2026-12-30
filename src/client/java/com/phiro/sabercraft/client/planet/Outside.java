package com.phiro.sabercraft.client.planet;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;

import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.render.ShaderCompat;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.interior.ShipInteriors;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.OsmaraWorld;
import com.phiro.sabercraft.planet.Swell;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: what one sees out of the ship's windows while it stands on its pad: the dock, the town over it and the
 * planet's sky, at the hour and in the weather there are, each window from its own side of the ship. The rooms of the
 * ship are a world of their own, so the piece of the planet round the pad ({@link OutsideMesh}) is drawn where that
 * world has its sky; whatever is in the ship is drawn over it.
 */
public final class Outside {
	/** A window or a door: where it is in the rooms, where it is on the ship as it stands outside (nose to +z), how far a step inside goes out there. */
	private record Opening(double px, double py, double pz, double x, double y, double z, double wide, double tall) {
		Vec3 out(double x, double y, double z) {
			return new Vec3(this.x - (x - this.px) * this.wide, this.y + (y - this.py) * this.tall, this.z - (z - this.pz) * this.wide);
		}
	}

	/** How the ship stands when the map is not worked out yet (as {@code town.dock.pad}). */
	private static final OsmaraMap.Mark PAD = new OsmaraMap.Mark("town.dock.pad", 324.5, 80.0, 224.5, -90.0F);

	// (The rooms are larger than the ship outside: from the middle of its bow one sees between the houses, as its pilot does.)
	private static final Opening COCKPIT = new Opening(44.0, 9.0, 20.0, -2.0, 5.6, 3.0, 0.5, 0.5);
	private static final Opening TOP = new Opening(20.5, 13.6, 30.5, 0.0, 6.5, 0.0, 0.5, 0.5);
	private static final Opening BELOW = new Opening(20.5, 4.6, 30.5, 0.0, 2.1, 0.0, 0.5, 0.4);
	private static final Opening RAMP = new Opening(35.5, 3.0, 39.5, -4.6, 0.0, -9.4, 0.8, 1.0);

	private static final RenderPipeline SOLID = RenderPipelines.register(pipeline("outside").withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true)).build());
	private static final RenderPipeline CLEAR = RenderPipelines.register(pipeline("outside_clear").withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false)).build());

	private static final AirFrame FRAME = new AirFrame();
	private static @Nullable Thread worker;
	/** What the worker has ready for the thread of the picture. */
	private static volatile @Nullable Ready ready;
	private static @Nullable OutsideMesh mesh;
	private static @Nullable GpuBuffer solid;
	private static @Nullable GpuBuffer clear;
	private static double litAt = -100.0;
	private static float litWeather;
	private static float litGrey;
	private static int drawn;
	/** The corners once more for {@link OutsidePlain} (null: not wanted). */
	private static @Nullable ByteBuffer corners;
	private static float @Nullable [] hull;

	/** A mesh and its corners as they are to be drawn; {@code hour}: whose light is on them. */
	private record Ready(OutsideMesh mesh, ByteBuffer solid, ByteBuffer clear, double hour, float weather, float grey, float[] hull) {
	}

	private Outside() {
	}

	private static RenderPipeline.Builder pipeline(String name) {
		return RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
				.withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
				.withLocation(SaberCraft.id("pipeline/" + name))
				.withVertexShader("core/position_tex_color")
				.withFragmentShader("core/position_tex_color")
				.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
				.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
				.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
				.withPrimitiveTopology(PrimitiveTopology.QUADS);
	}

	/** (To be called when the game starts, before it loads the shaders.) */
	static void init() {
		OutsidePlain.init();
	}

	/** Whether the player is aboard a ship that stands on the planet. */
	public static boolean aboard() {
		return VoyageClient.active() && VoyageClient.state().getStringOr("place", "").equals(Where.FALCON) && VoyageClient.has("falcon.landed");
	}

	private static OsmaraMap.Mark pad() {
		return OsmaraMap.get().ready() ? OsmaraMap.get().mark("town.dock.pad") : PAD;
	}

	/** The colour of the daylight on the ship's own hull as it stands there (red, green, blue), or null: it is not down here. */
	public static float @Nullable [] hull() {
		return aboard() ? hull : null;
	}

	/** Whether the pad is near enough that one may soon be aboard. */
	private static boolean soon(Minecraft client) {
		if (!OsmaraClient.active() || OsmaraClient.space() || client.player == null || !OsmaraMap.get().ready()) {
			return false;
		}

		OsmaraMap.Mark pad = OsmaraMap.get().mark("town.dock.pad");
		return Math.hypot(Osmara.mapX(client.player.getBlockX()) - pad.x(), Osmara.mapZ(client.player.getBlockZ()) - pad.z()) < 40.0;
	}

	static void tick(Minecraft client) {
		if (client.level == null || !VoyageClient.active()) {
			forget();
			return;
		}

		boolean aboard = aboard();

		if (!aboard && !soon(client)) {
			return;
		}

		if (!OsmaraMap.get().ready()) {
			OsmaraWorld.prepare();
			return;
		}

		if (worker != null && worker.isAlive() || ready != null) {
			return;
		}

		double hour = OsmaraClient.hour(1.0F);
		float weather = OsmaraClient.weather(1.0F);
		float grey = OsmaraSky.grey();
		Set<String> overlays = Set.copyOf(OsmaraClient.overlays());
		var models = client.getModelManager().getBlockStateModelSet();
		// (Other resource packs: other pictures in other places on the sheet.)
		OutsideMesh old = mesh != null && mesh.models == models && mesh.overlays.equals(overlays) ? mesh : null;
		double later = Math.abs(hour - litAt);

		boolean again = corners == null && OutsidePlain.wanted();

		if (old != null && !again && Math.min(later, 24.0 - later) < 0.06 && Math.abs(weather - litWeather) < 0.04F && Math.abs(grey - litGrey) < 0.04F) {
			return;
		}

		var colours = client.getBlockColors();
		float gamma = client.options.gamma().get().floatValue();
		Thread thread = new Thread(() -> {
			try {
				long start = System.nanoTime();
				OsmaraMap.Mark pad = OsmaraMap.get().mark("town.dock.pad");
				OutsideMesh made = old != null ? old : OutsideMesh.make(models, colours, pad.at(), eyes(pad), overlays);
				int[] light = OutsideMesh.light(OsmaraSky.number(hour, 0) * (1.0F - 0.25F * weather) * (1.0F - 0.4F * grey), OsmaraSky.muted(OsmaraSky.rgb(hour, 2), grey), OsmaraSky.rgb(hour, 3), gamma);
				ready = new Ready(made, OutsideMesh.lit(made.solid, light), OutsideMesh.lit(made.clear, light), hour, weather, grey, hull(light));

				if (old == null) {
					SaberCraft.LOGGER.info("The view out of the ship: {} and {} faces in {} ms", made.solid.count, made.clear.count, (System.nanoTime() - start) / 1000000L);
				}
			} catch (RuntimeException e) {
				SaberCraft.LOGGER.error("The view out of the ship could not be drawn", e);
			}
		}, "SaberCraft windows");
		thread.setDaemon(true);
		thread.setPriority(aboard && mesh == null ? Thread.NORM_PRIORITY : Thread.MIN_PRIORITY);
		worker = thread;
		thread.start();
	}

	/** Under the open sky, the lamps of the dock on it at night. */
	private static float[] hull(int[] light) {
		int c = light[9 * 31 + 28];
		return new float[] {(c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F};
	}

	private static void forget() {
		mesh = null;
		ready = null;
		corners = null;
		hull = null;
		litAt = -100.0;

		if (solid != null) {
			solid.close();
			solid = null;
		}

		if (clear != null) {
			clear.close();
			clear = null;
		}
	}

	/** From where one looks out: a few places at every window. */
	private static List<Vec3> eyes(OsmaraMap.Mark pad) {
		return java.util.stream.Stream.of(COCKPIT.out(44.0, 9.2, 19.0), COCKPIT.out(41.5, 8.6, 23.0), COCKPIT.out(46.5, 8.6, 23.0), TOP.out(20.5, 14.6, 30.5), TOP.out(18.5, 14.6, 28.5), TOP.out(22.5, 14.6, 32.5),
				BELOW.out(20.5, 5.0, 30.5), BELOW.out(18.5, 5.0, 28.5), BELOW.out(22.5, 5.0, 32.5), RAMP.out(35.5, 4.7, 38.5), RAMP.out(35.5, 8.0, 33.0)).map(v -> turned(pad, v)).toList();
	}

	/** From the ship as it stands to the planet's map. */
	private static Vec3 turned(OsmaraMap.Mark pad, Vec3 v) {
		double a = Math.toRadians(pad.yaw());
		return new Vec3(pad.x() + v.x * Math.cos(a) - v.z * Math.sin(a), pad.y() + v.y, pad.z() + v.x * Math.sin(a) + v.z * Math.cos(a));
	}

	/** Which way out one looks from a place in the rooms, or null: there is no window to be seen from there. */
	private static @Nullable Opening opening(double x, double y, double z) {
		if (x > 30.0) {
			return z < 28.5 ? COCKPIT : RAMP;
		}

		return Math.hypot(x - 20.5, z - 30.5) > 8.0 ? null : y > 7.6 ? TOP : BELOW;
	}

	/** Where the camera would be outside (the planet's map), or null: it sees nothing of it, or is not aboard. */
	static @Nullable Vec3 eye(Vec3 camera) {
		BlockPos origin = ShipInteriors.originAt(camera.x, camera.z);

		if (origin == null) {
			return null;
		}

		double x = camera.x - origin.getX();
		double y = camera.y - origin.getY();
		double z = camera.z - origin.getZ();
		Opening opening = opening(x, y, z);
		return opening == null ? null : turned(pad(), opening.out(x, y, z));
	}

	/** From the rooms, whose nose points north, to where the ship is turned outside (degrees round the upright). */
	static float turn() {
		return 180.0F + pad().yaw();
	}

	static @Nullable ByteBuffer corners() {
		return corners;
	}

	static Vec3 middle() {
		return pad().at();
	}

	/** Draws it in place of the sky of the rooms; false: there is none to draw. */
	public static boolean draw(RenderTarget target) {
		if (!aboard()) {
			return false;
		}

		Minecraft client = Minecraft.getInstance();
		Ready now = ready;

		if (now != null) {
			take(now);
			ready = null;
		}

		// (A ship that stands on the ground has no space round it, even while nothing else can be drawn yet.)
		if (client.level == null || ShaderCompat.renderingShadowPass() || OutsidePlain.wanted()) {
			return true;
		}

		Vec3 eye = eye(client.gameRenderer.mainCamera().position());

		if (eye == null) {
			return true;
		}

		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		// The nose points north in the rooms, outside to where the ship is turned.
		Matrix4f turn = new Matrix4f().rotationY((float) Math.toRadians(turn()));

		if (mesh != null && solid != null) {
			mesh(target, SOLID, solid, mesh.solid.count, turn, middle().subtract(eye));
		}

		air(client, target, eye, turn, partial);

		if (mesh != null && clear != null) {
			mesh(target, CLEAR, clear, mesh.clear.count, turn, middle().subtract(eye));
		}

		RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(target.getDepthTexture(), 0.0);
		drawn++;
		return true;
	}

	private static void take(Ready now) {
		if (solid != null) {
			solid.close();
		}

		if (clear != null) {
			clear.close();
		}

		solid = RenderSystem.getDevice().createBuffer(() -> "SaberCraft windows", GpuBuffer.USAGE_VERTEX, now.solid);
		clear = now.mesh.clear.count == 0 ? null : RenderSystem.getDevice().createBuffer(() -> "SaberCraft windows, clear", GpuBuffer.USAGE_VERTEX, now.clear);
		mesh = now.mesh;
		litAt = now.hour;
		litWeather = now.weather;
		litGrey = now.grey;
		hull = now.hull;
		corners = OutsidePlain.wanted() ? now.solid : null;
	}

	private static void mesh(RenderTarget target, RenderPipeline pipeline, GpuBuffer corners, int quads, Matrix4f turn, Vec3 middle) {
		RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
		GpuBuffer order = indices.getBuffer(quads * 6);
		Matrix4fStack view = RenderSystem.getModelViewStack();
		view.pushMatrix();
		view.mul(turn);
		view.translate((float) middle.x, (float) middle.y, (float) middle.z);
		GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f(view), new Vector4f(1.0F, 1.0F, 1.0F, 1.0F));
		AbstractTexture sheet = Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS);

		try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "SaberCraft windows", target.getColorTextureView(), Optional.empty(), target.getDepthTextureView(),
				OptionalDouble.empty())) {
			pass.setPipeline(pipeline);
			RenderSystem.bindDefaultUniforms(pass);
			pass.setUniform("DynamicTransforms", transforms);
			pass.bindTexture("Sampler0", sheet.getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST, true));
			pass.setVertexBuffer(0, corners.slice());
			pass.setIndexBuffer(order, indices.type());
			pass.drawIndexed(quads * 6, 1, 0, 0, 0);
		}

		view.popMatrix();
	}

	/** Sky, haze and the fog of the evening, painted by the same hand as on the planet. */
	private static void air(Minecraft client, RenderTarget target, Vec3 eye, Matrix4f turn, float partial) {
		AirFrame f = FRAME;
		f.x = eye.x;
		f.y = eye.y;
		f.z = eye.z;
		f.seconds = Swell.seconds(client.level.getGameTime(), partial);
		f.hour = OsmaraClient.hour(partial);
		f.tide = OsmaraClient.tide(partial);
		f.weather = OsmaraClient.weather(partial);
		f.grey = OsmaraSky.grey();
		f.wind = Weather.wind(partial);
		f.zeroToOne = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
		f.camera(new Matrix4f(OsmaraAir.projection()).mul(RenderSystem.getModelViewMatrixCopy()).mul(turn), (float) target.width / target.height);
		f.pixel = 2.0F / (target.height * Math.abs(OsmaraAir.projection().m11()));
		OsmaraAir.paint(target, f);
	}

	/** For the tests: how many pictures had it in them since the last question, and whether the piece of the planet was there. */
	public static String told() {
		String told = "drawn " + drawn + (mesh == null ? " without the planet" : " faces " + mesh.solid.count + "+" + mesh.clear.count);
		drawn = 0;
		return told;
	}
}
