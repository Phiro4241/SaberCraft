package com.phiro.sabercraft.planet.area.dusk;

import static com.phiro.sabercraft.planet.area.dusk.Plans.DECK;
import static com.phiro.sabercraft.planet.area.dusk.Plans.GROUND;
import static com.phiro.sabercraft.planet.area.dusk.Plans.LOW;
import static com.phiro.sabercraft.planet.area.dusk.Plans.TOP;
import static com.phiro.sabercraft.planet.area.dusk.Plans.UPPER;
import static com.phiro.sabercraft.planet.area.dusk.Plans.X;
import static com.phiro.sabercraft.planet.area.dusk.Plans.Z;

import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: every place in the station that a story, a guard or a map needs (feet), and its zones. */
final class DuskMarks {
	private DuskMarks() {
	}

	static void build(Canvas c) {
		outside(c);
		ground(c);
		upper(c);
		below(c);
		guards(c);
		hidden(c);
		zones(c);
	}

	private static void land(Canvas c, String name, double x, double z, double yaw) {
		c.mark(name, x, c.ground(x, z), z, (float) yaw);
	}

	private static void ring(Canvas c, String name, double angle, double r, int y, double turn) {
		c.mark(name, Plans.x(angle, r), y, Plans.z(angle, r), Soft.yaw(angle + turn));
	}

	private static void outside(Canvas c) {
		land(c, "travel.dusk", 609.5, 27.5, -60);
		land(c, "dusk.approach", 611.5, 32.5, -60);
		land(c, "dusk.approach.2", 748.5, 40.5, 90);
		land(c, "dusk.landing", 613.5, 18.5, -90);
		c.mark("dusk.pad", 712.0, GROUND, 99.0, 0);
		c.mark("dusk.pad.edge", 702.6, GROUND, 95.0, 100);
		c.mark("dusk.gate", 668.0, GROUND, 110.4, 180);
		c.mark("dusk.gate.in", 668.0, GROUND, 104.0, 180);
		c.mark("dusk.forecourt", 660.0, GROUND, 109.6, -140);
		c.mark("dusk.vent", 645.8, GROUND, 105.2, 180);
		c.mark("dusk.vent.in", 645.9, LOW, 95.6, 180);

		int low = DuskGear.low(c);
		c.mark("dusk.cliff", 684.8, low, 128.0, 170);
		c.mark("dusk.cliff.cabin", 688.5, low + 0.97, 128.6, 180);
		c.mark("dusk.cliff.top", 685.6, GROUND, 113.4, 0);
		double[][] cliff = {{682.6, 80, 120.6, 150}, {675.0, 94, 120.4, 90}, {676.6, 108, 118.4, -90}, {680.6, 120, 116.6, 160}, {671.6, LOW, 115.4, 90}, {675.6, GROUND, 111.8, 180}};

		for (int i = 0; i < cliff.length; i++) {
			c.mark("dusk.cliff." + (i + 1), cliff[i][0], cliff[i][1], cliff[i][2], (float) cliff[i][3]);
		}

		c.mark("dusk.drain", 667.0, LOW, 115.6, 180);
		c.mark("dusk.drain.in", 668.0, LOW, 93.4, 180);

		// Four companions, four doors.
		c.mark("dusk.way.kestrel", 672.6, GROUND, 109.4, 180);
		c.mark("dusk.way.rorrak", 607.0, LOW, 50.5, -90);
		c.mark("dusk.way.tamsin", 651.4, GROUND, 97.6, -90);
		c.mark("dusk.way.tamsin.top", 657.6, UPPER, 97.9, -90);
		c.mark("dusk.way.hale", 712.4, GROUND, 38.4, 90);
	}

