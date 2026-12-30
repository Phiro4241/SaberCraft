package com.phiro.sabercraft.planet.area.cove;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.prop.TrenchProps;

/**
 * Phase 34: the smugglers' landing cave: a steel deck over the old dry dock, a way out for ships to the south behind nets of rags,
 * the corner where people live (bunks, coffee, a radio with the sector's map, a bench), stores on a gallery with a rope way, a
 * chimney with ladders up to the cliff's top, a way in through the gorge, and rooms older than all that behind a wall that is none.
 */
public final class Den {
	static final int Y = Cliff.HALL;
	static final int U = Cliff.UPPER;
	private static final BlockState BEAM = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();
	private static final BlockState TAR = Blocks.STRIPPED_WARPED_STEM.defaultBlockState();

	private Den() {
	}

	public static void build(Canvas c) {
		Cliff.build(c);
		pad(c);
		dock(c);
		mouth(c);
		living(c);
		workshop(c);
		radio(c);
		stores(c);
		chimney(c);
		galleries(c);
		secret(c);
		sky(c);
		brink(c);
		Growth.build(c);
		light(c);
		names(c);
		Building.join(c, 56, 62, 424, 120, 112, 492);
	}

	// --- Helpers ---------------------------------------------------------------------------------------

	/** Something on the rock: from a free point towards the wall until it is met. */
	static void wall(Canvas c, String id, double x, double y, double z, Direction to, int variant) {
		int px = (int) Math.floor(x);
		int py = (int) Math.floor(y + 0.01);
		int pz = (int) Math.floor(z);

		for (int i = 0; i < 14 && c.open(px + to.getStepX(), py, pz + to.getStepZ()); i++) {
			px += to.getStepX();
			pz += to.getStepZ();
		}

		double ax = to.getAxis() == Direction.Axis.X ? px + 0.5 : x;
		double az = to.getAxis() == Direction.Axis.Z ? pz + 0.5 : z;

		if (id.startsWith("lamp_") && !id.endsWith("_off")) {
			Building.lamp(c, id, ax, y, az, Building.yaw(to.getOpposite()), variant);
		} else {
			c.prop(id, ax, y, az, Building.yaw(to.getOpposite()), variant);
		}
	}

	/** Something that hangs from the ceiling over a point. */
	static void ceiling(Canvas c, String id, double x, double y, double z, int variant) {
		int py = (int) Math.floor(y);

		for (int i = 0; i < 24 && c.open((int) Math.floor(x), py + 1, (int) Math.floor(z)); i++) {
			py++;
		}

		c.prop(id, x, py, z, variant * 47 % 360, variant);
	}

	private static double ground(Canvas c, double x, double z, int from) {
		return c.ground(x, z, from);
	}

	/** Something on the floor below a height. */
	static void put(Canvas c, String id, double x, double z, int from, double yaw, int variant) {
		c.prop(id, x, ground(c, x, z, from), z, (float) yaw, variant);
	}

	private static void seat(Canvas c, String id, double x, double y, double z, float yaw, int variant, String mark) {
		c.prop(id, x, y, z, yaw, variant);
		double a = Math.toRadians(yaw);
		double ahead = id.equals("settle") ? 0.12 : id.equals("chair_arm") ? 0.09 : 0.0;
		c.mark("cove." + mark, x - Math.sin(a) * ahead, y, z + Math.cos(a) * ahead, yaw);
	}

	// --- The deck ----------------------------------------------------------------------------------------

