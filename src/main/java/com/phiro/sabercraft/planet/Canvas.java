package com.phiro.sabercraft.planet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: what an {@link Area} builds with (map space). Cells it does not touch keep the land (or
 * what an area before it built). Besides blocks it places props (models the client bakes into the
 * land, with their own collision), and names places ("marks") and rooms ("zones") the story uses.
 */
public final class Canvas {
	private static final BlockState AIR = Blocks.AIR.defaultBlockState();
	private final OsmaraMap map;
	private final OsmaraMap.Built base;
	/** What is being built on: the area itself, or one of its overlays. */
	private OsmaraMap.Built own;
	private String overlay;
	private final Area area;

	Canvas(OsmaraMap map, OsmaraMap.Built own, Area area) {
		this.map = map;
		this.base = own;
		this.own = own;
		this.area = area;
	}

	/**
	 * What is different while something holds, by its name ("fort.gate.open"): everything
	 * {@code change} builds is there only while the story shows that overlay ({@code OsmaraWorld.show}).
	 * Several areas may add to the same overlay; within one area it can be added to more than once.
	 */
	public void overlay(String name, Runnable change) {
		if (this.overlay != null) {
			throw new IllegalStateException("Overlay in an overlay: " + name);
		}

		this.overlay = name;
		this.own = this.base.overlays.computeIfAbsent(name, unused -> new OsmaraMap.Built(this.base.order, this.area));

		try {
			change.run();
		} finally {
			this.own = this.base;
			this.overlay = null;
		}
	}

	// --- Cells -------------------------------------------------------------------------------------

	public boolean inside(int x, int y, int z) {
		return x >= this.area.x0() && x < this.area.x1() && z >= this.area.z0() && z < this.area.z1() && y >= 0 && y < Osmara.HEIGHT;
	}

	public BlockState get(int x, int y, int z) {
		if (y < 0 || y >= Osmara.HEIGHT) {
			return AIR;
		}

		BlockState mine = this.own.get(x, y, z);

		if (mine == null && this.own != this.base) {
			mine = this.base.get(x, y, z);
		}

		return mine != null ? mine : this.map.before(this.base.order, x, y, z);
	}

	/** Puts a block (outside the area's bounds nothing happens). */
	public void set(int x, int y, int z, BlockState state) {
		if (this.inside(x, y, z)) {
			this.own.set(x, y, z, state);

			// What stood there before is gone, and what it collided with too (a barrier said so is a whole one).
			if (!OsmaraBlocks.anchor(state) && !state.is(Blocks.SNOW)) {
				long key = BlockPos.asLong(x, y, z);
				this.own.boxes.remove(key);

				if (this.own != this.base && this.base.boxes.containsKey(key) || this.map.shapedBefore(this.base.order, x, y, z)) {
					this.own.cut.add(key);
				}
			}
		}
	}

	public void set(int x, int y, int z, OsmaraBlocks.Cube cube) {
		this.set(x, y, z, cube.state());
	}

	public void set(int x, int y, int z, Block block) {
		this.set(x, y, z, block.defaultBlockState());
	}

	public void air(int x, int y, int z) {
		this.set(x, y, z, AIR);
	}

	public boolean isAir(int x, int y, int z) {
		return this.get(x, y, z).isAir();
	}

	/** Whether a cell is empty or holds only something one walks through (grass, an anchor, snow). */
	public boolean open(int x, int y, int z) {
		BlockState state = this.get(x, y, z);
		return state.isAir() || OsmaraBlocks.anchor(state) || !state.blocksMotion();
	}

	/** The highest solid cell of the land alone (without what areas built). */
	public int land(int x, int z) {
		return this.map.surface(x, z);
	}

	/** The height one stands at on a spot, thin layers included, looking down from {@code from}. */
	public double ground(double x, double z, int from) {
		int xx = (int) Math.floor(x);
		int zz = (int) Math.floor(z);
		int y = Math.min(from, Osmara.HEIGHT - 1);

		// (What only stands in the way there is no ground: the room that a railing or a thing takes, a fence, bars.)
		while (y > 0 && (this.open(xx, y, zz) || !this.carries(this.get(xx, y, zz)))) {
			y--;
		}

		y++;
		BlockState state = this.get(xx, y, zz);
		return state.is(Blocks.SNOW) ? y + (state.getValue(BlockStateProperties.LAYERS) - 1) / 8.0 : y;
	}

