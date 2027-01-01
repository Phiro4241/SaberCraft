package com.phiro.sabercraft.planet.area.ribs;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/** Phase 34: whoever lives with the bones: the hunters' camp, the garden with the young one, the hunting ground, the lookout on the back. */
final class Hunters {
	private Hunters() {
	}

	static void build(Canvas c) {
		camp(c);
		garden(c);
		den(c);
		lookout(c);
		fins(c);
		hollow(c);
		litter(c);
	}

	/** The ground itself, whatever stands over it (tents are solid too). */
	private static double y(Canvas c, double x, double z) {
		int xx = (int) Math.floor(x);
		int zz = (int) Math.floor(z);
		int y = 58;

		while (y > 30 && (c.open(xx, y, zz) || c.get(xx, y, zz).is(Blocks.BARRIER))) {
			y--;
		}

		return c.ground(x, z, y);
	}

	private static void prop(Canvas c, String id, double x, double z, double yaw, int variant) {
		c.prop(id, x, y(c, x, z), z, (float) yaw, variant);
	}

	/** A little sunk in: where the ground falls away under a part of its foot. */
	private static void sunk(Canvas c, String id, double x, double z, double down, double yaw, int variant) {
		c.prop(id, x, y(c, x, z) - down, z, (float) yaw, variant);
	}

	private static void lamp(Canvas c, String id, double x, double z, double yaw, int variant) {
		Building.lamp(c, id, x, y(c, x, z), z, (float) yaw, variant);
	}

	/** A burning lamp post with its light. */
	private static void post(Canvas c, double x, double y, double z, float yaw, int variant) {
		double a = Math.toRadians(yaw);
		Building.light(c, x - Math.sin(a) * 0.8, y + 2.3, z + Math.cos(a) * 0.8, 13);
		c.prop("ribs_post", x, y, z, yaw, variant);
	}

	/** Levels a round place to the valley's floor, sand and grit; its edge runs out. */
	private static void level(Canvas c, double cx, double cz, double r, int feet, int seed) {
		Noise noise = new Noise(seed);

		for (int x = (int) (cx - r - 6); x <= cx + r + 6; x++) {
			for (int z = (int) (cz - r - 6); z <= cz + r + 6; z++) {
				double d = Math.hypot(x + 0.5 - cx, z + 0.5 - cz) - r + noise.at(x * 0.2, z * 0.2) * 1.2;
				int top = c.top(x, z);
				int most = feet - 1 + (int) Math.max(0.0, d * 1.1);

				if (d < 5.0 && top > most && top < 60) {
					for (int y = most + 1; y <= top + 3; y++) {
						if (!c.get(x, y, z).is(Blocks.BARRIER)) {
							c.air(x, y, z);
						}
					}

					c.set(x, most, z, noise.at(x * 0.15, z * 0.15 + 40) > 0.15 ? OsmaraBlocks.SHELL_GRIT : OsmaraBlocks.RIPPLE_SAND);
				} else if (d < 0.0 && top < feet - 1 && top > feet - 6) {
					c.fill(x, top + 1, z, x, feet - 1, z, OsmaraBlocks.RIPPLE_SAND);
				}
			}
		}
	}

	// --- The camp ----------------------------------------------------------------------------------------------

