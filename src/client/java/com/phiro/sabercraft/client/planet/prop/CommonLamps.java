package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.prop.CommonProps;

/** Phase 34: lamps, signs, flags, cloth and everything that hangs between two points. */
final class CommonLamps {
	private CommonLamps() {
	}

	static void init() {
		for (boolean lit : new boolean[] {true, false}) {
			String off = lit ? "" : "_off";
			PropModels.add("lamp_street" + off, Kit.of(k -> lampStreet(k, lit)));
			PropModels.add("lamp_double" + off, Kit.of(k -> lampDouble(k, lit)));
			PropModels.add("lamp_crook" + off, Kit.of(k -> lampCrook(k, lit)));
			PropModels.add("lamp_wall" + off, Kit.of(k -> lampWall(k, lit)));
			PropModels.add("lamp_cage" + off, Kit.of(k -> lampCage(k, lit)));
			PropModels.add("lantern" + off, Kit.of(k -> lanternStanding(k, lit)));
			PropModels.add("lantern_hung" + off, Kit.of(k -> lanternHung(k, lit)));
			PropModels.add("span_lights" + off, Kit.of(k -> spanLights(k, lit)));
		}

		PropModels.add("span_rope", Kit.of(k -> span(k, CommonTiles.ROPE, 0.03)));
		PropModels.add("span_cable", Kit.of(CommonLamps::spanCable));
		PropModels.add("span_flags", Kit.of(CommonLamps::spanFlags));
		PropModels.add("span_laundry", Kit.of(CommonLamps::spanLaundry));
		PropModels.add("span_nets", Kit.of(CommonLamps::spanNets));
		PropModels.add("sign_hanging", Kit.of(CommonLamps::signHanging));
		PropModels.add("sign_board", Kit.of(CommonLamps::signBoard));
		PropModels.add("sign_post", Kit.of(CommonLamps::signPost));
		PropModels.add("poster", Kit.of(CommonLamps::poster));
		PropModels.add("notices", Kit.of(CommonLamps::notices));
		PropModels.add("holo_billboard", Kit.of(CommonLamps::holoBillboard));
		PropModels.add("banner", Kit.of(CommonLamps::banner));
		PropModels.add("flag_pole", Kit.of(CommonLamps::flagPole));
		PropModels.add("line_post", Kit.of(CommonLamps::linePost));
		PropModels.add("wind_sock", Kit.of(CommonLamps::windSock));
		PropModels.add("weather_vane", Kit.of(CommonLamps::weatherVane));
		PropModels.add("awning_2", Kit.of(k -> awning(k, 2.0)));
		PropModels.add("awning_3", Kit.of(k -> awning(k, 3.0)));
		PropModels.add("awning_4", Kit.of(k -> awning(k, 4.0)));
		PropModels.add("airer", Kit.of(CommonLamps::airer));
	}

	// --- Lamps ---------------------------------------------------------------------------------------

	/** A lantern of iron and glass standing on the origin: n sides, r wide, h high (with its cap a third more). */
	static void lantern(Kit k, int n, double r, double h, boolean lit, int iron) {
		double low = r * 0.78;
		k.mat(CommonTiles.IRON, iron).lathe(n, 0, 0, low * 0.7, 0, low * 1.12, h * 0.05, low * 1.12, h * 0.1, low * 0.9, h * 0.13);
		k.lathe(n, r * 0.94, h * 0.86, r * 1.24, h * 0.9, r * 1.24, h * 0.95, r * 0.62, h * 1.14, r * 0.42, h * 1.16, r * 0.42, h * 1.24, r * 0.5, h * 1.27, 0, h * 1.36);
		k.mat(CommonTiles.IRON, Kit.shade(iron, 1.15));

		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2 * i / n;
			double c = Math.cos(a);
			double s = Math.sin(a);
			k.beam(c * low, h * 0.1, s * low, c * r, h * 0.9, s * r, r * 0.13, r * 0.13);
		}

