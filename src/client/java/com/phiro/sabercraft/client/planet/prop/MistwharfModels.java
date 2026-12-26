package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.Outposts2Tiles;
import com.phiro.sabercraft.client.interior.tiles.UpperTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.client.voyage.craft.Boats;
import com.phiro.sabercraft.planet.prop.CommonProps;
import com.phiro.sabercraft.planet.prop.MistwharfProps;

/** Phase 34: the shapes of {@link com.phiro.sabercraft.planet.prop.MistwharfProps}: what the stilt village is made of. Its small things are in {@link MistwharfThings}. */
final class MistwharfModels {
	/** The families' colours: red, amber, green, teal, blue, violet, rose, white. */
	static final int[] LAMPS = {0xFFFF7450, 0xFFFFBE5C, 0xFFB2EE76, 0xFF72F0DA, 0xFF82B4FF, 0xFFC69CFF, 0xFFFF9CB2, 0xFFFFF4DC};
	private static final int[] BOATS = {0x4E7A78, 0xA8503C, 0xC89A48, 0x5A6C84, 0x7E9A6C, 0xB8B4A6, 0x7A566C, 0x4E7A78};

	private MistwharfModels() {
	}

	static void init() {
		for (int n : new int[] {1, 2, 4}) {
			PropModels.add("mist_rail_" + n, Kit.of(k -> rail(k, n)));
		}

		PropModels.add("mist_bridge", Kit.of(MistwharfModels::bridge));
		PropModels.add("mist_lamp_hung", Kit.of(MistwharfModels::lampHung));
		PropModels.add("mist_lamp_pole", Kit.of(MistwharfModels::lampPole));
		PropModels.add("mist_lamp_wall", Kit.of(MistwharfModels::lampWall));
		PropModels.add("mist_lamp_post", Kit.of(MistwharfModels::lampPost));
		PropModels.add("mist_lamp_deep", Kit.of(MistwharfModels::lampDeep));
		PropModels.add("mist_net_tall", Kit.of(MistwharfModels::netTall));
		PropModels.add("mist_net_deep", Kit.of(MistwharfModels::netDeep));
		PropModels.add("mist_net_dry", Kit.of(MistwharfModels::netDry));
		PropModels.add("mist_gutter_4", Kit.of(MistwharfModels::gutter));
		PropModels.add("mist_boat", Kit.of(MistwharfModels::boat));
		PropModels.add("mist_davit", Kit.of(MistwharfModels::davit));
		PropModels.add("mist_sail_6", Kit.of(k -> sail(k, 6)));
		PropModels.add("mist_sail_4", Kit.of(k -> sail(k, 4)));
		PropModels.add("mist_lift", Kit.of(MistwharfModels::lift));
		PropModels.add("mist_lift_ropes", Kit.of(MistwharfModels::liftRopes));
		PropModels.add("mist_rope_4", Kit.of(k -> k.mat(CommonTiles.ROPE).tube(0.05, 5, false, 0, 0, 0, 0.03, 1.4, 0.02, -0.02, 2.8, 0, 0, 4.1, 0).ball(0, 0.1, 0, 0.1, 6, 4)));
		PropModels.add("mist_brace", Kit.of(MistwharfModels::brace));
		PropModels.add("mist_pulley", Kit.of(MistwharfModels::pulley));
		PropModels.add("mist_bowsprit", Kit.of(MistwharfModels::bowsprit));
		PropModels.add("mist_stern_lamp", Kit.of(MistwharfModels::sternLamp));
		PropModels.add("mist_yard", Kit.of(MistwharfModels::yard));
		PropModels.add("mist_shroud", Kit.of(MistwharfModels::shroud));
		PropModels.add("mist_lantern_tree", Kit.of(MistwharfModels::lanternTree));
		PropModels.add("mist_slide", Kit.of(MistwharfModels::slide));
		PropModels.add("mist_stake", Kit.of(MistwharfModels::stake));
		MistwharfThings.init();
	}

	// --- Walks -----------------------------------------------------------------------------------------

	/** A rail along x at z -0.4: driftwood posts, a rope or a crooked branch above, something different below; what the owners hung on it. */
	private static void rail(Kit k, int n) {
		double z = -0.4;
		double e = n / 2.0;
		int posts = n == 1 ? 2 : n == 2 ? 2 : 3;
		double[] px = new double[posts];
		double[] top = new double[posts];

		for (int i = 0; i < posts; i++) {
			px[i] = -e + 0.1 + (2 * e - 0.2) * i / (posts - 1) + k.r(i, -0.05, 0.05);
			top[i] = k.r(i + 5, 0.98, 1.14);
		}

		k.mat(CommonTiles.BOARD_GREY);

		for (int i = 0; i < posts; i++) {
			// (Its foot is at the edge of the deck.)
			k.bar(px[i], -0.5, z - 0.04, px[i] + k.r(i + 12, -0.03, 0.03), top[i], z + k.r(i + 14, -0.03, 0.02), 0.066, 0.05, 6);
			k.mat(CommonTiles.ROPE).hoop(px[i], top[i] - 0.1, z, 0.062, 0.016, 7, 4, 1).mat(CommonTiles.BOARD_GREY);
		}

		int kind = k.kind(5);

		for (int i = 0; i + 1 < posts; i++) {
			double a = px[i];
			double b = px[i + 1];

			if (kind == 1 || kind == 3) {
				// A branch, bent as it grew.
				double h = k.r(i + 20, -0.05, 0.05);
				k.mat(CommonTiles.WOOD_GREY).tube(0.036, 5, false, a - 0.06, top[i] - 0.06, z, a + (b - a) * 0.35, top[i] - 0.04 + h, z + 0.02, a + (b - a) * 0.7, top[i + 1] - 0.06 - h, z - 0.01, b + 0.06, top[i + 1] - 0.05, z);
			} else {
				k.mat(CommonTiles.ROPE).rope(a, top[i] - 0.08, z, b, top[i + 1] - 0.08, z, 0.05 + k.r(i + 22) * 0.06, 0.03);
			}

			if (kind == 2) {
				k.mat(CommonTiles.BOARD_GREY, 0xFFE8DCC8).beam(a, 0.28, z, b, 0.52, z, 0.03, 0.09).beam(a, 0.6, z + 0.03, b, 0.22, z + 0.03, 0.03, 0.08);
			} else if (kind == 4) {
				double sag = 0.04;
				k.mat(CommonTiles.NET, 0xFFC4B490).scale(0.7).both(true).surface(4, 2, (s, t) -> Kit.p(a + (b - a) * s, 0.92 - 0.84 * t - sag * 4 * s * (1 - s), z + 0.02 * Math.sin(s * 6 + t * 3))).both(false);
			} else {
				k.mat(CommonTiles.ROPE, 0xFFE0D0B0).rope(a, 0.5, z, b, 0.52, z, 0.07, 0.022);
			}
		}

		// What hangs there: a float, a cloth, a coil, a jar.
		if (n > 1) {
			double x = k.r(30, -e + 0.5, e - 0.5);

			switch (k.pick(31, 0, 1, 2, 3, 4, 4, 4)) {
				case 0 -> {
					k.mat(HarbourTiles.GLASS_PORT, Kit.mix(LAMPS[k.pick(32, 0, 1, 2, 3, 4)], 0xFFFFFFFF, 0.45)).ball(x, 0.62, z + 0.12, 0.14, 9, 6);
					k.mat(CommonTiles.ROPE).hoop(x, 0.62, z + 0.12, 0.142, 0.011, 9, 3, 0).hoop(x, 0.62, z + 0.12, 0.142, 0.011, 9, 3, 2).bar(x, 0.76, z + 0.1, x, 0.98, z, 0.012, 0.012, 3);
				}
				case 1 -> k.mat(CommonTiles.CANVAS, k.pick(33, Kit.CLOTHS)).both(true).surface(3, 4, (s, t) -> Kit.p(x - 0.3 + 0.6 * s, t < 0.4 ? 0.7 + 0.32 * t / 0.4 : 1.02 - 0.53 * (t - 0.4) / 0.6, z + (t < 0.4 ? 0.065 - 0.05 * t : -0.05) + 0.015 * Math.sin(s * 9 + t * 2)))
						.both(false);
				case 2 -> k.mat(CommonTiles.ROPE_COIL).both(true).at(x, 0.77, z + 0.03, 0, 4, 0).onSouth(-0.24, -0.24, 0.24, 0.24, 0, 0, 0, 1, 1).end().both(false);
				case 3 -> k.mat(CommonTiles.PAINT, k.pick(34, Kit.PAINTS)).latheAt(x, 0.42, z + 0.16, 8, 0.0, 0, 0.09, 0, 0.12, 0.24, 0.1, 0.24, 0.09, 0.05).mat(CommonTiles.IRON).bow(x - 0.11, 0.66, z + 0.16, x + 0.11, 0.66, z + 0.16, 0, 0.28, -0.14, 0.01, 6, 3);
				default -> {
				}
			}
		}
	}

