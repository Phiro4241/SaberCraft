package com.phiro.sabercraft.planet.area.lighthouse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the way up the sea stack's west side, from the forecourt (56) to the keeper's garden (112). It is one way,
 * and all of it is the keeper's own work: pale masonry and grey boards against the brown rock. Stairs and a net lead
 * to the old boat landing (78), over the hanging boat; a timber tower to the undercut gallery (91), along it to the
 * cave; a second net to the terrace (104) and the last stairs to the top. Beside it the goods lift runs straight up
 * the wall, from its pad on the forecourt to the crane at the top.
 *
 * <p>Whoever falls lands on something the way goes on from: on the forecourt, on the landing under the gallery, on
 * the shelf under the last stairs. {@link #LEGS} says the way step by step; {@code PlanetCheck} jumps all of it.
 */
public final class Climb {
	/** The forecourt at the stack's foot, where the way and the lift begin. */
	static final int COURT = 56;
	/** The old boat landing at the former waterline. */
	static final int LANDING = 78;
	static final int CAVE = 91;
	static final int TERRACE = 104;
	static final int TOP = 112;
	/** The shaft in which the lift runs: free from the pad to the crane. */
	public static final double LIFT_X = 449.5;
	public static final double LIFT_Z = 230.5;
	/** How high the crane's wheel hangs over the shaft: there the lift's rope ends. */
	public static final double WHEEL = TOP + 7 - 0.55;

	private static final Paint STONE = Canvas.worn(4801, 0.22F, OsmaraBlocks.MASONRY.full(), Blocks.END_STONE, OsmaraBlocks.QUAY_BLOCK);
	private static final Paint QUAY = Canvas.worn(4801, 0.3F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.QUAY, OsmaraBlocks.BARNACLE_STONE, Blocks.CRACKED_NETHER_BRICKS);
	private static final Paint PLANKS = Canvas.mix(4802, OsmaraBlocks.DRIFTWOOD);

	/** One piece of the way: walked, jumped (a gap) or climbed; {@code wind}: gusts blow there. */
	public record Leg(Kind kind, boolean wind, Vec3 from, Vec3 to) {
	}

	public enum Kind {
		WALK, JUMP, CLIMB
	}

	/** The way from the forecourt to the garden (map space, feet). A jump begins at the last cell's middle and ends in the middle of where one lands. */
	public static final List<Leg> LEGS = List.of(
			walk(432.5, 49, 235.5, 443.5, 56, 235.5),
			walk(443.5, 56, 235.5, 445.5, 56, 235.5),
			walk(445.5, 56, 235.5, 452.5, 61, 235.5),
			walk(452.5, 61, 235.5, 454.5, 61, 236.4),
			walk(454.5, 61, 236.4, 454.5, 65, 241.5),
			jump(false, 454.5, 65, 241.5, 454.5, 65, 244.5),
			walk(454.5, 65, 244.5, 454.5, 67, 247.6),
			walk(454.5, 67, 247.6, 456.4, 67, 249.5),
			climb(457.5, 67, 249.5, 459.0, 78, 249.5),
			walk(459.0, 78, 249.5, 456.5, 78, 246.5),
			jump(false, 456.5, 78, 246.5, 456.5, 77.67, 243.2),
			jump(false, 456.5, 77.67, 241.4, 456.5, 78, 238.0),
			walk(456.5, 78, 238.0, 453.0, 78, 224.0),
			climb(453.0, 78, 222.5, 453.0, 82, 220.6),
			walk(453.0, 82, 220.6, 455.0, 82, 220.6),
			climb(455.0, 82, 221.5, 455.0, 86, 223.4),
			walk(455.0, 86, 223.4, 453.0, 86, 223.4),
			climb(453.0, 86, 222.5, 453.0, 91, 220.6),
			walk(453.0, 91, 220.6, 458.0, 91, 221.0),
			walk(458.0, 91, 221.0, 457.6, 91, 224.5),
			jump(true, 457.6, 91, 224.5, 457.0, 92, 227.8),
			walk(457.0, 92, 227.8, 456.8, 92, 230.5),
			jump(true, 456.8, 92, 230.5, 456.4, 91, 234.9),
			walk(456.4, 91, 234.9, 456.2, 91, 236.5),
			jump(true, 456.2, 91, 236.5, 455.9, 91, 240.0),
			walk(455.9, 91, 240.0, 455.5, 91, 241.5),
			walk(455.5, 91, 241.5, 454.9, 92, 245.0),
			walk(454.9, 92, 245.0, 455.3, 92, 249.5),
			climb(456.5, 92, 249.5, 458.4, 104, 249.5),
			walk(458.4, 104, 249.5, 458.5, 104, 247.5),
			walk(458.5, 104, 247.5, 458.5, 108, 242.5),
			jump(true, 458.5, 108, 242.5, 458.5, 109, 239.2),
			walk(458.5, 109, 239.2, 458.5, 109, 237.5),
			jump(true, 458.5, 109, 237.5, 458.5, 110, 234.2),
			walk(458.5, 110, 234.2, 458.5, 112, 230.5));

	/** Where the red pennants stand, from the basin's floor to the top (x, feet, z): one sees the next from each. */
	private static final double[][] FLAGS = {{433.4, 49, 232.4}, {445.3, 56, 237.5}, {455.5, 61, 234.4}, {453.3, 65, 241.7}, {453.3, 65, 244.4}, {453.4, 67, 250.6}, {458.5, 78, 251.6}, {454.4, 78, 246.4},
			{454.7, 78, 238.5}, {454.9, 78, 225.4}, {459.6, 91, 224.5}, {454.4, 92, 230.6}, {454.4, 91, 236.6}, {453.4, 91, 239.4}, {455.5, 92, 251.5}, {457.4, 104, 251.4}, {456.4, 104, 246.4}, {457.3, 108, 242.4},
			{457.3, 109, 237.4}, {457.3, 110, 234.6}, {460.35, 112, 231.4}};

	private Climb() {
	}

	private static Leg walk(double x0, double y0, double z0, double x1, double y1, double z1) {
		return new Leg(Kind.WALK, false, new Vec3(x0, y0, z0), new Vec3(x1, y1, z1));
	}

	private static Leg jump(boolean wind, double x0, double y0, double z0, double x1, double y1, double z1) {
		return new Leg(Kind.JUMP, wind, new Vec3(x0, y0, z0), new Vec3(x1, y1, z1));
	}

	/** Climbs in the cell of {@code from} and leaves it forwards onto {@code to}. */
	private static Leg climb(double x0, double y0, double z0, double x1, double y1, double z1) {
		return new Leg(Kind.CLIMB, false, new Vec3(x0, y0, z0), new Vec3(x1, y1, z1));
	}

	static void hold(Canvas c, int x, int y0, int z, int y1) {
		c.fill(x, y0, z, x, y1, z, OsmaraBlocks.CLIMB.full());
	}

	static void build(Canvas c, Rock rock) {
		drifts(rock);
		court(c);
		approach(c);
		foot(c, rock);
		landing(c, rock);
		tower(c);
		gallery(c, rock);
		cave(c, rock);
		upper(c, rock);
		crane(c, rock);
		boards(c);
		// Over the second flight: the lowest stone of the way above it (one would knock one's head there), and what the paving has left of the drift.
		c.air(455, 65, 238);
		c.air(452, 62, 237);
	}

	private static void drifts(Rock rock) {
		rock.drift(440.0, 246.5, 6.0, 5.0, 2.6, 66);
		rock.drift(449.5, 247.0, 6.5, 5.5, 2.4, 60);
		rock.drift(454.0, 254.5, 6.5, 5.0, 3.0, 66);
		rock.drift(438.5, 230.0, 3.0, 5.0, 1.2, 62);
	}

	/** The forecourt: paved, level, swept; in it the pad of the lift, cut into the rock's foot. */
	private static void court(Canvas c) {
		for (int x = 439; x <= 452; x++) {
			for (int z = 221; z <= 243; z++) {
				boolean pad = x >= 446 && z >= 227 && z <= 233;
				double edge = 440.6 + 1.4 * Noise.hash(x, 11, z, 95) + Math.max(0, 224 - z) * 0.9 + Math.max(0, z - 239) * 0.9;

				boolean entry = x >= 441 && z >= 233 && z <= 237;

				if (!pad && !entry && (x < edge || !c.open(x, COURT + 1, z) && x > 446)) {
					continue;
				}

				for (int y = COURT - 1; y > COURT - 5 || y > 44 && c.open(x, y, z); y--) {
					if (c.open(x, y, z) || y == COURT - 1) {
						c.set(x, y, z, y < COURT - 1 ? OsmaraBlocks.SHELL_GRIT.state() : Noise.hash(x, 12, z, 96) < 0.72 ? OsmaraBlocks.COBBLES.state() : STONE.at(x, y, z));
					}
				}

				c.clear(x, COURT, z, x, COURT + (pad ? 8 : 5), z);
			}
		}

		// The pad: a frame of beams round a floor of stone; the shaft over it is free all the way up.
		c.fill(447, COURT - 1, 228, 451, COURT - 1, 232, OsmaraBlocks.QUAY_BLOCK);
		c.fill(446, COURT - 1, 227, 452, COURT - 1, 227, beam(Direction.Axis.X));
		c.fill(446, COURT - 1, 233, 452, COURT - 1, 233, beam(Direction.Axis.X));
		c.fill(446, COURT - 1, 228, 446, COURT - 1, 232, beam(Direction.Axis.Z));
		c.fill(452, COURT - 1, 228, 452, COURT - 1, 232, beam(Direction.Axis.Z));
		c.clear(447, COURT, 228, 451, TOP + 7, 232);
	}

	/** Broad steps from the basin's floor up to the forecourt, in line with the first flight. */
	private static void approach(Canvas c) {
		for (int x = 441; x >= 431; x--) {
			int feet = COURT - (441 - x);

			for (int z = 233; z <= 237; z++) {
				// (The uppermost one is let into the edge of the forecourt.)
				if (x < 441 && !c.open(x, feet - 1, z)) {
					continue;
				}

				c.clear(x, feet, z, x, feet + 4, z);
				c.down(x, feet - 2, z, STONE);
				c.set(x, feet - 1, z, OsmaraBlocks.MASONRY.stairs(Direction.EAST));
			}
		}

		// Salt that the wind heaped against the forecourt's foot.
		for (int x = 436; x <= 443; x++) {
			for (int z = 222; z <= 244; z++) {
				if (z < 233 || z > 237) {
					int heap = 49 + (int) ((x - 435) * 0.55 + Noise.hash(x, 13, z, 100) * 1.3);

					for (int y = heap; y > 44 && c.open(x, y, z); y--) {
						c.set(x, y, z, OsmaraBlocks.SOFT_SALT.full());
					}
				}
			}
		}

		// Between the heap and the rock two holes would be left, each just wide enough to be caught in.
		for (int[] hole : new int[][] {{443, 241, 52}, {444, 244, 51}}) {
			for (int y = hole[2]; y > 44 && c.open(hole[0], y, hole[1]); y--) {
				c.set(hole[0], y, hole[1], OsmaraBlocks.SOFT_SALT.full());
			}
		}
	}

	private static BlockState beam(Direction.Axis axis) {
		return Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
	}

	/** From the forecourt: a flight along the wall to a landing, one up to the south with a gap in it, a ledge, and a net to the old landing. */
	private static void foot(Canvas c, Rock rock) {
		// The first flight, going east.
		for (int i = 0; i < 5; i++) {
			step(c, 446 + i, 234, 446 + i, 236, COURT + 1 + i, Direction.EAST);
		}

		floor(c, 451, 234, 455, 236, 61, 6);
		// The second one, going south; the wall is cut back for it, and where two steps fell out one drops to its foot and walks back to the forecourt.
		c.clear(452, 57, 242, 456, 72, 243);
		c.clear(450, 58, 240, 452, 62, 246);

		for (int i = 0; i < 4; i++) {
			step(c, 453, 237 + i, 455, 237 + i, 62 + i, Direction.SOUTH);
		}

		floor(c, 453, 241, 455, 241, 65, 5);
		floor(c, 453, 244, 455, 244, 65, 5);
		step(c, 453, 245, 455, 245, 66, Direction.SOUTH);
		step(c, 453, 246, 455, 246, 67, Direction.SOUTH);
		floor(c, 453, 247, 457, 251, 67, 5);
		// The floor under the gaps lets one out to the forecourt again.
		for (int x = 450; x <= 456; x++) {
			for (int z = 242; z <= 243; z++) {
				if (c.open(x, 56, z)) {
					c.set(x, 56, z, OsmaraBlocks.SOFT_SALT.full());
				}
			}
		}

		// The net: a wall of masonry behind it, all the way up.
		c.fill(458, 67, 248, 459, LANDING - 1, 250, (x, y, z) -> STONE.at(x, y, z));
		c.fill(458, 67, 247, 459, LANDING - 1, 247, (x, y, z) -> c.open(x, y, z) ? rock.like(x, y, z) : null);
		c.fill(458, 67, 251, 459, LANDING - 1, 251, (x, y, z) -> c.open(x, y, z) ? rock.like(x, y, z) : null);
		c.clear(454, 67, 247, 457, LANDING + 4, 251);

		for (int z = 248; z <= 250; z++) {
			hold(c, 457, 67, z, LANDING - 1);
		}
	}

	/** One step, {@code feet} high when one stands on it, on a wall that goes down to the ground. */
	private static void step(Canvas c, int x0, int z0, int x1, int z1, int feet, Direction up) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				c.clear(x, feet, z, x, feet + 5, z);
				c.down(x, feet - 2, z, STONE);
				c.set(x, feet - 1, z, OsmaraBlocks.DRIFTWOOD.stairs(up));
			}
		}
	}

	/** A floor of the way: masonry, free above, on a foot that runs back into the wall in the east ({@code deep} layers). */
	private static void floor(Canvas c, int x0, int z0, int x1, int z1, int feet, int deep) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				c.clear(x, feet, z, x, feet + 4, z);
				c.set(x, feet - 1, z, STONE.at(x, feet - 1, z));

				for (int k = 1; k <= deep; k++) {
					// Every layer further down lies further back.
					if ((x - x0) * 1.5 + 1.5 + Noise.hash(x, k, z, 97) * 0.8 >= k && c.open(x, feet - 1 - k, z)) {
						c.set(x, feet - 1 - k, z, STONE.at(x, feet - 1 - k, z));
					}
				}
			}
		}
	}

	/** How far west the landing's edge lies: it makes room for the lift. */
	private static int west(int z) {
		return z >= 227 && z <= 233 ? 453 : z > 233 ? 452 : z < 220 ? 452 : 451;
	}

	/** The old landing: a quay in the rock's notch at the former waterline; its middle broke away, there hangs the boat. */
	private static void landing(Canvas c, Rock rock) {
		// The cove in which it broke away.
		for (int x = 450; x <= 459; x++) {
			for (int z = 239; z <= 245; z++) {
				for (int y = 70; y <= 84; y++) {
					double e = Math.pow((x + 0.5 - 454.5) / 5.0, 2) + Math.pow((z + 0.5 - 242.5) / 4.0, 2) + Math.pow((y - 77.0) / 9.5, 2);

					if (e < 1.0 + (Noise.hash(x, y, z, 81) - 0.5) * 0.12) {
						c.air(x, y, z);
					}
				}
			}
		}

		c.clear(454, 74, 239, 458, 83, 245);

		// The northern half.
		for (int z = 219; z <= 238; z++) {
			for (int x = west(z); x <= 461; x++) {
				if (x < 460 || c.open(x, LANDING - 1, z)) {
					c.set(x, LANDING - 1, z, QUAY.at(x, LANDING - 1, z));
				}

				int depth = 4 + (int) ((x - west(z)) * 2.6) + (int) (Noise.hash(x, 2, z, 84) * 2.0);

				for (int y = LANDING - 2; y > LANDING - 2 - depth; y--) {
					if (c.open(x, y, z)) {
						c.set(x, y, z, QUAY.at(x, y, z));
					}
				}

				c.clear(x, LANDING, z, x, LANDING + (x < 460 ? 4 : 3), z);
			}
		}

		// The southern half: deep under the overhang, a stub of the quay before it.
		rock.room(463.0, 249.2, LANDING, 5.0, 4.0, 5);

		for (int x = 454; x <= 463; x++) {
			for (int z = 246; z <= 252; z++) {
				if (z > 247 && x < 458) {
					continue;
				}

				c.clear(x, LANDING, z, x, LANDING + (x < 462 ? 4 : 2), z);

				if (x < 461 || Noise.hash(x, 4, z, 86) < 0.55) {
					c.set(x, LANDING - 1, z, QUAY.at(x, LANDING - 1, z));
				}

				for (int k = 1; z <= 247 && k <= 1 + (x - 454); k++) {
					if (c.open(x, LANDING - 1 - k, z)) {
						c.set(x, LANDING - 1 - k, z, QUAY.at(x, LANDING - 1 - k, z));
					}
				}
			}
		}

		c.fill(454, 70, 215, 459, LANDING - 1, 218, (x, y, z) -> c.open(x, y, z) && x > 455 - (218 - z) ? rock.like(x, y, z) : null);
	}

	/** The keeper's timber tower on the landing: two half floors and three ladders, each with a wall of boards behind it. */
	private static void tower(Canvas c) {
		c.clear(451, LANDING, 219, 456, 97, 224);

		for (int[] p : new int[][] {{451, 219}, {456, 219}, {451, 224}, {456, 224}}) {
			c.fill(p[0], LANDING, p[1], p[0], 93, p[1], Blocks.CRIMSON_STEM);
		}

		// Beams that tie the posts, and a roof's frame over them.
		for (int z : new int[] {219, 224}) {
			c.fill(451, 94, z, 456, 94, z, beam(Direction.Axis.X));
		}

		for (int x : new int[] {451, 456}) {
			c.fill(x, 94, 220, x, 94, 223, beam(Direction.Axis.Z));
		}

		// A lean-to roof, high towards the wall.
		for (int z = 218; z <= 225; z++) {
			for (int x = 450; x <= 457; x++) {
				if (c.isAir(x, 95, z)) {
					c.set(x, 95, z, x < 454 ? OsmaraBlocks.DRIFTWOOD.slab() : OsmaraBlocks.DRIFTWOOD.topSlab());
				}
			}
		}

		half(c, 82, true);
		half(c, 86, false);
		half(c, CAVE, true);
		ladder(c, 452, 222, 221, LANDING, 82);
		ladder(c, 454, 221, 222, 82, 86);
		ladder(c, 452, 222, 221, 86, CAVE);
		// Boards on the weather side, some gone.
		c.fill(452, 79, 219, 455, 93, 219, (x, y, z) -> c.isAir(x, y, z) && (y % 4 == 3 || Noise.hash(x, y, z, 87) < 0.55) ? PLANKS.at(x, y, z) : null);
		c.clear(455, CAVE, 219, 456, CAVE + 2, 221);
		c.fill(456, CAVE, 219, 456, 93, 219, Blocks.CRIMSON_STEM);
	}

	/** A floor over the tower's northern or southern half. */
	private static void half(Canvas c, int feet, boolean north) {
		for (int x = 451; x <= 456; x++) {
			for (int z = north ? 219 : 222; z <= (north ? 221 : 224); z++) {
				if (!c.get(x, feet - 1, z).is(Blocks.CRIMSON_STEM)) {
					c.set(x, feet - 1, z, PLANKS.at(x, feet - 1, z));
				}
			}
		}
	}

	/** Two cells wide: something to hold in the row {@code z}, boards behind it in the row {@code back}. */
	private static void ladder(Canvas c, int x, int z, int back, int from, int to) {
		c.fill(x, from, back, x + 1, to - 1, back, PLANKS);

		for (int i = 0; i < 2; i++) {
			c.clear(x + i, from, z, x + i, to + 2, z);
			hold(c, x + i, from, z, to - 1);
		}
	}

	/** Along the undercut wall from the tower to the cave: three gaps over the landing, where the wind blows from behind. */
	private static void gallery(Canvas c, Rock rock) {
		// The way of all who jump and of all who fall: free down to the landing.
		c.clear(452, 82, 225, 459, 97, 238);
		c.clear(456, CAVE, 219, 459, 96, 224);
		c.clear(452, CAVE, 239, 456, 96, 242);

		shelf(c, rock, 457, 460, 219, 224, CAVE);
		shelf(c, rock, 454, 460, 227, 230, 92);
		shelf(c, rock, 454, 460, 234, 236, CAVE);
		shelf(c, rock, 453, 457, 239, 242, CAVE);

		// Stumps of the old wall: behind them the gusts do not reach.
		for (int[] p : new int[][] {{459, 227, 92}, {458, 227, 92}, {459, 234, 91}, {458, 234, 91}, {457, 239, 91}}) {
			c.fill(p[0], p[2], p[1], p[0], p[2] + 1, p[1], STONE);
		}

		c.fill(460, 90, 219, 461, 96, 238, (x, y, z) -> c.open(x, y, z) ? rock.like(x, y, z) : null);
	}

	/** A shelf of the way: masonry on a foot of rock that runs back into the wall. */
	private static void shelf(Canvas c, Rock rock, int x0, int x1, int z0, int z1, int feet) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				c.set(x, feet - 1, z, STONE.at(x, feet - 1, z));

				for (int k = 1; k <= 6; k++) {
					if ((x - x0) * 1.2 + 1.4 + Noise.hash(x, k, z, 98) >= k && c.open(x, feet - 1 - k, z)) {
						c.set(x, feet - 1 - k, z, k == 1 && x == x0 ? STONE.at(x, feet - 2, z) : rock.like(x, feet - 1 - k, z));
					}
				}
			}
		}
	}

	private static void cave(Canvas c, Rock rock) {
		rock.cave(462.5, CAVE, 240.5, 7.0, 5.0, 4.8, 0.5);
		rock.cave(457.0, CAVE, 240.5, 4.5, 3.6, 2.4, 0.3);
		rock.room(467.0, 243.0, CAVE, 2.4, 2.0, 3);

		// The floor of the cave, even enough to walk.
		for (int x = 456; x <= 471; x++) {
			for (int z = 235; z <= 246; z++) {
				if ((x >= 460 || z >= 239) && c.open(x, CAVE, z) && c.open(x, CAVE - 1, z)) {
					c.set(x, CAVE - 1, z, rock.like(x, CAVE - 1, z));
				}
			}
		}

		// (Its wall towards the gallery stays whole.)
		c.fill(457, CAVE - 3, 239, 460, 96, 239, (x, y, z) -> c.open(x, y, z) ? rock.like(x, y, z) : null);
		c.fill(460, CAVE - 1, 235, 460, 96, 238, (x, y, z) -> c.open(x, y, z) ? rock.like(x, y, z) : null);
		c.set(465, CAVE + 4, 238, OsmaraBlocks.KELPSTONE_LIT);
		// Up the roots in its back: a hidden way to the pen, with a rest half way.
		c.clear(468, CAVE, 239, 470, CAVE + 2, 240);
		c.clear(469, CAVE, 239, 469, 104, 240);
		hold(c, 469, CAVE + 1, 239, 102);
		rock.room(471.5, 240.0, 102, 2.6, 1.9, 4);
		c.air(469, 101, 240);
		c.clear(473, 102, 239, 473, 113, 239);
		hold(c, 473, 102, 239, 112);
		c.set(471, 105, 242, OsmaraBlocks.KELPSTONE_LIT);
	}

	/** From the cave's mouth along a ledge to the net, up to the terrace, and by the broken stairs to the top. */
	private static void upper(Canvas c, Rock rock) {
		c.clear(452, 92, 243, 456, 103, 251);
		shelf(c, rock, 453, 458, 243, 251, 92);
		c.fill(453, CAVE, 243, 456, CAVE, 243, OsmaraBlocks.DRIFTWOOD.stairs(Direction.SOUTH));
		// The wall behind the net.
		c.fill(457, 92, 248, 458, TERRACE - 1, 250, (x, y, z) -> STONE.at(x, y, z));
		c.fill(457, 90, 243, 460, TERRACE - 1, 252, (x, y, z) -> c.open(x, y, z) ? rock.like(x, y, z) : null);

		// The terrace: a niche in the wall, out of the wind.
		c.clear(457, TERRACE, 247, 463, TERRACE + 3, 252);
		c.clear(457, TERRACE + 4, 248, 461, TERRACE + 4, 251);
		c.fill(457, TERRACE - 1, 247, 463, TERRACE - 1, 252, STONE);
		c.clear(454, TERRACE, 248, 456, TERRACE + 4, 250);

		for (int z = 248; z <= 250; z++) {
			hold(c, 456, 92, z, TERRACE - 1);
		}

		// The last stairs, going north, and the shelf along their foot that catches whoever misses.
		c.clear(453, TERRACE, 235, 459, TOP + 3, 247);
		c.clear(457, TERRACE, 231, 459, TOP + 3, 234);
		shelf(c, rock, 453, 460, 235, 247, TERRACE);
		flight(c, 246, 105);
		flight(c, 245, 106);
		flight(c, 244, 107);
		flight(c, 243, 108);
		column(c, 242, 108);

		for (int z = 237; z <= 239; z++) {
			column(c, z, 109);
		}

		column(c, 234, 110);
		column(c, 233, 110);
		flight(c, 232, 111);
		flight(c, 231, TOP);
		c.fill(460, TERRACE, 231, 460, TOP - 1, 246, (x, y, z) -> c.open(x, y, z) ? rock.like(x, y, z) : null);
		// A low wall at the shelf's outer edge.
		c.fill(453, TERRACE, 235, 453, TERRACE, 246, (x, y, z) -> Noise.hash(x, 9, z, 99) < 0.8 ? OsmaraBlocks.MASONRY.wall.defaultBlockState() : null);

		// Stumps against the wind, on the inner side of the last stairs.
		for (int[] p : new int[][] {{459, 241, 108}, {459, 236, 109}}) {
			c.fill(p[0], TERRACE, p[1], p[0], p[2] + 1, p[1], STONE);
		}
	}

	private static void flight(Canvas c, int z, int feet) {
		column(c, z, feet);
		c.fill(457, feet - 1, z, 459, feet - 1, z, OsmaraBlocks.DRIFTWOOD.stairs(Direction.NORTH));
	}

	private static void column(Canvas c, int z, int feet) {
		c.fill(457, TERRACE - 1, z, 459, feet - 1, z, STONE);
	}

	/** The goods lift's crane at the top: a deck of planks before the wall, a gantry on it, its arm over the shaft. */
	private static void crane(Canvas c, Rock rock) {
		c.clear(452, TOP, 227, 457, TOP + 7, 233);
		c.fill(452, TOP - 1, 227, 457, TOP - 1, 233, PLANKS);
		c.fill(452, TOP - 1, 227, 452, TOP - 1, 233, beam(Direction.Axis.Z));

		for (int z : new int[] {227, 230, 233}) {
			c.fill(453, TOP - 2, z, 458, TOP - 2, z, beam(Direction.Axis.X));

			// Struts back to the wall.
			for (int i = 0; i < 4; i++) {
				if (c.open(454 + i, TOP - 3 - i, z)) {
					c.set(454 + i, TOP - 3 - i, z, OsmaraBlocks.DRIFTWOOD.stairs(Direction.EAST, true));

					if (c.open(455 + i, TOP - 3 - i, z)) {
						c.set(455 + i, TOP - 3 - i, z, OsmaraBlocks.DRIFTWOOD.full());
					}
				}
			}
		}

		for (int z : new int[] {227, 233}) {
			c.fill(452, TOP, z, 452, TOP + 5, z, Blocks.CRIMSON_STEM);
			c.fill(456, TOP, z, 456, TOP + 5, z, Blocks.CRIMSON_STEM);
			c.fill(453, TOP + 5, z, 455, TOP + 5, z, beam(Direction.Axis.X));
		}

		c.fill(452, TOP + 6, 227, 452, TOP + 6, 233, beam(Direction.Axis.Z));
		c.fill(456, TOP + 6, 227, 456, TOP + 6, 233, beam(Direction.Axis.Z));
		c.fill(449, TOP + 7, 230, 457, TOP + 7, 230, beam(Direction.Axis.X));
		// The rope: over a wheel at the arm's end, along the arm, over another one and down to where somebody can haul.
		c.prop("hoist_rig", LIFT_X, TOP + 7 - 0.001, LIFT_Z, 0, 6 + 16 * 7);
		c.mark("rope.light", LIFT_X + 6.0, WHEEL, LIFT_Z, 90);
		// A rail on both sides of the gate.
		c.fill(453, TOP, 227, 455, TOP, 227, OsmaraBlocks.DRIFTWOOD.fence);
		c.fill(453, TOP, 233, 455, TOP, 233, OsmaraBlocks.DRIFTWOOD.fence);
	}

	/**
	 * Boards at every edge one jumps from and lands on, all along the way: grey wood on brown rock, seen from far.
	 * (The old quay's own stones stay where the landing is.)
	 */
	private static void boards(Canvas c) {
		for (Leg leg : LEGS) {
			if (leg.kind == Kind.JUMP) {
				boards(c, leg.from, leg.to.z > leg.from.z);
				boards(c, leg.to, leg.to.z < leg.from.z);
			}
		}
	}

	/** A row of them along the edge nearest to a point, that lies to the south or to the north of it. */
	private static void boards(Canvas c, Vec3 at, boolean south) {
		int y = (int) Math.floor(at.y) - 1;
		int z = (int) Math.floor(at.z);

		if (at.y != Math.floor(at.y)) {
			return;
		}

		while (!c.open((int) at.x, y, z + (south ? 1 : -1))) {
			z += south ? 1 : -1;
		}

		for (int x = (int) at.x - 4; x <= at.x + 4; x++) {
			if (c.open(x, y + 1, z) && c.get(x, y, z).isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) && c.open(x, y, z + (south ? 1 : -1))) {
				c.set(x, y, z, OsmaraBlocks.DRIFTWOOD.full());
			}
		}
	}

	/** The poles of the pennants, after everything else stands. */
	static void flags(Canvas c) {
		for (int i = 0; i < FLAGS.length; i++) {
			double[] at = FLAGS[i];
			double feet = i == 0 ? c.ground(at[0], at[2], 60) : at[1];
			c.prop("pennant_pole", at[0], feet, at[2], i * 77.0F, i);
			c.mark(String.format(java.util.Locale.ROOT, "flag.light.%02d", i + 1), at[0], feet + 1.86, at[2], 0);
		}
	}

	/** What the way consists of, before the salt settles on it ({@link Rests#soften}): cell and block. */
	static Map<BlockPos, BlockState> way(Canvas c) {
		Map<BlockPos, BlockState> way = new HashMap<>();

		for (Leg leg : LEGS) {
			// (On the old landing the salt may lie: there one falls to.)
			boolean fall = leg.kind == Kind.WALK && leg.from.y == LANDING && leg.to.y == LANDING;

			for (double t = 0.0; t <= 1.0; t += leg.kind == Kind.WALK ? 0.04 : 1.0) {
				Vec3 at = leg.from.lerp(leg.to, t);

				for (int x = (int) Math.floor(at.x - (fall ? 0.5 : 1.6)); x <= at.x + (fall ? 0.5 : 1.6); x++) {
					for (int z = (int) Math.floor(at.z - (fall ? 0.5 : 1.6)); z <= at.z + (fall ? 0.5 : 1.6); z++) {
						for (int y = (int) Math.floor(at.y) - 2; y <= at.y + 1.0; y++) {
							if (!fall || t < 0.1 || t > 0.9) {
								way.put(new BlockPos(x, y, z), c.get(x, y, z));
							}
						}
					}
				}
			}
		}

		return way;
	}
}
