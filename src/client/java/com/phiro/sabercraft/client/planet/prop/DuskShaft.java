package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.ImperialTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/**
 * Phase 34: what lies between the station's uppermost room and its reactor: a hatch of eight segments (one in the floor up there, one in the floor of the great
 * hall), the lever that releases them, the pipe that runs down through the hall in five pieces, and the stand the core is taken from. Each of them is a prop
 * (as it stands) and can be drawn while it moves ({@link #moving}), in exactly the same shape.
 */
public final class DuskShaft {
	/** The hatch's clear width, and the pipe's (its pieces slide into one another: each is a little narrower than the one above). */
	private static final double OPEN = 1.93;
	private static final double BIG = 2.0;
	private static final int WHITE = 0xFFF3F3EE;
	private static final int PLATE = 0xFF8C939C;
	private static final int STEEL = 0xFFB9C0C8;
	private static final int[] HEAT = {0xFFFFE9C8, 0xFFFFD49A, 0xFFFFB56A, 0xFFFF8E44, 0xFFFF6A2C};

	private DuskShaft() {
	}

	static void init() {
		// 0: shut, 1: open, 2: only its frame (the segments are on their way).
		PropModels.add("dusk_iris", Kit.of(k -> {
			frame(k, k.v == 0 ? 0 : 1);

			if (k.v != 2) {
				segments(k, k.v == 1 ? 1.0 : 0.0);
			}
		}));
		PropModels.add("dusk_conduit", Kit.of(k -> panel(k, k.kind(5))));
		// 0: as it was, 1: pulled, 2: without its lever.
		PropModels.add("dusk_release", Kit.of(k -> {
			post(k, k.v != 0);

			if (k.v != 2) {
				lever(k, k.v == 1 ? 1.0 : 0.0);
			}
		}));
		// 0: the core in it, 1: empty, 2: empty and without its claws.
		PropModels.add("dusk_core", Kit.of(k -> {
			stand(k, k.v == 0);

			if (k.v != 2) {
				claws(k, k.v == 1 ? 1.0 : 0.0);
			}

			if (k.v == 0) {
				core(k);
			}
		}));
	}

	/** {@code segments}, {@code lever}, {@code claws}: how far it is (0..1); {@code pipe:n}: the piece n as a whole. */
	public static void moving(MeshBuilder b, String what, float way) {
		Kit k = new Kit(b, 0);

		switch (what) {
			case "segments" -> segments(k, way);
			case "lever" -> lever(k, way);
			case "claws" -> claws(k, way);
			default -> {
				if (what.startsWith("pipe:")) {
					int n = Math.clamp(what.charAt(5) - '0', 0, 4);

					for (int i = 0; i < 8; i++) {
						k.at(0, 0, 0, i * 45.0).at(0, 0, BIG);
						panel(new Kit(b, n), n);
						k.end().end();
					}
				}
			}
		}
	}

	// --- The hatch -----------------------------------------------------------------------------------

	/** A ring of steel set into the floor: stripes of warning paint, lamps, bolts; its throat goes down through the floor. */
	private static void frame(Kit k, int open) {
		k.mat(ImperialTiles.ARMOUR_DARK, 0xFFB4BAC4).lathe(32, 3.16, -0.02, 3.1, 0.05, 2.62, 0.07);
		k.mat(CommonTiles.STEEL, PLATE).lathe(32, 2.62, 0.07, 2.58, 0.1, 2.5, 0.1);
		k.mat(CommonTiles.HAZARD).scale(0.5).lathe(32, 2.5, 0.1, 2.06, 0.1);
		k.mat(CommonTiles.STEEL, STEEL).lathe(32, 2.06, 0.1, OPEN + 0.03, 0.1, OPEN, 0.06, OPEN, -1.02);
		// Seen from below: the same ring under the ceiling.
		k.mat(ImperialTiles.ARMOUR_DARK, 0xFF9AA2AC).lathe(32, OPEN, -1.02, 2.5, -1.06, 3.0, -1.0);

		for (int i = 0; i < 16; i++) {
			k.at(0, 0, 0, i * 22.5);
			k.mat(CommonTiles.STEEL, 0xFF6C727A).box(-0.045, 0.055, 2.82, 0.045, 0.085, 2.91, Kit.ALL);

			if (i % 4 == 2) {
				k.mat(ImperialTiles.ARMOUR_DARK).box(-0.17, 0.09, 2.5, 0.17, 0.14, 2.72);
				k.mat(HarbourTiles.LENS_LIGHT, open == 0 ? 0xFFFFC26A : 0xFFFF4A2E).bright().box(-0.12, 0.1, 2.53, 0.12, 0.155, 2.69).lit();
			}

			k.end();
		}
	}

