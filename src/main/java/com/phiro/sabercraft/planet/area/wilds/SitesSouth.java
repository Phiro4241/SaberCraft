package com.phiro.sabercraft.planet.area.wilds;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Phase 34: the small places of the south: from the ferry's landing over the orchard and the salt down to the deep. */
final class SitesSouth {
	private SitesSouth() {
	}

	static void build(Ground g) {
		saltfall(g);
		orchard(g);
		small(g);
		labyrinth(g);
		caravan(g);
		crater(g);
		jetty(g);
		boats(g);
		survey(g);
		watch(g);
	}

	/** Salt runs over the cliff like water, all day. Behind it is a room, and in the room somebody practises. */
	private static void saltfall(Ground g) {
		Canvas c = g.c;
		int foot = Make.pad(g, 185.5, 416.5, 5.0, 4.0, 69);
		// The cliff behind it stands upright.
		for (int x = 177; x <= 193; x++) {
			double out = 0.9 * Math.sin(x * 0.9) + 1.3 * Math.pow((x - 185.0) / 7.0, 2);
			int front = (int) Math.round(410.0 - out);

			for (int z = 402; z <= 415; z++) {
				for (int y = foot; y <= 101; y++) {
					if (z <= front) {
						if (c.open(x, y, z)) {
							c.set(x, y, z, Make.LOW.at(x, y, z));
						}
					} else if (Math.abs(x - 185) < 6) {
						c.air(x, y, z);
					}
				}

				if (z > front && Math.abs(x - 185) < 6) {
					c.set(x, foot - 1, z, OsmaraBlocks.SALT);
				}
			}
		}

		for (int i = 0; i < 4; i++) {
			c.prop("w_saltfall", 185.5, foot + i * 8, 411.2, 0, i == 0 ? 0 : 2);
		}


		for (int i = 0; i < 4; i++) {
			c.prop("w_saltfall", 187.6, foot + i * 8, 411.0, 10, i == 0 ? 0 : 2);

			if (i > 0) {
				c.prop("w_saltfall", 183.7, foot + i * 8, 410.9, -8, 3);
			}
		}

		// Its bed on the shelf, down from a pan of old salt.
		Track bed = Track.over(g, 3, 0.4, new double[][] {{190, 401}, {187.6, 403.4}, {186, 406}, {185.5, 409.5}});
		bed.lay(g, 1.3, 1.6, 0.0, (x, z, along, side, kind) -> Math.abs(side) < 2.2 ? OsmaraBlocks.SALT.state() : OsmaraBlocks.SALT_DIRTY.state());
		Make.cover(g, 190, 400.5, 3.6, OsmaraBlocks.SALT.state(), 1001);
		g.again(175, 400, 195, 417);

		for (int i = 0; i < 5; i++) {
			g.put("w_lying", 180.0 + i * 2.7, 416.0 + 2.0 * Noise.hash(i, 1, 1, 1002), i * 70, 3 + 8 * i);
		}

		// Behind it.
		int y = foot + 1;
		Make.passage(g, 183.6, y, 412.0, 183.0, y, 405.0, 1.3, 3.0);
		Make.hollow(g, 183.0, y, 397.5, 8.5, 8.0, 8.0, 4);
		c.fill(174, y - 1, 389, 192, y - 1, 407, (px, py, pz) -> Noise.hash(px / 2, 1, pz / 2, 1003) < 0.4 ? OsmaraBlocks.SALT_DIRTY.state() : OsmaraBlocks.SALT.state());
		// A hole up to the meadow, a drift of loose salt below it.
		int top = g.top(180, 395);

		for (int yy = y + 5; yy <= top + 1; yy++) {
			c.disc(180.5, yy, 395.5, 1.5 + 0.25 * Math.sin(yy * 0.9), Make.AIR);
		}

		g.again(177, 392, 184, 399);
		g.take(180.5, 395.5, 3.0, 2);

		for (int i = 0; i < 4; i++) {
			c.disc(180.5, y + i, 395.5, 3.4 - i * 0.85, (px, py, pz) -> OsmaraBlocks.SOFT_SALT.full());
		}

		c.prop("light_shaft", 180.5, y + 3.0, 395.5, 0, 1);
		Building.light(c, 180, y + 6, 395, 13);
		g.put("w_warning", 183.4, 394.0, 200, 1);
		// Figures cut out of salt: one of them, small, is the giant of the quarry with both his legs.
		c.prop("statue", 187.6, y, 394.0, 60, 1);
		c.prop("statue", 188.2, y, 397.6, 95, 2);
		c.prop("statue_fallen", 185.4, y, 391.6, 20, 1);
		c.prop("salt_heap", 186.0, y, 400.6, 0, 2);
		c.prop("salt_heap", 178.2, y, 401.6, 0, 1);
		c.prop("workbench", 184.6, y, 392.0, 0, 2);
		c.prop("ladder_leaning", 189.6, y, 395.8, 90, 1);
		c.prop("bucket", 186.6, y, 396.0, 0, 1);
		Building.lamp(c, "lantern", 185.8, y, 394.8, 0, 1);
		Building.lamp(c, "lantern", 183.4, y, 402.6, 0, 2);
		c.zone("in.wilds.saltroom", 175, y, 389, 192, y + 9, 407, true);
		Make.lookAt(g, "saltroom", 186.4, y, 395.4, -80);
		Make.look(g, "saltfall", 186.0, 418.4, 180);
		Make.findAt(g, 35, 178.0, y, 398.6, 120);
		Make.keep(g, 185.5, 414, 6.0);
	}

