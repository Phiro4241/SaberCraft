package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: the small places up on the shelf, off its roads. */
final class SitesShelf {
	/** The floor of the listeners' hut: a shaft comes up into it from below. */
	static int hut;

	private SitesShelf() {
	}

	static void build(Ground g) {
		organ(g);
		amphitheatre(g);
		mirror(g);
		graves(g);
		summit(g);
		fold(g);
		quarry(g);
	}

	/** Pipes the wind plays on, above the fort road. */
	private static void organ(Ground g) {
		Make.pad(g, 286, 92, 6.0, 4.0);
		g.put("w_organ", 286.0, 89.5, 0, 6);
		g.put("w_organ", 279.6, 92.4, -52, 9);
		g.put("bench_wood", 287.4, 96.6, 176, 3);
		g.put("campfire_off", 284.2, 95.2, 0, 2);
		g.put("wind_sock", 293.4, 89.6, 0, 1);
		g.put("tool_rack", 285.4, 86.8, 10, 4);
		g.put("scrap_heap", 292.0, 93.4, 40, 5);
		Building.span(g.c, "span_flags", 293.4, g.feet(293.4, 89.6) + 3.0, 89.6, 288.6, g.feet(288.6, 89.4) + 4.6, 89.4, 3);
		Make.look(g, "organ", 285.5, 91.8, 180);
		Make.find(g, 5, 280.6, 89.4, 150);
		Make.keep(g, 286, 92, 7.0);
	}

