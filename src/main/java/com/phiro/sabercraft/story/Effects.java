package com.phiro.sabercraft.story;

import java.util.List;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.network.StoryCuePayload;

/**
 * Phase 34: what is seen for a moment (sparks, smoke, blasts, short circuits, bolts that strike): the second chapter's own
 * effects, shown by the clients near by, in the first chapter and everywhere outside the story too, in place of Minecraft's
 * particles, which looked coarse beside the rest of the picture.
 */
public final class Effects {
	private static final double NEAR = 64.0;

	private Effects() {
	}

	/** As below, in a colour of its own (bolts). */
	public static void show(ServerLevel level, String name, int rgb, Vec3 at, double size) {
		show(level, "%s#%06x".formatted(name, rgb & 0xFFFFFF), at.x, at.y, at.z, size);
	}

	public static void show(ServerLevel level, String name, Vec3 at, double size) {
		show(level, name, at.x, at.y, at.z, size);
	}

	public static void show(ServerLevel level, String name, double x, double y, double z, double size) {
		StoryCuePayload word = new StoryCuePayload(Story.CUE_EFFECT, "fx", name, (int) Math.round(size * 100.0), List.of(new Vec3(x, y, z)));

		// (Great blasts are seen from further off.)
		double near = NEAR * Math.clamp(size * 0.6, 1.0, 3.0);

		for (ServerPlayer player : level.players()) {
			if (player.distanceToSqr(x, y, z) < near * near && ServerPlayNetworking.canSend(player, StoryCuePayload.TYPE)) {
				ServerPlayNetworking.send(player, word);
			}
		}
	}

	/** Blades on each other, a bolt on steel: warm sparks, the more the stronger. */
	public static void sparks(ServerLevel level, double x, double y, double z, int much) {
		show(level, "sparks", x, y, z, Math.clamp(0.35 + much * 0.03, 0.35, 1.6));
	}

	/** A cable, a field, a console: cold sparks. */
	public static void electric(ServerLevel level, double x, double y, double z, int much) {
		show(level, "electric", x, y, z, Math.clamp(0.3 + much * 0.03, 0.3, 2.2));
	}

	public static void smoke(ServerLevel level, double x, double y, double z, double size) {
		show(level, "smoke", x, y, z, size);
	}
}
