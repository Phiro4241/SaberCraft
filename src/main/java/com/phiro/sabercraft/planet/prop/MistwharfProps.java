package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/** Phase 34: The props of one place only ({@link com.phiro.sabercraft.planet.area.Mistwharf}). Names and collision; the client draws them ({@code client.planet.prop.MistwharfModels}). */
public final class MistwharfProps {
	private MistwharfProps() {
	}

	/** The height of the slide's bottom over the floor, {@code t} from its top (0) to its end (1): the look and the boxes agree on it. */
	public static double slide(double t) {
		return 0.14 + 3.86 * Math.pow(1.0 - t, 1.3);
	}

	static void declare() {
		// Rails of driftwood and rope, 1, 2 or 4 long, standing in the cell outside the boards (the boards lie to -z).
		for (int n : new int[] {1, 2, 4}) {
			PropType.declare("mist_rail_" + n, -n / 2.0, 0, -0.46, n / 2.0, 1.0, -0.34);
		}

		// A rope bridge between two points (variant: CommonProps.span); what one walks on is laid by MistKit.bridge.
		PropType.declare("mist_bridge");
		// The families' lanterns (variant & 7: the colour): on a cord, on a crooked pole, on a wall, on a pole's top.
		PropType.declare("mist_lamp_hung");
		PropType.declare("mist_lamp_pole", -0.08, 0, -0.08, 0.08, 2.6, 0.08);
		PropType.declare("mist_lamp_wall");
		PropType.declare("mist_lamp_post");
		// Hung from a deck's edge down to the fog (variant >> 3: how deep, in quarter blocks).
		PropType.declare("mist_lamp_deep");
		// The nets that comb the fog: 8 wide between two masts, 7 high; what hangs from their feet, 7 deep; a gutter with its drops.
		PropType.declare("mist_net_tall");
		PropType.declare("mist_net_deep");
		PropType.declare("mist_net_dry");
		PropType.declare("mist_gutter_4");
		PropType.declare("mist_fog_funnel", -0.3, 0, -0.3, 0.3, 1.0, 0.3);
		// Boats (variant & 7: the paint; + 8: afloat, its lamp lit) and what they hang on.
		PropType.declare("mist_boat", -0.95, -0.3, -2.85, 0.95, 0.335, 1.9, -1.15, 0.335, -2.9, -0.95, 0.9, 1.6, 0.95, 0.335, -2.9, 1.15, 0.9, 1.6);
		PropType.declare("mist_davit", -0.12, 0, -0.12, 0.12, 3.2, 0.12);
		// Sails spread as a roof, 6 x 6 and 4 x 4, four corners on ropes.
		// (variant & 7: the cloth, variant >> 3: how long its poles are, in quarter blocks.)
		PropType.declare("mist_sail_6");
		PropType.declare("mist_sail_4");
		PropType.declare("mist_lift", -2, -0.2, -2, 2, 0, 2);
		PropType.declare("mist_lift_ropes");
		PropType.declare("mist_rope_4");
		PropType.declare("mist_brace");
		PropType.declare("mist_pulley");
		// The old ship's own: bowsprit, stern lantern, yard with its furled sail, shrouds, the hold's hatch cover.
		PropType.declare("mist_bowsprit");
		PropType.declare("mist_stern_lamp");
		PropType.declare("mist_yard");
		PropType.declare("mist_shroud");
		PropType.declare("mist_hatch", -0.45, 0, -0.1, 0.45, 0.9, 0.1);
		// Work and home.
		PropType.declare("mist_float_bench", -0.95, 0, -0.42, 0.95, 0.9, 0.42);
		PropType.declare("mist_floats");
		PropType.declare("mist_fish_row");
		PropType.declare("mist_nights", -0.95, 0, -0.5, 0.95, 2.4, -0.1);
		PropType.declare("mist_chart_table", -1.25, 0, -0.7, 1.25, 0.82, 0.7);
		PropType.declare("mist_logs", -0.85, 0, -0.5, 0.85, 2.0, -0.14);
		PropType.declare("mist_school", -0.95, 0, -3.3, 0.95, 0.4, 2.9, -1.2, 0.4, -3.3, -0.98, 1.0, 2.6, 0.98, 0.4, -3.3, 1.2, 1.0, 0.0, 0.98, 0.4, 1.2, 1.2, 1.0, 2.6);
		PropType.declare("mist_shrine", -0.9, 0, -0.45, 0.9, 0.75, 0.4, -0.9, 0.75, -0.35, 0.9, 1.8, -0.05);
		PropType.declare("mist_float_candles");
		PropType.declare("mist_kids_hut", -0.8, 0, -0.75, 0.8, 0.12, 0.8, -0.8, 0.12, -0.75, -0.7, 1.4, 0.7, 0.7, 0.12, -0.75, 0.8, 1.4, 0.7, -0.8, 0.12, -0.75, 0.8, 1.4, -0.65);
		PropType.declare("mist_kids_boat", -0.45, 0, -1.0, 0.45, 0.35, 1.0);
		PropType.declare("mist_board");
		// The square's own: every family's lantern on an old ship's wheel, a bench round its foot; the children's slide (its boxes: Village).
		PropType.declare("mist_lantern_tree", -0.2, 0, -0.2, 0.2, 5.8, 0.2, -1.2, 0, -0.9, 1.2, 0.45, 0.9, -0.9, 0, -1.2, 0.9, 0.45, 1.2);
		PropType.declare("mist_slide");
		// Stairs of a flight in the air need no props; stakes for ropes do: a slanting pole, variant >> 3: its length in quarter blocks.
		PropType.declare("mist_stake");
	}
}
