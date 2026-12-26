package com.phiro.sabercraft.planet.area.lighthouse;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: what hangs, stands and lies on the way up the sea stack: ladders and nets one holds on to, the old
 * boat on its ropes, nests, places to sit down and look; hidden things; and soft salt wherever somebody might fall.
 */
public final class Rests {
	private Rests() {
	}

	static void build(Canvas c, Rock rock) {
		holds(c);
		cove(c);
		landing(c);
		cave(c);
		terrace(c);
		foot(c);
		secrets(c, rock);
		pits(c, rock);

		// (The glowing stones behind the cave.)
		for (int[] g : new int[][] {{471, 105, 241}, {465, 94, 239}, {466, 97, 235}, {469, 97, 240}}) {
			Building.light(c, g[0], g[1], g[2], 8);
		}
	}

	/** The look of everything that can be climbed. */
	private static void holds(Canvas c) {
		// The net from the ledge to the landing, and the one from the cave's ledge to the terrace.
		c.prop("cargo_net_4", 457.5, 67.0, 249.5, 90, 2);
		c.prop("cargo_net_4", 457.5, 70.5, 249.5, 90, 4);
		c.prop("cargo_net_4", 457.5, 74.0, 249.5, 90, 6);
		c.prop("cargo_net_4", 456.5, 92.0, 249.5, 90, 4);
		c.prop("cargo_net_4", 456.5, 96.0, 249.5, 90, 2);
		c.prop("cargo_net_4", 456.5, 100.0, 249.5, 90, 6);
		// The timber tower's ladders (the variant is the height).
		c.prop("ladder_broad", 453.0, Climb.LANDING, 222.5, 0, 4);
		c.prop("ladder_broad", 455.0, 82, 221.5, 180, 4);
		c.prop("ladder_broad", 453.0, 86, 222.5, 0, 5);

		// Roots down the hidden way behind the cave.
		for (int i = 0; i < 6; i++) {
			c.prop("vines_wall", 469.5, 93.6 + i * 1.8, 239.5, i % 2 == 0 ? 0 : -90, i + 3);
		}

		for (int i = 0; i < 5; i++) {
			c.prop("vines_wall", 473.5, 104.2 + i * 1.8, 239.5, i % 2 == 0 ? 90 : 180, i + 11);
		}
	}

	/** The boat that still hangs where the tide left it, over the broken middle of the landing. */
	private static void cove(Canvas c) {
		c.prop("boat_on_ropes", 456.5, 77.31, 242.62, 0, 5);
		c.prop("tide_mark", 459.4, 75.6, 241.5, 90, 0);
	}

	private static void landing(Canvas c) {
		c.prop("bollard", 451.8, 78, 226.0, 90, 1);
		c.prop("bollard", 452.6, 78, 237.4, 90, 0);
		c.prop("crate_wood", 458.4, 78, 221.0, 10, 2);
		c.prop("crate_small", 458.3, 78.85, 221.1, 30, 1);
		c.prop("barrel", 458.7, 78, 222.4, 0, 1);
		c.prop("net_heap", 459.2, 78, 232.6, 40, 1);
		c.prop("anchor", 459.3, 78, 227.6, 90, 0);
		c.prop("harbour_board", 459.3, 78, 225.0, 90, 1);
		c.prop("rope_coil", 458.6, 78, 235.6, 20, 1);
		Building.lamp(c, "lantern", 454.4, 78, 237.9, 200, 1);
		Building.lamp(c, "lantern", 451.5, 78, 223.0, 90, 2);
		// The southern half, dry and out of the wind: somebody rested here often.
		c.prop("bench_wood", 464.2, 78, 251.0, -160, 1);
		c.prop("campfire_off", 463.4, 78, 248.6, 0, 0);
		c.prop("bucket", 466.4, 78, 247.8, 0, 1);
		c.prop("oars", 466.6, 78, 249.6, -90, 0);
		c.prop("lantern_off", 462.4, 78, 251.4, 0, 0);
		Building.lamp(c, "lantern", 461.6, 78, 247.0, 40, 2);
	}

	/** Glowing kelpstone where a line from a cell meets the rock. */
	private static void vein(Canvas c, int x, int y, int z, int dx, int dy, int dz) {
		for (int i = 0; i < 9; i++) {
			if (!c.open(x, y, z)) {
				c.set(x, y, z, OsmaraBlocks.KELPSTONE_LIT);
				Building.light(c, x - dx, y - dy, z - dz, 11);
				return;
			}

			x += dx;
			y += dy;
			z += dz;
		}
	}