	/** Stone seats round a sign that is older than the town. */
	private static void amphitheatre(Ground g) {
		double x = 258.0;
		double z = 50.0;
		int y = Make.pad(g, x, z, 6.4, 3.0);

		for (int xx = (int) x - 19; xx <= x + 19; xx++) {
			for (int zz = (int) z - 19; zz <= z + 4; zz++) {
				double dx = xx + 0.5 - x;
				double dz = zz + 0.5 - z;
				double d = Math.hypot(dx, dz) + 0.25;
				double a = Math.abs(Math.toDegrees(Math.atan2(dx, -dz)));

				if (d < 6.6 || d > 17.6 || a > 96.0) {
					continue;
				}

				int row = (int) ((d - 6.6) / 2.2);
				double in = d - 6.6 - row * 2.2;
				boolean stair = a < 6.5 || Math.abs(a - 62.0) < 60.0 / d;
				double high = y + row + (stair ? in > 1.1 ? 1.0 : 0.5 : 1.0);
				boolean gone = g.random(xx, zz, 751) < 0.07 + row * 0.03 || a > 88.0 - row * 3.0 && g.random(xx, zz, 752) < 0.5;

				if (g.feet(xx, zz) < high - 2.0) {
					continue;
				}

				if (gone) {
					g.lay(xx, zz, high - 0.25, OsmaraBlocks.SALT_TURF.state(), Make.SHELF.at(xx, y, zz));
				} else if (in < 1.2 || stair) {
					step(g, xx, zz, high);
				} else {
					g.lay(xx, zz, high, g.random(xx, zz, 753) < 0.3 ? OsmaraBlocks.SHELF_MOSS.state() : OsmaraBlocks.SALT_TURF.state(), Make.SHELF.at(xx, y, zz));
				}

				g.take(xx, zz, 2);
			}
		}

		g.put("w_seven", x, z, 0, 0);

		for (int i = 0; i < 7; i++) {
			double a = Math.toRadians(i * 360.0 / 7 + 180.0);
			double px = x - Math.sin(a) * 3.75;
			double pz = z + Math.cos(a) * 3.75;
			double yaw = Math.toDegrees(a) + 180.0;

			if (i == 2) {
				g.put("bowl_flame", px, pz, yaw, 1);
				Building.light(g.c, px, y + 2.0, pz, 13);
			} else {
				g.put("bowl_dead", px, pz, yaw, i);
			}
		}

		// Below the ring a room, older than the seats. A stone lies on its stairs. (Pushed away: {@code open.w2}.)
		Canvas c = g.c;
		int low = y - 7;
		c.cylinder(x, low - 1, z - 1.0, 5.2, y - 3, (px, py, pz) -> OsmaraBlocks.CHOIR_STONE.state());
		c.cylinder(x, low, z - 1.0, 4.2, low + 3, Make.AIR);
		c.disc(x, low - 1, z - 1.0, 4.2, (px, py, pz) -> OsmaraBlocks.CHOIR_FLOOR.state());
		c.fill(257, low, 44, 258, y - 1, 45, Make.AIR);
		c.fill(256, low, 43, 259, y - 2, 43, OsmaraBlocks.CHOIR_STONE);
		c.fill(256, low, 44, 256, y - 2, 45, OsmaraBlocks.CHOIR_STONE);
		c.fill(259, low, 44, 259, y - 2, 45, OsmaraBlocks.CHOIR_STONE);
		c.clear(257, low, 44, 258, low + 2, 47);
		Building.ladder(c, 257, low, 44, Direction.SOUTH, y - 1);
		Building.ladder(c, 258, low, 44, Direction.SOUTH, y - 1);
		c.fill(257, y - 1, 44, 258, y - 1, 45, OsmaraBlocks.CHOIR_FLOOR);
		c.overlay("open.w2", () -> {
			c.fill(257, y - 1, 45, 258, y - 1, 45, Blocks.AIR);
			Building.ladder(c, 257, y - 1, 44, Direction.SOUTH, y - 1);
			Building.ladder(c, 258, y - 1, 44, Direction.SOUTH, y - 1);
		});
		c.mark("push.w2", 256.4, y, 46.9, -150);
		c.prop("w_seven", x, low, z - 1.0, 180, 1);
		c.prop("shells", x - 1.4, low + 0.08, z - 0.2, 20, 1);
		Building.lamp(c, "lantern", x + 1.9, low, z + 1.6, 30, 0);
		c.prop("singer_broken", 255.4, low, 51.4, -140, 1);
		Building.light(c, x, low + 2, z - 1.0, 9);
		Make.findAt(g, 41, 260.0, low, 51.0, 140);
		Make.lookAt(g, "seven", 257.8, low, 46.4, 0);
		c.zone("in.wilds.below", 253, low, 44, 263, low + 4, 54, true);
		// Somebody still comes here in the evening.
		double top = g.feet(253.2, 42.3);
		g.c.prop("cushions", 253.2, top, 42.3, 25, 2);
		g.c.prop("cups", 254.4, g.feet(254.4, 41.8), 41.8, 10, 3);
		Make.look(g, "amphitheatre", x, z + 2.8, 180);
		Make.find(g, 6, 262.6, 34.4, 20);
		Make.keep(g, x, z, 7.0);
		steps(g, 1.9, new double[] {258.8, y, 55.0}, new double[] {260.0, y - 1.0, 57.6}, new double[] {263.4, 102.5, 65.4});
		g.put("star_stone", 268.6, 58.8, 60, 2);
		g.take(268.6, 58.8, 1.5, 2);
	}

	/** Steps along a line {@code {x, feet, z}}, {@code half} blocks to both sides. */
	private static void steps(Ground g, double half, double[]... line) {
		Track track = Track.at(line);
		track.each(half, (x, z, along, side) -> {
			step(g, x, z, Math.round(track.y[(int) along] * 2.0) * 0.5);
			g.take(x, z, 2);
		});
	}

	/** A stone step whose top lies on whole or half blocks. */
	private static void step(Ground g, int x, int z, double high) {
		int whole = (int) Math.floor(high + 0.01);
		boolean half = high - whole > 0.3;
		g.lay(x, z, whole, OsmaraBlocks.MASONRY.full(), Make.SHELF.at(x, whole, z));

		if (half) {
			g.c.set(x, whole, z, OsmaraBlocks.MASONRY.slab());
			g.halve(x, z);
		}
	}

