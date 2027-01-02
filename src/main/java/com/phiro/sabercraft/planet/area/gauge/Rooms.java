package com.phiro.sabercraft.planet.area.gauge;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: Gauge 9: what stands in the rooms, and which of it wakes when there is power again (lamps: overlay {@code gauge.light}; the machine: {@code gauge.power}). */
final class Rooms {
	private static final int A = Station.A;
	private static final int B = Station.B;
	private static final int C = Station.C;

	private Rooms() {
	}

	static void furnish(Canvas c) {
		shaft(c);
		office(c);
		bunk(c);
		engine(c);
		core(c);
		cellar(c);
		dusk(c);
	}

	/** What light is left without power: just enough to find one's way and to read the walls. */
	private static void dusk(Canvas c) {
		for (int[] room : new int[][] {{160, A, 631, 167, 638, 1}, {161, A, 625, 167, 629, 1}, {158, B, 631, 167, 638, 2}, {161, C, 631, 167, 638, 1}, {169, B, 623, 176, 630, 2}}) {
			for (int x = room[0] + 1; x < room[3]; x += 3) {
				for (int z = room[2] + 1; z < room[4]; z += 3) {
					Building.light(c, x + 0.5, room[1] + room[5], z + 0.5, 8);
				}
			}
		}
	}

	/** An amber lamp that has its own battery. */
	private static void battery(Canvas c, double x, double y, double z, float yaw) {
		c.prop("gauge_spark", x, y, z, yaw, 1);
		Building.light(c, x, y, z, 10);
	}