	/** Rows of trees under a crust of salt. A ladder still leans on one of them. */
	private static void orchard(Ground g) {
		double turn = Math.toRadians(12.0);
		int n = 0;

		for (int row = -3; row <= 3; row++) {
			for (int i = -4; i <= 4; i++) {
				double u = i * 4.7;
				double w = row * 5.1;
				double x = 211.0 + u * Math.cos(turn) - w * Math.sin(turn) + 0.7 * (Noise.hash(i, row, 1, 1011) - 0.5);
				double z = 510.0 + u * Math.sin(turn) + w * Math.cos(turn) + 0.7 * (Noise.hash(i, row, 2, 1011) - 0.5);
				float gone = Noise.hash(i, row, 3, 1011);

				if (gone < 0.12 || !g.free(x, z, 1.0, 0) || Math.hypot(x - 206.5, z - 528.5) < 3.5) {
					continue;
				}

				g.put(gone < 0.2 ? "w_tree_fallen" : "w_tree_salt", x, z, 360 * Noise.hash(i, row, 4, 1011), n++);
				g.take(x, z, 1.4, 2);
				Make.cover(g, x, z, 2.1, n % 3 == 0 ? OsmaraBlocks.SALT.state() : OsmaraBlocks.SALT_DIRTY.state(), 1012);
			}
		}

		// What a last day of picking leaves behind.
		g.put("ladder_leaning", 211.6, 506.2, 200, 2);
		g.put("basket", 213.2, 505.4, 0, 1);
		g.put("basket", 214.1, 506.3, 70, 3);
		g.put("crate_stack", 217.0, 512.8, -0.0625, 15, 2);
		g.put("handcart", 203.0, 512.4, 70, 1);
		g.put("scarecrow", 220.4, 504.0, -0.0625, 200, 3);
		double[][] wall = {{191, 500, 80}, {190.3, 505, 84}, {190.6, 516, 96}, {196, 524.5, 190}, {201, 525.6, 188}, {212, 527.6, 192}, {217, 528.4, 188}, {228.6, 520, 100}, {229.6, 515, 98}, {227, 499, 70}};

		for (int i = 0; i < wall.length; i++) {
			if (g.free(wall[i][0], wall[i][1], 1.0, 1)) {
				g.put(i % 4 == 2 ? "drystone_fallen" : "drystone_4", wall[i][0], wall[i][1], wall[i][2], i);
				g.take(wall[i][0], wall[i][1], 1.6, 2);
			}
		}

		Make.look(g, "orchard", 213.0, 507.6, 170);
		Make.find(g, 21, 218.2, 514.0, 250);
		g.takeBox(192, 494, 230, 526, 1);
	}

