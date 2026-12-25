package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/** Phase 34: The props of one place only ({@link com.phiro.sabercraft.planet.area.RibValley}). Names and collision; the client draws them ({@code client.planet.prop.RibValleyModels}). */
public final class RibValleyProps {
	private RibValleyProps() {
	}

	static void declare() {
		// The great skeleton (placed unturned: drawn where area.ribs.Leviathan says).
		PropType.declare("ribs_rib");
		PropType.declare("ribs_vertebra");
	}
}
