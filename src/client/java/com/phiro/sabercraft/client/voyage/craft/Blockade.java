package com.phiro.sabercraft.client.voyage.craft;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.voyage.flight.SpaceSky;

/**
 * Phase 34: the fence round the planet, of our own design: posts as tall as towers that look like the
 * bollards of a harbour, with chains of light from one to the next; and what belongs to the relay behind
 * it: the forks that stand on it, the reeds that sound in its hall.
 */
public final class Blockade {
	/** Half the height of a post. */
	public static final float POST = 112.0F;
	/** How thick it is where the chains hang. */
	public static final float POST_WIDE = 11.0F;
	/** How high the chains hang on it. */
	public static final float[] CHAINS = {-62.0F, -20.0F, 22.0F, 64.0F};
	private static final int PALE = 0xA6A8A4;
	private static final int DARK = 0x565A60;
	private static final int RED = 0xA83A2E;

	private Blockade() {
	}

	static void previewPost(MeshBuilder b) {
		b.space(SpaceSky.SUN, 0.25F).scale(0.09F, 0.09F, 0.09F).translate(0.0, 120.0, 0.0);
		post(b, true);
		b.translate(60.0, 0.0, 0.0);
		winch(b, 0.0F, false, 1.0F);
	}

	static void previewReed(MeshBuilder b) {
		b.space(SpaceSky.SUN, 0.5F).scale(0.35F, 0.35F, 0.35F).translate(-10.0, 4.0, 0.0);
		reed(b, 1.0F, 0.3F, false, 1.0F, false);
		b.translate(24.0, 0.0, 0.0);
		reed(b, 0.0F, 0.0F, false, 1.0F, false);
	}

	static void previewFork(MeshBuilder b) {
		b.space(SpaceSky.SUN, 0.25F).scale(0.05F, 0.05F, 0.05F);
		fork(b, 220.0F, true);
	}

	private static MeshBuilder hull(MeshBuilder b) {
		return b.layer(Layer.SOLID).worldLight();
	}

	/** A round frame lying across, for things that stand (y is their height). */
	private static void drum(MeshBuilder b, int sides, float scale, int[] tiles, float... yr) {
		for (int i = 0; i + 3 < yr.length; i += 2) {
			for (int s = 0; s < sides; s++) {
				double a = Math.PI * 2.0 * s / sides;
				double c = Math.PI * 2.0 * (s + 1) / sides;
				Vector3f p = new Vector3f((float) Math.cos(a) * yr[i + 1], yr[i], (float) Math.sin(a) * yr[i + 1]);
				Vector3f q = new Vector3f((float) Math.cos(c) * yr[i + 1], yr[i], (float) Math.sin(c) * yr[i + 1]);
				Vector3f r = new Vector3f((float) Math.cos(c) * yr[i + 3], yr[i + 2], (float) Math.sin(c) * yr[i + 3]);
				Vector3f t = new Vector3f((float) Math.cos(a) * yr[i + 3], yr[i + 2], (float) Math.sin(a) * yr[i + 3]);
				Vector3f out = new Vector3f((float) Math.cos((a + c) / 2.0), 0.0F, (float) Math.sin((a + c) / 2.0));
				float rise = yr[i + 2] - yr[i];
				out.y = rise == 0.0F ? yr[i + 1] > yr[i + 3] ? 6.0F : -6.0F : (yr[i + 1] - yr[i + 3]) / Math.abs(rise);

				if (rise < 0.0F) {
					out.y = -out.y;
				}

				Loft.piece(b, scale, tiles, i * 7 + s % 3, p, q, r, t, out.normalize());
			}
		}
	}

