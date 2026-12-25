package com.phiro.sabercraft.client.voyage.craft;

import java.util.List;
import java.util.Random;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.voyage.flight.SpaceSky;

/**
 * Phase 34: the large ships of the blockade, drawn once and kept: a cruiser of our own design (a hammer for
 * a bow, a thin waist, a keel like a blade), wedges in the distance, the relay station. The bow is at +z,
 * zero the middle. Lit by the sun of the space sky; the pen must be turned as the ship lies when it is drawn.
 */
public final class Capital {
	private static final int HULL = 0xA9B0B8;
	private static final int DARK = 0x6E757E;
	private static final int RED = 0x8E3A32;

	private Capital() {
	}

	static void previewCruiser(MeshBuilder b) {
		b.space(SpaceSky.SUN, 0.2F);
		b.scale(0.12F, 0.12F, 0.12F).translate(0.0, 45.0, 0.0);
		cruiser(b, 0.0F, false);
	}

	static void previewWreck(MeshBuilder b) {
		b.space(SpaceSky.SUN, 0.2F);
		b.scale(0.12F, 0.12F, 0.12F).translate(0.0, 45.0, 0.0);
		cruiser(b, 0.0F, true);
	}

	static void previewWedge(MeshBuilder b) {
		b.space(SpaceSky.SUN, 0.2F);
		b.scale(0.07F, 0.07F, 0.07F).translate(0.0, 60.0, 0.0);
		wedge(b);
	}

	static void previewStation(MeshBuilder b) {
		b.space(SpaceSky.SUN, 0.2F);
		b.scale(0.06F, 0.06F, 0.06F).translate(0.0, 130.0, 0.0);
		station(b);
	}

	/** (The pen is one of open space: {@link MeshBuilder#space}.) */
	private static MeshBuilder hull(MeshBuilder b) {
		return b.layer(Layer.SOLID).worldLight();
	}

	/** A skin with windows: the hull and what glows on it. */
	private static void skin(MeshBuilder b, int tint, float scale, boolean lit, int seed, float[]... frames) {
		hull(b).colour(tint);
		Loft.skin(b, scale, new int[] {ShipsTiles.CAPITAL}, seed, frames);

		if (lit) {
			b.layer(Layer.GLOW).fullBright().colour(0xFFE6B8);
			Loft.skin(b, scale, new int[] {ShipsTiles.CAPITAL_GLOW}, seed, frames);
		}

		hull(b).white();
	}

	private static void box(MeshBuilder b, int tint, int tile, int glow, float scale, double x0, double y0, double z0, double x1, double y1, double z1) {
		hull(b).colour(tint).tile(tile, scale).box(x0, y0, z0, x1, y1, z1);

		if (glow >= 0) {
			b.layer(Layer.GLOW).fullBright().colour(0xFFE6B8).tile(glow, scale).box(x0, y0, z0, x1, y1, z1);
			hull(b).white();
		}
	}

	private static float[] slab(float z, float wide, float low, float high, float bevel) {
		return Loft.half(z, wide - bevel, high, wide, high - bevel, wide, low + bevel, wide - bevel, low);
	}

	/** A large plate made of the hull's panels (the colour and the light as the pen has them). */
	public static void sheet(MeshBuilder b, Vector3f p, Vector3f q, Vector3f r, Vector3f s, Vector3f out) {
		Loft.piece(b, 6.0F, new int[] {ShipsTiles.CAPITAL, ShipsTiles.CAPITAL_TRENCH}, 3, p, q, r, s, out);
	}

	/** The same with tiles of that size. */
	public static void sheet(MeshBuilder b, float scale, Vector3f p, Vector3f q, Vector3f r, Vector3f s, Vector3f out) {
		Loft.piece(b, scale, new int[] {ShipsTiles.CAPITAL, ShipsTiles.CAPITAL, ShipsTiles.CAPITAL_TRENCH}, 5, p, q, r, s, out);
	}

