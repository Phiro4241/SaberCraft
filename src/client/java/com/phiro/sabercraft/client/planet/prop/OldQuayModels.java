package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.OldquayTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.area.oldquay.HeightMarks;
import com.phiro.sabercraft.planet.prop.OldQuayProps;

/** Phase 34: the shapes of {@link com.phiro.sabercraft.planet.prop.OldQuayProps}. */
final class OldQuayModels {
	private static final int BRASS = 0xFFD8B070;

	private OldQuayModels() {
	}

	static void init() {
		PropModels.add("oq_gate", Kit.of(OldQuayModels::gate));
		PropModels.add("oq_gate_open", Kit.of(OldQuayModels::gateOpen));
		PropModels.add("oq_gate_gifts", Kit.of(OldQuayModels::gifts));
		PropModels.add("oq_barrier", Kit.of(OldQuayModels::barrier));
		PropModels.add("oq_suitcase", Kit.of(OldQuayModels::suitcase));
		PropModels.add("oq_lamp", Kit.of(k -> berthLamp(k, true)));
		PropModels.add("oq_lamp_off", Kit.of(k -> berthLamp(k, false)));
		PropModels.add("oq_board", Kit.of(OldQuayModels::board));
		PropModels.add("oq_boom_4", Kit.of(OldQuayModels::boom));
		PropModels.add("oq_swing", Kit.of(OldQuayModels::swing));
		PropModels.add("oq_frame", Kit.of(OldQuayModels::frame));
		PropModels.add("oq_hooks", Kit.of(OldQuayModels::hooks));
		PropModels.add("oq_boots", Kit.of(OldQuayModels::boots));
		PropModels.add("oq_stove", Kit.of(k -> stove(k, true)));
		PropModels.add("oq_stove_off", Kit.of(k -> stove(k, false)));
		PropModels.add("oq_music_box", Kit.of(OldQuayModels::musicBox));
		PropModels.add("oq_drawings", Kit.of(OldQuayModels::drawings));
		PropModels.add("oq_drawing_long", Kit.of(OldQuayModels::drawingLong));
		PropModels.add("oq_thing", Kit.of(OldQuayThings::thing));
		PropModels.add("oq_hideout", Kit.of(OldQuayModels::hideout));
		PropModels.add("oq_blanket", Kit.of(OldQuayModels::blanket));
		PropModels.add("sleep_cover", Kit.of(OldQuayModels::cover));
		PropModels.add("oq_slate", Kit.of(OldQuayModels::slate));
		PropModels.add("oq_school_desk", Kit.of(OldQuayModels::schoolDesk));
		PropModels.add("oq_wash", Kit.of(OldQuayModels::wash));
		PropModels.add("oq_towels", Kit.of(OldQuayModels::towels));
		PropModels.add("oq_drawer_desk", Kit.of(OldQuayModels::drawerDesk));
		PropModels.add("oq_ray", Kit.of(OldQuayModels::ray));
		PropModels.add("oq_telescope", Kit.of(OldQuayModels::telescope));
		PropModels.add("oq_mist", Kit.of(OldQuayModels::mist));
		PropModels.add("oq_papers", Kit.of(OldQuayModels::papers));

		for (String id : OldQuayProps.LIT) {
			// The lit lamp a hair larger than the dead one, so that it covers it.
			PropModels.add("lit_" + id, (b, v) -> {
				b.push().scale(1.012F, 1.004F, 1.012F);
				PropModels.of(id).draw(b, v);
				b.pop();
			});
		}
	}

	// --- Outside ---------------------------------------------------------------------------------------

	/** One leaf of the gate, from its hinge at x = 0 to 2.45: iron frame, bars, a sheet of ship's plate below, a wave of iron on top. */
	private static void leaf(Kit k) {
		k.mat(CommonTiles.IRON, 0xFFC8D0CC);
		k.box(0, 0.08, -0.05, 0.1, 3.1, 0.05).box(2.35, 0.08, -0.05, 2.45, 2.85, 0.05).box(0.1, 0.08, -0.04, 2.35, 0.18, 0.04).box(0.1, 1.05, -0.04, 2.35, 1.15, 0.04).box(0.1, 2.5, -0.04, 2.35, 2.6, 0.04);

		for (int i = 1; i < 9; i++) {
			double x = 0.05 + i * 0.262;
			double top = 2.72 + 0.28 * Math.pow(1 - i / 9.0, 1.5) + (i % 2) * 0.1;
			double bend = k.r(i) < 0.18 ? 0.09 : 0;
			k.tube(0.022, 5, false, x, 1.12, 0, x + bend, 1.8, bend * 0.8, x, 2.5, 0, x, top, 0);
			k.lathe(1, 0, 0).latheAt(x, top, 0, 5, 0.022, 0, 0.045, 0.05, 0, 0.16);
		}

		k.mat(HarbourTiles.HULL_PLATE, 0xFF8FA49C).box(0.12, 0.2, -0.015, 2.33, 1.05, 0.015);
		k.mat(CommonTiles.RUST).beam(0.14, 0.24, 0.03, 2.3, 1.0, 0.03, 0.05, 0.03);

		for (int i = 0; i < 2; i++) {
			k.mat(CommonTiles.IRON).bar(-0.03, 0.5 + i * 1.7, 0, -0.03, 0.75 + i * 1.7, 0, 0.05, 0.05, 6);
		}
	}

	/** The post on that side is thinner than the wall on the other: straps of iron reach over to it. */
	private static void hinges(Kit k) {
		for (int i = 0; i < 2; i++) {
			k.mat(CommonTiles.IRON).box(2.44, 0.56 + i * 1.7, -0.045, 2.78, 0.69 + i * 1.7, 0.045);
		}
	}

	/** The gate shut: two leaves, chains through the bars, a padlock, a plate with the harbour's sign; faded flowers, ribbons. */
	private static void gate(Kit k) {
		leaf(k.at(-2.47, 0, 0));
		k.end();
		leaf(k.at(2.47, 0, 0, 180));
		k.end();
		hinges(k);
		// Chains crosswise, and one round the middle posts.
		chained(k, -1.55, 1.72, 0.075, 1.3, 1.45, 0.075, 0.24, 0.13);
		chained(k, -0.95, 1.22, 0.085, 1.5, 1.72, 0.085, 0.16, 0.13);
		chained(k, -0.28, 1.5, 0.1, 0.28, 1.52, 0.1, 0.2, 0.11);
		chained(k, -0.3, 2.15, 0.09, -0.24, 1.18, 0.1, 0.0, 0.1);
		k.mat(CommonTiles.STEEL, BRASS).bev(-0.09, 1.2, 0.09, 0.09, 1.4, 0.17, 0.015).mat(CommonTiles.IRON).bow(-0.055, 1.39, 0.13, 0.055, 1.39, 0.13, 0, 0.13, 0, 0.014, 6, 5).box(-0.012, 1.27, 0.168, 0.012, 1.32, 0.175);
		// The plate: keep out, the year scratched off.
		k.at(1.15, 1.95, 0.06, 0, 0, -7).mat(CommonTiles.STEEL, 0xFFD8CDB4).box(-0.36, -0.22, 0, 0.36, 0.22, 0.015).mat(CommonTiles.SCRIPT, 0xFFA04838).onSouth(-0.3, -0.05, 0.3, 0.17, 0.018, 0, 0, 1, 0.4).mat(CommonTiles.RUST).bolts(-0.31, 0.17, 0.016, 0.31, 0.17, 0.016, 2, 0.02).end();
		// Strings of flowers, 22 summers old; one somebody renewed.
		flowers(k, -2.0, 1.75, -0.7, 1.95, false, 1);
		flowers(k, -1.4, 2.35, 0.2, 2.2, false, 2);
		flowers(k, 0.55, 2.35, 2.0, 2.5, false, 3);
		k.at(-1.55, 1.28, 0.08, 0, 0, 12).mat(OldquayTiles.FLOWERS_NEW).both(true).onSouth(-0.2, -0.2, 0.2, 0.22, 0.02, 0, 0, 1, 1).both(false).mat(HomeTiles.LINEN, 0xFFB8C8D8).bar(-0.03, -0.12, 0.02, 0.05, -0.1, 0.03, 0.02, 0.02, 5).end();
		// Ribbons, sun-bleached, one for each who went.
		for (int i = 0; i < 14; i++) {
			double x = -2.2 + i * 0.33 + k.r(i, -0.06, 0.06);
			double y = k.r(i + 20, 1.3, 2.45);
			double l = k.r(i + 40, 0.25, 0.5);
			k.mat(HomeTiles.LINEN, k.pick(i + 60, 0xFFD8CDB4, 0xFFB8A898, 0xFF9DB0AC, 0xFFC8A890, 0xFFB4B8C4)).both(true).surface(1, 3, (a, b) -> Kit.p(x + 0.035 * a + 0.03 * Math.sin(b * 4 + x), y - l * b, 0.05 + 0.05 * b * Math.sin(b * 5 + x * 3))).both(false);
		}

		// A child's drawing behind glass, tied to the bars.
		k.at(-0.55, 2.0, 0.06, 0, 0, 5).mat(CommonTiles.BOARD_BROWN).box(-0.2, -0.18, 0, 0.2, 0.18, 0.02).mat(OldquayTiles.KIDS_B, 0xFFE0D8C8).quarter(3, -0.17, -0.15, 0.17, 0.15, 0.024).end();
	}