	/** Planks on two ropes, hand ropes beside them; the same line as the boxes one walks on (MistKit.bridge). */
	private static void bridge(Kit k) {
		double length = CommonProps.spanLength(k.v);
		double rise = CommonProps.spanRise(k.v);
		int style = CommonProps.spanStyle(k.v);
		double sag = length * 0.055;
		double wide = 0.9;
		int n = (int) Math.round(length / 0.27);
		java.util.function.DoubleUnaryOperator y = t -> rise * (t - 0.5) - 4.0 * sag * t * (1.0 - t);
		double slope = 1.0 / n;

		for (int i = 0; i < n; i++) {
			double t = (i + 0.5) / n;
			double x = (t - 0.5) * length;
			float h = com.phiro.sabercraft.planet.Noise.hash(i, style, (int) (length * 8), 440);

			if (h < 0.05F && i > 1 && i < n - 2) {
				continue;
			}

			double tilt = Math.toDegrees(Math.atan2(y.applyAsDouble(t + slope) - y.applyAsDouble(t - slope), 2.0 * length / n));
			double out = (h - 0.5) * 0.12;
			k.at(x, y.applyAsDouble(t), out, (h * 37 % 1 - 0.5) * 5, (h * 91 % 1 - 0.5) * 3, tilt);
			k.mat(h > 0.88F ? CommonTiles.WOOD_PAINTED : CommonTiles.BOARD_GREY, h > 0.88F ? Kit.PAINTS[i % 6] : Kit.shade(0xFFFFFFFF, 0.84 + h * 0.3));
			k.box(-0.115, -0.06, -wide - 0.05, 0.115, 0.0, wide + 0.05, Kit.ALL, 2);
			k.end();
		}

		for (int s = -1; s <= 1; s += 2) {
			int steps = Math.max(4, (int) Math.round(length * 0.9));
			double[] low = new double[(steps + 1) * 3];
			double[] hand = new double[(steps + 1) * 3];

			for (int i = 0; i <= steps; i++) {
				double t = i / (double) steps;
				low[i * 3] = hand[i * 3] = (t - 0.5) * length;
				low[i * 3 + 1] = y.applyAsDouble(t) - 0.09;
				low[i * 3 + 2] = s * (wide - 0.12);
				hand[i * 3 + 1] = y.applyAsDouble(t) + 1.0 - 0.12 * Math.sin(Math.PI * t);
				hand[i * 3 + 2] = s * (wide + 0.12 + 0.05 * Math.sin(t * 9 + s));
			}

			k.mat(CommonTiles.ROPE).tube(0.045, 5, false, low).tube(0.035, 5, false, hand);
			int ties = Math.max(2, (int) Math.round(length / 0.95));
			k.mat(CommonTiles.ROPE, 0xFFE4D2AE);

			for (int i = 1; i < ties; i++) {
				double t = i / (double) ties;
				double x = (t - 0.5) * length;
				double by = y.applyAsDouble(t);
				k.bar(x, by - 0.08, s * (wide - 0.1), x + 0.05, by + 1.0 - 0.12 * Math.sin(Math.PI * t), s * (wide + 0.12), 0.014, 0.014, 3);
			}

			// The posts at both ends.
			for (int e = -1; e <= 1; e += 2) {
				double by = e * rise / 2.0;
				k.mat(CommonTiles.BOARD_GREY).bar(e * (length / 2 + 0.06), by - 0.7, s * (wide + 0.13), e * (length / 2 + 0.12), by + 1.35, s * (wide + 0.15), 0.09, 0.075, 7);
				k.mat(CommonTiles.ROPE).hoop(e * (length / 2 + 0.1), by + 1.0, s * (wide + 0.14), 0.09, 0.026, 8, 4, 1).hoop(e * (length / 2 + 0.1), by + 0.94, s * (wide + 0.14), 0.09, 0.026, 8, 4, 1);
			}

			// Something flutters on one hand rope: rags, shells, small floats.
			if ((style + s + 4) % 3 != 0) {
				for (int i = 1; i < ties * 2; i += 2) {
					double t = i / (double) (ties * 2);
					double hy = y.applyAsDouble(t) + 0.97 - 0.12 * Math.sin(Math.PI * t);
					k.mat(CommonTiles.CANVAS, Kit.CLOTHS[(i + style * 3) % 8]).both(true);
					double x = (t - 0.5) * length;
					k.quad(Kit.p(x - 0.05, hy, s * (wide + 0.13)), Kit.p(x - 0.03, hy - 0.3, s * (wide + 0.17)), Kit.p(x + 0.07, hy - 0.24, s * (wide + 0.19)), Kit.p(x + 0.06, hy, s * (wide + 0.13)), 0, 0, 0.3, 0.8).both(false);
				}
			}
		}
	}

