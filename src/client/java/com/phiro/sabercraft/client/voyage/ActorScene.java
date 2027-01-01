package com.phiro.sabercraft.client.voyage;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshPainter;
import com.phiro.sabercraft.client.interior.Still;
import com.phiro.sabercraft.client.render.ShaderCompat;
import com.phiro.sabercraft.network.VoyageActorsPayload;

/**
 * Phase 34: everyone of the second chapter near the player, drawn between the server's last two
 * words of them. Only who can be seen is drawn, the further away the simpler.
 */
public final class ActorScene {
	/** What draws more than an actor of its own: effects, moving things of the world. */
	@FunctionalInterface
	public interface Layer {
		/** The pen's zero is the corner of the place. */
		void draw(MeshBuilder b, float partial, Vec3 eye, Frustum frustum);
	}

	private static final Map<Integer, ActorView> ACTORS = new HashMap<>();
	private static final Map<Integer, VoyageActorsPayload.Def> DEFS = new HashMap<>();
	private static final List<Layer> LAYERS = new ArrayList<>();
	private static final Set<String> MISSING = new HashSet<>();
	private static BlockPos origin = BlockPos.ZERO;
	/** Whether what is drawn now stands in the world (and not on a sheet). */
	private static boolean shines;
	private static long serverTime;
	private static int clientTime;
	private static float gap = 2.0F;
	private static double drawnAt = -1.0;
	/** The even clock of the great ones ({@link ActorClock}). */
	private static final ActorClock CLOCK = new ActorClock();
	private static int drawn;
	/** Where the camera is in the frame being drawn, relative to {@link #origin}. */
	private static Vec3 eye = Vec3.ZERO;

	private ActorScene() {
	}

	static void init() {
		LevelRenderEvents.COLLECT_SUBMITS.register(ActorScene::submit);
	}

	/** Something more to be drawn in every frame of the chapter. */
	public static void layer(Layer layer) {
		LAYERS.add(layer);
	}

	static void receive(VoyageActorsPayload payload) {
		if (!payload.origin().equals(origin)) {
			ACTORS.clear();
			origin = payload.origin();
		}

		for (VoyageActorsPayload.Def def : payload.defs()) {
			DEFS.put(def.id(), def);
			ActorView known = ACTORS.get(def.id());

			if (known != null && known.def.named(def.name()).equals(def)) {
				// (Only called something else now: they go on with what they do.)
				known.def = def;
			} else if (known != null) {
				ACTORS.remove(def.id());
			}
		}

		long before = serverTime;
		serverTime = payload.time();
		gap = Mth.clamp(serverTime - before, 1L, 4L);
		clientTime = 0;
		Set<Integer> here = new HashSet<>();

		for (VoyageActorsPayload.Snap snap : payload.snaps()) {
			here.add(snap.id());
			ActorView actor = ACTORS.get(snap.id());
			VoyageActorsPayload.Def def = DEFS.get(snap.id());

			if (actor == null) {
				if (def != null) {
					ACTORS.put(snap.id(), new ActorView(def, snap, serverTime));
				}
			} else {
				actor.receive(snap, serverTime);
			}
		}

		ACTORS.keySet().retainAll(here);
	}

	static void tick(Minecraft client) {
		if (!client.isPaused()) {
			clientTime++;
		}
	}

	static void clear() {
		CLOCK.clear();
		ACTORS.clear();
		DEFS.clear();
	}

	/** Where the camera is in the frame being drawn, relative to the corner of the place (for what turns to it). */
	public static Vec3 eye() {
		return eye;
	}

	static void eye(Vec3 at) {
		eye = at;
	}

	/** The corner of the place everyone is relative to. */
	public static BlockPos origin() {
		return origin;
	}

	public static Collection<ActorView> actors() {
		return ACTORS.values();
	}

	public static @Nullable ActorView actor(int id) {
		return ACTORS.get(id);
	}

	public static @Nullable ActorView actor(String key) {
		for (ActorView actor : ACTORS.values()) {
			if (actor.key().equals(key)) {
				return actor;
			}
		}

		return null;
	}

	/** Where everyone is in this frame (worked out once a frame). */
	static void place(float partial) {
		Minecraft client = Minecraft.getInstance();
		double clock = client.level == null ? 0.0 : client.level.getGameTime() + partial;

		if (clock == drawnAt) {
			return;
		}

		float passed = drawnAt < 0.0 ? 0.0F : (float) Mth.clamp(clock - drawnAt, 0.0, 4.0);
		drawnAt = clock;
		float share = Mth.clamp((clientTime + partial) / gap, 0.0F, 1.0F);
		double shown = CLOCK.frame(serverTime, clientTime + partial, gap, passed);
		float time = (float) (clock % 72000.0) / 20.0F;

		for (ActorView a : ACTORS.values()) {
			VoyageActorsPayload.Snap from = a.last;
			VoyageActorsPayload.Snap to = a.now;
			double dx = to.x() - from.x();
			double dy = to.y() - from.y();
			double dz = to.z() - from.z();
			// Put somewhere else: there at once.
			float s = dx * dx + dy * dy + dz * dz > 36.0 * Math.max(1.0F, a.def.scale()) ? 1.0F : a.heavy() ? ActorClock.share(shown, a.lastAt, a.nowAt) : share;
			a.share = s;
			a.x = from.x() + dx * s;
			a.y = from.y() + dy * s;
			a.z = from.z() + dz * s;
			a.yaw = Mth.rotLerp(s, from.yaw(), to.yaw());
			a.head = Mth.rotLerp(s, from.head(), to.head());
			a.headPitch = Mth.rotLerp(s, from.headPitch(), to.headPitch()) + VoyageVoices.nod(a, partial);
			a.pitch = Mth.rotLerp(s, from.pitch(), to.pitch());
			a.roll = Mth.rotLerp(s, from.roll(), to.roll());
			a.speed += (a.legs(to.speed(), passed, clientTime > gap + 3) - a.speed) * Math.min(1.0F, passed * 0.35F);
			a.walked += a.speed * passed;
			a.time = time;
			a.actAge = to.actAge() + clientTime + partial;
			a.reactAge = to.reactAge() + clientTime + partial;
			a.poseIn = Math.min(1.0F, a.poseIn + passed / 9.0F);
		}

		com.phiro.sabercraft.client.voyage.vehicle.RideClient.pillion(partial);
	}

