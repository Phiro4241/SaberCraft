package com.phiro.sabercraft.client.voyage.ui;

import java.util.concurrent.atomic.AtomicBoolean;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.Terrain;

/**
 * Phase 34: the coast as the chart draws it, painted once from the land itself: soft shade and
 * height lines, the old shore with the lines of a sea that is no longer there, roads, roofs, salt,
 * the glow in the deep. Worked out in the background when the chapter begins.
 */
public final class ChartLand {
	/** How far the picture goes beyond the map, and how many of its points stand for a block. */
	public static final int BEYOND = 64;
	public static final int WIDE = Osmara.SIZE + BEYOND * 2;
	private static final int FINE = 2;
	private static final int SIDE = WIDE * FINE;
	/** The land is asked for every so many blocks. */
	private static final int STEP = 2;
	private static final int GRID = WIDE / STEP + 1;
	private static final int FIELDS = 11;
	/** The rough heights the fog is laid over. */
	public static final int ROUGH = 224;

	private static volatile @Nullable ChartLand done;
	private static final AtomicBoolean BEGUN = new AtomicBoolean();

	public final Ink.Picture picture = new Ink.Picture("chart_land", SIDE, SIDE);
	public final float[] rough = new float[ROUGH * ROUGH];

	private ChartLand() {
	}

	/** The painted chart, or null while it is being painted (then it begins, if nobody asked before). */
	public static @Nullable ChartLand get() {
		if (done == null && BEGUN.compareAndSet(false, true)) {
			Thread thread = new Thread(() -> {
				try {
					now();
				} catch (RuntimeException error) {
					SaberCraft.LOGGER.error("The chart could not be drawn", error);
				}
			}, "SaberCraft chart");
			thread.setDaemon(true);
			thread.setPriority(Thread.MIN_PRIORITY);
			thread.start();
		}

		return done;
	}

	/** Paints it at once (the preview tool, or the thread of its own). */
	static ChartLand now() {
		ChartLand land = done;

		if (land == null) {
			long start = System.nanoTime();
			land = new ChartLand();
			land.paint();
			done = land;
			SaberCraft.LOGGER.info("The chart is drawn ({} ms)", (System.nanoTime() - start) / 1000000L);
		}

		return land;
	}

	private void paint() {
		short[] roofs = OsmaraMap.get().roofs();
		float[][] fields = new float[FIELDS][GRID * GRID];
		this.ask(fields);
		// The heights first (their slopes are needed for the light).
		float[] height = new float[SIDE * SIDE];
		float[] shore = new float[SIDE * SIDE];
		float[][] rows = new float[FIELDS][GRID];
		float[] at = new float[FIELDS];
		int[] points = this.picture.points;

		for (int pz = 0; pz < SIDE; pz++) {
			row(fields, rows, (pz + 0.5F) / FINE / STEP);

			for (int px = 0; px < SIDE; px++) {
				int i = px + pz * SIDE;
				across(rows, at, (px + 0.5F) / FINE / STEP);
				float edge = Math.max(Math.max(at[2], at[3]), at[4]);
				float ground = at[4] > Math.max(at[2], at[3]) && at[4] > 0.0F ? at[5] : edge > 0.0F ? at[0] : at[1];

				if (edge <= 0.0F && at[6] < 1.0F) {
					ground = Math.min(ground, at[7] + (ground - at[7]) * sq(sq(at[6])));
				}

				height[i] = ground;
				shore[i] = edge;
			}
		}

		for (int pz = 0; pz < SIDE; pz++) {
			row(fields, rows, (pz + 0.5F) / FINE / STEP);

			for (int px = 0; px < SIDE; px++) {
				across(rows, at, (px + 0.5F) / FINE / STEP);
				points[px + pz * SIDE] = this.point(px, pz, height, shore, at, roofs);
			}
		}

		for (int z = 0; z < ROUGH; z++) {
			for (int x = 0; x < ROUGH; x++) {
				int px = (int) ((x + 0.5F) / ROUGH * SIDE);
				int pz = (int) ((z + 0.5F) / ROUGH * SIDE);
				this.rough[x + z * ROUGH] = height[px + pz * SIDE];
			}
		}

		this.picture.changed();
	}

