package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: the small places of the old harbour basin: what lies between the town, the lighthouse, the wharf and the salt. */
final class SitesHarbour {
	private SitesHarbour() {
	}

	/** Before the ways are laid: only what changes the land for good. */
	static void build(Ground g) {
		tideClock(g);
		anchor(g);
		frontRow(g);
		greatBuoy(g);
		buoys(g);
		hermit(g);
		whale(g);
		arch(g);
		hollowStack(g);
		viaduct(g);
		landing(g);
		ferry(g);
	}

	/** Ten stones in a ring, a mast that casts the shadow, a hand of driftwood that somebody moves on. */
	private static void tideClock(Ground g) {
		double x = 402;
		double z = 173.5;
		int y = Make.pad(g, x, z, 7.6, 3.0);
		Make.cover(g, x, z, 7.0, OsmaraBlocks.SHELL_GRIT.state(), 801);
		Make.ring(g, "w_hours", x, z, 6.6, 10, 180);
		g.c.prop("mast", x, y, z, 0, 2);
		g.take(x, z, 1.0, 2);

		// The hand points to the hour of low water. It has pointed there for as long as the prints beside it are old: since this morning.
		double a = Math.toRadians(108);

		for (int i = 0; i < 4; i++) {
			double d = 1.4 + i * 1.05;
			g.c.prop("driftwood", x - Math.sin(a) * d, y, z + Math.cos(a) * d, 108 + 90, 3 + i);
		}

		g.put("w_lying", x + 2.6, z + 3.0, 0, 4);
		g.put("w_lying", x + 1.0, z + 4.2, 0, 12);
		Make.look(g, "tideclock", x + 1.8, z + 2.0, 150);
		Make.find(g, 10, x - 3.0, z - 2.6, 120);
		Make.keep(g, x, z, 7.6);
	}

	/** An anchor as high as a house. Somebody has cut a door into its crown. */
	private static void anchor(Ground g) {
		Canvas c = g.c;
		int x = 398;
		int z = 354;
		int y = Make.pad(g, x + 0.5, z + 1.5, 6.0, 5.0);
		Canvas.Paint rust = Make.patchy(811, 5.0, 0.24, OsmaraBlocks.HULL_RUST, OsmaraBlocks.BARNACLE_STONE);
		// The crown, hollow; the arms, bent up, with their flukes.
		c.fill(x - 3, y - 2, z - 3, x + 3, y + 4, z + 3, rust);
		c.fill(x - 2, y - 1, z - 2, x + 2, y - 1, z + 2, OsmaraBlocks.DRIFTWOOD.full());
		c.clear(x - 2, y, z - 2, x + 2, y + 3, z + 2);

		for (int side : new int[] {-1, 1}) {
			c.line(x + 0.5 + side * 3, y + 1.5, z + 0.5, x + 0.5 + side * 7, y + 3.0, z + 0.5, 1.5, rust);
			c.line(x + 0.5 + side * 7, y + 3.0, z + 0.5, x + 0.5 + side * 10, y + 7.0, z + 0.5, 1.2, rust);

			for (int i = 0; i < 5; i++) {
				int half = i < 2 ? 2 : i < 4 ? 1 : 0;
				c.fill(x + side * (9 + i / 3), y + 4 + i, z - half, x + side * (9 + i / 3), y + 4 + i, z + half, rust);
			}
		}

		// The shank, the stock across it, the ring.
		c.fill(x - 1, y + 5, z - 1, x + 1, y + 17, z + 1, rust);
		c.fill(x, y + 15, z - 6, x, y + 16, z + 6, Canvas.worn(812, 0.3F, OsmaraBlocks.DRIFTWOOD.full(), OsmaraBlocks.BOATWOOD.full()));
		c.fill(x - 1, y + 14, z - 6, x + 1, y + 17, z - 6, rust);
		c.fill(x - 1, y + 14, z + 6, x + 1, y + 17, z + 6, rust);

		for (int i = 0; i < 24; i++) {
			double a = i * Math.PI / 12;
			c.set((int) Math.floor(x + 0.5 + Math.cos(a) * 2.6), (int) Math.floor(y + 20.4 + Math.sin(a) * 2.6), z, OsmaraBlocks.HULL_RUST);
		}

		// The door, a window, what one needs.
		c.set(x, y, z + 3, OsmaraBlocks.DRIFTWOOD.door(Direction.NORTH, false, false));
		c.set(x, y + 1, z + 3, OsmaraBlocks.DRIFTWOOD.door(Direction.NORTH, true, false));
		c.set(x + 2, y + 2, z + 3, OsmaraBlocks.PORTHOLES);
		c.set(x - 2, y + 2, z + 3, OsmaraBlocks.PORTHOLES);
		Building.lamp(c, "stove_small", x - 1.4, y, z - 1.3, 0, 2);
		c.prop("bed_box", x + 1.9, y, z - 0.4, 90, 3);
		c.prop("table_side", x - 1.6, y, z + 1.0, 0, 1);
		c.prop("cups", x - 1.6, y + 0.62, z + 1.0, 0, 5);
		c.prop("shelf_books", x - 0.5, y + 1.4, z - 1.5, 0, 2);
		Building.lamp(c, "lantern_hung", x + 0.5, y + 3.0, z + 0.5, 0, 1);
		c.prop("rug_round", x + 0.5, y, z + 1.0, 0, 1);
		c.zone("in.wilds.anchor", x - 2, y, z - 2, x + 3, y + 4, z + 3, true);
		g.again(x - 11, z - 7, x + 11, z + 7);
		Building.lamp(c, "lamp_wall", x + 1.6, y + 1.6, z + 4.5, 0, 1);
		c.prop("look_mat", x + 0.5, y, z + 4.55, 0, 0);
		g.put("lifebuoy", x + 3.6, z + 4.4, 200, 1);
		g.put("kelp_pot", x - 1.2, z + 4.7, 0, 2);
		g.put("bench_wood", x - 3.4, z + 5.2, 0, 1);

		// Its chain runs off to where the ship was.
		for (int i = 0; i < 7; i++) {
			g.put("w_link", x + 6.0 + i * 1.75, z + 6.0 + 2.2 * Math.sin(i * 0.8), 70 + 24 * Math.cos(i * 0.8), i % 2);
		}

		Make.look(g, "anchor", x + 1.8, z + 5.6, 170);
		Make.lookAt(g, "anchor.shelf", x - 0.4, y, z + 0.2, 180);
		Make.findAt(g, 11, x - 0.6, y, z + 0.2, 60);
		Make.keep(g, x, z, 9.0);
	}

