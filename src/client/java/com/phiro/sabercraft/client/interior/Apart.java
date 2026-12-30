package com.phiro.sabercraft.client.interior;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.util.Mth;

/**
 * Two surfaces of a model in one and the same place that look the same way flicker as soon as the camera moves. This draws a model
 * and lifts whatever lies in the plane of something larger off it by a hair, one hair more for each layer.
 */
public final class Apart {
	/** Nothing lies in anything else. */
	private static final float[] NONE = {};
	/** One hair (blocks), and how far one of them is lifted at most. */
	private static final float HAIR = 0.004F;
	private static final float MOST = 0.032F;
	/** What is further apart is no matter here. */
	private static final float CLOSE = 0.02F;
	/** So close two planes are one. */
	private static final float SAME = 0.0007F;
	/** So little in common nobody sees. */
	private static final float LEAST = 0.0005F;

	private Apart() {
	}

	/** One surface: its corners, which way it looks, how far its plane is, how large it is. */
	private static final class Face {
		final int number;
		final float[] p;
		final float nx;
		final float ny;
		final float nz;
		float d;
		float area;
		int axis;
		float u0;
		float v0;
		float u1;
		float v1;
		/** How far its plane is when it has been lifted. */
		float high;

		Face(int number, float[] xyzuv) {
			this.number = number;
			this.p = xyzuv;
			float[] n = normal(xyzuv);
			this.nx = n[0];
			this.ny = n[1];
			this.nz = n[2];
		}
	}

	/** Draws a model with its surfaces apart. What it returns is the same for the same model: hand it on in {@code known} next time (null: not known yet). */
	public static float[] draw(MeshBuilder b, float[] known, Runnable model) {
		MeshBuilder.Sink out = b.sink();

		if (known != null) {
			if (known.length == 0) {
				model.run();
				return known;
			}

			int[] at = {0};
			b.sink((layer, p, nx, ny, nz, colours, lightMode, fixedLight, anim, samples) -> {
				int i = at[0]++;
				float by = i < known.length ? known[i] : 0.0F;
				float[] mine = by == 0.0F ? p : p.clone();
				lift(mine, by);
				out.quad(layer, mine, nx, ny, nz, colours, lightMode, fixedLight, anim, samples);
			});

			try {
				model.run();
			} finally {
				b.sink(out);
			}

			return known;
		}

		List<Face> faces = new ArrayList<>();
		List<Runnable> later = new ArrayList<>();
		float[][] found = {NONE};
		b.sink((layer, p, nx, ny, nz, colours, lightMode, fixedLight, anim, samples) -> {
			int number = later.size();
			float[] mine = p.clone();
			int[] shades = colours == null ? null : colours.clone();
			int[] lit = samples == null ? null : samples.clone();

			if (layer != MeshBuilder.Layer.LIGHT) {
				faces.add(new Face(number, mine));
			}

			later.add(() -> {
				lift(mine, number < found[0].length ? found[0][number] : 0.0F);
				out.quad(layer, mine, nx, ny, nz, shades, lightMode, fixedLight, anim, lit);
			});
		});

		try {
			model.run();
		} finally {
			b.sink(out);
		}

		found[0] = lifts(faces, later.size());
		later.forEach(Runnable::run);
		return found[0];
	}

	private static void lift(float[] p, float by) {
		if (by != 0.0F) {
			float[] n = normal(p);

			for (int k = 0; k < 4; k++) {
				p[k * 5] += n[0] * by;
				p[k * 5 + 1] += n[1] * by;
				p[k * 5 + 2] += n[2] * by;
			}
		}
	}

	/** Which way it looks by its corners (it may be shaded as something else); across the two diagonals, as two corners may be one. */
	private static float[] normal(float[] p) {
		float ax = p[10] - p[0];
		float ay = p[11] - p[1];
		float az = p[12] - p[2];
		float bx = p[15] - p[5];
		float by = p[16] - p[6];
		float bz = p[17] - p[7];
		float nx = ay * bz - az * by;
		float ny = az * bx - ax * bz;
		float nz = ax * by - ay * bx;
		float length = Mth.sqrt(nx * nx + ny * ny + nz * nz);
		return length < 1.0E-7F ? new float[3] : new float[] {nx / length, ny / length, nz / length};
	}

	private static float[] lifts(List<Face> all, int count) {
		List<Face> faces = new ArrayList<>(all.size());

		for (Face f : all) {
			if (measure(f)) {
				faces.add(f);
			}
		}

		// (Those of one plane stand together then.)
		faces.sort((a, b) -> {
			int way = Integer.compare(way(a), way(b));
			return way != 0 ? way : Float.compare(a.d, b.d);
		});
		float[] lifts = NONE;
		int from = 0;

		while (from < faces.size()) {
			int to = from + 1;

			while (to < faces.size() && way(faces.get(to)) == way(faces.get(from)) && faces.get(to).d - faces.get(to - 1).d < CLOSE) {
				to++;
			}

			for (int i = from; i < to; ) {
				// (One plane after the other from the lowest up; in it the larger first: what is small lies on top of it.)
				int next = i + 1;

				while (next < to && faces.get(next).d - faces.get(next - 1).d < SAME) {
					next++;
				}

				faces.subList(i, next).sort((a, b) -> a.area > b.area * 1.04F ? -1 : b.area > a.area * 1.04F ? 1 : Integer.compare(a.number, b.number));

				for (int k = i; k < next; k++) {
					Face f = faces.get(k);
					f.high = f.d;
					settle(f, faces.subList(from, k), i - from);

					if (f.high > f.d) {
						if (lifts.length == 0) {
							lifts = new float[count];
						}

						lifts[f.number] = f.high - f.d;
					}
				}

				i = next;
			}

			from = to;
		}

		return lifts;
	}

