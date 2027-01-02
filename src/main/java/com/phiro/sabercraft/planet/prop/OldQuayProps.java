package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/** Phase 34: The props of one place only ({@link com.phiro.sabercraft.planet.area.OldQuay}). Names and collision; the client draws them ({@code client.planet.prop.OldQuayModels}). */
public final class OldQuayProps {
	/** Lamps and stoves that have a lit copy to be laid over the dead one: {@code lit_<name>}. */
	public static final String[] LIT = {"lamp_oil_hung", "lamp_table", "lamp_wall", "lamp_floor", "lantern_hung", "lantern", "candles", "stove_small", "stove_iron", "stove_tiled", "lamp_street"};

	private OldQuayProps() {
	}

	static void declare() {
		// Outside.
		PropType.declare("oq_gate", -2.5, 0, -0.1, 2.5, 3.3, 0.1);
		PropType.declare("oq_gate_open", -2.6, 0, -2.4, -2.35, 3.0, 0.1, 2.35, 0, -2.4, 2.6, 3.0, 0.1);
		PropType.declare("oq_gate_gifts");
		PropType.declare("oq_barrier");
		PropType.declare("oq_suitcase", -0.24, 0, -0.1, 0.24, 0.34, 0.1);
		PropType.declare("oq_lamp", -0.2, 0, -0.2, 0.2, 3.0, 0.2);
		PropType.declare("oq_lamp_off", -0.2, 0, -0.2, 0.2, 3.0, 0.2);
		PropType.declare("oq_board", -0.7, 0, -0.05, 0.7, 1.9, 0.1);
		PropType.declare("oq_boom_4");
		PropType.declare("oq_mist");
		PropType.declare("oq_papers");
		PropType.declare("oq_swing", -1.35, 0, -0.1, -1.15, 2.4, 0.1, 1.15, 0, -0.1, 1.35, 2.4, 0.1);

		// The Quay House.
		PropType.declare("oq_frame");
		PropType.declare("oq_hooks");
		PropType.declare("oq_boots");
		PropType.declare("oq_stove", -1.6, 0, -0.5, 1.6, 0.95, 0.45, -1.6, 0.95, -0.5, 1.6, 2.9, -0.2);
		PropType.declare("oq_stove_off", -1.6, 0, -0.5, 1.6, 0.95, 0.45, -1.6, 0.95, -0.5, 1.6, 2.9, -0.2);
		PropType.declare("oq_music_box");
		PropType.declare("oq_drawings");
		PropType.declare("oq_drawing_long");
		PropType.declare("oq_thing");
		PropType.declare("oq_hideout", -0.9, 0, -0.45, 0.9, 0.12, 0.4);
		PropType.declare("oq_blanket");
		PropType.declare("sleep_cover");
		PropType.declare("oq_slate");
		PropType.declare("oq_school_desk", -0.5, 0, -0.35, 0.5, 0.68, 0.1, -0.45, 0, 0.3, 0.45, 0.4, 0.55);
		PropType.declare("oq_wash", -1.4, 0, -0.5, 1.4, 0.72, 0.0);
		PropType.declare("oq_towels");
		PropType.declare("oq_drawer_desk", -0.8, 0, -0.38, 0.8, 0.78, 0.38);
		PropType.declare("oq_ray");
		PropType.declare("oq_telescope", -0.2, 0, -0.25, 0.2, 1.4, 0.2);

		for (String id : LIT) {
			PropType.declare("lit_" + id);
		}
	}
}