	/** The deck: 15 x 19, plates on legs, its edges of grating, the paint half gone. */
	private static void pad(Canvas c) {
		for (int x = 79; x <= 93; x++) {
			for (int z = 445; z <= 463; z++) {
				boolean edge = x == 79 || x == 93 || z == 463;
				boolean beam = (x - 79) % 7 == 0 || z == 463 || z == 454;
				c.set(x, Y - 1, z, edge ? OsmaraBlocks.GRATING : c.random(x / 2, 1, z / 2, 8510) < 0.16F ? OsmaraBlocks.HULL_RUST : OsmaraBlocks.DECK_PLATE);

				if (beam && c.open(x, Y - 2, z)) {
					c.set(x, Y - 2, z, OsmaraBlocks.STEEL.full());
				}
			}
		}

		for (int x = 79; x <= 93; x += 7) {
			for (int z = 446; z <= 463; z += 8) {
				c.down(x, Y - 3, z, Canvas.worn(8511, 0.3F, OsmaraBlocks.STEEL.full(), OsmaraBlocks.HULL_RUST));
			}
		}

		c.prop("pad_ring", 86.5, Y, 455.95, 0, 6 + (6 << 3));
		c.prop("pad_arrow", 86.5, Y, 461.4, 0, 2);
		c.prop("pad_number", 82.0, Y, 461.6, 0, 2 + (9 << 2));

		for (int i = 0; i < 4; i++) {
			double x = i % 2 == 0 ? 80.4 : 92.6;
			double z = i < 2 ? 448.6 : 462.6;
			Building.lamp(c, "landing_light", x, Y, z, 0, i < 2 ? 3 : 1);
		}

		// Whoever works round it: hoses, a cart, a ladder, a droid's parts.
		c.prop("fuel_hose", 92.0, Y, 446.6, 20, 1);
		c.prop("fuel_pump", 94.6, Y, 446.2, 0, 1);
		c.prop("fuel_tank", 96.6, Y, 440.0, 0, 5);
		c.prop("handcart", 81.2, Y, 446.8, 70, 2);
		c.prop("jack_stand", 91.2, Y, 449.4, 10, 1);
		c.prop("jack_stand", 81.6, Y, 451.2, 80, 0);
		c.prop("chain_pile", 92.2, Y, 452.0, 30, 2);

		for (int z = 449; z <= 459; z += 4) {
			c.prop("railing_4", 78.5, Y, z + 1.0, 90, z % 3 + 8);
		}

		c.prop("railing_4", 93.8, Y, 461.0, -90, 13);
		Building.lights(c, 74.5, Y + 9, 444.5, 99.5, Y + 9.5, 446.5, 0, 13);
		Building.lights(c, 72.5, Y + 8, 456.5, 86.5, Y + 12.4, 450.5, 0, 13);
		Building.lights(c, 86.5, Y + 12.4, 450.5, 104.5, Y + 9, 458.5, 0, 13);
	}

	/** The hole in the roof: free in its middle, bars and a net of rags near the top, a shaft of light down to the deck. */
	private static void sky(Canvas c) {
		int x = (int) Math.floor(Cliff.SKY_X);
		int z = (int) Math.floor(Cliff.SKY_Z);
		int top = c.land(x, z);

		for (int y = 90; y <= top + 2; y++) {
			c.clear(x - 1, y, z - 1, x + 1, y, z + 1);
		}

		for (int px = x - 6; px <= x + 6; px++) {
			for (int pz = z - 6; pz <= z + 6; pz++) {
				if (c.isAir(px, top - 3, pz) && c.land(px, pz) >= top - 3) {
					c.set(px, top - 3, pz, Blocks.IRON_BARS);
				}
			}
		}

		c.prop("cove_rags_short", x - 0.6, top - 1.0, z - 0.4, 80, 9);

		for (int part = 0; part * TrenchProps.SINGER_PART < top - Y - 4; part++) {
			c.prop("light_shaft", x + 0.5, Y + part * TrenchProps.SINGER_PART, z + 0.5, 20, part + 8 * 3);
		}

		c.prop("motes", x + 0.5, Y + 3, z + 0.5, 0, 1);
		c.prop("motes", x + 0.2, Y + 9, z + 0.8, 0, 2);
	}

	/** The cliff's top: no thin ground over the shafts; both of them hidden from whoever flies by. */
	private static void brink(Canvas c) {
		for (int x = 54; x <= 124; x++) {
			for (int z = 424; z <= 494; z++) {
				for (int y = 60; y <= 124; y++) {
					if (c.get(x, y, z).is(Blocks.SNOW) && c.open(x, y - 1, z)) {
						c.air(x, y, z);
					}
				}
			}
		}

		// The chimney: an old boat somebody left up here, by chance just beside the hole; stones, thorns, a net.
		put(c, "boat_row_upturned", 68.6, 440.4, 124, 24, 2);
		put(c, "driftwood_big", 60.6, 433.6, 124, 70, 1);
		put(c, "cairn", 69.4, 436.8, 124, 0, 2);
		put(c, "net_heap", 66.8, 443.2, 124, 40, 1);

		// The hole over the deck: a rim of stones, thorns that lean over it.
		double[][] rim = {{58.6, 440.8, 0}, {60.2, 443.6, 1}, {63.2, 433.2, 2}, {58.4, 437.0, 1}, {79.0, 446.6, 0}, {86.6, 450.6, 1}, {84.6, 446.2, 2}, {80.0, 453.0, 1}, {86.0, 453.4, 0}, {78.4, 450.4, 2},
				{83.0, 454.0, 2}, {81.8, 445.0, 1}};

		for (int i = 0; i < rim.length; i++) {
			put(c, rim[i][2] == 0 ? "rock_big" : rim[i][2] == 1 ? "shrub_dry" : "rock_cluster", rim[i][0], rim[i][1], 124, i * 67 % 360, i);
		}

		for (int i = 0; i < 14; i++) {
			double a = i * 2.399;
			double r = 5.0 + Noise.hash(i, 1, 0, 8533) * 4.0;
			double mx = i % 2 == 0 ? 63.5 : 82.5;
			double mz = i % 2 == 0 ? 438.5 : 449.5;
			put(c, i % 5 == 0 ? "tuft_flower" : "tuft", mx + Math.cos(a) * r, mz + Math.sin(a) * r, 124, i * 40, i);
		}
	}

