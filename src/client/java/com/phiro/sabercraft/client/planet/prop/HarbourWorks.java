package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.TechTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: the working harbour: cranes and gantries, containers and pallets, fuel, landing lights, marks on the pads, engines. */
final class HarbourWorks {
	private HarbourWorks() {
	}

	static void init() {
		PropModels.add("crane_base", Kit.of(HarbourWorks::craneBase));
		PropModels.add("crane_tower_4", Kit.of(HarbourWorks::craneTower));
		PropModels.add("crane_top", Kit.of(HarbourWorks::craneTop));
		PropModels.add("crane_hook", Kit.of(HarbourWorks::craneHook));
		PropModels.add("crane_quay", Kit.of(HarbourWorks::craneQuay));
		PropModels.add("gantry_leg", Kit.of(HarbourWorks::gantryLeg));
		PropModels.add("gantry_beam_4", Kit.of(HarbourWorks::gantryBeam));
		PropModels.add("container", Kit.of(k -> container(k, false)));
		PropModels.add("container_open", Kit.of(k -> container(k, true)));
		PropModels.add("cargo_pallet", Kit.of(HarbourWorks::cargoPallet));
		PropModels.add("fuel_pump", TechModels.tech(HarbourWorks::fuelPump));
		PropModels.add("fuel_hose", Kit.of(HarbourWorks::fuelHose));
		PropModels.add("fuel_tank", Kit.of(HarbourWorks::fuelTank));
		PropModels.add("engine_nacelle", Kit.of(HarbourWorks::engineNacelle));

		for (String off : new String[] {"", "_off"}) {
			boolean lit = off.isEmpty();
			PropModels.add("landing_light" + off, Kit.of(k -> landingLight(k, lit)));
			PropModels.add("landing_post" + off, Kit.of(k -> landingPost(k, lit)));
			PropModels.add("floodlight" + off, Kit.of(k -> floodlight(k, lit)));
		}

		PropModels.add("pad_arrow", Kit.of(k -> padMark(k, 0, 0, 0.5, 0.5, 2.0, 2.0)));
		PropModels.add("pad_corner", Kit.of(k -> padMark(k, 0, 0.5, 0.5, 1, 2.0, 2.0)));
		PropModels.add("pad_number", Kit.of(HarbourWorks::padNumber));
		PropModels.add("pad_line_4", Kit.of(HarbourWorks::padLine));
		PropModels.add("pad_ring", Kit.of(HarbourWorks::padRing));
	}

	// --- Cranes --------------------------------------------------------------------------------------------

	/** The harbour's cranes are of one paint; 0 ochre, 1 teal, 2 red, 3 rusty white. */
	private static int cranePaint(Kit k) {
		return new int[] {Kit.OCHRE, Kit.TEAL, Kit.RED, Kit.SALT}[Math.floorMod(k.v, 4)];
	}

	/** A lattice girder between two cross sections (x half width, y0, y1 at z0 and z1), with chords and see-through sides. */
	private static void girder(Kit k, int paint, double w0, double lo0, double hi0, double z0, double w1, double lo1, double hi1, double z1, int bays) {
		k.mat(HarbourTiles.LATTICE, paint).both(true);

		for (int i = 0; i < bays; i++) {
			double s = i / (double) bays;
			double t = (i + 1) / (double) bays;
			Vector3f[] a = section(w0, lo0, hi0, z0, w1, lo1, hi1, z1, s);
			Vector3f[] b = section(w0, lo0, hi0, z0, w1, lo1, hi1, z1, t);

			for (int e = 0; e < 4; e++) {
				int f = (e + 1) % 4;
				k.quad(a[f], a[e], b[e], b[f], 0, 0, 1, 1);
			}
		}

		k.both(false).mat(CommonTiles.PAINT, Kit.shade(paint, 0.92));
		Vector3f[] a = section(w0, lo0, hi0, z0, w1, lo1, hi1, z1, 0);
		Vector3f[] b = section(w0, lo0, hi0, z0, w1, lo1, hi1, z1, 1);

		for (int e = 0; e < 4; e++) {
			k.beam(a[e].x, a[e].y, a[e].z, b[e].x, b[e].y, b[e].z, 0.09, 0.09);
		}
	}

	private static Vector3f[] section(double w0, double lo0, double hi0, double z0, double w1, double lo1, double hi1, double z1, double t) {
		double w = w0 + (w1 - w0) * t;
		double lo = lo0 + (lo1 - lo0) * t;
		double hi = hi0 + (hi1 - hi0) * t;
		double z = z0 + (z1 - z0) * t;
		return new Vector3f[] {Kit.p(-w, lo, z), Kit.p(w, lo, z), Kit.p(w, hi, z), Kit.p(-w, hi, z)};
	}

