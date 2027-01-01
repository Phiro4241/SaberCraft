package com.phiro.sabercraft.planet.area.dusk;

import static com.phiro.sabercraft.planet.area.dusk.Plans.GROUND;
import static com.phiro.sabercraft.planet.area.dusk.Plans.UPPER;
import static com.phiro.sabercraft.planet.area.dusk.Plans.X;
import static com.phiro.sabercraft.planet.area.dusk.Plans.Z;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.fort.Lamps;
import com.phiro.sabercraft.planet.area.fort.Works;
import net.minecraft.core.Direction;

/** Phase 34: what stands in the white rooms: the round corridors, lobby, ward, laboratory, archive, staff rooms, hangar and the upper floor. */
final class DuskFit {
	private DuskFit() {
	}

	static void build(Canvas c, Lamps lamps) {
		corridors(c, lamps);
		lobby(c, lamps);
		ward(c, lamps);
		children(c, lamps);
		laboratory(c, lamps);
		archive(c, lamps);
		staff(c, lamps);
		hangar(c, lamps);
		upstairs(c, lamps);
		towers(c, lamps);
		alarms(c, lamps);
		light(lamps);
	}

	/** What rings when they know. */
	private static void alarms(Canvas c, Lamps lamps) {
		int y = GROUND;

		for (double angle : new double[] {40.0, 112.0, 200.0, 246.0, 318.0}) {
			lamps.alarm(Plans.x(angle, 19.0), y + 4.2, Plans.z(angle, 19.0), 0);
			lamps.alarm(Plans.x(angle + 20.0, 19.0), UPPER + 4.2, Plans.z(angle + 20.0, 19.0), 0);
		}

		for (double[] at : new double[][] {{664.5, y + 5.2, 91.4, 0}, {671.5, y + 5.2, 91.4, 0}, {629.5, y + 6.2, 60.0, 0}, {629.5, y + 6.2, 75.0, 0}, {668.0, y + 5.2, 32.0, 0}, {643.5, y + 11.6, 22.5, 0}, {712.0, y + 10.4, 66.0, 0},
				{693.0, y + 4.2, 40.0, 0}, {668.0, UPPER + 4.2, 34.0, 0}}) {
			lamps.alarm(at[0], at[1], at[2], at[3]);
		}
	}

	/** The even, kind light that is in all the white rooms (the lamps one sees would not do it alone). */
	private static void light(Lamps lamps) {
		int y = GROUND;
		bright(lamps, Plans.LOBBY, y + 4, 5, 15);
		bright(lamps, Plans.LOBBY, y + 10, 6, 15);
		bright(lamps, Plans.WARD, y + 3, 4, 15);
		bright(lamps, Plans.PLAY, y + 3, 5, 15);
		bright(lamps, Plans.QUIET, y + 3, 5, 12);
		bright(lamps, Plans.LAB, y + 4, 5, 15);
		bright(lamps, Plans.ARCHIVE, y + 3, 6, 11);
		bright(lamps, Plans.ARCHIVE, y + 8, 6, 14);
		bright(lamps, Plans.STAFF, y + 3, 4, 15);
		bright(lamps, Plans.HANGAR, y + 6, 6, 15);
		bright(lamps, Plans.CONTROL, UPPER + 3, 6, 12);
		bright(lamps, Plans.LOUNGE, UPPER + 2, 5, 14);
		bright(lamps, Plans.OFFICE, UPPER + 2, 6, 13);

		for (int i = 0; i < 24; i++) {
			double angle = i * 15.0;

			for (int up : new int[] {GROUND + 3, UPPER + 3}) {
				lamps.field((int) Math.floor(Plans.x(angle, 19.0)), up, (int) Math.floor(Plans.z(angle, 19.0)), up < UPPER || i % 4 != 2 ? 15 : 11);
			}
		}
	}

	// --- Helpers -------------------------------------------------------------------------------------

	/** How far a wall is from a cell, to a side. */
	private static int far(Canvas c, int x, int y, int z, Direction to) {
		int i = 0;

		while (i < 24 && c.open(x + to.getStepX() * (i + 1), y, z + to.getStepZ() * (i + 1))) {
			i++;
		}

		return i;
	}

	/** Half as wide as a thing on a wall is. */
	private static double half(String id) {
		return switch (id) {
			case "dusk_mural" -> 1.5;
			case "dusk_waves" -> 2.0;
			case "dusk_drawers", "dusk_gowns" -> 0.95;
			case "dusk_sofa", "dusk_pod" -> 1.1;
			case "dusk_hands", "map_wall", "tool_rack" -> 0.8;
			default -> 0.4;
		};
	}

	/**
	 * Hangs (or stands) something on the wall one meets when one walks from a point to a side. These walls are bent: it looks up to three cells to the left
	 * and right for a piece that is as flat as the thing is wide.
	 */
	static void wall(Canvas c, String id, double x, double y, double z, Direction to, int variant) {
		int py = (int) Math.floor(y + 0.001);
		boolean ew = to.getStepX() != 0;
		double half = half(id);
		double best = ew ? z : x;
		int bestFar = far(c, (int) Math.floor(x), py, (int) Math.floor(z), to);
		int bestRough = 99;

		for (int i = 0; i <= 12; i++) {
			double shift = (i + 1) / 2 * 0.5 * ((i & 1) == 0 ? 1 : -1);
			double at = (ew ? z : x) + shift;
			int first = Integer.MIN_VALUE;
			int rough = 0;

			for (int cell = (int) Math.floor(at - half + 0.05); cell <= (int) Math.floor(at + half - 0.05); cell++) {
				int f = ew ? far(c, (int) Math.floor(x), py, cell, to) : far(c, cell, py, (int) Math.floor(z), to);
				int up = ew ? far(c, (int) Math.floor(x), py + 1, cell, to) : far(c, cell, py + 1, (int) Math.floor(z), to);
				first = first == Integer.MIN_VALUE ? f : first;
				rough += Math.abs(f - first) + Math.min(2, Math.abs(up - f));
			}

			if (rough < bestRough) {
				bestRough = rough;
				best = at;
				bestFar = first;
			}
		}

		double wx = ew ? Math.floor(x) + to.getStepX() * bestFar + 0.5 : best;
		double wz = ew ? best : Math.floor(z) + to.getStepZ() * bestFar + 0.5;
		c.prop(id, wx, y, wz, Building.yaw(to.getOpposite()), variant);
	}