	private static void ground(Canvas c) {
		int y = GROUND;
		c.mark("dusk.lobby", 668.0, y, 99.0, 180);
		c.mark("dusk.lobby.desk", 659.7, y, 96.6, -90);
		// (Whoever sits somewhere: the mark is where the feet stand, the seat is half a block higher.)
		c.mark("dusk.lobby.seat", 674.3, y + 0.1, 96.4, 90);
		c.mark("dusk.lobby.stair", 676.2, y, 104.4, 180);
		double[] hall = {116.0, 160.0, 214.0, 250.0, 334.0, 28.0};

		for (int i = 0; i < 6; i++) {
			ring(c, "dusk.hall." + (i + 1), hall[i], 19.2, y, 90);
		}

		c.mark("dusk.ward", 629.6, y, 66.4, 180);
		c.mark("dusk.ward.door", 638.8, y, 66.0, 90);
		c.mark("dusk.ward.nurse", 640.4, y, 57.2, -90);

		for (int i = 0; i < DuskFit.BEDS.length; i++) {
			double[] b = DuskFit.BEDS[i];
			c.mark("dusk.ward.bed" + (i + 1) + ".bed", b[0], y + 0.62, b[1], (float) b[2]);
			c.mark("dusk.ward.bed" + (i + 1), b[0] + (b[2] < 0 ? 2.6 : -2.6), y, b[1] + (i == 9 ? -0.9 : 0.0), (float) -b[2]);
		}

		c.mark("dusk.treatment", 638.2, y, 81.0, -160);
		c.mark("dusk.treatment.seat", 639.6, y + 0.62, 77.6, 20);
		c.mark("dusk.play", 629.5, y, 43.6, 180);
		c.mark("dusk.play.window", 625.0, y, 38.8, 70);
		c.mark("dusk.corin", 629.2, y, 90.6, -40);
		c.mark("dusk.corin.bed", 631.2, y + 0.1, 92.45, -150);
		c.mark("dusk.corin.seat", 627.4, y + 0.52, 93.6, -100);
		c.mark("dusk.lab", 668.0, y, 35.6, 180);
		c.mark("dusk.lab.desk", 676.3, y, 37.6, -90);
		c.mark("dusk.lab.bench", 662.0, y, 31.8, 0);
		c.mark("dusk.lab.tanks", 668.0, y, 27.2, 180);
		c.mark("dusk.archive", 646.0, y, 29.6, 160);
		c.mark("dusk.archive.desk", 641.4, y, 29.2, 180);
		c.mark("dusk.archive.gallery", 643.0, y + 6, 30.0, 180);
		c.mark("dusk.canteen", 693.4, y, 44.0, 180);
		c.mark("dusk.canteen.seat", 690.0, y + 0.45, 38.75, 0);
		c.mark("dusk.canteen.seat.2", 697.2, y + 0.45, 37.55, 0);
		c.mark("dusk.kitchen", 704.0, y, 45.6, 0);
		c.mark("dusk.bunks", 693.0, y, 33.0, 180);
		c.mark("dusk.staff", 707.6, y, 39.4, 90);
		c.mark("dusk.staff.lockers", 704.6, y, 40.2, 0);
		c.mark("dusk.hangar", 712.0, y, 70.0, 0);
		c.mark("dusk.hangar.in", 704.4, y, 64.6, -90);
		c.mark("dusk.hangar.gate", 712.0, y, 84.0, 0);
		c.mark("dusk.hangar.bench", 715.4, y, 56.4, 180);

		// The great hall.
		c.mark("dusk.warden.door", 668.0, y, 85.4, 180);
		c.mark("dusk.warden", 668.0, y, 79.0, 180);
		c.mark("dusk.warden.out", 668.0, y, 53.4, 180);
		c.mark("dusk.warden.in", 668.0, y, 53.4, 0);
		c.mark("dusk.warden.middle", X, y, Z, 0);

		for (int i = 0; i < 4; i++) {
			ring(c, "dusk.anchor." + (i + 1), DuskHeart.ANCHORS[i], 9.7, y, 0);
		}
	}