	/** A wall with a hollow in it that gathers what comes over the sea: they listened for ships with it. */
	private static void mirror(Ground g) {
		Canvas c = g.c;
		int y = Make.pad(g, 393, 27, 6.0, 3.0, 125);
		int mz = 26;
		int my = y + 7;
		int face = 392;
		Canvas.Paint concrete = Canvas.worn(761, 0.22F, OsmaraBlocks.FORT_CONCRETE, OsmaraBlocks.FORT_CONCRETE_STAINED);

		for (int zz = mz - 9; zz <= mz + 9; zz++) {
			for (int yy = y - 3; yy <= my + 9; yy++) {
				double dz = zz - mz;
				double dy = yy - my;
				double d = Math.hypot(dz, dy);

				if (dy > 0 && Math.abs(dz) + dy > 14.5) {
					continue;
				}

				int front = d < 7.9 ? face - (int) Math.round(Math.sqrt(121.0 - d * d) - Math.sqrt(121.0 - 62.4)) : face;

				for (int xx = face - 5; xx <= face; xx++) {
					if (xx <= front) {
						c.set(xx, yy, zz, concrete.at(xx, yy, zz));
					} else {
						c.air(xx, yy, zz);
					}
				}
			}
		}

		// Stays behind it, a ladder, a walk on top.
		for (int side : new int[] {-7, 7}) {
			for (int k = 0; k < 6; k++) {
				c.fill(face - 6 - k, y - 2, mz + side, face - 6 - k, my + 5 - k * 2, mz + side, concrete);
			}
		}

		int top = my + 10;
		c.clear(face - 7, y, mz + 1, face - 6, y + 1, mz + 3);
		Building.ladder(c, face - 6, y, mz + 2, Direction.WEST, top - 1);
		Building.railing(c, Blocks.IRON_BARS.defaultBlockState(), 0.25, new int[] {face, top, mz - 5}, new int[] {face, top, mz + 5});
		Building.join(c, face - 1, top, mz - 6, face + 1, top, mz + 6);
		c.mark("view.5", face - 2.5, top, mz + 0.5, -80);
		c.prop("telescope", face - 1.2, top, mz + 2.6, -80, 1);
		c.prop("chair_wood", face - 2.6, top, mz - 1.8, -70, 2);
		c.prop("w_target", face - 1.95, my + 0.5, mz + 0.5, -90, 0);
		// The seat in the mirror's focus, where the whole sea can be heard.
		c.fill(face + 5, y, mz, face + 5, y + 5, mz, OsmaraBlocks.FORT.wall.defaultBlockState());
		c.prop("fort_chair", face + 6.9, y, mz + 0.7, 90, 1);
		c.prop("dish", face + 5.5, y + 6.0, mz + 0.5, 90, 3);
		c.prop("radio", face + 4.2, y, mz + 2.0, 60, 2);
		c.prop("cable_4", face + 3.0, y, mz + 0.6, 90, 1);
		g.again(face - 12, mz - 10, face + 8, mz + 10);
		Make.look(g, "mirror", face + 6.6, mz + 2.2, 90);
		// The hut of the listeners.
		int hx = 377;
		int hz = 34;
		int hy = Make.pad(g, hx + 2.5, hz + 2, 4.0, 3.0);
		hut = hy;
		// (The path before it: what is laid for it would fill the hut's corner and stand before its door.)
		Routes.path(g, y - 3.4, new double[] {354, 48.8}, new double[] {366, 44}, new double[] {378, 43.4}, new double[] {385, 40.6}, new double[] {387, 38.6});
		c.fill(hx, hy, hz, hx + 5, hy + 3, hz + 4, concrete);
		c.clear(hx + 1, hy, hz + 1, hx + 4, hy + 2, hz + 3);
		c.clear(hx + 5, hy, hz + 2, hx + 5, hy + 1, hz + 2);
		c.fill(hx + 2, hy + 1, hz + 4, hx + 3, hy + 1, hz + 4, Blocks.IRON_BARS);
		c.fill(hx - 1, hy + 3, hz - 1, hx + 6, hy + 3, hz + 5, OsmaraBlocks.FORT.slab());
		c.prop("bed_iron", hx + 1.7, hy, hz + 2.4, 0, 1);
		c.prop("console", hx + 3.6, hy, hz + 1.5, 0, 2);
		c.prop("stool", hx + 3.6, hy, hz + 2.7, 180, 1);
		c.prop("fort_tally", hx + 1.5, hy + 0.8, hz + 2.0, -90, 1);
		c.zone("in.wilds.hut", hx + 1, hy, hz + 1, hx + 5, hy + 3, hz + 4, true);
		g.again(hx - 1, hz - 1, hx + 6, hz + 5);
		Make.lookAt(g, "listeners", hx + 3.5, hy, hz + 3.4, 180);
		Make.findAt(g, 3, hx + 2.6, hy, hz + 2.2, 90);
		g.takeBox(hx - 2, hz - 2, hx + 9, hz + 7, 2);
		boardwalk(g, y);
		Make.keep(g, face, mz, 12.0);
	}

