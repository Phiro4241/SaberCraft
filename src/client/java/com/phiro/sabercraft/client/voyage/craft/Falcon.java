package com.phiro.sabercraft.client.voyage.craft;

import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_CEILING;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_CEILING_LIGHT_GLOW;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_COCKPIT_GLASS;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_DISH;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_ENGINE_GLOW;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_FLOOR_PLATE;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_HATCH;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_HULL_A;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_HULL_B;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_HULL_GREEBLE;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_HULL_VENTS;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_METAL;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_METAL_DARK;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_PIPE_GREY;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_WALL_PAD;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_WALL_RIB;
import static com.phiro.sabercraft.client.interior.InteriorAtlas.FAL_WALL_TECH;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;

/**
 * Phase 34: the Falcon as one walks round it on a landing pad: 28 blocks long, the belly at 2.6. Zero is
 * the ground under the middle of the saucer, the fork points to +z, the cockpit is on its right (-x),
 * the ramp comes down behind it. The one a player flies is the same, drawn smaller ({@code ShipHulls}).
 */
public final class Falcon {
	/** Saucer: distance from the middle, height of the top and of the belly there. */
	private static final float[][] RINGS = {{11.0F, 4.45F, 3.45F}, {10.2F, 4.78F, 3.12F}, {7.4F, 5.28F, 2.82F}, {4.4F, 5.62F, 2.66F}, {2.0F, 5.78F, 2.60F}};
	private static final int SECTORS = 32;
	/** The hinge of the ramp and how it lies when down. */
	static final float RAMP_X = -4.6F;
	static final float RAMP_Y = 2.75F;
	static final float RAMP_Z = -3.0F;
	private static final float RAMP_LENGTH = 6.8F;
	private static final float RAMP_WIDE = 1.15F;

	private Falcon() {
	}

	/** For the preview tool. */
	static void preview(MeshBuilder b) {
		draw(b, 1.0F, 0.0F, 0.0F, true, 2, 1.0F);
	}

	static void previewFlying(MeshBuilder b) {
		b.translate(0.0, 6.0, 0.0).rotateX(-8.0F).rotateZ(-18.0F);
		draw(b, 0.0F, 1.0F, 1.0F, true, 2, 1.0F);
	}

	/**
	 * ramp 0..1: down; fly 0..1: legs in; power 0..1: engines; lamps: whether its lights burn; detail as for
	 * actors.
	 */
	public static void draw(MeshBuilder b, float ramp, float fly, float power, boolean lamps, int detail, float seconds) {
		b.layer(Layer.SOLID).worldLight().white();
		saucer(b, detail, ramp > 0.01F && detail > 0);
		fork(b, detail);
		cockpit(b, lamps, detail);
		collars(b, detail);
		back(b, power, seconds, detail);

		if (detail > 0) {
			dish(b, seconds, detail);
			guns(b, 5.76F, 1.0F, seconds, detail);
			guns(b, 2.62F, -1.0F, seconds, detail);
			greebles(b, detail);
		}

		if (fly < 0.99F) {
			legs(b, fly, detail);
		}

		ramp(b, ramp, lamps, seconds, detail);
		lights(b, lamps, fly, seconds, detail);
		b.layer(Layer.SOLID).worldLight().white();
	}

	private static float sin(double degrees) {
		return (float) Math.sin(Math.toRadians(degrees));
	}

	private static float cos(double degrees) {
		return (float) Math.cos(Math.toRadians(degrees));
	}

	private static int hash(int a, int b) {
		int h = a * 73856093 ^ b * 19349663;
		h ^= h >>> 13;
		return (h * 0x5bd1e995) >>> 8;
	}


	/** Where the shaft of the ramp is cut into the belly: from the door inside to near the rim. */
	private static final float SHAFT_IN = RAMP_Z - 1.0F;
	private static final float SHAFT_OUT = RAMP_Z - 6.1F;

