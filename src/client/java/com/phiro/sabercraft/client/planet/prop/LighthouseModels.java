package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.OldquayTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: the shapes of {@link com.phiro.sabercraft.planet.prop.LighthouseProps}. */
final class LighthouseModels {
	/** The height at which the rope of a lift goes over its sheave, below the beam. */
	private static final double SHEAVE = -0.55;

	private static final int BRASS = 0xFFD8B070;
	private static final int WARM = 0xFFE8B0;

	private LighthouseModels() {
	}

	static void init() {
		PropModels.add("light_lens", Kit.of(LighthouseModels::lens));
		PropModels.add("light_lens_glow", Kit.of(LighthouseModels::lensGlow));
		PropModels.add("light_reflector", Kit.of(LighthouseModels::reflector));
		PropModels.add("light_mirror", Kit.of(LighthouseModels::mirror));
		PropModels.add("light_beam", Kit.of(k -> beam(k, 0.17, 0.19, (k.v & 7) + 1, 150)));
		PropModels.add("light_beam_wide", Kit.of(LighthouseModels::wideBeam));
		PropModels.add("light_fall", Kit.of(k -> beam(k.at(0, 1, 0, 0, 90, 0), 0.3, 0.34, (k.v & 7) + 1, 120).end()));
		PropModels.add("light_pool", Kit.of(k -> k.holo(CommonTiles.GLOW_SPOT, WARM, 210).onTop(-1.5, -1.5, 1.5, 1.5, 0.045, 0, 0, 1, 1).holo(CommonTiles.GLOW_SPOT, 0xFFF8E0, 230).onTop(-0.6, -0.6, 0.6, 0.6, 0.055, 0, 0, 1, 1).lit()));
		PropModels.add("light_compass", Kit.of(LighthouseModels::compass));
		PropModels.add("light_clockwork", Kit.of(LighthouseModels::clockwork));
		PropModels.add("guide_rope_2", Kit.of(LighthouseModels::guideRope));
		PropModels.add("tea_board", Kit.of(LighthouseModels::teaBoard));
		PropModels.add("shell_chime", Kit.of(LighthouseModels::chime));
		PropModels.add("boat_shelf", Kit.of(LighthouseModels::boatShelf));
		PropModels.add("boat_bench", Kit.of(LighthouseModels::boatBench));
		PropModels.add("light_trough", Kit.of(LighthouseModels::trough));
		PropModels.add("veg_row", Kit.of(LighthouseModels::vegRow));
		PropModels.add("cargo_net_4", Kit.of(LighthouseModels::cargoNet));
		PropModels.add("rope_ladder_2", Kit.of(LighthouseModels::ropeLadder));
		PropModels.add("ladder_wood_2", Kit.of(LighthouseModels::ladderWood));
		PropModels.add("ladder_broad", Kit.of(LighthouseModels::ladderBroad));
		PropModels.add("pennant_pole", Kit.of(LighthouseModels::pennantPole));
		PropModels.add("hoist_rig", Kit.of(LighthouseModels::hoistRig));
		PropModels.add("nest", Kit.of(k -> nest(k, 0.4, 0.2)));
		PropModels.add("nest_big", Kit.of(k -> nest(k, 0.95, 0.36)));
		PropModels.add("feathers", Kit.of(k -> k.mat(OldquayTiles.FEATHERS).both(true).at(0, 0, 0, k.r(1, 0, 360)).onTop(-0.6, -0.6, 0.6, 0.6, 0.02, 0, 0, 1, 1).end().both(false)));
		PropModels.add("boat_on_ropes", Kit.of(LighthouseModels::boatOnRopes));
		PropModels.add("hoist_basket", Kit.of(LighthouseModels::hoistBasket));
	}

	// --- The lamp ------------------------------------------------------------------------------------

	/** The great lens: barrels of ground glass in a brass cage on a turning foot; the bull's eyes look to +z and -z. */
	private static void lens(Kit k) {
		// The foot: a cast column, a ring of rollers, the turning table.
		k.mat(CommonTiles.IRON, 0xFFD8E0E0).lathe(16, 0.85, 0, 0.85, 0.08, 0.6, 0.12, 0.5, 0.2, 0.46, 0.5, 0.62, 0.6, 0.95, 0.64, 0.95, 0.72, 0, 0.72);
		k.mat(CommonTiles.STEEL, BRASS);

		for (int i = 0; i < 10; i++) {
			double a = Math.PI * 2 * i / 10;
			k.ball(Math.cos(a) * 0.84, 0.77, Math.sin(a) * 0.84, 0.055, 6, 4);
		}

		k.lathe(20, 0.0, 0.82, 1.0, 0.82, 1.03, 0.85, 1.03, 0.9, 0.8, 0.94, 0.0, 0.94);
		// Teeth of the ring that once turned it.
		k.mat(CommonTiles.IRON);

		for (int i = 0; i < 24; i++) {
			k.at(0, 0, 0, i * 15).box(1.02, 0.83, -0.04, 1.08, 0.89, 0.04, Kit.ALL & ~Kit.WEST).end();
		}

		// The barrel: narrow rings of prisms, wide in the middle; the outside shines where each ends.
		int rings = 13;

		for (int i = 0; i < rings; i++) {
			double y0 = 0.96 + i * 0.165;
			double y1 = y0 + 0.15;
			double t = (i + 0.5) / rings * 2 - 1;
			double r = 0.66 + 0.4 * Math.sqrt(Math.max(0, 1 - t * t * 0.92));
			double lean = -t * 0.09;
			k.mat(OldquayTiles.LENS_GLASS, i % 2 == 0 ? 0xFFF4FFFC : 0xFFD8ECE6).scale(0.6);
			k.lathe(20, r - lean - 0.03, y0, r - lean + 0.05, y0 + 0.05, r + lean + 0.02, y1);
		}

		// The bull's eyes with their rings.
		for (int s = 0; s < 2; s++) {
			k.at(0, 2.03, 0, s * 180).at(0, 0, 0.98, 0, 90, 0);
			k.mat(CommonTiles.STEEL, BRASS).lathe(20, 0.56, 0.0, 0.58, 0.1, 0.53, 0.12);

			for (int i = 0; i < 4; i++) {
				double r = 0.52 - i * 0.1;
				k.mat(OldquayTiles.LENS_GLASS, 0xFFECFFFA).scale(0.4).lathe(18, r, 0.05 + i * 0.012, r - 0.02, 0.13 + i * 0.012, r - 0.1, 0.07 + i * 0.012);
			}

			k.mat(HarbourTiles.GLASS_PORT, 0xFFE8FFF8).ball(0, 0.06, 0, 0.14, 0.1, 0.14, 12, 5, 0, 90);
			k.end().end();
		}

		// The cage: ribs bent with the glass, hoops, a crown with a ring.
		k.mat(CommonTiles.STEEL, BRASS);

		for (int i = 0; i < 8; i++) {
			double a = Math.PI * 2 * (i + 0.5) / 8;
			double[] way = new double[7 * 3];

			for (int j = 0; j < 7; j++) {
				double t = j / 6.0 * 2 - 1;
				double r = 0.72 + 0.4 * Math.sqrt(Math.max(0, 1 - t * t * 0.92));
				way[j * 3] = Math.cos(a) * r;
				way[j * 3 + 1] = 0.94 + j / 6.0 * 2.16;
				way[j * 3 + 2] = Math.sin(a) * r;
			}

			k.tube(0.026, 5, false, way);
		}

		k.hoop(0, 0.96, 0, 0.86, 0.03, 20, 5, 1).hoop(0, 3.1, 0, 0.86, 0.03, 20, 5, 1);
		k.lathe(16, 0.86, 3.08, 0.8, 3.16, 0.3, 3.26, 0.26, 3.34, 0.1, 3.36, 0.08, 3.46, 0, 3.48);
		// Dust of 22 years on the crown; the old lamp inside, dead.
		k.mat(CommonTiles.SALT_CRUST).onTop(-0.55, -0.55, 0.55, 0.55, 3.27, 0, 0, 1, 1);
	}

