package com.phiro.sabercraft.client.voyage.quest;

import java.util.List;

import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.planet.Weather;
import com.phiro.sabercraft.client.voyage.ActorModels;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.planet.Gale;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: the red pennants that mark a way: one actor ({@code pennants:light}) draws all of them, one at the top of every pole
 * (the marks {@code flag.light.*}). They flutter lazily in the everyday wind; before a gust they rise, in it they stand out
 * straight along the way it pushes, so that one can see it from far away.
 */
final class Pennants {
	private static final int PARTS = 8;
	private static final float LONG = 1.05F;
	private static final float HIGH = 0.40F;
	private static final int RED = 0xDE3A28;

	private Pennants() {
	}

	static void init() {
		ActorModels.add("pennants", 200.0F, 90.0F, Pennants::draw);
	}

	private static void draw(MeshBuilder b, ActorView a, int detail) {
		Minecraft client = Minecraft.getInstance();
		float partial = client.level == null ? 0.0F : client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		double sign = GaleClient.sign(client.level, partial);
		double force = GaleClient.force(client.level, partial);
		// How far they stand out (0: they hang), how fast they beat, and where to.
		float out = (float) Mth.lerp(sign, 0.52, 0.98);
		double beat = a.time * 5.0 + a.memory[0];
		float passed = Mth.clamp(a.time - a.memory[1], 0.0F, 0.1F);
		a.memory[1] = a.time;
		a.memory[0] += (float) (passed * (sign * 6.0 + force * 14.0));
		double wx = Mth.lerp(sign, Weather.WAY.x, Gale.WAY.x);
		double wz = Mth.lerp(sign, Weather.WAY.z, Gale.WAY.z);
		double l = Math.max(0.01, Math.hypot(wx, wz));
		b.layer(MeshBuilder.Layer.SOLID).worldLight().fit(ShipsTiles.SAIL).twoSided(true).colour(RED);
		b.push().rotateY(a.yaw);
		List<OsmaraMap.Mark> marks = OsmaraMap.get().marks("flag." + a.variant + ".");

		for (int i = 0; i < marks.size(); i++) {
			OsmaraMap.Mark mark = marks.get(i);
			flag(b, (float) (mark.x() - a.x), (float) (mark.y() - a.y), (float) (mark.z() - a.z), (float) (wx / l), (float) (wz / l), out, beat + i * 1.7, (float) (0.05 + 0.05 * (1.0 - sign)));
		}

		b.pop();
		b.twoSided(false).white();
	}

	/** One of them, fixed at its pole at (x, y, z) (its upper corner), flying to (dx, dz). */
	private static void flag(MeshBuilder b, float x, float y, float z, float dx, float dz, float out, double beat, float wide) {
		Vector3f up0 = new Vector3f(x, y, z);
		Vector3f low0 = new Vector3f(x, y - HIGH, z);

		for (int i = 1; i <= PARTS; i++) {
			float t = i / (float) PARTS;
			// It sinks with its length when the wind is weak, and waves across.
			float droop = (1.0F - out) * LONG * t * (0.6F + 0.9F * t);
			float along = LONG * t * (0.35F + 0.65F * out);
			float wave = (float) Math.sin(beat - t * 5.2) * wide * (0.3F + t) + (float) Math.sin(beat * 1.7 - t * 9.0) * wide * 0.35F * t;
			float half = HIGH * 0.5F * (1.0F - t * 0.94F);
			float mx = x + dx * along - dz * wave;
			float my = y - HIGH * 0.5F - droop + (float) Math.cos(beat * 0.8 - t * 4.0) * 0.02F * t;
			float mz = z + dz * along + dx * wave;
			Vector3f up1 = new Vector3f(mx, my + half, mz);
			Vector3f low1 = new Vector3f(mx, my - half, mz);
			b.quad(up0, up1, low1, low0, (i - 1) / (float) PARTS, 0.0F, t, 1.0F, new Vector3f(-dz, 0.0F, dx));
			up0 = up1;
			low0 = low1;
		}
	}
}