	/** Asks the land, on two threads. */
	private void ask(float[][] f) {
		Thread other = new Thread(() -> ask(f, 1), "SaberCraft chart 2");
		other.setDaemon(true);
		other.setPriority(Thread.MIN_PRIORITY);
		other.start();
		ask(f, 0);

		try {
			other.join();
		} catch (InterruptedException stopped) {
			Thread.currentThread().interrupt();
		}
	}

	private static void ask(float[][] f, int odd) {
		Terrain terrain = new Terrain();
		Terrain.Column c = new Terrain.Column();

		for (int gz = odd; gz < GRID; gz += 2) {
			for (int gx = 0; gx < GRID; gx++) {
				int i = gx + gz * GRID;
				terrain.column(gx * STEP - BEYOND, gz * STEP - BEYOND, c);
				f[0][i] = (float) c.top;
				f[1][i] = (float) c.floor;
				f[2][i] = (float) c.shelf;
				f[3][i] = (float) c.ridge;
				f[4][i] = (float) Math.max(-14.0, c.stack);
				f[5][i] = (float) c.stackTop;
				f[6][i] = (float) Math.min(4.0, c.trench);
				f[7][i] = (float) c.trenchBottom;
				f[8][i] = (float) c.salt;
				f[9][i] = (float) c.bone;
				f[10][i] = (float) c.deep;
			}
		}
	}

	// --- Between the points asked for (soft curves, so that the lines are not made of corners) --------------------------

	private static void row(float[][] f, float[][] rows, float z) {
		int k = Math.clamp((int) z, 1, GRID - 3);
		float t = z - k;

		for (int n = 0; n < FIELDS; n++) {
			float[] from = f[n];
			float[] to = rows[n];

			for (int x = 0; x < GRID; x++) {
				int i = x + k * GRID;
				to[x] = curve(from[i - GRID], from[i], from[i + GRID], from[i + GRID * 2], t);
			}
		}
	}

	private static void across(float[][] rows, float[] out, float x) {
		int k = Math.clamp((int) x, 1, GRID - 3);
		float t = x - k;

		for (int n = 0; n < FIELDS; n++) {
			float[] row = rows[n];
			out[n] = curve(row[k - 1], row[k], row[k + 1], row[k + 2], t);
		}
	}

	private static float curve(float a, float b, float c, float d, float t) {
		// (A spline that does not go through its points but never shakes.)
		float s = 1.0F - t;
		return (s * s * s * a + (3.0F * t * t * t - 6.0F * t * t + 4.0F) * b + (3.0F * s * s * s - 6.0F * s * s + 4.0F) * c + t * t * t * d) / 6.0F;
	}

	private static float sq(float v) {
		return v * v;
	}

	private static float smooth(float a, float b, float v) {
		float t = Math.clamp((v - a) / (b - a), 0.0F, 1.0F);
		return t * t * (3.0F - 2.0F * t);
	}

	// --- A point of the picture ----------------------------------------------------------------------------------------------

