package com.phiro.sabercraft.planet.area.tech;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraBlocks.Cube;
import com.phiro.sabercraft.planet.OsmaraBlocks.Family;
import com.phiro.sabercraft.planet.prop.TechProps;

/**
 * Phase 34: what every house of the planet's harbours has: a frame round its door with a lamp and a panel, a few sheets screwed over the wall, a box of the grid with
 * its cable, something on the roof that listens, breathes or combs water out of the fog. Chosen by the place, few, never two of a kind side by side; most of a wall
 * stays a wall.
 */
final class Facades {
	private static final Set<Cube> CUBES = Set.of(OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.PLASTER_BLUE, OsmaraBlocks.PLASTER_ROSE, OsmaraBlocks.PLASTER_SAND_WHOLE, OsmaraBlocks.PLASTER_BLUE_WHOLE,
			OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.HULL_WHITE, OsmaraBlocks.HULL_RUST, OsmaraBlocks.HULL_TEAL, OsmaraBlocks.HULL_RED, OsmaraBlocks.HULL_GREY, OsmaraBlocks.HULL_YELLOW);
	private static final Set<Family> FAMILIES = Set.of(OsmaraBlocks.MASONRY, OsmaraBlocks.QUAY, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD);

	private final Set<Cube> cubes = new java.util.HashSet<>(CUBES);
	private final TechKit kit;
	private final int x0;
	private final int z0;
	private final int x1;
	private final int z1;
	/** Boxes {x0, y0, z0, x1, y1, z1} that are left alone: ways over the roofs, places somebody dressed by hand. */
	private final List<int[]> spared = new ArrayList<>();
	/** Where something hangs already: x, y, z. */
	private final List<double[]> done = new ArrayList<>();

	Facades(TechKit kit, int x0, int z0, int x1, int z1) {
		this.kit = kit;
		this.x0 = x0;
		this.z0 = z0;
		this.x1 = x1;
		this.z1 = z1;
	}

	Facades spare(int x0, int y0, int z0, int x1, int y1, int z1) {
		this.spared.add(new int[] {x0, y0, z0, x1, y1, z1});
		return this;
	}

	/** Walls of these stones count here too. */
	Facades also(Cube... more) {
		this.cubes.addAll(List.of(more));
		return this;
	}

	/** Nothing here has power any more. */
	Facades dead() {
		this.kit.off = TechProps.DARK;
		return this;
	}

	private boolean spared(double x, double y, double z) {
		for (int[] box : this.spared) {
			if (x >= box[0] && x < box[3] + 1 && y >= box[1] && y < box[4] + 1 && z >= box[2] && z < box[5] + 1) {
				return true;
			}
		}

		return false;
	}

	private boolean near(double x, double y, double z, double least) {
		for (double[] at : this.done) {
			if (Math.abs(at[0] - x) < least && Math.abs(at[1] - y) < least && Math.abs(at[2] - z) < least) {
				return true;
			}
		}

		return false;
	}

	private void done(double x, double y, double z) {
		this.done.add(new double[] {x, y, z});
	}

	/** A wall somebody built (rock, roofs and glass are none). */
	private boolean built(int x, int y, int z) {
		if (!this.kit.wall(x, y, z)) {
			return false;
		}

		BlockState state = this.kit.c.get(x, y, z);
		Cube cube = OsmaraBlocks.cubeOf(state);
		Family family = OsmaraBlocks.familyOf(state.getBlock());
		return cube != null ? this.cubes.contains(cube) : family != null && FAMILIES.contains(family);
	}

	// --- Doors ------------------------------------------------------------------------------------------------------

