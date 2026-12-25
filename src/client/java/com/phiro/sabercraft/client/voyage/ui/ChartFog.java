package com.phiro.sabercraft.client.voyage.ui;

import java.util.Collection;

import com.phiro.sabercraft.voyage.Places;

/**
 * Phase 34: what lies over the chart: fog over everything one has not seen yet, its edge always
 * moving, and in the evening the tide itself, thin over the low ground.
 */
final class ChartFog {
	private static final int SIDE = ChartLand.ROUGH;
	private static final float BLOCKS = ChartLand.WIDE / (float) SIDE;
	private static final int NOISE = 128;
	private static final float[] CLOUDS = clouds();

	final Ink.Picture picture = new Ink.Picture("chart_fog", SIDE, SIDE);
	private final float[] known = new float[SIDE * SIDE];
	/** What is shown: goes to what is known softly. */
	private final float[] clear = new float[SIDE * SIDE];
	private boolean first = true;
	private float since = 9.0F;

	/** Says again what is known. */
	void know(Collection<String> places, String walked) {
		boolean[] cells = Places.cells(walked);

		for (int z = 0; z < SIDE; z++) {
			for (int x = 0; x < SIDE; x++) {
				float bx = (x + 0.5F) * BLOCKS - ChartLand.BEYOND;
				float bz = (z + 0.5F) * BLOCKS - ChartLand.BEYOND;
				float best = 0.0F;

				for (Places.Place place : Places.all()) {
					if (places.contains(place.id())) {
						float d = (float) (Math.hypot(bx - place.x(), bz - place.z()) / place.reach());
						best = Math.max(best, Math.clamp((1.35F - d) / 0.6F, 0.0F, 1.0F));
					}
				}

				this.known[x + z * SIDE] = Math.max(best, walked(cells, bx, bz));
			}
		}

		// (What one has walked is kept in squares: their corners are rubbed away.)
		for (int i = 0; i < 2; i++) {
			rub(this.known, 1, SIDE);
			rub(this.known, SIDE, 1);
		}
	}

	/** Every point becomes the middle of its row of five. */
	private static void rub(float[] of, int step, int next) {
		float[] row = new float[SIDE];

		for (int line = 0; line < SIDE; line++) {
			for (int i = 0; i < SIDE; i++) {
				float sum = 0.0F;

				for (int k = -2; k <= 2; k++) {
					sum += of[line * next + Math.clamp(i + k, 0, SIDE - 1) * step];
				}

				row[i] = sum / 5.0F;
			}

			for (int i = 0; i < SIDE; i++) {
				of[line * next + i * step] = row[i];
			}
		}
	}

	private static float walked(boolean[] cells, float x, float z) {
		float cx = x / Places.CELL - 0.5F;
		float cz = z / Places.CELL - 0.5F;
		int x0 = (int) Math.floor(cx);
		int z0 = (int) Math.floor(cz);
		float sum = 0.0F;

		for (int k = 0; k < 4; k++) {
			int ix = x0 + k % 2;
			int iz = z0 + k / 2;

			if (ix >= 0 && iz >= 0 && ix < Places.CELLS && iz < Places.CELLS && cells[ix + iz * Places.CELLS]) {
				sum += (k % 2 == 0 ? 1.0F - cx + x0 : cx - x0) * (k / 2 == 0 ? 1.0F - cz + z0 : cz - z0);
			}
		}

		return sum;
	}

	private static float[] clouds() {
		float[] out = new float[NOISE * NOISE];
		float all = 0.0F;

		for (int octave = 0; octave < 4; octave++) {
			int cells = 4 << octave;
			float much = 1.0F / (1 << octave);
			all += much;

			for (int y = 0; y < NOISE; y++) {
				for (int x = 0; x < NOISE; x++) {
					float fx = x * cells / (float) NOISE;
					float fy = y * cells / (float) NOISE;
					int ix = (int) fx;
					int iy = (int) fy;
					float tx = fx - ix;
					float ty = fy - iy;
					tx = tx * tx * (3.0F - 2.0F * tx);
					ty = ty * ty * (3.0F - 2.0F * ty);
					float a = at(ix, iy, cells, octave) * (1.0F - tx) + at(ix + 1, iy, cells, octave) * tx;
					float b = at(ix, iy + 1, cells, octave) * (1.0F - tx) + at(ix + 1, iy + 1, cells, octave) * tx;
					out[x + y * NOISE] += (a * (1.0F - ty) + b * ty) * much;
				}
			}
		}

		for (int i = 0; i < out.length; i++) {
			out[i] /= all;
		}

		return out;
	}

	private static float at(int x, int y, int cells, int octave) {
		return Glass.part(x % cells + y % cells * 57 + octave * 9001);
	}

	private static float cloud(float x, float y) {
		int x0 = (int) Math.floor(x);
		int y0 = (int) Math.floor(y);
		float tx = x - x0;
		float ty = y - y0;
		int a = (x0 & NOISE - 1) + (y0 & NOISE - 1) * NOISE;
		int b = (x0 + 1 & NOISE - 1) + (y0 & NOISE - 1) * NOISE;
		int c = (x0 & NOISE - 1) + (y0 + 1 & NOISE - 1) * NOISE;
		int d = (x0 + 1 & NOISE - 1) + (y0 + 1 & NOISE - 1) * NOISE;
		return (CLOUDS[a] * (1.0F - tx) + CLOUDS[b] * tx) * (1.0F - ty) + (CLOUDS[c] * (1.0F - tx) + CLOUDS[d] * tx) * ty;
	}

	/** Paints it (some fifteen times a second is enough). {@code tide}: how high the evening's fog stands. */
	void paint(ChartLand land, float tide, float time, float passed) {
		this.since += passed;

		if (this.since < 0.07F) {
			return;
		}

		float share = this.first ? 1.0F : Math.min(1.0F, this.since * 2.2F);
		this.first = false;
		this.since = 0.0F;
		float level = 40.0F + tide * 27.0F;

		for (int z = 0; z < SIDE; z++) {
			for (int x = 0; x < SIDE; x++) {
				int i = x + z * SIDE;
				this.clear[i] += (this.known[i] - this.clear[i]) * share;
				float a = cloud(x * 0.42F + time * 1.1F, z * 0.42F - time * 0.35F);
				float b = cloud(x * 0.9F - time * 1.7F + 40.0F, z * 0.9F + time * 0.8F);
				float billow = a * 0.65F + b * 0.35F;
				// The edge frays with the clouds.
				float open = Math.clamp((this.clear[i] * 1.75F - 0.10F - (1.0F - billow) * 1.15F) * 2.1F, 0.0F, 1.0F);
				float cover = (1.0F - open) * 0.965F;
				float light = Math.clamp((billow - 0.34F) * 3.1F, 0.0F, 1.0F);
				int c = Math.round(cover * 255.0F) << 24 | Ink.mix(0x05161B, 0x2A5A5E, light * (0.45F + 0.55F * open + 0.30F * (1.0F - Math.abs(open * 2.0F - 1.0F)))) & 0xFFFFFF;

				if (tide > 0.05F && open > 0.0F) {
					float deep = Math.clamp((level - land.rough[i]) / 14.0F, 0.0F, 1.0F);
					c = ChartLand.over(c, 0x6FE3D6, deep * open * (0.10F + 0.30F * light));
				}

				this.picture.points[i] = c;
			}
		}

		this.picture.changed();
	}
}
