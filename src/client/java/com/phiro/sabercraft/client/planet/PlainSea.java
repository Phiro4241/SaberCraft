package com.phiro.sabercraft.client.planet;

import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.planet.Swell;

/**
 * Phase 34: the sea of fog in its plain form, for players with a shader pack (the air is not painted
 * by {@link OsmaraAir} then): a few thin veils over each other that rise and fall with the same swell,
 * so that the tide is there to be seen and boats ride on something. Rings round the eye, coarser
 * the farther off; what is below it the game's own fog hides.
 */
final class PlainSea {
	private static final float[] RINGS = {0.0F, 4.0F, 9.0F, 16.0F, 25.0F, 37.0F, 53.0F, 74.0F, 102.0F, 140.0F, 190.0F, 260.0F};
	private static final int PARTS = 44;
	/** The veils from below: how far under the surface, how thick (0 to 255). */
	private static final float[][] VEILS = {{3.2F, 150.0F}, {1.5F, 120.0F}, {0.0F, 96.0F}};

	private PlainSea() {
	}

	static void draw(MeshBuilder b, float partial, Vec3 eye, Frustum frustum) {
		ClientLevel level = Minecraft.getInstance().level;
		float tide = OsmaraClient.tide(partial);

		if (level == null || tide <= 0.0F || !OsmaraClient.active() || OsmaraClient.space() || OsmaraAir.painting() || eye.y < tide - 1.0F || OsmaraAir.indoors(eye.x, eye.y, eye.z)) {
			return;
		}

		double seconds = Swell.seconds(level.getGameTime(), partial);
		double hour = OsmaraClient.hour(partial);
		// By day it takes the colour of the air over it, at night its backs shine a little.
		float day = Mth.clamp((OsmaraSky.number(hour, 0) - 0.34F) / 0.5F, 0.0F, 1.0F);
		int colour = mix(OsmaraSky.tideColour(hour), OsmaraSky.fog(hour, partial), 0.5F * day);
		int crest = mix(colour, 0x9FF0E0, 0.06F + 0.16F * (1.0F - day));
		Vec3 world = Minecraft.getInstance().gameRenderer.mainCamera().position();
		double ox = world.x - eye.x;
		double oz = world.z - eye.z;
		Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F);
		Vector3f[][] at = new Vector3f[RINGS.length][PARTS + 1];
		b.shadedAs(up).layer(MeshBuilder.Layer.HOLO).fullBright().fit(InteriorAtlas.WHITE);

		for (int r = 0; r < RINGS.length; r++) {
			for (int i = 0; i <= PARTS; i++) {
				double a = Math.PI * 2.0 * i / PARTS;
				double x = eye.x + Math.cos(a) * RINGS[r];
				double z = eye.z + Math.sin(a) * RINGS[r];
				at[r][i] = new Vector3f((float) x, (float) (tide + Swell.height(x, z, seconds) + Surges.height(x, z, partial)), (float) z);
			}
		}

		for (float[] veil : VEILS) {
			for (int r = RINGS.length - 2; r >= 0; r--) {
				for (int i = 0; i < PARTS; i++) {
					Vector3f p = new Vector3f(at[r][i]).sub(0.0F, veil[0], 0.0F);
					Vector3f q = new Vector3f(at[r][i + 1]).sub(0.0F, veil[0], 0.0F);
					Vector3f s = new Vector3f(at[r + 1][i + 1]).sub(0.0F, veil[0], 0.0F);
					Vector3f t = new Vector3f(at[r + 1][i]).sub(0.0F, veil[0], 0.0F);

					if (!frustum.isVisible(new AABB(Math.min(p.x, Math.min(q.x, Math.min(s.x, t.x))) + ox, tide - 5.0, Math.min(p.z, Math.min(q.z, Math.min(s.z, t.z))) + oz,
							Math.max(p.x, Math.max(q.x, Math.max(s.x, t.x))) + ox, tide + 1.0, Math.max(p.z, Math.max(q.z, Math.max(s.z, t.z))) + oz))) {
						continue;
					}

					float high = (p.y + s.y) * 0.5F + veil[0] - tide;
					b.colourAlpha((int) veil[1] << 24 | mix(colour, crest, Mth.clamp(0.5F + high * 0.8F, 0.0F, 1.0F)));
					b.quad(p, q, s, t, 0.0F, 0.0F, 1.0F, 1.0F, up);
				}
			}
		}

		b.white().shadedAs(null);
	}

	private static int mix(int from, int to, float t) {
		int r = (int) Mth.lerp(t, from >> 16 & 255, to >> 16 & 255);
		int g = (int) Mth.lerp(t, from >> 8 & 255, to >> 8 & 255);
		int b = (int) Mth.lerp(t, from & 255, to & 255);
		return r << 16 | g << 8 | b;
	}
}
