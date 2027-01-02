package com.phiro.sabercraft.planet.area.town;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraBlocks.Family;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Phase 34: small helpers for the town's builders: furniture against walls, laid tables, beds and seats with their
 * marks, cuts into the hill, things taken away in an overlay.
 */
final class TownKit {
	/** The lower town's usual height for the feet. */
	static final int G = 86;
	static final BlockState AIR = Blocks.AIR.defaultBlockState();
	static final BlockState BEAM = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();
	static final BlockState TAR_BEAM = Blocks.STRIPPED_WARPED_STEM.defaultBlockState();
	/** An empty cell no prop hangs on: where a base prop is taken away in an overlay. */
	static final BlockState NOTHING = Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 0);
	/** How far the backs of things that stand against a wall lie behind their middle. */
	private static final Map<String, Double> BACKS = Map.ofEntries(Map.entry("wardrobe", 0.28), Map.entry("chest_drawers", 0.25), Map.entry("cupboard", 0.25),
			Map.entry("bookcase", 0.18), Map.entry("settle", 0.33), Map.entry("stove_iron", 0.4), Map.entry("stove_iron_off", 0.4), Map.entry("stove_tiled", 0.48),
			Map.entry("stove_small", 0.36), Map.entry("clock_stand", 0.2), Map.entry("harmonium", 0.35), Map.entry("altar", 0.35), Map.entry("bed_box", 0.7), Map.entry("chest", 0.4),
			Map.entry("desk_papers", 0.38), Map.entry("workbench", 0.46), Map.entry("droid_bench", 0.42), Map.entry("net_table", 0.38), Map.entry("bench_wood", 0.26),
			Map.entry("machine_tall", 0.45), Map.entry("gas_bottles", 0.22), Map.entry("planter", 0.26), Map.entry("table_side", 0.24), Map.entry("smoke_rack", 0.4),
			Map.entry("scale_floor", 0.5), Map.entry("crate_metal", 0.42), Map.entry("bench_iron", 0.42), Map.entry("console", 0.45), Map.entry("chair_arm", 0.46));

	private TownKit() {
	}

	static float yaw(Direction out) {
		return Building.yaw(out);
	}

	/** Something that hangs on a wall: the free cell before the wall, the way it looks. */
	static void wall(Canvas c, String id, int x, double y, int z, Direction out, int variant) {
		if (id.startsWith("lamp_") || id.equals("porthole_lit")) {
			Building.lamp(c, id, x + 0.5, y, z + 0.5, yaw(out), variant);
		} else {
			c.prop(id, x + 0.5, y, z + 0.5, yaw(out), variant);
		}
	}

	/** Something that stands with its back to a wall: the free cell before the wall, moved {@code along} the wall (to {@code out.getClockWise()}). */
	static void against(Canvas c, String id, int x, double y, int z, Direction out, double along, int variant) {
		double back = BACKS.getOrDefault(id, 0.5);
		double in = 0.5 - back - 0.02;
		Direction side = out.getClockWise();
		double px = x + 0.5 - out.getStepX() * in + side.getStepX() * along;
		double pz = z + 0.5 - out.getStepZ() * in + side.getStepZ() * along;

		if (id.equals("stove_iron") || id.equals("stove_small") || id.equals("stove_tiled") || id.equals("droid_bench") || id.equals("altar")) {
			Building.lamp(c, id, px, y, pz, yaw(out), variant);
		} else {
			c.prop(id, px, y, pz, yaw(out), variant);
		}
	}

	static void against(Canvas c, String id, int x, double y, int z, Direction out, int variant) {
		against(c, id, x, y, z, out, 0.0, variant);
	}

	/** A bed with its head to a side ({@code x, z}: the head's cell), and a mark on it to sleep ({@code town.} is put before it; null: none). */
	static void bed(Canvas c, String id, int x, double y, int z, Direction head, int variant, String mark) {
		Direction foot = head.getOpposite();
		double px = x + 0.5 + foot.getStepX() * 0.52;
		double pz = z + 0.5 + foot.getStepZ() * 0.52;
		c.prop(id, px, y, pz, yaw(foot), variant);

		if (mark != null) {
			double high = switch (id) {
				case "bed_child", "bed_bunk" -> 0.42;
				case "med_bed" -> 0.72;
				default -> 0.55;
			};
			// (A hand down from the headboard.)
			c.mark("town." + mark, px + foot.getStepX() * 0.13, y + high, pz + foot.getStepZ() * 0.13, yaw(foot));
		}
	}

	/** A chair, stool or bench at a point, looking to {@code yaw}, and a mark on it to sit ({@code town.} is put before it; null: none). */
	static void seat(Canvas c, String id, double x, double y, double z, float yaw, int variant, String mark) {
		c.prop(id, x, y, z, yaw, variant);

		if (mark != null) {
			double a = Math.toRadians(yaw);
			double ahead = id.equals("settle") ? 0.12 : id.equals("chair_arm") ? 0.09 : id.equals("bench_iron") ? 0.08 : 0.0;
			c.mark("town." + mark, x - Math.sin(a) * ahead, y, z + Math.cos(a) * ahead, yaw);
		}
	}

	/** Cuts a passage's room out of a hill: everything above {@code feet} in a box, up to the sky. */
	static void open(Canvas c, int x0, int feet, int z0, int x1, int z1) {
		c.clear(x0, feet, z0, x1, feet + 22, z1);
	}

	/** Ground at one height with a paving; filled up below, cleared above. */
	static void ground(Canvas c, int x, int feet, int z, BlockState top) {
		// (Two more: thin layers and tufts on the old ground.)
		int high = Math.max(feet + 4, c.top(x, z, feet + 24) + 2);

		for (int y = feet; y <= high; y++) {
			c.air(x, y, z);
		}

		c.set(x, feet - 1, z, top);
		c.down(x, feet - 2, z, (a, b, d) -> OsmaraBlocks.SHELFSTONE.state());
	}

	/** Is a point in a polygon {x, z, x, z, ...}? */
	static boolean in(double[] p, double x, double z) {
		boolean in = false;

		for (int i = 0, j = p.length - 2; i < p.length; j = i, i += 2) {
			if (p[i + 1] > z != p[j + 1] > z && x < (p[j] - p[i]) * (z - p[i + 1]) / (p[j + 1] - p[i + 1]) + p[i]) {
				in = !in;
			}
		}

		return in;
	}

	/** In an overlay: takes away the props, their collision and their light in a box (nothing hangs there any more). */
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

	/** Lays another floor (its cells one below {@code feet}) wherever boards lie now: stairs, hatches and hearths stay. */
	static void floor(Canvas c, int x0, int feet, int z0, int x1, int z1, Paint paint) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				BlockState state = c.get(x, feet - 1, z);

				if (state.is(OsmaraBlocks.DRIFTWOOD.block) || state.is(OsmaraBlocks.BOATWOOD.block)) {
					c.set(x, feet - 1, z, paint.at(x, feet - 1, z));
				}
			}
		}
	}

	/** Burnt wood and soot. */
	static Paint burnt(int seed) {
		return Canvas.mix(seed, Blocks.COAL_BLOCK, Blocks.BLACKSTONE, Blocks.BLACKSTONE, Blocks.CRACKED_NETHER_BRICKS, OsmaraBlocks.SHELFSTONE_DARK);
	}

	/** Shelves of a family as a flat board against a wall (a trapdoor lying in the upper half). */
	static BlockState board(Family wood, Direction out) {
		return Building.shutter(wood, out, false, true);
	}

	/** Steps one can always walk: a stair block at (x, y, z) whose high side lies to {@code high}. */
	static void step(Canvas c, Family stone, int x, int y, int z, Direction high) {
		c.set(x, y, z, stone.stairs(high));
	}

	/**
	 * A flight of stairs in a house: the first step at x, y, z (y: the feet below), going {@code rise} cells to {@code way}; {@code wide} cells to
	 * {@code way.getClockWise()}. Opens the ceiling over it; its underside slopes too.
	 */
	static void flight(Canvas c, Family stone, int x, int y, int z, Direction way, int rise, int wide) {
		Direction side = way.getClockWise();

		for (int w = 0; w < wide; w++) {
			for (int i = 0; i < rise; i++) {
				int px = x + way.getStepX() * i + side.getStepX() * w;
				int pz = z + way.getStepZ() * i + side.getStepZ() * w;
				c.set(px, y + i, pz, stone.stairs(way));

				if (i > 0) {
					c.set(px, y + i - 1, pz, stone.stairs(way.getOpposite(), true));
				}

				c.clear(px, y + i + 1, pz, px, y + i + 3, pz);
			}
		}
	}

	/**
	 * A way of planks in the air from a to b (y: the feet), {@code half} cells to each side of the line, in half steps; it hangs through by {@code sag}
	 * in the middle. Some planks are of another wood, few are gone where it is two wide or more.
	 */
	static void planks(Canvas c, double ax, double ay, double az, double bx, double by, double bz, double half, double sag) {
		double dx = bx - ax;
		double dz = bz - az;
		double length = Math.hypot(dx, dz);

		for (int x = (int) Math.floor(Math.min(ax, bx) - half - 1); x <= Math.max(ax, bx) + half + 1; x++) {
			for (int z = (int) Math.floor(Math.min(az, bz) - half - 1); z <= Math.max(az, bz) + half + 1; z++) {
				double t = ((x + 0.5 - ax) * dx + (z + 0.5 - az) * dz) / (length * length);
				double off = Math.abs((x + 0.5 - ax) * dz - (z + 0.5 - az) * dx) / length;

				if (t < -0.02 || t > 1.02 || off > half) {
					continue;
				}

				int halves = (int) Math.round((ay + (by - ay) * t - 4.0 * sag * t * (1.0 - t)) * 2.0);
				int y = Math.floorDiv(halves - 1, 2);

				if (!c.open(x, y, z)) {
					continue;
				}

				Family wood = Noise.hash(x, 8, z, 93) < 0.3F ? OsmaraBlocks.BOATWOOD : OsmaraBlocks.DRIFTWOOD;
				c.set(x, y, z, Math.floorMod(halves, 2) == 1 ? wood.slab() : wood.topSlab());
			}
		}
	}

	/** {@link Building#gable} for steep (2) and flat (0.5) pitches: emptying its loft, that one takes a part of the tiles with it; here they are laid again. */
	static int gable(Canvas c, int x0, int y, int z0, int x1, int z1, Direction.Axis ridge, Building.Roof roof) {
		int top = Building.gable(c, x0, y, z0, x1, z1, ridge, roof);
		boolean along = ridge == Direction.Axis.X;
		int o = roof.over();
		Building.roof(c, along ? x0 + 1 : x0, along ? z0 : z0 + 1, along ? x1 - 1 : x1, along ? z1 : z1 - 1, (x, z) -> along ? Math.min(z - z0, z1 - z) + o + 1 : Math.min(x - x0, x1 - x) + o + 1, y, roof);
		return top;
	}

	/** The same for {@link Building#pent}. */
	static int pent(Canvas c, int x0, int y, int z0, int x1, int z1, Direction high, Building.Roof roof) {
		int top = Building.pent(c, x0, y, z0, x1, z1, high, roof);
		int o = roof.over();
		Building.roof(c, x0 + 1, z0 + 1, x1 - 1, z1 - 1, (x, z) -> o + 1 + switch (high) {
			case EAST -> x - x0;
			case WEST -> x1 - x;
			case SOUTH -> z - z0;
			default -> z1 - z;
		}, y, roof);
		return top;
	}

	/** A room under the ground: empties its inside (both corners included), lines walls, floor and ceiling where there is earth. */
	static void vault(Canvas c, int x0, int y0, int z0, int x1, int y1, int z1, Paint wall, Paint floor, Paint ceiling) {
		for (int x = x0 - 1; x <= x1 + 1; x++) {
			for (int z = z0 - 1; z <= z1 + 1; z++) {
				for (int y = y0 - 1; y <= y1 + 1; y++) {
					boolean inside = x >= x0 && x <= x1 && z >= z0 && z <= z1 && y >= y0 && y <= y1;

					if (inside) {
						c.set(x, y, z, AIR);
					} else if (!c.open(x, y, z)) {
						c.set(x, y, z, (y < y0 ? floor : y > y1 ? ceiling : wall).at(x, y, z));
					}
				}
			}
		}
	}

	/** A wall inside a house with a doorway ({@code gap}: how far along, -1 none), without a door, and a curtain of cords in it. */
	static void partition(Canvas c, int x0, int y, int z0, int x1, int z1, int high, int gap, Paint paint, BlockState post) {
		c.fill(x0, y, z0, x1, y + high - 1, z1, paint);

		if (gap < 0) {
			return;
		}

		boolean alongX = z0 == z1;
		int gx = alongX ? x0 + gap : x0;
		int gz = alongX ? z0 : z0 + gap;
		c.clear(gx, y, gz, gx, y + 1, gz);

		if (post != null) {
			c.set(gx, y + 2, gz, Building.axis(post, alongX ? Direction.Axis.X : Direction.Axis.Z));
		}
	}

	/** The marks every house has: before its door, inside, and a zone of its rooms. */
	static void house(Canvas c, int number, double doorX, double doorY, double doorZ, float doorYaw, double inX, double inY, double inZ, float inYaw) {
		mark(c, "house" + number + ".door", doorX, doorY, doorZ, doorYaw);
		mark(c, "house" + number + ".in", inX, inY, inZ, inYaw);
	}

	/** A mark near a point where nothing stands: the nearest cell with room for somebody (things that reach into a cell make it impassable for walkers). */
	static void spot(Canvas c, String name, double x, double y, double z, float yaw) {
		int py = (int) Math.floor(y + 0.01);
		double bx = x;
		double bz = z;
		double best = Double.MAX_VALUE;

		for (int i = -4; i <= 4; i++) {
			for (int j = -4; j <= 4; j++) {
				double px = x + i * 0.4;
				double pz = z + j * 0.4;
				int cx = (int) Math.floor(px);
				int cz = (int) Math.floor(pz);
				double far = Math.hypot(i, j);

				if (far < best && free(c, cx, py, cz) && free(c, cx, py + 1, cz) && !c.open(cx, py - 1, cz)) {
					best = far;
					bx = px;
					bz = pz;
				}
			}
		}

		mark(c, name, bx, y, bz, yaw);
	}

	private static boolean free(Canvas c, int x, int y, int z) {
		return c.isAir(x, y, z) || c.get(x, y, z).is(Blocks.LIGHT);
	}

	/** A mark of the town. */
	static void mark(Canvas c, String name, double x, double y, double z, float yaw) {
		c.mark("town." + name, x, y, z, yaw);
	}
}
