package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/** Phase 34: The props of one place only ({@link com.phiro.sabercraft.planet.area.Gauge9}). Names and collision; the client draws them ({@code client.planet.prop.Gauge9Models}). */
public final class Gauge9Props {
	private Gauge9Props() {
	}

	static void declare() {
		// Outside.
		PropType.declare("gauge_mast");
		PropType.declare("gauge_lamp_top");
		PropType.declare("gauge_boat");
		PropType.declare("gauge_turret");
		PropType.declare("gauge_sign");
		PropType.declare("gauge_roof", -4.5, 0.0, -3.1, 4.5, 0.7, 3.1, -4.5, 0.7, -2.5, 4.5, 1.2, 2.5, -4.5, 1.2, -1.7, 4.5, 1.65, 1.7);
		PropType.declare("gauge_stake", -0.1, 0.0, -0.1, 0.1, 2.0, 0.1);
		PropType.declare("gauge_shelter", -0.45, 0.0, -0.35, 0.45, 1.85, 0.35);
		PropType.declare("gauge_blanket");
		PropType.declare("gauge_hatch");
		// The office, the shaft.
		PropType.declare("gauge_window");
		PropType.declare("gauge_chess", -0.62, 0.0, -0.42, 0.62, 0.76, 0.5);
		PropType.declare("gauge_recorder", -0.95, 0.0, -0.48, 0.95, 0.9, 0.3);
		PropType.declare("gauge_strokes");
		PropType.declare("gauge_cards", -1.0, 0.0, -0.5, 1.0, 2.4, -0.1);
		PropType.declare("gauge_cup");
		PropType.declare("gauge_paper");
		PropType.declare("gauge_tube");
		PropType.declare("gauge_horn");
		// Machines; _on: awake (overlay gauge.power).
		PropType.declare("gauge_board", -1.0, 0.0, -0.5, 1.0, 2.1, -0.3);
		PropType.declare("gauge_engine", -1.7, 0.0, -0.7, 1.8, 0.3, 0.7, -1.2, 0.3, -0.9, -0.8, 1.9, 0.9, -0.45, 0.3, -0.42, 1.65, 1.9, 0.42);
		PropType.declare("gauge_core", -1.5, 0.0, -0.5, 1.5, 3.2, 0.0, -1.4, 0.0, 0.0, 1.4, 0.75, 0.5);
		PropType.declare("gauge_core_on", -1.5, 0.0, -0.5, 1.5, 3.2, 0.0, -1.4, 0.0, 0.0, 1.4, 0.75, 0.5);
		PropType.declare("gauge_tape", -0.55, 0.0, -0.5, 0.55, 2.4, 0.18);
		PropType.declare("gauge_tape_on", -0.55, 0.0, -0.5, 0.55, 2.4, 0.18);
		PropType.declare("gauge_lamp");
		PropType.declare("gauge_lamp_off");
		PropType.declare("gauge_spark");
		PropType.declare("gauge_voice");
		// The cellar.
		PropType.declare("gauge_bulkhead");
		PropType.declare("gauge_glass");
		PropType.declare("gauge_kelp");
		PropType.declare("gauge_coral", -0.55, 0, -0.55, 0.55, 0.6, 0.55);
		PropType.declare("gauge_life");
	}
}