	/** East of the pass, in the lee of the great ribs: two tents, a roof to work under, a fire, what they brought home. */
	private static void camp(Canvas c) {
		level(c, 632.0, 615.0, 9.5, 44, 5531);
		sunk(c, "ribs_tent", 639.4, 609.6, 0.19, 38, 0);
		prop(c, "ribs_tent", 627.6, 606.4, -20, 1);
		prop(c, "ribs_tarp", 640.6, 618.4, 82, 1);
		lamp(c, "campfire", 631.5, 614.0, 0, 1);
		prop(c, "ribs_tripod", 631.5, 614.0, 20, 0);
		// Seats round the fire: a jaw, a vertebra, a trunk.
		prop(c, "driftwood_big", 628.6, 614.4, 96, 1);
		Bones.put(c, 632.0, y(c, 632.0, 611.4), 611.4, 88, 4, 0, 3, 3);
		prop(c, "stool", 634.2, 615.6, 0, 1);
		prop(c, "cushions", 634.0, 612.8, 40, 2);
		c.mark("ribs.fire.seat", 628.7, y(c, 628.7, 614.4), 614.4, -96);
		// In the tent of the oldest.
		prop(c, "bedroll", 640.2, 608.0, 38, 0);
		prop(c, "bedroll", 638.6, 607.6, 44, 1);
		prop(c, "chest", 641.0, 610.0, -52, 2);
		lamp(c, "candles", 639.3, 609.0, 0, 0);
		prop(c, "rug_round", 639.2, 610.2, 38, 1);
		// In the other one.
		prop(c, "bedroll", 627.0, 604.8, -20, 2);
		prop(c, "bedroll", 628.4, 605.2, -14, 0);
		prop(c, "doll", 627.7, 604.6, -30, 2);
		prop(c, "basket", 626.6, 606.8, 0, 1);
		lamp(c, "lantern", 628.6, 606.6, 0, 2);
		// Work: hides, a bench, tools, a smoke rack.
		sunk(c, "workbench", 640.4, 618.2, 0.0625, 82, 1);
		lamp(c, "lantern", 641.0, 619.6, 0, 0);
		sunk(c, "barrel_open", 642.0, 616.6, 0.0625, 0, 1);
		prop(c, "crate_long", 639.0, 620.4, 10, 1);
		prop(c, "ribs_rack", 636.4, 622.0, 170, 0);
		prop(c, "ribs_rack", 633.4, 622.8, 184, 1);
		prop(c, "ribs_rack", 630.3, 622.4, 196, 2);
		prop(c, "smoke_rack", 623.8, 612.4, 80, 1);
		sunk(c, "fish_rack", 623.2, 608.4, 0.31, 70, 0);
		prop(c, "bucket", 625.0, 611.0, 0, 0);
		prop(c, "sacks", 635.8, 606.6, 10, 1);
		// Trophies along the way in, the great sign at the gate.
		prop(c, "ribs_totem", 622.6, 618.6, -100, 1);
		prop(c, "ribs_trophy", 624.4, 621.4, 200, 0);
		prop(c, "ribs_trophy", 621.6, 614.6, -80, 1);
		prop(c, "ribs_trophy", 643.4, 613.6, 70, 2);
		prop(c, "ribs_trophy", 635.0, 604.6, 12, 3);
		prop(c, "ribs_tally", 625.6, 615.0, -96, 0);
		prop(c, "skull", 636.6, 619.8, 140, 2);
		// A wall of ribs against the wind from the pass.
		for (int i = 0; i < 9; i++) {
			double a = Math.toRadians(-160 + i * 17.5);
			double x = 632.5 + Math.cos(a) * 13.6;
			double z = 613.5 + Math.sin(a) * 13.6;

			if (c.open((int) Math.floor(x), (int) Math.floor(y(c, x, z)), (int) Math.floor(z))) {
				prop(c, "bone_rib", x, z, Math.toDegrees(Math.atan2(-(632.5 - x), 613.5 - z)), i);
			}
		}

		Building.pole(c, 631.0, 49.4, 624.6);
		Building.pole(c, 641.2, 47.0, 622.8);
		Building.pole(c, 646.0, 46.8, 618.8);
		Building.span(c, "span_flags", 622.6, 48.6, 618.6, 631.0, 49.4, 624.6, 5);
		Building.span(c, "span_nets", 641.2, 47.0, 622.8, 646.0, 46.8, 618.8, 1);
		post(c, 627.0, y(c, 627.0, 619.4), 619.4, -140, 0);
		post(c, 636.4, y(c, 636.4, 612.6), 612.6, 130, 1);
		c.mark("ribs.idle.1", 634.5, y(c, 634.5, 618.5), 618.5, 60);
		c.mark("ribs.idle.2", 625.5, y(c, 625.5, 609.5), 609.5, 90);
		c.mark("ribs.work", 639.5, y(c, 639.5, 618.5), 618.5, -98);
		c.zone("ribs.camp", 620, 40, 602, 646, 56, 626, false);
	}

	// --- The garden --------------------------------------------------------------------------------------------