	/** A post of the fence, its middle at zero; lit: red lamps on it, windows. */
	public static void post(MeshBuilder b, boolean lit) {
		int[] plates = {ShipsTiles.CAPITAL, ShipsTiles.CAPITAL, ShipsTiles.CAPITAL_TRENCH};
		// Foot, shaft, neck, the head that hangs over: a bollard.
		hull(b).colour(DARK);
		drum(b, 12, 9.0F, new int[] {ShipsTiles.CAPITAL_TRENCH}, -112.0F, 2.0F, -100.0F, 15.0F, -92.0F, 18.0F, -84.0F, 18.0F, -84.0F, 13.0F);
		b.colour(PALE);
		drum(b, 12, 9.0F, plates, -84.0F, 13.0F, -40.0F, 11.0F, 40.0F, 10.0F, 78.0F, 10.5F);
		b.colour(DARK);
		drum(b, 12, 7.0F, new int[] {ShipsTiles.CAPITAL_TRENCH}, 78.0F, 10.5F, 80.0F, 8.0F, 88.0F, 8.0F);
		b.colour(PALE);
		drum(b, 12, 8.0F, plates, 88.0F, 8.0F, 90.0F, 19.0F, 100.0F, 20.0F, 108.0F, 15.0F, 112.0F, 6.0F, 113.0F, 0.0F);

		if (lit) {
			b.layer(Layer.GLOW).fullBright().colour(0xFFD8A8);
			drum(b, 12, 9.0F, new int[] {ShipsTiles.CAPITAL_GLOW}, -40.0F, 11.04F, 40.0F, 10.04F);
			hull(b);
		}

		// Collars where the chains hang, with an eye to every side.
		for (float y : CHAINS) {
			hull(b).colour(RED);
			drum(b, 12, 6.0F, new int[] {ShipsTiles.CAPITAL}, y - 3.0F, 12.0F, y - 3.0F, 13.6F, y + 3.0F, 13.6F, y + 3.0F, 11.0F);

			for (int side = -1; side <= 1; side += 2) {
				b.colour(DARK).fit(ShipsTiles.CAPITAL_TRENCH).box(side * 15.0 - 3.0, y - 2.0, -2.6, side * 15.0 + 3.0, y + 2.0, 2.6);

				if (lit) {
					b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(0xFF4A38).box(side * 18.2 - 0.3, y - 1.2, -1.2, side * 18.2 + 0.3, y + 1.2, 1.2);
					hull(b);
				}
			}
		}

		// Anchors' flukes under it, pipes up its side, a gallery, guns on the head.
		for (int i = 0; i < 4; i++) {
			double a = Math.PI * 0.5 * i + Math.PI * 0.25;
			float c = (float) Math.cos(a);
			float s = (float) Math.sin(a);
			b.colour(DARK).fit(ShipsTiles.CAPITAL_TRENCH).pipe(2.4F, 6, c * 10.0F, -98.0F, s * 10.0F, c * 30.0F, -108.0F, s * 30.0F, c * 40.0F, -92.0F, s * 40.0F, c * 37.0F, -84.0F, s * 37.0F);
			b.colour(PALE).fit(ShipsTiles.PLATE).pipe(0.9F, 5, c * 13.2F, -82.0F, s * 13.2F, c * 11.4F, 0.0F, s * 11.4F, c * 11.0F, 78.0F, s * 11.0F);
			b.colour(DARK).fit(ShipsTiles.CAPITAL_TRENCH).box(c * 14.0 - 3.0, 101.0, s * 14.0 - 3.0, c * 14.0 + 3.0, 107.0, s * 14.0 + 3.0);
			b.fit(ShipsTiles.PLATE).pipe(0.6F, 5, c * 15.0F, 105.0F, s * 15.0F, c * 28.0F, 107.0F, s * 28.0F);

			if (lit) {
				lamp(b, c * 40.0F, -91.0F, s * 40.0F, 0xFF4A38, 5.0F);
			}
		}

		if (lit) {
			lamp(b, 0.0F, 114.5F, 0.0F, 0xFFE0B0, 9.0F);
		}

		hull(b).white();
	}

	private static void lamp(MeshBuilder b, float x, float y, float z, int colour, float r) {
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(colour).box(x - 0.6, y - 0.6, z - 0.6, x + 0.6, y + 0.6, z + 0.6);
		Loft.halo(b, x, y, z, r, Speeder.shade(colour, 0.7F));
		hull(b).white();
	}

	/** The lock of a gate: a drum with an eye, its back at -x; struck: just hit; dead: burnt out. */
	public static void lock(MeshBuilder b, boolean struck, float seconds) {
		hull(b).colour(struck ? 0xFFE8D0 : DARK).fit(ShipsTiles.CAPITAL_TRENCH).can(new Vector3f(-7.0F, 0.0F, 0.0F), new Vector3f(8.0F, 0.0F, 0.0F), 5.0F, 4.4F, 10, 3.0F, false, true);
		b.colour(struck ? 0xFFFFFF : 0xC8A070).fit(ShipsTiles.COPPER);

		for (int i = 0; i < 6; i++) {
			double a = Math.PI * i / 3.0 + seconds * 0.7;
			float y = (float) Math.cos(a) * 3.6F;
			float z = (float) Math.sin(a) * 3.6F;
			b.can(new Vector3f(-1.0F, y, z), new Vector3f(4.2F, 0.0F, 0.0F), 0.9F, 0.7F, 7, 1.0F, false, true);
		}

		float beat = 0.72F + 0.28F * (float) Math.sin(seconds * 7.0);
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(Speeder.shade(0xFF5038, beat)).sphere(new Vector3f(1.4F, 0.0F, 0.0F), 2.2F, 10, 7);
		Loft.halo(b, 2.0F, 0.0F, 0.0F, 9.0F, Speeder.shade(0xD03A28, 0.75F * beat));
		hull(b).white();
	}

