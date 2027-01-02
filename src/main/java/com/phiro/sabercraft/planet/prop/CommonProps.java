package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/**
 * Phase 34: Props used everywhere: crates, barrels, lamps, pipes, cables, signs, fences, machines. Names
 * and collision; the client draws them ({@code client.planet.prop.CommonModels}).
 *
 * <p>How they are placed: the origin is the foot's middle, the front looks to +z. What hangs on a wall has
 * its back at z = -0.5 (so it stands in the middle of the cell before the wall, turned away from it) and
 * reaches from the origin's height up about a block. {@code *_hung} things hang from the ceiling: the
 * origin is the floor of the cell right under it. {@code *_off} is the same lamp gone out. {@code span_*}
 * things run between two points: see {@link #span}.
 */
public final class CommonProps {
	private CommonProps() {
	}

	/**
	 * The variant of a {@code span_*} prop: it is placed at the middle between two points, turned so that its
	 * +x end lies at the second one; {@code length} on the level (0 to 15.8), {@code rise} how much higher the second point is
	 * (-8 to 7.9), {@code style} 0 to 15. {@code Building.span} does all of that.
	 */
	public static int span(double length, double rise, int style) {
		int l = Math.clamp(Math.round(length * 16.0), 0, 255);
		int h = Math.clamp(Math.round(rise * 16.0) + 128, 0, 255);
		return style & 15 | l << 4 | h << 12;
	}

	public static double spanLength(int variant) {
		return (variant >> 4 & 255) / 16.0;
	}

	public static double spanRise(int variant) {
		return ((variant >> 12 & 255) - 128) / 16.0;
	}

	public static int spanStyle(int variant) {
		return variant & 15;
	}

