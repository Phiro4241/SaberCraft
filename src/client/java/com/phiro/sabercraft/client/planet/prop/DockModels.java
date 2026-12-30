package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.TechTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.prop.CommonProps;

/** Phase 34: the shapes of {@link com.phiro.sabercraft.planet.prop.DockProps}. */
final class DockModels {
	private static final int RUSTY = 0xFFB4623A;
	private static final int[] GIRDERS = {Kit.OCHRE, Kit.TEAL, Kit.RED, Kit.SALT, RUSTY, Kit.GREY, Kit.OCHRE, Kit.TEAL};

	private DockModels() {
	}

	static void init() {
		PropModels.add("quay_lamp_post", Kit.of(DockModels::lampPost));
		PropModels.add("quay_lamp_head", Kit.of(k -> lampHead(k, false)));
		PropModels.add("quay_lamp_head_lit", Kit.of(k -> lampHead(k, true)));
		PropModels.add("lattice", Kit.of(DockModels::lattice));
		PropModels.add("span_wire", Kit.of(k -> line(k, HarbourTiles.WIRE_DRUM, 0.0, 0.035)));
		PropModels.add("span_hawser", Kit.of(k -> line(k, CommonTiles.ROPE, 0.12, 0.075)));
		PropModels.add("slip_rail_4", Kit.of(DockModels::slipRail));
		PropModels.add("slip_cradle", Kit.of(DockModels::cradle));
		PropModels.add("davit", Kit.of(DockModels::davit));
		PropModels.add("ship_frame", Kit.of(DockModels::frame));
		PropModels.add("dock_wheel", Kit.of(DockModels::wheel));
		PropModels.add("engine_telegraph", Kit.of(DockModels::telegraph));
		PropModels.add("dock_telescope", Kit.of(DockModels::telescope));
		PropModels.add("harbour_book", Kit.of(DockModels::book));
		PropModels.add("plan_table", Kit.of(DockModels::plan));
		PropModels.add("bench_note", Kit.of(DockModels::benchNote));
		PropModels.add("coil_big", Kit.of(k -> coil(k, 0.105, 0.17, 0xFFB87048, 0xFF5C5448)));
		PropModels.add("coil_shiny", Kit.of(k -> coil(k, 0.05, 0.1, 0xFFFFE0A0, 0xFFF4F8FC)));
		PropModels.add("dock_letters", Kit.of(DockModels::letters));
		PropModels.add("gate_gear", Kit.of(DockModels::gear));
		PropModels.add("checkpoint_barrier", Kit.of(k -> barrier(k, false)));
		PropModels.add("checkpoint_barrier_up", Kit.of(k -> barrier(k, true)));
		PropModels.add("checkpoint_scanner", Kit.of(DockModels::scanner));
		PropModels.add("checkpoint_sign", Kit.of(DockModels::checkSign));
		PropModels.add("training_dummy", Kit.of(DockModels::dummy));
		PropModels.add("practice_rack", Kit.of(DockModels::rack));
		PropModels.add("droid_husk", Kit.of(DockModels::husk));
		PropModels.add("droid_parts", Kit.of(DockModels::parts));
		PropModels.add("jack_stand", Kit.of(DockModels::jack));
		PropModels.add("kite", Kit.of(DockModels::kite));
	}

	// --- The lamp ------------------------------------------------------------------------------------

