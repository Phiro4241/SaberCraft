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
		reed(b, 1.0F, 0.3F, 0.0F, 1.0F, 0.6F, false);
		b.translate(24.0, 0.0, 0.0);
		reed(b, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, false);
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
	 * A transmitter plate of the relay: it stands on a foot bolted to the wall (at -y) and reaches into the hall. A thick
	 * copper plate in a steel frame, with lamps down its edges, inside four armoured shutters on hinges.
	 *
	 * @param open   0..1: how far its shutters are open
	 * @param swing  how far the plate swings now (-1..1)
	 * @param struck 1..0: it was hit just now
	 * @param health 1..0: so many of its lamps still burn
	 * @param dead   burnt and broken off, its shutters hang
	 */
	public static void reed(MeshBuilder b, float open, float swing, float struck, float seconds, float health, boolean dead) {
		int steel = dead ? 0x3C3E42 : 0x8C9098;
		int copper = dead ? 0x4A3C32 : Speeder.shade(0xFFDCA8, 0.86F + 0.14F * struck);
		b.layer(Layer.SOLID).fullBright();
		// The foot: a block on the wall, fins that carry it, bolts, a collar round the plate.
		b.colour(dead ? 0x34363A : 0x6E7278).fit(ShipsTiles.CAPITAL_TRENCH).can(new Vector3f(0.0F, -14.0F, 0.0F), new Vector3f(0.0F, 4.0F, 0.0F), 10.0F, 9.2F, 12, 5.0F, false, true);
		b.colour(steel).fit(ShipsTiles.PLATE).can(new Vector3f(0.0F, -10.0F, 0.0F), new Vector3f(0.0F, 4.0F, 0.0F), 7.4F, 6.4F, 12, 4.0F, false, true);
		b.colour(dead ? 0x3A342C : 0xC89A3C).fit(ShipsTiles.STRIPES).can(new Vector3f(0.0F, -6.0F, 0.0F), new Vector3f(0.0F, 0.9F, 0.0F), 7.0F, 7.0F, 12, 3.0F, true, true);

		for (int i = 0; i < 8; i++) {
			b.push().rotateY(45.0F * i);

			if (i % 2 == 0) {
				b.colour(steel).tile(ShipsTiles.PLATE, 8.0F).box(-0.6, -14.0, 5.6, 0.6, -6.6, 8.6);
				b.colour(dead ? 0x2E3034 : 0x4A4E54).fit(ShipsTiles.PLATE).pipe(0.55F, 6, 3.4F, -10.4F, 6.4F, 5.2F, -11.0F, 9.6F, 5.8F, -14.0F, 11.4F);
			} else {
				b.colour(dead ? 0x44464A : 0xB8BABE).fit(ShipsTiles.PLATE).box(-0.7, -10.2, 7.8, 0.7, -9.3, 9.2);
			}

			b.pop();
		}

		// The plate: thick copper, bars across it, a steel frame round it.
		int parts = dead ? 3 : 6;
		Vector3f[] line = new Vector3f[7];

		for (int i = 0; i <= 6; i++) {
			float t = i / 6.0F;
			line[i] = new Vector3f(dead ? 3.4F * t * t : swing * 1.6F * t * t, -5.4F + 15.4F * t, 0.0F);
		}

		for (int i = 0; i < parts; i++) {
			float w = 2.5F;
			// (Where it broke off: slanting.)
			Vector3f up0 = new Vector3f(line[i + 1]);
			Vector3f up1 = new Vector3f(line[i + 1]);

			if (dead && i == parts - 1) {
				up0.add(0.5F, 1.8F, 0.0F);
				up1.add(-0.4F, -1.4F, 0.0F);
			}

			slab(b.colour(i % 2 == 0 ? copper : Speeder.shade(copper, 0.9F)), ShipsTiles.COPPER, line[i], line[i], up0, up1, w, 0.5F);
			// Its frame.
			b.colour(dead ? 0x34363A : Speeder.shade(0xD8DADE, 0.8F + 0.2F * struck)).fit(ShipsTiles.PLATE);

			for (int side = -1; side <= 1; side += 2) {
				Vector3f p = new Vector3f(line[i]).add(0.0F, 0.0F, side * w);
				Vector3f q = new Vector3f(side < 0 ? up0 : up1).add(0.0F, 0.0F, side * w);
				b.pipe(0.72F, 4, p.x, p.y, p.z, q.x, q.y, q.z);
			}

			if (i > 0) {
				b.pipe(0.62F, 4, line[i].x, line[i].y, -w - 0.4F, line[i].x, line[i].y, w + 0.4F);
			}
		}

		if (!dead) {
			b.pipe(0.8F, 4, line[6].x, line[6].y, -3.2F, line[6].x, line[6].y, 3.2F);
			// Down each edge its lamps: as many burn as it still has strength for.
			int lit = Math.max(1, (int) Math.ceil(health * 5.0F));
			int colour = health > 0.67F ? 0xFFB648 : health > 0.34F ? 0xFF8030 : 0xFF4028;
			boolean on = health > 0.34F || seconds * 5.0F % 2.0F < 1.2F;

			for (int i = 0; i < 5; i++) {
				Vector3f m = new Vector3f(line[i]).lerp(line[i + 1], 0.75F);
				boolean burns = i < lit && on;

				for (int side = -1; side <= 1; side += 2) {
					for (int face = -1; face <= 1; face += 2) {
						b.layer(burns ? Layer.GLOW : Layer.SOLID).fullBright().fit(ShipsTiles.LAMP).colour(burns ? Speeder.shade(colour, 0.5F + 0.5F * open) : 0x2A2622);
						b.box(m.x + face * 0.55F - 0.25F, m.y - 0.75F, side * 1.65F - 0.4F, m.x + face * 0.55F + 0.25F, m.y + 0.75F, side * 1.65F + 0.4F);
					}
				}
			}

			// It is seen twice where it turns round, as every string is.
			b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(EffectsTiles.STREAK);

			for (int k = -1; k <= 1; k += 2) {
				b.colour(Speeder.shade(colour, 0.30F + 0.40F * open));
				b.quad(new Vector3f(k * 1.9F, 10.0F, -2.8F), new Vector3f(k * 1.9F, 10.0F, 2.8F), new Vector3f(0.0F, -5.0F, 2.0F), new Vector3f(0.0F, -5.0F, -2.0F), 0.2F, 0.1F, 0.8F, 0.9F, new Vector3f(k, 0.0F, 0.0F));
			}

			b.twoSided(false).layer(Layer.GLOW).fit(ShipsTiles.LAMP).colour(Speeder.shade(colour, 0.45F + 0.55F * open)).can(new Vector3f(0.0F, -5.1F, 0.0F), new Vector3f(0.0F, 0.6F, 0.0F), 3.6F, 3.2F, 12, 1.0F, false, true);
			Loft.halo(b, 0.0F, 3.0F, 0.0F, 5.0F + 11.0F * open, Speeder.shade(colour, 0.18F + 0.62F * open));

			if (struck > 0.0F) {
				Loft.halo(b, 0.0F, 4.0F, 0.0F, 17.0F, Speeder.shade(0xFFFFFF, 0.85F * struck));
			}
		} else {
			// (Embers in the break.)
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(Speeder.shade(0xFF5020, 0.45F + 0.25F * (float) Math.sin(seconds * 3.0F)));
			b.box(line[3].x - 0.5F, line[3].y - 0.3F, -1.6F, line[3].x + 0.4F, line[3].y + 0.2F, 0.4F);
		}

		// Its shutters: together they shut to a tower with a lid, and stand away from it when it breathes out.
		for (int i = 0; i < 4; i++) {
			if (dead && i == 2) {
				// (That one has been torn off.)
				continue;
			}

			b.push().rotateY(45.0F + 90.0F * i).translate(0.0, -5.4, 4.6).rotateX(dead ? 72.0F + i * 14.0F : open * 60.0F);
			shutter(b, dead, dead ? 0.0F : open);
			b.pop();
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** A slab between two heights: its middle below and above (left and right edge may differ there), half as wide (z) and half as thick (x). */
	private static void slab(MeshBuilder b, int tile, Vector3f low0, Vector3f low1, Vector3f up0, Vector3f up1, float wide, float thick) {
		b.fit(tile);

		for (int face = -1; face <= 1; face += 2) {
			b.quad(new Vector3f(up0).add(face * thick, 0.0F, -wide), new Vector3f(up1).add(face * thick, 0.0F, wide), new Vector3f(low1).add(face * thick, 0.0F, wide), new Vector3f(low0).add(face * thick, 0.0F, -wide), 0, 0, 1, 1, new Vector3f(face, 0.0F, 0.0F));
			Vector3f u = face < 0 ? up0 : up1;
			Vector3f l = face < 0 ? low0 : low1;
			b.quad(new Vector3f(u).add(thick, 0.0F, face * wide), new Vector3f(u).add(-thick, 0.0F, face * wide), new Vector3f(l).add(-thick, 0.0F, face * wide), new Vector3f(l).add(thick, 0.0F, face * wide), 0, 0, 0.2F, 1, new Vector3f(0.0F, 0.0F, face));
		}

		b.quad(new Vector3f(up0).add(-thick, 0.0F, -wide), new Vector3f(up0).add(thick, 0.0F, -wide), new Vector3f(up1).add(thick, 0.0F, wide), new Vector3f(up1).add(-thick, 0.0F, wide), 0, 0, 0.2F, 1, new Vector3f(0.0F, 1.0F, 0.0F));
	}

	/** One shutter: it stands on its hinge at the origin, its outer side towards +z, and gets narrower upwards. */
	private static void shutter(MeshBuilder b, boolean dead, float open) {
		float high = 17.6F;
		// (Half as wide below and above; how far out its faces lie there.)
		float w0 = 4.6F;
		float w1 = 2.9F;
		float lean = -1.7F;
		float thick = 0.9F;
		int pale = dead ? 0x4A4A4A : 0xD2CDC0;
		int inner = dead ? 0x2C2E32 : 0x5C6066;
		b.layer(Layer.SOLID).fullBright();
		Vector3f[] out = {new Vector3f(-w0, 0.0F, 0.0F), new Vector3f(w0, 0.0F, 0.0F), new Vector3f(w1, high, lean), new Vector3f(-w1, high, lean)};
		Vector3f[] in = {new Vector3f(-w0 + thick, 0.0F, -thick), new Vector3f(w0 - thick, 0.0F, -thick), new Vector3f(w1 - thick, high, lean - thick), new Vector3f(-w1 + thick, high, lean - thick)};
		b.colour(pale).fit(ShipsTiles.STATION).quad(out[3], out[2], out[1], out[0], 0, 0, 1, 1, new Vector3f(0.0F, 0.1F, 1.0F));
		b.colour(inner).fit(ShipsTiles.INNER).quad(in[2], in[3], in[0], in[1], 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, -1.0F));
		b.colour(dead ? 0x3A3C40 : 0x9A9CA0).fit(ShipsTiles.PLATE);

		for (int e = 0; e < 4; e++) {
			int n = (e + 1) % 4;
			Vector3f m = new Vector3f(out[e]).add(out[n]).mul(0.5F).sub(0.0F, high * 0.5F, 0.0F);
			b.polyFacing(java.util.List.of(out[e], out[n], in[n], in[e]), m);
		}

		// Ribs on its back, a red band, the hinge it turns on.
		for (int side = -1; side <= 1; side += 2) {
			b.colour(dead ? 0x3A3C40 : 0x8A8E94).fit(ShipsTiles.PLATE).pipe(0.5F, 4, side * w0 * 0.55F, 0.4F, 0.2F, side * w1 * 0.55F, high - 0.6F, lean + 0.2F);
		}

		for (int k = 0; k < 2; k++) {
			float y = 4.6F + k * 7.6F;
			float t = y / high;
			float w = w0 + (w1 - w0) * t;
			b.colour(dead ? 0x3E2A26 : RED).fit(ShipsTiles.PLATE).box(-w + 0.15F, y, lean * t - 0.2F, w - 0.15F, y + 1.3F, lean * t + 0.35F);
		}

		b.colour(dead ? 0x34363A : 0x70747A).fit(ShipsTiles.PLATE).pipe(0.85F, 8, -w0 * 0.8F, 0.0F, -0.3F, w0 * 0.8F, 0.0F, -0.3F);
		// The lid: a quarter of it on each of them.
		b.colour(dead ? 0x3A3A3A : 0xB4B0A4).fit(ShipsTiles.PLATE).twoSided(true);
		b.polyFacing(java.util.List.of(new Vector3f(-w1, high, lean), new Vector3f(w1, high, lean), new Vector3f(0.0F, high + 0.7F, lean - w1)), new Vector3f(0.0F, 1.0F, 0.0F)).twoSided(false);

		if (!dead) {
			// (One sees from afar which of them still sends: a slit of light down its back.)
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(Speeder.shade(0xFFB648, 0.35F + 0.65F * open)).box(-0.35F, 2.0F, lean * 0.45F - 0.4F, 0.35F, high - 2.4F, 0.12F, MeshBuilder.SOUTH);
		}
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
