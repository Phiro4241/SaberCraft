package com.phiro.sabercraft.test.preview;

import com.phiro.sabercraft.planet.Noise;

/** Development tool: a plain sky, light and fog for {@link PlanetPreview} (the game's own is richer). */
final class Sky {
	final double day;
	final double dusk;
	final double tide;
	final boolean fog;
	final float[] zenith;
	final float[] horizon;

	Sky(double hour, double tide, boolean fog) {
		double sun = Math.sin((hour - 6.0) / 12.0 * Math.PI);
		this.day = Noise.smooth(-0.12, 0.35, sun);
		this.dusk = Noise.smooth(0.42, 0.05, Math.abs(sun));
		this.tide = tide;
		this.fog = fog;
		this.zenith = mix(new float[] {0.03F, 0.045F, 0.10F}, new float[] {0.36F, 0.55F, 0.66F}, this.day);
		float[] h = mix(new float[] {0.07F, 0.10F, 0.17F}, new float[] {0.86F, 0.83F, 0.74F}, this.day);
		this.horizon = mix(h, new float[] {0.93F, 0.58F, 0.38F}, this.dusk * 0.7);
	}

	static float[] mix(float[] a, float[] b, double t) {
		return new float[] {(float) (a[0] + (b[0] - a[0]) * t), (float) (a[1] + (b[1] - a[1]) * t), (float) (a[2] + (b[2] - a[2]) * t)};
	}

	/** Brightness of a surface by its light levels. */
	float light(float sky, float block) {
		float s = curve(sky) * (float) (0.13 + 0.87 * this.day);
		return Math.min(1.0F, Math.max(0.035F, Math.max(s, curve(block)) + 0.25F * Math.min(s, curve(block))));
	}

	private static float curve(float level) {
		float v = Math.max(0.0F, Math.min(15.0F, level)) / 15.0F;
		return v / (4.0F - 3.0F * v) * 0.88F + v * 0.12F;
	}

	float[] at(double pitch) {
		return mix(this.horizon, this.zenith, Noise.smooth(-0.02, 0.55, pitch));
	}
}