	/** The eight segments; {@code open}: how far they have gone back under the ring. */
	private static void segments(Kit k, double open) {
		double out = open * 1.86;
		double half = Math.toRadians(22.5);

		for (int i = 0; i < 8; i++) {
			// (They turn a little as they go, like the blades of a shutter.)
			k.at(0, 0, 0, i * 45.0 + open * 14.0).at(0, 0, out);
			double top = -0.03 - 0.035 * (i % 2) * Math.min(1.0, open * 8.0);

			if (open < 1.0) {
				k.mat(ImperialTiles.ARMOUR_DARK, i % 2 == 0 ? 0xFFE2E6EC : 0xFFCDD3DB).scale(1.4);
				wedge(k, top, 0.0, 2.02, half, true);
				k.mat(CommonTiles.STEEL, 0xFF7C838C);
				wedge(k, top - 0.16, 0.0, 2.02, half, false);
				// The edges that come apart.
				k.mat(CommonTiles.STEEL, 0xFFD6DCE2);

				for (int s = -1; s <= 1; s += 2) {
					double x = Math.sin(half) * 2.02 * s;
					double z = Math.cos(half) * 2.02;
					k.both(true).quad(Kit.p(0, top, 0), Kit.p(0, top - 0.16, 0), Kit.p(x, top - 0.16, z), Kit.p(x, top, z), 0, 0, 1, 0.2).both(false).lit();
				}

				// A rib along its middle, a mark at its tip, a lit seam.
				k.mat(CommonTiles.STEEL, 0xFF8A9098).box(-0.05, top, 0.62, 0.05, top + 0.022, 1.86);
				k.mat(CommonTiles.HAZARD).scale(0.5);
				double t = 0.56;
				k.quad(Kit.p(-Math.tan(half) * 0.3, top + 0.004, 0.3), Kit.p(-Math.tan(half) * t, top + 0.004, t), Kit.p(Math.tan(half) * t, top + 0.004, t), Kit.p(Math.tan(half) * 0.3, top + 0.004, 0.3), 0, 0, 0.5, 0.25);
			} else {
				// Only their tips look out from under the ring.
				k.mat(CommonTiles.STEEL, 0xFFD6DCE2).box(-0.07, top - 0.16, 0.0, 0.07, top, 0.2);
			}

			k.end().end();
		}
	}

	private static void wedge(Kit k, double y, double near, double far, double half, boolean up) {
		k.surface(4, 4, (a, b) -> {
			double r = near + (far - near) * (up ? b : 1.0 - b);
			double t = (a - 0.5) * 2.0 * half;
			double reach = r / Math.cos(t) * Math.cos(half);
			return Kit.p(Math.sin(t) * reach, y, Math.cos(t) * reach);
		});
	}

	// --- The lever -----------------------------------------------------------------------------------

	private static void post(Kit k, boolean released) {
		k.mat(ImperialTiles.ARMOUR_DARK).bev(-0.14, 0.0, -0.12, 0.14, 0.1, 0.12, 0.02);
		k.mat(CommonTiles.STEEL, PLATE).bev(-0.07, 0.1, -0.06, 0.07, 0.84, 0.06, 0.015);
		k.mat(ImperialTiles.ARMOUR_DARK).bev(-0.13, 0.82, -0.15, 0.13, 1.06, 0.13, 0.03);
		k.mat(CommonTiles.HAZARD).scale(0.4).box(-0.132, 0.85, -0.1, 0.132, 0.9, 0.08, Kit.SIDES);
		k.mat(HarbourTiles.LENS_LIGHT, released ? 0xFFFF4A2E : 0xFF7FE8C8).bright().box(-0.03, 1.055, 0.03, 0.03, 1.08, 0.09).lit();
	}