	private static void upper(Canvas c) {
		int y = UPPER;
		double[] angles = {66.0, 112.0, 196.0, 247.0, 336.0, 18.0};

		for (int i = 0; i < 6; i++) {
			ring(c, "dusk.upper." + (i + 1), angles[i], 19.0, y, 90);
		}

		c.mark("dusk.gallery", 668.0, y, 91.2, 0);
		c.mark("dusk.gallery.window", 657.8, y, 95.0, 10);
		c.mark("dusk.lounge", 641.6, y, 66.0, 90);
		c.mark("dusk.lounge.seat", 634.9, y + 0.52, 66.0, -90);
		c.mark("dusk.antenna", 668.0, y, 32.4, 180);
		c.mark("dusk.antenna.table", 668.0, y, 37.2, 180);
		c.mark("dusk.office", 694.6, y, 39.0, 180);
		c.mark("dusk.office.seat", 694.6, y + 0.52, 32.3, 0);
		c.mark("dusk.office.guest.seat", 692.8, y + 0.42, 36.0, 160);
		c.mark("dusk.terrace", 706.0, y, 44.0, 0);
		c.mark("dusk.catwalk", 701.4, y, 65.6, -90);
		c.mark("dusk.hatch", 704.6, y, 32.6, 180);

		ring(c, "dusk.deck", 90.0, 17.6, DECK, 0);
		ring(c, "dusk.deck.2", 250.0, 17.6, DECK, 0);
		ring(c, "dusk.deck.door", 47.6, 18.4, DECK, 180);
		c.mark("dusk.observation", 673.6, TOP, 71.6, 125);
		c.mark("dusk.thorne", X - 1.9, TOP, Z + 6.9, -80);
		c.mark("dusk.seat", X + 1.9, TOP + 0.52, Z + 6.9, 80);
		c.mark("dusk.thorne.stand", 668.0, TOP, 76.4, 0);
		c.mark("dusk.core", X, TOP, Z - 7.4, 0);
		c.mark("dusk.core.before", X, TOP, Z - 5.6, 180);
		ring(c, "dusk.observation.console", 238.0, 6.9, TOP, 0);
	}

	private static void below(Canvas c) {
		int y = LOW;
		ring(c, "dusk.low.1", 74.0, 22.4, y, 90);
		ring(c, "dusk.low.2", 128.0, 22.4, y, 90);
		ring(c, "dusk.low.3", 188.0, 22.4, y, 90);
		ring(c, "dusk.reactor", 215.0, 14.6, y, 180);
		ring(c, "dusk.reactor.out", 60.0, 14.6, y, 180);
		ring(c, "dusk.reactor.door", 215.0, 22.6, y, 180);
		ring(c, "dusk.reactor.console", 0.0, 14.4, y, 0);

		for (int i = 0; i < 5; i++) {
			ring(c, "dusk.reactor.node" + (i + 1), DuskHeart.NODES[i], 14.2, y, 0);
			ring(c, "dusk.reactor.arc" + (i + 1), DuskHeart.NODES[i], 12.4, y, 90);
			ring(c, "dusk.reactor.safe" + (i + 1), DuskHeart.NODES[i] + 24.0, 14.2, y, 90);
		}

		c.mark("dusk.hale", 633.0, y, 66.4, -90);
		c.mark("dusk.hale.bed", 630.95, y, 66.5, -90);
		c.mark("dusk.hale.door", 638.2, y, 66.8, 90);
		c.mark("dusk.cell.1", 633.4, y, 62.2, -90);
		c.mark("dusk.cell.3", 633.4, y, 71.8, -90);
		c.mark("dusk.cells", 640.4, y, 66.0, 90);
		c.mark("dusk.cells.desk", 640.1, y, 61.6, -90);
		c.mark("dusk.laundry", 619.6, y, 47.4, -140);
		c.mark("dusk.pumps", 647.0, y, 88.0, 160);
		c.mark("dusk.service", 706.6, y, 92.4, 90);
		c.mark("dusk.service.door", 728.4, y, 94.4, 90);
	}

