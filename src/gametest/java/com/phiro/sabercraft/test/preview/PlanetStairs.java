package com.phiro.sabercraft.test.preview;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.Holds;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Walks every flight of stairs of the planet up and down, as wide and as high as a player, without a jump: each of its lanes
 * from the floor before its lowest step to the floor behind its highest one, what stands on it in the way as well. A flight
 * of which some lanes cannot be walked is told, with what is in the way.
 */
public final class PlanetStairs {
	/** What one steps up without jumping, how wide and how high one is. */
	private static final double STEP = 0.6;
	private static final double HALF = 0.3;
	private static final double HIGH = 1.8;
	/** So many steps make a flight (fewer: a doorstep). */
	private static final int LEAST = 3;
	/** What only roofs are made of: tiles, and the round white shoulders of the houses of the west. */
	private static final Set<Block> ROOFS = Set.of(OsmaraBlocks.ROOF_CLAY.stairs, OsmaraBlocks.ROOF_SEA.stairs, Blocks.SMOOTH_QUARTZ_STAIRS);

	private final OsmaraMap map = OsmaraMap.get();
	private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

	/** One lane of a flight: its lowest step, which way it goes up, how many steps. */
	private record Lane(int x, int y, int z, Direction up, int steps) {
	}

	private PlanetStairs() {
	}

	/** x0 z0 x1 z1: only there (nothing: everywhere). */
	static int run(String... box) {
		PlanetStairs stairs = new PlanetStairs();
		stairs.map.buildAll();
		int[] in = {0, 0, Osmara.SIZE - 1, Osmara.SIZE - 1};

		for (int i = 0; i < Math.min(4, box.length); i++) {
			in[i] = Integer.parseInt(box[i]);
		}

		List<Lane> lanes = stairs.lanes(in);
		Map<String, List<Lane>> flights = stairs.flights(lanes);
		List<String> faults = stairs.faults(flights);
		faults.forEach(fault -> System.out.println("FAULT stairs " + fault));
		System.out.println(flights.size() + " flights of stairs, " + lanes.size() + " lanes, " + faults.size() + " faults");
		return faults.isEmpty() ? 0 : 1;
	}

	/** All stairs of the planet: what is wrong with them. */
	public static List<String> check() {
		PlanetStairs stairs = new PlanetStairs();
		Map<String, List<Lane>> flights = stairs.flights(stairs.lanes(new int[] {0, 0, Osmara.SIZE - 1, Osmara.SIZE - 1}));
		// (Nothing found at all: then something is wrong with looking for them.)
		return flights.size() < 30 ? List.of("only " + flights.size() + " flights found") : stairs.faults(flights);
	}

	/** Ladders that are right as they are: a story opens what is over two; one hangs over the mud from a pile for boats; one is for who can leap; over one is a grate. */
	private static final Set<String> RIGHT = Set.of("257 101 44", "258 101 44", "363 68 362", "368 57 436", "646 130 100");

	/** x0 z0 x1 z1: every ladder there (nothing: everywhere). */
	static int ladders(String... box) {
		PlanetStairs stairs = new PlanetStairs();
		stairs.map.buildAll();
		int[] in = {1, 1, Osmara.SIZE - 2, Osmara.SIZE - 2};

		for (int i = 0; i < Math.min(4, box.length); i++) {
			in[i] = Integer.parseInt(box[i]);
		}

		int count = 0;
		int bad = 0;

		for (int x = in[0]; x <= in[2]; x++) {
			for (int z = in[1]; z <= in[3]; z++) {
				for (int y = 1; Osmara.land(x, z) && y < Osmara.HEIGHT - 3; y++) {
					if (!stairs.ladder(x, y, z)) {
						continue;
					}

					int top = y;

					while (stairs.ladder(x, top + 1, z)) {
						top++;
					}

					count++;
					String fault = RIGHT.contains(x + " " + y + " " + z) ? null : stairs.climb(x, y, z, top);

					if (fault != null) {
						bad++;
						System.out.println("FAULT ladder " + x + " " + y + " " + z + " to " + top + ": " + fault);
					}

					y = top;
				}
			}
		}

		int hidden = 0;

		// What can be climbed and shows nothing itself (nets, rope ladders, roots): hands need something they can be seen to hold.
		for (int x = in[0]; x <= in[2]; x++) {
			for (int z = in[1]; z <= in[3]; z++) {
				for (int y = 1; Osmara.land(x, z) && y < Osmara.HEIGHT - 3; y++) {
					if (!stairs.hidden(x, y, z)) {
						continue;
					}

					int top = y;

					while (stairs.hidden(x, top + 1, z)) {
						top++;
					}

					hidden++;

					for (int at = y; at <= top; at++) {
						if (!Holds.seen(x, at, z, y, top)) {
							bad++;
							System.out.println("FAULT nothing for the hands at " + x + " " + at + " " + z + " of " + y + " to " + top);
							break;
						}
					}

					y = top;
				}
			}
		}

		System.out.println(count + " ladders, " + hidden + " other holds, " + bad + " faults");
		return bad == 0 ? 0 : 1;
	}