	// --- Lanterns --------------------------------------------------------------------------------------

	/** The lantern itself, its hook at the origin: paper on ribs, a tin hat, a tassel; the light round it. */
	static void skin(Kit k, double size, int colour, int shape) {
		int c = LAMPS[colour];
		double s = size;
		k.mat(CommonTiles.IRON, 0xFFB8A890).hoop(0, -0.05 * s, 0, 0.05 * s, 0.012, 7, 3, 0);
		k.mat(CommonTiles.IRON, 0xFF8A8078).lathe(9, 0.2 * s, -0.18 * s, 0.17 * s, -0.12 * s, 0.05 * s, -0.09 * s, 0, -0.09 * s);
		k.mat(Outposts2Tiles.LAMP_SKIN, c).bright().scale(1.5 * s);

		switch (shape) {
			case 0 -> k.lathe(9, 0.13 * s, -0.78 * s, 0.24 * s, -0.68 * s, 0.29 * s, -0.48 * s, 0.25 * s, -0.27 * s, 0.17 * s, -0.17 * s);
			case 1 -> k.lathe(8, 0.17 * s, -0.86 * s, 0.2 * s, -0.8 * s, 0.2 * s, -0.24 * s, 0.17 * s, -0.17 * s);
			default -> k.lathe(6, 0.1 * s, -0.72 * s, 0.26 * s, -0.3 * s, 0.18 * s, -0.17 * s);
		}

		k.lit();
		k.mat(CommonTiles.IRON, 0xFF8A8078).lathe(8, 0, (shape == 1 ? -0.9 : shape == 0 ? -0.82 : -0.76) * s, 0.15 * s, (shape == 1 ? -0.88 : shape == 0 ? -0.8 : -0.74) * s, 0.16 * s, (shape == 1 ? -0.84 : shape == 0 ? -0.76 : -0.7) * s);
		k.mat(CommonTiles.ROPE, Kit.shade(c, 0.8)).bar(0, -0.73 * s, 0, 0.01, -1.1 * s, 0.01, 0.012, 0.035 * s, 4);
		int glow = c & 0xFFFFFF;

		for (int i = 0; i < 2; i++) {
			k.at(0, -0.48 * s, 0, 45 + i * 90).holo(CommonTiles.GLOW_SPOT, glow, 150).both(true).onSouth(-0.8 * s, -0.8 * s, 0.8 * s, 0.8 * s, 0, 0, 0, 1, 1);
			k.holo(CommonTiles.GLOW_SPOT, glow, 62).onSouth(-1.7 * s, -1.7 * s, 1.7 * s, 1.7 * s, 0.01, 0, 0, 1, 1).both(false).lit().end();
		}
	}

	private static int shape(Kit k) {
		return k.v / 8 % 3;
	}

	private static void lampHung(Kit k) {
		k.mat(CommonTiles.ROPE).bar(0, 1.0 + k.over(0, 0), 0, 0, 0.62, 0, 0.014, 0.014, 3);
		k.at(0, 0.66, 0);
		skin(k, 1.0, k.v & 7, shape(k));
		k.end();
	}

	/** A pole that grew crooked, the lantern on its arm. */
	private static void lampPole(Kit k) {
		double b = k.r(1, -0.05, 0.05);
		k.mat(CommonTiles.WOOD_GREY).tube(0.06, 6, false, 0, -0.1, 0, b, 1.1, 0.02, -b, 2.2, 0.04, 0.0, 2.95, 0.12, 0.02, 3.16, 0.38, 0.0, 3.1, 0.62);
		k.mat(CommonTiles.ROPE).hoop(-b * 0.6, 2.0, 0.035, 0.07, 0.018, 7, 4, 1).hoop(-b * 0.6, 1.95, 0.035, 0.07, 0.018, 7, 4, 1);
		k.mat(CommonTiles.CANVAS, LAMPS[k.v & 7]).both(true).quad(Kit.p(-0.05, 2.0, 0.1), Kit.p(-0.1, 1.55, 0.14), Kit.p(0.04, 1.5, 0.12), Kit.p(0.05, 2.0, 0.1), 0, 0, 0.3, 1).both(false);
		k.at(0, 3.05, 0.58);
		skin(k, 1.1, k.v & 7, shape(k));
		k.end();
	}

	private static void lampWall(Kit k) {
		k.mat(CommonTiles.IRON, 0xFFB0A8A0).box(-0.07, 0.55, -0.5, 0.07, 0.95, -0.46).tube(0.022, 5, false, 0, 0.86, -0.47, 0, 0.98, -0.3, 0, 0.94, -0.12, 0, 0.88, -0.08).bar(0, 0.6, -0.47, 0, 0.93, -0.2, 0.014, 0.014, 4);
		k.at(0, 0.9, -0.08);
		skin(k, 0.85, k.v & 7, shape(k));
		k.end();
	}

	/** On the top of a pole: a short staff, the lantern swinging from its crook. */
	private static void lampPost(Kit k) {
		k.mat(CommonTiles.ROPE).hoop(0, 0.05, 0, 0.28, 0.05, 9, 4, 1);
		k.mat(CommonTiles.WOOD_GREY).tube(0.045, 5, false, -0.1, -0.3, 0, -0.12, 0.7, 0, -0.06, 1.25, 0.02, 0.16, 1.42, 0.04, 0.4, 1.34, 0.05);
		k.at(0.38, 1.32, 0.05);
		skin(k, 1.0, k.v & 7, shape(k));
		k.end();
	}

