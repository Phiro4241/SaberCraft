package com.phiro.sabercraft.client.voyage.craft;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;

/**
 * Phase 34: the freighters that come and go at the harbour, built like the old coasters whose hulls lie
 * in the dry sea: a ship's bow, a wheelhouse, engines slung where the screws were. Zero is the ground
 * under the middle of one that stands on its legs, the bow at +z. Three kinds, each in many paints.
 */
public final class Haulers {
	private static final int[] PAINTS = {0x3F6E78, 0xA8523A, 0x8E8A50, 0x4E5E82, 0x7A4A52, 0x5E7A54, 0xB08A3C, 0x586068};

	private Haulers() {
	}

	static void preview0(MeshBuilder b) {
		draw(b, 0, 0.0F, 0.0F, true, 2, 1.0F);
	}

	static void preview1(MeshBuilder b) {
		draw(b, 1, 0.0F, 0.0F, true, 2, 1.0F);
	}

	static void preview2(MeshBuilder b) {
		b.translate(0.0, 4.0, 0.0);
		draw(b, 2, 1.0F, 1.0F, true, 2, 1.0F);
	}

	/** fly 0..1: legs in; power 0..1: its engines. */
	public static void draw(MeshBuilder b, int number, float fly, float power, boolean lamps, int detail, float seconds) {
		int kind = Math.floorMod(number, 3);
		int paint = PAINTS[Math.floorMod(number * 5 / 3 + number, PAINTS.length)];
		b.push().translate(0.0, 2.6, 0.0);
		b.layer(Layer.SOLID).worldLight().white();

		switch (kind) {
			case 0 -> coaster(b, paint, power, lamps, detail, seconds);
			case 1 -> tanker(b, paint, power, lamps, detail, seconds);
			default -> trawler(b, paint, power, lamps, detail, seconds);
		}

		if (fly < 0.98F) {
			float[][] feet = kind == 2 ? new float[][] {{0.0F, 6.4F}, {-2.1F, -4.0F}, {2.1F, -4.0F}} : new float[][] {{-1.6F, 10.0F}, {1.6F, 10.0F}, {-2.6F, -8.0F}, {2.6F, -8.0F}};

			for (float[] f : feet) {
				float foot = -2.6F + fly * 2.4F;
				b.fit(ShipsTiles.PLATE).box(f[0] - 0.2, foot + 0.15, f[1] - 0.2, f[0] + 0.2, 0.9, f[1] + 0.2);
				b.fit(ShipsTiles.RUST).box(f[0] - 0.75, foot, f[1] - 0.95, f[0] + 0.75, foot + 0.18, f[1] + 0.95);

				if (detail > 0) {
					b.fit(ShipsTiles.BRASS).pipe(0.07F, 5, f[0], foot + 0.6F, f[1], f[0], 0.7F, f[1] - 1.3F);
				}
			}
		}

		b.pop();
		b.layer(Layer.SOLID).worldLight().white();
	}

	/** A hull like a coaster's; its rail at the given height. */
	private static float[][] hull(float back, float front, float wide, float rail, float deep) {
		return new float[][] {Loft.half(back, wide * 0.72F, rail + 0.5F, wide * 0.70F, 0.8F, wide * 0.40F, -deep * 0.2F, 0.0F, -deep * 0.3F),
				Loft.half(back + 3.0F, wide * 0.96F, rail + 0.2F, wide * 0.95F, 0.4F, wide * 0.72F, -deep * 0.8F, 0.0F, -deep), Loft.half(0.0F, wide, rail, wide, 0.3F, wide * 0.82F, -deep * 0.9F, 0.0F, -deep),
				Loft.half(front - 6.0F, wide * 0.94F, rail + 0.3F, wide * 0.88F, 0.5F, wide * 0.62F, -deep * 0.8F, 0.0F, -deep * 0.9F),
				Loft.half(front - 2.2F, wide * 0.55F, rail + 1.1F, wide * 0.42F, 1.0F, wide * 0.22F, -deep * 0.3F, 0.0F, -deep * 0.5F),
				Loft.half(front, wide * 0.10F, rail + 1.8F, wide * 0.06F, 1.6F, wide * 0.03F, 0.6F, 0.0F, 0.3F)};
	}

