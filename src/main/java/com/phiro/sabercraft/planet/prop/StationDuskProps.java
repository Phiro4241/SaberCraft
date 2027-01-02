package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/** Phase 34: The props of one place only ({@link com.phiro.sabercraft.planet.area.StationDusk}). Names and collision; the client draws them ({@code client.planet.prop.StationDuskModels}, {@code DuskRooms}). */
public final class StationDuskProps {
	private StationDuskProps() {
	}

	static void declare() {
		// The crown of antennas, the rope way, the machines.
		for (String id : new String[] {"dusk_needle", "dusk_ring", "dusk_rope_ladder", "dusk_core_column", "dusk_core_ring", "dusk_iris", "dusk_rail", "dusk_rail_cut", "dusk_anchor_rod", "dusk_cage_lid", "dusk_camera", "dusk_speaker",
				"dusk_slats"}) {
			PropType.declare(id);
		}

		PropType.declare("dusk_buttress", -1.1, 0, -1.2, 1.1, 0.9, 1.2, -1, 0.9, -1, 0.95, 1.6, 1);
		PropType.declare("dusk_tarp", -2.3, 0, -3.1, 2.3, 0.5, 3.1, -1.6, 0.5, -3.1, 1.6, 0.95, 3, -0.6, 0.95, -3.1, 0.6, 1.5, 2.4);
		PropType.declare("dusk_cabin",
				-1.1, 0, -1.5, 1.1, 0.95, 1.5, -1.1, 0.95, -1.5, -1.0, 3.2, 1.5, 1.0, 0.95, -1.5, 1.1, 3.2, 1.5, -1.0, 0.95, -1.5, 1.0, 1.4, -0.9,
				-1.1, 2.95, -1.5, 1.1, 3.2, 1.5);
		PropType.declare("dusk_pulley", -0.85, 0, -1.3, 0.55, 1.7, 1.3, -0.6, 1.7, -0.9, 0.6, 4.1, 0.85);
		PropType.declare("dusk_node", -0.5, 0, -0.5, 0.5, 2.4, 0.5);
		PropType.declare("dusk_node_off", -0.5, 0, -0.5, 0.5, 2.4, 0.5);
		PropType.declare("dusk_rod", -0.2, 0, -0.2, 0.2, 2.0, 0.2);
		PropType.declare("dusk_anchor", -0.62, 0, -0.62, 0.62, 1.5, 0.62);
		PropType.declare("dusk_anchor_cut", -0.62, 0, -0.62, 0.62, 1.3, 0.62);
		PropType.declare("dusk_cage", -1.9, 0, -0.55, 1.9, 6, 0.1);
		PropType.declare("dusk_terminal", -0.15, 0, -0.15, 0.15, 1.1, 0.15);
		PropType.declare("dusk_crate", -0.6, 0, -0.5, 0.6, 0.8, 0.5);
		PropType.declare("dusk_core", -0.4, 0, -0.4, 0.4, 0.1, 0.4, -0.3, 0.1, -0.3, 0.3, 1.0, 0.3);
		PropType.declare("dusk_release", -0.14, 0, -0.14, 0.14, 1.06, 0.14);
		PropType.declare("dusk_conduit", -0.8, 0, -0.12, 0.8, 4, 0.14);
		PropType.declare("dusk_shutter", -2, 0, -0.1, 2, 4, 0.1);

		// What stands in the rooms.
		PropType.declare("dusk_bed", -0.56, 0.3, -1.1, 0.56, 0.62, 1.1);
		PropType.declare("dusk_treatment", -0.45, 0, -0.5, 0.45, 0.62, 0.45);
		PropType.declare("dusk_sofa", -1.4, 0, -0.35, 1.4, 0.46, 0.4);
		PropType.declare("dusk_seat", -0.4, 0, -0.35, 0.4, 0.42, 0.35);
		PropType.declare("dusk_pouf", -0.32, 0, -0.32, 0.32, 0.42, 0.32);
		PropType.declare("dusk_low_table", -0.5, 0, -0.5, 0.5, 0.47, 0.5);
		PropType.declare("dusk_reception", -1.9, 0, -0.7, 1.9, 1.08, 0.3);
		PropType.declare("dusk_plant", -0.22, 0, -0.22, 0.22, 0.42, 0.22);
		PropType.declare("dusk_case", -0.58, 0, -0.58, 0.58, 3.0, 0.58);
		PropType.declare("dusk_tree", -0.12, 0, -0.12, 0.12, 2.0, 0.12);
		PropType.declare("dusk_lamp", -0.12, 0, -0.12, 0.12, 1.6, 0.12);
		PropType.declare("dusk_monitor", -0.12, 0, -0.12, 0.12, 1.3, 0.12);
		PropType.declare("dusk_wheelchair", -0.3, 0, -0.35, 0.3, 0.56, 0.4);
		PropType.declare("dusk_trolley", -0.45, 0, -0.28, 0.45, 0.88, 0.28);
		PropType.declare("dusk_bench", -1.4, 0, -0.35, 1.4, 0.75, 0.3, -1.5, 0.75, -0.4, 1.5, 0.95, 0.4);
		PropType.declare("dusk_tank", -0.72, 0, -0.72, 0.72, 3.1, 0.72);
		PropType.declare("dusk_drawers", -1, 0, -0.5, 1, 2.6, 0);
		PropType.declare("dusk_reading", -0.95, 0, -0.45, 0.95, 0.79, 0.45);
		PropType.declare("dusk_canteen", -1.4, 0.6, -0.5, 1.4, 0.75, 0.5, -1.2, 0, -0.3, 1.2, 0.1, 0.3, -0.95, 0.1, -0.1, -0.65, 0.6, 0.1, 0.65, 0.1, -0.1, 0.95, 0.6, 0.1);
		PropType.declare("dusk_chair", -0.22, 0, -0.22, 0.22, 0.45, 0.22);
		PropType.declare("dusk_counter", -1.5, 0, -0.5, 1.5, 0.94, 0.12);
		PropType.declare("dusk_pod", -1.15, 0, -0.5, 1.15, 2.4, 0.5);
		PropType.declare("dusk_lockers", -1, 0, -0.5, 1, 2.1, 0);
		PropType.declare("dusk_washer", -0.7, 0, -0.5, 0.7, 1.7, 0.42);
		PropType.declare("dusk_basket", -0.42, 0, -0.42, 0.42, 0.8, 0.42);
		PropType.declare("dusk_console", -1.45, 0, -0.35, 1.45, 0.8, 0.3);
		PropType.declare("dusk_model", -0.75, 0.65, -0.75, 0.75, 0.9, 0.75, -0.5, 0, -0.5, 0.5, 0.1, 0.5, -0.25, 0.1, -0.25, 0.25, 0.65, 0.25);
		PropType.declare("dusk_tea_table", -0.5, 0, -0.5, 0.5, 0.73, 0.5);
		PropType.declare("dusk_tea_chair", -0.45, 0, -0.42, 0.45, 0.52, 0.42);
		PropType.declare("dusk_toys", -1, 0, -0.45, 1, 0.42, -0.05);
		PropType.declare("dusk_kids_table", -0.6, 0, -0.6, 0.6, 0.49, 0.6);
		PropType.declare("dusk_rocker", -0.2, 0, -0.4, 0.2, 0.7, 0.4);
		PropType.declare("dusk_cot", -0.5, 0, -1, 0.5, 0.46, 1);

		for (String id : new String[] {"dusk_halo", "dusk_curtain", "dusk_bush", "dusk_ceiling", "dusk_ceiling_off", "dusk_ceiling_red", "dusk_sconce_red", "dusk_sconce", "dusk_sconce_off", "dusk_mural", "dusk_hands", "dusk_chart",
				"dusk_picto", "dusk_line", "dusk_line_arc", "dusk_slippers", "dusk_gowns", "dusk_sheets", "dusk_waves", "dusk_rug"}) {
			PropType.declare(id);
		}
	}
}
