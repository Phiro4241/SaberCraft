package com.phiro.sabercraft.planet;

import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.OsmaraBlocks.Cube;
import com.phiro.sabercraft.planet.OsmaraBlocks.Family;
import com.phiro.sabercraft.planet.prop.CommonProps;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.phys.AABB;

/**
 * Phase 34: what everybody needs who builds houses on the planet: bodies, roofs, windows, doors, stairs,
 * balconies, arches, weathering, pipes and lines, streets, stilts, lamps with their light. All static, all
 * work on a {@link Canvas}, all give the same result every time.
 *
 * <p>How a house is made (each step is optional, see {@code SampleHouses} in the tests for three whole ones):
 * <pre>{@code
 * Building.Style s = Building.Style.plaster(OsmaraBlocks.PLASTER_BLUE, OsmaraBlocks.ROOF_CLAY, 7);
 * int top = Building.shell(c, 100, 86, 100, 109, 106, s, 3, 3);       // two storeys; the free cell above the walls
 * Building.gable(c, 100, top, 100, 109, 106, Direction.Axis.X, s.gable().over(1).holes(0.04));
 * Building.door(c, Building.Door.PORCH, 104, 86, 106, Direction.SOUTH, s, 1);
 * Building.window(c, Building.Window.SHUTTERED, 101, 87, 106, Direction.SOUTH, s, 2);
 * Building.chimney(c, 107, top, 102, 5, s, 3);
 * Building.weather(c, 100, 86, 100, 109, top + 4, 106, 0.4, 7);
 * Building.join(c, 98, 80, 98, 112, 100, 110);                        // last: fences, panes, stairs join up
 * }</pre>
 *
 * <p>Words used throughout: {@code y} of a room, a door, a path is where the feet are (the floor is the block at y - 1).
 * {@code out} is the direction from a wall to the outside. {@code seed} picks the little differences.
 * Boxes are given by their corners, both included.
 */
public final class Building {
	private static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
	private static final BlockState AIR = Blocks.AIR.defaultBlockState();

	private Building() {
	}

	// --- What a house is made of ---------------------------------------------------------------------

	/**
	 * The materials of one house.
	 *
	 * @param wall the walls; {@code foot} their lowest course and the foundation; {@code floor} floors and ceilings
	 * @param post the upright timbers at the corners and round doors (or null: none)
	 * @param wood shutters, doors, balconies, rails; {@code stone} steps, sills, arches; {@code roof} the tiles
	 */
	public record Style(Paint wall, Paint foot, Paint floor, BlockState post, Family wood, Family stone, Family roof, int seed) {
		/** Plaster over masonry with silver timbers: the town's common houses. */
		public static Style plaster(Cube plaster, Family roof, int seed) {
			return new Style(Canvas.worn(seed, 0.03F, plaster, OsmaraBlocks.MASONRY), Canvas.mix(seed, OsmaraBlocks.MASONRY, OsmaraBlocks.MASONRY, OsmaraBlocks.BARNACLE_STONE),
					Canvas.mix(seed + 1, OsmaraBlocks.DRIFTWOOD), Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState(), OsmaraBlocks.BOATWOOD, OsmaraBlocks.MASONRY, roof, seed);
		}

		/** Bare shelfstone, for old and strong houses. */
		public static Style stone(Family roof, int seed) {
			return new Style(Canvas.worn(seed, 0.16F, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE, Blocks.END_STONE), Canvas.mix(seed, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.QUAY),
					Canvas.mix(seed + 1, OsmaraBlocks.TILES_FLOOR), null, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.MASONRY, roof, seed);
		}

		/** Ship plates: {@code plate} is one of the HULL cubes. */
		public static Style hull(Cube plate, int seed) {
			return new Style(Canvas.worn(seed, 0.12F, plate, OsmaraBlocks.HULL_RUST, OsmaraBlocks.HULL_GREY), Canvas.mix(seed, OsmaraBlocks.QUAY_BLOCK),
					Canvas.worn(seed + 1, 0.1F, OsmaraBlocks.DECK_PLATE, OsmaraBlocks.GRATING), Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), OsmaraBlocks.BOATWOOD, OsmaraBlocks.STEEL,
					OsmaraBlocks.STEEL, seed);
		}

		/** Boards of driftwood or boat timber, for huts, stilt houses, sheds. */
		public static Style boards(Family wood, Family roof, int seed) {
			return new Style(Canvas.mix(seed, wood), Canvas.mix(seed, wood == OsmaraBlocks.DRIFTWOOD ? Blocks.CRIMSON_STEM : Blocks.WARPED_STEM), Canvas.mix(seed + 1, OsmaraBlocks.DRIFTWOOD),
					(wood == OsmaraBlocks.DRIFTWOOD ? Blocks.STRIPPED_WARPED_STEM : Blocks.STRIPPED_CRIMSON_STEM).defaultBlockState(), wood == OsmaraBlocks.DRIFTWOOD ? OsmaraBlocks.BOATWOOD
							: OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.QUAY, roof, seed);
		}

		public Style wall(Paint other) {
			return new Style(other, this.foot, this.floor, this.post, this.wood, this.stone, this.roof, this.seed);
		}

		public Style foot(Paint other) {
			return new Style(this.wall, other, this.floor, this.post, this.wood, this.stone, this.roof, this.seed);
		}

		public Style floor(Paint other) {
			return new Style(this.wall, this.foot, other, this.post, this.wood, this.stone, this.roof, this.seed);
		}

		public Style post(BlockState other) {
			return new Style(this.wall, this.foot, this.floor, other, this.wood, this.stone, this.roof, this.seed);
		}

		public Style wood(Family other) {
			return new Style(this.wall, this.foot, this.floor, this.post, other, this.stone, this.roof, this.seed);
		}

		public Style stone(Family other) {
			return new Style(this.wall, this.foot, this.floor, this.post, this.wood, other, this.roof, this.seed);
		}

		public Style roof(Family other) {
			return new Style(this.wall, this.foot, this.floor, this.post, this.wood, this.stone, other, this.seed);
		}