	private static void saucer(MeshBuilder b, int detail, boolean open) {
		int sectors = detail == 0 ? 16 : SECTORS;
		float step = 360.0F / sectors;

		for (int i = 0; i < sectors; i++) {
			float a0 = i * step;
			float a1 = a0 + step;
			float s0 = sin(a0);
			float c0 = cos(a0);
			float s1 = sin(a1);
			float c1 = cos(a1);

			for (int r = 0; r + 1 < RINGS.length; r++) {
				float[] o = RINGS[r];
				float[] n = RINGS[r + 1];
				int h = hash(i, r);
				int kind = h % 13;
				int tile = kind < 6 ? FAL_HULL_A : kind < 10 ? FAL_HULL_B : FAL_HULL_VENTS;
				b.fit(tile).colour(tint(h));
				b.quad(new Vector3f(s0 * o[0], o[1], c0 * o[0]), new Vector3f(s1 * o[0], o[1], c1 * o[0]), new Vector3f(s1 * n[0], n[1], c1 * n[0]), new Vector3f(s0 * n[0], n[1], c0 * n[0]), 0, 0, 1, 1,
						new Vector3f(s0 + s1, 4.0F, c0 + c1));
				h = hash(i + 77, r + 3);
				b.fit(h % 11 < 7 ? FAL_HULL_A : FAL_HULL_GREEBLE).colour(tint(h));
				Vector3f under = new Vector3f(s0 + s1, -4.0F, c0 + c1);
				float x0 = RAMP_X - RAMP_WIDE;
				float x1 = RAMP_X + RAMP_WIDE;

				if (open && s0 < 0.1F && c0 < 0.1F && o[0] > 4.0F) {
					// Round the shaft of the ramp.
					List<float[]> plate = List.of(new float[] {s0 * n[0], n[2], c0 * n[0], 0, 0}, new float[] {s1 * n[0], n[2], c1 * n[0], 1, 0}, new float[] {s1 * o[0], o[2], c1 * o[0], 1, 1},
							new float[] {s0 * o[0], o[2], c0 * o[0], 0, 1});
					b.patch(cut(plate, 0, x0, -1), under).patch(cut(plate, 0, x1, 1), under);
					List<float[]> between = cut(cut(plate, 0, x0, 1), 0, x1, -1);
					b.patch(cut(between, 2, SHAFT_OUT, -1), under).patch(cut(between, 2, SHAFT_IN, 1), under);
				} else {
					b.quad(new Vector3f(s0 * n[0], n[2], c0 * n[0]), new Vector3f(s1 * n[0], n[2], c1 * n[0]), new Vector3f(s1 * o[0], o[2], c1 * o[0]), new Vector3f(s0 * o[0], o[2], c0 * o[0]), 0, 0, 1, 1, under);
				}
			}

			// The rim: machinery between the two shells (the engine takes the back of it).
			float mid = a0 + step * 0.5F;
			boolean engine = mid > 122.0F && mid < 238.0F;

			if (!engine) {
				b.white().fit(FAL_HULL_GREEBLE);
				b.quad(new Vector3f(s0 * 10.75F, 4.42F, c0 * 10.75F), new Vector3f(s1 * 10.75F, 4.42F, c1 * 10.75F), new Vector3f(s1 * 10.75F, 3.48F, c1 * 10.75F), new Vector3f(s0 * 10.75F, 3.48F, c0 * 10.75F), 0, 0, 1,
						1, new Vector3f(s0 + s1, 0.0F, c0 + c1));

				if (detail > 0) {
					// Lips of the shells over it.
					b.fit(FAL_METAL).colour(0xC9C4B8);
					lip(b, s0, c0, s1, c1, 4.45F, true);
					lip(b, s0, c0, s1, c1, 3.45F, false);
				}
			}

			// Ribs across the plates, every other one.
			if (detail > 0 && i % 4 == 0) {
				b.fit(FAL_METAL).colour(0xB8B2A6);
				b.pipe(0.10F, 4, s0 * 10.9F, 4.50F, c0 * 10.9F, s0 * 7.4F, 5.31F, c0 * 7.4F, s0 * 2.2F, 5.78F, c0 * 2.2F);
			}
		}

		// The round lids in the middle.
		b.white().fit(FAL_METAL);
		b.can(new Vector3f(0.0F, 5.70F, 0.0F), new Vector3f(0.0F, 0.16F, 0.0F), 2.05F, 1.9F, 20, 6.0F, false, true);
		b.can(new Vector3f(0.0F, 2.62F, 0.0F), new Vector3f(0.0F, -0.10F, 0.0F), 2.05F, 1.9F, 20, 6.0F, false, true);
	}

	/** What of a polygon lies on one side (way +1: above) of {@code at} along an axis. */
	private static List<float[]> cut(List<float[]> plate, int axis, float at, int way) {
		List<float[]> out = new ArrayList<>();

		for (int i = 0; i < plate.size(); i++) {
			float[] p = plate.get(i);
			float[] q = plate.get((i + 1) % plate.size());
			float a = (p[axis] - at) * way;
			float c = (q[axis] - at) * way;

			if (a >= 0.0F) {
				out.add(p);
			}

			if (a >= 0.0F != c >= 0.0F) {
				float t = a / (a - c);
				float[] m = new float[5];

				for (int k = 0; k < 5; k++) {
					m[k] = p[k] + (q[k] - p[k]) * t;
				}

				out.add(m);
			}
		}

		return out;
	}

	private static void lip(MeshBuilder b, float s0, float c0, float s1, float c1, float y, boolean top) {
		float in = 10.72F;
		float out = 11.02F;
		b.quad(new Vector3f(s0 * out, y + 0.05F, c0 * out), new Vector3f(s1 * out, y + 0.05F, c1 * out), new Vector3f(s1 * out, y - 0.05F, c1 * out), new Vector3f(s0 * out, y - 0.05F, c0 * out), 0.0F, 0.4F, 1.0F, 0.5F,
				new Vector3f(s0 + s1, 0.0F, c0 + c1));
		b.quad(new Vector3f(s0 * out, top ? y - 0.05F : y + 0.05F, c0 * out), new Vector3f(s1 * out, top ? y - 0.05F : y + 0.05F, c1 * out), new Vector3f(s1 * in, top ? y - 0.05F : y + 0.05F, c1 * in),
				new Vector3f(s0 * in, top ? y - 0.05F : y + 0.05F, c0 * in), 0.0F, 0.4F, 1.0F, 0.6F, new Vector3f(0.0F, top ? -1.0F : 1.0F, 0.0F));
	}

	private static int tint(int h) {
		int[] tints = {0xFFFFFF, 0xF4EFE6, 0xE6E0D4, 0xD8D4CA, 0xF8F2E4, 0xCFC9BC};
		return h % 29 == 0 ? 0xB8604C : tints[h % tints.length];
	}

