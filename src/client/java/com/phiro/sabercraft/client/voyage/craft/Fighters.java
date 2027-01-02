package com.phiro.sabercraft.client.voyage.craft;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;

/**
 * Phase 34: the small ships of war, a few blocks long, noses to +z. Zero is the ground under a ship that
 * stands (X-wing on its legs) or the middle of one that only flies (TIE).
 */
public final class Fighters {
	private static final int WHITE = InteriorAtlas.WHITE;
	/** X-wing: its middle over the ground. */
	public static final float XWING_HIGH = 2.0F;

	private Fighters() {
	}

	static void preview(MeshBuilder b) {
		xwing(b, 0xB8402E, 1.0F, 0.0F, 0.7F, 2, 1.0F, true);
	}

	static void previewLanded(MeshBuilder b) {
		xwing(b, 0x3F7F8C, 0.0F, 1.0F, 0.0F, 2, 1.0F, true);
	}

	static void previewTie(MeshBuilder b) {
		b.translate(0.0, 3.5, 0.0);
		Ties.fighter(b, 0, 0.8F, 2, 1.0F);
		b.translate(9.0, 0.0, 0.0);
		Ties.fighter(b, 1, 0.8F, 2, 1.0F);
	}

	private static float[] oval(float z, float y, float rx, float ry) {
		return new float[] {z, 0.0F, y + ry, rx * 0.62F, y + ry * 0.92F, rx, y + ry * 0.35F, rx, y - ry * 0.45F, rx * 0.55F, y - ry * 0.95F, 0.0F, y - ry};
	}

	private static float[] hull(float z, float y, float rx, float ry) {
		float[] o = oval(z, y, rx, ry);
		return Loft.half(z, java.util.Arrays.copyOfRange(o, 1, o.length));
	}