	/** The town by the sea, as it was, on the shore of a puddle. */
	private static void small(Ground g) {
		double x = 178.0;
		double z = 533.5;
		Make.pad(g, x, z, 5.0, 3.0);

		if (!Shapes.pool(g, x, z, 3.6, 2.6, 5)) {
			return;
		}

		double water = g.feet(x, z);
		int level = (int) Math.floor(water);

		while (!g.c.isAir((int) x, level, (int) z)) {
			level++;
		}

		// Houses along the north shore, on the hill behind them more.
		for (int i = 0; i < 9; i++) {
			double a = Math.toRadians(100.0 + i * 20.0);
			double r = i % 2 == 0 ? 1.0 : 1.22;
			g.put("w_tiny", x - Math.sin(a) * 4.7 * r, z + Math.cos(a) * 3.8 * r, Math.toDegrees(a) + 180.0, i);
		}

		double[][] fleet = {{0.4, 0.3, 40}, {-1.4, 0.8, 100}, {1.8, -0.5, -20}};

		for (int i = 0; i < fleet.length; i++) {
			g.c.prop("toy_boat", x + fleet[i][0], level - 0.14, z + fleet[i][1], (float) fleet[i][2], i);
		}

		g.put("stool", x + 1.0, z + 4.4, 170, 1);
		g.put("lantern", x - 0.4, z + 4.6, 0, 1);
		Building.light(g.c, x - 0.4, g.feet(x, z + 4.6) + 1.0, z + 4.6, 12);
		g.put("tool_rack", x + 3.6, z + 4.4, 200, 2);
		Make.look(g, "small", x + 1.6, z + 5.6, 170);
		Make.find(g, 30, x - 5.0, z + 2.4, 230);
		Make.keep(g, x, z, 6.5);
	}