	/** Lamps over the deck and the corners where people work, and the faint light that lets one see how large the cave is. */
	private static void light(Canvas c) {
		for (int x = 58; x <= 114; x += 5) {
			for (int z = 428; z <= 468; z += 5) {
				boolean hall = Math.hypot((x - 87) / 21.0, (z - 453) / 16.0) < 1.0;

				if (c.land(x, z) < 90) {
					continue;
				}

				if (z > 434 || x < 72) {
					Building.light(c, x, Y + 2, z, hall ? 9 : 8);
				}

				if (hall) {
					Building.light(c, x + 2, Y + 11, z + 2, 9);
				}

				if (x < 72 || x > 100) {
					Building.light(c, x, U + 1, z, 8);
				}
			}
		}

		for (double[] p : new double[][] {{80.0, 448.0}, {93.0, 448.0}, {80.0, 460.0}, {93.0, 460.0}}) {
			ceiling(c, "lantern_hung", p[0], Y + 5, p[1], (int) p[0]);
			Building.light(c, p[0], Y + 5, p[1], 14);
		}

		// The galleries: lanterns far apart, one always sees the next.
		for (double[] p : new double[][] {{59.4, 452.6}, {61.2, 461.4}, {68.2, 468.6}, {70.4, 476.6}}) {
			Building.lamp(c, "lantern", p[0], U, p[1], (float) (p[0] * 40 % 360), (int) p[1]);
		}

		// The old dock under the deck: green water light.
		for (int x = 80; x <= 96; x += 5) {
			Building.light(c, x, 69, 453, 8);
			Building.light(c, x, 69, 462, 8);
		}
	}

	// --- The old dock under it, the gorge ------------------------------------------------------------------

	private static void dock(Canvas c) {
		// Old steps along the western wall, from the time when boats lay here.
		Building.stairs(c, OsmaraBlocks.QUAY, (x, y, z) -> Cliff.stone(x, y, z), null, 2, new int[] {76, 66, 465}, new int[] {76, 72, 456}, new int[] {76, 77, 448});

		int d = Cliff.DOCK;
		put(c, "boat_fishing_broken", 87.4, 456.4, 72, 74, 3);
		put(c, "keel_block", 83.4, 463.6, 72, 0, 0);
		put(c, "keel_block", 90.6, 464.4, 72, 10, 1);
		put(c, "anchor_big", 81.6, 466.0, 72, 130, 0);
		put(c, "chain_big", 84.6, 450.2, 72, 30, 1);
		put(c, "crab_pots", 95.8, 450.0, 72, 20, 1);
		put(c, "crab_pots", 96.6, 451.6, 72, 80, 0);
		put(c, "cargo_pallet", 96.4, 456.4, 72, 8, 0);
		put(c, "cargo_pallet", 96.2, 453.6, 72, 30, 3);
		put(c, "crate_wood", 94.6, 455.4, 72, 40, 1);
		put(c, "barrel_lying", 79.8, 450.0, 72, 40, 1);
		put(c, "driftwood_big", 90.4, 467.0, 72, 5, 0);
		put(c, "net_heap", 78.6, 459.4, 72, 90, 0);
		put(c, "ladder_leaning", 94.4, 448.5, 72, 0, 1);
		wall(c, "mooring_ring", 85.5, d + 2.2, 449.5, Direction.NORTH, 0);
		wall(c, "mooring_ring", 91.5, d + 2.2, 449.5, Direction.NORTH, 1);
		wall(c, "tide_mark", 82.5, d + 5.0, 449.5, Direction.NORTH, 0);
		wall(c, "lamp_cage", 88.5, d + 4.0, 449.5, Direction.NORTH, 1);
		wall(c, "lamp_cage", 96.5, d + 4.0, 460.5, Direction.EAST, 5);
		c.mark("cove.dock", 90.5, ground(c, 90.5, 460.5, 72), 460.5, 180);
		c.mark("cove.dock.stairs", 77.5, ground(c, 77.5, 465.5, 70), 465.5, 180);
		c.mark("crabs.c1", 86.5, ground(c, 86.5, 465.8, 70), 465.8, 90);

		// The gorge: posts with a rope for the hand, a dead lamp, a sign only friends can read.
		put(c, "sign_scratch", 113.5, 486.5, 72, 0, 0);
		wall(c, "cove_birds", 112.5, ground(c, 112.5, 477.5, 72) + 2.0, 477.5, Direction.EAST, 0);
		wall(c, "guide_rope_2", 107.0, ground(c, 107.0, 466.5, 72) + 1.0, 466.5, Direction.WEST, 1);
		wall(c, "guide_rope_2", 104.5, ground(c, 104.5, 460.0, 72) + 1.0, 459.5, Direction.NORTH, 3);
		wall(c, "lamp_cage", 101.5, ground(c, 101.5, 458.5, 72) + 1.9, 458.5, Direction.NORTH, 2);
		put(c, "cairn", 116.4, 487.6, 72, 0, 3);
		put(c, "boat_row_broken", 118.6, 485.4, 72, 200, 1);
		c.mark("cove.gorge", 113.5, ground(c, 113.5, 487.5, 72), 487.5, 160);
		c.mark("cove.gorge.in", 99.5, ground(c, 99.5, 459.0, 72), 459.0, 90);
	}