	/** Round the mirror's southern end there is only air: boards on long posts lead to the seat in front of it and to the stairs down the cliff. */
	private static void boardwalk(Ground g, int y) {
		Canvas c = g.c;
		BlockState board = OsmaraBlocks.DRIFTWOOD.full();
		BlockState half = OsmaraBlocks.DRIFTWOOD.slab();
		c.clear(387, y - 3, 37, 395, y + 2, 39);
		c.clear(393, y - 1, 32, 395, y + 2, 36);
		// (Half a block with every step.)
		c.fill(387, y - 4, 37, 388, y - 4, 39, board);
		c.fill(388, y - 3, 37, 388, y - 3, 39, half);
		c.fill(389, y - 3, 37, 390, y - 3, 39, board);
		c.fill(390, y - 2, 37, 390, y - 2, 39, half);
		c.fill(391, y - 2, 36, 395, y - 2, 39, board);
		c.fill(393, y - 1, 36, 394, y - 1, 36, half);
		c.set(395, y - 1, 36, board);
		c.fill(393, y - 1, 32, 395, y - 1, 35, board);
		Building.stilts(c, 391, y - 3, 37, 395, 39, 4, OsmaraBlocks.DRIFTWOOD, Blocks.CRIMSON_STEM.defaultBlockState());
		BlockState rail = OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState();
		Building.railing(c, rail, 0.0, new int[] {391, y - 1, 39}, new int[] {395, y - 1, 39}, new int[] {395, y - 1, 37});
		Building.railing(c, rail, 0.0, new int[] {395, y, 36}, new int[] {395, y, 32});
		Building.join(c, 390, y - 8, 31, 396, y + 1, 40);
		g.again(387, 31, 396, 40);
		g.takeBox(387, 31, 397, 41, 2);
		g.again(386, 36, 390, 42);
		Make.lamp(g, "lamp_crook", 389.0, 41.2, 150, 2);
	}

	/** Two graves with one date, over the sea that was not there any more. */
	private static void graves(Ground g) {
		Make.pad(g, 238, 384, 4.0, 3.0);
		g.put("grave_bow", 237.0, 384.6, 178, 2);
		g.put("grave_bow", 239.4, 384.8, 182, 7);
		g.put("grave_flowers", 237.1, 382.9, 180, 1);
		g.put("grave_lamp", 239.4, 383.0, 180, 3);
		g.put("tree_wind", 241.4, 386.4, 0, 33);
		g.put("bench_stone", 238.2, 379.6, 0, 1);
		g.put("drystone_fallen", 234.0, 385.6, 80, 1);
		g.put("w_meadow", 236.0, 387.0, 0, 7);
		g.put("w_tuft", 238.2, 383.9, 0, 3);
		Make.look(g, "graves", 238.2, 382.0, 0);
		Make.keep(g, 238, 383, 4.5);
	}

	/** A shelter with a book, as high as one can go. */
	private static void summit(Ground g) {
		int y = Make.pad(g, 26, 251, 4.5, 3.0);
		Canvas c = g.c;
		Canvas.Paint wall = Canvas.worn(771, 0.4F, OsmaraBlocks.SHELFSTONE, OsmaraBlocks.MASONRY.full(), OsmaraBlocks.SHELFSTONE_BAND);
		c.fill(20, y, 246, 25, y + 1, 251, wall);
		c.clear(21, y, 247, 24, y + 2, 250);
		c.clear(25, y, 249, 25, y + 1, 249);
		c.set(25, y + 2, 249, OsmaraBlocks.DRIFTWOOD.slab());
		Building.hullRoof(c, 20, y + 2, 246, 25, 251, Direction.Axis.Z, 3, 2, Canvas.worn(772, 0.2F, OsmaraBlocks.BOATWOOD.full(), OsmaraBlocks.DRIFTWOOD.full()), OsmaraBlocks.BOATWOOD, Building.axis(Blocks.CRIMSON_STEM.defaultBlockState(), Direction.Axis.Y));
		c.clear(21, y, 247, 24, y + 1, 250);
		c.clear(25, y, 249, 26, y + 1, 249);
		c.prop("settle", 21.6, y, 248.6, -90, 2);
		c.prop("harbour_book", 23.4, y, 247.6, 0, 3);
		c.prop("candles", 23.4, y + 1.05, 247.5, 0, 1);
		Building.light(c, 23.5, y + 1.4, 248.5, 10);
		c.prop("photos", 21.5, y + 1.4, 249.6, -90, 4);
		c.zone("in.wilds.summit", 21, y, 247, 25, y + 3, 251, true);
		g.again(17, 243, 27, 255);
		g.put("flag_pole", 28.6, 246.6, 0, 3);
		Make.lookAt(g, "summit", 23.4, y, 248.9, 180);
		c.mark("view.6", 29.5, g.feet(29, 249), 249.5, -95);
		Make.find(g, 7, 19.4, 252.8, 200);
		Make.keep(g, 25, 250, 6.0);
	}

