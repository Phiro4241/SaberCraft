package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.TechTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.prop.CommonProps;

/** Phase 34: pipes, cables, vents, engines, consoles, masts. */
final class CommonMachines {
	/** The paints of pipes by their style 0..7. */
	private static final int[] PIPES = {0xFFB88060, Kit.GREY, Kit.TEAL, Kit.RED, Kit.OCHRE, Kit.SALT, 0xFF7A7470, Kit.SEA};

	private CommonMachines() {
	}

	static void init() {
		for (int n : new int[] {1, 2, 4}) {
			PropModels.add("pipe_" + n, Kit.of(k -> {
				pipeRun(k.at(0, 0.5, -0.32), PIPES[k.v & 7], n, 0.1);
				k.end();
			}));
			PropModels.add("pipe_up_" + n, Kit.of(k -> {
				pipeRun(k.at(0, n / 2.0, -0.32, 0, 0, 90), PIPES[k.v & 7], n, 0.1);
				k.end();
			}));
			PropModels.add("cable_" + n, Kit.of(k -> {
				cableRun(k.at(0, 0.5, -0.5), n);
				k.end();
			}));
			PropModels.add("cable_up_" + n, Kit.of(k -> {
				cableRun(k.at(0, n / 2.0, -0.5, 0, 0, 90), n);
				k.end();
			}));
		}

		PropModels.add("pipe_bend", Kit.of(CommonMachines::pipeBend));
		PropModels.add("pipe_valve", Kit.of(CommonMachines::pipeValve));
		PropModels.add("span_pipe", Kit.of(CommonMachines::spanPipe));
		PropModels.add("junction_box", Kit.of(CommonMachines::junctionBox));
		PropModels.add("vent_wall", Kit.of(CommonMachines::ventWall));
		PropModels.add("vent_roof", Kit.of(CommonMachines::ventRoof));
		PropModels.add("exhaust", Kit.of(CommonMachines::exhaust));
		PropModels.add("fan_wall", Kit.of(CommonMachines::fanWall));
		PropModels.add("air_unit", Kit.of(CommonMachines::airUnit));
		PropModels.add("generator", Kit.of(CommonMachines::generator));
		PropModels.add("machine_block", Kit.of(CommonMachines::machineBlock));
		PropModels.add("machine_tall", Kit.of(CommonMachines::machineTall));
		PropModels.add("console", Kit.of(CommonMachines::console));
		PropModels.add("antenna", Kit.of(CommonMachines::antenna));
		PropModels.add("dish", Kit.of(CommonMachines::dish));
		PropModels.add("power_pole", Kit.of(CommonMachines::powerPole));
		PropModels.add("water_tank", Kit.of(CommonMachines::waterTank));
		PropModels.add("scrap_heap", Kit.of(k -> scrapHeap(k, 0.9, 0.55, 7)));
		PropModels.add("scrap_big", Kit.of(k -> scrapHeap(k, 2.0, 1.3, 16)));
	}

	// --- Pipes -----------------------------------------------------------------------------------------

	/** A pipe of a length along x round the origin, with collars at its ends and clamps to the wall behind it. */
	private static void pipeRun(Kit k, int paint, double length, double r) {
		double x = length / 2;
		k.mat(CommonTiles.PIPE, paint).bar(-x, 0, 0, x, 0, 0, r, r, 9);
		k.mat(CommonTiles.IRON, 0xFFE0D8D0);

		for (int s = -1; s <= 1; s += 2) {
			k.bar(s * x - s * 0.05, 0, 0, s * x, 0, 0, r * 1.35, r * 1.35, 9);
		}

		int clamps = Math.max(1, (int) Math.round(length / 1.6));

		for (int i = 0; i < clamps; i++) {
			double cx = -x + length * (i + 0.5) / clamps + 0.06;
			k.box(cx - 0.03, -r * 1.12, -0.18, cx + 0.03, r * 1.12, r * 1.12, Kit.ALL, 1);
		}

		// Rust or lime running from a joint.
		if (k.r(3) < 0.5) {
			k.mat(CommonTiles.RUST).bar(x - 0.35, 0, 0, x - 0.2, 0, 0, r * 1.02, r * 1.02, 9);
		}
	}

	/** A corner: variant 0 from the west up, 1 from the east up, 2 from the west down, 3 from the east down; +4 per paint. */
	private static void pipeBend(Kit k) {
		int way = k.v & 3;
		double sx = (way & 1) == 0 ? -1 : 1;
		double sy = way < 2 ? 1 : -1;
		double z = -0.32;
		k.mat(CommonTiles.PIPE, PIPES[k.v >> 2 & 7]).tube(0.1, 9, false, sx * 0.5, 0.5, z, sx * 0.24, 0.5, z, sx * 0.1, 0.5 + sy * 0.04, z, sx * 0.03, 0.5 + sy * 0.12, z, 0, 0.5 + sy * 0.26, z, 0,
				0.5 + sy * 0.5, z);
		k.mat(CommonTiles.IRON, 0xFFE0D8D0).bar(sx * 0.27, 0.5, z, sx * 0.22, 0.5, z, 0.135, 0.135, 9).bar(0, 0.5 + sy * 0.23, z, 0, 0.5 + sy * 0.28, z, 0.135, 0.135, 9);
		k.bar(sx * 0.5, 0.5, z, sx * 0.45, 0.5, z, 0.135, 0.135, 9).bar(0, 0.5 + sy * 0.45, z, 0, 0.5 + sy * 0.5, z, 0.135, 0.135, 9);
	}

