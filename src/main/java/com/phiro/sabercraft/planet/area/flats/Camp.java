package com.phiro.sabercraft.planet.area.flats;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Door;
import com.phiro.sabercraft.planet.Building.Street;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: where the salt farmers live while the weather holds: three huts on runners (they are pulled further when a pan is empty), a shed, a well under a
 * wind pump, the pans with their heaps, and the trail of signs that leads here from the north.
 */
final class Camp {
	/** Feet on the plain. */
	private static final int Y = Plain.TOP + 1;

	private Camp() {
	}

	static void build(Canvas c) {
		pans(c);
		Building.street(c, Street.PLANKS, 2.2, 31, new double[] {330, 501}, new double[] {338, 503}, new double[] {344, 506});
		Building.street(c, Street.PLANKS, 1.8, 32, new double[] {338.5, 499}, new double[] {337, 505}, new double[] {328, 509}, new double[] {320, 508});
		cookhouse(c);
		bunkhouse(c);
		lookout(c);
		shed(c);
		square(c);
		water(c);
		trail(c);
		Building.join(c, 300, Y - 2, 480, 358, Y + 16, 524);
	}

	// --- The pans ----------------------------------------------------------------------------------------------

	/** Eight shallow basins behind low dykes, each a day further than the next: brine, rose brine, crust, heaps. */
	private static void pans(Canvas c) {
		int[] xs = {301, 307, 313, 319};
		int[] zs = {491, 499, 507, 515};

		for (int x = 301; x <= 319; x++) {
			for (int z = 491; z <= 515; z++) {
				boolean dyke = x == xs[0] || x == xs[1] || x == xs[2] || x == xs[3] || z == zs[0] || z == zs[1] || z == zs[2] || z == zs[3];
				c.clear(x, Y, z, x, Y + 2, z);

				if (dyke) {
					boolean planked = Noise.hash(x, 1, z, 371) < 0.3F;
					c.set(x, Y - 1, z, planked ? OsmaraBlocks.DRIFTWOOD.full() : Plain.DIRTY);
					c.set(x, Y, z, planked ? OsmaraBlocks.DRIFTWOOD.slab() : OsmaraBlocks.layer(3 + (int) (Noise.hash(x, 2, z, 371) * 2)));
					continue;
				}

				int i = x < xs[1] ? 0 : x < xs[2] ? 1 : 2;
				int j = z < zs[1] ? 0 : z < zs[2] ? 1 : 2;
				int state = STATES[i + j * 3];
				float h = Noise.hash(x, 3, z, 371);

				switch (state) {
					case 0 -> {
						c.set(x, Y - 1, z, Plain.WATER);
						c.set(x, Y - 2, z, Plain.SALT);
					}
					case 1 -> {
						c.set(x, Y - 1, z, Plain.WATER);
						c.set(x, Y - 2, z, h < 0.7F ? Plain.ROSE : Plain.OCHRE);
					}
					case 2 -> {
						c.set(x, Y - 1, z, h < 0.42F ? Plain.WATER : h < 0.6F ? Plain.ROSE : Plain.SALT);
						c.set(x, Y - 2, z, Plain.ROSE);
					}
					default -> c.set(x, Y - 1, z, h < 0.12F ? Plain.CRACKED : Plain.SALT);
				}
			}
		}

		// The heaps stand in rows.
		int n = 0;

		for (int j = 0; j < 3; j++) {
			for (int i = 0; i < 3; i++) {
				if (STATES[i + j * 3] != 3) {
					continue;
				}

				for (int a = 0; a < 2; a++) {
					for (int b = 0; b < 3; b++) {
						if (Noise.hash(i * 7 + a, j, b, 372) < 0.16F) {
							continue;
						}

						c.prop("flats_heap", xs[i] + 2.2 + a * 2.6, Y, zs[j] + 2.0 + b * 2.4, n * 47, n % 7 == 3 ? 4 : n % 7 == 5 ? 5 : n % 3 + 6 * n);
						n++;
					}
				}
			}
		}

		c.prop("flats_sluice", 307.5, Y - 0.1, 495.5, 90, 0);
		c.prop("flats_sluice", 313.5, Y - 0.1, 503.5, 90, 1);
		c.prop("flats_sluice", 310.5, Y - 0.1, 499.5, 0, 1);
		c.prop("flats_sluice", 304.5, Y - 0.1, 507.5, 0, 3);
		c.prop("flats_sluice", 316.5, Y - 0.1, 507.5, 0, 2);
		c.prop("flats_sluice", 307.5, Y - 0.1, 511.5, 90, 1);
		c.prop("flats_sledge", 320.9, Y, 511.6, 12, 1);
		c.prop("flats_oar", 301.4, Y + 0.4, 499.5, 0, 0);
		c.prop("flats_oar", 313.4, Y + 0.4, 491.5, 90, 3);
		c.prop("flats_oar", 319.4, Y + 0.4, 499.5, 45, 1);
		c.prop("bucket", 319.4, Y + 0.4, 504.5, 0, 0);
		c.mark("flats.pan.1", 312.5, Y, 504.5 + 6, 90);
		c.mark("flats.pan.2", 319.5, c.ground(319.5, 494.5, Y + 2), 494.5, 90);
	}