		if (lit) {
			k.mat(CommonTiles.LAMP_WARM).bright();
		} else {
			k.mat(CommonTiles.LAMP_DEAD);
		}

		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2 * i / n;
			double b = Math.PI * 2 * (i + 1) / n;
			double q = 0.95;
			k.quad(Kit.p(Math.cos(b) * r * q, h * 0.88, Math.sin(b) * r * q), Kit.p(Math.cos(b) * low * q, h * 0.11, Math.sin(b) * low * q), Kit.p(Math.cos(a) * low * q, h * 0.11,
					Math.sin(a) * low * q), Kit.p(Math.cos(a) * r * q, h * 0.88, Math.sin(a) * r * q), 0.1, 0.05, 0.9, 0.95);
		}

		k.lit();
		// A bar across the panes.
		k.mat(CommonTiles.IRON, iron).lathe(n, (low + r) * 0.485, h * 0.47, (low + r) * 0.505, h * 0.5, (low + r) * 0.485, h * 0.53);
	}

	/** The cast foot and the shaft of the harbour's street lamps. */
	private static void column(Kit k, double h) {
		k.mat(CommonTiles.IRON, 0xFFE0E6E6);
		k.lathe(8, 0.26, 0, 0.26, 0.1, 0.2, 0.14, 0.17, 0.2, 0.19, 0.5, 0.13, 0.6, 0.155, 0.64, 0.155, 0.7, 0.09, 0.78);
		k.staves(8, 0.085, 0.76, 0.062, h - 0.25, 0.1, h - 0.2, 0.1, h - 0.14, 0.05, h - 0.06, 0.05, h);
		k.mat(CommonTiles.IRON, 0xFFFFFFFF).lathe(8, 0.075, 1.5, 0.105, 1.54, 0.105, 1.6, 0.075, 1.64);
		// The crossbar the lamplighter's ladder leans on; a wave cast into the foot; salt from the winter fogs.
		k.bar(-0.26, h - 0.42, 0, 0.26, h - 0.42, 0, 0.017, 0.017, 5).ball(-0.27, h - 0.42, 0, 0.03, 6, 4).ball(0.27, h - 0.42, 0, 0.03, 6, 4);
		k.mat(CommonTiles.RUST).lathe(8, 0.264, 0.0, 0.262, 0.035);
		k.mat(CommonTiles.STENCIL, 0xFF9AA0A0).quad(Kit.p(-0.05, 0.48, 0.178), Kit.p(-0.05, 0.3, 0.168), Kit.p(0.05, 0.3, 0.168), Kit.p(0.05, 0.48, 0.178), 0.5, 0, 1, 0.5);
	}

	private static void lampStreet(Kit k, boolean lit) {
		column(k, 3.1);
		k.mat(CommonTiles.IRON);

		for (int i = 0; i < 4; i++) {
			k.at(0, 3.08, 0, i * 90 + 45).bow(0.04, 0, 0, 0.13, 0.14, 0, 0.06, -0.02, 0, 0.012, 4, 4).end();
		}

		k.at(0, 3.12, 0);
		lantern(k, 6, 0.2, 0.52, lit, 0xFFFFFFFF);
		k.end();
	}

	/** Two arms with a lantern each. */
	private static void lampDouble(Kit k, boolean lit) {
		column(k, 3.3);
		k.mat(CommonTiles.IRON).lathe(6, 0.05, 3.28, 0.075, 3.34, 0.03, 3.44, 0, 3.62);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.IRON);
			k.tube(0.026, 5, false, s * 0.05, 2.75, 0, s * 0.2, 2.98, 0, s * 0.42, 3.1, 0, s * 0.62, 3.14, 0, s * 0.72, 3.1, 0);
			k.tube(0.016, 4, false, s * 0.05, 3.12, 0, s * 0.18, 3.26, 0, s * 0.3, 3.2, 0, s * 0.28, 3.1, 0, s * 0.2, 3.12, 0);
			k.bar(s * 0.7, 3.1, 0, s * 0.7, 2.98, 0, 0.012, 0.012, 4);
			k.at(s * 0.7, 2.37, 0);
			lantern(k, 6, 0.165, 0.45, lit, 0xFFFFFFFF);
			k.end();
		}
	}

	/** A shepherd's crook with a hanging lantern, reaching to the front. */
	private static void lampCrook(Kit k, boolean lit) {
		k.mat(CommonTiles.ROCK).rock(0.16, 0, 0.1, 0.2, 0.16, 0.18, 2, true).rock(-0.17, 0, 0.05, 0.18, 0.18, 0.2, 5, true).rock(0.02, 0, -0.2, 0.22, 0.14, 0.16, 7, true);
		k.mat(CommonTiles.BOARD_GREY).bar(0, 0, 0, 0.03, 1.5, 0, 0.075, 0.06, 7);
		k.mat(CommonTiles.IRON).lathe(7, 0.075, 1.36, 0.08, 1.4, 0.075, 1.56).lathe(7, 0.08, 1.08, 0.083, 1.11, 0.076, 1.15);
		k.tube(0.026, 5, false, 0.03, 1.45, 0, 0.02, 2.5, 0, 0.0, 2.72, 0.05, 0, 2.86, 0.2, 0, 2.88, 0.4, 0, 2.78, 0.56, 0, 2.62, 0.6, 0, 2.56, 0.54);
		k.tube(0.014, 4, false, 0.02, 2.3, 0.0, 0, 2.5, 0.12, 0, 2.68, 0.16, 0, 2.74, 0.1);
		k.chain(0, 2.6, 0.58, 0.2, 0.05);
		k.at(0, 1.86, 0.58, 0, k.r(1, -4, 4), k.r(2, -4, 4));
		lantern(k, 6, 0.16, 0.42, lit, 0xFFF0E0D0);
		k.end();
		k.mat(CommonTiles.ROPE).lathe(7, 0.085, 0.86, 0.09, 0.9, 0.084, 1.0);
	}

	/** On a wall: an iron arm with a lantern; the hand's height of the arm is about 0.9 above the origin. */
	private static void lampWall(Kit k, boolean lit) {
		int kind = k.kind(2);
		k.mat(CommonTiles.IRON).bev(-0.07, 0.36, -0.5, 0.07, 0.96, -0.46, 0.015, Kit.ALL);

		if (kind == 0) {
			k.tube(0.022, 5, false, 0, 0.5, -0.47, 0, 0.62, -0.3, 0, 0.84, -0.2, 0, 0.94, -0.04, 0, 0.9, 0.08);
			k.tube(0.013, 4, false, 0, 0.84, -0.47, 0, 0.88, -0.36, 0, 0.8, -0.28, 0, 0.72, -0.33);
			k.at(0, 0.24, 0.06);
			lantern(k, 6, 0.15, 0.42, lit, 0xFFFFFFFF);
			k.end().mat(CommonTiles.IRON).bar(0, 0.9, 0.06, 0, 0.8, 0.06, 0.01, 0.01, 4);
		} else {
			// A tray that carries the lamp from below.
			k.tube(0.022, 5, false, 0, 0.42, -0.47, 0, 0.36, -0.36, 0, 0.36, -0.24, 0, 0.42, -0.2);
			k.at(0, 0.42, -0.2);
			lantern(k, 5, 0.155, 0.42, lit, 0xFFF0E0D0);
			k.end();
		}
	}

	/** A ship's lamp in a cage, flat on a wall. */
	private static void lampCage(Kit k, boolean lit) {
		k.at(0, 0.5, -0.5, 0, 90, 0);
		k.mat(CommonTiles.PIPE, k.pick(1, Kit.SALT, Kit.OCHRE, Kit.TEAL, Kit.GREY)).lathe(10, 0.19, 0, 0.19, 0.04, 0.15, 0.07, 0.15, 0.11, 0.12, 0.11);
		k.mat(lit ? CommonTiles.LAMP_WARM : CommonTiles.LAMP_DEAD);

		if (lit) {
			k.bright();
		}

		k.ball(0, 0.1, 0, 0.115, 0.17, 0.115, 10, 4, 0, 90).lit();
		k.mat(CommonTiles.IRON).hoop(0, 0.18, 0, 0.125, 0.01, 10, 4, 1);

		for (int i = 0; i < 3; i++) {
			k.at(0, 0, 0, i * 60).tube(0.009, 4, false, -0.14, 0.1, 0, -0.125, 0.2, 0, -0.06, 0.3, 0, 0.06, 0.3, 0, 0.125, 0.2, 0, 0.14, 0.1, 0).end();
		}

		k.end();
		k.mat(CommonTiles.CABLES).tube(0.018, 5, false, 0, 0.66, -0.47, 0, 0.8, -0.47, 0.02, 1.0, -0.48);
	}

	/** A hand lantern put down somewhere: on the ground, a table, a wall. */
	private static void lanternStanding(Kit k, boolean lit) {
		int kind = k.kind(3);
		k.at(0, 0, 0, k.r(1, 0, 60));

		if (kind == 0) {
			lantern(k, 6, 0.11, 0.27, lit, 0xFFFFFFFF);
			k.mat(CommonTiles.IRON).bow(-0.12, 0.27, 0, 0.12, 0.27, 0, 0, 0.24, 0.02, 0.008, 6, 4);
		} else if (kind == 1) {
			// A storm lantern with a round glass.
			k.mat(CommonTiles.PAINT, k.pick(2, Kit.RED, Kit.TEAL, Kit.OCHRE)).lathe(9, 0.1, 0, 0.115, 0.02, 0.115, 0.07, 0.06, 0.1, 0.05, 0.12);
			k.mat(lit ? CommonTiles.LAMP_WARM : CommonTiles.LAMP_DEAD);

			if (lit) {
				k.bright();
			}

			k.lathe(9, 0.05, 0.12, 0.078, 0.17, 0.078, 0.22, 0.05, 0.27).lit();
			k.mat(CommonTiles.PAINT, k.pick(2, Kit.RED, Kit.TEAL, Kit.OCHRE)).lathe(9, 0.06, 0.27, 0.075, 0.29, 0.04, 0.34, 0.04, 0.37, 0, 0.39);
			k.mat(CommonTiles.IRON).tube(0.009, 4, false, -0.1, 0.06, 0, -0.11, 0.2, 0, -0.06, 0.32, 0).tube(0.009, 4, false, 0.1, 0.06, 0, 0.11, 0.2, 0, 0.06, 0.32, 0);
			k.bow(-0.1, 0.24, 0, 0.1, 0.24, 0, 0, 0.24, 0, 0.007, 6, 4);
		} else {
			lantern(k, 4, 0.13, 0.3, lit, 0xFFE0C8B0);
			k.mat(CommonTiles.IRON).hoop(0, 0.44, 0, 0.045, 0.009, 8, 4, 2);
		}

		k.end();
	}

	/** From the ceiling (origin: the cell under it) on a chain or a cord. */
	private static void lanternHung(Kit k, boolean lit) {
		int kind = k.kind(3);
		double y = kind == 2 ? 0.05 : -0.15;
		// (Where the ceiling is higher, the chain is longer.)
		double top = 1.0 + k.over(0, 0);
		k.mat(CommonTiles.IRON).lathe(7, 0.05, top - 0.03, 0.07, top - 0.015, 0.07, top);

		if (kind == 1) {
			// A fisher's glass ball in a net.
			k.mat(CommonTiles.ROPE).bar(0, y + 0.36, 0, 0, top - 0.02, 0, 0.012, 0.012, 4);
			k.mat(lit ? CommonTiles.LAMP_WARM : CommonTiles.LAMP_DEAD, lit ? k.pick(3, 0xFFFFFFFF, 0xFFBFE8D8, 0xFFFFD0A0) : 0xFFFFFFFF);

			if (lit) {
				k.bright();
			}

			k.ball(0, y + 0.17, 0, 0.165, 10, 6).lit();
			k.mat(CommonTiles.ROPE);

			for (int i = 0; i < 4; i++) {
				k.at(0, y + 0.17, 0, i * 45).hoop(0, 0, 0, 0.172, 0.008, 12, 4, 2).end();
			}

			k.hoop(0, y + 0.17, 0, 0.172, 0.009, 12, 4, 1);
			k.mat(CommonTiles.ROPE).lathe(6, 0.0, y - 0.09, 0.03, y - 0.05, 0.015, y).lathe(6, 0.03, y + 0.33, 0.03, y + 0.38, 0, y + 0.4);
			return;
		}

		k.chain(0, top - 0.02, 0, top - 0.02 - y - (kind == 0 ? 0.56 : 0.4), 0.045);
		k.at(0, y, 0, k.r(4, 0, 90));
		lantern(k, kind == 0 ? 6 : 4, kind == 0 ? 0.16 : 0.13, kind == 0 ? 0.42 : 0.3, lit, kind == 0 ? 0xFFFFFFFF : 0xFFE0C8B0);
		k.end();
	}

	// --- Between two points ---------------------------------------------------------------------------

	/** The span a variant stands for: length, rise (the east end higher), style. */
	private static void span(Kit k, int tile, double radius) {
		double l = CommonProps.spanLength(k.v) / 2;
		double h = CommonProps.spanRise(k.v) / 2;
		k.mat(tile).rope(-l, -h, 0, l, h, 0, l * 0.12, radius);
	}

	/** A point of a hanging line, t 0..1. */
	private static Vector3f hang(Kit k, double t, double slack) {
		double l = CommonProps.spanLength(k.v);
		double h = CommonProps.spanRise(k.v);
		return Kit.p((t - 0.5) * l, (t - 0.5) * h - slack * l * 4 * t * (1 - t), 0);
	}

	private static void spanCable(Kit k) {
		int style = CommonProps.spanStyle(k.v);
		double l = CommonProps.spanLength(k.v) / 2;
		double h = CommonProps.spanRise(k.v) / 2;
		int n = style % 4 + 1;

		for (int i = 0; i < n; i++) {
			k.mat(CommonTiles.CABLES).rope(-l, -h - i * 0.05, (i - n / 2.0) * 0.07, l, h - i * 0.05, (i - n / 2.0) * 0.07, l * (0.09 + 0.045 * i), 0.018 + 0.004 * (i % 2));
		}
	}

	private static void spanLights(Kit k, boolean lit) {
		int style = CommonProps.spanStyle(k.v);
		double l = CommonProps.spanLength(k.v);
		double slack = 0.055;
		k.mat(CommonTiles.CABLES, 0xFF909090);
		Vector3f a = hang(k, 0, slack);
		Vector3f b = hang(k, 1, slack);
		k.rope(a.x, a.y, 0, b.x, b.y, 0, slack * l, 0.012);
		int n = Math.max(2, (int) Math.round(l / (style % 4 == 1 ? 0.8 : 0.55)));

		for (int i = 0; i < n; i++) {
			Vector3f p = hang(k, (i + 0.5) / n, slack);
			k.at(p.x, p.y, p.z, i * 40, 0, k.r(i, -6, 6));

			if (style % 4 == 1) {
				// Paper lanterns of many colours.
				int c = new int[] {0xFFFFFFFF, 0xFFFFB080, 0xFFA8E0C8, 0xFFFFE098, 0xFFE8A8B8}[i % 5];
				k.mat(CommonTiles.BOARD_BROWN).lathe(7, 0.05, -0.07, 0.05, -0.05, 0, -0.04).lathe(7, 0, -0.33, 0.05, -0.32, 0.05, -0.3);
				k.mat(CommonTiles.LAMP_WARM, lit ? c : Kit.shade(c, 0.5));

				if (lit) {
					k.bright();
				}

				k.lathe(8, 0.05, -0.3, 0.12, -0.24, 0.135, -0.185, 0.12, -0.13, 0.05, -0.07).lit();
			} else {
				int c = style % 4 == 2 ? new int[] {0xFFFF9070, 0xFF90E0D0, 0xFFFFE080, 0xFFB0C0FF}[i % 4] : 0xFFFFFFFF;
				k.mat(CommonTiles.IRON).lathe(5, 0.02, -0.08, 0.024, -0.03, 0.01, 0.005);
				k.mat(lit ? CommonTiles.LAMP_WARM : CommonTiles.LAMP_DEAD, c);

				if (lit) {
					k.bright();
				}

				k.lathe(6, 0, -0.17, 0.034, -0.145, 0.04, -0.115, 0.02, -0.075).lit();
			}

			k.end();
		}
	}

	private static void spanFlags(Kit k) {
		int style = CommonProps.spanStyle(k.v);
		double l = CommonProps.spanLength(k.v);
		double slack = 0.05;
		Vector3f a = hang(k, 0, slack);
		Vector3f b = hang(k, 1, slack);
		k.mat(CommonTiles.ROPE).rope(a.x, a.y, 0, b.x, b.y, 0, slack * l, 0.013);
		int n = Math.max(3, (int) Math.round(l / 0.42));
		k.both(true);

		for (int i = 0; i < n; i++) {
			Vector3f p = hang(k, (i + 0.1) / n, slack);
			Vector3f q = hang(k, (i + 0.9) / n, slack);
			int c = Kit.CLOTHS[(i * (style % 3 + 1) + style) % 8];
			double w = 0.12 * Math.sin(i * 1.7 + style);
			double drop = style % 2 == 0 ? 0.36 : 0.28;
			k.mat(CommonTiles.CANVAS, Kit.shade(c, 0.88 + 0.12 * k.r(i)));

			if (style % 2 == 0) {
				Vector3f tip = new Vector3f(p).add(q).mul(0.5F).add(0, (float) -drop, (float) w);
				k.quad(q, p, tip, tip, 0, 0, 0.5, 0.6);
			} else {
				Vector3f mid = new Vector3f(p).add(q).mul(0.5F).add(0, (float) (-drop * 0.7), (float) w);
				Vector3f pl = new Vector3f(p).add(0, (float) -drop, (float) w);
				Vector3f ql = new Vector3f(q).add(0, (float) -drop, (float) w);
				k.quad(p, pl, mid, new Vector3f(p).add(q).mul(0.5F), 0, 0, 0.25, 0.5).quad(new Vector3f(p).add(q).mul(0.5F), mid, ql, q, 0.25, 0, 0.5, 0.5);
			}
		}

		k.both(false);
	}

	/** A line of washing: shirts, sheets, trousers, socks, a child's dress. */
	private static void spanLaundry(Kit k) {
		double l = CommonProps.spanLength(k.v);
		int style = CommonProps.spanStyle(k.v);
		double slack = 0.05;
		Vector3f a = hang(k, 0, slack);
		Vector3f b = hang(k, 1, slack);
		k.mat(CommonTiles.ROPE, 0xFFE8E0D0).rope(a.x, a.y, 0, b.x, b.y, 0, slack * l, 0.011);
		double x = 0.35;
		int i = 0;

		while (x < l - 0.5) {
			int kind = (int) (k.r(i + style * 11) * 5);
			double w = kind == 1 ? 0.95 : kind == 3 ? 0.36 : 0.56;

			if (x + w > l - 0.2) {
				break;
			}

			Vector3f p = hang(k, x / l, slack);
			Vector3f q = hang(k, (x + w) / l, slack);
			garment(k, kind, p, q, Kit.CLOTHS[(int) (k.r(i + 40 + style) * 8)], i + style * 3);
			k.mat(CommonTiles.BOARD_GREY);

			for (Vector3f at : new Vector3f[] {p, q}) {
				k.box(at.x - 0.012, at.y - 0.05, -0.02, at.x + 0.012, at.y + 0.03, 0.02, Kit.SIDES | Kit.UP);
			}

			x += w + k.r(i + 80, 0.1, 0.35);
			i++;
		}
	}

	/** One piece of washing between two points of a line: shirt, sheet, trousers, sock pair, dress. */
	static void garment(Kit k, int kind, Vector3f p, Vector3f q, int colour, int seed) {
		k.mat(kind == 1 ? CommonTiles.CANVAS_WORN : CommonTiles.CANVAS, colour).both(true);
		double w = p.distance(q);
		double h = new double[] {0.62, 1.05, 0.85, 0.3, 0.7}[kind];
		int na = kind == 1 ? 5 : 4;
		k.surface(na, 4, (a, b) -> {
			Vector3f top = new Vector3f(p).lerp(q, a);
			double wide = kind == 4 ? 0.62 + 0.75 * b : 1.0;
			double wind = (0.05 + 0.10 * b) * Math.sin(a * 5 + seed * 1.3 + b * 2.4) * (0.3 + b);
			return Kit.p(p.x + (q.x - p.x) * 0.5 + (a - 0.5) * w * wide, top.y - h * b + (b == 0 ? 0 : 0.02 * Math.sin(a * 9 + seed)), wind);
		});

		if (kind == 0 || kind == 4) {
			// Sleeves.
			for (int s = -1; s <= 1; s += 2) {
				Vector3f e = s < 0 ? p : q;
				k.quad(Kit.p(e.x, e.y - 0.01, 0), Kit.p(e.x, e.y - 0.17, 0.01), Kit.p(e.x + s * 0.15, e.y - 0.42, 0.04 + 0.02 * seed % 0.05), Kit.p(e.x + s * 0.25, e.y - 0.34, 0.03), 0, 0, 0.4, 0.4);
			}
		} else if (kind == 2) {
			// The gap between the legs: a dark wedge.
			k.mat(CommonTiles.CANVAS, Kit.shade(colour, 0.45));
			double x = (p.x + q.x) / 2;
			k.surface(1, 3, (a, b) -> {
				double t = 0.45 + 0.55 * b;
				double wind = (0.05 + 0.10 * t) * Math.sin(2.5 + seed * 1.3 + t * 2.4) * (0.3 + t);
				return Kit.p(x + (a - 0.5) * 0.1 * b, p.y - h * t, wind + 0.012);
			}, null, 0, 0, 0.1, 0.4);
			k.surface(1, 3, (a, b) -> {
				double t = 0.45 + 0.55 * b;
				double wind = (0.05 + 0.10 * t) * Math.sin(2.5 + seed * 1.3 + t * 2.4) * (0.3 + t);
				return Kit.p(x + (a - 0.5) * 0.1 * b, p.y - h * t, wind - 0.012);
			}, null, 0, 0, 0.1, 0.4);
		}

		k.both(false);
	}

	/** Fishing nets hung over a line to dry, with floats. */
	private static void spanNets(Kit k) {
		double l = CommonProps.spanLength(k.v);
		int style = CommonProps.spanStyle(k.v);
		double slack = 0.05;
		Vector3f a = hang(k, 0, slack);
		Vector3f b = hang(k, 1, slack);
		k.mat(CommonTiles.ROPE).rope(a.x, a.y, 0, b.x, b.y, 0, slack * l, 0.03);
		int na = Math.max(3, (int) (l * 1.2));
		int tone = new int[] {0xFFFFFFFF, 0xFFB8D8C8, 0xFFE0B090, 0xFFB0B8C8}[style % 4];

		for (int layer = 0; layer < 2; layer++) {
			int which = layer;
			k.mat(layer == 0 ? CommonTiles.NET_TORN : CommonTiles.NET, Kit.shade(tone, layer == 0 ? 1.0 : 0.85)).both(true);
			k.surface(na, 4, (s, t) -> net(k, which, s, t));
			k.both(false);
		}

		// Floats, tied into its meshes.
		for (int i = 0; i < l * 0.8; i++) {
			Vector3f p = net(k, 0, 0.06 + 0.88 * k.r(i), 0.1 + 0.6 * k.r(i + 30));
			k.mat(CommonTiles.PAINT, new int[] {Kit.ORANGE, Kit.SALT, Kit.OCHRE}[i % 3]).ball(p.x, p.y, p.z + 0.03, 0.06, 6, 4);
		}
	}

	/** A point of the net on the line: {@code s} along it, {@code t} down. */
	private static Vector3f net(Kit k, int layer, double s, double t) {
		double drop = layer == 0 ? 1.7 : 1.1;
		double side = layer == 0 ? 0.12 : -0.14;
		Vector3f top = hang(k, 0.05 + s * 0.9, 0.05);
		double d = drop * (0.75 + 0.25 * Math.sin(s * 7 + CommonProps.spanStyle(k.v) * 2 + side * 4));
		return Kit.p(top.x + 0.1 * Math.sin(t * 3 + s * 5) * t, top.y - d * t, side * Math.min(1, t * 3) + 0.12 * Math.sin(s * 11 + t * 2) * t);
	}

	// --- Signs and pictures ----------------------------------------------------------------------------

	/** A shop's sign across the street on an iron arm: the picture by variant 0..15 (see {@link Kit#sign}), paint and shape by the rest. */
	private static void signHanging(Kit k) {
		int picture = k.v & 15;
		int more = (k.v >> 4) + picture;
		int shape = more % 3;
		int paint = new int[] {Kit.TEAL, Kit.RED, Kit.NAVY, 0xFF6A5238, Kit.SEA, Kit.PLUM}[more % 6];
		int ink = more % 6 == 3 ? 0xFFF0C878 : 0xFFFFF4DC;
		k.mat(CommonTiles.IRON).bev(-0.05, 0.6, -0.5, 0.05, 1.02, -0.47, 0.012, Kit.ALL);
		k.bar(0, 0.92, -0.48, 0, 0.92, 0.48, 0.018, 0.014, 5).ball(0, 0.92, 0.49, 0.03, 6, 4);
		k.tube(0.012, 4, false, 0, 0.64, -0.47, 0, 0.7, -0.3, 0, 0.84, -0.22, 0, 0.9, -0.05).tube(0.01, 4, false, 0, 0.9, 0.2, 0, 1.0, 0.28, 0, 1.04, 0.18, 0, 0.97, 0.12);
		k.chain(0, 0.92, -0.12, 0.14, 0.03).chain(0, 0.92, 0.3, 0.14, 0.03);
		// The board hangs in the plane of the arm; both sides painted.
		k.at(0, 0.44, 0.09, 90, 0, k.r(3, -2.5, 2.5));

		if (shape == 0) {
			k.mat(CommonTiles.BOARD_BROWN).box(-0.33, 0.29, -0.03, 0.33, 0.35, 0.03).box(-0.33, -0.35, -0.03, 0.33, -0.29, 0.03).box(-0.33, -0.29, -0.03, -0.27, 0.29, 0.03)
					.box(0.27, -0.29, -0.03, 0.33, 0.29, 0.03);
			k.mat(CommonTiles.WOOD_SIGN, paint).box(-0.27, -0.29, -0.015, 0.27, 0.29, 0.015, Kit.SOUTH | Kit.NORTH);
		} else if (shape == 1) {
			k.at(0, 0, 0, 0, 90, 0);
			k.mat(CommonTiles.BOARD_BROWN).lathe(14, 0.3, -0.03, 0.36, -0.03, 0.36, 0.03, 0.3, 0.03);
			k.mat(CommonTiles.WOOD_SIGN, paint).disc(0, 0.02, 0, 0.31, 14, true).disc(0, -0.02, 0, 0.31, 14, false).end();
		} else {
			// Cut like a shield, a small roof over it.
			k.mat(CommonTiles.WOOD_SIGN, paint).poly(java.util.List.of(Kit.p(-0.29, 0.28, 0.018), Kit.p(-0.29, -0.14, 0.018), Kit.p(0, -0.38, 0.018), Kit.p(0.29, -0.14, 0.018),
					Kit.p(0.29, 0.28, 0.018)), Kit.p(0, 0, 1));
			k.poly(java.util.List.of(Kit.p(-0.29, 0.28, -0.018), Kit.p(-0.29, -0.14, -0.018), Kit.p(0, -0.38, -0.018), Kit.p(0.29, -0.14, -0.018), Kit.p(0.29, 0.28, -0.018)), Kit.p(0, 0, -1));
			k.mat(CommonTiles.BOARD_BROWN).beam(-0.3, 0.28, 0, -0.3, -0.15, 0, 0.05, 0.03).beam(0.3, 0.28, 0, 0.3, -0.15, 0, 0.05, 0.03).beam(-0.3, -0.13, 0, 0, -0.39, 0, 0.05, 0.03)
					.beam(0.3, -0.13, 0, 0, -0.39, 0, 0.05, 0.03);
			k.beam(-0.37, 0.27, 0, 0.0, 0.39, 0, 0.12, 0.03).beam(0.37, 0.27, 0, 0.0, 0.39, 0, 0.12, 0.03);
		}

		k.sign(picture, ink, 0, shape == 2 ? 0.02 : 0, 0.032, 0.46);
		k.at(0, 0, 0, 180).sign(picture, ink, 0, shape == 2 ? 0.02 : 0, 0.032, 0.46).end();
		k.end();
	}

	/** A painted board flat over a door or a window: picture and script; 1.8 wide. */
	private static void signBoard(Kit k) {
		int picture = k.v & 15;
		int more = (k.v >> 4) + picture * 3;
		int paint = new int[] {Kit.TEAL, Kit.SALT, Kit.RED, Kit.NAVY, Kit.OCHRE, Kit.SEA}[more % 6];
		int ink = more % 6 == 1 || more % 6 == 4 ? 0xFF4A3C34 : 0xFFFFF2D8;

		// (In the open it stands on two posts.)
		if (!k.reaches(0, 0.5, -0.45, 0, 0, -1, 0.4)) {
			for (int s = -1; s <= 1; s += 2) {
				double down = k.reach(s * 0.62, 0.4, -0.52, 0, -1, 0, 1.6);

				if (down > 0.0) {
					k.mat(CommonTiles.WOOD_GREY).bar(s * 0.62, 0.36 - down, -0.53, s * 0.62, 0.9, -0.53, 0.05, 0.04, 6);
				}
			}
		}

		k.at(0, 0.5, -0.5, 0, 0, k.r(1, -1.5, 1.5));
		k.mat(CommonTiles.WOOD_SIGN, paint).box(-0.88, -0.24, 0.01, 0.88, 0.24, 0.05);
		k.mat(CommonTiles.BOARD_BROWN).board(-0.93, 0.24, 0, 0.93, 0.3, 0.08).board(-0.93, -0.3, 0, 0.93, -0.24, 0.08).board(-0.94, -0.26, 0, -0.88, 0.26, 0.08).board(0.88, -0.26, 0, 0.94, 0.26, 0.08);
		k.sign(picture, ink, -0.64, 0, 0.054, 0.4);
		k.mat(CommonTiles.SCRIPT, ink);

		switch (more % 3) {
			case 0 -> k.onSouth(-0.38, -0.02, 0.82, 0.18, 0.054, 0, 0, 1, 0.28).onSouth(-0.38, -0.17, 0.5, -0.05, 0.054, 0, 0.3, 1, 0.52);
			case 1 -> k.onSouth(-0.38, -0.12, 0.8, 0.12, 0.054, 0, 0.3, 1, 0.52);
			default -> k.onSouth(-0.38, 0.0, 0.8, 0.16, 0.054, 0, 0.53, 1, 0.72).onSouth(-0.38, -0.18, 0.8, -0.04, 0.054, 0, 0.71, 1, 0.88);
		}

		k.mat(CommonTiles.IRON);

		for (int s = -1; s <= 1; s += 2) {
			k.box(s * 0.8 - 0.02, 0.18, 0.05, s * 0.8 + 0.02, 0.22, 0.065);
		}

		k.end();
	}

	/** A post with boards pointing three ways. */
	private static void signPost(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).bar(0, 0, 0, k.r(1, -0.06, 0.06), 2.5, 0, 0.075, 0.055, 7);
		k.mat(CommonTiles.ROCK).rock(0.13, 0, 0.06, 0.16, 0.16, 0.15, 2, true).rock(-0.12, 0, 0.08, 0.15, 0.13, 0.15, 9, true).rock(0, 0, -0.14, 0.17, 0.14, 0.13, 6, true);
		int n = 3 + k.kind(2);

		for (int i = 0; i < n; i++) {
			double y = 2.25 - i * 0.32;
			k.at(0, y, 0, i * 97 + k.r(10 + i, -25, 25), 0, k.r(20 + i, -5, 5));
			int paint = k.pick(30 + i, Kit.SALT, Kit.TEAL, Kit.OCHRE, 0xFFC0B098);
			k.mat(CommonTiles.WOOD_SIGN, paint).box(-0.22, -0.11, 0.06, 0.62, 0.11, 0.1);
			k.quad(Kit.p(0.62, 0.11, 0.1), Kit.p(0.62, -0.11, 0.1), Kit.p(0.78, 0, 0.1), Kit.p(0.62, 0.11, 0.1), 0, 0, 0.2, 0.3);
			k.quad(Kit.p(0.62, -0.11, 0.06), Kit.p(0.62, 0.11, 0.06), Kit.p(0.78, 0, 0.06), Kit.p(0.62, -0.11, 0.06), 0, 0, 0.2, 0.3);
			k.quad(Kit.p(0.62, 0.11, 0.06), Kit.p(0.62, 0.11, 0.1), Kit.p(0.78, 0, 0.1), Kit.p(0.78, 0, 0.06), 0, 0, 0.2, 0.1);
			k.mat(CommonTiles.SCRIPT, 0xFF4A3C34).onSouth(0.0, -0.06, 0.56, 0.07, 0.104, 0, i % 2 == 0 ? 0.3 : 0.53, 1, i % 2 == 0 ? 0.52 : 0.72);
			k.sign((int) (k.r(40 + i) * 16), 0xFF4A3C34, -0.1, 0, 0.104, 0.18);
			k.mat(CommonTiles.IRON).box(-0.02, 0.05, 0.1, 0.02, 0.08, 0.115);
			k.end();
		}

		k.mat(CommonTiles.TUFT, 0xFFFFFFFF).cross(CommonTiles.TUFT, 0xFFFFFFFF, 0.2, 0, -0.1, 0.5, 0.4, 2, 20);
	}

	/** One poster on a wall; variant 0..7: wanted, voyage, lamp up, music, the wheel, a list, a child's picture, a chart. */
	private static void poster(Kit k) {
		int kind = k.kind(8);
		int more = k.v >> 3;
		k.at(0, 0.5, -0.5, 0, 0, (more % 5 - 2) * 1.6);
		k.mat(kind < 4 ? CommonTiles.POSTERS_A : CommonTiles.POSTERS_B, more % 3 == 1 ? 0xFFE0D8C4 : 0xFFFFFFFF);
		double s = kind == 4 || kind == 1 ? 0.42 : 0.34;
		double u = (kind & 1) * 0.5;
		double w = (kind >> 1 & 1) * 0.5;
		boolean loose = more % 3 != 0;
		// The upper part flat, the lowest strip coming off.
		k.quad(Kit.p(-s, s * 1.15, 0.012), Kit.p(-s, -s * 0.6, 0.012), Kit.p(s, -s * 0.6, 0.012), Kit.p(s, s * 1.15, 0.012), u, w, u + 0.5, w + 0.38);
		k.both(true).quad(Kit.p(-s, -s * 0.6, 0.012), Kit.p(-s, -s * 1.12, 0.012), Kit.p(s, -s * (loose ? 0.98 : 1.15), loose ? 0.13 : 0.012), Kit.p(s, -s * 0.6, 0.012), u, w + 0.38, u + 0.5, w + 0.5)
				.both(false);
		k.end();
	}

	/** Papers of many hands, pinned over each other. */
	static void papers(Kit k, double w, double h, int n, double z) {
		for (int i = 0; i < n; i++) {
			double x = (k.r(i, 0, 1) - 0.5) * (w - 0.3);
			double y = (k.r(i + 50, 0, 1) - 0.5) * (h - 0.35);
			k.at(x, y, z + i * 0.0025, 0, 0, k.r(i + 100, -7, 7));
			int kind = (int) (k.r(i + 150) * 10);
			double s = k.r(i + 200, 0.11, 0.19);

			if (kind < 8) {
				double u = (kind & 1) * 0.5;
				double v = (kind >> 1 & 1) * 0.5;
				k.mat(kind < 4 ? CommonTiles.POSTERS_A : CommonTiles.POSTERS_B, k.pick(i + 250, 0xFFFFFFFF, 0xFFE8E0D0, 0xFFF0E8E0)).onSouth(-s, -s * 1.1, s, s * 1.1, 0, u, v, u + 0.5, v + 0.5);
			} else {
				k.mat(CommonTiles.CANVAS, k.pick(i + 250, 0xFFF0E4C4, 0xFFE4E8DC, 0xFFF4E0D0)).onSouth(-s, -s, s, s, 0, 0.1, 0.1, 0.4, 0.4);
				k.mat(CommonTiles.SCRIPT, 0xFF4A4440).onSouth(-s * 0.85, -s * 0.8, s * 0.85, s * 0.85, 0.001, 0, 0.3, 1, 1);
			}

			k.mat(CommonTiles.PAINT, k.pick(i + 300, Kit.RED, Kit.OCHRE, Kit.TEAL)).onSouth(-0.012, s * 0.9, 0.012, s * 0.9 + 0.024, 0.0015, 0.4, 0.4, 0.45, 0.45);
			k.end();
		}
	}

	private static void notices(Kit k) {
		k.at(0, 0.5, -0.5);
		papers(k, 1.0, 1.0, 7, 0.006);
		k.end();
	}

	/** A projector with a picture of light above it (2 wide, 2.7 high). */
	private static void holoBillboard(Kit k) {
		int kind = k.kind(2);
		int tone = new int[] {0xFFFFFFFF, 0xFFFFD8B0, 0xFFC8D8FF}[(k.v >> 1) % 3];
		k.mat(CommonTiles.PAINT_PANEL, 0xFFB8C0BC).bev(-0.9, 0, -0.24, 0.9, 0.3, 0.24, 0.05);
		k.mat(CommonTiles.LOUVRE).onSouth(-0.7, 0.06, -0.3, 0.24, 0.244, 0, 0, 1, 1).onNorth(0.2, 0.06, 0.7, 0.24, -0.244, 0, 0, 1, 1);
		k.mat(CommonTiles.SWITCHES).onSouth(0.3, 0.06, 0.62, 0.24, 0.244, 0, 0, 1, 0.55);
		k.mat(CommonTiles.IRON);

		for (int s = -1; s <= 1; s += 2) {
			k.bev(s * 0.98 - 0.06, 0, -0.1, s * 0.98 + 0.06, 2.75, 0.1, 0.02);
			k.mat(InteriorAtlas.WHITE, 0xFF8CF0E0).bright().box(s * 0.915 - 0.006, 0.5, -0.03, s * 0.915 + 0.006, 2.6, 0.03, s < 0 ? Kit.EAST : Kit.WEST).lit().mat(CommonTiles.IRON);
		}

		k.mat(CommonTiles.PAINT, 0xFFB8C0BC).bev(-1.06, 2.68, -0.13, 1.06, 2.84, 0.13, 0.03, Kit.ALL);
		k.holo(kind == 0 ? CommonTiles.HOLO_A : CommonTiles.HOLO_B, tone, 235);
		k.onSouth(-0.86, 0.46, 0.86, 2.6, 0.02, 0, 0, 1, 1).onNorth(-0.86, 0.46, 0.86, 2.6, -0.02, 0, 0, 1, 1).lit();
		k.mat(CommonTiles.CABLES).soft(0.03, 5, 0.8, 0.12, -0.22, 0.86, 0.05, -0.42, 1.2, 0.03, -0.5, 1.6, 0.03, -0.46);
	}

	// --- Cloth ---------------------------------------------------------------------------------------------

	/** A long banner on a wall, 0.9 wide, from 1 above the origin down to 1.6 below it; its picture by variant. */
	private static void banner(Kit k) {
		int c = k.pick(1, 0xFF3F7F7A, 0xFFA84A38, 0xFF465A78, 0xFFC08A3A);
		k.mat(CommonTiles.BOARD_BROWN).bar(-0.56, 0.92, -0.42, 0.56, 0.92, -0.42, 0.024, 0.024, 6).ball(-0.58, 0.92, -0.42, 0.04, 6, 4).ball(0.58, 0.92, -0.42, 0.04, 6, 4);
		k.mat(CommonTiles.IRON).box(-0.42, 0.9, -0.5, -0.39, 0.95, -0.4).box(0.39, 0.9, -0.5, 0.42, 0.95, -0.4);
		k.mat(CommonTiles.CANVAS, c).both(true).surface(5, 7, (a, b) -> {
			double tip = b > 0.8 ? (b - 0.8) * 5 : 0;
			return Kit.p((a - 0.5) * 0.92, 0.95 - b * 2.3 - tip * 0.3 * (1 - Math.abs(a - 0.5) * 2), -0.42 + 0.025 * Math.sin(a * 9) * (0.3 + b) + (b < 0.02 ? 0.03 : 0));
		}).both(false);
		k.mat(CommonTiles.CANVAS, Kit.OCHRE);

		for (int s = -1; s <= 1; s += 2) {
			k.onSouth(s * 0.4 - 0.025, -1.25, s * 0.4 + 0.025, 0.9, -0.385, 0, 0, 0.1, 1);
		}

		k.sign(k.v & 15, 0xFFF4E2B4, 0, 0.3, -0.38, 0.62);
		k.mat(CommonTiles.STENCIL, 0xFFF4E2B4).quarter(1, -0.28, -0.6, 0.28, -0.2, -0.38);
		k.mat(CommonTiles.SCRIPT, 0xFFF4E2B4).onSouth(-0.3, -0.95, 0.3, -0.75, -0.38, 0, 0, 1, 0.28);
	}

	/** A mast with a long pennant in the wind, 4.4 high. */
	/** A post for the end of a line, which is made fast at its variant / 8 blocks: a grey pole, a turn of rope, stones about its foot. */
	private static void linePost(Kit k) {
		double h = k.v / 8.0;
		double r = 0.05 + 0.004 * h;
		k.mat(CommonTiles.WOOD_GREY).bar(0, -0.12, 0, 0, h + 0.14, 0, r + 0.02, r, 7);
		k.mat(CommonTiles.ROPE).hoop(0, h, 0, r + 0.012, 0.018, 8, 4, 1).hoop(0, h - 0.04, 0, r + 0.012, 0.018, 8, 4, 1);
		k.mat(CommonTiles.ROCK);

		for (int i = 0; i < 4; i++) {
			double a = i * 1.7 + k.v;
			k.rock(Math.cos(a) * 0.15, 0.03, Math.sin(a) * 0.15, 0.1, 0.07, 0.09, i + k.v, false);
		}
	}

	private static void flagPole(Kit k) {
		int c = k.pick(1, 0xFF7FA39B, 0xFFB9654A, 0xFFD8B061, 0xFF6F8296, 0xFF8FA06C);
		int c2 = k.pick(2, 0xFFF0E8D8, 0xFFE8DCC0, 0xFF3E5A62);
		k.mat(CommonTiles.BOARD_GREY).bar(0, 0, 0, 0, 4.3, 0, 0.055, 0.03, 7);
		k.mat(CommonTiles.IRON).lathe(7, 0.1, 0, 0.1, 0.06, 0.065, 0.12).ball(0, 4.34, 0, 0.055, 7, 4);
		k.mat(CommonTiles.ROPE).tube(0.01, 4, false, 0.05, 1.1, 0.04, 0.07, 2.6, 0.05, 0.05, 4.2, 0.03).box(-0.02, 1.05, 0.03, 0.02, 1.12, 0.09);
		boolean swallow = k.kind(2) == 0;

		for (int half = 0; half < 2; half++) {
			int h = half;
			k.mat(CommonTiles.CANVAS, half == 0 ? c : c2).both(true).surface(7, 1, (a, b) -> {
				double w = 0.85 * (1 - a * (swallow ? 0.25 : 0.8));
				double v = (h + b) * 0.5;
				double cut = swallow && a > 0.8 ? Math.abs(v - 0.5) * 0.6 * (a - 0.8) * 5 : 0;
				double y = 4.15 - (0.85 - w) / 2 * (swallow ? 1 : 1) - v * w - a * a * 0.25;
				return Kit.p(0.05 + a * (1.75 + cut) - (swallow && a > 0.99 ? (0.5 - Math.abs(v - 0.5)) * 0.5 : 0), y + 0.05 * Math.sin(a * 8), 0.14 * Math.sin(a * 7.5 + 0.4) * a);
			}).both(false);
		}
	}

	/** A sleeve that shows the wind, 3.2 high. */
	private static void windSock(Kit k) {
		k.mat(CommonTiles.PAINT, Kit.SALT).bar(0, 0, 0, 0, 3.2, 0, 0.05, 0.035, 7);
		k.mat(CommonTiles.PAINT, Kit.RED).bar(0, 0.9, 0, 0, 1.3, 0, 0.051, 0.049, 7).bar(0, 1.8, 0, 0, 2.2, 0, 0.047, 0.045, 7);
		k.mat(CommonTiles.IRON).lathe(7, 0.13, 0, 0.13, 0.05, 0.06, 0.1).ball(0, 3.22, 0, 0.05, 6, 4);
		k.hoop(0.32, 3.02, 0, 0.2, 0.012, 10, 4, 0).bar(0, 3.1, 0, 0.32, 3.2, 0, 0.01, 0.01, 4).bar(0, 3.0, 0, 0.32, 2.84, 0, 0.01, 0.01, 4);
		int c = k.pick(1, Kit.ORANGE, Kit.RED, Kit.TEAL);

		for (int i = 0; i < 5; i++) {
			int j = i;
			k.mat(CommonTiles.CANVAS, i % 2 == 0 ? c : 0xFFF4EEE0).both(true).surface(8, 1, (a, b) -> {
				double t = (j + b) / 5;
				double r = 0.2 - 0.11 * t;
				double ang = Math.PI * 2 * a;
				return Kit.p(0.32 + t * 1.55, 3.02 - t * t * 0.75 + Math.cos(ang) * r, Math.sin(ang) * r + 0.08 * Math.sin(t * 6));
			}).both(false);
		}
	}

	/** On a roof's ridge: a rod with the four winds and a ship, a fish or a bird cut from sheet copper. */
	private static void weatherVane(Kit k) {
		int kind = k.kind(3);
		k.mat(CommonTiles.IRON).lathe(6, 0.09, 0, 0.07, 0.06, 0.03, 0.12).bar(0, 0.05, 0, 0, 1.3, 0, 0.018, 0.012, 5);
		k.bar(-0.24, 0.62, 0, 0.24, 0.62, 0, 0.009, 0.009, 4).bar(0, 0.62, -0.24, 0, 0.62, 0.24, 0.009, 0.009, 4).ball(0, 0.62, 0, 0.035, 6, 4);

		for (int i = 0; i < 4; i++) {
			k.at(0, 0.62, 0, i * 90).box(0.24, -0.035, -0.006, 0.27, 0.035, 0.006).end();
		}

		k.at(0, 1.18, 0, k.r(1, 0, 360));
		k.mat(CommonTiles.RUST, 0xFF8FC0A8).bar(-0.42, 0, 0, 0.42, 0, 0, 0.01, 0.01, 4).both(true);
		k.quad(Kit.p(0.42, 0.06, 0), Kit.p(0.42, -0.06, 0), Kit.p(0.56, 0, 0), Kit.p(0.56, 0, 0), 0, 0, 0.3, 0.3);
		k.quad(Kit.p(-0.56, 0.09, 0), Kit.p(-0.5, 0, 0), Kit.p(-0.36, 0, 0), Kit.p(-0.4, 0.06, 0), 0, 0, 0.3, 0.3);
		int tile = kind == 0 ? CommonTiles.SIGNS_D : CommonTiles.SIGNS_A;
		k.mat(tile, 0xFF7FB8A0).quarter(kind == 0 ? 1 : 0, -0.26, 0.0, 0.26, 0.5, 0.0);

		if (kind == 2) {
			k.mat(CommonTiles.RUST, 0xFF8FC0A8).quad(Kit.p(0.0, 0.62, 0), Kit.p(-0.12, 0.44, 0), Kit.p(0.05, 0.4, 0), Kit.p(0.16, 0.5, 0), 0, 0, 0.3, 0.3);
		}

		k.both(false).end();
	}

	/** A shop's awning on a wall (origin: the wall cell its frame is screwed to), its front edge 1.35 out and lower; striped. */
	private static void awning(Kit k, double w) {
		int c = k.pick(1, Kit.TEAL, Kit.RED, Kit.OCHRE, Kit.NAVY, Kit.SEA, Kit.ORANGE);
		int plain = 0xFFF2EAD8;
		int stripes = (int) Math.round(w / 0.34);
		double x0 = -w / 2;
		double step = w / stripes;
		double sag = 0.05 + 0.05 * k.r(2);
		boolean patched = k.r(3) < 0.5;
		k.both(true);

		for (int i = 0; i < stripes; i++) {
			double xa = x0 + i * step;
			k.mat(CommonTiles.CANVAS, i % 2 == 0 ? c : plain);
			k.surface(1, 4, (a, b) -> {
				double x = xa + a * step;
				double droop = sag * Math.sin(Math.PI * b) * (0.6 + 0.4 * Math.abs(Math.sin((x - x0) / w * Math.PI * 2)));
				return Kit.p(x, 0.78 - b * 0.55 - droop, -0.49 + b * 1.35);
			});
			// The scalloped hem.
			k.quad(Kit.p(xa, 0.23, 0.86), Kit.p(xa + step * 0.12, 0.06, 0.87), Kit.p(xa + step * 0.88, 0.06, 0.87), Kit.p(xa + step, 0.23, 0.86), 0, 0.6, 0.4, 0.8);
			k.quad(Kit.p(xa + step * 0.12, 0.06, 0.87), Kit.p(xa + step * 0.35, 0.015, 0.87), Kit.p(xa + step * 0.65, 0.015, 0.87), Kit.p(xa + step * 0.88, 0.06, 0.87), 0, 0.8, 0.4, 0.85);
		}

		if (patched) {
			k.mat(CommonTiles.BURLAP, 0xFFE0C8A8);
			double x = k.r(4, -w * 0.3, w * 0.3);
			// Sewn onto the cloth, so it follows the way that hangs.
			k.surface(2, 2, (a, b) -> {
				double t = 0.43 + 0.2 * b;
				double px = x - 0.14 + 0.27 * a + 0.03 * b;
				double droop = sag * Math.sin(Math.PI * t) * (0.6 + 0.4 * Math.abs(Math.sin((px - x0) / w * Math.PI * 2)));
				return Kit.p(px, 0.79 - t * 0.55 - droop, -0.485 + t * 1.35);
			}, null, 0, 0, 0.3, 0.3);
		}

		k.both(false);
		k.mat(CommonTiles.IRON).bar(x0, 0.77, -0.48, -x0, 0.77, -0.48, 0.022, 0.022, 5).bar(x0, 0.22, 0.85, -x0, 0.22, 0.85, 0.018, 0.018, 5);

		for (int s = -1; s <= 1; s += 2) {
			k.bar(s * (w / 2 - 0.03), 0.12, -0.5, s * (w / 2 - 0.03), 0.21, 0.84, 0.015, 0.015, 5).box(s * (w / 2 - 0.03) - 0.03, 0.06, -0.5, s * (w / 2 - 0.03) + 0.03, 0.18, -0.48);
		}
	}

	/** A folding rack with washing, for yards, roofs and rooms. */
	private static void airer(Kit k) {
		k.mat(CommonTiles.BOARD_GREY);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * 0.6, 0, -0.4, s * 0.6, 1.15, 0.24, 0.04, 0.025).beam(s * 0.56, 0, 0.4, s * 0.56, 1.15, -0.24, 0.04, 0.025);
		}

		k.bar(-0.62, 1.12, 0.23, 0.62, 1.12, 0.23, 0.014, 0.014, 5).bar(-0.62, 1.12, -0.23, 0.62, 1.12, -0.23, 0.014, 0.014, 5).bar(-0.62, 0.55, -0.04, 0.62, 0.55, -0.04, 0.014, 0.014, 5);
		int n = 0;

		for (double z : new double[] {0.23, -0.23}) {
			k.at(0, 0, z);
			garment(k, n == 0 ? 0 : 3, Kit.p(-0.5, 1.13, 0), Kit.p(-0.02, 1.13, 0), k.pick(1 + n, Kit.CLOTHS), 1 + n + k.v);
			garment(k, n == 0 ? 3 : 2, Kit.p(0.1, 1.13, 0), Kit.p(0.52, 1.13, 0), k.pick(4 + n, Kit.CLOTHS), 4 + n + k.v);
			k.end();
			n++;
		}
	}
}