	private static void lensGlow(Kit k) {
		k.mat(CommonTiles.LAMP_WARM, 0xFFFFF0C8).bright().ball(0, 2.03, 0, 0.42, 0.6, 0.42, 12, 6, -90, 90).lit();
		k.holo(CommonTiles.PAINT, WARM, 70).lathe(20, 0.78, 0.95, 1.16, 1.6, 1.18, 2.03, 1.16, 2.5, 0.78, 3.12);

		for (int s = 0; s < 2; s++) {
			k.at(0, 0, 0, s * 180).holo(CommonTiles.GLOW_SPOT, WARM, 255).onSouth(-1.5, 0.53, 1.5, 3.53, 1.2, 0, 0, 1, 1).holo(CommonTiles.GLOW_SPOT, 0xFFFFF0, 255).onSouth(-0.7, 1.33, 0.7, 2.73, 1.22, 0, 0, 1, 1).end();
		}

		k.lit();
	}

	/** A wall of mirrors bent round the lens (towards +z), 3.8 wide and 3.1 high, on an iron frame; one pane is gone. */
	private static void reflector(Kit k) {
		double r = 3.4;
		k.mat(CommonTiles.IRON);

		for (int i = 0; i <= 5; i++) {
			double a = Math.toRadians(-33 + i * 13.2);
			double x = Math.sin(a) * r;
			double z = r - Math.cos(a) * r - 0.25;
			k.bar(x, 0, z - 0.06, x, 3.1, z - 0.06, 0.035, 0.03, 6);

			if (i == 1 || i == 4) {
				k.beam(x, 1.6, z - 0.08, x * 1.02, 0, z - 0.42, 0.05, 0.05);
			}
		}

		for (int row = 0; row < 4; row++) {
			for (int i = 0; i < 5; i++) {
				double a0 = Math.toRadians(-33 + i * 13.2 + 0.6);
				double a1 = Math.toRadians(-33 + (i + 1) * 13.2 - 0.6);
				double y0 = 0.32 + row * 0.69;
				double y1 = y0 + 0.65;
				Vector3f a = Kit.p(Math.sin(a0) * r, y1, r - Math.cos(a0) * r - 0.25);
				Vector3f b = Kit.p(Math.sin(a0) * r, y0, r - Math.cos(a0) * r - 0.25);
				Vector3f c = Kit.p(Math.sin(a1) * r, y0, r - Math.cos(a1) * r - 0.25);
				Vector3f d = Kit.p(Math.sin(a1) * r, y1, r - Math.cos(a1) * r - 0.25);
				boolean gone = row == 0 && i == 4;

				if (!gone) {
					k.mat(HomeTiles.MIRROR, k.pick(row * 5 + i, 0xFFE8E4D4, 0xFFD0D4CC, 0xFFF4F0E4)).quad(a, b, c, d, 0.05, 0.05, 0.95, 0.95);
				}

				k.mat(CommonTiles.BOARD_GREY).quad(d, c, b, a, 0, 0, 0.6, 0.6);
				k.mat(CommonTiles.STEEL, BRASS).beam(a.x, a.y + 0.02, a.z, d.x, d.y + 0.02, d.z, 0.03, 0.03);
			}
		}

		// Its lower edge, and a cloth somebody hung over one corner.
		k.mat(HomeTiles.LINEN, 0xFFD8CDB4).both(true).surface(3, 5, (a, b) -> Kit.p(-1.95 + a * 0.7, 3.18 - b * 1.5 - 0.1 * Math.sin(a * 3), 0.36 - a * 0.36 + 0.05 * Math.sin(b * 6 + a * 5) + 0.05)).both(false);
	}

	/** A mirror on an iron post, to be turned by a wheel; it looks to +z. Variant & 1: polished (0: blind with salt). */
	private static void mirror(Kit k) {
		boolean clean = (k.v & 1) == 1;
		k.mat(CommonTiles.IRON, 0xFFD8E0E0).lathe(12, 0.34, 0, 0.34, 0.05, 0.2, 0.1, 0.09, 0.16).staves(8, 0.07, 0.12, 0.05, 0.98);
		// The ring with its eight notches and the wheel one turns it by.
		k.mat(CommonTiles.STEEL, BRASS).lathe(16, 0.1, 0.96, 0.22, 0.98, 0.22, 1.02, 0.06, 1.05);
		k.mat(CommonTiles.IRON);

		for (int i = 0; i < 8; i++) {
			k.at(0, 0, 0, i * 45).box(0.19, 1.0, -0.015, 0.25, 1.035, 0.015).end();
		}

		k.at(0.0, 0.74, -0.2).mat(CommonTiles.STEEL, BRASS).hoop(0, 0, 0, 0.17, 0.018, 14, 5, 2).bar(-0.17, 0, 0, 0.17, 0, 0, 0.011, 0.011, 4).bar(0, -0.17, 0, 0, 0.17, 0, 0.011, 0.011, 4).bar(0, 0, 0, 0, 0, 0.17, 0.02, 0.02, 6);
		k.mat(CommonTiles.BOARD_BROWN).bar(0.17, 0, 0, 0.17, 0, -0.1, 0.02, 0.024, 6).end();
		// The fork, the glass tipped a little.
		k.mat(CommonTiles.STEEL, BRASS).bow(-0.5, 1.62, 0, 0.5, 1.62, 0, 0, -0.58, 0, 0.024, 10, 5).bar(-0.54, 1.62, 0, -0.42, 1.62, 0, 0.03, 0.03, 6).bar(0.42, 1.62, 0, 0.54, 1.62, 0, 0.03, 0.03, 6);
		k.at(0, 1.62, 0, 0, -3, 0);
		k.mat(CommonTiles.STEEL, BRASS).bev(-0.43, -0.5, -0.035, 0.43, 0.5, 0.0, 0.02, Kit.ALL);
		k.mat(HomeTiles.MIRROR, clean ? 0xFFFFFFFF : 0xFFB4B0A0).onSouth(-0.38, -0.45, 0.38, 0.45, 0.003, 0.02, 0.02, 0.98, 0.98);

		if (!clean) {
			k.mat(CommonTiles.SALT_CRUST).onSouth(-0.38, -0.45, 0.38, 0.45, 0.008, 0, 0, 1, 1);
		}

		k.end();
	}