	/** A ring of dry stone, a boat for a roof: the herders' night quarters. */
	private static void fold(Ground g) {
		double x = 84;
		double z = 330;
		int y = Make.pad(g, x, z, 8.0, 4.0);

		for (int i = 0; i < 11; i++) {
			if (i == 8) {
				continue;
			}

			double a = Math.toRadians(i * 360.0 / 11);

			// (There the boat lies on its own walls.)
			if (x - Math.sin(a) * 7.0 > 86 && Math.abs(z + Math.cos(a) * 7.0 - 325.5) < 1.5) {
				continue;
			}

			g.put(i == 3 ? "drystone_fallen" : "drystone_4", x - Math.sin(a) * 7.0, z + Math.cos(a) * 7.0, Math.toDegrees(a), i);
			g.take(x - Math.sin(a) * 7.0, z + Math.cos(a) * 7.0, 1.6, 2);
		}

		g.put("hay_stack", 80.6, 326.4, 20, 2);
		g.put("trough", 88.4, 333.4, 60, 1);
		g.put("feed_rack", 80.0, 332.6, 100, 1);
		// A boat on two low walls, one can sleep under it, open to the south-east.
		Canvas c = g.c;
		c.fill(86, y, 324, 91, y + 1, 327, OsmaraBlocks.SHELFSTONE);
		c.clear(87, y, 325, 90, y + 1, 328);
		g.again(86, 324, 91, 327);
		g.c.prop("boat_launch", 88.6, y + 2.0, 325.9, 88, 3);
		Make.lamp(g, "campfire", 85.6, 329.0, 0, 2);
		g.put("bench_wood", 84.0, 327.4, 330, 1);
		g.put("bedroll", 88.8, 326.0, 90, 2);
		g.put("bedroll", 88.9, 327.2, 90, 1);
		g.put("kettle", 86.5, 329.4, 40, 0);
		g.put("canisters", 90.6, 328.6, 0, 1);
		Make.look(g, "fold", 86.4, 328.2, 150);
		Make.find(g, 8, 89.8, 325.6, 90);
		Make.keep(g, x, z, 7.5);
	}