	/** By the great one's tail lies a small one, and somebody still puts shells and lights round it. */
	private static void garden(Canvas c) {
		level(c, 640.5, 671.0, 11.0, 44, 5532);
		double cx = 641.0;
		double cz = 673.6;
		prop(c, "ribs_calf", cx, cz, 0, 0);
		// A ring of white stones, shells, small lights; paths of grit.
		for (int i = 0; i < 26; i++) {
			double a = Math.PI * 2 * i / 26 + 0.1;
			double r = 6.4 + 0.3 * Math.sin(i * 3.0);
			double x = cx + Math.cos(a) * r;
			double z = cz + Math.sin(a) * r;

			if (i % 26 == 19 || i % 26 == 20) {
				continue;
			}

			if (i % 5 == 0) {
				Building.lamp(c, "candles", x, y(c, x, z), z, i * 30, i % 3);
			} else if (i % 5 == 2) {
				prop(c, "shells", x, z, i * 41, i);
			} else {
				prop(c, "rock_small", x, z, i * 67, i);
			}
		}

		// Round about, each in its own bed: what else the sea left behind.
		double[][] beds = {{630.4, 666.4, 0, 20}, {632.0, 677.4, 1, 70}, {637.4, 662.4, 2, -30}, {646.6, 661.8, 3, 100}, {651.0, 669.4, 0, 0}, {650.4, 679.0, 2, 160}, {642.6, 682.6, 1, -50}, {633.4, 683.4, 3, 30}};

		for (int i = 0; i < beds.length; i++) {
			double[] b = beds[i];
			prop(c, "ribs_beast", b[0], b[1], b[3], (int) b[2] + 4 * i);
			prop(c, i % 3 == 0 ? "tuft_flower" : i % 3 == 1 ? "lichen" : "tuft", b[0] + 1.9, b[1] + 0.6, i * 50, i);

			if (i % 2 == 0) {
				prop(c, "ribs_glow", b[0] - 1.8, b[1] - 1.2, i * 30, i);
				Building.light(c, b[0] - 1.8, y(c, b[0] - 1.8, b[1] - 1.2) + 1.0, b[1] - 1.2, 6);
			}
		}

		// Bones set upright like young trees, things tied to them.
		double[][] trees = {{634.6, 670.0, 4}, {648.0, 675.8, 5}, {645.6, 665.6, 4}, {636.4, 680.0, 5}, {629.0, 672.4, 3}};

		for (int i = 0; i < trees.length; i++) {
			double[] t = trees[i];
			Bones.put(c, t[0], y(c, t[0], t[1]), t[1], i * 73, (int) t[2], 5, 1, i + 20);
		}

		Building.span(c, "span_flags", 634.6, 47.2, 670.0, 645.6, 47.2, 665.6, 7);
		c.prop("ribs_chime", 645.55, 46.2, 665.6, 0, 3);
		c.prop("ribs_chime", 634.9, 46.2, 670.2, 0, 7);
		prop(c, "ribs_tally", 639.4, 665.0, 20, 2);
		prop(c, "bench_stone", 641.0, 665.4, 0, 0);
		prop(c, "toy_boat", 637.0, 675.8, 30, 4);
		prop(c, "doll", 636.6, 675.2, -60, 1);
		c.mark("ribs.garden.seat", 641.0, y(c, 641.0, 665.4), 665.4, 0);
		c.mark("ribs.calf", 635.5, y(c, 635.5, 673.5), 673.5, -90);
	}

	// --- The hunting ground ------------------------------------------------------------------------------------

	private static final double DEN_X = 600.5;
	private static final double DEN_Z = 684.5;