	/** The winch of the harpoon, its barrel to +x: a wheel with rope on it. turning: how far (degrees). */
	public static void winch(MeshBuilder b, float turning, boolean struck, float seconds) {
		hull(b).colour(DARK).fit(ShipsTiles.CAPITAL_TRENCH).box(-9.0, -3.0, -3.0, -3.0, 3.0, 3.0).box(-3.4, -4.6, -4.6, 1.0, -3.2, 4.6).box(-3.4, 3.2, -4.6, 1.0, 4.6, 4.6);
		b.push().rotateY(turning);
		b.colour(struck ? 0xFFF0E0 : 0xB89058).fit(ShipsTiles.COPPER).can(new Vector3f(0.0F, -3.0F, 0.0F), new Vector3f(0.0F, 6.0F, 0.0F), 3.2F, 3.2F, 10, 2.0F, false, false);
		b.colour(PALE).fit(ShipsTiles.CAPITAL).can(new Vector3f(0.0F, -3.4F, 0.0F), new Vector3f(0.0F, 0.6F, 0.0F), 4.8F, 4.8F, 10, 2.0F, true, true).can(new Vector3f(0.0F, 2.8F, 0.0F), new Vector3f(0.0F, 0.6F, 0.0F), 4.8F, 4.8F, 10, 2.0F, true, true);
		b.colour(RED).fit(ShipsTiles.PLATE_PAINT);

		for (int i = 0; i < 4; i++) {
			double a = Math.PI * 0.5 * i;
			b.box(Math.cos(a) * 4.0 - 0.5, 3.4, Math.sin(a) * 4.0 - 0.5, Math.cos(a) * 4.0 + 0.5, 4.4, Math.sin(a) * 4.0 + 0.5);
		}

		b.pop();
		b.colour(DARK).fit(ShipsTiles.PLATE).pipe(0.9F, 6, 1.0F, 0.0F, 0.0F, 9.0F, 0.0F, 0.0F);
		float beat = 0.65F + 0.35F * (float) Math.sin(seconds * 11.0);
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(Speeder.shade(0xFFC050, beat)).box(-6.0, 3.1, -1.0, -4.0, 4.4, 1.0);
		Loft.halo(b, -5.0F, 4.4F, 0.0F, 6.0F, Speeder.shade(0xD08030, 0.7F * beat));
		hull(b).white();
	}