	/** The two prongs of the fork, what lies between them. */
	private static void fork(MeshBuilder b, int detail) {
		for (int side = -1; side <= 1; side += 2) {
			float s = side;
			// Outline from above: inner edge straight, outer edge runs in, the tip cut off.
			float[] top = {s * 1.55F, 8.6F, s * 1.55F, 16.4F, s * 1.95F, 17.2F, s * 3.35F, 17.2F, s * 5.9F, 9.2F};
			float[][] at = new float[5][];

			for (int i = 0; i < 5; i++) {
				at[i] = new float[] {top[i * 2], top[i * 2 + 1]};
			}

			// Top and belly plates, a little lower to the tip.
			b.white();
			fan(b, at, true, side);
			fan(b, at, false, side);

			for (int i = 1; i < 4; i++) {
				float[] p = at[i];
				float[] q = at[i + 1];
				b.fit(i == 3 ? FAL_HULL_GREEBLE : FAL_HULL_A).white();
				Vector3f out = new Vector3f(p[1] - q[1], 0.0F, q[0] - p[0]).mul(side);
				strip(b, p, q, out, i == 3 ? 4 : 1);
			}

			b.fit(FAL_HULL_GREEBLE);
			strip(b, at[0], at[1], new Vector3f(-side, 0.0F, 0.0F), 4);

			if (detail > 0) {
				b.fit(FAL_METAL).colour(0xC9C4B8);
				b.pipe(0.09F, 4, s * 1.62F, high(9.4F), 9.4F, s * 1.62F, high(16.4F), 16.4F, s * 2.0F, high(17.1F), 17.1F, s * 3.3F, high(17.1F), 17.1F, s * 5.7F, high(9.6F), 9.6F);
				b.pipe(0.09F, 4, s * 1.62F, low(9.4F), 9.4F, s * 1.62F, low(16.4F), 16.4F, s * 2.0F, low(17.1F), 17.1F, s * 3.3F, low(17.1F), 17.1F, s * 5.7F, low(9.6F), 9.6F);
				b.white().fit(FAL_HULL_VENTS).box(s * 2.7 - 0.55, high(12.0F) - 0.02, 11.2, s * 2.7 + 0.55, high(12.0F) + 0.13, 13.4);
				b.fit(FAL_HULL_B).box(s * 2.4 - 0.4, high(14.6F) - 0.02, 14.2, s * 2.4 + 0.5, high(14.6F) + 0.1, 15.6);
				// Lamps at the tips.
				b.fit(FAL_METAL_DARK).box(s * 2.62 - 0.45, 3.70, 17.18, s * 2.62 + 0.45, 4.10, 17.26);
			}
		}

		// Between the prongs: the lock where cargo is pushed from.
		b.white().fit(FAL_HULL_GREEBLE).box(-1.6, 3.35, 9.6, 1.6, 4.55, 11.2);
		b.fit(FAL_METAL).box(-1.25, 3.5, 11.2, 1.25, 4.4, 11.45).fit(FAL_WALL_PAD).box(-0.8, 3.6, 11.45, 0.8, 4.3, 11.55);
	}

	private static float high(float z) {
		return 4.52F - Math.max(0.0F, z - 9.0F) * 0.035F;
	}

	private static float low(float z) {
		return 3.38F + Math.max(0.0F, z - 9.0F) * 0.018F;
	}

	private static void fan(MeshBuilder b, float[][] at, boolean top, int side) {
		// In three pieces along z, so that a tile is a plate.
		float[] zs = {8.6F, 11.4F, 14.2F, 17.2F};
		int[] tiles = top ? new int[] {FAL_HULL_A, FAL_HULL_B, FAL_HULL_A} : new int[] {FAL_HULL_A, FAL_HULL_A, FAL_HULL_B};

		for (int i = 0; i < 3; i++) {
			float z0 = zs[i];
			float z1 = zs[i + 1];
			float in0 = side * 1.55F;
			float in1 = i == 2 ? side * 1.8F : side * 1.55F;
			float out0 = side * outer(z0);
			float out1 = side * outer(z1);
			float y0 = top ? high(z0) : low(z0);
			float y1 = top ? high(z1) : low(z1);
			b.fit(tiles[i]).colour(tint(hash(i + (top ? 5 : 9), side + 4)));
			b.quad(new Vector3f(in0, y0, z0), new Vector3f(out0, y0, z0), new Vector3f(out1, y1, z1), new Vector3f(in1, y1, z1), 0, 0, 1, 1, new Vector3f(0.0F, top ? 1.0F : -1.0F, 0.0F));
		}

		b.white();
	}

	private static float outer(float z) {
		return z <= 9.2F ? 5.9F : 5.9F + (3.35F - 5.9F) * (z - 9.2F) / 8.0F;
	}

	private static void strip(MeshBuilder b, float[] p, float[] q, Vector3f out, int parts) {
		for (int i = 0; i < parts; i++) {
			float t0 = i / (float) parts;
			float t1 = (i + 1) / (float) parts;
			float x0 = p[0] + (q[0] - p[0]) * t0;
			float z0 = p[1] + (q[1] - p[1]) * t0;
			float x1 = p[0] + (q[0] - p[0]) * t1;
			float z1 = p[1] + (q[1] - p[1]) * t1;
			b.quad(new Vector3f(x0, high(z0), z0), new Vector3f(x1, high(z1), z1), new Vector3f(x1, low(z1), z1), new Vector3f(x0, low(z0), z0), 0, 0, 1, 1, out);
		}
	}