	/** Fills a room with even light: a source every {@code step} cells at a height. */
	static void bright(Lamps lamps, Soft.Plan plan, int y, int step, int level) {
		int nx = Math.max(1, (int) Math.round(plan.hx() * 2.0 / step));
		int nz = Math.max(1, (int) Math.round(plan.hz() * 2.0 / step));

		for (int i = 0; i < nx; i++) {
			for (int k = 0; k < nz; k++) {
				int x = (int) Math.floor(plan.x() - plan.hx() + (i + 0.5) * plan.hx() * 2.0 / nx);
				int z = (int) Math.floor(plan.z() - plan.hz() + (k + 0.5) * plan.hz() * 2.0 / nz);

				if (plan.cell(x, z) < -0.6) {
					lamps.field(x, y, z, level);
				}
			}
		}
	}

	/** The same in the round corridors: at an angle, on their outer or their inner wall. */
	private static void ring(Canvas c, String id, double angle, double y, boolean outer, int variant) {
		double x = Plans.x(angle, 19.0);
		double z = Plans.z(angle, 19.0);
		Direction out = DuskCore.out((int) Math.floor(x), (int) Math.floor(z));
		wall(c, id, x, y, z, outer ? out : out.getOpposite(), variant);
	}

	/** Something in the open corridor, turned along it. */
	private static void along(Canvas c, String id, double angle, double r, double y, double turn, int variant) {
		c.prop(id, Plans.x(angle, r), y, Plans.z(angle, r), Soft.yaw(angle + turn), variant);
	}

	// --- The round corridors -------------------------------------------------------------------------

	private static void corridors(Canvas c, Lamps lamps) {
		for (int i = 0; i < 16; i++) {
			double angle = 11.25 + i * 22.5;
			lamps.hang("dusk_ceiling", 2, Plans.x(angle, 19.0), GROUND + 4.5, Plans.z(angle, 19.0), 0, 0, 1.0, 13);
			lamps.hang("dusk_ceiling", 2, Plans.x(angle, 19.0), UPPER + 4.5, Plans.z(angle, 19.0), 0, 0, 1.0, i % 3 == 1 ? 9 : 13);
		}

		// Lines that lead one: teal to the ward, yellow to the laboratory, rose to the quiet rooms, blue for the staff.
		lines(c, 0, 90, 180);
		lines(c, 1, 90, 270);
		lines(c, 2, 90, 180);
		lines(c, 3, -45, 90);

		int y = GROUND;
		ring(c, "dusk_picto", 124, y + 2.1, true, 1);
		ring(c, "dusk_picto", 150, y + 2.1, true, 1);
		ring(c, "dusk_picto", 257, y + 2.1, true, 0);
		ring(c, "dusk_picto", 78, y + 2.1, true, 3);
		ring(c, "dusk_mural", 103, y + 0.7, true, 0);
		ring(c, "dusk_mural", 167, y + 0.7, true, 3);
		ring(c, "dusk_mural", 193, y + 0.7, true, 1);
		ring(c, "dusk_hands", 133, y + 0.5, false, 0);
		ring(c, "dusk_chart", 206, y + 0.9, true, 0);

		for (double a : new double[] {26, 145, 244, 332}) {
			ring(c, "dusk_speaker", a, y + 3.4, true, 0);
		}

		for (double a : new double[] {8, 72, 188, 262, 300}) {
			ring(c, "dusk_camera", a, y + 3.9, false, 0);
		}

		for (double[] seat : new double[][] {{65, 0}, {200, 1}, {283, 2}, {330, 0}, {20, 3}}) {
			ring(c, "dusk_sofa", seat[0], y, false, (int) seat[1]);
		}

		for (double[] plant : new double[][] {{56, 1}, {74, 0}, {124, 3}, {142, 0}, {190, 1}, {209, 2}, {276, 0}, {291, 3}, {322, 1}, {338, 0}, {12, 2}, {28, 3}}) {
			along(c, "dusk_plant", plant[0], 17.8, y, 180, (int) plant[1]);
		}

		along(c, "dusk_wheelchair", 160, 20.1, y, 130, 0);
		along(c, "dusk_trolley", 238, 20.2, y, 92, 1);
		along(c, "dusk_trolley", 345, 20.2, y, 85, 2);
		along(c, "dusk_slippers", 173, 20.5, y, 180, 1);
		along(c, "dusk_crate", 306, 17.9, y, 80, 0);

		// Above: quieter; seats at the windows into the hall.
		y = UPPER;

		for (double[] seat : new double[][] {{33, 1}, {123, 2}, {213, 0}, {303, 3}}) {
			ring(c, "dusk_sofa", seat[0], y, true, (int) seat[1]);
		}

		for (double[] plant : new double[][] {{25, 0}, {41, 2}, {114, 1}, {131, 0}, {205, 3}, {221, 0}, {258, 1}, {295, 0}, {346, 1}}) {
			along(c, "dusk_plant", plant[0], 20.3, y, 180, (int) plant[1]);
		}

		along(c, "dusk_seat", 12, 18.2, y, 180, 1);
		along(c, "dusk_seat", 100, 18.2, y, 160, 2);
		along(c, "dusk_seat", 168, 18.2, y, 200, 0);
		along(c, "dusk_low_table", 163, 18.3, y, 0, 0);
		along(c, "dusk_case", 238, 20.1, y, 0, 0);
		along(c, "dusk_case", 318, 18.0, y, 0, 1);
		ring(c, "dusk_mural", 150, y + 0.8, true, 2);
		ring(c, "dusk_waves", 278, y + 1.2, false, 0);
		ring(c, "dusk_picto", 262, y + 2.2, true, 0);
		ring(c, "dusk_picto", 188, y + 2.2, true, 2);
		ring(c, "dusk_speaker", 60, y + 3.5, true, 0);
		ring(c, "dusk_speaker", 245, y + 3.5, true, 0);
		ring(c, "dusk_camera", 80, y + 3.9, false, 0);
		ring(c, "dusk_camera", 200, y + 3.9, false, 0);
		ring(c, "dusk_camera", 325, y + 3.9, false, 0);
	}

	private static void lines(Canvas c, int colour, int from, int to) {
		for (double a = from + 7.5; a < to; a += 15.0) {
			along(c, "dusk_line_arc", a, 19.0, GROUND, 0, colour);
		}
	}

	// --- Lobby ---------------------------------------------------------------------------------------