	/** Finds the lowest place for one of them that is clear of all it shares something with, over what is lower (the first {@code lower} of them) or larger. */
	private static void settle(Face f, List<Face> before, int lower) {
		List<Face> met = new ArrayList<>();
		float least = f.d;

		for (int i = 0; i < before.size(); i++) {
			Face under = before.get(i);

			if (under.high > f.d - HAIR && f.u0 < under.u1 && under.u0 < f.u1 && f.v0 < under.v1 && under.v0 < f.v1 && shared(f, under) > LEAST) {
				met.add(under);
				least = i < lower || under.area > f.area * 1.04F ? Math.max(least, under.high + HAIR) : least;
			}
		}

		for (int tries = 0; tries < 12; tries++) {
			float at = least;

			if (met.stream().noneMatch(under -> Math.abs(under.high - at) < HAIR - 0.0002F)) {
				break;
			}

			least += HAIR;
		}

		f.high = Math.min(least, f.d + MOST);
	}

	private static int way(Face f) {
		return (Math.round(f.nx * 60.0F) + 100) * 1_000_000 + (Math.round(f.ny * 60.0F) + 100) * 1000 + Math.round(f.nz * 60.0F) + 100;
	}

	private static boolean measure(Face f) {
		float x = Math.abs(f.nx);
		float y = Math.abs(f.ny);
		float z = Math.abs(f.nz);

		if (x + y + z < 0.5F) {
			return false;
		}

		f.axis = x > y ? x > z ? 0 : 2 : y > z ? 1 : 2;
		f.d = f.nx * f.p[0] + f.ny * f.p[1] + f.nz * f.p[2];
		f.u0 = Float.MAX_VALUE;
		f.v0 = Float.MAX_VALUE;
		f.u1 = -Float.MAX_VALUE;
		f.v1 = -Float.MAX_VALUE;

		for (int k = 0; k < 4; k++) {
			// (Not flat.)
			if (Math.abs(f.nx * f.p[k * 5] + f.ny * f.p[k * 5 + 1] + f.nz * f.p[k * 5 + 2] - f.d) > 0.002F) {
				return false;
			}

			float u = f.p[k * 5 + (f.axis + 1) % 3];
			float v = f.p[k * 5 + (f.axis + 2) % 3];
			f.u0 = Math.min(f.u0, u);
			f.v0 = Math.min(f.v0, v);
			f.u1 = Math.max(f.u1, u);
			f.v1 = Math.max(f.v1, v);
		}

		f.area = Math.abs(area(flat(f), 8));
		return f.area > LEAST;
	}

	private static float[] flat(Face f) {
		float[] out = new float[8];

		for (int k = 0; k < 4; k++) {
			out[k * 2] = f.p[k * 5 + (f.axis + 1) % 3];
			out[k * 2 + 1] = f.p[k * 5 + (f.axis + 2) % 3];
		}

		if (area(out, 8) < 0.0F) {
			for (int k = 0; k < 2; k++) {
				float u = out[k * 2];
				float v = out[k * 2 + 1];
				out[k * 2] = out[(3 - k) * 2];
				out[k * 2 + 1] = out[(3 - k) * 2 + 1];
				out[(3 - k) * 2] = u;
				out[(3 - k) * 2 + 1] = v;
			}
		}

		return out;
	}

	private static float area(float[] p, int length) {
		float sum = 0.0F;

		for (int i = 0; i < length; i += 2) {
			int n = (i + 2) % length;
			sum += p[i] * p[n + 1] - p[n] * p[i + 1];
		}

		return sum * 0.5F;
	}

	/** What two of them have in common. */
	private static float shared(Face a, Face b) {
		if (a.axis != b.axis) {
			return 0.0F;
		}

		float[] one = flat(a);
		int length = 8;
		float[] other = flat(b);

		for (int i = 0; i < 4 && length > 0; i++) {
			int n = (i + 1) % 4;
			float ex = other[n * 2] - other[i * 2];
			float ey = other[n * 2 + 1] - other[i * 2 + 1];

			if (Mth.square(ex) + Mth.square(ey) < 1.0E-10F) {
				continue;
			}

			float[] cut = new float[length + 8];
			int count = 0;

			for (int k = 0; k < length; k += 2) {
				int m = (k + 2) % length;
				float s = ex * (one[k + 1] - other[i * 2 + 1]) - ey * (one[k] - other[i * 2]);
				float t = ex * (one[m + 1] - other[i * 2 + 1]) - ey * (one[m] - other[i * 2]);

				if (s >= 0.0F) {
					cut = room(cut, count);
					cut[count++] = one[k];
					cut[count++] = one[k + 1];
				}

				if (s >= 0.0F != t >= 0.0F) {
					cut = room(cut, count);
					float share = s / (s - t);
					cut[count++] = one[k] + (one[m] - one[k]) * share;
					cut[count++] = one[k + 1] + (one[m + 1] - one[k + 1]) * share;
				}
			}

			one = cut;
			length = count;
		}

		return length < 6 ? 0.0F : Math.abs(area(one, length));
	}

	private static float[] room(float[] list, int count) {
		return count + 2 > list.length ? Arrays.copyOf(list, list.length * 2 + 4) : list;
	}
}