	// --- The mouth -----------------------------------------------------------------------------------------

	/** Nets of rags before the hole in the cliff; they leave a gate of 13 blocks for a ship, and hide it from the side. */
	private static void mouth(Canvas c) {
		for (int x = 77; x <= 97; x++) {
			if (c.open(x, 91, 482) && !c.open(x, 92, 482)) {
				c.set(x, 91, 482, Building.axis(BEAM, Direction.Axis.X));
			}
		}

		c.prop("cove_rags", 78.4, 89.6, 481.5, 14, 1);
		c.prop("cove_rags", 95.6, 89.4, 481.5, -12, 2);
		c.prop("cove_rags_short", 82.5, 91.0, 481.5, 0, 3);
		c.prop("cove_rags_short", 90.5, 91.0, 481.5, 0, 4);
		c.prop("cove_rags_short", 86.5, 91.4, 482.0, 0, 6);
		Building.lamp(c, "landing_post", 78.6, c.ground(78.6, 470.5, 79), 470.5, 0, 0);
		Building.lamp(c, "landing_post", 95.4, c.ground(95.4, 472.5, 80), 472.5, 0, 1);
		c.mark("cove.pad.out", 86.5, c.ground(86.5, 508.5), 508.5, 0);
	}

	// --- Where they live -------------------------------------------------------------------------------------