	private static void lobby(Canvas c, Lamps lamps) {
		int y = GROUND;
		c.prop("dusk_reception", 661.6, y, 95.5, -90.0F);
		c.prop("dusk_chair", 660.2, y, 95.0, -80.0F, 0);
		c.prop("dusk_tree", 657.6, y, 91.2, 20.0F, 1);
		c.prop("dusk_bush", 657.8, y, 91.6, 20.0F, 1);
		c.prop("dusk_case", 663.4, y, 101.4, 0.0F, 0);
		c.prop("dusk_case", 672.6, y, 101.4, 0.0F, 1);
		c.prop("dusk_case", 663.4, y, 91.4, 0.0F, 2);
		c.prop("dusk_case", 672.6, y, 91.4, 0.0F, 0);
		c.prop("dusk_sofa", 674.6, y, 96.4, 90.0F, 0);
		c.prop("dusk_low_table", 672.4, y, 96.4, 0.0F, 0);
		c.prop("dusk_pouf", 671.8, y, 98.2, 0.0F, 1);
		c.prop("dusk_rug", 668.0, y, 97.0, 0.0F, 2);
		c.prop("dusk_seat", 658.4, y, 101.6, -120.0F, 2);
		c.prop("dusk_seat", 660.4, y, 103.6, -160.0F, 3);
		c.prop("dusk_plant", 657.6, y, 99.6, 0.0F, 1);
		c.prop("dusk_plant", 675.6, y, 92.4, 0.0F, 3);
		c.prop("dusk_wheelchair", 675.4, y, 101.0, 60.0F);

		for (int i = 0; i < 4; i++) {
			c.prop("dusk_line", 667.4 + i % 4 * 0.3, y, 103.4, 90.0F, i);
			c.prop("dusk_line", 667.4 + i % 4 * 0.3, y, 91.4, 90.0F, i);
		}

		wall(c, "dusk_picto", 664.4, y + 2.4, 92.0, Direction.NORTH, 1);
		wall(c, "dusk_picto", 672.4, y + 2.4, 92.0, Direction.NORTH, 3);
		wall(c, "dusk_speaker", 658.0, y + 3.4, 95.5, Direction.WEST, 0);
		wall(c, "dusk_mural", 658.0, y + 0.8, 97.0, Direction.WEST, 1);
		wall(c, "dusk_camera", 664.0, y + 5.2, 92.0, Direction.NORTH, 0);
		wall(c, "dusk_camera", 672.0, y + 5.2, 92.0, Direction.NORTH, 0);

		// Three rings of light under the roof, small ones under the gallery.
		lamps.hang("dusk_ceiling", 1, 668.0, y + 9.4, 98.0, 0, 0, 1.0, 15);
		lamps.hang("dusk_ceiling", 0, 664.0, y + 8.2, 101.0, 0, 0, 1.0, 14);
		lamps.hang("dusk_ceiling", 0, 672.2, y + 8.6, 100.6, 0, 0, 1.0, 14);

		for (double x : new double[] {661.5, 668.0, 674.5}) {
			lamps.hang("dusk_ceiling", 2, x, y + 5.5, 91.5, 0, 0, 2.0, 13);
		}

		lamps.hang("dusk_ceiling", 2, 657.8, y + 5.5, 97.0, 0, 0, 2.0, 13);

		// The gallery: glass rail, a desk that looks down, seats.
		int up = UPPER;
		rail(c);
		c.prop("dusk_sofa", 663.0, up, 90.4, 0.0F, 1);
		c.prop("dusk_plant", 660.8, up, 90.6, 0.0F, 0);
		c.prop("dusk_plant", 673.4, up, 90.4, 0.0F, 1);
		c.prop("dusk_seat", 658.0, up, 93.4, -60.0F, 1);
		c.prop("dusk_crate", 657.4, up, 96.2, 80.0F, 1);
		lamps.hang("dusk_ceiling", 2, 663.0, up + 4.0, 91.0, 0, 0, 1.0, 12);
		lamps.hang("dusk_ceiling", 2, 673.0, up + 4.0, 91.0, 0, 0, 1.0, 12);
	}

	/** The rail along the gallery's edge. */
	private static void rail(Canvas c) {
		for (int x = 656; x <= 680; x++) {
			for (int z = 87; z <= 101; z++) {
				boolean floor = !c.open(x, UPPER - 1, z);

				if (!floor || !c.open(x, UPPER, z)) {
					continue;
				}

				boolean edge = Plans.LOBBY.cell(x, z) < 0.0 && (Plans.LOBBY.cell(x + 1, z) < 0.0 && c.open(x + 1, UPPER - 1, z) || Plans.LOBBY.cell(x, z + 1) < 0.0 && c.open(x, UPPER - 1, z + 1));

				if (edge && x < 677) {
					c.set(x, UPPER, z, net.minecraft.world.level.block.Blocks.GLASS_PANE);
				}
			}
		}
	}

	// --- The ward ------------------------------------------------------------------------------------

	/** The twelve beds: x, z, the yaw of the bed (its foot), its kind. */
	static final double[][] BEDS = {
		{624.4, 51.6, -90, 0}, {624.4, 56.6, -90, 1}, {624.4, 61.6, -90, 4}, {624.4, 70.6, -90, 3}, {624.4, 75.6, -90, 0}, {624.4, 80.6, -90, 2},
		{634.6, 50.4, 90, 2}, {634.6, 57.2, 90, 0}, {634.6, 61.6, 90, 1}, {634.6, 70.4, 90, 4}, {634.6, 75.6, 90, 0}, {634.6, 78.9, 90, 3}
	};