	private boolean hidden(int x, int y, int z) {
		BlockState state = this.map.at(x, y, z);
		return state != null && (state.is(Blocks.TWISTING_VINES) || state.is(Blocks.TWISTING_VINES_PLANT));
	}

	private boolean ladder(int x, int y, int z) {
		BlockState state = this.map.at(x, y, z);
		return state != null && state.getBlock() instanceof LadderBlock;
	}

	/** Null: one gets on to it at its foot, up it, and off it at its top; else what is wrong. */
	private @org.jspecify.annotations.Nullable String climb(int x, int y, int z, int top) {
		for (int at = y; at <= top; at++) {
			if (!this.solid(body(x + 0.5, at, z + 0.5, 0.02, 1.0)).isEmpty()) {
				return "no room on it at " + at;
			}
		}

		// (From right below it as well: standing on the ground, or on a box, one jumps on to it.)
		double below = this.floor(x + 0.5, y - 0.65, z + 0.5);

		if (Double.isNaN(below) && !this.beside(x, y - 1, z, y) && !this.beside(x, y, z, y) && !this.beside(x, y + 1, z, y)) {
			return "nobody gets on to it at its foot";
		}

		return this.map.hatch(x, top + 1, z) || this.beside(x, top + 1, z, y) || this.beside(x, top, z, y) || this.beside(x, top - 1, z, y) || this.beside(x, top - 2, z, y) ? null : "nobody gets off it at its top";
	}

	/** Whether one stands beside a ladder with the feet about at that height, and gets from there on to it (which begins at {@code foot}). */
	private boolean beside(int x, int y, int z, int foot) {
		for (Direction way : Direction.Plane.HORIZONTAL) {
			double floor = this.floor(x + 0.5 + way.getStepX(), y, z + 0.5 + way.getStepZ());

			if (Double.isNaN(floor)) {
				continue;
			}

			double feet = Math.max(floor, foot) + 0.02;
			boolean free = true;

			for (int i = 0; i <= 10 && free; i++) {
				free = this.solid(body(x + 0.5 + way.getStepX() * i / 10.0, feet, z + 0.5 + way.getStepZ() * i / 10.0, 0.0, HIGH)).isEmpty();
			}

			if (free) {
				return true;
			}
		}

		return false;
	}

	private List<String> faults(Map<String, List<Lane>> flights) {
		List<String> faults = new ArrayList<>();

		for (Map.Entry<String, List<Lane>> flight : flights.entrySet()) {
			List<String> bad = new ArrayList<>();

			for (Lane lane : flight.getValue()) {
				String up = this.walk(lane, true);
				String down = up == null ? this.walk(lane, false) : null;

				if (up != null || down != null) {
					bad.add(up != null ? "up " + up : "down " + down);
				}
			}

			if (!bad.isEmpty()) {
				faults.add(flight.getKey() + ", " + bad.size() + " of " + flight.getValue().size() + " lanes: " + String.join(" | ", bad));
			}
		}

		return faults;
	}

	private static boolean stair(BlockState state, Direction up) {
		return state != null && state.getBlock() instanceof StairBlock && !ROOFS.contains(state.getBlock()) && state.getValue(StairBlock.HALF) == Half.BOTTOM && (up == null || state.getValue(StairBlock.FACING) == up);
	}

	/** A step of a flight that goes up that way: a stair, or a slab in the place of one. */
	private boolean step(int x, int y, int z, Direction up) {
		BlockState state = this.map.at(x, y, z);
		return stair(state, up) || state != null && state.getBlock() instanceof SlabBlock && state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM && this.map.at(x, y + 1, z).isAir()
				&& (stair(this.map.at(x + up.getStepX(), y + 1, z + up.getStepZ()), up) || stair(this.map.at(x - up.getStepX(), y - 1, z - up.getStepZ()), up));
	}

	private List<Lane> lanes(int[] in) {
		List<Lane> lanes = new ArrayList<>();
		Set<Lane> seen = new HashSet<>();

		for (int x = in[0]; x <= in[2]; x++) {
			for (int z = in[1]; z <= in[3]; z++) {
				if (!Osmara.land(x, z)) {
					continue;
				}

				for (int y = 2; y < Osmara.HEIGHT - 4; y++) {
					BlockState state = this.map.at(x, y, z);

					if (!stair(state, null)) {
						continue;
					}

					Direction up = state.getValue(StairBlock.FACING);
					int first = 0;

					while (this.step(x - up.getStepX() * (first + 1), y - first - 1, z - up.getStepZ() * (first + 1), up)) {
						first++;
					}

					Lane lane = new Lane(x - up.getStepX() * first, y - first, z - up.getStepZ() * first, up, 0);

					if (!seen.add(lane)) {
						continue;
					}

					int n = first + 1;

					while (this.step(lane.x + up.getStepX() * n, lane.y + n, lane.z + up.getStepZ() * n, up)) {
						n++;
					}

					// (A roof has nothing one could stand on before its lowest step, or no room over it.)
					if (n >= LEAST && this.stands(lane.x + 0.5 - up.getStepX(), lane.y, lane.z + 0.5 - up.getStepZ())
							&& this.stands(lane.x + 0.5 + up.getStepX() * n, lane.y + n, lane.z + 0.5 + up.getStepZ() * n)) {
						lanes.add(new Lane(lane.x, lane.y, lane.z, up, n));
					}
				}
			}
		}

		return lanes;
	}