	/** Two rows of chairs on a rock, a box for the tickets: from here one sees the fog come in. */
	private static void frontRow(Ground g) {
		Canvas c = g.c;
		int y = Make.pad(g, 411, 330, 5.4, 2.0, 78);
		// Stairs up the north side: ledges cut by hand.
		int[][] step = {{405, 321, 64}, {406, 322, 65}, {406, 323, 66}, {407, 322, 67}, {408, 322, 68}, {409, 322, 69}, {410, 322, 70}, {411, 322, 71}, {412, 323, 72}, {413, 323, 73}, {414, 324, 74}, {413, 325, 75}, {412, 325, 76}, {412, 326, 77}};

		for (int[] s : step) {
			c.fill(s[0], s[2] - 1, s[1], s[0] + 1, s[2] - 1, s[1] + 1, Make.LOW);
			c.clear(s[0], s[2], s[1], s[0] + 1, s[2] + 3, s[1] + 1);
		}

		for (int row = 0; row < 2; row++) {
			for (int i = 0; i < 4 + row; i++) {
				double z = 330.0 + (i - (3 + row) / 2.0) * 1.25;
				boolean gone = row == 1 && i == 1;
				c.prop(gone ? "stool" : i == 2 && row == 0 ? "chair_arm" : "chair_wood", 413.4 - row * 1.9, y, z, -90 + 8 * (Noise.hash(i, row, 1, 821) - 0.5F), i + row * 3);
			}
		}

		c.prop("sign_board", 407.6, y, 327.4, -50, 2);
		c.prop("chest", 407.4, y, 329.4, 60, 1);
		Building.lamp(c, "lamp_crook", 409.4, y, 334.0, 200, 1);
		c.prop("cushions", 413.4, y + 0.45, 331.25, 0, 1);
		c.mark("view.w1", 412.4, y, 330.5, -90);
		g.again(403, 320, 420, 340);
		Make.look(g, "frontrow", 409.0, 328.6, 120);
		Make.find(g, 12, 410.0, 332.4, 300);
		g.take(411, 330, 6.0, 2);
	}