	/** The cruiser, about 170 long; list: how far it leans; wreck: burnt out, broken open, without a light. */
	public static void cruiser(MeshBuilder b, float list, boolean wreck) {
		b.push().rotateZ(list);
		int hull = wreck ? 0x7E8288 : HULL;
		int dark = wreck ? 0x4E5258 : DARK;
		boolean lit = !wreck;
		// (One flies through the wreck, close to its plates: they are drawn finer.)
		float fine = wreck ? 0.42F : 1.0F;
		Random random = new Random(77);

		// The engine block.
		skin(b, hull, 9.0F * fine, lit, 1, slab(-84.0F, 11.0F, -8.0F, 9.0F, 3.0F), slab(-76.0F, 16.0F, -11.0F, 12.0F, 4.0F), slab(-52.0F, 16.0F, -11.0F, 12.0F, 4.0F), slab(-42.0F, 8.0F, -7.5F, 8.0F, 2.5F));
		hull(b).colour(dark);

		if (!wreck) {
			Loft.cap(b, ShipsTiles.CAPITAL_TRENCH, slab(-84.0F, 11.0F, -8.0F, 9.0F, 3.0F), false);
		}

		// The waist: a long box with an open seam on each side.
		if (wreck) {
			// (One flies through it: nothing may cross its inside.)
			skin(b, hull, 8.0F * fine, false, 2, slab(-44.0F, 7.0F, -7.0F, 7.5F, 2.0F), slab(38.0F, 6.0F, -5.5F, 6.0F, 1.6F));
		} else {
			skin(b, hull, 8.0F * fine, true, 2, slab(-44.0F, 7.0F, 1.5F, 7.5F, 2.0F), slab(38.0F, 6.0F, 1.5F, 6.0F, 1.8F));
			skin(b, hull, 8.0F * fine, true, 3, slab(-44.0F, 7.0F, -7.0F, -1.5F, 2.0F), slab(38.0F, 6.0F, -5.5F, -1.5F, 1.6F));
			box(b, dark, ShipsTiles.CAPITAL_TRENCH, ShipsTiles.CAPITAL_TRENCH_GLOW, 6.0F, -5.2, -1.8, -44.0, 5.2, 1.8, 38.0);
		}

		for (int i = 0; i < 9; i++) {
			double z = -38.0 + i * 8.6;

			if (wreck) {
				box(b, hull, ShipsTiles.CAPITAL, -1, 2.4F, -7.4, -2.0, z, -6.4, 2.0, z + 1.6);
				box(b, hull, ShipsTiles.CAPITAL, -1, 2.4F, 6.4, -2.0, z, 7.4, 2.0, z + 1.6);
			} else {
				box(b, hull, ShipsTiles.CAPITAL, -1, 6.0F, -7.2, -2.0, z, 7.2, 2.0, z + 1.6);
			}
		}

		// The hammer: narrow where it joins, wide before, cut off slanting.
		float[][] hammer = {slab(34.0F, 7.0F, -6.0F, 6.5F, 2.0F), slab(46.0F, 24.0F, -5.4F, 5.6F, 2.2F), slab(66.0F, 31.0F, -4.4F, 4.6F, 2.0F), slab(80.0F, 26.0F, -3.0F, 3.0F, 1.6F),
				slab(85.0F, 21.0F, -1.6F, 1.6F, 1.0F)};

		if (wreck) {
			// Its bow is torn off: one looks into it.
			hammer = new float[][] {hammer[0], hammer[1], hammer[2]};
			b.twoSided(true);
		}

		skin(b, hull, 9.0F * fine, lit, 5, hammer);
		b.twoSided(false);
		hull(b).colour(dark);

		if (!wreck) {
			Loft.cap(b, ShipsTiles.CAPITAL_TRENCH, hammer[4], true);
		}

		for (int side = -1; side <= 1; side += 2) {
			// Its cheeks: hangars that look sideways, light in them.
			box(b, dark, ShipsTiles.CAPITAL_TRENCH, -1, 6.0F, side * 27.5 - 2.6, -2.4, 52.0, side * 27.5 + 2.6, 2.4, 64.0);

			if (lit) {
				b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.STATION_GLOW).colour(0x9FD8FF).box(side * 30.2 - 0.05, -1.4, 53.0, side * 30.2 + 0.05, 1.4, 63.0);
				hull(b);
			}

			// A stripe of the blockade's red on the hammer.
			b.colour(wreck ? 0x5A3A36 : RED).tile(ShipsTiles.CAPITAL, 6.0F);
			b.quad(new Vector3f(side * 23.0F, 5.75F, 47.0F), new Vector3f(side * 29.5F, 4.75F, 65.5F), new Vector3f(side * 25.0F, 4.80F, 65.5F), new Vector3f(side * 17.0F, 5.85F, 47.0F), 0, 0, 1, 1,
					new Vector3f(0.0F, 1.0F, 0.0F));

			if (wreck) {
				b.white();
				continue;
			}

			b.quad(new Vector3f(side * 29.5F, 4.72F, 66.5F), new Vector3f(side * 25.5F, 3.12F, 79.0F), new Vector3f(side * 21.5F, 3.14F, 79.0F), new Vector3f(side * 25.0F, 4.74F, 66.5F), 0, 0, 1, 1,
					new Vector3f(0.0F, 1.0F, 0.0F));
			b.white();
		}

