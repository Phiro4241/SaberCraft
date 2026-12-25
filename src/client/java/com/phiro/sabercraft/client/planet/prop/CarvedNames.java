package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;

/**
 * Phase 34: names cut into the free board of the House of Names, stroke by stroke. Both names begin
 * with the same stroke, at the same place; which of them it becomes is decided by the second one.
 */
public final class CarvedNames {
	/** Strokes as x, y, x, y: x along the board from its middle, y from the foot of a letter (0) to its top (1). */
	private static final double[][] TAM = {{-0.25, 1.0, -0.25, 0.0}, {-0.37, 1.0, -0.13, 1.0}, {-0.11, 0.0, 0.0, 1.0}, {0.0, 1.0, 0.11, 0.0}, {-0.07, 0.36, 0.07, 0.36}, {0.17, 0.0, 0.17, 1.0},
			{0.17, 1.0, 0.27, 0.42}, {0.27, 0.42, 0.37, 1.0}, {0.37, 1.0, 0.37, 0.0}};
	private static final double[][] JORIN = {{-0.25, 1.0, -0.25, 0.0}, {-0.25, 0.0, -0.37, 0.1}, {-0.18, 0.2, -0.18, 0.8}, {-0.18, 0.8, -0.12, 1.0}, {-0.12, 1.0, -0.05, 0.8}, {-0.05, 0.8, -0.05, 0.2}, {-0.05, 0.2, -0.12, 0.0},
			{-0.12, 0.0, -0.18, 0.2}, {0.01, 0.0, 0.01, 1.0}, {0.01, 1.0, 0.11, 0.86}, {0.11, 0.86, 0.11, 0.64}, {0.11, 0.64, 0.01, 0.5}, {0.05, 0.5, 0.12, 0.0}, {0.18, 1.0, 0.18, 0.0}, {0.24, 0.0, 0.24, 1.0},
			{0.24, 1.0, 0.37, 0.0}, {0.37, 0.0, 0.37, 1.0}};
	/** The two chalk lines of the board. */
	private static final double FOOT = 0.345;
	private static final double HEIGHT = 0.25;

	private CarvedNames() {
	}

	/**
	 * The first strokes of a name on a face looking south; the last of them only as far as {@code last}
	 * (0 .. 1) says.
	 */
	public static void draw(MeshBuilder b, String name, int strokes, double last, double z) {
		double[][] all = name.equals("jorin") ? JORIN : TAM;
		int n = Math.min(strokes, all.length);
		b.layer(MeshBuilder.Layer.SOLID).worldLight().fit(InteriorAtlas.WHITE);

		for (int i = 0; i < n; i++) {
			double[] s = all[i];
			double far = i == n - 1 ? last : 1.0;
			double x1 = s[0] + (s[2] - s[0]) * far;
			double y1 = s[1] + (s[3] - s[1]) * far;

			// (The light catches the lower edge of a cut, its depth stays dark.)
			stroke(b, s[0] + 0.006, FOOT + s[1] * HEIGHT - 0.006, x1 + 0.006, FOOT + y1 * HEIGHT - 0.006, z + 0.001, 0.019, 0xFFF2D6A4);
			stroke(b, s[0], FOOT + s[1] * HEIGHT, x1, FOOT + y1 * HEIGHT, z + 0.002, 0.017, 0xFF4A2E1E);
			stroke(b, s[0], FOOT + s[1] * HEIGHT, x1, FOOT + y1 * HEIGHT, z + 0.003, 0.007, 0xFF2C1A10);
		}

		b.white();
	}

	private static void stroke(MeshBuilder b, double x0, double y0, double x1, double y1, double z, double half, int colour) {
		double dx = x1 - x0;
		double dy = y1 - y0;
		double length = Math.max(1.0E-4, Math.hypot(dx, dy));
		dx *= half / length;
		dy *= half / length;
		// (A little over its ends, so that corners close.)
		x0 -= dx * 0.8;
		y0 -= dy * 0.8;
		x1 += dx * 0.8;
		y1 += dy * 0.8;
		b.colour(colour);
		b.quad(at(x0 - dy, y0 + dx, z), at(x0 + dy, y0 - dx, z), at(x1 + dy, y1 - dx, z), at(x1 - dy, y1 + dx, z), 0.0F, 0.0F, 1.0F, 1.0F, new Vector3f(0.0F, 0.0F, 1.0F));
	}

	private static Vector3f at(double x, double y, double z) {
		return new Vector3f((float) x, (float) y, (float) z);
	}
}