	/** A sea mark as high as a church tower, run aground in the mud: a ladder up to its lamp. */
	private static void greatBuoy(Ground g) {
		Canvas c = g.c;
		double x = 478.5;
		double z = 327.5;
		int y = Make.pad(g, x, z, 5.0, 4.0);
		Canvas.Paint low = Make.patchy(831, 4.0, 0.35, OsmaraBlocks.HULL_RUST, OsmaraBlocks.BARNACLE_STONE);
		Canvas.Paint red = Make.patchy(832, 4.0, 0.2, OsmaraBlocks.HULL_RED, OsmaraBlocks.HULL_RUST);
		c.cylinder(x, y - 2, z, 4.4, y + 1, low);
		c.cylinder(x, y + 2, z, 5.1, y + 4, red);
		c.cylinder(x, y + 5, z, 4.2, y + 5, red);
		int deck = y + 6;
		int mx = 478;
		int mz = 327;

		// Four legs that lean together, rings between them.
		for (int i = 0; i < 4; i++) {
			double sx = i % 2 == 0 ? -1 : 1;
			double sz = i < 2 ? -1 : 1;
			c.line(x + sx * 2.9, deck, z + sz * 2.9, x + sx * 1.7, deck + 13, z + sz * 1.7, 0.72, (px, py, pz) -> (py - deck) / 4 % 2 == 0 ? OsmaraBlocks.HULL_RED.state() : OsmaraBlocks.HULL_WHITE.state());
		}

		for (int h : new int[] {4, 9}) {
			int r = 2;
			Building.railing(c, Blocks.IRON_BARS.defaultBlockState(), 0.0, new int[] {mx - r, deck + h, mz - r}, new int[] {mx + r, deck + h, mz - r}, new int[] {mx + r, deck + h, mz + r}, new int[] {mx - r, deck + h, mz + r}, new int[] {mx - r, deck + h, mz - r});
		}

		c.fill(mx, deck, mz, mx, deck + 12, mz, OsmaraBlocks.STEEL.full());
		int top = deck + 13;
		c.disc(x, top - 1, z, 3.6, (px, py, pz) -> OsmaraBlocks.GRATING.state());
		// The ladder on the south side, through the platform.
		Building.ladder(c, mx, deck, mz + 1, Direction.SOUTH, top - 1);
		Building.ladder(c, mx + 5, y - 1, mz, Direction.EAST, y + 4);
		c.air(mx + 5, y + 5, mz);

		for (int i = 0; i < 20; i++) {
			double a = i * Math.PI / 10;
			int px = (int) Math.floor(x + Math.cos(a) * 3.3);
			int pz = (int) Math.floor(z + Math.sin(a) * 3.3);
			c.set(px, top, pz, Blocks.IRON_BARS);
		}

		// The lamp cage and the mark over it.
		c.fill(mx, top, mz, mx, top + 1, mz, OsmaraBlocks.STEEL.full());
		c.set(mx, top + 2, mz, OsmaraBlocks.LAMP_WARM);
		c.set(mx, top + 3, mz, OsmaraBlocks.STEEL.full());
		c.ball(x, top + 6.0, z, 1.6, red);
		c.set(mx, top + 4, mz, Blocks.IRON_BARS);
		c.prop("tide_bell_small", x - 1.2, deck, z - 1.2, 40, 1);
		c.prop("bedroll", x + 1.8, top, z - 1.0, 30, 2);
		c.prop("nest_big", x - 1.9, top, z + 0.4, 0, 2);
		c.prop("w_kite", x + 0.2, top + 7.4, z, 30, 2);
		c.mark("view.w2", x - 0.2, top, z - 1.9, 170);
		g.c.mark("gulls.6", x + 1.4, top, z + 1.9, 0.0F);
		Make.findAt(g, 13, x + 1.6, top, z + 0.8, 90);
		Building.join(c, 471, y, 320, 486, top + 5, 335);
		g.again(471, 320, 486, 335);
		Make.look(g, "buoy", 484.4, 329.4, 70);
		Make.keep(g, x, z, 6.0);

		for (int i = 0; i < 5; i++) {
			g.put("w_link", 473.0 - i * 1.7, 334.0 + i * 0.6, 70, i % 2);
		}
	}

	/** Buoys the sea left standing about in the mud like a wood: spars, cans, cones, each with its stone. */
	private static void buoys(Ground g) {
		int n = 0;

		for (int i = 0; i < 130 && n < 30; i++) {
			double t = Noise.hash(i, 1, 1, 841);
			double x = 424.0 + 78.0 * t;
			double z = 284.0 + 66.0 * Noise.hash(i, 2, 1, 841);

			if (!g.free(x, z, 2.6, 0) || g.steep(x, z) > 2.4 || Places.near(x, z, 8.0)) {
				continue;
			}

			float what = Noise.hash(i, 3, 1, 841);
			g.put(what < 0.12 ? "buoy_big" : "w_buoy", x, z, 40.0 * (Noise.hash(i, 4, 1, 841) - 0.5), (int) (Noise.hash(i, 5, 1, 841) * 900));
			g.take(x, z, 2.4, 2);
			n++;
		}

		g.put("sign_board", 436.4, 322.6, -35, 3);
		Make.look(g, "buoys", 437.4, 324.0, 150);
		Make.find(g, 14, 452.4, 296.4, 200);
	}