	private static void shell(MeshBuilder b, int paint, float[][] hull, float scale) {
		b.colour(paint);
		Loft.skin(b, scale, new int[] {ShipsTiles.PLATE_PAINT}, 3, 0, 1, false, hull);
		Loft.skin(b, scale, new int[] {ShipsTiles.PLATE_PAINT}, 5, 5, 6, false, hull);
		b.white();
		Loft.skin(b, scale, new int[] {ShipsTiles.RUST, ShipsTiles.PLATE, ShipsTiles.RUST}, 7, 1, 5, false, hull);
		Loft.cap(b, ShipsTiles.RUST, hull[0], false);
		b.colour(paint).twoSided(true);
		Loft.cap(b, ShipsTiles.PLATE_PAINT, hull[hull.length - 1], true);
		b.white().twoSided(false);
	}

	/** Its deck, and the rail as it is seen from there. */
	private static void deck(MeshBuilder b, int paint, float[][] hull, float scale, float y) {
		b.colour(Speeder.shade(paint, 0.62F));
		Loft.rail(b, ShipsTiles.PLATE_PAINT, scale, hull, y);
		b.white();
		Loft.deck(b, ShipsTiles.PLANK, scale * 0.66F, hull, y, hull[0][0], hull[hull.length - 1][0], 0.0F);
	}