	public double ground(double x, double z) {
		return this.ground(x, z, Osmara.HEIGHT - 1);
	}

	/** Whether one can stand on such a block, and things too: not on the room a thing takes, nor on something as thin as a fence. */
	private boolean carries(BlockState state) {
		return !state.is(Blocks.BARRIER) && !(state.getBlock() instanceof net.minecraft.world.level.block.CrossCollisionBlock) && !(state.getBlock() instanceof net.minecraft.world.level.block.WallBlock)
				&& !(state.getBlock() instanceof net.minecraft.world.level.block.FenceGateBlock) && !(state.getBlock() instanceof net.minecraft.world.level.block.ChainBlock);
	}

	/** The highest solid cell now, looking down from {@code from}. */
	public int top(int x, int z, int from) {
		for (int y = Math.min(from, Osmara.HEIGHT - 1); y > 0; y--) {
			if (!this.open(x, y, z)) {
				return y;
			}
		}

		return 0;
	}

	public int top(int x, int z) {
		return this.top(x, z, Osmara.HEIGHT - 1);
	}

	// --- Shapes ------------------------------------------------------------------------------------

	/** A block chosen by the place (for mixed walls and floors). */
	@FunctionalInterface
	public interface Paint {
		/** The block for a cell, or null to leave it. */
		BlockState at(int x, int y, int z);
	}

	/** A mix of materials: each cell takes one of them, always the same one. */
	public static Paint mix(int seed, Object... materials) {
		BlockState[] states = new BlockState[materials.length];

		for (int i = 0; i < materials.length; i++) {
			states[i] = state(materials[i]);
		}

		return (x, y, z) -> states[(int) (Noise.hash(x, y, z, seed) * states.length)];
	}

	/** Mostly {@code main}, here and there one of the others ({@code share}: 0..1). */
	public static Paint worn(int seed, float share, Object main, Object... others) {
		BlockState base = state(main);
		BlockState[] states = new BlockState[others.length];

		for (int i = 0; i < others.length; i++) {
			states[i] = state(others[i]);
		}

		return (x, y, z) -> Noise.hash(x, y, z, seed) < share ? states[(int) (Noise.hash(x, y, z, seed + 1) * states.length)] : base;
	}

	/** A block state from a state, a block or one of the planet's cubes. */
	public static BlockState state(Object material) {
		return switch (material) {
			case BlockState state -> state;
			case Block block -> block.defaultBlockState();
			case OsmaraBlocks.Cube cube -> cube.state();
			case OsmaraBlocks.Family family -> family.full();
			default -> throw new IllegalArgumentException("Not a material: " + material);
		};
	}

	/** Fills a box; both corners included, in any order. */
	public void fill(int xa, int ya, int za, int xb, int yb, int zb, Paint paint) {
		for (int y = Math.min(ya, yb); y <= Math.max(ya, yb); y++) {
			for (int x = Math.min(xa, xb); x <= Math.max(xa, xb); x++) {
				for (int z = Math.min(za, zb); z <= Math.max(za, zb); z++) {
					BlockState state = paint.at(x, y, z);

					if (state != null) {
						this.set(x, y, z, state);
					}
				}
			}
		}
	}

	public void fill(int xa, int ya, int za, int xb, int yb, int zb, Object material) {
		BlockState state = state(material);
		this.fill(xa, ya, za, xb, yb, zb, (Paint) (x, y, z) -> state);
	}

	public void clear(int xa, int ya, int za, int xb, int yb, int zb) {
		this.fill(xa, ya, za, xb, yb, zb, AIR);
	}

	/** The four walls of a box (no floor, no ceiling). */
	public void walls(int xa, int ya, int za, int xb, int yb, int zb, Paint paint) {
		int x0 = Math.min(xa, xb);
		int x1 = Math.max(xa, xb);
		int z0 = Math.min(za, zb);
		int z1 = Math.max(za, zb);
		this.fill(x0, ya, z0, x1, yb, z1, (x, y, z) -> x == x0 || x == x1 || z == z0 || z == z1 ? paint.at(x, y, z) : null);
	}