	private static void ward(Canvas c, Lamps lamps) {
		int y = GROUND;

		for (int i = 0; i < BEDS.length; i++) {
			double[] b = BEDS[i];
			boolean west = b[2] < 0;
			double head = west ? 623.5 : 635.5;
			c.prop("dusk_bed", b[0], y, b[1], (float) b[2], (int) b[3] + 6 * i);
			// (The card of whoever lies there, over the foot of the bed.)
			c.prop("found_chart", b[0] + (west ? 1.125 : -1.125), y + 0.66, b[1], (float) b[2], 0);
			c.prop("dusk_halo", head, y + 1.75, b[1], (float) b[2], i % 3);

			if (i % 3 != 2) {
				c.prop("dusk_monitor", west ? 623.7 : 635.3, y, b[1] + 1.05, (float) b[2] + (west ? 20 : -20));
			}

			if (i == 0 || i == 2 || i == 3 || i == 4 || i == 6 || i == 9) {
				c.prop("dusk_curtain", b[0] + (west ? 0.2 : -0.2), y, b[1] + (i == 9 ? 2.0 : 2.3), 0.0F, i % 2 + 2 * (i % 5));
			}
		}

		c.prop("dusk_slippers", 626.4, y, 56.6, -90.0F, 0);
		c.prop("dusk_slippers", 632.8, y, 70.4, 90.0F, 0);
		c.prop("dusk_slippers", 626.4, y, 75.6, -90.0F, 1);
		c.prop("dusk_wheelchair", 631.6, y, 54.2, 200.0F);
		c.prop("dusk_trolley", 629.4, y, 59.4, 90.0F, 0);
		c.prop("dusk_trolley", 629.0, y, 77.8, 80.0F, 1);
		c.prop("dusk_case", 629.5, y, 73.2, 0.0F, 1);
		c.prop("dusk_case", 629.5, y, 63.0, 0.0F, 2);
		c.prop("dusk_chair", 626.4, y, 71.8, 130.0F, 1);
		c.prop("dusk_plant", 631.8, y, 83.4, 0.0F, 0);
		c.prop("dusk_plant", 632.8, y, 49.2, 0.0F, 1);
		wall(c, "dusk_chart", 632.5, y + 1.0, 50.0, Direction.NORTH, 0);
		wall(c, "dusk_picto", 632.4, y + 2.2, 82.0, Direction.SOUTH, 2);
		wall(c, "dusk_speaker", 629.5, y + 4.2, 50.0, Direction.NORTH, 0);
		wall(c, "dusk_camera", 629.5, y + 4.4, 82.0, Direction.SOUTH, 0);
		wall(c, "dusk_hands", 627.0, y + 0.8, 82.0, Direction.SOUTH, 0);

		for (int i = 0; i < 6; i++) {
			lamps.hang("dusk_ceiling", i % 2 == 0 ? 1 : 0, 629.5, y + 6.4, 52.0 + i * 6.1, 0, 0, 1.0, 14);
		}

		// The garden behind the glass. Nobody goes in; it is only for looking.
		Building.light(c, 619.5, y + 4, 52.5, 12);

		for (int i = 0; i < 6; i++) {
			double z = 53.0 + i * 5.2;
			c.prop(i % 2 == 0 ? "dusk_tree" : "dusk_bush", 619.6 + (i % 3) * 0.4, y, z, i * 70, i);
			c.prop("dusk_bush", 620.8 - (i % 2), y, z + 2.3, i * 40, i + 1);
			c.prop(i % 3 == 0 ? "tuft" : "dusk_bush", 619.0, y, z + 1.2, i * 25, i + 2);
			Building.light(c, 619.5, y + 4, z + 2.0, 13);
		}

		c.prop("bench_stone", 620.2, y, 67.0, -90.0F, 0);

		// The entrance, the day room, the treatment room.
		lamps.hang("dusk_ceiling", 0, 640.0, y + 5.9, 65.8, 0, 0, 1.0, 14);
		c.prop("dusk_plant", 637.7, y, 69.6, 0.0F, 3);
		c.prop("dusk_pouf", 641.4, y, 69.6, 0.0F, 2);
		c.prop("dusk_gowns", 638.2, y, 62.5, 0.0F, 0);
		lamps.hang("dusk_ceiling", 0, 640.0, y + 5.4, 55.0, 0, 0, 1.0, 13);
		wall(c, "medicine_cabinet", 640.0, y, 52.0, Direction.NORTH, 0);
		c.prop("dusk_reading", 641.9, y, 56.0, 90.0F);
		c.prop("dusk_chair", 640.6, y, 56.2, -80.0F, 1);
		c.prop("dusk_sofa", 638.1, y, 58.0, -90.0F, 3);
		c.prop("dusk_low_table", 639.8, y, 58.6, 0.0F, 1);
		wall(c, "dusk_chart", 640.0, y + 1.1, 53.2, Direction.EAST, 0);
		wall(c, "clock_wall", 640.0, y + 2.6, 58.6, Direction.EAST, 0);
		c.prop("dusk_trolley", 638.0, y, 51.6, 80.0F, 2);
		c.prop("coat_rack", 641.9, y, 60.2, 0.0F, 1);

		c.prop("dusk_treatment", 639.6, y, 77.6, 20.0F);
		lamps.hang("dusk_ceiling", 0, 639.8, y + 5.4, 78.6, 0, 0, 1.0, 14);
		wall(c, "dusk_waves", 640.0, y + 0.9, 80.4, Direction.EAST, 0);
		wall(c, "dusk_mural", 640.0, y + 0.9, 74.0, Direction.EAST, 0);
		c.prop("dusk_trolley", 641.4, y, 77.0, 70.0F, 1);
		c.prop("dusk_monitor", 638.0, y, 76.0, 40.0F);
		c.prop("dusk_seat", 638.2, y, 74.0, -30.0F, 1);
		c.prop("dusk_pouf", 638.0, y, 79.2, 0.0F, 3);
		c.prop("dusk_plant", 641.6, y, 72.6, 0.0F, 0);
		wall(c, "dusk_speaker", 640.0, y + 3.6, 77.0, Direction.EAST, 0);
	}

	private static void children(Canvas c, Lamps lamps) {
		int y = GROUND;
		// The children's room: four murals, toys by size, a table with a drawing.
		lamps.hang("dusk_ceiling", 1, 629.5, y + 5.2, 40.0, 0, 0, 1.0, 14);
		wall(c, "dusk_mural", 629.5, y + 0.6, 40.0, Direction.NORTH, 1);
		wall(c, "dusk_mural", 629.5, y + 0.6, 40.0, Direction.EAST, 0);
		wall(c, "dusk_hands", 629.5, y + 0.8, 42.6, Direction.WEST, 0);
		c.prop("dusk_toys", 632.3, y, 36.2, 45.0F);
		c.prop("dusk_rug", 629.6, y, 40.2, 0.0F, 0);
		c.prop("dusk_kids_table", 629.6, y, 40.2, 0.0F);
		c.prop("dusk_rocker", 626.2, y, 37.4, 50.0F);
		c.prop("toy_blocks", 632.4, y, 42.6, 0.0F, 0);
		c.prop("dusk_pouf", 625.4, y, 41.6, 0.0F, 1);
		c.prop("doll", 625.4, y + 0.43, 41.6, -60.0F, 1);
		c.prop("bookcase", 634.4, y, 39.2, 90.0F, 1);
		c.prop("dusk_plant", 626.0, y, 35.6, 0.0F, 2);

		// The quiet room: one bed at the window, one chair.
		lamps.hang("dusk_ceiling", 0, 629.8, y + 4.2, 92.4, 0, 0, 1.0, 11);
		c.prop("dusk_bed", 631.6, y, 93.4, 120.0F, 1);
		c.prop("dusk_monitor", 633.0, y, 91.4, 150.0F);
		c.prop("dusk_tea_chair", 627.4, y, 93.6, -100.0F);
		c.prop("dusk_low_table", 627.4, y, 91.6, 0.0F, 2);
		c.prop("dusk_slippers", 629.6, y, 95.6, 0.0F, 0);
		c.prop("dusk_rug", 629.4, y, 92.2, 0.0F, 1);
		c.prop("dusk_plant", 632.8, y, 95.4, 0.0F, 1);
		c.prop("dusk_plant", 626.0, y, 90.2, 0.0F, 2);
		c.prop("dusk_lamp", 633.4, y, 94.9, 0.0F);
		wall(c, "drawings", 632.4, y + 1.0, 90.4, Direction.EAST, 2);
		c.prop("dusk_basket", 631.4, y, 89.4, 0.0F);
		wall(c, "dusk_chart", 629.0, y + 1.0, 91.2, Direction.WEST, 0);
		wall(c, "fort_scratch", 629.0, y + 0.9, 93.4, Direction.WEST, 3);
		wall(c, "dusk_speaker", 629.5, y + 3.0, 92.0, Direction.EAST, 0);
	}

