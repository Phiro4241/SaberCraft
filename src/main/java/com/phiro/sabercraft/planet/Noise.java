package com.phiro.sabercraft.planet;

/**
 * Phase 34: the noise the planet's land is made of: gradient noise in two and three dimensions,
 * sums of octaves and ridges. Always the same for the same place (no world seed): every player's
 * planet is the same, and the client knows it without being told.
 */
public final class Noise {
	private final int[] perm = new int[512];

	public Noise(long seed) {
		int[] p = new int[256];

		for (int i = 0; i < 256; i++) {
			p[i] = i;
		}

		long s = seed * 0x5DEECE66DL + 0xBL;

		for (int i = 255; i > 0; i--) {
			s = mix(s + i);
			int j = (int) Math.floorMod(s, (long) (i + 1));
			int t = p[i];
			p[i] = p[j];
			p[j] = t;
		}

		for (int i = 0; i < 512; i++) {
			this.perm[i] = p[i & 255];
		}
	}

	/** Mixes the bits of a number well (splitmix64). */
	public static long mix(long v) {
		v = (v ^ v >>> 30) * 0xBF58476D1CE4E5B9L;
		v = (v ^ v >>> 27) * 0x94D049BB133111EBL;
		return v ^ v >>> 31;
	}

	/** A number 0..1 that belongs to a cell (always the same one). */
	public static float hash(int x, int y, int z, int salt) {
		long h = mix(x * 0x9E3779B97F4A7C15L + y * 0xC2B2AE3D27D4EB4FL + z * 0x165667B19E3779F9L + salt * 0x27D4EB2F165667C5L);
		return (h >>> 40) / (float) (1L << 24);
	}

	private static double fade(double t) {
		return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
	}

	private static double grad2(int hash, double x, double y) {
		return switch (hash & 7) {
			case 0 -> x + y;
			case 1 -> x - y;
			case 2 -> -x + y;
			case 3 -> -x - y;
			case 4 -> 1.4142 * x;
			case 5 -> -1.4142 * x;
			case 6 -> 1.4142 * y;
			default -> -1.4142 * y;
		};
	}

	/** Gradient noise, about -1..1. */
	public double at(double x, double y) {
		int xi = (int) Math.floor(x);
		int yi = (int) Math.floor(y);
		double xf = x - xi;
		double yf = y - yi;
		int a = this.perm[xi & 255] + (yi & 255);
		int b = this.perm[xi + 1 & 255] + (yi & 255);
		double u = fade(xf);
		double v = fade(yf);
		double top = lerp(u, grad2(this.perm[a & 511], xf, yf), grad2(this.perm[b & 511], xf - 1.0, yf));
		double bottom = lerp(u, grad2(this.perm[a + 1 & 511], xf, yf - 1.0), grad2(this.perm[b + 1 & 511], xf - 1.0, yf - 1.0));
		return lerp(v, top, bottom);
	}

	private static double grad3(int hash, double x, double y, double z) {
		int h = hash & 15;
		double u = h < 8 ? x : y;
		double v = h < 4 ? y : h == 12 || h == 14 ? x : z;
		return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
	}

	/** Gradient noise in space, about -1..1. */
	public double at(double x, double y, double z) {
		int xi = (int) Math.floor(x);
		int yi = (int) Math.floor(y);
		int zi = (int) Math.floor(z);
		double xf = x - xi;
		double yf = y - yi;
		double zf = z - zi;
		double u = fade(xf);
		double v = fade(yf);
		double w = fade(zf);
		int a = this.perm[xi & 255] + (yi & 255);
		int aa = this.perm[a & 511] + (zi & 255);
		int ab = this.perm[a + 1 & 511] + (zi & 255);
		int b = this.perm[xi + 1 & 255] + (yi & 255);
		int ba = this.perm[b & 511] + (zi & 255);
		int bb = this.perm[b + 1 & 511] + (zi & 255);
		return lerp(w,
				lerp(v, lerp(u, grad3(this.perm[aa & 511], xf, yf, zf), grad3(this.perm[ba & 511], xf - 1.0, yf, zf)),
						lerp(u, grad3(this.perm[ab & 511], xf, yf - 1.0, zf), grad3(this.perm[bb & 511], xf - 1.0, yf - 1.0, zf))),
				lerp(v, lerp(u, grad3(this.perm[aa + 1 & 511], xf, yf, zf - 1.0), grad3(this.perm[ba + 1 & 511], xf - 1.0, yf, zf - 1.0)),
						lerp(u, grad3(this.perm[ab + 1 & 511], xf, yf - 1.0, zf - 1.0), grad3(this.perm[bb + 1 & 511], xf - 1.0, yf - 1.0, zf - 1.0))));
	}

	/** Octaves of noise on top of each other, about -1..1; {@code scale}: the size of the largest forms in blocks. */
	public double fbm(double x, double y, double scale, int octaves) {
		double sum = 0.0;
		double amplitude = 1.0;
		double total = 0.0;
		double f = 1.0 / scale;

		for (int i = 0; i < octaves; i++) {
			sum += this.at(x * f + i * 17.3, y * f - i * 9.1) * amplitude;
			total += amplitude;
			amplitude *= 0.5;
			f *= 2.03;
		}

		return sum / total;
	}

	/** Sharp ridges, 0..1 (1 on the crests). */
	public double ridge(double x, double y, double scale, int octaves) {
		double sum = 0.0;
		double amplitude = 1.0;
		double total = 0.0;
		double f = 1.0 / scale;

		for (int i = 0; i < octaves; i++) {
			double n = 1.0 - Math.abs(this.at(x * f + i * 31.7, y * f + i * 5.3));
			sum += n * n * amplitude;
			total += amplitude;
			amplitude *= 0.5;
			f *= 2.07;
		}

		return sum / total;
	}

	public static double lerp(double t, double a, double b) {
		return a + (b - a) * t;
	}

	/** 0 below {@code a}, 1 above {@code b}, smooth in between (also with {@code a} above {@code b}). */
	public static double smooth(double a, double b, double v) {
		double t = Math.max(0.0, Math.min(1.0, (v - a) / (b - a)));
		return t * t * (3.0 - 2.0 * t);
	}

	public static double clamp(double v, double lo, double hi) {
		return Math.max(lo, Math.min(hi, v));
	}
}