	/**
	 * Frames round every door that leads out: {@code open} (0..1) of them show teal, the others amber. {@code y0} to {@code y1}: where the doors' feet are.
	 */
	void doors(int y0, int y1, double open) {
		for (int x = this.x0; x < this.x1; x++) {
			for (int z = this.z0; z < this.z1; z++) {
				for (int y = y0; y <= y1; y++) {
					BlockState state = this.kit.c.get(x, y, z);

					if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER && !this.spared(x, y, z)) {
						this.door(x, y, z, state, open);
					}
				}
			}
		}
	}

	private void door(int x, int y, int z, BlockState state, double open) {
		Direction out = state.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite();

		boolean front = this.kit.room(x + out.getStepX(), y, z + out.getStepZ());
		boolean back = this.kit.room(x - out.getStepX(), y, z - out.getStepZ());

		if (front == back) {
			// (No room was named here: the sky says it.)
			int before = this.kit.outside(x, y, z, out);
			int behind = this.kit.outside(x, y, z, out.getOpposite());

			if (before == behind) {
				return;
			}

			front = before < behind;
		}

		if (front) {
			out = out.getOpposite();
		}

		// (As one stands before it: to the left of it.)
		Direction right = out.getCounterClockWise();
		boolean two = this.isDoor(x + right.getStepX(), y, z + right.getStepZ());

		if (this.isDoor(x - right.getStepX(), y, z - right.getStepZ())) {
			// (The other half of a double one sees to it.)
			return;
		}

		int wide = two ? 2 : 1;
		int lamp = this.kit.chance(x, y, z, 11) < open ? 2 : 0;
		int side = this.kit.chance(x, y, z, 12) < 0.5F ? 1 : 2;
		int enamel = this.kit.enamel(x, z);

		// The jambs lie on the wall beside it, the head piece on the one over it.
		for (int i = -1; i <= wide; i += wide + 1) {
			for (int h = 0; h < 2; h++) {
				int px = x + right.getStepX() * i;
				int pz = z + right.getStepZ() * i;

				if (!this.kit.edge(px + out.getStepX(), y + h, pz + out.getStepZ()) || !this.kit.wall(px, y + h, pz)) {
					return;
				}
			}
		}

		boolean head = true;

		for (int i = -1; i <= wide; i++) {
			int px = x + right.getStepX() * i;
			int pz = z + right.getStepZ() * i;
			head &= this.kit.empty(px + out.getStepX(), y + 2, pz + out.getStepZ()) && this.kit.wall(px, y + 2, pz);
		}

		double along = (wide - 1) / 2.0;
		double px = x + out.getStepX() + 0.5 + right.getStepX() * along;
		double pz = z + out.getStepZ() + 0.5 + right.getStepZ() * along;

		if (head && this.kit.put("door_frame", px, y, pz, Building.yaw(out), TechProps.frame(wide, 4, lamp, side, enamel, true))
				|| this.kit.put("door_frame", px, y, pz, Building.yaw(out), TechProps.frame(wide, 4, lamp, side, enamel, false))) {
			this.done(x, y, z);
		}
	}

	private boolean isDoor(int x, int y, int z) {
		return this.kit.c.get(x, y, z).getBlock() instanceof DoorBlock;
	}

	// --- Walls ------------------------------------------------------------------------------------------------------

	private record Place(int x, int y, int z, Direction out, float order) {
	}

	/**
	 * Things on the walls that look outside, between two heights. {@code share}: of how many hundred places (cells before a wall) one is tried; {@code far}: how far from
	 * each other they hang at least.
	 */
	void walls(int y0, int y1, double share, double far) {
		List<Place> places = new ArrayList<>();

		for (int x = this.x0 + 1; x < this.x1 - 1; x++) {
			for (int z = this.z0 + 1; z < this.z1 - 1; z++) {
				for (int y = y0; y <= y1; y++) {
					if (!this.kit.c.isAir(x, y, z)) {
						continue;
					}

					for (Direction out : Direction.Plane.HORIZONTAL) {
						float order = this.kit.chance(x, y, z, 20 + out.get2DDataValue());

						if (order < share && this.built(x - out.getStepX(), y, z - out.getStepZ()) && !this.spared(x, y, z)
								&& this.kit.outside(x - out.getStepX(), y, z - out.getStepZ(), out) >= 2) {
							places.add(new Place(x, y, z, out, order));
						}
					}
				}
			}
		}

		places.sort(Comparator.comparing(Place::order));

		for (Place p : places) {
			double floor = this.kit.floor(p.x + 0.5, p.y - 1, p.z + 0.5);
			double high = Double.isNaN(floor) ? 6.0 : p.y - floor;

			if (this.near(p.x, p.y, p.z, far)) {
				continue;
			}

			if (Math.abs(high) < 0.05 ? this.low(p) : high < 2.5 ? this.mid(p) : this.high(p)) {
				this.done(p.x, p.y, p.z);
			}
		}
	}

	/** Whether a wall goes on round a cell: so and so many cells to the right and up. */
	private boolean plain(Place p, int wide, int tall) {
		Direction right = p.out.getCounterClockWise();

		for (int i = 0; i < wide; i++) {
			for (int h = 0; h < tall; h++) {
				int x = p.x + right.getStepX() * i;
				int z = p.z + right.getStepZ() * i;

				if (!this.kit.empty(x, p.y + h, z) || !this.built(x - p.out.getStepX(), p.y + h, z - p.out.getStepZ())) {
					return false;
				}
			}
		}

		return true;
	}

	/** What is flat enough to walk past at the height of a head. */
	private boolean mid(Place p) {
		float what = this.kit.chance(p.x, p.y, p.z, 36);
		int number = (int) (this.kit.chance(p.x, p.y, p.z, 37) * 997);
		int enamel = this.kit.enamel(p.x, p.z);

		if (what < 0.5F) {
			int wide = this.plain(p, 2, 1) && what > 0.12F ? 2 : 1;
			return this.plain(p, wide, 1) && this.kit.hang("wall_plate", p.x, p.y, p.z, p.out, TechKit.plate(what < 0.2F ? 3 : what < 0.32F ? 1 : what < 0.42F ? 0 : 2, enamel, wide, 1));
		}

		if (what < 0.8F) {
			return this.plain(p, 1, 2) && this.strip(p, number % 5 == 0 ? 0 : 2);
		}

		return this.plain(p, 2, 1) && this.kit.hang("wall_number", p.x, p.y + 0.05, p.z, p.out, 0.5, 1 + number % 9 + number % 4 * 1000);
	}

	/** An upright tube of light, and the soft light it gives the wall round it. */
	private boolean strip(Place p, int variant) {
		if (!this.kit.hang("wall_strip", p.x, p.y, p.z, p.out, variant)) {
			return false;
		}

		this.kit.glow(p.x + 0.5, p.y + 1.5, p.z + 0.5, 8);
		return true;
	}

	/** What hangs over the heads. */
	private boolean high(Place p) {
		float what = this.kit.chance(p.x, p.y, p.z, 31);
		float how = this.kit.chance(p.x, p.y, p.z, 32);
		int enamel = this.kit.enamel(p.x, p.z);
		int number = (int) (how * 997);

		if (what < 0.46F) {
			int wide = this.plain(p, 2, 1) && how < 0.7F ? 2 : 1;
			int tall = this.plain(p, wide, 2) && how > 0.35F ? 2 : 1;
			return this.plain(p, wide, tall) && this.kit.hang("wall_plate", p.x, p.y, p.z, p.out, TechKit.plate(what < 0.2F ? 0 : what < 0.3F ? 2 : what < 0.38F ? 1 : 3, enamel, wide, tall));
		}

		if (what < 0.68F) {
			return this.plain(p, 1, 1) && this.kit.hang("wall_fins", p.x, p.y + 0.1, p.z, p.out, enamel * 2 + number % 2);
		}

		if (what < 0.86F) {
			return this.kit.sky(p.x, p.y + 2, p.z) && this.kit.empty(p.x, p.y + 1, p.z) && this.kit.hang("wall_arms", p.x, p.y, p.z, p.out, number);
		}

		if (what < 0.93F) {
			return this.plain(p, 1, 2) && this.strip(p, 0 | 8);
		}

		return this.plain(p, 2, 2) && this.kit.hang("wall_number", p.x, p.y + 0.2, p.z, p.out, 0.5, 1 + number % 9 + (number % 4) * 1000);
	}

	/** What stands at a wall's foot: only where one still gets past it easily and nobody stands. */
	private boolean low(Place p) {
		for (int i = 0; i <= 3; i++) {
			for (int h = 0; h < 2; h++) {
				if (!this.kit.empty(p.x + p.out.getStepX() * i, p.y + h, p.z + p.out.getStepZ() * i)) {
					return false;
				}
			}
		}

		if (this.kit.someone(p.x + 0.5, p.y, p.z + 0.5, 1.7)) {
			return false;
		}

		float what = this.kit.chance(p.x, p.y, p.z, 41);
		int enamel = this.kit.enamel(p.x, p.z);
		int number = (int) (this.kit.chance(p.x, p.y, p.z, 42) * 997);

		if (what < 0.42F) {
			int wide = this.plain(p, 2, 1) ? 2 : 1;
			return this.plain(p, wide, 1) && this.kit.hang("wall_plate", p.x, p.y, p.z, p.out, TechKit.plate(what < 0.26F ? 0 : 3, enamel, wide, 1));
		}

		if (what < 0.62F) {
			return this.plain(p, 1, 2) && this.kit.hang("wall_panel", p.x, p.y, p.z, p.out, 1 + number % 5 + enamel * 6);
		}

		if (!this.plain(p, 1, 2) || !this.kit.hang("wall_box", p.x, p.y, p.z, p.out, number % 2 + enamel * 2)) {
			return false;
		}

		this.cable(p.x, p.y + 2, p.z, p.out);
		return true;
	}

	/** A cable from a box up a wall, as far as it is free: to the eaves, or to a junction box where something is in the way. */
	void cable(int x, int y, int z, Direction out) {
		int top = y;

		while (top < y + 9 && this.kit.empty(x, top, z) && this.kit.wall(x - out.getStepX(), top, z - out.getStepZ())
				&& this.kit.free(new double[] {x + 0.3, top, z + 0.3, x + 0.7, top + 1, z + 0.7}) && this.kit.free(front(x, top, z, out))) {
			top++;
		}

		int n = top - y;

		if (n < 1) {
			return;
		}

		boolean roof = !this.kit.empty(x, top, z);
		int cables = roof ? n : n - 1;

		for (int at = 0; at < cables;) {
			int piece = cables - at >= 4 ? 4 : cables - at >= 2 ? 2 : 1;
			this.kit.put("cable_up_" + piece, x + 0.5, y + at, z + 0.5, Building.yaw(out), 0);
			at += piece;
		}

		if (!roof) {
			this.kit.put("junction_box", x + 0.5, top - 1, z + 0.5, Building.yaw(out), 1);
		}
	}

	/** The strip of a cell a hand before its wall. */
	private static double[] front(int x, int y, int z, Direction out) {
		double cx = x + 0.5 - out.getStepX() * 0.47;
		double cz = z + 0.5 - out.getStepZ() * 0.47;
		double w = out.getStepX() == 0 ? 0.14 : 0.04;
		double d = out.getStepZ() == 0 ? 0.14 : 0.04;
		return new double[] {cx - w, y, cz - d, cx + w, y + 1, cz + d};
	}

	// --- Roofs ------------------------------------------------------------------------------------------------------

	/**
	 * What stands on the roofs from {@code y0} up: masts on ridges, pipes, pods and fins where it is flat. {@code share} and {@code far} as with the walls.
	 */
	void roofs(int y0, double share, double far) {
		List<Place> places = new ArrayList<>();

		for (int x = this.x0 + 2; x < this.x1 - 2; x++) {
			for (int z = this.z0 + 2; z < this.z1 - 2; z++) {
				int y = this.kit.top(x, z) + 1;
				float order = this.kit.chance(x, 0, z, 51);

				if (y > y0 && order < share && !this.spared(x, y, z) && this.roof(x, y - 1, z)) {
					places.add(new Place(x, y, z, Direction.UP, order));
				}
			}
		}

		places.sort(Comparator.comparing(Place::order));

		for (Place p : places) {
			double floor = this.kit.floor(p.x + 0.5, p.y, p.z + 0.5);

			if (this.near(p.x, p.y, p.z, far) || this.kit.someone(p.x + 0.5, p.y, p.z + 0.5, 2.5) || Double.isNaN(floor)) {
				continue;
			}

			boolean flat = this.level(p.x, p.z, floor, 1);
			boolean ridge = !flat && this.ridge(p.x, p.z, floor);
			float what = this.kit.chance(p.x, 1, p.z, 52);
			float yaw = 90.0F * (int) (this.kit.chance(p.x, 1, p.z, 53) * 4);
			int number = (int) (this.kit.chance(p.x, 1, p.z, 54) * 499);
			boolean put;

			if (flat) {
				String id = what < 0.34F ? "fog_mast" : what < 0.56F ? "roof_pod" : what < 0.76F ? "roof_fins" : what < 0.9F ? "roof_pipes" : "sensor_mast";
				put = this.kit.put(id, p.x + 0.5, floor, p.z + 0.5, yaw, number);
			} else if (ridge) {
				put = this.kit.put(what < 0.6F ? "sensor_mast" : "antenna", p.x + 0.5, floor, p.z + 0.5, yaw, number);
			} else {
				put = false;
			}

			if (put) {
				this.done(p.x, p.y, p.z);
			}
		}
	}

	private boolean roof(int x, int y, int z) {
		BlockState state = this.kit.c.get(x, y, z);
		Cube cube = OsmaraBlocks.cubeOf(state);
		Family family = OsmaraBlocks.familyOf(state.getBlock());
		return !this.kit.c.changes(x, y, z) && !this.kit.c.changes(x, y + 1, z) && (cube != null ? CUBES.contains(cube) : family == OsmaraBlocks.ROOF_SEA || family == OsmaraBlocks.ROOF_CLAY || family != null && FAMILIES.contains(family));
	}

	/** Whether it is level round a cell. */
	private boolean level(int x, int z, double floor, int by) {
		for (int i = -by; i <= by; i++) {
			for (int j = -by; j <= by; j++) {
				double other = this.kit.floor(x + i + 0.5, (int) Math.floor(floor) + 1, z + j + 0.5);

				if (!(Math.abs(other - floor) < 0.01) || !this.whole(x + i, z + j, floor)) {
					return false;
				}
			}
		}

		return true;
	}

	/** Whether a cell's top is one level face, not a step. */
	private boolean whole(int x, int z, double floor) {
		int y = (int) Math.floor(floor - 0.01);
		VoxelShape shape = this.kit.c.get(x, y, z).getCollisionShape(EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO);
		return !shape.isEmpty() && y + shape.max(Direction.Axis.Y) < floor + 0.01 && shape.toAabbs().stream().anyMatch(box -> Math.abs(y + box.maxY - floor) < 0.01 && box.minX < 0.01 && box.maxX > 0.99 && box.minZ < 0.01 && box.maxZ > 0.99);
	}

	/** Whether the roof falls away on two sides of a cell that is itself level. */
	private boolean ridge(int x, int z, double floor) {
		if (!this.whole(x, z, floor)) {
			return false;
		}

		boolean along = this.kit.top(x + 1, z) < floor - 0.3 && this.kit.top(x - 1, z) < floor - 0.3;
		boolean across = this.kit.top(x, z + 1) < floor - 0.3 && this.kit.top(x, z - 1) < floor - 0.3;
		return along != across;
	}
}
