package com.phiro.sabercraft.planet.area.mist;

import java.util.Map;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraBlocks.Family;
import com.phiro.sabercraft.planet.prop.CommonProps;

/**
 * Phase 34: small helpers for the stilt village's builders: things against walls, beds and seats with their marks,
 * stairs, rope bridges, sails, the families' lanterns, things taken away in an overlay.
 */
final class MistKit {
	static final BlockState AIR = Blocks.AIR.defaultBlockState();
	/** Silver timber, tarred timber. */
	static final BlockState BEAM = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();
	static final BlockState TAR = Blocks.STRIPPED_WARPED_STEM.defaultBlockState();
	static final BlockState LOG = Blocks.CRIMSON_STEM.defaultBlockState();
	static final BlockState WET = Blocks.WARPED_STEM.defaultBlockState();
	/** An empty cell no prop hangs on: where a base prop is taken away in an overlay. */
	static final BlockState NOTHING = Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 0);
	/** The families' lantern colours (the variant of the {@code mist_lamp_*} props, modulo 8). */
	static final int RED = 0;
	static final int AMBER = 1;
	static final int GREEN = 2;
	static final int TEAL = 3;
	static final int BLUE = 4;
	static final int VIOLET = 5;
	static final int ROSE = 6;
	static final int WHITE = 7;
	/** How far the backs of things that stand against a wall lie behind their middle. */
	private static final Map<String, Double> BACKS = Map.ofEntries(Map.entry("wardrobe", 0.28), Map.entry("chest_drawers", 0.25), Map.entry("cupboard", 0.25),
			Map.entry("bookcase", 0.18), Map.entry("settle", 0.33), Map.entry("stove_iron", 0.4), Map.entry("stove_iron_off", 0.4), Map.entry("stove_tiled", 0.48),
			Map.entry("stove_small", 0.36), Map.entry("stove_small_off", 0.36), Map.entry("clock_stand", 0.2), Map.entry("harmonium", 0.35), Map.entry("altar", 0.35),
			Map.entry("bed_box", 0.7), Map.entry("chest", 0.4), Map.entry("desk_papers", 0.38), Map.entry("workbench", 0.46), Map.entry("net_table", 0.38),
			Map.entry("bench_wood", 0.26), Map.entry("planter", 0.26), Map.entry("table_side", 0.24), Map.entry("smoke_rack", 0.4), Map.entry("chair_arm", 0.46),
			Map.entry("boat_shelf", 0.3), Map.entry("mist_float_bench", 0.46), Map.entry("mist_nights", 0.24));

	private MistKit() {
	}

	/** Something that hangs on a wall: the free cell before the wall, the way it looks. */
	static void wall(Canvas c, String id, double x, double y, double z, Direction out, int variant) {
		double px = x == Math.rint(x) ? x + 0.5 : x;
		double pz = z == Math.rint(z) ? z + 0.5 : z;

		if (id.startsWith("lamp_") && !id.endsWith("_off") || id.equals("porthole_lit")) {
			Building.lamp(c, id, px, y, pz, Building.yaw(out), variant);
		} else {
			c.prop(id, px, y, pz, Building.yaw(out), variant);
		}
	}

	/** Something that stands with its back to a wall: the free cell before the wall, moved {@code along} the wall (to {@code out.getClockWise()}). */
	static void against(Canvas c, String id, int x, double y, int z, Direction out, double along, int variant) {
		double in = 0.5 - BACKS.getOrDefault(id, 0.5) - 0.02;
		Direction side = out.getClockWise();
		double px = x + 0.5 - out.getStepX() * in + side.getStepX() * along;
		double pz = z + 0.5 - out.getStepZ() * in + side.getStepZ() * along;

		if (id.equals("stove_iron") || id.equals("stove_small") || id.equals("stove_tiled") || id.equals("altar")) {
			Building.lamp(c, id, px, y, pz, Building.yaw(out), variant);
		} else {
			c.prop(id, px, y, pz, Building.yaw(out), variant);
		}
	}

	static void against(Canvas c, String id, int x, double y, int z, Direction out, int variant) {
		against(c, id, x, y, z, out, 0.0, variant);
	}

	/** A bed with its head to a side ({@code x, z}: the head's cell) and the mark on it (null: none). */
	static void bed(Canvas c, String id, int x, double y, int z, Direction head, int variant, String mark) {
		Direction foot = head.getOpposite();
		double px = x + 0.5 + foot.getStepX() * 0.52;
		double pz = z + 0.5 + foot.getStepZ() * 0.52;
		c.prop(id, px, y, pz, Building.yaw(foot), variant);

		if (mark != null) {
			c.mark("mist." + mark, px, y + (id.equals("bed_child") || id.equals("bed_bunk") ? 0.42 : 0.55), pz, Building.yaw(foot));
		}
	}

	/** A chair, stool or bench looking to {@code yaw}, and the mark to sit on it (null: none). */
	static void seat(Canvas c, String id, double x, double y, double z, float yaw, int variant, String mark) {
		c.prop(id, x, y, z, yaw, variant);

		if (mark != null) {
			double a = Math.toRadians(yaw);
			double ahead = id.equals("settle") ? 0.12 : id.equals("chair_arm") ? 0.09 : id.equals("bench_iron") ? 0.08 : 0.0;
			c.mark("mist." + mark, x - Math.sin(a) * ahead, y, z + Math.cos(a) * ahead, yaw);
		}
	}

	/** A flight of wooden stairs: the first step at x, y, z (y: the feet below), {@code rise} cells to {@code way}, {@code wide} cells to {@code way.getClockWise()}; opens what is over it. */
	static void flight(Canvas c, Family wood, int x, int y, int z, Direction way, int rise, int wide) {
		Direction side = way.getClockWise();

		for (int w = 0; w < wide; w++) {
			for (int i = 0; i < rise; i++) {
				int px = x + way.getStepX() * i + side.getStepX() * w;
				int pz = z + way.getStepZ() * i + side.getStepZ() * w;
				c.set(px, y + i, pz, wood.stairs(way));

				if (i > 0) {
					c.set(px, y + i - 1, pz, wood.stairs(way.getOpposite(), true));
				}

				c.clear(px, y + i + 1, pz, px, y + i + 3, pz);
			}
		}
	}

	/** A ladder one can climb, x, z the cell before the wall it leans on (made of a visible prop and invisible hold). */
	static void climb(Canvas c, String look, int x, int y, int z, Direction out, int top) {
		for (int h = y; h <= top; h++) {
			c.set(x, h, z, OsmaraBlocks.CLIMB.full());
		}

		for (int h = y, i = 0; h <= top; h += 2, i++) {
			c.prop(look, x + 0.5, h, z + 0.5, Building.yaw(out), i * 3 + x + z);
		}
	}

	/** A family's lantern on its hook, pole or cord ({@code kind}: hung, pole, wall), with its light. The colour is one of the eight. */
	static void lamp(Canvas c, String kind, double x, double y, double z, float yaw, int colour) {
		double high = switch (kind) {
			case "pole" -> 2.2;
			case "wall" -> 0.4;
			case "post" -> 0.9;
			default -> 0.2;
		};
		// (Cold colours below nine: the fog would shine white round them.)
		Building.light(c, x, y + high, z, colour == TEAL || colour == BLUE || colour == VIOLET ? 12 : 13);
		c.prop("mist_lamp_" + kind, x, y, z, yaw, colour + 8 * (int) (Noise.hash((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z), 77) * 16));
	}

	/** A lantern let down from a deck's edge ({@code y}: the deck's feet) to where the fog stands at night; {@code x, z}: the cell outside the rail. */
	static void deep(Canvas c, double x, double y, double z, Direction out, int colour) {
		double drop = Math.max(0.75, y - 75.2);

		if (!c.open((int) Math.floor(x), (int) Math.floor(y - drop - 0.6), (int) Math.floor(z))) {
			return;
		}

		Building.light(c, x, y - drop - 0.6, z, 13);
		c.prop("mist_lamp_deep", x, y, z, Building.yaw(out), colour + 8 * (int) Math.round(drop * 4.0));
	}

	/**
	 * A rope bridge along one axis from the edge a to the edge b (heights of the feet), {@code half} cells to each side of its line; it hangs through by
	 * {@code sag}. One can walk on it: thin boxes follow the planks.
	 */
	static void bridge(Canvas c, double ax, double ay, double az, double bx, double by, double bz, double half, double sag, int style) {
		double length = Math.hypot(bx - ax, bz - az);
		boolean along = Math.abs(bx - ax) > Math.abs(bz - az);
		c.prop("mist_bridge", (ax + bx) / 2.0, (ay + by) / 2.0, (az + bz) / 2.0, (float) Math.toDegrees(Math.atan2(bz - az, bx - ax)), CommonProps.span(length, by - ay, style));
		int from = (int) Math.floor(Math.min(along ? ax : az, along ? bx : bz) + 1.0E-3);
		int to = (int) Math.ceil(Math.max(along ? ax : az, along ? bx : bz) - 1.0E-3);

		for (int i = from; i < to; i++) {
			double t = (i + 0.5 - (along ? ax : az)) / (along ? bx - ax : bz - az);
			double y = ay + (by - ay) * t - 4.0 * sag * t * (1.0 - t);
			double side = along ? az + (bz - az) * t : ax + (bx - ax) * t;
			c.solid(along ? new AABB(i, y - 0.14, side - half, i + 1, y, side + half) : new AABB(side - half, y - 0.14, i, side + half, y, i + 1));

			for (int s = -1; s <= 1; s += 2) {
				double a = side + s * (half + 0.02);
				double b = side + s * (half + 0.12);
				c.solid(along ? new AABB(i, y, Math.min(a, b), i + 1, y + 1.0, Math.max(a, b)) : new AABB(Math.min(a, b), y, i, Math.max(a, b), y + 1.0, i + 1));
			}
		}
	}

	/** How deep a rope bridge hangs through in the middle for its length: the look and the boxes agree on it. */
	static double sag(double length) {
		return length * 0.055;
	}

	static void bridge(Canvas c, double ax, double ay, double az, double bx, double by, double bz, int style) {
		bridge(c, ax, ay, az, bx, by, bz, 1.0, sag(Math.hypot(bx - ax, bz - az)), style);
	}

	/** An old sail as a roof, n x n (6 or 4), y: the height of its corners; it stands on five poles on the floor {@code deck}. */
	static void sail(Canvas c, int n, double x, double y, double z, double deck, float yaw, int colour) {
		c.prop("mist_sail_" + n, x, y, z, yaw, colour + 8 * (int) Math.round(Math.max(0.0, y - deck) * 4.0));
	}

	/** Mends a finished roof with what was at hand: patches of other coverings, two rows high, a few cells long; every block keeps its shape. */
	static void motley(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, Family from, float share, int seed, Family... others) {
		for (int x = x0; x <= x1; x++) {
			for (int y = y0; y <= y1; y++) {
				for (int z = z0; z <= z1; z++) {
					BlockState state = c.get(x, y, z);

					if (OsmaraBlocks.familyOf(state.getBlock()) != from) {
						continue;
					}

					int row = Math.floorDiv(y, 2);
					int a = Math.floorDiv(x + (int) (Noise.hash(row, 1, z / 4, seed) * 4), 4);
					int b = Math.floorDiv(z + (int) (Noise.hash(row, 2, x / 4, seed) * 4), 4);
					float h = Noise.hash(a, row, b, seed + 3);

					if (h >= share) {
						continue;
					}

					Family other = others[(int) (h / share * others.length)];

					if (state.getBlock() instanceof StairBlock && other.stairs != null) {
						c.set(x, y, z, other.stairs(state.getValue(StairBlock.FACING), state.getValue(StairBlock.HALF) == Half.TOP).setValue(StairBlock.SHAPE, state.getValue(StairBlock.SHAPE)));
					} else if (state.getBlock() instanceof SlabBlock && other.slab != null) {
						c.set(x, y, z, state.getValue(SlabBlock.TYPE) == SlabType.TOP ? other.topSlab() : state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM ? other.slab() : other.full());
					} else if (state.getBlock() == from.block) {
						c.set(x, y, z, other.full());
					}
				}
			}
		}
	}

	/** In an overlay: takes away the props, their collision and their light in a box. */
	static void gone(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1) {
		for (int x = x0; x <= x1; x++) {
			for (int y = y0; y <= y1; y++) {
				for (int z = z0; z <= z1; z++) {
					BlockState state = c.get(x, y, z);

					if (OsmaraBlocks.anchor(state)) {
						c.set(x, y, z, NOTHING);
					} else if (state.is(Blocks.LIGHT) || state.is(Blocks.BARRIER)) {
						c.set(x, y, z, AIR);
					}
				}
			}
		}
	}

	/** Boards that were laid from what there was: mostly one wood, some of the other, here and there a plate; whole boards change, not cells. */
	static Paint planks(int seed, boolean alongX, float tarred) {
		return (x, y, z) -> {
			int row = alongX ? z : x;
			int run = alongX ? x : z;
			int board = Math.floorDiv(run + (int) (Noise.hash(row, y, 3, seed) * 7), 5);
			float h = Noise.hash(row, board, y, seed + 1);
			return h < tarred * 0.45F ? OsmaraBlocks.BOATWOOD.full() : h > 0.955F ? Building.axis(BEAM, alongX ? Direction.Axis.X : Direction.Axis.Z) : OsmaraBlocks.DRIFTWOOD.full();
		};
	}

	/** Wall boards with patches of ship's plate in one colour. */
	static Paint patched(int seed, Family wood, OsmaraBlocks.Cube plate, float share) {
		return (x, y, z) -> {
			float h = Noise.hash(Math.floorDiv(x + 1, 2), Math.floorDiv(y, 2), Math.floorDiv(z, 2), seed);
			float g = Noise.hash(x, y, z, seed + 1);
			return h < share ? plate.state() : g < 0.08F ? (wood == OsmaraBlocks.DRIFTWOOD ? OsmaraBlocks.BOATWOOD : OsmaraBlocks.DRIFTWOOD).full() : wood.full();
		};
	}

	/** Burnt wood and soot. */
	static Paint burnt(int seed) {
		return Canvas.mix(seed, Blocks.COAL_BLOCK, Blocks.BLACKSTONE, Blocks.BLACKSTONE, Blocks.CRACKED_NETHER_BRICKS, OsmaraBlocks.SHELFSTONE_DARK);
	}
}
