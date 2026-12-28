package com.phiro.sabercraft.client.voyage.craft;

import java.util.Random;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.voyage.flight.SpaceSky;

/**
 * Phase 34: the great ships that hold the planet, of our own design, each to be told from the others by its
 * outline alone: the flagship is one long wedge with a tower, the escort a slender fork with fins at its
 * stern, the carrier a broad, blunt hull with two towers, a lit flight deck down its back and fighters
 * hanging under its flanks. The bow is at +z, zero the middle. Drawn once and kept; lit by the sun of the
 * space sky (the pen must lie as the ship does when it is drawn).
 */
public final class Fleet {
	private static final int PALE = 0xCED3D8;
	private static final int GREY = 0xA4ABB3;
	private static final int DARK = 0x5E656E;
	private static final int RED = 0x9A3428;
	private static final int WARM = 0xFFE6B8;
	private static final int COLD = 0xA8DCFF;
	/** What the planet and the stars throw onto the side the sun does not reach. */
	private static final float FILL = 0.48F;

	private Fleet() {
	}

	static void previewFlagship(MeshBuilder b) {
		b.scale(0.055F, 0.055F, 0.055F).translate(0.0, 60.0, 0.0);
		flagship(b);
	}

	static void previewEscort(MeshBuilder b) {
		b.scale(0.11F, 0.11F, 0.11F).translate(0.0, 40.0, 0.0);
		escort(b);
	}

	static void previewCarrier(MeshBuilder b) {
		b.scale(0.065F, 0.065F, 0.065F).translate(0.0, 55.0, 0.0);
		carrier(b);
	}

	// --- What they are made of --------------------------------------------------------------------------

	private static MeshBuilder hull(MeshBuilder b) {
		return b.layer(Layer.SOLID).worldLight();
	}

	/** Plating between frames, with its windows lit. */
	private static void skin(MeshBuilder b, int tint, float scale, boolean lit, int seed, float[]... frames) {
		hull(b).colour(tint);
		Loft.skin(b, scale, new int[] {ShipsTiles.CAPITAL}, seed, frames);

		if (lit) {
			b.layer(Layer.GLOW).fullBright().colour(WARM);
			Loft.skin(b, scale, new int[] {ShipsTiles.CAPITAL_GLOW}, seed, frames);
		}

		hull(b).white();
	}

	private static void caps(MeshBuilder b, int tint, int tile, float[] back, float[] front) {
		hull(b).colour(tint);

		if (back != null) {
			Loft.cap(b, tile, back, false);
		}

		if (front != null) {
			Loft.cap(b, tile, front, true);
		}

		b.white();
	}

	private static void box(MeshBuilder b, int tint, int tile, float scale, double x0, double y0, double z0, double x1, double y1, double z1) {
		hull(b).colour(tint).tile(tile, scale).box(x0, y0, z0, x1, y1, z1).white();
	}

	private static void shine(MeshBuilder b, int tint, int tile, double x0, double y0, double z0, double x1, double y1, double z1) {
		b.layer(Layer.GLOW).fullBright().colour(tint).fit(tile).box(x0, y0, z0, x1, y1, z1);
		hull(b).white();
	}

	/** A step of a superstructure: its foot and its smaller top, both from z0 (the stern) to z1, its front sloping. */
	private static void step(MeshBuilder b, int tint, float scale, int seed, float z0, float z1, float wide, float narrow, float low, float high, float slope) {
		float[] back = Loft.half(z0, wide - 1.0F, high, wide, low);
		float[] front = Loft.half(z1 - slope, narrow - 0.8F, high, narrow, low);
		skin(b, tint, scale, true, seed, back, front, Loft.half(z1, narrow - 0.8F, low + 0.2F, narrow, low));
		caps(b, tint, ShipsTiles.CAPITAL, back, null);
	}

