package com.phiro.sabercraft.planet.area.lighthouse;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the ways up the sea stack's west side, from the basin floor (58) to the keeper's garden (112).
 * Three lines that meet at the rests: the old stairs and ladders, the cargo net and the goods hoist, and
 * the crack in the rock behind the old boat landing. Under everything lies drifted salt.
 */
final class Climb {
	/** The old boat landing at the former waterline. */
	static final int LANDING = 78;
	static final int CAVE = 91;
	static final int TERRACE = 104;
	private static final Paint QUAY = Canvas.worn(4801, 0.3F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.QUAY, OsmaraBlocks.BARNACLE_STONE, Blocks.CRACKED_NETHER_BRICKS);
	private static final Paint PLANKS = Canvas.worn(4802, 0.25F, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD);

	private Climb() {
	}

	static void climb(Canvas c, int x, int y0, int z, int y1) {
		c.fill(x, y0, z, x, y1, z, OsmaraBlocks.CLIMB.full());
	}

	static void build(Canvas c, Rock rock) {
		drifts(rock);
		foot(c, rock);
		landing(c, rock);
		hoist(c, rock);
		cave(c, rock);
		chimney(c, rock);
		upper(c, rock);
	}

	private static void drifts(Rock rock) {
		rock.drift(446.5, 222.5, 5.5, 5.0, 3.0, 70);
		rock.drift(446.0, 237.5, 6.0, 5.5, 3.4, 70);
		rock.drift(449.5, 246.0, 6.5, 6.5, 3.6, 70);
		rock.drift(454.0, 254.5, 6.5, 5.0, 3.0, 66);
		rock.drift(442.5, 229.0, 3.0, 3.0, 1.2, 70);
	}

	/** From the floor to the landing: carved stairs with a gap, a ledge, iron rungs; and a cargo net. */
	private static void foot(Canvas c, Rock rock) {
		// The cove in which the old landing broke away (the boat hangs there).
		for (int x = 447; x <= 462; x++) {
			for (int z = 232; z <= 243; z++) {
				for (int y = 68; y <= 85; y++) {
					double e = Math.pow((x + 0.5 - 454.5) / 6.0, 2) + Math.pow((z + 0.5 - 237.5) / 4.2, 2) + Math.pow((y - 77.0) / 8.0, 2);

					if (e < 1.0 + (Noise.hash(x, y, z, 81) - 0.5) * 0.12) {
						c.air(x, y, z);
					}
				}
			}
		}

		rock.ledge(451.0, 231.0, 62, 2.2, 2.4, 4);
		steps(c, rock, 451, 232, 0, 1, 10, 62, 8, 3, 5, 7);
		rock.ledge(455.0, 245.5, 70, 3.0, 3.4, 4);
		rock.wall(458, 248, 70, 74, 1, 3, 2);
		climb(c, 457, 70, 248, 73);
		rock.ledge(456.6, 245.8, 74, 1.5, 1.7, 3);
		// (The rest stays roomy under it.)
		c.clear(452, 70, 243, 455, 73, 247);
		rock.wall(458, 243, 74, 77, 1, 3, 2);
		climb(c, 457, 74, 243, 78);
	}

	/**
	 * Steps cut into the wall, going along (dx, dz), {@code wide} cells from (x, z) towards the axis;
	 * the steps from {@code from} to before {@code to} have broken away.
	 */
	static void steps(Canvas c, Rock rock, int x, int z, int dx, int dz, int count, int feet, int rise, int wide, int from, int to) {
		int[] heights = new int[count];

		for (int i = 0; i < count; i++) {
			heights[i] = feet + (i + 1) * rise / count;
		}

		steps(c, rock, x, z, dx, dz, feet, wide, from, to, heights);
	}

	/** The same with every step's height given. */
	private static void steps(Canvas c, Rock rock, int x, int z, int dx, int dz, int feet, int wide, int from, int to, int... heights) {
		for (int i = 0; i < heights.length; i++) {
			int y = heights[i];
			int before = i == 0 ? feet : heights[i - 1];

			for (int w = 0; w < wide; w++) {
				int px = x + dx * i + w;
				int pz = z + dz * i;
				c.clear(px, y, pz, px, y + 3, pz);

				if (i >= from && i < to) {
					c.clear(px, y - 3, pz, px, y, pz);
					continue;
				}

				for (int k = 1; k <= 3; k++) {
					if (c.open(px, y - k, pz) && (k < 3 || w > 0)) {
						c.set(px, y - k, pz, rock.like(px, y - k, pz));
					}
				}

				if (y > before && Noise.hash(px, y, pz, 82) < 0.75) {
					c.set(px, y - 1, pz, OsmaraBlocks.MASONRY.stairs(dz > 0 ? Direction.SOUTH : dz < 0 ? Direction.NORTH : dx > 0 ? Direction.EAST : Direction.WEST));
				}
			}
		}
	}

