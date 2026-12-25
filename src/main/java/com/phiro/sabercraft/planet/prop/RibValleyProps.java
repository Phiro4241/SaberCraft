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
		PropType.declare("ribs_skull");
		PropType.declare("ribs_jaw");
		PropType.declare("ribs_walk");
		// Smaller bones (area.ribs.Bones.put makes them solid).
		PropType.declare("ribs_bone");
		PropType.declare("ribs_calf", -1.6, 0.0, -4.6, 0.2, 1.0, -2.6, 0.4, 0.0, -3.9, 2.0, 1.0, -1.8, 1.9, 0.0, -2.6, 3.5, 1.2, -0.4, 2.0, 0.0, -0.4, 3.5, 1.0, 1.6);
		PropType.declare("ribs_beast");
		// What the hunters built.
		PropType.declare("ribs_tent", -2.35, 0.0, -2.7, -1.85, 1.1, 2.6, -2.0, 1.1, -2.7, -1.55, 2.0, 2.6, 1.85, 0.0, -2.7, 2.35, 1.1, 2.6, 1.55, 1.1, -2.7, 2.0, 2.0, 2.6, -1.9, 0.0, -2.8, 1.9, 2.4,
				-2.5, -1.4, 2.5, -2.7, 1.4, 2.8, 2.7);
		PropType.declare("ribs_tarp", 2.0, 0.0, 1.5, 2.3, 2.6, 1.8, -2.3, 0.0, 1.5, -2.0, 2.6, 1.8, 2.0, 0.0, -1.8, 2.3, 2.0, -1.5, -2.3, 0.0, -1.8, -2.0, 2.0, -1.5);
		PropType.declare("ribs_rack", -1.2, 0.0, -0.2, 1.2, 2.1, 0.15);
		PropType.declare("ribs_totem", -0.5, 0.0, -0.5, 0.5, 2.9, 0.6);
		PropType.declare("ribs_trophy", -0.15, 0.0, -0.15, 0.15, 1.9, 0.15);
		PropType.declare("ribs_tripod");
		PropType.declare("ribs_post", -0.2, 0.0, -0.25, 0.2, 2.6, 0.15);
		PropType.declare("ribs_post_off", -0.2, 0.0, -0.25, 0.2, 2.6, 0.15);
		PropType.declare("ribs_nest");
		PropType.declare("ribs_tally", -0.33, 0.0, -0.33, 0.33, 1.6, 0.33);
		PropType.declare("ribs_chime");
		// Living light in the hollow.
		PropType.declare("ribs_glow");
		PropType.declare("ribs_dots");
		PropType.declare("ribs_caustic");
	}
}