	/** The bridge: a neck and a head that lies across it, windows along its brow, a sensor dome at each end. */
	private static void bridge(MeshBuilder b, float x, float y, float z, float high, float wide, boolean domes) {
		float neck = wide * 0.34F;
		b.push().translate(x, y, z);
		step(b, GREY, 7.0F, 41, -neck * 1.1F, neck * 1.3F, neck, neck * 0.8F, 0.0F, high, neck * 0.7F);
		float top = high + wide * 0.30F;
		float[] back = Loft.half(-neck * 1.3F, wide * 0.80F, top, wide, high + wide * 0.12F, wide * 0.86F, high - 0.2F);
		float[] middle = Loft.half(neck * 0.5F, wide * 0.84F, top, wide * 1.04F, high + wide * 0.12F, wide * 0.9F, high - 0.2F);
		float[] brow = Loft.half(neck * 1.5F, wide * 0.62F, top - wide * 0.08F, wide * 0.72F, high + wide * 0.10F, wide * 0.62F, high + 0.3F);
		skin(b, PALE, 6.0F, false, 43, back, middle, brow);
		caps(b, GREY, ShipsTiles.CAPITAL_TRENCH, back, brow);
		// The row of windows of the bridge itself, and more behind it.
		float ledge = high + wide * 0.105F;
		shine(b, WARM, ShipsTiles.STATION_GLOW, -wide * 0.55F, ledge, neck * 1.5F, wide * 0.55F, ledge + wide * 0.05F, neck * 1.5F + 0.15F);
		shine(b, WARM, ShipsTiles.CAPITAL_GLOW, -wide * 0.7F, high + wide * 0.1F, -neck * 1.3F - 0.12F, wide * 0.7F, high + wide * 0.2F, -neck * 1.3F);

		for (int side = -1; side <= 1; side += 2) {
			if (domes) {
				hull(b).colour(PALE).fit(ShipsTiles.CAPITAL).sphere(new Vector3f(side * wide * 0.56F, top + wide * 0.16F, -neck * 0.4F), wide * 0.2F, 12, 8);
				box(b, DARK, ShipsTiles.CAPITAL_TRENCH, 4.0F, side * wide * 0.56F - wide * 0.08F, top - 0.2, -neck * 0.4F - wide * 0.08F, side * wide * 0.56F + wide * 0.08F, top + wide * 0.05F, -neck * 0.4F + wide * 0.08F);
			}

			hull(b).colour(DARK).fit(ShipsTiles.PLATE).pipe(wide * 0.018F, 5, side * wide * 0.2F, top, -neck * 0.6F, side * wide * 0.2F, top + wide * 0.5F, -neck * 0.75F);
		}

		lamp(b, 0.0F, top + wide * 0.08F, -neck * 0.6F, 0xFF4A3C, wide * 0.14F);
		b.pop();
	}

	private static void lamp(MeshBuilder b, float x, float y, float z, int colour, float r) {
		float s = r * 0.12F;
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(colour).box(x - s, y - s, z - s, x + s, y + s, z + s);
		Loft.halo(b, x, y, z, r, Speeder.shade(colour, 0.7F));
	}

	/** An engine that looks out of the stern: its bell, the fire in it, the shine behind it. */
	private static void jet(MeshBuilder b, float x, float y, float z, float r) {
		hull(b).colour(DARK).fit(ShipsTiles.CAPITAL_TRENCH).can(new Vector3f(x, y, z + r * 0.5F), new Vector3f(0.0F, 0.0F, -r * 1.3F), r * 0.95F, r * 1.18F, 18, 6.0F, false, false);
		b.colour(0x3C4148).can(new Vector3f(x, y, z - r * 0.75F), new Vector3f(0.0F, 0.0F, r * 0.7F), r * 1.10F, r * 0.8F, 18, 6.0F, false, true);
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(0xD8F0FF);
		Loft.disc(b, x, y, z - r * 0.35F, r * 0.98F, false);
		Loft.halo(b, x, y, z - r * 1.2F, r * 2.7F, 0x4A88BE);
		b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(EffectsTiles.STREAK).colour(0x2E5C88);
		b.quad(new Vector3f(x - r * 0.7F, y, z - r * 5.5F), new Vector3f(x + r * 0.7F, y, z - r * 5.5F), new Vector3f(x + r * 0.8F, y, z - r * 0.6F), new Vector3f(x - r * 0.8F, y, z - r * 0.6F), 0, 0, 1, 1, new Vector3f(0.0F, 1.0F, 0.0F));
		b.quad(new Vector3f(x, y - r * 0.7F, z - r * 5.5F), new Vector3f(x, y + r * 0.7F, z - r * 5.5F), new Vector3f(x, y + r * 0.8F, z - r * 0.6F), new Vector3f(x, y - r * 0.8F, z - r * 0.6F), 0, 0, 1, 1, new Vector3f(1.0F, 0.0F, 0.0F));
		b.twoSided(false);
		hull(b).white();
	}

	/** A gun turret with two barrels that look forward and a little up; turned round y. */
	private static void guns(MeshBuilder b, float x, float y, float z, float size, float turn) {
		b.push().translate(x, y, z).rotateY(turn).scale(size, size, size);
		hull(b).colour(DARK).fit(ShipsTiles.CAPITAL_TRENCH).can(new Vector3f(0.0F, -0.3F, 0.0F), new Vector3f(0.0F, 0.8F, 0.0F), 1.5F, 1.3F, 10, 3.0F, false, true);
		b.colour(GREY).fit(ShipsTiles.CAPITAL).box(-1.1, 0.4, -1.1, 1.1, 1.5, 1.1);
		b.fit(ShipsTiles.PLATE).pipe(0.2F, 6, -0.55F, 1.0F, 0.6F, -0.55F, 1.7F, 4.4F).pipe(0.2F, 6, 0.55F, 1.0F, 0.6F, 0.55F, 1.7F, 4.4F);
		b.white().pop();
	}