	private static void guards(Canvas c) {
		double[][] post = {
			{664.6, GROUND, 109.0, 20}, {671.4, GROUND, 103.4, 170}, {662.4, GROUND, 98.6, -60}, {675.0, GROUND, 90.8, 30}, {638.4, GROUND, 64.0, -80}, {629.6, GROUND, 82.8, 180},
			{670.4, GROUND, 30.8, 0}, {656.0, GROUND, 26.2, 90}, {698.4, GROUND, 40.0, 60}, {706.4, GROUND, 66.8, 90}, {718.0, GROUND, 81.4, 0}, {701.6, UPPER, 69.6, -90},
			{665.6, UPPER, 91.6, 0}, {672.0, UPPER, 36.4, 0}, {639.4, LOW, 70.4, 90}, {708.6, LOW, 94.8, 90}, {657.6, DECK, 80.0, 40}, {704.6, GROUND, 97.0, 60}
		};

		for (int i = 0; i < post.length; i++) {
			c.mark("dusk.post." + (i + 1), post[i][0], post[i][1], post[i][2], (float) post[i][3]);
		}

		// a: outside before the gate and to the pad. b: the round corridor. c: ward and laboratory. d: below, round the reactor's wall. e: the upper corridor. f: north of the houses.
		patrol(c, "a", new double[][] {{660.0, GROUND, 110.0}, {676.0, GROUND, 109.6}, {697.4, GROUND, 106.6}, {686.0, GROUND, 104.6}});
		patrol(c, "b", polar(new double[] {60.0, 138.0, 222.0, 318.0}, 19.2, GROUND));
		patrol(c, "c", new double[][] {{629.6, GROUND, 52.0}, {630.6, GROUND, 80.0}, {640.6, GROUND, 50.4}, {668.0, GROUND, 40.4}});
		patrol(c, "d", polar(new double[] {56.0, 100.0, 146.0, 206.0}, 22.4, LOW));
		patrol(c, "e", polar(new double[] {52.0, 140.0, 236.0, 322.0}, 19.2, UPPER));
		double[][] north = {{612.5, 40.5}, {627.5, 26.5}, {660.5, 17.5}, {697.5, 22.5}};

		for (int i = 0; i < 4; i++) {
			land(c, "dusk.patrol.f." + (i + 1), north[i][0], north[i][1], 0);
		}

		// Where one can stand behind something: lobby, ward, hall, reactor, hangar.
		double[][] cover = {{660.0, GROUND, 94.2}, {663.4, GROUND, 100.2}, {672.8, GROUND, 100.2}, {674.8, GROUND, 98.8}, {626.6, GROUND, 58.4}, {632.0, GROUND, 72.0}, {707.4, GROUND, 65.0}, {716.4, GROUND, 65.4},
				{706.4, GROUND, 78.6}, {721.0, GROUND, 78.0}};
		int n = 0;

		for (double[] at : cover) {
			c.mark("dusk.cover." + ++n, at[0], at[1], at[2], 0);
		}

		for (double angle : new double[] {82.0, 122.0, 148.0, 211.0, 261.0, 352.0}) {
			ring(c, "dusk.cover." + ++n, angle, 13.6, GROUND, 180);
		}

		double[][] idle = {{640.9, GROUND, 58.6, 90}, {696.0, GROUND, 45.0, 170}, {704.4, GROUND, 30.0, 180}, {663.0, UPPER, 32.6, 150}, {711.0, GROUND, 57.0, 180}, {659.6, GROUND, 93.4, -80}};

		for (int i = 0; i < idle.length; i++) {
			c.mark("dusk.idle." + (i + 1), idle[i][0], idle[i][1], idle[i][2], (float) idle[i][3]);
		}

		// Guns that look like lamps until somebody wakes them.
		c.mark("dusk.turret.1", 668.0, UPPER, 90.2, 0);
		ring(c, "dusk.turret.2", 292.0, 19.0, GROUND, 90);
		c.mark("dusk.turret.3", 701.4, UPPER, 61.4, -90);
		double[][] hide = {{620.4, LOW, 50.4}, {643.0, GROUND, 21.2}, {619.5, GROUND, 65.5}, {701.8, GROUND, 57.2}, {704.8, LOW, 95.0}, {657.0, UPPER, 98.6}};

		for (int i = 0; i < hide.length; i++) {
			c.mark("dusk.hide." + (i + 1), hide[i][0], hide[i][1], hide[i][2], 0);
		}
	}

