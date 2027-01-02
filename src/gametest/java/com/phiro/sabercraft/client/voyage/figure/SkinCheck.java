package com.phiro.sabercraft.client.voyage.figure;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.voyage.OfflineActor;

/**
 * Development tool, Phase 34: whether two layers of somebody's clothes lie in one plane, seen from the same side: a cuff that ends
 * where the sleeve ends, a belt as thick as the coat. Such layers flicker. Everyone is dressed, moved a little, and all pieces that
 * lie on one another within a thousandth of a block are told, unless they are of the same cloth.
 */
public final class SkinCheck {
	private static final float NEAR = 0.0011F;
	/** In common, in square blocks (a thumbnail). */
	private static final double LEAST = 0.0002;
	private static final String[][] WAYS = {{"", ""}, {"talk", ""}, {"read", "book"}, {"crossed", ""}, {"cower", ""}};

	private SkinCheck() {
	}

	private record Face(float[] p, float nx, float ny, float nz, float d, int cloth, float u, float v) {
	}

	/** Everyone there is, by name; those with numbers: a few of them. */
	private static List<String> everyone() {
		Map<String, Figures.Maker> all = new TreeMap<>();
		Looks.all(all);
		List<String> looks = new ArrayList<>();

		for (String name : all.keySet()) {
			looks.add(name);

			for (int i = 1; i < 9; i++) {
				looks.add(name + ":" + i);
			}
		}

		return looks;
	}

	public static int run(String which) {
		int bad = 0;
		Map<String, String> seen = new HashMap<>();

		for (String look : which.equals("all") ? everyone() : List.of(which.split(","))) {
			Map<String, double[]> found = new TreeMap<>();

			for (String[] way : WAYS) {
				OfflineActor actor;

				try {
					actor = new OfflineActor(look, 7, 100.0F);
				} catch (RuntimeException e) {
					break;
				}

				actor.act = way[0];
				actor.held = way[1];

				for (int i = 0; i < 24; i++) {
					actor.frame(0.05F);
					List<Face> faces = i % 8 == 7 ? new ArrayList<>() : null;
					actor.draw(new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
						if (faces == null || layer != MeshBuilder.Layer.SOLID) {
							return;
						}

						float d = 0.0F;

						for (int k = 0; k < 4; k++) {
							d += (p[k * 5] * nx + p[k * 5 + 1] * ny + p[k * 5 + 2] * nz) / 4.0F;
						}

						float u = (p[3] + p[8] + p[13] + p[18]) / 4.0F;
						float v = (p[4] + p[9] + p[14] + p[19]) / 4.0F;
						faces.add(new Face(p.clone(), nx, ny, nz, d, colours[0], u, v));
					}), 2, Vec3.ZERO);

					if (faces != null) {
						compare(faces, found, way[0].isEmpty() ? "standing" : way[0]);
					}
				}
			}