	private static void cave(Canvas c) {
		vein(c, 463, 93, 240, 0, 1, 0);
		vein(c, 466, 92, 241, 1, 0, 0);
		vein(c, 460, 93, 242, 0, 0, 1);
		vein(c, 461, 92, 239, 0, 0, -1);
		vein(c, 467, 91, 240, 0, 0, -1);
		c.prop("nest_big", 465.2, 91, 238.4, 20, 0);
		c.prop("nest", 461.4, 91, 238.4, 70, 1);
		c.prop("nest", 466.3, 91, 244.4, 0, 2);
		c.prop("nest", 461.0, 91, 243.4, 40, 0);
		c.prop("feathers", 463.0, 91, 241.0, 0, 0);
		c.prop("feathers", 460.6, 91, 239.2, 80, 1);
		c.prop("feathers", 457.4, 91, 241.4, 30, 2);
		c.prop("feathers", 467.6, 91, 241.6, 30, 3);
		c.prop("bones", 463.6, 91, 243.6, 60, 0);
		c.prop("driftwood", 462.2, 91, 243.8, 110, 1);
		c.prop("lichen", 464.4, 91, 236.6, 0, 2);
		Building.lamp(c, "lantern", 459.6, 91, 242.6, 60, 1);
	}

	private static void terrace(Canvas c) {
		c.prop("bench_stone", 463.0, 104, 249.6, 90, 1);
		c.prop("cairn", 462.6, 104, 252.2, 0, 7);
		c.prop("tuft_flower", 463.2, 104, 247.8, 0, 1);
		c.prop("tuft", 459.6, 104, 252.4, 30, 0);
		Building.lamp(c, "lantern", 461.4, 104, 247.4, 20, 2);
		// A rope along the ledge from the cave to the net, one on the upper stairs.
		c.prop("railing_rope_4", 453.2, 92, 246.0, 90, 2);
	}

	private static void foot(Canvas c) {
		c.prop("sign_post", 441.6, c.ground(441.6, 224.8, 64), 224.8, 60, 1);
		c.prop("boat_row_broken", 438.0, c.ground(438.0, 239.4, 66) - 0.06, 239.4, 120, 0);
		c.prop("anchor_big", 442.6, c.ground(442.6, 243.6, 68), 243.6, 40, 0);
		c.prop("driftwood_big", 438.6, c.ground(438.6, 246.6, 66), 246.6, -30, 1);
		c.prop("shells", 436.4, c.ground(436.4, 238.6, 66), 238.6, 0, 1);
		c.prop("crate_open", 445.0, 56, 226.2, 25, 1);
		c.prop("rope_coil", 445.2, 56, 233.2, 10, 0);
		Building.lamp(c, "lantern", 445.4, 56, 233.9, 120, 0);
		Building.lamp(c, "lantern", 452.6, 61, 234.3, 30, 1);
		Building.lamp(c, "lantern", 453.4, 67, 251.4, 200, 2);
	}

	/** Two ledges too far for ordinary legs, and small finds off the way. */
	private static void secrets(Canvas c, Rock rock) {
		// The last pillar of the outer mole, seven blocks off the landing's edge.
		for (int x = 440; x <= 444; x++) {
			for (int z = 224; z <= 228; z++) {
				for (int y = 78; y > 50; y--) {
					double most = 1.75 + (78 - y) * 0.03 + (Noise.hash(x, y, z, 91) - 0.5) * 0.5;

					if (Math.hypot(x - 442, z - 226) > most) {
						continue;
					}

					if (c.open(x, y, z)) {
						c.set(x, y, z, Noise.hash(x, y, z, 92) < 0.6 ? OsmaraBlocks.QUAY_BLOCK.state() : y < 74 ? OsmaraBlocks.BARNACLE_STONE.state() : OsmaraBlocks.QUAY.full());
					}
				}

				c.clear(x, 79, z, x, 83, z);
			}
		}

		c.prop("bollard", 441.6, 79, 226.3, 30, 2);
		Building.lamp(c, "cairn_lamp", 442.8, 79, 225.0, 0, 3);
		c.mark("leap.lighthouse.leap1", 443.6, 79, 226.6, 90);
		c.mark("find.lighthouse.4", 442.5, 79, 226.5, 90);
		// A shelf in the cave's wall, four blocks up.
		rock.cave(466.5, 95, 235.6, 2.6, 2.6, 2.0, 0.1);
		rock.cave(466.3, 92, 238.0, 2.0, 5.6, 2.6, 0.1);
		c.fill(465, 94, 234, 468, 94, 236, (x, y, z) -> c.open(x, y, z) && c.get(x, y + 1, z).isAir() ? rock.like(x, y, z) : null);
		c.prop("nest_big", 466.6, 95, 235.2, 0, 1);
		c.set(465, 98, 235, OsmaraBlocks.KELPSTONE_LIT);
		c.mark("leap.lighthouse.leap2", 467.5, 95, 236.5, 180);
		c.mark("find.lighthouse.5", 466.5, 95, 236.5, 180);
		// Beside the way.
		c.prop("chest", 472.8, 102, 240.9, 180, 1);
		c.mark("find.lighthouse.1", 462.6, 91, 238.6, 160);
		c.mark("find.lighthouse.2", 471.6, 102, 240.4, -120);
		c.mark("find.lighthouse.3", 465.8, 78, 250.4, -90);
	}