	/** A garden of dead coral with ways through it that somebody cleared, or that grew so. */
	private static void labyrinth(Ground g) {
		Canvas c = g.c;
		double x = 533.5;
		double z = 514.5;
		int y = Make.pad(g, x, z, 19.5, 6.0, 54);
		double[] rings = {4.4, 8.6, 12.8, 17.0};
		double[] gaps = {30, 200, 140, 0};
		double[][] bars = {{6.5, 100}, {10.7, 170}, {14.9, 70}};
		Noise bend = new Noise(1021);
		OsmaraBlocks.Cube[] of = {OsmaraBlocks.CORAL_ROSE, OsmaraBlocks.CORAL_OCHRE, OsmaraBlocks.CORAL_TEAL};

		for (int xx = 512; xx <= 555; xx++) {
			for (int zz = 493; zz <= 536; zz++) {
				double dx = xx + 0.5 - x;
				double dz = zz + 0.5 - z;
				double real = Math.hypot(dx, dz);
				double d = real + 1.5 * bend.fbm(xx, zz, 11.0, 2);
				double a = Math.toDegrees(Math.atan2(-dx, dz));
				double in = 9.0;

				if (real > 20.0) {
					continue;
				}

				for (int i = 0; i < rings.length; i++) {
					double arc = Math.toRadians(Math.abs(Math.IEEEremainder(a - gaps[i], 360.0))) * rings[i];

					if (arc > 1.7) {
						in = Math.min(in, Math.abs(d - rings[i]) + Math.max(0.0, 2.4 - arc) * 0.6);
					}
				}

				for (double[] bar : bars) {
					if (Math.abs(d - bar[0]) < 2.2) {
						in = Math.min(in, Math.toRadians(Math.abs(Math.IEEEremainder(a - bar[1], 360.0))) * bar[0]);
					}
				}

				boolean floor = in >= 1.0;
				g.cover(xx, zz, real < 4.0 ? OsmaraBlocks.ALGAE_CRUST.state() : g.random(xx, zz, 1022) < 0.3 ? OsmaraBlocks.SHELL_GRIT.state() : OsmaraBlocks.RIPPLE_SAND.state());
				g.take(xx, zz, 2);

				if (floor && in >= 1.7) {
					continue;
				}

				double high = 4.3 + 2.6 * bend.fbm(xx + 90, zz, 7.0, 2) + (d > 14.5 ? 0.8 : 0.0);
				int n = (int) Math.round(high);
				int which = Math.floorMod((int) Math.floor(bend.fbm(xx, zz + 200, 12.0, 2) * 4.0 + 6.0), 3);

				for (int i = 0; i < n; i++) {
					// The foot is rock, the crown reaches over the way.
					boolean here = in < 0.95 + (i >= n - 2 && i > 2 ? 0.55 : 0.0) - (i == 1 || i == 2 ? 0.12 : 0.0);

					if (here) {
						c.set(xx, y + i, zz, i == 0 || g.random(xx * 5 + i, zz, 1023) < 0.12 ? OsmaraBlocks.BARNACLE_STONE : of[which]);
					}
				}
			}
		}

		// Crowns of fans on the walls, shells on the ways: they mark the right turns, for those who look down.
		for (int i = 0; i < 64; i++) {
			double a = Math.toRadians(360.0 * Noise.hash(i, 1, 1, 1024));
			double r = rings[i % 4] + 0.8 * (Noise.hash(i, 2, 1, 1024) - 0.5);
			double px = x - Math.sin(a) * r;
			double pz = z + Math.cos(a) * r;
			int top = c.top((int) Math.floor(px), (int) Math.floor(pz), y + 12);

			if (top > y + 1) {
				c.prop(i % 5 == 0 ? "w_coral" : "w_fan", px, top + 1, pz, i * 47, i);
			}
		}

		double[][] shells = {{2, 14.9}, {-40, 14.9}, {-120, 14.9}, {-190, 14.9}, {-220, 13.0}, {110, 10.7}, {40, 10.7}, {-60, 10.7}, {-150, 10.7}, {-160, 8.4}, {-110, 6.5}, {-30, 6.5}, {20, 6.0}, {30, 4.0}};

		for (int i = 0; i < shells.length; i++) {
			double a = Math.toRadians(shells[i][0]);
			c.prop("shells", x - Math.sin(a) * shells[i][1], y, z + Math.cos(a) * shells[i][1], i * 61, i);
		}

		// The two wrong turns: somebody waited here; somebody is still here.
		at(g, "bedroll", x, z, 84, 14.9, y, 0, 1);
		at(g, "candles", x, z, 91, 14.4, y, 0, 3);
		at(g, "skull", x, z, 155, 10.7, y, 60, 1);
		at(g, "bones", x, z, 150, 11.2, y, 10, 2);
		double a = Math.toRadians(112.0);
		Make.findAt(g, 34, x - Math.sin(a) * 6.5, y, z + Math.cos(a) * 6.5, 200);
		// The middle: water, a light in it, and one step up to the crowns for who can leap.
		c.fill(532, y - 1, 513, 534, y - 1, 515, (px, py, pz) -> Blocks.WATER.defaultBlockState());
		c.fill(532, y - 2, 513, 534, y - 2, 515, OsmaraBlocks.KELPSTONE_LIT);
		c.prop("polyps", 531.0, y, 512.6, 0, 1);
		c.prop("polyps", 535.6, y, 516.2, 0, 3);
		c.prop("w_lily", 535.6, y, 513.0, 0, 2);
		Building.light(c, 533, y + 1, 514, 12);
		Make.findAt(g, 33, 533.5, y, 517.2, 180);
		c.mark("leap.w3", 531.5, c.top(531, 508, y + 12) + 1, 508.5, 180);
		double w = Math.toRadians(180.0);
		int crown = c.top((int) Math.floor(x - Math.sin(w) * 12.8), (int) Math.floor(z + Math.cos(w) * 12.8), y + 12) + 1;
		Make.findAt(g, 40, x - Math.sin(w) * 12.8, crown, z + Math.cos(w) * 12.8, 0);
		Make.look(g, "labyrinth", x + 2.0, z + 21.2, 180);
		Make.lookAt(g, "labyrinth.middle", x - 1.2, y, z + 2.5, 200);
		c.prop("sign_board", x + 2.4, y, z + 19.0, 0, 6);
		g.takeBox(510, 491, 557, 538, 2);
	}