	private static void cockpit(MeshBuilder b, boolean lamps, int detail) {
		// The passage out to it, then the tube and its nose of glass.
		int sides = detail > 0 ? 14 : 8;
		b.white().fit(FAL_HULL_A);
		b.can(new Vector3f(-7.4F, 4.0F, 3.4F), new Vector3f(-4.0F, 0.15F, 1.9F), 1.05F, 1.15F, sides, 5.0F, false, false);
		b.fit(FAL_HULL_B);
		b.can(new Vector3f(-11.6F, 4.18F, 4.4F), new Vector3f(0.0F, 0.0F, 3.0F), 1.30F, 1.36F, sides, 6.0F, true, false);
		b.fit(FAL_METAL).can(new Vector3f(-11.6F, 4.18F, 7.4F), new Vector3f(0.0F, 0.0F, 0.22F), 1.44F, 1.44F, sides, 6.0F, true, true);
		b.fit(FAL_COCKPIT_GLASS).can(new Vector3f(-11.6F, 4.18F, 7.6F), new Vector3f(0.0F, 0.0F, 2.1F), 1.36F, 0.62F, sides, 2.0F, false, true);

		if (detail > 0) {
			b.fit(FAL_METAL).colour(0xC2BCB0);

			for (int i = 0; i < 8; i++) {
				float s = sin(i * 45.0 + 22.5);
				float c = cos(i * 45.0 + 22.5);
				b.pipe(0.055F, 4, -11.6F + s * 1.38F, 4.18F + c * 1.38F, 7.6F, -11.6F + s * 0.63F, 4.18F + c * 0.63F, 9.72F);
			}

			b.can(new Vector3f(-11.6F, 4.18F, 8.72F), new Vector3f(0.0F, 0.0F, 0.09F), 1.02F, 0.98F, sides, 6.0F, false, false);
			b.white();
		}

		if (lamps) {
			b.layer(Layer.GLOW).fullBright().fit(FAL_COCKPIT_GLASS).colour(Speeder.shade(0xFFE2B0, 0.30F));
			b.can(new Vector3f(-11.6F, 4.18F, 7.6F), new Vector3f(0.0F, 0.0F, 2.1F), 1.37F, 0.63F, sides, 2.0F, false, true);
			b.layer(Layer.SOLID).worldLight().white();
		}
	}

	/** The round locks on both sides. */
	private static void collars(MeshBuilder b, int detail) {
		for (int side = -1; side <= 1; side += 2) {
			b.white().fit(FAL_HULL_GREEBLE).can(new Vector3f(side * 9.8F, 3.95F, side < 0 ? -0.6F : 0.0F), new Vector3f(side * 1.9F, 0.0F, 0.0F), 1.25F, 1.20F, detail > 0 ? 14 : 8, 5.0F, false, false);
			b.fit(FAL_METAL).can(new Vector3f(side * 11.6F, 3.95F, side < 0 ? -0.6F : 0.0F), new Vector3f(side * 0.3F, 0.0F, 0.0F), 1.34F, 1.34F, detail > 0 ? 14 : 8, 5.0F, true, true);
			b.fit(FAL_WALL_PAD).can(new Vector3f(side * 11.88F, 3.95F, side < 0 ? -0.6F : 0.0F), new Vector3f(side * 0.06F, 0.0F, 0.0F), 0.95F, 0.95F, detail > 0 ? 14 : 8, 5.0F, false, true);
		}
	}

	/** The band of fire at the back and the vents over it. */
	private static void back(MeshBuilder b, float power, float seconds, int detail) {
		int parts = detail > 0 ? 14 : 7;
		float from = 124.0F;
		float step = (236.0F - 124.0F) / parts;
		float flicker = 0.94F + 0.06F * (float) Math.sin(seconds * 31.0);
		int glow = Speeder.shade(0xBFE4FF, 0.10F + 0.90F * power * flicker);

		for (int i = 0; i < parts; i++) {
			float s0 = sin(from + i * step);
			float c0 = cos(from + i * step);
			float s1 = sin(from + (i + 1) * step);
			float c1 = cos(from + (i + 1) * step);
			b.layer(Layer.SOLID).worldLight().white().fit(FAL_METAL_DARK);
			b.quad(new Vector3f(s0 * 10.6F, 4.40F, c0 * 10.6F), new Vector3f(s1 * 10.6F, 4.40F, c1 * 10.6F), new Vector3f(s1 * 10.6F, 3.50F, c1 * 10.6F), new Vector3f(s0 * 10.6F, 3.50F, c0 * 10.6F), 0, 0, 1, 1,
					new Vector3f(s0, 0.0F, c0));
			b.layer(Layer.GLOW).fullBright().fit(FAL_ENGINE_GLOW).colour(glow);
			b.quad(new Vector3f(s0 * 10.64F, 4.36F, c0 * 10.64F), new Vector3f(s1 * 10.64F, 4.36F, c1 * 10.64F), new Vector3f(s1 * 10.64F, 3.54F, c1 * 10.64F), new Vector3f(s0 * 10.64F, 3.54F, c0 * 10.64F), 0, 0, 1, 1,
					new Vector3f(s0, 0.0F, c0));

			if (power > 0.05F) {
				b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(com.phiro.sabercraft.client.interior.tiles.EffectsTiles.STREAK).colour(Speeder.shade(0x6FB4FF, 0.55F * power * flicker));
				float l = 10.7F + 1.2F + 2.6F * power;
				b.quad(new Vector3f(s0 * 10.7F, 4.25F, c0 * 10.7F), new Vector3f(s0 * 10.7F, 3.65F, c0 * 10.7F), new Vector3f(s0 * l, 3.80F, c0 * l), new Vector3f(s0 * l, 4.10F, c0 * l), 0, 0, 1, 1, new Vector3f(1.0F, 0.0F, 0.0F));
				b.twoSided(false);
			}
		}

		b.layer(Layer.SOLID).worldLight().white();

		if (detail > 0) {
			b.fit(FAL_METAL).colour(0xC9C4B8);

			for (int i = 0; i <= 14; i++) {
				float a = 124.0F + i * 8.0F;
				b.push().rotateY(a).box(-0.05, 3.44, 10.55, 0.05, 4.46, 10.98).pop();
			}

			// (Lips above and below it.)
			for (int i = 0; i < 14; i++) {
				float a0 = 124.0F + i * 8.0F;
				lip(b, sin(a0), cos(a0), sin(a0 + 8.0), cos(a0 + 8.0), 4.45F, true);
				lip(b, sin(a0), cos(a0), sin(a0 + 8.0), cos(a0 + 8.0), 3.45F, false);
			}

			// Six round vents.
			float[][] vents = {{-5.2F, -5.0F}, {5.2F, -5.0F}, {-3.4F, -7.3F}, {3.4F, -7.3F}, {-1.15F, -8.3F}, {1.15F, -8.3F}};

			for (float[] v : vents) {
				float r = (float) Math.hypot(v[0], v[1]);
				float y = top(r) - 0.06F;
				b.white().fit(FAL_METAL).can(new Vector3f(v[0], y, v[1]), new Vector3f(0.0F, 0.22F, 0.0F), 0.98F, 0.92F, 14, 4.0F, false, false);
				b.ring(v[0], y + 0.22F, v[1], 0.72F, 0.92F, 14, true);
				b.fit(FAL_HULL_VENTS).colour(0x6A665E).ring(v[0], y + 0.12F, v[1], 0.0F, 0.74F, 14, true);
			}
		}

		b.white();
	}