	private int point(int px, int pz, float[] height, float[] shore, float[] at, short[] roofs) {
		int i = px + pz * SIDE;
		float h = height[i];
		float edge = shore[i];
		int left = px > 0 ? i - 1 : i;
		int up = pz > 0 ? i - SIDE : i;
		int right = px < SIDE - 1 ? i + 1 : i;
		int down = pz < SIDE - 1 ? i + SIDE : i;
		float dx = (height[right] - height[left]) * 0.5F;
		float dz = (height[down] - height[up]) * 0.5F;
		boolean land = edge > 0.0F;
		boolean stack = land && at[4] >= Math.max(at[2], at[3]);

		// The ground: pale glass where people live, darker the deeper it lies.
		int tone;
		float cover;

		if (land) {
			float t = smooth(80.0F, 160.0F, h);
			tone = Ink.mix(0x265C5B, 0xA9CDBF, t);
			cover = 0.62F + 0.16F * t;
		} else {
			float t = smooth(24.0F, 68.0F, h);
			tone = Ink.mix(0x05222B, 0x1A525A, t);
			cover = 0.50F + 0.14F * t;
		}

		// Light from the north west.
		float slope = (float) Math.sqrt(dx * dx + dz * dz);
		float light = Math.clamp((dx + dz) * (land ? 0.95F : 0.70F), -0.8F, 0.8F);
		float r = tone >> 16 & 255;
		float g = tone >> 8 & 255;
		float b = tone & 255;

		if (light < 0.0F) {
			// (Slopes that look away from it.)
			r *= 1.0F + light * 0.85F;
			g *= 1.0F + light * 0.72F;
			b *= 1.0F + light * 0.62F;
			cover = Math.min(0.94F, cover - light * 0.30F);
		} else {
			r += (220.0F - r) * light * 0.42F;
			g += (240.0F - g) * light * 0.42F;
			b += (228.0F - b) * light * 0.42F;
		}

		int c = pack(cover, r, g, b);

		// Salt lies white, bones lie in rows of points.
		if (!land) {
			float salt = Math.clamp(at[8], 0.0F, 1.0F);

			if (salt > 0.02F) {
				float grain = Glass.part(px / 2 * 31 + pz / 2 * 7919);
				c = over(c, 0xC9DCD6, salt * (0.20F + (grain > 0.90F ? 0.34F : 0.0F)));
			}

			if (at[9] > 0.05F) {
				boolean dot = Math.floorMod(px, 10) < 2 && Math.floorMod(pz + px / 10 % 2 * 5, 10) < 2;
				c = over(c, 0xE4DCC4, Math.clamp(at[9], 0.0F, 1.0F) * (dot ? 0.42F : 0.05F));
			}
		}

		// The lines of equal height.
		float step = land ? 4.0F : 2.5F;
		float line = lines(h, step, slope);
		float strong = lines(h, step * 5.0F, slope);
		c = over(c, land ? 0xE2F0EA : 0x62D9CC, Math.max(line * (land ? 0.20F : 0.15F), strong * (land ? 0.50F : 0.32F)));

		// Where the water stood: the shore, and the sea's own lines, fainter the further out.
		float grade = (float) Math.hypot((shore[right] - shore[left]) * 0.5F, (shore[down] - shore[up]) * 0.5F);
		float dot = Math.max(0.2F, grade);
		c = over(c, 0xEAF6F0, (stack ? 0.62F : 0.92F) * Math.clamp(1.35F - Math.abs(edge) / dot, 0.0F, 1.0F));

		if (!land && !stack) {
			float outer = Math.max(at[2], at[3]);

			for (int k = 0; k < 5; k++) {
				float far = 4.0F + k * 4.0F + k * k * 1.3F;
				c = over(c, 0x7FE6D8, (0.46F - k * 0.085F) * Math.clamp(1.1F - Math.abs(outer + far) / dot, 0.0F, 1.0F));
			}
		}

		// The Trench: its lips, and light far down.
		if (!land && at[6] < 1.9F) {
			float t = at[6];
			c = over(c, 0x010B10, 0.80F * smooth(1.25F, 0.55F, t));
			c = over(c, 0x2FE8CE, 0.62F * smooth(0.85F, 0.0F, t) * (0.70F + 0.30F * (float) Math.sin(px * 0.021F + pz * 0.037F)));
			c = over(c, 0x8FF4E4, 0.60F * smooth(0.09F, 0.0F, Math.abs(t - 1.08F)));
			c = over(c, 0x53CFC2, 0.28F * smooth(0.06F, 0.0F, Math.abs(t - 0.66F)));
			c = over(c, 0x2FBFB0, 0.16F * smooth(1.9F, 1.1F, t));
		}

		c = this.built(c, px, pz, h, roofs);

		// It fades where the map ends, and into the deep.
		float x = (px + 0.5F) / FINE - BEYOND;
		float z = (pz + 0.5F) / FINE - BEYOND;
		float in = smooth(-BEYOND + 2.0F, 8.0F, x) * smooth(-BEYOND + 2.0F, 8.0F, z) * smooth(WIDE - BEYOND - 2.0F, Osmara.SIZE - 8.0F, x)
				* smooth(WIDE - BEYOND - 2.0F, Osmara.SIZE - 8.0F, z) * (1.0F - 0.55F * Math.clamp(at[10], 0.0F, 1.0F));
		return Math.round((c >>> 24) * in) << 24 | c & 0xFFFFFF;
	}