	private static void at(Ground g, String id, double x, double z, double degrees, double r, int y, float yaw, int variant) {
		double a = Math.toRadians(degrees);
		g.c.prop(id, x - Math.sin(a) * r, y, z + Math.cos(a) * r, yaw, variant);
	}

	/** Five sledges in a row on the salt, roped together, sails set. Those who pulled them went to look at something. */
	private static void caravan(Ground g) {
		double ux = 0.8;
		double uz = 0.6;
		double x0 = 274.0;
		double z0 = 604.0;
		double yaw = Math.toDegrees(Math.atan2(-ux, uz));

		for (int i = 0; i < 5; i++) {
			double x = x0 + ux * i * 5.2 + (i == 3 ? 0.9 : 0.0);
			double z = z0 + uz * i * 5.2 - (i == 3 ? 0.7 : 0.0);
			g.put("w_sledge", x, z, yaw + (i == 3 ? 24 : 0), i);
			g.take(x, z, 2.4, 2);

			if (i < 4) {
				double y = g.feet(x, z) + 0.7;
				Building.span(g.c, "span_rope", x + ux * 1.7, y, z + uz * 1.7, x + ux * 3.4, y, z + uz * 3.4, 1);
			}
		}

		// The camp beside it.
		double x = 280.0;
		double z = 615.0;
		g.put("tent", x - 3.0, z + 2.0, 230, 1);
		Make.lamp(g, "campfire", x, z, 0, 3);
		g.put("bedroll", x + 1.8, z + 0.8, 60, 1);
		g.put("bedroll", x + 0.2, z + 2.1, 10, 2);
		g.put("stool", x - 1.6, z - 0.8, 90, 1);
		g.put("cups", x - 0.8, z - 1.4, 0, 1);
		g.put("sacks", x + 4.2, z + 3.6, 40, 2);
		g.put("salt_heap", x + 6.0, z + 5.2, 0, 1);
		g.put("salt_heap", x + 8.2, z + 4.0, 0, 3);

		// Where they went: five pairs of feet in the salt, side by side, towards the middle.
		for (int i = 0; i < 6; i++) {
			g.put("w_lying", x + 7.0 + i * 2.4, z - 6.0 - i * 1.8, -127, 4 + 8 * i);
		}

		g.put("w_kite", 288.6, 607.6, 40, 1);
		Make.look(g, "caravan", x + 1.0, z - 2.0, 200);
		Make.find(g, 37, x0 + ux * 15.6 - 1.4, z0 + uz * 15.6 + 1.8, 120);
		g.take(x, z, 6.0, 2);
	}