	/** Small things on a plate between two corners, so that it looks as large as it is: boxes, vents, low walls; none where the height is not a number. */
	private static void clutter(MeshBuilder b, Random random, int count, float x0, float x1, float z0, float z1, float size, java.util.function.DoubleBinaryOperator top) {
		for (int i = 0; i < count; i++) {
			float x = x0 + (x1 - x0) * random.nextFloat();
			float z = z0 + (z1 - z0) * random.nextFloat();
			float y = (float) top.applyAsDouble(x, z);

			if (Float.isNaN(y)) {
				continue;
			}

			float s = size * (0.4F + random.nextFloat());
			float l = s * (0.8F + random.nextFloat() * 1.8F);
			hull(b).colour(random.nextInt(3) == 0 ? DARK : random.nextInt(2) == 0 ? GREY : PALE).fit(random.nextInt(2) == 0 ? ShipsTiles.CAPITAL_TRENCH : ShipsTiles.CAPITAL)
					.box(x - s, y - size, z - l, x + s, y + s * (0.25F + random.nextFloat() * 0.5F), z + l);
		}

		b.white();
	}

	/** Hexagonal: sharp along its sides, a ridge plate above and below. */
	private static float[] blade(float z, float wide, float ridge, float high, float deep, float edge) {
		return Loft.half(z, ridge, high, wide, edge, wide, -edge, ridge, -deep);
	}

	// --- The flagship -----------------------------------------------------------------------------------

	/** One long wedge, a city that rises in steps to the tower at its stern; 330 long. */
	public static void flagship(MeshBuilder b) {
		b.space(SpaceSky.SUN, FILL);
		float z0 = -140.0F;
		float z1 = 190.0F;
		Random random = new Random(11);

		for (int side = -1; side <= 1; side += 2) {
			for (int up = -1; up <= 1; up += 2) {
				Vector3f ridge = new Vector3f(0.0F, up * (up > 0 ? 25.0F : 19.0F), z0 + 6.0F);
				Vector3f edge = new Vector3f(side * 98.0F, up * 2.4F, z0);
				Vector3f tip = new Vector3f(0.0F, up * 2.4F, z1 - 6.0F);
				Vector3f out = new Vector3f(side * 0.25F, up, 0.15F).normalize();
				hull(b).colour(up > 0 ? PALE : GREY);
				Loft.piece(b, 26.0F, new int[] {ShipsTiles.CAPITAL}, side * 7 + up, tip, ridge, new Vector3f(edge).lerp(ridge, 0.001F), edge, out);
				b.layer(Layer.GLOW).fullBright().colour(0xD8C49A);
				Loft.piece(b, 26.0F, new int[] {ShipsTiles.CAPITAL_GLOW}, side * 7 + up, tip, ridge, new Vector3f(edge).lerp(ridge, 0.001F), edge, out);
				hull(b).colour(DARK).fit(ShipsTiles.CAPITAL_TRENCH);
				b.quad(edge, new Vector3f(0.0F, up * 2.4F, z0), ridge, ridge, 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, -1.0F));
			}

			// The seam along its edge, set back, with lights in it.
			Vector3f p = new Vector3f(side * 95.0F, 2.4F, z0);
			Vector3f q = new Vector3f(0.0F, 2.4F, z1 - 12.0F);
			Vector3f out = new Vector3f(side, 0.0F, 0.3F).normalize();
			hull(b).colour(DARK);
			Loft.piece(b, 16.0F, new int[] {ShipsTiles.CAPITAL_TRENCH}, 5, p, q, new Vector3f(q).add(0.0F, -4.8F, 0.0F), new Vector3f(p).add(0.0F, -4.8F, 0.0F), out);
			b.layer(Layer.GLOW).fullBright().colour(WARM);
			Loft.piece(b, 16.0F, new int[] {ShipsTiles.CAPITAL_TRENCH_GLOW}, 5, p, q, new Vector3f(q).add(0.0F, -4.8F, 0.0F), new Vector3f(p).add(0.0F, -4.8F, 0.0F), out);
			hull(b).white();
		}

