package com.phiro.sabercraft.client.voyage.craft;

import java.util.List;
import java.util.Random;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.voyage.flight.SpaceSky;

/**
 * Phase 34: large things in space that are no ships, drawn once and kept: the relay station, and what lumps of a wreck
 * are made of (for the star destroyers see {@link Destroyer}). Lit by the sun of the space sky; the pen must be
 * turned as the thing lies when it is drawn.
 */
public final class Capital {
	private static final int HULL = 0xA9B0B8;
	private static final int DARK = 0x6E757E;
	private static final int RED = 0x8E3A32;

	private Capital() {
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

	/** A large plate made of the hull's panels (the colour and the light as the pen has them). */
	public static void sheet(MeshBuilder b, Vector3f p, Vector3f q, Vector3f r, Vector3f s, Vector3f out) {
		Loft.piece(b, 6.0F, new int[] {ShipsTiles.CAPITAL, ShipsTiles.CAPITAL_TRENCH}, 3, p, q, r, s, out);
	}

	/** The same with tiles of that size. */
	public static void sheet(MeshBuilder b, float scale, Vector3f p, Vector3f q, Vector3f r, Vector3f s, Vector3f out) {
		Loft.piece(b, scale, new int[] {ShipsTiles.CAPITAL, ShipsTiles.CAPITAL, ShipsTiles.CAPITAL_TRENCH}, 5, p, q, r, s, out);
	}

	private static void lamp(MeshBuilder b, float x, float y, float z, int colour, float r) {
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(colour).box(x - 0.3, y - 0.3, z - 0.3, x + 0.3, y + 0.3, z + 0.3);
		Loft.halo(b, x, y, z, r, Speeder.shade(colour, 0.7F));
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
