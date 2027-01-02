package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/**
 * Phase 34: The props of the upper town and the House of Names ({@link com.phiro.sabercraft.planet.area.UpperTown}). Names and collision; the
 * client draws them ({@code client.planet.prop.UpperTownModels}, {@code NamesModels}). Rules as in {@link CommonProps}.
 */
public final class UpperTownProps {
	private UpperTownProps() {
	}

	static void declare() {
		// The great hull: pieces that know their place (HullPieces), only for the House of Names.
		PropType.declare("names_hull");
		PropType.declare("names_vault");
		PropType.declare("names_keel");
		PropType.declare("names_stern");
		PropType.declare("names_rudder", -0.3, 0.7, -2.8, 0.3, 3.4, -2.25, -0.35, 0.2, -2.25, 0.35, 4.9, -1, -0.35, 0, -1, 0.35, 5.6, 0.35);
		PropType.declare("names_beam");
		PropType.declare("names_window");
		// Its furniture.
		PropType.declare("names_panel");
		PropType.declare("names_board");
		PropType.declare("names_plaque");
		PropType.declare("names_lamps");
		PropType.declare("names_float");
		PropType.declare("names_wheel");
		PropType.declare("names_ship");
		PropType.declare("names_organ", -3.7, 0, -0.5, 3.7, 1.0, 0.25, -1.05, 0, 0.2, 1.05, 1.0, 0.75, -3.8, 1.0, -0.5, -1.7, 4.4, 0.1, 1.7, 1.0, -0.5, 3.8, 4.4, 0.1);
		PropType.declare("names_altar", -1.25, 0, -0.25, 1.2, 1.1, 0.95, -0.6, 0, -1.1, 0.6, 1.1, -0.3, -0.45, 1.1, -1, 0.45, 3.4, -0.25);
		PropType.declare("names_bench", -1.4, 0, -0.3, 1.4, 0.46, 0.25, -1.4, 0.46, -0.36, 1.4, 1.0, -0.24);
		PropType.declare("names_rose");
		PropType.declare("names_carving", -0.95, 0, -0.38, 0.95, 0.9, 0.36);

		// The town: gardens, school, hall.
		PropType.declare("salt_plant");
		PropType.declare("tamarisk", -0.2, 0, -0.2, 0.2, 1.4, 0.2);
		PropType.declare("anchor_great", -2.0, 0, -0.6, 2.0, 0.9, 0.6, -0.3, 0.9, -0.3, 0.3, 5.0, 0.3);
		PropType.declare("wind_bells", -1.15, 0, -0.12, -0.95, 2.9, 0.12, 0.95, 0, -0.12, 1.15, 2.9, 0.12);
		PropType.declare("swing", -1.3, 0, -0.5, -1.1, 1.9, 0.5, 1.1, 0, -0.5, 1.3, 1.9, 0.5, -1.3, 1.9, -0.25, -1.1, 2.6, 0.25, 1.1, 1.9, -0.25, 1.3, 2.6, 0.25);
		PropType.declare("school_desk", -0.6, 0, -0.1, 0.6, 0.62, 0.35, -0.6, 0, -0.55, 0.6, 0.36, -0.28);
		PropType.declare("slate_board", -1.15, 0, -0.1, 1.15, 1.9, 0.1);
		PropType.declare("globe_sea", -0.35, 0, -0.35, 0.35, 1.3, 0.35);
		PropType.declare("chalk_ground");
		PropType.declare("tide_clock");
		PropType.declare("crest_banner");
		PropType.declare("covered_chair", -0.4, 0, -0.4, 0.4, 0.6, 0.4, -0.4, 0.6, -0.4, 0.4, 1.05, -0.05);
		PropType.declare("covered_big", -1.1, 0, -0.5, 1.1, 1.2, 0.5);
		PropType.declare("upper_telescope", -0.2, 0, -0.2, 0.2, 1.5, 0.2);
		PropType.declare("well_gear", -1.1, 0, -0.15, -0.9, 2.0, 0.15, 0.9, 0, -0.15, 1.1, 2.0, 0.15);
		PropType.declare("sign_scratch");
		PropType.declare("glass_panel");
		PropType.declare("ribbons");
	}
}