		// The city: terraces, each one shorter, with a deep street between it and the plates.
		step(b, GREY, 13.0F, 3, z0 + 6.0F, 40.0F, 47.0F, 13.0F, 6.0F, 27.0F, 12.0F);
		step(b, PALE, 11.0F, 4, z0 + 10.0F, 4.0F, 36.0F, 13.0F, 27.0F, 34.0F, 8.0F);
		step(b, GREY, 10.0F, 5, z0 + 12.0F, -34.0F, 27.0F, 13.0F, 34.0F, 41.0F, 7.0F);
		step(b, PALE, 9.0F, 6, z0 + 14.0F, -66.0F, 19.0F, 12.0F, 41.0F, 48.0F, 6.0F);
		bridge(b, 0.0F, 48.0F, -100.0F, 17.0F, 31.0F, true);
		clutter(b, random, 70, -30.0F, 30.0F, -120.0F, 26.0F, 1.7F, (x, z) -> {
			double t = (z - (z0 + 6.0)) / (40.0 - z0 - 6.0);
			double wide = 47.0 + (13.0 - 47.0) * t;
			return Math.abs(x) < wide - 3.0 && z < 24.0 ? z < 0.0 && Math.abs(x) < 33.0 - 20.0 * (z + 130.0) / 134.0 ? 34.0 : 27.0 : Double.NaN;
		});

		// Eight heavy turrets beside the city.
		for (int i = 0; i < 4; i++) {
			for (int side = -1; side <= 1; side += 2) {
				float z = -106.0F + i * 24.0F;
				guns(b, side * (56.0F - i * 7.6F), 13.0F + i * 0.2F, z, 3.0F, side * 14.0F);
			}
		}

		// Its belly: the great bay, lit, and the dome of the reactor.
		box(b, DARK, ShipsTiles.CAPITAL_TRENCH, 8.0F, -15.0, -17.5, -30.0, 15.0, -9.0, 26.0);
		shine(b, COLD, ShipsTiles.STATION_GLOW, -12.0, -17.7, -26.0, 12.0, -17.5, 22.0);
		hull(b).colour(GREY).fit(ShipsTiles.CAPITAL).sphere(new Vector3f(0.0F, -14.0F, -70.0F), 13.0F, 16, 10);

		for (int i = -1; i <= 1; i++) {
			jet(b, i * 36.0F, 1.0F, z0 - 1.0F, 13.5F);
		}

		for (int i = 0; i < 4; i++) {
			jet(b, (i - 1.5F) * 24.0F, i == 0 || i == 3 ? -7.0F : -11.0F, z0 - 1.0F, 4.6F);
		}