	/**
	 * A reed of the relay: it stands from the wall (at -y) into the hall and sounds. open 0..1: how far its
	 * shutters are open; swing: how far it swings now (-1..1); dead: burnt, still.
	 */
	public static void reed(MeshBuilder b, float open, float swing, boolean struck, float seconds, boolean dead) {
		b.layer(Layer.SOLID).fullBright().colour(dead ? 0x3A3C40 : 0x8C9098).fit(ShipsTiles.CAPITAL_TRENCH).can(new Vector3f(0.0F, -12.0F, 0.0F), new Vector3f(0.0F, 7.0F, 0.0F), 7.0F, 5.4F, 12, 4.0F, false, true);
		// The tongue: a long thin plate of copper, clamped at its foot.
		int parts = 6;
		Vector3f[] line = new Vector3f[parts + 1];

		for (int i = 0; i <= parts; i++) {
			float t = i / (float) parts;
			line[i] = new Vector3f(swing * 1.9F * t * t, -5.0F + 15.0F * t, 0.0F);
		}

		b.fit(ShipsTiles.COPPER).colour(dead ? 0x4A4038 : struck ? 0xFFFFFF : 0xF0C890);

		for (int i = 0; i < parts; i++) {
			float w0 = 2.0F + 0.8F * i / parts;
			float w1 = 2.0F + 0.8F * (i + 1) / parts;

			for (int face = -1; face <= 1; face += 2) {
				Vector3f o = new Vector3f(face * 0.28F, 0.0F, 0.0F);
				b.quad(new Vector3f(line[i + 1]).add(o).add(0.0F, 0.0F, -w1), new Vector3f(line[i + 1]).add(o).add(0.0F, 0.0F, w1), new Vector3f(line[i]).add(o).add(0.0F, 0.0F, w0), new Vector3f(line[i]).add(o).add(0.0F, 0.0F, -w0), 0, 0, 1, 1,
						new Vector3f(face, 0.0F, 0.0F));
				Vector3f z = new Vector3f(0.0F, 0.0F, face);
				b.quad(new Vector3f(line[i + 1]).add(0.28F, 0.0F, face * w1), new Vector3f(line[i + 1]).add(-0.28F, 0.0F, face * w1), new Vector3f(line[i]).add(-0.28F, 0.0F, face * w0), new Vector3f(line[i]).add(0.28F, 0.0F, face * w0), 0, 0, 0.2F, 1, z);
			}
		}

		if (!dead) {
			// It is seen twice where it turns round, as every string is.
			b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(EffectsTiles.STREAK);

			for (int k = -1; k <= 1; k += 2) {
				b.colour(Speeder.shade(0xFFC070, 0.35F + 0.35F * open));
				b.quad(new Vector3f(k * 2.1F, 10.0F, -2.8F), new Vector3f(k * 2.1F, 10.0F, 2.8F), new Vector3f(0.0F, -5.0F, 2.0F), new Vector3f(0.0F, -5.0F, -2.0F), 0.2F, 0.1F, 0.8F, 0.9F, new Vector3f(k, 0.0F, 0.0F));
			}

			b.twoSided(false).layer(Layer.GLOW).fit(ShipsTiles.LAMP).colour(Speeder.shade(0xFFC878, 0.45F + 0.55F * open)).can(new Vector3f(0.0F, -5.4F, 0.0F), new Vector3f(0.0F, 0.7F, 0.0F), 3.4F, 3.0F, 12, 1.0F, false, true);
			Loft.halo(b, 0.0F, 2.0F, 0.0F, 6.0F + 8.0F * open, Speeder.shade(0xC87A38, 0.25F + 0.6F * open));
		}

		// Its shutters: four staves that lie round it, and stand away from it when it breathes out.
		for (int i = 0; i < 4; i++) {
			b.push().rotateY(45.0F + 90.0F * i).translate(0.0, -5.0, 3.4).rotateX(dead ? 64.0F + i * 9.0F : open * 58.0F);
			b.layer(Layer.SOLID).fullBright().colour(dead ? 0x45484C : 0xC8C6BC).fit(ShipsTiles.STATION);
			b.quad(new Vector3f(-3.6F, 0.0F, 0.6F), new Vector3f(3.6F, 0.0F, 0.6F), new Vector3f(2.2F, 17.0F, -1.6F), new Vector3f(-2.2F, 17.0F, -1.6F), 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, 1.0F));
			b.colour(dead ? 0x34363A : 0x74787C).fit(ShipsTiles.CAPITAL_TRENCH).quad(new Vector3f(-3.6F, 0.0F, 0.0F), new Vector3f(3.6F, 0.0F, 0.0F), new Vector3f(2.2F, 17.0F, -2.2F), new Vector3f(-2.2F, 17.0F, -2.2F), 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, -1.0F));

			for (int side = -1; side <= 1; side += 2) {
				b.quad(new Vector3f(side * 3.6F, 0.0F, 0.6F), new Vector3f(side * 3.6F, 0.0F, 0.0F), new Vector3f(side * 2.2F, 17.0F, -2.2F), new Vector3f(side * 2.2F, 17.0F, -1.6F), 0, 0, 0.2F, 1, new Vector3f(side, 0.0F, 0.0F));
			}

			b.pop();
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** One of the forks that stand on the relay and take up every voice: two tines on a foot, so high. */
	public static void fork(MeshBuilder b, float high, boolean lit) {
		float low = high * 0.24F;
		hull(b).colour(0xB8B2A4).fit(ShipsTiles.CAPITAL).can(new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f(0.0F, low, 0.0F), 9.0F, 6.0F, 10, 8.0F, false, false);

		for (int side = -1; side <= 1; side += 2) {
			b.colour(0xCFC8B8).fit(ShipsTiles.STATION).pipe(4.6F, 8, 0.0F, low - 3.0F, 0.0F, side * 9.0F, low + 5.0F, 0.0F, side * 15.0F, low + 20.0F, 0.0F, side * 15.0F, high * 0.6F, 0.0F, side * 14.0F, high, 0.0F);

			for (int i = 0; i < 6; i++) {
				float y = low + 26.0F + i * (high - low - 34.0F) / 5.0F;
				b.colour(i % 2 == 0 ? RED : DARK).fit(ShipsTiles.CAPITAL_TRENCH).can(new Vector3f(side * 15.0F, y, 0.0F), new Vector3f(0.0F, 3.0F, 0.0F), 6.0F, 6.0F, 8, 4.0F, true, true);
			}

			if (lit) {
				lamp(b, side * 14.0F, high + 1.5F, 0.0F, 0xFFD8A0, 8.0F);
				hull(b);
			}
		}

		if (lit) {
			b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(EffectsTiles.STREAK).colour(0x4A3A24);
			b.quad(new Vector3f(-11.0F, high, 0.0F), new Vector3f(11.0F, high, 0.0F), new Vector3f(11.0F, low + 24.0F, 0.0F), new Vector3f(-11.0F, low + 24.0F, 0.0F), 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, 1.0F));
			b.twoSided(false);
		}

		hull(b).white();
	}
}