	/** Over a deck's edge: an arm, a long rope, the lantern down where the fog stands at night (variant >> 3: the rope, in quarter blocks). */
	private static void lampDeep(Kit k) {
		double drop = (k.v >> 3) / 4.0;
		// (Where no post stands behind it, the arm comes up from the edge of the deck.)
		double back = k.reach(0, -0.25, -0.48, 0, 0, -1, 1.3);
		k.mat(CommonTiles.WOOD_GREY);

		double upper = back > 0.05 ? 0.0 : k.reach(0, 0.25, -0.48, 0, 0, -1, 1.6);

		if (back > 0.05) {
			k.bar(0, -0.3, -0.46 - back, 0, 0.62, 0.06, 0.05, 0.035, 6).box(-0.08, -0.45, -0.49 - back, 0.08, -0.12, -0.42 - back);
		} else if (upper > 0.05) {
			k.bar(0, 0.22, -0.46 - upper, 0, 0.62, 0.06, 0.05, 0.035, 6).box(-0.08, 0.06, -0.49 - upper, 0.08, 0.4, -0.42 - upper);
		} else {
			k.bar(0, 0.3, -0.75, 0, 0.62, 0.06, 0.05, 0.035, 6).bar(0, -0.25, -0.5 - back, 0, 0.44, -0.3, 0.03, 0.03, 5);
		}

		k.mat(CommonTiles.ROPE).bar(0, 0.6, 0, 0, -drop, 0, 0.018, 0.018, 4).hoop(0, 0.58, 0.0, 0.05, 0.016, 7, 4, 0);
		k.at(0, -drop + 0.04, 0);
		skin(k, 1.25, k.v & 7, (int) (drop * 4) % 3);
		k.end();
	}

	// --- Nets ------------------------------------------------------------------------------------------

	/** The great comb: 7 long between its masts, 7.4 high, bellied by the wind; a few tears, tied up. */
	private static void netTall(Kit k) {
		double w = 3.5;
		double belly = k.r(1, 0.25, 0.55) * (k.r(2) < 0.5 ? -1 : 1);
		int torn = k.pick(3, -1, -1, 2, 5);
		k.mat(CommonTiles.ROPE).rope(-w - 0.1, 7.9, 0, w + 0.1, 7.9, 0, 0.3, 0.04, 10).rope(-w - 0.1, 0.6, 0, w + 0.1, 0.6, 0, 0.12, 0.035, 10);
		k.rope(-w - 0.1, 5.4, 0, w + 0.1, 5.5, 0, 0.2, 0.02, 8).rope(-w - 0.1, 3.0, 0, w + 0.1, 3.0, 0, 0.2, 0.02, 8);
		k.mat(Outposts2Tiles.FOG_COMB, k.pick(4, 0xFFFFFFFF, 0xFFE4F2EC, 0xFFF2E8D4)).scale(1.7).both(true).surface(14, 12, (a, b) -> {
			double x = -w + 2 * w * a;
			double top = 7.86 - 0.3 * 4 * a * (1 - a);
			double low = 0.64 - 0.12 * 4 * a * (1 - a);
			return Kit.p(x, top + (low - top) * b, belly * Math.sin(Math.PI * a) * Math.sin(Math.PI * b) + 0.05 * Math.sin(a * 17 + b * 5));
		}, (i, j) -> torn > 0 && Math.abs(i - torn * 2) < 1 + (j > 5 && j < 9 ? 1 : 0) && j > 4 && j < 9);
		// What it caught: a veil, denser towards the foot.
		k.glass(CommonTiles.PAINT, 0xDCEFEA, 30).both(true).surface(8, 5, (a, b) -> Kit.p(-w + 2 * w * a, 7.8 - 0.3 * 4 * a * (1 - a) - 7.0 * b, belly * Math.sin(Math.PI * a) * Math.sin(Math.PI * b)));
		k.glass(CommonTiles.PAINT, 0xDCEFEA, 34).both(true).surface(8, 3, (a, b) -> Kit.p(-w + 2 * w * a, 4.4 + 0.5 * Math.sin(a * 8 + k.v) - 3.6 * b, belly * Math.sin(Math.PI * a) * Math.sin(Math.PI * (0.45 + 0.55 * b)) + 0.03));
		k.both(false).lit().both(true);
		// Seams of thicker twine, and pieces of older net sewn in.
		k.mat(CommonTiles.NET, 0xFFB8C8B8).scale(0.6);
		double px = k.r(6, -2.4, 1.2);
		double py = k.r(7, 1.6, 5.0);
		k.surface(3, 3, (a, b) -> Kit.p(px + 1.4 * a, py - 1.5 * b, belly * Math.sin(Math.PI * (px + 1.4 * a + w) / (2 * w)) * Math.sin(Math.PI * (7.8 - py + 1.5 * b) / 7.2) + 0.09)).both(false);

		// Floats along the head rope, drops of light on the threads.
		for (int i = 0; i < 6; i++) {
			double a = (i + 0.7) / 6.4;
			double x = -w + 2 * w * a;
			k.mat(i % 3 == 0 ? HarbourTiles.GLASS_PORT : CommonTiles.PAINT, i % 3 == 0 ? 0xFFBDEBDD : k.pick(20 + i, Kit.PAINTS)).ball(x, 7.93 - 0.3 * 4 * a * (1 - a), 0, 0.13, 7, 5);
		}

		k.mat(CommonTiles.PAINT, 0xFFDDF6F2).bright();

		for (int i = 0; i < 26; i++) {
			double a = k.r(40 + i, 0.05, 0.95);
			double b = k.r(80 + i, 0.05, 0.98);
			double top = 7.86 - 0.3 * 4 * a * (1 - a);
			double y = top + (0.64 - 0.12 * 4 * a * (1 - a) - top) * b;
			double z = belly * Math.sin(Math.PI * a) * Math.sin(Math.PI * b) + 0.05 * Math.sin(a * 17 + b * 5) + (k.r(120 + i) < 0.5 ? 0.012 : -0.012);
			k.ball(-w + 2 * w * a, y, z, 0.022, 4, 3);
		}

		k.lit();
	}

	/** What hangs from its foot into the fog: a darker net with weights and salt. */
	private static void netDeep(Kit k) {
		double w = 3.45;
		double d = 6.4 + k.r(1) * 0.9;
		k.mat(Outposts2Tiles.FOG_COMB_LOW).scale(1.8).both(true).surface(12, 8, (a, b) -> {
			double x = -w + 2 * w * a;
			double pull = 1 - 0.14 * b;
			return Kit.p(x * pull, 1.45 - b * (d + 0.4 * Math.sin(a * 9 + k.v)), 0.3 * Math.sin(a * 6.3 + k.v) * b + 0.12 * Math.sin(a * 21) * b);
		}).both(false);

		for (int i = 0; i < 7; i++) {
			double a = (i + 0.5) / 7;
			double x = (-w + 2 * w * a) * 0.86;
			double z = 0.3 * Math.sin(a * 6.3 + k.v) + 0.12 * Math.sin(a * 21);
			double y = 1.45 - (d + 0.4 * Math.sin(a * 9 + k.v));
			k.mat(CommonTiles.ROCK_SALT).ball(x, y - 0.05, z, 0.12 + k.r(i + 10) * 0.07, 6, 4);
		}
	}