	/** The keel over the roof: who lives here has turned his back on the sea and his boat over his head. */
	private static void hermit(Ground g) {
		Canvas c = g.c;
		int x = 433;
		int z = 399;
		int y = Make.pad(g, x + 3.5, z + 4.5, 7.4, 4.0);
		Building.Style s = Building.Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD, 851);
		Building.storey(c, x, y, z, x + 6, z + 8, s, 3);
		Building.door(c, Building.Door.PLAIN, x + 6, y, z + 4, Direction.EAST, s, 1);
		Building.window(c, Building.Window.SMALL, x + 6, y + 1, z + 1, Direction.EAST, s, 2);
		Building.window(c, Building.Window.SMALL, x + 6, y + 1, z + 7, Direction.EAST, s, 3);
		Building.window(c, Building.Window.SMALL, x, y + 1, z + 3, Direction.WEST, s, 4);
		Building.hullRoof(c, x, y + 3, z, x + 6, z + 8, Direction.Axis.Z, 4, 4, Make.patchy(852, 4.0, 0.25, OsmaraBlocks.HULL_TEAL, OsmaraBlocks.HULL_RUST), OsmaraBlocks.BOATWOOD, Building.axis(Blocks.WARPED_STEM.defaultBlockState(), Direction.Axis.Y));
		// (Sawn out of the boat, so that one gets to the door; what hangs over it is his only word to visitors.)
		c.clear(x + 7, y, z + 3, x + 7, y + 2, z + 5);
		c.fill(x + 7, y, z + 2, x + 7, y + 2, z + 2, Blocks.WARPED_STEM);
		c.fill(x + 7, y, z + 6, x + 7, y + 2, z + 6, Blocks.WARPED_STEM);
		c.prop("sign_board", x + 8.5, y + 2.9, z + 4.5, -90, 1);
		c.zone("in.wilds.hermit", x + 1, y, z + 1, x + 6, y + 6, z + 8, true);
		Building.lamp(c, "stove_iron", x + 1.7, y, z + 1.6, -45, 2);
		c.prop("bed_box", x + 1.9, y, z + 6.6, -90, 1);
		c.prop("table_plank", x + 3.4, y, z + 3.9, 90, 2);
		c.prop("look_cards", x + 3.4, y + 0.76, z + 3.7, 180, 0);
		c.prop("chair_wood", x + 4.4, y, z + 4.1, 80, 1);
		c.prop("look_card", x + 4.3, y, z + 4.0, 20, 0);
		c.prop("shelf_books", x + 3.5, y + 1.2, z + 1.5, 0, 4);
		c.prop("net_table", x + 4.6, y, z + 7.2, 180, 1);
		c.prop("shelf_shells", x + 1.5, y + 1.2, z + 4.4, -90, 1);
		Building.lamp(c, "lamp_oil_hung", x + 3.5, y + 2.2, z + 4.5, 0, 1);
		g.again(x - 2, z - 2, x + 9, z + 14);
		// His yard: a fence of oars, kale in a boat, washing.
		g.put("boat_row", x + 10.4, z + 1.0, 20, 3);
		g.put("crop_kale", x + 10.2, z + 5.6, 0, 1);
		g.put("crop_kale", x + 10.2, z + 7.7, 0, 5);
		// (Before the boat's side, not on top of it.)
		c.prop("oars", x + 8.35, y, z + 0.8, -90, 1);
		c.prop("barrel", x + 8.7, y, z + 7.6, 0, 3);
		c.prop("bucket", x + 8.8, y, z + 6.6, 40, 1);
		c.prop("bench_wood", x + 8.6, y, z + 2.2, -90, 2);
		g.put("scarecrow", x + 12.2, z + 6.8, -60, 1);
		g.put("smoke_rack", x + 3.2, z - 3.6, 10, 1);
		g.put("w_pole", x + 9.4, z - 3.0, 0, 2);
		g.put("w_pole", x + 9.0, z + 12.4, 0, 6);
		Building.span(c, "span_laundry", x + 9.4, y + 2.6, z - 3.0, x + 5.4, y + 2.8, z - 0.2, 3);
		Make.look(g, "hermit", x + 10.4, z + 4.5, 90);
		Make.lookAt(g, "hermit.table", x + 3.4, y, z + 2.6, 0);
		Make.find(g, 15, x - 1.8, z + 6.0, 270);
		Make.keep(g, x + 4, z + 4, 9.5);
	}

	/** A leviathan's child that sank here when there was sea: flowers that grow nowhere else grow in it. */
	private static void whale(Ground g) {
		double z = 316.5;
		Make.pad(g, 530, z, 6.0, 5.0);
		Make.pad(g, 542, z, 6.0, 5.0, (int) Math.round(g.feet(530, z)));
		Make.cover(g, 531, z, 8.0, OsmaraBlocks.SHELL_GRIT.state(), 861);
		Make.cover(g, 543, z, 7.5, OsmaraBlocks.SHELL_GRIT.state(), 862);
		g.put("whale_skull", 519.6, z, 90, 1);

		for (int i = 0; i < 9; i++) {
			double x = 526.0 + i * 2.5;
			double bend = 0.8 * Math.sin(i * 0.35);

			// (Where two are missing the lamp stands.)
			if (i != 4 && i != 5) {
				g.put("whale_vertebra", x, z + bend, 90 + 5 * Math.cos(i * 0.35), i);
			}

			if (i < 7 && i != 4) {
				double out = 2.7 - 0.12 * i;
				g.put("whale_rib", x + 0.6, z + bend + out, 180, i);

				if (i != 2) {
					g.put("whale_rib", x + 0.6, z + bend - out, 0, i + 3);
				}
			}
		}

		g.put("whale_jaw", 515.0, z + 5.2, 60, 1);

		for (int i = 0; i < 26; i++) {
			double x = 524.0 + 22.0 * Noise.hash(i, 1, 2, 863);
			double zz = z + 7.0 * (Noise.hash(i, 2, 2, 863) - 0.5);

			if (Math.hypot(x - 535.5, zz - 317.5) > 1.6 && Math.hypot(x - 537.2, zz - 317.8) > 1.3) {
				g.put("w_violet", x, zz, 0, i);
			}
		}

		Make.look(g, "whale", 534.0, z + 3.9, 160);
		Make.find(g, 16, 521.0, z - 0.4, 90);
		g.takeBox(511, 311, 551, 323, 2);
	}

	/** An arch of rock from the hollow stack over the race; a rope with a board under it, out of the way. */
	private static void arch(Ground g) {
		Make.ridge(g, Make.LOW, new double[] {516.0, 60, 168.0, 3.4}, new double[] {517.0, 69, 166.0, 3.0}, new double[] {520.0, 74.5, 162.8, 2.4}, new double[] {524.6, 76.5, 158.2, 2.0}, new double[] {529.0, 75.5, 153.4, 2.0},
				new double[] {532.6, 71.5, 149.6, 2.6}, new double[] {534.4, 64, 147.8, 3.2}, new double[] {535.0, 57, 147.0, 3.8});
		g.c.set(530, 72, 152, OsmaraBlocks.SHELFSTONE_DARK);
		// (A spur hangs down from it, so that the board is where one can sit on it.)
		g.c.fill(530, 68, 152, 530, 70, 152, OsmaraBlocks.SHELFSTONE_DARK);
		g.c.prop("w_rope_swing", 530.5, 67.65, 152.5, 0, 1);
		g.again(512, 143, 540, 171);
		g.take(516, 167, 4.0, 2);
		g.take(534.5, 147.5, 4.5, 2);
		Make.look(g, "swing", 528.6, 150.4, -45);
		Make.find(g, 17, 538.6, 151.8, 40);
	}

	/** A stack that is a chimney inside: ledges, a pool at the bottom, light from above; on its top a table laid for two. */
	private static void hollowStack(Ground g) {
		Canvas c = g.c;
		double x = 512.5;
		double z = 176.0;
		int y = 62;

		for (int yy = y; yy <= 97; yy++) {
			double t = (yy - y) / 32.0;
			double r = 5.4 - 1.6 * t + 0.5 * Math.sin(yy * 0.7);

			for (int xx = 505; xx <= 520; xx++) {
				for (int zz = 168; zz <= 184; zz++) {
					double d = Math.hypot(xx + 0.5 - x - 0.7 * Math.sin(yy * 0.21), zz + 0.5 - z);

					if (d < r + 0.5 * Noise.hash(xx, yy / 2, zz, 871)) {
						c.air(xx, yy, zz);
					}
				}
			}
		}

		c.disc(x, y - 1, z, 7.0, Make.LOW);
		// The way in from the south; a slit where the wind sings.
		Make.passage(g, 512.5, 61, 190, 512.5, 62, 180, 1.7, 3.4);
		Make.passage(g, 503.0, 76, 176, 508.0, 76, 176, 0.9, 2.2);

		// Ledges round the wall, a jump apart.
		for (int k = 0; k < 31; k++) {
			double a = k * 0.62 + 2.6;
			double t = k / 32.0;
			double r = 4.6 - 1.5 * t;
			double cx = x + 0.7 * Math.sin((y + k) * 0.21) + Math.cos(a) * r;
			double cz = z + Math.sin(a) * r;

			for (int i = 0; i < 9; i++) {
				int xx = (int) Math.floor(cx - 1.0 + i % 3);
				int zz = (int) Math.floor(cz - 1.0 + i / 3);

				if (Math.hypot(xx + 0.5 - cx, zz + 0.5 - cz) < 1.25) {
					c.set(xx, y + k, zz, k % 6 == 3 ? OsmaraBlocks.KELPSTONE_LIT.state() : Make.LOW.at(xx, y + k, zz));
				}
			}
		}

		// A pool, and what glows in it.
		c.fill(511, y - 2, 174, 514, y - 2, 177, OsmaraBlocks.CORAL_TEAL);
		c.fill(511, y - 1, 174, 514, y - 1, 177, (px, py, pz) -> Blocks.WATER.defaultBlockState());
		c.prop("polyps", 509.6, y, 178.6, 0, 2);
		c.prop("polyps", 515.6, y, 172.6, 0, 4);
		c.prop("light_shaft", 512.5, y, 176.0, 0, 1);
		Building.light(c, 512, y + 3, 176, 9);
		Building.light(c, 512, y + 14, 176, 9);
		// Behind a grating in its northern wall somebody has hidden something. (Pushed in: {@code open.w3}.)
		c.clear(511, y, 164, 513, y + 2, 172);
		c.fill(511, y, 169, 513, y + 2, 169, Blocks.IRON_BARS);
		c.fill(510, y, 163, 514, y + 3, 163, Make.LOW);
		c.overlay("open.w3", () -> c.fill(511, y, 169, 513, y + 2, 169, Blocks.AIR));
		Building.join(c, 510, y, 168, 514, y + 3, 170);
		c.mark("push.w3", 512.5, y, 171.8, 180);
		c.prop("chest", 512.5, y, 165.0, 0, 2);
		c.prop("bedroll", 511.7, y, 167.0, 10, 1);
		Building.light(c, 513, y + 1, 166, 7);
		Make.findAt(g, 42, 513.2, y, 166.4, 200);
		c.zone("in.wilds.chimney", 505, y - 1, 169, 520, 90, 184, true);
		g.again(498, 165, 528, 192);
		// The top.
		int top = Make.pad(g, 519, 174, 2.6, 1.5, 93);
		c.prop("table_round", 519.0, top, 173.8, 0, 2);
		c.prop("chair_wood", 518.0, top, 173.0, -50, 1);
		c.prop("chair_wood", 520.0, top, 174.8, 130, 2);
		c.prop("cups", 519.0, top + 0.76, 173.8, 0, 2);
		c.prop("candles", 519.1, top + 0.76, 174.0, 0, 3);
		c.mark("view.w3", 517.6, top, 175.6, 120);
		Make.lookAt(g, "table", 518.4, top, 175.0, 210);
		Make.lookAt(g, "chimney", 512.5, y, 180.8, 180);
		Make.findAt(g, 18, 509.0, g.feet(509, 171), 171.0, 40);
		Make.keep(g, 512, 176, 14.0);
	}

	/** The old railway from the coast to the canyon: arches of stone, most of them down. */
	private static void viaduct(Ground g) {
		Canvas c = g.c;
		double ax = 372;
		double az = 436;
		double bx = 600;
		double bz = 469;
		double ay = 77;
		double by = 55;
		double length = Math.hypot(bx - ax, bz - az);
		double ux = (bx - ax) / length;
		double uz = (bz - az) / length;
		Canvas.Paint stone = (x, y, z) -> {
			float r = Noise.hash(x, y, z, 881);
			double damp = 74 - y + 6.0 * Noise.hash(x / 3, 1, z / 3, 882);
			return damp > 12 && r < 0.5 ? OsmaraBlocks.BARNACLE_STONE.state() : r < 0.16 ? OsmaraBlocks.SHELFSTONE_BAND.state() : OsmaraBlocks.MASONRY.full();
		};
		// Which of the spans still stand (0: down, 1: whole, 2: stumps reach out from its piers).
		int[] stands = {1, 2, 2, 1, 1, 0, 2, 1, 2, 2, 1, 1, 0, 1};
		int spans = stands.length;
		double span = length / spans;

		for (int x = (int) ax - 5; x <= bx + 5; x++) {
			for (int z = (int) az - 5; z <= bz + 5; z++) {
				double along = (x + 0.5 - ax) * ux + (z + 0.5 - az) * uz;
				double side = -(x + 0.5 - ax) * uz + (z + 0.5 - az) * ux;

				if (along < -3.0 || along > length || Math.abs(side) > 3.6) {
					continue;
				}

				double deck = ay + (by - ay) * Math.clamp(along / length, 0.0, 1.0);
				int feet = (int) Math.round(deck);
				int s = Math.min(spans - 1, (int) Math.floor(Math.max(0.0, along) / span));
				double in = Math.max(0.0, along) - s * span;
				double toPier = Math.min(in, span - in);
				boolean pier = toPier < 1.9 && Math.abs(side) < 3.1;
				boolean before = in < span - in ? s == 0 || stands[s - 1] == 1 : true;
				int kind = stands[s];
				double reach = kind == 1 ? 99.0 : kind == 2 ? 5.0 + 1.6 * Noise.hash(x, 2, z, 883) : 2.2 + 1.4 * Noise.hash(x, 3, z, 883);
				int ground = g.top(x, z);
				boolean way = g.taken(x + 0.5, z + 0.5) > 1;

				// (Where the way to the salt goes through, a pier is gone, and what it carried.)
				int which = in < span - in ? s : s + 1;

				if (which == 6) {
					g.take(x, z, way ? 2 : 1);

					if (feet > ground + 3 && !way && Noise.hash(x, 6, z, 886) < 0.3) {
						c.set(x, ground + 1, z, stone.at(x, ground + 1, z));
						g.raise(x, z, ground + 1);
					}

					continue;
				}

				if (pier && (!way || which < spans && which > 0)) {
					int top = kind == 0 && !before && Noise.hash(s, 1, 1, 884) < 0.4 ? feet - 5 - broken(x, z) : feet - 1;

					for (int y = ground - 1; y <= top; y++) {
						c.set(x, y, z, stone.at(x, y, z));
					}
				}

				if (toPier < reach && Math.abs(side) <= 3.0 && feet > ground + 1) {
					// The arch: a barrel under the road.
					double rise = Math.sqrt(Math.max(0.0, 1.0 - Math.pow((in - span / 2) / (span / 2 - 1.2), 2)));
					double under = Math.max(ground + 4.0 * rise, feet - 2.0 - (1.0 - rise) * Math.min(7.0, feet - ground - 1.0));

					for (int y = (int) Math.ceil(under); y < feet; y++) {
						if (!way || y > ground + 4) {
							c.set(x, y, z, stone.at(x, y, z));
						}
					}

					if (Math.abs(side) > 2.2 && Noise.hash(x, 4, z, 885) > 0.16) {
						c.set(x, feet, z, Noise.hash(x, 5, z, 885) < 0.7 ? OsmaraBlocks.MASONRY.wall.defaultBlockState() : OsmaraBlocks.MASONRY.slab());
					}
				} else if (feet > ground + 3 && Math.abs(side) < 3.4 && !way && kind != 1 && toPier < span * 0.5 && Noise.hash(x, 6, z, 886) < 0.34) {
					// What came down lies below.
					int h = 1 + (Noise.hash(x, 7, z, 886) < 0.3 ? 1 : 0);

					for (int y = 1; y <= h; y++) {
						c.set(x, ground + y, z, stone.at(x, ground + y, z));
					}

					g.raise(x, z, ground + h);
				}

				if (!way) {
					g.take(x, z, pier ? 2 : 1);
				}
			}
		}

		for (int s = 0; s < spans; s++) {
			int mx = (int) (ax + ux * span * (s + 0.5));
			int mz = (int) (az + uz * span * (s + 0.5));
			int my = (int) Math.round(ay + (by - ay) * (s + 0.5) / spans);
			Building.join(c, mx - 10, my - 2, mz - 6, mx + 10, my + 2, mz + 6);
		}

		int x0 = (int) Math.min(ax, bx);
		int z0 = (int) Math.min(az, bz);
		Building.crumbs(c, x0 - 8, 40, z0 - 8, (int) Math.max(ax, bx) + 8, (int) Math.max(ay, by) + 6, (int) Math.max(az, bz) + 8, 60);

		// Rails where the road still lies, and the last wagon at the town's end.
		double yaw = Math.toDegrees(Math.atan2(uz, ux));

		for (double along = 2.0; along < length - 2; along += 4.0) {
			int s = Math.min(spans - 1, (int) (along / span));

			if (stands[s] == 1) {
				double y = Math.round(ay + (by - ay) * along / length);
				c.prop("track_4", ax + ux * along, y, az + uz * along, (float) yaw, (int) along);
			}
		}

		c.prop("salt_wagon", ax + ux * 5.0, 77.0, az + uz * 5.0, (float) yaw, 1);
		c.prop("chair_wood", ax - 0.8, 77.0, az + 0.6, 100, 4);
		// Over the two gaps one can leap, from stump to stump, there and back again.
		double[] ledges = {span * 2 - 4.2, span * 3 - 4.2, span + 4.2, span * 2 + 4.2};
		int[] names = {1, 2, 5, 6};

		for (int i = 0; i < ledges.length; i++) {
			c.mark("leap.w" + names[i], ax + ux * ledges[i], Math.round(ay + (by - ay) * ledges[i] / length), az + uz * ledges[i], i < 2 ? -82 : 98);
		}

		Make.lookAt(g, "viaduct", ax + 0.6, 77.0, az - 1.2, 90);
		Make.findAt(g, 43, ax + 1.0, 77.0, az + 1.4, 60);
		// Where the rails stop for the third time somebody has sat and waited. What waits there now does not mind.
		double end = span * 5 - 1.4;
		double top = Math.round(ay + (by - ay) * end / length);
		double ex = ax + ux * end;
		double ez = az + uz * end;
		c.prop("cushions", ex - 1.2, top, ez + 1.3, -60, 1);
		c.prop("lantern_off", ex + 0.4, top, ez + 1.7, 0, 1);
		c.prop("shells", ex - 1.4, top, ez - 1.5, 0, 2);
		Make.findAt(g, 1, ex, top, ez, 98);

		// A way up at the shelf's end: rungs on the first pier behind the wagon do not reach the ground any more.
		for (int y = 57; y <= 76; y++) {
			c.set(368, y, 436, Canvas.facing(Blocks.LADDER, Direction.WEST));
		}

		c.fill(369, 53, 436, 369, 76, 436, stone);
	}

	private static int broken(int x, int z) {
		return (int) (Noise.hash(x, 8, z, 887) * 4);
	}

	/** Where the ferry put in when the water stood up to here: a jetty over nothing. */
	private static void landing(Ground g) {
		Canvas c = g.c;
		int y = 80;
		// From the ramp out into the air.
		c.fill(231, y - 1, 407, 236, y - 1, 425, Canvas.mix(891, OsmaraBlocks.DRIFTWOOD.full(), OsmaraBlocks.DRIFTWOOD.full(), OsmaraBlocks.BOATWOOD.full()));
		Building.stilts(c, 231, y - 2, 409, 236, 425, 5, OsmaraBlocks.DRIFTWOOD, Blocks.CRIMSON_STEM.defaultBlockState());
		c.clear(233, y - 1, 423, 234, y - 1, 425);
		c.clear(236, y - 1, 418, 236, y - 1, 419);
		c.set(231, y - 1, 414, Blocks.AIR);
		Building.railing(c, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 0.2, new int[] {231, y, 409}, new int[] {231, y, 425});
		Building.railing(c, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 0.3, new int[] {236, y, 411}, new int[] {236, y, 422});
		c.prop("w_timetable", 233.4, y, 410.2, 0, 1);
		c.prop("bench_wood", 232.5, y, 414.4, -90, 1);
		c.prop("oq_suitcase", 232.7, y, 416.2, -70, 1);
		c.prop("bollard", 235.4, y, 421.4, 0, 1);
		c.prop("tide_bell_small", 235.3, y, 412.6, 90, 1);
		Building.lamp(c, "lamp_crook", 231.9, y, 420.6, -90, 2);
		c.prop("w_warning", 233.5, y, 421.6, 180, 3);
		c.mark("wilds.ferry", 233.4, y, 411.8, 180);
		c.mark("find.w19", 232.4, y, 424.4, 0);
		Building.join(c, 230, y - 1, 406, 238, y + 1, 427);
		g.takeBox(228, 404, 240, 428, 1);
	}

	/** The ferry itself. It got as far as the water did. */
	private static void ferry(Ground g) {
		Canvas c = g.c;
		int x0 = 284;
		int z0 = 440;
		int y = Make.pad(g, x0 + 8, z0 + 3, 6.0, 5.0) + 1;
		Canvas.Paint low = Make.patchy(901, 4.0, 0.4, OsmaraBlocks.HULL_RED, OsmaraBlocks.BARNACLE_STONE);
		Canvas.Paint side = Make.patchy(902, 4.0, 0.22, OsmaraBlocks.HULL_WHITE, OsmaraBlocks.HULL_RUST);

		for (int x = x0; x <= x0 + 19; x++) {
			double t = (x - x0) / 19.0;
			double half = t < 0.12 ? 2.4 : t > 0.72 ? 3.4 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow((t - 0.72) / 0.3, 2))) : 3.4;

			for (int z = z0; z <= z0 + 7; z++) {
				double d = Math.abs(z + 0.5 - (z0 + 4.0));

				if (d > half + 0.3) {
					continue;
				}

				boolean rim = d > half - 0.8 || x == x0 || x == x0 + 19;
				c.set(x, y - 2, z, low.at(x, y - 2, z));
				c.set(x, y - 1, z, low.at(x, y - 1, z));
				c.set(x, y, z, rim ? side.at(x, y, z) : OsmaraBlocks.BOATWOOD.full());

				if (rim) {
					c.set(x, y + 1, z, t > 0.8 ? side.at(x, y, z) : OsmaraBlocks.BOATWOOD.slab());
				}
			}
		}

		int d = y + 1;
		// The saloon with its benches, the wheelhouse over it, the funnel.
		Building.Style s = Building.Style.boards(OsmaraBlocks.BOATWOOD, OsmaraBlocks.DRIFTWOOD, 903);
		c.walls(x0 + 3, d, z0 + 1, x0 + 11, d + 2, z0 + 6, (x, yy, z) -> yy == d + 1 && (x + z) % 3 != 0 ? Blocks.GLASS_PANE.defaultBlockState() : OsmaraBlocks.PLASTER_SAND.state());
		c.fill(x0 + 2, d + 3, z0 + 1, x0 + 12, d + 3, z0 + 6, OsmaraBlocks.BOATWOOD.slab());
		c.clear(x0 + 11, d, z0 + 3, x0 + 11, d + 1, z0 + 4);
		c.clear(x0 + 3, d, z0 + 3, x0 + 3, d + 1, z0 + 3);
		c.walls(x0 + 8, d + 3, z0 + 2, x0 + 11, d + 5, z0 + 5, (x, yy, z) -> yy == d + 4 ? Blocks.GLASS_PANE.defaultBlockState() : OsmaraBlocks.HULL_WHITE.state());
		c.fill(x0 + 7, d + 6, z0 + 1, x0 + 12, d + 6, z0 + 6, OsmaraBlocks.BOATWOOD.slab());
		c.cylinder(x0 + 5.5, d + 3, z0 + 4.0, 1.2, d + 7, (x, yy, z) -> yy == d + 6 ? OsmaraBlocks.HULL_WHITE.state() : OsmaraBlocks.HULL_TEAL.state());

		for (int i = 0; i < 3; i++) {
			c.prop("bench_wood", x0 + 5.0 + i * 2.0, d, z0 + 2.3, -90, i);
			c.prop("bench_wood", x0 + 5.0 + i * 2.0, d, z0 + 5.7, -90, i + 4);
		}

		c.prop("doll", x0 + 7.0, d + 0.47, z0 + 5.6, 200, 1);
		c.prop("photos", x0 + 7.5, d + 1.4, z0 + 2.5, 0, 2);
		c.prop("ship_wheel", x0 + 10.4, d + 4.0, z0 + 4.0, -90, 1);
		Building.ladder(c, x0 + 12, d, z0 + 2, Direction.EAST, d + 2);
		c.prop("lifebuoy", x0 + 12.05, d + 1.0, z0 + 5.6, -90, 1);
		c.prop("w_lying", x0 + 14.0, d, z0 + 4.0, 0, 6);
		c.zone("in.wilds.ferry", x0 + 4, d, z0 + 2, x0 + 11, d + 3, z0 + 6, true);
		Building.join(c, x0, y, z0, x0 + 20, d + 6, z0 + 8);
		g.again(x0 - 1, z0 - 1, x0 + 20, z0 + 8);
		Building.steps(c, x0 + 14, d - 1, z0 + 8, Direction.SOUTH, 2, OsmaraBlocks.DRIFTWOOD, Make.LOW);
		g.again(x0 + 12, z0 + 7, x0 + 17, z0 + 12);
		Make.lookAt(g, "ferry.saloon", x0 + 7.0, d, z0 + 4.0, 0);
		Make.findAt(g, 20, x0 + 9.4, d, z0 + 4.0, 90);
		g.takeBox(x0 - 3, z0 - 3, x0 + 23, z0 + 12, 2);
	}
}