	/** The old landing: a quay in the rock's notch at the former waterline, broken in two. */
	private static void landing(Canvas c, Rock rock) {
		for (int x = 450; x <= 461; x++) {
			for (int z = 219; z <= 233; z++) {
				double west = 450.6 + 0.8 * Math.sin(z * 0.9) + (z > 230 ? (z - 230) * 1.5 : 0) + (z < 221 ? (221 - z) * 1.6 : 0);

				if (x < west) {
					continue;
				}

				// The wall of the quay, down to the rock's belly.
				if (c.open(x, LANDING - 1, z)) {
					c.set(x, LANDING - 1, z, QUAY.at(x, LANDING - 1, z));
				} else if (x < 460) {
					c.set(x, LANDING - 1, z, Noise.hash(x, 1, z, 83) < 0.8 ? OsmaraBlocks.COBBLES.state() : QUAY.at(x, LANDING - 1, z));
				}

				int depth = 5 + (int) ((x - west) * 2.6) + (int) (Noise.hash(x, 2, z, 84) * 2.0);

				for (int y = LANDING - 2; y > LANDING - 2 - depth; y--) {
					if (c.open(x, y, z)) {
						c.set(x, y, z, QUAY.at(x, y, z));
					}
				}

				c.clear(x, LANDING, z, x, LANDING + (x < 460 ? 4 : 3), z);
			}
		}

		// The edge stones, some gone.
		for (int z = 221; z <= 231; z++) {
			int x = (int) Math.ceil(450.6 + 0.8 * Math.sin(z * 0.9));

			if (Noise.hash(x, 3, z, 85) < 0.7 && (z < 224 || z > 228)) {
				c.set(x, LANDING - 1, z, OsmaraBlocks.QUAY.full());
			}
		}

		// The cargo net at its edge: from 64 up, its lower end torn off; stones lie below.
		c.clear(449, 60, 224, 450, LANDING + 2, 228);

		for (int z = 225; z <= 227; z++) {
			c.fill(451, 63, z, 452, LANDING - 1, z, QUAY);
			climb(c, 450, 63, z, LANDING);
		}

		rock.ledge(448.5, 229.2, 60, 1.4, 1.2, 3);
		rock.ledge(449.6, 227.0, 61, 1.5, 1.4, 2);
		c.fill(449, 61, 226, 449, 61, 227, OsmaraBlocks.QUAY_BLOCK);
		// The southern half: deep under the overhang.
		rock.room(462.5, 246.0, LANDING, 5.2, 4.6, 5);
		c.fill(458, LANDING - 1, 242, 463, LANDING - 1, 249, (x, y, z) -> Noise.hash(x, 4, z, 86) < 0.55 && !c.open(x, y, z) ? QUAY.at(x, y, z) : null);
		c.fill(454, 70, 215, 459, LANDING - 1, 218, (x, y, z) -> c.open(x, y, z) && x > 455 - (218 - z) ? rock.like(x, y, z) : null);
		// Salt under the ledges above.
		rock.drift(453.0, 231.0, 2.6, 2.4, 1.6, 82);
	}

