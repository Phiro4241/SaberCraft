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
				"wreck_boat", "wreck_engine", "wreck_bell", "wreck_bench", "wreck_lamp", "wreck_mark", "wreck_cables"}) {
			PropType.declare(id);
		}

		// What salt does.
		PropType.declare("flats_slabs");
	}
}
