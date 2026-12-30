package com.phiro.sabercraft.planet.area.trench;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the ways down into the Trench at its western rim: the salt miners' lift with three shafts side by side (winch
 * house and headframe on the rim, a station half way, the foot), and beside it their stairs and ledges.
 *
 * <p>The three lines: the cage's middle at x {@link #X}, z {@link #A}, {@link #B}, {@link #C}, turned 0 (open to the north and
 * south, so one can step or jump from one to the next); it stops with its floor at {@link #TOP}, {@link #MID}, {@link #FOOT}.
 * 5 x 5 cells are free all the way.
 */
public final class Descent {
	public static final double X = 652.0;
	public static final double A = 302.0;
	public static final double B = 308.0;
	public static final double C = 314.0;
	public static final int TOP = 47;
	public static final int MID = 35;
	public static final int FOOT = 21;
	/** How high the axles of the headframe's wheels are: over them the cages' ropes run. */
	public static final double WHEEL = 55.6;
	private static final BlockState LOG = Blocks.STRIPPED_WARPED_STEM.defaultBlockState();
	private static final BlockState DARK = Blocks.WARPED_STEM.defaultBlockState();
	private static final Canvas.Paint DECK = Canvas.mix(61, OsmaraBlocks.DRIFTWOOD);

	private Descent() {
	}

	static void build(Canvas c) {
		shafts(c);
		house(c);
		station(c);
		foot(c);
		frame(c);
		stairs(c);
		escape(c);
		rungs(c);
		Building.join(c, 629, FOOT - 2, 292, 662, 62, 324);
		c.mark("trench.lift.top", 648.5, TOP, 305, -90);
		c.mark("trench.lift.mid", 648.5, MID, 305, -90);
		c.mark("trench.lift.foot", 657.5, FOOT, 305, -90);
		c.mark("trench.lift.a", X, FOOT, A, 0);
		c.mark("trench.lift.b", X, FOOT, B, 0);
		c.mark("trench.lift.c", X, FOOT, C, 0);
		c.mark("travel.trench", 640.1, TOP, 308.5, -90);
	}

	/** A ladder all the way, behind the northern line, for when nothing runs: where the rock steps back it hangs on a post. */
	private static void rungs(Canvas c) {
		for (int y = FOOT; y < TOP; y++) {
			if (c.isAir(647, y, 297)) {
				c.set(647, y, 297, LOG);
			}
		}

		Building.ladder(c, 648, FOOT, 297, Direction.EAST, TOP - 1);
	}

	/** The strips between and beside the cages (first and last cell from north to south). */
	private static final int[][] FINGERS = {{298, 299}, {304, 305}, {310, 311}, {316, 317}};

	private static void shafts(Canvas c) {
		// The wall behind is cut straight, as miners do.
		c.clear(648, FOOT, 297, 657, 60, 318);

		for (int z = 297; z <= 318; z++) {
			for (int y = FOOT; y < 46; y++) {
				if (!c.open(647, y, z)) {
					c.set(647, y, z, Rock.stone(647, y, z));
				}
			}
		}

		for (double z : new double[] {A, B, C}) {
			for (int i = 0; i < 4; i++) {
				if (FOOT + i * 8 < TOP + 3) {
					c.prop("lift_rail", 649.4, FOOT - 1 + i * 8, z, -90, i);
				}
			}
		}
	}

	private static void deck(Canvas c, int y, int west) {
		c.fill(west, y - 1, 297, 647, y - 1, 318, DECK);

		for (int[] f : FINGERS) {
			c.fill(648, y - 1, f[0], 655, y - 1, f[1], DECK);

			for (int x = 648; x <= 654; x += 3) {
				if (y == MID && x == 651 && f[0] == 310) {
					// (Over the small deck below: one would knock one's head there, stepping out of the cage.)
					continue;
				}

				c.set(x, y - 2, f[0], Building.axis(LOG, Direction.Axis.Z));
				c.set(x, y - 2, f[1], Building.axis(LOG, Direction.Axis.Z));
			}

			Building.railing(c, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 0.0, new int[] {655, y, f[0]}, new int[] {655, y, f[1]});
		}

		// Where no cage stands one looks down a hole: a rail behind each.
		for (int z : new int[] {300, 306, 312}) {
			Building.railing(c, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 0.0, new int[] {647, y, z}, new int[] {647, y, z + 3});
		}
	}

	private static void house(Canvas c) {
		Building.Style s = Building.Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_SEA, 611);
		int roof = Building.shell(c, 630, TOP, 296, 646, 319, s, 5);
		// (Under the open roof one sees the beams.)
		c.clear(631, roof - 1, 297, 645, roof - 1, 318);
		Building.beams(c, 631, roof - 1, 297, 645, 318, Direction.Axis.X, LOG);
		Building.gable(c, 630, roof, 296, 646, 319, Direction.Axis.Z, s.gable().holes(0.05));
		deck(c, TOP, 647);

		// Open towards the shafts.
		for (int z = 298; z <= 317; z++) {
			if (z == 301 || z == 308 || z == 314) {
				c.fill(646, TOP, z, 646, TOP + 4, z, LOG);
			} else {
				c.clear(646, TOP, z, 646, TOP + 3, z);
			}
		}

		Building.door(c, Building.Door.OPEN, 630, TOP, 308, Direction.WEST, s, 7);
		Building.door(c, Building.Door.OPEN, 640, TOP, 296, Direction.NORTH, s, 8);

		for (int z : new int[] {300, 303, 312, 315}) {
			Building.window(c, Building.Window.SHUTTERED, 630, TOP + 1, z, Direction.WEST, s, z);
		}

		for (int x : new int[] {634, 642}) {
			Building.window(c, Building.Window.SHUTTERED, x, TOP + 1, 319, Direction.SOUTH, s, x);
		}

		for (double z : new double[] {A, B, C}) {
			c.prop("lift_winch", 641.5, TOP, z, 90, 0);
			Building.span(c, "span_cable", 641.9, TOP + 1.6, z, 648.9, TOP + 7.2, z, 0);
		}

		Building.lamp(c, "lamp_oil_hung", 638.5, TOP + 4.0, 305.0, 0);
		Building.lamp(c, "lamp_oil_hung", 638.5, TOP + 4.0, 312.0, 0);
		c.prop("workbench", 636.5, TOP, 318.3, 180);
		c.prop("tool_rack", 633.5, TOP, 318.4, 180);
		c.prop("map_wall", 631.6, TOP + 1.3, 309.8, -90);
		c.prop("table_plank", 633.0, TOP, 301.5, 90);
		c.prop("stool", 634.3, TOP, 301.0, 40);
		Building.lamp(c, "lantern", 633.0, TOP + 0.8, 302.2, 30);
		// (Somebody always puts one down by the winch: whoever sits there at night has a face.)
		Building.lamp(c, "lantern", 645.3, TOP, 312.3, -20);
		c.prop("stove_iron", 632.0, TOP, 298.2, -45);
		c.prop("bed_bunk", 632.2, TOP, 316.2, 0);
		c.prop("sacks", 644.4, TOP, 298.0, 200, 2);
		c.prop("crate_stack", 644.2, TOP, 317.6, 170, 1);
		c.prop("rope_coil", 638.0, TOP, 299.0, 0);
		c.prop("notices", 640.8, TOP + 1.2, 318.6, 180);

		// The track that took the salt away, on a level bed over the house.
		for (int x = 603; x <= 623; x++) {
			for (int z = 302; z <= 306; z++) {
				c.clear(x, 57, z, x, 60, z);
				c.down(x, 56, z, (px, py, pz) -> OsmaraBlocks.SEAFLOOR.state());
				c.set(x, 56, z, Noise.hash(x, 2, z, 613) < 0.55F ? OsmaraBlocks.COBBLES : OsmaraBlocks.SEAFLOOR);
			}
		}

		for (int i = 0; i < 5; i++) {
			c.prop("track_4", 621.5 - i * 4, 56.96, 304.5, 0, i == 3 ? 2 : 0);
		}

		c.prop("salt_wagon", 619.0, 57.1, 304.5, 0, 0);
		c.prop("salt_wagon", 611.5, c.ground(611.5, 307.5), 307.5, 24, 2);
		c.prop("salt_heap", 625.5, c.ground(625.5, 300.5), 300.5, 0);
		c.prop("salt_heap", 627.0, c.ground(627.0, 313.5), 313.5, 70, 1);
		Building.lamp(c, "lamp_crook", 628.2, c.ground(628.2, 306.2), 306.2, 180);
		c.prop("sign_post", 626.6, c.ground(626.6, 310.0), 310.0, 90);
	}

	/** The headframe: four masts from the foot up to over the rim, the wheels on beams between them. */
	private static void frame(Canvas c) {
		int top = 53;

		for (int z : new int[] {297, 304, 311, 318}) {
			c.fill(656, FOOT - 2, z, 656, top, z, LOG);
			c.down(656, FOOT - 3, z, (x, y, zz) -> OsmaraBlocks.QUAY_BLOCK.state());

			// Stays to the wall.
			for (int y : new int[] {28, 41}) {
				if (z == 297 || z == 318) {
					c.fill(648, y, z, 655, y, z, Building.axis(LOG, Direction.Axis.X));
				}
			}

			c.fill(647, top, z, 655, top, z, Building.axis(LOG, Direction.Axis.X));
			c.fill(647, TOP, z, 647, top, z, LOG);
		}

		for (int y : new int[] {28, 41, top}) {
			for (int z = 298; z <= 317; z++) {
				if (c.isAir(656, y, z)) {
					c.set(656, y, z, Building.axis(LOG, Direction.Axis.Z));
				}
			}
		}

		for (double z : new double[] {A, B, C}) {
			int iz = (int) z;
			c.fill(647, top, iz - 1, 655, top, iz - 1, Building.axis(LOG, Direction.Axis.X));
			c.fill(647, top, iz, 655, top, iz, Building.axis(LOG, Direction.Axis.X));
			c.prop("lift_wheel", 650.6, top + 1, z, -90, 0);
		}

		// Between the masts wind nets and what the miners hung there.
		Building.span(c, "span_cable", 656.5, 41, 297.5, 656.5, 28.8, 304.5, 0);
		Building.span(c, "span_cable", 656.5, 41, 318.5, 656.5, 28.8, 311.5, 0);
		Building.gable(c, 646, top + 5, 296, 657, 319, Direction.Axis.Z, new Building.Roof(OsmaraBlocks.ROOF_SEA, DECK, OsmaraBlocks.DRIFTWOOD, 1, 0.5, 0.12, 615));
		Building.crumbs(c, 644, top + 4, 294, 659, top + 14, 321, 12);

		for (int z : new int[] {297, 304, 311, 318}) {
			c.fill(656, top + 1, z, 656, top + 4, z, LOG);
			c.fill(647, top + 1, z, 647, top + 4, z, LOG);
		}

		Building.lamp(c, "lantern_hung", 652.5, top - 0.02, 304.9, 0);
		Building.lamp(c, "lantern_hung", 652.5, top - 0.02, 310.9, 0);
	}

	/** Half way: a deck on the natural ledge, the miners' rooms in the rock behind it. */
	private static void station(Canvas c) {
		Rock.carve(c, 628, MID - 2, 290, 649, 46, 324, (x, y, z) -> {
			double room = Math.max(Math.hypot((x - 638.5) / 7.5, (z - 308.0) / 9.0) - 1.0, 0) * 7.0 + (Math.hypot((x - 638.5) / 7.5, (z - 308.0) / 9.0) < 1.0 ? -1.0 : 0.0);
			double up = y - MID;
			double roof = 5.2 - 0.012 * (x - 640) * (x - 640) + Rock.rough(x, 40, z) * 1.2;
			double front = Math.max(641.0 - x, Math.max(297.0 - z, z - 319.0));
			return Math.max(Math.min(room, front) + Rock.rough(x, y, z) * 0.7, Math.max(-up, up - roof));
		});
		c.fill(641, MID - 1, 297, 647, MID - 1, 318, DECK);

		for (int x = 630; x <= 647; x++) {
			for (int z = 297; z <= 318; z++) {
				if (c.isAir(x, MID, z) && c.open(x, MID - 1, z)) {
					c.set(x, MID - 1, z, OsmaraBlocks.DRIFTWOOD.full());
				}
			}
		}

		deck(c, MID, 645);

		for (int z : new int[] {299, 305, 311, 317}) {
			c.fill(645, MID, z, 645, MID + 6, z, LOG);
		}

		Building.lamp(c, "lamp_cage", 645.0, MID + 2.6, 305.5, 90);
		Building.lamp(c, "lamp_cage", 645.0, MID + 2.6, 311.5, 90);
		Building.lamp(c, "lantern", 636.4, MID + 0.8, 303.4, 0);
		c.prop("table_long", 636.0, MID, 304.0, 0);
		c.prop("bench_wood", 636.0, MID, 305.3, 180);
		c.prop("bed_bunk", 633.4, MID, 309.6, -90);
		c.prop("bed_bunk", 635.0, MID, 313.6, 180);
		c.prop("cupboard", 633.9, MID, 303.2, -60);
		c.prop("barrel", 639.6, MID, 300.6, 0);
		c.prop("sacks", 641.6, MID, 316.6, 160, 1);
		c.prop("sacks", 642.9, MID, 317.2, 200, 3);
		c.prop("handcart", 643.0, MID, 300.6, 30);
		c.prop("coat_rack", 640.4, MID, 314.6, 200);
		c.mark("trench.station", 639.5, MID, 308.5, -90);
	}

	private static void foot(Canvas c) {
		// A platform of old quay blocks, a pit under every cage.
		for (int x = 648; x <= 661; x++) {
			for (int z = 295; z <= 320; z++) {
				if (x > 658 && Noise.hash(x, 0, z, 612) < (x - 658) * 0.22F) {
					continue;
				}

				if (x < 649 && !c.isAir(x, FOOT, z)) {
					continue;
				}

				c.down(x, FOOT - 1, z, (px, py, pz) -> py == FOOT - 1 ? Canvas.worn(62, 0.3F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.QUAY, OsmaraBlocks.DEEP_SILT).at(px, py, pz) : OsmaraBlocks.QUAY_BLOCK.state());
				c.set(x, FOOT - 1, z, Canvas.worn(62, 0.3F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.QUAY, OsmaraBlocks.DEEP_SILT).at(x, FOOT - 1, z));

				for (int y = FOOT; y < FOOT + 5; y++) {
					if (!c.isAir(x, y, z) && c.get(x, y, z).getBlock() != Blocks.LADDER) {
						c.air(x, y, z);
					}
				}
			}
		}

		for (double z : new double[] {A, B, C}) {
			c.fill(650, FOOT - 1, (int) z - 2, 653, FOOT - 1, (int) z + 1, OsmaraBlocks.QUAY.slab());
		}

		// Steps down to the silt.
		for (int z = 300; z <= 316; z++) {
			for (int x = 660; x <= 666; x++) {
				double feet = FOOT - (x - 659) * 0.5;
				int f = (int) Math.floor(feet);

				if (c.isAir(x, f - 1, z) || c.get(x, f - 1, z).is(Blocks.SNOW)) {
					c.down(x, f - 1, z, (px, py, pz) -> OsmaraBlocks.QUAY.full());

					if (feet - f > 0.25) {
						c.set(x, f, z, OsmaraBlocks.QUAY.slab());
					}
				}
			}
		}

		Building.lamp(c, "lamp_crook", 659.4, FOOT, 298.4, -90);
		Building.lamp(c, "lamp_crook", 659.4, FOOT, 317.6, -90);
		c.prop("salt_wagon", 660.2, FOOT, 321.8, 78, 2);
		c.prop("crate_stack", 650.0, FOOT, 320.0, 0, 2);
		c.prop("sacks", 652.4, FOOT, 319.9, 20, 1);
		c.prop("barrel_lying", 664.6, c.ground(664.6, 298.4, 26), 298.4, 40);
		c.prop("chain_pile", 657.6, FOOT, 301.0, 0);
		c.prop("winch", 657.8, FOOT, 319.6, 180);
	}

	/** The miners' own way: flights of steps on the wall, first to the station, then on under the leaning rim to the forest's floor. */
	private static void stairs(Canvas c) {
		Canvas.Paint top = Canvas.worn(63, 0.4F, OsmaraBlocks.QUAY, OsmaraBlocks.ABYSS_STONE, OsmaraBlocks.QUAY_BLOCK);
		BlockState slab = OsmaraBlocks.QUAY.slab();
		c.fill(638, TOP - 1, 293, 643, TOP - 1, 295, top);
		c.clear(638, TOP, 293, 643, TOP + 3, 295);
		Rock.ledge(c, 1.6, 4, 5.0, top, slab, 640.5, TOP, 294.5, 641.5, 41, 282.0, 646.5, 41, 281.0);
		Rock.ledge(c, 1.5, 4, 4.5, top, slab, 647.0, 41, 281.5, 647.5, MID, 294.5, 647.0, MID, 298.0);
		Rock.ledge(c, 1.6, 4, 4.0, top, slab, 648.5, MID, 298.0, 650.5, MID, 296.0, 651.0, 29, 283.5, 649.0, 27, 279.0);
		Rock.ledge(c, 1.8, 4, 3.0, top, slab, 649.0, 27, 279.0, 652.0, 24, 272.5);

		// Rope along the outer side, on iron pins.
		double[][] rope = {{642.3, TOP + 1, 293.6}, {643.2, 43.2, 286}, {643.4, 42.1, 283.4}};

		for (int i = 0; i + 1 < rope.length; i++) {
			Building.span(c, "span_rope", rope[i][0], rope[i][1], rope[i][2], rope[i + 1][0], rope[i + 1][1], rope[i + 1][2], 0);
		}

		Building.span(c, "span_rope", 649.0, 42.1, 281.0, 649.2, 36.4, 293.6, 0);
		Building.span(c, "span_rope", 652.4, 35.3, 296.0, 652.8, 30.4, 283.8, 0);
		Building.lamp(c, "lantern", 645.6, 41, 280.4, 0);
		c.prop("cairn", 648.6, 27, 277.0, 0);
		c.mark("trench.stairs", 640.5, TOP, 294.5, 180);
	}

	/** What one can leap to between the shafts when everything shakes: small decks, each higher than the last. */
	private static void escape(Canvas c) {
		// Between the first and the second line, low; between the second and the third, higher; again between the first two.
		platform(c, 650, 28, 304, 3);
		platform(c, 652, 32, 310, 3);
		platform(c, 650, 39, 304, 3);
		platform(c, 651, 43, 310, 4);
		c.mark("trench.escape.1", 657.5, FOOT, 299.5, 90);
		c.mark("trench.escape.2", 651.5, 28, 305.0, 0);
		c.mark("trench.escape.3", 653.5, 32, 311.0, 0);
		c.mark("trench.escape.4", 651.5, MID, 305.0, 180);
		c.mark("trench.escape.5", 651.5, 39, 305.0, 0);
		c.mark("trench.escape.6", 653.0, 43, 311.0, 180);
		c.mark("trench.escape.7", 653.5, TOP, 311.0, 90);
		c.mark("trench.escape.8", 634.5, TOP, 308.5, 90);
	}

	private static void platform(Canvas c, int x, int y, int z, int length) {
		c.fill(x, y - 1, z, x + length - 1, y - 1, z + 1, DECK);
		c.fill(648, y - 2, z, x + length - 1, y - 2, z, Building.axis(DARK, Direction.Axis.X));
		c.fill(648, y - 2, z + 1, x + length - 1, y - 2, z + 1, Building.axis(DARK, Direction.Axis.X));
		Building.span(c, "span_cable", x + length - 0.3, y - 0.6, z + 1.0, 655.8, y + 6.5, z + 1.0, 0);
	}
}