	/** The great lamp's post, 7.3 high: a mast of pressed sheet on a cast foot, four fins that stiffen it, rungs for the one who lights it, a bronze plate. */
	private static void lampPost(Kit k) {
		k.mat(TechTiles.GRAPHITE);
		k.lathe(8, 0.86, 0, 0.86, 0.14, 0.72, 0.2, 0.72, 0.5, 0.6, 0.58);
		k.mat(TechTiles.CASING, 0xFFC4CCC8).lathe(8, 0.58, 0.56, 0.5, 0.72, 0.46, 1.3, 0.33, 1.5);
		k.mat(TechTiles.ENAMEL, 0xFF8FA8A8).staves(8, 0.31, 1.48, 0.27, 3.3, 0.235, 5.4, 0.21, 6.62);
		k.mat(TechTiles.GRAPHITE);
		k.lathe(8, 0.3, 1.95, 0.35, 1.97, 0.35, 2.17, 0.3, 2.2).lathe(8, 0.27, 3.4, 0.32, 3.42, 0.32, 3.58, 0.26, 3.62).lathe(8, 0.23, 5.5, 0.28, 5.52, 0.28, 5.66, 0.22, 5.7);
		// The table its head rests on.
		k.lathe(8, 0.21, 6.55, 0.3, 6.7, 0.3, 6.85, 0.66, 7.12, 0.66, 7.3, 0, 7.3);

		for (int i = 0; i < 4; i++) {
			// Struts under the table, fins at the foot.
			k.at(0, 0, 0, i * 90 + 45);
			k.mat(CommonTiles.STEEL).beam(0.2, 6.05, 0, 0.6, 7.14, 0, 0.05, 0.07);
			k.mat(TechTiles.ENAMEL, 0xFF8FA8A8).box(0.4, 0.55, -0.03, 0.56, 1.0, 0.03, Kit.ALL & ~(Kit.WEST | Kit.DOWN));
			k.mat(TechTiles.GRAPHITE).bev(0.6, 0, -0.13, 0.98, 0.16, 0.13, 0.03).bolts(0.88, 0.17, 0, 0.88, 0.17, 0, 1, 0.09);
			k.end();
		}

		// Rungs up one side, the bar the ladder leans on, a ring where lines were made fast.
		for (int i = 0; i < 13; i++) {
			double y = 1.75 + i * 0.34;
			double r = 0.3 - 0.095 * (y - 1.48) / 5.1;
			k.mat(CommonTiles.RUST).bar(-0.17, y, r + 0.13, 0.17, y, r + 0.13, 0.018, 0.018, 5).bar(-0.17, y, r + 0.13, -0.1, y, r - 0.03, 0.015, 0.015, 4).bar(0.17, y, r + 0.13, 0.1, y, r - 0.03, 0.015, 0.015, 4);
		}

		k.mat(CommonTiles.IRON).bar(-0.75, 6.0, 0, 0.75, 6.0, 0, 0.03, 0.03, 6).ball(-0.78, 6.0, 0, 0.06, 6, 4).ball(0.78, 6.0, 0, 0.06, 6, 4);
		k.hoop(0.5, 0.82, 0, 0.12, 0.025, 10, 5, 0);
		// The plate: a lamp in bronze, lines worn off by hands.
		k.mat(HarbourTiles.BRONZE).at(0, 0.72, 0.45, 0, -4, 0).bev(-0.17, 0, -0.02, 0.17, 0.34, 0.03, 0.02).end();
		k.sign(9, 0xFF5E4320, 0, 0.93, 0.489, 0.2);
		k.mat(CommonTiles.RUST).lathe(8, 0.785, 0.0, 0.782, 0.05);
		k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, 0.5, 0.012, 0.7, 1.1);
		k.spot(HarbourTiles.BARNACLES, 0xFFFFFFFF, -0.7, 0.012, 0.4, 0.6);
	}

	/** Its head: a lantern a grown person could stand in. Dead: salt on blind panes, one is out. Lit: seen from the middle of the basin. */
	private static void lampHead(Kit k, boolean lit) {
		k.at(0, 0, 0).size(1.3);
		int n = 8;
		double low = 0.66;
		double high = 0.92;
		double h = 1.75;
		k.mat(CommonTiles.IRON, 0xFFF0F4F4).lathe(n, 0, 0, 0.5, 0, 0.8, 0.12, 0.8, 0.2, low + 0.04, 0.26);
		k.lathe(n, high - 0.02, h + 0.16, high + 0.2, h + 0.2, high + 0.2, h + 0.3, high * 0.8, h + 0.55, high * 0.42, h + 0.72, 0.3, h + 0.76, 0.3, h + 0.98, 0.42, h + 1.02, 0.42, h + 1.08, 0.2, h + 1.24, 0, h + 1.34);

		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2 * i / n;
			double b = Math.PI * 2 * (i + 1) / n;
			double ca = Math.cos(a);
			double sa = Math.sin(a);
			k.mat(CommonTiles.IRON, 0xFFFFFFFF).beam(ca * low, 0.2, sa * low, ca * high, h + 0.2, sa * high, 0.08, 0.08);
			// A clamp over each edge.
			k.at(ca * (high + 0.17), h + 0.28, sa * (high + 0.17)).lathe(4, 0.07, 0, 0.07, 0.05, 0, 0.05).end();
			boolean out = !lit && i == 5;

			if (!out) {
				if (lit) {
					k.mat(CommonTiles.LAMP_WARM).bright();
				} else {
					k.mat(CommonTiles.LAMP_DEAD, 0xFFE0ECE8);
				}

				double q = 0.97;
				double lo = low * q;
				double hi = high * q;
				k.quad(Kit.p(Math.cos(b) * hi, h + 0.16, Math.sin(b) * hi), Kit.p(Math.cos(b) * lo, 0.26, Math.sin(b) * lo), Kit.p(ca * lo, 0.26, sa * lo), Kit.p(ca * hi, h + 0.16, sa * hi), 0.04, 0.02, 0.96, 0.98);
				k.lit();
			}

			// A bar across the panes, one upright in the middle.
			double mid = (low + high) / 2 + 0.01;
			k.mat(CommonTiles.IRON).beam(ca * mid, 0.2 + h / 2, sa * mid, Math.cos(b) * mid, 0.2 + h / 2, Math.sin(b) * mid, 0.045, 0.05);
		}

		if (lit) {
			k.mat(CommonTiles.FLAME).bright().cross(CommonTiles.FLAME, 0xFFFFFFFF, 0, 0.28, 0, 0.5, 0.9, 2, 20);
			// Its glow in the air.
			k.holo(CommonTiles.GLOW_SPOT, 0xFFFFC878, 120).both(true);

			for (int i = 0; i < 4; i++) {
				k.at(0, 1.1, 0, i * 45);
				k.quad(Kit.p(-3.4, 3.4, 0), Kit.p(-3.4, -3.4, 0), Kit.p(3.4, -3.4, 0), Kit.p(3.4, 3.4, 0), 0, 0, 1, 1);
				k.end();
			}

			k.lit().both(false);
		} else {
			// The cold burner behind the glass that is out, an old nest on it.
			k.mat(HarbourTiles.BRONZE).lathe(8, 0.2, 0.26, 0.16, 0.5, 0.07, 0.56, 0.07, 0.8, 0.14, 0.86, 0.14, 0.94, 0, 0.94);
			k.mat(CommonTiles.SHRUB).both(true);
			k.surface(6, 2, (a, b) -> {
				double t = a * Math.PI * 2;
				double r = 0.16 + 0.17 * b;
				return Kit.p(-0.28 + Math.cos(t) * r, 0.44 - 0.14 * b, -0.3 + Math.sin(t) * r);
			});
			k.both(false);
			k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, 0.3, h + 0.6, 0.3, 0.6);
		}

		// A little ship on top turns no more.
		k.mat(CommonTiles.IRON).bar(0, h + 1.3, 0, 0, h + 2.05, 0, 0.025, 0.018, 5).bar(-0.5, h + 1.72, 0, 0.42, h + 1.72, 0, 0.018, 0.018, 4);
		k.mat(CommonTiles.SIGNS_D, 0xFF3E4648).both(true).quad(Kit.p(-0.42, h + 2.4, 0), Kit.p(-0.42, h + 1.74, 0), Kit.p(0.42, h + 1.74, 0), Kit.p(0.42, h + 2.4, 0), 0.5, 0, 1, 0.5);
		k.both(false).end();
	}

	// --- Lines and girders ---------------------------------------------------------------------------

	/** A rope or a steel cable between two points; its length and rise are in its number. */
	private static void line(Kit k, int tile, double sag, double radius) {
		double l = CommonProps.spanLength(k.v) / 2;
		double h = CommonProps.spanRise(k.v) / 2;

		if (sag == 0.0) {
			k.mat(tile).bar(-l, -h, 0, l, h, 0, radius, radius, 5);
		} else {
			k.mat(tile).rope(-l, -h, 0, l, h, 0, l * sag * 0.5, radius);
		}
	}

	private static void lattice(Kit k) {
		int length = (k.v & 7) + 1;
		double pitch = Math.toRadians(k.v >> 3 & 127);
		double half = new double[] {0.2, 0.4, 0.65, 0.95}[k.v >> 10 & 3];
		int taper = k.v >> 12 & 3;
		int paint = GIRDERS[k.v >> 14 & 7];
		double y = Math.sin(pitch);
		double z = Math.cos(pitch);
		double h0 = taper == 2 ? half * 0.35 : half;
		double h1 = taper == 1 ? half * 0.35 : half;
		truss(k, paint, Kit.p(0, -y * length / 2.0, -z * length / 2.0), Kit.p(0, y * length / 2.0, z * length / 2.0), h0, h1, Math.max(1, (int) Math.round(length / (half * 2.2))));
	}

	/** A girder of four chords with crossed bars between, from a to b in the plane x = 0; its half width at both ends. */
	private static void truss(Kit k, int paint, Vector3f a, Vector3f b, double h0, double h1, int bays) {
		Vector3f d = new Vector3f(b).sub(a);
		double length = d.length();
		d.normalize();
		Vector3f up = new Vector3f(0, d.z, -d.y);
		Vector3f[][] rings = new Vector3f[bays + 1][4];

		for (int i = 0; i <= bays; i++) {
			double t = i / (double) bays;
			double h = h0 + (h1 - h0) * t;
			Vector3f m = new Vector3f(a).add(new Vector3f(d).mul((float) (length * t)));

			for (int e = 0; e < 4; e++) {
				double sx = e == 0 || e == 3 ? -h : h;
				double sy = e < 2 ? -h : h;
				rings[i][e] = new Vector3f(m).add((float) sx, 0, 0).add(new Vector3f(up).mul((float) sy));
			}
		}

		k.mat(HarbourTiles.LATTICE, paint).both(true);

		for (int i = 0; i < bays; i++) {
			for (int e = 0; e < 4; e++) {
				int f = (e + 1) % 4;
				k.quad(rings[i][f], rings[i][e], rings[i + 1][e], rings[i + 1][f], 0, 0, 1, 1);
			}
		}

		k.both(false).mat(CommonTiles.PAINT, Kit.shade(paint, 0.9));
		double w = 0.06 + Math.max(h0, h1) * 0.1;

		for (int e = 0; e < 4; e++) {
			Vector3f p = rings[0][e];
			Vector3f q = rings[bays][e];
			k.beam(p.x, p.y, p.z, q.x, q.y, q.z, w, w);
		}
	}

	// --- The slip ------------------------------------------------------------------------------------

	/** Four blocks of the slip's two rails: they fall by 2 towards +z (+4: level). 0 whole, 1 a rail bent up, 2 one is gone, 3 sleepers rotten. */
	private static void slipRail(Kit k) {
		int kind = k.v & 3;
		double fall = (k.v & 4) != 0 ? 0.0 : 0.5;
		double lift = (k.v & 4) != 0 ? 0.0 : 0.3;

		for (int i = 0; i < 5; i++) {
			double z = -1.6 + i * 0.8;

			if (kind == 3 && i % 2 == 1 || kind == 1 && i == 3) {
				continue;
			}

			double x = kind == 3 ? 0.35 : 0;
			double y = lift - z * fall;
			k.mat(i % 3 == 1 ? CommonTiles.WOOD_TAR : CommonTiles.BOARD_GREY).at(0, y, z, kind == 3 ? 5 : k.r(i, -2.5, 2.5));
			k.board(-1.75 + x, -0.18, -0.14, 1.7, 0.02, 0.14);
			k.end();
		}

		for (int s = -1; s <= 1; s += 2) {
			double x = s * 1.25;

			if (kind == 2 && s > 0) {
				// Only the chairs it lay in.
				for (int i = 0; i < 5; i++) {
					double z = -1.6 + i * 0.8;
					k.mat(CommonTiles.RUST).box(x - 0.1, lift - z * fall, z - 0.07, x + 0.1, lift - z * fall + 0.06, z + 0.07);
				}

				continue;
			}

			double end = kind == 1 && s < 0 ? 0.4 : 2.0;
			double y0 = lift + 2.0 * fall + 0.11;
			double y1 = lift - end * fall + 0.11;
			k.mat(CommonTiles.RUST).beam(x, y0 - 0.07, -2, x, y1 - 0.07, end, 0.15, 0.04);
			k.mat(CommonTiles.RUST, 0xFFB09890).beam(x, y0, -2, x, y1, end, 0.045, 0.12);
			k.mat(CommonTiles.STEEL, 0xFFC8B8B0).beam(x, y0 + 0.07, -2, x, y1 + 0.07, end, 0.09, 0.05);

			if (kind == 1 && s < 0) {
				k.mat(CommonTiles.RUST).beam(x, y1, end, x - 0.18, y1 + 0.22, end + 0.75, 0.09, 0.14).beam(x - 0.18, y1 + 0.22, end + 0.75, x - 0.55, y1 + 0.75, end + 1.25, 0.09, 0.14);
			}
		}
	}

	/** The carriage ships were let down on: beams on eight wheels, padded arms at the sides. */
	private static void cradle(Kit k) {
		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.RUST).box(s * 1.25 - 0.12, 0.24, -2.2, s * 1.25 + 0.12, 0.5, 2.2);

			for (double z : new double[] {-1.8, -0.7, 0.7, 1.8}) {
				k.mat(CommonTiles.IRON).at(s * 1.25, 0.24, z, 0, 0, 90).lathe(10, 0, -0.1, 0.2, -0.1, 0.23, -0.06, 0.23, 0.02, 0.17, 0.04, 0.17, 0.1, 0, 0.1).end();
			}

			for (double z : new double[] {-1.5, 1.5}) {
				k.mat(CommonTiles.WOOD_TAR).beam(s * 1.35, 0.45, z, s * 1.5, 1.7, z, 0.18, 0.18);
				k.mat(CommonTiles.RUST).beam(s * 1.3, 0.5, z, s * 0.75, 0.5, z, 0.1, 0.1).beam(s * 0.7, 0.45, z, s * 1.42, 1.15, z, 0.07, 0.07);
				k.mat(CommonTiles.LEATHER, 0xFF8A7466).beam(s * 1.28, 1.05, z, s * 1.36, 1.72, z, 0.12, 0.3);
			}
		}

		for (double z : new double[] {-1.5, 0, 1.5}) {
			k.mat(CommonTiles.WOOD_TAR).box(-1.4, 0.5, z - 0.16, 1.4, 0.68, z + 0.16);
		}

		k.mat(CommonTiles.WOOD_GREY).box(-0.2, 0.68, -2.0, 0.2, 0.84, 2.0);
		// The eye the cable went to.
		k.mat(CommonTiles.IRON).hoop(0, 0.42, -2.35, 0.16, 0.04, 10, 5, 0).box(-0.08, 0.34, -2.25, 0.08, 0.5, -1.6);
		k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, 0.6, 0.69, 0, 0.9);
	}

	/** An iron arm for a boat, 2.6 high, reaching 1.7 to +z; its block at (0, 2.3, 1.65). */
	private static void davit(Kit k) {
		k.mat(CommonTiles.IRON).bev(-0.22, 0, -0.22, 0.22, 0.12, 0.22, 0.03).lathe(8, 0.13, 0.1, 0.13, 0.4, 0.1, 0.46);
		k.mat(CommonTiles.PAINT, Kit.shade(Kit.SALT, 0.9)).tube(0.075, 6, false, 0, 0.3, 0, 0, 1.7, 0, 0, 2.2, 0.15, 0, 2.5, 0.5, 0, 2.62, 1.0, 0, 2.58, 1.45, 0, 2.5, 1.68);
		k.mat(CommonTiles.WOOD_BROWN).bev(-0.06, 2.18, 1.56, 0.06, 2.44, 1.76, 0.03);
		k.mat(CommonTiles.IRON).hoop(0, 2.46, 1.66, 0.06, 0.015, 8, 4, 0);
		k.mat(CommonTiles.ROPE).rope(0, 2.35, 1.6, 0.05, 1.0, 0.1, 0.25, 0.018).hoop(0, 0.98, 0.1, 0.12, 0.03, 10, 4, 2);
	}

	// --- The ship in the hall --------------------------------------------------------------------------

	/** One frame of a steel ship, 7.4 wide and 6.4 high. 0 whole with its deck beams, 1 bare, 2 cut off at one side, 3 the lower half only. */
	private static void frame(Kit k) {
		int kind = k.v & 3;
		int paint = (k.v & 4) != 0 ? 0xFFC46A4A : RUSTY;
		double[][] curve = {{0, 0.1}, {1.3, 0.22}, {2.3, 0.6}, {3.0, 1.3}, {3.38, 2.3}, {3.5, 3.6}, {3.55, 5.0}, {3.6, 6.4}};

		for (int s = -1; s <= 1; s += 2) {
			int to = kind == 3 ? 4 : kind == 2 && s > 0 ? 5 : 7;

			for (int i = 0; i < to; i++) {
				double x0 = curve[i][0] * s;
				double x1 = curve[i + 1][0] * s;
				k.mat(CommonTiles.RUST, i < 4 ? paint : 0xFFFFFFFF).beam(x0, curve[i][1], 0, x1, curve[i + 1][1], 0, 0.05, 0.34);
				k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.85)).beam(x0 * 1.03, curve[i][1] - 0.13, 0, x1 * 1.03, curve[i + 1][1] - 0.13 * (i < 3 ? 1 : 0), 0, 0.2, 0.05);
			}

			if (kind == 2 && s > 0 || kind == 3) {
				// Where the torch went through: still blue.
				k.mat(HarbourTiles.HEAT_METAL).box(curve[to][0] * s - 0.19, curve[to][1] - 0.1, -0.035, curve[to][0] * s + 0.19, curve[to][1] + 0.06, 0.035);
			}
		}

		// The floor plate and the lower deck.
		k.mat(CommonTiles.RUST).box(-2.2, 0.35, -0.04, 2.2, 0.8, 0.04);
		k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.9)).box(-2.45, 0.8, -0.1, 2.45, 0.86, 0.1);

		if (kind == 0 || kind == 2) {
			k.mat(CommonTiles.RUST).box(-3.4, 3.4, -0.05, 3.4, 3.62, 0.05).box(-3.5, 3.6, -0.11, 3.5, 3.66, 0.11);
			k.mat(CommonTiles.STEEL).bar(-1.2, 0.8, 0, -1.2, 3.4, 0, 0.06, 0.06, 6).bar(1.2, 0.8, 0, 1.2, 3.4, 0, 0.06, 0.06, 6);
		}

		if (kind == 0) {
			k.mat(CommonTiles.RUST).box(-3.5, 6.2, -0.05, 3.5, 6.42, 0.05).box(-3.55, 6.4, -0.11, 3.55, 6.46, 0.11);
		}
	}

	// --- Bridge, lookout, office -----------------------------------------------------------------------

	private static void wheel(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN).bev(-0.2, 0, -0.28, 0.2, 0.08, 0.2, 0.02).bev(-0.13, 0.08, -0.2, 0.13, 0.98, 0.05, 0.03);
		k.mat(HarbourTiles.BRONZE).latheAt(0, 0.98, -0.08, 8, 0.15, 0, 0.17, 0.05, 0.14, 0.14, 0, 0.18);
		k.mat(HarbourTiles.DIAL).onTop(-0.12, -0.2, 0.12, 0.04, 1.165, 0, 0, 1, 1);
		double y = 0.86;
		double z = 0.16;
		k.mat(CommonTiles.WOOD_BROWN).hoop(0, y, z, 0.37, 0.034, 16, 6, 2);
		k.mat(HarbourTiles.BRONZE).hoop(0, y, z + 0.032, 0.37, 0.012, 16, 4, 2).at(0, y, z, 0, 90, 0).lathe(8, 0, -0.14, 0.06, -0.14, 0.09, -0.05, 0.09, 0.03, 0.03, 0.07, 0, 0.07).end();

		for (int i = 0; i < 8; i++) {
			double a = Math.PI * 2 * i / 8 + 0.2;
			double c = Math.cos(a);
			double s = Math.sin(a);
			k.mat(CommonTiles.WOOD_BROWN).bar(c * 0.07, y + s * 0.07, z, c * 0.4, y + s * 0.4, z, 0.017, 0.02, 5).bar(c * 0.4, y + s * 0.4, z, c * 0.54, y + s * 0.54, z, 0.016, 0.027, 5);
		}
	}

	private static void telegraph(Kit k) {
		k.mat(HarbourTiles.BRONZE).lathe(10, 0.2, 0, 0.2, 0.05, 0.12, 0.09, 0.07, 0.2, 0.07, 0.75, 0.11, 0.8);
		k.at(0, 1.0, 0, 0, 0, 90).lathe(14, 0, -0.09, 0.2, -0.09, 0.23, -0.07, 0.23, 0.07, 0.2, 0.09, 0, 0.09).end();
		k.mat(HarbourTiles.DIAL).onEast(-0.19, 0.81, 0.19, 1.19, 0.094, 0, 0, 1, 1).onWest(-0.19, 0.81, 0.19, 1.19, -0.094, 0, 0, 1, 1);
		k.mat(CommonTiles.IRON).bar(0.12, 1.0, 0, 0.12, 1.22, 0.2, 0.012, 0.012, 4).bar(-0.12, 1.0, 0, -0.12, 1.22, 0.2, 0.012, 0.012, 4).bar(-0.12, 1.22, 0.2, 0.12, 1.22, 0.2, 0.012, 0.012, 4);
		k.mat(CommonTiles.PAINT, Kit.RED).bar(-0.05, 1.22, 0.2, 0.05, 1.22, 0.2, 0.028, 0.028, 6);
	}

	private static void telescope(Kit k) {
		for (int i = 0; i < 3; i++) {
			double a = Math.PI * 2 * i / 3 + Math.PI / 2;
			k.mat(CommonTiles.WOOD_BROWN).beam(Math.cos(a) * 0.42, 0, Math.sin(a) * 0.42, Math.cos(a) * 0.05, 1.12, Math.sin(a) * 0.05, 0.045, 0.03);
		}

		k.mat(HarbourTiles.BRONZE).lathe(7, 0.07, 1.08, 0.07, 1.2, 0, 1.2);
		k.at(0, 1.3, 0, 0, 90, 0).lathe(8, 0, -0.62, 0.035, -0.62, 0.035, -0.4, 0.05, -0.4, 0.05, -0.05, 0.062, -0.05, 0.062, 0.45, 0.085, 0.5, 0.085, 0.62, 0, 0.62).end();
	}

	/**
	 * A small table with a sea chart over it, on that what the kitchen had: a plate, and a sugar bowl
	 * with its lid on, where a town and a station would have been shown.
	 */
	private static void plan(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN).bev(-0.6, 0.72, -0.42, 0.6, 0.77, 0.42, 0.015, Kit.ALL).box(-0.52, 0.62, -0.34, 0.52, 0.72, 0.34);

		for (int s = -1; s <= 1; s += 2) {
			for (int e = -1; e <= 1; e += 2) {
				k.bar(s * 0.5, 0, e * 0.32, s * 0.5, 0.64, e * 0.32, 0.03, 0.038, 6);
			}
		}

		k.mat(HarbourTiles.CHART).both(true).at(0, 0.775, 0, 3).onTop(-0.56, -0.39, 0.56, 0.39, 0, 0, 0, 1, 1).end().both(false);
		HomeKitchen.plate(k, -0.24, 0.777, 0.1, 0.13, 0);
		k.mat(HomeTiles.CROCKERY, 0xFFB8D8D0).scale(0.45).latheAt(0.27, 0.777, -0.13, 12, 0.05, 0, 0.08, 0.025, 0.088, 0.07, 0.07, 0.1, 0.076, 0.105, 0.05, 0.13, 0.014, 0.138).scale(0)
				.ball(0.27, 0.925, -0.13, 0.02, 7, 5);
	}

	/** A sheet torn from a block, written on in a hurry; whoever left it laid a spanner on it. */
	private static void benchNote(Kit k) {
		k.at(0, 0.002, 0, 8).mat(CommonTiles.CANVAS, 0xFFF8F0DC).both(true).onTop(-0.13, -0.16, 0.13, 0.16, 0, 0, 0, 1, 1).both(false);
		k.mat(CommonTiles.SCRIPT, 0xFF30343C).onTop(-0.11, -0.14, 0.11, 0.13, 0.002, 0, 0, 1, 1).end();
	}

	/** A coil of wire between two discs, standing. */
	private static void coil(Kit k, double r, double h, int wire, int disc) {
		k.mat(CommonTiles.STEEL, disc).lathe(12, r, 0, r, h * 0.12, 0, h * 0.12);
		k.mat(CommonTiles.PIPE, wire).latheAt(0, h * 0.12, 0, 12, r * 0.8, 0, r * 0.86, h * 0.12, r * 0.8, h * 0.25, r * 0.86, h * 0.38, r * 0.8, h * 0.5, r * 0.86, h * 0.64, r * 0.8, h * 0.76);
		k.mat(CommonTiles.STEEL, disc).latheAt(0, h * 0.88, 0, 12, r, 0, r, h * 0.12, r * 0.25, h * 0.12, r * 0.25, h * 0.2, 0, h * 0.2);
		// Two ends of the wire stand out.
		k.mat(CommonTiles.PIPE, wire).bar(r * 0.8, h * 0.3, 0, r * 1.25, h * 0.55, r * 0.3, r * 0.05, r * 0.05, 4);
	}

	/** The harbour book on its stand: a line in it is still open. */
	private static void book(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN).bev(-0.28, 0, -0.2, 0.28, 0.07, 0.2, 0.02).bev(-0.09, 0.07, -0.09, 0.09, 0.98, 0.07, 0.02);
		k.mat(HarbourTiles.CARVED, 0xFF9A6A44).box(-0.095, 0.3, 0.071, 0.095, 0.7, 0.075, Kit.SOUTH);
		k.at(0, 0.98, 0, 0, 24, 0);
		k.mat(CommonTiles.WOOD_BROWN).bev(-0.42, -0.03, -0.3, 0.42, 0.02, 0.3, 0.015).box(-0.42, 0.02, 0.26, 0.42, 0.07, 0.3);
		k.mat(CommonTiles.LEATHER, 0xFF6E3A30).box(-0.37, 0.02, -0.26, 0.37, 0.04, 0.25);
		k.mat(CommonTiles.CANVAS).box(-0.35, 0.04, -0.245, -0.01, 0.1, 0.235).box(0.01, 0.04, -0.245, 0.35, 0.085, 0.235);
		k.mat(HarbourTiles.LEDGER).onTop(-0.35, -0.245, -0.01, 0.235, 0.102, 0, 0, 0.5, 1).onTop(0.01, -0.245, 0.35, 0.235, 0.087, 0.5, 0, 1, 1);
		k.mat(CommonTiles.PAINT, 0xFFA83A30).box(0.0, 0.09, 0.0, 0.03, 0.105, 0.34);
		k.end();
		// Pen and ink.
		k.mat(HarbourTiles.GLASS_PORT, 0xFF2E3A44).latheAt(0.36, 1.12, -0.24, 6, 0.045, 0, 0.045, 0.05, 0.02, 0.07);
	}

	/** Big letters on a frame, 6 wide and 1.3 high, for a gate or a wall: name of the place, a ship. Colours by its number. */
	private static void letters(Kit k) {
		int paint = Kit.PAINTS[Math.floorMod(k.v, 4)];
		k.mat(CommonTiles.IRON).box(-3.0, 0.08, -0.46, 3.0, 0.16, -0.38).box(-3.0, 1.12, -0.46, 3.0, 1.2, -0.38);

		for (int i = 0; i < 7; i++) {
			k.box(-2.9 + i * 0.96, 0.0, -0.5, -2.84 + i * 0.96, 1.28, -0.42);
		}

		int[] glyphs = {0, 1, 2, 3, 1, 0, 2};

		for (int i = 0; i < 7; i++) {
			if (i == 3) {
				k.sign(13, paint, -2.5 + i * 0.84, 0.64, -0.33, 1.05);
				k.mat(CommonTiles.PAINT_PANEL, 0xFF46545A).box(-0.5, 0.06, -0.38, 0.5, 1.22, -0.345);
				continue;
			}

			double x = -2.5 + i * 0.84 + (i > 3 ? 0.0 : 0.0);
			k.at(x, 0.64, -0.34, 0, 0, k.r(i, -2.0, 2.0) + (i == 5 ? 9 : 0));
			k.mat(HarbourTiles.PAD_SIGNS, Kit.shade(paint, 0.55)).both(true).quarter(glyphs[i], -0.42, -0.52, 0.42, 0.52, -0.05);
			k.both(false).mat(HarbourTiles.PAD_SIGNS, paint).quarter(glyphs[i], -0.42, -0.52, 0.42, 0.52, 0.0);
			k.end();
		}
	}

	/** A great toothed wheel before a wall, 2.8 across, with its bearing. */
	private static void gear(Kit k) {
		double r = 1.18;
		k.at(0, 0, -0.22, 0, 90, 0);
		k.mat(CommonTiles.RUST).lathe(20, r - 0.24, -0.1, r, -0.1, r, 0.1, r - 0.24, 0.1, r - 0.24, -0.1).mat(CommonTiles.IRON).lathe(10, 0, -0.24, 0.16, -0.24, 0.3, -0.12, 0.3, 0.14, 0.14, 0.2, 0.14, 0.3, 0, 0.3);
		k.end();

		for (int i = 0; i < 20; i++) {
			double a = Math.PI * 2 * i / 20;
			double c = Math.cos(a);
			double s = Math.sin(a);

			if (i == 13) {
				continue;
			}

			k.mat(CommonTiles.RUST).beam(c * r * 0.98, s * r * 0.98, -0.22, c * (r + 0.17), s * (r + 0.17), -0.22, 0.17, 0.2);
		}

		for (int i = 0; i < 6; i++) {
			double a = Math.PI * 2 * i / 6 + 0.3;
			k.mat(CommonTiles.RUST, 0xFFE0C8C0).beam(Math.cos(a) * 0.25, Math.sin(a) * 0.25, -0.22, Math.cos(a) * (r - 0.2), Math.sin(a) * (r - 0.2), -0.22, 0.12, 0.14);
		}
	}

	// --- The checkpoint ------------------------------------------------------------------------------

	private static final int WHITE = 0xFFDDE2E6;
	private static final int DULL = 0xFF8E979E;

	/** A barrier across a street 5 wide (along x), its post at -x. */
	private static void barrier(Kit k, boolean up) {
		k.at(-2.5, 0, 0);
		k.mat(CommonTiles.PAINT_PANEL, WHITE).bev(-0.22, 0, -0.22, 0.22, 1.08, 0.22, 0.04);
		k.mat(CommonTiles.PAINT, DULL).bev(-0.26, 0, -0.26, 0.26, 0.1, 0.26, 0.02).bev(-0.24, 1.08, -0.24, 0.24, 1.16, 0.24, 0.02);
		k.mat(CommonTiles.LAMP_WARM, up ? 0xFF90FFB0 : 0xFFFF5040).bright().ball(0, 1.22, 0, 0.09, 8, 4).lit();
		k.mat(CommonTiles.SWITCHES).onSouth(-0.14, 0.55, 0.14, 0.9, 0.226, 0, 0, 1, 1);
		k.at(0, 0.95, 0.0, 0, 0, up ? 68 : 0);
		k.mat(CommonTiles.PAINT, DULL).bev(-0.62, -0.13, -0.12, -0.24, 0.13, 0.12, 0.03);

		for (int i = 0; i < 9; i++) {
			k.mat(CommonTiles.PAINT, i % 2 == 0 ? 0xFFB8443A : WHITE).box(0.22 + i * 0.52, -0.07, -0.05, 0.74 + i * 0.52, 0.07, 0.05);
		}

		k.mat(CommonTiles.LAMP_WARM, 0xFFFF5040).bright().box(4.9, -0.05, -0.04, 4.98, 0.05, 0.04).lit();
		k.end();
		k.end();

		if (!up) {
			k.mat(CommonTiles.PAINT, DULL).box(2.32, 0, -0.05, 2.42, 0.88, 0.05);
		}
	}

	/** Two pillars one walks between (along z); a red line runs down their inner sides. */
	private static void scanner(Kit k) {
		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.PAINT_PANEL, WHITE).bev(s * 1.35 - 0.14, 0, -0.28, s * 1.35 + 0.14, 2.55, 0.28, 0.05);
			k.mat(CommonTiles.PAINT, 0xFF3A4046).bev(s * 1.35 - 0.19, 0, -0.33, s * 1.35 + 0.19, 0.14, 0.33, 0.03);
			k.mat(CommonTiles.PAINT, 0xFF2A2E32).box(s * 1.21 - 0.006, 0.3, -0.12, s * 1.21 + 0.006, 2.35, 0.12);
			k.mat(CommonTiles.LAMP_WARM, 0xFFFF4A3A).bright().box(s * 1.2 - 0.012, 0.35, -0.02, s * 1.2 + 0.012, 2.3, 0.02).lit();
		}

		k.mat(CommonTiles.PAINT_PANEL, WHITE).bev(-1.52, 2.55, -0.22, 1.52, 2.78, 0.22, 0.05);
		k.mat(CommonTiles.SCREEN).bright().onSouth(-0.45, 2.58, 0.45, 2.75, 0.228, 0, 0.05, 1, 0.25).lit();
		k.mat(CommonTiles.CABLES).soft(0.03, 5, 1.52, 2.6, 0, 1.75, 2.2, 0.02, 1.66, 1.0, 0.05, 1.72, 0.04, 0.1, 2.2, 0.03, 0.3);
	}

	/** An order screwed to a wall: white board, black bar, the wheel, a red line; the salt gets at it already. */
	private static void checkSign(Kit k) {
		k.mat(CommonTiles.PAINT_PANEL, WHITE).bev(-0.55, 0, -0.5, 0.55, 1.5, -0.44, 0.02);
		k.mat(CommonTiles.PAINT, 0xFF2E3338).box(-0.55, 1.12, -0.442, 0.55, 1.5, -0.432);
		k.mat(CommonTiles.POSTERS_B).quarter(0, -0.17, 1.13, 0.19, 1.49, -0.43);
		k.mat(CommonTiles.SCRIPT, 0xFF24282C).onSouth(-0.46, 0.25, 0.46, 1.05, -0.436, 0, 0, 1, 1);
		k.mat(CommonTiles.PAINT, 0xFFB8443A).box(-0.55, 0.1, -0.442, 0.55, 0.17, -0.434);

		if (k.kind(2) == 1) {
			// Someone drew on it.
			k.mat(CommonTiles.STENCIL, 0xFF3A8A80).at(0.15, 0.45, -0.43, 0, 0, 12).quarter(1, -0.3, -0.25, 0.3, 0.25, 0).end();
		}
	}

	// --- Training deck, droid yard, workshop -------------------------------------------------------------

	/** A post with a stuffed coat, a bucket or a helmet for a head, arms that turn: hit it. */
	private static void dummy(Kit k) {
		int kind = k.kind(3);
		k.mat(CommonTiles.BOARD_GREY).box(-0.4, 0, -0.06, 0.4, 0.1, 0.06).box(-0.06, 0, -0.4, 0.06, 0.1, 0.4).bar(0, 0, 0, 0, kind == 1 ? 1.79 : 1.5, 0, 0.06, 0.05, 7);
		k.mat(kind == 1 ? CommonTiles.CANVAS_WORN : CommonTiles.BURLAP, k.pick(1, 0xFFE8DCC4, 0xFFB8C4BC, 0xFFD0A890));
		k.lathe(8, 0.12, 0.72, 0.22, 0.8, 0.25, 1.05, 0.24, 1.3, 0.12, 1.42, 0, 1.44);
		k.mat(CommonTiles.ROPE).hoop(0, 0.92, 0, 0.235, 0.022, 12, 4, 1).hoop(0, 1.2, 0, 0.25, 0.022, 12, 4, 1);
		k.at(0, 1.26, 0, k.r(2, -30, 30));
		k.mat(CommonTiles.BOARD_BROWN).bar(-0.72, 0, 0, 0.72, 0, 0, 0.035, 0.035, 6);
		k.mat(CommonTiles.LEATHER).bar(0.38, 0, 0, 0.66, 0, 0, 0.06, 0.06, 6);
		k.end();

		switch (kind) {
			case 0 -> {
				k.mat(CommonTiles.WOOD_BROWN).lathe(8, 0.14, 1.45, 0.17, 1.76, 0, 1.76);
				k.mat(CommonTiles.PAINT, 0xFF3A3A3A).box(-0.09, 1.6, 0.13, -0.04, 1.66, 0.165).box(0.04, 1.6, 0.13, 0.09, 1.66, 0.165);
			}
			case 1 -> {
				// A soldier's old helmet.
				k.mat(CommonTiles.PAINT, WHITE).ball(0, 1.62, 0, 0.17, 0.19, 0.18, 9, 6, -40, 90);
				k.mat(CommonTiles.PAINT, 0xFF2A2E32).box(-0.13, 1.6, 0.14, 0.13, 1.66, 0.178).box(-0.05, 1.47, 0.13, 0.05, 1.53, 0.165);
			}
			default -> {
				k.mat(CommonTiles.BURLAP).ball(0, 1.62, 0, 0.15, 0.18, 0.15, 8, 6, -90, 90);
				k.mat(CommonTiles.PAINT, 0xFFB8443A).box(-0.05, 1.54, 0.13, 0.05, 1.56, 0.155);
			}
		}

		// Cuts, burnt black.
		k.mat(HarbourTiles.TAR).at(0, 1.08, 0.235, 0, 0, 38).box(-0.17, -0.013, 0, 0.17, 0.013, 0.012).end().at(0.02, 0.95, 0.24, 0, 0, -50).box(-0.12, -0.01, 0, 0.12, 0.01, 0.012).end();
	}

	/** A rack with wooden blades and staffs. */
	private static void rack(Kit k) {
		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.BOARD_GREY).box(s * 0.74 - 0.04, 0, -0.05, s * 0.74 + 0.04, 1.25, 0.05).box(s * 0.74 - 0.04, 0, -0.26, s * 0.74 + 0.04, 0.08, 0.26);
		}

		k.box(-0.74, 0.95, -0.03, 0.74, 1.05, 0.03).box(-0.74, 0.25, -0.03, 0.74, 0.35, 0.05);

		for (int i = 0; i < 6; i++) {
			if (k.r(i) < 0.18) {
				continue;
			}

			double x = -0.58 + i * 0.23;
			double top = i % 3 == 2 ? 1.62 : 1.3;
			k.mat(CommonTiles.BOARD_BROWN, k.pick(9 + i, 0xFFFFFFFF, 0xFFD8C8B0, 0xFFB8A890)).bar(x, 0.28, 0.12, x + k.r(20 + i, -0.03, 0.03), top, 0.06, 0.028, 0.022, 6);
			k.mat(CommonTiles.CANVAS, k.pick(30 + i, Kit.CLOTHS)).bar(x, 0.3, 0.12, x, 0.56, 0.105, 0.036, 0.036, 6);
		}
	}

	/** A dock droid that is off: 0 sits against something, 1 stands without a head, 2 stands with its chest open. */
	private static void husk(Kit k) {
		int kind = k.kind(3);
		int paint = k.pick(1, Kit.OCHRE, Kit.TEAL, Kit.GREY, Kit.RED);
		double hip = kind == 0 ? 0.24 : 0.78;

		for (int s = -1; s <= 1; s += 2) {
			if (kind == 0) {
				k.mat(CommonTiles.STEEL).beam(s * 0.14, 0.2, 0, s * 0.18, 0.17, 0.42, 0.11, 0.11).beam(s * 0.18, 0.17, 0.42, s * 0.2, 0.1, 0.82, 0.09, 0.09);
				k.mat(CommonTiles.PAINT, paint).bev(s * 0.2 - 0.08, 0, 0.78, s * 0.2 + 0.08, 0.26, 0.9, 0.02);
			} else {
				k.mat(CommonTiles.STEEL).beam(s * 0.14, hip, 0, s * 0.17, 0.42, 0.05, 0.1, 0.1).beam(s * 0.17, 0.42, 0.05, s * 0.17, 0.08, 0, 0.09, 0.09);
				k.mat(CommonTiles.PAINT, paint).bev(s * 0.17 - 0.09, 0, -0.1, s * 0.17 + 0.09, 0.1, 0.2, 0.02);
			}

			double hand = kind == 0 ? 0.12 : hip - 0.12;
			k.mat(CommonTiles.STEEL).ball(s * 0.33, hip + 0.62, 0, 0.1, 7, 5).beam(s * 0.35, hip + 0.6, 0, s * 0.42, hip + 0.28, 0.02, 0.08, 0.08).beam(s * 0.42, hip + 0.28, 0.02, s * 0.36, hand + 0.1, 0.24, 0.07, 0.07);
			k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.8)).box(s * 0.36 - 0.05, hand, 0.2, s * 0.36 + 0.05, hand + 0.13, 0.3);
		}

		k.mat(CommonTiles.PAINT_PANEL, paint).bev(-0.2, hip - 0.06, -0.14, 0.2, hip + 0.12, 0.14, 0.03, Kit.ALL);
		k.mat(CommonTiles.STEEL).bar(0, hip + 0.1, 0, 0, hip + 0.24, 0, 0.08, 0.08, 7);
		k.mat(CommonTiles.PAINT_PANEL, paint).bev(-0.27, hip + 0.22, -0.18, 0.27, hip + 0.74, 0.18, 0.05, Kit.ALL);
		k.mat(CommonTiles.HAZARD).box(-0.275, hip + 0.26, -0.185, 0.275, hip + 0.34, 0.185, Kit.SIDES);

		if (kind == 2) {
			k.mat(CommonTiles.PAINT, 0xFF2A2E32).box(-0.15, hip + 0.38, 0.181, 0.15, hip + 0.68, 0.184).mat(CommonTiles.MACHINE).onSouth(-0.14, hip + 0.39, 0.14, hip + 0.67, 0.186, 0, 0, 1, 1);
			k.mat(CommonTiles.PAINT_PANEL, paint).at(0.15, hip + 0.38, 0.18, 70).box(0, 0, 0, 0.3, 0.3, 0.02).end();
			k.mat(CommonTiles.CABLES).soft(0.013, 4, 0.05, hip + 0.45, 0.18, 0.08, hip + 0.3, 0.3, 0.02, hip + 0.1, 0.32, 0.06, hip - 0.1, 0.28);
		}

		k.mat(CommonTiles.STEEL).bar(0, hip + 0.72, 0, 0, hip + 0.82, 0, 0.05, 0.05, 6);

		if (kind == 1) {
			k.mat(CommonTiles.CABLES).soft(0.012, 4, 0, hip + 0.8, 0, 0.05, hip + 0.9, 0.03, 0.12, hip + 0.86, 0.06).soft(0.012, 4, 0, hip + 0.8, 0, -0.06, hip + 0.93, -0.02, -0.1, hip + 0.84, 0.05);
		} else {
			k.at(0, hip + 0.82, 0, kind == 0 ? 18 : -8, kind == 0 ? 24 : 0, 0);
			k.mat(CommonTiles.PAINT, paint).bev(-0.13, 0, -0.13, 0.13, 0.22, 0.13, 0.04, Kit.ALL);
			k.mat(CommonTiles.LAMP_DEAD).box(-0.09, 0.09, 0.125, 0.09, 0.15, 0.14);
			k.mat(CommonTiles.IRON).bar(0.09, 0.2, -0.05, 0.11, 0.42, -0.08, 0.01, 0.006, 4);
			k.end();
		}
	}

	/** A box of heads, hands and joints. */
	private static void parts(Kit k) {
		k.mat(CommonTiles.PAINT_PANEL, k.pick(1, Kit.PAINTS)).box(-0.55, 0, -0.35, 0.55, 0.04, 0.35).box(-0.55, 0, -0.35, 0.55, 0.4, -0.31).box(-0.55, 0, 0.31, 0.55, 0.34, 0.35).box(-0.55, 0, -0.35, -0.51, 0.4, 0.35)
				.box(0.51, 0, -0.35, 0.55, 0.4, 0.35);
		k.mat(CommonTiles.SCRAP).onTop(-0.51, -0.31, 0.51, 0.31, 0.24, 0, 0, 1, 1);

		for (int i = 0; i < 3; i++) {
			k.at(-0.34 + i * 0.32, 0.28, k.r(i, -0.12, 0.12), k.r(4 + i, 0, 360), k.r(8 + i, -40, 40), k.r(12 + i, -30, 30));
			k.mat(CommonTiles.PAINT, k.pick(20 + i, Kit.PAINTS)).bev(-0.12, 0, -0.12, 0.12, 0.2, 0.12, 0.04).mat(CommonTiles.LAMP_DEAD).box(-0.08, 0.08, 0.115, 0.08, 0.13, 0.13);
			k.end();
		}

		k.mat(CommonTiles.STEEL).beam(0.2, 0.25, 0.1, 0.5, 0.72, 0.18, 0.06, 0.06).ball(0.2, 0.27, 0.1, 0.07, 6, 4).beam(0.5, 0.72, 0.18, 0.38, 0.9, 0.3, 0.05, 0.05).beam(-0.45, 0.22, 0.1, -0.66, 0.5, 0.25, 0.05, 0.05);
	}

	/** A trestle with a screw, for whatever has to come off the ground. */
	private static void jack(Kit k) {
		k.mat(CommonTiles.HAZARD).box(-0.7, 0.32, -0.08, 0.7, 0.45, 0.08);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.PAINT, Kit.OCHRE).beam(s * 0.5, 0.34, 0, s * 0.55, 0, 0.33, 0.07, 0.07).beam(s * 0.5, 0.34, 0, s * 0.55, 0, -0.33, 0.07, 0.07);
			k.mat(CommonTiles.LEATHER, 0xFF4A4038).box(s * 0.4 - 0.14, 0.45, -0.1, s * 0.4 + 0.14, 0.5, 0.1);
		}

		k.mat(CommonTiles.STEEL).bar(0, 0.05, 0, 0, 0.34, 0, 0.05, 0.05, 6).bar(-0.2, 0.18, 0.05, 0.2, 0.18, 0.05, 0.015, 0.015, 4);
	}

	/** A kite of paper and sticks on a wall or under a ceiling: a gull with patches, its tail hangs. */
	private static void kite(Kit k) {
		k.at(0, 0, -0.42, 0, 0, k.r(1, -18, 18));
		int cloth = k.pick(2, 0xFFE8D8B0, 0xFFB9654A, 0xFF7FA39B, 0xFFD8B061);
		k.mat(CommonTiles.CANVAS, cloth).both(true);
		k.quad(Kit.p(-0.85, 0.35, 0.05), Kit.p(-0.05, -0.25, 0), Kit.p(0, 0.2, 0.09), Kit.p(-0.3, 0.55, 0.05), 0, 0, 1, 1);
		k.quad(Kit.p(0.3, 0.55, 0.05), Kit.p(0, 0.2, 0.09), Kit.p(0.05, -0.25, 0), Kit.p(0.85, 0.35, 0.05), 0, 0, 1, 1);
		k.mat(CommonTiles.CANVAS, Kit.shade(cloth, 0.75)).quad(Kit.p(-0.16, 0.5, 0.06), Kit.p(-0.05, -0.6, 0.02), Kit.p(0.05, -0.6, 0.02), Kit.p(0.16, 0.5, 0.06), 0, 0, 0.4, 1);
		k.both(false).mat(CommonTiles.BOARD_GREY).bar(-0.86, 0.35, 0.04, 0.86, 0.35, 0.04, 0.012, 0.012, 4).bar(0, 0.62, 0.05, 0, -0.62, 0.01, 0.012, 0.012, 4);
		k.mat(CommonTiles.ROPE).soft(0.008, 3, 0, -0.6, 0.02, 0.12, -0.85, 0.05, -0.08, -1.1, 0.03, 0.1, -1.4, 0.05);
		k.end();
	}
}
