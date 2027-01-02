package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/**
 * Phase 34: The props of the farms and the ship cemetery ({@link com.phiro.sabercraft.planet.area.Highlands}). Names and collision; the client
 * draws them ({@code client.planet.prop.HighlandsModels}). Rules as in {@link CommonProps}.
 */
public final class HighlandsProps {
	private HighlandsProps() {
	}

	static void declare() {
		// The cemetery.
		PropType.declare("grave_bow", -0.65, 0, -1.1, 0.65, 0.45, 0.5, -0.55, 0.5, -0.6, 0.55, 1.2, 0.15)
				.form(8, 1, -0.75, 0, -0.8, 0.75, 0.5, 0.5, -0.55, 0.5, -0.3, 0.55, 1.55, 0.5)
				.form(8, 2, -0.7, 0, -0.9, 0.7, 1.05, 0.5)
				.form(8, 3, -0.7, 0, -0.9, 0.7, 0.6, 0.6, -0.4, 0.6, 0, 0.4, 1.1, 0.7)
				.form(8, 4, -0.75, 0, -0.9, 0.75, 0.4, 0.45, -0.35, 0.45, -0.5, 0.7, 1.7, -0.1)
				.form(8, 5, -0.65, 0, -0.8, 0.7, 0.4, 0.5, -0.5, 0.45, -0.2, 0.5, 0.9, 0.4)
				.form(8, 6, -0.7, 0, -1, 0.75, 0.35, 0.45, -0.6, 0.35, -0.9, 0.7, 0.95, -0.35, -0.15, 0.95, -0.35, 0.15, 2.1, 0.45)
				.form(8, 7, -0.7, 0, -0.9, 0.7, 0.5, 0.05, -0.55, 0, 0.05, 0.55, 1.2, 0.55);
		PropType.declare("grave_flowers");
		PropType.declare("grave_lamp", -0.16, 0, -0.16, 0.16, 0.5, 0.16);
		PropType.declare("grave_mound");
		// Trees bent by the wind (all lean to +x).
		PropType.declare("tree_old", -0.6, 0, -0.55, 0.7, 2.0, 0.55, 0.2, 2.0, -0.45, 1.6, 3.2, 0.45, 1.2, 3.2, -0.4, 2.8, 4.4, 0.4);
		PropType.declare("tree_wind", -0.2, 0, -0.25, 0.3, 1.2, 0.25, 0.1, 1.2, -0.2, 0.55, 1.7, 0.2, 0.5, 1.7, -0.2, 0.9, 2.4, 0.2);
		// The farms.
		PropType.declare("crop");
		PropType.declare("crop_kale");
		PropType.declare("sheaf", -0.35, 0, -0.35, 0.35, 0.95, 0.35);
		PropType.declare("hay_stack", -1.2, 0, -1.2, 1.2, 1.5, 1.2);
		PropType.declare("hay_bale", -0.55, 0, -0.42, 0.55, 0.84, 0.42);
		PropType.declare("kelp_rack", -2.1, 0, -0.15, -1.9, 2.7, 0.15, 1.9, 0, -0.15, 2.1, 2.7, 0.15);
		PropType.declare("kelp_line");
		PropType.declare("drystone_2", -1.0, 0, -0.32, 1.0, 1.0, 0.32);
		PropType.declare("drystone_4", -2.0, 0, -0.32, 2.0, 1.0, 0.32);
		PropType.declare("drystone_fallen", -1.0, 0, -0.32, 0.0, 0.8, 0.32, 0.0, 0, -0.4, 1.0, 0.4, 0.5);
		PropType.declare("stile",
				-0.5, 0, -0.95, 0.5, 0.35, -0.6, -0.5, 0, -0.6, 0.5, 0.7, -0.28, -0.5, 0, -0.28, 0.5, 1.0, 0.28, -0.5, 0, 0.28, 0.5, 0.7, 0.6,
				-0.5, 0, 0.6, 0.5, 0.35, 0.95);
		PropType.declare("trough", -0.95, 0, -0.35, 0.95, 0.55, 0.35);
		PropType.declare("feed_rack", -0.95, 0, -0.35, 0.95, 1.2, 0.35);
		PropType.declare("scarecrow", -0.25, 0, -0.25, 0.25, 1.9, 0.25);
		PropType.declare("mill_mast", -0.35, 0, -0.35, 0.35, 5.0, 0.35);
		PropType.declare("cart_hay", -0.9, 0, -0.65, 0.9, 0.4, 0.45, -0.9, 0.4, -1.15, 0.9, 0.65, 1.3, -0.9, 0.65, -1.3, 0.9, 1.5, 1.05);
		PropType.declare("plough", -0.4, 0, -0.35, 0.4, 0.25, 0.7, -0.12, 0.25, -0.5, 0.15, 0.6, 0.7);
		PropType.declare("turf_edge");
		PropType.declare("star_stone", -0.6, 0, -0.25, 0.6, 1.8, 0.25);
		PropType.declare("dew_basin", -0.8, 0, -0.8, 0.8, 0.7, 0.8);
		PropType.declare("gate_field", -1.0, 0, -0.08, 1.0, 1.0, 0.08);
	}
}
