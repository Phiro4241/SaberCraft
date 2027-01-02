package com.phiro.sabercraft.test.preview;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.world.phys.Vec3;

/** Development tool: a small software renderer (depth buffer, perspective textures, mipmaps) for {@link PlanetPreview}. */
final class Raster {
	private final int w;
	private final int h;
	/** Draws faces seen from behind too, in magenta: to find what is inside out. */
	static boolean backs;
	private final float[] depth;
	private final int[] colour;
	private final Object[] rows;
	private final double ex;
	private final double ey;
	private final double ez;
	private final double[] right;
	private final double[] up;
	private final double[] ahead;
	private final double focal;
	final Sky sky;
	private final List<Glass> glass = new ArrayList<>();
	/** Faces seen from behind, drawn last where nothing lies on them (one-sided or turned the wrong way round). */
	private List<Glass> behind = backs ? new ArrayList<>() : null;
	private static final Map<BlockQuads.Texture, BlockQuads.Texture[]> MIPS = new ConcurrentHashMap<>();

	private record Glass(float[] xyz, float[] uv, BlockQuads.Texture texture, int tint, float[] light, boolean bright, double distance, float alpha, boolean add, boolean cull) {
	}

	Raster(int w, int h, Vec3 eye, double yaw, double pitch, double fov, Sky sky) {
		this.w = w;
		this.h = h;
		this.sky = sky;
		this.depth = new float[w * h];
		this.colour = new int[w * h];
		this.rows = new Object[h];

		for (int i = 0; i < h; i++) {
			this.rows[i] = new Object();
		}

		this.ex = eye.x;
		this.ey = eye.y;
		this.ez = eye.z;
		double a = Math.toRadians(yaw);
		double p = Math.toRadians(pitch);
		this.ahead = new double[] {-Math.sin(a) * Math.cos(p), -Math.sin(p), Math.cos(a) * Math.cos(p)};
		this.right = new double[] {-Math.cos(a), 0.0, -Math.sin(a)};
		this.up = new double[] {this.right[1] * this.ahead[2] - this.right[2] * this.ahead[1], this.right[2] * this.ahead[0] - this.right[0] * this.ahead[2],
				this.right[0] * this.ahead[1] - this.right[1] * this.ahead[0]};
		this.focal = h / 2.0 / Math.tan(Math.toRadians(fov) / 2.0);

		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				double dx = (x + 0.5 - w / 2.0) / this.focal;
				double dy = -(y + 0.5 - h / 2.0) / this.focal;
				double up1 = (this.ahead[1] + this.right[1] * dx + this.up[1] * dy) / Math.sqrt(1.0 + dx * dx + dy * dy);
				this.colour[x + y * w] = pack(sky.at(up1));
			}
		}
	}

	private static int pack(float[] c) {
		return clamp(c[0]) << 16 | clamp(c[1]) << 8 | clamp(c[2]);
	}

	private static int clamp(float v) {
		return Math.max(0, Math.min(255, Math.round(v * 255.0F)));
	}

	/** Whether a column of blocks can be in the picture at all. */
	boolean column(int x, int z) {
		double dx = x + 0.5 - this.ex;
		double dz = z + 0.5 - this.ez;

		if (dx * dx + dz * dz < 400.0) {
			return true;
		}

		// (Looking steeply down or up everything round the eye may be seen.)
		double flat = Math.hypot(this.ahead[0], this.ahead[2]);

		if (flat < 0.5) {
			return true;
		}

		double forward = (dx * this.ahead[0] + dz * this.ahead[2]) / flat;
		double side = Math.abs(dx * this.right[0] + dz * this.right[2]);
		return forward > 0.0 && side < forward * (this.w / 2.0 / this.focal) / Math.max(0.35, flat) + 14.0;
	}

	private static BlockQuads.Texture[] mips(BlockQuads.Texture t) {
		return MIPS.computeIfAbsent(t, key -> {
			List<BlockQuads.Texture> list = new ArrayList<>();
			list.add(key);
			BlockQuads.Texture last = key;

			while (last.w() > 1 && last.h() > 1 && list.size() < 6) {
				int w = last.w() / 2;
				int h = last.h() / 2;
				int[] out = new int[w * h];

				for (int y = 0; y < h; y++) {
					for (int x = 0; x < w; x++) {
						int a = 0;
						int r = 0;
						int g = 0;
						int b = 0;

						for (int i = 0; i < 4; i++) {
							int c = last.argb()[x * 2 + (i & 1) + (y * 2 + (i >> 1)) * last.w()];
							int ca = c >>> 24;
							a += ca;
							r += (c >> 16 & 255) * ca;
							g += (c >> 8 & 255) * ca;
							b += (c & 255) * ca;
						}

						out[x + y * w] = a == 0 ? 0 : a / 4 << 24 | r / a << 16 | g / a << 8 | b / a;
					}
				}

				last = new BlockQuads.Texture(key.name(), w, h, out, key.translucent());
				list.add(last);
			}

			return list.toArray(new BlockQuads.Texture[0]);
		});
	}

	/** Phase 34: whether what is drawn now is only added to what is there (light). */
	private boolean adding;

	/** Leans the camera (degrees, + to the right). */
	void roll(double degrees) {
		double c = Math.cos(Math.toRadians(degrees));
		double s = Math.sin(Math.toRadians(degrees));

		for (int i = 0; i < 3; i++) {
			double r = this.right[i];
			double u = this.up[i];
			this.right[i] = r * c - u * s;
			this.up[i] = u * c + r * s;
		}
	}

	/** What is behind everything. */
	void behind(int[] picture) {
		System.arraycopy(picture, 0, this.colour, 0, picture.length);
	}

	/** Light added; or see-through with the colour's own share. */
	void light(float[] xyz, float[] uv, BlockQuads.Texture texture, int tint, boolean add, float alpha) {
		this.adding = add;
		this.alpha = alpha;
		this.draw(xyz, uv, texture, tint, new float[] {1.0F, 1.0F, 1.0F, 1.0F}, true, true);
		this.adding = false;
		this.alpha = 1.0F;
	}

	/** What shines on a surface that is drawn already (at the same depth). */
	void glow(float[] xyz, float[] uv, BlockQuads.Texture texture, int tint) {
		this.even = true;
		this.draw(xyz, uv, texture, tint, new float[] {1.0F, 1.0F, 1.0F, 1.0F}, true, true);
		this.even = false;
	}

	private boolean even;
	private float alpha = 1.0F;

	/** Draws a quad (world space); see-through ones wait until all others are drawn. */
	void quad(float[] xyz, float[] uv, BlockQuads.Texture texture, int tint, float[] light, boolean bright) {
		this.quad(xyz, uv, texture, tint, light, bright, false);
	}

	/** As above; {@code clear}: a prop's quad from one of the see-through layers. */
	void quad(float[] xyz, float[] uv, BlockQuads.Texture texture, int tint, float[] light, boolean bright, boolean clear) {
		if (clear || texture.translucent() && !texture.name().endsWith("atlas")) {
			double d = Math.sqrt(sq(xyz[0] + xyz[6] - 2 * this.ex) + sq(xyz[1] + xyz[7] - 2 * this.ey) + sq(xyz[2] + xyz[8] - 2 * this.ez));

			synchronized (this.glass) {
				this.glass.add(new Glass(xyz.clone(), uv, texture, tint, light.clone(), bright, d, 1.0F, false, false));
			}

			return;
		}

		this.draw(xyz, uv, texture, tint, light, bright, false);
	}

	/** Phase 34: a quad of the atlas seen through ({@code alpha}), or whose light is added. */
	void see(float[] xyz, float[] uv, BlockQuads.Texture texture, int tint, float[] light, float alpha, boolean add) {
		double d = Math.sqrt(sq(xyz[0] + xyz[6] - 2 * this.ex) + sq(xyz[1] + xyz[7] - 2 * this.ey) + sq(xyz[2] + xyz[8] - 2 * this.ez));

		synchronized (this.glass) {
			this.glass.add(new Glass(xyz.clone(), uv, texture, tint, light.clone(), true, d, alpha, add, true));
		}
	}

	private float glassAlpha = 1.0F;
	private boolean glassAdd;
	private boolean glassCull;

	private static double sq(double v) {
		return v * v;
	}

	private void draw(float[] xyz, float[] uv, BlockQuads.Texture texture, int tint, float[] light, boolean bright, boolean blend) {
		// To the eye's space: right, up, ahead, u, v, light.
		double[][] in = new double[4][];
		boolean any = false;

		for (int i = 0; i < 4; i++) {
			double x = xyz[i * 3] - this.ex;
			double y = xyz[i * 3 + 1] - this.ey;
			double z = xyz[i * 3 + 2] - this.ez;
			in[i] = new double[] {x * this.right[0] + y * this.right[1] + z * this.right[2], x * this.up[0] + y * this.up[1] + z * this.up[2],
					x * this.ahead[0] + y * this.ahead[1] + z * this.ahead[2], uv[i * 2], uv[i * 2 + 1], light[i], xyz[i * 3 + 1]};
			any |= in[i][2] > 0.05;
		}

		if (!any) {
			return;
		}

		// Seen from behind: not drawn.
		double ux = in[1][0] - in[0][0];
		double uy = in[1][1] - in[0][1];
		double uz = in[1][2] - in[0][2];
		double vx = in[3][0] - in[0][0];
		double vy = in[3][1] - in[0][1];
		double vz = in[3][2] - in[0][2];

		if (vx * vx + vy * vy + vz * vz < 1.0E-12) {
			vx = in[2][0] - in[0][0];
			vy = in[2][1] - in[0][1];
			vz = in[2][2] - in[0][2];
		}

		if (ux * ux + uy * uy + uz * uz < 1.0E-12) {
			ux = in[2][0] - in[0][0];
			uy = in[2][1] - in[0][1];
			uz = in[2][2] - in[0][2];
		}

		double nx = uy * vz - uz * vy;
		double ny = uz * vx - ux * vz;
		double nz = ux * vy - uy * vx;

		if ((!blend || this.glassCull || this.even || texture.name().endsWith("atlas")) && nx * in[0][0] + ny * in[0][1] + nz * in[0][2] <= 0.0) {
			if (!backs) {
				return;
			}

			if (this.behind != null) {
				synchronized (this.glass) {
					this.behind.add(new Glass(xyz.clone(), uv, texture, 0xFFFF00FF, light.clone(), bright, 0.0, 1.0F, false, false));
				}

				return;
			}
		}

		List<double[]> poly = new ArrayList<>(5);

		for (int i = 0; i < 4; i++) {
			double[] a = in[i];
			double[] b = in[(i + 1) % 4];

			if (a[2] > 0.05) {
				poly.add(a);
			}

			if (a[2] > 0.05 != b[2] > 0.05) {
				double t = (0.05 - a[2]) / (b[2] - a[2]);
				double[] c = new double[7];

				for (int k = 0; k < 7; k++) {
					c[k] = a[k] + (b[k] - a[k]) * t;
				}

				poly.add(c);
			}
		}

		if (poly.size() < 3) {
			return;
		}

		BlockQuads.Texture[] mips = mips(texture);
		double texels = Math.max(Math.hypot((uv[2] - uv[0]) * texture.w(), (uv[3] - uv[1]) * texture.h()) / Math.max(1.0E-6, Math.sqrt(ux * ux + uy * uy + uz * uz)),
				Math.hypot((uv[6] - uv[0]) * texture.w(), (uv[7] - uv[1]) * texture.h()) / Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz)));
		double middle = (in[0][2] + in[2][2]) / 2.0;
		double perPixel = texels * Math.max(middle, 0.05) / this.focal;
		int level = (int) Math.max(0, Math.min(mips.length - 1, Math.floor(Math.log(Math.max(1.0, perPixel)) / Math.log(2.0) + 0.35)));
		BlockQuads.Texture mip = mips[level];

		for (int i = 1; i + 1 < poly.size(); i++) {
			this.triangle(poly.get(0), poly.get(i), poly.get(i + 1), mip, tint, bright, blend);
		}
	}

	private void triangle(double[] a, double[] b, double[] c, BlockQuads.Texture t, int tint, boolean bright, boolean blend) {
		double[] sx = new double[3];
		double[] sy = new double[3];
		double[] iz = new double[3];
		double[][] p = {a, b, c};

		for (int i = 0; i < 3; i++) {
			iz[i] = 1.0 / p[i][2];
			sx[i] = this.w / 2.0 + p[i][0] * iz[i] * this.focal;
			sy[i] = this.h / 2.0 - p[i][1] * iz[i] * this.focal;
		}

		double area = (sx[1] - sx[0]) * (sy[2] - sy[0]) - (sx[2] - sx[0]) * (sy[1] - sy[0]);

		if (Math.abs(area) < 1.0E-9) {
			return;
		}

		int x0 = (int) Math.max(0, Math.floor(Math.min(sx[0], Math.min(sx[1], sx[2]))));
		int x1 = (int) Math.min(this.w - 1, Math.ceil(Math.max(sx[0], Math.max(sx[1], sx[2]))));
		int y0 = (int) Math.max(0, Math.floor(Math.min(sy[0], Math.min(sy[1], sy[2]))));
		int y1 = (int) Math.min(this.h - 1, Math.ceil(Math.max(sy[0], Math.max(sy[1], sy[2]))));
		double near = backs && this.behind == null ? 1.004 : 1.00002;
		float tr = (tint >> 16 & 255) / 255.0F;
		float tg = (tint >> 8 & 255) / 255.0F;
		float tb = (tint & 255) / 255.0F;

		for (int y = y0; y <= y1; y++) {
			synchronized (this.rows[y]) {
				for (int x = x0; x <= x1; x++) {
					double px = x + 0.5;
					double py = y + 0.5;
					double w0 = ((sx[1] - px) * (sy[2] - py) - (sx[2] - px) * (sy[1] - py)) / area;
					double w1 = ((sx[2] - px) * (sy[0] - py) - (sx[0] - px) * (sy[2] - py)) / area;
					double w2 = 1.0 - w0 - w1;

					if (w0 < -1.0E-6 || w1 < -1.0E-6 || w2 < -1.0E-6) {
						continue;
					}

					double inv = w0 * iz[0] + w1 * iz[1] + w2 * iz[2];
					int o = x + y * this.w;

					if (inv <= this.depth[o] * (this.even ? 0.999 : near)) {
						continue;
					}

					double z = 1.0 / inv;
					double k0 = w0 * iz[0] * z;
					double k1 = w1 * iz[1] * z;
					double k2 = w2 * iz[2] * z;
					double u = a[3] * k0 + b[3] * k1 + c[3] * k2;
					double v = a[4] * k0 + b[4] * k1 + c[4] * k2;
					int tx = Math.max(0, Math.min(t.w() - 1, (int) (u * t.w())));
					int ty = Math.max(0, Math.min(t.h() - 1, (int) (v * t.h())));
					int texel = t.argb()[tx + ty * t.w()];
					int alpha = texel >>> 24;

					if (!this.adding && alpha < (blend ? 4 : 26)) {
						continue;
					}

					float light = (float) (a[5] * k0 + b[5] * k1 + c[5] * k2);
					float r = (texel >> 16 & 255) / 255.0F * tr * light;
					float g = (texel >> 8 & 255) / 255.0F * tg * light;
					float bl = (texel & 255) / 255.0F * tb * light;

					if (this.sky.fog) {
						double height = a[6] * k0 + b[6] * k1 + c[6] * k2;
						double thick = 1.0 - Math.exp(-sq(z / 330.0));

						if (this.sky.tide > 0.0 && height < this.sky.tide) {
							thick = Math.max(thick, 1.0 - Math.exp(-(this.sky.tide - height) * 0.10) * Math.exp(-z / 90.0));
						}

						float f = (float) thick;
						float[] far = this.sky.horizon;
						r += (far[0] - r) * f;
						g += (far[1] - g) * f;
						bl += (far[2] - bl) * f;
					}

					if (this.adding) {
						int was = this.colour[o];
						r += (was >> 16 & 255) / 255.0F;
						g += (was >> 8 & 255) / 255.0F;
						bl += (was & 255) / 255.0F;
					} else if (blend) {
						float k = alpha / 255.0F * (tint >>> 24 == 0 ? 1.0F : (tint >>> 24) / 255.0F) * this.glassAlpha * this.alpha;

						// (As the game does it: thinner than a tenth is not drawn at all.)
						if (k < 0.1F && !this.glassAdd && this.glassAlpha * this.alpha >= 1.0F) {
							continue;
						}

						float keep = this.glassAdd ? 1.0F : 1.0F - k;
						int old = this.colour[o];
						r = r * k + (old >> 16 & 255) / 255.0F * keep;
						g = g * k + (old >> 8 & 255) / 255.0F * keep;
						bl = bl * k + (old & 255) / 255.0F * keep;
					} else {
						this.depth[o] = (float) inv;
					}

					this.colour[o] = clamp(r) << 16 | clamp(g) << 8 | clamp(bl);
				}
			}
		}
	}

	/** 1 / distance ahead of each pixel, 0: nothing there. */
	float[] depth() {
		return this.depth;
	}

	int[] finish() {
		if (this.behind != null) {
			List<Glass> list = this.behind;
			this.behind = null;

			for (Glass g : list) {
				this.draw(g.xyz, g.uv, g.texture, g.tint, g.light, g.bright, false);
			}
		}

		this.glass.sort(Comparator.comparingDouble(Glass::distance).reversed());

		for (Glass g : this.glass) {
			this.glassAlpha = g.alpha;
			this.glassAdd = g.add;
			this.glassCull = g.cull;
			this.draw(g.xyz, g.uv, g.texture, g.tint, g.light, g.bright, true);
		}

		return this.colour;
	}
}