			if (!found.isEmpty()) {
				StringBuilder all = new StringBuilder();
				double sum = 0.0;

				for (double[] one : found.values()) {
					sum += one[0] / one[4];
				}

				found.forEach((name, one) -> all.append(String.format(Locale.ROOT, "%n    %s: %.1f square centimetres, around %.2f %.2f %.2f, %.0f times", name, one[0] / one[4] * 1.0E4, one[1], one[2], one[3], one[4])));
				String text = all.toString();
				String before = seen.putIfAbsent(text, look);

				if (before == null) {
					bad++;
					System.out.printf(Locale.ROOT, "%s: layers in one plane (%.1f)%s%n", look, sum * 1.0E4, text);
				}
			}
		}

		System.out.println(bad + " with layers that lie in one plane");
		return bad == 0 ? 0 : 1;
	}

	private static void compare(List<Face> faces, Map<String, double[]> found, String way) {
		faces.sort((a, b) -> Float.compare(a.d, b.d));

		for (int i = 0; i < faces.size(); i++) {
			Face a = faces.get(i);

			for (int j = i + 1; j < faces.size() && faces.get(j).d - a.d < 0.004F; j++) {
				Face b = faces.get(j);

				if (a.nx * b.nx + a.ny * b.ny + a.nz * b.nz < 0.9996F || like(a.cloth, b.cloth) && (int) (a.u * 64.0F) == (int) (b.u * 64.0F) && (int) (a.v * 64.0F) == (int) (b.v * 64.0F)) {
					continue;
				}

				double[] common = common(a, b);

				if (common[0] < LEAST || Math.abs(common[4]) > NEAR || covered(faces, a, common)) {
					continue;
				}

				double[] sum = found.computeIfAbsent(String.format(Locale.ROOT, "%08x on %08x", Math.min(a.cloth, b.cloth), Math.max(a.cloth, b.cloth)), k -> new double[5]);
				sum[0] += common[0];
				sum[1] = common[1];
				sum[2] = common[2];
				sum[3] = common[3];
				sum[4]++;
			}
		}
	}

	private static boolean like(int a, int b) {
		return Math.abs((a >> 16 & 255) - (b >> 16 & 255)) + Math.abs((a >> 8 & 255) - (b >> 8 & 255)) + Math.abs((a & 255) - (b & 255)) < 20;
	}

	/** Whether something else lies right over that place (within a hand's breadth): then nobody sees it. */
	private static boolean covered(List<Face> faces, Face a, double[] at) {
		for (Face f : faces) {
			double along = f.nx * a.nx + f.ny * a.ny + f.nz * a.nz;

			if (Math.abs(along) < 0.15) {
				continue;
			}

			double far = (f.d - (at[1] * f.nx + at[2] * f.ny + at[3] * f.nz)) / along;

			if (far < 0.002 || far > 0.12) {
				continue;
			}

			double x = at[1] + a.nx * far;
			double y = at[2] + a.ny * far;
			double z = at[3] + a.nz * far;
			int left = 0;
			int right = 0;

			for (int i = 0; i < 4; i++) {
				int j = (i + 1) % 4;
				double ex = f.p[j * 5] - f.p[i * 5];
				double ey = f.p[j * 5 + 1] - f.p[i * 5 + 1];
				double ez = f.p[j * 5 + 2] - f.p[i * 5 + 2];
				double wx = x - f.p[i * 5];
				double wy = y - f.p[i * 5 + 1];
				double wz = z - f.p[i * 5 + 2];
				double turn = (ey * wz - ez * wy) * f.nx + (ez * wx - ex * wz) * f.ny + (ex * wy - ey * wx) * f.nz;

				if (turn > 1.0E-9) {
					left++;
				} else if (turn < -1.0E-9) {
					right++;
				}
			}

			if (left == 0 || right == 0) {
				return true;
			}
		}

		return false;
	}

	/** What two have in common: how much, the middle of it, how far apart they are there. */
	private static double[] common(Face a, Face b) {
		// Two axes in the plane.
		double[] n = {a.nx, a.ny, a.nz};
		double[] s = Math.abs(n[1]) < 0.9 ? new double[] {n[2], 0.0, -n[0]} : new double[] {0.0, -n[2], n[1]};
		double l = Math.sqrt(s[0] * s[0] + s[1] * s[1] + s[2] * s[2]);
		s = new double[] {s[0] / l, s[1] / l, s[2] / l};
		double[] t = {n[1] * s[2] - n[2] * s[1], n[2] * s[0] - n[0] * s[2], n[0] * s[1] - n[1] * s[0]};
		List<double[]> left = flat(a, s, t);
		List<double[]> other = flat(b, s, t);
		double turned = area(other);

		if (turned < 0.0) {
			other = other.reversed();
		}

		for (int i = 0; i < 4 && !left.isEmpty(); i++) {
			double[] from = other.get(i);
			double[] to = other.get((i + 1) % 4);

			if (Math.hypot(to[0] - from[0], to[1] - from[1]) < 1.0E-6) {
				continue;
			}

			List<double[]> next = new ArrayList<>();

			for (int j = 0; j < left.size(); j++) {
				double[] p = left.get(j);
				double[] q = left.get((j + 1) % left.size());
				double sp = (to[0] - from[0]) * (p[1] - from[1]) - (to[1] - from[1]) * (p[0] - from[0]);
				double sq = (to[0] - from[0]) * (q[1] - from[1]) - (to[1] - from[1]) * (q[0] - from[0]);

				if (sp >= 0.0) {
					next.add(p);
				}

				if (sp >= 0.0 != sq >= 0.0) {
					double k = sp / (sp - sq);
					next.add(new double[] {p[0] + (q[0] - p[0]) * k, p[1] + (q[1] - p[1]) * k});
				}
			}

			left = next;
		}

		double mx = 0.0;
		double my = 0.0;

		for (double[] p : left) {
			mx += p[0] / left.size();
			my += p[1] / left.size();
		}

		double x = s[0] * mx + t[0] * my + n[0] * a.d;
		double y = s[1] * mx + t[1] * my + n[1] * a.d;
		double z = s[2] * mx + t[2] * my + n[2] * a.d;
		return new double[] {Math.abs(area(left)), x, y, z, x * b.nx + y * b.ny + z * b.nz - b.d};
	}

	private static List<double[]> flat(Face f, double[] s, double[] t) {
		List<double[]> out = new ArrayList<>();

		for (int i = 0; i < 4; i++) {
			double x = f.p[i * 5];
			double y = f.p[i * 5 + 1];
			double z = f.p[i * 5 + 2];
			out.add(new double[] {x * s[0] + y * s[1] + z * s[2], x * t[0] + y * t[1] + z * t[2]});
		}

		return out;
	}

	private static double area(List<double[]> of) {
		double sum = 0.0;

		for (int i = 0; i < of.size(); i++) {
			double[] p = of.get(i);
			double[] q = of.get((i + 1) % of.size());
			sum += (p[0] * q[1] - q[0] * p[1]) / 2.0;
		}

		return sum;
	}
}
