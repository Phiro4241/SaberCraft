package com.phiro.sabercraft.client.planet;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: the wind of the planet and what it does: how far it has blown (dust and streaks move with
 * it), its gusts, and whether the player's eye is out in it or safe in a room.
 */
public final class Weather {
	/** The way the wind blows, always the same: from the Trench to the farms. */
	public static final Vec3 WAY = new Vec3(0.8, 0.0, 0.6);
	private static double wind;
	private static double windBefore;
	private static float out = 1.0F;
	private static float outBefore = 1.0F;
	/** Where the eye was a tick ago. */
	private static Vec3 last = Vec3.ZERO;

	private Weather() {
	}

	static void tick(Minecraft client) {
		windBefore = wind;
		wind += speed(client.level == null ? 0L : client.level.getGameTime());

		if (wind > 40000.0) {
			wind -= 40000.0;
			windBefore -= 40000.0;
		}

		Vec3 eye = client.gameRenderer.mainCamera().position();
		net.minecraft.core.BlockPos origin = OsmaraClient.origin();
		boolean room = origin != null && OsmaraAir.indoors(eye.x - origin.getX(), eye.y, eye.z - origin.getZ());
		outBefore = out;
		out += Mth.clamp((room ? 0.0F : 1.0F) - out, -0.12F, 0.12F);

		if (eye.distanceToSqr(last) > 36.0) {
			// (A cut of a film, a way travelled.)
			out = room ? 0.0F : 1.0F;
			outBefore = out;
		}

		last = eye;
	}

	/** Blocks the wind goes in a tick now, with its gusts. */
	public static double speed(long time) {
		double t = time * 0.02;
		double gust = 0.72 + 0.20 * Math.sin(t) + 0.12 * Math.sin(t * 2.7 + 1.0);
		return (0.05 + 0.62 * OsmaraClient.weather(1.0F)) * gust;
	}

	/** How far the wind has blown since the beginning (blocks). */
	public static double wind(float partial) {
		return windBefore + (wind - windBefore) * partial;
	}

	/** 1: the eye is in the open, 0: in a room. */
	public static float outside(float partial) {
		return outBefore + (out - outBefore) * partial;
	}
}