	/** Roofs and walls, with an edge; roads as warm lines. */
	private int built(int c, int px, int pz, float h, short[] roofs) {
		int x = Math.floorDiv(px, FINE) - BEYOND;
		int z = Math.floorDiv(pz, FINE) - BEYOND;

		if (x < 1 || z < 1 || x >= Osmara.SIZE - 1 || z >= Osmara.SIZE - 1) {
			return c;
		}

		float road = road(x + (px % FINE + 0.5F) / FINE, z + (pz % FINE + 0.5F) / FINE);

		if (road > 0.0F) {
			c = over(c, 0xE9BE78, road * 0.62F);
		}

		int i = x + z * Osmara.SIZE;
		float up = roofs[i] - h;

		if (roofs[i] == 0 || up < 2.6F) {
			return c;
		}

		boolean rim = px % FINE == 0 && roofs[i - 1] - h < 2.6F || px % FINE == FINE - 1 && roofs[i + 1] - h < 2.6F || pz % FINE == 0 && roofs[i - Osmara.SIZE] - h < 2.6F
				|| pz % FINE == FINE - 1 && roofs[i + Osmara.SIZE] - h < 2.6F;
		return over(c, rim ? 0xF4FBF6 : 0xCFE4DB, rim ? 0.70F : 0.24F + 0.18F * smooth(3.0F, 22.0F, up));
	}

	private static float road(float x, float z) {
		float best = 9.0F;

		for (double[] road : Terrain.roads()) {
			for (int i = 0; i + 5 < road.length; i += 3) {
				double ex = road[i + 3] - road[i];
				double ez = road[i + 4] - road[i + 1];
				double t = Math.clamp(((x - road[i]) * ex + (z - road[i + 1]) * ez) / (ex * ex + ez * ez), 0.0, 1.0);
				best = Math.min(best, (float) Math.hypot(x - road[i] - ex * t, z - road[i + 1] - ez * t));
			}
		}

		return smooth(1.5F, 0.7F, best);
	}

	private static float lines(float h, float step, float slope) {
		float off = Math.abs(h / step - Math.round(h / step)) * step;
		return Math.clamp(1.0F - off / Math.max(0.05F, slope * 1.1F), 0.0F, 1.0F) * smooth(0.012F, 0.05F, slope) * smooth(4.0F, 1.6F, slope / step * 2.0F);
	}

	private static int pack(float cover, float r, float g, float b) {
		return Math.round(cover * 255.0F) << 24 | Math.clamp(Math.round(r), 0, 255) << 16 | Math.clamp(Math.round(g), 0, 255) << 8 | Math.clamp(Math.round(b), 0, 255);
	}

	/** A colour laid over what is there. */
	static int over(int under, int rgb, float much) {
		if (much <= 0.004F) {
			return under;
		}

		float a = Math.min(1.0F, much);
		float ua = (under >>> 24) / 255.0F;
		float all = a + ua * (1.0F - a);
		float share = a / all;
		int m = Ink.mix(under & 0xFFFFFF, rgb & 0xFFFFFF, share);
		return Math.round(all * 255.0F) << 24 | m & 0xFFFFFF;
	}
}