	/** Holes out of which nobody would get again. */
	private static void pits(Canvas c, Rock rock) {
		c.fill(443, 50, 221, 446, 55, 226, (x, y, z) -> c.open(x, y, z) ? OsmaraBlocks.SHELL_GRIT.state() : null);
		c.fill(453, 74, 217, 456, 77, 219, (x, y, z) -> c.open(x, y, z) ? rock.like(x, y, z) : null);
		c.fill(438, 60, 212, 441, 73, 213, (x, y, z) -> c.open(x, y, z) ? OsmaraBlocks.QUAY_BLOCK.state() : null);
		c.fill(467, 119, 223, 467, 120, 223, OsmaraBlocks.MASONRY.full());
	}

	/**
	 * Salt lies wherever one could fall far: every flat top below an edge that is {@code FAR} blocks higher becomes a
	 * soft drift. Runs last, over the finished rock.
	 */
	public static void soften(Canvas c, int x0, int z0, int x1, int z1) {
		soften(c, x0, z0, x1, z1, true);
	}

	/** The same; {@code ledges}: also thin ledges with nothing under them (else these stay bare rock). */
	public static void soften(Canvas c, int x0, int z0, int x1, int z1, boolean ledges) {
		int far = 11;
		int low = 50;
		int high = 136;
		int w = x1 - x0 + 1;
		int d = z1 - z0 + 1;
		int[][] stands = new int[w * d][];

		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				int[] found = new int[24];
				int n = 0;

				for (int y = low; y < high && n < found.length; y++) {
					if (!passes(c, x, y - 1, z) && passes(c, x, y, z) && passes(c, x, y + 1, z)) {
						found[n++] = y;
					}
				}

				stands[(x - x0) * d + z - z0] = java.util.Arrays.copyOf(found, n);
			}
		}

		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int feet : stands[(x - x0) * d + z - z0]) {
					if (feet > 104) {
						continue;
					}

					int free = feet;

					while (free < high && passes(c, x, free, z)) {
						free++;
					}

					if (free - feet >= far && above(stands, x - x0, z - z0, w, d, feet + far, free) && (ledges || !c.isAir(x, feet - 2, z))) {
						soft(c, x, feet, z);
					}
				}
			}
		}

		// The drifts run out against what is higher: a thin layer (thin enough to stay soft).
		for (int x = x0 + 1; x < x1; x++) {
			for (int z = z0 + 1; z < z1; z++) {
				for (int feet : stands[(x - x0) * d + z - z0]) {
					if (!c.get(x, feet - 1, z).is(Blocks.HAY_BLOCK) || !c.get(x, feet, z).isAir()) {
						continue;
					}

					int walls = 0;

					for (Direction n : Direction.Plane.HORIZONTAL) {
						walls += passes(c, x + n.getStepX(), feet, z + n.getStepZ()) ? 0 : 1;
					}

					if (walls > 0 && c.isAir(x, feet + 1, z)) {
						c.set(x, feet, z, OsmaraBlocks.layer(2));
					}
				}
			}
		}
	}

	private static boolean above(int[][] stands, int x, int z, int w, int d, int from, int to) {
		for (int i = Math.max(0, x - 4); i <= Math.min(w - 1, x + 4); i++) {
			for (int j = Math.max(0, z - 4); j <= Math.min(d - 1, z + 4); j++) {
				if ((i - x) * (i - x) + (j - z) * (j - z) > 17) {
					continue;
				}

				for (int y : stands[i * d + j]) {
					if (y >= from && y <= to) {
						return true;
					}
				}
			}
		}

		return false;
	}

	private static boolean passes(Canvas c, int x, int y, int z) {
		BlockState s = c.get(x, y, z);
		return s.isAir() || s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty() || s.is(Blocks.SNOW);
	}

	private static void soft(Canvas c, int x, int feet, int z) {
		BlockState top = c.get(x, feet - 1, z);

		// (What a thing on the ground collides with is no ground.)
		if (top.is(Blocks.BARRIER)) {
			return;
		}

		if (feet < 80 && OsmaraBlocks.MASONRY.stairs != null && top.is(OsmaraBlocks.MASONRY.stairs) || top.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) && !top.is(Blocks.CRIMSON_STEM) && !top.is(Blocks.STRIPPED_CRIMSON_STEM)) {
			c.set(x, feet - 1, z, OsmaraBlocks.SOFT_SALT.full());
		}

		if (c.get(x, feet, z).is(Blocks.SNOW)) {
			c.set(x, feet, z, OsmaraBlocks.layer(1));
		}
	}
}