	/** A ray along +z from the origin's middle: four sheets of light through each other. */
	private static Kit beam(Kit k, double r0, double r1, double length, int alpha) {
		k.at(0, 0.5, 0);
		k.holo(OldquayTiles.BEAM, WARM, alpha).both(true);

		for (int i = 0; i < 4; i++) {
			double a = Math.PI * i / 4 + 0.2;
			double c = Math.cos(a);
			double s = Math.sin(a);
			int n = (int) Math.ceil(length / 2.0);

			for (int j = 0; j < n; j++) {
				double z0 = length * j / n;
				double z1 = length * (j + 1) / n;
				double w0 = r0 + (r1 - r0) * j / n;
				double w1 = r0 + (r1 - r0) * (j + 1) / n;
				k.quad(Kit.p(-c * w1, -s * w1, z1), Kit.p(-c * w0, -s * w0, z0), Kit.p(c * w0, s * w0, z0), Kit.p(c * w1, s * w1, z1), 0, 0, 1, 1);
			}
		}

		k.both(false).lit();
		return k.end();
	}

	/**
	 * A piece of the great beam along +z, 8 long; the variant is its place in the row (0 to 4). Three round
	 * shells of thin light in each other, each running out to a point farther from the lamp. The game leaves
	 * out whatever is thinner than a tenth, so the beam can only fade by its shape, not by paler light.
	 */
	private static void wideBeam(Kit k) {
		int sides = 14;
		int rings = 4;
		k.at(0, 0.5, 0);
		k.holo(CommonTiles.GLOW_SPOT, WARM, 34).both(true);

		for (int shell = 0; shell < 3; shell++) {
			for (int j = 0; j < rings; j++) {
				double z0 = 8.0 * j / rings;
				double z1 = 8.0 * (j + 1) / rings;
				double r0 = beamRadius(shell, k.v * 8 + z0);
				double r1 = beamRadius(shell, k.v * 8 + z1);

				if (r0 <= 0.0) {
					continue;
				}

				for (int i = 0; i < sides; i++) {
					double a = Math.PI * 2 * i / sides;
					double b = Math.PI * 2 * (i + 1) / sides;
					k.quad(Kit.p(Math.cos(a) * r1, Math.sin(a) * r1, z1), Kit.p(Math.cos(a) * r0, Math.sin(a) * r0, z0),
							Kit.p(Math.cos(b) * r0, Math.sin(b) * r0, z0), Kit.p(Math.cos(b) * r1, Math.sin(b) * r1, z1), 0.48, 0.48, 0.52, 0.52);
				}
			}
		}

		k.both(false).lit().end();
	}

	/** How wide a shell of the great beam is at a distance from its beginning; 0: it has run out. */
	private static double beamRadius(int shell, double z) {
		double end = 40.0 - shell * 7.0;
		double run = Math.clamp((end - z) / 22.0, 0.0, 1.0);
		return (0.6 + z * 0.055) * (1.0 - shell * 0.3) * Math.sqrt(run);
	}

	/** The round stone in the floor on which the light falls, 2.8 wide, with a sill one feels with the foot. */
	private static void compass(Kit k) {
		k.mat(CommonTiles.ROCK, 0xFFD8D0C0).lathe(24, 1.42, 0, 1.42, 0.02, 1.36, 0.035);
		k.mat(OldquayTiles.COMPASS_STONE).disc(0, 0.032, 0, 1.38, 24, true);
		k.mat(CommonTiles.STEEL, BRASS);

		for (int i = 0; i < 8; i++) {
			double a = Math.PI * i / 4;
			k.latheAt(Math.cos(a) * 1.1, 0.03, Math.sin(a) * 1.1, 8, 0.05, 0, 0.04, 0.02, 0, 0.022);
		}
	}

	/** The works that turned the lens: an iron frame, wheels, a drum with its cable, two weights; stopped. */
	private static void clockwork(Kit k) {
		k.mat(CommonTiles.IRON, 0xFFC8D4D0);

		for (int s = -1; s <= 1; s += 2) {
			double z = s * 0.38;
			k.beam(-0.95, 0, z, -0.75, 1.75, z, 0.08, 0.08).beam(0.95, 0, z, 0.75, 1.75, z, 0.08, 0.08).beam(-0.78, 1.75, z, 0.78, 1.75, z, 0.08, 0.1).beam(-0.86, 0.8, z, 0.86, 0.8, z, 0.06, 0.06);
			k.bow(-0.75, 1.8, z, 0.75, 1.8, z, 0, 0.3, 0, 0.022, 8, 5);
		}

		k.box(-1.0, 0, -0.45, 1.0, 0.08, 0.45);
		double[][] wheels = {{-0.38, 1.2, 0.18, 0.5}, {0.3, 1.36, 0.05, 0.28}, {0.5, 0.95, 0.2, 0.36}, {-0.05, 0.62, -0.1, 0.3}};

		for (double[] w : wheels) {
			k.at(w[0], w[1], w[2], 0, 90, k.r((int) (w[3] * 100), 0, 60));
			k.mat(OldquayTiles.CLOCKWORK).disc(0, 0.03, 0, w[3], 20, true).disc(0, -0.03, 0, w[3], 20, false);
			k.mat(CommonTiles.STEEL, 0xFFB08848).lathe(20, w[3] * 0.93, -0.03, w[3] * 0.93, 0.03);
			k.end();
			k.mat(CommonTiles.STEEL).bar(w[0], w[1], -0.4, w[0], w[1], 0.4, 0.03, 0.03, 6);
		}

		// The drum, its cable down through the floor to the weights.
		k.at(-0.38, 1.2, -0.12, 0, 90, 0).mat(HarbourTiles.WIRE_DRUM).lathe(14, 0.2, -0.22, 0.2, 0.12).end();
		k.mat(CommonTiles.CABLES, 0xFF4A4A48).bar(-0.58, 1.2, -0.2, -0.58, 0.02, -0.2, 0.012, 0.012, 4);
		k.mat(CommonTiles.IRON, 0xFFB0A898).latheAt(-0.58, 0.1, -0.2, 10, 0, 0, 0.13, 0, 0.13, 0.42, 0.05, 0.48, 0, 0.48);
		// The crank, a rag, an oil can; a dial with the tide's ring.
		k.mat(CommonTiles.STEEL, BRASS).bar(0.5, 0.95, 0.38, 0.5, 0.95, 0.6, 0.025, 0.025, 6).beam(0.5, 0.95, 0.58, 0.5, 0.65, 0.58, 0.04, 0.03);
		k.mat(CommonTiles.BOARD_BROWN).bar(0.5, 0.66, 0.58, 0.5, 0.66, 0.74, 0.025, 0.03, 6);
		k.mat(HomeTiles.CLOCK_FACE).onSouth(-0.2, 1.75, 0.2, 2.15, 0.42, 0, 0, 1, 1).mat(CommonTiles.STEEL, BRASS).at(0, 1.95, 0.4).hoop(0, 0, 0, 0.21, 0.02, 14, 4, 2).end();
		k.mat(CommonTiles.STEEL).latheAt(-0.7, 0.08, 0.3, 9, 0.09, 0, 0.09, 0.12, 0.02, 0.19, 0.012, 0.3);
		k.mat(HomeTiles.FABRIC_CHECK, 0xFFB08070).both(true).surface(2, 3, (a, b) -> Kit.p(0.55 + 0.2 * a, 0.84 - 0.34 * b, 0.42 + 0.02 * Math.sin(a * 7 + b * 5))).both(false);
	}