	// --- Laboratory and archive ----------------------------------------------------------------------

	private static void laboratory(Canvas c, Lamps lamps) {
		int y = GROUND;

		for (double[] at : new double[][] {{662.0, 34.0}, {674.0, 34.0}, {668.0, 38.4}, {662.6, 39.0}, {673.6, 39.0}}) {
			lamps.hang("dusk_ceiling", at[1] > 38 && at[0] != 668.0 ? 2 : 0, at[0], y + 5.4, at[1], 0, 0, 1.0, 13);
		}

		// The benches, back to back; the desk of whoever counts here.
		c.prop("dusk_bench", 662.0, y, 33.0, 0.0F, 0);
		c.prop("dusk_bench", 662.0, y, 34.2, 180.0F, 1);
		c.prop("dusk_bench", 674.0, y, 33.0, 0.0F, 2);
		c.prop("dusk_bench", 674.0, y, 34.2, 180.0F, 3);
		c.prop("stool", 661.2, y, 35.6, 0.0F, 0);
		c.prop("stool", 674.8, y, 31.7, 0.0F, 0);
		c.prop("dusk_reading", 677.8, y, 37.4, 90.0F);
		c.prop("dusk_chair", 676.85, y, 37.6, -80.0F, 2);
		c.prop("dusk_model", 664.6, y, 38.0, 0.0F);
		c.prop("dusk_bench", 658.1, y, 37.0, -90.0F, 1);
		c.prop("dusk_case", 672.0, y, 38.8, 0.0F, 2);
		wall(c, "dusk_waves", 676.0, y + 1.0, 33.6, Direction.EAST, 0);
		wall(c, "map_wall", 660.0, y + 0.8, 32.0, Direction.WEST, 0);
		wall(c, "dusk_picto", 671.6, y + 2.3, 39.0, Direction.SOUTH, 0);
		wall(c, "clock_wall", 664.4, y + 2.8, 39.0, Direction.SOUTH, 0);
		c.prop("dusk_trolley", 667.4, y, 31.4, 10.0F, 1);
		c.prop("books_stack", 676.6, y, 40.0, 30.0F, 1);

		// Behind the glass: five pillars of water, one dry.
		int[] kinds = {0, 1, 2, 1, 3};

		for (int i = 0; i < 5; i++) {
			double x = 660.0 + i * 4.0;
			c.prop("dusk_tank", x, y, 25.4, 0.0F, kinds[i]);

			if (kinds[i] != 3) {
				Building.light(c, x + (i < 2 ? 1.0 : -1.0), y + 2, 26.8, 12);
			}
		}

		c.prop("dusk_console", 668.0, y, 24.6, 0.0F, 1);
		wall(c, "dusk_speaker", 664.0, y + 3.8, 27.0, Direction.NORTH, 0);
		c.prop("dusk_crate", 677.4, y, 27.0, 80.0F, 3);
		c.prop("canisters", 658.4, y, 27.4, 0.0F, 0);
	}

	private static void archive(Canvas c, Lamps lamps) {
		int y = GROUND;

		// Drawers up the straight pieces of the walls, two cabinets high under the gallery: the upper one stands on the lower one. Kept free: the door, and
		// three blocks before the rungs to the gallery, from the floor up.
		for (int i = 0; i < 4; i++) {
			cabinets(c, 640.5 + i * 2.0, y, 17.5, Direction.SOUTH, i);
		}

		for (int i = 0; i < 3; i++) {
			cabinets(c, 635.5, y, 22.0 + i * 2.0, Direction.EAST, i * 2 + 1);
		}

		for (int i = 0; i < 2; i++) {
			cabinets(c, 651.5, y, 21.95 + i * 2.0, Direction.WEST, i + 2);
			cabinets(c, 640.5 + i * 2.0, y, 31.5, Direction.NORTH, i + 2);
		}

		// On the gallery one row, on its floor.
		for (int i = 0; i < 4; i++) {
			wall(c, "dusk_drawers", 640.0 + i * 2.0, y + 6, 24.0, Direction.NORTH, i + 2);
		}

		for (int i = 0; i < 3; i++) {
			wall(c, "dusk_drawers", 640.0, y + 6, 22.0 + i * 2.0, Direction.WEST, i * 2 + 2);
			wall(c, "dusk_drawers", 646.0, y + 6, 22.0 + i * 2.0, Direction.EAST, i + 3);
		}

		for (int i = 0; i < 2; i++) {
			wall(c, "dusk_drawers", 640.0 + i * 2.0, y + 6, 24.0, Direction.SOUTH, i + 2);
		}

		// Two rows in the middle, back to back; one can stand between them and not be seen.
		for (int row = 0; row < 2; row++) {
			double x = 639.6 + row * 6.8;

			for (int i = 0; i < 2; i++) {
				c.prop("dusk_drawers", x + 0.5, y, 22.2 + i * 2.0, -90.0F, i + row);
				c.prop("dusk_drawers", x - 0.5, y, 22.2 + i * 2.0, 90.0F, i + row + 1);
			}
		}

		c.prop("dusk_reading", 643.0, y, 23.2, 0.0F);
		c.prop("found_ledger", 642.92, y + 0.797, 23.32, 3.0F, 0);
		c.prop("found_tapes", 647.75, y, 23.8, 90.0F, 0);
		c.prop("dusk_chair", 643.2, y, 24.4, 180.0F, 0);
		c.prop("dusk_reading", 641.6, y, 27.8, 0.0F);
		c.prop("found_letter", 642.35, y + 0.79, 28.03, 0.0F, 0);
		c.prop("dusk_chair", 641.4, y, 29.0, 180.0F, 1);
		c.prop("books_stack", 645.0, y, 21.0, 0.0F, 0);
		c.prop("dusk_rug", 643.0, y, 24.4, 0.0F, 3);
		c.prop("dusk_crate", 650.1, y, 28.3, 24.0F, 3);
		c.prop("dusk_crate", 637.2, y, 19.4, 40.0F, 1);
		lamps.hang("dusk_ceiling", 1, 643.0, y + 7.6, 24.0, 0, 0, 1.0, 15);
		Building.light(c, 643.0, y + 2, 25.5, 12);
		Works.light(c, 638, y + 2, 28, 9);
		Works.light(c, 648, y + 2, 19, 9);
		// Rungs to the gallery, and its rail.
		c.clear(648, 145, 30, 648, 145, 30);
		Building.ladder(c, 648, y, 30, Direction.NORTH, 145);

		for (int x = 634; x <= 652; x++) {
			for (int z = 16; z <= 32; z++) {
				double d = Plans.ARCHIVE.cell(x, z);

				if (d <= -1.6 && d > -2.6 && c.isAir(x, y + 6, z) && !c.isAir(x, y + 5, z)) {
					c.set(x, y + 6, z, net.minecraft.world.level.block.Blocks.IRON_BARS);
				}
			}
		}

		c.air(648, y + 6, 29);
	}