	/** A coarse net hung from beams over 6 blocks to dry, long and in folds (origin: the beam's height). */
	private static void netDry(Kit k) {
		double w = 2.9;
		k.mat(CommonTiles.ROPE).rope(-w, -0.1, 0, w, -0.1, 0, 0.12, 0.035, 8);
		k.mat(k.kind(2) == 0 ? Outposts2Tiles.NET_BIG : CommonTiles.NET, k.kind(2) == 0 ? 0xFFFFFFFF : 0xFFB8C4B0).scale(1.2).both(true).surface(14, 6, (a, b) -> {
			double x = -w + 2 * w * a;
			double fold = Math.sin(a * 24 + k.v);
			return Kit.p(x, -0.12 - 0.12 * 4 * a * (1 - a) - b * (2.1 + 0.5 * Math.sin(a * 5 + k.v)), 0.16 * fold * (0.3 + b));
		}).both(false);

		for (int i = 0; i < 5; i++) {
			k.mat(CommonTiles.PAINT, k.pick(i, Kit.PAINTS)).ball(-w + 0.6 + i * 1.15, -0.2, 0, 0.1, 7, 4);
		}
	}

	/** Half a pipe under a net, falling to one side, with the drops that run along it. */
	private static void gutter(Kit k) {
		k.mat(CommonTiles.PIPE, k.pick(1, Kit.PAINTS)).both(true).at(0, 0.5, 0.35, 0, 0, -2.2).surface(5, 4, (a, b) -> Kit.p(-1.95 + 3.9 * a, -Math.sin(Math.PI * b) * 0.1, -0.11 + 0.22 * b)).end().both(false);
		k.mat(CommonTiles.WATER_DARK, 0xFFB0E0DC).at(0, 0.45, 0.35, 0, 0, -2.2).box(-1.9, -0.01, -0.08, 1.93, 0.0, 0.08, Kit.UP).end();
		k.mat(CommonTiles.IRON);

		for (int i = 0; i < 3; i++) {
			double x = -1.5 + i * 1.5;
			k.bar(x, 0.55 - x * 0.038, 0.22, x, 1.0, 0.45, 0.013, 0.013, 4).bar(x, 0.55 - x * 0.038, 0.47, x, 1.0, 0.45, 0.013, 0.013, 4);
		}

		k.mat(CommonTiles.PAINT, 0xFFDDF6F2).bright();

		for (int i = 0; i < 4; i++) {
			k.ball(-1.97, 0.4 - i * 0.16, 0.35, 0.018, 4, 3);
		}

		k.lit();
	}

	// --- Boats -----------------------------------------------------------------------------------------

	private static void boat(Kit k) {
		boolean afloat = (k.v & 8) != 0;
		Boats.fogboat(k.b, 0.0F, afloat, 2, k.v * 0.7F, k.v * 5.0F % 11.0F - 5.0F, BOATS[k.v & 7]);
		k.lit();
		// The slings and the two falls up to the davits.
		double up = afloat ? 4.5 : 3.7;

		for (int s = -1; s <= 1; s += 2) {
			double z = s * 2.3;
			double w = s < 0 ? 0.98 : 0.68;
			double rail = s < 0 ? 0.95 : 1.12;

			if (afloat) {
				k.mat(CommonTiles.ROPE).rope(-w, rail, z, 0.0, up, z, 0.5, 0.03, 8);
				continue;
			}

			k.mat(CommonTiles.ROPE).tube(0.032, 5, false, -w, rail, z, -0.05, 2.1, z, 0.05, 2.1, z, w, rail, z);
			k.mat(CommonTiles.IRON).hoop(0, 2.2, z, 0.08, 0.022, 8, 4, 0);
			k.mat(CommonTiles.ROPE).bar(-0.04, 2.25, z, -0.04, up, z, 0.024, 0.024, 4).bar(0.04, 2.25, z, 0.04, up, z, 0.024, 0.024, 4);
		}
	}

	/** A davit at a jetty's edge: the boat hangs 2.3 before it (+z). */
	private static void davit(Kit k) {
		k.mat(CommonTiles.IRON, 0xFFC8D0D0).lathe(8, 0.24, 0, 0.24, 0.08, 0.15, 0.14, 0.13, 0.3);
		k.mat(CommonTiles.PIPE, 0xFFB86A4C).tube(0.085, 7, false, 0, 0.1, 0, 0, 2.2, 0, 0, 3.0, 0.3, 0, 3.36, 1.0, 0, 3.3, 1.8, 0, 3.05, 2.3);
		k.mat(CommonTiles.IRON).bar(0, 1.9, 0, 0, 3.0, 1.1, 0.03, 0.03, 5).hoop(0, 2.98, 2.3, 0.1, 0.03, 9, 4, 0);
		k.mat(CommonTiles.WOOD_BROWN).at(0, 2.86, 2.3).box(-0.07, -0.1, -0.09, 0.07, 0.12, 0.09).end();
		// The winch at hand's height, its rope up to the block.
		k.mat(HarbourTiles.WIRE_DRUM).at(0, 0.95, 0.16, 0, 0, 90).lathe(8, 0.0, -0.17, 0.1, -0.17, 0.1, 0.17, 0, 0.17).end();
		k.mat(CommonTiles.IRON).box(-0.2, 0.8, 0.05, 0.2, 0.84, 0.09).box(-0.2, 1.06, 0.05, 0.2, 1.1, 0.09).box(-0.2, 0.75, 0.05, -0.16, 1.15, 0.28).box(0.16, 0.75, 0.05, 0.2, 1.15, 0.28).bar(0.2, 0.95, 0.16, 0.34, 0.95, 0.16, 0.02, 0.02, 5).bar(0.34, 0.95, 0.16, 0.34, 1.2, 0.2, 0.02, 0.02, 5);
		k.mat(CommonTiles.ROPE).tube(0.022, 4, false, 0, 1.05, 0.18, 0, 2.6, 0.55, 0, 3.12, 1.4, 0, 2.95, 2.25);
	}

	// --- Sails, ropes, the lift ------------------------------------------------------------------------

	private static final int[] CLOTH = {0xFFE8C8A0, 0xFFC87850, 0xFFB8C8BC, 0xFFD8B070, 0xFFF0E8D8, 0xFF9CB4A8, 0xFFCF9A80, 0xFFE8E0D0};