	private static void living(Canvas c) {
		// Bunks in the niche to the north-west.
		c.prop("cove_bunk", 74.6, Y, 436.2, 0, 1);
		c.prop("found_shavings", 74.6, Y + 0.605, 435.4, 0, 0);
		c.mark("cove.bunk", 74.6, Y + 0.45, 436.4, 0);
		c.mark("cove.bunk.stand", 75.9, Y, 437.2, 60);
		c.prop("cove_bunk", 77.4, Y, 436.0, 0, 6);
		c.mark("cove.bunk.2", 77.4, Y + 0.45, 436.2, 0);
		c.prop("table_side", 76.0, Y, 435.3, 0, 1);
		Building.lamp(c, "lantern", 76.0, Y + 0.6, 435.3, 0, 1);
		c.prop("cove_bunk", 70.0, Y, 438.6, -60, 11);
		c.mark("cove.bunk.3", 70.0, Y + 0.45, 438.6, -60);
		c.prop("screen", 72.2, Y, 438.4, 50, 2);
		c.prop("chest", 80.0, Y, 435.6, 10, 0);
		c.prop("oq_boots", 73.2, Y, 438.0, 20, 4);

		// Coffee, the table everybody ends up at, chairs from five ships.
		wall(c, "cove_coffee", 83.6, Y, 437.6, Direction.NORTH, 0);
		c.mark("cove.coffee", 83.4, Y, 437.8, 180);
		c.prop("rug_big", 76.0, Y, 441.6, 8, 0);
		c.prop("table_low", 76.0, Y, 441.6, 8, 1);
		c.prop("cups", 75.8, Y + 0.42, 441.5, 0, 1);
		c.prop("books_stack", 76.4, Y + 0.42, 441.8, 30, 1);
		seat(c, "chair_arm", 74.3, Y, 441.2, -80, 1, "seat.1");
		seat(c, "chair_arm", 76.4, Y, 443.2, 175, 2, "seat.2");
		seat(c, "settle", 76.6, Y, 439.8, 8, 4, "seat.3");
		c.prop("cushions", 78.4, Y, 442.4, 0, 0);
		c.prop("accordion", 79.4, Y, 440.4, -30, 1);
		c.prop("table_plank", 82.0, Y, 441.4, 90, 0);
		c.prop("chair_wood", 81.2, Y, 440.9, -90, 0);
		c.prop("stool", 81.2, Y, 441.9, -90, 2);
		c.prop("chair_wood", 82.9, Y, 441.2, 90, 2);
		c.mark("cove.table.seat", 82.9, Y, 441.2, 90);
		c.prop("meal", 81.8, Y + 0.76, 441.0, -90, 3);
		c.prop("cups", 82.2, Y + 0.76, 441.7, 0, 0);
		c.prop("candles", 82.0, Y + 0.76, 441.4, 0, 1);
		Building.light(c, 82.5, Y + 2, 441.5, 11);
		c.prop("cove_puddle", 84.6, Y, 443.6, 0, 2);
		Building.lamp(c, "campfire", 79.2, Y, 444.0, 0, 1);

		// Birds everywhere: whoever came here painted one.
		wall(c, "cove_birds", 79.5, Y + 2.6, 438.5, Direction.NORTH, 2);
		wall(c, "cove_birds", 71.5, Y + 2.0, 442.6, Direction.WEST, 3);
		wall(c, "cove_tally", 86.6, Y + 1.3, 440.5, Direction.NORTH, 1);
		wall(c, "lamp_cage", 80.5, Y + 2.2, 438.5, Direction.NORTH, 3);
		wall(c, "drawings", 84.6, Y + 1.6, 440.5, Direction.EAST, 2);
		c.mark("cove.idle.1", 80.4, Y, 442.8, 120);
		c.mark("cove.idle.2", 85.2, Y, 444.4, 0);
	}

	private static void workshop(Canvas c) {
		c.prop("workbench", 100.6, Y, 438.6, 0, 2);
		c.prop("found_photo", 99.98, Y + 0.92, 438.32, -14, 0);
		c.mark("cove.photo", 99.98, Y + 1.05, 438.36, -14);
		wall(c, "tool_rack", 100.6, Y + 1.5, 440.5, Direction.NORTH, 7);
		c.prop("droid_bench", 104.4, Y, 440.4, 50, 2);
		Building.light(c, 104.4, Y + 2, 441.4, 11);
		c.prop("cove_rack", 97.6, Y, 437.9, 0, 4);
		c.prop("engine_nacelle", 100.8, Y, 443.6, 70, 1);
		c.prop("droid_husk", 105.6, Y, 443.0, -90, 1);
		c.prop("droid_parts", 102.8, Y, 441.6, 0, 1);
		c.prop("scrap_heap", 104.8, Y, 445.6, 0, 3);
		c.prop("gas_bottles", 94.6, Y, 439.4, 20, 1);
		c.prop("generator", 92.8, Y, 440.6, 0, 2);
		c.prop("stool", 100.4, Y, 440.0, 180, 1);
		c.prop("cove_puddle", 98.6, Y, 446.4, 0, 5);
		wall(c, "lamp_cage", 98.8, Y + 2.4, 440.5, Direction.NORTH, 1);
		wall(c, "cove_birds", 104.5, Y + 2.6, 442.5, Direction.EAST, 1);
		c.mark("cove.work", 100.6, Y, 439.7, 180);
		c.mark("cove.work.2", 101.5, Y, 441.4, -120);
	}