	/** Pulled towards -z and down. Its grip is 0.36 from its hinge (0, 1.0, 0). */
	private static void lever(Kit k, double way) {
		k.at(0, 1.0, 0, 0, 24.0 - 94.0 * way, 0);
		k.mat(CommonTiles.STEEL, STEEL).box(-0.165, -0.03, -0.022, -0.135, 0.36, 0.022).box(0.135, -0.03, -0.022, 0.165, 0.36, 0.022);
		k.mat(CommonTiles.STEEL, 0xFFC8452E).bar(-0.17, 0.36, 0, 0.17, 0.36, 0, 0.027, 0.027, 8);
		k.mat(CommonTiles.STEEL, 0xFF6C727A).bar(-0.18, 0, 0, 0.18, 0, 0, 0.045, 0.045, 8);
		k.end();
	}

	// --- The pipe ------------------------------------------------------------------------------------

	/** An eighth of a piece, 4 high; +z points out, its foot's middle lies {@link #BIG} from the axis. Each piece deeper is a little narrower, and its light a little hotter. */
	private static void panel(Kit k, int n) {
		double half = Math.toRadians(22.5);
		double in = 1.94 - 0.05 * n;
		double out = in + 0.1;
		k.mat(n % 2 == 0 ? ImperialTiles.ARMOUR_DARK : ImperialTiles.ARMOUR, n % 2 == 0 ? 0xFFC6CCD4 : 0xFF7D858F).scale(2);
		round(k, in, -0.06, 4.04, half, false);
		k.mat(ImperialTiles.ARMOUR_DARK, 0xFFAFB6C0).scale(2);
		round(k, out, -0.06, 4.04, half, true);
		// Its lips, a collar where the next one slides out of it.
		k.mat(CommonTiles.STEEL, STEEL);
		lip(k, in - 0.015, out + 0.05, -0.08, 0.16, half);
		lip(k, in - 0.015, out + 0.03, 3.9, 4.04, half);
		k.mat(CommonTiles.HAZARD).scale(0.5);
		round(k, out + 0.055, -0.04, 0.12, half, true);
		// Inside: a ring of light in the middle of each, a rail down which it runs.
		k.mat(HarbourTiles.LENS_LIGHT, HEAT[n]).bright();
		round(k, in - 0.02, 1.9, 2.06, half, false);
		k.lit();
		k.mat(CommonTiles.STEEL, 0xFF8A9098).box(-0.06, -0.06, in - 0.07 - BIG, 0.06, 4.04, in + 0.02 - BIG);
		// Outside: ribs, and a cable on every second one.
		k.mat(CommonTiles.STEEL, 0xFF868D96).box(-0.05, 0.16, out - 0.02 - BIG, 0.05, 3.9, out + 0.045 - BIG);

		for (int i = 0; i < 2; i++) {
			k.mat(HarbourTiles.LENS_LIGHT, HEAT[n]).bright().box(-0.34 + i * 0.56, 1.2, out - BIG - 0.03, -0.22 + i * 0.56, 2.8, out + 0.012 - BIG).lit();
		}
	}

	private static void round(Kit k, double r, double y0, double y1, double half, boolean outside) {
		k.surface(4, 4, (a, b) -> {
			double t = (outside ? a - 0.5 : 0.5 - a) * 2.0 * half;
			return Kit.p(Math.sin(t) * r, y1 + (y0 - y1) * b, Math.cos(t) * r - BIG);
		});
	}

	private static void lip(Kit k, double in, double out, double y0, double y1, double half) {
		round(k, in, y0, y1, half, false);
		round(k, out, y0, y1, half, true);
		k.surface(4, 1, (a, b) -> Kit.p(Math.sin((a - 0.5) * 2 * half) * (in + (out - in) * b), y1, Math.cos((a - 0.5) * 2 * half) * (in + (out - in) * b) - BIG));
		k.surface(4, 1, (a, b) -> Kit.p(Math.sin((a - 0.5) * 2 * half) * (out + (in - out) * b), y0, Math.cos((a - 0.5) * 2 * half) * (out + (in - out) * b) - BIG));
	}

	// --- The stand and the core ------------------------------------------------------------------------