	/** A round of trodden sand 30 wide between leaning bones, six posts with dead lamps, the hole where it comes from. */
	private static void den(Canvas c) {
		level(c, DEN_X, DEN_Z, 15.0, 44, 5533);

		for (int x = 584; x <= 617; x++) {
			for (int z = 668; z <= 701; z++) {
				double d = Math.hypot(x + 0.5 - DEN_X, z + 0.5 - DEN_Z);
				float h = Noise.hash(x, 1, z, 389);

				if (d < 14.5 && c.top(x, z) == 43) {
					double a = Math.atan2(z + 0.5 - DEN_Z, x + 0.5 - DEN_X);
					// Trodden in rings, claw marks across.
					boolean ring = Math.sin(d * 1.5 + Math.sin(a * 3) * 1.4) > 0.35;
					c.set(x, 43, z, d < 3.4 ? OsmaraBlocks.DRIED_MUD.state() : ring ? OsmaraBlocks.SHELL_GRIT.state() : h < 0.12F ? OsmaraBlocks.SEAFLOOR.state() : OsmaraBlocks.RIPPLE_SAND.state());
				}
			}
		}

		// The hole in the southern slope.
		for (int x = 594; x <= 608; x++) {
			for (int z = 698; z <= 712; z++) {
				for (int y = 43; y <= 52; y++) {
					double d = Math.hypot(Math.hypot((x + 0.5 - 601.0) / 4.4, (y - 43.6) / 5.0), Math.max(0.0, (z - 703.0) / 7.5)) + (Noise.hash(x, y, z, 390) - 0.5) * 0.12;

					if (d < 1.0) {
						if (y >= 44) {
							c.air(x, y, z);
						} else {
							c.set(x, y, z, Noise.hash(x, 7, z, 391) < 0.5F ? OsmaraBlocks.DRIED_MUD : OsmaraBlocks.SHELL_GRIT);
						}
					} else if (d < 1.4 && !c.isAir(x, y, z)) {
						c.set(x, y, z, Noise.hash(x, y, z, 391) < 0.3F ? OsmaraBlocks.SHELFSTONE.state() : OsmaraBlocks.SHELFSTONE_DARK.state());
					}
				}
			}
		}

		c.prop("ribs_nest", 601.2, c.ground(601.2, 705.4, 46), 705.4, 0, 0);
		Bones.put(c, 595.8, 44, 700.6, 100, 5, 4, 2, 41);
		Bones.put(c, 606.8, 44, 700.8, -100, 5, 4, 2, 42);
		Bones.put(c, 597.2, 44, 701.8, 120, 4, 3, 2, 43);

		// Bones lean inwards all round; gaps to the north, the east and the west.
		for (int i = 0; i < 34; i++) {
			double a = Math.PI * 2 * i / 34;
			double deg = Math.toDegrees(a);

			if (Math.abs(deg - 270) < 16 || Math.abs(deg - 90) < 20 || Math.abs(deg - 180) < 9 || deg < 9 || deg > 351) {
				continue;
			}

			double r = 15.6 + Noise.hash(i, 1, 1, 392) * 1.2;
			double x = DEN_X + Math.cos(a) * r;
			double z = DEN_Z + Math.sin(a) * r;
			double at = c.ground(x, z, 50);

			if (i % 3 == 0) {
				c.prop("rock_big", x, at - 0.3, z, i * 40, i);
			} else {
				Bones.put(c, x, at, z, deg + 90 + (Noise.hash(i, 2, 1, 392) - 0.5) * 50, 2 + (int) (Noise.hash(i, 3, 1, 392) * 4), 3 + i % 3, 1 + i % 2, i + 60);
			}
		}

		// The posts: dark until somebody lights them (each an overlay of its own).
		for (int i = 0; i < 6; i++) {
			double a = Math.toRadians(i * 60);
			double x = Math.floor(DEN_X + Math.cos(a) * 12.0) + 0.5;
			double z = Math.floor(DEN_Z + Math.sin(a) * 12.0) + 0.5;
			float yaw = (float) Math.toDegrees(Math.atan2(-(DEN_X - x), DEN_Z - z));
			double at = c.ground(x, z, 47);
			c.prop("ribs_post_off", x, at, z, yaw, i);
			int n = i;
			c.overlay("ribs.den.lamp." + (i + 1), () -> post(c, x, at, z, yaw, n));
			double fx = -Math.sin(Math.toRadians(yaw));
			double fz = Math.cos(Math.toRadians(yaw));
			c.mark("ribs.den.lamp." + (i + 1), x + fx * 1.5, c.ground(x + fx * 1.5, z + fz * 1.5, 47), z + fz * 1.5, yaw + 180);
		}

		c.prop("bones", 593.4, 44, 690.6, 30, 0);
		c.prop("skull", 607.4, 44, 677.6, 200, 3);
		c.prop("bones", 608.8, 44, 689.4, 110, 2);
		c.prop("boat_row_broken", 590.4, 44, 679.4, 50, 0);
		c.prop("ribs_beast", 610.6, 44, 683.8, 80, 3);
		prop(c, "ribs_totem", 604.8, 667.4, 180, 2);
		prop(c, "ribs_trophy", 596.6, 667.6, 170, 1);
		c.mark("ribs.den.hole", 601.5, c.ground(601.5, 701.5, 46), 701.5, 180);
		c.mark("ribs.den.edge", 600.5, c.ground(600.5, 668.5, 47), 668.5, 0);
		c.zone("ribs.den", 585, 40, 669, 616, 60, 706, false);
	}

