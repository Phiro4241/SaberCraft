package com.phiro.sabercraft.client.planet;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: what of a thing of the planet shines by itself, read from its shape: where the middle of it is (its own space), what colour it has and how large it is (square
 * blocks). For {@link Shine}, so that every flame, lamp and screen lights what stands beside it without anybody listing them.
 */
record Glow(float x, float y, float z, int colour, float area) {
	private static final Glow NONE = new Glow(0.0F, 0.0F, 0.0F, 0, 0.0F);
	private static final Map<String, Glow> KNOWN = new ConcurrentHashMap<>();
	/** (As in MeshBuilder's fullBright.) */
	private static final int FULL = 1;

	static Glow of(OsmaraMap.Prop prop) {
		String key = prop.type().id + " " + prop.variant();
		Glow known = KNOWN.get(key);

		if (known == null) {
			known = measure(prop);
			KNOWN.put(key, known);
		}

		return known;
	}

	/** Air that glows, and what only marks a way: it lights nothing. */
	private static boolean dull(String id) {
		return id.equals("mist") || id.equals("oq_mist") || id.equals("oq_ray") || id.startsWith("motes") || id.startsWith("light_ray") || id.startsWith("light_beam") || id.startsWith("choir_inlay") || id.startsWith("clock_")
				|| id.equals("harbour_board") || id.startsWith("w_race_stake") || id.startsWith("dusk_waves") || id.startsWith("door_frame") || id.startsWith("sign_");
	}

	/** (A flame is white paint here: its picture has the colour.) */
	private static int warm(String id) {
		if (id.startsWith("stove") || id.startsWith("campfire") || id.startsWith("oq_stove") || id.equals("kiln") || id.equals("cooker") || id.startsWith("smoke_rack") || id.startsWith("stall_burnt")) {
			return 0xFF9A4A;
		}

		if (id.startsWith("holo") || id.contains("screen") || id.contains("console") || id.contains("terminal") || id.contains("monitor") || id.startsWith("machine") || id.startsWith("vending")) {
			return 0xA6D8FF;
		}

		return id.contains("flood") || id.startsWith("fort_") || id.startsWith("dusk_") || id.equals("med_bed") || id.equals("wall_strip") ? 0xDCE8FF : 0xFFB878;
	}

	private static Glow measure(OsmaraMap.Prop prop) {
		String id = prop.type().id;

		if (dull(id)) {
			return NONE;
		}

		// Area, middle (x, y, z), colour (r, g, b), its share.
		double[] sum = new double[8];
		MeshBuilder b = new MeshBuilder((layer, p, nx, ny, nz, colours, lightMode, fixedLight, anim, samples) -> {
			if (lightMode != FULL || layer == MeshBuilder.Layer.LIGHT) {
				return;
			}

			double ax = p[5] - p[0];
			double ay = p[6] - p[1];
			double az = p[7] - p[2];
			double bx = p[15] - p[0];
			double by = p[16] - p[1];
			double bz = p[17] - p[2];
			double cx = ay * bz - az * by;
			double cy = az * bx - ax * bz;
			double cz = ax * by - ay * bx;
			double area = Math.sqrt(cx * cx + cy * cy + cz * cz);
			int c = colours[0];
			int d = colours[2];
			double alpha = ((c >>> 24) + (d >>> 24)) / 510.0;
			double red = ((c >> 16 & 255) + (d >> 16 & 255)) / 510.0;
			double green = ((c >> 8 & 255) + (d >> 8 & 255)) / 510.0;
			double blue = ((c & 255) + (d & 255)) / 510.0;
			double much = area * alpha * Math.max(red, Math.max(green, blue));

			if (much <= 0.0) {
				return;
			}

			sum[0] += much;

			for (int i = 0; i < 3; i++) {
				sum[1 + i] += much * (p[i] + p[5 + i] + p[10 + i] + p[15 + i]) / 4.0;
			}

			sum[4] += much * red;
			sum[5] += much * green;
			sum[6] += much * blue;
		});

		try {
			PropModels.draw(b, prop);
		} catch (RuntimeException e) {
			return NONE;
		}

		double all = sum[0];

		if (all < (id.contains("candle") || id.contains("lamp") || id.contains("lantern") || id.equals("altar") || id.startsWith("stove") || id.contains("wreck_glow") ? 0.0015 : 0.04)) {
			return NONE;
		}

		double most = Math.max(sum[4], Math.max(sum[5], sum[6]));
		int colour = (int) (sum[4] / most * 255.0) << 16 | (int) (sum[5] / most * 255.0) << 8 | (int) (sum[6] / most * 255.0);

		if ((colour >> 16 & 255) > 235 && (colour >> 8 & 255) > 235 && (colour & 255) > 225) {
			colour = warm(id);
		}

		// (A shaft of light shines where it falls.)
		return new Glow((float) (sum[1] / all), id.startsWith("light_shaft") ? 0.8F : (float) (sum[2] / all), (float) (sum[3] / all), colour, (float) all);
	}

	boolean none() {
		return this.area <= 0.0F;
	}
}