	/** Two cabinets of drawers, one on the other, their backs against the wall, their fronts to a side. */
	private static void cabinets(Canvas c, double x, double y, double z, Direction front, int variant) {
		c.prop("dusk_drawers", x, y, z, Building.yaw(front), variant);
		c.prop("dusk_drawers", x, y + 2.6, z, Building.yaw(front), variant + 1);
	}

	// --- The staff -----------------------------------------------------------------------------------

	private static void staff(Canvas c, Lamps lamps) {
		int y = GROUND;

		// The canteen.
		for (double x : new double[] {690.0, 696.0}) {
			lamps.hang("dusk_ceiling", 0, x, y + 4.4, 41.0, 0, 0, 1.0, 13);
		}

		double[][] tables = {{690.4, 39.6, 0}, {695.8, 42.4, 90}, {696.4, 38.4, 0}};

		for (int i = 0; i < tables.length; i++) {
			double[] t = tables[i];
			c.prop("dusk_canteen", t[0], y, t[1], (float) t[2], i);

			for (int k = 0; k < 4; k++) {
				double a = (k & 1) == 0 ? -0.75 : 0.75;
				double b = k < 2 ? -0.85 : 0.85;
				boolean turned = t[2] == 90;
				c.prop("dusk_chair", t[0] + (turned ? b : a), y, t[1] + (turned ? a : b), (float) (turned ? k < 2 ? -90 : 90 : k < 2 ? 0 : 180) + c.random(i, k, 3, 5) * 30.0F - 15.0F, i + k);
			}
		}

		wall(c, "notices", 690.0, y + 1.0, 38.0, Direction.NORTH, 1);
		// They try to make it nice: rugs, a wall of pictures, a long shelf with what they brought from home.
		c.prop("dusk_rug", 692.6, y, 44.6, 0.0F, 1);
		c.prop("dusk_low_table", 692.4, y, 43.8, 0.0F, 1);
		c.prop("dusk_seat", 689.2, y, 44.8, -110.0F, 1);
		c.prop("dusk_lamp", 688.0, y, 46.0, 0.0F);
		Building.light(c, 688.6, y + 2, 45.6, 11);
		wall(c, "clock_wall", 693.0, y + 2.0, 39.0, Direction.NORTH, 0);
		wall(c, "dusk_picto", 697.6, y + 2.2, 43.0, Direction.EAST, 2);
		wall(c, "bookcase", 688.0, y, 38.6, Direction.WEST, 1);
		wall(c, "awning_2", 697.4, y + 2.6, 44.6, Direction.EAST, 0);
		c.prop("dusk_plant", 698.6, y, 41.8, 0.0F, 1);
		c.prop("dusk_plant", 698.8, y, 37.8, 0.0F, 2);
		c.prop("meal", 690.4, y + 0.76, 39.4, 20.0F, 1);
		c.prop("plates", 696.2, y + 0.76, 42.6, 0.0F, 0);
		wall(c, "dusk_speaker", 697.6, y + 3.0, 39.0, Direction.NORTH, 0);
		wall(c, "picture", 696.4, y + 1.6, 39.0, Direction.NORTH, 2);
		c.prop("dusk_plant", 687.8, y, 41.0, 0.0F, 3);
		c.prop("lute", 698.4, y, 46.6, 160.0F, 0);
		c.prop("dusk_sofa", 692.4, y, 45.8, 180.0F, 2);

		// The kitchen.
		lamps.hang("dusk_ceiling", 2, 704.0, y + 4.5, 44.6, 0, 0, 1.0, 13);
		c.prop("dusk_counter", 703.4, y, 47.4, 180.0F);
		c.prop("shelf_crockery", 706.8, y + 1.2, 44.8, 90.0F, 1);
		c.prop("dusk_trolley", 706.4, y, 43.6, 90.0F, 0);
		c.prop("bread", 704.4, y + 0.95, 47.3, 0.0F, 0);

		// The bunks: seven people sleep here in shifts.
		lamps.hang("dusk_ceiling", 0, 693.0, y + 4.4, 31.5, 0, 0, 1.0, 12);
		wall(c, "dusk_pod", 690.6, y, 31.0, Direction.NORTH, 0);
		wall(c, "dusk_pod", 696.6, y, 31.0, Direction.NORTH, 1);
		wall(c, "dusk_pod", 688.6, y, 33.6, Direction.SOUTH, 3);
		wall(c, "dusk_pod", 696.6, y, 33.6, Direction.SOUTH, 2);
		c.prop("dusk_low_table", 693.6, y, 30.6, 0.0F, 0);
		c.prop("dusk_pouf", 692.4, y, 31.2, 0.0F, 0);
		c.prop("cups", 693.6, y + 0.48, 30.8, 0.0F, 0);
		c.prop("photos", 699.3, y + 1.4, 30.0, 90.0F, 1);
		c.prop("dusk_rug", 693.2, y, 31.6, 0.0F, 2);
		c.prop("dusk_pouf", 695.0, y, 31.4, 0.0F, 1);
		c.prop("dusk_slippers", 690.8, y, 32.6, 100.0F, 0);
		c.prop("dusk_slippers", 697.0, y, 30.2, 10.0F, 1);
		c.prop("accordion", 698.4, y, 32.4, -100.0F, 0);
		c.prop("dusk_lamp", 687.6, y, 32.0, 0.0F);
		c.prop("dusk_plant", 693.6, y, 28.6, 0.0F, 3);
		c.prop("dusk_basket", 699.0, y, 28.8, 0.0F);
		wall(c, "drawings", 693.6, y + 1.0, 30.0, Direction.NORTH, 0);
		c.prop("airer", 692.0, y, 33.8, 80.0F, 0);
		c.prop("radio", 687.6, y, 30.2, -60.0F, 0);

		// Washroom and changing room.
		lamps.hang("dusk_ceiling", 2, 704.6, y + 4.5, 31.6, 0, 0, 1.0, 13);
		c.prop("sink", 702.4, y, 28.8, 0.0F, 0);
		c.prop("sink", 704.4, y, 28.4, 0.0F, 0);
		c.prop("mirror", 704.4, y + 1.2, 28.4, 0.0F, 0);
		c.prop("mirror", 702.4, y + 1.2, 28.8, 0.0F, 0);
		c.prop("dusk_curtain", 706.4, y, 30.4, 90.0F, 0);
		c.prop("dusk_curtain", 706.4, y, 32.6, 90.0F, 3);
		c.prop("bench_iron", 702.0, y, 31.4, -90.0F, 0);
		c.prop("dusk_slippers", 703.2, y, 31.8, -80.0F, 1);
		c.prop("dusk_plant", 701.9, y, 34.6, 0.0F, 3);
		c.prop("dusk_basket", 707.0, y, 34.4, 0.0F);
		c.prop("screen", 703.0, y, 34.4, 180.0F, 0);
		lamps.hang("dusk_ceiling", 2, 704.6, y + 4.5, 39.0, 0, 0, 1.0, 13);
		c.prop("dusk_lockers", 702.4, y, 41.4, 180.0F, 1);
		c.prop("dusk_lockers", 704.8, y, 41.4, 180.0F, 0);
		c.prop("dusk_lockers", 707.4, y, 41.4, 180.0F, 2);
		c.prop("bench_iron", 703.4, y, 39.4, 0.0F, 0);
		c.prop("coat_rack", 701.6, y, 37.6, 0.0F, 2);
		c.prop("dusk_slippers", 707.2, y, 37.4, 0.0F, 0);
	}