	// --- A house for hands -----------------------------------------------------------------------------

	/** Two blocks of rope along a wall at the origin's height: iron eyes, knots that say what comes next (variant % 4 of them), a shell on a thread. */
	private static void guideRope(Kit k) {
		k.mat(CommonTiles.IRON);

		for (int s = -1; s <= 1; s += 2) {
			k.bar(s * 0.96, 0.05, -0.5, s * 0.96, 0.03, -0.38, 0.016, 0.016, 5).hoop(s * 0.96, 0.0, -0.38, 0.035, 0.01, 7, 3, 0);
		}

		k.mat(CommonTiles.ROPE, 0xFFF0E0C0).rope(-1.0, 0, -0.38, 1.0, 0, -0.38, 0.09, 0.024, 8);
		int knots = k.v % 4;

		for (int i = 0; i < knots; i++) {
			double x = (i - (knots - 1) / 2.0) * 0.12;
			k.ball(x, -0.088 + x * x * 0.09, -0.38, 0.045, 0.04, 0.045, 7, 5, -90, 90);
		}

		if (k.v % 8 >= 4) {
			double x = k.r(4, 0.35, 0.6);
			k.mat(CommonTiles.ROPE).bar(x, -0.06, -0.38, x, -0.2, -0.37, 0.006, 0.006, 3);
			CommonWild.shell(k.at(x, -0.24, -0.37, 0, 80, 0), 0, 0, 0, 0.09);
			k.end();
		}
	}

	/** A tray with a hollow for each thing, notches at its edge: pot, two cups, a tin, a spoon. */
	private static void teaBoard(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN, 0xFFE8D0B0).bev(-0.34, 0, -0.2, 0.34, 0.035, 0.2, 0.01, Kit.ALL);

		for (int i = 0; i < 5; i++) {
			k.mat(CommonTiles.BOARD_BROWN, 0xFF6A5040).box(-0.3 + i * 0.05, 0.03, 0.17, -0.285 + i * 0.05, 0.037, 0.21);
		}