	/** By the pans, west to east, north to south: 0 brine, 1 rose brine, 2 crusting, 3 raked. */
	private static final int[] STATES = {0, 1, 2, 1, 2, 3, 0, 3, 3};

	// --- Houses ------------------------------------------------------------------------------------------------

	/** Two beams under a hut, their ends bent up, a ring to pull it by. */
	private static void runners(Canvas c, int x0, int z0, int x1, int z1, Direction.Axis along) {
		for (int i = 0; i < 2; i++) {
			boolean x = along == Direction.Axis.X;
			int a0 = (x ? x0 : z0) - 2;
			int a1 = (x ? x1 : z1) + 2;
			int s = i == 0 ? (x ? z0 : x0) + 1 : (x ? z1 : x1) - 1;

			for (int a = a0; a <= a1; a++) {
				BlockState log = Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), along);

				if (a == a0 || a == a1) {
					Direction back = x ? a == a0 ? Direction.EAST : Direction.WEST : a == a0 ? Direction.SOUTH : Direction.NORTH;
					c.set(x ? a : s, Y, x ? s : a, OsmaraBlocks.DRIFTWOOD.stairs(back.getOpposite()));
				} else {
					c.set(x ? a : s, Y, x ? s : a, log);
				}
			}
		}
	}

	/** The cookhouse: everybody's room, a boat's hull for a roof, the door to the square. */
	private static void cookhouse(Canvas c) {
		Style s = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_SEA, 311);
		int x0 = 321;
		int z0 = 496;
		int x1 = 329;
		int z1 = 502;
		int y = Y + 1;
		runners(c, x0, z0, x1, z1, Direction.Axis.X);
		int top = Building.shell(c, x0, y, z0, x1, z1, s, 3);
		c.fill(x0, Y, z0, x1, Y, z0, s.wood().slab());
		// A boat upside down: two painted strakes at the wale, bare planks up to the keel.
		Canvas.Paint paint = Canvas.mix(312, OsmaraBlocks.BOATWOOD);
		Canvas.Paint planks = Canvas.mix(313, OsmaraBlocks.DRIFTWOOD);
		Building.hullRoof(c, x0, top, z0, x1, z1, Direction.Axis.X, 4, 2, (x, yy, z) -> (yy == top || yy == top + 2 ? paint : planks).at(x, yy, z), OsmaraBlocks.BOATWOOD, OsmaraBlocks.DRIFTWOOD.full());
		Building.door(c, Door.HOOD, x1, y, 500, Direction.EAST, s, 1);
		Building.window(c, Window.WIDE, 325, y + 1, z1, Direction.SOUTH, s, 2);
		Building.window(c, Window.SHUTTERED, 324, y + 1, z0, Direction.NORTH, s, 3);
		Building.window(c, Window.ROUND, x0, y + 1, 499, Direction.WEST, s, 4);
		Building.steps(c, x1 + 1, y, 500, Direction.EAST, 2, OsmaraBlocks.DRIFTWOOD, null);
		Building.chimney(c, 323, top + 1, 497, 4, s, 5);
		Building.lamp(c, "stove_iron", 323.5, y, 497.6, 0, 1);
		c.prop("counter_2", 326.0, y, 497.5, 0, 1);
		c.prop("sink", 327.99, y, 497.5, 0, 0);
		c.prop("pots_hung", 326.0, y + 1.2, 497.5, 0, 3);
		c.prop("table_long", 325.4, y, 500.2, 0, 1);
		c.prop("bench_wood", 325.4, y, 501.2, 0, 0);
		c.prop("chair_wood", 324.7, y, 499.2, 0, 1);
		c.prop("chair_wood", 326.4, y, 499.2, 14, 0);
		c.prop("meal", 324.8, y + 0.77, 500.3, 0, 3);
		c.prop("cups", 325.6, y + 0.77, 500.1, 0, 1);
		c.prop("bread", 326.3, y + 0.77, 500.3, 40, 0);
		Building.lamp(c, "lamp_oil_hung", 325.4, y + 2, 500.2, 0, 1);
		c.prop("shelf_jars", 322.5, y + 1.0, 500.8, -90, 4);
		c.prop("coat_rack", 328.0, y, 501.5, 180, 2);
		c.prop("poster", 328.5, y + 1.0, 498.5, 90, 5);
		c.prop("accordion", 322.7, y, 501.4, 160, 2);
		c.prop("rug_round", 327.6, y, 499.8, 0, 0);
		c.mark("flats.cook", 324.5, y, 498.5, 180);
		c.mark("flats.table.seat", 325.4, y, 501.2, 180);
		c.zone("in.flats.cook", x0, y - 0.5, z0, x1 + 1, top + 4, z1 + 1, true);
		Building.lamp(c, "lamp_wall", 330.5, y + 1.6, 498.5, -90, 0);
		c.prop("barrel_open", 330.7, Y, 497.2, 0, 0);
		c.prop("airer", 326.0, Y, 504.0, 8, 3);
		c.prop("tool_rack", 323.0, y + 1.0, 503.5, 0, 6);
		c.prop("gas_bottles", 322.6, Y, 495.2, 180, 0);
	}

	/** The bunkhouse: plates from the wreck, portholes and all, six beds. */
	private static void bunkhouse(Canvas c) {
		Style s = Style.hull(OsmaraBlocks.HULL_WHITE, 321);
		int x0 = 334;
		int z0 = 490;
		int x1 = 343;
		int z1 = 496;
		int y = Y + 1;
		runners(c, x0, z0, x1, z1, Direction.Axis.X);
		int top = Building.shell(c, x0, y, z0, x1, z1, s, 3);
		Building.gable(c, x0, top, z0, x1, z1, Direction.Axis.X, s.gable().over(1).pitch(0.5));
		Building.door(c, Door.PLAIN, 338, y, z1, Direction.SOUTH, s, 2);
		Building.steps(c, 338, y, z1 + 1, Direction.SOUTH, 2, OsmaraBlocks.STEEL, null);
		Building.window(c, Window.PORTHOLE, 335, y + 1, z1, Direction.SOUTH, s, 1);
		Building.window(c, Window.PORTHOLE, 341, y + 1, z1, Direction.SOUTH, s, 2);
		Building.window(c, Window.PORTHOLE, 336, y + 1, z0, Direction.NORTH, s, 3);
		Building.window(c, Window.PORTHOLE, 340, y + 1, z0, Direction.NORTH, s, 4);
		Building.window(c, Window.PORTHOLE, x1, y + 1, 493, Direction.EAST, s, 5);
		c.prop("bed_bunk", 335.6, y, 492.1, 0, 1);
		c.prop("bed_bunk", 338.5, y, 492.1, 0, 2);
		c.prop("bed_bunk", 341.6, y, 492.1, 0, 5);
		c.prop("table_low", 340.6, y, 494.8, 0, 2);
		c.prop("toy_boat", 340.4, y + 0.42, 494.7, 30, 2);
		Building.lamp(c, "candles", 340.9, y + 0.42, 494.9, 0, 1);
		c.prop("chest", 336.8, y, 495.4, 180, 2);
		Building.lamp(c, "stove_small", 335.6, y, 494.6, -90, 0);
		c.prop("photos", 340.0, y + 1.2, 491.5, 0, 4);
		c.prop("drawings", 337.0, y + 0.9, 491.5, 0, 5);
		c.prop("rug_long", 338.7, y, 494.2, 0, 1);
		c.prop("lute", 342.5, y, 495.3, 200, 1);
		Building.lamp(c, "lantern_hung", 338.5, y + 2, 494.0, 0, 1);
		c.mark("flats.bed", 338.5, y + 0.42, 492.1, 0);
		c.mark("flats.bunk", 339.5, y, 494.5, 180);
		c.zone("in.flats.bunk", x0, y - 0.5, z0, x1 + 1, top + 3, z1 + 1, true);
		Building.lamp(c, "lamp_cage", 339.8, y + 1.5, z1 + 1.5, 0, 1);
		Building.weather(c, x0, y, z0, x1, top, z1, 0.4, 322);
		Building.span(c, "span_laundry", 332.6, Y + 3.4, 497.0, 330.6, Y + 3.6, 502.6, 3);
		c.prop("bench_wood", 335.4, Y, 498.6, 0, 2);
		c.prop("wash_tub", 341.9, Y, 498.5, 15, 0);
	}

	/** A ship's wheelhouse on legs: who sits there looks after the weather and the weights. */
	private static void lookout(Canvas c) {
		int x0 = 345;
		int z0 = 507;
		int x1 = 349;
		int z1 = 511;
		int y = Y + 4;
		Style s = Style.hull(OsmaraBlocks.HULL_RED, 331);
		int top = Building.shell(c, x0, y, z0, x1, z1, s, 3);
		c.clear(x0, Y, z0, x1, y - 2, z1);
		Building.stilts(c, x0, y - 2, z0, x1, z1, 4, OsmaraBlocks.DRIFTWOOD, Blocks.STRIPPED_WARPED_STEM.defaultBlockState());
		Building.terrace(c, x0, top, z0, x1, z1, Canvas.worn(332, 0.2F, OsmaraBlocks.DECK_PLATE, OsmaraBlocks.GRATING), OsmaraBlocks.STEEL, 0);
		Building.window(c, Window.WIDE, 347, y + 1, z1, Direction.SOUTH, s, 1);
		Building.window(c, Window.WIDE, x1, y + 1, 509, Direction.EAST, s, 2);
		Building.window(c, Window.WIDE, 347, y + 1, z0, Direction.NORTH, s, 3);
		Building.door(c, Door.PLAIN, x0, y, 509, Direction.WEST, s, 3);
		// A landing before the door and a stair down.
		c.fill(x0 - 2, y - 1, 508, x0 - 1, y - 1, 510, OsmaraBlocks.DRIFTWOOD.full());
		Building.stairs(c, OsmaraBlocks.DRIFTWOOD, null, null, 1, new int[] {x0 - 2, Y, 503}, new int[] {x0 - 2, y, 508});
		Building.railing(c, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 0.0, new int[] {x0 - 2, y, 510}, new int[] {x0 - 1, y, 510});
		c.set(x0 - 2, Y, 510, OsmaraBlocks.DRIFTWOOD.fence);
		c.set(x0 - 2, Y + 1, 510, OsmaraBlocks.DRIFTWOOD.fence);
		c.set(x0 - 2, Y + 2, 510, OsmaraBlocks.DRIFTWOOD.fence);
		c.prop("desk_papers", 347.4, y, 508.45, 0, 1);
		c.prop("chair_wood", 347.4, y, 509.4, 180, 2);
		c.prop("map_wall", 348.5, y + 0.9, 510.4, 90, 1);
		c.prop("bed_iron", 346.5, y, 510.0, 90, 3);
		c.prop("radio", 348.4, y, 508.4, 45, 1);
		Building.lamp(c, "lantern_hung", 347.5, y + 2, 509.5, 0, 0);
		c.mark("flats.weigher", 346.5, y, 508.5, -60);
		c.zone("in.flats.lookout", x0, y - 0.5, z0, x1 + 1, top, z1 + 1, true);
		c.prop("wind_sock", 349.4, top, 507.4, 0, 1);
		c.prop("antenna", 345.6, top, 511.4, 0, 1);
		// Under it: the scales.
		c.prop("scale_tripod", 347.5, Y, 509.5, 0, 3);
		c.prop("flats_sledge", 350.6, Y, 512.6, 130, 0);
		c.prop("sacks", 345.8, Y, 511.6, 0, 2);
		Building.lamp(c, "lantern", 346.2, Y, 507.4, 0, 1);
	}

	/** The shed: a roof on posts, open to the pans; what is dry waits here for the carrier. */
	private static void shed(Canvas c) {
		int x0 = 322;
		int z0 = 511;
		int x1 = 332;
		int z1 = 517;

		for (int x = x0; x <= x1; x += 5) {
			for (int z = z0; z <= z1; z += 6) {
				for (int y = Y; y < Y + 4; y++) {
					c.set(x, y, z, Blocks.STRIPPED_WARPED_STEM);
				}
			}
		}

		Building.beams(c, x0, Y + 4, z0, x1, z1, Direction.Axis.X, Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), Direction.Axis.X));
		Style s = Style.boards(OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.ROOF_SEA, 341);
		Building.gable(c, x0, Y + 5, z0, x1, z1, Direction.Axis.X, s.gable().over(1).pitch(0.5).holes(0.12));
		Building.crumbs(c, x0 - 2, Y + 4, z0 - 2, x1 + 2, Y + 12, z1 + 2, 6);
		// A wall of boards against the wind, half of them gone.
		for (int x = x0; x <= x1; x++) {
			for (int y = Y; y < Y + 4; y++) {
				if (Noise.hash(x, 0, 5, 373) < 0.72F && c.open(x, y, z1)) {
					c.set(x, y, z1, OsmaraBlocks.DRIFTWOOD.full());
				}
			}
		}

		c.fill(x0 + 1, Y - 1, z0 + 1, x1 - 1, Y - 1, z1 - 1, Canvas.mix(342, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.DRIFTWOOD, OsmaraBlocks.BOATWOOD));
		Plain.mass(c, x0 + 1, Y, z0 + 2, x0 + 6, Y + 4, z1 - 1, (x, y, z) -> Plain.SALT, (x, y, z) -> Math.hypot((x - 325.2) * 0.75, (z - 515.6) * 0.95) - 2.6 + (y - Y) * 1.05);
		c.prop("salt_heap", 324.6, Y, 512.8, 40, 0);
		c.prop("sacks", 330.4, Y, 516.2, 0, 0);
		c.prop("sacks", 330.7, Y + 0.6, 516.3, 5, 1);
		c.prop("sacks", 328.6, Y, 516.2, 0, 1);
		c.prop("sack_open", 328.6, Y, 514.9, 0, 1);
		c.prop("handcart", 330.4, Y, 513.6, 65, 1);
		c.prop("crate_stack", 331.4, Y, 511.0, 90, 1);
		c.prop("broom", 326.6, Y, 516.6, 180, 2);
		c.prop("broom", 327.3, Y, 516.6, 180, 3);
		Building.lamp(c, "lantern_hung", 327.5, Y + 3, 515.5, 0, 0);
		c.mark("flats.shed", 328.5, Y, 513.5, 60);
	}

	/** Between the huts: the fire, seats, whatever stands about. */
	private static void square(Canvas c) {
		Building.lamp(c, "campfire", 333.0, Y, 505.2, 20, 0);
		c.prop("driftwood_big", 333.2, Y, 507.6, 8, 0);
		c.prop("bench_wood", 330.4, Y, 505.2, 90, 1);
		c.prop("stool", 335.4, Y, 504.0, 0, 2);
		c.prop("kettle", 333.9, Y, 504.4, 0, 2);
		c.mark("flats.fire.seat", 330.4, Y, 505.2, -90);
		c.mark("flats.fire", 335.5, Y, 506.5, 60);
		c.prop("fish_rack", 340.4, Y, 509.4, 80, 1);
		c.prop("boat_row_upturned", 339.4, Y, 515.0, 60, 1);
		c.prop("net_poles", 334.6, Y, 512.4, 90, 0);
		c.prop("crab_pots", 337.4, Y, 511.6, 30, 0);
		c.prop("flats_figure", 341.6, Y, 512.6, 150, 5);
		c.prop("flats_figure", 342.8, Y, 513.6, 170, 0);
		Building.lamp(c, "lamp_crook", 339.6, Y, 506.4, 120, 1);
		Building.lamp(c, "lamp_crook", 320.6, Y, 505.8, -90, 2);
		Building.lights(c, 330.4, Y + 4.4, 500.5, 344.0, Y + 5.6, 507.0, 1, 10);
		c.mark("flats.idle.1", 337.5, Y, 508.5, 120);
		c.mark("flats.idle.2", 340.5, Y, 503.5, 40);
	}

	/** The well, the pump, a trough for beasts. */
	private static void water(Canvas c) {
		c.prop("flats_well", 344.3, Y, 501.6, 90, 0);
		c.clear(348, Y, 494, 353, Y, 499);
		c.prop("flats_pump", 350.5, Y, 497.0, 60, 0);
		double a = Math.toRadians(60.0);
		double hx = 350.5 - Math.sin(a) * 0.75;
		double hz = 497.0 + Math.cos(a) * 0.75;
		c.solid(new net.minecraft.world.phys.AABB(hx - 0.15, Y + 7.2, hz - 0.15, hx + 0.15, Y + 7.5, hz + 0.15));
		c.mark("spin.wind.10", hx, Y + 8.15, hz, 60);
		c.prop("water_tank", 346.4, Y, 498.4, 0, 1);
		Building.span(c, "span_pipe", 349.8, Y + 0.6, 497.4, 347.2, Y + 1.4, 498.2, 2);
		c.prop("wash_tub", 346.6, Y, 504.0, 100, 1);
		c.prop("bucket", 345.8, Y, 502.9, 0, 3);
		c.prop("tuft", 343.2, Y, 500.4, 0, 1);
		c.prop("tuft_flower", 345.2, Y, 500.1, 0, 1);
		c.prop("tuft", 347.6, Y, 499.6, 40, 2);
	}

	/** From the north: signs, cairns with lamps, oars with cloth; one always sees the next. */
	private static void trail(Canvas c) {
		double[][] posts = {{362, 482}, {356.5, 487.5}, {351, 491.0}, {346.0, 487.5}, {342.5, 500.2}};
		c.prop("sign_post", 361.5, c.ground(361.5, 482.5), 482.5, 30, 1);
		Building.lamp(c, "cairn_lamp", 358.4, c.ground(358.4, 485.4), 485.4, 0, 3);
		c.prop("flats_oar", 355.4, c.ground(355.4, 494.4), 494.4, 20, 0);
		c.prop("flats_oar", 360.6, c.ground(360.6, 490.6), 490.6, 80, 2);
		c.prop("harbour_board", 352.4, c.ground(352.4, 502.6), 502.6, -50, 2);
		Building.lamp(c, "cairn_lamp", 354.6, c.ground(354.6, 505.0), 505.0, 0, 5);
		Building.span(c, "span_flags", 355.4, Y + 2.2, 494.4, 360.6, Y + 2.2, 490.6, 3);
		c.prop("sign_post", 344.4, Y, 514.6, 140, 0);
		// To the wreck and to the ridge.
		double[][] on = {{352.4, 521.6}, {357.6, 531.4}, {364.6, 540.6}, {372.4, 548.4}, {338.6, 524.6}, {334.6, 548.8}, {337.0, 566.4}, {343.6, 577.0}};

		for (int i = 0; i < on.length; i++) {
			double y = c.ground(on[i][0], on[i][1], Y + 4);

			if (i % 3 == 1) {
				Building.lamp(c, "cairn_lamp", on[i][0], y, on[i][1], i * 40, i);
			} else {
				c.prop("flats_oar", on[i][0], y, on[i][1], i * 50, i * 3 + i % 3);
			}
		}
	}
}