	/** What fell here was small. The ground remembers it as large. */
	private static void crater(Ground g) {
		double x = 354.5;
		double z = 720.5;
		Noise rough = new Noise(1031);

		for (int xx = (int) x - 20; xx <= x + 20; xx++) {
			for (int zz = (int) z - 20; zz <= z + 20; zz++) {
				double r = Math.hypot(xx + 0.5 - x, zz + 0.5 - z);
				double d = r + 1.6 * rough.fbm(xx, zz, 7.0, 2);

				if (d > 18.5) {
					continue;
				}

				double form = d < 11.5 ? -5.2 * (1.0 - Math.pow(d / 11.5, 2.4)) + 2.1 * Math.pow(d / 11.5, 6) : 2.1 * Math.pow((18.5 - d) / 7.0, 1.6);
				double t = Math.clamp((18.5 - d) / 6.0, 0.0, 1.0);
				double y = g.feet(xx, zz) * (1.0 - t) + 50.0 * t + form;
				float k = g.random(xx, zz, 1032);
				OsmaraBlocks.Cube top = d < 3.0 ? OsmaraBlocks.ABYSS_STONE : d < 8.0 ? k < 0.55 ? OsmaraBlocks.ABYSS_STONE : k < 0.72 ? OsmaraBlocks.ABYSS_VEIN : OsmaraBlocks.DEEP_SILT
						: d < 12.5 ? k < 0.5 ? OsmaraBlocks.DEEP_SILT : OsmaraBlocks.ABYSS_BAND : k < 0.4 ? OsmaraBlocks.DEEP_SILT : OsmaraBlocks.SEAFLOOR;
				g.lay(xx, zz, y, top.state(), OsmaraBlocks.ABYSS_STONE.state());
				g.take(xx, zz, d < 13.5 ? 2 : 1);
			}
		}

		// Sand that became glass, thrown outwards.
		for (int i = 0; i < 17; i++) {
			double a = Math.toRadians(i * 360.0 / 17 + 9.0 * Noise.hash(i, 1, 1, 1033));
			double r = 7.0 + 5.4 * Noise.hash(i, 2, 1, 1033);
			g.put("w_glass", x - Math.sin(a) * r, z + Math.cos(a) * r, Math.toDegrees(a), i);
		}

		for (int i = 0; i < 12; i++) {
			double a = Math.toRadians(i * 30.0 + 11.0);
			double r = 3.0 + 6.0 * Noise.hash(i, 3, 1, 1033);
			g.put("w_lying", x - Math.sin(a) * r, z + Math.cos(a) * r, i * 40, 7 + 8 * i);
		}

		g.put("rock_small", x, z, 0, 2);
		g.put("candles", x + 0.9, z + 0.5, 0, 4);
		g.put("feathers", x - 0.8, z + 0.6, 40, 2);
		Building.light(g.c, x + 0.9, g.feet(x, z) + 1.2, z + 0.5, 8);
		Make.look(g, "crater", x + 0.6, z + 1.8, 170);
		Make.find(g, 28, x - 4.2, z - 2.4, 300);
	}

	/** A jetty into the fog of the deep. At its end one can fish. */
	private static void jetty(Ground g) {
		Canvas c = g.c;
		int y = 54;
		Canvas.Paint boards = Make.patchy(1041, 4.0, 0.3, OsmaraBlocks.DRIFTWOOD.full(), OsmaraBlocks.BOATWOOD.full());
		// (First the way beside it, so that it does not lie on the boards.)
		Routes.piece(g, new double[] {561.6, 54.0, 741.6}, new double[] {563.5, 54.4, 741.5}, new double[] {573, 58.7, 741.0});
		c.fill(558, y - 1, 741, 561, y - 1, 757, boards);
		c.fill(555, y - 1, 756, 564, y - 1, 764, boards);
		c.clear(558, y, 739, 561, y + 3, 757);

		for (int[] gone : new int[][] {{558, 750}, {559, 750}, {561, 753}, {556, 761}, {564, 758}}) {
			c.air(gone[0], y - 1, gone[1]);
		}

		Building.stilts(c, 558, y - 2, 744, 561, 756, 4, OsmaraBlocks.DRIFTWOOD, Blocks.CRIMSON_STEM.defaultBlockState());
		Building.stilts(c, 555, y - 2, 757, 564, 764, 4, OsmaraBlocks.DRIFTWOOD, Blocks.CRIMSON_STEM.defaultBlockState());
		Building.railing(c, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 0.22, new int[] {558, y, 745}, new int[] {558, y, 756}, new int[] {555, y, 756}, new int[] {555, y, 762});
		Building.railing(c, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 0.3, new int[] {561, y, 747}, new int[] {561, y, 756}, new int[] {564, y, 756}, new int[] {564, y, 763});
		Building.join(c, 554, y - 6, 740, 565, y + 1, 765);
		// A chair, a rod, a line down into the grey, a box for the catch.
		c.prop("chair_wood", 558.0, y, 762.6, 0, 3);
		c.prop("oars", 558.8, y, 763.4, 10, 1);
		Building.span(c, "span_wire", 558.8, y + 1.7, 764.2, 559.4, y - 9.0, 766.6, 1);
		c.prop("fish_crate", 556.6, y, 762.8, 20, 2);
		c.prop("bucket", 559.4, y, 762.0, 0, 3);
		c.prop("bollard_pair", 563.4, y, 759.2, 90, 1);
		c.prop("tide_bell_small", 556.2, y, 757.6, 0, 2);
		c.prop("boat_row", 566.2, y - 6.0, 759.6, 4, 2);
		Building.span(c, "span_rope", 563.4, y + 0.5, 759.2, 566.3, y - 5.15, 757.9, 1);
		Building.span(c, "span_rope", 564.5, y + 0.9, 761.5, 566.1, y - 5.4, 761.3, 1);
		g.again(553, 740, 566, 766);
		c.mark("wilds.fishing", 558.0, y, 761.4, 0);
		c.mark("find.w38", 563.0, y, 763.0, 300);
		g.takeBox(553, 741, 567, 766, 2);

		// A lamp for whoever comes back out of the fog.
		Routes.lampPole(g, 557.0, 744.8, 200, 3);
		Routes.lampPole(g, 562.4, 744.8, 150, 7);
	}

