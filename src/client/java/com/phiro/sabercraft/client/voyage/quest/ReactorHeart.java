package com.phiro.sabercraft.client.voyage.quest;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.CreaturesTiles;
import com.phiro.sabercraft.client.interior.tiles.ImperialTiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorModels;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.figure.Sparks;
import com.phiro.sabercraft.planet.area.dusk.DuskHeart;

/**
 * Phase 34: what burns in a station's reactor, and what feeds it. Its place is the foot of the column. The state says how it does: bits 0 to 2 the strain (0: it
 * runs quietly, blue, slow rings of light climb in it; 1 to 4: fewer and fewer nodes carry all of it, it turns amber and red, faster, it flickers and strikes out;
 * 5: it goes out, from the top down; 6: dark); bits 3 to 7 which of the five nodes are off; bits 8 to 10 the node that lies open (1 to 5; 0: none).
 */
final class ReactorHeart {
	private static final int CALM = 0x8FE4F2;
	private static final int AMBER = 0xFFAE48;
	private static final int RED = 0xFF3E2C;
	private static final int[] RIBBONS = {0xE9FDFF, 0x8FE4F2, 0x5CC4DC, 0xB6F2FA, 0x3FA6C6, 0x7BDCEC};
	/** The floor of the walk round it, over its foot; how high it is. */
	private static final float WALK = 10.0F;
	private static final float HIGH = 15.0F;
	/** How long its light takes to go out (seconds). */
	private static final float DIES = 2.3F;

	/** What moves on from frame to frame. */
	private static final class Kept {
		float clock = Float.NaN;
		float strain;
		float turn;
		float flow;
		float rise;
		float dying = -1.0F;
	}

	private ReactorHeart() {
	}

	static void init() {
		ActorModels.add("dusk_heart", 72.0F, 17.0F, ReactorHeart::draw);
	}

	private static void draw(MeshBuilder b, ActorView a, int detail) {
		Kept k = a.kept instanceof Kept one ? one : new Kept();
		a.kept = k;
		int state = a.state();
		int level = state & 7;
		float now = a.time;
		float dt = Float.isNaN(k.clock) ? 0.0F : Mth.clamp(now - k.clock, 0.0F, 0.1F);
		float want = Math.min(4, level) / 4.0F;
		k.strain = Float.isNaN(k.clock) ? want : Mth.lerp(Math.min(1.0F, dt * 1.6F), k.strain, want);
		k.clock = now;
		float s = k.strain;
		k.turn += dt * (0.35F + 2.6F * s * s);
		k.flow += dt * (0.32F + 0.95F * s);
		k.rise += dt * (0.22F + 0.75F * s);

		if (level >= 5) {
			k.dying = level == 6 ? DIES : Math.max(0.0F, k.dying) + dt;
		} else {
			k.dying = -1.0F;
		}

		float left = k.dying < 0.0F ? 1.0F : 1.0F - k.dying / DIES;

		if (left <= 0.0F) {
			return;
		}

		int colour = s < 0.5F ? mix(CALM, AMBER, s * 2.0F) : mix(AMBER, RED, s * 2.0F - 1.0F);
		// It breathes; the more it has to carry, the more it stumbles.
		float beat = 0.5F + 0.5F * Mth.sin(k.rise * Mth.TWO_PI);
		float stumble = hash(Mth.floor(now * 15.0F), 3);
		float light = (0.86F + 0.14F * beat) * (1.0F - 0.55F * s * (stumble > 0.72F ? stumble : 0.0F));

		if (k.dying >= 0.0F) {
			light *= hash(Mth.floor(now * 22.0F), 5) > 0.25F + 0.4F * (1.0F - left) ? 1.0F : 0.25F;
		}

		float top = HIGH * (k.dying < 0.0F ? 1.0F : left * left);
		column(b, k, colour, s, light, top, now, detail);
		nodes(b, k, state, colour, s, light * (k.dying < 0.0F ? 1.0F : 0.0F), now, detail);

		// Its light on everything round it.
		ActorScene.shine(b, 0.0F, Math.min(top, 12.4F), 0.0F, colour, 19.0, (0.55 + 0.55 * s) * light);
		ActorScene.shine(b, 0.0F, Math.min(top, 5.0F), 0.0F, colour, 13.0, 0.7 * light);
	}