	public void walls(int xa, int ya, int za, int xb, int yb, int zb, Object material) {
		BlockState state = state(material);
		this.walls(xa, ya, za, xb, yb, zb, (Paint) (x, y, z) -> state);
	}

	/** A flat disc of cells whose middles lie within {@code radius} of a point. */
	public void disc(double cx, int y, double cz, double radius, Paint paint) {
		for (int x = (int) Math.floor(cx - radius); x <= Math.ceil(cx + radius); x++) {
			for (int z = (int) Math.floor(cz - radius); z <= Math.ceil(cz + radius); z++) {
				if (Math.hypot(x + 0.5 - cx, z + 0.5 - cz) <= radius) {
					BlockState state = paint.at(x, y, z);

					if (state != null) {
						this.set(x, y, z, state);
					}
				}
			}
		}
	}

	/** An upright pillar or tower, solid. */
	public void cylinder(double cx, int y0, double cz, double radius, int y1, Paint paint) {
		for (int y = y0; y <= y1; y++) {
			this.disc(cx, y, cz, radius, paint);
		}
	}

	/** The wall of a round tower: cells between two radii. */
	public void tube(double cx, int y0, double cz, double inner, double outer, int y1, Paint paint) {
		for (int y = y0; y <= y1; y++) {
			this.disc(cx, y, cz, outer, (x, yy, z) -> Math.hypot(x + 0.5 - cx, z + 0.5 - cz) > inner ? paint.at(x, yy, z) : null);
		}
	}

	/** Cells along a line in space, {@code radius} thick (0: one cell). */
	public void line(double xa, double ya, double za, double xb, double yb, double zb, double radius, Paint paint) {
		double length = Math.sqrt((xb - xa) * (xb - xa) + (yb - ya) * (yb - ya) + (zb - za) * (zb - za));
		int steps = Math.max(1, (int) Math.ceil(length * 2.0));

		for (int i = 0; i <= steps; i++) {
			double t = i / (double) steps;
			this.ball(xa + (xb - xa) * t, ya + (yb - ya) * t, za + (zb - za) * t, radius, paint);
		}
	}

	public void ball(double cx, double cy, double cz, double radius, Paint paint) {
		if (radius < 0.5) {
			int x = (int) Math.floor(cx);
			int y = (int) Math.floor(cy);
			int z = (int) Math.floor(cz);
			BlockState state = paint.at(x, y, z);

			if (state != null) {
				this.set(x, y, z, state);
			}

			return;
		}

		for (int x = (int) Math.floor(cx - radius); x <= Math.ceil(cx + radius); x++) {
			for (int y = (int) Math.floor(cy - radius); y <= Math.ceil(cy + radius); y++) {
				for (int z = (int) Math.floor(cz - radius); z <= Math.ceil(cz + radius); z++) {
					double dx = x + 0.5 - cx;
					double dy = y + 0.5 - cy;
					double dz = z + 0.5 - cz;

					if (dx * dx + dy * dy + dz * dz <= radius * radius) {
						BlockState state = paint.at(x, y, z);

						if (state != null) {
							this.set(x, y, z, state);
						}
					}
				}
			}
		}
	}

	/** Fills down from {@code y} to the ground under a cell (posts, foundations). */
	public void down(int x, int y, int z, Paint paint) {
		for (int yy = y; yy > 1; yy--) {
			if (!this.open(x, yy, z)) {
				return;
			}

			BlockState state = paint.at(x, yy, z);

			if (state != null) {
				this.set(x, yy, z, state);
			}
		}
	}

	/** Puts a trapdoor that opens by hand (all others are shutters and shelves and stay as they are). */
	public void hatch(int x, int y, int z, BlockState trapdoor) {
		this.set(x, y, z, trapdoor);
		this.base.hatches.add(BlockPos.asLong(x, y, z));
	}

	/** Water in a cell. */
	public void water(int x, int y, int z) {
		this.set(x, y, z, Blocks.WATER.defaultBlockState());
	}

	/** A block turned to a side, for blocks that have one (lanterns, barrels, ladders, ...). */
	public static BlockState facing(Block block, Direction side) {
		BlockState state = block.defaultBlockState();

		if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
			return state.setValue(BlockStateProperties.HORIZONTAL_FACING, side);
		}