	private static void engine(MeshBuilder b, float x, float y, float z, float r, float power, float seconds, int detail) {
		int sides = detail > 1 ? 14 : 8;
		b.white().fit(ShipsTiles.PLATE);
		b.can(new Vector3f(x, y, z), new Vector3f(0.0F, 0.0F, r * 2.6F), r * 0.92F, r, sides, 5.0F, false, false);
		b.fit(ShipsTiles.BRASS).can(new Vector3f(x, y, z + r * 2.6F), new Vector3f(0.0F, 0.0F, r * 0.25F), r * 1.1F, r * 1.06F, sides, 5.0F, true, false);
		b.fit(ShipsTiles.RUST).can(new Vector3f(x, y, z - r * 0.5F), new Vector3f(0.0F, 0.0F, r * 0.5F), r * 0.72F, r * 0.92F, sides, 5.0F, false, false);
		b.push().translate(x, y, z + r * 2.84).rotateZ(seconds * (40.0F + 500.0F * power) % 360.0F).fit(ShipsTiles.INTAKE);
		Loft.disc(b, 0.0F, 0.0F, 0.0F, r * 1.02F, true);
		b.pop();
		float flicker = 0.93F + 0.07F * (float) Math.sin(seconds * 29.0 + x);
		// (Dark behind it: through the glow alone one would see the water beyond the ship.)
		b.fit(ShipsTiles.RUST).colour(0x3A342E);
		Loft.disc(b, x, y, z - r * 0.48F + 0.03F, r * 0.74F, false);
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(Speeder.shade(0xFFC890, 0.10F + 0.9F * power * flicker));
		Loft.disc(b, x, y, z - r * 0.48F, r * 0.74F, false);

		if (power > 0.04F) {
			Loft.halo(b, x, y, z - r * 0.9F, r * (1.8F + power), Speeder.shade(0xFF9A48, 0.65F * power * flicker));
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** A deckhouse with round windows, and what stands on its roof. */
	private static void house(MeshBuilder b, float x0, float y0, float z0, float x1, float y1, float z1, int paint, boolean lamps) {
		b.tile(ShipsTiles.WINDOWS, 1.4F).colour(0xE8E2D2).box(x0, y0, z0, x1, y1, z1, MeshBuilder.EAST | MeshBuilder.WEST | MeshBuilder.NORTH | MeshBuilder.SOUTH);

		if (lamps) {
			b.layer(Layer.GLOW).fullBright().tile(ShipsTiles.WINDOWS_GLOW, 1.4F).colour(0xFFD89A).box(x0 - 0.004, y0, z0 - 0.004, x1 + 0.004, y1, z1 + 0.004,
					MeshBuilder.EAST | MeshBuilder.WEST | MeshBuilder.NORTH | MeshBuilder.SOUTH);
			b.layer(Layer.SOLID).worldLight();
		}

		b.colour(paint).tile(ShipsTiles.PLATE_PAINT, 1.5F).box(x0 - 0.15, y1, z0 - 0.15, x1 + 0.15, y1 + 0.16, z1 + 0.15);
		b.white();
	}

	private static void lampAt(MeshBuilder b, float x, float y, float z, int colour, float r) {
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(colour).box(x - 0.13, y - 0.13, z - 0.13, x + 0.13, y + 0.13, z + 0.13);
		Loft.halo(b, x, y, z, r, Speeder.shade(colour, 0.6F));
	}

	private static void coaster(MeshBuilder b, int paint, float power, boolean lamps, int detail, float seconds) {
		float[][] hull = hull(-16.0F, 17.0F, 4.0F, 2.6F, 2.0F);
		shell(b, paint, hull, 2.4F);
		// The hold's floor, the boxes in it, two kinds of colours.
		deck(b, paint, hull, 2.4F, 2.0F);
		int[] cargo = {0xB8553A, 0x4E7E88, 0xC8A04A, 0x8A8E8A, 0x6E7E4E};

		for (int i = 0; i < 4; i++) {
			for (int k = 0; k < 2; k++) {
				int h = (i * 7 + k * 3 + (paint & 15)) % 5;

				if (h == 4 && i > 0) {
					continue;
				}

				float z = -5.6F + i * 3.6F;
				float x = k == 0 ? -1.85F : 1.85F;
				float high = 2.0F + 2.1F * (1 + (h & 1));
				b.tile(ShipsTiles.CARGO, 2.1F).colour(cargo[h % cargo.length]).box(x - 1.7, 2.0, z - 1.6, x + 1.7, high, z + 1.6);
			}
		}

		b.white();

		if (detail > 0) {
			// Loading masts.
			for (int i = 0; i < 2; i++) {
				float z = i == 0 ? -7.6F : 9.2F;
				b.fit(ShipsTiles.PLATE).pipe(0.18F, 6, 0.0F, 2.0F, z, 0.0F, 9.0F, z);
				b.pipe(0.11F, 5, 0.0F, 3.2F, z, i == 0 ? 2.6F : -2.4F, 7.6F, z + (i == 0 ? 5.0F : -5.0F));
				b.fit(ShipsTiles.ROPE).pipe(0.035F, 3, 0.0F, 9.0F, z, i == 0 ? 2.6F : -2.4F, 7.6F, z + (i == 0 ? 5.0F : -5.0F)).pipe(0.035F, 3, 0.0F, 9.0F, z, 3.6F, 2.8F, z).pipe(0.035F, 3, 0.0F, 9.0F, z, -3.6F, 2.8F, z);
			}
		}

		house(b, -2.6F, 2.8F, -14.6F, 2.6F, 5.6F, -9.6F, paint, lamps);
		house(b, -1.9F, 5.76F, -13.6F, 1.9F, 7.6F, -10.0F, paint, lamps);
		b.fit(ShipsTiles.CANOPY).box(-1.75, 6.2, -10.0, 1.75, 7.2, -9.94, MeshBuilder.SOUTH);
		// A funnel, as if it still burned coal.
		b.fit(ShipsTiles.PLATE_PAINT).colour(paint).can(new Vector3f(0.0F, 7.7F, -12.6F), new Vector3f(0.0F, 1.9F, -0.5F), 0.85F, 0.75F, 12, 4.0F, false, true);
		b.fit(ShipsTiles.STRIPES).white().can(new Vector3f(0.0F, 8.9F, -12.92F), new Vector3f(0.0F, 0.5F, -0.13F), 0.82F, 0.79F, 12, 4.0F, false, false);
		b.fit(ShipsTiles.INTAKE).can(new Vector3f(0.0F, 9.58F, -13.09F), new Vector3f(0.0F, 0.05F, -0.013F), 0.74F, 0.72F, 12, 1.0F, false, true);

		engine(b, -4.3F, 0.4F, -14.5F, 1.35F, power, seconds, detail);
		engine(b, 4.3F, 0.4F, -14.5F, 1.35F, power, seconds, detail);
		engine(b, 0.0F, -0.6F, -17.2F, 0.95F, power, seconds, detail);
		b.fit(ShipsTiles.PLATE).box(-4.2, 0.1, -13.2, 4.2, 0.7, -12.4);
		lifters(b, 8.0F, 2.2F, -1.95F, power, seconds);

		if (lamps) {
			lampAt(b, 0.0F, 4.9F, 16.6F, 0xFFD9A0, 1.8F);
			lampAt(b, 0.0F, 9.1F, 9.2F, 0xFFF0D8, 1.2F);
			lampAt(b, 4.1F, 3.4F, -2.0F, 0xFF5A46, 1.0F);
			lampAt(b, -4.1F, 3.4F, -2.0F, 0x6EFF8A, 1.0F);
		}
	}

	private static void lifters(MeshBuilder b, float reach, float x, float y, float power, float seconds) {
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(Speeder.shade(0x7CF0E0, 0.25F + 0.5F * power + 0.05F * (float) Math.sin(seconds * 5.0)));

		for (int i = 0; i < 4; i++) {
			float z = -reach + i * reach * 2.0F / 3.0F;
			b.box(-x - 0.5, y - 0.02, z - 0.9, -x + 0.5, y + 0.1, z + 0.9).box(x - 0.5, y - 0.02, z - 0.9, x + 0.5, y + 0.1, z + 0.9);
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	private static void tanker(MeshBuilder b, int paint, float power, boolean lamps, int detail, float seconds) {
		// A spine with three great drums, a bow before and a house behind.
		b.tile(ShipsTiles.PLATE, 1.6F).box(-0.8, 0.2, -12.0, 0.8, 1.6, 9.0).box(-2.2, 0.5, -11.0, 2.2, 0.9, 8.6);
		int sides = detail > 1 ? 18 : 10;

		for (int i = 0; i < 3; i++) {
			float z = -7.6F + i * 5.5F;
			b.fit(ShipsTiles.PONTOON).colour(i == 1 ? 0xE0D8C4 : paint);
			b.can(new Vector3f(0.0F, 3.1F, z), new Vector3f(0.0F, 0.0F, 4.6F), 2.7F, 2.7F, sides, 7.0F, false, false);
			b.fit(ShipsTiles.PLATE_PAINT).can(new Vector3f(0.0F, 3.1F, z + 4.6F), new Vector3f(0.0F, 0.0F, 0.5F), 2.7F, 1.6F, sides, 7.0F, false, true);
			b.can(new Vector3f(0.0F, 3.1F, z), new Vector3f(0.0F, 0.0F, -0.5F), 2.7F, 1.6F, sides, 7.0F, false, true);
			b.white().fit(ShipsTiles.RUST);

			for (int k = 0; k < 2; k++) {
				b.can(new Vector3f(0.0F, 3.1F, z + 0.9F + k * 2.5F), new Vector3f(0.0F, 0.0F, 0.32F), 2.78F, 2.78F, sides, 9.0F, true, true);
			}

			if (detail > 0) {
				b.fit(ShipsTiles.BRASS).can(new Vector3f(0.0F, 5.7F, z + 2.3F), new Vector3f(0.0F, 0.5F, 0.0F), 0.5F, 0.5F, 8, 3.0F, false, true);
				b.fit(ShipsTiles.COPPER).pipe(0.12F, 5, 0.0F, 6.05F, z + 2.3F, 1.6F, 6.0F, z + 2.3F, 2.9F, 4.6F, z + 2.3F, 2.95F, 1.0F, z + 2.3F);
			}
		}

		if (detail > 0) {
			b.fit(ShipsTiles.GRATING).box(-0.45, 6.28, -8.0, 0.45, 6.34, 8.4).fit(ShipsTiles.PLATE).box(-0.5, 7.1, -8.0, -0.44, 7.16, 8.4).box(0.44, 7.1, -8.0, 0.5, 7.16, 8.4);

			for (int i = 0; i < 9; i++) {
				b.box(-0.5, 6.3, -8.0 + i * 2.0, -0.44, 7.12, -7.94 + i * 2.0).box(0.44, 6.3, -8.0 + i * 2.0, 0.5, 7.12, -7.94 + i * 2.0);
			}
		}

		float[][] bow = {Loft.half(8.6F, 2.6F, 4.6F, 2.7F, 2.4F, 1.9F, 0.0F, 0.0F, -0.4F), Loft.half(11.2F, 2.0F, 4.7F, 1.9F, 2.6F, 1.2F, 0.4F, 0.0F, 0.1F), Loft.half(14.0F, 0.3F, 5.4F, 0.22F, 3.8F, 0.12F, 2.0F, 0.0F, 1.7F)};
		shell(b, paint, bow, 1.8F);
		b.colour(Speeder.shade(paint, 0.62F));
		Loft.rail(b, ShipsTiles.PLATE_PAINT, 1.8F, bow, 4.1F);
		b.white();
		Loft.deck(b, ShipsTiles.PLATE, 1.5F, bow, 4.1F, 8.6F, 14.0F, 0.0F);
		house(b, -2.7F, 1.6F, -14.4F, 2.7F, 5.0F, -9.0F, paint, lamps);
		house(b, -2.1F, 5.16F, -13.4F, 2.1F, 7.4F, -9.8F, paint, lamps);
		b.fit(ShipsTiles.CANOPY).box(-1.95, 5.8, -9.8, 1.95, 6.9, -9.74, MeshBuilder.SOUTH);
		engine(b, -3.9F, 1.6F, -14.2F, 1.5F, power, seconds, detail);
		engine(b, 3.9F, 1.6F, -14.2F, 1.5F, power, seconds, detail);
		b.fit(ShipsTiles.PLATE).box(-3.9, 1.3, -12.2, 3.9, 2.0, -11.4);
		lifters(b, 7.0F, 1.6F, 0.42F, power, seconds);

		if (lamps) {
			lampAt(b, 0.0F, 5.7F, 13.6F, 0xFFD9A0, 1.6F);
			lampAt(b, 0.0F, 7.8F, -11.4F, 0xFFF0D8, 1.2F);
			lampAt(b, 2.95F, 3.1F, 3.0F, 0xFF5A46, 1.0F);
			lampAt(b, -2.95F, 3.1F, 3.0F, 0x6EFF8A, 1.0F);
		}
	}

	/** Small, with booms and nets: it fishes in the fog. */
	private static void trawler(MeshBuilder b, int paint, float power, boolean lamps, int detail, float seconds) {
		float[][] hull = hull(-8.5F, 10.0F, 2.7F, 2.2F, 1.5F);
		shell(b, paint, hull, 1.8F);
		deck(b, paint, hull, 1.8F, 1.7F);
		house(b, -1.5F, 1.7F, 0.2F, 1.5F, 4.4F, 3.4F, paint, lamps);
		b.fit(ShipsTiles.CANOPY).box(-1.35, 3.0, 3.4, 1.35, 4.1, 3.46, MeshBuilder.SOUTH);
		b.fit(ShipsTiles.PLATE).pipe(0.13F, 6, 0.0F, 1.7F, -1.2F, 0.0F, 8.2F, -1.4F);

		for (int side = -1; side <= 1; side += 2) {
			// The booms with the nets hanging from them.
			b.fit(ShipsTiles.PLATE).pipe(0.10F, 5, 0.0F, 2.4F, -1.3F, side * 5.6F, 6.4F, -2.0F);
			b.fit(ShipsTiles.ROPE).pipe(0.03F, 3, 0.0F, 8.1F, -1.4F, side * 5.6F, 6.4F, -2.0F);

			if (detail > 0) {
				float sway = 0.25F * (float) Math.sin(seconds * 1.1 + side);
				b.fit(ShipsTiles.NET).twoSided(true);

				for (int i = 0; i < 3; i++) {
					float x0 = side * (2.4F + i * 1.05F);
					float x1 = side * (2.4F + (i + 1) * 1.05F);
					float y0 = 2.4F + 4.0F * Math.abs(x0) / 5.6F;
					float y1 = 2.4F + 4.0F * Math.abs(x1) / 5.6F;
					float z0 = -1.3F - 0.7F * Math.abs(x0) / 5.6F;
					float z1 = -1.3F - 0.7F * Math.abs(x1) / 5.6F;
					b.quad(new Vector3f(x0, y0, z0), new Vector3f(x1, y1, z1), new Vector3f(x1 + sway, y1 - 3.0F, z1 - 1.2F), new Vector3f(x0 + sway, y0 - 2.6F, z0 - 1.0F), 0, 0, 1, 1, new Vector3f(0.0F, 0.3F, 1.0F));
				}

				b.twoSided(false);
			}
		}

		b.fit(ShipsTiles.CRATE).box(-2.0, 1.7, -6.4, -0.9, 2.7, -5.3).fit(ShipsTiles.PONTOON).colour(0xC8553A).can(new Vector3f(1.4F, 1.7F, -5.6F), new Vector3f(0.0F, 1.0F, 0.0F), 0.5F, 0.5F, 10, 3.0F, false, true);
		b.white().fit(ShipsTiles.ROPE).can(new Vector3f(-0.7F, 2.4F, -4.0F), new Vector3f(1.4F, 0.0F, 0.0F), 0.5F, 0.5F, 10, 4.0F, true, true);
		engine(b, -2.5F, 0.6F, -8.4F, 0.95F, power, seconds, detail);
		engine(b, 2.5F, 0.6F, -8.4F, 0.95F, power, seconds, detail);
		b.fit(ShipsTiles.PLATE).box(-2.5, 0.4, -7.2, 2.5, 0.8, -6.6);
		lifters(b, 4.5F, 1.2F, -1.42F, power, seconds);

		if (lamps) {
			lampAt(b, 0.0F, 4.3F, 9.6F, 0xFFD9A0, 1.5F);
			lampAt(b, 5.6F, 6.2F, -2.0F, 0xFF5A46, 0.9F);
			lampAt(b, -5.6F, 6.2F, -2.0F, 0x6EFF8A, 0.9F);
			lampAt(b, 0.0F, 8.4F, -1.4F, 0xFFF0D8, 1.0F);
		}

		b.fit(InteriorAtlas.WHITE);
	}
}
