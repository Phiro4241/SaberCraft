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
		// What salt does.
		PropType.declare("flats_slabs");
	}
}