		// The keel: a blade under the waist.
		float[][] keel = {Loft.half(-34.0F, 2.6F, -6.0F, 1.6F, -14.0F, 0.0F, -17.0F), Loft.half(-14.0F, 3.0F, -6.0F, 2.0F, -24.0F, 0.0F, -33.0F), Loft.half(14.0F, 2.4F, -6.0F, 1.2F, -20.0F, 0.0F, -29.0F),
				Loft.half(32.0F, 0.8F, -6.0F, 0.5F, -8.0F, 0.0F, -9.0F)};
		skin(b, hull, 9.0F * fine, lit, 7, keel);
		box(b, dark, ShipsTiles.CAPITAL_TRENCH, lit ? ShipsTiles.CAPITAL_TRENCH_GLOW : -1, 5.0F, -3.3, -13.0, -10.0, 3.3, -10.0, 10.0);

		// The tower: steps, a neck, the bridge across.
		skin(b, hull, 7.0F * fine, lit, 9, slab(-80.0F, 9.0F, 11.0F, 16.0F, 1.5F), slab(-50.0F, 7.0F, 11.0F, 15.0F, 1.5F));
		hull(b).colour(hull);
		Loft.cap(b, ShipsTiles.CAPITAL, slab(-50.0F, 7.0F, 11.0F, 15.0F, 1.5F), true);
		Loft.cap(b, ShipsTiles.CAPITAL, slab(-80.0F, 9.0F, 11.0F, 16.0F, 1.5F), false);
		skin(b, hull, 6.0F * fine, lit, 10, slab(-76.0F, 5.5F, 15.0F, 21.0F, 1.2F), slab(-60.0F, 4.2F, 15.0F, 20.0F, 1.2F));
		hull(b).colour(hull);
		Loft.cap(b, ShipsTiles.CAPITAL, slab(-60.0F, 4.2F, 15.0F, 20.0F, 1.2F), true);
		box(b, hull, ShipsTiles.CAPITAL, -1, 5.0F, -2.2, 20.0, -73.0, 2.2, 27.0, -67.0);
		float[][] bridge = {slab(-75.0F, 11.0F, 26.0F, 30.5F, 1.0F), slab(-66.0F, 12.0F, 26.0F, 30.0F, 1.0F), slab(-63.0F, 10.0F, 27.0F, 29.0F, 0.6F)};
		skin(b, hull, 6.0F * fine, lit, 11, bridge);
		hull(b).colour(dark);
		Loft.cap(b, ShipsTiles.CAPITAL_TRENCH, bridge[2], true);
		Loft.cap(b, ShipsTiles.CAPITAL_TRENCH, bridge[0], false);
		b.fit(ShipsTiles.PLATE).white().pipe(0.35F, 5, -7.0F, 30.0F, -70.0F, -7.0F, 38.0F, -71.0F).pipe(0.25F, 5, 6.0F, 30.0F, -70.0F, 6.0F, 35.0F, -70.5F);