	/**
	 * An X-wing: colour of its stripes, open 0..1 its wings, legs 0..1 out, power 0..1, crew: whether its
	 * pilot and droid sit in it.
	 */
	public static void xwing(MeshBuilder b, int stripes, float open, float legs, float power, int detail, float seconds, boolean crew) {
		b.push().translate(0.0, XWING_HIGH, 0.0);
		b.layer(Layer.SOLID).worldLight().white();
		int[] hull = {ShipsTiles.FIGHTER};
		float[][] body = {hull(-3.9F, 0.05F, 0.62F, 0.62F), hull(-2.6F, 0.08F, 0.80F, 0.72F), hull(-0.6F, 0.10F, 0.76F, 0.70F), hull(1.2F, 0.02F, 0.64F, 0.55F), hull(4.4F, -0.10F, 0.40F, 0.34F),
				hull(6.9F, -0.18F, 0.25F, 0.21F), hull(7.35F, -0.20F, 0.12F, 0.11F)};
		Loft.skin(b, 1.2F, hull, 3, body);
		b.fit(ShipsTiles.FIGHTER_DARK);
		Loft.cap(b, ShipsTiles.FIGHTER_DARK, body[0], false);
		b.fit(ShipsTiles.FIGHTER).polyFacing(points(body[6]), new Vector3f(0.0F, 0.0F, 1.0F));

		// Stripes over the nose.
		b.colour(stripes);
		Loft.skin(b, 1.6F, new int[] {ShipsTiles.PLATE_PAINT}, 5, 0, 1, true, Loft.moved(new float[][] {hull(1.9F, -0.01F, 0.61F, 0.515F), hull(4.2F, -0.095F, 0.425F, 0.357F)}, 1.0F, 0.0F, 0.02F, 0.0F));
		Loft.skin(b, 1.6F, new int[] {ShipsTiles.PLATE_PAINT}, 5, 9, 10, true, Loft.moved(new float[][] {hull(1.9F, -0.01F, 0.61F, 0.515F), hull(4.2F, -0.095F, 0.425F, 0.357F)}, 1.0F, 0.0F, 0.02F, 0.0F));
		b.white();

		// The canopy, the pilot in it, the droid behind.
		if (crew && detail > 0) {
			b.fit(WHITE).colour(0xD9782E).box(-0.2, 0.42, -0.62, 0.2, 0.86, -0.28);
			b.colour(0xE8E4DA).box(-0.16, 0.86, -0.60, 0.16, 1.14, -0.26).colour(stripes).box(-0.165, 1.02, -0.605, 0.165, 1.10, -0.255);
			b.colour(0x181C20).box(-0.12, 0.90, -0.27, 0.12, 1.01, -0.245).white();
		}

		float[][] glass = {Loft.half(-0.95F, 0.0F, 0.86F, 0.30F, 0.82F, 0.46F, 0.60F), Loft.half(-0.70F, 0.0F, 1.22F, 0.24F, 1.15F, 0.47F, 0.62F), Loft.half(0.15F, 0.0F, 1.16F, 0.22F, 1.08F, 0.44F, 0.55F),
				Loft.half(1.15F, 0.0F, 0.58F, 0.12F, 0.56F, 0.26F, 0.46F)};

		// (Detail 3: seen by the one who sits in it, who sees no glass.)
		if (detail < 3) {
			b.layer(Layer.GLASS).colourAlpha(0x70283848).twoSided(true);
			Loft.skin(b, 1.0F, new int[] {WHITE}, 3, 0, 4, false, glass);
			b.twoSided(false).layer(Layer.SOLID).worldLight().white();
		}

		if (detail > 0) {
			b.fit(ShipsTiles.FIGHTER_DARK);

			for (int side = -1; side <= 1; side += 2) {
				b.pipe(0.028F, 4, side * 0.30F, 0.83F, -0.95F, side * 0.24F, 1.17F, -0.70F, side * 0.22F, 1.10F, 0.15F, side * 0.12F, 0.58F, 1.15F);
				b.pipe(0.024F, 4, 0.0F, 1.24F, -0.70F, side * 0.24F, 1.17F, -0.70F, side * 0.47F, 0.64F, -0.70F);
				b.pipe(0.024F, 4, 0.0F, 1.18F, 0.15F, side * 0.22F, 1.10F, 0.15F, side * 0.44F, 0.57F, 0.15F);
			}

			if (crew) {
				b.fit(ShipsTiles.FIGHTER).dome(new Vector3f(0.0F, 0.80F, -1.55F), 0.27F, 10, 4, 0.0F, 90.0F * net.minecraft.util.Mth.DEG_TO_RAD);
				b.colour(stripes).can(new Vector3f(0.0F, 0.72F, -1.55F), new Vector3f(0.0F, 0.10F, 0.0F), 0.275F, 0.275F, 10, 2.0F, false, false).white();
				b.layer(Layer.GLOW).fullBright().fit(WHITE).colour(0x68C0FF).box(-0.05, 0.90, -1.315, 0.05, 0.97, -1.29);
				b.layer(Layer.SOLID).worldLight().white();
			}

			// Machinery along the back.
			b.fit(ShipsTiles.FIGHTER_DARK).box(-0.30, 0.70, -3.7, 0.30, 0.88, -2.1).box(-0.16, 0.84, -3.3, 0.16, 0.98, -2.5);
		}

		// Wings: four, crossed by the angle when open; each with an engine and a cannon.
		for (int side = -1; side <= 1; side += 2) {
			for (int up = -1; up <= 1; up += 2) {
				wing(b, side, up, stripes, open, power, detail, seconds);
			}
		}

		if (legs > 0.02F) {
			b.fit(ShipsTiles.FIGHTER_DARK);
			float foot = -XWING_HIGH + (1.0F - legs) * 1.3F;

			for (float[] l : new float[][] {{0.0F, 4.6F}, {-0.95F, -2.4F}, {0.95F, -2.4F}}) {
				b.pipe(0.07F, 6, l[0] * 0.8F, -0.3F, l[1], l[0], foot + 0.12F, l[1]).box(l[0] - 0.24, foot, l[1] - 0.34, l[0] + 0.24, foot + 0.10, l[1] + 0.34);
			}
		}

		b.pop();
	}

	private static java.util.List<Vector3f> points(float[] frame) {
		java.util.List<Vector3f> list = new java.util.ArrayList<>();

		for (int i = 1; i + 1 < frame.length; i += 2) {
			list.add(new Vector3f(frame[i], frame[i + 1], frame[0]));
		}

		return list;
	}