	/** An old sail spread as a roof, n x n, on four leaning poles and one in the middle; the origin is its corners' height. */
	private static void sail(Kit k, int n) {
		double e = n / 2.0;
		int c = CLOTH[k.v & 7];
		double deep = (k.v >> 3) / 4.0;
		double[] up = {k.r(2, 0, 0.5), k.r(3, -0.3, 0.1), k.r(4, 0.1, 0.6), k.r(5, -0.4, 0)};
		k.mat(Outposts2Tiles.SAIL_OLD, c).scale(2.2).both(true).surface(12, 12, (a, b) -> {
			double x = -e + 2 * e * a;
			double z = -e + 2 * e * b;
			double corners = (up[0] * (1 - a) + up[1] * a) * (1 - b) + (up[2] * (1 - a) + up[3] * a) * b;
			// The edges curve inwards between the corners, the cloth hangs between them.
			double ix = 1 - 0.13 * 4 * b * (1 - b);
			double iz = 1 - 0.13 * 4 * a * (1 - a);
			double r = Math.hypot(a - 0.5, b - 0.5) * 2;
			return Kit.p(x * ix, corners - 0.35 * 16 * a * (1 - a) * b * (1 - b) + 0.95 * Math.exp(-r * r * 5) + 0.04 * Math.sin(a * 13 + b * 4), z * iz);
		}).both(false);
		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < 4; i++) {
			double x = (i % 2 == 0 ? -1 : 1) * e;
			double z = (i < 2 ? -1 : 1) * e;
			k.ball(x, up[i], z, 0.07, 6, 4);

			if (deep > 0.0) {
				double lean = k.r(i + 10, -0.12, 0.12);
				k.bar(x, up[i], z, x * 1.05, up[i] + 0.12, z * 1.05, 0.024, 0.024, 4);
				k.mat(CommonTiles.WOOD_GREY).bar(x * 1.09 + lean, -deep, z * 1.09 - lean, x * 1.05, up[i] + 0.34, z * 1.05, 0.07, 0.05, 6);
				k.mat(CommonTiles.ROPE).hoop(x * 1.05, up[i] + 0.12, z * 1.05, 0.062, 0.02, 7, 4, 1);
			}
		}