	/** The goods hoist: a timber tower on the landing, its floors half gone. */
	private static void hoist(Canvas c, Rock rock) {
		int x0 = 450;
		int z0 = 220;
		int x1 = 454;
		int z1 = 224;

		for (int[] p : new int[][] {{x0 + 1, z0 + 1}, {x1, z0 + 1}, {x0 + 1, z1}, {x1, z1}}) {
			c.fill(p[0], LANDING, p[1], p[0], 93, p[1], Blocks.CRIMSON_STEM);
		}

		// Floors at 82, 86 and 90, each with other boards missing.
		floor(c, x0, z0, x1, z1, 82, 453, 223);
		floor(c, x0, z0, x1, z1, 86, 452, 222);
		floor(c, x0, z0, x1, z1, 90, 453, 222);
		climb(c, 453, LANDING, 223, 82);
		climb(c, 452, 83, 222, 86);
		climb(c, 453, 87, 222, 90);
		// The jib over the sea side.
		c.fill(448, 94, 222, 455, 94, 222, Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, Direction.Axis.X));
		c.fill(451, 94, 221, 451, 94, 224, Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, Direction.Axis.Z));
		c.fill(454, 94, 221, 454, 94, 224, Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, Direction.Axis.Z));
		// Out of it onto the rock, and along the wall over the drop.
		rock.ledge(456.5, 226.8, 91, 1.9, 2.0, 4);
		rock.ledge(454.6, 230.6, 92, 1.3, 1.4, 4);
		rock.ledge(453.6, 234.2, 93, 1.3, 1.3, 4);
		rock.ledge(454.6, 237.4, 92, 1.2, 1.1, 4);
	}

	private static void floor(Canvas c, int x0, int z0, int x1, int z1, int feet, int hx, int hz) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean rim = x == x0 + 1 || x == x1 || z == z1 || z == z0 + 1;

				if (x == hx && z == hz || c.get(x, feet - 1, z).is(Blocks.CRIMSON_STEM) || !rim && Noise.hash(x, feet, z, 87) < 0.4 || (x == x0 || z == z0) && Noise.hash(x, feet, z, 88) < 0.35) {
					continue;
				}

				c.set(x, feet - 1, z, Noise.hash(x, feet, z, 89) < 0.7 ? OsmaraBlocks.DRIFTWOOD.topSlab() : PLANKS.at(x, feet - 1, z));
			}
		}
	}

	/** The crack behind the landing: one climbs from corner to corner. */
	private static void chimney(Canvas c, Rock rock) {
		c.clear(465, LANDING, 244, 467, LANDING + 2, 246);
		c.clear(467, LANDING, 244, 469, CAVE + 2, 246);
		c.air(467, CAVE - 1, 243);
		c.fill(467, LANDING - 1, 244, 469, LANDING - 1, 246, OsmaraBlocks.SOFT_SALT);
		int[][] corners = {{469, 246}, {469, 244}, {467, 244}, {467, 246}};

		for (int i = 0; i < 11; i++) {
			int[] p = corners[i % 4];
			int feet = LANDING + 1 + i;
			c.set(p[0], feet - 1, p[1], i % 5 == 3 ? Blocks.CRIMSON_HYPHAE.defaultBlockState() : rock.like(p[0], feet - 1, p[1]));

			// Some stones are broader, one is a jammed beam.
			if (i % 3 == 1) {
				c.set(p[0] - (p[0] == 469 ? 1 : 0), feet - 1, p[1], rock.like(p[0], feet - 1, p[1]));
			}
		}

		for (int[] g : new int[][] {{470, 81, 245}, {466, 85, 245}, {468, 88, 247}, {470, 90, 244}}) {
			c.set(g[0], g[1], g[2], OsmaraBlocks.KELPSTONE_LIT);
		}
	}

	private static void cave(Canvas c, Rock rock) {
		rock.cave(462.5, CAVE, 240.5, 7.0, 5.0, 4.8, 0.5);
		rock.cave(457.0, CAVE, 240.5, 4.5, 3.6, 2.4, 0.3);
		rock.room(467.0, 243.0, CAVE, 2.4, 2.0, 3);
		rock.ledge(454.5, 240.8, CAVE, 2.2, 2.6, 5);

		// The floor of the cave, even enough to walk.
		for (int x = 453; x <= 471; x++) {
			for (int z = 235; z <= 246; z++) {
				if (!c.open(x, CAVE, z)) {
					continue;
				}

				if (c.open(x, CAVE - 1, z) && x > 455) {
					c.set(x, CAVE - 1, z, rock.like(x, CAVE - 1, z));
				}
			}
		}

		c.set(465, CAVE + 4, 238, OsmaraBlocks.KELPSTONE_LIT);
		// Up the roots in its back: a hidden way to the pen, with a rest half way.
		c.clear(468, CAVE, 239, 470, CAVE + 2, 240);
		c.clear(469, CAVE, 239, 469, 104, 240);
		climb(c, 469, CAVE + 1, 239, 102);
		rock.room(471.5, 240.0, 102, 2.6, 1.9, 4);
		c.air(469, 101, 240);
		c.clear(473, 102, 239, 473, 113, 239);
		climb(c, 473, 103, 239, 112);
		c.set(471, 105, 242, OsmaraBlocks.KELPSTONE_LIT);
	}

	/** From the cave's mouth to the terrace by a net, and by broken stairs to the top. */
	private static void upper(Canvas c, Rock rock) {
		rock.ledge(456.0, 245.4, 92, 1.4, 1.2, 4);
		rock.ledge(457.5, 249.0, 93, 1.5, 1.4, 4);
		rock.ledge(460.0, 248.0, TERRACE, 4.0, 4.6, 5);
		// The net hangs from the terrace's edge.
		c.clear(455, 93, 247, 456, TERRACE + 2, 249);

		for (int z = 247; z <= 249; z++) {
			climb(c, 456, 94, z, TERRACE);

			if (c.open(457, TERRACE - 1, z)) {
				c.set(457, TERRACE - 1, z, rock.like(457, TERRACE - 1, z));
			}
		}

		// The last stairs, going north; three steps fell into the depth, a shelf below caught them.
		rock.ledge(454.6, 239.0, 103, 1.5, 3.6, 5);
		steps(c, rock, 456, 243, 0, -1, TERRACE, 3, 4, 7, 105, 106, 107, 108, 108, 108, 108, 108, 109, 110, 111, 112);
		rock.ledge(458.5, 230.0, 112, 2.6, 2.2, 4);
	}
}