	/** Height of the top shell at a distance from the middle. */
	private static float top(float r) {
		for (int i = 0; i + 1 < RINGS.length; i++) {
			if (r >= RINGS[i + 1][0]) {
				float t = Math.min(1.0F, (RINGS[i][0] - r) / (RINGS[i][0] - RINGS[i + 1][0]));
				return RINGS[i][1] + (RINGS[i + 1][1] - RINGS[i][1]) * t;
			}
		}

		return RINGS[RINGS.length - 1][1];
	}

	private static float belly(float r) {
		for (int i = 0; i + 1 < RINGS.length; i++) {
			if (r >= RINGS[i + 1][0]) {
				float t = Math.min(1.0F, (RINGS[i][0] - r) / (RINGS[i][0] - RINGS[i + 1][0]));
				return RINGS[i][2] + (RINGS[i + 1][2] - RINGS[i][2]) * t;
			}
		}

		return RINGS[RINGS.length - 1][2];
	}

	private static void dish(MeshBuilder b, float seconds, int detail) {
		b.fit(FAL_METAL).colour(0xC2BCB0).can(new Vector3f(4.6F, 5.0F, 5.0F), new Vector3f(0.0F, 0.75F, 0.0F), 0.75F, 0.55F, 10, 3.0F, false, true);
		b.box(4.35, 5.7, 4.85, 4.85, 6.5, 5.25);
		b.white().push().translate(4.6, 6.75, 5.1).rotateY(8.0F * (float) Math.sin(seconds * 0.21)).rotateX(58.0F);
		b.fit(FAL_DISH).twoSided(true);
		int n = detail > 1 ? 18 : 10;
		// A shallow bowl: two rings.
		float[][] bowl = {{0.04F, -0.34F}, {1.05F, -0.20F}, {1.95F, 0.18F}};

		for (int i = 0; i < n; i++) {
			float s0 = sin(i * 360.0 / n);
			float c0 = cos(i * 360.0 / n);
			float s1 = sin((i + 1) * 360.0 / n);
			float c1 = cos((i + 1) * 360.0 / n);

			for (int k = 0; k < 2; k++) {
				float r0 = bowl[k][0];
				float r1 = bowl[k + 1][0];
				List<Vector3f> leaf = List.of(new Vector3f(s0 * r1, bowl[k + 1][1], c0 * r1), new Vector3f(s1 * r1, bowl[k + 1][1], c1 * r1), new Vector3f(s1 * r0, bowl[k][1], c1 * r0), new Vector3f(s0 * r0, bowl[k][1], c0 * r0));
				// The picture of the whole dish lies flat over it: every leaf shows its part of it.
				float x0 = Float.MAX_VALUE;
				float x1 = -Float.MAX_VALUE;
				float z0 = Float.MAX_VALUE;
				float z1 = -Float.MAX_VALUE;

				for (Vector3f p : leaf) {
					x0 = Math.min(x0, p.x);
					x1 = Math.max(x1, p.x);
					z0 = Math.min(z0, p.z);
					z1 = Math.max(z1, p.z);
				}

				b.fit(FAL_DISH, 0.5F + x0 / 4.0F, 0.5F + z0 / 4.0F, 0.5F + x1 / 4.0F, 0.5F + z1 / 4.0F).polyFacing(leaf, new Vector3f(0.0F, 1.0F, 0.0F));
			}
		}

		b.twoSided(false).fit(FAL_METAL).colour(0xC2BCB0);
		b.pipe(0.05F, 4, 0.0F, -0.3F, 0.0F, 0.0F, 0.9F, 0.0F).box(-0.12, 0.85, -0.12, 0.12, 1.1, 0.12);
		b.white().pop();
	}

	/** A gunner's place: a ring, a dome of glass, four barrels. */
	private static void guns(MeshBuilder b, float y, float up, float seconds, int detail) {
		b.push().translate(0.0, y, 0.0);
		b.fit(FAL_HULL_VENTS).white().can(new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f(0.0F, up * 0.42F, 0.0F), 1.45F, 1.25F, 16, 5.0F, false, false);
		b.rotateY(30.0F * (float) Math.sin(seconds * 0.17) + (up < 0.0F ? 12.0F : 0.0F));
		b.fit(FAL_COCKPIT_GLASS).can(new Vector3f(0.0F, up * 0.40F, 0.0F), new Vector3f(0.0F, up * 0.42F, 0.0F), 1.22F, 0.72F, 12, 3.0F, false, true);
		b.fit(FAL_METAL).colour(0xB8B2A6);

		for (int side = -1; side <= 1; side += 2) {
			b.box(side * 0.98 - 0.18, Math.min(0.30 * up, 0.86 * up), -0.5, side * 0.98 + 0.18, Math.max(0.30 * up, 0.86 * up), 0.75);

			for (int k = 0; k < 2; k++) {
				float h = up * (0.44F + k * 0.28F);
				b.fit(FAL_PIPE_GREY).pipe(0.07F, 6, side * 0.98F, h, 0.6F, side * 0.98F, h + up * 0.10F, 2.9F);
				b.fit(FAL_METAL_DARK).pipe(0.10F, 6, side * 0.98F, h + up * 0.07F, 2.2F, side * 0.98F, h + up * 0.085F, 2.6F).fit(FAL_METAL);
			}
		}

		b.white().pop();
	}