	/** A quarry in the mountain's foot; from the last block somebody woke a giant, and stopped at his knees. */
	private static void quarry(Ground g) {
		Canvas c = g.c;
		int y = 113;
		Canvas.Paint cut = (x, yy, z) -> yy % 4 == 0 ? OsmaraBlocks.SHELFSTONE_BAND.state() : g.random(x / 3, z / 2 + yy, 781) < 0.25 ? OsmaraBlocks.SHELFSTONE_DARK.state() : OsmaraBlocks.SHELFSTONE.state();

		for (int x = 126; x <= 164; x++) {
			for (int z = 30; z <= 56; z++) {
				// Benches four blocks high, one behind the other.
				int back = Math.max(Math.max(0, 40 - z), Math.max(134 - x, x - 157));
				int shelf = back <= 0 ? 0 : back <= 3 ? 4 : back <= 6 ? 8 : 99;
				double was = g.feet(x, z);
				double want = y + shelf;

				if (z > 48 && was < y + 1.0 || want > was) {
					continue;
				}

				int ground = (int) want;

				for (int yy = ground; yy <= was + 1; yy++) {
					c.air(x, yy, z);
				}

				c.set(x, ground - 1, z, g.random(x, z, 782) < 0.35 && shelf == 0 ? OsmaraBlocks.SHELL_GRIT.state() : cut.at(x, ground - 1, z));

				for (int k = 2; k < 6; k++) {
					c.set(x, ground - k, z, cut.at(x, ground - k, z));
				}

				g.raise(x, z, ground - 1);
				g.take(x, z, 2);
			}
		}

		giant(c, y);
		g.again(134, 38, 158, 50);
		c.prop("ladder_leaning", 143.4, y, 48.9, 180, 1);
		c.prop("w_sledge", 151.0, y, 52.2, 80, 4);
		c.prop("crate_open", 139.4, c.ground(139.4, 50.4, (int) y + 1), 50.4, 30, 2);
		// (A level step for its feet, along the foot of the wall.)
		for (int x = 136; x <= 138; x++) {
			c.set(x, y - 2, 48, OsmaraBlocks.SHELL_GRIT.state());
		}

		c.prop("workbench", 137.5, y - 1, 48.45, 0, 3);
		c.prop("rubble_big", 157.0, y, 48.4, 20, 1);
		c.prop("rubble", 148.6, y, 49.4, 70, 2);
		c.prop("w_boulder", 160.2, g.feet(160, 50), 50.4, 20, 6);
		g.put("look_chisel", 141.5, 51.4, 30, 0);
		Make.look(g, "giant", 141.7, 53.0, 180);
		Make.find(g, 9, 136.4, 40.4, 300);
		g.takeBox(130, 34, 162, 56, 2);
	}

	/** He lies on his back along x, his head to the west, a lamp in his folded hands. */
	private static void giant(Canvas c, int y) {
		Canvas.Paint skin = (x, yy, z) -> Blocks.END_STONE.defaultBlockState();
		BlockState rough = OsmaraBlocks.SHELFSTONE.state();
		c.fill(133, y, 40, 158, y, 47, (x, yy, z) -> rough);
		// Head: brow, nose, closed eyes, a beard.
		c.ball(136.5, y + 2.6, 44.0, 2.7, skin);
		c.fill(136, y + 5, 43, 136, y + 5, 44, OsmaraBlocks.MASONRY.slab());
		c.set(135, y + 5, 42, OsmaraBlocks.SHELFSTONE_DARK);
		c.set(135, y + 5, 45, OsmaraBlocks.SHELFSTONE_DARK);
		c.fill(138, y + 3, 42, 139, y + 4, 45, skin);
		// The trunk and the arms along it.
		for (int x = 139; x <= 148; x++) {
			double t = (x - 139) / 9.0;
			double wide = 3.9 - 1.1 * t;
			double high = 3.9 - 0.9 * t;

			for (int z = 38; z <= 49; z++) {
				double q = Math.abs(z + 0.5 - 44.0) / wide;

				if (q < 1.0) {
					c.fill(x, y, z, x, y + (int) Math.round(high * Math.sqrt(1.0 - q * q * 0.8)), z, skin);
				}
			}
		}

		for (int side : new int[] {-1, 1}) {
			double z0 = 44.0 + side * 4.2;
			c.line(140.2, y + 2.6, z0, 144.0, y + 2.2, z0 + side * 0.5, 1.25, skin);
			c.line(144.0, y + 2.4, z0 + side * 0.4, 142.6, y + 4.6, 44.0 + side * 1.2, 1.05, skin);
		}

		c.fill(142, y + 5, 43, 143, y + 5, 44, skin);
		c.prop("lantern", 143.0, y + 6.0, 44.0, 90, 2);
		Building.light(c, 143.0, y + 7.2, 44.0, 13);
		// His legs are still the mountain's.
		for (int x = 148; x <= 158; x++) {
			for (int z = 40; z <= 47; z++) {
				int h = 3 + (x > 152 ? 1 : 0) + (x + z) % 5 / 4;
				c.fill(x, y, z, x, y + h, z, x < 151 && Math.abs(z + 0.5 - 44.0) > 0.6 ? skin : (px, py, pz) -> py % 4 == 0 ? OsmaraBlocks.SHELFSTONE_BAND.state() : rough);
			}
		}
	}
}