	/** Lanes side by side are one flight. */
	private Map<String, List<Lane>> flights(List<Lane> lanes) {
		Map<Lane, List<Lane>> groups = new HashMap<>();
		Map<String, Lane> at = new HashMap<>();

		for (Lane lane : lanes) {
			at.put(lane.x + " " + lane.y + " " + lane.z + " " + lane.up, lane);
		}

		Map<String, List<Lane>> flights = new TreeMap<>();

		for (Lane lane : lanes) {
			Direction side = lane.up.getClockWise();

			if (groups.containsKey(lane) || at.containsKey((lane.x - side.getStepX()) + " " + lane.y + " " + (lane.z - side.getStepZ()) + " " + lane.up)) {
				continue;
			}

			List<Lane> flight = new ArrayList<>();

			for (Lane next = lane; next != null; next = at.get((next.x + side.getStepX()) + " " + next.y + " " + (next.z + side.getStepZ()) + " " + next.up)) {
				flight.add(next);
			}

			flights.put(String.format(Locale.ROOT, "%d %d %d up %s, %d steps, %d wide", lane.x, lane.y, lane.z, lane.up, lane.steps, flight.size()), flight);
		}

		return flights;
	}

	private List<AABB> solid(AABB in) {
		List<AABB> list = new ArrayList<>();

		for (int x = Mth.floor(in.minX); x <= Mth.floor(in.maxX); x++) {
			for (int z = Mth.floor(in.minZ); z <= Mth.floor(in.maxZ); z++) {
				if (!Osmara.land(x, z)) {
					continue;
				}

				for (int y = Math.max(0, Mth.floor(in.minY) - 1); y <= Mth.floor(in.maxY); y++) {
					BlockState state = this.map.at(x, y, z);

					if (state == null || state.isAir() || state.getBlock() instanceof DoorBlock) {
						continue;
					}

					// (As in the world: what stands there has a shape of its own.)
					boolean anchor = OsmaraBlocks.anchor(state);
					VoxelShape own = anchor || state.is(Blocks.BARRIER) || state.is(Blocks.SNOW) ? this.map.shape(x, y, z, Set.of()) : null;
					VoxelShape shape = own != null ? own : anchor ? Shapes.empty() : state.getCollisionShape(EmptyBlockGetter.INSTANCE, this.pos.set(x, y, z));

					for (AABB part : shape.toAabbs()) {
						AABB one = part.move(x, y, z);

						if (one.intersects(in)) {
							list.add(one);
						}
					}
				}
			}
		}

		return list;
	}

	private static AABB body(double x, double y, double z, double from, double to) {
		return new AABB(x - HALF, y + from, z - HALF, x + HALF, y + to, z + HALF);
	}

	private double floor(double x, double y, double z) {
		double floor = Double.NaN;

		for (AABB one : this.solid(body(x, y, z, -0.7, STEP + 1.0E-3))) {
			if (one.maxY <= y + STEP + 1.0E-3) {
				floor = Double.isNaN(floor) ? one.maxY : Math.max(floor, one.maxY);
			}
		}

		return floor;
	}

	private boolean stands(double x, double y, double z) {
		double floor = this.floor(x, y, z);
		return !Double.isNaN(floor) && Math.abs(floor - y) < 0.55 && this.solid(new AABB(x - 0.1, floor + 0.7, z - 0.1, x + 0.1, floor + HIGH, z + 0.1)).isEmpty();
	}

	/** Null: walked; else where it ended. */
	private @org.jspecify.annotations.Nullable String walk(Lane lane, boolean up) {
		double length = lane.steps + 1.0;
		double x0 = lane.x + 0.5 - lane.up.getStepX();
		double z0 = lane.z + 0.5 - lane.up.getStepZ();
		double y = this.floor(up ? x0 : x0 + lane.up.getStepX() * length, up ? lane.y : lane.y + lane.steps, up ? z0 : z0 + lane.up.getStepZ() * length);

		for (int i = 0; i <= length * 10; i++) {
			double far = up ? i / 10.0 : length - i / 10.0;
			double x = x0 + lane.up.getStepX() * far;
			double z = z0 + lane.up.getStepZ() * far;
			// (As high as one steps; what is higher stops one.)
			double floor = this.floor(x, y, z);

			if (!Double.isNaN(floor)) {
				y = floor;
			} else {
				return String.format(Locale.ROOT, "falls at %.1f %.1f %.1f", x, y, z);
			}

			for (AABB one : this.solid(body(x, y, z, 1.0E-3, HIGH))) {
				BlockState state = this.map.at(Mth.floor(one.getCenter().x), Mth.floor(one.getCenter().y), Mth.floor(one.getCenter().z));
				return String.format(Locale.ROOT, "%.1f %.1f %.1f: %s", x, y, z, state.getBlock().getDescriptionId().replace("block.minecraft.", "").replace("block.", ""));
			}
		}

		return null;
	}
}
