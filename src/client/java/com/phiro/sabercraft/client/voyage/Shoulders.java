package com.phiro.sabercraft.client.voyage;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.voyage.vehicle.Seat;
import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.People;

/**
 * Phase 34: the player and those who stand about do not go through each other: whoever walks into somebody slides past
 * their shoulder, and whoever stops in them is let out. It is a push, no wall (nobody can shut a door with their back):
 * who goes on against it for a moment comes through, and by then the other one has made room (see {@code Room}).
 */
public final class Shoulders {
	/** Half the width of the player, and of somebody else at the shoulders. */
	private static final double MINE = 0.26;
	/** So strong it pushes at most (blocks a tick, a tick). */
	private static final double MOST = 0.045;
	/** So long one has to lean on somebody until they are no hindrance any more (ticks). */
	private static final int LEANS = 30;

	private static int leant;

	private Shoulders() {
	}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(Shoulders::tick);
	}

	private static void tick(Minecraft client) {
		LocalPlayer player = client.player;

		if (player == null || client.isPaused() || !VoyageClient.active()) {
			leant = 0;
			return;
		}

		if (FilmPlayer.running() || Seat.taken() || player.isPassenger() || player.isSpectator() || player.getAbilities().flying || !player.isAlive() || VoyageClient.has("tmp.sits")) {
			return;
		}

		Vec3 at = player.position().subtract(Vec3.atLowerCornerOf(ActorScene.origin()));
		double x = 0.0;
		double z = 0.0;

		for (ActorView a : ActorScene.actors()) {
			if (a.pose == Actor.Pose.DOWN || a.pose == Actor.Pose.RIDE || a.pose == Actor.Pose.SWIM || a.def.radius() > 0.7F || a.def.height() < 1.0F || a.flag(VoyageActorsPayload.ENEMY) || a.flag(VoyageActorsPayload.WILD) || a.flag(VoyageActorsPayload.SOLID) || !People.known(a.def.look())) {
				continue;
			}

			double dx = at.x - a.x;
			double dz = at.z - a.z;
			double far = Math.hypot(dx, dz);
			double deep = MINE + Math.min(0.3, a.def.radius()) * a.def.scale() - far;

			if (deep <= 0.0 || at.y > a.y + a.def.height() * a.def.scale() - 0.2 || at.y + 1.8 < a.y) {
				continue;
			}

			double push = Math.min(MOST, deep * 0.16);
			// (Exactly in them: out the way one looks from.)
			double yaw = Math.toRadians(player.getYRot());
			x += far < 0.02 ? Math.sin(yaw) * push : dx / far * push;
			z += far < 0.02 ? -Math.cos(yaw) * push : dz / far * push;
		}

		if (x == 0.0 && z == 0.0) {
			leant = Math.max(0, leant - 1);
			return;
		}

		if (leant < LEANS * 2) {
			leant++;
		}

		double lets = leant <= LEANS ? 1.0 : Math.max(0.0, 1.0 - (leant - LEANS) / 10.0);
		player.setDeltaMovement(player.getDeltaMovement().add(x * lets, 0.0, z * lets));
	}
}