		/** The roof that goes with it, its ends filled with the wall's material. */
		public Roof gable() {
			return new Roof(this.roof, this.wall, this.wood, 1, 1.0, 0.0, this.seed);
		}
	}

	/**
	 * How a roof is laid: tiles, what fills its ends, rafters (seen through holes), how far it reaches over the
	 * walls, blocks it rises per block (0.5, 1 or 2), the share of missing tiles.
	 */
	public record Roof(Family tiles, Paint ends, Family rafters, int over, double pitch, double holes, int seed) {
		public Roof over(int cells) {
			return new Roof(this.tiles, this.ends, this.rafters, cells, this.pitch, this.holes, this.seed);
		}

		/** 0.5 flat, 1 usual, 2 steep. */
		public Roof pitch(double rise) {
			return new Roof(this.tiles, this.ends, this.rafters, this.over, rise, this.holes, this.seed);
		}

		public Roof holes(double share) {
			return new Roof(this.tiles, this.ends, this.rafters, this.over, this.pitch, share, this.seed);
		}

		public Roof tiles(Family other) {
			return new Roof(other, this.ends, this.rafters, this.over, this.pitch, this.holes, this.seed);
		}

		public Roof ends(Paint other) {
			return new Roof(this.tiles, other, this.rafters, this.over, this.pitch, this.holes, this.seed);
		}

		public Roof seed(int other) {
			return new Roof(this.tiles, this.ends, this.rafters, this.over, this.pitch, this.holes, other);
		}
	}

	// --- Bodies --------------------------------------------------------------------------------------

	/**
	 * A house's body with one or more storeys, each with a floor, walls and timbers, empty inside; a foundation
	 * goes down to the ground under its walls (not where something stands under it already).
	 *
	 * @param y       where the feet are in the lowest room
	 * @param heights the free height of each storey (3 is usual)
	 * @return the first free height above the last ceiling: where the roof begins
	 */
	public static int shell(Canvas c, int x0, int y, int z0, int x1, int z1, Style s, int... heights) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
				boolean air = c.open(x, y - 1, z);
				c.set(x, y - 1, z, edge ? s.foot.at(x, y - 1, z) : s.floor.at(x, y - 1, z));

				if (edge && air) {
					c.down(x, y - 2, z, s.foot);
				}
			}
		}

		return storeys(c, x0, y, z0, x1, z1, s, true, heights);
	}

	/**
	 * A further body on top of one, without a foundation: an upper storey that is larger (it juts out, put
	 * {@link #brackets} below it) or smaller (a room on a roof). Call it at the height {@link #shell} returned.
	 */
	public static int storey(Canvas c, int x0, int y, int z0, int x1, int z1, Style s, int... heights) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean edge = x == x0 || x == x1 || z == z0 || z == z1;

				if (!edge) {
					c.set(x, y - 1, z, s.floor.at(x, y - 1, z));
				} else if (c.open(x, y - 1, z)) {
					c.set(x, y - 1, z, s.post != null ? axis(s.post, z == z0 || z == z1 ? Direction.Axis.X : Direction.Axis.Z) : s.wall.at(x, y - 1, z));
				}
			}
		}

		return storeys(c, x0, y, z0, x1, z1, s, false, heights);
	}

	private static int storeys(Canvas c, int x0, int y, int z0, int x1, int z1, Style s, boolean ground, int... heights) {
		int at = y;

		for (int storey = 0; storey < heights.length; storey++) {
			int top = at + heights[storey];
			c.clear(x0 + 1, at, z0 + 1, x1 - 1, top - 1, z1 - 1);
			c.walls(x0, at, z0, x1, top, z1, s.wall);

			if (ground && storey == 0) {
				c.walls(x0, at, z0, x1, at, z1, s.foot);
			}

			c.fill(x0 + 1, top, z0 + 1, x1 - 1, top, z1 - 1, s.floor);

			if (s.post != null) {
				// A timber frame: posts at the corners, a beam at every ceiling.
				int from = ground && storey == 0 ? at + 1 : at;

				for (int x = x0; x <= x1; x++) {
					c.set(x, top, z0, axis(s.post, Direction.Axis.X));
					c.set(x, top, z1, axis(s.post, Direction.Axis.X));
				}

				for (int z = z0; z <= z1; z++) {
					c.set(x0, top, z, axis(s.post, Direction.Axis.Z));
					c.set(x1, top, z, axis(s.post, Direction.Axis.Z));
				}

				c.fill(x0, from, z0, x0, top, z0, s.post);
				c.fill(x1, from, z0, x1, top, z0, s.post);
				c.fill(x0, from, z1, x0, top, z1, s.post);
				c.fill(x1, from, z1, x1, top, z1, s.post);
			}

			at = top + 1;
		}

		return at;
	}

	/** A log or pillar laid along an axis. */
	public static BlockState axis(BlockState log, Direction.Axis axis) {
		return log.hasProperty(BlockStateProperties.AXIS) ? log.setValue(BlockStateProperties.AXIS, axis) : log;
	}

	/** Beams under a ceiling, every third cell across a room (call it with the room's inside and the highest free cell). */
	public static void beams(Canvas c, int x0, int y, int z0, int x1, int z1, Direction.Axis along, BlockState log) {
		boolean x = along == Direction.Axis.X;

		for (int i = (x ? z0 : x0) + 1; i <= (x ? z1 : x1); i += 3) {
			if (x) {
				c.fill(x0, y, i, x1, y, i, axis(log, along));
			} else {
				c.fill(i, y, z0, i, y, z1, axis(log, along));
			}
		}
	}

	/**
	 * Little brackets under something that juts out from a wall: call it with the lowest line of cells of the wall
	 * above (its two ends) and the side it looks to; they sit one cell lower, against the wall below.
	 */
	public static void brackets(Canvas c, int xa, int y, int za, int xb, int zb, Direction out, Family family) {
		boolean x = out.getAxis() == Direction.Axis.Z;
		int n = x ? Math.abs(xb - xa) : Math.abs(zb - za);

		for (int i = 0; i <= n; i++) {
			if (i % 3 == 0 || i == n) {
				c.set(x ? Math.min(xa, xb) + i : xa, y - 1, x ? za : Math.min(za, zb) + i, family.stairs(out.getOpposite(), true));
			}
		}
	}

	// --- Roofs ---------------------------------------------------------------------------------------

	/** How deep a cell lies under a roof: 1 at the eaves, one more with every step inwards; 0 or less: no roof there. */
	@FunctionalInterface
	public interface Depth {
		int at(int x, int z);
	}

	/**
	 * A roof with two slopes over a box (the walls' outer cells); {@code y} is the first free height above the walls
	 * ({@link #shell} returns it), {@code ridge} the axis of its ridge. The ends are filled, the loft is left empty.
	 *
	 * @return the height of the ridge
	 */
	public static int gable(Canvas c, int x0, int y, int z0, int x1, int z1, Direction.Axis ridge, Roof roof) {
		boolean x = ridge == Direction.Axis.X;
		int o = roof.over;
		int a0 = x ? z0 : x0;
		int a1 = x ? z1 : x1;
		int top = roof(c, x0 - o, z0 - o, x1 + o, z1 + o, (px, pz) -> {
			int a = x ? pz : px;
			return Math.min(a - a0 + o, a1 + o - a) + 1;
		}, y, roof);

		// The ends, and an empty loft.
		for (int px = x0; px <= x1; px++) {
			for (int pz = z0; pz <= z1; pz++) {
				int a = x ? pz : px;
				int high = y + (int) Math.ceil(Math.min(a - a0, a1 - a) * roof.pitch);
				boolean end = x ? px == x0 || px == x1 : pz == z0 || pz == z1;

				for (int py = y; py < high; py++) {
					if (!end) {
						c.air(px, py, pz);
					} else {
						c.set(px, py, pz, roof.ends.at(px, py, pz));
					}
				}
			}
		}

		return top;
	}

	/** A roof that slopes on all four sides of a box. */
	public static int hip(Canvas c, int x0, int y, int z0, int x1, int z1, Roof roof) {
		int o = roof.over;
		return roof(c, x0 - o, z0 - o, x1 + o, z1 + o, (x, z) -> Math.min(Math.min(x - x0, x1 - x), Math.min(z - z0, z1 - z)) + o + 1, y, roof);
	}

	/**
	 * The same over any plan (an L, an octagon, a crooked house): {@code plan} tells which cells of the box x0..x1, z0..z1 are
	 * the house. Valleys and corners come by themselves (call {@link #join} at the end).
	 */
	public static int hip(Canvas c, int x0, int y, int z0, int x1, int z1, Cells plan, Roof roof) {
		int o = roof.over;
		int w = x1 - x0 + 3 + o * 2;
		int d = z1 - z0 + 3 + o * 2;
		int[][] depth = new int[w][d];

		// Grown by the overhang; then how many steps each cell is from the outside.
		for (int i = 0; i < w; i++) {
			for (int j = 0; j < d; j++) {
				for (int a = -o; a <= o && depth[i][j] == 0; a++) {
					for (int b = -o; b <= o; b++) {
						int px = x0 - 1 - o + i + a;
						int pz = z0 - 1 - o + j + b;

						if (px >= x0 && px <= x1 && pz >= z0 && pz <= z1 && plan.at(px, pz)) {
							depth[i][j] = 1000;
							break;
						}
					}
				}
			}
		}

		for (int ring = 1; ring < 200; ring++) {
			boolean any = false;

			for (int i = 1; i < w - 1; i++) {
				for (int j = 1; j < d - 1; j++) {
					if (depth[i][j] != 1000) {
						continue;
					}

					for (int k = 0; k < 9; k++) {
						if (depth[i + k % 3 - 1][j + k / 3 - 1] == ring - 1) {
							depth[i][j] = ring;
							any = true;
							break;
						}
					}
				}
			}

			if (!any) {
				break;
			}
		}

		return roof(c, x0 - o, z0 - o, x1 + o, z1 + o, (x, z) -> depth[x - x0 + 1 + o][z - z0 + 1 + o], y, roof);
	}

	/** Which cells of the map a thing covers. */
	@FunctionalInterface
	public interface Cells {
		boolean at(int x, int z);
	}

	/** A roof with one slope, rising towards {@code high}; the walls below it are carried up to it. */
	public static int pent(Canvas c, int x0, int y, int z0, int x1, int z1, Direction high, Roof roof) {
		int o = roof.over;
		Depth from = (x, z) -> switch (high) {
			case EAST -> x - x0;
			case WEST -> x1 - x;
			case SOUTH -> z - z0;
			default -> z1 - z;
		};
		int top = roof(c, x0 - o, z0 - o, x1 + o, z1 + o, (x, z) -> from.at(x, z) + o + 1, y, roof);

		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				int to = y + (int) Math.ceil(from.at(x, z) * roof.pitch);
				boolean edge = x == x0 || x == x1 || z == z0 || z == z1;

				for (int py = y; py < to; py++) {
					c.set(x, py, z, edge ? roof.ends.at(x, py, z) : AIR);
				}
			}
		}

		return top;
	}

	/** A pointed roof over a round tower; {@code height} of the point over the walls. */
	public static int cone(Canvas c, double cx, int y, double cz, double radius, int height, Roof roof) {
		double r = radius + roof.over;
		int x0 = (int) Math.floor(cx - r);
		int z0 = (int) Math.floor(cz - r);
		int x1 = (int) Math.ceil(cx + r);
		int z1 = (int) Math.ceil(cz + r);
		double pitch = Math.round(height / radius * 2.0) / 2.0;
		return roof(c, x0, z0, x1, z1, (x, z) -> (int) Math.floor(r - Math.hypot(x + 0.5 - cx, z + 0.5 - cz)) + 1, y, roof.pitch(Math.max(0.5, pitch)));
	}

	/**
	 * The general roof: every cell of a box lies as high as its {@link Depth} says ({@code roof.over} cells of the depth lie
	 * outside the walls and hang below {@code y}). Tiles missing by {@code roof.holes} show the rafters.
	 *
	 * @return the highest cell
	 */
	public static int roof(Canvas c, int x0, int z0, int x1, int z1, Depth depth, int y, Roof roof) {
		int top = y;
		Noise noise = new Noise(roof.seed * 31L + 5);

		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				int d = depth.at(x, z);

				if (d <= 0) {
					continue;
				}

				// Half blocks above y.
				int half = (int) Math.round((d - 1 - roof.over) * roof.pitch * 2.0);
				int h = y + Math.floorDiv(half, 2);
				Direction high = null;
				int best = d;

				for (Direction side : SIDES) {
					int other = depth.at(x + side.getStepX(), z + side.getStepZ());

					if (other > best) {
						best = other;
						high = side;
					}
				}

				if (high == null) {
					// An outer corner: its stairs look along one of the two edges, join() makes the corner of it.
					for (Direction side : SIDES) {
						Direction next = side.getClockWise();

						if (depth.at(x + side.getStepX() + next.getStepX(), z + side.getStepZ() + next.getStepZ()) > d) {
							high = side;
							break;
						}
					}
				}

				boolean hole = roof.holes > 0.0 && high != null && d > 1 && 0.5 + 0.5 * noise.at(x * 0.31, z * 0.31) * 1.6 > 1.0 - roof.holes * 2.4 && Noise.hash(x, h, z, roof.seed) < 0.85;
				BlockState state;

				if (hole) {
					state = Math.floorMod(high.getAxis() == Direction.Axis.X ? z : x, 3) == 0 && roof.rafters != null ? roof.rafters.stairs(high) : null;
				} else if (roof.pitch < 1.0) {
					state = Math.floorMod(half, 2) == 0 ? roof.tiles.slab() : roof.tiles.topSlab();
				} else if (high == null) {
					state = roof.tiles.slab();
				} else {
					state = roof.tiles.stairs(high);
				}

				if (state != null) {
					c.set(x, h, z, state);
				}

				if (roof.pitch > 1.0 && !hole) {
					// Steep: what the next course does not cover is filled with whole tiles.
					for (int k = 1; k < roof.pitch; k++) {
						if (d > 1) {
							c.set(x, h - k, z, roof.tiles.full());
						}
					}
				}

				top = Math.max(top, h);
			}
		}

		return top;
	}

	/**
	 * A ship's hull turned over as a roof: the keel along {@code keel}, its bows reaching {@code bow} cells over the end at the
	 * axis' positive side and tapering there. Hollow; planks or plates outside, a rib every fourth cell, a keel beam.
	 *
	 * @param y      the first free height above the walls
	 * @param height how high the keel lies over y
	 * @param skin   the planks or plates; {@code edge} smooths the steps (its slabs), {@code rib} the timbers
	 */
	public static int hullRoof(Canvas c, int x0, int y, int z0, int x1, int z1, Direction.Axis keel, int height, int bow, Paint skin, Family edge, BlockState rib) {
		boolean along = keel == Direction.Axis.X;
		double middle = along ? (z0 + z1 + 1) / 2.0 : (x0 + x1 + 1) / 2.0;
		double half = (along ? z1 - z0 + 1 : x1 - x0 + 1) / 2.0 + 1.0;
		int a0 = (along ? x0 : z0) - 1;
		int a1 = along ? x1 : z1;
		int end = a1 + bow;
		// The height of the skin over a cell in half blocks, or a small number outside.
		java.util.function.IntBinaryOperator skinAt = (a, b) -> {
			if (a < a0 || a > end) {
				return -9;
			}

			double t = Math.max(0.0, (a + 0.5 - a1 + 1.0) / (bow + 1.0));
			double w = half * Math.sqrt(Math.max(0.0, 1.0 - t * t * 0.98));
			double q = Math.abs(b + 0.5 - middle) / Math.max(0.6, w);

			if (q > 1.0) {
				return -9;
			}

			double h = height * (1.0 - 0.18 * t * t) * Math.pow(1.0 - Math.pow(q, 2.3), 0.62);
			return (int) Math.round((h - 1.0) * 2.0);
		};
		int b0 = (int) Math.floor(middle - half);
		int b1 = (int) Math.ceil(middle + half);

		for (int a = a0; a <= end; a++) {
			for (int b = b0; b <= b1; b++) {
				int top = skinAt.applyAsInt(a, b);

				if (top <= -9) {
					continue;
				}

				int low = Math.min(Math.min(skinAt.applyAsInt(a - 1, b), skinAt.applyAsInt(a + 1, b)), Math.min(skinAt.applyAsInt(a, b - 1), skinAt.applyAsInt(a, b + 1)));
				int from = y + Math.floorDiv(Math.max(low, -3), 2);
				int to = y + Math.floorDiv(top, 2);
				boolean inside = a >= (along ? x0 : z0) && a <= a1 && b >= (along ? z0 : x0) && b <= (along ? z1 : x1);
				boolean keelLine = Math.abs(b + 0.5 - middle) < 0.75;
				boolean frame = Math.floorMod(a - a0, 4) == 0;

				if (inside) {
					for (int h = y; h < from; h++) {
						place(c, along, a, h, b, a == a0 + 1 || a == a1 ? skin : (px, py, pz) -> AIR);
					}
				}

				// The stern stands open where nobody built: a wall of planks closes it.
				if (a == a0) {
					from = y - 1;
				}

				for (int h = Math.min(from, to); h <= to; h++) {
					BlockState beam = frame ? axis(rib, along ? Direction.Axis.Z : Direction.Axis.X) : null;
					place(c, along, a, h, b, beam != null ? (px, py, pz) -> beam : skin);
				}

				if (Math.floorMod(top, 2) == 1 && !keelLine && edge != null) {
					place(c, along, a, to + 1, b, (px, py, pz) -> edge.slab());
				}

				if (keelLine) {
					place(c, along, a, to + 1, b, (px, py, pz) -> axis(rib, keel));
				}
			}
		}

		return y + height;
	}

	private static void place(Canvas c, boolean along, int a, int y, int b, Paint paint) {
		int x = along ? a : b;
		int z = along ? b : a;
		BlockState state = paint.at(x, y, z);

		if (state != null) {
			c.set(x, y, z, state);
		}
	}

	/** A flat roof one can walk on: a floor over the walls, a parapet {@code high} blocks high (0: a kerb of slabs), a gap for a ladder at one corner. */
	public static void terrace(Canvas c, int x0, int y, int z0, int x1, int z1, Paint floor, Family parapet, int high) {
		c.fill(x0, y - 1, z0, x1, y - 1, z1, floor);

		if (high == 0) {
			c.walls(x0, y, z0, x1, y, z1, parapet.slab());
			return;
		}

		c.walls(x0, y, z0, x1, y + high - 1, z1, (px, py, pz) -> py == y + high - 1 && high > 1 && Math.floorMod(px + pz, 2) == 1 ? null : parapet.full());

		if (high == 1) {
			// Broken edges: a stone is missing here and there.
			c.walls(x0, y, z0, x1, y, z1, (px, py, pz) -> Noise.hash(px, py, pz, 77) < 0.12F ? parapet.slab() : null);
		}
	}

	/**
	 * A small gabled window in a roof: {@code x, y, z} the middle cell of its front (3 wide, its sill at y), {@code out} where it looks.
	 * It runs back into the slope until the roof covers it, and opens the loft behind.
	 */
	public static void dormer(Canvas c, int x, int y, int z, Direction out, Style s) {
		Direction side = out.getClockWise();
		Direction in = out.getOpposite();

		for (int k = 0; k < 6; k++) {
			for (int i = -1; i <= 1; i++) {
				int px = x + in.getStepX() * k + side.getStepX() * i;
				int pz = z + in.getStepZ() * k + side.getStepZ() * i;

				for (int h = 0; h < 2; h++) {
					if (k == 0 || i != 0 && c.open(px, y + h, pz)) {
						c.set(px, y + h, pz, i != 0 && k == 0 && s.post != null ? s.post : s.wall.at(px, y + h, pz));
					} else if (i == 0 && k > 0 && k < 4) {
						c.air(px, y + h, pz);
					}
				}

				if (k == 0) {
					c.down(px, y - 1, pz, (a, b, d) -> b > y - 3 ? s.wall.at(a, b, d) : null);
				}
			}
		}

		c.set(x, y, z, Blocks.GLASS_PANE);
		c.set(x, y + 1, z, Blocks.GLASS_PANE);

		// Its own little roof, one cell over the front.
		for (int k = -1; k < 7; k++) {
			for (int i = -2; i <= 2; i++) {
				int px = x + in.getStepX() * k + side.getStepX() * i;
				int pz = z + in.getStepZ() * k + side.getStepZ() * i;
				int h = y + 3 - Math.abs(i);

				if (k > 0 && !c.open(px, h, pz)) {
					continue;
				}

				c.set(px, h, pz, i == 0 ? s.roof.slab() : s.roof.stairs(i < 0 ? side : side.getOpposite()));

				if (i == 0) {
					c.set(px, h - 1, pz, k == 0 ? s.wall.at(px, h - 1, pz) : AIR);
				}
			}
		}
	}

	/** A chimney on a roof: {@code x, y, z} its lowest cell (it may start inside the house), {@code height} cells; three forms by the seed. */
	public static void chimney(Canvas c, int x, int y, int z, int height, Style s, int seed) {
		Paint brick = Canvas.worn(seed, 0.2F, s.stone == OsmaraBlocks.STEEL ? OsmaraBlocks.QUAY : s.stone, OsmaraBlocks.BARNACLE_STONE, Blocks.CRACKED_NETHER_BRICKS);
		Family cap = s.stone.wall != null ? s.stone : OsmaraBlocks.QUAY;

		switch (Math.floorMod(seed, 3)) {
			case 0 -> {
				c.fill(x, y, z, x, y + height - 1, z, brick);
				c.set(x, y + height, z, cap.wall);
				c.set(x, y + height + 1, z, cap.slab());
			}
			case 1 -> {
				// Two flues side by side.
				c.fill(x, y, z, x + 1, y + height - 2, z, brick);
				c.set(x, y + height - 1, z, cap.wall);
				c.set(x + 1, y + height - 1, z, cap.wall);
				c.set(x, y + height, z, cap.wall);
			}
			default -> {
				c.fill(x, y, z, x, y + height - 2, z, brick);
				c.prop("exhaust", x + 0.5, y + height - 1, z + 0.5, 0.0F, seed);
			}
		}
	}

	// --- Windows and doors ---------------------------------------------------------------------------

	/** Kinds of windows; the size of the hole is in brackets (wide x high). */
	public enum Window {
		/** One pane with a sill (1 x 1). */
		SMALL(1, 1),
		/** One wide, two high, shutters at its sides, a sill (1 x 2). */
		SHUTTERED(1, 2),
		/** The same, two wide; x, y, z is the cell left of the middle as {@code out.getClockWise()} goes (2 x 2). */
		WIDE(2, 2),
		/** A round ship's window as a prop on the solid wall, inside and outside (no hole). */
		PORTHOLE(0, 0),
		/** A great round one framed in stone (3 x 3, the corners filled). */
		ROUND(3, 3),
		/** Tall, with a round top (1 x 3 and a stone arch). */
		TALL(1, 3),
		/** Bars instead of glass, for cellars and stores (1 x 1). */
		BARRED(1, 1),
		/** Boarded up (1 x 2). */
		BOARDED(1, 2),
		/** A bay with glass on its sides, three wide outside (1 x 2). */
		BAY_SMALL(1, 2),
		/** A bay five wide with a bench's room in it (3 x 2). */
		BAY(3, 2),
		/** A shop's: three wide, an awning over it (3 x 2). */
		SHOP(3, 2);

		final int wide;
		final int high;

		Window(int wide, int high) {
			this.wide = wide;
			this.high = high;
		}
	}

	/**
	 * A window in a wall one block thick. {@code x, y, z}: the wall cell in the middle of its lowest row (for {@link Window#ROUND} too),
	 * {@code out} the outside.
	 */
	public static void window(Canvas c, Window kind, int x, int y, int z, Direction out, Style s, int seed) {
		Direction side = out.getClockWise();
		int ox = out.getStepX();
		int oz = out.getStepZ();

		if (kind == Window.PORTHOLE) {
			boolean lit = Noise.hash(x, y, z, seed) < 0.3F;
			c.prop(lit ? "porthole_lit" : "porthole", x + ox + 0.5, y, z + oz + 0.5, yaw(out), seed);
			c.prop("porthole", x - ox + 0.5, y, z - oz + 0.5, yaw(out.getOpposite()), 0);
			return;
		}

		int from = kind.wide == 2 ? 0 : -(kind.wide / 2);
		int to = kind.wide == 2 ? 1 : kind.wide / 2;
		BlockState glass = (kind == Window.BARRED ? Blocks.IRON_BARS : Blocks.GLASS_PANE).defaultBlockState();
		boolean bay = kind == Window.BAY || kind == Window.BAY_SMALL;

		for (int i = from; i <= to; i++) {
			for (int h = 0; h < kind.high; h++) {
				c.set(x + side.getStepX() * i, y + h, z + side.getStepZ() * i, bay ? AIR : glass);
			}
		}

		switch (kind) {
			case SMALL, BARRED -> sill(c, x, y, z, out, s);
			case SHUTTERED, WIDE -> {
				sill(c, x, y, z, out, s);

				if (kind == Window.WIDE) {
					sill(c, x + side.getStepX(), y, z + side.getStepZ(), out, s);
				}

				for (int h = 0; h < 2; h++) {
					// (One hangs half shut or is gone, now and then.)
					float r = Noise.hash(x, y, z, seed + 2);

					for (int i : new int[] {from - 1, to + 1}) {
						if (r < 0.1F && i > 0) {
							continue;
						}

						int px = x + ox + side.getStepX() * i;
						int pz = z + oz + side.getStepZ() * i;

						if (c.isAir(px, y + h, pz) && !c.open(px - ox, y + h, pz - oz)) {
							c.set(px, y + h, pz, shutter(s.wood, out, true, false));
						}
					}
				}
			}
			case BOARDED -> {
				sill(c, x, y, z, out, s);
				c.set(x + ox, y + 1, z + oz, shutter(s.wood, out, true, false));

				if (Noise.hash(x, y, z, seed + 3) < 0.6F) {
					c.set(x + ox, y, z + oz, shutter(OsmaraBlocks.DRIFTWOOD, out, true, false));
				}
			}
			case ROUND -> {
				for (int i = -1; i <= 1; i += 2) {
					Direction to2 = i < 0 ? side.getOpposite() : side;
					c.set(x + side.getStepX() * i, y, z + side.getStepZ() * i, s.stone.stairs(to2));
					c.set(x + side.getStepX() * i, y + 2, z + side.getStepZ() * i, s.stone.stairs(to2, true));
				}
			}
			case TALL -> {
				sill(c, x, y, z, out, s);
				c.set(x + side.getStepX(), y + 2, z + side.getStepZ(), s.stone.full());
				c.set(x - side.getStepX(), y + 2, z - side.getStepZ(), s.stone.full());
				c.set(x, y + 3, z, s.stone.full());
				c.set(x + side.getStepX(), y + 3, z + side.getStepZ(), s.stone.stairs(side.getOpposite()));
				c.set(x - side.getStepX(), y + 3, z - side.getStepZ(), s.stone.stairs(side));
			}
			case BAY, BAY_SMALL -> bay(c, x, y, z, out, s, to + 1);
			case SHOP -> {
				for (int i = -1; i <= 1; i++) {
					c.set(x + side.getStepX() * i, y - 1, z + side.getStepZ() * i, s.wood.full());
				}

				c.prop("awning_3", x + ox + 0.5, y + 2, z + oz + 0.5, yaw(out), seed);
			}
			default -> {
			}
		}
	}

	/** The thin board under a window, outside. */
	private static void sill(Canvas c, int x, int y, int z, Direction out, Style s) {
		if (c.isAir(x + out.getStepX(), y - 1, z + out.getStepZ())) {
			c.set(x + out.getStepX(), y - 1, z + out.getStepZ(), shutter(s.wood, out, false, true));
		}
	}

	/** A shutter flat against the wall behind it ({@code open}), or a thin board lying in the lower or upper part of a cell. */
	public static BlockState shutter(Family wood, Direction out, boolean open, boolean top) {
		return wood.trapdoor.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, out).setValue(BlockStateProperties.OPEN, open).setValue(BlockStateProperties.HALF,
				top ? Half.TOP : Half.BOTTOM);
	}

	private static void bay(Canvas c, int x, int y, int z, Direction out, Style s, int half) {
		Direction side = out.getClockWise();
		Direction in = out.getOpposite();

		for (int i = -half; i <= half; i++) {
			int px = x + out.getStepX() + side.getStepX() * i;
			int pz = z + out.getStepZ() + side.getStepZ() * i;
			c.set(px, y - 1, pz, s.wood.full());
			c.set(px, y - 2, pz, s.wood.stairs(in, true));
			c.set(px, y + 2, pz, s.roof.stairs(in));

			for (int h = 0; h < 2; h++) {
				BlockState pane = Blocks.GLASS_PANE.defaultBlockState();

				if (Math.abs(i) == half) {
					// (The end panes run back to the wall.)
					pane = pane.setValue(connection(in), true);
				}

				c.set(px, y + h, pz, pane);
			}
		}

		// The sill inside.
		for (int i = -half + 1; i < half; i++) {
			c.set(x + side.getStepX() * i, y - 1, z + side.getStepZ() * i, s.wood.full());
		}
	}

	/** Kinds of doors. */
	public enum Door {
		/** A doorway without a door (1 x 2). */
		OPEN,
		/** A door between two posts under a lintel. */
		PLAIN,
		/** The same with a small roof on brackets over it. */
		HOOD,
		/** With a porch: steps, two posts, a roof two deep. */
		PORCH,
		/** Two doors side by side; x, y, z is the left one as {@code out.getClockWise()} goes. */
		DOUBLE,
		/** In a round stone arch. */
		ARCH
	}

	/**
	 * A door: {@code x, y, z} the wall cell of its lower half (y: the feet inside), {@code out} the outside. Steps lead down to
	 * the ground when that lies lower (up to 8).
	 */
	public static void door(Canvas c, Door kind, int x, int y, int z, Direction out, Style s, int seed) {
		Direction side = out.getClockWise();
		Direction in = out.getOpposite();
		int wide = kind == Door.DOUBLE ? 2 : 1;
		BlockState post = s.post != null ? s.post : s.stone.full();

		for (int i = -1; i <= wide; i++) {
			int px = x + side.getStepX() * i;
			int pz = z + side.getStepZ() * i;
			boolean hole = i >= 0 && i < wide;

			for (int h = 0; h < 2; h++) {
				if (!hole) {
					c.set(px, y + h, pz, kind == Door.ARCH ? s.stone.full() : post);
				} else if (kind == Door.OPEN) {
					c.air(px, y + h, pz);
				} else {
					BlockState door = s.wood.door(in, h == 1, false);

					if (wide == 2 && i == 0) {
						door = door.setValue(BlockStateProperties.DOOR_HINGE, net.minecraft.world.level.block.state.properties.DoorHingeSide.RIGHT);
					}

					c.set(px, y + h, pz, door);
				}
			}

			c.set(px, y + 2, pz, kind == Door.ARCH ? s.stone.full() : axis(post, side.getAxis()));
			c.set(px, y - 1, pz, s.stone.full());

			// Room to stand before it.
			for (int h = 0; h < 3; h++) {
				if (hole) {
					c.air(px + out.getStepX(), y + h, pz + out.getStepZ());
				}
			}
		}

		int ox = out.getStepX();
		int oz = out.getStepZ();

		switch (kind) {
			case HOOD -> {
				for (int i = -1; i <= 1; i++) {
					int px = x + ox + side.getStepX() * i;
					int pz = z + oz + side.getStepZ() * i;
					c.set(px, y + 3, pz, s.roof.stairs(in));

					if (i != 0) {
						c.set(px, y + 2, pz, s.wood.stairs(in, true));
					}
				}
			}
			case PORCH -> {
				for (int k = 1; k <= 3; k++) {
					for (int i = -2; i <= 2; i++) {
						int px = x + ox * k + side.getStepX() * i;
						int pz = z + oz * k + side.getStepZ() * i;
						// (Flat, in half steps: it must not hide the door and the storey above.)
						c.set(px, k == 3 ? y + 2 : y + 3, pz, k == 2 ? s.roof.slab() : s.roof.topSlab());

						if (k < 3 && Math.abs(i) < 2) {
							c.set(px, y - 1, pz, s.stone.full());
							c.down(px, y - 2, pz, s.foot);
							c.clear(px, y, pz, px, y + 2, pz);

							if (k == 2 && i != 0) {
								c.fill(px, y, pz, px, y + 2, pz, s.wood.fence);
							}
						}
					}
				}

				steps(c, x + ox * 3, y, z + oz * 3, out, 1, s.stone, s.foot);
				return;
			}
			case ARCH -> {
				c.set(x, y + 3, z, s.stone.full());
				c.set(x + side.getStepX(), y + 3, z + side.getStepZ(), s.stone.stairs(side.getOpposite()));
				c.set(x - side.getStepX(), y + 3, z - side.getStepZ(), s.stone.stairs(side));
			}
			default -> {
			}
		}

		steps(c, x + ox, y, z + oz, out, wide, s.stone, s.foot);
	}

	/**
	 * Steps from a doorstep down to the ground: {@code x, y, z} the first cell before the door (y: the feet inside), leading away to
	 * {@code out}, {@code width} wide towards {@code out.getClockWise()}. Nothing happens where the ground is level with the floor.
	 */
	public static void steps(Canvas c, int x, int y, int z, Direction out, int width, Family stone, Paint fill) {
		Direction side = out.getClockWise();

		for (int i = 0; i < width; i++) {
			for (int k = 0; k < 8; k++) {
				int px = x + out.getStepX() * k + side.getStepX() * i;
				int pz = z + out.getStepZ() * k + side.getStepZ() * i;
				int py = y - 1 - k;

				if (!c.open(px, py, pz)) {
					break;
				}

				c.set(px, py, pz, stone.stairs(out.getOpposite()));
				c.down(px, py - 1, pz, fill);
			}
		}
	}

	// --- Stairs --------------------------------------------------------------------------------------

	/**
	 * A flight of stairs along corners: each {@code {x, y, z}} is the middle cell of a landing (y: the feet). Between two of them it
	 * runs straight; length left over becomes landings between (after seven steps at the latest where there is room). Corners that do
	 * not lie on one line get a landing between. Going up more than along is not possible (use {@link #spiral}).
	 *
	 * @param width cells wide
	 * @param fill  what stands below, down to the ground, or null: the flight hangs free, its underside sloped
	 * @param rail  a fence or wall along both sides (outside the width), or null
	 */
	public static void stairs(Canvas c, Family stone, Paint fill, BlockState rail, int width, int[]... corners) {
		for (int i = 0; i + 1 < corners.length; i++) {
			int[] a = corners[i];
			int[] b = corners[i + 1];

			if (a[0] != b[0] && a[2] != b[2]) {
				int dx = Math.abs(b[0] - a[0]);
				int dz = Math.abs(b[2] - a[2]);
				int rise = Math.clamp(Math.round((b[1] - a[1]) * dx / (float) (dx + dz)), -dx, dx);
				int[] corner = {b[0], a[1] + rise, a[2]};
				leg(c, stone, fill, rail, width, a, corner);
				landing(c, stone, fill, rail, width, corner);
				leg(c, stone, fill, rail, width, corner, b);
			} else {
				leg(c, stone, fill, rail, width, a, b);
			}

			landing(c, stone, fill, rail, width, b);
		}
	}

	private static void landing(Canvas c, Family stone, Paint fill, BlockState rail, int width, int[] at) {
		int lo = -(width - 1) / 2;

		for (int i = lo; i < lo + width; i++) {
			for (int j = lo; j < lo + width; j++) {
				flat(c, stone, fill, at[0] + i, at[1], at[2] + j);
			}
		}
	}

	private static void flat(Canvas c, Family stone, Paint fill, int x, int y, int z) {
		c.clear(x, y, z, x, y + 2, z);
		c.set(x, y - 1, z, stone.full());

		if (fill != null) {
			c.down(x, y - 2, z, fill);
		}
	}

	private static void leg(Canvas c, Family stone, Paint fill, BlockState rail, int width, int[] a, int[] b) {
		int n = Math.abs(b[0] - a[0]) + Math.abs(b[2] - a[2]);
		int rise = b[1] - a[1];

		if (Math.abs(rise) > n) {
			throw new IllegalArgumentException("Stairs too steep: " + rise + " up in " + n);
		}

		if (n == 0) {
			return;
		}

		Direction dir = b[0] != a[0] ? b[0] > a[0] ? Direction.EAST : Direction.WEST : b[2] > a[2] ? Direction.SOUTH : Direction.NORTH;
		Direction side = dir.getClockWise();
		int lo = -(width - 1) / 2;
		int feet = a[1];
		int since = 0;

		for (int k = 1; k <= n; k++) {
			int left = Math.abs(b[1] - feet);
			boolean step = left > 0 && !(since >= 7 && n - k + 1 > left);
			since = step ? since + 1 : 0;

			for (int i = lo - 1; i <= lo + width; i++) {
				int x = a[0] + dir.getStepX() * k + side.getStepX() * i;
				int z = a[2] + dir.getStepZ() * k + side.getStepZ() * i;
				boolean cheek = i < lo || i == lo + width;

				if (cheek && rail == null) {
					continue;
				}

				if (!step) {
					if (cheek) {
						c.set(x, feet - 1, z, stone.full());
						c.set(x, feet, z, rail);
					} else {
						flat(c, stone, null, x, feet, z);
					}

					if (fill != null) {
						c.down(x, feet - 2, z, fill);
					}

					continue;
				}

				int cell = rise > 0 ? feet : feet - 1;
				Direction high = rise > 0 ? dir : dir.getOpposite();
				c.clear(x, cell + 1, z, x, cell + 3, z);

				if (cheek) {
					c.set(x, cell, z, stone.full());
					c.set(x, cell + 1, z, rail);
				} else {
					c.set(x, cell, z, stone.stairs(high));
				}

				if (fill != null) {
					c.down(x, cell - 1, z, fill);
				} else if (c.open(x, cell - 1, z)) {
					c.set(x, cell - 1, z, stone.stairs(high.getOpposite(), true));
				}
			}

			if (step) {
				feet += rise > 0 ? 1 : -1;
			}
		}
	}

	/**
	 * A winding stair round a post, for towers: from the feet's height {@code y} up to {@code top}, half a block per cell, a full turn every
	 * four blocks; {@code radius} in whole cells (1: a shaft of 3 x 3, 2: 5 x 5). Clears its shaft.
	 */
	public static void spiral(Canvas c, int x, int y, int z, int radius, int top, Family family, BlockState post) {
		for (int i = -radius; i <= radius; i++) {
			for (int j = -radius; j <= radius; j++) {
				if (i == 0 && j == 0) {
					c.fill(x, y, z, x, top + 1, z, post);
					continue;
				}

				if (Math.hypot(i, j) > radius + 0.5) {
					continue;
				}

				c.clear(x + i, y, z + j, x + i, top + 2, z + j);
				double turn = (Math.atan2(j, i) / (Math.PI * 2.0) + 1.0) % 1.0;

				for (int k = 0; k <= (top - y) / 4 + 1; k++) {
					// Half blocks over the feet at the foot: 1 is the first slab.
					int half = (int) Math.floor((k + turn) * 8.0) + 1;
					int cell = y + (half - 1) / 2;

					if (cell < top && y + half / 2.0 <= top) {
						c.set(x + i, cell, z + j, half % 2 == 1 ? family.slab() : family.topSlab());
					}
				}
			}
		}
	}

	/** A ladder up a wall: from y to {@code top} (both included) in the cells before it; {@code out} as for windows. */
	public static void ladder(Canvas c, int x, int y, int z, Direction out, int top) {
		c.fill(x, y, z, x, top, z, Canvas.facing(Blocks.LADDER, out));
	}

	// --- Balconies, rails, arches, pillars -----------------------------------------------------------

	/**
	 * A balcony before a wall: {@code x, y, z} the wall cell in its middle (y: the feet on it), {@code width} cells wide (odd), {@code depth} deep, with rail and
	 * brackets. Give it a {@link #door}.
	 */
	public static void balcony(Canvas c, int x, int y, int z, Direction out, int width, int depth, Family wood) {
		Direction side = out.getClockWise();
		int half = width / 2;

		for (int k = 1; k <= depth; k++) {
			for (int i = -half; i <= half; i++) {
				int px = x + out.getStepX() * k + side.getStepX() * i;
				int pz = z + out.getStepZ() * k + side.getStepZ() * i;
				c.set(px, y - 1, pz, wood.topSlab());

				if (k == depth || Math.abs(i) == half) {
					c.set(px, y, pz, wood.fence);
				}

				if (k == 1 && (Math.abs(i) == half || i == 0 && width > 5)) {
					c.set(px, y - 1, pz, wood.full());
					c.set(px, y - 2, pz, wood.stairs(out.getOpposite(), true));
				}
			}
		}
	}

	/**
	 * A rail along a path of corners {@code {x, y, z}} (y: the cell it stands in); between two corners of different height it climbs evenly.
	 * {@code rail}: a fence, wall, iron bars. {@code gaps}: the share of missing pieces.
	 */
	public static void railing(Canvas c, BlockState rail, double gaps, int[]... path) {
		for (int i = 0; i + 1 < path.length; i++) {
			int[] a = path[i];
			int[] b = path[i + 1];
			int n = Math.max(1, Math.max(Math.abs(b[0] - a[0]), Math.abs(b[2] - a[2])));

			for (int k = 0; k <= n; k++) {
				int x = Math.round(a[0] + (b[0] - a[0]) * k / (float) n);
				int y = Math.round(a[1] + (b[1] - a[1]) * k / (float) n);
				int z = Math.round(a[2] + (b[2] - a[2]) * k / (float) n);

				if (Noise.hash(x, y, z, 311) >= gaps && c.open(x, y, z)) {
					c.set(x, y, z, rail);
				}
			}
		}
	}

	/** A fence on the ground along corners {@code {x, z}}, a higher post at every fourth cell, some pieces gone. {@code from}: look for the ground below this height. */
	public static void fence(Canvas c, Family wood, double gaps, int from, int[]... path) {
		int count = 0;

		for (int i = 0; i + 1 < path.length; i++) {
			int[] a = path[i];
			int[] b = path[i + 1];
			int n = Math.max(1, Math.max(Math.abs(b[0] - a[0]), Math.abs(b[1] - a[1])));

			for (int k = 0; k < n + (i + 2 == path.length ? 1 : 0); k++) {
				int x = Math.round(a[0] + (b[0] - a[0]) * k / (float) n);
				int z = Math.round(a[1] + (b[1] - a[1]) * k / (float) n);
				int y = c.top(x, z, from) + 1;
				boolean post = k == 0 || count % 5 == 0;
				count++;

				if (!post && Noise.hash(x, y, z, 312) < gaps) {
					continue;
				}

				c.set(x, y, z, wood.fence);

				// Taller posts at the corners and now and then between.
				if (post && Noise.hash(x, y, z, 313) < 0.75F) {
					c.set(x, y + 1, z, wood.fence);
				}
			}
		}
	}

	/** A pillar {@code height} cells high with a base and a capital; {@code wide}: both reach one cell out on every side. */
	public static void pillar(Canvas c, int x, int y, int z, int height, Family stone, boolean wide) {
		c.fill(x, y, z, x, y + height - 1, z, wide || stone.wall == null ? stone.full() : stone.wall.defaultBlockState());
		c.set(x, y, z, stone.full());
		c.set(x, y + height - 1, z, stone.full());

		if (!wide) {
			return;
		}

		for (Direction side : SIDES) {
			int px = x + side.getStepX();
			int pz = z + side.getStepZ();

			if (c.open(px, y, pz)) {
				c.set(px, y, pz, stone.stairs(side.getOpposite()));
			}

			if (c.open(px, y + height - 1, pz)) {
				c.set(px, y + height - 1, pz, stone.stairs(side.getOpposite(), true));
			}

			// The corners between them.
			Direction next = side.getClockWise();

			if (c.open(px + next.getStepX(), y, pz + next.getStepZ())) {
				c.set(px + next.getStepX(), y, pz + next.getStepZ(), stone.slab());
			}
		}
	}

	/**
	 * An opening with a round top through a wall: {@code x, y, z} the cell in the middle of its foot, {@code out} the way through, {@code width} cells (odd),
	 * {@code height} at its middle, {@code depth} cells thick (inwards). A frame of {@code stone} runs round its front.
	 */
	public static void arch(Canvas c, int x, int y, int z, Direction out, int width, int height, int depth, Family stone) {
		Direction side = out.getClockWise();
		int half = width / 2;

		for (int k = 0; k < depth; k++) {
			for (int i = -half - 1; i <= half + 1; i++) {
				int px = x - out.getStepX() * k + side.getStepX() * i;
				int pz = z - out.getStepZ() * k + side.getStepZ() * i;
				// How much lower the arch is at this cell.
				double q = Math.min(1.0, Math.abs(i) / (half + 0.8));
				int high = height - (int) Math.round((1.0 - Math.sqrt(1.0 - q * q)) * Math.min(half + 0.4, height - 1.0));
				int nearer = i == 0 ? high : height - (int) Math.round((1.0 - Math.sqrt(1.0 - Math.pow((Math.abs(i) - 1) / (half + 0.8), 2.0))) * Math.min(half + 0.4, height - 1.0));

				if (Math.abs(i) > half) {
					if (k == 0) {
						c.fill(px, y, pz, px, y + height, pz, (a, b, d) -> stone.full());
					}

					continue;
				}

				for (int h = 0; h < high; h++) {
					c.air(px, y + h, pz);
				}

				Direction to = i < 0 ? side.getOpposite() : side;

				for (int h = high; h <= height; h++) {
					if (k == 0 || h == high) {
						c.set(px, y + h, pz, h == high && nearer > high ? stone.stairs(to, true) : stone.full());
					}
				}
			}
		}
	}

	/**
	 * A row of arches one walks under: {@code count} openings of {@code width} from the pillar at {@code x, y, z} on along {@code along}; above them
	 * {@code above} courses of {@code wall}. One cell thick.
	 */
	public static void arcade(Canvas c, int x, int y, int z, Direction along, int count, int width, int height, Family stone, Paint wall, int above) {
		int length = count * (width + 1);

		for (int i = 0; i <= length; i++) {
			int px = x + along.getStepX() * i;
			int pz = z + along.getStepZ() * i;
			int in = i % (width + 1);

			if (in == 0) {
				c.fill(px, y + 1, pz, px, y + height, pz, stone.wall != null ? stone.wall.defaultBlockState() : stone.full());
				c.set(px, y, pz, stone.full());
				c.set(px, y + height - 1, pz, stone.full());
			} else if (in == 1 || in == width) {
				c.set(px, y + height - 1, pz, stone.stairs(in == 1 ? along.getOpposite() : along, true));
			}

			c.set(px, y + height, pz, stone.full());

			for (int h = 1; h <= above; h++) {
				c.set(px, y + height + h, pz, wall.at(px, y + height + h, pz));
			}
		}
	}

	// --- What stands in the air ----------------------------------------------------------------------

	/**
	 * Posts under a floor that stands over a slope, a shore or a drop: every {@code every} cells below {@code y} (the cell right under the floor) down to
	 * the ground, tied by beams every sixth block, brackets at their heads.
	 */
	public static void stilts(Canvas c, int x0, int y, int z0, int x1, int z1, int every, Family wood, BlockState log) {
		List<int[]> posts = new ArrayList<>();

		for (int x : line(x0, x1, every)) {
			for (int z : line(z0, z1, every)) {
				if (!c.open(x, y, z)) {
					continue;
				}

				posts.add(new int[] {x, z});
				c.down(x, y, z, (px, py, pz) -> axis(log, Direction.Axis.Y));

				for (Direction side : SIDES) {
					int px = x + side.getStepX();
					int pz = z + side.getStepZ();

					if (px >= x0 && px <= x1 && pz >= z0 && pz <= z1 && c.isAir(px, y, pz)) {
						c.set(px, y, pz, wood.stairs(side.getOpposite(), true));
					}
				}
			}
		}

		// Ties between neighbours, some lost.
		for (int[] a : posts) {
			for (int[] b : posts) {
				boolean x = b[0] > a[0] && b[0] - a[0] <= every && b[1] == a[1];
				boolean z = b[1] > a[1] && b[1] - a[1] <= every && b[0] == a[0];

				if (!x && !z) {
					continue;
				}

				for (int h = y - 5; h > y - 60; h -= 6) {
					if (c.open(a[0] + (x ? 1 : 0), h, a[1] + (z ? 1 : 0)) && !c.open(a[0], h, a[1]) && !c.open(b[0], h, b[1]) && Noise.hash(a[0], h, a[1], x ? 5 : 6) < 0.8F) {
						c.fill(a[0] + (x ? 1 : 0), h, a[1] + (z ? 1 : 0), b[0] - (x ? 1 : 0), h, b[1] - (z ? 1 : 0), axis(log, x ? Direction.Axis.X : Direction.Axis.Z));
					}
				}
			}
		}
	}

	private static int[] line(int from, int to, int every) {
		int n = Math.max(1, Math.round((to - from) / (float) every));
		int[] at = new int[n + 1];

		for (int i = 0; i <= n; i++) {
			at[i] = from + Math.round((to - from) * i / (float) n);
		}

		return at;
	}

	/** One slanting brace that carries something {@code length} cells out from a cliff or wall: {@code x, y, z} the wall cell at the carried floor's level. */
	public static void brace(Canvas c, int x, int y, int z, Direction out, int length, Family wood, BlockState log) {
		for (int i = 1; i <= length; i++) {
			int px = x + out.getStepX() * i;
			int pz = z + out.getStepZ() * i;
			c.set(px, y, pz, axis(log, out.getAxis()));

			if (i < length) {
				c.set(px, y - length + i, pz, wood.stairs(out.getOpposite(), true));

				if (y - length + i + 1 < y) {
					c.set(px, y - length + i + 1, pz, wood.stairs(out));
				}
			}
		}
	}

	// --- Pipes, cables, lines ------------------------------------------------------------------------

	/** The yaw of a prop that hangs on a wall and looks to {@code out}. */
	public static float yaw(Direction out) {
		return switch (out) {
			case WEST -> 90.0F;
			case NORTH -> 180.0F;
			case EAST -> -90.0F;
			default -> 0.0F;
		};
	}

	/**
	 * A pipe or a bundle of cables along a wall: {@code what} is "pipe" or "cable", the corners {@code {x, y, z}} are cells right before the wall that looks to
	 * {@code out}; each leg goes straight up, down or along the wall. Pipes bend at the corners, cables meet in a junction box.
	 * {@code paint}: 0 to 7 (pipes).
	 */
	public static void run(Canvas c, String what, int paint, Direction out, int[]... corners) {
		boolean pipe = what.equals("pipe");
		// Which way a prop's +x points on this wall.
		Direction right = out.getCounterClockWise();

		for (int i = 0; i + 1 < corners.length; i++) {
			int[] a = corners[i];
			int[] b = corners[i + 1];
			boolean up = a[1] != b[1];
			int n = Math.abs(b[0] - a[0]) + Math.abs(b[1] - a[1]) + Math.abs(b[2] - a[2]);
			int sx = Integer.signum(b[0] - a[0]);
			int sy = Integer.signum(b[1] - a[1]);
			int sz = Integer.signum(b[2] - a[2]);
			int k = i == 0 ? 0 : 1;
			int end = i + 2 == corners.length ? n : n - 1;

			while (k <= end) {
				int piece = end - k + 1 >= 4 ? 4 : end - k + 1 >= 2 ? 2 : 1;
				// The middle of the piece.
				double m = k + (piece - 1) / 2.0;
				double x = a[0] + sx * m + 0.5;
				double z = a[2] + sz * m + 0.5;
				int variant = pipe ? paint & 7 | (int) (Noise.hash(a[0] + k, a[1], a[2], 5) * 64) << 3 : paint;

				if (up) {
					c.prop(what + "_up_" + piece, x, Math.min(a[1] + sy * k, a[1] + sy * (k + piece - 1)), z, yaw(out), variant);
				} else {
					c.prop(what + "_" + piece, x, a[1], z, yaw(out), variant);
				}

				k += piece;
			}

			if (i + 2 < corners.length) {
				int[] d = corners[i + 2];
				boolean next = d[1] != b[1];

				if (!pipe || next == up) {
					c.prop("junction_box", b[0] + 0.5, b[1], b[2] + 0.5, yaw(out), paint);
				} else {
					// One leg is level, the other upright: where do they go from here?
					int level = up ? Integer.signum((d[0] - b[0]) * right.getStepX() + (d[2] - b[2]) * right.getStepZ()) : -(sx * right.getStepX() + sz * right.getStepZ());
					int rise = up ? -sy : Integer.signum(d[1] - b[1]);
					c.prop("pipe_bend", b[0] + 0.5, b[1], b[2] + 0.5, yaw(out), (level > 0 ? 1 : 0) | (rise > 0 ? 0 : 2) | (paint & 7) << 2);
				}
			}
		}
	}

	/**
	 * A line between two points in the open: {@code id} is one of the {@code span_*} props (rope, cable, flags, laundry, nets, lights, pipe), {@code style} 0 to 15.
	 * Lines longer than 15 blocks are made of several that hang through together.
	 */
	public static void span(Canvas c, String id, double ax, double ay, double az, double bx, double by, double bz, int style) {
		double length = Math.hypot(bx - ax, bz - az);
		int n = Math.max(1, (int) Math.ceil(Math.max(length / 15.0, Math.abs(by - ay) / 7.5)));
		boolean stiff = id.equals("span_pipe");

		for (int i = 0; i < n; i++) {
			double s = i / (double) n;
			double t = (i + 1) / (double) n;
			double sag = stiff ? 0.0 : length * 0.06;
			double ya = ay + (by - ay) * s - 4.0 * s * (1.0 - s) * sag;
			double yb = ay + (by - ay) * t - 4.0 * t * (1.0 - t) * sag;
			double dx = (bx - ax) / n;
			double dz = (bz - az) / n;
			c.prop(id, ax + dx * (i + 0.5), (ya + yb) / 2.0, az + dz * (i + 0.5), (float) Math.toDegrees(Math.atan2(dz, dx)), CommonProps.span(length / n, yb - ya, style));
		}
	}

	/**
	 * Sweeps up what hangs in the air when things have fallen to ruin or were cut: groups of at most {@code most} blocks in the box
	 * which touch nothing else that one sees (with a side or an edge). What holds on to a prop is not seen here: leave its box out.
	 */
	public static void crumbs(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, int most) {
		java.util.Set<BlockPos> done = new java.util.HashSet<>();

		for (BlockPos start : BlockPos.betweenClosed(x0, y0, z0, x1, y1, z1)) {
			if (!solid(c.get(start.getX(), start.getY(), start.getZ())) || done.contains(start)) {
				continue;
			}

			List<BlockPos> group = new ArrayList<>(List.of(start.immutable()));
			java.util.Set<BlockPos> in = new java.util.HashSet<>(group);

			for (int i = 0; i < group.size() && group.size() <= most; i++) {
				BlockPos at = group.get(i);
				BlockState state = c.get(at.getX(), at.getY(), at.getZ());

				for (BlockPos next : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, 1, 1))) {
					if (!in.contains(next)) {
						BlockState other = c.get(next.getX(), next.getY(), next.getZ());

						if (solid(other) && touch(state, other, next.getX() - at.getX(), next.getY() - at.getY(), next.getZ() - at.getZ())) {
							in.add(next.immutable());
							group.add(next.immutable());
						}
					}
				}
			}

			done.addAll(group);

			if (group.size() <= most) {
				for (BlockPos at : group) {
					c.air(at.getX(), at.getY(), at.getZ());
				}
			}
		}
	}

	private static boolean solid(BlockState state) {
		return !state.isAir() && !state.is(Blocks.BARRIER) && !state.is(Blocks.LIGHT) && !OsmaraBlocks.anchor(state) && state.getFluidState().isEmpty();
	}

	/** Whether what one sees of two neighbours touches. */
	private static boolean touch(BlockState one, BlockState other, int dx, int dy, int dz) {
		for (AABB a : one.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs()) {
			for (AABB b : other.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs()) {
				double x = Math.min(a.maxX, b.maxX + dx) - Math.max(a.minX, b.minX + dx);
				double y = Math.min(a.maxY, b.maxY + dy) - Math.max(a.minY, b.minY + dy);
				double z = Math.min(a.maxZ, b.maxZ + dz) - Math.max(a.minZ, b.minZ + dz);

				if (x > -0.045 && y > -0.045 && z > -0.045 && Math.max(x, Math.max(y, z)) > 0.1) {
					return true;
				}
			}
		}

		return false;
	}

	/** A post on the ground under a point in the open, as high as the point: a line is made fast to it. */
	public static void pole(Canvas c, double x, double y, double z) {
		double foot = c.ground(x, z, (int) Math.floor(y));
		c.prop("line_post", x, foot, z, (float) (x * 40.0 + z * 70.0) % 360.0F, (int) Math.round(Math.max(1.0, y - foot) * 8.0));
	}

	/** A string of lamps between two points with the light they give (a light block every four blocks under it). {@code style} as in {@link #span}. */
	public static void lights(Canvas c, double ax, double ay, double az, double bx, double by, double bz, int style, int level) {
		span(c, "span_lights", ax, ay, az, bx, by, bz, style);
		int n = Math.max(1, (int) Math.round(Math.hypot(bx - ax, bz - az) / 4.0));

		for (int i = 0; i < n; i++) {
			double t = (i + 0.5) / n;
			light(c, ax + (bx - ax) * t, ay + (by - ay) * t - 1.0, az + (bz - az) * t, level);
		}
	}

	// --- Light ---------------------------------------------------------------------------------------

	/** An invisible light in an empty cell (nothing happens where the cell is taken); level 1 to 15. */
	public static void light(Canvas c, double x, double y, double z, int level) {
		int px = (int) Math.floor(x);
		int py = (int) Math.floor(y);
		int pz = (int) Math.floor(z);

		if (c.isAir(px, py, pz)) {
			c.set(px, py, pz, Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, Math.clamp(level, 1, 15)));
		}
	}

	/** Where a lamp prop shines: its height, how far before its foot, how bright. */
	public static double[] shine(String id) {
		double[] at = shines(id);

		if (at == null) {
			throw new IllegalArgumentException("Not a lamp: " + id);
		}

		return at;
	}

	/** The same, or null for what is no lamp. */
	public static double @org.jspecify.annotations.Nullable [] shines(String id) {
		return switch (id) {
			case "lamp_street" -> new double[] {3.4, 0.0, 14};
			case "lamp_double" -> new double[] {3.0, 0.0, 15};
			case "lamp_crook" -> new double[] {2.1, 0.58, 13};
			case "lamp_wall", "lamp_cage" -> new double[] {0.5, 0.0, 13};
			case "lamp_oil_hung" -> new double[] {0.3, 0.0, 14};
			case "lantern", "lantern_hung" -> new double[] {0.3, 0.0, 13};
			case "lamp_table" -> new double[] {0.3, 0.0, 12};
			case "candles" -> new double[] {0.3, 0.0, 11};
			case "lamp_floor" -> new double[] {1.4, 0.0, 14};
			case "altar" -> new double[] {1.2, 0.4, 9};
			case "holo_table" -> new double[] {1.2, 0.0, 9};
			case "cairn_lamp" -> new double[] {1.3, 0.0, 12};
			case "stove_iron", "stove_small", "stove_tiled" -> new double[] {0.6, 0.9, 12};
			case "campfire" -> new double[] {0.6, 0.0, 14};
			case "floodlight" -> new double[] {6.2, 1.0, 15};
			case "landing_light" -> new double[] {0.3, 0.0, 9};
			case "landing_post" -> new double[] {1.4, 0.0, 10};
			case "porthole_lit" -> new double[] {0.5, 0.0, 8};
			case "holo_billboard" -> new double[] {1.5, 0.5, 9};
			case "med_bed" -> new double[] {1.5, -0.8, 6};
			case "stage_set" -> new double[] {0.6, 1.3, 11};
			case "stall_curios" -> new double[] {1.4, 0.8, 10};
			case "droid_bench" -> new double[] {1.4, 0.0, 10};
			default -> null;
		};
	}

	/** A prop that shines, together with its light: every lamp, stove, fire, the altar, the holo table ... The {@code _off} ones are placed with {@link Canvas#prop}. */
	public static void lamp(Canvas c, String id, double x, double y, double z, float yaw, int variant) {
		double[] at = shine(id);
		double a = Math.toRadians(yaw);
		// (The light first: the prop then hangs on another cell when both want the same one.)
		light(c, x - Math.sin(a) * at[1], y + at[0], z + Math.cos(a) * at[1], (int) at[2]);
		c.prop(id, x, y, z, yaw, variant);
	}

	public static void lamp(Canvas c, String id, double x, double y, double z, float yaw) {
		lamp(c, id, x, y, z, yaw, (int) (Noise.hash((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z), 901) * 1024));
	}

	// --- Time and weather ----------------------------------------------------------------------------

	/**
	 * Lets a wall age: plaster falls off in patches (most near the foot and under the eaves) and shows the masonry, plates rust in runs, masonry breaks and
	 * grows barnacles at its foot. Call it over a finished house; it touches only walls of cubes. {@code amount} 0 to 1.
	 */
	public static void weather(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, double amount, int seed) {
		Noise noise = new Noise(seed * 7L + 3);

		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int y = y0; y <= y1; y++) {
					Cube cube = OsmaraBlocks.cubeOf(c.get(x, y, z));

					if (cube == null) {
						continue;
					}

					String name = cube.name();
					double u = x * 0.83 + z * 0.91;
					double foot = Math.max(0.0, 1.0 - (y - y0) / 2.5) * 0.28;
					double eaves = y1 - y < 2 ? 0.1 : 0.0;
					double n = noise.fbm(u, y * 1.25, 5.0, 3) + (Noise.hash(x, y, z, seed) - 0.5) * 0.16 + foot + eaves;

					if (name.startsWith("plaster") && n > 0.52 - amount * 0.55) {
						c.set(x, y, z, Noise.hash(x, y, z, seed + 1) < 0.14F ? OsmaraBlocks.SHELFSTONE.state() : OsmaraBlocks.MASONRY.full());
					} else if (name.startsWith("hull") && !name.endsWith("rust")) {
						// Rust runs down: long in y, short along the wall.
						double run = noise.fbm(u * 2.6 + 90, y * 0.45, 5.0, 2) + (Noise.hash(x, y, z, seed + 2) - 0.5) * 0.14 + foot * 0.7;

						if (run > 0.5 - amount * 0.55) {
							c.set(x, y, z, OsmaraBlocks.HULL_RUST);
						}
					} else if (name.startsWith("plaster") && y == y0 && Noise.hash(x, y, z, seed + 3) < amount * 0.5) {
						c.set(x, y, z, OsmaraBlocks.BARNACLE_STONE);
					}
				}
			}
		}
	}

	/**
	 * What gathers at the foot of a house: tufts, shells, drifted salt, rubble, a crate, along the outside of a box, about one thing every {@code every} cells.
	 * (Props: mind the area's budget.) Doors stay free: cells before an opening are left out.
	 */
	public static void skirt(Canvas c, int x0, int y, int z0, int x1, int z1, int every, int seed) {
		String[] things = {"tuft", "tuft", "salt_heap", "rubble", "rock_small", "shrub_dry", "tuft_flower", "lichen", "bucket", "driftwood"};

		for (Direction out : SIDES) {
			boolean x = out.getAxis() == Direction.Axis.Z;
			int from = x ? x0 : z0;
			int to = x ? x1 : z1;

			for (int i = from; i <= to; i++) {
				int wx = x ? i : out == Direction.EAST ? x1 : x0;
				int wz = x ? out == Direction.SOUTH ? z1 : z0 : i;
				int px = wx + out.getStepX();
				int pz = wz + out.getStepZ();

				if (Noise.hash(px, 0, pz, seed) * every > 1.0F || c.open(wx, y, wz) || !c.isAir(px, y, pz) || c.open(px, y - 1, pz)) {
					continue;
				}

				boolean door = false;

				for (int k = -1; k <= 1; k++) {
					BlockState wall = c.get(wx + (x ? k : 0), y, wz + (x ? 0 : k));
					door |= wall.isAir() || wall.hasProperty(BlockStateProperties.DOOR_HINGE);
				}

				if (!door) {
					String thing = things[(int) (Noise.hash(px, 1, pz, seed) * things.length)];
					c.prop(thing, px + 0.5 - out.getStepX() * 0.1, y, pz + 0.5 - out.getStepZ() * 0.1, Noise.hash(px, 2, pz, seed) * 360.0F);
				}
			}
		}
	}

	// --- Streets -------------------------------------------------------------------------------------

	/** Kinds of streets and squares: what lies in the middle, where nobody treads, at the edge. */
	public enum Street {
		/** Cobbles, wet and worn smooth in the middle, a kerb of quay stone. */
		HARBOUR(new Object[] {OsmaraBlocks.COBBLES_WET, OsmaraBlocks.COBBLES_WET, OsmaraBlocks.COBBLES}, new Object[] {OsmaraBlocks.COBBLES}, new Object[] {OsmaraBlocks.SHELL_GRIT, OsmaraBlocks.SHELFSTONE_DARK},
				OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.QUAY),
		/** Pale masonry of the upper town, tiles in the middle. */
		UPPER(new Object[] {OsmaraBlocks.TILES_FLOOR, OsmaraBlocks.SHELFSTONE}, new Object[] {OsmaraBlocks.MASONRY, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE}, new Object[] {OsmaraBlocks.SHELL_GRIT,
				OsmaraBlocks.SALT_TURF}, Blocks.END_STONE, OsmaraBlocks.MASONRY),
		/** A cart track over land: two ruts, grit between, frayed edges. */
		TRACK(new Object[] {OsmaraBlocks.ROAD, OsmaraBlocks.SHELL_GRIT}, new Object[] {OsmaraBlocks.ROAD}, new Object[] {OsmaraBlocks.SHELL_GRIT, OsmaraBlocks.SALT_TURF}, null, OsmaraBlocks.DRIFTWOOD),
		/** Planks laid over mud or salt. */
		PLANKS(new Object[] {OsmaraBlocks.DRIFTWOOD}, new Object[] {OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD}, new Object[] {OsmaraBlocks.SHELL_GRIT}, null, OsmaraBlocks.DRIFTWOOD),
		/** Deck plates and gratings of yards and docks. */
		YARD(new Object[] {OsmaraBlocks.DECK_PLATE, OsmaraBlocks.DECK_PLATE, OsmaraBlocks.GRATING}, new Object[] {OsmaraBlocks.DECK_PLATE, OsmaraBlocks.QUAY_BLOCK}, new Object[] {OsmaraBlocks.QUAY_BLOCK},
				OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.STEEL);

		final Object[] middle;
		final Object[] sides;
		final Object[] patches;
		final Object kerb;
		/** Whose slabs make the half steps where it climbs. */
		final Family steps;

		Street(Object[] middle, Object[] sides, Object[] patches, Object kerb, Family steps) {
			this.middle = middle;
			this.sides = sides;
			this.patches = patches;
			this.kerb = kerb;
			this.steps = steps;
		}

		/** The stone for a spot: {@code across} 0 in the middle, 1 at the edge. */
		BlockState at(int x, int z, double across, int seed) {
			Noise noise = NOISE;
			double patch = noise.fbm(x + seed * 13.0, z - seed * 7.0, 7.0, 3);

			if (patch > 0.42) {
				return pick(this.patches, x, z, seed);
			}

			double worn = across + noise.at(x * 0.23 + seed, z * 0.23) * 0.3 + (Noise.hash(x, 3, z, seed) - 0.5) * 0.35;

			if (this == TRACK) {
				return pick(Math.abs(across - 0.5) < 0.22 ? this.middle : across > 0.8 ? this.patches : this.sides, x, z, seed);
			}

			return pick(worn < 0.55 ? this.middle : this.sides, x, z, seed);
		}

		private static BlockState pick(Object[] of, int x, int z, int seed) {
			return Canvas.state(of[(int) (Noise.hash(x, 7, z, seed) * of.length)]);
		}

		private static final Noise NOISE = new Noise(4711);
	}

	/** The paint of a square (for {@link Canvas#fill} or {@link Canvas#disc}): worn where people cross, patched, dirt in the corners. */
	public static Paint paving(Street kind, int seed) {
		return (x, y, z) -> kind.at(x, z, 0.35 + 0.5 * Street.NOISE.at(x * 0.09 + seed, z * 0.09 - seed), seed);
	}

	/**
	 * A street along points {@code {x, z}} (it lies on the ground as it is) or {@code {x, feet, z}} (it is laid at those heights and climbs evenly between
	 * them in half steps: cut into hills, on a bank over hollows). {@code width} without the kerb; what grew there is cleared.
	 */
	public static void street(Canvas c, Street kind, double width, int seed, double[]... path) {
		boolean graded = path[0].length > 2;
		int last = graded ? 2 : 1;
		double half = width / 2.0;
		int x0 = Integer.MAX_VALUE;
		int z0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int z1 = Integer.MIN_VALUE;

		for (double[] p : path) {
			x0 = Math.min(x0, (int) Math.floor(p[0] - half - 2));
			x1 = Math.max(x1, (int) Math.ceil(p[0] + half + 2));
			z0 = Math.min(z0, (int) Math.floor(p[last] - half - 2));
			z1 = Math.max(z1, (int) Math.ceil(p[last] + half + 2));
		}

		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				double best = Double.MAX_VALUE;
				double feet = 0.0;

				for (int i = 0; i + 1 < path.length; i++) {
					double dx = path[i + 1][0] - path[i][0];
					double dz = path[i + 1][last] - path[i][last];
					double t = Math.clamp(((x + 0.5 - path[i][0]) * dx + (z + 0.5 - path[i][last]) * dz) / Math.max(1.0E-6, dx * dx + dz * dz), 0.0, 1.0);
					double d = Math.hypot(x + 0.5 - path[i][0] - dx * t, z + 0.5 - path[i][last] - dz * t);

					if (d < best) {
						best = d;
						feet = graded ? path[i][1] + (path[i + 1][1] - path[i][1]) * t : 0.0;
					}
				}

				// The edge is not a line drawn with a ruler where there is no kerb.
				double edge = half + (kind.kerb == null ? Street.NOISE.at(x * 0.3, z * 0.3) * 0.7 : 0.0);
				boolean kerb = kind.kerb != null && best > edge && best <= edge + 1.0;

				if (best > edge && !kerb) {
					continue;
				}

				int y = c.top(x, z);

				if (graded) {
					int halves = (int) Math.round(feet * 2.0);
					int base = Math.floorDiv(halves, 2) - 1;
					int cut = base + 4;

					// (A bank is cut open to the sky; a roof or a balcony over the street is not.)
					while (cut < Math.min(y, base + 12) && !c.open(x, cut + 1, z)) {
						cut++;
					}

					c.clear(x, base + 1, z, x, cut, z);
					c.down(x, base - 1, z, (a, b, d) -> OsmaraBlocks.SHELFSTONE.state());
					y = base;

					if (Math.floorMod(halves, 2) == 1) {
						c.set(x, base + 1, z, kind.steps.slab());
					}
				} else if (!c.isAir(x, y + 1, z)) {
					c.air(x, y + 1, z);
				}

				c.set(x, y, z, kerb ? Canvas.state(kind.kerb) : kind.at(x, z, best / half, seed));
			}
		}
	}

	/**
	 * A market stall with its light, crates and sacks round it: {@code id} one of the {@code stall_*} props, {@code yaw} where its customers stand. Leaves the
	 * place before it free. The keeper's mark: one block behind it.
	 */
	public static void stall(Canvas c, String id, double x, double y, double z, float yaw, int seed) {
		double a = Math.toRadians(yaw);
		double fx = -Math.sin(a);
		double fz = Math.cos(a);
		light(c, x + fx * 0.8, y + 2.0, z + fz * 0.8, 11);
		c.prop(id, x, y, z, yaw, seed);
		// Beside it, a little back.
		String[] left = {"crate_small", "sacks", "barrel_open", "crate_open", "basket"};
		String thing = left[Math.floorMod(seed, left.length)];
		c.prop(thing, x + fz * 1.75 - fx * 0.3, y, z - fx * 1.75 - fz * 0.3, yaw + 12.0F, seed + 1);

		if (seed % 2 == 0) {
			c.prop(left[Math.floorMod(seed / 2 + 2, left.length)], x - fz * 1.8 - fx * 0.5, y, z + fx * 1.8 - fz * 0.5, yaw - 20.0F, seed + 2);
		}
	}

	// --- Joining -------------------------------------------------------------------------------------

	private static BooleanProperty connection(Direction side) {
		return switch (side) {
			case NORTH -> BlockStateProperties.NORTH;
			case EAST -> BlockStateProperties.EAST;
			case SOUTH -> BlockStateProperties.SOUTH;
			default -> BlockStateProperties.WEST;
		};
	}

	private static EnumProperty<WallSide> wallSide(Direction side) {
		return switch (side) {
			case NORTH -> BlockStateProperties.NORTH_WALL;
			case EAST -> BlockStateProperties.EAST_WALL;
			case SOUTH -> BlockStateProperties.SOUTH_WALL;
			default -> BlockStateProperties.WEST_WALL;
		};
	}

	/**
	 * Lets fences, panes, bars, walls and stairs in a box join their neighbours. On the planet nothing does that by itself (no block updates), so
	 * <b>call it last over everything built</b>; a second time does no harm.
	 */
	public static void join(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int y = y0; y <= y1; y++) {
					BlockState state = c.get(x, y, z);

					if (state.isAir()) {
						continue;
					}

					BlockState joined = joined(c, x, y, z, state);

					if (joined != state) {
						c.set(x, y, z, joined);
					}
				}
			}
		}
	}

	private static BlockState joined(Canvas c, int x, int y, int z, BlockState state) {
		Block block = state.getBlock();

		if (block instanceof CrossCollisionBlock) {
			for (Direction side : SIDES) {
				BlockState other = c.get(x + side.getStepX(), y, z + side.getStepZ());

				if (!state.getValue(connection(side)) && connects(state, other, side)) {
					state = state.setValue(connection(side), true);
				}
			}
		} else if (block instanceof WallBlock) {
			BlockState above = c.get(x, y + 1, z);
			boolean covered = !above.isAir() && above.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, Direction.DOWN);
			boolean[] on = new boolean[4];

			for (int i = 0; i < 4; i++) {
				on[i] = connects(state, c.get(x + SIDES[i].getStepX(), y, z + SIDES[i].getStepZ()), SIDES[i]);
				state = state.setValue(wallSide(SIDES[i]), on[i] ? covered ? WallSide.TALL : WallSide.LOW : WallSide.NONE);
			}

			boolean straight = on[0] && on[2] && !on[1] && !on[3] || on[1] && on[3] && !on[0] && !on[2];
			state = state.setValue(BlockStateProperties.UP, !straight || above.getBlock() instanceof WallBlock || !above.isAir() && !covered);
		} else if (block instanceof StairBlock) {
			state = state.setValue(StairBlock.SHAPE, shape(c, x, y, z, state));
		}

		return state;
	}

	private static boolean connects(BlockState state, BlockState other, Direction side) {
		if (other.isAir() || OsmaraBlocks.anchor(other)) {
			return false;
		}

		if (state.getBlock() instanceof FenceBlock) {
			if (other.getBlock() instanceof FenceBlock) {
				return true;
			}

			if (other.getBlock() instanceof FenceGateBlock) {
				return FenceGateBlock.connectsToDirection(other, side);
			}
		} else if (state.getBlock() instanceof WallBlock) {
			if (other.getBlock() instanceof WallBlock || other.getBlock() instanceof net.minecraft.world.level.block.IronBarsBlock) {
				return true;
			}
		} else if (other.getBlock() instanceof net.minecraft.world.level.block.IronBarsBlock || other.getBlock() instanceof WallBlock) {
			return true;
		}

		return other.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, side.getOpposite());
	}

	private static StairsShape shape(Canvas c, int x, int y, int z, BlockState state) {
		Direction facing = state.getValue(StairBlock.FACING);
		BlockState behind = c.get(x + facing.getStepX(), y, z + facing.getStepZ());

		if (behind.getBlock() instanceof StairBlock && behind.getValue(StairBlock.HALF) == state.getValue(StairBlock.HALF)) {
			Direction other = behind.getValue(StairBlock.FACING);

			if (other.getAxis() != facing.getAxis() && turns(c, x, y, z, state, other.getOpposite())) {
				return other == facing.getCounterClockWise() ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT;
			}
		}

		BlockState front = c.get(x - facing.getStepX(), y, z - facing.getStepZ());

		if (front.getBlock() instanceof StairBlock && front.getValue(StairBlock.HALF) == state.getValue(StairBlock.HALF)) {
			Direction other = front.getValue(StairBlock.FACING);

			if (other.getAxis() != facing.getAxis() && turns(c, x, y, z, state, other)) {
				return other == facing.getCounterClockWise() ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT;
			}
		}

		return StairsShape.STRAIGHT;
	}

	private static boolean turns(Canvas c, int x, int y, int z, BlockState state, Direction side) {
		BlockState other = c.get(x + side.getStepX(), y, z + side.getStepZ());
		return !(other.getBlock() instanceof StairBlock) || other.getValue(StairBlock.FACING) != state.getValue(StairBlock.FACING) || other.getValue(StairBlock.HALF) != state.getValue(StairBlock.HALF);
	}
}