	private static void column(MeshBuilder b, Kept k, int colour, float s, float light, float top, float now, int detail) {
		int steps = detail == 2 ? 30 : detail == 1 ? 16 : 8;
		b.push().layer(MeshBuilder.Layer.SOLID).fullBright().twoSided(true).fit(ImperialTiles.SOFT_LAMP);
		Vector3f[] line = new Vector3f[4];

		for (int i = 0; i < 12; i++) {
			float a0 = i * Mth.PI / 6.0F;
			float wide = Mth.PI / 6.0F * (i % 3 == 0 ? 0.62F : 1.04F);
			b.colour(dim(mix(RIBBONS[i % 6], colour, 0.25F + 0.65F * Math.min(1.0F, s * 1.6F)), light * (0.8F + 0.2F * hash(i, 7))));
			float before = 0.0F;

			for (int j = 0; j <= steps; j++) {
				float y = HIGH * j / steps;
				float t = a0 + y * 0.27F + k.turn + (0.12F + 0.25F * s) * Mth.sin(y * 1.3F + a0 + k.turn * 1.7F);
				float r = 1.02F + (0.18F + 0.24F * s) * Mth.sin(y * 0.9F + a0 * 2.0F - k.turn * 2.3F);
				Vector3f p = new Vector3f(Mth.cos(t) * r, Math.min(y, top), Mth.sin(t) * r);
				Vector3f q = new Vector3f(Mth.cos(t + wide) * r, Math.min(y, top), Mth.sin(t + wide) * r);

				if (j > 0 && before < top) {
					b.quad(line[0], line[1], q, p, 0.1F, 0.1F, 0.9F, 0.9F, p);
				}

				line[0] = p;
				line[1] = q;
				before = y;
			}
		}

		b.colour(dim(mix(0xF4FFFF, colour, 0.35F * s), 0.55F + 0.45F * light));

		if (top > 0.4F) {
			b.can(new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f(0.0F, top, 0.0F), 0.66F, 0.66F, 10, 1.0F, false, true);
		}

		b.twoSided(false).white().pop();
		// Rings of light that climb in it, and what of its shine stands in the air.
		int rings = s < 0.3F ? 3 : 5;

		for (int i = 0; i < rings; i++) {
			float p = Mth.frac(k.rise * 0.6F + i / (float) rings);
			float y = -2.0F + p * (HIGH + 2.0F);
			float on = Mth.sin(p * Mth.PI) * light;

			if (y < top && on > 0.05F) {
				hoop(b, y, 1.98F, 0.34F, alpha(mix(colour, 0xFFFFFF, 0.35F), on * 0.75F), detail);
			}
		}

		for (int i = 0; i < 5; i++) {
			float y = 1.5F + i * 3.0F;

			if (y < top) {
				Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, 0.0F, y, 0.0F, 3.6F + 0.8F * s, 0.0F, alpha(colour, (0.16F + 0.2F * s) * light));
			}
		}

		// Overloaded it strikes out at its own frame.
		int strikes = Math.round(s * 5.0F);