	private static void greebles(MeshBuilder b, int detail) {
		Random random = new Random(7L);
		int[] tiles = {FAL_HULL_GREEBLE, FAL_METAL, FAL_HULL_VENTS, FAL_HULL_A, FAL_HULL_B, FAL_METAL, FAL_HULL_GREEBLE, FAL_METAL_DARK};
		int n = detail > 1 ? 86 : 30;

		for (int i = 0; i < n; i++) {
			double a = random.nextDouble() * 360.0;
			float r = 2.8F + random.nextFloat() * 7.2F;
			float x = sin(a) * r;
			float z = cos(a) * r;
			float w = 0.2F + random.nextFloat() * 0.45F;
			float l = 0.25F + random.nextFloat() * 0.8F;
			float h = 0.10F + random.nextFloat() * 0.20F;
			int tile = tiles[random.nextInt(tiles.length)];
			boolean above = random.nextInt(3) > 0;

			if (Math.hypot(x - 4.6, z - 5.0) < 2.2 && above || !above && x < -3.0 && x > -6.4 && z < -2.0 && z > -10.0) {
				continue;
			}

			float y = above ? top(r) : belly(r);
			b.push().translate(x, y, z).rotateY((float) a);
			b.fit(tile).colour(tint(random.nextInt(1000) * 2 + 1)).box(-w, above ? -0.10 : -h, -l, w, above ? h : 0.10, l);
			b.pop();
		}

		if (detail > 1) {
			// Pipes along the plates.
			b.fit(FAL_PIPE_GREY).white();

			for (int i = 0; i < 9; i++) {
				double a = random.nextDouble() * 360.0;
				double turn = 12.0 + random.nextDouble() * 24.0;
				float r = 5.0F + random.nextFloat() * 4.4F;
				float y = top(r) + 0.05F;
				b.pipe(0.055F, 4, sin(a) * r, y, cos(a) * r, sin(a + turn * 0.5) * r, y, cos(a + turn * 0.5) * r, sin(a + turn) * r, y, cos(a + turn) * r, sin(a + turn) * (r - 1.4F), top(r - 1.4F) + 0.05F,
						cos(a + turn) * (r - 1.4F));
			}
		}
	}

	/** Where its feet stand (x, z), for its walls too. */
	static final float[][] FEET = {{-2.9F, 8.4F}, {2.9F, 8.4F}, {-7.0F, -4.6F}, {7.0F, -4.6F}, {-1.9F, -8.2F}, {1.9F, -8.2F}};

	private static void legs(MeshBuilder b, float fly, int detail) {
		float up = fly * 2.7F;

		for (float[] f : FEET) {
			float r = (float) Math.hypot(f[0], f[1]);
			float y = belly(r);
			b.push().translate(f[0], 0.0, f[1]);
			b.fit(FAL_HULL_VENTS).colour(0xC8C2B6).box(-0.75, y - 0.32, -0.75, 0.75, y + 0.12, 0.75);
			b.translate(0.0, up, 0.0);
			b.fit(FAL_METAL).colour(0xB4AEA2).box(-0.27, 0.2, -0.27, 0.27, y - 0.2, 0.27);
			b.fit(FAL_METAL_DARK).white();

			if (detail > 0) {
				b.pipe(0.07F, 5, -0.48F, 0.35F, 0.0F, -0.42F, y - 0.25F, 0.0F).pipe(0.07F, 5, 0.48F, 0.35F, 0.0F, 0.42F, y - 0.25F, 0.0F);
			}

			// The foot: a plate with turned-up edges.
			b.fit(FAL_METAL).colour(0x9C968A).box(-0.62, 0.0, -0.95, 0.62, 0.14, 0.95).box(-0.42, 0.14, -0.6, 0.42, 0.30, 0.6);
			b.fit(FAL_PIPE_GREY).white().box(-0.60, 0.05, 0.95, 0.60, 0.24, 1.08).box(-0.60, 0.05, -1.08, 0.60, 0.24, -0.95);
			b.pop();
		}

		b.white();
	}