		// Guns in pairs along the spine and on the hammer.
		for (int i = 0; i < 8; i++) {
			float x = i < 4 ? 0.0F : (i % 2 == 0 ? -1 : 1) * (i < 6 ? 14.0F : 20.0F);
			float z = i < 4 ? -32.0F + i * 19.0F : i < 6 ? 52.0F : 70.0F;

			if (wreck && i >= 6) {
				continue;
			}

			float y = i < 4 ? 7.0F - i * 0.3F : i < 6 ? 5.2F : 4.2F;
			hull(b).colour(dark).fit(ShipsTiles.CAPITAL_TRENCH).box(x - 2.0, y, z - 2.0, x + 2.0, y + 1.6, z + 2.0);
			b.fit(ShipsTiles.PLATE).pipe(0.32F, 5, x - 0.8F, y + 1.0F, z, x - 0.8F, y + 2.0F, z + 6.0F).pipe(0.32F, 5, x + 0.8F, y + 1.0F, z, x + 0.8F, y + 2.0F, z + 6.0F).white();
		}

		// Small things on all of it, so that it looks as large as it is.
		for (int i = 0; i < 90; i++) {
			float z = -80.0F + random.nextFloat() * 158.0F;
			boolean front = z > 46.0F;
			float wide = front ? 22.0F : z < -44.0F ? 13.0F : 5.0F;
			float x = (random.nextFloat() * 2.0F - 1.0F) * wide;
			float top = front ? 5.4F - (z - 46.0F) * 0.055F : z < -44.0F ? 12.0F : 7.2F - (z + 44.0F) * 0.018F;

			if (z < -48.0F && Math.abs(x) < 10.0F || wreck && z > 62.0F) {
				continue;
			}

			float s = 0.5F + random.nextFloat() * 1.8F;
			hull(b).colour(random.nextInt(3) == 0 ? dark : hull).fit(random.nextInt(2) == 0 ? ShipsTiles.CAPITAL_TRENCH : ShipsTiles.CAPITAL)
					.box(x - s, top - 0.6, z - s * 1.4, x + s, top + 0.25 + random.nextFloat() * 0.9, z + s * 1.4);
		}

		// The engines.
		float[][] jets = {{-7.0F, 1.0F, 4.6F}, {7.0F, 1.0F, 4.6F}, {0.0F, -4.4F, 2.8F}, {0.0F, 6.0F, 2.4F}};

		for (float[] j : jets) {
			if (wreck && j[0] == 0.0F) {
				// (The way out.)
				continue;
			}

			hull(b).colour(dark).fit(ShipsTiles.CAPITAL_TRENCH);
			b.can(new Vector3f(j[0], j[1], -84.0F), new Vector3f(0.0F, 0.0F, -5.0F), j[2], j[2] * 1.12F, 16, 6.0F, false, false);

			if (lit) {
				b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(0xBFE6FF);
				Loft.disc(b, j[0], j[1], -86.5F, j[2] * 1.02F, false);
				Loft.halo(b, j[0], j[1], -90.0F, j[2] * 2.6F, 0x4C86B8);
			} else {
				b.fit(ShipsTiles.INTAKE).colour(0x3A3A3C);
				Loft.disc(b, j[0], j[1], -86.5F, j[2] * 1.02F, false);
			}
		}

