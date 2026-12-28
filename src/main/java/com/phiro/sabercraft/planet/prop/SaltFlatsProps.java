package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/** Phase 34: The props of one place only ({@link com.phiro.sabercraft.planet.area.SaltFlats}). Names and collision; the client draws them ({@code client.planet.prop.SaltFlatsModels}). */
public final class SaltFlatsProps {
	private SaltFlatsProps() {
	}

	static void declare() {
		// The great wreck (placed unturned: they are drawn where area.flats.Ship says).
		PropType.declare("wreck_skin");
		PropType.declare("wreck_frame");
		PropType.declare("wreck_bay");
		PropType.declare("wreck_panel");
		// What is in it (placed by area.flats.WreckRooms in the ship's own axes: variant = number x 4 + part).
		for (String id : new String[] {"wreck_thing", "wreck_seats", "wreck_mugs", "wreck_galley", "wreck_core", "wreck_bridge", "wreck_hooks", "wreck_sheet", "wreck_ladder", "wreck_rail",
				"wreck_boat", "wreck_engine", "wreck_bell", "wreck_bench", "wreck_lamp", "wreck_mark", "wreck_cables", "wreck_transom"}) {
			PropType.declare(id);
		}

		// What salt does.
		PropType.declare("flats_slabs", -1.3, 0, -0.35, 1.3, 0.6, 0.35);
		PropType.declare("flats_crystals", -0.5, 0, -0.45, 0.5, 0.4, 0.45, -0.2, 0.4, -0.2, 0.2, 1.1, 0.15);
		PropType.declare("flats_drip");
		// What people left or work with.
		PropType.declare("flats_float", -0.25, 0.0, -0.25, 0.25, 1.0, 0.25);
		PropType.declare("flats_pump", -1.35, 0.0, -1.35, -0.95, 1.6, -0.95, 0.95, 0.0, -1.35, 1.35, 1.6, -0.95, -1.35, 0.0, 0.95, -0.95, 1.6, 1.35, 0.95, 0.0, 0.95, 1.35, 1.6, 1.35, -0.3, 0.0,
				-0.3, 0.3, 1.3, 0.3);
		PropType.declare("flats_well", -0.95, 0.0, -0.95, 0.95, 0.8, 0.95);
		PropType.declare("flats_sluice", -0.62, 0.0, -0.08, 0.62, 1.2, 0.08);
		PropType.declare("flats_heap", -0.6, 0.0, -0.6, 0.6, 0.45, 0.6, -0.3, 0.45, -0.3, 0.3, 0.8, 0.3);
		PropType.declare("flats_sledge", -0.5, 0.0, -1.0, 0.5, 0.55, 0.95);
		PropType.declare("flats_figure", -0.45, 0, -0.45, 0.45, 1.3, 0.45, -0.3, 1.3, -0.25, 0.3, 1.9, 0.25)
				.form(6, 3, -0.4, 0, -0.3, 0.3, 0.55, 0.3, -0.3, 0.6, -0.2, 0.4, 1.3, 0.3)
				.form(6, 4, -0.5, 0, -0.4, 0.45, 1.45, 0.4)
				.form(6, 5, -0.4, 0, -0.3, 0.3, 1, 0.3);
		PropType.declare("flats_oar", -0.1, 0.0, -0.1, 0.1, 1.9, 0.1);
	}
}