	private static void radio(Canvas c) {
		c.prop("cove_radio", 61.6, Y, 454.0, -90, 0);
		// (Whom they brought home out of the fog, counted.)
		c.prop("found_words", 60.35, Y, 451.7, -84, 0);
		c.mark("cove.words", 60.4, Y + 1.5, 451.7, -84);
		Building.light(c, 62.5, Y + 2, 454.0, 8);
		c.prop("chair_wood", 62.7, Y, 454.0, 90, 2);
		c.mark("cove.radio", 63.4, Y, 454.0, 90);
		c.mark("cove.radio.seat", 62.7, Y, 454.0, 90);
		c.prop("cove_map", 67.0, Y, 455.0, 90, 0);
		Building.lamp(c, "lamp_table", 67.4, Y + 0.82, 454.3, 0, 1);
		c.mark("cove.table", 68.4, Y, 455.2, 90);
		c.prop("stool", 66.8, Y, 456.6, 180, 1);
		c.prop("crate_small", 65.4, Y, 455.4, 20, 2);
		c.prop("cove_rack", 65.6, Y, 449.8, 0, 9);
		c.prop("gas_bottles", 62.0, Y, 457.2, -60, 0);
		wall(c, "notices", 62.8, Y + 1.2, 452.6, Direction.NORTH, 3);
		wall(c, "poster", 63.6, Y + 1.4, 457.0, Direction.SOUTH, 0);
		wall(c, "poster", 65.0, Y + 1.2, 457.0, Direction.SOUTH, 7);
		wall(c, "cove_birds", 68.5, Y + 2.0, 456.0, Direction.SOUTH, 3);
		c.prop("campfire_off", 70.2, Y, 452.0, 0, 0);
		ceiling(c, "lantern_hung", 66.6, Y + 2, 454.6, 1);
		Building.light(c, 66.5, Y + 3, 453.5, 13);
		c.prop("antenna", 71.0, Y, 460.0, 0, 1);
	}

	// --- Stores, crane, rope way ----------------------------------------------------------------------------

	private static void stores(Canvas c) {
		// Up along the eastern wall to the gallery of the stores.
		Building.stairs(c, OsmaraBlocks.DRIFTWOOD, (x, y, z) -> (x + z) % 3 == 0 ? BEAM : null, OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState(), 2, new int[] {103, 77, 461}, new int[] {103, 84, 452});
		c.prop("crane_quay", 99.6, Y, 456.4, 90, 2);
		c.mark("cove.crane", 101.0, Y, 456.4, 90);
		c.mark("cove.crane.hook", 95.4, c.ground(95.4, 458.4, 72), 458.4, 90);
		c.prop("cargo_pallet", 101.2, Y, 459.6, 20, 1);
		c.prop("cargo_pallet", 99.8, Y, 462.6, 60, 0);
		c.prop("crate_stack", 101.4, Y, 449.0, 80, 2);
		c.prop("crate_metal", 99.8, Y, 451.6, 30, 1);
		c.prop("drum", 98.9, Y, 448.8, 0, 1);
		c.prop("drum", 99.8, Y, 449.6, 60, 2);
		c.prop("winch", 100.2, Y, 454.0, 90, 2);

		for (double[] p : new double[][] {{106.6, 446.4, 10, 0}, {108.6, 446.0, -5, 1}, {110.6, 446.8, 30, 2}, {113.0, 448.6, 90, 3}}) {
			c.prop("cove_rack", p[0], U, p[1], (float) p[2], (int) p[3] * 5 + 2);
		}

		c.prop("crate_stack", 112.6, U, 452.4, 80, 0);
		c.prop("crate_long", 108.8, U, 449.4, 15, 0);
		c.prop("crate_long", 108.9, U + 0.5, 449.5, 4, 1);
		c.prop("crate_open", 110.8, U, 450.0, 70, 5);
		c.prop("crate_metal", 109.6, U, 453.6, 160, 3);
		c.prop("tarp_heap", 112.0, U, 454.4, 40, 1);
		c.prop("sacks", 109.8, U, 455.4, 170, 2);
		c.prop("canisters", 106.2, U, 448.4, 40, 1);
		c.prop("medicine_cabinet", 107.6, U + 1.0, 445.0, 0, 1);
		Building.lamp(c, "lantern", 108.8, U + 1.0, 449.4, 0, 0);
		wall(c, "lamp_cage", 109.5, U + 2.0, 448.5, Direction.NORTH, 2);
		wall(c, "cove_tally", 112.5, U + 1.2, 450.5, Direction.EAST, 4);
		wall(c, "cove_birds", 107.5, U + 1.9, 454.0, Direction.SOUTH, 2);
		c.mark("cove.cache", 107.2, U, 451.0, -90);
		c.mark("cove.cache.stairs", 104.4, U, 451.4, 90);
		c.fill(102, U - 1, 449, 105, U - 1, 452, (x, y, z) -> c.open(x, y, z) ? OsmaraBlocks.DRIFTWOOD.topSlab() : null);
		c.prop("railing_rope_2", 102.2, U, 451.0, 90, 5);

		// The rope way: from the stores over the deck to the balcony in the west.
		Building.span(c, "span_cable", 103.5, U + 4.4, 450.0, 73.0, U + 5.3, 458.0, 2);
		c.prop("cove_basket", 97.0, U + 0.65, 451.7, 14, 0);
	}