		if (lit) {
			lamp(b, 31.0F, 0.0F, 66.0F, 0xFF4A3C, 3.0F);
			lamp(b, -31.0F, 0.0F, 66.0F, 0x5CFF86, 3.0F);
			lamp(b, 0.0F, -33.5F, -13.0F, 0xFFFFFF, 2.6F);
			lamp(b, -7.0F, 38.6F, -71.0F, 0xFF4A3C, 2.6F);
		} else {
			// Torn plates and beams stand out where it broke.
			for (int i = 0; i < 46; i++) {
				float z = -20.0F + random.nextFloat() * 44.0F;
				float a = random.nextFloat() * 6.28F;
				float r = 6.0F + random.nextFloat() * 2.0F;
				float x = (float) Math.cos(a) * r;
				float y = (float) Math.sin(a) * r * 0.9F;
				hull(b).colour(0x5A5654).fit(ShipsTiles.PLATE).pipe(0.18F + random.nextFloat() * 0.2F, 4, x * 0.92F, y * 0.92F, z, x * 1.1F, y * 1.1F, z + 1.0F, x * (1.3F + random.nextFloat() * 0.5F),
						y * (1.3F + random.nextFloat() * 0.5F), z + random.nextFloat() * 5.0F);
				b.fit(ShipsTiles.BURNT).colour(0xB0A8A0).twoSided(true);
				float s = 1.2F + random.nextFloat() * 2.4F;
				b.quad(new Vector3f(x * 1.05F, y * 1.05F, z), new Vector3f(x * 1.3F, y * 1.3F, z + s), new Vector3f(x * 1.35F + s, y * 1.3F + s * 0.4F, z + s * 1.2F), new Vector3f(x * 1.05F + s, y * 1.05F, z + 0.3F), 0, 0, 1, 1,
						new Vector3f(x, y, 0.4F).normalize());
				b.twoSided(false);
			}
		}