	/** The way in over the ramp, as one sees it from below and from the ramp itself: padded walls, a low ceiling with lights, the door. */
	private static void shaft(MeshBuilder b, float x0, float x1, float seconds) {
		float in = SHAFT_IN;
		float out = SHAFT_OUT;
		float high = 4.86F;
		float low = 4.36F;
		int parts = 4;
		// What glows leaves no trace in the depth: behind it all stands a dark shell, or the water and the lamps outside would
		// be seen through the walls and through the door.
		// (The five pieces overlap at the edges. At the sides they end in the skirts round the opening: whoever stands beside the ramp
		// would have them before the eyes.)
		float back = 0.02F;
		float over = 0.05F;
		b.layer(Layer.SOLID).worldLight().fit(FAL_METAL_DARK).colour(0x5A544A);
		b.quad(new Vector3f(x0 - back, high + over, in + over), new Vector3f(x0 - back, low + over, out - over), new Vector3f(x0 - back, 2.6F, out - over), new Vector3f(x0 - back, 2.6F, in + over), 0, 0, 1, 1,
				new Vector3f(1.0F, 0.0F, 0.0F));
		b.quad(new Vector3f(x1 + back, high + over, in + over), new Vector3f(x1 + back, low + over, out - over), new Vector3f(x1 + back, 2.6F, out - over), new Vector3f(x1 + back, 2.6F, in + over), 0, 0, 1, 1,
				new Vector3f(-1.0F, 0.0F, 0.0F));
		b.quad(new Vector3f(x0 - over, high + back, in + over), new Vector3f(x1 + over, high + back, in + over), new Vector3f(x1 + over, low + back, out - over), new Vector3f(x0 - over, low + back, out - over), 0, 0, 1, 1,
				new Vector3f(0.0F, -1.0F, 0.0F));
		b.quad(new Vector3f(x0 - over, low + over, out - back), new Vector3f(x1 + over, low + over, out - back), new Vector3f(x1 + over, 2.8F, out - back), new Vector3f(x0 - over, 2.8F, out - back), 0, 0, 1, 1,
				new Vector3f(0.0F, 0.0F, 1.0F));
		b.quad(new Vector3f(x0 - over, high + over, in + back), new Vector3f(x1 + over, high + over, in + back), new Vector3f(x1 + over, 2.2F, in + back), new Vector3f(x0 - over, 2.2F, in + back), 0, 0, 1, 1,
				new Vector3f(0.0F, 0.0F, -1.0F));
		b.layer(Layer.GLOW).fullBright();

		for (int i = 0; i < parts; i++) {
			float z0 = in + (out - in) * i / parts;
			float z1 = in + (out - in) * (i + 1) / parts;
			float y0 = high + (low - high) * i / parts;
			float y1 = high + (low - high) * (i + 1) / parts;
			// Darker towards the ground.
			int shade = Speeder.shade(0xB4A894, 0.86F - 0.11F * i);
			b.fit(FAL_WALL_PAD).colour(shade);
			b.quad(new Vector3f(x0, y0, z0), new Vector3f(x0, y1, z1), new Vector3f(x0, 3.30F, z1), new Vector3f(x0, 3.30F, z0), 0, 0, 1, 1, new Vector3f(1.0F, 0.0F, 0.0F));
			b.quad(new Vector3f(x1, y0, z0), new Vector3f(x1, y1, z1), new Vector3f(x1, 3.30F, z1), new Vector3f(x1, 3.30F, z0), 0, 0, 1, 1, new Vector3f(-1.0F, 0.0F, 0.0F));
			b.fit(FAL_CEILING).colour(Speeder.shade(shade, 0.8F));
			b.quad(new Vector3f(x0, y0, z0), new Vector3f(x1, y0, z0), new Vector3f(x1, y1, z1), new Vector3f(x0, y1, z1), 0, 0, 1, 1, new Vector3f(0.0F, -1.0F, 0.0F));
			// A rib at every joint, a lamp between two.
			b.fit(FAL_WALL_RIB).colour(shade).box(x0, 2.9, z1, x0 + 0.09, y1, z1 + 0.16).box(x1 - 0.09, 2.9, z1, x1, y1, z1 + 0.16).box(x0, y1 - 0.09, z1, x1, y1, z1 + 0.16);
			float middle = (z0 + z1) / 2.0F;
			float top = (y0 + y1) / 2.0F;
			b.fit(FAL_CEILING_LIGHT_GLOW).colour(0xFFE6BE).box(x0 + 0.01, top - 0.62, middle - 0.34, x0 + 0.06, top - 0.46, middle + 0.34).box(x1 - 0.06, top - 0.62, middle - 0.34, x1 - 0.01, top - 0.46, middle + 0.34);
		}

		// The wall towards the rim.
		b.fit(FAL_METAL_DARK).colour(0x7A7266);
		b.quad(new Vector3f(x0, low, out), new Vector3f(x1, low, out), new Vector3f(x1, 2.8F, out), new Vector3f(x0, 2.8F, out), 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, 1.0F));
		// The door: a frame, two leaves, a lamp over it.
		b.fit(FAL_WALL_TECH).colour(0x8E8474);
		b.quad(new Vector3f(x0, high, in), new Vector3f(x1, high, in), new Vector3f(x1, 2.2F, in), new Vector3f(x0, 2.2F, in), 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, -1.0F));
		float middle = (x0 + x1) / 2.0F;
		b.fit(FAL_METAL).colour(0x9C9486).box(middle - 0.82, 2.2, in - 0.10, middle - 0.70, 4.62, in).box(middle + 0.70, 2.2, in - 0.10, middle + 0.82, 4.62, in).box(middle - 0.82, 4.50, in - 0.10, middle + 0.82, 4.62, in);
		b.fit(FAL_HATCH).colour(0xAEA492);
		b.quad(new Vector3f(middle - 0.70F, 4.50F, in - 0.04F), new Vector3f(middle + 0.70F, 4.50F, in - 0.04F), new Vector3f(middle + 0.70F, 2.2F, in - 0.04F), new Vector3f(middle - 0.70F, 2.2F, in - 0.04F), 0, 0, 1, 1,
				new Vector3f(0.0F, 0.0F, -1.0F));
		b.fit(FAL_CEILING_LIGHT_GLOW).colour(seconds % 2.4F < 1.9F ? 0x8CFFB4 : 0x3C8A58).box(middle - 0.22, 4.66, in - 0.06, middle + 0.22, 4.74, in);
	}

	private static void ramp(MeshBuilder b, float down, boolean lamps, float seconds, int detail) {
		// The shaft it closes: dark, then the light of the passage.
		double full = Math.toDegrees(Math.asin((RAMP_Y - 0.10) / RAMP_LENGTH));
		float angle = (float) (full * down) - 4.5F * (1.0F - down);
		float x0 = RAMP_X - RAMP_WIDE;
		float x1 = RAMP_X + RAMP_WIDE;

		if (down > 0.01F) {
			b.fit(FAL_METAL_DARK).white().box(x0 - 0.12, 2.55, SHAFT_OUT, x0, 3.3, SHAFT_IN).box(x1, 2.55, SHAFT_OUT, x1 + 0.12, 3.3, SHAFT_IN);
			b.box(x0 - 0.12, 2.85, SHAFT_OUT - 0.12, x1 + 0.12, 3.4, SHAFT_OUT).box(x0 - 0.12, 2.55, SHAFT_IN, x1 + 0.12, 2.75, SHAFT_IN + 0.12);

			if (detail > 0) {
				shaft(b, x0, x1, seconds);
			} else {
				b.layer(Layer.GLOW).fullBright().fit(FAL_WALL_PAD).colour(0x5A5048);
				b.quad(new Vector3f(x0, 2.60F, RAMP_Z), new Vector3f(x1, 2.60F, RAMP_Z), new Vector3f(x1, 2.60F, RAMP_Z - RAMP_LENGTH), new Vector3f(x0, 2.60F, RAMP_Z - RAMP_LENGTH), 0, 0, 1, 1,
						new Vector3f(0.0F, -1.0F, 0.0F));
			}

			b.layer(Layer.SOLID).worldLight().white();
			// Light that falls on the ramp and the ground.
			Loft.halo(b, RAMP_X, 2.4F, RAMP_Z - 2.6F, 2.4F, Speeder.shade(0xFFD9A0, 0.30F * down));
		}

		b.push().translate(RAMP_X, RAMP_Y, RAMP_Z).rotateX(-angle);
		b.fit(FAL_HULL_A).box(-RAMP_WIDE, -0.16, -RAMP_LENGTH, RAMP_WIDE, -0.04, 0.0);

		for (int i = 0; i < 6; i++) {
			float z = -RAMP_LENGTH + i * RAMP_LENGTH / 6.0F;
			b.fit(FAL_FLOOR_PLATE).box(-RAMP_WIDE + 0.06, -0.05, z, RAMP_WIDE - 0.06, 0.0, z + RAMP_LENGTH / 6.0F, MeshBuilder.UP);

			if (detail > 0) {
				b.fit(FAL_METAL).colour(0x8E887C).box(-RAMP_WIDE + 0.1, 0.0, z + 0.05, RAMP_WIDE - 0.1, 0.035, z + 0.13).white();
			}
		}

		if (down > 0.01F && detail > 0) {
			b.layer(Layer.GLOW).fullBright().fit(FAL_CEILING_LIGHT_GLOW).colour(0xFFE0B0);

			for (int i = 0; i < 5; i++) {
				b.box(-RAMP_WIDE + 0.01, 0.0, -1.0 - i * 1.25, -RAMP_WIDE + 0.06, 0.05, -0.7 - i * 1.25).box(RAMP_WIDE - 0.06, 0.0, -1.0 - i * 1.25, RAMP_WIDE - 0.01, 0.05, -0.7 - i * 1.25);
			}

			b.layer(Layer.SOLID).worldLight().white();
		}

		b.pop();

		// Two rams that hold it.
		if (down > 0.05F && detail > 0) {
			double a = Math.toRadians(angle);
			float ry = RAMP_Y - (float) Math.sin(a) * 3.4F;
			float rz = RAMP_Z - (float) Math.cos(a) * 3.4F;
			b.fit(FAL_PIPE_GREY);
			b.pipe(0.05F, 5, x0 - 0.05F, 3.0F, RAMP_Z - 1.4F, x0 - 0.05F, ry, rz).pipe(0.05F, 5, x1 + 0.05F, 3.0F, RAMP_Z - 1.4F, x1 + 0.05F, ry, rz);
		}
	}

	private static void lights(MeshBuilder b, boolean lamps, float fly, float seconds, int detail) {
		if (!lamps && fly <= 0.0F) {
			return;
		}

		b.layer(Layer.GLOW).fullBright().fit(FAL_CEILING_LIGHT_GLOW);

		for (int side = -1; side <= 1; side += 2) {
			b.colour(0xFFF2D8).box(side * 2.62 - 0.36, 3.78, 17.27, side * 2.62 + 0.36, 4.02, 17.29);
		}

		boolean blink = seconds % 1.6F < 0.14F;
		b.colour(blink ? 0xFF5A46 : 0x5A1A14).box(10.95, 3.88, 3.4, 11.1, 4.02, 3.7);
		b.colour(blink ? 0x6EFF8A : 0x1A5A26).box(-11.1, 3.88, -3.7, -10.95, 4.02, -3.4);
		b.layer(Layer.SOLID).worldLight().white();
		Loft.halo(b, 2.62F, 3.9F, 17.5F, 1.1F, Speeder.shade(0xFFE8C0, 0.5F));
		Loft.halo(b, -2.62F, 3.9F, 17.5F, 1.1F, Speeder.shade(0xFFE8C0, 0.5F));

		if (blink) {
			Loft.halo(b, 11.1F, 3.95F, 3.55F, 0.9F, 0xA03020);
			Loft.halo(b, -11.1F, 3.95F, -3.55F, 0.9F, 0x209038);
		}

		// Work lamps under the belly: one sees what one walks under.
		b.layer(Layer.GLOW).fullBright().fit(FAL_CEILING_LIGHT_GLOW).colour(0xFFE6BE);

		if (fly < 0.5F && detail > 0) {
			for (int i = 0; i < 5; i++) {
				double a = 36.0 + i * 72.0;
				float r = 4.8F;
				b.box(sin(a) * r - 0.22, belly(r) - 0.06, cos(a) * r - 0.22, sin(a) * r + 0.22, belly(r) - 0.02, cos(a) * r + 0.22);
			}
		}

		b.fit(ShipsTiles.LAMP).layer(Layer.SOLID).worldLight().white();
	}
}