	static void declare() {
		// Crates, barrels, sacks.
		PropType.declare("crate_wood", -0.46, 0, -0.44, 0.46, 0.86, 0.44);
		PropType.declare("crate_small", -0.31, 0, -0.23, 0.31, 0.45, 0.23);
		PropType.declare("crate_open", -0.46, 0, -0.36, 0.46, 0.6, 0.36);
		PropType.declare("crate_stack", -0.97, 0, -0.47, 1.0, 0.86, 0.47, -0.88, 0.86, -0.45, 0.05, 1.6, 0.45);
		PropType.declare("crate_metal", -0.5, 0, -0.37, 0.5, 0.76, 0.37);
		PropType.declare("crate_long", -0.92, 0, -0.28, 0.92, 0.46, 0.28);
		PropType.declare("crate_imperial", -0.5, 0, -0.5, 0.5, 0.9, 0.5);
		PropType.declare("barrel", -0.36, 0, -0.36, 0.36, 0.96, 0.36);
		PropType.declare("barrel_open", -0.36, 0, -0.36, 0.36, 0.94, 0.36);
		PropType.declare("barrel_lying", -0.48, 0, -0.38, 0.48, 0.8, 0.38);
		PropType.declare("drum", -0.31, 0, -0.31, 0.31, 0.94, 0.31);
		PropType.declare("sacks", -0.7, 0, -0.25, 0.7, 0.45, 0.3);
		PropType.declare("sack_open", -0.28, 0, -0.28, 0.28, 0.5, 0.28);
		PropType.declare("canisters", -0.4, 0, -0.12, 0.4, 0.42, 0.12);
		PropType.declare("gas_bottles", -0.5, 0, -0.2, 0.5, 1.2, 0.15);
		PropType.declare("tarp_heap", -0.8, 0, -0.65, 0.8, 0.8, 0.65);
		PropType.declare("rope_coil", -0.36, 0, -0.36, 0.36, 0.18, 0.36);
		PropType.declare("chain_pile");
		PropType.declare("chain_hung");
		PropType.declare("bucket", -0.16, 0, -0.16, 0.16, 0.3, 0.16);
		PropType.declare("broom");
		PropType.declare("tool_rack");
		PropType.declare("workbench", -1.0, 0, -0.4, 1.0, 0.92, 0.4);
		PropType.declare("handcart", -0.6, 0, -0.6, 0.6, 0.8, 0.7, -0.5, 0.5, -0.8, 0.5, 0.8, -0.6);
		PropType.declare("ladder_leaning");
		PropType.declare("rungs_2");

		// Benches: one sits at 0.46.
		PropType.declare("bench_wood", -0.9, 0, -0.22, 0.9, 0.46, 0.22);
		PropType.declare("bench_iron", -0.85, 0, -0.26, 0.85, 0.46, 0.28, -0.85, 0.46, -0.34, 0.85, 0.95, -0.2);
		PropType.declare("bench_stone", -0.8, 0, -0.22, 0.8, 0.46, 0.22);

		// Lamps, lit and gone out.
		for (String off : new String[] {"", "_off"}) {
			PropType.declare("lamp_street" + off, -0.16, 0, -0.16, 0.16, 3.0, 0.16);
			PropType.declare("lamp_double" + off, -0.16, 0, -0.16, 0.16, 3.3, 0.16);
			PropType.declare("lamp_crook" + off, -0.15, 0, -0.15, 0.15, 2.6, 0.15);
			PropType.declare("lamp_wall" + off);
			PropType.declare("lamp_cage" + off);
			PropType.declare("lantern" + off);
			PropType.declare("lantern_hung" + off);
			PropType.declare("span_lights" + off);
		}

		// Between two points.
		PropType.declare("line_post", -0.08, 0, -0.08, 0.08, 1.6, 0.08);
		PropType.declare("span_rope");
		PropType.declare("span_cable");
		PropType.declare("span_flags");
		PropType.declare("span_laundry");
		PropType.declare("span_nets");
		PropType.declare("span_pipe");

		// Signs, cloth.
		PropType.declare("sign_hanging");
		PropType.declare("sign_board");
		PropType.declare("sign_post", -0.1, 0, -0.1, 0.1, 2.5, 0.1);
		PropType.declare("poster");
		PropType.declare("notices");
		PropType.declare("holo_billboard", -1, 0, -0.25, 1, 0.35, 0.25, -1, 0.35, -0.12, 1, 2.8, 0.12);
		PropType.declare("banner");
		PropType.declare("flag_pole", -0.08, 0, -0.08, 0.08, 4.3, 0.08);
		PropType.declare("wind_sock", -0.08, 0, -0.08, 0.08, 3.2, 0.08);
		PropType.declare("weather_vane");
		PropType.declare("awning_2");
		PropType.declare("awning_3");
		PropType.declare("awning_4");
		PropType.declare("airer", -0.6, 0, -0.3, 0.6, 1.1, 0.3);

		// Pipes, cables, machines.
		for (int n : new int[] {1, 2, 4}) {
			PropType.declare("pipe_" + n);
			PropType.declare("pipe_up_" + n);
			PropType.declare("cable_" + n);
			PropType.declare("cable_up_" + n);
		}

		PropType.declare("pipe_bend");
		PropType.declare("pipe_valve");
		PropType.declare("junction_box");
		PropType.declare("vent_wall");
		PropType.declare("vent_roof", -0.3, 0, -0.3, 0.3, 0.8, 0.3);
		PropType.declare("exhaust", -0.15, 0, -0.15, 0.15, 2.3, 0.15);
		PropType.declare("fan_wall");
		PropType.declare("air_unit", -0.6, 0, -0.38, 0.6, 0.88, 0.38);
		PropType.declare("generator", -0.95, 0, -0.42, 0.95, 1.05, 0.42);
		PropType.declare("machine_block", -0.5, 0, -0.45, 0.5, 0.95, 0.47);
		PropType.declare("machine_tall", -0.48, 0, -0.48, 0.48, 1.95, 0.42);
		PropType.declare("console", -0.82, 0, -0.46, 0.82, 0.8, 0.36, -0.82, 0.8, -0.46, 0.82, 1.4, -0.24);
		PropType.declare("antenna", -0.3, 0, -0.3, 0.3, 5, 0.3)
				.form(2, 1, -0.1, 0, -0.1, 0.1, 3, 0.1);
		PropType.declare("dish", -0.2, 0, -0.2, 0.2, 1.1, 0.2, -0.5, 1.1, -0.05, 0.5, 1.6, 0.5)
				.form(3, 2, -0.15, 0, -0.15, 0.15, 0.9, 0.15);
		PropType.declare("power_pole", -0.15, 0, -0.15, 0.15, 5.9, 0.15);
		PropType.declare("water_tank", -0.9, 0, -0.9, -0.7, 1.9, -0.7, 0.7, 0, -0.9, 0.9, 1.9, -0.7, -0.9, 0, 0.7, -0.7, 1.9, 0.9, 0.7, 0, 0.7, 0.9, 1.9, 0.9,
				-0.85, 1.9, -0.85, 0.85, 3.6, 0.85);
		PropType.declare("scrap_heap", -0.7, 0, -0.6, 0.7, 0.45, 0.6);
		PropType.declare("scrap_big", -1.6, 0, -1.3, 1.6, 0.6, 1.3, -0.9, 0.6, -0.8, 0.9, 1.2, 0.8);

		// Outdoors.
		PropType.declare("tuft");
		PropType.declare("tuft_flower");
		PropType.declare("shrub_dry");
		PropType.declare("vines_wall");
		PropType.declare("vines_hung");
		PropType.declare("kelp_pot", -0.24, 0, -0.24, 0.24, 0.35, 0.24);
		PropType.declare("planter", -0.66, 0, -0.24, 0.66, 0.37, 0.24);
		PropType.declare("lichen");
		PropType.declare("rock_small", -0.3, 0, -0.28, 0.3, 0.32, 0.28);
		PropType.declare("rock_cluster", -0.8, 0, -0.8, 0.8, 0.55, 0.8);
		PropType.declare("rock_big", -1.05, 0, -0.85, 1.3, 1.1, 0.85, -0.7, 1.1, -0.6, 0.7, 1.6, 0.6);
		PropType.declare("rubble", -0.6, 0, -0.5, 0.6, 0.3, 0.5);
		PropType.declare("rubble_big", -1.4, 0, -1.1, 1.4, 0.45, 1.1, -0.8, 0.45, -0.7, 0.8, 0.85, 0.7);
		PropType.declare("salt_heap", -0.8, 0, -0.8, 0.8, 0.45, 0.8);
		PropType.declare("driftwood");
		PropType.declare("driftwood_big", -1.7, 0, -0.25, 2.0, 0.48, 0.25);
		PropType.declare("bones");
		PropType.declare("bone_rib", -0.2, 0, -0.4, 0.2, 2.6, 0.2);
		PropType.declare("skull", -0.45, 0, -0.55, 0.45, 0.8, 0.7);
		PropType.declare("shells");
		PropType.declare("shell_big", -0.6, 0, -0.4, 0.6, 0.35, 0.45, -0.5, 0.35, -0.35, 0.45, 0.6, 0);
		PropType.declare("campfire", -0.5, 0, -0.5, 0.5, 0.16, 0.5);
		PropType.declare("campfire_off", -0.5, 0, -0.5, 0.5, 0.16, 0.5);
		PropType.declare("tent", -1.15, 0, -1.3, -0.85, 0.5, 1.3, 0.85, 0, -1.3, 1.15, 0.5, 1.3, -1.0, 0, -1.4, 1.0, 1.5, -1.25);
		PropType.declare("bedroll");
		PropType.declare("cairn", -0.45, 0, -0.4, 0.45, 0.75, 0.4, -0.3, 0.75, -0.3, 0.3, 1.2, 0.35);
		PropType.declare("cairn_lamp", -0.45, 0, -0.4, 0.45, 1, 0.4, -0.3, 1, -0.25, 0.35, 1.8, 0.2);
		PropType.declare("cairn_lamp_off", -0.45, 0, -0.4, 0.45, 1, 0.4, -0.3, 1, -0.25, 0.35, 1.8, 0.2);
	}
}