	/** Twelve boats stand on end in a ring. One place is empty. */
	private static void boats(Ground g) {
		double x = 716.5;
		double z = 689.5;
		int y = Make.pad(g, x, z, 11.0, 6.0, 53);
		Make.cover(g, x, z, 10.0, OsmaraBlocks.SHELL_GRIT.state(), 1051);
		Make.ring(g, "w_boat_up", x, z, 9.0, 12, 15, 9);
		double a = Math.toRadians(15.0 + 30.0 * 9);
		double px = x - Math.sin(a) * 9.0;
		double pz = z + Math.cos(a) * 9.0;
		// Where it stood: a groove in the ground that leads away, down to the deep.
		for (int i = 0; i < 22; i++) {
			double qx = px - Math.sin(a) * i * 0.9;
			double qz = pz + Math.cos(a) * i * 0.9;
			g.cover((int) Math.floor(qx), (int) Math.floor(qz), OsmaraBlocks.DEEP_SILT.state());
			g.take(qx, qz, 1.0, 2);
		}

		g.put("lantern", px - 0.6, pz + 0.3, 0, 1);
		Building.light(g.c, px - 0.6, y + 1.0, pz + 0.3, 11);

		for (int i = 0; i < 5; i++) {
			double b = Math.toRadians(40.0 + i * 72.0);
			g.put("bench_stone", x - Math.sin(b) * 5.4, z + Math.cos(b) * 5.4, 40.0 + i * 72.0 + 180.0, i);
		}

		Make.look(g, "boats", px + Math.sin(a) * 1.6, pz - Math.cos(a) * 1.6, 15 + 270);
		Make.find(g, 29, x + 3.4, z - 6.6, 30);
		g.take(x, z, 11.0, 2);
	}

	/** They measured here whether the sea comes back. Every day, for thirty-one years. */
	private static void survey(Ground g) {
		double x = 450.0;
		double z = 703.0;
		Make.pad(g, x, z, 5.5, 4.0);
		g.put("tent", x - 3.6, z + 1.6, 250, 2);
		g.put("w_tripod", x + 2.6, z - 2.2, 200, 1);
		g.put("table_plank", x + 0.6, z + 1.8, 0, 1);
		g.c.prop("desk_things", x + 0.6, g.feet(x, z) + 0.77, z + 1.8, 0, 2);
		g.put("stool", x + 0.6, z + 3.0, 180, 2);
		g.put("chest", x - 1.6, z + 3.6, 20, 2);
		g.put("campfire_off", x - 0.6, z - 1.8, 0, 1);
		g.put("tide_gauge", x + 5.2, z - 5.4, 200, 1);
		g.put("lantern", x + 1.8, z + 1.9, 0, 2);
		Building.light(g.c, x + 1.8, g.feet(x, z) + 1.2, z + 2.0, 10);
		// Pegs in a line with rags, one for each year.
		Track line = Track.over(g, 4, 0.36, new double[][] {{x + 5.0, z - 7.0}, {x + 16.0, z - 14.0}, {x + 30.0, z - 16.0}});

		for (double along = 0; along < line.length; along += 3.2) {
			double[] at = line.beside(along, 0.0);

			if (g.taken(at[0], at[1]) < 2) {
				g.put("w_pole", at[0], at[1], 0, 3 + 4 * (int) along);
				g.take(at[0], at[1], 0.6, 2);
			}
		}

		Make.look(g, "survey", x + 1.4, z + 3.0, 170);
		Make.find(g, 31, x - 3.0, z - 1.6, 200);
		Make.keep(g, x, z, 5.5);
	}