		k.mat(CommonTiles.ROPE).bow(-0.34, 0.03, -0.1, -0.34, 0.03, 0.1, -0.06, 0.05, 0, 0.012, 5, 4).bow(0.34, 0.03, -0.1, 0.34, 0.03, 0.1, 0.06, 0.05, 0, 0.012, 5, 4);
		k.at(-0.17, 0.035, -0.03, 200);
		HomeKitchen.kettle(k, 1);
		k.end();
		HomeKitchen.cup(k, 0.06, 0.035, 0.06, 3, true);
		HomeKitchen.cup(k, 0.22, 0.035, 0.04, 9, true);
		k.mat(CommonTiles.STEEL, 0xFF7FA39B).latheAt(0.12, 0.035, -0.12, 10, 0.055, 0, 0.055, 0.1, 0.05, 0.105, 0.05, 0.125, 0, 0.13);
		k.mat(CommonTiles.STEEL).bar(0.2, 0.045, -0.14, 0.31, 0.045, -0.08, 0.006, 0.01, 4);
	}

	/** Shells, bones and bits of glass on threads: every one of them tells another wind. Hangs from the cell's top. */
	private static void chime(Kit k) {
		k.mat(CommonTiles.ROPE).bar(0, 1 + k.over(0, 0), 0, 0, 0.82, 0, 0.008, 0.008, 4);
		k.mat(CommonTiles.WOOD_GREY).hoop(0, 0.8, 0, 0.2, 0.014, 12, 5, 1);

		for (int i = 0; i < 3; i++) {
			double a = Math.PI * 2 * i / 3;
			k.mat(CommonTiles.ROPE).bar(0, 0.86, 0, Math.cos(a) * 0.2, 0.8, Math.sin(a) * 0.2, 0.005, 0.005, 3);
		}

		for (int i = 0; i < 7; i++) {
			double a = Math.PI * 2 * i / 7;
			double x = i == 6 ? 0 : Math.cos(a) * 0.19;
			double z = i == 6 ? 0 : Math.sin(a) * 0.19;
			double l = k.r(i, 0.25, 0.6);
			k.mat(CommonTiles.ROPE, 0xFFE8E0D0).bar(x, 0.8, z, x, 0.8 - l, z, 0.004, 0.004, 3);

			switch ((i + k.v) % 3) {
				case 0 -> {
					CommonWild.shell(k.at(x, 0.8 - l - 0.05, z, i * 50, 80, 0), 0, 0, 0, 0.08);
					k.end();
				}
				case 1 -> k.mat(CommonTiles.BONE).bar(x, 0.82 - l, z, x + 0.01, 0.6 - l, z, 0.013, 0.01, 5);
				default -> k.mat(HarbourTiles.GLASS_PORT, k.pick(i + 10, 0xFFA8E0D0, 0xFFE0C890, 0xFF90B0D8)).rock(x, 0.77 - l, z, 0.035, 0.05, 0.02, i, false);
			}
		}
	}

	/** Two boards on a wall with small carved boats: variant & 15 of them, no two alike (variant >> 4: which). */
	private static void boatShelf(Kit k) {
		int n = Math.max(1, k.v & 15);
		int seed = k.v >> 4;
		k.mat(CommonTiles.BOARD_GREY);

		for (int row = 0; row < 2; row++) {
			double y = 0.06 + row * 0.46;
			k.bev(-0.78, y - 0.03, -0.5, 0.78, y, -0.24, 0.008, Kit.ALL);

			for (int s = -1; s <= 1; s += 2) {
				k.beam(s * 0.62, y - 0.04, -0.27, s * 0.62, y - 0.16, -0.48, 0.03, 0.03);
			}
		}

		for (int i = 0; i < n; i++) {
			int row = i * 2 / Math.max(2, n);
			int first = row == 0 ? 0 : (n + 1) / 2;
			int many = row == 0 ? (n + 1) / 2 : n - (n + 1) / 2;
			double x = many == 1 ? 0 : -0.62 + 1.24 * (i - first) / (many - 1);
			smallBoat(k.at(x, 0.06 + row * 0.46, -0.37, k.r(i + seed * 20, -25, 25) + 180 * (k.r(i + 40) < 0.4 ? 1 : 0)), seed * 31 + i);
			k.end();
		}
	}

	/** A boat of driftwood as a hand carves it that does not see it: hull, mast, a sail of cloth or leather, no two alike. */
	private static void smallBoat(Kit k, int v) {
		Kit o = k.other(v);
		double l = o.r(1, 0.085, 0.125);
		double w = o.r(2, 0.03, 0.042);
		k.mat(CommonTiles.WOOD_GREY, o.pick(3, 0xFFFFFFFF, 0xFFD8B890, 0xFFB8A898, 0xFFE8D8C0)).scale(0.3);
		k.surface(6, 2, (a, b) -> {
			double t = a * Math.PI * 2;
			double x = Math.cos(t) * l * (Math.cos(t) > 0 ? 1.15 : 0.9);
			double z = -Math.sin(t) * w * (Math.cos(t) > 0.6 ? 0.7 : 1);
			return Kit.p(x * (1 - 0.3 * b), 0.05 * (1 - b) + (Math.cos(t) > 0.8 ? 0.015 * (1 - b) : 0), z * (1 - 0.35 * b));
		});
		k.quad(Kit.p(-l * 0.8, 0.045, -w), Kit.p(-l * 0.8, 0.045, w), Kit.p(l * 1.05, 0.05, w * 0.4), Kit.p(l * 1.05, 0.05, -w * 0.4), 0, 0, 0.6, 0.3);
		double h = o.r(4, 0.13, 0.2);
		k.bar(0, 0.04, 0, o.r(5, -0.01, 0.01), h, 0, 0.004, 0.003, 4);
		k.mat(o.r(6) < 0.6 ? HomeTiles.LINEN : CommonTiles.LEATHER, o.pick(7, 0xFFF0E8D8, 0xFFB9654A, 0xFF7FA39B, 0xFFD8B061, 0xFF6F8296, 0xFFE9E2D2)).both(true);
		k.quad(Kit.p(0.003, h * 0.97, 0), Kit.p(-l * 0.75, 0.065, 0.015), Kit.p(0.003, 0.065, 0), Kit.p(0.003, h * 0.97, 0), 0, 0, 0.4, 0.4).both(false);
	}

	/** A rowing boat cut open on one side and made a bench: one sits in it as in a shell, looking to +z; seat 0.46. */
	private static void boatBench(Kit k) {
		HarbourBoats.BoatHole open = (t, s, side) -> side > 0 && t > 0.2 && t < 0.74 && s > 0.45;
		k.at(0, 0.02, 0.1, -90, 0, 0).size(0.92);
		HarbourBoats.rowHull(k, Kit.TEAL, Kit.SALT, open);
		k.end();
		k.mat(CommonTiles.BOARD_GREY);

		for (int i = 0; i < 4; i++) {
			k.board(-1.05, 0.42, -0.3 + i * 0.155, 0.95, 0.46, -0.16 + i * 0.155);
		}

		for (int s = -1; s <= 1; s += 2) {
			k.box(s * 0.8 - 0.04, 0.03, -0.2, s * 0.8 + 0.04, 0.42, 0.24);
		}

		HomeModels.cushionAt(k, -0.5, 0.46, -0.05, 5, 0, HomeTiles.KNIT, 0xFFB9654A);
		HomeModels.cushionAt(k, 0.35, 0.46, -0.06, -8, 0, HomeTiles.QUILT, 0xFFFFFFFF);
		k.mat(HomeTiles.KNIT, 0xFF8FA08C).both(true).surface(4, 5, (a, b) -> Kit.p(0.62 + 0.42 * a, b < 0.4 ? 0.72 - 0.0 * b : 0.72 - (b - 0.4) * 0.45, -0.42 + 0.24 * Math.min(1, b * 2) + 0.02 * Math.sin(a * 9))).both(false);
	}

	/** A feeding trough of ship's planks with dry kelp in it. */
	private static void trough(Kit k) {
		k.mat(CommonTiles.BOARD_GREY);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(0, 0.31, s * 0.2, 0.001, 0.31, s * 0.2, 0.01, 0.01).at(0, 0.16, s * 0.12, 0, s * -28, 0).box(-0.65, 0, -0.02, 0.65, 0.3, 0.02).end();
			k.box(s * 0.62 - 0.03, 0, -0.25, s * 0.62 + 0.03, 0.44, 0.25);
		}

		k.box(-0.62, 0.14, -0.12, 0.62, 0.18, 0.12);
		k.mat(CommonTiles.KELP, 0xFFD8C8A0).both(true);

		for (int i = 0; i < 5; i++) {
			k.at(-0.45 + i * 0.22, 0.3, 0, i * 70, 80, 0).onSouth(-0.2, -0.25, 0.2, 0.25, 0, 0, 0, 1, 1).end();
		}

		k.both(false);
	}

	/** Two blocks of a vegetable bed: earth between boards; 0 sea cabbage, 1 beans on strings, 2 leeks, 3 lavender, 4 gone to salt. */
	private static void vegRow(Kit k) {
		int kind = k.kind(5);
		k.mat(CommonTiles.BOARD_GREY).board(-1.0, 0, -0.36, 1.0, 0.2, -0.32).board(-1.0, 0, 0.32, 1.0, 0.2, 0.36).board(-1.0, 0, -0.32, -0.96, 0.18, 0.32).board(0.96, 0, -0.32, 1.0, 0.18, 0.32);
		k.mat(kind == 4 ? CommonTiles.ROCK_SALT : CommonTiles.ROCK, kind == 4 ? 0xFFE8E0D0 : 0xFF7A5C46).surface(8, 3, (a, b) -> Kit.p(-0.97 + 1.94 * a, 0.15 + (a > 0 && a < 1 && b > 0 && b < 1 ? 0.05 + 0.025 * Math.sin(a * 25 + b * 9) : 0), -0.33 + 0.66 * b));

		switch (kind) {
			case 0 -> {
				for (int i = 0; i < 4; i++) {
					double x = -0.74 + i * 0.49;
					double s = k.r(i, 0.15, 0.22);

					for (int j = 0; j < 3; j++) {
						k.at(x, 0.2 + j * 0.045, (i % 2) * 0.12 - 0.06, j * 40 + i * 20).mat(OldquayTiles.CABBAGE, j == 0 ? 0xFFC8D8C0 : 0xFFFFFFFF).both(true).disc(0, 0, 0, s * (1 - j * 0.25), 10, true).both(false).end();
					}
				}
			}
			case 1 -> {
				k.mat(CommonTiles.WOOD_GREY).bar(-0.9, 1.5, 0, 0.9, 1.52, 0, 0.018, 0.018, 5).bar(-0.88, 0.1, 0, -0.88, 1.56, 0, 0.022, 0.018, 5).bar(0.88, 0.1, 0, 0.88, 1.56, 0, 0.022, 0.018, 5);

				for (int i = 0; i < 5; i++) {
					double x = -0.7 + i * 0.35;
					k.mat(CommonTiles.ROPE).bar(x, 0.18, 0, x, 1.51, 0, 0.005, 0.005, 3);
					k.cross(OldquayTiles.BEAN_LEAVES, 0xFFFFFFFF, x, 0.17, 0, 0.5, k.r(i, 0.95, 1.35), 2, i * 40);
				}
			}
			case 2 -> {
				for (int i = 0; i < 9; i++) {
					double x = -0.84 + i * 0.21;
					double z = (i % 2) * 0.26 - 0.13;
					k.mat(HomeTiles.LINEN).bar(x, 0.15, z, x, 0.27, z, 0.02, 0.018, 6);
					k.mat(CommonTiles.PAINT, 0xFF7C9A74).both(true);

					for (int j = 0; j < 4; j++) {
						double a = j * 1.6 + i;
						k.quad(Kit.p(x + Math.cos(a) * 0.12, 0.6, z + Math.sin(a) * 0.12), Kit.p(x - 0.012, 0.26, z), Kit.p(x + 0.012, 0.26, z), Kit.p(x + Math.cos(a) * 0.12 + 0.01, 0.6, z + Math.sin(a) * 0.12), 0, 0, 0.1, 0.5);
					}

					k.both(false);
				}
			}
			case 3 -> {
				for (int i = 0; i < 4; i++) {
					k.cross(CommonTiles.TUFT_GREEN, 0xFFFFFFFF, -0.72 + i * 0.48, 0.16, (i % 2) * 0.16 - 0.08, 0.6, k.r(i, 0.5, 0.7), 2, i * 33);
				}
			}
			default -> {
				for (int i = 0; i < 4; i++) {
					k.cross(OldquayTiles.DEAD_STALKS, 0xFFFFFFFF, -0.72 + i * 0.48, 0.15, (i % 2) * 0.2 - 0.1, 0.55, k.r(i, 0.35, 0.65), 2, i * 41);
				}

				k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, 0.2, 0.225, 0, 0.6);
			}
		}
	}

	// --- The climb ---------------------------------------------------------------------------------------

	/** A cargo net, 3 wide and 4 high, hanging from y 4 before the wall; variant & 1: its lower end torn. */
	private static void cargoNet(Kit k) {
		boolean torn = (k.v & 1) == 1;
		double z0 = -0.3;
		k.mat(CommonTiles.ROPE, 0xFFE8D4AC);

		for (int i = 0; i < 6; i++) {
			double x = -1.45 + i * 0.58;
			double low = torn ? k.r(i, 0.2, 1.5) : 0.0;
			double[] way = new double[7 * 3];

			for (int j = 0; j < 7; j++) {
				double y = 4.0 - (4.0 - low) * j / 6;
				way[j * 3] = x + 0.05 * Math.sin(y * 2.3 + i);
				way[j * 3 + 1] = y;
				way[j * 3 + 2] = z0 + 0.06 * Math.sin(y * 1.7 + i * 0.9);
			}

			k.tube(i == 0 || i == 5 ? 0.045 : 0.034, 5, false, way);
		}

		for (int j = 0; j < 9; j++) {
			double y = 3.9 - j * 0.47;
			int from = 0;
			int to = 5;

			// (Torn: a rope across ends at the first one down that is too short for it.)
			while (torn && to > 0 && k.r(to, 0.2, 1.5) > y - 0.03) {
				to--;
			}

			for (int i = to; torn && i >= 0; i--) {
				if (k.r(i, 0.2, 1.5) > y - 0.03) {
					from = i + 1;
					break;
				}
			}

			if (to <= from) {
				continue;
			}

			double[] way = new double[(to - from + 1) * 3];

			for (int i = from; i <= to; i++) {
				double x = -1.45 + i * 0.58;
				way[(i - from) * 3] = x + 0.05 * Math.sin(y * 2.3 + i);
				way[(i - from) * 3 + 1] = y - 0.05 * Math.sin((i - from) * 1.3);
				way[(i - from) * 3 + 2] = z0 + 0.06 * Math.sin(y * 1.7 + i * 0.9) + 0.01;
			}

			k.tube(0.03, 5, false, way);

			// Knots where they cross.
			for (int i = from; i <= to; i += 2) {
				k.ball(way[(i - from) * 3], way[(i - from) * 3 + 1], way[(i - from) * 3 + 2], 0.06, 5, 3);
			}
		}
	}

	/** Two ropes and five rungs, two blocks high, before a wall; one rung is gone or hangs aslant. */
	private static void ropeLadder(Kit k) {
		int bad = k.v % 7;
		k.mat(CommonTiles.ROPE);

		for (int s = -1; s <= 1; s += 2) {
			k.tube(0.022, 4, false, s * 0.24, 2.0, -0.38, s * 0.25, 1.4, -0.36, s * 0.235, 0.7, -0.37, s * 0.24, 0, -0.38);
		}

		for (int i = 0; i < 5; i++) {
			double y = 0.2 + i * 0.4;

			if (i == bad) {
				k.mat(CommonTiles.WOOD_GREY).bar(-0.25, y, -0.37, -0.1, y - 0.33, -0.35, 0.024, 0.024, 5);
				continue;
			}

			k.mat(CommonTiles.WOOD_GREY).bar(-0.29, y, -0.37, 0.29, y + 0.01, -0.37, 0.026, 0.024, 6);
			k.mat(CommonTiles.ROPE).ball(-0.24, y - 0.03, -0.37, 0.034, 5, 3).ball(0.24, y - 0.03, -0.37, 0.034, 5, 3);
		}
	}

	/** Three uprights with rungs over two cells, new wood among the grey; as high as the variant says. */
	private static void ladderBroad(Kit k) {
		int high = Math.clamp(k.v % 16, 2, 12);

		for (int s = -1; s <= 1; s++) {
			k.mat(s == 0 ? CommonTiles.BOARD_BROWN : CommonTiles.BOARD_GREY).box(s * 0.86 - 0.05, 0, -0.47, s * 0.86 + 0.05, high + (s == 0 ? -0.08 : 0.0), -0.37);
		}

		for (int i = 0; i < high * 5 / 2; i++) {
			double y = 0.24 + i * 0.4;
			boolean mended = i % 6 == 3;
			k.mat(mended ? CommonTiles.BOARD_BROWN : CommonTiles.BOARD_GREY).board(-0.94, y - 0.035, -0.37, 0.94, y + 0.035, -0.31);

			if (mended) {
				k.mat(CommonTiles.ROPE, 0xFFF0E0C0);

				for (int s = -1; s <= 1; s += 2) {
					k.box(s * 0.86 - 0.07, y - 0.06, -0.38, s * 0.86 + 0.07, y + 0.06, -0.29);
				}
			}
		}
	}

	/**
	 * What a lift's rope runs over, hung under a beam (the origin is on the beam's underside, right over the lift): two sheaves in
	 * their blocks, the rope from one to the other and down to a coil on the ground. Variant: the blocks between the two ends of
	 * the rope (1..15) + 16 x how far below the beam the ground is. The rope of the lift itself ends {@link #SHEAVE} below the beam.
	 */
	private static void hoistRig(Kit k) {
		int span = Math.max(1, k.v & 15);
		int drop = k.v >> 4 & 63;
		double r = 0.28;

		for (int end = 0; end <= 1; end++) {
			double x = end == 0 ? r : span - r;
			k.mat(CommonTiles.IRON).box(x - 0.13, -0.06, -0.13, x + 0.13, 0.0, 0.13).hoop(x, -0.1, 0, 0.06, 0.02, 8, 4, 0);

			for (int s = -1; s <= 1; s += 2) {
				k.mat(CommonTiles.BOARD_BROWN).bev(x - 0.17, -0.92, s * 0.1 - 0.035, x + 0.17, -0.14, s * 0.1 + 0.035, 0.03);
				k.mat(CommonTiles.IRON).box(x - 0.045, -0.95, s * 0.145 - 0.012, x + 0.045, -0.1, s * 0.145 + 0.012);
			}

			k.mat(CommonTiles.IRON).bar(x, SHEAVE, -0.19, x, SHEAVE, 0.19, 0.035, 0.035, 6);
			k.mat(CommonTiles.RUST).hoop(x, SHEAVE, 0, r - 0.045, 0.03, 14, 5, 2);

			for (int i = 0; i < 3; i++) {
				double a = i * Math.PI / 3;
				k.beam(x - Math.cos(a) * 0.22, SHEAVE - Math.sin(a) * 0.22, 0, x + Math.cos(a) * 0.22, SHEAVE + Math.sin(a) * 0.22, 0, 0.03, 0.03);
			}
		}

		// The rope: up over the first, along, down over the second.
		double[] way = new double[(7 + 7 + (drop > 0 ? 1 : 0)) * 3];

		for (int i = 0; i < 14; i++) {
			double a = Math.PI - Math.PI / 2 * (i % 7) / 6 - (i >= 7 ? Math.PI / 2 : 0);
			way[i * 3] = (i < 7 ? r : span - r) + Math.cos(a) * r;
			way[i * 3 + 1] = SHEAVE + Math.sin(a) * r;
		}

		if (drop > 0) {
			way[42] = span + 0.04;
			way[43] = -drop + 0.1;
			way[44] = 0.05;
		}

		k.mat(CommonTiles.ROPE).tube(0.05, 5, false, way);

		if (drop > 0) {
			k.mat(CommonTiles.ROPE_COIL).disc(span + 0.1, -drop + 0.1, 0.12, 0.34, 12, true);
			k.mat(CommonTiles.ROPE);

			for (int i = 0; i < 3; i++) {
				k.hoop(span + 0.1, -drop + 0.05 + i * 0.05, 0.12, 0.33 - i * 0.05, 0.045, 14, 5, 1);
			}
		}
	}

	/** A pole of driftwood, wedged into the ground with stones; its top is 1.9 blocks up. */
	private static void pennantPole(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).bar(0, -0.05, 0, 0.02, 1.9, 0.0, 0.05, 0.035, 6);
		k.mat(CommonTiles.ROPE, 0xFFF0E0C0).lathe(7, 0, 1.72, 0.055, 1.72, 0.055, 1.8, 0, 1.8);
		k.mat(CommonTiles.ROCK);

		for (int i = 0; i < 4; i++) {
			double a = i * Math.PI / 2 + k.r(i, 0.0, 0.8);
			k.rock(Math.cos(a) * 0.13, 0.06, Math.sin(a) * 0.13, 0.12, 0.1, 0.11, k.v + i, true);
		}
	}

	/** Rails and rungs of driftwood nailed to a wall, two blocks high. */
	private static void ladderWood(Kit k) {
		int bad = k.v % 6;
		k.mat(CommonTiles.BOARD_GREY).box(-0.31, 0, -0.46, -0.24, 2, -0.38).box(0.24, 0, -0.46, 0.31, 2, -0.38);

		for (int i = 0; i < 5; i++) {
			double y = 0.2 + i * 0.4;

			if (i == bad) {
				k.mat(CommonTiles.BOARD_GREY).box(-0.3, y - 0.03, -0.38, -0.14, y + 0.02, -0.35);
				continue;
			}

			if (i == bad - 1) {
				k.mat(CommonTiles.ROPE).rope(-0.27, y, -0.36, 0.27, y, -0.36, 0.05, 0.022, 4);
				continue;
			}

			k.mat(CommonTiles.BOARD_GREY).board(-0.33, y - 0.03, -0.38, 0.33, y + 0.03, -0.34);
		}
	}

	/** A nest of kelp and twine: variant % 3: 0 eggs, 1 shells of eggs and down, 2 empty with a find of the birds'. */
	private static void nest(Kit k, double r, double h) {
		k.mat(OldquayTiles.NEST).surface(14, 5, (a, b) -> {
			double lon = -Math.PI * 2 * a;
			int i = (int) Math.round(a * 14) % 14;
			double wild = 1 + 0.12 * Math.sin(i * 2.1 + k.v) + 0.06 * Math.sin(i * 5.3);
			double rr = b < 0.21 ? 0.18 : b < 0.41 ? 0.6 : b < 0.61 ? 0.78 : b < 0.81 ? 0.98 : 1.12;
			double y = b < 0.21 ? 0.3 : b < 0.41 ? 0.45 : b < 0.61 ? 1.0 : b < 0.81 ? 0.75 : 0.0;
			return Kit.p(Math.cos(lon) * r * rr * (b < 0.3 ? 1 : wild), b == 0 ? h * 0.28 : h * y, Math.sin(lon) * r * rr * (b < 0.3 ? 1 : wild));
		});
		k.disc(0, h * 0.29, 0, r * 0.25, 8, true);
		k.mat(OldquayTiles.NEST);

		for (int i = 0; i < 12; i++) {
			double a = i * 0.52 + k.r(i);
			k.bar(Math.cos(a) * r * 0.85, h * 0.8, Math.sin(a) * r * 0.85, Math.cos(a + 0.5) * r * 1.3, h * k.r(i + 20, 0.3, 1.1), Math.sin(a + 0.5) * r * 1.3, 0.012, 0.006, 4);
		}

		int n = 3;

		switch (k.kind(3)) {
			case 0 -> {
				for (int i = 0; i < n; i++) {
					double a = i * 2.1 + k.v;
					k.mat(CommonTiles.SHELL, 0xFFB8D8D0).ball(Math.cos(a) * r * 0.24, h * 0.45 + 0.03, Math.sin(a) * r * 0.24, r * 0.17, r * 0.22, r * 0.17, 9, 6, -90, 90);
				}
			}
			case 1 -> k.mat(CommonTiles.SHELL, 0xFFB8D8D0).both(true).ball(r * 0.2, h * 0.42, 0, r * 0.17, r * 0.2, r * 0.17, 8, 3, -90, 10).ball(-r * 0.2, h * 0.42, r * 0.15, r * 0.16, r * 0.18, r * 0.16, 8, 3, -90, 0).both(false);
			default -> k.mat(CommonTiles.STEEL, BRASS).at(r * 0.1, h * 0.42, 0, 30).hoop(0, 0, 0, 0.07, 0.012, 9, 4, 1).end().mat(HarbourTiles.GLASS_PORT, 0xFFA8E0D0).rock(-r * 0.2, h * 0.4, r * 0.1, 0.05, 0.04, 0.04, 3, false);
		}

		k.mat(OldquayTiles.FEATHERS).both(true).at(0, 0, 0, k.v * 40).onTop(-r * 0.5, -r * 0.5, r * 1.2, r * 1.2, h * 0.62, 0, 0, 1, 1).end().both(false);
	}

	/** A rowing boat that hangs on four ropes from above (variant: how many blocks up they reach, 2 to 7): the tide left it so. One can stand in it. */
	private static void boatOnRopes(Kit k) {
		double up = 2 + k.v % 6;
		k.at(0, -0.08, 0, 0, 1.5, 2.5);
		HarbourBoats.rowHull(k, Kit.OCHRE, Kit.NAVY, null);
		k.mat(CommonTiles.BOARD_GREY);

		for (int i = -2; i <= 2; i++) {
			k.board(i * 0.2 - 0.095, 0.39, -1.45, i * 0.2 + 0.095, 0.42, 0.95);
		}

		HarbourBoats.thwart(k, HarbourBoats.ROW, 0.16, 0.86, 0.26);
		HarbourBoats.oar(k, 0.42, 0.5, -1.3, 0.38, 0.52, 1.1);
		k.mat(CommonTiles.ROPE_COIL).disc(-0.2, 0.44, 0.75, 0.2, 10, true);
		k.end();
		k.mat(CommonTiles.ROPE);

		for (int s = -1; s <= 1; s += 2) {
			for (int e = -1; e <= 1; e += 2) {
				double z = e < 0 ? -1.25 : 0.95;
				k.tube(0.03, 5, false, s * 0.6, 0.55, z, s * 0.3, 1.4, z * 0.98, s * 0.05, 2.0, z * 0.95);
				k.ball(s * 0.6, 0.52, z, 0.055, 6, 4);
			}
		}

		for (int e = -1; e <= 1; e += 2) {
			double z = (e < 0 ? -1.25 : 0.95) * 0.95;
			k.mat(CommonTiles.IRON).hoop(0, 2.0, z, 0.07, 0.018, 9, 4, 0);
			k.mat(CommonTiles.ROPE).tube(0.036, 5, false, 0, 2.05, z, 0.02, (2 + up) / 2, z, 0, up + 0.95, z);
			k.mat(CommonTiles.IRON).hoop(0, up + 0.9, z, 0.08, 0.02, 9, 4, 0).bar(0, up + 0.95, z, 0, up + 1.1, z, 0.03, 0.03, 5);
		}
	}

	/** A flat cargo basket on a rope with a hook, the rope runs up 5 blocks to a pulley. */
	private static void hoistBasket(Kit k) {
		k.mat(CommonTiles.BOARD_GREY);

		for (int i = 0; i < 5; i++) {
			k.board(-0.6 + i * 0.24, 0.05, -0.6, -0.37 + i * 0.24, 0.1, 0.6);
		}

		k.mat(HomeTiles.WICKER).box(-0.6, 0.1, -0.6, 0.6, 0.35, -0.55).box(-0.6, 0.1, 0.55, 0.6, 0.35, 0.6).box(-0.6, 0.1, -0.55, -0.55, 0.35, 0.55);
		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < 4; i++) {
			k.rope(i % 2 == 0 ? -0.57 : 0.57, 0.1, i < 2 ? -0.57 : 0.57, 0, 1.6, 0, 0.02, 0.022, 3);
		}

		k.mat(CommonTiles.IRON).hoop(0, 1.66, 0, 0.07, 0.018, 9, 4, 2).bow(0, 1.95, 0, 0.0, 1.7, 0.0, 0.12, 0, 0, 0.02, 6, 5);
		k.mat(CommonTiles.ROPE).bar(0, 1.95, 0, 0, 4.7, 0, 0.026, 0.026, 5);
		k.mat(CommonTiles.BOARD_BROWN).box(-0.06, 4.6, -0.14, 0.06, 4.95, 0.14).mat(CommonTiles.IRON).at(0, 4.75, 0, 90, 90, 0).lathe(12, 0, -0.05, 0.13, -0.05, 0.1, 0, 0.13, 0.05, 0, 0.05).end();
		CommonModels.sack(k, 0.15, 0.1, -0.2, 40, 0, 0xFFD8C8A8, k.v);
	}
}