		if (deep > 0.0) {
			k.mat(CommonTiles.WOOD_GREY).bar(0.04, -deep, 0, 0, 0.66, 0, 0.075, 0.055, 7).mat(CommonTiles.ROPE).hoop(0, 0.5, 0, 0.066, 0.02, 7, 4, 1);
		}
	}

	/** A pole stuck slanting between boards, a rope's eye on its top (the origin). */
	private static void stake(Kit k) {
		double deep = (k.v >> 3) / 4.0;
		k.mat(CommonTiles.WOOD_GREY).bar(k.r(1, -0.2, 0.2), -deep, k.r(2, -0.2, 0.2), 0, 0.2, 0, 0.075, 0.055, 7);
		k.mat(CommonTiles.ROPE).hoop(0, 0.0, 0, 0.066, 0.022, 7, 4, 1).hoop(0, 0.05, 0, 0.066, 0.02, 7, 4, 1);
	}

	/** The lantern tree: two old wheels on a mast, from them the lanterns of all families, no two hung alike; a bench round its foot. */
	private static void lanternTree(Kit k) {
		k.mat(UpperTiles.RIB).bar(0, 0, 0, 0.03, 5.9, 0.02, 0.17, 0.1, 9).bar(0.03, 5.85, 0.02, 0.03, 6.1, 0, 0.02, 0.016, 5);
		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < 5; i++) {
			k.hoop(0, 1.5 + i * 0.05, 0, 0.165, 0.026, 10, 4, 1);
		}

		// The wheels lie flat, their handles stand out.
		double[][] wheels = {{3.75, 1.5, 8, 0}, {4.95, 0.85, 5, 20}};

		for (double[] w : wheels) {
			int n = (int) w[2];
			k.mat(CommonTiles.WOOD_BROWN).hoop(0, w[0], 0, w[1] * 0.78, 0.055, 24, 6, 1).hoop(0, w[0], 0, w[1] * 0.3, 0.045, 14, 5, 1);
			k.lathe(10, 0.2, w[0] - 0.12, 0.24, w[0] - 0.08, 0.24, w[0] + 0.08, 0.18, w[0] + 0.12);

			for (int i = 0; i < n; i++) {
				double a = Math.toRadians(w[3] + 360.0 * i / n);
				double x = Math.cos(a);
				double z = Math.sin(a);
				k.mat(CommonTiles.WOOD_BROWN).bar(x * 0.15, w[0], z * 0.15, x * w[1] * 1.08, w[0], z * w[1] * 1.08, 0.036, 0.03, 6).ball(x * w[1] * 1.1, w[0], z * w[1] * 1.1, 0.05, 6, 4);
				double drop = (n == 8 ? 0.16 : 0.1) + k.r(i + n, 0.0, 0.42);
				double r = w[1] * 0.98;
				k.mat(CommonTiles.ROPE).bar(x * r, w[0], z * r, x * r, w[0] - drop, z * r, 0.013, 0.013, 4);
				k.at(x * r, w[0] - drop + 0.02, z * r, i * 47);
				skin(k, n == 8 ? 0.95 : 0.68, n == 8 ? i : (i * 3 + 1) % 8, (i + n) % 3);
				k.end();
			}
		}

		// Ropes from the mast's top to the lower wheel; a painted gull turns on the top.
		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < 8; i += 2) {
			double a = Math.toRadians(45 * i);
			k.rope(0, 5.6, 0, Math.cos(a) * 1.15, 3.78, Math.sin(a) * 1.15, 0.12, 0.016, 5);
		}

		k.at(0.03, 5.98, 0, k.r(40, 0, 360)).mat(CommonTiles.PAINT, 0xFFF4EEE0).both(true).quad(Kit.p(-0.42, 0.1, 0), Kit.p(-0.08, 0.02, 0), Kit.p(0.0, 0.3, 0), Kit.p(-0.3, 0.34, 0), 0, 0, 1, 1)
				.quad(Kit.p(-0.08, 0.02, 0), Kit.p(0.36, 0.14, 0), Kit.p(0.3, 0.24, 0), Kit.p(0.0, 0.3, 0), 0, 0, 1, 1).mat(CommonTiles.PAINT, 0xFFD88040)
				.quad(Kit.p(0.34, 0.15, 0), Kit.p(0.5, 0.17, 0), Kit.p(0.5, 0.19, 0), Kit.p(0.31, 0.22, 0), 0, 0, 1, 1).both(false).end();

		// The bench: eight boards on stumps, each from another boat; cushions, a knife's marks.
		for (int i = 0; i < 8; i++) {
			double a = 45 * i;
			k.at(0, 0, 0, a);
			k.mat(CommonTiles.WOOD_PAINTED, Kit.PAINTS[(i * 5 + 1) % Kit.PAINTS.length]).bev(-0.47, 0.38, 0.72, 0.47, 0.45, 1.16, 0.02);
			k.mat(CommonTiles.WOOD_GREY).bar(0.4, 0, 0.94, 0.4, 0.38, 0.94, 0.07, 0.07, 6);

			if (i % 3 == 1) {
				k.mat(CommonTiles.CANVAS, Kit.CLOTHS[(i * 3) % 8]).bev(-0.26, 0.45, 0.76, 0.2, 0.52, 1.12, 0.03);
			}

			k.end();
		}
	}

	/** The children's slide, made of a boat's side: 4 down over 5.4, out to +z; three trestles, a bucket of sand's worth of wear. */
	private static void slide(Kit k) {
		k.both(true);

		for (int s = 0; s < 3; s++) {
			int part = s;
			k.mat(CommonTiles.WOOD_PAINTED, new int[] {0xFFC05A44, 0xFFE8DCC0, 0xFF4E8A86}[s]).scale(1.6).surface(6, 5, (a, b) -> {
				double u = -1 + 2 * a;
				double t = (part + b) / 3.0;
				return Kit.p(u * 0.46, MistwharfProps.slide(t) + 0.30 * u * u * u * u, -2.7 + 5.4 * t);
			});
		}

		// Worn bright in the middle.
		k.mat(CommonTiles.PAINT, 0xFFE9E0CC).scale(1.0).surface(2, 14, (a, b) -> Kit.p(-0.13 + 0.26 * a, MistwharfProps.slide(b) + 0.012, -2.7 + 5.4 * b)).both(false);
		k.mat(CommonTiles.WOOD_GREY);

		for (int s = -1; s <= 1; s += 2) {
			double[] rim = new double[3 * 13];

			for (int i = 0; i <= 12; i++) {
				rim[i * 3] = s * 0.47;
				rim[i * 3 + 1] = MistwharfProps.slide(i / 12.0) + 0.31;
				rim[i * 3 + 2] = -2.7 + 5.4 * i / 12.0;
			}

			k.tube(0.04, 5, false, rim);

			for (double t : new double[] {0.16, 0.42}) {
				k.bar(s * 0.62, 0, -2.7 + 5.4 * t, s * 0.4, MistwharfProps.slide(t) + 0.05, -2.7 + 5.4 * t, 0.06, 0.05, 6);
			}
		}

		for (double t : new double[] {0.16, 0.42}) {
			k.beam(-0.55, MistwharfProps.slide(t) * 0.45, -2.7 + 5.4 * t, 0.55, MistwharfProps.slide(t) * 0.52, -2.7 + 5.4 * t, 0.05, 0.09).beam(-0.45, MistwharfProps.slide(t) - 0.06, -2.7 + 5.4 * t, 0.45, MistwharfProps.slide(t) - 0.06, -2.7 + 5.4 * t, 0.07, 0.09);
		}
	}
	/** The lift's floor, 4 x 4, with its rail and its bell. */
	private static void lift(Kit k) {
		for (int i = 0; i < 12; i++) {
			k.mat(i % 5 == 3 ? CommonTiles.WOOD_BROWN : CommonTiles.BOARD_GREY).board(-1.98 + i * 0.33, -0.08, -1.96, -1.67 + i * 0.33, 0.0, 1.96);
		}

		k.mat(CommonTiles.WOOD_TAR).box(-1.98, -0.24, -1.7, 1.98, -0.08, -1.5).box(-1.98, -0.24, 1.5, 1.98, -0.08, 1.7);
		k.mat(CommonTiles.BOARD_GREY);

		for (int s = -1; s <= 1; s += 2) {
			for (int e = -1; e <= 1; e += 2) {
				k.bar(e * 1.85, 0, s * 1.85, e * 1.85, 1.05, s * 1.85, 0.07, 0.06, 6);
			}

			k.box(-1.85, 0.95, s * 1.85 - 0.04, 1.85, 1.04, s * 1.85 + 0.04).box(-1.85, 0.45, s * 1.85 - 0.03, 1.85, 0.53, s * 1.85 + 0.03);
		}

		k.box(-1.89, 0.95, -1.85, -1.81, 1.04, 1.85).box(-1.88, 0.45, -1.85, -1.82, 0.53, 1.85);
		k.mat(HarbourTiles.BRONZE).at(-1.7, 0.92, -1.6).lathe(9, 0.12, -0.24, 0.09, -0.16, 0.07, -0.04, 0, 0).end();
		k.mat(CommonTiles.IRON).bar(-1.7, 0.9, -1.6, -1.7, 1.0, -1.84, 0.016, 0.016, 5);
	}

	/** The four falls from the lift's corners up to the wheel in its roof. */
	private static void liftRopes(Kit k) {
		k.mat(CommonTiles.ROPE);

		for (int s = -1; s <= 1; s += 2) {
			for (int e = -1; e <= 1; e += 2) {
				k.bar(e * 1.85, 1.0, s * 1.85, 0.12 * e, 4.6, 0.12 * s, 0.03, 0.03, 4);
			}
		}

		k.mat(CommonTiles.IRON).hoop(0, 4.7, 0, 0.14, 0.04, 10, 5, 0);
		k.mat(CommonTiles.ROPE).bar(0, 4.8, 0, 0, 6.9, 0, 0.045, 0.045, 5);
		k.mat(CommonTiles.WOOD_BROWN).at(0, 6.9, 0, 0, 0, 90).lathe(12, 0.0, -0.1, 0.42, -0.1, 0.36, -0.04, 0.36, 0.04, 0.42, 0.1, 0, 0.1).end();
	}

	/** Two poles crossed between stilts, tied with rope: 4 to 6 wide, 6 high (variant & 3: the width), from the origin down. */
	private static void brace(Kit k) {
		double w = 2.0 + (k.v & 3) * 0.5;
		double a = k.r(1, -0.4, 0.4);
		k.mat(CommonTiles.WOOD_TAR, 0xFFD8D0C4).tube(0.11, 6, false, -w, 0.2, 0.18, 0, -3.0 + a * 0.3, 0.22, w, -6.0 + a, 0.18).tube(0.1, 6, false, w, 0.0, -0.18, 0, -3.0, -0.2, -w, -5.8 - a, -0.18);
		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < 3; i++) {
			k.hoop(0, -2.95 - i * 0.07, 0.01, 0.26, 0.035, 9, 4, 1);
		}
	}

	/** A block on a beam's end, its rope hanging down with a hook. */
	private static void pulley(Kit k) {
		k.mat(CommonTiles.IRON).hoop(0, 0.85, 0, 0.07, 0.02, 8, 4, 0);
		k.mat(CommonTiles.WOOD_BROWN).bev(-0.09, 0.42, -0.14, 0.09, 0.8, 0.14, 0.04);
		k.mat(CommonTiles.ROPE).bar(0, 0.5, 0.13, 0, -5.4, 0.16, 0.026, 0.026, 4).tube(0.024, 4, false, 0, 0.5, -0.13, 0.02, -2.2, -0.2, 0.0, -4.2, -0.6, 0.05, -5.0, -1.2);
		k.mat(CommonTiles.IRON).bow(0, -5.42, 0.16, 0.16, -5.55, 0.16, 0, -0.35, 0, 0.026, 7, 4);
	}

	// --- The ship --------------------------------------------------------------------------------------

	/** The spar over the bow, 7 long, a little upwards, with its net and a torn small sail. */
	private static void bowsprit(Kit k) {
		k.mat(UpperTiles.RIB).bar(0, -0.6, -1.4, 0, 2.6, 6.8, 0.26, 0.13, 8);
		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < 4; i++) {
			double t = 0.25 + i * 0.2;
			k.hoop(0, -0.6 + 3.2 * t, -1.4 + 8.2 * t, 0.25 - i * 0.02, 0.035, 9, 4, 2);
		}

		for (int s = -1; s <= 1; s += 2) {
			k.rope(s * 1.7, -0.9, -1.6, 0, 2.2, 5.9, 0.5, 0.035, 8);
			k.mat(Outposts2Tiles.NET_BIG).scale(1.2).both(true);
			int side = s;
			k.surface(6, 2, (a, b) -> {
				double t = 0.1 + 0.8 * a;
				double out = side * 1.55 * (1 - t) * b;
				return Kit.p(out, -0.6 + 3.2 * t - 0.25 - 0.9 * b * (1 - t) - 0.3 * Math.sin(b * Math.PI), -1.4 + 8.2 * t);
			}).both(false).mat(CommonTiles.ROPE);
		}

		k.at(0, 2.55, 6.7);
		skin(k, 1.3, 1, 0);
		k.end();
	}

	/** The great lantern over the stern. */
	private static void sternLamp(Kit k) {
		k.mat(CommonTiles.IRON, 0xFFB8A888).tube(0.06, 6, false, 0, 0, -0.5, 0, 0.9, -0.42, 0, 1.3, 0).lathe(8, 0.03, 1.28, 0.3, 1.3, 0.34, 1.36, 0.1, 1.42);
		k.mat(CommonTiles.LAMP_WARM).bright().lathe(8, 0.24, 1.42, 0.38, 2.2, 0.3, 2.3).lit();
		k.mat(HarbourTiles.BRONZE);

		for (int i = 0; i < 8; i++) {
			double a = Math.PI * 2 * i / 8;
			k.beam(Math.cos(a) * 0.25, 1.4, Math.sin(a) * 0.25, Math.cos(a) * 0.39, 2.22, Math.sin(a) * 0.39, 0.035, 0.035);
		}

		k.lathe(8, 0.44, 2.2, 0.44, 2.28, 0.26, 2.5, 0.12, 2.56, 0.12, 2.68, 0.18, 2.74, 0, 2.96);

		for (int i = 0; i < 2; i++) {
			k.at(0, 1.85, 0, 45 + i * 90).holo(CommonTiles.GLOW_SPOT, 0xFFC070, 150).both(true).onSouth(-1.3, -1.3, 1.3, 1.3, 0, 0, 0, 1, 1).both(false).lit().end();
		}
	}

	/** A yard across the mast (along x, 11 long), its sail furled and tied, one corner hanging loose. */
	private static void yard(Kit k) {
		double w = 5.5;
		k.mat(UpperTiles.RIB).bar(-w, 0, 0, 0, 0.05, 0, 0.09, 0.15, 7).bar(0, 0.05, 0, w, 0, 0, 0.15, 0.09, 7);
		k.mat(Outposts2Tiles.SAIL_OLD, 0xFFD8B890).scale(1.4).surface(20, 7, (a, b) -> {
			double lon = -Math.PI * 2 * b;
			double x = -w * 0.94 + w * 1.88 * a;
			double pinch = 0.24 + 0.09 * Math.abs(Math.sin(a * Math.PI * 7));
			return Kit.p(x, -0.28 + Math.sin(lon) * pinch * 0.9, 0.06 + Math.cos(lon) * pinch);
		});
		k.mat(CommonTiles.ROPE);

		for (int i = 0; i <= 7; i++) {
			k.hoop(-w * 0.94 + w * 1.88 * i / 7, -0.16, 0.03, 0.3, 0.025, 9, 4, 0);
		}

		k.mat(Outposts2Tiles.SAIL_OLD, 0xFFD8B890).scale(1.6).both(true).surface(5, 6, (a, b) -> Kit.p(w * 0.35 + w * 0.55 * a * (1 - 0.45 * b), -0.4 - b * (2.6 - a * 0.9), 0.1 + 0.35 * Math.sin(b * 2.4 + a) * b)).both(false);
		k.mat(CommonTiles.ROPE).rope(-w, 0, 0, 0, 4.6, 0, 0.15, 0.028, 6).rope(w, 0, 0, 0, 4.6, 0, 0.15, 0.028, 6);
	}

	/** Shrouds: from the bulwark up to the mast 5 blocks inwards (-z) and 7.6 up, with their rungs. */
	private static void shroud(Kit k) {
		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < 4; i++) {
			double x = -1.05 + i * 0.7;
			k.bar(x, 0, 0, x * 0.3, 7.6, -5.0, 0.032, 0.03, 4);
			k.mat(CommonTiles.WOOD_BROWN).ball(x, 0.16, -0.06, 0.09, 7, 4).mat(CommonTiles.ROPE);
		}

		for (int j = 1; j < 15; j++) {
			double t = j / 15.0;
			double w = 1.05 * (1 - 0.7 * t);
			k.rope(-w, 7.6 * t, -5.0 * t, w, 7.6 * t, -5.0 * t, 0.05, 0.018, 3);
		}
	}
}