	/** A chain from one point to another, sagging: two crossed bands of links, each piece as long as it is wide in the picture. */
	private static void chained(Kit k, double ax, double ay, double az, double bx, double by, double bz, double sag, double w) {
		double l = Math.sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay) + (bz - az) * (bz - az)) * (1 + sag * 0.3);
		int n = Math.max(1, (int) Math.round(l / (w * 4)));
		k.mat(CommonTiles.CHAIN).both(true);

		for (int i = 0; i < n; i++) {
			double t0 = (double) i / n;
			double t1 = (i + 1.0) / n;
			double x0 = ax + (bx - ax) * t0;
			double x1 = ax + (bx - ax) * t1;
			double y0 = ay + (by - ay) * t0 - sag * 4 * t0 * (1 - t0);
			double y1 = ay + (by - ay) * t1 - sag * 4 * t1 * (1 - t1);
			double z0 = az + (bz - az) * t0;
			double z1 = az + (bz - az) * t1;
			double len = Math.max(0.01, Math.hypot(x1 - x0, y1 - y0));
			double nx = -(y1 - y0) / len * w * 0.5;
			double ny = (x1 - x0) / len * w * 0.5;
			k.quad(Kit.p(x0 - nx, y0 - ny, z0), Kit.p(x1 - nx, y1 - ny, z1), Kit.p(x1 + nx, y1 + ny, z1), Kit.p(x0 + nx, y0 + ny, z0), 0, 0, 0.25, 1);
			k.quad(Kit.p(x0, y0, z0 - w * 0.5), Kit.p(x1, y1, z1 - w * 0.5), Kit.p(x1, y1, z1 + w * 0.5), Kit.p(x0, y0, z0 + w * 0.5), 0.25, 0, 0.5, 1);
		}

		k.both(false);
	}

	/** A garland between two points on the gate, sagging. */
	private static void flowers(Kit k, double ax, double ay, double bx, double by, boolean fresh, int seed) {
		k.mat(CommonTiles.ROPE, 0xFFC8B890).rope(ax, ay, 0.07, bx, by, 0.07, 0.22, 0.012, 5);
		k.mat(OldquayTiles.FLOWERS_OLD, seed % 2 == 0 ? 0xFFFFFFFF : 0xFFE0D4C8).both(true).surface(5, 1, (a, b) -> {
			double sag = 0.22 * 4 * a * (1 - a);
			return Kit.p(ax + (bx - ax) * a, ay + (by - ay) * a - sag + 0.26 - 0.52 * b, 0.09 + 0.03 * Math.sin(a * 9 + seed));
		}, null, 0, 0, 1, 1).both(false);
	}

	/** Both leaves swung inwards (to -z), the chain on the ground. */
	private static void gateOpen(Kit k) {
		leaf(k.at(-2.47, 0, 0, 84));
		k.end();
		leaf(k.at(2.47, 0, 0, 180 - 78));
		k.end();
		hinges(k);
		HarbourModels.links(k, -0.6, 0, 0.2, 0.5, 0.035, 0.45, 0.3, 14);
		k.mat(OldquayTiles.FLOWERS_OLD).both(true).onTop(-1.6, 0.1, -0.6, 0.7, 0.03, 0, 0, 1, 1).both(false);
	}

	/** What people laid down before the gate over the years: candles burnt out, a toy boat, a jar of dry flowers, one small shoe. */
	private static void gifts(Kit k) {
		for (int i = 0; i < 9; i++) {
			double x = -1.9 + i * 0.44 + k.r(i, -0.12, 0.12);
			double z = k.r(i + 10, -0.12, 0.22);
			HomeThings.candle(k, x, 0, z, k.r(i + 20, 0.03, 0.045), k.r(i + 30, 0.04, 0.17), false);
		}

		HomeThings.toyBoat(k.at(-0.9, 0.0, 0.3, 25), 0.9, 1);
		k.end();
		k.mat(HarbourTiles.GLASS_PORT, 0xFFD8ECE4).latheAt(0.35, 0, 0.25, 9, 0.06, 0, 0.065, 0.12, 0.045, 0.15, 0.05, 0.17);
		k.cross(OldquayTiles.DEAD_STALKS, 0xFFFFFFFF, 0.35, 0.08, 0.25, 0.34, 0.4, 2, 20);
		k.cross(OldquayTiles.FLOWERS_NEW, 0xFFE8DCD0, 1.2, 0.0, 0.28, 0.4, 0.36, 2, 50);
		shoe(k.at(1.75, 0, 0.3, 160), 0xFF8A5A44, 0.75);
		k.end();
		k.mat(CommonTiles.SALT_CRUST).onTop(-2.0, -0.35, -0.6, 0.5, 0.012, 0, 0, 1, 1).onTop(0.4, -0.3, 1.8, 0.5, 0.012, 1, 0, 0, 1);
	}

	/** A child's shoe or boot, its toe to +z. */
	private static void shoe(Kit k, int colour, double high) {
		k.mat(CommonTiles.LEATHER, colour).ball(0, 0.045, 0.05, 0.04, 0.045, 0.075, 8, 4, 0, 90).lathe(8, 0.045, 0.0, 0.042, 0.05, 0.036, 0.09 * high + 0.03, 0.044, 0.18 * high);
		k.mat(CommonTiles.LEATHER, 0xFF3A302A).box(-0.045, 0, -0.045, 0.045, 0.014, 0.12);
	}

	/** Barriers that held back a crowd: 0 standing, 1 fallen on its face, 2 fallen and broken, 3 leaning on its side. */
	private static void barrier(Kit k) {
		switch (k.kind(4)) {
			case 0 -> barrierOne(k, false);
			case 1 -> {
				barrierOne(k.at(0, 0.05, -0.45, k.r(1, -20, 20), 86, 0), false);
				k.end();
			}
			case 2 -> {
				barrierOne(k.at(0.05, 0.06, 0.45, k.r(1, -25, 25), -87, 0), true);
				k.end();
				k.at(-0.5, 0.03, 0.4, 35).mat(OldquayTiles.BARRIER_PAINT).box(-0.4, 0, -0.1, 0.35, 0.03, 0.1).end();
			}
			default -> {
				barrierOne(k.at(0, 0.45, 0, k.r(1, 0, 360), 0, 64), false);
				k.end();
			}
		}
	}

	private static void barrierOne(Kit k, boolean broken) {
		k.mat(CommonTiles.PAINT, 0xFFB0B4AC);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * 0.85, 0, -0.26, s * 0.85, 1.05, 0, 0.05, 0.05).beam(s * 0.85, 0, 0.26, s * 0.85, 1.05, 0, 0.05, 0.05);
		}

		k.mat(OldquayTiles.BARRIER_PAINT).box(-1.0, 0.82, -0.02, broken ? 0.25 : 1.0, 1.04, 0.03).box(-1.0, 0.42, -0.02, 1.0, 0.6, 0.03);
		// (The lower board hangs on two irons across the legs.)
		k.mat(CommonTiles.IRON).box(-0.87, 0.5, -0.17, -0.83, 0.53, 0.17).box(0.83, 0.5, -0.17, 0.87, 0.53, 0.17);
		k.mat(CommonTiles.LAMP_DEAD).latheAt(-0.85, 1.05, 0, 8, 0.07, 0, 0.075, 0.09, 0.04, 0.14, 0, 0.145);
	}

	/** One small suitcase, upright; a paper tag, a woollen rabbit's ears... a scarf caught in its lid. */
	private static void suitcase(Kit k) {
		k.mat(OldquayTiles.SUITCASE).onSouth(-0.24, 0.0, 0.24, 0.33, 0.09, 0, 0, 1, 1).onNorth(-0.24, 0.0, 0.24, 0.33, -0.09, 0, 0, 1, 1);
		k.mat(CommonTiles.LEATHER, 0xFFA07048).box(-0.24, 0, -0.09, 0.24, 0.33, 0.09, Kit.UP | Kit.EAST | Kit.WEST | Kit.DOWN);
		k.mat(CommonTiles.LEATHER, 0xFF5A3C2C).bow(-0.07, 0.33, 0, 0.07, 0.33, 0, 0, 0.06, 0, 0.013, 6, 5);
		k.mat(CommonTiles.STEEL, BRASS).box(-0.15, 0.27, 0.088, -0.11, 0.31, 0.1).box(0.11, 0.27, 0.088, 0.15, 0.31, 0.1);
		k.mat(CommonTiles.ROPE).bar(0.07, 0.34, 0.01, 0.15, 0.2, 0.1, 0.004, 0.004, 3);
		k.at(0.16, 0.15, 0.105, 0, 0, -14).mat(OldquayTiles.PAPER_BOAT).both(true).onSouth(-0.045, -0.03, 0.045, 0.05, 0, 0, 0, 0.6, 0.4).both(false).end();
		k.mat(HomeTiles.KNIT, 0xFF6F8296).both(true).surface(2, 5, (a, b) -> Kit.p(-0.2 + 0.11 * a, 0.335 - 0.3 * b, 0.095 + 0.03 * Math.sin(b * 6) * b + 0.005)).both(false);
		k.mat(CommonTiles.SALT_CRUST).onTop(-0.24, -0.09, 0.24, 0.09, 0.334, 0, 0, 1, 0.5).onTop(-0.45, -0.3, 0.45, 0.35, 0.008, 0, 0, 1, 1);
	}

	/** The iron lamp of the evacuation berth, taller and plainer than the town's: a post, two rings for ropes, a lantern as a buoy carries it. */
	private static void berthLamp(Kit k, boolean lit) {
		k.mat(CommonTiles.IRON, 0xFFD0D8D4).lathe(10, 0.34, 0, 0.34, 0.08, 0.2, 0.16, 0.16, 0.5, 0.2, 0.54, 0.2, 0.6, 0.11, 0.7).staves(10, 0.105, 0.68, 0.08, 2.5, 0.14, 2.56, 0.14, 2.64, 0.07, 2.7);
		k.mat(CommonTiles.RUST).lathe(10, 0.345, 0, 0.343, 0.05).hoop(0, 1.2, 0, 0.115, 0.02, 10, 5, 1);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.IRON).at(s * 0.15, 1.12, 0, 0, 0, s * 12).hoop(0, 0, 0, 0.09, 0.017, 10, 5, 2).end();
		}

		k.at(0, 2.68, 0);
		CommonLamps.lantern(k, 8, 0.27, 0.66, lit, 0xFFFFFFFF);
		k.mat(CommonTiles.IRON).hoop(0, 0.33, 0, 0.285, 0.018, 16, 4, 1);

		if (lit) {
			k.mat(CommonTiles.LAMP_WARM, 0xFFFFF0C8).bright().ball(0, 0.32, 0, 0.09, 0.15, 0.09, 8, 5, -90, 90).lit().mat(CommonTiles.IRON).bar(0, 0.0, 0, 0, 0.2, 0, 0.03, 0.03, 6);
		}

		k.end();
		// A strip of cloth somebody tied to the ring, long ago, and the number of the berth.
		k.mat(HomeTiles.LINEN, 0xFFB8A898).both(true).surface(1, 5, (a, b) -> Kit.p(0.16 + 0.05 * a + 0.05 * Math.sin(b * 5), 1.05 - 0.5 * b, 0.03 * Math.sin(b * 7) + 0.02)).both(false);
		k.at(0, 1.75, 0.09).mat(CommonTiles.STEEL, 0xFFE0D8C4).box(-0.15, -0.15, 0, 0.15, 0.15, 0.012).mat(CommonTiles.STENCIL, 0xFF4A5860).onSouth(-0.11, -0.12, 0.11, 0.12, 0.015, 0.5, 0, 1, 0.5).end();
	}

	/** The list at the berth on a stand: rows of names, ticks, the last two without; one pencil on a string. */
	private static void board(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).beam(-0.62, 0, -0.03, -0.62, 1.95, -0.03, 0.08, 0.07).beam(0.62, 0, -0.03, 0.62, 1.95, -0.03, 0.08, 0.07).box(-0.72, 0.75, -0.02, 0.72, 1.85, 0.02);
		k.beam(-0.62, 0.5, -0.05, -0.62, 0, -0.42, 0.05, 0.05).beam(0.62, 0.5, -0.05, 0.62, 0, -0.42, 0.05, 0.05);
		k.box(-0.78, 1.86, -0.12, 0.78, 1.9, 0.14);
		k.mat(OldquayTiles.BOARDING_LIST).onSouth(-0.42, 0.8, 0.42, 1.78, 0.026, 0, 0, 1, 1);
		k.mat(CommonTiles.IRON).bolts(-0.38, 1.75, 0.027, 0.38, 1.75, 0.027, 2, 0.02);
		k.mat(CommonTiles.ROPE).rope(0.5, 1.7, 0.03, 0.55, 1.2, 0.04, 0.02, 0.005, 3).mat(CommonTiles.PAINT, Kit.RED).bar(0.55, 1.2, 0.04, 0.54, 1.06, 0.05, 0.009, 0.007, 5);
		k.mat(CommonTiles.SALT_CRUST).onTop(-0.78, -0.12, 0.78, 0.14, 1.905, 0, 0, 1, 0.4);
	}

	/** Four blocks of a crane's arm along x, its foot's middle at the origin; it lies as it fell (variant & 1: bent). */
	private static void boom(Kit k) {
		boolean bent = (k.v & 1) == 1;
		int paint = k.pick(0, Kit.OCHRE, Kit.OCHRE, Kit.RED);
		double r = 0.4;
		boolean steep = (k.v & 4) != 0;

		// (Steep: 50 degrees down towards +x, its middle at the origin.)
		if (steep) {
			k.at(0, 0, 0, 0, 0, -50);
		} else {
			k.at(0, r, 0);
		}

		k.mat(CommonTiles.PAINT, paint);

		for (int i = 0; i < 4; i++) {
			double y = i < 2 ? -r : r;
			double z = i % 2 == 0 ? -r : r;

			if (bent) {
				k.beam(-2, y, z, 0.2, y * 0.8 + 0.12, z * 0.8, 0.1, 0.1).beam(0.2, y * 0.8 + 0.12, z * 0.8, 2, y - 0.18, z + 0.3, 0.1, 0.1);
			} else {
				k.beam(-2, y, z, 2, y, z, 0.1, 0.1);
			}
		}

		k.mat(CommonTiles.RUST);

		for (int i = 0; i < 4; i++) {
			double a = -2 + i;
			double b = -1 + i;
			double sag = bent && i > 1 ? 0.1 : 0;

			for (int s = -1; s <= 1; s += 2) {
				if (k.r(i * 4 + s) < 0.12) {
					continue;
				}

				boolean up = (i + (s > 0 ? 1 : 0)) % 2 == 0;
				k.beam(a, up ? -r : r - sag, s * r, b, up ? r - sag : -r, s * r, 0.05, 0.05);
				k.beam(a, s * r - sag, up ? -r : r, b, s * r - sag, up ? r : -r, 0.05, 0.05);
			}
		}

		k.end();

		if (!steep) {
			k.mat(CommonTiles.SALT_CRUST).onTop(-1.6, -0.6, 0.2, 0.7, 0.01, 0, 0, 1, 1);
		}
	}

	/** A swing between two posts: 0 one rope torn, its board hanging; 1 whole. */
	private static void swing(Kit k) {
		boolean whole = (k.v & 1) == 1;
		k.mat(CommonTiles.WOOD_GREY);

		for (int s = -1; s <= 1; s += 2) {
			k.bar(s * 1.25, 0, -0.55, s * 1.2, 2.45, 0, 0.07, 0.06, 7).bar(s * 1.25, 0, 0.55, s * 1.2, 2.45, 0, 0.07, 0.06, 7).bar(s * 1.23, 0.9, -0.34, s * 1.23, 0.9, 0.34, 0.035, 0.035, 6);
		}

		k.bar(-1.45, 2.42, 0, 1.45, 2.42, 0, 0.075, 0.07, 7);
		k.mat(CommonTiles.ROPE).hoop(-0.32, 2.42, 0, 0.09, 0.022, 8, 4, 0).hoop(0.32, 2.42, 0, 0.09, 0.022, 8, 4, 0);

		if (whole) {
			k.bar(-0.32, 2.34, 0, -0.3, 0.5, 0.08, 0.02, 0.02, 5).bar(0.32, 2.34, 0, 0.3, 0.5, 0.08, 0.02, 0.02, 5);
			k.mat(CommonTiles.BOARD_BROWN).bev(-0.38, 0.46, -0.05, 0.38, 0.51, 0.21, 0.01, Kit.ALL);
		} else {
			k.bar(-0.32, 2.34, 0, -0.18, 0.78, 0.05, 0.02, 0.02, 5).tube(0.02, 5, false, 0.32, 2.34, 0, 0.34, 1.9, 0.02, 0.3, 1.62, 0.05);
			k.at(-0.12, 0.42, 0.05, 20, 0, -68).mat(CommonTiles.BOARD_GREY).bev(-0.38, -0.025, -0.13, 0.38, 0.025, 0.13, 0.01, Kit.ALL).end();
			k.mat(CommonTiles.ROPE).soft(0.018, 4, 0.02, 0.1, 0.1, 0.2, 0.03, 0.2, 0.45, 0.02, 0.12, 0.6, 0.02, 0.3);
			k.mat(CommonTiles.SALT_CRUST).onTop(-0.7, -0.6, 0.7, 0.7, 0.012, 0, 0, 1, 1);
		}
	}

	// --- The Quay House -----------------------------------------------------------------------------------

	/** The door frame with the children's heights: two broad boards, 29 notches (see HeightMarks), the wood beside them free for the names; a lintel with a carved wave. */
	private static void frame(Kit k) {
		double z = HeightMarks.FACE;

		for (int s = -1; s <= 1; s += 2) {
			double x0 = s < 0 ? -HeightMarks.OUTER : HeightMarks.INNER;
			double x1 = s < 0 ? -HeightMarks.INNER : HeightMarks.OUTER;
			// The board; its face laid in three pieces, so that the wood is not stretched.
			k.mat(OldquayTiles.FRAME_BOARD).box(x0, 0.0, -0.5, x1, 2.12, z, Kit.EAST | Kit.WEST | Kit.UP);

			for (int i = 0; i < 3; i++) {
				k.onSouth(x0, i * 0.7067, x1, (i + 1) * 0.7067, z, i % 2 == 0 ? 0 : 1, 0, i % 2 == 0 ? 1 : 0, 1);
			}

			// A bead along both edges, a foot, worn bare where shoulders brushed by.
			k.mat(CommonTiles.WOOD_PAINTED, 0xFFB8C8BC).bar(s * (HeightMarks.INNER + 0.012), 0.24, z + 0.006, s * (HeightMarks.INNER + 0.012), 2.1, z + 0.006, 0.018, 0.018, 5);
			k.bar(s * (HeightMarks.OUTER - 0.005), 0.0, z + 0.006, s * (HeightMarks.OUTER - 0.005), 2.12, z + 0.006, 0.022, 0.022, 5);
			k.bev(x0 - 0.01, 0, -0.5, x1 + 0.01, 0.22, z + 0.03, 0.01, Kit.ALL);
			k.mat(CommonTiles.BOARD_BROWN).box(s < 0 ? -HeightMarks.INNER : 0.5, 0, -0.5, s < 0 ? -0.5 : HeightMarks.INNER, 2.1, z + 0.002, Kit.SOUTH | Kit.EAST | Kit.WEST);
		}

		k.mat(CommonTiles.WOOD_PAINTED, 0xFFC8D4C8).bev(-1.32, 2.1, -0.5, 1.32, 2.38, z + 0.03, 0.012, Kit.ALL).bev(-1.38, 2.38, -0.5, 1.38, 2.45, z + 0.09, 0.012, Kit.ALL);
		k.mat(HarbourTiles.CARVED, 0xFFE4DCC4).onSouth(-1.24, 2.15, 0, 2.34, z + 0.033, 0, 0.1, 1, 0.9).onSouth(0, 2.15, 1.24, 2.34, z + 0.033, 0, 0.1, 1, 0.9);

		// The notches: cut with a knife, dark inside, the lower lip bright; a small tick crosses each.
		for (int i = 0; i < HeightMarks.COUNT; i++) {
			HeightMarks.Notch n = HeightMarks.get(i);
			double y = n.y();
			double from = n.side() < 0 ? -HeightMarks.INNER - 0.03 - HeightMarks.NOTCH : HeightMarks.INNER + 0.03;
			double tilt = (k.other(i).r(3) - 0.5) * 0.012;
			double f = z + 0.0015;
			k.mat(CommonTiles.PAINT, 0xFF3E2C20).quad(Kit.p(from, y + 0.006 - tilt, f), Kit.p(from, y - 0.004 - tilt, f), Kit.p(from + HeightMarks.NOTCH, y - 0.004 + tilt, f), Kit.p(from + HeightMarks.NOTCH, y + 0.006 + tilt, f), 0, 0, 0.2, 0.05);
			k.mat(CommonTiles.PAINT, 0xFFF4E8CC).quad(Kit.p(from, y - 0.004 - tilt, f + 0.001), Kit.p(from, y - 0.0085 - tilt, f), Kit.p(from + HeightMarks.NOTCH, y - 0.0085 + tilt, f), Kit.p(from + HeightMarks.NOTCH, y - 0.004 + tilt, f + 0.001), 0, 0, 0.2, 0.05);
			double t = from + HeightMarks.NOTCH * (0.3 + 0.4 * k.other(i).r(4));
			k.mat(CommonTiles.PAINT, 0xFF54402E).quad(Kit.p(t - 0.004, y + 0.018, f + 0.001), Kit.p(t - 0.004, y - 0.016, f + 0.001), Kit.p(t + 0.002, y - 0.016, f + 0.001), Kit.p(t + 0.002, y + 0.018, f + 0.001), 0, 0, 0.05, 0.2);
		}

		// Between two boards, high up, a dried star of the beach hangs on a nail.
		k.mat(CommonTiles.IRON).bar(0, 2.3, z + 0.03, 0, 2.31, z + 0.1, 0.008, 0.008, 4);
		k.at(0, 2.24, z + 0.075, 0, 0, 14).mat(CommonTiles.SHELL, 0xFFE0A878);

		for (int i = 0; i < 5; i++) {
			double a = Math.PI * 2 * i / 5;
			k.bar(0, 0, 0, Math.cos(a) * 0.085, Math.sin(a) * 0.085, 0, 0.024, 0.006, 5);
		}

		k.end();
	}

	/** A board with coat hooks at a child's height, 2.6 wide, a painted picture over each: ten (variant & 1: nine). A few small coats, a cap, a satchel stayed (variant & 8: all are there). Variant >> 1 & 3: which. */
	private static void hooks(Kit k) {
		int n = (k.v & 1) == 1 ? 9 : 10;
		int which = k.v >> 1 & 3;
		// As it was: something hangs on every hook.
		boolean full = (k.v & 8) != 0;
		k.mat(CommonTiles.WOOD_PAINTED, 0xFF9DB8AC).bev(-1.3, 1.16, -0.5, 1.3, 1.44, -0.465, 0.01, Kit.ALL);
		k.mat(CommonTiles.BOARD_BROWN).box(-1.32, 1.62, -0.5, 1.32, 1.65, -0.27);

		for (int s = -1; s <= 1; s++) {
			k.beam(s * 1.15, 1.45, -0.49, s * 1.15, 1.62, -0.31, 0.025, 0.025);
		}

		for (int i = 0; i < n; i++) {
			double x = -1.17 + i * 0.26 + (n == 9 ? 0.13 : 0);
			int sign = (i + which * 10) % 16;
			k.mat(OldquayTiles.HOOK_SIGNS).onSouth(x - 0.065, 1.29, x + 0.065, 1.42, -0.462, (sign % 4) * 0.25, (sign / 4) * 0.25, (sign % 4 + 1) * 0.25, (sign / 4 + 1) * 0.25);
			k.mat(CommonTiles.IRON).tube(0.009, 4, false, x, 1.25, -0.465, x, 1.2, -0.43, x, 1.19, -0.4, x, 1.23, -0.375);
			float r = full ? k.r(i + 200) < 0.62F ? 0.1F : 0.2F + 0.19F * k.r(i + 220) : k.r(i + 200);

			if (r < 0.2F) {
				smallCoat(k, x, which * 10 + i);
			} else if (r < 0.27F) {
				// A satchel.
				k.mat(CommonTiles.LEATHER, 0xFFA87848).bev(x - 0.1, 0.78, -0.47, x + 0.1, 0.96, -0.38, 0.018).both(true).surface(1, 5, (a, b) -> Kit.p(x + (b - 0.5) * 0.16, 0.95 + 0.27 * Math.sin(Math.PI * b), -0.42 + 0.02 * a)).both(false);
			} else if (r < 0.34F) {
				// A scarf.
				k.mat(HomeTiles.KNIT, k.pick(i + 7, Kit.CLOTHS)).both(true).surface(2, 6, (a, b) -> Kit.p(x - 0.035 + 0.07 * a + 0.02 * Math.sin(b * 7), 1.21 - (b < 0.4 ? (0.4 - b) * 0.9 : (b - 0.4) * 0.95), (b < 0.4 ? -0.44 : -0.39) + 0.01 * a)).both(false);
			} else if (r < 0.39F) {
				k.mat(HomeTiles.KNIT, k.pick(i + 9, Kit.CLOTHS)).ball(x, 1.17, -0.4, 0.075, 0.07, 0.06, 9, 4, -20, 90).ball(x, 1.245, -0.4, 0.022, 6, 4);
			}
		}

		k.mat(HomeTiles.WICKER).bev(-0.9, 1.65, -0.48, -0.55, 1.8, -0.29, 0.02);
		k.mat(HomeTiles.KNIT, 0xFFB9654A).ball(0.4, 1.66, -0.38, 0.11, 0.1, 0.1, 9, 4, 0, 90);
	}

	/** A coat for somebody one metre tall. */
	private static void smallCoat(Kit k, double x, int v) {
		Kit o = k.other(v * 13 + 5);
		boolean oil = o.r(1) < 0.5;
		int c = oil ? o.pick(2, 0xFFE0B048, 0xFF7C9A94, 0xFFB06848) : o.pick(2, Kit.CLOTHS);
		int tile = oil ? CommonTiles.CANVAS : HomeTiles.KNIT;
		double l = o.r(3, 0.5, 0.62);
		k.mat(tile, c).both(true).surface(6, 4, (a, b) -> {
			double w = 0.035 + 0.13 * Math.pow(b, 0.45);
			return Kit.p(x + (a - 0.5) * 2 * w, 1.22 - l * b, -0.39 + 0.035 * Math.sin(a * Math.PI) - (Math.abs(a - 0.5) > 0.4 ? 0.06 : 0) + 0.012 * Math.sin(a * 16));
		}).both(false);
		k.mat(tile, Kit.shade(c, 0.86));

		for (int s = -1; s <= 1; s += 2) {
			k.bar(x + s * 0.08, 1.1, -0.4, x + s * 0.13, 0.8, -0.37, 0.032, 0.028, 6);
		}

		k.mat(CommonTiles.STEEL, BRASS);

		for (int i = 0; i < 3; i++) {
			k.box(x + 0.008, 1.02 - i * 0.12, -0.352, x + 0.026, 1.04 - i * 0.12, -0.345);
		}
	}

	/** Boots and shoes in a row under the hooks, 2.4 long: pairs of all sizes, gaps between them (variant & 8: none). */
	private static void boots(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).box(-1.25, 0.0, -0.49, 1.25, 0.05, -0.2);

		for (int i = 0; i < 9; i++) {
			// (Variant & 8: all of them are there.)
			if ((k.v & 8) == 0 && k.r(i) < 0.45) {
				continue;
			}

			double x = -1.1 + i * 0.275;
			int c = k.pick(i + 20, 0xFFC8A040, 0xFF8A5A44, 0xFF5C7078, 0xFF9C4C3C, 0xFF4C4440);
			double high = k.r(i + 40, 0.6, 1.35);
			shoe(k.at(x - 0.055, 0.05, -0.36, k.r(i + 60, -14, 10)).size(k.r(i + 70, 0.85, 1.15)), c, high);
			k.end();

			if (k.r(i + 80) < 0.18) {
				// (One of them fell over.)
				shoe(k.at(x + 0.08, 0.09, -0.3, 70, 0, 80), c, high);
			} else {
				shoe(k.at(x + 0.06, 0.05, -0.35, k.r(i + 50, -8, 16)).size(k.r(i + 70, 0.85, 1.15)), c, high);
			}

			k.end();
		}
	}

	/** The kitchen's huge range, 3.2 wide: brick and sea tiles, two fire doors, three rings, a copper boiler with a tap, a hood to the ceiling (2.95). */
	private static void stove(Kit k, boolean lit) {
		k.mat(CommonTiles.ROCK, 0xFFB8A898).box(-1.6, 0, -0.5, 1.6, 0.14, 0.4);
		k.mat(HomeTiles.TILES_BLUE).box(-1.6, 0.14, -0.5, 1.6, 0.86, 0.38);
		k.mat(CommonTiles.STEEL, 0xFF80868A).bev(-1.66, 0.86, -0.5, 1.66, 0.93, 0.45, 0.015, Kit.ALL);

		for (int i = 0; i < 2; i++) {
			double x = -0.95 + i * 1.0;
			k.mat(CommonTiles.IRON).bev(x - 0.33, 0.24, 0.36, x + 0.33, 0.78, 0.42, 0.012, Kit.ALL);
			k.mat(HomeTiles.STOVE_FRONT).onSouth(x - 0.3, 0.27, x + 0.3, 0.75, 0.424, 0, 0, 1, 1);

			if (lit) {
				k.mat(HomeTiles.FIRE_WINDOW).bright().onSouth(x - 0.19, 0.42, x + 0.19, 0.64, 0.43, 0, 0, 1, 1).lit();
			} else {
				k.mat(HomeTiles.FIRE_WINDOW, 0xFF382E2A).onSouth(x - 0.19, 0.42, x + 0.19, 0.64, 0.43, 0, 0, 1, 1);
			}

			k.mat(CommonTiles.STEEL, BRASS).bar(x + 0.24, 0.5, 0.44, x + 0.24, 0.62, 0.44, 0.014, 0.014, 5);
		}

		// An open wood hole with split driftwood.
		k.mat(CommonTiles.PAINT, 0xFF241E1A).onSouth(0.5, 0.2, 1.45, 0.76, 0.384, 0, 0, 0.5, 0.5);
		k.mat(CommonTiles.WOOD_END);

		for (int i = 0; i < 7; i++) {
			double x = 0.6 + (i % 4) * 0.21 + (i / 4) * 0.1;
			double y = 0.27 + (i / 4) * 0.17;
			k.at(x, y, 0.3, 0, 90, 0).mat(CommonTiles.WOOD_GREY).lathe(7, 0.085, -0.2, 0.085, 0.1).mat(CommonTiles.WOOD_END).disc(0, 0.1, 0, 0.085, 8, true).end();
		}

		// Rings, pots for thirty.
		k.mat(CommonTiles.IRON);

		for (int i = 0; i < 3; i++) {
			k.latheAt(-1.15 + i * 0.62, 0.932, 0.0, 16, 0.23, 0, 0.22, 0.01, 0.07, 0.01, 0.07, 0);
		}

		k.at(-1.15, 0.945, 0.0, 30);
		HomeKitchen.pot(k, 0.24, 0.32, CommonTiles.IRON, 0xFFFFFFFF);
		k.mat(lit ? HomeTiles.SOUP : CommonTiles.RUST).disc(0, lit ? 0.26 : 0.06, 0, 0.225, 14, true).mat(CommonTiles.BOARD_BROWN).bar(-0.03, 0.1, 0, 0.14, 0.58, -0.09, 0.012, 0.016, 5).end();
		k.at(-0.53, 0.945, 0.03, 200);
		HomeKitchen.kettle(k, 2);
		k.end();
		k.at(0.09, 0.945, -0.04, 60);
		HomeKitchen.pot(k, 0.19, 0.2, HomeTiles.ENAMEL, 0xFF7CA0A0);
		k.end();
		// The boiler: copper, a tap, a dipper.
		k.mat(HomeTiles.COPPER).latheAt(1.12, 0.93, -0.08, 16, 0.32, 0, 0.34, 0.06, 0.34, 0.62, 0.3, 0.7, 0.12, 0.76, 0.05, 0.78, 0.05, 0.83, 0, 0.84);
		k.mat(CommonTiles.STEEL, BRASS).tube(0.022, 5, false, 1.12, 1.05, 0.25, 1.12, 1.05, 0.36, 1.12, 0.98, 0.39).bar(1.06, 1.1, 0.33, 1.18, 1.1, 0.33, 0.014, 0.014, 5).hoop(1.12, 1.3, -0.08, 0.342, 0.012, 18, 4, 1);
		// The hood, held by iron, things on its shelf; a line with cloths.
		k.mat(HomeTiles.TILES_BLUE).box(-1.6, 0.93, -0.5, 1.6, 1.75, -0.44, Kit.SOUTH);
		k.mat(HomeTiles.ENAMEL, 0xFFD8D0BC).scale(1).quad(Kit.p(-1.62, 2.95, -0.3), Kit.p(-1.62, 2.0, 0.34), Kit.p(1.62, 2.0, 0.34), Kit.p(1.62, 2.95, -0.3), 0, 0, 1, 1);
		k.quad(Kit.p(-1.62, 2.95, -0.5), Kit.p(-1.62, 2.0, -0.5), Kit.p(-1.62, 2.0, 0.34), Kit.p(-1.62, 2.95, -0.3), 0, 0, 1, 1).quad(Kit.p(1.62, 2.95, -0.3), Kit.p(1.62, 2.0, 0.34), Kit.p(1.62, 2.0, -0.5), Kit.p(1.62, 2.95, -0.5), 0, 0, 1, 1);
		k.mat(HarbourTiles.SOOTY).quad(Kit.p(-1.6, 2.0, 0.33), Kit.p(-1.6, 2.6, -0.49), Kit.p(1.6, 2.6, -0.49), Kit.p(1.6, 2.0, 0.33), 0, 0, 1, 1);
		k.mat(CommonTiles.BOARD_BROWN).bev(-1.72, 1.9, -0.5, 1.72, 2.0, 0.42, 0.012, Kit.ALL);

		for (int i = 0; i < 6; i++) {
			HomeKitchen.cup(k, -1.45 + i * 0.22, 2.0, 0.36, i * 3 + k.v, true);
		}

		HomeModels.jar(k, 0.35, 2.0, 0.35, 0.05, 0.13, 2);
		HomeModels.jar(k, 0.5, 2.0, 0.35, 0.05, 0.16, 5);
		HomeKitchen.plateStack(k, 1.0, 2.0, 0.33, 7);
		k.mat(CommonTiles.STEEL).bar(-1.4, 1.84, 0.36, 1.4, 1.84, 0.36, 0.012, 0.012, 5).bar(-1.38, 1.84, 0.36, -1.38, 1.91, 0.36, 0.01, 0.01, 4).bar(1.38, 1.84, 0.36, 1.38, 1.91, 0.36, 0.01, 0.01, 4).bar(0, 1.84, 0.36, 0, 1.91, 0.36, 0.01, 0.01, 4);

		for (int i = 0; i < 5; i++) {
			double x = -1.2 + i * 0.3;
			k.mat(CommonTiles.STEEL).bar(x, 1.84, 0.36, x, 1.5, 0.36, 0.007, 0.007, 4).ball(x, 1.45, 0.37, 0.05, 0.055, 0.025, 7, 4, -90, 90);
		}

		k.mat(HomeTiles.FABRIC_CHECK, 0xFFB0686A).both(true).surface(2, 4, (a, b) -> Kit.p(0.75 + 0.3 * a, 1.85 - 0.5 * b, 0.37 + 0.012 * Math.sin(a * 8 + b * 3))).both(false);

		if (!lit) {
			k.mat(CommonTiles.SALT_CRUST).onTop(-0.9, -0.4, 0.8, 0.42, 0.936, 0, 0, 1, 1);
		}
	}

	/** An open music box, 0.36 wide: a drum with pins, a comb, three gears of which one lies beside it, in the lid a painted sea and a tiny boat. */
	private static void musicBox(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN, 0xFFB88868).bev(-0.18, 0, -0.12, 0.18, 0.1, 0.12, 0.008, Kit.ALL & ~Kit.UP);
		k.mat(HomeTiles.CUSHION, 0xFF4C6076).onTop(-0.17, -0.11, 0.17, 0.11, 0.06, 0, 0, 1, 1);
		k.mat(CommonTiles.BOARD_BROWN, 0xFFB88868).box(-0.18, 0.06, -0.12, -0.165, 0.1, 0.12).box(0.165, 0.06, -0.12, 0.18, 0.1, 0.12).box(-0.18, 0.06, 0.107, 0.18, 0.1, 0.12);
		k.at(-0.02, 0.085, -0.02, 0, 0, 90).mat(CommonTiles.STEEL, BRASS).lathe(14, 0, -0.1, 0.033, -0.1, 0.033, 0.1, 0, 0.1).end();
		k.mat(CommonTiles.STEEL);

		for (int i = 0; i < 26; i++) {
			double a = i * 2.4;
			double x = -0.11 + i * 0.0075;
			k.box(x, 0.085 + Math.sin(a) * 0.034 - 0.002, -0.02 + Math.cos(a) * 0.034 - 0.002, x + 0.003, 0.085 + Math.sin(a) * 0.034 + 0.003, -0.02 + Math.cos(a) * 0.034 + 0.003);
		}

		for (int i = 0; i < 12; i++) {
			k.box(-0.115 + i * 0.0165, 0.082, 0.018, -0.102 + i * 0.0165, 0.086, 0.07 - i * 0.002);
		}

		k.box(-0.12, 0.07, 0.06, 0.085, 0.09, 0.085);

		for (int i = 0; i < 2; i++) {
			k.at(0.105 + i * 0.022, 0.088, -0.02 + i * 0.05, 90, 90, 0).mat(OldquayTiles.CLOCKWORK).both(true).disc(0, 0, 0, 0.032 - i * 0.008, 12, true).both(false).end();
		}

		// The third wheel fell out.
		k.at(0.26, 0.012, 0.09).mat(OldquayTiles.CLOCKWORK).disc(0, 0, 0, 0.038, 14, true).mat(CommonTiles.STEEL, BRASS).lathe(14, 0.036, -0.012, 0.036, 0.0).end();
		// The key at its side; the lid with the picture.
		k.mat(CommonTiles.STEEL, BRASS).bar(0.18, 0.05, 0.02, 0.22, 0.05, 0.02, 0.006, 0.006, 5).at(0.235, 0.05, 0.02).hoop(0, 0, 0, 0.018, 0.005, 8, 4, 2).end();
		k.at(0, 0.1, -0.12, 0, -16, 0).mat(CommonTiles.BOARD_BROWN, 0xFFB88868).box(-0.18, 0, -0.02, 0.18, 0.23, 0).mat(HomeTiles.PICTURES_A).quarter(0, -0.155, 0.02, 0.155, 0.21, 0.003).end();
		k.mat(CommonTiles.PAINT, Kit.RED).at(0.02, 0.12, -0.02).box(-0.018, 0, -0.007, 0.018, 0.01, 0.007).mat(HomeTiles.LINEN).both(true).quad(Kit.p(0, 0.045, 0), Kit.p(-0.016, 0.012, 0), Kit.p(0.012, 0.012, 0), Kit.p(0, 0.045, 0), 0, 0, 0.2, 0.2).both(false).end();
	}

	/** Children's drawings pinned over each other, 3 wide and 1.7 high (y: lower edge); every number another wall. */
	private static void drawings(Kit k) {
		int[] tiles = {OldquayTiles.KIDS_A, OldquayTiles.KIDS_B, OldquayTiles.KIDS_C, HomeTiles.DRAWINGS};

		for (int i = 0; i < 17; i++) {
			int row = i / 6;
			double x = -1.22 + (i % 6) * 0.49 + k.r(i, -0.07, 0.07) + (row % 2) * 0.06;
			double y = 0.28 + row * 0.54 + k.r(i + 20, -0.07, 0.07);
			double w = k.r(i + 40, 0.17, 0.25);
			int pick = (int) (k.r(i + 60) * 16);
			k.at(x, y, -0.492 + i * 0.0011, 0, 0, k.r(i + 80, -9, 9));
			k.mat(tiles[pick / 4], k.pick(i + 100, 0xFFFFFFFF, 0xFFF0E4D0, 0xFFE4DCCC)).quarter(pick % 4, -w, -w, w, w, 0);

			if (k.r(i + 120) < 0.12) {
				// The lower corner has come away.
				k.mat(CommonTiles.PAINT, 0xFFB8AC98).quad(Kit.p(w - 0.12, -w, 0.002), Kit.p(w - 0.05, -w + 0.02, 0.05), Kit.p(w, -w + 0.1, 0.002), Kit.p(w - 0.12, -w, 0.002), 0, 0, 0.2, 0.2);
			}

			k.mat(CommonTiles.PAINT, k.pick(i + 140, Kit.PAINTS)).box(-0.012, w - 0.045, 0, 0.012, w - 0.02, 0.012).end();
		}
	}

	/** The great drawing all of them made: a row of children, one tall woman; 3 wide, 1.2 high. */
	private static void drawingLong(Kit k) {
		k.mat(OldquayTiles.KIDS_LONG).surface(6, 2, (a, b) -> Kit.p(-1.5 + 3 * a, 1.2 - 1.2 * b, -0.485 + 0.012 * Math.sin(a * 17) * b), null, 0, 0, 1, 1);
		k.mat(CommonTiles.BOARD_BROWN).box(-1.54, 1.18, -0.5, 1.54, 1.22, -0.47).box(-1.54, -0.02, -0.5, 1.54, 0.02, -0.475);
	}

	/** Behind the blanket under the stairs: cushions, a shut book, a map of the house, a tin with treasures, a candle end. */
	private static void hideout(Kit k) {
		HomeModels.cushionAt(k, -0.5, 0.02, -0.1, 12, 0, HomeTiles.QUILT, 0xFFFFFFFF);
		HomeModels.cushionAt(k, 0.05, 0.02, -0.2, -20, 0, HomeTiles.KNIT, 0xFFB9654A);
		HomeModels.cushionAt(k, 0.55, 0.02, -0.05, 35, 0, HomeTiles.FABRIC_WAVE, 0xFF7FA39B);
		k.mat(HomeTiles.QUILT).surface(5, 4, (a, b) -> Kit.p(-0.85 + 1.7 * a, 0.02 + 0.04 * Math.abs(Math.sin(a * 9 + b * 5)), 0.0 + 0.45 * b - 0.05 * Math.sin(a * 6)));
		k.mat(HomeTiles.MAP_BIG).at(-0.35, 0.075, 0.25, 14).onTop(-0.2, -0.15, 0.2, 0.15, 0, 0, 0, 1, 1).end();
		HomeModels.book(k, 0.2, 0.07, 0.22, 0.16, 0.035, 0.22, 24, 0xFF4C6076);
		k.mat(CommonTiles.STEEL, 0xFFB25440).box(0.5, 0.07, 0.18, 0.72, 0.14, 0.34);
		CommonWild.shell(k.at(0.6, 0.15, 0.25), 0, 0, 0, 0.05);
		k.end();
		k.mat(HarbourTiles.GLASS_PORT, 0xFFA8E0D0).ball(0.55, 0.16, 0.3, 0.02, 7, 5).ball(0.67, 0.16, 0.22, 0.018, 7, 5);
		HomeThings.candle(k, -0.75, 0.05, 0.2, 0.03, 0.05, false);
		HomeThings.doll(k.at(-0.55, 0.12, -0.15, 20), 4);
		k.end();
	}

	/** A blanket hung over a string as a door for small people, 1.7 wide, 1.5 high; one corner is thrown back. */
	private static void blanket(Kit k) {
		k.mat(CommonTiles.ROPE).rope(-1.0, 1.56, 0, 1.0, 1.56, 0, 0.05, 0.012, 6);
		k.mat(HomeTiles.QUILT, 0xFFE8D8C8).both(true).surface(9, 6, (a, b) -> {
			double lift = Math.max(0, a - 0.62) * b;
			return Kit.p(-0.9 + 1.7 * a - lift * 0.8, 1.54 - 0.05 * 4 * a * (1 - a) - 1.45 * b + lift * 1.6, 0.05 * Math.sin(a * 19) * (0.3 + b * 0.7) + lift * 0.4);
		}).both(false);
	}

	/** A blanket over somebody who lies on their back, their head to -z (1: over a child); the middle of the bed is where it is put. */
	private static void cover(Kit k) {
		boolean child = (k.v & 1) == 1;
		double from = child ? -0.28 : -0.36;
		double to = child ? 0.62 : 1.02;
		int tone = child ? 0xFFE0B878 : k.pick(1, 0xFF8FA6A0, 0xFFB08A78, 0xFF9A98B0);
		k.mat(HomeTiles.QUILT, tone).both(true).surface(12, 12, (a, b) -> {
			double x = a * 2.0 - 1.0;
			// (Over the chest, the hips, the knees, the feet.)
			double high = 0.27 - 0.07 * Math.sin(b * Math.PI) + 0.012 * Math.sin(b * 17.0 + a * 5.0);
			double y = Math.max(0.012, high * (1.0 - Math.pow(Math.abs(x), 2.6)));
			return Kit.p(x * (0.43 + 0.01 * Math.sin(b * 11.0)), y, from + (to - from) * b + 0.015 * Math.sin(a * 13.0));
		});
		// The hem, turned over below the chin.
		k.mat(CommonTiles.PAINT, 0xFFEDE6D6).surface(12, 2, (a, b) -> {
			double x = a * 2.0 - 1.0;
			double y = Math.max(0.02, 0.285 * (1.0 - Math.pow(Math.abs(x), 2.6)));
			return Kit.p(x * 0.44, y, from - 0.01 + 0.13 * b);
		}).both(false);
	}

	/** A schoolroom's slate on the wall, 1.7 x 1.2 (y: lower edge), a tune on it, chalk on its ledge. */
	private static void slate(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN).box(-0.85, 0, -0.5, 0.85, 1.2, -0.47, Kit.ALL).mat(OldquayTiles.SLATE_SONG).onSouth(-0.79, 0.06, 0.79, 1.14, -0.466, 0, 0, 1, 1);
		k.mat(CommonTiles.BOARD_BROWN).box(-0.85, 0, -0.48, 0.85, 0.05, -0.38).mat(CommonTiles.PAINT, Kit.SALT).bar(-0.4, 0.06, -0.43, -0.33, 0.06, -0.42, 0.009, 0.009, 5).bar(0.1, 0.06, -0.42, 0.15, 0.06, -0.44, 0.009, 0.009, 5);
		k.mat(HomeTiles.KNIT, 0xFF8A9890).bev(0.5, 0.05, -0.47, 0.66, 0.1, -0.39, 0.012);
	}

	/** A desk for two with its bench (the pupils look to -z). */
	private static void schoolDesk(Kit k) {
		int c = k.pick(1, 0xFFFFFFFF, 0xFFE0C8A8, 0xFFD0D8D0);
		k.mat(CommonTiles.BOARD_BROWN, c);

		for (int s = -1; s <= 1; s += 2) {
			k.box(s * 0.44 - 0.025, 0, -0.28, s * 0.44 + 0.025, 0.62, 0.06).beam(s * 0.44, 0.06, -0.25, s * 0.44, 0.06, 0.52, 0.05, 0.05).box(s * 0.4 - 0.025, 0, 0.32, s * 0.4 + 0.025, 0.36, 0.52);
		}

		k.at(0, 0.62, -0.12, 0, 7, 0).bev(-0.5, 0, -0.22, 0.5, 0.035, 0.22, 0.01, Kit.ALL);

		switch (k.kind(4)) {
			case 0 -> k.mat(OldquayTiles.SLATE_SONG).box(-0.3, 0.035, -0.1, -0.05, 0.045, 0.1).mat(CommonTiles.PAINT, Kit.SALT).bar(0.02, 0.045, 0, 0.08, 0.045, 0.03, 0.007, 0.007, 5);
			case 1 -> HomeModels.book(k, 0.2, 0.035, 0, 0.15, 0.03, 0.2, 10, 0xFFB25440);
			case 2 -> k.mat(OldquayTiles.KIDS_C).onTop(-0.35, -0.14, -0.05, 0.14, 0.038, 0, 0.5, 0.5, 1).mat(CommonTiles.PAINT, Kit.RED).bar(0, 0.045, 0.05, 0.09, 0.045, 0.02, 0.006, 0.006, 5).mat(CommonTiles.PAINT, Kit.NAVY).bar(0.02, 0.045, -0.08, 0.1, 0.045, -0.06, 0.006, 0.006, 5);
			default -> k.mat(CommonTiles.PAINT, 0xFF2C3440).latheAt(0.4, 0.035, -0.14, 8, 0.025, 0, 0.028, 0.035, 0.015, 0.045);
		}

		k.end();
		k.mat(CommonTiles.BOARD_BROWN, c).bev(-0.48, 0.36, 0.3, 0.48, 0.4, 0.55, 0.01, Kit.ALL);
	}

	/** A long stone basin at a child's height, 2.8 wide: five taps, mugs with brushes, a step before it. */
	private static void wash(Kit k) {
		k.mat(CommonTiles.ROCK, 0xFFD8DCD8).box(-1.4, 0.5, -0.5, 1.4, 0.56, 0.0).box(-1.4, 0.56, -0.5, 1.4, 0.72, -0.42).box(-1.4, 0.56, -0.08, 1.4, 0.72, 0.0).box(-1.4, 0.56, -0.42, -1.32, 0.72, -0.08).box(1.32, 0.56, -0.42, 1.4, 0.72, -0.08);

		for (int s = -1; s <= 1; s++) {
			k.box(s * 1.2 - 0.09, 0, -0.45, s * 1.2 + 0.09, 0.5, -0.08);
		}

		k.mat(CommonTiles.PIPE, 0xFFC8B088).bar(-1.35, 1.0, -0.46, 1.35, 1.0, -0.46, 0.028, 0.028, 6);
		k.mat(CommonTiles.STEEL, BRASS);

		for (int i = 0; i < 5; i++) {
			double x = -1.1 + i * 0.55;
			k.tube(0.018, 5, false, x, 1.0, -0.45, x, 1.02, -0.33, x, 0.93, -0.28).bar(x - 0.045, 1.05, -0.4, x + 0.045, 1.05, -0.4, 0.01, 0.01, 4).bar(x, 1.0, -0.4, x, 1.05, -0.4, 0.008, 0.008, 4);
		}

		k.mat(CommonTiles.RUST).onTop(-0.62, -0.4, -0.48, -0.1, 0.563, 0, 0, 0.3, 1).onTop(0.5, -0.4, 0.62, -0.1, 0.563, 0, 0, 0.3, 1);
		// The shelf with everybody's mug.
		k.mat(CommonTiles.BOARD_GREY).box(-1.35, 1.24, -0.5, 1.35, 1.27, -0.36);

		for (int i = 0; i < 14; i++) {
			if (k.r(i) < 0.2) {
				continue;
			}

			double x = -1.26 + i * 0.194;
			HomeKitchen.cup(k, x, 1.27, -0.43, i * 5 + k.v, true);
			k.mat(CommonTiles.PAINT, k.pick(i + 30, Kit.PAINTS)).bar(x, 1.29, -0.43, x + 0.03, 1.42, -0.42, 0.006, 0.006, 4);
		}

		k.mat(CommonTiles.BOARD_GREY).box(-1.3, 0, 0.1, 1.3, 0.16, 0.38);
	}

	/** Small towels on pegs, 2 wide, a painted sign over each. */
	private static void towels(Kit k) {
		k.mat(CommonTiles.BOARD_GREY).box(-1.0, 1.2, -0.5, 1.0, 1.3, -0.475);

		for (int i = 0; i < 8; i++) {
			double x = -0.87 + i * 0.25;
			int sign = (i + k.v) % 16;
			k.mat(OldquayTiles.HOOK_SIGNS).onSouth(x - 0.05, 1.32, x + 0.05, 1.42, -0.49, (sign % 4) * 0.25, (sign / 4) * 0.25, (sign % 4 + 1) * 0.25, (sign / 4 + 1) * 0.25);
			k.mat(CommonTiles.BOARD_BROWN).bar(x, 1.25, -0.48, x, 1.26, -0.42, 0.01, 0.012, 5);

			if (k.r(i) < 0.3) {
				continue;
			}

			double l = k.r(i + 20, 0.35, 0.5);
			k.mat(HomeTiles.LINEN, k.pick(i + 40, 0xFFE8E0D0, 0xFFB8C8C4, 0xFFD8B8A0, 0xFFC8D0B8)).both(true).surface(3, 3, (a, b) -> Kit.p(x + (a - 0.5) * (0.05 + 0.14 * Math.min(1, b * 2)), 1.26 - l * b, -0.44 + 0.02 * Math.sin(a * 9) * b)).both(false);
		}
	}

	/** The study's desk, 1.6 wide, the writer at +z: drawers on both sides, the lowest right one with a lock (it holds). */
	private static void drawerDesk(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN, 0xFFB89070);

		for (int s = -1; s <= 1; s += 2) {
			k.box(s * 0.56 - 0.22, 0.04, -0.34, s * 0.56 + 0.22, 0.72, 0.32);

			for (int i = 0; i < 3; i++) {
				double y = 0.08 + i * 0.21;
				k.mat(HomeTiles.PANEL_WOOD).bev(s * 0.56 - 0.19, y, 0.31, s * 0.56 + 0.19, y + 0.19, 0.345, 0.008, Kit.ALL);
				k.mat(CommonTiles.STEEL, BRASS).ball(s * 0.56, y + 0.1, 0.36, 0.018, 6, 4);
				k.mat(CommonTiles.BOARD_BROWN, 0xFFB89070);
			}
		}

		// The lock and the scratches round it.
		k.mat(CommonTiles.STEEL, BRASS).box(0.66, 0.13, 0.345, 0.72, 0.22, 0.352).mat(CommonTiles.PAINT, 0xFF201810).box(0.686, 0.165, 0.352, 0.694, 0.19, 0.3535);
		k.mat(CommonTiles.BOARD_BROWN, 0xFFC09878).bev(-0.82, 0.72, -0.38, 0.82, 0.78, 0.38, 0.012, Kit.ALL);
		k.mat(CommonTiles.LEATHER, 0xFF5A7068).onTop(-0.4, -0.2, 0.4, 0.3, 0.782, 0, 0, 1, 1);
		// Reports begun, an inkwell, a dead plant, a stack of 29 thin folders with a string round it.
		k.at(-0.08, 0.784, 0.08, 6).mat(OldquayTiles.PAPER_BOAT).onTop(-0.13, -0.17, 0.13, 0.17, 0, 0, 0, 1, 1).end();
		k.mat(CommonTiles.PAINT, 0xFF2C3440).latheAt(0.28, 0.78, -0.12, 9, 0.035, 0, 0.038, 0.05, 0.02, 0.065).mat(HomeTiles.LINEN).bar(0.29, 0.83, -0.12, 0.38, 0.99, -0.16, 0.004, 0.012, 4);

		for (int i = 0; i < 15; i++) {
			k.mat(CommonTiles.PAINT, k.pick(i, 0xFFD8CDB4, 0xFFC8B090, 0xFFB8B4A0, 0xFF9DB0AC)).at(-0.58, 0.78 + i * 0.012, -0.08, k.r(i + 30, -5, 5)).box(-0.13, 0, -0.17, 0.13, 0.011, 0.17).end();
		}

		k.mat(CommonTiles.ROPE).box(-0.595, 0.78, -0.255, -0.585, 0.965, 0.095).box(-0.715, 0.78, -0.09, -0.445, 0.966, -0.08);
		CommonWild.pot(k.at(0.62, 0.78, -0.14), 0.09, 0.14, 0xFFC87850);
		k.end();
		k.cross(OldquayTiles.DEAD_STALKS, 0xFFFFFFFF, 0.62, 0.9, -0.14, 0.24, 0.3, 2, 10);
	}

	/** Light that falls slantwise through a window to +z: 1.2 wide at y 1.4 to 2.8, to the floor 2.6 blocks on. Variant & 1: 0 pale as the moon, 1 as day; >> 1: narrower. */
	private static void ray(Kit k) {
		int tint = (k.v & 1) == 0 ? 0xBFD8E8 : 0xF4E8C8;
		double w = (k.v >> 1) % 2 == 0 ? 0.55 : 0.3;
		double[] xs = {-w, -w * 0.33, w * 0.33, w};

		for (int i = 0; i < 4; i++) {
			double x = xs[i];
			k.holo(OldquayTiles.BEAM, tint, 66).both(true).quad(Kit.p(x, 2.75, -0.4), Kit.p(x, 0.3, 2.2), Kit.p(x, 0.02, 1.3), Kit.p(x, 1.35, -0.4), 0, 0, 1, 1);
		}

		k.quad(Kit.p(-w, 2.05, -0.4), Kit.p(-w, 0.03, 1.8), Kit.p(w, 0.03, 1.8), Kit.p(w, 2.05, -0.4), 0, 0, 1, 1);
		// Where it falls: the panes' picture on the boards.
		for (int i = 0; i < 4; i++) {
			double x = (i % 2 == 0 ? -1 : 1) * w * 0.5;
			double z = 1.4 + (i / 2) * 0.62;
			k.holo(CommonTiles.PAINT, tint, 80).quad(Kit.p(x - w * 0.42, 0.025, z - 0.27), Kit.p(x - w * 0.42, 0.025, z + 0.27), Kit.p(x + w * 0.42, 0.025, z + 0.27), Kit.p(x + w * 0.42, 0.025, z - 0.27), 0, 0, 0.4, 0.4);
		}

		k.both(false).lit();
	}

	/** Loose sheets on the floor, 1.6 across: lists, or (bit 0) children's drawings. */
	private static void papers(Kit k) {
		boolean drawn = (k.v & 1) == 1;

		for (int i = 0; i < 9; i++) {
			double far = 0.12 + k.r(i + 10) * 0.7;
			double a = k.r(i + 30) * Math.PI * 2;
			double u = k.r(i + 50) < 0.5 ? 0 : 0.5;
			double w = k.r(i + 70) < 0.5 ? 0 : 0.5;
			k.at(Math.cos(a) * far, 0.008 + i * 0.003 + k.ground(Math.cos(a) * far, Math.sin(a) * far), Math.sin(a) * far, k.r(i + 90) * 360, (k.r(i + 110) - 0.5) * 6, 0);
			k.mat(drawn ? OldquayTiles.KIDS_A + i % 3 : OldquayTiles.PAPER_BOAT).both(true).onTop(-0.13, -0.17, 0.13, 0.17, 0, u, w, u + 0.5, w + 0.5).both(false).end();
		}
	}

	/** Fog that has crept onto the stones: flat shreds over one another, 7 x 5 and knee high; with bit 0 it falls over an edge at +z. */
	private static void mist(Kit k) {
		boolean falls = (k.v & 1) == 1;

		for (int i = 0; i < 9; i++) {
			double a = k.r(i * 3 + 1) * Math.PI * 2;
			double x = (k.r(i * 3 + 2) - 0.5) * 3.4;
			double z = (k.r(i * 3 + 3) - 0.5) * 2.0;
			double y = 0.06 + i * 0.085;
			double w = 2.0 + k.r(i + 60) * 1.3;
			double ux = Math.cos(a) * w;
			double uz = Math.sin(a) * w * 0.7;
			double lift = (k.r(i + 80) - 0.5) * 0.24;
			k.holo(OldquayTiles.MIST, 0xC4D2DA, 100).both(true).quad(Kit.p(x - ux, y + lift, z - uz), Kit.p(x + uz, y, z - ux), Kit.p(x + ux, y - lift * 0.4, z + uz), Kit.p(x - uz, y, z + ux), 0, 0, 1, 1);
		}

		for (int i = 0; falls && i < 6; i++) {
			double x = -2.6 + i * 1.04;
			double w = 1.1 + k.r(i + 30) * 0.8;
			double low = -1.6 - k.r(i + 40) * 2.4;
			double z = 0.62 + k.r(i + 50) * 0.3;
			k.holo(OldquayTiles.MIST, 0xC4D2DA, 110).both(true).quad(Kit.p(x - w, 0.5, z - 1.1), Kit.p(x - w * 0.8, low, z + 0.4), Kit.p(x + w * 0.8, low, z + 0.4), Kit.p(x + w, 0.5, z - 1.1), 0, 0, 1, 1);
		}

		k.both(false).lit();
	}

	/** A brass telescope on three legs, looking up to +z; its eyepiece 1.45 high. */
	private static void telescope(Kit k) {
		k.mat(CommonTiles.BOARD_BROWN, 0xFFE0C8B0);

		for (int i = 0; i < 3; i++) {
			double a = Math.PI * 2 * i / 3 + 0.5;
			k.beam(0, 1.2, 0, Math.cos(a) * 0.42, 0, Math.sin(a) * 0.42, 0.045, 0.03);
			k.mat(CommonTiles.STEEL, BRASS).beam(Math.cos(a) * 0.03, 0.72, Math.sin(a) * 0.03, Math.cos(a) * 0.18, 0.68, Math.sin(a) * 0.18, 0.012, 0.03).mat(CommonTiles.BOARD_BROWN, 0xFFE0C8B0);
		}

		k.mat(CommonTiles.STEEL, BRASS).lathe(10, 0, 1.155, 0.09, 1.16, 0.09, 1.24, 0.04, 1.27, 0.04, 1.4);
		k.at(0, 1.42, 0, 0, 90 - 24, 0);
		k.mat(CommonTiles.STEEL, BRASS).lathe(14, 0, -0.52, 0.032, -0.52, 0.032, -0.42, 0.045, -0.4, 0.045, -0.1, 0.06, -0.08, 0.06, 0.3, 0.078, 0.32, 0.078, 0.66, 0.088, 0.68, 0.088, 0.74, 0.07, 0.74, 0.07, 0.7);
		k.mat(CommonTiles.LEATHER, 0xFF6A4030).lathe(14, 0.0465, -0.36, 0.0465, -0.14);
		k.mat(HarbourTiles.GLASS_PORT).disc(0, 0.7, 0, 0.07, 12, true).end();
	}
}