	/** What holds the core: a white foot, a copper cup, pipes that lead into the floor. */
	private static void stand(Kit k, boolean full) {
		k.mat(ImperialTiles.SHELL, WHITE).lathe(20, 0.42, 0, 0.42, 0.08, 0.2, 0.2, 0.16, 0.74, 0.32, 0.86, 0.32, 0.92, 0.19, 0.94);
		k.mat(HomeTiles.COPPER).lathe(16, 0.21, 0.93, 0.21, 1.0, 0.17, 1.02, 0.14, 1.0, 0.1, 0.95, 0.0, 0.93);
		// Its contacts at the bottom of the cup: they glow on for a while.
		k.mat(ImperialTiles.CHARGE_GLOW, full ? 0xFFE8FFFA : 0xFFFF9A5C).bright().lathe(10, 0.07, 0.945, 0.05, 0.955, 0.0, 0.955).lit();

		for (int i = 0; i < 3; i++) {
			k.at(0, 0, 0, i * 120);
			k.mat(CommonTiles.CABLES, 0xFF5B6670).tube(0.028, 6, false, 0, 0.9, 0.24, 0, 0.7, 0.3, 0, 0.3, 0.27, 0, 0.12, 0.36, 0, 0.02, 0.44);
			k.mat(HomeTiles.COPPER).latheAt(0, 0.03, 0.44, 8, 0.055, 0, 0.055, 0.05, 0.03, 0.07);
			k.end();
		}

		// A ring of lamps round the cup: calm while it is full.
		k.mat(HarbourTiles.LENS_LIGHT, full ? 0xFF9FF2E4 : 0xFFFF4A2E).bright();

		for (int i = 0; i < 8; i++) {
			k.at(0, 0, 0, 22.5 + i * 45).box(-0.022, 0.925, 0.245, 0.022, 0.945, 0.285).end();
		}

		k.lit();
	}

	/** Four claws that reach over the core's foot; {@code open}: folded back. */
	private static void claws(Kit k, double open) {
		for (int i = 0; i < 4; i++) {
			k.at(0, 0, 0, i * 90).at(0, 0.96, 0.205, 0, 62.0 * open, 0);
			k.mat(CommonTiles.STEEL, STEEL).beam(0, 0, 0, 0, 0.1, -0.008, 0.05, 0.024).beam(0, 0.095, -0.006, 0, 0.13, -0.085, 0.045, 0.022);
			k.mat(HomeTiles.COPPER).bar(-0.035, 0, 0, 0.035, 0, 0, 0.02, 0.02, 6);
			k.end().end();
		}
	}

	/** The middle of the core over the stand's foot, as it sits in its cup. */
	public static final double CORE_UP = 1.135;

	/** The same that she carries afterwards (figure/Things: core): a copper cage, glass, and light in it. */
	private static void core(Kit k) {
		double y = CORE_UP;
		k.mat(HomeTiles.COPPER).lathe(12, 0.0, y - 0.17, 0.075, y - 0.17, 0.125, y - 0.135, 0.115, y - 0.11, 0.0, y - 0.11);
		k.lathe(8, 0.0, y + 0.235, 0.03, y + 0.235, 0.016, y + 0.27, 0.0, y + 0.27);

		for (int i = 0; i < 4; i++) {
			double x = Math.cos(Math.PI * (0.25 + i * 0.5));
			double z = Math.sin(Math.PI * (0.25 + i * 0.5));
			k.bar(x * 0.115, y - 0.12, z * 0.115, x * 0.145, y + 0.04, z * 0.145, 0.009, 0.009, 5).bar(x * 0.145, y + 0.04, z * 0.145, x * 0.105, y + 0.17, z * 0.105, 0.009, 0.009, 5)
					.bar(x * 0.105, y + 0.17, z * 0.105, x * 0.02, y + 0.24, z * 0.02, 0.009, 0.009, 5);
		}

		k.mat(ImperialTiles.CHARGE_GLOW, 0xFFE8FFFA).bright().lathe(10, 0.0, y - 0.04, 0.03, y - 0.04, 0.062, y + 0.02, 0.03, y + 0.08, 0.0, y + 0.08).lit();
		k.holo(ImperialTiles.NODE_GLOW, 0xA8F4EA, 100).both(true).onSouth(-0.34, y - 0.36, 0.34, y + 0.36, 0, 0, 0, 1, 1).onEast(-0.34, y - 0.36, 0.34, y + 0.36, 0, 0, 0, 1, 1).both(false).lit();
		k.glass(ImperialTiles.SHELL, 0xDDF4F0, 52).lathe(12, 0.1, y - 0.11, 0.132, y + 0.04, 0.095, y + 0.17, 0.02, y + 0.24).lit();
	}
}