	// --- The hangar ----------------------------------------------------------------------------------

	private static void hangar(Canvas c, Lamps lamps) {
		int y = GROUND;

		for (int i = 0; i < 3; i++) {
			for (int k = 0; k < 2; k++) {
				lamps.hang("dusk_ceiling", 1, 707.0 + k * 10.0, y + 9.6, 62.0 + i * 8.0, 0, 0, 2.0, 15);
			}
		}

		Building.light(c, 712.0, y + 3, 80.0, 13);
		Building.light(c, 704.0, y + 3, 66.0, 12);
		Building.light(c, 721.0, y + 3, 70.0, 12);
		c.prop("pad_ring", 712.0, y, 71.0, 0.0F, 0);
		double[][] crates = {{722.6, 58.4, 10, 1}, {722.8, 60.6, 95, 2}, {705.0, 57.0, 0, 1}, {707.0, 56.6, 12, 0}, {723.2, 77.4, 90, 1}, {713.0, 57.8, 14, 2}, {722.4, 79.4, 70, 2}, {703.6, 80.0, 20, 0},
				{706.4, 77.0, 94, 1}, {716.0, 79.8, 30, 1}, {716.4, 66.8, 5, 0}};

		for (double[] crate : crates) {
			c.prop("dusk_crate", crate[0], y, crate[1], (float) crate[2], (int) crate[3] + 4 * (int) (crate[0] % 3));
		}

		c.prop("fort_cradle", 721.6, y, 66.6, 90.0F, 1);
		// Two that never leave: one under its cloth, one in parts. The middle is free for whoever lands.
		c.prop("dusk_tarp", 720.0, y, 61.2, 20.0F, 0);
		c.prop("fort_skimmer", 706.8, y, 61.4, -30.0F, 0);
		c.prop("engine_nacelle", 721.6, y, 81.6, 80.0F, 0);
		c.prop("fuel_tank", 703.2, y, 76.2, 90.0F, 1);
		// A beam under the roof with a hook on it, and light on the pillars.
		c.fill(700, y + 9, 73, 724, y + 9, 73, OsmaraBlocks.STEEL.full());
		c.fill(700, y + 10, 73, 724, y + 10, 73, (px, py, pz) -> c.isAir(px, py, pz) && px % 6 == 0 ? OsmaraBlocks.STEEL.full() : null);
		c.prop("crane_hook", 716.5, y + 8.9, 73.5, 0.0F, 0);

		for (int z = 56; z <= 81; z += 8) {
			for (int side = 0; side < 2; side++) {
				lamps.hang("fort_tube", 0, side == 0 ? 700.5 : 724.5, y + 2.6, z + 1.0, side == 0 ? -90 : 90, 1.2, 0.0, 12);
			}
		}

		c.prop("fuel_pump", 723.4, y, 72.6, 90.0F, 0);
		c.prop("fuel_hose", 721.8, y, 73.6, 60.0F, 0);
		wall(c, "tool_rack", 712.0, y, 57.0, Direction.NORTH, 0);
		c.prop("workbench", 715.4, y, 55.0, 0.0F, 1);
		c.prop("generator", 709.4, y, 55.6, 0.0F, 0);
		c.prop("dusk_wheelchair", 708.8, y, 82.4, 30.0F);
		c.prop("dusk_wheelchair", 710.2, y, 82.9, 10.0F);
		c.prop("handcart", 704.8, y, 73.8, 20.0F, 0);
		wall(c, "dusk_picto", 716.0, y + 3.2, 57.0, Direction.NORTH, 3);
		wall(c, "dusk_camera", 712.0, y + 6.0, 57.0, Direction.NORTH, 0);
		wall(c, "dusk_speaker", 722.0, y + 4.0, 78.0, Direction.EAST, 0);
		Building.railing(c, net.minecraft.world.level.block.Blocks.IRON_BARS.defaultBlockState(), 0.0, new int[] {702, UPPER, 58}, new int[] {702, UPPER, 70});
		// The passage from the round corridor.
		lamps.hang("dusk_ceiling", 2, 695.0, y + 2.5, 66.0, 0, 0, 0.6, 12);
		lamps.hang("dusk_ceiling", 2, 695.0, UPPER + 2.5, 66.0, 0, 0, 0.6, 12);
		c.prop("dusk_console", 701.0, UPPER, 60.0, 0.0F, 2);
	}

	// --- Upstairs ------------------------------------------------------------------------------------