	/** One block of pipe with a hand wheel, or a dial (odd variants of the paint's number). */
	private static void pipeValve(Kit k) {
		int paint = PIPES[k.v & 7];
		k.at(0, 0.5, -0.32);
		pipeRun(k, paint, 1, 0.1);
		k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.85)).ball(0, 0, 0, 0.17, 0.15, 0.15, 9, 5, -90, 90);
		k.mat(CommonTiles.STEEL).bar(0, 0, 0.1, 0, 0, 0.3, 0.03, 0.025, 6);

		if ((k.v >> 3 & 1) == 0) {
			k.mat(CommonTiles.PAINT, Kit.RED).hoop(0, 0, 0.3, 0.16, 0.02, 10, 5, 2);

			for (int i = 0; i < 4; i++) {
				k.at(0, 0, 0.3, 0, 0, i * 90 + 20).box(0, -0.013, -0.01, 0.155, 0.013, 0.01).end();
			}
		} else {
			k.mat(CommonTiles.STEEL).bar(0, 0, 0.24, 0, 0, 0.32, 0.13, 0.13, 10);
			k.mat(CommonTiles.GAUGES).quarter((k.v >> 4) & 3, -0.115, -0.115, 0.115, 0.115, 0.323);
		}

		k.end();
	}

	/** A pipe between two points in the open, with a ball at its joints (see {@code CommonProps.span}). */
	private static void spanPipe(Kit k) {
		double l = CommonProps.spanLength(k.v) / 2;
		double h = CommonProps.spanRise(k.v) / 2;
		int style = CommonProps.spanStyle(k.v);
		double r = style >= 8 ? 0.16 : 0.09;
		int paint = PIPES[style & 7];
		k.mat(CommonTiles.PIPE, paint);
		k.bar(-l, -h, 0, l, h, 0, r, r, 9).ball(-l, -h, 0, r * 1.25, 9, 6).ball(l, h, 0, r * 1.25, 9, 6);
		double n = Math.hypot(l, h);
		k.mat(CommonTiles.IRON, 0xFFE0D8D0);

		for (int s = -1; s <= 1; s += 2) {
			double t = (n - r * 1.6) / n * s;
			double u = (n - r * 1.6 - 0.05) / n * s;

			if (n > r * 3) {
				k.bar(l * u, h * u, 0, l * t, h * t, 0, r * 1.36, r * 1.36, 9);
			}
		}
	}

	private static void cableRun(Kit k, double length) {
		double x = length / 2;
		int kind = k.kind(3);

		if (kind == 0) {
			// A flat duct of cables under straps.
			k.mat(CommonTiles.CABLES).box(-x, -0.09, 0, x, 0.09, 0.05, Kit.SOUTH | Kit.UP | Kit.DOWN, 0);
		} else {
			for (int i = 0; i < (kind == 1 ? 3 : 2); i++) {
				double y = 0.07 - i * 0.065;
				double w = k.r(i, 0.018, 0.028);
				k.mat(CommonTiles.PAINT, new int[] {0xFF46484C, 0xFF9A4634, 0xFF3E6A6C, 0xFFB08A3E}[(i + k.v / 3) % 4]);
				int n = Math.max(2, (int) (length * 2));
				double[] at = new double[(n + 1) * 3];

				for (int j = 0; j <= n; j++) {
					at[j * 3] = -x + length * j / n;
					at[j * 3 + 1] = y - (j % 2 == 1 ? 0.025 + 0.02 * k.r(j + i * 9) : 0);
					at[j * 3 + 2] = 0.035;
				}

				k.tube(w, 5, false, at);
			}
		}

		k.mat(CommonTiles.STEEL);

		for (int i = 0; i < Math.max(1, length); i++) {
			double cx = -x + (i + 0.5) * length / Math.max(1, length) + 0.2;
			k.box(cx - 0.025, -0.13, 0, cx + 0.025, 0.13, 0.07);
		}
	}

	/** The harbour's switch boxes: shut with a warning, open with its breakers, or with a lamp that says it runs. */
	private static void junctionBox(Kit k) {
		int kind = k.kind(3);
		int paint = k.pick(1, 0xFFB9BCB4, 0xFF9CBCAE, 0xFFD8BC80, Tech.SAND);
		k.mat(TechTiles.ENAMEL, paint).bev(-0.26, 0.2, -0.5, 0.26, 0.86, -0.3, 0.02, Kit.ALL);

		if (kind == 1) {
			k.mat(TechTiles.BREAKERS).onSouth(-0.23, 0.23, 0.23, 0.83, -0.297, 0, 0, 1, 1);
			k.mat(TechTiles.ENAMEL, paint).at(-0.26, 0, -0.29, -110).box(0, 0.21, 0, 0.5, 0.85, 0.02).end();
			k.mat(CommonTiles.CABLES).tube(0.013, 4, false, 0.1, 0.4, -0.29, 0.14, 0.2, -0.2, 0.05, 0.05, -0.22);
		} else {
			k.mat(TechTiles.HATCH, Kit.shade(paint, 1.06)).onSouth(-0.24, 0.22, 0.24, 0.84, -0.297, 0.05, 0.05, 0.95, 0.95);
			k.mat(TechTiles.STICKERS).onSouth(-0.18, 0.64, -0.02, 0.76, -0.294, 0.03, 0.06, 0.47, 0.42);
			Tech.dot(k, kind == 2 ? Tech.TEAL : Tech.AMBER, kind == 2 ? Tech.SWELLS : Tech.SLOW, 0.17, 0.75, -0.294, 0.022);
			k.mat(TechTiles.GRAPHITE).box(0.17, 0.36, -0.3, 0.2, 0.48, -0.262);
		}

		k.mat(TechTiles.GRAPHITE);

		for (int i = 0; i < 3; i++) {
			k.tube(0.024, 5, false, -0.14 + i * 0.13, 0.84, -0.44, -0.14 + i * 0.13, 1.0, -0.46);
		}

		k.tube(0.03, 5, false, 0, 0.22, -0.43, 0, 0.0, -0.45);
	}

	// --- Air ---------------------------------------------------------------------------------------------

	private static void ventWall(Kit k) {
		int kind = k.kind(3);
		int paint = k.pick(1, 0xFFFFFFFF, Kit.TEAL, Kit.OCHRE, Kit.GREY);

		if (kind == 2) {
			// A round one.
			k.at(0, 0.5, -0.5, 0, 90, 0);
			k.mat(CommonTiles.PIPE, paint).lathe(12, 0.42, 0, 0.42, 0.06, 0.34, 0.09, 0.34, 0.03).mat(CommonTiles.PAINT, 0xFF3A3C3E).disc(0, 0.03, 0, 0.34, 12, true);
			k.end();
			k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.9));

			for (int i = 0; i < 5; i++) {
				double y = 0.26 + i * 0.12;
				double w = Math.sqrt(0.33 * 0.33 - (y - 0.5) * (y - 0.5));
				k.at(0, y, -0.45, 0, 28, 0).box(-w, -0.05, -0.008, w, 0.05, 0.008).end();
			}

			return;
		}

		double h = kind == 1 ? 0.32 : 0.45;
		k.mat(CommonTiles.PAINT, paint).bev(-0.45, 0.5 - h, -0.5, 0.45, 0.5 + h, -0.4, 0.025, Kit.ALL);
		k.mat(CommonTiles.PAINT, 0xFF34363A).onSouth(-0.37, 0.58 - h, 0.37, 0.42 + h, -0.397, 0, 0, 1, 1);
		k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.94));
		int n = (int) (h * 14);

		for (int i = 0; i < n; i++) {
			double y = 0.6 - h + (2 * h - 0.18) * i / (n - 1);
			boolean bent = i == n / 2 && k.r(5) < 0.5;
			k.at(0, y, -0.36, 0, 38, bent ? 5 : 0).box(-0.37, -0.045, -0.007, 0.37, 0.045, 0.007).end();
		}

		k.mat(CommonTiles.RUST);

		for (int i = 0; i < 4; i++) {
			double x = (i & 1) == 0 ? -0.41 : 0.41;
			double y = 0.5 + ((i & 2) == 0 ? -1 : 1) * (h - 0.04);
			k.box(x - 0.018, y - 0.018, -0.4, x + 0.018, y + 0.018, -0.385);
		}
	}

	/** On a roof: a mushroom cap, a turning ball of blades, a square cowl. */
	private static void ventRoof(Kit k) {
		int kind = k.kind(3);
		int paint = k.pick(1, Kit.GREY, 0xFFFFFFFF, Kit.TEAL, 0xFFC09070);

		switch (kind) {
			case 0 -> {
				k.mat(CommonTiles.IRON).lathe(10, 0.32, 0, 0.32, 0.05, 0.22, 0.09);
				k.mat(CommonTiles.PIPE, paint).lathe(10, 0.2, 0.05, 0.2, 0.62);
				k.lathe(12, 0.2, 0.56, 0.42, 0.6, 0.42, 0.66, 0.36, 0.76, 0.18, 0.84, 0, 0.86);
			}
			case 1 -> {
				k.mat(CommonTiles.IRON).lathe(10, 0.3, 0, 0.3, 0.05, 0.2, 0.09);
				k.mat(CommonTiles.PIPE, paint).lathe(10, 0.2, 0.05, 0.2, 0.42, 0.26, 0.45);
				k.mat(CommonTiles.PAINT, 0xFF3C3E42).lathe(8, 0.2, 0.45, 0.2, 0.8);
				k.mat(CommonTiles.STEEL).both(true);

				for (int i = 0; i < 12; i++) {
					k.at(0, 0.45, 0, i * 30);
					k.surface(1, 4, (a, b) -> {
						double r = 0.16 + 0.19 * Math.sin(Math.PI * (0.18 + 0.7 * b));
						double q = (a - 0.4) * 0.5;
						return Kit.p(Math.cos(q) * r, 0.42 - b * 0.42, Math.sin(q) * r);
					}).end();
				}

				k.both(false).mat(CommonTiles.PAINT, paint).lathe(10, 0.22, 0.85, 0.2, 0.89, 0, 0.93);
			}
			default -> {
				k.mat(CommonTiles.PAINT, paint).bev(-0.36, 0, -0.3, 0.36, 0.1, 0.3, 0.02).box(-0.28, 0.1, -0.22, 0.28, 0.5, 0.22, Kit.SIDES, 1);
				k.mat(CommonTiles.LOUVRE, paint).onSouth(-0.24, 0.14, 0.24, 0.46, 0.224, 0, 0, 1, 1).onNorth(-0.24, 0.14, 0.24, 0.46, -0.224, 0, 0, 1, 1);
				k.mat(CommonTiles.CORRUGATED, paint);
				k.quad(Kit.p(-0.4, 0.72, 0), Kit.p(-0.4, 0.5, 0.34), Kit.p(0.4, 0.5, 0.34), Kit.p(0.4, 0.72, 0), 0, 0, 0.8, 0.4);
				k.quad(Kit.p(0.4, 0.72, 0), Kit.p(0.4, 0.5, -0.34), Kit.p(-0.4, 0.5, -0.34), Kit.p(-0.4, 0.72, 0), 0, 0, 0.8, 0.4);
				k.b.twoSided(true);
				k.quad(Kit.p(0.4, 0.72, 0), Kit.p(0.4, 0.5, 0.34), Kit.p(0.4, 0.5, -0.34), Kit.p(0.4, 0.72, 0), 0, 0, 0.6, 0.3);
				k.quad(Kit.p(-0.4, 0.72, 0), Kit.p(-0.4, 0.5, -0.34), Kit.p(-0.4, 0.5, 0.34), Kit.p(-0.4, 0.72, 0), 0, 0, 0.6, 0.3);
				k.quad(Kit.p(-0.4, 0.5, 0.34), Kit.p(-0.4, 0.5, -0.34), Kit.p(0.4, 0.5, -0.34), Kit.p(0.4, 0.5, 0.34), 0, 0, 0.8, 0.6);
				k.b.twoSided(false);
			}
		}

		k.spot(CommonTiles.DIRT, 0xFFFFFFFF, 0.05, 0.008, 0.05, 1.1);
	}

	/** A stove's or engine's pipe out of a wall and up, 2.4 high, with a cap; sooty. */
	private static void exhaust(Kit k) {
		int kind = k.kind(3);
		int paint = k.pick(1, 0xFF8A8078, 0xFFB08868, Kit.GREY);
		k.mat(CommonTiles.PIPE, paint);

		if (kind == 0) {
			k.tube(0.13, 9, false, 0, 0.5, -0.5, 0, 0.5, -0.2, 0, 0.56, -0.06, 0, 0.7, 0, 0, 2.2, 0);
			k.mat(CommonTiles.IRON).at(0, 0.5, -0.5, 0, 90, 0).lathe(9, 0.24, 0, 0.24, 0.03, 0.14, 0.05).end();
			k.box(-0.17, 1.5, -0.5, -0.13, 1.54, 0.0).box(0.13, 1.5, -0.5, 0.17, 1.54, 0.0).lathe(9, 0.17, 1.48, 0.17, 1.56, 0.13, 1.56);
		} else {
			k.mat(CommonTiles.IRON).lathe(9, 0.28, 0, 0.26, 0.08, 0.15, 0.12);
			k.mat(CommonTiles.PIPE, paint).lathe(9, 0.13, 0.05, 0.13, 2.2);

			if (kind == 2) {
				k.at(0.36, 0, 0.1).lathe(8, 0.09, 0.0, 0.09, 1.6, 0.13, 1.64, 0.13, 1.72, 0, 1.76).end();
			}
		}

		k.mat(CommonTiles.IRON).lathe(9, 0.13, 1.2, 0.16, 1.22, 0.16, 1.28, 0.13, 1.3);
		k.mat(CommonTiles.IRON, 0xFF606060).lathe(9, 0.132, 1.95, 0.134, 2.2);

		for (int i = 0; i < 3; i++) {
			double a = i * 2.1;
			k.beam(Math.cos(a) * 0.11, 2.18, Math.sin(a) * 0.11, Math.cos(a) * 0.14, 2.34, Math.sin(a) * 0.14, 0.02, 0.012);
		}

		k.lathe(9, 0.0, 2.3, 0.25, 2.3, 0.23, 2.34, 0, 2.46);
	}

	private static void fanWall(Kit k) {
		int paint = k.pick(1, Kit.GREY, Kit.TEAL, Kit.OCHRE, 0xFFFFFFFF);
		k.mat(CommonTiles.PAINT, paint);

		// A square frame with a round hole.
		for (int i = 0; i < 16; i++) {
			double a = Math.PI * 2 * i / 16;
			double b = Math.PI * 2 * (i + 1) / 16;
			double qa = 0.46 / Math.max(Math.abs(Math.cos(a)), Math.abs(Math.sin(a)));
			double qb = 0.46 / Math.max(Math.abs(Math.cos(b)), Math.abs(Math.sin(b)));
			double z = -0.3;
			k.quad(Kit.p(Math.cos(b) * qb, 0.5 + Math.sin(b) * qb, z), Kit.p(Math.cos(b) * 0.38, 0.5 + Math.sin(b) * 0.38, z), Kit.p(Math.cos(a) * 0.38, 0.5 + Math.sin(a) * 0.38, z),
					Kit.p(Math.cos(a) * qa, 0.5 + Math.sin(a) * qa, z), 0.1, 0.1, 0.4, 0.3);
			k.quad(Kit.p(Math.cos(a) * 0.38, 0.5 + Math.sin(a) * 0.38, z), Kit.p(Math.cos(b) * 0.38, 0.5 + Math.sin(b) * 0.38, z), Kit.p(Math.cos(b) * 0.38, 0.5 + Math.sin(b) * 0.38, -0.5),
					Kit.p(Math.cos(a) * 0.38, 0.5 + Math.sin(a) * 0.38, -0.5), 0.5, 0.1, 0.7, 0.3);
		}

		k.box(-0.46, 0.04, -0.5, 0.46, 0.96, -0.3, Kit.EAST | Kit.WEST | Kit.UP | Kit.DOWN);
		k.mat(CommonTiles.PAINT, 0xFF2C2E32).onSouth(-0.4, 0.1, 0.4, 0.9, -0.485, 0, 0, 1, 1);
		k.mat(CommonTiles.STEEL).both(true).at(0, 0.5, -0.4, 0, 0, k.r(2, 0, 70));

		for (int i = 0; i < 5; i++) {
			k.at(0, 0, 0, 0, 0, i * 72);
			k.quad(Kit.p(-0.03, 0.05, 0.03), Kit.p(0.05, 0.05, -0.03), Kit.p(0.16, 0.33, -0.04), Kit.p(-0.08, 0.35, 0.04), 0, 0, 0.3, 0.4);
			k.end();
		}

		k.both(false).mat(CommonTiles.IRON).bar(0, 0, -0.04, 0, 0, 0.06, 0.07, 0.05, 7).end();
		// The guard.
		k.mat(CommonTiles.IRON).hoop(0, 0.5, -0.29, 0.26, 0.009, 12, 4, 2).hoop(0, 0.5, -0.29, 0.13, 0.009, 10, 4, 2).bar(-0.38, 0.5, -0.29, 0.38, 0.5, -0.29, 0.009, 0.009, 4).bar(0, 0.12, -0.29, 0,
				0.88, -0.29, 0.009, 0.009, 4);
	}

	/** A cooling unit for roofs and yards, 1.2 wide. */
	private static void airUnit(Kit k) {
		int paint = k.pick(1, Kit.GREY, 0xFFFFFFFF, Kit.TEAL, Kit.SEA);
		k.mat(CommonTiles.IRON).box(-0.55, 0, -0.35, -0.47, 0.08, 0.35).box(0.47, 0, -0.35, 0.55, 0.08, 0.35);
		k.mat(CommonTiles.PAINT_PANEL, paint).bev(-0.6, 0.08, -0.38, 0.6, 0.88, 0.38, 0.03);
		k.mat(CommonTiles.PAINT, 0xFF2C2E32).at(-0.22, 0.48, 0.384, 0, 90, 0).disc(0, 0, 0, 0.3, 14, true);
		k.mat(CommonTiles.STEEL).both(true);

		for (int i = 0; i < 6; i++) {
			k.at(0, 0.012, 0, i * 60).quad(Kit.p(0.05, 0.0, -0.03), Kit.p(0.05, 0.01, 0.05), Kit.p(0.27, 0.01, 0.11), Kit.p(0.28, 0, -0.03), 0, 0, 0.3, 0.3).end();
		}

		k.both(false).mat(CommonTiles.IRON).hoop(0, 0.03, 0, 0.3, 0.014, 14, 4, 1).hoop(0, 0.035, 0, 0.18, 0.008, 12, 4, 1).lathe(8, 0.06, 0, 0.06, 0.04, 0, 0.045).end();
		k.mat(CommonTiles.LOUVRE, paint).onSouth(0.2, 0.18, 0.54, 0.78, 0.384, 0, 0, 1, 1);
		k.mat(CommonTiles.PIPE, 0xFFB88060).tube(0.035, 6, false, 0.6, 0.3, -0.1, 0.72, 0.3, -0.1, 0.74, 0.2, -0.1, 0.74, 0.04, -0.1, 0.74, 0.04, -0.5);
		k.spot(CommonTiles.DIRT, 0xFFFFFFFF, 0.1, 0.884, 0, 0.7);
	}

	// --- Engines ----------------------------------------------------------------------------------------

	/** A generator on runners, 1.8 long: engine, tank, radiator, dials, an exhaust. */
	private static void generator(Kit k) {
		int paint = k.pick(1, Kit.OCHRE, Kit.TEAL, Kit.RED, Kit.SEA);
		k.mat(CommonTiles.IRON);

		for (int s = -1; s <= 1; s += 2) {
			k.box(-0.95, 0.0, s * 0.36 - 0.05, 0.95, 0.12, s * 0.36 + 0.05);
			k.tube(0.025, 5, false, -0.9, 0.12, s * 0.42, -0.9, 1.0, s * 0.42, -0.84, 1.08, s * 0.42, 0.84, 1.08, s * 0.42, 0.9, 1.0, s * 0.42, 0.9, 0.12, s * 0.42);
		}

		k.bar(-0.86, 1.08, -0.42, -0.86, 1.08, 0.42, 0.022, 0.022, 5).bar(0.86, 1.08, -0.42, 0.86, 1.08, 0.42, 0.022, 0.022, 5);
		k.mat(CommonTiles.PAINT, paint).bev(-0.2, 0.12, -0.3, 0.7, 0.68, 0.3, 0.05);
		k.mat(CommonTiles.MACHINE).onSouth(-0.12, 0.16, 0.62, 0.62, 0.304, 0, 0, 1, 1).onNorth(-0.12, 0.16, 0.62, 0.62, -0.304, 0, 0, 1, 1);
		// Cylinders with cooling fins.
		k.mat(CommonTiles.STEEL, 0xFFD0D0CC);

		for (int i = 0; i < 3; i++) {
			k.at(-0.02 + i * 0.26, 0.66, 0);
			k.lathe(8, 0.1, 0, 0.1, 0.04, 0.125, 0.045, 0.125, 0.065, 0.1, 0.07, 0.1, 0.09, 0.125, 0.095, 0.125, 0.115, 0.1, 0.12, 0.1, 0.14, 0.12, 0.145, 0.12, 0.2, 0.05, 0.22, 0, 0.22);
			k.end();
		}

		// The dynamo and the flywheel.
		k.mat(CommonTiles.PIPE, Kit.shade(paint, 0.8)).bar(-0.72, 0.42, 0, -0.2, 0.42, 0, 0.24, 0.24, 12);
		k.mat(CommonTiles.IRON).bar(-0.82, 0.42, 0, -0.72, 0.42, 0, 0.3, 0.3, 12).mat(CommonTiles.STEEL).bar(-0.86, 0.42, 0, -0.82, 0.42, 0, 0.07, 0.07, 7);
		k.mat(CommonTiles.LOUVRE, 0xFFB8B8B4).onEast(-0.26, 0.16, 0.26, 0.64, 0.704, 0, 0, 1, 1);
		// The tank over the dynamo and its dial.
		k.mat(CommonTiles.PAINT, paint).at(-0.46, 0.84, 0, 90).bar(0, 0, -0.24, 0, 0, 0.24, 0.13, 0.13, 10).end();
		k.mat(CommonTiles.STEEL).at(-0.46, 0.96, 0.1).lathe(6, 0.035, 0, 0.035, 0.05, 0, 0.05).end();
		k.mat(CommonTiles.SWITCHES).at(-0.46, 0.16, 0.26).box(-0.17, 0, 0, 0.17, 0.02, 0.06).onSouth(-0.16, 0.0, 0.16, 0.34, 0.062, 0, 0, 1, 1).end();
		k.mat(CommonTiles.PIPE, 0xFF9A7058).tube(0.045, 7, false, 0.3, 0.74, -0.2, 0.3, 0.78, -0.36, 0.42, 0.84, -0.4, 0.66, 0.92, -0.38, 0.7, 1.1, -0.36, 0.7, 1.42, -0.36);
		k.mat(CommonTiles.CABLES).soft(0.03, 5, -0.6, 0.2, 0.3, -0.66, 0.05, 0.42, -0.9, 0.03, 0.62, -1.3, 0.03, 0.66);
		k.spot(CommonTiles.DIRT, 0xFFFFFFFF, 0.2, 0.012, 0.3, 1.5);
	}

	/** One block of machinery with something else on each side. */
	private static void machineBlock(Kit k) {
		int kind = k.kind(3);
		int paint = k.pick(1, Kit.GREY, Kit.SEA, Kit.TEAL, Kit.OCHRE);
		k.mat(CommonTiles.IRON).box(-0.5, 0, -0.45, 0.5, 0.1, 0.45);
		k.mat(CommonTiles.PAINT_PANEL, paint).bev(-0.48, 0.1, -0.43, 0.48, 0.92, 0.43, 0.04);
		k.mat(CommonTiles.LOUVRE, paint).onEast(-0.3, 0.2, 0.3, 0.8, 0.484, 0, 0, 1, 1);
		k.mat(CommonTiles.MACHINE).onNorth(-0.4, 0.15, 0.4, 0.88, -0.434, 0, 0, 1, 1).onWest(-0.36, 0.16, 0.36, 0.86, -0.484, 0, 0, 1, 1);

		switch (kind) {
			case 0 -> {
				k.mat(CommonTiles.SWITCHES).onSouth(-0.4, 0.46, 0.06, 0.86, 0.434, 0, 0, 1, 1);
				k.mat(CommonTiles.STEEL);

				for (int i = 0; i < 2; i++) {
					k.bar(0.26, 0.7 - i * 0.28, 0.42, 0.26, 0.7 - i * 0.28, 0.47, 0.115, 0.115, 10);
					k.mat(CommonTiles.GAUGES).quarter(i + 1, 0.16, 0.6 - i * 0.28, 0.36, 0.8 - i * 0.28, 0.473).mat(CommonTiles.STEEL);
				}

				k.mat(CommonTiles.PIPE, 0xFFB88060).tube(0.045, 7, false, -0.3, 0.9, 0, -0.3, 1.1, 0, -0.2, 1.18, 0, 0.2, 1.18, 0, 0.3, 1.1, 0, 0.3, 0.9, 0);
			}
			case 1 -> {
				// A motor on top, a belt guard in front.
				k.mat(CommonTiles.PIPE, Kit.shade(paint, 0.85)).bar(-0.3, 1.1, 0, 0.25, 1.1, 0, 0.19, 0.19, 10).mat(CommonTiles.STEEL).bar(0.25, 1.1, 0, 0.36, 1.1, 0, 0.1, 0.1, 8);
				k.mat(CommonTiles.IRON).box(-0.24, 0.9, -0.14, 0.2, 0.96, 0.14);
				k.mat(CommonTiles.HAZARD).bev(-0.3, 0.3, 0.43, 0.3, 0.8, 0.5, 0.02, Kit.ALL);
			}
			default -> {
				k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.7)).bev(-0.32, 0.24, 0.43, 0.2, 0.84, 0.46, 0.02, Kit.ALL);
				k.mat(CommonTiles.IRON).bow(0.12, 0.44, 0.46, 0.12, 0.64, 0.46, 0, 0, 0.05, 0.013, 4, 4);
				k.mat(CommonTiles.PAINT, Kit.RED).hoop(0.36, 0.62, 0.5, 0.09, 0.015, 9, 4, 2).bar(0.36, 0.62, 0.43, 0.36, 0.62, 0.5, 0.018, 0.018, 5)
						.bar(0.27, 0.62, 0.5, 0.45, 0.62, 0.5, 0.01, 0.01, 4).bar(0.36, 0.53, 0.5, 0.36, 0.71, 0.5, 0.01, 0.01, 4);
				k.mat(CommonTiles.PIPE, 0xFFB88060).tube(0.05, 7, false, 0.1, 0.9, 0.1, 0.1, 1.05, 0.1, 0.1, 1.12, 0.02, 0.1, 1.12, -0.5);
				k.mat(CommonTiles.PIPE, Kit.GREY).lathe(9, 0.16, 0.92, 0.16, 1.2, 0.1, 1.28, 0, 1.3);
			}
		}

		k.spot(CommonTiles.DIRT, 0xFFFFFFFF, 0.1, 0.012, 0.4, 1.1);
	}

	/** A cabinet two high, for control rooms and workshops. */
	private static void machineTall(Kit k) {
		int kind = k.kind(3);
		int paint = k.pick(1, Kit.GREY, Kit.SEA, Kit.TEAL, 0xFFD8D0BC);
		k.mat(CommonTiles.IRON).box(-0.48, 0, -0.45, 0.48, 0.08, 0.42);
		k.mat(CommonTiles.PAINT_PANEL, paint).bev(-0.48, 0.08, -0.48, 0.48, 1.95, 0.4, 0.035);

		if (kind == 0) {
			k.mat(CommonTiles.PAINT, 0xFF303438).bev(-0.38, 1.2, 0.4, 0.38, 1.8, 0.43, 0.015, Kit.ALL);
			k.mat(k.pick(9, TechTiles.TEXT, TechTiles.WAVE, TechTiles.RADAR)).bright().onSouth(-0.33, 1.25, 0.33, 1.75, 0.433, 0, 0, 1, 1).lit();
			k.mat(CommonTiles.SWITCHES).onSouth(-0.38, 0.72, 0.38, 1.14, 0.404, 0, 0, 1, 0.9);
			k.mat(CommonTiles.LOUVRE, paint).onSouth(-0.36, 0.16, 0.36, 0.62, 0.404, 0, 0, 1, 1);
		} else if (kind == 1) {
			// Two rows of dials over a bay of cables.
			k.mat(CommonTiles.GAUGES).onSouth(-0.38, 1.3, 0.38, 1.82, 0.404, 0, 0, 1, 1);
			k.mat(CommonTiles.PAINT, 0xFF26282C).onSouth(-0.38, 0.2, 0.38, 1.2, 0.404, 0, 0, 1, 1);

			for (int i = 0; i < 6; i++) {
				k.mat(CommonTiles.PAINT, new int[] {0xFFA04838, 0xFF46484C, 0xFFC09A48, 0xFF3E6A6C, 0xFF70706C, 0xFF9A4634}[i]);
				double x = -0.3 + i * 0.12;
				k.tube(0.018, 4, false, x, 1.18, 0.41, x + k.r(i, -0.05, 0.05), 0.9, 0.46, x + k.r(i + 9, -0.12, 0.12), 0.55, 0.44, x + k.r(i + 19, -0.1, 0.1), 0.22, 0.41);
			}
		} else {
			k.mat(CommonTiles.MACHINE).onSouth(-0.4, 1.0, 0.4, 1.85, 0.404, 0, 0, 1, 1);
			k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.85)).bev(-0.36, 0.2, 0.4, 0.36, 0.9, 0.44, 0.02, Kit.ALL);
			k.mat(CommonTiles.HAZARD).onSouth(-0.36, 0.78, 0.36, 0.86, 0.443, 0, 0, 1, 0.12);
			k.mat(CommonTiles.IRON).bar(0.42, 1.1, 0.42, 0.42, 1.35, 0.52, 0.018, 0.018, 5).mat(CommonTiles.PAINT, Kit.RED).ball(0.42, 1.37, 0.53, 0.04, 6, 4);
		}

		k.mat(CommonTiles.PIPE, 0xFF8A8680).tube(0.05, 7, false, -0.3, 1.94, -0.2, -0.3, 2.2, -0.2, -0.3, 2.3, -0.28, -0.3, 2.3, -0.5).tube(0.035, 6, false, 0.2, 1.94, -0.3, 0.2, 2.3, -0.32, 0.2, 2.5, -0.44);
	}

	/** An old desk of instruments: a sloping top, a screen, a chair's room before it (front +z). */
	private static void console(Kit k) {
		int kind = k.kind(3);
		int paint = k.pick(1, Kit.SEA, Kit.GREY, Kit.TEAL, 0xFFD8D0BC);
		k.mat(CommonTiles.PAINT_PANEL, paint).box(-0.8, 0, -0.45, -0.68, 0.74, 0.3).box(0.68, 0, -0.45, 0.8, 0.74, 0.3).box(-0.68, 0.0, -0.45, 0.68, 0.74, -0.3, Kit.SOUTH | Kit.NORTH);
		k.mat(CommonTiles.PAINT, paint);
		k.quad(Kit.p(-0.82, 0.98, -0.28), Kit.p(-0.82, 0.76, 0.36), Kit.p(0.82, 0.76, 0.36), Kit.p(0.82, 0.98, -0.28), 0, 0, 1, 0.45);
		k.box(-0.82, 0.68, 0.3, 0.82, 0.76, 0.36);
		k.box(-0.82, 0.7, -0.46, 0.82, 0.98, -0.28, Kit.NORTH | Kit.UP);
		k.quad(Kit.p(-0.82, 0.98, -0.46), Kit.p(-0.82, 0.7, -0.46), Kit.p(-0.82, 0.7, 0.36), Kit.p(-0.82, 0.98, -0.28), 0, 0, 0.8, 0.3);
		k.quad(Kit.p(-0.82, 0.76, 0.36), Kit.p(-0.82, 0.98, -0.28), Kit.p(-0.82, 0.7, 0.36), Kit.p(-0.82, 0.7, 0.36), 0, 0, 0.8, 0.3);
		k.quad(Kit.p(0.82, 0.98, -0.28), Kit.p(0.82, 0.7, 0.36), Kit.p(0.82, 0.7, -0.46), Kit.p(0.82, 0.98, -0.46), 0, 0, 0.8, 0.3);
		k.quad(Kit.p(0.82, 0.98, -0.28), Kit.p(0.82, 0.76, 0.36), Kit.p(0.82, 0.7, 0.36), Kit.p(0.82, 0.7, 0.36), 0, 0, 0.8, 0.3);
		double slope = Math.toDegrees(Math.atan2(0.22, 0.64));
		k.at(0, 0.87, 0.04, 0, slope - 90, 0);
		k.mat(CommonTiles.SWITCHES).onSouth(-0.74, -0.28, -0.24, 0.26, 0.004, 0, 0, 1, 1).onSouth(0.28, -0.28, 0.74, 0.0, 0.004, 0, 0, 1, 0.55);
		k.mat(CommonTiles.GAUGES).onSouth(0.28, 0.02, 0.74, 0.26, 0.004, 0, 0, 1, 0.5);
		k.mat(CommonTiles.PAINT, 0xFF34383A).bev(-0.18, -0.26, 0, 0.22, 0.06, 0.02, 0.01, Kit.ALL);
		k.mat(InteriorAtlas.IMP_CONSOLE_TOP).onSouth(-0.16, -0.24, 0.2, 0.04, 0.022, 0.1, 0.52, 0.9, 0.95);
		k.end();
		// The screen on the back edge.
		k.at(kind == 1 ? -0.3 : 0, 0.98, -0.36, k.r(3, -8, 8), -8, 0);
		k.mat(CommonTiles.PAINT, 0xFFC8C0B0).bev(-0.32, 0, -0.1, 0.32, 0.46, 0.08, 0.04);
		k.mat(kind == 2 ? TechTiles.GLASSY : k.pick(9, TechTiles.TEXT, TechTiles.RADAR, TechTiles.TIDE, TechTiles.WAVE));

		if (kind != 2) {
			k.bright();
		}

		k.onSouth(-0.26, 0.07, 0.26, 0.4, 0.083, 0, 0, 1, 1).lit().end();

		if (kind == 1) {
			k.mat(CommonTiles.PIPE, Kit.GREY).at(0.4, 0.98, -0.38).lathe(8, 0.06, 0, 0.04, 0.05, 0.02, 0.06, 0.018, 0.36).tube(0.012, 4, false, 0, 0.36, 0, 0, 0.42, 0.05, 0, 0.4, 0.14).end();
		}

		k.mat(CommonTiles.CABLES).soft(0.03, 5, 0.5, 0.4, -0.45, 0.55, 0.1, -0.5, 0.8, 0.03, -0.5, 1.2, 0.03, -0.47);
	}

	// --- Masts --------------------------------------------------------------------------------------------

	/** A lattice between four feet (r0 from the middle) and a narrower top. */
	static void lattice(Kit k, double r0, double r1, double y0, double y1, int bays, double thick) {
		for (int c = 0; c < 4; c++) {
			double sx = c == 0 || c == 3 ? -1 : 1;
			double sz = c < 2 ? -1 : 1;
			double tx = c == 0 || c == 1 ? 1 : -1;
			double nx = c % 2 == 0 ? -sx : sx;
			double nz = c % 2 == 0 ? sz : -sz;
			k.beam(sx * r0, y0, sz * r0, sx * r1, y1, sz * r1, thick, thick);

			for (int i = 0; i < bays; i++) {
				double t0 = i / (double) bays;
				double t1 = (i + 1) / (double) bays;
				double q0 = r0 + (r1 - r0) * t0;
				double q1 = r0 + (r1 - r0) * t1;
				double a = y0 + (y1 - y0) * t0;
				double b = y0 + (y1 - y0) * t1;

				if ((i + c) % 2 == 0) {
					k.beam(sx * q0, a, sz * q0, nx * q1, b, nz * q1, thick * 0.55, thick * 0.55);
				} else {
					k.beam(nx * q0, a, nz * q0, sx * q1, b, sz * q1, thick * 0.55, thick * 0.55);
				}

				if (tx != 0) {
					k.beam(sx * q1, b, sz * q1, nx * q1, b, nz * q1, thick * 0.55, thick * 0.55);
				}
			}
		}
	}

	/** By variant a lattice mast with a grid (7 high) or a rod with whips (4 high). */
	private static void antenna(Kit k) {
		int kind = k.kind(2);

		if (kind == 0) {
			k.mat(CommonTiles.PAINT, 0xFFC8705A);
			lattice(k, 0.32, 0.12, 0, 5.6, 7, 0.05);
			k.mat(CommonTiles.IRON).box(-0.4, 0, -0.4, 0.4, 0.06, 0.4).box(-0.14, 5.56, -0.14, 0.14, 5.6, 0.14, Kit.ALL).bar(0, 5.0, 0, 0, 7.2, 0, 0.03, 0.02, 6);
			k.mat(CommonTiles.STEEL);

			for (int i = 0; i < 5; i++) {
				double w = 0.7 - i * 0.09;
				k.bar(-w, 5.9 + i * 0.26, 0.02, w, 5.9 + i * 0.26, 0.02, 0.014, 0.014, 4);
			}

			k.bar(0, 5.8, 0.02, 0, 5.8, 0.75, 0.016, 0.016, 4);

			for (int i = 0; i < 3; i++) {
				k.bar(-0.25, 5.8, 0.25 + i * 0.22, 0.25, 5.8, 0.25 + i * 0.22, 0.012, 0.012, 4);
			}

			Tech.beacon(k, Tech.RED, Tech.TWICE, 0, 7.18, 0, 0.045);
			k.mat(CommonTiles.PAINT, Kit.GREY).bev(-0.16, 0.7, 0.24, 0.16, 1.2, 0.42, 0.02, Kit.ALL).mat(CommonTiles.CABLES).tube(0.02, 5, false, 0.1, 0.72, 0.3, 0.12, 0.2, 0.36, 0.4, 0.03, 0.6);
		} else {
			k.mat(CommonTiles.IRON).lathe(7, 0.2, 0, 0.2, 0.05, 0.05, 0.1);
			k.mat(CommonTiles.STEEL).bar(0, 0, 0, 0, 3.0, 0, 0.035, 0.025, 6);
			k.bar(0, 3.0, 0, 0.12, 4.1, 0.05, 0.012, 0.006, 4).bar(0, 2.6, 0, -0.3, 3.6, 0, 0.01, 0.006, 4);
			k.bar(-0.4, 2.4, 0, 0.4, 2.4, 0, 0.014, 0.014, 4).bar(-0.4, 2.2, 0, -0.4, 2.6, 0, 0.01, 0.01, 4).bar(0.4, 2.2, 0, 0.4, 2.6, 0, 0.01, 0.01, 4).bar(-0.2, 2.2, 0, -0.2, 2.6, 0, 0.01, 0.01, 4).bar(0.2,
					2.2, 0, 0.2, 2.6, 0, 0.01, 0.01, 4);
			k.mat(CommonTiles.PAINT, Kit.GREY).bev(-0.12, 1.4, 0.03, 0.12, 1.7, 0.16, 0.015, Kit.ALL);
			k.mat(CommonTiles.ROPE);

			for (int i = 0; i < 3; i++) {
				double a = i * 2.1 + 0.4;
				k.bar(0, 2.0, 0, Math.cos(a) * 1.1, 0, Math.sin(a) * 1.1, 0.008, 0.008, 4);
			}
		}
	}

	/** A dish on a foot, looking up to the front; by variant whole, with panels missing, small for walls and roofs. */
	private static void dish(Kit k) {
		int kind = k.kind(3);
		double r = kind == 2 ? 0.45 : 0.95;
		double y = kind == 2 ? 0.7 : 1.25;
		int paint = k.pick(1, Kit.SALT, Kit.GREY, 0xFFD8C8A8);
		k.mat(CommonTiles.IRON).lathe(8, r * 0.4, 0, r * 0.4, 0.06, 0.09, 0.14).lathe(8, 0.09, 0.1, 0.07, y - 0.1);
		k.mat(CommonTiles.MACHINE).bev(-0.13, y - 0.22, -0.16, 0.13, y + 0.02, 0.12, 0.03, Kit.ALL);
		k.at(0, y, 0.02, 0, 48, 0);
		int n = 14;

		for (int i = 0; i < n; i++) {
			if (kind == 1 && (i == 3 || i == 4 || i == 9)) {
				continue;
			}

			for (int j = 0; j < 3; j++) {
				double r0 = r * (0.12 + 0.88 * j / 3);
				double r1 = r * (0.12 + 0.88 * (j + 1) / 3);
				double y0 = r0 * r0 / r * 0.36 + 0.12;
				double y1 = r1 * r1 / r * 0.36 + 0.12;

				if (kind == 1 && j == 2 && i % 5 == 1) {
					continue;
				}

				k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.9 + 0.14 * ((i + j) % 2)));
				k.latheArc(1, i * 360.0 / n, (i + 1) * 360.0 / n, r1, y1, r0, y0);
				k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.7)).latheArc(1, i * 360.0 / n, (i + 1) * 360.0 / n, r0, y0 - 0.02, r1, y1 - 0.02);
			}
		}

		k.mat(CommonTiles.IRON).lathe(8, r * 0.14, 0.02, r * 0.14, 0.14, 0, 0.15);

		for (int i = 0; i < 3; i++) {
			double a = i * 2.094 + 0.5;
			k.bar(Math.cos(a) * r * 0.7, 0.12 + r * 0.18, Math.sin(a) * r * 0.7, 0, r * 0.9, 0, 0.014, 0.014, 4);
		}

		k.mat(CommonTiles.PAINT, Kit.RED).lathe(7, 0.05, r * 0.82, 0.05, r * 0.96, 0, r * 0.98);
		k.hoop(0, r * 0.36 + 0.11, 0, r, 0.018, n, 4, 1).end();
		k.mat(CommonTiles.CABLES).soft(0.022, 5, 0.05, y - 0.2, -0.14, 0.1, 0.4, -0.2, 0.2, 0.03, -0.4, 0.5, 0.03, -0.8);
	}

	/** A mast for the lines of light, 6 high; they hang at y 5.55, x -0.8, 0 and 0.8. By variant with a transformer, a warning, or a lamp alone. */
	private static void powerPole(Kit k) {
		int kind = k.kind(3);
		k.mat(TechTiles.GRAPHITE).box(-0.24, 0, -0.24, 0.24, 0.07, 0.24, Kit.STAND);
		k.mat(TechTiles.ENAMEL, 0xFFC4C6BC).bev(-0.14, 0.07, -0.14, 0.14, 1.15, 0.14, 0.03);
		k.mat(TechTiles.HATCH, 0xFFC4C6BC).onSouth(-0.11, 0.42, 0.11, 0.82, 0.144, 0.08, 0.05, 0.92, 0.95);
		k.mat(TechTiles.STICKERS).onSouth(-0.09, 0.9, 0.09, 1.04, 0.144, 0.03, 0.06, 0.47, 0.42);
		k.mat(TechTiles.ENAMEL, 0xFFA9ADA6).staves(8, 0.11, 1.15, 0.075, 5.8);
		k.mat(TechTiles.GRAPHITE);

		for (double y : new double[] {1.13, 3.0, 4.6}) {
			double r = 0.125 - (y - 1.15) * 0.0075;
			k.lathe(8, r - 0.02, y, r, y + 0.02, r, y + 0.1, r - 0.02, y + 0.12);
		}

		// Two arms of sheet, hung from the head.
		k.mat(TechTiles.ENAMEL, 0xFFC4C6BC).box(-0.95, 5.3, -0.05, 0.95, 5.42, 0.05).box(-0.6, 4.7, 0.05, 0.6, 4.8, 0.13);
		k.mat(TechTiles.GRAPHITE).beam(-0.6, 5.42, 0, 0, 5.74, 0, 0.025, 0.025).beam(0.6, 5.42, 0, 0, 5.74, 0, 0.025, 0.025).lathe(6, 0.075, 5.78, 0.1, 5.8, 0.1, 5.86, 0, 5.88);

		for (double x : new double[] {-0.8, 0.8, 0.3}) {
			k.mat(TechTiles.CERAMIC).scale(0.34).at(x, 5.42, 0).lathe(7, 0.035, 0, 0.06, 0.03, 0.035, 0.06, 0.06, 0.09, 0.03, 0.12, 0, 0.14).end();
		}

		for (double x : new double[] {-0.5, 0.5}) {
			k.mat(TechTiles.CERAMIC).scale(0.34).at(x, 4.8, 0.09).lathe(7, 0.03, 0, 0.05, 0.03, 0.03, 0.05, 0, 0.1).end();
		}

		if (kind == 0) {
			// The transformer: a can with fins, coils under its lid.
			k.at(0.32, 3.5, 0);
			k.mat(TechTiles.CASING, 0xFF9CB4AC).bev(-0.2, 0, -0.19, 0.2, 0.62, 0.19, 0.03, Kit.ALL);
			Tech.fins(k, -0.15, 0.08, 0.15, 0.54, 0.194);
			k.mat(TechTiles.COIL).scale(0.4).lathe(8, 0.12, 0.62, 0.12, 0.74).mat(TechTiles.GRAPHITE).lathe(8, 0.15, 0.74, 0.15, 0.78, 0, 0.79);
			Tech.lamp(k, Tech.TEAL, Tech.SWELLS, 0.13, 0.62, 0.1, 0.17, 0.67, 0.14, Kit.STAND);
			k.end();
			k.mat(TechTiles.GRAPHITE).box(0, 3.62, -0.04, 0.14, 3.7, 0.04).box(0, 3.98, -0.04, 0.14, 4.06, 0.04);
			k.mat(CommonTiles.CABLES).tube(0.015, 4, false, 0.32, 4.28, 0.0, 0.38, 4.6, 0.05, 0.5, 4.86, 0.09);
		} else if (kind == 1) {
			k.mat(CommonTiles.POSTERS_A).at(0, 0, 0.13).quarter(k.kind(4), -0.13, 1.4, 0.13, 1.72, 0.0).end();
		}

		Tech.beacon(k, Tech.RED, Tech.TWICE, 0, 5.87, 0, 0.035);
		k.mat(TechTiles.GRAPHITE);

		for (int i = 0; i < 7; i++) {
			k.box(i % 2 == 0 ? -0.24 : 0.05, 2.0 + i * 0.42, -0.014, i % 2 == 0 ? -0.05 : 0.24, 2.03 + i * 0.42, 0.014);
		}
	}

	/** A water tank on four legs, 4 high, for roofs and yards: moulded with ribs or of plates, a dome with a valve and a lamp, a glass that shows how full it is. */
	private static void waterTank(Kit k) {
		int kind = k.kind(2);
		int paint = k.pick(1, 0xFF8FB8AE, 0xFFC09070, Tech.SAND, 0xFF9CBCA0);
		k.mat(TechTiles.GRAPHITE);

		for (int c = 0; c < 4; c++) {
			double sx = c == 0 || c == 3 ? -1 : 1;
			double sz = c < 2 ? -1 : 1;
			double nx = c % 2 == 0 ? -sx : sx;
			double nz = c % 2 == 0 ? sz : -sz;
			k.beam(sx * 0.85, 0, sz * 0.85, sx * 0.62, 1.9, sz * 0.62, 0.09, 0.09).beam(sx * 0.82, 0.2, sz * 0.82, nx * 0.66, 1.6, nz * 0.66, 0.035, 0.035);
			k.beam(sx * 0.76, 0.75, sz * 0.76, nx * 0.76, 0.75, nz * 0.76, 0.045, 0.045);
			k.box(sx * 0.85 - 0.1, 0, sz * 0.85 - 0.1, sx * 0.85 + 0.1, 0.04, sz * 0.85 + 0.1, Kit.STAND);
		}

		k.box(-0.85, 1.9, -0.85, 0.85, 1.98, 0.85);

		if (kind == 0) {
			k.mat(TechTiles.RIBBED, paint).scale(0.8).lathe(16, 0.74, 1.98, 0.79, 2.04, 0.79, 3.4, 0.74, 3.46);
			Tech.sprayWall(k, "" + (1 + k.kind(9)), Tech.INK, 0, 2.45, 0.8, 0.5);
		} else {
			k.mat(TechTiles.CASING, paint).lathe(16, 0.78, 1.98, 0.8, 2.02, 0.8, 3.42, 0.76, 3.46);
			k.sign((int) (k.r(3) * 16), 0xFFF4ECD8, 0, 2.8, 0.806, 0.5);
		}

		k.mat(TechTiles.GRAPHITE).lathe(16, 0.8, 2.66, 0.825, 2.68, 0.825, 2.74, 0.8, 2.76).lathe(16, 0.84, 3.4, 0.86, 3.42, 0.86, 3.48, 0.8, 3.5);
		k.mat(TechTiles.ENAMEL, Kit.shade(paint, 0.9)).lathe(16, 0.82, 3.49, 0.7, 3.68, 0.42, 3.84, 0.14, 3.9).mat(CommonTiles.PAINT, 0xFF50483F).lathe(16, 0.0, 3.47, 0.8, 3.48);
		k.mat(TechTiles.GRAPHITE).lathe(8, 0.15, 3.88, 0.15, 3.98, 0.1, 4.02, 0, 4.03);
		Tech.beacon(k, Tech.TEAL, Tech.SLOW, 0.4, 3.83, 0.2, 0.03);
		// The glass with the water in it.
		k.at(0, 0, 0, 40);
		k.mat(TechTiles.GRAPHITE).box(-0.06, 2.1, 0.78, 0.06, 2.16, 0.86).box(-0.06, 3.2, 0.78, 0.06, 3.26, 0.86);
		k.mat(TechTiles.PLASMA, 0xFFB8D8E8).bright().box(-0.025, 2.16, 0.81, 0.025, 2.16 + k.r(8, 0.35, 0.95), 0.85, Kit.SIDES).lit();
		k.glass(TechTiles.GLASSY, 0xA8C8C8, 90).box(-0.035, 2.16, 0.8, 0.035, 3.2, 0.86, Kit.SIDES).lit().end();
		k.mat(CommonTiles.PIPE, 0xFFB88060).tube(0.05, 7, false, 0.3, 1.95, 0.3, 0.3, 1.6, 0.3, 0.42, 1.5, 0.42, 0.75, 1.4, 0.75, 0.86, 1.3, 0.9, 0.86, 0.02, 0.92);
		k.mat(CommonTiles.PAINT, Kit.RED).at(0.86, 0.9, 0.98).hoop(0, 0, 0.02, 0.07, 0.012, 8, 4, 2).end();
	}

	/** Old iron thrown together: plates, pipes, wheels, half a machine. */
	private static void scrapHeap(Kit k, double r, double h, int parts) {
		k.mat(CommonTiles.SCRAP).heap(0, 0, 0, r, h, r * 0.85, k.v, 0.6);

		for (int i = 0; i < parts; i++) {
			double a = i * 2.4 + k.r(i);
			double t = Math.sqrt((i + 0.5) / parts);
			double x = Math.cos(a) * r * 0.85 * t;
			double z = Math.sin(a) * r * 0.72 * t;
			double y = h * Math.cos(t * 1.4) * 0.92;
			double s = r * 0.32 + 0.14;
			k.at(x, y, z, k.r(i + 30, 0, 360), k.r(i + 60, -35, 35), k.r(i + 90, -35, 35));
			int paint = k.pick(i + 120, Kit.PAINTS);

			switch ((i + k.v) % 8) {
				case 0 -> k.mat(CommonTiles.PAINT_PANEL, paint).box(-s, -0.02, -s * 0.7, s, 0.02, s * 0.7);
				case 1 -> k.mat(CommonTiles.PIPE, 0xFFB88060).bar(-s * 1.2, 0, 0, s * 1.2, 0, 0, 0.05, 0.05, 7);
				case 2 -> gear(k, s * 0.7);
				case 3 -> k.mat(CommonTiles.MACHINE).bev(-s * 0.6, -s * 0.4, -s * 0.5, s * 0.6, s * 0.5, s * 0.5, 0.03, Kit.ALL);
				case 4 -> k.mat(CommonTiles.CORRUGATED, paint).both(true).surface(5, 1, (p, q) -> Kit.p((p - 0.5) * 2.2 * s, 0.12 * Math.sin(p * 3), (q - 0.5) * 1.6 * s)).both(false);
				case 5 -> k.mat(CommonTiles.IRON).hoop(0, 0.02, 0, s * 0.7, 0.03, 12, 5, 1);
				case 6 -> k.mat(CommonTiles.RUST).beam(-s * 1.4, 0, 0, s * 1.2, 0.1, 0, 0.09, 0.03).beam(-s * 0.4, 0.02, -s * 0.8, 0, 0, s, 0.03, 0.09);
				default -> k.mat(CommonTiles.PIPE, paint).at(0, 0, 0, 0, 80, 0).lathe(10, s * 0.45, -s * 0.5, s * 0.45, s * 0.5, s * 0.38, s * 0.5, s * 0.38, -s * 0.3).end();
			}

			k.end();
		}

		k.mat(CommonTiles.CABLES).soft(0.025, 5, -r * 0.5, h * 0.8, r * 0.2, -r * 0.8, h * 0.4, r * 0.6, -r * 0.6, 0.05, r * 0.95, -r * 0.1, 0.03, r * 1.05, r * 0.2, 0.03, r * 0.95);
		k.spot(CommonTiles.DIRT, 0xFFB07040, 0, 0.012, 0, r * 2.6);
	}

	private static void gear(Kit k, double r) {
		CommonModels.gear(k, r, 0.05, CommonTiles.RUST);
	}
}