	/** The foot of the dock crane: 3 x 3, its upper side at 1.5; the tower goes on it. */
	private static void craneBase(Kit k) {
		int paint = cranePaint(k);
		k.mat(CommonTiles.ROCK, 0xFFF0ECE4).bev(-1.6, 0, -1.6, 1.6, 0.35, 1.6, 0.08);
		k.mat(HarbourTiles.CRANE, paint).bev(-1.25, 0.35, -1.25, 1.25, 1.35, 1.25, 0.06);
		k.mat(CommonTiles.IRON).bev(-1.0, 1.35, -1.0, 1.0, 1.5, 1.0, 0.03);

		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.9)).beam(sx * 1.42, 0.35, sz * 1.42, sx * 0.95, 1.42, sz * 0.95, 0.16, 0.16);
				k.mat(CommonTiles.IRON).box(sx * 1.42 - 0.17, 0.35, sz * 1.42 - 0.17, sx * 1.42 + 0.17, 0.4, sz * 1.42 + 0.17).box(sx * 1.42 - 0.04, 0.4, sz * 1.42 - 0.13, sx * 1.42 + 0.04, 0.47, sz * 1.42 - 0.05);
			}
		}

		// A door with a wheel, a vent, a switch box, a cable that goes away.
		k.mat(CommonTiles.PAINT_PANEL, Kit.shade(paint, 0.85)).bev(-0.38, 0.42, 1.25, 0.38, 1.3, 1.29, 0.02, Kit.ALL & ~Kit.NORTH);
		k.mat(CommonTiles.STEEL).hoop(0.0, 0.88, 1.36, 0.12, 0.018, 10, 4, 2).bar(-0.12, 0.88, 1.36, 0.12, 0.88, 1.36, 0.013, 0.013, 4).bar(0, 0.88, 1.29, 0, 0.88, 1.36, 0.025, 0.025, 5);
		k.mat(CommonTiles.LOUVRE, 0xFFD8D8D0).onEast(-0.5, 0.55, 0.5, 1.2, 1.262, 0, 0, 1, 1);
		k.mat(CommonTiles.PAINT, Kit.GREY).bev(-1.38, 0.6, -0.35, -1.25, 1.15, 0.1, 0.02, Kit.ALL & ~Kit.EAST);
		k.mat(CommonTiles.SWITCHES).onWest(-0.3, 0.65, 0.05, 1.1, -1.386, 0, 0, 1, 1);
		k.mat(CommonTiles.CABLES).soft(0.05, 5, -1.32, 0.62, -0.1, -1.4, 0.45, -0.1, -1.68, 0.3, -0.15, -1.75, 0.05, -0.3, -1.6, 0.05, -1.2, -1.7, 0.05, -1.9);
		k.mat(HarbourTiles.FREIGHT_MARKS, 0xFF4A4038).at(0, 0, 0, 180).quarter(3, -0.4, 0.55, 0.3, 1.2, 1.262).end();
		k.spot(CommonTiles.DIRT, 0xFFFFFFFF, 0.4, 0.36, 1.4, 0.9);
	}

	/** Four blocks of the crane's tower, 1.7 wide, with a ladder inside; as many upon each other as one likes. */
	private static void craneTower(Kit k) {
		int paint = cranePaint(k);
		double w = 0.82;
		k.at(0, 4, 0, 0, 90, 0);
		girder(k, paint, w, -w, w, 0, w, -w, w, 4, 3);
		k.end();
		k.mat(CommonTiles.IRON);

		for (int c = 0; c < 4; c++) {
			double sx = c % 2 == 0 ? -1 : 1;
			double sz = c < 2 ? -1 : 1;
			k.box(sx * w - 0.09, 0, sz * w - 0.09, sx * w + 0.09, 0.1, sz * w + 0.09).box(sx * w - 0.09, 3.9, sz * w - 0.09, sx * w + 0.09, 4.0, sz * w + 0.09);
		}

		k.mat(CommonTiles.RUST).box(-0.24, 0, -0.62, -0.2, 4, -0.58, Kit.SIDES, 1).box(0.2, 0, -0.62, 0.24, 4, -0.58, Kit.SIDES, 1);

		for (int i = 0; i < 12; i++) {
			k.bar(-0.21, 0.17 + i * 0.333, -0.6, 0.21, 0.17 + i * 0.333, -0.6, 0.014, 0.014, 4);
		}

		k.mat(CommonTiles.CABLES).bar(0.68, 0, 0.7, 0.68, 4, 0.7, 0.045, 0.045, 5);
	}

	/** The crane's head: a turning ring, a cab, the arm 7.6 to +z with stays, a counterweight behind; the cable's roller at z = 6.9, y = 1.1. */
	private static void craneTop(Kit k) {
		int paint = cranePaint(k);
		k.mat(CommonTiles.IRON).lathe(16, 1.0, 0, 1.0, 0.16, 0.9, 0.16, 0.9, 0.24).lathe(16, 0.98, 0.24, 1.08, 0.24, 1.08, 0.36, 0, 0.36);
		k.mat(HarbourTiles.CRANE, paint).bev(-0.75, 0.36, -1.5, 0.75, 1.0, 0.9, 0.05, Kit.ALL);
		// The arm and its tail.
		girder(k, paint, 0.42, 1.0, 1.75, 0.4, 0.3, 1.1, 1.55, 7.4, 8);
		k.mat(CommonTiles.PAINT, paint).box(-0.34, 1.05, 7.36, 0.34, 1.6, 7.5);
		girder(k, paint, 0.42, 1.0, 1.75, 0.4, 0.42, 1.0, 1.6, -3.0, 4);
		k.mat(CommonTiles.ROCK, 0xFFD8D4CC).bev(-0.75, 0.55, -3.3, 0.75, 1.75, -2.3, 0.06, Kit.ALL);
		k.mat(CommonTiles.HAZARD).box(-0.76, 0.6, -3.31, 0.76, 0.8, -2.29, Kit.SIDES);
		// The post with the stays.
		k.mat(CommonTiles.PAINT, paint).beam(-0.4, 1.7, 0.4, -0.08, 3.4, 0.0, 0.12, 0.12).beam(0.4, 1.7, 0.4, 0.08, 3.4, 0.0, 0.12, 0.12).beam(-0.4, 1.7, -0.7, -0.08, 3.4, 0.0, 0.1, 0.1).beam(0.4, 1.7, -0.7, 0.08, 3.4, 0.0, 0.1, 0.1)
				.box(-0.16, 3.32, -0.12, 0.16, 3.48, 0.12);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(HarbourTiles.WIRE_DRUM).bar(s * 0.1, 3.42, 0.05, s * 0.26, 1.58, 4.6, 0.022, 0.022, 4).bar(s * 0.1, 3.42, 0.05, s * 0.26, 1.56, 7.2, 0.022, 0.022, 4).bar(s * 0.1, 3.42, -0.05, s * 0.34, 1.7, -2.6, 0.03, 0.03, 4);
		}

		// The cab hangs at the arm's side, glass before.
		k.at(1.12, 0.5, 0.75);
		k.mat(CommonTiles.PAINT, Kit.mix(paint, Kit.SALT, 0.5));
		k.bev(-0.5, 0, -0.65, 0.5, 0.5, 0.55, 0.04, Kit.ALL).bev(-0.55, 1.5, -0.7, 0.55, 1.6, 0.78, 0.03, Kit.ALL);

		for (int sx = -1; sx <= 1; sx += 2) {
			k.box(sx * 0.46 - 0.04, 0.5, -0.65, sx * 0.46 + 0.04, 1.5, -0.57).beam(sx * 0.46, 0.5, 0.52, sx * 0.46, 1.5, 0.7, 0.07, 0.07);
		}

		k.box(-0.44, 0.5, -0.65, 0.44, 1.5, -0.6);
		k.mat(CommonTiles.LEATHER, 0xFF6A5648).bev(-0.22, 0.5, -0.4, 0.22, 0.72, 0.0, 0.04).bev(-0.2, 0.72, -0.44, 0.2, 1.2, -0.34, 0.03);
		k.mat(CommonTiles.SWITCHES).at(0, 0.72, 0.35, 0, -50, 0).onSouth(-0.35, -0.18, 0.35, 0.18, 0, 0, 0, 1, 1).end();
		k.glass(HarbourTiles.GLASS_PORT, 0xFFD8F0EC, 110).both(true).quad(Kit.p(-0.44, 1.5, 0.7), Kit.p(-0.44, 0.5, 0.53), Kit.p(0.44, 0.5, 0.53), Kit.p(0.44, 1.5, 0.7), 0, 0, 1, 1);
		k.onEast(-0.58, 0.5, 0.55, 1.5, 0.48, 0, 0, 1, 1).lit();
		k.end();
		// The winch with its rope over the arm to the roller, a lamp at the end.
		k.mat(HarbourTiles.WIRE_DRUM).at(0, 1.35, -1.2, 0, 0, 90).lathe(10, 0.24, -0.34, 0.24, 0.34).end().bar(0, 1.58, -1.1, 0, 1.6, 6.9, 0.02, 0.02, 4);
		k.mat(CommonTiles.IRON).at(0, 1.38, 6.9, 0, 0, 90).lathe(10, 0.0, -0.06, 0.24, -0.06, 0.2, 0, 0.24, 0.06, 0, 0.06).end().bar(-0.32, 1.38, 6.9, 0.32, 1.38, 6.9, 0.03, 0.03, 5);
		k.mat(CommonTiles.PAINT, 0xFFC04030).ball(0, 1.7, 7.42, 0.09, 6, 4);
		k.mat(HarbourTiles.FREIGHT_MARKS, 0xFF4A4038).at(0, 0, 0, -90).quarter(3, -0.3, 0.44, 0.3, 0.94, 0.755).end();
	}

	/** Cable and hook hanging from the origin's height plus one; the number's low three bits: how long the cable is (1 to 8 blocks). + 8: something hangs in it. */
	private static void craneHook(Kit k) {
		double l = 1 + (k.v & 7);
		double y = 1.0 - l;
		k.mat(HarbourTiles.WIRE_DRUM);

		for (int s = -1; s <= 1; s += 2) {
			k.bar(s * 0.09, y + 0.2, 0, s * 0.05, 1.0, 0, 0.018, 0.018, 4);
		}

		hookBlock(k, y);

		if ((k.v & 8) != 0) {
			k.mat(CommonTiles.ROPE);

			for (int sx = -1; sx <= 1; sx += 2) {
				for (int sz = -1; sz <= 1; sz += 2) {
					k.rope(0, y - 0.6, 0, sx * 0.42, y - 1.25, sz * 0.38, 0, 0.018, 1);
				}
			}

			k.at(0, y - 2.1, 0);
			CommonModels.crate(k, 0.94, 0.86, 0.86, CommonTiles.WOOD_GREY, 0xFFFFFFFF, true);
			k.end();
		}
	}

	/** The block with its two wheels and the hook, hanging down 0.75 from y + 0.25. */
	private static void hookBlock(Kit k, double y) {
		k.mat(HarbourTiles.CRANE, Kit.OCHRE).bev(-0.17, y - 0.12, -0.08, 0.17, y + 0.25, 0.08, 0.03, Kit.ALL);
		k.mat(CommonTiles.IRON).bar(0, y + 0.1, -0.12, 0, y + 0.1, 0.12, 0.05, 0.05, 6).post(0, 0, y - 0.26, y - 0.1, 0.045, 0.045, 6);
		k.tube(0.04, 6, false, 0, y - 0.24, 0, 0, y - 0.32, 0, 0.12, y - 0.4, 0, 0.15, y - 0.52, 0, 0.06, y - 0.63, 0, -0.07, y - 0.62, 0, -0.15, y - 0.52, 0, -0.16, y - 0.43, 0);
	}

	/** A small crane for the quay's edge: post, a slanting jib to +z (reach 3), a hand winch, a hook. */
	private static void craneQuay(Kit k) {
		int paint = cranePaint(k);
		k.mat(CommonTiles.ROCK).bev(-0.5, 0, -0.5, 0.5, 0.18, 0.5, 0.05);
		k.mat(CommonTiles.IRON).lathe(10, 0.34, 0.18, 0.34, 0.26, 0.2, 0.32, 0.17, 0.4);
		k.mat(CommonTiles.PIPE, paint).lathe(9, 0.17, 0.38, 0.14, 3.6, 0, 3.62);
		k.mat(CommonTiles.PAINT, paint).beam(0, 1.3, 0.1, 0, 4.2, 3.0, 0.16, 0.2).beam(0, 3.5, 0, 0, 4.2, 3.0, 0.08, 0.1).beam(0, 2.7, 0.1, 0, 2.55, 1.3, 0.07, 0.07);
		k.mat(CommonTiles.IRON).at(0, 4.24, 3.02, 0, 0, 90).lathe(10, 0, -0.05, 0.19, -0.05, 0.15, 0, 0.19, 0.05, 0, 0.05).end();
		// The winch on the post.
		k.mat(HarbourTiles.WIRE_DRUM).at(0, 1.05, -0.32, 0, 0, 90).lathe(9, 0.15, -0.2, 0.15, 0.2).end().bar(0, 1.18, -0.36, 0, 3.75, -0.1, 0.014, 0.014, 4).bar(0, 3.75, -0.1, 0, 4.42, 2.98, 0.014, 0.014, 4);
		k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.85)).box(-0.25, 0.85, -0.45, -0.21, 1.25, -0.1).box(0.21, 0.85, -0.45, 0.25, 1.25, -0.1);
		CommonModels.gear(k.at(0.3, 1.05, -0.32, 90), 0.2, 0.04, CommonTiles.IRON);
		k.end();
		k.mat(CommonTiles.STEEL).bar(0.25, 1.05, -0.32, 0.42, 1.05, -0.32, 0.02, 0.02, 5).beam(0.42, 1.05, -0.32, 0.42, 1.3, -0.5, 0.03, 0.04).mat(CommonTiles.BOARD_BROWN).bar(0.42, 1.3, -0.5, 0.6, 1.3, -0.5, 0.025, 0.025, 6);
		double y = k.r(2, 1.9, 2.9);
		k.mat(HarbourTiles.WIRE_DRUM).bar(0, y, 3.2, 0, 4.24, 3.2, 0.014, 0.014, 4);
		k.at(0, 0, 3.2);
		hookBlock(k, y - 0.2);
		k.end();
		k.spot(CommonTiles.DIRT, 0xFFFFFFFF, 0, 0.19, -0.3, 0.8);
	}

	/** A leg of a gantry over a dock: an A of two girders on wheels, 5 high; the beams (along x) go on it. */
	private static void gantryLeg(Kit k) {
		int paint = cranePaint(k);

		for (int s = -1; s <= 1; s += 2) {
			k.at(0, 0, 0, s < 0 ? 180 : 0).mat(HarbourTiles.LATTICE, paint).both(true);

			for (int i = 0; i < 4; i++) {
				double t0 = i / 4.0;
				double t1 = (i + 1) / 4.0;
				double z0 = 1.5 - 1.25 * t0;
				double z1 = 1.5 - 1.25 * t1;
				double y0 = 0.45 + 4.5 * t0;
				double y1 = 0.45 + 4.5 * t1;
				k.quad(Kit.p(-0.22, y1, z1), Kit.p(-0.22, y0, z0), Kit.p(0.22, y0, z0), Kit.p(0.22, y1, z1), 0.1, 0, 0.9, 1);
			}

			k.both(false).mat(CommonTiles.PAINT, paint).beam(-0.24, 0.45, 1.5, -0.24, 4.95, 0.25, 0.12, 0.12).beam(0.24, 0.45, 1.5, 0.24, 4.95, 0.25, 0.12, 0.12);
			k.mat(HarbourTiles.CRANE, paint).bev(-0.42, 0.24, 1.32, 0.42, 0.5, 1.68, 0.03, Kit.ALL);
			k.mat(CommonTiles.IRON);

			for (int w = -1; w <= 1; w += 2) {
				k.at(w * 0.25, 0.17, 1.5, 0, 90, 0).lathe(10, 0, -0.07, 0.17, -0.07, 0.17, 0.04, 0.2, 0.04, 0.2, 0.08, 0, 0.08).end();
			}

			k.end();
		}

		k.mat(CommonTiles.PAINT, paint).box(-0.1, 2.2, -1.0, 0.1, 2.36, 1.0).bev(-0.45, 4.9, -0.45, 0.45, 5.0, 0.45, 0.02, Kit.ALL);
		k.mat(CommonTiles.HAZARD).box(-0.43, 0.26, 1.69, 0.43, 0.48, 1.695, Kit.SOUTH).box(-0.43, 0.26, -1.695, 0.43, 0.48, -1.69, Kit.NORTH);
	}

	/** Four blocks of a gantry's beam along x, its lower side at y = 0; number & 4: a trolley with a hook on a chain is on it. */
	private static void gantryBeam(Kit k) {
		int paint = cranePaint(k);
		k.at(0, 0, 0, 90);
		girder(k, paint, 0.3, 0.12, 0.85, -2, 0.3, 0.12, 0.85, 2, 5);
		k.end();
		k.mat(CommonTiles.PAINT, paint).box(-2, 0, -0.24, 2, 0.05, 0.24).box(-2, 0.05, -0.035, 2, 0.12, 0.035);

		if ((k.v & 4) != 0) {
			k.mat(CommonTiles.IRON).box(-0.3, 0.06, -0.3, 0.3, 0.2, -0.24).box(-0.3, 0.06, 0.24, 0.3, 0.2, 0.3).box(-0.32, -0.32, -0.32, 0.32, -0.04, 0.32);
			k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.8)).bev(-0.36, -0.3, -0.2, 0.36, -0.06, 0.36, 0.03, Kit.ALL);
			k.chain(0, -0.3, 0, 1.4, 0.09);
			k.at(0, -1.95, 0);
			hookBlock(k, 0);
			k.end();
			k.mat(CommonTiles.CABLES).rope(0.36, -0.2, 0.1, 2.0, 0.0, 0.24, 0.3, 0.02, 5);
		}
	}

	// --- Cargo ------------------------------------------------------------------------------------------------

	/** A freight box, 2.44 x 2.5 x 6, its doors to +z; open: one can walk in. */
	private static void container(Kit k, boolean open) {
		int paint = k.pick(1, Kit.TEAL, Kit.RED, Kit.OCHRE, Kit.NAVY, Kit.SALT, Kit.SEA, Kit.ORANGE);
		double x = 1.22;
		double z = 3.0;
		double h = 2.5;

		for (int s = -1; s <= 1; s += 2) {
			k.at(0, 0, 0, s < 0 ? 180 : 0).mat(HarbourTiles.CONTAINER, paint);

			for (int i = 0; i < 5; i++) {
				double z0 = -z + 0.08 + (2 * z - 0.16) * i / 5;
				k.onEast(z0, 0.1, z0 + (2 * z - 0.16) / 5, h - 0.05, x - 0.03, 0, 0, 1, 1);
			}

			k.end();
		}

		k.mat(HarbourTiles.CONTAINER, paint).onNorth(-x + 0.08, 0.1, 0, h - 0.05, -z + 0.03, 0, 0, 1, 1).onNorth(0, 0.1, x - 0.08, h - 0.05, -z + 0.03, 0, 0, 1, 1);
		k.mat(HarbourTiles.HULL_PLATE, Kit.shade(paint, 0.95));

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 6; j++) {
				if (i < 2) {
					k.onTop(-x + 0.04 + i * 1.18, -z + 0.02 + j * 0.993, -x + 0.04 + (i + 1) * 1.18, -z + 0.02 + (j + 1) * 0.993, h - 0.02, 0, 0, 1, 1);
				}
			}
		}

		// The frame: posts, rails and the cast corners.
		k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.88));

		for (int sx = -1; sx <= 1; sx += 2) {
			k.box(sx * (x - 0.05) - 0.05, h - 0.1, -z, sx * (x - 0.05) + 0.05, h, z).box(sx * (x - 0.05) - 0.05, 0.02, -z, sx * (x - 0.05) + 0.05, 0.14, z);

			for (int sz = -1; sz <= 1; sz += 2) {
				k.box(sx * (x - 0.05) - 0.055, 0.02, sz * (z - 0.05) - 0.055, sx * (x - 0.05) + 0.055, h, sz * (z - 0.05) + 0.055, Kit.ALL, 1);
			}
		}

		for (int sz = -1; sz <= 1; sz += 2) {
			k.box(-x, h - 0.1, sz * (z - 0.05) - 0.05, x, h, sz * (z - 0.05) + 0.05).box(-x, 0.02, sz * (z - 0.05) - 0.05, x, 0.13, sz * (z - 0.05) + 0.05);
		}

		k.mat(CommonTiles.IRON);

		for (int c = 0; c < 8; c++) {
			double cx = (c & 1) == 0 ? -x + 0.06 : x - 0.06;
			double cz = (c & 2) == 0 ? -z + 0.08 : z - 0.08;
			double cy = (c & 4) == 0 ? 0.0 : h - 0.13;
			k.box(cx - 0.08, cy, cz - 0.1, cx + 0.08, cy + 0.15, cz + 0.1);
		}

		k.mat(HarbourTiles.FREIGHT_MARKS, k.pick(3, 0xFFF4EEE0, 0xFF3A3632));
		k.at(0, 0, 0, 90).quarter(0, 1.4, 1.35, 2.5, 2.2, x - 0.01).quarter((int) (k.r(5) * 3) + 1, -2.4, 0.5, -1.5, 1.4, x - 0.01).end();
		k.at(0, 0, 0, -90).quarter(0, 1.4, 1.35, 2.5, 2.2, x - 0.01).quarter((int) (k.r(6) * 3) + 1, -2.4, 0.9, -1.3, 2.0, x - 0.01).end();

		if (!open) {
			k.mat(HarbourTiles.CONTAINER_DOOR, paint).onSouth(-x + 0.1, 0.13, x - 0.1, h - 0.1, z - 0.02, 0, 0, 1, 1);
			k.mat(CommonTiles.STEEL);

			for (int i = 0; i < 4; i++) {
				double px = -0.78 + i * 0.36 + (i > 1 ? 0.12 : 0);
				k.bar(px, 0.16, z + 0.015, px, h - 0.13, z + 0.015, 0.02, 0.02, 5);
			}

			k.box(-0.42, 1.18, z + 0.01, -0.16, 1.23, z + 0.05).box(0.08, 1.18, z + 0.01, 0.34, 1.23, z + 0.05);
			return;
		}

		// Inside: folds in shade, a floor of boards.
		int dark = Kit.shade(Kit.mix(paint, 0xFF8A7868, 0.4), 0.55);
		k.mat(HarbourTiles.CONTAINER, dark);

		for (int s = -1; s <= 1; s += 2) {
			k.at(0, 0, 0, s < 0 ? 180 : 0);

			for (int i = 0; i < 5; i++) {
				double z0 = -z + 0.08 + (2 * z - 0.16) * i / 5;
				k.onWest(z0, 0.1, z0 + (2 * z - 0.16) / 5, h - 0.05, x - 0.08, 0, 0, 1, 1);
			}

			k.end();
		}

		k.onSouth(-x + 0.05, 0.1, x - 0.05, h - 0.05, -z + 0.08, 0, 0, 1, 1);
		k.mat(CommonTiles.CORRUGATED, dark).box(-x + 0.05, h - 0.08, -z + 0.05, x - 0.05, h - 0.07, z - 0.05, Kit.DOWN);
		k.mat(CommonTiles.WOOD_BROWN, 0xFFC8B8A8).box(-x + 0.05, 0.02, -z + 0.05, x - 0.05, 0.1, z - 0.02, Kit.UP | Kit.SOUTH);

		// The doors stand open.
		for (int s = -1; s <= 1; s += 2) {
			k.at(s * (x - 0.04), 0, z - 0.02, s < 0 ? -118 : 104 + k.r(9, 0, 30));
			double w = x - 0.1;
			double x0 = s < 0 ? 0 : -w;
			k.mat(HarbourTiles.CONTAINER_DOOR, paint).onSouth(x0, 0.13, x0 + w, h - 0.1, 0.03, s < 0 ? 0 : 0.5, 0, s < 0 ? 0.5 : 1, 1);
			k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.6)).onNorth(x0, 0.13, x0 + w, h - 0.1, -0.03, 0, 0, 1, 1).box(x0, 0.13, -0.03, x0 + w, h - 0.1, 0.03, Kit.EAST | Kit.WEST | Kit.UP | Kit.DOWN);
			k.end();
		}

		// What is left in it.
		k.at(-0.55, 0.1, -2.3, 6);
		CommonModels.crate(k, 0.94, 0.86, 0.94, CommonTiles.WOOD_GREY, 0xFFFFFFFF, true);
		k.end();
		k.at(0.62, 0.1, -2.4, -4);
		CommonModels.crate(k, 0.8, 0.6, 0.8, CommonTiles.WOOD_BROWN, 0xFFE8D8C0, true);
		k.end();
		CommonModels.sack(k, 0.75, 0.1, -1.4, 70, 0, 0xFFE8D8B8, 2);
		k.mat(CommonTiles.BURLAP, 0xFFD8C08A).heap(-0.4, 0.1, 0.2, 0.6, 0.06, 0.9, 3, 0.6);
	}

	/** A pallet with goods: 0 crates in a net, 1 sacks under a cloth, 2 drums strapped, 3 metal boxes. */
	private static void cargoPallet(Kit k) {
		for (int i = 0; i < 5; i++) {
			k.mat(CommonTiles.BOARD_GREY).board(-0.7, 0.1, -0.68 + i * 0.29, 0.7, 0.14, -0.48 + i * 0.29);
		}

		for (int i = -1; i <= 1; i++) {
			k.board(i * 0.6 - 0.05, 0, -0.68, i * 0.6 + 0.05, 0.1, 0.68);
		}

		k.at(0, 0.14, 0);

		switch (k.kind(4)) {
			case 0 -> {
				k.at(-0.33, 0, -0.32, 2);
				CommonModels.crate(k, 0.62, 0.5, 0.6, CommonTiles.WOOD_GREY, 0xFFFFFFFF, true);
				k.end().at(0.33, 0, -0.3, -3);
				CommonModels.crate(k, 0.6, 0.56, 0.6, CommonTiles.WOOD_BROWN, 0xFFE8D8C0, true);
				k.end().at(0, 0, 0.33, 1);
				CommonModels.crate(k, 1.2, 0.48, 0.58, CommonTiles.WOOD_GREY, 0xFFE8E4DC, true);
				k.end().at(-0.1, 0.52, 0.05, 8);
				CommonModels.crate(k, 0.7, 0.42, 0.6, CommonTiles.WOOD_PAINTED, k.pick(3, Kit.PAINTS), true);
				k.end();
				k.mat(HarbourTiles.NET_ROPE).both(true).scale(0.8);
				k.surface(8, 8, (a, b) -> drapeAt(a, b, 1.36, 1.34, 1.02, 0.95)).both(false);
			}
			case 1 -> {
				int c = k.pick(1, 0xFFFFFFFF, 0xFFE8D8B8, 0xFFC8C8B8);

				for (int layer = 0; layer < 3; layer++) {
					int n = layer == 2 ? 2 : 4;

					for (int i = 0; i < n; i++) {
						double px = layer == 2 ? (i - 0.5) * 0.6 : (i % 2 - 0.5) * 0.66;
						double pz = layer == 2 ? 0 : (i / 2 - 0.5) * 0.62;
						CommonModels.sack(k, px, layer * 0.27, pz, layer % 2 * 180 + k.r(layer * 5 + i, -8, 8), 0, Kit.shade(c, k.r(layer * 7 + i, 0.88, 1.06)), layer * 4 + i);
					}
				}

				k.mat(CommonTiles.CANVAS_WORN, k.pick(4, Kit.CLOTHS)).both(true).surface(3, 2, (a, b) -> Kit.p(-0.75 + 1.1 * a, 0.86 + 0.03 * Math.sin(a * 9) - (b < 0.5 ? 0 : (b - 0.5) * 0.7), -0.3 + 1.0 * b)).both(false);
			}
			case 2 -> {
				for (int i = 0; i < 4; i++) {
					double px = (i % 2 - 0.5) * 0.64;
					double pz = (i / 2 - 0.5) * 0.64;
					int c = k.r(20 + i) < 0.75 ? k.pick(1, Kit.TEAL, Kit.RED, Kit.OCHRE, Kit.NAVY) : Kit.GREY;
					k.mat(CommonTiles.PAINT, c).at(px, 0, pz).lathe(11, 0.29, 0, 0.305, 0.02, 0.29, 0.05, 0.29, 0.3, 0.305, 0.32, 0.29, 0.34, 0.29, 0.62, 0.305, 0.64, 0.29, 0.66, 0.29, 0.92, 0.305, 0.94, 0.27, 0.94, 0.27, 0.91, 0, 0.91);
					k.mat(CommonTiles.STEEL).at(0.14, 0.91, 0.05).lathe(6, 0.04, 0, 0.04, 0.03, 0, 0.03).end().end();
				}

				// The strap follows the four drums' round sides.
				k.mat(CommonTiles.LEATHER, 0xFF8A7A60).surface(16, 1, (a, b) -> {
					int i = Math.round(a * 16) % 16;
					double angle = -Math.toRadians((i / 4) * 90 + (i % 4) * 30);
					double middle = -Math.toRadians((i / 4) * 90 + 45);
					return Kit.p(0.32 * Math.sqrt(2) * Math.cos(middle) + 0.312 * Math.cos(angle), 0.57 - 0.08 * b, 0.32 * Math.sqrt(2) * Math.sin(middle) + 0.312 * Math.sin(angle));
				});
			}
			default -> {
				k.at(0, 0, -0.3);
				CommonModels.metalBox(k, 1.3, 0.5, 0.62, k.pick(1, Kit.GREY, Kit.SEA, Kit.NAVY), true);
				k.end().at(-0.02, 0, 0.34, 1);
				CommonModels.metalBox(k, 1.24, 0.42, 0.56, k.pick(2, Kit.OCHRE, Kit.GREY, Kit.RED), true);
				k.end().at(-0.12, 0.5, -0.26, 9);
				CommonModels.metalBox(k, 0.9, 0.4, 0.5, k.pick(3, Kit.TEAL, Kit.GREY, Kit.SALT), true);
				k.end();
				k.mat(CommonTiles.CHAIN).both(true).rope(-0.66, 0.44, 0.36, 0.64, 0.46, 0.36, 0.05, 0.02, 4).both(false);
			}
		}

		k.end();
	}

	/** A cloth or net lying over a block w x d x h, hanging down its sides. */
	private static Vector3f drapeAt(float a, float b, double w, double d, double h, double reach) {
		double px = (a - 0.5) * (w * 0.62 + reach * 1.4);
		double pz = (b - 0.5) * (d * 0.62 + reach * 1.4);
		double ox = Math.max(0, Math.abs(px) - w * 0.31);
		double oz = Math.max(0, Math.abs(pz) - d * 0.31);
		double down = Math.max(ox, oz) * 1.15;
		double x = Math.clamp(px, -w * 0.31 - ox * 0.32, w * 0.31 + ox * 0.32);
		double z = Math.clamp(pz, -d * 0.31 - oz * 0.32, d * 0.31 + oz * 0.32);
		return Kit.p(x, Math.max(0.02, h - down), z);
	}

	// --- Fuel ------------------------------------------------------------------------------------------------------

	private static void nozzle(Kit k) {
		k.mat(CommonTiles.STEEL).bar(0, 0, 0, 0, 0.0, 0.24, 0.045, 0.05, 7).bar(0, 0, 0.24, 0, -0.03, 0.42, 0.028, 0.022, 6);
		k.mat(CommonTiles.PAINT, Kit.RED).bow(0, -0.03, 0.02, 0, -0.03, 0.2, 0, -0.09, 0, 0.014, 4, 4);
	}

	/** A column where ships take fuel and power: screen and keys, a round lit sign over it, a hose; one of three is dead. */
	private static void fuelPump(Kit k) {
		boolean dead = k.kind(3) == 2;
		int paint = k.pick(1, 0xFFD07A5C, 0xFFD07A5C, 0xFF8FB8AE);
		k.mat(TechTiles.GRAPHITE).bev(-0.42, 0, -0.32, 0.42, 0.1, 0.32, 0.02);
		k.mat(TechTiles.CASING, paint).bev(-0.36, 0.1, -0.24, 0.36, 1.3, 0.24, 0.04);
		// The head leans back.
		k.mat(TechTiles.ENAMEL, Tech.SAND).bev(-0.38, 1.3, -0.26, 0.38, 1.46, 0.2, 0.03, Kit.ALL);
		k.mat(TechTiles.GRAPHITE).box(-0.32, 0.72, 0.2, 0.32, 1.27, 0.262);

		if (dead) {
			k.mat(TechTiles.GLASSY).onSouth(-0.28, 0.93, 0.28, 1.24, 0.265, 0, 0, 1, 0.6);
		} else {
			k.mat(TechTiles.WAVE).bright().onSouth(-0.28, 0.93, 0.28, 1.24, 0.265, 0, 0, 1, 1).lit();
		}

		k.mat(TechTiles.KEYS).onSouth(-0.28, 0.75, 0.02, 0.91, 0.265, 0, 0, 1, 0.5);
		Tech.write(k, "FUEL", Tech.CHALK, 0.16, 0.77, 0.265, 0.075);
		Tech.dot(k, dead ? Tech.RED : Tech.TEAL, dead ? Tech.SLOW : Tech.BURNS, 0.25, 0.885, 0.266, 0.018);
		Tech.fins(k, -0.25, 0.2, 0.25, 0.56, 0.243);
		// The round sign on it.
		k.mat(TechTiles.GRAPHITE).post(0, 0, 1.45, 1.55, 0.05, 0.05, 6);
		k.at(0, 1.75, 0, 0, 90, 0).mat(TechTiles.GRAPHITE).lathe(12, 0.19, -0.05, 0.23, -0.045, 0.23, 0.045, 0.19, 0.05);
		k.mat(dead ? TechTiles.PLATE_DARK : TechTiles.PLATE_LIT, dead ? 0xFFFFFFFF : 0xFFFFE8C0);

		if (!dead) {
			k.bright();
		}

		k.disc(0, 0.04, 0, 0.2, 12, true).disc(0, -0.04, 0, 0.2, 12, false).lit().end();

		for (int side = 0; side < 2; side++) {
			k.at(0, 0, 0, side * 180);
			Tech.mark(k, "bolt", dead ? Tech.CHALK : 0xFFA83C28, 0, 1.63, 0.044, 0.25);
			k.end();
		}

		// The hose from the top round to its holder.
		k.mat(HarbourTiles.HOSE);

		if (dead) {
			k.soft(0.03, 6, 0.36, 1.2, 0, 0.5, 1.15, 0.02, 0.58, 0.8, 0.05, 0.6, 0.2, 0.1, 0.65, 0.035, 0.25, 0.5, 0.03, 0.55, 0.2, 0.03, 0.7);
			nozzle(k.at(0.2, 0.05, 0.7, -70));
			k.end();
		} else {
			k.soft(0.03, 6, 0.36, 1.25, 0, 0.48, 1.2, 0.02, 0.56, 0.8, 0.05, 0.54, 0.3, 0.08, 0.46, 0.22, 0.1, 0.42, 0.4, 0.1, 0.415, 0.72, 0.06);
			nozzle(k.at(0.415, 0.75, 0.06, 0, -80, 0));
			k.end();
		}

		k.mat(TechTiles.GRAPHITE).box(0.36, 0.7, -0.03, 0.42, 0.76, 0.1).box(0.36, 1.18, -0.05, 0.4, 1.29, 0.05);
		k.spot(CommonTiles.DIRT, 0xFFFFFFFF, 0.3, 0.012, 0.5, 1.0);
	}

	/** 0: a coil on the ground with its coupling, 1: on a reel in a frame, 2: a stretch lying in bends, 3 long (along x). */
	private static void fuelHose(Kit k) {
		switch (k.kind(3)) {
			case 0 -> {
				k.mat(HarbourTiles.HOSE);

				for (int i = 0; i < 3; i++) {
					k.hoop(0.02 * i, 0.055 + i * 0.09, -0.015 * i, 0.44 - i * 0.03, 0.05, 14, 6, 1);
				}

				k.soft(0.05, 6, 0.42, 0.24, 0.1, 0.4, 0.2, 0.35, 0.3, 0.07, 0.6, 0.05, 0.05, 0.75, -0.25, 0.05, 0.72);
				k.mat(HarbourTiles.BRONZE).bar(-0.24, 0.05, 0.72, -0.42, 0.055, 0.7, 0.065, 0.075, 8).bar(-0.42, 0.055, 0.7, -0.46, 0.055, 0.695, 0.095, 0.095, 8);
			}
			case 1 -> {
				k.mat(CommonTiles.PAINT, Kit.pickOf(k, 1));

				for (int s = -1; s <= 1; s += 2) {
					double x = s * 0.42;
					k.beam(x, 0, 0.42, x, 0.95, 0, 0.05, 0.06).beam(x, 0, -0.42, x, 0.95, 0, 0.05, 0.06).box(x - 0.03, 0.03, -0.42, x + 0.03, 0.08, 0.42);
					k.at(x * 0.86, 0.9, 0, 0, 0, 90).hoop(0, 0, 0, 0.46, 0.022, 14, 5, 1);

					for (int i = 0; i < 3; i++) {
						k.at(0, 0, 0, i * 60).bar(-0.45, 0, 0, 0.45, 0, 0, 0.014, 0.014, 4).end();
					}

					k.end();
				}

				k.mat(HarbourTiles.HOSE);

				for (int i = 0; i < 5; i++) {
					k.hoop(-0.26 + i * 0.13, 0.9, 0, 0.33, 0.062, 12, 5, 0);
				}

				for (int i = 0; i < 4; i++) {
					k.hoop(-0.195 + i * 0.13, 0.9, 0, 0.42, 0.055, 12, 5, 0);
				}

				k.soft(0.05, 6, 0.2, 0.9, 0.42, 0.2, 0.5, 0.46, 0.22, 0.12, 0.55, 0.3, 0.05, 0.8, 0.5, 0.05, 1.0);
				nozzle(k.at(0.5, 0.06, 1.0, 50));
				k.end();
				k.mat(CommonTiles.STEEL).bar(0.42, 0.9, 0, 0.6, 0.9, 0, 0.03, 0.03, 6).beam(0.58, 0.9, 0, 0.58, 0.66, 0.1, 0.03, 0.04);
			}
			default -> {
				k.mat(HarbourTiles.HOSE).soft(0.05, 6, -1.5, 0.05, 0, -1.2, 0.05, 0.03, -0.85, 0.05, 0.22, -0.5, 0.05, 0.3, -0.15, 0.05, 0.1, 0.15, 0.05, -0.2, 0.5, 0.05, -0.28, 0.85, 0.05, -0.1, 1.2, 0.05, 0.0, 1.5, 0.05, 0);
				k.mat(HarbourTiles.BRONZE).bar(-1.5, 0.05, 0, -1.4, 0.05, 0, 0.075, 0.075, 8).bar(1.4, 0.05, 0, 1.5, 0.05, 0, 0.075, 0.075, 8);

				if (k.r(4) < 0.5) {
					// Mended with tape.
					k.mat(CommonTiles.CANVAS, 0xFF8FA39B).bar(0.27, 0.05, -0.23, 0.4, 0.05, -0.26, 0.06, 0.06, 7);
				}
			}
		}
	}

	/** A lying tank on two saddles, along x, 3.4 long, with a valve, a ladder and its marks. */
	private static void fuelTank(Kit k) {
		int paint = k.pick(1, Kit.SALT, Kit.TEAL, Kit.OCHRE, Kit.GREY);
		double r = 0.8;
		double y = 1.2;

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.ROCK).bev(s * 1.0 - 0.18, 0, -0.65, s * 1.0 + 0.18, 0.66, 0.65, 0.03);
			k.mat(CommonTiles.RUST).at(s * 1.0, y, 0, 0, 0, 90).lathe(16, r + 0.02, -0.06, r + 0.02, 0.06).end();
		}

		k.at(0, y, 0, 0, 0, 90).mat(HarbourTiles.HULL_PLATE, paint);
		k.lathe(16, 0, -1.7, 0.4, -1.66, 0.68, -1.55, r, -1.35, r, 1.35, 0.68, 1.55, 0.4, 1.66, 0, 1.7).end();
		k.mat(HarbourTiles.FREIGHT_MARKS, Kit.RED).at(0, y + 0.08, 0).quarter(1, -0.32, -0.32, 0.32, 0.32, r + 0.012).end();
		k.mat(HarbourTiles.FREIGHT_MARKS, 0xFF4A4038).at(0.72, y + 0.05, 0).quarter(0, -0.28, -0.25, 0.28, 0.25, r + 0.012).end();
		k.mat(CommonTiles.IRON).at(-0.2, y + r - 0.02, 0).lathe(10, 0.26, 0, 0.26, 0.12, 0.2, 0.16, 0, 0.17).end();
		k.mat(CommonTiles.PIPE, Kit.GREY).tube(0.05, 7, false, 0.5, y + r - 0.02, 0, 0.5, y + r + 0.2, 0, 0.6, y + r + 0.3, 0, 0.75, y + r + 0.3, 0);
		// The tap below and the valve wheel.
		k.mat(CommonTiles.PIPE, Kit.DARK).tube(0.06, 7, false, 1.62, y - 0.3, 0.2, 1.85, y - 0.3, 0.2, 1.95, y - 0.4, 0.2, 1.95, 0.35, 0.2, 1.95, 0.25, 0.3, 1.95, 0.2, 0.5);
		k.mat(CommonTiles.PAINT, Kit.RED).hoop(1.95, 0.62, 0.36, 0.11, 0.016, 10, 4, 2).bar(1.95, 0.62, 0.2, 1.95, 0.62, 0.36, 0.02, 0.02, 5).bar(1.84, 0.62, 0.36, 2.06, 0.62, 0.36, 0.012, 0.012, 4);
		// Rungs.
		k.mat(CommonTiles.RUST).box(-0.94, 0.0, 0.84, -0.9, 2.1, 0.88, Kit.ALL, 1).box(-0.6, 0.0, 0.84, -0.56, 2.1, 0.88, Kit.ALL, 1);

		for (int i = 0; i < 6; i++) {
			k.bar(-0.92, 0.25 + i * 0.33, 0.86, -0.58, 0.25 + i * 0.33, 0.86, 0.015, 0.015, 4);
		}

		k.beam(-0.92, 2.05, 0.86, -0.85, 1.95, 0.2, 0.03, 0.03).beam(-0.58, 2.05, 0.86, -0.55, 1.95, 0.2, 0.03, 0.03);
		k.spot(CommonTiles.DIRT, 0xFFFFFFFF, 1.9, 0.012, 0.6, 1.0);
	}

	// --- Lights ---------------------------------------------------------------------------------------------------

	/** A low round lamp let into the pad's edge; white, green, red or amber by its number. */
	private static void landingLight(Kit k, boolean lit) {
		int c = new int[] {0xFFFFF4E0, 0xFF7CFFC0, 0xFFFF7058, 0xFFFFC060}[k.kind(4)];
		k.mat(CommonTiles.IRON).lathe(12, 0.24, 0, 0.22, 0.06, 0.17, 0.09, 0.15, 0.06, 0, 0.06);
		k.mat(CommonTiles.HAZARD).lathe(12, 0.29, 0, 0.29, 0.02, 0.24, 0.025);
		k.mat(HarbourTiles.LENS_LIGHT, lit ? c : Kit.shade(c, 0.32));

		if (lit) {
			k.bright();
		}

		k.lathe(10, 0.15, 0.06, 0.14, 0.13, 0.09, 0.18, 0, 0.2).lit();
		k.mat(CommonTiles.STEEL);

		for (int i = 0; i < 3; i++) {
			double a = i * 2.094 + 0.4;
			k.bow(Math.cos(a) * 0.19, 0.06, Math.sin(a) * 0.19, 0, 0.215, 0, 0, 0.07, 0, 0.012, 3, 4);
		}

		if (lit) {
			k.holo(CommonTiles.GLOW_SPOT, c, 90).at(0, 0.03, 0).onTop(-0.8, -0.8, 0.8, 0.8, 0, 0, 0, 1, 1).end().lit();
		}
	}

	/** A post of 1.3 with an amber or green lamp and a reflector band. */
	private static void landingPost(Kit k, boolean lit) {
		int c = new int[] {0xFFFFB850, 0xFF7CFFC0, 0xFFFF7058}[k.kind(3)];
		k.at(0, 0, 0, 0, k.r(1, -2, 2), k.r(2, -4, 4));
		k.mat(CommonTiles.IRON).lathe(8, 0.16, 0, 0.15, 0.05, 0.06, 0.09);
		k.mat(CommonTiles.PIPE, Kit.OCHRE).lathe(8, 0.05, 0.07, 0.05, 1.02);
		k.mat(CommonTiles.HAZARD).lathe(8, 0.054, 0.62, 0.054, 0.86);
		k.mat(CommonTiles.IRON).lathe(10, 0.05, 1.0, 0.13, 1.04, 0.13, 1.08);
		k.mat(HarbourTiles.LENS_LIGHT, lit ? c : Kit.shade(c, 0.32));

		if (lit) {
			k.bright();
		}

		k.lathe(10, 0.11, 1.08, 0.115, 1.24, 0.08, 1.31).lit();
		k.mat(CommonTiles.IRON).lathe(10, 0.12, 1.29, 0.15, 1.3, 0.05, 1.37, 0, 1.38);

		for (int i = 0; i < 4; i++) {
			double a = i * Math.PI / 2;
			k.bar(Math.cos(a) * 0.125, 1.06, Math.sin(a) * 0.125, Math.cos(a) * 0.125, 1.31, Math.sin(a) * 0.125, 0.009, 0.009, 4);
		}

		k.end();
	}

	/** A mast with four working lamps, 6.5 high, for docks and yards; the lamps look to +z. */
	private static void floodlight(Kit k, boolean lit) {
		k.mat(CommonTiles.ROCK).bev(-0.35, 0, -0.35, 0.35, 0.3, 0.35, 0.04);
		k.mat(CommonTiles.RUST);
		CommonMachines.lattice(k, 0.2, 0.12, 0.3, 6.0, 7, 0.055);
		k.mat(CommonTiles.IRON).box(-0.85, 5.95, -0.05, 0.85, 6.05, 0.05).box(-0.85, 6.55, -0.05, 0.85, 6.63, 0.05).box(-0.05, 5.9, -0.05, 0.05, 6.6, 0.05);

		for (int i = 0; i < 4; i++) {
			double x = i % 2 == 0 ? -0.5 : 0.5;
			double y = i < 2 ? 5.95 : 6.55;
			boolean dead = k.r(i + 3) < 0.2;
			k.at(x, y + 0.02, 0.12, k.r(i, -12, 12), 24, 0);
			k.mat(CommonTiles.PAINT, Kit.GREY).lathe(4, 0, 0, 0, 0);
			k.bev(-0.24, -0.16, -0.06, 0.24, 0.16, 0.14, 0.03, Kit.ALL);
			k.mat(HarbourTiles.LENS_LIGHT, lit && !dead ? 0xFFFFF0D0 : 0xFF5A5A54);

			if (lit && !dead) {
				k.bright();
			}

			k.onSouth(-0.2, -0.13, 0.2, 0.13, 0.142, 0, 0.2, 1, 0.8).lit();
			k.end();
		}

		k.mat(CommonTiles.PAINT, Kit.TEAL).bev(-0.18, 1.0, 0.2, 0.18, 1.5, 0.34, 0.02, Kit.ALL);
		k.mat(CommonTiles.SWITCHES).onSouth(-0.14, 1.05, 0.14, 1.45, 0.342, 0, 0, 1, 1);
		k.mat(CommonTiles.CABLES).tube(0.025, 5, false, 0.1, 1.5, 0.27, 0.15, 3.0, 0.2, 0.1, 6.0, 0.1);
	}

	// --- Marks on pads -----------------------------------------------------------------------------------------------

	private static int padPaint(Kit k) {
		return new int[] {0xFFF0EADA, 0xFFE0A83C, 0xFFC85038, 0xFF6FB0A4}[Math.floorMod(k.v, 4)];
	}

	private static void padMark(Kit k, double u0, double v0, double u1, double v1, double w, double d) {
		k.mat(HarbourTiles.PAD_MARKS, padPaint(k)).onTop(-w / 2, -d / 2, w / 2, d / 2, 0.02, u0, v0, u1, v1);
	}

	/** Two signs of the harbour's script side by side, 2 x 2; number >> 2 chooses them (16 pairs). */
	private static void padNumber(Kit k) {
		int n = k.v >> 2;
		k.mat(HarbourTiles.PAD_SIGNS, padPaint(k));

		for (int i = 0; i < 2; i++) {
			int s = n >> i * 2 & 3;
			double u = (s & 1) * 0.5;
			double v = (s >> 1) * 0.5;
			k.onTop(-1 + i, -0.8, i, 0.8, 0.02, u, v, u + 0.5, v + 0.5);
		}
	}

	/** A line along x, 4 long; paint = number & 3, + 4: striped. */
	private static void padLine(Kit k) {
		boolean striped = (k.v & 4) != 0;
		k.mat(HarbourTiles.PAD_LINE, padPaint(k));

		for (int i = 0; i < 4; i++) {
			k.onTop(-2 + i, -0.16, -1 + i, 0.16, 0.02, i % 2 == 0 ? 0 : 1, striped ? 0.56 : 0.06, i % 2 == 0 ? 1 : 0, striped ? 0.92 : 0.44);
		}
	}

	/** A ring lying on the ground; paint = number & 3, + 4: striped; number >> 3: its radius less one (1 to 7.5 blocks in halves). */
	private static void padRing(Kit k) {
		double r = Math.min(7.6, 1 + (k.v >> 3 & 15) * 0.5);
		boolean striped = (k.v & 4) != 0;
		int n = Math.max(12, (int) (r * 6));
		double w = 0.17;
		k.mat(HarbourTiles.PAD_LINE, padPaint(k));

		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2 * i / n;
			double b = Math.PI * 2 * (i + 1) / n;
			float v0 = striped ? 0.56F : 0.06F;
			float v1 = striped ? 0.92F : 0.44F;
			k.b.quad(Kit.p(Math.cos(b) * (r + w), 0.02, Math.sin(b) * (r + w)), Kit.p(Math.cos(a) * (r + w), 0.02, Math.sin(a) * (r + w)), Kit.p(Math.cos(a) * (r - w), 0.02, Math.sin(a) * (r - w)),
					Kit.p(Math.cos(b) * (r - w), 0.02, Math.sin(b) * (r - w)), 1, v0, 0, v0, 0, v1, 1, v1);
		}
	}

	// --- Engines ---------------------------------------------------------------------------------------------------------

	/** A ship's engine on a trolley, its fan to +z; 1: its covers taken off. */
	private static void engineNacelle(Kit k) {
		boolean open = k.kind(2) == 1;
		int paint = k.pick(1, 0xFFFFFFFF, 0xFFD8E4E0, 0xFFF0D8C0);
		double y = 1.05;

		// The trolley.
		k.mat(CommonTiles.PAINT, Kit.OCHRE).box(-0.5, 0.22, -1.3, -0.4, 0.34, 1.3).box(0.4, 0.22, -1.3, 0.5, 0.34, 1.3).box(-0.4, 0.24, -1.1, 0.4, 0.32, -0.98).box(-0.4, 0.24, 0.98, 0.4, 0.32, 1.1);

		for (int c = 0; c < 4; c++) {
			double sx = c % 2 == 0 ? -1 : 1;
			double sz = c < 2 ? -1 : 1;
			k.mat(HarbourTiles.TAR).at(sx * 0.5, 0.12, sz * 1.05, 0, 0, 90).lathe(9, 0, -0.05, 0.12, -0.05, 0.12, 0.05, 0, 0.05).end();
			k.mat(CommonTiles.PAINT, Kit.OCHRE).beam(sx * 0.45, 0.32, sz * 0.8, sx * 0.34, 0.62, sz * 0.8, 0.08, 0.08);
		}

		k.at(0, y, 0, 0, 90, 0);

		// Front ring, casing, nozzle.
		k.mat(CommonTiles.STEEL).lathe(16, 0.66, 1.22, 0.66, 1.3, 0.62, 1.42, 0.56, 1.42, 0.52, 1.32);

		if (open) {
			k.mat(HarbourTiles.NACELLE, paint).lathe(16, 0.6, 0.6, 0.64, 0.62, 0.66, 1.22);
			k.mat(CommonTiles.MACHINE).lathe(16, 0.4, -0.95, 0.46, -0.6, 0.48, 0.3, 0.58, 0.62);
			k.mat(CommonTiles.PIPE, 0xFFC88860);

			for (int i = 0; i < 8; i++) {
				double a = i * Math.PI / 4 + 0.2;
				double c = Math.cos(a);
				double s = Math.sin(a);
				k.tube(0.025, 5, false, c * 0.58, 0.6, s * 0.58, c * 0.56, 0.4, s * 0.56, c * 0.52, 0.0, s * 0.52, c * 0.54, -0.4, s * 0.54, c * 0.44, -0.7, s * 0.44);
			}

			k.mat(CommonTiles.CABLES).hoop(0, 0.1, 0, 0.53, 0.03, 14, 4, 1).hoop(0, -0.45, 0, 0.51, 0.025, 14, 4, 1);
			k.mat(CommonTiles.IRON).lathe(16, 0.48, 0.25, 0.56, 0.25, 0.56, 0.31, 0.48, 0.31);
		} else {
			k.mat(HarbourTiles.NACELLE, paint).lathe(16, 0.44, -1.0, 0.56, -0.6, 0.64, 0.0, 0.66, 0.6, 0.66, 1.22);
			k.mat(CommonTiles.PAINT, k.pick(2, Kit.RED, Kit.TEAL, Kit.OCHRE)).lathe(16, 0.665, 0.95, 0.668, 1.08);
			k.mat(CommonTiles.IRON).lathe(16, 0.6, -0.32, 0.625, -0.3, 0.63, -0.24);
		}

		k.mat(HarbourTiles.HEAT_METAL).lathe(16, 0.3, -1.5, 0.36, -1.48, 0.44, -1.0, 0.46, -0.96);
		k.mat(HarbourTiles.TAR).lathe(12, 0, -1.0, 0.3, -1.2, 0.355, -1.49);
		k.mat(CommonTiles.IRON).lathe(10, 0, -1.72, 0.1, -1.5, 0.16, -1.2, 0.2, -1.0);
		k.end();
		k.mat(HarbourTiles.ENGINE_FAN).onSouth(-0.55, y - 0.55, 0.55, y + 0.55, 1.28, 0, 0, 1, 1);
		// Its strut above, a cable, a cover lying beside the opened one.
		k.mat(HarbourTiles.NACELLE, paint).bev(-0.09, y + 0.55, -0.5, 0.09, y + 0.9, 0.75, 0.03);
		k.mat(CommonTiles.CABLES).soft(0.03, 5, 0, y + 0.88, -0.45, 0.05, y + 0.95, -0.7, 0.3, 0.7, -1.2, 0.6, 0.06, -1.3, 0.8, 0.03, -0.9);

		if (open) {
			k.mat(HarbourTiles.NACELLE, paint).both(true).at(1.1, 0, 0.1, 12).surface(6, 2, (a, b) -> {
				double lon = Math.PI * (0.15 + 0.7 * a);
				return Kit.p(-Math.cos(lon) * 0.62, 0.02 + Math.sin(lon) * 0.45 - 0.2, -0.55 + 1.1 * b);
			}).end().both(false);
			CommonModels.wrench(k.at(-0.2, 0.335, 1.04, 90, 90, 0), 0.4);
			k.end();
		}

		k.spot(CommonTiles.DIRT, 0xFFFFFFFF, 0.2, 0.012, -0.8, 1.6);
	}
}
