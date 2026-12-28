package com.phiro.sabercraft.client.voyage.vehicle;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: what this client's player sits in instead of walking: a speeder, a boat, a gunner's seat, a
 * fighter. Whoever holds the seat moves the player, has the camera and the attack key. One place where
 * the game's hooks ask, so that they stay small; one at a time.
 */
public final class Seat {
	/** The camera of a frame; outside: the player is drawn. */
	public record View(Vec3 at, float yaw, float pitch, float roll, boolean outside) {
	}

	/** What one sits in. */
	public interface Holder {
		/** Once a tick instead of walking. */
		void move(LocalPlayer player);

		/** The camera now, or null: the game's own. */
		@Nullable View view(float partial);

		/** What the field of view is multiplied with. */
		default float fov(float partial) {
			return 1.0F;
		}

		/** Whether the row of items, the hands and the crosshair are out of the way. */
		default boolean bare() {
			return true;
		}

		/** The player sits (drawn so) at these angles, or null: stands as always. */
		default float @Nullable [] posture(float partial) {
			return null;
		}
	}

	private static @Nullable Holder now;
	/** Whether the player sat a tick ago, and which way they looked when they sat down. */
	private static boolean sat;
	private static float yaw;

	private Seat() {
	}

	/** Once a tick: which way somebody sits who has just sat down. */
	public static void tick(Minecraft client) {
		boolean sits = client.player != null && sits();

		if (sits && !sat) {
			yaw = client.player.getYRot();
		}

		sat = sits;
	}

	/** Takes the seat (from whoever had it). */
	public static void take(Holder holder) {
		now = holder;
	}

	/** Gives it back, if it is theirs. */
	public static void leave(Holder holder) {
		if (now == holder) {
			now = null;
		}
	}

	public static @Nullable Holder holder() {
		return now;
	}

	public static boolean taken() {
		return now != null;
	}

	/** Whether the usual things on the screen are out of the way now. */
	public static boolean bare() {
		return now != null && now.bare();
	}

	/** Instead of the player's own walking. Returns whether it was done. */
	public static boolean travel(Player player) {
		if (now == null || !(player instanceof LocalPlayer local) || local != Minecraft.getInstance().player) {
			return false;
		}

		now.move(local);
		return true;
	}

	public static @Nullable View view(float partial) {
		return now == null || Minecraft.getInstance().player == null ? null : now.view(partial);
	}

	public static float fov(float partial) {
		return now == null ? 1.0F : now.fov(partial);
	}

	/** How the player is drawn: pitch, roll, yaw of what they sit in; null: as always. */
	public static float @Nullable [] posture(Object entity, float partial) {
		if (entity != Minecraft.getInstance().player) {
			return null;
		}

		if (now == null) {
			// On an edge, a bench, the ground: the story says so. The legs stay where they are, only the head looks round.
			return sits() ? new float[] {0.0F, 0.0F, sat ? yaw : Minecraft.getInstance().player.getViewYRot(partial), 2.0F, 0.0F} : null;
		}

		return now.posture(partial);
	}

	/** Whether the player sits down where they are (flag {@code tmp.sits}): drawn so, and with the eyes lower. */
	public static boolean sits() {
		return com.phiro.sabercraft.client.voyage.VoyageClient.has("tmp.sits");
	}

	/** The eye of the camera from a point backwards, no further than the next wall. */
	static double room(Vec3 from, Vec3 way, double most) {
		Minecraft client = Minecraft.getInstance();
		double free = most;

		for (int i = 0; i < 4; i++) {
			Vec3 off = new Vec3((i & 1) * 0.3 - 0.15, (i >> 1) * 0.3 - 0.15, (i & 1) * 0.2 - 0.1);
			var hit = client.level.clip(new net.minecraft.world.level.ClipContext(from.add(off), from.add(off).add(way.scale(most + 0.3)),
					net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, client.player));

			if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
				free = Math.min(free, hit.getLocation().distanceTo(from.add(off)) - 0.3);
			}
		}

		return Math.max(0.4, free);
	}

	static Vec3 way(float yaw, float pitch) {
		return Vec3.directionFromRotation(pitch, yaw);
	}

	/** Where the camera is now. */
	static Vec3 eye() {
		Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
		return camera.position();
	}
}
