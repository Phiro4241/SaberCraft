package com.phiro.sabercraft.planet.area.trench;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the old people's halls in the eastern rock of the Trench. A gate in the forest's wall; a round hall with five
 * sing-stones under a dome; a long hall with a broken vault, a doorway whose lintel gives way and a chasm with three piers that
 * rise when something heavy is pushed onto them; a hall of dark water where mirrors turn light into bridges; passages and side
 * chambers between them. What is behind it: {@link Arena}.
 */
final class Ruins {
	/** The feet in all three halls. */
	static final int Y = 24;
	static final double HX = 702.5;
	static final double HZ = 268.5;
	private static final double ROUND = 11.0;

	private static final BlockState STONE = OsmaraBlocks.CHOIR_STONE.state();
	private static final BlockState RELIEF = OsmaraBlocks.CHOIR_RELIEF.state();
	private static final BlockState PILLAR = OsmaraBlocks.CHOIR_PILLAR.state();
	private static final BlockState SLAB = OsmaraBlocks.CHOIR.slab();
	static final Canvas.Paint FLOOR = Canvas.worn(81, 0.14F, OsmaraBlocks.CHOIR_FLOOR, OsmaraBlocks.CHOIR_STONE, OsmaraBlocks.CHOIR_FLOOR, OsmaraBlocks.ABYSS_STONE);
	/** Masonry with bands of relief, here and there the rock looks out. */
	static final Canvas.Paint WALL = (x, y, z) -> {
		if (Rock.cloud(x * 2.0 + z, y * 2.6 + z * 0.7, 9.0) > 0.42) {
			return Rock.stone(x, y, z);
		}

		return Math.floorMod(y - Y, 6) == 5 ? RELIEF : STONE;
	};

	private Ruins() {
	}

	static void build(Canvas c) {
		gate(c);
		round(c);
		passage(c);
		nave(c);
		water(c);
		c.zone("in.ruin", 681, 20, 254, 716, 46, 284, true);
		c.zone("in.ruin", 706, 6, 235, 744, 46, 311, true);
		c.zone("in.ruin", 729, 12, 307, 768, 46, 366, true);
	}

	/** The free height over a place. */
	@FunctionalInterface
	interface Top {
		double at(int x, int z);
	}

	/** A room built into the rock: floor, walls and vault of masonry two thick, empty inside; the feet at y. */
	static void hall(Canvas c, int x0, int z0, int x1, int z1, int y, Top top) {
		for (int x = x0 - 2; x <= x1 + 2; x++) {
			for (int z = z0 - 2; z <= z1 + 2; z++) {
				boolean in = x >= x0 && x <= x1 && z >= z0 && z <= z1;
				int high = (int) Math.floor(top.at(Math.clamp(x, x0, x1), Math.clamp(z, z0, z1)));

				for (int yy = y - 2; yy < y + high + 2; yy++) {
					if (in && yy >= y && yy < y + high) {
						if (!c.isAir(x, yy, z)) {
							c.air(x, yy, z);
						}
					} else {
						c.set(x, yy, z, yy == y - 1 && in ? FLOOR.at(x, yy, z) : WALL.at(x, yy, z));
					}
				}
			}
		}
	}

	/** Half pillars along the walls that look along an axis: at every {@code every}-th cell, h high. */
	private static void pilaster(Canvas c, int x, int y, int z, int h) {
		c.fill(x, y, z, x, y + h - 1, z, PILLAR);
		c.set(x, y, z, STONE);
		c.set(x, y + h, z, RELIEF);
	}

	/** Dust and silt in drifts on the floor of a room. */
	private static void dust(Canvas c, int x0, int z0, int x1, int z1, int y, double share, int seed) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				double p = Rock.cloud(x + seed * 31.0, z * 1.1 + seed * 7.0, 8.0);