	/** A dead thing whose living twin takes its place with the power; {@code level} shines from its cell. */
	private static void wakes(Canvas c, String off, String on, double x, double y, double z, float yaw, int variant, int level) {
		c.prop(off, x, y, z, yaw, variant);
		c.overlay(on.startsWith("gauge_core") || on.startsWith("gauge_tape") ? "gauge.power" : "gauge.light", () -> {
			c.set((int) Math.floor(x), (int) Math.floor(y + 0.001), (int) Math.floor(z), Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, level));
			c.prop(on, x, y, z, yaw, variant);
		});
	}

	/** Days on a wall. */
	private static void days(Canvas c, double x, double y, double z, float yaw, int variant) {
		c.prop("gauge_strokes", x, y, z, yaw, variant);
	}

	private static void shaft(Canvas c) {
		for (int i = 0; i < 5; i++) {
			c.prop("gauge_tube", 173.5, C + i * 4, 636.5, 90, i == 0 ? 0 : i == 4 ? 2 : 1);
		}

		for (int y : new int[] {A, B, C}) {
			battery(c, 172.5, y + 2.1, 636.5, 180);
			Building.light(c, 172.5, y + 1, 634.5, 8);
		}

		for (int y : new int[] {A + 5, B + 4}) {
			wakes(c, "gauge_lamp_off", "gauge_lamp", 173.0, y - 1.0 + (y == A + 5 ? 2 : 0), 634.8, 0, 0, 13);
		}

		c.prop("lifebuoy", 173.5, A + 1.3, 634.6, 90, 1);
		c.prop("bucket", 173.4, A, 635.6, 30, 1);
		c.prop("gauge_paper", 172.4, B, 634.5, 60, 1);
		c.prop("rope_coil", 173.3, C, 634.5, 20, 0);
		// Up in the hatch house.
		int g = Station.GROUND;
		c.prop("gauge_hatch", 171.5, g, 636.4, 180, 0);
		c.prop("coat_rack", 172.6, g, 634.5, 0, 5);
		c.prop("broom", 173.4, g, 636.4, 180, 3);
		c.prop("lamp_cage_off", 172.5, g + 2, 636.5, 180, 1);
		Building.light(c, 173.5, g + 1, 635.5, 6);
		days(c, 169.5, A, 634.5, 0, 0);
		days(c, 169.5, A, 634.5, 180, 1);
	}

	private static void office(Canvas c) {
		c.prop("gauge_window", 160.5, A + 0.9, 632.5, -90, 0);
		Building.light(c, 161.5, A + 1, 632.5, 8);
		Building.light(c, 166.5, A + 2, 634.5, 6);
		wakes(c, "gauge_lamp_off", "gauge_lamp", 163.5, A + 2, 635.0, 0, 0, 15);
		// The game: his cup is brown, the other one is clean.
		c.prop("gauge_chess", 162.5, A, 638.5, 0, 0);
		c.prop("chair_wood", 162.5, A, 637.55, 0, 2);
		c.prop("gauge_cup", 162.98, A + 0.76, 638.20, 40, 0);
		c.prop("gauge_cup", 162.02, A + 0.76, 638.76, 0, 1);
		c.prop("gauge_horn", 164.3, A + 2.0, 638.5, 180, 0);
		days(c, 161.0, A + 0.95, 638.5, 180, 2);
		c.prop("gauge_recorder", 162.0, A, 631.55, 0, 0);
		c.prop("gauge_cards", 166.6, A, 638.5, 180, 0);
		// His desk, looking at the window.
		c.prop("desk_papers", 160.5, A, 635.7, -90, 1);
		c.prop("chair_wood", 161.5, A, 635.6, 78, 1);
		wakes(c, "lamp_table_off", "lamp_table", 160.4, A + 0.78, 634.96, 20, 1, 12);
		c.prop("map_wall", 160.5, A + 1.0, 635.8, -90, 1);
		c.prop("shelf_books", 166.4, A + 1.1, 631.5, 0, 3);
		c.prop("gauge_paper", 165.7, A, 631.8, 0, 2);
		c.prop("books_stack", 167.2, A, 631.6, 40, 1);
		c.prop("gauge_paper", 164.9, A, 633.4, 140, 1);
		c.prop("clock_wall", 167.5, A + 1.6, 632.2, 90, 1);
		c.prop("photos", 167.5, A + 1.0, 636.2, 90, 3);
		c.prop("table_side", 167.35, A, 636.2, 90, 1);
		c.prop("radio", 167.4, A + 0.6, 636.2, 90, 0);
		c.prop("stool", 166.4, A, 636.4, 0, 1);
		Building.run(c, "pipe", 3, net.minecraft.core.Direction.SOUTH, new int[][] {{160, A + 2, 631}, {167, A + 2, 631}});
		Building.run(c, "cable", 1, net.minecraft.core.Direction.WEST, new int[][] {{167, A + 2, 632}, {167, A + 2, 638}});
		c.prop("vent_wall", 160.5, A + 2.1, 637.2, -90, 1);
		c.prop("junction_box", 167.5, A + 1.1, 635.2, 90, 2);
		battery(c, 167.5, A + 2.1, 633.4, 90);
		c.prop("rug_big", 164.4, A, 635.3, 90, 0);
		c.prop("barrel", 160.6, A, 637.4, 0, 1);
		c.prop("kettle", 160.6, A + 0.98, 637.3, 60, 1);
	}

	private static void bunk(Canvas c) {
		c.prop("bed_wood", 161.65, A, 626.2, 0, 1);
		days(c, 162.0, A + 0.8, 625.5, 0, 3);
		days(c, 161.5, A + 0.8, 626.0, -90, 0);
		days(c, 161.5, A + 0.9, 628.0, -90, 1);
		c.prop("table_side", 163.0, A, 625.45, 0, 2);
		wakes(c, "lamp_table_off", "lamp_table", 162.9, A + 0.6, 625.4, 0, 2, 12);
		c.prop("chest", 161.7, A, 628.6, -90, 2);
		c.prop("gauge_blanket", 161.7, A + 0.55, 626.9, 0, 0);
		c.prop("photos", 164.4, A + 1.1, 625.5, 0, 8);
		c.prop("lute", 163.9, A, 625.6, 10, 0);
		c.prop("wardrobe", 165.4, A, 625.3, 0, 2);
		c.prop("shelf_shells", 167.5, A + 1.2, 625.8, 90, 2);
		c.prop("sink", 167.5, A, 627.3, 90, 1);
		c.prop("mirror", 167.5, A + 1.25, 627.3, 90, 1);
		c.prop("stove_small_off", 167.2, A, 628.9, 180, 1);
		c.prop("rug_long", 163.6, A, 627.4, 0, 1);
		c.prop("toy_boat", 163.15, A + 0.6, 625.6, 30, 1);
		c.prop("gauge_horn", 165.9, A + 2.0, 629.5, 180, 0);
		Building.run(c, "pipe", 3, net.minecraft.core.Direction.SOUTH, new int[][] {{163, A + 2, 625}, {167, A + 2, 625}});
		c.prop("bucket", 166.2, A, 629.4, 0, 0);
		c.prop("chair_arm", 165.6, A, 628.7, 150, 1);
		c.prop("books_stack", 164.9, A, 629.3, 10, 2);
		wakes(c, "gauge_lamp_off", "gauge_lamp", 164.5, A + 2, 627.4, 0, 0, 14);
		Building.light(c, 163.5, A + 1, 627.5, 7);
		battery(c, 163.0, A + 1.7, 629.5, 180);
	}

	private static void engine(Canvas c) {
		c.prop("gauge_engine", 161.6, B, 634.3, 0, 0);
		c.prop("gauge_board", 164.0, B, 638.5, 180, 0);
		c.prop("fuel_tank", 160.4, B, 632.0, 0, 1);
		c.prop("machine_tall", 163.2, B, 631.5, 0, 1);
		c.prop("machine_tall", 164.3, B, 631.5, 0, 2);
		c.prop("workbench", 167.4, B, 637.2, 90, 2);
		c.prop("tool_rack", 167.5, B + 1.3, 637.2, 90, 3);
		c.prop("shelf_tools", 167.5, B + 2.2, 637.2, 90, 5);
		c.prop("drum", 166.9, B, 631.9, 0, 2);
		c.prop("canisters", 165.7, B, 631.7, 20, 1);
		c.prop("gauge_horn", 161.0, B + 2.6, 638.5, 180, 0);
		c.prop("gauge_paper", 160.0, B, 637.3, 0, 1);
		c.prop("crate_open", 161.6, B, 637.9, 180, 5);
		c.prop("stool", 163.7, B, 636.0, 0, 0);
		c.prop("tarp_heap", 159.2, B, 636.2, 90, 1);
		Building.run(c, "pipe", 2, net.minecraft.core.Direction.SOUTH, new int[][] {{158, B + 3, 631}, {165, B + 3, 631}});
		Building.run(c, "pipe", 5, net.minecraft.core.Direction.SOUTH, new int[][] {{158, B + 4, 631}, {167, B + 4, 631}});
		Building.run(c, "cable", 0, net.minecraft.core.Direction.NORTH, new int[][] {{158, B + 4, 638}, {167, B + 4, 638}});
		c.prop("fan_wall", 158.5, B + 2.6, 634.5, -90, 1);
		c.prop("pipe_up_4", 158.5, B, 632.5, -90, 5);
		days(c, 166.0, B + 0.6, 638.5, 180, 3);
		wakes(c, "gauge_lamp_off", "gauge_lamp", 162.5, B + 4, 635.5, 0, 0, 15);
		wakes(c, "gauge_lamp_off", "gauge_lamp", 166.0, B + 4, 634.0, 0, 0, 15);
		Building.light(c, 164.5, B + 2, 635.5, 8);
		Building.light(c, 159.5, B + 3, 636.5, 6);
		battery(c, 165.6, B + 1.8, 631.5, 0);
		battery(c, 162.4, B + 2.3, 638.5, 180);
	}

	private static void core(Canvas c) {
		double cx = 172.5;
		double cz = 626.5;
		wakes(c, "gauge_core", "gauge_core_on", cx, B, 622.95, 0, 0, 13);
		c.prop("chair_arm", cx, B, 625.1, 180, 0);
		int n = 0;

		for (double a : new double[] {-28, -8, 12, 32, 148, 168, 188, 208}) {
			double x = cx + Math.cos(Math.toRadians(a)) * 3.95;
			double z = cz + Math.sin(Math.toRadians(a)) * 3.95;
			wakes(c, "gauge_tape", "gauge_tape_on", x, B, z, (float) (90 + a), n++, 9);
		}

		wakes(c, "gauge_lamp_off", "gauge_lamp", cx, B + 4, 628.0, 0, 0, 14);
		Building.light(c, cx, B + 2, 624.5, 8);
		Building.light(c, cx - 2, B + 2, 627.5, 6);
		Building.light(c, cx + 2, B + 2, 627.5, 6);
		battery(c, 174.6, B + 2.4, 629.7, 150);
		// What he brought down to it over the years.
		c.prop("table_side", 174.0, B, 625.2, 0, 3);
		c.prop("gauge_cup", 173.9, B + 0.6, 625.1, 20, 0);
		c.prop("gauge_cup", 174.12, B + 0.6, 625.3, 20, 1);
		c.prop("drawings", 170.2, B + 1.1, 629.8, 205, 2);
		c.prop("kelp_pot", 170.1, B, 623.4, 30, 1);
		c.prop("books_stack", 171.1, B, 624.9, 60, 0);
		c.prop("rug_round", cx, B, 625.9, 0, 1);
		c.prop("gauge_paper", 174.7, B, 623.8, 100, 0);
		c.prop("gauge_paper", 171.3, B, 627.6, 10, 1);
		days(c, 172.5, B + 0.1, 632.5, 90, 0);
		days(c, 172.5, B + 0.1, 632.5, -90, 2);
	}

	private static void cellar(Canvas c) {
		c.prop("gauge_glass", 161.5, C, 635.0, -90, 0);
		c.prop("bench_wood", 164.7, C, 635.0, 90, 1);
		Building.light(c, 162.5, C + 1, 635.5, 8);
		Building.light(c, 162.5, C + 1, 633.0, 8);
		Building.light(c, 166.5, C + 2, 634.5, 5);
		c.prop("gauge_cup", 164.7, C + 0.46, 634.4, 30, 0);
		c.prop("toy_boat", 164.7, C + 0.46, 635.6, 100, 4);
		c.prop("gauge_horn", 164.5, C + 1.9, 638.5, 180, 0);
		battery(c, 167.5, C + 2.1, 633.2, 90);
		c.prop("shells", 162.3, C, 638.2, 0, 1);
		c.prop("shell_big", 166.9, C, 638.0, 150, 0);
		c.prop("buoys_hung", 166.4, C + 1.4, 631.5, 0, 1);
		c.prop("net_hung", 164.0, C + 1.4, 631.5, 0, 1);
		c.prop("barrel_open", 162.0, C, 631.7, 0, 0);
		wakes(c, "gauge_lamp_off", "gauge_lamp", 165.5, C + 3, 636.5, 0, 0, 13);
		sea(c);
	}

	/** What lives in the tank; it has made its own light all the time. */
	private static void sea(Canvas c) {
		int f = 28;

		for (int x = 150; x <= 159; x++) {
			for (int z = 629; z <= 640; z++) {
				double h = 0.6 + 1.6 * Math.pow((160 - x) / 10.0, 1.2) + Math.sin(x * 1.3 + z * 0.7) * 0.5;

				for (int y = f; y < f + h; y++) {
					c.set(x, y, z, com.phiro.sabercraft.planet.OsmaraBlocks.SEAFLOOR);
				}
			}
		}

		for (double[] p : new double[][] {{158.3, 633.2, 0}, {157.2, 637.6, 1}, {155.4, 634.6, 2}, {156.4, 630.6, 3}, {153.4, 636.8, 4}, {152.6, 632.4, 5}}) {
			c.prop("gauge_kelp", p[0], c.ground(p[0], p[1], 33), p[1], (float) (p[2] * 63), (int) p[2]);
		}

		for (double[] p : new double[][] {{158.6, 635.4, 0}, {157.4, 631.6, 1}, {156.6, 635.9, 2}, {158.4, 638.2, 3}, {154.6, 632.0, 1}}) {
			c.prop("gauge_coral", p[0], c.ground(p[0], p[1], 33), p[1], (float) (p[2] * 80), (int) p[2]);
		}

		c.prop("gauge_life", 156.2, 31.6, 633.4, -90, 0);
		c.prop("gauge_life", 157.2, 31.4, 636.2, -90, 1);
		c.prop("gauge_life", 153.4, 31.2, 634.2, -76, 3);
		c.prop("gauge_life", 150.4, 28.8, 635.0, -90, 2);

		// (Many small lights: never brighter than 8, but everywhere.)
		for (int x = 151; x <= 159; x += 2) {
			for (int z = 630; z <= 640; z += 2) {
				for (int y = 30; y <= 34; y += 2) {
					if (c.get(x, y, z) == Blocks.WATER.defaultBlockState()) {
						c.set(x, y, z, Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 8).setValue(BlockStateProperties.WATERLOGGED, true));
					}
				}
			}
		}
	}
}