	// --- The lookout -------------------------------------------------------------------------------------------

	/** A floor of planks on the highest vertebrae: a seat, a lamp, a horn; planks lead up from the tail. */
	private static void lookout(Canvas c) {
		Bones.walk(c);
		Vec3 mid = Leviathan.spine(Bones.TOP);
		int cx = (int) Math.floor(mid.x);
		int cz = (int) Math.floor(mid.z);
		double y = Bones.walkHeight(Bones.TOP + 1.0);
		int floor = (int) Math.floor(y);

		// (Its floor is a slab that meets the planks.)
		for (int x = cx - 3; x <= cx + 2; x++) {
			for (int z = cz - 3; z <= cz + 2; z++) {
				boolean corner = (x == cx - 3 || x == cx + 2) && (z == cz - 3 || z == cz + 2);

				if (corner) {
					continue;
				}

				for (int k = floor - 1; k < floor + 5; k++) {
					if (c.get(x, k, z).is(Blocks.BARRIER)) {
						c.air(x, k, z);
					}
				}

				c.set(x, floor - 1, z, Noise.hash(x, 1, z, 393) < 0.25F ? OsmaraBlocks.BOATWOOD.full() : OsmaraBlocks.DRIFTWOOD.full());
			}
		}

		for (int[] p : new int[][] {{cx - 3, cz - 2}, {cx + 2, cz - 2}, {cx - 3, cz + 1}, {cx + 2, cz + 1}}) {
			for (int k = floor - 2; k > floor - 4; k--) {
				if (c.open(p[0], k, p[1])) {
					c.set(p[0], k, p[1], OsmaraBlocks.DRIFTWOOD.fence);
				}
			}
		}

		c.solid(new AABB(cx - 3, floor - 0.02, cz - 3, cx - 2, floor, cz - 2));
		post(c, cx - 1.6, floor, cz - 1.6, -40, 5);
		c.prop("bench_wood", cx + 1.4, floor, cz - 1.7, 40, 0);
		c.prop("flag_pole", cx + 1.6, floor, cz + 1.4, 20, 1);
		c.prop("ribs_tally", cx - 2.2, floor, cz + 0.8, -70, 4);
		c.prop("basket", cx + 0.2, floor, cz - 2.2, 10, 3);
		c.mark("view.4", cx + 0.5, floor, cz + 0.5, -30);
		c.mark("view.4.seat", cx + 1.4, floor, cz - 1.7, 40);
		// Down at the tail: where the planks begin.
		Vec3 low = Bones.walk(Bones.walkEnd() + 1.6, Bones.WALK_SIDE);
		Building.lamp(c, "cairn_lamp", low.x + 2.2, c.ground(low.x + 2.2, low.z + 1.6, 48), low.z + 1.6, 0, 1);
		c.mark("ribs.climb", Math.floor(low.x) + 0.5, c.ground(Math.floor(low.x) + 0.5, Math.floor(low.z) + 0.5, 48), Math.floor(low.z) + 0.5, 120);
		// Strings of bones between the great ribs: at night they knock together.
		for (int i = 0; i < 5; i++) {
			double along = Leviathan.ribAt(2 + i * 2) + 0.4;
			Vec3 a = Leviathan.spine(along);
			Vec3 r = Leviathan.right(along).scale(i % 2 == 0 ? 2.4 : -2.4);
			double top = a.y - 2.6;
			c.prop("ribs_chime", a.x + r.x, top - 1.0, a.z + r.z, i * 30, i);
			Building.span(c, "span_rope", a.x + r.x * 0.3, a.y - 0.7, a.z + r.z * 0.3, a.x + r.x, top + 0.02, a.z + r.z, 0);
		}
	}

	// --- Fins --------------------------------------------------------------------------------------------------

