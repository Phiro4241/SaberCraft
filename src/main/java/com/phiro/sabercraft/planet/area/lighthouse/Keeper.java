package com.phiro.sabercraft.planet.area.lighthouse;

import static com.phiro.sabercraft.planet.area.lighthouse.Tower.BEHIND;
import static com.phiro.sabercraft.planet.area.lighthouse.Tower.CX;
import static com.phiro.sabercraft.planet.area.lighthouse.Tower.CZ;
import static com.phiro.sabercraft.planet.area.lighthouse.Tower.LAMP;
import static com.phiro.sabercraft.planet.area.lighthouse.Tower.MX;
import static com.phiro.sabercraft.planet.area.lighthouse.Tower.MZ;
import static com.phiro.sabercraft.planet.area.lighthouse.Tower.ROOM;
import static com.phiro.sabercraft.planet.area.lighthouse.Tower.SHOP;
import static com.phiro.sabercraft.planet.area.lighthouse.Tower.WATCH;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: how one lives on the sea stack without seeing: ropes lead from the edge to the door and along
 * every wall, everything has its notch and its place. The rooms of the tower, the garden, the pen; and
 * what the light changes (overlays {@code light.lit}, {@code light.shaft.1..3}).
 */
final class Keeper {
	private static final int GROUND = 112;
	/** Where the three small mirrors stand: south-west, north-west, north-east of the lens. */
	private static final double OFF = 3.4;
	private static final double[][] MIRRORS = {{MX - OFF, MZ + OFF, -45 - 90}, {MX - OFF, MZ - OFF, -45}, {MX + OFF, MZ - OFF, 45}};

	private Keeper() {
	}

	static void build(Canvas c) {
		ground(c);
		round(c);
		workshop(c);
		watch(c);
		lamp(c);
		behind(c);
		garden(c);
		pen(c);
		shed(c);
		light(c);
		marks(c);
	}

	/** A prop on the circle round the tower's middle, looking at the middle. */
	private static void ring(Canvas c, String id, double angle, double r, double y, int variant) {
		double a = Math.toRadians(angle);
		c.prop(id, MX + Math.cos(a) * r, y, MZ + Math.sin(a) * r, (float) (90.0 + angle), variant);
	}

	// --- Outside ---------------------------------------------------------------------------------------