	private static void upstairs(Canvas c, Lamps lamps) {
		int y = UPPER;
		// The lounge with the glass in its floor.
		lamps.hang("dusk_ceiling", 0, 639.0, y + 3.2, 66.0, 0, 0, 1.0, 13);
		c.prop("dusk_sofa", 639.0, y, 62.2, 0.0F, 0);
		c.prop("dusk_sofa", 639.0, y, 69.8, 180.0F, 1);
		c.prop("dusk_tea_chair", 634.8, y, 66.0, -90.0F);
		c.prop("dusk_low_table", 636.0, y, 68.8, 0.0F, 2);
		c.prop("dusk_plant", 635.4, y, 63.2, 0.0F, 1);
		c.prop("dusk_plant", 643.0, y, 63.0, 0.0F, 0);
		c.prop("dusk_monitor", 636.6, y, 64.4, -40.0F);

		// The control room of the antennas.
		for (double[] at : new double[][] {{663.0, 32.0}, {673.0, 32.0}, {668.0, 38.0}}) {
			lamps.hang("dusk_ceiling", 2, at[0], y + 4.5, at[1], 0, 0, 1.0, 11);
		}

		c.prop("dusk_console", 668.0, y, 29.4, 0.0F, 0);
		c.prop("dusk_console", 663.0, y, 30.6, -30.0F, 1);
		c.prop("dusk_console", 673.0, y, 30.6, 30.0F, 2);
		c.prop("dusk_chair", 668.4, y, 31.0, 175.0F, 0);
		c.prop("dusk_chair", 662.4, y, 32.0, 140.0F, 0);
		Building.lamp(c, "holo_table", 668.0, y, 35.4, 0.0F, 1);
		wall(c, "dusk_waves", 662.0, y + 1.0, 35.0, Direction.WEST, 0);
		wall(c, "dusk_waves", 674.0, y + 1.0, 35.0, Direction.EAST, 0);
		c.prop("machine_tall", 660.4, y, 39.2, 180.0F, 1);
		c.prop("machine_tall", 675.6, y, 39.2, 180.0F, 2);
		c.prop("cups", 664.2, y + 0.86, 30.2, 0.0F, 0);
		c.prop("dusk_plant", 676.6, y, 30.6, 0.0F, 3);
		wall(c, "dusk_chart", 671.4, y + 1.0, 38.0, Direction.SOUTH, 0);

		// The director's room: a place to talk.
		lamps.hang("dusk_ceiling", 0, 694.0, y + 3.0, 38.0, 0, 0, 1.0, 11);
		c.prop("dusk_reading", 694.6, y, 33.6, 0.0F);
		c.prop("dusk_tea_chair", 694.6, y, 32.2, 0.0F);
		c.prop("dusk_seat", 692.8, y, 36.0, 160.0F, 2);
		c.prop("dusk_seat", 696.4, y, 36.0, -160.0F, 2);
		c.prop("dusk_case", 688.4, y, 36.0, 0.0F, 2);
		c.prop("dusk_plant", 690.4, y, 32.8, 0.0F, 3);
		wall(c, "bookcase", 694.0, y, 40.6, Direction.WEST, 0);
		// (Beside the glass case, not before it: that is no wall.)
		c.prop("picture", 686.5, y + 1.3, 37.6, Building.yaw(Direction.EAST), 0);
		c.prop("dusk_lamp", 698.6, y, 42.6, 0.0F);
		Building.light(c, 698.6, y + 2, 42.6, 11);
		wall(c, "bookcase", 694.0, y, 42.6, Direction.WEST, 1);
		wall(c, "shelf_books", 691.0, y + 1.4, 44.0, Direction.SOUTH, 0);
		wall(c, "clock_wall", 697.4, y + 2.0, 44.0, Direction.SOUTH, 0);
		c.prop("dusk_model", 690.4, y, 39.6, 30.0F, 0);
		c.prop("dusk_plant", 697.6, y, 32.6, 0.0F, 1);
		c.prop("dusk_drawers", 699.6, y, 37.4, 90.0F, 0);
		c.prop("dusk_plant", 691.4, y, 43.8, 0.0F, 2);
		c.prop("dusk_rug", 694.2, y, 38.4, 0.0F, 3);
		// A curtain on the wall behind her desk. Why there?
		c.prop("dusk_curtain", 700.4, y, 33.8, 56.0F, 6);

		// The little room behind it.
		c.prop("dusk_rug", 705.8, y, 30.2, 0.0F, 6);
		c.prop("bed_child", 707.9, y, 29.6, 90.0F, 0);
		c.prop("toy_boat", 704.2, y, 27.8, 40.0F, 0);
		c.prop("doll", 707.6, y + 0.6, 30.0, 70.0F, 0);
		c.prop("dusk_kids_table", 704.6, y, 31.8, 0.0F);
		wall(c, "drawings", 706.0, y + 0.9, 30.2, Direction.EAST, 1);
		c.prop("dusk_lamp", 703.4, y, 29.6, 0.0F);
		Building.light(c, 705.6, y + 2, 29.6, 10);

		// The roof terrace: seats nobody uses in this wind.
		c.prop("bench_iron", 704.4, y, 45.2, 180.0F, 0);
		c.prop("planter", 708.2, y, 42.0, 90.0F, 0);
		c.prop("dusk_seat", 700.0, y, 47.2, 160.0F, 3);
		DuskGear.lamp(c, 707.6, 46.4);
		c.prop("vent_roof", 705.6, y, 41.6, 0.0F, 1);

		// The observation room is furnished in DuskHeart.
	}

	private static void towers(Canvas c, Lamps lamps) {
		for (int y = 132; y <= 160; y += 4) {
			for (int i = 0; i < 2; i++) {
				lamps.field((int) Math.floor(Soft.px(689.0, y * 40.0 + i * 180.0, 4.2)), y, (int) Math.floor(Soft.pz(89.0, y * 40.0 + i * 180.0, 4.2)), 12);

				if (y < 153) {
					lamps.field((int) Math.floor(Soft.px(647.0, y * 40.0 + i * 180.0, 4.2)), y, (int) Math.floor(Soft.pz(43.0, y * 40.0 + i * 180.0, 4.2)), 12);
				}
			}
		}

		for (int y = 134; y <= 158; y += 5) {
			for (int i = 0; i < 2; i++) {
				double a = 227.6 + (y % 2 == 0 ? 90.0 : -90.0) + i * 180.0;
				light(c, lamps, 689.0, 89.0, a, y);

				if (y < 152) {
					light(c, lamps, 647.0, 43.0, a, y);
				}
			}
		}

		c.prop("dusk_plant", 686.0, GROUND, 83.6, 0.0F, 0);
		c.prop("dusk_plant", 650.6, GROUND, 48.6, 0.0F, 1);
		c.prop("dusk_plant", 686.0, UPPER, 83.6, 0.0F, 3);
		c.prop("dusk_plant", 650.6, UPPER, 48.6, 0.0F, 2);
	}

	private static void light(Canvas c, Lamps lamps, double cx, double cz, double angle, int y) {
		double x = Soft.px(cx, angle, 4.6);
		double z = Soft.pz(cz, angle, 4.6);

		if (!c.isAir((int) Math.floor(x), y, (int) Math.floor(z))) {
			return;
		}

		double dx = x - cx;
		double dz = z - cz;
		Direction out = Math.abs(dx) > Math.abs(dz) ? dx > 0 ? Direction.EAST : Direction.WEST : dz > 0 ? Direction.SOUTH : Direction.NORTH;
		int px = (int) Math.floor(x);
		int pz = (int) Math.floor(z);

		for (int i = 0; i < 6 && c.open(px + out.getStepX(), y, pz + out.getStepZ()); i++) {
			px += out.getStepX();
			pz += out.getStepZ();
		}

		lamps.hang("dusk_sconce", 0, px + 0.5, y + 0.5, pz + 0.5, Building.yaw(out.getOpposite()), 1.0, 0.0, 13);
	}
}