	/** The great fins: an upper arm from the shoulder down, then five long fingers fanned out on the sand. */
	private static void fins(Canvas c) {
		fin(c, 1, 597.0, 624.4, -148.0);
		fin(c, 2, 571.0, 646.0, 62.0);
	}

	private static void fin(Canvas c, int n, double x, double z, double yaw) {
		double a = Math.toRadians(yaw);
		double fx = -Math.sin(a);
		double fz = Math.cos(a);
		// The arm, half in the sand, leaning on the shoulder.
		Bones.put(c, x - fx * 3.4, y(c, x - fx * 3.4, z - fz * 3.4) - 0.1, z - fz * 3.4, yaw + 4, 6, 0, 3, n);
		Bones.put(c, x - fx * 3.0 + fz * 0.9, y(c, x - fx * 3.0, z - fz * 3.0) - 0.1, z - fz * 3.0 - fx * 0.9, yaw - 5, 5, 0, 3, n + 5);

		for (int f = 0; f < 5; f++) {
			double turn = (f - 2) * 15.0;
			double reach = 0.8;
			int joints = f == 2 ? 5 : f == 0 || f == 4 ? 3 : 4;

			for (int j = 0; j < joints; j++) {
				int length = Math.max(0, 4 - j - (f == 0 || f == 4 ? 1 : 0));
				double l = Bones.LENGTHS[length];
				double b = Math.toRadians(yaw + turn + j * (f - 2) * 3.0);
				double m = reach + l / 2;
				double px = x - Math.sin(b) * m;
				double pz = z + Math.cos(b) * m;
				reach += l + 0.18;

				if (Noise.hash(f, j, n, 394) < 0.08) {
					continue;
				}

				Bones.put(c, px, y(c, px, pz) - 0.06, pz, Math.toDegrees(b), length, 0, j < 2 ? 2 : 1, f * 7 + j + n * 50);
			}
		}
	}

	// --- Under the ground --------------------------------------------------------------------------------------