	/** The top of the rock: even where one walks, a path of flat stones, ropes beside it. */
	private static void ground(Canvas c) {
		// Down to the level where the way and the garden lie, up where the rock has a hole there.
		for (int x = 458; x <= 484; x++) {
			for (int z = 214; z <= 246; z++) {
				if (Tower.r(x, z) <= 8.4) {
					continue;
				}

				// (The last stairs come up at the edge: x below 460.)
				boolean way = z >= 224 && z <= (x < 460 ? 230 : 233) && x <= 465;
				boolean bed = x >= 461 && x <= 482 && z >= 234 && z <= 244 && Tower.r(x, z) > 8.4;
				boolean shed = x >= 467 && x <= 475 && z >= 213;

				if (!way && !bed && !(shed && z < 220)) {
					continue;
				}

				int top = c.top(x, z, 118);

				if (top < GROUND - 5) {
					continue;
				}

				for (int y = GROUND; y <= top; y++) {
					c.air(x, y, z);
				}

				for (int y = Math.max(top + 1, GROUND - 5); y < GROUND; y++) {
					c.set(x, y, z, y == GROUND - 1 ? OsmaraBlocks.SHELF_MOSS.state() : OsmaraBlocks.SHELFSTONE.state());
				}

				if (top >= GROUND) {
					c.set(x, GROUND - 1, z, Noise.hash(x, 1, z, 521) < 0.5 ? OsmaraBlocks.SHELF_MOSS : OsmaraBlocks.SALT_TURF);
				}
			}
		}

		// Flat stones from the edge to the door and to the garden's gate.
		Paint stones = Canvas.worn(5201, 0.35F, OsmaraBlocks.MASONRY, Blocks.END_STONE, OsmaraBlocks.COBBLES, OsmaraBlocks.SHELF_MOSS);

		for (int x = 457; x <= 462; x++) {
			for (int z = 229; z <= 231; z++) {
				if ((x >= 460 || z <= 230) && !c.open(x, GROUND - 1, z) && c.open(x, GROUND, z) && Noise.hash(x, 2, z, 522) < 0.8) {
					c.set(x, GROUND - 1, z, stones.at(x, GROUND - 1, z));
				}
			}
		}

		c.fill(460, GROUND - 1, 226, 462, GROUND - 1, 229, (x, y, z) -> Noise.hash(x, 3, z, 523) < 0.85 ? stones.at(x, y, z) : null);
		c.fill(461, GROUND - 1, 230, 464, GROUND - 1, 236, (x, y, z) -> x + z > 692 && x + z < 698 && Noise.hash(x, 3, z, 524) < 0.8 ? stones.at(x, y, z) : null);
		// The rope begins where the stairs end.
		c.prop("railing_rope_4", 462.3, GROUND, 232.6, 0, 3);
		c.prop("railing_rope_2", 461.0, GROUND, 228.2, 90, 5);
		c.prop("shell_chime", 463.5, ROOM + 1, 225.0, 0, 2);
		c.set(463, ROOM + 2, 224, OsmaraBlocks.DRIFTWOOD.fence);
		c.set(463, ROOM + 2, 225, OsmaraBlocks.DRIFTWOOD.fence);
		// The bench: a boat, turned to where the sun goes down.
		c.fill(458, GROUND - 1, 224, 459, GROUND - 1, 228, (x, y, z) -> c.open(x, y, z) ? OsmaraBlocks.SHELFSTONE.state() : null);
		c.clear(457, GROUND, 224, 460, GROUND + 3, 228);
		c.prop("boat_bench", 458.9, GROUND, 226.4, 90, 0);
		c.prop("table_side", 459.4, GROUND, 224.2, 90, 1);
		c.prop("cups", 459.4, GROUND + 0.6, 224.2, 40, 0);
		c.prop("cairn", 457.6, c.ground(457.6, 222.4, 116), 222.4, 20);
		// Rain from the roof into two barrels.
		c.prop("barrel_open", 466.6, GROUND + 1, 219.6, 0, 0);
		c.prop("barrel_open", 465.6, GROUND + 1, 220.5, 40, 5);
		c.prop("bucket", 465.0, GROUND + 1, 221.6, 0, 0);
		c.prop("exhaust", 465.8, ROOM, 219.8, 135, 1);
		c.prop("bench_stone", 470.0, GROUND + 1, 212.6, 180, 2);
	}