				if (p > share && c.isAir(x, y, z) && !c.isAir(x, y - 1, z) && c.get(x, y - 1, z).isSolidRender()) {
					if (p > share + 0.12) {
						c.set(x, y - 1, z, OsmaraBlocks.DEEP_SILT);
					}

					c.set(x, y, z, OsmaraBlocks.layer(Math.clamp((int) ((p - share) * 14.0) + 1, 1, 5)));
				}
			}
		}
	}

	private static void bowl(Canvas c, double x, double y, double z, boolean lit) {
		c.prop(lit ? "bowl_flame" : "bowl_dead", x, y, z, 0, (int) (x * 3 + z));

		if (lit) {
			Rock.glow(c, x, y + 2, z, 12);
		}
	}

	// --- The gate ------------------------------------------------------------------------------------------

	private static void gate(Canvas c) {
		int z0 = 268;
		// The rock before it is cut back to a court; its front stands at x 679.
		Rock.carve(c, 664, Y - 1, 252, 680, 42, 285, (x, y, z) -> {
			double half = 10.0 - Math.max(0.0, 674.0 - x) * 0.5 + Rock.rough(x, y, z);
			return Math.max(Math.max(Math.abs(z - 268.5) - half, x - 680.0), Math.max(Y - y, y - 39.5 - Rock.rough(x, 7, z) * 1.5));
		});

		for (int dz = -11; dz <= 11; dz++) {
			int m = Math.abs(dz);

			for (int y = Y - 3; y <= 42; y++) {
				int up = y - Y;
				double ring = Math.hypot(dz, up - 11.5);

				if (m <= 2 && up >= 0 && up < 8 - m) {
					continue;
				}

				if (m >= 9 && up > 9 + Noise.hash(dz, 1, 0, 811) * 5 || up > 15 + Noise.hash(dz, 2, 0, 811) * 3) {
					continue;
				}

				BlockState s = m == 3 || m == 7 || m == 10 ? PILLAR : ring > 2.1 && ring < 3.3 ? RELIEF : ring < 0.8 ? OsmaraBlocks.CHOIR_INLAY.state() : WALL.at(679, y, z0 + dz);
				c.set(680, y, z0 + dz, s);
				c.set(681, y, z0 + dz, WALL.at(681, y, z0 + dz));

				if (m >= 7 || up > 8 && ring > 3.4 || m == 3 && up < 9) {
					c.set(679, y, z0 + dz, s);
				}

				if (m >= 9 && up < 12) {
					c.set(678, y, z0 + dz, m == 10 ? PILLAR : STONE);
				}
			}
		}

		// The court's floor and three broad steps.
		for (int x = 666; x <= 679; x++) {
			for (int z = 257; z <= 280; z++) {
				double feet = Math.min(Y, Y - (674 - x) * 0.5);
				int f = (int) Math.floor(feet);
				int half = 9 + Math.max(0, 674 - x) / 3;

				if (Math.abs(z - z0) > half || c.top(x, z, Y + 4) >= f && x < 673 || Noise.hash(x, 5, z, 812) < 0.10F && x < 674) {
					continue;
				}

				c.down(x, f - 1, z, (px, py, pz) -> py == f - 1 ? FLOOR.at(px, py, pz) : STONE);
				c.set(x, f - 1, z, FLOOR.at(x, f - 1, z));

				if (feet - f > 0.25) {
					c.set(x, f, z, SLAB);
				}
			}
		}

		for (int side = -1; side <= 1; side += 2) {
			c.fill(676, Y, z0 + side * 5 - 1, 677, Y + 1, z0 + side * 5 + 1, STONE);
			c.prop("statue", 677.0, Y + 2, z0 + 0.5 + side * 5, 90, side + 4);
			bowl(c, 674.5, Y, z0 + 0.5 + side * 3.4, side < 0);
			Rock.glow(c, 676, Y + 7, z0 + side * 7, 8);
		}

		Rock.glow(c, 677, Y + 12, z0, 8);
		c.prop("kelp_hang", 677.6, 39.0, 262.5, 0, 9);
		c.prop("kelp_hang", 677.2, 39.0, 275.5, 60, 13);
		c.prop("rubble_big", 676.0, Y, 278.5, 40);
		c.prop("polyps", 675.4, Y, 258.8, 0, 4);
		// The passage in, with a picture on each side.
		hall(c, 682, z0 - 2, 692, z0 + 2, Y, (x, z) -> 7 - Math.abs(z - z0) + 1);

		for (int y = Y; y < Y + 8; y++) {
			for (int dz = -2; dz <= 2; dz++) {
				if (y - Y < 8 - Math.abs(dz)) {
					c.air(680, y, z0 + dz);
					c.air(681, y, z0 + dz);
				}
			}
		}

		for (int side = -1; side <= 1; side += 2) {
			c.clear(685, Y, z0 + side * 3, 688, Y + 4, z0 + side * 3);
			c.prop("relief", 687.0, Y + 0.6, z0 + 0.5 + side * 2.9, side < 0 ? 0 : 180, side < 0 ? 0 : 1);
			Rock.glow(c, 687, Y + 2, z0 + side, 9);
		}

		dust(c, 682, z0 - 2, 692, z0 + 2, Y, 0.16, 3);
		c.mark("ruin.gate", 671.5, c.ground(671.5, z0 + 0.5, 30), z0 + 0.5, -90);
		Kelp.chalk(c, 3, 669.9, c.ground(669.9, z0 + 1.8, 30), z0 + 1.8, 90);
		c.mark("ruin.gate.in", 684.5, Y, z0 + 0.5, -90);
	}

	// --- Hall 1 ----------------------------------------------------------------------------------------------

	/** Where the stones stand: angle (from the south towards the east), distance; the last one in the middle. */
	private static final double[][] STONES = {{326, 7.4}, {34, 7.4}, {146, 7.4}, {214, 7.4}, {0, 0}};

	private static void round(Canvas c) {
		int gallery = Y + 9;

		for (int x = (int) (HX - 15); x <= HX + 15; x++) {
			for (int z = (int) (HZ - 15); z <= HZ + 15; z++) {
				double dx = x + 0.5 - HX;
				double dz = z + 0.5 - HZ;
				double d = Math.hypot(dx, dz);
				double a = Math.toDegrees(Math.atan2(dx, dz));

				if (d > ROUND + 3.0) {
					continue;
				}

				double top = d < ROUND ? Y + 13 + 6.5 * Math.sqrt(1.0 - d * d / (ROUND * ROUND)) : 0;
				double rib = Math.abs(Math.sin(Math.toRadians(a * 3.5))) * d;

				for (int y = Y - 3; y <= Y + 22; y++) {
					boolean in = d < ROUND && y >= Y && y < top;

					if (in) {
						if (!c.isAir(x, y, z)) {
							c.air(x, y, z);
						}

						// Half pillars between the pictures.
						if (d > ROUND - 1.0 && rib < 0.7 * 3.5 && y < gallery - 1) {
							c.set(x, y, z, y == Y ? STONE : PILLAR);
						}
					} else if (y < top + 2.5 || d >= ROUND && y < Y + 15.5) {
						c.set(x, y, z, y == Y - 1 && d < ROUND ? FLOOR.at(x, y, z) : d < ROUND && rib < 1.4 && y > Y + 6 ? PILLAR : WALL.at(x, y, z));
					}
				}

				// The gallery half way up: a narrow ledge all round.
				if (d < ROUND && d > ROUND - 2.4) {
					c.set(x, gallery - 1, z, d < ROUND - 1.5 ? RELIEF : FLOOR.at(x, gallery - 1, z));

					if (d > ROUND - 1.4) {
						c.set(x, gallery - 2, z, STONE);
					}
				}

				// A low bench along the wall, the ring in the floor.
				if (d < ROUND - 1.0 && d > ROUND - 2.0 && Math.abs(Math.abs(a) - 90.0) > 17.0) {
					c.set(x, Y, z, SLAB);
				} else if (d > 4.6 && d < 5.6) {
					c.set(x, Y - 1, z, RELIEF);
				}
			}
		}

		// The eye in the dome, up to the open.
		Rock.carve(c, 697, Y + 16, 263, 708, 70, 274, (x, y, z) -> Math.hypot(x - HX, z - HZ) - 1.9 - Math.max(0, y - 45) * 0.12 - Rock.rough(x, y, z) * 0.5);

		for (int k = 0; k < 3; k++) {
			c.prop("light_shaft", HX, Y + 0.4 + k * 7, HZ, 30, k);
		}

		c.disc(HX, Y - 1, HZ, 3.2, (x, y, z) -> STONE);
		c.disc(HX, Y, HZ, 2.7, (x, y, z) -> SLAB);
		c.disc(HX, Y, HZ, 1.8, (x, y, z) -> STONE);

		for (int i = 0; i < 5; i++) {
			double a = Math.toRadians(STONES[i][0]);
			double x = HX + Math.sin(a) * STONES[i][1];
			double z = HZ + Math.cos(a) * STONES[i][1];
			double y = i == 4 ? Y + 1 : Y;
			// (They look to the middle; the one in the middle to the way in.)
			float yaw = i == 4 ? 90 : (float) (180.0 - STONES[i][0]);
			int number = i;
			c.prop("sing_stone", x, y, z, yaw, i);
			c.overlay("ruin.stone." + (i + 1) + ".lit", () -> {
				c.prop("sing_stone_lit", x, y, z, yaw, number);
				Rock.glow(c, x + (HX - x) * 0.22 - (number == 4 ? 2.0 : 0.0), y + 3, z + (HZ - z) * 0.22, 13);
			});
			double fx = i == 4 ? HX - 2.9 : HX + Math.sin(a) * (STONES[i][1] - 1.9);
			double fz = i == 4 ? HZ : HZ + Math.cos(a) * (STONES[i][1] - 1.9);
			c.mark("ruin.stone." + (i + 1), fx, i == 4 ? Y + 0.0 : Y, fz, i == 4 ? -90 : (float) -STONES[i][0]);
		}

		// What the walls tell, between the half pillars (the first two pictures hang in the passage).
		int[] at = {26, 77, 129, 231, 283, 334};

		for (int i = 0; i < at.length; i++) {
			double a = Math.toRadians(at[i]);

			if (at[i] == 77 || at[i] == 283) {
				continue;
			}

			c.prop("relief", HX + Math.sin(a) * (ROUND - 0.55), Y + 1.4, HZ + Math.cos(a) * (ROUND - 0.55), 180 - at[i], new int[] {2, 0, 3, 4, 0, 6}[i]);
		}

		for (int i = 0; i < 6; i++) {
			double a = Math.toRadians(i * 60 + 30);
			Rock.glow(c, HX + Math.sin(a) * 8.4, Y + 5, HZ + Math.cos(a) * 8.4, 11);
			Rock.glow(c, HX + Math.sin(a) * 9.0, gallery + 3, HZ + Math.cos(a) * 9.0, 11);
		}

		Rock.glow(c, HX, Y + 8, HZ, 11);
		bowl(c, HX - 8.6, Y, HZ - 4.2, true);
		bowl(c, HX - 8.6, Y, HZ + 4.2, false);
		c.prop("motes", HX, Y + 4, HZ, 0, 3);
		c.prop("motes", HX + 3, Y + 9, HZ - 3, 40, 5);
		// Doors: the way in, and out of it to the east.
		c.fill(687, Y, 266, 692, Y + 7, 270, (x, y, z) -> y - Y < 8 - Math.abs(z - 268) ? Blocks.AIR.defaultBlockState() : null);
		doorway(c, 713, 716, 268, "ruin.door1.open");
		c.mark("ruin.hall1", HX - 6.6, Y, HZ, -90);
		c.mark("ruin.door1", 711.5, Y, 268.5, -90);
		c.mark("ruin.echo.1", HX, Y, HZ + 4.6, 0);

		// A window high in the western wall, from the ledge at the end of the torn rope bridge.
		Rock.passage(c, 1.4, 3.2, 0.3, 677.5, 36, 264.5, 684.0, 36, 263.0, 692.5, gallery, 265.8);
		Rock.ledge(c, 2.0, 4, 3.0, (x, y, z) -> null, OsmaraBlocks.QUAY.slab(), 675.5, 36, 265.0, 679.0, 36, 264.4);
		c.fill(691, gallery, 264, 693, gallery + 2, 267, (x, y, z) -> Math.hypot(x + 0.5 - HX, z + 0.5 - HZ) < ROUND + 1.5 ? Blocks.AIR.defaultBlockState() : null);
		c.mark("leap.trench.1", 669.5, 36, 267.2, -110);
		c.mark("leap.trench.2", 677.0, 36, 264.8, -90);
		c.mark("ruin.hall1.gallery", HX - 9.8, gallery, HZ - 1.0, -90);
	}

	/** A door of two leaves in a wall that looks east (x0..x1 thick, z the middle), five wide; the overlay opens it. */
	private static void doorway(Canvas c, int x0, int x1, int z, String overlay) {
		for (int x = x0; x <= x1; x++) {
			for (int dz = -3; dz <= 3; dz++) {
				for (int y = Y; y < Y + 9; y++) {
					boolean open = Math.abs(dz) <= 2 && y - Y < 8 - Math.abs(dz);
					c.set(x, y, z + dz, open ? Blocks.AIR.defaultBlockState() : Math.abs(dz) == 3 ? PILLAR : STONE);
				}

				c.set(x, Y - 1, z + dz, STONE);
			}
		}

		int mid = (x0 + x1) / 2;
		c.fill(mid, Y, z - 2, mid + 1, Y + 7, z + 2, (x, y, zz) -> y - Y >= 8 - Math.abs(zz - z) ? null : zz == z ? PILLAR : (y - Y) % 3 == 1 ? RELIEF : STONE);
		c.overlay(overlay, () -> {
			c.fill(mid, Y, z - 2, mid + 1, Y + 7, z + 2, (x, y, zz) -> y - Y >= 8 - Math.abs(zz - z) || Math.abs(zz - z) == 2 ? null : Blocks.AIR.defaultBlockState());
			Rock.glow(c, mid, Y + 3, z, 9);
		});
	}

	/** The same in a wall that looks south (z0..z1 thick, x the middle). */
	private static void doorwaySouth(Canvas c, int x, int z0, int z1, String overlay) {
		for (int z = z0; z <= z1; z++) {
			for (int dx = -3; dx <= 3; dx++) {
				for (int y = Y; y < Y + 9; y++) {
					boolean open = Math.abs(dx) <= 2 && y - Y < 8 - Math.abs(dx);
					c.set(x + dx, y, z, open ? Blocks.AIR.defaultBlockState() : Math.abs(dx) == 3 ? PILLAR : STONE);
				}

				c.set(x + dx, Y - 1, z, STONE);
			}
		}

		int mid = (z0 + z1) / 2;
		c.fill(x - 2, Y, mid, x + 2, Y + 7, mid + 1, (xx, y, z) -> y - Y >= 8 - Math.abs(xx - x) ? null : xx == x ? PILLAR : (y - Y) % 3 == 1 ? RELIEF : STONE);
		c.overlay(overlay, () -> {
			c.fill(x - 2, Y, mid, x + 2, Y + 7, mid + 1, (xx, y, z) -> y - Y >= 8 - Math.abs(xx - x) || Math.abs(xx - x) == 2 ? null : Blocks.AIR.defaultBlockState());
			Rock.glow(c, x, Y + 3, mid, 9);
		});
	}

	// --- The passage between the first two halls ---------------------------------------------------------------

	private static void passage(Canvas c) {
		// East, then north; a round vault five high.
		hall(c, 717, 246, 720, 270, Y, (x, z) -> x == 717 || x == 720 ? 4 : 5);
		// (Through its western wall the doorway of the first hall goes on.)
		c.clear(716, Y, 266, 717, Y + 3, 270);

		for (int z = 249; z <= 264; z += 5) {
			for (int x : new int[] {717, 720}) {
				c.set(x, Y + 3, z, SLAB);
				c.set(x, Y + 3, z, OsmaraBlocks.CHOIR.topSlab());
			}
		}

		// A room to the west: half of its vault has come down.
		hall(c, 708, 249, 714, 254, Y, (x, z) -> 4);
		c.clear(715, Y, 251, 716, Y + 2, 252);

		for (int x = 708; x <= 714; x++) {
			for (int z = 249; z <= 254; z++) {
				double high = 4.2 - (x - 707) * 0.9 - Math.abs(z - 250) * 0.5 + Noise.hash(x, 0, z, 821) * 1.2;

				for (int y = Y; y < Y + Math.min(4, high); y++) {
					c.set(x, y, z, Noise.hash(x, y, z, 822) < 0.5F ? Rock.stone(x, y, z) : STONE);
				}
			}
		}

		c.prop("rubble", 711.5, Y, 253.4, 40);
		c.prop("statue_fallen", 713.0, Y, 250.6, 95, 1);
		c.prop("polyps", 710.4, c.ground(710.4, 254.4, Y + 4), 254.4, 0, 2);
		Rock.glow(c, 712, Y + 2, 253, 9);

		// Behind the northern end something is walled up: a slab that only a push moves; a small room, another picture.
		hall(c, 715, 236, 721, 242, Y, (x, z) -> 5 - (Math.abs(x - 718) + 1) / 2);
		c.fill(717, Y, 243, 720, Y + 4, 245, (x, y, z) -> y < Y + 4 ? STONE : null);
		c.clear(718, Y, 243, 719, Y + 2, 243);
		c.fill(718, Y, 244, 719, Y + 2, 245, RELIEF);
		c.overlay("open.trench.1", () -> {
			c.clear(718, Y, 244, 719, Y + 2, 245);
			c.fill(716, Y, 242, 716, Y + 1, 242, STONE);
			Rock.glow(c, 718, Y + 2, 243, 9);
		});
		c.prop("relief", 718.5, Y + 0.4, 236.6, 0, 5);
		c.prop("crystal_big", 715.9, Y, 237.6, 30, 2);
		c.prop("crystal", 721.0, Y, 240.6, 80, 3);
		Rock.glow(c, 718, Y + 2, 239, 10);
		c.mark("push.trench.1", 719.0, Y, 247.8, 180);
		c.mark("ruin.hidden", 718.5, Y, 240.0, 180);

		bowl(c, 717.6, Y, 247.6, true);
		c.prop("rubble", 720.0, Y, 262.4, 100);
		c.prop("kelp_frond", 717.7, Y, 258.4, 100, 3);
		Rock.glow(c, 719, Y + 3, 250, 11);
		Rock.glow(c, 719, Y + 3, 258, 11);
		Rock.glow(c, 719, Y + 3, 267, 11);
		dust(c, 717, 246, 720, 270, Y, 0.18, 9);
		// Into the long hall.
		c.fill(721, Y, 246, 726, Y + 5, 251, (x, y, z) -> z >= 247 && z <= 250 && y < Y + 5 - (z == 247 || z == 250 ? 1 : 0) ? Blocks.AIR.defaultBlockState() : STONE);
		c.fill(721, Y - 1, 247, 726, Y - 1, 250, FLOOR);
	}

	// --- Hall 2 --------------------------------------------------------------------------------------------------

	private static final int NX = 734;
	/** The lanes of the three blocks, their starts, and the piers they are pushed onto. */
	private static final double[][] PUSH = {{730.5, 271.5, 285.5}, {734.5, 268.5, 289.5}, {738.5, 273.5, 293.5}};

	private static void nave(Canvas c) {
		int x0 = 727;
		int x1 = 741;
		hall(c, x0, 245, x1, 305, Y, (x, z) -> 9.5 + 7.0 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow((x - NX) / 8.0, 2.0))));

		// Half pillars and ribs.
		for (int z = 249; z <= 303; z += 6) {
			for (int x : new int[] {x0, x1}) {
				pilaster(c, x, Y, z, 8);
			}

			for (int x = x0; x <= x1; x++) {
				int top = c.top(x, z, Y + 30);
				int y = Y + (int) Math.floor(9.5 + 7.0 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow((x - NX) / 8.0, 2.0)))) - 1;

				if (top > 0 && c.isAir(x, y, z) && Noise.hash(x, z, 3, 831) > 0.12F) {
					c.set(x, y, z, Math.abs(x - NX) < 2 ? RELIEF : STONE);
				}
			}
		}

		// The passage comes in through its western wall.
		c.fill(725, Y, 247, 726, Y + 4, 250, (x, y, z) -> y < Y + 5 - (z == 247 || z == 250 ? 1 : 0) ? Blocks.AIR.defaultBlockState() : null);
		c.fill(725, Y - 1, 247, 726, Y - 1, 250, FLOOR);

		// The front part: two rows of round pillars.
		for (int z : new int[] {250, 256}) {
			for (int x : new int[] {730, 738}) {
				boolean broken = x == 738 && z == 256;
				c.cylinder(x + 0.5, Y, z + 0.5, 1.2, Y + (broken ? 3 : 13), (px, py, pz) -> py == Y || py == Y + 8 ? STONE : PILLAR);

				if (broken) {
					c.prop("rubble_big", x + 1.6, Y, z + 2.6, 50);
				}
			}
		}

		lintel(c);

		// The vault broke in here long ago.
		Rock.carve(c, 726, Y + 11, 264, 748, 70, 284, (x, y, z) -> Math.hypot((x - 737.5) / 1.1, z - 274.0) - 3.8 - Math.max(0.0, y - 44) * 0.10 - Rock.rough(x, y, z) * 1.4);

		for (int k = 0; k < 3; k++) {
			c.prop("light_shaft", 737.5, Y + k * 7, 274.0, 100, k + 8);
		}

		for (int x = 736; x <= 741; x++) {
			for (int z = 276; z <= 282; z++) {
				double high = 3.6 - Math.hypot((x - 741) * 0.8, z - 279.5) + Noise.hash(x, 1, z, 832) * 0.9;

				for (int y = Y; y < Y + high && x > 739; y++) {
					c.set(x, y, z, Noise.hash(x, y, z, 833) < 0.5F ? Rock.stone(x, y, z) : STONE);
				}
			}
		}

		c.prop("kelp_hang", 734.4, Y + 15.94, 272.5, 10, 14);
		c.prop("kelp_frond", 727.8, Y, 281.6, 0, 8);
		chasm(c);
		// The way out.
		doorwaySouth(c, NX, 306, 309, "ruin.door2.open");
		c.mark("ruin.hall2", NX + 0.5, Y, 247.5, 0);
		c.mark("ruin.door2", NX + 0.5, Y, 303.5, 0);
		c.mark("ruin.echo.2", NX + 0.5, Y, 253.5, 0);
		c.prop("relief", 727.6, Y + 0.8, 252.5, -90, 3);
		c.prop("relief", 741.4, Y + 0.8, 252.5, 90, 4);
		c.prop("statue", 728.4, Y, 300.5, -90, 6);
		c.prop("statue", 740.6, Y, 300.5, 90, 13);
		bowl(c, 728.6, Y, 247.6, true);
		bowl(c, 740.4, Y, 247.6, false);
		bowl(c, 731.2, Y, 304.4, true);
		bowl(c, 737.8, Y, 304.4, true);

		for (int z = 248; z <= 304; z += 7) {
			Rock.glow(c, 729 + z % 2 * 10, Y + 6, z, 11);
			Rock.glow(c, NX, Y + 11, z + 3, 10);
		}

		for (int z : new int[] {247, 253, 258, 264}) {
			Rock.glow(c, NX, Y + 3, z, 12);
			Rock.glow(c, 728 + z % 2 * 12, Y + 4, z, 11);
		}

		Rock.glow(c, NX, Y + 3, 281, 11);
		Rock.glow(c, NX, Y + 3, 300, 12);
		dust(c, x0, 245, x1, 283, Y, 0.2, 14);
		c.prop("motes", 735, Y + 4, 275, 0, 9);
		c.prop("motes", 733, Y + 5, 290, 0, 12);
	}

	/** The wall across the hall with a doorway; its lintel hangs cracked, comes down, and is held. */
	private static void lintel(Canvas c) {
		for (int x = 727; x <= 741; x++) {
			for (int y = Y; y < Y + 17; y++) {
				for (int z = 260; z <= 261; z++) {
					int m = Math.abs(x - NX);

					if (m <= 2 && y < Y + 5 || !c.isAir(x, y, z)) {
						continue;
					}

					// (Over it the wall has holes.)
					if (y > Y + 9 && Noise.hash(x / 2, y / 2, 3, 834) < 0.32F) {
						continue;
					}

					c.set(x, y, z, m == 3 ? PILLAR : m == 6 ? PILLAR : WALL.at(x, y, z));
				}
			}
		}

		c.fill(NX - 3, Y + 5, 259, NX + 3, Y + 6, 262, RELIEF);
		c.set(NX + 1, Y + 5, 259, OsmaraBlocks.CHOIR.slab());
		c.prop("rubble", 731.0, Y, 263.6, 0);
		c.prop("rubble", 738.2, Y, 259.0, 200);
		c.overlay("ruin.lintel.down", () -> {
			// It has come down: one end lies on the ground, the other hangs; under it room for one who lies.
			c.fill(NX - 3, Y + 5, 259, NX + 3, Y + 6, 262, Blocks.AIR);

			for (int i = -2; i <= 2; i++) {
				int y = Y + 1 + (i + 2) / 2;
				c.fill(NX + i, y, 259, NX + i, y + 1, 262, RELIEF);

				if (i > 0) {
					c.fill(NX + i, Y, 261, NX + i, y - 1, 262, (x, yy, z) -> Noise.hash(x, yy, z, 835) < 0.6F ? Rock.stone(x, yy, z) : null);
				}
			}

			c.fill(NX - 2, Y, 262, NX - 2, Y, 263, STONE);
			c.prop("rubble_big", 737.4, Y, 258.6, 20);
			c.prop("rubble", 732.6, Y, 257.6, 90);
		});
		// (While it moves, the mission draws it.)
		c.overlay("ruin.lintel.gone", () -> c.fill(NX - 3, Y + 5, 259, NX + 3, Y + 6, 262, Blocks.AIR));
		// For good: it lies broken beside the way.
		c.overlay("ruin.lintel.broken", () -> {
			c.fill(NX - 3, Y + 5, 259, NX + 3, Y + 6, 262, Blocks.AIR);
			c.fill(NX + 1, Y, 263, NX + 4, Y + 1, 264, RELIEF);
			c.fill(NX - 5, Y, 256, NX - 4, Y + 1, 258, RELIEF);
			c.prop("rubble_big", 732.4, Y, 264.4, 120);
		});
		c.mark("ruin.lintel", NX + 0.5, Y, 257.0, 0);
		c.mark("ruin.lintel.under", NX - 0.5, Y, 260.6, 90);
		c.mark("ruin.lintel.beyond", NX + 0.5, Y, 265.5, 180);
		Kelp.chalk(c, 4, 736.4, Y, 267.6, 180);
	}

	private static void chasm(Canvas c) {
		int bottom = 9;

		for (int x = 727; x <= 741; x++) {
			for (int z = 283; z <= 297; z++) {
				double edge = Math.min(z + 0.5 - 284.0, 296.0 - z - 0.5) + Rock.cloud(x * 3.0, z * 0.5, 7.0) * 1.1;

				if (edge < 0) {
					continue;
				}

				for (int y = bottom - 2; y < Y; y++) {
					if (y < bottom) {
						c.set(x, y, z, y == bottom - 2 ? OsmaraBlocks.DEEP_SILT.state() : Rock.stone(x, y, z));
						c.water(x, y, z);

						if (y == bottom - 2) {
							c.set(x, y, z, OsmaraBlocks.DEEP_SILT);
						}
					} else {
						c.air(x, y, z);
					}
				}
			}
		}

		// Its walls are rock.
		for (int x = 725; x <= 743; x++) {
			for (int z = 281; z <= 299; z++) {
				for (int y = bottom - 3; y < Y - 1; y++) {
					if (!c.open(x, y, z) && !c.get(x, y, z).is(Blocks.WATER) && y < Y - 2) {
						c.set(x, y, z, Rock.stone(x, y, z));
					}
				}
			}
		}

		for (int i = 0; i < 3; i++) {
			double px = PUSH[i][0];
			double pz = PUSH[i][2];
			int number = i + 1;
			pier(c, px, pz, Y - 4, bottom);
			c.overlay("ruin.push." + number + ".set", () -> {
				pier(c, px, pz, Y - 1, bottom);
				Rock.glow(c, px, Y + 1, pz, 9);
			});
			// Its groove in the floor.
			c.fill((int) px, Y - 1, (int) PUSH[i][1] - 1, (int) px, Y - 1, 283, (x, y, z) -> c.isAir(x, y, z) ? null : RELIEF);
			c.disc(px, Y - 1, PUSH[i][1], 1.5, (x, y, z) -> STONE);
			c.mark("ruin.push." + number, px, Y, PUSH[i][1], 0);
			c.mark("ruin.push." + number + ".to", px, Y - 3, pz, 0);
		}

		// Out again for who falls: a climb on the near wall. In the east a hole in the rock, just over the water.
		c.fill(728, bottom, 282, 728, Y - 1, 283, (x, y, z) -> z == 283 ? Blocks.AIR.defaultBlockState() : Rock.stone(x, y, z));
		Building.ladder(c, 728, bottom - 1, 283, Direction.SOUTH, Y - 1);
		Rock.passage(c, 1.6, 3.4, 0.5, 741.0, bottom, 290.5, 746.0, bottom, 291.0, 750.5, bottom, 288.0);
		Rock.carve(c, 744, bottom - 1, 281, 758, bottom + 7, 294, (x, y, z) -> Math.max(Math.hypot(Math.hypot((x - 751.0) / 1.2, z - 287.5), (y - bottom) * 1.1) - 4.3 + Rock.rough(x, y, z) * 0.6, bottom - y));
		c.prop("eggs", 752.6, bottom, 285.6, 0, 3);
		c.prop("crystal_big", 754.4, bottom, 289.2, 60, 1);
		c.prop("polyps", 749.0, bottom, 285.8, 0, 1);
		Rock.glow(c, 751, bottom + 2, 288, 11);

		for (int x = 727; x <= 736; x++) {
			for (int z = 283; z <= 286; z++) {
				if (c.isAir(x, bottom, z) && z - 283 < 1.6 + Noise.hash(x, 6, z, 836) * 1.8) {
					c.set(x, bottom - 1, z, Rock.stone(x, bottom - 1, z));
				}
			}
		}

		c.mark("ruin.chasm", 733.5, bottom, 284.5, 0);
		c.mark("ruin.chasm.cave", 750.0, bottom, 288.5, -90);
		c.prop("mist", 734, bottom + 0.6, 290, 0, 17);
		Rock.glow(c, 731, bottom + 3, 292, 13);
		Rock.glow(c, 738, bottom + 3, 287, 13);
		Rock.glow(c, 733, Y + 1, 286, 11);
		Rock.glow(c, 737, Y + 1, 291, 11);
		Rock.glow(c, 731, Y + 1, 291, 11);
	}

	private static void pier(Canvas c, double px, double pz, int top, int bottom) {
		int ix = (int) px;
		int iz = (int) pz;
		c.fill(ix - 1, bottom - 2, iz - 1, ix + 1, top, iz + 1, (x, y, z) -> y == top ? (x == ix && z == iz ? OsmaraBlocks.CHOIR_INLAY.state() : FLOOR.at(x, 0, z).equals(Rock.stone(x, 0, z)) ? STONE : OsmaraBlocks.CHOIR_FLOOR.state())
				: x == ix || z == iz ? y == top - 1 ? RELIEF : PILLAR : STONE);
	}

	// --- Hall 3 --------------------------------------------------------------------------------------------------

	/** The height of the rays, over the feet. */
	private static final double RAY = 1.75;
	private static final double M1X = 742.5;
	private static final double M1Z = 316.5;
	private static final double M2Z = 331.5;
	private static final double M3X = 760.5;

	private static void water(Canvas c) {
		// From the long hall round a corner.
		hall(c, 732, 310, 736, 318, Y, (x, z) -> x == 732 || x == 736 ? 4 : 5);
		// (Its northern wall is the doorway of the second hall.)
		c.clear(732, Y, 309, 736, Y + 3, 309);
		c.fill(732, Y, 308, 736, Y + 3, 311, (x, y, z) -> z < 310 ? null : Blocks.AIR.defaultBlockState());

		// The cave: natural rock, old floors standing in it.
		Rock.cave(c, 734, 13, 308, 768, 44, 351, 3.0, (x, y, z) -> {
			double side = (Math.pow(Math.pow(Math.abs((x - 751.0) / 13.4), 3.0) + Math.pow(Math.abs((z - 329.5) / 17.4), 3.0), 1 / 3.0) - 1.0) * 13.0;
			double up = (y - 20.0) / (17.5 - Math.max(0.0, z - 330) * 0.15);
			double roof = up > 0 ? (Math.pow(up, 2.2) - 1.0) * 9.0 + Math.max(0.0, side + 6.0) * 0.5 : -9;
			return Math.max(Math.max(side, roof), 16.0 - y) + (y > 17 ? Rock.rough(x, y, z) * 1.1 : 0);
		});

		for (int x = 735; x <= 767; x++) {
			for (int z = 309; z <= 350; z++) {
				for (int y = 16; y <= 20; y++) {
					if (c.isAir(x, y, z)) {
						c.water(x, y, z);
					}
				}

				if (c.get(x, 16, z).is(Blocks.WATER)) {
					c.set(x, 15, z, OsmaraBlocks.DEEP_SILT);
				}
			}
		}

		platform(c, 737, 312, 745, 320);
		platform(c, 739, 328, 746, 335);
		platform(c, 757, 328, 763, 335);
		platform(c, 747, 343, 763, 347);
		platform(c, 755, 313, 760, 319);
		// The doorway from the passage.
		c.fill(736, Y, 314, 740, Y + 5, 318, (x, y, z) -> y - Y < 6 - Math.abs(z - 316) && x < 740 ? Blocks.AIR.defaultBlockState() : null);
		c.fill(736, Y - 1, 314, 739, Y - 1, 318, FLOOR);

		// Steps out of the water, at the way in.
		for (int i = 0; i < 6; i++) {
			double feet = Y - i * 0.5;
			int f = (int) Math.floor(feet);
			c.fill(746 + i, 15, 317, 746 + i, f - 1, 319, STONE);

			if (feet - f > 0.25) {
				c.fill(746 + i, f, 317, 746 + i, f, 319, f < 21 ? OsmaraBlocks.CHOIR_STONE.state() : SLAB);
			}
		}

		// Light from above falls into an eye of crystal, from there it goes to the first mirror.
		double ex = 757.5;
		Rock.carve(c, 752, 32, 311, 764, 72, 322, (x, y, z) -> Math.hypot(x - ex, z - M1Z) - 1.5 - Rock.rough(x, y, z) * 0.4);

		for (int k = 0; k < 2; k++) {
			c.prop("light_shaft", ex, Y + 1 + k * 7, M1Z, 60, k + 16);
		}

		c.fill((int) ex, Y, (int) M1Z, (int) ex, Y, (int) M1Z, PILLAR);
		c.prop("crystal_big", ex, Y + 1, M1Z, 20, 1);
		ray(c, ex - 1.0, M1Z, 90, 13.6);
		mirror(c, "mirror_disc_lit", M1X, M1Z, -100);
		mirror(c, "mirror_disc", M1X, M2Z, 30);
		mirror(c, "mirror_disc", M3X, M2Z, -70);
		Rock.glow(c, 750, Y + 2, M1Z, 12);
		c.mark("ruin.mirror.1", M1X - 0.2, Y, M1Z - 2.0, -10);
		c.mark("ruin.mirror.2", M1X - 2.0, Y, M2Z - 0.2, -90);
		c.mark("ruin.mirror.3", M3X + 0.4, Y, M2Z - 2.0, 0);

		c.overlay("ruin.bridge.1", () -> {
			turned(c, M1X, M1Z, -45, 1);
			ray(c, M1X, M1Z + 0.6, 0, 14.0);
			turned(c, M1X, M2Z, 178, 1);
			way(c, M1X, 321, 0, 2);
			Rock.glow(c, M1X + 1, Y + 1, 324, 12);
			Rock.glow(c, M1X + 1, Y + 1, 330, 11);
		});
		c.overlay("ruin.bridge.2", () -> {
			turned(c, M1X, M2Z, -135, 2);
			ray(c, M1X + 0.6, M2Z, -90, 17.0);
			turned(c, M3X, M2Z, 92, 1);
			way(c, 747, M2Z, -90, 3);
			Rock.glow(c, 750, Y + 1, M2Z + 1, 12);
			Rock.glow(c, 757, Y + 1, M2Z + 1, 12);
		});
		c.overlay("ruin.bridge.3", () -> {
			turned(c, M3X, M2Z, 45, 2);
			ray(c, M3X, M2Z + 0.6, 0, 14.6);
			way(c, M3X, 336, 0, 2);
			Rock.glow(c, M3X - 1, Y + 1, 339, 12);
			Rock.glow(c, M3X - 1, Y + 1, 345, 12);
		});

		// The same with something in the ray's way: the light beyond the mirror is gone, and with it what one walks on.
		c.overlay("ruin.bridge.1.cut", () -> {
			unray(c, M1X, M1Z + 0.6, 0, 14.0);
			unway(c, M1X, 321, 0, 2);
		});
		c.overlay("ruin.bridge.2.cut", () -> {
			unray(c, M1X + 0.6, M2Z, -90, 17.0);
			unway(c, 747, M2Z, -90, 3);
		});
		c.overlay("ruin.bridge.3.cut", () -> {
			unray(c, M3X, M2Z + 0.6, 0, 14.6);
			unway(c, M3X, 336, 0, 2);
		});
		// The way out, in the south; beside it the eye that the last ray must meet.
		doorwaySouth(c, 752, 348, 351, "ruin.door3.open");
		c.fill(751, Y, 347, 753, Y + 5, 347, Blocks.AIR);
		c.fill(759, Y, 347, 761, Y + 3, 347, STONE);
		c.set(760, Y + 1, 347, OsmaraBlocks.CHOIR_INLAY);
		c.mark("ruin.hall3", 739.5, Y, 316.5, -90);
		c.mark("ruin.door3", 752.5, Y, 345.5, 0);
		c.mark("ruin.echo.3", 744.5, Y, 314.0, 0);
		c.mark("leap.trench.3", 758.5, Y, 328.8, 180);
		c.mark("leap.trench.4", 756.0, Y, 318.5, 0);
		bowl(c, 738.6, Y, 313.2, true);
		bowl(c, 748.5, Y, 344.2, true);
		bowl(c, 755.8, Y, 344.2, false);
		c.prop("relief", 735.0, Y + 0.6, 310.6, 0, 6);
		c.prop("statue", 762.4, Y, 334.0, 120, 7);
		c.prop("statue", 740.0, Y, 334.4, 200, 9);

		for (double[] g : new double[][] {{745, 27, 324}, {757, 28, 324}, {751, 30, 332}, {745, 28, 340}, {757, 29, 340}, {751, 23, 326}, {748, 22, 338}, {758, 22, 322}, {742, 30, 315}, {755, 33, 330}, {747, 34, 322}}) {
			Rock.glow(c, g[0], g[1], g[2], 11);
		}

		for (int i = 0; i < 14; i++) {
			double px = 740 + Noise.hash(i, 1, 1, 841) * 22;
			double pz = 314 + Noise.hash(i, 2, 1, 841) * 30;
			int y = 26;

			while (y < 44 && c.isAir((int) px, y, (int) pz)) {
				y++;
			}

			if (y > 31 && y < 44) {
				c.prop(i % 3 == 0 ? "kelp_hang" : "stalactite", px, y - 0.03, pz, i * 40, i);
			}
		}

		c.prop("mist", 752, 21.3, 325, 0, 18);
		c.prop("mist", 754, 21.25, 338, 90, 19);
		c.prop("motes", 750, Y + 3, 324, 0, 14);
		// Down to where it gets warm and smells of the sea.
		stairs(c);
	}

	private static void mirror(Canvas c, String id, double x, double z, float yaw) {
		c.prop(id, x, Y, z, yaw, 0);
	}

	/**
	 * The same mirror in another position, for an overlay. A prop is seen while its anchor cell holds an anchor: every position of a
	 * mirror hangs on a cell of its own (at the foot, one higher, one to the east) and takes away those of the positions before it.
	 */
	private static void turned(Canvas c, double x, double z, float yaw, int position) {
		int ix = (int) x;
		int iz = (int) z;

		for (int i = 0; i < position; i++) {
			c.set(ix, Y + i, iz, Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 9));
		}

		mirror(c, "mirror_disc_lit", x, z, yaw);
	}

	/** A ray at the height of the mirrors: from a point, the way it goes (yaw), its length. */
	private static void ray(Canvas c, double x, double z, float yaw, double length) {
		double a = Math.toRadians(yaw);

		for (double at = 0; at < length - 0.4; at += 8) {
			int l = (int) Math.min(8, Math.ceil(length - at));
			c.prop("light_ray", x - Math.sin(a) * at, Y + RAY, z + Math.cos(a) * at, yaw, l);
		}
	}

	/** A way of light in pieces of four, from an edge on, at the height of the floors. */
	private static void way(Canvas c, double x, double z, float yaw, int pieces) {
		double a = Math.toRadians(yaw);

		for (int i = 0; i < pieces; i++) {
			c.prop("light_bridge", x - Math.sin(a) * (i * 4 + 1.5), Y, z + Math.cos(a) * (i * 4 + 1.5), yaw, i);
		}
	}

	/** Takes away what {@link #ray} put there (the cells its pieces hang on). */
	private static void unray(Canvas c, double x, double z, float yaw, double length) {
		double a = Math.toRadians(yaw);

		for (double at = 0; at < length - 0.4; at += 8) {
			c.air((int) Math.floor(x - Math.sin(a) * at), (int) Math.floor(Y + RAY), (int) Math.floor(z + Math.cos(a) * at));
		}
	}

	/** Takes away what {@link #way} put there. */
	private static void unway(Canvas c, double x, double z, float yaw, int pieces) {
		double a = Math.toRadians(yaw);

		for (int i = 0; i < pieces; i++) {
			double px = x - Math.sin(a) * (i * 4 + 1.5);
			double pz = z + Math.cos(a) * (i * 4 + 1.5);
			double hx = Math.abs(Math.cos(a)) > 0.5 ? 1.49 : 1.99;
			double hz = Math.abs(Math.cos(a)) > 0.5 ? 1.99 : 1.49;
			c.air((int) Math.floor(px), Y, (int) Math.floor(pz));

			for (int cx = (int) Math.floor(px - hx); cx <= Math.floor(px + hx); cx++) {
				for (int cz = (int) Math.floor(pz - hz); cz <= Math.floor(pz + hz); cz++) {
					// (Only between the floors; where the light lies on stone the stone stays.)
					if (c.isAir(cx, Y - 1, cz)) {
						c.air(cx, Y - 1, cz);
					}
				}
			}
		}
	}

	private static void platform(Canvas c, int x0, int z0, int x1, int z1) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean corner = (x == x0 || x == x1) && (z == z0 || z == z1);

				if (corner && Noise.hash(x, 0, z, 842) < 0.6F) {
					continue;
				}

				boolean edge = x == x0 || x == x1 || z == z0 || z == z1;

				for (int y = 14; y < Y; y++) {
					c.set(x, y, z, y == Y - 1 ? edge ? RELIEF : FLOOR.at(x, y, z) : edge && (x + z) % 3 == 0 ? PILLAR : STONE);
				}

				for (int y = Y; y < Y + 5; y++) {
					if (!c.isAir(x, y, z)) {
						c.air(x, y, z);
					}
				}
			}
		}
	}

	private static void stairs(Canvas c) {
		for (int z = 350; z <= 365; z++) {
			double feet = Math.max(Arena.Y, Y - Math.max(0, z - 351) * 0.5);
			int f = (int) Math.floor(feet);

			for (int x = 748; x <= 756; x++) {
				int m = Math.abs(x - 752);

				for (int y = f - 2; y < f + 8; y++) {
					if (m <= 2 && y >= f && y < f + 6 - m) {
						c.air(x, y, z);
					} else if (z > 351 && (z < 361 || !c.isAir(x, y, z))) {
						c.set(x, y, z, y < f && m <= 2 ? y == f - 1 ? FLOOR.at(x, y, z) : STONE : WALL.at(x, y, z));
					}
				}

				if (m <= 2 && feet - f > 0.25) {
					c.set(x, f, z, SLAB);
				}
			}

			if (z % 5 == 0) {
				Rock.glow(c, 752, f + 3, z, 10);
			}
		}

		c.prop("relief", 754.6, Y - 2.4, 356.0, 90, 2);
		c.prop("kelp_frond", 750.6, Arena.Y, 362.4, 0, 6);
	}
}