	private static double[][] polar(double[] angles, double r, int y) {
		double[][] out = new double[angles.length][];

		for (int i = 0; i < angles.length; i++) {
			out[i] = new double[] {Plans.x(angles[i], r), y, Plans.z(angles[i], r)};
		}

		return out;
	}

	private static void patrol(Canvas c, String line, double[][] at) {
		for (int i = 0; i < at.length; i++) {
			double[] next = at[(i + 1) % at.length];
			float yaw = (float) Math.toDegrees(Math.atan2(-(next[0] - at[i][0]), next[2] - at[i][2]));
			c.mark("dusk.patrol." + line + "." + (i + 1), at[i][0], at[i][1], at[i][2], yaw);
		}
	}

	private static void hidden(Canvas c) {
		c.mark("find.dusk.1", 705.6, UPPER, 28.6, 160);
		c.mark("find.dusk.2", 669.4, 124, 58.0, 0);
		c.mark("find.dusk.3", 684.0, 80, 118.4, -90);
		c.mark("find.dusk.4", 620.0, GROUND, 80.6, 180);
		land(c, "find.dusk.5", 716.5, 62.5, 180);
		c.mark("find.dusk.6", 661.0, 108, 112.6, 0);
		c.mark("leap.dusk.1", 706.0, UPPER, 47.6, 0);
		c.mark("leap.dusk.2", 671.6, 108, 117.8, 90);
		c.mark("push.dusk.1", 645.0, GROUND, 105.6, 180);
		c.mark("push.dusk.2", 668.0, LOW, 114.4, 180);
	}

	private static void zones(Canvas c) {
		c.zone("area.dusk", 596, 60, 0, 768, 230, 136, false);
		int y = GROUND;
		c.zone("in.dusk.lobby", 656, y, 89, 681, 153, 106, true);
		c.zone("in.dusk.warden", 653, y, 51, 683, 154, 81, true);
		c.zone("in.dusk.ring", 647, y, 45, 689, 145, 87, true);
		c.zone("in.dusk.upper", 647, UPPER, 45, 689, 153, 87, true);
		c.zone("in.dusk.ward", 617, y, 48, 643, 147, 86, true);
		c.zone("in.dusk.play", 623, y, 33, 636, 146, 48, true);
		c.zone("in.dusk.corin", 624, y, 87, 635, 145, 98, true);
		c.zone("in.dusk.lab", 657, y, 23, 680, 146, 42, true);
		c.zone("in.dusk.archive", 635, y, 17, 652, 152, 32, true);
		c.zone("in.dusk.staff", 686, y, 27, 709, 145, 48, true);
		c.zone("in.dusk.hangar", 700, y, 54, 725, 152, 86, true);
		c.zone("in.dusk.lounge", 633, UPPER, 60, 646, 152, 73, true);
		c.zone("in.dusk.antenna", 658, UPPER, 26, 679, 153, 42, true);
		c.zone("in.dusk.office", 686, UPPER, 30, 702, 152, 47, true);
		c.zone("in.dusk.child", 702, UPPER, 26, 710, 151, 34, true);
		c.zone("in.dusk.stair.east", 682, LOW, 82, 696, 161, 96, true);
		c.zone("in.dusk.stair.west", 640, LOW, 36, 654, 154, 50, true);
		c.zone("in.dusk.observation", 656, TOP, 54, 680, 164, 78, true);
		c.zone("in.dusk.reactor", 649, 115, 47, 687, 138, 85, true);
		c.zone("in.dusk.low", 642, LOW, 53, 692, 135, 92, true);
		c.zone("in.dusk.cells", 629, LOW, 59, 643, 135, 75, true);
		c.zone("in.dusk.laundry", 611, LOW, 45, 627, 135, 57, true);
		c.zone("in.dusk.pumps", 641, LOW, 82, 653, 137, 101, true);
		c.zone("in.dusk.service", 696, LOW, 88, 714, 136, 100, true);
		c.zone("in.dusk.drain", 666, LOW, 92, 670, 134, 113, true);
	}
}