	/** A small garden behind a wall, out of the wind: the only green for miles. */
	private static void garden(Canvas c) {
		BlockState wall = OsmaraBlocks.MASONRY.wall.defaultBlockState();
		int x0 = 460;
		int x1 = 470;
		int z0 = 235;
		int z1 = 245;

		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				if (Tower.r(x, z) <= 8.4) {
					continue;
				}

				boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
				boolean corner = (x == x0 || x == x1) && (z == z0 || z == z1);

				if (edge && !corner) {
					if (x >= 463 && x <= 464 && z == z0) {
						continue;
					}

					// Low towards the door, high where the wind comes from.
					int high = (x == x0 || z == z1 ? 2 : 1) - (Noise.hash(x, 4, z, 525) < 0.25 ? 1 : 0);
					c.down(x, GROUND - 2, z, Canvas.mix(1, OsmaraBlocks.SHELFSTONE));
					c.set(x, GROUND - 1, z, OsmaraBlocks.SHELFSTONE);

					for (int y = GROUND; y < GROUND + high; y++) {
						c.set(x, y, z, Noise.hash(x, y, z, 526) < 0.55 ? OsmaraBlocks.MASONRY.full() : OsmaraBlocks.SHELFSTONE.state());
					}

					if (high < 2) {
						c.set(x, GROUND + high, z, Noise.hash(x, 5, z, 527) < 0.7 ? wall : Blocks.AIR.defaultBlockState());
					}
				} else if (!corner) {
					c.set(x, GROUND - 1, z, Noise.hash(x, 6, z, 528) < 0.6 ? OsmaraBlocks.SHELF_MOSS : OsmaraBlocks.SALT_TURF);
				}
			}
		}

		c.set(462, GROUND, z0, OsmaraBlocks.QUAY.full());
		c.set(465, GROUND, z0, OsmaraBlocks.QUAY.full());
		c.fill(462, GROUND + 1, z0, 465, GROUND + 1, z0, Blocks.AIR);
		// Over the gate a bar between two posts; the shells hang at its end, beside the way.
		c.fill(462, GROUND + 1, z0, 462, GROUND + 2, z0, OsmaraBlocks.DRIFTWOOD.fence);
		c.fill(465, GROUND + 1, z0, 465, GROUND + 2, z0, OsmaraBlocks.DRIFTWOOD.fence);
		c.fill(463, GROUND + 2, z0, 464, GROUND + 2, z0, OsmaraBlocks.DRIFTWOOD.fence);
		c.fill(466, GROUND + 1, z0, 466, GROUND + 1, z0, Blocks.AIR);
		c.set(466, GROUND + 2, z0, OsmaraBlocks.DRIFTWOOD.fence);
		c.prop("shell_chime", 466.5, GROUND + 1.0, z0 + 0.5, 0, 7);
		// Rows, the way between them just as wide as two feet need.
		c.prop("veg_row", 463.2, GROUND, 238.4, 90, 0);
		c.prop("veg_row", 463.2, GROUND, 240.6, 90, 10);
		c.prop("veg_row", 465.4, GROUND, 238.4, 90, 1);
		c.prop("veg_row", 465.4, GROUND, 240.6, 90, 6);
		c.prop("veg_row", 467.6, GROUND, 239.4, 90, 2);
		c.prop("veg_row", 467.6, GROUND, 241.6, 90, 3);
		c.prop("veg_row", 463.0, GROUND, 243.6, 0, 8);
		c.prop("veg_row", 465.4, GROUND, 243.6, 0, 5);
		c.prop("kelp_pot", 469.4, GROUND, 243.9, 0, 1);
		c.prop("kelp_pot", 468.6, GROUND, 244.1, 60, 2);
		c.prop("barrel_open", 461.6, GROUND, 236.6, 0, 10);
		c.prop("broom", 466.5, GROUND, 236.5, 0, 2);
		c.prop("basket", 466.6, GROUND, 237.2, 30, 1);
		c.prop("guide_rope_2", 462.0, GROUND + 0.9, 236.5, 0, 6);
		c.prop("tuft_flower", 461.6, GROUND, 241.4, 0, 1);
		c.prop("tuft_flower", 469.3, GROUND, 238.2, 0, 0);
		c.prop("shrub_dry", 461.8, GROUND, 239.2, 0, 2);
		c.prop("stool", 466.6, GROUND, 241.9, 0, 2);
	}

	/** The pen beside it: fence, trough, a low roof; empty for a while now, a bell still hangs at the gate. */
	private static void pen(Canvas c) {
		Paint straw = Canvas.mix(5301, OsmaraBlocks.HEATH, OsmaraBlocks.SALT_TURF, Blocks.PACKED_MUD, OsmaraBlocks.HEATH);
		c.fill(472, GROUND - 1, 236, 481, GROUND - 1, 242, (x, y, z) -> !c.open(x, y, z) && Tower.r(x, z) > 8.4 ? straw.at(x, y, z) : null);
		Building.fence(c, OsmaraBlocks.DRIFTWOOD, 0.08, 116, new int[] {474, 235}, new int[] {482, 235}, new int[] {482, 243}, new int[] {472, 243});
		c.set(471, GROUND, 243, OsmaraBlocks.DRIFTWOOD.fence);
		c.set(473, GROUND, 235, OsmaraBlocks.DRIFTWOOD.gate.defaultBlockState().setValue(BlockStateProperties.OPEN, true).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
		// The shelter in the corner.
		for (int[] p : new int[][] {{478, 239}, {481, 239}, {478, 242}, {481, 242}}) {
			c.set(p[0], GROUND - 1, p[1], OsmaraBlocks.SHELFSTONE);
			c.fill(p[0], GROUND, p[1], p[0], GROUND + 2, p[1], OsmaraBlocks.DRIFTWOOD.fence);
		}

		c.fill(481, GROUND, 240, 481, GROUND + 1, 241, OsmaraBlocks.DRIFTWOOD);
		c.fill(479, GROUND, 242, 480, GROUND + 1, 242, OsmaraBlocks.DRIFTWOOD);
		Building.pent(c, 478, GROUND + 3, 239, 481, 242, Direction.EAST, Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_SEA, 5302).gable().over(1).pitch(0.5).holes(0.12));
		// (The roof ends at the fence behind it.)
		c.clear(482, GROUND + 4, 238, 482, GROUND + 6, 243);
		c.prop("light_trough", 475.6, GROUND, 241.8, 180, 0);
		c.prop("tarp_heap", 479.9, GROUND, 240.9, 0, 1);
		c.prop("bucket", 476.9, GROUND, 241.9, 0, 0);
		c.prop("bones", 479.0, GROUND, 236.6, 40, 1);
		c.prop("tuft", 476.4, GROUND, 237.0, 0, 1);
		c.prop("driftwood", 480.4, GROUND, 237.6, 70, 2);
		// The hole the roots come up through, boards half over it.
		c.set(474, GROUND, 239, OsmaraBlocks.DRIFTWOOD.slab());
		c.set(473, GROUND, 240, OsmaraBlocks.DRIFTWOOD.slab());
		c.prop("vines_hung", 473.5, GROUND - 2, 239.5, 0, 2);
	}

	/** A lean-to at the tower's north side: wood from the shore, kelp drying, a boat that is being carved large. */
	private static void shed(Canvas c) {
		Style s = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_CLAY, 5401);
		int x0 = 468;
		int z0 = 214;
		int x1 = 474;
		int z1 = 217;

		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				c.set(x, GROUND - 1, z, Noise.hash(x, 7, z, 529) < 0.7 ? Blocks.PACKED_MUD.defaultBlockState() : OsmaraBlocks.SHELFSTONE.state());
				c.down(x, GROUND - 2, z, Canvas.mix(3, OsmaraBlocks.SHELFSTONE));
				c.clear(x, GROUND, z, x, GROUND + 3, z);
			}
		}

		c.fill(x1, GROUND, z0, x1, GROUND + 2, z1, s.wall());
		c.fill(x0, GROUND, z0, x1, GROUND + 2, z0, s.wall());
		c.clear(x0 + 1, GROUND + 1, z0, x0 + 2, GROUND + 1, z0);
		c.fill(x0, GROUND, z0, x0, GROUND + 2, z0, Blocks.CRIMSON_STEM);
		c.fill(x1, GROUND, z0, x1, GROUND + 2, z0, Blocks.CRIMSON_STEM);
		c.fill(x0, GROUND, z1, x0, GROUND + 2, z1, Blocks.CRIMSON_STEM);
		Building.pent(c, x0, GROUND + 3, z0, x1, z1 + 1, Direction.SOUTH, s.gable().over(1).pitch(0.5).holes(0.06));
		c.prop("workbench", 472.4, GROUND, 215.0, 0, 1);
		c.prop("driftwood", 470.2, GROUND, 216.6, 90, 0);
		c.prop("driftwood", 470.0, GROUND, 217.2, 80, 1);
		c.prop("sacks", 473.0, GROUND, 217.0, 0, 1);
		c.prop("vines_hung", 471.5, GROUND + 1.6, 216.5, 0, 1);
		c.prop("vines_hung", 469.5, GROUND + 1.6, 215.5, 0, 4);
		c.prop("shelf_tools", 473.5, GROUND + 1, 215.5, 90, 2);
	}

	// --- Rooms -------------------------------------------------------------------------------------------

	private static void round(Canvas c) {
		double y = ROOM;
		c.prop("light_compass", MX, y, MZ, 0, 0);
		// The kitchen along the south wall: water, board, fire, each a step from the next.
		c.prop("sink", 470.5, y, 232.5, 180, 0);
		c.prop("counter_2", 472.0, y, 232.5, 180, 1);
		Building.lamp(c, "stove_iron", 474.1, y, 232.3, 180, 0);
		c.prop("shelf_crockery", 475.8, y + 1.2, 231.1, 135, 2);
		c.prop("pots_hung", 470.6, y + 1.9, 232.5, 180, 1);
		c.prop("basket", 475.6, y, 230.6, 0, 1);
		c.prop("cupboard", 477.0, y, 229.0, 90, 3);
		// The table under the south-west window: two chairs, tea.
		c.prop("table_round", 469.0, y, 229.3, 0, 0);
		c.prop("chair_wood", 469.8, y, 228.3, 45, 1);
		c.prop("chair_wood", 468.2, y, 230.4, -135, 4);
		c.prop("tea_board", 469.0, y + 0.76, 229.3, 40, 0);
		c.prop("toy_boat", 469.3, y + 0.76, 229.05, 70, 3);
		Building.lamp(c, "lamp_wall", 466.5, y + 1.4, 228.4, -90, 1);
		c.prop("coat_rack", 466.55, y, 224.3, -90, 6);
		// Her bed under the stairs, a chest, the lute.
		c.prop("bed_wood", 477.2, y, 225.2, 0, 5);
		c.prop("chest", 475.4, y, 223.4, 0, 2);
		c.prop("shelf_shells", 478.5, y + 1.6, 227.4, 90, 1);
		c.prop("lute", 477.8, y, 227.3, 120, 0);
		c.prop("guide_rope_2", 478.5, y + 1.1, 226.4, 90, 5);
		c.prop("guide_rope_2", 472.0, y + 1.75, 232.5, 180, 2);
		c.prop("guide_rope_2", 466.5, y + 1.0, 228.0, -90, 3);
		// A warm corner by the stove; a loom of nets; things that hang where a hand looks for them.
		c.prop("rug_round", 475.6, y, 226.4, 0, 2);
		c.prop("chair_arm", 473.6, y, 229.7, 200, 2);
		c.prop("net_table", 469.0, y, 225.6, 90, 0);
		c.prop("shelf_jars", 473.9, y + 1.75, 232.4, 180, 1);
		c.prop("buoys_hung", 466.5, y + 1.6, 225.4, -90, 1);
		c.prop("cushions", 472.4, y, 223.6, 0, 1);
		// Under the first steps: wood, wool, a broom.
		c.prop("basket", 469.6, y, 222.6, 0, 2);
		c.prop("stool", 470.6, y, 223.2, 0, 1);
		c.prop("broom", 467.4, y, 223.4, -60, 0);
		c.prop("vines_hung", 470.5, y + 3, 227.5, 0, 3);
		c.prop("vines_hung", 474.5, y + 3, 229.5, 0, 7);
	}

	private static void workshop(Canvas c) {
		double y = SHOP;
		ring(c, "workbench", 46, 5.0, y, 2);
		ring(c, "tool_rack", 46, 5.2, y + 1.5, 9);
		// (Not in the way of whoever comes up the stairs.)
		ring(c, "stool", 74, 3.7, y, 2);
		ring(c, "crate_open", 62, 4.9, y, 5);
		ring(c, "driftwood", 88, 4.7, y, 1);
		ring(c, "net_heap", 8, 4.9, y, 1);
		// Under the stair: kegs, oil for a lamp that has not burned.
		ring(c, "barrel", 212, 4.9, y, 0);
		ring(c, "barrel_lying", 236, 4.9, y, 1);
		ring(c, "canisters", 196, 4.6, y, 1);
		ring(c, "crate_stack", 262, 4.9, y, 1);
		ring(c, "shelf_jars", 226, 5.2, y + 1.3, 3);
		c.prop("toy_boat", 475.9, y + 0.9, 229.9, 20, 1);
		c.prop("guide_rope_2", 478.5, y + 1.1, 225.6, 90, 2);
		c.prop("vines_hung", 474.5, y + 3, 223.5, 0, 5);
		c.prop("lantern_hung_off", 470.5, y + 3, 229.5, 0, 0);
	}

	private static void watch(Canvas c) {
		double y = WATCH;
		c.prop("light_clockwork", 476.35, y, 222.9, 48, 0);
		c.prop("desk_papers", 474.3, y, 229.3, 180, 1);
		c.prop("chair_wood", 474.2, y, 228.4, 0, 2);
		c.prop("lamp_table_off", 474.9, y + 0.78, 229.4, 0, 1);
		c.prop("map_wall", 470.4, y + 1.2, 231.5, 180, 0);
		c.prop("bookcase", 477.4, y, 228.8, 90, 2);
		c.prop("books_stack", 476.3, y, 229.6, 30, 1);
		c.prop("oq_telescope", 467.8, y, 227.6, 90, 0);
		c.prop("guide_rope_2", 470.4, y + 1.0, 231.45, 180, 1);
		c.prop("clock_wall", 471.7, y + 2.6, 221.5, 0, 1);
		c.prop("vines_hung", 469.5, y + 4, 224.5, 0, 2);
	}

	private static void lamp(Canvas c) {
		c.prop("light_lens", MX, LAMP, MZ, 90, 0);
		c.prop("light_reflector", MX + 3.75, LAMP, MZ, 90, 0);

		for (int i = 0; i < 3; i++) {
			// (They stand turned away: whoever tunes them has work.)
			c.prop("light_mirror", MIRRORS[i][0], LAMP, MIRRORS[i][1], (float) MIRRORS[i][2] + new int[] {58, -70, 95}[i], i * 2);
		}

		c.prop("guide_rope_2", 471.0, LAMP + 0.1, 221.5, 0, 1);
		c.prop("ladder_leaning", 477.0, LAMP, 223.7, -30, 1);
		c.prop("bucket", 469.0, LAMP, 226.6, 0, 2);
		c.prop("stool", 474.2, LAMP, 222.0, 0, 0);
		// Outside on the gallery: a bench, a horn that calls no more, a wind sock's rest, gulls.
		c.prop("fog_horn", 464.4, LAMP, 224.0, 70, 1);
		c.prop("bench_wood", 472.4, LAMP, 218.8, 180, 2);
		c.prop("nest", 479.2, LAMP, 221.2, 0, 1);
		c.set(466, LAMP + 4, 229, OsmaraBlocks.DRIFTWOOD.fence);
		c.prop("shell_chime", 466.5, LAMP + 3, 229.5, 0, 1);
		c.prop("guide_rope_2", 466.5, LAMP + 1.0, 228.6, 60, 6);
	}

	/** The room nobody is told of: a bed that was made for somebody and never slept in, and boats, one for each. */
	private static void behind(Canvas c) {
		double y = BEHIND;
		double cx = MX + 10.0;
		c.prop("bed_wood", cx + 0.9, y, MZ - 1.0, 90, 2);
		c.prop("boat_shelf", cx - 0.2, y + 0.95, MZ - 2.0, 0, 10);
		c.prop("boat_shelf", cx - 0.6, y + 0.95, MZ + 2.0, 180, 10 + 16);
		c.prop("boat_shelf", cx + 2.0, y + 1.35, MZ + 0.4, 90, 9 + 32);
		c.prop("table_side", cx - 1.6, y, MZ - 1.5, 0, 2);
		c.prop("candles_off", cx - 1.6, y + 0.6, MZ - 1.5, 0, 1);
		c.prop("rug_round", cx, y, MZ + 0.3, 0, 1);
		c.prop("chair_arm", cx - 0.4, y, MZ + 1.55, 180, 1);
		c.prop("ladder_wood_2", CX + 5.5, BEHIND, CZ + 0.5, -90, 9);
		c.prop("ladder_wood_2", CX + 5.5, BEHIND + 2, CZ + 0.5, -90, 11);
	}

	// --- Light -------------------------------------------------------------------------------------------

	private static void glow(Canvas c, int x, int y, int z, int level) {
		if (c.isAir(x, y, z)) {
			c.set(x, y, z, Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, level));
		}
	}

	/** Takes a prop of the base away inside an overlay: its cell holds no props any more. */
	private static void hide(Canvas c, double x, double y, double z) {
		BlockPos p = BlockPos.containing(x, y, z);

		if (OsmaraBlocks.anchor(c.get(p.getX(), p.getY(), p.getZ()))) {
			c.set(p.getX(), p.getY(), p.getZ(), Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 9));
		}
	}

	private static void light(Canvas c) {
		double ray = LAMP + 1.12;
		c.overlay("light.shaft.1", () -> {
			tuned(c, 0);
			c.prop("light_beam", MX + OFF + 9.0, ray, MZ + OFF, 90, 7);
			c.prop("light_beam", MX + OFF + 1.0, ray, MZ + OFF, 90, 7);
			c.prop("light_beam", MX - OFF, ray, MZ + OFF, 180, 6);
			glow(c, CX, LAMP + 2, CZ + 3, 11);
			glow(c, CX - 4, LAMP + 2, CZ, 9);
		});
		c.overlay("light.shaft.2", () -> {
			tuned(c, 1);
			c.prop("light_beam", MX - OFF, ray, MZ - OFF, -90, 6);
			glow(c, CX, LAMP + 2, CZ - 3, 12);
		});
		c.overlay("light.shaft.3", () -> {
			tuned(c, 2);
			c.prop("light_beam", MX + OFF, ray, MZ - OFF, 45, 3);
			c.prop("light_fall", MX, LAMP - 2.0, MZ, 0, 7);
			c.prop("light_fall", MX, LAMP - 10.0, MZ, 0, 7);
			c.prop("light_fall", MX, ROOM + 1.0, MZ, 0, 1);
			c.prop("light_pool", MX, ROOM + 0.03, MZ, 0, 0);

			for (int y = ROOM + 1; y < LAMP; y += 4) {
				glow(c, CX, y, CZ, 14);
			}
		});
		c.overlay("light.lit", () -> {
			c.prop("light_lens_glow", MX, LAMP, MZ, 90, 0);

			for (int i = 0; i < 5; i++) {
				double x = MX - 4.6 - i * 8.0;
				c.prop("light_beam_wide", x, LAMP + 1.53, MZ, 90, i);
			}

			for (int[] p : new int[][] {{-2, 0}, {2, 0}, {0, -2}, {0, 2}, {-7, 0}, {-5, -5}, {-5, 5}, {0, 7}, {0, -7}}) {
				glow(c, CX + p[0], LAMP + 2, CZ + p[1], 15);
			}
		});
	}

	/** One of the mirrors, polished and turned as it should be. */
	private static void tuned(Canvas c, int i) {
		hide(c, MIRRORS[i][0], LAMP, MIRRORS[i][1]);
		c.prop("light_mirror", MIRRORS[i][0], LAMP, MIRRORS[i][1], (float) MIRRORS[i][2], i * 2 + 1);
		// (Where the first one hung there is a light now, and one would walk into the foot of the mirror: solid again, the light above it.)
		BlockPos foot = BlockPos.containing(MIRRORS[i][0], LAMP, MIRRORS[i][1]);
		c.set(foot.getX(), foot.getY(), foot.getZ(), Blocks.BARRIER);
		glow(c, foot.getX(), foot.getY() + 2, foot.getZ(), 9);
	}

	private static void marks(Canvas c) {
		c.mark("light.top", 459.5, GROUND, 230.5, -100);
		c.mark("light.door", 463.5, GROUND, 226.5, -90);
		c.mark("light.room", 470.5, ROOM, 227.5, -90);
		c.mark("light.table.seat", 469.8, ROOM, 228.3, 45);
		c.mark("light.table.seat2", 468.2, ROOM, 230.4, -135);
		c.mark("light.table", 470.5, ROOM, 230.0, 70);
		c.mark("light.stove", 473.9, ROOM, 231.0, 0);
		c.mark("light.bed", 477.2, ROOM + 0.55, 225.2, 0);
		c.mark("light.stairs", 469.5, ROOM, 224.5, 180);
		c.mark("light.shop", 474.5, SHOP, 228.5, -45);
		c.mark("light.watch", 475.0, WATCH, 226.5, 135);
		c.mark("light.lens", 469.8, LAMP, 226.5, -90);
		c.mark("light.mirror.1", MX - 2.35, LAMP, MZ + 2.35, 45);
		c.mark("light.mirror.2", MX - 2.35, LAMP, MZ - 2.35, 135);
		c.mark("light.mirror.3", MX + 2.35, LAMP, MZ - 2.35, -135);
		c.mark("light.gallery", 465.5, LAMP, 229.5, 78);
		c.mark("light.gallery.north", 472.5, LAMP, 219.6, 180);
		c.mark("light.behind", MX + 8.4, BEHIND, MZ + 0.1, -90);
		c.mark("light.boat", 459.8, GROUND, 226.4, 90);
		c.mark("light.boat.seat", 458.9, GROUND, 226.9, 90);
		c.mark("light.boat.seat2", 458.9, GROUND, 225.9, 90);
		c.mark("light.garden", 464.3, GROUND, 237.2, 0);
		c.mark("light.pen", 475.5, GROUND, 238.5, -90);
		c.mark("view.2", 459.5, GROUND, 229.0, 100);
		c.mark("travel.lighthouse.top", 462.5, GROUND, 229.5, 90);
	}
}