	private static void submit(LevelRenderContext context) {
		Minecraft client = Minecraft.getInstance();
		ClientLevel level = client.level;

		if (level == null || !VoyageClient.active()) {
			return;
		}

		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		place(partial);
		boolean shadow = ShaderCompat.renderingShadowPass();
		Vec3 camera = context.levelState().cameraRenderState.pos;
		Frustum frustum = context.levelState().cameraRenderState.cullFrustum;
		Vec3 corner = Vec3.atLowerCornerOf(origin);
		Vec3 eye = camera.subtract(corner);
		eye(eye);
		com.phiro.sabercraft.client.voyage.figure.Figures.level(level, origin);
		com.phiro.sabercraft.client.voyage.figure.Figures.dimmed(true);
		MeshPainter painter = new MeshPainter();
		MeshBuilder b = painter.pen();
		Still.begin();
		drawn = 0;
		shines = !shadow;

		for (ActorView actor : ACTORS.values()) {
			double dx = actor.x - eye.x;
			double dy = actor.y - eye.y;
			double dz = actor.z - eye.z;
			actor.distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

			if (actor.distance > ActorModels.range(actor.model) * Math.max(1.0F, actor.def.scale())) {
				continue;
			}

			float size = ActorModels.size(actor.model);
			double r = Math.max(Math.max(actor.def.radius(), actor.def.height()) * 1.4, size) * actor.def.scale() + 0.6;
			AABB box = new AABB(corner.x + actor.x - r, corner.y + actor.y - (size > 0.0F ? r : r * 0.4), corner.z + actor.z - r, corner.x + actor.x + r,
					corner.y + actor.y + r * 1.6, corner.z + actor.z + r);

			if (!shadow && !frustum.isVisible(box)) {
				continue;
			}

			drawn++;
			double near = actor.def.scale() * Math.max(1.0F, size * 0.22F);
			draw(b, actor, actor.distance < 22.0 * near ? 2 : actor.distance < 52.0 * near ? 1 : 0);
		}

		shines = false;

		if (!shadow) {
			for (Layer layer : LAYERS) {
				b.layer(MeshBuilder.Layer.SOLID).worldLight().white().anim(0).twoSided(false).noLight();
				layer.draw(b, partial, eye, frustum);
			}
		}

		PoseStack pose = context.poseStack();
		float seconds = (level.getGameTime() % 72000L + partial) / 20.0F;
		pose.pushPose();
		pose.translate(corner.x - camera.x, corner.y - camera.y, corner.z - camera.z);
		Still.submit(context.submitNodeCollector(), pose, seconds, shadow ? null : MeshPainter.Look.of(client));

		if (!painter.isEmpty()) {
			painter.light(level, origin, Math.max(FilmPlayer.light(partial), TalkScreen.light(partial)));
			painter.submit(context.submitNodeCollector(), pose, seconds, shadow);
		}

		pose.popPose();
	}

	/** Something an actor holds shines at that point (of the present space of the builder): it lights what is round it ({@link com.phiro.sabercraft.client.planet.Shine}). */
	public static void shine(MeshBuilder b, float x, float y, float z, int colour, double reach, double strength) {
		if (shines) {
			org.joml.Vector3f at = b.point(x, y, z);
			com.phiro.sabercraft.client.planet.Shine.here(new Vec3(origin.getX() + at.x, origin.getY() + at.y, origin.getZ() + at.z), colour, reach, strength);
		}
	}

	/** Draws one actor where it is. */
	static void draw(MeshBuilder b, ActorView actor, int detail) {
		ActorModels.Model model = ActorModels.of(actor.model);
		b.layer(MeshBuilder.Layer.SOLID).worldLight().white().anim(0).twoSided(false).noLight();
		b.push().translate(actor.x, actor.y, actor.z).rotateY(-actor.yaw);

		if (actor.pitch != 0.0F) {
			b.rotateX(actor.pitch);
		}

		if (actor.roll != 0.0F) {
			b.rotateZ(actor.roll);
		}

		float scale = actor.def.scale();

		if (scale != 1.0F) {
			b.scale(scale, scale, scale);
		}

		// (In a ship's drawn rooms they stand in those rooms' light.)
		b.tone(com.phiro.sabercraft.client.voyage.figure.Figures.room(actor));
		b.hurt(actor.hurt());

		if (model == null) {
			if (MISSING.add(actor.model)) {
				SaberCraft.LOGGER.warn("Voyage: no model {}", actor.model);
			}

			ActorModels.unknown(b, actor);
		} else {
			model.draw(b, actor, detail);
		}

		b.hurt(false).tone(null);
		b.pop();
	}

	/** How many were drawn in the last frame (for the tests). */
	public static int drawnForTest() {
		return drawn;
	}
}