	/** A hut on a rock over the southern flats, a ladder up to it, a chair that looks where nothing comes from. */
	private static void watch(Ground g) {
		Canvas c = g.c;
		int y = Make.pad(g, 259.5, 720.5, 5.5, 2.0, 72);
		int x = 256;
		int z = 716;
		Building.Style s = Building.Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD, 1061);
		Building.storey(c, x, y, z, x + 5, z + 5, s, 3);
		Building.door(c, Building.Door.PLAIN, x + 5, y, z + 3, Direction.EAST, s, 1);
		Building.window(c, Building.Window.SMALL, x + 2, y + 1, z + 5, Direction.SOUTH, s, 2);
		Building.window(c, Building.Window.SMALL, x, y + 1, z + 2, Direction.WEST, s, 3);
		Building.pent(c, x, y + 3, z, x + 5, z + 5, Direction.NORTH, new Building.Roof(OsmaraBlocks.BOATWOOD, (px, py, pz) -> OsmaraBlocks.DRIFTWOOD.full(), OsmaraBlocks.DRIFTWOOD, 1, 0.5, 0.0, 5));
		c.prop("bed_box", x + 1.9, y, z + 1.6, 0, 1);
		c.prop("table_side", x + 3.6, y, z + 4.4, 0, 2);
		c.prop("radio", x + 3.6, y + 0.62, z + 4.4, 180, 1);
		c.prop("look_rota", x + 4.2, y + 1.55, z + 4.995, 180, 0);
		Building.lamp(c, "stove_small", x + 4.4, y, z + 1.4, 0, 1);
		Building.lamp(c, "lantern_hung", x + 3.0, y + 2.9, z + 3.0, 0, 1);
		c.zone("in.wilds.watch", x + 1, y, z + 1, x + 5, y + 3, z + 5, true);
		g.again(254, 714, 264, 724);
		g.put("chair_wood", 263.0, 723.4, -30, 2);
		g.put("telescope", 264.2, 722.4, -40, 1);
		c.mark("view.w5", 262.2, y, 724.4, -30);
		// The ladder on the south side.
		int lx = 259;
		int lz = 731;

		while (g.feet(lx, lz) < y - 8 && lz > 724) {
			lz--;
		}

		int low = g.top(lx, lz + 2) + 1;
		c.clear(lx - 1, low, lz + 1, lx + 1, y + 2, lz + 2);
		c.fill(lx - 1, low - 1, lz, lx + 1, y - 1, lz, Make.LOW);
		c.clear(lx - 1, y, 724, lx + 1, y + 2, lz + 1);

		for (int zz = 724; zz <= lz; zz++) {
			c.fill(lx - 1, y - 2, zz, lx + 1, y - 1, zz, Make.LOW);
		}

		Building.ladder(c, lx, low, lz + 1, Direction.SOUTH, y - 1);
		g.again(lx - 2, 723, lx + 3, lz + 4);
		g.take(259, 730, 4.0, 2);
		Building.lamp(c, "lamp_crook", 261.5, y, 725.5, 200, 1);
		Make.lookAt(g, "watch", x + 3.0, y, z + 3.4, 0);
		Make.findAt(g, 32, x + 1.6, y, z + 4.2, 120);
		Make.keep(g, 259, 720, 7.0);
	}
}