	// --- Up to the cliff --------------------------------------------------------------------------------------

	/** Rungs, nets and ladders from landing to landing; at the top a ring of stones hides the hole. */
	private static void chimney(Canvas c) {
		int[] floors = {U, 91, 98};

		for (int i = 0; i < floors.length; i++) {
			int y = floors[i] - 1;

			for (int x = 59; x <= 69; x++) {
				for (int z = 433; z <= 443; z++) {
					double d = Math.hypot(x + 0.5 - 64.0, z + 0.5 - 438.2);

					if (d < 4.2 && c.open(x, y, z)) {
						c.set(x, y, z, Noise.hash(x, y, z / 2, 8520) < 0.2F ? OsmaraBlocks.BOATWOOD.topSlab() : OsmaraBlocks.DRIFTWOOD.topSlab());
					}
				}
			}
		}

		int top = c.land(64, 438) + 1;
		int crown = Math.max(top, 104);
		climb(c, "ladder_wood_2", 62, Y, 440, Direction.EAST, U - 1);
		climb(c, "rope_ladder_2", 65, U, 436, Direction.SOUTH, 90);
		climb(c, "ladder_wood_2", 62, 91, 438, Direction.EAST, 97);
		climb(c, "rope_ladder_2", 65, 98, 440, Direction.NORTH, crown);
		Building.lamp(c, "lantern", 65.6, U, 439.8, 0, 1);
		Building.lamp(c, "lantern_hung", 63.4, 95, 437.6, 0, 0);
		c.prop("crate_small", 63.0, 91, 440.2, 20, 1);
		c.prop("bucket", 65.6, 98, 437.0, 0, 0);
		wall(c, "cove_birds", 64.5, 93, 438.5, Direction.NORTH, 0);
		wall(c, "cove_birds", 64.5, 100, 438.5, Direction.EAST, 3);
		c.mark("cove.path.foot", 65.0, Y, 439.4, 120);
		c.mark("cove.path.gallery", 62.6, U, 441.0, 20);
	}

	/** Something to climb: the invisible hold, its look, and a post behind it where there is no wall. */
	private static void climb(Canvas c, String look, int x, int y, int z, Direction out, int top) {
		for (int h = y; h <= top; h++) {
			c.set(x, h, z, OsmaraBlocks.CLIMB.full());
		}

		for (int h = y, i = 0; h <= top; h += 2, i++) {
			c.prop(look, x + 0.5, h, z + 0.5, Building.yaw(out), i * 3 + x);
		}
	}

	private static void galleries(Canvas c) {
		c.fill(66, U - 1, 456, 71, U - 1, 459, (x, y, z) -> c.open(x, y, z) ? x == 71 ? Building.axis(BEAM, Direction.Axis.Z) : OsmaraBlocks.DRIFTWOOD.full() : null);
		c.clear(66, U, 456, 71, U + 2, 459);
		c.mark("cove.balcony", 70.4, U, 457.6, -100);
		c.prop("railing_rope_4", 72.5, U, 458.0, -90, 3);
		c.prop("bench_wood", 60.4, U, 455.6, -90, 1);
		c.mark("cove.gallery.seat", 60.4, U, 455.6, -90);
		c.prop("telescope", 70.0, U, 484.4, 0, 1);
		c.mark("cove.lookout", 69.8, U, 482.8, 0);
		c.prop("cushions", 69.0, U, 480.6, 0, 2);
		c.prop("lantern_off", 70.9, U, 481.8, 0, 1);
		put(c, "nest", 68.4, 471.0, 90, 0, 1);
		put(c, "feathers", 68.0, 473.0, 90, 40, 1);
		put(c, "bones", 60.4, 450.4, 90, 40, 2);
		wall(c, "cove_birds", 67.8, U + 1.4, 470.5, Direction.WEST, 1);
		wall(c, "cove_tally", 59.5, U + 1.2, 447.5, Direction.WEST, 2);
	}

