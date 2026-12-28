package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/** Phase 34: The props of one place only ({@link com.phiro.sabercraft.planet.area.Wilds}). Names and collision; the client draws them ({@code client.planet.prop.WildsModels}). */
public final class WildsProps {
	private WildsProps() {
	}

	static void declare() {
		// What grows, grew once, lies about: mostly to walk through (thousands of them; none may stop a speeder).
		for (String id : new String[] {"w_meadow", "w_tuft", "w_violet", "w_reeds", "w_thorn", "w_fan", "w_lily", "w_lying", "w_drift"}) {
			PropType.declare(id);
		}

		PropType.declare("w_tree_dead", -0.25, 0, -0.25, 0.3, 1.8, 0.25)
				.form(3, 1, -0.5, 0, -0.4, 0.4, 0.35, 0.45, 0.1, 0.35, -0.3, 0.7, 1.15, 0.25, 0.6, 1.2, -0.3, 1.5, 1.85, 0.1)
				.form(3, 2, -0.3, 0, -0.3, 0.45, 1.65, 0.3);
		PropType.declare("w_tree_fallen", -1.6, 0, -0.3, 1.6, 0.6, 0.35);
		PropType.declare("w_tree_salt", -0.2, 0, -0.2, 0.25, 1.6, 0.2);
		PropType.declare("w_kelp", -0.25, 0, -0.2, 0.25, 0.8, 0.2, 0.05, 0.8, -0.2, 0.45, 1.7, 0.2)
				.form(3, 2, -0.2, 0, -0.2, 0.4, 0.9, 0.2);
		PropType.declare("w_coral", -0.75, 0, -0.7, 0.75, 0.65, 0.75, -0.55, 0.65, -0.5, 0.55, 0.9, 0.5)
				.form(5, 1, -0.4, 0, -0.4, 0.4, 0.9, 0.4)
				.form(5, 2, -0.25, 0, -0.25, 0.25, 0.4, 0.3, -0.6, 0.4, -0.55, 0.6, 1, 0.6)
				.form(5, 3, -0.5, 0, -0.45, 0.5, 1.05, 0.5, -0.3, 1.05, -0.25, 0.35, 1.6, 0.3)
				.form(5, 4, -0.85, 0, -0.2, -0.15, 0.5, 0.6, 0.35, 0, -0.65, 0.9, 0.4, 0);
		PropType.declare("w_coral_big", -0.65, 0, -0.55, 0.6, 1.8, 0.6, -1.85, 1.1, -0.3, 0.3, 1.6, 2, -1.95, 1.9, -2.05, 2.25, 2.25, 2.1)
				.form(3, 1, -1.5, 0, -1.4, 1.5, 1.3, 1.5, -1, 1.3, -0.95, 1, 1.85, 0.95)
				.form(3, 2, -0.6, 0, -0.5, 0.65, 0.7, 0.65, -1, 0.7, -0.9, 1.15, 1.2, 1.1);
		PropType.declare("w_stones", -0.6, 0, -0.5, 0.6, 0.45, 0.6);
		PropType.declare("w_boulder", -1.2, 0, -1, 1.25, 0.8, 1.1, -1.1, 0.8, -0.95, 1.1, 1.55, 0.95);
		// Along the ways.
		PropType.declare("w_pole", -0.12, 0, -0.12, 0.12, 2.8, 0.12);
		PropType.declare("w_pole_lamp", -0.12, 0, -0.12, 0.12, 3.3, 0.12);
		PropType.declare("w_post", -0.12, 0, -0.12, 0.12, 3.0, 0.12);
		PropType.declare("w_sign");
		PropType.declare("w_milestone", -0.28, 0, -0.13, 0.28, 0.85, 0.13);
		PropType.declare("w_shrine", -0.5, 0, -0.5, 0.5, 1.9, 0.0);
		PropType.declare("w_boat_up", -0.75, 0, -0.9, 0.75, 2.35, -0.5, -0.4, 2.4, -0.8, 0.4, 3.3, -0.4, -0.95, 0, -0.5, -0.75, 1.9, -0.05, 0.75, 0, -0.5, 0.95, 1.9, -0.05);
		PropType.declare("w_race_pole", -0.1, 0, -0.1, 0.1, 3.4, 0.1);
		PropType.declare("w_race_turn", -1.3, 0, -0.06, 1.3, 1.6, 0.1);
		PropType.declare("w_race_chevron", -0.95, 0, -0.06, 0.95, 2.0, 0.1);
		PropType.declare("w_race_rope");
		PropType.declare("w_race_stake");
		PropType.declare("w_warning", -0.08, 0, -0.08, 0.08, 2.0, 0.1);
		PropType.declare("w_timetable", -0.7, 0, -0.05, 0.7, 2.2, 0.05);
		// Wreckage.
		PropType.declare("w_tie_ball", -1.35, 0, -1.3, 1.35, 1.7, 1.3);
		PropType.declare("w_tie_wing", -1.5, 0, -0.6, 1.35, 0.5, 0.85, -2.1, 0.5, -0.4, 1.85, 2.15, 0.05, -1.75, 2.2, 0, 2.1, 3.65, 0.35, -1.25, 3.7, 0.3, 1.55, 4.4, 0.65)
				.form(2, 1,
						-1.6, 0, -0.9, 1.05, 0.55, 0.85, -0.4, 0.6, -0.65, 2.3, 1.35, -0.2, -0.6, 1.35, -0.25, 2.35, 2.35, 0.3, -1.1, 2.6, 0.25, 1.55, 3.3, 0.8,
						-1.8, 3.35, 0.65, 0.75, 4.15, 1.15);
		PropType.declare("w_pod",
				-1.45, 0, -2.2, -0.95, 2.2, 1.6, 0.95, 0, -2.2, 1.45, 2.2, 1.6, -0.95, 0, -2.2, 0.95, 2.2, -1.6, -0.95, 0, -1.6, 0.95, 0.13, 1.6,
				-0.95, 0.13, -1.6, 0.1, 0.55, 0.45, -1.0, 2.3, -2.0, 1.0, 2.55, 1.6);
		PropType.declare("w_coldbox", -0.45, 0, -0.4, 0.45, 1.7, 0.44);
		// Made to be there.
		PropType.declare("w_organ", -2.4, 0, -0.35, 2.4, 2.6, 0.5)
				.form(2, 1, -1.35, 0, -0.32, 1.35, 1.5, 0.5, 0, 1.5, -0.2, 1.25, 2.3, 0.5);
		PropType.declare("w_seven");
		PropType.declare("w_hours", -0.45, 0, -0.25, 0.45, 1.7, 0.25);
		PropType.declare("w_rope_swing");
		PropType.declare("w_birdhouse", -0.1, 0, -0.1, 0.1, 1.8, 0.1);
		PropType.declare("w_sledge", -0.85, 0, -1.6, 0.85, 0.6, 1.7);
		PropType.declare("w_glass", -0.6, 0, -0.3, 0.6, 0.4, 0.4, -0.4, 0.4, 0, 0.4, 0.9, 0.5);
		PropType.declare("w_saltfall");
		PropType.declare("w_tiny", -0.8, 0, -0.15, 0.8, 0.35, 0.15);
		PropType.declare("w_link", -0.75, 0, -1.05, -0.35, 0.5, 1, 0.35, 0, -1.05, 0.75, 0.5, 1.1, -0.35, 0, -1.1, 0.35, 0.5, -0.7, -0.35, 0, 0.7, 0.35, 0.5, 1.1)
				.form(2, 1, -0.7, 0, -0.25, -0.35, 1.9, 0.25, 0.35, 0, -0.25, 0.7, 1.9, 0.25, -0.35, 1.5, -0.25, 0.35, 2, 0.25, -0.35, 0, -0.1, 0.35, 0.25, 0.2);
		PropType.declare("w_tripod", -0.2, 0.75, -0.2, 0.2, 1.6, 0.2);
		PropType.declare("w_barrier",
				-4.2, 0, -0.2, -3.8, 7.4, 0.2, 3.8, 0, -0.2, 4.2, 7.4, 0.2, -3.8, 1.1, 0.1, 3.8, 2, 0.4, -3.8, 2, 0.15, -2.8, 5, 0.5,
				-2.8, 2, 0.35, -1.8, 5, 0.7, 1.8, 2, 0.35, 2.8, 5, 0.7, 2.8, 2, 0.15, 3.8, 5, 0.5, -1.8, 2, 0.5, 1.8, 5, 0.85);
		PropType.declare("w_kite");
		PropType.declare("w_target");
		PropType.declare("w_jars", -0.3, 0, -0.3, 0.3, 0.6, 0.3);
		PropType.declare("w_buoy", -0.75, 0, -0.75, 0.75, 1.2, 0.75, -0.4, 1.2, -0.4, 0.6, 1.75, 0.4);
	}
}