	private static void wing(MeshBuilder b, int side, int up, int stripes, float open, float power, int detail, float seconds) {
		b.push().translate(side * 0.55, 0.05, 0.0).rotateZ(side * up * (0.6F + 12.4F * open));
		float y0 = up > 0 ? 0.02F : -0.10F;
		float y1 = up > 0 ? 0.10F : -0.02F;
		float s = side;
		// Plate: root to tip.
		float[] plate = {s * 0.0F, -3.35F, s * 0.0F, -0.70F, s * 5.6F, -1.35F, s * 5.6F, -3.05F};
		b.fit(ShipsTiles.FIGHTER_DARK).prism(plate, y0, y1, false, false);

		for (int i = 0; i < 4; i++) {
			float t0 = i / 4.0F;
			float t1 = (i + 1) / 4.0F;

			for (int face = 0; face < 2; face++) {
				float y = face == 0 ? y1 : y0;
				boolean painted = i == 3 || i == 1;
				b.fit(ShipsTiles.FIGHTER);
				b.quad(at(s, t0, 0.0F, y), at(s, t1, 0.0F, y), at(s, t1, 1.0F, y), at(s, t0, 1.0F, y), 0, 0, 1, 1, new Vector3f(0.0F, face == 0 ? 1.0F : -1.0F, 0.0F));

				if (painted) {
					float h = face == 0 ? 0.004F : -0.004F;
					b.fit(ShipsTiles.PLATE_PAINT).colour(stripes);
					b.quad(at(s, t0 + 0.05F, 0.0F, y + h), at(s, t0 + 0.13F, 0.0F, y + h), at(s, t0 + 0.13F, 1.0F, y + h), at(s, t0 + 0.05F, 1.0F, y + h), 0, 0, 0.4F, 1, new Vector3f(0.0F, face == 0 ? 1.0F : -1.0F, 0.0F));
					b.white();
				}
			}
		}

		// Engine on the wing's root.
		float ey = up * 0.42F;
		int sides = detail > 1 ? 12 : 7;
		b.fit(ShipsTiles.FIGHTER).can(new Vector3f(s * 1.02F, ey, -2.6F), new Vector3f(0.0F, 0.0F, 1.7F), 0.40F, 0.44F, sides, 3.0F, false, false);
		b.fit(ShipsTiles.INTAKE).can(new Vector3f(s * 1.02F, ey, -0.92F), new Vector3f(0.0F, 0.0F, 0.06F), 0.46F, 0.46F, sides, 1.0F, false, true);
		b.fit(ShipsTiles.FIGHTER_DARK).can(new Vector3f(s * 1.02F, ey, -4.3F), new Vector3f(0.0F, 0.0F, 1.7F), 0.25F, 0.36F, sides, 3.0F, false, false);
		float flicker = 0.92F + 0.08F * (float) Math.sin(seconds * 37.0 + side * 2.0 + up);
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(Speeder.shade(0xFFB0A0, 0.12F + 0.88F * power * flicker));
		Loft.disc(b, s * 1.02F, ey, -4.28F, 0.235F, false);

		if (power > 0.05F) {
			b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(EffectsTiles.STREAK).colour(Speeder.shade(0xFF6A50, 0.9F * power * flicker));
			float l = 0.6F + 1.9F * power;
			b.quad(new Vector3f(s * 1.02F - 0.24F, ey, -4.28F), new Vector3f(s * 1.02F + 0.24F, ey, -4.28F), new Vector3f(s * 1.02F + 0.24F, ey, -4.28F - l), new Vector3f(s * 1.02F - 0.24F, ey, -4.28F - l), 0, 0, 1, 1,
					new Vector3f(0.0F, 1.0F, 0.0F));
			b.quad(new Vector3f(s * 1.02F, ey + 0.24F, -4.28F), new Vector3f(s * 1.02F, ey - 0.24F, -4.28F), new Vector3f(s * 1.02F, ey - 0.24F, -4.28F - l), new Vector3f(s * 1.02F, ey + 0.24F, -4.28F - l), 0, 0, 1, 1,
					new Vector3f(1.0F, 0.0F, 0.0F));
			b.twoSided(false);
		}

		b.layer(Layer.SOLID).worldLight().white();
		// Cannon at the tip.
		b.fit(ShipsTiles.FIGHTER_DARK).pipe(0.13F, detail > 1 ? 7 : 4, s * 5.62F, up * 0.04F, -3.1F, s * 5.62F, up * 0.04F, -0.4F);
		b.fit(ShipsTiles.PLATE).pipe(0.055F, detail > 1 ? 6 : 3, s * 5.62F, up * 0.04F, -0.4F, s * 5.62F, up * 0.04F, 3.2F);

		if (detail > 0) {
			b.fit(ShipsTiles.FIGHTER_DARK).pipe(0.10F, 5, s * 5.62F, up * 0.04F, 2.3F, s * 5.62F, up * 0.04F, 2.7F);
		}

		b.pop();
	}

	private static Vector3f at(float s, float t, float v, float y) {
		float back = -3.35F + 0.30F * t;
		float front = -0.70F - 0.65F * t;
		return new Vector3f(s * 5.6F * t, y, front + (back - front) * v);
	}
}