	// --- Behind the wall ---------------------------------------------------------------------------------------

	private static void secret(Canvas c) {
		// The wall that is none: one layer of real stone, propped up from behind.
		List<int[]> wall = new ArrayList<>();

		for (int x = 85; x <= 92; x++) {
			for (int y = Y; y <= Y + 5; y++) {
				if (c.isAir(x, y, 437)) {
					c.set(x, y, 437, Cliff.stone(x, y, 437));
					wall.add(new int[] {x, y});
				}
			}
		}

		c.prop("cove_false_wall", 88.5, Y, 436.4, 0, 0);
		c.overlay("open.cove.1", () -> {
			for (int x = 86; x <= 91; x++) {
				for (int y = Y; y <= Y + 4; y++) {
					for (int z = 435; z <= 437; z++) {
						BlockState state = c.get(x, y, z);

						if (OsmaraBlocks.anchor(state) || state.is(Blocks.BARRIER)) {
							c.set(x, y, z, OsmaraBlocks.anchor(state) ? Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LEVEL, 0)
									: Blocks.AIR.defaultBlockState());
						}
					}
				}
			}

			for (int[] p : wall) {
				c.air(p[0], p[1], 437);
			}

			c.prop("rubble", 87.6, Y, 434.6, 30, 2);
		});
		c.mark("push.cove.1", 88.4, Y, 439.8, 180);

		// Older than the Empire: shelves of bottles, a table with a game nobody finished, the chart.
		c.prop("cove_chart_seven", 87.5, Y + 0.9, 425.9, 0, 0);
		c.mark("cove.map", 87.5, Y, 428.4, 180);
		c.prop("table_round", 91.2, Y, 429.8, 0, 1);
		c.prop("candles", 91.2, Y + 0.76, 429.8, 0, 0);
		Building.light(c, 91.2, Y + 2, 429.8, 11);
		seat(c, "chair_arm", 92.6, Y, 429.6, 90, 0, "secret.seat");
		c.prop("chair_wood", 90.4, Y, 430.8, -140, 1);
		c.prop("bottle_shelf", 83.2, Y, 427.2, -30, 2);
		c.prop("chest", 82.2, Y, 429.6, -90, 2);
		c.prop("chest", 82.4, Y, 431.0, -80, 1);
		c.prop("barrel_lying", 92.8, Y, 427.2, 30, 0);
		c.prop("barrel", 94.4, Y, 428.4, 0, 0);
		c.prop("sacks", 93.6, Y, 431.8, 140, 0);
		c.prop("hammock", 84.8, Y + 0.4, 432.0, 20, 1);
		c.prop("rug_round", 87.6, Y, 429.6, 0, 1);
		c.prop("globe_sea", 90.0, Y, 426.8, 0, 1);
		c.prop("figurehead", 84.6, Y + 0.6, 426.4, 0, 1);
		Building.lamp(c, "lantern", 89.2, Y, 427.0, 0, 0);
		Building.lamp(c, "lantern", 85.6, Y, 427.4, 0, 2);
		Building.light(c, 88.5, Y + 2, 434.4, 9);
		wall(c, "map_wall", 85.4, Y + 1.3, 431.5, Direction.SOUTH, 6);
		c.mark("cove.secret", 87.8, Y, 431.2, 180);
		c.mark("cove.secret.crack", 73.6, U, 431.5, -90);
	}

	private static void names(Canvas c) {
		c.mark("cove.pad", 86.5, Y, 456.0, 0);
		c.mark("travel.cove", 84.0, Y, 446.8, 0);
		c.mark("cove.path", 68.2, c.ground(68.2, 434.6), 434.6, -60);
		c.mark("cove.idle.3", 103.4, Y, 446.6, 60);
		c.mark("find.cove.1", 95.4, c.ground(95.4, 466.4, 72), 466.4, 130);
		c.mark("find.cove.2", 113.0, U, 450.6, 90);
		c.mark("find.cove.3", 69.0, U, 477.4, 90);
		c.mark("find.cove.4", 93.2, Y, 428.6, 40);
		c.mark("find.cove.5", 65.4, 98, 438.6, 180);
		c.zone("area.cove", 52, 40, 424, 157, 130, 525, false);
		c.zone("in.cove", 58, 75.5, 423, 117, 97, 468, true);
		c.zone("in.cove.secret", 78, 76.5, 424, 98, 86, 437, true);
	}
}