		hull(b).white();
		b.pop();
	}

	private static void lamp(MeshBuilder b, float x, float y, float z, int colour, float r) {
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(colour).box(x - 0.3, y - 0.3, z - 0.3, x + 0.3, y + 0.3, z + 0.3);
		Loft.halo(b, x, y, z, r, Speeder.shade(colour, 0.7F));
	}

	/** A wedge of the fleet, far off: 300 long, few faces. */
	public static void wedge(MeshBuilder b) {
		float z0 = -130.0F;
		float z1 = 170.0F;
		Vector3f bow = new Vector3f(0.0F, 0.0F, z1);

		for (int side = -1; side <= 1; side += 2) {
			Vector3f corner = new Vector3f(side * 92.0F, 0.0F, z0);

			for (int up = -1; up <= 1; up += 2) {
				Vector3f ridge = new Vector3f(0.0F, up * (up > 0 ? 24.0F : 16.0F), z0 + 8.0F);
				Vector3f edge = new Vector3f(side * 90.0F, up * 1.6F, z0);
				Vector3f tip = new Vector3f(0.0F, up * 1.6F, z1 - 4.0F);
				Vector3f out = new Vector3f(side * 0.25F, up, 0.15F).normalize();
				hull(b).colour(0xB4BAC2);
				Loft.piece(b, 40.0F, new int[] {ShipsTiles.CAPITAL}, side * 7 + up, tip, ridge, new Vector3f(edge).lerp(ridge, 0.001F), edge, out);
				b.layer(Layer.GLOW).fullBright().colour(0xC8B890);
				Loft.piece(b, 24.0F, new int[] {ShipsTiles.CAPITAL_GLOW}, side * 7 + up, tip, ridge, new Vector3f(edge).lerp(ridge, 0.001F), edge, out);
				// The back.
				hull(b).colour(0x7A828C);
				b.fit(ShipsTiles.CAPITAL_TRENCH).quad(edge, new Vector3f(0.0F, up * 1.6F, z0), ridge, ridge, 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, -1.0F));
			}

			// The seam along its edge.
			hull(b).colour(0x7A828C).fit(ShipsTiles.CAPITAL_TRENCH);
			b.quad(new Vector3f(corner).add(-side * 3.0F, 1.6F, 0.0F), new Vector3f(bow).add(0.0F, 1.6F, -5.0F), new Vector3f(bow).add(0.0F, -1.6F, -5.0F), new Vector3f(corner).add(-side * 3.0F, -1.6F, 0.0F), 0, 0, 1, 1,
					new Vector3f(side, 0.0F, 0.3F).normalize());
		}

		// The city on its back, the tower, two domes.
		skin(b, 0xB4BAC2, 14.0F, true, 3, slab(-112.0F, 40.0F, 16.0F, 30.0F, 3.0F), slab(-20.0F, 16.0F, 12.0F, 22.0F, 3.0F));
		skin(b, 0xB4BAC2, 12.0F, true, 4, slab(-110.0F, 26.0F, 28.0F, 39.0F, 3.0F), slab(-56.0F, 14.0F, 26.0F, 34.0F, 3.0F));
		box(b, 0xB4BAC2, ShipsTiles.CAPITAL, ShipsTiles.CAPITAL_GLOW, 10.0F, -9.0, 38.0, -106.0, 9.0, 54.0, -90.0);
		skin(b, 0xB4BAC2, 10.0F, true, 5, slab(-108.0F, 26.0F, 52.0F, 62.0F, 2.5F), slab(-92.0F, 24.0F, 53.0F, 61.0F, 2.5F));
		hull(b).colour(0xB4BAC2);
		Loft.cap(b, ShipsTiles.CAPITAL_TRENCH, slab(-92.0F, 24.0F, 53.0F, 61.0F, 2.5F), true);
		b.fit(ShipsTiles.CAPITAL).sphere(new Vector3f(-15.0F, 65.0F, -100.0F), 5.0F, 8, 6).sphere(new Vector3f(15.0F, 65.0F, -100.0F), 5.0F, 8, 6);

		for (int i = -1; i <= 1; i++) {
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(0xBFE6FF);
			Loft.disc(b, i * 38.0F, 0.0F, z0 - 1.0F, 13.0F, false);
			Loft.halo(b, i * 38.0F, 0.0F, z0 - 6.0F, 30.0F, 0x3C6E9C);
		}

		hull(b).white();
	}

	/** The mouth of the relay's shaft (where the way in begins) and the middle of its core. */
	public static final float STATION_MOUTH = 128.0F;

	/** The relay: a drum with rings round it, dishes, panels of cells; the shaft opens at +z. */
	public static void station(MeshBuilder b) {
		// The drum lies along z.
		float[][] drum = {Loft.circle(-96.0F, 0.0F, 0.0F, 34.0F, 34.0F, 16), Loft.circle(-84.0F, 0.0F, 0.0F, 58.0F, 58.0F, 16), Loft.circle(60.0F, 0.0F, 0.0F, 58.0F, 58.0F, 16), Loft.circle(84.0F, 0.0F, 0.0F, 40.0F, 40.0F, 16),
				Loft.circle(STATION_MOUTH - 2.0F, 0.0F, 0.0F, 20.0F, 20.0F, 16)};
		hull(b).colour(0xC2C8D0);
		Loft.skin(b, 5.0F, new int[] {ShipsTiles.CAPITAL, ShipsTiles.CAPITAL, ShipsTiles.STATION}, 21, drum);
		b.layer(Layer.GLOW).fullBright().colour(0xFFE6B8);
		Loft.skin(b, 5.0F, new int[] {ShipsTiles.CAPITAL_GLOW}, 21, 0, 1000, true, drum[1], drum[2]);
		hull(b).colour(DARK);

		// Its back is open in the middle: the shaft goes on to there.
		for (int i = 0; i < 16; i++) {
			double a = Math.PI * 2.0 * i / 16.0;
			double c = Math.PI * 2.0 * (i + 1) / 16.0;
			b.fit(ShipsTiles.CAPITAL_TRENCH).quad(point(a, 34.0, -96.0), point(c, 34.0, -96.0), point(c, 8.0, -96.0), point(a, 8.0, -96.0), 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, -1.0F));
		}

		// The lip round the mouth.
		b.colour(0x9CA2AA).fit(ShipsTiles.CAPITAL_TRENCH).can(new Vector3f(0.0F, 0.0F, STATION_MOUTH - 6.0F), new Vector3f(0.0F, 0.0F, 8.0F), 22.0F, 22.0F, 20, 10.0F, false, false);

		for (int i = 0; i < 20; i++) {
			double a = Math.PI * 2.0 * i / 20.0;
			double c = Math.PI * 2.0 * (i + 1) / 20.0;
			b.colour(0x9CA2AA).fit(ShipsTiles.CAPITAL).quad(point(a, 22.0, STATION_MOUTH + 2.0), point(c, 22.0, STATION_MOUTH + 2.0), point(c, 13.0, STATION_MOUTH + 2.0), point(a, 13.0, STATION_MOUTH + 2.0), 0, 0, 1, 1,
					new Vector3f(0.0F, 0.0F, 1.0F));

			if (i % 2 == 0) {
				Vector3f p = point((a + c) * 0.5, 17.5, STATION_MOUTH + 2.4);
				lamp(b, p.x, p.y, p.z, i % 4 == 0 ? 0xFFB45A : 0xFF5A46, 4.0F);
				hull(b);
			}
		}

		// Two rings on spokes.
		for (int k = 0; k < 2; k++) {
			float z = k == 0 ? -40.0F : 24.0F;
			float r = k == 0 ? 112.0F : 88.0F;
			int parts = 40;

			for (int i = 0; i < parts; i++) {
				double a = Math.PI * 2.0 * i / parts;
				double c = Math.PI * 2.0 * (i + 1) / parts;
				float w = 5.0F;
				hull(b).colour(i % 5 == 0 ? RED : 0xB6BCC4).fit(ShipsTiles.CAPITAL);
				b.quad(point(a, r, z + w), point(c, r, z + w), point(c, r, z - w), point(a, r, z - w), 0, 0, 1, 1, point((a + c) / 2, 1.0, 0.0));
				b.quad(point(a, r - 8.0, z + w), point(c, r - 8.0, z + w), point(c, r - 8.0, z - w), point(a, r - 8.0, z - w), 0, 0, 1, 1, point((a + c) / 2, -1.0, 0.0));
				b.colour(DARK).fit(ShipsTiles.CAPITAL_TRENCH);
				b.quad(point(a, r, z + w), point(c, r, z + w), point(c, r - 8.0, z + w), point(a, r - 8.0, z + w), 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, 1.0F));
				b.quad(point(a, r, z - w), point(c, r, z - w), point(c, r - 8.0, z - w), point(a, r - 8.0, z - w), 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, -1.0F));
				b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.CAPITAL_GLOW).colour(0xFFE6B8);
				b.quad(point(a, r, z + w), point(c, r, z + w), point(c, r, z - w), point(a, r, z - w), 0, 0, 1, 1, point((a + c) / 2, 1.0, 0.0));
			}

			for (int i = 0; i < 6; i++) {
				double a = Math.PI * i / 3.0 + k * 0.5;
				Vector3f in = point(a, 50.0, z);
				Vector3f out = point(a, r - 6.0, z);
				hull(b).colour(0x9CA2AA).fit(ShipsTiles.CAPITAL_TRENCH).pipe(2.6F, 6, in.x, in.y, in.z, out.x, out.y, out.z);
			}
		}

		// Dishes that listen, on masts at the back.
		for (int i = 0; i < 3; i++) {
			double a = Math.PI * 2.0 * i / 3.0 + 0.5;
			Vector3f foot = point(a, 50.0, -78.0);
			Vector3f head = point(a, 92.0, -118.0);
			hull(b).colour(DARK).fit(ShipsTiles.CAPITAL_TRENCH).pipe(2.0F, 6, foot.x, foot.y, foot.z, head.x, head.y, head.z);
			Vector3f way = new Vector3f(head).sub(foot).normalize();
			b.colour(0xD2D6DC).fit(ShipsTiles.STATION).twoSided(true).can(head, new Vector3f(way).mul(12.0F), 5.0F, 30.0F, 18, 8.0F, true, false).twoSided(false);
			Vector3f tip = new Vector3f(head).add(new Vector3f(way).mul(26.0F));
			b.colour(DARK).fit(ShipsTiles.PLATE).pipe(0.6F, 4, head.x, head.y, head.z, tip.x, tip.y, tip.z);
			lamp(b, tip.x, tip.y, tip.z, 0xFF4A3C, 5.0F);
		}

		hull(b).white();
	}

	private static Vector3f point(double a, double r, double z) {
		return new Vector3f((float) (Math.cos(a) * r), (float) (Math.sin(a) * r), (float) z);
	}

	/** Lumps of rock and scrap that drift about: five shapes, about 2 wide. */
	public static void lump(MeshBuilder b, int kind) {
		Random random = new Random(kind * 31L + 5L);
		hull(b).white();

		if (kind < 3) {
			// A stone: a ball with its corners pushed about.
			int sides = 9;
			int rows = 6;
			float[][] far = new float[rows + 1][sides];

			for (int r = 0; r <= rows; r++) {
				for (int i = 0; i < sides; i++) {
					far[r][i] = 0.72F + random.nextFloat() * 0.5F;
				}
			}

			b.fit(ShipsTiles.ROCK).colour(kind == 0 ? 0xD8CCC0 : kind == 1 ? 0xB8B4B0 : 0xC8B8A4);

			for (int r = 0; r < rows; r++) {
				for (int i = 0; i < sides; i++) {
					Vector3f p = stone(r, i, rows, sides, far);
					Vector3f q = stone(r, i + 1, rows, sides, far);
					Vector3f s = stone(r + 1, i + 1, rows, sides, far);
					Vector3f t = stone(r + 1, i, rows, sides, far);
					Vector3f n = new Vector3f(p).add(q).add(s).add(t).normalize();
					b.polyFacing(List.of(p, q, s), n).polyFacing(List.of(p, s, t), n);
				}
			}
		} else {
			// Scrap: a bent plate with a beam.
			b.twoSided(true).fit(ShipsTiles.BURNT).colour(0xD8D4D0);
			b.quad(new Vector3f(-1.2F, 0.1F, -0.8F), new Vector3f(0.2F, 0.35F, -0.9F), new Vector3f(0.1F, 0.2F, 0.9F), new Vector3f(-1.1F, -0.1F, 0.8F), 0, 0, 1, 1, new Vector3f(0.0F, 1.0F, 0.0F));
			b.quad(new Vector3f(0.2F, 0.35F, -0.9F), new Vector3f(1.2F, -0.3F, -0.6F), new Vector3f(1.0F, -0.5F, 0.7F), new Vector3f(0.1F, 0.2F, 0.9F), 0, 0, 1, 1, new Vector3f(0.4F, 1.0F, 0.0F).normalize());
			b.twoSided(false).fit(ShipsTiles.PLATE).white().pipe(0.09F, 5, -1.5F, -0.2F, 0.3F, 0.0F, 0.1F, 0.2F, kind == 4 ? 0.9F : 1.7F, kind == 4 ? 1.0F : -0.2F, -0.1F);
			b.fit(ShipsTiles.CAPITAL_TRENCH).box(-0.4, -0.35, -0.3, 0.3, 0.05, 0.35);
		}

		hull(b).white();
	}

	private static Vector3f stone(int r, int i, int rows, int sides, float[][] far) {
		double up = Math.PI * r / rows;
		double a = Math.PI * 2.0 * i / sides;
		float f = r == 0 ? far[0][0] : r == rows ? far[rows][0] : far[r][i % sides];
		return new Vector3f((float) (Math.sin(up) * Math.cos(a)) * f, (float) Math.cos(up) * f * 0.85F, (float) (Math.sin(up) * Math.sin(a)) * f * 1.15F);
	}
}
