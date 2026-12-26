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

		// (The glowing stones in the crack and behind the cave.)
		for (int[] g : new int[][] {{469, 81, 245}, {467, 85, 245}, {468, 88, 246}, {469, 90, 244}, {471, 105, 241}, {465, 94, 239}, {466, 97, 235}, {469, 97, 240}}) {
			Building.light(c, g[0], g[1], g[2], 8);
		}
	}

	/** The look of everything that can be climbed. */
	private static void holds(Canvas c) {
		// The cargo net at the landing, torn below; the one at the terrace.
		c.prop("cargo_net_4", 450.5, 63.0, 226.5, 90, 1);
		c.prop("cargo_net_4", 450.5, 66.9, 226.5, 90, 2);
		c.prop("cargo_net_4", 450.5, 70.8, 226.5, 90, 4);
		c.prop("cargo_net_4", 450.5, 74.5, 226.5, 90, 6);
		c.prop("cargo_net_4", 456.5, 94.0, 248.5, 90, 1);
		c.prop("cargo_net_4", 456.5, 97.4, 248.5, 90, 2);
		c.prop("cargo_net_4", 456.5, 100.6, 248.5, 90, 4);
		// Iron rungs in the rock.
		c.prop("rungs_2", 457.5, 70, 248.5, 90, 0);
		c.prop("rungs_2", 457.5, 72, 248.5, 90, 1);
		c.prop("rungs_2", 457.5, 74, 243.5, 90, 1);
		c.prop("rungs_2", 457.5, 76, 243.5, 90, 0);
		// Ladders in the hoist tower.
		c.prop("ladder_wood_2", 453.5, 78, 223.4, 0, 1);
		c.prop("ladder_wood_2", 453.5, 80, 223.4, 0, 2);
		c.prop("rope_ladder_2", 452.5, 82.2, 222.6, 0, 0);
		c.prop("rope_ladder_2", 452.5, 84.2, 222.6, 0, 1);
		c.prop("ladder_wood_2", 453.5, 86, 222.4, 0, 4);
		c.prop("ladder_wood_2", 453.5, 88, 222.4, 0, 3);

		// Roots down the hidden way behind the cave.
		for (int i = 0; i < 6; i++) {
			c.prop("vines_wall", 469.5, 93.6 + i * 1.8, 239.5, i % 2 == 0 ? 0 : -90, i + 3);
		}

		for (int i = 0; i < 5; i++) {
			c.prop("vines_wall", 473.5, 104.2 + i * 1.8, 239.5, i % 2 == 0 ? 90 : 180, i + 11);
		}
	}

	/** The boat that still hangs where the tide left it, over the broken half of the landing. */
	private static void cove(Canvas c) {
		c.clear(455, 75, 235, 458, 81, 240);
		c.prop("boat_on_ropes", 456.5, 76.95, 237.5, 4, 3);
		c.prop("mooring_ring", 459.5, 78.4, 236.5, 90, 0);
		c.prop("tide_mark", 459.4, 75.6, 240.5, 90, 0);
	}

	private static void landing(Canvas c) {
		c.prop("bollard", 452.4, 78, 229.4, 90, 1);
		c.prop("bollard", 453.4, 78, 220.4, 90, 0);
		c.prop("hoist_basket", 449.0, 89.0, 222.5, 12, 0);
		c.prop("winch", 453.2, 78, 221.2, 90, 1);
		c.prop("crate_wood", 457.5, 78, 221.0, 10, 2);
		c.prop("crate_small", 457.4, 78.9, 221.1, 30, 1);
		c.prop("barrel", 458.7, 78, 222.1, 0, 1);
		c.prop("net_heap", 458.4, 78, 230.6, 40, 1);
		c.prop("anchor", 459.3, 78, 226.6, 90, 0);
		c.prop("harbour_board", 459.3, 78, 224.4, 90, 1);
		c.prop("rope_coil", 455.4, 78, 230.8, 20, 1);
		c.prop("lichen", 456.2, 78, 225.4, 0, 1);
		// The southern half, dry and out of the wind: somebody rested here often.
		c.prop("bench_wood", 463.3, 78, 248.6, -160, 1);
		c.prop("campfire_off", 461.6, 78, 246.6, 0, 0);
		c.prop("bucket", 464.4, 78, 247.2, 0, 1);
		c.prop("oars", 465.3, 78, 247.9, -90, 0);
		c.prop("shelf_shells", 466.2, 79.6, 244.5, -90, 2);
		c.prop("guide_rope_2", 460.4, 79.0, 242.4, 0, 5);
		c.prop("lantern_off", 462.4, 78, 248.9, 0, 0);
		Building.lamp(c, "lantern", 465.6, 78, 243.3, 40, 2);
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
		c.prop("nest", 460.4, 91, 237.4, 70, 1);
		c.prop("nest", 466.3, 91, 244.4, 0, 2);
		c.prop("nest", 459.0, 91, 243.4, 40, 0);
		c.prop("feathers", 463.0, 91, 241.0, 0, 0);
		c.prop("feathers", 460.6, 91, 239.2, 80, 1);
		c.prop("feathers", 457.4, 91, 241.4, 30, 2);
		c.prop("feathers", 467.6, 91, 241.6, 30, 3);
		c.prop("bones", 463.6, 91, 243.6, 60, 0);
		c.prop("driftwood", 461.2, 91, 243.6, 110, 1);
		c.prop("guide_rope_2", 455.6, 92.0, 236.6, 0, 1);
		c.prop("lichen", 464.4, 91, 236.6, 0, 2);
	}

	private static void terrace(Canvas c) {
		c.prop("bench_stone", 462.6, 104, 246.4, 60, 1);
		c.prop("cairn", 461.9, 104, 250.2, 0, 7);
		c.prop("tuft_flower", 463.3, 104, 249.0, 0, 1);
		c.prop("tuft", 459.6, 104, 251.2, 30, 0);
		c.prop("guide_rope_2", 459.6, 105.0, 243.3, 0, 3);
		c.prop("shell_chime", 460.6, 107.0, 244.6, 0, 3);
	}

	private static void foot(Canvas c) {
		c.prop("sign_post", 443.4, c.ground(443.4, 224.6, 64), 224.6, 60, 1);
		c.prop("boat_row_broken", 442.0, c.ground(442.0, 232.4, 66), 232.4, 120, 0);
		c.prop("anchor_big", 447.6, c.ground(447.6, 243.4, 68), 243.4, 40, 0);
		c.prop("driftwood_big", 441.6, c.ground(441.6, 244.6, 66), 244.6, -30, 1);
		c.prop("rubble", 445.4, c.ground(445.4, 229.0, 66), 229.0, 0, 3);
		c.prop("shells", 440.0, c.ground(440.0, 236.4, 66), 236.4, 0, 1);
		c.prop("crate_open", 446.2, c.ground(446.2, 227.6, 66), 227.6, 25, 1);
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
		c.mark("find.lighthouse.3", 464.6, 78, 246.4, -90);
	}

	/** Holes out of which nobody would get again. */
	private static void pits(Canvas c, Rock rock) {
		c.fill(443, 50, 221, 446, 55, 226, (x, y, z) -> c.open(x, y, z) ? OsmaraBlocks.SHELL_GRIT.state() : null);
		c.fill(453, 74, 217, 456, 77, 219, (x, y, z) -> c.open(x, y, z) ? rock.like(x, y, z) : null);
		c.fill(438, 60, 212, 441, 73, 213, (x, y, z) -> c.open(x, y, z) ? OsmaraBlocks.QUAY_BLOCK.state() : null);
		c.fill(456, 100, 234, 457, 102, 236, (x, y, z) -> c.open(x, y, z) ? rock.like(x, y, z) : null);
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