		lamp(b, 98.0F, 0.0F, z0 + 4.0F, 0x5CFF86, 9.0F);
		lamp(b, -98.0F, 0.0F, z0 + 4.0F, 0xFF4A3C, 9.0F);
		hull(b).white();
	}

	// --- The escort ------------------------------------------------------------------------------------

	/** A slender fork: two prongs before, a tower on a thin body, fins at its stern; 160 long. */
	public static void escort(MeshBuilder b) {
		b.space(SpaceSky.SUN, FILL);
		Random random = new Random(23);
		// The body, sharp along its sides.
		float[][] body = {blade(-62.0F, 13.0F, 9.0F, 7.0F, 6.0F, 2.0F), blade(-44.0F, 22.0F, 9.0F, 8.0F, 7.0F, 1.6F), blade(-8.0F, 21.0F, 9.0F, 7.4F, 6.4F, 1.4F), blade(14.0F, 18.0F, 8.0F, 6.0F, 5.0F, 1.3F)};
		skin(b, PALE, 9.0F, true, 1, body);
		caps(b, DARK, ShipsTiles.CAPITAL_TRENCH, body[0], body[3]);

		for (int side = -1; side <= 1; side += 2) {
			// The prongs: long, thin, their points turned a little inwards, a dark gap between them.
			float[][] prong = {prong(10.0F, side, 5.0F, 18.6F, 5.4F, 4.4F), prong(40.0F, side, 6.6F, 16.4F, 4.2F, 3.4F), prong(74.0F, side, 7.4F, 12.4F, 2.4F, 1.9F), prong(94.0F, side, 7.0F, 8.4F, 0.7F, 0.6F)};
			hull(b).colour(PALE);
			Loft.skin(b, 8.0F, new int[] {ShipsTiles.CAPITAL}, 5, prong);
			b.layer(Layer.GLOW).fullBright().colour(WARM);
			Loft.skin(b, 8.0F, new int[] {ShipsTiles.CAPITAL_GLOW}, 5, prong[0], prong[1], prong[2]);
			caps(b, GREY, ShipsTiles.CAPITAL, null, prong[3]);
			// A band of the blockade's red across each, and a stripe back along the body.
			hull(b).colour(RED).fit(ShipsTiles.CAPITAL);
			b.quad(new Vector3f(side * 6.4F, 4.75F, 34.0F), new Vector3f(side * 14.8F, 2.5F, 34.0F), new Vector3f(side * 14.0F, 2.0F, 44.0F), new Vector3f(side * 6.9F, 4.22F, 44.0F), 0, 0, 1, 1, new Vector3f(side * 0.25F, 1.0F, 0.0F));
			b.quad(new Vector3f(side * 13.6F, 5.85F, -42.0F), new Vector3f(side * 17.0F, 4.05F, -42.0F), new Vector3f(side * 16.0F, 4.05F, -8.0F), new Vector3f(side * 13.0F, 5.60F, -8.0F), 0, 0, 1, 1, new Vector3f(side * 0.5F, 1.0F, 0.0F));
			// The seam on its flank.
			box(b, DARK, ShipsTiles.CAPITAL_TRENCH, 5.0F, side * 20.9 - 0.8, -1.2, -42.0, side * 20.9 + 0.8, 1.2, -10.0);
			shine(b, WARM, ShipsTiles.CAPITAL_TRENCH_GLOW, side * 21.72 - 0.02, -1.1, -41.0, side * 21.72 + 0.02, 1.1, -11.0);
			// Fins: out, down and back.
			fin(b, side, 19.0F, 1.0F, 40.0F, -17.0F, -34.0F, -58.0F, -56.0F, -76.0F, 1.3F);
			fin(b, side, 12.0F, 5.0F, 25.0F, 19.0F, -46.0F, -62.0F, -60.0F, -74.0F, 1.0F);
			lamp(b, side * 40.0F, -17.0F, -72.0F, side > 0 ? 0x5CFF86 : 0xFF4A3C, 4.0F);
			lamp(b, side * 7.7F, 0.0F, 95.0F, 0xFFFFFF, 3.0F);
			// Guns on the prongs and the shoulders.
			guns(b, side * 11.0F, 4.6F, 22.0F, 1.2F, side * 8.0F);
			guns(b, side * 10.8F, 3.0F, 56.0F, 1.0F, side * 4.0F);
			guns(b, side * 12.0F, 7.0F, -20.0F, 1.5F, side * 20.0F);
			guns(b, side * 12.0F, 7.2F, -36.0F, 1.5F, side * 30.0F);
		}

		// Between the prongs: the long gun, its cradle, lights where it is fed.
		box(b, DARK, ShipsTiles.CAPITAL_TRENCH, 5.0F, -4.6, -2.6, 13.0, 4.6, 2.6, 26.0);
		hull(b).colour(DARK).fit(ShipsTiles.CAPITAL_TRENCH).can(new Vector3f(0.0F, 0.0F, 24.0F), new Vector3f(0.0F, 0.0F, 30.0F), 2.0F, 1.5F, 12, 6.0F, false, true);
		b.colour(GREY).can(new Vector3f(0.0F, 0.0F, 40.0F), new Vector3f(0.0F, 0.0F, 5.0F), 2.3F, 2.3F, 12, 4.0F, true, true);
		shine(b, 0x8FFFA0, ShipsTiles.LAMP, -0.8, -0.8, 54.0, 0.8, 0.8, 54.3);

		// The spine and the tower.
		step(b, GREY, 7.0F, 7, -58.0F, 8.0F, 9.0F, 4.5F, 6.0F, 11.0F, 5.0F);
		step(b, PALE, 6.0F, 8, -56.0F, -18.0F, 7.0F, 4.0F, 11.0F, 15.0F, 4.0F);
		bridge(b, 0.0F, 15.0F, -40.0F, 8.5F, 12.5F, false);
		clutter(b, random, 46, -16.0F, 16.0F, -52.0F, 10.0F, 0.8F, (x, z) -> Math.abs(x) < 8.0 ? Double.NaN : 7.9 - (Math.abs(x) - 9.0) * 0.5 - Math.max(0.0, z + 8.0) * 0.05);
		// Under it: a keel with the shuttle's bay.
		float[][] keel = {Loft.half(-50.0F, 6.0F, -5.0F, 4.0F, -11.0F), Loft.half(-10.0F, 5.0F, -5.0F, 3.0F, -10.0F), Loft.half(4.0F, 3.0F, -4.4F, 2.0F, -5.5F)};
		skin(b, GREY, 7.0F, true, 9, keel);
		caps(b, DARK, ShipsTiles.CAPITAL_TRENCH, keel[0], keel[2]);

		// Its engines: four in a row, the two in the middle larger.
		box(b, DARK, ShipsTiles.CAPITAL_TRENCH, 5.0F, -17.0, -5.0, -66.0, 17.0, 5.6, -60.0);
		jet(b, 5.2F, 0.2F, -66.0F, 4.4F);
		jet(b, -5.2F, 0.2F, -66.0F, 4.4F);
		jet(b, 13.6F, 0.0F, -65.0F, 2.9F);
		jet(b, -13.6F, 0.0F, -65.0F, 2.9F);
		hull(b).white();
	}

	private static float[] prong(float z, int side, float in, float out, float high, float deep) {
		float mid = in + (out - in) * 0.36F;
		return new float[] {z, side * in, high * 0.7F, side * mid, high, side * out, 0.8F, side * out, -0.8F, side * mid, -deep, side * in, -deep * 0.7F};
	}

	/** A fin: from its root (x0, y0, between z0 and z1) to its tip (x1, y1, between z2 and z3). */
	private static void fin(MeshBuilder b, int side, float x0, float y0, float x1, float y1, float z0, float z1, float z2, float z3, float thick) {
		Vector3f a = new Vector3f(side * x0, y0, z0);
		Vector3f c = new Vector3f(side * x0, y0, z1);
		Vector3f d = new Vector3f(side * x1, y1, z3);
		Vector3f e = new Vector3f(side * x1, y1, z2);
		Vector3f up = new Vector3f(d).sub(a).cross(new Vector3f(e).sub(c)).normalize();

		if (up.y < 0.0F) {
			up.negate();
		}

		Vector3f o = new Vector3f(up).mul(thick * 0.5F);
		hull(b).colour(GREY);
		Loft.piece(b, 8.0F, new int[] {ShipsTiles.CAPITAL}, 3, new Vector3f(a).add(o), new Vector3f(e).add(o), new Vector3f(d).add(o), new Vector3f(c).add(o), up);
		Loft.piece(b, 8.0F, new int[] {ShipsTiles.CAPITAL}, 4, new Vector3f(a).sub(o), new Vector3f(e).sub(o), new Vector3f(d).sub(o), new Vector3f(c).sub(o), new Vector3f(up).negate());
		b.colour(DARK);
		Loft.piece(b, 6.0F, new int[] {ShipsTiles.CAPITAL_TRENCH}, 5, new Vector3f(a).add(o), new Vector3f(e).add(o), new Vector3f(e).sub(o), new Vector3f(a).sub(o), new Vector3f(side * 0.4F, 0.0F, 1.0F));
		Loft.piece(b, 6.0F, new int[] {ShipsTiles.CAPITAL_TRENCH}, 6, new Vector3f(c).add(o), new Vector3f(d).add(o), new Vector3f(d).sub(o), new Vector3f(c).sub(o), new Vector3f(side * -0.2F, 0.0F, -1.0F));
		b.colour(RED);
		Loft.piece(b, 6.0F, new int[] {ShipsTiles.CAPITAL}, 7, new Vector3f(e).add(o), new Vector3f(d).add(o), new Vector3f(d).sub(o), new Vector3f(e).sub(o), new Vector3f(side, y1 > y0 ? 0.6F : -0.6F, 0.0F));
		b.white();
	}

	// --- The carrier -----------------------------------------------------------------------------------

	/** Broad and blunt: a lit flight deck down the middle of its back, two towers, bays and fighters along its flanks; 280 long. */
	public static void carrier(MeshBuilder b) {
		b.space(SpaceSky.SUN, FILL);
		Random random = new Random(37);
		float[][] frames = {
				// z, half width, inner edge of the shoulder, height of the shoulder, depth, the edge's half height.
				{-120.0F, 58.0F, 15.0F, 17.0F, 20.0F, 5.0F}, {-96.0F, 68.0F, 11.0F, 19.0F, 23.0F, 5.0F}, {-20.0F, 60.0F, 11.0F, 17.0F, 20.0F, 5.0F}, {70.0F, 40.0F, 11.0F, 12.0F, 13.0F, 4.6F},
				{126.0F, 27.0F, 11.0F, 8.0F, 8.0F, 4.0F}, {140.0F, 23.0F, 11.0F, 6.0F, 6.0F, 3.4F}};

		for (int side = -1; side <= 1; side += 2) {
			float[][] shoulder = new float[frames.length][];

			for (int i = 0; i < frames.length; i++) {
				float[] f = frames[i];
				shoulder[i] = new float[] {f[0], side * f[2], f[3], side * f[1], f[5], side * f[1], -f[5], side * (f[2] + 6.0F), -f[4], 0.0F, -f[4] - 1.0F};
			}

			hull(b).colour(PALE);
			Loft.skin(b, 15.0F, new int[] {ShipsTiles.CAPITAL}, 3, 0, 1000, false, shoulder);
			b.layer(Layer.GLOW).fullBright().colour(0xE8D4A8);
			Loft.skin(b, 15.0F, new int[] {ShipsTiles.CAPITAL_GLOW}, 3, 0, 1000, false, shoulder);

			// The walls of the flight deck and what shines on them.
			for (int i = 1; i + 1 < frames.length; i++) {
				float[] p = frames[i];
				float[] q = frames[i + 1];
				Vector3f a = new Vector3f(side * p[2], p[3], p[0]);
				Vector3f c = new Vector3f(side * q[2], q[3], q[0]);
				Vector3f in = new Vector3f(-side, 0.0F, 0.0F);
				hull(b).colour(DARK);
				Loft.piece(b, 9.0F, new int[] {ShipsTiles.CAPITAL_TRENCH}, i, a, c, new Vector3f(side * q[2], 2.0F, q[0]), new Vector3f(side * p[2], 2.0F, p[0]), in);
				b.layer(Layer.GLOW).fullBright().colour(COLD).fit(ShipsTiles.STATION_GLOW);
				b.quad(new Vector3f(side * (p[2] - 0.1F), 4.6F, p[0]), new Vector3f(side * (q[2] - 0.1F), 4.6F, q[0]), new Vector3f(side * (q[2] - 0.1F), 3.4F, q[0]), new Vector3f(side * (p[2] - 0.1F), 3.4F, p[0]), 0, 0, 1, 1, in);
			}

			// The bow is cut off: the end of each shoulder.
			hull(b).colour(DARK).fit(ShipsTiles.CAPITAL_TRENCH).polyFacing(java.util.List.of(new Vector3f(side * 11.0F, 6.0F, 140.0F), new Vector3f(side * 23.0F, 3.4F, 140.0F), new Vector3f(side * 23.0F, -3.4F, 140.0F),
					new Vector3f(side * 17.0F, -6.0F, 140.0F), new Vector3f(0.0F, -7.0F, 140.0F), new Vector3f(0.0F, 2.0F, 140.0F), new Vector3f(side * 11.0F, 2.0F, 140.0F)), new Vector3f(0.0F, 0.0F, 1.0F));
			b.white();

			// The bays along its edge: a dark frame, cold light behind it.
			for (int i = 0; i < 6; i++) {
				float z = -82.0F + i * 27.0F;
				float w = z < -20.0F ? 68.0F + (z + 96.0F) / 76.0F * -8.0F : 60.0F - (z + 20.0F) / 90.0F * 20.0F;
				float turn = side * (z < -20.0F ? -6.0F : -12.5F);
				b.push().translate(side * w, 0.0, z).rotateY(turn);
				box(b, DARK, ShipsTiles.CAPITAL_TRENCH, 5.0F, -1.6, -5.0, -9.0, 1.6, 5.0, 9.0);
				shine(b, COLD, ShipsTiles.STATION_GLOW, side * 1.68 - 0.04, -3.2, -7.2, side * 1.68 + 0.04, 3.2, 7.2);
				b.pop();
			}

			// Fighters on their racks below: they hang there in two rows.
			for (int i = 0; i < 9; i++) {
				float z = -88.0F + i * 17.0F;
				float w = (z < -20.0F ? 68.0F + (z + 96.0F) / 76.0F * -8.0F : 60.0F - (z + 20.0F) / 90.0F * 20.0F) * 0.78F;
				float y = -13.5F + Math.max(0.0F, z) * 0.045F;
				hull(b).colour(DARK).fit(ShipsTiles.PLATE).pipe(0.5F, 5, side * w, y + 6.0F, z, side * w, y, z);
				tie(b, side * w, y - 3.0F, z);
			}

			hull(b).colour(DARK).fit(ShipsTiles.CAPITAL_TRENCH);
			// The towers stand apart, one on each shoulder.
			b.push().translate(side * 29.0, 0.0, 0.0);
			step(b, GREY, 11.0F, 15, -114.0F, -14.0F, 17.0F, 8.0F, 8.0F, 24.0F, 9.0F);
			step(b, PALE, 9.0F, 16, -112.0F, -48.0F, 13.0F, 7.0F, 24.0F, 31.0F, 7.0F);
			b.pop();
			bridge(b, side * 29.0F, 31.0F, -88.0F, side > 0 ? 18.0F : 13.0F, side > 0 ? 17.0F : 13.0F, side > 0);

			for (int i = 0; i < 4; i++) {
				guns(b, side * (50.0F - i * 5.0F), 11.4F - i * 0.7F, -70.0F + i * 34.0F, 2.2F, side * (24.0F - i * 4.0F));
			}

			// Two broad bands of red across the shoulder.
			for (int i = 0; i < 2; i++) {
				float z = 78.0F + i * 15.0F;
				float t = (z - 70.0F) / 56.0F;
				float h = 12.0F - 4.0F * t;
				float w = 40.0F - 13.0F * t;
				hull(b).colour(RED).fit(ShipsTiles.CAPITAL);
				b.quad(new Vector3f(side * 11.4F, h + 0.15F, z), new Vector3f(side * (w - 1.0F), 4.9F - 0.5F * t, z), new Vector3f(side * (w - 2.8F), 4.8F - 0.5F * t, z + 8.0F), new Vector3f(side * 11.4F, h - 0.42F, z + 8.0F), 0, 0, 1, 1, new Vector3f(side * 0.25F, 1.0F, 0.0F));
			}

			b.white();
			lamp(b, side * 69.5F, 0.0F, -97.0F, side > 0 ? 0x5CFF86 : 0xFF4A3C, 7.0F);
			lamp(b, side * 11.0F, 8.0F, 139.0F, 0xFFFFFF, 5.0F);
			clutter(b, random, 34, side * 14.0F, side * 44.0F, -110.0F, 60.0F, 1.5F, (x, z) -> {
				double w = z < -20.0 ? 66.0 : 60.0 - (z + 20.0) / 90.0 * 20.0;
				double h = z < -20.0 ? 18.0 : 17.0 - (z + 20.0) / 90.0 * 5.0;
				double t = (Math.abs(x) - 11.0) / (w - 11.0);
				return Math.abs(Math.abs(x) - 29.0) < 18.0 && z < -12.0 ? Double.NaN : t < 0.9 ? h + (5.0 - h) * t : Double.NaN;
			});
		}

		// The flight deck: dark plates, a line of lights down its middle, marks where one lands.
		hull(b).colour(0x4C525A);
		Loft.piece(b, 11.0F, new int[] {ShipsTiles.CAPITAL_TRENCH, ShipsTiles.CAPITAL}, 21, new Vector3f(-11.0F, 2.0F, -96.0F), new Vector3f(-11.0F, 2.0F, 140.0F), new Vector3f(11.0F, 2.0F, 140.0F), new Vector3f(11.0F, 2.0F, -96.0F), new Vector3f(0.0F, 1.0F, 0.0F));

		for (int i = 0; i < 24; i++) {
			float z = -84.0F + i * 9.4F;
			shine(b, i % 6 == 5 ? 0xFFC070 : COLD, ShipsTiles.LAMP, -0.9, 2.0, z, 0.9, 2.25, z + 4.6);
		}

		for (int i = 0; i < 4; i++) {
			tie(b, i % 2 == 0 ? 5.0F : -5.0F, 5.0F, -40.0F + i * 36.0F);
		}

		// Where the deck goes in under the towers: a great gate, light in it; a bridge from one shoulder to the other.
		box(b, GREY, ShipsTiles.CAPITAL, 8.0F, -15.0, 13.0, -118.0, 15.0, 24.0, -72.0);
		shine(b, COLD, ShipsTiles.STATION_GLOW, -10.6, 2.6, -95.8, 10.6, 12.8, -95.6);
		box(b, DARK, ShipsTiles.CAPITAL_TRENCH, 6.0F, -11.2, 2.0, -119.0, 11.2, 13.2, -96.0);
		// The stern: closed, with its engines.
		hull(b).colour(DARK).fit(ShipsTiles.CAPITAL_TRENCH);

		for (int side = -1; side <= 1; side += 2) {
			b.polyFacing(java.util.List.of(new Vector3f(0.0F, 17.0F, -120.0F), new Vector3f(side * 15.0F, 17.0F, -120.0F), new Vector3f(side * 58.0F, 5.0F, -120.0F), new Vector3f(side * 58.0F, -5.0F, -120.0F),
					new Vector3f(side * 21.0F, -20.0F, -120.0F), new Vector3f(0.0F, -21.0F, -120.0F)), new Vector3f(0.0F, 0.0F, -1.0F));
			jet(b, side * 15.0F, -3.0F, -121.0F, 10.5F);
			jet(b, side * 38.0F, -1.0F, -121.0F, 7.0F);
			jet(b, side * 51.0F, 0.0F, -121.0F, 3.4F);
		}

		jet(b, 0.0F, 9.0F, -121.0F, 5.0F);
		hull(b).white();
	}

	/** A fighter as it is seen from very far: a ball and its two plates. */
	private static void tie(MeshBuilder b, float x, float y, float z) {
		hull(b).colour(GREY).fit(ShipsTiles.CAPITAL).box(x - 1.0, y - 1.0, z - 1.0, x + 1.0, y + 1.0, z + 1.0);
		b.box(x - 2.8, y - 0.25, z - 0.25, x + 2.8, y + 0.25, z + 0.25);
		b.colour(0x34383E).fit(ShipsTiles.CAPITAL_TRENCH).box(x - 3.1, y - 2.7, z - 2.2, x - 2.8, y + 2.7, z + 2.2).box(x + 2.8, y - 2.7, z - 2.2, x + 3.1, y + 2.7, z + 2.2).white();
	}
}