		for (int i = 0; i < strikes; i++) {
			int turn = Mth.floor(now * 7.0F + i * 0.37F);

			if (hash(turn, 11 + i) < 0.3F + 0.4F * s) {
				float y = 3.0F + hash(turn, 23 + i) * 11.0F;
				float t = hash(turn, 31 + i) * Mth.TWO_PI;

				if (y < top) {
					bolt(b, new Vec3(Mth.cos(t) * 1.1, y, Mth.sin(t) * 1.1), new Vec3(Mth.cos(t + 0.5) * 3.3, y + hash(turn, 41 + i) * 3.0 - 1.5, Mth.sin(t + 0.5) * 3.3), 0.07F, mix(colour, 0xFFFFFF, 0.4F), 0.9F, now, i + 50, detail);
				}
			}
		}
	}

	/** Every node that runs gives its share: from the ball to its rod, from the rod to the column. */
	private static void nodes(MeshBuilder b, Kept k, int state, int colour, float s, float light, float now, int detail) {
		if (light <= 0.02F) {
			return;
		}

		int open = state >> 8 & 7;

		for (int n = 0; n < 5; n++) {
			if ((state >> 3 + n & 1) != 0) {
				continue;
			}

			double angle = Math.toRadians(DuskHeart.nodeAngle(n + 1));
			double c = Math.cos(angle);
			double d = Math.sin(angle);
			Vec3 ball = new Vec3(c * DuskHeart.NODE, WALK + 1.98, d * DuskHeart.NODE);
			Vec3 rod = new Vec3(c * DuskHeart.ROD, WALK + 1.95, d * DuskHeart.ROD);
			Vec3 core = new Vec3(c * 1.9, WALK + 2.6, d * 1.9);
			bolt(b, ball, rod, 0.05F + 0.035F * s, mix(colour, 0xFFFFFF, 0.3F), (0.5F + 0.4F * s) * light, now, n, detail);
			int beads = detail == 0 ? 2 : 5;

			for (int i = 0; i < beads; i++) {
				float p = Mth.frac(k.flow + (i + n * 0.2F) / beads);
				// (First to the rod, then in one leap to the column.)
				Vec3 at = p < 0.45F ? ball.lerp(rod, p / 0.45F) : rod.lerp(core, (p - 0.45F) / 0.55F).add(0.0, 0.9 * Math.sin((p - 0.45F) / 0.55F * Math.PI), 0.0);
				float size = 0.13F + 0.12F * s + (p > 0.45F ? 0.05F : 0.0F);
				Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, (float) at.x, (float) at.y, (float) at.z, size * 2.2F, 0.0F, alpha(colour, 0.7F * light));
				Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, (float) at.x, (float) at.y, (float) at.z, size * 0.9F, 0.0F, alpha(0xFFFFFF, light));
			}

			int turn = Mth.floor(now * 5.0F + n * 0.21F);

			if (hash(turn, 60 + n) < 0.12F + 0.55F * s) {
				bolt(b, rod, core, 0.06F + 0.05F * s, mix(colour, 0xFFFFFF, 0.35F), 0.85F * light, now, 70 + n, detail);
			}

			if (n + 1 == open) {
				// The one that can be taken hold of now: a white pulse, seen across the whole hall.
				float pulse = 0.5F + 0.5F * Mth.sin(now * 5.2F);
				Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, (float) ball.x, (float) ball.y, (float) ball.z, 0.9F + 0.5F * pulse, 0.0F, alpha(0xFFFFFF, 0.55F + 0.35F * pulse));

				for (int i = 0; i < 3; i++) {
					float p = Mth.frac(now * 0.7F + i / 3.0F);
					b.push().translate(ball.x, 0.0, ball.z);
					hoop(b, WALK + 0.15F + p * 3.4F, 0.95F - 0.35F * p, 0.16F, alpha(0xFFFFFF, 0.75F * Mth.sin(p * Mth.PI)), detail);
					b.pop();
				}

				ActorScene.shine(b, (float) ball.x, (float) ball.y, (float) ball.z, 0xF4FBFF, 7.0, 0.8 + 0.6 * pulse);
			} else {
				ActorScene.shine(b, (float) ball.x, (float) ball.y, (float) ball.z, colour, 5.0, 0.55 * light);
			}
		}
	}

	/** An upright band of light round the middle, brightest in its middle height. */
	private static void hoop(MeshBuilder b, float y, float r, float half, int argb, int detail) {
		int n = detail == 2 ? 20 : 10;

		for (int i = 0; i < n; i++) {
			float t0 = i * Mth.TWO_PI / n;
			float t1 = (i + 1) * Mth.TWO_PI / n;
			Vector3f p = b.point(Mth.cos(t0) * r, y, Mth.sin(t0) * r);
			Vector3f q = b.point(Mth.cos(t1) * r, y, Mth.sin(t1) * r);
			strip(b, p, q, 0.0F, half, 0.0F, argb);
		}
	}

	/** Lightning between two points: another one a dozen times a second. */
	private static void bolt(MeshBuilder b, Vec3 from, Vec3 to, float half, int rgb, float on, float now, int which, int detail) {
		int n = detail == 2 ? 9 : 5;
		int turn = Mth.floor(now * 13.0F + which * 0.31F) * 97 + which;
		double wild = from.distanceTo(to) * 0.06;
		Vector3f before = b.point((float) from.x, (float) from.y, (float) from.z);
		Vec3 eye = ActorScene.eye();

		for (int i = 1; i <= n; i++) {
			Vec3 p = from.lerp(to, i / (double) n);

			if (i < n) {
				p = p.add((hash(turn, i * 3) - 0.5) * 2.0 * wild, (hash(turn, i * 3 + 1) - 0.5) * 2.0 * wild, (hash(turn, i * 3 + 2) - 0.5) * 2.0 * wild);
			}

			Vector3f next = b.point((float) p.x, (float) p.y, (float) p.z);
			// Turned to whoever looks.
			Vector3f way = new Vector3f(next).sub(before);
			Vector3f look = new Vector3f((float) eye.x, (float) eye.y, (float) eye.z).sub(before);
			Vector3f side = way.cross(look, new Vector3f());

			if (side.lengthSquared() > 1.0E-8F) {
				side.normalize();
				strip(b, before, next, side.x * half * 3.0F, side.y * half * 3.0F, side.z * half * 3.0F, alpha(rgb, on * 0.45F));
				strip(b, before, next, side.x * half, side.y * half, side.z * half, alpha(0xFFFFFF, on));
			}

			before = next;
		}
	}

	/** A strip of light from p to q (of the base space), so wide to both sides. */
	private static void strip(MeshBuilder b, Vector3f p, Vector3f q, float sx, float sy, float sz, int argb) {
		int tile = CreaturesTiles.GLOW_LINE;
		float u0 = MeshBuilder.atlasU(tile, 0.0F);
		float u1 = MeshBuilder.atlasU(tile, 1.0F);
		float v0 = MeshBuilder.atlasV(tile, 0.0F);
		float v1 = MeshBuilder.atlasV(tile, 1.0F);
		int[] colours = {argb, argb, argb, argb};
		b.raw(MeshBuilder.Layer.GLOW, new float[] {p.x + sx, p.y + sy, p.z + sz, u0, v0, p.x - sx, p.y - sy, p.z - sz, u0, v1, q.x - sx, q.y - sy, q.z - sz, u1, v1, q.x + sx, q.y + sy, q.z + sz, u1, v0}, 0.0F, 1.0F, 0.0F, colours, -1, 0);
		b.raw(MeshBuilder.Layer.GLOW, new float[] {q.x + sx, q.y + sy, q.z + sz, u1, v0, q.x - sx, q.y - sy, q.z - sz, u1, v1, p.x - sx, p.y - sy, p.z - sz, u0, v1, p.x + sx, p.y + sy, p.z + sz, u0, v0}, 0.0F, 1.0F, 0.0F, colours, -1, 0);
	}

	private static float hash(int a, int b) {
		int h = a * 73856093 ^ b * 19349663;
		h = (h ^ h >>> 13) * 1274126177;
		return ((h ^ h >>> 16) & 0xFFFF) / 65535.0F;
	}

	private static int alpha(int rgb, float a) {
		return Mth.clamp((int) (a * 255.0F), 0, 255) << 24 | rgb & 0xFFFFFF;
	}

	private static int dim(int rgb, float k) {
		return mix(0x000000, rgb, Mth.clamp(k, 0.0F, 1.0F));
	}

	private static int mix(int a, int b, float t) {
		int r = Math.round(Mth.lerp(t, a >> 16 & 255, b >> 16 & 255));
		int g = Math.round(Mth.lerp(t, a >> 8 & 255, b >> 8 & 255));
		int c = Math.round(Mth.lerp(t, a & 255, b & 255));
		return r << 16 | g << 8 | c;
	}
}