		return state.hasProperty(BlockStateProperties.FACING) ? state.setValue(BlockStateProperties.FACING, side) : state;
	}

	// --- Props -------------------------------------------------------------------------------------

	/**
	 * Places a prop ({@link PropType}) with its foot's middle at a point (map space), turned by
	 * {@code yaw} degrees (0: its front to the south, 90: west, as a player looks). Its cell must be
	 * open: the prop hangs on it (an anchor is put there). Returns whether it could be placed.
	 */
	public boolean prop(PropType type, double x, double y, double z, float yaw, int variant) {
		Settle.Move move = Settle.move(type.id, x, y, z);

		if (move == Settle.GONE) {
			return false;
		}

		if (move != null) {
			x += move.by().x;
			y += move.by().y;
			z += move.by().z;

			if (move.yaw() != null) {
				yaw = move.yaw();
				variant = move.variant();
			}
		}

		Vec3 out = Settle.out(type.id, x, y, z);

		if (out != null) {
			x += out.x;
			y += out.y;
			z += out.z;
		}

		int cx = (int) Math.floor(x);
		int cy = (int) Math.floor(y + 0.001);
		int cz = (int) Math.floor(z);

		if (!this.inside(cx, cy, cz)) {
			return false;
		}

		// The cell it hangs on: its own, else the nearest open one above or beside.
		int[] cell = this.anchorCell(cx, cy, cz);

		if (cell == null) {
			return false;
		}

		this.anchor(cell);
		OsmaraMap.Prop prop = new OsmaraMap.Prop(type, x, y, z, yaw, variant, BlockPos.asLong(cell[0], cell[1], cell[2]),
				this.overlay);
		Vec3 hair = Settle.hair(type.id, x, y, z);
		this.own.props.add(hair == null ? prop : new OsmaraMap.Prop(type, x + hair.x, y + hair.y, z + hair.z, yaw, variant, prop.cell(), this.overlay));

		for (AABB box : type.solid(prop)) {
			this.solid(box);
		}

		return true;
	}

	public boolean prop(PropType type, double x, double y, double z, float yaw) {
		return this.prop(type, x, y, z, yaw, (int) (Noise.hash((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z), 901) * 1024));
	}

	public boolean prop(String id, double x, double y, double z, float yaw) {
		return this.prop(PropType.of(id), x, y, z, yaw);
	}

	public boolean prop(String id, double x, double y, double z, float yaw, int variant) {
		return this.prop(PropType.of(id), x, y, z, yaw, variant);
	}

	/** What {@link #prop} has just placed, as it really stands (it may have been moved to its footing or out of a wall). */
	public OsmaraMap.Prop placed() {
		return this.own.props.getLast();
	}

	/** The props this area has placed so far (those of the overlays are not among them): for changes that touch many, like lamps that go out. */
	public List<OsmaraMap.Prop> props() {
		return List.copyOf(this.base.props);
	}

	/**
	 * In an overlay: takes things of the base away from the cell they hang on. Whatever else hangs on that cell (a table and the lantern
	 * on it may share one) is hung up again, so that it does not go with them.
	 */
	public void unhang(BlockPos cell, java.util.function.Predicate<OsmaraMap.Prop> gone) {
		this.set(cell.getX(), cell.getY(), cell.getZ(), Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 0));

		for (OsmaraMap.Prop prop : this.base.props) {
			if (prop.cell() == cell.asLong() && !gone.test(prop)) {
				this.prop(prop.type(), prop.x(), prop.y(), prop.z(), prop.yaw(), prop.variant());
			}
		}
	}

	/** The props its {@link #overlay}s bring, those so far. */
	public List<OsmaraMap.Prop> changedProps() {
		return this.base.overlays.values().stream().flatMap(built -> built.props.stream()).toList();
	}

	/** Whether one of the area's {@link #overlay}s so far touches a cell. */
	public boolean changes(int x, int y, int z) {
		for (OsmaraMap.Built built : this.base.overlays.values()) {
			if (built.get(x, y, z) != null) {
				return true;
			}
		}

		return false;
	}

	/** The places this area has named so far. */
	public java.util.Collection<OsmaraMap.Mark> marks() {
		return java.util.Collections.unmodifiableCollection(this.base.marks.values());
	}

	/** Whether a point lies in one of the rooms named so far ({@link #zone} with {@code indoors}). */
	public boolean indoors(double x, double y, double z) {
		for (OsmaraMap.Zone zone : this.base.zones) {
			if (zone.indoors() && zone.box().contains(x, y, z)) {
				return true;
			}
		}

		return false;
	}

	/**
	 * Once an area is built: where something was put into the cell a prop hangs on after the prop, the prop gets another cell near it. (It is
	 * drawn from there: without one nobody would see it, though one would still bump into it.)
	 */
	void finish() {
		this.settle();
		this.hang();
		this.firm();

		for (Map.Entry<String, OsmaraMap.Built> entry : this.base.overlays.entrySet()) {
			this.own = entry.getValue();
			this.overlay = entry.getKey();
			this.settle();
			this.hang();
			this.firm();
		}

		this.own = this.base;
		this.overlay = null;
	}

	/**
	 * Whatever was cleared, laid or built after a thing had been put there may have taken what the thing collides with: whoever sees a bench has
	 * to bump into it, and people walk round it.
	 */
	private void firm() {
		for (OsmaraMap.Prop prop : List.copyOf(this.own.props)) {
			BlockPos cell = BlockPos.of(prop.cell());

			if (!OsmaraBlocks.anchor(this.get(cell.getX(), cell.getY(), cell.getZ()))) {
				continue;
			}

			for (AABB box : prop.type().solid(prop)) {
				this.solid(box, true);
			}
		}
	}

	private boolean held(int x, int y, int z, AABB part) {
		for (AABB box : this.own.boxes.getOrDefault(BlockPos.asLong(x, y, z), List.of())) {
			if (box.minX <= part.minX + 0.001 && box.minY <= part.minY + 0.001 && box.minZ <= part.minZ + 0.001 && box.maxX >= part.maxX - 0.001
					&& box.maxY >= part.maxY - 0.001 && box.maxZ >= part.maxZ - 0.001) {
				return true;
			}
		}

		return false;
	}

	/** Thin salt or silt whose ground was dug away, or built over with a half step, does not stay in the air. */
	private void settle() {
		List<BlockPos> loose = new ArrayList<>();
		Map<BlockState, Boolean> bears = new HashMap<>();

		for (long chunk : this.own.chunks()) {
			this.own.cells((int) (chunk >> 32), (int) chunk, (x, y, z, state) -> {
				if (state.is(Blocks.SNOW)) {
					if (!this.bears(bears, this.get(x, y - 1, z), x, y - 1, z)) {
						loose.add(new BlockPos(x, y, z));
					}
				} else if (!this.bears(bears, state, x, y, z) && this.own.read(x, y + 1, z) == null && this.get(x, y + 1, z).is(Blocks.SNOW)) {
					loose.add(new BlockPos(x, y + 1, z));
				}
			});
		}

		loose.forEach(cell -> this.air(cell.getX(), cell.getY(), cell.getZ()));

		// Under water there is water, down to the ground: no hole with air in it.
		List<BlockPos> holes = new ArrayList<>();

		for (long chunk : this.own.chunks()) {
			this.own.cells((int) (chunk >> 32), (int) chunk, (x, y, z, state) -> {
				if (state.is(Blocks.WATER) && y > 1 && this.isAir(x, y - 1, z) && !this.isAir(x, y - 2, z)) {
					holes.add(new BlockPos(x, y - 1, z));
				}
			});
		}

		holes.forEach(cell -> this.set(cell.getX(), cell.getY(), cell.getZ(), Blocks.WATER));

		// What stands on such a layer, or on a half step, stands over a gap: the ground comes up to it.
		Map<BlockPos, BlockState> filled = new HashMap<>();

		for (long chunk : this.own.chunks()) {
			this.own.cells((int) (chunk >> 32), (int) chunk, (x, y, z, state) -> {
				int low = half(state) ? y : y - 1;
				BlockState layer = this.get(x, low, z);
				BlockState top = this.get(x, low + 1, z);

				if (half(layer) && stands(top)) {
					BlockState ground = this.get(x, low - 1, z);
					OsmaraBlocks.Family family = OsmaraBlocks.familyOf(layer.getBlock());
					BlockState fill = family != null && layer.is(family.slab) ? family.full() : whole(ground) ? ground : whole(top) ? top : null;

					if (fill != null) {
						filled.put(new BlockPos(x, low, z), fill);
					}
				}
			});
		}

		filled.forEach((cell, state) -> {
			BlockState layer = this.get(cell.getX(), cell.getY(), cell.getZ());
			this.set(cell.getX(), cell.getY(), cell.getZ(), state);

			// (Where the thing goes away some time, one walks on the layer again.)
			for (OsmaraMap.Built built : this.own == this.base ? this.base.overlays.values() : List.<OsmaraMap.Built>of()) {
				BlockState then = built.get(cell.getX(), cell.getY() + 1, cell.getZ());

				if (then != null && !stands(then) && built.get(cell.getX(), cell.getY(), cell.getZ()) == null) {
					built.set(cell.getX(), cell.getY(), cell.getZ(), layer);
				}
			}
		});
	}

	private static boolean half(BlockState state) {
		return state.is(Blocks.SNOW) || state.getBlock() instanceof SlabBlock && state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM;
	}

	private static boolean whole(BlockState state) {
		return !state.is(Blocks.BARRIER) && !OsmaraBlocks.anchor(state) && Block.isShapeFullBlock(state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
	}

	/** Whether a block reaches down to the bottom of its cell. */
	private static boolean stands(BlockState state) {
		return !state.isAir() && !state.is(Blocks.BARRIER) && !state.is(Blocks.LIGHT) && !OsmaraBlocks.anchor(state) && state.getFluidState().isEmpty()
				&& state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).min(Direction.Axis.Y) < 0.01;
	}

	/** Whether something thin can lie on what is in a cell. */
	private boolean bears(Map<BlockState, Boolean> known, BlockState state, int x, int y, int z) {
		if (state.is(Blocks.BARRIER) || OsmaraBlocks.anchor(state)) {
			if (!this.shaped(x, y, z)) {
				return state.is(Blocks.BARRIER);
			}

			List<AABB> boxes = this.own.boxes.get(BlockPos.asLong(x, y, z));
			boxes = boxes == null ? this.base.boxes.get(BlockPos.asLong(x, y, z)) : boxes;
			return boxes != null && boxes.stream().anyMatch(box -> box.maxY > 0.9);
		}

		// (The whole of its top: over the lower half of a stair such a layer would lie in the air.)
		return known.computeIfAbsent(state, s -> s.getFluidState().isEmpty()
				&& (s.is(Blocks.SNOW) || Block.isFaceFull(s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO), Direction.UP)));
	}

	private void hang() {
		for (int i = 0; i < this.own.props.size(); i++) {
			OsmaraMap.Prop prop = this.own.props.get(i);
			BlockState there = this.get(BlockPos.getX(prop.cell()), BlockPos.getY(prop.cell()), BlockPos.getZ(prop.cell()));

			if (OsmaraBlocks.anchor(there) || there.is(Blocks.SNOW)) {
				continue;
			}

			int[] cell = this.anchorCell((int) Math.floor(prop.x()), (int) Math.floor(prop.y() + 0.001), (int) Math.floor(prop.z()));

			if (cell != null) {
				this.anchor(cell);
				this.own.props.set(i, new OsmaraMap.Prop(prop.type(), prop.x(), prop.y(), prop.z(), prop.yaw(), prop.variant(), BlockPos.asLong(cell[0], cell[1], cell[2]), prop.overlay()));
			}
		}
	}

	/** Makes a cell one that things hang on (a thin layer stays: they hang on it as well). */
	private void anchor(int[] cell) {
		BlockState there = this.get(cell[0], cell[1], cell[2]);

		if (OsmaraBlocks.anchor(there) || there.is(Blocks.SNOW)) {
			return;
		}

		if (there.is(Blocks.BARRIER) && !this.shaped(cell[0], cell[1], cell[2])) {
			// (What was solid stays solid, though a prop hangs in it now.)
			this.own.shape(cell[0], cell[1], cell[2], new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
		}

		this.own.set(cell[0], cell[1], cell[2], there.getFluidState().isEmpty() ? OsmaraBlocks.ANCHOR : OsmaraBlocks.ANCHOR_WET);
	}

	private int[] anchorCell(int x, int y, int z) {
		int[][] order = {{0, 0, 0}, {0, 1, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, -1, 0}, {0, 2, 0}, {1, 1, 0}, {-1, 1, 0}, {0, 1, 1}, {0, 1, -1}};

		for (int[] o : order) {
			BlockState state = this.get(x + o[0], y + o[1], z + o[2]);

			if (this.inside(x + o[0], y + o[1], z + o[2]) && (state.isAir() || OsmaraBlocks.anchor(state) || state.is(Blocks.SNOW) || state.is(Blocks.WATER) || state.is(Blocks.BARRIER))) {
				return new int[] {x + o[0], y + o[1], z + o[2]};
			}
		}

		return null;
	}

	/** Whether something was said about what a cell collides with. */
	private boolean shaped(int x, int y, int z) {
		long key = BlockPos.asLong(x, y, z);

		if (this.own.boxes.containsKey(key) || this.own != this.base && this.own.cut.contains(key)) {
			return this.own.boxes.containsKey(key);
		}

		return this.base.boxes.containsKey(key) || !this.base.cut.contains(key) && this.map.shapedBefore(this.base.order, x, y, z);
	}

	/** Makes a box (map space) solid without showing anything: its cells collide with exactly this shape. */
	public void solid(AABB box) {
		this.solid(box, false);
	}

	/** {@code again}: it was said before, and only what has gone since is said anew. */
	private void solid(AABB box, boolean again) {
		for (int x = (int) Math.floor(box.minX + 1.0E-4); x <= (int) Math.floor(box.maxX - 1.0E-4); x++) {
			for (int y = (int) Math.floor(box.minY + 1.0E-4); y <= (int) Math.floor(box.maxY - 1.0E-4); y++) {
				for (int z = (int) Math.floor(box.minZ + 1.0E-4); z <= (int) Math.floor(box.maxZ - 1.0E-4); z++) {
					BlockState state = this.get(x, y, z);
					AABB part = new AABB(Math.max(0.0, box.minX - x), Math.max(0.0, box.minY - y), Math.max(0.0, box.minZ - z), Math.min(1.0, box.maxX - x), Math.min(1.0, box.maxY - y),
							Math.min(1.0, box.maxZ - z));

					if (again && this.held(x, y, z, part)) {
						continue;
					}

					if (state.is(Blocks.LIGHT) && !state.getFluidState().isEmpty()) {
						// (A light in the water: the water stays, or there would be a hole in it.)
						this.set(x, y, z, OsmaraBlocks.ANCHOR_WET);
					} else if (state.isAir() || state.is(Blocks.LIGHT)) {
						this.set(x, y, z, Blocks.BARRIER);

						// (A light that was there first shines from above it: a bench under a lamp is a bench.)
						if (!state.isAir() && this.isAir(x, y + 1, z)) {
							this.set(x, y + 1, z, state);
						}
					} else if (state.is(Blocks.BARRIER) && !this.shaped(x, y, z)) {
						// (Wholly solid as it is: a shape would only take from it.)
						continue;
					} else if (!OsmaraBlocks.anchor(state) && !state.is(Blocks.SNOW) && !state.is(Blocks.BARRIER)) {
						continue;
					}

					this.own.shape(x, y, z, part);
				}
			}
		}
	}

	// --- Names -------------------------------------------------------------------------------------

	/** Names a place to stand (the feet, map space) and the way one looks there. */
	public void mark(String name, double x, double y, double z, float yaw) {
		OsmaraMap.Mark before = this.base.marks.put(name, new OsmaraMap.Mark(name, x, y, z, yaw));

		if (before != null) {
			throw new IllegalStateException("Mark named twice: " + name);
		}
	}

	/** Names a room or a quarter: {@code indoors} keeps wind, rain and fog out and mutes the outside. */
	public void zone(String name, double x0, double y0, double z0, double x1, double y1, double z1, boolean indoors) {
		this.base.zones.add(new OsmaraMap.Zone(name, new AABB(x0, y0, z0, x1, y1, z1), indoors));
	}

	/** A number 0..1 that belongs to a cell. */
	public float random(int x, int y, int z, int salt) {
		return Noise.hash(x, y, z, salt);
	}
}