	/** The hollow with the pool, the tunnels: living light (never brighter than 8), whoever came before. */
	private static void hollow(Canvas c) {
		double px = 561.5;
		double pz = 632.0;

		// (Dim everywhere rather than bright somewhere.)
		for (int x = 554; x <= 626; x++) {
			for (int z = 610; z <= 666; z++) {
				for (int y = 34; y <= 42; y++) {
					if (Math.floorMod(x, 3) == 0 && Math.floorMod(z, 3) == 0 && y % 3 == 2 && c.isAir(x, y, z) && c.top(x, z) > y + 1) {
						Building.light(c, x + 0.5, y, z + 0.5, x < 576 ? 8 : 7);
					}
				}
			}
		}

		for (int y = 37; y < 58; y++) {
			if (!c.open((int) px, y + 1, (int) pz) && c.open((int) px, y, (int) pz)) {
				c.prop("ribs_caustic", px, y, pz, 0, 0);
				break;
			}
		}

		double[][] glows = {{566.6, 624.2, 0}, {570.8, 626.6, 1}, {571.4, 631.4, 5}, {565.4, 637.4, 3}, {558.6, 626.6, 2}, {557.4, 635.6, 4}, {563.0, 624.6, 6}, {568.0, 620.0, 7}, {570.9, 614.8, 8},
				{577.4, 637.4, 9}, {584.6, 640.2, 10}, {591.0, 640.6, 11}, {597.6, 644.2, 0}, {602.4, 645.0, 13}, {608.4, 649.8, 14}, {614.0, 654.6, 1}, {619.6, 659.0, 16}, {602.4, 633.2, 17}, {608.6, 626.4, 18},
				{613.4, 622.6, 7}};

		for (int i = 0; i < glows.length; i++) {
			double y = c.ground(glows[i][0], glows[i][1], 41);

			if (y > 30 && y < 43 && c.open((int) Math.floor(glows[i][0]), (int) Math.floor(y), (int) Math.floor(glows[i][1]))) {
				c.prop("ribs_glow", glows[i][0], y, glows[i][1], i * 40, (int) glows[i][2]);

				if (i % 5 != 4) {
					Building.light(c, glows[i][0], y + 1.0, glows[i][1], 8);
				}
			}
		}

		// Specks on the walls: wherever one stands before a wall.
		int n = 0;

		for (int x = 554; x <= 626; x += 2) {
			for (int z = 612; z <= 666; z += 2) {
				for (int y = 34; y <= 41; y++) {
					if (!c.isAir(x, y, z) || Noise.hash(x, y, z, 395) > (x < 576 ? 0.16F : 0.10F)) {
						continue;
					}

					for (Direction d : Direction.Plane.HORIZONTAL) {
						if (!c.isAir(x + d.getStepX(), y, z + d.getStepZ()) && !c.open(x + d.getStepX(), y, z + d.getStepZ()) && n < 34) {
							c.prop("ribs_dots", x + 0.5, y, z + 0.5, Building.yaw(d.getOpposite()), n++);
							break;
						}
					}
				}
			}
		}

		// By the water: a camp of one, long ago; bowls, a scratched wall; bones that fell from above.
		c.prop("bedroll", 568.4, c.ground(568.4, 629.0, 38), 629.0, 100, 1);
		c.prop("lantern_off", 567.4, c.ground(567.4, 628.2, 38), 628.2, 0, 1);
		c.prop("books_stack", 568.6, c.ground(568.6, 627.6, 38), 627.6, 30, 1);
		c.prop("kettle", 566.8, c.ground(566.8, 629.6, 38), 629.6, 0, 2);
		c.prop("shells", 565.4, c.ground(565.4, 634.6, 38), 634.6, 0, 3);
		c.prop("ribs_tally", 569.6, c.ground(569.6, 635.2, 38), 635.2, 130, 5);
		c.prop("shell_big", 558.8, c.ground(558.8, 628.6, 38), 628.6, 130, 1);
		c.prop("ribs_beast", 596.8, c.ground(596.8, 642.0, 39), 642.0, 40, 1);
		c.prop("lantern_off", 598.4, c.ground(598.4, 640.8, 39), 640.8, 0, 2);
		c.prop("crate_open", 594.6, c.ground(594.6, 644.0, 39), 644.0, 20, 5);
		Building.lamp(c, "candles", 597.4, c.ground(597.4, 640.0, 39), 640.0, 0, 1);

		for (double[] b : new double[][] {{570.2, 616.6, 3, 40}, {566.0, 622.0, 4, 120}, {580.2, 638.0, 3, 70}, {606.0, 646.6, 3, 20}, {605.4, 630.2, 2, 80}, {617.4, 657.0, 4, 140}}) {
			double y = c.ground(b[0], b[1], 41);
			c.prop("ribs_bone", b[0], y, b[1], (float) b[3], Bones.code((int) b[2], 0, 1, (int) b[3]));
		}
	}

	// --- The rest ----------------------------------------------------------------------------------------------

	private static void litter(Canvas c) {
		String[] things = {"ribs_bone", "bones", "rock_small", "tuft", "rock_cluster", "ribs_bone", "shells", "shrub_dry", "skull", "driftwood", "tuft", "bone_rib", "ribs_bone", "rock_big", "lichen", "tuft_flower"};

		for (int i = 0; i < 24; i++) {
			for (int j = 0; j < 22; j++) {
				double x = 528.0 + i * 6.6 + Noise.hash(i, 1, j, 396) * 5.4;
				double z = 570.0 + j * 7.0 + Noise.hash(i, 2, j, 396) * 5.6;
				float h = Noise.hash(i, 3, j, 396);
				int top = c.top((int) Math.floor(x), (int) Math.floor(z));

				if (h > 0.62F || top > 56 || top < 40 || Math.hypot(x - DEN_X, z - DEN_Z) < 15.0 || Math.hypot(x - 632, z - 614) < 12.0 || Math.hypot(x - 641, z - 673) < 12.0
						|| Math.abs(x - 571) < 10 && z > 588 && z < 622) {
					continue;
				}

				String id = things[(int) (h / 0.62F * things.length)];
				double y = c.ground(x, z, 58);

				if (y > top + 1.9) {
					continue;
				}

				if (id.equals("ribs_bone")) {
					int length = 1 + (int) (Noise.hash(i, 4, j, 396) * 5.0);
					Bones.put(c, x, y, z, h * 2000, length, h * 97 % 1 < 0.3 ? 3 + j % 3 : 0, length > 3 ? 2 : 1, i * 30 + j);
				} else {
					c.prop(id, x, y, z, h * 3000, (int) (h * 9000));
				}
			}
		}
	}
}
